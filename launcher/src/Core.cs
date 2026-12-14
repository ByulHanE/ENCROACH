using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Linq;
using System.Net.Http;
using System.Runtime.InteropServices;
using System.Security.Cryptography;
using System.Text;
using System.Threading;
using System.Threading.Tasks;
using System.Web.Script.Serialization;

namespace Encroach.Launcher
{
    /// <summary>런처가 쓰는 주소 · 폴더.</summary>
    static class Paths
    {
        // 업데이트를 받는 공개 저장소 (소스 저장소와 다름). 런처 안 assets/dist.json 에서 읽음.
        public static readonly string Repo = LoadRepo();
        static string LoadRepo()
        {
            try
            {
                var res = System.Windows.Application.GetResourceStream(new Uri("pack://application:,,,/assets/dist.json"));
                using (var r = new StreamReader(res.Stream, Encoding.UTF8))
                {
                    var d = Json.Obj(r.ReadToEnd());
                    var repo = d.Str("repo");
                    if (!string.IsNullOrWhiteSpace(repo)) return repo;
                }
            }
            catch { }
            return "ByulHanE/ENCROACH-dist";
        }
        static string Dl(string name) => "https://github.com/" + Repo + "/releases/latest/download/" + name;
        public static readonly string ManifestUrl = Dl("manifest.json");
        public static readonly string ManifestSigUrl = Dl("manifest.json.sig");
        public static readonly string HistoryUrl = Dl("history.txt");
        public static readonly string NoticesUrl = Dl("notices.json");

        static readonly string AppData = Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData);
        public static readonly string LocalAppData = Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData);
        public static readonly string Base = Path.Combine(AppData, ".encroach");
        public static readonly string Game = Path.Combine(Base, "game");
        public static readonly string Mods = Path.Combine(Game, "mods");
        public static readonly string ModsKept = Path.Combine(Game, "mods_보관");
        public static readonly string Runtime = Path.Combine(Base, "runtime");
        public static readonly string Data = Path.Combine(Base, "launcher");
        public static readonly string Temp = Path.Combine(Data, "download");   // java 에 넘기는 경로라 영문만
        public static readonly string Reports = Path.Combine(Data, "오류_기록");
        public static readonly string State = Path.Combine(Data, "state.json");
        public static readonly string LastManifest = Path.Combine(Data, "manifest.json");
        public static readonly string LastHistory = Path.Combine(Data, "history.txt");
        public static readonly string LogFile = Path.Combine(Data, "launcher.log");
        public static readonly string Minecraft = Path.Combine(AppData, ".minecraft");

        public static void Ensure()
        {
            foreach (var d in new[] { Base, Game, Mods, Runtime, Data, Temp, Reports })
                Directory.CreateDirectory(d);
        }
    }

    class LauncherException : Exception
    {
        public LauncherException(string msg, Exception inner = null) : base(msg, inner) { }
    }

    static class Log
    {
        static readonly object Lock = new object();
        public static void Init()
        {
            try { if (File.Exists(Paths.LogFile) && new FileInfo(Paths.LogFile).Length > 2_000_000) File.Delete(Paths.LogFile); } catch { }
            Info("런처 시작 " + Program.Version + " · " + Environment.OSVersion);
        }
        public static void Info(string s) => Write("정보", s);
        public static void Error(string s, Exception e = null) => Write("오류", s + (e == null ? "" : Environment.NewLine + e));
        static void Write(string kind, string s)
        {
            lock (Lock)
            {
                try { File.AppendAllText(Paths.LogFile, DateTime.Now.ToString("yyyy-MM-dd HH:mm:ss") + " [" + kind + "] " + s + Environment.NewLine, Encoding.UTF8); } catch { }
            }
        }
        public static string Tail(int lines)
        {
            try
            {
                lock (Lock)
                {
                    var all = File.ReadAllLines(Paths.LogFile, Encoding.UTF8);
                    return string.Join(Environment.NewLine, all.Skip(Math.Max(0, all.Length - lines)));
                }
            }
            catch { return ""; }
        }
    }

    static class Json
    {
        static JavaScriptSerializer S() => new JavaScriptSerializer { MaxJsonLength = int.MaxValue, RecursionLimit = 256 };
        public static object Parse(string s) => S().DeserializeObject(s);
        public static Dictionary<string, object> Obj(string s) => Parse(s) as Dictionary<string, object>;
        public static string Write(object o) => S().Serialize(o);

        public static string Str(this Dictionary<string, object> d, string k)
        {
            if (d == null || !d.TryGetValue(k, out var v) || v == null) return null;
            return Convert.ToString(v, CultureInfo.InvariantCulture);
        }
        public static Dictionary<string, object> O(this Dictionary<string, object> d, string k)
            => d != null && d.TryGetValue(k, out var v) ? v as Dictionary<string, object> : null;
        public static object[] A(this Dictionary<string, object> d, string k)
        {
            if (d == null || !d.TryGetValue(k, out var v) || v == null) return new object[0];
            if (v is object[] a) return a;
            if (v is System.Collections.ArrayList l) return l.ToArray();
            return new object[0];
        }
    }

    static class Net
    {
        static readonly HttpClient Http;
        static Net()
        {
            Http = new HttpClient(new HttpClientHandler { AllowAutoRedirect = true }) { Timeout = TimeSpan.FromMinutes(40) };
            Http.DefaultRequestHeaders.UserAgent.ParseAdd("EncroachLauncher/" + Program.Version);
        }

        public static async Task<string> GetString(string url, CancellationToken ct = default)
        {
            using (var cts = CancellationTokenSource.CreateLinkedTokenSource(ct))
            {
                cts.CancelAfter(TimeSpan.FromSeconds(25));
                using (var r = await Http.GetAsync(url, cts.Token).ConfigureAwait(false))
                {
                    r.EnsureSuccessStatusCode();
                    var bytes = await r.Content.ReadAsByteArrayAsync().ConfigureAwait(false);
                    return new UTF8Encoding(false).GetString(bytes).TrimStart('﻿');
                }
            }
        }

        public static async Task<byte[]> GetBytes(string url, CancellationToken ct = default)
        {
            using (var cts = CancellationTokenSource.CreateLinkedTokenSource(ct))
            {
                cts.CancelAfter(TimeSpan.FromSeconds(25));
                using (var r = await Http.GetAsync(url, cts.Token).ConfigureAwait(false))
                {
                    r.EnsureSuccessStatusCode();
                    return await r.Content.ReadAsByteArrayAsync().ConfigureAwait(false);
                }
            }
        }

        public static async Task<string> PostJson(string url, string json)
        {
            using (var cts = new CancellationTokenSource(TimeSpan.FromSeconds(30)))
            using (var content = new StringContent(json, Encoding.UTF8, "application/json"))
            using (var req = new HttpRequestMessage(HttpMethod.Post, url) { Content = content })
            {
                req.Headers.Add("X-Encroach-Launcher", Program.Version);
                using (var r = await Http.SendAsync(req, cts.Token).ConfigureAwait(false))
                {
                    var body = await r.Content.ReadAsStringAsync().ConfigureAwait(false);
                    if (!r.IsSuccessStatusCode) throw new LauncherException("오류 보고 서버 응답 " + (int)r.StatusCode + ": " + body);
                    return body;
                }
            }
        }

        /// <summary>받으면서 sha1 확인. 맞지 않으면 지우고 예외.</summary>
        public static async Task Download(string url, string dest, string sha1, Action<long, long> progress, CancellationToken ct)
        {
            Directory.CreateDirectory(Path.GetDirectoryName(dest));
            var tmp = dest + ".part";
            string got;
            using (var r = await Http.GetAsync(url, HttpCompletionOption.ResponseHeadersRead, ct).ConfigureAwait(false))
            {
                if (!r.IsSuccessStatusCode) throw new LauncherException("파일을 받지 못했어요 (" + (int)r.StatusCode + ") — " + Path.GetFileName(dest));
                long total = r.Content.Headers.ContentLength ?? -1;
                using (var s = await r.Content.ReadAsStreamAsync().ConfigureAwait(false))
                using (var f = File.Create(tmp))
                using (var h = SHA1.Create())
                {
                    var buf = new byte[1 << 16];
                    long done = 0; int n;
                    while ((n = await s.ReadAsync(buf, 0, buf.Length, ct).ConfigureAwait(false)) > 0)
                    {
                        await f.WriteAsync(buf, 0, n, ct).ConfigureAwait(false);
                        h.TransformBlock(buf, 0, n, null, 0);
                        done += n;
                        progress?.Invoke(done, total);
                    }
                    h.TransformFinalBlock(new byte[0], 0, 0);
                    got = Hex(h.Hash);
                }
            }
            if (!string.IsNullOrEmpty(sha1) && !got.Equals(sha1, StringComparison.OrdinalIgnoreCase))
            {
                TryDelete(tmp);
                throw new LauncherException("받은 파일이 손상됐어요 — " + Path.GetFileName(dest));
            }
            TryDelete(dest);
            File.Move(tmp, dest);
        }

        public static string Sha1File(string path)
        {
            using (var f = File.OpenRead(path))
            using (var h = SHA1.Create())
                return Hex(h.ComputeHash(f));
        }
        static string Hex(byte[] b) => string.Concat(b.Select(x => x.ToString("x2")));
        public static void TryDelete(string p) { try { if (File.Exists(p)) File.Delete(p); } catch { } }
    }

    /// <summary>자동 빌드가 만든 manifest.json</summary>
    class Manifest
    {
        public string Version, Minecraft, NeoForge, ReportUrl;
        public FileEntry Mod;
        public List<FileEntry> Mods = new List<FileEntry>();
        public FileEntry Launcher; public string LauncherVersion;
        public string Raw;

        public static Manifest Parse(string json)
        {
            var d = Json.Obj(json) ?? throw new LauncherException("업데이트 정보를 읽지 못했어요");
            var m = new Manifest
            {
                Raw = json,
                Version = d.Str("version"),
                Minecraft = d.Str("minecraft"),
                NeoForge = d.Str("neoforge"),
                ReportUrl = d.Str("reportUrl"),
                Mod = FileEntry.From(d.O("mod")),
            };
            foreach (var o in d.A("mods")) { var e = FileEntry.From(o as Dictionary<string, object>); if (e != null) m.Mods.Add(e); }
            var l = d.O("launcher");
            if (l != null) { m.Launcher = FileEntry.From(l); m.LauncherVersion = l.Str("version"); }
            if (string.IsNullOrEmpty(m.Version) || m.Mod == null || string.IsNullOrEmpty(m.NeoForge)) throw new LauncherException("업데이트 정보가 비어 있어요");
            return m;
        }
    }

    class FileEntry
    {
        public string Name, File, Url, Sha1;
        public static FileEntry From(Dictionary<string, object> d)
        {
            if (d == null || string.IsNullOrEmpty(d.Str("file")) || string.IsNullOrEmpty(d.Str("url"))) return null;
            return new FileEntry { Name = d.Str("name") ?? d.Str("file"), File = d.Str("file"), Url = d.Str("url"), Sha1 = d.Str("sha1") };
        }
    }

    /// <summary>이 PC 에 설치된 상태.</summary>
    class State
    {
        public string Version;
        public static State Load()
        {
            try { var d = Json.Obj(File.ReadAllText(Paths.State, Encoding.UTF8)); return new State { Version = d.Str("version") }; }
            catch { return new State(); }
        }
        public void Save()
        {
            File.WriteAllText(Paths.State, Json.Write(new Dictionary<string, object> { { "version", Version } }), new UTF8Encoding(false));
        }
    }

    static class SysInfo
    {
        [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Auto)]
        class MEMORYSTATUSEX
        {
            public uint dwLength = (uint)Marshal.SizeOf(typeof(MEMORYSTATUSEX));
            public uint dwMemoryLoad; public ulong ullTotalPhys, ullAvailPhys, ullTotalPageFile, ullAvailPageFile, ullTotalVirtual, ullAvailVirtual, ullAvailExtendedVirtual;
        }
        [DllImport("kernel32.dll", CharSet = CharSet.Auto, SetLastError = true)]
        static extern bool GlobalMemoryStatusEx([In, Out] MEMORYSTATUSEX lpBuffer);

        public static int TotalRamGb()
        {
            try { var m = new MEMORYSTATUSEX(); if (GlobalMemoryStatusEx(m)) return (int)(m.ullTotalPhys / (1024UL * 1024 * 1024)); } catch { }
            return 8;
        }
        /// <summary>게임에 줄 메모리: 전체의 절반, 4~10GB.</summary>
        public static int GameRamGb() => Math.Max(4, Math.Min(10, TotalRamGb() / 2));
    }
}

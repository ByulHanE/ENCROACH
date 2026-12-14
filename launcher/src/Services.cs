using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Management;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Threading.Tasks;

namespace Encroach.Launcher
{
    /// <summary>잠식 게임(java, --gameDir = .encroach\game)이 켜지고 꺼지는 것을 지켜봄.</summary>
    class GameWatcher
    {
        public event Action Started;
        public event Action<DateTime> Exited;   // 켜진 시각
        public bool Running { get; private set; }
        DateTime startedAt;
        Timer timer;
        int busy;

        public void Start() => timer = new Timer(_ => Tick(), null, 1000, 3000);

        void Tick()
        {
            if (Interlocked.Exchange(ref busy, 1) == 1) return;
            try
            {
                bool now = IsGameRunning();
                if (now && !Running) { Running = true; startedAt = DateTime.Now.AddSeconds(-5); Log.Info("게임 켜짐"); Started?.Invoke(); }
                else if (!now && Running) { Running = false; Log.Info("게임 꺼짐"); Exited?.Invoke(startedAt); }
            }
            catch (Exception e) { Log.Error("게임 확인 실패", e); }
            finally { Interlocked.Exchange(ref busy, 0); }
        }

        static bool IsGameRunning()
        {
            var key = Paths.Game.ToLowerInvariant();
            using (var s = new ManagementObjectSearcher("SELECT CommandLine FROM Win32_Process WHERE Name='javaw.exe' OR Name='java.exe'"))
            using (var res = s.Get())
            {
                foreach (ManagementObject o in res)
                {
                    using (o)
                    {
                        var cmd = (o["CommandLine"] as string ?? "").ToLowerInvariant().Replace("/", "\\");
                        if (cmd.Contains(key) && cmd.Contains("neoforge")) return true;
                    }
                }
            }
            return false;
        }
    }

    /// <summary>오류 기록을 중계 서버로 보내 GitHub 이슈로 받음. 개인 정보는 가림.</summary>
    static class Reporter
    {
        public static string Url;   // manifest.reportUrl

        public static string Mask(string s)
        {
            if (string.IsNullOrEmpty(s)) return s;
            var user = Environment.UserName;
            var profile = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
            if (!string.IsNullOrEmpty(profile)) s = Regex.Replace(s, Regex.Escape(profile), "C:\\Users\\<사용자>", RegexOptions.IgnoreCase);
            if (!string.IsNullOrEmpty(user) && user.Length >= 2) s = Regex.Replace(s, "(?<![A-Za-z0-9])" + Regex.Escape(user) + "(?![A-Za-z0-9])", "<사용자>", RegexOptions.IgnoreCase);
            var pc = Environment.MachineName;
            if (!string.IsNullOrEmpty(pc) && pc.Length >= 3) s = Regex.Replace(s, Regex.Escape(pc), "<PC>", RegexOptions.IgnoreCase);
            s = Regex.Replace(s, @"(?i)(access_?token|accessToken|--uuid|--xuid|--clientId|session)[\s=:""]+[A-Za-z0-9._\-]{8,}", "$1 <가림>");
            s = Regex.Replace(s, @"\b\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}\b", "<IP>");
            return s;
        }

        /// <summary>보내고 접수 번호를 돌려줌. 못 보내면 저장해 두고 null.</summary>
        public static async Task<int?> Send(string kind, string title, string body)
        {
            var payload = new Dictionary<string, object>
            {
                { "kind", kind },
                { "title", Mask(title) },
                { "body", Cut(Mask(body), 60000) },
                { "version", State.Load().Version ?? "-" },
                { "launcher", Program.Version },
                { "os", Environment.OSVersion.ToString() + (Environment.Is64BitOperatingSystem ? " 64bit" : " 32bit") },
                { "ram", SysInfo.TotalRamGb() + "GB" },
                { "time", DateTime.Now.ToString("yyyy-MM-dd HH:mm:ss") },
            };
            var json = Json.Write(payload);
            if (string.IsNullOrEmpty(Url)) { SavePending(json); return null; }
            try { return ParseNumber(await Net.PostJson(Url, json).ConfigureAwait(false)); }
            catch (Exception e) { Log.Error("오류 보고 실패 — 저장해 둠", e); SavePending(json); return null; }
        }

        static int? ParseNumber(string resp)
        {
            try { var n = Json.Obj(resp).Str("number"); return int.TryParse(n, out var v) ? v : (int?)null; } catch { return null; }
        }

        static void SavePending(string json)
        {
            try { File.WriteAllText(Path.Combine(Paths.Reports, "보낼_" + DateTime.Now.ToString("yyyyMMdd_HHmmss_fff") + ".json"), json, new UTF8Encoding(false)); } catch { }
        }

        /// <summary>저장해 둔 기록을 다시 보냄.</summary>
        public static async Task FlushPending()
        {
            if (string.IsNullOrEmpty(Url)) return;
            foreach (var f in Directory.GetFiles(Paths.Reports, "보낼_*.json").OrderBy(x => x).Take(10))
            {
                try
                {
                    var n = ParseNumber(await Net.PostJson(Url, File.ReadAllText(f, Encoding.UTF8)).ConfigureAwait(false));
                    File.Move(f, Path.Combine(Paths.Reports, "보냄_" + (n?.ToString() ?? "") + "_" + Path.GetFileName(f).Substring(3)));
                }
                catch (Exception e) { Log.Error("저장된 오류 기록 다시 보내기 실패", e); return; }
            }
        }

        static string Cut(string s, int max) => s == null || s.Length <= max ? s : s.Substring(0, max / 2) + "\n…(중략)…\n" + s.Substring(s.Length - max / 2);

        public static string Describe(Exception e)
        {
            var sb = new StringBuilder();
            sb.AppendLine("### 오류");
            sb.AppendLine("```");
            sb.AppendLine(e?.ToString() ?? "-");
            sb.AppendLine("```");
            sb.AppendLine("### 런처 기록 (마지막 80줄)");
            sb.AppendLine("```");
            sb.AppendLine(Log.Tail(80));
            sb.AppendLine("```");
            return sb.ToString();
        }

        /// <summary>게임이 꺼진 뒤 충돌 기록이 새로 생겼으면 그 내용을 돌려줌.</summary>
        public static string FindCrash(DateTime since)
        {
            var found = new List<FileInfo>();
            try
            {
                var cr = Path.Combine(Paths.Game, "crash-reports");
                if (Directory.Exists(cr)) found.AddRange(new DirectoryInfo(cr).GetFiles("*.txt").Where(f => f.LastWriteTime >= since));
                found.AddRange(new DirectoryInfo(Paths.Game).GetFiles("hs_err_pid*.log").Where(f => f.LastWriteTime >= since));
            }
            catch { }
            if (found.Count == 0) return null;
            var sb = new StringBuilder();
            foreach (var f in found.OrderBy(f => f.LastWriteTime).Take(2))
            {
                sb.AppendLine("### " + f.Name);
                sb.AppendLine("```");
                try { var t = File.ReadAllText(f.FullName, Encoding.UTF8); sb.AppendLine(t.Length > 40000 ? t.Substring(0, 40000) : t); } catch { }
                sb.AppendLine("```");
            }
            try
            {
                var latest = Path.Combine(Paths.Game, "logs", "latest.log");
                if (File.Exists(latest))
                {
                    string[] lines;
                    using (var fs = new FileStream(latest, FileMode.Open, FileAccess.Read, FileShare.ReadWrite))
                    using (var sr = new StreamReader(fs, Encoding.UTF8)) lines = sr.ReadToEnd().Split('\n');
                    sb.AppendLine("### latest.log (마지막 150줄)");
                    sb.AppendLine("```");
                    sb.AppendLine(string.Join("\n", lines.Skip(Math.Max(0, lines.Length - 150))));
                    sb.AppendLine("```");
                }
            }
            catch { }
            return sb.ToString();
        }
    }

    /// <summary>업데이트 내역(history.txt) 한 버전.</summary>
    class NoteEntry
    {
        public string Version, Title;
        public List<(string head, List<string> lines)> Items = new List<(string, List<string>)>();
        public string Headline => Items.Count > 0 ? StripTag(Items[0].head) : Title;
        public string Summary
        {
            get
            {
                var parts = new List<string>();
                if (Items.Count > 0 && Items[0].lines.Count > 0) parts.Add(Items[0].lines[0]);
                foreach (var i in Items.Skip(1)) parts.Add(i.head);
                return string.Join("\n", parts.Take(3));
            }
        }
        static string StripTag(string h) => Regex.Replace(h ?? "", @"^\[[^\]]+\]\s*", "");
        public string Tag => Items.Count > 0 ? Regex.Match(Items[0].head, @"^\[([^\]]+)\]").Groups[1].Value : "";

        public static List<NoteEntry> Parse(string text)
        {
            var list = new List<NoteEntry>();
            NoteEntry cur = null;
            foreach (var raw in (text ?? "").Replace("\r\n", "\n").Split('\n'))
            {
                var ln = raw.TrimEnd();
                if (ln.StartsWith("!")) continue;
                if (ln.StartsWith("## "))
                {
                    var t = ln.Substring(3).Trim();
                    var mv = Regex.Match(t, @"([0-9]+\.[0-9]+)");
                    cur = new NoteEntry { Title = t, Version = mv.Success ? mv.Groups[1].Value : t };
                    list.Add(cur);
                    continue;
                }
                if (cur == null || ln.Trim().Length == 0) continue;
                var tl = ln.Trim();
                if (tl.StartsWith("[") || tl.StartsWith("■")) cur.Items.Add((tl.TrimStart('■', ' '), new List<string>()));
                else
                {
                    var body = tl.TrimStart('-', '·', ' ');
                    if (cur.Items.Count == 0) cur.Items.Add(("", new List<string>()));
                    cur.Items[cur.Items.Count - 1].lines.Add(body);
                }
            }
            return list;
        }
    }

    class Notice { public string Title, Body; }

    static class Notices
    {
        public static async Task<List<Notice>> Fetch()
        {
            var list = new List<Notice>();
            var arr = Json.Parse(await Net.GetString(Paths.NoticesUrl).ConfigureAwait(false));
            IEnumerable<object> items = arr as object[] ?? (arr as System.Collections.ArrayList)?.ToArray() ?? new object[0];
            foreach (var o in items)
            {
                var d = o as Dictionary<string, object>;
                var t = d.Str("title"); var b = d.Str("body");
                if (!string.IsNullOrWhiteSpace(t) || !string.IsNullOrWhiteSpace(b)) list.Add(new Notice { Title = t ?? "", Body = b ?? "" });
            }
            return list;
        }
    }
}

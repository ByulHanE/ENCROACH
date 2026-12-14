using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Text;
using System.Threading;
using System.Threading.Tasks;

namespace Encroach.Launcher
{
    /// <summary>무엇을 받아야 하는지 확인한 결과.</summary>
    class CheckResult
    {
        public Manifest Manifest;
        public string InstalledVersion;
        public bool NeedNeoForge;
        public List<FileEntry> NeedFiles = new List<FileEntry>();   // mods 폴더에 놓을 파일 (잠식 + 외부 모드)
        public List<string> ExtraJars = new List<string>();         // 목록에 없는 jar → 보관 폴더로
        public bool NeedLauncher;
        public bool Installed => !string.IsNullOrEmpty(InstalledVersion);
        public bool UpToDate => !NeedNeoForge && NeedFiles.Count == 0 && ExtraJars.Count == 0 && !NeedLauncher;
    }

    enum Stage { Download, Install, Done }

    static class Updater
    {
        public static string NeoForgeVersionId(Manifest m) => "neoforge-" + m.NeoForge;

        public static Manifest LoadCachedManifest()
        {
            try { return Manifest.Parse(File.ReadAllText(Paths.LastManifest, Encoding.UTF8)); } catch { return null; }
        }

        public static async Task<Manifest> FetchManifest()
        {
            var bytes = await Net.GetBytes(Paths.ManifestUrl).ConfigureAwait(false);
            // 보험장치: 서명이 열쇠로 확인돼야만 그 업데이트 정보를 믿음
            if (Sign.Enabled)
            {
                string sig = null;
                try { sig = await Net.GetString(Paths.ManifestSigUrl).ConfigureAwait(false); } catch (Exception e) { Log.Error("서명 파일을 받지 못함", e); }
                if (!Sign.Verify(bytes, sig))
                    throw new LauncherException("업데이트 정보의 서명이 확인되지 않았어요 — 안전을 위해 설치하지 않아요");
            }
            var json = new UTF8Encoding(false).GetString(bytes).TrimStart('\uFEFF');
            var m = Manifest.Parse(json);
            File.WriteAllText(Paths.LastManifest, json, new UTF8Encoding(false));
            return m;
        }

        public static CheckResult Check(Manifest m)
        {
            var r = new CheckResult { Manifest = m, InstalledVersion = State.Load().Version };
            r.NeedNeoForge = !File.Exists(Path.Combine(Paths.Minecraft, "versions", NeoForgeVersionId(m), NeoForgeVersionId(m) + ".json"));
            var want = new List<FileEntry> { m.Mod };
            want.AddRange(m.Mods);
            foreach (var f in want)
            {
                var p = Path.Combine(Paths.Mods, f.File);
                if (!File.Exists(p)) { r.NeedFiles.Add(f); continue; }
                if (!string.IsNullOrEmpty(f.Sha1))
                {
                    string got; try { got = Net.Sha1File(p); } catch { got = ""; }
                    if (!got.Equals(f.Sha1, StringComparison.OrdinalIgnoreCase)) r.NeedFiles.Add(f);
                }
            }
            var names = new HashSet<string>(want.Select(x => x.File), StringComparer.OrdinalIgnoreCase);
            if (Directory.Exists(Paths.Mods))
                foreach (var j in Directory.GetFiles(Paths.Mods, "*.jar"))
                    if (!names.Contains(Path.GetFileName(j))) r.ExtraJars.Add(j);
            r.NeedLauncher = m.Launcher != null && IsNewer(m.LauncherVersion, Program.Version);
            if (r.UpToDate && r.InstalledVersion != m.Version)
            {
                // 파일은 다 맞는데 기록만 다름 → 기록을 맞춤
                new State { Version = m.Version }.Save();
                r.InstalledVersion = m.Version;
            }
            if (!r.UpToDate && r.NeedFiles.Count > 0 && r.InstalledVersion == m.Version) r.InstalledVersion = null;   // 파일이 빠졌으면 설치 안 된 것으로
            return r;
        }

        static bool IsNewer(string a, string b)
        {
            Version va, vb;
            if (!System.Version.TryParse(a ?? "", out va) || !System.Version.TryParse(b ?? "", out vb)) return false;
            return va > vb;
        }

        /// <summary>받기 → 설치 → 완료. progress(stage, 0~1, 설명).</summary>
        public static async Task Install(CheckResult c, Action<Stage, double, string> progress, CancellationToken ct)
        {
            var m = c.Manifest;
            Directory.CreateDirectory(Paths.Temp);

            // 런처 새 버전이 있으면 그것부터 바꾸고 다시 켬 (나머지는 새 런처가 이어서)
            if (c.NeedLauncher)
            {
                var exe = Path.Combine(Paths.Temp, "EncroachLauncher.new.exe");
                Log.Info("런처 새 버전 받기 " + m.LauncherVersion);
                await Net.Download(m.Launcher.Url, exe, m.Launcher.Sha1, (d, t) => progress(Stage.Download, t > 0 ? (double)d / t : 0, "잠식 런처 " + m.LauncherVersion), ct).ConfigureAwait(false);
                progress(Stage.Done, 1, "런처를 새 버전으로 바꾸는 중");
                SelfUpdate.Apply(exe);
                return;
            }

            // ── 1 받기
            var jobs = new List<(string url, string dest, string sha1, string label)>();
            foreach (var f in c.NeedFiles) jobs.Add((f.Url, Path.Combine(Paths.Temp, f.File), f.Sha1, f.Name));
            string installer = null, jre = null, newExe = null;
            if (c.NeedNeoForge)
            {
                var url = "https://maven.neoforged.net/releases/net/neoforged/neoforge/" + m.NeoForge + "/neoforge-" + m.NeoForge + "-installer.jar";
                string sha = null;
                try { sha = (await Net.GetString(url + ".sha1", ct).ConfigureAwait(false)).Trim().Split(' ')[0]; } catch { }
                installer = Path.Combine(Paths.Temp, "neoforge-" + m.NeoForge + "-installer.jar");
                jobs.Add((url, installer, sha, "NeoForge " + m.NeoForge));
                if (FindJava() == null)
                {
                    jre = Path.Combine(Paths.Temp, "jre21.zip");
                    jobs.Add(("https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk", jre, null, "Java 21"));
                }
            }

            for (int i = 0; i < jobs.Count; i++)
            {
                ct.ThrowIfCancellationRequested();
                var j = jobs[i];
                int idx = i;
                Log.Info("받기: " + j.label + " ← " + j.url);
                await Net.Download(j.url, j.dest, j.sha1, (done, total) =>
                {
                    double part = total > 0 ? (double)done / total : 0;
                    progress(Stage.Download, (idx + part) / jobs.Count, j.label);
                }, ct).ConfigureAwait(false);
            }
            progress(Stage.Download, 1, "받기 완료");

            // ── 2 설치
            progress(Stage.Install, 0, "설치하는 중");
            if (c.NeedNeoForge)
            {
                var java = FindJava();
                if (java == null && jre != null)
                {
                    progress(Stage.Install, 0.1, "Java 21 준비");
                    var dir = Path.Combine(Paths.Runtime, "jre21");
                    if (Directory.Exists(dir)) Directory.Delete(dir, true);
                    ZipFile.ExtractToDirectory(jre, dir);
                    java = FindJava();
                }
                if (java == null) throw new LauncherException("Java 를 준비하지 못했어요");
                progress(Stage.Install, 0.2, "NeoForge 설치");
                McProfile.EnsureProfilesFile();
                await RunInstaller(java, installer).ConfigureAwait(false);
                if (!File.Exists(Path.Combine(Paths.Minecraft, "versions", NeoForgeVersionId(m), NeoForgeVersionId(m) + ".json")))
                    throw new LauncherException("NeoForge 설치를 끝내지 못했어요");
            }

            progress(Stage.Install, 0.6, "모드 파일 정리");
            Directory.CreateDirectory(Paths.Mods);
            if (c.ExtraJars.Count > 0)
            {
                Directory.CreateDirectory(Paths.ModsKept);
                foreach (var x in c.ExtraJars)
                {
                    var to = Path.Combine(Paths.ModsKept, Path.GetFileName(x));
                    Net.TryDelete(to);
                    try { File.Move(x, to); Log.Info("목록에 없는 모드 보관: " + Path.GetFileName(x)); } catch (Exception e) { throw new LauncherException("모드 파일을 옮기지 못했어요 — 게임이 켜져 있으면 끄고 다시 시도해 주세요", e); }
                }
            }
            foreach (var f in c.NeedFiles)
            {
                var to = Path.Combine(Paths.Mods, f.File);
                try { Net.TryDelete(to); File.Move(Path.Combine(Paths.Temp, f.File), to); }
                catch (Exception e) { throw new LauncherException("모드 파일을 놓지 못했어요 — 게임이 켜져 있으면 끄고 다시 시도해 주세요", e); }
            }

            progress(Stage.Install, 0.85, "마인크래프트 런처에 '잠식' 등록");
            McProfile.Write(m);
            new State { Version = m.Version }.Save();
            foreach (var f in Directory.GetFiles(Paths.Temp)) if (f != newExe) Net.TryDelete(f);

            progress(Stage.Done, 1, "설치 완료");
            Log.Info("설치 완료: 버전 " + m.Version);

            if (newExe != null) SelfUpdate.Apply(newExe);
        }

        static async Task RunInstaller(string java, string installer)
        {
            // 경로에 한글이 있으면 java 가 못 읽을 수 있어서: 설치 파일은 이름만, 대상 폴더는 짧은(8.3) 경로로
            var target = ShortPath(Paths.Minecraft);
            var psi = new ProcessStartInfo(ShortPath(java), "-jar \"" + Path.GetFileName(installer) + "\" --installClient \"" + target + "\"")
            {
                UseShellExecute = false, CreateNoWindow = true, RedirectStandardOutput = true, RedirectStandardError = true,
                WorkingDirectory = Path.GetDirectoryName(installer), StandardOutputEncoding = Encoding.UTF8, StandardErrorEncoding = Encoding.UTF8,
            };
            var output = new StringBuilder();
            using (var p = new Process { StartInfo = psi })
            {
                p.OutputDataReceived += (s, e) => { if (e.Data != null) lock (output) output.AppendLine(e.Data); };
                p.ErrorDataReceived += (s, e) => { if (e.Data != null) lock (output) output.AppendLine(e.Data); };
                p.Start(); p.BeginOutputReadLine(); p.BeginErrorReadLine();
                await Task.Run(() => p.WaitForExit()).ConfigureAwait(false);
                var text = output.ToString();
                Log.Info("NeoForge 설치 출력:" + Environment.NewLine + (text.Length > 6000 ? text.Substring(text.Length - 6000) : text));
                if (p.ExitCode != 0) throw new LauncherException("NeoForge 설치가 실패했어요 (코드 " + p.ExitCode + ")");
            }
        }

        [System.Runtime.InteropServices.DllImport("kernel32.dll", CharSet = System.Runtime.InteropServices.CharSet.Unicode)]
        static extern uint GetShortPathName(string longPath, StringBuilder shortPath, uint size);
        static string ShortPath(string p)
        {
            try { var sb = new StringBuilder(1024); var n = GetShortPathName(p, sb, (uint)sb.Capacity); if (n > 0 && n < sb.Capacity) return sb.ToString(); } catch { }
            return p;
        }

        public static string FindJava()
        {
            try
            {
                var dir = Path.Combine(Paths.Runtime, "jre21");
                if (Directory.Exists(dir))
                {
                    var j = Directory.GetFiles(dir, "java.exe", SearchOption.AllDirectories).FirstOrDefault();
                    if (j != null) return j;
                }
            }
            catch { }
            var jh = Environment.GetEnvironmentVariable("JAVA_HOME");
            if (!string.IsNullOrEmpty(jh))
            {
                var j = Path.Combine(jh, "bin", "java.exe");
                if (File.Exists(j) && JavaMajor(j) >= 21) return j;
            }
            return null;
        }

        static int JavaMajor(string java)
        {
            try
            {
                var psi = new ProcessStartInfo(java, "-version") { UseShellExecute = false, CreateNoWindow = true, RedirectStandardError = true };
                using (var p = Process.Start(psi))
                {
                    var s = p.StandardError.ReadToEnd(); p.WaitForExit(5000);
                    var mm = System.Text.RegularExpressions.Regex.Match(s, "version \"(\\d+)");
                    return mm.Success ? int.Parse(mm.Groups[1].Value) : 0;
                }
            }
            catch { return 0; }
        }
    }

    static class SelfUpdate
    {
        /// <summary>새 런처 exe 로 바꾸고 다시 켬 (런처는 곧 종료).</summary>
        public static void Apply(string newExe)
        {
            var cur = Process.GetCurrentProcess().MainModule.FileName;
            var bat = Path.Combine(Paths.Temp, "update_launcher.cmd");
            File.WriteAllText(bat,
                "@echo off\r\n" +
                "ping 127.0.0.1 -n 3 >nul\r\n" +
                ":retry\r\n" +
                "move /y \"" + newExe + "\" \"" + cur + "\" >nul 2>&1 || (ping 127.0.0.1 -n 2 >nul & goto retry)\r\n" +
                "start \"\" \"" + cur + "\"\r\n" +
                "del \"%~f0\"\r\n", Encoding.Default);
            Log.Info("런처 새 버전으로 교체 후 다시 시작");
            Process.Start(new ProcessStartInfo("cmd.exe", "/c \"" + bat + "\"") { CreateNoWindow = true, UseShellExecute = false, WindowStyle = ProcessWindowStyle.Hidden });
            Program.RequestExit();
        }
    }

    /// <summary>공식 마인크래프트 런처의 '잠식' 프로필 · 런처 실행.</summary>
    static class McProfile
    {
        const string StorePkg = "Microsoft.4297127D64EC6_8wekyb3d8bbwe";
        static readonly string[] ProfileFiles = { "launcher_profiles.json", "launcher_profiles_microsoft_store.json" };

        public static void EnsureProfilesFile()
        {
            Directory.CreateDirectory(Paths.Minecraft);
            if (ProfileFiles.Any(f => File.Exists(Path.Combine(Paths.Minecraft, f)))) return;
            File.WriteAllText(Path.Combine(Paths.Minecraft, "launcher_profiles.json"),
                Json.Write(new Dictionary<string, object> { { "profiles", new Dictionary<string, object>() }, { "settings", new Dictionary<string, object>() }, { "version", 3 } }),
                new UTF8Encoding(false));
        }

        static string IconData;
        /// <summary>화면 스레드에서 한 번 불러 둠.</summary>
        public static void LoadIcon()
        {
            try
            {
                var res = System.Windows.Application.GetResourceStream(new Uri("pack://application:,,,/assets/profile_icon.png"));
                using (var ms = new MemoryStream()) { res.Stream.CopyTo(ms); IconData = "data:image/png;base64," + Convert.ToBase64String(ms.ToArray()); }
            }
            catch { }
        }

        public static void Write(Manifest m)
        {
            EnsureProfilesFile();
            var icon = IconData;
            var now = DateTime.UtcNow.ToString("yyyy-MM-dd'T'HH:mm:ss.fff'Z'");
            foreach (var name in ProfileFiles)
            {
                var path = Path.Combine(Paths.Minecraft, name);
                if (!File.Exists(path)) continue;
                Dictionary<string, object> d;
                try { d = Json.Obj(File.ReadAllText(path, Encoding.UTF8)) ?? new Dictionary<string, object>(); }
                catch (Exception e) { Log.Error("프로필 파일을 읽지 못함: " + name, e); continue; }
                var profiles = d.O("profiles") ?? new Dictionary<string, object>();
                var old = profiles.O("encroach");
                profiles["encroach"] = new Dictionary<string, object>
                {
                    { "name", "잠식" },
                    { "type", "custom" },
                    { "created", old.Str("created") ?? now },
                    { "lastUsed", now },
                    { "lastVersionId", Updater.NeoForgeVersionId(m) },
                    { "gameDir", Paths.Game },
                    { "icon", icon ?? "Furnace" },
                    { "javaArgs", "-Xmx" + SysInfo.GameRamGb() + "G -Xms2G -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M -XX:G1ReservePercent=20" },
                };
                d["profiles"] = profiles;
                File.WriteAllText(path, Json.Write(d), new UTF8Encoding(false));
                Log.Info("마인크래프트 런처 프로필 기록: " + name);
            }
        }

        static string LegacyExe()
        {
            var pf86 = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86);
            var pf = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles);
            foreach (var p in new[] {
                Path.Combine(pf86, "Minecraft Launcher", "MinecraftLauncher.exe"),
                Path.Combine(pf, "Minecraft Launcher", "MinecraftLauncher.exe"),
                Path.Combine(Paths.LocalAppData, "Programs", "Minecraft Launcher", "MinecraftLauncher.exe"),
            })
                if (File.Exists(p)) return p;
            return null;
        }

        static bool StoreInstalled() => Directory.Exists(Path.Combine(Paths.LocalAppData, "Packages", StorePkg));

        public static bool LauncherInstalled() => StoreInstalled() || LegacyExe() != null;

        /// <summary>공식 런처를 엶. 없으면 false.</summary>
        public static bool OpenLauncher(Manifest m)
        {
            if (m != null) try { Write(m); } catch (Exception e) { Log.Error("프로필 갱신 실패", e); }
            if (StoreInstalled())
            {
                Process.Start(new ProcessStartInfo("explorer.exe", "shell:AppsFolder\\" + StorePkg + "!Minecraft") { UseShellExecute = true });
                return true;
            }
            var exe = LegacyExe();
            if (exe != null) { Process.Start(new ProcessStartInfo(exe) { UseShellExecute = true, WorkingDirectory = Path.GetDirectoryName(exe) }); return true; }
            return false;
        }
    }
}

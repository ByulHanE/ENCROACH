using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Threading.Tasks;

namespace Encroach.Launcher
{
    /// <summary>무엇을 받아야 하는지 확인한 결과 (고른 커스포지 인스턴스 기준).</summary>
    class CheckResult
    {
        public Manifest Manifest;
        public State State;
        public List<FileEntry> NeedFiles = new List<FileEntry>();   // mods 폴더에 넣을 파일 (잠식 + 외부 모드)
        public List<string> OldEncroachJars = new List<string>();   // 지울 옛 잠식 jar
        public bool NeedLauncher;
        public string LoaderWarning;   // NeoForge 가 낮을 때 안내 (설치는 막지 않음)

        public bool Installed => !string.IsNullOrEmpty(State != null ? State.Version : null);
        public bool UpToDate => NeedFiles.Count == 0 && OldEncroachJars.Count == 0 && !NeedLauncher;
    }

    enum Stage { Download, Install, Done }

    static class Updater
    {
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
            var json = new UTF8Encoding(false).GetString(bytes).TrimStart('﻿');
            var m = Manifest.Parse(json);
            File.WriteAllText(Paths.LastManifest, json, new UTF8Encoding(false));
            return m;
        }

        /// <summary>고른 인스턴스의 mods 폴더를 manifest 와 비교.</summary>
        public static CheckResult Check(Manifest m, State st)
        {
            var r = new CheckResult { Manifest = m, State = st };
            var mods = st.Mods;
            Directory.CreateDirectory(mods);

            var want = new List<FileEntry> { m.Mod };
            want.AddRange(m.Mods);
            var wantNames = new HashSet<string>(want.Select(x => x.File), StringComparer.OrdinalIgnoreCase);

            foreach (var f in want)
            {
                var p = Path.Combine(mods, f.File);
                if (!File.Exists(p)) { r.NeedFiles.Add(f); continue; }
                if (!string.IsNullOrEmpty(f.Sha1))
                {
                    string got; try { got = Net.Sha1File(p); } catch { got = ""; }
                    if (!got.Equals(f.Sha1, StringComparison.OrdinalIgnoreCase)) r.NeedFiles.Add(f);
                }
            }
            // 이름이 다른 옛 잠식 jar 는 지움 — 쓰는 사람이 넣은 다른 모드는 건드리지 않음
            foreach (var j in Directory.GetFiles(mods, "encroach-*.jar"))
            {
                var name = Path.GetFileName(j);
                if (!wantNames.Contains(name) && !name.EndsWith(".disabled", StringComparison.OrdinalIgnoreCase))
                    r.OldEncroachJars.Add(j);
            }

            r.NeedLauncher = m.Launcher != null && IsNewer(m.LauncherVersion, Program.Version);

            // NeoForge 가 외부 모드 요구보다 낮으면 안내 (막지는 않음)
            var parent = Path.GetDirectoryName(st.InstancePath);
            var inst = Curseforge.List(parent).FirstOrDefault(i => string.Equals(i.Path, st.InstancePath, StringComparison.OrdinalIgnoreCase));
            int need = NeoPatch(m.NeoForge);
            if (inst != null && inst.NeoPatch >= 0 && need >= 0 && inst.NeoPatch < need)
                r.LoaderWarning = "이 모드팩의 NeoForge 는 21.1." + inst.NeoPatch + " 예요. 커스포지에서 21.1." + need + " 이상으로 올려 주세요 (외부 모드가 요구해요).";

            if (r.UpToDate && st.Version != m.Version) { st.Version = m.Version; st.Save(); }
            return r;
        }

        static int NeoPatch(string v)
        {
            var mm = Regex.Match(v ?? "", @"21\.1\.(\d+)");
            return mm.Success ? int.Parse(mm.Groups[1].Value) : -1;
        }

        static bool IsNewer(string a, string b)
        {
            Version va, vb;
            if (!System.Version.TryParse(a ?? "", out va) || !System.Version.TryParse(b ?? "", out vb)) return false;
            return va > vb;
        }

        /// <summary>받기 → 인스턴스 mods 폴더에 설치 → 완료.</summary>
        public static async Task Install(CheckResult c, Action<Stage, double, string> progress, CancellationToken ct)
        {
            var m = c.Manifest;
            var mods = c.State.Mods;
            if (string.IsNullOrEmpty(mods)) throw new LauncherException("설치할 모드팩이 정해지지 않았어요");
            Directory.CreateDirectory(mods);
            Directory.CreateDirectory(Paths.Temp);

            if (c.NeedLauncher)
            {
                var exe0 = Path.Combine(Paths.Temp, "EncroachLauncher.new.exe");
                Log.Info("런처 새 버전 받기 " + m.LauncherVersion);
                await Net.Download(m.Launcher.Url, exe0, m.Launcher.Sha1, (d, t) => progress(Stage.Download, t > 0 ? (double)d / t : 0, "잠식 런처 " + m.LauncherVersion), ct).ConfigureAwait(false);
                progress(Stage.Done, 1, "런처를 새 버전으로 바꾸는 중");
                SelfUpdate.Apply(exe0);
                return;
            }

            // ── 1 받기 (임시 폴더로, sha1 확인)
            var jobs = c.NeedFiles.Select(f => new[] { f.Url, Path.Combine(Paths.Temp, f.File), f.Sha1, f.Name }).ToList();
            for (int i = 0; i < jobs.Count; i++)
            {
                ct.ThrowIfCancellationRequested();
                var j = jobs[i]; int idx = i;
                Log.Info("받기: " + j[3]);
                await Net.Download(j[0], j[1], j[2], (done, total) =>
                    progress(Stage.Download, (idx + (total > 0 ? (double)done / total : 0)) / Math.Max(1, jobs.Count), j[3]), ct).ConfigureAwait(false);
            }
            progress(Stage.Download, 1, "받기 완료");

            // ── 2 설치
            progress(Stage.Install, 0, "모드팩에 넣는 중");
            foreach (var old in c.OldEncroachJars)
            {
                try { File.Delete(old); Log.Info("옛 잠식 jar 지움: " + Path.GetFileName(old)); }
                catch (Exception e) { Log.Error("옛 잠식 jar 를 지우지 못함: " + old, e); throw new LauncherException("옛 모드 파일을 지우지 못했어요 — 게임·커스포지를 끄고 다시 시도해 주세요", e); }
            }
            for (int i = 0; i < c.NeedFiles.Count; i++)
            {
                var f = c.NeedFiles[i];
                var to = Path.Combine(mods, f.File);
                try { Net.TryDelete(to); File.Move(Path.Combine(Paths.Temp, f.File), to); }
                catch (Exception e) { throw new LauncherException("모드 파일을 넣지 못했어요 — 게임·커스포지를 끄고 다시 시도해 주세요", e); }
                progress(Stage.Install, (i + 1.0) / Math.Max(1, c.NeedFiles.Count), "모드팩에 넣는 중");
            }

            c.State.Version = m.Version;
            c.State.Save();
            foreach (var f in Directory.GetFiles(Paths.Temp)) Net.TryDelete(f);
            progress(Stage.Done, 1, "설치 완료");
            Log.Info("설치 완료: 버전 " + m.Version + " -> " + mods);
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
}

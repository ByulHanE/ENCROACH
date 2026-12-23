using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Text;

namespace Encroach.Launcher
{
    /// <summary>커스포지 인스턴스(모드팩) 한 개.</summary>
    class CfInstance
    {
        public string Path;          // 인스턴스 폴더
        public string Name;          // 사람이 지은 이름
        public string GameVersion;   // 1.21.1
        public string Loader;        // neoforge / forge / fabric …
        public string LoaderVersion; // 21.1.267
        public string ModsDir => System.IO.Path.Combine(Path, "mods");

        public bool IsNeoForge121 => (Loader ?? "").ToLowerInvariant().Contains("neoforge") && (GameVersion ?? "").StartsWith("1.21.1");

        /// <summary>NeoForge 21.1.x 패치 번호 (못 읽으면 -1).</summary>
        public int NeoPatch
        {
            get
            {
                var m = System.Text.RegularExpressions.Regex.Match(LoaderVersion ?? "", @"21\.1\.(\d+)");
                return m.Success ? int.Parse(m.Groups[1].Value) : -1;
            }
        }
    }

    static class Curseforge
    {
        /// <summary>커스포지 인스턴스 폴더를 찾음 (기본 위치 → 커스포지 설정 파일). 못 찾으면 null.</summary>
        public static string FindInstancesDir()
        {
            if (Directory.Exists(Paths.CurseforgeDefault)) return Paths.CurseforgeDefault;
            // 커스포지 설정에서 minecraft 폴더 위치를 읽어 봄
            foreach (var settings in new[]
            {
                Path.Combine(Paths.LocalAppData, "CurseForge", "minecraft", "Install", "settings.json"),
                Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "Overwolf", "CurseForge"),
            })
            {
                try
                {
                    if (File.Exists(settings))
                    {
                        var d = Json.Obj(File.ReadAllText(settings, Encoding.UTF8));
                        var loc = d.Str("minecraftDirectory") ?? d.Str("instanceLocation") ?? d.Str("installPath");
                        if (!string.IsNullOrEmpty(loc))
                        {
                            var ins = loc.EndsWith("Instances", StringComparison.OrdinalIgnoreCase) ? loc : Path.Combine(loc, "Instances");
                            if (Directory.Exists(ins)) return ins;
                        }
                    }
                }
                catch { }
            }
            // OneDrive Documents 등 흔한 다른 위치
            foreach (var p in new[]
            {
                Path.Combine(Paths.UserProfile, "Documents", "curseforge", "minecraft", "Instances"),
                Path.Combine(Paths.UserProfile, "OneDrive", "Documents", "curseforge", "minecraft", "Instances"),
            })
                if (Directory.Exists(p)) return p;
            return null;
        }

        /// <summary>인스턴스 폴더 안의 모드팩들을 읽음 (NeoForge 1.21.1 을 앞에, 이름순).</summary>
        public static List<CfInstance> List(string instancesDir)
        {
            var list = new List<CfInstance>();
            if (string.IsNullOrEmpty(instancesDir) || !Directory.Exists(instancesDir)) return list;
            foreach (var dir in Directory.GetDirectories(instancesDir))
            {
                var meta = Path.Combine(dir, "minecraftinstance.json");
                var inst = new CfInstance { Path = dir, Name = Path.GetFileName(dir) };
                if (File.Exists(meta))
                {
                    try
                    {
                        var d = Json.Obj(File.ReadAllText(meta, Encoding.UTF8));
                        inst.Name = d.Str("name") ?? inst.Name;
                        inst.GameVersion = d.Str("gameVersion");
                        var bml = d.O("baseModLoader");
                        if (bml != null)
                        {
                            inst.Loader = bml.Str("name");                       // 예: neoforge-21.1.267
                            inst.LoaderVersion = bml.Str("forgeVersion") ?? bml.Str("name");
                            if (string.IsNullOrEmpty(inst.GameVersion)) inst.GameVersion = bml.Str("minecraftVersion");
                        }
                    }
                    catch (Exception e) { Log.Error("인스턴스 정보를 읽지 못함: " + dir, e); }
                }
                list.Add(inst);
            }
            return list
                .OrderByDescending(i => i.IsNeoForge121)
                .ThenBy(i => i.Name, StringComparer.CurrentCultureIgnoreCase)
                .ToList();
        }

        /// <summary>커스포지(Overwolf) 실행 파일. 없으면 null.</summary>
        public static string FindExe()
        {
            foreach (var p in new[]
            {
                Path.Combine(Paths.LocalAppData, "Overwolf", "OverwolfLauncher.exe"),
                Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86), "Overwolf", "OverwolfLauncher.exe"),
            })
                if (File.Exists(p)) return p;
            return null;
        }
    }
}

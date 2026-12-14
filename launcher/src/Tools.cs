using System;
using System.IO;
using System.Linq;
using System.Text;
using System.Threading;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;
using System.Windows.Media.Imaging;
using System.Windows.Threading;

namespace Encroach.Launcher
{
    /// <summary>자동 빌드에서 쓰는 확인 도구: 상태별 화면 그림 · 실제 설치 시험.</summary>
    static class Tools
    {
        public static int Shots(string outDir, string historyPath)
        {
            try
            {
                Directory.CreateDirectory(outDir);
                var app = new Application { ShutdownMode = ShutdownMode.OnExplicitShutdown };
                var w = new MainWindow(demo: true);
                var root = (FrameworkElement)w.Content;
                w.Content = null;
                var host = new Border { Background = Ui.Bg, BorderBrush = Ui.Frame, BorderThickness = new Thickness(1), Child = root, Width = w.Width, Height = w.Height };
                var notes = NoteEntry.Parse(File.ReadAllText(historyPath, Encoding.UTF8));
                foreach (var (name, setup) in w.DemoStates(notes))
                {
                    setup();
                    for (int i = 0; i < 3; i++)
                    {
                        host.Measure(new Size(host.Width, host.Height));
                        host.Arrange(new Rect(0, 0, host.Width, host.Height));
                        host.UpdateLayout();
                        Dispatcher.CurrentDispatcher.Invoke(DispatcherPriority.Background, new Action(() => { }));
                    }
                    var bmp = new RenderTargetBitmap((int)host.Width, (int)host.Height, 96, 96, PixelFormats.Pbgra32);
                    bmp.Render(host);
                    var enc = new PngBitmapEncoder();
                    enc.Frames.Add(BitmapFrame.Create(bmp));
                    using (var f = File.Create(Path.Combine(outDir, name + ".png"))) enc.Save(f);
                }
                File.WriteAllText(Path.Combine(outDir, "ok.txt"), "ok\n" + Log.Tail(20));
                return 0;
            }
            catch (Exception e)
            {
                File.WriteAllText(Path.Combine(outDir, "error.txt"), e.ToString());
                return 1;
            }
        }

        /// <summary>실제 배포 파일로 확인 → 설치까지 해 보고 결과를 적음 (깨끗한 Windows 에서).</summary>
        public static int SelfTest(string outFile)
        {
            var sb = new StringBuilder();
            int code = 0;
            try
            {
                new Application { ShutdownMode = ShutdownMode.OnExplicitShutdown };
                McProfile.LoadIcon();
                var m = Updater.FetchManifest().GetAwaiter().GetResult();
                sb.AppendLine("manifest: 버전 " + m.Version + " · NeoForge " + m.NeoForge + " · 외부 모드 " + m.Mods.Count + " · 런처 " + m.LauncherVersion);
                var c = Updater.Check(m);
                c.NeedLauncher = false;   // 시험에서는 런처 교체 안 함
                sb.AppendLine("확인: 설치됨=" + (c.InstalledVersion ?? "없음") + " · NeoForge 필요=" + c.NeedNeoForge + " · 받을 파일=" + c.NeedFiles.Count);
                Updater.Install(c, (st, v, label) => { }, CancellationToken.None).GetAwaiter().GetResult();
                var c2 = Updater.Check(m); c2.NeedLauncher = false;
                sb.AppendLine("설치 뒤: 최신=" + c2.UpToDate + " · 설치된 버전=" + c2.InstalledVersion);
                var mods = Directory.GetFiles(Paths.Mods, "*.jar").Select(Path.GetFileName).OrderBy(x => x).ToList();
                sb.AppendLine("mods 폴더 " + mods.Count + "개:"); foreach (var x in mods) sb.AppendLine("  " + x);
                var prof = Path.Combine(Paths.Minecraft, "launcher_profiles.json");
                var pj = File.Exists(prof) ? File.ReadAllText(prof) : "";
                var d = Json.Obj(pj);
                var e = d.O("profiles").O("encroach");
                sb.AppendLine("프로필: " + (e == null ? "없음" : e.Str("name") + " · " + e.Str("lastVersionId") + " · " + e.Str("gameDir") + " · " + (e.Str("javaArgs") ?? "").Split(' ')[0]));
                var vj = Path.Combine(Paths.Minecraft, "versions", Updater.NeoForgeVersionId(m), Updater.NeoForgeVersionId(m) + ".json");
                sb.AppendLine("NeoForge 버전 파일: " + File.Exists(vj));
                if (!c2.UpToDate || e == null || !File.Exists(vj)) code = 1;
                sb.AppendLine("가림 시험: " + Reporter.Mask(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile) + "\\x " + Environment.UserName + " " + Environment.MachineName));
                bool sc = Sign.SelfCheck();
                sb.AppendLine("서명 확인 기능: " + (Sign.Enabled ? (sc ? "열쇠 있음 · 본보기 서명 확인 통과" : "열쇠 있음 · 본보기 확인 실패!") : "열쇠 없음"));
                if (!sc) code = 1;
            }
            catch (Exception e)
            {
                sb.AppendLine("실패: " + e);
                code = 1;
            }
            sb.AppendLine("──── 런처 기록");
            sb.AppendLine(Log.Tail(120));
            File.WriteAllText(outFile, sb.ToString(), new UTF8Encoding(false));
            return code;
        }
    }
}

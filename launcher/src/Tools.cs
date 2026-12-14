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
    /// <summary>자동 빌드에서 쓰는 확인 도구: 상태별 화면 그림 · 가짜 인스턴스에 설치 시험.</summary>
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
                foreach (var pair in w.DemoStates(notes))
                {
                    pair.Item2();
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
                    using (var f = File.Create(Path.Combine(outDir, pair.Item1 + ".png"))) enc.Save(f);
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

        /// <summary>가짜 커스포지 인스턴스를 만들어 실제 배포 파일로 설치해 봄.</summary>
        public static int SelfTest(string outFile)
        {
            var sb = new StringBuilder();
            int code = 0;
            try
            {
                new Application { ShutdownMode = ShutdownMode.OnExplicitShutdown };
                // 가짜 NeoForge 1.21.1 인스턴스
                var inst = Path.Combine(Path.GetTempPath(), "cf_test_포식");
                Directory.CreateDirectory(Path.Combine(inst, "mods"));
                File.WriteAllText(Path.Combine(inst, "minecraftinstance.json"),
                    Json.Write(new System.Collections.Generic.Dictionary<string, object> {
                        { "name", "포식(시험)" }, { "gameVersion", "1.21.1" },
                        { "baseModLoader", new System.Collections.Generic.Dictionary<string, object> { { "name", "neoforge-21.1.268" }, { "forgeVersion", "21.1.268" }, { "minecraftVersion", "1.21.1" } } },
                    }), new UTF8Encoding(false));
                File.WriteAllText(Path.Combine(inst, "mods", "encroach-0.1.0.jar"), "old");   // 옛 잠식 jar (지워져야 함)
                var st = new State { InstancePath = inst, InstanceName = "포식(시험)" };
                st.Save();

                var m = Updater.FetchManifest().GetAwaiter().GetResult();
                sb.AppendLine("manifest: 버전 " + m.Version + " · NeoForge " + m.NeoForge + " · 외부 모드 " + m.Mods.Count + " · 런처 " + m.LauncherVersion);
                var c = Updater.Check(m, st); c.NeedLauncher = false;
                sb.AppendLine("확인: 받을 파일=" + c.NeedFiles.Count + " · 지울 옛 jar=" + c.OldEncroachJars.Count + " · 안내=" + (c.LoaderWarning ?? "없음"));
                Updater.Install(c, (s2, v, label) => { }, CancellationToken.None).GetAwaiter().GetResult();
                var c2 = Updater.Check(m, State.Load()); c2.NeedLauncher = false;
                sb.AppendLine("설치 뒤: 최신=" + c2.UpToDate + " · 설치된 버전=" + State.Load().Version);
                var mods = Directory.GetFiles(Path.Combine(inst, "mods")).Select(Path.GetFileName).OrderBy(x => x).ToList();
                sb.AppendLine("mods 폴더 " + mods.Count + "개:"); foreach (var x in mods) sb.AppendLine("  " + x);
                bool oldGone = !File.Exists(Path.Combine(inst, "mods", "encroach-0.1.0.jar"));
                bool newThere = File.Exists(Path.Combine(inst, "mods", "encroach-" + m.Version + ".jar"));
                sb.AppendLine("옛 jar 지워짐: " + oldGone + " · 새 jar 있음: " + newThere);
                if (!c2.UpToDate || !oldGone || !newThere) code = 1;

                bool sc = Sign.Enabled && Sign.SelfCheck();
                sb.AppendLine("서명 확인 기능: " + (Sign.Enabled ? (sc ? "열쇠 있음 · 본보기 서명 확인 통과" : "열쇠 있음 · 본보기 확인 실패!") : "열쇠 없음"));
                if (!sc) code = 1;
                sb.AppendLine("가림 시험: " + Reporter.Mask(Paths.UserProfile + "\\x " + Environment.UserName + " " + Environment.MachineName));
                try { Directory.Delete(inst, true); } catch { }
            }
            catch (Exception e) { sb.AppendLine("실패: " + e); code = 1; }
            sb.AppendLine("---- 런처 기록");
            sb.AppendLine(Log.Tail(120));
            File.WriteAllText(outFile, sb.ToString(), new UTF8Encoding(false));
            return code;
        }
    }
}

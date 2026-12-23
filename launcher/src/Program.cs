using System;
using System.Reflection;
using System.Threading;
using System.Windows;

namespace Encroach.Launcher
{
    static class Program
    {
        public static readonly string Version = Assembly.GetExecutingAssembly().GetName().Version.ToString(3);
        static Mutex mutex;
        static MainWindow window;
        public static bool Exiting;

        [STAThread]
        static int Main(string[] args)
        {
            if (args.Length >= 1 && args[0] == "--shots") { Paths.Ensure(); return Tools.Shots(args[1], args[2]); }
            if (args.Length >= 1 && args[0] == "--selftest") { Paths.Ensure(); return Tools.SelfTest(args[1]); }
            if (args.Length >= 1 && args[0] == "--signcheck") { new Application { ShutdownMode = ShutdownMode.OnExplicitShutdown }; var ok = Sign.Enabled && Sign.SelfCheck(); Console.WriteLine("signcheck " + (ok ? "ok" : "FAIL") + " · dist=" + Paths.Repo); return ok ? 0 : 1; }
            mutex = new Mutex(true, "Encroach.Launcher.Single", out bool first);
            var showEvt = new EventWaitHandle(false, EventResetMode.AutoReset, "Encroach.Launcher.Show");
            if (!first) { showEvt.Set(); return 0; }   // 이미 켜져 있으면 그 창을 띄움

            System.Net.ServicePointManager.SecurityProtocol = System.Net.SecurityProtocolType.Tls12 | (System.Net.SecurityProtocolType)12288;
            var app = new Application { ShutdownMode = ShutdownMode.OnExplicitShutdown };   // dist.json 등 pack:// 리소스를 읽으려면 Paths 접근(=Repo 결정) 전에 Application 이 있어야 함
            Paths.Ensure();
            Log.Init();

            app.DispatcherUnhandledException += (s, e) =>
            {
                e.Handled = true;
                Log.Error("화면 처리 중 오류", e.Exception);
                _ = Reporter.Send("런처 오류", "런처 오류: " + e.Exception.GetType().Name + " — " + e.Exception.Message, Reporter.Describe(e.Exception));
            };
            AppDomain.CurrentDomain.UnhandledException += (s, e) => Log.Error("처리되지 않은 오류", e.ExceptionObject as Exception);

            window = new MainWindow();
            var listener = new Thread(() =>
            {
                while (true)
                {
                    showEvt.WaitOne();
                    window.Dispatcher.BeginInvoke(new Action(window.ShowFromTray));
                }
            }) { IsBackground = true };
            listener.Start();

            window.Show();
            app.Run();
            GC.KeepAlive(mutex);
            return 0;
        }

        /// <summary>런처를 완전히 끔 (알림 영역 메뉴 '완전히 종료' · 런처 교체).</summary>
        public static void RequestExit()
        {
            Application.Current.Dispatcher.BeginInvoke(new Action(() =>
            {
                Exiting = true;
                window?.DisposeTray();
                Log.Info("런처 종료");
                Application.Current.Shutdown();
            }));
        }
    }
}

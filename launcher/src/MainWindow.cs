using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Text;
using System.Threading;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media;
using System.Windows.Media.Imaging;
using System.Windows.Shapes;
using WinForms = System.Windows.Forms;

namespace Encroach.Launcher
{
    class MainWindow : Window
    {
        enum Mode { Checking, Offline, FirstInstall, Update, Working, Ready, Error, NoMcLauncher }

        // 바뀌는 부분
        Rectangle statusDot; TextBlock statusText, h1;
        StackPanel versionRow; TextBlock verInstalled, verNew; UIElement verArrow, verNewWrap;
        Grid barTrack; Border barFill; TextBlock barLeft, barRight; StackPanel barWrap;
        StackPanel steps; Border[] stepBox = new Border[3];
        Border errorBox; TextBlock errorTitle, errorSub;
        Border reportBox; TextBlock reportText;
        FlatButton primary, secondary; Grid buttonRow;
        TextBlock hint;
        StackPanel noticesPanel, notesPanel;

        WinForms.NotifyIcon tray; WinForms.ToolStripMenuItem trayVersion;
        readonly GameWatcher watcher = new GameWatcher();

        Mode mode;
        CheckResult check;
        Manifest manifest;
        List<NoteEntry> notes = new List<NoteEntry>();
        bool working;
        CancellationTokenSource installCts;

        readonly bool demo;
        public MainWindow(bool demo = false)
        {
            this.demo = demo;
            Title = "잠식 런처";
            Width = 1180; Height = 740; MinWidth = 1000; MinHeight = 660;
            WindowStyle = WindowStyle.None; ResizeMode = ResizeMode.CanMinimize;
            WindowStartupLocation = WindowStartupLocation.CenterScreen;
            Background = Ui.Bg; BorderBrush = Ui.Frame; BorderThickness = new Thickness(1);
            FontFamily = Ui.Body; UseLayoutRounding = true; SnapsToDevicePixels = true;
            TextOptions.SetTextFormattingMode(this, TextFormattingMode.Display);
            try { Icon = BitmapFrame.Create(new Uri("pack://application:,,,/assets/icon.ico")); } catch { }

            McProfile.LoadIcon();
            Content = Build();
            if (demo) return;
            SetupTray();
            watcher.Started += () => Dispatcher.BeginInvoke(new Action(OnGameStarted));
            watcher.Exited += t => Dispatcher.BeginInvoke(new Action(() => OnGameExited(t)));
            watcher.Start();
            Loaded += async (s, e) => await Refresh();
        }

        // ───────────────────────── 화면 만들기
        UIElement Build()
        {
            var root = new DockPanel();

            // 머리줄
            var header = new Border { Background = Ui.HeaderBg, BorderBrush = Ui.HeaderLine, BorderThickness = new Thickness(0, 0, 0, 2), Padding = new Thickness(24, 16, 24, 16) };
            var hg = new Grid();
            hg.ColumnDefinitions.Add(new ColumnDefinition());
            hg.ColumnDefinitions.Add(new ColumnDefinition { Width = GridLength.Auto });
            var brand = new StackPanel { Orientation = Orientation.Horizontal, VerticalAlignment = VerticalAlignment.Center };
            brand.Children.Add(Ui.T("잠식", 42, Ui.Title, FontWeights.Normal, Ui.Display));
            var en = Ui.Spaced("ENCROACH", 12, Ui.Accent, 6);
            en.Margin = new Thickness(14, 0, 0, 6); en.VerticalAlignment = VerticalAlignment.Bottom;
            brand.Children.Add(en);
            hg.Children.Add(brand);
            var hb = new StackPanel { Orientation = Orientation.Horizontal, VerticalAlignment = VerticalAlignment.Center };
            var bMin = new HeadButton("M2 7h10", "최소화"); bMin.Click += () => WindowState = WindowState.Minimized;
            var bClose = new HeadButton("M3 3l8 8M11 3l-8 8", "닫기 — 런처는 백그라운드에서 계속 켜져 있어요"); bClose.Click += HideToTray;
            hb.Children.Add(bMin); hb.Children.Add(bClose);
            Grid.SetColumn(hb, 1); hg.Children.Add(hb);
            header.Child = hg;
            header.MouseLeftButtonDown += (s, e) => { if (e.ButtonState == MouseButtonState.Pressed) try { DragMove(); } catch { } };
            DockPanel.SetDock(header, Dock.Top);
            root.Children.Add(header);

            // 본문: 왼쪽(상태 · 공지) + 오른쪽(업데이트 내역)
            var main = new Grid();
            main.ColumnDefinitions.Add(new ColumnDefinition());
            main.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(360) });
            root.Children.Add(main);

            var left = new DockPanel();
            main.Children.Add(left);
            var hero = BuildHero();
            DockPanel.SetDock(hero, Dock.Top);
            left.Children.Add(hero);
            left.Children.Add(BuildNotices());

            var aside = BuildAside();
            Grid.SetColumn(aside, 1);
            main.Children.Add(aside);
            return root;
        }

        UIElement BuildHero()
        {
            var border = new Border { Background = Ui.HeroBg, BorderBrush = Ui.HeroLine, BorderThickness = new Thickness(0, 0, 0, 1), ClipToBounds = true };
            var g = new Grid();
            border.Child = g;

            // 촉수 장식
            var deco = new Canvas { Width = 520, Height = 320, HorizontalAlignment = HorizontalAlignment.Right, VerticalAlignment = VerticalAlignment.Top, Margin = new Thickness(0, -30, -40, 0), Opacity = 0.35, IsHitTestVisible = false };
            foreach (var d in new[] { "M520 40C430 60 400 120 330 130S220 110 170 170", "M520 120C460 130 430 180 380 200S300 230 250 290", "M500 0C470 40 480 90 440 120", "M330 130c-10 30 0 60-20 90" })
                deco.Children.Add(Ui.P(d, Ui.Deco, 3));
            foreach (var (x, y, r) in new[] { (330.0, 130.0, 7.0), (170.0, 170.0, 5.0), (380.0, 200.0, 6.0), (250.0, 290.0, 4.0), (440.0, 120.0, 5.0) })
            {
                var e = new Ellipse { Width = r * 2, Height = r * 2, Fill = Ui.HeaderLine };
                Canvas.SetLeft(e, x - r); Canvas.SetTop(e, y - r);
                deco.Children.Add(e);
            }
            g.Children.Add(deco);

            var sp = new StackPanel { Margin = new Thickness(40, 40, 40, 34) };
            g.Children.Add(sp);

            var status = new StackPanel { Orientation = Orientation.Horizontal };
            statusDot = Ui.Square(Ui.Accent);
            statusText = Ui.T("", 13, Ui.StatusRed, FontWeights.Black);
            status.Children.Add(statusDot); status.Children.Add(statusText);
            sp.Children.Add(status);

            h1 = Ui.T("", 46, Ui.Title, FontWeights.Normal, Ui.Display);
            h1.Margin = new Thickness(0, 18, 0, 0); h1.LineHeight = 54;
            sp.Children.Add(h1);

            // 설치된 버전 → 새 버전
            versionRow = new StackPanel { Orientation = Orientation.Horizontal, Margin = new Thickness(0, 20, 0, 0) };
            var vi = Ui.T("설치된 버전 ", 15, Ui.Muted); vi.VerticalAlignment = VerticalAlignment.Center;
            verInstalled = Ui.T("", 20, Ui.Text, FontWeights.Bold); verInstalled.VerticalAlignment = VerticalAlignment.Center;
            versionRow.Children.Add(vi); versionRow.Children.Add(verInstalled);
            var arrow = new Canvas { Width = 28, Height = 12, Margin = new Thickness(16, 0, 16, 0), VerticalAlignment = VerticalAlignment.Center };
            arrow.Children.Add(Ui.P("M1 6h24M20 1l5 5-5 5", Ui.Accent, 2));
            verArrow = arrow; versionRow.Children.Add(arrow);
            var nw = new StackPanel { Orientation = Orientation.Horizontal };
            var vn = Ui.T("새 버전 ", 15, Ui.Muted); vn.VerticalAlignment = VerticalAlignment.Center;
            verNew = Ui.T("", 20, Ui.Link, FontWeights.Bold); verNew.VerticalAlignment = VerticalAlignment.Center;
            nw.Children.Add(vn); nw.Children.Add(verNew);
            verNewWrap = nw; versionRow.Children.Add(nw);
            sp.Children.Add(versionRow);

            // 오류 상자
            errorBox = new Border { Background = Ui.ErrBg, BorderBrush = Ui.HeaderLine, BorderThickness = new Thickness(1), Padding = new Thickness(16, 14, 16, 14), Margin = new Thickness(0, 20, 0, 0) };
            var eg = new DockPanel();
            var warn = new Canvas { Width = 20, Height = 20, Margin = new Thickness(0, 2, 12, 0), VerticalAlignment = VerticalAlignment.Top };
            warn.Children.Add(Ui.P("M10 2l9 16H1z", Ui.StatusRed, 1.8));
            warn.Children.Add(Ui.P("M10 8v4M10 14.5v.5", Ui.StatusRed, 1.8));
            DockPanel.SetDock(warn, Dock.Left); eg.Children.Add(warn);
            var et = new StackPanel();
            errorTitle = Ui.T("", 15, Ui.Title, FontWeights.Bold);
            errorSub = Ui.T("", 13, Ui.Muted); errorSub.Margin = new Thickness(0, 4, 0, 0); errorSub.LineHeight = 21;
            et.Children.Add(errorTitle); et.Children.Add(errorSub); eg.Children.Add(et);
            errorBox.Child = eg;
            sp.Children.Add(errorBox);

            // 1 받기 · 2 설치 · 3 완료
            steps = new StackPanel { Orientation = Orientation.Horizontal, Margin = new Thickness(0, 20, 0, 0) };
            string[] names = { "1 받기", "2 설치", "3 완료" };
            for (int i = 0; i < 3; i++)
            {
                stepBox[i] = new Border { Padding = new Thickness(12, 6, 12, 6), Margin = new Thickness(0, 0, 8, 0), BorderThickness = new Thickness(1), Child = Ui.T(names[i], 13, Ui.Dim, FontWeights.Bold) };
                steps.Children.Add(stepBox[i]);
            }
            sp.Children.Add(steps);

            // 진행 막대
            barWrap = new StackPanel { Margin = new Thickness(0, 20, 0, 0) };
            barTrack = new Grid { Height = 10 };
            barTrack.Children.Add(new Border { Background = Ui.BarBg, BorderBrush = Ui.Frame, BorderThickness = new Thickness(1) });
            barFill = new Border { Background = Ui.Accent, HorizontalAlignment = HorizontalAlignment.Left, Width = 0, Margin = new Thickness(1) };
            barTrack.Children.Add(barFill);
            barTrack.SizeChanged += (s, e) => UpdateBarWidth();
            barWrap.Children.Add(barTrack);
            var bl = new Grid { Margin = new Thickness(0, 8, 0, 0) };
            barLeft = Ui.T("", 13, Ui.Muted); barRight = Ui.T("", 13, Ui.Muted); barRight.HorizontalAlignment = HorizontalAlignment.Right;
            bl.Children.Add(barLeft); bl.Children.Add(barRight);
            barWrap.Children.Add(bl);
            sp.Children.Add(barWrap);

            // 오류 보고 알림 줄
            reportBox = new Border { Background = Ui.RepBg, BorderBrush = Ui.DisLine, BorderThickness = new Thickness(1), Padding = new Thickness(16, 12, 16, 12), Margin = new Thickness(0, 20, 0, 0) };
            var rp = new DockPanel();
            var tick = new Canvas { Width = 16, Height = 16, Margin = new Thickness(0, 1, 10, 0), VerticalAlignment = VerticalAlignment.Top };
            tick.Children.Add(Ui.P("M3 8.5l3 3 7-7", Ui.Text, 1.8));
            DockPanel.SetDock(tick, Dock.Left); rp.Children.Add(tick);
            reportText = Ui.T("", 13, Ui.RepText); rp.Children.Add(reportText);
            reportBox.Child = rp;
            sp.Children.Add(reportBox);

            // 버튼
            buttonRow = new Grid { Margin = new Thickness(0, 22, 0, 0) };
            buttonRow.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(2, GridUnitType.Star) });
            buttonRow.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(12) });
            buttonRow.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(1, GridUnitType.Star) });
            primary = new FlatButton("", true); secondary = new FlatButton("", false);
            Grid.SetColumn(secondary, 2);
            buttonRow.Children.Add(primary); buttonRow.Children.Add(secondary);
            primary.Click += () => OnPrimary();
            secondary.Click += () => OnSecondary();
            sp.Children.Add(buttonRow);

            hint = Ui.T("", 13, Ui.Muted); hint.Margin = new Thickness(0, 16, 0, 0);
            sp.Children.Add(hint);
            return border;
        }

        UIElement BuildNotices()
        {
            var sp = new StackPanel { Margin = new Thickness(40, 26, 40, 32) };
            sp.Children.Add(Ui.Spaced("공지 · 소식", 13, Ui.Accent, 3));
            noticesPanel = new StackPanel { Margin = new Thickness(0, 14, 0, 0) };
            sp.Children.Add(noticesPanel);
            ShowNotices(null);
            return new ScrollViewer { Content = sp, VerticalScrollBarVisibility = ScrollBarVisibility.Hidden };
        }

        void ShowNotices(List<Notice> list)
        {
            noticesPanel.Children.Clear();
            if (list == null || list.Count == 0)
            {
                var b = new Border { Background = Ui.HeaderBg, BorderBrush = Ui.Frame, BorderThickness = new Thickness(1), Padding = new Thickness(18, 22, 18, 22) };
                var row = new StackPanel { Orientation = Orientation.Horizontal };
                var ic = new Canvas { Width = 18, Height = 18, Margin = new Thickness(0, 0, 12, 0) };
                ic.Children.Add(Ui.P("M2 3h14v12H2z", Ui.Outline, 1.5));
                ic.Children.Add(Ui.P("M5 7h8M5 10h5", Ui.Outline, 1.5));
                row.Children.Add(ic);
                row.Children.Add(Ui.T("등록된 공지가 없어요", 14, Ui.Dim));
                b.Child = row;
                noticesPanel.Children.Add(b);
                return;
            }
            foreach (var n in list)
            {
                var b = new Border { Background = Ui.HeaderBg, BorderBrush = Ui.Frame, BorderThickness = new Thickness(1), Padding = new Thickness(18, 16, 18, 16), Margin = new Thickness(0, 0, 0, 10) };
                var s = new StackPanel();
                if (!string.IsNullOrWhiteSpace(n.Title)) s.Children.Add(Ui.T(n.Title, 15, Ui.Title, FontWeights.Bold));
                if (!string.IsNullOrWhiteSpace(n.Body)) { var t = Ui.T(n.Body, 13, Ui.Muted); t.Margin = new Thickness(0, 6, 0, 0); t.LineHeight = 21; s.Children.Add(t); }
                b.Child = s;
                noticesPanel.Children.Add(b);
            }
        }

        UIElement BuildAside()
        {
            var b = new Border { Background = Ui.AsideBg, BorderBrush = Ui.HeroLine, BorderThickness = new Thickness(1, 0, 0, 0) };
            var dp = new DockPanel { Margin = new Thickness(28, 26, 28, 18) };
            var head = Ui.Spaced("업데이트 내역", 13, Ui.Accent, 3);
            head.Margin = new Thickness(0, 0, 0, 10);
            DockPanel.SetDock(head, Dock.Top); dp.Children.Add(head);
            var all = Ui.T("전체 내역 보기", 13, Ui.Link, FontWeights.Bold);
            all.Cursor = Cursors.Hand; all.Margin = new Thickness(0, 10, 0, 0);
            all.MouseLeftButtonUp += (s, e) => ShowAllNotes();
            DockPanel.SetDock(all, Dock.Bottom); dp.Children.Add(all);
            notesPanel = new StackPanel();
            dp.Children.Add(new ScrollViewer { Content = notesPanel, VerticalScrollBarVisibility = ScrollBarVisibility.Hidden });
            b.Child = dp;
            return b;
        }

        UIElement NoteCard(NoteEntry n, bool isNew, bool installed)
        {
            var sp = new StackPanel { Margin = new Thickness(0, 0, 0, 4) };
            var bd = new Border { BorderBrush = isNew ? Ui.Accent : Ui.Frame, BorderThickness = new Thickness(3, 0, 0, 0), Padding = new Thickness(16, 14, 0, 14), Child = sp };
            var label = n.Version + (isNew ? " · 새 버전" : installed ? " · 설치됨" : "");
            sp.Children.Add(Ui.T(label, 12, isNew ? Ui.NoteNew : Ui.Dim, FontWeights.Bold));
            var t = Ui.T(n.Headline, 15, isNew ? Ui.Title : Ui.Text, FontWeights.Bold); t.Margin = new Thickness(0, 4, 0, 0);
            sp.Children.Add(t);
            var sum = n.Summary;
            if (!string.IsNullOrEmpty(sum)) { var s = Ui.T(sum, 13, Ui.Muted); s.Margin = new Thickness(0, 4, 0, 0); s.LineHeight = 21; sp.Children.Add(s); }
            return bd;
        }

        void ShowNotes()
        {
            notesPanel.Children.Clear();
            var installed = check?.InstalledVersion;
            var latest = manifest?.Version;
            bool hasNew = check != null && !check.UpToDate;
            if (notes.Count == 0) { notesPanel.Children.Add(Ui.T("내역을 불러오지 못했어요", 13, Ui.Dim)); return; }
            foreach (var n in notes.Take(30))
                notesPanel.Children.Add(NoteCard(n, hasNew && n.Version == latest, n.Version == installed));
        }

        void ShowAllNotes()
        {
            var w = new Window
            {
                Title = "업데이트 내역 — 잠식", Width = 640, Height = 720, Owner = this, WindowStartupLocation = WindowStartupLocation.CenterOwner,
                Background = Ui.AsideBg, FontFamily = Ui.Body, ResizeMode = ResizeMode.CanResize, Icon = Icon,
            };
            var sp = new StackPanel { Margin = new Thickness(28, 24, 28, 24) };
            foreach (var n in notes)
            {
                var h = Ui.T(n.Title, 17, Ui.Title, FontWeights.Bold); h.Margin = new Thickness(0, 14, 0, 6);
                sp.Children.Add(h);
                foreach (var (head, lines) in n.Items)
                {
                    if (!string.IsNullOrEmpty(head)) { var t = Ui.T(head, 14, Ui.Text, FontWeights.Bold); t.Margin = new Thickness(0, 4, 0, 2); sp.Children.Add(t); }
                    foreach (var l in lines) { var t = Ui.T("- " + l, 13, Ui.Muted); t.Margin = new Thickness(14, 1, 0, 1); sp.Children.Add(t); }
                }
            }
            w.Content = new ScrollViewer { Content = sp, VerticalScrollBarVisibility = ScrollBarVisibility.Auto };
            w.ShowDialog();
        }

        // ───────────────────────── 상태 표시
        double barValue;
        void UpdateBarWidth() => barFill.Width = Math.Max(0, (barTrack.ActualWidth - 2) * barValue);
        void SetBar(double v, string left, string right = null, Brush fill = null)
        {
            barValue = Math.Max(0, Math.Min(1, v));
            barFill.Background = fill ?? Ui.Accent;
            UpdateBarWidth();
            barLeft.Text = left;
            barRight.Text = right ?? ((int)Math.Round(barValue * 100)) + "%";
        }

        void SetSteps(int active)
        {
            for (int i = 0; i < 3; i++)
            {
                bool on = i == active || (active >= 3);
                stepBox[i].Background = on ? Ui.BtnRed : Brushes.Transparent;
                stepBox[i].BorderBrush = on ? Ui.BtnRed : Ui.Frame;
                ((TextBlock)stepBox[i].Child).Foreground = on ? Ui.BtnText : Ui.Dim;
            }
        }

        static Visibility V(bool b) => b ? Visibility.Visible : Visibility.Collapsed;

        void Render(Mode m, string errTitle = null, string errSub = null)
        {
            mode = m;
            string inst = check?.InstalledVersion ?? State.Load().Version;
            string latest = manifest?.Version;
            errorBox.Visibility = V(m == Mode.Error || m == Mode.NoMcLauncher);
            steps.Visibility = V(m == Mode.Working || m == Mode.Error);
            reportBox.Visibility = V(m == Mode.Error && !string.IsNullOrEmpty(reportText.Text));
            versionRow.Visibility = V(m != Mode.Working && m != Mode.Error && m != Mode.Checking);
            secondary.Visibility = V(m != Mode.Ready);
            Grid.SetColumnSpan(primary, m == Mode.Ready ? 3 : 1);
            primary.IsEnabled = true; secondary.IsEnabled = true; secondary.Primary = false;
            barWrap.Visibility = V(m != Mode.NoMcLauncher && m != Mode.Offline && m != Mode.Error);
            hint.Text = "";
            statusDot.Fill = Ui.Accent; statusText.Foreground = Ui.StatusRed;
            verInstalled.Text = string.IsNullOrEmpty(inst) ? "없음" : inst;
            bool showNew = (m == Mode.Update || m == Mode.FirstInstall) && latest != null;
            verArrow.Visibility = V(showNew); verNewWrap.Visibility = V(showNew);
            verNew.Text = latest ?? "";
            if (errTitle != null) errorTitle.Text = errTitle;
            if (errSub != null) errorSub.Text = errSub;

            switch (m)
            {
                case Mode.Checking:
                    statusText.Text = "업데이트 확인 중"; h1.Text = "잠시만요";
                    SetBar(0, "확인 중", "");
                    primary.Text = "확인 중…"; primary.IsEnabled = false;
                    secondary.Text = "게임 시작"; secondary.IsEnabled = false;
                    break;
                case Mode.Offline:
                    statusText.Text = "연결 안 됨"; h1.Text = "업데이트를 확인하지 못했어요";
                    primary.Text = "다시 확인";
                    secondary.Text = "게임 시작"; secondary.IsEnabled = !string.IsNullOrEmpty(inst);
                    hint.Text = "인터넷 연결을 확인해 주세요.";
                    break;
                case Mode.FirstInstall:
                    statusText.Text = "설치 필요"; h1.Text = "잠식을 설치해야 해요";
                    SetBar(0, "받기 전");
                    primary.Text = "설치하기";
                    secondary.Text = "게임 시작"; secondary.IsEnabled = false;
                    break;
                case Mode.Update:
                    statusText.Text = "새 업데이트 감지"; h1.Text = "업데이트를 받아야 해요";
                    SetBar(0, "받기 전");
                    primary.Text = "업데이트 받기";
                    secondary.Text = "게임 시작"; secondary.IsEnabled = false;
                    hint.Text = "업데이트를 받은 뒤에 게임을 시작할 수 있어요.";
                    break;
                case Mode.Working:
                    statusText.Text = "업데이트 받는 중"; h1.Text = (latest ?? "") + " 버전을 받고 있어요";
                    primary.Text = "받는 중…"; primary.IsEnabled = false;
                    secondary.Text = "게임 시작"; secondary.IsEnabled = false;
                    hint.Text = "받고 설치하는 동안에는 게임을 켤 수 없어요. 창을 닫지 말아 주세요.";
                    break;
                case Mode.Ready:
                    statusDot.Fill = Ui.Outline; statusText.Foreground = Ui.Text;
                    statusText.Text = "최신 버전"; h1.Text = "준비됐어요";
                    SetBar(1, "설치 완료", "100%", Ui.BarDone);
                    primary.Text = "게임 시작";
                    hint.Text = "게임 시작을 누르면 마인크래프트 런처가 열려요. '잠식'을 골라 플레이를 눌러 주세요.";
                    break;
                case Mode.Error:
                    statusText.Text = "업데이트 실패"; h1.Text = "업데이트를 받지 못했어요";
                    primary.Text = "다시 시도";
                    secondary.Text = "오류 기록 보기";
                    break;
                case Mode.NoMcLauncher:
                    statusText.Text = "마인크래프트 런처 없음"; h1.Text = "마인크래프트 런처가 필요해요";
                    primary.Text = "설치 페이지 열기";
                    secondary.Text = "다시 확인";
                    break;
            }
            UpdateTrayText();
        }

        // ───────────────────────── 동작
        async Task Refresh()
        {
            if (working) return;
            working = true;
            Render(Mode.Checking);
            try
            {
                Manifest m = null;
                try { m = await Updater.FetchManifest(); }
                catch (Exception e) { Log.Error("업데이트 정보를 받지 못함", e); m = Updater.LoadCachedManifest(); }
                manifest = m;
                if (m != null) Reporter.Url = m.ReportUrl;

                var notesTask = LoadNotes();
                var noticeTask = LoadNotices();
                if (m == null) { check = null; await notesTask; Render(Mode.Offline); return; }

                check = await Task.Run(() => Updater.Check(m));
                await notesTask;
                if (check.UpToDate) Render(Mode.Ready);
                else Render(check.Installed ? Mode.Update : Mode.FirstInstall);
                _ = Reporter.FlushPending();
                await noticeTask;
            }
            catch (Exception e)
            {
                Log.Error("확인 중 오류", e);
                await ShowError("업데이트를 확인하지 못했어요", e);
            }
            finally { working = false; ShowNotes(); }
        }

        async Task LoadNotes()
        {
            string text = null;
            try { text = await Net.GetString(Paths.HistoryUrl); File.WriteAllText(Paths.LastHistory, text, new UTF8Encoding(false)); }
            catch (Exception e) { Log.Error("업데이트 내역을 받지 못함", e); try { text = File.ReadAllText(Paths.LastHistory, Encoding.UTF8); } catch { } }
            notes = NoteEntry.Parse(text);
            ShowNotes();
        }

        async Task LoadNotices()
        {
            try { ShowNotices(await Notices.Fetch()); }
            catch (Exception e) { Log.Error("공지를 받지 못함", e); ShowNotices(null); }
        }

        async void OnPrimary()
        {
            switch (mode)
            {
                case Mode.Offline: await Refresh(); break;
                case Mode.FirstInstall:
                case Mode.Update:
                case Mode.Error: await RunInstall(); break;
                case Mode.Ready: StartGame(); break;
                case Mode.NoMcLauncher:
                    Process.Start(new ProcessStartInfo("https://www.minecraft.net/download") { UseShellExecute = true });
                    break;
            }
        }

        async void OnSecondary()
        {
            switch (mode)
            {
                case Mode.Offline: StartGame(); break;
                case Mode.Error:
                    try { Process.Start(new ProcessStartInfo("notepad.exe", "\"" + Paths.LogFile + "\"") { UseShellExecute = true }); } catch { }
                    break;
                case Mode.NoMcLauncher: await Refresh(); break;
            }
        }

        async Task RunInstall()
        {
            if (working) return;
            if (check == null || manifest == null) { await Refresh(); if (check == null) return; }
            if (watcher.Running) { await ShowError("게임이 켜져 있어요", new LauncherException("게임을 끈 뒤에 업데이트를 받아 주세요"), report: false); return; }
            working = true;
            reportText.Text = "";
            Render(Mode.Working);
            SetSteps(0); SetBar(0, "받는 중");
            installCts = new CancellationTokenSource();
            try
            {
                await Updater.Install(check, (stage, v, label) => Dispatcher.BeginInvoke(new Action(() =>
                {
                    if (stage == Stage.Download) { SetSteps(0); SetBar(v * 0.8, "받는 중 · " + label); }
                    else if (stage == Stage.Install) { SetSteps(1); SetBar(0.8 + v * 0.2, label); }
                    else { SetSteps(2); SetBar(1, "설치 완료", "100%"); }
                })), installCts.Token);
                working = false;
                check = await Task.Run(() => Updater.Check(manifest));
                Render(check.UpToDate ? Mode.Ready : Mode.Update);
                ShowNotes();
            }
            catch (Exception e)
            {
                working = false;
                Log.Error("설치 실패", e);
                await ShowError(null, e);
            }
        }

        async Task ShowError(string title, Exception e, bool report = true)
        {
            var inst = State.Load().Version;
            var msg = title ?? (e is LauncherException ? e.Message : "알 수 없는 오류가 났어요");
            var sub = string.IsNullOrEmpty(inst) ? "다시 시도해 주세요." : "설치된 버전 " + inst + "은 그대로 남아 있어요. 다시 시도해 주세요.";
            reportText.Text = "";
            Render(Mode.Error, msg, sub);
            SetSteps(0);
            if (!report) return;
            reportText.Text = "오류 기록을 보내는 중…";
            reportBox.Visibility = Visibility.Visible;
            var n = await Reporter.Send("업데이트 실패", "업데이트 실패: " + msg, Reporter.Describe(e));
            reportText.Text = n.HasValue
                ? "오류 기록을 개발자에게 자동으로 보냈어요 · 접수 번호 #" + n.Value + " · 개인 정보(PC 사용자 이름 등)는 가리고 보냄"
                : "오류 기록을 저장해 두었어요 — 연결되면 개발자에게 자동으로 보내요 · 개인 정보(PC 사용자 이름 등)는 가리고 보냄";
        }

        void StartGame()
        {
            if (check != null && !check.UpToDate && mode != Mode.Offline) return;   // 업데이트 전에는 시작 막기
            if (watcher.Running) { HideToTray(); return; }
            if (!MinecraftLauncherReady()) return;
            try
            {
                if (!McProfile.OpenLauncher(manifest)) { Render(Mode.NoMcLauncher, "마인크래프트 공식 런처를 찾지 못했어요", "마인크래프트 런처를 설치하고 한 번 켠 뒤 다시 확인을 눌러 주세요."); return; }
                Log.Info("마인크래프트 런처 열기");
                HideToTray();
            }
            catch (Exception e)
            {
                Log.Error("마인크래프트 런처를 열지 못함", e);
                Render(Mode.NoMcLauncher, "마인크래프트 런처를 열지 못했어요", e.Message);
            }
        }

        bool MinecraftLauncherReady()
        {
            if (McProfile.LauncherInstalled()) return true;
            Render(Mode.NoMcLauncher, "마인크래프트 공식 런처를 찾지 못했어요", "마인크래프트 런처를 설치하고 한 번 켠 뒤 다시 확인을 눌러 주세요.");
            return false;
        }

        void OnGameStarted()
        {
            if (IsVisible) HideToTray();
        }

        async void OnGameExited(DateTime startedAt)
        {
            ShowFromTray();
            var crash = await Task.Run(() => Reporter.FindCrash(startedAt));
            if (crash != null)
            {
                Log.Info("게임 충돌 기록 발견 — 보냄");
                var first = crash.Split('\n').FirstOrDefault(l => l.StartsWith("Description:")) ?? "게임이 비정상 종료됨";
                _ = Reporter.Send("게임 충돌", "게임 충돌: " + first.Replace("Description:", "").Trim(), crash);
            }
        }

        // ───────────────────────── 화면 확인용 (자동 빌드가 상태별 그림을 찍음)
        public IEnumerable<(string name, Action setup)> DemoStates(List<NoteEntry> list)
        {
            notes = list;
            var latest = list.Count > 0 ? list[0].Version : "0.067";
            var prev = list.Count > 1 ? list[1].Version : "0.066";
            var fake = new Manifest { Version = latest, NeoForge = "21.1.219", Mod = new FileEntry { File = "encroach-" + latest + ".jar" } };
            Action common = () => { manifest = fake; ShowNotices(null); ShowNotes(); reportText.Text = ""; };
            yield return ("1_준비됨", () => { check = new CheckResult { Manifest = fake, InstalledVersion = latest }; common(); Render(Mode.Ready); });
            yield return ("2_업데이트", () => { check = new CheckResult { Manifest = fake, InstalledVersion = prev }; check.NeedFiles.Add(fake.Mod); common(); Render(Mode.Update); });
            yield return ("3_처음_설치", () => { check = new CheckResult { Manifest = fake }; check.NeedNeoForge = true; common(); Render(Mode.FirstInstall); });
            yield return ("4_받는_중", () => { check = new CheckResult { Manifest = fake, InstalledVersion = prev }; check.NeedFiles.Add(fake.Mod); common(); Render(Mode.Working); SetSteps(0); SetBar(0.47 * 0.8, "받는 중 · 잠식"); });
            yield return ("5_오류", () => { check = new CheckResult { Manifest = fake, InstalledVersion = prev }; check.NeedFiles.Add(fake.Mod); common();
                reportText.Text = "오류 기록을 개발자에게 자동으로 보냈어요 · 접수 번호 #12 · 개인 정보(PC 사용자 이름 등)는 가리고 보냄";
                Render(Mode.Error, "파일을 받지 못했어요 (404) — encroach-" + latest + ".jar", "설치된 버전 " + prev + "은 그대로 남아 있어요. 다시 시도해 주세요."); SetSteps(0); });
            yield return ("6_공식런처_없음", () => { check = new CheckResult { Manifest = fake, InstalledVersion = latest }; common(); Render(Mode.NoMcLauncher, "마인크래프트 공식 런처를 찾지 못했어요", "마인크래프트 런처를 설치하고 한 번 켠 뒤 다시 확인을 눌러 주세요."); });
            yield return ("7_공지_예시", () => { check = new CheckResult { Manifest = fake, InstalledVersion = latest }; common(); ShowNotices(new List<Notice> { new Notice { Title = "(화면 확인용 예시 — 실제 공지 아님)", Body = "공지 칸에 글이 있으면 이렇게 보여요." } }); Render(Mode.Ready); });
        }

        // ───────────────────────── 알림 영역 · 창
        void SetupTray()
        {
            tray = new WinForms.NotifyIcon();
            try
            {
                var s = Application.GetResourceStream(new Uri("pack://application:,,,/assets/icon.ico")).Stream;
                tray.Icon = new System.Drawing.Icon(s);
            }
            catch { tray.Icon = System.Drawing.SystemIcons.Application; }
            var menu = new WinForms.ContextMenuStrip();
            var head = new WinForms.ToolStripMenuItem("잠식 런처") { Enabled = false };
            trayVersion = new WinForms.ToolStripMenuItem("설치된 버전 -") { Enabled = false };
            menu.Items.Add(head); menu.Items.Add(trayVersion); menu.Items.Add(new WinForms.ToolStripSeparator());
            menu.Items.Add("잠식 런처 열기", null, (s, e) => ShowFromTray());
            menu.Items.Add("완전히 종료", null, (s, e) => Program.RequestExit());
            tray.ContextMenuStrip = menu;
            tray.MouseClick += (s, e) => { if (e.Button == WinForms.MouseButtons.Left) ShowFromTray(); };
            tray.Visible = true;
            UpdateTrayText();
        }

        void UpdateTrayText()
        {
            if (tray == null) return;
            var v = check?.InstalledVersion ?? State.Load().Version ?? "-";
            tray.Text = "잠식 런처 · 설치된 버전 " + v;
            if (trayVersion != null) trayVersion.Text = "설치된 버전 " + v;
        }

        public void DisposeTray()
        {
            if (tray == null) return;
            tray.Visible = false; tray.Dispose(); tray = null;
        }

        void HideToTray() => Hide();

        public async void ShowFromTray()
        {
            Show();
            if (WindowState == WindowState.Minimized) WindowState = WindowState.Normal;
            Activate(); Topmost = true; Topmost = false;
            if (!working && !watcher.Running && (mode == Mode.Ready || mode == Mode.Offline || mode == Mode.Update)) await Refresh();
        }

        protected override void OnClosing(System.ComponentModel.CancelEventArgs e)
        {
            if (!Program.Exiting) { e.Cancel = true; HideToTray(); return; }
            base.OnClosing(e);
        }
    }
}

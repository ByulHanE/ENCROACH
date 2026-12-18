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
using Path = System.IO.Path;
using WinForms = System.Windows.Forms;

namespace Encroach.Launcher
{
    class MainWindow : Window
    {
        enum Mode { Checking, CfSetup, CfNotFound, Offline, InstallNeeded, Update, Working, Ready, Error }

        // 바뀌는 부분 (일반 화면)
        Rectangle statusDot; TextBlock statusText, h1;
        StackPanel versionRow; TextBlock verInstalled, verNew; UIElement verArrow, verNewWrap;
        StackPanel barWrap; Grid barTrack; Border barFill; TextBlock barLeft, barRight;
        StackPanel steps; Border[] stepBox = new Border[3];
        Border errorBox; TextBlock errorTitle, errorSub;
        Border reportBox; TextBlock reportText;
        Border warnBox; TextBlock warnText;
        FlatButton primary, secondary; Grid buttonRow;
        TextBlock hint;
        StackPanel normalPanel, setupPanel, noticesPanel, notesPanel;
        // 설정(커스포지) 화면
        TextBlock setupFolder; StackPanel instanceList; FlatButton setupConfirm;
        List<CfInstance> instances = new List<CfInstance>();
        CfInstance picked;
        string cfDir;

        WinForms.NotifyIcon tray; WinForms.ToolStripMenuItem trayVersion;

        Mode mode;
        State state = State.Load();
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

            Content = Build();
            if (demo) return;
            SetupTray();
            Loaded += async (s, e) => await Start();
        }

        // ───────────────────────── 화면 만들기
        UIElement Build()
        {
            var root = new DockPanel();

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

            var deco = new Canvas { Width = 520, Height = 320, HorizontalAlignment = HorizontalAlignment.Right, VerticalAlignment = VerticalAlignment.Top, Margin = new Thickness(0, -30, -40, 0), Opacity = 0.35, IsHitTestVisible = false };
            foreach (var d in new[] { "M520 40C430 60 400 120 330 130S220 110 170 170", "M520 120C460 130 430 180 380 200S300 230 250 290", "M500 0C470 40 480 90 440 120", "M330 130c-10 30 0 60-20 90" })
                deco.Children.Add(Ui.P(d, Ui.Deco, 3));
            foreach (var pt in new[] { new[] { 330.0, 130, 7 }, new[] { 170.0, 170, 5 }, new[] { 380.0, 200, 6 }, new[] { 250.0, 290, 4 }, new[] { 440.0, 120, 5 } })
            {
                var e = new Ellipse { Width = pt[2] * 2, Height = pt[2] * 2, Fill = Ui.HeaderLine };
                Canvas.SetLeft(e, pt[0] - pt[2]); Canvas.SetTop(e, pt[1] - pt[2]);
                deco.Children.Add(e);
            }
            g.Children.Add(deco);

            normalPanel = new StackPanel { Margin = new Thickness(40, 40, 40, 34) };
            g.Children.Add(normalPanel);

            var status = new StackPanel { Orientation = Orientation.Horizontal };
            statusDot = Ui.Square(Ui.Accent);
            statusText = Ui.T("", 13, Ui.StatusRed, FontWeights.Black);
            status.Children.Add(statusDot); status.Children.Add(statusText);
            normalPanel.Children.Add(status);

            h1 = Ui.T("", 46, Ui.Title, FontWeights.Normal, Ui.Display);
            h1.Margin = new Thickness(0, 18, 0, 0); h1.LineHeight = 54;
            normalPanel.Children.Add(h1);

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
            normalPanel.Children.Add(versionRow);

            // 모드팩 이름 줄
            packRow = Ui.T("", 14, Ui.Muted); packRow.Margin = new Thickness(0, 10, 0, 0);
            normalPanel.Children.Add(packRow);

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
            normalPanel.Children.Add(errorBox);

            steps = new StackPanel { Orientation = Orientation.Horizontal, Margin = new Thickness(0, 20, 0, 0) };
            string[] names = { "1 받기", "2 설치", "3 완료" };
            for (int i = 0; i < 3; i++)
            {
                stepBox[i] = new Border { Padding = new Thickness(12, 6, 12, 6), Margin = new Thickness(0, 0, 8, 0), BorderThickness = new Thickness(1), Child = Ui.T(names[i], 13, Ui.Dim, FontWeights.Bold) };
                steps.Children.Add(stepBox[i]);
            }
            normalPanel.Children.Add(steps);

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
            normalPanel.Children.Add(barWrap);

            warnBox = new Border { Background = Ui.RepBg, BorderBrush = Ui.HeaderLine, BorderThickness = new Thickness(1), Padding = new Thickness(16, 12, 16, 12), Margin = new Thickness(0, 16, 0, 0) };
            warnText = Ui.T("", 13, Ui.StatusRed); warnText.LineHeight = 20;
            warnBox.Child = warnText;
            normalPanel.Children.Add(warnBox);

            reportBox = new Border { Background = Ui.RepBg, BorderBrush = Ui.DisLine, BorderThickness = new Thickness(1), Padding = new Thickness(16, 12, 16, 12), Margin = new Thickness(0, 16, 0, 0) };
            var rp = new DockPanel();
            var tick = new Canvas { Width = 16, Height = 16, Margin = new Thickness(0, 1, 10, 0), VerticalAlignment = VerticalAlignment.Top };
            tick.Children.Add(Ui.P("M3 8.5l3 3 7-7", Ui.Text, 1.8));
            DockPanel.SetDock(tick, Dock.Left); rp.Children.Add(tick);
            reportText = Ui.T("", 13, Ui.RepText); rp.Children.Add(reportText);
            reportBox.Child = rp;
            normalPanel.Children.Add(reportBox);

            buttonRow = new Grid { Margin = new Thickness(0, 22, 0, 0) };
            buttonRow.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(2, GridUnitType.Star) });
            buttonRow.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(12) });
            buttonRow.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(1, GridUnitType.Star) });
            primary = new FlatButton("", true); secondary = new FlatButton("", false);
            Grid.SetColumn(secondary, 2);
            buttonRow.Children.Add(primary); buttonRow.Children.Add(secondary);
            primary.Click += () => OnPrimary();
            secondary.Click += () => OnSecondary();
            normalPanel.Children.Add(buttonRow);

            hint = Ui.T("", 13, Ui.Muted); hint.Margin = new Thickness(0, 16, 0, 0); hint.LineHeight = 20;
            normalPanel.Children.Add(hint);

            // ── 커스포지 설정 화면
            setupPanel = BuildSetup();
            setupPanel.Visibility = Visibility.Collapsed;
            g.Children.Add(setupPanel);
            return border;
        }

        TextBlock packRow;

        StackPanel BuildSetup()
        {
            var sp = new StackPanel { Margin = new Thickness(40, 40, 40, 34) };
            var status = new StackPanel { Orientation = Orientation.Horizontal };
            status.Children.Add(Ui.Square(Ui.Accent));
            status.Children.Add(Ui.T("커스포지 연동 설정", 13, Ui.StatusRed, FontWeights.Black));
            sp.Children.Add(status);
            var t = Ui.T("어느 모드팩에 설치할까요?", 40, Ui.Title, FontWeights.Normal, Ui.Display);
            t.Margin = new Thickness(0, 16, 0, 0); t.LineHeight = 48;
            sp.Children.Add(t);

            var fr = new DockPanel { Margin = new Thickness(0, 18, 0, 0) };
            var fl = Ui.T("커스포지 폴더 ", 13, Ui.Muted); DockPanel.SetDock(fl, Dock.Left); fr.Children.Add(fl);
            var ch = Ui.T("폴더 바꾸기", 13, Ui.Link, FontWeights.Bold); ch.Cursor = Cursors.Hand; DockPanel.SetDock(ch, Dock.Right);
            ch.HorizontalAlignment = HorizontalAlignment.Right; ch.MouseLeftButtonUp += (s, e) => BrowseFolder();
            fr.Children.Add(ch);
            setupFolder = Ui.T("", 13, Ui.Text); setupFolder.TextTrimming = TextTrimming.CharacterEllipsis;
            fr.Children.Add(setupFolder);
            sp.Children.Add(fr);

            var box = new Border { Background = Ui.HeaderBg, BorderBrush = Ui.Frame, BorderThickness = new Thickness(1), Margin = new Thickness(0, 12, 0, 0), Height = 232 };
            instanceList = new StackPanel();
            box.Child = new ScrollViewer { Content = instanceList, VerticalScrollBarVisibility = ScrollBarVisibility.Auto, Padding = new Thickness(6) };
            sp.Children.Add(box);

            setupConfirm = new FlatButton("확인", true);
            setupConfirm.Height = 56; setupConfirm.Margin = new Thickness(0, 18, 0, 0); setupConfirm.IsEnabled = false;
            setupConfirm.Click += () => ConfirmInstance();
            sp.Children.Add(setupConfirm);

            var h = Ui.T("커스포지에서 NeoForge 1.21.1 모드팩을 하나 만든 뒤 여기서 고르세요. 그 모드팩에 잠식과 필요한 모드가 설치돼요. (한 번만 고르면 돼요)", 13, Ui.Muted);
            h.Margin = new Thickness(0, 14, 0, 0); h.LineHeight = 20;
            sp.Children.Add(h);
            return sp;
        }

        void FillInstanceList()
        {
            instanceList.Children.Clear();
            picked = null; setupConfirm.IsEnabled = false;
            if (instances.Count == 0)
            {
                instanceList.Children.Add(new Border { Padding = new Thickness(14), Child = Ui.T("이 폴더에서 모드팩을 찾지 못했어요. 커스포지에서 NeoForge 1.21.1 모드팩을 만든 뒤 '폴더 바꾸기'로 다시 찾거나 새로고침하세요.", 13, Ui.Dim) });
                return;
            }
            foreach (var inst in instances)
            {
                var it = inst;
                var row = new Border { Padding = new Thickness(14, 10, 14, 10), Margin = new Thickness(2), BorderThickness = new Thickness(1), BorderBrush = Brushes.Transparent, Cursor = Cursors.Hand };
                var sp = new StackPanel();
                var top = new DockPanel();
                var nm = Ui.T(it.Name, 15, it.IsNeoForge121 ? Ui.Text : Ui.Dim, FontWeights.Bold);
                top.Children.Add(nm);
                sp.Children.Add(top);
                var sub = Ui.T((it.GameVersion ?? "?") + " · " + (it.Loader ?? "로더 모름") + (it.IsNeoForge121 ? "" : "  (NeoForge 1.21.1 아님)"), 12, it.IsNeoForge121 ? Ui.Muted : Ui.StatusRed);
                sub.Margin = new Thickness(0, 3, 0, 0);
                sp.Children.Add(sub);
                row.Child = sp;
                row.MouseLeftButtonUp += (s, e) =>
                {
                    picked = it;
                    foreach (Border b in instanceList.Children.OfType<Border>()) { b.BorderBrush = Brushes.Transparent; b.Background = Brushes.Transparent; }
                    row.BorderBrush = Ui.Accent; row.Background = Ui.HeroBg;
                    setupConfirm.IsEnabled = true;
                };
                instanceList.Children.Add(row);
            }
        }

        void LoadInstances(string dir)
        {
            cfDir = dir;
            setupFolder.Text = dir ?? "커스포지를 찾지 못했어요";
            instances = string.IsNullOrEmpty(dir) ? new List<CfInstance>() : Curseforge.List(dir);
            FillInstanceList();
        }

        void BrowseFolder()
        {
            using (var dlg = new WinForms.FolderBrowserDialog { Description = "커스포지 Instances 폴더 (…\\curseforge\\minecraft\\Instances)", ShowNewFolderButton = false })
            {
                if (!string.IsNullOrEmpty(cfDir) && Directory.Exists(cfDir)) dlg.SelectedPath = cfDir;
                if (dlg.ShowDialog() == WinForms.DialogResult.OK)
                {
                    var p = dlg.SelectedPath;
                    // Instances 폴더가 아니라 그 위를 골랐으면 맞춰 줌
                    if (Directory.Exists(Path.Combine(p, "minecraft", "Instances"))) p = Path.Combine(p, "minecraft", "Instances");
                    else if (Directory.Exists(Path.Combine(p, "Instances"))) p = Path.Combine(p, "Instances");
                    LoadInstances(p);
                }
            }
        }

        async void ConfirmInstance()
        {
            if (picked == null) return;
            if (!picked.IsNeoForge121)
            {
                var r = WinForms.MessageBox.Show("이 모드팩은 NeoForge 1.21.1 이 아니에요. 그래도 설치할까요? (잠식은 NeoForge 1.21.1 에서만 켜져요)", "잠식 런처", WinForms.MessageBoxButtons.OKCancel);
                if (r != WinForms.DialogResult.OK) return;
            }
            state.InstancePath = picked.Path; state.InstanceName = picked.Name; state.Version = null; state.Save();
            Log.Info("커스포지 모드팩 선택: " + picked.Name + " · " + picked.Path);
            await Refresh();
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
            var installed = state != null ? state.Version : null;
            var latest = manifest != null ? manifest.Version : null;
            bool hasNew = check != null && !check.UpToDate;
            if (notes.Count == 0) { notesPanel.Children.Add(Ui.T("내역을 불러오지 못했어요", 13, Ui.Dim)); return; }
            foreach (var n in notes.Take(30))
                notesPanel.Children.Add(NoteCard(n, hasNew && n.Version == latest, n.Version == installed));
        }

        void ShowAllNotes()
        {
            var w = new Window { Title = "업데이트 내역 — 잠식", Width = 640, Height = 720, Owner = this, WindowStartupLocation = WindowStartupLocation.CenterOwner, Background = Ui.AsideBg, FontFamily = Ui.Body, ResizeMode = ResizeMode.CanResize, Icon = Icon };
            var sp = new StackPanel { Margin = new Thickness(28, 24, 28, 24) };
            foreach (var n in notes)
            {
                var h = Ui.T(n.Title, 17, Ui.Title, FontWeights.Bold); h.Margin = new Thickness(0, 14, 0, 6);
                sp.Children.Add(h);
                foreach (var item in n.Items)
                {
                    if (!string.IsNullOrEmpty(item.Item1)) { var t = Ui.T(item.Item1, 14, Ui.Text, FontWeights.Bold); t.Margin = new Thickness(0, 4, 0, 2); sp.Children.Add(t); }
                    foreach (var l in item.Item2) { var t = Ui.T("- " + l, 13, Ui.Muted); t.Margin = new Thickness(14, 1, 0, 1); sp.Children.Add(t); }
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
            bool setup = m == Mode.CfSetup;
            setupPanel.Visibility = V(setup);
            normalPanel.Visibility = V(!setup);
            if (setup) return;

            string inst = state != null ? state.Version : null;
            string latest = manifest != null ? manifest.Version : null;
            errorBox.Visibility = V(m == Mode.Error || m == Mode.CfNotFound);
            steps.Visibility = V(m == Mode.Working || m == Mode.Error);
            reportBox.Visibility = V(m == Mode.Error && !string.IsNullOrEmpty(reportText.Text));
            warnBox.Visibility = V((m == Mode.Ready || m == Mode.Update || m == Mode.InstallNeeded) && check != null && !string.IsNullOrEmpty(check.LoaderWarning));
            if (warnBox.Visibility == Visibility.Visible) warnText.Text = check.LoaderWarning;
            versionRow.Visibility = V(m != Mode.Working && m != Mode.Error && m != Mode.Checking && m != Mode.CfNotFound);
            packRow.Visibility = V(state != null && !string.IsNullOrEmpty(state.InstanceName) && m != Mode.CfNotFound);
            packRow.Text = state != null && !string.IsNullOrEmpty(state.InstanceName) ? "모드팩: " + state.InstanceName : "";
            secondary.Visibility = V(m != Mode.Ready);
            Grid.SetColumnSpan(primary, m == Mode.Ready ? 3 : 1);
            primary.IsEnabled = true; secondary.IsEnabled = true; secondary.Primary = false;
            barWrap.Visibility = V(m == Mode.Working || m == Mode.InstallNeeded || m == Mode.Update || m == Mode.Ready);
            hint.Text = "";
            statusDot.Fill = Ui.Accent; statusText.Foreground = Ui.StatusRed;
            verInstalled.Text = string.IsNullOrEmpty(inst) ? "없음" : inst;
            bool showNew = (m == Mode.Update || m == Mode.InstallNeeded) && latest != null;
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
                    secondary.Text = "커스포지 열기"; secondary.IsEnabled = false;
                    break;
                case Mode.CfNotFound:
                    statusText.Text = "커스포지 못 찾음"; h1.Text = "커스포지를 찾지 못했어요";
                    primary.Text = "폴더 직접 고르기";
                    secondary.Text = "다시 찾기";
                    hint.Text = "커스포지를 설치하고 NeoForge 1.21.1 모드팩을 하나 만든 뒤 다시 찾아 주세요.";
                    break;
                case Mode.Offline:
                    statusText.Text = "연결 안 됨"; h1.Text = "업데이트를 확인하지 못했어요";
                    primary.Text = "다시 확인";
                    secondary.Text = "커스포지 열기"; secondary.IsEnabled = !string.IsNullOrEmpty(inst);
                    hint.Text = "인터넷 연결을 확인해 주세요.";
                    break;
                case Mode.InstallNeeded:
                    statusText.Text = "설치 필요"; h1.Text = "모드팩에 설치해야 해요";
                    SetBar(0, "설치 전");
                    primary.Text = "설치하기";
                    secondary.Text = "모드팩 바꾸기";
                    break;
                case Mode.Update:
                    statusText.Text = "새 업데이트 감지"; h1.Text = "업데이트를 받아야 해요";
                    SetBar(0, "받기 전");
                    primary.Text = "업데이트 받기";
                    secondary.Text = "모드팩 바꾸기";
                    break;
                case Mode.Working:
                    statusText.Text = "설치하는 중"; h1.Text = (latest ?? "") + " 버전을 넣는 중이에요";
                    primary.Text = "진행 중…"; primary.IsEnabled = false;
                    secondary.Text = "커스포지 열기"; secondary.IsEnabled = false;
                    hint.Text = "설치하는 동안 커스포지에서 이 모드팩을 실행하지 말아 주세요.";
                    break;
                case Mode.Ready:
                    statusDot.Fill = Ui.Outline; statusText.Foreground = Ui.Text;
                    statusText.Text = "최신 버전"; h1.Text = "준비됐어요";
                    SetBar(1, "설치 완료", "100%", Ui.BarDone);
                    primary.Text = "커스포지 열기";
                    hint.Text = "커스포지에서 '" + (state != null ? state.InstanceName : "") + "' 모드팩을 실행하면 돼요.";
                    break;
                case Mode.Error:
                    statusText.Text = "설치 실패"; h1.Text = "설치하지 못했어요";
                    primary.Text = "다시 시도";
                    secondary.Text = "오류 기록 보기";
                    break;
            }
            UpdateTrayText();
        }

        // ───────────────────────── 동작
        async Task Start()
        {
            // 모드팩이 정해져 있으면 바로 확인, 아니면 커스포지 설정부터
            if (state.HasInstance)
            {
                await Refresh();
                // 실행 시 자동 설치: 업데이트가 감지되면 버튼 클릭 없이 바로 설치
                if (check != null && !check.UpToDate && !working) await RunInstall();
            }
            else StartSetup();
        }

        void StartSetup()
        {
            var dir = Curseforge.FindInstancesDir();
            LoadInstances(dir);
            if (string.IsNullOrEmpty(dir)) { Render(Mode.CfNotFound); return; }
            Render(Mode.CfSetup);
        }

        async Task Refresh()
        {
            if (working) return;
            if (!state.HasInstance) { StartSetup(); return; }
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
                if (m == null) { check = null; await notesTask; working = false; Render(Mode.Offline); return; }

                check = await Task.Run(() => Updater.Check(m, state));
                await notesTask;
                working = false;
                if (check.UpToDate) Render(Mode.Ready);
                else Render(check.Installed ? Mode.Update : Mode.InstallNeeded);
                _ = Reporter.FlushPending();
                _ = ScanCrash();
                await noticeTask;
            }
            catch (Exception e)
            {
                working = false;
                Log.Error("확인 중 오류", e);
                await ShowError("업데이트를 확인하지 못했어요", e);
            }
            finally { ShowNotes(); }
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

        async Task ScanCrash()
        {
            try
            {
                var since = DateTime.Now.AddHours(-6);
                var crash = await Task.Run(() => Reporter.FindCrash(state.InstancePath, since));
                if (crash != null)
                {
                    Log.Info("게임 충돌 기록 발견 — 보냄");
                    var first = crash.Split('\n').FirstOrDefault(l => l.StartsWith("Description:")) ?? "게임 비정상 종료";
                    _ = Reporter.Send("게임 충돌", "게임 충돌: " + first.Replace("Description:", "").Trim(), crash);
                }
            }
            catch (Exception e) { Log.Error("충돌 기록 확인 실패", e); }
        }

        async void OnPrimary()
        {
            switch (mode)
            {
                case Mode.CfNotFound: BrowseFolderFromError(); break;
                case Mode.Offline: await Refresh(); break;
                case Mode.InstallNeeded:
                case Mode.Update:
                case Mode.Error: await RunInstall(); break;
                case Mode.Ready: OpenCurseforge(); break;
            }
        }

        void OnSecondary()
        {
            switch (mode)
            {
                case Mode.CfNotFound: StartSetup(); break;
                case Mode.Offline: OpenCurseforge(); break;
                case Mode.InstallNeeded:
                case Mode.Update: state.InstancePath = null; state.InstanceName = null; state.Save(); StartSetup(); break;
                case Mode.Error:
                    try { Process.Start(new ProcessStartInfo("notepad.exe", "\"" + Paths.LogFile + "\"") { UseShellExecute = true }); } catch { }
                    break;
            }
        }

        void BrowseFolderFromError() { StartSetup(); BrowseFolder(); if (instances.Count > 0) Render(Mode.CfSetup); }

        async Task RunInstall()
        {
            if (working) return;
            if (check == null || manifest == null) { await Refresh(); if (check == null) return; }
            working = true;
            reportText.Text = "";
            Render(Mode.Working);
            SetSteps(0); SetBar(0, "받는 중");
            installCts = new CancellationTokenSource();
            try
            {
                await Updater.Install(check, (stage, v, label) => Dispatcher.BeginInvoke(new Action(() =>
                {
                    if (stage == Stage.Download) { SetSteps(0); SetBar(v * 0.75, "받는 중 · " + label); }
                    else if (stage == Stage.Install) { SetSteps(1); SetBar(0.75 + v * 0.25, label); }
                    else { SetSteps(2); SetBar(1, "설치 완료", "100%"); }
                })), installCts.Token);
                working = false;
                check = await Task.Run(() => Updater.Check(manifest, state));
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
            var inst = state != null ? state.Version : null;
            var msg = title ?? (e is LauncherException ? e.Message : "알 수 없는 오류가 났어요");
            var sub = string.IsNullOrEmpty(inst) ? "다시 시도해 주세요." : "설치된 버전 " + inst + "은 그대로 남아 있어요. 다시 시도해 주세요.";
            reportText.Text = "";
            Render(Mode.Error, msg, sub);
            SetSteps(0);
            if (!report) return;
            reportText.Text = "오류 기록을 보내는 중…";
            reportBox.Visibility = Visibility.Visible;
            var n = await Reporter.Send("설치 실패", "설치 실패: " + msg, Reporter.Describe(e));
            reportText.Text = n.HasValue
                ? "오류 기록을 개발자에게 자동으로 보냈어요 · 접수 번호 #" + n.Value + " · 개인 정보(PC 사용자 이름 등)는 가리고 보냄"
                : "오류 기록을 저장해 두었어요 — 연결되면 개발자에게 자동으로 보내요 · 개인 정보(PC 사용자 이름 등)는 가리고 보냄";
        }

        void OpenCurseforge()
        {
            var exe = Curseforge.FindExe();
            try
            {
                if (exe != null) Process.Start(new ProcessStartInfo(exe) { UseShellExecute = true });
                else Process.Start(new ProcessStartInfo("curseforge://") { UseShellExecute = true });
            }
            catch (Exception e)
            {
                Log.Error("커스포지를 열지 못함", e);
                try { Process.Start(new ProcessStartInfo("https://www.curseforge.com/download/app") { UseShellExecute = true }); } catch { }
            }
            HideToTray();
        }

        // ───────────────────────── 화면 확인용 (자동 빌드가 상태별 그림을 찍음)
        public IEnumerable<Tuple<string, Action>> DemoStates(List<NoteEntry> list)
        {
            notes = list;
            var latest = list.Count > 0 ? list[0].Version : "0.067";
            var prev = list.Count > 1 ? list[1].Version : "0.066";
            var fake = new Manifest { Version = latest, NeoForge = "21.1.268", Mod = new FileEntry { File = "encroach-" + latest + ".jar" } };
            Action common = () => { manifest = fake; ShowNotices(null); ShowNotes(); reportText.Text = ""; };
            var fakeState = new State { InstancePath = "X", InstanceName = "포식", Version = latest };
            yield return Tuple.Create<string, Action>("1_준비됨", () => { state = fakeState; check = new CheckResult { Manifest = fake, State = fakeState }; common(); Render(Mode.Ready); });
            yield return Tuple.Create<string, Action>("2_업데이트", () => { var s = new State { InstancePath = "X", InstanceName = "포식", Version = prev }; state = s; check = new CheckResult { Manifest = fake, State = s }; check.NeedFiles.Add(fake.Mod); common(); Render(Mode.Update); });
            yield return Tuple.Create<string, Action>("3_설치_필요", () => { var s = new State { InstancePath = "X", InstanceName = "포식" }; state = s; check = new CheckResult { Manifest = fake, State = s }; check.NeedFiles.Add(fake.Mod); common(); Render(Mode.InstallNeeded); });
            yield return Tuple.Create<string, Action>("4_받는_중", () => { var s = new State { InstancePath = "X", InstanceName = "포식", Version = prev }; state = s; check = new CheckResult { Manifest = fake, State = s }; common(); Render(Mode.Working); SetSteps(0); SetBar(0.47 * 0.75, "받는 중 · 잠식"); });
            yield return Tuple.Create<string, Action>("5_오류", () => { var s = new State { InstancePath = "X", InstanceName = "포식", Version = prev }; state = s; check = new CheckResult { Manifest = fake, State = s }; common();
                reportText.Text = "오류 기록을 개발자에게 자동으로 보냈어요 · 접수 번호 #12 · 개인 정보(PC 사용자 이름 등)는 가리고 보냄";
                Render(Mode.Error, "모드 파일을 넣지 못했어요 — 게임·커스포지를 끄고 다시 시도해 주세요", "설치된 버전 " + prev + "은 그대로 남아 있어요. 다시 시도해 주세요."); SetSteps(0); });
            yield return Tuple.Create<string, Action>("6_커스포지_설정", () => {
                instances = new List<CfInstance> {
                    new CfInstance { Name = "포식", GameVersion = "1.21.1", Loader = "neoforge-21.1.268", LoaderVersion = "21.1.268", Path = "X" },
                    new CfInstance { Name = "Escape from MC", GameVersion = "1.20.1", Loader = "forge-47.2.0", LoaderVersion = "47.2.0", Path = "Y" },
                };
                cfDir = @"C:\Users\<사용자>\curseforge\minecraft\Instances"; setupFolder.Text = cfDir; FillInstanceList(); Render(Mode.CfSetup); });
            yield return Tuple.Create<string, Action>("7_공지_예시", () => { state = fakeState; check = new CheckResult { Manifest = fake, State = fakeState }; manifest = fake; ShowNotes(); ShowNotices(new List<Notice> { new Notice { Title = "(화면 확인용 예시 — 실제 공지 아님)", Body = "공지 칸에 글이 있으면 이렇게 보여요." } }); Render(Mode.Ready); });
        }

        // ───────────────────────── 알림 영역 · 창
        void SetupTray()
        {
            tray = new WinForms.NotifyIcon();
            try { tray.Icon = new System.Drawing.Icon(Application.GetResourceStream(new Uri("pack://application:,,,/assets/icon.ico")).Stream); }
            catch { tray.Icon = System.Drawing.SystemIcons.Application; }
            var menu = new WinForms.ContextMenuStrip();
            menu.Items.Add(new WinForms.ToolStripMenuItem("잠식 런처") { Enabled = false });
            trayVersion = new WinForms.ToolStripMenuItem("설치된 버전 -") { Enabled = false };
            menu.Items.Add(trayVersion); menu.Items.Add(new WinForms.ToolStripSeparator());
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
            var v = (state != null ? state.Version : null) ?? "-";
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
            if (!working && (mode == Mode.Ready || mode == Mode.Offline || mode == Mode.Update)) await Refresh();
        }

        protected override void OnClosing(System.ComponentModel.CancelEventArgs e)
        {
            if (!Program.Exiting) { e.Cancel = true; HideToTray(); return; }
            base.OnClosing(e);
        }
    }
}

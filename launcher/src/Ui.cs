using System;
using System.Linq;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media;
using System.Windows.Shapes;

namespace Encroach.Launcher
{
    /// <summary>B 시안(진홍) 색 · 글꼴 · 작은 부품.</summary>
    static class Ui
    {
        public static SolidColorBrush B(string hex)
        {
            var b = new SolidColorBrush((Color)ColorConverter.ConvertFromString(hex));
            b.Freeze();
            return b;
        }

        public static readonly Brush Bg = B("#0B0909"), Frame = B("#3A1A1C"), HeaderBg = B("#120C0C"), HeaderLine = B("#8E1B24"),
            Title = B("#F2E6D6"), Accent = B("#D7263D"), HeroBg = B("#140D0D"), HeroLine = B("#2A1517"), StatusRed = B("#FF5A5F"),
            Text = B("#E8DCCB"), Muted = B("#B3A291"), Dim = B("#9C8B7B"), BtnRed = B("#C21F32"), BtnRedHover = B("#D7263D"),
            BtnText = B("#FFF4EA"), Outline = B("#5A3335"), BarBg = B("#241415"), BarDone = B("#7A2A30"),
            DisBg = B("#1A1212"), DisLine = B("#3A2526"), DisText = B("#8A7A6C"), AsideBg = B("#0E0A0A"),
            ErrBg = B("#1E1011"), RepBg = B("#141010"), RepText = B("#C9B7A6"), NoteNew = B("#FF8A8E"), Deco = B("#6E1219"),
            HeadBtnBg = B("#170F0F"), HeadBtnFg = B("#C9B7A6"), Link = B("#FF6B6B");

        public static readonly FontFamily Body = new FontFamily("Malgun Gothic, Segoe UI");
        public static readonly FontFamily Display = LoadDisplay();
        /// <summary>제목 글꼴(Black Han Sans)을 런처 안에서 꺼내 씀. 없으면 맑은 고딕.</summary>
        static FontFamily LoadDisplay()
        {
            try
            {
                var asm = typeof(Ui).Assembly;
                var dir = System.IO.Path.Combine(Paths.Data, "fonts");
                System.IO.Directory.CreateDirectory(dir);
                var file = System.IO.Path.Combine(dir, "BlackHanSans-Regular.ttf");
                if (!System.IO.File.Exists(file))
                {
                    var info = Application.GetResourceStream(new Uri("/EncroachLauncher;component/assets/fonts/BlackHanSans-Regular.ttf", UriKind.Relative));
                    using (var f = System.IO.File.Create(file)) info.Stream.CopyTo(f);
                }
                var fam = new FontFamily(new Uri(dir.TrimEnd('\\') + "\\"), "./#Black Han Sans, Malgun Gothic");
                Log.Info("제목 글꼴: " + string.Join(",", Fonts.GetFontFamilies(new Uri(dir.TrimEnd('\\') + "\\")).Select(x => x.Source)));
                return fam;
            }
            catch (Exception e) { Log.Error("제목 글꼴을 불러오지 못함", e); return new FontFamily("Malgun Gothic"); }
        }

        public static TextBlock T(string text, double size, Brush fg, FontWeight? w = null, FontFamily font = null)
            => new TextBlock { Text = text, FontSize = size, Foreground = fg, FontWeight = w ?? FontWeights.Normal, FontFamily = font ?? Body, TextWrapping = TextWrapping.Wrap };

        /// <summary>글자 사이를 띄운 작은 제목 (CSS letter-spacing 대신).</summary>
        public static FrameworkElement Spaced(string text, double size, Brush fg, double gap)
        {
            var sp = new StackPanel { Orientation = Orientation.Horizontal };
            foreach (var ch in text)
            {
                var t = T(ch.ToString(), size, fg, FontWeights.Black);
                t.TextWrapping = TextWrapping.NoWrap;
                t.Margin = new Thickness(0, 0, ch == ' ' ? gap * 0.5 : gap, 0);
                sp.Children.Add(t);
            }
            return sp;
        }

        public static Rectangle Square(Brush fill, double s = 10) => new Rectangle { Width = s, Height = s, Fill = fill, Margin = new Thickness(1, 0, 10, 0), VerticalAlignment = VerticalAlignment.Center };

        public static System.Windows.Shapes.Path P(string data, Brush stroke, double thick, Brush fill = null)
            => new System.Windows.Shapes.Path { Data = Geometry.Parse(data), Stroke = stroke, StrokeThickness = thick, Fill = fill, StrokeStartLineCap = PenLineCap.Round, StrokeEndLineCap = PenLineCap.Round, StrokeLineJoin = PenLineJoin.Round };
    }

    /// <summary>시안의 버튼 (진홍 채움 / 테두리 / 막힘).</summary>
    class FlatButton : Border
    {
        public event Action Click;
        readonly TextBlock label;
        bool primary, hover;

        public FlatButton(string text, bool primary)
        {
            this.primary = primary;
            Height = 62;
            Cursor = Cursors.Hand;
            SnapsToDevicePixels = true;
            label = new TextBlock { Text = text, FontFamily = Ui.Body, HorizontalAlignment = HorizontalAlignment.Center, VerticalAlignment = VerticalAlignment.Center, TextAlignment = TextAlignment.Center };
            Child = label;
            MouseEnter += (s, e) => { hover = true; Apply(); };
            MouseLeave += (s, e) => { hover = false; Apply(); };
            MouseLeftButtonUp += (s, e) => { if (IsEnabled) Click?.Invoke(); };
            IsEnabledChanged += (s, e) => Apply();
            Apply();
        }

        public string Text { get => label.Text; set => label.Text = value; }
        public bool Primary { get => primary; set { primary = value; Apply(); } }

        void Apply()
        {
            if (!IsEnabled)
            {
                Background = Ui.DisBg; BorderBrush = Ui.DisLine; BorderThickness = new Thickness(1);
                label.Foreground = Ui.DisText; label.FontWeight = FontWeights.Bold; label.FontSize = primary ? 20 : 17;
                Cursor = Cursors.Arrow;
                return;
            }
            Cursor = Cursors.Hand;
            if (primary)
            {
                Background = hover ? Ui.BtnRedHover : Ui.BtnRed; BorderThickness = new Thickness(0);
                label.Foreground = Ui.BtnText; label.FontWeight = FontWeights.Black; label.FontSize = 20;
            }
            else
            {
                Background = hover ? Ui.HeadBtnBg : Brushes.Transparent; BorderBrush = Ui.Outline; BorderThickness = new Thickness(1);
                label.Foreground = Ui.Text; label.FontWeight = FontWeights.Bold; label.FontSize = 17;
            }
        }
    }

    /// <summary>머리줄의 44×44 아이콘 버튼.</summary>
    class HeadButton : Border
    {
        public event Action Click;
        public HeadButton(string pathData, string tip)
        {
            Width = 44; Height = 44; Margin = new Thickness(6, 0, 0, 0);
            Background = Ui.HeadBtnBg; BorderBrush = Ui.Frame; BorderThickness = new Thickness(1);
            Cursor = Cursors.Hand; ToolTip = tip;
            var p = Ui.P(pathData, Ui.HeadBtnFg, 1.6);
            Child = new Viewbox { Width = 14, Height = 14, Child = new Canvas { Width = 14, Height = 14, Children = { p } } };
            MouseEnter += (s, e) => Background = Ui.HeaderBg;
            MouseLeave += (s, e) => Background = Ui.HeadBtnBg;
            MouseLeftButtonUp += (s, e) => { e.Handled = true; Click?.Invoke(); };
            MouseLeftButtonDown += (s, e) => e.Handled = true;
        }
    }
}

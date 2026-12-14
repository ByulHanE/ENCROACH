import com.example.encroach.client.casino.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/**
 * 단말기 · 룰렛 머신 화면 미리보기 (게임 없이 TabletUi · MachineUi 를 그대로 Java2D 로 그림).
 * 글자 너비는 마인크래프트 기본 글꼴 규칙으로 잼 → 배치(정렬 · 잘림)가 게임과 같음. 엔티티는 실루엣으로 대신함.
 * javac -d out ... && java -cp out Preview <textures dir> <lang tsv> <out dir>
 */
public class Preview implements Gfx {
    final Graphics2D g; final int r; final Map<String, BufferedImage> tex = new HashMap<>(); final Map<String, String> lang; final String texDir;
    final Deque<AffineTransform> stack = new ArrayDeque<>(); final Deque<Shape> clips = new ArrayDeque<>(); final AffineTransform base;
    static Font FONT;

    Preview(Graphics2D g, int r, int ox, int oy, String texDir, Map<String, String> lang) {
        this.g = g; this.r = r; this.texDir = texDir; this.lang = lang;
        g.translate(ox, oy); g.scale(r, r); base = g.getTransform();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }
    static int a(int c) { return (c >>> 24); }
    static Color col(int c) { return new Color((c >> 16) & 255, (c >> 8) & 255, c & 255, a(c)); }
    public void fill(int x0, int y0, int x1, int y1, int c) { if (x1 <= x0 || y1 <= y0) return; g.setColor(col(c)); g.fill(new Rectangle2D.Float(x0, y0, x1 - x0, y1 - y0)); }
    public void gradV(int x0, int y0, int x1, int y1, int t, int b) { g.setPaint(new GradientPaint(0, y0, col(t), 0, y1, col(b))); g.fill(new Rectangle2D.Float(x0, y0, x1 - x0, y1 - y0)); }
    /** 마인크래프트 기본 글꼴 너비 (글자 + 1칸) */
    static int cw(char c) {
        if (c < 128) {
            switch (c) {
                case ' ': return 4; case '!': case '\'': case ',': case '.': case ':': case ';': case '|': case 'i': return 2;
                case '"': case '(': case ')': case '*': case 'I': case '[': case ']': case 't': case '{': case '}': return 4;
                case '<': case '>': case 'f': case 'k': return 5; case '`': case 'l': return 3; case '@': case '~': return 7;
                default: return 6;
            }
        }
        if (c == '·') return 2;
        if (c == '×' || c == '½' || c == '…') return 6;
        if (c == '■') return 7;
        if (c >= 0xAC00 && c <= 0xD7A3 || c >= 0x3130 && c <= 0x318F || c >= 0x3200 && c <= 0x32FF) return 9;
        return 9;
    }
    public int width(String s) { int w = 0; for (char c : s.toCharArray()) w += cw(c); return w; }
    public void text(String s, float x, float y, int c, float sc, boolean shadow) {
        AffineTransform t = g.getTransform();
        g.translate(x, y); g.scale(sc, sc);
        if (shadow) draw(s, 1, 1, (c & 0xFF000000) | ((c & 0xFCFCFC) >> 2));
        draw(s, 0, 0, c);
        g.setTransform(t);
    }
    void draw(String s, float x, float y, int c) {
        g.setColor(col(c)); g.setFont(FONT);
        float cx = x;
        for (char ch : s.toCharArray()) {
            String one = String.valueOf(ch);
            boolean wide = cw(ch) == 9;
            g.drawString(one, cx + (wide ? 0 : 0), y + (wide ? 7.5F : 7));
            cx += cw(ch);
        }
    }
    BufferedImage img(String n) {
        return tex.computeIfAbsent(n, k -> { try { return ImageIO.read(new File(texDir + "/" + k + ".png")); } catch (Exception e) { return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB); } });
    }
    final Map<String, BufferedImage> tinted = new HashMap<>();
    public void tex(String n, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int tint) {
        BufferedImage im = img(n);
        if (tint != 0xFFFFFFFF) {
            final BufferedImage src = im;
            im = tinted.computeIfAbsent(n + "#" + tint, k -> {
                BufferedImage o = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
                float tr = ((tint >> 16) & 255) / 255F, tg = ((tint >> 8) & 255) / 255F, tb = (tint & 255) / 255F, ta = a(tint) / 255F;
                for (int yy = 0; yy < src.getHeight(); yy++) for (int xx = 0; xx < src.getWidth(); xx++) {
                    int p = src.getRGB(xx, yy);
                    o.setRGB(xx, yy, ((int) (a(p) * ta) << 24) | ((int) (((p >> 16) & 255) * tr) << 16) | ((int) (((p >> 8) & 255) * tg) << 8) | (int) ((p & 255) * tb));
                }
                return o;
            });
        }
        int sx0 = Math.round(u0 * im.getWidth()), sy0 = Math.round(v0 * im.getHeight()), sx1 = Math.round(u1 * im.getWidth()), sy1 = Math.round(v1 * im.getHeight());
        AffineTransform t = g.getTransform();
        g.translate(x, y); g.scale(w / (sx1 - sx0), h / (sy1 - sy0));
        g.drawImage(im, 0, 0, sx1 - sx0, sy1 - sy0, sx0, sy0, sx1, sy1, null);
        g.setTransform(t);
    }
    public void tile(String n, int x, int y, int w, int h, int tw, int th, int tint) {
        BufferedImage im = img(n);
        g.setPaint(new TexturePaint(im, new Rectangle2D.Float(x, y, tw, th)));
        g.fill(new Rectangle2D.Float(x, y, w, h));
    }
    public void push() { stack.push(g.getTransform()); }
    public void pop() { g.setTransform(stack.pop()); }
    public void translate(float x, float y) { g.translate(x, y); }
    public void rotate(float rad) { g.rotate(rad); }
    public void scale(float s) { g.scale(s, s); }
    public void clip(int x0, int y0, int x1, int y1) {
        clips.push(g.getClip() == null ? new Rectangle(-99999, -99999, 999999, 999999) : g.getClip());
        AffineTransform t = g.getTransform(); g.setTransform(base);
        Shape prev = g.getClip(); Rectangle2D rr = new Rectangle2D.Float(x0, y0, x1 - x0, y1 - y0);
        if (prev != null) { Area ar = new Area(prev); ar.intersect(new Area(rr)); g.setClip(ar); } else g.setClip(rr);
        g.setTransform(t);
    }
    public void unclip() { AffineTransform t = g.getTransform(); g.setTransform(base); Shape s = clips.pop(); g.setClip(s instanceof Rectangle rc && rc.x == -99999 ? null : s); g.setTransform(t); }
    public boolean entity(String key, float x, float y, float s, int facing, float walk, boolean hurt) { return false; }
    public String tr(String key, Object... a) {
        String f = lang.getOrDefault(key, key);
        try { return String.format(f, a); } catch (Exception e) { return f; }
    }
    public void sound(String id, float pitch) {}

    // ==================================================================== 가짜 상태
    static N round(int no, long now, int phase, Object[] info, String r, List<N> mine) {
        long be = phase == 0 ? now + 20 * 42 : now - 40, pe = phase == 0 ? be + 400 : phase == 1 ? now + 160 : now - 10, e = pe + 200;
        N i = N.of(); for (int k = 0; k + 1 < info.length; k += 2) i.put((String) info[k], info[k + 1]);
        N rr = N.of().put("no", no).put("be", be).put("pe", pe).put("e", e).put("i", i).put("pool", 184200L).put("players", 7).put("mine", mine).put("bs", be - 20 * 90);
        if (r != null && phase >= 1) rr.put("r", r);
        return rr;
    }
    static N bet(String o, long a, double m) { return N.of().put("o", o).put("a", a).put("m", m); }
    static N state(int phHorse, int phArena, int phLadder) {
        long now = 240000;
        N games = N.of();
        games.put("roulette", N.of().put("open", true).put("odds", 100).put("min", 10L).put("max", 50000L).put("hist", List.of("17", "32", "0", "8", "21", "4", "11", "29", "36", "13", "5", "22")));
        games.put("horse", N.of().put("open", true).put("odds", 100).put("min", 10L).put("max", 50000L).put("hist", List.of("51:2", "50:5", "49:0", "48:3", "47:1"))
                .put("round", round(52, now, phHorse, new Object[]{"odds", new int[]{345, 520, 410, 260, 880, 610}, "coat", new int[]{0, 1, 2, 3, 4, 5}, "seed", 77L}, "3",
                        List.of(bet("h3", 1500, 2.6), bet("h0", 300, 3.45)))));
        games.put("arena_h", N.of().put("open", true).put("odds", 100).put("min", 10L).put("max", 50000L).put("hist", List.of("33:0", "32:1", "31:1"))
                .put("round", round(34, now, phArena, new Object[]{"a", "encroach:state_police_riot", "an", "진압 경찰", "b", "encroach:splitface", "bn", "갈라진 감염체", "odds", new int[]{172, 214}, "seed", 5L}, "1",
                        List.of(bet("a1", 2000, 2.14)))));
        games.put("arena_i", N.of().put("open", false).put("odds", 100).put("min", 10L).put("max", 50000L));
        games.put("ladder", N.of().put("open", true).put("odds", 100).put("min", 10L).put("max", 50000L).put("hist", List.of("80:L3E", "79:R4E", "78:L4O", "77:R3O"))
                .put("round", round(81, now, phLadder, new Object[]{"odds", new int[]{195, 390}}, "R3O", List.of(bet("O", 500, 1.95), bet("R3O", 200, 3.9)))));
        games.put("lotto", N.of().put("open", true).put("odds", 100).put("min", 100L).put("max", 20L).put("no", 23).put("draw", now + 20 * 201).put("sold", 41)
                .put("last", new int[]{3, 12, 19, 27, 38, 44}).put("mine", List.of(new int[]{4, 11, 23, 30, 37, 42}, new int[]{1, 7, 15, 22, 34, 45}, new int[]{2, 9, 18, 26, 31, 40})));
        return N.of().put("now", now).put("pts", 12450L).put("tickets", 37).put("rate", 100).put("fee", 10).put("bonus", 10).put("admin", true).put("games", games)
                .put("wins", List.of("생존자김씨|horse|26000", "Steve|roulette|3600", "박하사탕|lotto|200000"));
    }

    static Map<String, String> loadLang(String p) throws Exception {
        Map<String, String> m = new HashMap<>();
        for (String line : Files.readAllLines(Path.of(p), StandardCharsets.UTF_8)) { int t = line.indexOf('\t'); if (t > 0) m.put(line.substring(0, t), line.substring(t + 1)); }
        return m;
    }
    interface Setup { void apply(TabletUi u); }
    static BufferedImage tablet(String texDir, Map<String, String> lang, int r, N st, Setup s, int mx, int my) {
        int pad = 8 * r;
        BufferedImage im = new BufferedImage(TabletUi.TW * r + pad * 2, TabletUi.TH * r + pad * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = im.createGraphics(); g2.setColor(new Color(0x1C1C1C)); g2.fillRect(0, 0, im.getWidth(), im.getHeight());
        Preview p = new Preview(g2, r, pad, pad, texDir, lang);
        TabletUi u = new TabletUi(TabletUi.HOME);
        u.tick = 0; u.day = 128; u.clock = "21:43"; u.battery = 2;
        u.setData(st, 0);
        u.skipBoot(1_000_000);
        s.apply(u);
        u.render(p, mx, my, 1_000_000);
        g2.dispose();
        return im;
    }
    public static void main(String[] a) throws Exception {
        String texDir = a[0]; Map<String, String> lang = loadLang(a[1]); String out = a[2];
        FONT = new Font("Noto Sans CJK KR", Font.PLAIN, 1).deriveFont(9.5F);
        new File(out).mkdirs();
        int r = 2;
        Map<String, BufferedImage> shots = new LinkedHashMap<>();
        shots.put("1_home_ad", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.HOME; u.adOpen = true; }, -1, -1));
        shots.put("2_home", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.HOME; u.adOpen = false; }, 200, 120));
        shots.put("3_roulette", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.ROULETTE; u.rouletteOpt = "red"; u.amt = 2000; }, 300, 270));
        shots.put("4_horse", tablet(texDir, lang, r, state(1, 1, 2), u -> { u.page = TabletUi.HORSE; u.roundOpt = "h3"; }, -1, -1));
        shots.put("5_arena", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.ARENA; u.roundOpt = "a1"; }, -1, -1));
        shots.put("6_ladder", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.LADDER; u.roundOpt = "R3O"; }, -1, -1));
        shots.put("7_lotto", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.LOTTO; u.lottoPick.addAll(List.of(5, 14, 23, 41)); }, -1, -1));
        shots.put("8_wallet", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.WALLET; u.chargeN = 10; u.cashN = 3; }, -1, -1));
        shots.put("9_admin", tablet(texDir, lang, r, state(0, 1, 2), u -> { u.page = TabletUi.ADMIN; u.adminGame = "horse"; }, -1, -1));
        for (var e : shots.entrySet()) ImageIO.write(e.getValue(), "png", new File(out + "/" + e.getKey() + ".png"));
        // 머신
        int mr = 2, pad = 8 * mr;
        BufferedImage im = new BufferedImage(MachineUi.MW * mr + pad * 2, MachineUi.MH * mr + pad * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = im.createGraphics(); g2.setColor(new Color(0x1C1C1C)); g2.fillRect(0, 0, im.getWidth(), im.getHeight());
        Preview p = new Preview(g2, mr, pad, pad, texDir, lang);
        MachineUi m = new MachineUi();
        m.info = N.of().put("tickets", 37).put("min", 1).put("max", 64).put("odds", 100);
        m.tick = 1000; m.spinStart = 1000 - 70; m.result = 17; m.hist = new int[]{32, 0, 8, 21, 4, 11, 29, 36, 13, 5, 22, 17}; m.busy = true;
        m.render(p, 300, 190, 5000);
        g2.dispose(); ImageIO.write(im, "png", new File(out + "/10_machine.png"));
        System.out.println("ok");
    }
}

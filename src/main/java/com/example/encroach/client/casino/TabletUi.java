package com.example.encroach.client.casino;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * ㈜임도혁 전용 단말기 화면 내용 (배치 · 그리기 · 입력). 게임 밖에서도 돌아가게 마인크래프트 클래스를 쓰지 않음.
 *  켜짐(로고) → 로딩 → 메인(방송 띠 · 종목 타일 · 광고) → 룰렛 · 경마 · 로또 · 투기장 · 사다리 · 충전/환전 · 관리자
 *  설계 크기 528×328 (화면 504×304). 위 머리줄 20, 아래 바닥줄 12, 내용 488×266 — 모든 칸은 cols() 로 나눠 끝선이 맞음.
 */
public class TabletUi extends Kit {
    public static final int TW = 528, TH = 328, SX = 12, SY = 12, SW = 504, SH = 304;
    static final int CX = SX + 8, CY = SY + 24, CW = SW - 16, CB = SY + SH - 14, CH = CB - CY;
    public static final int HOME = 0, ROULETTE = 1, HORSE = 2, LOTTO = 3, ARENA = 4, LADDER = 5, WALLET = 6, ADMIN = 7;
    static final String[] PAGE_KEY = {"home", "roulette", "horse", "lotto", "arena", "ladder", "wallet", "admin"};
    static final String[] HORSES = {"번개발", "붉은갈기", "강철편자", "새벽바람", "흑요석", "들불"};
    static final String[] AD = {"ad_bonus", "ad_horse", "ad_lotto"};
    static final int[] AD_PAGE = {WALLET, HORSE, LOTTO};

    // ── 화면이 넣어 주는 것
    public Consumer<Map<String, Object>> sender = m -> {};
    public double tick;                      // 클라이언트 게임 시각 + partialTick
    public int day = 1;                      // 생존 일차
    public String clock = "00:00";
    public int battery = 3;                  // 0~4 칸
    // ── 상태
    public N data = N.EMPTY;
    double clientAtRecv; long serverAtRecv;
    public int page;
    final long bootMs, loadMs; long openedMs = -1;
    public boolean adOpen; public int adIdx; long adSince = -1;
    public long amt = 100;
    public String rouletteOpt = "red";
    public long spinStartMs = -1; public N spin; long shownPts = -1; boolean spinSounded;
    public String roundOpt = "";
    public int arenaTab;
    public final TreeSet<Integer> lottoPick = new TreeSet<>();
    public int chargeN = 1, cashN = 1;
    public String adminGame = "roulette"; public int adminNum = 0;
    final Deque<Object[]> toasts = new ArrayDeque<>();      // {글, 색, 끝 ms}

    public TabletUi(int startPage) {
        boolean full = startPage < 0;
        page = full ? HOME : startPage;
        bootMs = full ? 1700 : 400; loadMs = full ? 1800 : 600;
        adOpen = page == HOME;
    }

    /** 미리보기용: 켜짐 · 로딩 건너뛰기 */
    public void skipBoot(long now) { openedMs = now - 100000; adSince = now; }
    public void setData(N t, double clientTick) { data = t; clientAtRecv = clientTick; serverAtRecv = t.l("now"); }
    public boolean booting() { return openedMs < 0 || ms - openedMs < bootMs + loadMs; }
    double serverNow() { return serverAtRecv + (tick - clientAtRecv); }
    N game(String k) { return data.c("games").c(k); }
    long pts() { return data.l("pts"); }
    boolean admin() { return data.b("admin"); }
    void send(Map<String, Object> m) { sender.accept(m); }
    void send(String a) { send(new HashMap<>(Map.of("a", a))); }
    static Map<String, Object> act(String a, Object... kv) { Map<String, Object> m = new HashMap<>(); m.put("a", a); for (int i = 0; i + 1 < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]); return m; }
    void toast(String s, int c) { toasts.addLast(new Object[]{s, c, ms + 3500}); while (toasts.size() > 3) toasts.removeFirst(); }
    static String mmss(double ticks) { int s = Math.max(0, (int) Math.ceil(ticks / 20)); return String.format("%d:%02d", s / 60, s % 60); }
    static String odds(int o) { return String.format("×%.2f", o / 100.0); }

    /** 서버에서 새 상태가 옴 */
    public void accept(N t, Gfx gfx) {
        this.g = gfx;
        data = t; clientAtRecv = tick; serverAtRecv = t.l("now");
        if (t.has("err")) toast(tr("err." + t.s("err")), RUST);
        if (t.has("ok") && !t.s("ok").equals("roulette")) { g.sound("coin", 1.2F); toast(tr("ok." + t.s("ok")), MOSS); }
        if (t.has("spin")) { spin = t.c("spin"); spinStartMs = ms; spinSounded = false; g.sound("spin", 0.7F); }
        for (String s : t.strs("inbox")) {
            String[] p = s.split("\\|");
            if (p.length < 4) continue;
            String gn = tr("game." + p[1]);
            if (p[0].equals("win")) { toast(tr("win", gn, p[2], fmt(Long.parseLong(p[3]))), AMB); g.sound("win", 1.4F); }
            else toast(tr("lose", gn, p[2]), DIM);
        }
    }

    /** ESC: 내용 페이지 → 홈 (true = 처리함) */
    public boolean back() {
        if (booting()) return true;
        if (page == HOME && adOpen) return false;                                     // 광고는 X 로만 닫음 (ESC 는 화면을 닫음)
        if (page != HOME) { page = HOME; spin = null; return true; }
        return false;
    }

    // ==================================================================== 그리기
    public void render(Gfx gfx, int mouseX, int mouseY, long now) {
        begin(gfx, mouseX, mouseY, now);
        if (openedMs < 0) { openedMs = now; adSince = now; }
        body();
        g.clip(SX, SY, SX + SW, SY + SH);
        long el = now - openedMs;
        if (el < bootMs) boot(el);
        else if (el < bootMs + loadMs) loading(el - bootMs);
        else {
            g.fill(SX, SY, SX + SW, SY + SH, SCR);
            header();
            switch (page) {
                case ROULETTE -> roulette();
                case HORSE -> horse();
                case LOTTO -> lotto();
                case ARENA -> arena();
                case LADDER -> ladder();
                case WALLET -> wallet();
                case ADMIN -> adminPage();
                default -> home();
            }
            footer();
            if (page == HOME && adOpen) ad();
            toasts();
        }
        glass();
        g.unclip();
    }

    /** 단말기 몸통: 올리브 고무 범퍼 · 모서리 보호대 · 나사 · 절연 테이프 · 스텐실 각인 */
    void body() {
        int B = 0xFF3A3F2C, BD = 0xFF262A1C, BL = 0xFF4E543C;
        g.fill(4, 0, TW - 4, TH, BD); g.fill(0, 4, TW, TH - 4, BD); g.fill(2, 2, TW - 2, TH - 2, BD);
        g.fill(3, 1, TW - 3, TH - 1, B); g.fill(1, 3, TW - 1, TH - 3, B);
        g.fill(3, 1, TW - 3, 2, BL); g.fill(1, 3, 2, TH - 3, BL);                                    // 윗면 빛
        g.fill(3, TH - 2, TW - 3, TH - 1, 0xFF1C1F14);
        // 고무 결 (가로 줄)
        for (int y = 4; y < TH - 4; y += 3) { g.fill(3, y, 8, y + 1, 0xFF33382A); g.fill(TW - 8, y, TW - 3, y + 1, 0xFF33382A); }
        // 모서리 보호대 + 나사
        for (int[] c : new int[][]{{0, 0}, {TW - 22, 0}, {0, TH - 22}, {TW - 22, TH - 22}}) {
            g.fill(c[0] + 1, c[1] + 1, c[0] + 21, c[1] + 21, 0xFF22251A);
            g.fill(c[0] + 2, c[1] + 2, c[0] + 20, c[1] + 3, 0xFF33382A);
            int sx = c[0] + 9, sy = c[1] + 9;
            g.fill(sx, sy, sx + 4, sy + 4, 0xFF6A6C5C); g.fill(sx + 1, sy, sx + 3, sy + 4, 0xFF85877A); g.fill(sx, sy + 2, sx + 4, sy + 3, 0xFF3A3C30);
        }
        // 화면 테두리 (안쪽 그늘)
        g.fill(SX - 2, SY - 2, SX + SW + 2, SY + SH + 2, 0xFF0A0B07);
        g.fill(SX - 1, SY - 1, SX + SW + 1, SY + SH + 1, 0xFF151710);
        // 스텐실 각인 · 상태 불빛 · 전원 단추
        g.text("IDH-7", 26, TH - 9, 0xFF5E6448, 1, false);
        g.text("FIELD TERMINAL", 26 + w("IDH-7") + 6, TH - 9, 0xFF4C5238, 1, false);
        boolean blink = (ms / 600) % 2 == 0;
        g.fill(TW - 34, TH - 8, TW - 30, TH - 5, blink ? 0xFFE0A23C : 0xFF4A3A18);
        g.fill(TW - 60, 0, TW - 40, 2, 0xFF5A5E4A);
        g.fill(TW / 2 - 2, 4, TW / 2 + 2, 8, 0xFF0A0B07); g.fill(TW / 2 - 1, 5, TW / 2, 6, 0xFF3A4A5A); // 카메라
        // 절연 테이프 (왼쪽 위 모서리에 감아 둠)
        g.push(); g.translate(34, 3); g.rotate((float) Math.toRadians(-18)); g.tex("tape", -23, -6, 46, 13); g.pop();
    }

    /** 화면 유리: 때 · 금 · 주사선 · 반사 */
    void glass() {
        g.tile("scan", SX, SY, SW, SH, 1, 2, 0xFFFFFFFF);
        g.tex("grime", SX, SY, SW, SH);
        g.push(); g.translate(SX + 96, SY + SH); g.rotate((float) Math.PI); g.tex("crack", 0, 0, 96, 60); g.pop();
        g.fill(SX, SY, SX + SW, SY + 1, 0x14FFFFFF);
    }

    // ── 켜짐 · 로딩
    void boot(long el) {
        g.fill(SX, SY, SX + SW, SY + SH, 0xFF000000);
        float t = el / (float) bootMs;
        float a = clampF((t - 0.15F) / 0.45F, 0, 1);
        if (a <= 0) return;
        boolean flick = t < 0.5F && ((ms / 70) % 5 == 0);                                     // 낡은 화면이 켜지며 깜빡
        int cx = SX + SW / 2, cy = SY + SH / 2 - 22;
        int alpha = (int) (a * (flick ? 120 : 255));
        g.tex("logo_emblem", cx - 36, cy - 36, 72, 72, 0, 0, 1, 1, (alpha << 24) | 0xFFFFFF);
        float wa = clampF((t - 0.55F) / 0.35F, 0, 1);
        g.tex("logo_word", cx - 68, cy + 42, 136, 40, 0, 0, 1, 1, ((int) (wa * 255) << 24) | 0xFFFFFF);
    }
    void loading(long el) {
        g.fill(SX, SY, SX + SW, SY + SH, SCR);
        float t = clampF(el / (float) loadMs, 0, 1);
        float ease = (float) (1 - Math.pow(1 - t, 2));
        int cx = SX + SW / 2, cy = SY + SH / 2;
        g.tex("logo_emblem", cx - 24, cy - 62, 48, 48);
        int bw = 220, bx = cx - bw / 2, by = cy;
        tc((int) (ease * 100) + "%", cx, by - 12, AMB);
        well(bx - 2, by - 2, bw + 4, 12);
        int n = (int) (ease * 22);
        for (int k = 0; k < n; k++) g.fill(bx + k * 10, by, bx + k * 10 + 8, by + 8, k == n - 1 ? 0xFFF0C060 : AMB);   // 칸칸이 차는 막대
        tc(tr("load." + Math.min(3, (int) (t * 4))), cx, by + 16, DIM);
        tc(tr("company"), cx, SY + SH - 14, FAINT);
    }

    // ── 머리줄 (20) · 바닥줄 (12)
    void header() {
        g.gradV(SX, SY, SX + SW, SY + 20, 0xFF23271B, 0xFF16180F);
        g.fill(SX, SY + 20, SX + SW, SY + 21, AMB_D);
        int x = SX + 4;
        if (page != HOME) {
            button(x, SY + 2, 34, BH, "", NORMAL, () -> { page = HOME; spin = null; });
            arrow(x + 9, SY + 10, 4, -1, PAPER); t(tr("home"), x + 13, mid(SY + 2, BH), PAPER);
            x += 40;
        }
        g.tex("logo_emblem", x, SY + 2, 16, 16);
        g.tex("logo_word", x + 18, SY + 3, 50, 15);
        String title = page == HOME ? tr("brand") : tr("page." + PAGE_KEY[page]);
        ts(title, SX + SW / 2 - w(title) / 2, SY + 7, AMB);
        // 오른쪽: 시계 · 배터리 · 신호 · 포인트 · 관리자
        int rx = SX + SW - 5;
        tr_(clock, rx, SY + 7, PAPER); rx -= w(clock) + 6;
        g.outline(rx - 14, SY + 6, 13, 8, DIM); g.fill(rx - 1, SY + 8, rx, SY + 12, DIM);          // 배터리
        for (int k = 0; k < 4; k++) g.fill(rx - 12 + k * 3, SY + 8, rx - 10 + k * 3, SY + 12, k < battery ? (battery <= 1 ? RUST : MOSS) : 0xFF2A2D22);
        rx -= 20;
        for (int k = 0; k < 4; k++) g.fill(rx - 14 + k * 4, SY + 14 - (k + 1) * 2, rx - 11 + k * 4, SY + 14, k < 2 ? PAPER : 0xFF3A3D30);   // 신호 (약함)
        rx -= 20;
        long shown = spin != null && spinStartMs > 0 && ms - spinStartMs < RouletteAnim.SPIN_MS && shownPts >= 0 ? shownPts : pts();
        String p = fmt(shown) + " P";
        int pw = w(p) + 12;
        well(rx - pw, SY + 3, pw, 14);
        g.fill(rx - pw + 1, SY + 4, rx - pw + 3, SY + 16, AMB_D);
        ts(p, rx - pw + 7, SY + 7, AMB);
        rx -= pw + 4;
        if (admin()) { int aw = w("ADMIN") + 8; g.fill(rx - aw, SY + 4, rx, SY + 16, RUST_D); g.outline(rx - aw, SY + 4, aw, 12, RUST); t("ADMIN", rx - aw + 4, SY + 6, PAPER); }
    }
    void footer() {
        int y = SY + SH - 12;
        g.fill(SX, y, SX + SW, SY + SH, 0xFF0B0C07);
        g.fill(SX, y, SX + SW, y + 1, LINE);
        boolean live = (ms / 900) % 2 == 0;
        g.fill(SX + 5, y + 4, SX + 9, y + 8, live ? MOSS : MOSS_D);
        t(tr("footer", day), SX + 13, y + 3, FAINT);
        tr_(tr(page == HOME ? "esc_close" : "esc_back"), SX + SW - 6, y + 3, FAINT);
    }
    void toasts() {
        toasts.removeIf(t -> (long) t[2] < ms);
        int y = CY + 2;
        for (Object[] t : toasts) {
            String s = (String) t[0]; int c = (int) t[1];
            int w = w(s) + 16, x = SX + SW - 8 - w;
            g.fill(x, y, x + w, y + 16, EDGE); g.fill(x + 1, y + 1, x + w - 1, y + 15, 0xF0181A12);
            g.fill(x + 1, y + 1, x + 4, y + 15, c);
            ts(s, x + 9, y + 5, c);
            y += 18;
        }
    }

    // ==================================================================== 메인
    void home() {
        // 방송 띠
        int y = CY;
        well(CX, y, CW, 14);
        int lw = w(tr("onair")) + 10;
        g.fill(CX + 1, y + 1, CX + 1 + lw, y + 13, RUST_D); g.fill(CX + 1, y + 1, CX + 3, y + 13, RUST);
        t(tr("onair"), CX + 6, y + 4, PAPER);
        StringBuilder sb = new StringBuilder();
        for (String s : data.strs("wins")) {
            String[] p = s.split("\\|");
            if (p.length == 3) try { sb.append("   ■ ").append(tr("ticker", p[0], tr("game." + p[1]), fmt(Long.parseLong(p[2])))); } catch (Exception ignored) {}
        }
        if (sb.isEmpty()) sb.append("   ■ ").append(tr("ticker_empty"));
        String s = sb.toString();
        int tw = w(s);
        int off = (int) ((ms / 40) % (tw + CW));
        g.clip(CX + lw + 2, y, CX + CW - 1, y + 14);
        t(s, CX + CW - off, y + 4, AMB);
        g.unclip();
        // 타일
        List<Integer> tiles = new ArrayList<>(List.of(ROULETTE, HORSE, LOTTO, ARENA, LADDER, WALLET));
        if (admin()) tiles.add(ADMIN);
        int n = tiles.size(), ncol = n > 6 ? 4 : 3, rows = 2;
        int top = CY + 20;
        int[][] cx = cols(CX, CW, ncol, 6), ry = cols(top, CB - 4 - top, rows, 6);
        for (int i = 0; i < n; i++) tile(tiles.get(i), cx[0][i % ncol], ry[0][i / ncol], cx[1][i % ncol], ry[1][i / ncol], i);
        if (n < ncol * rows) notice(cx[0][n % ncol], ry[0][n / ncol], CX + CW - cx[0][n % ncol], ry[1][n / ncol]);
    }
    /** 빈 칸: 본사 알림판 (선전 문구 · 생존 일차) */
    void notice(int x, int y, int w, int h) {
        panel(x, y, w, h, 0xFF16180F);
        hazard(x + 1, y + 1, w - 2, 6, 0xFFB08A2A, 0xFF16140C);
        g.tex("logo_emblem", x + (w - 36) / 2, y + 12, 36, 36, 0, 0, 1, 1, 0xC0FFFFFF);
        int ty = y + 54;
        for (String line : wrap(tr("notice"), w - 14)) { tc(line, x + w / 2, ty, DIM); ty += 10; }
        String d = tr("notice.day", day);
        g.text(d, x + w / 2F - w(d), y + h - 24, AMB, 2, true);
    }
    void tile(int pg, int x, int y, int w, int h, int idx) {
        boolean ov = !adOpen && over(x, y, w, h);
        int ih = h - 26;
        g.fill(x, y, x + w, y + h, ov ? AMB : EDGE);
        // 그림: 5:3 → 칸이 더 좁으면 오른쪽을 기준으로 잘라 냄 (그림이 오른쪽에 몰려 있음)
        float aspect = (w - 2) / (float) ih, ta = 320 / 192F;
        float u0 = aspect < ta ? 1 - aspect / ta : 0, v1 = aspect > ta ? ta / aspect : 1;
        g.tex("tile_" + PAGE_KEY[pg], x + 1, y + 1, w - 2, ih, u0, 0, 1, v1, ov ? 0xFFFFFFFF : 0xFFD8D4C4);
        g.fill(x + 1, y + 1 + ih, x + w - 1, y + h - 1, 0xFF181A12);
        g.fill(x + 1, y + 1 + ih, x + w - 1, y + 2 + ih, ov ? AMB : AMB_D);
        String num = String.format("%02d", idx + 1);
        tr_(num, x + w - 6, y + ih + 6, ov ? AMB : FAINT);
        ts(fit(tr("page." + PAGE_KEY[pg]), w - 30), x + 7, y + ih + 6, ov ? AMB : PAPER);
        t(fit(status(pg), w - 12), x + 7, y + ih + 16, DIM);
        N gg = game(pg == ARENA ? "arena_h" : PAGE_KEY[pg]);
        if (pg <= LADDER && gg.has("open") && !gg.b("open")) {
            g.fill(x + 1, y + 1, x + w - 1, y + 1 + ih, 0xB0000000);
            int by = y + ih / 2 - 7;
            hazard(x + 1, by, w - 2, 14, 0xFFC09A30, 0xFF16140C);
            String c = tr("closed"); int cw = w(c) + 10;
            g.fill(x + (w - cw) / 2, by + 1, x + (w + cw) / 2, by + 13, 0xFF16140C);
            ts(c, x + (w - w(c)) / 2, by + 4, AMB);
        }
        if (!adOpen) hit(x, y, w, h, () -> { beep(); page = pg; roundOpt = ""; });
    }
    String status(int pg) {
        double now = serverNow();
        return switch (pg) {
            case ROULETTE -> tr("st.roulette");
            case HORSE, LADDER -> roundStatus(PAGE_KEY[pg], now);
            case ARENA -> roundStatus("arena_h", now);
            case LOTTO -> tr("st.lotto", game("lotto").i("no"), mmss(game("lotto").l("draw") - now));
            case WALLET -> tr("st.wallet", fmt(pts()));
            default -> tr("st.admin");
        };
    }
    String roundStatus(String gk, double now) {
        N r = game(gk).c("round");
        if (r.isEmpty()) return "";
        if (now < r.l("be")) return tr("st.bet", r.i("no"), mmss(r.l("be") - now));
        if (now < r.l("pe")) return tr("st.play", r.i("no"));
        return tr("st.result", r.i("no"));
    }

    /** 광고: 낡은 선전 포스터 (테이프로 붙임), 오른쪽 위 X 로 닫기, 누르면 해당 종목 */
    void ad() {
        if (ms - adSince > 5000) { adIdx = (adIdx + 1) % AD.length; adSince = ms; }
        g.fill(SX, SY + 21, SX + SW, SY + SH, 0xC0050604);
        hit(SX, SY, SW, SH, () -> {});                                                    // 광고가 떠 있는 동안 뒤 화면은 눌리지 않음 (닫기는 X 로만)
        int w = 320, h = 160, x = SX + (SW - w) / 2, y = SY + 21 + (SH - 21 - h - 20) / 2;
        g.fill(x - 3, y - 3, x + w + 3, y + h + 21, EDGE);
        g.fill(x - 2, y - 2, x + w + 2, y + h + 20, 0xFF1A1C14);
        g.tex(AD[adIdx], x, y, w, h);
        if (adIdx == 0) {                                                                   // 도장 자리에 보너스 % 찍기
            int b = data.i("bonus");
            String s = b > 0 ? "+" + b + "%" : tr("ad.used");
            g.push(); g.translate(x + 263, y + 127); g.rotate((float) Math.toRadians(-10));
            if (b > 0) g.text(s, -w(s), -7, 0xE0A0301E, 2, false); else g.text(s, -w(s) / 2F, -4, 0xE0A0301E, 1, false);
            g.pop();
        }
        for (int[] tp : new int[][]{{x + 18, y - 1, 20}, {x + w - 46, y - 2, -14}}) {
            g.push(); g.translate(tp[0], tp[1]); g.rotate((float) Math.toRadians(tp[2])); g.tex("tape", -23, -6, 46, 13); g.pop();
        }
        // 아래 줄: 광고 표시 · 점 · 닫기 안내
        int by = y + h + 4;
        g.fill(x, by - 2, x + w, by - 1, LINE);
        t(tr("ad.label"), x + 4, by + 3, DIM);
        for (int i = 0; i < AD.length; i++) { int dx = x + w / 2 - 14 + i * 10; g.fill(dx, by + 5, dx + 6, by + 9, i == adIdx ? AMB : FAINT); }
        tr_(tr("ad.hint"), x + w - 4, by + 3, FAINT);
        // 오른쪽 위 X
        int bx = x + w - 18, bY = y + 4;
        boolean ov = over(bx, bY, 14, 14);
        g.fill(bx, bY, bx + 14, bY + 14, EDGE); g.fill(bx + 1, bY + 1, bx + 13, bY + 13, ov ? RUST : 0xFF2A2C22);
        xMark(bx + 7, bY + 7, 3, PAPER);
        hit(bx - 2, bY - 2, 18, 18, () -> { beep(); adOpen = false; });
    }

    // ==================================================================== 공용
    /** 베팅 금액 판 (높이 54): 머리줄 · 금액 · 버튼 8개 · 한도 */
    int amountPanel(int x, int y, int w, String gk) {
        N gg = game(gk);
        long min = gg.l("min"), max = gg.l("max");
        amt = clamp(amt, Math.max(1, min), Math.max(min, max));
        panel(x, y, w, 54);
        t(tr("amount"), x + 7, y + 6, DIM);
        String v = fmt(amt) + " P";
        well(x + w - 7 - w(v) - 12, y + 3, w(v) + 12, 14); ts(v, x + w - 13 - w(v), y + 7, AMB);
        String[] lb = {"+10", "+100", "+1천", "+1만", "×2", "½", tr("maxbtn"), tr("reset")};
        Runnable[] rs = {() -> amt += 10, () -> amt += 100, () -> amt += 1000, () -> amt += 10000, () -> amt *= 2, () -> amt = Math.max(1, amt / 2),
                () -> amt = Math.max(min, Math.min(pts(), max)), () -> amt = min};
        int[][] c = cols(x + 5, w - 10, 8, 3);
        for (int i = 0; i < 8; i++) { final int k = i; button(c[0][i], y + 20, c[1][i], BH, lb[i], NORMAL, () -> rs[k].run()); }
        t(tr("limits", fmt(min), fmt(max), gg.i("odds")), x + 7, y + 41, FAINT);
        return y + 54;
    }
    /** 회차 줄 (높이 16): 회차 · 단계 · 참여. 반환 {단계 0 베팅·1 진행·2 결과, 진행 0~1} */
    double[] roundBar(String gk, int y) {
        N r = game(gk).c("round");
        double now = serverNow(), be = r.l("be"), pe = r.l("pe"), e = r.l("e");
        int ph = now < be ? 0 : now < pe ? 1 : 2;
        double u = ph == 0 ? 0 : ph == 1 ? (now - be) / Math.max(1, pe - be) : 1;
        well(CX, y, CW, 16);
        ts(tr("round", r.i("no")), CX + 7, y + 5, AMB);
        String st = ph == 0 ? tr("ph.bet", mmss(be - now)) : ph == 1 ? tr("ph.play") : tr("ph.result", mmss(e - now));
        int sc = ph == 0 ? MOSS : ph == 1 ? AMB : TEAL;
        int sw = w(st);
        g.fill(CX + CW / 2 - sw / 2 - 10, y + 6, CX + CW / 2 - sw / 2 - 6, y + 10, ph == 1 && (ms / 300) % 2 == 0 ? RUST : sc);
        t(st, CX + CW / 2 - sw / 2, y + 5, sc);
        tr_(tr("pool", r.i("players"), fmt(r.l("pool"))), CX + CW - 7, y + 5, DIM);
        if (ph == 0) {
            double total = Math.max(1, be - (r.c("i").has("bs") ? r.c("i").l("bs") : be - 20 * 90));
            g.fill(CX + 1, y + 14, CX + 1 + (int) ((CW - 2) * clampF((float) ((be - now) / total), 0, 1)), y + 15, MOSS);
        }
        return new double[]{ph, u};
    }
    /** 베팅 버튼 + 내 베팅 목록 (오른쪽 열) */
    void betColumn(String gk, int x, int y, int w, int bottom, Function<String, String> name) {
        double now = serverNow();
        N r = game(gk).c("round");
        boolean can = now < r.l("be") && game(gk).b("open");
        button(x, y, w, 22, can ? tr("bet") : tr("betclosed"), can ? PRIMARY : DISABLED, () -> placeBet(gk, roundOpt));
        int py = y + 26;
        panel(x, py, w, bottom - py);
        List<N> mine = r.nodes("mine");
        head(x, py, w, tr("mybets", mine.size()), AMB, null);
        int ly = py + 18;
        if (mine.isEmpty()) t(tr("nobets"), x + 8, ly, FAINT);
        for (int i = 0; i < mine.size() && ly + 9 <= bottom - 3; i++, ly += 11) {
            N b = mine.get(i);
            t(fit(name.apply(b.s("o")), w - 70), x + 8, ly, PAPER);
            tr_(fmt(b.l("a")) + "P " + String.format("×%.2f", b.d("m")), x + w - 7, ly, DIM);
        }
    }
    void placeBet(String gk, String opt) {
        if (opt.isEmpty()) { toast(tr("pickfirst"), RUST); return; }
        send(act("bet", "g", gk, "o", opt, "amt", amt));
    }
    /** 최근 결과 줄 */
    void histPanel(String gk, int x, int y, int w, int h, Function<String, String> f) {
        panel(x, y, w, h);
        t(tr("recent"), x + 7, mid(y, h), DIM);
        int cx = x + 7 + w(tr("recent")) + 8;
        for (String s : game(gk).strs("hist")) {
            String[] p = s.split(":", 2);
            if (p.length != 2) continue;
            String v; try { v = f.apply(p[1]); } catch (Exception e) { continue; }
            String lab = p[0] + tr("hround") + v;
            int bw = w(lab) + 8;
            if (cx + bw > x + w - 6) break;
            g.fill(cx, y + (h - 12) / 2, cx + bw, y + (h - 12) / 2 + 12, 0xFF24281C);
            t(lab, cx + 4, mid(y, h), PAPER);
            cx += bw + 3;
        }
    }

    // ==================================================================== 룰렛
    void roulette() {
        // 왼쪽: 휠 판
        int lx = CX, lw = 176;
        panel(lx, CY, lw, CH, 0xFF17150F);
        int R = 82, wx = lx + lw / 2, wy = CY + 10 + R;
        long el = spinStartMs < 0 ? Long.MAX_VALUE : ms - spinStartMs;
        double u = spin == null ? 1 : Math.min(1, el / (double) RouletteAnim.SPIN_MS);
        List<String> hist = game("roulette").strs("hist");
        int res = spin == null ? (hist.isEmpty() ? -1 : parse(hist.get(0))) : spin.i("n");
        double wa = spin == null ? (ms % 60000) / 60000.0 * Math.PI * 2 * 0.2 : RouletteAnim.wheel(u);
        for (int k = 4; k >= 1; k--) g.fill(wx - R - k, wy - R + 6 - k, wx + R + k, wy + R - 6 + k, 0x18000000);
        g.push(); g.translate(wx, wy); g.rotate((float) wa); g.tex("wheel", -R, -R, R * 2, R * 2, 0, 0, 1, 1, 0xFFD2C8B4); g.pop();
        if (res >= 0) {
            double ba = spin == null ? wa + RouletteAnim.pocketAngle(res) : RouletteAnim.ball(u, res);
            double br = (spin == null ? 0.70 : RouletteAnim.ballRadius(u)) * R;
            g.tex("ball", (float) (wx + Math.cos(ba) * br) - 3, (float) (wy + Math.sin(ba) * br) - 3, 6, 6);
        }
        g.fill(wx - 2, wy - R - 6, wx + 3, wy - R - 4, AMB); g.fill(wx - 1, wy - R - 4, wx + 2, wy - R - 1, AMB); g.fill(wx, wy - R - 1, wx + 1, wy - R + 1, AMB);
        if (spin != null && u >= 1) {
            long pay = spin.l("pay"); int n = spin.i("n");
            String msg = pay > 0 ? tr("r.win", n, fmt(pay)) : tr("r.lose", n);
            int bw = Math.min(lw - 12, w(msg) + 16);
            g.fill(wx - bw / 2, wy - 10, wx + bw / 2, wy + 10, EDGE); g.fill(wx - bw / 2 + 1, wy - 9, wx + bw / 2 - 1, wy + 9, 0xF0141610);
            g.outline(wx - bw / 2, wy - 10, bw, 20, pay > 0 ? AMB : RUST);
            ts(fit(msg, bw - 8), wx - Math.min(w(msg), bw - 8) / 2, wy - 3, pay > 0 ? AMB : PAPER);
            if (!spinSounded && el >= RouletteAnim.SPIN_MS) { spinSounded = true; g.sound(pay > 0 ? "win" : "lose", pay > 0 ? 1.2F : 0.6F); }
        }
        // 최근 12판 (2줄 × 6) + 색 통계
        int hy = wy + R + 10;
        g.fill(lx + 6, hy - 4, lx + lw - 6, hy - 3, LINE);
        t(tr("recent"), lx + 7, hy, DIM);
        int[][] hc = cols(lx + 7, lw - 14, 6, 3);
        int red = 0, blk = 0, zero = 0;
        for (int i = 0; i < Math.min(12, hist.size()); i++) {
            int n = parse(hist.get(i));
            if (n == 0) zero++; else if (RouletteAnim.red(n)) red++; else blk++;
            int cx = hc[0][i % 6], cy = hy + 12 + (i / 6) * 17, cw = hc[1][i % 6];
            g.fill(cx, cy, cx + cw, cy + 14, EDGE); g.fill(cx + 1, cy + 1, cx + cw - 1, cy + 13, rcol(n));
            if (i == 0) g.outline(cx, cy, cw, 14, AMB);
            String l = String.valueOf(n); t(l, cx + (cw - w(l)) / 2, cy + 4, PAPER);
        }
        String stat = tr("r.stat", red, blk, zero);
        t(fit(stat, lw - 14), lx + 7, CB - 13, FAINT);

        // 오른쪽: 베팅판
        int rx = lx + lw + 6, rw = CX + CW - rx;
        int boardH = 14 + 6 + 72 + 2 + 18 + 2 + 18 + 6;
        panel(rx, CY, rw, boardH, 0xFF15170F);
        head(rx, CY, rw, tr("board"), RUST, tr("r.mult"));
        int zw = 18, cw = (rw - 12 - zw - 2) / 12, gw = zw + 2 + cw * 12, gx = rx + (rw - gw) / 2, gy = CY + 20, ch = 24;
        cell(gx, gy, zw - 1, ch * 3 - 1, "0", R_GRN, "n0");
        for (int col = 0; col < 12; col++) for (int row = 0; row < 3; row++) {
            int n = col * 3 + (3 - row);
            cell(gx + zw + 2 + col * cw, gy + row * ch, cw - 1, ch - 1, String.valueOf(n), rcol(n), "n" + n);
        }
        int oy = gy + ch * 3 + 2, ox = gx + zw + 2, ow = cw * 12;
        String[][] o1 = {{"d1", tr("opt.d1")}, {"d2", tr("opt.d2")}, {"d3", tr("opt.d3")}};
        for (int i = 0; i < 3; i++) cell(ox + i * ow / 3, oy, ow / 3 - 1, 17, o1[i][1], 0xFF262A1C, o1[i][0]);
        String[] o2 = {"low", "even", "red", "black", "odd", "high"};
        for (int i = 0; i < 6; i++) cell(ox + i * ow / 6, oy + 20, ow / 6 - 1, 17, tr("opt." + o2[i]), o2[i].equals("red") ? R_RED : o2[i].equals("black") ? R_BLK : 0xFF262A1C, o2[i]);
        // 아래부터 쌓기: 돌리기 · 금액 · 선택 줄
        boolean spinning = spin != null && u < 1, open = game("roulette").b("open");
        int sy = CB - 22;
        button(rx, sy, rw, 22, spinning ? tr("r.spinning") : !open ? tr("closed") : tr("r.spin"), spinning || !open ? DISABLED : PRIMARY, () -> {
            shownPts = pts() - amt;
            send(act("roulette", "o", rouletteOpt, "amt", amt));
        });
        int ay = sy - 6 - 54;
        amountPanel(rx, ay, rw, "roulette");
        int iy = CY + boardH + (ay - CY - boardH) / 2 - 9;
        well(rx, iy, rw, 18);
        t(tr("pick"), rx + 7, iy + 6, DIM);
        ts(optName(rouletteOpt), rx + 9 + w(tr("pick")), iy + 6, PAPER);
        long win = (long) Math.floor(amt * mult(rouletteOpt) * game("roulette").i("odds") / 100.0);
        tr_(tr("r.expect", (int) mult(rouletteOpt), fmt(win)), rx + rw - 7, iy + 6, AMB);
    }
    static int parse(String s) { try { return Integer.parseInt(s); } catch (Exception e) { return 0; } }
    static double mult(String o) { return o.startsWith("n") ? 36 : o.startsWith("d") ? 3 : 2; }
    String optName(String o) { return o.startsWith("n") ? o.substring(1) : tr("opt." + o); }
    void cell(int x, int y, int w, int h, String label, int c, String opt) {
        boolean sel = rouletteOpt.equals(opt), ov = over(x, y, w, h);
        g.fill(x, y, x + w, y + h, c);
        g.fill(x, y, x + w, y + 1, 0x20FFFFFF);
        if (ov) g.fill(x, y, x + w, y + h, 0x28FFFFFF);
        if (sel) { g.outline(x, y, w, h, AMB); g.outline(x + 1, y + 1, w - 2, h - 2, AMB); }
        String s = fit(label, w - 2);
        t(s, x + (w - w(s) + 1) / 2, mid(y, h), sel ? AMB : PAPER);
        hit(x, y, w, h, () -> { beep(); rouletteOpt = opt; });
    }

    // ==================================================================== 경마
    void horse() {
        N r = game("horse").c("round");
        if (r.isEmpty()) { tc(tr("wait"), SX + SW / 2, CY + 60, DIM); return; }
        double[] ph = roundBar("horse", CY);
        N info = r.c("i");
        int[] od = info.ints("odds"), coat = info.ints("coat");
        int n = HORSES.length, winner = r.has("r") ? parse(r.s("r")) : -1;
        // 경주로: 흙길 + 무너진 건물 그림자 + 결승선
        int ty = CY + 20, lh = 18, th = lh * n + 4;
        panel(CX, ty, CW, th, 0xFF3A2E1E);
        int tx = CX + 2, tw = CW - 4, t0 = ty + 2;
        for (int i = 0; i < n; i++) {
            int ly = t0 + i * lh;
            g.fill(tx, ly, tx + tw, ly + lh, i % 2 == 0 ? 0xFF4A3A26 : 0xFF433522);
            g.fill(tx, ly + lh - 1, tx + tw, ly + lh, 0xFF2E2416);
            for (int k = (int) ((i * 37) % 23); k < tw; k += 23) g.fill(tx + k, ly + 4 + (k * 7 % (lh - 8)), tx + k + 2, ly + 5 + (k * 7 % (lh - 8)), 0xFF5A4830);   // 자갈
        }
        int finish = tx + tw - 26;
        for (int k = 0; k < lh * n; k += 3) g.fill(finish, t0 + k, finish + 3, t0 + k + 3, (k / 3) % 2 == 0 ? PAPER : 0xFF16140C);
        long seed = info.l("seed");
        g.clip(tx, t0, tx + tw, t0 + lh * n);
        for (int i = 0; i < n; i++) {
            double p = ph[0] == 0 ? 0 : horsePos(i, winner, seed, ph[1]);
            float x = (float) (tx + 30 + p * (finish - tx - 34));
            float y = t0 + (i + 1) * lh - 2;
            int c = coat.length > i ? coat[i] : i % 7;
            if (!g.entity("horse:" + i + ":" + c, x, y, lh * 0.5F, 1, ph[0] == 1 && p < 1 ? 1 : 0, false))
                g.tex("horse_icon", x - 11, y - 15, 22, 19, 0, 0, 1, 1, 0xFF000000 | HORSE_COL[i]);
        }
        g.unclip();
        for (int i = 0; i < n; i++) {                                                         // 번호 표 (경주로 왼쪽)
            int ly = t0 + i * lh;
            g.fill(tx, ly + 2, tx + 14, ly + lh - 2, i == winner && ph[0] == 2 ? AMB : 0xFF16140C);
            String s = String.valueOf(i + 1); t(s, tx + (14 - w(s)) / 2 + 1, mid(ly, lh), i == winner && ph[0] == 2 ? 0xFF16140C : AMB);
        }
        if (ph[0] == 2 && winner >= 0) banner(tr("h.winner", winner + 1, HORSES[winner]), SX + SW / 2, t0 + lh * n / 2);
        // 말 고르기 (3 × 2)
        int sy = ty + th + 4;
        int[][] c3 = cols(CX, CW, 3, GAP);
        for (int i = 0; i < n; i++) {
            final int k = i;
            int bx = c3[0][i % 3], bw = c3[1][i % 3], by = sy + (i / 3) * (BH + GAP);
            boolean sel = roundOpt.equals("h" + i);
            button(bx, by, bw, BH, "", sel ? SELECTED : NORMAL, () -> roundOpt = "h" + k);
            g.fill(bx + 5, by + 4, bx + 13, by + 12, 0xFF000000 | HORSE_COL[i]);
            t((i + 1) + ". " + HORSES[i], bx + 17, mid(by, BH), sel ? 0xFFF0F5DA : PAPER);
            tr_(odds(od.length > i ? od[i] : 0), bx + bw - 6, mid(by, BH), AMB);
        }
        // 아래: 금액 · 최근 / 베팅 · 내 베팅
        int by = sy + 2 * BH + GAP + 6, lw = CW - 6 - 160;
        amountPanel(CX, by, lw, "horse");
        histPanel("horse", CX, by + 58, lw, CB - by - 58, s -> String.valueOf(parse(s) + 1) + tr("h.no"));
        betColumn("horse", CX + lw + 6, by, 160, CB, o -> { int i = parse(o.substring(1)); return (i + 1) + ". " + HORSES[Math.min(5, i)]; });
    }
    static final int[] HORSE_COL = {0xD8D2C0, 0xB0703A, 0x6A3A1A, 0x8A8A80, 0x2E2C28, 0xB05A20};
    /** 말 위치 0~1 (우승마가 가장 먼저 결승) */
    static double horsePos(int i, int winner, long seed, double u) {
        Random r = new Random(seed * 31 + i);
        double finishAt = i == winner ? 0.84 : 0.88 + r.nextDouble() * 0.12;
        double wob = 0.03 * Math.sin(u * (6 + r.nextDouble() * 6) + r.nextDouble() * 6) * Math.min(1, u * 4) * (1 - u);
        double burst = (r.nextDouble() - 0.5) * 0.08 * Math.sin(Math.PI * Math.min(1, u / finishAt));
        return Math.max(0, Math.min(1, u / finishAt + wob + burst));
    }
    /** 가운데 결과 띠 */
    void banner(String s, int cx, int cy) {
        int bw = w(s) + 24;
        g.fill(cx - bw / 2, cy - 10, cx + bw / 2, cy + 10, EDGE); g.fill(cx - bw / 2 + 1, cy - 9, cx + bw / 2 - 1, cy + 9, 0xF0141610);
        g.outline(cx - bw / 2, cy - 10, bw, 20, AMB);
        g.fill(cx - bw / 2 + 1, cy - 9, cx - bw / 2 + 4, cy + 9, AMB);
        ts(s, cx - w(s) / 2 + 1, cy - 3, AMB);
    }

    // ==================================================================== 투기장
    void arena() {
        String gk = arenaTab == 0 ? "arena_h" : "arena_i";
        int[][] c2 = cols(CX, CW, 2, GAP);
        button(c2[0][0], CY, c2[1][0], BH, tr("arena.h"), arenaTab == 0 ? SELECTED : NORMAL, () -> { arenaTab = 0; roundOpt = ""; });
        button(c2[0][1], CY, c2[1][1], BH, tr("arena.i"), arenaTab == 1 ? SELECTED : NORMAL, () -> { arenaTab = 1; roundOpt = ""; });
        N r = game(gk).c("round");
        if (r.isEmpty()) { tc(tr("wait"), SX + SW / 2, CY + 60, DIM); return; }
        double[] ph = roundBar(gk, CY + BH + GAP);
        N info = r.c("i");
        int[] od = info.ints("odds");
        int winner = r.has("r") ? parse(r.s("r")) : -1;
        // 철망 우리 + 모래 바닥
        int fy = CY + BH + GAP + 20, fh = 118, fx = CX, fw = CW;
        panel(fx, fy, fw, fh, 0xFF1C1410);
        g.clip(fx + 2, fy + 2, fx + fw - 2, fy + fh - 2);
        g.gradV(fx + 2, fy + 2, fx + fw - 2, fy + fh - 14, 0xFF2A1C14, 0xFF140C08);
        g.tile("fence", fx + 2, fy + 2, fw - 4, fh - 16, 12, 12, 0xFFFFFFFF);                  // 철망 (마름모)
        g.fill(fx + 2, fy + fh - 14, fx + fw - 2, fy + fh - 2, 0xFF5A4630);
        for (int k = 0; k < fw; k += 9) g.fill(fx + k, fy + fh - 14 + (k * 5 % 9), fx + k + 3, fy + fh - 13 + (k * 5 % 9), 0xFF6E5838);
        for (int k = 0; k < 7; k++) { int bx = fx + 40 + k * 61 % (fw - 60), byy = fy + fh - 12 + (k % 3) * 3; g.fill(bx, byy, bx + 3 + k % 2, byy + 2, 0xFF6A1A12); }   // 핏자국
        long seed = info.l("seed");
        Fight f = fight(seed, winner);
        double u = ph[1];
        float hpA = 1, hpB = 1, lungeA = 0, lungeB = 0;
        if (ph[0] >= 1) for (int k = 0; k < f.t.length; k++) {
            if (u >= f.t[k]) { if (f.who[k] == 0) hpB -= f.dmg[k]; else hpA -= f.dmg[k]; }
            double d = u - f.t[k];
            if (d >= -0.03 && d < 0.02) { float l = (float) (1 - Math.abs(d + 0.005) / 0.03); if (f.who[k] == 0) lungeA = l; else lungeB = l; }
        }
        hpA = clampF(hpA, 0, 1); hpB = clampF(hpB, 0, 1);
        int cxA = fx + fw / 2 - 64 + (int) (lungeA * 30), cxB = fx + fw / 2 + 64 - (int) (lungeB * 30), floor = fy + fh - 10;
        if (!g.entity(info.s("a"), cxA, floor, 34, 1, lungeA, lungeB > 0.8F)) fighter(cxA, floor, 0xFF6A7A88, lungeB > 0.8F, 1);
        if (!g.entity(info.s("b"), cxB, floor, 34, -1, lungeB, lungeA > 0.8F)) fighter(cxB, floor, 0xFF8A4A30, lungeA > 0.8F, -1);
        g.unclip();
        hpBar(fx + 8, fy + 6, fw / 2 - 30, info.s("an"), hpA, od.length > 0 ? od[0] : 0, TEAL, false);
        hpBar(fx + fw / 2 + 22, fy + 6, fw / 2 - 30, info.s("bn"), hpB, od.length > 1 ? od[1] : 0, RUST, true);
        ts("VS", fx + fw / 2 - w("VS") / 2, fy + 12, AMB);
        if (ph[0] == 2 && winner >= 0) banner(tr("a.winner", winner == 0 ? info.s("an") : info.s("bn")), fx + fw / 2, fy + fh / 2);
        // 고르기
        int sy = fy + fh + 4;
        for (int i = 0; i < 2; i++) {
            final String k = "a" + i;
            String nm = i == 0 ? info.s("an") : info.s("bn");
            boolean sel = roundOpt.equals(k);
            button(c2[0][i], sy, c2[1][i], BH, "", sel ? SELECTED : NORMAL, () -> roundOpt = k);
            g.fill(c2[0][i] + 5, sy + 4, c2[0][i] + 9, sy + 12, i == 0 ? TEAL : RUST);
            t((i == 0 ? "A  " : "B  ") + nm, c2[0][i] + 13, mid(sy, BH), sel ? 0xFFF0F5DA : PAPER);
            tr_(odds(od.length > i ? od[i] : 0), c2[0][i] + c2[1][i] - 6, mid(sy, BH), AMB);
        }
        int by = sy + BH + 6, lw = CW - 6 - 160;
        amountPanel(CX, by, lw, gk);
        histPanel(gk, CX, by + 58, lw, CB - by - 58, s -> s.equals("0") ? "A" : "B");
        betColumn(gk, CX + lw + 6, by, 160, CB, o -> o.equals("a0") ? "A  " + info.s("an") : "B  " + info.s("bn"));
    }
    /** 엔티티를 못 그릴 때 대신 그리는 사람 모양 실루엣 */
    void fighter(int x, int floor, int c, boolean hurt, int dir) {
        int col = hurt ? 0xFFB03020 : c;
        g.fill(x - 4, floor - 40, x + 4, floor - 32, col);               // 머리
        g.fill(x - 6, floor - 31, x + 6, floor - 16, col);               // 몸
        g.fill(x - 6 + dir * 9, floor - 30, x - 2 + dir * 9, floor - 27, col);   // 뻗은 팔
        g.fill(x - 9 * dir - (dir > 0 ? 0 : 3), floor - 30, x - 9 * dir + (dir > 0 ? 3 : 0), floor - 20, col);
        g.fill(x - 5, floor - 16, x - 1, floor, col); g.fill(x + 1, floor - 16, x + 5, floor, col);
    }
    void hpBar(int x, int y, int w, String name, float hp, int od, int c, boolean right) {
        if (right) { tr_(name, x + w, y, PAPER); t(odds(od), x, y, AMB); }
        else { ts(name, x, y, PAPER); tr_(odds(od), x + w, y, AMB); }
        well(x, y + 10, w, 7);
        int fw = (int) ((w - 2) * hp);
        int col = hp > 0.5F ? c : hp > 0.2F ? AMB : RUST;
        if (right) g.fill(x + w - 1 - fw, y + 11, x + w - 1, y + 16, col); else g.fill(x + 1, y + 11, x + 1 + fw, y + 16, col);
        for (int k = 1; k < 10; k++) g.fill(x + k * w / 10, y + 11, x + k * w / 10 + 1, y + 16, 0x60000000);
    }
    record Fight(double[] t, int[] who, float[] dmg) {}
    static Fight fight(long seed, int winner) {
        Random r = new Random(seed);
        int n = 8 + r.nextInt(5);
        double[] t = new double[n]; int[] who = new int[n]; float[] dmg = new float[n];
        int w = Math.max(0, winner), l = 1 - w;
        float leftW = 0.25F + r.nextFloat() * 0.45F;
        int onL = 0, onW = 0;
        for (int k = 0; k < n; k++) { t[k] = 0.06 + 0.82 * k / (n - 1); who[k] = k == n - 1 ? w : (r.nextFloat() < 0.55F ? w : l); if (who[k] == w) onL++; else onW++; }
        for (int k = 0; k < n; k++) dmg[k] = who[k] == w ? 1.0F / Math.max(1, onL) : (1 - leftW) / Math.max(1, onW);
        return new Fight(t, who, dmg);
    }

    // ==================================================================== 사다리
    void ladder() {
        N r = game("ladder").c("round");
        if (r.isEmpty()) { tc(tr("wait"), SX + SW / 2, CY + 60, DIM); return; }
        double[] ph = roundBar("ladder", CY);
        String res = r.s("r");
        // 왼쪽: 사다리 판 (그을린 철판)
        int px = CX, py = CY + 20, pw = 170, phh = CB - py;
        panel(px, py, pw, phh, 0xFF181A14);
        int lx = px + 42, rx = px + pw - 42, top = py + 26, bot = py + phh - 72;
        tag(lx, py + 8, tr("left"), 0xFF4A6878); tag(rx, py + 8, tr("right"), RUST_D);
        boolean done = ph[0] == 2 && res.length() == 3;
        boolean endOdd = done && res.charAt(2) == 'O';
        tag(lx, bot + 6, tr("odd"), done && endOdd ? AMB_D : 0xFF4A6878); tag(rx, bot + 6, tr("even"), done && !endOdd ? AMB_D : RUST_D);
        g.fill(lx - 1, top, lx + 2, bot, 0xFFB8B0A0); g.fill(rx - 1, top, rx + 2, bot, 0xFFB8B0A0);
        if (ph[0] >= 1 && res.length() == 3) {
            boolean startL = res.charAt(0) == 'L'; int lines = res.charAt(1) - '0';
            int[] ry = new int[lines];
            for (int k = 0; k < lines; k++) ry[k] = top + (k + 1) * (bot - top) / (lines + 1);
            for (int y2 : ry) g.fill(lx, y2 - 1, rx, y2 + 2, 0xFFB8B0A0);
            double u = ph[0] == 2 ? 1 : ph[1];
            List<int[]> pts = new ArrayList<>();
            int cx = startL ? lx : rx; pts.add(new int[]{cx, top});
            for (int y2 : ry) { pts.add(new int[]{cx, y2}); cx = cx == lx ? rx : lx; pts.add(new int[]{cx, y2}); }
            pts.add(new int[]{cx, bot});
            double total = 0; for (int k = 1; k < pts.size(); k++) total += Math.abs(pts.get(k)[0] - pts.get(k - 1)[0]) + Math.abs(pts.get(k)[1] - pts.get(k - 1)[1]);
            double go = u * total;
            int bx = pts.get(0)[0], byy = pts.get(0)[1];
            for (int k = 1; k < pts.size(); k++) {
                int[] a = pts.get(k - 1), b = pts.get(k);
                double seg = Math.abs(b[0] - a[0]) + Math.abs(b[1] - a[1]), tt = Math.min(1, go / Math.max(1, seg));
                int qx = (int) (a[0] + (b[0] - a[0]) * tt), qy = (int) (a[1] + (b[1] - a[1]) * tt);
                g.fill(Math.min(a[0], qx) - 1, Math.min(a[1], qy) - 1, Math.max(a[0], qx) + 2, Math.max(a[1], qy) + 2, AMB);
                bx = qx; byy = qy; go -= seg; if (go <= 0) break;
            }
            g.fill(bx - 3, byy - 3, bx + 4, byy + 4, EDGE); g.fill(bx - 2, byy - 2, bx + 3, byy + 3, 0xFFF4CD7A);
        } else {
            for (int k = 0; k < 4; k++) { int yy = top + (k + 1) * (bot - top) / 5; for (int x = lx + 4; x < rx - 2; x += 6) g.fill(x, yy, x + 3, yy + 1, 0xFF3A3D30); }
            String q = "?"; g.text(q, (lx + rx) / 2F - w(q), (top + bot) / 2F - 8, FAINT, 2, false);
        }
        // 결과 (판 아래 칸)
        int ry0 = bot + 24;
        well(px + 6, ry0, pw - 12, 16);
        String rs = done ? tr("l.result", ladderName(res)) : ph[0] == 1 ? tr("ph.play") : tr("l.wait");
        String rf = fit(rs, pw - 20);
        ts(rf, px + (pw - w(rf)) / 2, ry0 + 5, done ? AMB : DIM);
        // 오른쪽: 고르기 · 금액 · 베팅
        int bx = px + pw + 6, bw = CX + CW - bx;
        int[] od = r.c("i").ints("odds");
        String o1 = od.length > 0 ? odds(od[0]) : "", o2 = od.length > 1 ? odds(od[1]) : "";
        int y = py;
        sub(bx, y, bw, tr("l.single"), o1); y += 14;
        String[][] single = {{"L", tr("left")}, {"3", tr("l3")}, {"O", tr("odd")}, {"R", tr("right")}, {"4", tr("l4")}, {"E", tr("even")}};
        int[][] c3 = cols(bx, bw, 3, GAP);
        for (int i = 0; i < 6; i++) { final String k = single[i][0]; button(c3[0][i % 3], y + (i / 3) * (BH + GAP), c3[1][i % 3], BH, single[i][1], roundOpt.equals(k) ? SELECTED : NORMAL, () -> roundOpt = k); }
        y += 2 * (BH + GAP) + 4;
        sub(bx, y, bw, tr("l.combo"), o2); y += 14;
        String[] combo = {"L3E", "L4O", "R3O", "R4E"};
        int[][] c4 = cols(bx, bw, 4, GAP);
        for (int i = 0; i < 4; i++) { final String k = combo[i]; button(c4[0][i], y, c4[1][i], BH, ladderShortSp(k), roundOpt.equals(k) ? SELECTED : NORMAL, () -> roundOpt = k); }
        y += BH + 8;
        amountPanel(bx, y, bw, "ladder");
        y += 58;
        betColumn("ladder", bx, y, bw, CB, this::ladderOpt);
        histPanel("ladder", px + 6, CB - 26, pw - 12, 20, this::ladderShort);
    }
    String ladderShortSp(String r) { return r.length() != 3 ? r : (r.charAt(0) == 'L' ? tr("left") : tr("right")) + " " + r.charAt(1) + " " + (r.charAt(2) == 'O' ? tr("odd") : tr("even")); }
    void sub(int x, int y, int w, String label, String right) {
        g.fill(x, y + 4, x + 3, y + 8, AMB);
        t(label, x + 7, y + 2, DIM);
        if (!right.isEmpty()) tr_(right, x + w, y + 2, AMB);
        g.fill(x + 10 + w(label), y + 6, x + w - (right.isEmpty() ? 0 : w(right) + 6), y + 7, LINE);
    }
    void tag(int cx, int y, String s, int c) { int tw = Math.max(18, w(s) + 8); g.fill(cx - tw / 2, y, cx + tw / 2, y + 14, EDGE); g.fill(cx - tw / 2 + 1, y + 1, cx + tw / 2 - 1, y + 13, c); t(s, cx - w(s) / 2, y + 4, PAPER); }
    String ladderOpt(String o) { return o.length() == 3 ? ladderName(o) : switch (o) { case "L" -> tr("left"); case "R" -> tr("right"); case "3" -> tr("l3"); case "4" -> tr("l4"); case "O" -> tr("odd"); default -> tr("even"); }; }
    String ladderName(String r) {
        if (r.length() != 3) return r;
        return (r.charAt(0) == 'L' ? tr("left") : tr("right")) + " · " + (r.charAt(1) == '3' ? tr("l3") : tr("l4")) + " · " + (r.charAt(2) == 'O' ? tr("odd") : tr("even"));
    }
    String ladderShort(String r) { return r.length() != 3 ? r : (r.charAt(0) == 'L' ? tr("left") : tr("right")) + r.charAt(1) + (r.charAt(2) == 'O' ? tr("odd") : tr("even")); }

    // ==================================================================== 로또
    void lotto() {
        N lo = game("lotto");
        double now = serverNow();
        well(CX, CY, CW, 16);
        ts(tr("lotto.no", lo.i("no")), CX + 7, CY + 5, AMB);
        String dr = tr("lotto.draw", mmss(lo.l("draw") - now));
        t(dr, CX + CW / 2 - w(dr) / 2, CY + 5, MOSS);
        tr_(tr("lotto.sold", lo.i("sold")), CX + CW - 7, CY + 5, DIM);
        // 왼쪽: 번호판
        int lx = CX, ly = CY + 20, lw = 236, lh = CB - ly;
        panel(lx, ly, lw, lh);
        head(lx, ly, lw, tr("lotto.pickhead"), AMB, lottoPick.size() + " / 6");
        int cw = 25, ch = 25, gx = lx + (lw - cw * 9) / 2, gy = ly + 20;
        for (int n = 1; n <= 45; n++) {
            int x = gx + ((n - 1) % 9) * cw, y = gy + ((n - 1) / 9) * ch;
            boolean sel = lottoPick.contains(n); final int k = n;
            if (over(x, y, cw, ch)) g.fill(x, y, x + cw, y + ch, 0x20FFFFFF);
            lball(x + 1, y + 1, 23, n, !sel);
            hit(x, y, cw, ch, () -> { beep(); if (!lottoPick.remove(k) && lottoPick.size() < 6) lottoPick.add(k); });
        }
        int by = gy + 5 * ch + 4;
        int[][] c2 = cols(lx + 6, lw - 12, 2, GAP);
        button(c2[0][0], by, c2[1][0], BH, tr("lotto.auto"), NORMAL, () -> { lottoPick.clear(); Random r = new Random(); while (lottoPick.size() < 6) lottoPick.add(1 + r.nextInt(45)); });
        button(c2[0][1], by, c2[1][1], BH, tr("reset"), NORMAL, lottoPick::clear);
        int y = by + BH + 6;
        sub(lx + 8, y, lw - 16, tr("lotto.last"), ""); y += 14;
        int[] last = lo.ints("last");
        int bx0 = lx + (lw - 6 * 26 + 4) / 2;
        for (int i = 0; i < last.length && i < 6; i++) lball(bx0 + i * 26, y, 22, last[i], false);
        y += 30;
        for (String line : wrap(tr("lotto.rule", lo.i("odds")), lw - 16)) { if (y + 8 > CB - 3) break; t(line, lx + 8, y, FAINT); y += 10; }
        // 오른쪽: 고른 번호 · 사기 · 내 표
        int rx = lx + lw + 6, rw = CX + CW - rx;
        panel(rx, ly, rw, lh);
        head(rx, ly, rw, tr("lotto.myhead"), MOSS, null);
        int sx = rx + (rw - 6 * 30 + 4) / 2;
        Iterator<Integer> it = lottoPick.iterator();
        for (int i = 0; i < 6; i++) {
            int x = sx + i * 30, yy = ly + 22;
            if (it.hasNext()) lball(x, yy, 26, it.next(), false);
            else { g.tex("lotto_ball", x, yy, 26, 26, 0, 0, 1, 1, 0xFF2A2D22); tc("?", x + 13, yy + 10, FAINT); }
        }
        boolean can = lottoPick.size() == 6 && lo.b("open");
        button(rx + 8, ly + 56, rw - 16, 22, tr("lotto.buy", fmt(lo.l("min"))), can ? PRIMARY : DISABLED,
                () -> send(act("lotto", "n", lottoPick.stream().mapToInt(Integer::intValue).toArray())));
        List<int[]> mine = lo.intLists("mine");
        int my2 = ly + 86;
        sub(rx + 8, my2, rw - 16, tr("lotto.mine", mine.size(), fmt(lo.l("max"))), "");
        my2 += 16;
        for (int k = 0; k < mine.size() && my2 + 15 <= CB - 4; k++, my2 += 17) {
            int[] v = mine.get(k);
            g.fill(rx + 8, my2, rx + rw - 8, my2 + 15, k % 2 == 0 ? 0xFF16180F : 0xFF1A1D14);
            t(String.valueOf((char) ('A' + k % 26)), rx + 13, my2 + 4, DIM);
            for (int j = 0; j < v.length; j++) lball(rx + 26 + j * 20, my2 - 1, 17, v[j], false);
        }
        if (mine.isEmpty()) t(tr("lotto.none"), rx + 10, my2 + 2, FAINT);
    }

    // ==================================================================== 충전 · 환전
    void wallet() {
        int rate = data.i("rate"), fee = data.i("fee"), bonus = data.i("bonus"), tickets = data.i("tickets");
        panel(CX, CY, CW, 44);
        t(tr("w.have"), CX + 8, CY + 7, DIM);
        big(fmt(pts()) + " P", CX + 8, CY + 20, AMB);
        String tk = tr("w.tickets", tickets);
        ts(tk, CX + CW - 8 - w(tk), CY + 9, PAPER);
        tr_(tr("w.rate", rate, fee), CX + CW - 8, CY + 25, DIM);
        int y = CY + 50, h = CB - y;
        int[][] c2 = cols(CX, CW, 2, 6);
        // 충전
        int x = c2[0][0], w = c2[1][0];
        panel(x, y, w, h);
        head(x, y, w, tr("w.charge"), TEAL, tr("w.charge_desc"));
        chargeN = (int) clamp(chargeN, 1, Math.max(1, tickets));
        counter(x + 8, y + 22, w - 16, chargeN, tickets, v -> chargeN = v);
        long get = (long) chargeN * rate, bon = bonus > 0 ? get * bonus / 100 : 0;
        result(x + 8, y + 82, w - 16, tr("w.get", chargeN, fmt(get)), bon > 0 ? tr("w.bonus", fmt(bon)) : "");
        after(x + 8, y + 116, w - 16, fmt(pts() + get + bon) + " P", tr("w.tickets", Math.max(0, tickets - chargeN)));
        button(x + 8, y + h - 30, w - 16, 22, tr("w.charge_btn"), tickets > 0 ? PRIMARY : DISABLED, () -> send(act("charge", "n", chargeN)));
        // 환전
        x = c2[0][1]; w = c2[1][1];
        panel(x, y, w, h);
        head(x, y, w, tr("w.cash"), RUST, tr("w.cash_desc", fee));
        long maxT = 0; while (cost(maxT + 1, rate, fee) <= pts() && maxT < 10000) maxT++;
        cashN = (int) clamp(cashN, 1, Math.max(1, maxT));
        counter(x + 8, y + 22, w - 16, cashN, (int) maxT, v -> cashN = v);
        result(x + 8, y + 82, w - 16, tr("w.cost", cashN, fmt(cost(cashN, rate, fee))), tr("w.feeis", fmt(cost(cashN, rate, fee) - (long) cashN * rate)));
        after(x + 8, y + 116, w - 16, fmt(Math.max(0, pts() - cost(cashN, rate, fee))) + " P", tr("w.tickets", tickets + cashN));
        button(x + 8, y + h - 30, w - 16, 22, tr("w.cash_btn"), maxT > 0 ? PRIMARY : DISABLED, () -> send(act("cashout", "n", cashN)));
    }
    static long cost(long n, int rate, int fee) { return (long) Math.ceil(n * (double) rate * 100.0 / (100 - fee)); }
    void counter(int x, int y, int w, int v, int max, java.util.function.IntConsumer set) {
        well(x, y, w, 30);
        String s = fmt(v);
        g.text(s, x + w / 2F - w(s), y + 8, AMB, 2, true);
        t(tr("w.unit"), x + w / 2 + w(s) + 4, y + 16, DIM);
        String[] lb = {"-10", "-1", "+1", "+10", "+64", tr("all")};
        int[] d = {-10, -1, 1, 10, 64, Integer.MAX_VALUE};
        int[][] c = cols(x, w, 6, 3);
        for (int i = 0; i < 6; i++) { final int k = i; button(c[0][i], y + 34, c[1][i], BH, lb[i], NORMAL, () -> set.accept((int) clamp(d[k] == Integer.MAX_VALUE ? max : (long) v + d[k], 1, Math.max(1, max)))); }
    }
    /** 바꾼 뒤: 포인트 · 배급표 */
    void after(int x, int y, int w, String p, String tk) {
        well(x, y, w, 30);
        t(tr("w.after"), x + 6, y + 4, FAINT);
        ts(p, x + 6, y + 16, PAPER);
        tr_(tk, x + w - 6, y + 16, DIM);
    }
    void result(int x, int y, int w, String main, String extra) {
        g.fill(x, y, x + w, y + 1, LINE);
        arrow(x + 2, y + 10, 4, 1, AMB);
        ts(main, x + 10, y + 7, PAPER);
        if (!extra.isEmpty()) t(extra, x + 10, y + 19, MOSS);
    }

    // ==================================================================== 관리자
    static final String[] ADMIN_GAMES = {"roulette", "horse", "lotto", "arena_h", "arena_i", "ladder"};
    void adminPage() {
        if (!admin()) { tc(tr("err.admin"), SX + SW / 2, CY + 60, RUST); return; }
        int[][] c6 = cols(CX, CW, 6, 3);
        for (int i = 0; i < 6; i++) { final String k = ADMIN_GAMES[i]; button(c6[0][i], CY, c6[1][i], BH, tr("game." + k), adminGame.equals(k) ? SELECTED : NORMAL, () -> { adminGame = k; adminNum = 0; }); }
        N gg = game(adminGame);
        int y = CY + BH + 6, h = CB - y;
        int[][] c2 = cols(CX, CW, 2, 6);
        int x = c2[0][0], w = c2[1][0];
        panel(x, y, w, h);
        head(x, y, w, tr("ad.settings"), AMB, tr("game." + adminGame));
        boolean open = gg.b("open"), lotto = adminGame.equals("lotto");
        int ry = y + 22, ix = x + 8, iw = w - 16;
        t(tr("ad.state"), ix, mid(ry, BH), DIM);
        button(ix + 60, ry, iw - 60, BH, open ? tr("ad.open") : tr("ad.closed"), open ? SELECTED : DANGER, () -> adm("open", String.valueOf(!open)));
        ry += BH + 6;
        stepper(ix, ry, iw, tr("ad.odds"), gg.i("odds") + "%", "odds", gg.i("odds"), new long[]{-10, -1, 1, 10}); ry += BH + 6;
        stepper(ix, ry, iw, lotto ? tr("ad.price") : tr("ad.min"), fmt(gg.l("min")), "min", gg.l("min"), new long[]{-100, -10, 10, 100}); ry += BH + 6;
        stepper(ix, ry, iw, lotto ? tr("ad.maxtk") : tr("ad.max"), fmt(gg.l("max")), "max", gg.l("max"), lotto ? new long[]{-5, -1, 1, 5} : new long[]{-10000, -1000, 1000, 10000}); ry += BH + 10;
        button(ix, ry, iw, BH, tr("ad.reset"), NORMAL, () -> adm("reset", ""));
        int ny = ry + BH + 8;
        for (String line : wrap(tr("ad.note"), iw)) { if (ny + 8 > y + h - 4) break; t(line, ix, ny, FAINT); ny += 10; }
        // 다음 판 결과
        x = c2[0][1]; w = c2[1][1]; ix = x + 8; iw = w - 16;
        panel(x, y, w, h, 0xFF1C1611);
        head(x, y, w, tr("ad.force"), RUST, null);
        String fz = gg.s("force");
        int fy = y + 20;
        well(ix, fy, iw, 16);
        t(fz.isEmpty() ? tr("ad.none") : tr("ad.now", forcedName(adminGame, fz)), ix + 6, fy + 5, fz.isEmpty() ? DIM : AMB);
        fy += 22;
        switch (adminGame) {
            case "roulette" -> {
                int[][] c = cols(ix, iw, 4, GAP);
                button(c[0][0], fy, c[1][0], BH, "-", NORMAL, () -> adminNum = (adminNum + 36) % 37);
                g.fill(c[0][1], fy, c[0][1] + c[1][1], fy + BH, EDGE); g.fill(c[0][1] + 1, fy + 1, c[0][1] + c[1][1] - 1, fy + BH - 1, rcol(adminNum));
                String s = String.valueOf(adminNum); ts(s, c[0][1] + (c[1][1] - w(s)) / 2, mid(fy, BH), PAPER);
                button(c[0][2], fy, c[1][2], BH, "+", NORMAL, () -> adminNum = (adminNum + 1) % 37);
                button(c[0][3], fy, c[1][3], BH, tr("ad.set"), PRIMARY, () -> adm("force", String.valueOf(adminNum)));
            }
            case "horse" -> {
                int[][] c = cols(ix, iw, 2, GAP);
                for (int i = 0; i < 6; i++) { final int k = i; button(c[0][i % 2], fy + (i / 2) * (BH + GAP), c[1][i % 2], BH, (i + 1) + ". " + HORSES[i], fz.equals(String.valueOf(i)) ? SELECTED : NORMAL, () -> adm("force", String.valueOf(k))); }
            }
            case "arena_h", "arena_i" -> {
                N info = gg.c("round").c("i");
                button(ix, fy, iw, BH, "A  " + info.s("an"), fz.equals("0") ? SELECTED : NORMAL, () -> adm("force", "0"));
                button(ix, fy + BH + GAP, iw, BH, "B  " + info.s("bn"), fz.equals("1") ? SELECTED : NORMAL, () -> adm("force", "1"));
                t(tr("ad.arena_note"), ix, fy + 2 * (BH + GAP) + 2, FAINT);
            }
            case "ladder" -> {
                int[][] c = cols(ix, iw, 2, GAP); String[] rs = {"L3E", "L4O", "R3O", "R4E"};
                for (int i = 0; i < 4; i++) { final String k = rs[i]; button(c[0][i % 2], fy + (i / 2) * (BH + GAP), c[1][i % 2], BH, ladderName(k), fz.equals(k) ? SELECTED : NORMAL, () -> adm("force", k)); }
            }
            default -> {
                t(tr("ad.lotto_pick", lottoPick.size()), ix, fy + 2, DIM);
                int i = 0; for (int n : lottoPick) { lball(ix + i * 22, fy + 12, 19, n, false); i++; }
                button(ix, fy + 36, iw, BH, tr("ad.lotto_set"), lottoPick.size() == 6 ? PRIMARY : DISABLED, () -> adm("force", lottoPick.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("")));
                button(ix, fy + 36 + BH + GAP, iw, BH, tr("ad.lotto_go"), NORMAL, () -> page = LOTTO);
            }
        }
        int ny2 = y + h - 8 - BH - 6;
        List<String> nl = wrap(tr("ad.force_note"), iw);
        for (int i = nl.size() - 1; i >= 0; i--) { ny2 -= 10; t(nl.get(i), ix, ny2 + 2, FAINT); }
        button(ix, y + h - 8 - BH, iw, BH, tr("ad.unforce"), fz.isEmpty() ? DISABLED : DANGER, () -> adm("unforce", ""));
    }
    String forcedName(String gk, String v) {
        return switch (gk) {
            case "horse" -> { int i = parse(v); yield i >= 0 && i < 6 ? (i + 1) + ". " + HORSES[i] : v; }
            case "arena_h", "arena_i" -> v.equals("0") ? "A" : "B";
            case "ladder" -> ladderName(v);
            default -> v;
        };
    }
    /** 이름 | -큰 -작은 [값] +작은 +큰 */
    void stepper(int x, int y, int w, String label, String val, String key, long cur, long[] steps) {
        t(label, x, mid(y, BH), DIM);
        int bx = x + 52, bw = w - 52, bb = 30;
        int[][] c = {{bx, bx + bb + 3, bx + 2 * (bb + 3), 0, 0}, {bb, bb, bw - 4 * bb - 12, bb, bb}};
        c[0][3] = c[0][2] + c[1][2] + 3; c[0][4] = c[0][3] + bb + 3;
        for (int i = 0; i < 5; i++) {
            if (i == 2) { well(c[0][i], y, c[1][i], BH); String s = fit(val, c[1][i] - 4); ts(s, c[0][i] + (c[1][i] - w(s)) / 2, mid(y, BH), AMB); continue; }
            final long d = steps[i < 2 ? i : i - 1];
            button(c[0][i], y, c[1][i], BH, (d > 0 ? "+" : "") + shortNum(d), NORMAL, () -> adm(key, String.valueOf(Math.max(1, cur + d))));
        }
    }
    static String shortNum(long d) { long a = Math.abs(d); String s = a >= 10000 && a % 10000 == 0 ? (a / 10000) + "만" : a >= 1000 && a % 1000 == 0 ? (a / 1000) + "천" : String.valueOf(a); return (d < 0 ? "-" : "") + s; }
    void adm(String k, String v) { send(act("admin", "g", adminGame, "k", k, "v", v)); }
}

package com.example.encroach.casino;

import com.example.encroach.econ.Currency;
import com.example.encroach.network.CasinoPayloads;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

/**
 * ㈜임도혁 단말기의 서버 쪽 전부 (월드에 저장: data/encroach_casino.dat).
 *  - 포인트: 배급표 → 포인트 충전(첫 충전 보너스), 포인트 → 배급표 환전(수수료)
 *  - 룰렛: 혼자 즉시 (단말기·룰렛 머신). 경마·투기장 2종·사다리: 서버 공용 회차(베팅 → 진행 → 결과). 로또: 정해진 간격 추첨
 *  - 관리자(설정 admins): 종목마다 열기/닫기 · 배당률(%) · 최소/최대 베팅 · 다음 판 결과 지정
 * 결과는 베팅이 닫히는 순간 정해지고(관리자 지정이 있으면 그것), 진행 연출이 끝나는 순간 당첨금을 줌.
 */
public final class Casino extends SavedData {
    public static final String NAME = "encroach_casino";
    public static final String ROULETTE = "roulette", HORSE = "horse", LOTTO = "lotto", ARENA_H = "arena_h", ARENA_I = "arena_i", LADDER = "ladder";
    public static final List<String> GAMES = List.of(ROULETTE, HORSE, LOTTO, ARENA_H, ARENA_I, LADDER);
    public static final List<String> ROUND_GAMES = List.of(HORSE, ARENA_H, ARENA_I, LADDER);
    public static final Set<Integer> RED = Set.of(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36);

    /** 경마 말 6마리 (이름 · 털색 0~6 바닐라 말 색) */
    public static final String[] HORSES = {"번개발", "붉은갈기", "강철편자", "새벽바람", "흑요석", "들불"};
    /** 투기장 출전자: 엔티티 id (단말기 화면에 실제 모델로 그림) · 이름 · 기본 힘 */
    public static final String[][] HUMANS = {{"encroach:citizen", "생존자", "4"}, {"encroach:state_police", "경찰관", "6"}, {"encroach:state_police_riot", "진압 경찰", "7"},
            {"encroach:state_soldier", "정부군 병사", "8"}, {"encroach:acr_rifleman", "ACR 소총수", "9"}};
    public static final String[][] INFECTED = {{"encroach:infected_human", "감염 인간", "4"}, {"encroach:splitface", "갈라진 감염체", "6"}, {"encroach:headless", "머리 없는 감염체", "6"},
            {"encroach:bile_porter", "담즙 짐꾼", "5"}, {"encroach:corpse_glutton", "지키닌키", "8"}, {"encroach:nachzehrer", "나흐체러", "8"},
            {"encroach:flesh_amalgam", "응집체", "9"}, {"encroach:infected_golem", "감염된 철골렘", "11"}};
    public static final String[] LADDER_RESULTS = {"L3E", "L4O", "R3O", "R4E"};               // 좌3짝 · 좌4홀 · 우3홀 · 우4짝

    // ================================================================== 저장 값
    private final Map<UUID, Long> points = new HashMap<>();
    private final Set<UUID> charged = new HashSet<>();                                   // 첫 충전 보너스 받음
    private final Map<String, CompoundTag> settings = new HashMap<>();                    // 관리자 설정 (게임별)
    private final Map<String, Round> rounds = new HashMap<>();
    private final Map<String, Deque<String>> history = new HashMap<>();                   // 최근 결과
    private final Map<UUID, Deque<String>> inbox = new HashMap<>();                       // 당첨·환불 알림
    private final Deque<String> wins = new ArrayDeque<>();                                // 메인 화면 흐르는 글: 이름|종목|당첨금
    private long lottoDraw = -1; private int lottoNo = 1;
    private final List<Ticket> tickets = new ArrayList<>();
    private int[] lottoLast = new int[0];

    static final class Bet {
        UUID who; String name, opt; long amt; double mult;
        CompoundTag save() { CompoundTag t = new CompoundTag(); t.putUUID("u", who); t.putString("n", name); t.putString("o", opt); t.putLong("a", amt); t.putDouble("m", mult); return t; }
        static Bet load(CompoundTag t) { Bet b = new Bet(); b.who = t.getUUID("u"); b.name = t.getString("n"); b.opt = t.getString("o"); b.amt = t.getLong("a"); b.mult = t.getDouble("m"); return b; }
    }
    static final class Round {
        String game; int no; long betEnd, playEnd, end; CompoundTag info = new CompoundTag(); String result = ""; boolean paid; final List<Bet> bets = new ArrayList<>();
        CompoundTag save() {
            CompoundTag t = new CompoundTag(); t.putString("g", game); t.putInt("no", no); t.putLong("be", betEnd); t.putLong("pe", playEnd); t.putLong("e", end);
            t.put("i", info); t.putString("r", result); t.putBoolean("p", paid);
            ListTag l = new ListTag(); for (Bet b : bets) l.add(b.save()); t.put("b", l); return t;
        }
        static Round load(CompoundTag t) {
            Round r = new Round(); r.game = t.getString("g"); r.no = t.getInt("no"); r.betEnd = t.getLong("be"); r.playEnd = t.getLong("pe"); r.end = t.getLong("e");
            r.info = t.getCompound("i"); r.result = t.getString("r"); r.paid = t.getBoolean("p");
            ListTag l = t.getList("b", Tag.TAG_COMPOUND); for (int i = 0; i < l.size(); i++) r.bets.add(Bet.load(l.getCompound(i))); return r;
        }
    }
    static final class Ticket {
        UUID who; String name; int[] nums; long price; int draw;
        CompoundTag save() { CompoundTag t = new CompoundTag(); t.putUUID("u", who); t.putString("n", name); t.putIntArray("x", nums); t.putLong("p", price); t.putInt("d", draw); return t; }
        static Ticket load(CompoundTag t) { Ticket k = new Ticket(); k.who = t.getUUID("u"); k.name = t.getString("n"); k.nums = t.getIntArray("x"); k.price = t.getLong("p"); k.draw = t.getInt("d"); return k; }
    }

    // ================================================================== 저장 · 불러오기
    public static Casino get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Casino::new, Casino::load, null), NAME);
    }
    private static Casino load(CompoundTag t, HolderLookup.Provider reg) {
        Casino c = new Casino();
        CompoundTag p = t.getCompound("points"); for (String k : p.getAllKeys()) c.points.put(UUID.fromString(k), p.getLong(k));
        ListTag ch = t.getList("charged", Tag.TAG_STRING); for (int i = 0; i < ch.size(); i++) c.charged.add(UUID.fromString(ch.getString(i)));
        CompoundTag st = t.getCompound("settings"); for (String k : st.getAllKeys()) c.settings.put(k, st.getCompound(k));
        CompoundTag rd = t.getCompound("rounds"); for (String k : rd.getAllKeys()) c.rounds.put(k, Round.load(rd.getCompound(k)));
        CompoundTag hs = t.getCompound("history");
        for (String k : hs.getAllKeys()) { Deque<String> d = new ArrayDeque<>(); ListTag l = hs.getList(k, Tag.TAG_STRING); for (int i = 0; i < l.size(); i++) d.add(l.getString(i)); c.history.put(k, d); }
        ListTag w = t.getList("wins", Tag.TAG_STRING); for (int i = 0; i < w.size(); i++) c.wins.add(w.getString(i));
        CompoundTag ib = t.getCompound("inbox");
        for (String k : ib.getAllKeys()) { Deque<String> d = new ArrayDeque<>(); ListTag l = ib.getList(k, Tag.TAG_STRING); for (int i = 0; i < l.size(); i++) d.add(l.getString(i)); c.inbox.put(UUID.fromString(k), d); }
        c.lottoDraw = t.contains("lottoDraw") ? t.getLong("lottoDraw") : -1; c.lottoNo = Math.max(1, t.getInt("lottoNo")); c.lottoLast = t.getIntArray("lottoLast");
        ListTag tk = t.getList("tickets", Tag.TAG_COMPOUND); for (int i = 0; i < tk.size(); i++) c.tickets.add(Ticket.load(tk.getCompound(i)));
        return c;
    }
    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider reg) {
        CompoundTag p = new CompoundTag(); points.forEach((k, v) -> p.putLong(k.toString(), v)); t.put("points", p);
        ListTag ch = new ListTag(); for (UUID u : charged) ch.add(StringTag.valueOf(u.toString())); t.put("charged", ch);
        CompoundTag st = new CompoundTag(); settings.forEach(st::put); t.put("settings", st);
        CompoundTag rd = new CompoundTag(); rounds.forEach((k, v) -> rd.put(k, v.save())); t.put("rounds", rd);
        CompoundTag hs = new CompoundTag(); history.forEach((k, d) -> hs.put(k, strings(d))); t.put("history", hs);
        t.put("wins", strings(wins));
        CompoundTag ib = new CompoundTag(); inbox.forEach((k, d) -> ib.put(k.toString(), strings(d))); t.put("inbox", ib);
        t.putLong("lottoDraw", lottoDraw); t.putInt("lottoNo", lottoNo); t.putIntArray("lottoLast", lottoLast);
        ListTag tk = new ListTag(); for (Ticket k : tickets) tk.add(k.save()); t.put("tickets", tk);
        return t;
    }
    private static ListTag strings(Collection<String> c) { ListTag l = new ListTag(); for (String s : c) l.add(StringTag.valueOf(s)); return l; }

    // ================================================================== 설정 (관리자 > 기본값)
    private CompoundTag set(String g) { return settings.computeIfAbsent(g, k -> new CompoundTag()); }
    public boolean open(String g) { CompoundTag s = set(g); return !s.contains("open") || s.getBoolean("open"); }
    public int odds(String g) { CompoundTag s = set(g); return s.contains("odds") ? s.getInt("odds") : CasinoConfig.ODDS.get(); }
    public long minBet(String g) { CompoundTag s = set(g); return s.contains("min") ? s.getLong("min") : (LOTTO.equals(g) ? CasinoConfig.LOTTO_PRICE.get() : CasinoConfig.MIN_BET.get()); }
    public long maxBet(String g) { CompoundTag s = set(g); return s.contains("max") ? s.getLong("max") : (LOTTO.equals(g) ? 20 : CasinoConfig.MAX_BET.get()); }
    public String forced(String g) { return set(g).getString("force"); }

    public static boolean isAdmin(ServerPlayer p) {
        String n = p.getGameProfile().getName();
        for (String a : CasinoConfig.ADMINS.get()) if (a.trim().equalsIgnoreCase(n)) return true;
        return false;
    }

    // ================================================================== 포인트
    public long points(UUID u) { return points.getOrDefault(u, 0L); }
    private void add(UUID u, long n) { points.merge(u, n, Long::sum); setDirty(); }
    private void note(UUID u, String msg) {
        Deque<String> d = inbox.computeIfAbsent(u, k -> new ArrayDeque<>()); d.addLast(msg); while (d.size() > 10) d.removeFirst(); setDirty();
    }
    private void hist(String g, String r) { Deque<String> d = history.computeIfAbsent(g, k -> new ArrayDeque<>()); d.addFirst(r); while (d.size() > 12) d.removeLast(); }
    private void bigWin(String name, String g, long amt) { wins.addFirst(name + "|" + g + "|" + amt); while (wins.size() > 8) wins.removeLast(); }

    // ================================================================== 회차 진행 (1초마다)
    public static void tick(MinecraftServer s) {
        if (s.getTickCount() % 20 != 0) return;
        Casino c = get(s);
        long now = s.overworld().getGameTime();
        RandomSource r = s.overworld().getRandom();
        for (String g : ROUND_GAMES) {
            Round rd = c.rounds.get(g);
            if (rd == null || now >= rd.end) { c.rounds.put(g, c.newRound(g, rd == null ? 1 : rd.no + 1, now, r)); c.setDirty(); continue; }
            if (rd.result.isEmpty() && now >= rd.betEnd) { rd.result = c.decide(g, rd, r); c.setDirty(); }
            if (!rd.paid && !rd.result.isEmpty() && now >= rd.playEnd) { c.payRound(s, rd); c.setDirty(); }
        }
        if (c.lottoDraw < 0) { c.lottoDraw = now + CasinoConfig.LOTTO_EVERY.get() * 20L; c.setDirty(); }
        else if (now >= c.lottoDraw) { c.drawLotto(s, r); c.lottoDraw = now + CasinoConfig.LOTTO_EVERY.get() * 20L; c.setDirty(); }
    }

    private Round newRound(String g, int no, long now, RandomSource r) {
        Round rd = new Round(); rd.game = g; rd.no = no;
        int bet = switch (g) { case HORSE -> CasinoConfig.HORSE_BET.get(); case LADDER -> CasinoConfig.LADDER_BET.get(); default -> CasinoConfig.ARENA_BET.get(); };
        int run = switch (g) { case HORSE -> CasinoConfig.HORSE_RUN.get(); case LADDER -> CasinoConfig.LADDER_RUN.get(); default -> CasinoConfig.ARENA_RUN.get(); };
        rd.betEnd = now + bet * 20L; rd.playEnd = rd.betEnd + run * 20L; rd.end = rd.playEnd + CasinoConfig.RESULT.get() * 20L;
        rd.info.putLong("seed", r.nextLong());
        rd.info.putLong("bs", now);                                                      // 베팅 시작 (단말기 남은 시간 막대)
        int pct = odds(g);
        switch (g) {
            case HORSE -> {                                                                      // 말마다 그날 컨디션 → 배당
                int[] pw = new int[HORSES.length]; int sum = 0;
                for (int i = 0; i < pw.length; i++) { pw[i] = 20 + r.nextInt(80); sum += pw[i]; }
                int[] od = new int[pw.length];
                for (int i = 0; i < pw.length; i++) od[i] = (int) Math.round(Math.max(1.15, 0.88 * sum / pw[i]) * pct);   // ×100
                rd.info.putIntArray("pw", pw); rd.info.putIntArray("odds", od);
                int[] coat = new int[pw.length]; for (int i = 0; i < coat.length; i++) coat[i] = r.nextInt(7);
                rd.info.putIntArray("coat", coat);
            }
            case ARENA_H, ARENA_I -> {
                String[] a, b;
                if (ARENA_H.equals(g)) { a = HUMANS[r.nextInt(HUMANS.length)]; b = INFECTED[r.nextInt(INFECTED.length)]; }
                else { int i = r.nextInt(INFECTED.length), j; do j = r.nextInt(INFECTED.length); while (j == i); a = INFECTED[i]; b = INFECTED[j]; }
                double pa = Integer.parseInt(a[2]) * (0.7 + r.nextDouble() * 0.6), pb = Integer.parseInt(b[2]) * (0.7 + r.nextDouble() * 0.6);
                double qa = pa / (pa + pb);
                rd.info.putString("a", a[0]); rd.info.putString("an", a[1]); rd.info.putString("b", b[0]); rd.info.putString("bn", b[1]);
                rd.info.putInt("pa", (int) Math.round(qa * 1000));
                rd.info.putIntArray("odds", new int[]{(int) Math.round(Math.max(1.08, 0.92 / qa) * pct), (int) Math.round(Math.max(1.08, 0.92 / (1 - qa)) * pct)});
            }
            default -> rd.info.putIntArray("odds", new int[]{195 * pct / 100, 390 * pct / 100});   // 사다리: 한 가지 1.95 · 조합 3.9
        }
        return rd;
    }

    /** 결과 정하기 (관리자 지정 > 확률) */
    private String decide(String g, Round rd, RandomSource r) {
        String f = forced(g);
        if (!f.isEmpty()) { set(g).remove("force"); return f; }
        return switch (g) {
            case HORSE -> {
                int[] pw = rd.info.getIntArray("pw"); int sum = 0; for (int v : pw) sum += v;
                int x = r.nextInt(sum); for (int i = 0; i < pw.length; i++) { x -= pw[i]; if (x < 0) yield String.valueOf(i); }
                yield "0";
            }
            case ARENA_H, ARENA_I -> r.nextInt(1000) < rd.info.getInt("pa") ? "0" : "1";
            default -> LADDER_RESULTS[r.nextInt(4)];
        };
    }

    /** 베팅 하나가 이겼나 */
    private static boolean wins(String g, String opt, String res) {
        return switch (g) {
            case HORSE -> opt.equals("h" + res);
            case ARENA_H, ARENA_I -> opt.equals("a" + res);
            default -> switch (opt) {
                case "L", "R" -> res.startsWith(opt);
                case "3", "4" -> res.charAt(1) == opt.charAt(0);
                case "O", "E" -> res.charAt(2) == opt.charAt(0);
                default -> opt.equals(res);
            };
        };
    }

    private void payRound(MinecraftServer s, Round rd) {
        rd.paid = true;
        hist(rd.game, rd.no + ":" + rd.result);
        for (Bet b : rd.bets) {
            if (!wins(rd.game, b.opt, rd.result)) { note(b.who, "lose|" + rd.game + "|" + rd.no + "|" + b.amt); continue; }
            long pay = Math.round(b.amt * b.mult);
            add(b.who, pay); note(b.who, "win|" + rd.game + "|" + rd.no + "|" + pay);
            if (pay >= b.amt * 2 || pay >= 1000) bigWin(b.name, rd.game, pay);
        }
    }

    private void drawLotto(MinecraftServer s, RandomSource r) {
        int[] win = parseLotto(forced(LOTTO));
        if (win == null) {
            List<Integer> pool = new ArrayList<>(); for (int i = 1; i <= 45; i++) pool.add(i);
            win = new int[6]; for (int i = 0; i < 6; i++) win[i] = pool.remove(r.nextInt(pool.size()));
        } else set(LOTTO).remove("force");
        Arrays.sort(win);
        lottoLast = win;
        hist(LOTTO, lottoNo + ":" + join(win));
        int pct = odds(LOTTO);
        for (Ticket k : tickets) {
            int m = 0; for (int v : k.nums) for (int w : win) if (v == w) m++;
            int mult = switch (m) { case 6 -> 2000; case 5 -> 100; case 4 -> 20; case 3 -> 3; default -> 0; };
            if (mult == 0) { note(k.who, "lose|lotto|" + lottoNo + "|" + k.price); continue; }
            long pay = k.price * mult * pct / 100;
            add(k.who, pay); note(k.who, "win|lotto|" + lottoNo + "|" + pay + "|" + m);
            bigWin(k.name, LOTTO, pay);
        }
        tickets.clear();
        lottoNo++;
    }
    static int[] parseLotto(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            int[] v = Arrays.stream(s.split("[, ]+")).mapToInt(Integer::parseInt).distinct().toArray();
            if (v.length != 6) return null;
            for (int x : v) if (x < 1 || x > 45) return null;
            return v;
        } catch (Exception e) { return null; }
    }
    static String join(int[] v) { StringBuilder b = new StringBuilder(); for (int i = 0; i < v.length; i++) { if (i > 0) b.append(','); b.append(v[i]); } return b.toString(); }

    // ================================================================== 플레이어 행동
    /** 단말기에서 온 요청 하나 처리 → 결과·새 상태를 돌려보냄 */
    public static void act(ServerPlayer p, CompoundTag a) {
        Casino c = get(p.server);
        String act = a.getString("a");
        CompoundTag extra = new CompoundTag();
        String err = switch (act) {
            case "sync" -> null;
            case "charge" -> c.charge(p, a.getInt("n"));
            case "cashout" -> c.cashOut(p, a.getInt("n"));
            case "bet" -> c.bet(p, a.getString("g"), a.getString("o"), a.getLong("amt"));
            case "roulette" -> c.roulette(p, a.getString("o"), a.getLong("amt"), extra);
            case "machine" -> { machine(p, a.getString("o"), a.getInt("amt"), BlockPos.of(a.getLong("pos"))); yield null; }
            case "lotto" -> c.lotto(p, a.getIntArray("n"));
            case "admin" -> c.admin(p, a.getString("g"), a.getString("k"), a.getString("v"));
            default -> "bad";
        };
        if (err != null) extra.putString("err", err);
        else if (!"sync".equals(act)) extra.putString("ok", act);
        send(p, extra);
    }

    private String charge(ServerPlayer p, int n) {
        if (n <= 0) return "amount";
        if (!Currency.take(p, n)) return "tickets";
        long pts = (long) n * CasinoConfig.RATE.get();
        if (!charged.contains(p.getUUID()) && CasinoConfig.FIRST_BONUS.get() > 0) { pts += pts * CasinoConfig.FIRST_BONUS.get() / 100; charged.add(p.getUUID()); }
        add(p.getUUID(), pts);
        return null;
    }
    /** 배급표 n장을 받으려면 포인트 = n × 비율 ÷ (1 − 수수료) */
    public static long cashOutCost(int n) { return (long) Math.ceil(n * (double) CasinoConfig.RATE.get() * 100.0 / (100 - CasinoConfig.FEE.get())); }
    private String cashOut(ServerPlayer p, int n) {
        if (n <= 0) return "amount";
        long cost = cashOutCost(n);
        if (points(p.getUUID()) < cost) return "points";
        add(p.getUUID(), -cost); Currency.give(p, n);
        return null;
    }
    private String limits(ServerPlayer p, String g, long amt) {
        if (!open(g)) return "closed";
        if (amt < minBet(g)) return "min";
        if (amt > maxBet(g)) return "max";
        if (points(p.getUUID()) < amt) return "points";
        return null;
    }
    private String bet(ServerPlayer p, String g, String opt, long amt) {
        Round rd = rounds.get(g);
        if (rd == null || !ROUND_GAMES.contains(g)) return "bad";
        long now = p.server.overworld().getGameTime();
        if (now >= rd.betEnd) return "late";
        String e = limits(p, g, amt); if (e != null) return e;
        double mult;
        int[] od = rd.info.getIntArray("odds");
        try {
            mult = switch (g) {
                case HORSE -> od[Integer.parseInt(opt.substring(1))] / 100.0;
                case ARENA_H, ARENA_I -> od[Integer.parseInt(opt.substring(1))] / 100.0;
                default -> (opt.length() == 1 ? od[0] : od[1]) / 100.0;
            };
        } catch (Exception ex) { return "bad"; }
        if (LADDER.equals(g) && !Set.of("L", "R", "3", "4", "O", "E", "L3E", "L4O", "R3O", "R4E").contains(opt)) return "bad";
        add(p.getUUID(), -amt);
        Bet b = new Bet(); b.who = p.getUUID(); b.name = p.getGameProfile().getName(); b.opt = opt; b.amt = amt; b.mult = mult;
        rd.bets.add(b); setDirty();
        return null;
    }
    public static double rouletteMult(String opt) {
        if (opt.startsWith("n")) return 36;
        return switch (opt) { case "d1", "d2", "d3" -> 3; case "red", "black", "odd", "even", "low", "high" -> 2; default -> 0; };
    }
    public static boolean rouletteWins(String opt, int n) {
        if (opt.startsWith("n")) { try { return Integer.parseInt(opt.substring(1)) == n; } catch (Exception e) { return false; } }
        if (n == 0) return false;
        return switch (opt) {
            case "red" -> RED.contains(n); case "black" -> !RED.contains(n);
            case "odd" -> n % 2 == 1; case "even" -> n % 2 == 0;
            case "low" -> n <= 18; case "high" -> n >= 19;
            case "d1" -> n <= 12; case "d2" -> n >= 13 && n <= 24; case "d3" -> n >= 25;
            default -> false;
        };
    }
    private String roulette(ServerPlayer p, String opt, long amt, CompoundTag extra) {
        double base = rouletteMult(opt);
        if (base <= 0) return "bad";
        if (opt.startsWith("n")) { try { int v = Integer.parseInt(opt.substring(1)); if (v < 0 || v > 36) return "bad"; } catch (Exception e) { return "bad"; } }
        String e = limits(p, ROULETTE, amt); if (e != null) return e;
        int n;
        String f = forced(ROULETTE);
        if (!f.isEmpty()) { n = Mth.clamp(Integer.parseInt(f), 0, 36); set(ROULETTE).remove("force"); }
        else n = p.getRandom().nextInt(37);
        add(p.getUUID(), -amt);
        long pay = rouletteWins(opt, n) ? Math.round(amt * base * odds(ROULETTE) / 100.0) : 0;
        if (pay > 0) { add(p.getUUID(), pay); if (pay >= amt * 3 || pay >= 1000) bigWin(p.getGameProfile().getName(), ROULETTE, pay); }
        hist(ROULETTE, String.valueOf(n));
        CompoundTag sp = new CompoundTag(); sp.putInt("n", n); sp.putString("o", opt); sp.putLong("amt", amt); sp.putLong("pay", pay);
        extra.put("spin", sp);
        return null;
    }

    /**
     * 룰렛 머신 (단말기와 따로): 배급표를 직접 걸고 배급표로 받음. 머신 하나에 한 판씩 (돌아가는 동안은 못 검),
     * 결과는 머신 블록 엔티티에 남아 주변 모두에게 같은 휠이 돌아감. 관리자 조작 없음, 값은 설정 [machine]
     */
    public static void machine(ServerPlayer p, String opt, int bet, BlockPos pos) {
        CompoundTag t = new CompoundTag(); t.putBoolean("machine", true);
        String err = null;
        if (!(p.level().getBlockEntity(pos) instanceof RouletteMachineBlockEntity be) || pos.distSqr(p.blockPosition()) > 64) err = "far";
        else if (be.busy()) err = "busy";
        else if (rouletteMult(opt) <= 0) err = "bad";
        else if (bet < CasinoConfig.M_MIN.get()) err = "min";
        else if (bet > CasinoConfig.M_MAX.get()) err = "max";
        else if (!Currency.take(p, bet)) err = "tickets";
        else {
            int n = p.getRandom().nextInt(37);
            int pay = rouletteWins(opt, n) ? (int) Math.floor(bet * rouletteMult(opt) * CasinoConfig.M_ODDS.get() / 100.0) : 0;
            be.spin(n, p.getUUID(), pay);                                                    // 당첨 배급표는 휠이 멈출 때 줌
            CompoundTag sp = new CompoundTag(); sp.putInt("n", n); sp.putString("o", opt); sp.putLong("amt", bet); sp.putLong("pay", pay); t.put("spin", sp);
        }
        if (err != null) t.putString("err", err);
        t.putInt("tickets", Currency.count(p));
        t.putInt("min", CasinoConfig.M_MIN.get()); t.putInt("max", CasinoConfig.M_MAX.get()); t.putInt("odds", CasinoConfig.M_ODDS.get());
        PacketDistributor.sendToPlayer(p, new CasinoPayloads.Data(t));
    }
    public static void machineInfo(ServerPlayer p) {
        CompoundTag t = new CompoundTag(); t.putBoolean("machine", true); t.putInt("tickets", Currency.count(p));
        t.putInt("min", CasinoConfig.M_MIN.get()); t.putInt("max", CasinoConfig.M_MAX.get()); t.putInt("odds", CasinoConfig.M_ODDS.get());
        PacketDistributor.sendToPlayer(p, new CasinoPayloads.Data(t));
    }
    private String lotto(ServerPlayer p, int[] nums) {
        int[] v = parseLotto(join(nums));
        if (v == null) return "bad";
        if (!open(LOTTO)) return "closed";
        long price = minBet(LOTTO);
        long mine = tickets.stream().filter(t -> t.who.equals(p.getUUID())).count();
        if (mine >= maxBet(LOTTO)) return "max";
        if (points(p.getUUID()) < price) return "points";
        add(p.getUUID(), -price);
        Ticket k = new Ticket(); k.who = p.getUUID(); k.name = p.getGameProfile().getName(); k.nums = v; Arrays.sort(k.nums); k.price = price; k.draw = lottoNo;
        tickets.add(k); setDirty();
        return null;
    }
    private String admin(ServerPlayer p, String g, String k, String v) {
        if (!isAdmin(p)) return "admin";
        if (!GAMES.contains(g)) return "bad";
        CompoundTag s = set(g);
        try {
            switch (k) {
                case "open" -> s.putBoolean("open", Boolean.parseBoolean(v));
                case "odds" -> s.putInt("odds", Mth.clamp(Integer.parseInt(v), 10, 1000));
                case "min" -> s.putLong("min", Math.max(1, Long.parseLong(v)));
                case "max" -> s.putLong("max", Math.max(1, Long.parseLong(v)));
                case "force" -> {
                    String ok = switch (g) {
                        case ROULETTE -> { int n = Integer.parseInt(v); yield n >= 0 && n <= 36 ? String.valueOf(n) : null; }
                        case HORSE -> { int n = Integer.parseInt(v); yield n >= 0 && n < HORSES.length ? String.valueOf(n) : null; }
                        case ARENA_H, ARENA_I -> "0".equals(v) || "1".equals(v) ? v : null;
                        case LADDER -> Arrays.asList(LADDER_RESULTS).contains(v) ? v : null;
                        default -> parseLotto(v) != null ? join(parseLotto(v)) : null;
                    };
                    if (ok == null) return "bad";
                    s.putString("force", ok);
                }
                case "unforce" -> s.remove("force");
                case "reset" -> { s.remove("odds"); s.remove("min"); s.remove("max"); }
                default -> { return "bad"; }
            }
        } catch (Exception e) { return "bad"; }
        setDirty();
        return null;
    }

    // ================================================================== 화면으로 보내는 상태
    public static void send(ServerPlayer p, CompoundTag extra) {
        Casino c = get(p.server);
        CompoundTag t = extra.copy();
        long now = p.server.overworld().getGameTime();
        boolean admin = isAdmin(p);
        t.putLong("now", now);
        t.putLong("pts", c.points(p.getUUID()));
        t.putInt("tickets", Currency.count(p));
        t.putInt("rate", CasinoConfig.RATE.get()); t.putInt("fee", CasinoConfig.FEE.get());
        t.putInt("bonus", c.charged.contains(p.getUUID()) ? 0 : CasinoConfig.FIRST_BONUS.get());
        t.putBoolean("admin", admin);
        CompoundTag gs = new CompoundTag();
        for (String g : GAMES) {
            CompoundTag x = new CompoundTag();
            x.putBoolean("open", c.open(g)); x.putInt("odds", c.odds(g)); x.putLong("min", c.minBet(g)); x.putLong("max", c.maxBet(g));
            if (admin) x.putString("force", c.forced(g));
            x.put("hist", strings(c.history.getOrDefault(g, new ArrayDeque<>())));
            Round rd = c.rounds.get(g);
            if (rd != null) {
                CompoundTag r = new CompoundTag();
                r.putInt("no", rd.no); r.putLong("be", rd.betEnd); r.putLong("pe", rd.playEnd); r.putLong("e", rd.end); r.put("i", rd.info.copy());
                if (now >= rd.betEnd) r.putString("r", rd.result);                              // 결과는 진행이 시작될 때 공개 (연출용)
                ListTag mine = new ListTag(); long pool = 0;
                for (Bet b : rd.bets) { pool += b.amt; if (b.who.equals(p.getUUID())) { CompoundTag bt = new CompoundTag(); bt.putString("o", b.opt); bt.putLong("a", b.amt); bt.putDouble("m", b.mult); mine.add(bt); } }
                r.put("mine", mine); r.putLong("pool", pool); r.putInt("players", (int) rd.bets.stream().map(b -> b.who).distinct().count());
                x.put("round", r);
            }
            gs.put(g, x);
        }
        CompoundTag lo = gs.getCompound(LOTTO);
        lo.putLong("draw", c.lottoDraw); lo.putInt("no", c.lottoNo); lo.putIntArray("last", c.lottoLast);
        ListTag my = new ListTag(); for (Ticket k : c.tickets) if (k.who.equals(p.getUUID())) my.add(new IntArrayTag(k.nums));
        lo.put("mine", my); lo.putInt("sold", c.tickets.size());
        t.put("games", gs);
        t.put("wins", strings(c.wins));
        Deque<String> ib = c.inbox.remove(p.getUUID());
        if (ib != null) { t.put("inbox", strings(ib)); c.setDirty(); }
        PacketDistributor.sendToPlayer(p, new CasinoPayloads.Data(t));
    }
}

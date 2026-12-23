package com.example.encroach.crow;

import com.example.encroach.caravan.CaravanConfig;
import com.example.encroach.caravan.CaravanData;
import com.example.encroach.caravan.CaravanEvents;
import com.example.encroach.caravan.dialogue.DialoguePayloads;
import com.example.encroach.econ.Currency;
import com.example.encroach.entity.npc.Crow;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.PmcSquad;
import com.example.encroach.quarantine.Blockade;
import com.example.encroach.quarantine.BlockadeData;
import com.example.encroach.quarantine.QuarantineConfig;
import com.example.encroach.supply.SupplyConfig;
import com.example.encroach.supply.SupplyData;
import com.example.encroach.supply.SupplyEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * 까마귀 우편 거래 대화 (서버, 12/11). 캐러밴 상인과 같은 대화 화면 · 카메라 (DialoguePayloads.Show) — 대답 · 끝은 DialoguePayloads 가 여기로 보냄.
 *  정보 4가지(다음 보급 투하 · 방역 봉쇄 · 캐러밴 장터 · 근처 갱단) × 대략(배급표 적게) / 정확(배급표 많이) / 물건(정확).
 *  값 = 기본 × 만날 때마다 ±30% × 신뢰(낯섦 1 · 아는 사이 0.85 · 단골 0.7) × (10%: '시세가 올랐어' 1.5 — 거절하면 그날은 그 정보 안 팜).
 *  낯선 사이: 4개 중 1개꼴로 일부가 틀림(좌표 40~80칸 · 시간 하루). 단골: 가끔 덤으로 소문 한 줄.
 *  아직 정해지지 않은 다음 이벤트는 산 사람 근처로 자리를 미리 정함(SupplyEvents · Blockade · CaravanEvents.preRoll) → 정보가 진짜가 됨.
 *  산 정보는 '까마귀 쪽지'(종이, 설명에 내용)로도 받음.
 */
public final class CrowDialogue {
    private CrowDialogue() {}
    public static final String[] KINDS = {"supply", "blockade", "caravan", "gang"};
    static final int[][] PRICE = {{6, 14}, {4, 9}, {5, 12}, {8, 20}};
    /** 물건으로 낼 때: 탄약 30발 · 방독면 필터 1 · 식량 2 · 약품 2 */
    static final String[] ITEM = {"ammo", "filter", "food", "med"};
    static final int[] ITEM_N = {30, 1, 2, 2};

    static final class Session {
        final int entity; final List<String> ids = new ArrayList<>(); boolean ending; int lastSent; boolean first = true;
        final Map<String, Float> bump = new HashMap<>();
        Session(int e) { entity = e; }
    }
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    public static boolean talking(ServerPlayer p) { return SESSIONS.containsKey(p.getUUID()); }
    public static boolean talkingWith(ServerPlayer p, PmcEntity m) { Session s = SESSIONS.get(p.getUUID()); return s != null && s.entity == m.getId(); }

    // ---------------------------------------------------------------- 시작
    public static void start(ServerPlayer p, PmcEntity m) {
        long now = p.serverLevel().getGameTime();
        CrowData d = CrowData.get(p.server);
        if (d.isCut(p.getUUID(), now)) { p.displayClientMessage(Component.translatable("crow.encroach.cut").withStyle(ChatFormatting.DARK_GRAY), true); return; }
        if (m.crowSt == null || m.crowSt.phase == Crow.Phase.VANISH || m.crowSt.phase == Crow.Phase.LEAVE) return;
        Session old = SESSIONS.get(p.getUUID());
        if (old != null && old.entity == m.getId() && !old.ending) return;
        Session s = new Session(m.getId());
        SESSIONS.put(p.getUUID(), s);
        Crow.talking(m, now);
        m.holdTalk(p, 400);
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("crow.encroach.greet." + d.trust(p.getUUID()).name().toLowerCase() + "." + p.getRandom().nextInt(3), p.getName().getString()));
        hub(p, m, s, lines, true);
    }

    // ---------------------------------------------------------------- 노드
    static void hub(ServerPlayer p, PmcEntity m, Session s, List<Component> lines, boolean first) {
        CrowData d = CrowData.get(p.server);
        long day = p.serverLevel().getDayTime() / 24000L;
        List<Component> ch = new ArrayList<>(); List<Boolean> red = new ArrayList<>();
        s.ids.clear();
        for (String k : KINDS) {
            if (d.refusedToday(p.getUUID(), k, day)) continue;
            s.ids.add("ask:" + k); ch.add(Component.translatable("crow.encroach.ask." + k)); red.add(false);
        }
        s.ids.add("bye"); ch.add(Component.translatable("crow.encroach.bye")); red.add(false);
        show(p, m, s, lines, ch, red, false, first);
    }

    static void quote(ServerPlayer p, PmcEntity m, Session s, String k, List<Component> lines) {
        int i = idx(k);
        int r = price(p, m, s, k, 0), x = price(p, m, s, k, 1);
        int have = Currency.count(p);
        lines.add(Component.translatable("crow.encroach.quote", r, x, itemName(i)));
        List<Component> ch = new ArrayList<>(); List<Boolean> red = new ArrayList<>();
        s.ids.clear();
        s.ids.add("pay:" + k + ":r"); ch.add(Component.translatable("crow.encroach.pay.rough", r)); red.add(have < r);
        s.ids.add("pay:" + k + ":x"); ch.add(Component.translatable("crow.encroach.pay.exact", x)); red.add(have < x);
        s.ids.add("pay:" + k + ":i"); ch.add(Component.translatable("crow.encroach.pay.item", itemName(i))); red.add(countItem(p, i) < ITEM_N[i]);
        s.ids.add("back:" + k); ch.add(Component.translatable("crow.encroach.other")); red.add(false);
        show(p, m, s, lines, ch, red, false, false);
    }

    static void show(ServerPlayer p, PmcEntity m, Session s, List<Component> lines, List<Component> choices, List<Boolean> red, boolean close, boolean first) {
        CompoundTag t = new CompoundTag();
        ListTag ls = new ListTag(), vs = new ListTag();
        for (Component c : lines) { ls.add(StringTag.valueOf(Component.Serializer.toJson(c, p.registryAccess()))); vs.add(StringTag.valueOf("")); }
        t.put("Lines", ls); t.put("Voices", vs);
        t.putBoolean("Mask", false);
        t.putString("Shot", "A");
        ListTag cl = new ListTag();
        for (int i = 0; i < choices.size(); i++) {
            CompoundTag ct = new CompoundTag();
            ct.putString("Text", Component.Serializer.toJson(choices.get(i), p.registryAccess()));
            ct.putBoolean("Red", red.get(i));
            cl.add(ct);
        }
        t.put("Choices", cl);
        t.putBoolean("Close", close); t.putInt("Then", 0);
        if (close) s.ending = true;
        t.putBoolean("First", first);
        CrowData d = CrowData.get(p.server);
        t.putInt("Rep", d.trades(p.getUUID()));
        t.putString("RepLevel", Component.Serializer.toJson(trustLabel(d.trust(p.getUUID())), p.registryAccess()));
        t.putInt("Tickets", Currency.count(p));
        t.putString("Top", Component.Serializer.toJson(Component.translatable("crow.encroach.top", trustLabel(d.trust(p.getUUID())), d.trades(p.getUUID()), Currency.count(p)), p.registryAccess()));
        t.putString("Name", Component.Serializer.toJson(Component.translatable("crow.encroach.title", m.getCustomName() == null ? Component.literal("?") : m.getCustomName()), p.registryAccess()));
        s.lastSent = p.tickCount;
        Crow.talking(m, p.serverLevel().getGameTime());
        PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(m.getId(), t));
    }
    static Component trustLabel(CrowData.Trust t) {
        return Component.translatable("crow.encroach.trust." + t.name().toLowerCase()).withStyle(t == CrowData.Trust.REGULAR ? ChatFormatting.GOLD : t == CrowData.Trust.KNOWN ? ChatFormatting.AQUA : ChatFormatting.GRAY);
    }

    // ---------------------------------------------------------------- 대답 · 끝
    public static void choose(ServerPlayer p, int entity, int index) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.entity != entity || s.ending || index < 0 || index >= s.ids.size()) return;
        if (!(p.level().getEntity(entity) instanceof PmcEntity m) || !m.isAlive() || !m.crow()) { SESSIONS.remove(p.getUUID()); return; }
        String id = s.ids.get(index);
        m.holdTalk(p, 400);
        ServerLevel l = p.serverLevel();
        CrowData d = CrowData.get(p.server);
        List<Component> lines = new ArrayList<>();
        if (id.equals("bye") || id.equals("done")) {
            lines.add(Component.translatable("crow.encroach.leave." + p.getRandom().nextInt(3)));
            show(p, m, s, lines, List.of(), List.of(), true, false);
            return;
        }
        if (id.equals("more")) { lines.add(Component.translatable("crow.encroach.hub")); hub(p, m, s, lines, false); return; }
        String[] a = id.split(":");
        String k = a[1];
        if (a[0].equals("ask")) {
            Info in = info(l, p, k, false);
            if (!in.ok) { lines.add(Component.translatable("crow.encroach.none." + k)); hub(p, m, s, lines, false); return; }
            if (!s.bump.containsKey(k)) s.bump.put(k, p.getRandom().nextDouble() < CrowConfig.BUMP_CHANCE.get() ? 1.5F : 1.0F);
            if (s.bump.get(k) > 1.0F) lines.add(Component.translatable("crow.encroach.bump"));
            quote(p, m, s, k, lines);
            return;
        }
        if (a[0].equals("back")) {
            if (s.bump.getOrDefault(k, 1.0F) > 1.0F) { d.refuse(p.getUUID(), k, l.getDayTime() / 24000L); lines.add(Component.translatable("crow.encroach.refused")); }
            else lines.add(Component.translatable("crow.encroach.hub"));
            hub(p, m, s, lines, false);
            return;
        }
        if (a[0].equals("pay")) {
            int i = idx(k);
            boolean exact = !a[2].equals("r");
            boolean ok;
            if (a[2].equals("i")) ok = countItem(p, i) >= ITEM_N[i] && takeItem(p, i, ITEM_N[i]);
            else { int n = price(p, m, s, k, exact ? 1 : 0); ok = Currency.count(p) >= n && Currency.take(p, n); }
            if (!ok) { lines.add(Component.translatable("crow.encroach.short")); quote(p, m, s, k, lines); return; }
            Info in = info(l, p, k, true);
            boolean wrong = d.trust(p.getUUID()) == CrowData.Trust.STRANGER && p.getRandom().nextDouble() < CrowConfig.WRONG_CHANCE.get();
            if (wrong) in = in.skewed(p.getRandom());
            Component ans = in.ok ? answer(l, p, k, in, exact) : Component.translatable("crow.encroach.none." + k);
            d.traded(p.getUUID());
            Crow.paid(m);
            lines.add(Component.translatable("crow.encroach.paid." + p.getRandom().nextInt(3)));
            lines.add(ans);
            if (d.trust(p.getUUID()) == CrowData.Trust.REGULAR && p.getRandom().nextDouble() < CrowConfig.RUMOR_CHANCE.get())
                lines.add(Component.translatable("crow.encroach.rumor." + p.getRandom().nextInt(6)).withStyle(ChatFormatting.GRAY));
            giveNote(p, m, ans);
            s.bump.remove(k);
            s.ids.clear();
            List<Component> ch = List.of(Component.translatable("crow.encroach.more"), Component.translatable("crow.encroach.done"));
            s.ids.add("more"); s.ids.add("done");
            show(p, m, s, lines, ch, List.of(false, false), false, false);
        }
    }
    public static void end(ServerPlayer p, int entity, int then) {
        Session s = SESSIONS.remove(p.getUUID());
        if (s == null || s.entity != entity) return;
        if (p.level().getEntity(entity) instanceof PmcEntity m && m.isAlive() && m.crow()) Crow.leave(m);
    }
    /** 정보상이 연막을 침: 대화를 바로 닫음 */
    public static void abortFor(PmcEntity m) {
        if (!(m.level() instanceof ServerLevel l)) return;
        SESSIONS.entrySet().removeIf(en -> {
            if (en.getValue().entity != m.getId()) return false;
            ServerPlayer p = l.getServer().getPlayerList().getPlayer(en.getKey());
            if (p != null) PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(m.getId(), closeTag()));
            return true;
        });
    }
    static CompoundTag closeTag() {
        CompoundTag t = new CompoundTag();
        t.put("Lines", new ListTag()); t.put("Choices", new ListTag()); t.putBoolean("Close", true); t.putInt("Then", 0); t.putBoolean("Abort", true);
        return t;
    }
    /** 끊김 검사 (5틱마다): 정보상이 사라짐 · 10칸 넘게 떨어짐 */
    public static void serverTick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty() || e.getServer().getTickCount() % 5 != 0) return;
        SESSIONS.entrySet().removeIf(en -> {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            Session s = en.getValue();
            if (p == null) return true;
            if (!(p.level().getEntity(s.entity) instanceof PmcEntity m) || !m.isAlive() || m.distanceTo(p) > 10) {
                PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(s.entity, closeTag()));
                if (p.level().getEntity(s.entity) instanceof PmcEntity m2 && m2.crow()) Crow.leave(m2);
                return true;
            }
            if (s.ending) return p.tickCount - s.lastSent > 600;
            m.holdTalk(p, 40);
            Crow.talking(m, p.serverLevel().getGameTime());
            return false;
        });
    }

    // ---------------------------------------------------------------- 값
    static int idx(String k) { for (int i = 0; i < KINDS.length; i++) if (KINDS[i].equals(k)) return i; return 0; }
    static int price(ServerPlayer p, PmcEntity m, Session s, String k, int q) {
        CrowData.Trust t = CrowData.get(p.server).trust(p.getUUID());
        double mul = (m.crowSt == null ? 1.0 : m.crowSt.priceMul) * (t == CrowData.Trust.REGULAR ? 0.7 : t == CrowData.Trust.KNOWN ? 0.85 : 1.0) * s.bump.getOrDefault(k, 1.0F);
        return Math.max(1, (int) Math.round(PRICE[idx(k)][q] * mul));
    }
    public static Component itemName(int i) { return Component.translatable("crow.encroach.item." + ITEM[i], ITEM_N[i]); }
    static Predicate<ItemStack> itemTest(int i) {
        return switch (ITEM[i]) {
            case "ammo" -> st -> {
                String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
                return com.example.encroach.EncroachMod.TACZ ? id.equals("tacz:ammo") : st.is(Items.ARROW);
            };
            case "filter" -> st -> st.is(com.encroach.tacgear.registry.ModItems.GAS_MASK_FILTER.get());
            case "food" -> st -> st.has(DataComponents.FOOD) && com.example.encroach.body.Medical.def(st) == null;
            default -> st -> com.example.encroach.body.Medical.def(st) != null;
        };
    }
    public static int countItem(ServerPlayer p, int i) {
        Predicate<ItemStack> f = itemTest(i); int n = 0;
        for (ItemStack st : p.getInventory().items) if (!st.isEmpty() && f.test(st)) n += st.getCount();
        return n;
    }
    public static boolean takeItem(ServerPlayer p, int i, int n) {
        Predicate<ItemStack> f = itemTest(i);
        for (ItemStack st : p.getInventory().items) {
            if (n <= 0) break;
            if (st.isEmpty() || !f.test(st)) continue;
            int k = Math.min(n, st.getCount()); st.shrink(k); n -= k;
        }
        p.getInventory().setChanged();
        return n <= 0;
    }

    // ---------------------------------------------------------------- 정보
    record Info(boolean ok, int x, int z, long when, int n, Component extra) {
        static final Info NONE = new Info(false, 0, 0, 0, 0, Component.empty());
        Info skewed(net.minecraft.util.RandomSource r) {
            if (r.nextBoolean() || when <= 0) {
                double a = r.nextDouble() * Math.PI * 2, d = 40 + r.nextDouble() * 40;
                return new Info(ok, Mth.floor(x + Math.cos(a) * d), Mth.floor(z + Math.sin(a) * d), when, n, extra);
            }
            return new Info(ok, x, z, when + (r.nextBoolean() ? 24000 : -24000), n, extra);
        }
    }
    /** sell = 판매 확정 (아직 안 정해진 다음 이벤트 자리를 이 사람 근처로 미리 정함) */
    static Info info(ServerLevel l, ServerPlayer p, String k, boolean sell) {
        long now = l.getGameTime();
        var s = l.getServer();
        switch (k) {
            case "supply" -> {
                SupplyData d = SupplyData.get(s);
                if (d.active()) return new Info(true, d.x, d.z, d.phase == SupplyData.COUNTDOWN ? d.dropAt : now, 0, Component.empty());
                if (d.next < 0) return Info.NONE;
                if (sell) SupplyEvents.preRoll(l, d, p);
                return new Info(true, d.pre ? d.preX : p.getBlockX(), d.pre ? d.preZ : p.getBlockZ(), d.next + SupplyConfig.COUNTDOWN.get(), 0, Component.empty());
            }
            case "blockade" -> {
                BlockadeData d = BlockadeData.get(s);
                if (d.active()) return new Info(true, d.cx, d.cz, d.phase == BlockadeData.WARNED ? d.startAt : now, d.radius, Component.empty());
                if (d.next < 0) return Info.NONE;
                if (sell) Blockade.preRoll(l, d, p);
                return new Info(true, d.pre ? d.preX : p.getBlockX(), d.pre ? d.preZ : p.getBlockZ(), d.next + QuarantineConfig.WARN.get(), QuarantineConfig.RADIUS.get(), Component.empty());
            }
            case "caravan" -> {
                CaravanData d = CaravanData.get(s);
                if (d.active()) return new Info(true, d.x, d.z, d.phase == CaravanData.ANNOUNCED ? d.openAt : now, 0, Component.empty());
                if (d.next < 0) return Info.NONE;
                if (sell) CaravanEvents.preRoll(l, d, p);
                return new Info(true, d.pre ? d.preX : p.getBlockX(), d.pre ? d.preZ : p.getBlockZ(), d.next + CaravanConfig.LEAD.get(), 0, Component.empty());
            }
            default -> {                                                                   // 근처 갱단 (256칸 안 가장 가까운 무리)
                PmcSquad best = null; double bd = 256 * 256; PmcEntity at = null;
                for (PmcSquad q : PmcSquad.allSquads()) {
                    if (q.faction() != PmcEntity.Faction.GANG) continue;
                    for (PmcEntity e : q.members()) {
                        if (!e.isAlive() || e.level() != l) continue;
                        double dd = e.distanceToSqr(p);
                        if (dd < bd) { bd = dd; best = q; at = e; }
                        break;
                    }
                }
                if (best == null) return Info.NONE;
                int n = 0; Component w = Component.translatable("crow.encroach.bare");
                for (PmcEntity e : best.members()) {
                    if (!e.isAlive()) continue;
                    n++;
                    if (e.role == PmcEntity.Role.GANG_LEADER && !e.getMainHandItem().isEmpty()) w = e.getMainHandItem().getHoverName();
                }
                return new Info(true, at.getBlockX(), at.getBlockZ(), -1, n, w);
            }
        }
    }
    static Component answer(ServerLevel l, ServerPlayer p, String k, Info in, boolean exact) {
        Component dir = Component.translatable("dlg.encroach.dir." + CrowMod.dir(in.x - p.getX(), in.z - p.getZ()));
        String xz = in.x + ", " + in.z;
        if (k.equals("gang")) {
            int dist = Math.max(25, (int) (Math.round(Math.sqrt(Math.pow(in.x - p.getX(), 2) + Math.pow(in.z - p.getZ(), 2)) / 25.0) * 25));
            return exact ? Component.translatable("crow.encroach.ans.gang.exact", xz, in.n, in.extra) : Component.translatable("crow.encroach.ans.gang.rough", dir, dist);
        }
        return exact ? Component.translatable("crow.encroach.ans." + k + ".exact", xz, whenExact(l, in.when), in.n)
                     : Component.translatable("crow.encroach.ans." + k + ".rough", dir, whenRough(l, in.when));
    }
    static Component whenRough(ServerLevel l, long when) {
        long dt = when - l.getGameTime();
        if (dt <= 0) return Component.translatable("crow.encroach.when.now");
        return Component.translatable("crow.encroach.when.days", (int) Math.max(1, Math.ceil(dt / 24000.0)));
    }
    static Component whenExact(ServerLevel l, long when) {
        long dt = when - l.getGameTime();
        if (dt <= 0) return Component.translatable("crow.encroach.when.now");
        long target = l.getDayTime() + dt;
        long day = target / 24000L + 1;
        int hour = (int) ((target % 24000L) / 1000L + 6) % 24;
        return Component.translatable("crow.encroach.when.at", day, hour);
    }
    /** 산 정보를 '까마귀 쪽지'로 (종이 · 설명에 내용) */
    static void giveNote(ServerPlayer p, PmcEntity m, Component ans) {
        ItemStack note = new ItemStack(Items.PAPER);
        note.set(DataComponents.CUSTOM_NAME, Component.translatable("crow.encroach.note.name").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.WHITE)));
        List<Component> lore = new ArrayList<>();
        lore.add(ans.copy().withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY)));
        lore.add(Component.translatable("crow.encroach.note.from", m.getCustomName() == null ? Component.literal("?") : m.getCustomName()).withStyle(s -> s.withItalic(true).withColor(ChatFormatting.DARK_GRAY)));
        note.set(DataComponents.LORE, new ItemLore(lore));
        if (!p.getInventory().add(note)) p.drop(note, false);
    }
}

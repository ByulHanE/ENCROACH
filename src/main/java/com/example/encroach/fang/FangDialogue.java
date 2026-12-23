package com.example.encroach.fang;

import com.example.encroach.caravan.dialogue.DialoguePayloads;
import com.example.encroach.econ.Currency;
import com.example.encroach.entity.npc.Fang;
import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * 굶주린 송곳니 '먹을 거 내놔' (서버, 12/12). 덫에 걸린 사람을 둘러싸면 우두머리가 먼저 말을 걺 (캐러밴 · 까마귀 · 녹슨 바퀴와 같은 화면).
 *  요구: 가진 식량 · 물(생수 · 정화한 물)의 40~60%. 가진 게 없으면 침을 뱉고 그냥 감.
 *  흥정(한 번): 사냥터의 굶주림이 낮을수록 20~40% 덜 가져가고, 높을수록 화를 내며 30% 더 가져감.
 *  내놓음 → 가져가고 흩어짐 (그날 밤 다시 안 노림). 거부 · 그냥 닫음 · 10칸 넘게 달아남 → 덮침.
 */
public final class FangDialogue {
    private FangDialogue() {}

    static final class Session {
        final int entity; final long hunt; int food, water; boolean haggled, ending, settled; int lastSent;
        final List<String> ids = new ArrayList<>();
        Session(int e, long h) { entity = e; hunt = h; }
    }
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    public static boolean talking(ServerPlayer p) { return SESSIONS.containsKey(p.getUUID()); }

    static boolean isWater(ItemStack st) {
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        return id.equals("encroach:bottled_water") || id.equals("encroach:purified_water");
    }
    static final Predicate<ItemStack> FOOD = st -> !isWater(st) && st.has(DataComponents.FOOD) && com.example.encroach.body.Medical.def(st) == null;
    static final Predicate<ItemStack> WATER = FangDialogue::isWater;
    static int count(ServerPlayer p, Predicate<ItemStack> f) {
        int n = 0;
        for (ItemStack st : p.getInventory().items) if (!st.isEmpty() && f.test(st)) n += st.getCount();
        return n;
    }
    static void take(ServerPlayer p, Predicate<ItemStack> f, int n) {
        for (ItemStack st : p.getInventory().items) {
            if (n <= 0) break;
            if (st.isEmpty() || !f.test(st)) continue;
            int k = Math.min(n, st.getCount()); st.shrink(k); n -= k;
        }
        p.getInventory().setChanged();
    }
    static int part(int have, double pct) { return have <= 0 ? 0 : Math.max(1, Math.min(have, (int) Math.round(have * pct))); }

    // ---------------------------------------------------------------- 시작 (우두머리가 다가와 말을 걺)
    public static void start(ServerPlayer p, PmcEntity m, long hunt) {
        FangData.Hunt h = FangMod.hunt(hunt);
        if (h == null || m.downed()) return;
        Session s = new Session(m.getId(), hunt);
        SESSIONS.put(p.getUUID(), s);
        FangMod.markTalked(hunt);
        m.holdTalk(p, 400);
        RandomSource r = p.getRandom();
        double pct = FangConfig.TAKE_MIN.get() + r.nextDouble() * Math.max(0, FangConfig.TAKE_MAX.get() - FangConfig.TAKE_MIN.get());
        s.food = part(count(p, FOOD), pct); s.water = part(count(p, WATER), pct);
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("fang.encroach.greet." + r.nextInt(3)));
        if (s.food + s.water == 0) {                                              // 빈손: 침을 뱉고 감
            lines.add(Component.translatable("fang.encroach.empty." + r.nextInt(2)));
            s.settled = true;
            show(p, m, s, lines, List.of(), List.of(), true, true);
            FangMod.release(p.serverLevel(), h, p);
            return;
        }
        Fang.act(m, PmcAction.GANG_FANG_PRESS);
        quote(p, m, s, lines, true);
    }

    static Component goods(Session s) {
        if (s.water <= 0) return Component.translatable("fang.encroach.goods.food", s.food);
        if (s.food <= 0) return Component.translatable("fang.encroach.goods.water", s.water);
        return Component.translatable("fang.encroach.goods.both", s.food, s.water);
    }
    static void quote(ServerPlayer p, PmcEntity m, Session s, List<Component> lines, boolean first) {
        lines.add(Component.translatable("fang.encroach.demand", goods(s)));
        List<Component> ch = new ArrayList<>(); List<Boolean> red = new ArrayList<>();
        s.ids.clear();
        s.ids.add("give"); ch.add(Component.translatable("fang.encroach.give", goods(s))); red.add(false);
        if (!s.haggled) { s.ids.add("haggle"); ch.add(Component.translatable("fang.encroach.haggle")); red.add(false); }
        s.ids.add("refuse"); ch.add(Component.translatable("fang.encroach.refuse")); red.add(true);
        show(p, m, s, lines, ch, red, false, first);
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
        t.putInt("Rep", 0);
        t.putString("RepLevel", Component.Serializer.toJson(Component.translatable("faction.encroach.hungry_fang").withStyle(ChatFormatting.DARK_RED), p.registryAccess()));
        t.putInt("Tickets", Currency.count(p));
        t.putString("Top", Component.Serializer.toJson(Component.translatable("fang.encroach.top", count(p, FOOD), count(p, WATER)), p.registryAccess()));
        t.putString("Name", Component.Serializer.toJson(Component.translatable("fang.encroach.title"), p.registryAccess()));
        s.lastSent = p.tickCount;
        PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(m.getId(), t));
    }

    // ---------------------------------------------------------------- 대답 · 끝
    public static void choose(ServerPlayer p, int entity, int index) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.entity != entity || s.ending || index < 0 || index >= s.ids.size()) return;
        if (!(p.level().getEntity(entity) instanceof PmcEntity m) || !m.isAlive()) { SESSIONS.remove(p.getUUID()); return; }
        ServerLevel l = p.serverLevel();
        FangData.Hunt h = FangMod.hunt(s.hunt);
        if (h == null) { SESSIONS.remove(p.getUUID()); return; }
        m.holdTalk(p, 400);
        List<Component> lines = new ArrayList<>();
        RandomSource r = p.getRandom();
        switch (s.ids.get(index)) {
            case "give" -> {
                take(p, FOOD, s.food); take(p, WATER, s.water);                  // 모자라면 있는 만큼 (숨길 수 없음)
                s.settled = true;
                lines.add(Component.translatable("fang.encroach.took." + r.nextInt(3)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
                m.voice("hf_take");
                FangMod.release(l, h, p);
            }
            case "haggle" -> {
                s.haggled = true;
                double good = 0.2 + 0.5 * (1 - h.hunger), angry = 0.05 + 0.35 * h.hunger, x = r.nextDouble();
                if (x < good) {
                    double cut = 0.2 + r.nextDouble() * 0.2;
                    s.food = s.food <= 0 ? 0 : Math.max(1, (int) Math.round(s.food * (1 - cut))); s.water = s.water <= 0 ? 0 : Math.max(1, (int) Math.round(s.water * (1 - cut)));
                    lines.add(Component.translatable("fang.encroach.haggle.down." + r.nextInt(2)));
                } else if (x < good + angry) {
                    int hf = count(p, FOOD), hw = count(p, WATER);
                    s.food = Math.min(hf, (int) Math.ceil(s.food * 1.3)); s.water = Math.min(hw, (int) Math.ceil(s.water * 1.3));
                    lines.add(Component.translatable("fang.encroach.haggle.up." + r.nextInt(2)));
                } else lines.add(Component.translatable("fang.encroach.haggle.same." + r.nextInt(2)));
                quote(p, m, s, lines, false);
            }
            default -> {
                s.settled = true;
                lines.add(Component.translatable("fang.encroach.refused." + r.nextInt(2)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
                SESSIONS.remove(p.getUUID());
                FangMod.rush(l, h, p);
            }
        }
    }
    public static void end(ServerPlayer p, int entity, int then) {
        Session s = SESSIONS.remove(p.getUUID());
        if (s == null || s.entity != entity || s.settled) return;
        FangData.Hunt h = FangMod.hunt(s.hunt);                                   // 답 없이 닫음 = 거부
        if (h != null) FangMod.rush(p.serverLevel(), h, p);
    }
    static CompoundTag closeTag() {
        CompoundTag t = new CompoundTag();
        t.put("Lines", new ListTag()); t.put("Choices", new ListTag()); t.putBoolean("Close", true); t.putInt("Then", 0); t.putBoolean("Abort", true);
        return t;
    }
    static void abortFor(long hunt, ServerLevel l) {
        SESSIONS.entrySet().removeIf(en -> {
            if (en.getValue().hunt != hunt || en.getValue().settled) return false;
            ServerPlayer p = l.getServer().getPlayerList().getPlayer(en.getKey());
            if (p != null) PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(en.getValue().entity, closeTag()));
            return true;
        });
    }
    /** 끊김 검사 (5틱마다): 우두머리가 쓰러짐 · 10칸 넘게 달아남 · 누가 맞음 → 덮침 */
    public static void serverTick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty() || e.getServer().getTickCount() % 5 != 0) return;
        List<Runnable> after = new ArrayList<>();
        SESSIONS.entrySet().removeIf(en -> {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            Session s = en.getValue();
            if (p == null) return true;
            if (s.ending) return p.tickCount - s.lastSent > 600;
            if (!(p.level().getEntity(s.entity) instanceof PmcEntity m) || !m.isAlive() || m.downed() || m.distanceTo(p) > 10
                    || m.getLastHurtByMob() != null && m.tickCount - m.getLastHurtByMobTimestamp() < 10) {
                PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(s.entity, closeTag()));
                FangData.Hunt h = FangMod.hunt(s.hunt);
                if (h != null) after.add(() -> FangMod.rush(p.serverLevel(), h, p));
                return true;
            }
            m.holdTalk(p, 40);
            return false;
        });
        after.forEach(Runnable::run);
    }
}

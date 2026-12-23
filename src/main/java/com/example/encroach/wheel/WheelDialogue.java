package com.example.encroach.wheel;

import com.example.encroach.caravan.dialogue.DialoguePayloads;
import com.example.encroach.crow.CrowDialogue;
import com.example.encroach.econ.Currency;
import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.Wheel;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 녹슨 바퀴 통행료 대화 (서버, 12/12). 캐러밴 · 까마귀와 같은 대화 화면 (DialoguePayloads.Show) — 우두머리에게 말을 걸면 시작.
 *  값: 가진 배급표의 20~35% (최소 3장) · 또는 물건 (탄약이 넉넉하면 탄약, 아니면 식량 — 같은 비율, 최소 15발 / 2개).
 *  흥정(한 번): 우두머리 기분(검문소마다 정해짐)에 따라 20~40% 깎아 줌 · 그대로 · 화나서 30% 올림.
 *  내면: 오늘 하루 이 검문소는 공짜 (우두머리가 손짓). 안 내겠다고 하면: 우두머리가 신호 → 검문소 전체 적대.
 *  '생각해 볼게'는 그냥 끝 — 대신 안 내고 건너다 들키면 적대 (WheelMod.crossed).
 */
public final class WheelDialogue {
    private WheelDialogue() {}
    static final int AMMO = 0, FOOD = 2;                                         // CrowDialogue.ITEM 번호

    static final class Session {
        final int entity; final long cp; int tickets, item, itemN; boolean haggled, ending; int lastSent;
        final List<String> ids = new ArrayList<>();
        Session(int e, long c) { entity = e; cp = c; }
    }
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    public static boolean talking(ServerPlayer p) { return SESSIONS.containsKey(p.getUUID()); }

    // ---------------------------------------------------------------- 시작
    public static void start(ServerPlayer p, PmcEntity m) {
        ServerLevel l = p.serverLevel();
        WheelData.Cp cp = WheelMod.cpOf(m);
        if (cp == null || m.role != PmcEntity.Role.WHEEL_LEADER || m.downed()) return;
        long now = l.getGameTime();
        if (cp.hostile.containsKey(p.getUUID()) || Wheel.hostile(m, p, now)) { p.displayClientMessage(Component.translatable("wheel.encroach.no_talk").withStyle(ChatFormatting.GOLD), true); return; }
        Session old = SESSIONS.get(p.getUUID());
        if (old != null && old.entity == m.getId() && !old.ending) return;
        Session s = new Session(m.getId(), cp.id);
        SESSIONS.put(p.getUUID(), s);
        m.holdTalk(p, 400);
        List<Component> lines = new ArrayList<>();
        if (WheelMod.paid(cp.id, p, l)) {
            lines.add(Component.translatable("wheel.encroach.paid_already." + p.getRandom().nextInt(2)));
            show(p, m, s, lines, List.of(), List.of(), true, true);
            Wheel.act(m, PmcAction.GANG_WHEEL_WAVE);
            return;
        }
        RandomSource r = p.getRandom();
        double pct = WheelConfig.TOLL_MIN.get() + r.nextDouble() * Math.max(0, WheelConfig.TOLL_MAX.get() - WheelConfig.TOLL_MIN.get());
        s.tickets = Math.max(WheelConfig.TOLL_FLOOR.get(), (int) Math.round(Currency.count(p) * pct));
        int ammo = CrowDialogue.countItem(p, AMMO), food = CrowDialogue.countItem(p, FOOD);
        if (ammo >= WheelConfig.AMMO_FLOOR.get() || food < WheelConfig.FOOD_FLOOR.get()) { s.item = AMMO; s.itemN = Math.max(WheelConfig.AMMO_FLOOR.get(), (int) Math.round(ammo * pct)); }
        else { s.item = FOOD; s.itemN = Math.max(WheelConfig.FOOD_FLOOR.get(), (int) Math.round(food * pct)); }
        Wheel.act(m, PmcAction.GANG_WHEEL_HAGGLE);
        lines.add(Component.translatable("wheel.encroach.greet." + r.nextInt(3)));
        quote(p, m, s, lines, true);
    }

    static Component itemText(Session s) { return Component.translatable("crow.encroach.item." + (s.item == AMMO ? "ammo" : "food"), s.itemN); }

    static void quote(ServerPlayer p, PmcEntity m, Session s, List<Component> lines, boolean first) {
        lines.add(Component.translatable("wheel.encroach.toll", s.tickets, itemText(s)));
        List<Component> ch = new ArrayList<>(); List<Boolean> red = new ArrayList<>();
        s.ids.clear();
        s.ids.add("tickets"); ch.add(Component.translatable("wheel.encroach.pay.tickets", s.tickets)); red.add(Currency.count(p) < s.tickets);
        s.ids.add("item"); ch.add(Component.translatable("wheel.encroach.pay.item", itemText(s))); red.add(CrowDialogue.countItem(p, s.item) < s.itemN);
        if (!s.haggled) { s.ids.add("haggle"); ch.add(Component.translatable("wheel.encroach.haggle")); red.add(false); }
        s.ids.add("refuse"); ch.add(Component.translatable("wheel.encroach.refuse")); red.add(true);
        s.ids.add("later"); ch.add(Component.translatable("wheel.encroach.later")); red.add(false);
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
        t.putString("RepLevel", Component.Serializer.toJson(Component.translatable("faction.encroach.rusty_wheel").withStyle(ChatFormatting.GOLD), p.registryAccess()));
        t.putInt("Tickets", Currency.count(p));
        t.putString("Top", Component.Serializer.toJson(Component.translatable("wheel.encroach.top", Currency.count(p)), p.registryAccess()));
        t.putString("Name", Component.Serializer.toJson(Component.translatable("wheel.encroach.title"), p.registryAccess()));
        s.lastSent = p.tickCount;
        PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(m.getId(), t));
    }

    // ---------------------------------------------------------------- 대답 · 끝
    public static void choose(ServerPlayer p, int entity, int index) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.entity != entity || s.ending || index < 0 || index >= s.ids.size()) return;
        if (!(p.level().getEntity(entity) instanceof PmcEntity m) || !m.isAlive()) { SESSIONS.remove(p.getUUID()); return; }
        ServerLevel l = p.serverLevel();
        String id = s.ids.get(index);
        m.holdTalk(p, 400);
        List<Component> lines = new ArrayList<>();
        RandomSource r = p.getRandom();
        switch (id) {
            case "tickets", "item" -> {
                boolean ok = id.equals("tickets") ? Currency.count(p) >= s.tickets && Currency.take(p, s.tickets)
                        : CrowDialogue.countItem(p, s.item) >= s.itemN && CrowDialogue.takeItem(p, s.item, s.itemN);
                if (!ok) { lines.add(Component.translatable("wheel.encroach.short")); quote(p, m, s, lines, false); return; }
                WheelMod.pay(s.cp, p, l);
                lines.add(Component.translatable("wheel.encroach.paid." + r.nextInt(3)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
                Wheel.act(m, PmcAction.GANG_WHEEL_WAVE);
                m.voice("rw_pass");
            }
            case "haggle" -> {
                s.haggled = true;
                WheelData.Cp cp = WheelData.get(p.server).byId(s.cp);
                float mood = cp == null ? 0.5F : cp.mood;
                double good = 0.2 + 0.5 * mood, angry = 0.05 + 0.3 * (1 - mood), x = r.nextDouble();
                if (x < good) {
                    double cut = WheelConfig.DISCOUNT_MIN.get() + r.nextDouble() * Math.max(0, WheelConfig.DISCOUNT_MAX.get() - WheelConfig.DISCOUNT_MIN.get());
                    s.tickets = Math.max(1, (int) Math.round(s.tickets * (1 - cut))); s.itemN = Math.max(1, (int) Math.round(s.itemN * (1 - cut)));
                    lines.add(Component.translatable("wheel.encroach.haggle.down." + r.nextInt(2)));
                } else if (x < good + angry) {
                    double up = 1 + WheelConfig.RAISE.get();
                    s.tickets = (int) Math.ceil(s.tickets * up); s.itemN = (int) Math.ceil(s.itemN * up);
                    lines.add(Component.translatable("wheel.encroach.haggle.up." + r.nextInt(2)));
                } else lines.add(Component.translatable("wheel.encroach.haggle.same." + r.nextInt(2)));
                quote(p, m, s, lines, false);
            }
            case "refuse" -> {
                lines.add(Component.translatable("wheel.encroach.refused." + r.nextInt(2)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
                SESSIONS.remove(p.getUUID());
                Wheel.signal(m, p);
            }
            default -> {
                lines.add(Component.translatable("wheel.encroach.later_reply." + r.nextInt(2)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
            }
        }
    }
    public static void end(ServerPlayer p, int entity, int then) {
        Session s = SESSIONS.remove(p.getUUID());
        if (s == null || s.entity != entity) return;
        if (p.level().getEntity(entity) instanceof PmcEntity m && m.action() == PmcAction.GANG_WHEEL_HAGGLE) Wheel.act(m, PmcAction.NONE);
    }
    static CompoundTag closeTag() {
        CompoundTag t = new CompoundTag();
        t.put("Lines", new ListTag()); t.put("Choices", new ListTag()); t.putBoolean("Close", true); t.putInt("Then", 0); t.putBoolean("Abort", true);
        return t;
    }
    /** 검문소를 걷어 감: 그 검문소 대화를 닫음 */
    static void abortFor(long cp, ServerLevel l) {
        SESSIONS.entrySet().removeIf(en -> {
            if (en.getValue().cp != cp) return false;
            ServerPlayer p = l.getServer().getPlayerList().getPlayer(en.getKey());
            if (p != null) PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(en.getValue().entity, closeTag()));
            return true;
        });
    }
    /** 끊김 검사 (5틱마다): 우두머리가 쓰러짐 · 10칸 넘게 떨어짐 · 맞음 */
    public static void serverTick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty() || e.getServer().getTickCount() % 5 != 0) return;
        SESSIONS.entrySet().removeIf(en -> {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            Session s = en.getValue();
            if (p == null) return true;
            if (!(p.level().getEntity(s.entity) instanceof PmcEntity m) || !m.isAlive() || m.downed() || m.distanceTo(p) > 10
                    || m.getLastHurtByMob() != null && m.tickCount - m.getLastHurtByMobTimestamp() < 10) {
                PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(s.entity, closeTag()));
                if (p.level().getEntity(s.entity) instanceof PmcEntity m2 && m2.action() == PmcAction.GANG_WHEEL_HAGGLE) Wheel.act(m2, PmcAction.NONE);
                return true;
            }
            if (s.ending) return p.tickCount - s.lastSent > 600;
            m.holdTalk(p, 40);
            if (m.action() == PmcAction.NONE) Wheel.act(m, PmcAction.GANG_WHEEL_HAGGLE);
            return false;
        });
    }
}

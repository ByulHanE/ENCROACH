package com.example.encroach.vigil;

import com.example.encroach.caravan.dialogue.DialoguePayloads;
import com.example.encroach.econ.Currency;
import com.example.encroach.entity.npc.PmcEntity;
import com.encroach.tacgear.item.GasMaskItem;
import com.example.encroach.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 비질리아 '심판을 받아들여라' (서버, 12/12). 문이 닫히면 사제가 제단 앞에서 설교하고 말을 걺 (캐러밴 · 까마귀 · 녹슨 바퀴 · 굶주린 송곳니와 같은 화면).
 *  요구: 가진 해독 물건(해독제 · 고농축 해독제 · 해독 주사)과 방독면(쓰고 있는 것까지) 전부 — 제단 앞에서 부숨 (가져가지 않음).
 *  흥정(한 번): 사제의 믿음이 약할수록 하나(방독면 → 고농축 → 해독 주사 → 해독제 순)는 남겨 줌 · 강하면 화를 내며 거부로 바뀜.
 *  내려놓음 → 문이 열리고 "밤새 깨어 있으라" (그날 다시 안 노림). 거부 · 그냥 닫음 · 16칸 넘게 달아남 → 종 · 사슬 · 피 병.
 *  가진 게 없으면: "깨끗한 자" — 그냥 풀려남.
 */
public final class VigilDialogue {
    private VigilDialogue() {}

    static final class Session {
        final int entity; final long shelter; boolean haggled, ending, settled; int lastSent; Item keep;
        final List<String> ids = new ArrayList<>();
        Session(int e, long h) { entity = e; shelter = h; }
    }
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    public static boolean talking(ServerPlayer p) { return SESSIONS.containsKey(p.getUUID()); }

    static boolean cure(ItemStack st) {
        Item i = st.getItem();
        return i == ModItems.ANTIDOTE.get() || i == ModItems.CONCENTRATED_ANTIDOTE.get() || i == ModItems.DETOX_INJECTION.get();
    }
    static boolean mask(ItemStack st) { return st.getItem() instanceof GasMaskItem; }
    static boolean sin(ItemStack st) { return !st.isEmpty() && (cure(st) || mask(st)); }
    static int[] count(ServerPlayer p) {
        int c = 0, m = 0;
        for (ItemStack st : p.getInventory().items) if (!st.isEmpty()) { if (cure(st)) c += st.getCount(); else if (mask(st)) m += st.getCount(); }
        for (ItemStack st : p.getInventory().offhand) if (!st.isEmpty()) { if (cure(st)) c += st.getCount(); else if (mask(st)) m += st.getCount(); }
        if (mask(p.getItemBySlot(EquipmentSlot.HEAD))) m++;
        return new int[]{c, m};
    }
    /** 남겨 줄 하나: 방독면 → 고농축 해독제 → 해독 주사 → 해독제 */
    static Item mostPrecious(ServerPlayer p) {
        if (mask(p.getItemBySlot(EquipmentSlot.HEAD))) return com.encroach.tacgear.registry.ModItems.GAS_MASK.get();
        Item[] order = {com.encroach.tacgear.registry.ModItems.GAS_MASK.get(), ModItems.CONCENTRATED_ANTIDOTE.get(), ModItems.DETOX_INJECTION.get(), ModItems.ANTIDOTE.get()};
        for (Item it : order) for (ItemStack st : p.getInventory().items) if (st.is(it)) return it;
        return null;
    }
    /** 제단 앞에서 부숨: 남길 것 하나만 빼고 전부 */
    static int destroy(ServerPlayer p, VigilData.Shelter h, Item keep) {
        ServerLevel l = p.serverLevel();
        boolean kept = keep == null;
        int n = 0; List<ItemStack> broken = new ArrayList<>();
        ItemStack head = p.getItemBySlot(EquipmentSlot.HEAD);
        if (mask(head)) {
            if (!kept && head.is(keep)) kept = true;
            else { broken.add(head.copy()); p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); n++; }
        }
        for (List<ItemStack> inv : List.of(p.getInventory().items, p.getInventory().offhand)) for (ItemStack st : inv) {
            if (!sin(st)) continue;
            int k = st.getCount();
            if (!kept && st.is(keep)) { kept = true; k--; }
            if (k <= 0) continue;
            ItemStack b = st.copy(); b.setCount(1); broken.add(b);
            st.shrink(k); n += k;
        }
        p.getInventory().setChanged();
        Vec3 at = Vec3.atCenterOf(h.stand()).add(0, 0.3, 0);
        for (ItemStack b : broken) l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, b), at.x, at.y, at.z, 12, 0.3, 0.2, 0.3, 0.08);
        l.playSound(null, at.x, at.y, at.z, SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 0.7F);
        l.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);
        return n;
    }

    // ---------------------------------------------------------------- 시작
    public static void start(ServerPlayer p, PmcEntity priest, VigilData.Shelter h) {
        if (priest.downed()) return;
        Session s = new Session(priest.getId(), h.id);
        SESSIONS.put(p.getUUID(), s);
        priest.holdTalk(p, 400);
        RandomSource r = p.getRandom();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("vigil.encroach.sermon." + r.nextInt(3)));
        int[] c = count(p);
        if (c[0] + c[1] == 0) {                                                   // 깨끗한 자: 그냥 풀려남
            lines.add(Component.translatable("vigil.encroach.clean." + r.nextInt(2)));
            s.settled = true;
            show(p, priest, s, lines, List.of(), List.of(), true, true);
            VigilMod.spare(p.serverLevel(), h, p);
            return;
        }
        quote(p, priest, s, lines, true);
    }
    static Component goods(ServerPlayer p, Session s) {
        int[] c = count(p);
        Component base = Component.translatable("vigil.encroach.goods", c[0], c[1]);
        return s.keep == null ? base : Component.empty().append(base).append(Component.translatable("vigil.encroach.goods.keep", new ItemStack(s.keep).getHoverName()));
    }
    static void quote(ServerPlayer p, PmcEntity m, Session s, List<Component> lines, boolean first) {
        lines.add(Component.translatable("vigil.encroach.demand", goods(p, s)));
        List<Component> ch = new ArrayList<>(); List<Boolean> red = new ArrayList<>();
        s.ids.clear();
        s.ids.add("give"); ch.add(Component.translatable("vigil.encroach.give")); red.add(false);
        if (!s.haggled) { s.ids.add("haggle"); ch.add(Component.translatable("vigil.encroach.haggle")); red.add(false); }
        s.ids.add("refuse"); ch.add(Component.translatable("vigil.encroach.refuse")); red.add(true);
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
        t.putString("RepLevel", Component.Serializer.toJson(Component.translatable("faction.encroach.vigilia").withStyle(ChatFormatting.WHITE), p.registryAccess()));
        t.putInt("Tickets", Currency.count(p));
        int[] c = count(p);
        t.putString("Top", Component.Serializer.toJson(Component.translatable("vigil.encroach.top", c[0], c[1]), p.registryAccess()));
        t.putString("Name", Component.Serializer.toJson(Component.translatable("vigil.encroach.title"), p.registryAccess()));
        s.lastSent = p.tickCount;
        PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(m.getId(), t));
    }

    // ---------------------------------------------------------------- 대답 · 끝
    public static void choose(ServerPlayer p, int entity, int index) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.entity != entity || s.ending || index < 0 || index >= s.ids.size()) return;
        if (!(p.level().getEntity(entity) instanceof PmcEntity m) || !m.isAlive()) { SESSIONS.remove(p.getUUID()); return; }
        ServerLevel l = p.serverLevel();
        VigilData.Shelter h = VigilMod.shelter(s.shelter);
        if (h == null) { SESSIONS.remove(p.getUUID()); return; }
        m.holdTalk(p, 400);
        List<Component> lines = new ArrayList<>();
        RandomSource r = p.getRandom();
        switch (s.ids.get(index)) {
            case "give" -> {
                int n = destroy(p, h, s.keep);
                s.settled = true;
                lines.add(Component.translatable("vigil.encroach.broke", n));
                lines.add(Component.translatable("vigil.encroach.go." + r.nextInt(2)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
                m.voice("vg_blessed");
                VigilMod.spare(l, h, p);
            }
            case "haggle" -> {
                s.haggled = true;
                Item keep = mostPrecious(p);
                if (keep != null && r.nextFloat() < (1 - h.faith) * 0.85F) {
                    s.keep = keep;
                    lines.add(Component.translatable("vigil.encroach.haggle.yes." + r.nextInt(2), new ItemStack(keep).getHoverName()));
                    quote(p, m, s, lines, false);
                } else {                                                          // 믿음이 굳은 사제: 화를 내며 거부로
                    s.settled = true;
                    lines.add(Component.translatable("vigil.encroach.haggle.no." + r.nextInt(2)));
                    show(p, m, s, lines, List.of(), List.of(), true, false);
                    SESSIONS.remove(p.getUUID());
                    VigilMod.refuse(l, h, p);
                }
            }
            default -> {
                s.settled = true;
                lines.add(Component.translatable("vigil.encroach.refused." + r.nextInt(2)));
                show(p, m, s, lines, List.of(), List.of(), true, false);
                SESSIONS.remove(p.getUUID());
                VigilMod.refuse(l, h, p);
            }
        }
    }
    public static void end(ServerPlayer p, int entity, int then) {
        Session s = SESSIONS.remove(p.getUUID());
        if (s == null || s.entity != entity || s.settled) return;
        VigilData.Shelter h = VigilMod.shelter(s.shelter);                        // 답 없이 닫음 = 거부
        if (h != null) VigilMod.refuse(p.serverLevel(), h, p);
    }
    static CompoundTag closeTag() {
        CompoundTag t = new CompoundTag();
        t.put("Lines", new ListTag()); t.put("Choices", new ListTag()); t.putBoolean("Close", true); t.putInt("Then", 0); t.putBoolean("Abort", true);
        return t;
    }
    static void abortFor(long shelter, ServerLevel l) {
        SESSIONS.entrySet().removeIf(en -> {
            if (en.getValue().shelter != shelter || en.getValue().settled) return false;
            ServerPlayer p = l.getServer().getPlayerList().getPlayer(en.getKey());
            if (p != null) PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(en.getValue().entity, closeTag()));
            return true;
        });
    }
    /** 끊김 검사 (5틱마다): 사제가 쓰러짐 · 16칸 넘게 달아남 → 거부와 같음 */
    public static void serverTick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty() || e.getServer().getTickCount() % 5 != 0) return;
        List<Runnable> after = new ArrayList<>();
        SESSIONS.entrySet().removeIf(en -> {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            Session s = en.getValue();
            if (p == null) return true;
            if (s.ending) return p.tickCount - s.lastSent > 600;
            if (!(p.level().getEntity(s.entity) instanceof PmcEntity m) || !m.isAlive() || m.downed() || m.distanceTo(p) > 16) {
                PacketDistributor.sendToPlayer(p, new DialoguePayloads.Show(s.entity, closeTag()));
                VigilData.Shelter h = VigilMod.shelter(s.shelter);
                if (h != null) after.add(() -> VigilMod.refuse(p.serverLevel(), h, p));
                return true;
            }
            m.holdTalk(p, 40);
            return false;
        });
        after.forEach(Runnable::run);
    }
}

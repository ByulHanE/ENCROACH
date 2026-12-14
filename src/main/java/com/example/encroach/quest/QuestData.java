package com.example.encroach.quest;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.econ.Currency;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.network.EconPayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 방역 단말기 의뢰. 게시판(의뢰 6개)은 월드 공용이고 게임 하루마다 새로 올라옴. 한 사람이 동시에 3개까지 수락.
 *  - 토벌: 감염체 N마리 / 소탕: ACR 대원 N명 — 처치하면 자동으로 셈
 *  - 납품: 물건을 가지고 단말기에서 '납품'
 *  - 정찰: 수락한 단말기에서 200~450칸 떨어진 지점에 12칸 안으로 가면 완료
 *  - 구조: 150~320칸 떨어진 곳에 고립된 시민이 있음 → 가까이 가면 따라옴 → 수락한 단말기 10칸 안으로 데려오면 완료 (시민이 죽으면 실패)
 *  완료한 의뢰는 아무 단말기에서나 '보고'하면 보상을 받음.
 */
public class QuestData extends SavedData {
    private static final String NAME = "encroach_quests";
    public static final int MAX_ACTIVE = 3;

    private final List<Quest> pool = new ArrayList<>();
    private long poolDay = -1;
    private int nextId = 1;
    private final Map<UUID, List<Quest>> active = new HashMap<>();

    public static QuestData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(QuestData::new, QuestData::load, null), NAME);
    }

    private static QuestData load(CompoundTag t, HolderLookup.Provider reg) {
        QuestData d = new QuestData();
        d.poolDay = t.getLong("Day"); d.nextId = Math.max(1, t.getInt("Next"));
        ListTag p = t.getList("Pool", 10);
        for (int i = 0; i < p.size(); i++) d.pool.add(Quest.load(p.getCompound(i)));
        CompoundTag a = t.getCompound("Active");
        for (String k : a.getAllKeys()) {
            List<Quest> l = new ArrayList<>();
            ListTag lt = a.getList(k, 10);
            for (int i = 0; i < lt.size(); i++) l.add(Quest.load(lt.getCompound(i)));
            try { d.active.put(UUID.fromString(k), l); } catch (IllegalArgumentException ignored) {}
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider reg) {
        t.putLong("Day", poolDay); t.putInt("Next", nextId);
        t.put("Pool", list(pool));
        CompoundTag a = new CompoundTag();
        for (Map.Entry<UUID, List<Quest>> e : active.entrySet()) a.put(e.getKey().toString(), list(e.getValue()));
        t.put("Active", a);
        return t;
    }

    private static ListTag list(List<Quest> l) { ListTag t = new ListTag(); for (Quest q : l) t.add(q.save()); return t; }

    List<Quest> mine(UUID u) { return active.computeIfAbsent(u, k -> new ArrayList<>()); }

    // ---------------------------------------------------------------- 의뢰 만들기
    private static final String[][] DELIVER = {
            {"minecraft:bread", "16", "10"}, {"minecraft:cooked_beef", "8", "10"}, {"minecraft:iron_ingot", "8", "12"}, {"minecraft:leather", "10", "8"},
            {"minecraft:rotten_flesh", "32", "6"}, {"minecraft:string", "16", "6"}, {"minecraft:coal", "24", "6"}, {"minecraft:wheat", "32", "5"},
            {"minecraft:arrow", "32", "8"}, {"minecraft:paper", "16", "6"}, {"minecraft:white_wool", "12", "6"}};
    private static final String[][] BONUS = {
            {"encroach:mycelium_suppressant", "1"}, {"encroach:antidote", "1"}, {"minecraft:golden_apple", "1"}, {"minecraft:cooked_beef", "6"}, {"minecraft:arrow", "16"}};

    private Quest make(RandomSource r) {
        Quest q = new Quest();
        q.id = nextId++;
        int w = r.nextInt(100);
        if (w < 28) { q.type = Quest.Type.HUNT_INFECTED; q.need = 6 + r.nextInt(11); q.reward = q.need * 2; }
        else if (w < 44) { q.type = Quest.Type.HUNT_ACR; q.need = 2 + r.nextInt(4); q.reward = q.need * 9; }
        else if (w < 68) {
            q.type = Quest.Type.DELIVER;
            String[] d = DELIVER[r.nextInt(DELIVER.length)];
            q.item = d[0]; q.need = Integer.parseInt(d[1]); q.reward = Integer.parseInt(d[2]);
        } else if (w < 85) { q.type = Quest.Type.SCOUT; q.need = 200 + r.nextInt(251); q.reward = q.need / 20; }   // need = 거리
        else { q.type = Quest.Type.RESCUE; q.need = 150 + r.nextInt(171); q.reward = 25 + q.need / 15; }
        if (r.nextFloat() < 0.3F) { String[] b = BONUS[r.nextInt(BONUS.length)]; q.bonus = b[0]; q.bonusCount = Integer.parseInt(b[1]); }
        return q;
    }

    private void refreshPool(ServerLevel l) {
        long day = l.getDayTime() / 24000L;
        if (day != poolDay) { pool.clear(); poolDay = day; }
        while (pool.size() < 6) pool.add(make(l.random));
        setDirty();
    }

    // ---------------------------------------------------------------- 단말기 화면
    public static void open(ServerPlayer p, BlockPos board) {
        QuestData d = get(p.server);
        d.refreshPool(p.serverLevel());
        CompoundTag t = new CompoundTag();
        t.putInt("Wallet", Currency.count(p));
        t.putLong("Day", d.poolDay);
        t.put("Pool", list(d.pool));
        ListTag act = new ListTag();
        for (Quest q : d.mine(p.getUUID())) {
            CompoundTag c = q.save();
            if (q.type == Quest.Type.DELIVER) c.putInt("Inv", countItem(p, q.item));
            if (q.type == Quest.Type.SCOUT || q.type == Quest.Type.RESCUE)
                c.putInt("Dist", (int) Math.sqrt(Mth.square(p.getX() - q.tx) + Mth.square(p.getZ() - q.tz)));
            act.add(c);
        }
        t.put("Active", act);
        PacketDistributor.sendToPlayer(p, new EconPayloads.QuestOpen(board, t));
    }

    /** action: 0 수락, 1 포기, 2 보고·납품 */
    public static void act(ServerPlayer p, BlockPos board, int action, int id) {
        if (p.distanceToSqr(board.getCenter()) > 8 * 8) return;
        QuestData d = get(p.server);
        List<Quest> mine = d.mine(p.getUUID());
        switch (action) {
            case 0 -> {
                if (mine.size() >= MAX_ACTIVE) { msg(p, "quest.encroach.full"); break; }
                Quest q = d.pool.stream().filter(x -> x.id == id).findFirst().orElse(null);
                if (q == null) break;
                d.pool.remove(q);
                q.board = board;
                if (q.type == Quest.Type.SCOUT || q.type == Quest.Type.RESCUE) {
                    double a = p.getRandom().nextDouble() * Math.PI * 2;
                    q.tx = board.getX() + (int) (Math.cos(a) * q.need); q.tz = board.getZ() + (int) (Math.sin(a) * q.need);
                }
                mine.add(q);
                p.level().playSound(null, board, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.5F, 1.4F);
                msg(p, "quest.encroach.accepted");
            }
            case 1 -> { if (mine.removeIf(x -> x.id == id && !x.done)) msg(p, "quest.encroach.abandoned"); }
            case 2 -> {
                Quest q = mine.stream().filter(x -> x.id == id).findFirst().orElse(null);
                if (q == null) break;
                if (q.type == Quest.Type.DELIVER && !q.done) {
                    if (countItem(p, q.item) < q.need) { msg(p, "quest.encroach.not_enough"); break; }
                    takeItem(p, q.item, q.need); q.have = q.need; q.done = true;
                }
                if (!q.done) { msg(p, "quest.encroach.not_done"); break; }
                mine.remove(q);
                Currency.give(p, q.reward);
                if (!q.bonus.isEmpty()) {
                    Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(q.bonus));
                    if (it != Items.AIR) { ItemStack s = new ItemStack(it, q.bonusCount); if (!p.getInventory().add(s)) p.drop(s, false); }
                }
                p.level().playSound(null, board, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.2F);
                p.displayClientMessage(Component.translatable("quest.encroach.reward", q.reward).withStyle(ChatFormatting.GREEN), false);
            }
            default -> {}
        }
        d.setDirty();
        open(p, board);
    }

    // ---------------------------------------------------------------- 진행
    public static void onKill(ServerPlayer p, LivingEntity dead) {
        boolean inf = EncroachEvents.isInfected(dead);
        boolean acr = dead instanceof PmcEntity m && m.role.faction == PmcEntity.Faction.ACR;
        if (!inf && !acr) return;
        QuestData d = get(p.server);
        List<Quest> mine = d.active.get(p.getUUID());
        if (mine == null) return;
        for (Quest q : mine) {
            if (q.done) continue;
            if (inf && q.type == Quest.Type.HUNT_INFECTED || acr && q.type == Quest.Type.HUNT_ACR) {
                q.have++;
                if (q.have >= q.need) { q.done = true; done(p); }
                else p.displayClientMessage(Component.translatable("quest.encroach.progress." + q.type.name().toLowerCase(), q.have, q.need).withStyle(ChatFormatting.GRAY), true);
                d.setDirty();
                break;
            }
        }
    }

    /** 1초마다: 정찰 도착, 구조 대상 등장·동행·도착, 길 안내 */
    public static void tick(ServerPlayer p) {
        QuestData d = get(p.server);
        List<Quest> mine = d.active.get(p.getUUID());
        if (mine == null || mine.isEmpty() || p.level() != p.server.overworld()) return;
        ServerLevel l = p.serverLevel();
        Quest guide = null;
        for (Iterator<Quest> it = mine.iterator(); it.hasNext(); ) {
            Quest q = it.next();
            if (q.done) continue;
            double dist = Math.sqrt(Mth.square(p.getX() - q.tx) + Mth.square(p.getZ() - q.tz));
            if (q.type == Quest.Type.SCOUT) {
                if (dist < 12) { q.done = true; d.setDirty(); done(p); continue; }
                if (guide == null) guide = q;
            } else if (q.type == Quest.Type.RESCUE) {
                PmcEntity npc = q.npc != null && l.getEntity(q.npc) instanceof PmcEntity e ? e : null;
                if (!q.spawned && dist < 48 && l.hasChunkAt(new BlockPos(q.tx, 0, q.tz))) {
                    PmcEntity c = ModEntities.CITIZEN.get().create(l);
                    if (c != null) {
                        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, q.tx, q.tz);
                        c.moveTo(q.tx + 0.5, y, q.tz + 0.5, l.random.nextFloat() * 360, 0);
                        c.finalizeSpawn(l, l.getCurrentDifficultyAt(c.blockPosition()), MobSpawnType.EVENT, null);
                        c.personality = PmcEntity.Personality.TIMID;
                        c.rescueFor = p.getUUID();
                        c.setCustomNameVisible(true);
                        c.setHome(c.blockPosition());
                        l.addFreshEntity(c);
                        q.npc = c.getUUID(); q.spawned = true; d.setDirty();
                        msg(p, "quest.encroach.rescue_found");
                    }
                }
                if (npc != null) {
                    if (npc.follow == null && npc.distanceTo(p) < 4) {
                        npc.follow = p.getUUID(); npc.voice("cv_help");
                        msg(p, "quest.encroach.rescue_follow");
                    }
                    if (npc.follow != null && q.board != null && npc.distanceToSqr(q.board.getCenter()) < 10 * 10) {
                        npc.follow = null; npc.rescueFor = null; npc.setHome(q.board);
                        npc.voice("cv_greet");
                        q.done = true; d.setDirty(); done(p); continue;
                    }
                }
                if (guide == null) guide = q;
            }
        }
        if (guide != null) {                         // 행동 표시줄 길 안내
            double tx = guide.tx, tz = guide.tz;
            if (guide.type == Quest.Type.RESCUE && guide.npc != null && l.getEntity(guide.npc) instanceof PmcEntity e && e.follow != null && guide.board != null) {
                tx = guide.board.getX(); tz = guide.board.getZ();
            }
            int dist = (int) Math.sqrt(Mth.square(p.getX() - tx) + Mth.square(p.getZ() - tz));
            String dir = direction(tx - p.getX(), tz - p.getZ());
            p.displayClientMessage(Component.translatable("quest.encroach.guide." + guide.type.name().toLowerCase(), dist, Component.translatable("dir.encroach." + dir))
                    .withStyle(ChatFormatting.DARK_GREEN), true);
        }
    }

    public static void rescueDied(MinecraftServer s, UUID player, UUID npc) {
        QuestData d = get(s);
        List<Quest> mine = d.active.get(player);
        if (mine == null) return;
        if (mine.removeIf(q -> npc.equals(q.npc) && !q.done)) {
            d.setDirty();
            ServerPlayer p = s.getPlayerList().getPlayer(player);
            if (p != null) p.displayClientMessage(Component.translatable("quest.encroach.rescue_failed").withStyle(ChatFormatting.RED), false);
        }
    }

    private static String direction(double dx, double dz) {
        String[] n = {"s", "sw", "w", "nw", "n", "ne", "e", "se"};                 // 마인크래프트: z+ 가 남쪽
        double a = Math.toDegrees(Math.atan2(-dx, dz));
        return n[Math.floorMod((int) Math.round(a / 45.0), 8)];
    }

    private static void done(ServerPlayer p) {
        com.example.encroach.rep.Reputation.add(p, 2);                                // 국가 세력 평판 +2 (12/10 · 77)
        p.level().playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.8F, 1.2F);
        p.displayClientMessage(Component.translatable("quest.encroach.complete").withStyle(ChatFormatting.GREEN), false);
    }

    private static void msg(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable(key), true); }

    static int countItem(ServerPlayer p, String id) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(it)) n += s.getCount();
        return n;
    }

    static void takeItem(ServerPlayer p, String id, int n) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        for (ItemStack s : p.getInventory().items) {
            if (!s.is(it)) continue;
            int k = Math.min(n, s.getCount()); s.shrink(k); n -= k;
            if (n == 0) break;
        }
    }
}

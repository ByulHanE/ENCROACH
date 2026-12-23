package com.example.encroach.fang;

import com.example.encroach.core.EncroachData;
import com.example.encroach.core.RedMoon;
import com.example.encroach.entity.npc.Fang;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.gangmark.GangMarks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 갱단 4 '굶주린 송곳니' 밤 사냥터 (12/12 AI 단계). 몸 쓰는 쪽은 entity.npc.Fang, '먹을 거 내놔' 대화는 FangDialogue.
 *  마크 2~3일마다 해가 지면 (붉은 달 제외) 한 플레이어 근처 80~150칸 교외(흙 · 풀밭, 도로 · 건물 밖)에 사냥터가 생김:
 *   가운데 가짜 보급 상자 + 연기 기름통 · 플레이어가 올 쪽 반대편으로 깔때기 모양 덫 6~10 (발덫 · 올가미, 절반 곁에 덫 표시) ·
 *   상자 반대편 숲에 고기 미끼(감염체용) · 근처 나무에 상징 마크 · 사냥꾼 5~7명이 가장자리에 숨음.
 *  상자 30칸 안에 들어오면 우두머리가 뿔나팔 → 몰이꾼이 깡통을 두드리며 반원으로 다가와 덫 쪽으로 밂 · 사수는 덫 너머에서 길목 막기.
 *  덫에 걸리면 둘러싸고 '먹을 거 내놔'. 60초 몰이 실패 · 덫 3개 부숨 · 사냥꾼을 때림 · 거부하면 직접 덮침.
 *  약점: 불빛(손에 든 횃불 · 랜턴 · 신호탄, 근처 불) 8칸 안이면 못 다가오고 움찔 · 총소리 · 폭발에 사기가 꺾여 흩어짐.
 *  해가 뜨면 흩어지고, 근처 48칸에 아무도 없을 때 상자 · 덫 · 미끼를 걷어 감.
 */
public final class FangMod {
    private FangMod() {}

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(FangMod::serverTick);
        NeoForge.EVENT_BUS.addListener(FangDialogue::serverTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> { bound = null; Fang.POSTS.clear(); HOLDS.clear(); TALKED.clear(); });
    }

    private static MinecraftServer bound;
    /** 덫에 걸린 사람: 덫 자리 · 풀리는 때 · 우클릭 수 · 발덫인지 */
    static final class Hold { BlockPos at; long until; int clicks; boolean bear; }
    static final Map<UUID, Hold> HOLDS = new HashMap<>();
    /** 우두머리가 '먹을 거 내놔'를 이미 꺼낸 사냥터 */
    static final Set<Long> TALKED = new HashSet<>();

    // ================================================================ 조회 (Fang · 대화 · 블록)
    public static FangData.Hunt hunt(long id) { return bound == null ? null : FangData.get(bound).byId(id); }
    public static boolean held(Player p) { return HOLDS.containsKey(p.getUUID()); }
    public static Player prey(ServerLevel l, FangData.Hunt h) { return h == null || h.prey == null ? null : l.getPlayerByUUID(h.prey); }
    /** 덫이 있는 쪽 (단위 벡터) */
    public static Vec3 trapDir(FangData.Hunt h) { return new Vec3(Math.cos(h.dir), 0, Math.sin(h.dir)); }
    public static boolean talked(long hunt) { return TALKED.contains(hunt); }
    public static void markTalked(long hunt) { TALKED.add(hunt); }
    /** 사냥꾼이 이 플레이어를 덮치는 중인가 (적대) */
    public static boolean hostile(long hunt, Player p) {
        FangData.Hunt h = hunt(hunt);
        return h != null && h.state == FangData.RUSH && p.getUUID().equals(h.prey);
    }
    public static boolean consumeRetired(Entity e) {
        if (!(e.level() instanceof ServerLevel sl)) return false;
        FangData d = FangData.get(sl.getServer());
        if (!d.retired.remove(e.getUUID())) return false;
        d.setDirty();
        return true;
    }
    static FangData.Hunt byTrap(FangData d, BlockPos p) {
        long k = p.asLong();
        for (FangData.Hunt h : d.hunts) if (h.traps.contains(k)) return h;
        return null;
    }

    // ================================================================ 틱
    static void serverTick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        ServerLevel l = s.overworld();
        FangData d = FangData.get(s);
        if (bound != s) { bound = s; Fang.POSTS.clear(); HOLDS.clear(); TALKED.clear(); for (FangData.Hunt h : d.hunts) bindPosts(h); }
        long now = l.getGameTime();
        if (!HOLDS.isEmpty()) tickHolds(l, d, now);
        if (s.getTickCount() % 10 == 4) for (FangData.Hunt h : d.hunts) watch(l, d, h, now);
        if (s.getTickCount() % 20 != 11) return;
        // ---- 끝 · 흩어짐 · 걷기
        d.hunts.removeIf(h -> {
            BlockPos c = h.crate();
            if (!l.hasChunkAt(c)) return false;
            boolean anyAlive = false;
            for (FangData.Crew w : h.crew) { Entity x = l.getEntity(w.id); if (x != null && x.isAlive()) { anyAlive = true; break; } }
            if (h.state != FangData.DONE && (!anyAlive || now >= h.end)) { scatter(l, d, h); }
            if (h.state != FangData.DONE) return false;
            for (FangData.Crew w : h.crew)                                       // 흩어진 사람: 상자에서 36칸 넘게 갔거나 아무도 안 보는 곳이면 사라짐
                if (l.getEntity(w.id) instanceof PmcEntity m && m.isAlive() && (m.distanceToSqr(Vec3.atCenterOf(c)) > 36 * 36 || nearestPlayerDist(l, m) > 48)) m.discard();
            for (Player p : l.players()) if (p.distanceToSqr(Vec3.atCenterOf(c)) < 48 * 48) return false;
            teardown(l, d, h);
            return true;
        });
        // ---- 다음 사냥 (해가 진 뒤 이른 밤에만)
        if (d.next < 0) { d.next = now + span(l.random); d.setDirty(); }
        if (now < d.next || !d.hunts.isEmpty()) return;
        long tod = l.getDayTime() % 24000L;
        if (!FangConfig.ON.get() || RedMoon.active() || EncroachData.get(s).phase() < FangConfig.MIN_PHASE.get() || tod < 13000 || tod > 17000) {
            if (!(tod >= 0 && tod < 13000)) { d.next = now + 1200; d.setDirty(); }
            return;
        }
        List<ServerPlayer> ps = new ArrayList<>();
        for (ServerPlayer p : l.players()) if (!p.isCreative() && !p.isSpectator() && p.isAlive()) ps.add(p);
        if (ps.isEmpty()) { d.next = now + 1200; d.setDirty(); return; }
        ServerPlayer p = ps.get(l.random.nextInt(ps.size()));
        FangData.Hunt h = start(l, d, p, FangConfig.DIST_MIN.get(), FangConfig.DIST_MAX.get(), false);
        d.next = now + (h == null ? 1200 : span(l.random));
        d.setDirty();
    }
    static long span(RandomSource r) {
        int a = FangConfig.EVERY_MIN.get(), b = Math.max(a, FangConfig.EVERY_MAX.get());
        return a + (b > a ? r.nextInt(b - a + 1) : 0);
    }
    static double nearestPlayerDist(ServerLevel l, Entity m) {
        double bd = Double.MAX_VALUE;
        for (Player p : l.players()) if (!p.isSpectator()) bd = Math.min(bd, p.distanceToSqr(m));
        return Math.sqrt(bd);
    }
    static void bindPosts(FangData.Hunt h) {
        for (FangData.Crew w : h.crew) Fang.POSTS.put(w.id, new Fang.Post(h.id, w.kind, BlockPos.of(w.post)));
    }

    // ================================================================ 사냥 진행 (0.5초마다)
    static void watch(ServerLevel l, FangData d, FangData.Hunt h, long now) {
        BlockPos c = h.crate();
        if (!l.hasChunkAt(c) || h.state == FangData.DONE) return;
        Vec3 cc = Vec3.atCenterOf(c);
        Player prey = prey(l, h);
        switch (h.state) {
            case FangData.WAIT -> {
                int r = FangConfig.START.get();
                for (ServerPlayer p : l.players())
                    if (able(p) && !h.spared.contains(p.getUUID()) && p.distanceToSqr(cc) < r * r) { begin(l, d, h, p, now); break; }
            }
            case FangData.HUNT -> {
                if (prey == null || !able(prey) || prey.distanceToSqr(cc) > 72 * 72) { giveUp(l, d, h, prey); return; }
                if (held(prey)) { caught(l, d, h, prey, now); return; }
                if (now - h.since > FangConfig.DRIVE_FAIL.get() || broken(l, h) >= FangConfig.BROKEN_RUSH.get()) rush(l, d, h, prey, now);
            }
            case FangData.CAUGHT -> {
                if (prey == null || !able(prey)) { giveUp(l, d, h, prey); return; }
                PmcEntity lead = leader(l, h);
                if (lead == null) { rush(l, d, h, prey, now); return; }                              // 말할 사람이 없음 → 덮침
                if (talked(h.id) && !FangDialogue.talking((ServerPlayer) prey) && now - h.since > 60) { rush(l, d, h, prey, now); return; }   // 대화를 그냥 닫거나 달아남
                if (!talked(h.id) && now - h.since > 400) { rush(l, d, h, prey, now); return; }        // 우두머리가 끝내 못 옴
                if (lead.distanceTo(prey) > 14 && talked(h.id)) rush(l, d, h, prey, now);
            }
            case FangData.RUSH -> {
                if (prey == null || !prey.isAlive() || prey.distanceToSqr(cc) > 80 * 80) scatter(l, d, h);   // 사냥감이 죽거나 멀리 달아남 → 흩어짐
            }
            default -> {}
        }
    }
    static boolean able(Player p) { return p != null && p.isAlive() && !p.isCreative() && !p.isSpectator(); }
    static PmcEntity leader(ServerLevel l, FangData.Hunt h) {
        for (FangData.Crew w : h.crew) if (w.kind == Fang.LEADER && l.getEntity(w.id) instanceof PmcEntity m && m.isAlive() && !m.downed()) return m;
        return null;
    }
    static List<PmcEntity> crew(ServerLevel l, FangData.Hunt h) {
        List<PmcEntity> out = new ArrayList<>();
        for (FangData.Crew w : h.crew) if (l.getEntity(w.id) instanceof PmcEntity m && m.isAlive()) out.add(m);
        return out;
    }
    /** 부순 덫 수 (걸려서 닫힌 것은 빼고) */
    static int broken(ServerLevel l, FangData.Hunt h) {
        int n = 0;
        for (long t : h.traps) {
            if (h.sprung.contains(t)) continue;
            BlockPos p = BlockPos.of(t);
            if (l.hasChunkAt(p) && !isTrap(l.getBlockState(p))) n++;
        }
        return n;
    }
    static boolean isTrap(BlockState s) { return s.is(FangBlocks.BEAR_TRAP.get()) || s.is(FangBlocks.SNARE.get()); }

    /** 사냥 시작: 뿔나팔 */
    static void begin(ServerLevel l, FangData d, FangData.Hunt h, Player p, long now) {
        h.state = FangData.HUNT; h.prey = p.getUUID(); h.since = now; d.setDirty();
        PmcEntity lead = leader(l, h);
        for (PmcEntity m : crew(l, h)) Fang.wake(m);
        if (lead != null) Fang.horn(lead);
        else hornSound(l, Vec3.atCenterOf(h.crate()).add(0, 2, 0));
    }
    public static void hornSound(ServerLevel l, Vec3 at) {
        var v = SoundEvents.GOAT_HORN_SOUND_VARIANTS;
        l.playSound(null, at.x, at.y, at.z, v.get(0).value(), SoundSource.HOSTILE, 8.0F, 0.72F);   // 멀리서도 들림 (경고)
    }
    static void caught(ServerLevel l, FangData d, FangData.Hunt h, Player p, long now) {
        h.state = FangData.CAUGHT; h.prey = p.getUUID(); h.since = now; d.setDirty();
        TALKED.remove(h.id);
        for (PmcEntity m : crew(l, h)) Fang.wake(m);
        PmcEntity any = leader(l, h);
        if (any == null) { List<PmcEntity> cr = crew(l, h); if (!cr.isEmpty()) any = cr.get(0); }
        if (any != null) any.voice("hf_caught");
    }
    /** 직접 덮침 — 분대 전체가 그 사람을 적으로 */
    public static void rush(ServerLevel l, FangData.Hunt h, Player p) { rush(l, FangData.get(l.getServer()), h, p, l.getGameTime()); }
    static void rush(ServerLevel l, FangData d, FangData.Hunt h, Player p, long now) {
        if (h.state == FangData.RUSH || h.state == FangData.DONE) return;
        h.state = FangData.RUSH; h.prey = p.getUUID(); h.since = now; d.setDirty();
        boolean said = false;
        for (PmcEntity m : crew(l, h)) {
            Fang.wake(m);
            Fang.markHostile(m, p, now);
            if (!said && !m.downed()) { m.voice("hf_rush"); said = true; }
        }
        FangDialogue.abortFor(h.id, l);
    }
    /** 사냥감을 놓침: 자리로 돌아가 다시 숨음 (그 사람은 그날 밤 다시 안 노림) */
    static void giveUp(ServerLevel l, FangData d, FangData.Hunt h, Player p) {
        if (p != null) h.spared.add(p.getUUID());
        h.state = FangData.WAIT; h.prey = null; d.setDirty();
        TALKED.remove(h.id);
        for (PmcEntity m : crew(l, h)) Fang.wake(m);
    }
    /** 내놓고 풀려남 → 흩어짐 */
    public static void release(ServerLevel l, FangData.Hunt h, Player p) {
        FangData d = FangData.get(l.getServer());
        h.spared.add(p.getUUID());
        scatter(l, d, h);
    }
    static void scatter(ServerLevel l, FangData d, FangData.Hunt h) {
        h.state = FangData.DONE; h.end = Math.min(h.end, l.getGameTime()); d.setDirty();
        TALKED.remove(h.id);
        for (PmcEntity m : crew(l, h)) Fang.wake(m);
        FangDialogue.abortFor(h.id, l);
    }

    // ================================================================ 덫
    /** 덫을 밟음 (FangBlocks.Trap.entityInside, 서버) */
    public static void step(ServerLevel l, BlockPos pos, LivingEntity e, boolean bear) {
        if (e instanceof PmcEntity pm && pm.fang()) return;                       // 사냥꾼은 제 덫을 앎
        if (e instanceof Player p) {
            if (!able(p) || held(p)) return;
            Hold h = new Hold(); h.at = pos.immutable(); h.bear = bear;
            h.until = l.getGameTime() + (bear ? FangConfig.TRAP_HOLD.get() : FangConfig.SNARE_HOLD.get());
            HOLDS.put(p.getUUID(), h);
            if (bear) {
                p.hurt(l.damageSources().generic(), (float) (double) FangConfig.TRAP_DMG.get());
                l.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.4F, 0.55F);
                l.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 0.7F);
            } else l.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 1.2F, 0.6F);
            p.displayClientMessage(Component.translatable(bear ? "fang.encroach.caught_bear" : "fang.encroach.caught_snare").withStyle(ChatFormatting.RED), true);
            FangData d = FangData.get(l.getServer());
            FangData.Hunt hu = byTrap(d, pos);
            if (hu != null && (hu.state == FangData.WAIT || hu.state == FangData.HUNT) && !hu.spared.contains(p.getUUID())) caught(l, d, hu, p, l.getGameTime());
            return;
        }
        // 감염체 · 다른 사람: 발덫이면 피해 + 3초 묶임, 덫은 닫힘
        if (!bear) return;
        e.hurt(l.damageSources().generic(), (float) (double) FangConfig.TRAP_DMG.get());
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6));
        l.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.2F, 0.55F);
        spring(l, pos);
    }
    /** 덫 우클릭: 걸린 사람이 4번 누르면 먼저 풀림 */
    public static boolean click(ServerLevel l, BlockPos pos, Player p) {
        Hold h = HOLDS.get(p.getUUID());
        if (h == null || !h.at.equals(pos)) return false;
        h.clicks++;
        l.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.8F, 0.9F + h.clicks * 0.08F);
        return true;
    }
    /** 덫이 닫혀 사라짐 (부서진 것과 구분해 기억 — 덫꾼이 다시 놓음) */
    static void spring(ServerLevel l, BlockPos pos) {
        if (isTrap(l.getBlockState(pos))) l.removeBlock(pos, false);
        FangData d = FangData.get(l.getServer());
        FangData.Hunt h = byTrap(d, pos);
        if (h != null) { h.sprung.add(pos.asLong()); d.setDirty(); }
    }
    static void tickHolds(ServerLevel l, FangData d, long now) {
        HOLDS.entrySet().removeIf(en -> {
            ServerPlayer p = l.getServer().getPlayerList().getPlayer(en.getKey());
            Hold h = en.getValue();
            if (p == null || !p.isAlive() || p.level() != l) { spring(l, h.at); return true; }
            if (now >= h.until || h.clicks >= 4) {
                spring(l, h.at);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FangConfig.SLOW.get(), h.bear ? 1 : 0));
                p.displayClientMessage(Component.translatable("fang.encroach.freed").withStyle(ChatFormatting.GRAY), true);
                return true;
            }
            Vec3 at = Vec3.atBottomCenterOf(h.at);
            if (p.position().distanceToSqr(at.x, p.getY(), at.z) > 0.12 || p.getY() > at.y + 0.6) p.teleportTo(at.x, at.y, at.z);
            p.setDeltaMovement(0, Math.min(0, p.getDeltaMovement().y), 0);
            p.hurtMarked = true;
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 9, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, 4, 128, false, false));     // 점프 못 함
            return false;
        });
    }
    /** 덫꾼: 닫힌 덫 하나를 다시 놓음 (mark 틱) */
    public static void resetTrap(PmcEntity m) {
        if (!(m.level() instanceof ServerLevel l)) return;
        Fang.Post po = Fang.post(m);
        FangData.Hunt h = po == null ? null : hunt(po.hunt());
        if (h == null) return;
        BlockPos best = null; double bd = 9;
        for (long t : h.sprung) { BlockPos p = BlockPos.of(t); double dd = p.distSqr(m.blockPosition()); if (dd < bd) { bd = dd; best = p; } }
        if (best == null || !l.getBlockState(best).canBeReplaced()) return;
        for (Hold hd : HOLDS.values()) if (hd.at.equals(best)) return;
        l.setBlock(best, FangBlocks.BEAR_TRAP.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(l.random.nextInt(4))), 3);
        h.sprung.remove(best.asLong());
        FangData.get(l.getServer()).setDirty();
    }
    /** 덫꾼이 다시 놓을 닫힌 덫 (가까운 것, 없으면 null) */
    public static BlockPos sprungNear(PmcEntity m, FangData.Hunt h, double r) {
        BlockPos best = null; double bd = r * r;
        for (long t : h.sprung) { BlockPos p = BlockPos.of(t); boolean held = false; for (Hold hd : HOLDS.values()) if (hd.at.equals(p)) held = true; if (held) continue;
            double dd = p.distSqr(m.blockPosition()); if (dd < bd) { bd = dd; best = p; } }
        return best;
    }

    // ================================================================ 가짜 보급 상자
    /** 상자 우클릭: 처음 한 번만 식량 · 생수가 조금 나옴. 아직 숨어 있으면 사냥 시작 */
    public static void openCrate(ServerLevel l, BlockPos pos, Player p) {
        FangData d = FangData.get(l.getServer());
        FangData.Hunt h = null;
        for (FangData.Hunt x : d.hunts) if (x.crate == pos.asLong()) h = x;
        if (h == null || h.opened) { p.displayClientMessage(Component.translatable("fang.encroach.crate_empty").withStyle(ChatFormatting.GRAY), true); return; }
        h.opened = true; d.setDirty();
        RandomSource r = l.random;
        String[] food = {"canned_beans", "canned_meat", "hardtack", "energy_bar", "canned_tuna"};
        int nf = 2 + r.nextInt(3), nw = 1 + r.nextInt(2);
        for (int i = 0; i < nf; i++) drop(l, pos, item(food[r.nextInt(food.length)], Items.BREAD));
        for (int i = 0; i < nw; i++) drop(l, pos, item("bottled_water", Items.POTION));
        l.playSound(null, pos, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 1.0F, 0.8F);
        if (h.state == FangData.WAIT && able(p) && !h.spared.contains(p.getUUID())) begin(l, d, h, p, l.getGameTime());
    }
    static Item item(String id, Item fallback) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("encroach", id));
        return it == Items.AIR ? fallback : it;
    }
    static void drop(ServerLevel l, BlockPos pos, Item it) {
        ItemEntity e = new ItemEntity(l, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, new ItemStack(it));
        e.setDeltaMovement((l.random.nextDouble() - 0.5) * 0.15, 0.22, (l.random.nextDouble() - 0.5) * 0.15);
        e.setDefaultPickUpDelay();
        l.addFreshEntity(e);
    }

    // ================================================================ 세우기
    /** 플레이어에게서 rmin~rmax 칸 떨어진 교외 흙 · 풀밭에 사냥터 (force: 시험 명령 — 플레이어 가까이도 허용) */
    public static FangData.Hunt start(ServerLevel l, FangData d, Player p, int rmin, int rmax, boolean force) {
        RandomSource r = l.random;
        for (int i = 0; i < 64; i++) {
            double a = r.nextDouble() * Math.PI * 2, dist = rmin + r.nextDouble() * Math.max(1, rmax - rmin);
            int x = Mth.floor(p.getX() + Math.cos(a) * dist), z = Mth.floor(p.getZ() + Math.sin(a) * dist);
            BlockPos c = site(l, x, z);
            if (c == null) continue;
            if (!force) {
                boolean near = false;
                for (Player o : l.players()) if (o.distanceToSqr(Vec3.atCenterOf(c)) < 56 * 56) { near = true; break; }
                if (near) continue;
            }
            return build(l, d, c, p);
        }
        return null;
    }
    static int surf(ServerLevel l, int x, int z) { return l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1; }
    static boolean manMade(BlockState s) {
        String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        return id.contains("concrete") || id.contains("asphalt") || id.contains("road") || id.contains("brick") || id.contains("plank") || id.contains("stone_bricks") || id.contains("gravel");
    }
    /** 자리: 흙 · 풀 위, 9x9 가 대체로 평평, 둘레 11칸에 도로 · 건물 블록 없음, 격리 도시 시가지 밖. 돌려주는 것 = 상자 놓을 칸 (땅 + 1) */
    static BlockPos site(ServerLevel l, int x, int z) {
        BlockPos col = new BlockPos(x, 0, z);
        if (!l.hasChunkAt(col)) return null;
        var dz = com.example.encroach.core.DistrictEvents.at(l, col);
        if (dz != null && dz.urban) return null;
        int y = surf(l, x, z);
        BlockPos top = new BlockPos(x, y, z);
        if (!l.getBlockState(top).is(BlockTags.DIRT) || !l.getFluidState(top.above()).isEmpty()) return null;
        for (int dx = -4; dx <= 4; dx++) for (int dz2 = -4; dz2 <= 4; dz2++) {
            int yy = surf(l, x + dx, z + dz2);
            if (Math.abs(yy - y) > 2) return null;
            if (!l.getFluidState(new BlockPos(x + dx, yy + 1, z + dz2)).isEmpty() || !l.getFluidState(new BlockPos(x + dx, yy, z + dz2)).isEmpty()) return null;
        }
        for (int dx = -11; dx <= 11; dx += 2) for (int dz2 = -11; dz2 <= 11; dz2 += 2) {
            int xx = x + dx, zz = z + dz2;
            if (!l.hasChunkAt(new BlockPos(xx, 0, zz))) return null;
            if (manMade(l.getBlockState(new BlockPos(xx, surf(l, xx, zz), zz)))) return null;
        }
        BlockPos at = top.above();
        if (!l.getBlockState(at).canBeReplaced() || !l.getBlockState(at.above()).canBeReplaced()) return null;
        return at;
    }

    static FangData.Hunt build(ServerLevel l, FangData d, BlockPos c, Player p) {
        RandomSource r = l.random;
        long now = l.getGameTime();
        FangData.Hunt h = new FangData.Hunt();
        h.id = d.nextId++; h.crate = c.asLong(); h.born = now; h.hunger = r.nextFloat();
        long tod = l.getDayTime() % 24000L;
        h.end = now + (tod >= 12500 ? 24000 - tod : 12000);                       // 해 뜰 때까지 (낮에 시험으로 세우면 반나절)
        h.dir = (float) Math.atan2(c.getZ() + 0.5 - p.getZ(), c.getX() + 0.5 - p.getX());   // 덫 = 플레이어가 올 쪽의 반대편 (몰이꾼이 등 뒤에서 밂)
        Vec3 td = trapDir(h);
        // ---- 가짜 보급 상자 · 연기 기름통 (상자는 플레이어 쪽을 봄)
        Direction face = Direction.fromYRot(Math.toDegrees(Math.atan2(td.x, -td.z)));
        put(l, h, c, FangBlocks.FAKE_CRATE.get(), face);
        BlockPos drumAt = ground(l, c.getX() + Mth.floor(-td.z * 2 + 0.5), c.getZ() + Mth.floor(td.x * 2 + 0.5));
        if (drumAt != null && put(l, h, drumAt, FangBlocks.SMOKE_DRUM.get(), face)) h.drum = drumAt.asLong();
        // ---- 덫: 깔때기 (멀수록 좁게)
        int n = 6 + r.nextInt(5);
        for (int i = 0, tries = 0; i < n && tries < 60; tries++) {
            double dist = 8 + r.nextDouble() * 12, half = Mth.lerp((dist - 8) / 12.0, 0.95, 0.35);
            double a = h.dir + (r.nextDouble() * 2 - 1) * half;
            BlockPos q = ground(l, c.getX() + Mth.floor(Math.cos(a) * dist + 0.5), c.getZ() + Mth.floor(Math.sin(a) * dist + 0.5));
            if (q == null || near(h.traps, q, 2)) continue;
            Block b = r.nextFloat() < 0.65F ? FangBlocks.BEAR_TRAP.get() : FangBlocks.SNARE.get();
            if (!put(l, h, q, b, Direction.from2DDataValue(r.nextInt(4)))) continue;
            h.traps.add(q.asLong());
            i++;
            if (r.nextBoolean()) {                                                  // 덫 표시: 2~4칸 옆
                double ma = r.nextDouble() * Math.PI * 2, md = 2 + r.nextDouble() * 2;
                BlockPos mq = ground(l, q.getX() + Mth.floor(Math.cos(ma) * md + 0.5), q.getZ() + Mth.floor(Math.sin(ma) * md + 0.5));
                if (mq != null && !near(h.traps, mq, 1)) put(l, h, mq, r.nextBoolean() ? FangBlocks.MARKER_KNOT.get() : FangBlocks.MARKER_BONES.get(), Direction.from2DDataValue(r.nextInt(4)));
            }
        }
        // ---- 고기 미끼: 상자 반대편(덫 반대쪽) 숲 16~22칸 — 감염체를 그쪽으로
        for (int k = 0; k < 12; k++) {
            double a = h.dir + Math.PI + (r.nextDouble() - 0.5) * 1.2, dist = 16 + r.nextDouble() * 6;
            BlockPos q = ground(l, c.getX() + Mth.floor(Math.cos(a) * dist + 0.5), c.getZ() + Mth.floor(Math.sin(a) * dist + 0.5));
            if (q != null && put(l, h, q, FangBlocks.MEAT_BAIT.get(), Direction.from2DDataValue(r.nextInt(4)))) { h.bait = q.asLong(); break; }
        }
        GangMarks.paint(l, GangMarks.HUNGRY_FANG.get(), c, 4, 18, 2, false);       // 상징 마크: 근처 나무 · 바위
        // ---- 사람: 가장자리에 숨음
        List<PmcEntity> crew = new ArrayList<>();
        addCrew(l, h, crew, Fang.LEADER, c, h.dir + Math.PI + (r.nextBoolean() ? 0.9 : -0.9), 20);
        int beaters = 2 + r.nextInt(2);
        for (int i = 0; i < beaters; i++) addCrew(l, h, crew, Fang.BEATER, c, h.dir + Math.PI + (i - (beaters - 1) / 2.0) * 0.8 + (r.nextDouble() - 0.5) * 0.3, 22 + r.nextInt(5));
        int trappers = 1 + r.nextInt(2);
        for (int i = 0; i < trappers; i++) addCrew(l, h, crew, Fang.TRAPPER, c, h.dir + (i == 0 ? 0.5 : -0.5), 15 + r.nextInt(4));
        if (r.nextBoolean()) addCrew(l, h, crew, Fang.SHOOTER, c, h.dir + (r.nextDouble() - 0.5) * 0.4, 25);
        if (crew.isEmpty()) { teardown(l, d, h); return null; }
        bindPosts(h);
        Fang.form(l, crew, c);
        d.hunts.add(h); d.setDirty();
        return h;
    }
    static boolean near(List<Long> list, BlockPos q, int r) {
        for (long t : list) { BlockPos p = BlockPos.of(t); if (Math.abs(p.getX() - q.getX()) <= r && Math.abs(p.getZ() - q.getZ()) <= r) return true; }
        return false;
    }
    /** 땅 위 첫 칸 (흙 · 풀 · 돌 위, 물 아님, 비었거나 풀 · 꽃) */
    static BlockPos ground(ServerLevel l, int x, int z) {
        if (!l.hasChunkAt(new BlockPos(x, 0, z))) return null;
        int y = surf(l, x, z);
        BlockPos top = new BlockPos(x, y, z), at = top.above();
        BlockState s = l.getBlockState(top);
        if (!s.isFaceSturdy(l, top, Direction.UP) || !s.getFluidState().isEmpty() || manMade(s)) return null;
        if (!l.getBlockState(at).canBeReplaced() || !l.getFluidState(at).isEmpty()) return null;
        return at;
    }
    static boolean put(ServerLevel l, FangData.Hunt h, BlockPos p, Block b, Direction f) {
        if (!l.getBlockState(p).canBeReplaced()) return false;
        BlockState s = b.defaultBlockState();
        if (s.hasProperty(HorizontalDirectionalBlock.FACING)) s = s.setValue(HorizontalDirectionalBlock.FACING, f);
        l.setBlock(p, s, 3);
        h.blocks.add(p.asLong());
        return true;
    }
    static void addCrew(ServerLevel l, FangData.Hunt h, List<PmcEntity> out, int kind, BlockPos c, double ang, double dist) {
        BlockPos at = stand(l, c.getX() + Mth.floor(Math.cos(ang) * dist + 0.5), c.getZ() + Mth.floor(Math.sin(ang) * dist + 0.5));
        if (at == null) return;
        float yaw = (float) (Math.atan2(-(c.getX() - at.getX()), c.getZ() - at.getZ()) * Mth.RAD_TO_DEG);
        PmcEntity e = Fang.spawn(l, kind, at, yaw);
        if (e == null) return;
        out.add(e);
        FangData.Crew w = new FangData.Crew(); w.id = e.getUUID(); w.kind = kind; w.post = at.asLong();
        h.crew.add(w);
    }
    static BlockPos stand(ServerLevel l, int x0, int z0) {
        for (int r = 0; r <= 3; r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                int x = x0 + dx, z = z0 + dz;
                if (!l.hasChunkAt(new BlockPos(x, 0, z))) continue;
                BlockPos p = new BlockPos(x, surf(l, x, z) + 1, z);
                BlockState below = l.getBlockState(p.below());
                if (l.getBlockState(p).canBeReplaced() && !isTrap(l.getBlockState(p)) && l.getBlockState(p.above()).canBeReplaced()
                        && below.isFaceSturdy(l, p.below(), Direction.UP) && below.getFluidState().isEmpty()) return p;
            }
        return null;
    }

    static void teardown(ServerLevel l, FangData d, FangData.Hunt h) {
        for (long q : h.blocks) {
            BlockPos p = BlockPos.of(q);
            if (!l.hasChunkAt(p)) continue;
            BlockState s = l.getBlockState(p);
            if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().startsWith("hungry_fang_")) l.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        }
        for (FangData.Crew w : h.crew) {
            Fang.POSTS.remove(w.id);
            Entity x = l.getEntity(w.id);
            if (x != null) x.discard(); else d.retired.add(w.id);
        }
        HOLDS.entrySet().removeIf(en -> h.traps.contains(en.getValue().at.asLong()));
        TALKED.remove(h.id);
        FangDialogue.abortFor(h.id, l);
        d.setDirty();
    }
    public static int clearAll(ServerLevel l) {
        FangData d = FangData.get(l.getServer());
        int n = d.hunts.size();
        for (FangData.Hunt h : d.hunts) teardown(l, d, h);
        d.hunts.clear(); d.setDirty();
        return n;
    }
    public static List<String> status(ServerLevel l) {
        FangData d = FangData.get(l.getServer());
        List<String> out = new ArrayList<>();
        long now = l.getGameTime();
        String[] st = {"WAIT", "HUNT", "CAUGHT", "RUSH", "DONE"};
        out.add("Hungry Fang: next in " + Math.max(0, d.next - now) / 20 + "s, hunts " + d.hunts.size());
        for (FangData.Hunt h : d.hunts) {
            int alive = crew(l, h).size();
            out.add(" #" + h.id + " " + st[Mth.clamp(h.state, 0, 4)] + " at " + h.crate().toShortString() + " crew " + alive + "/" + h.crew.size()
                    + " traps " + h.traps.size() + " (sprung " + h.sprung.size() + ", broken " + broken(l, h) + ") hunger " + Math.round(h.hunger * 100) + "% ends in " + Math.max(0, h.end - now) / 20 + "s");
        }
        return out;
    }
}

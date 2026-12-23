package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.crow.CrowConfig;
import com.example.encroach.crow.CrowData;
import com.example.encroach.crow.CrowDialogue;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

/**
 * 까마귀 우편 정보상 (12/11, 갱단 2) — 싸우지 않는 정보상. 표식 · 거래 · 신뢰도는 crow 패키지(CrowMod · CrowData · CrowDialogue).
 *  만남: 밤에 표식 6칸 안에 들면 10~20초 뒤 근처 어두운 곳에서 한 명이 걸어 나옴(CrowMod) → 플레이어 앞 3칸에서 멈춰 '걸어 나옴' → '기다림'.
 *  우클릭 = 거래 대화 (캐러밴과 같은 화면 · 카메라). 값을 받으면 '값 받기' → '단말기 확인 → 쪽지 건넴'.
 *  떠남: 거래가 끝나거나 2분 동안 말이 없으면 어둠 속으로 걸어가 사라짐 (20칸 밖 또는 30초).
 *  위험: 맞으면 / 감염체가 12칸 안이면 '연막 · 사라짐' (연기 입자 · 22틱째 지워짐). 때린 사람은 7일 거래 끊김 · 신뢰 0.
 *  누구의 적도 아님 (PmcEntity.enemyOf), 아무것도 떨구지 않음.
 */
public final class Crow {
    private Crow() {}

    public enum Phase { APPROACH, MEET, LEAVE, VANISH }

    /** 만남 상태 (서버, 저장 안 함 — 다시 불러오면 떠남) */
    public static final class State {
        public final UUID player; public final long mark;
        public Phase phase = Phase.APPROACH;
        public long since, idleUntil;
        public final float priceMul;
        PmcAction queued = PmcAction.NONE;
        Vec3 leaveTo; long leaveSince;
        public State(UUID player, long mark, float priceMul, long now) { this.player = player; this.mark = mark; this.priceMul = priceMul; this.since = now; }
    }

    /** 스폰 직후: 이름(별명) · 맨손 */
    static void setup(PmcEntity e) {
        e.setBaseName(Component.translatable("crow.encroach.name." + Math.floorMod(e.variant(), 5)).getString());
        e.setCustomName(Component.translatable("crow.encroach.name." + Math.floorMod(e.variant(), 5)));
        e.setCustomNameVisible(false);
    }

    /** 표식 근처 어두운 곳에서 플레이어를 향해 걸어 나오는 정보상 하나 */
    public static PmcEntity spawnFor(ServerLevel l, ServerPlayer p, BlockPos mark) {
        BlockPos at = null;
        Vec3 look = p.getLookAngle().multiply(1, 0, 1);
        for (int k = 0; k < 40 && at == null; k++) {
            double a = l.random.nextDouble() * Math.PI * 2, r = 9 + l.random.nextDouble() * 7;
            int x = Mth.floor(mark.getX() + Math.cos(a) * r), z = Mth.floor(mark.getZ() + Math.sin(a) * r);
            BlockPos s = stand(l, x, mark.getY(), z);
            if (s == null) continue;
            Vec3 to = Vec3.atBottomCenterOf(s).subtract(p.position()).multiply(1, 0, 1);
            boolean seen = look.lengthSqr() > 1e-4 && to.lengthSqr() > 1e-4 && to.normalize().dot(look.normalize()) > 0.35;
            int light = l.getBrightness(LightLayer.BLOCK, s);
            if (k < 30 && (seen || light > 7)) continue;                                  // 앞 30번은 보이지 않는 어두운 곳만
            at = s;
        }
        if (at == null) return null;
        PmcEntity e = ModEntities.CROW_POST.get().create(l);
        if (e == null) return null;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, l.random.nextFloat() * 360F, 0);
        e.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        float mul = 1.0F + (l.random.nextFloat() * 2 - 1) * CrowConfig.PRICE_SWING.get().floatValue();
        e.crowSt = new State(p.getUUID(), mark.asLong(), mul, l.getGameTime());
        l.addFreshEntity(e);
        return e;
    }

    /** x,z 기둥에서 y 근처(+3 ~ −5) 설 수 있는 자리 (발밑 단단 · 두 칸 빔) */
    static BlockPos stand(ServerLevel l, int x, int y, int z) {
        for (int dy = 3; dy >= -5; dy--) {
            BlockPos b = new BlockPos(x, y + dy, z);
            if (!l.hasChunkAt(b)) return null;
            if (l.getBlockState(b.below()).isFaceSturdy(l, b.below(), net.minecraft.core.Direction.UP)
                    && l.getBlockState(b).getCollisionShape(l, b).isEmpty() && l.getBlockState(b.above()).getCollisionShape(l, b.above()).isEmpty()
                    && l.getFluidState(b).isEmpty()) return b;
        }
        return null;
    }

    /** 맞음: 바로 연막 · 사라짐. 플레이어가 때렸으면 7일 거래 끊김 · 신뢰 0 */
    static void onHurt(PmcEntity e, DamageSource src) {
        if (src.getEntity() instanceof ServerPlayer p && !p.isCreative() && !p.isSpectator()) CrowData.get(p.server).cutOff(p.getUUID(), e.level().getGameTime());
        vanish(e);
    }

    /** 연막 · 사라짐 시작 (대화 중이면 끊음) */
    public static void vanish(PmcEntity e) {
        if (e.crowSt == null) e.crowSt = new State(new UUID(0, 0), 0, 1, e.level().getGameTime());
        if (e.crowSt.phase == Phase.VANISH) return;
        e.crowSt.phase = Phase.VANISH;
        CrowDialogue.abortFor(e);
        e.getNavigation().stop();
        e.cancelAction();
        e.setAction(PmcAction.GANG_CROW_VANISH);
    }

    /** 대화에서: 값을 받음 → '값 받기' 다음 '단말기 확인 → 쪽지 건넴' */
    public static void paid(PmcEntity e) {
        if (e.crowSt == null || e.crowSt.phase == Phase.VANISH) return;
        e.cancelAction();
        e.setAction(PmcAction.GANG_CROW_TAKE);
        e.crowSt.queued = PmcAction.GANG_CROW_CHECK;
    }
    /** 대화가 끝남 → 떠남 */
    public static void leave(PmcEntity e) {
        if (e.crowSt == null || e.crowSt.phase == Phase.VANISH) return;
        e.crowSt.phase = Phase.LEAVE; e.crowSt.leaveTo = null;
    }
    /** 대화 중 계속 붙잡아 둠 (말이 오가면 기다림 시간을 늘림) */
    public static void talking(PmcEntity e, long now) {
        if (e.crowSt == null) return;
        e.crowSt.idleUntil = now + CrowConfig.WAIT.get();
        if (e.crowSt.phase == Phase.APPROACH) e.crowSt.phase = Phase.MEET;
    }

    // ================================================================== 판단 (매 틱)
    static class Brain extends Goal {
        final PmcEntity mob;
        int repath;
        Brain(PmcEntity mob) { this.mob = mob; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return mob.crow(); }
        @Override public boolean canContinueToUse() { return mob.crow() && mob.isAlive(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            if (!(mob.level() instanceof ServerLevel l)) return;
            long now = l.getGameTime();
            State st = mob.crowSt;
            if (st == null) { st = mob.crowSt = new State(new UUID(0, 0), 0, 1, now); st.phase = Phase.LEAVE; }   // 불러온 정보상: 떠남
            PmcAction a = mob.action();
            // ---- 연막 · 사라짐
            if (st.phase == Phase.VANISH) {
                if (a != PmcAction.GANG_CROW_VANISH) mob.setAction(PmcAction.GANG_CROW_VANISH);
                int t = mob.actionT;
                if (t == 10) {
                    l.playSound(null, mob.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 0.6F);
                    l.playSound(null, mob.blockPosition(), SoundEvents.LINGERING_POTION_THROW, SoundSource.NEUTRAL, 0.8F, 0.7F);
                }
                if (t >= 10) {
                    double k = Math.min(1.0, (t - 10) / 10.0);
                    l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mob.getX(), mob.getY() + 0.4 + k, mob.getZ(), 6, 0.7 + k, 0.4 + k * 0.6, 0.7 + k, 0.01);
                    l.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 0.8, mob.getZ(), 10, 0.9, 0.8, 0.9, 0.02);
                }
                if (t >= 22) { l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 30, 1.4, 1.0, 1.4, 0.01); mob.discard(); }
                return;
            }
            // ---- 위험: 감염체가 12칸 안
            if (now % 10 == 0 && !l.getEntitiesOfClass(LivingEntity.class, new AABB(mob.blockPosition()).inflate(12, 6, 12), x -> x.isAlive() && EncroachEvents.isInfected(x)).isEmpty()) {
                vanish(mob); return;
            }
            // ---- 동작이 끝나면 다음 동작
            if (a != PmcAction.NONE && !a.loop && mob.actionT >= a.len) { mob.setAction(PmcAction.NONE); a = PmcAction.NONE; }
            if (a == PmcAction.NONE && st.queued != PmcAction.NONE) { mob.setAction(st.queued); st.queued = PmcAction.NONE; a = mob.action(); }
            Player p = l.getPlayerByUUID(st.player);
            switch (st.phase) {
                case APPROACH -> {
                    if (p == null || !p.isAlive() || p.distanceTo(mob) > 48 || now - st.since > 1200) { st.phase = Phase.LEAVE; return; }
                    mob.getLookControl().setLookAt(p, 30, 30);
                    if (mob.distanceTo(p) > 3.0) {
                        if (--repath <= 0) { repath = 10; mob.getNavigation().moveTo(p, 0.55); }
                    } else {
                        mob.getNavigation().stop();
                        st.phase = Phase.MEET; st.idleUntil = now + CrowConfig.WAIT.get();
                        mob.cancelAction(); mob.setAction(PmcAction.GANG_CROW_ARRIVE);
                    }
                }
                case MEET -> {
                    boolean talk = p instanceof ServerPlayer sp && CrowDialogue.talkingWith(sp, mob);
                    if (p == null || !p.isAlive() || (!talk && (p.distanceTo(mob) > 24 || now > st.idleUntil))) { st.phase = Phase.LEAVE; return; }
                    mob.getNavigation().stop();
                    mob.getLookControl().setLookAt(p, 30, 30);
                    if (a == PmcAction.NONE) mob.setAction(PmcAction.GANG_CROW_WAIT);
                }
                case LEAVE -> {
                    if (a == PmcAction.GANG_CROW_WAIT) mob.cancelAction();
                    if (a.gang() && a != PmcAction.GANG_CROW_WAIT && a != PmcAction.NONE) return;   // 하던 동작(쪽지 건넴 등)은 마저
                    if (st.leaveTo == null) {
                        st.leaveSince = now;
                        Vec3 from = p != null ? p.position() : mob.position();
                        Vec3 dir = mob.position().subtract(from).multiply(1, 0, 1);
                        if (dir.lengthSqr() < 1e-3) dir = new Vec3(l.random.nextDouble() - 0.5, 0, l.random.nextDouble() - 0.5);
                        dir = dir.normalize();
                        st.leaveTo = mob.position().add(dir.scale(26));
                    }
                    if (--repath <= 0) { repath = 20; mob.getNavigation().moveTo(st.leaveTo.x, st.leaveTo.y, st.leaveTo.z, 0.6); }
                    Player near = l.getNearestPlayer(mob, 64);
                    boolean far = near == null || near.distanceTo(mob) > 20;
                    boolean dark = l.getBrightness(LightLayer.BLOCK, mob.blockPosition()) < 6;
                    if ((far && dark) || near == null || near.distanceTo(mob) > 32 || now - st.leaveSince > 600) mob.discard();   // 어둠 속으로
                }
                default -> {}
            }
        }
    }
}

package com.example.encroach.ai.feed;

import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;

/**
 * 인간형 감염체가 시체를 찾아가 무릎 꿇고 느긋하게 뜯어 먹음(사용자 2026-12-23).
 *
 * <ul>
 *   <li>찾기: 표적이 없을 때 1초마다, 감염체가 대상을 알아채는 거리(따라가기 거리 속성 FOLLOW_RANGE) 안의 가장 가까운 시체.
 *       뼈가 된 시체 · 다른 먹는 놈이 잡은 시체 · 물속 시체는 뺌.</li>
 *   <li>다가가기: 시체 가운데에서 {@value #STAND}블록 떨어진 곳(입이 시체 위에 오는 거리 — 동작에서 잰 값)까지 걸어감.</li>
 *   <li>먹기: 꿇어앉기 {@value #EAT_IN}틱 → 한 입 {@value #EAT_CYCLE}틱(3초)마다 반복. 한 입마다 체력 {@value #HEAL_MIN}~{@value #HEAL_MAX} 무작위 회복.</li>
 *   <li>시체 한 구 = {@value #BITES_MIN}~{@value #BITES_MAX}입(시체마다 무작위, 시체에 저장 — 여럿이 나눠 먹어도 합쳐서 셈). 다 먹으면 뼈 → 기존대로 20초 뒤 사라짐.</li>
 *   <li>도중에 그만둠(플레이어 · 시체 사라짐): 시체는 남은 입 수 그대로(뼈가 되지 않음) — 다른 감염체가 이어 먹을 수 있음.</li>
 *   <li>알아챔: 기존 감지(표적 고르기 · 맞음 · 무리 알림)로 표적이 생기면 먹기를 멈추고 고개를 들어 {@value #LOOK}틱(1초) 노려본 뒤 끝 → 기존 추격 · 공격이 이어받음.</li>
 * </ul>
 */
public class EatCorpseGoal extends Goal {
    public static final int NONE = 0, EAT_IN_PHASE = 1, EAT_PHASE = 2, LOOK_PHASE = 3, OUT_PHASE = 4;
    static final int APPROACH = 9;   // 서버 안 단계(동작 없음)

    static final double STAND = 0.8;
    static final int EAT_IN = 12, EAT_CYCLE = 60, BITE_AT = 15, LOOK = 20, OUT = 12;
    static final int BITES_MIN = 3, BITES_MAX = 7;
    static final float HEAL_MIN = 3.0F, HEAL_MAX = 6.0F;
    static final String KEY_BITES = "encroach_bites_left";
    private static final int SEARCH_EVERY = 20, REPATH = 10, APPROACH_GIVE_UP = 200, FAIL_COOLDOWN = 100;

    private final PathfinderMob mob;
    private CorpseEntity corpse;
    private LivingEntity spotted;
    private int phase = NONE, t, repath, search, approachT, cooldown;

    public EatCorpseGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    /** 동작 단계(클라이언트로 보내는 값) — 다가가는 중은 NONE */
    public int phase() { return phase == APPROACH ? NONE : phase; }

    public int phaseTicks() { return t; }

    // ───────────────────────────── 시작 · 계속
    @Override
    public boolean canUse() {
        if (cooldown > 0) { cooldown--; return false; }
        if (mob.getTarget() != null || mob.isPassenger() || mob.isVehicle() || !mob.isAlive()) return false;
        if (--search > 0) return false;
        search = reducedTickDelay(SEARCH_EVERY);   // canUse 는 2틱에 한 번만 불림 → 실제 1초
        corpse = findCorpse();
        return corpse != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (phase == NONE) return false;                                 // 끝났거나 포기
        if (phase == LOOK_PHASE || phase == OUT_PHASE) return true;   // 끝 동작은 마저 함
        if (!mob.isAlive()) return false;
        if (phase == EAT_IN_PHASE || phase == EAT_PHASE) return true;  // 알아챔 → 고개 들기, 시체 잃음 → 일어서기 로 tick 에서 넘어감
        return mob.getTarget() == null && corpse != null && edible(corpse);   // 다가가는 중
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() {
        set(APPROACH);
        repath = 0; approachT = 0;
        if (corpse != null) corpse.reserve(mob);
    }

    @Override
    public void stop() {
        finishIfEmpty();
        if (corpse != null && corpse.eaterId() == mob.getId()) corpse.release();   // 물어뜯은 표시를 하지 않으므로 release 가 뼈로 만들지 않음
        corpse = null; spotted = null;
        if (phase != NONE && phase != APPROACH) CorpseFeeding.send(mob, NONE, 0);
        phase = NONE; t = 0;
        mob.getNavigation().stop();
    }

    // ───────────────────────────── 매 틱
    @Override
    public void tick() {
        if (!(mob.level() instanceof ServerLevel sl)) return;
        t++;
        LivingEntity target = mob.getTarget();
        if (target != null && (phase == EAT_IN_PHASE || phase == EAT_PHASE)) {   // 플레이어 등 알아챔 → 고개 들기
            spotted = target;
            finishIfEmpty();
            if (corpse != null && corpse.eaterId() == mob.getId()) corpse.release();
            set(LOOK_PHASE);
        }
        switch (phase) {
            case APPROACH -> tickApproach();
            case EAT_IN_PHASE -> {
                hold(); faceCorpse();
                if (corpse == null || !held(corpse)) { set(OUT_PHASE); return; }
                corpse.claim(mob);
                if (t >= EAT_IN) set(EAT_PHASE);
            }
            case EAT_PHASE -> {
                hold(); faceCorpse();
                if (corpse == null || !held(corpse)) { set(OUT_PHASE); return; }
                corpse.claim(mob);
                int c = (t - 1) % EAT_CYCLE;
                if (c == BITE_AT) bite(sl);
                if (c == EAT_CYCLE - 1 && bitesLeft(corpse) <= 0) { corpse.toBones(); corpse = null; set(OUT_PHASE); }
            }
            case LOOK_PHASE -> {
                hold();
                LivingEntity s = spotted != null && spotted.isAlive() ? spotted : mob.getTarget();
                if (s != null) mob.getLookControl().setLookAt(s, 30.0F, 30.0F);
                if (t >= LOOK) { phase = NONE; CorpseFeeding.send(mob, NONE, 0); }   // 끝 → 다음 판단에서 멈춤 → 기존 추격 목표(우선순위 2)가 이어받음
            }
            case OUT_PHASE -> {
                hold();
                if (t >= OUT) { phase = NONE; CorpseFeeding.send(mob, NONE, 0); cooldown = reducedTickDelay(SEARCH_EVERY); }
            }
            default -> { }
        }
    }

    private void tickApproach() {
        if (corpse == null || !edible(corpse)) { phase = NONE; return; }
        corpse.reserve(mob);
        Vec3 c = corpse.position();
        Vec3 d = new Vec3(mob.getX() - c.x, 0, mob.getZ() - c.z);
        double dist = d.length();
        mob.getLookControl().setLookAt(c.x, c.y + 0.2, c.z, 30.0F, 30.0F);
        if (dist <= STAND + 0.25 && Math.abs(mob.getY() - c.y) < 1.2) {
            mob.getNavigation().stop();
            set(EAT_IN_PHASE);
            if (!corpse.getPersistentData().contains(KEY_BITES))
                corpse.getPersistentData().putInt(KEY_BITES, BITES_MIN + mob.getRandom().nextInt(BITES_MAX - BITES_MIN + 1));
            return;
        }
        if (++approachT > APPROACH_GIVE_UP) { giveUp(); return; }
        if (--repath <= 0) {
            repath = REPATH;
            Vec3 dir = dist > 1.0E-3 ? d.scale(1.0 / dist) : new Vec3(1, 0, 0);
            Vec3 p = c.add(dir.scale(STAND));
            if (!mob.getNavigation().moveTo(p.x, p.y, p.z, 1.0) && approachT > 40) giveUp();
        }
    }

    private void giveUp() {
        phase = NONE;
        cooldown = reducedTickDelay(FAIL_COOLDOWN);   // 실제 5초
    }

    private void bite(ServerLevel sl) {
        if (corpse == null) return;
        CompoundTag d = corpse.getPersistentData();
        int left = d.getInt(KEY_BITES);
        if (left <= 0) return;
        d.putInt(KEY_BITES, left - 1);
        mob.heal(HEAL_MIN + mob.getRandom().nextFloat() * (HEAL_MAX - HEAL_MIN));
        double x = corpse.getX(), y = corpse.getY() + 0.3, z = corpse.getZ();
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), x, y, z, 8, 0.2, 0.08, 0.2, 0.05);
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.05F, 0.08F), 1.2F), x, y + 0.1, z, 6, 0.2, 0.1, 0.2, 0.02);
        sl.playSound(null, mob.blockPosition(), ModSounds.FEED_BITE.get(), SoundSource.HOSTILE, 0.8F, 1.15F + mob.getRandom().nextFloat() * 0.1F);
        sl.playSound(null, mob.blockPosition(), ModSounds.FEED_CHEW.get(), SoundSource.HOSTILE, 0.6F, 1.1F);
    }

    // ───────────────────────────── 도움
    private void set(int p) {
        phase = p; t = 0;
        if (p != APPROACH) CorpseFeeding.send(mob, p, 0);
    }

    /** 먹는 동안 제자리 — 공통 AI(무리 따라가기 등)가 길찾기를 걸어도 매 틱 멈춤. 넉백 등 밀림은 그대로 둠 */
    private void hold() {
        mob.getNavigation().stop();
    }

    /** 마지막 입까지 먹었는데 씹는 도중 그만두면(알아챔 등) 바로 뼈로 — 남은 입 0 인 시체가 남지 않게 */
    private void finishIfEmpty() {
        if (corpse != null && corpse.isAlive() && !corpse.isBones() && corpse.getPersistentData().contains(KEY_BITES) && bitesLeft(corpse) <= 0)
            corpse.toBones();
    }

    private void faceCorpse() {
        if (corpse == null) return;
        float yaw = (float) (Mth.atan2(corpse.getZ() - mob.getZ(), corpse.getX() - mob.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    /** 새로 먹기 시작할 수 있는 시체 */
    private boolean edible(CorpseEntity c) {
        return held(c) && !c.isInWater() && bitesLeft(c) > 0;
    }

    /** 먹던 시체를 계속 붙잡고 있을 수 있는지(남은 입 수와 상관없이) — 다른 몹이 가져가면 false */
    private boolean held(CorpseEntity c) {
        return c.isAlive() && !c.isBones() && c.eatableBy(mob, 0);
    }

    static int bitesLeft(CorpseEntity c) {
        CompoundTag d = c.getPersistentData();
        return d.contains(KEY_BITES) ? d.getInt(KEY_BITES) : 1;   // 아직 아무도 안 먹음 = 먹을 수 있음
    }

    private CorpseEntity findCorpse() {
        double r = Math.max(4.0, mob.getAttributeValue(Attributes.FOLLOW_RANGE));
        AABB box = mob.getBoundingBox().inflate(r, 4.0, r);
        List<CorpseEntity> list = mob.level().getEntitiesOfClass(CorpseEntity.class, box, c -> edible(c) && !c.reservedByOther(mob));
        CorpseEntity best = null;
        double bd = r * r;
        for (CorpseEntity c : list) {
            double d = c.distanceToSqr(mob);
            if (d < bd) { bd = d; best = c; }
        }
        return best;
    }
}

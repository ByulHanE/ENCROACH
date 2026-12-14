package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 감염된 철골렘: 감염된 채 죽은 철골렘이 되살아난 것 (잠식 3단계부터는 드물게 자연 스폰).
 * 느리지만 아주 단단하고 넉백을 받지 않음. 가까이 오면 두 팔로 내려찍어 띄움.
 *
 * 특수 연계 공격 (등의 낫 꼬리) — 3~9칸 거리의 상대에게, 재사용 대기 8~10초:
 *   1) 낚아채기 (0~18틱)  : 꼬리를 뒤로 감았다가 낫처럼 내리찍어 상대를 골렘 앞으로 끌어옴
 *   2) 내려찍기 (18~32틱) : 두 팔을 치켜들었다 땅을 내려찍어 앞쪽 주변 모두에게 피해 + 공중으로 띄움
 *   3) 꿰뚫기   (32~46틱) : 꼬리를 젖혔다가 어깨 너머로 창처럼 뻗어 공중의 상대를 꿰뚫고 멀리 날려 보냄 + 감염 2단계
 * 1단계가 빗나가면 연계는 거기서 끝남. 연계 중엔 제자리에 서서 상대를 바라봄.
 *
 * 특수 공격 2 — 붙잡아 던지기 (주변에 다른 감염체 무리가 있을 때 우선 사용):
 *   0~12틱  : 꼬리를 뻗어 상대를 휘감음
 *   12~40틱 : 상대를 머리 위로 높이 들어 올린 채 버둥거리게 함 (꼬리가 조여 조금씩 피해)
 *   40틱    : 감염체가 가장 많이 몰려 있는 곳을 향해 상대를 포물선으로 내던짐 (무리가 없으면 멀리 내던짐)
 *
 * 특수 공격 3 — 회오리 휩쓸기 (둘러싸였거나 상대가 바짝 붙었을 때): 꼬리를 낮게 뻗어 골렘 둘레를 한 바퀴 휩쓸어 모두 날려 버림
 * 특수 공격 4 — 연타 찌르기 (3~8칸): 꼬리를 세 번 젖혔다 빠르게 찔러 넣음, 마지막 찌르기에 감염
 * 특수 공격 5 — 땅속 습격 (6~16칸): 꼬리를 땅에 박아 넣으면 땅이 갈라지며 상대 발밑까지 파고들어 솟구쳐 띄움
 * 특수 공격은 거리·주변 상황에 맞는 것들 중 무작위로 고르고, 방금 쓴 것은 잘 안 씀 (재사용 대기 5~8초)
 * 일반 근접도 네 가지가 번갈아 나옴: 두 팔 내려찍기(띄움) / 오른팔 후려치기(옆으로 날림) / 꼬리 찌르기(감염) / 헤이메이커(정면으로 멀리 날림)
 *
 * 탱크 같은 움직임:
 *  - 새 상대를 발견하면 몸을 젖히고 팔을 벌려 포효 (30초에 한 번)
 *  - 상대가 멀면(8칸 이상) 고릴라처럼 숙이고 돌진 — 이동 속도 +55%
 *  - 바위 던지기 (8~26칸): 땅을 파 바위를 뜯어 머리 위로 들었다가 상대에게 포물선으로 던짐
 *  - 문·다락문·울타리 문처럼 열고 닫는 문은 몸으로 밀어붙여 부숨. 단단할수록(블록 경도) 오래 걸리고, 돌진 중엔 2.5배 빠름
 *    (철문 같은 단단한 문도 결국 부서짐. 게임 규칙 mobGriefing 이 꺼져 있으면 부수지 않음)
 *  - 돌진하다 부술 수 없는 블록(벽·바위 등)에 정면으로 부딪히면 멈춰서 2초간 휘청거림.
 *    휘청이는 동안엔 아무 공격도 못 하고, 받는 피해가 50% 늘어남 (반격 기회)
 *  - 체력 35% 이하면 광폭화: 특수 공격 대기가 절반, 이동 +15%, 꼬리가 계속 떨림
 */
public class InfectedGolemEntity extends InfectedHumanEntity {
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(InfectedGolemEntity.class, EntityDataSerializers.INT);
    /** 원거리 가드 중 (총·화살에 맞으면 3초간 팔짱 가드를 하고 다가옴) */
    private static final EntityDataAccessor<Boolean> GUARD = SynchedEntityData.defineId(InfectedGolemEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int GUARD_TICKS = 60;
    private static final float GUARD_REDUCTION = 0.25F;
    private int guardTicks, lastClang;
    private float guardAnim, guardAnimO;
    public static final int MOVE_COMBO = 0, MOVE_THROW = 1, MOVE_SWEEP = 2, MOVE_BARRAGE = 3, MOVE_BURROW = 4, MOVE_ROAR = 5, MOVE_ROCK = 6,
            MELEE_SLAM = 7, MELEE_SWIPE = 8, MELEE_JAB = 9, MELEE_HAYMAKER = 10, MOVE_STAGGER = 11, MOVE_CHARGE = 12;
    private int chargeTicks = 0, staggerCooldown = 0, wallsBroken = 0;
    private double lastSpeed = 0.0;
    /** 동작 길이(틱) — client/GolemAnim 키프레임과 같아야 함 (golem_moves.py) */
    private static final int[] MOVE_LEN = {46, 52, 30, 40, 42, 60, 56, 26, 24, 20, 30, 40, 60};
    private Vec3 chargeDir = Vec3.ZERO;
    private final java.util.Set<Integer> chargeHit = new java.util.HashSet<>();
    private boolean ramming = false;
    private static final net.minecraft.resources.ResourceLocation SPRINT_ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach", "golem_sprint");
    private LivingEntity lastSeenTarget;
    private final java.util.Map<BlockPos, Float> breakProgress = new java.util.HashMap<>();
    private int roarCooldown = 0;
    private static final EntityDataAccessor<Integer> ATTACK_KIND = SynchedEntityData.defineId(InfectedGolemEntity.class, EntityDataSerializers.INT);
    private int nextKind = 0, lastMove = -1;
    private Vec3 burrowTo;
    public static final int GRAB_HIT = 10, THROW_AT = 40, THROW_END = 52;
    private LivingEntity grabbed;
    private static final EntityDataAccessor<Integer> COMBO_START = SynchedEntityData.defineId(InfectedGolemEntity.class, EntityDataSerializers.INT);
    public static final int HOOK_HIT = 11, SLAM_HIT = 26, SKEWER_HIT = 40, COMBO_END = 46;
    private static final double RANGE_MAX = 9.0;
    private int comboCooldown = 60;
    private boolean hooked;

    public InfectedGolemEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.xpReward = 25;
        if (this.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation nav) {
            nav.setCanOpenDoors(true);          // 문을 길로 보고 그대로 밀고 들어옴 (실제로는 부수고 지나감)
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 벽 너머의 플레이어도 감지: 한 번도 보지 못했어도 24칸 안이면 벽을 사이에 두고 바로 상대로 삼음 (시야 검사 끔)
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this,
                net.minecraft.world.entity.player.Player.class, 5, false, false, p -> InfectedHumanEntity.isPrey(p)) {
            {
                this.targetConditions = net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat()
                        .range(24.0).ignoreLineOfSight().selector(p -> InfectedHumanEntity.isPrey(p));
            }
        });
    }

    /** 골렘은 덩치가 커서 20칸 밖에서 달려오고, 6칸 안에선 묵직하게 걸어옴 */
    @Override
    protected net.minecraft.world.entity.ai.goal.Goal createChaseGoal() {
        return new com.example.encroach.entity.infected.ai.InfectedChaseGoal(this, 1.25, 1.0, 0.75, 14.0, 6.0) {
            @Override protected int attackInterval() { return 30; }
        };
    }

    /** 바로 앞(몸통 높이)에 돌진으로도 못 부수는 단단한 블록(철 이상 강도, 또는 몹 파괴 규칙이 꺼짐)이 있나 */
    private boolean hitWall(ServerLevel sl) {
        Vec3 fw = Vec3.directionFromRotation(0.0F, this.getYRot());
        boolean grief = sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        for (int dy = 0; dy < 3; dy++) {
            BlockPos bp = BlockPos.containing(this.position().add(fw.scale(1.2)).add(0, dy + 0.5, 0));
            BlockState st = sl.getBlockState(bp);
            if (st.isAir() || st.getCollisionShape(sl, bp).isEmpty()) continue;
            if (!grief || !ramBreakable(sl, bp, st)) return true;
        }
        return false;
    }

    /** 철 블록(경도 5)보다 약한 블록은 돌진으로 부서짐: 벽돌·돌·나무·유리·문 등. 철·흑요석·기반암 등은 못 부숨 */
    public static final float RAM_MAX_HARDNESS = 5.0F;
    private static boolean ramBreakable(ServerLevel sl, BlockPos bp, BlockState st) {
        float h = st.getDestroySpeed(sl, bp);
        return h >= 0.0F && h < RAM_MAX_HARDNESS;
    }

    /** 돌진 중: 앞을 막은 약한 블록(몸통 폭 3칸 × 높이 3칸)을 그대로 부수고 지나감. 부순 개수를 돌려줌 */
    private int ramThroughWalls(ServerLevel sl) {
        if (!sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return 0;
        Vec3 fw = chargeDir;
        Vec3 side = new Vec3(-fw.z, 0, fw.x);
        int broken = 0;
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        for (double fwd : new double[]{0.9, 1.5}) {
            for (int dy = 0; dy < 3; dy++) {
                for (int sd = -1; sd <= 1; sd++) {
                    BlockPos bp = BlockPos.containing(this.position().add(fw.scale(fwd)).add(side.scale(0.7 * sd)).add(0, dy + 0.4, 0));
                    if (!seen.add(bp)) continue;
                    BlockState st = sl.getBlockState(bp);
                    if (st.isAir() || st.getCollisionShape(sl, bp).isEmpty() || !ramBreakable(sl, bp, st)) continue;
                    sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, st),
                            bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, 24, 0.4, 0.4, 0.4, 0.3);
                    sl.destroyBlock(bp, true, this);
                    broken++;
                }
            }
        }
        if (broken > 0) {
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.4F);
            this.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.5F);
        }
        return broken;
    }

    /** 상대와 나 사이를 블록이 막고 있나 (종류 상관없이) */
    private boolean wallBetween(ServerLevel sl, LivingEntity t) {
        var hit = sl.clip(new net.minecraft.world.level.ClipContext(this.getEyePosition(), t.getEyePosition(), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
    }

    /** 상대와 나 사이를 막는 벽이 있고, 그게 돌진으로 부술 수 있는 벽인가 (벽 너머 상대를 감지) */
    private boolean breakableWallBetween(ServerLevel sl, LivingEntity t) {
        Vec3 from = this.getEyePosition(), to = t.getEyePosition();
        var hit = sl.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return false;
        BlockPos bp = hit.getBlockPos();
        return sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) && ramBreakable(sl, bp, sl.getBlockState(bp));
    }

    private void staggerTick(ServerLevel sl, int c) {
        if (c == 0) {                                                       // 쾅!
            Vec3 f = front(1.3);
            BlockState st = sl.getBlockState(BlockPos.containing(f.x, this.getY() + 1.0, f.z));
            if (!st.isAir()) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, st),
                    f.x, this.getY() + 1.4, f.z, 40, 0.5, 0.8, 0.5, 0.25);
            sl.sendParticles(ParticleTypes.EXPLOSION, f.x, this.getY() + 1.5, f.z, 1, 0, 0, 0, 0);
            this.playSound(SoundEvents.ANVIL_LAND, 1.5F, 0.4F);
            this.playSound(SoundEvents.RAVAGER_STUNNED, 1.6F, 0.6F);
            this.playSound(SoundEvents.IRON_GOLEM_HURT, 1.2F, 0.5F);
        }
        if (c >= 6 && c <= 34 && c % 4 == 0) {                             // 머리 위로 빙빙 도는 별(어지러움)
            double a = c * 0.6;
            sl.sendParticles(ParticleTypes.CRIT, this.getX() + Math.cos(a) * 0.8, this.getY() + 3.1, this.getZ() + Math.sin(a) * 0.8, 3, 0.05, 0.05, 0.05, 0.0);
        }
    }

    /** 휘청이는 동안 받는 피해 +50%. 원거리(총·화살)에 맞으면 쇳소리 + 불꽃이 튀고 팔짱 가드를 하며 다가옴 (가드 중엔 원거리 피해 -25%) */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (getMove() == MOVE_STAGGER && inCombo()) amount *= 1.5F;
        boolean ranged = isRanged(source);
        if (ranged && guardTicks > 0) amount *= 1.0F - GUARD_REDUCTION;
        boolean r = super.hurt(source, amount);
        if (ranged && this.isAlive() && this.level() instanceof ServerLevel sl) {
            clang(sl, source);
            guardTicks = GUARD_TICKS;
            this.entityData.set(GUARD, true);
            if (this.getTarget() == null && source.getEntity() instanceof LivingEntity shooter && this.canAttack(shooter)) this.setTarget(shooter);
        }
        return r;
    }

    /** 총알·화살처럼 멀리서 날아온 공격인지 */
    private static boolean isRanged(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                || direct instanceof net.minecraft.world.entity.projectile.Projectile
                || (direct != null && source.getEntity() != null && direct != source.getEntity());
    }

    /** TaCZ 총알이 철 블록에 맞을 때와 같은 쇳소리(금속 블록 소리) + 맞은 자리에 불꽃 */
    private void clang(ServerLevel sl, DamageSource source) {
        if (this.tickCount - lastClang < 2) return;                                // 연사해도 소리가 뭉개지지 않게
        lastClang = this.tickCount;
        sl.playSound(null, this.getX(), this.getY() + 1.4, this.getZ(), SoundEvents.METAL_STEP, this.getSoundSource(),
                1.0F, 0.9F + this.random.nextFloat() * 0.2F);
        Vec3 hit = source.getDirectEntity() != null ? source.getDirectEntity().position() : this.position().add(0, 1.6, 0);
        var bb = this.getBoundingBox();
        hit = new Vec3(Mth.clamp(hit.x, bb.minX, bb.maxX), Mth.clamp(hit.y, bb.minY + 0.5, bb.maxY), Mth.clamp(hit.z, bb.minZ, bb.maxZ));
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 6, 0.05, 0.05, 0.05, 0.25);
        sl.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 3, 0.05, 0.05, 0.05, 0.2);
    }

    /** 원거리 가드 자세 (0~1, 모델용). 특수 공격 중엔 풀림 */
    public float getGuardAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), guardAnimO, guardAnim); }

    private static boolean isDoorLike(BlockState st) {
        return st.is(net.minecraft.tags.BlockTags.DOORS) || st.is(net.minecraft.tags.BlockTags.TRAPDOORS)
                || st.is(net.minecraft.tags.BlockTags.FENCE_GATES);
    }

    /** 앞을 막은 문을 몸으로 밀어붙여 부숨. 진행도는 블록 경도에 반비례, 돌진 중이면 빠름 */
    private void smashDoors(ServerLevel sl, boolean charging) {
        java.util.Set<BlockPos> touched = new java.util.HashSet<>();
        Vec3 fw = Vec3.directionFromRotation(0.0F, this.getYRot());
        Vec3 side = new Vec3(-fw.z, 0, fw.x);
        for (int dy = 0; dy < 3; dy++) {
            for (int sd = -1; sd <= 1; sd++) {
                Vec3 p = this.position().add(fw.scale(1.25)).add(side.scale(0.6 * sd)).add(0, dy + 0.5, 0);
                BlockPos bp = BlockPos.containing(p);
                if (!touched.add(bp)) continue;
                BlockState st = sl.getBlockState(bp);
                if (!isDoorLike(st)) continue;
                float hard = st.getDestroySpeed(sl, bp);
                if (hard < 0) continue;                                       // 부술 수 없는 블록
                float rate = (ramming ? 0.25F : charging ? 0.075F : 0.03F) * 3.0F / Math.max(1.0F, hard);
                float prog = breakProgress.getOrDefault(bp, 0.0F) + rate;
                if (this.tickCount % 7 == 0) {                                // 몸통 박치기 소리·파편
                    boolean metal = st.getSoundType().equals(net.minecraft.world.level.block.SoundType.METAL);
                    this.playSound(metal ? SoundEvents.ZOMBIE_ATTACK_IRON_DOOR : SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.2F, 0.6F);
                    sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, st),
                            bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.1);
                }
                if (prog >= 1.0F) {
                    sl.destroyBlockProgress(this.getId() * 31 + bp.hashCode(), bp, -1);
                    sl.destroyBlock(bp, true, this);
                    this.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.5F, 0.6F);
                    sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, st),
                            bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, 40, 0.4, 0.6, 0.4, 0.25);
                    breakProgress.remove(bp);
                } else {
                    breakProgress.put(bp, prog);
                    sl.destroyBlockProgress(this.getId() * 31 + bp.hashCode(), bp, (int) (prog * 10.0F));
                }
            }
        }
        // 더 이상 밀고 있지 않은 문은 금이 서서히 사라짐
        java.util.Iterator<java.util.Map.Entry<BlockPos, Float>> it = breakProgress.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            if (touched.contains(en.getKey())) continue;
            float v = en.getValue() - 0.01F;
            if (v <= 0 || !isDoorLike(sl.getBlockState(en.getKey()))) {
                sl.destroyBlockProgress(this.getId() * 31 + en.getKey().hashCode(), en.getKey(), -1);
                it.remove();
            } else en.setValue(v);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COMBO_START, -1000);
        builder.define(MOVE, MOVE_COMBO);
        builder.define(ATTACK_KIND, 0);
        builder.define(GUARD, false);
    }

    public int getMove() {
        return this.entityData.get(MOVE);
    }

    private int moveLength() {
        int m = getMove();
        return m >= 0 && m < MOVE_LEN.length ? MOVE_LEN[m] : COMBO_END;
    }

    /** 일반 근접 종류: 0 두 팔 내려찍기, 1 오른팔 후려치기, 2 꼬리 찌르기 */
    public int getAttackKind() {
        return this.entityData.get(ATTACK_KIND);
    }

    /** 특수 공격이 시작된 뒤 지난 틱 (모델 애니메이션용). 특수 공격 중이 아니면 -1 */
    public float getComboTime(float partialTick) {
        float t = this.tickCount + partialTick - this.entityData.get(COMBO_START);
        return (t < 0.0F || t >= moveLength()) ? -1.0F : t;
    }

    public boolean inCombo() {
        return getComboTime(0.0F) >= 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            guardAnimO = guardAnim;
            guardAnim += ((this.entityData.get(GUARD) && !inCombo() ? 1.0F : 0.0F) - guardAnim) * 0.2F;
        }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (!flights.isEmpty()) tickFlights(sl);
        if (guardTicks > 0 && --guardTicks == 0) this.entityData.set(GUARD, false);
        LivingEntity t = this.getTarget();
        int c = this.tickCount - this.entityData.get(COMBO_START);
        if (!this.swinging && getAttackKind() != nextKind) this.entityData.set(ATTACK_KIND, nextKind);
        if (c >= 0 && c < moveLength() && getMove() != MOVE_COMBO) {
            this.getNavigation().stop();
            switch (getMove()) {
                case MOVE_THROW -> throwTick(sl, t, c);
                case MOVE_SWEEP -> sweepTick(sl, c);
                case MOVE_BARRAGE -> barrageTick(sl, t, c);
                case MOVE_BURROW -> burrowTick(sl, t, c);
                case MOVE_ROAR -> roarTick(sl, t, c);
                case MOVE_ROCK -> rockTick(sl, t, c);
                case MELEE_SLAM, MELEE_SWIPE, MELEE_JAB, MELEE_HAYMAKER -> meleeTick(sl, t, c, getMove());
                case MOVE_STAGGER -> staggerTick(sl, c);
                case MOVE_CHARGE -> chargeTick(sl, t, c);
                default -> { }
            }
            return;
        }
        if (c >= 0 && c < COMBO_END) {
            this.getNavigation().stop();
            if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (c == HOOK_HIT) hook(sl, t);
            else if (c == 18 && !hooked) this.entityData.set(COMBO_START, this.tickCount - COMBO_END);     // 빗나가면 연계 끝
            else if (c == SLAM_HIT) slam(sl);
            else if (c == SKEWER_HIT) skewer(sl, t);
            return;
        }
        if (roarCooldown > 0) roarCooldown--;
        boolean rage = this.getHealth() < this.getMaxHealth() * 0.35F;
        double sprint = (t != null && this.distanceTo(t) > 8.0 ? 0.55 : 0.0) + (rage ? 0.15 : 0.0);
        var speed = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            if (sprint > 0) speed.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPRINT_ID, sprint,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            else speed.removeModifier(SPRINT_ID);
        }
        if (t != null && sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
            smashDoors(sl, sprint >= 0.5);
        }
        // 돌진 중 부술 수 없는 것에 정면충돌 → 휘청
        if (staggerCooldown > 0) staggerCooldown--;
        chargeTicks = (sprint >= 0.5 && t != null) ? chargeTicks + 1 : 0;
        if (chargeTicks > 12 && this.horizontalCollision && lastSpeed > 0.12 && staggerCooldown <= 0 && hitWall(sl)) {
            Vec3 back = Vec3.directionFromRotation(0.0F, this.getYRot()).scale(-0.45);
            this.setDeltaMovement(back.x, 0.25, back.z);
            this.hurtMarked = true;
            chargeTicks = 0; staggerCooldown = 100;
            startMove(MOVE_STAGGER);
            lastSpeed = 0.0;
            return;
        }
        lastSpeed = this.getDeltaMovement().horizontalDistance();
        if (t != null && t != lastSeenTarget && roarCooldown <= 0 && t.isAlive()) {        // 새 상대 발견: 포효
            lastSeenTarget = t;
            roarCooldown = 600;
            startMove(MOVE_ROAR);
            return;
        }
        if (comboCooldown > 0) { comboCooldown -= rage ? 2 : 1; return; }
        if (t != null && t.isAlive() && !this.hasLineOfSight(t)) {
            // 벽 너머의 상대를 감지: 부술 수 있는 벽이면 그대로 돌진해 뚫고 들어감
            double d = this.distanceTo(t);
            // 못 부수는 벽(철 이상·몹 파괴 꺼짐)이어도 가끔은 분을 못 이겨 그대로 들이받음 → 부딪혀 휘청 (기본 25%)
            boolean wall = wallBetween(sl, t);
            boolean go = breakableWallBetween(sl, t) || (wall && this.random.nextFloat() < com.example.encroach.EncroachConfig.GOLEM_BLIND_CHARGE_CHANCE.get());
            if (d >= 3.0 && d <= 24.0 && go) {
                startMove(MOVE_CHARGE);
                this.lastMove = MOVE_CHARGE;
                this.comboCooldown = 50 + this.random.nextInt(30);
                this.playSound(SoundEvents.WARDEN_SNIFF, 1.5F, 0.6F);
                return;
            }
            if (wall && d >= 3.0 && d <= 24.0) this.comboCooldown = 40;              // 이번엔 참음: 2초 뒤 다시 고민
        }
        if (t != null && t.isAlive() && this.hasLineOfSight(t)) {
            int pick = chooseMove(sl, t);
            if (pick >= 0) {
                startMove(pick);
                this.lastMove = pick;
                this.comboCooldown = pick == MOVE_CHARGE ? 50 + this.random.nextInt(40) : 100 + this.random.nextInt(60);
                this.playSound(SoundEvents.SLIME_SQUISH, 1.5F, 0.35F);
                if (pick != MOVE_SWEEP && pick != MOVE_ROCK && pick != MOVE_CHARGE) this.playSound(SoundEvents.WARDEN_ROAR, 0.6F, 1.3F + this.random.nextFloat() * 0.3F);
            }
        }
    }

    /**
     * 돌진(주력 공격).
     *  0~14  겨누기: 몸을 낮추고 발로 땅을 긁으며 상대를 노려봄. 14틱에 방향을 고정
     *  15~50 질주: 머리를 숙이고 거의 일직선으로 들이받음(아주 조금만 방향을 틂). 길목의 생물은 크게 튕겨 나감,
     *        문은 거의 바로 부숨, 부술 수 없는 벽에 박으면 휘청
     *  50~60 급정거: 흙먼지를 일으키며 미끄러져 멈춤
     */
    private void chargeTick(ServerLevel sl, LivingEntity t, int c) {
        ramming = false;
        if (c <= 14) {
            if (t != null) {
                this.getLookControl().setLookAt(t, 30.0F, 30.0F);
                double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ();
                float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
                this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
            }
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (c == 4 || c == 10) {                                           // 발로 땅 긁기
                BlockState below = sl.getBlockState(this.blockPosition().below());
                if (!below.isAir()) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, below),
                        this.getX(), this.getY() + 0.1, this.getZ(), 14, 0.6, 0.1, 0.6, 0.15);
                this.playSound(SoundEvents.RAVAGER_STEP, 1.4F, 0.5F);
            }
            if (c == 8) this.playSound(SoundEvents.RAVAGER_ROAR, 1.3F, 0.6F);
            if (c == 14) {
                chargeDir = Vec3.directionFromRotation(0.0F, this.getYRot());
                chargeHit.clear();
                this.playSound(SoundEvents.WARDEN_ROAR, 0.9F, 1.4F);
            }
            return;
        }
        if (c <= 50) {
            // 상대 쪽으로 아주 조금씩만 꺾음(옆으로 피하면 지나쳐 감)
            if (t != null && c < 42) {
                Vec3 want = new Vec3(t.getX() - this.getX(), 0, t.getZ() - this.getZ()).normalize();
                double cross = chargeDir.x * want.z - chargeDir.z * want.x;
                double turn = Math.max(-0.05, Math.min(0.05, cross));
                double cs = Math.cos(turn), sn = Math.sin(turn);
                chargeDir = new Vec3(chargeDir.x * cs - chargeDir.z * sn, 0, chargeDir.x * sn + chargeDir.z * cs).normalize();
            }
            double spd = c < 19 ? 0.25 + (c - 15) * 0.12 : 0.72;                     // 처음 몇 틱은 가속
            int broke = ramThroughWalls(sl);                                     // 벽돌·문 등 철보다 약한 벽은 뚫고 지나감
            if (broke > 0) { spd *= 0.8; wallsBroken += broke; }
            this.setDeltaMovement(chargeDir.x * spd, this.getDeltaMovement().y, chargeDir.z * spd);
            float yaw = (float) (Math.atan2(chargeDir.z, chargeDir.x) * 180.0 / Math.PI) - 90.0F;
            this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
            this.hurtMarked = true;
            ramming = true;
            if (c % 3 == 0) {
                BlockState below = sl.getBlockState(this.blockPosition().below());
                if (!below.isAir()) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, below),
                        this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.5, 0.05, 0.5, 0.1);
                this.playSound(SoundEvents.RAVAGER_STEP, 1.2F, 0.7F);
            }
            // 길목의 생물을 들이받음
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6).move(chargeDir.scale(0.8)),
                    e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && !chargeHit.contains(e.getId()))) {
                chargeHit.add(e.getId());
                e.hurt(this.damageSources().mobAttack(this), 15.0F);
                e.knockback(2.2, -chargeDir.x, -chargeDir.z);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.55, 0));
                e.hurtMarked = true;
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.6F, 0.5F);
                this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.6F, 0.6F);
                sl.sendParticles(ParticleTypes.EXPLOSION, e.getX(), e.getY() + 1.0, e.getZ(), 1, 0, 0, 0, 0);
                sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, e.getX(), e.getY() + 1.0, e.getZ(), 8, 0.3, 0.4, 0.3, 0.2);
            }
            // 부술 수 없는 벽에 정면충돌 → 휘청
            if (c > 17 && this.horizontalCollision && hitWall(sl) && staggerCooldown <= 0) {
                Vec3 back = chargeDir.scale(-0.45);
                this.setDeltaMovement(back.x, 0.25, back.z);
                staggerCooldown = 100;
                startMove(MOVE_STAGGER);
            }
            return;
        }
        // 급정거
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x * 0.6, v.y, v.z * 0.6);
        this.hurtMarked = true;
        if (c == 51) {
            this.playSound(SoundEvents.ANVIL_LAND, 0.6F, 0.4F);
            BlockState below = sl.getBlockState(this.blockPosition().below());
            if (!below.isAir()) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, below),
                    this.getX(), this.getY() + 0.2, this.getZ(), 30, 0.8, 0.2, 0.8, 0.2);
        }
    }

    private void startMove(int move) {
        this.entityData.set(MOVE, move);
        this.entityData.set(COMBO_START, this.tickCount);
        this.grabbed = null;
        this.hooked = false;
        this.burrowTo = null;
        this.getNavigation().stop();
    }

    /** 포효: 8틱에 터져 나와 46틱까지 길게 이어짐. 14칸 안에서 골렘을 볼 수 있는 상대는 공포에 질림 */
    private void roarTick(ServerLevel sl, LivingEntity t, int c) {
        if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (c == 2) this.playSound(SoundEvents.RAVAGER_STEP, 1.5F, 0.4F);              // 숨을 들이켬
        if (c == 8 && t != null && com.example.encroach.AiConfig.ENABLED.get()) com.example.encroach.ai.AiGroup.leaderCall(this, t);   // Q-014: 포효 → 따르는 무리 전원이 그 대상을 추격
        if (c == 8 || c == 22 || c == 36) {
            this.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, c == 8 ? 0.5F : 0.45F);
            this.playSound(SoundEvents.WARDEN_ROAR, 1.5F, 0.75F);
        }
        if (c >= 8 && c <= 46 && c % 3 == 0) {
            sl.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 2.7, this.getZ(), 4, 0.5, 0.2, 0.5, 0.06);
            sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.5F, 0.05F, 0.08F), 1.2F),
                    this.getX(), this.getY() + 2.5, this.getZ(), 3, 0.4, 0.2, 0.4, 0.0);
        }
        if (c == 10) {                                                                    // 공포
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14.0),
                    e -> e != this && InfectedHumanEntity.isPrey(e) && this.hasLineOfSight(e))) {
                if (this.distanceTo(e) > 14.0) continue;
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 140, 0));
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 160, 1));
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 160, 0));
                e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN, 160, 1));
                if (e instanceof net.minecraft.world.entity.player.Player p)
                    p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.encroach.golem_fear").withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
            }
        }
    }

    private void rockTick(ServerLevel sl, LivingEntity t, int c) {
        if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        Vec3 f = front(1.6);
        if (c == 6 || c == 10 || c == 13) {                                // 땅을 파헤침
            BlockPos below = BlockPos.containing(f.x, this.getY() - 0.5, f.z);
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(below)),
                    f.x, this.getY() + 0.2, f.z, 25, 0.7, 0.2, 0.7, 0.2);
            this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, 0.5F);
        }
        if (c == 14) this.playSound(SoundEvents.STONE_BREAK, 2.0F, 0.5F);   // 바위를 뜯어냄
        if (c == 30) this.playSound(SoundEvents.RAVAGER_ATTACK, 1.5F, 0.5F);  // 힘을 모으는 숨
        if (c == 33) {                                                       // 내딛으며 던짐 (손에서 바위가 떨어지는 순간)
            this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.5F, 0.4F);
            GolemRockEntity rock = new GolemRockEntity(sl, this);
            Vec3 start = this.position().add(0, 2.4, 0).add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(2.2));   // 앞으로 뻗은 손 위치
            rock.setPos(start.x, start.y, start.z);
            Vec3 aim = t != null ? t.position().add(0, t.getBbHeight() * 0.5, 0) : front(12.0);
            Vec3 d = aim.subtract(start);
            double dist = Math.sqrt(d.x * d.x + d.z * d.z);
            double v = 1.25 + dist * 0.025;                                  // 멀수록 조금 세게
            double T = dist / v;
            double vy = (d.y + 0.5 * 0.05 * T * T) / Math.max(1.0, T);
            rock.setDeltaMovement(d.x / Math.max(0.01, dist) * v, vy, d.z / Math.max(0.01, dist) * v);
            sl.addFreshEntity(rock);
        }
    }

    /** 거리·주변 상황에 맞는 특수 공격을 무게를 둬 무작위로 고름 (방금 쓴 건 무게 1/3). 없으면 -1 */
    private int chooseMove(ServerLevel sl, LivingEntity t) {
        double d = this.distanceTo(t);
        int around = sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.5), e -> e != this && InfectedHumanEntity.isPrey(e)).size();
        float[] w = new float[13];
        if (around >= 2 || d < 3.0) w[MOVE_SWEEP] = 3.0F;
        if (com.example.encroach.AiConfig.ENABLED.get() && around >= 3) w[MOVE_SWEEP] *= 3.0F;     // 둘러싸이면 회오리 ×3
        if (d >= 3.0 && d <= 9.0) {
            w[MOVE_COMBO] = 2.0F; w[MOVE_BARRAGE] = 2.0F;
            if (findHorde(sl) != null) w[MOVE_THROW] = 3.0F;
            if (com.example.encroach.AiConfig.ENABLED.get() && sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8), e -> e != this && e.isAlive() && InfectedHumanEntity.isInfected(e)).size() >= 3)
                w[MOVE_THROW] = Math.max(w[MOVE_THROW], 1.0F) * 3.0F;                         // 주변 8칸 감염체 3마리 이상 → 붙잡아 던지기 ×3
        }
        if (d >= 3.0 && d <= 8.0) w[MOVE_BARRAGE] = Math.max(w[MOVE_BARRAGE], 2.0F);
        if (d >= 6.0 && d <= 16.0) w[MOVE_BURROW] = 2.5F;
        if (d >= 8.0 && d <= 26.0) w[MOVE_ROCK] = d > 14.0 ? 4.0F : 2.0F;
        // 주력 공격: 돌진. 거리가 벌어져 있으면 거의 항상 돌진을 고름(방금 돌진했어도 무게를 덜 깎음)
        if (d >= 4.5 && d <= 28.0) w[MOVE_CHARGE] = d >= 8.0 ? 9.0F : 5.0F;
        if (lastMove >= 0) w[lastMove] /= (lastMove == MOVE_CHARGE ? 1.5F : 3.0F);
        float sum = 0; for (float x : w) sum += x;
        if (sum <= 0) return -1;
        float r = this.random.nextFloat() * sum;
        for (int i = 0; i < w.length; i++) { r -= w[i]; if (r <= 0 && w[i] > 0) return i; }
        return -1;
    }

    private void sweepTick(ServerLevel sl, int c) {
        if (c == 6) this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
        if (c >= 8 && c <= 18 && c % 2 == 0) {
            double a = Math.toRadians(this.yBodyRot) + (c - 8) / 10.0 * Math.PI * 2.0;
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() - Math.sin(a) * 3.5, this.getY() + 1.2, this.getZ() + Math.cos(a) * 3.5, 1, 0, 0, 0, 0);
        }
        if (c == 12) {
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.5, 2.0, 5.5), e -> e != this && InfectedHumanEntity.isPrey(e))) {
                if (this.distanceTo(e) > 6.0) continue;
                if (e.hurt(this.damageSources().mobAttack(this), 8.0F)) {
                    Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    e.setDeltaMovement(away.scale(1.4).add(0.0, 0.45, 0.0));
                    e.hurtMarked = true;
                }
            }
            this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.5F, 0.5F);
        }
    }

    private void barrageTick(ServerLevel sl, LivingEntity t, int c) {
        if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (c != 8 && c != 19 && c != 30) return;                     // 세 번 찌르는 순간
        this.playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.6F + c * 0.01F);
        if (t == null || !t.isAlive() || this.distanceTo(t) > 8.5 || !this.hasLineOfSight(t)) return;
        if (t.hurt(this.damageSources().mobAttack(this), 4.5F)) {
            Vec3 away = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            t.setDeltaMovement(t.getDeltaMovement().add(away.scale(0.35)).add(0.0, 0.15, 0.0));
            t.hurtMarked = true;
            if (c == 30) MyceliumEffect.stack(t);
            sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY(0.6), t.getZ(), 4, 0.25, 0.25, 0.25, 0.1);
            this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 0.7F);
        }
    }

    private void burrowTick(ServerLevel sl, LivingEntity t, int c) {
        if (t != null && c < 10) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (c == 9) {                                                    // 꼬리를 땅에 박아 넣음
            this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 0.5F);
            Vec3 f = front(1.8);
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(BlockPos.containing(f).below())),
                    f.x, this.getY() + 0.1, f.z, 30, 0.6, 0.1, 0.6, 0.15);
            burrowTo = t != null ? t.position() : front(8.0);
        }
        if (burrowTo != null && c > 9 && c < 24) {                       // 땅이 갈라지며 상대 쪽으로 파고듦
            Vec3 from = front(1.8);
            Vec3 p = from.add(burrowTo.subtract(from).scale((c - 9) / 14.0));
            BlockPos below = BlockPos.containing(p.x, this.getY() - 0.5, p.z);
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(below)),
                    p.x, below.getY() + 1.05, p.z, 10, 0.35, 0.05, 0.35, 0.1);
            if (c % 3 == 0) this.level().playSound(null, BlockPos.containing(p), SoundEvents.ROOTED_DIRT_BREAK, this.getSoundSource(), 1.0F, 0.6F);
        }
        if (burrowTo != null && c == 24) {                               // 발밑에서 솟구침
            sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.6F, 0.06F, 0.1F), 2.0F),
                    burrowTo.x, burrowTo.y + 0.5, burrowTo.z, 50, 0.6, 1.2, 0.6, 0.1);
            sl.sendParticles(ParticleTypes.CRIT, burrowTo.x, burrowTo.y + 0.2, burrowTo.z, 25, 0.6, 0.2, 0.6, 0.5);
            this.level().playSound(null, BlockPos.containing(burrowTo), SoundEvents.TRIDENT_HIT, this.getSoundSource(), 1.5F, 0.5F);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(burrowTo, burrowTo).inflate(1.8, 1.5, 1.8),
                    e -> e != this && InfectedHumanEntity.isPrey(e))) {
                if (e.hurt(this.damageSources().mobAttack(this), 9.0F)) {
                    e.setDeltaMovement(e.getDeltaMovement().x * 0.3, 1.05, e.getDeltaMovement().z * 0.3);
                    e.hurtMarked = true;
                    MyceliumEffect.stack(e);
                }
            }
        }
    }

    /** 반경 28칸 안에서 감염체가 가장 많이 몰려 있는 곳 (자기 자신 제외, 2마리 이상 모여야 함) */
    /** Q-030 ① 골렘 16칸 안 감염체가 가장 많이 몰린 곳(3마리 이상, 6칸 묶음의 중심). 없으면 null */
    private Vec3 findHorde(ServerLevel sl) {
        boolean ai = com.example.encroach.AiConfig.ENABLED.get();
        double R = ai ? com.example.encroach.AiConfig.GO_THROW_RANGE.get() : 28.0;
        int min = ai ? com.example.encroach.AiConfig.GO_THROW_HORDE.get() : 2;
        java.util.List<LivingEntity> inf = sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R),
                e -> e != this && e.isAlive() && InfectedHumanEntity.isInfected(e) && e.distanceTo(this) <= R);
        Vec3 best = null; int bestN = min - 1;
        for (LivingEntity a : inf) {
            int n = 0; Vec3 sum = Vec3.ZERO;
            for (LivingEntity b : inf) if (a.distanceToSqr(b) < 36.0) { n++; sum = sum.add(b.position()); }
            if (n > bestN && a.distanceToSqr(this) > 25.0) { bestN = n; best = sum.scale(1.0 / n); }
        }
        return best;
    }
    /** Q-030 ② 무리가 없으면 16칸 안 다른 플레이어 (가장 가까운 사람, 20틱 뒤 위치 예측) */
    private Vec3 findMate(ServerLevel sl, LivingEntity thrown) {
        if (!com.example.encroach.AiConfig.ENABLED.get()) return null;
        double R = com.example.encroach.AiConfig.GO_THROW_RANGE.get();
        net.minecraft.world.entity.player.Player best = null; double bd = R * R;
        for (net.minecraft.world.entity.player.Player p : sl.players()) {
            if (p == thrown || !p.isAlive() || p.isSpectator() || p.isCreative()) continue;
            double d = p.distanceToSqr(this);
            if (d <= bd) { bd = d; best = p; }
        }
        if (best == null) return null;
        Vec3 v = best.getDeltaMovement().multiply(1, 0, 1);
        return best.position().add(v.scale(com.example.encroach.AiConfig.GO_THROW_LEAD.get()));
    }

    // ---- Q-030 사람 충돌 판정: 던져진 사람이 날아가는 동안 다른 플레이어 · NPC 에 닿으면
    private static final class Flight { LivingEntity who; Vec3 dir; int t, hits; final java.util.Set<Integer> hit = new java.util.HashSet<>(); }
    private final java.util.List<Flight> flights = new java.util.ArrayList<>();
    private void tickFlights(ServerLevel sl) {
        for (java.util.Iterator<Flight> it = flights.iterator(); it.hasNext(); ) {
            Flight f = it.next(); f.t++;
            LivingEntity w = f.who;
            if (w == null || !w.isAlive() || w.isRemoved() || f.t > 80 || (f.t > 3 && w.onGround())) { it.remove(); continue; }
            if (f.hits > 0) w.resetFallDistance();                                         // 충돌 피해가 낙하 피해를 대신함
            if (f.hits >= com.example.encroach.AiConfig.GO_HIT_MAX.get()) continue;
            net.minecraft.world.phys.AABB box = w.getBoundingBox().inflate(0.3);
            for (LivingEntity o : sl.getEntitiesOfClass(LivingEntity.class, box, o -> o != w && o != this && o.isAlive()
                    && (o instanceof net.minecraft.world.entity.player.Player || o instanceof com.example.encroach.entity.npc.PmcEntity || o instanceof net.minecraft.world.entity.npc.AbstractVillager)
                    && !InfectedHumanEntity.isInfected(o) && !(o instanceof net.minecraft.world.entity.OwnableEntity))) {
                if (o instanceof net.minecraft.world.entity.player.Player p && (p.isSpectator() || p.isCreative())) continue;
                if (!f.hit.add(o.getId())) continue;
                f.hits++;
                o.hurt(this.damageSources().mobAttack(this), com.example.encroach.AiConfig.GO_HIT_DMG.get().floatValue());   // 맞은 사람: 피해 6 + 넉백 + 1초 넘어짐
                Vec3 kb = f.dir.scale(com.example.encroach.AiConfig.GO_HIT_KB.get());
                o.setDeltaMovement(o.getDeltaMovement().add(kb.x, 0.3, kb.z)); o.hurtMarked = true;
                o.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, com.example.encroach.AiConfig.GO_HIT_DOWN.get(), 2));
                w.hurt(this.damageSources().mobAttack(this), com.example.encroach.AiConfig.GO_THROWN_DMG.get().floatValue());   // 던져진 사람: 피해 4 (낙하 피해 없음)
                w.resetFallDistance();
                Vec3 v = w.getDeltaMovement();
                if (f.hits >= com.example.encroach.AiConfig.GO_HIT_MAX.get()) w.setDeltaMovement(0, Math.min(0, v.y), 0);   // 마지막 충돌: 그 자리에서 멈춰 떨어짐
                else w.setDeltaMovement(v.x * com.example.encroach.AiConfig.GO_HIT_SLOW.get(), v.y, v.z * com.example.encroach.AiConfig.GO_HIT_SLOW.get());   // 첫 충돌 뒤 ×0.5 로 계속
                w.hurtMarked = true;
                sl.playSound(null, o.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.5F);
                sl.playSound(null, o.blockPosition(), SoundEvents.GENERIC_BIG_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 0.6F);
                sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.5F, 0.03F, 0.06F), 1.4F), o.getX(), o.getY(1.0 / 2), o.getZ(), 16, 0.3, 0.3, 0.3, 0.05);
                sl.sendParticles(ParticleTypes.POOF, o.getX(), o.getY(1.0 / 2), o.getZ(), 8, 0.3, 0.3, 0.3, 0.05);
                if (f.hits >= com.example.encroach.AiConfig.GO_HIT_MAX.get()) break;
            }
        }
    }

    private Vec3 holdPoint() {
        return front(0.8).add(0.0, 4.6, 0.0);              // 머리 위로 높이 들어 올린 자리
    }

    private void throwTick(ServerLevel sl, LivingEntity t, int c) {
        if (t != null && grabbed == null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (c == GRAB_HIT) {
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
            if (t != null && t.isAlive() && this.distanceTo(t) <= RANGE_MAX + 1.0 && this.hasLineOfSight(t)
                    && t.hurt(this.damageSources().mobAttack(this), 4.0F)) {
                grabbed = t;
                this.playSound(SoundEvents.SLIME_SQUISH, 1.5F, 0.4F);
            } else {
                this.entityData.set(COMBO_START, this.tickCount - THROW_END);      // 빗나감: 끝
                return;
            }
        }
        if (grabbed == null) return;
        if (!grabbed.isAlive() || grabbed.isRemoved()) { grabbed = null; return; }
        if (c > GRAB_HIT && c < THROW_AT) {
            Vec3 hold = holdPoint();                                    // 꼬리 끝 쪽으로 끌어당겨 공중에 붙잡아 둠
            Vec3 v = hold.subtract(grabbed.position()).scale(0.45);
            grabbed.setDeltaMovement(v);
            grabbed.hurtMarked = true;
            grabbed.resetFallDistance();
            if (c % 8 == 0) grabbed.hurt(this.damageSources().mobAttack(this), 1.5F);   // 꼬리가 조여 옴
            if (c % 6 == 0) sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, grabbed.getX(), grabbed.getY(0.5), grabbed.getZ(), 2, 0.2, 0.2, 0.2, 0.05);
        }
        if (c == THROW_AT) {
            Vec3 horde = findHorde(sl);
            Vec3 from = grabbed.position();
            Vec3 mate = horde == null ? findMate(sl, grabbed) : null;                       // Q-030: ① 무리 → ② 다른 플레이어 → ③ 멀리
            Vec3 to = horde != null ? horde : mate != null ? mate : from.add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(14.0));
            Vec3 d = to.subtract(from);
            double dist = Math.sqrt(d.x * d.x + d.z * d.z);
            double T = Math.max(12.0, Math.min(34.0, dist * 1.25));          // 공중에 떠 있는 시간 (틱)
            double drag = 0.91;                                               // 공중에서 수평 속도가 매 틱 줄어드는 만큼 보정
            double h = dist * (1 - drag) / (1 - Math.pow(drag, T));
            double vy = (d.y + 0.08 * T * T / 2.0) / T * 1.1;
            Vec3 hv = dist > 0.01 ? new Vec3(d.x / dist, 0, d.z / dist).scale(h) : Vec3.ZERO;
            grabbed.setDeltaMovement(hv.x, Math.min(1.6, vy), hv.z);
            grabbed.hurtMarked = true;
            if (com.example.encroach.AiConfig.ENABLED.get()) { Flight f = new Flight(); f.who = grabbed; f.dir = dist > 0.01 ? new Vec3(d.x / dist, 0, d.z / dist) : Vec3.ZERO; flights.add(f); }
            this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.5F, 0.5F);
            this.playSound(SoundEvents.WARDEN_ROAR, 0.5F, 1.6F);
            if (horde != null) {                                              // 떨어질 곳의 감염체들이 그 상대를 노림
                LivingEntity thrown = grabbed;
                for (LivingEntity e : sl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(to, to).inflate(10.0),
                        e -> e != this && InfectedHumanEntity.isInfected(e))) {
                    ((net.minecraft.world.entity.Mob) e).setTarget(thrown);
                }
            }
            grabbed = null;
        }
    }

    private Vec3 front(double dist) {
        Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
        return this.position().add(look.scale(dist));
    }

    private void hook(ServerLevel sl, LivingEntity t) {
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
        if (t == null || !t.isAlive() || this.distanceTo(t) > RANGE_MAX + 1.0 || !this.hasLineOfSight(t)) return;
        if (!t.hurt(this.damageSources().mobAttack(this), 6.0F)) return;
        hooked = true;
        Vec3 dest = front(2.0);
        Vec3 pull = dest.subtract(t.position());
        double len = Math.max(1.0, pull.length());
        t.setDeltaMovement(pull.scale(Math.min(1.4, 0.35 * len) / len).add(0.0, 0.42, 0.0));   // 골렘 앞까지 끌어옴
        t.hurtMarked = true;
        sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY(0.6), t.getZ(), 6, 0.3, 0.3, 0.3, 0.1);
        this.playSound(SoundEvents.TRIDENT_HIT, 1.2F, 0.6F);
    }

    private void slam(ServerLevel sl) {
        Vec3 p = front(2.2);
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.5F, 0.5F);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.7F);
        sl.sendParticles(ParticleTypes.EXPLOSION, p.x, this.getY() + 0.2, p.z, 3, 0.8, 0.1, 0.8, 0.0);
        sl.sendParticles(ParticleTypes.CRIT, p.x, this.getY() + 0.3, p.z, 30, 1.2, 0.2, 1.2, 0.4);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(2.6, 1.5, 2.6),
                e -> e != this && InfectedHumanEntity.isPrey(e))) {
            if (e.hurt(this.damageSources().mobAttack(this), 10.0F)) {
                e.setDeltaMovement(e.getDeltaMovement().x * 0.2, 0.85, e.getDeltaMovement().z * 0.2);   // 공중으로 띄움
                e.hurtMarked = true;
            }
        }
    }

    private void skewer(ServerLevel sl, LivingEntity t) {
        this.playSound(SoundEvents.TRIDENT_THROW.value(), 1.5F, 0.5F);
        if (t == null || !t.isAlive() || this.distanceTo(t) > 6.5) return;
        if (t.hurt(this.damageSources().mobAttack(this), 9.0F)) {
            Vec3 away = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            t.setDeltaMovement(away.scale(1.7).add(0.0, 0.5, 0.0));        // 멀리 날려 보냄
            t.hurtMarked = true;
            MyceliumEffect.stack(t); MyceliumEffect.stack(t);
            sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY(0.6), t.getZ(), 12, 0.4, 0.4, 0.4, 0.2);
            this.playSound(SoundEvents.TRIDENT_HIT, 1.5F, 0.4F);
        }
    }

    /** 근접 공격은 바로 때리지 않고 묵직한 동작을 시작함 — 실제 타격은 동작의 타격 순간(meleeTick) */
    @Override
    public boolean doHurtTarget(Entity target) {
        if (inCombo()) return false;
        int kind = nextKind;
        int r = this.random.nextInt(4);
        nextKind = r == kind ? (kind + 1 + this.random.nextInt(3)) % 4 : r;
        this.entityData.set(ATTACK_KIND, kind);
        startMove(MELEE_SLAM + kind);
        return false;
    }

    private static final int[] MELEE_HIT = {15, 13, 11, 18};

    private void meleeTick(ServerLevel sl, LivingEntity t, int c, int move) {
        int k = move - MELEE_SLAM;
        if (t != null && c < MELEE_HIT[k]) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (c == MELEE_HIT[k] - 4) this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 0.8F, 0.4F);      // 휘두르는 소리
        if (c != MELEE_HIT[k]) return;
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 fw = Vec3.directionFromRotation(0.0F, this.getYRot());
        if (k == 0) {                                                       // 두 팔 내려찍기: 앞쪽 땅을 내려쳐 주변을 띄움
            Vec3 p = front(2.0);
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(BlockPos.containing(p.x, this.getY() - 0.5, p.z))),
                    p.x, this.getY() + 0.1, p.z, 40, 1.0, 0.1, 1.0, 0.25);
            sl.sendParticles(ParticleTypes.EXPLOSION, p.x, this.getY() + 0.2, p.z, 1, 0, 0, 0, 0);
            this.playSound(SoundEvents.ANVIL_LAND, 1.2F, 0.4F);
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 0.8F);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(2.4, 1.5, 2.4),
                    e -> e != this && InfectedHumanEntity.isPrey(e))) {
                if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                    e.setDeltaMovement(e.getDeltaMovement().x * 0.3, 0.75, e.getDeltaMovement().z * 0.3);
                    e.hurtMarked = true;
                }
            }
            return;
        }
        double reach = k == 2 ? 5.0 : 4.2;
        if (t == null || !t.isAlive() || this.distanceTo(t) > reach || !this.hasLineOfSight(t)) {
            this.playSound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.2F, 0.5F);
            return;
        }
        if (k == 1) {                                                       // 오른팔 후려치기: 옆으로 크게 날림
            if (t.hurt(this.damageSources().mobAttack(this), dmg - 1.0F)) {
                Vec3 side = Vec3.directionFromRotation(0.0F, this.getYRot() - 90.0F);
                t.setDeltaMovement(side.x * 1.5, 0.4, side.z * 1.5);
            }
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F, 0.4F);
        } else if (k == 2) {                                                // 꼬리 찌르기: 감염
            if (t.hurt(this.damageSources().mobAttack(this), dmg - 3.0F)) MyceliumEffect.stack(t);
            this.playSound(SoundEvents.TRIDENT_HIT, 1.2F, 0.5F);
        } else {                                                            // 헤이메이커: 정면으로 멀리 날려 버림
            if (t.hurt(this.damageSources().mobAttack(this), dmg + 4.0F)) t.setDeltaMovement(fw.x * 2.4, 0.6, fw.z * 2.4);
            this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.5F, 0.4F);
            this.playSound(SoundEvents.ANVIL_LAND, 0.8F, 0.5F);
        }
        t.hurtMarked = true;
        sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY(0.6), t.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
    }

    @Override
    protected boolean shouldDropHeadCrawler() {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.IRON_GOLEM_REPAIR; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 0.8F); }
    @Override public float getVoicePitch() { return 0.6F; }
}

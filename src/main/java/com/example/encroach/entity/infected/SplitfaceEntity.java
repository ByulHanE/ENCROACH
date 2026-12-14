package com.example.encroach.entity.infected;

import net.minecraft.world.phys.Vec3;

import com.example.encroach.entity.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * 갈라진 감염체: 얼굴이 세로로 갈라져 여러 개의 붉은 눈이 돋아난 감염체. 머리와 어깨에서 촉수가 자람.
 * 감염 인간보다 조금 빠르고 단단하며 세게 때림.
 * 공격이 세 가지로 번갈아 나옴:
 *   0 낫 내려찍기 (기본)
 *   1 낫 옆으로 휘두르기 (상대를 옆으로 밀쳐냄)
 *   2 물어뜯기 (얼굴을 쩍 벌려 달려들어 물고, 체력을 조금 회복)
 */
public class SplitfaceEntity extends InfectedHumanEntity {
    public static final int SLAM = 0, SWEEP = 1, BITE = 2;
    private static final EntityDataAccessor<Integer> ATTACK_KIND =
            SynchedEntityData.defineId(SplitfaceEntity.class, EntityDataSerializers.INT);
    /** 다음 공격 종류. 휘두르는 모션이 끝난 뒤에 바꿔야 모션이 중간에 바뀌지 않음 */
    private int nextKind = SLAM;

    public SplitfaceEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ARMOR, 3.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_KIND, SLAM);
    }

    /** 이 몹의 머리는 '갈라진 머리 기생체'로 떨어져 나옴 */
    @Override
    protected EntityType<? extends HeadCrawlerEntity> headCrawlerType() {
        return ModEntities.SPLIT_HEAD.get();
    }

    public int getAttackKind() {
        return this.entityData.get(ATTACK_KIND);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !this.swinging && getAttackKind() != nextKind) {
            this.entityData.set(ATTACK_KIND, nextKind);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        int kind = getAttackKind();
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            if (kind == SWEEP) {
                double dx = this.getX() - living.getX(), dz = this.getZ() - living.getZ();
                living.knockback(0.7, dx + (this.random.nextDouble() - 0.5), dz + (this.random.nextDouble() - 0.5));
            } else if (kind == BITE) {
                this.heal(2.0F);
                this.playSound(SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, 1.0F, 0.5F);
            }
        }
        nextKind = com.example.encroach.AiConfig.ENABLED.get() ? pickNext(kind) : legacyPick(kind);
        return hit;
    }

    /** 예전 고르기: 같은 공격이 연달아 나오지 않게 (물어뜯기는 조금 드물게) */
    private int legacyPick(int kind) {
        int r = this.random.nextInt(10);
        int pick = r < 4 ? SLAM : r < 7 ? SWEEP : BITE;
        if (pick == kind) pick = (kind + 1 + this.random.nextInt(2)) % 3;
        return pick;
    }

    /** 2단계 AI 상세 (2-4 F): 기본 1 · 옆 휘두르기 ×2 (대상이 정면 30° 밖 · 둘러싸였을 때) · 물어뜯기 ×2 (자기 체력 60% 이하) · 방금 쓴 것 ×0.3 */
    private int pickNext(int last) {
        LivingEntity t = this.getTarget();
        double[] w = {1, 1, 1};
        if (t != null) {
            Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1);
            float yr = this.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD;
            Vec3 look = new Vec3(-net.minecraft.util.Mth.sin(yr), 0, net.minecraft.util.Mth.cos(yr));
            boolean side = to.lengthSqr() > 1e-4 && look.dot(to.normalize()) < Math.cos(Math.toRadians(com.example.encroach.AiConfig.S_SWEEP_ANGLE.get()));
            boolean surrounded = this.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, t.getBoundingBox().inflate(3),
                    x -> x != this && x.isAlive() && InfectedHumanEntity.isInfected(x) && x.getTarget() == t).size() >= 2;
            if (side || surrounded) w[SWEEP] *= com.example.encroach.AiConfig.S_SWEEP_MUL.get();
        }
        if (this.getHealth() <= this.getMaxHealth() * com.example.encroach.AiConfig.S_BITE_HP.get()) w[BITE] *= com.example.encroach.AiConfig.S_BITE_MUL.get();
        w[last] *= com.example.encroach.AiConfig.S_RECENT.get();
        double sum = w[0] + w[1] + w[2], r = this.random.nextDouble() * sum;
        return r < w[0] ? SLAM : r < w[0] + w[1] ? SWEEP : BITE;
    }

    /** 2단계: 낫 내려찍기 시작 1.8칸 */
    @Override protected double meleeStart() { return com.example.encroach.AiConfig.S_START.get(); }

    /** 갭 클로저: 물러나는 대상이 2~3.5칸으로 멀어지면 0.5초 동안 ×1.4 로 한 걸음 크게 내디딤 (Q-017 유지) */
    private static final net.minecraft.resources.ResourceLocation BURST = com.example.encroach.EncroachMod.id("splitface_gap_close");
    private double prevDist = -1;
    private int burstT, burstCd;

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !com.example.encroach.AiConfig.ENABLED.get()) return;
        var sp = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (sp == null) return;
        if (burstCd > 0) burstCd--;
        if (burstT > 0 && --burstT == 0) sp.removeModifier(BURST);
        LivingEntity t = this.getTarget();
        if (t == null) { prevDist = -1; return; }
        double d = this.distanceTo(t);
        if (burstT == 0 && burstCd == 0 && prevDist >= 0 && d > prevDist + 0.02
                && d >= com.example.encroach.AiConfig.S_BURST_MIN.get() && d <= com.example.encroach.AiConfig.S_BURST_MAX.get()) {
            burstT = com.example.encroach.AiConfig.S_BURST_TICKS.get(); burstCd = com.example.encroach.AiConfig.S_BURST_CD.get();
            sp.removeModifier(BURST);
            sp.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(BURST, com.example.encroach.AiConfig.S_BURST_MUL.get() - 1,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        prevDist = d;
    }
}

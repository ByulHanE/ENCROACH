package com.example.encroach.entity.infected;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

import com.example.encroach.entity.infected.ai.LeapAndHoldGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * 머리 없는 감염체: 귀가 없어 총소리를 듣지 못함(hears_gunfire 태그에 없음), 눈도 없어 멀리 못 봄(추적 거리 10).
 * 대신 가까이 오면 웅크렸다가 튀어 올라 덮치고, 붙잡고 놓지 않음 (LeapAndHoldGoal).
 */
public class HeadlessEntity extends InfectedHumanEntity {
    /** 덮치기 단계: 0 평소, 1 웅크림, 2 공중, 3 붙잡음, 4 넘어짐, 5 일어남 (모델 애니메이션용으로 동기화) */
    private static final EntityDataAccessor<Integer> POUNCE = SynchedEntityData.defineId(HeadlessEntity.class, EntityDataSerializers.INT);
    LeapAndHoldGoal holdGoal;
    // 클라이언트: 각 자세(0~1)를 몇 틱에 걸쳐 부드럽게 바꿈
    private float crouch, crouchO, air, airO, hold, holdO, fall, fallO;

    public HeadlessEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.FOLLOW_RANGE, 10.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(POUNCE, 0);
    }

    public void setPounce(int phase) { this.entityData.set(POUNCE, phase); }
    public int getPounce() { return this.entityData.get(POUNCE); }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.holdGoal = new LeapAndHoldGoal(this);
        this.goalSelector.addGoal(1, this.holdGoal);
        if (com.example.encroach.AiConfig.ENABLED.get())                                       // 2단계: 시야 없음 — 보고 고르는 대상 목표를 빼고 '들린' 대상만 (MobAi)
            this.targetSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof NearestAttackableTargetGoal<?>);
    }

    /** 2단계: 덮쳐 붙잡기 한 가지 — 근접 할퀴기는 쓰지 않음 */
    @Override protected double meleeStart() { return 0.0; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            int p = getPounce();
            crouchO = crouch; airO = air; holdO = hold; fallO = fall;
            crouch += ((p == 1 ? 1F : 0F) - crouch) * 0.35F;
            air += ((p == 2 ? 1F : 0F) - air) * 0.45F;
            hold += ((p == 3 ? 1F : 0F) - hold) * 0.3F;
            if (p == 4) fall += (1F - fall) * 0.4F;                 // 고꾸라짐: 빠르게
            else if (p == 5) fall = Math.max(0F, fall - 0.025F);    // 일어남: 2초에 걸쳐 천천히
            else fall += (0F - fall) * 0.3F;
        }
    }

    private static float lerp(float pt, float o, float v) { return Mth.lerp(Mth.clamp(pt, 0F, 1F), o, v); }
    public float getCrouch(float pt) { return lerp(pt, crouchO, crouch); }
    public float getAir(float pt) { return lerp(pt, airO, air); }
    public float getHold(float pt) { return lerp(pt, holdO, hold); }
    public float getFall(float pt) { return lerp(pt, fallO, fall); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && holdGoal != null) holdGoal.onHolderDamaged(amount);
        return hurt;
    }

    @Override
    protected boolean shouldDropHeadCrawler() {
        return false;   // 머리가 없음
    }
}

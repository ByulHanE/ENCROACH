package com.example.encroach.entity.infected.land;

import com.example.encroach.BossConfig;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

/**
 * 가시털 유충 — 그라프비트니르이 쏜 털이 땅에 떨어져 깨어난 작은 기생충 (보스의 축소판: 털 돋은 마디 몸, 한쪽으로 몰린 눈, 뾰족 주둥이).
 *  고개를 젖혔다(0.3초) 튀어 물기 (모델에서 잰 턱 끝: 앞 0.5칸). 일정 시간이 지나면 말라 죽음. 드롭 없음.
 */
public class BristleLarvaEntity extends LandInfected {
    private int life;

    public BristleLarvaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 1;
        stats(BossConfig.LARVA_HEALTH.get(), BossConfig.LARVA_DAMAGE.get(), BossConfig.LARVA_SPEED.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override protected double strikeStart() { return 1.1; }
    @Override protected int strikeWindup() { return 8; }
    @Override protected int strikeRecover() { return 6; }
    @Override protected int strikeCooldown() { return 16; }
    @Override protected void beginStrike(LivingEntity t) { pulse(0); }
    @Override
    protected void strikeImpact(LivingEntity t) {
        if (t != null && t.isAlive() && t.getBoundingBox().inflate(0.5).contains(local(0.55, 0.15, 0))) this.doHurtTarget(t);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        int max = BossConfig.LARVA_LIFE.get();
        if (!this.level().isClientSide && max > 0 && ++life > max && this.isAlive()) this.hurt(this.damageSources().starve(), 100.0F);
    }

    @Override protected int deathTicks() { return 20; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SILVERFISH_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SILVERFISH_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SILVERFISH_DEATH; }
    @Override protected void playStepSound(BlockPos p, BlockState s) { this.playSound(SoundEvents.SILVERFISH_STEP, 0.15F, 1.3F); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.7F; }
}

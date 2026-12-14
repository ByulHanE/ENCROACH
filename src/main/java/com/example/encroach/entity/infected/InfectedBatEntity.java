package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 감염 박쥐: 동굴과 밤하늘을 떼 지어 날아다니는 작은 감염체. 약하지만 '정찰병' 역할.
 *  - 처음 사냥감을 발견하면 공중에 멈춰 전용 비명을 지름 (10초에 한 번): 붉은 음파가 네 겹으로 번져 나가고,
 *    주변(48칸) 감염체들이 그 사냥감에게 몰려오며, 14칸 안 플레이어는 잠깐 시야가 어두워짐
 *  - 날렵함: 빠르게 날고, 쉴 새 없이 파닥이며 흔들리고, 맞으면 옆으로 홱 피함
 *  - 공격은 치고 빠지기: 갈지자로 파고들어 물고 → 위로 튀어 올라 빠졌다가 → 다시 덤벼듦
 *  - 물리면 확률적으로 균사 침투
 */
public class InfectedBatEntity extends FlyingInfected {
    private static boolean alerting;            // 비명이 비명을 부르는 연쇄를 막음
    /** 비명을 듣고 몰려오는 감염체 범위 (칸) */
    public static final double ALERT_RANGE = 48.0;
    private int screechCooldown, dodgeCooldown, waveTicks, fuseScan, fusing;
    /** 비명자로 합쳐지는 데 필요한 박쥐 수 / 잠식 단계 */
    public static final int FUSE_COUNT = 4, FUSE_MIN_PHASE = 4;
    private float scream, screamO, bite, biteO;
    private float bank, bankO;

    public InfectedBatEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.FLYING_SPEED, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new HitAndRunGoal(this));
        this.goalSelector.addGoal(5, new WanderGoal(this, 1.3, 6, 3, 6, 3));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    @Override
    public void tick() {
        super.tick();
        if (screechCooldown > 0) screechCooldown--;
        if (dodgeCooldown > 0) dodgeCooldown--;
        if (waveTicks > 0 && this.level() instanceof ServerLevel sl) {      // 음파가 네 겹으로 번져 나감
            int k = 24 - waveTicks;
            if (k % 5 == 0) wave(sl, 1.2 + k * 0.55);
            waveTicks--;
            this.getNavigation().stop();                                   // 비명 지르는 동안 공중에 멈춤
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        }
        if (this.level().isClientSide) {                                   // 선회할 때 몸을 기울임 (모델용)
            screamO = scream; biteO = bite;
            scream = Math.max(0.0F, scream - 0.035F);
            bite = Math.max(0.0F, bite - 0.12F);
            bankO = bank;
            float turn = net.minecraft.util.Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
            bank += (net.minecraft.util.Mth.clamp(turn * 0.03F, -0.5F, 0.5F) - bank) * 0.12F;   // 부드럽게 (홱홱 뒤집히지 않게)
        } else if (this.getTarget() == null && (fusing > 0 || ++fuseScan >= 40)) {   // 박쥐 떼가 한데 엉겨 비명자가 됨
            fuseScan = 0;
            tickFuse((ServerLevel) this.level());
        }
        if (!this.level().isClientSide && fusing <= 0 && !this.isAggressive() && this.random.nextInt(6) == 0) {   // 박쥐처럼 쉬지 않고 파닥이며 흔들림
            this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextDouble() - 0.5) * 0.12,
                    (this.random.nextDouble() - 0.45) * 0.1, (this.random.nextDouble() - 0.5) * 0.12));
        }
        if (this.level().isClientSide && this.random.nextInt(10) == 0) {
            this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(0.4), this.getY() + 0.2, this.getRandomZ(0.4), 0, 0, 0);
        }
    }

    /** 사냥감을 처음 찾으면 비명 → 주변 감염체가 그쪽으로 몰려옴 */
    @Override
    public void setTarget(LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != null && old == null && !alerting && screechCooldown <= 0 && this.level() instanceof ServerLevel sl
                && this.distanceToSqr(target) < 20.0 * 20.0 && this.hasLineOfSight(target)) {   // 직접 보고 있을 때만 (벽 너머·동굴 속에선 안 지름)
            screech(sl, target);
        }
    }

    /** 비명: 전용 소리 + 붉은 음파가 둥글게 번져 나감(몇 겹) + 주변 감염체 호출 + 가까운 플레이어 시야가 잠깐 어두워짐 */
    private void screech(ServerLevel sl, LivingEntity target) {
        screechCooldown = 200;
        waveTicks = 24;
        this.playSound(com.example.encroach.sound.ModSounds.BAT_SCREECH.get(), 1.6F, 0.9F + this.random.nextFloat() * 0.2F);   // 약 25칸까지 들림
        sl.broadcastEntityEvent(this, (byte) 61);
        Vec3 mouth = this.position().add(this.getLookAngle().scale(0.4)).add(0, 0.35, 0);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, mouth.x, mouth.y, mouth.z, 1, 0, 0, 0, 0);
        for (net.minecraft.world.entity.player.Player p : sl.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, this.getBoundingBox().inflate(14.0))) {
            if (!p.isCreative() && !p.isSpectator() && this.hasLineOfSight(p)) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 60, 0, false, false));
        }
        alerting = true;
        try {
            for (Mob m : sl.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(ALERT_RANGE),
                    e -> e != this && InfectedHumanEntity.isInfected(e) && e.getTarget() == null)) {
                double follow = m.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
                if (m.distanceToSqr(target) < follow * follow) m.setTarget(target);
                else m.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), 1.2);   // 멀리 있는 녀석은 일단 그쪽으로 달려옴
            }
        } finally {
            alerting = false;
        }
    }

    /**
     * 비명자 합체: 잠식 4단계 이상, 사냥 중이 아닐 때 주변(12칸)에 박쥐가 4마리 이상이면 가끔(검사마다 6%) 서로 몰려들기 시작.
     * 몰려든 4마리가 반경 1.5칸 안에 모이면 (번호가 가장 작은 박쥐가) 땅 위에 비명자를 만들고 4마리는 사라짐.
     */
    private void tickFuse(ServerLevel sl) {
        java.util.List<InfectedBatEntity> near = sl.getEntitiesOfClass(InfectedBatEntity.class, this.getBoundingBox().inflate(12.0, 6.0, 12.0),
                b -> b.isAlive() && b.getTarget() == null);
        if (near.size() < FUSE_COUNT) { fusing = 0; return; }
        if (fusing <= 0) {
            if (com.example.encroach.core.EncroachData.get(sl.getServer()).phase() < FUSE_MIN_PHASE || this.random.nextFloat() > 0.06F) return;
            for (InfectedBatEntity b : near) b.fusing = 200;                 // 떼 전체가 모이기 시작 (10초 안에 못 모이면 흩어짐)
        }
        fusing--;
        near.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
        java.util.List<InfectedBatEntity> group = near.subList(0, FUSE_COUNT);
        Vec3 c = Vec3.ZERO;
        for (InfectedBatEntity b : group) c = c.add(b.position());
        c = c.scale(1.0 / FUSE_COUNT);
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(c.x, c.y, c.z, 1.0);
        if (this.tickCount % 4 == 0) sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.1, 0.1, 0.1, 0);
        boolean together = true; int minId = Integer.MAX_VALUE;
        for (InfectedBatEntity b : group) { if (b.position().distanceToSqr(c) > 1.5 * 1.5) together = false; minId = Math.min(minId, b.getId()); }
        if (!together || minId != this.getId()) return;
        net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.containing(c);       // 공중에서 바로 엉겨 붙음
        ScreamerEntity s = ModEntities.SCREAMER.get().create(sl);
        if (s == null) return;
        s.moveTo(c.x, c.y - 0.8, c.z, this.random.nextFloat() * 360F, 0);
        s.finalizeSpawn(sl, sl.getCurrentDifficultyAt(p), net.minecraft.world.entity.MobSpawnType.CONVERSION, null);
        for (InfectedBatEntity b : group) b.discard();
        sl.addFreshEntity(s);
        sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.NETHER_WART_BLOCK.defaultBlockState()),
                c.x, c.y, c.z, 60, 0.6, 0.6, 0.6, 0.2);
        sl.playSound(null, p, SoundEvents.SLIME_SQUISH, this.getSoundSource(), 2.0F, 0.4F);
        s.bornFromBats();
    }

    /** 음파 한 겹: 반지름 r 의 구 껍질 위에 붉은 가루 + 가장자리 포자 */
    private void wave(ServerLevel sl, double r) {
        var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.62F, 0.04F, 0.08F), 1.8F);
        int n = (int) Math.min(220, 26 * r);
        double cy = this.getY() + 0.35;
        for (int i = 0; i < n; i++) {
            double a = i * 2.399963 ;                                         // 황금각으로 고르게 흩뿌림
            double y = 1.0 - (i + 0.5) / n * 2.0;
            y *= 0.55;                                                         // 납작한 구: 옆으로 더 멀리 퍼지는 느낌
            double rr = Math.sqrt(Math.max(0, 1 - y * y / 0.3025));
            double px = this.getX() + Math.cos(a) * rr * r, pz = this.getZ() + Math.sin(a) * rr * r, py = cy + y * r;
            sl.sendParticles(dust, px, py, pz, 1, 0, 0, 0, 0);
        }
        for (int i = 0; i < 24; i++) {                                         // 진하게 보이는 가로 고리
            double a = i * Math.PI * 2 / 24;
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX() + Math.cos(a) * r, cy, this.getZ() + Math.sin(a) * r, 2, 0.05, 0.05, 0.05, 0);
        }
    }

    /** 공중 가속: 바닐라 비행 몹(0.02)보다 훨씬 빠름. 사냥 중엔 더 빠르게 (최고 속도 약 초당 8칸) */
    @Override
    protected float getFlyingSpeed() { return this.isAggressive() ? 0.038F : 0.026F; }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 61) scream = 1.0F;
        else if (id == 71) bite = 1.0F;
        else super.handleEntityEvent(id);
    }

    /** 비명 자세 (0~1): 아가리를 끝까지 벌리고 머리를 쳐들고 날개를 활짝 펼침 */
    public float getScream(float pt) { return net.minecraft.util.Mth.lerp(net.minecraft.util.Mth.clamp(pt, 0.0F, 1.0F), screamO, scream); }

    /** 무는 순간 자세 (0~1): 날개를 뒤로 젖히고 발톱·아가리를 내밂 */
    public float getBiteAnim(float pt) { return net.minecraft.util.Mth.lerp(net.minecraft.util.Mth.clamp(pt, 0.0F, 1.0F), biteO, bite); }

    public float getBank(float pt) { return net.minecraft.util.Mth.lerp(net.minecraft.util.Mth.clamp(pt, 0.0F, 1.0F), bankO, bank); }

    /** 맞으면 옆으로 홱 피함 (연속으로는 못 함) */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && this.isAlive() && !this.level().isClientSide && dodgeCooldown <= 0) {
            dodgeCooldown = 25;
            Vec3 look = this.getLookAngle();
            double side = this.random.nextBoolean() ? 1 : -1;
            this.setDeltaMovement(this.getDeltaMovement().add(-look.z * side * 0.7, 0.35, look.x * side * 0.7));
        }
        return r;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (!this.level().isClientSide) this.level().broadcastEntityEvent(this, (byte) 71);
        if (hit && target instanceof LivingEntity le && !this.level().isClientSide) {
            if (this.random.nextFloat() < 0.25F) MyceliumEffect.stack(le);
            this.playSound(SoundEvents.BAT_HURT, 0.8F, 0.6F);
        }
        return hit;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.BAT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BAT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.BAT_DEATH; }
    @Override public float getVoicePitch() { return 0.6F + this.random.nextFloat() * 0.15F; }
    @Override protected float getSoundVolume() { return 0.5F; }

    /** 치고 빠지기: 갈지자로 접근 → 물기 → 위로 튀어 오르며 빠짐 → 반복 */
    static class HitAndRunGoal extends Goal {
        private final InfectedBatEntity bat;
        private int cooldown, retreat, repath;
        private Vec3 away;

        HitAndRunGoal(InfectedBatEntity bat) {
            this.bat = bat;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override public boolean canUse() { LivingEntity t = bat.getTarget(); return t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { bat.setAggressive(true); retreat = 0; repath = 0; }
        @Override public void stop() { bat.setAggressive(false); bat.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity t = bat.getTarget();
            if (t == null) return;
            if (cooldown > 0) cooldown--;
            if (retreat <= 0) bat.getLookControl().setLookAt(t, 30.0F, 30.0F);   // 빠질 때는 날아가는 방향을 봄 (몸이 꼬이지 않게)
            if (bat.waveTicks > 0) return;                                 // 비명 중엔 멈춰서 울부짖음
            if (retreat > 0) {                                           // 빠지는 중: 위로, 사냥감 반대쪽으로
                retreat--;
                if (away != null) { bat.getNavigation().stop(); bat.getMoveControl().setWantedPosition(away.x, away.y, away.z, 1.7); }
                return;
            }
            double d = bat.distanceToSqr(t.getX(), t.getY() + t.getBbHeight() * 0.6, t.getZ());
            if (d < 2.2 && cooldown <= 0) {
                bat.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                bat.doHurtTarget(t);
                cooldown = 14 + bat.getRandom().nextInt(10);
                retreat = 7 + bat.getRandom().nextInt(7);
                Vec3 dir = bat.position().subtract(t.position()).multiply(1, 0, 1);
                dir = dir.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : dir.normalize();
                double side = (bat.getRandom().nextDouble() - 0.5) * 3.0;
                away = bat.position().add(dir.x * 4 - dir.z * side, 2.5 + bat.getRandom().nextDouble() * 2, dir.z * 4 + dir.x * side);
                return;
            }
            if (--repath <= 0) {                                         // 갈지자로 파고듦 (목표 주변으로 살짝 흔들리게)
                repath = 6 + bat.getRandom().nextInt(4);
                double j = d > 16 ? 0.9 : 0.3;
                double tx = t.getX() + (bat.getRandom().nextDouble() - 0.5) * j * 2;
                double ty = t.getY() + t.getBbHeight() * 0.7 + (bat.getRandom().nextDouble() - 0.3) * j;
                double tz = t.getZ() + (bat.getRandom().nextDouble() - 0.5) * j * 2;
                if (d < 36) { bat.getNavigation().stop(); bat.getMoveControl().setWantedPosition(tx, ty, tz, 1.6); }   // 가까우면 곧장
                else if (!bat.getNavigation().moveTo(tx, ty, tz, 1.4)) bat.getMoveControl().setWantedPosition(tx, ty, tz, 1.4);
            }
        }
    }
}

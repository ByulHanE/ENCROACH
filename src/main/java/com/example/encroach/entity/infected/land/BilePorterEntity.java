package com.example.encroach.entity.infected.land;

import com.example.encroach.ContaminationConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.block.ModBlocks;
import com.example.encroach.core.Contamination;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;

/**
 * 담즙 짐꾼 (bile_porter) 리워크 v2 — 감염의 '보급병'. 모델은 사용자가 전달한 파일 그대로 (client/model/BilePorterModel).
 *  등에 뼈 지게 + 담즙 방광 3개(큰 1 · 작은 2), 관 A(→ 입) · 관 B(→ 오른손등). 맞으면 가방 속 음식이 오염됨 (음식 오염 규칙을 거는 유일한 몹).
 *  ⑤ 체력 30 · 공격 4 · 방어 2 · 추적 20 · 속도 0.20(짐 진) / 0.30(내린 뒤) · 넉백 저항 40% / 0% · 총소리에 몰려옴
 *  ⑥ 담즙량 0~100 (스폰 100): 분사 30 · 투척 25 · 손바닥 1타 5. 음식 1칸 오염 +10, 보급 +70. 30 미만이면 원거리 못 씀 → 보급하러 감
 *  ⑧ 스킬 (예비 동안 바닥에 범위 표시 · 쫓기 멈춤. 판정 위치는 모델에서 잰 값)
 *   1 담즙 손바닥 2칸: 0~8 오른손을 젖힘 → 10틱 위→아래 · 18틱 손등 옆 후려침 (앞 0.9 · 위 1.1 · r0.6, 4 + 메스꺼움 2초)
 *   2 담즙 분사 3~6칸: 0~14 젖히며 방광 쥐어짬 → 14~34틱 고개를 휘둘러 ±30° 6칸 쓸기, 4틱마다 1.5 + 메스꺼움 4초 + 웅덩이
 *   3 방광 투척 6~14칸: 0~16 작은 방광을 뜯어 머리 위로 → 16틱 포물선 (r2.5, 5 + 메스꺼움 4초 + 웅덩이). 뜯긴 방광은 20초 뒤 다시 자람
 *   4 지게 들이받기: 등 뒤 2칸 안 / 둘러싸임 → 0~10 숙임 → 10틱 뒤로 돌며 지게로 후려침 (뒤 반원 2.5, 5 + 크게 밀침)
 *   특수 1 보급: 고름 웅덩이 · 1분 안 시체에서 100틱 동안 빨아들임 (+70, 시체는 뼈로). 받는 피해 1.5배, 6 이상 맞으면 끊고 손바닥으로 반격
 *   특수 2 짐 내리기 (체력 35% 이하 한 번): 끈을 뜯고 지게를 머리 위로 들어 내리꽂음 (r3, 4 + 담즙×0.08 최대 12, 오염 50%, 큰 웅덩이)
 *        → 담즙 0 · 속도 0.30 · 넉백 저항 0 · 맨손 연타(8·14·20틱, 3, 마지막 20% 균사). 지게는 30초 장식으로 남음
 *  ⑩ 방광에 맞으면 담즙이 샘(작은 웅덩이). 사망 50틱 2종 + 1분 시체. 드롭: 오염 분비샘 (loot_table/entities/bile_porter.json)
 */
public class BilePorterEntity extends LandInfected {
    public static final int FX_PALM = 0, FX_SPRAY = 1, FX_THROW = 2, FX_RAM = 3, FX_SUPPLY = 4, FX_DROP = 5, FX_CLAW = 6, FX_GULP = 7;
    private static final int K_NONE = -1, K_PALM = 0, K_SPRAY = 1, K_THROW = 2, K_RAM = 3, K_CLAW = 4;
    private static final EntityDataAccessor<Integer> BILE = SynchedEntityData.defineId(BilePorterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SMALL = SynchedEntityData.defineId(BilePorterEntity.class, EntityDataSerializers.INT);   // 비트 0 왼쪽 · 1 오른쪽 작은 방광
    private static final EntityDataAccessor<Boolean> BARE = SynchedEntityData.defineId(BilePorterEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SUPPLY = SynchedEntityData.defineId(BilePorterEntity.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation M_SPEED = EncroachMod.id("bile_porter_bare_speed");
    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 1.1F);
    private static final DustParticleOptions BILE_P = new DustParticleOptions(new Vector3f(0.498F, 0.561F, 0.180F), 1.4F);
    private static final DustParticleOptions BILE_L = new DustParticleOptions(new Vector3f(0.624F, 0.682F, 0.290F), 1.0F);

    private int kind = K_NONE, palmCd, sprayCd, throwCd, ramCd, clawCd;
    private final int[] regrow = {0, 0};
    private int dropT = -1, supT = -1;
    private boolean dropped;
    private int throwSide = 1;
    private Vec3 throwAim;
    private CorpseEntity supCorpse;
    private BlockPos supPuddle;
    // 클라이언트 연출
    private float bileA = 1, bileAO = 1, bareA, bareAO, supA, supAO, lagA, lagAO;
    private final float[] smA = {1, 1}, smAO = {1, 1};

    public BilePorterEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        stats(ContaminationConfig.BP_HEALTH.get(), ContaminationConfig.BP_ATTACK.get(), ContaminationConfig.BP_SPEED.get());
        set(Attributes.ARMOR, ContaminationConfig.BP_ARMOR.get());
        set(Attributes.FOLLOW_RANGE, ContaminationConfig.BP_FOLLOW.get());
        set(Attributes.KNOCKBACK_RESISTANCE, ContaminationConfig.BP_KB_RES.get());
        set(Attributes.STEP_HEIGHT, 1.0);                                              // 1칸 턱은 디뎌 올라섬 (점프 없음)
        this.moveControl = new WalkControl(this);
        this.jumpControl = new net.minecraft.world.entity.ai.control.JumpControl(this) {
            @Override public void jump() {}
            @Override public void tick() {}
        };
    }
    private void set(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) { var i = this.getAttribute(a); if (i != null) i.setBaseValue(v); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.ARMOR, 2.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(BILE, 100); b.define(SMALL, 3); b.define(BARE, false); b.define(SUPPLY, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new SupplyGoal(this));
    }

    // ---------------------------------------------------------------- 담즙량 · 방광
    public int bile() { return this.entityData.get(BILE); }
    private int bileMax() { return ContaminationConfig.BILE_MAX.get(); }
    private void setBile(int v) { this.entityData.set(BILE, Mth.clamp(v, 0, bileMax())); }
    public boolean bare() { return this.entityData.get(BARE); }
    private boolean hasSmall(int side) { return (this.entityData.get(SMALL) & (1 << side)) != 0; }
    private void setSmall(int side, boolean v) {
        int m = this.entityData.get(SMALL);
        this.entityData.set(SMALL, v ? m | (1 << side) : m & ~(1 << side));
    }
    private boolean ranged() { return !bare() && bile() >= ContaminationConfig.BILE_RANGED_MIN.get(); }
    /** 음식을 오염시킴 → 오염시킨 음식에서 빨아들임 (1칸당 +10, 관이 한 번 꿀렁) */
    public void feedFromFood(int slots) {
        if (slots <= 0 || bare()) return;
        setBile(bile() + slots * ContaminationConfig.BILE_PER_FOOD.get());
        pulse(FX_GULP);
        this.playSound(ModSounds.BILE_GURGLE.get(), 1.0F, 1.1F);
    }
    private void contaminateHit(LivingEntity e, double chance) { feedFromFood(Contamination.onContaminatingHit(e, this.random, chance)); }
    private void contaminateHit(LivingEntity e) { contaminateHit(e, ContaminationConfig.HIT_CHANCE.get()); }

    // ---------------------------------------------------------------- 공격 (LandInfected 의 '동작 → 모델에서 잰 순간에 판정')
    @Override
    protected double strikeStart() {
        if (bare()) return ContaminationConfig.CLAW_RANGE.get();
        double r = ContaminationConfig.PALM_RANGE.get();
        if (ranged()) {
            if (sprayCd <= 0 && bile() >= ContaminationConfig.SPRAY_COST.get()) r = Math.max(r, ContaminationConfig.SPRAY_MAX.get());
            if (throwCd <= 0 && bile() >= ContaminationConfig.THROW_COST.get() && (hasSmall(0) || hasSmall(1))) r = Math.max(r, ContaminationConfig.THROW_MAX.get());
        }
        return r;
    }
    @Override protected int strikeWindup() { return switch (kind) { case K_SPRAY -> 14; case K_THROW -> 16; case K_RAM -> 10; case K_CLAW -> 8; default -> 10; }; }
    @Override protected int strikeRecover() { return switch (kind) { case K_SPRAY -> 24; case K_THROW -> 12; case K_RAM -> 12; case K_CLAW -> 20; default -> 18; }; }
    @Override protected int strikeCooldown() { return 8; }
    /** 보급 · 짐 내리기 중에는 쫓지도 공격하지도 않음 */
    @Override public boolean striking() { return super.striking() || dropT >= 0 || supT >= 0; }

    @Override
    protected void beginStrike(LivingEntity t) {
        double d = this.distanceTo(t);
        kind = K_NONE;
        if (bare()) { if (clawCd <= 0 && d <= ContaminationConfig.CLAW_RANGE.get() + 0.3) kind = K_CLAW; }
        else if (palmCd <= 0 && d <= ContaminationConfig.PALM_RANGE.get() + 0.3) kind = K_PALM;
        else if (ranged() && sprayCd <= 0 && bile() >= ContaminationConfig.SPRAY_COST.get() && d >= ContaminationConfig.SPRAY_MIN.get() && d <= ContaminationConfig.SPRAY_MAX.get()) kind = K_SPRAY;
        else if (ranged() && throwCd <= 0 && bile() >= ContaminationConfig.THROW_COST.get() && (hasSmall(0) || hasSmall(1))
                && d >= ContaminationConfig.THROW_MIN.get() && d <= ContaminationConfig.THROW_MAX.get()) kind = K_THROW;
        if (kind == K_NONE) { strikeT = -1; strikeTarget = null; strikeCd = 6; return; }   // 쓸 수 있는 공격이 없음 → 더 다가감
        startKind(kind);
    }
    private void startKind(int k) {
        kind = k;
        switch (k) {
            case K_PALM -> { palmCd = ContaminationConfig.PALM_COOLDOWN.get(); pulse(FX_PALM); this.playSound(ModSounds.BILE_GURGLE.get(), 0.9F, 1.3F); }
            case K_SPRAY -> { sprayCd = ContaminationConfig.SPRAY_COOLDOWN.get(); pulse(FX_SPRAY); this.playSound(ModSounds.BILE_GURGLE.get(), 1.2F, 0.8F); }
            case K_THROW -> { throwCd = ContaminationConfig.THROW_COOLDOWN.get(); pulse(FX_THROW); throwSide = hasSmall(1) ? 1 : 0; }
            case K_RAM -> { ramCd = ContaminationConfig.RAM_COOLDOWN.get(); pulse(FX_RAM); }
            case K_CLAW -> { clawCd = ContaminationConfig.CLAW_COOLDOWN.get(); pulse(FX_CLAW); this.playSound(ModSounds.BILE_HURT.get(), 1.0F, 1.3F); }
            default -> {}
        }
    }
    /** 쿨다운 · 거리와 상관없이 바로 이 공격을 시작 (보급을 끊고 반격 · 들이받기) */
    private void forceStrike(int k, LivingEntity t) {
        strikeT = 0; strikeTarget = t; strikeCd = strikeCooldown();
        this.getNavigation().stop();
        startKind(k);
    }

    @Override
    protected void strikeTick(LivingEntity t, int tick) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        boolean tg = ContaminationConfig.BP_TELEGRAPH.get();
        switch (kind) {
            case K_PALM -> {
                if (tg && tick < 9 && tick % 2 == 0) cone(sl, ContaminationConfig.PALM_RANGE.get(), 40.0, 0);
                if (tick < 9 && tick % 3 == 0) drip(sl, local(0.3, 0.9, -0.35));        // 손가락 사이로 담즙이 뚝뚝
                if (tick == 18) palmHit(sl);                                            // 둘째 타: 손등으로 옆 후려침
            }
            case K_SPRAY -> {
                if (tick < 14) {
                    if (tg && tick % 2 == 0) cone(sl, ContaminationConfig.SPRAY_MAX.get(), ContaminationConfig.SPRAY_ANGLE.get(), 0);
                    if (tick % 4 == 0) sl.sendParticles(BILE_L, this.getX(), this.getY() + 1.5, this.getZ(), 3, 0.2, 0.2, 0.2, 0);
                } else if (tick <= 34) {
                    double a = sprayAngle(tick);
                    Vec3 m = local(0.45, 1.45, 0), f = rot(forward(), Math.toRadians(a));
                    for (int i = 0; i < 6; i++) {                                       // 입에서 뿜어지는 담즙 줄기
                        Vec3 dv = rot(f, (this.random.nextDouble() - 0.5) * 0.25).scale(0.45 + this.random.nextDouble() * 0.35).add(0, -0.12, 0);
                        sl.sendParticles(BILE_P, m.x, m.y, m.z, 0, dv.x, dv.y, dv.z, 1.0);
                    }
                    if (tick % 4 == 2) sprayHit(sl, f);
                    if (tick % 8 == 6)
                        for (double s : new double[]{2.5, 4.5}) BilePuddles.add(sl, local(0.3, 0, 0).add(f.scale(s)), ContaminationConfig.PUDDLE_SPRAY_R.get(), ContaminationConfig.PUDDLE_SPRAY_T.get());
                }
            }
            case K_THROW -> {
                if (t != null && t.isAlive() && tick < 16) throwAim = t.position();
                if (tg && throwAim != null && tick < 16 && tick % 2 == 0) ring(sl, throwAim, ContaminationConfig.THROW_RADIUS.get());
                if (tick == 6) {                                                        // 작은 방광을 지게에서 뜯어냄 (관이 끊기며 담즙이 튐)
                    setSmall(throwSide, false);
                    regrow[throwSide] = ContaminationConfig.THROW_REGROW.get();
                    this.playSound(ModSounds.BILE_THROW.get(), 1.2F, 1.0F);
                    Vec3 b = local(-0.4, 1.2, throwSide == 1 ? 0.35 : -0.35);
                    sl.sendParticles(BILE_P, b.x, b.y, b.z, 12, 0.15, 0.15, 0.15, 0);
                }
            }
            case K_RAM -> { if (tg && tick < 10 && tick % 2 == 0) halfRing(sl, ContaminationConfig.RAM_RADIUS.get()); }
            case K_CLAW -> {
                if (tg && tick < 8 && tick % 2 == 0) cone(sl, ContaminationConfig.CLAW_RANGE.get(), 40.0, 0);
                if (tick == 14) clawHit(sl, false);
                if (tick == 20) clawHit(sl, true);
            }
            default -> {}
        }
    }

    @Override
    protected void strikeImpact(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        switch (kind) {
            case K_PALM -> palmHit(sl);                                                 // 첫 타: 위에서 아래로 후려침 (10틱)
            case K_SPRAY -> { setBile(bile() - ContaminationConfig.SPRAY_COST.get()); this.playSound(ModSounds.BILE_SPRAY.get(), 1.4F, 1.0F); }
            case K_THROW -> {
                setBile(bile() - ContaminationConfig.THROW_COST.get());
                BileBladderProjectile p = new BileBladderProjectile(sl, this);
                Vec3 h = local(-0.1, 2.3, -0.25);
                p.setPos(h.x, h.y, h.z);
                Vec3 aim = throwAim != null ? throwAim : (t != null ? t.position() : local(8, 0, 0));
                p.lobAt(aim);
                sl.addFreshEntity(p);
                this.playSound(ModSounds.BILE_THROW.get(), 1.0F, 0.7F);
            }
            case K_RAM -> {                                                             // 뒤로 몸을 돌려 지게와 방광으로 후려침
                this.playSound(ModSounds.BILE_RAM.get(), 1.4F, 0.9F);
                double R = ContaminationConfig.RAM_RADIUS.get();
                Vec3 f = forward();
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R + 0.5), this::isFoe)) {
                    Vec3 dv = e.position().subtract(this.position()).multiply(1, 0, 1);
                    if (dv.length() > R + e.getBbWidth() * 0.5 || dv.normalize().dot(f) > 0.15) continue;
                    if (!e.hurt(this.damageSources().mobAttack(this), ContaminationConfig.RAM_DAMAGE.get().floatValue())) continue;
                    e.knockback(ContaminationConfig.RAM_KNOCKBACK.get(), this.getX() - e.getX(), this.getZ() - e.getZ());
                    contaminateHit(e);
                }
                Vec3 b = local(-0.7, 1.4, 0);
                sl.sendParticles(BILE_P, b.x, b.y, b.z, 16, 0.4, 0.3, 0.4, 0);
            }
            case K_CLAW -> clawHit(sl, false);
            default -> {}
        }
    }
    /** 분사 방향: 고개를 좌우로 천천히 휘둘러 부채꼴 전체를 쓸음 (모델의 머리 휘두르기와 같은 박자) */
    private double sprayAngle(int tick) { return ContaminationConfig.SPRAY_ANGLE.get() * Math.sin((tick - 14) * 0.3142); }

    private void palmHit(ServerLevel sl) {
        this.playSound(ModSounds.BILE_SLAP.get(), 1.2F, 0.9F + this.random.nextFloat() * 0.2F);
        setBile(bile() - ContaminationConfig.PALM_COST.get());
        Vec3 c = local(ContaminationConfig.PALM_FORWARD.get(), ContaminationConfig.PALM_UP.get(), -0.2);
        sl.sendParticles(BILE_P, c.x, c.y, c.z, 10, 0.2, 0.2, 0.2, 0);
        for (LivingEntity e : sphere(sl, c, ContaminationConfig.PALM_RADIUS.get())) {
            if (!e.hurt(this.damageSources().mobAttack(this), ContaminationConfig.PALM_DAMAGE.get().floatValue())) continue;
            int n = ContaminationConfig.PALM_NAUSEA.get();
            if (n > 0) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, n, 0));
            contaminateHit(e);
        }
    }
    private void sprayHit(ServerLevel sl, Vec3 dir) {
        double R = ContaminationConfig.SPRAY_MAX.get(), cosA = Math.cos(Math.toRadians(12));   // 줄기 폭 ±12° (고개를 휘둘러 부채꼴 전체를 쓸음)
        Vec3 o = local(0.3, 0, 0);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R + 1), this::isFoe)) {
            Vec3 dv = e.position().subtract(o).multiply(1, 0, 1);
            double len = dv.length();
            if (len > R + e.getBbWidth() * 0.5 || (len > 0.6 && dv.normalize().dot(dir) < cosA) || e.getY() > this.getY() + 2.5) continue;
            if (!e.hurt(this.damageSources().mobAttack(this), ContaminationConfig.SPRAY_DAMAGE.get().floatValue())) continue;
            int n = ContaminationConfig.SPRAY_NAUSEA.get();
            if (n > 0) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, n, 0));
            contaminateHit(e);
        }
    }
    private void clawHit(ServerLevel sl, boolean last) {
        this.playSound(ModSounds.BILE_SLAP.get(), 1.0F, 1.3F);
        Vec3 c = local(0.9, 1.05, last ? -0.25 : 0.25);
        for (LivingEntity e : sphere(sl, c, 0.75)) {
            if (!e.hurt(this.damageSources().mobAttack(this), ContaminationConfig.CLAW_DAMAGE.get().floatValue())) continue;
            blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 8, 0.2);
            if (last && this.random.nextDouble() < ContaminationConfig.CLAW_INFECT.get()) MyceliumEffect.stack(e);
        }
    }

    // ---- 범위 표시 · 도우미
    private List<LivingEntity> sphere(ServerLevel sl, Vec3 c, double R) {
        return sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R + 1.5), e -> {
            if (!isFoe(e)) return false;
            AABB b = e.getBoundingBox();
            double x = Mth.clamp(c.x, b.minX, b.maxX), y = Mth.clamp(c.y, b.minY, b.maxY), z = Mth.clamp(c.z, b.minZ, b.maxZ);
            return c.distanceToSqr(x, y, z) <= R * R;
        });
    }
    private boolean isFoe(LivingEntity e) { return e != this && e.isAlive() && InfectedHumanEntity.isPrey(e); }
    private static Vec3 rot(Vec3 v, double a) { double c = Math.cos(a), s = Math.sin(a); return new Vec3(v.x * c - v.z * s, 0, v.x * s + v.z * c); }
    private void ring(ServerLevel sl, Vec3 c, double R) {
        int n = Math.max(8, (int) (R * 10));
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; sl.sendParticles(WARN, c.x + Math.cos(a) * R, c.y + 0.12, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
    }
    private void halfRing(ServerLevel sl, double R) {                                  // 뒤쪽 반원
        Vec3 f = forward().scale(-1);
        for (int i = 0; i <= 12; i++) { Vec3 d = rot(f, -Math.PI / 2 + Math.PI * i / 12); sl.sendParticles(WARN, this.getX() + d.x * R, this.getY() + 0.12, this.getZ() + d.z * R, 1, 0, 0, 0, 0); }
        for (double s = 0.5; s < R; s += 0.5) for (int e = -1; e <= 1; e += 2) { Vec3 d = rot(f, e * Math.PI / 2); sl.sendParticles(WARN, this.getX() + d.x * s, this.getY() + 0.12, this.getZ() + d.z * s, 1, 0, 0, 0, 0); }
    }
    private void cone(ServerLevel sl, double R, double deg, double center) {
        double A = Math.toRadians(deg);
        Vec3 o = local(0.3, 0, 0), f = rot(forward(), Math.toRadians(center));
        for (int e = -1; e <= 1; e += 2) { Vec3 d = rot(f, e * A); for (double s = 0.6; s <= R; s += 0.5) sl.sendParticles(WARN, o.x + d.x * s, o.y + 0.12, o.z + d.z * s, 1, 0, 0, 0, 0); }
        for (int i = 0; i <= 8; i++) { Vec3 d = rot(f, -A + 2 * A * i / 8); sl.sendParticles(WARN, o.x + d.x * R, o.y + 0.12, o.z + d.z * R, 1, 0, 0, 0, 0); }
    }
    private void drip(ServerLevel sl, Vec3 p) { sl.sendParticles(BILE_P, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0); }

    // ---------------------------------------------------------------- 특수 1: 보급 (담즙 빨아들이기)
    private boolean wantsSupply() {
        if (bare() || dropT >= 0 || super.striking() || bile() >= ContaminationConfig.BILE_RANGED_MIN.get()) return false;
        LivingEntity t = this.getTarget();
        return t == null || !t.isAlive() || this.distanceTo(t) > ContaminationConfig.SUPPLY_SAFE.get();
    }
    /** 가장 가까운 보급원: 1분 안 시체(탐식자·어머니가 먼저 잡지 않은 것) 또는 고름 웅덩이 */
    private boolean findSource() {
        supCorpse = null; supPuddle = null;
        double R = ContaminationConfig.SUPPLY_SEARCH.get(), best = Double.MAX_VALUE;
        int maxAge = ContaminationConfig.SUPPLY_CORPSE_AGE.get();
        for (CorpseEntity c : this.level().getEntitiesOfClass(CorpseEntity.class, this.getBoundingBox().inflate(R), c -> c.eatableBy(this, maxAge))) {
            double d = c.distanceToSqr(this);
            if (d < best) { best = d; supCorpse = c; }
        }
        BlockPos me = this.blockPosition();
        int r = (int) Math.min(R, 16);
        for (BlockPos p : BlockPos.betweenClosed(me.offset(-r, -3, -r), me.offset(r, 3, r))) {
            if (!this.level().getBlockState(p).is(ModBlocks.PUS_PUDDLE.get())) continue;
            double d = p.distToCenterSqr(this.position());
            if (d < best) { best = d; supPuddle = p.immutable(); supCorpse = null; }
        }
        return supCorpse != null || supPuddle != null;
    }
    private Vec3 sourcePos() { return supCorpse != null ? supCorpse.position() : supPuddle != null ? Vec3.atBottomCenterOf(supPuddle) : null; }
    private boolean sourceValid() {
        if (supCorpse != null) {                                                            // Q-020 지키닌키 · 어머니에게 양보 (노리는 동안 예약)
            boolean ok = supCorpse.isAlive() && !supCorpse.isBones() && supCorpse.takeableBy(this);
            if (ok) supCorpse.reserve(this);
            return ok;
        }
        return supPuddle != null && this.level().getBlockState(supPuddle).is(ModBlocks.PUS_PUDDLE.get());
    }
    private void startSupply() {
        supT = 0;
        this.entityData.set(SUPPLY, true);
        pulse(FX_SUPPLY);
        this.getNavigation().stop();
    }
    private void stopSupply() {
        if (supCorpse != null && supCorpse.isAlive() && supCorpse.eaterId() == this.getId()) supCorpse.release();
        supT = -1;
        if (this.entityData.get(SUPPLY)) this.entityData.set(SUPPLY, false);
    }
    private void tickSupply(ServerLevel sl) {
        if (!sourceValid()) { stopSupply(); return; }
        if (supCorpse != null) supCorpse.claim(this);
        Vec3 s = sourcePos();
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        this.getLookControl().setLookAt(s.x, s.y + 0.2, s.z, 30, 30);
        int T = ContaminationConfig.SUPPLY_TICKS.get(), a = T / 5, b = T * 9 / 10;      // 무릎 꿇기 · 관 꽂기 0~20% · 맥동 20~90% · 일어섬 90~100%
        int prevGain = gain(supT, a, b), now;
        supT++;
        now = gain(supT, a, b);
        if (now > prevGain) setBile(bile() + now - prevGain);
        if (supT == a) this.playSound(ModSounds.BILE_SUCK.get(), 1.2F, 1.0F);
        if (supT > a && supT < b) {
            if ((supT - a) % 40 == 0) this.playSound(ModSounds.BILE_SUCK.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
            if (supT % 4 == 0) sl.sendParticles(BILE_P, s.x, s.y + 0.2, s.z, 3, 0.25, 0.05, 0.25, 0);
        }
        if (supT >= T) {
            if (supCorpse != null) supCorpse.toBones();                                 // 시체는 쪼그라든 뼈 (재탄생 불가)
            stopSupply();
        }
    }
    private int gain(int t, int a, int b) { return (int) Math.round(ContaminationConfig.SUPPLY_AMOUNT.get() * Mth.clamp((t - a) / (double) Math.max(1, b - a), 0, 1)); }

    static class SupplyGoal extends Goal {
        private final BilePorterEntity p; private int search, repath;
        SupplyGoal(BilePorterEntity p) { this.p = p; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() {
            if (!p.wantsSupply() || --search > 0) return false;
            search = 20;
            return p.findSource();
        }
        @Override public boolean canContinueToUse() { return p.supT >= 0 || (p.wantsSupply() && p.sourceValid()); }
        @Override public void start() { repath = 0; if (p.getTarget() != null) p.setTarget(null); }
        @Override public void stop() { if (p.supT >= 0) p.stopSupply(); p.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            if (!(p.level() instanceof ServerLevel sl)) return;
            if (p.supT >= 0) { p.tickSupply(sl); return; }
            Vec3 s = p.sourcePos();
            if (s == null) return;
            if (p.supCorpse != null) p.supCorpse.claim(p);                              // 먼저 잡은 쪽 우선 (탐식자 · 어머니와 겹침)
            p.getLookControl().setLookAt(s.x, s.y + 0.2, s.z, 30, 30);
            if (p.position().distanceTo(s) <= 1.6) { p.startSupply(); return; }
            if (--repath <= 0) { repath = 10; p.getNavigation().moveTo(s.x, s.y, s.z, 1.0); }
        }
    }

    // ---------------------------------------------------------------- 특수 2: 짐 내리기
    private void startDrop() {
        dropped = true; dropT = 0;
        strikeT = -1; strikeTarget = null;
        if (supT >= 0) stopSupply();
        pulse(FX_DROP);
        this.playSound(ModSounds.BILE_SCREAM.get(), 1.6F, 1.0F);
    }
    private void tickDrop(ServerLevel sl) {
        dropT++;
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        if (dropT == 6) this.playSound(ModSounds.BILE_RIP.get(), 1.3F, 1.0F);
        if (dropT == 12) blood(local(0.3, 1.3, 0), 24, 0.3);                           // 끈이 찢기며 피
        if (dropT == 20) this.playSound(ModSounds.BILE_RAM.get(), 1.0F, 0.6F);          // 지게가 뒤로 넘어감
        if (dropT >= 20 && dropT < 36 && ContaminationConfig.BP_TELEGRAPH.get() && dropT % 2 == 0)
            ring(sl, local(1.4, 0, 0), ContaminationConfig.DROP_RADIUS.get());
        if (dropT == 36) {                                                              // 내리꽂음: 남은 방광이 전부 터짐
            Vec3 c = local(1.4, 0, 0);
            double R = ContaminationConfig.DROP_RADIUS.get();
            float dmg = (float) Math.min(ContaminationConfig.DROP_MAX.get(), ContaminationConfig.DROP_BASE.get() + bile() * ContaminationConfig.DROP_PER_BILE.get());
            this.playSound(ModSounds.BILE_BURST.get(), 2.0F, 0.9F);
            sl.sendParticles(BILE_P, c.x, c.y + 0.4, c.z, 80, R * 0.4, 0.4, R * 0.4, 0);
            sl.sendParticles(ParticleTypes.ITEM_SLIME, c.x, c.y + 0.5, c.z, 30, R * 0.3, 0.3, R * 0.3, 0.2);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R, 2.0, R), x -> isFoe(x) && x.position().distanceTo(c) <= R + x.getBbWidth() * 0.5)) {
                if (!e.hurt(this.damageSources().mobAttack(this), dmg)) continue;
                int n = ContaminationConfig.DROP_NAUSEA.get();
                if (n > 0) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, n, 0));
                contaminateHit(e, ContaminationConfig.DROP_CONTAMINATE.get());
            }
            BilePuddles.add(sl, c, ContaminationConfig.PUDDLE_DROP_R.get(), ContaminationConfig.PUDDLE_DROP_T.get());
        }
        if (dropT >= 40) {                                                              // 이후: 맨몸 (빠르고 사나워짐)
            dropT = -1;
            setBile(0);
            this.entityData.set(BARE, true);
            applyBare();
            BilePackEntity pack = ModEntities.BILE_PACK.get().create(sl);
            if (pack != null) {
                Vec3 c = local(1.4, 0, 0);
                pack.moveTo(c.x, this.getY() + 0.2, c.z, this.yBodyRot, 0);
                sl.addFreshEntity(pack);
            }
        }
    }
    private void applyBare() {
        var s = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (s != null && s.getModifier(M_SPEED) == null)
            s.addPermanentModifier(new AttributeModifier(M_SPEED, ContaminationConfig.BP_SPEED_BARE.get() - ContaminationConfig.BP_SPEED.get(), AttributeModifier.Operation.ADD_VALUE));
        set(Attributes.KNOCKBACK_RESISTANCE, ContaminationConfig.BP_KB_RES_BARE.get());
    }

    // ---------------------------------------------------------------- 틱
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) { clientTick(); return; }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (palmCd > 0) palmCd--;
        if (sprayCd > 0) sprayCd--;
        if (throwCd > 0) throwCd--;
        if (ramCd > 0) ramCd--;
        if (clawCd > 0) clawCd--;
        for (int s = 0; s < 2; s++)                                                     // 뜯긴 작은 방광이 다시 자람
            if (regrow[s] > 0 && --regrow[s] == 0 && !bare()) setSmall(s, true);
        if (dropT >= 0) { tickDrop(sl); return; }
        if (supT >= 0) return;                                                          // 보급은 SupplyGoal 이 진행
        // 지게 들이받기: 상대가 등 뒤 2칸 안 / 둘러싸임
        if (!bare() && ramCd <= 0 && !super.striking()) {
            Vec3 f = forward();
            LivingEntity behind = null; int around = 0;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5), this::isFoe)) {
                Vec3 dv = e.position().subtract(this.position()).multiply(1, 0, 1);
                if (dv.length() <= 2.5) around++;
                if (dv.length() <= ContaminationConfig.RAM_TRIGGER.get() + e.getBbWidth() * 0.5 && dv.lengthSqr() > 1.0E-4 && dv.normalize().dot(f) < -0.2) behind = e;
            }
            if (behind != null || around >= ContaminationConfig.RAM_SURROUND.get()) {
                LivingEntity t = behind != null ? behind : this.getTarget();
                if (t != null) forceStrike(K_RAM, t);
            }
        }
        if (this.tickCount % 20 == 0 && !bare()) {                                     // 입가에서 담즙 방울
            Vec3 m = local(0.45, 1.3, 0);
            sl.sendParticles(ParticleTypes.FALLING_HONEY, m.x, m.y, m.z, 1, 0.05, 0, 0.05, 0);
        }
    }

    private void clientTick() {
        bileAO = bileA; bileA += (bile() / (float) Math.max(1, bileMax()) - bileA) * 0.08F;
        for (int s = 0; s < 2; s++) { smAO[s] = smA[s]; smA[s] += ((hasSmall(s) ? 1.0F : 0.0F) - smA[s]) * (hasSmall(s) ? 0.03F : 0.5F); }
        bareAO = bareA; bareA += ((bare() ? 1.0F : 0.0F) - bareA) * 0.5F;
        supAO = supA; supA += ((this.entityData.get(SUPPLY) ? 1.0F : 0.0F) - supA) * 0.25F;
        lagAO = lagA;
        float yd = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
        lagA += (Mth.clamp(yd, -12.0F, 12.0F) - lagA) * 0.2F;
        if (this.isAlive() && !bare() && this.random.nextInt(25) == 0)                   // 오른손 끝에서 담즙이 떨어짐
            this.level().addParticle(ParticleTypes.DRIPPING_HONEY, this.getX() + this.random.nextGaussian() * 0.25, this.getY() + 0.7, this.getZ() + this.random.nextGaussian() * 0.25, 0, 0, 0);
    }
    private float lp(float pt, float o, float n) { return Mth.lerp(Mth.clamp(pt, 0, 1), o, n); }
    public float getBileAnim(float pt) { return lp(pt, bileAO, bileA); }
    public float getSmallAnim(int side, float pt) { return lp(pt, smAO[side], smA[side]); }
    public float getBareAnim(float pt) { return lp(pt, bareAO, bareA); }
    public float getSupplyAnim(float pt) { return lp(pt, supAO, supA); }
    public float getTurnLag(float pt) { return lp(pt, lagAO, lagA); }

    // ---------------------------------------------------------------- 피해 · 사망
    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean supplying = supT >= 0;
        if (supplying) amount *= ContaminationConfig.SUPPLY_DAMAGE_MULT.get().floatValue();
        boolean ok = super.hurt(src, amount);
        if (!ok || this.level().isClientSide || !this.isAlive()) return ok;
        ServerLevel sl = (ServerLevel) this.level();
        Entity d = src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity();
        if (!bare() && d != null) {                                                     // 방광에 맞음: 담즙이 새어 나옴 (담즙량은 줄지 않음)
            Vec3 dv = d.position().subtract(this.position()).multiply(1, 0, 1);
            if (dv.lengthSqr() > 1.0E-4 && dv.normalize().dot(forward()) < -0.3 && d.getY() + d.getBbHeight() * 0.5 > this.getY() + 0.9) {
                Vec3 b = local(-0.6, 0.6, 0);
                BilePuddles.add(sl, b, ContaminationConfig.PUDDLE_LEAK_R.get(), ContaminationConfig.PUDDLE_LEAK_T.get());
                sl.sendParticles(BILE_P, b.x, b.y + 0.6, b.z, 10, 0.2, 0.3, 0.2, 0);
                this.playSound(ModSounds.BILE_SLOSH.get(), 1.0F, 1.0F);
            }
        }
        if (supplying && amount >= ContaminationConfig.SUPPLY_INTERRUPT.get()) {         // 보급을 끊고 일어나 손바닥으로 반격
            stopSupply();
            if (src.getEntity() instanceof LivingEntity a && InfectedHumanEntity.isPrey(a)) { this.setTarget(a); forceStrike(K_PALM, a); }
        }
        if (!bare() && !dropped && dropT < 0 && this.getHealth() <= this.getMaxHealth() * ContaminationConfig.DROP_HEALTH.get()) startDrop();
        return ok;
    }

    @Override protected int deathTicks() { return 50; }
    @Override
    protected void tickDeath() {
        if (this.deathTime == 0) { if (supT >= 0) stopSupply(); dropT = -1; }
        super.tickDeath();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (!bare()) {                                                                  // 방광이 하나씩 부풀다 터짐 (피해 없음, 오염 확률만)
            for (int k : new int[]{30, 38, 42}) {
                if (this.deathTime != k) continue;
                Vec3 b = local(-0.4, 0.5, k == 30 ? 0 : k == 38 ? 0.3 : -0.3);
                this.playSound(k == 30 ? ModSounds.BILE_BURST.get() : ModSounds.BILE_SPLAT.get(), 1.4F, 1.0F);
                sl.sendParticles(BILE_P, b.x, b.y + 0.5, b.z, 40, 0.4, 0.4, 0.4, 0);
                sl.sendParticles(ParticleTypes.ITEM_SLIME, b.x, b.y + 0.4, b.z, 12, 0.3, 0.3, 0.3, 0.15);
                if (k == 30) {
                    BilePuddles.add(sl, b, ContaminationConfig.PUDDLE_DEATH_R.get(), ContaminationConfig.PUDDLE_DEATH_T.get());
                    for (ServerPlayer p : sl.getEntitiesOfClass(ServerPlayer.class, new AABB(b, b).inflate(ContaminationConfig.PUDDLE_DEATH_R.get())))
                        Contamination.onContaminatingHit(p, this.random, ContaminationConfig.DEATH_CONTAMINATE.get());
                }
            }
        } else if (this.deathTime < 20 && this.deathTime % 3 == 0) {                   // 두 손으로 목을 움켜쥐고 담즙을 토함
            Vec3 m = local(0.5, 1.2, 0);
            sl.sendParticles(BILE_P, m.x, m.y, m.z, 5, 0.1, 0.05, 0.1, 0);
        }
        if (this.deathTime == deathTicks() - 1 && !this.isInWater()) CorpseEntity.spawnFrom(sl, this);   // 1분 시체
    }

    @Override protected SoundEvent getAmbientSound() { return supT >= 0 ? null : ModSounds.BILE_IDLE.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.BILE_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.BILE_DEATH.get(); }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { this.playSound(ModSounds.BILE_STEP.get(), 0.6F, 0.85F + this.random.nextFloat() * 0.3F); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Bile", bile()); tag.putInt("Small", this.entityData.get(SMALL)); tag.putBoolean("Bare", bare()); tag.putBoolean("Dropped", dropped);
        tag.putInt("RegrowL", regrow[0]); tag.putInt("RegrowR", regrow[1]);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Bile")) setBile(tag.getInt("Bile"));
        if (tag.contains("Small")) this.entityData.set(SMALL, tag.getInt("Small"));
        this.entityData.set(BARE, tag.getBoolean("Bare"));
        dropped = tag.getBoolean("Dropped") || bare();
        regrow[0] = tag.getInt("RegrowL"); regrow[1] = tag.getInt("RegrowR");
        if (bare()) applyBare();
    }

    /**
     * 무거운 짐꾼 걸음 (2-2절): 점프 없음, 몸 방향은 틱당 최대 8°(짐 진 상태, 내린 뒤 20°).
     * 목표 방향과 30° 넘게 어긋나면 멈춰 서서 제자리에서 돈다. 30° 미만이면 걸으면서 돈다.
     */
    static class WalkControl extends net.minecraft.world.entity.ai.control.MoveControl {
        private final BilePorterEntity p;
        WalkControl(BilePorterEntity m) { super(m); p = m; }
        @Override
        public void tick() {
            if (this.operation != Operation.MOVE_TO) { this.mob.setZza(0); if (this.operation != Operation.WAIT) super.tick(); return; }
            this.operation = Operation.WAIT;
            double dx = this.wantedX - this.mob.getX(), dz = this.wantedZ - this.mob.getZ();
            if (dx * dx + dz * dz < 2.5E-5) { this.mob.setZza(0); return; }
            float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float diff = Mth.wrapDegrees(want - this.mob.getYRot());
            float maxTurn = (p.bare() ? ContaminationConfig.BP_TURN_BARE.get() : ContaminationConfig.BP_TURN.get()).floatValue();
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), want, maxTurn));
            this.mob.yBodyRot = this.mob.getYRot();
            if (Math.abs(diff) > 30.0F) { this.mob.setSpeed(0); this.mob.setZza(0); return; }     // 제자리 회전
            float sp = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            this.mob.setSpeed(sp * (1.0F - Math.abs(diff) / 60.0F));
        }
    }

    /** 자연 스폰: 잠식 2단계(PhaseGate). 마을 · 농장 · 상자 근처 우선 (음식 냄새), 고름 웅덩이 근처 2배 */
    public static boolean spawnRule(EntityType<BilePorterEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !Monster.checkMonsterSpawnRules(t, l, r, p, rnd)) return false;
        if (r != MobSpawnType.NATURAL && r != MobSpawnType.CHUNK_GENERATION) return true;
        double chance = ContaminationConfig.SPAWN_CHANCE.get();
        boolean food = !l.getEntitiesOfClass(AbstractVillager.class, new AABB(p).inflate(48)).isEmpty()
                || l.getLevel().structureManager().getStructureWithPieceAt(p, StructureTags.VILLAGE).isValid();
        boolean pus = false;
        for (int i = 0; i < 48 && !(food && pus); i++) {                               // 주변 무작위 칸: 농작물 · 농토 · 고름 웅덩이
            BlockPos q = p.offset(rnd.nextInt(17) - 8, rnd.nextInt(5) - 2, rnd.nextInt(17) - 8);
            BlockState s = l.getBlockState(q);
            if (s.getBlock() instanceof CropBlock || s.is(Blocks.FARMLAND)) food = true;
            if (s.is(ModBlocks.PUS_PUDDLE.get())) pus = true;
        }
        if (!food)                                                                     // 상자 · 통 (음식이 들어 있을 만한 곳)
            for (BlockPos q : l.getChunk(p).getBlockEntitiesPos())
                if (q.distSqr(p) < 24 * 24 && l.getBlockEntity(q) instanceof Container) { food = true; break; }
        if (food) chance *= ContaminationConfig.SPAWN_VILLAGE.get();
        if (pus) chance *= ContaminationConfig.SPAWN_PUS.get();
        return rnd.nextDouble() < chance;
    }
}

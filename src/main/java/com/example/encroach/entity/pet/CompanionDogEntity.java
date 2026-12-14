package com.example.encroach.entity.pet;

import com.example.encroach.DogConfig;
import com.example.encroach.client.model.CompanionDogModel;
import com.example.encroach.core.ModTags;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.item.ModItems;
import com.example.encroach.network.MobPayloads;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.EnumSet;

/**
 * 반려견 (companion_dog) — 무너진 도시에서 사람을 기다리던 개. 바닐라 늑대를 쓰지 않고 TamableAnimal 을 직접 상속.
 *  - 견종 5종 (같은 모델, 텍스처 · 귀 · 꼬리 · 크기만 다름). 모델 · 절차 애니메이션: CompanionDogModel (tools/dog/)
 *  - 떠돌이: 사람 · NPC 를 강하게 경계 (거리를 두고 웅크림 · 가까우면 으르렁 · 손에 든 사료도 받지 않음).
 *    반려 그릇에 사료 · 물을 채워 두고 사람이 멀어지면 와서 먹음 → 먹을수록 경계가 풀림 → 신뢰가 다 차면 그릇을 채운 사람에게 길들여짐
 *  - 빈손 우클릭 = 쓰다듬기 (누워 있으면 배 만지기), 웅크리고 우클릭 = 명령 (따라오기 → 앉아 → 엎드려 → 구역 지키기 → 자유)
 *  - 따라오기: 절대 텔레포트하지 않고 뛰어서 따라옴. 휘슬로 부르면 멀리서도 주인에게 달려옴 (WhistleItem)
 *  - 적 발견: 적 쪽으로 달려가 적을 보며 짖음 → 짖는 소리에 감염체가 반응. 적이 주인에게 가까울수록 세게 · 빠르게 짖고,
 *    주인 곁 일정 거리 안까지 오면 달려들어 물어뜯음 (설정)
 *  - 배고픔 · 목마름: 반려 그릇에서 먹고 마심, 없으면 주인에게 와서 낑낑
 * 모든 수치: config/encroach-dog.toml
 */
public class CompanionDogEntity extends TamableAnimal implements CompanionDogModel.Animated {
    public static final String[] BREEDS = {"jindo_white", "jindo_yellow", "husky", "retriever", "beagle"};
    public static final float[] SIZE = {1.0F, 1.0F, 1.05F, 1.1F, 0.85F};
    private static final EntityDataAccessor<Integer> BREED = SynchedEntityData.defineId(CompanionDogEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> POSE_S = SynchedEntityData.defineId(CompanionDogEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> ACT = SynchedEntityData.defineId(CompanionDogEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> LVL = SynchedEntityData.defineId(CompanionDogEntity.class, EntityDataSerializers.BYTE);
    public static final byte STAND = 0, SIT = 1, LIE = 2;
    public static final byte A_NONE = 0, A_BARK = 1, A_GROWL = 2, A_EAT = 3, A_DRINK = 4, A_WHINE = 5, A_SNIFF = 6, A_WARY = 7;
    public static final int C_FOLLOW = 0, C_SIT = 1, C_LIE = 2, C_GUARD = 3, C_FREE = 4;
    private static final byte EV_PET = 81, EV_BELLY = 82, EV_TILT = 83, EV_BARK = 84, EV_BITE = 85;
    private static final int PET_TICKS = 60, BELLY_TICKS = 70;
    private static final net.minecraft.resources.ResourceLocation HAPPY = com.example.encroach.EncroachMod.id("dog_happy");

    // 클라: 자세 가중치 (CompanionDogModel 이 읽음)
    private final CompanionDogModel.State anim = new CompanionDogModel.State();
    private int petUntil = -1, bellyUntil = -1;
    private float heat;

    // 서버
    int cmd = C_FOLLOW, holdT, actT;
    float hunger = 80, thirst = 80, trust;
    BlockPos guardCenter;
    Vec3 lastOwnerPos;
    long happyUntil, calledUntil, noBarkUntil;
    LivingEntity enemy;
    java.util.UUID trustBy;

    public CompanionDogEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(BREED, 0); b.define(POSE_S, STAND); b.define(ACT, A_NONE); b.define(LVL, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new StayGoal());
        this.goalSelector.addGoal(2, new AlertGoal());
        this.goalSelector.addGoal(3, new NeedsGoal());
        this.goalSelector.addGoal(4, new StrayGoal());
        this.goalSelector.addGoal(5, new RunToOwnerGoal());
        this.goalSelector.addGoal(6, new GuardAreaGoal());
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.8) { @Override public boolean canUse() { return (!isTame() || cmd == C_FREE) && super.canUse(); } });
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    }

    // ================================================================ Animated
    @Override public CompanionDogModel.State dogAnim() { return anim; }
    @Override public String breed() { return BREEDS[Mth.clamp(this.entityData.get(BREED), 0, BREEDS.length - 1)]; }
    public int breedIndex() { return Mth.clamp(this.entityData.get(BREED), 0, BREEDS.length - 1); }
    public byte pose2() { return this.entityData.get(POSE_S); }
    public byte act() { return this.entityData.get(ACT); }
    void pose2(byte p) { if (pose2() != p) this.entityData.set(POSE_S, p); }
    void act(byte a) { if (act() != a) { this.entityData.set(ACT, a); actT = 0; } }
    public int barkLevel() { return this.entityData.get(LVL); }
    void barkLevel(int l) { if (barkLevel() != l) this.entityData.set(LVL, (byte) l); }

    // ================================================================ 크기 (견종 배율)
    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) { return super.getDefaultDimensions(pose).scale(SIZE[breedIndex()]); }
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) { super.onSyncedDataUpdated(key); if (BREED.equals(key)) this.refreshDimensions(); }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientTick(); return; }
        actT++;
        needsTick();
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0004 || pose2() != STAND) this.setSprinting(false);
    }
    private void clientTick() {
        if (!this.isAlive()) return;
        float[] t = anim.target;
        java.util.Arrays.fill(t, 0);
        byte p = pose2(), a = act();
        boolean belly = this.tickCount < bellyUntil;
        t[CompanionDogModel.State.SIT] = p == SIT && !belly ? 1 : 0;
        t[CompanionDogModel.State.LIE] = p == LIE && !belly ? 1 : 0;
        t[CompanionDogModel.State.BELLY] = belly ? 1 : 0;
        t[CompanionDogModel.State.BARK] = a == A_BARK ? 1 : 0;
        t[CompanionDogModel.State.GROWL] = a == A_GROWL ? 1 : 0;
        t[CompanionDogModel.State.EAT] = a == A_EAT ? 1 : 0;
        t[CompanionDogModel.State.DRINK] = a == A_DRINK ? 1 : 0;
        t[CompanionDogModel.State.WHINE] = a == A_WHINE ? 1 : 0;
        t[CompanionDogModel.State.SNIFF] = a == A_SNIFF ? 1 : 0;
        t[CompanionDogModel.State.WARY] = a == A_WARY || (!isTame() && a == A_GROWL) ? 1 : 0;
        t[CompanionDogModel.State.PET] = this.tickCount < petUntil ? 1 : 0;
        boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 0.0025;
        heat = this.isSprinting() ? Math.min(240, heat + 3) : Math.max(0, heat - (moving ? 0.5F : 1));
        t[CompanionDogModel.State.PANT] = heat > 40 && a == A_NONE && p != LIE ? 1 : 0;
        t[CompanionDogModel.State.RUN] = this.isSprinting() ? 1 : 0;
        t[CompanionDogModel.State.LVL] = barkLevel();
        anim.tick();
    }
    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_PET -> { petUntil = this.tickCount + PET_TICKS; heartsC(); }
            case EV_TILT -> petUntil = this.tickCount + 14;
            case EV_BELLY -> { bellyUntil = this.tickCount + BELLY_TICKS; heartsC(); }
            case EV_BARK -> anim.barkAt = this.tickCount;
            case EV_BITE -> anim.biteAt = this.tickCount;
            default -> super.handleEntityEvent(id);
        }
    }
    private void heartsC() { for (int i = 0; i < 4; i++) this.level().addParticle(ParticleTypes.HEART, this.getRandomX(0.6), this.getY() + 0.9, this.getRandomZ(0.6), 0, 0.05, 0); }

    /** 포만감 · 갈증 (0~100). 0 이면 뛰기 불가 · 회복 없음 / 목마르면 1분마다 체력 −1 (절반 아래로는 안 내려감) */
    private void needsTick() {
        hunger = Math.max(0, hunger - DogConfig.HUNGER_DAY.get().floatValue() / 24000F);
        thirst = Math.max(0, thirst - DogConfig.THIRST_DAY.get().floatValue() / 24000F);
        if (hunger > 0 && this.tickCount % 200 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(1);
        if (thirst <= 0 && this.tickCount % 1200 == 0 && this.getHealth() > this.getMaxHealth() / 2) this.hurt(this.damageSources().starve(), 1);
        var sp = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (sp != null) {
            boolean happy = this.level().getGameTime() < happyUntil;
            if (happy && !sp.hasModifier(HAPPY)) sp.addTransientModifier(new AttributeModifier(HAPPY, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else if (!happy && sp.hasModifier(HAPPY)) sp.removeModifier(HAPPY);
        }
    }
    public boolean canRun() { return hunger > 0; }

    // ================================================================ 상호작용
    @Override
    public InteractionResult mobInteract(Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        boolean food = st.is(ModItems.DOG_FOOD.get());
        if (!isTame()) {                                                                   // 떠돌이: 손에서는 받지 않음 (경계)
            if (!this.level().isClientSide) {
                act(A_WARY);
                this.playSound(ModSounds.DOG_GROWL.get(), 0.8F, pitch());
                if (food) p.displayClientMessage(Component.translatable("message.encroach.dog.wary_food"), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.level().isClientSide) return (food || st.isEmpty() || isOwnedBy(p)) ? InteractionResult.CONSUME : InteractionResult.PASS;
        if (food) {                                                                          // 직접 먹이기
            if (hunger >= 99 && this.getHealth() >= this.getMaxHealth()) return InteractionResult.PASS;
            if (!p.getAbilities().instabuild) st.shrink(1);
            hunger = Math.min(100, hunger + DogConfig.HAND_FEED.get().floatValue());
            this.heal(DogConfig.HAND_HEAL.get().floatValue());
            this.playSound(SoundEvents.GENERIC_EAT, 0.8F, 1.3F);
            this.level().broadcastEntityEvent(this, EV_PET);
            holdT = 30;
            return InteractionResult.SUCCESS;
        }
        if (p.isShiftKeyDown() && isOwnedBy(p)) {                                            // 명령 바퀴 (순서대로)
            cmd = (cmd + 1) % 5;
            applyCmd();
            p.displayClientMessage(Component.translatable("message.encroach.dog.cmd." + cmd), true);
            return InteractionResult.SUCCESS;
        }
        if (st.isEmpty()) {                                                                  // 쓰다듬기 · 배 만지기
            boolean lying = pose2() == LIE;
            this.getNavigation().stop();
            holdT = lying ? BELLY_TICKS : PET_TICKS;
            this.getLookControl().setLookAt(p);
            this.level().broadcastEntityEvent(this, lying ? EV_BELLY : EV_PET);
            happyUntil = this.level().getGameTime() + 6000;                                  // 5분 동안 이동 속도 +5%
            this.playSound(ModSounds.DOG_PANT.get(), 0.6F, pitch() * 1.1F);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    /** 호루라기로 적을 조준한 공격 명령 (Q-053) — 반려견 단계에서 연결. 지금은 false (= 부르기로 처리) */
    public static boolean commandAttack(Player owner, net.minecraft.world.entity.LivingEntity target) { return false; }
    /** 휘슬: 앉아 · 엎드려 · 지키기 중이어도 주인에게 뛰어옴 (텔레포트 없음) */
    public void call(Player p) {
        if (!isOwnedBy(p)) return;
        cmd = C_FOLLOW; applyCmd();
        lastOwnerPos = p.position();
        calledUntil = this.level().getGameTime() + DogConfig.WHISTLE_RUN.get();
        noBarkUntil = this.level().getGameTime() + DogConfig.WHISTLE_NO_BARK.get();         // 테스트 1차 B-2: 짖는 중이어도 즉시 멈추고 달려옴, 10초 동안 다시 짖으러 안 나감
        enemy = null; this.getNavigation().stop();
        this.playSound(ModSounds.DOG_BARK.get(), 0.8F, pitch() * 1.1F);
    }
    void tameBy(Player p) {
        this.tame(p);
        var hp = this.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(DogConfig.HEALTH_TAME.get());
        this.setHealth(this.getMaxHealth());
        cmd = C_FOLLOW; act(A_NONE); applyCmd();
        this.level().broadcastEntityEvent(this, (byte) 7);
        p.displayClientMessage(Component.translatable("message.encroach.dog.tamed"), false);
    }
    void applyCmd() {
        this.getNavigation().stop();
        switch (cmd) {
            case C_SIT -> pose2(SIT);
            case C_LIE -> pose2(LIE);
            case C_GUARD -> { pose2(STAND); guardCenter = this.blockPosition(); }
            default -> pose2(STAND);
        }
        this.setOrderedToSit(cmd == C_SIT || cmd == C_LIE);
    }
    /** 사람이 개 사료를 먹는 걸 보면 고개를 갸웃 */
    public void tilt(Player p) { this.getLookControl().setLookAt(p); this.level().broadcastEntityEvent(this, EV_TILT); }

    // ================================================================ 목표들
    LivingEntity ownerLE() { return this.getOwner(); }
    double speed(boolean run) { return (run && canRun() ? DogConfig.RUN.get() : DogConfig.WALK.get()) / Math.max(0.01, this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED)); }
    void moveTo(Vec3 p, boolean run) { this.setSprinting(run && canRun()); this.getNavigation().moveTo(p.x, p.y, p.z, speed(run)); }

    /** 앉아 · 엎드려 · 쓰다듬는 동안 · 먹는 동안 그대로 */
    class StayGoal extends Goal {
        StayGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP)); }
        @Override public boolean canUse() { return holdT > 0 || (isTame() && (cmd == C_SIT || cmd == C_LIE) && act() != A_BARK); }
        @Override public void start() { getNavigation().stop(); }
        @Override public void tick() { if (holdT > 0) holdT--; getNavigation().stop(); if (holdT <= 0 && isTame()) pose2(cmd == C_SIT ? SIT : cmd == C_LIE ? LIE : STAND); }
    }

    /**
     * 적 발견 → 적 쪽으로 달려가(주인 반경 안에서) 적을 보며 짖음. 짖을 때마다 소음(감염체가 몰려옴).
     * 세기: 적과 주인 거리로 0(멀리 · 가끔) ~ 3(주인 코앞 · 맹렬). 3단계면 달려들어 물어뜯음(설정 autoAttack).
     */
    class AlertGoal extends Goal {
        int seek, barkCd, spotCd, biteCd;
        AlertGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (!isTame() || holdT > 0 || ++seek % 10 != 0) return false;
            if (level().getGameTime() < noBarkUntil || level().getGameTime() < calledUntil) return false;
            enemy = findEnemy();
            return enemy != null;
        }
        @Override public boolean canContinueToUse() {
            if (enemy == null || !enemy.isAlive() || enemy.distanceTo(CompanionDogEntity.this) > DogConfig.SENSE.get() + 6) return false;
            if (level().getGameTime() < noBarkUntil) return false;                             // 불렸음 → 짖기 멈춤
            if (cmd == C_GUARD && guardCenter != null && enemy.distanceToSqr(Vec3.atCenterOf(guardCenter)) > Math.pow(DogConfig.GUARD_RADIUS.get() + 6, 2)) return false;
            return true;
        }
        @Override public void start() { pose2(STAND); barkCd = 0; }
        @Override public void stop() { act(A_NONE); barkLevel(0); enemy = null; applyCmd(); setSprinting(false); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            LivingEntity e = enemy, o = ownerLE();
            if (e == null) return;
            getLookControl().setLookAt(e, 40, 40);
            boolean ownerHere = o != null && o.level() == level();
            double eo = ownerHere ? e.distanceTo(o) : 999;
            int lvl = eo <= DogConfig.ATTACK_OWNER_RANGE.get() ? 3 : eo <= DogConfig.LVL2_RANGE.get() ? 2 : eo <= DogConfig.LVL1_RANGE.get() ? 1 : 0;
            barkLevel(lvl);
            boolean attack = lvl == 3 && DogConfig.AUTO_ATTACK.get() || DogConfig.ATTACK.get();
            double leash = DogConfig.BARK_OWNER.get();
            Vec3 spot;
            if ((cmd == C_SIT || cmd == C_LIE) && !attack) spot = null;                      // 앉아 있으면 그 자리에서 짖음
            else if (attack) spot = e.position();                                               // 달려들기
            else if (ownerHere && distanceTo(o) > leash) spot = o.position();                  // 너무 멀어지면 짖으며 주인 쪽으로
            else if (cmd == C_GUARD && guardCenter != null) spot = clampToArea(e.position().add(position().subtract(e.position()).normalize().scale(DogConfig.BARK_KEEP.get())), DogConfig.GUARD_RADIUS.get() - 1);
            else {                                                                              // 적 쪽으로 달려가 일정 거리 앞에 섬
                Vec3 away = position().subtract(e.position()).multiply(1, 0, 1);
                if (away.lengthSqr() < 1e-4) away = new Vec3(1, 0, 0);
                spot = e.position().add(away.normalize().scale(DogConfig.BARK_KEEP.get()));
                if (ownerHere && spot.distanceTo(o.position()) > leash - 2) spot = o.position().add(spot.subtract(o.position()).normalize().scale(leash - 2));
            }
            double toSpot = spot == null ? 0 : position().distanceTo(spot);
            if (spot != null && toSpot > (attack ? 0.8 : 1.4)) moveTo(spot, toSpot > 3 || attack);
            else { getNavigation().stop(); setSprinting(false); }
            boolean arrived = toSpot < 3.5;
            double de = e.distanceTo(CompanionDogEntity.this);
            act(attack && de < 3 ? A_GROWL : (arrived || lvl >= 2) ? A_BARK : A_NONE);
            if (--barkCd <= 0 && (arrived || lvl >= 2)) {                                       // 세기에 따라 짖는 간격 · 크기
                barkCd = new int[]{30, 18, 11, 7}[lvl] + random.nextInt(4);
                boolean grr = attack && de < 3 && random.nextBoolean();
                playSound(grr ? ModSounds.DOG_GROWL.get() : ModSounds.DOG_BARK.get(), 1.0F + 0.2F * lvl, pitch() * (1 + 0.04F * lvl));
                if (!grr) level().broadcastEntityEvent(CompanionDogEntity.this, EV_BARK);
                if (level() instanceof ServerLevel sl && DogConfig.BARK_NOISE.get() > 0) NoiseEvents.emit(sl, position(), DogConfig.BARK_NOISE.get() * (1 + 0.25 * lvl), NoiseEvents.Kind.BARK, CompanionDogEntity.this);
            }
            if (--spotCd <= 0 && o instanceof ServerPlayer sp && !e.getType().is(ModTags.DETECTOR_IMMUNE)) {   // 주인 화면에서만 적 테두리 빛
                spotCd = 40;
                CompoundTag t = new CompoundTag(); t.putString("k", "dog"); t.putInt("id", e.getId()); t.putInt("ticks", DogConfig.SPOT_TICKS.get());
                PacketDistributor.sendToPlayer(sp, new MobPayloads.Data(t));
            }
            if (attack && --biteCd <= 0 && de < 2.0) {                                          // 물어뜯기
                biteCd = DogConfig.BITE_CD.get();
                level().broadcastEntityEvent(CompanionDogEntity.this, EV_BITE);
                e.hurt(damageSources().mobAttack(CompanionDogEntity.this), DogConfig.BITE.get().floatValue());
                e.knockback(0.25, getX() - e.getX(), getZ() - e.getZ());
                playSound(ModSounds.DOG_GROWL.get(), 1.2F, pitch() * 1.1F);
            }
        }
    }
    float pitch() { return SIZE[breedIndex()] < 0.95F ? 1.25F : SIZE[breedIndex()] > 1.05F ? 0.85F : 1.0F; }
    /** 감염체 · 적대 몹 · 적대 PMC. 벽 너머는 소리(12칸)로, 탐지기에 안 잡히는 나흐체러도 냄새로 */
    LivingEntity findEnemy() {
        double R = DogConfig.SENSE.get();
        LivingEntity best = null; double bd = R * R;
        LivingEntity o = ownerLE();
        long now = level().getGameTime();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(R), x -> x.isAlive() && x != this)) {
            boolean foe = InfectedHumanEntity.isInfected(e) || e instanceof Enemy && !(e instanceof PmcEntity)
                    || (e instanceof PmcEntity pm && o instanceof Player op && pm.squad() != null && pm.squad().hostileTo(op, now));
            if (!foe) continue;
            double d = e.distanceToSqr(this);
            if (d >= bd) continue;
            if (!hasLineOfSight(e) && d > 12 * 12) continue;
            if (cmd == C_GUARD && guardCenter != null && e.distanceToSqr(Vec3.atCenterOf(guardCenter)) > Math.pow(DogConfig.GUARD_RADIUS.get(), 2)) continue;
            best = e; bd = d;
        }
        return best;
    }
    Vec3 clampToArea(Vec3 p, double r) {
        Vec3 c = Vec3.atBottomCenterOf(guardCenter);
        Vec3 d = p.subtract(c);
        return d.length() <= r ? p : c.add(d.normalize().scale(r));
    }

    /** 배고픔 · 목마름: 50 아래면 16칸 안(구역이면 구역 안) 그릇으로. 없거나 비면 주인 곁에서 낑낑 · 아주 목마르면 물웅덩이 */
    class NeedsGoal extends Goal {
        BlockPos bowl; boolean water; int t, search;
        NeedsGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (!isTame() || holdT > 0 || cmd == C_SIT || cmd == C_LIE || ++search % 40 != 0) return false;
            if (hunger >= 50 && thirst >= 50) return false;
            water = thirst < hunger;
            bowl = findBowl(water);
            if (bowl == null && water && thirst < 30) bowl = findWater();
            t = 0;
            return true;
        }
        @Override public boolean canContinueToUse() { return t < 400 && (hunger < 95 && !water || thirst < 95 && water) && enemy == null; }
        @Override public void stop() { act(A_NONE); if (pose2() != STAND && cmd != C_SIT && cmd != C_LIE) pose2(STAND); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            t++;
            if (bowl == null) {                                                              // 그릇이 없음 → 주인에게 와서 낑낑
                LivingEntity o = ownerLE();
                if (o != null && o.level() == level() && distanceTo(o) > 3) moveTo(o.position(), distanceTo(o) > 10);
                else { getNavigation().stop(); act(A_WHINE); if (t % 30 == 0) playSound(ModSounds.DOG_WHINE.get(), 1.0F, pitch()); if (o != null) getLookControl().setLookAt(o); }
                if (t > 200) t = 400;
                return;
            }
            Vec3 c = Vec3.atBottomCenterOf(bowl);
            if (position().distanceTo(c) > 1.4) { moveTo(c, false); act(A_NONE); return; }
            getNavigation().stop();
            getLookControl().setLookAt(c.x, c.y, c.z);
            boolean puddle = level().getFluidState(bowl).is(FluidTags.WATER);
            act(water ? A_DRINK : A_EAT);
            if (t % 40 == 0) {                                                               // 40틱마다 1회분
                boolean ok = puddle || PetBowlBlock.take(level(), bowl, water);
                if (!ok) { pose2(SIT); act(A_WHINE); bowl = null; return; }              // 빈 그릇 옆에 앉아 낑낑
                float add = DogConfig.BOWL_FILL.get().floatValue();
                if (water) thirst = Math.min(100, thirst + add); else hunger = Math.min(100, hunger + add);
                playSound(water ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT, 0.6F, 1.3F);
                if (puddle && random.nextDouble() < DogConfig.PUDDLE_SICK.get()) addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));   // 오염된 물: 식중독
            }
        }
        BlockPos findBowl(boolean w) {
            BlockPos me = blockPosition(), best = null; double bd = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(me.offset(-16, -4, -16), me.offset(16, 4, 16))) {
                if (!PetBowlBlock.has(level(), p, w)) continue;
                if (cmd == C_GUARD && guardCenter != null && p.distSqr(guardCenter) > Math.pow(DogConfig.GUARD_RADIUS.get(), 2)) continue;
                double d = p.distSqr(me); if (d < bd) { bd = d; best = p.immutable(); }
            }
            return best;
        }
        BlockPos findWater() {
            BlockPos me = blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(me.offset(-8, -3, -8), me.offset(8, 3, 8)))
                if (level().getFluidState(p).is(FluidTags.WATER) && level().getBlockState(p.above()).isAir()) return p.immutable();
            return null;
        }
    }

    /** 사람 · NPC (개가 경계하는 대상) */
    static boolean human(LivingEntity e) { return e.isAlive() && (e instanceof Player pl && !pl.isSpectator() || e instanceof PmcEntity); }
    LivingEntity nearestHuman(Vec3 at, double r) {
        LivingEntity best = null; double bd = r * r;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(r), CompanionDogEntity::human)) {
            double d = e.distanceToSqr(at); if (d < bd) { bd = d; best = e; }
        }
        return best;
    }
    /** 경계 거리: 신뢰가 쌓일수록 줄어듦 */
    double waryRange() { return Math.max(DogConfig.WARY_MIN.get(), DogConfig.WARY_RANGE.get() - trust * DogConfig.WARY_STEP.get()); }

    /**
     * 떠돌이: 사람 · NPC 가 경계 거리 안에 오면 거리를 벌리고(웅크림, 가까우면 으르렁), 손에 든 사료는 받지 않음.
     * 반려 그릇에 먹을 게 있고 그 둘레에 사람이 없으면 와서 먹음 → 한 번 먹을 때마다 신뢰 +1(물 +0.5) → 다 차면 그릇을 채운 사람에게 길들여짐.
     */
    class StrayGoal extends Goal {
        LivingEntity who; BlockPos bowl; boolean water; int t, check, growlCd;
        StrayGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (isTame() || ++check % 10 != 0) return false;
            who = nearestHuman(position(), waryRange());
            if (who != null) return true;
            bowl = null;
            if (hunger < 95 || thirst < 95) { water = thirst < hunger; bowl = findStrayBowl(water); if (bowl == null) { water = !water; bowl = findStrayBowl(water); } }
            t = 0;
            return bowl != null;
        }
        @Override public boolean canContinueToUse() { return !isTame() && (who != null || bowl != null); }
        @Override public void stop() { act(A_NONE); who = null; bowl = null; setSprinting(false); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            if (tickCount % 10 == 0) who = nearestHuman(position(), waryRange());
            if (who != null) {                                                               // 경계: 거리 벌리기
                bowl = null;
                double d = distanceTo(who), R = waryRange();
                if (d > R + 1.5) { who = null; act(A_NONE); return; }
                getLookControl().setLookAt(who, 30, 30);
                boolean lure = who.getMainHandItem().is(ModItems.DOG_FOOD.get()) || who.getOffhandItem().is(ModItems.DOG_FOOD.get());
                act(d < 4 ? A_GROWL : lure && tickCount % 60 < 25 ? A_SNIFF : A_WARY);
                if (d < R * 0.85 && (getNavigation().isDone() || tickCount % 20 == 0)) {
                    Vec3 away = position().subtract(who.position()).multiply(1, 0, 1);
                    if (away.lengthSqr() < 1e-4) away = new Vec3(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5);
                    moveTo(position().add(away.normalize().scale(R - d + 3)), d < 4);
                } else if (d >= R * 0.85) getNavigation().stop();
                if (d < 4 && --growlCd <= 0) { growlCd = 30; playSound(ModSounds.DOG_GROWL.get(), 0.9F, pitch()); }
                return;
            }
            if (bowl == null) return;
            t++;
            if (!PetBowlBlock.has(level(), bowl, water) || nearestHuman(Vec3.atCenterOf(bowl), DogConfig.EAT_SAFE.get()) != null) { bowl = null; act(A_NONE); return; }
            Vec3 c = Vec3.atBottomCenterOf(bowl);
            if (position().distanceTo(c) > 1.4) { moveTo(c, false); act(t % 80 < 30 ? A_SNIFF : A_WARY); return; }   // 조심스럽게 다가감
            getNavigation().stop();
            getLookControl().setLookAt(c.x, c.y, c.z);
            act(water ? A_DRINK : A_EAT);
            if (t % 40 == 0 && PetBowlBlock.take(level(), bowl, water)) {
                float add = DogConfig.BOWL_FILL.get().floatValue();
                if (water) thirst = Math.min(100, thirst + add); else hunger = Math.min(100, hunger + add);
                playSound(water ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT, 0.6F, 1.3F);
                java.util.UUID by = PetBowlBlock.filler(level(), bowl);
                if (by != null) trustBy = by;
                trust += water ? 0.5F : 1F;
                if (trust >= DogConfig.TAME_TRUST.get()) {
                    Player owner = trustBy != null ? level().getPlayerByUUID(trustBy) : null;
                    if (owner == null) owner = level().getNearestPlayer(CompanionDogEntity.this, 64);
                    if (owner != null) tameBy(owner);
                } else if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.8, getZ(), 2, 0.3, 0.2, 0.3, 0);
                if (!water && thirst < 95 && PetBowlBlock.has(level(), bowl, true)) water = true;
                else if (water && hunger < 95 && PetBowlBlock.has(level(), bowl, false)) water = false;
            }
        }
        BlockPos findStrayBowl(boolean w) {
            BlockPos me = blockPosition(), best = null; double bd = Double.MAX_VALUE;
            int r = DogConfig.STRAY_BOWL_RANGE.get();
            for (BlockPos p : BlockPos.betweenClosed(me.offset(-r, -4, -r), me.offset(r, 4, r))) {
                if (!PetBowlBlock.has(level(), p, w)) continue;
                if (nearestHuman(Vec3.atCenterOf(p), DogConfig.EAT_SAFE.get()) != null) continue;
                double d = p.distSqr(me); if (d < bd) { bd = d; best = p.immutable(); }
            }
            return best;
        }
    }

    /** 따라오기: 절대 텔레포트하지 않음. 3칸↑ 걷기 · 8칸↑ 뛰기 · 64칸↑ 마지막 위치로 가서 냄새로 추적 */
    class RunToOwnerGoal extends Goal {
        int repath;
        RunToOwnerGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (!isTame() || cmd != C_FOLLOW || holdT > 0) return false;
            LivingEntity o = ownerLE();
            if (level().getGameTime() < calledUntil && o != null && o.level() == level()) { lastOwnerPos = o.position(); return distanceTo(o) > 2.5; }
            if (o != null && o.level() == level() && !o.isSpectator()) { lastOwnerPos = o.position(); return distanceTo(o) > 3; }
            return lastOwnerPos != null && position().distanceTo(lastOwnerPos) > 3;
        }
        @Override public boolean canContinueToUse() { return canUse() || getNavigation().isInProgress(); }
        @Override public void stop() { getNavigation().stop(); setSprinting(false); if (act() == A_SNIFF) act(A_NONE); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            LivingEntity o = ownerLE();
            boolean here = o != null && o.level() == level();
            double far = DogConfig.FOLLOW_RANGE.get();
            boolean called = level().getGameTime() < calledUntil;
            if (here && (distanceTo(o) <= far || called)) {
                getLookControl().setLookAt(o, 10, 40);
                if (act() == A_SNIFF) act(A_NONE);
                if (called && distanceTo(o) < 3) calledUntil = 0;
                if (--repath <= 0 || getNavigation().isDone()) {                                // 0.5초마다 경로 다시 (휘슬: 멀면 주인 쪽으로 한 구간씩)
                    repath = 10;
                    Vec3 tgt = o.position();
                    if (distanceTo(o) > far) tgt = position().add(o.position().subtract(position()).normalize().scale(far * 0.8));
                    moveTo(tgt, distanceTo(o) > 8 || called);
                }
                return;
            }
            // 너무 멀거나 다른 곳: 마지막으로 본 자리로 → 거기서 냄새 맡으며 주인 쪽으로 계속
            if (lastOwnerPos == null) return;
            if (position().distanceTo(lastOwnerPos) > 2) { if (--repath <= 0) { repath = 10; moveTo(lastOwnerPos, true); } return; }
            act(A_SNIFF);
            if (here && --repath <= 0) {
                repath = 20;
                Vec3 d = o.position().subtract(position()).multiply(1, 0, 1).normalize().scale(16);
                lastOwnerPos = position().add(d);
                moveTo(lastOwnerPos, false);
            }
        }
    }

    /** 구역 지키기: 정해 준 자리 반경 안에서만 돌아다님 (가끔 냄새 맡기) */
    class GuardAreaGoal extends Goal {
        int wait;
        GuardAreaGoal() { this.setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() { return isTame() && cmd == C_GUARD && guardCenter != null && holdT <= 0 && --wait <= 0; }
        @Override public boolean canContinueToUse() { return !getNavigation().isDone() && cmd == C_GUARD; }
        @Override public void start() {
            wait = 60 + random.nextInt(120);
            double r = DogConfig.GUARD_RADIUS.get();
            Vec3 c = Vec3.atBottomCenterOf(guardCenter);
            Vec3 p = position().distanceTo(c) > r ? c : c.add((random.nextDouble() * 2 - 1) * r * 0.9, 0, (random.nextDouble() * 2 - 1) * r * 0.9);
            act(random.nextInt(3) == 0 ? A_SNIFF : A_NONE);
            moveTo(p, false);
        }
        @Override public void stop() { if (act() == A_SNIFF) act(A_NONE); }
    }

    // ================================================================ 기타
    @Override public boolean isFood(ItemStack s) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob other) { return null; }
    @Override public boolean canMate(Animal o) { return false; }
    @Override protected SoundEvent getAmbientSound() { return isTame() && hunger < 30 ? ModSounds.DOG_WHINE.get() : this.random.nextInt(3) == 0 ? ModSounds.DOG_PANT.get() : null; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.DOG_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.DOG_DEATH.get(); }
    @Override public float getVoicePitch() { return pitch() + (this.random.nextFloat() - 0.5F) * 0.1F; }
    @Override public boolean removeWhenFarAway(double d) { return !isTame() && this.tickCount > 2400 && super.removeWhenFarAway(d); }
    @Override public boolean wantsToAttack(LivingEntity t, LivingEntity owner) { return false; }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance diff, MobSpawnType reason, SpawnGroupData data) {
        RandomSource r = l.getRandom();
        boolean snow = l.getBiome(this.blockPosition()).is(BiomeTags.SPAWNS_SNOW_FOXES) || l.getBiome(this.blockPosition()).value().coldEnoughToSnow(this.blockPosition());
        int[] w = {DogConfig.W_JINDO_WHITE.get(), DogConfig.W_JINDO_YELLOW.get(), DogConfig.W_HUSKY.get() * (snow ? 3 : 1), DogConfig.W_RETRIEVER.get(), DogConfig.W_BEAGLE.get()};
        int sum = 0; for (int x : w) sum += x;
        int pick = 0;
        if (sum > 0) { int k = r.nextInt(sum); while (k >= w[pick]) { k -= w[pick]; pick++; } }
        this.entityData.set(BREED, pick);
        var hp = this.getAttribute(Attributes.MAX_HEALTH); if (hp != null) hp.setBaseValue(DogConfig.HEALTH.get());
        this.setHealth(this.getMaxHealth());
        hunger = 50 + r.nextInt(30); thirst = 50 + r.nextInt(30);
        return super.finalizeSpawn(l, diff, reason, data);
    }
    public static boolean spawnRule(EntityType<CompanionDogEntity> t, ServerLevelAccessor l, MobSpawnType reason, BlockPos p, RandomSource r) {
        return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), net.minecraft.core.Direction.UP) && l.getRawBrightness(p, 0) > 6;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Breed", breedIndex()); t.putInt("Cmd", cmd); t.putFloat("Hunger", hunger); t.putFloat("Thirst", thirst); t.putFloat("Trust", trust);
        if (trustBy != null) t.putUUID("TrustBy", trustBy);
        if (guardCenter != null) t.putLong("Guard", guardCenter.asLong());
        if (lastOwnerPos != null) { t.putDouble("LastX", lastOwnerPos.x); t.putDouble("LastY", lastOwnerPos.y); t.putDouble("LastZ", lastOwnerPos.z); }
    }
    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        this.entityData.set(BREED, t.getInt("Breed")); cmd = t.getInt("Cmd");
        if (t.contains("Hunger")) { hunger = t.getFloat("Hunger"); thirst = t.getFloat("Thirst"); }
        trust = t.getFloat("Trust"); if (t.hasUUID("TrustBy")) trustBy = t.getUUID("TrustBy");
        if (t.contains("Guard")) guardCenter = BlockPos.of(t.getLong("Guard"));
        if (t.contains("LastX")) lastOwnerPos = new Vec3(t.getDouble("LastX"), t.getDouble("LastY"), t.getDouble("LastZ"));
        if (isTame()) applyCmd();
    }
}

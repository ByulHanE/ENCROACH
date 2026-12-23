package com.example.encroach.entity.blackdivision;

import com.encroach.tacgear.client.mob.BdPiece;
import com.encroach.tacgear.gear.BdLoot;
import com.encroach.tacgear.registry.ModItems;
import com.example.encroach.client.renderer.BdGearWearer;
import com.example.encroach.voice.VoiceLines;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import com.tacz.guns.api.entity.IGunOperator;
import com.example.encroach.entity.npc.PmcEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * 블랙 디비전 사람 NPC 공통(웨지 · 경호원) — 변이체 아님(감염 태그 넣지 말 것).
 * 몬스터 담당이 만든 것: 애니메이션 상태 · 음성 · TacGear 장비 · <b>시체 상태 · 파밍창 연결</b>(택기어 `몹담당에게_파밍창연결.md` 나안).
 * 전투 AI(6차, 몬스터 담당): {@link BdCombatGoal} — 초인적 반응 · 머리 조준 · 공격적 피킹 · 달리며 사격 · 섬광/최루탄 → 분대 러시 · 연막에 약함.
 * 표적: 플레이어 · 감염체(태그 encroach:infected) · <b>아르케 제약 용병(ACR) · 국가 진영(STATE: 경찰 · 진압 경찰 · 군인)</b> · 때린 상대(아군 제외).
 * 블랙 디비전은 아르케 제약 직속이라 같은 회사 용병과도 적대(사용자 2026-12-20). 시민 · 상인 · 갱단 등 다른 진영은 먼저 쏘지 않음. 경호원은 표적이 없으면 웨지 곁을 지킴.
 *
 * <h3>시체(사용자 결정: 파밍창 · 확률 없이 입은 그대로 · 현실 7분)</h3>
 * 죽을 피해를 받으면 실제로 죽지 않고 시체 상태가 됨: 체력 1 로 남고 · AI 목표를 모두 뺌 · 맞지 않음 · 누운 사망 동작 유지 · 8400틱 뒤 사라짐(장비도 같이).
 * 시체 우클릭 → {@code BdLoot.open} (4.5블록 안, 택기어 창). 바닥에 떨어뜨리는 것 없음. /kill 은 바로 지움.
 */
public abstract class BlackDivisionNpc extends PathfinderMob implements BdGearWearer {
    public static final int CORPSE_TICKS = 8400;   // 현실 7분

    private static final EntityDataAccessor<Boolean> CORPSE = SynchedEntityData.defineId(BlackDivisionNpc.class, EntityDataSerializers.BOOLEAN);
    /** 유지형 동작: 1 달리기 · 2 조준 · 4 린 왼쪽 · 8 린 오른쪽 */
    private static final EntityDataAccessor<Byte> HOLD = SynchedEntityData.defineId(BlackDivisionNpc.class, EntityDataSerializers.BYTE);
    /** 시체에 남은 파밍 장비: 1 헬멧 · 2 마스크 · 4 캐리어 (그리기용) */
    private static final EntityDataAccessor<Byte> GEAR = SynchedEntityData.defineId(BlackDivisionNpc.class, EntityDataSerializers.BYTE);
    private static final int RUN = 1, AIM = 2, LEAN_L = 4, LEAN_R = 8;

    /** 한 번 동작 — 엔티티 이벤트 번호 = 70 + 순서 */
    public static final List<String> ONE_SHOT = List.of("fire", "reload", "throw", "melee", "hurt", "signal", "taunt_laugh", "heal", "cough", "jam_clear", "inspect");
    private static final byte EVENT_BASE = 70;

    public final AnimationState idleState = new AnimationState(), runState = new AnimationState(), aimState = new AnimationState(),
            fireState = new AnimationState(), leanLeftState = new AnimationState(), leanRightState = new AnimationState(),
            reloadState = new AnimationState(), throwState = new AnimationState(), meleeState = new AnimationState(),
            hurtState = new AnimationState(), deathState = new AnimationState(), signalState = new AnimationState(),
            tauntLaughState = new AnimationState(), healState = new AnimationState(), coughState = new AnimationState(),
            jamClearState = new AnimationState(), inspectState = new AnimationState();

    /** 감염체 태그 — 블랙 디비전은 감염체도 쏨 */
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> INFECTED = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("encroach", "infected"));
    /**
     * 보스 부대 태그 — 보스와 그 경호원(엔티티 종류가 따로 있는 것). 사용자 2026-12-20: "각 보스는 서로 대립한다(경호원도 포함)".
     * 지금: 블랙 디비전 웨지 · 경호원. 비다(Vida)는 PmcEntity 진영 BOSS 로 따로 봄. 새 보스 · 경호원은 이 태그에 넣으면 됨.
     */
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("encroach", "bosses"));

    /** 전투 상태(BdCombatGoal · BdSquad 가 씀) */
    public long rushUntil, lastGrenade = -1000, combatEndAt = -1;
    /** 몹 자체 예비탄(4.6×30) — 파밍용 캐리어 안 탄과 따로. 탄창 6개 */
    public int reserveRounds = BlackDivisionLoadout.MAG_SIZE * 6;
    /**
     * 탄 소모 규칙(사용자 2026-12-20): 플레이어를 발견하기 전까지는 탄을 무한으로 씀 — 재장전해도 예비탄이 줄지 않음.
     * 플레이어를 표적으로 잡는 순간(직접 봄 · 맞음 · 분대가 알려 줌) true, 그 뒤로는 예비탄이 실제로 줄어듦. 저장됨.
     */
    public boolean sawPlayer;
    private boolean gunDrawn;

    private int corpseAge;
    private boolean killing;
    private boolean firstClientTick = true;

    protected BlackDivisionNpc(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /** 음성 화자 ID(상황 연결표 assets/encroach/voice_maps/&lt;화자&gt;.json) — 없으면 말하지 않음 */
    protected abstract String voiceSpeaker();

    /** 살아 있을 때 그릴 TacGear 장비(웨지 = 전부 · 경호원 = 점퍼 뺌) */
    protected abstract Set<BdPiece> fullGear();

    // ───────────────────────────── 동기화 · 저장
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CORPSE, false);
        builder.define(HOLD, (byte) 0);
        builder.define(GEAR, (byte) 7);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("BdCorpse", isCorpse());
        tag.putInt("BdCorpseAge", corpseAge);
        tag.putInt("BdReserve", reserveRounds);
        tag.putBoolean("BdSawPlayer", sawPlayer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("BdCorpse")) { this.entityData.set(CORPSE, true); stripGoals(); this.refreshDimensions(); }
        corpseAge = tag.getInt("BdCorpseAge");
        if (tag.contains("BdReserve")) reserveRounds = tag.getInt("BdReserve");
        sawPlayer = tag.getBoolean("BdSawPlayer");
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new BdCombatGoal(this));
        this.goalSelector.addGoal(5, new BdFollowLeaderGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, BlackDivisionNpc.class));
        // 초인적 반응: 2틱마다 찾음 · 시야는 연막을 못 뚫음(BdVision)
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 2, false, false, e -> BdVision.canSee(this, e)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
                e -> isEnemy(e) && BdVision.canSee(this, e)));
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, spawnType, data);
        BlackDivisionLoadout.equip(this);   // MP7A1 · MK23 · M53A1(머리 칸) · 파밍 장비 · 캐리어 안 물건
        return out;
    }

    /** 몹 중 적: 감염체 · 아르케 용병(ACR) · 국가 진영(STATE) · 다른 보스와 그 경호원(비다 등) */
    public static boolean isEnemy(LivingEntity e) {
        if (e == null || !e.isAlive() || e instanceof BlackDivisionNpc) return false;
        if (e.getType().is(INFECTED)) return true;
        if (isBossUnit(e)) return true;
        return e instanceof PmcEntity p && (p.role.faction == PmcEntity.Faction.ACR || p.role.faction == PmcEntity.Faction.STATE);
    }

    /**
     * 보스 부대(보스 · 경호원)인지 — 살아 있고 시체가 아닌 것만. 다른 보스 쪽 코드에서도 부름:
     * 비다 {@code Vida.foe} · {@code PmcEntity.enemyOf} 에 "{@code if (e != self && BlackDivisionNpc.isBossUnit(e)) return true;}".
     * 같은 부대끼리 빼는 건 부르는 쪽이 함(블랙 디비전은 {@link #isEnemy} 에서 BlackDivisionNpc 를 먼저 뺌).
     */
    public static boolean isBossUnit(LivingEntity e) {
        if (e == null || !e.isAlive()) return false;
        if (e instanceof BlackDivisionNpc bd) return !bd.isCorpse();
        if (e instanceof PmcEntity p) return p.role.faction == PmcEntity.Faction.BOSS;
        return e.getType().is(BOSSES);
    }

    /** 플레이어를 표적으로 잡으면 탄 무한 끝(분대 알림 · 피격 반격도 setTarget 을 거침) */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target);
        if (target instanceof Player p && !p.isCreative() && !p.isSpectator() && !sawPlayer && !this.level().isClientSide) sawPlayer = true;
    }

    /** 탄 무한 상태인지 — 플레이어를 아직 못 봄 */
    public boolean infiniteAmmo() { return !sawPlayer; }

    // ───────────────────────────── 시체
    public boolean isCorpse() { return this.entityData.get(CORPSE); }

    @Override
    public void setHealth(float health) {
        if (health <= 0.0F && !killing && !this.level().isClientSide && this.tickCount > 0 && !isCorpse()) {
            super.setHealth(1.0F);
            becomeCorpse();
            return;
        }
        super.setHealth(health);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isCorpse()) return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
        Entity by = source.getEntity();
        if (by instanceof BlackDivisionNpc && by != this && !this.level().isClientSide) say("friendly_fire", true);   // 아군 총에 맞음 → "사격 중지!" (반격은 안 함)
        boolean hit = super.hurt(source, amount);
        if (hit && !isCorpse() && !this.level().isClientSide) {
            playMotion("hurt");
            if (this.getRandom().nextFloat() < 0.35F) say(this.getRandom().nextBoolean() ? "groan" : "hit_expletive");
        }
        return hit;
    }

    /** /kill · 공허 등: 시체를 거치지 않고 바로 지움 */
    @Override
    public void kill() {
        killing = true;
        this.discard();
    }

    protected void becomeCorpse() {
        if (isCorpse()) return;
        say("critical_injury", true);
        if (!this.level().isClientSide) {
            List<BlackDivisionNpc> squad = BdSquad.members(this);
            if (!squad.isEmpty()) squad.get(this.getRandom().nextInt(squad.size())).say("ally_down", true);
        }
        BdLoot.fillStandard(this, this.getMainHandItem(), net.minecraft.world.item.ItemStack.EMPTY);   // 혹시 비어 있으면 채움(이미 든 칸은 그대로)
        this.entityData.set(CORPSE, true);
        this.entityData.set(HOLD, (byte) 0);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
        stripGoals();
        this.corpseAge = 0;
        this.refreshDimensions();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isCorpse()) {
            if (player instanceof ServerPlayer sp) BdLoot.open(sp, this);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /** 시체: 목표(goal)를 모두 빼서 AI 를 멈춤 — NoAI 를 쓰지 않는 까닭: NoAI 면 공중에서 죽은 시체가 떨어지지 않음 */
    private void stripGoals() {
        this.goalSelector.removeAllGoals(g -> true);
        this.targetSelector.removeAllGoals(g -> true);
    }

    /** 시체는 걷기 · 점프 입력이 없음(중력 · 밀림은 그대로) */
    @Override
    protected boolean isImmobile() { return isCorpse() || super.isImmobile(); }

    @Override
    public boolean isPushable() { return !isCorpse() && super.isPushable(); }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return isCorpse() ? EntityDimensions.scalable(1.4F, 0.5F) : super.getDefaultDimensions(pose);   // 누운 시체 — 우클릭 · 파밍 범위
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (CORPSE.equals(key)) this.refreshDimensions();
    }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    // ───────────────────────────── 매 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientAnim(); return; }
        if (!gunDrawn && !isCorpse() && this.tickCount > 5) {                 // TaCZ: 총을 '꺼낸' 상태여야 쏠 수 있음
            gunDrawn = true;
            IGunOperator.fromLivingEntity(this).draw(this::getMainHandItem);
        }
        if (!isCorpse()) {
            long now = this.level().getGameTime();
            if (combatEndAt > 0 && now >= combatEndAt) { combatEndAt = -1; if (this.getTarget() == null) say("combat_end"); }
            if (this.getTarget() == null && this.getRandom().nextInt(2400) == 0)   // 평상시 혼잣말 · 보고
                say(switch (this.getRandom().nextInt(4)) { case 0 -> "standby_report"; case 1 -> "search_mutter"; case 2 -> "breath"; default -> "sigh"; });
        }
        if (isCorpse()) {
            if (++corpseAge >= CORPSE_TICKS) { this.discard(); return; }
            if ((this.tickCount & 7) == 0) {
                var h = BdLoot.of(this);
                byte g = (byte) ((h.getStackInSlot(BdLoot.HELMET).isEmpty() ? 0 : 1) | (h.getStackInSlot(BdLoot.MASK).isEmpty() ? 0 : 2) | (h.getStackInSlot(BdLoot.CARRIER).isEmpty() ? 0 : 4));
                if (g != this.entityData.get(GEAR)) this.entityData.set(GEAR, g);
            }
        }
    }

    private void clientAnim() {
        if (isCorpse()) {
            if (!deathState.isStarted()) deathState.start(firstClientTick ? this.tickCount - 200 : this.tickCount);   // 이미 시체로 불러오면 누운 자세부터
            firstClientTick = false;
            return;
        }
        firstClientTick = false;
        deathState.stop();
        idleState.startIfStopped(this.tickCount);
        byte h = this.entityData.get(HOLD);
        hold(runState, (h & RUN) != 0);
        hold(aimState, (h & AIM) != 0);
        hold(leanLeftState, (h & LEAN_L) != 0);
        hold(leanRightState, (h & LEAN_R) != 0);
    }

    private void hold(AnimationState s, boolean on) {
        if (on) s.startIfStopped(this.tickCount); else s.stop();
    }

    @Override
    public void handleEntityEvent(byte id) {
        int i = id - EVENT_BASE;
        if (i >= 0 && i < ONE_SHOT.size()) { state(ONE_SHOT.get(i)).start(this.tickCount); return; }
        super.handleEntityEvent(id);
    }

    private AnimationState state(String n) {
        return switch (n) {
            case "fire" -> fireState; case "reload" -> reloadState; case "throw" -> throwState; case "melee" -> meleeState;
            case "hurt" -> hurtState; case "signal" -> signalState; case "taunt_laugh" -> tauntLaughState; case "heal" -> healState;
            case "cough" -> coughState; case "jam_clear" -> jamClearState; default -> inspectState;
        };
    }

    // ───────────────────────────── 서버 API (업로드 담당의 전투 AI 가 부름)
    /** 한 번 동작 시작(서버): fire · reload · throw · melee · hurt · signal · taunt_laugh · heal · cough · jam_clear · inspect. 이벤트 틱은 *Animations 의 *_TICK 상수 */
    public void playMotion(String name) {
        int i = ONE_SHOT.indexOf(name);
        if (i >= 0 && !this.level().isClientSide) this.level().broadcastEntityEvent(this, (byte) (EVENT_BASE + i));
    }

    public void setRunning(boolean on) { setHold(RUN, on); }
    public void setAiming(boolean on) { setHold(AIM, on); }
    /** 피킹: -1 왼쪽 · 0 없음 · 1 오른쪽 (방향은 좌우 엄폐 블록 규칙 — 적용안내 3장) */
    public void setLean(int dir) { setHold(LEAN_L, dir < 0); setHold(LEAN_R, dir > 0); }

    private void setHold(int bit, boolean on) {
        byte h = this.entityData.get(HOLD);
        byte n = (byte) (on ? h | bit : h & ~bit);
        if (n != h) this.entityData.set(HOLD, n);
    }

    /** 대사(서버): 상황 연결표에서 무작위로 말하고 붙은 한 번 동작도 시작. 기침은 머리 칸에 방독면이 있으면 생략(사용자 확정). */
    public boolean say(String situation) { return say(situation, false); }

    public boolean say(String situation, boolean force) {
        if (isCorpse() && !force) return false;
        if (("cough".equals(situation)) && this.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.GAS_MASK_M53.get())) return false;
        return VoiceLines.say(this, voiceSpeaker(), situation, force).map(line -> {
            for (String m : line.motions()) playMotion(m);   // 유지형(aim · run · lean)은 AI 가 직접 켬 — playMotion 이 무시
            return true;
        }).orElse(false);
    }

    // ───────────────────────────── 그리기(TacGear 장비 층)
    @Override
    public Set<BdPiece> bdPieces() {
        Set<BdPiece> s = EnumSet.copyOf(fullGear());
        if (isCorpse()) {
            byte g = this.entityData.get(GEAR);
            if ((g & 1) == 0) s.remove(BdPiece.HELMET);
            if ((g & 2) == 0) s.remove(BdPiece.GAS_MASK);
            if ((g & 4) == 0) s.remove(BdPiece.CARRIER);
        }
        return s;
    }

    // ───────────────────────────── 모델 Animated (웨지 · 경호원 모델 인터페이스와 이름이 같음)
    public AnimationState idleState() { return idleState; }
    public AnimationState runState() { return runState; }
    public AnimationState aimState() { return aimState; }
    public AnimationState fireState() { return fireState; }
    public AnimationState leanLeftState() { return leanLeftState; }
    public AnimationState leanRightState() { return leanRightState; }
    public AnimationState reloadState() { return reloadState; }
    public AnimationState throwState() { return throwState; }
    public AnimationState meleeState() { return meleeState; }
    public AnimationState hurtState() { return hurtState; }
    public AnimationState deathState() { return deathState; }
    public AnimationState signalState() { return signalState; }
    public AnimationState tauntLaughState() { return tauntLaughState; }
    public AnimationState healState() { return healState; }
    public AnimationState coughState() { return coughState; }
    public AnimationState jamClearState() { return jamClearState; }
    public AnimationState inspectState() { return inspectState; }
}

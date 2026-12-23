package com.example.encroach.entity.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.compat.LrPmc;
import com.example.encroach.compat.ZcGear;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 아르케 격리대응단(ACR) 대원 — 아르케 제약(정부와 결탁한 거대 제약 기업, 이 재앙을 일으킨 실험의 주인)이 고용한 PMC.
 * 감염체도 플레이어도 적. 통제된 분대 단위로 움직임.
 *
 * 장비: ZeroContact 헬멧+방탄복(세트) · 마스크 · 리그 · 배낭 · 판 · 전투복 · 완장 (죽어도 안 떨굼)
 *       TaCZ 총(병과별 여러 종, 부착물 무작위) · LesRaisins 수류탄(M67·RGN·섬광·연막)과 의약품
 * 행동:
 *  - 평소: 총을 낮춰 들고 고개를 좌우로 돌리며 경계 이동
 *  - 적 발견: 적을 바라본 채 천천히 뒷걸음질치며 사격 → 이후 병과 자리로 (적을 계속 바라보며 옆걸음)
 *  - 플레이어: 가두리 포위(넓게 → 점점 조임, 틈은 감염체 많은 쪽) / 감염체: 가차 없이
 *  - 수류탄: 엄폐 뒤 적엔 M67, 보이는 무리엔 RGN, 돌입 전 섬광(산탄수), 구출·후퇴할 땐 연막
 *  - 섬광 맞으면 눈 가리고 휘청, 연막 속에서 방독면 없으면 기침하며 빠져나옴
 *  - 치료: 엄호해 줄 동료가 근처에 있거나 적이 멀 때만 — 많이 다치면 CAR, 덜 다치면 AI-2,
 *          중독·쇠약 → 아목시실린, 둔화·실명류 → 이부프로펜, 불 → 바셀린, 폭발 뒤 통증 → 금성 연고
 *  - 빈사(체력 27% 아래에서 낮은 확률): 쓰러져 도움 요청 → 가까운 동료가 달려와 들쳐 업거나(안전할 때) 끌고(적이 가까울 때)
 *    엄폐된 곳으로 옮겨 혈액팩 수혈 → 일어남. 그동안 나머지는 엄호 사격.
 */
public class PmcEntity extends Monster {
    /** 세력: ACR(아르케 PMC — 모두에게 적대) / STATE(국가 — 경찰·방역군·시민, 플레이어와 중립, ACR·감염체와 적대) */
    public enum Faction { ACR, STATE, GANG, CROW, WHEEL, FANG, VIGIL, BOSS }   // BOSS = 단독 보스 (12/13 비다): 무리 없음 · 자기 구역에 들어온 모두와 적      // CROW = 까마귀 우편 정보상 (12/11): 아무와도 싸우지 않음 · WHEEL = 갱단 '녹슨 바퀴' (12/12, 잿빛 이빨과도 적)

    /** 체력: 모든 NPC 15 (요구 #289 — 플레이어 부위 체력에 가깝게. 부위 = 15 × 머리 0.35 · 흉부 0.7 …) */
    public enum Role {
        RIFLEMAN(Faction.ACR, "acr", 4, 15, "tacz:hk416d", 30, 12, 28), SHOTGUNNER(Faction.ACR, "acr", 4, 15, "tacz:m1014", 6, 3, 9),
        SNIPER(Faction.ACR, "acr", 4, 15, "tacz:ai_awp", 5, 26, 56), PURIFIER(Faction.ACR, "acr", 4, 15, null, 0, 2, 6),
        POLICE(Faction.STATE, "state", 4, 15, "tacz:glock_17", 17, 4, 16), POLICE_RIOT(Faction.STATE, "state", 4, 15, "tacz:m870", 5, 3, 9),
        SOLDIER(Faction.STATE, "state", 4, 15, "tacz:m16a4", 30, 10, 26), SOLDIER_MG(Faction.STATE, "state", 4, 15, "tacz:m249", 75, 10, 28),
        CITIZEN(Faction.STATE, "state", 12, 15, null, 0, 0, 0),
        TRADER(Faction.STATE, "state", 3, 15, null, 0, 0, 0),
        // ---- 갱단 '잿빛 이빨' (12/11): 스킨은 textures/entity/gang/ash_teeth/<look>_<번호>.png (GangLook) · 총 = 모드 사제 총, 근접 = LR 근접무기
        GANG_LEADER(Faction.GANG, "gang", 2, 15, "encroach_gun:pk9", 20, 5, 16), GANG_GUNNER(Faction.GANG, "gang", 6, 15, "encroach_gun:pk9", 20, 5, 16),
        GANG_RUSHER(Faction.GANG, "gang", 2, 15, "encroach_gun:pipe_shotgun", 2, 2, 7), GANG_MELEE(Faction.GANG, "gang", 6, 15, null, 0, 0, 3),
        GANG_DECOY(Faction.GANG, "gang", 2, 15, null, 0, 0, 3),
        // ---- 갱단 '까마귀 우편' 정보상 (12/11): 사용자 스킨 5종 textures/entity/gang/crow_post/crow_0..4.png · 맨손(까마귀 단말기는 CrowTerminalLayer)
        CROW(Faction.CROW, "gang/crow_post", 5, 15, null, 0, 0, 0),
        // ---- 갱단 '녹슨 바퀴' 도로 갈취단 (12/12 모델 단계): 스킨 textures/entity/gang/rusty_wheel/<look>_<번호>.png (WheelLook) · 덧붙는 상자 WheelGearLayer
        WHEEL_LEADER(Faction.WHEEL, "gang/rusty_wheel", 1, 15, "encroach_gun:pk9", 20, 5, 16), WHEEL_GUNNER(Faction.WHEEL, "gang/rusty_wheel", 2, 15, "encroach_gun:pk9", 20, 5, 16),
        WHEEL_TOOL(Faction.WHEEL, "gang/rusty_wheel", 2, 15, null, 0, 0, 3), WHEEL_SNIPER(Faction.WHEEL, "gang/rusty_wheel", 1, 15, "encroach_gun:pr7", 1, 26, 56),
        // ---- 갱단 '굶주린 송곳니' 교외 사냥꾼 (12/12 모델 단계): 스킨 textures/entity/gang/hungry_fang/<look>_<번호>.png (FangLook) · 덧붙는 상자 FangGearLayer · FANG = 다른 갱단과도 적
        FANG_LEADER(Faction.FANG, "gang/hungry_fang", 1, 15, null, 0, 0, 4), FANG_BEATER(Faction.FANG, "gang/hungry_fang", 2, 15, null, 0, 0, 4),
        FANG_TRAPPER(Faction.FANG, "gang/hungry_fang", 2, 15, null, 0, 0, 3), FANG_SHOOTER(Faction.FANG, "gang/hungry_fang", 1, 15, "encroach_gun:pipe_shotgun", 2, 2, 8),
        // ---- 갱단 '비질리아' 종말 이교도 (12/12 모델 단계): 스킨 textures/entity/gang/vigilia/<look>_<번호>.png (VigiliaLook) · 덧붙는 상자 VigiliaGearLayer · 방탄복 없음
        // 2판 (12/12): 보스(사제) + 신도 — 안내 · 사슬 · 그 밖 셋 다 같은 검은 가면 6가지 (variants = 가면 번호, VigiliaLook "follower")
        VIGIL_PRIEST(Faction.VIGIL, "gang/vigilia", 1, 18, null, 0, 0, 3), VIGIL_GUIDE(Faction.VIGIL, "gang/vigilia", 6, 15, null, 0, 0, 3),
        VIGIL_KEEPER(Faction.VIGIL, "gang/vigilia", 6, 15, null, 0, 0, 3), VIGIL_FOLLOWER(Faction.VIGIL, "gang/vigilia", 6, 15, null, 0, 0, 3),
        // ---- 단독 보스 '비다' (12/13 모델 단계): 대형몰의 주인 · 스킨 textures/entity/boss/boss_vida_0.png (사용자 원본 그대로) · 헬멧 B = BossHelmetLayer · RPK-16 · 부위 체력 890 (기획표 tools/mobdocs/boss_mall)
        BOSS_VIDA(Faction.BOSS, "boss", 1, 890, "encroach_gun:rpk16", 60, 12, 60);          // 상인: 0 = 대피소 배급 담당, 1 = 떠돌이 고물상, 2 = 캐러밴 상인 (장터 이벤트로만)
        public final Faction faction; public final String dir; public final int variants; final double hp;
        final String gun; final int mag; final double near, far;
        Role(Faction f, String dir, int variants, double hp, String gun, int mag, double near, double far) {
            this.faction = f; this.dir = dir; this.variants = variants; this.hp = hp; this.gun = gun; this.mag = mag; this.near = near; this.far = far;
        }
        public boolean pistol() { return this == POLICE; }
        public boolean shotgun() { return this == SHOTGUNNER || this == POLICE_RIOT || this == GANG_RUSHER; }
        public boolean armedState() { return faction == Faction.STATE && this != CITIZEN && this != TRADER; }
    }

    private static final EntityDataAccessor<Boolean> AIMING = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLAMING = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PANIC = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.BOOLEAN);
    // 캐러밴 상인: 배낭을 땅에 내려놓았는지 · 놓은 자리 · 방향 (렌더러가 그 자리에 그림)
    private static final EntityDataAccessor<Boolean> PACK_DOWN = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<org.joml.Vector3f> PACK_POS = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> PACK_YAW = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.FLOAT);
    // 캐러밴 상인: 방독면을 썼는지 (12/11 — 길 위 · 위험할 때 씀, 캠프에서 평온하면 벗어 목에 검. 대사 목소리도 이에 맞춰 바뀜)
    private static final EntityDataAccessor<Boolean> MASK = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.BOOLEAN);
    // 갱단 (12/11): 덧붙는 상자 비트(GangLook) · 자세 0 평소 · 1 난사 · 2 근접 대기 · 3 달려들기 · 4 흩어짐
    private static final EntityDataAccessor<Integer> GEAR = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GPOSE = SynchedEntityData.defineId(PmcEntity.class, EntityDataSerializers.INT);

    /** 시민 성격: 겁 많음(도망·웅크림) / 보통(도망, 몰리면 반격) / 용감(맞서 싸움) / 다혈질(오래 쫓고 주변 시민까지 부름) / 겁에 질림(항복) / 무장(권총으로 반격) */
    public enum Personality { TIMID, NORMAL, BRAVE, HOTHEAD, FEARFUL, ARMED }
    public Personality personality = Personality.NORMAL;
    /** 공통 바탕 (12/11): 감각 · 기억 · 사기 · 개인 성향 5수치 — NpcMind */
    public final NpcMind mind = new NpcMind();
    LivingEntity angerTarget, fleeFrom;
    long angerUntil, fleeUntil, surrenderUntil;
    private int greetCd, punchCd, hitsTaken, screamCd;
    LivingEntity punchTarget;
    public UUID follow;                                       // 피난민: 따라가는 호위 병사 / 구조 대상: 따라가는 플레이어
    public UUID rescueFor;                                    // 구조 의뢰 대상이면 의뢰한 플레이어
    public final java.util.List<com.example.encroach.econ.Trades.Offer> offers = new java.util.ArrayList<>();
    public long offersDay = -1;
    Player tradePartner; public long tradeUntil;

    public final Role role;
    UUID squadId;
    int slot;
    Gang.Brain brain;                                                           // 갱단 판단 (비질리아가 무리 안 서로의 기습 여부를 봄, 12/12)
    BlockPos home;
    int theme = -1;
    int mag;
    private ItemStack gun = ItemStack.EMPTY;                  // 수류탄·약을 손에 들 때 잠시 빼 둔 총
    int[] nades = new int[4];                                 // M67, RGN, 섬광, 연막
    int[] meds = new int[10];                                 // AI-2, CAR, 혈액팩, 아목시실린, 이부프로펜, 금성 연고, 바셀린, 붕대(7), 지혈(8: 지혈대 · 주입기), 부목(9) — 7~9 요구 #304

    // 진행 상태
    int actionT;                                              // 서버: 지금 동작 몇 틱째
    private int clientStart;                                  // 클라: 동작이 바뀐 시각(tickCount)
    int shotsInRow, lastShotTick;                            // 연사 반동 누적 (NpcAim)
    private boolean taczAiming;                               // TaCZ 쪽 정조준 상태
    int burst, fireCd, reloadT, laserT, flameT, voiceCd, healCd, nadeCd, contactT, unseenT, clearT, bleedT, coughCd;
    private Vec3 throwTo; private String throwId; private double throwLob;
    private String medId; private boolean explodedRecently;
    LivingEntity lastTarget;
    // 구출: 구조대원 ↔ 환자 짝
    PmcEntity buddy;
    Vec3 rescueDest;
    int rescueStage, rescueT;
    private Path dragPath;
    private boolean needSquad; boolean gunReady;
    private int failShots;

    public PmcEntity(EntityType<? extends Monster> type, Level level, Role role) {
        super(type, level);
        this.role = role;
        this.lookControl = new PmcLook(this);                                       // 위 · 아래를 끝까지 봄 (12/12)
        this.xpReward = 12;
        for (EquipmentSlot s : EquipmentSlot.values()) this.setDropChance(s, 0.0F);   // 장비는 절대 안 떨굼
    }

    public static AttributeSupplier.Builder createAttributes() { return createAttributes(Role.RIFLEMAN); }

    public static AttributeSupplier.Builder createAttributes(Role r) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, r.hp)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, r.faction == Faction.VIGIL ? 0.42 : r == Role.BOSS_VIDA ? 0.34 : 0.3)   // 비질리아: 매우 빠름 (12/12) · 비다: 곧장 빠르게 (12/13)
                .add(Attributes.FOLLOW_RANGE, r == Role.BOSS_VIDA ? 300.0 : 64.0)   // 비다: 경계 시야 300칸 (12/13)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(AIMING, false);
        b.define(FLAMING, false);
        b.define(ACTION, 0);
        b.define(VARIANT, 0);
        b.define(PANIC, false);
        b.define(PACK_DOWN, false);
        b.define(PACK_POS, new org.joml.Vector3f());
        b.define(PACK_YAW, 0F);
        b.define(MASK, true);
        b.define(GEAR, 0);
        b.define(GPOSE, 0);
    }

    /** 그리기용 기본 자세 이름 (PmcPose.base) */
    /** 시민·상인 (비무장 민간인) */
    public boolean civilian() { return role == Role.CITIZEN || role == Role.TRADER; }
    /** 갱단 (12/11) */
    public boolean gang() { return role.faction == Faction.GANG || role.faction == Faction.WHEEL || role.faction == Faction.FANG || role.faction == Faction.VIGIL; }
    /** 갱단 '녹슨 바퀴' (12/12) — 갱단 동작 · 두뇌는 잿빛 이빨과 같이 쓰고, 겉모습만 따로 (WheelLook · WheelGearLayer) */
    public boolean wheel() { return role.faction == Faction.WHEEL; }
    /** 갱단 '굶주린 송곳니' (12/12) — 겉모습만 따로 (FangLook · FangGearLayer), 사냥 AI 는 AI 단계 */
    public boolean fang() { return role.faction == Faction.FANG; }
    /** 갱단 '비질리아' (12/12) — 겉모습만 따로 (VigiliaLook · VigiliaGearLayer), 쉼터 방송 AI 는 AI 단계 */
    public boolean vigil() { return role.faction == Faction.VIGIL; }
    /** 단독 보스 (12/13 비다) — 분대 · 병사 두뇌를 안 씀 (Vida.Brain) */
    public boolean boss() { return role.faction == Faction.BOSS; }
    /** 까마귀 우편 정보상 (12/11) — 싸우지 않음, 공격받으면 연막 · 사라짐 (Crow) */
    public boolean crow() { return role == Role.CROW; }
    /** 까마귀: 만남 상태 (Crow.State — 서버만, 저장 안 함: 다시 불러오면 떠남) */
    public Crow.State crowSt;
    /** 갱단 스킨 묶음 (GangLook.ROLES): 근접조는 총잡이와 같은 차림 */
    public String look() {
        return switch (role) { case GANG_LEADER, WHEEL_LEADER -> "leader"; case GANG_RUSHER -> "rusher"; case GANG_DECOY -> "decoy"; case WHEEL_TOOL -> "tool"; case WHEEL_SNIPER -> "sniper"; case FANG_LEADER -> "leader"; case FANG_BEATER -> "beater"; case FANG_TRAPPER -> "trapper"; case FANG_SHOOTER -> "shooter"; case VIGIL_PRIEST -> "priest"; case VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER -> "follower"; default -> "gunner"; };
    }
    public int gangGear() { return this.entityData.get(GEAR); }
    void setGangGear(int g) { this.entityData.set(GEAR, g); }
    public int gangPose() { return this.entityData.get(GPOSE); }
    void setGangPose(int p) { if (this.entityData.get(GPOSE) != p) this.entityData.set(GPOSE, p); }
    /** 갱단: 든 근접무기 (encroach_gun 근접 id, 없으면 null = 총) */
    String meleeId;
    /** 단독 보스 두뇌 (12/13 비다 — Vida.Brain, 시험 명령이 찾아 씀) */
    Object brain2;

    public String stance() {
        if (crow()) return "none";
        if (boss()) return switch (gangPose()) { case 1 -> "vida_rushfire"; case 2 -> "vida_rush"; case 3 -> "vida_aim"; case 4 -> "vida_slide"; case 5 -> "vida_kneel"; default -> "vida_low"; };   // 비다 (12/13): 0 대기 · 1 달리며 사격 · 2 달려듦 · 3 서서 견착 · 4 데스슬라이딩 · 5 앉아 쏴 (주 사격)
        if (gang() && role == Role.WHEEL_SNIPER && gangPose() == 1) return "aim";   // 녹슨 바퀴 저격수: 어깨에 견착 · 고개 따라 총구가 위아래로 (12/12)
        if (gang()) return switch (gangPose()) { case 1 -> "spray"; case 2 -> "melee"; case 3 -> "charge"; case 4 -> "flee"; case 5 -> "prone"; case 6 -> "slink"; case 7 -> "aim"; default -> meleeId == null && !this.getMainHandItem().isEmpty() && role != Role.GANG_DECOY ? "lowready" : "none"; };
        if (isFlaming()) return "flame";
        if (isAiming()) return role.pistol() || civilian() ? "pistol" : "aim";
        if (this.entityData.get(PANIC)) return "panic";
        if (civilian()) return "none";
        if (role.pistol()) return "pistol_low";
        return "lowready";
    }

    /** 바닐라 시선은 매 틱 고개를 0° 로 되돌린 뒤 '속도' 만큼만 숙여서, 30° 로 부르면 30° 아래는 못 봄 (지붕 위 저격수가 땅의 표적을 못 보던 원인).
     *  사람 NPC 는 위 · 아래로 85° 까지 바로 봄 (12/12) */
    static final class PmcLook extends net.minecraft.world.entity.ai.control.LookControl {
        PmcLook(net.minecraft.world.entity.Mob m) { super(m); }
        @Override public void setLookAt(double x, double y, double z, float yMax, float xMax) { super.setLookAt(x, y, z, yMax, Math.max(xMax, 85.0F)); }
    }

    public boolean isAiming() { return this.entityData.get(AIMING); }
    void setAimFlag(boolean b) { if (this.entityData.get(AIMING) != b) this.entityData.set(AIMING, b); }
    public boolean isFlaming() { return this.entityData.get(FLAMING); }
    public int variant() { return this.entityData.get(VARIANT); }
    /** 캐러밴 상인: 배낭을 땅에 내려놓은 상태(캠프를 편 동안). 짐 풀기 mark 틱에 켜지고 짐 싸기 mark 틱에 꺼짐 */
    public boolean packedDown() { return this.entityData.get(PACK_DOWN); }
    public org.joml.Vector3f packPos() { return this.entityData.get(PACK_POS); }
    public float packYaw() { return this.entityData.get(PACK_YAW); }
    /** 캐러밴 상인: 방독면을 썼는지 (스킨 · 목에 건 방독면 · 대사 목소리 선택) */
    public boolean masked() { return this.entityData.get(MASK); }
    /** 서버: 위험 → 방독면을 쓰고 이만큼(틱) 유지 */
    public int maskHold = 200;
    void maskTick() {
        boolean danger = !packedDown() || com.example.encroach.core.RedMoon.active() || this.hurtTime > 0 || action() == PmcAction.CARAVAN_ALERT
                || angerTarget != null || fleeFrom != null || this.level().isThundering();
        if (danger) maskHold = Math.max(maskHold, 200); else if (maskHold > 0) maskHold--;
        boolean want = maskHold > 0;
        if (want != masked()) this.entityData.set(MASK, want);
    }
    /** 서버: 배낭을 지금 자리 · 몸 방향으로 내려놓음 / 다시 멤 */
    void putPackDown(boolean down) {
        if (down) {
            this.entityData.set(PACK_POS, new org.joml.Vector3f((float) this.getX(), (float) this.getY(), (float) this.getZ()));
            this.entityData.set(PACK_YAW, this.yBodyRot);
        }
        this.entityData.set(PACK_DOWN, down);
    }
    /** 이름표 이름 (캐러밴 상인은 장이 바뀌어도 같은 이름) */
    public String baseName() { return baseName; }
    public void setBaseName(String n) { baseName = n; }
    /** 대화 중: 손님을 보고 서 있음 */
    public void holdTalk(Player p, int ticks) { tradePartner = p; tradeUntil = this.level().getGameTime() + ticks; this.getNavigation().stop(); this.getLookControl().setLookAt(p, 30, 30); }
    /** 캐러밴 상인 (상인 2번, 장터 이벤트) */
    public boolean isCaravan() { return role == Role.TRADER && Math.floorMod(variant(), role.variants) == 2; }
    /** 서버: 캐러밴 상인이 위협받음 — 동작을 끊고 도망 · 국가 세력(호위)이 그 사람을 적으로 봄 */
    public void caravanThreat(Player p) {
        if (action().caravan()) setAction(PmcAction.NONE);
        voice("cv_angry");
        StateLaw.crime(this, p, false);
        fleeFromT(p, 600);
    }
    /** 서버: 캐러밴 상인 동작 시작 (짐 풀기 · 싸기 · 거래 · 경계) — 이미 배낭 상태가 맞으면 짐 풀기/싸기는 무시 */
    public void caravanAction(PmcAction a) {
        if (a == PmcAction.CARAVAN_UNPACK && packedDown()) return;
        if (a == PmcAction.CARAVAN_PACK && !packedDown()) return;
        cancelAction();
        setAction(a);
    }
    public void setVariant(int v) { this.entityData.set(VARIANT, v); }
    private String baseName = "";

    /** 상인 종류 정하기: 0 = 대피소 배급 담당, 1 = 떠돌이 고물상 */
    public void makeTrader(int kind) {
        setVariant(kind);
        personality = Personality.NORMAL;
        offers.clear(); offersDay = -1;
        this.setCustomName(Component.translatable("trader.encroach.title." + kind, baseName));
        this.setCustomNameVisible(true);
    }
    public PmcAction action() { return PmcAction.of(this.entityData.get(ACTION)); }
    /** 클라: 동작 진행 시간(틱, 소수) */
    public float actionTime(float pt) { return this.tickCount - clientStart + pt; }
    /** 클라: 지금 동작이 시작된 틱 (비다 시체가 자세를 멈출 때) */
    public int actionStartTick() { return clientStart; }
    public boolean downed() { return action().lying(); }
    /** 다른 일에 매여 있지 않음 (싸우거나 구출하러 갈 수 있음) */
    public boolean able() { PmcAction a = action(); return a == PmcAction.NONE || a == PmcAction.COUGH; }

    /** 시험용 (12/12, /encroach wheel act): 동작 하나를 바로 재생 */
    public void testAction(PmcAction a) { setAction(PmcAction.NONE); setAction(a); }

    void setAction(PmcAction a) {
        if (action() == a) return;
        this.entityData.set(ACTION, a.ordinal());
        actionT = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == ACTION) clientStart = this.tickCount;
        if (key == GPOSE && role != null && (vigil() || boss())) this.refreshDimensions();   // 비다 데스슬라이딩: 낮아짐 (12/13)                   // 비질리아 엎드림 ↔ 섬 (12/12)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BrainGoal(this));
        this.goalSelector.addGoal(1, new CitizenGoal(this));
        this.goalSelector.addGoal(1, brain = new Gang.Brain(this));             // 갱단 (12/11)
        this.goalSelector.addGoal(1, new Crow.Brain(this));                     // 까마귀 우편 정보상 (12/11)
        this.goalSelector.addGoal(1, new Vida.Brain(this));                     // 단독 보스 비다 (12/13)
        this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor lvl, DifficultyInstance diff, MobSpawnType type, SpawnGroupData data) {
        SpawnGroupData d = super.finalizeSpawn(lvl, diff, type, data);
        this.setLeftHanded(false);                                   // 애니메이션·총 위치는 오른손잡이 기준
        this.entityData.set(VARIANT, this.random.nextInt(role == Role.TRADER ? 2 : role.variants));   // 상인 2번(캐러밴)은 장터 이벤트만 만듦
        if (theme < 0) theme = this.random.nextInt(PmcLoadout.SETS.length);
        if (civilian()) {
            int w = this.random.nextInt(100);                      // 성격 비율: 겁 25 · 보통 30 · 용감 15 · 다혈질 10 · 항복 12 · 무장 8
            personality = w < 25 ? Personality.TIMID : w < 55 ? Personality.NORMAL : w < 70 ? Personality.BRAVE : w < 80 ? Personality.HOTHEAD : w < 92 ? Personality.FEARFUL : Personality.ARMED;
            baseName = CitizenNames.random(this.random);
            this.setCustomName(Component.literal(baseName));
            this.setCustomNameVisible(false);
            if (role == Role.TRADER) makeTrader(variant());       // 상인: 맞으면 도망·반격(보통 성격), 이름표가 보임
        }
        if (gang()) Gang.setup(this);                              // 갱단: 겉모습 비트 · 무기 (12/11)
        if (crow()) Crow.setup(this);                              // 까마귀 우편 정보상 (12/11)
        if (boss()) Vida.setup(this);                              // 단독 보스 비다 (12/13)
        mind.roll(this);                                           // 개인 성향 · 사기 (시민은 위 성격이 초깃값)
        equip();
        if (squadId == null && !civilian() && !crow() && !boss() && role != Role.WHEEL_SNIPER) needSquad = true;   // 녹슨 바퀴 저격수는 일부러 분대 밖 (12/12: 분대에 끼면 40칸 밖을 못 알아채고 지붕에서 내려옴)   // 생성 알·명령어로 혼자 나온 대원: 첫 틱에 근처 분대에 합류하거나 새 분대를 꾸림
        return d;
    }

    /** 병과별 장비: TaCZ 총(부착물) + ZeroContact 장비 + LesRaisins 수류탄·의약품 개수 */
    public void equip() {
        if (gang()) { Gang.equip(this); return; }
        if (boss()) { Vida.equip(this); return; }                  // 비다: RPK-16 (12/13)
        if (crow()) { this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY); nades = new int[4]; meds = new int[10]; gunReady = true; return; }
        if (civilian()) { equipCitizen(); return; }
        ItemStack hand;
        Object[] g = PmcLoadout.gun(role, this.random);
        if (role == Role.PURIFIER) { hand = new ItemStack(com.example.encroach.item.ModItems.FLAMETHROWER.get()); mag = 0; }
        else if (EncroachMod.TACZ && g != null) {
            @SuppressWarnings("unchecked") Map<String, String> att = (Map<String, String>) g[2];
            mag = (int) g[1];
            try { hand = com.example.encroach.compat.TaczPmc.makeGun((String) g[0], mag, att, this.registryAccess()); }
            catch (Throwable t) { hand = ItemStack.EMPTY; }
            if (hand.isEmpty()) { hand = new ItemStack(Items.CROSSBOW); mag = role.mag; }
        } else { hand = new ItemStack(Items.CROSSBOW); mag = role.mag; }
        this.setItemSlot(EquipmentSlot.MAINHAND, hand);
        gunReady = false;                                            // 사수 데이터 초기화·총 꺼내기는 월드에 들어온 뒤 첫 틱에
        ZcGear.equip(this, PmcLoadout.gear(role, theme, this.random));
        nades = PmcLoadout.grenades(role, this.random);
        meds = PmcLoadout.meds(role, this.random);
    }

    /** 시민: 성격에 따라 맨손 / 둔기 / 권총 */
    private void equipCitizen() {
        ItemStack hand = ItemStack.EMPTY;
        switch (personality) {
            case BRAVE, HOTHEAD -> {
                if (this.random.nextFloat() < 0.6F) {
                    var opts = new net.minecraft.world.item.Item[]{Items.IRON_SHOVEL, Items.STONE_AXE, Items.WOODEN_SWORD, Items.IRON_AXE, Items.STICK};
                    hand = new ItemStack(opts[this.random.nextInt(opts.length)]);
                }
            }
            case ARMED -> {
                mag = 7;
                if (EncroachMod.TACZ) try { hand = com.example.encroach.compat.TaczPmc.makeGun(this.random.nextBoolean() ? "tacz:glock_17" : "tacz:m1911", 7, Map.of(), this.registryAccess()); } catch (Throwable ignored) {}
            }
            default -> {}
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, hand);
        gunReady = false;
        nades = new int[4];
        meds = new int[]{0, 0, 0, 0, this.random.nextInt(2), 0, 0, this.random.nextInt(2), 0, 0};
    }

    public PmcSquad squad() { return squadId == null ? null : PmcSquad.get(squadId); }

    /** 이 대원에게 적인가: 감염체는 모두, 다른 세력 사람, 플레이어는 ACR 이면 항상 / 국가 세력이면 우리 분대가 적대할 때·시민이 화났을 때만 */
    public boolean enemyOf(LivingEntity e) {
        if (e == null || e == this || !e.isAlive()) return false;
        if (e instanceof com.example.encroach.entity.blackdivision.BlackDivisionNpc bd) return !bd.isCorpse() && (this.role.faction == Faction.ACR || this.role.faction == Faction.STATE || this.role.faction == Faction.BOSS);
        if (EncroachEvents.isInfected(e)) return true;
        if (e instanceof PmcEntity o) return !o.crow() && !crow() && o.role.faction != role.faction;   // 까마귀는 누구의 적도 아님
        if (e instanceof Player p) {
            if (p.isCreative() || p.isSpectator() || crow()) return false;
            if (role.faction == Faction.ACR || boss()) return true;              // 비다 (12/13): 자기 둘레에 온 사람은 모두 적
            if (civilian()) return angerTarget == p;
            PmcSquad sq = squad();
            if (wheel() && Wheel.hostile(this, p, this.level().getGameTime())) return true;   // 녹슨 바퀴: 검문소 적대 (분대 밖 저격수도) (12/12)
            if (fang() && Fang.hostile(this, p)) return true;                     // 굶주린 송곳니: 덮치는 사냥감 (12/12)
            return sq != null && sq.hostileTo(p, this.level().getGameTime());
        }
        return false;
    }

    // ================================================================ 무기
    boolean fireAt(LivingEntity t, float tactical) {
        if (!gun.isEmpty()) return false;                                     // 손에 다른 것을 들고 있음
        float spreadDeg = NpcAim.spread(this, t, tactical);                   // 총·거리·이동·연사·숙련도로 정한 오차
        if (!lineClear(t)) {                                                  // 사선에 아군·중립이 있으면 쏘지 않고 옆으로 비킴
            this.getMoveControl().strafe(0, (this.tickCount / 40) % 2 == 0 ? 0.5F : -0.5F);
            return false;
        }
        Vec3 eye = this.getEyePosition(), aim = t.position().add(0, t.getBbHeight() * 0.6, 0);
        if (EncroachMod.TACZ && role != Role.PURIFIER && com.example.encroach.compat.TaczPmc.isGun(this.getMainHandItem())) aim = NpcAim.ballistic(this, t, eye, aim);   // 탄 낙차 · 앞질러 겨눔 (12/12)
        Vec3 d = aim.subtract(eye);
        // 삼각 분포: 가운데로 몰리고 가끔 크게 빗나감
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F + (this.random.nextFloat() - this.random.nextFloat()) * spreadDeg;
        float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG) + (this.random.nextFloat() - this.random.nextFloat()) * spreadDeg * 0.6F;
        this.setYRot(yaw); this.yHeadRot = yaw; this.yBodyRot = yaw; this.setXRot(pitch);
        if (EncroachMod.TACZ && role != Role.PURIFIER && com.example.encroach.compat.TaczPmc.isGun(this.getMainHandItem())) {
            int r = com.example.encroach.compat.TaczPmc.shoot(this, pitch, yaw);
            if (r == 0) { failShots = 0; shotsInRow++; lastShotTick = this.tickCount; return true; }
            if (r == 2) { reloadT = 30; voice("reload"); return false; }
            if (r == 3 && ++failShots == 8) {
                com.mojang.logging.LogUtils.getLogger().warn("[encroach] ACR {} TaCZ 사격 실패: {} — 대체 사격으로 전환", this.getStringUUID().substring(0, 8),
                        com.example.encroach.compat.TaczPmc.lastFail);
            }
            if (failShots >= 8) { fallbackShot(t, spreadDeg); return true; }   // TaCZ 가 계속 거부하면 대신 쏨
            return false;
        }
        Arrow a = new Arrow(this.level(), this, new ItemStack(Items.ARROW), null);
        a.shootFromRotation(this, pitch, yaw, 0.0F, 3.0F, 1.0F);
        a.setBaseDamage(role == Role.SNIPER ? 7.0 : 3.0);
        this.level().addFreshEntity(a);
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F);
        fireCd = role == Role.SNIPER ? 60 : 16;
        return true;
    }

    /** TaCZ 사격이 계속 실패할 때 대신 쏘는 즉발 사격 (총소리·탄도선·명중 판정) */
    private void fallbackShot(LivingEntity t, float spreadDeg) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        Vec3 a = this.getEyePosition(), b = t.position().add(0, t.getBbHeight() * 0.6, 0);
        double dist = a.distanceTo(b);
        float hitChance = Mth.clamp(1.0F - spreadDeg / 5.0F - (float) dist / 120.0F, 0.1F, 0.92F);
        boolean hit = this.random.nextFloat() < hitChance;
        Vec3 end = hit ? b : b.add((this.random.nextDouble() - 0.5) * 2.5, (this.random.nextDouble() - 0.5) * 1.5, (this.random.nextDouble() - 0.5) * 2.5);
        int n = (int) Math.min(40, dist * 1.5);
        for (int i = 2; i <= n; i += 2) {
            Vec3 p = a.lerp(end, i / (double) n);
            sl.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        sl.sendParticles(ParticleTypes.SMOKE, a.x, a.y - 0.2, a.z, 3, 0.05, 0.05, 0.05, 0.01);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), role == Role.SNIPER ? 1.2F : 0.6F, role == Role.SNIPER ? 1.4F : 1.9F);
        if (hit) {
            float dmg = switch (role) { case SNIPER -> 14.0F; case SHOTGUNNER -> dist < 10 ? 8.0F : 3.0F; default -> 4.0F; };
            if (vigil()) dmg *= 1.8F;                                           // 비질리아 강한 탄 (12/12)
            t.hurt(this.damageSources().mobAttack(this), dmg);
        }
        fireCd = role == Role.SNIPER ? 50 : role == Role.SHOTGUNNER ? 16 : 3;
    }

    private void flame(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl) || !gun.isEmpty()) return;
        Vec3 eye = this.getEyePosition().add(0, -0.3, 0);
        Vec3 dir = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(eye).normalize();
        this.setYRot((float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F); this.yBodyRot = this.getYRot(); this.yHeadRot = this.getYRot();
        for (int i = 1; i <= 12; i++) {
            Vec3 p = eye.add(dir.scale(i * 0.5)).add((this.random.nextDouble() - 0.5) * i * 0.08, (this.random.nextDouble() - 0.5) * i * 0.06, (this.random.nextDouble() - 0.5) * i * 0.08);
            sl.sendParticles(i < 9 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 2, 0.05 * i, 0.05 * i, 0.05 * i, 0.01);
        }
        if (flameT % 5 == 0) {
            this.playSound(SoundEvents.BLAZE_SHOOT, 0.8F, 0.6F + this.random.nextFloat() * 0.2F);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.5), e -> e != this && !(e instanceof PmcEntity))) {
                Vec3 to = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(eye);
                if (to.length() > 6.5 || to.normalize().dot(dir) < 0.86) continue;
                boolean inf = EncroachEvents.isInfected(e);
                e.hurt(this.damageSources().mobAttack(this), inf ? 6.0F : 3.0F);
                e.igniteForSeconds(inf ? 8 : 4);
            }
        }
    }

    private void laser(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        Vec3 a = this.getEyePosition(), b = t.position().add(0, t.getBbHeight() * 0.6, 0);
        int n = (int) Math.min(60, a.distanceTo(b) * 1.2);
        for (int i = 0; i <= n; i += 2) {
            Vec3 p = a.lerp(b, i / (double) n);
            sl.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.05F, 0.05F), 0.5F), p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    /** 시야: 불투명 블록에 가리면 못 봄(유리·판유리·철창 너머는 보임) + 연막 */
    boolean canSee(LivingEntity t) { return sees(t); }
    /** 새로 알아채는가 — 시야각 120도 · 어둠 · 가림 (12/11, NpcMind) */
    public boolean notices(LivingEntity t, double range) { return NpcMind.notices(this, t, range); }

    private LivingEntity seeE; private long seeT = -1; private boolean seeV;
    /** 같은 틱 안에서는 결과를 재사용 (사격·이동 판단에서 여러 번 물어봄) */
    public boolean sees(LivingEntity t) {
        if (t == null) return false;
        long now = this.level().getGameTime();
        if (t == seeE && now == seeT) return seeV;
        boolean v = NpcSight.sees(this, t) && !LrPmc.smokeBlocks(this, this.getEyePosition(), t.getEyePosition());
        seeE = t; seeT = now; seeV = v;
        return v;
    }

    // ================================================================ 음성·무전
    /** 상황 음성: 대원 위치에서 무전 음성(나중에 AI 음성 파일로 교체) + 근처 플레이어 화면에 자막. 분대에서 같은 말은 겹치지 않게 */
    public void voice(String key) {
        if (voiceCd > 0 || !(this.level() instanceof ServerLevel sl)) return;
        if (boss()) return;                                                     // 비다: 말하지 않음 (고함만 — Vida.shout)
        if (vigil() && role != Role.VIGIL_PRIEST) return;                       // 비질리아: 보스만 말함 (12/12)
        PmcSquad sq = squad();
        if (sq != null && !sq.mayTalk(key, sl.getGameTime())) return;
        voiceCd = civilian() ? 40 : 50;
        String k = key;
        if (role.armedState() && ModSounds.voice("st_" + key) != null) k = "st_" + key;   // 경찰·방역군 전용 대사가 있으면 그것으로
        SoundEvent s = ModSounds.voice(k);
        if (s != null) this.playSound(s, civilian() ? 1.2F : 1.6F, 0.95F + this.random.nextFloat() * 0.1F);
        Component head = switch (role) {
            case POLICE, POLICE_RIOT -> Component.translatable("faction.encroach.police").withStyle(ChatFormatting.BLUE);
            case SOLDIER, SOLDIER_MG -> Component.translatable("faction.encroach.army").withStyle(ChatFormatting.DARK_GREEN);
            case CITIZEN, TRADER -> Component.literal((this.hasCustomName() ? this.getCustomName().getString() : "?") + ": ").withStyle(ChatFormatting.WHITE);
            case RIFLEMAN, SHOTGUNNER, SNIPER, PURIFIER -> Component.literal("[ACR] ").withStyle(ChatFormatting.AQUA);
            case GANG_LEADER, GANG_GUNNER, GANG_RUSHER, GANG_MELEE, GANG_DECOY -> Component.translatable("faction.encroach.ash_teeth").withStyle(ChatFormatting.GRAY);
            case CROW -> Component.literal((this.hasCustomName() ? this.getCustomName().getString() : "?") + ": ").withStyle(ChatFormatting.DARK_GRAY);
            case WHEEL_LEADER, WHEEL_GUNNER, WHEEL_TOOL, WHEEL_SNIPER -> Component.translatable("faction.encroach.rusty_wheel").withStyle(ChatFormatting.GOLD);
            case FANG_LEADER, FANG_BEATER, FANG_TRAPPER, FANG_SHOOTER -> Component.translatable("faction.encroach.hungry_fang").withStyle(ChatFormatting.DARK_RED);
            case VIGIL_PRIEST, VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER -> Component.translatable("faction.encroach.vigilia").withStyle(ChatFormatting.WHITE);
            case BOSS_VIDA -> Component.literal(this.getName().getString() + ": ").withStyle(ChatFormatting.DARK_RED);   // 비다 (12/13 · 말은 안 함, 자리만)
        };
        Component msg = Component.empty().append(head).append(Component.translatable("radio.encroach." + k).withStyle(ChatFormatting.GRAY));
        double r = civilian() ? 20 : 40;
        for (ServerPlayer p : sl.players()) if (p.distanceToSqr(this) < r * r) p.displayClientMessage(msg, true);
    }
    void radio(String key) { voice(key); }

    // ================================================================ 손에 드는 것 바꾸기
    private void holdItem(ItemStack s) {
        if (gun.isEmpty()) gun = this.getMainHandItem();
        this.setItemSlot(EquipmentSlot.MAINHAND, s);
    }
    private void restoreGun() {
        if (gun.isEmpty()) return;
        this.setItemSlot(EquipmentSlot.MAINHAND, gun);
        gun = ItemStack.EMPTY;
        if (EncroachMod.TACZ && role != Role.PURIFIER) try { com.example.encroach.compat.TaczPmc.draw(this); } catch (Throwable ignored) {}
    }
    /** 비다 (12/13 사용자): 수류탄을 던지려고 총을 등에 멤 — BODY 칸에 두면 SlungGunLayer 가 등에 그림 */
    void slingGun() {
        if (gun.isEmpty()) gun = this.getMainHandItem();
        if (gun.isEmpty()) return;
        this.setItemSlot(EquipmentSlot.BODY, gun.copy());
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    }
    /** 등의 총을 다시 손에 (저장 · 불러오기로 빼 둔 총을 잃었으면 등 칸에서 찾음) */
    void unslingGun() {
        ItemStack back = this.getItemBySlot(EquipmentSlot.BODY);
        if (gun.isEmpty() && !back.isEmpty()) gun = back.copy();
        if (!back.isEmpty()) this.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
        restoreGun();
    }
    /** 지금 하던 동작을 끊고 총을 다시 듦 */
    void cancelAction() { restoreGun(); setAction(PmcAction.NONE); }

    // ================================================================ 수류탄
    boolean startThrow(int kind, Vec3 to) {
        if (!LrPmc.loaded() || nades[kind] <= 0 || !able()) return false;
        String id = switch (kind) { case 0 -> LrPmc.M67; case 1 -> LrPmc.RGN; case 2 -> LrPmc.FLASH; default -> LrPmc.SMOKE; };
        ItemStack st = LrPmc.throwable(id);
        if (st.isEmpty()) return false;
        nades[kind]--;
        holdItem(st);
        throwId = id; throwTo = to; throwLob = kind == 3 ? 0.15 : kind == 2 ? 0.45 : kind == 1 ? 0.35 : 0.65;
        this.getNavigation().stop();
        setAction(switch (kind) { case 0 -> PmcAction.THROW_FRAG; case 1 -> PmcAction.THROW_RGN; case 2 -> PmcAction.THROW_FLASH; default -> PmcAction.THROW_SMOKE; });
        voice(switch (kind) { case 0, 1 -> "frag_out"; case 2 -> "flash_out"; default -> "smoke_out"; });
        nadeCd = 200 + this.random.nextInt(120);
        PmcSquad sq = squad();
        if (sq != null) sq.nadeAt = this.level().getGameTime() + 60;
        return true;
    }

    private void releaseThrow() {
        if (throwTo == null) return;
        float yawR = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Math.cos(yawR), 0, -Math.sin(yawR));
        Vec3 from = this.getEyePosition().add(right.scale(0.35)).add(0, 0.15, 0);
        LrPmc.throwAt(this, LrPmc.throwable(throwId), from, throwTo, throwLob);
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        throwTo = null;
    }

    /** 수류탄을 던질지 판단 (분대 안에서 3초에 한 발만) */
    private void thinkGrenade(LivingEntity t, boolean see, double d) {
        if (!LrPmc.loaded() || nadeCd > 0 || !able() || role == Role.SNIPER) return;
        PmcSquad sq = squad();
        long now = this.level().getGameTime();
        if (sq != null && now < sq.nadeAt) return;
        Vec3 at = see ? t.position() : (sq != null && sq.lastPlayerPos != null && t instanceof Player ? sq.lastPlayerPos : t.position());
        if (!safeImpact(at, 6.0)) return;
        int cluster = this.level().getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(3.5), e -> e != t && e.isAlive() && EncroachEvents.isInfected(e)).size();
        // 돌입 전 섬광 (산탄수, 플레이어)
        if (role == Role.SHOTGUNNER && nades[2] > 0 && t instanceof Player && d > 5 && d < 16 && this.random.nextFloat() < 0.35F) {
            Vec3 front = t.position().add(this.position().subtract(t.position()).normalize().scale(1.5));
            if (startThrow(2, front) && sq != null) sq.pushUntil = now + 80;
            return;
        }
        // 엄폐 뒤 플레이어 / 감염체 무리 → M67
        if (nades[0] > 0 && d > 8 && d < 26 && ((t instanceof Player && !see && unseenT > 40) || cluster >= 3) && this.random.nextFloat() < 0.5F) {
            startThrow(0, at); return;
        }
        // 보이는 무리 → RGN (충격 신관)
        if (nades[1] > 0 && see && d > 7 && d < 20 && (cluster >= 2 || (t instanceof Player && this.random.nextFloat() < 0.12F))) {
            startThrow(1, at);
        }
    }

    /** 터질 곳 근처에 아군 대원이 없나 */
    private boolean safeImpact(Vec3 at, double r) {
        return this.level().getEntitiesOfClass(PmcEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(r)).isEmpty();
    }

    // ================================================================ 치료
    private void thinkHeal(LivingEntity t, boolean see) {
        if (healCd > 0 || !able() || this.isOnFire() && meds[6] <= 0) return;
        double enemyD = t == null ? 99 : this.distanceTo(t);
        boolean covered = buddyNear(10.0);
        boolean safe = t == null || !see || enemyD > 18 || covered;
        float hp = this.getHealth() / this.getMaxHealth();
        String id = null; PmcAction a = null; int slot = -1;
        // 요구 #304: 부위 상태 — 심한 출혈(위험하면 싸우는 중에도) → 가벼운 출혈 → 골절
        java.util.Set<com.example.encroach.body.Medical.Need> need = com.example.encroach.body.Medical.needs(this);
        if (need.contains(com.example.encroach.body.Medical.Need.HEAVY_BLEED) && meds[8] > 0) {
            boolean limb = com.example.encroach.body.Medical.canTreat(this, com.example.encroach.body.Medical.def(LrPmc.TOURNIQUET));
            id = limb && this.random.nextBoolean() ? LrPmc.TOURNIQUET : LrPmc.HEMOSTATIC; a = id.equals(LrPmc.TOURNIQUET) ? PmcAction.MED_CAR : PmcAction.MED_IBU; slot = 8;
        } else if (safe && need.contains(com.example.encroach.body.Medical.Need.LIGHT_BLEED) && meds[7] > 0) {
            id = this.random.nextBoolean() ? LrPmc.BANDAGE : LrPmc.ARMY_BANDAGE; a = PmcAction.MED_IBU; slot = 7;
        } else if (safe && need.contains(com.example.encroach.body.Medical.Need.FRACTURE) && meds[9] > 0
                && com.example.encroach.body.Medical.canTreat(this, com.example.encroach.body.Medical.def(LrPmc.SPLINT))) {
            id = this.random.nextBoolean() ? LrPmc.SPLINT : LrPmc.ALU_SPLINT; a = PmcAction.MED_CAR; slot = 9;
        }
        // 디버프 먼저
        else if ((this.hasEffect(MobEffects.POISON) || this.hasEffect(MobEffects.WITHER) || this.hasEffect(MobEffects.CONFUSION) || this.hasEffect(MobEffects.WEAKNESS)
                || this.hasEffect(ModEffects.MYCELIUM)) && meds[3] > 0) { id = LrPmc.AMOX; a = PmcAction.MED_AMOX; slot = 3; }
        else if ((this.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) || this.hasEffect(MobEffects.DIG_SLOWDOWN) || this.hasEffect(MobEffects.DARKNESS)
                || this.hasEffect(MobEffects.BLINDNESS)) && meds[4] > 0) { id = LrPmc.IBU; a = PmcAction.MED_IBU; slot = 4; }
        else if (this.getRemainingFireTicks() > 0 && meds[6] > 0) { id = LrPmc.VASELINE; a = PmcAction.MED_VASELINE; slot = 6; }
        else if (safe && hp < 0.35F && (meds[1] > 0 || meds[0] > 0)) {                       // 많이 다침: CAR > AI-2
            if (meds[1] > 0) { id = LrPmc.CAR; a = PmcAction.MED_CAR; slot = 1; } else { id = LrPmc.AI2; a = PmcAction.MED_AI2; slot = 0; }
        } else if (safe && hp < 0.65F && (meds[0] > 0 || meds[1] > 0)) {                      // 덜 다침: AI-2 우선
            if (meds[0] > 0) { id = LrPmc.AI2; a = PmcAction.MED_AI2; slot = 0; } else { id = LrPmc.CAR; a = PmcAction.MED_CAR; slot = 1; }
        } else if (safe && explodedRecently && hp < 0.85F && meds[5] > 0) { id = LrPmc.BALM; a = PmcAction.MED_BALM; slot = 5; }
        if (a == null) return;
        if (!safe && slot <= 2) return;
        if (!safe && slot == 7) return;
        meds[slot]--;
        medId = id; explodedRecently = false;
        ItemStack st = LrPmc.consumable(id);
        holdItem(st.isEmpty() ? new ItemStack(Items.PAPER) : st);
        this.getNavigation().stop();
        setAction(a);
        voice("healing");
        healCd = 100;
    }

    private void applyMed() {
        if (medId == null) return;
        if (!LrPmc.consume(this, medId)) {                                     // 모드가 없을 때 대신
            switch (medId) {
                case LrPmc.CAR, LrPmc.AI2 -> this.heal(12.0F);
                case LrPmc.AMOX -> { this.removeEffect(MobEffects.POISON); this.removeEffect(MobEffects.WITHER); this.heal(2.0F); }
                case LrPmc.IBU -> { this.removeEffect(MobEffects.MOVEMENT_SLOWDOWN); this.removeEffect(MobEffects.DIG_SLOWDOWN); this.heal(2.0F); }
                default -> this.heal(2.0F);
            }
        }
        com.example.encroach.body.Medical.applyKey(this, medId.contains(":") ? medId : "lrtactical:" + medId);   // 요구 #206 부위 치료 (설정 [medical] items 표) · #304 잠식 의료품
        medId = null;
    }

    boolean buddyNear(double r) {
        return !this.level().getEntitiesOfClass(PmcEntity.class, this.getBoundingBox().inflate(r), p -> p != this && p.isAlive() && !p.downed()).isEmpty();
    }

    // ================================================================ 빈사 · 구출
    void goDown() {
        if (downed()) return;
        NpcMind.allyFell(this, false);                                                  // 주변 동료 사기 (12/11)
        cancelAction();
        if (this.isPassenger()) this.stopRiding();
        this.getNavigation().stop();
        setAction(PmcAction.DOWNED);
        bleedT = 0;
        voice("man_down");
        PmcSquad sq = squad();
        if (sq != null) sq.requestRescue(this);
    }

    /** 구조대원이 됨: 환자에게 달려감 */
    void startRescue(PmcEntity patient, Vec3 dest) {
        cancelAction();
        buddy = patient; patient.buddy = this;
        rescueDest = dest; rescueStage = 1; rescueT = 0;
        voice("moving");
    }

    void endRescue(boolean ok) {
        if (buddy != null) {
            PmcEntity p = buddy;
            if (p.isPassenger()) p.stopRiding();
            p.buddy = null;
            if (!ok && p.isAlive() && p.downed()) { p.setAction(PmcAction.DOWNED); PmcSquad sq = p.squad(); if (sq != null) sq.requestRescue(p); }
        }
        buddy = null; rescueStage = 0; dragPath = null;
        if (action() == PmcAction.CARRY || action() == PmcAction.DRAG || action() == PmcAction.PICKUP || action() == PmcAction.TRANSFUSE) setAction(PmcAction.NONE);
        restoreGun();
    }

    /** 구조대원 쪽 진행 (서버 틱) */
    private void tickRescue() {
        PmcEntity p = buddy;
        if (p == null || !p.isAlive() || !p.downed() || !this.isAlive()) { endRescue(false); return; }
        rescueT++;
        PmcSquad sq = squad();
        LivingEntity threat = sq != null ? sq.focus : null;
        switch (rescueStage) {
            case 1 -> {                                                            // 달려감
                this.getNavigation().moveTo(p, 1.35);
                this.getLookControl().setLookAt(p);
                if (this.distanceToSqr(p) < 1.3 * 1.3) {
                    this.getNavigation().stop();
                    boolean hot = threat != null && threat.isAlive() && threat.distanceTo(this) < 14 && this.sees(threat);
                    if (hot) {
                        rescueStage = 3; setAction(PmcAction.DRAG); p.setAction(PmcAction.DRAGGED);
                        dragPath = this.getNavigation().createPath(BlockPos.containing(rescueDest), 0);
                    } else { rescueStage = 2; setAction(PmcAction.PICKUP); }
                    voice("moving_casualty");
                }
                if (rescueT > 400) endRescue(false);
            }
            case 2 -> {                                                            // 들쳐 업기 → 업고 이동
                if (action() == PmcAction.PICKUP) {
                    this.getNavigation().stop();
                    faceTo(p.position());
                    if (actionT == 18) { p.startRiding(this, true); p.setAction(PmcAction.CARRIED); }
                    if (actionT >= PmcAction.PICKUP.len) setAction(PmcAction.CARRY);
                    return;
                }
                this.getNavigation().moveTo(rescueDest.x, rescueDest.y, rescueDest.z, 0.95);
                if (this.position().distanceToSqr(rescueDest) < 1.6 * 1.6 || rescueT > 900) arrive(p);
            }
            case 3 -> {                                                            // 끌고 이동 (aiStep 에서 직접 움직임)
                if (this.position().distanceToSqr(rescueDest) < 1.4 * 1.4 || rescueT > 900) arrive(p);
            }
            case 4 -> {                                                            // 수혈
                this.getNavigation().stop();
                faceTo(p.position());
                if (actionT == PmcAction.TRANSFUSE.mark) {
                    if (meds[2] > 0) meds[2]--;
                    if (!LrPmc.consume(p, LrPmc.BLOOD)) { p.heal(6.0F); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.REGENERATION, 100)); }
                    com.example.encroach.body.Medical.applyKey(p, "lrtactical:" + LrPmc.BLOOD);
                    p.heal(Math.max(0, p.getMaxHealth() * 0.45F - p.getHealth()));
                }
                if (actionT >= PmcAction.TRANSFUSE.len) {
                    p.buddy = null; p.setAction(PmcAction.GETUP); p.bleedT = 0;
                    buddy = null; rescueStage = 0; setAction(PmcAction.NONE); restoreGun();
                    voice("clear");
                }
            }
        }
    }

    /** 목적지 도착: 환자를 내려놓고 옆에 무릎 꿇어 수혈 시작 */
    private void arrive(PmcEntity p) {
        if (p.isPassenger()) p.stopRiding();
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Math.sin(yr), 0, Math.cos(yr));
        Vec3 at = this.position().add(fwd.scale(1.0));                 // 환자 왼팔이 의무병 오른손 아래로
        BlockPos fp = BlockPos.containing(at.x, this.getY(), at.z);                     // 지붕 아래여도 구조대원과 같은 바닥에
        double y = this.level().getBlockState(fp).isAir() ? this.getY() : this.getY() + 1;
        p.moveTo(at.x, y, at.z, this.yBodyRot - 90.0F, 0);
        p.setYBodyRot(this.yBodyRot - 90.0F); p.setYHeadRot(this.yBodyRot - 90.0F);
        p.setAction(PmcAction.TRANSFUSED);
        holdItem(LrPmc.consumable(LrPmc.BLOOD).isEmpty() ? new ItemStack(Items.POTION) : LrPmc.consumable(LrPmc.BLOOD));
        rescueStage = 4; setAction(PmcAction.TRANSFUSE); dragPath = null;
        voice("medic");
    }

    /** 끌기: 길을 따라 뒷걸음질 (몸은 환자 쪽을 봄) — travel 직전에 속도를 직접 넣음 */
    private void dragStep() {
        PmcEntity p = buddy;
        if (p == null) return;
        this.getNavigation().stop();
        Vec3 target = rescueDest;
        if (dragPath != null && !dragPath.isDone()) {
            BlockPos n = dragPath.getNextNodePos();
            Vec3 nv = Vec3.atBottomCenterOf(n);
            if (nv.subtract(this.position()).horizontalDistanceSqr() < 0.5 * 0.5) dragPath.advance();
            if (!dragPath.isDone()) target = Vec3.atBottomCenterOf(dragPath.getNextNodePos());
        }
        Vec3 dir = target.subtract(this.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() > 1e-4) {
            dir = dir.normalize();
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(dir.x * 0.085, v.y, dir.z * 0.085);
            float face = (float) (Mth.atan2(-dir.z, -dir.x) * Mth.RAD_TO_DEG) - 90.0F;            // 진행 방향의 반대(환자 쪽)
            this.setYRot(face); this.yBodyRot = face; this.yHeadRot = face;
            if (this.horizontalCollision && this.onGround()) this.jumpFromGround();
        }
        this.setZza(0); this.setXxa(0);
    }

    private void faceTo(Vec3 at) {
        Vec3 d = at.subtract(this.position());
        float f = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(f); this.yBodyRot = f; this.yHeadRot = f;
    }

    /** 엄폐된 안전한 곳: 위협에서 멀고, 위협의 눈에서 안 보이는(블록이 가리는) 곳 */
    Vec3 safeSpot(Vec3 from, LivingEntity threat) {
        if (threat == null) return from;
        Vec3 away = from.subtract(threat.position()).multiply(1, 0, 1);
        double base = away.lengthSqr() < 1e-4 ? this.random.nextDouble() * Math.PI * 2 : Math.atan2(away.z, away.x);
        Vec3 best = null; double bestS = -1e9;
        for (int i = 0; i < 18; i++) {
            double a = base + (this.random.nextDouble() - 0.5) * 2.4, r = 6 + this.random.nextDouble() * 12;
            double x = from.x + Math.cos(a) * r, z = from.z + Math.sin(a) * r;
            BlockPos bp = BlockPos.containing(x, 0, z);
            if (!this.level().hasChunkAt(bp)) continue;
            int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bp.getX(), bp.getZ());
            if (Math.abs(y - from.y) > 4) continue;
            if (!this.level().getBlockState(new BlockPos(bp.getX(), y - 1, bp.getZ())).getFluidState().isEmpty()) continue;
            Vec3 c = new Vec3(bp.getX() + 0.5, y, bp.getZ() + 0.5);
            HitResult hit = this.level().clip(new ClipContext(threat.getEyePosition(), c.add(0, 0.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, threat));
            double s = c.distanceTo(threat.position()) * 0.4 - r * 0.15 + (hit.getType() == HitResult.Type.BLOCK ? 12 : 0);
            if (s > bestS) { bestS = s; best = c; }
        }
        return best != null ? best : from.add(away.normalize().scale(10));
    }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        PmcAction a = action();
        // 업힌 대원: 어깨 위에서 몸을 구조대원과 직각으로
        if (a == PmcAction.CARRIED && this.getVehicle() instanceof PmcEntity v) {
            this.yBodyRot = v.yBodyRot + 90.0F; this.yBodyRotO = v.yBodyRotO + 90.0F; this.setYRot(this.yBodyRot); this.yHeadRot = this.yBodyRot;
        }
        if (this.level().isClientSide) return;
        actionT++;
        if (isCaravan()) maskTick();
        if (fireCd > 0) fireCd--;
        if (voiceCd > 0) voiceCd--;
        if (healCd > 0) healCd--;
        if (nadeCd > 0) nadeCd--;
        if (coughCd > 0) coughCd--;
        if (reloadT > 0 && --reloadT == 0 && EncroachMod.TACZ && role != Role.PURIFIER && gun.isEmpty()) com.example.encroach.compat.TaczPmc.refill(this, mag);
        if (needSquad) { needSquad = false; PmcSquad.adopt(this); }
        { long gt = this.level().getGameTime(); if ((gt + this.getId()) % 10 == 0 && !a.lying() && !crow()) mind.think(this, gt); }   // 판단 0.5초마다 (12/11)
        if (!gunReady && this.tickCount > 2 && EncroachMod.TACZ && role != Role.PURIFIER && gun.isEmpty() && (!civilian() || personality == Personality.ARMED) && !crow()) {   // 스폰·불러오기 직후 사수 데이터 초기화
            gunReady = true;
            try { com.example.encroach.compat.TaczPmc.draw(this); } catch (Throwable ignored) {}
        }
        if (squadId != null && this.tickCount % 20 == 0) PmcSquad.join(this);
        // 조준 중이면 TaCZ 에도 정조준을 알려 총 자체의 허리 사격 퍼짐(소총 약 5°)을 없앰 → 명중률은 NpcAim 이 정함
        if (EncroachMod.TACZ && gunReady) {
            boolean want = isAiming() && !gang() && com.example.encroach.compat.TaczPmc.isGun(this.getMainHandItem());   // 갱단은 허리 사격 (정조준 안 함)
            if (want != taczAiming) { taczAiming = want; try { com.example.encroach.compat.TaczPmc.aim(this, want); } catch (Throwable ignored) {} }
        }

        // 끌려가는 대원: 구조대원 앞 1.2칸, 머리는 구조대원 쪽
        if (a == PmcAction.DRAGGED && buddy != null) {
            float yr = buddy.yBodyRot * Mth.DEG_TO_RAD;
            Vec3 at = buddy.position().add(-Math.sin(yr) * 1.75, 0, Math.cos(yr) * 1.75);   // 상체가 들린 환자의 어깨끈이 구조대원 손에 오는 거리
            this.setPos(at.x, buddy.getY(), at.z);
            this.setYRot(buddy.yBodyRot); this.yBodyRot = buddy.yBodyRot; this.yHeadRot = buddy.yBodyRot;
            this.setDeltaMovement(Vec3.ZERO);
        }
        // 빈사: 피를 흘리다 1분 지나면 숨짐
        if (a.lying()) {
            this.getNavigation().stop();
            if (++bleedT > 1200) { this.kill(); return; }
            if (a == PmcAction.DOWNED && buddy == null && bleedT % 100 == 0) { voice("help"); PmcSquad sq = squad(); if (sq != null) sq.requestRescue(this); }
        }
        // 동작 진행
        switch (a) {
            case THROW_FRAG, THROW_RGN, THROW_FLASH, THROW_SMOKE -> {
                if (throwTo != null) faceTo(throwTo);
                if (actionT == a.mark) releaseThrow();
                if (actionT >= a.len) { setAction(PmcAction.NONE); restoreGun(); }
            }
            case MED_AI2, MED_CAR, MED_AMOX, MED_IBU, MED_BALM, MED_VASELINE -> {
                this.getNavigation().stop();
                if (actionT == a.mark) applyMed();
                if (actionT >= a.len) { setAction(PmcAction.NONE); restoreGun(); }
            }
            case GETUP -> { this.getNavigation().stop(); if (actionT >= a.len) setAction(PmcAction.NONE); }
            case FLASHED -> {
                if (LrPmc.blinded(this)) clearT = 0;
                else if (++clearT > 10) setAction(PmcAction.NONE);
                this.getMoveControl().strafe(-0.25F, (this.tickCount / 15) % 2 == 0 ? 0.15F : -0.15F);
            }
            case COUGH -> {
                Entity sm = LrPmc.smokeNear(this, 5.0);
                if (sm == null) { if (++clearT > 20) setAction(PmcAction.NONE); }
                else {
                    clearT = 0;
                    if (this.tickCount % 20 == 0) {
                        Vec3 out = this.position().add(this.position().subtract(sm.position()).multiply(1, 0, 1).normalize().scale(7));
                        this.getNavigation().moveTo(out.x, out.y, out.z, 0.9);
                    }
                    if (actionT % 40 == 8 && this.random.nextBoolean()) this.playSound(ModSounds.voice("cough") != null ? ModSounds.voice("cough") : SoundEvents.PLAYER_HURT, 0.8F, 1.0F);
                }
            }
            case PUNCH -> {
                this.getNavigation().stop();
                if (punchTarget != null) faceTo(punchTarget.position());
                if (actionT == a.mark && punchTarget != null && punchTarget.isAlive() && this.distanceTo(punchTarget) < 2.6) {
                    this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    this.doHurtTarget(punchTarget);
                }
                if (actionT >= a.len) setAction(PmcAction.NONE);
            }
            case WAVE -> { if (actionT >= a.len) setAction(PmcAction.NONE); }
            case CARAVAN_UNPACK, CARAVAN_PACK -> {                         // 캐러밴 상인: 제자리에서 배낭 내려놓기 / 메기
                this.getNavigation().stop();
                if (a == PmcAction.CARAVAN_PACK && packedDown()) {        // 놓아 둔 배낭 쪽을 봄
                    this.setYRot(packYaw()); this.yBodyRot = packYaw(); this.yHeadRot = packYaw();
                }
                if (actionT == a.mark) putPackDown(a == PmcAction.CARAVAN_UNPACK);
                if (actionT >= a.len) setAction(PmcAction.NONE);
            }
            case CARAVAN_OFFER -> { if (actionT >= a.len) setAction(PmcAction.NONE); }
            case CARAVAN_ALERT -> this.getNavigation().stop();
            case COWER, SURRENDER -> this.getNavigation().stop();
            default -> {}
        }
        if (rescueStage > 0) tickRescue();
        // 섬광·연막 반응 (빈사·구출 중이 아닐 때)
        if (!a.lying() && rescueStage == 0 && a != PmcAction.GETUP) {
            if (LrPmc.blinded(this) && a != PmcAction.FLASHED) { cancelAction(); setAction(PmcAction.FLASHED); clearT = 0; voice("blind"); }
            else if (a == PmcAction.NONE && coughCd <= 0 && !ZcGear.gasMask(this) && !com.encroach.tacgear.item.GasMaskItem.protects(this) && LrPmc.smokeNear(this, 4.0) != null) {
                setAction(PmcAction.COUGH); clearT = 0; coughCd = 60;
            }
        }
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && action() == PmcAction.DRAG && rescueStage == 3) dragStep();
        super.aiStep();
    }

    // ================================================================ 판단 (분대 전술)
    static class BrainGoal extends Goal {
        private final PmcEntity mob;
        private int repath, retarget, spotT;
        private float scanPhase;
        private Vec3 spot, spotFor;                   // 사격 자리 (높낮이 고려) 와 그 자리를 정할 때 표적 위치
        private LivingEntity spotOf;
        BrainGoal(PmcEntity mob) { this.mob = mob; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); this.scanPhase = mob.random.nextFloat() * 6.28F; }
        @Override public boolean canUse() { return !mob.civilian() && !mob.gang() && !mob.crow() && !mob.boss(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            PmcAction a = mob.action();
            mob.entityData.set(FLAMING, false);
            if (mob.rescueStage > 0 || a.lying() || a.throwing() || a.med() || a == PmcAction.GETUP || a == PmcAction.FLASHED || a == PmcAction.COUGH
                    || a == PmcAction.PICKUP || a == PmcAction.CARRY || a == PmcAction.DRAG || a == PmcAction.TRANSFUSE) {
                mob.entityData.set(AIMING, false);
                return;
            }
            PmcSquad sq = mob.squad();
            LivingEntity t = pickTarget(sq);
            if (t != mob.lastTarget) { mob.contactT = 0; if (mob.lastTarget != null && !mob.lastTarget.isAlive() && mob.lastTarget.getLastHurtByMob() instanceof PmcEntity) mob.voice("target_down"); }
            if (t instanceof Player pt && !mob.enemyOf(pt)) t = null;                                // 국가 세력: 적대가 풀린 플레이어는 쏘지 않음
            mob.lastTarget = t;
            mob.setTarget(t);
            mob.thinkHeal(t, t != null && mob.canSee(t));
            if (!mob.able()) return;
            if (t == null) { mob.entityData.set(AIMING, false); patrol(sq); return; }

            boolean player = t instanceof Player;
            boolean see = mob.canSee(t);
            double d = mob.distanceTo(t);
            if (see) { mob.unseenT = 0; if (mob.contactT++ == 0) mob.voice("contact"); } else mob.unseenT++;
            mob.thinkGrenade(t, see, d);
            if (!mob.able()) return;

            // 동료 구출 중이면 엄호 사격 (자리에서 더 자주, 넓게)
            boolean cover = sq != null && sq.rescueActive() && sq.focus == t;
            if (cover) mob.voice("covering");

            // ---- 이동
            Vec3 goal = player && sq != null && mob.role.faction == Faction.ACR ? sq.ringSlot(mob, (Player) t) : null;
            if (goal == null) goal = see ? rangeSpot(t, d) : sq != null ? sq.chasePoint(mob, t) : t.position();   // 안 보이면 마지막으로 본 곳으로 추격
            boolean broken = mob.mind.broken();
            if (broken) goal = mob.mind.cover(mob, t);                                               // 사기가 꺾임: 적을 보며 엄폐 자리로 물러남 (12/11)
            boolean backpedal = see && !broken && mob.contactT < 70 && d < mob.role.far && mob.mind.t(NpcMind.AGGRESSION) < 70;   // 처음 마주치면 뒷걸음 (공격성 70 이상은 안 물러남)
            if (backpedal && !mob.role.shotgun() && mob.role != Role.PURIFIER) {
                mob.getNavigation().stop();
                mob.lookAt(t, 30.0F, 30.0F); mob.yBodyRot = mob.getYRot();
                mob.getMoveControl().strafe(-0.32F, Mth.sin(mob.tickCount * 0.05F + mob.slot) * 0.25F);
            } else if (see && goal.distanceToSqr(mob.position()) < 12 * 12 && Math.abs(goal.y - mob.getY()) < 1.2) {                          // 가까운 자리는 적을 보며 옆걸음·뒷걸음
                mob.getNavigation().stop();
                mob.lookAt(t, 30.0F, 30.0F); mob.yBodyRot = mob.getYRot();
                Vec3 to = goal.subtract(mob.position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 1.5 * 1.5) {
                    to = to.normalize();
                    float yr = mob.getYRot() * Mth.DEG_TO_RAD;
                    Vec3 fwd = new Vec3(-Mth.sin(yr), 0, Mth.cos(yr)), right = new Vec3(-Mth.cos(yr), 0, -Mth.sin(yr));
                    float sp = cover ? 0.25F : 0.55F;
                    mob.getMoveControl().strafe((float) to.dot(fwd) * sp, (float) to.dot(right) * sp);
                }
            } else if (--repath <= 0) {
                repath = 8 + mob.random.nextInt(6);
                double speed = d > mob.role.far || !see ? 1.25 : 1.0;
                if (goal.distanceToSqr(mob.position()) > 2.5 * 2.5) mob.getNavigation().moveTo(goal.x, goal.y, goal.z, speed);
                else mob.getNavigation().stop();
            }
            mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
            mob.entityData.set(AIMING, see && d < mob.role.far + 8);

            // ---- 사격
            if (!see || mob.reloadT > 0) { mob.laserT = 0; return; }
            switch (mob.role) {
                case PURIFIER -> { if (d < 7.0) { mob.flameT++; mob.entityData.set(FLAMING, true); mob.flame(t); } else mob.flameT = 0; }
                case SNIPER -> {
                    if (d < 8) { if (mob.fireCd <= 0 && mob.fireAt(t, 6.0F)) mob.fireCd = 40; return; }
                    mob.laserT++;
                    if (mob.laserT % 2 == 0) mob.laser(t);
                    if (mob.laserT == 1) mob.voice("sniper");
                    if (mob.laserT >= 30 && mob.fireCd <= 0) {
                        float spread = player ? sq != null ? sq.spreadFor(mob, (Player) t) : 1.0F : 0.4F;
                        if (mob.fireAt(t, spread * 0.5F)) { mob.fireCd = 70; mob.laserT = 0; }
                    }
                }
                default -> {
                    if (d > mob.role.far + 6 || mob.fireCd > 0) return;
                    int sloppy = NpcMind.on() ? Math.max(0, 60 - mob.mind.t(NpcMind.DISCIPLINE)) / 15 : 0;      // 규율이 낮으면 길게 갈김 (12/11)
                    if (mob.burst <= 0) mob.burst = mob.role.shotgun() ? 1 : mob.role.pistol() ? 1 + mob.random.nextInt(2) : (mob.role == Role.SOLDIER_MG ? 6 + mob.random.nextInt(6) : 3 + mob.random.nextInt(4)) + sloppy;
                    float spread = player ? (sq != null ? sq.spreadFor(mob, (Player) t) : 2.0F) : 1.2F;
                    if (NpcMind.on()) spread *= 1.0F + (50 - mob.mind.t(NpcMind.DISCIPLINE)) / 250F;           // 규율 0 → 1.2배 · 100 → 0.8배
                    if (broken) spread *= 1.3F;
                    if (cover) spread = Math.max(spread, 3.0F);
                    if (mob.fireAt(t, spread)) {
                        if (--mob.burst <= 0) mob.fireCd = mob.role.shotgun() ? 18 + mob.random.nextInt(10) : mob.role.pistol() ? 10 + mob.random.nextInt(10) : (cover ? 8 : 20) + mob.random.nextInt(cover ? 10 : 25);
                    }
                }
            }
        }

        /**
         * 표적 고르기. 블록에 가려진 적은 새로 식별하지 못하고(유리 너머는 됨),
         * 분대가 식별한 적들 중에서 거리·위협·화력 분산을 따져 0.5초마다 다시 고름.
         */
        private LivingEntity pickTarget(PmcSquad sq) {
            long now = mob.level().getGameTime();
            LivingEntity cur = mob.lastTarget;
            boolean curOk = cur != null && cur.isAlive() && mob.enemyOf(cur) && (sq == null || sq.knows(cur));
            if (curOk && --retarget > 0) return cur;
            retarget = 10 + mob.random.nextInt(6);
            for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(6.0),   // 코앞 감염체: 보이면 바로 식별
                    e -> e.isAlive() && EncroachEvents.isInfected(e))) {
                if (!mob.sees(e)) continue;
                if (sq == null) return e;
                sq.spot(e, now);
            }
            if (sq != null) {
                if (sq.focus != null && !mob.enemyOf(sq.focus)) sq.focus = null;    // 같은 편·중립을 표적으로 잡지 않음
                return sq.pickFor(mob);
            }
            if (curOk && cur.distanceTo(mob) < PmcSquad.CHASE && (mob.sees(cur) || mob.unseenT < PmcSquad.forget())) return cur;
            return PmcSquad.scan(mob);
        }

        private double want() {
            double want = (mob.role.near + mob.role.far) * 0.5;
            if (mob.role.shotgun() || mob.role == Role.PURIFIER) want = mob.role.near + 1;
            return want;
        }

        /** 사격 자리. 표적이 높거나 낮아도 그 높이에 맞춰 설 수 있고 표적이 보이는 자리를 찾음 */
        private Vec3 rangeSpot(LivingEntity t, double d) {
            double want = want();
            double dy = t.getY() - mob.getY();
            double hd = Math.sqrt(mob.distanceToSqr(t.getX(), mob.getY(), t.getZ()));
            boolean steep = Math.toDegrees(Math.atan2(Math.abs(dy), Math.max(0.1, hd))) > 55;
            if (Math.abs(d - want) < 3 && !steep) { spot = null; return mob.position(); }
            if (Math.abs(dy) < 2.5) {                                                  // 같은 높이: 그냥 거리만 맞춤
                spot = null;
                Vec3 dir = mob.position().subtract(t.position()).multiply(1, 0, 1);
                dir = dir.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : dir.normalize();
                return t.position().add(dir.scale(want));
            }
            if (spot != null && spotOf == t && --spotT > 0 && spotFor.distanceToSqr(t.position()) < 4 * 4) return spot;
            spotT = 40; spotOf = t; spotFor = t.position();
            spot = findSpot(t, want);
            if (spot == null) {                                                        // 못 찾음: 표적 높이에 맞춘 가로 거리
                Vec3 dir = mob.position().subtract(t.position()).multiply(1, 0, 1);
                dir = dir.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : dir.normalize();
                spot = t.position().add(dir.scale(want));
                spotT = 20;
            }
            return spot;
        }

        /** 표적 둘레 여러 방향·거리에서 설 수 있는 높이를 찾고, 거기서 표적이 보이는지 확인 → 점수가 가장 좋은 곳(경로가 닿는 곳) */
        private Vec3 findSpot(LivingEntity t, double want) {
            net.minecraft.world.level.Level lv = mob.level();
            Vec3 tp = t.position(), me = mob.position();
            double baseA = Math.atan2(me.z - tp.z, me.x - tp.x);
            int meY = Mth.floor(me.y), tY = Mth.floor(tp.y);
            int lo = Math.min(meY, tY) - 4, hi = Math.max(meY, tY) + 4;
            if (hi - lo > 28) { lo = Math.max(lo, tY - 14); hi = Math.min(hi, tY + 14); }
            List<double[]> cands = new java.util.ArrayList<>();
            double[] radii = {want, want * 0.7, want * 1.3};
            for (double r : radii) {
                if (r < 2) continue;
                for (int k = 0; k < 11; k++) {
                    double a = baseA + (k % 2 == 0 ? 1 : -1) * ((k + 1) / 2) * 0.38;
                    double x = tp.x + Math.cos(a) * r, z = tp.z + Math.sin(a) * r;
                    int bx = Mth.floor(x), bz = Mth.floor(z);
                    BlockPos found = null; int bestDy = Integer.MAX_VALUE;
                    for (int y = lo; y <= hi; y++) {
                        BlockPos p = new BlockPos(bx, y, bz);
                        if (Math.abs(y - meY) >= bestDy) continue;
                        if (NpcSight.standable(lv, p)) { found = p; bestDy = Math.abs(y - meY); }
                    }
                    if (found == null) continue;
                    Vec3 v = Vec3.atBottomCenterOf(found);
                    if (!NpcSight.sees(lv, v.add(0, mob.getEyeHeight(), 0), t)) continue;
                    double ddy = tp.y - v.y, hd = Math.sqrt((v.x - tp.x) * (v.x - tp.x) + (v.z - tp.z) * (v.z - tp.z));
                    double s = Math.abs(r - want) * 0.6 + v.distanceTo(me) * 0.5 + Math.abs(v.y - me.y) * 0.8;
                    double pitch = Math.toDegrees(Math.atan2(Math.abs(ddy), Math.max(0.1, hd)));
                    if (pitch > 50) s += (pitch - 50) * 0.4;                          // 너무 가파른 각도는 피함
                    if (ddy < -1) s -= Math.min(4, -ddy * 0.5);                       // 내려다보는 자리 약간 선호
                    cands.add(new double[]{s, v.x, v.y, v.z});
                }
            }
            cands.sort((p, q) -> Double.compare(p[0], q[0]));
            for (int i = 0; i < Math.min(3, cands.size()); i++) {
                double[] c = cands.get(i);
                net.minecraft.world.level.pathfinder.Path path = mob.getNavigation().createPath(BlockPos.containing(c[1], c[2], c[3]), 0);
                if (path != null && path.canReach()) return new Vec3(c[1], c[2], c[3]);
            }
            return null;
        }

        /** 경계 이동: 총을 낮춰 들고 고개를 좌우로 천천히 돌리며 살핌 */
        private void patrol(PmcSquad sq) {
            Vec3 heard = mob.mind.attention(mob.level().getGameTime());                             // 들은 소리 쪽을 살피고, 가까우면 확인하러 감 (12/11)
            if (heard != null) {
                mob.getLookControl().setLookAt(heard.x, heard.y + 1.2, heard.z, 20.0F, 30.0F);
                if (--repath > 0) return;
                repath = 20 + mob.random.nextInt(10);
                double dd = heard.distanceTo(mob.position());
                boolean leash = mob.home == null || heard.distanceToSqr(Vec3.atCenterOf(mob.home)) < 40 * 40;
                if (dd > 3 && dd < NpcConfig.INVESTIGATE.get() && leash) mob.getNavigation().moveTo(heard.x, heard.y, heard.z, 0.9);
                else mob.getNavigation().stop();
                return;
            }
            float sweep = Mth.sin(mob.tickCount * 0.045F + scanPhase) * 62.0F;
            float yaw = (mob.yBodyRot + sweep) * Mth.DEG_TO_RAD;
            mob.getLookControl().setLookAt(mob.getX() - Mth.sin(yaw) * 8, mob.getEyeY() - 0.3, mob.getZ() + Mth.cos(yaw) * 8, 8.0F, 30.0F);
            if (--repath > 0) return;
            repath = 30 + mob.random.nextInt(20);
            Vec3 g = sq != null ? sq.patrolSpot(mob) : null;
            if (g == null && mob.home != null) g = Vec3.atBottomCenterOf(mob.home).add(mob.random.nextInt(17) - 8, 0, mob.random.nextInt(17) - 8);
            if (g != null) mob.getNavigation().moveTo(g.x, g.y, g.z, 0.8);
        }
    }


    /** 눈에서 표적까지의 사선에 아군(같은 세력)이나 적이 아닌 사람(중립 플레이어 등)이 끼어 있지 않은지 */
    boolean lineClear(LivingEntity t) {
        Vec3 eye = this.getEyePosition(), aim = t.position().add(0, t.getBbHeight() * 0.6, 0);
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(eye, aim).inflate(1.0);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box, x -> x != this && x != t && x.isAlive())) {
            boolean friend = e instanceof PmcEntity o ? o.role.faction == role.faction : e instanceof Player && !enemyOf(e);
            if (friend && e.getBoundingBox().inflate(0.3).clip(eye, aim).isPresent()) return false;
        }
        return true;
    }

    // ================================================================ 시민
    void setPanic(boolean b) { if (this.entityData.get(PANIC) != b) this.entityData.set(PANIC, b); }

    private void angerAt(LivingEntity t, int ticks) {
        angerTarget = t; angerUntil = this.level().getGameTime() + ticks; fleeFrom = null;
        if (action() == PmcAction.COWER || action() == PmcAction.WAVE || action() == PmcAction.SURRENDER) setAction(PmcAction.NONE);
        voice("cv_angry");
    }

    void fleeFromT(LivingEntity t, int ticks) {
        fleeFrom = t; fleeUntil = this.level().getGameTime() + ticks; angerTarget = null;
        if (action() == PmcAction.WAVE) setAction(PmcAction.NONE);
    }

    /** 주변에서 위험한 일이 생김 (총격·죽음·비명): 성격에 따라 도망 또는 가세 */
    void scare(LivingEntity src) {
        if (!civilian() || angerTarget != null) return;
        if (src instanceof Player p && (personality == Personality.HOTHEAD || personality == Personality.BRAVE && this.random.nextFloat() < 0.4F)) { angerAt(p, 600); return; }
        if (src instanceof Player p && personality == Personality.ARMED) { angerAt(p, 600); return; }
        fleeFromT(src, 300 + this.random.nextInt(200));
    }

    /** 플레이어에게 맞은 시민: 성격마다 다르게 */
    private void citizenHurtBy(Player p) {
        if (p.isCreative() || p.isSpectator()) return;
        long now = this.level().getGameTime();
        hitsTaken++;
        StateLaw.crime(this, p, false);
        switch (personality) {
            case TIMID -> { fleeFromT(p, 600); voice("cv_help"); }
            case NORMAL -> {
                if (hitsTaken >= 2 && this.distanceTo(p) < 4 || this.random.nextFloat() < 0.2F) angerAt(p, 300);
                else { fleeFromT(p, 400); voice("cv_help"); }
            }
            case BRAVE -> angerAt(p, 600);
            case HOTHEAD -> {
                angerAt(p, 1200);
                for (PmcEntity c : this.level().getEntitiesOfClass(PmcEntity.class, this.getBoundingBox().inflate(12), x -> x != this && x.civilian() && x.isAlive()))
                    if (c.personality == Personality.BRAVE || c.personality == Personality.HOTHEAD || c.personality == Personality.NORMAL && c.random.nextBoolean()) c.angerAt(p, 600);
            }
            case FEARFUL -> {
                if (action() == PmcAction.SURRENDER) { setAction(PmcAction.NONE); fleeFromT(p, 600); voice("cv_help"); }   // 항복했는데도 때리면 도망
                else { cancelAction(); setAction(PmcAction.SURRENDER); surrenderUntil = now + 200; fleeFrom = p; angerTarget = null; voice("cv_plead"); }
            }
            case ARMED -> angerAt(p, 900);
        }
        for (PmcEntity c : this.level().getEntitiesOfClass(PmcEntity.class, this.getBoundingBox().inflate(12), x -> x != this && x.civilian() && x.isAlive() && x.angerTarget == null))
            c.scare(p);
    }

    static class CitizenGoal extends Goal {
        private final PmcEntity mob;
        private int repath, stuckT;
        private double lastD;
        CitizenGoal(PmcEntity mob) { this.mob = mob; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return mob.civilian(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            long now = mob.level().getGameTime();
            PmcAction a = mob.action();
            if (mob.punchCd > 0) mob.punchCd--;
            if (mob.greetCd > 0) mob.greetCd--;
            if (mob.screamCd > 0) mob.screamCd--;
            if (mob.home == null) mob.home = mob.blockPosition();
            if (a.lying() || a.med() || a == PmcAction.FLASHED || a == PmcAction.PUNCH || a == PmcAction.GETUP) { mob.entityData.set(AIMING, false); return; }
            if (a == PmcAction.CARAVAN_UNPACK || a == PmcAction.CARAVAN_PACK) { mob.getNavigation().stop(); return; }   // 캐러밴: 짐 풀기 · 싸기 중엔 제자리

            if (a == PmcAction.SURRENDER) {                                   // 두 손 들고 버팀
                mob.setPanic(false);
                if (mob.fleeFrom != null) mob.getLookControl().setLookAt(mob.fleeFrom, 30, 30);
                if (now > mob.surrenderUntil) { mob.setAction(PmcAction.NONE); if (mob.fleeFrom != null) mob.fleeFromT(mob.fleeFrom, 300); }
                return;
            }
            // 감염체·ACR 이 가까우면 비명 지르고 도망
            LivingEntity threat = null; double best = 14 * 14;
            for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(14),
                    x -> x.isAlive() && (EncroachEvents.isInfected(x) || x instanceof PmcEntity p && p.role.faction == Faction.ACR))) {
                double d = e.distanceToSqr(mob);
                if (d < best && mob.sees(e)) { best = d; threat = e; }
            }
            if (threat != null && mob.isCaravan() && EncroachEvents.isInfected(threat)) mob.maskHold = Math.max(mob.maskHold, 200);   // 감염체가 보이면 방독면 (12/11)
            if (threat != null && mob.isCaravan() && mob.packedDown() && EncroachEvents.isInfected(threat) && best > 36 && mob.angerTarget == null && mob.fleeFrom == null) {
                if (a == PmcAction.NONE || a == PmcAction.CARAVAN_WATCH) mob.setAction(PmcAction.CARAVAN_ALERT);   // 캐러밴 상인: 6칸 밖 감염체는 경계만 (호위가 막음)
                mob.getNavigation().stop(); mob.getLookControl().setLookAt(threat, 30, 30);
                return;
            }
            if (threat != null && mob.isCaravan() && (a == PmcAction.CARAVAN_WATCH || a == PmcAction.CARAVAN_ALERT || a == PmcAction.CARAVAN_OFFER)) mob.setAction(PmcAction.NONE);
            if (threat != null) {
                if (mob.angerTarget == null || mob.personality != Personality.ARMED || EncroachEvents.isInfected(threat) && best < 9) { mob.fleeFrom = threat; mob.fleeUntil = now + 200; mob.angerTarget = null; }
                if (mob.screamCd <= 0) { mob.voice("cv_scream"); mob.screamCd = 140 + mob.random.nextInt(80); }
            }
            LivingEntity ang = mob.angerTarget;
            if (ang != null && (!ang.isAlive() || now > mob.angerUntil || ang.distanceTo(mob) > 32 || ang instanceof Player p && (p.isCreative() || p.isSpectator()))) mob.angerTarget = ang = null;
            if (ang != null) { fight(ang); return; }
            mob.entityData.set(AIMING, false);
            if (mob.fleeFrom != null && (now > mob.fleeUntil || !mob.fleeFrom.isAlive())) mob.fleeFrom = null;
            if (mob.fleeFrom != null) { flee(mob.fleeFrom); return; }
            mob.setPanic(false);
            if (a == PmcAction.COWER) mob.setAction(PmcAction.NONE);
            idle(now);
        }

        private void flee(LivingEntity from) {
            double d = mob.distanceTo(from);
            if (mob.action() == PmcAction.COWER) {                            // 웅크려 있다가 위협이 멀어지면 다시 뜀
                mob.getLookControl().setLookAt(from, 30, 30);
                if (d > 7) mob.setAction(PmcAction.NONE); else return;
            }
            mob.setPanic(true);
            if (d < 3.0 && Math.abs(d - lastD) < 0.05) stuckT++; else stuckT = Math.max(0, stuckT - 1);
            lastD = d;
            if (stuckT > 25) {                                                 // 몰렸음
                stuckT = 0;
                switch (mob.personality) {
                    case TIMID, FEARFUL -> { mob.setAction(PmcAction.COWER); mob.voice("cv_plead"); return; }
                    default -> { if (from instanceof Player || mob.personality == Personality.BRAVE) { mob.angerAt(from, 200); return; } }
                }
            }
            if (--repath > 0) return;
            repath = 10;
            Vec3 to = null;
            PmcEntity guard = null; double gd = 40 * 40;                       // 가까운 경찰·군인 쪽으로 (도망칠 대상이 그들이 아니면)
            for (PmcEntity g : mob.level().getEntitiesOfClass(PmcEntity.class, mob.getBoundingBox().inflate(40), x -> x.isAlive() && x.role.armedState() && !x.downed())) {
                double dd = g.distanceToSqr(mob);
                if (dd < gd && g.distanceToSqr(from) > 16) { gd = dd; guard = g; }
            }
            if (guard != null && guard.distanceToSqr(from) > mob.distanceToSqr(from)) to = guard.position();
            if (to == null) {
                Vec3 away = mob.position().subtract(from.position()).multiply(1, 0, 1);
                away = away.lengthSqr() < 1e-3 ? new Vec3(mob.random.nextDouble() - 0.5, 0, mob.random.nextDouble() - 0.5).normalize() : away.normalize();
                to = mob.position().add(away.yRot((mob.random.nextFloat() - 0.5F) * 1.2F).scale(12));
            }
            mob.getNavigation().moveTo(to.x, to.y, to.z, 1.35);
        }

        private void fight(LivingEntity t) {
            mob.setPanic(false);
            if (mob.action() == PmcAction.COWER || mob.action() == PmcAction.WAVE) mob.setAction(PmcAction.NONE);
            double d = mob.distanceTo(t);
            boolean see = mob.sees(t);
            mob.getLookControl().setLookAt(t, 30, 30);
            boolean gunHand = mob.personality == Personality.ARMED && !mob.getMainHandItem().isEmpty() && EncroachMod.TACZ;
            if (gunHand) {                                                     // 무장 시민: 거리를 두고 권총
                mob.entityData.set(AIMING, see && d < 18);
                if (d > 10 || !see) { if (--repath <= 0) { repath = 10; mob.getNavigation().moveTo(t, 1.1); } }
                else { mob.getNavigation().stop(); mob.lookAt(t, 30, 30); mob.yBodyRot = mob.getYRot(); if (d < 5) mob.getMoveControl().strafe(-0.4F, 0); }
                if (see && d < 18 && mob.fireCd <= 0 && mob.reloadT == 0 && mob.fireAt(t, 3.0F)) mob.fireCd = 14 + mob.random.nextInt(16);
                return;
            }
            mob.entityData.set(AIMING, false);
            if (d > 1.9) { if (--repath <= 0) { repath = 6; mob.getNavigation().moveTo(t, 1.2); } return; }
            mob.getNavigation().stop();
            if (mob.punchCd <= 0) { mob.punchTarget = t; mob.setAction(PmcAction.PUNCH); mob.punchCd = 14 + mob.random.nextInt(8); }
        }

        private void idle(long now) {
            if (mob.tradePartner != null && now < mob.tradeUntil && mob.tradePartner.isAlive() && mob.distanceTo(mob.tradePartner) < 8) {   // 거래 중: 손님을 봄
                mob.getNavigation().stop(); mob.getLookControl().setLookAt(mob.tradePartner, 30, 30); return;
            }
            Entity lead = mob.follow != null && mob.level() instanceof ServerLevel sl ? (sl.getPlayerByUUID(mob.follow) != null ? sl.getPlayerByUUID(mob.follow) : sl.getEntity(mob.follow)) : null;
            if (lead != null && lead.isAlive()) {                              // 피난민: 호위병을 따라감
                mob.home = lead.blockPosition();
                if (mob.distanceTo(lead) > 5 && --repath <= 0) { repath = 10; mob.getNavigation().moveTo(lead, mob.distanceTo(lead) > 10 ? 1.1 : 0.85); return; }
            } else if (mob.follow != null && lead == null && mob.tickCount % 200 == 0) mob.follow = null;
            Player p = mob.level().getNearestPlayer(mob, 6);
            if (p != null && !p.isSpectator()) {
                mob.getLookControl().setLookAt(p, 20, 20);
                if (mob.greetCd <= 0 && mob.distanceTo(p) < 5 && mob.random.nextInt(40) == 0 && mob.action() == PmcAction.NONE && !StateLaw.wanted(p, now)) {
                    mob.getNavigation().stop(); mob.lookAt(p, 60, 60); mob.setAction(PmcAction.WAVE); mob.voice("cv_greet"); mob.greetCd = 1200 + mob.random.nextInt(1200);
                    return;
                }
            }
            if (--repath > 0) return;
            repath = 80 + mob.random.nextInt(160);
            if (mob.random.nextInt(3) == 0) return;                           // 가만히 서 있기도 함
            Vec3 c = Vec3.atBottomCenterOf(mob.home);
            int r = lead != null ? 4 : mob.role == Role.TRADER && mob.follow == null ? 1 : 10;
            mob.getNavigation().moveTo(c.x + mob.random.nextInt(2 * r + 1) - r, c.y, c.z + mob.random.nextInt(2 * r + 1) - r, 0.6);
        }
    }

    // ================================================================ 상인
    @Override
    protected net.minecraft.world.InteractionResult mobInteract(Player p, net.minecraft.world.InteractionHand hand) {
        if (this.role == Role.WHEEL_LEADER && this.isAlive() && hand == net.minecraft.world.InteractionHand.MAIN_HAND && Wheel.post(this) != null) {   // 녹슨 바퀴 우두머리: 통행료 대화 (12/12)
            if (!this.level().isClientSide && p instanceof ServerPlayer sp) com.example.encroach.wheel.WheelDialogue.start(sp, this);
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (crow() && this.isAlive() && hand == net.minecraft.world.InteractionHand.MAIN_HAND) {   // 까마귀 우편: 정보 거래 대화 (캐러밴과 같은 화면 · 카메라)
            if (!this.level().isClientSide && p instanceof ServerPlayer sp) com.example.encroach.crow.CrowDialogue.start(sp, this);
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (role != Role.TRADER || !this.isAlive() || hand != net.minecraft.world.InteractionHand.MAIN_HAND) return super.mobInteract(p, hand);
        if (isCaravan()) {                                                                 // 캐러밴 상인: 대화 (3인칭 대각선 카메라 · 12/10 · 77)
            if (!this.level().isClientSide && p instanceof ServerPlayer sp) com.example.encroach.caravan.dialogue.CaravanDialogue.start(sp, this);
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!this.level().isClientSide && p instanceof ServerPlayer sp) {
            if (angerTarget == p || StateLaw.wanted(sp, this.level().getGameTime()) || fleeFrom == p) { voice("cv_angry"); return net.minecraft.world.InteractionResult.CONSUME; }
            if (com.example.encroach.rep.Reputation.hostile(sp)) {                        // 평판 '적대': 모든 상인 거래 거절 (캐러밴은 대화로)
                voice("cv_angry"); sp.displayClientMessage(Component.translatable("rep.encroach.refuse").withStyle(ChatFormatting.RED), true); return net.minecraft.world.InteractionResult.CONSUME;
            }
            tradePartner = p; tradeUntil = this.level().getGameTime() + 200;
            this.getNavigation().stop();
            voice("cv_greet");
            if (isCaravan() && (action() == PmcAction.NONE || action() == PmcAction.CARAVAN_WATCH)) caravanAction(PmcAction.CARAVAN_OFFER);
            com.example.encroach.econ.Trades.open(sp, this);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    // ================================================================ 업기 (탈것)
    @Override public LivingEntity getControllingPassenger() { return null; }
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dims, float scale) { return new Vec3(0, 1.2, -0.32); }   // 목 뒤 어깨 위
    @Override public boolean isPushable() { return !downed() && super.isPushable(); }

    // ================================================================ 기타
    @Override public boolean isAlliedTo(Entity o) {
        if (o instanceof PmcEntity p) return p.role.faction == role.faction;
        if (role.faction == Faction.STATE && (o instanceof net.minecraft.world.entity.npc.AbstractVillager || o instanceof net.minecraft.world.entity.animal.IronGolem)) return true;
        return super.isAlliedTo(o);
    }
    @Override public boolean shouldDespawnInPeaceful() { return role.faction == Faction.ACR; }
    @Override public boolean isPreventingPlayerRest(Player p) { return role.faction == Faction.ACR && super.isPreventingPlayerRest(p); }
    @Override public boolean removeWhenFarAway(double d) { return (home == null || gang()) && rescueFor == null && d > 128 * 128; }   // 갱단은 멀어지면 사라짐 (거점 = 스폰 자리)
    @Override public boolean canBeLeashed() { return false; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return vigil() && role != Role.VIGIL_PRIEST ? null : SoundEvents.PLAYER_HURT; }   // 비질리아 신도는 아파도 소리 없음 (12/12)
    @Override protected SoundEvent getDeathSound() { return vigil() && role != Role.VIGIL_PRIEST ? null : SoundEvents.PLAYER_DEATH; }
    /** 비질리아: 발소리 · 착지 소리 없음 (12/12) */
    @Override protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState st) { if (!vigil()) super.playStepSound(pos, st); }
    @Override protected void playBlockFallSound() { if (!vigil()) super.playBlockFallSound(); }
    /** 비질리아가 엎드리면(갱단 자세 5) 몸통이 낮아짐 — 맞히기 어렵고 눈에 덜 띔 (12/12) */
    @Override
    public EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        if (role != null && vigil() && gangPose() == 5) return EntityDimensions.scalable(0.9F, 0.6F).withEyeHeight(0.45F);   // 생성 도중(role 전)에도 불림
        if (role != null && boss() && gangPose() == 4) return EntityDimensions.scalable(0.6F, 1.1F).withEyeHeight(0.95F);   // 비다 데스슬라이딩: 앉아 미끄러짐 (맞히기 어려움)
        if (role != null && boss() && gangPose() == 5) return EntityDimensions.scalable(0.6F, 1.35F).withEyeHeight(1.15F);  // 비다 앉아 쏴
        return super.getDefaultDimensions(pose);
    }
    @Override protected SoundEvent getAmbientSound() { return null; }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        if (crow()) {                                                                  // 까마귀: 맞으면 바로 연막 · 사라짐 (때린 사람은 7일 거래 끊김)
            boolean ok = super.hurt(src, amount);
            if (ok) Crow.onHurt(this, src);
            return ok;
        }
        if (src.getEntity() instanceof PmcEntity o && o != this && o.role.faction == role.faction) return false;   // 같은 세력끼리는 오사(총알·수류탄) 피해 없음
        if (gang()) amount = GangArmorHit.reduce(this, src, amount);                    // 갱단 방탄복: 몸통에 맞으면 줄어듦 (12/12)
        if (downed()) amount *= 0.6F;                                                  // 쓰러진 대원은 조금 덜 맞음 (엎드림)
        float before = this.getHealth();
        boolean lethal = amount >= before;
        // 한 번에 크게 맞아 쓰러질 상황: 낮은 확률로 숨이 붙어 빈사
        if (lethal && !downed() && this.random.nextFloat() < 0.18F && squadCanRescue()) {
            amount = Math.max(0, before - 1.0F);
        }
        boolean ok = super.hurt(src, amount);
        if (ok && boss()) Vida.onHurt(this, src);                                    // 비다 (12/13): 경계 + 때린 쪽으로 · 그 상대를 노림
        if (!ok) return false;
        if (src.is(DamageTypeTags.IS_EXPLOSION)) explodedRecently = true;
        mind.onHurt(this, amount);                                                      // 사기 (12/11)
        if ((action().med() || action().throwing()) && amount >= 4.0F) cancelAction();
        if (this.isAlive()) {
            if (src.getEntity() instanceof LivingEntity att && !(att instanceof PmcEntity p && p.role.faction == role.faction)) {
                if (att instanceof Player pl && role.faction == Faction.STATE) {
                    if (isCaravan() && pl instanceof ServerPlayer sp && !pl.isCreative() && !pl.isSpectator()) { if (action().caravan()) setAction(PmcAction.NONE); com.example.encroach.caravan.CaravanEvents.hit(this, sp); }
                    if (civilian()) citizenHurtBy(pl);
                    else StateLaw.assault(this, pl);
                } else {
                    PmcSquad sq = squad();
                    if (wheel() && att instanceof Player pl && !pl.isCreative() && !pl.isSpectator()) Wheel.markHostile(this, pl, this.level().getGameTime());   // 녹슨 바퀴: 때리면 바로 검문소 전체 적대 (12/12)
                    if (fang() && att instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && this.level() instanceof net.minecraft.server.level.ServerLevel sl0) {   // 굶주린 송곳니: 때리면 바로 덮침 (12/12)
                        Fang.Post fpo = Fang.post(this);
                        var fh = fpo == null ? null : com.example.encroach.fang.FangMod.hunt(fpo.hunt());
                        if (fh != null) com.example.encroach.fang.FangMod.rush(sl0, fh, pl);
                    }
                    if (sq != null) { sq.spot(att, this.level().getGameTime()); if (sq.focus == null) { sq.focus = att; sq.lastSeen = this.level().getGameTime(); } }
                    if (civilian()) { fleeFrom = att; fleeUntil = this.level().getGameTime() + 400; }
                }
            }
            if (rescueStage > 0 && amount >= 6.0F && this.random.nextFloat() < 0.3F) endRescue(false);
            if (!downed() && this.getHealth() < this.getMaxHealth() * 0.27F && (this.getHealth() <= 1.0F || this.random.nextFloat() < 0.22F) && squadCanRescue()) goDown();
        }
        return true;
    }

    private boolean squadCanRescue() {
        PmcSquad sq = squad();
        return sq != null && sq.ableCount(this) > 0;
    }

    @Override
    public void die(DamageSource src) {
        if (!this.level().isClientSide) {
            if (buddy != null) { PmcEntity b = buddy; if (rescueStage > 0) endRescue(false); else { b.endRescue(false); } }
            for (Entity p : this.getPassengers()) p.stopRiding();
            ZcGear.strip(this);                                                          // 장비는 떨구지 않음
            gun = ItemStack.EMPTY;
            for (EquipmentSlot s : EquipmentSlot.values()) this.setItemSlot(s, ItemStack.EMPTY);
            if (rescueFor != null && this.level() instanceof ServerLevel sl) com.example.encroach.quest.QuestData.rescueDied(sl.getServer(), rescueFor, this.getUUID());
            if (gang() && src.getEntity() instanceof ServerPlayer sp && !sp.isCreative()) com.example.encroach.rep.Reputation.add(sp, 4, "gangkill:" + this.getId(), 1);
            if (boss()) { setGangPose(0); setAction(PmcAction.GANG_VIDA_FALL); Vida.onDie(this); }       // 비다 (12/13): 앞으로 무너짐 (바닐라 옆으로 넘어짐은 PmcRenderer 에서 끔)   // 약탈 갱단을 잡으면 국가 평판 +4 (12/11)
            if (!civilian()) voice("man_down");
            else {
                if (src.getEntity() instanceof Player pl) StateLaw.crime(this, pl, true);
                for (PmcEntity c : this.level().getEntitiesOfClass(PmcEntity.class, this.getBoundingBox().inflate(14), x -> x != this && x.civilian() && x.isAlive()))
                    c.scare(src.getEntity() instanceof LivingEntity le ? le : this);
            }
        }
        super.die(src);
    }

    // 지금은 NPC가 죽어도 아무것도 떨어지지 않음 (전리품·장비·전리품 테이블 모두 막음)
    @Override protected void dropCustomDeathLoot(ServerLevel sl, DamageSource src, boolean recent) {}
    @Override protected void dropEquipment() {}
    /** 비다 (12/13 사용자): 쓰러짐 동작이 끝나면 연기로 사라지지 않고 그 모습 · 그 자리 그대로 시체(VidaCorpseEntity)로 바뀜 */
    @Override protected void tickDeath() {
        if (role == null || !boss()) { super.tickDeath(); return; }
        ++this.deathTime;
        if (this.deathTime >= 21 && !this.level().isClientSide() && !this.isRemoved()) {
            if (this.level() instanceof ServerLevel sl) VidaCorpseEntity.spawnFrom(sl, this);
            this.remove(RemovalReason.KILLED);
        }
    }
    @Override protected boolean shouldDropLoot() { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (squadId != null) tag.putUUID("Squad", squadId);
        tag.putInt("Slot", slot);
        if (home != null) tag.putLong("Home", home.asLong());
        tag.putInt("Theme", theme);
        tag.putInt("Variant", variant());
        tag.putInt("Mag", mag);
        tag.put("Nades", new IntArrayTag(nades));
        tag.put("Meds", new IntArrayTag(meds));
        if (!gun.isEmpty()) tag.put("Gun", gun.save(this.registryAccess()));
        tag.putString("Pers", personality.name());
        tag.put("Mind", mind.save());
        if (gang()) { tag.putInt("GangGear", gangGear()); if (meleeId != null) tag.putString("Melee", meleeId); }
        if (follow != null) tag.putUUID("Follow", follow);
        if (rescueFor != null) tag.putUUID("RescueFor", rescueFor);
        if (role == Role.TRADER) { tag.put("Offers", com.example.encroach.econ.Trades.save(offers, this.registryAccess())); tag.putLong("OffersDay", offersDay); }
        if (packedDown()) { org.joml.Vector3f pp = packPos(); tag.putFloat("PackX", pp.x); tag.putFloat("PackY", pp.y); tag.putFloat("PackZ", pp.z); tag.putFloat("PackYaw", packYaw()); }
    }

    /** 저장된 NPC 의 최대 체력이 역할 체력과 다르면(예전 버전에서 생긴 NPC) 맞추고, 지금 체력은 비율 그대로 (요구 #289) */
    private void fixMaxHealth() {
        var a = this.getAttribute(Attributes.MAX_HEALTH);
        if (a == null || Math.abs(a.getBaseValue() - role.hp) < 0.01) return;
        float ratio = this.getHealth() / Math.max(1F, this.getMaxHealth());
        a.setBaseValue(role.hp);
        this.setHealth(Math.max(1F, this.getMaxHealth() * ratio));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        fixMaxHealth();
        if (tag.hasUUID("Squad")) squadId = tag.getUUID("Squad");
        slot = tag.getInt("Slot");
        if (tag.contains("Home")) home = BlockPos.of(tag.getLong("Home"));
        theme = tag.contains("Theme") ? tag.getInt("Theme") : -1;
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        if (tag.contains("PackX")) {                                      // 캐러밴 상인: 내려놓은 배낭
            this.entityData.set(PACK_POS, new org.joml.Vector3f(tag.getFloat("PackX"), tag.getFloat("PackY"), tag.getFloat("PackZ")));
            this.entityData.set(PACK_YAW, tag.getFloat("PackYaw"));
            this.entityData.set(PACK_DOWN, true);
        }
        mag = tag.contains("Mag") ? tag.getInt("Mag") : role.mag;
        if (tag.contains("Nades")) { int[] n = tag.getIntArray("Nades"); if (n.length == 4) nades = n; }
        if (tag.contains("Meds")) { int[] m = tag.getIntArray("Meds"); if (m.length == 10) meds = m; else if (m.length == 7) { meds = java.util.Arrays.copyOf(m, 10); } }
        if (tag.hasUUID("Follow")) follow = tag.getUUID("Follow");
        if (tag.hasUUID("RescueFor")) rescueFor = tag.getUUID("RescueFor");
        if (tag.contains("Offers")) { offers.clear(); offers.addAll(com.example.encroach.econ.Trades.load(tag.getList("Offers", 10), this.registryAccess())); offersDay = tag.getLong("OffersDay"); }
        if (tag.contains("Pers")) try { personality = Personality.valueOf(tag.getString("Pers")); } catch (IllegalArgumentException ignored) {}
        if (tag.contains("Mind")) mind.load(tag.getCompound("Mind"));
        if (tag.contains("GangGear")) setGangGear(tag.getInt("GangGear"));
        if (tag.contains("Melee")) meleeId = tag.getString("Melee");
        if (tag.contains("Gun")) { ItemStack g = ItemStack.parseOptional(this.registryAccess(), tag.getCompound("Gun")); if (!g.isEmpty()) this.setItemSlot(EquipmentSlot.MAINHAND, g); }
    }

    public void setHome(BlockPos p) { this.home = p; this.setPersistenceRequired(); }
}

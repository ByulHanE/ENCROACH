package com.example.encroach.entity;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.PhaseGate;
import com.example.encroach.core.Reanimation;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.HeadlessEntity;
import com.example.encroach.entity.infected.InfectedCrawlerEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, EncroachMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedHumanEntity>> INFECTED_HUMAN = ENTITIES.register("infected_human",
            () -> EntityType.Builder.of(InfectedHumanEntity::new, MobCategory.MONSTER).sized(0.6f, 2.1f).eyeHeight(1.785f)
                    .clientTrackingRange(8).build("infected_human"));

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedCrawlerEntity>> INFECTED_CRAWLER = ENTITIES.register("infected_crawler",
            () -> EntityType.Builder.of(InfectedCrawlerEntity::new, MobCategory.MONSTER).sized(0.9f, 0.5f).eyeHeight(0.35f)
                    .clientTrackingRange(8).build("infected_crawler"));
    public static final DeferredHolder<EntityType<?>, EntityType<HeadlessEntity>> HEADLESS = ENTITIES.register("headless",
            () -> EntityType.Builder.of(HeadlessEntity::new, MobCategory.MONSTER).sized(0.6f, 1.75f).eyeHeight(1.5f)
                    .clientTrackingRange(8).build("headless"));





    /** 알구더기: 감염 알에서 부화하는 작은 구더기 */

    /** 날아다니는 감염체: 감염 박쥐(정찰·떼), 감염 팬텀(급강하), 운반충(구더기 폭격) */
    /** 바다 감염체: 포자 복어, 부패 거북(물·뭍), 칠성 연어(떼), 의태 아홀로틀(물·뭍) + 바다 보스 심연의 장로, 그 투사체들 */
    /** 보스의 털(가시털 유충이 됨)·산성 덩어리 */
    /** 가시털 유충: 보스의 털이 땅에서 깨어난 작은 기생충 */
    /** [예정 — 프롬프트 · 모델 미제작] 2-4 H 가축 감염 재탄생 — 감염 양 · 소 · 돼지 · 닭 (자리만: 임시 큐브 모델) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> INFECTED_SHEEP = livestock("infected_sheep", 0.9f, 1.47f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> INFECTED_COW = livestock("infected_cow", 0.9f, 1.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> INFECTED_HOG = livestock("infected_hog", 0.9f, 1.15f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedWolfEntity>> INFECTED_WOLF = ENTITIES.register("infected_wolf",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedWolfEntity::new, MobCategory.MONSTER).sized(0.7f, 1.06f).eyeHeight(0.9f).clientTrackingRange(8).build("infected_wolf"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedHorseEntity>> INFECTED_HORSE = ENTITIES.register("infected_horse",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedHorseEntity::new, MobCategory.MONSTER).sized(1.3f, 2.2f).eyeHeight(1.9f).clientTrackingRange(10).build("infected_horse"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.InfectedVillagerEntity>> INFECTED_VILLAGER = ENTITIES.register("infected_villager",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.InfectedVillagerEntity::new, MobCategory.MONSTER).sized(0.6f, 2.09f).eyeHeight(1.78f).clientTrackingRange(8).build("infected_villager"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.SoldierZombieEntity>> SOLDIER_ZOMBIE = ENTITIES.register("soldier_zombie",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.SoldierZombieEntity::new, MobCategory.MONSTER).sized(0.6f, 2.21f).eyeHeight(1.9f).clientTrackingRange(8).build("soldier_zombie"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.HazmatZombieEntity>> HAZMAT_ZOMBIE = ENTITIES.register("hazmat_zombie",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.HazmatZombieEntity::new, MobCategory.MONSTER).sized(0.6f, 1.89f).eyeHeight(1.6f).clientTrackingRange(8).build("hazmat_zombie"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.CommanderEntity>> COMMANDER = ENTITIES.register("commander",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.CommanderEntity::new, MobCategory.MONSTER).sized(2.0f, 2.85f).eyeHeight(2.4f).clientTrackingRange(12).fireImmune().build("commander"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar1Entity>> MUTANT_PILLAR_1 = ENTITIES.register("mutant_pillar_1",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar1Entity::new, MobCategory.MONSTER).sized(1.0f, 1.8f).clientTrackingRange(10).build("mutant_pillar_1"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar2Entity>> MUTANT_PILLAR_2 = ENTITIES.register("mutant_pillar_2",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar2Entity::new, MobCategory.MONSTER).sized(1.4f, 3.3f).clientTrackingRange(10).build("mutant_pillar_2"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar3Entity>> MUTANT_PILLAR_3 = ENTITIES.register("mutant_pillar_3",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar3Entity::new, MobCategory.MONSTER).sized(2.0f, 5.2f).clientTrackingRange(12).build("mutant_pillar_3"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar4Entity>> MUTANT_PILLAR_4 = ENTITIES.register("mutant_pillar_4",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar4Entity::new, MobCategory.MONSTER).sized(2.6f, 7.3f).clientTrackingRange(12).build("mutant_pillar_4"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantTumorColonyEntity>> MUTANT_TUMOR_COLONY = ENTITIES.register("mutant_tumor_colony",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantTumorColonyEntity::new, MobCategory.MONSTER).sized(2.2f, 5.4f).clientTrackingRange(12).build("mutant_tumor_colony"));
    /** 토르크 트리아스: 진흙 갑옷을 두른 거대한 감염 멧돼지 (중급 엘리트 돌격병) — 가축 재탄생으로도 생김 */
    /** 마나낭갈: 감염된 살로 부풀린 거대한 가스 주머니 — 공중 확산자 (히트박스는 주머니만, 촉수는 아래로 늘어짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownSpearEntity>> THROWN_SPEAR = ENTITIES.register("thrown_spear",   // 요구 #305 던진 나무 창
            () -> EntityType.Builder.<ThrownSpearEntity>of(ThrownSpearEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20).build("thrown_spear"));
    /** 코카트리스: 알을 품느라 배가 터진 닭 (하급 떼 · 알 퍼뜨리기) — 가축 재탄생 · 감염 알 품기로도 생김 */
    /** 조로구모: 안에서부터 터진 거미 — 덫술사 (거미줄 덫 · 고치 · 천장 끌어올리기) */
    private static DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> livestock(String id, float w, float h) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedLivestockEntity::new, MobCategory.MONSTER).sized(w, h).clientTrackingRange(8).build(id));
    }
    /** 담즙 짐꾼: 오염 감염체 (맞으면 음식 오염) */
    /** 담즙 짐꾼이 던진 작은 방광 · 짐 내리기 때 내리꽂은 뼈 지게(장식) */
    /** 탐식자: 시체를 먹고 자라는 꼽추 인간형 (스택마다 크기 +8% → SCALE 속성) */
    /** 다 쓰고 던진 빈 인젝터 (장식: 날아가 튕기며 떨어지고 20초 뒤 사라짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<SpentInjectorEntity>> SPENT_INJECTOR = ENTITIES.register("spent_injector",
            () -> EntityType.Builder.<SpentInjectorEntity>of(SpentInjectorEntity::new, MobCategory.MISC).sized(0.25f, 0.2f)
                    .clientTrackingRange(8).updateInterval(1).setShouldReceiveVelocityUpdates(true).noSummon().build("spent_injector"));
    /** FGM-148 재블린 미사일 (요구 #263): 높이 솟았다 내리꽂히므로 멀리서도 보이게 추적 거리 넉넉히 */
    public static final DeferredHolder<EntityType<?>, EntityType<JavelinMissileEntity>> JAVELIN_MISSILE = ENTITIES.register("javelin_missile",
            () -> EntityType.Builder.<JavelinMissileEntity>of(JavelinMissileEntity::new, MobCategory.MISC).sized(0.3f, 0.3f)
                    .clientTrackingRange(16).updateInterval(1).setShouldReceiveVelocityUpdates(true).noSummon().build("javelin_missile"));
    /** 보스 비다의 시체 (12/13 사용자: 쓰러진 모습 · 위치 그대로 · 10분) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.VidaCorpseEntity>> VIDA_CORPSE = ENTITIES.register("vida_corpse",
            () -> EntityType.Builder.<com.example.encroach.entity.npc.VidaCorpseEntity>of(com.example.encroach.entity.npc.VidaCorpseEntity::new, MobCategory.MISC).sized(0.9f, 0.4f)
                    .clientTrackingRange(10).updateInterval(20).noSummon().build("vida_corpse"));
    /** 보스 비다의 수류탄 (12/13 사용자: 각폭 — 머리 앞 공중 / 땅에서 터짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.VidaGrenadeEntity>> VIDA_GRENADE = ENTITIES.register("vida_grenade",
            () -> EntityType.Builder.<com.example.encroach.entity.npc.VidaGrenadeEntity>of(com.example.encroach.entity.npc.VidaGrenadeEntity::new, MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(8).updateInterval(1).noSummon().build("vida_grenade"));

    /** 신규 3종: 로펜(감염 팬텀 진화형) · 알프(올라타는 진드기) · 반려견 */
    /** 츠치코로비 v3: 감염 인간 7명 이상이 뭉친 공 · 다리로 디디며 굴러감 (히트박스 2.8 × 2.8, 합체로만 생김) */
    /** 튕겨 버린 담배꽁초 (떨어져 굴러가다 잠시 연기 · 얼마 뒤 사라짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.smoke.CigaretteButtEntity>> CIGARETTE_BUTT = ENTITIES.register("cigarette_butt",
            () -> EntityType.Builder.<com.example.encroach.smoke.CigaretteButtEntity>of(com.example.encroach.smoke.CigaretteButtEntity::new, MobCategory.MISC).sized(0.12f, 0.06f).clientTrackingRange(6).updateInterval(2).build("cigarette_butt"));


    /** 살점(감염 크리퍼가 터지고 남음) / 응집체(살점 5개가 모여 녹아 붙은 오리지널 감염체) */

    /** 비명자: 감염 박쥐 넷 이상이 합쳐져 생기는 변이체 (날아다님) */

    /** 군체의 어머니 (리워크): 둥지 감염 지대를 걸어 다니는 보육형 보스 — 키 4.5칸, 길이 7칸 (머리·꼬리·침·탯줄 관은 따로 맞는 부위) */
    /** 잠식 종양: 어머니가 산란관으로 심는 살 혹 (감염 지대 유지, 체력 20) */
    /** 죽은 몹이 남기는 시체 오브젝트 (5분 뒤 뼈, 다시 2분 뒤 사라짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<CorpseEntity>> CORPSE = ENTITIES.register("corpse",
            () -> EntityType.Builder.<CorpseEntity>of(CorpseEntity::new, MobCategory.MISC).sized(0.8f, 0.4f)
                    .clientTrackingRange(8).updateInterval(5).build("corpse"));

    /** 아르케 격리대응단(ACR) 대원 4병과: 소총수·산탄병·저격수·정화병 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_RIFLEMAN = pmc("acr_rifleman", com.example.encroach.entity.npc.PmcEntity.Role.RIFLEMAN);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_SHOTGUNNER = pmc("acr_shotgunner", com.example.encroach.entity.npc.PmcEntity.Role.SHOTGUNNER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_SNIPER = pmc("acr_sniper", com.example.encroach.entity.npc.PmcEntity.Role.SNIPER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_PURIFIER = pmc("acr_purifier", com.example.encroach.entity.npc.PmcEntity.Role.PURIFIER);
    // 국가 세력 (경찰·방역군·시민) — 플레이어와 중립
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_POLICE = pmc("state_police", com.example.encroach.entity.npc.PmcEntity.Role.POLICE);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_POLICE_RIOT = pmc("state_police_riot", com.example.encroach.entity.npc.PmcEntity.Role.POLICE_RIOT);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_SOLDIER = pmc("state_soldier", com.example.encroach.entity.npc.PmcEntity.Role.SOLDIER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_SOLDIER_MG = pmc("state_soldier_mg", com.example.encroach.entity.npc.PmcEntity.Role.SOLDIER_MG);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> CITIZEN = pmc("citizen", com.example.encroach.entity.npc.PmcEntity.Role.CITIZEN);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> TRADER = pmc("trader", com.example.encroach.entity.npc.PmcEntity.Role.TRADER);
    // 갱단 '잿빛 이빨' (12/11) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_LEADER = pmc("ash_teeth_leader", com.example.encroach.entity.npc.PmcEntity.Role.GANG_LEADER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_GUNNER = pmc("ash_teeth_gunner", com.example.encroach.entity.npc.PmcEntity.Role.GANG_GUNNER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_RUSHER = pmc("ash_teeth_rusher", com.example.encroach.entity.npc.PmcEntity.Role.GANG_RUSHER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_MELEE = pmc("ash_teeth_melee", com.example.encroach.entity.npc.PmcEntity.Role.GANG_MELEE);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_DECOY = pmc("ash_teeth_decoy", com.example.encroach.entity.npc.PmcEntity.Role.GANG_DECOY);
    // 까마귀 우편 정보상 (12/11) — Role.CROW, 맨 뒤
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> CROW_POST = pmc("crow_post", com.example.encroach.entity.npc.PmcEntity.Role.CROW);
    // 갱단 '녹슨 바퀴' 도로 갈취단 (12/12) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_LEADER = pmc("rusty_wheel_leader", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_LEADER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_GUNNER = pmc("rusty_wheel_gunner", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_GUNNER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_TOOL = pmc("rusty_wheel_tool", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_TOOL);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_SNIPER = pmc("rusty_wheel_sniper", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_SNIPER);
    // 갱단 '굶주린 송곳니' 교외 사냥꾼 (12/12) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_LEADER = pmc("hungry_fang_leader", com.example.encroach.entity.npc.PmcEntity.Role.FANG_LEADER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_BEATER = pmc("hungry_fang_beater", com.example.encroach.entity.npc.PmcEntity.Role.FANG_BEATER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_TRAPPER = pmc("hungry_fang_trapper", com.example.encroach.entity.npc.PmcEntity.Role.FANG_TRAPPER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_SHOOTER = pmc("hungry_fang_shooter", com.example.encroach.entity.npc.PmcEntity.Role.FANG_SHOOTER);
    // 갱단 '비질리아' 종말 이교도 (12/12) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_PRIEST = pmc("vigilia_priest", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_PRIEST);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_GUIDE = pmc("vigilia_guide", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_GUIDE);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_KEEPER = pmc("vigilia_keeper", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_KEEPER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_FOLLOWER = pmc("vigilia_follower", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_FOLLOWER);
    // 단독 보스 '비다' (12/13) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> BOSS_VIDA = pmc("boss_vida", com.example.encroach.entity.npc.PmcEntity.Role.BOSS_VIDA);
    public static java.util.List<DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>>> pmcTypes() {
        return java.util.List.of(ACR_RIFLEMAN, ACR_SHOTGUNNER, ACR_SNIPER, ACR_PURIFIER, STATE_POLICE, STATE_POLICE_RIOT, STATE_SOLDIER, STATE_SOLDIER_MG, CITIZEN, TRADER,
                GANG_LEADER, GANG_GUNNER, GANG_RUSHER, GANG_MELEE, GANG_DECOY, CROW_POST, WHEEL_LEADER, WHEEL_GUNNER, WHEEL_TOOL, WHEEL_SNIPER, FANG_LEADER, FANG_BEATER, FANG_TRAPPER, FANG_SHOOTER,
                VIGIL_PRIEST, VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER, BOSS_VIDA);
    }

    private static DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> pmc(String name, com.example.encroach.entity.npc.PmcEntity.Role role) {
        return ENTITIES.register(name, () -> EntityType.Builder.<com.example.encroach.entity.npc.PmcEntity>of((t, l) -> new com.example.encroach.entity.npc.PmcEntity(t, l, role), role.faction == com.example.encroach.entity.npc.PmcEntity.Faction.ACR ? MobCategory.MONSTER : MobCategory.MISC)
                .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10).build(name));
    }

    // 녹슨 바퀴 검문소 소품 — 견인차 (12/12). 충돌 상자는 정사각이라 차 가운데 2.4칸만 (차 길이 5칸)
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.prop.TowTruckEntity>> TOW_TRUCK = ENTITIES.register("rusty_wheel_tow_truck",
            () -> EntityType.Builder.<com.example.encroach.entity.prop.TowTruckEntity>of(com.example.encroach.entity.prop.TowTruckEntity::new, MobCategory.MISC).sized(2.4f, 2.5f)
                    .clientTrackingRange(10).updateInterval(20).build("rusty_wheel_tow_truck"));


    /** 신호 플레어 발사체 (바라보는 방향+위로 쏘아 올라가 붉게 타며 천천히 낙하 · 착지하면 빛나는 플레어) */
    public static final DeferredHolder<EntityType<?>, EntityType<FlareProjectile>> FLARE_PROJECTILE = ENTITIES.register("flare_projectile",
            () -> EntityType.Builder.<FlareProjectile>of(FlareProjectile::new, MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(10).updateInterval(1).setShouldReceiveVelocityUpdates(true).build("flare_projectile"));

    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(ModEntities::attributes);
        modBus.addListener(ModEntities::placements);
        modBus.addListener(ModEntities::setup);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(INFECTED_HUMAN.get(), InfectedHumanEntity.createAttributes().build());
        e.put(INFECTED_CRAWLER.get(), InfectedCrawlerEntity.createAttributes().build());
        e.put(HEADLESS.get(), HeadlessEntity.createAttributes().build());
        for (var lv : java.util.List.of(INFECTED_SHEEP, INFECTED_COW, INFECTED_HOG))
            e.put(lv.get(), com.example.encroach.entity.infected.land.InfectedLivestockEntity.createAttributes().build());
        e.put(INFECTED_WOLF.get(), com.example.encroach.entity.infected.land.InfectedWolfEntity.createAttributes().build());
        e.put(INFECTED_HORSE.get(), com.example.encroach.entity.infected.land.InfectedHorseEntity.createAttributes().build());
        e.put(INFECTED_VILLAGER.get(), com.example.encroach.entity.infected.InfectedVillagerEntity.createAttributes().build());
        e.put(SOLDIER_ZOMBIE.get(), com.example.encroach.entity.infected.SoldierZombieEntity.createAttributes().build());
        e.put(HAZMAT_ZOMBIE.get(), com.example.encroach.entity.infected.HazmatZombieEntity.createAttributes().build());
        e.put(COMMANDER.get(), com.example.encroach.entity.infected.CommanderEntity.createAttributes().build());
        e.put(MUTANT_PILLAR_1.get(), com.example.encroach.entity.infected.MutantPillar1Entity.createAttributes().build());
        e.put(MUTANT_PILLAR_2.get(), com.example.encroach.entity.infected.MutantPillar2Entity.createAttributes().build());
        e.put(MUTANT_PILLAR_3.get(), com.example.encroach.entity.infected.MutantPillar3Entity.createAttributes().build());
        e.put(MUTANT_PILLAR_4.get(), com.example.encroach.entity.infected.MutantPillar4Entity.createAttributes().build());
        e.put(MUTANT_TUMOR_COLONY.get(), com.example.encroach.entity.infected.MutantTumorColonyEntity.createAttributes().build());
        var roles = com.example.encroach.entity.npc.PmcEntity.Role.values();                  // pmcTypes() 와 Role 순서가 같음
        var types = pmcTypes();
        for (int i = 0; i < types.size(); i++) e.put(types.get(i).get(), com.example.encroach.entity.npc.PmcEntity.createAttributes(roles[i]).build());
    }

    private static void placements(RegisterSpawnPlacementsEvent e) {
        e.register(INFECTED_HUMAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(HEADLESS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 날아다니는 녀석들: 어두운 곳(동굴·밤)에서 스폰, 팬텀은 하늘이 보이는 곳에서만
        // 바다 감염체: 복어·연어는 물속(얕아도 됨), 거북은 바닷가 물이나 모래 위, 아홀로틀은 해수면 10칸 아래 지하 물웅덩이. 보스는 자연 스폰 없음
        // 2세대: 문어는 수심 8칸 이상(밤에 많이), 연어는 얕아도 됨, 돌고래·거북은 물속, 조수 아가리는 레드 문일 때만
    }

    private static void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            Reanimation.register(EntityType.PLAYER, INFECTED_HUMAN);
            Reanimation.register(EntityType.VILLAGER, INFECTED_HUMAN);
            Reanimation.register(EntityType.WANDERING_TRADER, INFECTED_HUMAN);
            PhaseGate.set(INFECTED_HUMAN.get(), 1);   // 잠식 1단계부터 자연 스폰
            PhaseGate.set(INFECTED_CRAWLER.get(), 1);
            PhaseGate.set(HEADLESS.get(), 2);
        });
    }

    private ModEntities() {}
}

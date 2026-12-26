package com.example.encroach;

import com.example.encroach.command.EncroachCommand;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

/** 잠식(가칭) 모드의 시작점. 여기서 효과, 아이템, 설정, 이벤트를 전부 등록한다. */
@Mod(EncroachMod.MOD_ID)
public class EncroachMod {
    public static final String MOD_ID = "encroach";
    /** TaCZ(총기 모드)가 설치되어 있으면 true. 연동 코드는 이 값이 true 일 때만 불러온다. */
    public static final boolean TACZ = ModList.get().isLoaded("tacz");
    /** ZeroContact(방탄복 · 탄 종류 모드)가 있으면 true — 탄 등급을 ZeroContact 탄으로 (12/7) */
    public static final boolean ZC = ModList.get().isLoaded("zerocontact");

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public EncroachMod(IEventBus modBus, ModContainer container) {
        if (TACZ && ZC) com.example.encroach.compat.ZcAmmoPack.extract();                                   // 잠식 탄 → ZeroContact 탄 팩 (12/7)
        container.registerConfig(ModConfig.Type.COMMON, EncroachConfig.SPEC);
        container.registerConfig(ModConfig.Type.COMMON, ContaminationConfig.SPEC, "encroach-contamination.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.quarantine.QuarantineConfig.SPEC, "encroach-quarantine.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.entity.npc.NpcConfig.SPEC, "encroach-npc.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.crow.CrowConfig.SPEC, "encroach-crow.toml");   // 까마귀 우편 (12/11)
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.wheel.WheelConfig.SPEC, "encroach-wheel.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.fang.FangConfig.SPEC, "encroach-fang.toml");   // 굶주린 송곳니 밤 사냥터 (12/12)   // 녹슨 바퀴 도로 검문 (12/12)
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.entity.npc.GangConfig.SPEC, "encroach-gang.toml");   // 갱단 (12/11)   // 사람 NPC 공통 바탕 (12/11)   // 방역 봉쇄선 · 물린 상처 (12/11)
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.skill.SkillConfig.SPEC, "encroach-skills.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.food.FoodConfig.SPEC, "encroach-food.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.casino.CasinoConfig.SPEC, "encroach-casino.toml");
        container.registerConfig(ModConfig.Type.COMMON, SmokeConfig.SPEC, "encroach-smoke.toml");
        container.registerConfig(ModConfig.Type.CLIENT, PlayerJointConfig.SPEC, "encroach-player-joints-client.toml");
        container.registerConfig(ModConfig.Type.COMMON, SanityConfig.SPEC, "encroach-sanity.toml");
        container.registerConfig(ModConfig.Type.CLIENT, SanityConfig.CLIENT_SPEC, "encroach-sanity-client.toml");
        container.registerConfig(ModConfig.Type.COMMON, SpawnMapConfig.SPEC, "encroach-spawnmap.toml");   // 시작 위치 선택 지도 (요구 #186)
        container.registerConfig(ModConfig.Type.COMMON, MobBanConfig.SPEC, "encroach-mobban.toml");        // 바닐라 몹 스폰 금지 (요구 #190)
        container.registerConfig(ModConfig.Type.COMMON, BodyConfig.SPEC, "encroach-body.toml");             // 부위별 피격 (요구 #206)
        container.registerConfig(ModConfig.Type.CLIENT, BodyConfig.CLIENT_SPEC, "encroach-body-client.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.survival.SurvivalConfig.SPEC, "encroach-survival.toml");   // 지구력 · 수분 · 에너지 (요구 #220)
        container.registerConfig(ModConfig.Type.COMMON, AiConfig.SPEC, "encroach-ai.toml");
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.caravan.CaravanConfig.SPEC, "encroach-caravan.toml");   // 캐러밴 장터 (12/10 · 76)
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.supply.SupplyConfig.SPEC, "encroach-supply.toml");   // 보급 이벤트 (12/9 · 63)                // 몹 데이터 2-4절 AI 공통 규칙 A~L
        container.registerConfig(ModConfig.Type.COMMON, com.example.encroach.horde.HordeConfig.SPEC, "encroach-horde.toml");   // 호드 이벤트 (12/16)
        com.example.encroach.core.Sanity.init(modBus);                       // 정신력 (요구 #179)
        com.example.encroach.core.SpawnChoice.init();                        // 시작 위치 선택 지도 (요구 #186)
        ModEffects.EFFECTS.register(modBus);
        com.example.encroach.body.Body.ATTACHMENTS.register(modBus);         // 부위 상태 (요구 #206)
        com.example.encroach.survival.Survival.ATTACHMENTS.register(modBus); // 지구력 · 수분 (요구 #220)
        com.example.encroach.core.Contamination.init(modBus);                 // 음식 오염·식중독
        com.example.encroach.food.Foods.init(modBus);                         // 음식 부패·요리
        com.example.encroach.item.RegionMapLoot.init();                       // 루트 함수 encroach:region_map (요구 #187)
        com.example.encroach.food.AgeFood.FUNCTIONS.register(modBus);         // 루트 함수 encroach:age_food
        com.example.encroach.farming.Farming.init(modBus);                    // 농사 오염: 정수 필터 · 작물 오염 (12/7)
        com.example.encroach.ai.feed.CorpseFeeding.init(modBus);              // 감염체 시체 먹기 AI · 모션 (12/23)
        com.example.encroach.entity.npc.NpcMind.init();                    // 사람 NPC 사기: 죽음 · 처치 (12/11)
        com.example.encroach.quarantine.Blockade.init();                     // 방역 봉쇄선: 라디오 예보 → 검문소 · 검문 (12/11, 포자 폭풍 대신)
        com.example.encroach.crow.CrowMod.init(modBus);                     // 갱단 2 까마귀 우편: 표식 블록 · 만남 · 거래 대화 (12/11)
        com.example.encroach.wheel.WheelMod.init(modBus);                   // 갱단 3 녹슨 바퀴: 도로 검문 · 통행료 대화 (12/12)
        com.example.encroach.gangmark.GangMarks.init(modBus);               // 갱단 상징 마크 4종 (12/12): 벽에 칠하는 표식 · 사흘에 걸쳐 바램
        com.example.encroach.fang.FangBlocks.init(modBus);
        com.example.encroach.vigil.VigilBlocks.init(modBus);                    // 비질리아 소품 (12/12)
        com.example.encroach.ic.IcBlocks.init(modBus);                          // 인터체인지 (ULTRA 몰) 오브젝트 112종 (12/13 · 구조물 B-1)
        com.example.encroach.vigil.VigilMod.init(modBus);                       // 비질리아 쉼터 방송 · 설교 · 우리 · 피 병 (12/12 AI ②)
        com.example.encroach.fang.FangMod.init(modBus);                     // 갱단 4 굶주린 송곳니: 밤 사냥터 · 덫 · '먹을 거 내놔' (12/12 AI 단계)                  // 갱단 4 굶주린 송곳니: 덫 · 미끼 블록 (12/12 모델 단계)
        com.example.encroach.caravan.Caravan.init(modBus);                   // 캐러밴 장터: 라디오 예고 → 캐러밴 상인 캠프 10분 (12/10 · 76)
        com.example.encroach.supply.Supply.init(modBus);                     // 보급 이벤트: 단파 라디오 방송 → 낙하산 보급 상자 (12/9 · 63)
        com.example.encroach.horde.HordeMod.init(modBus);                    // 호드: 정기(7일째 밤)·블러드 문·플레이어 발동 (12/16)
        com.example.encroach.cosmetic.Cosmetics.init(modBus);                 // 치장 (U 키 치장 창, 12/7)
        com.example.encroach.artifact.Artifacts.init(modBus);                 // 아티팩트 (Curios 아티팩트 칸, 12/7)
        com.example.encroach.gear.Gear.init(modBus);                          // 타르코프식 격자 인벤토리 (요구 #255)
        com.example.encroach.casino.CasinoRegistry.init(modBus);                 // ㈜임도혁 단말기·룰렛 머신                    // 설치형 가스버너·냄비·프라이팬·조리 레시피
        com.example.encroach.skill.Skills.init(modBus);                       // 분야별 지식·기술 (좀보이드식 레벨)                        // 가시털 박힘: 회복 절반
        com.example.encroach.block.ModBlocks.BLOCKS.register(modBus);
        com.example.encroach.block.ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        com.example.encroach.block.prop.Props.register(modBus);              // 건물 오브젝트 20종
        com.example.encroach.sound.ModSounds.SOUNDS.register(modBus);
        com.example.encroach.impact.ImpactParticleTypes.TYPES.register(modBus);   // 피탄 효과 입자 (요구 #245)
        ModEntities.init(modBus);
        com.example.encroach.entity.blackdivision.BlackDivisionEntities.init(modBus);   // 블랙 디비전 웨지·경호원 NPC (엔티티·스폰알·렌더러·모델층)
        com.example.encroach.voice.EncroachVoice.init(modBus, container);               // 외부 사운드팩 음성 시스템 (소리 파일은 저장소 밖)
        modBus.addListener(com.example.encroach.network.EncroachNetwork::register);
        // 물집 거북 → 아스피도켈론: 기존 월드의 blister_turtle (몹 · 생성 알)을 새 id 로 옮김
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        com.example.encroach.world.ModFeatures.FEATURES.register(modBus);
        com.example.encroach.world.city.CityRegistry.GENERATORS.register(modBus);
        com.example.encroach.world.city.CityRegistry.BIOME_SOURCES.register(modBus);

        EncroachEvents.init();
        com.example.encroach.core.DistrictEvents.init();
        NoiseEvents.init();
        com.example.encroach.ai.EncroachAi.init();                                   // 2-4 AI 공통 틀
        com.example.encroach.ai.InfectedSide.init();                                 // 감염체·변이체·지휘체 같은 편 (서로 공격 안 함)
        com.example.encroach.core.MobCull.init();                                    // 감염체 수 조절: 스폰 막기 + 주기 정리 (프레임 대응, 12/18)
        com.example.encroach.core.HostTakeover.init();
        com.example.encroach.core.DimensionLock.init();
        com.example.encroach.body.BodyEvents.init();                          // 부위별 피격 (요구 #206)
        com.example.encroach.survival.SurvivalEvents.init();                  // 지구력 · 수분 · 에너지 (요구 #220)
        com.example.encroach.survival.Parkour.init();                         // 파쿠르 — 지구력 연동 (요구 #237)
        com.example.encroach.core.MobBan.init();
        com.example.encroach.compat.MeleeLoot.init();                            // 잠식 근접무기를 건물 상자 전리품에 (요구 #294, LR 있을 때만)
        com.example.encroach.core.ModMobKeep.init();                             // 잠식 몹이 멀어지면 사라지던 것 막기 (요구 #275)                                 // 바닐라 몹 스폰 영구 금지 (요구 #190 · #191 생성 알 포함)
        modBus.addListener(com.example.encroach.core.MobBan::creativeTab);
        modBus.addListener(com.example.encroach.core.PotionBan::creativeTab);                                     // 바닐라 포션 · 양조기 제거 (12/13)
        NeoForge.EVENT_BUS.addListener(EncroachCommand::register);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.ic.IcShell::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.ic.IcPower::onServerTick);                          // 인터체인지 전력 · 조명 켜고 끄기 (12/13 · B-5)
        NeoForge.EVENT_BUS.addListener(com.example.encroach.ic.IcPower::onUseBlock);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.ic.IcWorld::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.core.PotionBan::onPlayerTick);                        // 포션 · 양조기: 인벤토리 · 상자 · 떨어진 것 없앰 (물병 제외)
        NeoForge.EVENT_BUS.addListener(com.example.encroach.core.PotionBan::onOpen);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.core.PotionBan::onJoin);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.core.PotionBan::onUseBlock);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.core.PotionBan::onWanderer);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.core.PotionBan::onVillager);                          // 인터체인지: 세계에 한 곳 · 다가가면 지어짐 (12/13)                            // ★전력 복구 레버 우클릭                          // 인터체인지 건물 뼈대 나눠 짓기 (12/13)
        NeoForge.EVENT_BUS.addListener(com.example.encroach.world.WorldSeed::onAboutToStart);   // v4: 세계 시드 (아르케 제약 무작위 자리)

        // 클래스를 여기서 직접 참조하지 않아야 TaCZ 가 없을 때 오류가 나지 않는다
        if (TACZ) com.example.encroach.compat.TaczCompat.init();
    }
}

package com.example.encroach.core;

import com.example.encroach.world.city.CityChunkGenerator;
import com.example.encroach.world.city.CityPlan;
import com.example.encroach.world.city.CityPlan.District;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * 격리 도시 세계의 구역 규칙.
 *  - 구역마다 위험도(1~5)·감염체 출현 배율이 다름 (CityPlan.District)
 *      배율 < 1: 자연 스폰을 그만큼 확률로 취소   /  배율 > 1: 플레이어 주변에 감염체를 추가로 불러냄(상한 있음)
 *  - 위험도가 높을수록 그곳에서 태어난 감염체의 체력·공격력이 높음 (아르케 본사는 방어력도)
 *  - 구역에 들어서면 화면 가운데 구역 이름과 위험도 표시
 *  - 새 세계 시작 지점: 캐피톨 지구 내셔널 몰 (가장 안전한 시가지)
 */
public final class DistrictEvents {
    private DistrictEvents() {}
    static final ResourceLocation HP = ResourceLocation.fromNamespaceAndPath("encroach", "district_hp"),
            DMG = ResourceLocation.fromNamespaceAndPath("encroach", "district_dmg"), ARM = ResourceLocation.fromNamespaceAndPath("encroach", "district_armor");
    static final String LAST = "encroach_district";

    public static void init() {
        NeoForge.EVENT_BUS.addListener(DistrictEvents::onSpawn);
        NeoForge.EVENT_BUS.addListener(DistrictEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(DistrictEvents::onCreateSpawn);
    }

    public static boolean cityWorld(ServerLevel level) { return level.getChunkSource().getGenerator() instanceof CityChunkGenerator; }

    public static District at(ServerLevel level, BlockPos p) {
        if (!cityWorld(level)) return null;
        return CityPlan.qw(p.getX(), p.getZ()) < 0.5 ? com.example.encroach.world.city.TownGen.district(p.getX(), p.getZ()) : CityPlan.district(p.getX(), p.getZ());
    }
    static final String LAST_REGION = "encroach_region";

    // ------------------------------------------------------------------ 스폰 빈도·강화
    private static void onSpawn(FinalizeSpawnEvent e) {
        if (!(e.getEntity() instanceof LivingEntity le) || !EncroachEvents.isInfected(le)) return;
        ServerLevel level = e.getLevel().getLevel();
        District d = at(level, le.blockPosition());
        if (d == null) return;
        MobSpawnType t = e.getSpawnType();
        if ((t == MobSpawnType.NATURAL || t == MobSpawnType.CHUNK_GENERATION) && d.spawn < 1 && le.getRandom().nextFloat() > d.spawn) {
            e.setSpawnCancelled(true);
            return;
        }
        if (t == MobSpawnType.SPAWN_EGG || t == MobSpawnType.COMMAND) return;
        buff(le, d);
    }

    static void buff(LivingEntity le, District d) {
        if (d.danger <= 1) return;
        int k = d.danger - 1;
        add(le.getAttribute(Attributes.MAX_HEALTH), HP, 0.15 * k);
        add(le.getAttribute(Attributes.ATTACK_DAMAGE), DMG, 0.12 * k);
        if (d == District.ARCHE) {
            AttributeInstance a = le.getAttribute(Attributes.ARMOR);
            if (a != null && a.getModifier(ARM) == null) a.addPermanentModifier(new AttributeModifier(ARM, 4.0, AttributeModifier.Operation.ADD_VALUE));
        }
        le.setHealth(le.getMaxHealth());
    }
    private static void add(AttributeInstance a, ResourceLocation id, double mul) {
        if (a != null && a.getModifier(id) == null) a.addPermanentModifier(new AttributeModifier(id, mul, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    // ------------------------------------------------------------------ 구역 표시 + 추가 출현
    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 3) return;
        ServerLevel level = p.serverLevel();
        District d = at(level, p.blockPosition());
        if (d == null) return;
        if (CityPlan.qw(p.getBlockX(), p.getBlockZ()) < 0.5) {                      // 북미 대륙: 주·카운티·도시 이름
            String[] w = com.example.encroach.world.geo.Places.where(p.getBlockX(), p.getBlockZ());
            String key = w[1] + "|" + w[2] + "|" + w[3];
            if (!key.equals(p.getPersistentData().getString(LAST_REGION))) {
                String old = p.getPersistentData().getString(LAST_REGION);
                p.getPersistentData().putString(LAST_REGION, key);
                announceRegion(p, w, d, !old.startsWith(w[1] + "|"));
            }
            p.getPersistentData().putString(LAST, "");
        } else {
            String last = p.getPersistentData().getString(LAST);
            String hood = CityPlan.neighborhood(p.getBlockX(), p.getBlockZ());          // 격리 도시: 동네 이름 (가상)
            String key = d.id + "|" + hood;
            if (!key.equals(last)) {
                p.getPersistentData().putString(LAST, key);
                announce(p, d, hood);
            }
            p.getPersistentData().putString(LAST_REGION, "");
        }
        if (d.spawn > 1 && p.tickCount % 60 == 3 && level.getDifficulty() != Difficulty.PEACEFUL && !p.isCreative() && !p.isSpectator()) extraSpawns(level, p, d);
    }

    static void announce(ServerPlayer p, District d, String hood) {
        ChatFormatting c = d.danger >= 5 ? ChatFormatting.DARK_RED : d.danger >= 4 ? ChatFormatting.RED : d.danger >= 3 ? ChatFormatting.GOLD : d.danger >= 2 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
        String stars = "★".repeat(d.danger) + "☆".repeat(5 - d.danger);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 50, 16));
        Component title = hood == null || hood.isEmpty() ? Component.translatable("district.encroach." + d.id) : Component.literal(hood);
        p.connection.send(new ClientboundSetTitleTextPacket(title.copy().withStyle(c, ChatFormatting.BOLD)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("district.encroach." + d.id).append(" · ").append(Component.translatable("district.encroach.sub", stars,
                Component.translatable("district.encroach.density." + Math.min(4, (int) (d.spawn * 2))))).withStyle(c)));
    }

    /** 대륙 지역 표시: 도시·읍에 들어서면 도시 이름, 아니면 카운티. 주가 바뀌면 주 이름을 크게 */
    static void announceRegion(ServerPlayer p, String[] w, District d, boolean newState) {
        ChatFormatting c = d.danger >= 4 ? ChatFormatting.RED : d.danger >= 3 ? ChatFormatting.GOLD : d.danger >= 2 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
        String stars = "★".repeat(d.danger) + "☆".repeat(5 - d.danger);
        String title = !w[3].isEmpty() ? w[3] : newState ? w[1] : w[2];
        String sub = w[0] + " · " + w[1] + (w[3].isEmpty() ? "" : " · " + w[2]) + "   " + stars;
        p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 50, 16));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title).withStyle(c, ChatFormatting.BOLD)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(sub).withStyle(c)));
    }

    /** 출현 배율 > 1 구역: 3초마다 주변 24~48칸에 감염체를 더 불러냄. 주변 감염체가 (10 × 배율) 마리를 넘으면 멈춤 */
    static void extraSpawns(ServerLevel level, ServerPlayer p, District d) {
        int cap = (int) (10 * d.spawn);
        long near = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(64), EncroachEvents::isInfected).size();
        if (near >= cap) return;
        int tries = Math.max(1, Math.round((d.spawn - 1) * 2));
        for (int i = 0; i < tries; i++) {
            if (p.getRandom().nextFloat() > (d.spawn - 1) * 0.5f) continue;
            float a = p.getRandom().nextFloat() * Mth.TWO_PI, r = 24 + p.getRandom().nextFloat() * 24;
            int x = Mth.floor(p.getX() + Mth.cos(a) * r), z = Mth.floor(p.getZ() + Mth.sin(a) * r);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (p.getRandom().nextFloat() < 0.4f) {                                         // 건물 안(어두운 곳)도
                int y = 65 + p.getRandom().nextInt(Math.max(1, pos.getY() - 65));
                BlockPos in = new BlockPos(x, y, z);
                if (level.getBlockState(in).isAir() && level.getBlockState(in.above()).isAir() && level.getBlockState(in.below()).isSolid()) pos = in;
            }
            WeightedRandomList<MobSpawnSettings.SpawnerData> list = level.getBiome(pos).value().getMobSettings().getMobs(MobCategory.MONSTER);
            Optional<MobSpawnSettings.SpawnerData> pick = list.getRandom(p.getRandom());
            if (pick.isEmpty()) continue;
            EntityType<?> type = pick.get().type;
            if (!type.is(ModTags.INFECTED) || PhaseGate.requiredPhase(type) > EncroachData.get(level.getServer()).phase()) continue;
            if (!SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, p.getRandom())) continue;
            if (!(type.create(level) instanceof Mob mob)) continue;
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, p.getRandom().nextFloat() * 360, 0);
            if (!mob.checkSpawnObstruction(level)) continue;
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
            level.addFreshEntityWithPassengers(mob);
        }
    }

    // ------------------------------------------------------------------ 시작 지점
    private static void onCreateSpawn(LevelEvent.CreateSpawnPosition e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !cityWorld(level)) return;
        int[] sp = CityPlan.spawnPoint();                                            // 섬 대공원 남쪽 끝 (미드타운 바로 위)
        BlockPos p = new BlockPos(sp[0], sp[1], sp[2]);
        level.setDefaultSpawnPos(p, 0);
        e.setCanceled(true);
    }
}

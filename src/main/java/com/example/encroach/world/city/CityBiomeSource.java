package com.example.encroach.world.city;

import com.example.encroach.world.city.CityPlan.District;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.stream.Stream;

/**
 * 격리 도시 세계의 바이옴: 구역 지도를 그대로 따름.
 * 도시 = 평원(장식은 생성기가 직접), 공원 = 숲, 강 = 강, 바다 = 바다/깊은 바다, 해변 = 해변,
 * 산 = 높이에 따라 들판(목초지)·침엽수림·바람 부는 언덕·눈 덮인 비탈·뾰족 봉우리, 야생 = 숲·평원·자작나무 숲.
 * 바닐라 바이옴만 쓰므로 바닐라 장식 순서와 우리 바이옴 변경(감염체 스폰 등)이 그대로 적용됨.
 */
public class CityBiomeSource extends BiomeSource {
    public static final MapCodec<CityBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryOps.retrieveGetter(Registries.BIOME)).apply(i, i.stable(CityBiomeSource::new)));

    private final Holder<Biome> plains, forest, birch, darkForest, river, ocean, deepOcean, beach, meadow, taiga, pine, windswept, grove, slopes, peaks;

    public CityBiomeSource(HolderGetter<Biome> g) {
        plains = g.getOrThrow(Biomes.PLAINS); forest = g.getOrThrow(Biomes.FOREST); birch = g.getOrThrow(Biomes.BIRCH_FOREST);
        darkForest = g.getOrThrow(Biomes.DARK_FOREST); river = g.getOrThrow(Biomes.RIVER); ocean = g.getOrThrow(Biomes.OCEAN);
        deepOcean = g.getOrThrow(Biomes.DEEP_OCEAN); beach = g.getOrThrow(Biomes.BEACH); meadow = g.getOrThrow(Biomes.MEADOW);
        taiga = g.getOrThrow(Biomes.TAIGA); pine = g.getOrThrow(Biomes.OLD_GROWTH_PINE_TAIGA); windswept = g.getOrThrow(Biomes.WINDSWEPT_HILLS);
        grove = g.getOrThrow(Biomes.GROVE); slopes = g.getOrThrow(Biomes.SNOWY_SLOPES); peaks = g.getOrThrow(Biomes.JAGGED_PEAKS);
        initKinds(g);
    }

    /** 북미 대륙 바이옴 종류 → 바닐라 바이옴 */
    private final java.util.EnumMap<com.example.encroach.world.geo.Continent.Kind, Holder<Biome>> kinds = new java.util.EnumMap<>(com.example.encroach.world.geo.Continent.Kind.class);
    private void initKinds(HolderGetter<Biome> g) {
        java.util.Map<String, ResourceKey<Biome>> m = new java.util.HashMap<>();
        m.put("DEEP_OCEAN", Biomes.DEEP_OCEAN); m.put("OCEAN", Biomes.OCEAN); m.put("COLD_OCEAN", Biomes.COLD_OCEAN); m.put("FROZEN_OCEAN", Biomes.FROZEN_OCEAN);
        m.put("WARM_OCEAN", Biomes.WARM_OCEAN); m.put("LUKEWARM_OCEAN", Biomes.LUKEWARM_OCEAN); m.put("RIVER", Biomes.RIVER); m.put("FROZEN_RIVER", Biomes.FROZEN_RIVER);
        m.put("LAKE", Biomes.RIVER); m.put("BEACH", Biomes.BEACH); m.put("SNOWY_BEACH", Biomes.SNOWY_BEACH); m.put("STONY_SHORE", Biomes.STONY_SHORE);
        m.put("PLAINS", Biomes.PLAINS); m.put("SUNFLOWER", Biomes.SUNFLOWER_PLAINS); m.put("FOREST", Biomes.FOREST); m.put("BIRCH", Biomes.BIRCH_FOREST);
        m.put("DARK_FOREST", Biomes.DARK_FOREST); m.put("FLOWER_FOREST", Biomes.FLOWER_FOREST); m.put("SWAMP", Biomes.SWAMP); m.put("MANGROVE", Biomes.MANGROVE_SWAMP);
        m.put("TAIGA", Biomes.TAIGA); m.put("SNOWY_TAIGA", Biomes.SNOWY_TAIGA); m.put("OLD_SPRUCE", Biomes.OLD_GROWTH_SPRUCE_TAIGA); m.put("OLD_PINE", Biomes.OLD_GROWTH_PINE_TAIGA);
        m.put("SNOWY_PLAINS", Biomes.SNOWY_PLAINS); m.put("ICE_SPIKES", Biomes.ICE_SPIKES); m.put("DESERT", Biomes.DESERT); m.put("BADLANDS", Biomes.BADLANDS);
        m.put("ERODED", Biomes.ERODED_BADLANDS); m.put("WOODED_BADLANDS", Biomes.WOODED_BADLANDS); m.put("SAVANNA", Biomes.SAVANNA); m.put("SAVANNA_PLATEAU", Biomes.SAVANNA_PLATEAU);
        m.put("JUNGLE", Biomes.JUNGLE); m.put("SPARSE_JUNGLE", Biomes.SPARSE_JUNGLE); m.put("MEADOW", Biomes.MEADOW); m.put("GROVE", Biomes.GROVE);
        m.put("SNOWY_SLOPES", Biomes.SNOWY_SLOPES); m.put("JAGGED", Biomes.JAGGED_PEAKS); m.put("FROZEN_PEAKS", Biomes.FROZEN_PEAKS); m.put("STONY_PEAKS", Biomes.STONY_PEAKS);
        m.put("WINDSWEPT", Biomes.WINDSWEPT_HILLS); m.put("WINDSWEPT_FOREST", Biomes.WINDSWEPT_FOREST);
        for (com.example.encroach.world.geo.Continent.Kind k : com.example.encroach.world.geo.Continent.Kind.values()) kinds.put(k, g.getOrThrow(m.getOrDefault(k.name(), Biomes.PLAINS)));
    }

    @Override protected MapCodec<? extends BiomeSource> codec() { return CODEC; }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(Stream.of(plains, forest, birch, darkForest, river, ocean, deepOcean, beach, meadow, taiga, pine, windswept, grove, slopes, peaks),
                kinds.values().stream()).distinct();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int qx, int qy, int qz, Climate.Sampler sampler) {
        int x = qx << 2, z = qz << 2;
        return biomeAt(x, z);
    }

    private static final ThreadLocal<Object[]> CACHE = ThreadLocal.withInitial(() -> new Object[512]);

    @SuppressWarnings("unchecked")
    public Holder<Biome> biomeAt(int x, int z) {
        if (CityPlan.qw(x, z) < 0.5) {                                        // 대륙: 열마다 지형 계산이 무거워서 작은 캐시
            long key = ((long) x << 32) ^ (z & 0xffffffffL);
            Object[] c = CACHE.get();
            int i = (int) ((key * 0x9E3779B97F4A7C15L) >>> 56);
            if (c[i * 2] instanceof Long k && k == key) return (Holder<Biome>) c[i * 2 + 1];
            Holder<Biome> h = kinds.get(com.example.encroach.world.geo.Continent.info(x, z, new com.example.encroach.world.geo.Continent.Info()).kind);
            c[i * 2] = key; c[i * 2 + 1] = h;
            return h;
        }
        District d = CityPlan.district(x, z);
        switch (d) {
            case SEA -> { return CityPlan.water(x, z) > 280 ? deepOcean : ocean; }
            case RIVER -> { return river; }
            case PARK -> { return forest; }
            case HILLS, MOUNTAIN, WILD -> {
                int h = CityPlan.ground(x, z);
                if (h <= 66 && CityPlan.water(x, z) > -40) return beach;
                if (h > 215) return peaks;
                if (h > 180) return slopes;
                if (h > 150) return grove;
                if (h > 118) return windswept;
                if (d == District.HILLS) return h > 90 ? pine : meadow;
                if (h > 92) return Noise.simplex(x / 600.0, z / 600.0) > 0 ? pine : taiga;
                double n = Noise.simplex(x / 520.0 + 40, z / 520.0);
                return n > 0.45 ? darkForest : n > 0.1 ? forest : n > -0.25 ? birch : plains;
            }
            default -> { return plains; }
        }
    }
}

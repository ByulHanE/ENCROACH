package com.example.encroach.world.city;

import com.example.encroach.EncroachMod;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 격리 도시 세계 생성기·바이옴 소스 등록 (세계 유형 'encroach:quarantine_city' 가 이걸 씀) */
public final class CityRegistry {
    private CityRegistry() {}
    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> GENERATORS = DeferredRegister.create(Registries.CHUNK_GENERATOR, EncroachMod.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES = DeferredRegister.create(Registries.BIOME_SOURCE, EncroachMod.MOD_ID);
    static {
        GENERATORS.register("city", () -> CityChunkGenerator.CODEC);
        BIOME_SOURCES.register("city", () -> CityBiomeSource.CODEC);
    }
}

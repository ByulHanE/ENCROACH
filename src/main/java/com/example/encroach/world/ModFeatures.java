package com.example.encroach.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, "encroach");
    public static final DeferredHolder<Feature<?>, AcrOutpostFeature> ACR_OUTPOST =
            FEATURES.register("acr_outpost", () -> new AcrOutpostFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CheckpointFeature> CHECKPOINT =
            FEATURES.register("state_checkpoint", () -> new CheckpointFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, ShelterFeature> SHELTER =
            FEATURES.register("state_shelter", () -> new ShelterFeature(NoneFeatureConfiguration.CODEC));
    private ModFeatures() {}
}

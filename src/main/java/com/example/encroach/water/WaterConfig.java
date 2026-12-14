package com.example.encroach.water;

import net.neoforged.neoforge.common.ModConfigSpec;

/** 유한한 물 설정 (encroach-water.toml, 12/10 · 70) */
public final class WaterConfig {
    private WaterConfig() {}
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.IntValue OCEAN_REFILL, RAIN_REFILL, EVAPORATE, BUDGET, PLUG_TICKS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Finite water (water + purified water): no infinite sources, flows down, spreads/levels out, oceans/rivers/swamps slowly refill").push("finite_water");
        ENABLED = b.comment("Turn finite water on").define("enabled", true);
        OCEAN_REFILL = b.comment("Ocean/river/swamp water below sea level under the sky: ticks per +1 level (lower = faster refill)").defineInRange("oceanRefillTicks", 40, 5, 6000);
        RAIN_REFILL = b.comment("Non-full water in rain: average ticks per +1 level").defineInRange("rainRefillTicks", 300, 20, 24000);
        EVAPORATE = b.comment("Level-1 puddles in the overworld: about 1 in N checks (each check ~45 s) evaporates").defineInRange("puddleEvaporateChance", 4, 1, 1000);
        BUDGET = b.comment("Max water updates per server tick (more are delayed a little to avoid lag)").defineInRange("updatesPerTick", 3000, 100, 100000);
        PLUG_TICKS = b.comment("Newly generated chunks: full water that world generation left touching air stays put for this many ticks (oceans don't pour into caves on load)").defineInRange("newChunkPlugTicks", 200, 0, 6000);
        b.pop();
        SPEC = b.build();
    }
}

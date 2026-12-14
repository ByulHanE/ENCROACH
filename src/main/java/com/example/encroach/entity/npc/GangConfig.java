package com.example.encroach.entity.npc;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-gang.toml — 갱단 '잿빛 이빨' 등장 (12/11). 1분마다 플레이어마다 한 번 굴림 */
public final class GangConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static { B.comment("갱단 약탈조 (우두머리 + 졸개 2~4): 격리 도시면 시가지에서만, 96칸 안에 이미 갱단이 있으면 안 생김").push("spawn"); }
    public static final ModConfigSpec.BooleanValue ON = B.comment("갱단 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue MIN_PHASE = B.comment("이 잠식 단계부터 나옴").defineInRange("minPhase", 1, 0, 8);
    public static final ModConfigSpec.DoubleValue CHANCE_DAY = B.comment("낮에 1분마다 나올 확률").defineInRange("chanceDay", 0.06, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue CHANCE_NIGHT = B.comment("밤에 1분마다 나올 확률").defineInRange("chanceNight", 0.15, 0.0, 1.0);
    static { B.pop(); }
    public static final ModConfigSpec SPEC = B.build();
    private GangConfig() {}
}

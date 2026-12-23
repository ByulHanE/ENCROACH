package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** config/encroach-mobban.toml — 바닐라 몹 스폰 영구 금지 (요구 #190) */
public final class MobBanConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    /** 기본 금지 목록 (사용자 지정 49종) */
    public static final List<String> DEFAULT = List.of(
            "minecraft:allay", "minecraft:armadillo", "minecraft:bee", "minecraft:blaze", "minecraft:bogged", "minecraft:breeze", "minecraft:donkey",
            "minecraft:drowned", "minecraft:enderman", "minecraft:endermite", "minecraft:evoker", "minecraft:frog", "minecraft:ghast", "minecraft:goat",
            "minecraft:hoglin", "minecraft:husk", "minecraft:llama", "minecraft:magma_cube", "minecraft:mooshroom", "minecraft:mule", "minecraft:ocelot",
            "minecraft:panda", "minecraft:parrot", "minecraft:piglin", "minecraft:piglin_brute", "minecraft:pillager", "minecraft:polar_bear",
            "minecraft:ravager", "minecraft:shulker", "minecraft:silverfish", "minecraft:skeleton", "minecraft:skeleton_horse", "minecraft:slime",
            "minecraft:sniffer", "minecraft:snow_golem", "minecraft:stray", "minecraft:strider", "minecraft:tadpole", "minecraft:trader_llama",
            "minecraft:vex", "minecraft:villager", "minecraft:vindicator", "minecraft:wandering_trader", "minecraft:warden", "minecraft:witch",
            "minecraft:wither_skeleton", "minecraft:zoglin", "minecraft:zombie_villager", "minecraft:zombified_piglin");

    static { B.comment("바닐라 몹 스폰 금지").push("mob_ban"); }
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("켜면 아래 목록의 몹이 어떤 방식으로도(자연 · 구조물 · 생성기 · 시련 생성기 · 습격 · 순찰 · 떠돌이 상인 · 번개 · 변신 · 번식 · 알 부화 · 생성 알 · 직접 만들기) 생기지 않음").define("enabled", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED = B.comment("금지할 몹 id 목록").defineListAllowEmpty("blocked", DEFAULT, () -> "minecraft:", o -> o instanceof String);
    public static final ModConfigSpec.BooleanValue ALLOW_COMMAND = B.comment("/summon 명령은 허용 (시험용)").define("allowCommand", true);
    public static final ModConfigSpec.BooleanValue REMOVE_EXISTING = B.comment("이미 세계에 있던(저장된) 금지 몹도 불러올 때 지움").define("removeExisting", true);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private MobBanConfig() {}
}

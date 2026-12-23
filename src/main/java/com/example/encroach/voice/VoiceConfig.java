package com.example.encroach.voice;

import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** 설정 두 개: 클라이언트(사운드팩 · 음량 · 자막 · 기본 소리) / 서버(들리는 거리 · 쿨다운 · 확률). */
public final class VoiceConfig {
    public enum SubtitleMode { VANILLA, ACTIONBAR, BOTH, OFF }

    // ── 클라이언트 (config/encroach-voice-client.toml)
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.ConfigValue<String> PACKS_FOLDER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ACTIVE_PACKS;
    public static final ModConfigSpec.DoubleValue VOLUME;
    public static final ModConfigSpec.EnumValue<SoundSource> SOUND_SOURCE;
    public static final ModConfigSpec.EnumValue<SubtitleMode> SUBTITLES;
    public static final ModConfigSpec.ConfigValue<String> SUBTITLE_FORMAT;
    public static final ModConfigSpec.BooleanValue FALLBACK_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> FALLBACK_SOUND;

    // ── 서버 (world/serverconfig/encroach-voice-server.toml)
    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec.BooleanValue SERVER_ENABLED;
    public static final ModConfigSpec.DoubleValue RANGE;
    public static final ModConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue CHANCE;

    static {
        ModConfigSpec.Builder c = new ModConfigSpec.Builder();
        c.push("voice");
        ENABLED = c.comment("NPC 음성을 재생할지").define("enabled", true);
        PACKS_FOLDER = c.comment("외부 사운드팩 폴더(게임 폴더 기준). 모드 jar · GitHub 에 들어가지 않는 곳").define("packsFolder", "encroach_voicepacks");
        ACTIVE_PACKS = c.comment("켤 사운드팩 폴더 이름(앞쪽 우선). [\"*\"] = 폴더 안 전부").defineListAllowEmpty("activePacks", List.of("*"), () -> "", o -> o instanceof String);
        VOLUME = c.comment("음성 음량 배율(팩 · 화자 음량에 곱함)").defineInRange("volume", 1.0, 0.0, 4.0);
        SOUND_SOURCE = c.comment("소리 분류(설정 > 음악 및 소리 의 어느 막대로 조절할지)").defineEnum("soundSource", SoundSource.VOICE);
        SUBTITLES = c.comment("자막: VANILLA(게임 자막 설정을 켰을 때) · ACTIONBAR(화면 아래 한 줄) · BOTH · OFF").defineEnum("subtitles", SubtitleMode.VANILLA);
        SUBTITLE_FORMAT = c.comment("자막 모양 — %1$s = 화자 이름, %2$s = 자막").define("subtitleFormat", "%1$s: %2$s");
        FALLBACK_ENABLED = c.comment("팩에 그 음성 파일이 없을 때 기본 소리로 대신할지(자막은 상황 이름으로 뜸)").define("fallbackEnabled", true);
        FALLBACK_SOUND = c.comment("대신 낼 기본 소리(사운드 이벤트 ID)").define("fallbackSound", "minecraft:entity.pillager.ambient");
        c.pop();
        CLIENT_SPEC = c.build();

        ModConfigSpec.Builder s = new ModConfigSpec.Builder();
        s.push("voice");
        SERVER_ENABLED = s.comment("NPC 가 음성을 보낼지").define("enabled", true);
        RANGE = s.comment("음성이 들리는 거리(블록) — 이 안의 플레이어에게만 보내고, 이 거리에서 소리가 0 이 됨").defineInRange("range", 32.0, 4.0, 128.0);
        COOLDOWN_TICKS = s.comment("한 NPC 가 다음 대사를 하기까지 최소 틱(강제 대사는 무시)").defineInRange("cooldownTicks", 40, 0, 1200);
        CHANCE = s.comment("상황이 올 때 실제로 말할 확률(강제 대사는 무시)").defineInRange("chance", 1.0, 0.0, 1.0);
        s.pop();
        SERVER_SPEC = s.build();
    }

    private VoiceConfig() {}
}

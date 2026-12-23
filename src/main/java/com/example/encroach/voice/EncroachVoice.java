package com.example.encroach.voice;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 잠식 음성 시스템 진입점 — 모드 본체 생성자에서 한 줄로 부름:
 * <pre>EncroachVoice.init(modEventBus, modContainer);</pre>
 * 실제 소리는 모드 밖 외부 사운드팩(게임 폴더/encroach_voicepacks)에서만 읽음. 모드 jar · GitHub 에는 소리 파일이 없음.
 */
public final class EncroachVoice {
    public static final String MODID = "encroach";

    private EncroachVoice() {}

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, VoiceConfig.CLIENT_SPEC, "encroach-voice-client.toml");
        container.registerConfig(ModConfig.Type.SERVER, VoiceConfig.SERVER_SPEC, "encroach-voice-server.toml");
        modBus.addListener(VoiceNetwork::register);
        NeoForge.EVENT_BUS.addListener(VoiceCommands::register);
        if (FMLEnvironment.dist.isClient()) com.example.encroach.voice.client.VoiceClient.init(modBus);
    }
}

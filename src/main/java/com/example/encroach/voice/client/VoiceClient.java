package com.example.encroach.voice.client;

import com.example.encroach.voice.VoiceConfig;
import com.example.encroach.voice.VoiceLines;
import com.example.encroach.voice.VoiceNetwork;
import com.example.encroach.voice.VoicePayload;
import com.example.encroach.voice.core.VoiceMap;
import com.example.encroach.voice.core.VoicePack;
import com.example.encroach.voice.core.VoicePacks;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 클라이언트: 외부 사운드팩 읽기 · 음성 패킷 받아 재생 · 자막 · 기본 소리 대체 · /voicepack 명령.
 * /voicepack reload | list | test &lt;음성ID&gt;
 */
public final class VoiceClient {
    private static final Logger LOG = LogUtils.getLogger();
    private static volatile VoicePacks packs = VoicePacks.empty();

    private VoiceClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(FMLClientSetupEvent.class, e -> reload());
        modBus.addListener(ModConfigEvent.Reloading.class, e -> { if (e.getConfig().getSpec() == VoiceConfig.CLIENT_SPEC) reload(); });
        modBus.addListener(ModConfigEvent.Loading.class, e -> { if (e.getConfig().getSpec() == VoiceConfig.CLIENT_SPEC) reload(); });
        NeoForge.EVENT_BUS.addListener(VoiceClient::commands);
        VoiceNetwork.setClientHandler(VoiceClient::onVoice);
    }

    public static VoicePacks packs() { return packs; }

    /** 설정대로 외부 팩을 다시 읽고 보고(로그)를 돌려줌. */
    public static List<String> reload() {
        Path folder = FMLPaths.GAMEDIR.get().resolve(VoiceConfig.PACKS_FOLDER.get()).normalize();
        List<String> active = new ArrayList<>();
        for (Object o : VoiceConfig.ACTIVE_PACKS.get()) active.add(String.valueOf(o));
        VoicePacks p = VoicePacks.load(folder, active);
        packs = p;
        LOG.info("[encroach voice] 외부 사운드팩 폴더 {} — 팩 {}개", folder, p.packs().size());
        for (String r : p.report()) LOG.info("[encroach voice] {}", r);
        return p.report();
    }

    static void onVoice(VoicePayload p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !VoiceConfig.ENABLED.get()) return;
        Entity e = mc.level.getEntity(p.entityId());
        if (e != null) play(e, p.speaker(), p.situation(), p.voiceId(), p.range());
    }

    /** 실제 재생(명령 · 시험에도 씀). */
    static String play(Entity e, String speaker, String situation, String voiceId, float range) {
        Minecraft mc = Minecraft.getInstance();
        SoundSource src = VoiceConfig.SOUND_SOURCE.get();
        VoicePack.Speaker spk = packs.speaker(speaker);
        String name = spk != null ? spk.name() : speaker;
        float spkVol = spk != null ? spk.volume() : 1f, spkPitch = spk != null ? spk.pitch() : 1f;
        VoiceConfig.SubtitleMode mode = VoiceConfig.SUBTITLES.get();
        VoicePacks.Found f = packs.find(voiceId);

        String text = f != null && !f.entry().subtitle().isBlank() ? f.entry().subtitle() : null;
        if (f == null) text = situationLabel(speaker, situation);   // 파일이 없으면 상황 이름이라도
        String sub = text == null ? null : format(name, text);
        boolean vanillaSub = mode == VoiceConfig.SubtitleMode.VANILLA || mode == VoiceConfig.SubtitleMode.BOTH;

        String result;
        if (f != null) {
            float vol = (float) (VoiceConfig.VOLUME.get() * f.entry().volume() * spkVol);
            mc.getSoundManager().play(new VoiceSoundInstance(e, f.entry(), src, vol, f.entry().pitch() * spkPitch, Math.round(range), vanillaSub ? sub : null));
            result = "재생: " + voiceId + " (" + f.pack().folderName() + ")";
        } else if (VoiceConfig.FALLBACK_ENABLED.get()) {
            ResourceLocation rl = ResourceLocation.tryParse(VoiceConfig.FALLBACK_SOUND.get());
            if (rl != null && mc.getSoundManager().getSoundEvent(rl) != null) {
                mc.getSoundManager().play(new FallbackSoundInstance(SoundEvent.createVariableRangeEvent(rl), src, (float) (double) VoiceConfig.VOLUME.get(), e,
                        mc.level.getRandom().nextLong(), vanillaSub ? sub : null));
                result = "팩에 없음 → 기본 소리: " + voiceId;
            } else {
                result = "팩에 없음 · 기본 소리도 없음: " + voiceId;
            }
        } else {
            result = "팩에 없음(기본 소리 꺼짐): " + voiceId;
        }

        boolean bar = mode == VoiceConfig.SubtitleMode.ACTIONBAR || mode == VoiceConfig.SubtitleMode.BOTH;
        if (bar && sub != null && mc.player != null && mc.player.distanceTo(e) <= range) mc.gui.setOverlayMessage(Component.literal(sub), false);
        return result;
    }

    private static String situationLabel(String speaker, String situation) {
        VoiceMap m = VoiceLines.map(speaker).orElse(null);
        VoiceMap.Situation s = m == null ? null : m.get(situation);
        return s == null ? null : "(" + s.label() + ")";
    }

    private static String format(String name, String text) {
        try { return String.format(VoiceConfig.SUBTITLE_FORMAT.get(), name, text); }
        catch (RuntimeException ex) { return name + ": " + text; }
    }

    private static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("voicepack")
                .then(Commands.literal("reload").executes(ctx -> {
                    List<String> r = reload();
                    ctx.getSource().sendSuccess(() -> Component.literal("사운드팩 다시 읽음 — 팩 " + packs.packs().size() + "개"), false);
                    for (String line : r.subList(0, Math.min(r.size(), 12))) ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                    if (r.size() > 12) ctx.getSource().sendSuccess(() -> Component.literal("… 나머지는 로그(latest.log)"), false);
                    return 1;
                }))
                .then(Commands.literal("list").executes(ctx -> {
                    if (packs.packs().isEmpty()) ctx.getSource().sendSuccess(() -> Component.literal("켜진 사운드팩 없음"), false);
                    for (VoicePack p : packs.packs())
                        ctx.getSource().sendSuccess(() -> Component.literal(p.folderName() + " — " + p.name() + " · 음성 " + p.size() + "개" + (p.problems().isEmpty() ? "" : " · 문제 " + p.problems().size())), false);
                    return 1;
                }))
                .then(Commands.literal("test").then(Commands.argument("voiceId", StringArgumentType.word()).executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return 0;
                    String id = StringArgumentType.getString(ctx, "voiceId");
                    String speaker = id.contains("_") ? id.substring(0, id.indexOf('_')) : id;
                    String r = play(mc.player, speaker, "", id, 16f);
                    ctx.getSource().sendSuccess(() -> Component.literal(r), false);
                    return 1;
                }))));
    }
}

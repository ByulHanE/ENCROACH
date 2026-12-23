package com.example.encroach.voice;

import com.example.encroach.voice.core.VoiceMap;
import com.example.encroach.voice.core.VoiceSelector;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 서버 쪽 음성 API — NPC 엔티티가 행동할 때 부름.
 * <pre>
 * VoiceLines.say(this, "wedge", "reload").ifPresent(line -> startMotions(line.motions()));
 * VoiceLines.say(this, "wedge", "dying", true);   // 강제(쿨다운 · 확률 무시)
 * </pre>
 * 상황에서 음성 ID 를 무작위로 골라(바로 전 대사 피함) 거리 안 플레이어에게 보내고, 그 상황에 붙은 동작 이름을 돌려줌.
 * 상황 연결표: config/encroach/voice_maps/&lt;화자&gt;.json 이 있으면 그것, 없으면 모드 안 assets/encroach/voice_maps/&lt;화자&gt;.json.
 */
public final class VoiceLines {
    public record Line(String speaker, String situation, String voiceId, List<String> motions) {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final Map<String, Optional<VoiceMap>> MAPS = new ConcurrentHashMap<>();
    private static final VoiceSelector SELECTOR = new VoiceSelector();
    private static final Map<LivingEntity, Long> LAST = new WeakHashMap<>();

    private VoiceLines() {}

    public static Optional<Line> say(LivingEntity entity, String speaker, String situation) {
        return say(entity, speaker, situation, false);
    }

    public static Optional<Line> say(LivingEntity entity, String speaker, String situation, boolean force) {
        if (!(entity.level() instanceof ServerLevel level) || !VoiceConfig.SERVER_ENABLED.get()) return Optional.empty();
        VoiceMap map = map(speaker).orElse(null);
        if (map == null) return Optional.empty();
        VoiceMap.Situation sit = map.get(situation);
        if (sit == null || sit.lines().isEmpty() || "unsorted".equals(situation)) return Optional.empty();
        long now = level.getGameTime();
        synchronized (LAST) {
            Long prev = LAST.get(entity);
            if (!force) {
                if (prev != null && now - prev < VoiceConfig.COOLDOWN_TICKS.get()) return Optional.empty();
                if (entity.getRandom().nextDouble() >= VoiceConfig.CHANCE.get()) return Optional.empty();
            }
            LAST.put(entity, now);
        }
        String id = SELECTOR.pick(entity.getUUID().toString(), sit.lines(), entity.getRandom()::nextInt);
        double range = VoiceConfig.RANGE.get();
        PacketDistributor.sendToPlayersNear(level, null, entity.getX(), entity.getY(), entity.getZ(), range,
                new VoicePayload(entity.getId(), speaker, situation, id, (float) range));
        return Optional.of(new Line(speaker, situation, id, sit.motions()));
    }

    /** 그 상황에 붙은 동작만(말하지 않고). */
    public static List<String> motions(String speaker, String situation) {
        return map(speaker).map(m -> m.get(situation)).map(VoiceMap.Situation::motions).orElse(List.of());
    }

    public static Optional<VoiceMap> map(String speaker) {
        if (speaker == null || !speaker.matches("[a-z0-9_]{1,32}")) return Optional.empty();
        return MAPS.computeIfAbsent(speaker, VoiceLines::loadMap);
    }

    public static void reloadMaps() { MAPS.clear(); }

    private static Optional<VoiceMap> loadMap(String speaker) {
        Path override = FMLPaths.CONFIGDIR.get().resolve("encroach").resolve("voice_maps").resolve(speaker + ".json");
        try {
            if (Files.isRegularFile(override)) {
                try (InputStream in = Files.newInputStream(override)) { return Optional.of(VoiceMap.read(in)); }
            }
            try (InputStream in = VoiceLines.class.getResourceAsStream("/assets/" + EncroachVoice.MODID + "/voice_maps/" + speaker + ".json")) {
                if (in == null) { LOG.warn("[encroach voice] 화자 '{}' 의 상황 연결표가 없음", speaker); return Optional.empty(); }
                return Optional.of(VoiceMap.read(in));
            }
        } catch (IOException ex) {
            LOG.error("[encroach voice] 화자 '{}' 상황 연결표를 읽지 못함", speaker, ex);
            return Optional.empty();
        }
    }
}

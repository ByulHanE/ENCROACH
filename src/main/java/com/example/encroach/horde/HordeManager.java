package com.example.encroach.horde;

import com.example.encroach.ai.EncroachAi;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** 호드 엔진 — 시작 · 웨이브 틱 · 스폰 · 종료. (1단계: 정기 호드) */
public final class HordeManager {
    private HordeManager() {}

    private static int waveCount(int stage) {
        return Math.max(1, HordeConfig.WAVE_BASE.get() + (stage * HordeConfig.WAVE_PER_STAGE10.get()) / 10);
    }
    private static int mobCount(int stage) {
        return Math.max(1, HordeConfig.MOB_BASE.get() + (stage * HordeConfig.MOB_PER_STAGE10.get()) / 10);
    }

    /** 이 게임시각 기준으로, 다음 새벽(dawnTime)까지 남은 틱. */
    private static long ticksUntilDawn(long tod) {
        long dawn = HordeConfig.DAWN_TIME.get();
        return tod < dawn ? dawn - tod : 24000L - tod + dawn;
    }

    /** 호드 시작. stageForCompose = 구성·규모에 쓸 잠식 단계(플레이어 작은 호드는 낮춰 전달). */
    public static void start(ServerLevel l, HordeData d, int kind, int stageForCompose, long now, long tod) {
        d.active = true;
        d.kind = kind;
        d.stageSnapshot = Mth.clamp(stageForCompose, 0, 8);
        d.wavesLeft = waveCount(d.stageSnapshot);
        d.endTime = now + ticksUntilDawn(tod);
        d.nextWave = now;   // 첫 웨이브 즉시
        d.setDirty();
        if (HordeConfig.ANNOUNCE.get()) {
            String key = kind == HordeData.KIND_BLOODMOON ? "message.encroach.horde_bloodmoon"
                    : kind == HordeData.KIND_PLAYER ? "message.encroach.horde_small" : "message.encroach.horde_start";
            for (ServerPlayer p : l.getServer().getPlayerList().getPlayers()) {
                p.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.DARK_RED), false);
                p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0F, 0.6F);
            }
        }
    }

    /** 매 서버틱(호드 진행 중) 호출. */
    public static void tick(ServerLevel l, HordeData d, long now) {
        if (now >= d.endTime) { end(l, d); return; }
        if (now >= d.nextWave && d.wavesLeft > 0) {
            spawnWave(l, d.stageSnapshot);
            d.wavesLeft--;
            d.nextWave = now + HordeConfig.WAVE_INTERVAL.get();
            d.setDirty();
        }
    }

    private static void end(ServerLevel l, HordeData d) {
        d.active = false;
        d.setDirty();
        if (HordeConfig.ANNOUNCE.get())
            for (ServerPlayer p : l.getServer().getPlayerList().getPlayers())
                p.displayClientMessage(Component.translatable("message.encroach.horde_end").withStyle(ChatFormatting.GRAY), false);
    }

    private static void spawnWave(ServerLevel l, int stage) {
        int cap = HordeConfig.CAP_PER_PLAYER.get();
        int max = Math.max(HordeConfig.SPAWN_MAX.get(), HordeConfig.SPAWN_MIN.get() + 1);
        for (ServerPlayer p : l.getServer().getPlayerList().getPlayers()) {
            if (p.level() != l || p.isSpectator() || p.isCreative()) continue;
            int near = l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(max + 8)).size();
            if (near >= cap) continue;
            spawnAround(l, p, stage, Math.min(mobCount(stage), cap - near));
        }
    }

    /** 플레이어 p 주변 링(min~max 거리)에 count 마리 감염체를 스폰하고 즉시 추적시킨다. (호드 웨이브 · 블러드 문 상시 스폰 공용) */
    public static void spawnAround(ServerLevel l, ServerPlayer p, int stage, int count) {
        if (count <= 0) return;
        RandomSource r = l.random;
        int min = HordeConfig.SPAWN_MIN.get(), max = Math.max(HordeConfig.SPAWN_MAX.get(), min + 1);
        List<EntityType<? extends Mob>> types = HordeCompose.rollWave(stage, r, count);
        for (EntityType<? extends Mob> type : types) {
            double ang = r.nextDouble() * Math.PI * 2;
            double rad = min + r.nextDouble() * (max - min);
            int x = Mth.floor(p.getX() + Math.cos(ang) * rad);
            int z = Mth.floor(p.getZ() + Math.sin(ang) * rad);
            if (!l.hasChunkAt(new BlockPos(x, 0, z))) continue;
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            Mob m = type.create(l);
            if (m == null) continue;
            m.moveTo(x + 0.5, y, z + 0.5, r.nextFloat() * 360F, 0);
            m.finalizeSpawn(l, l.getCurrentDifficultyAt(new BlockPos(x, y, z)), MobSpawnType.EVENT, null);
            l.addFreshEntity(m);
            EncroachAi.forceTarget(m, p);
        }
    }

    public static int stageWaves(int stage) { return waveCount(stage); }

    private static long lastPlayer = Long.MIN_VALUE;

    /** 플레이어 발동 '작은 호드' — 잠식 단계를 낮춰 1회 소규모 스폰. 성공 시 true. */
    public static boolean playerHorde(ServerLevel l, ServerPlayer p) {
        long now = l.getGameTime();
        if (lastPlayer != Long.MIN_VALUE && now - lastPlayer < HordeConfig.PLAYER_CD.get()) return false;
        lastPlayer = now;
        int stage = Math.max(0, EncroachAi.stage() - HordeConfig.SMALL_STAGE_DOWN.get());
        spawnAround(l, p, stage, mobCount(stage));
        if (HordeConfig.ANNOUNCE.get()) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.encroach.horde_small")
                    .withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
            p.playNotifySound(net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F);
        }
        return true;
    }
}

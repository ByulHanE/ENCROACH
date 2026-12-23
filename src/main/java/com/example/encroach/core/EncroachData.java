package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 월드 하나에 하나뿐인 잠식도. 오버월드 저장 파일(data/encroach_phase.dat)에 기록된다.
 * 점수가 오르면 단계가 오르고, 단계가 오른 직후에는 일정 시간 점수가 고정된다.
 */
public class EncroachData extends SavedData {
    private static final String NAME = "encroach_phase";
    public static final int MAX_PHASE = 8;

    private long points;
    private int phase;
    private int lockTicks;

    public static EncroachData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(EncroachData::new, EncroachData::load, null), NAME);
    }

    private static EncroachData load(CompoundTag tag, HolderLookup.Provider registries) {
        EncroachData d = new EncroachData();
        d.points = tag.getLong("points");
        d.phase = tag.getInt("phase");
        d.lockTicks = tag.getInt("lock");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("points", points);
        tag.putInt("phase", phase);
        tag.putInt("lock", lockTicks);
        return tag;
    }

    public long points() { return points; }
    public int phase() { return phase; }
    public int lockTicks() { return lockTicks; }

    /** 다음 단계까지 필요한 점수(최고 단계면 -1). */
    public long nextPhasePoints() {
        return phase >= MAX_PHASE ? -1 : EncroachConfig.phasePoints()[phase + 1];
    }

    /** 점수를 더하거나 뺀다. 단계가 오른 직후의 고정 시간에는 무시된다. */
    public void addPoints(MinecraftServer server, long amount) {
        if (amount == 0 || lockTicks > 0) return;
        points = Math.max(0, points + amount);
        recalc(server);
        setDirty();
    }

    /** 명령어용: 단계를 바로 바꾼다(점수도 그 단계의 시작 점수로 맞춤). */
    public void forcePhase(MinecraftServer server, int newPhase) {
        newPhase = Math.max(0, Math.min(MAX_PHASE, newPhase));
        points = EncroachConfig.phasePoints()[newPhase];
        lockTicks = 0;
        changePhase(server, newPhase);
        setDirty();
    }

    public void tick() {
        if (lockTicks > 0) {
            lockTicks--;
            if (lockTicks % 200 == 0) setDirty();
        }
    }

    private void recalc(MinecraftServer server) {
        long[] th = EncroachConfig.phasePoints();
        int p = 0;
        for (int i = MAX_PHASE; i >= 0; i--) if (points >= th[i]) { p = i; break; }
        if (p != phase) {
            boolean up = p > phase;
            changePhase(server, p);
            if (up) lockTicks = EncroachConfig.PHASE_LOCK_TICKS.get();
        }
    }

    private void changePhase(MinecraftServer server, int p) {
        boolean up = p > phase;
        phase = p;
        Component msg = Component.translatable(up ? "message.encroach.phase_up" : "message.encroach.phase_down", p)
                .withStyle(up ? ChatFormatting.DARK_RED : ChatFormatting.DARK_GREEN);
        server.getPlayerList().getPlayers().forEach(pl -> {
            pl.displayClientMessage(msg, false);
            if (up) pl.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0f, 0.6f);
        });
    }
}

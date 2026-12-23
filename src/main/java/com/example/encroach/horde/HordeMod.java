package com.example.encroach.horde;

import com.example.encroach.ai.EncroachAi;
import com.example.encroach.core.RedMoon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** 호드 이벤트 모듈 배선: 정기 호드 트리거 + 블러드 문 + 호드 밤 수면 차단. */
public final class HordeMod {
    private HordeMod() {}

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(HordeMod::serverTick);
        NeoForge.EVENT_BUS.addListener(HordeMod::onSleep);
        NeoForge.EVENT_BUS.addListener(HordeMod::onLogin);
        NeoForge.EVENT_BUS.addListener(HordeMod::onServerStarted);
    }

    static void serverTick(ServerTickEvent.Post e) {
        if (!HordeConfig.ENABLED.get()) return;
        MinecraftServer s = e.getServer();
        ServerLevel l = s.overworld();
        if (l == null) return;
        long now = l.getGameTime();
        if ((now & 7L) != 0L) return;   // 0.4초마다 점검
        long tod = l.getDayTime() % 24000L;
        HordeData d = HordeData.get(s);

        BloodMoon.tick(l, now, tod);   // 블러드 문은 호드 진행 중에도 계속 돈다

        if (d.active) { HordeManager.tick(l, d, now); return; }

        // 정기 호드: 월드 생성 후 N일째 밤 자정
        if (HordeConfig.PERIODIC.get()) {
            long day = l.getDayTime() / 24000L;
            int period = HordeConfig.PERIOD_DAYS.get();
            long start = HordeConfig.START_TIME.get();
            if (day > 0 && day % period == 0 && d.lastPeriodicDay != day
                    && tod >= start && tod < start + 400L) {
                d.lastPeriodicDay = day;
                HordeManager.start(l, d, HordeData.KIND_PERIODIC, EncroachAi.stage(), now, tod);
            }
        }
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) BloodMoon.syncTo(p);
    }

    static void onServerStarted(ServerStartedEvent e) {
        ServerLevel l = e.getServer().overworld();
        if (l != null) BloodMoon.restore(l);
    }

    /** 오늘 밤이 호드 밤인가 — 진행 중이거나, 정기 호드 날이거나, 블러드 문. */
    public static boolean hordeNight(ServerLevel l) {
        if (!HordeConfig.ENABLED.get()) return false;
        if (HordeData.get(l.getServer()).active) return true;
        if (RedMoon.active()) return true;
        if (HordeConfig.PERIODIC.get()) {
            long day = l.getDayTime() / 24000L;
            if (day > 0 && day % HordeConfig.PERIOD_DAYS.get() == 0) return true;
        }
        return false;
    }

    static void onSleep(CanPlayerSleepEvent e) {
        Player pl = e.getEntity();
        if (!(pl.level() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD) return;
        if (hordeNight(l)) {
            e.setProblem(Player.BedSleepingProblem.NOT_SAFE);
            pl.displayClientMessage(Component.translatable("message.encroach.horde_no_sleep").withStyle(ChatFormatting.DARK_RED), true);
        }
    }
}

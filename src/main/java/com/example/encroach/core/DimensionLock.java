package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 지옥(네더)·공허(엔드)를 막는다.
 *  - 어떤 방법으로든(차원문·엔드 차원문·관문) 두 차원으로 넘어가려 하면 취소
 *  - 흑요석 틀에 불을 붙여도 네더 차원문이 열리지 않음
 *  - 월드 생성 때 폐허 차원문(모든 종류)·요새(엔드 차원문 방)가 생기지 않음 → data/minecraft/tags/worldgen/biome/has_structure/*.json 에서 비움
 */
public final class DimensionLock {
    public static void init() {
        NeoForge.EVENT_BUS.addListener(DimensionLock::onTravel);
        NeoForge.EVENT_BUS.addListener(DimensionLock::onPortal);
    }

    private static boolean blocked(ResourceKey<Level> dim) {
        return (dim == Level.NETHER && EncroachConfig.BLOCK_NETHER.get()) || (dim == Level.END && EncroachConfig.BLOCK_END.get());
    }

    private static void onTravel(EntityTravelToDimensionEvent e) {
        if (!blocked(e.getDimension())) return;
        e.setCanceled(true);
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 40 == 0) {
            p.displayClientMessage(Component.translatable(e.getDimension() == Level.NETHER ? "message.encroach.nether_sealed" : "message.encroach.end_sealed")
                    .withStyle(ChatFormatting.DARK_RED), true);
        }
    }

    private static void onPortal(BlockEvent.PortalSpawnEvent e) {
        if (EncroachConfig.BLOCK_NETHER.get()) e.setCanceled(true);
    }

    private DimensionLock() {}
}

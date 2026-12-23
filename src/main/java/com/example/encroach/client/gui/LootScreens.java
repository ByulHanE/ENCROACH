package com.example.encroach.client.gui;

import com.example.encroach.EncroachMod;
import com.example.encroach.gear.Gear;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** 파밍창 화면 등록 (2026-12-20 택기어 담당) — 장비 화면(GearScreen)이 LootMenu 면 오른쪽 시체 판을 그림. 본체 등록 코드(EncroachClient)는 그대로 둠 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LootScreens {
    private LootScreens() {}

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent e) {
        e.register(Gear.LOOT_MENU.get(), GearScreen::new);
    }
}

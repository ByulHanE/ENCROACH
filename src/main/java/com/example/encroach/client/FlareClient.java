package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.HordeFlareItem;
import com.example.encroach.item.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** 신호 플레어 뚜껑 열림 예측값 encroach:open (0 닫힘 → 1 열림). 모델 overrides 로 열린 모델로 바뀜. */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class FlareClient {
    private FlareClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> ItemProperties.register(ModItems.HORDE_FLARE.get(),
                ResourceLocation.fromNamespaceAndPath(EncroachMod.MOD_ID, "open"),
                (stack, level, ent, seed) -> {
                    if (ent == null || !ent.isUsingItem() || ent.getUseItem() != stack) return 0F;
                    return Mth.clamp((HordeFlareItem.USE_MAX - ent.getUseItemRemainingTicks()) / (float) HordeFlareItem.OPEN_TICKS, 0F, 1F);
                }));
    }
}

package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;

/** 신규 몹 클라이언트 쪽: 서버에서 온 상태 payload 분배. */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class MobClient {
    private MobClient() {}

    public static void receive(CompoundTag t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        switch (t.getString("k")) {
            case "smoke" -> SmokeClient.receive(t);
            case "sanity" -> SanityClient.receive(t);
            case "ai" -> AiDebugClient.receive(t, now);                                   // 2-4 J debug_ai 머리 위 글자
            default -> {}
        }
    }

    public static boolean spotted(Entity e) { return false; }
}

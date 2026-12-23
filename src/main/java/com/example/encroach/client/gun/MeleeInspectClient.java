package com.example.encroach.client.gun;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** 서버가 알려 준 다른 플레이어의 살펴보기 → 그 사람 3인칭 동작 (클라이언트 전용) */
public final class MeleeInspectClient {
    private MeleeInspectClient() {}

    public static void play(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity en = mc.level.getEntity(entityId);
        if (en instanceof LivingEntity e && en != mc.player) MeleeAnim.onInspect(e);
    }
}

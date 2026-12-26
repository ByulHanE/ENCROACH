package com.example.encroach.ai;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 감염체와 변이체(변이 기둥 1~4 · 종양 군락 · 지휘체)는 같은 편 — 서로 노리지 않고, 서로에게 피해를 주지 않음(사용자 2026-12-26).
 *
 * <p>같은 편 목록은 엔티티 태그 {@code encroach:infected_side}(= {@code #encroach:infected} + 변이체 + 지휘체).
 * {@code encroach:infected} 에 변이체를 넣지 않은 이유: 그 태그는 공통 AI(무리 · 조사 · 부위 피격 기절)와 NPC 의 감염체 판별에도 쓰여
 * 넣으면 변이체의 움직임까지 바뀜. 새 변이체를 만들면 infected_side 태그에 한 줄만 넣으면 됨.
 */
public final class InfectedSide {
    public static final TagKey<EntityType<?>> TAG = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("encroach", "infected_side"));

    private InfectedSide() {}

    /** 모드 생성자에서 한 번 부름 */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, InfectedSide::onChangeTarget);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, InfectedSide::onIncoming);
    }

    /** 감염체 쪽(감염체 · 변이체 · 지휘체)인지 */
    public static boolean is(Entity e) {
        return e != null && e.getType().is(TAG);
    }

    /** 표적 고르기 · 되갚기 · 무리 알림 · 강제 표적 — 어느 길로 오든 같은 편은 표적이 되지 않음 */
    private static void onChangeTarget(LivingChangeTargetEvent e) {
        LivingEntity t = e.getNewAboutToBeSetTarget();
        if (t != null && !e.getEntity().level().isClientSide && is(t) && is(e.getEntity())) e.setCanceled(true);
    }

    /** 이미 휘두른 공격 · 범위 공격에 같은 편이 맞아도 피해 없음(감염체끼리는 원래 이렇게 됨 → 변이체까지 넓힘) */
    private static void onIncoming(LivingIncomingDamageEvent e) {
        Entity src = e.getSource().getEntity();
        if (src != null && src != e.getEntity() && !e.getEntity().level().isClientSide && is(src) && is(e.getEntity())) e.setCanceled(true);
    }
}

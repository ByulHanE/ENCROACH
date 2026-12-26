package com.example.encroach.ai.feed.client;

import com.example.encroach.ai.feed.CorpseFeeding;
import com.example.encroach.ai.feed.FeedPayload;
import com.google.common.collect.MapMaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

import java.util.Map;

/**
 * 시체 먹기 동작을 모델 위에 얹어 그림(클라이언트 전용).
 *
 * <p>각 모델 setupAnim 맨 끝(기존 동작을 다 그린 뒤)에 한 줄:
 * <pre>com.example.encroach.ai.feed.client.CorpseFeedClient.animate(this, entity, ageInTicks);</pre>
 * 감염 인간 · 감염 주민 · 군인 좀비 · 방호복 좀비 모델 4개. 다른 몹은 아무 일도 하지 않음.
 *
 * <p>단계가 바뀔 때 {@value #BLEND_TICKS}틱 동안 앞 동작(멈춘 자리)에서 새 동작으로 섞어 넘김 — 씹던 중 고개를 들어도 튀지 않게.
 */
public final class CorpseFeedClient {
    static final float BLEND_TICKS = 4.0F;
    private static final Vector3f CACHE = new Vector3f();

    /** 단계 · 시작 시각(엔티티 tickCount 기준) · 앞 단계(섞기용) */
    static final class St {
        int phase, prevPhase;
        float start, prevSec, switchAt;
    }

    /** 엔티티 객체 자체로 구분(Entity.equals 는 번호만 비교 → 월드에 다시 들어왔을 때 같은 번호의 다른 몹에 옛 동작이 붙는 것 방지) */
    static final Map<Entity, St> STATES = new MapMaker().weakKeys().makeMap();

    private CorpseFeedClient() {}

    public static void init() {
        CorpseFeeding.setClientHandler(CorpseFeedClient::onPayload);
    }

    static void onPayload(FeedPayload p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity e = mc.level.getEntity(p.entityId());
        if (e == null) return;
        float now = e.tickCount;
        St s = STATES.computeIfAbsent(e, k -> new St());
        s.prevPhase = s.phase;
        s.prevSec = (now - s.start) / 20.0F;
        s.switchAt = now;
        s.phase = p.phase();
        s.start = now - p.elapsed();
        if (s.phase == 0 && s.prevPhase == 0) STATES.remove(e);
    }

    /** 모델 setupAnim 끝에서 부름. 먹기 단계가 아니면 아무것도 안 함. */
    public static void animate(HierarchicalModel<?> model, Entity entity, float ageInTicks) {
        St s = STATES.get(entity);
        if (s == null) return;
        if (entity instanceof LivingEntity le && le.isDeadOrDying()) { STATES.remove(entity); return; }   // 먹다가 죽으면 AI 가 멈춰 끝 신호가 오지 않음 → 사망 동작에 겹치지 않게
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        FeedAnimations.Set set = "encroach".equals(id.getNamespace()) ? FeedAnimations.forId(id.getPath()) : null;
        if (set == null) return;
        float w = Math.min(1.0F, Math.max(0.0F, (ageInTicks - s.switchAt) / BLEND_TICKS));
        if (w < 1.0F && s.prevPhase != 0) play(model, set.get(s.prevPhase), s.prevSec, 1.0F - w);
        if (s.phase != 0) play(model, set.get(s.phase), (ageInTicks - s.start) / 20.0F, w);
        else if (w >= 1.0F) STATES.remove(entity);
    }

    private static void play(HierarchicalModel<?> model, AnimationDefinition def, float seconds, float weight) {
        if (def == null || weight <= 0.0F) return;
        KeyframeAnimations.animate(model, def, (long) (Math.max(0.0F, seconds) * 1000.0F), weight, CACHE);
    }
}

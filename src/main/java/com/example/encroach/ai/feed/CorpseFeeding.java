package com.example.encroach.ai.feed;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;

/**
 * 인간형 감염체 시체 먹기(사용자 2026-12-23 "감염체 AI 시체 먹방 모션").
 *
 * <p>모드 본체 생성자에서 한 줄로 부름: <pre>CorpseFeeding.init(modEventBus);</pre>
 * <ul>
 *   <li>먹는 감염체: 엔티티 태그 {@code encroach:corpse_eaters}(감염 인간 · 감염 주민 · 군인 좀비 · 방호복 좀비). 월드에 들어올 때 {@link EatCorpseGoal} 을 우선순위 1 로 붙임.</li>
 *   <li>먹는 시체: 모드의 시체 엔티티({@code CorpseEntity}) — 뼈가 되지 않은 것.</li>
 *   <li>동작은 서버가 단계만 보내고({@link FeedPayload}), 클라이언트 {@code CorpseFeedClient} 가 모델 위에 얹어 그림.</li>
 * </ul>
 */
public final class CorpseFeeding {
    public static final TagKey<EntityType<?>> EATERS = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("encroach", "corpse_eaters"));
    public static final int GOAL_PRIORITY = 1;   // 기존 추격(2)보다 앞 — 고개 드는 1초 동안 추격이 끼어들지 않게

    static volatile Consumer<FeedPayload> clientHandler = p -> {};

    private CorpseFeeding() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(CorpseFeeding::registerPayloads);
        NeoForge.EVENT_BUS.addListener(CorpseFeeding::onJoin);
        NeoForge.EVENT_BUS.addListener(CorpseFeeding::onStartTracking);
        if (FMLEnvironment.dist.isClient()) com.example.encroach.ai.feed.client.CorpseFeedClient.init();
    }

    public static void setClientHandler(Consumer<FeedPayload> h) { clientHandler = h; }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(FeedPayload.TYPE, FeedPayload.STREAM_CODEC, CorpseFeeding::handle);   // 메인 스레드에서 처리
    }

    private static void handle(FeedPayload payload, IPayloadContext context) {
        clientHandler.accept(payload);
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide()) return;
        if (!(e.getEntity() instanceof PathfinderMob mob) || !mob.getType().is(EATERS)) return;
        if (goalOf(mob) == null) mob.goalSelector.addGoal(GOAL_PRIORITY, new EatCorpseGoal(mob));   // 다시 들어와도 한 번만
    }

    /** 몹에 붙은 먹기 목표(없으면 null) — 따로 맵에 들고 있지 않음(몹이 사라지면 같이 사라지게) */
    static EatCorpseGoal goalOf(PathfinderMob mob) {
        for (WrappedGoal w : mob.goalSelector.getAvailableGoals())
            if (w.getGoal() instanceof EatCorpseGoal g) return g;
        return null;
    }

    /** 먹는 중인 감염체가 새로 보이기 시작한 플레이어에게도 지금 단계를 알려 줌. */
    private static void onStartTracking(PlayerEvent.StartTracking e) {
        if (!(e.getTarget() instanceof PathfinderMob mob) || !(e.getEntity() instanceof ServerPlayer sp)) return;
        if (!mob.getType().is(EATERS)) return;
        EatCorpseGoal g = goalOf(mob);
        if (g != null && g.phase() != EatCorpseGoal.NONE)
            PacketDistributor.sendToPlayer(sp, new FeedPayload(mob.getId(), g.phase(), g.phaseTicks()));
    }

    static void send(Entity mob, int phase, int elapsed) {
        PacketDistributor.sendToPlayersTrackingEntity(mob, new FeedPayload(mob.getId(), phase, elapsed));
    }
}

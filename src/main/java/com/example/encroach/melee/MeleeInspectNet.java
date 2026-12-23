package com.example.encroach.melee;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 근접무기 3인칭 살펴보기를 다른 플레이어에게도 (2026-12-20, 택기어).
 * 살펴보기 키를 누른 사람의 컴퓨터 → 서버 ({@link Inspect}, 내용 없음) → 그 사람을 보고 있는 다른 사람들 ({@link Sync}, 누구인지 번호).
 * 받은 쪽은 그 사람이 든 무기의 inspect 동작을 틂 (무기 · 동작 고르기는 받는 쪽 MeleeAnim 과 같음).
 * 서버는 같은 사람이 0.5초 안에 다시 보내면 버림 (도배 막기). 동작 자체는 보이는 것뿐이라 게임 규칙은 바뀌지 않음.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class MeleeInspectNet {
    private MeleeInspectNet() {}

    /** 컴퓨터 → 서버: "나 살펴보기 시작" */
    public record Inspect() implements CustomPacketPayload {
        public static final Inspect INSTANCE = new Inspect();
        public static final Type<Inspect> TYPE = new Type<>(EncroachMod.id("melee_inspect"));
        public static final StreamCodec<ByteBuf, Inspect> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** 서버 → 보고 있는 다른 사람: "이 사람(entity 번호)이 살펴보기 시작" */
    public record Sync(int entity) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(EncroachMod.id("melee_inspect_sync"));
        public static final StreamCodec<ByteBuf, Sync> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Sync::new, Sync::entity);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent e) {
        e.registrar("1").optional()
                .playToServer(Inspect.TYPE, Inspect.STREAM_CODEC, MeleeInspectNet::onServer)
                .playToClient(Sync.TYPE, Sync.STREAM_CODEC, MeleeInspectNet::onClient);
    }

    private static void onServer(Inspect msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) return;
            Integer last = LAST.get(sp);
            if (last != null && sp.tickCount - last >= 0 && sp.tickCount - last < 10) return;
            LAST.put(sp, sp.tickCount);
            PacketDistributor.sendToPlayersTrackingEntity(sp, new Sync(sp.getId()));   // 본인은 빼고 (본인은 이미 틂)
        });
    }

    private static void onClient(Sync msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> com.example.encroach.client.gun.MeleeInspectClient.play(msg.entity()));
    }

    /** 자기 캐릭터가 살펴보기를 틀었을 때 (클라이언트) — 서버에 알림 */
    public static void sendInspect() {
        PacketDistributor.sendToServer(Inspect.INSTANCE);
    }
}

package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 물린 상처 모양 (12/11): 서버 → 그 플레이어를 보는 모든 사람. packed = 부위마다 3비트 (body.Bite) */
public final class BitePayloads {
    private BitePayloads() {}
    public record Sync(int entity, int packed) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(EncroachMod.id("bite_sync"));
        public static final StreamCodec<ByteBuf, Sync> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sync::entity, ByteBufCodecs.INT, Sync::packed, Sync::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Sync m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) com.example.encroach.client.BiteLayer.set(m.entity(), m.packed()); });
        }
    }
}

package com.example.encroach.horde;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 호드 관련 서버 → 클라이언트 패킷. */
public final class HordePayloads {
    private HordePayloads() {}

    /** 블러드 문 상태 동기화 (붉은 연출 on/off). */
    public record BloodMoon(boolean active) implements CustomPacketPayload {
        public static final Type<BloodMoon> TYPE = new Type<>(EncroachMod.id("bloodmoon"));
        public static final StreamCodec<ByteBuf, BloodMoon> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, BloodMoon::active, BloodMoon::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(BloodMoon m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) com.example.encroach.horde.client.BloodMoonClient.set(m.active()); });
        }
    }
}

package com.example.encroach.supply;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 보급 화살표 (서버 → 클라이언트, 1초마다): 듣는 사람 · 라디오를 든 사람에게만 */
public final class SupplyPayloads {
    private SupplyPayloads() {}
    /** phase: SupplyData 단계 · left: 투하까지 남은 틱 (카운트다운) 또는 사라질 때까지 남은 틱 (착륙) */
    public record Hud(int phase, int tier, int x, int y, int z, int left) implements CustomPacketPayload {
        public static final Type<Hud> TYPE = new Type<>(EncroachMod.id("supply_hud"));
        public static final StreamCodec<ByteBuf, Hud> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Hud::phase, ByteBufCodecs.VAR_INT, Hud::tier, ByteBufCodecs.VAR_INT, Hud::x, ByteBufCodecs.VAR_INT, Hud::y, ByteBufCodecs.VAR_INT, Hud::z,
                ByteBufCodecs.VAR_INT, Hud::left, Hud::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Hud m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) com.example.encroach.supply.client.SupplyClient.hud(m); });
        }
    }
}

package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 잠식 측정기 단말기 화면 통신 */
public final class GaugePayloads {
    private GaugePayloads() {}

    /** 서버 → 클라: 단말기 화면 열기 (open=true) / 열린 화면 새로고침 (false). 내용은 NBT 한 덩어리 */
    public record Data(boolean open, CompoundTag data) implements CustomPacketPayload {
        public static final Type<Data> TYPE = new Type<>(EncroachMod.id("gauge_data"));
        public static final StreamCodec<ByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Data::open, ByteBufCodecs.COMPOUND_TAG, Data::data, Data::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 화면이 열려 있는 동안 2초마다 새 정보 요청 (지도는 처음 열 때만 보냄) */
    public record Refresh(int dummy) implements CustomPacketPayload {
        public static final Type<Refresh> TYPE = new Type<>(EncroachMod.id("gauge_refresh"));
        public static final StreamCodec<ByteBuf, Refresh> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Refresh::dummy, Refresh::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

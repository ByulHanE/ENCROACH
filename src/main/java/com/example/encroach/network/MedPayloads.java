package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 의료 단말기 화면 통신 */
public final class MedPayloads {
    private MedPayloads() {}

    /** 서버 → 클라: 의료 단말기 화면 열기 (open=true) / 열린 화면 새로고침 (false). 서버만 아는 진단 정보 (식중독 경과, 설정값) */
    public record Data(boolean open, CompoundTag data) implements CustomPacketPayload {
        public static final Type<Data> TYPE = new Type<>(EncroachMod.id("med_data"));
        public static final StreamCodec<ByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Data::open, ByteBufCodecs.COMPOUND_TAG, Data::data, Data::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 화면이 열려 있는 동안 1초마다 새 진단 요청 */
    public record Refresh(int dummy) implements CustomPacketPayload {
        public static final Type<Refresh> TYPE = new Type<>(EncroachMod.id("med_refresh"));
        public static final StreamCodec<ByteBuf, Refresh> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Refresh::dummy, Refresh::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

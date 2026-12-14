package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** ㈜임도혁 단말기 통신: 서버 → 클라 상태(Data), 클라 → 서버 요청(Act: sync · charge · cashout · bet · roulette · lotto · admin) */
public final class CasinoPayloads {
    private CasinoPayloads() {}

    public record Data(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Data> TYPE = new Type<>(EncroachMod.id("casino_data"));
        public static final StreamCodec<ByteBuf, Data> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Data::data, Data::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Act(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(EncroachMod.id("casino_act"));
        public static final StreamCodec<ByteBuf, Act> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Act::data, Act::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

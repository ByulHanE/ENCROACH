package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 신규 몹 상태 (서버 → 클라): k = "alp"(알프 기생 · 떼기 진행) · "dog"(반려견 발각 표시) */
public final class MobPayloads {
    private MobPayloads() {}

    public record Data(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Data> TYPE = new Type<>(EncroachMod.id("mob_data"));
        public static final StreamCodec<ByteBuf, Data> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Data::data, Data::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
    /** 클라 → 서버: 목걸이 칸의 휘슬 불기 키 */
    public record Whistle(boolean on) implements CustomPacketPayload {
        public static final Type<Whistle> TYPE = new Type<>(EncroachMod.id("whistle"));
        public static final StreamCodec<ByteBuf, Whistle> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Whistle::on, Whistle::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

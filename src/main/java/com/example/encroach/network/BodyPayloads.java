package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 요구 #206 부위 피격 통신 */
public final class BodyPayloads {
    private BodyPayloads() {}

    /** 서버 → 클라: 내 부위 상태 (BodyState.sync + contusionLeft) */
    public record State(CompoundTag data) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EncroachMod.id("body_state"));
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, State::data, State::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 상세 창에서 치료할 부위 고름 (-1 = 자동) */
    public record Select(int part) implements CustomPacketPayload {
        public static final Type<Select> TYPE = new Type<>(EncroachMod.id("body_select"));
        public static final StreamCodec<ByteBuf, Select> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Select::part, Select::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

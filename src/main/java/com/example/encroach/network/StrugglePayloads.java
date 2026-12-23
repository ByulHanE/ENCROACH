package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 힘겨루기 미니게임 통신: 서버 → 클라(게이지 상태), 클라 → 서버(버튼 연타) */
public final class StrugglePayloads {
    private StrugglePayloads() {}

    /** active: 힘겨루기 중인지, meter: 0(감염됨)~1(뿌리침), timeLeft: 남은 시간 0~1 */
    public record State(boolean active, float meter, float timeLeft) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EncroachMod.id("struggle_state"));
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, State::active,
                ByteBufCodecs.FLOAT, State::meter,
                ByteBufCodecs.FLOAT, State::timeLeft,
                State::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 플레이어가 버튼을 한 번 눌렀음 */
    public record Mash() implements CustomPacketPayload {
        public static final Mash INSTANCE = new Mash();
        public static final Type<Mash> TYPE = new Type<>(EncroachMod.id("struggle_mash"));
        public static final StreamCodec<ByteBuf, Mash> STREAM_CODEC = StreamCodec.unit(INSTANCE);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

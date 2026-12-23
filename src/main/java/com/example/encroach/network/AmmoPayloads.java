package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 탄 등급 고르기 (12/7): 클라 Alt 창 → 서버 (등급 id), 서버 → 클라 (바꿨으면 재장전 시작) */
public final class AmmoPayloads {
    private AmmoPayloads() {}

    public record Select(String grade) implements CustomPacketPayload {
        public static final Type<Select> TYPE = new Type<>(EncroachMod.id("ammo_select"));
        public static final StreamCodec<ByteBuf, Select> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Select::grade, Select::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
    public record Done(boolean ok) implements CustomPacketPayload {
        public static final Type<Done> TYPE = new Type<>(EncroachMod.id("ammo_select_done"));
        public static final StreamCodec<ByteBuf, Done> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Done::ok, Done::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

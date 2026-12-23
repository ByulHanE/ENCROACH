package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 시작 위치 선택 지도 (요구 #186) */
public final class SpawnMapPayloads {
    private SpawnMapPayloads() {}

    /** 서버 → 클라: 지도 열기 (도시 목록 C: id · ko · en · pop · x · z · reg · f(1 공항 2 산업단지 4 항구), R: 무작위 버튼) */
    public record Open(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(EncroachMod.id("spawn_map_open"));
        public static final StreamCodec<ByteBuf, Open> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Open::data, Open::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
    /** 클라 → 서버: 고른 도시 id (-1 = 무작위) */
    public record Choose(int city) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = new Type<>(EncroachMod.id("spawn_map_choose"));
        public static final StreamCodec<ByteBuf, Choose> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Choose::city, Choose::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

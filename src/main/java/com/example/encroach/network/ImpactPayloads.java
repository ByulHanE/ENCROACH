package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 총알이 블록에 맞음 (서버 → 근처 클라, 요구 #245): x · y · z · face · state(블록 상태 번호) · ammo · gun */
public final class ImpactPayloads {
    private ImpactPayloads() {}
    public record Hit(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Hit> TYPE = new Type<>(EncroachMod.id("bullet_impact"));
        public static final StreamCodec<ByteBuf, Hit> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Hit::data, Hit::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

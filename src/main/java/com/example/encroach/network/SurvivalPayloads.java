package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 요구 #220 지구력 · 수분 통신 */
public final class SurvivalPayloads {
    private SurvivalPayloads() {}

    /** 서버 → 클라: 지구력 · 수분 · 지침 */
    public record State(CompoundTag data) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EncroachMod.id("survival_state"));
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, State::data, State::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 빈손으로 물 블록을 우클릭 (서버가 다시 확인하고 마심) */
    public record Drink() implements CustomPacketPayload {
        public static final Type<Drink> TYPE = new Type<>(EncroachMod.id("survival_drink"));
        public static final StreamCodec<ByteBuf, Drink> STREAM_CODEC = StreamCodec.unit(new Drink());
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 빠른 달리기 켜기(달리기 키 두 번) / 끄기 — 서버가 조건을 다시 봄 */
    public record Boost(boolean on) implements CustomPacketPayload {
        public static final Type<Boost> TYPE = new Type<>(EncroachMod.id("survival_boost"));
        public static final StreamCodec<ByteBuf, Boost> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Boost::on, Boost::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 파쿠르 동작 (요구 #237, Parkour.VAULT ~) — 서버가 지구력 · 부상을 다시 봄 */
    public record ParkourAct(int kind) implements CustomPacketPayload {
        public static final Type<ParkourAct> TYPE = new Type<>(EncroachMod.id("parkour_act"));
        public static final StreamCodec<ByteBuf, ParkourAct> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ParkourAct::kind, ParkourAct::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 서버 → 클라: 파쿠르 동작이 안 됨 (지구력 · 부상) — 클라가 멈추고 지구력 줄을 깜빡임 */
    public record ParkourDeny(int kind) implements CustomPacketPayload {
        public static final Type<ParkourDeny> TYPE = new Type<>(EncroachMod.id("parkour_deny"));
        public static final StreamCodec<ByteBuf, ParkourDeny> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ParkourDeny::kind, ParkourDeny::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 서버 → 클라: 다른 플레이어(또는 본인 구르기)의 파쿠르 동작 — 3인칭 자세 */
    public record ParkourAnim(int entity, int kind) implements CustomPacketPayload {
        public static final Type<ParkourAnim> TYPE = new Type<>(EncroachMod.id("parkour_anim"));
        public static final StreamCodec<ByteBuf, ParkourAnim> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ParkourAnim::entity, ByteBufCodecs.VAR_INT, ParkourAnim::kind, ParkourAnim::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

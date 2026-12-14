package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 상인 거래 · 방역 단말기 의뢰 통신 (내용은 NBT 한 덩어리로 주고받음) */
public final class EconPayloads {
    private EconPayloads() {}

    /** 서버 → 클라: 상인 거래창 열기/새로고침 */
    public record TradeOpen(int entity, CompoundTag data) implements CustomPacketPayload {
        public static final Type<TradeOpen> TYPE = new Type<>(EncroachMod.id("trade_open"));
        public static final StreamCodec<ByteBuf, TradeOpen> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, TradeOpen::entity, ByteBufCodecs.COMPOUND_TAG, TradeOpen::data, TradeOpen::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 거래 목록 index 번 줄을 누름 */
    public record TradeAct(int entity, int index) implements CustomPacketPayload {
        public static final Type<TradeAct> TYPE = new Type<>(EncroachMod.id("trade_act"));
        public static final StreamCodec<ByteBuf, TradeAct> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, TradeAct::entity, ByteBufCodecs.VAR_INT, TradeAct::index, TradeAct::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 서버 → 클라: 단말기 화면 열기/새로고침 */
    public record QuestOpen(BlockPos board, CompoundTag data) implements CustomPacketPayload {
        public static final Type<QuestOpen> TYPE = new Type<>(EncroachMod.id("quest_open"));
        public static final StreamCodec<ByteBuf, QuestOpen> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, QuestOpen::board, ByteBufCodecs.COMPOUND_TAG, QuestOpen::data, QuestOpen::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 클라 → 서버: 0 수락 / 1 포기 / 2 보고·납품 */
    public record QuestAct(BlockPos board, int action, int id) implements CustomPacketPayload {
        public static final Type<QuestAct> TYPE = new Type<>(EncroachMod.id("quest_act"));
        public static final StreamCodec<ByteBuf, QuestAct> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, QuestAct::board, ByteBufCodecs.VAR_INT, QuestAct::action, ByteBufCodecs.VAR_INT, QuestAct::id, QuestAct::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}

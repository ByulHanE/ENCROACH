package com.example.encroach.caravan.dialogue;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 캐러밴 상인 대화 통신 (12/10 · 77) */
public final class DialoguePayloads {
    private DialoguePayloads() {}

    /** 서버 → 클라: 상인의 말 한 덩이 (줄들 · 샷 힌트 · 다음 대답 · 끝 여부 · 평판 · 배급표). first = 대화 시작 */
    public record Show(int entity, CompoundTag data) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(EncroachMod.id("dialogue_show"));
        public static final StreamCodec<ByteBuf, Show> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Show::entity, ByteBufCodecs.COMPOUND_TAG, Show::data, Show::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Show m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) com.example.encroach.caravan.dialogue.client.DialogueScreen.receive(m); });
        }
    }
    /** 클라 → 서버: 대답 index 번을 고름 */
    public record Choose(int entity, int index) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = new Type<>(EncroachMod.id("dialogue_choose"));
        public static final StreamCodec<ByteBuf, Choose> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Choose::entity, ByteBufCodecs.VAR_INT, Choose::index, Choose::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Choose m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) { if (com.example.encroach.vigil.VigilDialogue.talking(p)) com.example.encroach.vigil.VigilDialogue.choose(p, m.entity(), m.index()); else if (com.example.encroach.fang.FangDialogue.talking(p)) com.example.encroach.fang.FangDialogue.choose(p, m.entity(), m.index()); else if (com.example.encroach.wheel.WheelDialogue.talking(p)) com.example.encroach.wheel.WheelDialogue.choose(p, m.entity(), m.index()); else if (com.example.encroach.crow.CrowDialogue.talking(p)) com.example.encroach.crow.CrowDialogue.choose(p, m.entity(), m.index()); else CaravanDialogue.choose(p, m.entity(), m.index()); } });   // 까마귀 우편도 같은 화면 (12/11)
        }
    }
    /** 클라 → 서버: 대화가 끝남 (카메라가 돌아온 뒤). then = 0 그냥 · 1 거래 화면 열기 · 2 약탈 시작 */
    public record End(int entity, int then) implements CustomPacketPayload {
        public static final Type<End> TYPE = new Type<>(EncroachMod.id("dialogue_end"));
        public static final StreamCodec<ByteBuf, End> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, End::entity, ByteBufCodecs.VAR_INT, End::then, End::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(End m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) { if (com.example.encroach.vigil.VigilDialogue.talking(p)) com.example.encroach.vigil.VigilDialogue.end(p, m.entity(), m.then()); else if (com.example.encroach.fang.FangDialogue.talking(p)) com.example.encroach.fang.FangDialogue.end(p, m.entity(), m.then()); else if (com.example.encroach.wheel.WheelDialogue.talking(p)) com.example.encroach.wheel.WheelDialogue.end(p, m.entity(), m.then()); else if (com.example.encroach.crow.CrowDialogue.talking(p)) com.example.encroach.crow.CrowDialogue.end(p, m.entity(), m.then()); else CaravanDialogue.end(p, m.entity(), m.then()); } });
        }
    }
}

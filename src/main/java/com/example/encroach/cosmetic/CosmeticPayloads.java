package com.example.encroach.cosmetic;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** 치장 통신 (12/7) */
public final class CosmeticPayloads {
    private CosmeticPayloads() {}

    /** 클라 → 서버: 치장 창 열기 (U 키) */
    public record Open() implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(EncroachMod.id("cosmetic_open"));
        public static final StreamCodec<ByteBuf, Open> STREAM_CODEC = StreamCodec.unit(new Open());
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Open m, IPayloadContext ctx) { ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) Cosmetics.open(p); }); }
    }

    /** 서버 → 클라: 어떤 플레이어의 치장 4칸 */
    public record Sync(int entity, List<ItemStack> items) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(EncroachMod.id("cosmetic_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sync::entity, ItemStack.OPTIONAL_LIST_STREAM_CODEC, Sync::items, Sync::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Sync m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                ItemStack[] a = new ItemStack[4];
                for (int i = 0; i < 4; i++) a[i] = i < m.items.size() ? m.items.get(i) : ItemStack.EMPTY;
                Cosmetics.CLIENT.put(m.entity, a);
                if (ctx.player() != null && ctx.player().getId() == m.entity) {               // 내 것은 칸 데이터에도 (치장 창 미리보기)
                    var h = Cosmetics.slots(ctx.player());
                    for (int i = 0; i < 4; i++) h.setStackInSlot(i, a[i]);
                }
            });
        }
    }
}

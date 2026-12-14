package com.example.encroach.gear;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 격자 인벤토리 통신 (요구 #255) */
public final class GearPayloads {
    private GearPayloads() {}

    /** 클라 → 서버: 장비 화면 열기 (E 키) */
    public record Open() implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(EncroachMod.id("gear_open"));
        public static final StreamCodec<ByteBuf, Open> STREAM_CODEC = StreamCodec.unit(new Open());
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Open m, IPayloadContext ctx) { ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) Gear.open(p); }); }
    }

    /** 클라 → 서버: 격자 칸 클릭 */
    public record Grid(int which, int x, int y, int hx, int hy, boolean rot, int button, boolean shift) implements CustomPacketPayload {
        public static final Type<Grid> TYPE = new Type<>(EncroachMod.id("gear_grid"));
        public static final StreamCodec<ByteBuf, Grid> STREAM_CODEC = StreamCodec.of((b, m) -> {
            b.writeByte(m.which); b.writeByte(m.x); b.writeByte(m.y); b.writeByte(m.hx); b.writeByte(m.hy);
            b.writeBoolean(m.rot); b.writeByte(m.button); b.writeBoolean(m.shift);
        }, b -> new Grid(b.readByte(), b.readByte(), b.readByte(), b.readByte(), b.readByte(), b.readBoolean(), b.readByte(), b.readBoolean()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Grid m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer p && p.containerMenu instanceof GearMenu gm && (m.which == 0 || m.which == 1))
                    gm.gridClick(p, m.which, m.x, m.y, m.hx, m.hy, m.rot, m.button, m.shift);
            });
        }
    }

    /** 서버 → 클라: 내 장비 칸 (TaCZ 탄약 표시 · 화면) */
    public record Sync(ItemStack vest, ItemStack pack) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(EncroachMod.id("gear_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Sync::vest, ItemStack.OPTIONAL_STREAM_CODEC, Sync::pack, Sync::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Sync m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                var h = Gear.slots(ctx.player());
                h.setStackInSlot(Gear.VEST, m.vest);
                h.setStackInSlot(Gear.BACKPACK, m.pack);
            });
        }
    }
}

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

    /** 클라 → 서버: 장비 화면 [조합대] 버튼 — 3×3 조합대 창 열기 (2026-12-20 사용자 "인벤토리가 아닌 조합대 창으로") */
    public record OpenCrafting() implements CustomPacketPayload {
        public static final Type<OpenCrafting> TYPE = new Type<>(EncroachMod.id("gear_open_crafting"));
        public static final StreamCodec<ByteBuf, OpenCrafting> STREAM_CODEC = StreamCodec.unit(new OpenCrafting());
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(OpenCrafting m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer p)) return;
                p.openMenu(new net.minecraft.world.SimpleMenuProvider(
                        (id, inv, pl) -> new PortableCrafting(id, inv, net.minecraft.world.inventory.ContainerLevelAccess.create(pl.level(), pl.blockPosition())),
                        net.minecraft.network.chat.Component.translatable("container.crafting")));
            });
        }
    }

    /** 조합대 블록 없이 여는 3×3 조합 (닫으면 조합 칸 물건은 돌려받음 — 바닐라 조합대와 같음) */
    public static final class PortableCrafting extends net.minecraft.world.inventory.CraftingMenu {
        public PortableCrafting(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.inventory.ContainerLevelAccess access) {
            super(id, inv, access);
        }
        @Override public boolean stillValid(net.minecraft.world.entity.player.Player p) { return p.isAlive(); }   // 옆에 조합대 블록이 없어도 열림
    }

    /** 이 파일에서 새로 더한 통신 등록 (본체 통신 등록 코드는 그대로 — Gear.init 에서 부름) */
    public static void registerExtra(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1");
        r.playToServer(OpenCrafting.TYPE, OpenCrafting.STREAM_CODEC, OpenCrafting::handle);
        r.playToServer(Accessories.Take.TYPE, Accessories.Take.STREAM_CODEC, Accessories.Take::handle);
        r.playToServer(LootMenu.Click.TYPE, LootMenu.Click.STREAM_CODEC, LootMenu.Click::handle);         // 파밍창 시체 장비 칸 누름 (2026-12-20)
        r.playToClient(LootMenu.Sync.TYPE, LootMenu.Sync.STREAM_CODEC, LootMenu.Sync::handle);            // 파밍창 시체 장비 · 캐리어 내용 → 클라   // [장신구] 창 칸 누름 = 빼기 (2026-12-20)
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
                if (ctx.player() instanceof ServerPlayer p && p.containerMenu instanceof GearMenu gm && (m.which == 0 || m.which == 1 || (m.which == 2 && gm instanceof LootMenu)))   // 2 = 파밍창 시체 캐리어 (2026-12-20)
                    gm.gridClick(p, m.which, m.x, m.y, m.hx, m.hy, m.rot, m.button, m.shift);
            });
        }
    }

    /** 서버 → 클라: 내 장비 칸 + 주머니 6칸 (TaCZ 탄약 표시 · 화면) — 2026-12-20 주머니 더함 */
    public record Sync(ItemStack vest, ItemStack pack, java.util.List<ItemStack> pockets) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(EncroachMod.id("gear_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Sync::vest, ItemStack.OPTIONAL_STREAM_CODEC, Sync::pack,
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Sync::pockets, Sync::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Sync m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                var h = Gear.slots(ctx.player());
                h.setStackInSlot(Gear.VEST, m.vest);
                h.setStackInSlot(Gear.BACKPACK, m.pack);
                var pk = Gear.pockets(ctx.player());
                for (int i = 0; i < pk.getSlots() && i < m.pockets.size(); i++) pk.setStackInSlot(i, m.pockets.get(i));
            });
        }
    }
}

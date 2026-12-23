package com.example.encroach.gear;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 파밍창 (2026-12-20 택기어 담당, 사용자 시안 1판 "ㅇㅇ") = 장비 화면(GearMenu 칸 · 번호 그대로) + 오른쪽 시체 판.
 *  - 시체 장비 칸은 메뉴 칸이 아님 (택기어가 장비 화면에 붙이는 칸 49-51 번호를 건드리지 않게) → 누르기는 Click 통신, 내용은 Sync 통신으로 클라에 보냄
 *  - 시체 격자 장비(캐리어)의 격자 = which 2 — 장비 화면 격자와 같은 gridClick (집기 · 놓기 · 맞바꾸기 · 오른쪽 절반 · R 눕히기)
 *  - Shift+클릭(시체 장비 · 시체 격자): 줍기와 같은 순서로 내 몸에 (Gear.stow — 무기 칸 → 주머니 → 리그 → 가방 → 단축키), 다 못 넣으면 남김
 *  - 내 물건을 시체에 넣기: 들고 시체 빈 장비 칸(맞는 것만, LootSource.lootMayPlace) · 시체 격자에 놓기
 */
public class LootMenu extends GearMenu {
    private final LootSource src;                                                  // 서버만 (클라는 null)
    public final Component name;
    public final String[] labels;
    public final int[] kinds;
    private final ItemStack[] view;                                               // 클라: 받은 내용 · 서버: 마지막으로 보낸 내용
    public final int gridSlot;

    /** 서버 */
    public LootMenu(int id, Inventory inv, LootSource src) {
        super(Gear.LOOT_MENU.get(), id, inv);
        this.src = src;
        int n = src.lootSlots();
        name = src.lootName();
        labels = new String[n]; kinds = new int[n]; view = new ItemStack[n];
        int g = -1;
        for (int i = 0; i < n; i++) {
            labels[i] = src.lootLabel(i); kinds[i] = src.lootKind(i); view[i] = src.lootGet(i).copy();
            if (kinds[i] == LootSource.KIND_GRID && g < 0) g = i;
        }
        gridSlot = g;
    }

    /** 클라 (open 이 보낸 처음 내용) */
    public LootMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        super(Gear.LOOT_MENU.get(), id, inv);
        this.src = null;
        name = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
        int n = buf.readVarInt();
        labels = new String[n]; kinds = new int[n]; view = new ItemStack[n];
        int g = -1;
        for (int i = 0; i < n; i++) {
            labels[i] = buf.readUtf(); kinds[i] = buf.readVarInt(); view[i] = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            if (kinds[i] == LootSource.KIND_GRID && g < 0) g = i;
        }
        gridSlot = g;
    }

    /** 파밍창 열기 (서버) */
    public static void open(ServerPlayer p, LootSource src) {
        if (p.isSpectator() || !src.lootValid(p)) return;
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new LootMenu(id, inv, src), src.lootName()), buf -> {
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, src.lootName());
            buf.writeVarInt(src.lootSlots());
            for (int i = 0; i < src.lootSlots(); i++) {
                buf.writeUtf(src.lootLabel(i)); buf.writeVarInt(src.lootKind(i));
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, src.lootGet(i));
            }
        });
    }

    public int lootSlots() { return view.length; }
    /** 시체 장비 칸 내용 (서버 = 실제, 클라 = 받은 것) */
    public ItemStack loot(int i) { return src != null ? src.lootGet(i) : view[i]; }

    @Override public boolean stillValid(Player p) { return p.isAlive() && (src == null || src.lootValid(p)); }

    @Override
    public ItemStack gear(int which) {
        if (which == 2) return gridSlot >= 0 ? loot(gridSlot) : ItemStack.EMPTY;
        return super.gear(which);
    }

    @Override
    protected void save(int which, List<GridContents.Entry> l) {
        if (which != 2) { super.save(which, l); return; }
        if (src == null || gridSlot < 0) return;
        ItemStack ng = src.lootGet(gridSlot).copy();
        ng.set(Gear.GRID.get(), new GridContents(l));
        src.lootSet(gridSlot, ng);
    }

    /** 내 몸에 넣기 (줍기와 같은 순서) — 돌려줌: 못 넣은 것 */
    private static ItemStack toPlayer(ServerPlayer p, ItemStack s) {
        if (Gear.active(p)) return Gear.stow(p, s, false);
        p.getInventory().add(s);
        return s;
    }

    @Override
    public void gridClick(ServerPlayer p, int which, int x, int y, int hx, int hy, boolean rot, int button, boolean shift) {
        if (which == 2 && shift) {                                                  // 시체 격자 → 내 몸
            if (!(gear(2).getItem() instanceof GearItem)) return;
            List<GridContents.Entry> l = new ArrayList<>(Gear.grid(gear(2)).entries());
            for (int i = 0; i < l.size(); i++) {
                GridContents.Entry e = l.get(i);
                if (!e.covers(hx, hy)) continue;
                ItemStack rest = toPlayer(p, e.stack().copy());
                if (rest.isEmpty()) l.remove(i); else l.set(i, e.with(rest));
                save(2, l); broadcastChanges();
                return;
            }
            return;
        }
        super.gridClick(p, which, x, y, hx, hy, rot, button, shift);
    }

    /** 시체 장비 칸 누름 (서버): 집기 · 놓기(맞는 것만, 1개) · 맞바꾸기 · Shift = 내 몸으로 */
    public void lootClick(ServerPlayer p, int i, int button, boolean shift) {
        if (src == null || i < 0 || i >= view.length) return;
        ItemStack cur = src.lootGet(i), carried = getCarried();
        if (shift) {
            if (cur.isEmpty()) return;
            src.lootSet(i, toPlayer(p, cur.copy()));
        } else if (carried.isEmpty()) {
            if (cur.isEmpty()) return;
            setCarried(cur.copy());
            src.lootSet(i, ItemStack.EMPTY);
        } else if (cur.isEmpty()) {
            if (!src.lootMayPlace(i, carried)) return;
            src.lootSet(i, carried.copyWithCount(1));
            ItemStack c = carried.copy(); c.shrink(1); setCarried(c);
        } else if (carried.getCount() == 1 && src.lootMayPlace(i, carried)) {
            setCarried(cur.copy());
            src.lootSet(i, carried.copy());
        } else return;
        broadcastChanges();
    }

    /** 시체 쪽이 바뀌었으면(내가 · 다른 사람이) 클라로 보냄 */
    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (src == null || !(player instanceof ServerPlayer sp)) return;
        boolean changed = false;
        for (int i = 0; i < view.length; i++) {
            ItemStack now = src.lootGet(i);
            if (!ItemStack.matches(view[i], now)) { view[i] = now.copy(); changed = true; }
        }
        if (changed) PacketDistributor.sendToPlayer(sp, new Sync(containerId, List.of(view)));
    }

    /** 클라 → 서버: 시체 장비 칸 누름 */
    public record Click(int slot, int button, boolean shift) implements CustomPacketPayload {
        public static final Type<Click> TYPE = new Type<>(EncroachMod.id("gear_loot_click"));
        public static final StreamCodec<ByteBuf, Click> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Click::slot, ByteBufCodecs.VAR_INT, Click::button, ByteBufCodecs.BOOL, Click::shift, Click::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Click m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer p && p.containerMenu instanceof LootMenu lm) lm.lootClick(p, m.slot(), m.button(), m.shift());
            });
        }
    }

    /** 서버 → 클라: 시체 장비 칸 내용 (캐리어 격자 내용 포함) */
    public record Sync(int containerId, List<ItemStack> stacks) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(EncroachMod.id("gear_loot_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sync::containerId, ItemStack.OPTIONAL_LIST_STREAM_CODEC, Sync::stacks, Sync::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Sync m, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof LootMenu lm && lm.containerId == m.containerId())
                    for (int i = 0; i < lm.view.length && i < m.stacks().size(); i++) lm.view[i] = m.stacks().get(i);
            });
        }
    }
}

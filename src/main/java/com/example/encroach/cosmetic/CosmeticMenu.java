package com.example.encroach.cosmetic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** 치장 창 (12/7). 칸 번호: 0-26 인벤토리 · 27-35 단축바 · 36-39 치장(머리 · 얼굴 · 몸 · 의상) */
public class CosmeticMenu extends AbstractContainerMenu {
    public static final int W = 176, H = 190, INV_Y = 108, HOT_Y = 166, SLOT_X = 8, SLOT_Y = 12, SLOT_GAP = 22, FIRST = 36;
    public final Player player;

    public CosmeticMenu(int id, Inventory inv) {
        super(Cosmetics.MENU.get(), id);
        this.player = inv.player;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, INV_Y + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, HOT_Y));
        var h = Cosmetics.slots(player);
        for (Cosmetics.Slot s : Cosmetics.Slot.values()) addSlot(new CSlot(h, s, SLOT_X, SLOT_Y + s.ordinal() * SLOT_GAP));
    }

    public static final class CSlot extends SlotItemHandler {
        public final Cosmetics.Slot kind;
        CSlot(net.neoforged.neoforge.items.IItemHandler h, Cosmetics.Slot kind, int x, int y) { super(h, kind.ordinal(), x, y); this.kind = kind; }
        @Override public boolean mayPlace(ItemStack s) { return s.getItem() instanceof CosmeticItem c && c.slot == kind; }
        @Override public int getMaxStackSize() { return 1; }
    }

    @Override
    public ItemStack quickMoveStack(Player p, int idx) {
        Slot sl = slots.get(idx);
        if (!sl.hasItem()) return ItemStack.EMPTY;
        ItemStack st = sl.getItem(), copy = st.copy();
        if (idx >= FIRST) {
            if (!moveItemStackTo(st, 0, FIRST, true)) return ItemStack.EMPTY;
        } else if (st.getItem() instanceof CosmeticItem c) {
            int t = FIRST + c.slot.ordinal();
            if (!moveItemStackTo(st, t, t + 1, false)) return ItemStack.EMPTY;
        } else if (idx < 27) {
            if (!moveItemStackTo(st, 27, 36, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(st, 0, 27, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) sl.setByPlayer(ItemStack.EMPTY); else sl.setChanged();
        return copy;
    }

    @Override public boolean stillValid(Player p) { return p.isAlive(); }

    @Override
    public void removed(Player p) {
        super.removed(p);
        if (p instanceof ServerPlayer sp) Cosmetics.sync(sp, true);
    }
}

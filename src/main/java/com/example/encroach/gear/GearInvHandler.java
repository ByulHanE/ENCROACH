package com.example.encroach.gear;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.PlayerInvWrapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 플레이어 아이템 능력 (요구 #255): 바닐라 인벤토리(PlayerInvWrapper 그대로, 앞쪽 번호) 뒤에 조끼 · 배낭 격자 아이템을 칸처럼 붙임.
 * TaCZ 는 재장전할 때 이 능력으로 탄약을 세고 빼므로 조끼 · 배낭 속 탄약도 쓰임.
 * 이 객체를 받은 동안 번호가 바뀌지 않도록 격자 목록을 복사해 두고(다 쓴 칸은 빈 칸으로 남김), 뺄 때마다 장비 아이템에 다시 씀.
 * 넣기는 같은 아이템 묶음에 합치기만 (새 자리 차지는 화면에서).
 * 2026-12-20: 바닐라 뒤 · 격자 앞에 주머니 6칸을 붙임 (주머니 속 탄약으로도 재장전).
 */
public final class GearInvHandler implements IItemHandler {
    private final Player player;
    private final PlayerInvWrapper vanilla;
    private final ItemStackHandler pockets;
    private final int pocketStart;
    private final List<GridContents.Entry>[] lists;
    private final int[] start;
    private final int total;

    @SuppressWarnings("unchecked")
    public GearInvHandler(Player player) {
        this.player = player;
        this.vanilla = new PlayerInvWrapper(player.getInventory());
        this.pockets = Gear.pockets(player);
        this.pocketStart = vanilla.getSlots();
        ItemStackHandler h = Gear.slots(player);
        lists = new List[h.getSlots()];
        start = new int[h.getSlots()];
        int n = pocketStart + pockets.getSlots();
        for (int g = 0; g < h.getSlots(); g++) {
            ItemStack gear = h.getStackInSlot(g);
            lists[g] = gear.getItem() instanceof GearItem ? new ArrayList<>(Gear.grid(gear).entries()) : new ArrayList<>();
            start[g] = n;
            n += lists[g].size();
        }
        total = n;
    }

    private int gearOf(int slot) { for (int g = lists.length - 1; g >= 0; g--) if (slot >= start[g]) return g; return -1; }

    @Override public int getSlots() { return total; }

    private boolean isPocket(int slot) { return slot >= pocketStart && slot < pocketStart + pockets.getSlots(); }

    @Override public ItemStack getStackInSlot(int slot) {
        if (slot < vanilla.getSlots()) return vanilla.getStackInSlot(slot);
        if (isPocket(slot)) return pockets.getStackInSlot(slot - pocketStart);
        int g = gearOf(slot);
        return lists[g].get(slot - start[g]).stack();
    }

    @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < vanilla.getSlots()) return vanilla.insertItem(slot, stack, simulate);
        if (isPocket(slot)) return pockets.insertItem(slot - pocketStart, stack, simulate);
        if (stack.isEmpty() || !GridOps.allowed(stack)) return stack;
        int g = gearOf(slot), i = slot - start[g];
        GridContents.Entry e = lists[g].get(i);
        ItemStack in = e.stack();
        if (in.isEmpty() || !ItemStack.isSameItemSameComponents(in, stack)) return stack;
        int n = Math.min(in.getMaxStackSize() - in.getCount(), stack.getCount());
        if (n <= 0) return stack;
        if (!simulate) { ItemStack m = in.copy(); m.grow(n); lists[g].set(i, e.with(m)); write(g); }
        return stack.copyWithCount(stack.getCount() - n);
    }

    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < vanilla.getSlots()) return vanilla.extractItem(slot, amount, simulate);
        if (isPocket(slot)) return pockets.extractItem(slot - pocketStart, amount, simulate);
        int g = gearOf(slot), i = slot - start[g];
        GridContents.Entry e = lists[g].get(i);
        ItemStack in = e.stack();
        if (in.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        int n = Math.min(amount, in.getCount());
        ItemStack out = in.copyWithCount(n);
        if (!simulate) { ItemStack left = in.copy(); left.shrink(n); lists[g].set(i, e.with(left)); write(g); }
        return out;
    }

    @Override public int getSlotLimit(int slot) { return slot < vanilla.getSlots() ? vanilla.getSlotLimit(slot) : isPocket(slot) ? pockets.getSlotLimit(slot - pocketStart) : 99; }
    @Override public boolean isItemValid(int slot, ItemStack stack) {
        if (slot < vanilla.getSlots()) return vanilla.isItemValid(slot, stack);
        if (isPocket(slot)) return pockets.isItemValid(slot - pocketStart, stack);
        return GridOps.allowed(stack);
    }

    /** 고친 격자를 장비 아이템에 씀 (빈 칸은 빼고) */
    private void write(int g) {
        if (player.level().isClientSide) return;
        ItemStackHandler h = Gear.slots(player);
        ItemStack gear = h.getStackInSlot(g);
        if (!(gear.getItem() instanceof GearItem)) return;
        List<GridContents.Entry> keep = new ArrayList<>();
        for (GridContents.Entry e : lists[g]) if (!e.stack().isEmpty()) keep.add(e);
        ItemStack ng = gear.copy();
        ng.set(Gear.GRID.get(), new GridContents(keep));
        h.setStackInSlot(g, ng);
    }
}

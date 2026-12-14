package com.example.encroach.caravan;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 짐수레 속: 상인이 죽으면 재고의 일부(기본 30%)가 들어감 */
public class CartBE extends RandomizableContainerBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    boolean vanishing;
    public CartBE(BlockPos p, BlockState s) { super(Caravan.CART_BE.get(), p, s); }
    /** 빈 칸에 넣음 (넘치면 버림) */
    public void put(ItemStack s) {
        for (int i = 0; i < items.size() && !s.isEmpty(); i++) if (items.get(i).isEmpty()) { items.set(i, s.copy()); s = ItemStack.EMPTY; }
        setChanged();
    }
    @Override protected Component getDefaultName() { return Component.translatable("container.encroach.caravan_cart"); }
    @Override protected NonNullList<ItemStack> getItems() { return items; }
    @Override protected void setItems(NonNullList<ItemStack> l) { items = l; }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return ChestMenu.threeRows(id, inv, this); }
    @Override public int getContainerSize() { return 27; }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(t)) net.minecraft.world.ContainerHelper.loadAllItems(t, items, r);
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.saveAdditional(t, r);
        if (!trySaveLootTable(t)) net.minecraft.world.ContainerHelper.saveAllItems(t, items, r);
    }
}

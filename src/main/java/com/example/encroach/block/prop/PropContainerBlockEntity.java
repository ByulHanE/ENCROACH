package com.example.encroach.block.prop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 소품 보관함(냉장고·서류 캐비닛·공구함·의약품 보관함·생물 폐기물 통) — 상자처럼 전리품 표를 가질 수 있음 */
public class PropContainerBlockEntity extends RandomizableContainerBlockEntity {
    private NonNullList<ItemStack> items;

    public PropContainerBlockEntity(BlockPos pos, BlockState state) {
        super(Props.CONTAINER_BE.get(), pos, state);
        this.items = NonNullList.withSize(slots(state), ItemStack.EMPTY);
    }

    static int slots(BlockState s) { return s.getBlock() instanceof Storage st ? st.slots() : 27; }
    int rows() { return Math.max(1, getContainerSize() / 9); }

    @Override public int getContainerSize() { return items.size(); }
    @Override protected NonNullList<ItemStack> getItems() { return items; }
    @Override protected void setItems(NonNullList<ItemStack> list) { this.items = list; }
    @Override protected Component getDefaultName() { return Component.translatable(getBlockState().getBlock().getDescriptionId()); }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        MenuType<?> type = switch (rows()) { case 1 -> MenuType.GENERIC_9x1; case 2 -> MenuType.GENERIC_9x2; default -> MenuType.GENERIC_9x3; };
        return new ChestMenu(type, id, inv, this, rows());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) ContainerHelper.loadAllItems(tag, this.items, reg);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        if (!this.trySaveLootTable(tag)) ContainerHelper.saveAllItems(tag, this.items, reg);
    }

    /** 보관함 블록이 칸 수를 알려 줌 */
    public interface Storage { int slots(); }
}

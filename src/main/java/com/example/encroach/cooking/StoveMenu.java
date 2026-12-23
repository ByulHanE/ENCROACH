package com.example.encroach.cooking;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** 가스버너 화면의 칸 (배치는 client.gui.StoveScreen 과 맞춤) */
public class StoveMenu extends AbstractContainerMenu {
    public static final int W = 196, H = 206;
    /** 칸 자리 (화면 왼쪽 위 기준): 조리도구, 가스, 재료 6, 그릇, 완성 */
    public static final int[][] POS = {{20, 30}, {20, 72}, {62, 26}, {80, 26}, {98, 26}, {62, 44}, {80, 44}, {98, 44}, {80, 78}, {160, 44}};
    public static final int INV_Y = 124;

    public final Container stove;
    public final ContainerData data;
    public final BlockPos pos;
    private final CampStoveBlockEntity be;

    /** 클라이언트 */
    public StoveMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, new SimpleContainer(CampStoveBlockEntity.SIZE), new SimpleContainerData(5), buf.readBlockPos());
    }

    public StoveMenu(int id, Inventory inv, Container c, ContainerData d, BlockPos pos) {
        super(Cooking.STOVE_MENU.get(), id);
        this.stove = c; this.data = d; this.pos = pos;
        this.be = c instanceof CampStoveBlockEntity b ? b : null;
        checkContainerSize(c, CampStoveBlockEntity.SIZE);
        for (int i = 0; i < CampStoveBlockEntity.SIZE; i++) {
            final int slot = i;
            addSlot(new Slot(c, i, POS[i][0], POS[i][1]) {
                @Override public boolean mayPlace(ItemStack s) {
                    return switch (slot) {
                        case CampStoveBlockEntity.TOOL -> Cooking.isCookware(s);
                        case CampStoveBlockEntity.GAS -> s.getItem() instanceof ButaneItem;
                        case CampStoveBlockEntity.BOWL -> s.is(Items.BOWL);
                        case CampStoveBlockEntity.OUT -> false;
                        default -> true;
                    };
                }
                @Override public int getMaxStackSize() { return slot == CampStoveBlockEntity.TOOL || slot == CampStoveBlockEntity.GAS ? 1 : super.getMaxStackSize(); }
                @Override public boolean mayPickup(Player p) { return !(slot == CampStoveBlockEntity.TOOL && lit()); }   // 불 위의 조리도구는 못 뺌
            });
        }
        for (int r = 0; r < 3; r++) for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col + r * 9 + 9, 18 + col * 18, INV_Y + r * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 18 + col * 18, INV_Y + 58));
        addDataSlots(d);
    }

    public boolean lit() { return data.get(2) != 0; }
    public int progress() { return data.get(0); }
    public int total() { return data.get(1); }
    public int gas() { return data.get(3); }
    public int gasMax() { return Math.max(1, data.get(4)); }

    public List<ItemStack> ingredients() {
        List<ItemStack> l = new ArrayList<>();
        for (int i = CampStoveBlockEntity.ING0; i < CampStoveBlockEntity.ING0 + CampStoveBlockEntity.ING_N; i++) l.add(stove.getItem(i));
        return l;
    }

    /** 버튼 0 = 점화/불 끄기 */
    @Override
    public boolean clickMenuButton(Player p, int id) {
        if (id == 0 && be != null) { be.toggle(p); return true; }
        return false;
    }

    @Override
    public boolean stillValid(Player p) { return be == null || Container.stillValidBlockEntity(be, p); }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot s = slots.get(index);
        if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), copy = st.copy();
        int n = CampStoveBlockEntity.SIZE, end = slots.size();
        if (index < n) {
            if (!moveItemStackTo(st, n, end, true)) return ItemStack.EMPTY;
        } else {
            boolean ok;
            if (Cooking.isCookware(st)) ok = moveItemStackTo(st, CampStoveBlockEntity.TOOL, CampStoveBlockEntity.TOOL + 1, false);
            else if (st.getItem() instanceof ButaneItem) ok = moveItemStackTo(st, CampStoveBlockEntity.GAS, CampStoveBlockEntity.GAS + 1, false);
            else if (st.is(Items.BOWL)) ok = moveItemStackTo(st, CampStoveBlockEntity.BOWL, CampStoveBlockEntity.BOWL + 1, false);
            else ok = moveItemStackTo(st, CampStoveBlockEntity.ING0, CampStoveBlockEntity.ING0 + CampStoveBlockEntity.ING_N, false);
            if (!ok) return ItemStack.EMPTY;
        }
        if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
        if (st.getCount() == copy.getCount()) return ItemStack.EMPTY;
        s.onTake(p, st);
        return copy;
    }
}

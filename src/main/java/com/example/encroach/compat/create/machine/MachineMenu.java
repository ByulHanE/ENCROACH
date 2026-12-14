package com.example.encroach.compat.create.machine;

import com.example.encroach.compat.create.machine.Machines.Kind;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 기계 창 (12/8) — 칸 자리는 종류마다 다름 (layout). 진행 · 유체 · RPM 은 ContainerData 로 받음.
 */
public class MachineMenu extends AbstractContainerMenu {
    public final MachineBE be;
    public final Kind kind;
    public final ContainerData data;
    public final int machineSlots;
    /** 냉장고 칸: 0 = 전부(다른 기계), 1 = 냉동실, 2 = 냉장실 */
    public final int room;

    public MachineMenu(int id, Inventory pi, MachineBE be, ContainerData data) { this(id, pi, be, data, 0); }
    public MachineMenu(int id, Inventory pi, MachineBE be, ContainerData data, int room) {
        super(Machines.MENU.get(), id);
        this.be = be; this.kind = be.kind; this.data = data; this.room = kind == Kind.REFRIGERATOR ? Math.max(1, room) : 0;
        int n = kind.slots();
        int[][] xy = layout(kind);
        int from = this.room == 2 ? MachineBE.ROOM : 0, to = this.room == 1 ? MachineBE.ROOM : n;
        for (int i = from; i < to; i++) {
            final int idx = i;
            boolean out = be.isOut(i);
            addSlot(new SlotItemHandler(be.inv, i, xy[i][0], xy[i][1]) {
                @Override public boolean mayPlace(ItemStack s) { return !out && be.inv.isItemValid(idx, s); }
            });
        }
        machineSlots = to - from;
        int iy = invY(kind);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(pi, c + r * 9 + 9, 8 + c * 18, iy + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(pi, c, 8 + c * 18, iy + 58));
        addDataSlots(data);
    }
    static MachineMenu client(int id, Inventory pi, RegistryFriendlyByteBuf buf) {
        var be = (MachineBE) pi.player.level().getBlockEntity(buf.readBlockPos());
        int room = buf.readableBytes() > 0 ? buf.readByte() : 0;
        return new MachineMenu(id, pi, be, new SimpleContainerData(9), room);
    }

    /** 소지품 칸 위치 (큰 냉장고는 아래로) */
    public static int invY(Kind k) { return k.store > 9 && k != Kind.REFRIGERATOR ? 120 : 84; }

    /** 칸 자리 (창 왼쪽 위 기준 px) */
    public static int[][] layout(Kind k) {
        int n = k.slots();
        int[][] r = new int[n][2];
        if (k.store > 0) {
            if (k == Kind.REFRIGERATOR) {                                              // 냉동실 · 냉장실 각 18칸 (2줄) — 열린 문의 칸만 씀
                for (int i = 0; i < k.store; i++) { int j = i % MachineBE.ROOM; r[i][0] = 8 + (j % 9) * 18; r[i][1] = 32 + (j / 9) * 18; }
                return r;
            }
            if (k.store == 9) for (int i = 0; i < 9; i++) { r[i][0] = 62 + (i % 3) * 18; r[i][1] = 19 + (i / 3) * 18; }
            else for (int i = 0; i < k.store; i++) { r[i][0] = 8 + (i % 9) * 18; r[i][1] = 30 + (i / 9) * 18; }
            return r;
        }
        int inX = k.fluid > 0 ? 50 : 44;
        if (k.ins == 1) { r[0][0] = inX; r[0][1] = 35; }
        else if (k.ins > 2) for (int i = 0; i < k.ins; i++) { r[i][0] = (k.fluid > 0 ? 40 : 30) + (i % 2) * 18; r[i][1] = 17 + (i / 2) * 18; }   // 조리솥: 2열
        else for (int i = 0; i < k.ins; i++) { r[i][0] = inX; r[i][1] = 26 + i * 20; }
        for (int i = 0; i < k.outs; i++) {
            int o = k.ins + i;
            if (k.outs == 1) { r[o][0] = 116; r[o][1] = 35; }
            else if (k.outs == 2) { r[o][0] = 116 + i * 18; r[o][1] = 35; }
            else { r[o][0] = 116 + (i % 2) * 18; r[o][1] = 26 + (i / 2) * 18; }
        }
        return r;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i);
        if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), copy = st.copy();
        if (i < machineSlots) { if (!moveItemStackTo(st, machineSlots, slots.size(), true)) return ItemStack.EMPTY; }
        else if (machineSlots == 0 || !moveItemStackTo(st, 0, machineSlots, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
        return copy;
    }
    @Override public boolean stillValid(Player p) { return be != null && !be.isRemoved() && p.distanceToSqr(be.getBlockPos().getCenter()) < 64; }
}

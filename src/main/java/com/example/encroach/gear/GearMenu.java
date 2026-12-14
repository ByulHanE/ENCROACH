package com.example.encroach.gear;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 장비 화면 (요구 #255). 칸 번호: 0-26 인벤토리 · 27-35 단축바 · 36-39 갑옷(머리→발) · 40 왼손 · 41 조끼 · 42 배낭.
 * 격자 칸은 메뉴 칸이 아니라 패킷(GearPayloads.Grid)으로 처리 — 들고 있는 아이템(carried)은 바닐라 메뉴 것 그대로 써서 바닐라 칸 ↔ 격자 끌어 옮기기가 자연스러움.
 */
public class GearMenu extends AbstractContainerMenu {
    public static final int W = 300, H = 236, CELL = 18;
    public static final int GRID_X = 184, VEST_Y = 16, PACK_Y = 86;
    public static final int INV_Y = 94, HOT_Y = 152;
    public static final int SLOT_VEST = 41, SLOT_PACK = 42;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation[] ARMOR_ICON = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

    public final Player player;

    public GearMenu(int id, Inventory inv) {
        super(Gear.MENU.get(), id);
        this.player = inv.player;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, INV_Y + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, HOT_Y));
        for (int i = 0; i < 4; i++) addSlot(new Armor(inv, player, ARMOR[i], 39 - i, 8, 8 + i * 18, ARMOR_ICON[i]));
        addSlot(new Slot(inv, 40, 77, 62) {
            @Override public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() { return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD); }
        });
        var h = Gear.slots(player);
        addSlot(new GearSlot(h, Gear.VEST, 98, 18, GearItem.Kind.VEST));
        addSlot(new GearSlot(h, Gear.BACKPACK, 98, 52, GearItem.Kind.BACKPACK));
    }

    /** 갑옷 칸 (바닐라 ArmorSlot 은 패키지 전용이라 같은 동작으로) */
    static final class Armor extends Slot {
        final LivingEntity owner; final EquipmentSlot eq; final ResourceLocation icon;
        Armor(Container c, LivingEntity owner, EquipmentSlot eq, int idx, int x, int y, ResourceLocation icon) { super(c, idx, x, y); this.owner = owner; this.eq = eq; this.icon = icon; }
        @Override public void setByPlayer(ItemStack n, ItemStack old) { owner.onEquipItem(eq, old, n); super.setByPlayer(n, old); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean mayPlace(ItemStack s) { return s.canEquip(eq, owner); }
        @Override public boolean mayPickup(Player p) {
            ItemStack s = getItem();
            return (s.isEmpty() || p.isCreative() || !EnchantmentHelper.has(s, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(p);
        }
        @Override public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() { return Pair.of(InventoryMenu.BLOCK_ATLAS, icon); }
    }

    /** 장비 칸: 맞는 종류의 조끼 · 배낭만 */
    static final class GearSlot extends SlotItemHandler {
        final GearItem.Kind kind;
        GearSlot(net.neoforged.neoforge.items.IItemHandler h, int i, int x, int y, GearItem.Kind kind) { super(h, i, x, y); this.kind = kind; }
        @Override public boolean mayPlace(ItemStack s) { return s.getItem() instanceof GearItem g && g.kind == kind; }
        @Override public int getMaxStackSize() { return 1; }
    }

    @Override public boolean stillValid(Player p) { return p.isAlive(); }

    public ItemStack gear(int which) { return slots.get(which == 0 ? SLOT_VEST : SLOT_PACK).getItem(); }

    // ---------------------------------------------------------------- Shift 클릭
    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem(), before = s.copy();
        if (index <= 35) {
            if (s.getItem() instanceof GearItem g) {
                int gs = g.kind == GearItem.Kind.VEST ? SLOT_VEST : SLOT_PACK;
                if (!moveItemStackTo(s, gs, gs + 1, false)) return ItemStack.EMPTY;
            } else if (s.getItem() instanceof ArmorItem && moveItemStackTo(s, 36, 40, false)) {
                // 갑옷 칸으로
            } else {
                ItemStack rest = intoGrids(s);
                if (rest.getCount() < s.getCount()) { slot.set(rest); slot.setChanged(); return ItemStack.EMPTY; }
                if (index < 27 ? !moveItemStackTo(s, 27, 36, false) : !moveItemStackTo(s, 0, 27, false)) return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(s, 0, 36, false)) return ItemStack.EMPTY;
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (s.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, s);
        return before;
    }

    /** 조끼 → 배낭 순서로 자동으로 넣음. 돌려줌: 남은 것 */
    public ItemStack intoGrids(ItemStack s) {
        ItemStack rest = s.copy();
        for (int w = 0; w < 2 && !rest.isEmpty(); w++) {
            ItemStack gear = gear(w);
            if (!(gear.getItem() instanceof GearItem gi)) continue;
            List<GridContents.Entry> l = new ArrayList<>(Gear.grid(gear).entries());
            ItemStack r = GridOps.insert(l, gi.gw, gi.gh, rest, false);
            if (r.getCount() != rest.getCount()) save(w, l);
            rest = r;
        }
        return rest;
    }

    private void save(int which, List<GridContents.Entry> l) {
        Slot gs = slots.get(which == 0 ? SLOT_VEST : SLOT_PACK);
        ItemStack ng = gs.getItem().copy();
        ng.set(Gear.GRID.get(), new GridContents(l));
        gs.set(ng);
        gs.setChanged();
    }

    // ---------------------------------------------------------------- 격자 클릭 (서버)
    /**
     * which 0 조끼 · 1 배낭, (x, y) = 들고 있는 걸 놓을 왼쪽 위 칸, (hx, hy) = 커서가 있는 칸, rot = 눕혀 놓기, button 0 왼쪽 · 1 오른쪽, shift = 빠른 이동.
     */
    public void gridClick(ServerPlayer p, int which, int x, int y, int hx, int hy, boolean rot, int button, boolean shift) {
        ItemStack gear = gear(which);
        if (!(gear.getItem() instanceof GearItem gi)) return;
        List<GridContents.Entry> l = new ArrayList<>(Gear.grid(gear).entries());
        int hit = -1;
        for (int i = 0; i < l.size(); i++) if (l.get(i).covers(hx, hy)) { hit = i; break; }
        ItemStack carried = getCarried();

        if (shift) {                                                         // 격자 → 인벤토리(못 넣은 만큼 남김)
            if (hit < 0) return;
            GridContents.Entry e = l.get(hit);
            ItemStack s = e.stack().copy();
            moveItemStackTo(s, 0, 36, true);
            if (s.isEmpty()) l.remove(hit); else l.set(hit, e.with(s));
            save(which, l); broadcastChanges();
            return;
        }
        if (carried.isEmpty()) {                                             // 집기 (오른쪽 = 절반)
            if (hit < 0) return;
            GridContents.Entry e = l.get(hit);
            ItemStack s = e.stack();
            if (button == 1 && s.getCount() > 1) {
                int half = (s.getCount() + 1) / 2;
                setCarried(s.copyWithCount(half));
                l.set(hit, e.with(s.copyWithCount(s.getCount() - half)));
            } else { setCarried(s.copy()); l.remove(hit); }
            save(which, l); broadcastChanges();
            return;
        }
        if (!GridOps.allowed(carried)) return;
        int[] sz = ItemSize.of(carried);
        int w = rot ? sz[1] : sz[0], h = rot ? sz[0] : sz[1];
        int n = button == 1 ? 1 : carried.getCount();
        if (hit >= 0 && ItemStack.isSameItemSameComponents(l.get(hit).stack(), carried)) {   // 같은 묶음에 합치기
            GridContents.Entry e = l.get(hit);
            int room = e.stack().getMaxStackSize() - e.stack().getCount(), k = Math.min(room, n);
            if (k > 0) {
                ItemStack m = e.stack().copy(); m.grow(k); l.set(hit, e.with(m));
                ItemStack c = carried.copy(); c.shrink(k); setCarried(c);
                save(which, l); broadcastChanges();
            }
            return;
        }
        if (GridOps.fits(l, gi.gw, gi.gh, x, y, w, h, -1)) {                // 빈 자리에 놓기
            l.add(new GridContents.Entry(x, y, rot, carried.copyWithCount(n)));
            ItemStack c = carried.copy(); c.shrink(n); setCarried(c);
            save(which, l); broadcastChanges();
            return;
        }
        int over = -1, cnt = 0;                                              // 한 개와만 겹치면 맞바꾸기
        for (int i = 0; i < l.size(); i++) {
            GridContents.Entry e = l.get(i);
            if (x < e.x() + e.w() && e.x() < x + w && y < e.y() + e.h() && e.y() < y + h) { over = i; cnt++; }
        }
        if (cnt == 1 && button == 0 && GridOps.fits(l, gi.gw, gi.gh, x, y, w, h, over)) {
            ItemStack out = l.get(over).stack().copy();
            l.set(over, new GridContents.Entry(x, y, rot, carried.copy()));
            setCarried(out);
            save(which, l); broadcastChanges();
        }
    }
}

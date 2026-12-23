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
 * 2026-12-20 개편 (택기어 담당, 목표 화면 = 타르코프식 장비 화면):
 *  - 칸 번호는 그대로 (택기어 · 다른 코드가 번호를 씀) + 43-48 주머니 6칸. 택기어가 그 뒤 49 헤드셋 · 50 의류를 붙임.
 *  - 0-26 바닐라 소지품: 화면에 안 보이고 못 씀 (InvHidden) — 들어온 것은 Gear.tidy 가 옮김
 *  - 27-30 단축바 1-4 = 무기 칸 (WeaponSlot: 1 · 2 주무기 · 3 보조 · 4 근접), 31-35 단축바 5-9 = 단축키 칸
 *  - 자리(아래 상수)는 화면 왼쪽 위 기준 GUI 픽셀. 큰 상자 칸(무기 · 헬멧 · 방탄복 · 헤드셋 · 리그 · 가방)은 상자 가운데에 칸을 두고
 *    화면(GearScreen)이 상자 전체를 누르는 자리 · 크게 그리기로 다룸.
 */
public class GearMenu extends AbstractContainerMenu {
    // 2026-12-20 2판: 사용자가 보낸 목표 화면(게임 안 스크린샷)의 크기 · 배치를 GUI 픽셀로 옮김 (단축바 칸 간격 20 을 기준으로 잼)
    public static final int W = 276, H = 208, CELL = 19, CELL_H = 18;          // 격자 칸 간격 가로 · 세로
    // ---- 왼쪽 판 상자 {x, y, w, h}
    public static final int[] BOX_EAR = {4, 14, 14, 22}, BOX_MASK = {19, 14, 14, 22}, BOX_HEAD = {4, 39, 29, 24}, BOX_CHEST = {4, 66, 29, 34};
    // [헤드셋] · [마스크] (2026-12-20 택기어 담당, 사용자 "헬멧칸과 별도로 마스크 창 제작" · 위치 "헤드셋 옆"): 원래 [헤드셋] 상자 자리를 둘로 나눔
    public static final int[] BOX_MODEL = {37, 15, 70, 59};
    public static final int[] BOX_SIDEARM = {37, 77, 33, 23}, BOX_MELEE = {73, 77, 34, 23};
    public static final int[] BOX_PRIM1 = {3, 104, 104, 36}, BOX_PRIM2 = {3, 143, 104, 36};
    /** 모델 상자 오른쪽 끝 작은 칸 (다리 · 발 · 왼손 · 의류) 왼쪽 위 · 크기 12 */
    public static final int SMALL_X = 94, SMALL_Y = 23, SMALL_GAP = 13, SMALL = 12;
    // ---- 가운데 판 (수납 · 주머니 · 가방) — 화면이 리그 격자 높이에 맞춰 아래 것을 내려 그리고, 휠로 판 전체를 올리고 내림
    public static final int MID_X = 115, MID_W = 159, PANEL_H = 187;
    public static final int[] BOX_RIG = {117, 19, 32, 33};
    /** 격자 */
    public static final int GRID_X = 152, VEST_Y = 19, PACK_ROWS = 5;
    /** 기본 자리 (리그 격자 2줄일 때) — 실제로 그리는 자리는 GearScreen 이 리그 높이만큼 내림 */
    public static final int RIG_BOTTOM = VEST_Y + 2 * CELL_H, POCKET_X = 117, POCKET_Y = RIG_BOTTOM + 9, POCKET_STEP = 19;
    public static final int PACK_Y = POCKET_Y + 2 * POCKET_STEP + 9;
    public static final int[] BOX_PACK = {117, PACK_Y, 32, 33};
    /** 단축키 줄 (단축바 5-9) */
    public static final int QUICK_X = 4, QUICK_Y = 190, QUICK_STEP = 20;
    public static final int SLOT_VEST = 41, SLOT_PACK = 42, SLOT_POCKET = 43;
    /** 이 메뉴가 만드는 칸 수 (택기어는 이 뒤에 붙임) */
    public static final int SLOTS = 49;
    /** 지난 판과 맞추려고 남김 (택기어 이전 코드) */
    public static final int INV_Y = 94, HOT_Y = 152;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation[] ARMOR_ICON = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

    public final Player player;

    /** 상자 가운데 칸 자리 */
    private static int cx(int[] b) { return b[0] + b[2] / 2 - 8; }
    private static int cy(int[] b) { return b[1] + b[3] / 2 - 8; }

    public GearMenu(int id, Inventory inv) { this(Gear.MENU.get(), id, inv); }

    /** 다른 메뉴 종류로 같은 장비 화면을 엶 (파밍창 LootMenu, 2026-12-20) — 칸 번호 · 자리는 똑같음 */
    protected GearMenu(net.minecraft.world.inventory.MenuType<?> type, int id, Inventory inv) {
        super(type, id);
        this.player = inv.player;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new InvHidden(inv, c + r * 9 + 9));
        int[][] weapon = {BOX_PRIM1, BOX_PRIM2, BOX_SIDEARM, BOX_MELEE};
        for (int c = 0; c < 4; c++) addSlot(new WeaponSlot(inv, c, cx(weapon[c]), cy(weapon[c])));
        for (int c = 4; c < 9; c++) addSlot(new Slot(inv, c, QUICK_X + (c - 4) * QUICK_STEP, QUICK_Y));
        int[][] armorPos = {{cx(BOX_HEAD), cy(BOX_HEAD)}, {cx(BOX_CHEST), cy(BOX_CHEST)}, {SMALL_X, SMALL_Y}, {SMALL_X, SMALL_Y + SMALL_GAP}};   // 작은 칸은 화면이 12×12 로 다룸
        for (int i = 0; i < 4; i++) addSlot(new Armor(inv, player, ARMOR[i], 39 - i, armorPos[i][0], armorPos[i][1], ARMOR_ICON[i]));
        addSlot(new Slot(inv, 40, SMALL_X, SMALL_Y + SMALL_GAP * 2) {
            @Override public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() { return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD); }
        });
        var h = Gear.slots(player);
        addSlot(new GearSlot(h, Gear.VEST, cx(BOX_RIG), cy(BOX_RIG), GearItem.Kind.VEST));
        addSlot(new GearSlot(h, Gear.BACKPACK, cx(BOX_PACK), cy(BOX_PACK), GearItem.Kind.BACKPACK));
        var pk = Gear.pockets(player);
        for (int i = 0; i < Gear.POCKETS_N; i++) {
            int px = i < 4 ? POCKET_X + i * POCKET_STEP : POCKET_X + (i - 3) * POCKET_STEP;
            int py = i < 4 ? POCKET_Y : POCKET_Y + POCKET_STEP;
            addSlot(new SlotItemHandler(pk, i, px, py));
        }
    }

    /** 바닐라 소지품 27칸: 안 보이고 못 씀 (번호만 유지) */
    static final class InvHidden extends Slot {
        InvHidden(Container c, int idx) { super(c, idx, -2000, -2000); }
        @Override public boolean isActive() { return false; }
        @Override public boolean mayPlace(ItemStack s) { return false; }
    }

    /** 무기 칸 (단축바 1-4): 맞는 무기만 */
    public static final class WeaponSlot extends Slot {
        public final WeaponKind kind;
        WeaponSlot(Container c, int hotbar, int x, int y) { super(c, hotbar, x, y); this.kind = WeaponKind.ofHotbar(hotbar); }
        @Override public boolean mayPlace(ItemStack s) { return WeaponKind.of(s) == kind; }
        @Override public boolean isHighlightable() { return false; }                              // 상자 전체를 화면이 밝힘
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
    /**
     * 2026-12-20: 단축키 · 주머니에서 → 맞는 장비 칸(조끼 · 배낭 · 갑옷 · 무기) → 리그 · 가방 → 주머니 → 단축키.
     * 무기 칸 · 장비 칸에서 → 리그 · 가방 → 주머니 → 단축키 (벗기 · 내려놓기).
     */
    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.isActive()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem(), before = s.copy();
        boolean storage = (index >= 31 && index <= 35) || (index >= SLOT_POCKET && index < SLOT_POCKET + Gear.POCKETS_N);
        boolean moved = false;
        if (storage) {
            if (s.getItem() instanceof GearItem g) {
                int gs = g.kind == GearItem.Kind.VEST ? SLOT_VEST : SLOT_PACK;
                moved = moveItemStackTo(s, gs, gs + 1, false);
            } else if (s.getItem() instanceof ArmorItem) {
                moved = moveItemStackTo(s, 36, 40, false);
            } else if (WeaponKind.of(s) != null) {
                moved = moveItemStackTo(s, 27, 31, false);
            }
        }
        if (!moved && !s.isEmpty()) {
            ItemStack rest = intoGrids(s);
            if (rest.getCount() < s.getCount()) { s = rest; slot.set(rest); moved = true; }
            if (!s.isEmpty() && !(index >= SLOT_POCKET && index < SLOT_POCKET + Gear.POCKETS_N))
                moved |= moveItemStackTo(s, SLOT_POCKET, SLOT_POCKET + Gear.POCKETS_N, false);
            if (!s.isEmpty() && !(index >= 31 && index <= 35))
                moved |= moveItemStackTo(s, 31, 36, false);
        }
        if (!moved) return ItemStack.EMPTY;
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (s.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, s);
        return before;
    }

    /** 격자에서 꺼낸 것을 몸으로: 무기 칸(맞는 무기) → 주머니 → 단축키 — s 를 줄임 */
    private void toBody(ItemStack s) {
        if (WeaponKind.of(s) != null) moveItemStackTo(s, 27, 31, false);
        if (!s.isEmpty()) moveItemStackTo(s, SLOT_POCKET, SLOT_POCKET + Gear.POCKETS_N, false);
        if (!s.isEmpty()) moveItemStackTo(s, 31, 36, false);
    }

    /** 조끼 → 배낭 순서로 자동으로 넣음. 돌려줌: 남은 것 */
    public ItemStack intoGrids(ItemStack s) {
        ItemStack rest = s.copy();
        for (int w = 0; w < 2 && !rest.isEmpty(); w++) {
            ItemStack gear = gear(w);
            if (!(gear.getItem() instanceof GearItem gi)) continue;
            List<GridContents.Entry> l = new ArrayList<>(Gear.grid(gear).entries());
            ItemStack r = GridOps.insert(l, gi, rest, false);
            if (r.getCount() != rest.getCount()) save(w, l);
            rest = r;
        }
        return rest;
    }

    protected void save(int which, List<GridContents.Entry> l) {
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
            toBody(s);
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
        if (GridOps.fits(gi, l, x, y, w, h, -1)) {                // 빈 자리에 놓기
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
        if (cnt == 1 && button == 0 && GridOps.fits(gi, l, x, y, w, h, over)) {
            ItemStack out = l.get(over).stack().copy();
            l.set(over, new GridContents.Entry(x, y, rot, carried.copy()));
            setCarried(out);
            save(which, l); broadcastChanges();
        }
    }
}

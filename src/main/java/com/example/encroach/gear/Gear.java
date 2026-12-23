package com.example.encroach.gear;

import com.example.encroach.EncroachMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * 타르코프식 격자 인벤토리 (요구 #255) — 섞는 방식: 바닐라 인벤토리(36칸 · 갑옷 · 왼손)는 그대로 두고,
 * 장비 칸 2개(조끼 · 배낭)에 입은 장비가 격자 칸을 줌. 아이템마다 크기(ItemSize), R 로 눕힘.
 *  - 장비 칸: 플레이어 데이터 encroach:gear (2칸, 죽으면 떨어뜨림 · keepInventory 면 유지)
 *  - 격자 내용: 장비 아이템의 데이터 컴포넌트 encroach:grid → 벗거나 남에게 줘도 내용이 같이 감
 *  - E 키 = 장비 화면(GearScreen/GearMenu). 설정 encroach-common.toml [inventory] gridInventory
 *  - TaCZ 등 플레이어 아이템 능력(IItemHandler)에 격자 칸을 붙여서 조끼 · 배낭 속 탄약으로 재장전됨 (GearInvHandler)
 * 2026-12-20 장비 화면 개편 (택기어 담당, 목표 화면 = 타르코프식):
 *  - 바닐라 소지품 27칸은 쓰지 않음 → 주머니 6칸(encroach:pockets, 1×1 아이템만) · 리그(조끼) · 가방 격자만
 *  - 단축바 1 · 2 = 주무기, 3 = 보조, 4 = 근접 (WeaponKind), 5 ~ 9 = 단축키
 *  - 줍기: 무기 칸(맞는 무기 · 빈 칸) → 주머니 → 리그 → 가방 → 단축키 칸 순서 (onPickup) — 자리가 없으면 줍지 않음
 *  - 다른 길로 소지품 27칸 · 무기 칸에 들어온 것은 0.25초마다 같은 순서로 옮기고, 자리가 없으면 발밑에 떨어뜨림 (onTick)
 *  - 창작 · 관전 모드, 설정 gridInventory = false 면 전부 바닐라 그대로
 */
public final class Gear {
    private Gear() {}

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EncroachMod.MOD_ID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GridContents>> GRID = COMPONENTS.registerComponentType("grid",
            b -> b.persistent(GridContents.CODEC).networkSynchronized(GridContents.STREAM_CODEC).cacheEncoding());

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<ItemStackHandler>> SLOTS = ATTACHMENTS.register("gear",
            () -> AttachmentType.serializable(() -> new ItemStackHandler(2)).copyOnDeath().build());
    public static final int VEST = 0, BACKPACK = 1;
    /** 주머니 6칸 (1×1 아이템만) — 2026-12-20 */
    public static final int POCKETS_N = 6;
    public static final Supplier<AttachmentType<ItemStackHandler>> POCKETS = ATTACHMENTS.register("pockets",
            () -> AttachmentType.serializable(() -> (ItemStackHandler) new PocketHandler()).copyOnDeath().build());

    /** 주머니: 1×1 아이템만 · 조끼 · 배낭은 안 됨 */
    public static final class PocketHandler extends ItemStackHandler {
        public PocketHandler() { super(POCKETS_N); }
        @Override public boolean isItemValid(int slot, ItemStack s) { return fitsPocket(s); }
    }
    public static boolean fitsPocket(ItemStack s) {
        if (!GridOps.allowed(s)) return false;
        int[] sz = ItemSize.of(s);
        return sz[0] == 1 && sz[1] == 1;
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EncroachMod.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<GearMenu>> MENU = MENUS.register("gear", () -> new MenuType<>(GearMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    /** 파밍창 = 장비 화면 + 오른쪽 시체 판 (2026-12-20 택기어 담당) */
    public static final DeferredHolder<MenuType<?>, MenuType<LootMenu>> LOOT_MENU = MENUS.register("loot", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(LootMenu::new));

    public static void init(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ATTACHMENTS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(EventPriority.HIGH, Gear::caps);
        modBus.addListener(GearPayloads::registerExtra);                                // [조합대] 버튼 통신 (2026-12-20)
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Gear::onDrops);
        NeoForge.EVENT_BUS.addListener(Gear::onTick);
        NeoForge.EVENT_BUS.addListener(Gear::onLogin);
        NeoForge.EVENT_BUS.addListener(Gear::onRespawn);
        NeoForge.EVENT_BUS.addListener(Gear::onDim);
        NeoForge.EVENT_BUS.addListener(Gear::onPickup);
        NeoForge.EVENT_BUS.addListener(Accessories::onUse);                             // 장신구 우클릭 장착 (2026-12-20)
    }

    public static ItemStackHandler slots(Player p) { return p.getData(SLOTS); }
    public static ItemStackHandler pockets(Player p) { return p.getData(POCKETS); }

    /** 장비 화면 규칙을 쓰는가 (설정 켬 · 창작 / 관전 아님) */
    public static boolean active(Player p) {
        return com.example.encroach.EncroachConfig.GRID_INVENTORY.get() && !p.isCreative() && !p.isSpectator();
    }

    /**
     * 아이템을 플레이어 몸에 넣음: 무기 칸(맞는 무기 · 빈 칸) → 같은 아이템 묶음(단축키 · 주머니)에 합치기 → 주머니 → 리그 → 가방 → 단축키 빈 칸.
     * 돌려줌: 못 넣고 남은 것. simulate 면 아무것도 안 바꿈.
     */
    public static ItemStack stow(Player p, ItemStack s, boolean simulate) {
        if (s.isEmpty()) return ItemStack.EMPTY;
        ItemStack rest = s.copy();
        var inv = p.getInventory();
        WeaponKind k = WeaponKind.of(rest);
        if (k != null) for (int i = 0; i < WeaponKind.SLOTS && !rest.isEmpty(); i++)
            if (WeaponKind.ofHotbar(i) == k && inv.getItem(i).isEmpty()) { if (!simulate) inv.setItem(i, rest.copy()); rest = ItemStack.EMPTY; }
        for (int i = 4; i < 9 && !rest.isEmpty(); i++) rest = merge(inv.getItem(i), rest, simulate);
        ItemStackHandler pk = pockets(p);
        for (int i = 0; i < pk.getSlots() && !rest.isEmpty(); i++)
            if (!pk.getStackInSlot(i).isEmpty()) rest = pk.insertItem(i, rest, simulate);
        for (int i = 0; i < pk.getSlots() && !rest.isEmpty(); i++)
            if (pk.getStackInSlot(i).isEmpty()) rest = pk.insertItem(i, rest, simulate);
        ItemStackHandler h = slots(p);
        for (int w = 0; w < 2 && !rest.isEmpty(); w++) {
            ItemStack gear = h.getStackInSlot(w);
            if (!(gear.getItem() instanceof GearItem gi)) continue;
            java.util.List<GridContents.Entry> l = new java.util.ArrayList<>(grid(gear).entries());
            ItemStack r = GridOps.insert(l, gi, rest, simulate);
            if (!simulate && r.getCount() != rest.getCount()) {
                ItemStack ng = gear.copy();
                ng.set(GRID.get(), new GridContents(l));
                h.setStackInSlot(w, ng);
            }
            rest = r;
        }
        for (int i = 4; i < 9 && !rest.isEmpty(); i++)
            if (inv.getItem(i).isEmpty()) { if (!simulate) inv.setItem(i, rest.copy()); rest = ItemStack.EMPTY; }
        return rest;
    }

    /** 같은 아이템 묶음에 합침 (단축키 칸) — 돌려줌: 남은 것 */
    private static ItemStack merge(ItemStack in, ItemStack s, boolean simulate) {
        if (in.isEmpty() || !ItemStack.isSameItemSameComponents(in, s)) return s;
        int n = Math.min(in.getMaxStackSize() - in.getCount(), s.getCount());
        if (n <= 0) return s;
        if (!simulate) in.grow(n);
        return s.copyWithCount(s.getCount() - n);
    }

    /** 줍기: 무기 칸 → 주머니 → 리그 → 가방 → 단축키 순서로 넣고, 자리가 없으면 줍지 않음 */
    private static void onPickup(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre e) {
        Player p = e.getPlayer();
        if (p.level().isClientSide || !active(p)) return;
        ItemEntity ie = e.getItemEntity();
        if (ie.hasPickUpDelay() || (ie.getTarget() != null && !ie.getTarget().equals(p.getUUID()))) return;   // 바닐라가 거절
        e.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
        ItemStack st = ie.getItem();
        ItemStack rest = stow(p, st, false);
        int taken = st.getCount() - rest.getCount();
        if (taken <= 0) return;
        net.minecraft.world.item.Item item = st.getItem();
        p.take(ie, taken);
        p.awardStat(net.minecraft.stats.Stats.ITEM_PICKED_UP.get(item), taken);
        p.onItemPickup(ie);
        if (rest.isEmpty()) ie.discard(); else ie.setItem(rest);
    }
    public static GridContents grid(ItemStack gear) { return gear.getOrDefault(GRID.get(), GridContents.EMPTY); }

    /** 플레이어 아이템 능력 = 바닐라(PlayerInvWrapper) + 조끼 · 배낭 격자 — TaCZ 탄약 찾기 · 쓰기 */
    private static void caps(RegisterCapabilitiesEvent e) {
        e.registerEntity(Capabilities.ItemHandler.ENTITY, EntityType.PLAYER, (player, ctx) -> new GearInvHandler(player));
    }

    /** 장비 화면 열기 (서버) */
    public static void open(ServerPlayer p) {
        if (p.isSpectator()) return;
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new GearMenu(id, inv), Component.translatable("gui.encroach.gear.title")));
    }

    // ---------------------------------------------------------------- 죽음 · 동기화
    private static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        for (ItemStackHandler h : new ItemStackHandler[]{slots(p), pockets(p)}) {
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                if (s.isEmpty()) continue;
                ItemEntity it = new ItemEntity(p.level(), p.getX(), p.getEyeY() - 0.3, p.getZ(), s.copy());
                it.setDefaultPickUpDelay();
                e.getDrops().add(it);
                h.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        LAST.remove(p);
    }

    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();
    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 5 != 0) return;
        if (active(p)) tidy(p);
        sync(p, false);
    }

    /** 소지품 27칸 · 무기 칸에 안 맞는 것을 주머니 · 리그 · 가방 · 단축키로 옮김, 자리가 없으면 발밑에 떨어뜨림 */
    private static void tidy(ServerPlayer p) {
        var inv = p.getInventory();
        boolean dropped = false;
        for (int i = 0; i < 36; i++) {
            if (i >= WeaponKind.SLOTS && i < 9) continue;                    // 단축키 칸은 그대로
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || (i < WeaponKind.SLOTS && WeaponKind.fitsHotbar(i, s))) continue;
            inv.setItem(i, ItemStack.EMPTY);
            ItemStack rest = stow(p, s, false);
            if (!rest.isEmpty()) { p.drop(rest, false); dropped = true; }
        }
        if (dropped) p.displayClientMessage(Component.translatable("message.encroach.gear.no_room").withStyle(net.minecraft.ChatFormatting.RED), true);
    }
    private static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); }
    private static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); }
    private static void onDim(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); }

    /** 장비 칸이 바뀌었으면 본인에게 보냄 (클라 TaCZ 탄약 표시 · 화면용) */
    public static void sync(ServerPlayer p, boolean force) {
        ItemStackHandler h = slots(p);
        int hash = 1;
        for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); hash = hash * 31 + (s.isEmpty() ? 0 : ItemStack.hashItemAndComponents(s) * 7 + s.getCount()); }
        ItemStackHandler pk = pockets(p);
        java.util.List<ItemStack> pl = new java.util.ArrayList<>();
        for (int i = 0; i < pk.getSlots(); i++) { ItemStack s = pk.getStackInSlot(i); pl.add(s.copy()); hash = hash * 31 + (s.isEmpty() ? 0 : ItemStack.hashItemAndComponents(s) * 7 + s.getCount()); }
        Integer last = LAST.get(p);
        if (!force && last != null && last == hash) return;
        LAST.put(p, hash);
        PacketDistributor.sendToPlayer(p, new GearPayloads.Sync(h.getStackInSlot(VEST).copy(), h.getStackInSlot(BACKPACK).copy(), pl));
    }
}

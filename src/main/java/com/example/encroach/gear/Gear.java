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

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final DeferredItem<GearItem> CHEST_RIG = ITEMS.register("chest_rig", () -> new GearItem(GearItem.Kind.VEST, 4, 2, new Item.Properties()));
    public static final DeferredItem<GearItem> TACTICAL_VEST = ITEMS.register("tactical_vest", () -> new GearItem(GearItem.Kind.VEST, 5, 3, new Item.Properties()));
    public static final DeferredItem<GearItem> SMALL_BACKPACK = ITEMS.register("small_backpack", () -> new GearItem(GearItem.Kind.BACKPACK, 4, 4, new Item.Properties()));
    public static final DeferredItem<GearItem> MILITARY_BACKPACK = ITEMS.register("military_backpack", () -> new GearItem(GearItem.Kind.BACKPACK, 6, 6, new Item.Properties()));
    public static final DeferredItem<GearItem> LARGE_BACKPACK = ITEMS.register("large_backpack", () -> new GearItem(GearItem.Kind.BACKPACK, 6, 8, new Item.Properties()));

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EncroachMod.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<GearMenu>> MENU = MENUS.register("gear", () -> new MenuType<>(GearMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    public static void init(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ATTACHMENTS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(EventPriority.HIGH, Gear::caps);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Gear::onDrops);
        NeoForge.EVENT_BUS.addListener(Gear::onTick);
        NeoForge.EVENT_BUS.addListener(Gear::onLogin);
        NeoForge.EVENT_BUS.addListener(Gear::onRespawn);
        NeoForge.EVENT_BUS.addListener(Gear::onDim);
    }

    public static ItemStackHandler slots(Player p) { return p.getData(SLOTS); }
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
        ItemStackHandler h = slots(p);
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (s.isEmpty()) continue;
            ItemEntity it = new ItemEntity(p.level(), p.getX(), p.getEyeY() - 0.3, p.getZ(), s.copy());
            it.setDefaultPickUpDelay();
            e.getDrops().add(it);
            h.setStackInSlot(i, ItemStack.EMPTY);
        }
        LAST.remove(p);
    }

    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();
    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 5 != 0) return;
        sync(p, false);
    }
    private static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); }
    private static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); }
    private static void onDim(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); }

    /** 장비 칸이 바뀌었으면 본인에게 보냄 (클라 TaCZ 탄약 표시 · 화면용) */
    public static void sync(ServerPlayer p, boolean force) {
        ItemStackHandler h = slots(p);
        int hash = 1;
        for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); hash = hash * 31 + (s.isEmpty() ? 0 : ItemStack.hashItemAndComponents(s) * 7 + s.getCount()); }
        Integer last = LAST.get(p);
        if (!force && last != null && last == hash) return;
        LAST.put(p, hash);
        PacketDistributor.sendToPlayer(p, new GearPayloads.Sync(h.getStackInSlot(VEST).copy(), h.getStackInSlot(BACKPACK).copy()));
    }
}

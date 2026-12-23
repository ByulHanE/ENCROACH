package com.example.encroach.cosmetic;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.*;
import java.util.function.Supplier;

/**
 * 치장 (12/7) — 능력치 없는 겉모습 전용. Curios 와 상관없는 잠식 치장 칸 4개(머리 · 얼굴 · 몸 · 의상), U 키 = 치장 창(CosmeticMenu).
 *  - 칸: 플레이어 데이터 encroach:cosmetics (죽어도 유지, 떨어뜨리지 않음)
 *  - 그림: assets/encroach/cosmetic/&lt;id&gt;.json (부위별 상자 + 그림, tools/cosmetic/cosmetics.py 가 만듦) → client.CosmeticLayer
 *  - 머리 칸을 쓰면 투구, 의상 칸을 쓰면 갑옷(가슴 · 다리 · 발)이 안 보임 (mixin ArmorHideMixin) — 방어력은 그대로
 *  - 3D 의상(모델 JSON "covers")은 덮는 칸의 치장도 안 그림 (예: 바니걸 = 머리 · 몸 칸 + 투구까지 덮음)
 *  - 다른 플레이어에게도 보임: 바뀌면 주변(추적 중인) 플레이어에게 보냄(CosmeticPayloads.Sync)
 */
public final class Cosmetics {
    private Cosmetics() {}

    public enum Slot { HEAD, FACE, BODY, OUTFIT }

    /** id, 칸 — 순서 = 창작 탭 순서 */
    public static final String[][] LIST = {                                       // 12/8 · 50 새 치장 (큼직 말랑 · 음식 · 동물 · 꿈나라)
            {"pudding_hat", "HEAD"}, {"strawberry_hood", "HEAD"}, {"dumpling_hood", "HEAD"}, {"penguin_hat", "HEAD"}, {"frog_hat", "HEAD"}, {"chick_hat", "HEAD"},
            {"icecream_hat", "HEAD"}, {"sleepy_nightcap", "HEAD"},
            {"sleep_mask", "FACE"}, {"star_clips", "FACE"}, {"blush_stickers", "FACE"}, {"round_specs", "FACE"},
            {"steamer_backpack", "BODY"}, {"lilypad_backpack", "BODY"}, {"chick_wings", "BODY"}, {"cloud_armwarmers", "BODY"}, {"pudding_pouch", "BODY"}, {"moon_pillow_backpack", "BODY"},
            {"star_pajamas", "OUTFIT"}, {"penguin_onesie", "OUTFIT"}, {"chick_raincoat", "OUTFIT"}, {"strawberry_dress", "OUTFIT"},
            // 12/8 · 52 추가 10종 (도트 스타일)
            {"bunny_beanie", "HEAD"}, {"bear_hood", "HEAD"}, {"mushroom_hat", "HEAD"},
            {"heart_shades", "FACE"}, {"kitty_whiskers", "FACE"},
            {"star_cape", "BODY"}, {"teddy_backpack", "BODY"}, {"bee_wings", "BODY"},
            {"bee_suit", "OUTFIT"}, {"bear_onesie", "OUTFIT"},
            // 12/8 · 53 칸마다 10종
            {"cat_beanie", "HEAD"}, {"shiba_hood", "HEAD"}, {"panda_hat", "HEAD"}, {"sheep_hood", "HEAD"}, {"cupcake_hat", "HEAD"},
            {"toast_hat", "HEAD"}, {"watermelon_hat", "HEAD"}, {"duck_cap", "HEAD"}, {"star_headband", "HEAD"}, {"flower_crown", "HEAD"},
            {"star_shades", "FACE"}, {"cateye_specs", "FACE"}, {"heart_eyes", "FACE"}, {"bandaid_stickers", "FACE"}, {"bunny_teeth", "FACE"},
            {"cat_mask", "FACE"}, {"lollipop", "FACE"}, {"bubble_gum", "FACE"}, {"swim_goggles", "FACE"}, {"flower_pin", "FACE"},
            {"bunny_backpack", "BODY"}, {"taiyaki_bag", "BODY"}, {"turtle_shell", "BODY"}, {"angel_wings", "BODY"}, {"devil_wings", "BODY"},
            {"heart_balloon", "BODY"}, {"knit_scarf", "BODY"}, {"carrot_pouch", "BODY"}, {"snail_shell", "BODY"}, {"jellyfish_backpack", "BODY"},
            {"bunny_pajamas", "OUTFIT"}, {"cat_onesie", "OUTFIT"}, {"dino_onesie", "OUTFIT"}, {"denim_overalls", "OUTFIT"}, {"bakery_apron", "OUTFIT"},
            {"puppy_hoodie", "OUTFIT"}, {"lemon_dress", "OUTFIT"}, {"heart_sweater", "OUTFIT"}, {"fox_onesie", "OUTFIT"}, {"mintchoco_pajamas", "OUTFIT"},
            {"bunny_girl", "OUTFIT"},
            // 12/8 · 55 의상 7종
            {"school_uniform", "OUTFIT"}, {"dress_uniform", "OUTFIT"}, {"yukata", "OUTFIT"}, {"kimono", "OUTFIT"}, {"qipao", "OUTFIT"},
            {"kindergarten_uniform", "OUTFIT"}, {"police_uniform", "OUTFIT"}};                                                       // 12/8 · 54

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<ItemStackHandler>> SLOTS = ATTACHMENTS.register("cosmetics",
            () -> AttachmentType.serializable(() -> new ItemStackHandler(4)).copyOnDeath().build());

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final Map<String, DeferredItem<CosmeticItem>> BY_ID = new LinkedHashMap<>();
    static {
        for (String[] e : LIST) {
            Slot s = Slot.valueOf(e[1]);
            BY_ID.put(e[0], ITEMS.register(e[0], () -> new CosmeticItem(e[0], s, new Item.Properties().stacksTo(1))));
        }
    }
    public static List<ItemStack> creative() {
        List<ItemStack> l = new ArrayList<>();
        for (var h : BY_ID.values()) l.add(new ItemStack(h.get()));
        return l;
    }

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EncroachMod.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<CosmeticMenu>> MENU = MENUS.register("cosmetics",
            () -> new MenuType<>(CosmeticMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    public static void init(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
        NeoForge.EVENT_BUS.addListener(Cosmetics::onTick);
        NeoForge.EVENT_BUS.addListener(Cosmetics::onTrack);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) sync(p, true); });
    }

    public static ItemStackHandler slots(Player p) { return p.getData(SLOTS); }

    /** 클라이언트가 받은 치장 (엔티티 id → 4칸) */
    public static final Map<Integer, ItemStack[]> CLIENT = new HashMap<>();

    /** 지금 보이는 치장 4칸 (클라: 받은 것, 서버: 데이터) */
    public static ItemStack[] worn(Player p) {
        if (p.level().isClientSide && !p.isLocalPlayer()) return CLIENT.getOrDefault(p.getId(), EMPTY);
        ItemStackHandler h = slots(p);                                             // 서버 · 내 플레이어(치장 창에서 바꾸면 바로 보임)
        ItemStack[] a = new ItemStack[4];
        for (int i = 0; i < 4; i++) a[i] = h.getStackInSlot(i);
        return a;
    }
    private static final ItemStack[] EMPTY = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    public static boolean wears(Player p, Slot s) { return !worn(p)[s.ordinal()].isEmpty(); }

    /** 치장 창 열기 (서버) */
    public static void open(ServerPlayer p) {
        if (p.isSpectator()) return;
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new CosmeticMenu(id, inv), Component.translatable("gui.encroach.cosmetic.title")));
    }

    // ---------------------------------------------------------------- 동기화 (본인 + 보고 있는 플레이어)
    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();
    private static void onTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 5 == 0) sync(p, false);
    }
    private static CosmeticPayloads.Sync packet(Player p) {
        ItemStackHandler h = slots(p);
        List<ItemStack> l = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) l.add(h.getStackInSlot(i).copy());
        return new CosmeticPayloads.Sync(p.getId(), l);
    }
    public static void sync(ServerPlayer p, boolean force) {
        ItemStackHandler h = slots(p);
        int hash = 1;
        for (int i = 0; i < 4; i++) { ItemStack s = h.getStackInSlot(i); hash = hash * 31 + (s.isEmpty() ? 0 : ItemStack.hashItemAndComponents(s)); }
        Integer last = LAST.get(p);
        if (!force && last != null && last == hash) return;
        LAST.put(p, hash);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, packet(p));
    }
    /** 다른 플레이어가 보이기 시작하면 그 사람 치장을 보냄 */
    private static void onTrack(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer t && e.getEntity() instanceof ServerPlayer me) PacketDistributor.sendToPlayer(me, packet(t));
    }
}

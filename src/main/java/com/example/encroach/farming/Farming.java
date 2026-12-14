package com.example.encroach.farming;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.Contamination;
import com.example.encroach.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 농사 (12/7): 잠식 채소 6종 씨앗 · 작물 + 정수 필터 (예전 이름 정화조).
 * 이 세계의 물은 오염돼 있어서, 켜진 정수 필터 둘레 — 가로 10칸 · 위아래 4칸 — 가 아닌 곳의 작물(바닐라 작물 포함)은
 *  · 자라는 속도 절반 (성장 기회의 50% 를 건너뜀)
 *  · 다 자란 작물을 수확하면 먹을 것마다 35% 확률로 오염 (먹으면 식중독 · 감염 — core.Contamination)
 * 씨앗: 채소 1개 → 씨앗 2개 (조합), 배급소에서도 팖.
 */
public final class Farming {
    private Farming() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);

    public static final String[] VEG = {"onion", "garlic", "green_onion", "tomato", "lettuce", "bok_choy"};
    public static final Map<String, DeferredBlock<VegCropBlock>> CROPS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<Item>> SEEDS = new LinkedHashMap<>();
    static {
        for (String v : VEG) {
            String seedId = v + "_seeds";
            DeferredBlock<VegCropBlock> b = BLOCKS.register(v + "_crop", () -> new VegCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)
                    .mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY),
                    () -> SEEDS.get(v).get()));
            CROPS.put(v, b);
            SEEDS.put(v, ModItems.ITEMS.register(seedId, () -> new ItemNameBlockItem(CROPS.get(v).get(), new Item.Properties())));
        }
    }
    /** Create 가 있으면 톱니로 도는 정수 필터(compat.create — 유체 파이프 · 회전), 없으면 물 블록만 닿으면 켜지는 정수 필터 (12/7) */
    public static final boolean CREATE = net.neoforged.fml.ModList.get().isLoaded("create") && hasClass("com.example.encroach.compat.create.CreateFilter");
    static boolean hasClass(String n) { try { Class.forName(n, false, Farming.class.getClassLoader()); return true; } catch (Throwable t) { return false; } }
    static Object cf(String m, Class<?>[] types, Object... args) {
        try { return Class.forName("com.example.encroach.compat.create.CreateFilter").getMethod(m, types).invoke(null, args); }
        catch (Exception e) { throw new RuntimeException("[잠식] Create 정수 필터 연동 실패: " + m, e); }
    }
    static BlockBehaviour.Properties filterProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops();
    }
    public static final DeferredBlock<net.minecraft.world.level.block.Block> PURIFIER = BLOCKS.register("water_purifier",
            () -> CREATE ? (net.minecraft.world.level.block.Block) cf("block", new Class<?>[]{BlockBehaviour.Properties.class}, filterProps()) : new PurifierBlock(filterProps()));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PURIFIER_ITEM = ModItems.ITEMS.registerSimpleBlockItem(PURIFIER);
    /** 큰 구조물의 보이지 않는 자리 칸 (아이템 없음, 12/7) */
    public static final DeferredBlock<FilterPartBlock> FILTER_PART = BLOCKS.register("water_filter_part", () -> new FilterPartBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().noLootTable()));
    /** 연결 자리 칸 블록 엔티티 (12/9 · 64) — Create 파이프가 꺾여 붙게 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FilterPartBE>> FILTER_PART_BE = BLOCK_ENTITIES.register("water_filter_part", () -> BlockEntityType.Builder.of(FilterPartBE::new, FILTER_PART.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PURIFIER_BE = BLOCK_ENTITIES.register("water_purifier", () -> {
        BlockEntityType.BlockEntitySupplier<?> sup = CREATE ? (BlockEntityType.BlockEntitySupplier<?>) cf("be", new Class<?>[0]) : PurifierBlockEntity::new;
        return BlockEntityType.Builder.of(sup, PURIFIER.get()).build(null);
    });

    public static void init(IEventBus modBus) {
        PurifiedWater.TYPES.register(modBus); PurifiedWater.FLUIDS.register(modBus);                          // 정수된 물 (12/7) — 블록 · 양동이는 BLOCKS · ITEMS 에 함께
        BLOCKS.register(modBus); BLOCK_ENTITIES.register(modBus);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modBus.addListener(PurifiedWater::client);
            modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(PurifiedWater::renderLayers));
        }
        NeoForge.EVENT_BUS.addListener(Farming::onGrown);
        if (CREATE) {                                                                                       // Create 정수 필터: 유체 파이프 · 회전 부하 · 톱니 그림
            modBus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e) -> cf("caps", new Class<?>[]{net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class}, e));
            modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> cf("stress", new Class<?>[0])));
            if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
                modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> cf("renderers", new Class<?>[]{net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class}, e));
                modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> cf("visual", new Class<?>[0])));
            }
        }
        NeoForge.EVENT_BUS.addListener(Farming::onGrow);
        NeoForge.EVENT_BUS.addListener(Farming::onDrops);
        NeoForge.EVENT_BUS.addListener(Farming::onTooltip);
    }

    private static void onTooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (s.is(PURIFIER_ITEM.get()))
            e.getToolTip().add(net.minecraft.network.chat.Component.translatable(CREATE ? "tooltip.encroach.water_purifier.create" : "tooltip.encroach.water_purifier").withStyle(net.minecraft.ChatFormatting.AQUA));
        else for (DeferredItem<Item> sd : SEEDS.values()) if (s.is(sd.get())) {
            e.getToolTip().add(net.minecraft.network.chat.Component.translatable("tooltip.encroach.farm_dirty").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            e.getToolTip().add(net.minecraft.network.chat.Component.translatable("tooltip.encroach.farm_greenhouse").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)); break;
        }
    }

    // ---------------------------------------------------------------- 정수 필터 목록
    private static final Map<ResourceKey<Level>, Set<BlockPos>> PURIFIERS = new ConcurrentHashMap<>();
    public static void add(Level l, BlockPos p) { PURIFIERS.computeIfAbsent(l.dimension(), k -> ConcurrentHashMap.newKeySet()).add(p.immutable()); }
    public static void remove(Level l, BlockPos p) { Set<BlockPos> s = PURIFIERS.get(l.dimension()); if (s != null) s.remove(p); }
    public static final int R = 10, RY = 4;                                                               // 큰 구조물이 된 뒤 (12/7 · 3차) 가로 10칸 · 위아래 4칸


    /** 이 자리 작물이 깨끗한 물을 먹는가: 켜진 정수 필터(가로 10 · 위아래 4) · 가까운(가로 4) 정수된 물 */
    public static boolean purified(LevelAccessor la, BlockPos crop) {
        if (!(la instanceof Level l)) return true;
        if (near(l, PURIFIERS.get(l.dimension()), crop, R, RY, PURIFIER.get())) return true;
        for (BlockPos q : BlockPos.betweenClosed(crop.offset(-4, -1, -4), crop.offset(4, 0, 4)))           // 밭 옆에 부어 둔 정수된 물
            if (l.getFluidState(q).getType().isSame(PurifiedWater.SOURCE.get())) return true;
        return false;
    }
    static boolean near(Level l, Set<BlockPos> s, BlockPos crop, int r, int ry, net.minecraft.world.level.block.Block b) {
        if (s == null || s.isEmpty()) return false;
        for (BlockPos p : s) {
            if (Math.abs(p.getX() - crop.getX()) > r || Math.abs(p.getZ() - crop.getZ()) > r || Math.abs(p.getY() - crop.getY()) > ry) continue;
            if (!l.isLoaded(p)) continue;
            var st = l.getBlockState(p);
            if (st.is(b) && st.getValue(PurifierBlock.ACTIVE)) return true;
        }
        return false;
    }

    /** 유리 온실 안인가 (12/7): 작물 위로 올라가다 처음 만나는 블록이 유리(블록 · 판)면 온실 — 오염된 비를 막고, 깨끗한 물이면 더 빨리 자람 (더러운 물의 오염은 그대로) */
    public static boolean greenhouse(LevelAccessor l, BlockPos crop) {
        for (int dy = 1; dy <= 16; dy++) {
            var st = l.getBlockState(crop.above(dy));
            if (st.isAir()) continue;
            return st.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS) || st.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES);
        }
        return false;
    }

    // ---------------------------------------------------------------- 성장 · 수확
    private static void onGrow(CropGrowEvent.Pre e) {
        if (!(e.getState().getBlock() instanceof CropBlock) || e.getLevel().isClientSide()) return;
        if (purified(e.getLevel(), e.getPos())) return;
        if (e.getLevel().getRandom().nextFloat() < 0.5F) e.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW); // 더러운 물: 온실이어도 절반 (물이 더러우면 그대로)
    }

    /** 자란 뒤 덤 (12/7): 스프링클러 물을 맞으면 15% · 온실 + 깨끗한 물이면 20% 확률로 한 단계 더 */
    private static void onGrown(CropGrowEvent.Post e) {
        if (e.getLevel().isClientSide() || !(e.getState().getBlock() instanceof CropBlock c) || !(e.getLevel() instanceof Level l)) return;
        BlockPos p = e.getPos(); var st = l.getBlockState(p);
        if (!st.is(c) || c.isMaxAge(st)) return;
        float bonus = 0;
        if (greenhouse(l, p) && purified(l, p)) bonus += 0.2F;
        if (bonus > 0 && l.getRandom().nextFloat() < bonus) l.setBlock(p, c.getStateForAge(Math.min(c.getMaxAge(), c.getAge(st) + 1)), 2);
    }

    private static void onDrops(BlockDropsEvent e) {
        if (!(e.getState().getBlock() instanceof CropBlock c) || !c.isMaxAge(e.getState())) return;
        if (purified(e.getLevel(), e.getPos())) return;
        // 더러운 물을 먹은 작물은 온실이어도 35% 오염 — 온실은 오염된 비만 막음 (비를 맞는 바깥 밭은 45%)
        float chance = !greenhouse(e.getLevel(), e.getPos()) && e.getLevel().isRainingAt(e.getPos().above()) ? 0.45F : 0.35F;
        java.util.List<ItemEntity> extras = new java.util.ArrayList<>();
        for (ItemEntity ie : e.getDrops()) {
            ItemStack s = ie.getItem();
            if (!s.has(DataComponents.FOOD) || Contamination.isContaminated(s)) continue;
            int n = s.getCount(), bad = 0;
            for (int i = 0; i < n; i++) if (e.getLevel().getRandom().nextFloat() < chance) bad++;
            if (bad == 0) continue;
            if (bad == n) { ItemStack t = s.copy(); t.set(Contamination.CONTAMINATED.get(), Unit.INSTANCE); ie.setItem(t); continue; }
            ItemStack good = s.copyWithCount(n - bad), tainted = s.copyWithCount(bad);
            tainted.set(Contamination.CONTAMINATED.get(), Unit.INSTANCE);
            ie.setItem(good);
            ItemEntity extra = new ItemEntity(e.getLevel(), ie.getX(), ie.getY(), ie.getZ(), tainted);
            extra.setDefaultPickUpDelay();
            extras.add(extra);
        }
        e.getDrops().addAll(extras);
    }
}

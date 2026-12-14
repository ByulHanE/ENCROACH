package com.example.encroach.farming;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 정수된 물 (12/7) — 정수 필터가 만들어 파이프로 내보내는 액체. 양동이로 뜰 수 있고, 물 태그(minecraft:water)라 물처럼 동작.
 * 스프링클러에 넣으면 둘레 작물이 깨끗한 물로 자람 · 땅에 부어 둔 정수된 물 근처 밭도 깨끗한 물 (Farming).
 * Create 주입기(Spout)로 유리병에 담으면 '정화한 물' 아이템.
 */
public final class PurifiedWater {
    private PurifiedWater() {}
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, EncroachMod.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, EncroachMod.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> TYPE = TYPES.register("purified_water", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid_type.encroach.purified_water").canSwim(true).canDrown(true).canExtinguish(true).canHydrate(true).supportsBoating(true)
            .canConvertToSource(false).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, FlowingFluid> SOURCE = FLUIDS.register("purified_water", () -> new BaseFlowingFluid.Source(props()));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING = FLUIDS.register("flowing_purified_water", () -> new BaseFlowingFluid.Flowing(props()));
    public static final DeferredBlock<LiquidBlock> BLOCK = Farming.BLOCKS.register("purified_water",
            () -> new LiquidBlock(SOURCE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));

    static BaseFlowingFluid.Properties props() {
        return new BaseFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).slopeFindDistance(4).levelDecreasePerBlock(1);
    }
    public static boolean is(net.neoforged.neoforge.fluids.FluidStack s) { return !s.isEmpty() && s.getFluid().isSame(SOURCE.get()); }

    /** 클라이언트: 물 그림에 맑은 파랑 */
    public static void client(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e) {
        e.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() { return ResourceLocation.withDefaultNamespace("block/water_still"); }
            @Override public ResourceLocation getFlowingTexture() { return ResourceLocation.withDefaultNamespace("block/water_flow"); }
            @Override public ResourceLocation getOverlayTexture() { return ResourceLocation.withDefaultNamespace("block/water_overlay"); }
            @Override public int getTintColor() { return 0xFF5CC4FA; }
        }, TYPE.get());
    }
    public static void renderLayers() {
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(SOURCE.get(), net.minecraft.client.renderer.RenderType.translucent());
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(FLOWING.get(), net.minecraft.client.renderer.RenderType.translucent());
    }
}

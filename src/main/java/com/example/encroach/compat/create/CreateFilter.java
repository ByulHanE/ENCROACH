package com.example.encroach.compat.create;

import com.example.encroach.farming.Farming;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Create 연동 (12/7 정수 필터) — Create 가 있을 때만 Farming 이 이름으로 찾아 부름 (리플렉션). Create 가 없으면 이 꾸러미는 빌드에서 빠짐.
 */
public final class CreateFilter {
    private CreateFilter() {}

    public static Block block(BlockBehaviour.Properties p) { return new WaterFilterBlock(p); }
    public static BlockEntityType.BlockEntitySupplier<?> be() { return (pos, st) -> new WaterFilterBlockEntity(Farming.PURIFIER_BE.get(), pos, st); }

    @SuppressWarnings("unchecked")
    static BlockEntityType<WaterFilterBlockEntity> type() { return (BlockEntityType<WaterFilterBlockEntity>) Farming.PURIFIER_BE.get(); }

    /** 유체 파이프 · 펌프는 정해진 두 자리에만 붙음 (12/9 · 62): 왼쪽 원수 탱크 위 = 물 넣기 · 오른쪽 앞 꼭지 = 맑은 물 빼기. 주 블록 · 다른 칸은 안 붙음 */
    public static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type(), (be, side) -> null);
        e.registerBlock(Capabilities.FluidHandler.BLOCK, (lvl, pos, st, be, side) -> {
            if (side == null) return null;
            int part = st.getValue(com.example.encroach.farming.FilterPartBlock.PART);
            var facing = st.getValue(com.example.encroach.farming.FilterPartBlock.FACING);
            boolean in = com.example.encroach.farming.FilterStructure.isInlet(part, side), out = com.example.encroach.farming.FilterStructure.isOutlet(part, side, facing);
            if (!in && !out) return null;
            return lvl.getBlockEntity(com.example.encroach.farming.FilterPartBlock.masterOf(pos, st)) instanceof WaterFilterBlockEntity w ? (in ? w.inlet : w.outlet) : null;
        }, Farming.FILTER_PART.get());
    }
    /** 회전 부하 2 su/RPM (맷돌의 절반쯤) */
    public static void stress() { BlockStressValues.IMPACTS.register(Farming.PURIFIER.get(), () -> 2.0); }

    public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerBlockEntityRenderer(type(), WaterFilterRenderer::new); }
    public static void visual() {
        SimpleBlockEntityVisualizer.builder(type()).factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFTLESS_COGWHEEL)).neverSkipVanillaRender().apply();   // 톱니는 Visual, 물은 렌더러가 그림
    }
}

package com.example.encroach.wheel;

import com.example.encroach.EncroachMod;
import com.example.encroach.block.prop.MultiPropBlock;
import com.example.encroach.block.prop.PropBlock;
import com.example.encroach.block.prop.PropShapes;
import com.example.encroach.block.prop.PropShapes2;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 반 블록 위에 놓는 '낮은' 소품 (12/12) — 아스팔트 · 차선 반 블록 도로에서 검문소 폐차 · 방벽 · 기름통 · 라바콘이 반 칸(8px) 떠 보이던 것.
 * 모양은 원래 것을 8px 내린 모델 (tools/props/low_variants.py), 판정도 8px 내림(칸 아래로 나가는 부분은 잘림). 부숴도 아무것도 안 나옴.
 */
public final class LowProps {
    private LowProps() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);

    static BlockBehaviour.Properties props(MapColor c, SoundType s, float hard) {
        return BlockBehaviour.Properties.of().mapColor(c).sound(s).strength(hard, hard * 2).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK);
    }
    /** 상자 (px) 를 8px 아래로 — 칸 밑으로 나가는 부분은 0 에서 자름 */
    static double[][] low(double[][] boxes) {
        double[][] out = new double[boxes.length][];
        for (int i = 0; i < boxes.length; i++) {
            double[] b = boxes[i].clone();
            b[1] = Math.max(0, b[1] - 8); b[4] = Math.max(b[1] + 0.02, b[4] - 8);
            out[i] = b;
        }
        return out;
    }
    static double[][][] low(double[][][] parts) {
        double[][][] out = new double[parts.length][][];
        for (int i = 0; i < parts.length; i++) out[i] = low(parts[i]);
        return out;
    }

    public static final DeferredBlock<MultiPropBlock> WRECKED_SEDAN = BLOCKS.register("wrecked_sedan_low",
            () -> new MultiPropBlock(props(MapColor.COLOR_GRAY, SoundType.METAL, 4.0F), 3, 2, 6, low(PropShapes2.WRECKED_SEDAN), PropShapes2.WRECKED_SEDAN_PARTS));
    public static final DeferredBlock<MultiPropBlock> JERSEY_BARRIER = BLOCKS.register("jersey_barrier_low",
            () -> new MultiPropBlock(props(MapColor.COLOR_GRAY, SoundType.STONE, 2.0F), 2, 1, 1, low(PropShapes2.JERSEY_BARRIER), PropShapes2.JERSEY_BARRIER_PARTS));
    public static final DeferredBlock<PropBlock> OIL_DRUM = BLOCKS.register("oil_drum_low", () -> new PropBlock(props(MapColor.COLOR_BLUE, SoundType.METAL, 2.5F), low(PropShapes.OIL_DRUM)));
    public static final DeferredBlock<PropBlock> TRAFFIC_CONE = BLOCKS.register("traffic_cone_low", () -> new PropBlock(props(MapColor.COLOR_GRAY, SoundType.WOOL, 2.0F), low(PropShapes2.TRAFFIC_CONE)));

    public static void init(IEventBus modBus) { BLOCKS.register(modBus); }
}

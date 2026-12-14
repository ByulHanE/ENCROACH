package com.example.encroach.compat.create.electric;

import net.minecraft.world.level.block.IronBarsBlock;

/** 전기 울타리 (12/8): 쇠창살처럼 이어지는 철조망. 이어진 울타리 중 하나 옆에 켜진 울타리 발전기가 있으면 닿은 생물이 감전됨 */
public class ElectricFenceBlock extends IronBarsBlock {
    public ElectricFenceBlock(Properties p) { super(p); }
    @Override public com.mojang.serialization.MapCodec<? extends IronBarsBlock> codec() { return simpleCodec(ElectricFenceBlock::new); }
}

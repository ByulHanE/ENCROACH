package com.example.encroach.compat.create.electric;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** 울타리 발전기 아이템 (12/8 · 44): 전기 울타리에 대고 우클릭하면 그 울타리 칸에 바로 설치 (빈 땅에는 안 놓임) */
public class FenceEnergizerItem extends BlockItem {
    public FenceEnergizerItem(FenceEnergizerBlock b, Properties p) { super(b, p); }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel();
        BlockPos p = c.getClickedPos();
        BlockState st = l.getBlockState(p);
        if (!(st.getBlock() instanceof ElectricFenceBlock) || st.getBlock() instanceof FenceEnergizerBlock) {
            if (!l.isClientSide && c.getPlayer() != null) c.getPlayer().displayClientMessage(Component.translatable("message.encroach.elec.energizer_fence").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.FAIL;
        }
        Direction f = side(st, c);
        if (!l.isClientSide) {
            BlockState n = getBlock().defaultBlockState().setValue(FenceEnergizerBlock.FACING, f);
            for (Direction d : Direction.Plane.HORIZONTAL) { BooleanProperty bp = FenceEnergizerBlock.side(d); n = n.setValue(bp, st.getValue(bp)); }
            n = n.setValue(IronBarsBlock.WATERLOGGED, st.getValue(IronBarsBlock.WATERLOGGED));
            l.setBlock(p, n, 3);
            l.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1F, 0.8F);
            l.playSound(null, p, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 1.4F);
            if (c.getPlayer() == null || !c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    /** 함을 매달 쪽: 누른 면(울타리가 안 이어진 쪽) → 플레이어 쪽 → 안 이어진 아무 쪽 */
    static Direction side(BlockState st, UseOnContext c) {
        Direction face = c.getClickedFace();
        if (face.getAxis().isHorizontal() && free(st, face)) return face;
        Direction toward = c.getHorizontalDirection().getOpposite();
        if (free(st, toward)) return toward;
        for (Direction d : new Direction[]{toward.getClockWise(), toward.getCounterClockWise(), toward.getOpposite()}) if (free(st, d)) return d;
        return face.getAxis().isHorizontal() ? face : toward;
    }
    static boolean free(BlockState st, Direction d) { return !st.getValue(FenceEnergizerBlock.side(d)); }
}

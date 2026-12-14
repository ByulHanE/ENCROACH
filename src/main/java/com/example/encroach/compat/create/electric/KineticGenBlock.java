package com.example.encroach.compat.create.electric;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Create 회전 → 전기 (회전 발전기) · 전기 → 회전 (전기 모터) 블록 (12/8). 축은 앞(facing) 쪽, 전기 단자는 뒤.
 * motor = true 면 전기 모터 (빈손 오른쪽 클릭 = 속도 16 → 32 → 64 → 128 → 256 RPM, 웅크리면 방향 바꿈).
 */
public class KineticGenBlock extends DirectionalKineticBlock implements IBE<KineticElecBE> {
    public final boolean motor;
    public KineticGenBlock(boolean motor, Properties p) { super(p); this.motor = motor; }

    @Override public boolean hasShaftTowards(LevelReader l, BlockPos p, BlockState s, Direction face) { return face == s.getValue(FACING); }
    @Override public Direction.Axis getRotationAxis(BlockState s) { return s.getValue(FACING).getAxis(); }
    @Override public boolean hideStressImpact() { return motor; }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.getItem() instanceof WireItem || st.getItem() instanceof WireCutterItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return super.useItemOn(st, s, l, p, pl, h, hit);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof KineticElecBE be)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (motor) be.cycleSpeed(pl);
        else pl.displayClientMessage(be.status(), true);
        return InteractionResult.SUCCESS;
    }
    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof KineticElecBE be) be.node().removeAll(l);
        super.onRemove(s, l, p, n, moving);
    }

    @Override public Class<KineticElecBE> getBlockEntityClass() { return KineticElecBE.class; }
    @Override public BlockEntityType<? extends KineticElecBE> getBlockEntityType() { return Electric.KINETIC_BE.get(); }
}

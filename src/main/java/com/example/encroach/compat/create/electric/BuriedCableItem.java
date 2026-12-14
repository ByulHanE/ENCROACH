package com.example.encroach.compat.create.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** 지중 전선 아이템 (12/8 · 45): 웅크리고 흙 · 돌 같은 땅 블록에 쓰면 그 칸 속에 바로 묻힘 (겉모습은 그 블록 그대로). 그냥 쓰면 보통 설치 */
public class BuriedCableItem extends BlockItem {
    public BuriedCableItem(BuriedCableBlock b, Properties p) { super(b, p); }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (c.getPlayer() == null || !c.getPlayer().isSecondaryUseActive()) return super.useOn(c);
        Level l = c.getLevel();
        BlockPos p = c.getClickedPos();
        BlockState ground = l.getBlockState(p);
        BuriedCableBlock.Cover cover = BuriedCableBlock.Cover.of(ground.getBlock());
        if (cover == BuriedCableBlock.Cover.NONE || l.getBlockEntity(p) != null) return super.useOn(c);
        if (!l.isClientSide) {
            BlockState s = BuriedCableBlock.connect(l, p, getBlock().defaultBlockState().setValue(BuriedCableBlock.COVER, cover));
            l.setBlock(p, s, 3);
            SoundType snd = ground.getSoundType();
            l.playSound(null, p, snd.getHitSound(), SoundSource.BLOCKS, 1F, 0.8F);
            if (!c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}

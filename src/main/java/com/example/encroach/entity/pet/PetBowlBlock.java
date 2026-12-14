package com.example.encroach.entity.pet;

import com.example.encroach.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 반려 그릇: 사료 칸 · 물 칸이 나뉜 쇠 그릇. 개 사료 → 사료 4회분, 건사료 봉지 → 채울 만큼, 생수 → 물 4회분 (빈 병 돌려받음). 남은 양이 그릇에 보임 */
public class PetBowlBlock extends Block {
    public static final IntegerProperty FOOD = IntegerProperty.create("food", 0, 4), WATER = IntegerProperty.create("water", 0, 4);
    private static final VoxelShape SHAPE = Block.box(2, 0, 4, 14, 3.5, 12);

    /** 그릇을 마지막으로 채운 사람 (떠돌이가 먹고 길들여질 때 주인이 됨). 서버 메모리 — 다시 켜면 가장 가까운 사람 */
    private static final java.util.Map<String, java.util.UUID> FILLER = new java.util.HashMap<>();
    private static String key(Level l, BlockPos p) { return l.dimension().location() + "@" + p.asLong(); }
    public static java.util.UUID filler(Level l, BlockPos p) { return FILLER.get(key(l, p)); }

    public PetBowlBlock(Properties p) { super(p); this.registerDefaultState(this.stateDefinition.any().setValue(FOOD, 0).setValue(WATER, 0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FOOD, WATER); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        int food = s.getValue(FOOD), water = s.getValue(WATER);
        if (!l.isClientSide && !st.isEmpty()) FILLER.put(key(l, p), pl.getUUID());
        if (st.is(ModItems.DOG_FOOD.get()) && food < 4) {
            if (!l.isClientSide) { l.setBlock(p, s.setValue(FOOD, 4), 3); if (!pl.getAbilities().instabuild) st.shrink(1); l.playSound(null, p, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1, 1.2F); }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        if (st.is(ModItems.KIBBLE_BAG.get()) && food < 4) {                               // 봉지에 남은 회분만큼
            if (!l.isClientSide) {
                int left = st.getMaxDamage() - st.getDamageValue(), put = Math.min(4 - food, left);
                l.setBlock(p, s.setValue(FOOD, food + put), 3);
                if (!pl.getAbilities().instabuild) { if (put >= left) st.shrink(1); else st.setDamageValue(st.getDamageValue() + put); }
                l.playSound(null, p, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        boolean water1 = st.is(ModItems.PURIFIED_WATER.get()) || net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).equals(com.example.encroach.EncroachMod.id("bottled_water"));
        if (water1 && water < 4) {
            if (!l.isClientSide) {
                l.setBlock(p, s.setValue(WATER, 4), 3);
                if (!pl.getAbilities().instabuild) { st.shrink(1); ItemStack b = new ItemStack(Items.GLASS_BOTTLE); if (!pl.addItem(b)) pl.drop(b, false); }
                l.playSound(null, p, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1, 1);
            }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        if (st.isEmpty() && !l.isClientSide) pl.displayClientMessage(Component.translatable("message.encroach.pet_bowl", food, water), true);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** 개가 한 번 먹음/마심 (남은 게 있으면 true) */
    public static boolean take(Level l, BlockPos p, boolean water) {
        BlockState s = l.getBlockState(p);
        if (!(s.getBlock() instanceof PetBowlBlock)) return false;
        IntegerProperty k = water ? WATER : FOOD;
        int v = s.getValue(k);
        if (v <= 0) return false;
        l.setBlock(p, s.setValue(k, v - 1), 3);
        return true;
    }
    public static boolean has(Level l, BlockPos p, boolean water) {
        BlockState s = l.getBlockState(p);
        return s.getBlock() instanceof PetBowlBlock && s.getValue(water ? WATER : FOOD) > 0;
    }
}

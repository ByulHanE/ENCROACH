package com.example.encroach.caravan;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 캐러밴 캠프 오브젝트 블록 6종 — 모두 북쪽(-z)이 앞, FACING 으로 돌림. 큰 모델은 이웃 칸까지 뻗지만 부딪힘은 가운데 칸만 */
public final class CampBlocks {
    private CampBlocks() {}
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    /** 방향만 있는 기본 */
    public static class Base extends Block {
        private final VoxelShape shape;
        public Base(Properties p, VoxelShape shape) { super(p); this.shape = shape; registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
        @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    }

    /** 골함석 차양: 땅 위 한 칸 높이에 놓음(모델 기둥이 땅까지) · 지나다닐 수 있음 (기둥은 이웃 칸) */
    public static class Awning extends Base { public Awning(Properties p) { super(p, Block.box(0, 12, 0, 16, 16, 16)); } }

    /** 경보 간판: 땅 위 한 칸 높이 — 막대만 잡힘. 감염체 · 사람이 가까이 오면 깡통이 덜그럭 (CaravanEvents) */
    public static class Banner extends Base { public Banner(Properties p) { super(p, Block.box(6, 0, 6, 10, 16, 10)); } }

    /** 드럼통 불: 연기 · 불티 · 타는 소리 */
    public static class Drum extends Base {
        public Drum(Properties p) { super(p, Block.box(3, 0, 3, 13, 15, 13)); }
        @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
            double x = p.getX() + 0.5, y = p.getY() + 1.0, z = p.getZ() + 0.5;
            if (r.nextInt(3) == 0) l.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + (r.nextDouble() - 0.5) * 0.3, y + 0.2, z + (r.nextDouble() - 0.5) * 0.3, 0, 0.05, 0);
            if (r.nextInt(4) == 0) l.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
            if (r.nextInt(2) == 0) l.addParticle(ParticleTypes.FLAME, x - 0.15 + r.nextDouble() * 0.2, y - 0.1, z + (r.nextDouble() - 0.5) * 0.3, 0, 0.01, 0);
            if (r.nextInt(12) == 0) l.playLocalSound(x, y, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.7F, 0.8F + r.nextFloat() * 0.3F, false);
        }
    }

    /** 깡통 작업등: 해 질 녘 · 밤에 켜짐 (CaravanEvents 가 LIT 을 바꿈) */
    public static class Lantern extends Base {
        public static final BooleanProperty LIT = BooleanProperty.create("lit");
        public Lantern(Properties p) { super(p, Block.box(4.5, 0, 4.5, 11.5, 16, 11.5)); registerDefaultState(defaultBlockState().setValue(LIT, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
    }

    /** 진열대 (stock 0 = 통조림 · 물병, 1 = 붕대 · 약병 · 필터): 상인이 있는데 함부로 손대면 1번째 경고, 2번째는 상인을 때린 것과 같음 */
    public static class Display extends Base {
        public static final IntegerProperty STOCK = IntegerProperty.create("stock", 0, 1);
        public Display(Properties p) { super(p, Block.box(0.5, 0, 1, 15.5, 11, 15)); registerDefaultState(defaultBlockState().setValue(STOCK, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, STOCK); }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
            if (l.isClientSide) return InteractionResult.SUCCESS;
            if (pl instanceof ServerPlayer sp) CaravanEvents.tamper(sp, p);
            return InteractionResult.CONSUME;
        }
    }

    /** 개조 손수레: 상인이 살아 있으면 손대지 못함(진열대와 같음), 죽은 뒤에는 남은 재고 상자 · 부술 수 있음 */
    public static class Cart extends BaseEntityBlock {
        public static final MapCodec<Cart> CODEC = simpleCodec(Cart::new);
        static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 1, 16, 15.5, 15));
        public Cart(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
        @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new CartBE(p, s); }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
            if (l.isClientSide) return InteractionResult.SUCCESS;
            if (!(pl instanceof ServerPlayer sp)) return InteractionResult.CONSUME;
            if (CaravanEvents.merchantAlive(sp.serverLevel())) { CaravanEvents.tamper(sp, p); return InteractionResult.CONSUME; }
            if (l.getBlockEntity(p) instanceof CartBE be) sp.openMenu(be);
            return InteractionResult.CONSUME;
        }
        @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
            if (!s.is(n.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof CartBE be && !be.vanishing)
                net.minecraft.world.Containers.dropContents(l, p, be);
            super.onRemove(s, l, p, n, moving);
        }
        @Override public float getDestroyProgress(BlockState s, Player p, BlockGetter l, BlockPos pos) {
            if (p.level() instanceof net.minecraft.server.level.ServerLevel sl && CaravanEvents.merchantAlive(sl)) return 0F;   // 장 동안은 못 부숨
            return super.getDestroyProgress(s, p, l, pos);
        }
    }
}

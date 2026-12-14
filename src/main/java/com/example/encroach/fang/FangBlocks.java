package com.example.encroach.fang;

import com.example.encroach.EncroachMod;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

/**
 * 갱단 4 '굶주린 송곳니' 덫 · 미끼 블록 (12/12 모델 단계). 모델 · 텍스처 · 블록 상태는 tools/mobdocs/gangs/fang_blocks.py 가 만듦 (3면도 소품 그대로).
 * 덫: 밟으면 FangMod.step (발덫 = 피해 + 3초 붙잡힘, 올가미 = 2초 묶임) · 걸린 사람이 우클릭 4번이면 먼저 풀림. 상자: 우클릭하면 FangMod.openCrate (12/12 AI 단계). 부수면 아무것도 안 나옴 · 아이템 없음 (사냥꾼 전용) — 시험: /setblock ~ ~ ~ encroach:hungry_fang_bear_trap
 */
public final class FangBlocks {
    private FangBlocks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);

    private static BlockBehaviour.Properties props(SoundType s, MapColor c) {
        return BlockBehaviour.Properties.of().mapColor(c).noCollission().strength(0.8F).sound(s).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY);
    }
    private static BlockBehaviour.Properties solid(SoundType s, MapColor c, float hard) {
        return BlockBehaviour.Properties.of().mapColor(c).strength(hard).sound(s).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK);
    }
    /** 발덫 · 올가미 · 덫 표시(끈 매듭 막대 · 뼈 무더기) · 고기 미끼 — 테두리 상자는 fang_blocks.py 가 잰 크기 */
    public static final DeferredBlock<Trap> BEAR_TRAP = BLOCKS.register("hungry_fang_bear_trap", () -> new Trap(props(SoundType.CHAIN, MapColor.METAL), true, 1.5, 0, 1.5, 14.5, 3.5, 14.5));
    public static final DeferredBlock<Trap> SNARE = BLOCKS.register("hungry_fang_snare", () -> new Trap(props(SoundType.GRASS, MapColor.WOOD), false, 0, 0, 3, 13.6, 16, 11.4));
    public static final DeferredBlock<Prop> MARKER_KNOT = BLOCKS.register("hungry_fang_marker_knot", () -> new Prop(props(SoundType.WOOD, MapColor.WOOD), 6.5, 0, 6.5, 9.9, 16, 9.5));
    public static final DeferredBlock<Prop> MARKER_BONES = BLOCKS.register("hungry_fang_marker_bones", () -> new Prop(props(SoundType.BONE_BLOCK, MapColor.SAND), 2.4, 0, 4.5, 14, 2.4, 12));
    public static final DeferredBlock<Prop> MEAT_BAIT = BLOCKS.register("hungry_fang_meat_bait", () -> new Prop(props(SoundType.WOOD, MapColor.WOOD), 4.6, 0, 5, 13, 16, 11));
    /** 가짜 보급 (12/12 변경: 미끼 = 가짜 보급 연기) — 상자(단단함, 여는 건 AI 단계) · 연기 기름통(단단함, 회색 신호 연기 · 불씨) */
    public static final DeferredBlock<Crate> FAKE_CRATE = BLOCKS.register("hungry_fang_fake_crate", () -> new Crate(solid(SoundType.WOOD, MapColor.WOOD, 2.0F), 0.6, 0, 1.1, 15.4, 12.6, 14.6));
    public static final DeferredBlock<SmokeDrum> SMOKE_DRUM = BLOCKS.register("hungry_fang_smoke_drum", () -> new SmokeDrum(solid(SoundType.METAL, MapColor.COLOR_ORANGE, 2.5F).lightLevel(s -> 7), 2.6, 0, 2.6, 13.4, 15, 13.4));

    public static void init(IEventBus modBus) { BLOCKS.register(modBus); }

    /** 방향만 있는 소품 블록 (북쪽 기준 상자를 돌려 씀) */
    public static class Prop extends HorizontalDirectionalBlock {
        private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        public Prop(BlockBehaviour.Properties p, double x0, double y0, double z0, double x1, double y1, double z1) {
            super(p);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                double ax0, az0, ax1, az1;
                switch (d) {
                    case EAST -> { ax0 = 16 - z1; az0 = x0; ax1 = 16 - z0; az1 = x1; }
                    case SOUTH -> { ax0 = 16 - x1; az0 = 16 - z1; ax1 = 16 - x0; az1 = 16 - z0; }
                    case WEST -> { ax0 = z0; az0 = 16 - x1; ax1 = z1; az1 = 16 - x0; }
                    default -> { ax0 = x0; az0 = z0; ax1 = x1; az1 = z1; }
                }
                shapes.put(d, Block.box(ax0, y0, az0, ax1, y1, az1));
            }
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        }
        @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new Prop(p, 0, 0, 0, 16, 16, 16)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shapes.get(s.getValue(FACING)); }
    }

    /** 발덫 · 올가미: 밟으면 걸림 (서버) */
    public static class Trap extends Prop {
        final boolean bear;
        public Trap(BlockBehaviour.Properties p, boolean bear, double x0, double y0, double z0, double x1, double y1, double z1) { super(p, x0, y0, z0, x1, y1, z1); this.bear = bear; }
        @Override
        protected void entityInside(BlockState s, net.minecraft.world.level.Level l, BlockPos p, net.minecraft.world.entity.Entity e) {
            if (l instanceof net.minecraft.server.level.ServerLevel sl && e instanceof net.minecraft.world.entity.LivingEntity le && le.isAlive() && le.onGround())
                FangMod.step(sl, p, le, bear);
        }
        @Override
        protected net.minecraft.world.InteractionResult useWithoutItem(BlockState s, net.minecraft.world.level.Level l, BlockPos p, net.minecraft.world.entity.player.Player pl, net.minecraft.world.phys.BlockHitResult hit) {
            if (l instanceof net.minecraft.server.level.ServerLevel sl && FangMod.click(sl, p, pl)) return net.minecraft.world.InteractionResult.SUCCESS;
            return l.isClientSide ? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.PASS;
        }
    }

    /** 가짜 보급 상자: 우클릭하면 처음 한 번 식량 · 생수가 조금 나옴 */
    public static class Crate extends Prop {
        public Crate(BlockBehaviour.Properties p, double x0, double y0, double z0, double x1, double y1, double z1) { super(p, x0, y0, z0, x1, y1, z1); }
        @Override
        protected net.minecraft.world.InteractionResult useWithoutItem(BlockState s, net.minecraft.world.level.Level l, BlockPos p, net.minecraft.world.entity.player.Player pl, net.minecraft.world.phys.BlockHitResult hit) {
            if (l instanceof net.minecraft.server.level.ServerLevel sl) FangMod.openCrate(sl, p, pl);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
    }

    /** 연기 기름통: 진짜 보급 신호탄과 같은 회색 신호 연기(멀리서도 보임)가 오르고, 가까이 가면 불씨 · 그을음 · 탁탁 소리 — 신호탄이 아닌 단서 */
    public static class SmokeDrum extends Prop {
        public SmokeDrum(BlockBehaviour.Properties p, double x0, double y0, double z0, double x1, double y1, double z1) { super(p, x0, y0, z0, x1, y1, z1); }
        @Override
        public void animateTick(BlockState s, net.minecraft.world.level.Level l, BlockPos p, net.minecraft.util.RandomSource r) {
            double x = p.getX() + 0.5, y = p.getY() + 0.95, z = p.getZ() + 0.5;
            l.addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x + (r.nextDouble() - .5) * .3, y, z + (r.nextDouble() - .5) * .3, 0, 0.07, 0);
            if (r.nextInt(3) == 0) l.addParticle(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, x, y, z, 0, 0.03, 0);
            if (r.nextInt(4) == 0) l.addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, x + (r.nextDouble() - .5) * .4, y - 0.1, z + (r.nextDouble() - .5) * .4, 0, 0.01, 0);
            if (r.nextInt(6) == 0) l.addParticle(net.minecraft.core.particles.ParticleTypes.LAVA, x, y, z, 0, 0, 0);   // 튀는 불씨
            if (r.nextInt(12) == 0) l.playLocalSound(x, y, z, net.minecraft.sounds.SoundEvents.CAMPFIRE_CRACKLE, net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 0.8F + r.nextFloat() * 0.3F, false);
        }
    }
}

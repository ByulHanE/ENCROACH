package com.example.encroach.block;

import com.example.encroach.EncroachConfig;
import com.example.encroach.core.EncroachData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** 감염이 땅을 먹어 들어가는 규칙을 한곳에 모았다. */
public final class Infestation {
    /** 지켜지는 곳 (Create 잠식 정화 장치 범위 등, 12/8) — true 면 잠식이 못 번짐 */
    public static java.util.function.BiPredicate<ServerLevel, BlockPos> PROTECTED = (l, p) -> false;

    public static boolean enabled(ServerLevel level) {
        if (!EncroachConfig.SPREAD_ENABLED.get()) return false;
        return EncroachData.get(level.getServer()).phase() >= EncroachConfig.SPREAD_MIN_PHASE.get();
    }

    /** 한 번의 시도가 성공할 확률. 잠식 단계가 오를수록 빨라진다. */
    public static float chance(ServerLevel level) {
        int phase = EncroachData.get(level.getServer()).phase();
        return (float) (EncroachConfig.SPREAD_CHANCE.get() * (1.0 + phase * 0.25));
    }

    public static boolean isInfestedGround(BlockState s) {
        return s.is(ModBlocks.INFESTED_GRASS.get()) || s.is(ModBlocks.INFESTED_DIRT.get());
    }

    /** 감염될 수 있는 땅인가(잔디·흙 종류). */
    public static boolean canInfest(BlockState s) {
        return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL)
                || s.is(Blocks.MYCELIUM) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.DIRT_PATH);
    }

    public static boolean openAbove(ServerLevel level, BlockPos pos) {
        BlockState up = level.getBlockState(pos.above());
        return !up.isSolidRender(level, pos.above());
    }

    /** pos 의 땅을 감염시킨다. 성공하면 true. */
    public static boolean tryConvert(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState s = level.getBlockState(pos);
        if (!canInfest(s) || PROTECTED.test(level, pos)) return false;
        boolean open = openAbove(level, pos);
        level.setBlockAndUpdate(pos, (open ? ModBlocks.INFESTED_GRASS : ModBlocks.INFESTED_DIRT).get().defaultBlockState());
        if (open) corruptPlant(level, pos.above(), random);
        return true;
    }

    /** 감염 지역 장식(식물·혹·웅덩이)인가. */
    public static boolean isDecor(BlockState s) {
        return s.getBlock() instanceof InfestedPlantBlock || s.getBlock() instanceof SporeBloomBlock || s.getBlock() instanceof PusPuddleBlock
                || s.getBlock() instanceof InfestedEggBlock;
    }

    /** center 주변(가로 반경 r, 위아래 1칸)에서 조건에 맞는 블록 수. */
    private static int count(ServerLevel level, BlockPos center, int r, java.util.function.Predicate<BlockState> test) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -1, -r), center.offset(r, 1, r))) if (test.test(level.getBlockState(p))) n++;
        return n;
    }

    /** 위에 있던 풀·꽃은 대부분 말라 없어지고, 일부만 감염 식물로 변한다(빽빽하게 덮지 않음). */
    public static void corruptPlant(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState s = level.getBlockState(pos);
        if (s.isAir() || isDecor(s)) return;
        boolean plant = s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.DEAD_BUSH) || s.is(BlockTags.SMALL_FLOWERS)
                || (s.getBlock() instanceof DoublePlantBlock);
        if (!plant) return;
        if (s.getBlock() instanceof DoublePlantBlock) {
            BlockPos low = s.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
            level.setBlock(low.above(), Blocks.AIR.defaultBlockState(), 2 | 16);
            level.setBlock(low, Blocks.AIR.defaultBlockState(), 2 | 16);
            pos = low;
        } else {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
        }
        // 원래 식물 자리 중 일부에서만 감염 식물이 군락의 씨앗이 된다
        if (random.nextInt(6) == 0 && count(level, pos, 5, Infestation::isDecor) == 0) {
            BlockState put = random.nextInt(3) == 0 ? ModBlocks.TENDRIL_GRASS.get().defaultBlockState() : ModBlocks.FLESH_GRASS.get().defaultBlockState();
            if (put.canSurvive(level, pos)) level.setBlockAndUpdate(pos, put);
        }
    }

    /**
     * 감염된 잔디 위 빈 칸의 장식. 바닥 전체를 덮지 않고 '군데군데 무리'를 이룬다:
     *  - 이미 있는 무리 옆이면 가끔 한 포기씩 자라 무리가 커진다(무리당 3~4개, 무리끼리는 5칸 이상 떨어짐)
     *  - 주변이 비어 있으면 아주 드물게 새 무리가 시작된다
     *  - 포자 꽃과 고름 웅덩이는 서로 멀리 떨어져 하나씩만 생긴다
     */
    public static void decorate(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState here = level.getBlockState(pos);
        if (!here.isAir()) { corruptPlant(level, pos, random); return; }
        int near = count(level, pos, 1, Infestation::isDecor);
        int group = count(level, pos, 2, Infestation::isDecor);
        BlockState put = null;
        if (near > 0 && count(level, pos, 3, Infestation::isDecor) < 4) {
            if (random.nextFloat() < 0.3f) {                                   // 무리 키우기
                boolean puddle = count(level, pos, 1, b -> b.getBlock() instanceof PusPuddleBlock) > 0;
                boolean eggs = count(level, pos, 1, b -> b.getBlock() instanceof InfestedEggBlock) > 0;
                int r = random.nextInt(100);
                if (eggs && r < 55) put = ModBlocks.INFESTED_EGG.get().defaultBlockState();          // 알 무리(2~4개)
                else if (puddle && r < 45) put = ModBlocks.PUS_PUDDLE.get().defaultBlockState();
                else if (r < 50) put = ModBlocks.FLESH_GRASS.get().defaultBlockState();
                else if (r < 78) put = ModBlocks.TENDRIL_GRASS.get().defaultBlockState();
                else put = ModBlocks.BIOMASS_LUMP.get().defaultBlockState();
            }
        } else if (group == 0 && random.nextInt(40) == 0 && count(level, pos, 5, Infestation::isDecor) == 0) {
            int r = random.nextInt(100);                                        // 새 무리의 씨앗
            if (r < 12) {
                if (count(level, pos, 8, b -> b.getBlock() instanceof SporeBloomBlock) == 0) put = ModBlocks.SPORE_BLOOM.get().defaultBlockState();
            } else if (r < 24) {
                if (count(level, pos, 6, b -> b.getBlock() instanceof PusPuddleBlock) == 0) put = ModBlocks.PUS_PUDDLE.get().defaultBlockState();
            } else if (r < 34) {
                if (count(level, pos, 7, b -> b.getBlock() instanceof InfestedEggBlock) == 0) put = ModBlocks.INFESTED_EGG.get().defaultBlockState();
            } else if (r < 60) put = ModBlocks.FLESH_GRASS.get().defaultBlockState();
            else if (r < 80) put = ModBlocks.BIOMASS_LUMP.get().defaultBlockState();
            else put = ModBlocks.TENDRIL_GRASS.get().defaultBlockState();
        }
        if (put != null && put.canSurvive(level, pos)) level.setBlockAndUpdate(pos, put);
    }

    /** 감염체가 서 있는 땅이나 감염체가 태어난 자리를 감염시킨다. */
    public static void seed(ServerLevel level, BlockPos center, int radius, RandomSource random) {
        if (!enabled(level)) return;
        for (int i = 0; i < 1 + radius * radius * 2; i++) {
            BlockPos p = center.offset(random.nextInt(radius * 2 + 1) - radius, random.nextInt(3) - 1, random.nextInt(radius * 2 + 1) - radius);
            tryConvert(level, p, random);
        }
    }

    private Infestation() {}
}

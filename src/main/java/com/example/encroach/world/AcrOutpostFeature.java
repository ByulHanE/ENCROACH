package com.example.encroach.world;

import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.PmcSpawns;
import com.example.encroach.entity.npc.PmcSquad;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.List;

/**
 * ACR 전초기지: 월드가 만들어질 때 드물게 생기는 11×11 바리케이드 야영지.
 * 콘크리트 방벽(+철창) · 모서리 감시탑(저격수 자리) · 가운데 흰 천막(실험 장비, 보급 통) · 랜턴 · 출입구 두 곳.
 * 대원 4~6명이 상주하며 기지 둘레를 지킴 (멀리 가도 사라지지 않음).
 */
public class AcrOutpostFeature extends Feature<NoneFeatureConfiguration> {
    public AcrOutpostFeature(Codec<NoneFeatureConfiguration> codec) { super(codec); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level(); RandomSource r = ctx.random();
        BlockPos o = ctx.origin();
        int y0 = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ());
        // 평평한지, 물 위가 아닌지
        int min = 999, max = -999;
        for (int dx = -5; dx <= 5; dx += 5) for (int dz = -5; dz <= 5; dz += 5) {
            int y = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX() + dx, o.getZ() + dz);
            min = Math.min(min, y); max = Math.max(max, y);
            if (!l.getBlockState(new BlockPos(o.getX() + dx, y - 1, o.getZ() + dz)).getFluidState().isEmpty()) return false;
        }
        if (max - min > 3) return false;
        BlockPos c = new BlockPos(o.getX(), y0, o.getZ());
        BlockState floor = Blocks.GRAVEL.defaultBlockState(), wall = Blocks.GRAY_CONCRETE.defaultBlockState();
        BlockState chain = com.example.encroach.block.prop.Props2.CHAIN_LINK_FENCE.get().defaultBlockState(), barbed = com.example.encroach.block.prop.Props2.BARBED_WIRE.get().defaultBlockState();
        java.util.List<BlockPos> links = new java.util.ArrayList<>();
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            BlockPos f = c.offset(dx, -1, dz);
            l.setBlock(f, r.nextInt(4) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : floor, 2);
            for (int k = 1; k <= 3; k++) l.setBlock(f.below(k), Blocks.DIRT.defaultBlockState(), 2);          // 아래를 채움
            for (int h = 0; h <= 6; h++) l.setBlock(c.offset(dx, h, dz), Blocks.AIR.defaultBlockState(), 2);    // 위를 비움
            boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
            boolean gate = (Math.abs(dx) <= 1 && Math.abs(dz) == 5);
            if (edge && !gate) {                                                   // v4 5단계: 낮은 콘크리트 벽 + 철망 + 가시철선 (이음은 아래에서 풂)
                l.setBlock(c.offset(dx, 0, dz), wall, 2);
                l.setBlock(c.offset(dx, 1, dz), chain, 2);
                l.setBlock(c.offset(dx, 2, dz), barbed, 2);
                links.add(c.offset(dx, 1, dz)); links.add(c.offset(dx, 2, dz));
            }
        }
        for (BlockPos q : links) l.setBlock(q, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(l.getBlockState(q), l, q), 2);
        // 모서리 감시탑 (북동)
        BlockPos tw = c.offset(4, 0, -4);
        for (int h = 0; h < 5; h++) for (int[] k : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) l.setBlock(tw.offset(k[0], h, k[1]), com.example.encroach.block.build.BuildBlocks.STEEL_PLATE.get().defaultBlockState(), 2);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) l.setBlock(tw.offset(dx, 5, dz), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 2);
        for (int h = 0; h < 5; h++) l.setBlock(tw.offset(0, h, 1), Blocks.LADDER.defaultBlockState(), 2);
        l.setBlock(tw.offset(0, 6, 0), Blocks.LANTERN.defaultBlockState(), 2);
        // 가운데 흰 천막 + 실험 장비
        for (int dx = -2; dx <= 2; dx++) for (int dz = -1; dz <= 2; dz++) {
            boolean side = Math.abs(dx) == 2;
            if (side) { l.setBlock(c.offset(dx, 0, dz), Blocks.WHITE_WOOL.defaultBlockState(), 2); l.setBlock(c.offset(dx, 1, dz), Blocks.WHITE_WOOL.defaultBlockState(), 2); }
            l.setBlock(c.offset(dx, 2, dz), (dx == 0 ? Blocks.CYAN_WOOL : Blocks.WHITE_WOOL).defaultBlockState(), 2);
        }
        // (양조기 자리 = 빈 칸 · 12/13 바닐라 양조기 제거)
        l.setBlock(c.offset(1, 0, 2), com.example.encroach.block.prop.Props.SUPPLY_CRATE.get().defaultBlockState(), 2);
        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(l, r, c.offset(1, 0, 2), PmcSpawns.SUPPLY);
        l.setBlock(c.offset(0, 0, 2), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
        l.setBlock(c.offset(0, 1, 2), Blocks.CYAN_CONCRETE.defaultBlockState(), 2);                           // 아르케 표식 기둥
        for (int[] k : new int[][]{{-4, 4}, {4, 4}, {-4, -4}}) l.setBlock(c.offset(k[0], 0, k[1]), Blocks.LANTERN.defaultBlockState(), 2);
        l.setBlock(c.offset(-3, 0, -3), com.example.encroach.block.prop.Props.SUPPLY_CRATE.get().defaultBlockState(), 2);
        l.setBlock(c.offset(-3, 0, -2), com.example.encroach.block.prop.Props.SUPPLY_CRATE.get().defaultBlockState(), 2);
        l.setBlock(c.offset(-3, 1, -3), Blocks.HAY_BLOCK.defaultBlockState(), 2);
        // 상주 대원
        List<PmcEntity> sq = PmcSpawns.spawnSquad(l, c, 4 + r.nextInt(3), true, r.nextBoolean(), r);
        for (PmcEntity e : sq) { e.setHome(c); }
        if (!sq.isEmpty()) { PmcEntity s = sq.stream().filter(e -> e.role == PmcEntity.Role.SNIPER).findFirst().orElse(null);
            if (s != null) s.moveTo(tw.getX() + 0.5, tw.getY() + 6, tw.getZ() + 0.5, 0, 0); }
        PmcSquad.assign(sq, c);
        for (PmcEntity e : sq) l.addFreshEntityWithPassengers(e);
        return true;
    }
}

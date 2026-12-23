package com.example.encroach.world;

import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.PmcSquad;
import com.example.encroach.entity.npc.StateSpawns;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * 국가 방역 검문소: 15×9 아스팔트(검은 콘크리트 가루 무늬) 통로를 가로지르는 차단선.
 * 콘크리트 방호벽 두 줄(가운데만 열림) · 흰 초소(유리창·지붕등) · 주황 꼬깔 · 모래주머니 둔덕(기관총 자리) · 깃대.
 * 경찰 2명 + 방역군 2~3명이 상주하고, 통과를 기다리는 피난민 2~4명이 서성임.
 */
public class CheckpointFeature extends Feature<NoneFeatureConfiguration> {
    public CheckpointFeature(Codec<NoneFeatureConfiguration> codec) { super(codec); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level(); RandomSource r = ctx.random();
        BlockPos o = ctx.origin();
        int min = 999, max = -999;
        for (int dx = -7; dx <= 7; dx += 7) for (int dz = -4; dz <= 4; dz += 4) {
            int y = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX() + dx, o.getZ() + dz);
            min = Math.min(min, y); max = Math.max(max, y);
            if (!l.getBlockState(new BlockPos(o.getX() + dx, y - 1, o.getZ() + dz)).getFluidState().isEmpty()) return false;
        }
        if (max - min > 3) return false;
        BlockPos c = new BlockPos(o.getX(), l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ()), o.getZ());
        BlockState road = Blocks.GRAY_CONCRETE_POWDER.defaultBlockState(), line = Blocks.YELLOW_CONCRETE.defaultBlockState();
        BlockState barrier = Blocks.SMOOTH_STONE.defaultBlockState(), barrierTop = Blocks.SMOOTH_STONE_SLAB.defaultBlockState();
        BlockState sand = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), sandTop = Blocks.SANDSTONE_SLAB.defaultBlockState();
        // 바닥 (x 방향 도로)
        for (int dx = -7; dx <= 7; dx++) for (int dz = -4; dz <= 4; dz++) {
            BlockPos f = c.offset(dx, -1, dz);
            boolean shoulder = Math.abs(dz) == 4;
            l.setBlock(f, shoulder ? Blocks.GRAVEL.defaultBlockState() : dz == 0 && dx % 3 != 0 ? line : r.nextInt(6) == 0 ? Blocks.GRAY_CONCRETE.defaultBlockState() : road, 2);
            for (int k = 1; k <= 3; k++) l.setBlock(f.below(k), Blocks.DIRT.defaultBlockState(), 2);
            for (int h = 0; h <= 5; h++) l.setBlock(c.offset(dx, h, dz), Blocks.AIR.defaultBlockState(), 2);
        }
        // 차단선 두 줄 (x = -2, +2), 가운데(dz -1..1)만 열림, 그 자리에 꼬깔
        for (int bx : new int[]{-2, 2}) for (int dz = -4; dz <= 4; dz++) {
            if (Math.abs(dz) <= 1) { if (dz != 0) l.setBlock(c.offset(bx, 0, dz), Blocks.ORANGE_CONCRETE.defaultBlockState(), 2); continue; }
            l.setBlock(c.offset(bx, 0, dz), barrier, 2);
            l.setBlock(c.offset(bx, 1, dz), barrierTop, 2);
        }
        // 꼬깔 줄 (진입로 가장자리)
        for (int dx : new int[]{-6, -4, 4, 6}) for (int dz : new int[]{-2, 2}) l.setBlock(c.offset(dx, 0, dz), Blocks.ORANGE_CONCRETE.defaultBlockState(), 2);
        // 초소 (북쪽 갓길 안쪽, 3×3)
        BlockPos b = c.offset(0, 0, -3);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 0; dz++) for (int h = 0; h <= 2; h++) {
            boolean wall = Math.abs(dx) == 1 || dz == -1;
            BlockState st = h == 2 ? Blocks.WHITE_CONCRETE.defaultBlockState()
                    : wall ? (h == 1 ? Blocks.GLASS_PANE.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState()) : Blocks.AIR.defaultBlockState();
            l.setBlock(b.offset(dx, h, dz), st, 2);
        }
        l.setBlock(b.offset(0, 3, -1), Blocks.REDSTONE_LAMP.defaultBlockState(), 2);
        l.setBlock(b.offset(0, 3, 0), Blocks.BLUE_CONCRETE.defaultBlockState(), 2);
        l.setBlock(b.offset(1, 0, 1), Blocks.LANTERN.defaultBlockState(), 2);
        l.setBlock(b.offset(-1, 0, 1), com.example.encroach.block.ModBlocks.QUEST_TERMINAL.get().defaultBlockState()
                .setValue(com.example.encroach.block.QuestTerminalBlock.FACING, net.minecraft.core.Direction.SOUTH), 2);   // 방역 단말기 (의뢰)
        // 모래주머니 둔덕 (남쪽, 기관총 자리)
        BlockPos s = c.offset(4, 0, 3);
        for (int dx = -1; dx <= 1; dx++) { l.setBlock(s.offset(dx, 0, 0), sand, 2); l.setBlock(s.offset(dx, 1, 0), sandTop, 2); }
        l.setBlock(s.offset(-2, 0, -1), sand, 2); l.setBlock(s.offset(2, 0, -1), sand, 2);
        // 깃대: 흰 바탕 + 파랑 띠
        BlockPos fl = c.offset(-5, 0, -4);
        for (int h = 0; h < 5; h++) l.setBlock(fl.offset(0, h, 0), Blocks.IRON_BARS.defaultBlockState(), 2);
        l.setBlock(fl.offset(1, 4, 0), Blocks.WHITE_WOOL.defaultBlockState(), 2);
        l.setBlock(fl.offset(2, 4, 0), Blocks.WHITE_WOOL.defaultBlockState(), 2);
        l.setBlock(fl.offset(1, 3, 0), Blocks.BLUE_WOOL.defaultBlockState(), 2);
        l.setBlock(fl.offset(2, 3, 0), Blocks.BLUE_WOOL.defaultBlockState(), 2);
        // 상주 인원
        List<PmcEntity.Role> rs = new ArrayList<>(List.of(PmcEntity.Role.POLICE, PmcEntity.Role.POLICE, PmcEntity.Role.SOLDIER, PmcEntity.Role.SOLDIER_MG));
        if (r.nextBoolean()) rs.add(PmcEntity.Role.SOLDIER);
        List<PmcEntity> guards = StateSpawns.spawn(l, c, r, rs, 3);
        for (PmcEntity e : guards) {
            e.setHome(c);
            if (e.role == PmcEntity.Role.SOLDIER_MG) e.moveTo(s.getX() + 0.5, s.getY(), s.getZ() - 0.5, 180, 0);
        }
        PmcSquad.assign(guards, c);
        for (PmcEntity e : guards) l.addFreshEntityWithPassengers(e);
        for (PmcEntity e : StateSpawns.spawn(l, c.offset(-5, 0, 0), r, StateSpawns.roles(PmcEntity.Role.CITIZEN, 2 + r.nextInt(3)), 2)) {
            e.setHome(c.offset(-5, 0, 0));
            l.addFreshEntityWithPassengers(e);
        }
        return true;
    }
}

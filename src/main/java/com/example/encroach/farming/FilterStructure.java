package com.example.encroach.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * 정수 필터 큰 구조물 (12/7 · 3차) — 가로 3 · 깊이 2 · 높이 2 칸 (12칸).
 * 주 블록(톱니 · 물 탱크 · 그림) = 앞줄 가운데 맨 아래. 나머지 11칸 = 보이지 않는 자리 블록(FilterPartBlock) — 부수면 구조물 전체가 부서짐.
 * 앞(FACING)은 놓은 사람 쪽. 지역 좌표: lx −1~1 (오른쪽 +), lz 0~1 (뒤 +), ly 0~1.
 */
public final class FilterStructure {
    private FilterStructure() {}

    /** 자리 번호 0~10 → 지역 좌표 (주 블록 0,0,0 제외) */
    static final int[][] PARTS;
    static {
        List<int[]> l = new ArrayList<>();
        for (int ly = 0; ly <= 1; ly++) for (int lz = 0; lz <= 1; lz++) for (int lx = -1; lx <= 1; lx++)
            if (!(lx == 0 && ly == 0 && lz == 0)) l.add(new int[]{lx, ly, lz});
        PARTS = l.toArray(new int[0][]);
    }
    public static int count() { return PARTS.length; }

    // ---- 정해진 연결 자리 (12/9 · 62, Create 가 있을 때): 톱니바퀴 = 주 블록 바로 앞 칸 · 물 넣는 곳 = 왼쪽 원수 탱크 위 · 맑은 물 나오는 곳 = 오른쪽 앞 꼭지
    /** 원수 넣는 곳: 왼쪽 앞 위칸 (lx −1 · ly 1 · lz 0) 의 윗면 — 유체 파이프 · 펌프를 위에서 꽂음 */
    public static final int INLET_PART = 5;
    public static final Direction INLET_FACE = Direction.UP;
    /** 맑은 물 나오는 곳: 오른쪽 앞 아래칸 (lx 1 · ly 0 · lz 0) 의 앞면 (꼭지) */
    public static final int OUTLET_PART = 1;
    public static boolean isInlet(int part, Direction side) { return part == INLET_PART && side == INLET_FACE; }
    public static boolean isOutlet(int part, Direction side, Direction facing) { return part == OUTLET_PART && side == facing; }

    static BlockPos offset(BlockPos master, Direction facing, int[] p) {
        Direction right = facing.getClockWise(), back = facing.getOpposite();
        return master.relative(right, p[0]).above(p[1]).relative(back, p[2]);
    }
    public static BlockPos partPos(BlockPos master, Direction facing, int part) { return offset(master, facing, PARTS[part]); }
    public static BlockPos master(BlockPos partPos, Direction facing, int part) {
        int[] p = PARTS[part];
        Direction right = facing.getClockWise(), back = facing.getOpposite();
        return partPos.relative(right, -p[0]).below(p[1]).relative(back, -p[2]);
    }
    public static List<BlockPos> all(BlockPos master, Direction facing) {
        List<BlockPos> l = new ArrayList<>(); l.add(master);
        for (int[] p : PARTS) l.add(offset(master, facing, p));
        return l;
    }

    /** 놓을 자리가 모두 비었는가 (풀 · 물 같은 바뀔 수 있는 블록은 괜찮음) */
    public static boolean canPlace(LevelAccessor l, BlockPos master, Direction facing) {
        for (int[] p : PARTS) {
            BlockPos q = offset(master, facing, p);
            if (l.isOutsideBuildHeight(q) || !l.getBlockState(q).canBeReplaced()) return false;
        }
        return true;
    }

    public static void placeParts(Level l, BlockPos master, Direction facing) {
        Block part = Farming.FILTER_PART.get();
        for (int i = 0; i < PARTS.length; i++)
            l.setBlock(offset(master, facing, PARTS[i]), part.defaultBlockState().setValue(FilterPartBlock.FACING, facing).setValue(FilterPartBlock.PART, i), 3);
    }

    public static void removeParts(Level l, BlockPos master, Direction facing) {
        for (int i = 0; i < PARTS.length; i++) {
            BlockPos q = offset(master, facing, PARTS[i]);
            BlockState s = l.getBlockState(q);
            if (s.is(Farming.FILTER_PART.get()) && s.getValue(FilterPartBlock.PART) == i && s.getValue(FilterPartBlock.FACING) == facing) l.removeBlock(q, false);
        }
    }

    /** 예전(한 칸) 정수 필터 · 자리 칸이 빠진 구조물: 자리가 비었으면 칸을 채우고, 막혀 있으면 주 블록을 아이템으로 떨굼 (12/7 · 3차) */
    public static void ensure(Level l, BlockPos master, Direction facing) {
        boolean whole = true;
        for (int i = 0; i < PARTS.length; i++) {
            BlockState s = l.getBlockState(offset(master, facing, PARTS[i]));
            if (!(s.is(Farming.FILTER_PART.get()) && s.getValue(FilterPartBlock.PART) == i && s.getValue(FilterPartBlock.FACING) == facing)) { whole = false; break; }
        }
        if (whole) return;
        boolean free = true;
        for (int i = 0; i < PARTS.length && free; i++) {
            BlockPos q = offset(master, facing, PARTS[i]); BlockState s = l.getBlockState(q);
            if (!(s.canBeReplaced() || s.is(Farming.FILTER_PART.get())) || l.isOutsideBuildHeight(q)) free = false;
        }
        if (free) placeParts(l, master, facing);
        else l.destroyBlock(master, true);
    }

    /** 구조물 어느 칸이든 옆 · 아래에 물 블록이 닿아 있는가 (Create 가 없을 때 · 있을 때 탱크 대신) */
    public static boolean touchesWater(LevelAccessor l, BlockPos master, Direction facing) {
        for (BlockPos q : all(master, facing)) if (PurifierBlock.watered(l, q)) return true;
        return false;
    }
}

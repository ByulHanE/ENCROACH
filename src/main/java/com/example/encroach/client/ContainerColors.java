package com.example.encroach.client;

import com.example.encroach.block.prop.MultiPropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** 해상 컨테이너 색: 컨테이너 하나(원점 칸)마다 같은 색 — 텍스처 하나를 칠해서 8색 (빛바랜 화물 색) */
public final class ContainerColors {
    private ContainerColors() {}
    public static final int[] C = {0x9a3a2c, 0x2c4a7a, 0xc0702c, 0x3a6e4a, 0x2a7a84, 0xc8a234, 0xb8b8b0, 0x6e4c34};
    public static int of(BlockState s, BlockPos pos, int tint) {
        if (tint != 0) return -1;
        if (pos == null || !(s.getBlock() instanceof MultiPropBlock mb)) return 0xFF000000 | C[0];
        BlockPos o = mb.originOf(pos, s);
        int h = o.getX() * 73856093 ^ o.getY() * 19349663 ^ o.getZ() * 83492791;
        h ^= h >>> 13; h *= 0x5bd1e995; h ^= h >>> 15;
        return 0xFF000000 | C[(h & 0x7fffffff) % C.length];
    }
}

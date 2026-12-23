package com.example.encroach.world.city;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 설계도 팔레트 번호 → 실제 블록 상태 (처음 한 번 해석해 둠) */
public final class CityBlocks {
    private CityBlocks() {}
    private static BlockState[] states;

    public static BlockState get(short id) {
        BlockState[] s = states;
        if (s == null) s = init();
        return id >= 0 && id < s.length && s[id] != null ? s[id] : Blocks.AIR.defaultBlockState();
    }

    private static synchronized BlockState[] init() {
        if (states != null) return states;
        BlockState[] s = new BlockState[Pal.count()];
        for (int i = 0; i < s.length; i++) {
            String n = Pal.NAME[i];
            if (n == null) continue;
            try {
                s[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), n, false).blockState();
            } catch (Exception e) {
                String fb = Pal.FALLBACK[i];
                if (fb != null) {                                             // 다른 모드(Create)가 없을 때 대신할 블록
                    try { s[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), fb, false).blockState(); continue; } catch (Exception ignored) {}
                }
                s[i] = Blocks.STONE.defaultBlockState();
                org.slf4j.LoggerFactory.getLogger("encroach").warn("city palette: bad block {}", n);
            }
        }
        boolean[] lk = new boolean[s.length];
        for (int i = 0; i < s.length; i++) if (s[i] != null) {
            net.minecraft.world.level.block.Block b = s[i].getBlock();
            lk[i] = b instanceof com.example.encroach.block.prop.LinkFenceBlock || b instanceof com.example.encroach.block.prop.ChainLinkFenceBlock;
        }
        LINK = lk;
        states = s;
        return s;
    }

    /** v4 5단계: 이웃에 따라 이음이 정해지는 담장 블록인지 (생성기가 놓을 때 옆·대각선을 보고 상태를 풂) */
    private static boolean[] LINK;
    public static boolean isLink(short id) { if (states == null) init(); return id >= 0 && id < LINK.length && LINK[id]; }

    /**
     * 연결 담장 상태 풀기. ids(dx, dy, dz) = 이웃 칸 팔레트 번호.
     */
    public static BlockState link(short id, int x, int y, int z, java.util.function.IntUnaryOperator unused, Nb nb) {
        BlockState base = get(id);
        net.minecraft.world.level.block.Block b = base.getBlock();
        com.example.encroach.block.prop.LinkFenceBlock.Look look = (dx, dy, dz) -> {
            BlockState o = get(nb.at(dx, dy, dz));
            if (o.getBlock() == b) return 1;
            if (dy == 0 && (dx == 0) != (dz == 0)) {
                net.minecraft.core.Direction d = dx > 0 ? net.minecraft.core.Direction.WEST : dx < 0 ? net.minecraft.core.Direction.EAST : dz > 0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.SOUTH;
                if (o.isFaceSturdy(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO, d)) return 2;
            }
            return 0;
        };
        if (b instanceof com.example.encroach.block.prop.LinkFenceBlock lf)
            return com.example.encroach.block.prop.LinkFenceBlock.resolve(base, look, x, z, lf.postEvery(), lf.solidLink());
        // 철망 담장 (철창형): 옆 네 칸만
        boolean n = look.at(0, 0, -1) > 0, e = look.at(1, 0, 0) > 0, so = look.at(0, 0, 1) > 0, w = look.at(-1, 0, 0) > 0;
        BlockState st = base.setValue(com.example.encroach.block.prop.ChainLinkFenceBlock.NORTH, n).setValue(com.example.encroach.block.prop.ChainLinkFenceBlock.EAST, e)
                .setValue(com.example.encroach.block.prop.ChainLinkFenceBlock.SOUTH, so).setValue(com.example.encroach.block.prop.ChainLinkFenceBlock.WEST, w)
                .setValue(com.example.encroach.block.prop.ChainLinkFenceBlock.TOP, look.at(0, 1, 0) != 1);
        return st.setValue(com.example.encroach.block.prop.ChainLinkFenceBlock.POST, com.example.encroach.block.prop.ChainLinkFenceBlock.needsPost(st, new net.minecraft.core.BlockPos(x, y, z)));
    }
    public interface Nb { short at(int dx, int dy, int dz); }
}

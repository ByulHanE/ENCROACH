package com.example.encroach.block.prop;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v4 5단계 (요구 #131): 오리지날 연결 담장 — 옆 칸(북·동·남·서)뿐 아니라 대각선 칸에도 이어져서
 * 비스듬한 길(고속도로 가드레일 등)도 끊기지 않고 한 줄로 이어짐.
 *  - 이음: 같은 블록이면 잇고, (가드레일 말고는) 단단한 블록 면에도 붙음. 대각선은 그 사이 두 옆 칸이 모두 비었을 때만.
 *  - POST: 곧은 줄이 아니면(꺾임·끝·갈림) 기둥, 곧은 줄도 일정 간격마다 기둥.
 *  - TOP: 위에 같은 블록이 없음 → 맨 위 손잡이·창끝·마개 등.
 * 종류: RAILING 보행 난간 / IRON 장식 철제 담장 / GUARD 고속도로 W빔 가드레일 / BARBED 가시철선 / RAZOR 윤형 철조망.
 * 가시철선·철조망은 지나가면 느려지고 다침.
 */
public class LinkFenceBlock extends Block {
    public enum Kind { RAILING, IRON, GUARD, BARBED, RAZOR }
    public static final BooleanProperty NORTH = BooleanProperty.create("north"), EAST = BooleanProperty.create("east"),
            SOUTH = BooleanProperty.create("south"), WEST = BooleanProperty.create("west"),
            NE = BooleanProperty.create("northeast"), SE = BooleanProperty.create("southeast"),
            SW = BooleanProperty.create("southwest"), NW = BooleanProperty.create("northwest"),
            POST = BooleanProperty.create("post"), TOP = BooleanProperty.create("top");
    public static final MapCodec<LinkFenceBlock> CODEC = simpleCodec(p -> new LinkFenceBlock(p, Kind.RAILING));

    public final Kind kind;
    final Map<Integer, VoxelShape> outline = new ConcurrentHashMap<>(), collide = new ConcurrentHashMap<>();

    public LinkFenceBlock(Properties p, Kind kind) {
        super(p);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
                .setValue(NE, false).setValue(SE, false).setValue(SW, false).setValue(NW, false).setValue(POST, true).setValue(TOP, true));
    }

    @Override protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(NORTH, EAST, SOUTH, WEST, NE, SE, SW, NW, POST, TOP); }

    // ------------------------------------------------------------------ 이음 계산 (생성기와 게임이 같은 규칙)
    /** 이웃 확인: dx, dy, dz 칸이 무엇인지 — 0 없음, 1 같은 블록, 2 단단한 면 */
    public interface Look { int at(int dx, int dy, int dz); }

    /** 이웃 정보로 상태를 정함. x, z = 세계 좌표 (기둥 간격용) */
    public static BlockState resolve(BlockState s, Look l, int x, int z, int postEvery, boolean solidLink) {
        boolean n = link(l.at(0, 0, -1), solidLink), e = link(l.at(1, 0, 0), solidLink), so = link(l.at(0, 0, 1), solidLink), w = link(l.at(-1, 0, 0), solidLink);
        boolean sn = l.at(0, 0, -1) == 1, se = l.at(1, 0, 0) == 1, ss = l.at(0, 0, 1) == 1, sw = l.at(-1, 0, 0) == 1;
        boolean ne = !sn && !se && l.at(1, 0, -1) == 1, sE = !ss && !se && l.at(1, 0, 1) == 1, sW = !ss && !sw && l.at(-1, 0, 1) == 1, nw = !sn && !sw && l.at(-1, 0, -1) == 1;
        int cnt = (n ? 1 : 0) + (e ? 1 : 0) + (so ? 1 : 0) + (w ? 1 : 0) + (ne ? 1 : 0) + (sE ? 1 : 0) + (sW ? 1 : 0) + (nw ? 1 : 0);
        boolean post;
        if (cnt == 2 && n && so) post = Math.floorMod(z, postEvery) == 0;
        else if (cnt == 2 && e && w) post = Math.floorMod(x, postEvery) == 0;
        else if (cnt == 2 && ((ne && sW) || (nw && sE))) post = Math.floorMod(x, postEvery) == 0;
        else if (cnt == 2 && ((n || so) && (ne || nw || sE || sW) || (e || w) && (ne || nw || sE || sW))) post = Math.floorMod(x + z, postEvery) == 0;   // 완만한 꺾임 (곧은 줄 ↔ 대각선)
        else post = true;
        boolean top = l.at(0, 1, 0) != 1;
        if (s.hasProperty(NE)) s = s.setValue(NE, ne).setValue(SE, sE).setValue(SW, sW).setValue(NW, nw);
        return s.setValue(NORTH, n).setValue(EAST, e).setValue(SOUTH, so).setValue(WEST, w).setValue(POST, post).setValue(TOP, top);
    }
    static boolean link(int v, boolean solid) { return v == 1 || (solid && v == 2); }

    public int postEvery() { return kind == Kind.GUARD ? 2 : kind == Kind.IRON ? 3 : 4; }
    public boolean solidLink() { return kind != Kind.GUARD; }

    BlockState refresh(BlockState s, BlockGetter g, BlockPos p) {
        Look l = (dx, dy, dz) -> {
            BlockPos q = p.offset(dx, dy, dz);
            BlockState o = g.getBlockState(q);
            if (o.getBlock() == this) return 1;
            if (dy == 0 && (dx == 0) != (dz == 0)) {
                Direction d = dx > 0 ? Direction.WEST : dx < 0 ? Direction.EAST : dz > 0 ? Direction.NORTH : Direction.SOUTH;
                if (o.isFaceSturdy(g, q, d)) return 2;
            }
            return 0;
        };
        return resolve(s, l, p.getX(), p.getZ(), postEvery(), solidLink());
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return refresh(defaultBlockState(), ctx.getLevel(), ctx.getClickedPos()); }

    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) { return refresh(s, l, p); }

    // ------------------------------------------------------------------ 모양
    static int key(BlockState s) {
        int k = 0;
        BooleanProperty[] ps = {NORTH, EAST, SOUTH, WEST, NE, SE, SW, NW, POST, TOP};
        for (int i = 0; i < ps.length; i++) if (s.getValue(ps[i])) k |= 1 << i;
        return k;
    }
    VoxelShape build(BlockState s, double hgt) {
        double r = kind == Kind.GUARD ? 1.5 : kind == Kind.RAZOR ? 5 : 1.5;
        double h = hgt;
        VoxelShape sh = s.getValue(POST) || kind == Kind.RAZOR ? Block.box(8 - r, 0, 8 - r, 8 + r, h, 8 + r) : Shapes.empty();
        double a = kind == Kind.RAZOR ? 5 : 1.2;
        if (s.getValue(NORTH)) sh = Shapes.join(sh, Block.box(8 - a, 0, 0, 8 + a, h, 8), BooleanOp.OR);
        if (s.getValue(SOUTH)) sh = Shapes.join(sh, Block.box(8 - a, 0, 8, 8 + a, h, 16), BooleanOp.OR);
        if (s.getValue(EAST)) sh = Shapes.join(sh, Block.box(8, 0, 8 - a, 16, h, 8 + a), BooleanOp.OR);
        if (s.getValue(WEST)) sh = Shapes.join(sh, Block.box(0, 0, 8 - a, 8, h, 8 + a), BooleanOp.OR);
        // 대각선: 작은 상자 셋으로 계단처럼
        int[][] dg = {{1, -1}, {1, 1}, {-1, 1}, {-1, -1}};
        BooleanProperty[] dp = {NE, SE, SW, NW};
        for (int i = 0; i < 4; i++) if (s.getValue(dp[i])) for (int k = 1; k <= 3; k++) {
            double cx = 8 + dg[i][0] * k * 2.6, cz = 8 + dg[i][1] * k * 2.6, b = Math.max(1.6, a);
            sh = Shapes.join(sh, Block.box(Math.max(0, cx - b), 0, Math.max(0, cz - b), Math.min(16, cx + b), h, Math.min(16, cz + b)), BooleanOp.OR);
        }
        return sh.isEmpty() ? Block.box(7, 0, 7, 9, h, 9) : sh;
    }
    double height() { return switch (kind) { case GUARD -> 13; case BARBED -> 14; case RAZOR -> 12; default -> 16; }; }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return outline.computeIfAbsent(key(s), k -> build(s, height())); }

    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
        if (kind == Kind.BARBED || kind == Kind.RAZOR) return Shapes.empty();                      // 철선은 지나갈 수 있지만 걸려서 느려지고 다침
        return collide.computeIfAbsent(key(s), k -> build(s, kind == Kind.GUARD ? 16 : 24));     // 난간·담장은 뛰어넘지 못하게 1.5칸
    }

    @Override protected void entityInside(BlockState s, Level level, BlockPos p, Entity e) {
        if (kind != Kind.BARBED && kind != Kind.RAZOR) return;
        e.makeStuckInBlock(s, kind == Kind.RAZOR ? new Vec3(0.25, 0.5, 0.25) : new Vec3(0.5, 0.75, 0.5));
        if (!level.isClientSide && e instanceof LivingEntity le && (e.xOld != e.getX() || e.zOld != e.getZ())) {
            double dx = Math.abs(e.getX() - e.xOld), dz = Math.abs(e.getZ() - e.zOld);
            if (dx >= 0.003 || dz >= 0.003) le.hurt(level.damageSources().sweetBerryBush(), kind == Kind.RAZOR ? 2.0F : 1.0F);
        }
    }
}

package com.example.encroach.ic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.io.DataInputStream;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

/**
 * 인터체인지 건물 뼈대 (12/13 · 구조물 단계 B-2).
 * data/encroach/interchange/site.bin (tools/mobdocs/interchange/ic_site.py 가 만듦) = 몰 뼈대 + 사이트(도로 · 주차장 · 발전소 · 탈출 길) 650 × 456 기둥, 기둥마다 y -10..25 블록 줄 (줄 0개 = 손대지 않음).
 * /encroach ic build → 크기 안내 · /encroach ic build confirm → 내 발밑을 몰 북서쪽 모서리(로컬 0,0 · 1층 바닥 위 = 내 발 높이)로 짓기 시작.
 * 몰은 내 자리에서 동쪽(+x) 359칸 · 남쪽(+z) 226칸 · 아래 10칸 · 위 25칸 (공기 줄도 그대로 놓아 땅 · 나무를 비움).
 * 서버가 멈추지 않게 틱마다 기둥 PER_TICK 개씩 (약 25초). /encroach ic build stop 으로 멈춤.
 * (12/13 · B-3) 뼈대가 끝나면 이어서 오브젝트 1500여 개 (data/encroach/interchange/objects.txt · ic_place.py) 를 틱마다 OBJ_PER_TICK 개씩.
 *  /encroach ic build objects → 뼈대는 두고 오브젝트만 다시 (내 자리 = 같은 모서리여야 함 · 마지막으로 지은 모서리를 기억해서 씀)
 */
public final class IcShell {
    private IcShell() {}
    public static final int PER_TICK = 260;
    public static final int OBJ_PER_TICK = 12;
    private record Obj(String key, int x, int y, int z, net.minecraft.core.Direction face, int len) {}
    private static java.util.List<Obj> OBJS;

    public static int W, H, X0, Z0, Y0, NY;            // X0, Z0 = 부피 북서 모서리 (몰 로컬, 사이트까지 포함해 음수)
    private static BlockState[] PAL;
    private static int[][] COLS;                 // [z*W+x] = {start, len, pal, start, len, pal, ...}
    private static String loadError;

    private static synchronized boolean load() {
        if (COLS != null) return true;
        try (InputStream raw = IcShell.class.getResourceAsStream(com.example.encroach.EncroachConfig.useV15() ? "/data/encroach/interchange/site_v15.bin" : "/data/encroach/interchange/site.bin")) {
            if (raw == null) { loadError = "site.bin 없음"; return false; }
            DataInputStream in = new DataInputStream(new GZIPInputStream(raw, 1 << 16));
            byte[] magic = new byte[4]; in.readFully(magic);
            if (magic[0] != 'I' || magic[1] != 'C' || magic[2] != 'S' || magic[3] != '2') { loadError = "site.bin 형식"; return false; }
            W = in.readUnsignedShort(); H = in.readUnsignedShort(); X0 = in.readShort(); Z0 = in.readShort(); Y0 = in.readShort(); NY = in.readUnsignedShort();
            int np = in.readUnsignedShort();
            PAL = new BlockState[np];
            for (int i = 0; i < np; i++) {
                byte[] b = new byte[in.readUnsignedByte()]; in.readFully(b);
                PAL[i] = parseState(new String(b, java.nio.charset.StandardCharsets.UTF_8));
            }
            int[][] cols = new int[W * H][];
            for (int i = 0; i < W * H; i++) {
                int n = in.readUnsignedByte(); int[] r = new int[n * 3];
                for (int k = 0; k < n; k++) { r[k * 3] = in.readUnsignedByte(); r[k * 3 + 1] = in.readUnsignedByte(); r[k * 3 + 2] = in.readUnsignedShort(); }
                cols[i] = r;
            }
            COLS = cols; return true;
        } catch (Exception ex) { loadError = ex.toString(); System.err.println("[encroach] ic shell: " + ex); return false; }
    }

    private static synchronized boolean loadObjs() {
        if (OBJS != null) return true;
        try (InputStream raw = IcShell.class.getResourceAsStream(com.example.encroach.EncroachConfig.useV15() ? "/data/encroach/interchange/objects_v15.txt" : "/data/encroach/interchange/objects.txt")) {
            if (raw == null) { loadError = "objects.txt 없음"; return false; }
            java.util.List<Obj> list = new java.util.ArrayList<>();
            for (String ln : new String(raw.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
                ln = ln.trim(); if (ln.isEmpty() || ln.startsWith("#")) continue;
                String[] f = ln.split(" ");
                net.minecraft.core.Direction d = net.minecraft.core.Direction.byName(f[4]);
                list.add(new Obj(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]), d == null ? net.minecraft.core.Direction.NORTH : d, Integer.parseInt(f[5])));
            }
            OBJS = list; return true;
        } catch (Exception ex) { loadError = ex.toString(); return false; }
    }

    /** "minecraft:rail[shape=east_west]" 같은 이름 → 블록 상태 (모르는 이름 = 공기) */
    static BlockState parseState(String s) {
        String name = s, props = null; int br = s.indexOf('[');
        if (br >= 0) { name = s.substring(0, br); props = s.substring(br + 1, s.length() - 1); }
        ResourceLocation id = ResourceLocation.tryParse(name);
        Block bl = id == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(id);
        if (bl == null) bl = Blocks.AIR;
        BlockState st = bl.defaultBlockState();
        if (props != null) for (String kv : props.split(",")) {
            String[] p = kv.split("=");
            if (p.length != 2) continue;
            var pr = bl.getStateDefinition().getProperty(p[0]);
            if (pr != null) st = withProp(st, pr, p[1]);
        }
        return st;
    }
    private static <T extends Comparable<T>> BlockState withProp(BlockState st, net.minecraft.world.level.block.state.properties.Property<T> pr, String v) {
        return pr.getValue(v).map(x -> st.setValue(pr, x)).orElse(st);
    }
    private static boolean connects(BlockState st) {
        Block b = st.getBlock();
        return b instanceof net.minecraft.world.level.block.CrossCollisionBlock || b instanceof net.minecraft.world.level.block.WallBlock;
    }
    private static final java.util.List<BlockPos> FIX = new java.util.ArrayList<>();
    private static final java.util.List<BlockPos> LAMPS = new java.util.ArrayList<>();       // 천장 조명 자리 → IcPower (전력 레버)      // 철창 · 담 · 유리판: 다 지은 뒤 이웃 모양 맞춤

    // ---------------------------------------------------------------- 짓기 작업 (한 번에 하나)
    private static ServerLevel level;
    private static BlockPos origin;
    private static int next = -1;
    private static java.util.UUID who;
    private static int lastPct;
    private static int objNext = -1, objMissing;
    private static BlockPos lastOrigin;

    public static String info() {
        if (!load()) return "건물 자료를 못 읽음: " + loadError;
        return "인터체인지 (몰 + 사이트 + 발전소): 내 자리 = 몰 북서 모서리. 범위 서쪽 " + (-X0) + "칸 · 북쪽 " + (-Z0) + "칸 ~ 동쪽 " + (X0 + W - 1) + "칸 · 남쪽 " + (Z0 + H - 1)
                + "칸, 발밑 " + (-Y0) + "칸 아래 ~ 위 " + (NY + Y0 - 1) + "칸. 그 안의 땅 · 블록은 덮어씁니다 (굴뚝 · 간판탑은 더 높음). 짓기: /encroach ic build confirm";
    }

    public static boolean busy() { return next >= 0 || objNext >= 0 || clearNext >= 0; }

    public static String start(ServerPlayer pl) { return startAt(pl.serverLevel(), pl.blockPosition(), pl.getUUID(), false); }

    /** 지정한 자리(몰 북서 모서리 · 서는 높이)에 짓기 — world = 세계 생성으로 짓는 것 (다 지으면 IcWorld 에 완료 표시 · 안내 문구 없음) */
    public static String startAt(ServerLevel l, BlockPos o, java.util.UUID w, boolean world) {
        if (!load()) return "건물 자료를 못 읽음: " + loadError;
        if (!loadObjs()) return "오브젝트 목록을 못 읽음: " + loadError;
        if (busy()) return "이미 짓는 중 — /encroach ic build stop";
        FIX.clear(); LAMPS.clear(); level = l; origin = o; lastOrigin = origin; next = 0; objNext = -1; who = w; lastPct = 0; worldJob = world;
        return "짓기 시작: 몰 모서리 " + origin.getX() + " " + origin.getY() + " " + origin.getZ() + " · 범위 " + (origin.getX() + X0) + " " + (origin.getZ() + Z0) + " → " + (origin.getX() + X0 + W - 1) + " " + (origin.getZ() + Z0 + H - 1) + " (약 " + (W * H / PER_TICK / 20 + 1) + "초)";
    }
    private static boolean worldJob;

    // ---------------------------------------------------------------- 지운 자리 되돌리기 (12/13 버그 수정: 땅 높이를 못 읽어 세계 바닥에 지어진 것)
    private static int clearNext = -1, clearTop;
    private static ServerLevel clearLevel;
    private static BlockPos clearOrigin;
    public static final int CLEAR_PER_TICK = 120, CLEAR_UP = 45;            // 굴뚝 · 간판탑 꼭대기까지 (몰 로컬 y +45)

    /** 잘못 지은 자리를 돌로 되돌림: 지었던 기둥마다 몰 로컬 y −16 .. +45 를 (0 아래 심층암 · 위 돌) 로 채움 → 끝나면 IcWorld 기록을 지움 */
    public static void startClear(ServerLevel l, BlockPos o) {
        if (!load() || busy()) return;
        clearLevel = l; clearOrigin = o; clearNext = 0;
    }
    private static void tickClear() {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        BlockState deep = Blocks.DEEPSLATE.defaultBlockState(), stone = Blocks.STONE.defaultBlockState();
        int end = Math.min(W * H, clearNext + CLEAR_PER_TICK);
        for (int i = clearNext; i < end; i++) {
            if (COLS[i].length == 0) continue;
            int wx = clearOrigin.getX() + X0 + i % W, wz = clearOrigin.getZ() + Z0 + i / W;
            for (int y = clearOrigin.getY() + Y0; y <= clearOrigin.getY() + CLEAR_UP; y++) {
                m.set(wx, y, wz);
                if (clearLevel.isOutsideBuildHeight(m)) continue;
                BlockState want = y < 0 ? deep : stone;
                if (clearLevel.getBlockState(m) != want) clearLevel.setBlock(m, want, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        clearNext = end;
        if (clearNext >= W * H) { IcWorld.get(clearLevel).resetAfterClear(); clearNext = -1; clearLevel = null; }
    }

    public static String startObjects(ServerPlayer pl) {
        if (!load() || !loadObjs()) return "자료를 못 읽음: " + loadError;
        if (busy()) return "이미 짓는 중 — /encroach ic build stop";
        if (lastOrigin == null) return "이번 서버 실행에서 지은 뼈대가 없음 — /encroach ic build confirm 으로 처음부터";
        level = pl.serverLevel(); origin = lastOrigin; next = -1; objNext = 0; objMissing = 0; who = pl.getUUID(); lastPct = 0;
        return "오브젝트 " + OBJS.size() + "개 다시 놓기 (모서리 " + origin.getX() + " " + origin.getY() + " " + origin.getZ() + ")";
    }

    public static String stop() {
        if (!busy()) return "짓는 중이 아님";
        next = -1; objNext = -1; level = null; return "멈춤";
    }

    private static void tickObjects() {
        int end = Math.min(OBJS.size(), objNext + OBJ_PER_TICK);
        for (int i = objNext; i < end; i++) {
            Obj o = OBJS.get(i);
            var en = IcBlocks.BY_KEY.get(o.key());
            if (en == null) { objMissing++; continue; }
            try { IcBlocks.place(level, origin.offset(o.x(), o.y(), o.z()), o.face(), en, o.len()); }
            catch (Exception ex) { objMissing++; System.err.println("[encroach] ic object " + o + ": " + ex); }
        }
        objNext = end;
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(who);
        if (objNext >= OBJS.size()) {
            if (p != null) p.displayClientMessage(Component.literal("인터체인지 오브젝트 " + (OBJS.size() - objMissing) + "개 배치 완료" + (objMissing > 0 ? " (못 놓은 것 " + objMissing + ")" : "")), false);
            if (worldJob) IcWorld.get(level).markDone(origin);
            worldJob = false; objNext = -1; level = null;
        } else if (objNext % 300 < OBJ_PER_TICK && p != null) p.displayClientMessage(Component.literal("오브젝트 놓는 중 " + objNext + " / " + OBJS.size()), true);
    }

    public static void onServerTick(ServerTickEvent.Post e) {
        if (clearNext >= 0 && clearLevel != null) { tickClear(); return; }
        if (level == null) return;
        if (objNext >= 0) { tickObjects(); return; }
        if (next < 0) return;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int end = Math.min(W * H, next + PER_TICK);
        for (int i = next; i < end; i++) {
            int x = i % W, z = i / W; int[] r = COLS[i];
            int wx = origin.getX() + X0 + x, wz = origin.getZ() + Z0 + z;
            for (int k = 0; k < r.length; k += 3) {
                BlockState st = PAL[r[k + 2]];
                for (int dy = 0; dy < r[k + 1]; dy++) {
                    m.set(wx, origin.getY() + Y0 + r[k] + dy, wz);
                    if (level.isOutsideBuildHeight(m)) continue;
                    if (level.getBlockState(m) != st) level.setBlock(m, st, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    if (connects(st)) FIX.add(m.immutable());
                    if (st.getBlock() instanceof IcLightBlock) LAMPS.add(m.immutable());
                }
            }
        }
        next = end;
        int pct = next * 100 / (W * H);
        if (pct / 10 != lastPct / 10 || next >= W * H) {
            lastPct = pct;
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(who);
            if (p != null) p.displayClientMessage(Component.literal(next >= W * H ? "인터체인지 건물 뼈대 완성 — 오브젝트 놓기 시작" : "인터체인지 짓는 중 " + pct + "%"), next < W * H);
        }
        if (next >= W * H) {
            for (BlockPos q : FIX) {                                             // 이웃 모양 맞추기 (철창 · 담 이어짐)
                BlockState cur = level.getBlockState(q);
                BlockState up = Block.updateFromNeighbourShapes(cur, level, q);
                if (up != cur) level.setBlock(q, up, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            FIX.clear(); IcPower.get(level).reset(LAMPS); LAMPS.clear(); next = -1; objNext = 0; objMissing = 0;
        }
    }
}

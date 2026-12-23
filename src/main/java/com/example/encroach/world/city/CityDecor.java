package com.example.encroach.world.city;

import com.example.encroach.world.city.CityPlan.District;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import com.example.encroach.block.prop.Props;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 도시 청크 장식 (블록이 다 채워진 뒤): 버려진 차, 가로수, 건물 안 상자(전리품), 아르케 본사 연구 상자.
 * 위치는 모두 좌표 해시로 정해 청크 순서와 상관없이 같음.
 */
public final class CityDecor {
    private CityDecor() {}
    static final int G = CityPlan.GROUND;

    static ResourceKey<LootTable> loot(String n) { return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("encroach", "chests/" + n)); }

    public static void decorate(WorldGenLevel level, ChunkAccess chunk, ChunkGenerator gen) {
        ChunkPos cp = chunk.getPos();
        RandomSource rnd = RandomSource.create(Noise.hash(cp.x, cp.z, 0, 99));
        int[] lane = new int[3];
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            int x = cp.getMinBlockX() + lx, z = cp.getMinBlockZ() + lz;
            if (Arche.inside(x, z, 0)) { archeDecor(level, gen, x, z, rnd); continue; }   // v4: 아르케 제약 연구소
            if (CityPlan.qw(x, z) < 0.5) {                                    // 북미 도시: 호실 번호판 + 가로수·공원 나무 (나머지는 설계도가 직접)
                Sites.Site st = Sites.find(x, z);
                if (st != null) { siteDecor(level, gen, st, x, z, rnd); continue; }
                subwayDecor(level, x, z);
                CityBuild.Bldg tb = TownGen.buildingAt(x, z);
                if (tb != null && tb.units.length > 0) units(level, tb, x, z, rnd, null);
                if (tb != null && tb.retail) storefront(level, tb, x, z);
                if (TownGen.urbanAt(x, z)) {
                    BlockPos tp = new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1, z);
                    if (level.getBlockState(tp).is(Blocks.GRASS_BLOCK) && level.getBlockState(tp.above()).isAir() && treeSpot(x, z, 8) && !TownGen.noTreeAt(x, z))
                        tree(level, gen, tp.above(), rnd, Noise.rnd(x, 1, z, 103) < 0.3);
                }
                continue;
            }
            District d = CityPlan.district(x, z);
            if (!d.urban) continue;
            subwayDecor(level, x, z);
            // (버려진 차는 설계도 단계에서 도로 토막 안에 통째로 놓음)
            // 가로수·잔디 나무
            BlockPos top = new BlockPos(x, G, z);
            if (level.getBlockState(top).is(Blocks.GRASS_BLOCK) && level.getBlockState(top.above()).isAir()) {
                boolean spot = switch (d) {
                    case CAPITOL -> CityPlan.in(x, z, CityPlan.MALL_R) ? (z == 708 || z == 792 || z == 719 || z == 781) && Math.floorMod(x, 14) == 0
                            : Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4;
                    case ARCHE -> Math.floorMod(x, 40) == 20 && Math.floorMod(z, 40) == 20 || Math.floorMod(x, 40) == 10 && Math.floorMod(z, 40) == 28;
                    case SUBURB -> treeSpot(x, z, 10);
                    default -> treeSpot(x, z, 7);
                };
                if (spot) tree(level, gen, top.above(), rnd, Noise.rnd(x, 1, z, 103) < 0.3);
            }
            // 건물 안 상자
            CityBuild.Bldg b = CityBuild.buildingAt(x, z);
            if (b != null) {
                if (b.units.length > 0) units(level, b, x, z, rnd, table(b));
                else if (b.style != CityBuild.HOUSE && x == b.x0 + 2 && z == b.z0 + 2) buildingLoot(level, b, rnd);
            }
        }
        entities(level, chunk);
    }

    /**
     * 표지판 글씨는 블록엔티티 객체를 만들지 않고 저장 데이터(NBT)로 바로 넣음.
     * (생성 중인 청크의 블록엔티티는 아직 세계(level)가 없어서 setText 를 부르면 NullPointerException → 월드 로딩이 멈춤)
     */
    static void signNbt(WorldGenLevel level, BlockPos p, int no) { signNbt(level, p, no + "호"); }
    static void signNbt(WorldGenLevel level, BlockPos p, String label) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "minecraft:sign");
        tag.putInt("x", p.getX()); tag.putInt("y", p.getY()); tag.putInt("z", p.getZ());
        tag.put("front_text", signText("{\"text\":\"" + label + "\"}"));
        tag.put("back_text", signText("\"\""));
        tag.putBoolean("is_waxed", true);
        level.getChunk(p).setBlockEntityNbt(tag);
    }
    /** 표지판 4줄 (글자 그대로) */
    static void signLines(WorldGenLevel level, BlockPos p, String[] lines) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "minecraft:sign");
        tag.putInt("x", p.getX()); tag.putInt("y", p.getY()); tag.putInt("z", p.getZ());
        CompoundTag t = new CompoundTag();
        ListTag msgs = new ListTag();
        for (int i = 0; i < 4; i++) {
            String s = i < lines.length && lines[i] != null ? lines[i].replace("\\", "").replace("\"", "") : "";
            msgs.add(StringTag.valueOf("{\"text\":\"" + s + "\"}"));
        }
        t.put("messages", msgs);
        t.putString("color", "black");
        t.putBoolean("has_glowing_text", false);
        tag.put("front_text", t);
        tag.put("back_text", signText("\"\""));
        tag.putBoolean("is_waxed", true);
        level.getChunk(p).setBlockEntityNbt(tag);
    }
    static CompoundTag signText(String line2) {
        CompoundTag t = new CompoundTag();
        ListTag msgs = new ListTag();
        for (int i = 0; i < 4; i++) msgs.add(StringTag.valueOf(i == 1 ? line2 : "\"\""));
        t.put("messages", msgs);
        t.putString("color", "black");
        t.putBoolean("has_glowing_text", false);
        return t;
    }

    /**
     * 설계도가 직접 써 넣은 블록엔티티 블록(침대·상자·통·화로·독서대·양조대 등)에 블록엔티티를 만들어 줌.
     * 상자·통은 위치 해시로 전리품을 정함 (건물 종류별 표).
     */
    public static void entities(WorldGenLevel level, ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        LevelChunkSection[] secs = chunk.getSections();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int i = 0; i < secs.length; i++) {
            LevelChunkSection sec = secs[i];
            if (sec.hasOnlyAir() || !sec.maybeHas(BlockState::hasBlockEntity)) continue;
            int by = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int ly = 0; ly < 16; ly++) for (int lz = 0; lz < 16; lz++) for (int lx = 0; lx < 16; lx++) {
                BlockState st = sec.getBlockState(lx, ly, lz);
                if (!st.hasBlockEntity()) continue;
                m.set(cp.getMinBlockX() + lx, by + ly, cp.getMinBlockZ() + lz);
                if (chunk.getBlockEntity(m) != null || chunk.getBlockEntityNbt(m) != null) continue;
                BlockPos p = m.immutable();
                if (st.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && st.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) continue;   // 두 칸 소품 위쪽은 블록엔티티 없음
                if (st.is(Blocks.OAK_SIGN)) {                                       // 학교 이름 팻말
                    String[] lines = CityPlan.qw(p.getX(), p.getZ()) < 0.5 ? TownGen.schoolSignLines(p.getX(), p.getZ()) : null;
                    if (lines != null) signLines(level, p, lines);
                    continue;
                }
                level.setBlock(p, st, 2);
                String table; double chance;
                if (st.is(Props.STORAGE_TRUNK.get())) { table = lootAt(p.getX(), p.getZ()); chance = 0.7; }
                else if (st.is(Props.SUPPLY_CRATE.get())) { table = lootAt(p.getX(), p.getZ()); chance = "city_warehouse".equals(table) ? 0.08 : 0.3; }
                else if (st.is(Props.FRIDGE.get())) { table = "city_fridge"; chance = 0.75; }
                else if (st.is(Props.MEDICINE_CABINET.get())) { table = "city_medicine"; chance = 0.55; }
                else if (st.is(Props.FILING_CABINET.get())) { table = lootAt(p.getX(), p.getZ()).equals("city_government") ? "city_government" : "city_office"; chance = 0.35; }
                else if (st.is(Props.TOOL_CHEST.get())) { table = "city_warehouse"; chance = 0.6; }
                else if (st.is(Props.BIOHAZARD_BIN.get())) { table = "arche_lab"; chance = 0.4; }
                else continue;
                if (Noise.rnd(p.getX(), p.getY(), p.getZ(), 111) < chance)
                    RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(Noise.hash(p.getX(), p.getY(), p.getZ(), 112)), p, loot(table));
            }
        }
    }

    static String lootAt(int x, int z) {
        if (CityPlan.qw(x, z) < 0.5) return TownGen.loot(x, z);          // (옮겨 온 지구 포함)
        CityBuild.Bldg b = CityBuild.buildingAt(x, z);
        if (b != null) return table(b);
        District d = CityPlan.district(x, z);
        if (d == District.ARCHE) return Noise.rnd(x, 0, z, 113) < 0.35 ? "arche_lab" : "city_office";
        if (d == District.CAPITOL) return "city_government";
        return "city_house";
    }

    public static void decorateNatural(WorldGenLevel level, ChunkAccess chunk, ChunkGenerator gen) {}

    static void tree(WorldGenLevel level, ChunkGenerator gen, BlockPos pos, RandomSource rnd, boolean birch) {
        level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(birch ? TreeFeatures.BIRCH : TreeFeatures.OAK)
                .ifPresent(h -> { ConfiguredFeature<?, ?> f = h.value(); f.place(level, gen, rnd, pos); });
    }

    /** 차 한 대: 길이 5 × 폭 2, 몸통 + 유리 객실. 30%는 불탄 차 */
    /** 버려진 차 (오리지날 폐차 오브젝트): 길 따라 한 차로에, 빈 노면 위에만 */
    static void car(WorldGenLevel level, int x, int z, boolean alongZ, RandomSource rnd) {
        int h = Noise.hash(x, z, 3, 105) & 0x7fffffff;
        com.example.encroach.world.geo.Obj.Kind k = h % 100 < 70 ? com.example.encroach.world.geo.Obj.SEDAN
                : h % 100 < 85 ? com.example.encroach.world.geo.Obj.POLICE_CAR : com.example.encroach.world.geo.Obj.AMBULANCE;
        boolean fwd = (h >>> 8 & 1) == 0;
        int f = alongZ ? (fwd ? 0 : 2) : (fwd ? 3 : 1);
        int L = k.d() - 1, Wd = k.w() - 1;
        int ox, oz;                                                               // 원점(부품 0) — Street 와 같은 규칙
        if (alongZ) { if (f == 0) { ox = x; oz = z; } else { ox = x + Wd; oz = z + L; } }
        else { if (f == 3) { ox = x; oz = z + Wd; } else { ox = x + L; oz = z; } }
        int x0 = x, z0 = z, x1 = alongZ ? x + Wd : x + L, z1 = alongZ ? z + L : z + Wd;
        for (int cx = x0; cx <= x1; cx++) for (int cz = z0; cz <= z1; cz++) {
            if (CityBuild.roadAt(cx, cz, new int[3]) == 0) return;                // 교차로·대각선·인도에 걸치면 안 놓음
            for (int y = G + 1; y <= G + k.h(); y++) if (!level.getBlockState(new BlockPos(cx, y, cz)).isAir()) return;
            if (level.getBlockState(new BlockPos(cx, G, cz)).isAir()) return;
        }
        for (int cx = x0; cx <= x1; cx++) for (int cz = z0; cz <= z1; cz++) for (int y = G + 1; y <= G + k.h(); y++) {
            int p = com.example.encroach.world.geo.Obj.partAt(k, f, ox, G + 1, oz, cx, y, cz);
            if (p >= 0) level.setBlock(new BlockPos(cx, y, cz), CityBlocks.get(Pal.part(k.ids(), f, p)), 2);
        }
    }

    /** 나무 자리: 격자 칸마다 한 곳을 해시로 흔들어 고름 (주기적인 줄 맞춤 없이, 서로 너무 붙지 않게) */
    static boolean treeSpot(int x, int z, int cell) {
        int cx = Math.floorDiv(x, cell), cz = Math.floorDiv(z, cell);
        int h = Noise.hash(cx, cz, cell, 1950);
        int ox = Math.floorMod(h, cell - 2) + 1, oz = Math.floorMod(h >> 8, cell - 2) + 1;
        return x - cx * cell == ox && z - cz * cell == oz && (h >> 16 & 7) < 6;
    }

    static String table(CityBuild.Bldg b) {
        return switch (b.style) {
            case CityBuild.HOUSE -> "city_house";
            case CityBuild.BROWNSTONE, CityBuild.PREWAR -> "city_apartment";
            case CityBuild.CLASSIC -> "city_government";
            case CityBuild.INDUSTRIAL, CityBuild.HARBOR_YARD -> "city_warehouse";
            default -> b.office ? "city_office" : "city_apartment";
        };
    }

    /**
     * 호실 번호 표지판 (열 단위 — 이 열이 어떤 호실의 표지판 자리면 층마다): 복도 쪽 문 옆 벽에 "301호".
     * 가구(침대·부엌·책상 등)는 설계도(CityBuild.furnish)가 블록으로 직접 놓고, 블록엔티티는 entities() 가 붙임.
     */
    static final boolean ROOM_SIGNS = false;
    static void units(WorldGenLevel level, CityBuild.Bldg b, int x, int z, RandomSource rnd, String table) { units(level, b, x, z, rnd, table, 0, 0, 0); }
    /** ox, oz, oy: 옮겨 온 지구(Sites) — 건물 명세는 로컬 좌표, 블록은 세계 좌표 */
    static void units(WorldGenLevel level, CityBuild.Bldg b, int x, int z, RandomSource rnd, String table, int ox, int oz, int oy) {
        if (!ROOM_SIGNS) return;                                                // v3: 호실 표지판 제거 (요청)
        int floors = (b.roofTop() - G) / b.fh;
        for (CityBuild.Unit u : b.units) {
            if (x - ox != u.signX || z - oz != u.signZ) continue;
            boolean sign = true;
            for (int f = b.office ? 1 : 0; f < floors; f++) {
                int y = G + f * b.fh + 1;
                if (!CityBuild.interior(b, u.doorX, y, u.door)) continue;           // 이 층엔 그 호실이 없음(셋백)
                BlockPos p = new BlockPos(x, y + b.dy + oy, z);
                if (level.getBlockState(p.below()).isAir()) continue;               // 무너진 바닥
                if (sign) {
                    Direction face = u.side == 0 ? Direction.EAST : Direction.WEST;
                    BlockPos sp = p.above();
                    if (level.getBlockState(sp).isAir() && level.getBlockState(sp.relative(face.getOpposite())).isSolidRender(level, sp.relative(face.getOpposite()))) {
                        level.setBlock(sp, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, face), 2);
                        int no = (f + 1) * 100 + u.idx + 1;
                        String label = no + "호";
                        if (b.office && Interior.fitsOffice(b, u)) {                      // 사무실 층: 용도 표지
                            int role = Interior.officeRole(b, u, f);
                            if (role == Interior.RESTROOM) label = "화장실";
                            else if (role == Interior.BREAK) label = "휴게실 " + no;
                            else if (role == Interior.MEETING) label = "회의실 " + no;
                        }
                        signNbt(level, sp, label);
                    }
                }
            }
        }
    }

    /**
     * 1층 가게 길가 문 앞 인도 (v3): 문 옆 입간판·화분대, 카페·빵집은 인도에 작은 탁자 둘.
     * 가게 문 가운데 열(외벽 칸)을 만났을 때 바깥 한 줄에 놓음 — 바닥이 단단하고 위가 비었을 때만.
     */
    static void storefront(WorldGenLevel level, CityBuild.Bldg b, int x, int z) {
        int side = x == b.x0 ? 0 : x == b.x1 - 1 ? 1 : -1;
        if (side < 0) return;
        CityBuild.Unit u = Interior.streetUnit(b, side, z);
        if (u == null || z != u.midZ) return;
        int xo = side == 0 ? x - 1 : x + 1, f = side == 0 ? 3 : 1;
        int kind = Interior.shopKind(b, u);
        int y = G + b.dy;
        put1(level, xo, y, z + 2, Pal.A_FRAME_SIGN[f]);
        put1(level, xo, y, z - 2, Pal.PLANTER_BOX[0]);
        if (kind == Interior.CAFE || kind == Interior.BAKERY) { put1(level, xo, y, z + 4, Pal.CAFE_TABLE[0]); put1(level, xo, y, z - 4, Pal.CAFE_TABLE[0]); }
        else if (kind == Interior.FLORIST) { put1(level, xo, y, z + 3, Pal.PLANTER_BOX[0]); put1(level, xo, y, z - 3, Pal.PLANTER_BOX[0]); }
    }
    static void put1(WorldGenLevel level, int x, int ground, int z, short id) {
        BlockPos g = new BlockPos(x, ground, z), p = g.above();
        if (!level.getBlockState(g).isSolid() || !level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir()) return;
        level.setBlock(p, CityBlocks.get(id), 2);
    }

    /** 호실이 없는 건물(주택·공장·작은 건물): 층마다 확률적으로 상자 */
    static void buildingLoot(WorldGenLevel level, CityBuild.Bldg b, RandomSource rnd) {
        String table = table(b);
        int floors = Math.max(1, (b.roofTop() - G) / b.fh);
        for (int f = 0; f < floors; f++) {
            if (Noise.rnd(b.key, f, 0, 106) > (b.style == CityBuild.HOUSE ? 0.8 : 0.3)) continue;
            int corner = Noise.hash(b.key, f, 1, 107) & 3;
            int x = corner % 2 == 0 ? b.x0 + 2 : b.x1 - 3, z = corner < 2 ? b.z0 + 2 : b.z1 - 3;
            BlockPos p = new BlockPos(x, G + 1 + f * b.fh, z);
            if (b.style == CityBuild.HARBOR_YARD) p = new BlockPos(b.x0 + 1, G + 1, b.z0 + 1);
            container(level, p, table, rnd, b.style == CityBuild.INDUSTRIAL);
        }
    }

    /** 아르케 본사: 지하 배양 홀·연구동·탑 로비의 연구 상자 */
    static final int[][] ARCHE_LOOT = {{-2240, 41, 2220}, {-2110, 41, 2290}, {-2175, 41, 2255}, {-2410, 65, 2095}, {-1940, 65, 2150},
            {-2170, 65, 2110}, {-2185, 105, 2135}, {-2160, 165, 2105}, {-2330, 65, 2330}, {-2020, 65, 2350}};
    /** 지하철: 역 이름 표지판, 종착역 열차의 슈퍼 글루 (Create 있을 때) */
    static void subwayDecor(WorldGenLevel level, int x, int z) {
        Urban.Ctx u; int dy;
        if (CityPlan.qw(x, z) >= 0.5) { u = CityBuild.quarantineCtx(); dy = 0; }
        else {
            com.example.encroach.world.geo.Places.City c = com.example.encroach.world.geo.Places.settlement(x, z);
            if (c == null || c.town || c.pop < 3) return;
            u = TownGen.ctxOf(c); dy = Subway.sys(u).sub;
        }
        Subway.Sys s = Subway.sys(u);
        if (s.lines.isEmpty() || Subway.lineAt(s, x, z) == null) return;
        int[] out = new int[2];
        String[] lines = Subway.signAt(s, x, z, out);
        if (lines != null) {
            BlockPos p = new BlockPos(x, out[0] + dy, z);
            Direction face = Direction.from2DDataValue((out[1] + 2) % 4);     // 0북1동2남3서 → 2D 값(0남1서2북3동)
            if (level.getBlockState(p).isAir() && level.getBlockState(p.relative(face.getOpposite())).isSolidRender(level, p.relative(face.getOpposite()))) {
                level.setBlock(p, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, face), 2);
                signLines(level, p, lines);
            }
        }
        int[] car = Subway.carAt(s, x, z);
        if (car != null && net.neoforged.fml.ModList.get() != null && net.neoforged.fml.ModList.get().isLoaded("create")) {
            CompoundTag t = new CompoundTag();
            t.putString("id", "create:super_glue");
            ListTag pos = new ListTag();
            pos.add(net.minecraft.nbt.DoubleTag.valueOf(car[0])); pos.add(net.minecraft.nbt.DoubleTag.valueOf(car[1] + dy)); pos.add(net.minecraft.nbt.DoubleTag.valueOf(car[2]));
            t.put("Pos", pos);
            t.put("From", vec(0, 0, 0));
            t.put("To", vec(car[3] - car[0] + 1, car[4] - car[1] + 1, car[5] - car[2] + 1));
            net.minecraft.world.entity.Entity e = net.minecraft.world.entity.EntityType.loadEntityRecursive(t, level.getLevel(), q -> q);
            if (e != null) level.addFreshEntity(e);
        }
    }
    static ListTag vec(double a, double b, double c) {
        ListTag l = new ListTag();
        l.add(net.minecraft.nbt.DoubleTag.valueOf(a)); l.add(net.minecraft.nbt.DoubleTag.valueOf(b)); l.add(net.minecraft.nbt.DoubleTag.valueOf(c));
        return l;
    }

    /** 옮겨 온 특수 지구 장식: 나무, 박물관·별관 호실 표지판, 아르케 연구 상자 */
    static void siteDecor(WorldGenLevel level, ChunkGenerator gen, Sites.Site st, int x, int z, RandomSource rnd) {
        int lx = st.lx(x), lz = st.lz(z);
        int dy = TownGen.siteY(st) - G;
        BlockPos tp = new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1, z);
        if (level.getBlockState(tp).is(Blocks.GRASS_BLOCK) && level.getBlockState(tp.above()).isAir() && Sites.treeAt(st, lx, lz))
            tree(level, gen, tp.above(), rnd, Noise.rnd(x, 1, z, 103) < 0.3);
        if (st.kind == Sites.CAPITOL) {
            CityBuild.Bldg b = Landmarks.museumAt(lx, lz);
            if (b != null && b.units.length > 0) units(level, b, x, z, rnd, "city_government", st.ox, st.oz, dy);
        }
    }

    /** v4 아르케 제약: 정해진 상자 자리(실험실·창고·배양 홀·사무 층) + 부지 잔디 나무 */
    static void archeDecor(WorldGenLevel level, ChunkGenerator gen, int x, int z, RandomSource rnd) {
        for (int[] p : Arche.loot(x, z)) container(level, new BlockPos(x, p[0], z), p[1] == 0 ? "arche_lab" : "city_office", rnd, false);
        if (Arche.treeAt(x, z)) {
            BlockPos tp = new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1, z);
            if (level.getBlockState(tp).is(Blocks.GRASS_BLOCK) && level.getBlockState(tp.above()).isAir()) tree(level, gen, tp.above(), rnd, false);
        }
    }

    static void container(WorldGenLevel level, BlockPos p, String table, RandomSource rnd, boolean barrel) {
        if (!level.getBlockState(p).isAir() || level.getBlockState(p.below()).isAir()) return;
        BlockState st = (barrel ? Props.SUPPLY_CRATE.get() : Props.STORAGE_TRUNK.get()).defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(rnd));
        level.setBlock(p, st, 2);
        RandomizableContainer.setBlockEntityLootTable(level, rnd, p, loot(table));
    }
}

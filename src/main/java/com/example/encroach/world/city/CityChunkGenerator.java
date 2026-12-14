package com.example.encroach.world.city;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * '격리 도시' 세계 생성기. 지형·도로·건물·랜드마크는 CityPlan 설계도를 열 단위로 그대로 찍고,
 *  - 도시 청크: 바닐라 장식(나무·광석) 대신 직접 광석을 심고 CityDecor 로 차·가로수·상자를 놓음, 구조물(마을 등) 없음
 *  - 공원·산·야생·물 청크: 바닐라 장식과 구조물, 처음 동물 스폰을 그대로 씀
 */
public class CityChunkGenerator extends ChunkGenerator {
    public static final MapCodec<CityChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, i.stable(CityChunkGenerator::new)));
    private static final ThreadLocal<short[]> COL = ThreadLocal.withInitial(() -> new short[CityPlan.HEIGHT]);
    private static final ThreadLocal<short[][]> COLS = ThreadLocal.withInitial(() -> new short[256][CityPlan.HEIGHT]);

    public CityChunkGenerator(BiomeSource source) { super(source); }

    @Override protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }

    /** 이 청크를 도시 방식(직접 장식)으로 다룰지 */
    public static boolean urbanChunk(ChunkPos cp) {
        return CityPlan.urbanAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState rs, StructureManager sm, ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        boolean ores = urbanChunk(cp);
        short[][] cols = COLS.get();
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        int minY = chunk.getMinBuildHeight(), maxY = chunk.getMaxBuildHeight();
        int bx = cp.getMinBlockX(), bz = cp.getMinBlockZ();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) CityPlan.column(bx + lx, bz + lz, cols[lx * 16 + lz], ores);
        java.util.Map<Long, short[]> extra = new java.util.HashMap<>();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            int x = bx + lx, z = bz + lz;
            short[] col = cols[lx * 16 + lz];
            for (int i = 0; i < col.length; i++) {
                short b = col[i];
                if (b == Pal.AIR) continue;
                int y = i + CityPlan.MIN_Y;
                if (y < minY || y >= maxY) continue;
                BlockState st;
                if (CityBlocks.isLink(b)) {                                       // v4 5단계: 연결 담장은 옆·대각선 칸을 보고 이음을 정함 (청크 경계 너머도)
                    final int fx = lx, fz = lz, fi = i;
                    st = CityBlocks.link(b, x, y, z, null, (dx, dy, dz) -> {
                        int nx = fx + dx, nz = fz + dz, ni = fi + dy;
                        if (ni < 0 || ni >= col.length) return Pal.AIR;
                        if (nx >= 0 && nx < 16 && nz >= 0 && nz < 16) return cols[nx * 16 + nz][ni];
                        short[] c = extra.computeIfAbsent(((long) (x + dx) << 32) ^ ((z + dz) & 0xffffffffL), k -> { short[] q = new short[CityPlan.HEIGHT]; CityPlan.column(x + dx, z + dz, q, false); return q; });
                        return c[ni];
                    });
                } else st = CityBlocks.get(b);
                LevelChunkSection sec = chunk.getSection(chunk.getSectionIndex(y));
                sec.setBlockState(lx, y & 15, lz, st, false);
                oceanFloor.update(lx, y, lz, st);
                surface.update(lx, y, lz, st);
            }
        }
        com.example.encroach.ic.IcGen.fillObjects(chunk);                    // v10: 인터체인지 오브젝트 (월드 생성 때 미리)
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager sm) {
        if (urbanChunk(chunk.getPos())) {
            try { CityDecor.decorate(level, chunk, this); }
            catch (Exception e) { org.slf4j.LoggerFactory.getLogger("encroach").error("city decor failed at chunk {} (skipped)", chunk.getPos(), e); }   // 장식 하나가 실패해도 로딩은 계속
        }
        else {
            ChunkPos cp = chunk.getPos();
            if (com.example.encroach.ic.IcGen.blocksDecor(cp)) return;          // v10: 인터체인지 사이트 = 표대로만 (바닐라 나무 · 풀 · 상자 없음)
            if (Airport.near(cp.getMiddleBlockX(), cp.getMiddleBlockZ()) == null && IndustrialPark.near(cp.getMiddleBlockX(), cp.getMiddleBlockZ()) == null) super.applyBiomeDecoration(level, chunk, sm);   // 공항 안엔 나무·풀 없음
            CityDecor.decorateNatural(level, chunk, this);
            try { CityDecor.entities(level, chunk); }                           // 도시 가장자리 청크의 상자·침대 등
            catch (Exception e) { org.slf4j.LoggerFactory.getLogger("encroach").error("city entities failed at chunk {}", chunk.getPos(), e); }
        }
    }

    @Override
    public void createStructures(RegistryAccess ra, ChunkGeneratorStructureState st, StructureManager sm, ChunkAccess chunk, StructureTemplateManager tm) {
        ChunkPos cp = chunk.getPos();
        int mx = cp.getMiddleBlockX(), mz = cp.getMiddleBlockZ();
        if (Arche.inside(mx, mz, 120)) return;                               // v4: 아르케 제약 둘레엔 바닐라 구조물 없음
        if (com.example.encroach.ic.IcGen.blocksDecor(cp)) return;            // v10: 인터체인지 사이트엔 바닐라 구조물 없음
        if (CityPlan.qw(mx, mz) >= 0.5 ? CityPlan.urban(mx, mz) > 0.2 : com.example.encroach.world.geo.Places.settlement(mx, mz) != null) return;   // 도시 안엔 바닐라 구조물(마을 등) 없음
        super.createStructures(ra, st, sm, chunk, tm);
    }

    @Override public void applyCarvers(WorldGenRegion r, long seed, RandomState rs, BiomeManager bm, StructureManager sm, ChunkAccess c, GenerationStep.Carving step) {}
    @Override public void buildSurface(WorldGenRegion r, StructureManager sm, RandomState rs, ChunkAccess c) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        ChunkPos cp = region.getCenter();
        if (urbanChunk(cp)) return;
        Holder<Biome> biome = region.getBiome(cp.getWorldPosition().atY(region.getMaxBuildHeight() - 1));
        WorldgenRandom r = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        r.setDecorationSeed(region.getSeed(), cp.getMinBlockX(), cp.getMinBlockZ());
        NaturalSpawner.spawnMobsForChunkGeneration(region, biome, cp, r);
    }

    @Override public int getGenDepth() { return CityPlan.HEIGHT; }
    @Override public int getSeaLevel() { return CityPlan.WATER_Y + 1; }
    @Override public int getMinY() { return CityPlan.MIN_Y; }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState rs) {
        short[] col = COL.get();
        CityPlan.column(x, z, col, false);
        for (int i = col.length - 1; i >= 0; i--)
            if (type.isOpaque().test(CityBlocks.get(col[i]))) return i + CityPlan.MIN_Y + 1;
        return level.getMinBuildHeight();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState rs) {
        short[] col = COL.get();
        CityPlan.column(x, z, col, false);
        BlockState[] out = new BlockState[level.getHeight()];
        for (int i = 0; i < out.length; i++) {
            int y = level.getMinBuildHeight() + i, k = y - CityPlan.MIN_Y;
            out[i] = CityBlocks.get(k >= 0 && k < col.length ? col[k] : Pal.AIR);
        }
        return new NoiseColumn(level.getMinBuildHeight(), out);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState rs, BlockPos pos) {
        CityPlan.District d = CityPlan.district(pos.getX(), pos.getZ());
        info.add("Encroach district: " + d.id + " (danger " + d.danger + ", spawn x" + d.spawn + ")");
    }
}

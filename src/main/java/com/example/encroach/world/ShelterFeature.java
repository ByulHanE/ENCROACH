package com.example.encroach.world;

import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.PmcSquad;
import com.example.encroach.entity.npc.StateSpawns;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 민방위 지하 대피소 (국가 세력).
 * 블록 배치는 구조물 파일 data/encroach/structure/state_shelter.nbt 에 있음 (tools/shelter/build.py 로 만듦 — 구조물 블록으로도 열어 볼 수 있음).
 *  땅 위: 풍화된 콘크리트 벙커 — 이끼 낀 돌 받침, 비스듬히 깎은 지붕 모서리, 철창 사격 구멍, 튀어나온 문틀과 철문(양쪽 버튼),
 *         지붕 위 안테나·녹슨 물탱크·철판 차양·환기구, 바깥 기름통·배관
 *  계단 12단 → 방폭문 틀 → 지하 29×22: 공용 홀(식탁·방역 단말기·무전기), 숙소(2층 침상 7), 배급소(계산대 뒤 상인),
 *         의무실(환자 침대·붉은 십자), 발전실(용광로·켜진 램프·물탱크)
 *  보통은 방역군 2 + 경찰 1 이 입구를 지키고 시민 5~8명이 피난. 4곳 중 1곳은 뚫린 대피소(감염된 인간, 피 자국, 거미줄, 발전기 꺼짐, 문 뜯김).
 *  지형 생성은 주변 1청크까지만 고칠 수 있어서 청크 가운데를 기준으로 동서 ±16, 남북 -19..+23 안에 들어가게 설계함.
 */
public class ShelterFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation TEMPLATE = ResourceLocation.fromNamespaceAndPath("encroach", "state_shelter");
    private static final int DEPTH = 12;                          // 땅 위 서는 높이 - 홀 바닥 서는 높이
    private static final int OX = -16, OY = -1, OZ = -19;           // 구조물 파일 원점 (청크 가운데·홀 바닥 기준)

    public ShelterFeature(Codec<NoneFeatureConfiguration> codec) { super(codec); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level(); RandomSource r = ctx.random();
        int cx = (ctx.origin().getX() & ~15) + 8, cz = (ctx.origin().getZ() & ~15) + 8;
        // 벙커 자리(x -7..8, z 9..22)가 평평하고 물 위가 아닌지
        int min = 999, max = -999;
        for (int dx = -7; dx <= 8; dx += 5) for (int dz = 9; dz <= 22; dz += 4) {
            int y = l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dx, cz + dz);
            min = Math.min(min, y); max = Math.max(max, y);
            if (!l.getBlockState(new BlockPos(cx + dx, y - 1, cz + dz)).getFluidState().isEmpty()) return false;
        }
        if (max - min > 2) return false;
        int yh = max - DEPTH;
        if (yh < l.getMinBuildHeight() + 6) return false;
        Optional<StructureTemplate> t = l.getLevel().getServer().getStructureManager().get(TEMPLATE);
        if (t.isEmpty()) return false;
        BlockPos c = new BlockPos(cx, yh, cz);                      // 홀 바닥 가운데 (서는 높이)
        BlockPos o = c.offset(OX, OY, OZ);
        t.get().placeInWorld(l, o, o, new StructurePlaceSettings().setIgnoreEntities(true), r, 2);

        boolean overrun = r.nextInt(4) == 0;
        sign(l, c.offset(-3, DEPTH + 1, 21), overrun);
        if (overrun) { ruin(l, c, r); return true; }

        // ---- 상주 인원
        List<PmcEntity> guards = StateSpawns.spawn(l, c, r, new ArrayList<>(List.of(PmcEntity.Role.SOLDIER, PmcEntity.Role.SOLDIER, PmcEntity.Role.POLICE)), 0);
        for (int i = 0; i < guards.size(); i++) {
            PmcEntity g = guards.get(i);
            g.moveTo(cx - 1 + i + 0.5, yh, cz + 3.5, 0, 0);            // 방폭문 앞에서 입구를 바라봄
            g.setHome(c);
        }
        PmcSquad.assign(guards, c);
        for (PmcEntity g : guards) l.addFreshEntityWithPassengers(g);
        for (PmcEntity tr : StateSpawns.spawn(l, c, r, StateSpawns.roles(PmcEntity.Role.TRADER, 1), 0)) {   // 배급소 계산대 뒤
            tr.makeTrader(0);
            tr.moveTo(cx + 10.5, yh, cz + 0.5, 90, 0);
            tr.setHome(c.offset(10, 0, 0));
            l.addFreshEntityWithPassengers(tr);
        }
        int[][] spots = {{-4, -3}, {3, -3}, {-2, 1}, {4, 1}, {0, -6}, {-11, -8}, {-10, -2}, {-11, 3}, {-3, -7}, {5, -7}};
        int n = 5 + r.nextInt(4);
        for (PmcEntity v : StateSpawns.spawn(l, c, r, StateSpawns.roles(PmcEntity.Role.CITIZEN, n), 0)) {
            int[] s = spots[r.nextInt(spots.length)];
            v.moveTo(cx + s[0] + 0.5, yh, cz + s[1] + 0.5, r.nextFloat() * 360, 0);
            v.setHome(c.offset(0, 0, -3));
            l.addFreshEntityWithPassengers(v);
        }
        return true;
    }

    /**
     * 표지판 글: 지형 생성 중에는 블록 엔티티가 아직 월드에 붙어 있지 않아 setText 를 쓰면 튕김(level 이 null) —
     * 그래서 저장 데이터(NBT)로 글을 넣음
     */
    private static void sign(WorldGenLevel l, BlockPos p, boolean overrun) {
        l.setBlock(p, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.SOUTH), 2);
        if (!(l.getBlockEntity(p) instanceof SignBlockEntity sb)) return;
        String[] lines = {"민방위", "지하 대피소", overrun ? "출입 금지" : "수용 인원 60명", overrun ? "감염 확인" : "방역 검사 필수"};
        ListTag msgs = new ListTag();
        for (String s : lines) msgs.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(s), l.registryAccess())));
        CompoundTag front = new CompoundTag();
        front.put("messages", msgs);
        front.putString("color", "black");
        front.putBoolean("has_glowing_text", false);
        CompoundTag tag = new CompoundTag();
        tag.put("front_text", front);
        sb.loadWithComponents(tag, l.registryAccess());
    }

    /** 뚫린 대피소: 철문 뜯김, 발전기 꺼짐, 피 자국·거미줄, 감염된 인간 */
    private static void ruin(WorldGenLevel l, BlockPos c, RandomSource r) {
        l.setBlock(c.offset(0, DEPTH, 20), Blocks.AIR.defaultBlockState(), 2);
        l.setBlock(c.offset(0, DEPTH + 1, 20), Blocks.AIR.defaultBlockState(), 2);
        l.setBlock(c.offset(0, 2, -17), Blocks.STONE_BRICKS.defaultBlockState(), 2);
        l.setBlock(c.offset(0, 2, -16), Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, false), 2);
        for (int i = 0; i < 40; i++) {
            BlockPos p = c.offset(r.nextInt(29) - 14, -1, r.nextInt(22) - 17);
            if (l.getBlockState(p.above()).isAir()) l.setBlock(p, Blocks.RED_CONCRETE_POWDER.defaultBlockState(), 2);
        }
        for (int i = 0; i < 24; i++) {
            BlockPos p = c.offset(r.nextInt(29) - 14, 3, r.nextInt(22) - 17);
            if (l.getBlockState(p).isAir()) l.setBlock(p, Blocks.COBWEB.defaultBlockState(), 2);
        }
        int n = 4 + r.nextInt(3);
        for (int i = 0; i < n; i++) {
            Mob m = ModEntities.INFECTED_HUMAN.get().create(l.getLevel());
            if (m == null) continue;
            m.moveTo(c.getX() + r.nextInt(11) - 5 + 0.5, c.getY(), c.getZ() + r.nextInt(9) - 7 + 0.5, r.nextFloat() * 360, 0);
            m.finalizeSpawn(l, l.getCurrentDifficultyAt(c), MobSpawnType.STRUCTURE, null);
            m.setPersistenceRequired();
            l.addFreshEntityWithPassengers(m);
        }
    }
}

package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachData;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * 국가 세력 등장 방식 (1분마다 플레이어 주변을 살핌)
 *  - 마을: 주민이 2명 이상 있는 곳에 시민 2~4명(최대 6명)과 경찰 2인 1조가 자리 잡음 (그 마을이 거점, 사라지지 않음)
 *  - 들판 순찰: 경찰 2~3명 → 잠식이 진행될수록 방역군 분대(소총수 + 기관총 사수)가 대신 순찰
 *  - 피난민 무리: 잠식 1단계부터 시민 3~5명이 방역군 1~2명을 따라 이동
 *  - 검문소: 월드 생성 때 드물게 (CheckpointFeature)
 */
public final class StateSpawns {
    public static void tick(MinecraftServer server) {
        long t = server.getTickCount();
        if (t % 1200 != 300) return;
        ServerLevel l = server.overworld();
        int phase = EncroachData.get(server).phase();
        for (ServerPlayer p : l.players()) {
            if (p.isSpectator()) continue;
            RandomSource r = l.random;
            village(l, p, r);
            if (!l.getEntitiesOfClass(PmcEntity.class, p.getBoundingBox().inflate(96, 48, 96), e -> e.role.faction == PmcEntity.Faction.STATE && e.home == null).isEmpty()) continue;
            float roll = r.nextFloat();
            if (roll < 0.10F + phase * 0.02F) fieldPatrol(l, p, phase, r);
            else if (phase >= 1 && roll < 0.18F + phase * 0.03F) refugees(l, p, r);
        }
    }

    private static void village(ServerLevel l, ServerPlayer p, RandomSource r) {
        List<Villager> vs = l.getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(64, 24, 64));
        if (vs.size() < 2) return;
        double x = 0, z = 0;
        for (Villager v : vs) { x += v.getX(); z += v.getZ(); }
        x /= vs.size(); z /= vs.size();
        BlockPos c = PmcSpawns.surface(l, x, z);
        if (c == null) return;
        AABB box = new AABB(c).inflate(56, 24, 56);
        int citizens = l.getEntitiesOfClass(PmcEntity.class, box, e -> e.role == PmcEntity.Role.CITIZEN).size();
        int police = l.getEntitiesOfClass(PmcEntity.class, box, e -> e.role.armedState()).size();
        if (p.distanceToSqr(x, p.getY(), z) < 20 * 20) return;               // 눈앞에서 생기지는 않게
        if (citizens < 6 && r.nextFloat() < 0.6F) {
            List<PmcEntity> list = spawn(l, c, r, roles(PmcEntity.Role.CITIZEN, 2 + r.nextInt(3)), 8);
            for (PmcEntity e : list) { e.setHome(c); l.addFreshEntity(e); }
        }
        if (police == 0 && r.nextFloat() < 0.45F) {
            List<PmcEntity> sq = spawn(l, c, r, roles(PmcEntity.Role.POLICE, 2), 3);
            for (PmcEntity e : sq) { e.setHome(c); l.addFreshEntity(e); }
            PmcSquad.form(sq, c);
        }
    }

    private static void fieldPatrol(ServerLevel l, ServerPlayer p, int phase, RandomSource r) {
        BlockPos at = around(l, p, 48, 72, r);
        if (at == null) return;
        List<PmcEntity.Role> rs = new ArrayList<>();
        if (phase <= 1 || r.nextFloat() < 0.6F - phase * 0.12F) {           // 경찰 순찰 (가끔 기동대 섞임)
            rs.add(PmcEntity.Role.POLICE);
            rs.add(r.nextFloat() < 0.3F ? PmcEntity.Role.POLICE_RIOT : PmcEntity.Role.POLICE);
            if (r.nextBoolean()) rs.add(PmcEntity.Role.POLICE);
        } else {                                                            // 방역군 분대
            int n = 3 + r.nextInt(3);
            for (int i = 0; i < n; i++) rs.add(i == 2 ? PmcEntity.Role.SOLDIER_MG : PmcEntity.Role.SOLDIER);
        }
        List<PmcEntity> sq = spawn(l, at, r, rs, 3);
        for (PmcEntity e : sq) l.addFreshEntity(e);
        PmcSquad.form(sq, null);
    }

    private static void refugees(ServerLevel l, ServerPlayer p, RandomSource r) {
        BlockPos at = around(l, p, 40, 64, r);
        if (at == null) return;
        List<PmcEntity> esc = spawn(l, at, r, roles(PmcEntity.Role.SOLDIER, 1 + r.nextInt(2)), 2);
        if (esc.isEmpty()) return;
        for (PmcEntity e : esc) l.addFreshEntity(e);
        PmcSquad.form(esc, null);
        for (PmcEntity c : spawn(l, at, r, roles(PmcEntity.Role.CITIZEN, 3 + r.nextInt(3)), 4)) {
            c.follow = esc.get(0).getUUID();
            l.addFreshEntity(c);
        }
        if (r.nextFloat() < 0.5F) for (PmcEntity t : spawn(l, at, r, roles(PmcEntity.Role.TRADER, 1), 3)) {   // 떠돌이 고물상이 함께 다니기도
            t.makeTrader(1);
            t.follow = esc.get(0).getUUID();
            l.addFreshEntity(t);
        }
    }

    public static List<PmcEntity.Role> roles(PmcEntity.Role r, int n) { List<PmcEntity.Role> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(r); return l; }

    /** 역할 목록대로 at 주변 spread 칸 안에 만들어 둠 (월드에 넣는 건 부르는 쪽에서) */
    public static List<PmcEntity> spawn(ServerLevelAccessor l, BlockPos at, RandomSource r, List<PmcEntity.Role> roles, int spread) {
        List<PmcEntity> out = new ArrayList<>();
        for (PmcEntity.Role role : roles) {
            var type = switch (role) {
                case POLICE -> ModEntities.STATE_POLICE.get();
                case POLICE_RIOT -> ModEntities.STATE_POLICE_RIOT.get();
                case SOLDIER -> ModEntities.STATE_SOLDIER.get();
                case SOLDIER_MG -> ModEntities.STATE_SOLDIER_MG.get();
                case TRADER -> ModEntities.TRADER.get();
                default -> ModEntities.CITIZEN.get();
            };
            PmcEntity e = type.create(l.getLevel());
            if (e == null) continue;
            BlockPos s = at.offset(r.nextInt(2 * spread + 1) - spread, 0, r.nextInt(2 * spread + 1) - spread);
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
            e.moveTo(s.getX() + 0.5, y, s.getZ() + 0.5, r.nextFloat() * 360, 0);
            e.finalizeSpawn(l, l.getCurrentDifficultyAt(s), MobSpawnType.EVENT, null);
            out.add(e);
        }
        return out;
    }

    private static BlockPos around(ServerLevel l, ServerPlayer p, double min, double max, RandomSource r) {
        for (int i = 0; i < 10; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = min + r.nextDouble() * (max - min);
            BlockPos b = PmcSpawns.surface(l, p.getX() + Math.cos(a) * d, p.getZ() + Math.sin(a) * d);
            if (b != null) return b;
        }
        return null;
    }

    private StateSpawns() {}
}

package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.network.GaugePayloads;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 잠식 측정기 단말기에 보낼 정보를 서버에서 모음.
 *  - 잠식: 단계·점수·다음 단계·점수 고정·경과 일수
 *  - 탐지: 반경 48칸 감염체 수, 레이더용 상대 위치(최대 24개)
 *  - 진영: 반경 48칸 국가 세력·민간인·ACR 인원 수, 국가 세력 수배 여부
 *  - 생체: 균사 침투 최대 단계 (나머지 체력·허기·효과·좌표는 클라이언트가 직접 앎)
 *  - 지역 지도: 플레이어가 확보한 지도만. 플레이어 영구 데이터 "encroach_maps" 에 저장 (id → 이름, 중심, 반경, 64×64 색)
 *    지역 지도 아이템/보상은 이후 추가 → {@link #grantMap} 하나만 부르면 됨. 지금은 테스트 명령 /encroach map scan 으로 확보 가능
 */
public final class GaugeData {
    private GaugeData() {}
    public static final int SCAN_R = 48, MAP_N = 64;
    private static final String KEY = "encroach_maps";

    public static void send(ServerPlayer p, boolean open) {
        PacketDistributor.sendToPlayer(p, new GaugePayloads.Data(open, build(p, open)));
    }

    private static CompoundTag build(ServerPlayer p, boolean withMaps) {
        CompoundTag t = new CompoundTag();
        EncroachData d = EncroachData.get(p.server);
        t.putInt("Phase", d.phase());
        t.putInt("MaxPhase", EncroachData.MAX_PHASE);
        t.putLong("Points", d.points());
        t.putLong("Next", d.nextPhasePoints());
        t.putInt("Lock", d.lockTicks());
        t.putLong("Day", p.level().getDayTime() / 24000L + 1);
        t.putInt("InfMax", EncroachConfig.INFECTION_MAX_LEVEL.get());
        // ---- 탐지 (레이더)
        ListTag blips = new ListTag();
        int count = 0;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(SCAN_R),
                x -> DetectorUtil.isDetectable(x) && x.distanceToSqr(p) < SCAN_R * SCAN_R)) {
            count++;
            if (blips.size() < 24) {
                CompoundTag b = new CompoundTag();
                b.putFloat("X", (float) (e.getX() - p.getX())); b.putFloat("Z", (float) (e.getZ() - p.getZ()));
                b.putFloat("Y", (float) (e.getY() - p.getY()));
                b.putBoolean("Big", e.getMaxHealth() >= 100);
                blips.add(b);
            }
        }
        t.putInt("Count", count);
        t.put("Blips", blips);
        t.putBoolean("Static", DetectorUtil.jammed(p, 8.0));                               // 나흐체러 8칸 안: 화면 지직거림 (자신은 끝까지 안 보임)
        // ---- 진영: 반경 안 인원 수, 국가 세력 수배 여부
        int st = 0, cv = 0, acr = 0;
        for (com.example.encroach.entity.npc.PmcEntity e : p.level().getEntitiesOfClass(com.example.encroach.entity.npc.PmcEntity.class, p.getBoundingBox().inflate(SCAN_R),
                x -> x.isAlive() && x.distanceToSqr(p) < SCAN_R * SCAN_R)) {
            if (e.role.faction == com.example.encroach.entity.npc.PmcEntity.Faction.ACR) acr++;
            else if (e.civilian()) cv++;
            else st++;
        }
        t.putInt("FState", st); t.putInt("FCiv", cv); t.putInt("FAcr", acr);
        if (p.level() instanceof net.minecraft.server.level.ServerLevel sl) {                     // 격리 도시: 지금 구역과 위험도
            com.example.encroach.world.city.CityPlan.District dist = DistrictEvents.at(sl, p.blockPosition());
            if (dist != null) { t.putString("District", dist.id); t.putInt("Danger", dist.danger); }
        }
        t.putBoolean("Wanted", com.example.encroach.entity.npc.StateLaw.wanted(p, p.level().getGameTime()));
        if (withMaps) t.put("Maps", p.getPersistentData().getCompound(KEY).copy());
        return t;
    }

    /** 지역 지도 확보: 중심(cx, cz) 반경 r 칸을 64×64 칸으로 내려다본 색을 찍어 저장. 불러오지 않은 곳은 비워 둠 */
    public static void grantMap(ServerPlayer p, String id, String name, int cx, int cz, int r) {
        ServerLevel l = p.serverLevel();
        int[] px = new int[MAP_N * MAP_N];
        for (int j = 0; j < MAP_N; j++)
            for (int i = 0; i < MAP_N; i++) {
                int x = cx - r + (int) ((i + 0.5) * 2 * r / MAP_N), z = cz - r + (int) ((j + 0.5) * 2 * r / MAP_N);
                if (!l.hasChunk(x >> 4, z >> 4)) continue;
                int y = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                BlockPos bp = new BlockPos(x, y, z);
                BlockState s = l.getBlockState(bp);
                MapColor mc = s.getMapColor(l, bp);
                int shade = y > l.getSeaLevel() + 20 ? 2 : y < l.getSeaLevel() - 2 ? 0 : 1;
                if (mc == MapColor.NONE) continue;
                int mod = shade == 2 ? 255 : shade == 0 ? 180 : 220, c = mc.col;            // 높을수록 밝게 (ARGB)
                px[j * MAP_N + i] = 0xFF000000 | ((c >> 16 & 255) * mod / 255) << 16 | ((c >> 8 & 255) * mod / 255) << 8 | (c & 255) * mod / 255;
            }
        CompoundTag m = new CompoundTag();
        m.putString("Name", name);
        m.putInt("CX", cx); m.putInt("CZ", cz); m.putInt("R", r);
        m.putString("Dim", l.dimension().location().toString());
        m.putIntArray("Px", px);
        CompoundTag all = p.getPersistentData().getCompound(KEY);
        all.put(id, m);
        p.getPersistentData().put(KEY, all);
    }

    /** 요구 #187: 지역 지도 칩 업로드 — 도시 지도는 그림 대신 도시 id 만 저장 (단말기가 세계 생성기로 직접 그림) */
    public static void grantCity(ServerPlayer p, com.example.encroach.world.geo.Places.City c) {
        CompoundTag m = new CompoundTag();
        m.putString("Name", c.name);
        m.putInt("City", c.id);
        m.putInt("CX", c.x); m.putInt("CZ", c.z); m.putInt("R", com.example.encroach.world.city.RegionMap.radius(c));
        m.putString("Dim", "minecraft:overworld");
        m.putLong("T", p.level().getGameTime());
        CompoundTag all = p.getPersistentData().getCompound(KEY);
        all.put(com.example.encroach.item.MapChipItem.mapId(c.id), m);
        p.getPersistentData().put(KEY, all);
    }
    /** 단말기를 [F3] 지역 지도 · 이 지도로 열기 */
    public static void sendMap(ServerPlayer p, String id) {
        CompoundTag t = build(p, true);
        t.putInt("OpenTab", 2); t.putString("OpenMap", id);
        PacketDistributor.sendToPlayer(p, new GaugePayloads.Data(true, t));
    }

    public static void clearMaps(ServerPlayer p) { p.getPersistentData().remove(KEY); }
    public static boolean hasMap(ServerPlayer p, String id) { return p.getPersistentData().getCompound(KEY).contains(id); }
}

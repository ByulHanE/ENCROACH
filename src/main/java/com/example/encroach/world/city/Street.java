package com.example.encroach.world.city;

import com.example.encroach.world.city.CityPlan.Grid;
import com.example.encroach.world.city.TownGen.Zone;
import com.example.encroach.world.geo.Obj;
import com.example.encroach.world.geo.Places;

import static com.example.encroach.world.city.Pal.*;

/**
 * 도로 위·인도 오브젝트 (열 단위). 가로등(인도 바깥, 30칸마다, 갓이 도로 쪽), 신호등(교차로 네 모서리),
 * 소화전·벤치·쓰레기통·우체통·주차 요금기(인도 안쪽), 버스 정류장(대로), 맨홀, 교외 전신주,
 * 차선 위 버려진 차들(승용차·경찰차·구급차·버스·소방차), 가끔 검문소 차단벽 + 라바콘.
 */
public final class Street {
    private Street() {}
    static final int G = CityPlan.GROUND, MIN = CityPlan.MIN_Y;

    static void props(int x, int z, Grid g, int lx, int lz, boolean av, boolean st, Zone zone, Places.City c, short[] col) {
        int side = g.side();
        boolean suburb = zone == Zone.SUBURB || zone == Zone.TOWN;
        if (av && st) {                                                       // 교차로 모서리 신호등
            boolean cornerX = lx == 0 || lx == g.aw() - 1, cornerZ = lz == 0 || lz == g.sw() - 1;
            if (cornerX && cornerZ && !suburb || cornerX && cornerZ && zone == Zone.TOWN && Math.floorMod(Math.floorDiv(x - g.ox(), g.px()), 2) == 0) {
                int f = lz == 0 ? (lx == 0 ? 2 : 1) : (lx == 0 ? 3 : 0);
                Obj.put(col, MIN, Obj.TRAFFIC_LIGHT, f, x, G + 1, z, x, z);
            }
            checkpoint(x, z, g, lx, lz, c, col);
            return;
        }
        // 도로 방향: along = 길 따라 좌표, across = 가로 위치(0 = 서/북쪽 끝), W = 폭
        int across = av ? lx : lz, W = av ? g.aw() : g.sw(), along = av ? z : x;
        boolean low = across < W / 2;                                     // 서쪽(대로) / 북쪽(도로) 인도 쪽
        int f = av ? (low ? 1 : 3) : (low ? 2 : 0);                       // 도로 가운데를 바라보는 방향
        // 가로등: 기둥 = 인도 바깥 줄, 갓 = 한 칸 도로 쪽 (원점 = 갓 칸)
        if ((across <= 1 || across >= W - 2) && Math.floorMod(along, 30) == 0) {
            int headAcross = low ? 1 : W - 2;
            int hx = av ? x - lx + headAcross : x, hz = av ? z : z - lz + headAcross;
            Obj.put(col, MIN, Obj.STREET_LAMP, f, hx, G + 1, hz, x, z);
        }
        if (across == 0 || across == W - 1) {
            if (suburb && Math.floorMod(along, 28) == 14) Obj.put(col, MIN, Obj.POWER_POLE, f, x, G + 1, z, x, z);
            if (!suburb && av) {                                               // 버스 정류장: 3칸, 대로 2블록마다
                for (int s2 = 0; s2 < 3; s2++) {
                    int a = along - s2;
                    if (Math.floorMod(a, g.pz() * 2) != 30) continue;
                    Obj.put(col, MIN, Obj.BUS_STOP, f, x, G + 1, f == 1 ? a : a + 2, x, z);
                }
            }
        }
        // 인도 안쪽 줄: 길 한 토막(교차로 사이)마다 몇 개만, 자리도 토막마다 다르게 (주기적으로 반복되지 않음)
        int period = av ? g.pz() : g.px(), cross = av ? g.sw() : g.aw();
        int segIdx = Math.floorDiv(along - (av ? g.oz() : g.ox()), period), seg = Math.floorMod(along - (av ? g.oz() : g.ox()), period);
        int len = period - cross;                                              // 토막 길이 (교차로 빼고)
        int pos = seg - cross;                                                 // 토막 안 위치 0..len-1
        if ((across == 1 || across == W - 2) && pos >= 0 && pos < len) {
            int sk = Noise.hash(segIdx, low ? 1 : 2, av ? 3 : 4, c.x * 13 + c.z + 960);
            boolean dense = zone == Zone.CORE || zone == Zone.INNER;
            java.util.function.IntUnaryOperator at = salt -> 3 + (int) (Noise.rnd(sk, salt, 1, 961) * Math.max(1, len - 6));
            if (Noise.rnd(sk, 1, 2, 962) < (dense ? 0.75 : 0.45) && pos == (Noise.rnd(sk, 1, 3, 963) < 0.5 ? 3 : len - 4)) set(col, G + 1, FIRE_HYDRANT[f]);   // 소화전: 모퉁이 가까이 하나
            else if (Noise.rnd(sk, 2, 2, 964) < (dense ? 0.5 : 0.2) && pos == at.applyAsInt(2)) set(col, G + 1, STREET_TRASHCAN[f]);
            else if (dense && Noise.rnd(sk, 3, 2, 965) < 0.12 && pos == len - 6) set(col, G + 1, MAILBOX[f]);
            else if (dense && Noise.rnd(sk, 4, 2, 966) < 0.35) {                // 주차 요금기: 토막 일부에만 6칸 간격 몇 개
                int m0 = at.applyAsInt(4), n = 2 + (sk >>> 4 & 3);
                if (pos >= m0 && pos < m0 + n * 7 && (pos - m0) % 7 == 0 && pos < len - 3) Obj.put(col, MIN, Obj.METER, f, x, G + 1, z, x, z);
            }
            int b0 = at.applyAsInt(5);
            if (Noise.rnd(sk, 5, 2, 967) < (av ? 0.3 : 0.12) && (pos == b0 || pos == b0 + 1) && b0 + 1 < len - 2) {   // 벤치 2칸 (도로를 바라봄)
                int a = along - (pos - b0);
                boolean plus = f == 1 || f == 0;
                int o = plus ? a : a + 1;
                Obj.put(col, MIN, Obj.BENCH, f, av ? x : o, G + 1, av ? o : z, x, z);
            }
        }
        if (across >= side && across < W - side) {                             // 차도
            // 맨홀: 토막마다 0~2개, 차로 아무 곳 (노면 위에 얹힘)
            if (pos >= 2 && pos < len - 2) {
                int mk = Noise.hash(segIdx, av ? 5 : 6, c.id, 968);
                for (int i = 0; i < 2; i++) {
                    if (Noise.rnd(mk, i, 1, 969) > 0.55) continue;
                    int mp = 2 + (int) (Noise.rnd(mk, i, 2, 970) * (len - 4));
                    int ma = side + 1 + (int) (Noise.rnd(mk, i, 3, 971) * Math.max(1, W - 2 * side - 2));
                    if (pos == mp && across == ma && CityBuild.get(col, G) == ASPHALT) set(col, G, MANHOLE_ROAD);      // 노면과 같은 높이에 박힌 맨홀
                }
            }
            vehicles(x, z, g, across, along, W, side, av, c, zone, col);
        }
    }

    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    /** 차선 위 차: 차로 가운데, 23칸 주기로 확률적으로. 방향 = 차로 쪽(우측통행) */
    static void vehicles(int x, int z, Grid g, int across, int along, int W, int side, boolean av, Places.City c, Zone zone, short[] col) {
        int lanesW = W - 2 * side, laneW = lanesW / 2;
        for (int half = 0; half < 2; half++) {
            int a0 = side + half * laneW;                                         // 이 방향 차로 시작
            for (int back = 0; back < 11; back++) {
                int anchor = along - back;
                if (Math.floorMod(anchor, 23) != 0) continue;
                int seg = av ? Math.floorMod(anchor - g.oz(), g.pz()) : Math.floorMod(anchor - g.ox(), g.px()), segLen = av ? g.pz() : g.px(), cross = av ? g.sw() : g.aw();
                if (seg < cross + 2 || seg + 11 > segLen - 1) continue;              // 교차로에 걸치지 않게
                int h = Noise.hash(anchor, a0, av ? 1 : 2, c.x * 7 + 955);
                if ((h & 255) > (zone == Zone.CORE || zone == Zone.INNER ? 90 : 50)) continue;
                Obj.Kind k;
                int r = (h >>> 8) % 100;
                if (r < 62) k = Obj.SEDAN; else if (r < 74) k = Obj.POLICE_CAR; else if (r < 84) k = Obj.AMBULANCE; else if (r < 93) k = Obj.BUS; else k = Obj.FIRE_TRUCK;
                if (k.w() > laneW) k = Obj.SEDAN;
                int f = av ? (half == 0 ? 0 : 2) : (half == 0 ? 3 : 1);
                int laneStart = a0 + (laneW - k.w()) / 2;
                // 원점(부품 0) 세계 좌표: 북쪽 정면 기준 i = 가로, k = 길이. 방향별로 원점 모서리가 다름
                int ox, oz;
                int L = k.d() - 1, Wd = k.w() - 1;
                if (av) {
                    int xl = g.ox() + Math.floorDiv(x - g.ox(), g.px()) * g.px() + laneStart;
                    if (f == 0) { ox = xl; oz = anchor; } else { ox = xl + Wd; oz = anchor + L; }
                } else {
                    int zl = g.oz() + Math.floorDiv(z - g.oz(), g.pz()) * g.pz() + laneStart;
                    if (f == 3) { ox = anchor; oz = zl + Wd; } else { ox = anchor + L; oz = zl; }
                }
                Obj.put(col, MIN, k, f, ox, G + 1, oz, x, z);
            }
        }
    }

    /** 일부 교차로: 검문소 (차단벽 줄 + 라바콘) */
    static void checkpoint(int x, int z, Grid g, int lx, int lz, Places.City c, short[] col) {
        int bx = Math.floorDiv(x - g.ox(), g.px()), bz = Math.floorDiv(z - g.oz(), g.pz());
        if (Noise.rnd(bx, bz, c.x, 956) > 0.12) return;
        if (lz == g.sw() / 2 && lx >= g.side() && lx < g.aw() - g.side()) {
            if (Math.floorMod(lx - g.side(), 2) == 0 && lx + 1 < g.aw() - g.side()) Obj.put(col, MIN, Obj.BARRIER, 0, x, G + 1, z, x, z);
            else if (Math.floorMod(lx - g.side(), 2) == 1) Obj.put(col, MIN, Obj.BARRIER, 0, x - 1, G + 1, z, x, z);
        }
        if (lz == g.sw() / 2 + 2 && Math.floorMod(lx, 3) == 0 && Noise.rnd(x, 1, z, 957) < 0.6) set(col, G + 1, TRAFFIC_CONE[0]);
    }
}

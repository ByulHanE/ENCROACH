package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #205 새솔빛여자고등학교 확장판 1.5배 (91×67 · 4층 · 층고 6 · 앞마당) — 고등학교 블록 중 일부를 이 학교로 바꿈 (블록이 95×(67+앞마당 6+3) 이상일 때).
 * 칸 · 오브젝트 = PlanData.SCHOOL (tools/plans, 도면 tools/reference/expanded15/새솔빛여고_확장판). 정면 = 남쪽(돌리지 않음).
 * 높이: 1층 바닥 y0 · y1–6, 2층 바닥 y7, 3층 y14, 4층 y21, 지붕 y28 + 파라펫 y29.
 * 엔진(PlanHouse)이 벽 · 창 · 문 · 방 바닥 · 오브젝트를 놓고, 여기서 덧붙이는 것: 반 꺾임 계단 둘(계단A x1–8 · 계단B x53–61) · 승강기 ·
 * 1층 계단식 스탠드(4단, 단마다 색 방석) · 3개 층 보이드 + 유리 천창 · 4층 천창 광장(체크무늬 바닥) · 벽돌 매스 엇갈림 · 회색 패널 계단실 ·
 * 흰 창틀 · 중앙현관 유리 캐노피 · 현판 · 교표 · 녹음 부스 유리 · 보건실 커튼 · 앞마당(반원 스탠드 · 원형 벤치 · 게양대 · 교문).
 */
public final class GirlsHigh {
    private GirlsHigh() {}
    static final int G = CityPlan.GROUND, PW = 91, PD = 67, M = 4, H = 32, YARD_MIN = 6;
    static final int N = 0, E = 1, S = 2, WE = 3;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    // ================================================================== 블록에 넣기
    /** 이 블록에 들어가는지 (폭 95 · 깊이 67 + 앞마당 6 + 담 3 이상) */
    public static boolean fits(int x0, int z0, int x1, int z1) { return x1 - x0 >= PW + 4 && z1 - z0 >= PD + YARD_MIN + 3; }
    /** 고등학교 블록 중 이 학교로 바꾸는 곳 (들어가는 블록의 60%) */
    public static boolean pick(int bx, int bz, int cid) { return Noise.rnd(bx, bz, cid, 1810) < 0.6; }
    static int ox(int x0, int x1) { return x0 + (x1 - x0 - PW) / 2; }
    static int oz(int z0) { return z0 + 2; }
    /** 앞마당 깊이 (건물 앞 ~ 남쪽 담 앞) */
    static int yardD(int z0, int z1) { return Math.min(24, z1 - 2 - (oz(z0) + PD)); }

    public static void column(int x, int z, int x0, int z0, int x1, int z1, int key, short[] col) {
        int ox = ox(x0, x1), oz = oz(z0), yd = yardD(z0, z1);
        set(col, G, GRASS);
        for (int y = G + 1; y <= G + H; y++) set(col, y, AIR);
        boolean intact = Noise.rnd(key, 3, 7, 1811) < CityBuild.INTACT;
        int gx = ox + 41;
        // 블록 둘레 철망 담장 (교문 x39–43 은 비움) · 교문에서 길까지 판석 길
        java.util.function.BiPredicate<Integer, Integer> at = (fx, fz) -> {
            boolean ring = (fx == x0 + 1 || fx == x1 - 2 || fz == z0 + 1 || fz == z1 - 2) && fx >= x0 + 1 && fx <= x1 - 2 && fz >= z0 + 1 && fz <= z1 - 2;
            return ring && !(fz == z1 - 2 && Math.abs(fx - gx) <= 2);
        };
        if (at.test(x, z)) { Facility.chainFence(col, x, z, at, 3); return; }
        int lx = x - ox, lz = z - oz;
        if (lz >= PD + yd && Math.abs(x - gx) <= 2) { set(col, G, Noise.rnd(x, 1, z, 1812) < 0.7 ? SIDEWALK : STONEBRICK); return; }
        boolean any = false;
        if (lx >= 0 && lx < PW && lz >= PD && lz < PD + yd) {                                       // 앞마당
            PlanHouse.T y = yard(yd);
            for (int k = 0; k < y.H; k++) { short v = y.g(lx, k, lz - PD); if (v >= 0) set(col, G + k, v); }
            any = true;
        }
        if (lx >= -M && lx < PW + M && lz >= -M && lz < PD + M) {                                  // 건물 틀 (여유 칸: 캐노피 · 현판)
            for (int k = 0; k < H; k++) {
                short v = TPL.g(lx, k, lz);
                if (v < 0) continue;
                if (!intact && (v == PANE_CLEAR[0] || v == PANE_CLEAR[1] || v == GLASS) && Noise.rnd(x, k, z, 1814) < 0.3) v = AIR;
                set(col, G + k, v);
            }
            any = true;
        }
        if (!any && Noise.rnd(x, 5, z, 1813) < (intact ? 0.03 : 0.12)) set(col, G + 1, SHORT_GRASS);
    }

    // ================================================================== 건물 틀
    static final int[] BASE = {0, 7, 14, 21};
    static final int ROOF = 28;
    static final PlanHouse.T TPL = PlanHouse.build(spec(), 0, H - 1, M);
    static PlanHouse.Spec spec() {
        PlanHouse.Spec sp = new PlanHouse.Spec() {
            @Override void extra(PlanHouse.T t) { decorate(this, t); }
        }.floors(PlanData.SCHOOL_F);
        // 계단실 · 승강기 칸(s) → 방(Y: 계단은 여기서 반 꺾임으로 직접), 1층 스탠드 칸(t) → 방(T)
        for (PlanHouse.Floor f : sp.floors) for (char[] row : f.g) for (int x = 0; x < row.length; x++) {
            if (row[x] == 's') row[x] = 'Y';
            else if (row[x] == 't') row[x] = 'T';
        }
        sp.objs = PlanData.SCHOOL_O;
        sp.wallExt = BRICKS; sp.wallInt = CONC_W; sp.lintel = CONC_W; sp.found = CONC_G; sp.slab = SMOOTH_STONE_B;
        sp.roof = SMOOTH_STONE_B; sp.parapet = BRICKS; sp.pillar = QUARTZ_PILLAR; sp.marble = QUARTZ; sp.terrace = SMOOTH_STONE_B;
        sp.lights = false;                                                                          // 보이드에 뜨는 조명 막으려고 decorate 에서 먼저 놓음
        sp.floorMat.put('C', WG_TC); sp.floorMat.put('B', OAK_PLANKS); sp.floorMat.put('E', OAK_PLANKS); sp.floorMat.put('V', SPRUCE_PLANKS);
        sp.floorMat.put('L', BIRCH_PLANKS); sp.floorMat.put('W', CONC_LG); sp.floorMat.put('Y', CONC_LG); sp.floorMat.put('T', OAK_PLANKS);
        return sp;
    }


    static void decorate(PlanHouse.Spec sp, PlanHouse.T t) {
        for (PlanHouse.Floor f : sp.floors) PlanHouse.lights(t, sp, f);
        facade(sp, t);
        stairs(t, 1, 6); stairs(t, 53, 59);
        elevator(t);
        voidAndSky(t);
        stand(t);
        details(t);
    }

    // ------------------------------------------------------------------ 외관: 벽돌 매스 · 회색 패널 계단실 · 흰 창틀 · 매스 엇갈림 · 캐노피 · 현판
    static short extMat(int x, int z) {
        boolean cx = x == 0 || x == PW - 1, cz = z == 0 || z == PD - 1;
        if (cx && cz) return MUD_BRICKS;
        if (z == 0 && (x <= 15 || x >= 52 && x <= 62)) return CONC_LG;                             // 북쪽 계단실 · 승강기
        if (z == PD - 1 && x >= 31 && x <= 50) return CONC_LG;                                     // 중앙현관 매스
        if (z == PD - 1 && (x >= 15 && x <= 30 || x >= 62 && x <= 75)) return B_BRICK_RED;          // 앞으로 나온 밝은 벽돌 매스
        if (x == PW - 1 && z >= 22 && z <= 50 || x == 0 && z >= 19 && z <= 45) return B_BRICK_RED;
        return BRICKS;
    }
    static void facade(PlanHouse.Spec sp, PlanHouse.T t) {
        for (int x = 0; x < PW; x++) for (int z = 0; z < PD; z++) {
            if (!(x == 0 || x == PW - 1 || z == 0 || z == PD - 1)) continue;
            short m = extMat(x, z);
            for (int y = 1; y <= ROOF + 1; y++) if (t.g(x, y, z) == BRICKS) t.s(x, y, z, m);
            for (int b : BASE) {                                                                    // 흰 창틀 아래턱 (1층 현관 유리벽 빼고)
                char c = sp.floors[b / 7].at(x, z);
                if (c == 'g' && !(b == 0 && z == PD - 1 && x >= 31 && x <= 50)) t.s(x, b + 1, z, CONC_W);
            }
        }
        // 남쪽 매스 엇갈림: 밝은 벽돌 매스 둘이 1칸 앞으로 — 층마다 띠 + 양 끝 기둥 (z67)
        for (int[] m : new int[][]{{15, 30}, {62, 75}}) {
            for (int x = m[0]; x <= m[1]; x++) for (int y : new int[]{7, 14, 21, 28, 29}) t.s(x, y, PD, B_BRICK_RED);
            for (int x : new int[]{m[0], m[1]}) for (int y = 1; y <= 29; y++) t.s(x, y, PD, B_BRICK_RED);
        }
        for (int y = 1; y <= 29; y++) { t.s(31, y, PD, CONC_LG); t.s(50, y, PD, CONC_LG); }              // 회색 현관 매스 날개벽
        // 중앙현관 유리 캐노피 (x34–47, z67–70, y5) · 철 기둥
        for (int x = 34; x <= 47; x++) for (int z = PD; z <= PD + 3; z++) t.s(x, 5, z, x == 34 || x == 47 || z == PD + 3 ? IRON_BLOCK : GLASS);
        for (int x : new int[]{34, 47}) for (int y = 1; y <= 4; y++) t.s(x, y, PD + 3, IRON_BARS);
        // 학교 이름 현판 (왼쪽 매스 4층 위 y26–27) + 교표
        t.obj(Obj.SAESOLBIT_PLAQUE, S, 3, PD, 10, PD, 26);
        t.obj(Obj.SAESOLBIT_EMBLEM, S, 11, PD, 13, PD, 25);
        // 옥상 실외기 (2×2) 넷
        for (int[] p : new int[][]{{40, 4}, {70, 6}, {60, 56}, {16, 56}})
            if (t.g(p[0], ROOF, p[1]) == SMOOTH_STONE_B) t.fill(p[0], ROOF + 1, p[1], p[0] + 1, ROOF + 1, p[1] + 1, CONC_LG);
    }

    // ------------------------------------------------------------------ 반 꺾임 계단: 서쪽 줄(xa..xa+2) 북쪽으로 4단 → 북쪽 참(z1–4) → 동쪽 줄(xb..xb+2) 남쪽으로 3단 (층 사이 7칸)
    static void stairs(PlanHouse.T t, int xa, int xb) {
        for (int i = 0; i < 3; i++) {
            int b = BASE[i];
            for (int x = xa; x <= xb + 2; x++) for (int z = 1; z <= 11; z++) for (int y = b + 1; y < b + 7; y++) t.s(x, y, z, AIR);
            for (int k = 0; k < 4; k++) {                                                          // 1구간: z8 → z5 (b+1 .. b+4)
                int z = 8 - k, y = b + 1 + k;
                for (int x = xa; x <= xa + 2; x++) { t.fill(x, b + 1, z, x, y - 1, z, CONC_LG); t.s(x, y, z, t.dir(LG_CONC_STAIR, N)); }
            }
            t.fill(xa, b + 1, 1, xb + 2, b + 4, 4, CONC_LG);                                       // 참 (b+4)
            t.fill(xa + 3, b + 1, 5, xb - 1, b + 6, 8, CONC_LG);                                  // 가운데 벽 (두 구간 사이)
            for (int k = 0; k < 3; k++) {                                                          // 2구간: z5 → z7 (b+5 .. b+7 = 위층 바닥 높이) — 아래 칸은 비움(아래층 2구간 머리 위)
                int z = 5 + k, y = b + 5 + k;
                for (int x = xb; x <= xb + 2; x++) { t.s(x, y, z, t.dir(LG_CONC_STAIR, S)); if (k > 0) t.s(x, y - 1, z, t.dir(LG_CONC_STAIR_TOP, N)); }
            }
            for (int x = xb; x <= xb + 2; x++) for (int z = 5; z <= 6; z++) { t.s(x, b + 7, z, AIR); t.s(x, b + 8, z, AIR); }   // 위층 바닥 구멍
        }
        int top = BASE[3];
        for (int x = xa + 3; x <= xb - 1; x++) for (int z = 5; z <= 8; z++) t.s(x, top + 1, z, t.pane(false));   // 4층: 구멍 서쪽 난간
        for (int x = xb; x <= xb + 2; x++) t.s(x, top + 1, 4, t.pane(true));                       // 4층: 구멍 북쪽 난간
    }
    /** 승강기 (x10–14 z1–7): 층마다 철판 바닥 칸 · 철문 (x12–13 z8) · 가운데 체인 */
    static void elevator(PlanHouse.T t) {
        for (int b : BASE) {
            t.fill(10, b, 1, 14, b, 7, IRON_BLOCK);
            for (int x = 12; x <= 13; x++) { t.s(x, b + 1, 8, t.dir(GDOOR_L, S)); t.s(x, b + 2, 8, t.dir(GDOOR_U, S)); }
        }
        for (int y = 1; y < ROOF; y++) if (t.g(12, y, 4) == AIR) t.s(12, y, 4, CHAIN);
    }

    // ------------------------------------------------------------------ 3개 층 보이드 (x8–26 z20–32) · 유리 천창 · 4층 천창 광장 (x28–51 z19–45, 체크무늬)
    static void voidAndSky(PlanHouse.T t) {
        for (int x = 8; x <= 26; x++) for (int z = 20; z <= 32; z++) {
            for (int y = 5; y < ROOF; y++) t.s(x, y, z, AIR);
            t.s(x, ROOF, z, (x - 8) % 6 == 0 || (z - 20) % 6 == 0 ? SMOOTH_STONE_B : GLASS);
        }
        for (int x = 0; x < PW; x++) for (int z = 0; z < PD; z++) {                                   // 지붕 빈 곳(난간 칸 위) 메우기
            short v = t.g(x, ROOF, z);
            if (v < 0 || v == AIR) t.s(x, ROOF, z, SMOOTH_STONE_B);
        }
        for (int x = 1; x < PW - 1; x++) for (int z = 1; z < PD - 1; z++)                           // 보이드 둘레 벽 위 파라펫(안쪽) 없앰
            if (t.g(x, ROOF + 1, z) == BRICKS) t.s(x, ROOF + 1, z, AIR);
        for (int x = 28; x <= 51; x++) for (int z = 19; z <= 45; z++) {
            if (t.g(x, 21, z) == BIRCH_PLANKS) t.s(x, 21, z, (x + z) % 2 == 0 ? CONC_W : CONC_LG);
            if (x >= 29 && x <= 50 && z >= 20 && z <= 44) t.s(x, ROOF, z, (x - 29) % 5 == 0 || (z - 20) % 5 == 0 ? SMOOTH_STONE_B : GLASS);
        }
    }

    // ------------------------------------------------------------------ 1층 계단식 스탠드 x10–25 z19–39: 북쪽이 높고 남쪽으로 내려가는 4단, 단 앞줄 = 계단(오르내림·걸터앉기), 단마다 색 방석
    static void stand(PlanHouse.T t) {
        short[] cp = {CARPET_RED, CARPET_BLUE, CARPET_YELLOW, CARPET_GREEN};
        for (int x = 10; x <= 25; x++) for (int z = 19; z <= 39; z++) {
            int h = z <= 23 ? 4 : z <= 28 ? 3 : z <= 33 ? 2 : 1;
            t.fill(x, 1, z, x, h, z, OAK_PLANKS);
            boolean front = z == 23 || z == 28 || z == 33 || z == 39;
            if (front) t.s(x, h, z, t.dir(OAK_STAIR, N));
            else if (x > 10 && x < 25 && (z & 1) == 0) t.s(x, h + 1, z, cp[h - 1]);
            else if (t.g(x, h + 1, z) < 0) t.s(x, h + 1, z, AIR);
        }
    }

    // ------------------------------------------------------------------ 방마다 덧붙임: 녹음 부스 유리 · 보건실 커튼 · 교표 (현관 · 로비 · 강당) · 교기
    static void details(PlanHouse.T t) {
        for (int y = 1; y <= 5; y++) {                                                             // 방송실 녹음 부스 (x76–79 z22–25), 문 x78 z26
            for (int z = 22; z <= 25; z++) t.s(80, y, z, t.pane(false));
            for (int x = 76; x <= 80; x++) if (!(x == 78 && y <= 2)) t.s(x, y, 26, t.pane(true));
        }
        for (int x = 1; x <= 2; x++) for (int y = 1; y <= 2; y++) t.s(x, y, 57, WHITE_WOOL);       // 보건실 침대 사이 흰 커튼
        t.obj(Obj.SAESOLBIT_EMBLEM, S, 32, 53, 34, 53, 3); t.obj(Obj.SAESOLBIT_EMBLEM, S, 47, 53, 49, 53, 3);   // 중앙현관 북쪽 벽 양옆
        t.obj(Obj.SAESOLBIT_EMBLEM, WE, 39, 37, 39, 39, 3);                                        // 로비 동쪽 벽
        t.obj(Obj.SAESOLBIT_EMBLEM, S, 58, 19, 60, 19, 3);                                         // 강당 무대 스크린 옆
        t.obj1(Obj.CITY_FLAG, WE, 89, 49, 1);                                                      // 교장실 교기
    }

    // ================================================================== 앞마당 (깊이 yd, z0 = 건물 앞선)
    private static final java.util.Map<Integer, PlanHouse.T> YARD = new java.util.concurrent.ConcurrentHashMap<>();
    static PlanHouse.T yard(int yd) { return YARD.computeIfAbsent(yd, GirlsHigh::buildYard); }
    static short seat(int d) { return Estate.seat(d); }
    static PlanHouse.T buildYard(int yd) {
        PlanHouse.T t = new PlanHouse.T(0, PW, yd, 0, 11, 0);
        for (int x = 0; x < PW; x++) for (int z = 0; z < yd; z++) t.s(x, 0, z, GRASS);
        // 현관 앞 포장 (x31–50, z0–3) · 가운데 산책로 x39–43 (판석)
        for (int x = 31; x <= 50; x++) for (int z = 0; z < yd; z++)
            if (z <= 3 || x >= 39 && x <= 43) t.s(x, 0, z, (x + z) % 3 == 0 ? STONEBRICK : SIDEWALK);
        // 건물 앞 화단 (z0–1, 현관 포장 밖)
        for (int x = 1; x < PW - 1; x++) for (int z = 0; z <= 1; z++) {
            if (x >= 31 && x <= 50) continue;
            t.s(x, 0, z, PODZOL);
            t.s(x, 1, z, z == 0 ? AZALEA_LEAVES : FLOWERS[(x * 7 + z) % FLOWERS.length]);
        }
        // 반원형 계단식 야외 스탠드 (서쪽 잔디, 중심 (20, 4), 반지름 4.6–8.4 남쪽 반원 세 단, 가운데 x19–21 통로) — 마당이 깊을 때만
        if (yd >= 14) {
            for (int x = 10; x <= 30; x++) for (int z = 2; z < yd; z++) {
                double r = Math.hypot(x - 20, z - 4);
                if (r <= 3.2) { t.s(x, 1, z, STONE_SLAB); continue; }
                if (z < 4 || r < 4.6 || r > 8.4 || Math.abs(x - 20) <= 1) continue;
                int tier = r < 5.6 ? 1 : r < 7.0 ? 2 : 3;
                int dx = x - 20, dz = z - 4;
                int face = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? E : WE) : S;                  // 등받이는 바깥 → 앉으면 무대(가운데)를 봄
                if (tier > 1) t.fill(x, 1, z, x, tier - 1, z, OAK_PLANKS);
                t.s(x, tier, z, t.dir(OAK_STAIR, face));
            }
        } else {
            for (int x = 14; x <= 26; x += 3) t.s(x, 1, 3, seat(N));
        }
        // 원형 벤치 (나무를 둘러싼 둥근 의자 둘, 동쪽 잔디)
        for (int[] c : new int[][]{{62, Math.min(6, yd - 4)}, {78, Math.min(8, yd - 4)}}) {
            if (c[1] < 3) continue;
            t.fill(c[0], 1, c[1], c[0], 3, c[1], OAK_LOG);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int y = 3; y <= 5; y++)
                if (Math.abs(dx) + Math.abs(dz) + (y == 5 ? 2 : 0) <= 3 && !(dx == 0 && dz == 0 && y == 3)) t.s(c[0] + dx, y, c[1] + dz, LEAVES);
            int[][] ring = {{-1, 0, WE}, {1, 0, E}, {0, -1, N}, {0, 1, S}, {-1, -1, WE}, {1, 1, E}, {1, -1, N}, {-1, 1, S}};
            for (int[] r : ring) t.s(c[0] + r[0], 1, c[1] + r[1], seat(r[2]));                       // 등받이 = 나무 쪽 → 바깥을 봄
        }
        // 산책로 양옆 벤치 (x38 · x44, 3칸 간격)
        for (int z = 5; z < yd - 1; z += 3) { t.s(37, 1, z, seat(E)); t.s(45, 1, z, seat(WE)); }
        // 게양대 3개 (x54–56, z2) — 가운데 교기(파랑)
        for (int x = 54; x <= 56; x++) {
            for (int y = 1; y <= 9; y++) t.s(x, y, 2, IRON_BARS);
            t.s(x, 10, 2, IRON_BLOCK);
            t.s(x, 8, 3, x == 55 ? AWN_BLUE : x == 54 ? WHITE_WOOL : AWN_RED); t.s(x, 9, 3, x == 55 ? AWN_BLUE : WHITE_WOOL);
        }
        // 교문 기둥 (x38 · x44, 마지막 줄) · 등 · 교명석 (현판 x27–34, 남쪽을 봄)
        int zl = yd - 1;
        for (int x : new int[]{37, 45}) { t.fill(x, 1, zl, x, 2, zl, BRICKS); t.s(x, 3, zl, LANTERN); }
        if (yd >= 8) { t.fill(27, 1, zl, 34, 1, zl, SB_SLAB); t.obj(Obj.SAESOLBIT_PLAQUE, S, 27, zl, 34, zl, 2); }
        // 나무 몇 그루
        for (int[] p : new int[][]{{5, 5}, {84, 4}, {70, yd - 3}, {6, yd - 3}}) {
            if (p[1] < 3 || t.g(p[0], 1, p[1]) >= 0) continue;
            t.fill(p[0], 1, p[1], p[0], 3, p[1], OAK_LOG);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int y = 3; y <= 5; y++)
                if (Math.abs(dx) + Math.abs(dz) + (y == 5 ? 2 : 0) <= 3 && !(dx == 0 && dz == 0 && y == 3) && t.g(p[0] + dx, y, p[1] + dz) < 0) t.s(p[0] + dx, y, p[1] + dz, LEAVES);
        }
        return t;
    }
}

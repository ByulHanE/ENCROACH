package com.example.encroach.world.city;

import static com.example.encroach.world.city.CityBuild.set;
import static com.example.encroach.world.city.CityPlan.*;
import static com.example.encroach.world.city.Pal.*;

/** 캐피톨 지구 랜드마크: 내셔널 몰(잔디·산책로·반사 연못), 돔 의사당, 오벨리스크, 기념관, 관저 */
public final class Landmarks {
    private Landmarks() {}
    static final int G = GROUND;

    // 의사당 / 오벨리스크 / 기념관 위치
    static final int CAP_X0 = -1080, CAP_X1 = -840, CAP_Z0 = 690, CAP_Z1 = 810, DOME_X = -965, DOME_Z = 750;
    static final int OB_X = 100, OB_Z = 750;
    static final int MEM_X0 = 860, MEM_X1 = 940, MEM_Z0 = 715, MEM_Z1 = 785;

    // ------------------------------------------------------------------ 몰 양옆 박물관 줄 (빈 잔디 대신)
    static final CityBuild.Bldg[] MUSEUMS = museums();
    static CityBuild.Bldg[] museums() {
        java.util.List<CityBuild.Bldg> out = new java.util.ArrayList<>();
        short[][] pal = {{B_MARBLE_WHITE, B_LIMESTONE_TRIM}, {B_LIMESTONE, B_GRANITE_ROSE}, {B_BROWNSTONE, B_LIMESTONE_TRIM}, {B_PRECAST_WARM, B_METAL_PANEL_DARK},
                {B_CURTAIN_BLUE, B_METAL_PANEL_SILVER}, {B_DECO_TERRACOTTA, B_GRANITE_DARK}};
        int i = 0;
        for (int cx = -780; cx < 980; cx += 220) {
            for (int side = 0; side < 2; side++) {
                int key = Noise.hash(cx, side, 5, 1901);
                int w = 110 + Math.floorMod(key, 80), off = Math.floorMod(key >> 8, 216 - w);
                int x0 = cx + 4 + off, x1 = x0 + w;
                if (x1 > cx + 218) x1 = cx + 218;
                int z0 = side == 0 ? 676 : 800, z1 = side == 0 ? 700 : 824;
                short[] p = pal[Math.floorMod(key >> 4, pal.length)];
                boolean modern = p[0] == B_CURTAIN_BLUE;
                int style = modern ? CityBuild.MODERN : p[0] == B_DECO_TERRACOTTA ? CityBuild.DECO : CityBuild.CLASSIC;
                CityBuild.Bldg b = Facility.mk(x0, z0, x1, z1, style, 3 + (key >> 12 & 1), 6, modern ? B_METAL_PANEL_SILVER : p[0], p[1], modern ? B_CURTAIN_BLUE : GLASS_GR, B_TERRAZZO, false, key, 0);
                b.museum = true; b.rooms = false; b.intact = true; b.dmg = 0.01; b.crown = CityBuild.CR_NONE; b.fv = key >> 16 & 3;
                out.add(b); i++;
            }
        }
        return out.toArray(new CityBuild.Bldg[0]);
    }
    static CityBuild.Bldg museumAt(int x, int z) {
        for (CityBuild.Bldg b : MUSEUMS) if (x >= b.x0 && x < b.x1 && z >= b.z0 && z < b.z1) return b;
        return null;
    }

    /** 몰 남북 끝을 따라가는 동서 대로 (격자 길이 몰에 막히지 않고 이 대로에서 만남) */
    static void mallAvenue(int x, int z, short[] col) {
        int a = z < 750 ? z - 650 : z - 828, W = 22, s = 4;
        set(col, G - 1, STONE);
        if (a < s || a >= W - s) { set(col, G, a == s - 1 || a == W - s ? CURB : SIDEWALK); return; }
        int r = a - s;
        Net.Pos p = Net.at(CityBuild.Q.frame(), x, z, new Net.Pos());
        boolean cross = false;                                                      // 격자 남북 길이 만나는 곳 (교차로·횡단보도)
        for (int d = -5; d <= 5 && !cross; d++) if (Net.at(CityBuild.Q.frame(), x + d, z < 750 ? 640 : 860, new Net.Pos()).rx >= 0) cross = true;
        short top = ASPHALT;
        if (cross) {
            boolean band = Net.at(CityBuild.Q.frame(), x, z < 750 ? 640 : 860, new Net.Pos()).rx >= 0;
            if (!band && (r % 2 == 0)) top = LINE_W;                                // 교차로 양옆 횡단보도
        } else if (r == 6 || r == 7) top = LINE_Y;
        else if ((r == 2 || r == 11) && Math.floorMod(x, 10) < 3) top = LINE_W;
        set(col, G, CityBuild.patch(x, z, top));
        if ((a == 0 || a == W - 1) && Math.floorMod(x, 30) == 12) {
            int f = a == 0 ? 2 : 0, hz = a == 0 ? z + 1 : z - 1;
            com.example.encroach.world.geo.Obj.put(col, CityPlan.MIN_Y, com.example.encroach.world.geo.Obj.STREET_LAMP, f, x, G + 1, hz, x, z);
        }
    }

    /** 몰 바로 바깥에 이미 동서 격자 길이 붙어 있으면 몰 가장자리는 대로 대신 넓은 보도 (길 두 줄이 겹쳐 보이지 않게) */
    static boolean edgeRoad(boolean north) {
        for (int z = north ? 622 : 851; north ? z < 650 : z < 879; z++) if (Net.at(CityBuild.Q.frame(), 0, z, new Net.Pos()).rz >= 0) return true;
        return false;
    }
    static final boolean NORTH_GRID = edgeRoad(true), SOUTH_GRID = edgeRoad(false);

    static void mall(int x, int z, short[] col) { mall(x, z, col, false); }
    /** site = 실제 워싱턴에 옮긴 몰 (둘레 격자 길이 따로 없으므로 남북 끝은 늘 넓은 보도) */
    static void mall(int x, int z, short[] col, boolean site) {
        if (z < 672 || z >= 828) {
            if (site || (z < 672 ? NORTH_GRID : SOUTH_GRID)) {                                      // 박물관 앞 넓은 보도 + 가로수 자리
                set(col, G, Math.floorMod(x + z, 9) == 0 ? B_GRANITE_DARK : B_LIMESTONE);
                int a = z < 672 ? z - 650 : 849 - z;
                if (a == 6 && Math.floorMod(x, 10) == 5) set(col, G, GRASS);
                return;
            }
            mallAvenue(x, z, col); return;
        }
        set(col, G, GRASS);
        boolean walk = Math.abs(z - 704) <= 2 || Math.abs(z - 796) <= 2 || Math.floorMod(x - 100, 220) < 4;
        if (walk) set(col, G, GRAVEL);
        // 가로수 길 (산책로 양옆 느릅나무 줄은 장식 단계) + 가운데 잔디의 안쪽 산책로 두 줄
        if (Math.abs(z - 722) <= 1 || Math.abs(z - 778) <= 1) set(col, G, GRAVEL);
        for (CityBuild.Bldg b : MUSEUMS) {
            if (x >= b.x0 - 4 && x < b.x1 + 4 && z >= b.z0 - 4 && z < b.z1 + 4) {
                set(col, G, B_LIMESTONE);                                                         // 박물관 앞 포장 마당
                if (x >= b.x0 && x < b.x1 && z >= b.z0 && z < b.z1) { CityBuild.building(x, z, b, col); return; }
                        return;
            }
        }
        // 반사 연못
        if (x >= 280 && x < 820 && z >= 738 && z < 762) {
            boolean rim = x == 280 || x == 819 || z == 738 || z == 761;
            if (rim) { set(col, G, SIDEWALK); set(col, G + 1, STONE_SLAB); }
            else { set(col, G, WATER); set(col, G - 1, STONEBRICK); }
        }
        // 오벨리스크 광장 (원형)
        double ro = Math.hypot(x - OB_X, z - OB_Z);
        if (ro < 34) set(col, G, ro < 30 ? (((int) ro) % 6 == 0 ? STONEBRICK : SIDEWALK) : GRAVEL);
        if (ro > 25.5 && ro < 26.5 && Math.floorMod((int) Math.toDegrees(Math.atan2(z - OB_Z, x - OB_X)), 15) == 0)
            for (int y = G + 1; y <= G + 9; y++) set(col, y, IRON_BARS);            // 깃대 둘레
        obelisk(x, z, col);
        if (x >= CAP_X0 - 30 && x < CAP_X1 + 30 && z >= CAP_Z0 - 30 && z < CAP_Z1 + 30) capitol(x, z, col);
        if (x >= MEM_X0 - 8 && x < MEM_X1 + 8 && z >= MEM_Z0 - 8 && z < MEM_Z1 + 8) memorial(x, z, col);
    }

    /** 오벨리스크: 높이 ~155, 아래 3분의 1은 색이 조금 다른 돌(실제 기념탑처럼 공사가 끊긴 흔적) */
    static void obelisk(int x, int z, short[] col) {
        int dx = Math.abs(x - OB_X), dz = Math.abs(z - OB_Z);
        int m = Math.max(dx, dz);
        if (m > 6) return;
        for (int y = G + 1; y <= G + 158; y++) {
            double w;
            if (y <= G + 3) w = 6.5;                                                 // 받침
            else if (y <= G + 145) w = 5.2 - 1.6 * (y - G - 4) / 141.0;
            else w = 3.6 * (1 - (y - G - 145) / 13.0);                               // 피라미드 끝
            if (m <= w) set(col, y, y <= G + 3 ? STONEBRICK : (y < G + 50 ? CALCITE : SMOOTH_QUARTZ));
            if (y <= G + 141 && m <= 1) set(col, y, x == OB_X && z == OB_Z - 1 ? LADDER_S : AIR);      // 속이 빈 사다리 통로
            if (y >= G + 139 && y <= G + 140 && m <= w && m > w - 1 && (dx == 0 || dz == 0)) set(col, y, AIR);   // 꼭대기 전망 창
            if (y >= G + 139 && y <= G + 140 && m >= 1 && m < w && (dx == 0 || dz == 0)) set(col, y, AIR);
        }
        if (x == OB_X && z > OB_Z + 1 && z <= OB_Z + 6) for (int y = G + 1; y <= G + 2; y++) set(col, y, AIR);   // 남쪽 입구 통로
        if (m <= 1) set(col, G, STONEBRICK);
    }

    /** 의사당: 긴 본관 + 양 날개, 동쪽 열주 현관과 계단, 가운데 원통 드럼 위 반구 돔, 꼭대기 랜턴 */
    static void capitol(int x, int z, short[] col) {
        int ex = Math.min(x - CAP_X0, CAP_X1 - 1 - x), ez = Math.min(z - CAP_Z0, CAP_Z1 - 1 - z);
        boolean inside = ex >= 0 && ez >= 0;
        // 앞마당 계단·광장 (동쪽)
        if (x >= CAP_X1 && x < CAP_X1 + 20 && z >= 720 && z < 780) {
            int step = CAP_X1 + 20 - x;                                              // 바깥에서 1, 건물 쪽으로 높아짐
            int h = Math.min(6, step / 3);
            for (int y = G + 1; y <= G + h; y++) set(col, y, QUARTZ);
            return;
        }
        if (!inside) { if (Math.min(ex, ez) > -25) set(col, G, (Math.floorMod(x + z, 2) == 0) ? SIDEWALK : SMOOTH_QUARTZ); return; }
        boolean wing = x < CAP_X0 + 60 || x >= CAP_X1 - 50;
        int roof = wing ? G + 22 : G + 30;
        int edge = Math.min(ex, ez);
        for (int y = G + 1; y <= G + 6; y++) set(col, y, QUARTZ);                    // 기단
        for (int y = G + 7; y <= roof; y++) {
            short b = AIR;
            int fy = (y - G - 7) % 6;
            if (edge == 0) {
                int p = ex == 0 ? z : x;
                b = (Math.floorMod(p, 4) == 0) ? QUARTZ_PILLAR : (fy >= 1 && fy <= 4 && Math.floorMod(p, 4) == 2 ? GLASS_GR : QUARTZ);
                if (fy == 0) b = SMOOTH_QUARTZ;
            } else if (fy == 0) b = SMOOTH_QUARTZ;
            if (y == roof) b = SMOOTH_QUARTZ;
            set(col, y, b);
        }
        set(col, roof + 1, edge == 0 ? QUARTZ : AIR);
        // 돔 아래 회의장: 둥글게 놓인 의자 세 줄(가운데 보며), 가운데 연단·독서대, 샹들리에
        double rd = Math.hypot(x - DOME_X, z - DOME_Z);
        int ddx = x - DOME_X, ddz = z - DOME_Z;
        if (rd <= 15 && edge > 1) {
            int rr = (int) Math.round(rd);
            boolean aisleR = Math.abs(ddx) <= 1 || Math.abs(ddz) <= 1;
            int face = Math.abs(ddx) >= Math.abs(ddz) ? (ddx > 0 ? 1 : 3) : (ddz > 0 ? 2 : 0);
            if ((rr == 6 || rr == 9 || rr == 12) && !aisleR) set(col, G + 8, SOFA[face]);
            if (rd <= 2.6) set(col, G + 8, ddx == 0 && ddz == 0 ? LECTERN[1] : QUARTZ_TOP);
            if (ddx == 0 && ddz == 0) { set(col, G + 12, LANTERN_HANG); }
        }
        // 날개 사무실(각 층): 책상 줄 + 벽 책장 + 기록 상자
        if (wing && edge > 2) {
            for (int base = G + 7; base < roof; base += 6) {
                int y = base + 1, px = Math.floorMod(x - CAP_X0, 4), pz = Math.floorMod(z - CAP_Z0, 5);
                if (px == 2 && pz == 2) set(col, y, DARK_TOP);
                if (px == 2 && pz == 3) set(col, y, CHAIR[2]);
                if (px == 2 && pz == 2 && Math.floorMod(x * 7 + z * 3 + base, 5) != 0) set(col, y + 1, COMPUTER[2]);   // 책상 위 컴퓨터
                if (Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0) set(col, base + 5, LANTERN_HANG);
            }
        }
        if (wing && edge == 1 && Math.floorMod(x + z, 3) != 0)
            for (int base = G + 7; base < roof; base += 6) { set(col, base + 1, BOOKSHELF); set(col, base + 2, BOOKSHELF); }
        if (wing && edge == 1 && Math.floorMod(x + z, 17) == 0)
            for (int base = G + 7; base < roof; base += 6) set(col, base + 1, CHEST[ez == 1 ? (z - CAP_Z0 < CAP_Z1 - 1 - z ? 2 : 0) : (x - CAP_X0 < CAP_X1 - 1 - x ? 1 : 3)]);
        // 안쪽 계단 (본관 북쪽, 동쪽으로 오름): 층 G+7, 13, 19, 25 → 지붕 G+30. 날개는 같은 층 높이로 이어짐
        if (!wing && (z == CAP_Z0 + 8 || z == CAP_Z0 + 9)) {
            int sx = -1002, k = x - sx;
            for (int base = G + 7; base < roof; base += 6) {
                int next = Math.min(base + 6, roof), h = next - base;
                if (k >= 1 && k <= h) set(col, base + k, QZ_STAIR_E);
                if (k >= 1 && k < h) set(col, next, AIR);
            }
        }
        // 동쪽 열주 현관
        if (x >= CAP_X1 - 6 && z >= 724 && z < 776) {
            for (int y = G + 7; y <= G + 30; y++) set(col, y, AIR);
            if (x == CAP_X1 - 2 && Math.floorMod(z, 4) == 0) for (int y = G + 7; y <= G + 28; y++) set(col, y, QUARTZ_PILLAR);
            for (int y = G + 29; y <= G + 31; y++) set(col, y, SMOOTH_QUARTZ);
            int pd = Math.abs(z - 750);                                              // 박공
            for (int y = G + 32; y <= G + 32 + (26 - pd) / 3; y++) set(col, y, QUARTZ);
        }
        // 드럼 + 돔
        double r = Math.hypot(x - DOME_X, z - DOME_Z);
        if (r <= 20) {
            int drumTop = G + 52;
            if (r > 16 && r <= 18) for (int y = G + 31; y <= drumTop; y++) {
                boolean win = Math.floorMod((int) Math.toDegrees(Math.atan2(z - DOME_Z, x - DOME_X)), 20) < 8 && (y - G) % 10 >= 3 && (y - G) % 10 <= 7;
                set(col, y, win ? GLASS_GR : ((y - G) % 10 == 0 ? SMOOTH_QUARTZ : QUARTZ));
            }
            if (r <= 18) set(col, G + 30, SMOOTH_QUARTZ);
            if (r <= 18) set(col, drumTop, SMOOTH_QUARTZ);
            double R = 18;
            if (r <= R) {
                int hTop = (int) Math.round(drumTop + Math.sqrt(R * R - r * r));
                int hIn = r <= R - 1.2 ? (int) Math.round(drumTop + Math.sqrt((R - 1.2) * (R - 1.2) - r * r)) : drumTop;
                for (int y = Math.max(drumTop + 1, hIn); y <= hTop; y++)
                    set(col, y, Math.floorMod((int) Math.toDegrees(Math.atan2(z - DOME_Z, x - DOME_X)), 30) < 3 ? SMOOTH_QUARTZ : CONC_W);
            }
            if (r <= 3) for (int y = drumTop + 18; y <= drumTop + 25; y++) set(col, y, r <= 1.5 ? AIR : ((y % 3 == 0) ? SMOOTH_QUARTZ : QUARTZ_PILLAR));
            if (r <= 3.5) set(col, drumTop + 26, SMOOTH_QUARTZ);
            if (r < 0.8) for (int y = drumTop + 27; y <= drumTop + 33; y++) set(col, y, y < drumTop + 31 ? QUARTZ_PILLAR : IRON_BARS);
        }
    }

    /** 기념관: 기단 + 둘레 열주 + 안쪽 신전 벽 + 평지붕 */
    static void memorial(int x, int z, short[] col) {
        int ex = Math.min(x - MEM_X0, MEM_X1 - 1 - x), ez = Math.min(z - MEM_Z0, MEM_Z1 - 1 - z), edge = Math.min(ex, ez);
        if (edge < 0) {                                                              // 서쪽 계단
            if (x < MEM_X0 && x >= MEM_X0 - 8 && z >= 735 && z < 765) {
                int h = (x - (MEM_X0 - 8)) / 2 + 1;
                for (int y = G + 1; y <= G + h; y++) set(col, y, CALCITE);
            } else set(col, G, SIDEWALK);
            return;
        }
        for (int y = G + 1; y <= G + 4; y++) set(col, y, CALCITE);
        boolean colRow = edge == 3 && (ex == 3 ? Math.floorMod(z - MEM_Z0, 4) == 1 : Math.floorMod(x - MEM_X0, 4) == 1);
        if (colRow) for (int y = G + 5; y <= G + 20; y++) set(col, y, QUARTZ_PILLAR);
        boolean cella = edge >= 12;
        if (cella && edge == 12 && !(x < MEM_X0 + 14 && Math.abs(z - 750) <= 6)) for (int y = G + 5; y <= G + 20; y++) set(col, y, QUARTZ);
        if (edge >= 1) { for (int y = G + 21; y <= G + 23; y++) set(col, y, SMOOTH_QUARTZ); }
        if (edge >= 4) set(col, G + 24, QUARTZ);
        if (edge == 1) set(col, G + 24, QUARTZ);
    }

    /** 관저 가구: 1층 긴 식탁·북쪽 벽 책장, 2층 침실 넷, 3층 집무실 책상 */
    static short residenceFurniture(int x, int y, int z) {
        int rel = y - G - 1, fy = rel % 5, lvl = rel / 5;
        if (fy == 4) return Math.floorMod(x, 10) == 0 && (z == 505 || z == 525) ? LANTERN_HANG : AIR;
        if (lvl == 0) {
            if (fy == 1 && z >= 514 && z <= 516 && x >= 90 && x <= 110) return DARK_TOP;
            if (fy == 1 && (z == 513 || z == 517) && x >= 91 && x <= 109 && x % 2 == 1) return CHAIR[z == 513 ? 0 : 2];
            if (fy <= 2 && z == 496 && x >= 70 && x <= 130 && Math.abs(x - 99.5) > 3) return BOOKSHELF;
            if (fy == 1 && z == 533 && (x == 80 || x == 120)) return POT_AZALEA;
        }
        if (lvl == 1 && fy == 1) {
            for (int bx : new int[]{75, 85, 115, 125}) {
                if (x == bx && (z == 496 || z == 497)) return bed(bx / 10, 0, z == 496);
                if (x == bx + 1 && z == 496) return BARREL;
                if (x == bx - 2 && z == 496) return CHEST[2];
            }
        }
        if (lvl == 2 && fy == 1) {
            if (z == 515 && x >= 96 && x <= 104) return DARK_TOP;
            if (z == 516 && x == 100) return CHAIR[2];
            if (z == 512 && (x == 94 || x == 106)) return SOFA[z == 512 ? 2 : 0];
            if (z == 530 && x >= 92 && x <= 108) return CARPET_BLUE;
        }
        return AIR;
    }

    /** 관저: 3층 흰 저택 + 남쪽 둥근 현관 + 잔디 정원 + 철책 */
    static void residence(int x, int z, short[] col) {
        set(col, G, GRASS);
        boolean fence = x == 20 || x == 179 || z == 440 || z == 599;
        if (fence) { set(col, G + 1, STONEBRICK); for (int y = G + 2; y <= G + 3; y++) set(col, y, IRON_FENCE); if (Math.abs(x - 100) <= 4 && z == 599) for (int y = G + 1; y <= G + 3; y++) set(col, y, AIR); }
        if (Math.abs(x - 100) <= 2 && z > 540 && z < 599) set(col, G, GRAVEL);
        int x0 = 55, x1 = 145, z0 = 495, z1 = 535;
        if (x >= x0 && x < x1 && z >= z0 && z < z1) {
            int ex = Math.min(x - x0, x1 - 1 - x), ez = Math.min(z - z0, z1 - 1 - z), edge = Math.min(ex, ez);
            for (int y = G + 1; y <= G + 16; y++) {
                int fy = (y - G - 1) % 5;
                short b = AIR;
                if (edge == 0) {
                    int p = ex == 0 ? z : x;
                    b = fy == 0 ? SMOOTH_QUARTZ : (Math.floorMod(p, 4) == 2 && fy >= 1 && fy <= 3 ? GLASS_GR : QUARTZ);
                } else if (fy == 0) b = OAK_PLANKS;
                if (y == G + 16) b = SMOOTH_QUARTZ;
                if (edge == 0 && ez == 0 && (x == 99 || x == 100) && y >= G + 2 && y <= G + 4) b = AIR;   // 남·북 현관문
                if (b == AIR && edge > 0) b = residenceFurniture(x, y, z);
                if (z == 500 || z == 501) {                                        // 안쪽 계단 (동쪽으로 오름, 층마다 5칸, 지붕까지)
                    int k = x - 60, rel = y - G - 1;
                    if (k >= 1 && k <= 5 && rel > 0 && rel % 5 == k % 5) b = OAK_STAIR_E;
                    if (k >= 1 && k <= 4 && rel > 0 && rel % 5 == 0) b = AIR;      // 위층 바닥 구멍
                }
                set(col, y, b);
            }
            set(col, G + 17, edge == 0 ? QUARTZ : AIR);
        }
        double r = Math.hypot(x - 100, (z - 535) * 1.4);                             // 남쪽 반원 현관
        if (z >= 535 && r <= 16) {
            for (int y = G + 1; y <= G + 1; y++) set(col, y, QUARTZ);
            if (r > 14 && Math.floorMod((int) Math.toDegrees(Math.atan2(z - 535, x - 100)), 18) < 4) for (int y = G + 2; y <= G + 14; y++) set(col, y, QUARTZ_PILLAR);
            if (r <= 16) set(col, G + 15, SMOOTH_QUARTZ);
        }
    }
}

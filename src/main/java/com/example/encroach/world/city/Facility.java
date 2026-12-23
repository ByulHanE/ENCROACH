package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Bldg;
import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.city.TownGen.Fac;
import com.example.encroach.world.city.TownGen.Meta;
import com.example.encroach.world.city.TownGen.Zone;
import com.example.encroach.world.geo.Obj;
import com.example.encroach.world.geo.Places;

import static com.example.encroach.world.city.Pal.*;

/**
 * 공공·상업 시설 (가상 지면 y=64 기준, 열 단위).
 *  경찰서: 파란 띠 3층 + 1층 유치장·민원 데스크 + 주차장 경찰차 / 파출소: 2층 작은 건물
 *  소방서: 빨간 벽돌 2층, 1층 차고 문 열린 채 소방차 / 학교: 3층 교실(책상·칠판) + 운동장·트랙·농구장·울타리
 *  병원: 흰 고층, 병실(침대·링거) + 구급차 진입로 / 마트: 큰 단층 매장(진열대·계산대) + 주차장
 *  주유소: 캐노피·주유기·편의점 / 교회: 박공지붕·종탑·장의자 / 공장: 톱니 지붕(채광창)·공작 기계·컨베이어·굴뚝·회사 로고
 *  회사 본사: 초고층 + 꼭대기 로고 (세계에 회사마다 하나)
 */
public final class Facility {
    private Facility() {}
    static final int G = CityPlan.GROUND;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    static Bldg mk(int x0, int z0, int x1, int z1, int style, int floors, int fh, short wall, short trim, short glass, short floor, boolean office, int key, int dy) {
        Bldg b = new Bldg();
        b.x0 = x0; b.z0 = z0; b.x1 = x1; b.z1 = z1; b.style = style; b.fh = fh; b.key = key;
        b.wall = wall; b.trim = trim; b.glass = glass; b.floor = floor; b.office = office;
        b.inset = new int[]{0}; b.top = new int[]{G + floors * fh};
        b.dmg = 0.25 + 0.2 * Noise.rnd(key, 1, 1, 940); b.ruin = 0; b.crown = CityBuild.CR_HVAC;
        if (Noise.rnd(key, 2, 1, 941) < CityBuild.INTACT) { b.intact = true; b.dmg = 0.012; }
        b.roof = B_ROOF_MEMBRANE;
        CityBuild.layout(b);
        b.dy = dy;
        return b;
    }

    // ------------------------------------------------------------------ 블록 시설
    static Bldg blockBldg(Fac f, Places.City c, Meta m, int bx, int bz, int x0, int z0, int x1, int z1) {
        int key = Noise.hash(bx, bz, c.id + c.x, 941);
        return switch (f) {
            case POLICE_HQ -> mk(x0 + 4, z0 + 4, x1 - 4, z0 + (z1 - z0) * 6 / 10, CityBuild.POLICE, 5, 4, B_PRECAST_LIGHT, B_GRANITE_DARK, GLASS_LB, B_VINYL_TILE, true, key, Fit.blockY(c, x0, z0, x1, z1) - G);
            case SCHOOL -> mk(x0 + 4, z0 + 4, x1 - 4, z0 + Math.max(18, (z1 - z0) * 45 / 100), CityBuild.SCHOOL, 3, 4, B_BRICK_RED, B_LIMESTONE_TRIM, GLASS, B_VINYL_TILE_GREEN, false, key, Fit.blockY(c, x0, z0, x1, z1) - G);
            case HOSPITAL -> mk(x0 + 6, z0 + 10, x1 - 6, z1 - 4, CityBuild.HOSPITAL, 4 + (int) (Noise.rnd(key, 2, 2, 942) * 5), 4, B_PRECAST_LIGHT, B_METAL_PANEL_SILVER, GLASS_LB, B_VINYL_TILE, true, key, Fit.blockY(c, x0, z0, x1, z1) - G);
            case HQ -> {
                int co = Math.max(0, m.hq), gy = Fit.blockY(c, x0, z0, x1, z1);
                short[] sk = HQ_SKIN[co % HQ_SKIN.length];                               // v4: 회사마다 외장 (유리·띠·바닥)
                Bldg b = mk(x0 + 6, z0 + 6, x1 - 6, z1 - 6, CityBuild.MODERN, Math.min(52, (300 - gy) / 4), 4, sk[0], sk[1], sk[0], HQ_FLOOR[co], true, key, gy - G);
                b.crown = CityBuild.CR_HVAC; yield b;
            }
            default -> null;
        };
    }

    static void block(int x, int z, Fac f, Places.City c, Meta m, int bx, int bz, int x0, int z0, int x1, int z1, Zone zone, short[] col) {
        if (f == Fac.SCHOOL && girlsHigh(c, bx, bz, x0, z0, x1, z1)) {                                    // 요구 #203 고등학교 일부 → 새솔빛여자고등학교
            GirlsHigh.column(x, z, x0, z0, x1, z1, Noise.hash(bx, bz, c.id + c.x, 941), col);
            return;
        }
        switch (f) {
            case POLICE_HQ, SCHOOL, HOSPITAL, HQ -> {
                Bldg b = blockBldg(f, c, m, bx, bz, x0, z0, x1, z1);
                set(col, G, f == Fac.SCHOOL ? GRASS : SIDEWALK);
                if (f == Fac.SCHOOL) schoolYard(x, z, b, x0, z0, x1, z1, col);
                if (f == Fac.POLICE_HQ || f == Fac.HOSPITAL) parking(x, z, x0, b.z1 + 1, x1, z1, f == Fac.POLICE_HQ ? Obj.POLICE_CAR : Obj.AMBULANCE, col);
                if (x >= b.x0 && x < b.x1 && z >= b.z0 && z < b.z1) { CityBuild.building(x, z, b, col); if (f == Fac.HQ && m.hq >= 0) hqLobby(x, z, b, m.hq, col); }
                else vines(x, z, b, col);
                Obj.Kind sg = switch (f) { case POLICE_HQ -> Obj.POLICE_SIGN; case HOSPITAL -> Obj.HOSPITAL_SIGN; default -> null; };
                if (sg != null) entranceSign(x, z, b, sg, col);
                if (f == Fac.POLICE_HQ) publicEmblem(x, z, b, 25, G + 7, col);                          // v4 3단계: 시설 문양 간판 (입구 간판 위)
                if (f == Fac.POLICE_HQ) policeYard(x, z, b, x0, z0, x1, true, col);                      // v5: 정문 깃발 · 초소 · 접이식 철문
                if (f == Fac.HOSPITAL) { publicEmblem(x, z, b, 27, G + 7, col); publicEmblem(x, z, b, 27, b.roofTop() - 5, col); }
                if (f == Fac.SCHOOL) { int scx = b.plan() ? b.c : (b.x0 + b.x1) / 2; if (z == b.z0 - 1) Obj.putFit(col, MIN, Obj.EMBLEM_M[28], 0, scx + 5, z, scx + 7, z, G + 8, x, z); }
                if (f == Fac.SCHOOL) schoolSigns(x, z, b, TownGen.schoolType(c, bx, bz), x0, z0, col);
                if (f == Fac.HQ && m.hq >= 0) hqEmblems(x, z, b, m.hq, x0, z0, col);
                if (f == Fac.HOSPITAL && b.plan()) Obj.put(col, MIN, Obj.HOSPITAL_SIGN, 0, b.c - 1, b.roofTop() - 3, b.z0 - 1, x, z);
            }
            case MARKET -> market(x, z, x0 + 3, z0 + (z1 - z0) / 3, x1 - 3, z1 - 3, x0, z0, col);
            case FACTORY -> FactoryGen.column(x, z, TownGen.owner(c, bx, bz), x0 + 3, z0 + 3, x1 - 3, z1 - 3, col);   // 요구 #185 브랜드 전용 공장
            case PARK -> park(x, z, x0, z0, x1, z1, col);
            case PARKING -> parking(x, z, x0 + 1, z0 + 1, x1 - 1, z1 - 1, Obj.SEDAN, col);
            case PORT_YARD -> Port.yard(x, z, x0 + 2, z0 + 2, x1 - 2, z1 - 2, Noise.hash(bx, bz, c.id, 987), col);
            case MALL -> Mall.column(x, z, x0, z0, x1, z1, Noise.hash(bx, bz, c.id, 988), col);
            case STADIUM -> stadium(x, z, x0, z0, x1, z1, col);
            default -> set(col, G, GRASS);
        }
    }
    /** 이 학교 블록이 새솔빛여자고등학교인지: 고등학교 + 블록이 65×75 이상 + 그중 절반 */
    static boolean girlsHigh(Places.City c, int bx, int bz, int x0, int z0, int x1, int z1) {
        return TownGen.schoolType(c, bx, bz) == 2 && GirlsHigh.fits(x0, z0, x1, z1) && GirlsHigh.pick(bx, bz, c.id);
    }
    static final int MIN = CityPlan.MIN_Y;
    /** 이 시설이 멀쩡한지 (83%) — 기준 좌표로 정함 */
    static boolean ok(int a, int b) { return Noise.rnd(a, b, 0, 1100) < CityBuild.INTACT; }
    /** 깨질 확률: 멀쩡하면 아주 조금만 */
    static double brk(double p, boolean ok) { return ok ? p * 0.06 : p; }

    // ------------------------------------------------------------------ 필지 시설
    static Bldg lotBldg(Fac f, Places.City c, Meta m, Lot L) {
        int w = L.x1 - L.x0, d = L.z1 - L.z0;
        return switch (f) {
            case POLICE_BOX -> mk(L.x0 + 2, L.z0 + 3, L.x1 - 2, L.z0 + Math.min(d - 10, 26), CityBuild.POLICE, 3, 4, B_PRECAST_LIGHT, B_GRANITE_DARK, GLASS_LB, B_VINYL_TILE, true, L.key, Fit.lotY(c, L) - G);
            case FIRE -> mk(L.x0 + 1, L.z0 + 2, L.x1 - 1, L.z0 + Math.min(d - 2, 26), CityBuild.FIRE, 2, 5, B_BRICK_RED, B_PRECAST_LIGHT, GLASS, B_POLISHED_CONCRETE, false, L.key, Fit.lotY(c, L) - G);
            default -> null;
        };
    }

    static void lot(int x, int z, Fac f, Places.City c, Meta m, Lot L, Zone zone, short[] col) {
        set(col, G, zone == Zone.SUBURB || zone == Zone.TOWN ? GRASS : SIDEWALK);
        switch (f) {
            case POLICE_BOX, FIRE -> {
                Bldg b = lotBldg(f, c, m, L);
                set(col, G, SIDEWALK);
                if (x >= b.x0 && x < b.x1 && z >= b.z0 && z < b.z1) { CityBuild.building(x, z, b, col); if (f == Fac.HQ && m.hq >= 0) hqLobby(x, z, b, m.hq, col); }
                else vines(x, z, b, col);
                entranceSign(x, z, b, f == Fac.FIRE ? Obj.FIRE_SIGN : Obj.POLICE_SIGN, col);
                publicEmblem(x, z, b, f == Fac.FIRE ? 26 : 25, G + 6, col);                             // v4 3단계: 소방·경찰 문양 간판
                if (f == Fac.POLICE_BOX) parking(x, z, L.x0, b.z1 + 1, L.x1, L.z1, Obj.POLICE_CAR, col);
                if (f == Fac.POLICE_BOX) policeYard(x, z, b, L.x0, L.z0, L.x1, false, col);
            }
            case GAS -> gas(x, z, L, col);
            case CONVENIENCE -> { if (MintPharmacy.fits(L) && MintPharmacy.pick(L)) MintPharmacy.column(x, z, L, col); else store(x, z, L, TownGen.storeChain(L), col); }   // 요구 #203 일부 → 민트숲약국
            case CHURCH -> church(x, z, L, col);
            default -> {}
        }
    }

    /** v5 경찰서 앞마당 (참고: 경찰서 외관 — 정문 초소 · 접이식 철문 · 깃대): 입구 양옆 경찰 깃발 · 시 깃발, 본서는 앞 왼쪽 초소 + 오른쪽 접이식 철문 */
    static void policeYard(int x, int z, Bldg b, int x0, int z0, int x1, boolean big, short[] col) {
        int cx = b.plan() ? b.c : (b.x0 + b.x1) / 2;
        if (z == b.z0 - 2 && z >= z0) {
            if (x == cx - 3) Obj.put(col, MIN, Obj.POLICE_FLAG, 0, x, G + 1, z, x, z);
            if (x == cx + 4) Obj.put(col, MIN, Obj.CITY_FLAG, 0, x, G + 1, z, x, z);
        }
        if (!big) return;
        Obj.putFit(col, MIN, Obj.GUARD_BOOTH, 0, x0 + 1, z0, x0 + 2, z0 + 1, G + 1, x, z);
        Obj.putFit(col, MIN, Obj.ACCORDION_GATE, 0, x1 - 4, z0, x1 - 2, z0, G + 1, x, z);
    }
    /** v4 3단계: 시설 문양 간판(3×3) — 정면(북쪽) 가운데, 높이 y */
    static void publicEmblem(int x, int z, Bldg b, int id, int y, short[] col) {
        if (z != b.z0 - 1) return;
        int cx = b.plan() ? b.c : (b.x0 + b.x1) / 2;
        Obj.putFit(col, MIN, Obj.EMBLEM_M[id], 0, cx - 1, z, cx + 1, z, y, x, z);
    }
    /** 정면(북쪽) 입구 위 간판 */
    static void entranceSign(int x, int z, Bldg b, Obj.Kind sign, short[] col) {
        int cx = b.plan() ? b.c : (b.x0 + b.x1) / 2;
        Obj.put(col, MIN, sign, 0, cx - 1, G + 4, b.z0 - 1, x, z);
    }
    /** 회사 로고 간판 (북쪽 벽 바깥, 회사마다 크기·모양 다름 — 가운데 맞춤) */
    /**
     * v4 본사 문양 (요구 #132): 앞·뒤 면 꼭대기 큰 문양(건물 폭에 맞춰 최대 19칸), 정문 위 중간 문양(9칸),
     * 블록 앞 광장 기념비(받침 + 7칸 문양). 앞 = 북쪽(z0) 면.
     */
    /**
     * v4 본사 로비 (요구 #130): 회사마다 바닥재·전시물이 다름. 앞쪽 로비 띠(정면에서 2~9칸)의 빈 칸에만, 정해진 격자 자리에 놓음
     * (벽·계단·기둥은 그대로 — 위층으로 가는 길을 막지 않음).
     *  분야별 전시: 자동차 = 공구함·드럼(엔진 전시대), 철강 = 강판 받침대, 에너지 = 드럼 탱크, 식품 = 카페 탁자,
     *  전자 = 시연 탁자·TV, 물류 = 포장 상자 팔레트, 제약 = 현미경·배양기
     */
    /** 본사 외장 {커튼월, 띠·기둥} — 회사 번호 순서로 돌아가며 이웃 회사끼리 다르게 */
    static final short[][] HQ_SKIN = {{B_CURTAIN_BLUE, B_METAL_PANEL_SILVER}, {B_CURTAIN_DARK, B_CORRUGATED_STEEL}, {B_CURTAIN_DARK, B_METAL_PANEL_DARK},
            {B_CURTAIN_GREEN, B_PRECAST_WARM}, {B_CURTAIN_SILVER, B_METAL_PANEL_DARK}, {B_CURTAIN_BLUE, B_PRECAST_LIGHT}, {B_CURTAIN_DARK, B_CURTAIN_GREEN},
            {B_CURTAIN_SILVER, B_GRANITE_DARK}, {B_CURTAIN_DARK, B_LIMESTONE}, {B_CURTAIN_SILVER, B_CONCRETE_BOARD}, {B_CURTAIN_DARK, B_BRICK_RED},
            {B_CURTAIN_GREEN, B_METAL_PANEL_SILVER}, {B_CURTAIN_BLUE, B_STUCCO_CREAM}, {B_CURTAIN_GREEN, B_BRICK_TAN}, {B_CURTAIN_DARK, B_BRICK_BROWN},
            {B_CURTAIN_BLUE, B_METAL_PANEL_DARK}, {B_CURTAIN_SILVER, B_PRECAST_LIGHT}, {B_CURTAIN_BLUE, B_GRANITE_ROSE}, {B_CURTAIN_GREEN, B_GRANITE_DARK},
            {B_CURTAIN_SILVER, B_MARBLE_WHITE}, {B_CURTAIN_DARK, B_LIMESTONE_TRIM}};
    static final short[] HQ_FLOOR = {B_MARBLE_WHITE, B_TERRAZZO, B_POLISHED_CONCRETE, B_HARDWOOD_OAK, B_GRANITE_DARK, B_CARPET_TILE_BLUE, B_MARBLE_WHITE,
            B_GRANITE_ROSE, B_TERRAZZO, B_POLISHED_CONCRETE, B_GRANITE_DARK, B_HARDWOOD_WALNUT, B_MARBLE_WHITE, B_HARDWOOD_OAK, B_CARPET_BEIGE,
            B_POLISHED_CONCRETE, B_CARPET_TILE_GRAY, B_TERRAZZO, B_GRANITE_ROSE, B_CERAMIC_TILE, B_MARBLE_WHITE};
    static void hqLobby(int x, int z, Bldg b, int company, short[] col) {
        int lz = z - b.z0, lx = x - b.x0, W = b.x1 - b.x0;
        if (lz < 2 || lz > 9 || lx < 2 || lx > W - 3) return;
        if (col[G + 1 - MIN] != AIR || col[G + 2 - MIN] != AIR) return;              // 벽·계단·기둥 칸은 건드리지 않음
        set(col, G, HQ_FLOOR[company]);
        int cx = W / 2, sec = Brands.SECTOR[company];
        if (lz == 2 && Math.floorMod(lx - cx, 6) == 3) { set(col, G + 1, POTS[3]); return; }               // 화분 줄
        boolean ped = (lz == 5 || lz == 7) && Math.floorMod(lx - cx, 5) == 0 && Math.abs(lx - cx) >= 5;    // 전시대 자리
        if (ped) {
            set(col, G, B_GRANITE_DARK);
            short[] d = switch (sec) { case 0 -> TOOL; case 1 -> MSHELF; case 2 -> DRUM; case 3 -> CAFE_TABLE; case 4 -> TECH_TABLE; case 5 -> PALLET_BOXES; default -> lz == 5 ? MICRO : VAT_L; };
            set(col, G + 1, d[2]);
            if (sec == 6 && lz == 7) set(col, G + 2, VAT_U[2]);
            if (sec == 4 && lz == 5) set(col, G + 2, TV[2]);
            return;
        }
        if (lz == 8 && Math.abs(lx - cx) <= 3 && Math.abs(lx - cx) >= 1) set(col, G + 1, OCHAIR[0]);      // 대기 의자 (안내 쪽을 봄)
    }
    /** 옥상 간판틀 회사 (요구 #135 — 옥상 광고판 형식): 펠마크·탈리스·솔렌·골드필드·브램블 */
    static final boolean[] ROOF_BOARD = new boolean[21];
    static { for (int i : new int[]{3, 8, 12, 13, 14}) ROOF_BOARD[i] = true; }

    /**
     * v4 본사 간판 (요구 #134·#135·#136, 모두 오브젝트): 회사마다 로고 유형이 다르고 다는 방식도 다름.
     *  - 꼭대기: 외벽 꼭대기에 대형 로고(7×7) — 심볼만 있는 로고면 오른쪽에 입체 채널 글자(높이 3)를 나란히 / 옥상 간판틀 회사는 지붕 앞쪽 철골 틀 위 흰 판에
     *  - 정문 위: 중간 로고(3×3) (+ 작은 채널 글자), 정문 양옆 유리에 문양 스티커
     *  - 앞 광장: 석재 기념비 (로고 + 한글 회사명 + 영문)
     */
    static void hqEmblems(int x, int z, Bldg b, int company, int bx0, int bz0, short[] col) {
        int cx = (b.x0 + b.x1) / 2, rt = b.roofTop();
        Obj.Kind L = Obj.EMBLEM_L[company], M = Obj.EMBLEM_M[company], WL = Obj.WORDMARK_L[company], WS = Obj.WORDMARK_S[company];
        int wl = WL == null ? 0 : WL.w() + 1;
        if (ROOF_BOARD[company]) {                                                     // 옥상 간판틀: 지붕 앞 가장자리 철골 다리 + 흰 판 (높이 10)
            int fx0 = cx - 5, fx1 = cx + 5;
            if (z == b.z0 + 1 && x >= fx0 && x <= fx1) for (int y = rt + 1; y <= rt + 10; y++) set(col, y, y == rt + 10 || y == rt + 1 ? B_METAL_PANEL_DARK : CONC_W);
            if (z == b.z0 + 3 && (x == fx0 || x == fx1 || x == cx)) for (int y = rt + 1; y <= rt + 9; y++) set(col, y, B_METAL_PANEL_DARK);   // 뒤 버팀 기둥
            if (z == b.z0 + 2 && (x == fx0 || x == fx1 || x == cx)) set(col, rt + 9, B_METAL_PANEL_DARK);
            if (z == b.z0) Obj.putFit(col, MIN, L, 0, cx - 3, z, cx + 3, z, rt + 2, x, z);
        } else {
            // 탑이 넓으면 초대형(11×11), 좁으면 대형(7×7) 로고 — 글자는 로고 높이 가운데에 나란히
            boolean xl = b.x1 - b.x0 >= 40;
            Obj.Kind LG = xl ? Obj.EMBLEM_XL[company] : L;
            int n = LG.w(), gx0 = cx - (n + wl) / 2, ly = rt - n - 3, wy = ly + (n - 3) / 2;
            // 꼭대기 흰 외장 띠 (참고: 꼭대기 흰 판 위 채널 글자) — 짙은 유리 위에서도 로고가 또렷하게. 위아래 짙은 줄
            if ((z == b.z0 || z == b.z1 - 1) && x >= b.x0 && x < b.x1)
                for (int y = ly - 2; y <= ly + n + 1; y++) set(col, y, y == ly - 2 || y == ly + n + 1 ? B_METAL_PANEL_DARK : SMOOTH_QUARTZ);
            if (z == b.z0 - 1) {
                Obj.putFit(col, MIN, LG, 0, gx0, z, gx0 + n - 1, z, ly, x, z);
                if (WL != null) Obj.putFit(col, MIN, WL, 0, gx0 + n + 1, z, gx0 + n + WL.w(), z, wy, x, z);
            }
            if (z == b.z1) {                                                           // 뒷면 (보는 사람 기준 좌우가 반대)
                int rx1 = cx + (n + wl) / 2;
                Obj.putFit(col, MIN, LG, 2, rx1 - n + 1, z, rx1, z, ly, x, z);
                if (WL != null) Obj.putFit(col, MIN, WL, 2, rx1 - n - WL.w(), z, rx1 - n - 1, z, wy, x, z);
            }
        }
        if (z == b.z0 - 1) {                                                           // 정문 위 + 유리문 스티커
            int ws = WS == null ? 0 : WS.w() + 1, mx0 = cx - (3 + ws) / 2;
            Obj.putFit(col, MIN, M, 0, mx0, z, mx0 + 2, z, G + 6, x, z);
            if (WS != null) Obj.putFit(col, MIN, WS, 0, mx0 + 4, z, mx0 + 3 + WS.w(), z, G + 6, x, z);
            if (x == cx - 4 || x == cx + 4) Obj.put(col, MIN, Obj.DOOR_DECAL[company], 0, x, G + 2, z, x, z);
        }
        int mz = bz0 + 2;                                                              // 앞 광장 석재 기념비 (6×3)
        if (z == mz) Obj.putFit(col, MIN, Obj.MONUMENT[company], 0, cx - 3, z, cx + 2, z, G + 1, x, z);
    }
    static void logo(int x, int z, Bldg b, int company, int y, short[] col) {
        int cx = (b.x0 + b.x1) / 2;
        Obj.Kind o = Obj.LOGO[company];
        Obj.put(col, MIN, o, 0, cx - o.w() / 2, y, b.z0 - 1, x, z);
    }

    /** 학교: 정면 벽 큰 간판(교표 + 학교 종류) + 정문 옆 기념비 간판 + 학교 이름 팻말 */
    static void schoolSigns(int x, int z, Bldg b, int type, int x0, int z0, short[] col) {
        int cx = b.plan() ? b.c : (b.x0 + b.x1) / 2;
        Obj.put(col, MIN, Obj.SCHOOL_SIGN_T[type], 0, cx - 4, G + 8, b.z0 - 1, x, z);
        int mx = cx + 4;
        Obj.put(col, MIN, Obj.SCHOOL_MONUMENT, 0, mx, G + 1, z0 + 2, x, z);
        if (x == mx + 2 && z == z0 + 1) { set(col, G + 1, NAME_SIGN_N); set(col, G + 2, AIR); }
    }

    // ------------------------------------------------------------------ 덩굴 (폐허 느낌, 셰이더에서 흔들림)
    static void vines(int x, int z, Bldg b, short[] col) {
        if (b == null || b.style == CityBuild.HARBOR_YARD || b.intact && (b.key & 3) != 0) return;
        vinesRect(x, z, b.x0, b.z0, b.x1, b.z1, b.roofTop(), b.key, col);
    }
    static void vinesRect(int x, int z, int x0, int z0, int x1, int z1, int top, int key, short[] col) {
        short v = AIR;
        if (z == z0 - 1 && x >= x0 && x < x1) v = VINE_S;
        else if (z == z1 && x >= x0 && x < x1) v = VINE_N;
        else if (x == x0 - 1 && z >= z0 && z < z1) v = VINE_E;
        else if (x == x1 && z >= z0 && z < z1) v = VINE_W;
        if (v == AIR) return;
        double n = Noise.simplex(x / 7.0 + key % 31, z / 7.0);
        if (n < 0.25) return;
        int len = (int) ((n - 0.25) * 2 * (top - G));
        boolean fromTop = Noise.rnd(x, 3, z, 943) < 0.6;
        int y0 = fromTop ? top - len : G + 1, y1 = fromTop ? top : G + 1 + len;
        for (int y = Math.max(G + 1, y0); y <= Math.min(top, y1); y++) if (CityBuild.get(col, y) == AIR) set(col, y, v);
    }

    // ------------------------------------------------------------------ 철망 담장: 이음은 옆 칸이 담장인지로, 꺾이는 곳·끝·4칸마다 기둥
    static void chainFence(short[] col, int x, int z, java.util.function.BiPredicate<Integer, Integer> at, int h) {
        boolean n = at.test(x, z - 1), e = at.test(x + 1, z), s = at.test(x, z + 1), w = at.test(x - 1, z);
        boolean post = n && s && !e && !w ? Math.floorMod(z, 4) == 0 : e && w && !n && !s ? Math.floorMod(x, 4) == 0 : true;
        for (int k = 0; k < h; k++) set(col, G + 1 + k, Pal.chain(n, e, s, w, k == h - 1, post));
    }

    // ------------------------------------------------------------------ 주차장 (줄무늬 + 차)
    static void parking(int x, int z, int x0, int z0, int x1, int z1, Obj.Kind car, short[] col) {
        if (x < x0 || x >= x1 || z < z0 || z >= z1) return;
        set(col, G, Math.floorMod(x - x0, 4) == 0 && Math.floorMod(z - z0, 12) < 8 ? LINE_W : ASPHALT);
        if (Noise.simplex(x / 9.0, z / 9.0) > 0.7) set(col, G, GRAVEL);
        // 칸마다 차 한 대 (4칸 폭 × 5칸 깊이), 차 방향 북쪽
        int px = Math.floorDiv(x - x0, 4), pz = Math.floorDiv(z - z0, 12);
        int ox = x0 + px * 4 + 1, oz = z0 + pz * 12;
        Obj.Kind pick = Noise.rnd(px, pz, x0, 945) < 0.5 ? car : Obj.SEDAN;
        if (oz + pick.d() > z1 || ox + pick.w() > x1) return;
        if (Noise.rnd(px, pz, x0 + z0, 944) < 0.4) Obj.put(col, MIN, pick, 0, ox, G + 1, oz, x, z);
    }

    // ------------------------------------------------------------------ 학교 운동장
    static void schoolYard(int x, int z, Bldg b, int x0, int z0, int x1, int z1, short[] col) {
        int gx = (x0 + x1) / 2;
        int gc = b.plan() ? b.c : gx;
        java.util.function.BiPredicate<Integer, Integer> at = (fx, fz) -> {
            boolean ring = (fx == x0 + 1 || fx == x1 - 2 || fz == z0 + 1 || fz == z1 - 2) && fx >= x0 + 1 && fx <= x1 - 2 && fz >= z0 + 1 && fz <= z1 - 2;
            if (!ring) return false;
            if (fz == z0 + 1 && (Math.abs(fx - gc) <= 2 || fx == gc + 6)) return false;           // 정문 · 이름 팻말 자리
            return true;
        };
        if (at.test(x, z)) chainFence(col, x, z, at, 3);
        if (z < b.z1 + 2) return;
        // 운동장: 육상 트랙(곧은 주로 둘 + 반원 둘, 폭 4칸, 흰 경계선이 끊기지 않게 거리로 그림) + 안쪽 축구장 줄 + 오른쪽 농구장
        int[] T = schoolTrack(b, x0, z0, x1, z1);
        if (T != null) {
            double tcx = T[0] + 0.5, tcz = T[1] + 0.5, half = T[2], r = T[3];
            double dx = Math.max(0, Math.abs(x + 0.5 - tcx) - half), dz = z + 0.5 - tcz, d = Math.hypot(dx, dz);
            if (d <= r + 0.5 && d >= r - 4.5) {
                boolean line = d > r - 0.5 || d < r - 3.5 || (Math.abs(d - (r - 2)) < 0.5 && Math.abs(x + 0.5 - tcx) <= half && Math.floorMod(x, 4) < 2);
                boolean finish = Math.abs(x + 0.5 - (tcx + half * 0.5)) < 0.5 && dz > 0;                   // 결승선 (아래쪽 곧은 주로)
                set(col, G, line || finish ? LINE_W : RED_TC);
            } else if (d < r - 4.5) {                                                                   // 안쪽 잔디 축구장
                double fx = Math.abs(x + 0.5 - tcx), fz = Math.abs(dz), fw = half + r - 8, fh = r - 7;
                boolean edge = fx <= fw + 0.5 && fz <= fh + 0.5 && (fx > fw - 0.5 || fz > fh - 0.5);
                boolean mid = Math.abs(x + 0.5 - tcx) < 0.5 && fz <= fh;
                boolean circ = Math.abs(Math.hypot(x + 0.5 - tcx, dz) - 4) < 0.5;
                set(col, G, edge || mid || circ ? LINE_W : GRASS);
            }
        }
        if (x > x1 - 22 && x < x1 - 5 && z > b.z1 + 3 && z < b.z1 + 14) {
            boolean line = x == x1 - 21 || x == x1 - 6 || z == b.z1 + 4 || z == b.z1 + 13 || z == b.z1 + 8;
            set(col, G, line ? LINE_W : ASPHALT);
            if ((x == x1 - 20 || x == x1 - 7) && z == b.z1 + 8) { for (int y = G + 1; y <= G + 4; y++) set(col, y, IRON_BARS); set(col, G + 5, IRON_BLOCK); }
        }
        if (x == x0 + 4 && z == b.z1 + 3) { for (int y = G + 1; y <= G + 12; y++) set(col, y, IRON_BARS); set(col, G + 12, WHITE_WOOL); }
    }

    /** 학교 육상 트랙: {가운데 x, 가운데 z, 곧은 주로 반 길이, 바깥 반지름} — 농구장(오른쪽 위)을 피해 왼쪽에 (없으면 null) */
    static int[] schoolTrack(Bldg b, int x0, int z0, int x1, int z1) {
        int ax = x0 + 5, bx = x1 - 25, az = b.z1 + 3, bz = z1 - 4;
        int r = Math.min(16, (bz - az) / 2);
        if (r < 9 || bx - ax < 2 * r + 4) return null;
        return new int[]{(ax + bx) / 2, (az + bz) / 2, (bx - ax) / 2 - r, r};
    }
    /** 장식 단계: 학교 운동장·정문 길엔 나무를 심지 않음 (앞마당 잔디만) */
    public static boolean schoolNoTree(Bldg b, int x, int z) {
        int gc = b.plan() ? b.c : (b.x0 + b.x1) / 2;
        return z >= b.z1 - 1 || Math.abs(x - gc) <= 3;
    }

    // ------------------------------------------------------------------ 마트
    static void market(int x, int z, int x0, int z0, int x1, int z1, int px0, int pz0, short[] col) {
        set(col, G, SIDEWALK);
        if (z < z0 - 1) { parking(x, z, px0 + 2, pz0 + 2, x1, z0 - 2, Obj.SEDAN, col); return; }
        if (z == z0 - 1) Obj.put(col, MIN, Obj.MARKET_SIGN, 0, (x0 + x1) / 2 - 1, G + 5, z0 - 1, x, z);
        if (x < x0 || x >= x1 || z < z0 || z >= z1) return;
        int H = 7;
        boolean okm = ok(x0, z0);
        boolean wall = x == x0 || x == x1 - 1 || z == z0 || z == z1 - 1;
        set(col, G, CONC_LG);
        for (int y = G + 1; y < G + H; y++) {
            short b = AIR;
            if (wall) {
                b = CONC_W;
                if (z == z0 && y <= G + 4 && Math.floorMod(x - x0, 6) != 0) b = Noise.rnd(x, y, z, 946) < brk(0.35, okm) ? AIR : GLASS;    // 통유리 정면 (깨진 곳)
                if (z == z0 && y <= G + 3 && Math.abs(x - (x0 + x1) / 2) <= 1) b = AIR;                                     // 자동문 자리
                if (y == G + H - 1) b = CONC_ORANGE;
            }
            set(col, y, b);
        }
        set(col, G + H, CONC_G);
        if (!okm && Noise.value3(x / 6.0, 3, z / 6.0) > 0.8) set(col, G + H, AIR);                                                      // 무너진 지붕
        if (wall) return;
        marketFloor(x, z, x0, z0, x1, z1, H, col);
    }

    /** 마트 안: 입구 쪽 계산대 열 + 카트 보관대 / 가운데 앞뒤 방향 진열대 통로(가운데 가로 통로) / 뒷벽 냉장 진열장 / 왼쪽 농산물 매대 / 오른쪽 델리·빵 계산대 */
    static void marketFloor(int x, int z, int x0, int z0, int x1, int z1, int H, short[] col) {
        int lx = x - x0, lz = z - z0, W = x1 - x0, D = z1 - z0, cx = (x0 + x1) / 2;
        if (Math.floorMod(lx, 7) == 3 && Math.floorMod(lz, 7) == 3) set(col, G + H - 1, Noise.rnd(x, 1, z, 947) < 0.3 ? CEIL_LIT[0] : CEIL[0]);
        // 입구 앞 (z0+1..z0+7): 계산대 열 — 입구 양옆, 4칸 간격, 최대 6대씩
        if (lz >= 3 && lz <= 4) {
            int off = Math.abs(x - cx);
            if (off >= 5 && off <= 5 + 4 * 5 && Math.floorMod(off - 5, 4) == 0 && x > x0 + 9 && x < x1 - 9) {
                Obj.put(col, MIN, Obj.CHECKOUT, 0, x, G + 1, z0 + 3, x, z); return;
            }
        }
        if (lz == 2 && lx >= 2 && lx <= 6) { set(col, G + 1, part(SHOPPING_CART, 1, 0)); return; }        // 카트 보관대
        if (lz == 3 && lx >= 2 && lx <= 6 && Noise.rnd(x, 2, z, 948) < 0.5) { set(col, G + 1, part(SHOPPING_CART, 1, 0)); return; }
        if (lz < 8) return;
        // 뒷벽 냉장 진열장
        if (lz == D - 2 && lx >= 2 && lx < W - 2) { set(col, G + 1, FRIDGE_L[0]); set(col, G + 2, FRIDGE_U[0]); return; }
        // 왼쪽 농산물 매대 (통·나무 상자 섬)
        if (lx >= 2 && lx <= 7 && lz < D - 4) {
            if ((lx == 3 || lx == 4) && Math.floorMod(lz - 9, 5) < 3) { set(col, G + 1, BARREL); return; }
            if (lx == 2 && Math.floorMod(lz, 2) == 0) { set(col, G + 1, part(MSHELF, 1, 0)); return; }
            return;
        }
        // 오른쪽 델리·빵 계산대 (안쪽을 봄) + 뒤 작업대
        if (lx >= W - 5 && lz < D - 4) {
            if (lx == W - 4 && lz > 10 && lz < D - 6 && lz != D / 2) { set(col, G + 1, part(KITCHEN_CABINET, 3, 0)); return; }
            if (lx == W - 2 && Math.floorMod(lz, 4) == 1) { set(col, G + 1, part(STOVE, 3, 0)); return; }
            return;
        }
        // 진열대 줄: 앞뒤 방향(입구에서 안쪽으로), 4칸 간격, 가운데 가로 통로·양 끝 끝매대 자리
        int sx = lx - 10;
        boolean cross = Math.abs(lz - D / 2) <= 1;
        if (sx >= 0 && x < x1 - 7 && Math.floorMod(sx, 4) == 0 && lz >= 10 && lz <= D - 5 && !cross) {
            Obj.put(col, MIN, Obj.STORE_SHELF, 1, x, G + 1, z, x, z); return;
        }
        if (sx >= 0 && Math.floorMod(sx, 4) == 2 && cross && Math.floorMod(sx, 8) == 2) set(col, G + 1, part(SHOPPING_CART, 0, 0));   // v4: 카트는 가운데 가로 통로 정해진 자리에만
    }

    // ------------------------------------------------------------------ 주유소 (v3: 길 쪽을 정면으로 돌림)
    /**
     * 로컬 좌표(정면 = 북쪽 = 길): 앞쪽 캐노피 아래 주유 섬(연석·보호 기둥·주유기·쓰레기통) 1~2줄,
     * 뒤쪽 편의점(편의점과 같은 실내·자동문·차양·간판) + 가게 앞 얼음 냉장고·입간판·분리수거함·프로판 보관장, 옆 공기 주입기.
     */
    static void gas(int x, int z, Lot L, short[] col) {
        set(col, G, CONC_LG);
        Rot R = storeRot(L);
        int lx = R.cx(x, z), lz = R.cz(x, z), W = R.W, D = R.D;
        int brand = TownGen.gasBrand(L);
        short band = new short[]{CONC_ORANGE, CONC_CYAN, LINE_Y}[brand];
        boolean intact = ok(L.x0, L.z0);
        R.put(col, Obj.GAS_PYLON[brand], 0, W - 4, G + 1, 0, x, z);                                  // 브랜드 기둥 간판 (가격판)
        int cx0 = 2, cx1 = W - 2, cz0 = 2, cz1 = 2 + Math.min(13, Math.max(8, D / 2 - 2));
        if (lx >= cx0 && lx < cx1 && lz >= cz0 && lz < cz1) {
            boolean pillar = (lx == cx0 + 1 || lx == cx1 - 2) && (lz == cz0 + 1 || lz == cz1 - 2);
            if (pillar) for (int y = G + 1; y <= G + 5; y++) set(col, y, CONC_W);
            boolean edge = lx == cx0 || lx == cx1 - 1 || lz == cz0 || lz == cz1 - 1;
            // 캐노피: 가장자리 두 칸 높이 띠(브랜드 색 + 아래 흰 줄) + 흰 천장 — 예전 한 칸 판은 얇은 띠처럼 보였음
            set(col, G + 6, CONC_W);
            if (edge) set(col, G + 7, band);
            // (캐노피 위 문양 판·3×3 문양은 없앰 — 브랜드 기둥 간판(가격판)에 로고가 있고, 캐노피 위 문양은 너무 컸음)
            if (!edge && Math.floorMod(lx, 4) == 0 && Math.floorMod(lz, 3) == 0) set(col, G + 5, Noise.rnd(x, 0, z, 948) < (intact ? 0.6 : 0.3) ? CEIL_LIT[0] : CEIL[0]);
            // 주유 섬: 동서로 긴 섬, 양끝 보호 기둥, 5칸마다 주유기(화면은 섬 길이 방향, 노즐은 차 쪽)
            // 섬 하나 = 9칸 [기둥 연석 주유기 연석 쓰레기통 연석 주유기 연석 기둥], 섬 사이 4칸 (차로)
            if (brand == 1 && cz1 - cz0 >= 11) {                                      // v4 보레알리스: 남북으로 긴 섬 여러 줄 (차가 앞뒤로 들어옴)
                int nI = Math.max(1, (cx1 - cx0 - 4) / 7), ixs = cx0 + 2 + Math.max(0, (cx1 - cx0 - 4 - (nI - 1) * 7 - 1) / 2);
                int uz = lz - (cz0 + (cz1 - cz0 - 9) / 2), q = lx - ixs;
                if (q >= 0 && q % 7 == 0 && q / 7 < nI && uz >= 0 && uz <= 8 && !pillar) {
                    switch (uz) {
                        case 0 -> set(col, G + 1, PUMP_BOLLARD[R.f(0)]);
                        case 8 -> set(col, G + 1, PUMP_BOLLARD[R.f(2)]);
                        case 2, 6 -> Obj.put(col, MIN, Obj.GAS_PUMP, R.f(0), x, G + 1, z, x, z);
                        case 4 -> set(col, G + 1, ISLAND_BIN[R.f(1)]);
                        default -> set(col, G + 1, PUMP_CURB[R.f(1)]);
                    }
                }
                return;
            }
            int span = cx1 - cx0 - 6, nIs = brand == 2 ? 1 : Math.max(1, (span + 4) / 13), used = nIs * 13 - 4, ix0 = cx0 + 3 + Math.max(0, (span - used) / 2);
            boolean two = cz1 - cz0 >= 11 && brand != 2;                             // 솔렌: 가운데 섬 하나
            int[] isl = two ? new int[]{cz0 + 3, cz1 - 4} : new int[]{(cz0 + cz1) / 2};
            int u = lx - ix0, p = Math.floorMod(u, 13);
            for (int iz : isl) {
                if (lz != iz || u < 0 || u >= used || p > 8 || pillar) continue;
                switch (p) {
                    case 0 -> set(col, G + 1, PUMP_BOLLARD[R.f(2)]);
                    case 8 -> set(col, G + 1, PUMP_BOLLARD[R.f(0)]);
                    case 2, 6 -> Obj.put(col, MIN, Obj.GAS_PUMP, R.f(1), x, G + 1, z, x, z);
                    case 4 -> set(col, G + 1, ISLAND_BIN[R.f(0)]);
                    default -> set(col, G + 1, PUMP_CURB[R.f(0)]);
                }
            }
            return;
        }
        // 편의점 (뒤쪽, 정면이 캐노피·길 쪽)
        int sx0 = brand == 1 ? 3 : brand == 2 ? Math.max(3, W - 19) : Math.max(3, (W - 16) / 2);   // v4: 가게 자리 — 코베인 가운데, 보레알리스 왼쪽, 솔렌 오른쪽
        int sx1 = Math.min(W - 3, sx0 + 16), sz0 = cz1 + 5, sz1 = Math.min(D - 2, sz0 + 11);
        if (sz1 - sz0 < 7 || sx1 - sx0 < 12) return;
        int cx = (sx0 + sx1) / 2;
        if (lz == sz0 - 1) {                                                                       // 가게 앞
            if (lx == sx0 + 1 || lx == sx0 + 2) R.put(col, Obj.ICE_CHEST, 0, sx0 + 1, G + 1, sz0 - 1, x, z);
            else if (lx == cx - 3) set(col, G + 1, A_FRAME_SIGN[R.f(0)]);
            else if (lx == cx + 2) set(col, G + 1, PLANTER_BOX[R.f(0)]);
            else if (lx == cx + 3) set(col, G + 1, RECYCLE_BINS[R.f(0)]);
            else if (lx == sx1 - 3 || lx == sx1 - 2) R.put(col, Obj.PROPANE_CAGE, 0, sx1 - 3, G + 1, sz0 - 1, x, z);
        }
        if (lz >= sz0 - 2 && lz <= sz0 - 1 && Math.abs(lx - cx) <= 1) R.put(col, Obj.STORE_AWNING, 0, cx - 1, G + 3, sz0 - 2, x, z);
        if (lx == sx1 + 2 && lx < W - 1 && lz == sz0) R.put(col, Obj.AIR_STATION, 0, lx, G + 1, lz, x, z);          // 옆 공기 주입기
        int chain = TownGen.storeChain(L);
        if (lz == sz0 - 1) R.put(col, Obj.STORE_SIGN[chain], 0, cx - 3, G + 4, sz0 - 1, x, z);
        if (lx < sx0 || lx >= sx1 || lz < sz0 || lz >= sz1) return;
        boolean wall = lx == sx0 || lx == sx1 - 1 || lz == sz0 || lz == sz1 - 1;
        for (int y = G + 1; y <= G + 4; y++) {
            short b = wall ? CONC_W : AIR;
            if (wall && y == G + 4) b = band;
            if (lz == sz0 && y <= G + 3 && lx > sx0 && lx < sx1 - 1) b = Noise.rnd(x, y, z, 949) < brk(0.35, intact) ? AIR : GLASS;
            set(col, y, b);
        }
        set(col, G + 5, !intact && Noise.value3(x / 4.0, 23, z / 4.0) > 0.82 ? AIR : CONC_G);
        if (lz == sz0 && Math.abs(lx - cx) <= 1) { R.put(col, Obj.AUTO_DOOR, 0, cx - 1, G + 1, sz0, x, z); return; }
        if (wall) return;
        storeInterior(R, x, z, lx - sx0, lz - sz0, sx1 - sx0 - 2, sz1 - sz0 - 2, sx0, sz0, cx, intact, chain, col);
    }

    // ------------------------------------------------------------------ 편의점 (체인마다 벽 띠 색·기둥 간판 자리 다름)
    /**
     * 편의점 (v3): 길에 닿은 쪽을 정면으로 돌려 지음. 설계는 '정면 = 북쪽' 기준 로컬 좌표(cx, cz)로 하고
     * 돌림(rot: 0 북 1 동 2 남 3 서)으로 세계 좌표·오브젝트 방향을 바꿈 — 정면(통유리·자동문·간판·주차장)이 늘 길을 봄.
     */
    static final class Rot {
        final int rot, x0, z0, x1, z1, W, D;
        Rot(Lot L, int rot) {
            this.rot = rot; x0 = L.x0; z0 = L.z0; x1 = L.x1; z1 = L.z1;
            boolean side = rot == 1 || rot == 3;
            W = side ? z1 - z0 : x1 - x0; D = side ? x1 - x0 : z1 - z0;
        }
        int cx(int x, int z) { return switch (rot) { case 1 -> z - z0; case 2 -> x1 - 1 - x; case 3 -> z1 - 1 - z; default -> x - x0; }; }
        int cz(int x, int z) { return switch (rot) { case 1 -> x1 - 1 - x; case 2 -> z1 - 1 - z; case 3 -> x - x0; default -> z - z0; }; }
        int wx(int cx, int cz) { return switch (rot) { case 1 -> x1 - 1 - cz; case 2 -> x1 - 1 - cx; case 3 -> x0 + cz; default -> x0 + cx; }; }
        int wz(int cx, int cz) { return switch (rot) { case 1 -> z0 + cx; case 2 -> z1 - 1 - cz; case 3 -> z1 - 1 - cx; default -> z0 + cz; }; }
        int f(int fc) { return (fc + rot) & 3; }
        /** 로컬 원점·로컬 방향으로 여러 칸 오브젝트 */
        void put(short[] col, Obj.Kind k, int fc, int ocx, int y, int ocz, int x, int z) { Obj.put(col, MIN, k, f(fc), wx(ocx, ocz), y, wz(ocx, ocz), x, z); }
    }
    /** 정면 방향: 길에 닿은 면 중 깊이가 넉넉한 쪽 (북·남 우선) */
    static Rot storeRot(Lot L) {
        int[] pref = {L.n ? 0 : -1, L.s ? 2 : -1, L.w ? 3 : -1, L.e ? 1 : -1};
        for (int r : pref) { if (r < 0) continue; Rot R = new Rot(L, r); if (R.D >= 19 && R.W >= 12) return R; }
        for (int r : pref) if (r >= 0) return new Rot(L, r);
        return new Rot(L, 0);
    }

    static void store(int x, int z, Lot L, int chain, short[] col) {
        set(col, G, ASPHALT);
        Rot R = storeRot(L);
        int lx = R.cx(x, z), lz = R.cz(x, z);
        int x0 = 2, x1 = Math.min(R.W - 2, 20), z0 = 8, z1 = Math.min(R.D - 2, z0 + 12);
        if (x1 - x0 < 8 || z1 - z0 < 7) { set(col, G, GRASS); return; }
        int cx = (x0 + x1) / 2;
        short band = new short[]{CONC_ORANGE, CONC_RED, CONC_GREEN, CONC_BLUE}[chain];
        short wallM = chain == 3 ? CONC_G : CONC_W;
        boolean intact = ok(L.x0, L.z0);
        // 앞 주차장: 칸 4칸 폭 × 6칸 깊이, 칸마다 같은 원점의 차 (기수 = 가게 쪽)
        if (lz < z0) {
            if (lz >= 1 && Math.floorMod(lx - x0, 4) == 0 && lz < z0 - 1) set(col, G, LINE_W);
            int slot = Math.floorDiv(lx - x0, 4), sox = x0 + slot * 4 + 1;
            boolean pylonSlot = chain == 2 && sox <= cx && sox + 2 >= cx - 1;
            boolean doorSlot = sox - 1 <= cx + 1 && sox + 3 >= cx - 1;                                // 자동문 앞 칸은 비움 (차가 입구를 막지 않게)
            if (slot >= 0 && sox + 3 <= x1 && !pylonSlot && !doorSlot && Noise.rnd(L.key, slot, 0, 955) < 0.3)
                R.put(col, Obj.SEDAN, 0, sox, G + 1, 1, x, z);
        }
        // 기둥 간판: 지플로 왼쪽 모서리, 미닛박스 오른쪽 모서리, 루모 주차장 가운데, 큐빅 지붕 위
        int[][] py = {{0, 0}, {x1 - 2, 0}, {cx - 1, 2}, {cx - 1, z0 + 2}};
        int pyY = chain == 3 ? G + 6 : G + 1;
        R.put(col, Obj.STORE_PYLON[chain], 0, py[chain][0], pyY, py[chain][1], x, z);
        if (lz == z0 - 1) R.put(col, Obj.STORE_SIGN[chain], 0, cx - 3, G + 4, z0 - 1, x, z);
        // 가게 앞 (주차장과 정면 사이 한 줄): 파라솔 테이블, 얼음 냉장고, 입간판, 분리수거함, 화분 / 자동문 위 차양
        if (lz == z0 - 1 && lx >= x0 && lx < x1) {
            set(col, G, SIDEWALK);
            int pt = x0 + 1;
            if (lx >= pt && lx <= pt + 2 && pt + 2 < cx - 3) R.put(col, Obj.PATIO_SET, 0, pt, G + 1, z0 - 1, x, z);
            else if (lx >= pt + 4 && lx <= pt + 6 && pt + 6 < cx - 3) R.put(col, Obj.PATIO_SET, 0, pt + 4, G + 1, z0 - 1, x, z);
            else if (lx == cx - 2) set(col, G + 1, A_FRAME_SIGN[R.f(0)]);
            else if (lx == cx + 2) set(col, G + 1, PLANTER_BOX[R.f(0)]);
            else if ((lx == cx + 3 || lx == cx + 4) && cx + 4 < x1 - 1) R.put(col, Obj.ICE_CHEST, 0, cx + 3, G + 1, z0 - 1, x, z);
            else if (lx == x1 - 2 && x1 - 2 > cx + 5) set(col, G + 1, RECYCLE_BINS[R.f(0)]);
        }
        if (lz >= z0 - 2 && lz <= z0 - 1 && Math.abs(lx - cx) <= 1) R.put(col, Obj.STORE_AWNING, 0, cx - 1, G + 3, z0 - 2, x, z);
        // (지붕 위 체인 문양 간판은 없앰 — 정면 띠 간판·기둥 간판에 이미 로고가 있어 겹치고, 3×3 문양이 가게에 비해 너무 컸음)
        if (lx < x0 || lx >= x1 || lz < z0 || lz >= z1) return;
        set(col, G, CONC_LG);
        boolean wall = lx == x0 || lx == x1 - 1 || lz == z0 || lz == z1 - 1;
        for (int y = G + 1; y <= G + 4; y++) {
            short b = wall ? wallM : AIR;
            if (wall && y == G + 4) b = band;
            if (lz == z0 && y <= G + 3 && lx > x0 && lx < x1 - 1) b = Math.abs(lx - cx) <= 1 && y <= G + 2 ? AIR : (Noise.rnd(x, y, z, 956) < brk(0.35, intact) ? AIR : GLASS);   // 통유리 + 자동문
            set(col, y, b);
        }
        set(col, G + 5, !intact && Noise.value3(x / 4.0, 21, z / 4.0) > 0.82 ? AIR : CONC_G);
        if (lz == z0) set(col, G + 6, band);                                                            // 정면 지붕 끝 띠 (간판 벽 없이)
        if (lz == z0 && Math.abs(lx - cx) <= 1) { R.put(col, Obj.AUTO_DOOR, 0, cx - 1, G + 1, z0, x, z); return; }
        if (wall) return;
        storeInterior(R, x, z, lx - x0, lz - z0, x1 - x0 - 2, z1 - z0 - 2, x0, z0, cx, intact, chain, col);
    }

    /**
     * 편의점 실내 (v3, 참고: 한국 편의점) — 로컬 좌표(정면 = 북쪽)로 설계, 모든 소품은 손님이 서는 쪽을 봄.
     *   뒷벽: 음료 냉장 쇼케이스(입구 쪽) + 오른쪽 끝 오픈 냉장 진열대·온수기
     *   왼쪽 벽: 벽 진열대(매장 쪽), 입구 쪽 끝에 아이스크림 냉동고(벽 따라 2칸)
     *   오른쪽 앞: 계산대 줄(손님 쪽, 가운데 포스, ㄱ자 끝은 매장 안쪽) + 뒤 담배 진열장 + 직원 통로
     *   오른쪽 벽 뒤쪽: 전자레인지·온수기 코너, 가운데: 양면 곤돌라 줄 + 양 끝 행사 매대(바깥쪽), 입구 옆 장바구니, 줄 조명
     */
    /**
     * v4 (요구 #130): 체인마다 다른 실내. 모두 가게 크기(R × B)에 맞춰 줄 수·길이가 정해지고, 정해진 자리 밖엔 아무것도 없음.
     *  0 지플로   : 오른쪽 앞 계산대(ㄱ자) · 뒷벽 음료 냉장 · 가운데 가로 곤돌라 줄 · 왼쪽 벽 과자 진열 (아래 원래 배치)
     *  1 미닛박스 : 왼쪽 앞 계산대 · 오른쪽 벽 전체 음료 냉장 · 뒷벽 델리 진열대 + 왼쪽 끝 즉석 조리 코너 · 세로 곤돌라 줄
     *  2 루모     : 뒤 가운데 계산대(뒤 담배장) · 앞 가운데 빵·커피 섬 · 왼쪽 벽 음료 냉장 · 오른쪽 벽 아이스크림·과자 · 양옆 짧은 세로 곤돌라
     *  3 큐빅     : 좁은 통로 촘촘한 가로 곤돌라 · 뒤 오른쪽 긴 계산대 · 왼쪽 벽 음료 냉장 · 뒷벽 냉장 진열 · 앞 오른쪽 냉동고
     */
    static void storeInterior(Rot Rt, int x, int z, int lx, int lz, int R, int B, int sx0, int sz0, int cx, boolean intact, int chain, short[] col) {
        switch (chain) {
            case 1 -> { set(col, G, B_VINYL_TILE_GREEN); minuteBox(Rt, x, z, lx, lz, R, B, sx0, sz0, cx, intact, col); }
            case 2 -> { set(col, G, B_HARDWOOD_OAK); lumo(Rt, x, z, lx, lz, R, B, sx0, sz0, cx, intact, col); }
            case 3 -> { set(col, G, B_CERAMIC_TILE); cubiq(Rt, x, z, lx, lz, R, B, sx0, sz0, cx, intact, col); }
            default -> ziplo(Rt, x, z, lx, lz, R, B, sx0, sz0, cx, intact, col);
        }
        if (!intact && get(col, G + 1) == AIR && Noise.value3(x / 3.0, 22, z / 3.0) > 0.88) set(col, G + 1, MOSS_CARPET);
    }
    static short get(short[] col, int y) { return col[y - MIN]; }
    /** 줄 조명 (체인마다 줄 간격 다름) */
    static void storeLights(Rot Rt, int x, int z, int lx, int lz, int B, int every, boolean intact, short[] col) {
        if (Math.floorMod(lz, every) == 0 && lz < B && lx > 0) set(col, G + 4, Noise.rnd(x, 2, z, 958) < (intact ? 0.5 : 0.15) ? CEIL_LIT[Rt.f(0)] : CEIL[Rt.f(0)]);
    }
    /** 로컬 사각형에 맞춰 여러 칸 오브젝트 */
    static void fitLocal(Rot Rt, short[] col, Obj.Kind k, int fc, int ax, int az, int bx, int bz, int x, int z) {
        int x0 = Rt.wx(ax, az), z0 = Rt.wz(ax, az), x1 = Rt.wx(bx, bz), z1 = Rt.wz(bx, bz);
        Obj.putFit(col, MIN, k, Rt.f(fc), Math.min(x0, x1), Math.min(z0, z1), Math.max(x0, x1), Math.max(z0, z1), G + 1, x, z);
    }

    // 계산대: 포스 바로 옆 한 칸만 바구니·받침이 올려진 카운터, 나머지는 빈 상판 카운터 (요구 #146)
    static void minuteBox(Rot Rt, int x, int z, int lx, int lz, int R, int B, int sx0, int sz0, int cx, boolean intact, short[] col) {
        final int N = 0, E = 1, S = 2, Wd = 3;
        int ox = sx0 + lx, oz = sz0 + lz, c = cx - sx0;
        storeLights(Rt, x, z, lx, lz, B, 2, intact, col);
        if (lx == R) { Rt.put(col, Obj.DRINK_COOLER, Wd, ox, G + 1, oz, x, z); return; }            // 오른쪽 벽 전체 음료 냉장
        if (lz == B) {                                                                                // 뒷벽: 왼쪽 즉석 조리 + 델리
            if (lx <= 3) { Rt.put(col, lx == 2 ? Obj.MICROWAVE_STATION : Obj.HOT_WATER_STATION, N, ox, G + 1, oz, x, z); return; }
            Rt.put(col, Obj.OPEN_CASE, N, ox, G + 1, oz, x, z); return;
        }
        if (lz >= 1 && lz <= 3 && lx <= 3) {                                                          // 왼쪽 앞 계산대
            if (lx == 1) { Rt.put(col, Obj.CIGARETTE_CABINET, E, ox, G + 1, oz, x, z); return; }
            if (lx == 3) { Rt.put(col, lz == 2 ? Obj.POS_COUNTER : lz == 3 ? Obj.STORE_COUNTER : Obj.STORE_COUNTER_PLAIN, E, ox, G + 1, oz, x, z); return; }
            return;
        }
        if (lz == 4 && lx == 3) { Rt.put(col, Obj.STORE_COUNTER_PLAIN, S, ox, G + 1, oz, x, z); return; }
        if (lz == 4 && lx < 3) return;
        // 세로 곤돌라 줄: lx = 6, 9, 12 … (오른쪽 냉장 앞 2칸 비움), lz 3 .. B-2
        if (lx >= 6 && lx <= R - 3 && (lx - 6) % 3 == 0 && lz >= 3 && lz <= B - 2 && B >= 6 && Math.abs(lx - c) > 1) {
            boolean end = lz == 3 || lz == B - 2;
            Rt.put(col, end ? Obj.GONDOLA_END : Obj.GONDOLA_SHELF, end ? (lz == 3 ? N : S) : (((lx - 6) / 3) % 2 == 0 ? E : Wd), ox, G + 1, oz, x, z);
            return;
        }
        if (lz == 1 && lx == c + 2 && c + 2 < R - 1) set(col, G + 1, BASKET_STACK[Rt.f(N)]);
    }

    static void lumo(Rot Rt, int x, int z, int lx, int lz, int R, int B, int sx0, int sz0, int cx, boolean intact, short[] col) {
        final int N = 0, E = 1, S = 2, Wd = 3;
        int ox = sx0 + lx, oz = sz0 + lz, c = cx - sx0;
        storeLights(Rt, x, z, lx, lz, B, 3, intact, col);
        if (lx == 1) { Rt.put(col, Obj.DRINK_COOLER, E, ox, G + 1, oz, x, z); return; }             // 왼쪽 벽 음료 냉장
        if (lx == R) {                                                                                // 오른쪽 벽: 앞 냉동고 + 과자 벽
            if (lz == 1 || lz == 2) { fitLocal(Rt, col, Obj.ICE_FREEZER, Wd, R, 1, R, 2, x, z); return; }
            if (lz >= 4 && lz <= B - 3) { Rt.put(col, Obj.SNACK_WALL_SHELF, Wd, ox, G + 1, oz, x, z); return; }
        }
        if (lz == B && Math.abs(lx - c) <= 2) { Rt.put(col, Obj.CIGARETTE_CABINET, N, ox, G + 1, oz, x, z); return; }   // 뒤 가운데 계산대
        if (lz == B - 2 && Math.abs(lx - c) <= 2) { Rt.put(col, lx == c ? Obj.POS_COUNTER : lx == c + 1 ? Obj.STORE_COUNTER : Obj.STORE_COUNTER_PLAIN, N, ox, G + 1, oz, x, z); return; }
        if (lz == B - 1 && Math.abs(lx - c) <= 2) return;                                             // 직원 통로
        if (lz == 3 && B >= 8) {                                                                      // 앞 가운데 빵·커피 섬
            if (lx == c - 1 || lx == c) { Rt.put(col, Obj.PASTRY_CASE, N, ox, G + 1, oz, x, z); return; }
            if (lx == c + 1) { Rt.put(col, Obj.CAFE_COUNTER, N, ox, G + 1, oz, x, z); return; }
        }
        // 양옆 짧은 세로 곤돌라 (lx 4, R-3), lz 2 .. B-4
        if ((lx == 4 || lx == R - 3) && R >= 11 && lz >= 2 && lz <= B - 4) {
            boolean end = lz == 2 || lz == B - 4;
            Rt.put(col, end ? Obj.GONDOLA_END : Obj.GONDOLA_SHELF, end ? (lz == 2 ? N : S) : (lx == 4 ? Wd : E), ox, G + 1, oz, x, z);
            return;
        }
        if (lz == 1 && lx == c - 3 && c - 3 > 1) set(col, G + 1, BASKET_STACK[Rt.f(N)]);
    }

    static void cubiq(Rot Rt, int x, int z, int lx, int lz, int R, int B, int sx0, int sz0, int cx, boolean intact, short[] col) {
        final int N = 0, E = 1, S = 2, Wd = 3;
        int ox = sx0 + lx, oz = sz0 + lz, c = cx - sx0;
        storeLights(Rt, x, z, lx, lz, B, 2, intact, col);
        if (lx == 1) { Rt.put(col, Obj.DRINK_COOLER, E, ox, G + 1, oz, x, z); return; }             // 왼쪽 벽 음료 냉장
        if (lz == B) {                                                                                // 뒷벽: 냉장 진열 + 오른쪽 담배장
            if (lx >= R - 4) { Rt.put(col, Obj.CIGARETTE_CABINET, N, ox, G + 1, oz, x, z); return; }
            Rt.put(col, Obj.OPEN_CASE, N, ox, G + 1, oz, x, z); return;
        }
        if (lz == B - 1 && lx >= R - 4) return;                                                       // 직원 통로
        if (lz == B - 2 && lx >= R - 4) { Rt.put(col, lx == R - 2 ? Obj.POS_COUNTER : lx == R - 1 ? Obj.STORE_COUNTER : Obj.STORE_COUNTER_PLAIN, N, ox, G + 1, oz, x, z); return; }
        if (lz == 1 && (lx == R - 1 || lx == R)) { fitLocal(Rt, col, Obj.ICE_FREEZER, N, R - 1, 1, R, 1, x, z); return; }   // 앞 오른쪽 냉동고
        if (lx == R && (lz == 2 || lz == 3)) { Rt.put(col, Obj.HOT_WATER_STATION, Wd, ox, G + 1, oz, x, z); return; }
        // 촘촘한 가로 곤돌라: lz 3, 5, 7 … (계산대 앞 두 줄 비움), 문 앞 세로 통로(c±1) 끊김
        if (lz >= 3 && lz <= B - 4 && (lz - 3) % 2 == 0 && lx >= 3 && lx <= R - 2 && Math.abs(lx - c) > 1) {
            boolean end = lx == 3 || lx == R - 2 || lx == c - 2 || lx == c + 2;
            int f = lx == 3 || lx == c + 2 ? Wd : lx == R - 2 || lx == c - 2 ? E : ((lz - 3) / 2 % 2 == 0 ? N : S);
            Rt.put(col, end ? Obj.GONDOLA_END : Obj.GONDOLA_SHELF, f, ox, G + 1, oz, x, z);
        }
    }

    static void ziplo(Rot Rt, int x, int z, int lx, int lz, int R, int B, int sx0, int sz0, int cx, boolean intact, short[] col) {
        final int N = 0, E = 1, S = 2, Wd = 3;
        boolean big = R >= 11 && B >= 8;
        int ox = sx0 + lx, oz = sz0 + lz;                                        // 이 칸의 로컬 좌표
        set(col, G, B_VINYL_TILE);
        if (Math.floorMod(lz, 3) == 0 && lz < B) set(col, G + 4, Noise.rnd(x, 2, z, 958) < (intact ? 0.5 : 0.15) ? CEIL_LIT[Rt.f(0)] : CEIL[Rt.f(0)]);   // 줄 조명
        if (lz == B) {
            if (lx <= R - (big ? 4 : 1)) { Rt.put(col, Obj.DRINK_COOLER, N, ox, G + 1, oz, x, z); return; }
            if (big && lx <= R - 2) { Rt.put(col, Obj.OPEN_CASE, N, ox, G + 1, oz, x, z); return; }
            if (big) { Rt.put(col, Obj.HOT_WATER_STATION, Wd, ox, G + 1, oz, x, z); return; }
        }
        if (lx == 1) {
            if (lz == 1 || lz == 2) { Rt.put(col, Obj.ICE_FREEZER, E, sx0 + 1, G + 1, sz0 + 1, x, z); return; }
            if (lz >= 4 && lz <= B - 1) { Rt.put(col, Obj.SNACK_WALL_SHELF, E, ox, G + 1, oz, x, z); return; }
        }
        if (lz >= 1 && lz <= 3) {
            if (lx == R) { Rt.put(col, Obj.CIGARETTE_CABINET, Wd, ox, G + 1, oz, x, z); return; }
            if (lx == R - 2) { Rt.put(col, lz == 2 ? Obj.POS_COUNTER : lz == 3 ? Obj.STORE_COUNTER : Obj.STORE_COUNTER_PLAIN, Wd, ox, G + 1, oz, x, z); return; }
            if (lx == R - 1) return;                                                  // 직원 통로
        }
        if (lz == 4 && lx == R - 2) { Rt.put(col, Obj.STORE_COUNTER_PLAIN, S, ox, G + 1, oz, x, z); return; }   // 계산대 끝 (ㄱ자, 매장 안쪽)
        if (lz == 4 && (lx == R - 1 || lx == R)) return;
        if (lx == R && lz >= 6 && lz <= B - 1) { Rt.put(col, (lz & 1) == 0 ? Obj.MICROWAVE_STATION : Obj.HOT_WATER_STATION, Wd, ox, G + 1, oz, x, z); return; }
        int gx0 = 4, gx1 = R - 4;                                                  // 왼쪽 벽 진열대와 사이 통로 두 칸
        if (gx1 - gx0 >= 2 && lz >= 5 && lz <= B - 2 && (lz - 5) % 3 == 0 && lx >= gx0 && lx <= gx1) {
            Obj.Kind k = lx == gx0 || lx == gx1 ? Obj.GONDOLA_END : Obj.GONDOLA_SHELF;
            int f = lx == gx0 ? Wd : lx == gx1 ? E : N;
            Rt.put(col, k, f, ox, G + 1, oz, x, z);
            return;
        }
        if (lz == 1 && ox == cx + 2 && lx < R - 3) { set(col, G + 1, BASKET_STACK[Rt.f(N)]); return; }
    }

    // ------------------------------------------------------------------ 교회
    static void church(int x, int z, Lot L, short[] col) {
        set(col, G, GRASS);
        int x0 = L.x0 + 3, x1 = L.x1 - 3, z0 = L.z0 + 4, z1 = L.z1 - 4;
        if (x1 - x0 < 9 || z1 - z0 < 14) return;
        int cx = (x0 + x1) / 2;
        if (z < z0 && Math.abs(x - cx) <= 1) set(col, G, GRAVEL);
        if (x < x0 || x >= x1 || z < z0 || z >= z1) return;
        int W = x1 - x0, wallTop = G + 8, half = W / 2, dist = Math.min(x - x0, x1 - 1 - x);
        boolean wall = x == x0 || x == x1 - 1 || z == z0 || z == z1 - 1;
        set(col, G, STONEBRICK);
        for (int y = G + 1; y <= wallTop; y++) {
            short b = wall ? STONEBRICK : AIR;
            if (wall && (z - z0) % 4 == 2 && y >= G + 3 && y <= G + 6 && (x == x0 || x == x1 - 1)) b = Noise.rnd(x, y, z, 950) < brk(0.3, ok(L.x0, L.z0)) ? AIR : GLASS_LB;
            if (z == z0 && Math.abs(x - cx) <= 1 && y <= G + 4) b = AIR;
            set(col, y, b);
        }
        // 박공 지붕 (동서 경사)
        int ry = wallTop + 1 + dist;
        if (dist <= half) {
            set(col, ry, dist == half ? DARK_PLANKS : (x - x0 < x1 - 1 - x ? ROOF_E : ROOF_W));
            if (z == z0 || z == z1 - 1) for (int y = wallTop + 1; y < ry; y++) set(col, y, STONEBRICK);
            if (!ok(L.x0, L.z0) && Noise.value3(x / 4.0, ry, z / 4.0) > 0.72) set(col, ry, AIR);
        }
        // 종탑 (정면 가운데)
        if (Math.abs(x - cx) <= 1 && z - z0 <= 2) {
            for (int y = G + 1; y <= wallTop + half + 6; y++) set(col, y, (Math.abs(x - cx) == 1 || z - z0 != 1) ? STONEBRICK : (y < G + 5 ? AIR : AIR));
            if (x == cx && z - z0 == 1) for (int y = wallTop + half + 6; y <= wallTop + half + 12; y++) set(col, y, IRON_BARS);
        }
        // 장의자 (정면 = 북쪽 문을 등지고 남쪽 제단을 봄)
        if (!wall && z > z0 + 3 && z < z1 - 4 && (z - z0) % 2 == 0 && Math.abs(x - cx) > 1) set(col, G + 1, OAK_STAIR_N);
        if (!wall && z == z1 - 3 && Math.abs(x - cx) <= 2) set(col, G + 1, QUARTZ);
    }

    // ------------------------------------------------------------------ 공장 (톱니 지붕)
    static void factory(int x, int z, Places.City c, int bx, int bz, int x0, int z0, int x1, int z1, short[] col) {
        set(col, G, CONC_G);
        int owner = TownGen.owner(c, bx, bz);
        if (z < z0 || z >= z1 || x < x0 || x >= x1) {
            // v4 5단계: 공장 둘레 보안 담장 (철망 2칸 + 가시철선), 정문(하역문 앞)·선로 자리는 트임
            boolean ring = (x == x0 - 3 || x == x1 + 2) && z >= z0 - 3 && z <= z1 + 2 || (z == z0 - 3 || z == z1 + 2) && x >= x0 - 3 && x <= x1 + 2;
            boolean gap = z == z0 - 3 && Math.abs(x - (x0 + x1) / 2) <= 5 || x == x0 - 2 && z == z1 + 2;
            if (ring && !gap) { set(col, G + 1, CHAIN_LINK); set(col, G + 2, CHAIN_LINK); set(col, G + 3, BARBED); }
            if (x == x0 - 2 && z >= z0) set(col, G + 1, Pal.RAILROAD_TRACK[0]);                       // 공장 옆 화물 선로
            if (owner >= 0 && z == z0 - 1) {                                                   // v4: 회사 대형 로고 (하역문 위) + 심볼만 있는 로고면 오른쪽 채널 글자
                int fc = (x0 + x1) / 2;
                Obj.putFit(col, MIN, Obj.EMBLEM_L[owner], 0, fc - 3, z, fc + 3, z, G + 6, x, z);
                Obj.Kind wk = Obj.WORDMARK_S[owner];
                if (wk != null) Obj.putFit(col, MIN, wk, 0, fc + 5, z, fc + 4 + wk.w(), z, G + 8, x, z);
            }
            return;
        }
        boolean wall = x == x0 || x == x1 - 1 || z == z0 || z == z1 - 1;
        int wallTop = G + 12;
        int tz = Math.floorMod(z - z0, 8);
        short WALL = factoryWall(owner);
        int roof = wallTop + Math.min(tz, 6) * 4 / 6;
        for (int y = G + 1; y <= roof; y++) {
            short b = AIR;
            if (wall) {
                b = WALL;
                if (y >= G + 4 && y <= G + 9 && Math.floorMod(x + z, 4) != 0 && Noise.rnd(x, y, z, 951) > brk(0.25, ok(x0, z0))) b = GLASS_GR;     // 공장 창 (깨진 곳)
                if (z == z0 && y <= G + 5 && Math.abs(x - (x0 + x1) / 2) <= 3) b = AIR;                                          // 큰 하역문
                if (y > wallTop) b = WALL;
            }
            if (y == roof) b = tz == 7 ? AIR : (!ok(x0, z0) && Noise.value3(x / 5.0, 7, z / 5.0) > 0.78 ? AIR : CONC_G);
            set(col, y, b);
        }
        if (tz == 7) for (int y = wallTop; y <= wallTop + 4; y++) set(col, y, wall ? WALL : (Noise.rnd(x, y, z, 952) < brk(0.3, ok(x0, z0)) ? AIR : GLASS));   // 북향 채광창
        if (wall) return;
        set(col, G, CONC_G);
        // 굴뚝 (북서 모서리)
        if (x - x0 >= 2 && x - x0 <= 4 && z - z0 >= 2 && z - z0 <= 4) { for (int y = G + 1; y <= G + 30; y++) set(col, y, (x - x0 == 3 && z - z0 == 3) ? AIR : BRICKS); return; }
        factoryInterior(x, z, x0, z0, x1, z1, owner, col);
    }

    /**
     * 공장 안 (v3, Create 설비): 가운데 지게차 통로(노란 줄) 양옆으로 6칸 주기 생산 구역
     * [통로 / 기계 줄 / 보조 줄(컨베이어·작업대) / 통로 / 팔레트 랙 줄 / 통로]. 구역 종류 4가지:
     *  0 프레스·믹서 줄(디포 위 프레스, 베이슨 위 믹서 + 톱니, 축으로 이음), 1 분쇄 줄(맷돌·톱니·기어박스·윗 축, 깔때기·금고),
     *  2 유체 줄(블레이즈 버너 위 3단 탱크, 파이프·펌프, 스파우트, 증기 기관), 3 조립 줄(기계 제작대 벽·기계 팔, 작업대·제어반).
     * 앞쪽 하역장: 포장 팔레트·빈 팔레트·핸드카·지게차. 뒤 벽: 공구함·선반·제어반·응력계. 기둥은 철 거더, 천장 크레인 들보, 매단 등.
     */
    /** v4: 회사(분야)마다 공장 외벽 — 자동차 은색 패널, 철강 골함석, 에너지 콘크리트 블록, 식품 흰 칠 벽돌, 전자 짙은 패널, 제약 베이지 프리캐스트 */
    static short factoryWall(int owner) {
        if (owner < 0) return BRICKS;
        return switch (Brands.SECTOR[owner]) { case 0 -> B_METAL_PANEL_SILVER; case 1 -> B_CORRUGATED_STEEL; case 2 -> B_CMU_BLOCK; case 3 -> B_BRICK_PAINTED; case 4 -> B_METAL_PANEL_DARK; case 6 -> B_PRECAST_WARM; default -> BRICKS; };
    }
    /** v4: 분야마다 생산 구역 종류 (0 프레스·믹서, 1 분쇄, 2 유체, 3 조립) — 같은 분야라도 회사마다 순서가 다름 */
    static final int[][] SECTOR_BAYS = {{3, 0, 3}, {1, 2, 1}, {2, 2, 0}, {0, 1, 0}, {3, 3, 0}, {3, 1}, {2, 0, 2}};
    static void factoryInterior(int x, int z, int x0, int z0, int x1, int z1, int owner, short[] col) {
        int W = x1 - x0, Dp = z1 - z0, lx = x - x0, lz = z - z0, cxl = W / 2;
        boolean intact = ok(x0, z0);
        if (Math.abs(lx - cxl) == 3) set(col, G, LINE_Y);                                          // 통로 노란 줄
        if (Math.floorMod(lx, 6) == 3 && Math.floorMod(lz, 6) == 3) { set(col, G + 11, CHAIN); set(col, G + 10, Noise.rnd(x, 1, z, 954) < (intact ? 0.7 : 0.3) ? CEIL_LIT[0] : CEIL[0]); }
        if (Math.floorMod(lz, 24) == 12) set(col, G + 11, CRF_GIRDER_X);                           // 천장 크레인 들보
        if (Math.floorMod(lz, 24) == 12 && lx == cxl + 1) { set(col, G + 10, CRF_IND_IRON); for (int y = G + 7; y <= G + 9; y++) set(col, y, CHAIN); }
        boolean aisle = Math.abs(lx - cxl) <= 2;
        int oo = lz >= 4 ? (lz - 4) % 6 : -1;
        boolean walkRow = oo == 0 || oo == 3 || oo == 5;
        if (Math.floorMod(lx, 12) == 0 && walkRow && Math.floorMod((lz - 4) / 6, 2) == 0 && !aisle && lz > 3 && lz < Dp - 4) { for (int y = G + 1; y <= G + 11; y++) set(col, y, CRF_GIRDER_V); return; }   // 기둥: 통로 줄에만
        // 앞 하역장 (큰 문 앞)
        if (lz <= 3) {
            if (lx >= cxl + 5 && lx <= cxl + 6 && lz >= 1) { Obj.putFit(col, MIN, Obj.FORKLIFT, 2, x0 + cxl + 5, z0 + 1, x0 + cxl + 6, z0 + 3, G + 1, x, z); return; }
            if (!aisle && lz >= 1 && lx > 5 && lx < W - 2) {                                       // v4: 정해진 자리만 — 둘째 줄 팔레트 짐, 첫 줄 빈 팔레트 더미·핸드카
                if (lz == 2 && Math.floorMod(lx, 3) != 0) set(col, G + 1, PALLET_BOXES[0]);
                else if (lz == 1 && Math.floorMod(lx, 6) == 2) set(col, G + 1, PALLET_STACK[0]);
                else if (lz == 1 && lx == cxl - 5) Obj.put(col, MIN, Obj.HAND_TRUCK, 2, x, G + 1, z, x, z);
            }
            return;
        }
        // 뒤 벽 줄
        if (lz == Dp - 2) {
            int r = Math.floorMod(lx, 5);
            if (aisle) return;
            if (r == 0) Obj.put(col, MIN, Obj.CONTROL_CABINET, 0, x, G + 1, z, x, z);
            else if (r == 1) { set(col, G + 1, TOOL[0]); set(col, G + 3, CRF_STRESS[0]); }
            else if (r == 2) { set(col, G + 1, MSHELF[0]); set(col, G + 2, MSHELF[0]); set(col, G + 3, CRF_NIXIE[0]); }
            else if (r == 3 && Math.abs(lx + 1 - cxl) > 2 && lx + 1 < W - 1) Obj.putFit(col, MIN, Obj.WORKBENCH, 0, x, z, x + 1, z, G + 1, x, z);
            else if (r == 4 && Math.abs(lx - 1 - cxl) > 2) Obj.putFit(col, MIN, Obj.WORKBENCH, 0, x - 1, z, x, z, G + 1, x, z);
            return;
        }
        // 옆 벽
        if (lx == 1) { if (Math.floorMod(lz, 3) != 0) { set(col, G + 1, MSHELF[1]); set(col, G + 2, MSHELF[1]); } return; }
        if (lx == W - 2) { if (Math.floorMod(lz, 5) <= 1) { set(col, G + 1, DRUM[0]); if (Noise.rnd(x, 2, z, 953) < 0.4) set(col, G + 2, DRUM[0]); } return; }
        if (aisle || lz > Dp - 4) return;
        int o = (lz - 4) % 6, bay = (lz - 4) / 6;
        boolean left = lx < cxl;
        int b0 = left ? 2 : cxl + 4, b1 = left ? cxl - 4 : W - 3;
        if (lx < b0 || lx > b1) return;
        int p = lx - b0, n = b1 - b0 + 1;
        int[] bays = owner >= 0 ? SECTOR_BAYS[Brands.SECTOR[owner]] : new int[]{0, 1, 2, 3};
        int type = bays[Math.floorMod(bay * 2 + (left ? 0 : 1) + (owner >= 0 ? owner : (x0 * 31 + z0)), bays.length)];
        boolean ruin = !intact && Noise.rnd(x0 + p / 3 * 3 + (left ? 0 : 7), bay, z0, 957) < 0.25;          // 부서짐은 오브젝트 단위 (2칸짜리가 반쪽만 남지 않게)
        int fN = 0, fS = 2;
        if (o == 4) {                                                                               // 팔레트 랙 줄 (북쪽 통로를 봄)
            int q = p % 3;
            if (q <= 1 && p + (1 - q) < n) Obj.putFit(col, MIN, Obj.PALLET_RACK, fN, x - q, z, x - q + 1, z, G + 1, x, z);
            else if (q == 2) set(col, G + 1, (p / 3) % 2 == 0 ? PALLET_BOXES[0] : DRUM[0]);
            return;
        }
        if (o != 1 && o != 2) return;
        if (ruin && o == 2) return;
        switch (type) {
            case 0 -> {                                                                             // 프레스·믹서 줄
                if (o == 2) { set(col, G + 1, CONVEYOR[1]); return; }
                int s3 = p % 3;
                if (p == 0 || p == n - 1) { Obj.put(col, MIN, Obj.CONTROL_CABINET, fS, x, G + 1, z, x, z); return; }
                if (s3 == 0) { set(col, G + 1, CRF_DEPOT); set(col, G + 3, CRF_PRESS_X); }
                else if (s3 == 1) { set(col, G + 1, CRF_BASIN); set(col, G + 3, CRF_MIXER); set(col, G + 4, CRF_COG_Y); }
                else { set(col, G + 1, CRF_CASING_A); set(col, G + 2, CRF_CASING_A); set(col, G + 3, CRF_SHAFT_X); }
                set(col, G + 5, CRF_GIRDER_X);
            }
            case 1 -> {                                                                             // 분쇄 줄
                if (o == 2) { set(col, G + 1, p % 4 == 3 ? PALLET_BOXES[0] : CONVEYOR[1]); return; }
                int s4 = p % 4;
                if (s4 == 0) { set(col, G + 1, CRF_MILL); set(col, G + 2, CRF_COG_Y); set(col, G + 3, CRF_SHAFT_Y); set(col, G + 4, CRF_GEARBOX); }
                else if (s4 == 1) { set(col, G + 1, CRF_FAN_UP); set(col, G + 2, CRF_CHUTE); set(col, G + 3, CRF_CHUTE); set(col, G + 4, CRF_SHAFT_X); }
                else if (s4 == 2) { set(col, G + 1, CRF_CASING_A); set(col, G + 2, CRF_FUNNEL_UP); set(col, G + 4, CRF_SHAFT_X); }
                else { set(col, G + 1, CRF_VAULT_X); set(col, G + 2, CRF_VAULT_X); set(col, G + 4, CRF_SHAFT_X); }
                set(col, G + 5, CRF_GIRDER_X);
            }
            case 2 -> {                                                                             // 유체 줄
                int s4 = p % 4;
                if (o == 1) {
                    if (s4 == 0) { set(col, G + 1, CRF_BURNER); set(col, G + 2, CRF_TANK_B); set(col, G + 3, CRF_TANK_M); set(col, G + 4, CRF_TANK_T); }
                    else if (s4 == 1) { set(col, G + 1, CRF_CASING_C); set(col, G + 2, CRF_PIPE_X); }
                    else if (s4 == 2) { set(col, G + 1, CRF_CASING_C); set(col, G + 2, CRF_PUMP_X); }
                    else { set(col, G + 1, CRF_DEPOT); set(col, G + 2, CRF_PIPE_Y); set(col, G + 3, CRF_SPOUT); }
                } else {
                    if (s4 == 0) { set(col, G + 1, CRF_CASING_C); set(col, G + 2, CRF_CASING_C); set(col, G + 3, CRF_ENGINE[fS]); }
                    else if (s4 == 3) set(col, G + 1, CRF_DRAIN);
                    else set(col, G + 1, DRUM[0]);
                }
            }
            default -> {                                                                            // 조립 줄
                if (o == 1) {
                    int s5 = p % 5;
                    if (s5 <= 2) for (int y = G + 1; y <= G + 3; y++) set(col, y, CRF_CRAFTER[fS]);
                    else if (s5 == 3) { set(col, G + 1, CRF_CASING_B); set(col, G + 2, CRF_ARM); }
                    else set(col, G + 1, CRF_DEPOT);
                    set(col, G + 5, CRF_GIRDER_X);
                } else {
                    int q = p % 3;
                    if (q <= 1 && p + (1 - q) < n) Obj.putFit(col, MIN, Obj.WORKBENCH, fS, x - q, z, x - q + 1, z, G + 1, x, z);
                    else Obj.put(col, MIN, Obj.CONTROL_CABINET, fS, x, G + 1, z, x, z);
                }
            }
        }
    }

    // ------------------------------------------------------------------ 공원
    static void park(int x, int z, int x0, int z0, int x1, int z1, short[] col) {
        Parks.green(x, z, x0, z0, x1, z1, Noise.hash(x0, z0, 0, 2100), col);
    }

    // ------------------------------------------------------------------ 경기장 (v3)
    /**
     * 타원형 경기장: 바깥 광장 → 외벽(은색 패널, 네 방향 출입 통로) → 계단식 관람석(파란 좌석이 경기장을 봄, 12칸마다 통로 계단)
     * → 트랙(붉은 흙) → 잔디 경기장(흰 줄·센터 서클·골대 자리). 네 모서리 조명탑.
     */
    static void stadium(int x, int z, int x0, int z0, int x1, int z1, short[] col) {
        double cx = (x0 + x1 - 1) / 2.0, cz = (z0 + z1 - 1) / 2.0;
        double rx = (x1 - x0) / 2.0 - 5, rz = (z1 - z0) / 2.0 - 5;
        double dx = x - cx, dz = z - cz;
        double e = Math.sqrt(dx * dx / (rx * rx) + dz * dz / (rz * rz));
        set(col, G, (Math.floorMod(x, 6) == 0 || Math.floorMod(z, 6) == 0) ? B_GRANITE_DARK : B_TERRAZZO);      // 광장
        // 조명탑 (블록 네 모서리 안쪽)
        int ex = Math.min(x - x0, x1 - 1 - x), ez = Math.min(z - z0, z1 - 1 - z);
        if (ex == 2 && ez == 2) { for (int y = G + 1; y <= G + 26; y++) set(col, y, CONC_LG); for (int y = G + 27; y <= G + 28; y++) set(col, y, SEA_LANTERN); return; }
        if (e > 1.0) return;
        double fe = 0.56;                                                             // 경기장(잔디) 경계
        boolean gate = Math.abs(dx) < 2 || Math.abs(dz) < 2;                          // 네 방향 출입 통로
        if (e > fe) {
            double t = (e - fe) / (1 - fe);                                           // 0 안쪽 → 1 바깥
            int h = 1 + (int) (t * 13);
            if (e > 0.965) {                                                          // 외벽
                int top = G + 16;
                for (int y = G + 1; y <= top; y++) set(col, y, (y - G) % 5 == 0 ? B_METAL_PANEL_DARK : B_METAL_PANEL_SILVER);
                if (gate) for (int y = G + 1; y <= G + 4; y++) set(col, y, AIR);
                return;
            }
            if (t < 0.08) { set(col, G, RED_SAND()); return; }                     // 트랙 바깥 줄
            if (gate && h <= 5) { set(col, G, B_POLISHED_CONCRETE); return; }              // 낮은 단: 통로가 위까지 트임 (좌석 없음)
            for (int y = G + 1; y < G + h; y++) set(col, y, CONC_LG);
            set(col, G + h, B_POLISHED_CONCRETE);
            double ang = Math.atan2(dz / rz, dx / rx);
            boolean aisle = Math.floorMod((int) Math.round(Math.toDegrees(ang)), 24) < 2;
            if (aisle) set(col, G + h, CONC_LG);
            else if (Noise.rnd(x, h, z, 1960) < 0.93) {
                int f = Math.abs(dx) / rx > Math.abs(dz) / rz ? (dx > 0 ? 3 : 1) : (dz > 0 ? 0 : 2);      // 가운데를 봄
                set(col, G + h + 1, STADIUM_SEAT[f]);
            }
            if (gate) { set(col, G, B_POLISHED_CONCRETE); for (int y = G + 1; y <= G + 4; y++) set(col, y, AIR); }   // 높은 단 밑 통로 (위는 받침 그대로)
            return;
        }
        // 트랙 + 잔디 경기장
        if (e > fe - 0.07) { set(col, G, RED_SAND()); if (Math.abs(e - (fe - 0.035)) < 0.004) set(col, G, LINE_W); return; }
        set(col, G, GRASS);
        double px = Math.abs(dx), pz = Math.abs(dz), fx = rx * (fe - 0.12), fz = rz * (fe - 0.12);
        boolean line = (Math.abs(px - fx) < 0.6 && pz <= fz) || (Math.abs(pz - fz) < 0.6 && px <= fx) || (px < 0.6 && pz <= fz) || Math.abs(Math.hypot(dx, dz) - Math.min(fx, fz) * 0.3) < 0.6;
        if (line) set(col, G, CONC_W);
        if (pz < 2.5 && Math.abs(px - fx) < 0.6) { set(col, G + 1, IRON_BARS); set(col, G + 2, IRON_BARS); set(col, G + 3, IRON_BARS); }    // 골대 기둥
    }
    static short RED_SAND() { return RED_TC; }
}

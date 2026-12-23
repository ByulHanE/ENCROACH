package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 브랜드 전용 공장 (요구 #185 — 참고 tools/reference/factory 01~20, 문서 tools/factory/공장_프롬프트.md).
 * 분야(Brands.SECTOR) 6가지가 외관 · 크기 · 내부 라인 · 야외 설비가 완전히 다르고, 같은 분야 회사 셋은 변형(v 0..2)으로
 * 외벽 · 띠 색 · 지붕 · 좌우 반전 · 설비 색이 다름. 부지 [x0, x1)×[z0, z1), 정면(정문) = z0 쪽(북). 가상 지면 G 기준(나중에 dy 만큼 올림).
 *  자동차 조립: 넓은 평지붕 홀 · 앞 완성차 주차장 · 동쪽 트럭 하역장 / 안: 차체 용접 셀(지그 + 로봇 둘 + 펜스) · 도장 부스(행거 차) · 최종 조립(행거 라인 두 줄 · 작업대 · AGV)
 *  제강: 높은 박공 창고(골함석) · 뒤 고철 · 굴뚝 / 안: 천장 크레인 주행로 + 다리 · 롤러 컨베이어(H빔) 줄 · 코일 · 전기로(쇳물) · 래들
 *  화학 · 정유: 야외 플랜트 — 관리동 · 증류탑(발판) · 배관 랙 · 탱크 단지(방유벽) · 플레어 / v0 은 플라스틱 압출 공장동 추가
 *  식품 · 음료: 흰 평지붕 · 초록 에폭시 바닥 / 안: 높은 병 컨베이어 줄 · 캣워크 · 믹싱 탱크 · 포장 구역 · 냉동 창고 / 밖: 스테인리스 사일로 · 트럭
 *  전자: 유리 커튼월 · 지붕 태양광 / 안: 유리 클린룸(SMT 라인 둘) · 흰 로봇 셀 · 관제실 · 자동 창고(AGV)
 *  제약: 베이지 프리캐스트 · 평면도식 방 나눔(참고 03) — 복도, 제조소(믹싱 탱크 · 타정기), 포장실(블리스터), 원부자재 · 완제품 창고, 탈의실 · 품질관리실
 */
public final class FactoryGen {
    private FactoryGen() {}
    static final int G = CityPlan.GROUND, MIN = CityPlan.MIN_Y;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    /** 같은 분야 안 회사 순번 (0..2) */
    public static int variant(int owner) {
        int s = Brands.SECTOR[owner], v = 0;
        for (int m : Brands.MAKERS) { if (m == owner) break; if (Brands.SECTOR[m] == s) v++; }
        return v;
    }

    static final class C {
        int x, z, x0, z0, x1, z1, W, D, lx, lz, owner, sector, v; boolean mir, intact; short[] col;
        /** 건물 안 좌표 (shell 이 정함) */
        int a0, b0, a1, b1, ix, iz, IW, ID, roofY;
        int wx(int l) { return mir ? x1 - 1 - l : x0 + l; }
    }

    public static void column(int x, int z, int owner, int x0, int z0, int x1, int z1, short[] col) {
        C c = new C();
        c.x = x; c.z = z; c.x0 = x0; c.z0 = z0; c.x1 = x1; c.z1 = z1; c.W = x1 - x0; c.D = z1 - z0; c.col = col;
        c.owner = owner; c.sector = Brands.SECTOR[owner]; c.v = variant(owner); c.mir = c.v == 1;
        c.lx = c.mir ? x1 - 1 - x : x - x0; c.lz = z - z0;
        c.intact = Facility.ok(x0, z0);
        set(col, G, CONC_G);
        if (x < x0 || x >= x1 || z < z0 || z >= z1) { margin(c); return; }
        if (site(c)) return;
        switch (c.sector) {
            case 0 -> auto(c);
            case 1 -> steel(c);
            case 2 -> chem(c);
            case 3 -> food(c);
            case 4 -> elec(c);
            default -> pharma(c);
        }
    }

    // ================================================================ 공통: 담장 · 정문 · 초소 · 기념석 · 진입로
    static boolean site(C c) {
        int lx = c.lx, lz = c.lz, W = c.W, D = c.D, mid = W / 2;
        int edge = Math.min(Math.min(lx, W - 1 - lx), Math.min(lz, D - 1 - lz));
        if (edge == 0) {
            boolean gate = lz == 0 && Math.abs(lx - mid) <= 4 || lz == D - 1 && Math.abs(lx - mid) <= 3;
            if (!gate) { set(c.col, G + 1, CHAIN_LINK); set(c.col, G + 2, CHAIN_LINK); set(c.col, G + 3, BARBED); }
            else set(c.col, G, ASPHALT);
            return true;
        }
        if (lz == 1 && lx >= mid - 12 && lx <= mid - 7) { obj(c, Obj.MONUMENT[c.owner], 0, mid - 12, 1, G + 1); return true; }   // 회사 기념석
        if (lz >= 2 && lz <= 3 && lx >= mid + 6 && lx <= mid + 7) { obj(c, Obj.GUARD_BOOTH, 0, mid + 6, 2, G + 1); return true; }   // 경비 초소
        return false;
    }
    /** 담장 밖 여백 3칸: 잔디 띠 · 정문 앞 진입로 · 산업단지 안내판 (블록마다 하나) */
    static void margin(C c) {
        int mid = c.W / 2;
        if (c.lz < 0 && Math.abs(c.lx - mid) <= 4) { set(c.col, G, c.lx == mid ? LINE_Y : ASPHALT); return; }
        set(c.col, G, GRASS);
        if (c.lz == -2 && c.lx >= mid - 12 && c.lx <= mid - 8) obj(c, Obj.PARK_SIGN, 0, mid - 12, -2, G + 1);
        else if (c.lz == -2 && Math.floorMod(c.lx, 9) == 0 && Math.abs(c.lx - mid) > 14) set(c.col, G + 1, LEAVES);
    }
    /** 정문 진입로 (lz < 끝) : 아스팔트 + 가운데 노란 줄 */
    static boolean lane(C c, int toZ) {
        if (c.lz < toZ && Math.abs(c.lx - c.W / 2) <= 3) { set(c.col, G, c.lx == c.W / 2 ? LINE_Y : ASPHALT); return true; }
        return false;
    }

    /** 부지 좌표(왼쪽 아래 모서리 la, lb)에 오브젝트 — 반전 · 방향 맞춤 */
    static void obj(C c, Obj.Kind k, int f, int la, int lb, int y) {
        int fw = f % 2 == 0 ? k.w() : k.d(), fd = f % 2 == 0 ? k.d() : k.w();
        int wa = c.mir ? c.x1 - 1 - (la + fw - 1) : c.x0 + la, wb = c.z0 + lb;
        int ff = c.mir ? (f == 1 ? 3 : f == 3 ? 1 : f) : f;
        Obj.putFit(c.col, MIN, k, ff, wa, wb, wa + fw - 1, wb + fd - 1, y, c.x, c.z);
    }
    /** 건물 안 좌표로 오브젝트 */
    static void io(C c, Obj.Kind k, int f, int ia, int ib, int y) { obj(c, k, f, c.a0 + ia, c.b0 + ib, y); }
    static boolean inI(C c, int ia, int ib, int ja, int jb) { return c.ix >= ia && c.ix <= ja && c.iz >= ib && c.iz <= jb; }

    // ================================================================ 건물 껍데기
    static final int FLAT = 0, SAW = 1, GABLE = 2, ARCH = 3;
    /** 0 = 밖, 1 = 벽(다 그림), 2 = 안 (바닥 · 공기 · 천장 등까지, 설비는 부른 쪽에서) */
    static int shell(C c, int a0, int b0, int a1, int b1, int H, short wall, short accent, int roof, short floor, boolean band) {
        int lx = c.lx, lz = c.lz;
        if (lx < a0 || lx >= a1 || lz < b0 || lz >= b1) return 0;
        c.a0 = a0; c.b0 = b0; c.a1 = a1; c.b1 = b1; c.ix = lx - a0; c.iz = lz - b0; c.IW = a1 - a0; c.ID = b1 - b0;
        boolean isWall = lx == a0 || lx == a1 - 1 || lz == b0 || lz == b1 - 1;
        int cx = (a0 + a1 - 1) / 2, hw = (a1 - a0) / 2;
        int top = switch (roof) {
            case SAW -> G + H + Math.min(Math.floorMod(lz - b0, 8), 6) * 4 / 6;
            case GABLE -> G + H + (hw - Math.abs(lx - cx)) * 11 / Math.max(1, hw);
            case ARCH -> G + H + (int) Math.round(Math.sqrt(Math.max(0, 1 - Math.pow((lx - cx) / (double) hw, 2))) * hw * 0.4);
            default -> G + H;
        };
        c.roofY = top;
        set(c.col, G, floor);
        for (int y = G + 1; y < top; y++) {
            short b = AIR;
            if (isWall) {
                b = wall;
                int bandLo = G + Math.max(3, H * 5 / 10), bandHi = bandLo + 1 + H / 6;
                if (band && y >= bandLo && y <= bandHi && Math.floorMod(lx + lz, 5) != 0)
                    b = Noise.rnd(lx + c.x0, y, lz + c.z0, 1851) > Facility.brk(0.25, c.intact) ? GLASS_GR : AIR;
                if (y == G + H - 1 && accent != AIR) b = accent;
                if (y >= G + H) b = wall;                                                   // 박공 · 아치 끝벽
            }
            set(c.col, y, b);
        }
        // 지붕
        boolean hole = !c.intact && Noise.value3((lx + c.x0) / 5.0, 7, (lz + c.z0) / 5.0) > 0.8;
        if (roof == SAW && Math.floorMod(lz - b0, 8) == 7) { for (int y = G + H; y <= G + H + 4; y++) set(c.col, y, isWall ? wall : GLASS); set(c.col, top, isWall ? wall : GLASS); }
        else set(c.col, top, hole && !isWall ? AIR : roof == FLAT ? B_ROOF_MEMBRANE : wall);
        if (roof == FLAT && isWall) set(c.col, top + 1, wall);                                // 난간벽
        if (roof == FLAT && !isWall && Math.floorMod(lz - b0, 10) == 5 && Math.abs(lx - cx) < hw - 3) set(c.col, top, GLASS);   // 채광 띠
        if (roof == FLAT && !isWall && Math.floorMod(lx - a0 + c.owner, 17) >= 5 && Math.floorMod(lx - a0 + c.owner, 17) <= 7
                && Math.floorMod(lz - b0, 20) >= 12 && Math.floorMod(lz - b0, 20) <= 14 && lx > a0 + 3 && lx < a1 - 4 && lz < b1 - 4) {   // 지붕 공조기 (실외기)
            set(c.col, top + 1, CONC_LG); set(c.col, top + 2, Math.floorMod(lx + lz, 2) == 0 ? IRON_TRAPDOOR : CONC_LG);
        }
        if (isWall) return 1;
        if (Math.floorMod(c.ix, 6) == 3 && Math.floorMod(c.iz, 6) == 3) set(c.col, top - 1, Noise.rnd(c.x, 1, c.z, 1852) < (c.intact ? 0.75 : 0.3) ? CEIL_LIT[0] : CEIL[0]);
        return 2;
    }
    /** 벽에 문 내기 (shell 이 벽을 그린 뒤): 높이 h */
    static void door(C c, int h) { for (int y = G + 1; y <= G + h; y++) set(c.col, y, AIR); }
    /** 원기둥 (탱크 · 사일로 · 굴뚝 · 증류탑): 안쪽까지 채움, 맨 위 slab. 띠 stripe 가 있으면 4칸마다 */
    static boolean cyl(C c, double cx, double cz, double r, int y0, int y1, short body, short stripe, short cap) {
        double d = Math.hypot(c.lx + 0.5 - cx, c.lz + 0.5 - cz);
        if (d > r) return false;
        for (int y = y0; y <= y1; y++) set(c.col, y, stripe != AIR && (y - y0) % 6 == 5 ? stripe : body);
        if (cap != AIR) set(c.col, y1 + 1, cap);
        if (d > r - 1.2 && (y1 - y0) > 10 && Math.floorMod(c.lx + c.lz, 7) == 0) set(c.col, y1 + 2, IRON_BARS);   // 꼭대기 난간
        return true;
    }

    // ================================================================ 자동차 조립 공장
    static void auto(C c) {
        short wall = c.v == 0 ? B_METAL_PANEL_SILVER : c.v == 1 ? B_PRECAST_LIGHT : B_METAL_PANEL_DARK;
        short acc = c.v == 0 ? CONC_BLUE : c.v == 1 ? CONC_RED : LINE_Y;
        Obj.Kind robot = c.v == 2 ? Obj.ROBOT_ARM_YELLOW : Obj.ROBOT_ARM_ORANGE;
        int W = c.W, D = c.D, a0 = 3, a1 = W - 13, b0 = 15, b1 = D - 3;
        if (lane(c, b0)) return;
        int s = shell(c, a0, b0, a1, b1, 13, wall, acc, FLAT, B_POLISHED_CONCRETE, true);
        if (s == 1) {
            if (c.lz == b0 && Math.abs(c.lx - W / 2) <= 3) door(c, 5);                          // 정면 큰 문
            if (c.lx == a1 - 1 && Math.floorMod(c.lz - b0 - 6, 8) <= 2 && c.lz < b1 - 4) door(c, 4);   // 동쪽 하역문
            if (c.lz == b0 - 0 && c.lx >= W / 2 - 3 && c.lx <= W / 2 + 3) obj(c, Obj.EMBLEM_L[c.owner], 0, W / 2 - 3, b0 - 1, G + 7);
            return;
        }
        if (c.lz == b0 - 1 && c.lx >= W / 2 - 3 && c.lx <= W / 2 + 3) { obj(c, Obj.EMBLEM_L[c.owner], 0, W / 2 - 3, b0 - 1, G + 8); return; }
        if (s == 0) {
            if (c.lx >= a1 + 1 && c.lz > b0 + 4 && c.lz < b1 - 4) {                               // 동쪽 하역장: 박스 트럭 (문을 봄)
                set(c.col, G, ASPHALT);
                int k = Math.floorMod(c.lz - b0 - 6, 8);
                if (k <= 1 && c.lx >= a1 + 2 && c.lx <= a1 + 6) obj(c, Obj.BOX_TRUCK, 3, a1 + 2, c.lz - k, G + 1);
                else if (k == 4) set(c.col, G, LINE_W);
                return;
            }
            if (c.lz >= 3 && c.lz < b0 - 2 && c.lx >= a0 && c.lx < a1) {                          // 앞 완성차 주차장
                set(c.col, G, ASPHALT);
                int q = Math.floorMod(c.lx - a0, 4);
                if (q == 3) set(c.col, G, LINE_W);
                else if (c.lz >= 5 && c.lz <= 10 && q <= 2 && Noise.rnd(c.lx / 4, 3, c.z0, 1853) < 0.7) obj(c, Obj.SEDAN, 0, a0 + (c.lx - a0) / 4 * 4, 5, G + 1);
            }
            return;
        }
        int IW = c.IW, ID = c.ID, ix = c.ix, iz = c.iz;
        int body1 = IW * 38 / 100, paint0 = body1 + 3, paint1 = IW * 56 / 100, fin0 = paint1 + 3;
        if (iz <= 3) { if (iz == 2 || ix == body1 + 1 || ix == paint1 + 1) set(c.col, G, LINE_Y); if (iz == 1 && Math.floorMod(ix, 14) == 7) io(c, Obj.AGV_CART, 1, ix, iz, G + 1); return; }   // 앞 통로
        if (ix == body1 + 1 || ix == paint1 + 1) { set(c.col, G, LINE_Y); if (Math.floorMod(iz, 12) == 0) for (int y = G + 1; y < c.roofY; y++) set(c.col, y, CRF_GIRDER_V); return; }
        // 차체 용접 셀 (지그 + 로봇 둘 + 펜스 둘레)
        if (ix >= 1 && ix <= body1 && iz >= 5 && iz < ID - 2) {
            int cell = (iz - 5) / 11, s0 = 5 + cell * 11, k = iz - s0, cx = (1 + body1) / 2;
            if (s0 + 10 > ID - 2) return;
            int fx0 = cx - 5, fx1 = cx + 4;
            if (k == 0 || k == 9) { if (ix >= fx0 && ix <= fx1 && !(k == 0 && (ix == cx || ix == cx - 1))) io(c, Obj.SAFETY_FENCE, 0, ix, iz, G + 1); return; }
            if (k > 0 && k < 9 && (ix == fx0 || ix == fx1)) { io(c, Obj.SAFETY_FENCE, 1, ix, iz, G + 1); return; }
            if (k >= 3 && k <= 6 && ix >= cx - 1 && ix <= cx) { io(c, Obj.CAR_BODY_JIG, 0, cx - 1, s0 + 3, G + 1); return; }
            if (k == 4 && ix == cx - 3) { io(c, robot, 1, ix, iz, G + 1); return; }
            if (k == 5 && ix == cx + 2) { io(c, robot, 3, ix, iz, G + 1); return; }
            if (k == 2 && ix == cx + 2) { io(c, robot, 2, ix, iz, G + 1); return; }
            if (k == 10 && ix == fx1) io(c, Obj.HMI_PANEL, 0, ix, iz, G + 1);
            return;
        }
        // 도장 부스 (흰 벽 · 유리창 · 안에 행거 차 줄)
        if (ix >= paint0 - 1 && ix <= paint1 && iz >= 5 && iz < ID - 2) {
            boolean bw = ix == paint0 - 1 || ix == paint1 || iz == 5 || iz == ID - 3;
            if (bw) {
                for (int y = G + 1; y <= G + 8; y++) set(c.col, y, y >= G + 3 && y <= G + 5 && Math.floorMod(iz + ix, 4) != 0 ? GLASS : B_PRECAST_LIGHT);
                if (iz == 5 && ix == (paint0 + paint1) / 2) door(c, 3);
                return;
            }
            set(c.col, G + 9, B_PRECAST_LIGHT);                                                   // 부스 천장
            int cx = (paint0 + paint1) / 2;
            if (ix >= cx - 1 && ix <= cx && iz >= 7 && iz < ID - 4) {
                int k = Math.floorMod(iz - 7, 5);
                if (k <= 3 && iz - k + 3 < ID - 3) io(c, HANGER[Math.floorMod((iz - 7) / 5 + c.v, 4)], 0, cx - 1, iz - k, G + 1);
            }
            return;
        }
        // 최종 조립: 행거 라인 두 줄 + 바닥 슬랫 + 양옆 작업대 · 부품 랙 · 제어 패널
        if (ix >= fin0 && ix <= IW - 2 && iz >= 5 && iz < ID - 2) {
            int span = IW - 2 - fin0, l1 = fin0 + span / 4, l2 = fin0 + span * 3 / 4;
            for (int L : new int[]{l1, l2}) {
                if (ix >= L - 1 && ix <= L) {
                    set(c.col, G, CONC_BLACK);
                    int k = Math.floorMod(iz - 6, 5);
                    if (iz >= 6 && k <= 3 && iz - k + 3 < ID - 2) io(c, HANGER[Math.floorMod((iz - 6) / 5 + L, 4)], 0, L - 1, iz - k, G + 1);
                    return;
                }
                if (ix == L - 3 || ix == L + 2) {                                                  // 줄 옆 작업대 (2칸 z) · 제어 패널
                    int k = Math.floorMod(iz - 6, 8);
                    if (k <= 1 && iz - k + 1 < ID - 2) io(c, Obj.ALU_WORKBENCH, ix < L ? 1 : 3, ix, iz - k, G + 1);
                    else if (k == 4) io(c, Obj.HMI_PANEL, ix < L ? 1 : 3, ix, iz, G + 1);
                    return;
                }
                if (ix == L - 5 || ix == L + 4) { set(c.col, G, LINE_Y); if (Math.floorMod(iz, 9) == 4) io(c, Obj.AGV_CART, 0, ix, iz, G + 1); return; }
            }
            if (ix == IW - 2 && Math.floorMod(iz, 3) != 0) { set(c.col, G + 1, PALLET_BOXES[0]); if (Math.floorMod(iz, 2) == 0) set(c.col, G + 2, PALLET_BOXES[0]); }
        }
    }
    static final Obj.Kind[] HANGER = {Obj.CAR_HANGER_WHITE, Obj.CAR_HANGER_SILVER, Obj.CAR_HANGER_NAVY, Obj.CAR_HANGER_RED};

    // ================================================================ 제강 공장
    static void steel(C c) {
        short wall = c.v == 2 ? BRICKS : c.v == 1 ? B_CMU_BLOCK : B_CORRUGATED_STEEL;
        int W = c.W, D = c.D, a0 = 3, a1 = W - 3, b0 = 11, b1 = D - 15;
        if (lane(c, b0)) return;
        // 뒤 마당: 굴뚝 둘 · 고철 더미 · 석탄
        if (c.lz >= b1) {
            set(c.col, G, CONC_G);
            if (cyl(c, W * 0.28, b1 + 7, 2.2, G + 1, G + 38, BRICKS, c.v == 0 ? CONC_RED : CONC_W, AIR)) return;
            if (cyl(c, W * 0.42, b1 + 8, 1.8, G + 1, G + 32, BRICKS, c.v == 0 ? CONC_RED : CONC_W, AIR)) return;
            double n = Noise.value3((c.lx + c.x0) / 4.0, 3, (c.lz + c.z0) / 4.0);
            int hgt = (int) ((n - 0.45) * 10);
            boolean coal = c.lx > W * 0.62;
            for (int y = G + 1; y <= G + hgt && c.lz < D - 3; y++) set(c.col, y, coal ? COAL_PILE : RUST_PILE);
            return;
        }
        int s = shell(c, a0, b0, a1, b1, 20, wall, LINE_Y, GABLE, CONC_G, c.v != 2);
        if (s == 1) {
            if (c.lz == b0 && Math.abs(c.lx - W / 2) <= 4) door(c, 8);
            if (c.lz == b1 - 1 && Math.abs(c.lx - W * 3 / 4) <= 2) door(c, 6);
            return;
        }
        if (c.lz == b0 - 1 && c.lx >= W / 2 + 6 && c.lx <= W / 2 + 12) { obj(c, Obj.EMBLEM_L[c.owner], 0, W / 2 + 6, b0 - 1, G + 10); return; }
        if (s == 0) { if (c.lz >= 3 && c.lz < b0 - 1 && c.lx < W / 2 - 6) { if (Math.floorMod(c.lx, 3) != 0) { set(c.col, G + 1, IRON_BLOCK); if (Math.floorMod(c.lx + c.lz, 2) == 0) set(c.col, G + 2, IRON_BLOCK); } } return; }
        int IW = c.IW, ID = c.ID, ix = c.ix, iz = c.iz, top = G + 15;
        // 크레인 주행로 (양 벽 노란 기둥 + 보) · 크레인 다리 두 개
        if (ix == 1 || ix == IW - 2) { if (Math.floorMod(iz, 8) == 0) for (int y = G + 1; y < top; y++) set(c.col, y, LINE_Y); set(c.col, top, LINE_Y); return; }
        int br1 = ID / 3, br2 = ID * 2 / 3;
        if (iz == br1 || iz == br2) { set(c.col, top + 1, LINE_Y); if (Math.abs(ix - IW / 2 + (iz == br2 ? 6 : -4)) <= 1) { set(c.col, top, IRON_BLOCK); for (int y = G + 9; y < top; y++) set(c.col, y, CHAIN); set(c.col, G + 8, ANVIL[0]); } }
        // 전기로 (뒤쪽 가운데): 벽돌 둘레 · 쇳물 · 전극 셋 + 래들
        double fx = IW / 2.0, fz = ID * 0.82;
        double d = Math.hypot(ix + 0.5 - fx, iz + 0.5 - fz);
        if (d <= 5) {
            if (d > 3.8) { for (int y = G + 1; y <= G + 5; y++) set(c.col, y, BRICKS); }
            else { set(c.col, G + 1, BRICKS); set(c.col, G + 2, MAGMA_B); set(c.col, G + 3, MAGMA_B); set(c.col, G + 6, CONC_BLACK); }
            if (d < 2.4 && Math.floorMod(ix + iz * 2, 3) == 0) for (int y = G + 6; y <= G + 13; y++) set(c.col, y, CONC_BLACK);
            return;
        }
        if (Math.hypot(ix + 0.5 - (fx + 9), iz + 0.5 - fz) <= 2.2) { set(c.col, G + 1, CONC_BLACK); set(c.col, G + 2, CONC_BLACK); set(c.col, G + 3, MAGMA_B); return; }
        // 롤러 컨베이어 줄 (z) 둘 + 제어 패널 + 코일 · H빔 더미
        int r1 = IW / 4, r2 = IW * 3 / 4;
        if (iz > ID * 66 / 100 && iz < ID - 3 && (ix > 3 && ix < IW * 30 / 100 || ix > IW * 70 / 100 && ix < IW - 4)) {   // 뒤쪽: 슬래브 · 빌릿 더미 + 지게차 통로
            int q = Math.floorMod(ix, 7), r = Math.floorMod(iz, 6);
            if (q < 5 && r < 4) { set(c.col, G + 1, r < 2 ? IRON_BLOCK : CONC_BLACK); if (q < 3 && r < 2) set(c.col, G + 2, IRON_BLOCK); }
            return;
        }
        if (iz >= 3 && iz <= ID * 62 / 100) {
            for (int L : new int[]{r1, r2}) {
                if (ix == L) { io(c, (iz + L) % 3 == 0 ? Obj.ROLLER_CONVEYOR_BEAM : Obj.ROLLER_CONVEYOR, 0, ix, iz, G + 1); return; }
                if (ix == L + 2 && Math.floorMod(iz, 10) == 5) { io(c, Obj.HMI_PANEL, 3, ix, iz, G + 1); return; }
                if (ix == L - 1 || ix == L + 1) { set(c.col, G, LINE_Y); return; }
            }
            if ((ix >= 3 && ix < r1 - 2 || ix > r2 + 3 && ix < IW - 3) && Math.floorMod(iz, 7) < 3 && Math.floorMod(ix, 4) != 0) { io(c, Obj.STEEL_COIL, 0, ix, iz, G + 1); return; }
            if (ix > r1 + 3 && ix < r2 - 3 && Math.floorMod(iz, 6) < 4 && Math.floorMod(ix, 4) != 0) { set(c.col, G + 1, IRON_BLOCK); if (Math.floorMod(iz, 6) < 2) set(c.col, G + 2, IRON_BLOCK); }
        }
    }

    // ================================================================ 화학 · 정유 플랜트 (야외)
    static void chem(C c) {
        int W = c.W, D = c.D;
        short tank = c.v == 2 ? IRON_BLOCK : CONC_W, band = c.v == 0 ? CONC_BLUE : c.v == 1 ? CONC_RED : CONC_ORANGE;
        if (lane(c, 8)) return;
        set(c.col, G, (Math.floorMod(c.lx, 16) == 8 || Math.floorMod(c.lz, 16) == 8) ? ASPHALT : CONC_G);
        // 관리동 (정문 왼쪽)
        int s = shell(c, 3, 3, Math.min(22, W / 2 - 6), 14, 8, B_PRECAST_LIGHT, band, FLAT, B_VINYL_TILE, true);
        if (s == 1) { if (c.lz == 13 && c.lx == 8) door(c, 2); return; }
        if (s == 2) { if (c.iz == 2 && c.ix >= 2 && c.ix < c.IW - 2 && Math.floorMod(c.ix, 3) != 0) io(c, Obj.HMI_PANEL, 2, c.ix, c.iz, G + 1); if (c.iz == 5 && (c.ix == 3 || c.ix == 4)) io(c, Obj.OBSERVATION_DESK, 0, 3, 5, G + 1); return; }
        if (c.lz == 14 && c.lx >= 5 && c.lx <= 11) { obj(c, Obj.EMBLEM_L[c.owner], 0, 5, 14, G + 2); return; }
        // v0: 플라스틱 압출 공장동 (정문 오른쪽)
        int pz1 = D * 52 / 100;
        if (c.v == 0) {
            int t = shell(c, W / 2 + 4, 10, W - 3, pz1, 10, B_CMU_BLOCK, band, SAW, CONC_G, true);
            if (t == 1) { if (c.lz == 10 && c.lx == W * 3 / 4) door(c, 4); return; }
            if (t == 2) {
                int ix = c.ix, iz = c.iz;
                if (Math.floorMod(ix - 2, 5) == 0 && ix < c.IW - 2 && iz >= 2 && iz < c.ID - 2) {
                    if (iz <= 3) io(c, Obj.EXTRUDER, 0, ix, 2, G + 1);
                    else if (iz < c.ID - 4) io(c, Obj.COOLING_BATH, 0, ix, iz, G + 1);
                    else if (iz == c.ID - 4) io(c, Obj.HAUL_OFF, 0, ix, iz, G + 1);
                    return;
                }
                if (Math.floorMod(ix - 2, 5) == 2 && iz == 3) io(c, Obj.HMI_PANEL, 0, ix, iz, G + 1);
                if (Math.floorMod(ix - 2, 5) == 3 && iz > 5 && iz < c.ID - 3 && Math.floorMod(iz, 4) == 0) set(c.col, G + 1, PALLET_BOXES[0]);
                return;
            }
        }
        // 공정 구역: 증류탑 (원기둥 + 발판) + 배관 랙
        if (c.lz >= 17 && c.lz < pz1 && (c.v != 0 || c.lx < W / 2 + 2)) {
            int n = c.v == 1 ? 4 : 3;
            for (int i = 0; i < n; i++) {
                double tx = (c.v == 0 ? W * 0.12 : W * 0.15) + i * (c.v == 0 ? W * 0.11 : W * 0.2), tz = 17 + (pz1 - 17) * 0.5;
                double r = 2.2 + (i % 2) * 0.8;
                int h = 26 + (i * 7) % 14;
                if (cyl(c, tx, tz, r, G + 1, G + h, tank, band, SMOOTH_STONE_B)) return;
                double d = Math.hypot(c.lx + 0.5 - tx, c.lz + 0.5 - tz);
                if (d <= r + 1.2) { for (int y = G + 8; y <= G + h; y += 8) set(c.col, y, IRON_TRAPDOOR); if (Math.floorMod(c.lx + c.lz, 3) == 0) for (int y = G + 9; y <= G + h; y += 8) set(c.col, y, IRON_BARS); return; }
            }
            if (c.lz == pz1 - 2) { obj(c, Obj.PIPE_RACK, 0, c.lx, c.lz, G + 1); return; }
            if (c.lz == 17 && c.lx > 4 && c.lx < W - 4) { obj(c, Obj.PIPE_RACK, 0, c.lx, c.lz, G + 1); return; }
            return;
        }
        // 탱크 단지 (방유벽 안) + 플레어
        int f0 = pz1 + 3;
        if (c.lz >= f0 && c.lz < D - 2) {
            if (c.lx == W - 5 && c.lz == D - 6) { for (int y = G + 1; y <= G + 44; y++) set(c.col, y, IRON_BLOCK); set(c.col, G + 45, FLARE); return; }
            boolean bund = c.lz == f0 || c.lz == D - 3 || c.lx == 3 || c.lx == W - 8;
            if (bund && c.lx >= 3 && c.lx <= W - 8) { set(c.col, G + 1, CONC_LG); return; }
            int rr = Math.max(5, Math.min(8, (D - f0 - 6) / 2 - 1));
            int cols = Math.max(1, (W - 14) / (2 * rr + 4));
            for (int i = 0; i < cols; i++) for (int j = 0; j < 2; j++) {
                double tx = 6 + rr + i * (2 * rr + 4), tz = f0 + 2 + rr + j * (2 * rr + 2);
                if (tz + rr > D - 4) continue;
                if (cyl(c, tx, tz, rr, G + 1, G + 8 + (i + j) % 3 * 2, tank, band, SMOOTH_STONE_B)) return;
            }
            if (c.lz == f0 + 1 && c.lx > 4 && c.lx < W - 9) obj(c, Obj.PIPE_RACK, 0, c.lx, c.lz, G + 1);
        }
    }

    // ================================================================ 식품 · 음료 공장
    static void food(C c) {
        short wall = c.v == 1 ? B_PRECAST_LIGHT : c.v == 2 ? B_METAL_PANEL_SILVER : B_BRICK_PAINTED;
        short acc = c.v == 0 ? CONC_RED : c.v == 1 ? CONC_GREEN : CONC_ORANGE;
        int W = c.W, D = c.D, a0 = 3, a1 = W - 14, b0 = 12, b1 = D - 3;
        if (lane(c, b0)) return;
        int s = shell(c, a0, b0, a1, b1, 11, wall, acc, FLAT, EPOXY_GREEN, true);
        if (s == 1) {
            if (c.lz == b0 && Math.abs(c.lx - W / 2) <= 2) door(c, 4);
            if (c.lx == a1 - 1 && Math.floorMod(c.lz - b0 - 4, 8) <= 2 && c.lz > b0 + 2 && c.lz < b1 - 12) door(c, 4);
            return;
        }
        if (c.lz == b0 - 1 && c.lx >= W / 2 + 4 && c.lx <= W / 2 + 10) { obj(c, Obj.EMBLEM_L[c.owner], 0, W / 2 + 4, b0 - 1, G + 7); return; }
        if (s == 0) {
            if (c.lx > a1) {                                                                        // 동쪽: 사일로 셋 + 트럭
                if (cyl(c, a1 + 7, b1 - 6, 2.6, G + 1, G + 18, IRON_BLOCK, AIR, SMOOTH_STONE_B)) return;
                if (cyl(c, a1 + 7, b1 - 13, 2.6, G + 1, G + 18, IRON_BLOCK, AIR, SMOOTH_STONE_B)) return;
                if (cyl(c, a1 + 7, b1 - 20, 2.6, G + 1, G + 16, IRON_BLOCK, AIR, SMOOTH_STONE_B)) return;
                set(c.col, G, ASPHALT);
                int k = Math.floorMod(c.lz - b0 - 4, 8);
                if (c.lz > b0 + 2 && c.lz < b1 - 24 && k <= 1 && c.lx >= a1 + 2 && c.lx <= a1 + 6) obj(c, Obj.BOX_TRUCK, 3, a1 + 2, c.lz - k, G + 1);
            }
            return;
        }
        int IW = c.IW, ID = c.ID, ix = c.ix, iz = c.iz;
        // 냉동 창고 (뒤 왼쪽 모서리)
        int cw = Math.min(26, IW / 4), cd = Math.min(22, ID * 26 / 100);
        if (ix <= cw && iz >= ID - cd - 1) {
            if (ix == cw || iz == ID - cd - 1) { for (int y = G + 1; y <= G + 7; y++) set(c.col, y, B_PRECAST_LIGHT); if (iz == ID - cd - 1 && ix == cw / 2) door(c, 3); return; }
            set(c.col, G, BLUE_ICE); set(c.col, G + 8, B_PRECAST_LIGHT);
            if (Math.floorMod(ix, 4) == 0 && ix + 1 < cw && iz < ID - 2 && iz > ID - cd + 1) io(c, Obj.PALLET_RACK, 1, ix, iz - Math.floorMod(iz - (ID - cd), 2), G + 1);
            return;
        }
        // 믹싱 탱크 (뒤 오른쪽 두 줄)
        if (iz >= ID * 72 / 100 && ix > cw + 2 && ix < IW - 2) { if (Math.floorMod(ix, 3) == 0 && Math.floorMod(iz - ID * 72 / 100, 4) <= 1 && Math.floorMod(iz - ID * 72 / 100, 4) == 0) io(c, Obj.MIXING_TANK, 0, ix, iz, G + 1); return; }
        // 병 컨베이어 줄 (x 방향): 높은 것 둘 + 바닥 하나, 12칸마다 통로
        int[] lines = {ID * 28 / 100, ID * 42 / 100, ID * 56 / 100};
        for (int k = 0; k < 3; k++) {
            if (iz == lines[k] && ix >= 2 && ix < IW - 2) {
                if (Math.floorMod(ix, 12) == 6) { set(c.col, G, LINE_Y); return; }
                io(c, k == 2 ? Obj.BOTTLE_CONVEYOR : Obj.BOTTLE_CONVEYOR_HIGH, 0, ix, iz, G + 1);
                return;
            }
        }
        // 캣워크 (두 높은 줄 사이, G+4) + 기둥 · 난간
        int cwz = (lines[0] + lines[1]) / 2;
        if (iz == cwz && ix >= 2 && ix < IW - 2) {
            set(c.col, G + 4, IRON_TRAPDOOR);
            if (Math.floorMod(ix, 8) == 2) for (int y = G + 1; y <= G + 3; y++) set(c.col, y, CRF_GIRDER_V);
            return;
        }
        if ((iz == cwz - 1 || iz == cwz + 1) && ix >= 2 && ix < IW - 2) { set(c.col, G + 5, IRON_BARS); if (iz == cwz + 1 && ix == 2) for (int y = G + 1; y <= G + 4; y++) set(c.col, y, IRON_BARS); return; }
        // 포장 구역 (앞쪽): 팔레트 짐 · 빈 팔레트 · AGV · 지게차
        if (iz >= 2 && iz < lines[0] - 2) {
            if (ix >= 2 && ix < IW - 3 && Math.floorMod(iz, 4) == 2 && Math.floorMod(ix, 5) <= 2) { set(c.col, G + 1, PALLET_BOXES[0]); return; }
            if (iz == lines[0] - 3 && Math.floorMod(ix, 10) == 4) { io(c, Obj.AGV_CART, 1, ix, iz, G + 1); return; }
            if (iz >= 3 && iz <= 4 && ix >= IW - 7 && ix <= IW - 5) { io(c, Obj.FORKLIFT, 3, IW - 7, 3, G + 1); return; }
        }
        if (iz == lines[2] + 2 && Math.floorMod(ix, 9) == 4) io(c, Obj.HMI_PANEL, 2, ix, iz, G + 1);
    }

    // ================================================================ 전자 (스마트 팩토리)
    static void elec(C c) {
        short wall = c.v == 1 ? B_METAL_PANEL_SILVER : c.v == 2 ? CONC_W : B_METAL_PANEL_DARK;
        short acc = c.v == 2 ? CONC_BLUE : CONC_CYAN;
        int W = c.W, D = c.D, a0 = 4, a1 = W - 4, b0 = 14, b1 = D - 4;
        if (lane(c, b0)) return;
        int s = shell(c, a0, b0, a1, b1, 12, wall, acc, FLAT, B_TERRAZZO, false);
        if (s == 1) {                                                                              // 유리 커튼월 (4칸마다 기둥)
            boolean mull = Math.floorMod(c.lx + c.lz, 4) == 0;
            for (int y = G + 2; y <= G + 10; y++) if (!mull && y != G + 6) set(c.col, y, Noise.rnd(c.x, y, c.z, 1854) > Facility.brk(0.2, c.intact) ? GLASS_LB : AIR);
            if (c.lz == b0 && Math.abs(c.lx - W / 2) <= 2) door(c, 3);
            if (c.lx == a1 - 1 && Math.abs(c.lz - (b1 - 8)) <= 2) door(c, 4);
            return;
        }
        if (s == 2 && Math.floorMod(c.ix, 4) == 1 && Math.floorMod(c.iz, 5) == 2 && c.ix > 2 && c.ix < c.IW - 3 && c.iz > 2 && c.iz < c.ID - 3) set(c.col, c.roofY + 1, SOLAR);   // 지붕 태양광
        if (c.lz == b0 - 1 && c.lx >= W / 2 + 4 && c.lx <= W / 2 + 10) { obj(c, Obj.EMBLEM_L[c.owner], 0, W / 2 + 4, b0 - 1, G + 9); return; }
        if (s == 0) {
            if (c.lz >= 3 && c.lz < b0 - 2 && c.lx >= a0) { set(c.col, G, ASPHALT); int q = Math.floorMod(c.lx - a0, 4); if (q == 3) set(c.col, G, LINE_W); else if (c.lz >= 5 && c.lz <= 10 && q <= 2 && Noise.rnd(c.lx / 4, 5, c.z0, 1855) < 0.45) obj(c, Obj.SEDAN, 0, a0 + (c.lx - a0) / 4 * 4, 5, G + 1); }
            return;
        }
        int IW = c.IW, ID = c.ID, ix = c.ix, iz = c.iz;
        // 관제실 (앞 오른쪽, 유리벽)
        int cr0 = IW * 62 / 100;
        if (ix >= cr0 && iz <= ID * 18 / 100) {
            if (ix == cr0 || iz == ID * 18 / 100) { for (int y = G + 1; y <= G + 5; y++) set(c.col, y, y == G + 5 ? B_METAL_PANEL_DARK : GLASS); if (ix == cr0 && iz == 3) door(c, 2); return; }
            if (iz == 1 && ix >= cr0 + 2 && ix + 2 < IW - 1 && Math.floorMod(ix - cr0 - 2, 3) == 0) { io(c, Obj.TV_WALL, 0, ix, iz, G + 1); return; }
            if (iz == 4 && ix > cr0 + 1 && ix < IW - 2 && Math.floorMod(ix, 2) == 0) { io(c, Obj.HMI_PANEL, 0, ix, iz, G + 1); return; }
            return;
        }
        // 클린룸 (유리 칸막이, 낮은 천장) + SMT 라인 둘
        int c0x = 2, c1x = IW * 58 / 100, c0z = ID * 22 / 100, c1z = ID * 76 / 100;
        if (ix >= c0x && ix <= c1x && iz >= c0z && iz <= c1z) {
            if (ix == c0x || ix == c1x || iz == c0z || iz == c1z) { for (int y = G + 1; y <= G + 6; y++) set(c.col, y, y == G + 6 ? CONC_W : GLASS); if (iz == c0z && ix == (c0x + c1x) / 2) door(c, 2); return; }
            set(c.col, G + 7, CONC_W); if (Math.floorMod(ix, 4) == 2 && Math.floorMod(iz, 4) == 2) set(c.col, G + 7, SEA_LANTERN);
            int l1 = c0x + 4, l2 = c0x + 10, l3 = c0x + 16;
            for (int L : new int[]{l1, l2, l3}) {
                if (L >= c1x - 2) continue;
                if (ix == L && iz > c0z + 2 && iz < c1z - 3) { int k = Math.floorMod(iz - c0z - 3, 2); io(c, Obj.SMT_MACHINE, 0, ix, iz - k, G + 1); return; }
                if (ix == L && iz == c0z + 2) { io(c, Obj.HMI_PANEL, 0, ix, iz, G + 1); return; }
                if (ix == L + 2) { set(c.col, G, LINE_Y); if (Math.floorMod(iz, 11) == 3) io(c, Obj.AGV_CART, 0, ix, iz, G + 1); return; }
            }
            return;
        }
        // 흰 로봇 셀 (오른쪽): 작업대 + 로봇 둘 + 펜스
        if (ix > c1x + 2 && ix < IW - 2 && iz > ID * 22 / 100 && iz < ID * 80 / 100) {
            int cx = (c1x + 3 + IW - 2) / 2, s0 = ID * 22 / 100 + 2, cell = (iz - s0) / 8, k = iz - s0 - cell * 8;
            if (iz < s0 || s0 + cell * 8 + 7 > ID * 80 / 100) return;
            if ((k == 0 || k == 6) && Math.abs(ix - cx) <= 4) { if (!(k == 0 && Math.abs(ix - cx) <= 0)) io(c, Obj.SAFETY_FENCE, 0, ix, iz, G + 1); return; }
            if (k > 0 && k < 6 && Math.abs(ix - cx) == 4) { io(c, Obj.SAFETY_FENCE, 1, ix, iz, G + 1); return; }
            if (k == 3 && (ix == cx - 1 || ix == cx)) { io(c, Obj.ALU_WORKBENCH, 0, cx - 1, iz, G + 1); return; }
            if (k == 2 && ix == cx - 2) { io(c, Obj.ROBOT_ARM_WHITE, 1, ix, iz, G + 1); return; }
            if (k == 4 && ix == cx + 2) { io(c, Obj.ROBOT_ARM_WHITE, 3, ix, iz, G + 1); return; }
            return;
        }
        // 자동 창고 (뒤): 팔레트 랙 줄 + AGV
        if (iz > ID * 82 / 100 && iz < ID - 1 && ix >= 2 && ix < IW - 2) {
            int q = Math.floorMod(ix, 4);
            if (q <= 1 && ix - q + 1 < IW - 2) io(c, Obj.PALLET_RACK, 2, ix - q, iz, G + 1);
            else if (q == 3 && Math.floorMod(iz, 7) == 0) io(c, Obj.AGV_CART, 0, ix, iz, G + 1);
        }
    }

    // ================================================================ 제약 (평면도식 방 나눔, 참고 03)
    static void pharma(C c) {
        short wall = c.v == 1 ? B_PRECAST_LIGHT : B_PRECAST_WARM;
        short acc = c.v == 0 ? CONC_CYAN : CONC_PURPLE;
        int W = c.W, D = c.D, a0 = 3, a1 = W - 3, b0 = 13, b1 = D - 3;
        if (lane(c, b0)) return;
        int s = shell(c, a0, b0, a1, b1, 9, wall, acc, FLAT, B_VINYL_TILE, true);
        if (s == 1) {
            if (c.lz == b0 && Math.abs(c.lx - (a0 + (a1 - a0) * 64 / 100)) <= 1) door(c, 3);            // 주 출입구 (복도 앞)
            if (c.lx == a1 - 1 && Math.abs(c.lz - (b1 - 6)) <= 2) door(c, 4);                            // 하역문 (원부자재 창고)
            return;
        }
        if (c.lz == b0 - 1 && c.lx >= W / 2 - 12 && c.lx <= W / 2 - 6) { obj(c, Obj.EMBLEM_L[c.owner], 0, W / 2 - 12, b0 - 1, G + 6); return; }
        if (s == 0) {
            if (c.lz >= 3 && c.lz < b0 - 2 && c.lx >= a0 && c.lx < W / 2 - 4) { set(c.col, G, ASPHALT); int q = Math.floorMod(c.lx - a0, 4); if (q == 3) set(c.col, G, LINE_W); else if (c.lz >= 5 && c.lz <= 10 && q <= 2 && Noise.rnd(c.lx / 4, 7, c.z0, 1856) < 0.5) obj(c, Obj.SEDAN, 0, a0 + (c.lx - a0) / 4 * 4, 5, G + 1); }
            return;
        }
        int IW = c.IW, ID = c.ID, ix = c.ix, iz = c.iz;
        int corA = IW * 62 / 100, corB = corA + 3, front = ID * 26 / 100, mid = ID * 58 / 100;
        boolean wallX = ix == corA || ix == corB, wallZ = iz == front && (ix < corA || ix > corB) || iz == mid && ix > corB;
        if (wallX || wallZ) {
            for (int y = G + 1; y < c.roofY; y++) set(c.col, y, B_PRECAST_LIGHT);
            boolean dr = wallX && (iz == front / 2 || iz == (front + mid) / 2 || iz == (mid + ID) / 2) || wallZ && (ix == corA / 2 || ix == (corB + IW) / 2);
            if (dr) door(c, 2);
            if (wallX && (iz == front + 4 || iz == mid + 4) && ix == corA) for (int y = G + 2; y <= G + 4; y++) set(c.col, y, GLASS);   // 제조소 관찰창
            return;
        }
        if (ix > corA && ix < corB) { set(c.col, G, B_TERRAZZO); return; }                         // 복도
        if (ix < corA && iz > front) {                                                              // 제조소: 믹싱 탱크 줄 · 타정기 줄 · 블리스터
            int r = iz - front;
            if (r % 6 == 2 && ix >= 2 && ix < corA - 1 && Math.floorMod(ix, 3) == 1) { io(c, iz < (front + ID) / 2 ? Obj.MIXING_TANK : Obj.TABLET_PRESS, 2, ix, iz, G + 1); return; }
            if (r % 6 == 4 && ix == corA - 3 && iz + 1 < ID - 1) { io(c, Obj.HMI_PANEL, 3, ix, iz, G + 1); return; }
            return;
        }
        if (ix < corA && iz < front) {                                                              // 포장실: 블리스터 포장기 줄 + 팔레트
            if (iz >= 1 && iz <= 2 && Math.floorMod(ix, 4) == 2 && ix < corA - 2) { io(c, Obj.BLISTER_PACKER, 0, ix, 1, G + 1); return; }
            if (iz == front - 2 && Math.floorMod(ix, 3) != 0 && ix > 1) set(c.col, G + 1, PALLET_BOXES[0]);
            return;
        }
        if (ix > corB && iz < front) {                                                              // 탈의실 · 품질관리실 (작업대 · 사물함)
            if (iz == 1 && ix > corB + 1 && ix < IW - 2) { io(c, Obj.EVIDENCE_LOCKER, 2, ix, iz, G + 1); return; }
            int q = Math.floorMod(ix - corB, 3);
            if (iz == front - 2 && q >= 1 && ix - q + 1 > corB + 1 && ix - q + 2 < IW - 1) io(c, Obj.WORKBENCH, 0, ix - q + 1, iz, G + 1);
            return;
        }
        if (ix > corB && iz > front) {                                                              // 완제품 · 원부자재 창고: 팔레트 랙
            int q = Math.floorMod(ix - corB - 1, 4);
            int r0 = iz > mid ? mid + 2 : front + 2, r1 = iz > mid ? ID - 2 : mid - 1, an = iz - Math.floorMod(iz - r0, 2);
            if (q == 0 && iz >= r0 && an + 1 < r1) io(c, Obj.PALLET_RACK, 1, ix, an, G + 1);
            else if (q == 3 && Math.floorMod(iz, 6) == 3) set(c.col, G + 1, PALLET_BOXES[0]);
        }
    }
}

package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Bldg;
import com.example.encroach.world.city.CityBuild.Unit;
import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 호실 안 세부 구획 (아파트 세대·사무실 층).
 * 호실 좌표: u = 창가(0) → 복도 쪽(n-1) 깊이, v = 문 쪽 끝(0) → 먼 끝(m-1). 문은 복도 벽(u = n 바깥)의 v = vd 줄.
 *
 * 아파트 (n ≥ 8, m ≥ 5):
 *   복도 쪽 3칸 띠 = 현관(문 줄 + 옆 줄, 코트 걸이) | 칸막이 + 욕실 문 | 욕실(세면대·변기·욕조)
 *   나머지 = 거실·주방(문 쪽 끝 줄: 냉장고·하부장·싱크·가스레인지·상부장, 소파·탁자·TV·스탠드, 넓으면 식탁)
 *          | 칸막이 + 침실 문 | 침실(침대·협탁·옷장)
 *   통로: 문 줄 전체와 띠 바로 옆 세로 줄(u = n-5)은 항상 비움 → 현관에서 욕실·침실·거실로 막힘없이.
 * 사무실 (층마다 호실 역할을 정함): 화장실(계단실 옆 호실) / 칸막이 사무실 / 회의실 / 임원실 / 휴게실.
 */
public final class Interior {
    private Interior() {}

    /** 한 호실 안 계산에 쓰는 값 */
    static final class Ctx {
        Bldg b; Unit u; int n, m, uu, v, vd, F, C, toward, away, fl, fy, slab, x, y, z;
        int uo, vo;                                                                // 셋백(위층이 좁아진 곳)으로 잘린 호실: 창가 쪽·문 쪽 끝에서 잘린 칸 수
        /** 로컬 (uu, v) → 세계 x, z */
        int wx(int uu) { return u.side == 0 ? u.xa + uo + uu : u.xb - uo - uu; }
        int wz(int v) { return u.nearZ + (toward == 2 ? v + vo : -(v + vo)); }
        /** 여러 칸 오브젝트: 칸 (u0,v0) 를 원점으로 놓았을 때 이 칸의 부품 */
        short obj(Obj.Kind k, int f, int u0, int v0) {
            int p = Obj.partAt(k, f, wx(u0), slab + 1, wz(v0), x, y, z);
            return p >= 0 ? part(k.ids(), f, p) : AIR;
        }
        /** 여러 칸을 덮는 오브젝트: 칸 목록 중 하나를 원점으로 골라 전부 덮이게 놓았을 때 이 칸의 부품 */
        short fit(Obj.Kind k, int f, int[] us, int[] vs) {
            for (int a = 0; a < us.length; a++) {
                int ox = wx(us[a]), oz = wz(vs[a]);
                boolean all = true;
                for (int q = 0; q < us.length && all; q++) all = Obj.covers(k, f, ox, oz, wx(us[q]), wz(vs[q]));
                if (!all) continue;
                int p = Obj.partAt(k, f, ox, slab + 1, oz, x, y, z);
                return p >= 0 ? part(k.ids(), f, p) : AIR;
            }
            return AIR;
        }
        short obj2(Obj.Kind k, int f, int u0, int v0, int u1, int v1) { return fit(k, f, new int[]{u0, u1}, new int[]{v0, v1}); }
    }

    static boolean hole(Ctx c) { return CityBuild.hole(c.b, c.x, c.slab, c.z, c.fl); }

    static Ctx ctx(Bldg b, Unit u, int x, int y, int z, int fl, int fy) {
        Ctx c = new Ctx();
        c.b = b; c.u = u; c.x = x; c.y = y; c.z = z; c.fl = fl; c.fy = fy; c.slab = y - fy;
        c.n = u.xb - u.xa + 1; c.m = u.zb - u.za + 1;
        c.uu = u.side == 0 ? x - u.xa : u.xb - x;
        c.v = Math.abs(z - u.nearZ);
        c.vd = Math.abs(u.door - u.nearZ);
        c.F = u.side == 0 ? 3 : 1; c.C = CityBuild.opp(c.F);
        c.toward = u.farZ < u.nearZ ? 0 : 2; c.away = CityBuild.opp(c.toward);
        // 셋백 층: 건물 안인 칸만 쓰도록 호실을 줄임 (밖으로 나간 칸에 문·가구가 놓이지 않게)
        int iy = c.slab + 1, xc = u.side == 0 ? u.xb : u.xa;
        int uo = 0; while (uo < c.n - 1 && !CityBuild.interior(b, u.side == 0 ? u.xa + uo : u.xb - uo, iy, u.door)) uo++;
        int vo = 0, vl = c.m - 1;
        while (vo < c.m - 1 && !CityBuild.interior(b, xc, iy, u.nearZ + (c.toward == 2 ? vo : -vo))) vo++;
        while (vl > vo && !CityBuild.interior(b, xc, iy, u.nearZ + (c.toward == 2 ? vl : -vl))) vl--;
        if (uo > 0 || vo > 0 || vl < c.m - 1) { c.uo = uo; c.vo = vo; c.n -= uo; c.uu -= uo; c.m = vl - vo + 1; c.v -= vo; c.vd -= vo; }
        return c;
    }

    // ================================================================== 아파트 세대
    static boolean fitsApartment(Bldg b, Unit u) { return u.xb - u.xa + 1 >= 8 && u.zb - u.za + 1 >= 5 && b.fh >= 4; }

    /** 세대 한 칸 (벽·문·가구). AIR = 빈칸 */
    static short apartment(Bldg b, Unit u, int x, int y, int z, int fl, int fy) {
        Ctx c = ctx(b, u, x, y, z, fl, fy);
        if (c.uu < 0 || c.v < 0 || c.v >= c.m || c.vd < 0) return AIR;                // 셋백으로 잘린 칸
        int n = c.n, m = c.m, uu = c.uu, v = c.v, vd = c.vd;
        short iw = CityBuild.innerWall(b);
        // ---- 구획
        int vb = vd + 2;                                                    // 욕실 칸막이 줄
        int bathRows = Math.min(3, m - 1 - vb);                            // 욕실 줄 수 (vb+1 ..)
        boolean bath = bathRows >= 2;
        int vbE = vb + bathRows;                                           // 욕실 마지막 줄
        boolean bathClose = bath && vbE < m - 1;                            // 욕실 뒤 벽 (남는 줄이 있으면)
        int vs = m >= 8 ? m - 4 : m >= 7 ? m - 3 : -1;                      // 침실 칸막이 줄
        boolean bedroom = vs > vd + 1 && vs >= 3;
        int strip = n - 3;                                                 // 복도 쪽 띠 시작 u
        boolean inStrip = uu >= strip;
        // 칸막이 벽 (바닥판 위 전 높이, 문 자리만 비움)
        if (fy >= 1) {
            if (bath && inStrip && v == vb) return fy <= 2 && uu == n - 2 ? (fy == 1 ? HDOOR_N_L : HDOOR_N_U) : iw;   // 욕실 문
            if (bathClose && inStrip && v == vbE + 1) return iw;
            if (bath && uu == strip - 1 && v >= vb && v <= vbE + (bathClose ? 1 : 0)) return iw;                    // 욕실 옆벽
            if (bedroom && uu < strip - 1 && v == vs) return fy <= 2 && uu == strip - 2 ? (fy == 1 ? HDOOR_N_L : HDOOR_N_U) : iw;   // 침실 문
        }
        // ---- 천장등 (방마다 하나)
        if (fy == b.fh - 1) {
            boolean lamp = inStrip ? (uu == n - 2 && (v == vd || bath && v == vb + 2)) :
                    (uu == Math.max(1, (strip - 1) / 2) && (v == (bedroom ? vs / 2 : m / 2) || bedroom && v == (vs + m) / 2));
            if (lamp && !CityBuild.hole(b, x, c.slab + b.fh, z, fl + 1)) return (Noise.rnd(x, y, z, 1130) < 0.3 ? CEIL_LIT : CEIL)[0];
            // 주방 상부장 (문 쪽 끝 줄, 하부장 위)
            if (!inStrip && v == 0 && vd > 0 && kitchenCell(c) >= 1) return UPPER_CABINET[c.toward];
            return AIR;
        }
        if (hole(c)) return AIR;
        // ---- 현관 (띠의 문 줄·옆 줄)
        if (inStrip && v < vb) {
            if (v == vd + 1 && uu == n - 1 && fy <= 2) return c.obj(Obj.COAT_RACK, c.F, n - 1, vd + 1);
            if (v != vd && uu == n - 3 && fy == 1 && v == 0) return POTS[CityBuild.pick(b, fl, u.idx, 1131, 4)];
            return AIR;
        }
        // ---- 욕실
        if (bath && inStrip && v > vb && v <= vbE) {
            if (v == vb + 1 && uu == n - 3 && fy <= 2) return c.obj(Obj.VANITY_SINK, c.C, n - 3, vb + 1);             // 세면대 (옆벽에 붙음)
            if (v == vb + 1 && uu == n - 1 && fy <= 2) return c.obj(Obj.TOILET, c.F, n - 1, vb + 1);                  // 변기 (복도 벽에 붙음)
            if (bathRows >= 3 && v == vbE && uu <= n - 2 && fy == 1) return c.obj(Obj.BATHTUB, c.F, n - 3, vbE);    // 욕조 (띠 따라 2칸)
            if (bathRows >= 3 && v == vbE && uu == n - 1 && fy == 1) return BARREL;                                   // 수납장
            return AIR;
        }
        if (inStrip) return AIR;                                           // 욕실 뒤 남는 칸 (붙박이 공간)
        // ---- 거실·주방
        boolean living = !bedroom || v < vs;
        if (living) {
            int k = kitchenCell(c);
            if (v == 0 && k >= 1) {                                         // 문 쪽 끝 줄: 주방
                if (fy == 2) return switch (k) {
                    case 1 -> FRIDGE_U[c.toward];
                    case 2 -> c.obj(Obj.KITCHEN_SINK, c.toward, uu, 0);
                    case 3 -> Noise.rnd(b.key, fl, u.idx, 1132) < 0.5 ? COFFEE_MACHINE[c.toward] : AIR;
                    default -> AIR;
                };
                return switch (k) {
                    case 1 -> FRIDGE_L[c.toward];
                    case 2 -> c.obj(Obj.KITCHEN_SINK, c.toward, uu, 0);
                    case 3 -> KITCHEN_CABINET[c.toward];
                    default -> STOVE[c.toward];
                };
            }
            int top = bedroom ? vs - 1 : m - 1;                             // 거실 마지막 줄 (침실 벽 앞 / 먼 끝)
            if (uu == strip - 1) return AIR;                                // 띠 옆 세로 통로
            int av = CityBuild.pick(b, fl * 7 + 1, u.idx, 1185, 4);                    // 세대마다 거실 꾸밈이 다름
            if (top >= 3) {
                int cu = 1;                                                                  // 소파는 창가 쪽 (침실 문 앞을 막지 않게)
                if (v == top && (uu == cu || uu == cu + 1) && cu + 1 < strip - 1) return fy == 1 ? c.obj2(Obj.COUCH, c.away, cu, top, cu + 1, top) : AIR;    // 소파 (문 쪽을 봄, 좁은 세대는 벽에 안 걸리게 뺌)
                if (v == top && uu == (cu == 1 ? 0 : cu + 2) && uu < strip - 1 && av != 3) return fy <= 2 ? c.obj(Obj.FLOOR_LAMP, c.away, uu, top) : AIR;
                if (v == top - 1 && uu == cu && fy == 1 && av != 1) return COFFEE_TABLE[c.away];
                if (v == top - 1 && uu == cu + 1 && fy == 1) return CARPETS[CityBuild.pick(b, fl, u.idx, 1186, CARPETS.length)];
                if (v == Math.max(1, top - 3) && uu == cu && fy <= 2 && top - 3 >= 1 && av != 3) return c.obj(Obj.FLAT_TV, c.toward, cu, top - 3);
                if (av == 3 && v == Math.max(1, top - 3) && uu == 0 && fy <= 2 && top - 3 >= 1) return BOOKSHELF;
            }
            if (n >= 11 && top >= 3 && uu >= strip - 4 && uu <= strip - 3) {        // 식탁 + 의자 넷
                int tv = Math.max(2, top - 1);
                if (v == tv && fy <= 2) return c.obj2(Obj.DINING_TABLE, c.away, strip - 4, tv, strip - 3, tv);
                if ((v == tv - 1) && fy <= 2 && tv - 1 > (vd == 0 ? 0 : -1) && tv - 1 != vd) return c.obj(Obj.DINING_CHAIR, c.toward, uu, tv - 1);
                if (v == tv + 1 && v <= top && fy <= 2) return c.obj(Obj.DINING_CHAIR, c.away, uu, tv + 1);
            }
            // 창가 벽을 따라 책장·화분·안락의자를 번갈아 (넓은 거실이 휑하지 않게)
            if (uu == 0 && v >= 1 && v < top - 1 && v != vd && v != Math.max(1, top - 3)) {
                int k2 = Math.floorMod(v + av, 4);
                if (k2 == 0) return fy <= 2 ? BOOKSHELF : AIR;
                if (k2 == 2 && fy == 1) return POTS[(av + v) % 2 == 0 ? 0 : 3];
                if (k2 == 3 && fy == 1 && top - 3 >= 1) return SOFA[c.C];
            }
            // 안쪽 벽(띠 옆 통로 바로 앞)에 작은 수납·화분
            if (uu == strip - 2 && v >= 2 && v < top - 1 && v != vd && Math.floorMod(v, 3) == 0 && fy == 1 && !(n >= 11 && uu >= strip - 4)) return Math.floorMod(v + av, 2) == 0 ? CHEST[c.F] : POTS[2];
            if (fy == 1 && v >= 1 && v < top && uu >= 1 && uu <= 3 && uu < strip - 1 && v != vd) return CARPETS[CityBuild.pick(b, fl, u.idx, 1133, CARPETS.length)];
            return AIR;
        }
        // ---- 침실 (vs+1 .. m-1, u 0 .. strip-2)
        int far = m - 1;
        if (v == far && uu <= 1 && fy == 1) {
            int hx = c.wx(0), fx = c.wx(1);
            if (!CityBuild.interior(b, hx, y, z) || !CityBuild.interior(b, fx, y, z)) return AIR;
            return bed(CityBuild.pick(b, fl, u.idx, 121, 6), c.F, uu == 0);
        }
        int bv = CityBuild.pick(b, fl * 7 + 2, u.idx, 1187, 4);                        // 침실 꾸밈도 세대마다
        if (v == far - 1 && uu == 0 && fy <= 2 && bv != 2) return c.obj(Obj.NIGHTSTAND, c.C, 0, far - 1);
        if (v == far && uu == strip - 2 && fy <= 2 && strip - 2 >= 3) return c.obj(Obj.WARDROBE, c.away, strip - 2, far);
        if (v == far && uu == strip - 3 && fy <= 2 && strip - 3 >= 3 && bv % 2 == 0) return c.obj(Obj.WARDROBE, c.away, strip - 3, far);
        if (v == vs + 1 && uu == 0 && fy == 1 && bv != 1) return CHEST[c.C];
        if (bv == 3 && v == vs + 1 && uu == 1 && fy == 1 && strip - 2 > 2) return BOOKSHELF;
        if (bv == 1 && v == far - 2 && uu == 0 && fy <= 2 && far - 2 > vs + 1) return c.obj(Obj.FLOOR_LAMP, c.C, 0, far - 2);
        if (fy == 1 && v == far - 1 && uu >= 1 && uu <= 2) return CARPETS[CityBuild.pick(b, fl, u.idx, 1134, CARPETS.length)];
        return AIR;
    }

    /** 주방 칸 번호 (문 쪽 끝 줄 v=0, u = strip-2 .. 창가 쪽으로 4칸): 1 냉장고, 2 싱크, 3 하부장, 4 가스레인지, 0 = 주방 아님 */
    static int kitchenCell(Ctx c) {
        if (c.vd == 0) return 0;                                            // 문 줄이 끝 줄이면 주방을 두지 않음 (통로)
        int strip = c.n - 3, k = (strip - 2) - c.uu + 1;
        if (c.uu < 3 || k < 1 || k > 4) return 0;
        return k;
    }

    // ================================================================== 사무실 층
    static final int OPEN = 0, MEETING = 1, EXEC = 2, BREAK = 3, RESTROOM = 4;

    /** 호실 역할: 층마다 계단실 옆 서쪽 가운데 호실 = 화장실, 나머지는 해시로 */
    static int officeRole(Bldg b, Unit u, int fl) {
        if (u.side == 0 && u.za <= b.zm + 2 && u.zb >= b.zm - 1) return RESTROOM;
        int m = u.zb - u.za + 1, n = u.xb - u.xa + 1;
        int r = CityBuild.pick(b, fl, u.idx, 1140, 10);
        if (n < 5 || m < 4) return OPEN;
        return r < 5 ? OPEN : r < 7 ? MEETING : r < 9 ? EXEC : BREAK;
    }

    static boolean fitsOffice(Bldg b, Unit u) { return b.office && !b.lab && b.style != CityBuild.SCHOOL && b.style != CityBuild.HOSPITAL; }
    static final int STORAGE = 5, COPY = 6;

    /** 큰 사무 호실 = 복도 쪽 안쪽 통로(2칸) + 창가 방 여러 개 (폭 5~8, 방마다 문). 칸막이 사무실(OPEN)은 통째로 트인 공간 */
    static boolean suite(Ctx c, int role) { return role != OPEN && c.n >= 8 && c.m >= 8; }

    /** 방 나누기: v 0..m-1 → {시작, 끝}. 방 사이 벽은 끝+1 */
    static int[][] rooms(Bldg b, Unit u, int fl, int m) {
        int[][] out = new int[16][]; int k = 0, a = 0, i = 0;
        while (a <= m - 1 && k < 15) {
            int w = 5 + CityBuild.pick(b, fl * 13 + i, u.idx, 1170, 4);
            int e = a + w - 1;
            if (m - 1 - e < 6) e = m - 1;
            out[k++] = new int[]{a, e};
            a = e + 2; i++;
        }
        return java.util.Arrays.copyOf(out, k);
    }

    /** 방 역할: 첫 방(문 줄에 가까운 방) = 호실 역할, 나머지는 섞음 */
    static int roomRole(Bldg b, Unit u, int fl, int role, int k) {
        if (k == 0) return role;
        int r = CityBuild.pick(b, fl * 17 + k, u.idx, 1171, 10);
        if (role == RESTROOM) return r < 4 ? STORAGE : r < 7 ? COPY : EXEC;
        return r < 4 ? EXEC : r < 6 ? MEETING : r < 7 ? COPY : r < 8 ? BREAK : r < 9 ? STORAGE : EXEC;
    }

    static short office(Bldg b, Unit u, int x, int y, int z, int fl, int fy) {
        Ctx c = ctx(b, u, x, y, z, fl, fy);
        if (c.uu < 0 || c.v < 0 || c.v >= c.m || c.vd < 0) return AIR;                // 셋백으로 잘린 칸
        int role = officeRole(b, u, fl);
        if (suite(c, role)) return suiteCell(c, role);
        if (role == OPEN || c.n < 5 || c.m < 5) return openPlan(c);
        // 작은 호실: 통째로 방 하나
        if (fy == b.fh - 1) return lamp(c, c.n / 2, c.m / 2);
        if (hole(c)) return AIR;
        boolean mir = c.vd > c.m / 2;
        int rv = mir ? c.m - 1 - c.v : c.v;                                       // 문이 작은 rv 쪽
        int dv = mir ? c.m - 1 - c.vd : c.vd;
        if (rv == dv || c.uu == c.n - 1) return AIR;                               // 문 줄·복도 벽 앞 줄은 통로
        return room(c, role, c.uu, rv, c.n - 1, c.m, mir, 0, c.m - 1, 0, dv);
    }

    static short lamp(Ctx c, int lu, int lv) {
        if (c.uu == lu && c.v == lv && !CityBuild.hole(c.b, c.x, c.slab + c.b.fh, c.z, c.fl + 1)) return (Noise.rnd(c.x, c.y, c.z, 1141) < 0.35 ? CEIL_LIT : CEIL)[0];
        return AIR;
    }

    /** 안쪽 통로 + 창가 방들 */
    static short suiteCell(Ctx c, int role) {
        Bldg b = c.b; int n = c.n, m = c.m, uu = c.uu, v = c.v, fy = c.fy;
        int D = n - 3;                                                             // 방 깊이 (uu 0..D-1), 방 벽 uu = D, 통로 uu = D+1..n-1
        int[][] R = rooms(b, c.u, c.fl, m);
        int k = -1; boolean vwall = false;
        for (int i = 0; i < R.length; i++) {
            if (v >= R[i][0] && v <= R[i][1]) { k = i; break; }
            if (v == R[i][1] + 1) { k = i; vwall = true; break; }
        }
        if (k < 0) return AIR;
        int a = R[k][0], e = R[k][1];
        boolean mir = CityBuild.pick(b, c.fl * 7 + k, c.u.idx, 1173, 2) == 0;
        int doorV = mir ? e - 1 : a + 1;
        short iw = CityBuild.innerWall(b);
        if (uu > D) {                                                              // 안쪽 통로
            if (fy == b.fh - 1) return uu == D + 1 && Math.floorMod(v, 5) == 2 ? lamp(c, uu, v) : AIR;
            if (hole(c)) return AIR;
            if (fy == 1 && uu == n - 1 && (v == 0 || v == m - 1) && v != c.vd && Noise.rnd(b.key, c.fl, v, 1174) < 0.6) return POTS[CityBuild.pick(b, c.fl, v, 1175, 4) == 1 ? 0 : CityBuild.pick(b, c.fl, v, 1175, 4)];
            return AIR;
        }
        if (fy >= 1 && fy <= b.fh - 1) {
            if (vwall) return iw;
            if (uu == D) {
                if (v == doorV && fy <= 2) return c.u.side == 0 ? (fy == 1 ? DOOR_E_L : DOOR_E_U) : (fy == 1 ? DOOR_W_L : DOOR_W_U);
                return iw;
            }
        }
        if (vwall || uu == D) return AIR;
        if (fy == b.fh - 1) return lamp(c, Math.max(0, D / 2 - 1), (a + e) / 2);
        if (hole(c)) return AIR;
        int rv = mir ? e - v : v - a, W = e - a + 1;
        if (rv == 1) return AIR;                                                   // 문에서 들어오는 통로 줄
        return room(c, roomRole(b, c.u, c.fl, role, k), uu, rv, D, W, mir, a, e, k, 1);
    }

    /**
     * 방 하나 꾸미기 (방 안 좌표: ru = 창가 0 → 문 쪽 D-1, rv = 0..W-1, 문 = rv dv 줄의 문 쪽 끝).
     * mir: rv 를 v 로 되돌릴 때 뒤집기. 가구는 문 줄(dv)을 피하고, 방마다 모양을 조금씩 바꿈.
     */
    static short room(Ctx c, int role, int ru, int rv, int D, int W, boolean mir, int a, int e, int k, int dv) {
        Bldg b = c.b; int fy = c.fy;
        int TV = mir ? c.away : c.toward, AV = mir ? c.toward : c.away;          // +rv 를 봄 / -rv 를 봄
        int var = CityBuild.pick(b, c.fl * 11 + k, c.u.idx, 1176, 4);
        java.util.function.IntUnaryOperator V = q -> mir ? e - q : a + q;
        if (D < 3 || W < 4) return AIR;
        switch (role) {
            case EXEC -> {
                int d0 = Math.max(dv + 1, W / 2 - 1);                              // 책상 두 칸 (문 줄 비켜서)
                if (d0 + 1 >= W) d0 = W - 2;
                boolean deskSpot = ru == 1 && (rv == d0 || rv == d0 + 1);
                if (deskSpot && fy <= 2) return c.obj2(Obj.OFFICE_DESK, c.F, 1, V.applyAsInt(d0), 1, V.applyAsInt(d0 + 1));
                if (ru == 0 && rv == d0 && fy == 1) return OCHAIR[c.C];
                if (ru == 2 && D >= 5 && (rv == d0 || rv == d0 + 1) && fy <= 2) return c.obj(Obj.DINING_CHAIR, c.F, 2, V.applyAsInt(rv));
                int shelfV = var % 2 == 0 ? W - 1 : (dv == 0 ? -1 : 0);
                if (rv == shelfV && rv != dv && ru <= Math.min(2, D - 2) && rv != d0 && rv != d0 + 1) return var < 2 ? BOOKSHELF : (fy == 1 ? FILING[shelfV == 0 ? TV : AV] : AIR);
                if (ru == 0 && rv == (shelfV == 0 ? W - 1 : 0) && rv != dv && fy == 1) return POTS[var == 3 ? 3 : 0];
                if (D >= 7 && ru == D - 2 && (rv == d0 || rv == d0 + 1) && fy == 1) return c.obj2(Obj.COUCH, c.F, D - 2, V.applyAsInt(d0), D - 2, V.applyAsInt(d0 + 1));
                if (ru == D - 1 && rv == W - 1 && rv != dv && fy <= 2 && var != 1) return c.obj(Obj.COAT_RACK, AV, D - 1, V.applyAsInt(W - 1));
                if (fy == 1 && ru >= 2 && ru <= D - 3 && rv >= d0 - 1 && rv <= d0 + 2 && rv != dv && var >= 2 && !(ru == 2 && D >= 5)) return CARPET_RED;
                return AIR;
            }
            case MEETING -> {
                int t = Math.max(1, D / 2 - 1), c0 = Math.max(dv + 2, (W - 2) / 2);
                if (c0 + 1 >= W) c0 = W - 2;
                boolean table = (ru == t || ru == t + 1) && (rv == c0 || rv == c0 + 1);
                if (table && fy == 1) return c.fit(Obj.MEETING_TABLE, AV, new int[]{t, t + 1, t, t + 1}, new int[]{V.applyAsInt(c0), V.applyAsInt(c0), V.applyAsInt(c0 + 1), V.applyAsInt(c0 + 1)});
                if (table) return AIR;
                if (fy <= 2 && (ru == t || ru == t + 1)) {
                    if (rv == c0 - 1 && rv > dv) return c.obj(Obj.DINING_CHAIR, TV, ru, V.applyAsInt(rv));
                    if (rv == c0 + 2 && rv < W - (var % 2 == 0 ? 1 : 0)) return c.obj(Obj.DINING_CHAIR, AV, ru, V.applyAsInt(rv));
                }
                if (fy <= 2 && (rv == c0 || rv == c0 + 1)) {
                    if (ru == t - 1) return c.obj(Obj.DINING_CHAIR, c.C, ru, V.applyAsInt(rv));
                    if (ru == t + 2 && ru <= D - 1) return c.obj(Obj.DINING_CHAIR, c.F, ru, V.applyAsInt(rv));
                }
                if (var % 2 == 0 && rv == W - 1 && (ru == t || ru == t + 1) && fy <= 2 && c0 + 2 < W - 1)
                    return c.obj2(Obj.WHITEBOARD, AV, t, V.applyAsInt(W - 1), t + 1, V.applyAsInt(W - 1));
                if (ru == 0 && rv == W - 1 && fy <= 2 && var != 2) return c.obj(Obj.FLOOR_LAMP, AV, 0, V.applyAsInt(W - 1));
                if (ru == 0 && rv == 0 && rv != dv && fy == 1) return POTS[0];
                return AIR;
            }
            case BREAK -> {
                if (rv == W - 1) {                                                 // 탕비 줄 (옆벽)
                    if (ru == 0) return fy == 1 ? FRIDGE_L[AV] : fy == 2 ? FRIDGE_U[AV] : AIR;
                    if (ru == 1) return fy <= 2 ? c.obj(Obj.KITCHEN_SINK, AV, 1, V.applyAsInt(W - 1)) : AIR;
                    if (ru == 2) return fy == 1 ? KITCHEN_CABINET[AV] : fy == 2 ? COFFEE_MACHINE[AV] : AIR;
                    if (ru == 3 && ru <= D - 2) return fy == 1 ? KITCHEN_CABINET[AV] : AIR;
                    if (ru == D - 1 && var != 0) return fy == 1 ? VEND_L[AV] : fy == 2 ? VEND_U[AV] : AIR;
                    return AIR;
                }
                int tv = W >= 6 ? W - 3 : 2;
                if (tv > dv && (ru == 1 || ru == 2) && ru <= D - 2) {
                    if (rv == tv && fy <= 2) return c.obj2(Obj.DINING_TABLE, AV, 1, V.applyAsInt(tv), 2, V.applyAsInt(tv));
                    if (rv == tv - 1 && rv > dv && fy <= 2) return c.obj(Obj.DINING_CHAIR, TV, ru, V.applyAsInt(rv));
                    if (rv == tv + 1 && rv < W - 1 && fy <= 2) return c.obj(Obj.DINING_CHAIR, AV, ru, V.applyAsInt(rv));
                }
                if (ru == 0 && rv == 0 && rv != dv) return fy == 1 ? COOLER_L[TV] : fy == 2 ? COOLER_U[TV] : AIR;
                return AIR;
            }
            case RESTROOM -> {
                if (D < 4) return AIR;
                if (rv >= 2 && ru <= 1) {                                          // 칸: 창가 쪽 변기 + 칸막이 + 칸 문
                    boolean stallCol = (rv - 2) % 2 == 0;
                    if (stallCol) {
                        if (ru == 0 && fy <= 2) return c.obj(Obj.TOILET, c.C, 0, V.applyAsInt(rv));
                        if (ru == 1 && fy <= 2) return !b.intact && Noise.rnd(b.key, c.fl * 31 + rv, c.u.idx, 1142) < 0.2 ? AIR : c.obj(Obj.RESTROOM_STALL, c.C, 1, V.applyAsInt(rv));
                    } else if (fy <= 2) return c.obj(Obj.RESTROOM_STALL, AV, ru, V.applyAsInt(rv));
                    return AIR;
                }
                if (ru == D - 1 && rv >= 2 && rv <= W - 1 && fy <= 2 && (rv % 2 == 0 || W <= 5)) return c.obj(Obj.VANITY_SINK, c.F, D - 1, V.applyAsInt(rv));
                if (rv == 0 && ru >= 2 && ru <= D - 2 && fy <= 2) return c.obj(Obj.URINAL, TV, ru, V.applyAsInt(0));
                return AIR;
            }
            case COPY -> {
                if (ru == 0 && rv == W - 2 && fy == 1) return COPIER[c.C];
                if (ru == 0 && rv == W - 3 && rv > dv && fy == 1 && var != 0) return COPIER[c.C];
                if (rv == W - 1 && ru <= D - 2 && fy == 1) return FILING[AV];
                if (rv == 0 && rv != dv && ru <= D - 2 && fy == 1 && var >= 2) return FILING[TV];
                if (ru == D - 1 && rv == W - 1 && fy == 1) return POTS[2];
                return AIR;
            }
            case STORAGE -> {                                                                     // 창고방: 철제 선반 줄 + 종이 상자 더미 + 문서 보관함 (용도가 보이게)
                if ((rv == W - 1 || rv == 3 && W >= 7) && ru <= D - 2) return fy <= 2 ? part(MSHELF, rv == W - 1 ? AV : TV, 0) : AIR;
                if (rv == 0 && rv != dv && ru <= D - 2) {
                    if (fy == 1) return Math.floorMod(ru, 3) == 0 ? FILING[TV] : CARDBOARD;
                    if (fy == 2 && Math.floorMod(ru, 3) != 0 && Noise.rnd(c.x, c.y, c.z, 1178) < 0.6) return CARDBOARD;
                }
                if (fy == 1 && ru == D - 2 && rv == W / 2 && W >= 5) return CARDBOARD;
                if (fy == 1 && ru == 0 && rv == 2 && var % 2 == 1) return TRASH[0];
                return AIR;
            }
            default -> { return AIR; }
        }
    }

    /** 칸막이 사무실: 등을 맞댄 책상 두 줄 묶음(포드)이 4칸 폭으로, 사이사이 통로. 일부 자리는 비어 있음 */
    static short openPlan(Ctx c) {
        Bldg b = c.b; int n = c.n, m = c.m, uu = c.uu, v = c.v, vd = c.vd, fy = c.fy;
        if (fy == b.fh - 1) return (uu % 4 == 2) && (v % 4 == 2 || m < 5 && v == m / 2) ? lamp(c, uu, v) : AIR;
        if (hole(c)) return AIR;
        boolean main = uu >= n - 2 || v == vd;                                    // 복도 쪽 큰 통로·문 줄
        if (main) return AIR;
        int o = CityBuild.pick(b, c.fl, c.u.idx, 1178, 5);
        int ph = Math.floorMod(v - o, 5);                                         // 0 통로, 1 의자, 2 책상(-v), 3 책상(+v), 4 의자
        int podW = 3 + CityBuild.pick(b, c.fl, c.u.idx, 1179, 2);
        boolean cross = uu % (podW + 1) == podW;                                   // 포드 사이 가로 통로
        int p0 = v - ph;                                                          // 포드(의자·책상·책상·의자) 줄이 문 줄을 피해야 짝이 안 깨짐
        boolean podOk = p0 >= 0 && p0 + 4 < m && !(vd >= p0 + 1 && vd <= p0 + 4);
        if (!cross && podOk && uu <= n - 3) {
            boolean seat = Noise.rnd(b.key, c.fl * 97 + v, uu + c.u.idx * 31, 1180) < 0.9;
            switch (ph) {
                case 2 -> { return seat && fy <= 2 ? c.obj(Obj.CUBICLE_DESK, c.away, uu, v) : AIR; }
                case 3 -> { return seat && fy <= 2 ? c.obj(Obj.CUBICLE_DESK, c.toward, uu, v) : AIR; }
                case 1 -> { return fy == 1 && Noise.rnd(c.x, 1, c.z, 1181) < 0.92 ? OCHAIR[c.toward] : AIR; }
                case 4 -> { return fy == 1 && Noise.rnd(c.x, 1, c.z, 1181) < 0.92 ? OCHAIR[c.away] : AIR; }
                default -> { }
            }
        }
        if (fy == 1 && cross && ph == 0 && Noise.rnd(c.x, 2, c.z, 1182) < 0.25) return POTS[0];
        if (fy == 1 && v == m - 1 && uu <= n - 3 && ph != 2 && ph != 3) {
            int r = CityBuild.pick(b, c.fl, c.u.idx * 7 + uu, 1183, 6);
            return r < 3 ? FILING[c.away] : r == 3 ? COPIER[c.away] : r == 4 ? POTS[3] : AIR;
        }
        return AIR;
    }

    // ================================================================== 1층 가게·로비
    static final int CAFE = 0, SHOP = 1, DINER = 2, CLOTHES = 3, BANK = 4, BAKERY = 5, PHARMACY = 6, BOOKS = 7, PHONE = 8, FLORIST = 10, LOBBY = 9;
    static final int[] KINDS = {CAFE, SHOP, DINER, CLOTHES, BANK, BAKERY, PHARMACY, BOOKS, PHONE, FLORIST};
    static boolean lobbyUnit(Bldg b, Unit u) { return u.za <= b.z0 + 2 || u.zb >= b.z1 - 3; }
    static int shopKind(Bldg b, Unit u) {
        if (lobbyUnit(b, u)) return LOBBY;
        return KINDS[CityBuild.pick(b, u.idx, 0, 1190, KINDS.length)];
    }
    /** 가게 종류별 간판 (지어낸 이름) */
    static Obj.Kind sign(int kind) {
        return switch (kind) {
            case CAFE -> Obj.MALL_SIGN_MOKKALOOP; case SHOP -> Obj.MALL_SIGN_CORNERLY; case DINER -> Obj.MALL_SIGN_NOODLARK; case CLOTHES -> Obj.MALL_SIGN_VESTORA;
            case BANK -> Obj.MALL_SIGN_QUILLBANK; case BAKERY -> Obj.MALL_SIGN_DOUGHMERE; case PHARMACY -> Obj.MALL_SIGN_REMEDA; case BOOKS -> Obj.MALL_SIGN_INKBERRY;
            case PHONE -> Obj.MALL_SIGN_VOLTIQ; default -> Obj.MALL_SIGN_FERNLEAF;
        };
    }

    /** 1층 가게 중 길에 닿은 벽(동·서)에 길가 문을 내는 호실 (없으면 null) */
    static Unit streetUnit(Bldg b, int side, int z) {
        if (!b.retail || b.units == null || b.fh < 4) return null;
        if (side == 0 ? !b.sw : !b.se) return null;
        for (Unit u : CityBuild.unitsOn(b, 0)) if (u.side == side && z >= u.za && z <= u.zb && !lobbyUnit(b, u) && u.zb - u.za + 1 >= 5) return u;
        return null;
    }
    /**
     * 외벽 칸이 1층 가게의 길가 정면이면: 자동문(3칸 폭·3칸 높이, 호실 가운데) / 2층 바닥 띠 높이의 간판(5칸, 가게 종류별 지어낸 이름).
     * 해당 없으면 -1.
     */
    static short streetFront(Bldg b, int x, int y, int z, int ex, int ez, int s, int fy, int fl) {
        if (s != 0 || ex != 0 || ez == 0 || fl > 1) return -1;
        int side = x == b.x0 ? 0 : x == b.x1 - 1 ? 1 : -1;
        if (side < 0) return -1;
        Unit u = streetUnit(b, side, z);
        if (u == null) return -1;
        int mz = u.midZ, f = side == 0 ? 3 : 1;
        if (fl == 0 && fy >= 1 && fy <= 3 && Math.abs(z - mz) <= 1) {
            if (!b.intact && Noise.rnd(x, b.key, mz, 1191) < 0.2) return fy == 3 ? GLASS : AIR;            // 깨진 문
            short k = Obj.cell(Obj.AUTO_DOOR, f, x, y - fy + 1, f == 3 ? mz + 1 : mz - 1, x, y, z);
            return k < 0 ? AIR : k;
        }
        if (fl == 1 && fy == 0 && Math.abs(z - mz) <= 2) {
            short k = Obj.cell(sign(shopKind(b, u)), f, x, y, f == 3 ? mz + 2 : mz - 2, x, y, z);
            return k < 0 ? -1 : k;
        }
        return -1;
    }

    static short retail(Bldg b, Unit u, int x, int y, int z, int fl, int fy) {
        Ctx c = ctx(b, u, x, y, z, fl, fy);
        if (c.uu < 0 || c.v < 0 || c.v >= c.m || c.vd < 0) return AIR;                // 셋백으로 잘린 칸
        short r = hole(c) ? AIR : shopCell(b, u, c, fy);
        if (fy == b.fh - 1 && r == AIR) return (c.uu % 3 == 1) && (c.v % 3 == 1) ? lamp(c, c.uu, c.v) : AIR;   // 천장 등 (3칸 높이 진열대 윗부분이 우선)
        return r;
    }
    static short SHOE_BENCH_ONE(Ctx c) { return c.obj(Obj.SHOE_BENCH, c.F, c.uu, c.v); }
    static short shopCell(Bldg b, Unit u, Ctx c, int fy) {
        int x = c.x, z = c.z;
        int n = c.n, m = c.m, uu = c.uu, v = c.v, vd = c.vd;
        int kind = shopKind(b, u);
        // 길가 문이 있는 가게: 문 앞 두 줄·문 높이까지 비움, 문에서 안쪽으로 통로
        boolean street = streetUnit(b, u.side, z) == u && streetUnit(b, u.side, u.midZ) == u;
        int vs = Math.abs(u.midZ - u.nearZ) - c.vo;
        if (street && v == vs) return AIR;
        if (kind != LOBBY && (v == vd || uu == n - 1)) return AIR;                 // 복도 문 통로
        int far = m - 1;
        boolean wallNear = v == 0, wallFar = v == far, win = uu == 0;
        switch (kind) {
            case LOBBY -> {                                                         // 로비: 안내 데스크(2칸) + 라운지 의자·낮은 탁자 묶음 + 벽 그림 + 화분 + 정수기
                if (uu >= n - 2) return AIR;
                if (uu == 2 && (v == m / 2 || v == m / 2 + 1) && fy <= 2 && m >= 5) return c.obj2(Obj.RECEPTION_DESK, c.C, 2, m / 2, 2, m / 2 + 1);
                if (uu == 1 && v == m / 2 && fy == 1 && m >= 5) return OCHAIR[c.C];
                if (fy == 2 && (wallNear || wallFar) && uu % 3 == 1 && uu <= n - 3) return WALL_ART[wallNear ? c.toward : c.away];
                if (fy == 1 && uu == 0 && (v == 0 || v == far)) return PLANTER_BOX[0];
                if (fy <= 2 && uu == 0 && v == 1 && m >= 6) return fy == 1 ? COOLER_L[c.C] : COOLER_U[c.C];
                if (n >= 7 && uu == n - 4 && v >= 1 && v <= far - 1) {                 // 라운지 묶음: 의자 - 탁자 - 의자
                    int r4 = Math.floorMod(v - 1, 4);
                    if (r4 == 0 && v + 2 <= far - 1) return c.obj(Obj.LOUNGE_CHAIR, c.toward, uu, v);
                    if (r4 == 1 && v + 1 <= far - 1) return fy == 1 ? COFFEE_TABLE[c.F] : AIR;
                    if (r4 == 2) return c.obj(Obj.LOUNGE_CHAIR, c.away, uu, v);
                }
                return AIR;
            }
            case CAFE, BAKERY -> {                                                  // 카페·빵집: 안쪽 카운터(+빵 진열장)·메뉴판, 창가 쪽 탁자
                if (uu == n - 3 && v >= 1 && v <= far - 1) {
                    boolean cs = kind == BAKERY ? v % 3 != 0 : v == far - 1;
                    return c.obj(cs ? Obj.PASTRY_CASE : Obj.CAFE_COUNTER, c.F, uu, v);
                }
                if (uu == n - 2 && fy == 3 && v % 2 == 1) return MENU_BOARD[c.F];
                if (uu == n - 2) return AIR;                                       // 카운터 뒤 직원 자리
                if (uu == n - 4 && (v == 1 || v == far - 1 && far >= 5)) return c.obj(Obj.ORDER_KIOSK, c.F, uu, v);   // 카운터 앞 셀프 주문 키오스크
                if (uu == n - 4) return AIR;                                       // 주문 줄
                if (uu <= n - 5 && uu % 3 == 1 && v % 3 == 1 && v < far && fy == 1 && !(kind == BAKERY && uu > 4)) return CAFE_TABLE[c.toward];
                if (fy == 1 && win && (wallNear || wallFar)) return PLANTER_BOX[0];
                return AIR;
            }
            case SHOP -> {                                                          // 동네 마트: 뒤벽 음료 냉장고, 곤돌라 줄, 문 옆 계산대
                if (wallFar && uu >= 1 && uu <= n - 3) return c.obj(Obj.DRINK_COOLER, c.away, uu, v);
                if (uu == 1 && Math.abs(v - vs) == 2) return c.obj(Obj.SHOP_COUNTER, c.C, uu, v);
                if (uu >= 3 && uu <= n - 3 && uu % 3 == 0 && v >= 1 && v <= far - 2) return c.obj(v == 1 || v == far - 2 ? Obj.GONDOLA_END : Obj.GONDOLA_SHELF, v == 1 ? c.toward == 2 ? 0 : 2 : v == far - 2 ? c.toward : c.F, uu, v);
                return AIR;
            }
            case DINER -> {                                                         // 식당: 안쪽 주방 배식대 + 메뉴판, 탁자 + 의자
                if (wallFar && uu <= n - 3) return fy == 3 && uu % 2 == 0 ? MENU_BOARD[c.away] : c.obj(Obj.KITCHEN_PASS, c.away, uu, v);
                int tv = v % 4;
                if (uu % 4 == 1 || uu % 4 == 2) {
                    if (uu > n - 3 || v >= far - 1) return AIR;
                    int u0 = uu - (uu % 4 == 2 ? 1 : 0);
                    if (tv == 2 && fy <= 2) return c.obj2(Obj.DINING_TABLE, c.away, u0, v, u0 + 1, v);
                    if (tv == 1 && fy <= 2) return c.obj(Obj.DINING_CHAIR, c.toward, uu, v);
                    if (tv == 3 && fy <= 2) return c.obj(Obj.DINING_CHAIR, c.away, uu, v);
                }
                return AIR;
            }
            case CLOTHES -> {                                                       // 옷가게: 창가 마네킹·소품 테이블, 옆벽 옷 진열벽·큐브 선반, 가운데 원형·일자 옷걸이·액세서리 회전대·신발 의자, 안쪽 탈의실·거울·계산대
                if (win) return v % 3 == 1 ? c.obj(Obj.MANNEQUIN, c.C, 0, v) : AIR;
                if (uu == 1) return v % 4 == 2 && fy == 1 ? ACCESSORY_TABLE[c.C] : AIR;
                if (uu == n - 2) {                                                  // 안쪽 벽 (복도 쪽)
                    if (v == 1 || v == 2) return c.obj(Obj.FITTING_ROOM, c.F, uu, v);
                    if (v == 3) return c.obj(Obj.FULL_MIRROR, c.F, uu, v);
                    if (v == far - 1) return c.obj(Obj.SHOP_COUNTER, c.F, uu, v);
                    if (v == far) return AIR;
                    return c.obj(Obj.CLOTHES_WALL, c.F, uu, v);
                }
                if (wallNear && uu >= 2 && uu <= n - 3) return c.obj(uu % 3 == 0 ? Obj.CUBE_SHELF : Obj.CLOTHES_WALL, c.toward, uu, v);
                if (wallFar && uu >= 2 && uu <= n - 3) return c.obj(uu % 3 == 0 ? Obj.CUBE_SHELF : Obj.CLOTHES_WALL, c.away, uu, v);
                if (uu == n - 3) return v == 4 && fy == 1 ? SHOE_BENCH_ONE(c) : AIR;   // 탈의실 앞 통로
                // 가운데 (uu 2..n-4, v 1..far-1): 3칸 주기
                int a3 = Math.floorMod(v, 3), b3 = Math.floorMod(uu, 3);
                if (a3 == 0) return AIR;                                            // 옷걸이 사이 통로
                if (b3 == 2 && a3 == 1 && fy == 1) return ROUND_RACK[c.F];
                if (b3 == 2 && a3 == 2 && Math.floorMod(uu + v, 2) == 0) return c.obj(Obj.ACCESSORY_STAND, c.F, uu, v);
                if (b3 == 0 && a3 == 1 && uu + 1 <= n - 4 && fy == 1) return c.obj2(Obj.CLOTHES_RACK, c.away, uu, v, uu + 1, v);
                if (b3 == 1 && a3 == 1 && uu - 1 >= 2 && fy == 1) return c.obj2(Obj.CLOTHES_RACK, c.away, uu - 1, v, uu, v);
                if (b3 != 2 && a3 == 2 && fy == 1) return FOLD_TABLE[c.F];
                return AIR;
            }
            case BANK -> {                                                          // 은행: 창구 줄(계산대) + 뒤 사무 책상, 앞 대기 소파·화분
                if (uu == n - 4 && v >= 1 && v <= far - 1) return c.obj(Obj.SHOP_COUNTER, c.F, uu, v);
                if (uu == n - 3 && v % 2 == 1 && fy == 1) return OCHAIR[c.F];
                if (uu == n - 2 && v % 3 != 0 && v <= far - 1) { int v0 = v - (v % 3 == 2 ? 1 : 0); if (v0 + 1 <= far - 1 && v0 + 1 != vd && v0 != vd && !(street && (v0 == vs || v0 + 1 == vs))) return c.obj2(Obj.OFFICE_DESK, c.F, uu, v0, uu, v0 + 1); }
                if (uu == 2 && v % 3 == 1 && fy == 1 && n >= 8) return SOFA[c.C];
                if (win && (wallNear || wallFar) && fy == 1) return PLANTER_BOX[0];
                return AIR;
            }
            case PHARMACY -> {                                                      // 약국: 옆벽 진열대, 가운데 곤돌라, 안쪽 조제 계산대
                if ((wallNear || wallFar) && uu >= 1 && uu <= n - 3) return c.obj(Obj.BEAUTY_SHELF, wallNear ? c.toward : c.away, uu, v);
                if (uu == n - 3 && v >= 2 && v <= far - 2) return c.obj(Obj.SHOP_COUNTER, c.F, uu, v);
                if (uu >= 2 && uu <= n - 5 && uu % 3 == 2 && v >= 2 && v <= far - 2) return c.obj(Obj.GONDOLA_SHELF, c.F, uu, v);
                return AIR;
            }
            case BOOKS -> {                                                         // 책방: 옆벽 서가, 가운데 신간 매대, 안쪽 계산대
                if ((wallNear || wallFar) && uu >= 1 && uu <= n - 2) return c.obj(Obj.BOOK_SHELF, wallNear ? c.toward : c.away, uu, v);
                if (uu == n - 3 && v == far - 1) return c.obj(Obj.SHOP_COUNTER, c.F, uu, v);
                if (uu >= 2 && uu <= n - 4 && uu % 3 == 2 && v >= 2 && v <= far - 2 && v % 2 == 0) return BOOK_TABLE[c.F];
                return AIR;
            }
            case PHONE -> {                                                         // 전자·휴대폰: 안쪽 TV 진열벽, 진열 탁자, 계산대
                if (uu == n - 2 && v >= 1 && v <= far - 1) return c.obj(Obj.TV_WALL, c.F, uu, v);
                if (uu >= 1 && uu <= n - 4 && uu % 3 == 1 && v % 3 == 1 && v < far) return TECH_TABLE[c.F];
                if (wallFar && uu == n - 3) return c.obj(Obj.SHOP_COUNTER, c.away, uu, v);
                return AIR;
            }
            default -> {                                                            // 꽃집: 화분대 줄 + 화분, 안쪽 계산대
                if (uu == n - 3 && v == 1) return c.obj(Obj.SHOP_COUNTER, c.F, uu, v);
                if (fy == 1 && uu % 2 == 1 && uu <= n - 4 && v % 2 == 0) return PLANTER_BOX[0];
                if (fy == 1 && (wallNear || wallFar) && uu <= n - 4) return POTS[Math.floorMod(uu + v, POTS.length)];
                return AIR;
            }
        }
    }

    // ================================================================== 바닥재 (방 용도별)
    /** 호실 안 바닥판 블록: 아파트 = 현관·주방 비닐 타일, 욕실 세라믹, 거실 마루, 침실 카펫/마루 / 사무실 = 역할별. 그 밖 = 건물 기본 */
    static short floor(Bldg b, Unit u, int x, int y, int z, int fl) {
        if (b.lab || b.style == CityBuild.SCHOOL || b.style == CityBuild.HOSPITAL) return b.floor;
        if (fl == 0 && b.retail) {
            int k = shopKind(b, u);
            return k == LOBBY || k == BANK ? B_TERRAZZO : k == CAFE || k == CLOTHES || k == BAKERY || k == BOOKS ? B_HARDWOOD_OAK : k == DINER || k == SHOP || k == PHARMACY ? B_VINYL_TILE : B_CARPET_TILE_GRAY;
        }
        if (b.office) {
            Ctx oc = ctx(b, u, x, y, z, fl, 0);
            int role0 = officeRole(b, u, fl);
            if (suite(oc, role0) && oc.uu < oc.n - 3) {
                int[][] R = rooms(b, u, fl, oc.m);
                for (int i = 0; i < R.length; i++) if (oc.v >= R[i][0] && oc.v <= R[i][1] + 1) {
                    return switch (roomRole(b, u, fl, role0, i)) {
                        case RESTROOM -> B_CERAMIC_TILE; case BREAK -> B_VINYL_TILE; case EXEC -> B_HARDWOOD_WALNUT; case MEETING -> B_CARPET_TILE_BLUE;
                        case STORAGE, COPY -> B_POLISHED_CONCRETE; default -> B_CARPET_TILE_GRAY;
                    };
                }
            }
            if (suite(oc, role0)) return B_TERRAZZO;                                    // 안쪽 통로
            return switch (role0) {
                case RESTROOM -> B_CERAMIC_TILE;
                case BREAK -> B_VINYL_TILE;
                case EXEC -> B_HARDWOOD_WALNUT;
                case MEETING -> B_CARPET_TILE_BLUE;
                default -> Math.floorMod(b.key, 2) == 0 ? B_CARPET_TILE_GRAY : B_CARPET_TILE_BLUE;
            };
        }
        if (!fitsApartment(b, u)) return b.floor;
        Ctx c = ctx(b, u, x, y, z, fl, 0);
        if (c.uu < 0 || c.v < 0 || c.v >= c.m || c.vd < 0) return b.floor;
        int n = c.n, m = c.m, uu = c.uu, v = c.v, vd = c.vd;
        int vb = vd + 2, bathRows = Math.min(3, m - 1 - vb), vbE = vb + bathRows;
        boolean bath = bathRows >= 2;
        int vs = m >= 8 ? m - 4 : m >= 7 ? m - 3 : -1;
        boolean bedroom = vs > vd + 1 && vs >= 3;
        int strip = n - 3;
        boolean inStrip = uu >= strip;
        short wood = b.floor == B_HARDWOOD_WALNUT ? B_HARDWOOD_WALNUT : B_HARDWOOD_OAK;
        if (inStrip && v < vb) return B_VINYL_TILE;                                         // 현관
        if (bath && inStrip && v > vb && v <= vbE) return Math.floorMod(b.key + fl, 2) == 0 ? B_CERAMIC_TILE : B_CERAMIC_TILE_BLUE;
        if (inStrip) return wood;
        if (!bedroom || v < vs) return v == 0 && kitchenCell(c) >= 1 ? B_VINYL_TILE : wood;  // 주방 / 거실
        return CityBuild.pick(b, fl, u.idx, 1150, 2) == 0 ? B_CARPET_BEIGE : wood;          // 침실
    }
}

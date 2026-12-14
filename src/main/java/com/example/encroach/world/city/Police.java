package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * v5 경찰서 내부 (요구 #168 — 참고: 경찰서 외관 · 형사계/강력계 · 유치장 · 서장실 · 간부 회의실 · 증거 보관실 · 영안실 · 면회실 · 기자 회견장 ·
 * 사건 전담반 · 취조실 이미지). 실존 기관 문장·국기 없음 (가상 경찰 깃발 · 시 깃발 · 방패 문장), 글씨는 영어. 프롬프트: tools/police/경찰서_프롬프트.md
 *
 *  층별 방 (호실 순서 k = 그 층 호실 목록 번호, 정해진 자리에만 · 한 건물에 서장실 · 회의실 · 기자실 · 영안실은 하나씩):
 *   맨 위층   : 0 서장실 · 1 간부 회의실 · 2 사건 전담반 · 나머지 형사과/강력팀 번갈아
 *   2층(fl 1) : 0 기자 회견장(본서) / 형사과(파출소) · 1 취조실 · 2 증거 보관실 · 3 장비실 · 나머지 형사과/강력팀
 *   3층(fl 2) : 0 영안실 · 1 취조실 · 2 강력팀 · 3 증거 보관실 · 나머지 형사과/강력팀
 *   그 위      : 0 사건 전담반 · 1 강력팀 · 2 장비실 · 나머지 형사과/강력팀
 *  1층 로비 서쪽 = 유치장 (쇠창살 칸 · 침상 · 변기, 맨 앞 칸 = 면회 창구 둘), 동쪽 = 민원 데스크 + 깃발 + 감시 데스크 (유치장을 봄)
 *
 *  방 좌표: uu = 창가(바깥벽)에서 복도 쪽으로 0..n-1, lz = 문에서 먼 끝(farZ)에서 0..L-1. 가구 정면 방향: C = 복도 쪽, F = 창 쪽,
 *  IN = 먼 끝에서 문 쪽(방 안쪽을 봄), OUT = 그 반대. 문 줄(z == door)과 복도 쪽 끝 줄(uu = n-1)은 통로로 비움.
 */
final class Police {
    private Police() {}
    static final int DETECTIVE = 0, HOMICIDE = 1, TASKFORCE = 2, EVIDENCE = 3, INTERROGATION = 4, GEAR = 5, CHIEF = 6, CONFERENCE = 7, PRESS = 8, MORGUE = 9;

    static int floors(CityBuild.Bldg b) { return Math.max(1, (b.top[0] - CityPlan.GROUND) / b.fh); }
    static int role(CityBuild.Bldg b, CityBuild.Unit u, int fl) {
        CityBuild.Unit[] us = CityBuild.unitsOn(b, fl);
        int k = 0;
        for (int i = 0; i < us.length; i++) if (us[i] == u) { k = i; break; }
        int top = floors(b) - 1;
        int alt = k % 2 == 0 ? DETECTIVE : HOMICIDE;
        if (fl == top) return k == 0 ? CHIEF : k == 1 ? CONFERENCE : k == 2 ? TASKFORCE : alt;
        if (fl == 1) return switch (k) { case 0 -> top >= 4 ? PRESS : DETECTIVE; case 1 -> INTERROGATION; case 2 -> EVIDENCE; case 3 -> GEAR; default -> alt; };
        if (fl == 2) return switch (k) { case 0 -> MORGUE; case 1 -> INTERROGATION; case 2 -> HOMICIDE; case 3 -> EVIDENCE; default -> alt; };
        return switch (k) { case 0 -> TASKFORCE; case 1 -> HOMICIDE; case 2 -> GEAR; default -> alt; };
    }

    /** 방 한 칸 (fy = 바닥 위 1..fh-1). 비면 AIR */
    static short room(CityBuild.Bldg b, CityBuild.Unit u, int x, int y, int z, int fl, int fy, int uu, int n, int toward, int slab) {
        if (CityBuild.hole(b, x, slab, z, fl)) return AIR;
        R r = new R(b, u, x, y, z, fy, uu, n, toward);
        short k = switch (role(b, u, fl)) {
            case HOMICIDE -> r.office(Obj.DEPT_SIGN_MAJOR, Obj.CASE_BOARD);
            case TASKFORCE -> r.office(Obj.DEPT_SIGN_TASKFORCE, Obj.CASE_BOARD);
            case EVIDENCE -> r.evidence();
            case INTERROGATION -> r.interrogation();
            case GEAR -> r.gear();
            case CHIEF -> r.chief();
            case CONFERENCE -> r.conference();
            case PRESS -> r.press();
            case MORGUE -> r.morgue();
            default -> r.office(Obj.DEPT_SIGN_DETECTIVES, Obj.WHITEBOARD);
        };
        if (k >= 0 && k != AIR) return k;
        if (fy == b.fh - 1) return r.lamp();
        return AIR;
    }

    /**
     * 한 방 안의 좌표: 긴 축 p (0..P-1, p = P-1 쪽 끝에 문) · 짧은 축 q (0..Q-1).
     * 깊은 방(n ≥ L): p = uu(창가 → 복도), q = lz(먼 끝 → 문 끝). 넓은 방: p = lz, q = uu. 방향: Pp/Pm = p 증가/감소 쪽, Qp/Qm.
     */
    static final class R {
        final CityBuild.Bldg b; final CityBuild.Unit u; final int x, y, z, fy, uu, n, L, lz, oy, P, Q, p, q, qDoor, Pp, Pm, Qp, Qm, qm;
        final boolean deep;
        R(CityBuild.Bldg b, CityBuild.Unit u, int x, int y, int z, int fy, int uu, int n, int toward) {
            this.b = b; this.u = u; this.x = x; this.y = y; this.z = z; this.fy = fy; this.uu = uu; this.n = n;
            L = u.zb - u.za + 1; lz = Math.abs(z - u.farZ); oy = y - fy + 1;
            int C = u.side == 0 ? 1 : 3, F = (C + 2) & 3, IN = (toward + 2) & 3, OUT = toward;   // toward = 문 끝 → 먼 끝
            deep = n >= L;
            int ldoor = Math.abs(u.door - u.farZ);
            if (deep) { P = n; Q = L; p = uu; q = lz; Pp = C; Pm = F; Qp = IN; Qm = OUT; qDoor = ldoor; }
            else { P = L; Q = n; p = lz; q = uu; Pp = IN; Pm = OUT; Qp = C; Qm = F; qDoor = n - 1; }
            qm = Q / 2;
        }
        int UU(int pp, int qq) { return deep ? pp : qq; }
        int LZ(int pp, int qq) { return deep ? qq : pp; }
        int X(int uq) { return u.side == 0 ? u.xa + uq : u.xb - uq; }
        int Z(int lq) { return u.farZ < u.nearZ ? u.farZ + lq : u.farZ - lq; }
        /** 문 앞 통로 (문 칸 · 문에서 방 안으로 두 칸) · 복도 쪽 끝 줄 */
        boolean path() { return z == u.door && uu >= n - 3 || uu == n - 1; }
        /** 오브젝트 k 를 방 좌표 (p pa..pb, q qa..qb) 직사각형에 맞춰 놓았을 때 이 칸의 부품 (아니면 -1) */
        short obj(Obj.Kind k, int f, int pa, int pb, int qa, int qb) { return obj(k, f, pa, pb, qa, qb, oy); }
        short obj(Obj.Kind k, int f, int pa, int pb, int qa, int qb, int oyy) {
            int xa = X(UU(pa, qa)), xb = X(UU(pb, qb)), za = Z(LZ(pa, qa)), zb = Z(LZ(pb, qb));
            return fit(k, f, Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb), oyy, x, y, z);
        }
        short one(Obj.Kind k, int f) { short s = Obj.cell(k, f, x, oy, z, x, y, z); return s < 0 ? AIR : s; }
        short low(short s) { return fy == 1 ? s : AIR; }
        short or(short a, short bb) { return a >= 0 ? a : bb; }
        short lamp() {
            if (!(q == qm && p % 4 == 2)) return AIR;
            return (Noise.rnd(x, y, z, 1680) < (b.intact ? 0.6 : 0.25) ? CEIL_LIT : CEIL)[0];
        }
        /** 천장에 매단 부서 표지판 (문 쪽, 맨 위 칸, 2칸이 p 방향) */
        short sign(Obj.Kind k) {
            if (fy != b.fh - 1 || P < 6) return -1;
            return obj(k, Qp, P - 4, P - 3, qm, qm, y);
        }

        // ---------------------------------------------------------------- 형사과 · 강력팀 · 사건 전담반: 칸막이 책상 무리 + 긴 벽 상황판 · 서류장
        short office(Obj.Kind signK, Obj.Kind board) {
            short s = sign(signK); if (s >= 0) return s;
            if (path() || p >= P - 2) return AIR;
            if (q == 0) {                                                            // 긴 벽: 상황판(2칸) · 서류장 · 책장
                if (P >= 6) { short w = obj(board, Qp, 1, 2, 0, 0); if (w >= 0) return w; }
                if (p == 0) return AIR;
                return p % 3 == 0 && fy <= 3 ? one(Obj.BOOK_SHELF, Qp) : low(FILING[Qp]);
            }
            if (p == 0 || p % 4 == 0) return AIR;                                    // 창가 · 건너는 통로
            int r = (q - 1) % 4;
            return switch (r) {
                case 0 -> low(OCHAIR[Qp]);
                case 1 -> one(Obj.CUBICLE_DESK, Qm);
                case 2 -> q + 1 < Q ? one(Obj.CUBICLE_DESK, Qp) : AIR;
                default -> low(OCHAIR[Qm]);
            };
        }

        // ---------------------------------------------------------------- 증거 보관실: 문 쪽 접수 창구(카운터 + 위 유리), 안쪽 벽 번호 보관함 · 금속 선반 줄
        short evidence() {
            short s = sign(Obj.DEPT_SIGN_EVIDENCE); if (s >= 0) return s;
            int desk = Math.max(2, P - 3);
            if (p == desk) {
                if (q == Q - 1 || path()) return AIR;                                 // 직원 출입 틈
                if (fy == 1) return q == 1 ? or(obj(Obj.GEAR_TABLE, Pp, desk, desk, 1, 1), QUARTZ_TOP) : QUARTZ_TOP;
                return GLASS_PANE;
            }
            if (p > desk || path()) return AIR;
            if (q == 0 && p >= 1) return one(Obj.EVIDENCE_LOCKER, Qp);
            if (p == 0) return q < Q - 1 ? one(Obj.EVIDENCE_LOCKER, Pp) : AIR;
            if (q % 2 == 0 && q <= Q - 2 && p >= 2 && p <= desk - 2) return fy <= 2 ? MSHELF[Qp] : AIR;
            return AIR;
        }

        // ---------------------------------------------------------------- 취조실: 가운데 매직미러 벽(검은 유리, 끝에 문 틈) — 창 쪽 = 조사실, 문 쪽 = 관찰실
        short interrogation() {
            int wall = Math.max(3, P / 2);
            if (p == wall) return q == Q - 1 && fy <= 2 ? AIR : GLASS_TINT;
            if (p < wall) {
                int t = Math.max(1, wall / 2);
                if (q == qm && p == t) return low(DARK_TOP);
                if (q == qm && p == t - 1) return low(OCHAIR[Pp]);
                if (q == qm && p == t + 1) return low(OCHAIR[Pm]);
                if (p == 0 && q == 0) return one(Obj.CAMERA_TRIPOD, Pp);
                return AIR;
            }
            if (path()) return AIR;
            if (Q >= 3) { short d = obj(Obj.OBSERVATION_DESK, Pp, wall + 1, wall + 1, 0, 1); if (d >= 0) return d; }
            if (p == wall + 2 && q == 0) return low(OCHAIR[Pm]);
            return AIR;
        }

        // ---------------------------------------------------------------- 장비실: 한쪽 벽 전기 충격기 충전대 · 공구함, 맞은편 보관함, 가운데 압수 장비 탁자 · 긴 의자
        short gear() {
            if (path() || p >= P - 2) return AIR;
            if (q == 0 && p >= 1) return p % 2 == 1 ? one(Obj.STUN_RACK, Qp) : low(TOOL[Qp]);
            if (q == Q - 1 && p >= 1 && Q >= 3) return one(Obj.EVIDENCE_LOCKER, Qm);
            if (q == qm && p >= 2 && p <= P - 4) return p % 3 == 2 ? one(Obj.GEAR_TABLE, Qp) : p % 3 == 0 ? low(STONE_SLAB) : AIR;
            return AIR;
        }

        // ---------------------------------------------------------------- 서장실: 창 쪽 끝 족자 · 깃발 둘 · 책장, 큰 책상(문 쪽을 봄) · 의자, 소파 묶음
        short chief() {
            if (path()) return AIR;
            int c0 = Math.max(0, qm - 1);
            if (p == 0) {
                if (q == qm && fy >= 2) return or(obj(Obj.CALLIGRAPHY_FRAME, Pp, 0, 0, qm, qm, oy + 1), AIR);   // 족자 (책상 뒤 벽)
                if (q == qm) return AIR;
                if (q == 0) return one(Obj.POLICE_FLAG, Pp);
                if (q == Q - 1) return one(Obj.CITY_FLAG, Pp);
                return one(Obj.BOOK_SHELF, Pp);
            }
            if (p == 1) return q == qm ? low(OCHAIR[Pp]) : AIR;
            if (p == 2 && Q >= 3) { short d = obj(Obj.CHIEF_DESK, Pp, 2, 2, c0, c0 + 1); if (d >= 0) return d; }
            if (p >= 5 && p <= 7 && P >= 10) {                                       // 소파 묶음
                if (q == 0) return low(SOFA[Qp]);
                if (q == 1 && p == 6) return low(COFFEE_TABLE[0]);
                if (q == 2 && p == 6 && Q >= 4) return low(OCHAIR[Qm]);
            }
            if (q == Q - 1 && p >= 5 && p <= P - 3 && p % 2 == 1) return one(Obj.BOOK_SHELF, Qm);
            return AIR;
        }

        // ---------------------------------------------------------------- 간부 회의실: ㄷ자 회의 책상(노트북 · 마이크 · 생수) + 의자, 창 쪽 끝 깃발 둘
        short conference() {
            if (path() || p >= P - 2) return AIR;
            if (p == 0) {
                if (q == 0) return one(Obj.POLICE_FLAG, Pp);
                if (q == Q - 1) return one(Obj.CITY_FLAG, Pp);
                return q >= 1 && q <= Q - 2 ? low(OCHAIR[Pp]) : AIR;                    // 머리 쪽 의자
            }
            if (Q < 4) return AIR;
            if (p == 1) return q >= 1 && q <= Q - 2 ? one(Obj.CONFERENCE_DESK, Pp) : AIR;   // 머리 줄
            if (p <= P - 4) {
                if (q == 1) return one(Obj.CONFERENCE_DESK, Qp);                     // 양쪽 줄 (서로 마주 봄)
                if (q == Q - 2) return one(Obj.CONFERENCE_DESK, Qm);
                if (q == 0) return low(OCHAIR[Qp]);
                if (q == Q - 1) return low(OCHAIR[Qm]);
            }
            return AIR;
        }

        // ---------------------------------------------------------------- 기자 회견장: 창 쪽 끝 문장 · 깃발, 연단(문 쪽을 봄), 기자석 줄 · 뒤 삼각대 카메라
        short press() {
            short s = sign(Obj.DEPT_SIGN_PRESS); if (s >= 0) return s;
            if (path()) return AIR;
            if (p == 0) {
                if (Q >= 5) { short e = obj(Obj.EMBLEM_POLICE_M, Pp, 0, 0, qm - 1, qm + 1); if (e >= 0) return e; }
                if (q == 0) return one(Obj.POLICE_FLAG, Pp);
                if (q == Q - 1) return one(Obj.CITY_FLAG, Pp);
                return AIR;
            }
            if (p == 1) return q == qm ? one(Obj.PRESS_PODIUM, Pp) : AIR;
            if (p >= 3 && p <= P - 4 && q != qm) return (p - 3) % 2 == 0 ? one(Obj.PRESS_DESK, Pp) : low(OCHAIR[Pm]);
            if (p == P - 3 && (q == 0 || q == Q - 1)) return one(Obj.CAMERA_TRIPOD, Pm);
            return AIR;
        }

        // ---------------------------------------------------------------- 영안실: 긴 벽 · 창 쪽 벽 시신 냉장칸, 가운데 부검대(시트 덮인 시신) · 링거대, 세면대
        short morgue() {
            if (path() || p >= P - 2) return AIR;
            if (q == 0 || p == 0) return q == Q - 1 ? AIR : one(Obj.MORGUE_DRAWERS, q == 0 ? Qp : Pp);
            if (q == qm && (p == 2 || p == 3) && Q >= 3) return or(obj(Obj.AUTOPSY_TABLE, Pp, 2, 3, qm, qm), AIR);
            if (q == qm + 1 && p == 2 && qm + 1 < Q) return one(Obj.IV_STAND, Qm);
            if (q == Q - 1 && p == 1 && fy == 1) return SINK;
            return AIR;
        }
    }

    // ================================================================ 1층
    /**
     * 1층 서쪽(x < c-1): 유치장 — 복도 쪽 쇠창살(x = c-2), 4칸마다 칸막이 창살, 칸마다 창가 침상(2칸) · 구석 변기, 칸 가운데 창살 문(열린 곳 몇 개).
     * 맨 앞 칸(z0+1..z0+3)은 면회실: 창살 자리에 면회 창구 둘. 반환 -1 = 이 칸은 처리 안 함
     */
    static short holding(CityBuild.Bldg b, int x, int y, int z, int fy) {
        int c = b.c, oy = y - fy + 1;
        int cz = Math.floorMod(z - b.z0, 4);
        boolean visit = z - b.z0 <= 3;
        if (x == c - 2 && visit && (cz == 1 || cz == 2)) { short k = Obj.cell(Obj.VISIT_BOOTH, 1, x, oy, z, x, y, z); return k < 0 ? AIR : k; }   // 면회 창구 (복도 쪽을 봄, 3칸 높이)
        if (fy >= b.fh - 1) {
            if (x == b.x0 + 2 && cz == 2) return (Noise.rnd(x, y, z, 1681) < 0.5 ? CEIL_LIT : CEIL)[0];
            return x == c - 2 || cz == 0 ? IRON_BARS : AIR;
        }
        if (x == c - 2) {                                                           // 복도 쪽 앞면
            if (visit) return cz == 3 && fy <= 2 ? AIR : IRON_BARS;                 // 면회실 출입
            return cz == 2 && fy <= 2 && Noise.rnd(x, 1, z, 960) < 0.4 ? AIR : IRON_BARS;   // 창살 문 (몇 개는 열려 있음)
        }
        if (cz == 0) return IRON_BARS;                                              // 칸막이 창살
        if (visit) return x == c - 3 && cz <= 2 && fy == 1 ? OCHAIR[1] : AIR;        // 면회실 안쪽 의자 (유리 너머 복도를 봄)
        if (x == b.x0 + 1 && (cz == 1 || cz == 2)) { short k = Obj.cell(Obj.CELL_BUNK, 0, x, oy, z - cz + 1, x, y, z); return k < 0 ? AIR : k; }   // 창가 침상 (2칸)
        if (x == b.x0 + 1 && cz == 3) { short k = Obj.cell(Obj.CELL_TOILET, 1, x, oy, z, x, y, z); return k < 0 ? AIR : k; }
        return AIR;
    }

    /** 직사각형 (x0..x1, z0..z1) 을 정확히 덮는 원점으로 놓았을 때 이 칸의 부품 (아니면 -1) */
    static short fit(Obj.Kind k, int f, int x0, int z0, int x1, int z1, int oy, int x, int y, int z) {
        if (x < x0 || x > x1 || z < z0 || z > z1) return -1;
        for (int ox : new int[]{x0, x1}) for (int oz : new int[]{z0, z1}) {
            boolean all = true;
            for (int qx = x0; qx <= x1 && all; qx++) for (int qz = z0; qz <= z1 && all; qz++) if (!Obj.covers(k, f, ox, oz, qx, qz)) all = false;
            if (all) return Obj.cell(k, f, ox, oy, oz, x, y, z);
        }
        return -1;
    }

    /** 1층 로비 덧붙임: 민원 데스크 양옆 깃발, 유치장을 보는 감시 데스크 · 의자, 유치장 표지판. 반환 -1 = 처리 안 함 */
    static short lobby(CityBuild.Bldg b, int x, int y, int z, int fy) {
        int c = b.c, oy = y - fy + 1;
        if (z == b.z0 + 2 && (x == c + 2 || x == c + 7) && x < b.x1 - 2) {          // 민원 데스크(z0+3, c+3..c+6) 양옆 깃발
            short k = Obj.cell(x == c + 2 ? Obj.POLICE_FLAG : Obj.CITY_FLAG, 2, x, oy, z, x, y, z);
            return k < 0 ? -1 : k;
        }
        int dz = b.z1 - 5;
        if (dz > b.zm + 5) {
            short k = fit(Obj.CUSTODY_DESK, 3, c + 3, dz - 1, c + 3, dz, oy, x, y, z);       // 감시 데스크 (서쪽 유치장을 봄)
            if (k >= 0) return k;
            if (x == c + 4 && z == dz && fy == 1) return OCHAIR[3];
        }
        if (x == c - 1 && fy == b.fh - 1) {                                           // 유치장 앞 천장 표지판 (2칸, 복도를 봄)
            short k = fit(Obj.DEPT_SIGN_HOLDING, 1, c - 1, b.z0 + 5, c - 1, b.z0 + 6, y, x, y, z);
            if (k >= 0) return k;
        }
        return -1;
    }
}

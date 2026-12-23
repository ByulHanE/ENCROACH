package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #203 → #205 민트숲약국 확장판 1.5배 (28×21 · 층고 5) — 편의점 필지 일부를 이 약국으로 바꿈 (필지가 길 쪽으로 30×25 이상일 때).
 * 도면: tools/reference/expanded15/민트숲약국_확장판. 도면 남쪽(z20) = 큰길 쇼윈도, 서쪽(x0) = 옆길 쇼윈도. 칸 · 오브젝트는 PlanData.PHARM.
 * 필지에서는 편의점과 같은 방향 틀(Facility.storeRot)을 쓰고 도면 남쪽이 길을 보게 180° 돌려 놓음 (앞 보도 3칸).
 * 높이: 바닥 y0, 매장 y1–5, 천장 y6 (판 조명), 지붕 y6 + 파라펫 y7. 간판 띠 = 남쪽 · 서쪽 벽 위 y6–7 (청록), 간판은 그 바깥면.
 */
public final class MintPharmacy {
    private MintPharmacy() {}
    static final int G = CityPlan.GROUND, PW = 28, PD = 21, M = 3, H = 10, FRONT = 3;
    static final int N = 0, E = 1, S = 2, WE = 3;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    public static boolean pick(Lot L) { return Noise.rnd(L.x0, L.z0, L.key, 1820) < 0.3; }
    public static boolean fits(Lot L) { Facility.Rot R = Facility.storeRot(L); return R.W >= PW + 2 && R.D >= PD + FRONT + 1; }

    public static void column(int x, int z, Lot L, short[] col) {
        Facility.Rot R = Facility.storeRot(L);
        int cx = R.cx(x, z), cz = R.cz(x, z), bx0 = (R.W - PW) / 2;
        int px = PW - 1 - (cx - bx0), pz = PD - 1 - (cz - FRONT);
        set(col, G, cz < FRONT ? SIDEWALK : GRASS);
        for (int y = G + 1; y <= G + H; y++) set(col, y, AIR);
        if (px < -M || px >= PW + M || pz < -M || pz >= PD + M) return;
        boolean intact = Facility.ok(L.x0, L.z0);
        PlanHouse.T t = tpl((2 + R.rot) & 3);
        for (int y = 0; y < H; y++) {
            short v = t.g(px, y, pz);
            if (v < 0) continue;
            if (!intact && (v == PANE_CLEAR[0] || v == PANE_CLEAR[1]) && Noise.rnd(x, y, z, 1821) < 0.35) v = AIR;
            set(col, G + y, v);
        }
    }

    private static final PlanHouse.T[] TPL = new PlanHouse.T[4];
    static PlanHouse.T tpl(int q) {
        PlanHouse.T t = TPL[q & 3];
        if (t == null) synchronized (MintPharmacy.class) { if (TPL[q & 3] == null) TPL[q & 3] = PlanHouse.build(spec(), q & 3, H - 1, M); t = TPL[q & 3]; }
        return t;
    }

    static PlanHouse.Spec spec() {
        PlanHouse.Spec sp = new PlanHouse.Spec() {
            @Override void extra(PlanHouse.T t) { decorate(t); }
        }.floors(PlanData.PHARM_F);
        sp.objs = PlanData.PHARM_O;
        sp.wallExt = CYAN_TC; sp.wallInt = CONC_W; sp.pillar = CONC_G; sp.lintel = CONC_W; sp.found = CONC_G;
        sp.roof = STONE_SLAB; sp.parapet = CONC_W; sp.slab = SMOOTH_STONE_B;
        sp.floorMat.put('L', CONC_W); sp.floorMat.put('V', CONC_W);
        return sp;
    }

    static void decorate(PlanHouse.T t) {
        // 바닥: 밝은 회색 타일 (흰 콘크리트 · 방해석 2칸 바둑판) · 앞 보도
        for (int x = 1; x < PW - 1; x++) for (int z = 1; z < PD - 1; z++)
            if (t.g(x, 0, z) == CONC_W && ((x >> 1) + (z >> 1) & 1) == 1) t.s(x, 0, z, CALCITE);
        for (int x = -M; x < PW + M; x++) for (int z = PD; z < PD + M; z++) t.s(x, 0, z, SIDEWALK);
        // 간판 띠: 남쪽 · 서쪽 벽 위 (지붕 가장자리 y6 + 파라펫 y7) 청록 콘크리트
        for (int x = 0; x < PW; x++) { t.s(x, 6, PD - 1, CONC_CYAN); t.s(x, 7, PD - 1, CONC_CYAN); }
        for (int z = 0; z < PD; z++) { t.s(0, 6, z, CONC_CYAN); t.s(0, 7, z, CONC_CYAN); }
        // 남쪽 메인 간판 (왼쪽 쇼윈도 위) + 로고 · 오른쪽 쇼윈도 위 간판 하나 더
        t.obj(Obj.MINTFOREST_EMBLEM, S, 2, PD, 3, PD, 6);
        t.obj(Obj.MINTFOREST_SIGN, S, 5, PD, 10, PD, 6);
        t.obj(Obj.MINTFOREST_SIGN, S, 19, PD, 24, PD, 6);
        // 서쪽 보조 간판 (옆길) + 로고
        t.obj(Obj.MINTFOREST_SIGN, WE, -1, 2, -1, 7, 6);
        t.obj(Obj.MINTFOREST_EMBLEM, WE, -1, 15, -1, 16, 6);
        // 남서 모서리 '약' 돌출 간판 (남 · 서 양쪽에서 보임)
        t.obj1(Obj.YAK_SIGN, WE, -1, PD - 2, 4);
        // 실내 로고: 조제실 아치(x21) 옆 칸막이 벽 앞, 매장(남)을 봄
        t.obj(Obj.MINTFOREST_EMBLEM, S, 23, 10, 24, 10, 3);
        // 약사 면허 · 사업자등록증 액자: 약사용 서랍장(x8–12, y1–3) 위 북쪽 벽
        t.obj(Obj.LICENSE_FRAMES, S, 9, 1, 10, 1, 4);
        // 앞 보도: 화분 · 입간판
        t.s(10, 1, PD + 1, t.dir(PLANTER_BOX, S)); t.s(19, 1, PD + 1, t.dir(PLANTER_BOX, S)); t.s(17, 1, PD + 2, t.dir(A_FRAME_SIGN, S));
    }
}

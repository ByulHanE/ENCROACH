package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Lot;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #205 김제 110평 모던 단독주택 확장판 1.5배 (70×35 · 2층) — Estate 필지의 세 번째 양식 (넓은 필지 74×40 이상, 정면 = 남쪽, 돌리지 않음).
 * 칸 · 오브젝트 = PlanData.GIMJE (tools/plans). 회백색 · 베이지 롱브릭(돌 벽돌 · 진흙 벽돌 가로 줄무늬) · 평지붕 얇은 처마 · 서쪽 2대 차고(진회색 셔터) ·
 * 남쪽 긴 데크 · 2층 남쪽 테라스 카페(포치2) · 동쪽 2층 유리 난간 테라스 · 거실 오픈 천장(2층 바닥 없음) + 샹들리에.
 * 높이: 바닥 y0, 1층 y1–6, 2층 바닥 y7 · y8–13, 지붕 y14 + 처마 띠. 도면: tools/reference/expanded15/김제_110평_단독주택_확장판
 */
public final class GimjeHouse {
    private GimjeHouse() {}
    static final int G = CityPlan.GROUND, H = 17, BW = 70, BD = 35, M = 2;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    static boolean fits(Lot L) { return L.x1 - L.x0 >= BW + 4 && L.z1 - L.z0 >= BD + 5; }

    static void draw(Lot L, int x, int z, short[] col) {
        int W = L.x1 - L.x0, D = L.z1 - L.z0;
        int bx0 = L.x0 + (W - BW) / 2, bz0 = L.z1 - BD - Math.max(3, Math.min(8, D - BD - 2));
        boolean intact = Noise.rnd(L.key, 6, 9, 1770) < CityBuild.INTACT;
        set(col, G, GRASS);
        for (int y = G + 1; y <= G + H; y++) set(col, y, AIR);
        int i = x - bx0, j = z - bz0;
        boolean edge = x == L.x0 || x == L.x1 - 1 || z == L.z0 || z == L.z1 - 1;
        int gate = bx0 + 8;                                                     // 대문 = 차고 앞 진입로
        if (edge && !(z == L.z1 - 1 && x >= bx0 + 1 && x <= bx0 + 14)) {        // 낮은 돌담 + 남쪽 진입로 열림
            set(col, G + 1, Noise.rnd(x, 1, z, 1771) < 0.2 ? MOSSY_BRICK : STONEBRICK);
            if (z != L.z1 - 1) set(col, G + 2, SB_SLAB);
        } else if (j >= BD && i >= 1 && i <= 14) set(col, G, POL_ANDESITE);      // 차고 앞 진입로
        else if (j >= BD && Math.abs(x - (bx0 + 38)) <= 1) set(col, G, SIDEWALK); // 판석 길 (마당 → 데크)
        else if (Noise.rnd(x, 5, z, 1772) < (intact ? 0.03 : 0.12)) set(col, G + 1, SHORT_GRASS);
        if (i >= -M && i < BW + M && j >= -M && j < BD + M) for (int y = 0; y < H; y++) {
            short v = T.g(i, y, j);
            if (v < 0) continue;
            if (!intact && (v == PANE_CLEAR[0] || v == PANE_CLEAR[1]) && Noise.rnd(x, y, z, 1773) < 0.3) v = AIR;
            set(col, G + y, v);
        }
        Estate.trees2(new int[][]{{L.x0 + 3, L.z1 - 3}, {L.x1 - 4, L.z0 + 3}, {L.x0 + 3, L.z0 + 3}},
                new int[][]{{L.x1 - 4, L.z1 - 3}, {bx0 + 30, L.z1 - 2}}, x, z, col);
    }

    static final PlanHouse.T T = PlanHouse.build(spec(), 0, H - 1, M);
    static PlanHouse.Spec spec() {
        PlanHouse.Spec sp = new PlanHouse.Spec() {
            @Override void extra(PlanHouse.T t) { longBrick(t); }
        }.floors(PlanData.GIMJE_F);
        sp.objs = PlanData.GIMJE_O;
        sp.wallExt = STONEBRICK; sp.wallInt = CONC_W; sp.pillar = POL_ANDESITE; sp.lintel = POL_ANDESITE; sp.found = POL_ANDESITE;
        sp.shutter = POL_DEEPSLATE; sp.roof = SMOOTH_STONE_B; sp.parapet = POL_ANDESITE; sp.lowRoof = SMOOTH_STONE_B;
        sp.deck = SPRUCE_PLANKS; sp.terrace = SPRUCE_PLANKS;
        sp.floorMat.put('L', CALCITE); sp.floorMat.put('C', POL_ANDESITE); sp.floorMat.put('W', SMOOTH_STONE_B);
        sp.floorMat.put('B', OAK_PLANKS); sp.floorMat.put('s', OAK_PLANKS);
        return sp;
    }
    /** 롱브릭: 바깥 벽 돌 벽돌 · 진흙 벽돌을 한 줄씩 번갈아 (가로 줄무늬) */
    static void longBrick(PlanHouse.T t) {
        for (int x = 0; x < BW; x++) for (int z = 0; z < BD; z++) for (int y = 1; y < H; y++)
            if (t.g(x, y, z) == STONEBRICK) t.s(x, y, z, (y & 1) == 0 ? MUD_BRICKS : STONEBRICK);
    }
}

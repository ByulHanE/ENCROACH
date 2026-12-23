package com.example.encroach.world.city;

import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Highways;
import com.example.encroach.world.geo.Places;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.encroach.world.city.Pal.*;

/**
 * 도시 밖 대형 산업단지 (요구 #185, 참고 tools/reference/factory/01 물류 단지 조감도).
 * 큰 도시(인구 2 이상)마다 하나 — 도시 둘레에서 평평하고 물 · 고속도로 · 다른 도시 · 공항이 없는 자리를 고름 (공항 고르는 방식과 같음).
 * 부지 = 담장 + 정문(도시 쪽 변 가운데) + 안쪽 둘레 도로 + 격자 도로, 필지 3 × 2 = 6 곳에 분야 6가지 공장이 하나씩 (회사는 단지마다 다름).
 * 정문 앞 산업단지 안내도 · 경비 초소, 정문 → 도시 관문까지 왕복 4차로 진입로.
 */
public final class IndustrialPark {
    private IndustrialPark() {}
    static final int MIN_Y = CityPlan.MIN_Y, G = CityPlan.GROUND;
    /** 필지 크기 · 도로 폭 · 칸 수 · 담장 여백 */
    public static final int PW = 150, PD = 112, R = 16, NX = 3, NZ = 2, O = 6, BLEND = 36;
    public static final int W = O * 2 + R + NX * (PW + R), D = O * 2 + R + NZ * (PD + R);
    /** 필지별 분야 (Brands.SECTOR): 자동차 · 철강 · 화학 · 식품 · 전자 · 제약 */
    static final int[] SECTORS = {0, 1, 2, 3, 4, 6};

    public static final class Site {
        public final Places.City c; public int x0, z0, A, gate; public boolean ok; public int[] owner = new int[NX * NZ];
        Highways.Link road;
        Site(Places.City c) { this.c = c; }
        /** 정문 바깥 한 칸 (gate: 0 북 1 동 2 남 3 서) */
        int gx() { return gate == 1 ? x0 + W : gate == 3 ? x0 - 1 : x0 + W / 2; }
        int gz() { return gate == 2 ? z0 + D : gate == 0 ? z0 - 1 : z0 + D / 2; }
    }
    static final Map<Integer, Site> SITES = new ConcurrentHashMap<>();
    static List<Places.City> BIG;
    static synchronized List<Places.City> big() {
        if (BIG == null) { List<Places.City> l = new ArrayList<>(); for (Places.City c : Places.CITIES) if (!c.town && c.pop >= 2) l.add(c); BIG = l; }
        return BIG;
    }
    static Site site(Places.City c) { return SITES.computeIfAbsent(c.id, k -> place(c)); }

    static Site place(Places.City c) {
        Site s = new Site(c);
        Continent.Info in = new Continent.Info();
        int[] hs = new int[1200];
        int[] dists = {c.radius + 900, c.radius + 1400, c.radius + 2100, c.radius + 3000};
        for (int relief : new int[]{26, 60}) for (int d : dists) for (int k = 0; k < 12; k++) {
            double a = k * Math.PI / 6 + 0.26 + (Noise.hash(c.id, k, 2, 2401) & 7) * 0.05;
            int cx = c.x + (int) (Math.cos(a) * d), cz = c.z + (int) (Math.sin(a) * d);
            s.x0 = cx - W / 2; s.z0 = cz - D / 2;
            int n = 0, lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; boolean ok = true;
            for (int x = s.x0 - BLEND - 40; x <= s.x0 + W + BLEND + 40 && ok; x += 24) for (int z = s.z0 - BLEND - 40; z <= s.z0 + D + BLEND + 40; z += 24) {
                if (Places.settlement(x, z) != null || Highways.near(x, z) != null || Airport.near(x, z) != null) { ok = false; break; }
                Continent.info(x, z, in);
                if (in.water != Integer.MIN_VALUE) { ok = false; break; }
                if (n < hs.length) hs[n++] = in.ground;
                lo = Math.min(lo, in.ground); hi = Math.max(hi, in.ground);
                if (hi - lo > relief) { ok = false; break; }
            }
            if (!ok) continue;
            java.util.Arrays.sort(hs, 0, n);
            s.A = Math.max(Continent.SEA + 3, hs[n / 2]);
            // 정문: 도시 쪽 변
            double dx = c.x - cx, dz = c.z - cz;
            s.gate = Math.abs(dx) * D > Math.abs(dz) * W ? (dx > 0 ? 1 : 3) : (dz > 0 ? 2 : 0);
            // 회사: 분야마다 그 분야 회사 중 하나 (단지마다 다르게)
            for (int i = 0; i < SECTORS.length; i++) {
                List<Integer> ms = new ArrayList<>();
                for (int m : Brands.MAKERS) if (Brands.SECTOR[m] == SECTORS[i]) ms.add(m);
                int slot = Math.floorMod(Noise.hash(c.id, i, 3, 2402), SECTORS.length);   // 필지 자리도 섞음
                while (s.owner[slot] != 0 && slot != -1) slot = (slot + 1) % SECTORS.length;
                s.owner[slot] = ms.get(Math.floorMod(Noise.hash(c.id, i, 4, 2403), ms.size())) + 1;   // +1: 0 = 빈 자리
            }
            for (int i = 0; i < s.owner.length; i++) s.owner[i]--;
            s.ok = true;
            double px = s.gx() + 0.5, pz = s.gz() + 0.5;
            double ox = px - c.x, oz = pz - c.z, ol = Math.hypot(ox, oz);
            double[] gw = TownGen.gateway(c, ox / ol, oz / ol);
            if (gw != null) {
                int ddx = s.gate == 1 ? 1 : s.gate == 3 ? -1 : 0, ddz = s.gate == 2 ? 1 : s.gate == 0 ? -1 : 0;
                s.road = Highways.curve(gw, px, pz, ddx, ddz, s.A, 0.35);
            }
            return s;
        }
        return s;
    }

    public static Highways.Link roadLink(Places.City c) {
        if (c.town || c.pop < 2) return null;
        Site s = site(c);
        return s.ok ? s.road : null;
    }

    /** 이 도시에 도시 밖 산업단지가 있는지 (요구 #186 시작 지도) */
    public static boolean hasSite(Places.City c) { return !c.town && c.pop >= 2 && site(c).ok; }
    public static Site near(int x, int z) {
        for (Places.City c : big()) {
            if (Math.abs(x - c.x) > c.radius + 3600 || Math.abs(z - c.z) > c.radius + 3600) continue;
            Site s = site(c);
            if (!s.ok) continue;
            if (x >= s.x0 - BLEND && x < s.x0 + W + BLEND && z >= s.z0 - BLEND && z < s.z0 + D + BLEND) return s;
        }
        return null;
    }
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    /** g = 자연 지표 높이. 반환: 새 지표 높이 */
    public static int column(int x, int z, short[] col, int g, Continent.Info nat) {
        Site s = near(x, z);
        if (s == null) return roads(x, z, col, g, nat);
        return columnIn(s, x, z, col, g, nat);
    }
    static int columnIn(Site s, int x, int z, short[] col, int g, Continent.Info nat) {
        int lx = x - s.x0, lz = z - s.z0, A = s.A;
        int edge = Math.min(Math.min(lx, W - 1 - lx), Math.min(lz, D - 1 - lz));
        int tgt = edge < 0 ? (int) Math.round(Noise.lerp(g, A, Noise.smooth(-BLEND, 0, edge))) : A;
        if (tgt > g) { for (int y = g + 1; y < tgt; y++) set(col, y, y < tgt - 3 ? STONE : DIRT); }
        else if (tgt < g) for (int y = tgt + 1; y <= g + 2; y++) set(col, y, AIR);
        for (int y = tgt + 1; y <= tgt + 3; y++) if (col[y - MIN_Y] != AIR && col[y - MIN_Y] != WATER) set(col, y, AIR);
        set(col, tgt, GRASS);
        if (edge < 0) return nat == null ? tgt : roads(x, z, col, tgt, nat);
        set(col, A - 1, DIRT);
        // 정문 쪽 좌표: along = 정문 변을 따라, out = 바깥에서 안쪽으로
        int along = s.gate == 0 || s.gate == 2 ? lx : lz, alongLen = s.gate == 0 || s.gate == 2 ? W : D;
        int out = s.gate == 0 ? lz : s.gate == 2 ? D - 1 - lz : s.gate == 1 ? W - 1 - lx : lx;
        boolean gateBand = Math.abs(along - alongLen / 2) <= 7;
        if (edge <= 1) { set(col, A, gateBand && out <= 1 ? ASPHALT : GRASS); if (gateBand && out <= 1 && Math.abs(along - alongLen / 2) == 0) set(col, A, LINE_Y); return A; }
        if (edge == 2) {
            if (gateBand && out == 2) { set(col, A, ASPHALT); if (Math.abs(along - alongLen / 2) == 7) for (int y = A + 1; y <= A + 2; y++) set(col, y, CONC_LG); return A; }
            for (int y = A + 1; y <= A + 3; y++) set(col, y, CHAIN_LINK); set(col, A + 4, BARBED);
            return A;
        }
        if (edge < O) {                                                         // 담장 안 녹지 띠 + 정문 진입 · 안내도 · 초소
            set(col, A, GRASS);
            if (gateBand && out < O) { set(col, A, along == alongLen / 2 ? LINE_Y : ASPHALT); return A; }
            return A;
        }
        // 안: 도로 격자 + 필지
        int rx = lx - O, rz = lz - O, qx = Math.floorMod(rx, PW + R), qz = Math.floorMod(rz, PD + R);
        int i = Math.min(NX - 1, rx / (PW + R)), j = Math.min(NZ - 1, rz / (PD + R));
        boolean road = qx < R || qz < R || rx >= NX * (PW + R) || rz >= NZ * (PD + R);
        if (road) {
            short b = ASPHALT;
            boolean cx = qx < R && !(qz < R), cz = qz < R && !(qx < R);
            if (cx && qx == R / 2 && Math.floorMod(rz, 6) < 3 || cz && qz == R / 2 && Math.floorMod(rx, 6) < 3) b = LINE_Y;
            if (cx && (qx == 1 || qx == R - 2) || cz && (qz == 1 || qz == R - 2)) b = CONC_LG;              // 갓길 연석
            set(col, A, b);
            if ((cx && (qx == 0 || qx == R - 1) || cz && (qz == 0 || qz == R - 1)) && Math.floorMod(rx + rz, 28) == 0) {   // 가로등
                for (int y = A + 1; y <= A + 5; y++) set(col, y, IRON_BARS);
                set(col, A + 6, Noise.rnd(x, 1, z, 2404) < 0.4 ? SEA_LANTERN : CONC_G);
            }
            return A;
        }
        int px0 = s.x0 + O + i * (PW + R) + R, pz0 = s.z0 + O + j * (PD + R) + R;
        int owner = s.owner[j * NX + i];
        short[] tmp = TMP.get();
        java.util.Arrays.fill(tmp, (short) -1);
        FactoryGen.column(x, z, owner, px0 + 3, pz0 + 3, px0 + PW - 3, pz0 + PD - 3, tmp);
        int dy = A - G;
        for (int k = 0; k < tmp.length; k++) if (tmp[k] != -1) set(col, k + MIN_Y + dy, tmp[k]);
        return A;
    }
    static final ThreadLocal<short[]> TMP = ThreadLocal.withInitial(() -> new short[CityPlan.HEIGHT]);

    /** 진입로 (단지 밖 열) */
    static int roads(int x, int z, short[] col, int g, Continent.Info nat) {
        for (Places.City c : big()) {
            if (Math.abs(x - c.x) > c.radius + 3600 || Math.abs(z - c.z) > c.radius + 3600) continue;
            Site s = site(c);
            if (s.ok && s.road != null) g = Highways.linkCarve(s.road, x, z, col, g, nat);
        }
        return g;
    }
}

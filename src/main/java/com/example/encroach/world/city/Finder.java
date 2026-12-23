package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.city.TownGen.Fac;
import com.example.encroach.world.geo.Places;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 특별 건물 찾기 (/encroach find): 새솔빛여고 · 민트숲약국 · 정읍 단독주택(Estate) · 담양 다가구주택(MultiHouse).
 * 지형 생성과 같은 판정(블록 시설 · 필지 시설 · 저택 필지)을 그대로 따라가며 (x, z) 둘레를 훑음 — 청크를 만들지 않음.
 */
public final class Finder {
    private Finder() {}
    public enum Kind { SCHOOL, PHARMACY, JEONGEUP, DAMYANG }
    /** {x, z, 도시 id} — 건물 가운데 (학교는 본관 가운데) */
    public record Hit(int x, int z, String city) {}

    public static List<Hit> find(Kind kind, int cx, int cz, int radius, int max) {
        List<Hit> out = new ArrayList<>();
        Set<Long> seenBlock = new HashSet<>();
        for (int r = 0; r <= radius && out.size() < max * 4; r += 48) {                       // 가까운 곳부터 고리로
            for (int dx = -r; dx <= r; dx += 48) for (int dz = -r; dz <= r; dz += 48) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                int x = cx + dx, z = cz + dz;
                if (!TownGen.urbanAt(x, z)) continue;
                Places.City c = Places.settlement(x, z);
                if (c == null) continue;
                Urban.Ctx u = TownGen.ctx(c);
                Net.Pos p = Net.at(u.frame(), x, z, new Net.Pos());
                if (p.rx >= 0 || p.rz >= 0) continue;
                long bk = ((long) (c.town ? c.x * 31 + c.z : c.id) << 40) ^ ((long) (p.bx & 0xfffff) << 20) ^ (p.bz & 0xfffff);
                if (!seenBlock.add(bk)) continue;
                scanBlock(kind, c, u, p, out);
            }
        }
        out.sort((a, b) -> Double.compare(Math.hypot(a.x - cx, a.z - cz), Math.hypot(b.x - cx, b.z - cz)));
        return out.size() > max ? new ArrayList<>(out.subList(0, max)) : out;
    }

    static void scanBlock(Kind kind, Places.City c, Urban.Ctx u, Net.Pos p, List<Hit> out) {
        TownGen.Meta m = TownGen.meta(c);
        Urban.Z zone = Urban.blockZone(u, p);
        Fac bf = TownGen.blockFacOk(c, m, p, TownGen.tz(zone));
        String name = c.en == null || c.en.isEmpty() ? "?" : c.en;
        if (kind == Kind.SCHOOL) {
            if (bf == Fac.SCHOOL && Facility.girlsHigh(c, p.bx, p.bz, p.x0, p.z0, p.x1, p.z1))
                out.add(new Hit(GirlsHigh.ox(p.x0, p.x1) + 41, GirlsHigh.oz(p.z0) + 33, name));
            return;
        }
        if (bf != Fac.NONE) return;                                                           // 블록 시설이면 필지가 없음
        for (int row = 0; row < 2; row++) {
            int zz = row == 0 ? p.z0 : p.z1 - 1, x = p.x0;
            while (x < p.x1) {
                Lot L = Urban.lot(u, p, zone, x, zz);
                if (L == null) break;
                if (L.row == row) check(kind, c, u, p, L, zone, name, out);
                x = L.x1;
            }
        }
    }

    static void check(Kind kind, Places.City c, Urban.Ctx u, Net.Pos p, Lot L, Urban.Z zone, String name, List<Hit> out) {
        Fac lf = TownGen.lotFacOk(c, L, p, TownGen.tz(zone));
        int mx = (L.x0 + L.x1) / 2, mz = (L.z0 + L.z1) / 2;
        switch (kind) {
            case PHARMACY -> { if (lf == Fac.CONVENIENCE && MintPharmacy.fits(L) && MintPharmacy.pick(L)) out.add(new Hit(mx, mz, name)); }
            case JEONGEUP, DAMYANG -> {
                if (lf != Fac.NONE || !L.estate || L.x1 - L.x0 < Estate.MIN_W || L.z1 - L.z0 < Estate.MIN_D || !Urban.lotOk(u, L)) return;
                if (Estate.variant(L) == (kind == Kind.JEONGEUP ? 0 : 1)) out.add(new Hit(mx, mz, name));
            }
            default -> {}
        }
    }
}

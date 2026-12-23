"""확장판 도면(PNG) + 프롬프트 배치표 → world/city/PlanData.java (요구 #205)
도면 칸 색 → 글자, 배치표 줄 → 오브젝트 놓기 줄 (catalog.py 가 이름 → 오브젝트로 바꿈)."""
import sys, os, re, json
sys.path.insert(0, os.path.dirname(__file__))
from calib import load, calib
from census import cells
from catalog import resolve, UNMAPPED, GRID

SRC = "/home/claude/encroach/tools/reference/expanded15"
OUT = "/home/claude/encroach/src/main/java/com/example/encroach/world/city/PlanData.java"
COL = {"ffffff": " ", "8e8a82": "#", "9cd3ee": "g", "6b4a2b": "d", "3a3a38": "P", "4a4a48": "S", "f2e6c9": "a",
       "2f6f9e": "r", "c8a87a": "h", "e7e3d8": "m", "bfbebd": "s", "eee0cd": "t", "639922": "G", "ebeae5": "o",
       "dff1eb": "L", "ddf1ec": "L", "e2eefa": "B", "fbebd3": "C", "fae6c6": "E", "e7e6f8": "V", "e4e4e3": "W", "e2e2e1": "W"}
OBJC = {"c9a27e", "a9785a", "e3b23c", "b4b2a9", "202020", "5fb3d9", "7c9cc6", "d8c39d", "1f3a5f", "3a3a38", "fde07a"}
DIRS = {"북": 0, "동": 1, "남": 2, "서": 3}
LINE = re.compile(r"^- #(\S+) ([^:]+): x(-?\d+)(?:–(-?\d+))?, z(-?\d+)(?:–(-?\d+))?, y(\d+)(?:–(\d+))? / 크기 (\d+)×(\d+)×(\d+) / ([^/]+?) / ([^/]*?)(?: / (.*))?$")

def parse_objs(md):
    out = []; sec = ""
    for ln in open(md, encoding="utf-8"):
        if ln.startswith("```") and out: break                      # 첫 코드 블록(프롬프트)만
        if ln.startswith("■"): sec = ln.strip()
        m = LINE.match(ln.strip())
        if not m: continue
        oid, name, xa, xb, za, zb, ya, yb, sw, sd, sh, face, align, note = m.groups()
        xa, za, ya = int(xa), int(za), int(ya)
        xb = int(xb) if xb else xa; zb = int(zb) if zb else za; yb = int(yb) if yb else ya
        f = -1
        mm = re.search(r"(북|동|남|서)쪽을 바라봄", face) or re.search(r"머리 (북|동|남|서)", face)
        if mm: f = DIRS[mm.group(1)]
        out.append(dict(id=oid, name=name.strip(), x0=xa, x1=xb, z0=za, z1=zb, y0=ya, y1=yb, f=f, head="머리" in face, note=(note or "") + " " + align, sec=sec))
    return out

def grid(png, W, D, objs, yrange, secre=None):
    im = load(png); (x0, c, _), (y0, _, _) = calib(im)
    cs = cells(im, x0, c, W, y0, D)
    g = [[" "] * W for _ in range(D)]; unk = {}
    occ = set()
    for o in objs:
        if yrange[0] <= o["y0"] <= yrange[1] and (secre is None or re.search(secre, o["sec"])):
            for x in range(o["x0"], o["x1"] + 1):
                for z in range(o["z0"], o["z1"] + 1): occ.add((x, z))
    for (x, z), col in cs.items():
        h = "".join("%02x" % int(v) for v in col)
        if (x, z) in occ or h in OBJC and h not in COL: g[z][x] = "?"; continue
        ch = COL.get(h)
        if ch is None: unk[h] = unk.get(h, 0) + 1; ch = "?"
        g[z][x] = ch
    # 오브젝트 칸 → 가까운 방 글자
    for _ in range(40):
        ch = False
        for z in range(D):
            for x in range(W):
                if g[z][x] != "?": continue
                for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, zz = x + dx, z + dz
                    if 0 <= xx < W and 0 <= zz < D and g[zz][xx] not in "?#gdPSarhm ":
                        g[z][x] = g[zz][xx]; ch = True; break
        if not ch: break
    for z in range(D):
        for x in range(W):
            if g[z][x] == "?": g[z][x] = "L"
    # 정리: 글자 · 번호 때문에 잘못 읽힌 외딴 칸 (네 이웃 중 3개 이상이 같은 글자면 그 글자로) · 벽에 안 붙은 문 칸 → 이웃 바닥
    for _ in range(2):
        for z in range(D):
            for x in range(W):
                nb = [g[zz][xx] for xx, zz in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)) if 0 <= xx < W and 0 <= zz < D]
                c = g[z][x]
                best = max(set(nb), key=nb.count) if nb else c
                if c not in "#gdPSm" and best != c and nb.count(best) >= 3 and best not in "#gdPSm": g[z][x] = best
                elif c == "d" and not any(n in "#gPmd" for n in nb): g[z][x] = best if best != "d" else "t"
    return ["".join(r) for r in g], unk

def jstr(s): return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('\n', '\\n') + '"'

def convert(B):
    md = f"{SRC}/{B['dir']}/프롬프트.md"
    objs = parse_objs(md)
    if B.get("sec"): objs = [o for o in objs if re.search(B["sec"], o["sec"])]
    if B.get("nsec"): objs = [o for o in objs if not re.search(B["nsec"], o["sec"])]
    floors = []
    GRID[B["key"]] = {}
    for (png, base, h, W, D) in B["floors"]:
        rows, unk = grid(f"{SRC}/{B['dir']}/도면/{png}", W, D, objs, (base, base + h))
        if unk: print("  ! 모르는 색", png, unk)
        floors.append((base, h, W, D, rows))
        for y in range(base, base + h + 1): GRID[B["key"]][y] = rows
    place = []
    import catalog; catalog.OBJS[:] = objs
    for o in objs:
        for p in resolve(B["key"], o): place.append(p)
    return floors, place, objs

if __name__ == "__main__":
    from buildings import BUILDINGS
    java = ["package com.example.encroach.world.city;", "",
            "/** 자동 생성 (tools/plans/convert.py, 요구 #205 확장판 도면): 층 칸 글자 + 오브젝트 놓기 줄 — 직접 고치지 말 것 */",
            "final class PlanData {", "    private PlanData() {}"]
    report = {}
    for B in BUILDINGS:
        floors, place, objs = convert(B)
        java.append(f"    // {B['key']}: {B['dir']}")
        fl = []
        for base, h, W, D, rows in floors:
            fl.append(jstr(f"{base} {h} {W} {D}\n" + "\n".join(rows)))
        java.append(f"    static final String[] {B['key']}_F = {{\n        " + ",\n        ".join(fl) + "};")
        body = "\n".join(" ".join(map(str, p)) for p in place)
        chunks = [body[i:i + 30000] for i in range(0, len(body), 30000)] or [""]
        java.append(f"    static final String {B['key']}_O = " + " + ".join(jstr(c) for c in chunks) + ";")
        report[B["key"]] = (len(objs), len(place))
        print(B["key"], "objs", len(objs), "placements", len(place), "floors", [(f[0], f[1], f[2], f[3]) for f in floors])
    java.append("}")
    open(OUT, "w").write("\n".join(java) + "\n")
    if UNMAPPED: print("UNMAPPED:", sorted(UNMAPPED))

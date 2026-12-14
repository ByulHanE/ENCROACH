"""OSM 큰 도로 JSON → 세계 좌표 선분 (리소스 data/encroach/roads/<이름>.bin) + index.txt
선분: int32 x1 z1 x2 z2 + byte 등급 (0 고속·간선 1 주요 2 보조 3 3급 4 연결로) — Geo.java 와 같은 사인 도법 (뉴욕 = 0,0)"""
import json, math, struct, sys, os
R, LAT0, LON0, LONC = 6371000.0, 40.7128, -74.006, -96.0
XOFF = R * math.radians(LON0 - LONC) * math.cos(math.radians(LAT0))
def wx(lon, lat): return R * math.radians(lon - LONC) * math.cos(math.radians(lat)) - XOFF
def wz(lat): return -R * math.radians(lat - LAT0)
CLS = {"motorway": 0, "trunk": 0, "primary": 1, "secondary": 2, "tertiary": 3}
def dp(pts, tol):
    if len(pts) < 3: return pts
    (x1, z1), (x2, z2) = pts[0], pts[-1]
    dx, dz = x2 - x1, z2 - z1; L = math.hypot(dx, dz) or 1e-9
    best, bi = -1, 0
    for i in range(1, len(pts) - 1):
        d = abs((pts[i][0] - x1) * dz - (pts[i][1] - z1) * dx) / L
        if d > best: best, bi = d, i
    if best <= tol: return [pts[0], pts[-1]]
    return dp(pts[:bi + 1], tol)[:-1] + dp(pts[bi:], tol)
OUT = "/home/claude/encroach/src/main/resources/data/encroach/roads"
if __name__ == "__main__":
    name, src = sys.argv[1], sys.argv[2]
    data = json.load(open(src))
    if isinstance(data, dict) and "elements" in data:                                   # Overpass JSON 도 받음
        data = [{"hw": e["tags"].get("highway"), "pts": [[g["lat"], g["lon"]] for g in e["geometry"]]} for e in data["elements"] if e.get("type") == "way" and "geometry" in e]
    segs = []
    for w in data:
        hw = w["hw"] or ""
        c = 4 if hw.endswith("_link") else CLS.get(hw)
        if c is None: continue
        pts = dp([(wx(lo, la), wz(la)) for la, lo in w["pts"]], 2.0)
        for a, b in zip(pts, pts[1:]):
            if math.hypot(b[0] - a[0], b[1] - a[1]) < 1: continue
            segs.append((round(a[0]), round(a[1]), round(b[0]), round(b[1]), c))
    os.makedirs(OUT, exist_ok=True)
    with open(f"{OUT}/{name}.bin", "wb") as f:
        f.write(struct.pack(">I", len(segs)))
        for s in segs: f.write(struct.pack(">iiiib", *s))
    xs = [v for s in segs for v in (s[0], s[2])]; zs = [v for s in segs for v in (s[1], s[3])]
    idx = f"{OUT}/index.txt"
    lines = [l for l in (open(idx).read().splitlines() if os.path.exists(idx) else []) if l and not l.startswith(name + " ")]
    lines.append(f"{name} {min(xs)} {min(zs)} {max(xs)} {max(zs)}")
    open(idx, "w").write("\n".join(sorted(lines)) + "\n")
    print(name, len(segs), "segments, bbox", min(xs), min(zs), max(xs), max(zs), os.path.getsize(f"{OUT}/{name}.bin"), "bytes")

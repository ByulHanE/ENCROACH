"""시작 위치 선택 지도 (요구 #186) — 종이 지도 스타일 북미 지도.
자료: MapProbe.java 가 세계 생성기(Continent · Places · Highways · Rivers · Airport · IndustrialPark)에서 뽑은 값 → /tmp/mprobe
    javac ... tools/spawnmap/MapProbe.java && java ... com.example.encroach.world.geo.MapProbe X0 Z0 X1 Z1 N /tmp/mprobe
출력: assets/encroach/textures/gui/spawn_map.png (N×N), 미리보기 tools/spawnmap/preview.png
지도 범위 · 크기는 SpawnMap.java 의 X0 · Z0 · X1 · Z1 · SIZE 와 같아야 함 (도시 클릭 위치 계산).
모든 회사 · 로고 · 문구는 이 모드의 가상 설정 (실제 상표 없음)."""
import sys, math, struct, random, os
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
from scipy import ndimage

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "props"))
import logos

X0, Z0, X1, Z1 = -5050000, -2950000, 1700000, 3800000
DATA = sys.argv[1] if len(sys.argv) > 1 else "/tmp/mprobe"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
OUT = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/gui/spawn_map.png")
rng = random.Random(186)

# ------------------------------------------------------------------ 자료
with open(f"{DATA}/grid.bin", "rb") as f:
    N, M = struct.unpack(">ii", f.read(8))
    kind = np.frombuffer(f.read(N * M), np.uint8).reshape(M, N)
    ground = np.frombuffer(f.read(N * M * 2), ">i2").reshape(M, N).astype(np.float32)
    wat = np.frombuffer(f.read(N * M), np.uint8).reshape(M, N)
KINDS = [l.strip() for l in open(f"{DATA}/kinds.txt")]
S = N
def P(x, z): return ((x - X0) / (X1 - X0) * S, (z - Z0) / (Z1 - Z0) * S)
def lonlat(lon, lat):
    R, LONC = 6371000.0, -96.0
    XOFF = R * math.radians(-74.006 - LONC) * math.cos(math.radians(40.7128))
    x = R * math.radians(lon - LONC) * math.cos(math.radians(lat)) - XOFF
    z = -R * math.radians(lat - 40.7128)
    return P(x, z)
def pts(s): return [P(*map(float, p.split(","))) for p in s.split()]

cities = []
for l in open(f"{DATA}/cities.txt"):
    t = l.rstrip("\n").split("\t")
    c = dict(id=int(t[0]), ko=t[1], en=t[2], pop=float(t[3]), x=int(t[4]), z=int(t[5]), r=int(t[6]), reg=t[7],
             ap=None if t[8] == "-" else tuple(map(int, t[8].split(","))), pk=None if t[9] == "-" else tuple(map(int, t[9].split(","))))
    c["px"], c["pz"] = P(c["x"], c["z"])
    cities.append(c)
regions = []
for l in open(f"{DATA}/regions.txt"):
    co, nm, pp = l.rstrip("\n").split("\t"); regions.append((co, nm, pts(pp)))
rivers = []
for l in open(f"{DATA}/rivers.txt"):
    nm, w, pp = l.rstrip("\n").split("\t"); rivers.append((nm, int(w), pts(pp)))
highways = []
for l in open(f"{DATA}/hw.txt"):
    t = l.split(); highways.append((int(t[0]), pts(" ".join(t[1:]))))

# ------------------------------------------------------------------ 글꼴 · 색
def F(name, px):
    p = {"sans": "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", "black": "/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc",
         "reg": "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", "serif": "/usr/share/fonts/opentype/noto/NotoSerifCJK-Bold.ttc"}[name]
    if not os.path.exists(p): p = "/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc"
    return ImageFont.truetype(p, int(px), index=1)        # 1 = KR
INK = (62, 44, 32); RED = (150, 42, 28); RED2 = (196, 84, 54); PAPER = (233, 222, 196); WATER = (172, 190, 190); WATER_D = (128, 150, 154)
GREEN = (186, 200, 160); SAND = (230, 212, 168); SNOW = (238, 236, 228); ROCK = (214, 204, 182)

# ------------------------------------------------------------------ 바탕: 땅 · 물 · 숲 · 산
water = (wat == 1) | (wat == 2) | (wat == 4)
water = ndimage.binary_opening(water, iterations=1) | (wat == 1)
land = ~water
cat = np.zeros((M, N), np.uint8)                       # 0 평지 1 숲 2 사막 3 초원 4 눈 5 산
for i, k in enumerate(KINDS):
    m = kind == i
    if k in ("FOREST", "BIRCH", "DARK_FOREST", "FLOWER_FOREST", "TAIGA", "OLD_SPRUCE", "OLD_PINE", "WINDSWEPT_FOREST", "JUNGLE", "SPARSE_JUNGLE", "SWAMP", "MANGROVE", "GROVE"): cat[m] = 1
    elif k in ("DESERT", "BADLANDS", "ERODED", "WOODED_BADLANDS"): cat[m] = 2
    elif k in ("SAVANNA", "SAVANNA_PLATEAU"): cat[m] = 3
    elif k in ("SNOWY_PLAINS", "ICE_SPIKES", "SNOWY_SLOPES", "FROZEN_PEAKS", "SNOWY_BEACH", "SNOWY_TAIGA"): cat[m] = 4
    elif k in ("JAGGED", "STONY_PEAKS", "MEADOW", "WINDSWEPT"): cat[m] = 5
def soft(mask, r):
    return np.clip(ndimage.gaussian_filter(mask.astype(np.float32), r), 0, 1)
img = np.zeros((M, N, 3), np.float32); img[:] = PAPER
def mix(col, a):
    global img
    img = img * (1 - a[..., None]) + np.array(col, np.float32) * a[..., None]
mix(SAND, np.clip(soft(cat == 2, 3) * 1.6 - 0.3, 0, 0.85))
mix((226, 214, 170), np.clip(soft(cat == 3, 3) * 1.6 - 0.3, 0, 0.7))
fo = soft(cat == 1, 2.2); mix(GREEN, np.clip(fo * 1.8 - 0.45, 0, 0.9))
mix(SNOW, np.clip(soft(cat == 4, 2.5) * 1.6 - 0.3, 0, 0.85))
mix(ROCK, np.clip(soft(cat == 5, 2) * 1.6 - 0.3, 0, 0.6))
# 산 음영 (북서쪽 빛)
g = ndimage.gaussian_filter(ground, 1.2)
gy, gx = np.gradient(g)
shade = np.clip(-(gx * -0.7 + gy * -0.7) * 0.09, -0.35, 0.35)
hi = np.clip((g - 75) / 120, 0, 1)
img *= (1 + shade * (0.35 + 0.65 * hi))[..., None]
mix((196, 184, 160), np.clip(hi * 0.45, 0, 0.45) * land)
# 물
wa = soft(water, 0.7)
mix(WATER, wa)
# 바다 빗금 (대각선)
yy, xx = np.mgrid[0:M, 0:N]
hatch = (((xx + yy) % 11) < 2).astype(np.float32)
mix(WATER_D, hatch * wa * 0.35)
# 해안 물결선: 물 쪽 거리 3 · 8 · 14 칸
dist = ndimage.distance_transform_edt(water)
for d0, a0 in ((3, 0.55), (8, 0.35), (14, 0.2)):
    ring = np.clip(1 - np.abs(dist - d0) / 0.9, 0, 1) * (dist > 0)
    mix(WATER_D, ring * a0)
coast = np.clip(1 - np.abs(ndimage.distance_transform_edt(land) - 0.6), 0, 1) * water
mix((70, 88, 96), coast * 0.9)

base = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
D = ImageDraw.Draw(base, "RGBA")

# ------------------------------------------------------------------ 경계
lab = Image.new("I", (N, M), 0); LD = ImageDraw.Draw(lab)
for i, (co, nm, pp) in enumerate(regions):
    LD.polygon(pp, fill=(i + 1) * (1 if co == "미국" else 1) + (0 if co == "미국" else 1000))
lab = np.array(lab)
cty = np.where(lab == 0, 0, np.where(lab >= 1000, 2, 1))
def edges(a):
    e = np.zeros_like(a, bool)
    e[:, 1:] |= (a[:, 1:] != a[:, :-1]) & (a[:, 1:] > 0) & (a[:, :-1] > 0)
    e[1:, :] |= (a[1:, :] != a[:-1, :]) & (a[1:, :] > 0) & (a[:-1, :] > 0)
    return e & land
st_e = edges(lab) & ~edges(cty)
ce = edges(cty)
ov = np.zeros((M, N, 4), np.uint8)
dots = ((xx // 3 + yy // 3) % 2 == 0)
ov[st_e & dots] = (110, 90, 70, 150)
ce2 = ndimage.binary_dilation(ce, iterations=2)
ov[ce2] = (240, 232, 210, 150)
dash = ((xx + yy) // 9) % 3 != 2
ov[ndimage.binary_dilation(ce, iterations=1) & dash] = (90, 52, 40, 235)
base.alpha_composite(Image.fromarray(ov, "RGBA"))
D = ImageDraw.Draw(base, "RGBA")
BORDERS = [
    [(-117.12, 32.53), (-114.72, 32.72), (-114.81, 32.49), (-111.07, 31.33), (-108.21, 31.33), (-108.21, 31.78), (-106.53, 31.78), (-104.9, 30.6), (-104.4, 29.6), (-103.2, 28.98), (-102.4, 29.8), (-101.0, 29.75), (-100.3, 28.3), (-99.5, 27.5), (-99.1, 26.4), (-97.15, 25.95)],
    [(-92.25, 14.55), (-92.2, 15.25), (-91.73, 16.07), (-90.45, 16.08), (-90.45, 17.82), (-89.15, 17.82), (-88.3, 18.5)],
    [(-89.15, 17.82), (-89.2, 15.9)], [(-90.1, 13.75), (-89.35, 14.42), (-88.2, 15.72)], [(-89.35, 14.42), (-88.5, 13.95), (-87.75, 13.4)],
    [(-87.3, 12.95), (-86.0, 13.95), (-85.0, 14.4), (-83.15, 15.0)], [(-85.7, 11.07), (-84.0, 10.95), (-83.65, 10.93)], [(-82.93, 8.0), (-82.9, 9.45), (-82.55, 9.55)],
    [(-71.7, 18.0), (-71.75, 19.7)],
]
def dashed(pl, col, w, on=9, off=5, halo=None):
    for a, b in zip(pl, pl[1:]):
        L = math.dist(a, b); n = max(1, int(L / (on + off)))
        for k in range(int(L // (on + off)) + 1):
            t0 = k * (on + off) / max(L, 1e-6); t1 = min(1, (k * (on + off) + on) / max(L, 1e-6))
            if t0 >= 1: break
            p0 = (a[0] + (b[0] - a[0]) * t0, a[1] + (b[1] - a[1]) * t0); p1 = (a[0] + (b[0] - a[0]) * t1, a[1] + (b[1] - a[1]) * t1)
            if halo: D.line([p0, p1], fill=halo, width=w + 4)
            D.line([p0, p1], fill=col, width=w)
for b in BORDERS: dashed([lonlat(*p) for p in b], (90, 52, 40, 235), 2, halo=(240, 232, 210, 140))

# ------------------------------------------------------------------ 강
def smooth(pl, k=6):
    if len(pl) < 3: return pl
    out = []
    P2 = [pl[0]] + pl + [pl[-1]]
    for i in range(1, len(P2) - 2):
        p0, p1, p2, p3 = P2[i - 1], P2[i], P2[i + 1], P2[i + 2]
        for s in range(k):
            t = s / k; t2, t3 = t * t, t * t * t
            out.append(tuple(0.5 * ((2 * p1[j]) + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2 + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3) for j in (0, 1)))
    out.append(pl[-1]); return out
def wiggle(pl, amp, seed):
    r = random.Random(seed); out = []
    for i, p in enumerate(pl):
        if 0 < i < len(pl) - 1: out.append((p[0] + r.uniform(-amp, amp), p[1] + r.uniform(-amp, amp)))
        else: out.append(p)
    return out
RIV = {}
for nm, w, pp in rivers:
    dense = []
    for a, b in zip(pp, pp[1:]):
        n = max(1, int(math.dist(a, b) / 9))
        for k in range(n): dense.append((a[0] + (b[0] - a[0]) * k / n, a[1] + (b[1] - a[1]) * k / n))
    dense.append(pp[-1])
    line = smooth(wiggle(dense, 1.6, hash(nm) & 0xffff), 3)
    RIV[nm] = line
    D.line(line, fill=WATER_D + (255,), width=max(2, int(w / 45) + 1), joint="curve")
    D.line(line, fill=(150, 172, 176, 255), width=max(1, int(w / 70)), joint="curve")

# ------------------------------------------------------------------ 고속도로
for route, pl in highways:
    pl = smooth(pl[::1], 2) if len(pl) > 3 else pl
    D.line(pl, fill=(240, 228, 200, 200), width=6, joint="curve")
for route, pl in highways:
    pl = smooth(pl, 2) if len(pl) > 3 else pl
    D.line(pl, fill=RED + (255,), width=3, joint="curve")
for route, pl in highways:
    pl = smooth(pl, 2) if len(pl) > 3 else pl
    D.line(pl, fill=(222, 138, 96, 255), width=1, joint="curve")

# ------------------------------------------------------------------ 이름 (나라 · 바다 · 주 · 강)
TAKEN = []          # 글씨 · 기호 자리 (겹침 막기)
def free(b, pad=2):
    x0, y0, x1, y1 = b[0] - pad, b[1] - pad, b[2] + pad, b[3] + pad
    if x0 < 30 or y0 < 30 or x1 > S - 30 or y1 > S - 30: return False
    return all(x1 < t[0] or x0 > t[2] or y1 < t[1] or y0 > t[3] for t in TAKEN)
def spaced(d, xy, s, f, fill, track, anchor="mm", halo=None):
    ws = [d.textlength(c, font=f) for c in s]; W = sum(ws) + track * (len(s) - 1)
    bb = d.textbbox((0, 0), "가", font=f); H = bb[3] - bb[1]
    x = xy[0] - W / 2; y = xy[1] - H / 2 - bb[1]
    for c, w in zip(s, ws):
        if halo: d.text((x, y), c, font=f, fill=halo, stroke_width=3, stroke_fill=halo)
        d.text((x, y), c, font=f, fill=fill); x += w + track
    return (xy[0] - W / 2, xy[1] - H / 2, xy[0] + W / 2, xy[1] + H / 2)
# 나라
for s_, lon, lat, px in (("미 국", -99.5, 39.6, 64), ("캐 나 다", -103, 56.2, 64), ("멕 시 코", -102.3, 23.6, 52)):
    x, y = lonlat(lon, lat); spaced(D, (x, y), s_, F("serif", px), (120, 84, 60, 120), px * 0.6)
# 바다
for s_, x, y, px in (("태 평 양", 175, 1290, 40), ("대 서 양", 2290, 1650, 40), ("멕 시 코 만", 1500, 1760, 26), ("허 드 슨 만", 1510, 330, 28),
                      ("카 리 브 해", 1800, 2200, 26), ("알 래 스 카 만", 215, 470, 20), ("래 브 라 도 해", 2330, 560, 20)):
    b = spaced(D, (x, y), s_, F("serif", px), (70, 92, 100, 200), px * 0.45, halo=None)
# 주 · 도 이름 (넓은 곳만)
for co, nm, pp in regions:
    xs = [p[0] for p in pp]; ys = [p[1] for p in pp]
    A = 0.5 * abs(sum(xs[i] * ys[i - 1] - xs[i - 1] * ys[i] for i in range(len(pp))))
    if A < 2600: continue
    cx, cy = sum(xs) / len(xs), sum(ys) / len(ys)
    f = F("sans", 11 if A < 9000 else 13)
    D.text((cx, cy + 14), nm, font=f, fill=(120, 96, 74, 150), anchor="mm")
# 강 이름 (선을 따라 기울임)
def along(line, s_, f, fill, frac=0.5):
    i = int(len(line) * frac); a, b = line[max(0, i - 6)], line[min(len(line) - 1, i + 6)]
    ang = math.degrees(math.atan2(b[1] - a[1], b[0] - a[0]))
    if ang > 90: ang -= 180
    if ang < -90: ang += 180
    tw = int(D.textlength(s_, font=f)) + 8
    g = Image.new("RGBA", (tw, f.size + 10), (0, 0, 0, 0)); gd = ImageDraw.Draw(g)
    gd.text((tw / 2, (f.size + 10) / 2), s_, font=f, fill=fill, anchor="mm", stroke_width=2, stroke_fill=(232, 228, 210, 200))
    g = g.rotate(-ang, expand=True, resample=Image.BICUBIC)
    cx, cy = line[i]; nx, ny = -(b[1] - a[1]), (b[0] - a[0]); L = math.hypot(nx, ny) or 1
    cx += nx / L * 11; cy += ny / L * 11
    base.alpha_composite(g, (int(cx - g.width / 2), int(cy - g.height / 2)))
for nm, fr in (("미시시피강", 0.62), ("미주리강", 0.35), ("오하이오강", 0.5), ("리오그란데강", 0.55), ("콜로라도강", 0.45), ("세인트로렌스강", 0.55),
               ("유콘강", 0.45), ("매켄지강", 0.5), ("컬럼비아강", 0.4), ("아칸소강", 0.4)):
    if nm in RIV: along(RIV[nm], nm, F("reg", 12), (60, 88, 100, 230), fr)
D = ImageDraw.Draw(base, "RGBA")

# 장식 판넬 자리 (도시 이름이 판넬 밑으로 들어가지 않게 미리 잡아 둠)
TB, LB, IB = (40, 1900, 680, 2520), (40, 1480, 400, 1860), (2060, 1050, 2520, 1590)
ADS = [(1990, 2170, 2520, 2335), (1990, 2350, 2520, 2515), (40, 600, 380, 770)]
COMPASS = (2300, 1840, 105)
TAKEN += [TB, LB, IB] + ADS + [(COMPASS[0] - COMPASS[2], COMPASS[1] - COMPASS[2], COMPASS[0] + COMPASS[2], COMPASS[1] + COMPASS[2])]

# ------------------------------------------------------------------ 공항 · 산업단지 기호
def plane(cx, cy, s=7, col=INK):
    D.polygon([(cx, cy - s), (cx + s * 0.18, cy - s * 0.2), (cx + s, cy + s * 0.15), (cx + s, cy + s * 0.35), (cx + s * 0.18, cy + s * 0.15), (cx + s * 0.12, cy + s * 0.7),
               (cx + s * 0.4, cy + s), (cx - s * 0.4, cy + s), (cx - s * 0.12, cy + s * 0.7), (cx - s * 0.18, cy + s * 0.15), (cx - s, cy + s * 0.35), (cx - s, cy + s * 0.15), (cx - s * 0.18, cy - s * 0.2)], fill=col + (255,))
def factory(cx, cy, s=7, col=INK):
    D.polygon([(cx - s, cy + s * 0.7), (cx - s, cy - s * 0.1), (cx - s * 0.4, cy - s * 0.55), (cx - s * 0.4, cy - s * 0.1), (cx + s * 0.2, cy - s * 0.55), (cx + s * 0.2, cy - s * 0.1),
               (cx + s * 0.45, cy - s * 0.1), (cx + s * 0.45, cy - s), (cx + s * 0.75, cy - s), (cx + s * 0.75, cy - s * 0.1), (cx + s, cy - s * 0.1), (cx + s, cy + s * 0.7)], fill=col + (255,))
def badge(cx, cy, fn, s=7):
    D.ellipse((cx - s - 3, cy - s - 3, cx + s + 3, cy + s + 3), fill=(246, 238, 216, 255), outline=INK + (255,), width=1)
    fn(cx, cy, s * 0.8)
for c in cities:
    for key, fn in (("ap", plane), ("pk", factory)):
        if c[key]:
            x, y = P(*c[key])
            # 도시 기호와 겹치지 않게 살짝 밀어냄
            dx, dy = x - c["px"], y - c["pz"]; L = math.hypot(dx, dy)
            if L < 16: x, y = c["px"] + (dx / (L or 1)) * 16 + (8 if L < 1 else 0), c["pz"] + (dy / (L or 1)) * 16
            badge(x, y, fn, 6); TAKEN.append((x - 10, y - 10, x + 10, y + 10))

# ------------------------------------------------------------------ 도시
def star(cx, cy, R, col, outline=None, n=5):
    p = []
    for k in range(n * 2):
        r = R if k % 2 == 0 else R * 0.45; a = -math.pi / 2 + k * math.pi / n
        p.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    D.polygon(p, fill=col, outline=outline)
cities.sort(key=lambda c: -c["pop"])
for c in cities:
    x, y = c["px"], c["pz"]
    if c["pop"] >= 3:
        D.ellipse((x - 11, y - 11, x + 11, y + 11), fill=(246, 238, 216, 230), outline=RED + (255,), width=2)
        star(x, y, 9, RED + (255,)); TAKEN.append((x - 12, y - 12, x + 12, y + 12))
    elif c["pop"] >= 1:
        star(x, y, 8, RED + (255,), outline=(246, 238, 216, 255)); TAKEN.append((x - 8, y - 8, x + 8, y + 8))
    else:
        D.rectangle((x - 4, y - 4, x + 4, y + 4), fill=(246, 238, 216, 255), outline=INK + (255,), width=2)
        D.rectangle((x - 1, y - 1, x + 1, y + 1), fill=RED + (255,)); TAKEN.append((x - 5, y - 5, x + 5, y + 5))
LABELS = {}
for c in cities:
    x, y = c["px"], c["pz"]
    big = c["pop"] >= 3; mid = c["pop"] >= 1
    f = F("black" if big else "sans", 20 if big else 15 if mid else 12); fe = F("reg", 11 if big else 9)
    name = c["ko"].replace("(메인)", "")
    w = D.textlength(name, font=f); bb = D.textbbox((0, 0), name, font=f); h = bb[3] - bb[1]
    sub = c["en"].upper() if big else None
    we = D.textlength(sub, font=fe) if sub else 0; he = 12 if sub else 0
    W, H = max(w, we), h + he
    off = 15 if big else 11 if mid else 8
    placed = None
    for ax, ay in ((1, 0), (-1, 0), (0, -1), (0, 1), (1, -1), (-1, -1), (1, 1), (-1, 1)):
        bx = x + (off if ax > 0 else -off - W if ax < 0 else -W / 2)
        by = y + (-H / 2 if ay == 0 else -off - H if ay < 0 else off)
        box = (bx, by, bx + W, by + H)
        if free(box): placed = box; break
    if not placed: LABELS[c["id"]] = False; continue
    LABELS[c["id"]] = True
    TAKEN.append(placed)
    bx, by = placed[0], placed[1]
    tx = bx + (W - w) / 2 if sub else bx
    D.text((tx, by - bb[1]), name, font=f, fill=INK + (255,), stroke_width=3, stroke_fill=(244, 236, 214, 235))
    if sub: D.text((bx + (W - we) / 2, by + h + 1), sub, font=fe, fill=(110, 70, 50, 255), stroke_width=2, stroke_fill=(244, 236, 214, 220))

# ------------------------------------------------------------------ 장식 판넬
def panel(box, fill=(240, 232, 205, 248), line=INK, inner=True):
    x0, y0, x1, y1 = box
    D.rectangle((x0 + 5, y0 + 5, x1 + 5, y1 + 5), fill=(60, 40, 20, 60))
    D.rectangle(box, fill=fill, outline=line + (255,), width=3)
    if inner: D.rectangle((x0 + 7, y0 + 7, x1 - 7, y1 - 7), outline=line + (255,), width=1)
    TAKEN.append(box)
def wrap(s, f, maxw):
    out, cur = [], ""
    for ch in s:
        if D.textlength(cur + ch, font=f) > maxw and cur: out.append(cur); cur = ch.lstrip()
        else: cur += ch
    if cur: out.append(cur)
    return out
PANELS = []

# 1) 제목 판 (왼쪽 아래 태평양)
tb = TB
panel(tb, fill=(238, 228, 198, 252))
x0, y0, x1, y1 = tb
for k in range(3):                                       # 위 장식 띠
    D.line((x0 + 30, y0 + 60 + k * 6, x1 - 30, y0 + 60 + k * 6), fill=RED + (255,), width=2 if k != 1 else 1)
spaced(D, ((x0 + x1) / 2, y0 + 36), "북 미 감 염 대 응 본 부   발 행", F("sans", 18), INK + (255,), 4)
spaced(D, ((x0 + x1) / 2, y0 + 170), "잠식", F("black", 150), RED + (255,), 20, halo=None)
D.text(((x0 + x1) / 2 + 3, y0 + 173), "", font=F("black", 10))
spaced(D, ((x0 + x1) / 2, y0 + 285), "북미 생존 지도", F("serif", 58), INK + (255,), 10)
spaced(D, ((x0 + x1) / 2, y0 + 345), "ENCROACH · NORTH AMERICA SURVIVAL MAP", F("sans", 19), (110, 70, 50, 255), 3)
for k in range(3):
    D.line((x0 + 30, y0 + 380 + k * 6, x1 - 30, y0 + 380 + k * 6), fill=RED + (255,), width=2 if k != 1 else 1)
f = F("reg", 19)
lines = ["지도 위 도시를 눌러 첫 시작 지점을 고르십시오.", "큰 도시일수록 물자가 많지만 감염체도 많습니다.",
         "★ 표시 = 대도시 · 공항과 산업단지는 도시 밖에 있습니다.", "선택은 한 번뿐 — 죽으면 고른 도시에서 다시 시작합니다."]
for i, s_ in enumerate(lines): D.text((x0 + 44, y0 + 410 + i * 34), "· " + s_, font=f, fill=INK + (255,))
# 축척
sx0, sy = x0 + 60, y0 + 590
kmpx = (X1 - X0) / 1000 / S
L500 = 500 / kmpx
for k in range(4):
    D.rectangle((sx0 + k * L500 / 2, sy, sx0 + (k + 1) * L500 / 2, sy + 10), fill=(INK if k % 2 == 0 else (244, 236, 214)) + (255,), outline=INK + (255,))
for k, t in enumerate(("0", "500", "1000 km")):
    D.text((sx0 + k * L500, sy + 16), t, font=F("reg", 15), fill=INK + (255,), anchor="ma")
D.text((sx0, sy - 26), "축 척", font=F("sans", 15), fill=INK + (255,))
D.text((x1 - 40, y1 - 40), "제 3 판 · 비매품", font=F("reg", 15), fill=(110, 70, 50, 255), anchor="rs")

# 2) 범례 (제목 판 위)
lb = LB
panel(lb)
x0, y0, x1, y1 = lb
spaced(D, ((x0 + x1) / 2, y0 + 34), "범 례", F("serif", 30), INK + (255,), 10)
D.line((x0 + 24, y0 + 60, x1 - 24, y0 + 60), fill=RED + (255,), width=2)
rows = [("big", "대도시 (인구 300만 이상)"), ("mid", "도시"), ("small", "소도시"), ("ap", "국제공항"), ("pk", "산업단지 (6개 분야 공장)"),
        ("hw", "고속도로"), ("cb", "국경"), ("sb", "주 · 도 경계"), ("rv", "강"), ("fo", "숲")]
for i, (k, t) in enumerate(rows):
    cx, cy = x0 + 50, y0 + 88 + i * 30
    if k == "big": D.ellipse((cx - 11, cy - 11, cx + 11, cy + 11), fill=(246, 238, 216, 255), outline=RED + (255,), width=2); star(cx, cy, 9, RED + (255,))
    elif k == "mid": star(cx, cy, 8, RED + (255,))
    elif k == "small": D.rectangle((cx - 4, cy - 4, cx + 4, cy + 4), fill=(246, 238, 216, 255), outline=INK + (255,), width=2); D.rectangle((cx - 1, cy - 1, cx + 1, cy + 1), fill=RED + (255,))
    elif k == "ap": badge(cx, cy, plane, 6)
    elif k == "pk": badge(cx, cy, factory, 6)
    elif k == "hw": D.line((cx - 20, cy, cx + 20, cy), fill=RED + (255,), width=3); D.line((cx - 20, cy, cx + 20, cy), fill=(222, 138, 96, 255), width=1)
    elif k == "cb": dashed([(cx - 20, cy), (cx + 20, cy)], (90, 52, 40, 235), 2, 7, 4)
    elif k == "sb":
        for q in range(-20, 20, 6): D.rectangle((cx + q, cy - 1, cx + q + 2, cy + 1), fill=(110, 90, 70, 200))
    elif k == "rv": D.line((cx - 20, cy + 3, cx - 7, cy - 3, cx + 7, cy + 3, cx + 20, cy - 3), fill=WATER_D + (255,), width=3)
    elif k == "fo": D.rectangle((cx - 18, cy - 9, cx + 18, cy + 9), fill=GREEN + (255,), outline=(150, 166, 128, 255))
    D.text((cx + 34, cy), t, font=F("reg", 17), fill=INK + (255,), anchor="lm")

# 3) 감염 기록 (오른쪽 대서양)
ib = IB
panel(ib)
x0, y0, x1, y1 = ib
D.rectangle((x0 + 12, y0 + 12, x1 - 12, y0 + 70), fill=RED + (255,))
spaced(D, ((x0 + x1) / 2, y0 + 41), "생 존 수 칙", F("serif", 32), (246, 238, 216, 255), 10)
notes = ["붉은 달이 뜨는 밤엔 하늘 아래 머물지 마십시오. 정신력이 빠르게 무너집니다.",
         "감염은 날이 갈수록 단계가 오릅니다. 처음 며칠 안에 거점을 마련하십시오.",
         "고속도로는 도시끼리 가장 빠른 길이지만, 버려진 차와 감염체 무리가 막고 있습니다.",
         "공항 · 산업단지는 도시 밖 넓은 평지에 있습니다. 물자는 많고 숨을 곳은 적습니다.",
         "작은 도시는 조용하지만 의료품과 총기가 귀합니다. 큰 도시는 그 반대입니다."]
yy0 = y0 + 92
for i, s_ in enumerate(notes):
    D.text((x0 + 28, yy0), f"{i + 1}.", font=F("black", 22), fill=RED + (255,))
    for j, ln in enumerate(wrap(s_, F("reg", 18), x1 - x0 - 90)):
        D.text((x0 + 62, yy0 + 2 + j * 25), ln, font=F("reg", 18), fill=INK + (255,))
    yy0 += 25 * len(wrap(s_, F("reg", 18), x1 - x0 - 90)) + 14

# 4) 나침반 (대서양 아래)
cx, cy, R = COMPASS
D.ellipse((cx - R, cy - R, cx + R, cy + R), outline=INK + (200,), width=2)
D.ellipse((cx - R + 10, cy - R + 10, cx + R - 10, cy + R - 10), outline=INK + (140,), width=1)
for k in range(32):
    a = k * math.pi / 16; r0 = R - (16 if k % 4 == 0 else 8)
    D.line((cx + r0 * math.cos(a), cy + r0 * math.sin(a), cx + (R - 2) * math.cos(a), cy + (R - 2) * math.sin(a)), fill=INK + (200,), width=1)
for k, (L, col) in enumerate(((R - 18, RED), (R * 0.55, INK), (R - 30, INK), (R * 0.55, INK))):
    a = -math.pi / 2 + k * math.pi / 2
    tip = (cx + L * math.cos(a), cy + L * math.sin(a)); l = (cx + 14 * math.cos(a - math.pi / 2), cy + 14 * math.sin(a - math.pi / 2)); r = (cx + 14 * math.cos(a + math.pi / 2), cy + 14 * math.sin(a + math.pi / 2))
    D.polygon([tip, l, (cx, cy)], fill=col + (255,)); D.polygon([tip, r, (cx, cy)], fill=(244, 236, 214, 255), outline=col + (255,))
D.text((cx, cy - R - 6), "N", font=F("black", 30), fill=RED + (255,), anchor="ms")

# 5) 광고 (가상 회사) — 오른쪽 아래 카리브해 남쪽
def ad(box, logo_i, title, body, accent):
    panel(box, fill=(244, 236, 214, 250), line=accent, inner=True)
    x0, y0, x1, y1 = box
    lg = logos.draw(logo_i, int(min(y1 - y0 - 40, 120, (x1 - x0) * 0.27)))
    base.alpha_composite(lg, (int(x0 + 18), int(y0 + (y1 - y0 - lg.height) / 2)))
    tx = x0 + 30 + lg.width
    D.text((tx, y0 + 22), title, font=F("black", 26), fill=accent + (255,))
    ls = wrap(body, F("reg", 16), x1 - tx - 20)
    assert 60 + len(ls) * 22 < y1 - y0 - 8, ("광고 글이 넘침", title, len(ls))
    for j, ln in enumerate(ls): D.text((tx, y0 + 60 + j * 22), ln, font=F("reg", 16), fill=INK + (255,))
ad(ADS[0], 0, "핼시온 모터스", "디트로이트에서 시작된 북미 1위 자동차. 각 도시 산업단지 조립 공장 견학 환영! (지금은 운영 중단)", (30, 60, 120))
ad(ADS[1], 21, "지플로 편의점", "24시간 언제나 문이 열려 있습니다 — 적어도 예전에는요. 생수 · 통조림은 계산대 뒤 창고에.", (200, 90, 20))
ad(ADS[2], 19, "벨라메드 제약", "열이 나면 해열제부터. 제약 공장에 원료가 남아 있을지도.", (20, 120, 120))

# ------------------------------------------------------------------ 테두리 · 종이 질감 · 접힌 자국 · 얼룩
im = base.convert("RGB")
a = np.array(im).astype(np.float32)
noise = np.random.RandomState(186).normal(0, 1, (M, N)).astype(np.float32)
grain = ndimage.gaussian_filter(noise, 1.2) * 2 + ndimage.gaussian_filter(np.random.RandomState(7).normal(0, 1, (M // 8, N // 8)).astype(np.float32), 2).repeat(8, 0).repeat(8, 1)[:M, :N] * 14
a += grain[..., None] * np.array([1, 0.95, 0.85])
# 얼룩 (갈색 둥근 물 자국)
for k in range(9):
    r = rng.uniform(60, 220); cx, cy = rng.uniform(0, S), rng.uniform(0, S)
    d = np.hypot(xx - cx, yy - cy) / r
    blot = np.exp(-((d - 1) ** 2) / 0.01) * 0.10 + np.clip(1 - d, 0, 1) * 0.04
    a -= blot[..., None] * np.array([40, 55, 80])
# 접힌 자국 (세로 3 · 가로 2 → 4 × 3 칸)
for fx in (S // 4, S // 2, 3 * S // 4):
    band = np.exp(-((xx - fx) ** 2) / 18.0); a -= band[..., None] * 26; a[:, fx + 2:fx + 5] += 10
for fy in (S // 3, 2 * S // 3):
    band = np.exp(-((yy - fy) ** 2) / 18.0); a -= band[..., None] * 26; a[fy + 2:fy + 5, :] += 10
# 가장자리 어둡게
r = np.hypot((xx - S / 2) / (S / 2), (yy - S / 2) / (S / 2))
a *= (1 - np.clip(r - 0.75, 0, 1) * 0.35)[..., None]
im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
D2 = ImageDraw.Draw(im)
for w_, o_ in ((6, 10), (2, 22)): D2.rectangle((o_, o_, S - 1 - o_, S - 1 - o_), outline=RED, width=w_)
os.makedirs(os.path.dirname(OUT), exist_ok=True)
im.save(OUT, optimize=True)
im.resize((S // 2, S // 2), Image.LANCZOS).save(OUT.replace("spawn_map.png", "spawn_map_half.png"), optimize=True)   # 멀리 볼 때 (글씨 덜 깨짐)
im.resize((S // 2, S // 2), Image.LANCZOS).save(os.path.join(ROOT, "tools/spawnmap/preview.png"))
hidden = [c["ko"] for c in cities if not LABELS.get(c["id"])]
print("saved", OUT, os.path.getsize(OUT), "labels hidden:", len(hidden), hidden[:40])
# 판넬과 도시가 겹치는지
for c in cities:
    for bx in [TB, LB, IB] + ADS:
        if bx[0] - 10 < c["px"] < bx[2] + 10 and bx[1] - 10 < c["pz"] < bx[3] + 10: print("PANEL OVER CITY", c["ko"], bx)

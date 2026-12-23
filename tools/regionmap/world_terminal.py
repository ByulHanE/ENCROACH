"""측정기 지도 단계 0 (요구 #188): 세계 전체를 녹색 단말기 색으로 — 지형 · 물 · 강 · 고속도로 · 국경/주 경계만, 도시 · 읍은 그리지 않음.
자료: tools/spawnmap/MapProbe.java 출력(/tmp/mprobe). 색 · 음영 식은 MapTiles / RegionMap.natural 과 같음.
출력: textures/gui/world_terminal.png (2560²) · _1280 · _640 (멀리 볼 때)"""
import sys, struct, math, os
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage
DATA = sys.argv[1] if len(sys.argv) > 1 else "/tmp/mprobe"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
OUT = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/gui")
X0, Z0, X1, Z1 = -5050000, -2950000, 1700000, 3800000
with open(f"{DATA}/grid.bin", "rb") as f:
    N, M = struct.unpack(">ii", f.read(8))
    kind = np.frombuffer(f.read(N * M), np.uint8).reshape(M, N)
    ground = np.frombuffer(f.read(N * M * 2), ">i2").reshape(M, N).astype(np.float32)
    wat = np.frombuffer(f.read(N * M), np.uint8).reshape(M, N)
KINDS = [l.strip() for l in open(f"{DATA}/kinds.txt")]
yy, xx = np.mgrid[0:M, 0:N]
img = np.zeros((M, N, 3), np.float32); img[:] = (16, 40, 24)
for i, k in enumerate(KINDS):
    m = kind == i
    if any(s in k for s in ("FOREST", "TAIGA", "JUNGLE", "SPRUCE", "PINE")) or k in ("SWAMP", "GROVE"):
        chk = ((xx * 3 + yy) % 4 == 0)
        img[m & chk] = (20, 58, 30); img[m & ~chk] = (14, 44, 24)
    elif any(s in k for s in ("DESERT", "BADLANDS", "ERODED", "SAVANNA")): img[m] = (44, 50, 24)
    elif any(s in k for s in ("SNOW", "FROZEN", "ICE")): img[m] = (58, 80, 66)
    elif "PEAK" in k or k in ("JAGGED", "WINDSWEPT") or "STONY" in k: img[m] = (40, 52, 42)
gx = np.zeros_like(ground); gz = np.zeros_like(ground)
gx[:, 1:-1] = ground[:, 2:] - ground[:, :-2]; gz[1:-1, :] = ground[2:, :] - ground[:-2, :]
sh = np.clip(-(gx + gz) * 0.06, -0.45, 0.45)
img *= (1 + sh)[..., None]
water = (wat == 1) | (wat == 2) | (wat == 4)
img[water] = (7, 32, 42)
img[water & ((xx + yy) % 5 == 0)] = (14, 52, 62)
land = ~water
shore = water & ndimage.binary_dilation(land)
img[shore] = (40, 120, 120)
im = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))
D = ImageDraw.Draw(im)
def P(x, z): return ((x - X0) / (X1 - X0) * N, (z - Z0) / (Z1 - Z0) * M)
def pts(s): return [P(*map(float, p.split(","))) for p in s.split()]
# 경계 (흐리게)
lab = Image.new("I", (N, M), 0); LD = ImageDraw.Draw(lab)
regs = [l.rstrip("\n").split("\t") for l in open(f"{DATA}/regions.txt")]
for i, (co, nm, pp) in enumerate(regs): LD.polygon(pts(pp), fill=i + 1 + (0 if co == "미국" else 1000))
lab = np.array(lab); cty = np.where(lab == 0, 0, np.where(lab >= 1000, 2, 1))
def edges(a):
    e = np.zeros_like(a, bool)
    e[:, 1:] |= (a[:, 1:] != a[:, :-1]) & (a[:, 1:] > 0) & (a[:, :-1] > 0)
    e[1:, :] |= (a[1:, :] != a[:-1, :]) & (a[1:, :] > 0) & (a[:-1, :] > 0)
    return e & land
a = np.array(im)
st = edges(lab) & ~edges(cty) & ((xx + yy) % 4 < 2)
a[st] = (a[st] * 0.5 + np.array([60, 110, 80]) * 0.5).astype(np.uint8)
ce = edges(cty) & ((xx + yy) // 6 % 3 != 2)
a[ce] = (110, 170, 120)
im = Image.fromarray(a); D = ImageDraw.Draw(im)
def lonlat(lon, lat):
    R, LONC = 6371000.0, -96.0
    XOFF = R * math.radians(-74.006 - LONC) * math.cos(math.radians(40.7128))
    return P(R * math.radians(lon - LONC) * math.cos(math.radians(lat)) - XOFF, -R * math.radians(lat - 40.7128))
for b in [[(-117.12, 32.53), (-114.72, 32.72), (-114.81, 32.49), (-111.07, 31.33), (-108.21, 31.33), (-108.21, 31.78), (-106.53, 31.78), (-104.9, 30.6), (-104.4, 29.6), (-103.2, 28.98), (-102.4, 29.8), (-101.0, 29.75), (-100.3, 28.3), (-99.5, 27.5), (-99.1, 26.4), (-97.15, 25.95)]]:
    D.line([lonlat(*q) for q in b], fill=(110, 170, 120), width=1)
# 강 · 고속도로
for l in open(f"{DATA}/rivers.txt"):
    nm, w, pp = l.rstrip("\n").split("\t")
    D.line(pts(pp), fill=(22, 74, 88), width=max(1, int(int(w) / 90)))
for l in open(f"{DATA}/hw.txt"):
    t = l.split(); D.line(pts(" ".join(t[1:])), fill=(240, 190, 64), width=1)
im.save(f"{OUT}/world_terminal.png", optimize=True)
im.resize((N // 2, M // 2), Image.LANCZOS).save(f"{OUT}/world_terminal_1280.png", optimize=True)
im.resize((N // 4, M // 4), Image.LANCZOS).save(f"{OUT}/world_terminal_640.png", optimize=True)
im.resize((N // 4, M // 4), Image.LANCZOS).save("/tmp/world_terminal_prev.png")
print("ok", [os.path.getsize(f"{OUT}/world_terminal{s}.png") for s in ("", "_1280", "_640")])

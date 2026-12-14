"""잠식 건물용 오리지날 블록 텍스처 (32×32, 이음매 없이 반복) + LabPBR 1.3 (_s 반사, _n 법선·AO·높이).
각 재질은 (색 RGB, 높이 0..1, 매끈함, 금속 G, 다공성) 배열을 만든다. 실제 상표·제품 없음.
쓰는 법: python3 buildtex.py [미리보기만]  → assets/encroach/textures/block/build/*.png + blocks.json(Java·모델 생성용)
"""
import json, os, sys, math
import numpy as np
from PIL import Image

N = 32
ROOT = "/home/claude/encroach/src/main/resources/assets/encroach"
OUT = f"{ROOT}/textures/block/build"


# ------------------------------------------------------------------ 반복 잡음
def tnoise(seed, scale, n=N):
    """주기적(이음매 없는) 부드러운 잡음 -1..1. scale = 대략 얼룩 크기(픽셀)"""
    r = np.random.RandomState(seed)
    w = r.randn(n, n)
    f = np.fft.fftfreq(n)
    fx, fy = np.meshgrid(f, f)
    k = np.exp(-(fx ** 2 + fy ** 2) * (scale ** 2) * 12)
    a = np.real(np.fft.ifft2(np.fft.fft2(w) * k))
    a -= a.mean(); s = np.abs(a).max() or 1
    return a / s


def grain(seed, n=N):
    return np.random.RandomState(seed).randn(n, n)


def col(c): return np.array(c, np.float32)


def blank(c):
    return np.ones((N, N, 3), np.float32) * col(c)


class Tex:
    def __init__(s, rgb, h, smooth, f0=10, por=0, alpha=None, emissive=None):
        s.rgb = rgb; s.h = h; s.sm = smooth; s.f0 = f0; s.por = por; s.alpha = alpha; s.em = emissive


def shade(rgb, k):
    return rgb * k[..., None]


# ------------------------------------------------------------------ 벽돌
def bricks(seed, base, var, mortar, bw=16, bh=8, burnt=0.12, glaze=False):
    r = np.random.RandomState(seed)
    rgb = np.zeros((N, N, 3), np.float32); h = np.zeros((N, N), np.float32)
    rows = N // bh
    g = grain(seed + 1); spot = tnoise(seed + 2, 3)
    for j in range(rows):
        off = (bw // 2) * (j % 2)
        for i in range(-1, N // bw + 1):
            x0 = i * bw + off
            c = col(base) + r.randn(3) * var * 0.25 + r.randn() * var
            if r.rand() < burnt: c *= 0.72 + r.rand() * 0.1
            for y in range(j * bh, j * bh + bh):
                for x in range(x0, x0 + bw):
                    xx = x % N
                    rgb[y, xx] = c
                    h[y, xx] = 0.95 + 0.03 * spot[y, xx]                   # 벽돌 면은 거의 평평 (셰이더 시차가 울퉁불퉁하게 보이지 않게)
            # 윗 모서리 밝게, 아래 모서리 어둡게
            for x in range(x0, x0 + bw):
                xx = x % N
                rgb[j * bh, xx] *= 1.08; rgb[j * bh + bh - 2, xx] *= 0.93
    rgb += g[..., None] * 6 + spot[..., None] * 10
    m = np.zeros((N, N), bool)
    for j in range(rows):
        m[j * bh + bh - 1, :] = True
        off = (bw // 2) * (j % 2)
        for i in range(N // bw + 1):
            m[j * bh:j * bh + bh, (i * bw + off - 1) % N] = True
    mc = col(mortar) + grain(seed + 3)[..., None] * 5
    rgb[m] = mc[m]; h[m] = 0.8                                              # 줄눈은 살짝만 들어감
    rgb *= 0.86                                                              # 셰이더 아래서 너무 밝지 않게
    return Tex(rgb, h, 60 if not glaze else 170, 10, 40)


# ------------------------------------------------------------------ 마름돌 (큰 돌 블록)
def ashlar(seed, base, var, joint, bw=16, bh=8, chisel=0.0, smooth=70):
    r = np.random.RandomState(seed)
    rgb = blank(base); h = np.full((N, N), 0.9, np.float32)
    st = tnoise(seed + 1, 6) * 9 + tnoise(seed + 2, 1.5) * 4 + grain(seed + 3) * 3.5
    for j in range(N // bh):
        off = (bw // 2) * (j % 2)
        for i in range(-1, N // bw + 1):
            d = r.randn() * var
            for y in range(j * bh, j * bh + bh):
                for x in range(i * bw + off, i * bw + off + bw):
                    rgb[y, x % N] += d
            for x in range(i * bw + off, i * bw + off + bw):
                rgb[j * bh, x % N] *= 1.05; rgb[j * bh + bh - 2, x % N] *= 0.96
    rgb += st[..., None]
    if chisel:
        for y in range(N):
            rgb[y] += math.sin(y * 2.1) * chisel
    m = np.zeros((N, N), bool)
    for j in range(N // bh):
        m[j * bh + bh - 1, :] = True
        off = (bw // 2) * (j % 2)
        for i in range(N // bw + 1): m[j * bh:j * bh + bh, (i * bw + off - 1) % N] = True
    rgb[m] = col(joint) + grain(seed + 4)[m][:, None] * 4
    h[m] = 0.55
    h += tnoise(seed + 5, 2) * 0.04
    return Tex(rgb, h, smooth, 10, 70)


def molding(seed, base):
    """가로 몰딩(코니스): 위에서 아래로 띠·홈·치아 장식. 가로로만 반복"""
    rgb = blank(base); h = np.zeros((N, N), np.float32)
    prof = [(0, 3, 1.0, 1.12), (3, 4, 0.6, 0.78), (4, 9, 0.95, 1.04), (9, 10, 0.55, 0.74), (10, 15, 0.85, 0.98),
            (15, 16, 0.5, 0.7), (16, 22, 0.8, 0.95), (22, 24, 0.5, 0.72), (24, 31, 0.9, 1.0), (31, 32, 0.45, 0.7)]
    for y0, y1, hh, k in prof:
        h[y0:y1] = hh; rgb[y0:y1] *= k
        rgb[y0] *= 1.06
    for x in range(0, N, 4):                                  # 치아(덴틸) 장식 16..22
        rgb[16:22, x + 3] *= 0.74; h[16:22, x + 3] = 0.6
    rgb += (tnoise(seed, 4) * 7 + grain(seed + 1) * 3)[..., None]
    return Tex(rgb, h, 75, 10, 60)


def trim_band(seed, base):
    """띠·받침돌용 석회석: 긴 마름돌 + 위쪽 얕은 홈 하나 (세로로 이어 붙여도 판자벽처럼 보이지 않게)"""
    t = ashlar(seed, base, 3, tuple(int(c * 0.8) for c in base), bw=32, bh=16, smooth=50)
    t.rgb[2] *= 0.86; t.h[2] = 0.6; t.rgb[1] *= 1.04
    return t


def granite(seed, base, chips, polished=True):
    r = np.random.RandomState(seed)
    rgb = blank(base) + (tnoise(seed, 3) * 10)[..., None] + grain(seed + 1)[..., None] * 8
    for c, p in chips:
        m = (r.rand(N, N) < p * 0.7) & (tnoise(seed + int(p * 1000), 1.2) > -0.2)
        rgb[m] = rgb[m] * 0.45 + (col(c) + r.randn(m.sum(), 1) * 8) * 0.55
    h = 0.9 + tnoise(seed + 2, 1) * 0.02
    rgb[:, 0] *= 0.82; rgb[0, :] *= 0.86                       # 판석 이음매
    h = np.array(h, np.float32); h[:, 0] = 0.7; h[0, :] = 0.7
    return Tex(rgb, h, 215 if polished else 120, 10, 0)


def marble(seed, base, vein):
    yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
    t = tnoise(seed, 5) * 3.0 + tnoise(seed + 1, 2) * 0.8
    v = np.abs(np.sin((xx + yy) / N * 2 * math.pi + t * 1.6))
    v2 = np.abs(np.sin((xx - 2 * yy) / N * 2 * math.pi + t * 2.4))
    k = np.maximum(np.clip(1 - v / 0.22, 0, 1) ** 0.8, np.clip(1 - v2 / 0.12, 0, 1) * 0.5)
    rgb = blank(base) + (tnoise(seed + 2, 6) * 6)[..., None]
    rgb = rgb * (1 - k[..., None] * 0.7) + col(vein) * (k[..., None] * 0.7)
    rgb += grain(seed + 3)[..., None] * 2
    h = np.full((N, N), 0.9, np.float32); rgb[:, 0] *= 0.9; rgb[0, :] *= 0.92; h[:, 0] = 0.75; h[0, :] = 0.75
    return Tex(rgb, h, 225, 10, 0)


def deco_tc(seed, base, accent):
    """테라코타 유약 판: 가장자리 테 + 가운데 부채꼴·셰브론 돋을새김 (32 한 장)"""
    rgb = blank(base); h = np.full((N, N), 0.7, np.float32)
    yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
    border = (xx < 2) | (yy < 2) | (xx > N - 3) | (yy > N - 3)
    rgb[border] *= 0.86; h[border] = 0.95
    cx, cy = N / 2 - 0.5, N - 4
    ang = np.arctan2(cy - yy, xx - cx); rad = np.hypot(xx - cx, yy - cy)
    ray = (np.abs(np.sin(ang * 7)) < 0.32) & (rad > 5) & (rad < 20) & (yy < cy)
    rgb[ray] = rgb[ray] * 0.55 + col(accent) * 0.45; h[ray] = 0.9
    arc = (np.abs(rad - 5) < 1.2) & (yy < cy)
    rgb[arc] = col(accent) * 0.9; h[arc] = 1.0
    chev = (np.abs((np.abs(xx - cx) * 0.6 + yy) % 6 - 1.5) < 0.9) & (yy >= cy - 1) & ~border
    rgb[chev] *= 0.82; h[chev] = 0.85
    rgb += (tnoise(seed, 3) * 5 + grain(seed + 1) * 2.5)[..., None]
    craz = tnoise(seed + 3, 0.8) > 0.82                         # 유약 잔금
    rgb[craz] *= 0.92
    return Tex(rgb, h, 190, 10, 0)


# ------------------------------------------------------------------ 콘크리트·금속
def precast(seed, base, ties=True):
    rgb = blank(base) + (tnoise(seed, 7) * 9 + tnoise(seed + 1, 2) * 4 + grain(seed + 2) * 4)[..., None]
    h = np.full((N, N), 0.9, np.float32) + tnoise(seed + 3, 1) * 0.03
    rgb[0, :] *= 0.62; rgb[:, 0] *= 0.62; rgb[1, :] *= 0.9; rgb[:, 1] *= 0.92; h[0, :] = 0.4; h[:, 0] = 0.4
    if ties:
        for x, y in ((8, 8), (24, 8), (8, 24), (24, 24)):
            rgb[y - 1:y + 1, x - 1:x + 1] *= 0.6; h[y - 1:y + 1, x - 1:x + 1] = 0.6
    st = np.clip(tnoise(seed + 4, 3) - 0.3, 0, 1) * np.linspace(0.2, 1, N)[:, None]   # 빗물 얼룩
    rgb *= (1 - st[..., None] * 0.18)
    return Tex(rgb, h, 55, 10, 90)


def board_formed(seed, base):
    rgb = blank(base); h = np.zeros((N, N), np.float32)
    r = np.random.RandomState(seed)
    for j in range(N // 4):
        d = r.randn() * 6
        rgb[j * 4:j * 4 + 4] += d
        g = np.sin(np.arange(N) / (2 + r.rand() * 3) + r.rand() * 6) * 3
        rgb[j * 4:j * 4 + 4] += g[None, :, None]
        h[j * 4:j * 4 + 4] = 0.85 + r.rand() * 0.06
        rgb[j * 4 + 3] *= 0.85; h[j * 4 + 3] = 0.6
    rgb += (tnoise(seed + 1, 4) * 6 + grain(seed + 2) * 4)[..., None]
    return Tex(rgb, h, 45, 10, 100)


def cmu(seed, base):
    t = ashlar(seed, base, 4, tuple(c * 0.8 for c in base), 16, 8, 0, 35)
    t.rgb += (grain(seed + 9) * 7)[..., None]
    pits = np.random.RandomState(seed + 7).rand(N, N) < 0.05
    t.rgb[pits] *= 0.75; t.h[pits] -= 0.1; t.por = 160
    return t


def metal_panel(seed, base, brushed=False, f0=230, sm=150):
    rgb = blank(base) + (tnoise(seed, 6) * 5)[..., None]
    if brushed:
        r = np.random.RandomState(seed + 1)
        rgb += (np.cumsum(r.randn(N)) * 0.8)[:, None, None] + grain(seed + 2)[..., None] * 2
    rgb += grain(seed + 3)[..., None] * 2
    h = np.full((N, N), 0.92, np.float32)
    rgb[0, :] = rgb[0, :] * 0.45; rgb[:, 0] = rgb[:, 0] * 0.45; h[0, :] = 0.3; h[:, 0] = 0.3
    rgb[1, :] *= 1.15; rgb[:, 1] *= 1.1
    for x, y in ((3, 3), (28, 3), (3, 28), (28, 28)):             # 고정 나사
        rgb[y, x] = rgb[y, x] * 0.6 + 50; h[y, x] = 1.0
    return Tex(rgb, h, sm, f0, 0)


def corrugated(seed, base, rust=0.0):
    xx = np.arange(N)
    p = np.sin(xx / N * 2 * math.pi * 6)
    d = np.cos(xx / N * 2 * math.pi * 6)
    rgb = blank(base) * (1 + d[None, :, None] * 0.16) + (tnoise(seed, 5) * 6 + grain(seed + 1) * 2)[..., None]
    h = (0.6 + p * 0.3)[None, :].repeat(N, 0).astype(np.float32)
    if rust:
        m = (tnoise(seed + 2, 3) + np.linspace(-0.4, 0.4, N)[:, None]) > 1 - rust
        rgb[m] = rgb[m] * 0.4 + col((122, 70, 40)) * 0.6
    rgb[N - 1] *= 0.8
    return Tex(rgb, h, 140, 230, 0)


def siding(seed, base, lap=4):
    rgb = blank(base) + (tnoise(seed, 6) * 4)[..., None]
    h = np.zeros((N, N), np.float32)
    r = np.random.RandomState(seed)
    for j in range(N // lap):
        y0 = j * lap
        for k in range(lap):
            rgb[y0 + k] *= 1.06 - 0.05 * k
            h[y0 + k] = 0.55 + 0.4 * k / (lap - 1)
        rgb[y0 + lap - 1] *= 0.78
        g = np.sin(np.arange(N) / (3 + r.rand() * 4) + r.rand() * 6) * 2.5
        rgb[y0:y0 + lap] += g[None, :, None]
    rgb += grain(seed + 1)[..., None] * 2
    peel = (tnoise(seed + 2, 1.5) > 0.78)
    rgb[peel] = rgb[peel] * 0.6 + col((150, 130, 100)) * 0.4
    return Tex(rgb, h, 95, 10, 30)


def stucco(seed, base):
    rgb = blank(base) + (tnoise(seed, 5) * 7 + tnoise(seed + 1, 0.7) * 8 + grain(seed + 2) * 3)[..., None]
    h = 0.8 + tnoise(seed + 1, 0.7) * 0.15
    return Tex(rgb, np.array(h, np.float32), 35, 10, 140)


def curtain(seed, tint, frame, refl, alpha=168):
    yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
    g = 1 - yy / N
    rgb = blank(tint) * (0.82 + 0.28 * g[..., None])
    s = ((xx + yy * 0.9) % 23) < 4.5
    rgb[s] = rgb[s] * 0.55 + col(refl) * 0.45
    rgb += (tnoise(seed, 8) * 8)[..., None]
    a = np.full((N, N), alpha, np.float32)
    h = np.full((N, N), 0.8, np.float32)
    fr = (xx < 2) | (yy < 2)
    rgb[fr] = col(frame) + grain(seed + 1)[fr][:, None] * 3; a[fr] = 255; h[fr] = 1.0
    tr = (yy >= 20) & (yy < 21)                                  # 가로 창살(트랜섬)
    rgb[tr] = col(frame) * 0.9; a[tr] = 255; h[tr] = 0.95
    rgb[xx == 2] *= 0.8; rgb[yy == 2] *= 0.8
    return Tex(rgb, h, 248, 40, 0, alpha=a)


# ------------------------------------------------------------------ 실내 바닥·벽·지붕
def carpet(seed, base, tile=16):
    rgb = blank(base) + (grain(seed) * 9 + tnoise(seed + 1, 2) * 6 + tnoise(seed + 2, 8) * 5)[..., None]
    yy, xx = np.mgrid[0:N, 0:N]
    alt = ((xx // tile + yy // tile) % 2 == 0)
    pile = np.where(alt, np.sin(xx * 1.9) * 3, np.sin(yy * 1.9) * 3)     # 결 방향이 엇갈리는 카펫 타일
    rgb += pile[..., None]
    h = 0.85 + grain(seed + 3) * 0.04
    return Tex(rgb, np.array(h, np.float32), 18, 10, 200)


def vct(seed, c1, c2, tile=8):
    yy, xx = np.mgrid[0:N, 0:N]
    chk = ((xx // tile + yy // tile) % 2 == 0)
    rgb = np.where(chk[..., None], col(c1), col(c2)).astype(np.float32)
    r = np.random.RandomState(seed)
    sp = r.rand(N, N) < 0.05
    rgb[sp] *= 0.9
    rgb += (tnoise(seed, 4) * 4 + grain(seed + 1) * 2)[..., None]
    gr = (xx % tile == 0) | (yy % tile == 0)
    rgb[gr] *= 0.9
    h = np.where(gr, 0.85, 0.95).astype(np.float32)
    return Tex(rgb, h, 165, 10, 0)


def ceramic(seed, base, grout, tile=8):
    yy, xx = np.mgrid[0:N, 0:N]
    r = np.random.RandomState(seed)
    rgb = blank(base)
    for j in range(N // tile):
        for i in range(N // tile):
            rgb[j * tile:(j + 1) * tile, i * tile:(i + 1) * tile] += r.randn() * 3
    rgb += (tnoise(seed, 3) * 2)[..., None]
    gr = (xx % tile == 0) | (yy % tile == 0)
    rgb[gr] = col(grout)
    edge = (xx % tile == 1) | (yy % tile == 1)
    rgb[edge & ~gr] *= 1.05
    h = np.where(gr, 0.6, 0.95).astype(np.float32)
    t = Tex(rgb, h, 210, 10, 0)
    t.smap = np.where(gr, 60, 210)
    return t


def hardwood(seed, base, var=14, w=4):
    r = np.random.RandomState(seed)
    rgb = np.zeros((N, N, 3), np.float32); h = np.full((N, N), 0.9, np.float32)
    for j in range(N // w):
        cuts = sorted(set([r.randint(0, N)] + ([r.randint(0, N)] if r.rand() < 0.6 else [])))
        segs = [(cuts[i], (cuts[(i + 1) % len(cuts)] - cuts[i]) % N or N) for i in range(len(cuts))]
        for x0, L in segs:
            c = col(base) + r.randn() * var + r.randn(3) * 3
            ph = r.rand() * 6
            for k in range(L):
                xx = (x0 + k) % N
                for y in range(j * w, j * w + w):
                    rgb[y, xx] = c + math.sin((y - j * w) * 1.3 + k * 0.1 + ph) * 5
            rgb[j * w:j * w + w - 1, x0] *= 0.8; h[j * w:j * w + w - 1, x0] = 0.75
        rgb[j * w + w - 1] *= 0.78; h[j * w + w - 1] = 0.7
    rgb += grain(seed + 1)[..., None] * 3
    return Tex(rgb, h, 120, 10, 20)


def terrazzo(seed, base, chips):
    r = np.random.RandomState(seed)
    rgb = blank(base) + (tnoise(seed, 3) * 4)[..., None]
    for c, p in chips:
        m = r.rand(N, N) < p * 0.6
        m |= np.roll(m, 1, 1) & (r.rand(N, N) < 0.5)
        rgb[m] = col(c) + r.randn(m.sum(), 1) * 6
    h = np.full((N, N), 0.95, np.float32)
    return Tex(rgb, h, 220, 10, 0)


def polished_conc(seed, base):
    rgb = blank(base) + (tnoise(seed, 8) * 10 + tnoise(seed + 1, 2) * 4 + grain(seed + 2) * 2)[..., None]
    agg = np.random.RandomState(seed + 3).rand(N, N) < 0.04
    rgb[agg] += 14
    rgb[0, :] *= 0.75; rgb[:, 0] *= 0.8                          # 줄눈 (2칸에 하나 느낌)
    h = np.full((N, N), 0.95, np.float32); h[0, :] = 0.8; h[:, 0] = 0.8
    return Tex(rgb, h, 190, 10, 0)


def drywall(seed, base):
    rgb = blank(base) + (tnoise(seed, 6) * 3 + grain(seed + 1) * 1.6 + tnoise(seed + 2, 0.8) * 1.5)[..., None]
    h = 0.9 + tnoise(seed + 2, 0.8) * 0.03
    rgb[N - 2:] *= 0.97
    return Tex(rgb, np.array(h, np.float32), 70, 10, 40)


def ceiling_tile(seed):
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank((226, 224, 218)) + (grain(seed) * 3)[..., None]
    pits = np.random.RandomState(seed + 1).rand(N, N) < 0.12
    rgb[pits] *= 0.86
    gr = (xx % 16 == 0) | (yy % 16 == 0)
    rgb[gr] = col((190, 192, 194)); h = np.where(gr, 1.0, 0.8).astype(np.float32); h[pits] -= 0.1
    return Tex(rgb, h, 30, 10, 180)


def membrane(seed, base):
    rgb = blank(base) + (tnoise(seed, 7) * 6 + grain(seed + 1) * 3)[..., None]
    h = np.full((N, N), 0.85, np.float32)
    for y in (0, 16):
        rgb[y:y + 2] *= 1.05; rgb[y + 2] *= 0.85; h[y:y + 2] = 0.95
    st = np.clip(tnoise(seed + 2, 4), 0, 1)
    rgb *= (1 - st[..., None] * 0.12)
    return Tex(rgb, h, 60, 10, 30)


def gravel(seed):
    r = np.random.RandomState(seed)
    rgb = blank((70, 68, 66)); h = np.full((N, N), 0.3, np.float32)
    for _ in range(120):
        x, y = r.randint(0, N, 2); rr = r.randint(1, 3)
        c = col((136, 132, 126)) + r.randn() * 16 + r.randn(3) * 2
        for dy in range(-rr, rr + 1):
            for dx in range(-rr, rr + 1):
                if dx * dx + dy * dy <= rr * rr:
                    k = 1 - (dx + dy) / (rr * 4.0)
                    rgb[(y + dy) % N, (x + dx) % N] = c * k; h[(y + dy) % N, (x + dx) % N] = 0.6 + 0.4 * (1 - (dx * dx + dy * dy) / (rr * rr + 1))
    return Tex(rgb, h, 40, 10, 180)


# ------------------------------------------------------------------ 목록: 이름, 함수, 한국어, 영어, 종류(stone/glass/metal/wood/cloth), 지도색
def subway_tile(seed, base, grout, w=8, hgt=4):
    """지하철 벽 타일: 가로로 긴 타일 반 칸씩 엇갈려 쌓기, 모서리 둥글게(빗각), 유약 광택"""
    yy, xx = np.mgrid[0:N, 0:N]
    r = np.random.RandomState(seed)
    rgb = blank(base)
    row = yy // hgt
    off = (row % 2) * (w // 2)
    cx = (xx + off) % w
    cy = yy % hgt
    tid = (row * 31 + (xx + off) // w) % 997
    jit = np.array([r.randn() * 4 for _ in range(997)], np.float32)[tid]
    rgb += jit[..., None]
    rgb += (tnoise(seed, 3) * 2.5)[..., None]
    gr = (cx == 0) | (cy == 0)
    bev = ((cx == 1) | (cy == 1)) & ~gr
    bev2 = ((cx == w - 1) | (cy == hgt - 1)) & ~gr
    rgb[bev] *= 1.08; rgb[bev2] *= 0.9
    rgb[gr] = col(grout)
    h = np.where(gr, 0.45, np.where(bev | bev2, 0.8, 0.97)).astype(np.float32)
    t = Tex(rgb, h, 225, 18, 0)
    t.smap = np.where(gr, 50, 232)
    return t


def tactile(seed, base):
    """점자 블록(승강장 끝 경고): 노란 바탕에 둥근 돌기 격자"""
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank(base)
    rgb += (tnoise(seed, 3) * 4)[..., None]
    dx = (xx % 8) - 3.5; dy = (yy % 8) - 3.5
    d = np.sqrt(dx * dx + dy * dy)
    dot = d < 2.2
    rgb[dot] *= 1.1
    rgb[(d >= 2.2) & (d < 2.9)] *= 0.82
    h = np.where(dot, 1.0 - d / 8, 0.55).astype(np.float32)
    rgb[(xx % 16 == 0) | (yy % 16 == 0)] *= 0.85
    return Tex(rgb, h, 120, 10, 30)


def lining(seed, base):
    """터널 라이닝: 큰 콘크리트 조각 + 볼트 구멍 + 물 얼룩"""
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank(base)
    rgb += (tnoise(seed, 6) * 9 + tnoise(seed + 1, 2) * 4)[..., None]
    seam = (yy % 16 == 0) | ((xx + (yy // 16) * 8) % 32 == 0)
    rgb[seam] *= 0.62
    bolt = ((xx % 16 - 4) ** 2 + (yy % 16 - 8) ** 2 < 2.5) | ((xx % 16 - 12) ** 2 + (yy % 16 - 8) ** 2 < 2.5)
    rgb[bolt] *= 0.55
    stain = np.clip(tnoise(seed + 5, 4) - 0.25, 0, 1) * (yy / N)
    rgb -= (stain * 26)[..., None] * np.array([1.0, 0.9, 0.7], np.float32)
    h = np.where(seam | bolt, 0.4, 0.9 + 0.05 * tnoise(seed, 3)).astype(np.float32)
    return Tex(rgb, h, 70, 10, 80)


def ballast(seed):
    """선로 자갈(도상): 모난 회갈색 돌"""
    r = np.random.RandomState(seed)
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank((92, 88, 84)); h = np.full((N, N), 0.3, np.float32)
    for _ in range(170):
        cx, cy, rr = r.randint(0, N), r.randint(0, N), r.uniform(1.4, 3.2)
        c = np.array([r.randint(70, 150)] * 3, np.float32) * np.array([1.0, 0.97, 0.92])
        d = np.sqrt(((xx - cx + N // 2) % N - N // 2) ** 2 + ((yy - cy + N // 2) % N - N // 2) ** 2)
        m = d < rr
        rgb[m] = c + (1 - d[m, None] / rr) * 20
        h[m] = np.maximum(h[m], 1 - d[m] / rr * 0.6)
    return Tex(rgb, h, 60, 10, 120)


def slab_joint(seed, base, joint=16):
    """활주로·승강장 큰 콘크리트 판: 줄눈 + 타이어 자국"""
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank(base)
    rgb += (tnoise(seed, 5) * 6 + tnoise(seed + 3, 2) * 3)[..., None]
    j = (xx % joint == 0) | (yy % N == 0)
    rgb[j] *= 0.6
    tyre = np.clip(tnoise(seed + 9, 8) - 0.3, 0, 1)
    rgb -= (tyre * 30)[..., None]
    h = np.where(j, 0.4, 0.9).astype(np.float32)
    return Tex(rgb, h, 90, 10, 60)


# ------------------------------------------------------------------ v4: 광물 블록 대신 쓰는 오리지날 재질 (요구 #133)
def white_stone(seed, base):
    """매끈한 백색 석재 판 (옛 매끈한 석영 자리): 큰 판 줄눈 16, 아주 옅은 결·얼룩"""
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank(base) + (tnoise(seed, 8) * 4 + tnoise(seed + 1, 2) * 2 + grain(seed + 2) * 1.5)[..., None]
    rgb -= (np.clip(tnoise(seed + 3, 7) - 0.5, 0, 1) * 10)[..., None]   # 아주 옅은 구름 얼룩
    h = np.full((N, N), 0.95, np.float32)
    j = (xx % 16 == 0) | (yy % 16 == 0)
    rgb[j] *= 0.82; h[j] = 0.7
    return Tex(rgb, h, 150, 10, 20)


def fluted(seed, base):
    """세로 홈 기둥 (옛 석영 기둥 자리): 홈 4개 + 위아래 띠"""
    xx = np.arange(N)
    g = np.cos(xx / N * 2 * math.pi * 4)
    rgb = blank(base) * (1 + g[None, :, None] * 0.07) + (tnoise(seed, 6) * 3 + grain(seed + 1) * 1.5)[..., None]
    h = (0.75 + g * 0.2)[None, :].repeat(N, 0).astype(np.float32)
    for y in (0, 1, N - 2, N - 1):
        rgb[y] = blank(base)[y] * 0.92; h[y] = 0.95
    rgb[2] *= 0.8; rgb[N - 3] *= 0.8
    return Tex(rgb, h, 140, 10, 20)


def steel_plate(seed, base):
    """강판 (옛 철 블록 자리): 미끄럼 방지 마름모 돌기 + 가장자리 리벳 + 옅은 녹"""
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank(base) + (tnoise(seed, 6) * 5 + grain(seed + 1) * 2)[..., None]
    h = np.full((N, N), 0.8, np.float32)
    for cy in range(2, N, 6):
        for cx in range(2 + (cy // 6 % 2) * 3, N, 6):
            ang = (cy // 6 + cx // 6) % 2
            for k in range(-1, 2):
                x, y = (cx + k) % N, (cy + (k if ang else -k)) % N
                rgb[y, x] += 26; h[y, x] = 1.0
                rgb[(y + 1) % N, x] -= 14
    rgb[0, :] *= 0.55; rgb[:, 0] *= 0.55; h[0, :] = 0.3; h[:, 0] = 0.3
    for x in (3, 15, 28):
        for y in (3, 28): rgb[y, x] = rgb[y, x] * 0.5 + 70; h[y, x] = 1.0
    rust = np.clip(tnoise(seed + 5, 4) - 0.55, 0, 1)
    rgb = rgb * (1 - rust[..., None]) + col((112, 70, 44)) * rust[..., None]
    return Tex(rgb, h, 120, 230, 0)


def seam_roof(seed, base, streak):
    """금속 지붕판 (녹청·청동 — 옛 구리 블록 자리): 세로 이음 골 8칸마다 + 빗물 자국"""
    xx = np.arange(N)
    rgb = blank(base) + (tnoise(seed, 5) * 6 + grain(seed + 1) * 2)[..., None]
    h = np.full((N, N), 0.85, np.float32)
    rib = xx % 8 == 0
    rgb[:, rib] *= 1.25; h[:, rib] = 1.0
    rgb[:, (xx % 8) == 1] *= 0.72
    st = np.clip(tnoise(seed + 2, 1.4)[0:1, :] * 0.5 + 0.5, 0, 1).repeat(N, 0) * np.linspace(0.3, 1, N)[:, None]
    rgb = rgb * (1 - st[..., None] * 0.35) + col(streak) * (st[..., None] * 0.35)
    return Tex(rgb, h, 110, 230, 0)


def battery(seed):
    """배터리 뱅크 (옛 레드스톤 블록 자리, 신호를 냄): 회색 함체 + 셀 네 칸 + 초록 표시등"""
    yy, xx = np.mgrid[0:N, 0:N]
    rgb = blank((74, 78, 84)) + (tnoise(seed, 6) * 4 + grain(seed + 1) * 2)[..., None]
    h = np.full((N, N), 0.85, np.float32)
    for cx in (3, 17):
        for cy in (3, 17):
            m = (xx >= cx) & (xx < cx + 12) & (yy >= cy) & (yy < cy + 12)
            rgb[m] = col((44, 46, 52)) + (grain(seed + cx + cy)[m] * 3)[..., None]; h[m] = 0.7
            rgb[cy + 1, cx + 1:cx + 11] = col((180, 150, 40))                  # 노란 경고 띠
            rgb[cy + 9:cy + 11, cx + 9:cx + 11] = col((90, 230, 110))         # 표시등
    rgb[0, :] *= 0.5; rgb[:, 0] *= 0.5; h[0, :] = 0.3; h[:, 0] = 0.3
    return Tex(rgb, h, 90, 230, 0)


BLOCKS = [
    # 외벽
    ("brick_red", lambda: bricks(11, (150, 70, 54), 9, (196, 188, 172)), "붉은 벽돌 외벽", "Red Brick Facade", "stone", "COLOR_RED"),
    ("brick_brown", lambda: bricks(12, (104, 66, 50), 7, (150, 140, 126)), "갈색 벽돌 외벽", "Brown Brick Facade", "stone", "COLOR_BROWN"),
    ("brick_tan", lambda: bricks(13, (196, 166, 118), 8, (214, 206, 190), burnt=0.06), "황토 벽돌 외벽", "Tan Brick Facade", "stone", "SAND"),
    ("brick_painted", lambda: bricks(14, (222, 220, 212), 3, (204, 200, 192), burnt=0.0, glaze=True), "흰 칠 벽돌 외벽", "Painted Brick Facade", "stone", "QUARTZ"),
    ("brownstone", lambda: ashlar(21, (118, 84, 66), 5, (88, 62, 50), chisel=1.5), "브라운스톤 외벽", "Brownstone", "stone", "COLOR_BROWN"),
    ("limestone", lambda: ashlar(22, (204, 196, 176), 4, (168, 160, 142)), "석회석 외벽", "Limestone Ashlar", "stone", "SAND"),
    ("limestone_trim", lambda: trim_band(23, (186, 179, 162)), "석회석 몰딩", "Limestone Molding", "stone", "SAND"),
    ("granite_dark", lambda: granite(24, (62, 60, 62), [((20, 20, 22), 0.12), ((150, 146, 140), 0.07), ((120, 84, 80), 0.04)]), "흑화강암", "Polished Dark Granite", "stone", "COLOR_BLACK"),
    ("granite_rose", lambda: granite(25, (168, 128, 118), [((60, 50, 50), 0.10), ((220, 210, 200), 0.08)]), "분홍 화강암", "Rose Granite", "stone", "COLOR_PINK"),
    ("marble_white", lambda: marble(26, (232, 230, 226), (150, 150, 156)), "흰 대리석", "White Marble", "stone", "QUARTZ"),
    ("deco_terracotta", lambda: deco_tc(27, (226, 210, 176), (176, 120, 70)), "아르데코 테라코타", "Deco Terracotta Panel", "stone", "SAND"),
    ("precast_light", lambda: precast(31, (186, 184, 176)), "밝은 프리캐스트 패널", "Light Precast Panel", "stone", "COLOR_LIGHT_GRAY"),
    ("precast_warm", lambda: precast(32, (178, 166, 146)), "베이지 프리캐스트 패널", "Warm Precast Panel", "stone", "SAND"),
    ("concrete_board", lambda: board_formed(33, (150, 148, 142)), "송판 노출 콘크리트", "Board-Formed Concrete", "stone", "COLOR_GRAY"),
    ("cmu_block", lambda: cmu(34, (160, 158, 150)), "콘크리트 블록", "Concrete Masonry Block", "stone", "COLOR_GRAY"),
    ("metal_panel_dark", lambda: metal_panel(35, (54, 58, 64), sm=165), "짙은 알루미늄 패널", "Dark Aluminium Panel", "metal", "COLOR_GRAY"),
    ("metal_panel_silver", lambda: metal_panel(36, (176, 180, 186), brushed=True, sm=185), "은색 알루미늄 패널", "Silver Aluminium Panel", "metal", "METAL"),
    ("corrugated_steel", lambda: corrugated(37, (138, 146, 150), rust=0.18), "골함석 외벽", "Corrugated Steel", "metal", "COLOR_GRAY"),
    ("corrugated_red", lambda: corrugated(38, (150, 60, 46), rust=0.12), "붉은 골함석 외벽", "Red Corrugated Steel", "metal", "COLOR_RED"),
    ("siding_white", lambda: siding(41, (226, 224, 216)), "흰 사이딩", "White Lap Siding", "wood", "QUARTZ"),
    ("siding_blue", lambda: siding(42, (120, 146, 170)), "하늘색 사이딩", "Blue Lap Siding", "wood", "COLOR_LIGHT_BLUE"),
    ("siding_sage", lambda: siding(43, (136, 152, 124)), "세이지 사이딩", "Sage Lap Siding", "wood", "COLOR_GREEN"),
    ("siding_yellow", lambda: siding(44, (214, 196, 136)), "노란 사이딩", "Yellow Lap Siding", "wood", "COLOR_YELLOW"),
    ("stucco_cream", lambda: stucco(45, (222, 208, 180)), "크림 스투코", "Cream Stucco", "stone", "SAND"),
    # 커튼월 유리
    ("curtain_blue", lambda: curtain(51, (70, 110, 150), (60, 64, 70), (200, 226, 240)), "푸른 커튼월 유리", "Blue Curtain Wall", "glass", "COLOR_LIGHT_BLUE"),
    ("curtain_dark", lambda: curtain(52, (36, 42, 50), (30, 32, 36), (130, 150, 170), 200), "짙은 커튼월 유리", "Dark Curtain Wall", "glass", "COLOR_BLACK"),
    ("curtain_green", lambda: curtain(53, (70, 120, 112), (180, 184, 188), (200, 236, 226)), "청록 커튼월 유리", "Teal Curtain Wall", "glass", "COLOR_CYAN"),
    ("curtain_silver", lambda: curtain(54, (150, 160, 170), (120, 124, 130), (240, 244, 248), 210), "은빛 반사 유리", "Silver Reflective Glass", "glass", "METAL"),
    # 실내
    ("carpet_tile_gray", lambda: carpet(61, (98, 100, 104)), "회색 카펫 타일", "Gray Carpet Tile", "cloth", "COLOR_GRAY"),
    ("carpet_tile_blue", lambda: carpet(62, (58, 72, 104)), "남색 카펫 타일", "Navy Carpet Tile", "cloth", "COLOR_BLUE"),
    ("carpet_beige", lambda: carpet(63, (176, 160, 134), 32), "베이지 카펫", "Beige Carpet", "cloth", "SAND"),
    ("vinyl_tile", lambda: vct(64, (216, 214, 206), (172, 170, 164)), "비닐 바닥 타일", "Vinyl Floor Tile", "stone", "QUARTZ"),
    ("vinyl_tile_green", lambda: vct(65, (214, 216, 206), (104, 136, 112)), "초록 비닐 타일", "Green Vinyl Tile", "stone", "COLOR_GREEN"),
    ("ceramic_tile", lambda: ceramic(66, (236, 238, 236), (168, 170, 168)), "흰 세라믹 타일", "White Ceramic Tile", "stone", "QUARTZ"),
    ("ceramic_tile_blue", lambda: ceramic(67, (150, 184, 206), (210, 214, 214), 8), "하늘색 세라믹 타일", "Blue Ceramic Tile", "stone", "COLOR_LIGHT_BLUE"),
    ("hardwood_oak", lambda: hardwood(68, (160, 116, 72)), "원목 마루", "Oak Hardwood Floor", "wood", "WOOD"),
    ("hardwood_walnut", lambda: hardwood(69, (98, 66, 44), 10), "호두나무 마루", "Walnut Hardwood Floor", "wood", "COLOR_BROWN"),
    ("terrazzo", lambda: terrazzo(70, (210, 206, 196), [((120, 116, 110), 0.06), ((70, 68, 66), 0.04), ((190, 150, 120), 0.03), ((240, 240, 236), 0.05)]), "테라조 바닥", "Terrazzo Floor", "stone", "QUARTZ"),
    ("polished_concrete", lambda: polished_conc(71, (150, 150, 146)), "광택 콘크리트 바닥", "Polished Concrete", "stone", "COLOR_GRAY"),
    ("drywall_white", lambda: drywall(72, (232, 230, 224)), "흰 석고보드 벽", "White Drywall", "stone", "QUARTZ"),
    ("drywall_beige", lambda: drywall(73, (214, 202, 180)), "베이지 석고보드 벽", "Beige Drywall", "stone", "SAND"),
    ("drywall_sage", lambda: drywall(74, (176, 188, 168)), "연두 석고보드 벽", "Sage Drywall", "stone", "COLOR_LIGHT_GREEN"),
    ("ceiling_tile", lambda: ceiling_tile(75), "천장 흡음 타일", "Acoustic Ceiling Tile", "stone", "QUARTZ"),
    # 지붕
    ("roof_membrane", lambda: membrane(81, (176, 176, 172)), "지붕 방수 시트", "Roof Membrane", "stone", "COLOR_LIGHT_GRAY"),
    ("roof_gravel", lambda: gravel(82), "지붕 자갈", "Tar and Gravel Roof", "stone", "COLOR_GRAY"),
    # v3: 지하철·교통 시설
    ("subway_tile_white", lambda: subway_tile(91, (236, 236, 230), (150, 150, 144)), "지하철 흰 타일", "White Subway Tile", "stone", "QUARTZ"),
    ("subway_tile_red", lambda: subway_tile(92, (178, 50, 46), (200, 196, 188)), "지하철 빨강 노선 타일", "Red Line Tile", "stone", "COLOR_RED"),
    ("subway_tile_green", lambda: subway_tile(93, (46, 138, 84), (200, 196, 188)), "지하철 초록 노선 타일", "Green Line Tile", "stone", "COLOR_GREEN"),
    ("subway_tile_blue", lambda: subway_tile(94, (44, 88, 168), (200, 196, 188)), "지하철 파랑 노선 타일", "Blue Line Tile", "stone", "COLOR_BLUE"),
    ("subway_tile_amber", lambda: subway_tile(95, (224, 150, 40), (200, 196, 188)), "지하철 주황 노선 타일", "Amber Line Tile", "stone", "COLOR_ORANGE"),
    ("tactile_paving", lambda: tactile(96, (226, 190, 40)), "점자 블록", "Tactile Paving", "stone", "COLOR_YELLOW"),
    ("tunnel_lining", lambda: lining(97, (128, 128, 124)), "터널 라이닝", "Tunnel Lining", "stone", "COLOR_GRAY"),
    ("rail_ballast", lambda: ballast(98), "선로 자갈", "Rail Ballast", "stone", "COLOR_GRAY"),
    ("runway_concrete", lambda: slab_joint(99, (178, 178, 172)), "활주로 콘크리트", "Runway Concrete", "stone", "COLOR_LIGHT_GRAY"),
    # v4: 광물 블록 대신 (요구 #133)
    ("white_stone_smooth", lambda: white_stone(101, (226, 224, 218)), "매끈한 백색 석재", "Smooth White Stone", "stone", "QUARTZ"),
    ("white_stone_column", lambda: fluted(102, (222, 220, 212)), "백색 석재 기둥", "White Stone Column", "stone", "QUARTZ"),
    ("steel_plate", lambda: steel_plate(103, (148, 152, 156)), "미끄럼 방지 강판", "Steel Tread Plate", "metal", "METAL"),
    ("patina_sheet", lambda: seam_roof(104, (82, 156, 132), (60, 120, 104)), "녹청 금속 지붕판", "Patina Roof Sheet", "metal", "COLOR_CYAN"),
    ("bronze_sheet", lambda: seam_roof(105, (156, 100, 62), (110, 70, 44)), "청동색 금속판", "Bronze Metal Sheet", "metal", "COLOR_ORANGE"),
]
# 모양이 특별한 블록 (텍스처만 여기서, 등록·모델은 BuildShapes)
EXTRA = [("battery_bank", lambda: battery(106))]


# ------------------------------------------------------------------ 저장 (색 / _s / _n)
def normal_map(h, strength=4.0):
    gx = (np.roll(h, -1, 1) - np.roll(h, 1, 1)) * 0.5
    gy = (np.roll(h, -1, 0) - np.roll(h, 1, 0)) * 0.5
    nx, ny, nz = -gx * strength, -gy * strength, np.ones_like(h)
    L = np.sqrt(nx * nx + ny * ny + nz * nz)
    ao = np.clip(1 - np.maximum(0, (sum(np.roll(np.roll(h, dy, 0), dx, 1) for dy in (-1, 0, 1) for dx in (-1, 0, 1)) / 9 - h)) * 3, 0.4, 1)
    return np.stack([(nx / L * 0.5 + 0.5) * 255, (ny / L * 0.5 + 0.5) * 255, ao * 255, np.clip(h, 0.02, 1) * 255], -1).astype(np.uint8)


EXTERIOR = ("brick_", "brownstone", "limestone", "granite_", "marble_", "deco_", "precast_", "concrete_board", "cmu_", "siding_", "stucco_", "corrugated_", "metal_panel_")


def weather(name, t):
    """외벽: 셰이더 아래서 너무 밝지 않게 — 밝기·채도 낮추고 얼룩·빗물 자국 (이음새 없이 반복)"""
    rgb = t.rgb.astype(np.float32)
    lum = rgb.mean(-1, keepdims=True)
    m = float(np.median(lum))
    k = 0.74 if m > 170 else 0.8 if m > 130 else 0.88                   # 밝은 재질일수록 더 낮춤
    rgb = lum + (rgb - lum) * 0.72                                       # 채도 28% 낮춤
    rgb *= k
    seed = sum(map(ord, name))
    grime = np.clip(tnoise(seed + 7, 5) * 0.5 + 0.5, 0, 1)                 # 넓은 얼룩
    streak = np.clip(tnoise(seed + 9, 1.2)[0:1, :] * 0.5 + 0.5, 0, 1)    # 세로 빗물 자국 (세로로 같은 값)
    streak = np.repeat(streak, N, 0) * (0.6 + 0.4 * np.clip(tnoise(seed + 11, 6) * 0.5 + 0.5, 0, 1))
    dark = 1 - 0.09 * grime - 0.07 * np.clip(streak - 0.55, 0, 1) * 2.2
    rgb *= dark[..., None]
    rgb += np.array([3, 2, 0], np.float32) * grime[..., None]          # 살짝 누런 때
    t.rgb = rgb
    t.sm = min(t.sm, 55) if t.f0 < 230 else t.sm                       # 거친 돌·벽돌은 덜 반짝이게
    if getattr(t, "smap", None) is not None and t.f0 < 230: t.smap = np.minimum(t.smap, 55)
    return t


def save(name, t):
    os.makedirs(OUT, exist_ok=True)
    if name.startswith(EXTERIOR): t = weather(name, t)
    rgb = np.clip(t.rgb, 0, 255)
    a = t.alpha if t.alpha is not None else np.full((N, N), 255)
    Image.fromarray(np.dstack([rgb, a]).astype(np.uint8), "RGBA").save(f"{OUT}/{name}.png")
    lum = rgb.mean(-1); base = np.median(lum) + 1
    sm = getattr(t, "smap", None)
    R = (sm if sm is not None else np.full((N, N), t.sm)) * np.clip(lum / base, 0.75, 1.08)
    G = np.full((N, N), t.f0); B = np.full((N, N), min(t.por, 60) if t.f0 < 230 else 0)   # LabPBR 파랑: 0~64 = 다공성. 65 이상은 빛 투과(SSS)라 셰이더에서 벽·천장이 빛나 보임 → 막음
    if t.f0 >= 230:                                            # 녹 슨 자리 = 비금속·거칢
        rust = (rgb[..., 0] > rgb[..., 2] + 40) & (rgb[..., 1] < rgb[..., 0] * 0.8)
        G = np.where(rust, 10, G); R = np.where(rust, 40, R)
    A = np.full((N, N), 255)
    Image.fromarray(np.dstack([np.clip(R, 0, 255), G, B, A]).astype(np.uint8), "RGBA").save(f"{OUT}/{name}_s.png")
    Image.fromarray(normal_map(t.h.astype(np.float32)), "RGBA").save(f"{OUT}/{name}_n.png")


def sheet(path):
    from PIL import ImageDraw, ImageFont
    try: font = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", 16)
    except Exception:
        import glob; f = glob.glob("/usr/share/fonts/**/*CJK*.tt*", recursive=True); font = ImageFont.truetype(f[0], 16)
    cols = 9; S = 160; rows = (len(BLOCKS) + cols - 1) // cols
    im = Image.new("RGB", (cols * S, rows * (S + 24)), (40, 42, 46)); d = ImageDraw.Draw(im)
    for i, b in enumerate(BLOCKS):
        t = Image.open(f"{OUT}/{b[0]}.png")
        tile = Image.new("RGBA", (64, 64))
        for y in (0, 32):
            for x in (0, 32): tile.paste(t, (x, y))
        bg = Image.new("RGBA", (64, 64), (130, 160, 190, 255)); bg.alpha_composite(tile)
        x, y = (i % cols) * S, (i // cols) * (S + 24)
        im.paste(bg.convert("RGB").resize((S - 8, S - 8), Image.NEAREST), (x + 4, y + 24))
        d.text((x + 6, y + 2), b[2], fill=(235, 235, 235), font=font)
    im.save(path)


if __name__ == "__main__":
    for b in BLOCKS: save(b[0], b[1]())
    for b in EXTRA: save(b[0], b[1]())
    json.dump([[b[0], b[2], b[3], b[4], b[5]] for b in BLOCKS], open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "blocks.json"), "w"), ensure_ascii=False, indent=0)
    sheet("/tmp/build_sheet.png")
    print("ok", len(BLOCKS))

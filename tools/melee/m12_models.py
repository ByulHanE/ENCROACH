"""근접무기 12종 모델 (요구 #305 ④) — 실물 치수(1단계 자료) 그대로, 날카롭고 매끄럽게. 원작 복사 없음 · 글자 · 상표 없음.
  python3 m12_models.py <id> [out_dir]     (out 기본 /tmp/<id>)
좌표: 길이 +y (손잡이 끝 0), 날 · 때리는 쪽 = −z, 두께 x. 설계 cm → geo 1단위 = 2.7cm."""
import sys, os, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from m12_lib import WM, CM, m_steel, m_wood, m_flat, m_rubber, blood, fbm, vn, lerp_profile

WID = sys.argv[1] if len(sys.argv) > 1 else 'sashimi'
OUT = sys.argv[2] if len(sys.argv) > 2 else f'/tmp/{WID}'


def blade(M, y0, y1, step, spine, edge, half, cols, bev=0.9, e1=0.12, bev_half=None, e_half=0.045):
    """날: 몸(칼등 ~ 연마 띠) · 연마 띠 · 날선 3층. spine(y)/edge(y) = 위 · 아래 z (cm), half(y) = 몸 반두께."""
    cb, cv, ce = cols
    bh = bev_half or (lambda y: half(y) * 0.62)
    def rects(y):
        zs, ze = spine(y), edge(y)
        if zs is None or ze is None or zs - ze < 0.04: return [None, None, None]
        hgt = zs - ze; b = min(bev, hgt * 0.45); e = min(e1, hgt * 0.3)
        h0, h1 = half(y), bh(y)
        return [(-h0, h0, ze + b, zs) if hgt - b > 0.03 else None, (-h1, h1, ze + e, ze + b), (-e_half, e_half, ze, ze + e)]
    # 층마다 따로 써야 색이 다름 → rects 를 층별로 나눠 부름
    for k, c in enumerate((cb, cv, ce)):
        M.prism_y(y0, y1, step, lambda y, k=k: [rects(y)[k]], c)


def edge_glint(base=(242, 244, 248)):
    return m_flat(base, 0.03, 9, 6.0)


# =========================================================== 사시미 (야나기바 270 · 새것)
def sashimi():
    """야나기바 270 (12/7 다시): 곧은 칼등 · 날이 끝에서만 올라가 칼등과 만나는 뾰족한 끝 · 좁은 날(밑동 3.3cm) · 팔각 자루 + 검은 뿔 쇠테.
    예전 것은 날이 넓고 끝이 둥글게 깎여 빵칼처럼 보였음."""
    M = WM(16)
    wood = m_wood((214, 190, 146), (176, 146, 102), s=31, scale=1.3, end=(220, 200, 160))
    M.round_y(0.0, 13.4, 0.45, lerp_profile([(0, 1.08), (6, 1.14), (13.4, 1.2)]), wood, ex=0.84, ez=1.1, quads=2)     # 팔각 자루
    horn = m_flat((30, 28, 28), 0.12, 32, 2.0)
    M.round_y(13.3, 15.9, 0.45, lerp_profile([(13.3, 1.26), (15.9, 1.3)]), horn, ex=0.82, ez=1.08, quads=2)
    Y0, Y1, YT = 15.9, 43.0, 36.0
    def spine(y):
        if y < Y0 or y > Y1: return None
        return 1.12 - 0.22 * (y - Y0) / (Y1 - Y0) - 0.35 * max(0.0, (y - 40.5) / 2.5) ** 2      # 곧은 칼등, 끝에서 아주 조금 내려옴
    def edge(y):
        if y < Y0 or y > Y1: return None
        if y < YT: return -2.15 + 0.15 * (y - Y0) / (YT - Y0)                                    # 날은 거의 곧게
        t = (y - YT) / (Y1 - YT); return -2.0 + (2.0 + 0.55) * t ** 1.75                          # 끝 7cm 에서 올라가 칼등과 만남
    half = lambda y: 0.17 - 0.08 * max(0.0, (y - Y0) / (Y1 - Y0)) ** 1.4
    cols = (m_steel((204, 208, 215), 0.04, 33, zgrad=(-1.2, 1.2, 1.06, 0.92)), m_steel((224, 226, 231), 0.03, 34, haze=0.65), edge_glint())
    blade(M, Y0, Y1, 0.1, spine, edge, half, cols, bev=1.05, e1=0.1)                               # 넓은 외날 연마 면 (시노기)
    return M.save('geometry.encroach_melee_sashimi', OUT, 'sashimi', (0, 7.0, 0))


# =========================================================== 중식도 (새것)
def cleaver():
    M = WM(16)
    wood = m_wood((168, 112, 64), (120, 74, 40), s=41, scale=1.2, end=(184, 136, 86))
    M.round_y(0.0, 10.6, 0.5, lerp_profile([(0, 1.36), (4.5, 1.5), (10.6, 1.38)]), wood, ex=0.9, ez=1.0)
    st = m_steel((176, 180, 188), 0.06, 42)
    M.round_y(10.4, 12.1, 0.4, lerp_profile([(10.4, 1.62), (12.1, 1.74)]), st, ex=0.92, ez=1.0)
    def spine(y):
        if y < 11.9 or y > 33.0: return None
        if y < 32.1: return 1.7
        return 1.7 - (0.9 - math.sqrt(max(0.0, 0.81 - (y - 32.1) ** 2)))
    def edge(y):
        if y < 11.9 or y > 33.0: return None
        e = -7.8 + 0.18 * ((y - 22.0) / 10.0) ** 2
        if y > 31.8: e += 1.2 - math.sqrt(max(0.0, 1.44 - (y - 31.8) ** 2))
        return e
    half = lambda y: 0.125 - 0.03 * (y - 11.9) / 21.1
    cols = (m_steel((196, 200, 207), 0.04, 43, zgrad=(-7, 1.7, 1.08, 0.9)), m_steel((220, 223, 228), 0.03, 44, haze=0.5), edge_glint())
    blade(M, 11.9, 33.0, 0.12, spine, edge, half, cols, bev=1.05, e1=0.14, e_half=0.04)
    return M.save('geometry.encroach_melee_cleaver', OUT, 'cleaver', (0, 5.5, 0))


# =========================================================== 마체테 (생존자 사용감)
def machete():
    M = WM(16)
    rub = m_rubber((38, 38, 40), 51)
    def hz(y):                                                                             # 손잡이 아래(앞) 손가락 홈
        lo = -1.55 - 0.18 * math.sin(max(0.0, min(1.0, (y - 2.0) / 10.0)) * math.pi * 3) ** 2
        if y < 1.3: lo = -1.55 - 0.55 * (1 - y / 1.3) ** 1.5                                  # 끝 걸림
        return lo, 1.6 + (0.25 * (1 - y / 1.2) if y < 1.2 else 0.0)
    def hr(y):
        lo, hi = hz(y)
        return [(-0.62, 0.62, lo, hi), (-0.86, 0.86, lo + 0.28, hi - 0.28)]
    M.prism_y(0.0, 14.2, 0.35, hr, rub)
    riv = m_steel((176, 180, 186), 0.05, 52)
    for y in (4.0, 10.2):
        M.round_axis('x', -0.92, 0.92, 1.84, lambda a: 0.36, riv, c=(0, y, 0.05))
    def spine(y):
        if y < 14.0 or y > 61.0: return None
        if y < 44.0: return 2.25 + 0.35 * (y - 14.0) / 30.0
        t = (y - 44.0) / 17.0; return 2.6 - 1.0 * t * t - 0.0
    def edge(y):
        if y < 14.0 or y > 61.0: return None
        if y < 14.6: return -0.9 - (y - 14.0) / 0.6 * 0.7
        if y < 52.0: return -1.6 - 1.4 * ((y - 14.0) / 38.0) ** 1.2
        t = (y - 52.0) / 9.0; return -3.0 + 4.6 * t ** 2.2
    half = lambda y: 0.15 - 0.05 * (y - 14) / 47
    coat = m_steel((66, 69, 74), 0.06, 53, rust=0.3, scratches=1.0)
    bev = blood(m_steel((196, 199, 205), 0.08, 54, rust=0.35, scratches=2.0), 0.25, 55, y_from=30)
    blade(M, 14.0, 61.0, 0.12, spine, edge, half, (coat, bev, edge_glint((226, 228, 232))), bev=0.8, e1=0.12)
    return M.save('geometry.encroach_melee_machete', OUT, 'machete', (0, 7.0, 0))


# =========================================================== 커터칼 (새것)
def box_cutter():
    M = WM(24)
    Y = np.array([232, 188, 32], float)
    def body(f, P, n):
        x, y, z = P[:, 0], P[:, 1], P[:, 2]
        c = Y[None, :] * (0.92 + 0.12 * vn(P * 4, 61))[:, None]
        rub = (np.abs(x) > 0.5) & (y > 1.0) & (y < 9.0) & (np.abs(z) < 0.85) & (((y - 1.0) % 0.9) < 0.42)
        c[rub] = np.array([34, 34, 36]) * (0.9 + 0.2 * vn(P[rub] * 8, 62))[:, None]
        return c
    def br(y):
        r = 0.22
        if y < 0.25: return [(-0.5, 0.5, -0.9, 0.9), (-0.6, 0.6, -0.8, 0.8)]
        return [(-0.6, 0.6, -1.1 + r, 1.1 - r), (-0.6 + r, 0.6 - r, -1.1, 1.1)]
    M.prism_y(0.0, 13.8, 0.5, br, body)
    st = m_steel((184, 188, 196), 0.05, 63)
    M.prism_y(13.6, 16.8, 0.5, lambda y: [(-0.58, 0.58, -1.0, 0.96)], st)                              # 쇠 칼날집
    sl = m_rubber((52, 52, 56), 64, ribs=(9.7, 12.5, 0.32))
    M.prism_y(9.6, 12.6, 0.3, lambda y: [(-0.34, 0.34, 1.1, 1.42 - 0.12 * abs((y - 11.1) / 1.5) ** 2)], sl)  # 밀대
    def bl(f, P, n):
        y, z = P[:, 1], P[:, 2]
        c = np.array([214, 218, 226], float)[None, :] * (0.96 + 0.05 * vn(P * np.array([2, 0.5, 3]), 65))[:, None]
        snap = ((y + z * (2.4 / 1.8)) % 1.3) < 0.1
        c[snap] *= 0.78
        c[z < -0.72] = np.array([244, 246, 250])
        return c
    def blr(y):
        if y < 16.8 or y > 24.4: return [None]
        top = 0.9 if y < 22.0 else 0.9 - (y - 22.0) / 2.4 * 1.8
        return [(-0.055, 0.055, -0.9, top)]
    M.prism_y(16.8, 24.4, 0.06, blr, bl, tol=0.03)
    return M.save('geometry.encroach_melee_box_cutter', OUT, 'box_cutter', (0, 6.0, 0))



def seg_box(M, P0, P1, w_lo, w_hi, half, col, nrm_sign=1):
    """y-z 평면의 곡선 조각: P0→P1 (cm (y, z)) 을 길이로, 법선 방향 w_lo~w_hi 폭, 두께 ±half 인 회전 큐브"""
    dy, dz = P1[0] - P0[0], P1[1] - P0[1]; L = math.hypot(dy, dz)
    a = math.degrees(math.atan2(dy, dz))
    ny, nz = math.cos(math.radians(a)) * nrm_sign, -math.sin(math.radians(a)) * nrm_sign
    c = ((P0[0] + P1[0]) / 2, (P0[1] + P1[1]) / 2)
    wm = (w_lo + w_hi) / 2; cy, cz = c[0] + ny * wm, c[1] + nz * wm
    hw = abs(w_hi - w_lo) / 2
    M.box((-half, cy - hw, cz - L / 2 * 1.04), (half, cy + hw, cz + L / 2 * 1.04), col, rot=(a, 0, 0), pivot=(0, cy, cz))


def bez(p0, p1, p2, p3, t):
    a, b, c, d = (1 - t) ** 3, 3 * (1 - t) ** 2 * t, 3 * (1 - t) * t * t, t ** 3
    return (a * p0[0] + b * p1[0] + c * p2[0] + d * p3[0], a * p0[1] + b * p1[1] + c * p2[1] + d * p3[1])


def paint_chip(colf, under=(70, 70, 74), amount=0.4, s=7):
    """칠 벗겨짐 (모서리 · 무작위)"""
    under = np.array(under, float)
    def col(f, P, n):
        c = colf(f, P, n); q = fbm(P * 0.75, s)
        m = np.clip((q - (0.7 - 0.1 * amount)) / 0.03, 0, 1)[:, None]
        return c * (1 - m) + under * (0.94 + 0.1 * vn(P * 2, s + 1))[:, None] * m
    return col


# =========================================================== 장도리 (사용감)
def claw_hammer():
    M = WM(16)
    wood = m_wood((176, 132, 84), (128, 88, 50), s=71, scale=1.0, dirt=0.6)
    M.round_y(10.5, 29.5, 0.35, lerp_profile([(10.5, 1.12), (20, 1.08), (27, 1.2), (29.5, 1.28)]), wood, ex=0.74, ez=1.0)
    rub = m_rubber((36, 36, 40), 72, ribs=(1.2, 11.0, 0.8))
    M.round_y(0.0, 11.6, 0.3, lerp_profile([(0, 1.62), (1.0, 1.42), (6, 1.32), (11.0, 1.36), (11.6, 1.2)]), rub, ex=0.78, ez=1.0)
    HY = 30.6
    head = paint_chip(m_steel((86, 90, 96), 0.05, 73, scratches=0.4), under=(150, 154, 160), amount=0.25)
    M.prism_y(28.0, 33.2, 0.25, lambda y: [(-1.05, 1.05, -1.7, 1.7), (-1.18, 1.18, -1.5, 1.5)] if y < 32.9 else [(-0.9, 0.9, -1.5, 1.5), (-1.0, 1.0, -1.3, 1.3)], head)
    face = m_steel((198, 202, 208), 0.04, 74, scratches=1.5)
    M.round_axis('z', -6.7, -1.7, 0.25, lerp_profile([(-6.7, 1.45), (-5.6, 1.5), (-4.6, 1.05), (-3.0, 0.95), (-1.7, 1.15)]),
                 lambda f, P, n: np.where((P[:, 2] < -6.45)[:, None], face(f, P, n), head(f, P, n)), c=(0, HY, 0))
    N = 22
    for side in (-1, 1):
        for i in range(N):                                                                 # 못뽑이 두 갈래 (뒤로 휘어 내려감)
            t0, t1 = i / N, (i + 1) / N
            P0 = bez((HY, 1.6), (HY + 0.6, 5.0), (HY - 0.4, 8.5), (HY - 3.6, 10.8), t0)
            P1 = bez((HY, 1.6), (HY + 0.6, 5.0), (HY - 0.4, 8.5), (HY - 3.6, 10.8), t1)
            hgt = 2.4 * (1 - 0.72 * ((t0 + t1) / 2) ** 0.9)
            gap = 0.0 if (t0 + t1) / 2 < 0.25 else 0.08 + 0.32 * ((t0 + t1) / 2 - 0.25) / 0.75
            wdt = 1.05 * (1 - 0.35 * (t0 + t1) / 2)
            x0, x1 = (gap, wdt) if side > 0 else (-wdt, -gap)
            if gap == 0.0 and side < 0: continue
            if gap == 0.0: x0, x1 = -wdt, wdt
            dy, dz = P1[0] - P0[0], P1[1] - P0[1]; L = math.hypot(dy, dz); a = math.degrees(math.atan2(dy, dz))
            cy, cz = (P0[0] + P1[0]) / 2, (P0[1] + P1[1]) / 2
            M.box((x0, cy - hgt / 2, cz - L / 2 * 1.05), (x1, cy + hgt / 2, cz + L / 2 * 1.05), head, rot=(a, 0, 0), pivot=(0, cy, cz))
    return M.save('geometry.encroach_melee_claw_hammer', OUT, 'claw_hammer', (0, 6.0, 0))


# =========================================================== 파이프렌치 18" (사용감)
def pipe_wrench():
    M = WM(14)
    red = paint_chip(m_steel((168, 38, 30), 0.05, 81, rust=0.1, scratches=0.4), under=(84, 82, 82), amount=0.35)
    def ib(y):                                                                              # I 형 자루
        k = 1 - 0.12 * y / 34
        return [(-0.55, 0.55, -1.9 * k, 1.9 * k), (-1.15, 1.15, 1.9 * k - 0.45, 1.9 * k), (-1.15, 1.15, -1.9 * k, -1.9 * k + 0.45)]
    M.prism_y(1.6, 34.0, 0.5, ib, red)
    M.round_axis('x', -1.15, 1.15, 2.3, lambda a: 1.85, red, c=(0, 1.9, 0))                  # 둥근 끝 (걸이 구멍은 칠)
    M.prism_y(33.4, 42.6, 0.4, lambda y: [(-1.55, 1.55, -2.5, 3.5), (-1.7, 1.7, -2.2, 3.2)], red)  # 머리 몸통
    jaw = m_steel((150, 154, 160), 0.06, 82, rust=0.2, scratches=0.5)
    M.prism_y(39.0, 45.8, 0.4, lambda y: [(-0.95, 0.95, 3.2, 4.5)], jaw)                           # 아래 턱
    M.prism_y(36.3, 38.2, 0.4, lambda y: [(-0.72, 0.72, 3.5, 8.8)], jaw)                           # 위 턱 기둥
    M.prism_y(38.2, 46.4, 0.4, lambda y: [(-0.95, 0.95, 7.2, 8.9 - 0.25 * max(0, (y - 44.5) / 1.9))], jaw)   # 위 턱 (갈고리)
    tooth = m_steel((196, 200, 206), 0.05, 83)
    for y in np.arange(39.4, 45.6, 0.42):
        M.box((-0.92, y, 4.45), (0.92, y + 0.26, 4.71), tooth, rot=(45, 0, 0), pivot=(0, y + 0.13, 4.5))
    for y in np.arange(38.8, 46.0, 0.42):
        M.box((-0.92, y, 6.95), (0.92, y + 0.26, 7.21), tooth, rot=(45, 0, 0), pivot=(0, y + 0.13, 7.2))
    knurl = lambda f, P, n: np.where(((np.arctan2(P[:, 0], P[:, 1] - 37.25) * 8) % 1.0 < 0.35)[:, None], 70.0, 130.0) * np.ones((1, 3))
    M.round_axis('z', 3.0, 5.4, 0.6, lambda a: 1.55, knurl, c=(0, 37.25, 0))                     # 조절 너트
    return M.save('geometry.encroach_melee_pipe_wrench', OUT, 'pipe_wrench', (0, 8.0, 0), wrot=(0, 180, 0))   # 턱이 앞(휘두르는 쪽)으로


# =========================================================== 프라이팬 28cm (쓰던 팬, 요리 겸용)
def frying_pan():
    M = WM(12)
    YC, R0, R1, ZB, ZT = 34.0, 11.4, 14.0, -2.6, 2.3
    inner = m_flat((40, 40, 44), 0.08, 91, 2.0)
    outer = m_steel((70, 70, 76), 0.05, 92)
    rimc = m_steel((176, 178, 182), 0.04, 93)
    def disc(r, z0, z1):
        return lambda y: [(-math.sqrt(max(0, r * r - (y - YC) ** 2)), math.sqrt(max(0, r * r - (y - YC) ** 2)), z0, z1)] if abs(y - YC) < r else [None]
    from m12_lib import RND
    for r, z0, z1, c in ((R0 + 0.25, ZB, ZB + 0.35, outer), (R0 + 0.65, ZB + 0.35, ZB + 0.5, inner)):   # 바닥 (16각 = 네모 4개)
        for k in range(8):                                                                           # 32각 (네모 8개)
            a = math.radians(5.625 + 11.25 * k); hx, hy = math.cos(a), math.sin(a)
            M.box((-hx * r, YC - hy * r, z0), (hx * r, YC + hy * r, z1), c)
    NS = 40
    phi = math.degrees(math.atan2(R1 - R0, ZT - ZB)); SL = math.hypot(R1 - R0, ZT - ZB)
    def wall(f, P, n):
        rr = np.hypot(P[:, 0], P[:, 1] - YC); rw = R0 + (R1 - R0) * np.clip((P[:, 2] - ZB) / (ZT - ZB), 0, 1)
        return np.where((rr < rw)[:, None], inner(f, P, n), outer(f, P, n))
    for i in range(NS):                                                                              # 벌어진 옆벽: 조각마다 바깥으로 기울임 (계단 없음)
        a = 360.0 * i / NS; sa, ca = math.sin(math.radians(a)), math.cos(math.radians(a))
        r = (R0 + R1) / 2; L = 2 * math.pi * R1 / NS * 1.14; cx, cy, cz = r * sa, YC + r * ca, (ZB + ZT) / 2
        M.box((cx - L / 2, cy - 0.2, cz - SL / 2 - 0.15), (cx + L / 2, cy + 0.2, cz + SL / 2), wall, rot=(phi, 0, a), pivot=(cx, cy, cz))
        L2 = 2 * math.pi * (R1 + 0.1) / NS * 1.08; cx, cy = (R1 + 0.1) * sa, YC + (R1 + 0.1) * ca
        M.box((cx - L2 / 2, cy - 0.24, ZT - 0.05), (cx + L2 / 2, cy + 0.24, ZT + 0.28), rimc, rot=(0, 0, a), pivot=(cx, cy, ZT))
    bake = m_rubber((30, 30, 32), 94)
    M.round_y(0.0, 18.8, 0.4, lerp_profile([(0, 1.0), (2, 1.15), (12, 1.05), (18.8, 1.3)]), bake, ex=1.0, ez=0.62,
              cz=lambda y: 1.0 + (19.5 - y) * 0.1)
    plate = m_steel((190, 192, 198), 0.04, 95)
    M.prism_y(18.2, 21.6, 0.3, lambda y: [(-1.25, 1.25, 0.1 + (21.6 - y) * 0.1, 1.9 + (21.6 - y) * 0.1)], plate)
    return M.save('geometry.encroach_melee_frying_pan', OUT, 'frying_pan', (0, 6.0, 1.6), wrot=(0, 180, 0))   # 팬 안쪽이 나를 보게


# =========================================================== 오함마 8파운드 (사용감)
def sledgehammer():
    M = WM(10)
    wood = m_wood((182, 140, 92), (134, 94, 56), s=101, scale=0.9, dirt=0.5)
    M.round_y(21.0, 88.0, 0.5, lerp_profile([(21, 1.6), (55, 1.5), (80, 1.55), (88, 1.75)]), wood, ex=0.72, ez=1.0)
    rub = m_rubber((34, 34, 38), 102, ribs=(1.5, 21.0, 1.2))
    M.round_y(0.0, 22.5, 0.4, lerp_profile([(0, 2.25), (1.4, 1.95), (12, 1.85), (22, 1.85), (22.5, 1.6)]), rub, ex=0.76, ez=1.0)
    head = paint_chip(m_steel((52, 54, 58), 0.05, 103, rust=0.08), under=(120, 122, 126), amount=0.3)
    face = m_steel((176, 180, 186), 0.06, 104, scratches=2.0)
    hc = lambda f, P, n: np.where((np.abs(P[:, 2]) > 8.1)[:, None], face(f, P, n), head(f, P, n))
    M.prism_y(86.5, 93.0, 0.3, lambda y: [(-3.15, 3.15, -7.9, 7.9), (-2.6, 2.6, -8.6, 8.6)] if 87.0 < y < 92.5 else [(-2.7, 2.7, -7.9, 7.9)], hc)
    M.box((-1.6, 92.9, -0.45), (1.6, 93.25, 0.45), m_steel((120, 122, 126), 0.05, 105))       # 쐐기
    return M.save('geometry.encroach_melee_sledgehammer', OUT, 'sledgehammer', (0, 8.0, 0))


# =========================================================== 권투 글러브 (새것, 오른쪽 — 왼쪽은 거울)
RED = np.array([178, 28, 26], float); WHITE = np.array([236, 234, 228], float)
GLOVE_Y = 18.2          # 손 뼈 안 주먹 가운데 (팔 큐브 y 20 = 주먹 끝)


def glove_one(M):
    """권투 글러브 (12/7 다시): 짧고 통통한 주먹 덩어리(앞이 뭉툭하게 둥긂) + 손등 쪽이 높이 솟은 패딩 + 옆에 붙은 엄지 + 원통 손목(찍찍이 띠).
    예전 것은 주먹 부분이 길고 굵기가 고르게 이어져 벙어리장갑처럼 보였음."""
    def leather(f, P, n):
        x, y, z = P[:, 0], P[:, 1], P[:, 2]
        c = RED[None, :] * (0.9 + 0.1 * fbm(P * 1.2, 111))[:, None]
        hl = np.clip((z - 4.0) / 6.0, 0, 1) * np.clip(1 - np.abs(x) / 9.0, 0, 1)                 # 손등 위 광택
        c = c * (1 + 0.18 * hl[:, None])
        st = (np.abs(x) < 0.2) & (z > 2.0) & (y > 11.5)                                           # 손등 가운데 이음선
        c[st] *= 0.75
        palm = (z < -5.6) & (y > 12) & (y < 25)                                                   # 손바닥 쪽 살짝 어두운 그립 판
        c[palm] *= 0.86
        return np.clip(c, 0, 255)
    def cuffc(f, P, n):
        y = P[:, 1]; c = RED[None, :] * (0.86 + 0.08 * vn(P * 3, 112))[:, None]
        c[y < 1.1] = WHITE * 0.95                                                                 # 손목 입구 흰 테
        return c
    def strapc(f, P, n):
        y = P[:, 1]; c = RED[None, :] * (0.78 + 0.08 * vn(P * 3, 113))[:, None]
        tr = (np.abs(y - 2.6) < 0.28) | (np.abs(y - 8.4) < 0.28); c[tr] = WHITE * 0.95             # 띠 가장자리 흰 줄
        return c
    M.round_y(0.0, 10.8, 0.5, lerp_profile([(0, 6.6), (10.8, 6.3)]), cuffc, ex=1.0, ez=1.04)        # 손목 (팔 큐브를 덮음)
    M.round_y(2.3, 8.7, 0.5, lambda y: 6.85, strapc, ex=1.0, ez=1.04)                                  # 찍찍이 띠
    YS, YE, RE = 10.2, 29.6, 7.0
    def endk(y):                                                                                       # 앞이 뭉툭한 둥근 끝 (초타원)
        if y <= YE - RE: return 1.0
        u = (y - (YE - RE)) / RE; return max(0.0, 1 - u ** 2.0) ** (1 / 2.0)
    def startk(y):                                                                                     # 손목에서 부풀어 오름
        u = min(1.0, (y - YS) / 4.0); return 0.72 + 0.28 * (1 - (1 - u) ** 2)
    xh = lambda y: lerp_profile([(YS, 8.6), (16, 9.3), (20, 9.6), (24, 9.0), (27, 8.2)])(y) * endk(y) * startk(y)     # 위에서 보면 앞이 둥글게 좁아짐
    ztop = lambda y: lerp_profile([(YS, 8.6), (16, 9.8), (21, 10.6), (25, 10.2)])(y) * (0.3 + 0.7 * endk(y)) * startk(y)   # 손등 쪽 높이 솟음
    zbot = lambda y: -lerp_profile([(YS, 8.4), (17, 8.2), (24, 7.6)])(y) * (0.35 + 0.65 * endk(y)) * startk(y)              # 손바닥 쪽은 덜 볼록
    from m12_lib import RND
    def body(y):
        a = xh(y); z1, z0 = ztop(y), zbot(y); zc, b = (z1 + z0) / 2, (z1 - z0) / 2
        if a < 0.05: return []
        return [(-hx * a, hx * a, zc - hz * b, zc + hz * b) for hx, hz in RND]
    M.prism_y(YS, YE, 0.25, body, leather, tol=0.05)
    M.round_y(12.5, 25.0, 0.4, lerp_profile([(12.5, 1.4), (15.5, 2.8), (20.5, 2.9), (25.0, 1.5)]), leather, cx=9.2, cz=-3.2, ex=0.85, ez=1.1)   # 엄지 (옆 · 손바닥 쪽)


def boxing_gloves():
    M = WM(7)
    for bone, sx in (('glove_r', 1), ('glove_l', -1)):
        # 손 뼈 쉼 자세: 팔 큐브 y 8(어깨 쪽) ~ 20(주먹 끝) → 글러브 길이(+y)를 팔 +y 그대로
        M.xf = dict(off=np.array([5.5 * sx / CM, GLOVE_Y / CM - 22.0, 8.0 / CM]), m=(sx, 1, 1), bone=bone)
        glove_one(M)
    M.xf = None
    return M.save('geometry.encroach_melee_boxing_gloves', OUT, 'boxing_gloves', (0, 22.0, 0),
                  extra_bones=(('glove_r', 'righthand', (5.5 / CM, GLOVE_Y / CM, 8.0 / CM)), ('glove_l', 'lefthand', (-5.5 / CM, GLOVE_Y / CM, 8.0 / CM))))


# =========================================================== 왜낫 (사용감)
def sickle():
    """왜낫 (12/7 다시): 긴 나무 자루(29cm) 끝에 쇠테 · 목쇠, 날은 자루에 거의 직각으로 앞(−z)으로 뻗어 끝이 살짝 아래로 휨 · 얇고 좁은 날(밑 3cm) ·
    날은 안쪽(아래, 자루 쪽). 예전 것은 날이 자루 끝에서 이어져 언월도처럼 올라가 보였음."""
    M = WM(16)
    wood = m_wood((168, 124, 78), (122, 84, 48), s=121, scale=1.2, dirt=0.5)
    M.round_y(0.0, 28.6, 0.4, lerp_profile([(0, 1.45), (1.2, 1.55), (10, 1.42), (28.6, 1.32)]), wood, ex=0.82, ez=1.0)   # 손에 쥐는 타원 자루
    st = m_steel((108, 110, 114), 0.06, 122, rust=0.35)
    M.round_y(27.4, 30.0, 0.4, lambda y: 1.5, st, ex=0.86, ez=1.0)                                   # 쇠테
    M.round_axis('x', -0.95, 0.95, 1.9, lambda a: 0.38, m_steel((150, 150, 154), 0.04, 125), c=(0, 28.7, 1.25))   # 못
    body = m_steel((118, 120, 124), 0.06, 123, rust=0.45, scratches=0.4)
    bev = m_steel((206, 208, 212), 0.05, 124, haze=0.4)
    edg = edge_glint((236, 238, 242))
    M.prism_y(29.6, 31.3, 0.3, lambda y: [(-0.3, 0.3, -1.3, 0.7)], body)                               # 목쇠 (자루에서 날로 꺾임)
    C = ((30.6, -0.9), (31.6, -7.5), (31.3, -15.5), (28.6, -22.0))                                     # 날 가운데 곡선 (목 → 끝): 앞으로 뻗다 끝이 아래로
    N = 44
    for i in range(N):
        t0, t1 = i / N, (i + 1) / N
        P0, P1 = bez(*C, t0), bez(*C, t1)
        tm = (t0 + t1) / 2
        w = 3.0 * (1 - tm ** 2.2) + 0.15                                                             # 날 폭 (끝으로 뾰족)
        # nrm −1: + 쪽 = 위(볼록 · 칼등), − 쪽 = 아래(오목 · 날)
        seg_box(M, P0, P1, -w * 0.05, w * 0.5, 0.1, body, -1)
        seg_box(M, P0, P1, -w * 0.32, -w * 0.05, 0.07, bev, -1)
        seg_box(M, P0, P1, -w * 0.5, -w * 0.32, 0.032, edg, -1)
    return M.save('geometry.encroach_melee_sickle', OUT, 'sickle', (0, 7.0, 0))


# =========================================================== 쇠스랑 (갈퀴 4 · 사용감)
def pitchfork():
    M = WM(10)
    wood = m_wood((170, 128, 80), (124, 86, 50), s=131, scale=0.9, dirt=0.7)
    M.round_y(0.0, 118.0, 0.6, lerp_profile([(0, 1.7), (2, 1.6), (60, 1.58), (118, 1.62)]), wood, ex=1.0, ez=1.0)
    st = m_steel((88, 90, 94), 0.06, 132, rust=0.6, scratches=0.4)
    M.round_y(115.8, 127.2, 0.4, lerp_profile([(115.8, 1.78), (121, 1.68), (127.2, 1.05)]), st)      # 소켓
    for side in (-1, 1):                                                                            # 갈퀴 다리 (x 로 벌어짐)
        pts = [(0.0, 126.4), (side * 3.0, 127.8), (side * 6.0, 129.6), (side * 6.75, 131.0)]
        for i in range(10):
            t0, t1 = i / 10, (i + 1) / 10
            a, b = bez(pts[0], pts[1], pts[2], pts[3], t0), bez(pts[0], pts[1], pts[2], pts[3], t1)
            dx, dy = b[0] - a[0], b[1] - a[1]; L = math.hypot(dx, dy); ang = math.degrees(math.atan2(dx, dy))
            cx, cy = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
            M.box((cx - 0.48, cy - L / 2 * 1.08, -0.48), (cx + 0.48, cy + L / 2 * 1.08, 0.48), st, rot=(0, 0, -ang), pivot=(cx, cy, 0))
    M.box((-2.6, 127.2, -0.45), (2.6, 128.4, 0.45), st)                                              # 가운데 이음
    for x0 in (-6.75, -2.25, 2.25, 6.75):
        y0 = 131.0 if abs(x0) > 5 else 128.0
        M.round_y(y0, 158.0, 1.2, lerp_profile([(y0, 0.52), (150, 0.38), (157, 0.1), (158, 0.03)]), st, cx=x0,
                  cz=lambda y: 0.8 * ((y - 130) / 28) ** 2 if y > 130 else 0.0, tol=0.07, quads=2)
    return M.save('geometry.encroach_melee_pitchfork', OUT, 'pitchfork', (0, 30.0, 0), tp=(0, 6.5, -2))


# =========================================================== 나무 창 (직접 깎음)
def wood_spear():
    M = WM(10)
    raw = m_wood((196, 160, 110), (150, 112, 68), s=141, scale=0.8, end=(206, 172, 120))
    def shaft(f, P, n):
        y = P[:, 1]; c = raw(f, P, n)
        kn = np.zeros(len(y), bool)
        for yk, zk in ((30, 0.8), (96, -0.6), (128, 0.5)):
            kn |= (np.hypot((y - yk) * 0.7, P[:, 2] - zk) < 0.55)
        c[kn] = np.array([110, 78, 44])
        ch = np.clip((y - 156) / 18, 0, 1)[:, None] ** 0.8                                          # 불에 그을린 끝
        c = c * (1 - 0.72 * ch) + np.array([34, 24, 16]) * 0.72 * ch
        facet = ((np.arctan2(P[:, 0], P[:, 2]) * 6 / math.pi + y * 0.15) % 1.0 < 0.12) & (y > 157)
        c[facet] *= 0.7
        return c
    wob = 0.0
    M.round_y(0.0, 157.0, 2.0, lerp_profile([(0, 1.72), (40, 1.78), (110, 1.66), (157, 1.5)]), shaft, tol=0.05)
    M.round_y(156.5, 179.5, 0.5, lambda y: 1.5 * (1 - ((y - 156.5) / 23.0) ** 1.15) + 0.02, shaft, tol=0.05)
    def cord(f, P, n):
        y, x, z = P[:, 1], P[:, 0], P[:, 2]
        k = ((y * 2.2 + np.arctan2(x, z) / math.pi) % 1.0)
        return np.array([214, 198, 160], float)[None, :] * (0.78 + 0.25 * (k < 0.55))[:, None]
    M.round_y(70.0, 84.0, 0.5, lambda y: 1.98, cord)
    return M.save('geometry.encroach_melee_wood_spear', OUT, 'wood_spear', (0, 77.0, 0))


FN = dict(sashimi=sashimi, cleaver=cleaver, machete=machete, box_cutter=box_cutter, boxing_gloves=boxing_gloves, sickle=sickle, pitchfork=pitchfork, wood_spear=wood_spear,
          claw_hammer=claw_hammer, pipe_wrench=pipe_wrench, frying_pan=frying_pan, sledgehammer=sledgehammer)
if __name__ == '__main__':
    FN[WID]()

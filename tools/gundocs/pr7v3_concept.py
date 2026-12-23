"""철관 저격총 PR-7 3차 디자인 — 콘셉트 3면도 (모델링 전에 보여 드리는 그림).
pr7v3_design.py 의 치수 · 곡선을 그대로 그림. 오른쪽 · 왼쪽 · 위 · 앞 + 세부 확대."""
import sys, math
import numpy as np, cv2
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, __file__.rsplit('/', 1)[0])
import pr7v3_design as D
from pr7v3_design import AX, SY, curve

OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pr7/철관저격총_3차_콘셉트3면도.png'
SS = 2
FONT = '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'
FONTR = '/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc'
CL = {k: np.array(v, np.float32) for k, v in D.COLORS.items()}
rng = np.random.default_rng(7)

def noise(h, w, cell, seed=0, oct=3):
    r = np.random.default_rng(seed); out = np.zeros((h, w), np.float32); a = 1.0; tot = 0
    for o in range(oct):
        c = max(2, cell / (2 ** o)); gh, gw = int(h / c) + 3, int(w / c) + 3
        g = r.random((gh, gw)).astype(np.float32)
        out += a * cv2.resize(g, (int(gw * c), int(gh * c)), interpolation=cv2.INTER_CUBIC)[:h, :w]; tot += a; a *= 0.5
    return out / tot

def anoise(h, w, cx, cy, seed=0, oct=3):
    """길쭉한 노이즈 (가로 cx · 세로 cy 픽셀 간격) — 나무결용."""
    r = np.random.default_rng(seed); out = np.zeros((h, w), np.float32); a = 1.0; tot = 0
    for o in range(oct):
        ccx = max(2.0, cx / (2 ** o)); ccy = max(1.0, cy / (2 ** o))
        gh, gw = int(h / ccy) + 3, int(w / ccx) + 3
        g = r.random((gh, gw)).astype(np.float32)
        out += a * cv2.resize(g, (int(gw * ccx), int(gh * ccy)), interpolation=cv2.INTER_CUBIC)[:h, :w]; tot += a; a *= 0.5
    return out / tot

class Cv:
    """한 장면. s = 픽셀/cm (SS 포함), 창 = 월드 x0..x1, y0..y1 (가로 축 u, 세로 축 v)."""
    def __init__(s, sc, u0, u1, v0, v1):
        s.s = sc; s.u0, s.v1 = u0, v1
        s.W = int((u1 - u0) * sc); s.H = int((v1 - v0) * sc)
        s.img = np.zeros((s.H, s.W, 3), np.float32); s.a = np.zeros((s.H, s.W), np.float32)
        yy, xx = np.mgrid[0:s.H, 0:s.W].astype(np.float32)
        s.U = u0 + (xx + 0.5) / sc; s.V = v1 - (yy + 0.5) / sc
    def px(s, u, v): return ((u - s.u0) * s.s, (s.v1 - v) * s.s)
    def poly(s, pts):
        m = np.zeros((s.H, s.W), np.uint8)
        p = np.array([s.px(u, v) for u, v in pts], np.float64) * 16
        cv2.fillPoly(m, [p.astype(np.int32)], 255, cv2.LINE_AA, 4)
        return m.astype(np.float32) / 255
    def ell(s, cu, cv_, ru, rv, ang=0):
        m = np.zeros((s.H, s.W), np.uint8)
        c = s.px(cu, cv_)
        cv2.ellipse(m, (int(c[0] * 16), int(c[1] * 16)), (max(1, int(ru * s.s * 16)), max(1, int(rv * s.s * 16))), ang, 0, 360, 255, -1, cv2.LINE_AA, 4)
        return m.astype(np.float32) / 255
    def line(s, pts, w):
        m = np.zeros((s.H, s.W), np.uint8)
        p = (np.array([s.px(u, v) for u, v in pts]) * 16).astype(np.int32)
        cv2.polylines(m, [p], False, 255, max(1, int(w * s.s)), cv2.LINE_AA, 4)
        return m.astype(np.float32) / 255
    def put(s, m, col, outline=True, ow=1.0):
        col = np.broadcast_to(col, s.img.shape) if np.ndim(col) == 1 else col
        mm = m[..., None]
        s.img = s.img * (1 - mm) + col * mm; s.a = np.maximum(s.a, m)
        if outline:
            k = max(2, int(ow * SS * 1.2))
            b = (m > 0.5).astype(np.uint8)
            e = cv2.erode(b, np.ones((k, k), np.uint8))
            edge = cv2.GaussianBlur((b - e).astype(np.float32), (3, 3), 0) * m
            s.img = s.img * (1 - edge[..., None] * 0.8) + np.array([18, 16, 15], np.float32) * edge[..., None] * 0.8
    # ---------- 칠 · 명암
    def bevel(s, m, R_cm=0.6, L=(-0.35, -0.94)):
        b = (m > 0.5).astype(np.uint8)
        d = cv2.distanceTransform(b, cv2.DIST_L2, 5).astype(np.float32)
        R = max(1.0, R_cm * s.s); e = np.clip(d / R, 0, 1)
        g = cv2.GaussianBlur(np.minimum(d, R), (0, 0), max(1.0, R * 0.25))
        gx = cv2.Sobel(g, cv2.CV_32F, 1, 0, ksize=3); gy = cv2.Sobel(g, cv2.CV_32F, 0, 1, ksize=3)
        n = np.sqrt(gx * gx + gy * gy) + 1e-6
        face = -(gx * L[0] + gy * L[1]) / n          # 바깥쪽이 빛 쪽이면 +
        rim = 1 - e
        return e, face * rim
    def cylinder(s, axis_v, segs, base, hi, spec=0.55, rough=0.0, lathe=0.0, horiz=True):
        """가로로 누운 원통 (segs = (u0,u1,r0,r1)). 빛은 위에서."""
        pts_top = []; pts_bot = []
        for (u0, u1, r0, r1) in segs:
            for t in np.linspace(0, 1, 6):
                u = u0 + (u1 - u0) * t; r = r0 + (r1 - r0) * t
                pts_top.append((u, axis_v + r)); pts_bot.append((u, axis_v - r))
        m = s.poly(pts_top + pts_bot[::-1])
        us = np.concatenate([np.linspace(a, b, 6) for a, b, _, _ in segs]); rs = np.concatenate([np.linspace(c, d, 6) for _, _, c, d in segs])
        r = np.interp(s.U, us, rs)
        t = np.clip((s.V - axis_v) / np.maximum(r, 1e-3), -1, 1)
        col = s.shade_round(t, base, hi, spec, rough)
        if lathe: col = col * (1 + lathe * np.sin(s.U * 55)[..., None])
        s.put(m, col)
        return m
    def shade_round(s, t, base, hi, spec=0.55, rough=0.0):
        n = np.sqrt(np.clip(1 - t * t, 0, 1))
        lam = np.clip(0.28 + 0.62 * n + 0.45 * t, 0.12, 1.25)
        sp = spec * np.exp(-((t - 0.52) / 0.1) ** 2) + 0.18 * spec * np.exp(-((t + 0.8) / 0.1) ** 2)
        col = base * lam[..., None] + (hi - base * 0.5) * sp[..., None]
        if rough: col = col * (1 - rough + 2 * rough * noise(s.H, s.W, 2, 3, 2)[..., None])
        return col
    def metal_flat(s, m, base, hi, R=0.25, gloss=0.5):
        e, f = s.bevel(m, R)
        lam = 0.78 + 0.35 * f + 0.06 * e
        col = base * lam[..., None] + (hi - base) * (np.clip(f, 0, 1) ** 3 * gloss)[..., None]
        s.put(m, col)
    def disc(s, m, cu, cv_, r, base, hi):
        du = (s.U - cu) / r; dv = (s.V - cv_) / r; d = np.sqrt(du * du + dv * dv)
        lam = 0.7 + 0.25 * dv - 0.1 * du
        ring = np.exp(-((d - 0.86) / 0.07) ** 2)
        col = base * lam[..., None] + (hi - base) * (0.35 * ring * np.clip(dv + 0.3, 0, 1))[..., None]
        s.put(m, col)

# ---------------- 나무 칠 (옆모습)
def wood(cv, m, side_axis=None, cheek=None):
    U, V = cv.U, cv.V
    cX = np.where(U > 52, 10.9, np.interp(U, [0, 10, 20, 28, 33, 37, 46], [8.3, 8.9, 9.6, 10.3, 10.8, 11.2, 11.0])) if side_axis is None else side_axis
    v = V - cX
    H, W = cv.H, cv.W
    sc = cv.s
    warp = (anoise(H, W, sc * 16, sc * 4.0, 11, 3) - 0.5) * 1.8 + (anoise(H, W, sc * 5, sc * 1.2, 12, 2) - 0.5) * 0.35
    kx, ky = 13.0, 7.7
    kd2 = ((U - kx) / 1.5) ** 2 + ((V - ky) / 0.62) ** 2
    rr = np.abs(v + 7.0) + warp + 0.7 * np.exp(-kd2 * 0.7)
    ph = (rr * 1.25) % 1.0
    late = np.exp(-((ph - 0.12) / 0.07) ** 2) + 0.35 * np.exp(-((ph - 0.55) / 0.18) ** 2)
    col = CL['wood_early'] * (1 - 0.85 * late[..., None]) + CL['wood_late'] * (0.85 * late[..., None])
    fig = anoise(H, W, sc * 12, sc * 3, 13, 3)
    col = col * (0.86 + 0.26 * fig[..., None])
    fine = anoise(H, W, sc * 2.0, max(1.0, sc * 0.07), 14, 2)
    col = col * (0.93 + 0.12 * fine[..., None])
    pore = anoise(H, W, sc * 0.45, max(1.0, sc * 0.05), 15, 1) > 0.8
    col = np.where(pore[..., None], col * 0.8, col)
    knot = kd2 < 0.3
    col = np.where(knot[..., None], np.array([66, 38, 20], np.float32) * (0.8 + 0.4 * np.clip(kd2 / 0.3, 0, 1))[..., None], col)
    e, f = cv.bevel(m, 1.05)
    lam = 0.9 + 0.22 * f + 0.06 * e
    col = col * lam[..., None]
    gloss = np.clip(f, 0, 1) ** 4 * 0.22 + np.exp(-((e - 0.55) / 0.12) ** 2) * np.clip(f + 0.4, 0, 1) * 0.05
    col = col + np.array([255, 236, 210], np.float32) * gloss[..., None] * 0.6
    cv.put(m, col, ow=1.2)

def checker(cv, pts, pitch=0.22):
    m = cv.poly(pts)
    a = (cv.U * 0.86 + cv.V * 0.5) / pitch; b = (cv.U * 0.86 - cv.V * 0.5) / pitch
    g = np.minimum(np.abs((a % 1) - 0.5), np.abs((b % 1) - 0.5))
    diamond = 0.75 + 0.35 * np.clip(g * 4, 0, 1)
    col = cv.img * (0.78 * diamond)[..., None]
    mm = m[..., None]; cv.img = cv.img * (1 - mm) + col * mm
    # 테두리 홈 한 줄
    b_ = (m > 0.5).astype(np.uint8); e_ = cv2.erode(b_, np.ones((3, 3), np.uint8))
    edge = (b_ - e_).astype(np.float32); cv.img *= (1 - 0.45 * edge)[..., None]

def leather_band(cv, pts, w=0.62):
    c = curve(pts, 10)
    up = []; dn = []
    for i, p in enumerate(c):
        q = c[min(i + 1, len(c) - 1)]; o = c[max(i - 1, 0)]
        dx, dy = q[0] - o[0], q[1] - o[1]; L = math.hypot(dx, dy) + 1e-9
        nx, ny = -dy / L, dx / L
        up.append((p[0] + nx * w, p[1] + ny * w)); dn.append((p[0] - nx * w, p[1] - ny * w))
    m = cv.poly(up + dn[::-1])
    e, f = cv.bevel(m, 0.3)
    col = CL['leather'] * (0.85 + 0.25 * noise(cv.H, cv.W, cv.s * 0.6, 21, 3))[..., None] * (0.85 + 0.25 * f)[..., None]
    cv.put(m, col)
    for side in (0.42, -0.42):
        sp = []
        for i, p in enumerate(c):
            q = c[min(i + 1, len(c) - 1)]; o = c[max(i - 1, 0)]
            dx, dy = q[0] - o[0], q[1] - o[1]; L = math.hypot(dx, dy) + 1e-9
            sp.append((p[0] - dy / L * side * w / 0.62 * 0.62, p[1] + dx / L * side * w / 0.62 * 0.62))
        st = cv.line(sp, 0.07)
        dash = (np.sin(cv.U * 12) > 0.1).astype(np.float32)
        cv.img = cv.img * (1 - (st * dash)[..., None] * 0.6) + np.array([210, 180, 130], np.float32) * (st * dash)[..., None] * 0.6
    return c

# ---------------- 옆모습 (오른쪽) — side='R' / 'L' (왼쪽은 오른쪽 전용 부품을 빼고 그린 뒤 좌우 뒤집음)
def side_view(sc, u0=-0.6, u1=111.6, v0=-0.8, v1=21.8, side='R'):
    cv = Cv(sc, u0, u1, v0, v1)
    # 멜빵 (가죽) — 뒤쪽에
    sl = leather_band(cv, D.SLING, 0.6)
    bx = D.BUCKLE_X; by = float(np.interp(bx, [p[0] for p in sl], [p[1] for p in sl]))
    bm = cv.poly([(bx - 0.9, by - 0.95), (bx + 0.9, by - 0.95), (bx + 0.9, by + 0.95), (bx - 0.9, by + 0.95)])
    ib = cv.poly([(bx - 0.55, by - 0.6), (bx + 0.55, by - 0.6), (bx + 0.55, by + 0.6), (bx - 0.55, by + 0.6)])
    cv.metal_flat(np.clip(bm - ib, 0, 1), CL['brass'], np.array([255, 236, 170], np.float32), 0.15, 0.7)
    km = cv.poly([(bx + 1.6, by - 0.85), (bx + 2.6, by - 0.85), (bx + 2.6, by + 0.85), (bx + 1.6, by + 0.85)])
    cv.put(km, CL['leather'] * 0.8)
    # 개머리 · 몸통
    so = D.stock_outline(10)
    sm = cv.poly(so)
    wood(cv, sm)
    checker(cv, curve(D.GRIP_CHECK + [D.GRIP_CHECK[0]], 6))
    checker(cv, D.FORE_CHECK)
    if side == 'L':      # 볼 받침 (왼쪽 면에 부풀린 판) — 외곽 홈선
        ch = curve([(10.5, 15.0), (12.0, 15.35), (22.5, 15.35), (24.2, 14.6), (23.4, 12.0), (20.0, 11.2), (12.5, 11.6), (10.4, 13.0), (10.5, 15.0)], 8)
        b = cv.line(ch, 0.09); cv.img = cv.img * (1 - 0.55 * b[..., None])
        hm = cv.poly(ch); e, f = cv.bevel(hm, 0.9)
        cv.img = cv.img * (1 + (0.12 * f * hm)[..., None])
    # 고무 어깨판 (뒤 곡선을 따라)
    bb = curve(D.BUTT_BACK, 8)
    pad = [(x - D.BUTT_PAD, y) for x, y in bb] + [(x + 0.05, y) for x, y in bb[::-1]]
    pm = cv.poly(pad)
    rib = (np.sin(cv.V * 9.0) > 0.55).astype(np.float32)
    e, f = cv.bevel(pm, 0.4)
    cv.put(pm, CL['rubber'] * (1 + 0.5 * rib + 0.4 * f)[..., None])
    # 손잡이 끝 덮개 · 바닥 쇠 · 방아쇠울 · 방아쇠
    cv.metal_flat(cv.poly(curve(D.GRIP_CAP_PIECE, 6)), CL['steel'], CL['steel_hi'], 0.2, 0.6)
    cv.metal_flat(cv.poly(D.FLOORPLATE), CL['steel'], CL['steel_hi'], 0.12, 0.6)
    gl = curve(D.GUARD, 6)
    cv.metal_flat(cv.line(gl, 0.42), CL['steel'], CL['steel_hi'], 0.15, 0.7)
    cv.metal_flat(cv.line(curve(D.TRIGGER, 5), 0.3), CL['bolt'] * 0.8, CL['steel_hi'], 0.1, 0.6)
    for (sx, sy) in (D.SWIVEL_R, D.SWIVEL_F):            # 멜빵 고리 받침 + 고리
        cv.metal_flat(cv.poly([(sx - 0.35, sy + 0.25), (sx + 0.35, sy + 0.25), (sx + 0.3, sy - 0.45), (sx - 0.3, sy - 0.45)]), CL['steel'], CL['steel_hi'], 0.1)
        rm = np.clip(cv.ell(sx, sy - 0.85, 0.55, 0.5) - cv.ell(sx, sy - 0.85, 0.36, 0.32), 0, 1)
        cv.metal_flat(rm, CL['steel'], CL['steel_hi'], 0.08)
    # 리시버 · 노리쇠 뒤
    cv.cylinder(AX, D.SHROUD, CL['bolt'], CL['steel_hi'], 0.7, lathe=0.02)
    cv.cylinder(AX, D.RECEIVER, CL['steel'], CL['steel_hi'], 0.6, lathe=0.015)
    if side == 'R':      # 탄피 나오는 구멍 + 안에 보이는 노리쇠
        x0, x1, y0, y1 = D.EJECT_PORT
        pm = cv.poly(curve([(x0 + 0.3, y0), (x1 - 0.3, y0), (x1, (y0 + y1) / 2), (x1 - 0.3, y1), (x0 + 0.3, y1), (x0, (y0 + y1) / 2), (x0 + 0.3, y0)], 3))
        cv.put(pm, np.array([16, 16, 18], np.float32))
        bm = cv.poly([(x0 + 0.15, y0 + 0.12), (x1 - 0.15, y0 + 0.12), (x1 - 0.15, y1 - 0.2), (x0 + 0.15, y1 - 0.2)]) * pm
        t = np.clip((cv.V - AX) / 1.0, -1, 1)
        cv.put(bm, cv.shade_round(t, CL['bolt'], CL['steel_hi'], 0.7), outline=False)
    cv.metal_flat(cv.poly([(34.6, AX + 1.0), (35.4, AX + 1.0), (35.4, AX - 1.0), (34.6, AX - 1.0)]) * 0, CL['steel'], CL['steel_hi'])
    # 총열 · 소염기
    cv.cylinder(AX, D.BARREL, CL['steel'], CL['steel_hi'], 0.6, lathe=0.012)
    bm = cv.cylinder(AX, D.BRAKE, CL['steel'] * 0.85, CL['steel_hi'], 0.55)
    for px_ in D.BRAKE_PORTS:
        cv.put(cv.ell(px_, AX, 0.36, 0.36), np.array([14, 14, 16], np.float32), ow=0.6)
        for dv in (0.95, -0.95):
            cv.put(cv.ell(px_, AX + dv, 0.34, 0.2), np.array([20, 20, 22], np.float32), ow=0.5)
    # 레일 · 조준경 받침 · 고리
    x0, x1, y0, y1 = D.RAIL
    cv.metal_flat(cv.poly([(x0, y0), (x1, y0), (x1, y1), (x0, y1)]), CL['anod'], CL['steel_hi'], 0.1)
    for (r0, r1) in D.RINGS:
        bm = cv.poly([(r0 - 0.35, y1), (r1 + 0.35, y1), (r1, SY - D.RING_R + 0.2), (r0, SY - D.RING_R + 0.2)])
        cv.metal_flat(bm, CL['anod'], CL['steel_hi'], 0.15)
        cv.disc(cv.ell((r0 + r1) / 2, (y1 + SY - D.RING_R) / 2, 0.3, 0.3), (r0 + r1) / 2, (y1 + SY - D.RING_R) / 2, 0.3, CL['bolt'], CL['steel_hi'])
    # 조준경
    cv.cylinder(SY, D.SCOPE[2:7], CL['scope'], np.array([150, 156, 166], np.float32), 0.5)
    cv.cylinder(SY, [D.SCOPE[1]], CL['rubber'], np.array([90, 90, 92], np.float32), 0.25)
    for seg in (D.SCOPE[0], D.SCOPE[7]):                 # 접이식 렌즈 덮개 (닫힘) + 위 경첩
        cv.cylinder(SY, [seg], CL['anod'], CL['steel_hi'], 0.5)
        hx = seg[0] if seg is D.SCOPE[0] else seg[1] - 0.6
        cv.metal_flat(cv.poly([(hx, SY + seg[2]), (hx + 0.6, SY + seg[2]), (hx + 0.6, SY + seg[2] + 0.35), (hx, SY + seg[2] + 0.35)]), CL['anod'], CL['steel_hi'], 0.08)
    x0, x1, r = D.TURRET_SADDLE
    cv.cylinder(SY, [(x0, x0 + 0.5, 1.27, r), (x0 + 0.5, x1 - 0.5, r, r), (x1 - 0.5, x1, r, 1.27)], CL['scope'], np.array([150, 156, 166], np.float32), 0.5)
    tx0, tx1, ty0, ty1 = D.TURRET_TOP
    tm = cv.poly([(tx0, ty0), (tx1, ty0), (tx1, ty1), (tx0, ty1)])
    tt = np.clip((cv.U - (tx0 + tx1) / 2) / ((tx1 - tx0) / 2), -1, 1)
    knurl = 1 + 0.18 * (np.sin(cv.U * 40) > 0) * (cv.V > ty0 + 0.45)
    cv.put(tm, cv.shade_round(-tt * 0.6 + 0.2, CL['anod'], CL['steel_hi'], 0.4) * knurl[..., None])
    for (r0, r1) in D.RINGS:
        cv.cylinder(SY, [(r0, r1, D.RING_R, D.RING_R)], CL['anod'], CL['steel_hi'], 0.45)
        cv.put(cv.line([(r0, SY + 1.05), (r1, SY + 1.05)], 0.05), np.array([20, 20, 22], np.float32), outline=False)
        for xx in (r0 + 0.38, r1 - 0.38):
            cv.disc(cv.ell(xx, SY + 1.32, 0.17, 0.17), xx, SY + 1.32, 0.17, CL['bolt'], CL['steel_hi'])
    if side == 'R':
        cx, r = D.TURRET_SIDE
        cv.disc(cv.ell(cx, SY, r, r), cx, SY, r, CL['anod'], CL['steel_hi'])
        cv.put(cv.ell(cx, SY, r * 0.55, r * 0.55), CL['anod'] * 0.8, ow=0.5)
        # 노리쇠 손잡이 (맨 앞)
        hl = curve(D.BOLT_HANDLE, 6)
        hm = cv.line(hl, 0.62)
        cv.metal_flat(hm, CL['bolt'], CL['steel_hi'], 0.25, 0.9)
        kx, ky, rx, ry = D.BOLT_KNOB
        km = cv.ell(kx, ky, rx, ry, 0)
        du = (cv.U - kx) / rx; dv = (cv.V - ky) / ry; d2 = np.clip(du * du + dv * dv, 0, 1); nz = np.sqrt(1 - d2)
        lam = np.clip(0.25 + 0.55 * nz + 0.45 * dv - 0.2 * du, 0.1, 1.3)
        sp = np.exp(-(((du + 0.3) ** 2 + (dv - 0.45) ** 2) / 0.05))
        cv.put(km, CL['bolt'] * lam[..., None] + np.array([255, 255, 255], np.float32) * (0.8 * sp)[..., None])
    return cv

def finish(cv):
    rgb = cv.img.clip(0, 255).astype(np.uint8); a = (cv.a.clip(0, 1) * 255).astype(np.uint8)
    im = Image.fromarray(np.dstack([rgb, a]), 'RGBA')
    return im.resize((cv.W // SS, cv.H // SS), Image.LANCZOS)

# ---------------- 위에서 본 모습 (u = X, v = Z, 위쪽 = 총의 왼쪽)
def top_view(sc, u0=-0.6, u1=111.6, v0=-5.6, v1=5.0):
    cv = Cv(sc, u0, u1, v0, v1)
    xs = np.linspace(1.6, 86.8, 260)
    c0, c1, th = D.CHEEK
    def bump(x): return th * np.clip(np.sin(np.clip((x - c0) / (c1 - c0), 0, 1) * math.pi) * 1.4, 0, 1)
    up = [(x, D.stock_hw(x) + bump(x)) for x in xs]; dn = [(x, -D.stock_hw(x)) for x in xs]
    sm = cv.poly(up + dn[::-1])
    wood(cv, sm, side_axis=0.0 * cv.V + 0.0)
    pad = cv.poly([(0.05, 1.95), (1.65, 2.0), (1.65, -2.0), (0.05, -1.95)])
    cv.put(pad, CL['rubber'] * (1 + 0.4 * (np.sin(cv.U * 9) > 0.5))[..., None])
    cv.cylinder(0, D.SHROUD, CL['bolt'], CL['steel_hi'], 0.7)
    cv.cylinder(0, D.RECEIVER, CL['steel'], CL['steel_hi'], 0.6)
    cv.cylinder(0, D.BARREL, CL['steel'], CL['steel_hi'], 0.6)
    cv.cylinder(0, D.BRAKE, CL['steel'] * 0.85, CL['steel_hi'], 0.55)
    for px_ in D.BRAKE_PORTS:
        for dv in (0.95, -0.95): cv.put(cv.ell(px_, dv, 0.34, 0.2), np.array([20, 20, 22], np.float32), ow=0.5)
    # 노리쇠 손잡이 (오른쪽 = 아래)
    cv.metal_flat(cv.line([(38.4, -1.5), (38.0, -2.6), (37.2, -3.6)], 0.62), CL['bolt'], CL['steel_hi'], 0.25, 0.9)
    km = cv.ell(36.75, -4.2, 0.85, 0.75)
    du = (cv.U - 36.75) / 0.85; dv = (cv.V + 4.2) / 0.75; nz = np.sqrt(np.clip(1 - du * du - dv * dv, 0, 1))
    cv.put(km, CL['bolt'] * np.clip(0.25 + 0.55 * nz + 0.4 * dv, 0.1, 1.3)[..., None] + 255 * (0.7 * np.exp(-((du + 0.3) ** 2 + (dv - 0.4) ** 2) / 0.05))[..., None])
    # 조준경 (리시버 위를 덮음)
    for (r0, r1) in D.RINGS:
        cv.metal_flat(cv.poly([(r0 - 0.35, 1.25), (r1 + 0.35, 1.25), (r1 + 0.35, -1.25), (r0 - 0.35, -1.25)]), CL['anod'], CL['steel_hi'], 0.15)
    x0, x1, r = D.TURRET_SADDLE
    tx0, tx1 = D.TURRET_TOP[:2]
    cv.metal_flat(cv.poly([(tx0, -r), (tx1, -r), (tx1, -2.45), (tx0, -2.45)]), CL['anod'], CL['steel_hi'], 0.2)
    cv.cylinder(0, D.SCOPE[2:7], CL['scope'], np.array([150, 156, 166], np.float32), 0.5)
    cv.cylinder(0, [D.SCOPE[1]], CL['rubber'], np.array([90, 90, 92], np.float32), 0.25)
    cv.cylinder(0, [D.SCOPE[0], D.SCOPE[7]][0:1], CL['anod'], CL['steel_hi'], 0.5)
    cv.cylinder(0, [D.SCOPE[7]], CL['anod'], CL['steel_hi'], 0.5)
    cv.cylinder(0, [(x0, x0 + 0.5, 1.27, r), (x0 + 0.5, x1 - 0.5, r, r), (x1 - 0.5, x1, r, 1.27)], CL['scope'], np.array([150, 156, 166], np.float32), 0.5)
    cv.disc(cv.ell((tx0 + tx1) / 2, 0, 0.92, 0.92), (tx0 + tx1) / 2, 0, 0.92, CL['anod'], CL['steel_hi'])
    for (r0, r1) in D.RINGS:
        cv.cylinder(0, [(r0, r1, D.RING_R, D.RING_R)], CL['anod'], CL['steel_hi'], 0.45)
        for xx in (r0 + 0.38, r1 - 0.38):
            cv.disc(cv.ell(xx, 0, 0.17, 0.17), xx, 0, 0.17, CL['bolt'], CL['steel_hi'])
    return cv

# ---------------- 앞에서 본 모습 (u = Z 반대: 총의 왼쪽이 그림 오른쪽, v = Y)
def front_view(sc):
    cv = Cv(sc, -6.0, 6.0, -0.8, 21.8)
    far = CL['wood_early'] * 0.62
    bt = cv.poly(curve([(-2.0, 2.6), (2.0, 2.6), (2.0, 15.7), (1.4, 15.8), (-1.4, 15.8), (-2.0, 15.7), (-2.0, 2.6)], 3))
    e, f = cv.bevel(bt, 0.9); cv.put(bt, far[None, None] * (0.85 + 0.2 * f)[..., None])
    ck = cv.ell(2.15, 13.3, 0.55, 2.1); cv.put(ck, far * 0.92)
    gp = cv.poly([(-1.58, 4.4), (1.58, 4.4), (1.58, 9.7), (-1.58, 9.7)]); e, f = cv.bevel(gp, 0.7)
    cv.put(gp, far[None, None] * 1.05 * (0.85 + 0.2 * f)[..., None])
    cv.put(cv.line([(-0.6, 9.0), (-0.6, 0.4)], 1.0), CL['leather'] * 0.9)          # 멜빵 (아래로 늘어짐)
    cv.metal_flat(cv.line([(0.0, 9.6), (0.0, 6.9)], 0.42), CL['steel'], CL['steel_hi'], 0.15)
    kx = -4.2; ky = AX - 3.15
    cv.metal_flat(cv.line([(-1.6, AX + 0.2), (-3.0, AX - 1.4), (-3.9, ky + 0.5)], 0.6), CL['bolt'], CL['steel_hi'], 0.25, 0.9)
    km = cv.ell(kx, ky, 0.78, 0.9)
    du = (cv.U - kx) / 0.78; dv = (cv.V - ky) / 0.9; nz = np.sqrt(np.clip(1 - du * du - dv * dv, 0, 1))
    cv.put(km, CL['bolt'] * np.clip(0.25 + 0.55 * nz + 0.45 * dv, 0.1, 1.3)[..., None] + 255 * (0.7 * np.exp(-((du + 0.3) ** 2 + (dv - 0.4) ** 2) / 0.05))[..., None])
    rc = cv.ell(0, AX, 1.75, 1.75); cv.disc(rc, 0, AX, 1.75, CL['steel'], CL['steel_hi'])
    for z in (-1.15, 1.15):
        pass
    bm = cv.poly([(-1.15, AX + 1.6), (1.15, AX + 1.6), (0.75, SY - 1.4), (-0.75, SY - 1.4)]); cv.metal_flat(bm, CL['anod'], CL['steel_hi'], 0.15)
    cv.metal_flat(cv.poly([(-0.92, SY + 1.4), (0.92, SY + 1.4), (0.92, SY + 2.6), (-0.92, SY + 2.6)]), CL['anod'], CL['steel_hi'], 0.2)
    cv.metal_flat(cv.poly([(-2.45, SY - 0.9), (-1.4, SY - 0.9), (-1.4, SY + 0.9), (-2.45, SY + 0.9)]), CL['anod'], CL['steel_hi'], 0.2)
    oc = cv.ell(0, SY, 2.05, 2.05); cv.disc(oc, 0, SY, 2.05, CL['anod'], CL['steel_hi'])
    cv.put(cv.ell(0, SY, 1.55, 1.55), CL['anod'] * 0.82, ow=0.6)
    cv.metal_flat(cv.poly([(-0.3, SY + 2.05), (0.3, SY + 2.05), (0.3, SY + 2.4), (-0.3, SY + 2.4)]), CL['anod'], CL['steel_hi'], 0.06)
    fm = cv.poly(curve([(-1.7, 9.75), (1.7, 9.75), (1.78, 11.2), (1.5, 12.15), (-1.5, 12.15), (-1.78, 11.2), (-1.7, 9.75)], 3))
    e, f = cv.bevel(fm, 0.8); cv.put(fm, CL['wood_early'][None, None] * (0.75 + 0.25 * f)[..., None])
    cv.metal_flat(cv.poly([(-0.3, 9.75), (0.3, 9.75), (0.3, 9.25), (-0.3, 9.25)]), CL['steel'], CL['steel_hi'], 0.08)
    rm = np.clip(cv.ell(0, 8.85, 0.14, 0.55) , 0, 1); cv.metal_flat(rm, CL['steel'], CL['steel_hi'], 0.05)
    br = cv.ell(0, AX, 1.38, 1.38); cv.disc(br, 0, AX, 1.38, CL['steel'] * 0.85, CL['steel_hi'])
    for z in (-1.3, 1.3):
        cv.put(cv.ell(z, AX, 0.12, 0.34), np.array([14, 14, 16], np.float32), outline=False)
    cv.put(cv.ell(0, AX, 0.45, 0.45), np.array([8, 8, 10], np.float32), ow=0.6)
    return cv

# ---------------- 조립
if __name__ == '__main__':
    import os
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    S = 16.5
    R = finish(side_view(S * SS, side='R'))
    Lc = side_view(S * SS, side='L'); L = finish(Lc).transpose(Image.FLIP_LEFT_RIGHT)
    T = finish(top_view(S * SS))
    F = finish(front_view(34 * SS))
    DT = finish(side_view(30 * SS, 28.6, 58.0, 3.6, 21.6, side='R'))          # 세부: 리시버 · 노리쇠 · 손잡이
    DB = finish(side_view(30 * SS, 99.0, 111.4, 10.6, 15.6, side='R'))        # 세부: 총구
    W, H = 2100, 2620
    img = Image.new('RGB', (W, H), (234, 230, 220)); d = ImageDraw.Draw(img)
    for x in range(0, W, 30): d.line([(x, 0), (x, H)], fill=(226, 222, 211))
    for y in range(0, H, 30): d.line([(0, y), (W, y)], fill=(226, 222, 211))
    FT = ImageFont.truetype(FONT, 40); FH = ImageFont.truetype(FONT, 28); FS = ImageFont.truetype(FONTR, 21); FL = ImageFont.truetype(FONTR, 19)
    d.text((40, 26), '잠식 총기 3면도 — 철관 저격총 PR-7 · 3차 디자인 (처음부터 새로)', font=FT, fill=(28, 28, 28))
    d.text((40, 80), '녹슨 바퀴 정비소의 선반 · 밀링으로 공들여 깎은 볼트액션 — 사제지만 "공방 작품". 매끈한 몸통 · 잘 다듬은 호두나무 · 가죽 멜빵 · 전체 약 111cm', font=FS, fill=(70, 66, 60))
    def head(x, y, t): d.text((x, y), t, font=FH, fill=(30, 30, 30))
    def lab(view_img, ox, oy, sc, u0, v1, pt, text, tx, ty, mirror=False, Wv=None):
        u, v = pt
        px = (u - u0) * sc; py = (v1 - v) * sc
        if mirror: px = Wv - px
        X, Y = ox + px, oy + py
        tw = d.textlength(text, font=FL)
        bx0 = tx; bx1 = tx + tw + 12
        d.rectangle([bx0, ty, bx1, ty + 28], fill=(246, 243, 236), outline=(60, 60, 60))
        d.text((tx + 6, ty + 2), text, font=FL, fill=(30, 30, 30))
        ax = min(max(X, bx0), bx1); ay = ty + 28 if Y > ty else ty
        d.line([(ax, ay), (X, Y)], fill=(50, 50, 50), width=1); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    # ① 오른쪽
    head(40, 122, '① 오른쪽 면'); oy = 200; ox = 60
    img.paste(R, (ox, oy), R)
    u0, v1 = -0.6, 21.8
    labs = [((0.6, 9.0), '고무 어깨판 (뒤 곡선 따라 부드럽게)', 40, 160),
            ((18.0, 14.6), '호두나무 한 몸 개머리 — 볼 받침 높인 콤', 250, 200),
            ((36.2, 18.4), '접이식 렌즈 덮개 (조준 때 젖힘)', 560, 120),
            ((50.8, 21.0), '눈금 조절 손잡이 (위 · 오른쪽)', 860, 120),
            ((64.0, 20.3), '4배 고정 조준경', 1300, 120),
            ((80.0, 13.0), '선반으로 깎은 테이퍼 총열 (뿌리 단 · 가는 끝)', 1460, 200),
            ((106.5, AX + 1.3), '둥근 구멍 소염기 (3줄 × 4)', 1660, 160),
            ((36.55, AX - 3.15), '배 모양 쇠머리 노리쇠 손잡이', 520, 640),
            ((34.6, 6.9), '손잡이 체커링 (마름모 무늬)', 160, 600),
            ((42.0, 7.0), '둥글게 굽힌 방아쇠울', 760, 640),
            ((47.0, AX + 0.7), '탄피 구멍 (안에 노리쇠)', 900, 600),
            ((70.0, 10.9), '앞손잡이 체커링 · 둥근 앞코', 1300, 640),
            ((30.0, 0.35), '가죽 멜빵 (박음질 · 놋쇠 버클)', 360, 680),
            ((45.75, AX + 2.2), '밀링 레일 + 조준경 고리 2개', 1150, 160)]
    for p, t, tx, ty in labs:
        lab(R, ox, oy, S, u0, v1, p, t, tx, ty)
    # ② 왼쪽
    head(40, 740, '② 왼쪽 면'); oy2 = 800
    img.paste(L, (ox, oy2), L)
    Wv = L.width
    def lpos(u, v): return (ox + Wv - (u - u0) * S, oy2 + (v1 - v) * S)
    # 새김: PR-7 + 바퀴 도장 (지어낸 모양)
    tx_, ty_ = lpos(41.5, AX + 0.6)
    FE = ImageFont.truetype(FONT, 17); d.text((tx_ - d.textlength('PR-7', font=FE) / 2, ty_), 'PR-7', font=FE, fill=(150, 156, 164))
    wx, wy = lpos(*D.ENGRAVE['wheel'])
    d.ellipse([wx - 11, wy - 11, wx + 11, wy + 11], outline=(150, 156, 164), width=2); d.ellipse([wx - 3, wy - 3, wx + 3, wy + 3], outline=(150, 156, 164), width=2)
    for k in range(6):
        a_ = k * math.pi / 3; d.line([(wx + 3 * math.cos(a_), wy + 3 * math.sin(a_)), (wx + 10 * math.cos(a_), wy + 10 * math.sin(a_))], fill=(150, 156, 164), width=1)
    for p, t, tx, ty in [((17.0, 15.0), '볼 받침 (왼쪽 면에 볼록하게 깎음)', 1500, 790),
                         ((50.0, AX), '새김: 녹슨 바퀴 공방 바퀴 도장', 960, 790),
                         ((41.5, AX - 0.2), '새김: PR-7', 1000, 1240)]:
        X, Y = lpos(*p)
        tw = d.textlength(t, font=FL); d.rectangle([tx, ty, tx + tw + 12, ty + 28], fill=(246, 243, 236), outline=(60, 60, 60)); d.text((tx + 6, ty + 2), t, font=FL, fill=(30, 30, 30))
        d.line([(min(max(X, tx), tx + tw + 12), ty + 28 if Y > ty else ty), (X, Y)], fill=(50, 50, 50)); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    # ③ 위 · ④ 앞
    head(40, 1330, '③ 위에서 (노리쇠 손잡이 · 눈금 손잡이 = 오른쪽 = 아래)')
    img.paste(T, (ox, 1380), T)
    head(40, 1580, '④ 앞에서'); img.paste(F, (110, 1630), F)
    head(520, 1580, '⑤ 세부 — 리시버 · 노리쇠 · 손잡이'); img.paste(DT, (520, 1630), DT)
    head(1500, 1580, '⑥ 세부 — 총구'); img.paste(DB, (1500, 1640), DB)
    head(1500, 1830, '⑦ 세부 — 나무결 (개머리)'); WD = finish(side_view(30 * SS, 6.0, 25.0, 4.0, 16.0, side='R')).crop((0, 30, 540, 330)); img.paste(WD, (1500, 1890), WD)
    # 색 · 재질 줄
    y = 2470
    d.text((40, y - 40), '재질 · 색', font=FH, fill=(30, 30, 30))
    sw = [('호두나무 (기름 마감)', D.COLORS['wood_early']), ('나무결 진한 줄', D.COLORS['wood_late']), ('청색 처리 강철', D.COLORS['steel']), ('연마한 노리쇠', D.COLORS['bolt']),
          ('조준경 무광 검정', D.COLORS['scope']), ('고리 · 덮개 (어두운 회색)', D.COLORS['anod']), ('가죽 멜빵', D.COLORS['leather']), ('놋쇠 버클', D.COLORS['brass']), ('고무 어깨판', D.COLORS['rubber'])]
    x = 40
    for t, c in sw:
        d.rectangle([x, y, x + 34, y + 34], fill=tuple(c), outline=(40, 40, 40)); d.text((x + 42, y + 5), t, font=FL, fill=(40, 40, 40)); x += 42 + d.textlength(t, font=FL) + 26
    d.text((40, 2540), '수치 · 동작은 1 · 2차와 같음 (단발 · 120발 내구 · 4배 · .308) — 이 그림이 통과하면 이 곡선 그대로 모델링', font=FS, fill=(70, 66, 60))
    img.save(OUT); print(OUT, img.size)

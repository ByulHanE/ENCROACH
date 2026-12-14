"""철관 저격총 PR-7 4차 디자인 — 콘셉트 3면도 (갱단이 주워 고친 군용 볼트액션 저격총).
pr7v4_design.py 의 치수 · 곡선을 그대로 그림. 그림 도구(Cv 등)는 pr7v3_concept 것을 씀."""
import sys, math
import numpy as np, cv2
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, __file__.rsplit('/', 1)[0])
import pr7v4_design as D
from pr7v4_design import AX, SY, curve
from pr7v3_concept import Cv, anoise, noise, finish, SS, FONT, FONTR

OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pr7/철관저격총_4차_콘셉트3면도.png'
CL = {k: np.array(v, np.float32) for k, v in D.COLORS.items()}
HI = CL['steel_hi']; DARK = np.array([14, 14, 16], np.float32)

def wood(cv, m, axis_fn=None, R=1.0):
    U, V = cv.U, cv.V; H, W = cv.H, cv.W; sc = cv.s
    cX = axis_fn(U, V) if axis_fn else np.where(U > 52, 10.9, np.interp(U, [0, 10, 20, 28, 33, 37, 46], [8.1, 8.7, 9.4, 10.1, 10.8, 11.2, 11.0]))
    v = V - cX
    warp = (anoise(H, W, sc * 16, sc * 4.0, 11, 3) - 0.5) * 1.8 + (anoise(H, W, sc * 5, sc * 1.2, 12, 2) - 0.5) * 0.35
    rr = np.abs(v + 7.0) + warp
    ph = (rr * 1.4) % 1.0
    late = np.exp(-((ph - 0.12) / 0.07) ** 2) + 0.35 * np.exp(-((ph - 0.55) / 0.18) ** 2)
    col = CL['wood_early'] * (1 - 0.8 * late[..., None]) + CL['wood_late'] * (0.8 * late[..., None])
    col = col * (0.86 + 0.26 * anoise(H, W, sc * 12, sc * 3, 13, 3)[..., None])
    col = col * (0.93 + 0.12 * anoise(H, W, sc * 2.0, max(1.0, sc * 0.07), 14, 2)[..., None])
    col = np.where((anoise(H, W, sc * 0.45, max(1.0, sc * 0.05), 15, 1) > 0.82)[..., None], col * 0.8, col)
    e, f = cv.bevel(m, R)
    col = col * (0.9 + 0.24 * f + 0.05 * e)[..., None]
    gloss = np.clip(f, 0, 1) ** 4 * 0.2
    col = col + np.array([255, 236, 210], np.float32) * gloss[..., None] * 0.5
    cv.put(m, col, ow=1.2)

def band(cv, pts, w, color, stitch=None, seed=21):
    c = curve(pts, 10); up = []; dn = []; nrm = []
    for i, p in enumerate(c):
        q = c[min(i + 1, len(c) - 1)]; o = c[max(i - 1, 0)]
        dx, dy = q[0] - o[0], q[1] - o[1]; L = math.hypot(dx, dy) + 1e-9; nx, ny = -dy / L, dx / L; nrm.append((nx, ny))
        up.append((p[0] + nx * w, p[1] + ny * w)); dn.append((p[0] - nx * w, p[1] - ny * w))
    m = cv.poly(up + dn[::-1]); e, f = cv.bevel(m, 0.25)
    weave = 1 + 0.06 * (np.sin(cv.U * 26) > 0) + 0.05 * (np.sin(cv.V * 26) > 0)
    col = color * (0.85 + 0.22 * noise(cv.H, cv.W, cv.s * 0.5, seed, 3))[..., None] * (0.86 + 0.25 * f)[..., None] * weave[..., None]
    cv.put(m, col)
    if stitch is not None:
        for sd in (0.7, -0.7):
            sp = [(p[0] + n[0] * sd * w, p[1] + n[1] * sd * w) for p, n in zip(c, nrm)]
            st = cv.line(sp, 0.06) * (np.sin(cv.U * 12) > 0.1)
            cv.img = cv.img * (1 - st[..., None] * 0.6) + stitch * st[..., None] * 0.6
    return c

def ball(cv, cx, cy, rx, ry, base):
    km = cv.ell(cx, cy, rx, ry)
    du = (cv.U - cx) / rx; dv = (cv.V - cy) / ry; nz = np.sqrt(np.clip(1 - du * du - dv * dv, 0, 1))
    lam = np.clip(0.25 + 0.55 * nz + 0.45 * dv - 0.2 * du, 0.1, 1.3)
    sp = np.exp(-(((du + 0.3) ** 2 + (dv - 0.45) ** 2) / 0.05))
    cv.put(km, base * lam[..., None] + np.array([255, 255, 255], np.float32) * (0.7 * sp)[..., None])

def rect(cv, x0, y0, x1, y1): return cv.poly([(x0, y0), (x1, y0), (x1, y1), (x0, y1)])

def side_view(sc, u0=-0.6, u1=114.8, v0=-1.4, v1=22.4, side='R'):
    cv = Cv(sc, u0, u1, v0, v1)
    # 멜빵: 국방색 천 끈 + 쇠 고리 · 쇠 버클
    sl = band(cv, D.SLING, 0.62, CL['canvas'], stitch=np.array([60, 62, 46], np.float32))
    bx = D.BUCKLE_X; by = float(np.interp(bx, [p[0] for p in sl], [p[1] for p in sl]))
    cv.metal_flat(np.clip(rect(cv, bx - 0.9, by - 0.95, bx + 0.9, by + 0.95) - rect(cv, bx - 0.55, by - 0.6, bx + 0.55, by + 0.6), 0, 1), CL['steel'], HI, 0.15, 0.6)
    # 개머리 · 앞나무
    sm = cv.poly(D.stock_outline(10))
    wood(cv, sm)
    # 쇠 개머리판 (뒤 곡선 따라)
    bb = curve(D.BUTT_BACK, 8)
    cv.metal_flat(cv.poly([(x - D.BUTTPLATE, y) for x, y in bb] + [(x + 0.05, y) for x, y in bb[::-1]]), CL['steel'], HI, 0.15, 0.6)
    for yy in (4.0, 12.6):
        cv.disc(cv.ell(0.9, yy, 0.2, 0.2), 0.9, yy, 0.2, CL['bolt'], HI)
    # 가죽 볼 받침 (끈 묶음)
    x0, x1, y0, y1 = D.CHEEK_PAD
    cp = cv.poly(curve([(x0, y0), (x0 - 0.2, 14.2), (x0 + 0.6, D.CHEEK_TOP), (x1 - 0.6, D.CHEEK_TOP), (x1 + 0.2, 14.0), (x1, y0), (x0, y0)], 4))
    e, f = cv.bevel(cp, 0.4)
    cv.put(cp, CL['leather'] * (0.85 + 0.2 * noise(cv.H, cv.W, cv.s * 0.6, 31, 3))[..., None] * (0.85 + 0.3 * f)[..., None])
    for k in range(7):                                   # 끈 X 자 묶음
        xa = x0 + 1.4 + k * (x1 - x0 - 2.8) / 6
        for (pa, pb) in (((xa - 0.5, y0 + 0.5), (xa + 0.5, y1 - 0.6)), ((xa + 0.5, y0 + 0.5), (xa - 0.5, y1 - 0.6))):
            lm = cv.line([pa, pb], 0.16); cv.put(lm, np.array([62, 40, 24], np.float32), ow=0.4)
    # 탄창 바닥 (용접해 막음) · 방아쇠울 · 방아쇠
    cv.metal_flat(cv.poly(D.MAGBOX), CL['steel'], HI, 0.2, 0.6)
    wl = cv.line([(41.4, 8.45), (49.4, 8.45)], 0.14) * (np.sin(cv.U * 30) > -0.3)
    cv.put(wl, CL['weld'] * (0.8 + 0.3 * noise(cv.H, cv.W, 3, 41, 1))[..., None], outline=False)
    cv.metal_flat(cv.line(curve(D.GUARD, 6), 0.42), CL['steel'], HI, 0.15, 0.7)
    cv.metal_flat(cv.line(curve(D.TRIGGER, 5), 0.3), CL['bolt'] * 0.8, HI, 0.1, 0.6)
    # 멜빵 고리
    for (sx, sy) in (D.SWIVEL_R, D.SWIVEL_F):
        rm = np.clip(cv.ell(sx, sy - 0.55, 0.62, 0.55) - cv.ell(sx, sy - 0.55, 0.42, 0.36), 0, 1)
        cv.metal_flat(rm, CL['steel'], HI, 0.08)
    # 리시버 · 노리쇠 뒤
    cv.cylinder(AX, D.SHROUD, CL['bolt'], HI, 0.7, lathe=0.02)
    cv.cylinder(AX, D.RECEIVER, CL['steel'], HI, 0.5, lathe=0.01)
    if side == 'R':
        x0, x1, y0, y1 = D.EJECT_PORT
        pm = cv.poly(curve([(x0 + 0.3, y0), (x1 - 0.3, y0), (x1, (y0 + y1) / 2), (x1 - 0.3, y1), (x0 + 0.3, y1), (x0, (y0 + y1) / 2), (x0 + 0.3, y0)], 3))
        cv.put(pm, DARK)
        bm = rect(cv, x0 + 0.15, y0 + 0.12, x1 - 0.15, y1 - 0.2) * pm
        cv.put(bm, cv.shade_round(np.clip((cv.V - AX) / 1.0, -1, 1), CL['bolt'], HI, 0.7), outline=False)
    # 총열 · 가늠쇠 · 용접 띠 · 소염기
    cv.cylinder(AX, D.BARREL, CL['steel'], HI, 0.5, lathe=0.01)
    x0, x1 = D.REAR_SIGHT
    cv.metal_flat(cv.poly([(x0, AX + 1.2), (x1, AX + 1.2), (x1, AX + 1.75), (x1 - 0.3, AX + 2.05), (x0 + 0.3, AX + 2.05), (x0, AX + 1.75)]), CL['steel'], HI, 0.1)
    x0, x1 = D.FRONT_SIGHT
    cv.metal_flat(cv.poly([(x0, AX + 0.95), (x1, AX + 0.95), (x1, AX + 1.35), (x0, AX + 1.35)]), CL['steel'], HI, 0.08)
    cv.metal_flat(np.clip(cv.ell((x0 + x1) / 2, AX + 2.0, 0.62, 0.72) - cv.ell((x0 + x1) / 2, AX + 2.0, 0.45, 0.55), 0, 1) * (cv.V > AX + 1.35), CL['steel'], HI, 0.08)
    cv.metal_flat(rect(cv, (x0 + x1) / 2 - 0.1, AX + 1.3, (x0 + x1) / 2 + 0.1, AX + 2.3), CL['steel'], HI, 0.05)
    cv.cylinder(AX, D.BRAKE, CL['steel'] * 0.9, HI, 0.5)
    w0, w1, wr = D.WELD
    wm = cv.cylinder(AX, [(w0, w1, wr, wr)], CL['weld'], HI, 0.3)
    cv.img = cv.img * (1 + 0.15 * (noise(cv.H, cv.W, 2.5, 42, 1)[..., None] - 0.5) * wm[..., None])
    for px_ in D.BRAKE_SLOTS:
        cv.put(cv.poly(curve([(px_ - 0.55, AX - 0.32), (px_ + 0.55, AX - 0.32), (px_ + 0.7, AX), (px_ + 0.55, AX + 0.32), (px_ - 0.55, AX + 0.32), (px_ - 0.7, AX), (px_ - 0.55, AX - 0.32)], 3)), DARK, ow=0.5)
        cv.put(cv.poly([(px_ - 0.55, AX + 1.12), (px_ + 0.55, AX + 1.12), (px_ + 0.55, AX + 1.3), (px_ - 0.55, AX + 1.3)]), DARK, ow=0.4)
    # 총열 덮개 (나무) · 쇠 띠 · 앞 코 쇠
    hm = cv.poly(curve(D.HANDGUARD, 6))
    wood(cv, hm, axis_fn=lambda U, V: np.full_like(U, AX + 0.8), R=0.6)
    for (b0, b1) in D.BANDS:
        cv.metal_flat(cv.poly([(b0, 9.15), (b1, 9.15), (b1, AX + 1.72), (b0, AX + 1.72)]), CL['steel'], HI, 0.2, 0.7)
        cv.disc(cv.ell((b0 + b1) / 2, 10.0, 0.18, 0.18), (b0 + b1) / 2, 10.0, 0.18, CL['bolt'], HI)
    n0, n1 = D.NOSE_CAP
    cv.metal_flat(cv.poly(curve([(n0, 9.4), (n1 - 0.3, 9.45), (n1, 10.2), (n1, 11.6), (n1 - 0.3, 12.3), (n0, 12.35)], 3) + [(n0, 9.4)]), CL['steel'], HI, 0.2)
    # 양각대 (접어서 총구 쪽): 고리 · 꺾쇠 · 다리 (바깥 관 → 안쪽 관 → 고무 발)
    c0, c1 = D.BIPOD_CLAMP
    cv.metal_flat(cv.poly([(c0, 8.75), (c1, 8.75), (c1, 12.45), (c0, 12.45)]), CL['anod'], HI, 0.15)
    cv.metal_flat(cv.ell(D.BIPOD_PIVOT[0], D.BIPOD_PIVOT[1], 0.55, 0.55), CL['anod'], HI, 0.1)
    (lx0, ly0), (lx1, ly1) = D.BIPOD_LEG
    cv.cylinder(8.85, [(lx0, D.BIPOD_INNER[0], 0.38, 0.38)], CL['anod'], HI, 0.5)
    cv.cylinder(8.85, [(D.BIPOD_INNER[0], D.BIPOD_INNER[1], 0.27, 0.27)], CL['bolt'] * 0.85, HI, 0.6)
    cv.cylinder(8.85, [(D.BIPOD_INNER[0] - 0.4, D.BIPOD_INNER[0], 0.44, 0.44)], CL['anod'], HI, 0.4)
    f0, f1 = D.BIPOD_FOOT
    cv.cylinder(8.85, [(f0, f1, 0.5, 0.42)], CL['rubber'], np.array([90, 90, 92], np.float32), 0.2)
    # 조준경 받침 · 고리 · 조준경 (국방색 무광) · 햇빛 가리개 · 덮개
    x0, x1, y0, y1 = D.MOUNT
    cv.metal_flat(rect(cv, x0, y0, x1, y1), CL['steel'], HI, 0.12)
    for xs in (x0 + 0.8, x1 - 0.8): cv.disc(cv.ell(xs, (y0 + y1) / 2, 0.18, 0.18), xs, (y0 + y1) / 2, 0.18, CL['bolt'], HI)
    for (r0, r1) in D.RINGS:
        cv.metal_flat(cv.poly([(r0 - 0.4, y1), (r1 + 0.4, y1), (r1, SY - D.RING_R + 0.2), (r0, SY - D.RING_R + 0.2)]), CL['steel'], HI, 0.15)
        cv.disc(cv.ell((r0 + r1) / 2, (y1 + SY - D.RING_R) / 2, 0.3, 0.3), (r0 + r1) / 2, (y1 + SY - D.RING_R) / 2, 0.3, CL['bolt'], HI)
    scc = CL['scope']; schi = np.array([150, 156, 130], np.float32)
    cv.cylinder(SY, D.SCOPE[2:7], scc, schi, 0.35)
    cv.cylinder(SY, [D.SCOPE[7]], CL['scope_dark'], schi, 0.3)
    cv.cylinder(SY, [D.SCOPE[1]], CL['rubber'], np.array([90, 90, 92], np.float32), 0.25)
    for seg in (D.SCOPE[0], D.SCOPE[8]):
        cv.cylinder(SY, [seg], CL['anod'], HI, 0.4)
        hx = seg[0] if seg is D.SCOPE[0] else seg[1] - 0.6
        cv.metal_flat(rect(cv, hx, SY + seg[2], hx + 0.6, SY + seg[2] + 0.35), CL['anod'], HI, 0.08)
    x0, x1, r = D.TURRET_SADDLE
    cv.cylinder(SY, [(x0, x0 + 0.5, 1.28, r), (x0 + 0.5, x1 - 0.5, r, r), (x1 - 0.5, x1, r, 1.28)], scc, schi, 0.35)
    tx0, tx1, ty0, ty1 = D.TURRET_TOP
    tt = np.clip((cv.U - (tx0 + tx1) / 2) / ((tx1 - tx0) / 2), -1, 1)
    cv.put(rect(cv, tx0 + 0.25, SY + 1.2, tx1 - 0.25, ty0 + 0.1), cv.shade_round(-tt * 0.6 + 0.2, scc, schi, 0.3))
    cv.put(rect(cv, tx0, ty0, tx1, ty1), cv.shade_round(-tt * 0.6 + 0.2, scc * 0.9, schi, 0.35))
    cv.put(cv.line([(tx0, ty0 + 0.45), (tx1, ty0 + 0.45)], 0.05), DARK, outline=False)
    for (r0, r1) in D.RINGS:
        cv.cylinder(SY, [(r0, r1, D.RING_R, D.RING_R)], CL['steel'], HI, 0.4)
        cv.put(cv.line([(r0, SY + 1.1), (r1, SY + 1.1)], 0.05), DARK, outline=False)
        for xx in (r0 + 0.4, r1 - 0.4): cv.disc(cv.ell(xx, SY + 1.36, 0.17, 0.17), xx, SY + 1.36, 0.17, CL['bolt'], HI)
    if side == 'R':
        cx, r = D.TURRET_SIDE
        cv.disc(cv.ell(cx, SY, r, r), cx, SY, r, scc * 0.9, schi)
        cv.put(cv.ell(cx, SY, r * 0.55, r * 0.55), scc * 0.75, ow=0.5)
        # 주황 바퀴 칠 (지어낸 녹슨 바퀴 표시, 살짝 벗겨짐) · 사살 표시 5줄
        wx, wy, wr = D.PAINT_WHEEL
        ring = np.clip(cv.ell(wx, wy, wr, wr) - cv.ell(wx, wy, wr * 0.72, wr * 0.72), 0, 1) + cv.ell(wx, wy, wr * 0.22, wr * 0.22)
        for k in range(6):
            a_ = k * math.pi / 3
            ring = ring + cv.line([(wx + 0.25 * math.cos(a_), wy + 0.25 * math.sin(a_)), (wx + wr * 0.75 * math.cos(a_), wy + wr * 0.75 * math.sin(a_))], 0.2)
        ring = np.clip(ring, 0, 1) * sm * (noise(cv.H, cv.W, cv.s * 0.25, 51, 2) > 0.3)
        cv.img = cv.img * (1 - ring[..., None] * 0.85) + CL['orange'] * ring[..., None] * 0.85
        tx, ty = D.TALLY
        for k in range(5):
            lm = cv.line([(tx + k * 0.45, ty - 0.7), (tx + k * 0.45 + 0.1, ty + 0.7)], 0.07)
            cv.img = cv.img * (1 - 0.35 * lm[..., None]) + np.array([190, 150, 110], np.float32) * 0.35 * lm[..., None]
        lm = cv.line([(tx - 0.3, ty - 0.5), (tx + 2.1, ty + 0.5)], 0.07); cv.img = cv.img * (1 - 0.35 * lm[..., None]) + np.array([190, 150, 110], np.float32) * 0.35 * lm[..., None]
        # 노리쇠 손잡이 (아래로 꺾인 군용) + 쇠공
        cv.metal_flat(cv.line(curve(D.BOLT_HANDLE, 6), 0.6), CL['bolt'], HI, 0.25, 0.9)
        kx, ky, rx, ry = D.BOLT_KNOB
        ball(cv, kx, ky, rx, ry, CL['bolt'])
    return cv

def top_view(sc, u0=-0.6, u1=114.8, v0=-5.0, v1=4.6):
    cv = Cv(sc, u0, u1, v0, v1)
    xs = np.linspace(1.3, 91.9, 260)
    sm = cv.poly([(x, D.stock_hw(x)) for x in xs] + [(x, -D.stock_hw(x)) for x in xs[::-1]])
    wood(cv, sm, axis_fn=lambda U, V: np.zeros_like(U))
    cv.metal_flat(rect(cv, 0.85, -1.95, 1.3, 1.95), CL['steel'], HI, 0.1)
    x0, x1, y0, y1 = D.CHEEK_PAD
    cv.put(rect(cv, x0, -2.05, x1, 2.05), CL['leather'] * 0.95)
    for k in range(7):
        xa = x0 + 1.4 + k * (x1 - x0 - 2.8) / 6; cv.put(cv.line([(xa - 0.4, -2.0), (xa + 0.4, 2.0)], 0.15), np.array([62, 40, 24], np.float32), ow=0.3)
    for z in (0.9, -0.9):
        cv.cylinder(z, [(D.BIPOD_INNER[0], D.BIPOD_INNER[1], 0.27, 0.27)], CL['bolt'] * 0.85, HI, 0.6)
        cv.cylinder(z, [(D.BIPOD_FOOT[0], D.BIPOD_FOOT[1], 0.5, 0.42)], CL['rubber'], np.array([90, 90, 92], np.float32), 0.2)
    cv.cylinder(0, D.SHROUD, CL['bolt'], HI, 0.7)
    cv.cylinder(0, D.RECEIVER, CL['steel'], HI, 0.5)
    cv.cylinder(0, D.BARREL, CL['steel'], HI, 0.5)
    cv.cylinder(0, D.BRAKE, CL['steel'] * 0.9, HI, 0.5)
    cv.cylinder(0, [D.WELD[:2] + (D.WELD[2], D.WELD[2])], CL['weld'], HI, 0.3)
    for px_ in D.BRAKE_SLOTS: cv.put(rect(cv, px_ - 0.55, -0.22, px_ + 0.55, 0.22), DARK, ow=0.4)
    hm = cv.poly([(57.0, 1.0), (57.6, 1.35), (89.6, 1.35), (90.2, 1.0), (90.2, -1.0), (89.6, -1.35), (57.6, -1.35), (57.0, -1.0)])
    wood(cv, hm, axis_fn=lambda U, V: np.zeros_like(U), R=0.6)
    for (b0, b1) in D.BANDS: cv.metal_flat(rect(cv, b0, -1.72, b1, 1.72), CL['steel'], HI, 0.2)
    cv.metal_flat(rect(cv, D.BIPOD_CLAMP[0], -1.75, D.BIPOD_CLAMP[1], 1.75), CL['anod'], HI, 0.15)
    cv.metal_flat(cv.line([(38.6, -1.4), (38.4, -2.4), (38.0, -3.0)], 0.6), CL['bolt'], HI, 0.25, 0.9)
    ball(cv, 37.6, -3.3, 0.66, 0.66, CL['bolt'])
    scc = CL['scope']; schi = np.array([150, 156, 130], np.float32)
    for (r0, r1) in D.RINGS: cv.metal_flat(rect(cv, r0 - 0.4, -1.2, r1 + 0.4, 1.2), CL['steel'], HI, 0.15)
    tx0, tx1 = D.TURRET_TOP[:2]
    cv.put(rect(cv, tx0, -1.55, tx1, -2.55), scc * 0.9)
    cv.cylinder(0, D.SCOPE[2:7], scc, schi, 0.35)
    cv.cylinder(0, [D.SCOPE[7]], CL['scope_dark'], schi, 0.3)
    cv.cylinder(0, [D.SCOPE[1]], CL['rubber'], np.array([90, 90, 92], np.float32), 0.25)
    cv.cylinder(0, [D.SCOPE[0]], CL['anod'], HI, 0.4); cv.cylinder(0, [D.SCOPE[8]], CL['anod'], HI, 0.4)
    x0, x1, r = D.TURRET_SADDLE
    cv.cylinder(0, [(x0, x0 + 0.5, 1.28, r), (x0 + 0.5, x1 - 0.5, r, r), (x1 - 0.5, x1, r, 1.28)], scc, schi, 0.35)
    cv.disc(cv.ell((tx0 + tx1) / 2, 0, 0.92, 0.92), (tx0 + tx1) / 2, 0, 0.92, scc * 0.9, schi)
    for (r0, r1) in D.RINGS: cv.cylinder(0, [(r0, r1, D.RING_R, D.RING_R)], CL['steel'], HI, 0.4)
    return cv

def front_view(sc):
    cv = Cv(sc, -5.6, 5.6, -1.4, 22.4)
    far = CL['wood_early'] * 0.6
    bt = cv.poly(curve([(-1.95, 2.2), (1.95, 2.2), (1.95, 14.4), (1.4, 14.5), (-1.4, 14.5), (-1.95, 14.4), (-1.95, 2.2)], 3))
    e, f = cv.bevel(bt, 0.9); cv.put(bt, far[None, None] * (0.85 + 0.2 * f)[..., None])
    cv.put(cv.poly([(-2.05, 12.3), (2.05, 12.3), (2.05, 15.25), (-2.05, 15.25)]), CL['leather'] * 0.7)
    cv.put(cv.line([(-0.5, 8.6), (-0.5, -0.3)], 1.0), CL['canvas'] * 0.9)
    cv.metal_flat(cv.line([(-1.6, AX + 0.1), (-2.6, AX - 1.2), (-2.95, AX - 2.5)], 0.6), CL['bolt'], HI, 0.25, 0.9)
    ball(cv, -3.1, AX - 2.95, 0.66, 0.66, CL['bolt'])
    cv.disc(cv.ell(0, AX, 1.75, 1.75), 0, AX, 1.75, CL['steel'], HI)
    cv.metal_flat(cv.poly([(-1.2, AX + 2.1), (1.2, AX + 2.1), (0.8, SY - 1.4), (-0.8, SY - 1.4)]), CL['steel'], HI, 0.15)
    scc = CL['scope']; schi = np.array([150, 156, 130], np.float32)
    cv.metal_flat(rect(cv, -0.92, SY + 1.45, 0.92, SY + 2.85), scc * 0.9, schi, 0.2)
    cv.metal_flat(rect(cv, -2.55, SY - 0.95, -1.4, SY + 0.95), scc * 0.9, schi, 0.2)
    cv.disc(cv.ell(0, SY, 2.06, 2.06), 0, SY, 2.06, CL['anod'], HI)
    cv.put(cv.ell(0, SY, 1.55, 1.55), CL['anod'] * 0.82, ow=0.6)
    fm = cv.poly(curve([(-1.6, 9.3), (1.6, 9.3), (1.68, 11.0), (1.4, 12.4), (-1.4, 12.4), (-1.68, 11.0), (-1.6, 9.3)], 3))
    e, f = cv.bevel(fm, 0.8); cv.put(fm, CL['wood_early'][None, None] * 0.85 * (0.75 + 0.25 * f)[..., None])
    hg = cv.poly(curve([(-1.35, AX + 0.2), (-1.3, AX + 1.2), (-0.8, AX + 1.55), (0.8, AX + 1.55), (1.3, AX + 1.2), (1.35, AX + 0.2)], 3))
    e, f = cv.bevel(hg, 0.6); cv.put(hg, CL['wood_early'][None, None] * 0.9 * (0.75 + 0.25 * f)[..., None])
    cv.metal_flat(cv.poly(curve([(-1.62, 9.15), (1.62, 9.15), (1.72, 11.0), (1.72, AX + 1.2), (1.2, AX + 1.72), (-1.2, AX + 1.72), (-1.72, AX + 1.2), (-1.72, 11.0), (-1.62, 9.15)], 3)), CL['steel'], HI, 0.2)
    for z in (-0.9, 0.9):
        cv.disc(cv.ell(z, 8.85, 0.5, 0.5), z, 8.85, 0.5, CL['rubber'], np.array([90, 90, 92], np.float32))
    cv.metal_flat(rect(cv, -0.12, AX + 1.3, 0.12, AX + 2.3), CL['steel'], HI, 0.05)
    cv.metal_flat(np.clip(cv.ell(0, AX + 2.0, 0.62, 0.72) - cv.ell(0, AX + 2.0, 0.45, 0.55), 0, 1) * (cv.V > AX + 1.35), CL['steel'], HI, 0.08)
    cv.disc(cv.ell(0, AX, 1.45, 1.45), 0, AX, 1.45, CL['steel'] * 0.9, HI)
    for z in (-1.35, 1.35): cv.put(cv.ell(z, AX, 0.12, 0.32), DARK, outline=False)
    cv.put(rect(cv, -0.32, AX + 1.25, 0.32, AX + 1.42), DARK, outline=False)
    cv.put(cv.ell(0, AX, 0.45, 0.45), np.array([8, 8, 10], np.float32), ow=0.6)
    return cv

if __name__ == '__main__':
    import os
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    S = 16.0
    R = finish(side_view(S * SS, side='R'))
    L = finish(side_view(S * SS, side='L')).transpose(Image.FLIP_LEFT_RIGHT)
    T = finish(top_view(S * SS))
    F = finish(front_view(32 * SS))
    DT = finish(side_view(30 * SS, 28.6, 60.0, 5.4, 22.2, side='R'))
    DB = finish(side_view(30 * SS, 76.0, 114.6, 7.6, 16.2, side='R'))
    DW = finish(side_view(30 * SS, 0.0, 30.0, 2.0, 16.2, side='R'))
    W, H = 2100, 2900
    img = Image.new('RGB', (W, H), (234, 230, 220)); d = ImageDraw.Draw(img)
    for x in range(0, W, 30): d.line([(x, 0), (x, H)], fill=(226, 222, 211))
    for y in range(0, H, 30): d.line([(0, y), (W, y)], fill=(226, 222, 211))
    FT = ImageFont.truetype(FONT, 40); FH = ImageFont.truetype(FONT, 28); FS = ImageFont.truetype(FONTR, 21); FL = ImageFont.truetype(FONTR, 19)
    d.text((40, 26), '잠식 총기 3면도 — 철관 저격총 PR-7 · 4차 디자인 (갱단이 고친 군용 저격총)', font=FT, fill=(28, 28, 28))
    d.text((40, 80), '원본: 지어낸 군용 저격 볼트액션 (긴 나무 개머리 · 총열 덮개 · 쇠 띠 · 아래로 꺾인 손잡이 · 국방색 조준경) + 녹슨 바퀴 개조: 용접 소염기 · 접이식 양각대 · 단발 개조 · 주황 바퀴 칠', font=FS, fill=(70, 66, 60))
    def head(x, y, t): d.text((x, y), t, font=FH, fill=(30, 30, 30))
    def labbox(X, Y, text, tx, ty):
        tw = d.textlength(text, font=FL); d.rectangle([tx, ty, tx + tw + 12, ty + 28], fill=(246, 243, 236), outline=(60, 60, 60)); d.text((tx + 6, ty + 2), text, font=FL, fill=(30, 30, 30))
        d.line([(min(max(X, tx), tx + tw + 12), ty + 28 if Y > ty else ty), (X, Y)], fill=(50, 50, 50)); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    u0, v1 = -0.6, 22.4; ox = 50; oy = 200
    head(40, 122, '① 오른쪽 면'); img.paste(R, (ox, oy), R)
    P = lambda u, v: (ox + (u - u0) * S, oy + (v1 - v) * S)
    for (u, v), t, tx, ty in [((0.6, 9.0), '쇠 개머리판', 40, 165), ((14.0, 14.6), '끈으로 묶은 가죽 볼 받침', 210, 165),
                              ((36.0, 18.7), '접이식 렌즈 덮개', 470, 125), ((51.0, 21.4), '덮개 씌운 군용 눈금 손잡이', 640, 125),
                              ((68.5, 20.6), '국방색 4배 조준경 + 햇빛 가리개', 930, 125), ((59.5, AX + 2.0), '군용 가늠자 · 가늠쇠', 1260, 165),
                              ((80.0, AX + 1.5), '총열 덮개 (나무) + 쇠 띠 2개', 1000, 165), ((107.6, AX), '용접해 붙인 소염기 (녹슨 바퀴)', 1600, 165),
                              ((16.0, 9.0), '주황 바퀴 칠 (녹슨 바퀴 표시)', 120, 620), ((25.5, 10.6), '긁어 새긴 사살 표시', 380, 660),
                              ((37.6, AX - 2.95), '아래로 꺾인 군용 노리쇠 손잡이', 560, 620), ((45.5, 8.4), '탄창 바닥 용접해 막음 (단발 개조)', 760, 660),
                              ((95.0, 8.9), '접이식 양각대 (접은 모습)', 1500, 620), ((30.0, 0.2), '국방색 천 멜빵', 230, 700), ((47.0, AX + 0.7), '탄피 구멍', 1120, 620)]:
        X, Y = P(u, v); labbox(X, Y, t, tx, ty)
    head(40, 760, '② 왼쪽 면'); oy2 = 820; img.paste(L, (ox, oy2), L)
    Wv = L.width
    def lpos(u, v): return (ox + Wv - (u - u0) * S, oy2 + (v1 - v) * S)
    tx_, ty_ = lpos(41.5, AX + 0.6); FE = ImageFont.truetype(FONT, 17)
    d.text((tx_ - d.textlength('PR-7', font=FE) / 2, ty_), 'PR-7', font=FE, fill=(150, 152, 156))
    head(40, 1300, '③ 위에서 (손잡이 = 오른쪽 = 아래)'); img.paste(T, (ox, 1350), T)
    head(40, 1560, '④ 앞에서'); img.paste(F, (90, 1610), F)
    head(520, 1560, '⑤ 세부 — 리시버 · 손잡이 · 탄창 바닥'); img.paste(DT, (520, 1610), DT)
    head(520, 2150, '⑥ 세부 — 앞쪽 (양각대 · 쇠 띠 · 소염기)'); img.paste(DB, (520, 2200), DB)
    head(1500, 1560, '⑦ 세부 — 개머리'); DW2 = DW.resize((DW.width * 2 // 3, DW.height * 2 // 3), Image.LANCZOS); img.paste(DW2, (1500, 1610), DW2)
    y = 2520; d.text((40, y - 40), '재질 · 색', font=FH, fill=(30, 30, 30))
    sw = [('군용 나무 (기름 마감)', D.COLORS['wood_early']), ('나무결', D.COLORS['wood_late']), ('검게 처리한 강철', D.COLORS['steel']), ('노리쇠', D.COLORS['bolt']),
          ('국방색 조준경', D.COLORS['scope']), ('가죽 볼 받침', D.COLORS['leather']), ('국방색 천 멜빵', D.COLORS['canvas']), ('녹슨 바퀴 주황', D.COLORS['orange']), ('용접 자국', D.COLORS['weld'])]
    x = 40
    for t, c in sw:
        d.rectangle([x, y, x + 34, y + 34], fill=tuple(c), outline=(40, 40, 40)); d.text((x + 42, y + 5), t, font=FL, fill=(40, 40, 40)); x += 42 + d.textlength(t, font=FL) + 26
    d.text((40, 2590), '수치는 그대로 (단발 · 120발 내구 · 4배 · .308) — 단발인 이유: 녹슨 바퀴가 탄창 용수철이 망가진 군용총을 주워 바닥을 용접해 막고 한 발씩 넣게 고침', font=FS, fill=(70, 66, 60))
    img = img.crop((0, 0, W, 2650)); img.save(OUT); print(OUT, img.size)

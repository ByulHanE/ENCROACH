import numpy as np
from eng import Box, rx, ry, rz

PX = 1 / 16.0

def face_fn(kind):
    """paint face on head front (+z local)."""
    def fn(cc, lp, axl, sgn, h):
        out = cc.copy()
        m = (axl == 2) & (sgn > 0)
        if not m.any(): return out
        q = np.floor((lp[m] + h) * 16 + 1e-6).astype(int)  # x 0..7, y 0..7
        x, y = q[:, 0], q[:, 1]
        c = out[m]
        if kind == 'survivor':
            c[(y == 4) & ((x == 2) | (x == 5))] = (30, 26, 24)
            c[(y == 4) & ((x == 1) | (x == 6))] = (220, 220, 214)
            c[(y == 2) & (x >= 3) & (x <= 4)] = (120, 80, 64)
        elif kind == 'infected':
            c[(y == 4) & (x == 2)] = (20, 10, 10)
            c[(y >= 1) & (y <= 2) & (x >= 1) & (x <= 6)] = (70, 10, 14)
            c[(y == 2) & (x >= 1) & (x <= 6) & (x % 2 == 1)] = (226, 222, 200)
            c[(y == 1) & (x >= 2) & (x <= 5) & (x % 2 == 0)] = (226, 222, 200)
            c[(y >= 3) & (y <= 6) & (x >= 4) & (x <= 7) & ((x + y) % 3 == 0)] = (150, 30, 36)
        out[m] = c
        return out
    return fn

def eye_box(pos, R, side, scale=1.0):
    return Box(pos, np.array([1.1, 0.7, 0.4]) * PX * scale, R, (255, 70, 60), 0.05, 1, emit=1.7)

class Rig:
    def __init__(self, pos, yaw, lean=0.0, roll=0.0, pitch_root=0.0, scale=1.0):
        self.pos = np.asarray(pos, float); self.Rroot = ry(yaw) @ rx(-lean) @ rz(roll) @ rx(pitch_root)
        self.s = scale; self.boxes = []
    def W(self, p):  # local px -> world
        return self.pos + self.Rroot @ (np.asarray(p, float) * PX * self.s)
    def part(self, pivot, center_off, half, Rl, col, var=0.12, seed=0, emit=0, fn=None):
        Rw = self.Rroot @ Rl
        c = self.pos + self.Rroot @ (np.asarray(pivot, float) * PX * self.s) + Rw @ (np.asarray(center_off, float) * PX * self.s)
        self.boxes.append(Box(c, np.asarray(half, float) * PX * self.s, Rw, col, var, seed, emit, fn))
        return c, Rw
    def at(self, pivot, Rl, off):
        Rw = self.Rroot @ Rl
        return self.pos + self.Rroot @ (np.asarray(pivot, float) * PX * self.s) + Rw @ (np.asarray(off, float) * PX * self.s), Rw

def limbR(swing=0.0, spread=0.0, twist=0.0):
    return rz(spread) @ rx(-swing) @ ry(twist)

def human(pos, yaw, kind='survivor', pose=None, lean=0.0, roll=0.0, pitch_root=0.0, seed=0, infected_level=0.0):
    p = dict(head=(0, 0, 0), la=(0, 0), ra=(0, 0), ll=0, rl=0, torso=0)
    p.update(pose or {})
    rg = Rig(pos, yaw, lean, roll, pitch_root)
    sv = kind == 'survivor'
    if sv:
        skin = (196, 150, 112) if infected_level < 0.5 else (122, 150, 132)
        jacket, pants, boots, vest = (104, 98, 74), (74, 70, 58), (34, 30, 28), (58, 60, 56)
    else:
        skin, jacket, pants, boots, vest = (92, 148, 132), (150, 146, 136), (48, 56, 88), (40, 34, 32), None
    tor = rx(-p['torso'])
    # legs
    for i, (sx, sw) in enumerate(((-2, p['ll']), (2, p['rl']))):
        rg.part((sx, 12, 0), (0, -6, 0), (2, 6, 2), limbR(sw), pants, seed=seed + i)
        rg.part((sx, 12, 0), (0, -10.5, 0.2), (2.15, 1.6, 2.2), limbR(sw), boots, seed=seed + 5 + i)
    # torso pivot hips (0,12,0)
    rg.part((0, 12, 0), (0, 6, 0), (4, 6, 2), tor, jacket, seed=seed + 10,
            fn=None if sv else stain_fn(seed))
    if sv:
        rg.part((0, 12, 0), (0, 6.5, 0), (4.4, 4.5, 2.4), tor, vest, seed=seed + 11)
        rg.part((0, 12, 0), (0, 7, -3.6), (3.4, 4.5, 1.4), tor, (70, 74, 52), seed=seed + 12)  # backpack
    # head pivot neck (0,24,0) relative to torso
    neck_w, _ = rg.at((0, 12, 0), tor, (0, 12, 0))
    hy, hp, hr = p['head']
    Rh = tor @ ry(hy) @ rx(-hp) @ rz(hr)
    def headpart(off, half, col, var=0.1, sd=0, emit=0, fn=None):
        Rw = rg.Rroot @ Rh
        c = neck_w + Rw @ (np.asarray(off, float) * PX)
        rg.boxes.append(Box(c, np.asarray(half, float) * PX, Rw, col, var, sd, emit, fn))
        return c, Rw
    headpart((0, 4, 0), (4, 4, 4), skin, sd=seed + 20, fn=face_fn('survivor' if (sv and infected_level < .5) else 'infected'))
    if sv:
        headpart((0, 6.3, -0.3), (4.5, 2.2, 4.6), (78, 84, 60), sd=seed + 21)  # helmet
    if (not sv) or infected_level >= .5:
        c, Rw = headpart((-1.5, 4.5, 4.05), (1.1, 0.7, 0.3), (255, 80, 64), 0.05, 1, emit=1.8)
        headpart((2.2, 6.5, 2.5), (1.6, 1.6, 1.6), (150, 26, 32), 0.2, seed + 23)
        headpart((-3.4, 2.4, 1.0), (1.2, 1.4, 1.2), (176, 50, 52), 0.2, seed + 24)
    # arms pivot shoulders (±6,22,0) relative to torso
    for i, (sx, (sw, sp)) in enumerate(((-6, p['la']), (6, p['ra']))):
        sh_w, _ = rg.at((0, 12, 0), tor, (sx, 10, 0))
        Rl = tor @ limbR(sw, sp * (1 if sx > 0 else -1))
        Rw = rg.Rroot @ Rl
        c = sh_w + Rw @ (np.array([0, -4, 0]) * PX)
        rg.boxes.append(Box(c, np.array([2, 6, 2]) * PX, Rw, jacket, 0.12, seed + 30 + i))
        c2 = sh_w + Rw @ (np.array([0, -9.6, 0]) * PX)
        rg.boxes.append(Box(c2, np.array([2.1, 1.4, 2.1]) * PX, Rw, (40, 38, 34) if sv else skin, 0.12, seed + 34 + i))
    if not sv or infected_level >= .5:
        # gore cubes on torso
        rs = np.random.default_rng(seed)
        for k in range(6):
            off = (rs.uniform(-3.5, 3.5), rs.uniform(1, 11), rs.choice([-2.4, 2.4]))
            rg.part((0, 12, 0), off, (rs.uniform(0.8, 1.6),) * 3, tor, (rs.integers(120, 190), 28, 34), 0.25, seed + 40 + k)
    return rg

def stain_fn(seed):
    def fn(cc, lp, axl, sgn, h):
        q = np.floor((lp + h) * 16 + 1e-6).astype(int)
        r = ((q[:, 0] * 31 + q[:, 1] * 17 + q[:, 2] * 7 + seed) % 11)
        out = cc.copy()
        out[r < 4] = (126, 28, 32)
        out[r == 4] = (60, 16, 18)
        out[(q[:, 1] < 3) & (r % 2 == 0)] = (92, 148, 132)  # torn hem shows skin
        return out
    return fn

def tentacle(start, dirs, n=10, seg=0.22, thick=0.07, seed=0, col=(150, 26, 36)):
    out = []; p = np.asarray(start, float); d = np.asarray(dirs[0], float); d /= np.linalg.norm(d)
    for i in range(n):
        tgt = np.asarray(dirs[min(i * len(dirs) // n, len(dirs) - 1)], float); tgt /= np.linalg.norm(tgt)
        d = d * 0.6 + tgt * 0.4; d /= np.linalg.norm(d)
        p = p + d * seg
        th = thick * (1 - i / (n * 1.4))
        out.append(Box(p, (th, th, seg * 0.55), _look(d), col if i % 3 else (190, 50, 56), 0.2, seed + i))
    return out

def _look(d):
    d = d / np.linalg.norm(d)
    up = np.array([0, 1, 0]) if abs(d[1]) < 0.95 else np.array([1, 0, 0])
    x = np.cross(up, d); x /= np.linalg.norm(x); y = np.cross(d, x)
    return np.stack([x, y, d], 1)

def rifle(start, d, seed=0):
    d = np.asarray(d, float); d /= np.linalg.norm(d); M = _look(d)
    s = np.asarray(start, float)
    out = [Box(s, (0.035, 0.05, 0.35), M, (36, 36, 38), 0.06, seed),
           Box(s + d * 0.5, (0.02, 0.02, 0.22), M, (30, 30, 32), 0.05, seed + 1),
           Box(s - d * 0.1 + M @ np.array([0, -0.09, 0]), (0.025, 0.07, 0.04), M, (34, 34, 36), 0.06, seed + 2),
           Box(s - d * 0.42 + M @ np.array([0, -0.02, 0]), (0.03, 0.055, 0.12), M, (60, 54, 42), 0.08, seed + 3)]
    return out

def corpse(pos, yaw, seed=5):
    rg = human(pos, yaw, 'infected', pose=dict(head=(0.4, 0, 0.2), la=(0.3, 0.6), ra=(2.2, 0.2), ll=0.1, rl=-0.2),
               pitch_root=0.0, seed=seed)
    # lay down: rotate all boxes around pos
    Rl = ry(yaw) @ rx(-np.pi / 2) @ ry(-yaw)
    piv = np.asarray(pos, float)
    out = []
    for b in rg.boxes:
        b.c = piv + Rl @ (b.c - piv) + np.array([0, 0.13, 0]); b.R = Rl @ b.R
        out.append(b)
    rs = np.random.default_rng(seed)
    f = np.array([np.sin(yaw), 0, np.cos(yaw)])
    for k in range(26):
        t = -rs.uniform(-0.2, 1.9)
        c = piv + f * t + np.array([rs.uniform(-0.5, 0.5), 0.15 + rs.uniform(0, 0.35), 0])
        s = rs.uniform(0.04, 0.12)
        out.append(Box(c, (s, s * rs.uniform(0.6, 1.3), s), ry(rs.uniform(0, 3)), (rs.integers(110, 200), 26, 36), 0.25, seed + 100 + k))
    for k in range(5):
        st = piv - f * rs.uniform(0, 1.6) + np.array([0, 0.3, 0])
        out += tentacle(st, [(rs.uniform(-1, 1), 0.2, rs.uniform(-1, 1)), (rs.uniform(-1, 1), -0.4, rs.uniform(-1, 1))], 7, 0.17, 0.05, seed + 200 + k * 10)
    return out

def tracker(pos, yaw, seed=9):
    """lanky quadruped crawler (빠른 추적형) on all fours."""
    out = []; R0 = ry(yaw); p0 = np.asarray(pos, float)
    def bx(off, h, Rl, col, var=0.14, emit=0):
        out.append(Box(p0 + R0 @ np.asarray(off, float), h, R0 @ Rl, col, var, seed + len(out), emit))
    skin = (150, 160, 150)
    bx((0, 1.0, 0), (0.28, 0.22, 0.75), rx(0.25), skin)
    bx((0, 0.86, 0.85), (0.24, 0.2, 0.26), rx(0.5), (138, 40, 44))
    bx((0.09, 0.95, 1.1), (0.04, 0.03, 0.02), np.eye(3), (255, 80, 60), 0.05, 1.8)
    bx((-0.1, 0.9, 1.1), (0.03, 0.03, 0.02), np.eye(3), (255, 80, 60), 0.05, 1.8)
    for sx in (-1, 1):
        for sz, ph in ((0.55, 0.6), (-0.55, -0.5)):
            bx((sx * 0.42, 0.95, sz), (0.06, 0.06, 0.38), ry(sx * 0.9) @ rx(-0.4), skin)
            bx((sx * 0.62, 0.45, sz + 0.15 * np.sign(sz)), (0.05, 0.45, 0.05), rz(-sx * 0.3), skin)
    for k in range(5):
        bx((np.random.default_rng(seed + k).uniform(-0.2, 0.2), 1.2, -0.6 + k * 0.3), (0.06, 0.08, 0.06), np.eye(3), (170, 36, 40), 0.2)
    out += tentacle(p0 + R0 @ np.array([0, 1.1, -0.6]), [R0 @ np.array([0.3, 0.8, -1]), R0 @ np.array([-0.5, 0.2, -1])], 9, 0.2, 0.05, seed + 50)
    return out

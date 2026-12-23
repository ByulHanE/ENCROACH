import numpy as np, random
from eng import B, Box, rx, ry, rz

G = 10
NX, NY, NZ = 110, 52, 175
R = random.Random(11)

def build():
    W = np.zeros((NX, NY, NZ), np.uint8)
    W[:, :G - 1, :] = B['dirt']
    # road
    for x in range(40, 60):
        for z in range(NZ):
            b = B['asphalt']
            if x in (49, 50): b = B['asphalt_y']
            elif x in (44, 55) and z % 8 < 4: b = B['asphalt_w']
            elif R.random() < 0.06: b = B['asphalt_c']
            W[x, G - 1, z] = b
    # sidewalks (one block higher)
    for x in list(range(32, 40)) + list(range(60, 68)):
        for z in range(NZ):
            W[x, G - 1, z] = B['concrete']
            W[x, G, z] = B['curb'] if x in (39, 60) else B['sidewalk']
    # buildings
    lots = []
    for side, (x0, x1, fx) in (('L', (16, 32, 31)), ('R', (68, 84, 68))):
        z = 0
        while z < NZ:
            ln = R.randint(10, 19)
            if side == 'L' and z <= 92 < z + ln:  # alley gap
                ln = 92 - z
            if ln <= 2: z = 97; continue
            ln = min(ln, NZ - z)
            if ln < 3: break
            H = R.randint(13, 34)
            mat = R.choice(['concrete', 'concrete2', 'brick', 'dark_wall', 'concrete'])
            W[x0:x1, G:G + 1 + H, z:z + ln] = B[mat]
            W[x0:x1, G + 1 + H, z:z + ln] = B['roof']
            # parapet
            W[x0:x1, G + 2 + H, z] = B[mat]; W[x0:x1, G + 2 + H, z + ln - 1] = B[mat]
            W[fx, G + 2 + H, z:z + ln] = B[mat]
            for fl in range(G + 5, G + H - 1, 4):
                for zz in range(z + 1, z + ln - 1):
                    if (zz - z) % 3 != 0:
                        br = R.random() < 0.3
                        W[fx, fl + 1:fl + 3, zz] = B['window_broken' if br else 'window']
            # ground storefront
            for zz in range(z + 1, z + ln - 1):
                if (zz - z) % 6 in (1, 2, 3, 4):
                    W[fx, G + 1:G + 4, zz] = B['shutter'] if (z // 7) % 2 else (B['window_broken'] if R.random() < .5 else B['window'])
            lots.append((side, z, ln, H))
            z += ln
            if side == 'L' and z == 92: z = 97
    # alley floor + back wall
    W[16:32, G - 1, 92:97] = B['floor']
    W[16:18, G:G + 20, 92:97] = B['dark_wall']
    # subway: stairs z=40..51 with a landing (z 44..47), hall z 52..68
    def top_at(z):
        if z <= 43: return G - (z - 40)
        if z <= 47: return G - 4
        return G - 4 - (z - 47)
    W[61:65, :G + 1, 40:52] = 0
    for z in range(40, 52):
        tp = top_at(z)
        W[61:65, :tp, z] = B['tile']
        W[61:65, tp - 1, z] = B['floor']
        W[60, :G + 1, z] = B['tile']; W[65, :G + 1, z] = B['tile']
        W[60, G - 1:G + 1, z] = B['concrete']; W[65, G - 1:G + 1, z] = B['concrete']
        W[60, G, z] = B['curb']; W[65, G, z] = B['sidewalk']
    W[61:65, G - 1:G + 1, 39] = B['concrete']
    # covered part (z>=48): sidewalk slab above stairs
    W[61:65, G - 1, 48:52] = B['concrete']; W[61:65, G, 48:52] = B['sidewalk']
    # hall
    W[55:71, G - 10:G - 1, 51:70] = B['tile']
    W[56:70, G - 9:G - 3, 52:69] = 0
    W[56:70, G - 10, 52:69] = B['floor']
    W[61:65, G - 9:G - 3, 51] = 0
    W[61:65, G - 10, 51] = B['floor']
    # mycelium
    def walk(x, y, z, n, plane):
        for _ in range(n):
            if 0 <= x < NX and 0 <= y < NY and 0 <= z < NZ and W[x, y, z]: W[x, y, z] = B['myc']
            if plane == 'x': y += R.choice((-1, 0, 1)); z += R.choice((-1, 0, 1))
            elif plane == 'y': x += R.choice((-1, 0, 1)); z += R.choice((-1, 0, 1))
            else: x += R.choice((-1, 0, 1)); y += R.choice((-1, 0, 1))
    for _ in range(6): walk(R.randint(56, 69), G - 10, R.randint(53, 68), 30, 'y')
    for _ in range(3): walk(R.randint(61, 64), G - 5, R.randint(44, 47), 12, 'y')
    for _ in range(5): walk(70, R.randint(G - 9, G - 4), R.randint(53, 68), 25, 'x')
    for _ in range(5): walk(55, R.randint(G - 9, G - 4), R.randint(53, 68), 25, 'x')
    for _ in range(3): walk(65, R.randint(G - 5, G - 1), R.randint(43, 48), 14, 'x')
    for _ in range(4): walk(R.randint(57, 68), R.randint(G - 9, G - 4), 69, 25, 'z')
    for _ in range(8): walk(31, R.randint(G + 1, G + 14), R.randint(86, 104), 40, 'x')
    for _ in range(4): walk(R.randint(32, 39), G, R.randint(86, 100), 25, 'y')
    for _ in range(3): walk(68, R.randint(G + 1, G + 8), R.randint(36, 52), 25, 'x')
    for _ in range(3): walk(R.randint(18, 31), G - 1, R.randint(92, 96), 15, 'y')
    # rubble & cracked
    for _ in range(70):
        x = R.choice(list(range(33, 40)) + list(range(60, 67)) + list(range(40, 60)))
        z = R.randint(0, NZ - 1)
        y = G + 1 if (x < 40 or x >= 60) else G
        if not (56 < x < 68 and 32 < z < 52) and W[x, y - 1, z]: W[x, y, z] = B["rubble"]
    # dead street trees in planters
    for (x, z) in ((36, 20), (36, 52), (63, 72), (36, 120), (63, 110), (63, 140)):
        W[x - 1:x + 2, G + 1, z - 1:z + 2] = B['concrete2']; W[x, G + 1, z] = B['dirt']
        for y in range(G + 2, G + 7): W[x, y, z] = B['log']
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for dy in range(5, 8):
                    if abs(dx) + abs(dz) + (dy - 5) <= 3 and R.random() < 0.55: W[x + dx, G + 1 + dy, z + dz] = B['leaves']
    return W


# ------------------------------------------------------------ props (boxes)
def car(x, z, yaw, col, seed, open_door=False):
    out = []
    Rm = ry(yaw)
    def bx(off, h, c, var=0.08, emit=0, fn=None):
        out.append(Box(np.array([x, G, z]) + Rm @ np.asarray(off, float), h, Rm, c, var, seed + len(out), emit, fn))
    bx((0, 0.55, 0), (0.95, 0.32, 2.2), col)
    bx((0, 1.12, -0.15), (0.86, 0.27, 1.25), (34, 40, 48), 0.05)  # glass cabin
    bx((0, 1.42, -0.15), (0.84, 0.04, 1.1), col)  # roof
    for sx in (-0.9, 0.9):
        for sz in (-1.45, 1.45):
            bx((sx, 0.3, sz), (0.12, 0.3, 0.3), (22, 22, 24), 0.05)
    bx((0, 0.6, 2.21), (0.8, 0.08, 0.02), (120, 110, 90))
    bx((-0.6, 0.65, 2.22), (0.18, 0.07, 0.02), (180, 176, 150))
    bx((0.6, 0.65, 2.22), (0.18, 0.07, 0.02), (180, 176, 150))
    if open_door:
        out.append(Box(np.array([x, G, z]) + Rm @ np.array([1.5, 0.75, 0.2]), (0.05, 0.45, 0.6), Rm @ ry(-0.9), col, 0.08, seed + 99))
    return out

def lamp(x, z, side):
    out = [Box((x, G + 1 + 3, z), (0.12, 3, 0.12), None, (46, 50, 52), 0.05, 7)]
    dx = 1 if side == 'L' else -1
    out.append(Box((x + dx * 1.0, G + 7, z), (1.0, 0.08, 0.1), None, (46, 50, 52), 0.05, 8))
    out.append(Box((x + dx * 1.8, G + 6.88, z), (0.3, 0.08, 0.18), None, (70, 72, 70), 0.05, 9))
    return out

def railing(x0, x1, z0, z1, y):
    out = []
    # posts along edges
    for (xa, za, xb, zb) in ((x0, z0, x0, z1), (x1, z0, x1, z1), (x0, z1, x1, z1)):
        L = max(abs(xb - xa), abs(zb - za))
        n = int(L / 1.5) + 1
        for i in range(n + 1):
            t = i / n
            out.append(Box((xa + (xb - xa) * t, y + 0.55, za + (zb - za) * t), (0.05, 0.55, 0.05), None, (58, 72, 62), 0.06, 30 + i))
        cx, cz = (xa + xb) / 2, (za + zb) / 2
        out.append(Box((cx, y + 1.1, cz), (max(abs(xb - xa) / 2, 0.05), 0.05, max(abs(zb - za) / 2, 0.05)), None, (58, 72, 62), 0.06, 40))
        out.append(Box((cx, y + 0.6, cz), (max(abs(xb - xa) / 2, 0.03), 0.03, max(abs(zb - za) / 2, 0.03)), None, (58, 72, 62), 0.06, 41))
    return out

def sign_fn(cc, lp, axl, sgn, h):
    # green panel, white train pictogram + text bars on faces normal x
    q = np.floor((lp + h) * 16).astype(int)
    out = cc.copy()
    m = axl == 0
    if m.any():
        zz = q[m, 2]; yy = q[m, 1]
        W_ = int(h[2] * 32); H_ = int(h[1] * 32)
        c = out[m]
        # white border
        border = (zz < 1) | (zz >= W_ - 1) | (yy < 1) | (yy >= H_ - 1)
        c[border] = (220, 222, 216)
        # pictogram square on left
        pic = (zz >= 3) & (zz < 3 + H_ - 6) & (yy >= 3) & (yy < H_ - 3)
        c[pic] = (230, 232, 226)
        inner = pic & ((yy - 3) % 7 >= 2) & ((yy - 3) % 7 <= 4) & ((zz - 3) % 9 >= 2) & ((zz - 3) % 9 <= 6)
        c[inner] = (40, 110, 70)
        txt = (zz >= H_ + 2) & (zz < W_ - 3) & (yy >= H_ // 2 - 2) & (yy <= H_ // 2 + 1) & ((zz % 4) != 0)
        c[txt] = (226, 228, 222)
        out[m] = c
    return out

def street_props():
    out = []
    out += car(46.5, 30, 0.15, (150, 148, 140), 100, open_door=True)
    out += car(53.5, 58, -0.05, (90, 34, 36), 120)
    out += car(43, 78, 0.5, (52, 60, 82), 140)
    out += car(56, 104, 3.0, (170, 160, 130), 160)
    out += car(47, 126, -0.3, (60, 62, 60), 180)
    out += car(53, 150, 0.1, (120, 120, 118), 200)
    for z in range(8, NZ, 16):
        out += lamp(38.3, z, 'L'); out += lamp(61.7, z + 8, 'R')
    out += railing(60.6, 65.4, 39.6, 47.9, G + 1)
    out.append(Box((60.5, G + 1 + 1.4, 38.9), (0.08, 1.4, 0.08), None, (50, 54, 52), 0.05, 50))
    out.append(Box((60.5, G + 1 + 3.1, 38.9), (0.06, 0.45, 1.3), None, (40, 110, 70), 0.04, 51, 0.0, sign_fn))
    # trash bags
    for (x, z) in ((37, 44), (36.5, 46), (64, 66), (37.5, 100), (34.5, 89), (63.5, 120)):
        out.append(Box((x, G + 1.35, z), (0.4, 0.35, 0.45), ry(R.random()), (30, 32, 34), 0.15, int(x * z)))
    # papers on road
    for i in range(30):
        out.append(Box((R.uniform(40, 60), G + 0.01, R.uniform(10, 140)), (0.16, 0.01, 0.22), ry(R.random() * 3), (150, 148, 138), 0.1, 300 + i))
    return out

import numpy as np
from PIL import Image

# ---------------- textures 16x16 ----------------
def rngt(seed): return np.random.default_rng(seed)
def noise_tex(base, var, seed):
    r = rngt(seed); k = r.integers(-var, var + 1, (16, 16)).astype(float)
    t = np.zeros((16, 16, 3))
    for i in range(3): t[..., i] = np.clip(base[i] + k, 0, 255)
    return t

T = {}
def add(name, arr): T[name] = arr

add('asphalt', noise_tex((58, 58, 60), 9, 1))
a = noise_tex((58, 58, 60), 9, 2); a[:, 6:10] = noise_tex((176, 150, 60), 10, 3)[:, 6:10]; add('asphalt_y', a)
a = noise_tex((58, 58, 60), 9, 4); a[:, 6:10] = noise_tex((178, 178, 172), 8, 5)[:, 6:10]; add('asphalt_w', a)
a = noise_tex((58, 58, 60), 9, 6)
cr = rngt(7)
for _ in range(3):
    x, y = cr.integers(0, 16, 2)
    for s in range(12):
        a[y % 16, x % 16] = (36, 36, 38); x += cr.integers(-1, 2); y += 1
add('asphalt_c', a)
s = noise_tex((150, 148, 142), 7, 8); s[0, :] = s[:, 0] = (118, 116, 110); add('sidewalk', s)
add('curb', noise_tex((170, 168, 162), 6, 9))
c = noise_tex((132, 130, 126), 7, 10); c[15, :] = (104, 102, 98); add('concrete', c)
c = noise_tex((150, 140, 124), 7, 11); c[15, :] = (118, 110, 96); add('concrete2', c)
b = noise_tex((128, 70, 56), 10, 12)
for y in range(16):
    for x in range(16):
        if y % 4 == 3 or x == (4 if (y // 4) % 2 == 0 else 12): b[y, x] = (92, 84, 78)
add('brick', b)
w = noise_tex((44, 54, 66), 5, 13)
w[0, :] = w[15, :] = w[:, 0] = w[:, 15] = (78, 80, 82)
for i in range(4, 12): w[i - 2, i] = (88, 100, 112)
add('window', w)
w = noise_tex((14, 14, 16), 4, 14)
w[0, :] = w[15, :] = w[:, 0] = w[:, 15] = (78, 80, 82)
for x in range(1, 15):
    h = 1 + int(abs(np.sin(x * 1.7)) * 5)
    w[1:1 + h, x] = (60, 72, 84)
add('window_broken', w)
sh = noise_tex((112, 112, 108), 6, 15)
for y in range(0, 16, 2): sh[y, :] = sh[y, :] * 0.78
add('shutter', sh)
t = noise_tex((206, 208, 200), 5, 16); t[::4, :] = (150, 150, 144); t[:, ::4] = (150, 150, 144); add('tile', t)
t = noise_tex((72, 70, 66), 6, 17); add('floor', t)
m = noise_tex((54, 20, 24), 10, 18)
mr = rngt(19)
for _ in range(7):
    x, y = mr.integers(0, 16, 2)
    for s in range(10):
        m[y % 16, x % 16] = (150, 32, 40); x += mr.integers(-1, 2); y += mr.integers(-1, 2)
for _ in range(10):
    x, y = mr.integers(0, 16, 2); m[y, x] = (196, 70, 70)
add('myc', m)
add('rail', noise_tex((52, 64, 58), 5, 20))
g = noise_tex((40, 110, 70), 6, 21); g[3:13, 3:13] = (230, 232, 226); g[5:11, 7:9] = (40, 110, 70); g[7:9, 5:11] = (40, 110, 70); add('sign', g)
add('rubble', noise_tex((112, 110, 104), 22, 22))
add('dirt', noise_tex((92, 72, 54), 12, 23))
lv = noise_tex((54, 70, 40), 20, 24); hole = rngt(25).random((16, 16)) < 0.18; lv[hole] = (30, 38, 24); add('leaves', lv)
lg = noise_tex((80, 64, 48), 8, 26); lg[:, ::4] = (60, 48, 34); add('log', lg)
add('roof', noise_tex((86, 86, 84), 8, 27))
a = noise_tex((92, 92, 92), 8, 28); a[::5, :] = (70, 70, 70); add('dark_wall', a)

TL = list(T); TI = {k: i for i, k in enumerate(TL)}
TEX = np.stack([T[k] for k in TL])

BLOCKS = {}  # id -> (top, side, bottom)
def blk(i, top, side=None, bot=None):
    BLOCKS[i] = (TI[top], TI[side or top], TI[bot or side or top])
names = ['asphalt', 'asphalt_y', 'asphalt_w', 'asphalt_c', 'sidewalk', 'curb', 'concrete', 'concrete2', 'brick',
         'window', 'window_broken', 'shutter', 'tile', 'floor', 'myc', 'rail', 'sign', 'rubble', 'dirt', 'leaves', 'log',
         'roof', 'dark_wall']
B = {}
for i, n in enumerate(names, 1):
    B[n] = i
    blk(i, n if n not in ('window', 'window_broken', 'shutter', 'brick', 'concrete', 'concrete2', 'dark_wall', 'sign') else 'roof', n,
        'concrete')
blk(B['log'], 'log'); blk(B['leaves'], 'leaves'); blk(B['tile'], 'tile'); blk(B['myc'], 'myc'); blk(B['rail'], 'rail')
blk(B['sign'], 'sign')
FT = np.zeros((len(names) + 1, 3), int)
for i, f in BLOCKS.items(): FT[i] = f


# ---------------- rotation helpers ----------------
def rx(a):
    c, s = np.cos(a), np.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a):
    c, s = np.cos(a), np.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a):
    c, s = np.cos(a), np.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


class Box:
    __slots__ = ('c', 'h', 'R', 'col', 'var', 'seed', 'emit', 'fn')
    def __init__(s, c, h, R=None, col=(128, 128, 128), var=0.12, seed=0, emit=0.0, fn=None):
        s.c = np.asarray(c, float); s.h = np.asarray(h, float); s.R = np.eye(3) if R is None else R
        s.col = np.asarray(col, float); s.var = var; s.seed = seed; s.emit = emit; s.fn = fn


def hashn(ix, iy, iz, seed):
    h = (ix.astype(np.int64) * 73856093) ^ (iy.astype(np.int64) * 19349663) ^ (iz.astype(np.int64) * 83492791) ^ (seed * 2654435761)
    h = (h ^ (h >> 13)) * 1274126177
    return ((h >> 8) & 0xffff) / 65535.0


# ---------------- renderer ----------------
def render(W, boxes, cam, yaw, pitch, roll=0.0, fov=78, size=(640, 360), env=None, ret_depth=False):
    env = env or {}
    Wp, Hp = size
    NX, NY, NZ = W.shape
    f = np.array([np.sin(yaw) * np.cos(pitch), np.sin(pitch), np.cos(yaw) * np.cos(pitch)])
    r = np.array([-np.cos(yaw), 0, np.sin(yaw)])
    u = np.cross(r, f)  # up
    u = -u if u[1] < 0 else u
    # roll
    cr_, sr_ = np.cos(roll), np.sin(roll)
    r2 = r * cr_ + u * sr_; u2 = u * cr_ - r * sr_
    tanf = np.tan(np.radians(fov) / 2); asp = Wp / Hp
    xs = ((np.arange(Wp) + 0.5) / Wp * 2 - 1) * tanf * asp
    ys = -((np.arange(Hp) + 0.5) / Hp * 2 - 1) * tanf
    X, Y = np.meshgrid(xs, ys)
    D = f[None, None] + X[..., None] * r2 + Y[..., None] * u2
    D = (D / np.linalg.norm(D, axis=-1, keepdims=True)).reshape(-1, 3)
    N = len(D); cam = np.asarray(cam, float)
    # ---- voxel DDA
    P = np.tile(cam, (N, 1)); cell = np.floor(P).astype(int)
    step = np.sign(D).astype(int); step[step == 0] = 1
    with np.errstate(divide='ignore', invalid='ignore'):
        tdelta = np.abs(1 / D)
        tmax = np.where(D > 0, (cell + 1 - P) / D, (P - cell) / -D)
    tmax = np.nan_to_num(tmax, nan=1e9, posinf=1e9)
    tdelta = np.nan_to_num(tdelta, nan=1e9, posinf=1e9)
    hit = np.zeros(N, bool); bk = np.zeros(N, np.uint8); ax = np.zeros(N, int); tt = np.full(N, 1e9)
    # start inside a block?
    maxd = env.get('maxd', 140)
    for it in range(int(maxd * 1.8)):
        idx = np.where(~hit)[0]
        if len(idx) == 0: break
        a = np.argmin(tmax[idx], axis=1)
        tcur = tmax[idx, a]
        cell[idx, a] += step[idx, a]; tmax[idx, a] += tdelta[idx, a]
        c = cell[idx]
        ins = (c[:, 0] >= 0) & (c[:, 0] < NX) & (c[:, 1] >= 0) & (c[:, 1] < NY) & (c[:, 2] >= 0) & (c[:, 2] < NZ)
        b = np.zeros(len(idx), np.uint8); b[ins] = W[c[ins, 0], c[ins, 1], c[ins, 2]]
        got = b > 0
        gi = idx[got]; hit[gi] = True; bk[gi] = b[got]; ax[gi] = a[got]; tt[gi] = tcur[got]
        far = (~ins) | (tcur > maxd)
        far &= ~got
        hit[idx[far]] = True
    solid = bk > 0
    Ph = cam + D * tt[:, None]
    nrm = np.zeros((N, 3)); nrm[np.arange(N), ax] = -step[np.arange(N), ax]
    col = np.zeros((N, 3)); emit = np.zeros(N)
    # block texture
    sidx = np.where(solid)[0]
    if len(sidx):
        p = Ph[sidx] - nrm[sidx] * 1e-4; a_ = ax[sidx]
        fx = np.where(a_ == 0, p[:, 2], p[:, 0]); fy = np.where(a_ == 1, p[:, 2], p[:, 1])
        uu = np.floor((fx % 1) * 16).astype(int) % 16; vv = (15 - np.floor((fy % 1) * 16).astype(int)) % 16
        top = (a_ == 1) & (nrm[sidx, 1] > 0); bot = (a_ == 1) & (nrm[sidx, 1] < 0)
        fi = np.where(top, 0, np.where(bot, 2, 1))
        col[sidx] = TEX[FT[bk[sidx], fi], vv, uu]
    tbest = np.where(solid, tt, 1e9)
    # ---- boxes
    gidx = np.arange(N).reshape(Hp, Wp)
    corners = np.array([[i, j, k] for i in (-1, 1) for j in (-1, 1) for k in (-1, 1)], float)
    nb = len(boxes)
    RECT = []
    if nb:
        Cc = np.array([b.c for b in boxes]); Hh = np.array([b.h for b in boxes]); RR = np.array([b.R for b in boxes])
        PC = Cc[:, None, :] + np.einsum('nij,nkj->nki', RR, corners[None] * Hh[:, None, :]) - cam
        ZC = PC @ f
        far = np.linalg.norm(Cc - cam, axis=1) - np.linalg.norm(Hh, axis=1) > maxd
        bad = ~(np.isfinite(PC).all((1, 2)) & np.isfinite(RR).all((1, 2)))
        allbehind = (ZC <= 0.02).all(1) | bad; allfront = (ZC > 0.02).all(1) & ~bad
        with np.errstate(divide='ignore', invalid='ignore'):
            SX = (PC @ r2) / (ZC * tanf * asp); SY = (PC @ u2) / (ZC * tanf)
        X0 = np.floor((SX.min(1) + 1) / 2 * Wp).astype(np.int64) - 1; X1 = np.ceil((SX.max(1) + 1) / 2 * Wp).astype(np.int64) + 1
        Y0 = np.floor((1 - SY.max(1)) / 2 * Hp).astype(np.int64) - 1; Y1 = np.ceil((1 - SY.min(1)) / 2 * Hp).astype(np.int64) + 1
        X0 = np.clip(X0, 0, Wp); X1 = np.clip(X1, 0, Wp); Y0 = np.clip(Y0, 0, Hp); Y1 = np.clip(Y1, 0, Hp)
    for bi, bx in enumerate(boxes):
        if allbehind[bi] or far[bi]: continue
        Rt = bx.R.T
        if allfront[bi]:
            x0, x1, y0, y1 = X0[bi], X1[bi], Y0[bi], Y1[bi]
            if x0 >= x1 or y0 >= y1: continue
            sub = gidx[y0:y1, x0:x1].ravel()
        else:
            sub = gidx.ravel()
        o = Rt @ (cam - bx.c); d = D[sub] @ Rt.T
        d = np.where(np.abs(d) < 1e-9, 1e-9, d)
        inv = 1.0 / d
        t1 = (-bx.h - o) * inv; t2 = (bx.h - o) * inv
        tn = np.minimum(t1, t2); tf = np.maximum(t1, t2)
        tnear = tn.max(1); tfar = tf.min(1)
        m = (tnear < tfar) & (tnear > 0.05) & (tnear < tbest[sub])
        if not m.any(): continue
        li = np.where(m)[0]
        tb = tnear[li]
        axl = np.argmax(tn[li], 1)
        lp = o + d[li] * tb[:, None]
        sgn = np.sign(d[li, axl]) * -1
        q = np.floor((lp + bx.h) * 16 + 1e-6).astype(int)
        n_ = hashn(q[:, 0], q[:, 1], q[:, 2], bx.seed)
        cc = bx.col[None] * (1 + (n_[:, None] - 0.5) * 2 * bx.var)
        em = np.full(len(li), float(bx.emit))
        nsg = sgn.copy()
        if bx.fn is not None:
            r_ = bx.fn(cc, lp, axl, sgn, bx.h)
            if isinstance(r_, tuple):
                cc, al, em = r_
                if not al.all():
                    bad = np.where(~al)[0]
                    lb = li[bad]
                    tfb = tfar[lb]
                    ok2 = tfb < tbest[sub[lb]]
                    ax2 = np.argmin(tf[lb], 1)
                    lp2 = o + d[lb] * tfb[:, None]
                    sg2 = np.sign(d[lb, ax2])
                    c2, al2, em2 = bx.fn(cc[bad], lp2, ax2, sg2, bx.h)
                    good2 = al2 & ok2
                    cc = cc.copy(); cc[bad] = c2; em = em.copy(); em[bad] = em2
                    tb = tb.copy(); tb[bad] = tfb; axl = axl.copy(); axl[bad] = ax2; nsg[bad] = -sg2
                    al = al.copy(); al[bad] = good2
                keep = al
                li, tb, axl, nsg, cc, em = li[keep], tb[keep], axl[keep], nsg[keep], cc[keep], em[keep]
                if len(li) == 0: continue
            else:
                cc = r_
        ii = sub[li]
        tbest[ii] = tb
        nl = np.zeros((len(ii), 3)); nl[np.arange(len(ii)), axl] = nsg
        nrm[ii] = nl @ bx.R.T
        col[ii] = cc; emit[ii] = em
        solid[ii] = True
    tt = tbest
    Ph = cam + D * np.minimum(tt, 1e4)[:, None]
    # ---- lighting (mc face shading)
    n2 = nrm ** 2
    shade = n2[:, 1] * np.where(nrm[:, 1] > 0, 1.0, 0.5) + n2[:, 0] * 0.62 + n2[:, 2] * 0.8
    amb = env.get('amb', 1.0)
    if 'amb_y' in env:
        (ylo, alo), (yhi, ahi) = env['amb_y']
        amb = alo + (ahi - alo) * np.clip((Ph[:, 1] - ylo) / (yhi - ylo), 0, 1)
    light = shade * amb
    # flashlight (cone from camera)
    if env.get('flash'):
        fs, fpow = env['flash']
        fdir = env.get('flash_dir', f)
        cosang = D @ fdir
        spot = np.clip((cosang - 0.90) / 0.08, 0, 1) ** 1.5
        att = 1 / (1 + (tt / 9) ** 2)
        ndl = np.clip(-(nrm * D).sum(1), 0.25, 1)
        light = light + fpow * spot * att * ndl
    for (lp_, lcol, lpow, lrad) in env.get('points', []):
        v = np.asarray(lp_) - Ph; dist = np.linalg.norm(v, axis=1) + 1e-6
        ndl = np.clip((nrm * v).sum(1) / dist, 0, 1) * 0.7 + 0.3
        light = light + lpow * ndl * np.clip(1 - dist / lrad, 0, 1) ** 2
    raw = col.copy()
    col = col * light[:, None] * np.asarray(env.get('tint', (1, 1, 1)))[None]
    col = np.where(emit[:, None] > 0, raw * emit[:, None], col)
    # fog
    fogc = np.asarray(env.get('fog', (150, 158, 166)), float)
    f0, f1 = env.get('fogd', (14, 70))
    fg = np.clip((tt - f0) / (f1 - f0), 0, 1)[:, None] ** 0.9
    if env.get('fogdark'):
        fogc_arr = np.tile(fogc, (N, 1))
    col = np.where(solid[:, None], col * (1 - fg) + fogc * fg, 0)
    # sky
    skyb = np.asarray(env.get('sky', ((120, 130, 142), (176, 178, 176))), float)
    k = np.clip(D[:, 1] * 2.5, 0, 1)[:, None]
    sky = skyb[1] * (1 - k) + skyb[0] * k
    col = np.where(solid[:, None], col, sky)
    img = np.clip(col, 0, 255).reshape(Hp, Wp, 3).astype(np.uint8)
    if ret_depth: return img, np.where(solid, tt, 1e4).reshape(Hp, Wp)
    return img

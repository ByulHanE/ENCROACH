"""잠식 인트로 시네마틱 v3 (3분 23초) — 모드 실제 몹·ACR(ZeroContact 장비·TaCZ 총)·LR 소모품 사용."""
import numpy as np, os, re, sys, math
from PIL import Image, ImageDraw, ImageFilter
import scenes as S, models as Mo, animjs as AJ, acr, acr2, geo as GE
import world as Wd
from world import G
from eng import render, Box, rx, ry, rz
from post import post, font, KR, MONO, MONOB
import anim as A

FPS = 24
SZ = (640, 360)
OUT = '/tmp/cine/film'; os.makedirs(OUT, exist_ok=True)
SANS = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
SANSR = '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
BLACKKR = '/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc'

def ss(a, b, t):
    x = np.clip((t - a) / (b - a), 0, 1); return float(x * x * (3 - 2 * x))
def lerp(a, b, k): return a + (b - a) * k
def L3(a, b, k): return np.asarray(a, float) + (np.asarray(b, float) - np.asarray(a, float)) * k
def yaw_to(src, dst):
    d = np.asarray(dst, float) - np.asarray(src, float); return math.atan2(d[0], d[2])
def pitch_to(src, dst):
    d = np.asarray(dst, float) - np.asarray(src, float); return math.atan2(d[1], math.hypot(d[0], d[2]))
def shake(t, amp, seed=0):
    r = np.random.default_rng(seed); ph = r.uniform(0, 6.28, 9)
    y = (np.sin(t * 1.3 + ph[0]) * .6 + np.sin(t * 2.9 + ph[1]) * .3 + np.sin(t * 7.1 + ph[2]) * .1)
    p = (np.sin(t * 1.1 + ph[3]) * .6 + np.sin(t * 3.3 + ph[4]) * .3 + np.sin(t * 8.3 + ph[5]) * .1)
    q = (np.sin(t * 0.9 + ph[6]) * .6 + np.sin(t * 2.3 + ph[7]) * .4)
    return amp * 0.012 * y, amp * 0.010 * p, amp * 0.012 * q

# ============================================================ 장면 구성 요소
def snake(n): return re.sub(r'(?<!^)([A-Z])', r'_\1', n).lower()
_MODELS = {}
def mdl(n):
    if n not in _MODELS: _MODELS[n] = Mo.load(n + 'Model')
    return _MODELS[n]
PARTNER_INF = '/tmp/cine/infected_partner.png'
_PROPS = None
def props():
    global _PROPS
    if _PROPS is None:
        _PROPS = Wd.street_props()
        _PROPS += A_car(47.0, 12.0, 0.2, (66, 70, 64), 220)
    return list(_PROPS)
def A_car(x, z, yaw, col, seed):
    return Wd.car(x, z, yaw, col, seed)

class Scene:
    def __init__(s):
        s.boxes = []; s.reqs = []; s.lights = []; s.sprites = []; s.flash2d = []
    def mob(s, kind, pos, yaw, age=0.0, la=0.0, ld=0.0, e=None, atk=0.0, root=None, tex=None, hy=0.0, hp=0.0, lift=0.0, scale=1.0):
        s.reqs.append((kind, dict(limbAngle=la, limbDistance=ld, age=age * 20.0, e=e or {}, attackTime=atk, headYaw=hy, headPitch=hp),
                       dict(pos=pos, yaw=yaw, root=root, tex=tex, lift=lift, scale=scale)))
    def soldier(s, pos, yaw, st='lowready', kw=None, skin=1, gun='auto', dgun='hk416d', **gk):
        if isinstance(gun, str) and gun == 'auto': gun = dgun
        ch = acr.channels(st, **(kw or {}))
        b, hand = acr2.soldier(pos, yaw, ch, skin=f'acr/rifleman_{skin}.png', gun=gun, **gk)
        s.boxes += b
        return hand
    def resolve(s):
        by = {}
        for i, (k, fr, opt) in enumerate(s.reqs): by.setdefault(k, []).append((i, fr, opt))
        for k, lst in by.items():
            res = AJ.run(k + 'Model', [fr for _, fr, _ in lst])
            for (i, fr, opt), F in zip(lst, res):
                t = opt['tex'] or snake(k) + '.png'; ey = snake(k) + '_eyes.png'
                s.boxes += Mo.build(mdl(k), t, opt['pos'], opt['yaw'], eyes=ey if os.path.exists(Mo.TEXD + ey) else None,
                                    frame=F, root=opt['root'], lift=opt['lift'], scale=opt['scale'])
        s.reqs = []

def death_root(t, td, dur=0.6, side=1):
    if t < td: return None
    return rz(side * min(1.0, (t - td) / dur) ** 1.5 * np.pi / 2)

class Agent:
    """직선 경로로 움직이는 감염체 (출발 시각, 속도, 도착 후 공격 자세, 사망 시각)."""
    def __init__(s, kind, p0, p1, t0, speed, seed=0, die=None, e=None, tex=None, side=1):
        s.kind, s.p0, s.p1, s.t0, s.speed, s.seed, s.die = kind, np.array(p0, float), np.array(p1, float), t0, speed, seed, die
        s.e = e or {}; s.tex = tex; s.side = side
        s.len = float(np.linalg.norm(s.p1 - s.p0))
    def put(s, sc, t):
        tm = t if s.die is None else min(t, s.die)
        dist = max(0.0, (tm - s.t0) * s.speed); dist = min(dist, s.len)
        k = dist / s.len if s.len > 0 else 1
        p = L3(s.p0, s.p1, k)
        moving = (tm > s.t0) and dist < s.len
        yaw = yaw_to(s.p0, s.p1) if s.len > 0 else 0.0
        e = dict(s.e)
        e.setdefault('getAggroAnim', 1.0 if tm > s.t0 else 0.3)
        hurt = 0
        if s.die is not None and t >= s.die - 0.3: hurt = 10
        e['hurtTime'] = hurt
        atk = ((t * 2.0 + s.seed * 0.37) % 1.0) if (dist >= s.len and s.die is None) else 0.0
        sc.mob(s.kind, p, yaw, age=t + s.seed * 1.7, la=dist * 2.4 + s.seed, ld=(0.95 if moving else 0.08), e=e, atk=atk,
               root=death_root(t, s.die, side=s.side) if s.die is not None else None, tex=s.tex)

# ============================================================ 투영 · 2D 효과
def project(cam, yaw, pitch, roll, P, fov=78, size=SZ):
    r2, u2, f = S.basis(yaw, pitch, roll)
    v = np.asarray(P, float) - np.asarray(cam, float); z = v @ f
    if z <= 0.1: return None
    tanf = math.tan(math.radians(fov) / 2); asp = size[0] / size[1]
    x = (v @ r2) / (z * tanf * asp); y = (v @ u2) / (z * tanf)
    return ((x + 1) / 2 * size[0], (1 - y) / 2 * size[1], z)

_SMOKE = None
def smoke_tex():
    global _SMOKE
    if _SMOKE is None:
        p = '/tmp/lr/assets/lrtactical/textures/particle/'
        fs = sorted([f for f in os.listdir(p) if f.startswith('smoke_')]) if os.path.isdir(p) else []
        if not fs:
            import glob
            fs = sorted(glob.glob('/tmp/lr/assets/lrtactical/textures/**/smoke_*.png', recursive=True)); p = ''
        _SMOKE = [Image.open(os.path.join(p, f) if p else f).convert('RGBA') for f in fs]
    return _SMOKE

def dist_of(view, P):
    return float(np.linalg.norm(np.asarray(P, float) - np.asarray(view[0], float)))

def occl(spr, depth, x0, y0, dist):
    if depth is None: return spr
    w, h = spr.size
    a = np.asarray(spr).copy()
    xs0, ys0 = max(0, x0), max(0, y0); xs1, ys1 = min(depth.shape[1], x0 + w), min(depth.shape[0], y0 + h)
    if xs0 >= xs1 or ys0 >= ys1: return spr
    m = np.ones((h, w), bool)
    sub = depth[ys0:ys1, xs0:xs1] < dist
    m[ys0 - y0:ys1 - y0, xs0 - x0:xs1 - x0] = ~sub
    a[..., 3] = (a[..., 3] * m).astype(np.uint8)
    return Image.fromarray(a)

def draw_sprites(raw, sp, view, depth=None):
    """sp: (kind, world pos, size_world, alpha, color, seed)"""
    if not sp: return raw
    im = Image.fromarray(raw).convert('RGBA')
    cam, yaw, pitch, roll, fov = view
    sm = smoke_tex()
    layer = Image.new('RGBA', im.size, (0, 0, 0, 0))
    items = []
    for s in sp:
        pr = project(cam, yaw, pitch, roll, s[1], fov)
        if pr is None: continue
        items.append((pr[2], s, pr))
    for z, s, pr in sorted(items, key=lambda a: -a[0]):
        kind, P, size, alpha, col, seed = s
        px = size / (pr[2] * math.tan(math.radians(fov) / 2)) * SZ[1] / 2
        px = int(max(2, min(900, px)))
        if kind == 'smoke' and sm:
            t = sm[seed % len(sm)].resize((px, px), Image.BILINEAR)
            a = np.asarray(t).astype(float)
            a[..., :3] = a[..., :3] * 0 + np.array(col)
            a[..., 3] *= alpha
            t = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
            t = occl(t, depth, int(pr[0] - px / 2), int(pr[1] - px / 2), dist_of(view, P))
            layer.alpha_composite(t, (int(pr[0] - px / 2), int(pr[1] - px / 2)))
        elif kind == 'flash':
            g = Image.new('L', (px, px), 0); dd = ImageDraw.Draw(g)
            dd.ellipse((px * .3, px * .3, px * .7, px * .7), fill=int(255 * alpha))
            for k in range(6):
                a0 = seed * 0.7 + k * np.pi / 3
                dd.line((px / 2, px / 2, px / 2 + np.cos(a0) * px / 2, px / 2 + np.sin(a0) * px / 2), fill=int(200 * alpha), width=max(1, px // 14))
            g = g.filter(ImageFilter.GaussianBlur(max(1, px // 12)))
            c = Image.new('RGBA', (px, px), col + (0,)); c.putalpha(g)
            c = occl(c, depth, int(pr[0] - px / 2), int(pr[1] - px / 2), dist_of(view, P) - 0.4)
            layer.alpha_composite(c, (int(pr[0] - px / 2), int(pr[1] - px / 2)))
        elif kind == 'fire':
            g = Image.new('L', (px, px), 0); dd = ImageDraw.Draw(g)
            dd.ellipse((0, 0, px, px), fill=int(255 * alpha)); g = g.filter(ImageFilter.GaussianBlur(px // 5))
            c = Image.new('RGBA', (px, px), col + (0,)); c.putalpha(g)
            layer.alpha_composite(c, (int(pr[0] - px / 2), int(pr[1] - px / 2)))
    im.alpha_composite(layer)
    return np.asarray(im.convert('RGB'))

def _depth_mask(layer_img, depth, x0, y0, dist):
    return layer_img

def muzzle(sc, P, t, seed=0, power=1.0, light=True):
    if light: sc.lights.append((P, None, 1.2 * power, 6.0))
    sc.sprites.append(('flash', P, 0.55 * power, 1.0, (255, 226, 150), seed))

def explosion(sc, P, t, t0, seed=0):
    k = t - t0
    if k < 0: return 0.0
    if k < 0.25:
        sc.lights.append((P + np.array([0, 1.0, 0]), None, 5.0 * (1 - k / 0.25) + 1, 14.0))
        sc.sprites.append(('fire', P + np.array([0, 0.8, 0]), 3.5 + k * 8, 1.0 - k * 2, (255, 190, 90), seed))
        sc.sprites.append(('flash', P + np.array([0, 0.8, 0]), 5.0, 1.0 - k * 3, (255, 240, 200), seed))
    rng = np.random.default_rng(seed)
    for i in range(10):
        d = rng.normal(0, 1, 3); d[1] = abs(d[1]) * 1.4 + 0.5
        q = P + d * min(1.0, k * 2) * 2.2 + np.array([0, k * 0.8, 0])
        a = max(0.0, 0.85 - k / 5.0)
        if a > 0: sc.sprites.append(('smoke', q, 2.2 + k * 1.2, a, (70, 66, 62), i + seed))
    return max(0.0, 1 - k / 0.6)

def smoke_cloud(sc, P, t, t0, seed=0, col=(196, 198, 200)):
    k = t - t0
    if k < 0: return
    rng = np.random.default_rng(seed)
    n = int(min(26, 4 + k * 8))
    for i in range(n):
        d = rng.normal(0, 1, 3); d[1] = abs(d[1]) * 0.6
        r = min(1.0, k / 4.0) * 4.5
        q = P + d * r * np.array([1, 0.5, 1]) + np.array([0, 0.6 + i * 0.05, 0])
        sc.sprites.append(('smoke', q, 2.6 + min(k, 4) * 0.8, 0.8 * (1 - 0.85 * ss(12, 30, k)), col, i + seed))

# ============================================================ 화면 위 그래픽
def draw_info(img, k):
    """바디캠 왼쪽 아래 영어 정보 (k: 0→1 타자 효과)."""
    d = ImageDraw.Draw(img, 'RGBA')
    lines = ['ARCHE CONTAINMENT RESPONSE  /  TEAM 2', 'OPERATOR  K. VANCE   [CAM-02]', 'APR 17 2031   05:48:12 EST',
             'NORTH END, BOSTON  -  SECTOR 7', 'OBJ: RECOVER SAMPLE CASE  A-113']
    F = font(MONO, 19)
    y = 720 - 40 - 24 * len(lines)
    tot = sum(len(l) for l in lines); n = int(tot * k)
    d.rectangle((40, y - 10, 470, 720 - 34), fill=(0, 0, 0, int(90 * min(1, k * 4))))
    for i, l in enumerate(lines):
        s = l[:max(0, n)]; n -= len(l)
        d.text((52, y + i * 24), s, font=F, fill=(232, 236, 230) if i else (90, 230, 210))

def subtitle(img, text, y=580):
    if not text: return
    d = ImageDraw.Draw(img, 'RGBA'); F = font(KR, 30)
    w = d.textlength(text, font=F); x = (1280 - w) / 2
    d.rectangle((x - 16, y - 6, x + w + 16, y + 44), fill=(0, 0, 0, 120)); d.text((x, y), text, font=F, fill=(244, 244, 236))

def arke_logo(d, cx, cy, s, col=(40, 176, 166), bg=(255, 255, 255), text=True):
    pts = [(cx + s * math.cos(a), cy + s * math.sin(a)) for a in np.linspace(0, 2 * np.pi, 7)[:-1] + np.pi / 6]
    d.polygon(pts, fill=col)
    d.line([(cx - s * .45, cy + s * .45), (cx, cy - s * .5), (cx + s * .45, cy + s * .45)], fill=bg, width=max(2, int(s * .16)))
    if text:
        F = font(SANS, int(s * .9)); w = d.textlength('ARCHE', font=F)
        d.text((cx - w / 2, cy + s * 1.15), 'ARCHE', font=F, fill=col)

TICK = ('QUARANTINE ZONE EXPANDED TO 12 DISTRICTS  ·  RESIDENTS URGED TO STAY INDOORS  ·  ARCHE PHARMACEUTICALS DECLINES TO COMMENT  ·  '
        'NATIONAL GUARD CHECKPOINTS ON ALL BRIDGES  ·  HOSPITALS AT CAPACITY  ·  DO NOT APPROACH INFECTED INDIVIDUALS  ·  ')

def news_overlay(img, t, head='UNKNOWN INFECTION SPREADS ACROSS NORTH END', loc='AERIAL  ·  NORTH END, BOSTON', clock='05:31 AM', k=1.0):
    d = ImageDraw.Draw(img, 'RGBA')
    d.rectangle((1080, 34, 1236, 86), fill=(18, 40, 90, 230)); d.text((1094, 40), 'WNC', font=font(SANS, 30), fill=(255, 255, 255))
    d.text((1176, 44), '24', font=font(SANS, 26), fill=(255, 196, 40))
    if int(t * 2) % 2 == 0 or True:
        d.rectangle((44, 40, 132, 74), fill=(200, 20, 30, 240)); d.text((56, 42), 'LIVE', font=font(SANS, 24), fill=(255, 255, 255))
    d.text((144, 44), loc, font=font(SANSR, 20), fill=(240, 240, 240))
    x0 = int(lerp(-1200, 60, k))
    d.rectangle((x0, 520, x0 + 1160, 560), fill=(200, 20, 30, 245)); d.text((x0 + 16, 524), 'BREAKING NEWS', font=font(SANS, 28), fill=(255, 255, 255))
    d.rectangle((x0, 560, x0 + 1160, 618), fill=(245, 245, 245, 245)); d.text((x0 + 16, 566), head, font=font(SANS, 34), fill=(20, 24, 34))
    d.rectangle((60, 618, 1220, 650), fill=(18, 40, 90, 245))
    F = font(SANSR, 20); tw = d.textlength(TICK, font=F)
    off = (t * 140) % tw
    lay = Image.new('RGBA', (1050, 30), (0, 0, 0, 0)); dl = ImageDraw.Draw(lay)
    dl.text((-off, 2), TICK + TICK, font=F, fill=(235, 235, 235))
    img.paste(lay, (64, 620), lay)
    d.rectangle((1110, 618, 1220, 650), fill=(255, 196, 40, 255)); d.text((1122, 622), clock, font=font(SANS, 18), fill=(20, 20, 20))

def static_frame(seed, k=1.0, base=None):
    rng = np.random.default_rng(seed)
    a = rng.random((360, 640)) * 255
    a = np.repeat(np.repeat(a, 2, 0), 2, 1)
    a = np.stack([a] * 3, -1)
    for _ in range(8):
        y0 = rng.integers(0, 700); a[y0:y0 + rng.integers(4, 30)] *= rng.uniform(0.3, 1.4)
    if base is not None:
        a = np.asarray(base).astype(float) * (1 - k) + a * k
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))

def glitch_img(img, amt, seed):
    if amt <= 0: return img
    rng = np.random.default_rng(seed); a = np.asarray(img).copy()
    for _ in range(int(amt * 18)):
        y0 = rng.integers(0, 700); h = rng.integers(2, 30)
        a[y0:y0 + h] = np.roll(a[y0:y0 + h], int(rng.integers(-80, 80) * amt), 1)
        if rng.random() < 0.35: a[y0:y0 + h, :, rng.integers(0, 3)] = (a[y0:y0 + h, :, rng.integers(0, 3)] * 0.5).astype(np.uint8)
    return Image.fromarray(a)

def medterm(img, k, t):
    """의료 단말기 화면 끼워넣기: 부위 체력 회복 (k 0→1)."""
    d = ImageDraw.Draw(img, 'RGBA')
    x0, y0, W_, H_ = 760, 120, 440, 440
    d.rounded_rectangle((x0, y0, x0 + W_, y0 + H_), 16, fill=(20, 26, 20, 235), outline=(70, 90, 64, 255), width=6)
    d.rectangle((x0 + 22, y0 + 22, x0 + W_ - 22, y0 + H_ - 22), fill=(5, 18, 9, 255))
    GRN, DIM = (92, 255, 138), (47, 154, 82)
    F = font(MONOB, 18); Fs = font(MONO, 15)
    d.text((x0 + 36, y0 + 30), '+ ARCHE MED-TERMINAL', font=F, fill=GRN)
    d.text((x0 + 300, y0 + 30), 'LIVE', font=F, fill=(255, 80, 70) if int(t * 3) % 2 else GRN)
    # ECG
    pts = []
    for i in range(160):
        xx = x0 + 36 + i * 2.3; ph = (i * 0.09 + t * 3) % 2.2
        yy = y0 + 72 - (14 if 0.95 < ph < 1.02 else (-6 if 1.02 < ph < 1.08 else 0))
        pts.append((xx, yy))
    d.line(pts, fill=GRN, width=2)
    # body silhouette (32x64 grid)
    RECT = {'HEAD': (8, 0, 23, 15), 'THORAX': (8, 16, 23, 27), 'STOMACH': (8, 28, 23, 39), 'L.ARM': (0, 16, 7, 39),
            'R.ARM': (24, 16, 31, 39), 'L.LEG': (8, 40, 15, 63), 'R.LEG': (16, 40, 23, 63)}
    hp0 = {'HEAD': .8, 'THORAX': .55, 'STOMACH': .7, 'L.ARM': .9, 'R.ARM': .45, 'L.LEG': .12, 'R.LEG': .7}
    sx, sy, sc_ = x0 + 50, y0 + 100, 4.6
    def colr(v):
        return (92, 255, 138) if v > .7 else ((255, 210, 70) if v > .35 else (255, 70, 60))
    for i, (nm, (a, b, c, e)) in enumerate(RECT.items()):
        v = lerp(hp0[nm], 1.0 if nm != 'L.LEG' else 0.62, k)
        cl = colr(v)
        if nm == 'L.LEG' and k < 0.5 and int(t * 4) % 2: cl = (120, 20, 20)
        d.rectangle((sx + a * sc_, sy + b * sc_, sx + (c + 1) * sc_ - 2, sy + (e + 1) * sc_ - 2), fill=cl + (230,))
        yy = y0 + 104 + i * 34
        d.text((x0 + 214, yy), nm, font=Fs, fill=GRN)
        d.rectangle((x0 + 300, yy + 2, x0 + 300 + 100, yy + 14), outline=DIM)
        d.rectangle((x0 + 300, yy + 2, x0 + 300 + int(100 * v), yy + 14), fill=cl)
    d.text((x0 + 214, y0 + 350), 'L.LEG  FRACTURE' if k < 0.98 else 'L.LEG  SPLINTED', font=Fs, fill=(255, 90, 80) if k < 0.98 else GRN)
    d.text((x0 + 214, y0 + 372), f'TRANSFUSION  {int(k * 100):3d}%', font=Fs, fill=GRN)
    d.text((x0 + 36, y0 + 400), f'BLOOD {int(lerp(2300, 4600, k))} ml   HR {int(lerp(142, 96, k))}', font=Fs, fill=GRN)

def gauge_view(sc, cam, B3, t, na):
    tilt = rx(-0.3)
    dc = np.array([0.0, -0.1, 0.40])
    sc.boxes.append(S.cam_box(cam, B3, dc, (0.12, 0.16, 0.03), tilt, (88, 96, 66), 0.12, 501, 0, S.device_fn))
    sc.boxes.append(S.cam_box(cam, B3, dc + tilt @ np.array([0, 0.04, -0.034]), (0.095, 0.08, 0.004), tilt, (20, 60, 34), 0.0, 502, 1.15,
                              A.screen_k(na, na < 0.9 and int(t * 6) % 2 == 0)))
    for s in (-1, 1):
        sc.boxes.append(S.cam_box(cam, B3, dc + np.array([s * 0.135, -0.06, -0.01]), (0.035, 0.08, 0.05), tilt @ rz(s * 0.2), (40, 38, 34), 0.12, 510 + s))
        sc.boxes.append(S.cam_box(cam, B3, dc + np.array([s * 0.19, -0.23, -0.10]), (0.065, 0.065, 0.18), rx(-0.9) @ ry(-s * 0.35), (60, 62, 58), 0.12, 520 + s))

def my_gun(sc, cam, B3, t, up=1.0, kick=0.0, sway=0.0, aim=0.0, gun='hk416d'):
    M = np.stack(B3, 1)
    off = np.array([lerp(0.17, 0.07, aim), lerp(-0.21, -0.15, aim) - (1 - up) * 0.35 + kick * 0.03, 0.42 - kick * 0.06])
    Rg = M @ ry(lerp(0.07, 0.02, aim) + sway * 0.04) @ rx(-0.04 + kick * 0.6 - (1 - up) * 0.6)
    bs = GE.gun_boxes(gun, cam + M @ off, Rg, 0.6, lod=True)
    f = B3[2]
    sc.boxes += [b for b in bs if (b.c - cam) @ f > 0.22]
    return cam + M @ (off + np.array([0, 0.05, 0.75])) + f * 0.5

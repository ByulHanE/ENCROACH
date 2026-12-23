import numpy as np, os, re
from PIL import Image, ImageDraw, ImageFilter
import scenes as S, models as Mo, animjs as AJ, acr
from eng import render, Box, rx, ry
from world import G
from post import post, font, KR, MONO, MONOB
import world as Wd

W = S.get_world()
OUT = '/tmp/cine/v2'; os.makedirs(OUT, exist_ok=True)
SANS = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
SANSR = '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'

def snake(n): return re.sub(r'(?<!^)([A-Z])', r'_\1', n).lower()
_M = {}
def mob(n, pos, yaw, age=1.0, la=0.0, ld=0.0, e=None, atk=0.0, root=None, tex=None):
    if n not in _M: _M[n] = Mo.load(n + 'Model')
    fr = AJ.run(n + 'Model', [dict(limbAngle=la, limbDistance=ld, age=age * 20, e=e or {}, attackTime=atk)])[0]
    t = tex or snake(n) + '.png'; ey = snake(n) + '_eyes.png'
    return Mo.build(_M[n], t, pos, yaw, eyes=ey if os.path.exists(Mo.TEXD + ey) else None, frame=fr, root=root)

# ---------------------------------------------------------------- 1) 뉴스 도입
def news():
    rng = np.random.default_rng(4)
    bx = Wd.street_props()
    kinds = ['InfectedHuman'] * 14 + ['Splitface'] * 3 + ['Headless'] * 2 + ['BilePorter']
    for i, k in enumerate(kinds):
        bx += mob(k, (rng.uniform(42, 58), G, rng.uniform(60, 110)), rng.uniform(-0.6, 0.6) + np.pi * (i % 2), age=i, la=i * 3, ld=0.7)
    cam = (50.5, G + 26, 44.0); yaw, pitch = 0.12, -0.62
    env = dict(S.DAWN, amb=0.85, fogd=(30, 120))
    raw = render(W, bx, cam, yaw, pitch, 0.02, 55, (640, 360), env)
    im = Image.fromarray(raw).resize((1280, 720), Image.NEAREST)
    # smoke plumes
    sm = Image.new('L', (1280, 720), 0); d = ImageDraw.Draw(sm)
    for (x, y, r) in ((320, 210, 60), (980, 160, 80), (640, 260, 40)):
        for k in range(14):
            d.ellipse((x - r + k * 6 - 30, y - k * 22 - r, x + r + k * 10, y - k * 22 + r), fill=150 + k * 5)
    sm = sm.filter(ImageFilter.GaussianBlur(18))
    im = Image.composite(Image.new("RGB", im.size, (48, 47, 46)), im, sm)
    a = np.asarray(im).astype(float)
    a = a * 0.95 + 6; a = np.clip(a + np.random.default_rng(1).normal(0, 4, a.shape[:2] + (1,)), 0, 255)
    im = Image.fromarray(a.astype(np.uint8))
    d = ImageDraw.Draw(im, 'RGBA')
    # channel bug
    d.rectangle((1080, 34, 1236, 86), fill=(18, 40, 90, 230)); d.text((1094, 40), 'WNC', font=font(SANS, 30), fill=(255, 255, 255))
    d.text((1176, 44), '24', font=font(SANS, 26), fill=(255, 196, 40))
    d.rectangle((44, 40, 132, 74), fill=(200, 20, 30, 240)); d.text((56, 42), 'LIVE', font=font(SANS, 24), fill=(255, 255, 255))
    d.text((144, 44), 'AERIAL  ·  NORTH END, BOSTON', font=font(SANSR, 20), fill=(240, 240, 240))
    # lower third
    d.rectangle((60, 520, 1220, 560), fill=(200, 20, 30, 245)); d.text((76, 524), 'BREAKING NEWS', font=font(SANS, 28), fill=(255, 255, 255))
    d.rectangle((60, 560, 1220, 618), fill=(245, 245, 245, 245))
    d.text((76, 566), 'UNKNOWN INFECTION SPREADS ACROSS NORTH END', font=font(SANS, 34), fill=(20, 24, 34))
    d.rectangle((60, 618, 1220, 650), fill=(18, 40, 90, 245))
    d.text((76, 622), 'QUARANTINE ZONE EXPANDED TO 12 DISTRICTS  ·  RESIDENTS URGED TO STAY INDOORS  ·  ARCHE PHARMA', font=font(SANSR, 20), fill=(235, 235, 235))
    d.rectangle((1110, 618, 1220, 650), fill=(255, 196, 40, 255)); d.text((1122, 622), '05:31 AM', font=font(SANS, 18), fill=(20, 20, 20))
    im.save(f'{OUT}/01_news.jpg', quality=92)

# ---------------------------------------------------------------- 2) 치지직 몽타주 — 교통 CCTV
def cctv():
    rng = np.random.default_rng(8)
    bx = Wd.street_props()
    for i in range(16):
        k = ['InfectedHuman', 'InfectedHuman', 'Splitface', 'InfectedCrawler', 'HeadCrawler'][i % 5]
        bx += mob(k, (rng.uniform(42, 57), G, rng.uniform(70, 96)), rng.uniform(-0.4, 0.4) + np.pi, age=i * 2, la=i * 4, ld=0.9,
                  e=dict(getAggroAnim=1.0))
    bx += mob('CorpseGlutton', (32.0, G + 7, 84), 0.3, la=10, ld=1, e=dict(getRun=1.0, isAggressive=1.0, getClimb=1.0), root=rz_(np.pi / 2))
    cam = (61.0, G + 9.5, 66.0); yaw, pitch = -0.55, -0.42
    env = dict(S.DAWN, amb=0.9)
    raw = render(W, bx, cam, yaw, pitch, 0.0, 70, (640, 360), env)
    a = raw.astype(float)
    g = a.mean(2, keepdims=True); a = a * 0.25 + g * 0.75; a = a * np.array([0.92, 1.0, 0.95])
    im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).resize((1280, 720), Image.NEAREST)
    a = np.asarray(im).astype(float)
    rng = np.random.default_rng(3)
    a += rng.normal(0, 12, a.shape[:2] + (1,))
    for _ in range(9):
        y0 = rng.integers(0, 700); h = rng.integers(2, 14); a[y0:y0 + h] = np.roll(a[y0:y0 + h], rng.integers(-50, 50), 1)
    a[::3] *= 0.85
    im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
    d = ImageDraw.Draw(im)
    F = font(MONOB, 24)
    d.text((40, 30), 'CAM 07  HANOVER ST / CROSS ST', font=F, fill=(240, 240, 240))
    d.text((40, 664), '04-17-2031  05:39:52', font=F, fill=(240, 240, 240))
    d.text((1060, 30), '● REC', font=F, fill=(240, 60, 60))
    d.text((1000, 664), 'SIGNAL  ▂▃▁▁', font=F, fill=(240, 240, 240))
    im.save(f'{OUT}/02_cctv.jpg', quality=92)

def rz_(a):
    from eng import rz
    return rz(a)

# ---------------------------------------------------------------- 3) 바디캠 + 왼쪽 아래 정보
def bodycam():
    import acr2, geo as GE
    bx = Wd.street_props()
    t = 2.0
    specs = ((47.3, 16.6, 0.06, 'lowready', dict(ls=t * 8, la=0.45, age=t * 20), dict(gun_mode='hands')),
             (44.4, 18.4, -0.1, 'aim', dict(age=t * 20, hy=-8), dict(gun_pitch=-0.03, gun_yaw=-0.1)),
             (49.6, 20.2, 0.2, 'lowready', dict(ls=t * 8 + 2, la=0.45, age=t * 20, hy=25), dict(gun_mode='hands')))
    for i, (x, z, yw, st, kw, gk) in enumerate(specs):
        ch = acr.channels(st, **kw)
        b, _ = acr2.soldier((x, G, z), yw, ch, skin=f'acr/rifleman_{i + 1}.png', gun=['hk416d', 'scar_l', 'mk18'][i], **gk)
        bx += b
    cam = np.array([46.0, G + 1.6, 13.5]); yaw, pitch, roll = 0.04, -0.04, 0.02
    B3 = S.basis(yaw, pitch, roll)
    M = np.stack(B3, 1)
    Rg = M @ ry(0.06) @ rx(-0.05)
    bx += GE.gun_boxes('hk416d', cam + M @ np.array([0.15, -0.2, 0.3]), Rg, 0.6, lod=True)
    raw = render(W, bx, cam, yaw, pitch, roll, 78, (640, 360), S.DAWN)
    img = post(raw, dict(S.POST, date=''), seed=5)
    d = ImageDraw.Draw(img, 'RGBA')
    lines = ['ARCHE CONTAINMENT RESPONSE  /  TEAM 2', 'OPERATOR  K. VANCE   [CAM-02]', 'APR 17 2031   05:48:12 EST',
             'NORTH END, BOSTON  -  SECTOR 7', 'OBJ: RECOVER SAMPLE CASE  A-113']
    F = font(MONO, 19)
    y = 720 - 40 - 24 * len(lines)
    d.rectangle((40, y - 10, 470, 720 - 34), fill=(0, 0, 0, 90))
    for i, l in enumerate(lines):
        d.text((52, y + i * 24), l, font=F, fill=(232, 236, 230) if i else (90, 230, 210))
    img.save(f'{OUT}/03_bodycam.jpg', quality=92)

if __name__ == '__main__':
    import sys
    for f in (sys.argv[1:] or ['news', 'cctv', 'bodycam']): globals()[f]()

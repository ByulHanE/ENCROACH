import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

KR = '/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc'
KRB = '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'
MONO = '/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'
MONOB = '/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf'
def font(p, s, idx=1):
    try: return ImageFont.truetype(p, s, index=idx if p.endswith('ttc') else 0)
    except Exception: return ImageFont.truetype(KR, s, index=1)

def motion_blur(a, dx, dy, n=9):
    acc = np.zeros_like(a)
    for i in range(n):
        t = i / (n - 1) - 0.5
        acc += np.roll(np.roll(a, int(round(dx * t)), 1), int(round(dy * t)), 0)
    return acc / n

def post(rgb, o, seed=0):
    rng = np.random.default_rng(seed)
    im = Image.fromarray(rgb).resize((1280, 720), Image.NEAREST)
    a = np.asarray(im).astype(np.float32) / 255
    H, W = a.shape[:2]
    # exposure / grade
    a = a * o.get('exp', 1.0)
    g = a.mean(2, keepdims=True)
    sat = o.get('sat', 0.6)
    a = a * sat + g * (1 - sat)
    a = a * np.asarray(o.get('grade', (0.94, 0.99, 1.04)))
    a = np.clip(a, 0, 1) ** o.get('gamma', 1.1)
    if o.get('flash'):  # muzzle flash white bloom
        fx, fy, fs = o['flash']
        yy, xx = np.mgrid[0:H, 0:W]
        d = np.sqrt((xx - fx) ** 2 + (yy - fy) ** 2)
        a = a + fs * np.exp(-d / 260)[..., None] * np.array([1.0, 0.92, 0.75]) + fs * 0.25
    if o.get('mblur'):
        dx, dy = o['mblur']; a = motion_blur(a, dx, dy, 11)
    # barrel + chromatic aberration
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    nx = (xx - W / 2) / (W / 2); ny = (yy - H / 2) / (W / 2)
    r2 = nx * nx + ny * ny
    out = np.zeros_like(a)
    ca = o.get('ca', 1.0)
    for c, k in enumerate([0.19 + 0.02 * ca, 0.19, 0.19 - 0.02 * ca]):
        f = 1 / (1 + k * r2 * 0.9)
        sx = np.clip(nx * f * (W / 2) * 1.04 + W / 2, 0, W - 1).astype(int)
        sy = np.clip(ny * f * (W / 2) * 1.04 + H / 2, 0, H - 1).astype(int)
        out[..., c] = a[sy, sx, c]
    a = out
    v = 1 - o.get('vig', 0.75) * np.clip(r2 / 1.25, 0, 1) ** 1.6
    a *= v[..., None]
    a += rng.normal(0, o.get('grain', 0.035), (H, W, 1))
    # glitch
    gl = o.get('glitch', 0)
    if gl:
        for _ in range(int(gl * 14)):
            y0 = rng.integers(0, H - 10); h = rng.integers(2, 26); sh = rng.integers(-60, 60) * gl
            a[y0:y0 + h] = np.roll(a[y0:y0 + h], int(sh), 1)
            if rng.random() < 0.3: a[y0:y0 + h, :, rng.integers(0, 3)] *= 0.75
        if gl > 0.6:
            band = rng.integers(0, H - 60)
            a[band:band + 40] = a[band:band + 40] * 0.3 + rng.random((40, W, 1)) * 0.5
    if o.get('black'):
        a *= o['black']
    a = np.clip(a, 0, 1)
    img = Image.fromarray((a * 255).astype(np.uint8))
    if o.get('crack'): img = crack(img, rng)
    hud(img, o)
    return img

def crack(img, rng):
    d = ImageDraw.Draw(img, 'RGBA')
    cx, cy = 880, 300
    for k in range(9):
        ang = rng.uniform(0, 2 * np.pi); x, y = cx, cy
        L = rng.uniform(200, 520)
        pts = [(x, y)]
        for s in range(10):
            ang += rng.uniform(-0.35, 0.35)
            x += np.cos(ang) * L / 10; y += np.sin(ang) * L / 10; pts.append((x, y))
            if rng.random() < 0.25:
                a2 = ang + rng.uniform(-1, 1)
                d.line([(x, y), (x + np.cos(a2) * 60, y + np.sin(a2) * 60)], fill=(230, 235, 240, 150), width=1)
        d.line(pts, fill=(235, 240, 245, 190), width=2)
        d.line([(p[0] + 2, p[1] + 1) for p in pts], fill=(0, 0, 0, 110), width=1)
    for r in (14, 26, 40):
        d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=(230, 235, 240, 120), width=1)
    return img

def hud(img, o):
    d = ImageDraw.Draw(img, 'RGBA')
    if o.get('nohud'): pass
    else:
        F = font(MONOB, 24); Fs = font(MONO, 20)
        if o.get('rec', True):
            d.ellipse((48, 44, 68, 64), fill=(230, 40, 40))
            d.text((80, 40), 'REC', font=F, fill=(240, 240, 240))
        d.text((48, 720 - 64), o.get('date', '2031-04-17  05:48:12'), font=Fs, fill=(235, 235, 225))
        d.text((1280 - 230, 40), 'CAM-02', font=Fs, fill=(235, 235, 225))
        bx = 1280 - 140
        d.rectangle((bx, 44, bx + 44, 62), outline=(235, 235, 225), width=2); d.rectangle((bx + 44, 49, bx + 48, 57), fill=(235, 235, 225))
        for i in range(o.get('bat', 2)): d.rectangle((bx + 4 + i * 13, 48, bx + 14 + i * 13, 58), fill=(235, 235, 225))
        d.text((1280 - 150, 720 - 64), o.get('tc', '00:00:12'), font=Fs, fill=(235, 235, 225))
    sub = o.get('sub')
    if sub:
        F = font(KR, 30)
        w = d.textlength(sub, font=F)
        x = (1280 - w) / 2; y = 720 - 140
        d.rectangle((x - 16, y - 6, x + w + 16, y + 44), fill=(0, 0, 0, 120))
        d.text((x, y), sub, font=F, fill=(244, 244, 236))

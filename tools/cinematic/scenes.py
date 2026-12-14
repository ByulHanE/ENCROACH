import numpy as np, sys, time, pickle, os
from eng import render, Box, rx, ry, rz
import world as Wd
from world import G
from actors import human, tentacle, rifle, corpse, tracker, _look
from post import post, font, KR, MONO, MONOB
from PIL import Image, ImageDraw

OUT = '/tmp/cine/frames'; os.makedirs(OUT, exist_ok=True)
SZ = (640, 360)

def get_world():
    p = '/tmp/cine/world.npy'
    if os.path.exists(p): return np.load(p)
    W = Wd.build(); np.save(p, W); return W

def basis(yaw, pitch, roll):
    f = np.array([np.sin(yaw) * np.cos(pitch), np.sin(pitch), np.cos(yaw) * np.cos(pitch)])
    r = np.array([-np.cos(yaw), 0, np.sin(yaw)])
    u = np.cross(r, f); u = -u if u[1] < 0 else u
    c, s = np.cos(roll), np.sin(roll)
    return r * c + u * s, u * c - r * s, f

def cam_box(cam, B3, off, half, Rl, col, var=0.1, seed=0, emit=0, fn=None):
    r, u, f = B3; M = np.stack([r, u, f], 1)
    return Box(np.asarray(cam) + M @ np.asarray(off, float), half, M @ Rl, col, var, seed, emit, fn)

DAWN = dict(amb=0.78, tint=(0.88, 0.93, 1.02), fog=(122, 128, 138), fogd=(20, 95),
            sky=((96, 106, 122), (170, 160, 146)))
POST = dict(sat=0.62, grade=(0.95, 0.99, 1.04), exp=0.95)

def roof_y(W, x, z):
    col = np.where(W[x, :, z] > 0)[0]; return col.max() + 1

def S1(W):  # 순찰
    cam = (45.6, G + 1.62, 12.0); yaw, pitch, roll = 0.06, -0.02, 0.035
    bx = Wd.street_props()
    bx += human((47.6, G, 17.2), np.pi - 0.45, 'survivor',
                pose=dict(head=(0.25, 0.05, 0), ra=(2.7, 0.25), la=(0.6, 0.1), ll=0.3, rl=-0.25), seed=10).boxes
    bx += rifle((47.75, G + 1.0, 16.75), (0.35, -0.5, -1), 400)
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=DAWN,
                post=dict(POST, sub='[무전] 2팀, 북쪽 구역 확인 바람.', tc='00:00:09', date='2031-04-17  05:48:12'))

def S0(W):
    d = S1(W); d['post'] = dict(POST, exp=0.45, glitch=1.0, black=0.55, tc='00:00:01', date='2031-04-17  05:48:04')
    return d

def device_fn(cc, lp, axl, sgn, h):
    out = cc.copy()
    m = (axl == 2) & (sgn < 0)
    if not m.any(): return out
    q = (lp[m] + h) / (2 * h)  # 0..1
    x, y = q[:, 0], q[:, 1]
    c = out[m]
    stripe = (y < 0.16) & (((x * 10 + y * 10) % 1) < 0.5)
    c[stripe] = (196, 160, 40)
    c[(y < 0.16) & ~stripe] = (30, 30, 26)
    # emblem screws
    for (sx, sy) in ((0.08, 0.92), (0.92, 0.92), (0.08, 0.22), (0.92, 0.22)):
        c[(abs(x - sx) < 0.025) & (abs(y - sy) < 0.02)] = (130, 136, 110)
    # red led
    c[(abs(x - 0.85) < 0.04) & (abs(y - 0.25) < 0.03)] = (255, 60, 50)
    out[m] = c
    return out

def screen_fn(cc, lp, axl, sgn, h):
    out = cc.copy()
    q = (lp + h) / (2 * h); x, y = q[:, 0], 1 - q[:, 1]
    c = np.tile(np.array([18, 60, 34], float), (len(q), 1))
    # scanlines
    c[(np.floor(y * 60) % 2) == 0] *= 0.8
    # arc gauge center (0.5, 0.8)
    dx, dy = x - 0.5, y - 0.85
    rr = np.sqrt(dx * dx + (dy * 1.25) ** 2); ang = np.arctan2(-dy, dx)
    arc = (abs(rr - 0.42) < 0.03) & (ang > 0.15) & (ang < np.pi - 0.15)
    c[arc] = (92, 255, 138)
    red = arc & (ang < 0.9)
    c[red] = (255, 70, 60)
    for k in range(9):
        a0 = 0.2 + k * (np.pi - 0.4) / 8
        tick = (abs(ang - a0) < 0.02) & (rr > 0.33) & (rr < 0.40)
        c[tick] = (60, 200, 110)
    na = 0.55  # needle near red zone
    nd = abs(np.sin(ang - na)) * rr
    needle = (nd < 0.012) & (rr < 0.4) & (np.cos(ang - na) > 0)
    c[needle] = (255, 240, 220)
    # bars text
    c[(y > 0.06) & (y < 0.12) & (x > 0.08) & (x < 0.6) & ((np.floor(x * 40) % 3) != 0)] = (92, 255, 138)
    c[(y > 0.14) & (y < 0.18) & (x > 0.08) & (x < 0.4) & ((np.floor(x * 40) % 2) == 0)] = (47, 154, 82)
    c[(y > 0.06) & (y < 0.12) & (x > 0.72) & (x < 0.92)] = (255, 70, 60)
    return c

def S2(W):  # 측정기
    cam = np.array([46.0, G + 1.62, 17.0]); yaw, pitch, roll = 0.1, -0.62, -0.05
    B3 = basis(yaw, pitch, roll)
    bx = Wd.street_props()
    bx += human((47.6, G, 19.8), np.pi + 0.3, 'survivor', pose=dict(la=(0.5, 0.1), ra=(1.2, 0.1), ll=-0.2, rl=0.2), seed=10).boxes
    tilt = rx(-0.3)
    dc = np.array([0.0, -0.1, 0.40])
    bx.append(cam_box(cam, B3, dc, (0.12, 0.16, 0.03), tilt, (88, 96, 66), 0.12, 501, 0, device_fn))
    bx.append(cam_box(cam, B3, dc + tilt @ np.array([0, 0.04, -0.034]), (0.095, 0.08, 0.004), tilt, (20, 60, 34), 0.0, 502, 1.15, screen_fn))
    bx.append(cam_box(cam, B3, dc + tilt @ np.array([0.08, 0.19, 0]), (0.015, 0.04, 0.015), tilt, (40, 40, 36), 0.1, 503))
    # gloved hands + sleeves
    for s in (-1, 1):
        bx.append(cam_box(cam, B3, (s * 0.135, -0.16, 0.39), (0.035, 0.08, 0.05), tilt @ rz(s * 0.2), (40, 38, 34), 0.12, 510 + s))
        bx.append(cam_box(cam, B3, (s * 0.19, -0.33, 0.30), (0.065, 0.065, 0.18), rx(-0.9) @ ry(-s * 0.35), (100, 96, 72), 0.12, 520 + s))
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=DAWN,
                post=dict(POST, sub='[동료] …수치 왜 이래.', tc='00:00:17', date='2031-04-17  05:48:20'))

def S3(W):  # 지하철 입구
    cam = np.array([62.3, G + 1 + 1.62, 39.7]); yaw, pitch, roll = 0.04, -0.58, 0.06
    B3 = basis(yaw, pitch, roll)
    bx = Wd.street_props()
    pr = human((63.9, G - 3, 43.6), 0.05, 'survivor', pose=dict(la=(1.4, 0.25), ra=(1.5, -0.1), head=(-0.2, -0.3, 0), ll=0.3, rl=-0.2), lean=0.15, seed=10)
    bx += pr.boxes
    bx += rifle((63.75, G - 3 + 1.35, 44.1), (0.0, -0.35, 1), 410)
    bx += corpse((62.4, G - 9, 49.4), np.pi * 0.92, seed=77)
    env = dict(DAWN, amb_y=((G - 6, 0.07), (G + 0.5, 0.78)), flash=(0, 3.0),
               flash_dir=None, fogd=(16, 70),
               points=[((63.9, G - 1.6, 44.8), None, 0.9, 5.0), ((62.6, G - 6.5, 48.6), None, 1.5, 5.5)])
    env['flash'] = (0, 1.1)
    # flashlight from camera direction
    env['flash_dir'] = B3[2] * 0.9 + B3[1] * -0.05
    env['flash_dir'] = env['flash_dir'] / np.linalg.norm(env['flash_dir'])
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=env,
                post=dict(POST, sub='[동료] 건드리지 마. 뒤로.', tc='00:00:29', date='2031-04-17  05:48:32', exp=1.0))

def S4(W):  # 습격
    cam = np.array([42.6, G + 1.55, 87.6]); yaw, pitch, roll = -0.6, -0.06, 0.16
    B3 = basis(yaw, pitch, roll)
    bx = Wd.street_props()
    pr = human((40.8, G, 90.0), np.pi * 0.25 + np.pi, 'survivor',
               pose=dict(la=(2.5, 0.6), ra=(1.9, 0.2), head=(0.3, 0.4, 0.2), ll=0.5, rl=-0.3), lean=-0.38, roll=0.12, seed=10)
    bx += pr.boxes
    inf = human((39.6, G + 0.6, 91.6), np.pi * 0.75 + np.pi, 'infected',
                pose=dict(la=(1.9, -0.2), ra=(1.7, 0.2), head=(0.1, 0.3, 0.2), ll=0.8, rl=-0.6, torso=0.2), lean=0.55, seed=30)
    bx += inf.boxes
    st = np.array([39.4, G + 1.9, 91.2])
    for k, dd in enumerate(((1, 0.1, -0.4), (1.2, -0.3, -0.9), (0.6, 0.6, -1.0), (1.0, -0.6, 0.2))):
        bx += tentacle(st, [dd, (dd[0], dd[1] - 0.5, dd[2] + 0.4)], 9, 0.2, 0.055, 600 + k * 20)
    # player's rifle bottom right + muzzle
    bx += [cam_box(cam, B3, (0.2, -0.22, 0.55), (0.03, 0.045, 0.32), rx(0.02) @ ry(-0.08), (36, 36, 38), 0.06, 700),
           cam_box(cam, B3, (0.17, -0.19, 1.0), (0.017, 0.017, 0.2), ry(-0.08), (30, 30, 32), 0.05, 701),
           cam_box(cam, B3, (0.26, -0.33, 0.42), (0.05, 0.05, 0.08), np.eye(3), (40, 38, 34), 0.1, 702),
           cam_box(cam, B3, (0.32, -0.42, 0.3), (0.07, 0.07, 0.2), rx(-0.6), (100, 96, 72), 0.12, 703)]
    muzzle = np.asarray(cam) + np.stack(B3, 1) @ np.array([0.16, -0.18, 1.25])
    env = dict(DAWN, points=[(muzzle, None, 0.8, 6.0)], amb=0.72)
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=env,
                post=dict(POST, sub='[동료] 쏴! 쏴!!', tc='00:00:41', date='2031-04-17  05:48:44',
                          flash=(840, 470, 0.22), mblur=(9, 2), glitch=0.1, exp=0.88))

def S5(W):  # 도주, 뒤돌아봄
    cam = np.array([49.5, G + 1.55, 106.5]); yaw, pitch, roll = np.pi + 0.55, 0.14, -0.12
    bx = Wd.street_props()
    bx += human((47.4, G, 101.0), 0.12, 'survivor', infected_level=1.0,
                pose=dict(la=(0.15, 0.1), ra=(0.3, 0.25), head=(0.0, -0.2, 0.45), ll=0, rl=0.05), seed=10).boxes
    bx += human((41.5, G, 97.5), 0.4, 'infected', pose=dict(la=(1.0, 0), ra=(0.6, 0), ll=0.6, rl=-0.6), lean=0.3, seed=31).boxes
    bx += human((44.5, G, 92.0), 0.1, 'infected', pose=dict(la=(1.4, 0), ra=(1.1, 0), ll=-0.6, rl=0.6), lean=0.25, seed=32).boxes
    tb = tracker((0, 0, 0), 0.0, seed=90)
    Rw = ry(-np.pi / 2) @ rx(-np.pi / 2); pw = np.array([32.0, G + 6.0, 100.5])
    for b in tb: b.c = pw + Rw @ b.c; b.R = Rw @ b.R
    bx += tb
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(DAWN, amb=0.74),
                post=dict(POST, sub='[무전] 2팀 응답하라. 2팀!', tc='00:00:53', date='2031-04-17  05:48:56',
                          mblur=(12, 3), glitch=0.12, exp=0.95))

def S6(W):  # 추락
    cam = np.array([51.2, G + 0.22, 121.0]); yaw, pitch, roll = np.pi + 0.15, 0.1, 1.32
    bx = Wd.street_props()
    bx += human((51.15, G, 119.75), 0.1, 'infected', pose=dict(la=(0.4, 0), ra=(0.2, 0), ll=0.5, rl=-0.35), lean=0.1, seed=33).boxes
    bx += human((48.5, G, 113.5), -0.1, 'survivor', infected_level=1.0, pose=dict(ll=-0.4, rl=0.4, la=(0.2, 0), ra=(0.1, 0)), seed=10).boxes
    bx.append(Box((50.2, G + 0.06, 120.2), (0.12, 0.06, 0.16), ry(0.6), (88, 96, 66), 0.1, 800))  # dropped gauge
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(DAWN, amb=0.55, tint=(0.82, 0.86, 0.95)),
                post=dict(POST, crack=True, glitch=0.4, exp=0.8, vig=0.9, tc='00:01:04', date='2031-04-17  05:49:07', bat=1))

def S7():
    img = Image.new('RGB', (1280, 720), (4, 4, 5))
    a = np.asarray(img).astype(np.float32)
    rng = np.random.default_rng(3)
    a += rng.normal(0, 7, (720, 1280, 1))
    img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
    d = ImageDraw.Draw(img)
    Fm = font(MONO, 22)
    lines = ['회수된 영상  ·  CAM-02', '2031-04-17  05:49:11  기록 종료']
    for i, t in enumerate(lines):
        F = font(KR, 24)
        w = d.textlength(t, font=F); d.text(((1280 - w) / 2, 210 + i * 40), t, font=F, fill=(170, 170, 164))
    Ft = font('/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc', 120)
    t = '잠식'
    w = d.textlength(t, font=Ft); x = (1280 - w) / 2; y = 330
    d.text((x - 4, y), t, font=Ft, fill=(120, 14, 20))
    d.text((x + 3, y), t, font=Ft, fill=(30, 90, 110))
    d.text((x, y), t, font=Ft, fill=(226, 222, 214))
    Fe = font(MONOB, 30)
    t = 'E N C R O A C H'; w = d.textlength(t, font=Fe); d.text(((1280 - w) / 2, 500), t, font=Fe, fill=(160, 40, 44))
    # glitch slices
    a = np.asarray(img).copy()
    for _ in range(6):
        y0 = rng.integers(330, 480); h = rng.integers(3, 12)
        a[y0:y0 + h] = np.roll(a[y0:y0 + h], rng.integers(-30, 30), 1)
    return Image.fromarray(a)

SCENES = [('0_녹화시작', S0), ('1_새벽순찰', S1), ('2_측정기', S2), ('3_지하철입구', S3),
          ('4_습격', S4), ('5_도주', S5), ('6_추락', S6)]

if __name__ == '__main__':
    W = get_world()
    which = sys.argv[1:] or [n for n, _ in SCENES] + ['7_기록종료']
    for name, fn in SCENES:
        if name not in which: continue
        t0 = time.time()
        d = fn(W)
        raw = render(W, d['boxes'], d['cam'], d['yaw'], d['pitch'], d['roll'], 78, SZ, d['env'])
        Image.fromarray(raw).save(f'{OUT}/raw_{name}.png')
        post(raw, d['post'], seed=hash(name) % 1000).save(f'{OUT}/{name}.png')
        print(name, round(time.time() - t0, 1), 's', flush=True)
    if '7_기록종료' in which:
        S7().save(f'{OUT}/7_기록종료.png')

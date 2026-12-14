"""인트로 시네마틱 미리보기 클립 — 프레임 렌더러.
usage: python3 anim.py <part> <nparts>   (프레임을 part/nparts로 나눠 병렬 렌더)
"""
import numpy as np, sys, os, json
from PIL import Image
from eng import render, Box, rx, ry, rz
import world as Wd
from world import G
from actors import human, tentacle, rifle, corpse, tracker
from post import post
import scenes as S

FPS = 24
OUT = '/tmp/cine/anim'; os.makedirs(OUT, exist_ok=True)
SZ = (640, 360)
SHOTS = [('s0', 4.0), ('s1', 10.0), ('s2', 8.0), ('s3', 12.0), ('s4', 12.0), ('s5', 14.0), ('s6', 10.0), ('s7', 10.0)]
STARTS = np.cumsum([0] + [d for _, d in SHOTS])
TOTAL = STARTS[-1]

def ss(a, b, t):  # smoothstep
    x = np.clip((t - a) / (b - a), 0, 1); return x * x * (3 - 2 * x)
def lerp(a, b, k): return a + (b - a) * k

def shake(t, amp=1.0, seed=0):
    r = np.random.default_rng(seed); ph = r.uniform(0, 6.28, 9)
    y = (np.sin(t * 1.3 + ph[0]) * .6 + np.sin(t * 2.9 + ph[1]) * .3 + np.sin(t * 7.1 + ph[2]) * .1)
    p = (np.sin(t * 1.1 + ph[3]) * .6 + np.sin(t * 3.3 + ph[4]) * .3 + np.sin(t * 8.3 + ph[5]) * .1)
    r_ = (np.sin(t * 0.9 + ph[6]) * .6 + np.sin(t * 2.3 + ph[7]) * .4)
    return amp * 0.012 * y, amp * 0.010 * p, amp * 0.012 * r_

def walkpose(ph, amp=0.6, arms=0.5):
    s = np.sin(ph) * amp
    return dict(ll=s, rl=-s, la=(-s * arms / amp * 0.6, 0.05), ra=(s * arms / amp * 0.6, 0.05))

def tc(gt):
    s = int(gt); return f'00:{s // 60:02d}:{s % 60:02d}'
def date(gt):
    s = 48 * 60 + 4 + int(gt); return f'2031-04-17  05:{s // 60:02d}:{s % 60:02d}'

PROPS = None
def props():
    global PROPS
    if PROPS is None: PROPS = Wd.street_props()
    return list(PROPS)

BASEP = dict(S.POST)

# ------------------------------------------------------------ shots
def s1(t, gt):
    step = 0.55
    z = 6.0 + 0.72 * t
    bob = abs(np.sin(t / step * np.pi)) * 0.045
    sy, sp, sr = shake(gt, 1.0, 1)
    cam = (45.6 + np.sin(t / step * np.pi / 2) * 0.03, G + 1.62 - 0.045 + bob, z)
    yaw = 0.06 + sy + 0.05 * np.sin(t * 0.4); pitch = -0.02 + sp; roll = 0.03 + sr
    bx = props()
    # partner: walks ahead, stops at 5s, turns and waves, turns back at 8s
    pz = 13.0 + 0.72 * min(t, 5.0) + 0.72 * max(0, t - 8.5)
    turn = ss(5.0, 5.8, t) * (1 - ss(8.0, 8.6, t))
    pyaw = lerp(0.05, np.pi - 0.45, turn)
    if turn < 0.05: pose = walkpose(t / 0.55 * np.pi)
    else: pose = dict(ll=0, rl=0, la=(0.4, 0.1), ra=(0.2, 0.05))
    wave = ss(5.6, 6.0, t) * (1 - ss(7.6, 8.0, t))
    if wave > 0:
        pose['ra'] = (lerp(0.2, 2.7, wave), 0.25 + 0.35 * np.sin(t * 9) * wave)
        pose['head'] = (0.2 * wave, 0.05, 0)
    bx += S.human((47.6, G, pz), pyaw, 'survivor', pose=pose, seed=10).boxes
    sub = '[무전] 2팀, 북쪽 구역 확인 바람.' if 2.0 <= t < 5.5 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=S.DAWN, post=dict(BASEP, sub=sub))

def screen_k(na, red):
    def fn(cc, lp, axl, sgn, h):
        c = S.screen_fn(cc, lp, axl, sgn, h)
        q = (lp + h) / (2 * h); x, y = q[:, 0], 1 - q[:, 1]
        dx, dy = x - 0.5, y - 0.85
        rr = np.sqrt(dx * dx + (dy * 1.25) ** 2); ang = np.arctan2(-dy, dx)
        old = (abs(np.sin(ang - 0.55)) * rr < 0.012) & (rr < 0.4) & (np.cos(ang - 0.55) > 0)
        c[old] = np.where(((np.floor(y * 60) % 2) == 0)[old, None], np.array([18, 60, 34]) * 0.8, np.array([18, 60, 34]))
        nd = abs(np.sin(ang - na)) * rr
        c[(nd < 0.012) & (rr < 0.4) & (np.cos(ang - na) > 0)] = (255, 240, 220)
        if red: c[(y > 0.06) & (y < 0.12) & (x > 0.72) & (x < 0.92)] = (255, 70, 60)
        else: c[(y > 0.06) & (y < 0.12) & (x > 0.72) & (x < 0.92)] = (40, 20, 18)
        return c
    return fn

def s2(t, gt):
    slow = 1 - ss(0.0, 0.8, t)
    z = 13.2 + 0.72 * 0.8 * (1 - (1 - min(t, .8) / .8) ** 2) * 0.6
    sy, sp, sr = shake(gt, 0.8, 2)
    breathe = np.sin(t * 1.6) * 0.012
    look = ss(0.3, 1.8, t)
    cam = np.array([45.65, G + 1.62 + breathe, z])
    yaw = 0.08 + sy; pitch = lerp(-0.04, -0.62, look) + sp + breathe * 0.5; roll = -0.04 + sr
    B3 = S.basis(yaw, pitch, roll)
    bx = props()
    pose = dict(la=(0.5, 0.1), ra=(1.1, 0.1), ll=-0.15, rl=0.15, head=(-0.3 * ss(4.5, 5.2, t), 0, 0))
    bx += S.human((47.4, G, 17.4), np.pi + 0.3 * ss(4.0, 5.0, t), 'survivor', pose=pose, seed=10).boxes
    rise = ss(0.6, 1.9, t)
    tilt = rx(-0.3)
    dc = np.array([0.0, lerp(-0.42, -0.1, rise), 0.40]) + np.array([np.sin(t * 7) * 0.002, breathe * 0.3, 0])
    jit = np.sin(t * 23) * 0.04 + np.sin(t * 37) * 0.03
    na = lerp(2.75, 0.5, ss(1.8, 7.0, t)) + jit * ss(3, 7, t)
    red = (na < 0.9) and (int(t * 6) % 2 == 0)
    bx.append(S.cam_box(cam, B3, dc, (0.12, 0.16, 0.03), tilt, (88, 96, 66), 0.12, 501, 0, S.device_fn))
    bx.append(S.cam_box(cam, B3, dc + tilt @ np.array([0, 0.04, -0.034]), (0.095, 0.08, 0.004), tilt, (20, 60, 34), 0.0, 502, 1.15, screen_k(na, red)))
    bx.append(S.cam_box(cam, B3, dc + tilt @ np.array([0.08, 0.19, 0]), (0.015, 0.04, 0.015), tilt, (40, 40, 36), 0.1, 503))
    for s in (-1, 1):
        bx.append(S.cam_box(cam, B3, dc + np.array([s * 0.135, -0.06, -0.01]), (0.035, 0.08, 0.05), tilt @ rz(s * 0.2), (40, 38, 34), 0.12, 510 + s))
        bx.append(S.cam_box(cam, B3, dc + np.array([s * 0.19, -0.23, -0.10]), (0.065, 0.065, 0.18), rx(-0.9) @ ry(-s * 0.35), (100, 96, 72), 0.12, 520 + s))
    sub = '[동료] …수치 왜 이래.' if 4.6 <= t < 7.6 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=S.DAWN, post=dict(BASEP, sub=sub))

def s3(t, gt):
    step = 0.6
    walk = 1 - ss(3.4, 4.0, t)
    zc = 38.4 + 1.3 * ss(0, 4.0, t)
    bob = abs(np.sin(t / step * np.pi)) * 0.035 * walk
    sy, sp, sr = shake(gt, 0.9, 3)
    cam = np.array([62.3, G + 1 + 1.6 + bob, zc])
    yaw = 0.04 + sy + 0.05 * np.sin(t * 0.5); pitch = lerp(-0.18, -0.58, ss(1.0, 5.0, t)) + sp; roll = 0.05 + sr
    B3 = S.basis(yaw, pitch, roll)
    bx = props()
    # partner descending
    pz = lerp(40.8, 44.4, ss(0.5, 9.0, t))
    py = G - max(0.0, pz - 40.5) * 0.98
    stop = ss(8.4, 8.8, t)
    pose = walkpose(t / 0.6 * np.pi, 0.45 * (1 - stop)); pose.update(la=(1.4, 0.25), ra=(1.5, -0.1))
    pose['head'] = (-0.2 - 0.6 * ss(8.6, 9.2, t), -0.3 + 0.3 * ss(8.6, 9.2, t), 0)
    pr = S.human((63.9, py, pz), 0.05 + np.pi * 0.85 * ss(8.6, 9.4, t) * 0.0, 'survivor', pose=pose, lean=0.15, seed=10)
    bx += pr.boxes
    gun_dir = np.array([np.sin(t * 0.7) * 0.15, -0.38, 1.0])
    bx += S.rifle((63.75, py + 1.35, pz + 0.5), gun_dir, 410)
    # corpse: twitch at 8.0 and 9.1
    tw = 1.0 if (8.0 <= t < 8.25 or 9.1 <= t < 9.3) else 0.0
    bx += twitch_corpse(tw)
    gl = np.array([63.75, py + 1.35, pz + 0.5]) + gun_dir / np.linalg.norm(gun_dir) * 4.5
    fd = B3[2] * 0.9 - B3[1] * 0.05 + np.array([np.sin(t * 1.3) * 0.08, 0, 0]); fd /= np.linalg.norm(fd)
    env = dict(S.DAWN, amb_y=((G - 6, 0.07), (G + 0.5, 0.78)), flash=(0, 1.1), flash_dir=fd, fogd=(16, 70),
               points=[((63.9, py + 1.2, pz + 1.0), None, 0.9, 5.0), (gl, None, 1.4, 5.0)])
    sub = '[동료] 건드리지 마. 뒤로.' if 8.7 <= t < 11.6 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=env, post=dict(BASEP, sub=sub))

_CORPSE = {}
def twitch_corpse(tw):
    if tw not in _CORPSE:
        from actors import human as H_
        import actors
        rg_pose = dict(head=(0.4, 0, 0.2), la=(0.3 + tw * 0.9, 0.6), ra=(2.2 - tw * 0.6, 0.2), ll=0.1, rl=-0.2 + tw * 0.3)
        # reuse corpse() but with pose override
        orig = actors.human
        def hk(pos, yaw, kind='survivor', pose=None, **kw):
            return orig(pos, yaw, kind, pose=rg_pose, **kw)
        actors.human = hk
        try: _CORPSE[tw] = corpse((62.4, G - 9, 49.4), np.pi * 0.92, seed=77)
        finally: actors.human = orig
    return list(_CORPSE[tw])

SHOTS4 = [4.2, 4.45, 4.7, 5.5, 5.75, 6.3, 6.55, 7.4, 7.65, 8.1]
def s4(t, gt):
    step = 0.55
    walking = 1 - ss(2.9, 3.1, t)
    z = 85.0 + 0.72 * min(t, 3.0)
    bob = abs(np.sin(t / step * np.pi)) * 0.045 * walking
    amp = 1.0 + 3.0 * ss(3.0, 3.3, t)
    sy, sp, sr = shake(gt, amp, 4)
    whip = ss(3.0, 3.35, t)
    away = ss(9.2, 10.0, t)
    kick = sum(np.exp(-(t - s0) * 14) * 0.06 for s0 in SHOTS4 if t >= s0)
    cam = np.array([43.0 - 0.5 * whip, G + 1.55 + bob, z])
    yaw = lerp(-0.08, -0.55, whip) + sy + lerp(0, -2.2, away)
    pitch = -0.03 + sp + kick; roll = lerp(0.02, 0.17, whip) + sr
    B3 = S.basis(yaw, pitch, roll)
    bx = props()
    # partner walking toward alley mouth then grabbed
    grab = ss(3.0, 3.45, t)
    ppos = np.array([lerp(42.0, 40.8, min(t / 3, 1)), G, lerp(87.5, 90.0, min(t / 3, 1))])
    if grab < 0.01:
        pose = walkpose(t / 0.55 * np.pi); pose.update(ra=(1.0, 0.1), la=(1.2, 0.1))
        bx += S.human(ppos, -0.4, 'survivor', pose=pose, seed=10).boxes
        bx += S.rifle(ppos + np.array([-0.3, 1.1, 0.4]), (-0.4, -0.2, 1), 400)
    else:
        strug = np.sin(t * 13) * 0.25 * grab
        pose = dict(la=(2.5 + strug, 0.6), ra=(1.9 - strug, 0.2), head=(0.3, 0.4 + strug * 0.3, 0.2), ll=0.5 + strug, rl=-0.3)
        bx += S.human(ppos, np.pi * 1.25, 'survivor', pose=pose, lean=-0.38 * grab, roll=0.12 * grab, seed=10).boxes
    # infected lunges from alley
    lun = ss(2.9, 3.4, t)
    if t >= 2.6:
        ipos = np.array([lerp(35.0, 39.6, lun), G + 1 - 0.4 * lun, lerp(94.0, 91.6, lun)])
        hit = sum(np.exp(-(t - s0) * 10) for s0 in SHOTS4 if t >= s0)
        pose = dict(la=(1.9 + np.sin(t * 11) * 0.3, -0.2), ra=(1.7 - np.sin(t * 11) * 0.3, 0.2), head=(0.1 + hit * 0.4, 0.3, 0.2 + hit * 0.3),
                    ll=0.8, rl=-0.6, torso=0.2 + hit * 0.25)
        inf = S.human(ipos, np.pi * 1.75, 'infected', pose=pose, lean=0.55 * lun - hit * 0.2, seed=30)
        bx += inf.boxes
        st = ipos + np.array([-0.2, 1.3, -0.4])
        for k, dd in enumerate(((1, 0.1, -0.4), (1.2, -0.3, -0.9), (0.6, 0.6, -1.0), (1.0, -0.6, 0.2))):
            w = np.sin(t * 5 + k * 1.7) * 0.5
            d1 = np.array(dd) * lun + np.array([0, 0.2, 0.5]) * (1 - lun)
            bx += tentacle(st, [d1, (dd[0] + w, dd[1] - 0.5, dd[2] + 0.4 - w)], 9, 0.2 * (0.4 + 0.6 * lun), 0.055, 600 + k * 20)
    # player's rifle (raised after whip)
    up = ss(3.3, 3.8, t) * (1 - away)
    if up > 0.01:
        k = kick * 3
        bx += [S.cam_box(cam, B3, (0.2, lerp(-0.6, -0.22, up) + k * 0.2, 0.55 - k), (0.03, 0.045, 0.32), rx(0.02 + k) @ ry(-0.08), (36, 36, 38), 0.06, 700),
               S.cam_box(cam, B3, (0.17, lerp(-0.57, -0.19, up) + k * 0.2, 1.0 - k), (0.017, 0.017, 0.2), ry(-0.08) @ rx(k), (30, 30, 32), 0.05, 701),
               S.cam_box(cam, B3, (0.26, lerp(-0.7, -0.33, up), 0.42 - k), (0.05, 0.05, 0.08), np.eye(3), (40, 38, 34), 0.1, 702),
               S.cam_box(cam, B3, (0.32, lerp(-0.8, -0.42, up), 0.3 - k), (0.07, 0.07, 0.2), rx(-0.6), (100, 96, 72), 0.12, 703)]
    fl = any(0 <= t - s0 < 1.5 / FPS for s0 in SHOTS4)
    pts = []
    pst = dict(BASEP, exp=0.9)
    if fl:
        muzzle = cam + np.stack(B3, 1) @ np.array([0.16, -0.18, 1.25])
        pts = [(muzzle, None, 1.0, 7.0)]
        pst['flash'] = (840, 470, 0.25)
    env = dict(S.DAWN, points=pts, amb=0.72)
    pst['sub'] = '[동료] 쏴! 쏴!!' if 3.6 <= t < 6.2 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=env, post=pst)

def s5(t, gt):
    step = 0.32
    z = 90.0 + 2.1 * t
    bob = abs(np.sin(t / step * np.pi)) * 0.09
    sy, sp, sr = shake(gt, 2.4, 5)
    back = ss(5.8, 6.8, t) * (1 - ss(9.0, 9.8, t))
    cam = np.array([50.0 + np.sin(t / step * np.pi / 2) * 0.08, G + 1.5 + bob, z])
    yaw = lerp(0.0, np.pi + 0.5, back) + sy + np.sin(t / step * np.pi / 2) * 0.03
    pitch = -0.06 + sp + back * 0.12 - bob * 0.3; roll = sr + np.sin(t / step * np.pi / 2) * 0.05 - back * 0.1
    bx = props()
    # infected partner rises from road (lying until 5.5, up by 8)
    rise = ss(5.6, 8.0, t)
    lean = lerp(-1.45, 0.0, rise)
    pose = dict(la=(0.15 + (1 - rise) * 0.3, 0.1), ra=(0.3, 0.25), head=(0.0, -0.2 + (1 - rise) * 0.5, 0.45 * rise), ll=0.3 * (1 - rise), rl=0.05)
    bx += S.human((47.4, G + 0.15 * (1 - rise), 97.0), 0.12, 'survivor', infected_level=1.0, pose=pose, lean=lean, seed=10).boxes
    for i, (x0, z0, sd) in enumerate(((41.5, 93.0, 31), (44.5, 89.0, 32), (53.0, 86.0, 33))):
        zz = z0 + 1.6 * t
        bx += S.human((x0 + np.sin(t + i) * 0.4, G, zz), 0.1 * np.sin(t + i), 'infected', pose=walkpose(t / 0.35 * np.pi + i, 0.8), lean=0.3, seed=sd).boxes
    tb = tracker((0, 0, 0), 0.0, seed=90)
    Rw = ry(-np.pi / 2) @ rx(-np.pi / 2); pw = np.array([32.0, G + 6.0, 96.0 + 1.9 * t])
    for b in tb: b.c = pw + Rw @ b.c; b.R = Rw @ b.R
    bx += tb
    sub = '[무전] 2팀 응답하라. 2팀!' if 9.8 <= t < 12.8 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(S.DAWN, amb=0.74),
                post=dict(BASEP, sub=sub, exp=0.95, glitch=0.05))


def s6(t, gt):
    fall = ss(0.0, 0.75, t)
    z = 118.0 + 2.1 * min(t, 0.6) + 0.6 * fall
    sy, sp, sr = shake(gt, lerp(2.4, 0.25, fall), 6)
    cam = np.array([lerp(50.0, 51.2, fall), lerp(G + 1.5, G + 0.22, fall ** 1.6), z])
    yaw = lerp(0.0, np.pi + 0.15, ss(0.1, 0.8, t)) + sy
    pitch = lerp(-0.1, 0.1, fall) + sp - 0.5 * np.sin(np.pi * fall)
    roll = lerp(0.0, 1.32, fall) + sr
    if 0.75 <= t < 0.95: pitch += 0.06 * np.sin((t - 0.75) * 60)
    bx = props()
    app = ss(1.5, 7.5, t)
    iz = lerp(112.0, 119.75, app)
    bx += S.human((51.15, G, iz), 0.1, 'infected', pose=walkpose(t / 0.6 * np.pi, 0.5 * (1 - ss(7.3, 7.6, t))), lean=0.1 + 0.25 * ss(7.4, 8.4, t), seed=33).boxes
    bx += S.human((48.5, G, lerp(106, 113.5, app)), -0.1, 'survivor', infected_level=1.0, pose=walkpose(t / 0.7 * np.pi, 0.4), seed=10).boxes
    bx.append(Box((50.2, G + 0.06, 120.2), (0.12, 0.06, 0.16), ry(0.6), (88, 96, 66), 0.1, 800))
    gl = lerp(0.15, 0.9, ss(2.0, 8.4, t))
    pst = dict(BASEP, crack=t > 0.75, glitch=gl, exp=0.8, vig=0.9, bat=1)
    if t >= 8.5:
        pst['black'] = max(0.0, 1 - (t - 8.5) * 4) * 0.4
        pst['glitch'] = 1.0
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(S.DAWN, amb=0.55, tint=(0.82, 0.86, 0.95)), post=pst)

def card(t, fi):
    from PIL import ImageDraw, ImageFont
    from post import font, KR, MONO, MONOB
    rng = np.random.default_rng(fi)
    a = np.full((720, 1280, 3), 4.0) + rng.normal(0, lerp(40, 7, ss(0, 1.4, t)), (720, 1280, 1))
    img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
    lay = Image.new('RGBA', (1280, 720), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    al1 = int(255 * ss(1.5, 2.3, t) * (1 - ss(4.4, 5.0, t)))
    al2 = int(255 * ss(2.6, 3.4, t) * (1 - ss(4.4, 5.0, t)))
    F = font(KR, 24)
    for i, (txt, al) in enumerate((('회수된 영상  ·  CAM-02', al1), ('2031-04-17  05:49:11  기록 종료', al2))):
        w = d.textlength(txt, font=F); d.text(((1280 - w) / 2, 320 + i * 40), txt, font=F, fill=(170, 170, 164, al))
    at = int(255 * ss(5.0, 5.4, t) * (1 - ss(9.2, 9.9, t)))
    if at > 0:
        Ft = font('/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc', 120)
        txt = '잠식'; w = d.textlength(txt, font=Ft); x = (1280 - w) / 2; y = 260
        sh = 6 * (1 - ss(5.0, 6.0, t)) + 2
        d.text((x - sh, y), txt, font=Ft, fill=(120, 14, 20, at)); d.text((x + sh * 0.7, y), txt, font=Ft, fill=(30, 90, 110, at))
        d.text((x, y), txt, font=Ft, fill=(226, 222, 214, at))
        Fe = font(MONOB, 30); txt = 'E N C R O A C H'; w = d.textlength(txt, font=Fe)
        d.text(((1280 - w) / 2, 430), txt, font=Fe, fill=(160, 40, 44, int(at * ss(5.6, 6.2, t))))
    img = Image.alpha_composite(img.convert('RGBA'), lay).convert('RGB')
    a = np.asarray(img).copy()
    if 5.0 <= t < 9.5 and rng.random() < 0.25:
        for _ in range(4):
            y0 = rng.integers(260, 470); h = rng.integers(3, 12)
            a[y0:y0 + h] = np.roll(a[y0:y0 + h], rng.integers(-30, 30), 1)
    return Image.fromarray(a)

FN = dict(s1=s1, s2=s2, s3=s3, s4=s4, s5=s5, s6=s6)

def frame_list():
    out = []
    for (name, dur), st in zip(SHOTS, STARTS[:-1]):
        n = int(round(dur * FPS))
        for i in range(n): out.append((len(out), name, i / FPS, st + i / FPS))
    return out

if __name__ == '__main__':
    part, nparts = int(sys.argv[1]), int(sys.argv[2])
    W = S.get_world()
    fl = frame_list()
    prev = {}
    for fi, name, t, gt in fl:
        if fi % nparts != part: continue
        fp = f'{OUT}/f_{fi:05d}.jpg'
        if os.path.exists(fp): continue
        if name in FN:
            d = FN[name](t, gt)
            d1 = FN[name](t + 1 / FPS, gt + 1 / FPS) if True else None
            dyaw = (d1['yaw'] - d['yaw']); dp = (d1['pitch'] - d['pitch'])
            raw = render(W, d['boxes'], d['cam'], d['yaw'], d['pitch'], d['roll'], 78, SZ, d['env'])
            o = dict(d['post']); o['tc'] = tc(gt); o['date'] = date(gt)
            mb = (dyaw * 600, -dp * 600)
            if abs(mb[0]) + abs(mb[1]) > 2.5: o['mblur'] = mb
            img = post(raw, o, seed=fi)
        elif name == 's0':
            if 's0raw' not in prev:
                d = s1(0.0, 0.0)
                prev['s0raw'] = render(W, d['boxes'], d['cam'], d['yaw'], d['pitch'], d['roll'], 78, SZ, d['env'])
            on = t >= 0.9
            flick = 0.35 if (1.0 < t < 1.15 or 1.6 < t < 1.7) else 1.0
            o = dict(BASEP, exp=lerp(0.25, 0.95, ss(0.8, 3.8, t)), glitch=lerp(1.0, 0.1, ss(0.5, 3.6, t)),
                     black=lerp(0.05, 1.0, ss(0.6, 3.6, t)) * flick, nohud=not on, rec=on)
            o['tc'] = tc(gt); o['date'] = date(gt)
            img = post(prev['s0raw'], o, seed=fi)
        else:
            img = card(t, fi)
        if img is not None: img.save(fp, quality=90)
        print(fi, flush=True)

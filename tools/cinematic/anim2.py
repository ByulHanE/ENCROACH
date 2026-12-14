"""인트로 시네마틱 — 모드 실제 몹(모델·텍스처·애니메이션 수식 그대로) 버전."""
import numpy as np, sys, os
from PIL import Image
from eng import render, Box, rx, ry, rz
import world as Wd
from world import G
import scenes as S
import models as Mo
import animjs as AJ
import anim as A
from anim import ss, lerp, shake, tc, date, FPS, SHOTS, STARTS
from post import post

OUT = '/tmp/cine/anim2'; os.makedirs(OUT, exist_ok=True)
SZ = (640, 360)
BASEP = dict(S.POST)
PARTNER_INF = '/tmp/cine/infected_partner.png'

KINDS = {'human': ('InfectedHumanModel', 'infected_human.png', 'infected_human_eyes.png'),
         'split': ('SplitfaceModel', 'splitface.png', 'splitface_eyes.png'),
         'glut': ('CorpseGluttonModel', 'corpse_glutton.png', 'corpse_glutton_eyes.png'),
         'crawl': ('InfectedCrawlerModel', 'infected_crawler.png', 'infected_crawler_eyes.png')}
_M = {}
def model(cls):
    if cls not in _M: _M[cls] = Mo.load(cls)
    return _M[cls]

def mob(kind, pos, yaw, age_s, la=0.0, ld=0.0, e=None, atk=0.0, root=None, tex=None, hy=0.0, hp=0.0, lift=0.0):
    cls, tx, ey = KINDS[kind]
    fr = AJ.run(cls, [dict(limbAngle=la, limbDistance=ld, age=age_s * 20.0, e=e or {}, attackTime=atk, headYaw=hy, headPitch=hp)])[0]
    return Mo.build(model(cls), tex or tx, pos, yaw, eyes=ey, frame=fr, root=root, lift=lift)

def partner(pos, yaw, t, walk=0.0, aim=1.0, wave=0.0, head=(0, 0, 0), lean=0.0, root=None, gun=True, tex='acr/rifleman_0.png', fall=0.0):
    ph = t * 2 * np.pi / 1.1
    lg = np.sin(ph) * 0.7 * walk
    ra = (lerp(-np.sin(ph) * 0.5 * walk, -1.35, aim), lerp(0, -0.25, aim), 0)
    la = (lerp(np.sin(ph) * 0.5 * walk, -1.45, aim), lerp(0, 0.55, aim), 0)
    if wave > 0:
        ra = (lerp(ra[0], -2.75, wave), 0, lerp(0, 0.35 * np.sin(t * 9), wave))
    pose = Mo.humanoid_pose(head=head, ra=ra, la=la, rl=(lg, 0, 0), ll=(-lg, 0, 0), body=(lean, 0, 0))
    out = Mo.build(Mo.humanoid(), tex, pos, yaw, pose=pose, root=root)
    if gun and wave < 0.5:
        f = np.array([np.sin(yaw), 0, np.cos(yaw)]); r = np.array([-np.cos(yaw), 0, np.sin(yaw)])
        R0 = ry(np.pi + yaw) @ (root if root is not None else np.eye(3))
        base = np.asarray(pos) + R0 @ np.array([0.12, 1.28, -0.45])
        dirv = R0 @ np.array([0, -0.15 * (1 - aim) - 0.05, -1.0])
        out += S.rifle(base, dirv, 400)
    return out

def fall_root(k):  # 뒤로 넘어짐: 발 기준 뒤로 눕기 (k 0→1)
    return rx(k * np.pi / 2)

# ------------------------------------------------------------ shots
def s1(t, gt):
    step = 0.55
    z = 6.0 + 0.72 * t
    bob = abs(np.sin(t / step * np.pi)) * 0.045
    sy, sp, sr = shake(gt, 1.0, 1)
    cam = (45.6 + np.sin(t / step * np.pi / 2) * 0.03, G + 1.62 - 0.045 + bob, z)
    yaw = 0.06 + sy + 0.05 * np.sin(t * 0.4); pitch = -0.02 + sp; roll = 0.03 + sr
    bx = A.props()
    pz = 12.0 + 0.72 * min(t, 5.0) + 0.72 * max(0, t - 8.5)
    turn = ss(5.0, 5.8, t) * (1 - ss(8.0, 8.6, t))
    pyaw = lerp(0.05, np.pi - 0.45, turn)
    walking = 1.0 if (t < 5.0 or t > 8.5) else 0.0
    wave = ss(5.6, 6.0, t) * (1 - ss(7.6, 8.0, t))
    bx += partner((47.6, G, pz), pyaw, t, walk=walking, aim=0.35, wave=wave, head=(0, 0.25 * wave, 0))
    sub = '[무전] 2팀, 북쪽 구역 확인 바람.' if 2.0 <= t < 5.5 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=S.DAWN, post=dict(BASEP, sub=sub))

def s2(t, gt):
    d = A.s2(t, gt)
    # replace placeholder partner with real model: rebuild boxes without old human
    bx = A.props()
    bx += partner((47.4, G, 17.4), np.pi + 0.3 * ss(4.0, 5.0, t), t, walk=0, aim=0.3, head=(0.2 * ss(4.5, 5.2, t), 0, 0))
    # keep device/hand boxes (they were appended last: 3 device + 4 hands)
    bx += d['boxes'][-7:]
    d['boxes'] = bx
    return d

def surf(z):
    if z < 40: return G + 1
    zi = int(np.floor(z))
    if zi <= 43: return G - (zi - 40)
    if zi <= 47: return G - 4
    return G - 4 - (zi - 47)

def s3(t, gt):
    step = 0.6
    walk = 1 - ss(3.4, 4.0, t)
    zc = lerp(38.3, 39.75, ss(0, 4.0, t))
    bob = abs(np.sin(t / step * np.pi)) * 0.035 * walk
    sy, sp, sr = shake(gt, 0.9, 3)
    cam = np.array([62.4, G + 1 + 1.62 + bob, zc])
    yaw = 0.03 + sy + 0.04 * np.sin(t * 0.5); pitch = lerp(-0.25, -0.6, ss(1.0, 5.0, t)) + sp; roll = 0.04 + sr
    B3 = S.basis(yaw, pitch, roll)
    bx = A.props()
    pz = lerp(40.9, 43.5, ss(0.3, 8.0, t))
    py = surf(pz)
    stop = ss(8.0, 8.4, t)
    bx += partner((63.7, py, pz), 0.05 + 0.6 * ss(8.6, 9.3, t), t, walk=0.6 * (1 - stop), aim=1.0, head=(0.35, 0, 0), lean=0.1)
    hurt = 0.0
    for t0 in (8.0, 9.1):
        if t0 <= t < t0 + 0.5: hurt = 10 * (1 - (t - t0) / 0.5)
    bx += mob('crawl', (62.6, G - 4 + 0.15, 46.0), np.pi + 0.25, (t * 0.35 if t > 8 else 0), e=dict(hurtTime=hurt))
    gun_dir = np.array([np.sin(t * 0.7) * 0.12 - 0.05, -0.45, 1.0])
    gl = np.array([63.6, py + 1.35, pz + 0.5]) + gun_dir / np.linalg.norm(gun_dir) * 3.5
    fd = B3[2] * 0.9 - B3[1] * 0.05 + np.array([np.sin(t * 1.3) * 0.08, 0, 0]); fd /= np.linalg.norm(fd)
    env = dict(S.DAWN, amb_y=((G - 6, 0.1), (G + 0.5, 0.78)), flash=(0, 1.6), flash_dir=fd, fogd=(16, 70),
               points=[((63.7, py + 1.2, pz + 1.0), None, 0.9, 5.0), (gl, None, 1.5, 5.0)])
    sub = '[동료] 건드리지 마. 뒤로.' if 8.7 <= t < 11.6 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=env, post=dict(BASEP, sub=sub))

SHOTS4 = A.SHOTS4
def s4(t, gt):
    step = 0.55
    walking = 1 - ss(2.9, 3.1, t)
    z = 85.6 + 0.72 * min(t, 3.0)
    bob = abs(np.sin(t / step * np.pi)) * 0.045 * walking
    amp = 1.0 + 3.0 * ss(3.0, 3.3, t)
    sy, sp, sr = shake(gt, amp, 4)
    whip = ss(3.0, 3.35, t)
    away = ss(9.2, 10.0, t)
    kick = sum(np.exp(-(t - s0) * 14) * 0.06 for s0 in SHOTS4 if t >= s0)
    cam = np.array([43.0 - 0.5 * whip, G + 1.55 + bob, z])
    yaw = lerp(-0.08, -0.55, whip) + sy + lerp(0, -2.2, away)
    pitch = -0.03 + sp + kick - 0.12 * ss(5.0, 7.0, t); roll = lerp(0.02, 0.17, whip) + sr
    B3 = S.basis(yaw, pitch, roll)
    bx = A.props()
    grab = ss(3.0, 3.45, t)
    down = ss(3.3, 4.4, t)
    ppos = np.array([lerp(42.0, 40.8, min(t / 3, 1)), G, lerp(87.5, 90.0, min(t / 3, 1))])
    if grab < 0.01:
        bx += partner(ppos, -0.4, t, walk=1.0, aim=0.6)
    else:
        strug = np.sin(t * 13) * 0.3 * grab
        bx += partner(ppos, np.pi * 1.25, t, walk=0, aim=0.0, head=(-0.3 + strug, strug, 0), gun=False,
                      root=fall_root(down * 0.98) @ rz(strug * 0.15))
        bx += S.rifle(ppos + np.array([0.9, 0.05, -0.6]), (1, -0.02, 0.3), 400)  # dropped rifle
    if t >= 2.6:
        lun = ss(2.9, 3.4, t)
        ipos = np.array([lerp(35.0, 40.2, lun), G + (1 - lun) * 1.0, lerp(94.0, 91.0, lun)])
        hit = sum(np.exp(-(t - s0) * 10) for s0 in SHOTS4 if t >= s0)
        crouch = ss(3.4, 4.4, t)
        ipos = ipos + np.array([0, -0.25 * crouch, 0])
        atk = (t * 2.2) % 1.0 if t > 3.4 else 0.0
        bx += mob('human', ipos, np.pi * 1.75, t, la=t * 14, ld=1.0 * (1 - crouch * 0.8), e=dict(getAggroAnim=1.0, hurtTime=min(10, hit * 10)),
                  atk=atk, root=rx(0.35 * crouch))
    up = ss(3.3, 3.8, t) * (1 - away)
    if up > 0.01:
        k = kick * 3
        bx += [S.cam_box(cam, B3, (0.2, lerp(-0.6, -0.22, up) + k * 0.2, 0.55 - k), (0.03, 0.045, 0.32), rx(0.02 + k) @ ry(-0.08), (36, 36, 38), 0.06, 700),
               S.cam_box(cam, B3, (0.17, lerp(-0.57, -0.19, up) + k * 0.2, 1.0 - k), (0.017, 0.017, 0.2), ry(-0.08) @ rx(k), (30, 30, 32), 0.05, 701),
               S.cam_box(cam, B3, (0.26, lerp(-0.7, -0.33, up), 0.42 - k), (0.05, 0.05, 0.08), np.eye(3), (40, 38, 34), 0.1, 702),
               S.cam_box(cam, B3, (0.32, lerp(-0.8, -0.42, up), 0.3 - k), (0.07, 0.07, 0.2), rx(-0.6), (100, 96, 72), 0.12, 703)]
    fl = any(0 <= t - s0 < 1.5 / FPS for s0 in SHOTS4)
    pts = []; pst = dict(BASEP, exp=0.9)
    if fl:
        muzzle = cam + np.stack(B3, 1) @ np.array([0.16, -0.18, 1.25])
        pts = [(muzzle, None, 1.0, 7.0)]; pst['flash'] = (440, 470, 0.25)
    pst['sub'] = '[동료] 쏴! 쏴!!' if 3.6 <= t < 6.2 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(S.DAWN, points=pts, amb=0.82), post=pst)

def s5(t, gt):
    step = 0.32
    z = 90.0 + 2.1 * t
    bob = abs(np.sin(t / step * np.pi)) * 0.09
    sy, sp, sr = shake(gt, 2.4, 5)
    back = ss(5.8, 6.8, t) * (1 - ss(9.0, 9.8, t))
    cam = np.array([50.0 + np.sin(t / step * np.pi / 2) * 0.08, G + 1.5 + bob, z])
    yaw = lerp(0.0, -np.pi + 0.5, back) + sy + np.sin(t / step * np.pi / 2) * 0.03
    pitch = -0.06 + sp + back * 0.1 - bob * 0.3; roll = sr + np.sin(t / step * np.pi / 2) * 0.05 + back * 0.1
    bx = A.props()
    # 감염된 동료: 쓰러진 자리에서 일어남 (위장복 감염 인간)
    rise = ss(5.4, 8.2, t)
    jerk = 0.12 * np.sin(t * 17) * (rise * (1 - rise)) * 4
    bx += mob('human', (45.2 + 0.4 * rise, G, 93.0 + 1.2 * max(0, t - 8.2)), 0.15, t, la=t * 6 * ss(8.2, 9, t), ld=0.6 * ss(8.2, 9, t),
              root=fall_root((1 - rise) * 0.98) @ rz(jerk), tex=PARTNER_INF, e=dict(getAggroAnim=0.4 * rise))
    # 동료를 물었던 감염 인간 — 일어나 쫓아옴
    cz = 91.5 + max(0.0, t - 1.0) * 1.75
    bx += mob('human', (42.2, G, cz), 0.05, t, la=t * 15, ld=1.0, e=dict(getAggroAnim=0.6))
    # 갈라진 감염체 (근접 강화형) 질주
    bx += mob('split', (49.5, G, 84.0 + 2.05 * t), 0.02, t, la=t * 17, ld=1.0, e=dict(getAggroAnim=1.0 * ss(5, 6, t)))
    # 지키닌키 — 왼쪽 건물 벽을 타고 따라옴 (벽 = x 32 면)
    gpos = np.array([32.0 + 0.0, G + 6.5, 84.0 + 2.2 * t])
    bx += mob('glut', gpos, 0.0, t, la=t * 18, ld=1.0, e=dict(getRun=1.0, isAggressive=1.0, getClimb=1.0),
              root=rz(np.pi / 2))
    sub = '[무전] 2팀 응답하라. 2팀!' if 9.8 <= t < 12.8 else None
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(S.DAWN, amb=0.74),
                post=dict(BASEP, sub=sub, exp=0.95, glitch=0.05))

def s6(t, gt):
    fall = ss(0.0, 0.75, t)
    z = 118.0 + 2.1 * min(t, 0.6) + 0.6 * fall
    sy, sp, sr = shake(gt, lerp(2.4, 0.25, fall), 6)
    cam = np.array([lerp(50.0, 51.2, fall), lerp(G + 1.5, G + 0.22, fall ** 1.6), z])
    yaw = lerp(0.0, np.pi - 0.15, ss(0.1, 0.8, t)) + sy
    pitch = lerp(-0.1, 0.12, fall) + sp - 0.5 * np.sin(np.pi * fall)
    roll = lerp(0.0, -1.32, fall) + sr
    if 0.75 <= t < 0.95: pitch += 0.06 * np.sin((t - 0.75) * 60)
    bx = A.props()
    app = ss(1.5, 7.5, t)
    near = ss(6.2, 7.6, t)
    bx += mob('split', (51.0, G, lerp(111.0, 119.3, app)), 0.08, t, la=t * 7 * (1 - near), ld=0.6 * (1 - ss(7.0, 7.6, t)),
              e=dict(getAggroAnim=near), root=rx(-0.3 * near), hp=-30 * near)
    bx += mob('human', (48.3, G, lerp(104.0, 113.0, app)), -0.12, t, la=t * 6, ld=0.55, tex=PARTNER_INF, e=dict(getAggroAnim=0.5))
    bx += mob('human', (54.0, G, lerp(100.0, 110.0, app)), -0.3, t + 3, la=t * 6 + 2, ld=0.55)
    bx.append(Box((50.2, G + 0.06, 120.2), (0.12, 0.06, 0.16), ry(0.6), (88, 96, 66), 0.1, 800))
    gl = lerp(0.15, 0.9, ss(2.0, 8.4, t))
    pst = dict(BASEP, crack=t > 0.75, glitch=gl, exp=0.8, vig=0.9, bat=1)
    if t >= 8.5:
        pst['black'] = max(0.0, 1 - (t - 8.5) * 4) * 0.4; pst['glitch'] = 1.0
    return dict(cam=cam, yaw=yaw, pitch=pitch, roll=roll, boxes=bx, env=dict(S.DAWN, amb=0.55, tint=(0.82, 0.86, 0.95)), post=pst)

FN = dict(s1=s1, s2=s2, s3=s3, s4=s4, s5=s5, s6=s6)

def render_frame(W, fi, name, t, gt, prev):
    if name in FN:
        d = FN[name](t, gt)
        d1 = FN[name](t + 1 / FPS, gt + 1 / FPS) if name != 's0' else d
        dyaw = (d1['yaw'] - d['yaw']); dp = (d1['pitch'] - d['pitch'])
        raw = render(W, d['boxes'], d['cam'], d['yaw'], d['pitch'], d['roll'], 78, SZ, d['env'])
        o = dict(d['post']); o['tc'] = tc(gt); o['date'] = date(gt)
        mb = (dyaw * 600, -dp * 600)
        if abs(mb[0]) + abs(mb[1]) > 2.5: o['mblur'] = mb
        return post(raw, o, seed=fi), raw
    elif name == 's0':
        if 's0raw' not in prev:
            d = s1(0.0, 0.0)
            prev['s0raw'] = render(W, d['boxes'], d['cam'], d['yaw'], d['pitch'], d['roll'], 78, SZ, d['env'])
        on = t >= 0.9
        flick = 0.35 if (1.0 < t < 1.15 or 1.6 < t < 1.7) else 1.0
        o = dict(BASEP, exp=lerp(0.25, 0.95, ss(0.8, 3.8, t)), glitch=lerp(1.0, 0.1, ss(0.5, 3.6, t)),
                 black=lerp(0.05, 1.0, ss(0.6, 3.6, t)) * flick, nohud=not on, rec=on)
        o['tc'] = tc(gt); o['date'] = date(gt)
        return post(prev['s0raw'], o, seed=fi), None
    else:
        return A.card(t, fi), None

if __name__ == '__main__':
    part, nparts = int(sys.argv[1]), int(sys.argv[2])
    only = sys.argv[3].split(',') if len(sys.argv) > 3 else None
    W = S.get_world()
    prev = {}
    for fi, name, t, gt in A.frame_list():
        if fi % nparts != part: continue
        if only and name not in only: continue
        fp = f'{OUT}/f_{fi:05d}.jpg'
        if os.path.exists(fp): continue
        img, _ = render_frame(W, fi, name, t, gt, prev)
        img.save(fp, quality=90)
        print(fi, flush=True)

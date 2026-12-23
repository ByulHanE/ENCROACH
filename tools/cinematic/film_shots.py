from film import *

# ------------------------------------------------------------------ 타임라인 (초)
TL = [('A1', 0, 4), ('A2', 4, 14), ('A3', 14, 21), ('A4', 21, 25),
      ('B1', 25, 28.5), ('SX', 28.5, 29), ('B2', 29, 32.5), ('SX', 32.5, 33), ('B3', 33, 36.5), ('SX', 36.5, 37),
      ('B4', 37, 40.5), ('SX', 40.5, 41), ('B5', 41, 44.5), ('SX', 44.5, 45), ('B6', 45, 50),
      ('C1', 50, 65), ('C2', 65, 75), ('C3', 75, 87), ('C4', 87, 105), ('C5', 105, 115), ('C6', 115, 132),
      ('C7', 132, 150), ('C8', 150, 165), ('C9', 165, 180), ('C10', 180, 188), ('D', 188, 203)]
TOTAL = 203.0

def surf(z):
    if z < 40: return G + 1
    zi = int(np.floor(z))
    if zi <= 43: return G - (zi - 40)
    if zi <= 47: return G - 4
    if zi <= 51: return G - 4 - (zi - 47)
    return G - 9

def cam_spec(sc, cam, yaw, pitch, roll=0.0, fov=78, env=None, post_kind='body', **po):
    return dict(sc=sc, cam=np.asarray(cam, float), yaw=yaw, pitch=pitch, roll=roll, fov=fov, env=env or S.DAWN, kind=post_kind, po=po)

# ================================================================== A: 뉴스
def A1(t, gt):
    """뉴스 오프닝 스팅 (2D)."""
    img = Image.new('RGB', (1280, 720), (8, 16, 40)); d = ImageDraw.Draw(img, 'RGBA')
    for i in range(14):
        y = (i * 61 + t * 260 * (1 + i % 3)) % 900 - 90
        d.polygon([(0, y), (1280, y - 220), (1280, y - 200), (0, y + 20)], fill=(30, 70, 150, 60))
    cx, cy = 640, 330; R = 210
    for k in range(9):
        a = t * 0.9 + k * np.pi / 9; w = abs(np.cos(a)) * R
        d.ellipse((cx - w, cy - R, cx + w, cy + R), outline=(80, 140, 230, 90), width=2)
    for k in range(-3, 4):
        h = R * np.cos(k * 0.4); yy = cy + R * np.sin(k * 0.4)
        d.ellipse((cx - h, yy - 6, cx + h, yy + 6), outline=(80, 140, 230, 70), width=2)
    k1 = ss(0.4, 1.3, t)
    x = lerp(-700, 0, k1)
    d.rectangle((x + 250, 290, x + 1030, 380), fill=(200, 20, 30, 245))
    d.text((x + 290, 300), 'BREAKING NEWS', font=font(SANS, 62), fill=(255, 255, 255))
    k2 = ss(1.2, 2.0, t)
    d.rectangle((lerp(1030, 770, k2), 400, 1030, 456), fill=(18, 40, 90, int(250 * k2)))
    d.text((lerp(1100, 800, k2), 404), 'WNC', font=font(SANS, 42), fill=(255, 255, 255, int(255 * k2)))
    d.text((lerp(1210, 916, k2), 410), '24', font=font(SANS, 36), fill=(255, 196, 40, int(255 * k2)))
    if t > 3.3:
        img = Image.blend(img, Image.new('RGB', img.size, (255, 255, 255)), ss(3.3, 4.0, t) * 0.9)
    return img

CROWD_A = None
def crowd_a():
    global CROWD_A
    if CROWD_A is None:
        rng = np.random.default_rng(4); CROWD_A = []
        kinds = ['InfectedHuman'] * 16 + ['Splitface'] * 3 + ['Headless'] * 2 + ['BilePorter'] + ['HeadCrawler'] * 2
        for i, k in enumerate(kinds):
            p0 = (rng.uniform(42, 58), G, rng.uniform(56, 120)); ang = rng.uniform(0, 6.28)
            p1 = (p0[0] + np.cos(ang) * 4, G, p0[2] + np.sin(ang) * 6)
            CROWD_A.append(Agent(k, p0, p1, rng.uniform(-3, 2), rng.uniform(0.5, 1.4), seed=i))
    return CROWD_A

def A2(t, gt):
    sc = Scene(); sc.boxes += props()
    for a in crowd_a(): a.put(sc, t)
    cam = L3((50.5, G + 28, 30), (50.5, G + 23, 50), t / 10)
    yaw = lerp(0.12, -0.04, t / 10); pitch = lerp(-0.66, -0.56, t / 10)
    for i, (x, z) in enumerate(((36, 104), (64, 128), (40, 150))):
        for k in range(6):
            sc.sprites.append(('smoke', (x + k * 0.6, G + 14 + k * 5 + t * 0.6, z + k * 0.4), 9 + k * 3, 0.75, (52, 50, 48), i * 7 + k))
    return cam_spec(sc, cam, yaw, pitch, 0.02, 55, dict(S.DAWN, amb=0.85, fogd=(30, 120)), 'news', k=ss(0.6, 1.4, t))

def A3(t, gt):
    sc = Scene(); sc.boxes += props()
    for a in crowd_a(): a.put(sc, t + 10)
    ang = lerp(-0.9, -0.3, t / 7)
    c = np.array([50.0, G, 88.0])
    cam = c + np.array([np.sin(ang) * 30, 18, np.cos(ang) * 30 * -1])
    cam = np.array([c[0] + np.sin(ang) * 26, G + 18, c[2] - np.cos(ang) * 26])
    yaw = yaw_to(cam, c); pitch = pitch_to(cam, c + np.array([0, 2, 0]))
    sc.mob('Screamer', (53.5, G + 1.45, 58.0), np.pi, age=t, e=dict(getAggroAnim=1.0))
    return cam_spec(sc, cam, yaw, pitch, -0.03, 50, dict(S.DAWN, amb=0.85, fogd=(30, 120)), 'news',
                    head="ARCHE PHARMACEUTICALS: 'NO COMMENT'", loc='LIVE  ·  NORTH END  ·  SECTOR 7', clock='05:34 AM', k=1.0)

def A4(t, gt):
    d = A3(t + 7, gt); d['po']['interf'] = ss(0.0, 3.6, t); return d

# ================================================================== B: 몽타주
def B1(t, gt):
    sc = Scene(); sc.boxes += props()
    hall = [Agent('InfectedCrawler', (58.5, G - 9, 66), (61.0, G - 9, 57), -1, 0.5, 1), Agent('InfectedCrawler', (65.5, G - 9, 62), (64, G - 9, 56), 0, 0.4, 2),
            Agent('InfectedHuman', (60, G - 9, 67), (62.5, G - 9, 58), -2, 0.8, 3), Agent('InfectedHuman', (67.5, G - 9, 60), (63, G - 9, 54), -1, 0.7, 4),
            Agent('HeadCrawler', (57.5, G - 9, 58), (60, G - 9, 55), 0, 1.1, 5)]
    for a in hall: a.put(sc, t)
    cam = (68.6, G - 4.6, 67.6); tgt = (60.5, G - 9, 55)
    env = dict(S.DAWN, amb=0.55, amb_y=None, fogd=(12, 60), points=[((62.5, G - 4.2, 60), None, 1.6, 9.0), ((62.5, G - 4.2, 54), None, 1.2, 7.0)])
    env.pop('amb_y')
    return cam_spec(sc, cam, yaw_to(cam, tgt), pitch_to(cam, tgt), 0, 74, env, 'cctv', label='CAM 14  N.END STATION  PLATFORM B', date='04-17-2031  05:36:21')

def B2(t, gt):
    sc = Scene(); sc.boxes += props()
    y = G + 2 + t * 2.4
    sc.mob('CorpseGlutton', (32.0, y, 96.0), 0.0, age=t, la=t * 18, ld=1, e=dict(getRun=1.0, isAggressive=1.0, getClimb=1.0), root=rx(-np.pi / 2) @ rz(0))
    cam = np.array([37.5, G + 2.5, 93.0]); tgt = np.array([32.0, y + 0.5, 96.0])
    sy, sp, sr = shake(gt, 2.2, 11)
    return cam_spec(sc, cam, yaw_to(cam, tgt) + sy, pitch_to(cam, tgt) + sp, sr, 70, S.DAWN, 'phone')

def B3(t, gt):
    sc = Scene(); sc.boxes += props()
    rng = np.random.default_rng(8)
    for i in range(18):
        k = ['InfectedHuman', 'InfectedHuman', 'Splitface', 'InfectedHuman', 'HeadCrawler'][i % 5]
        p0 = (rng.uniform(42, 57), G, rng.uniform(88, 112)); p1 = (p0[0] + rng.uniform(-3, 3), G, 60)
        Agent(k, p0, p1, -1.0, rng.uniform(3.0, 5.0), seed=i).put(sc, t)
    cam = (61.0, G + 9.5, 66.0)
    return cam_spec(sc, cam, -0.55 + np.pi * 0 + 0.0 + (np.pi if False else 0) + 0.0 + 0 * t + np.pi * 0, -0.42, 0, 70, dict(S.DAWN, amb=0.9), 'cctv',
                    label='CAM 07  HANOVER ST / CROSS ST', date='04-17-2031  05:39:52')

def B4(t, gt):
    sc = Scene(); sc.boxes += props()
    ry_ = S.roof_y(S.get_world(), 75, 130)
    sc.mob('Screamer', (73.0, ry_, 130.0), -np.pi / 2, age=t, e=dict(getAggroAnim=1.0))
    rng = np.random.default_rng(3)
    for i in range(9):
        a = t * (1.2 + i * 0.1) + i
        p = (73 + np.cos(a) * (3 + i * 0.4), ry_ + 3 + np.sin(a * 1.7) * 1.5 + i * 0.3, 130 + np.sin(a) * (3 + i * 0.4))
        sc.mob('InfectedBat', p, a + np.pi / 2, age=t + i, la=t * 20, ld=1)
    cam = np.array([60.0 + t * 0.6, ry_ + 9, 118.0]); tgt = np.array([73.0, ry_ + 1.5, 130.0])
    return cam_spec(sc, cam, yaw_to(cam, tgt), pitch_to(cam, tgt), 0.0, 60, dict(S.DAWN, amb=0.9), 'drone', alt=int(ry_ + 9 - G))

def B5(t, gt):
    sc = Scene(); sc.boxes += props()
    Agent('Headless', (45, G, 121), (55, G, 118), -0.5, 1.6, 1).put(sc, t)
    Agent('BilePorter', (57, G, 124), (47, G, 121), -0.2, 1.4, 2).put(sc, t)
    Agent('InfectedHuman', (43, G, 127), (52, G, 120), 0.5, 2.0, 3).put(sc, t)
    z = 112 + t * 1.2
    cam = np.array([51.5, G + 1.2, z])
    return cam_spec(sc, cam, 0.02, -0.02, 0, 100, dict(S.DAWN, amb=0.8), 'dash', kmh=int(lerp(18, 4, t / 3.5)))

def B6(t, gt):
    if t < 0.4:
        return static_frame(int(gt * 24), 1.0)
    if t < 2.3:   # 내부 기록 표시 (뉴스와 별개인 회수 영상)
        img = Image.new('RGB', (1280, 720), (4, 4, 5)); d = ImageDraw.Draw(img, 'RGBA')
        al = int(255 * ss(0.5, 0.8, t) * (1 - ss(2.0, 2.3, t)))
        def tc(y, txt, f, col):
            w = d.textlength(txt, font=f); d.text((640 - w / 2, y), txt, font=f, fill=col + (al,))
        tc(270, 'ARCHE PHARMACEUTICALS  —  INTERNAL ARCHIVE', font(MONOB, 28), (200, 204, 200))
        d.rectangle((520, 322, 760, 360), outline=(200, 40, 40, al), width=3)
        tc(326, 'CLASSIFIED', font(MONOB, 26), (220, 50, 50))
        tc(388, 'RECOVERED HELMET CAMERA FOOTAGE', font(MONO, 22), (180, 184, 180))
        tc(420, 'TEAM 2  /  CAM-02', font(MONO, 22), (180, 184, 180))
        return glitch_img(img, 0.15 if int(t * 10) % 7 == 0 else 0, int(gt * 24))
    t = (t - 2.3) * (4.4 / 2.7) + 0.6
    img = Image.new('RGB', (1280, 720), (6, 8, 8)); d = ImageDraw.Draw(img, 'RGBA')
    k = ss(0.6, 1.2, t)
    d.rectangle((0, 0, 1280, 720), fill=(240, 244, 242, int(255 * k)))
    arke_logo(d, 640, 250, 70)
    F = font(MONOB, 26); Fs = font(MONO, 20)
    def tc(y, txt, f, col):
        w = d.textlength(txt, font=f); d.text((640 - w / 2, y), txt, font=f, fill=col)
    if t > 1.4: tc(400, 'ARCHE CONTAINMENT RESPONSE', F, (30, 60, 60))
    if t > 1.8: tc(436, 'HELMET CAMERA SYSTEM  v2.3  —  UNIT TEAM 2 / CAM-02', Fs, (60, 80, 80))
    p = ss(2.0, 4.0, t)
    d.rectangle((440, 490, 840, 506), outline=(40, 176, 166), width=2); d.rectangle((442, 492, 442 + int(396 * p), 504), fill=(40, 176, 166))
    tc(520, 'LINK ESTABLISHED' if p >= 1 else f'SYNCING BIOMETRICS  {int(p * 100)}%', Fs, (40, 140, 130))
    if t > 4.5: img = Image.blend(img, Image.new('RGB', img.size, (0, 0, 0)), ss(4.5, 5.0, t))
    return img

# ================================================================== C: 바디캠
SQ = dict(A=dict(skin=1, dgun='hk416d'), B=dict(skin=2, dgun='mk18'), C=dict(skin=3, dgun='scar_l'))

def walk_cam(t, z0, z1, T, x, step=0.55, amp=1.0, seed=1, gt=0.0):
    k = min(1.0, t / T) if T > 0 else 1.0
    z = lerp(z0, z1, k); moving = t < T
    bob = abs(np.sin(t / step * np.pi)) * 0.045 * (1 if moving else 0)
    sy, sp, sr = shake(gt, amp, seed)
    return np.array([x + np.sin(t / step * np.pi / 2) * 0.03 * moving, G + 1.62 - 0.045 + bob, z]), (sy, sp, sr)

def C1(t, gt):
    sc = Scene(); sc.boxes += props()
    cam, (sy, sp, sr) = walk_cam(t, 34.0, 44.0, 12.0, 47.0, gt=gt)
    mv = 1 - ss(11.5, 12.2, t); ls = t * 7.5
    zA = lerp(39.5, 49.5, min(t, 12) / 12); zB = zA - 1.8; zC = zA + 2.5
    sc.soldier((49.8, G, zA), 0.05 + 0.15 * np.sin(t * 0.6), 'lowready', dict(ls=ls, la=0.5 * mv, age=t * 20, hy=25 * np.sin(t * 0.5)), **SQ['A'], gun_pitch=-0.7, gun_yaw=0.45)
    sc.soldier((44.6, G, zB), -0.12, 'lowready', dict(ls=ls + 1.5, la=0.5 * mv, age=t * 20, hy=-30 * ss(4, 6, t)), **SQ['B'], gun_pitch=-0.7, gun_yaw=0.45)
    halt = ss(11.6, 12.0, t) * (1 - ss(14.2, 14.8, t))
    sc.soldier((52.4, G, zC), 0.2, 'lowready', dict(ls=ls + 3, la=0.5 * mv, age=t * 20, add={6: -150 * halt, 8: 10 * halt, 23: -40 * halt}),
               **SQ['C'], gun_pitch=-0.7, gun_yaw=0.45)
    yaw = 0.04 + sy + 0.06 * np.sin(t * 0.35); pitch = -0.03 + sp
    B3 = S.basis(yaw, pitch, sr); my_gun(sc, cam, B3, t, up=0.55, sway=np.sin(t * 2))
    sub = None
    if 5.5 <= t < 8.5: sub = '[리더] 2팀, 전진. 간격 유지.'
    if 12.0 <= t < 14.5: sub = '[C] 정지.'
    return cam_spec(sc, cam, yaw, pitch, sr, post_kind='body', info=ss(0.4, 4.0, t) * (1 - ss(9.5, 10.5, t)), sub=sub)

def C2(t, gt):
    sc = Scene(); sc.boxes += props()
    cam, (sy, sp, sr) = walk_cam(t, 44.0, 44.0, 0, 47.0, gt=gt)
    sy *= 0.6; sp *= 0.6
    look = ss(0.3, 1.6, t) * (1 - ss(6.5, 7.6, t))
    right = ss(7.2, 8.4, t)
    yaw = 0.04 + sy + right * -0.75; pitch = lerp(-0.03, -0.62, look) + sp + right * 0.12
    B3 = S.basis(yaw, pitch, sr)
    sc.soldier((49.8, G, 49.5), 0.05 - 0.9 * ss(6.0, 7.2, t), 'lowready', dict(age=t * 20, hy=10, add={6: -70 * ss(6.6, 7.2, t) * (1 - ss(9.3, 9.9, t)), 23: -30 * ss(6.6, 7.2, t)}), **SQ['A'], gun_pitch=-0.7, gun_yaw=0.45)
    sc.soldier((44.6, G, 47.7), -0.12, 'lowready', dict(age=t * 20 + 9, hy=-25), **SQ['B'], gun_pitch=-0.7, gun_yaw=0.45)
    sc.soldier((52.4, G, 52.0), 0.2, 'lowready', dict(age=t * 20 + 5, hy=20), **SQ['C'], gun_pitch=-0.7, gun_yaw=0.45)
    if look > 0.05:
        na = lerp(2.75, 0.45, ss(1.4, 6.0, t)) + (np.sin(t * 23) * 0.04 + np.sin(t * 37) * 0.03) * ss(3, 6, t)
        gauge_view(sc, cam, B3, t, na)
    else:
        my_gun(sc, cam, B3, t, up=0.55)
    sub = None
    if 3.5 <= t < 6.2: sub = '[리더] 수치 봐. 이 구역 전부 오염됐어.'
    if 8.2 <= t < 10: sub = '[리더] 벽에 균사. 둥지가 가까워.'
    return cam_spec(sc, cam, yaw, pitch, sr, sub=sub)

def C3(t, gt):
    sc = Scene(); sc.boxes += props()
    cam, (sy, sp, sr) = walk_cam(t, 44.0, 44.0, 0, 47.0, gt=gt)
    scr = np.array([49.0, G + 1.48, 62.0])
    k = ss(1.0, 2.2, t)
    yaw = lerp(-0.71, yaw_to(cam, scr), k) + sy * (1 + 2 * ss(2.8, 3.2, t)); pitch = lerp(0.09, pitch_to(cam, scr + np.array([0, 1.2, 0])), k) + sp
    B3 = S.basis(yaw, pitch, sr)
    sc.boxes += A_car(49.0, 62.0, 0.3, (120, 118, 110), 260)
    die = 6.3
    sc.mob('Screamer', scr if t < die else scr + np.array([0.0, -1.4 * ss(die, die + 0.5, t), 0.6 * ss(die, die + 0.5, t)]), np.pi + 0.3, age=t,
           e=dict(getAggroAnim=ss(2.6, 3.0, t), hurtTime=10 if t > die - 0.4 else 0), root=death_root(t, die, 0.5))
    aimC = ss(3.4, 4.2, t)
    hc = sc.soldier((52.4, G, 52.0), lerp(0.2, yaw_to((52.4, G, 52), scr), aimC), 'aim' if aimC > 0.5 else 'lowready', dict(age=t * 20 + 5, hp=-6),
                    **SQ['C'], gun_pitch=pitch_to((52.4, G + 1.4, 52), scr + np.array([0, 1, 0])))
    sc.soldier((49.8, G, 49.5), lerp(-0.85, 0.1, ss(2.8, 3.6, t)), 'aim' if t > 3.4 else 'lowready', dict(age=t * 20, hp=-4), **SQ['A'], gun_pitch=0.0)
    sc.soldier((44.6, G, 47.7), lerp(-0.12, 0.2, ss(3, 4, t)), 'aim' if t > 3.6 else 'lowready', dict(age=t * 20 + 9), **SQ['B'], gun_pitch=0.0)
    for s0 in (5.4, 5.55, 5.7, 5.95, 6.1):
        if 0 <= t - s0 < 1.5 / FPS and 'right_arm/lower' in hc:
            d = scr - hc['right_arm/lower']; d /= np.linalg.norm(d); muzzle(sc, hc['right_arm/lower'] + d * 0.75, t, int(s0 * 10))
    my_gun(sc, cam, B3, t, up=lerp(0.55, 0.9, ss(3, 3.6, t)), aim=ss(3, 3.6, t) * 0.6)
    sub = None
    if 3.2 <= t < 5.4: sub = '[B] 스크리머! 차 위!'
    if 6.8 <= t < 8.6: sub = '[C] 처리.'
    if 9.6 <= t < 12: sub = '[리더] …늦었어. 다 듣고 온다. 접촉 대비!'
    return cam_spec(sc, cam, yaw, pitch, sr, sub=sub)

CROWD_C4 = None
def crowd_c4():
    global CROWD_C4
    if CROWD_C4 is None:
        rng = np.random.default_rng(21); CROWD_C4 = []
        for i in range(20):
            k = ['InfectedHuman', 'InfectedHuman', 'InfectedHuman', 'Splitface', 'HeadCrawler'][i % 5]
            p0 = (rng.uniform(42, 58), G, rng.uniform(78, 112)); p1 = (rng.uniform(44, 54), G, rng.uniform(51, 56))
            sp = rng.uniform(3.6, 5.2) if k != 'HeadCrawler' else 6.0
            t0 = rng.uniform(-1, 4)
            arrive = t0 + np.linalg.norm(np.array(p1) - np.array(p0)) / sp
            die = arrive - rng.uniform(0.3, 2.5) if i % 4 != 0 else None
            CROWD_C4.append(Agent(k, p0, p1, t0, sp, seed=i, die=die, side=1 if i % 2 else -1))
        for i in range(5):                    # 상가에서 튀어나옴
            p0 = (67.5, G + 1, 52 + i * 1.6); p1 = (55 - i, G, 54 + i)
            CROWD_C4.append(Agent('InfectedHuman', p0, p1, 4.0 + i * 0.4, 4.2, seed=40 + i, die=7.0 + i * 0.7, side=-1))
    return CROWD_C4

FRAG = np.array([50.0, G, 67.0])
def C4(t, gt):
    sc = Scene(); sc.boxes += props(); sc.boxes += A_car(49.0, 62.0, 0.3, (120, 118, 110), 260)
    sc.mob('Screamer', (49.6, G, 62.9), np.pi + 0.3, age=0, e=dict(hurtTime=0), root=rz(np.pi / 2))
    cr = crowd_c4()
    for a in cr:
        a.put(sc, t)
        if a.die is None and t > 10.0 and np.linalg.norm(L3(a.p0, a.p1, 1) - FRAG) < 99 and a.seed % 4 == 0 and a.kind != 'Splitface':
            pass
    ex = explosion(sc, FRAG, t, 10.0, 7)
    cam, (sy, sp, sr) = walk_cam(t, 44.0, 44.0, 0, 47.0, amp=1.4 + 4 * ex, gt=gt)
    scan = 0.05 + 0.18 * np.sin(t * 0.7) - 0.25 * ss(12, 13, t) * (1 - ss(15, 16, t))
    kick = 0.0
    fire = [s for s in np.arange(1.2, 17.5, 0.11) if not (7.5 < s < 8.6 or 12.6 < s < 14.6) and (int(s * 3) % 3 != 2)]
    for s0 in fire:
        if t >= s0: kick += np.exp(-(t - s0) * 22) * 0.03
    yaw = scan + sy; pitch = -0.02 + sp + kick
    B3 = S.basis(yaw, pitch, sr)
    mz = my_gun(sc, cam, B3, t, up=1.0, kick=kick * 10, aim=0.75)
    if any(0 <= t - s0 < 1.5 / FPS for s0 in fire): muzzle(sc, mz, t, int(t * 40), 0.8, light=False)
    # 분대
    for nm, pos, yw0, base_age in (('A', (49.8, G, 49.5), 0.1, 0), ('B', (44.6, G, 47.7), 0.2, 9), ('C', (52.4, G, 52.0), -0.15, 5)):
        st = 'aim'; kw = dict(age=t * 20 + base_age, hp=-5)
        gp = -0.06
        if nm == 'B' and 7.4 <= t < 9.4:
            st = 'lowready'; kw = dict(age=t * 20, act='THROW_FRAG', at=(t - 7.4) * 20)
        if nm == 'A' and 12.6 <= t < 14.6:
            st = 'lowready'; kw = dict(age=t * 20, hy=-20)
        h = sc.soldier(pos, yw0 + 0.12 * np.sin(t * 0.9 + base_age), st, kw, **SQ[nm], gun_pitch=gp, gun=None if (nm == 'B' and 7.4 <= t < 9.4) else SQ[nm]['dgun'])
        if st == 'aim' and 'right_arm/lower' in h:
            ph = (t * 7 + base_age) % 1.0
            if ph < 0.18 and t > 1.5:
                f = np.array([np.sin(yw0), 0, np.cos(yw0)]); muzzle(sc, h['right_arm/lower'] + f * 0.8 + np.array([0, 0.05, 0]), t, int(t * 30) + base_age, 0.7)
    # 수류탄 날아감
    if 8.6 <= t < 10.0:
        k = (t - 8.6) / 1.4
        P = L3((44.8, G + 1.6, 48.2), FRAG, k) + np.array([0, np.sin(np.pi * k) * 3.5, 0])
        sc.boxes += GE.item_boxes(GE.LR + 'geo_models/throwable/m67_grenade_geo.json', GE.LR + 'textures/throwable/m67_uv.png',
                                  'grenade', P, acr2.look((0, 0.2, 1)) @ rx(t * 9), 1.0)
    sub = None
    if 0.3 <= t < 2.4: sub = '[리더] 접촉! 정면!'
    if 7.6 <= t < 9.6: sub = '[B] 수류탄!'
    if 12.6 <= t < 14.6: sub = '[리더] 재장전!'
    if 15.5 <= t < 17.8: sub = '[C] 오른쪽 상가에서 더 나온다!'
    return cam_spec(sc, cam, yaw, pitch, sr, sub=sub, flash=ex * 0.6)

def C5(t, gt):
    sc = Scene(); sc.boxes += props(); sc.boxes += A_car(49.0, 62.0, 0.3, (120, 118, 110), 260)
    for a in crowd_c4():
        if a.die is None: a.put(sc, t + 18)
    smoke_cloud(sc, FRAG, t + 8, 0, 9, (70, 66, 62))
    # 지키닌키: 벽(32, G+6, 52) → B 덮침
    jump = ss(1.8, 2.6, t)
    gp = L3((32.6, G + 6.0, 52.0), (44.2, G + 0.2, 48.6), jump) + np.array([0, np.sin(np.pi * jump) * 2.2, 0])
    groot = (rz(np.pi / 2) if jump < 0.3 else rx(0.5 * (1 - jump)))
    sc.mob('CorpseGlutton', gp, yaw_to((32, 0, 52), (44.2, 0, 48.6)) if jump > 0 else 0.0, age=t, la=t * 16, ld=1 if jump < 1 else 0.2,
           e=dict(getRun=1.0 if jump < 1 else 0.0, isAggressive=1.0, getClimb=1.0 if jump < 0.3 else 0.0), atk=(t * 2.5) % 1 if jump >= 1 else 0, root=groot)
    downB = ss(2.5, 3.2, t)
    if downB > 0:
        sc.soldier((44.6, G, 47.7), 0.9, 'lowready', dict(age=t * 20, act='DOWNED', at=(t - 2.5) * 20 + 10), **SQ['B'], gun=None)
    else:
        sc.soldier((44.6, G, 47.7), 0.2, 'aim', dict(age=t * 20 + 9), **SQ['B'], gun_pitch=0.0)
    sc.soldier((49.8, G, 49.5), lerp(0.1, -1.1, ss(2.6, 3.2, t)), 'aim', dict(age=t * 20), **SQ['A'], gun_pitch=-0.15)
    sc.soldier((52.4, G, 52.0), -0.15, 'aim', dict(age=t * 20 + 5), **SQ['C'], gun_pitch=-0.05)
    # 갈라진 감염체 돌진 → 나를 침
    hit = 7.3
    spos = L3((60.0, G, 60.0), (47.3, G, 45.1), ss(5.2, hit, t))
    sc.mob('Splitface', spos, yaw_to((60, 0, 60), (47, 0, 44)), age=t, la=t * 18, ld=1 if t < hit else 0.3, e=dict(getAggroAnim=1.0), atk=ss(hit - 0.3, hit, t))
    fall = ss(hit, hit + 0.7, t)
    cam, (sy, sp, sr) = walk_cam(t, 44.0, 44.0, 0, 47.0, amp=1.4 + 3 * ss(1.9, 2.2, t) * (1 - ss(4, 5, t)) + 2.5 * fall, gt=gt)
    cam = cam + np.array([0.2 * fall, -1.35 * fall ** 1.5, 0.3 * fall])
    yaw = lerp(0.05, -0.62, ss(1.9, 2.3, t)) + lerp(0, 1.45, ss(6.6, 7.0, t)) + sy
    yaw = yaw + 0.9 * fall
    pitch = -0.02 + sp + 0.8 * fall; roll = sr + 1.1 * fall
    B3 = S.basis(yaw, pitch, roll)
    if fall < 0.5:
        kick = sum(np.exp(-(t - s0) * 22) * 0.03 for s0 in np.arange(2.4, 5.0, 0.1) if t >= s0)
        mz = my_gun(sc, cam, B3, t, up=1.0, kick=kick * 10, aim=0.7)
        if 2.4 <= t < 5.0 and int(t * 10) % 2 == 0: muzzle(sc, mz, t, int(t * 40), 0.8, light=False)
    sub = None
    if 2.6 <= t < 4.4: sub = '[B] 으아악! 떼어내!'
    if 8.3 <= t < 10: sub = '[리더] 맨 다운! 베인스!'
    return cam_spec(sc, cam, yaw, pitch, roll, sub=sub, red=ss(hit, hit + 0.2, t) * (1 - ss(hit + 0.6, hit + 2.5, t)) + 0.35 * fall, blur=fall * 0.8)

COVER = (48.5, 39.0)
def C6(t, gt):
    sc = Scene(); sc.boxes += props(); sc.boxes += A_car(49.0, 62.0, 0.3, (120, 118, 110), 260); sc.boxes += A_car(COVER[0], COVER[1], 1.45, (40, 44, 52), 280)
    smoke_cloud(sc, FRAG, t + 18, 0, 9, (70, 66, 62))
    for a in crowd_c4():
        if a.die is None: a.put(sc, t + 28)
    # 쓰러진 B 위의 지키닌키
    sc.mob('CorpseGlutton', (44.4, G + 0.2, 48.4), -1.2, age=t, e=dict(isAggressive=1.0), atk=(t * 2.5) % 1)
    sc.soldier((44.6, G, 47.7), 0.9, 'lowready', dict(age=t * 20, act='DOWNED', at=60), **SQ['B'], gun=None)
    sdie = 1.6
    sc.mob('Splitface', (47.6, G, 45.6), np.pi + 0.4, age=t, e=dict(getAggroAnim=1.0, hurtTime=10 if t < sdie + 0.3 else 0), root=death_root(t, sdie, 0.7, -1))
    # 끌기: 3.0 ~ 13.0 에 (47.2, 46.8) → (48.3, 37.0)
    dk = ss(3.0, 13.0, t)
    me = L3((47.4, G, 46.4), (48.3, G, 36.6), dk)
    A_pos = me + np.array([0, 0, -0.95])
    if t < 3.0:
        A_pos = L3((49.8, G, 49.5), (47.6, G, 45.5), ss(0.8, 2.8, t))
        hA = sc.soldier(A_pos, np.pi + 0.3 if t < 2.0 else 0.0, 'aim' if t < 1.8 else 'lowready', dict(age=t * 20, ls=t * 8, la=0.6 * ss(1.8, 2.2, t)), **SQ['A'], gun_pitch=-0.3)
        if t < 1.8 and int(t * 12) % 2 == 0 and 'right_arm/lower' in hA: muzzle(sc, hA['right_arm/lower'] + np.array([-0.3, -0.1, -0.6]), t, int(t * 30))
    else:
        sc.soldier(A_pos, 0.0, 'lowready', dict(age=t * 20, act='DRAG', at=(t - 3) * 20), **SQ['A'], gun=None)
    # C 엄호 사격 (뒤로 물러나며)
    cpos = L3((52.4, G, 52.0), (51.0, G, 41.0), ss(2.0, 12.0, t))
    hc = sc.soldier(cpos, 0.0, 'aim', dict(age=t * 20 + 5, ls=t * 6, la=0.3), **SQ['C'], gun_pitch=-0.02)
    if int(t * 8) % 3 == 0 and 'right_arm/lower' in hc: muzzle(sc, hc['right_arm/lower'] + np.array([0, 0.05, 0.8]), t, int(t * 30) + 3, 0.7)
    # 몰려오는 무리
    for i in range(7):
        Agent('InfectedHuman', (44 + i * 2, G, 80 + i * 3), (44 + i * 2, G, 47), 1 + i * 0.8, 2.6, seed=60 + i, die=8 + i * 1.1, side=(-1) ** i).put(sc, t)
    cam = me + np.array([0, 0.28, 0.05])
    sy, sp, sr = shake(gt, 0.6 + 1.5 * (3 < t < 13), 7)
    drag = ss(3.0, 3.8, t) * (1 - ss(13.0, 14.0, t))
    yaw = lerp(0.0, np.pi, drag) + sy + 0.08 * np.sin(t * 1.3); pitch = lerp(lerp(0.75, 0.22, ss(2.0, 3.5, t)), 0.55, drag) + sp
    roll = lerp(-1.0, -0.2, ss(0, 2.5, t)) + sr
    sub = None
    if 3.2 <= t < 5.6: sub = '[리더] 잡았다! 버텨, 끌고 간다!'
    if 6.5 <= t < 8.8: sub = '[C] 엄호한다! 이동해!'
    if 13.5 <= t < 16: sub = '[리더] 메딕 위치! 차 뒤로!'
    beat = abs(np.sin(t * np.pi * 1.7)) ** 8
    return cam_spec(sc, cam, yaw, pitch, roll, sub=sub, red=0.45 + 0.25 * beat, blur=0.5 - 0.2 * ss(4, 12, t), dark=0.25)

def C7(t, gt):
    sc = Scene(); sc.boxes += props(); sc.boxes += A_car(49.0, 62.0, 0.3, (120, 118, 110), 260); sc.boxes += A_car(COVER[0], COVER[1], 1.45, (40, 44, 52), 280)
    me = np.array([48.3, G, 36.6])
    # 연막 (C 가 2.0 에 던짐 → 3.4 부터)
    smoke_cloud(sc, np.array([48.0, G, 47.5]), t, 3.4, 31, (205, 206, 208))
    for i in range(6):
        Agent('InfectedHuman', (43 + i * 2.5, G, 64 + i), (44 + i * 2.2, G, 46), -2 + i * 0.6, 1.4, seed=70 + i).put(sc, t)
    sc.soldier((50.6, G, 38.0), lerp(0.0, -0.4, ss(1.6, 2.0, t)), 'lowready' if 1.6 < t < 3.4 else 'aim',
               dict(age=t * 20 + 5, act='THROW_SMOKE' if 1.6 < t < 3.4 else None, at=(t - 1.6) * 20), **SQ['C'],
               gun=None if 1.6 < t < 3.4 else SQ['C']['dgun'], gun_pitch=0.0)
    # 메딕(A): 무릎 꿇고 수혈 → 의약품
    act = 'TRANSFUSE' if t < 9.5 else ('MED_CAR' if t < 14.5 else 'GETUP')
    at = (t * 20) if t < 9.5 else ((t - 9.5) * 20 if t < 14.5 else (t - 14.5) * 20)
    hA = sc.soldier((47.1, G, 36.9), -1.35 + np.pi, 'lowready', dict(age=t * 20, act=act, at=at), **SQ['A'], gun=None)
    if 'left_arm/lower' in hA and t < 9.5:
        sc.boxes += GE.item_boxes(GE.LR + 'geo_models/consumable/blood_pack_geo.json', GE.LR + 'textures/consumable/blood_pack_uv.png',
                                  'blood_pack', hA['left_arm/lower'] + np.array([0, 0.15, 0]), acr2.look((1, 0.1, 0.2)), 1.0)
    # 나: 누워서 위를 봄 → 일어남
    up = ss(14.8, 17.2, t)
    cam = me + np.array([0.1 * up, lerp(0.3, 1.62, up), 0.1])
    sy, sp, sr = shake(gt, 0.5 + up, 8)
    yaw = lerp(-1.2, 0.15, up) + 0.5 * ss(1.6, 2.4, t) * (1 - ss(3.6, 4.6, t)) + sy
    pitch = lerp(0.42, 0.0, up) + sp
    roll = lerp(-0.35, 0.0, up) + sr
    sub = None
    if 0.5 <= t < 2.0: sub = '[리더] 메딕! 출혈이 심해!'
    if 2.0 <= t < 3.8: sub = '[C] 연막!'
    if 5.0 <= t < 7.5: sub = '[리더] 수혈 시작. 눈 떠, 베인스!'
    if 11.0 <= t < 13.5: sub = '[리더] 다리는 부목으로 고정했다.'
    if 15.0 <= t < 17.5: sub = '[리더] 일어나. 지하로 빠진다!'
    B3 = S.basis(yaw, pitch, roll)
    if up > 0.6: my_gun(sc, cam, B3, t, up=ss(16.0, 17.5, t))
    return cam_spec(sc, cam, yaw, pitch, roll, sub=sub, red=0.3 * (1 - ss(5, 14, t)), blur=0.35 * (1 - ss(4, 13, t)), dark=0.15 * (1 - up),
                    med=ss(6.0, 6.4, t) * (1 - ss(13.6, 14.0, t)), medk=ss(6.4, 13.2, t))

def stairs_y(z): return surf(z)

def C8(t, gt):
    sc = Scene(); sc.boxes += props(); sc.boxes += A_car(49.0, 62.0, 0.3, (120, 118, 110), 260); sc.boxes += A_car(COVER[0], COVER[1], 1.45, (40, 44, 52), 280)
    pass
    # 경로: 엄폐 차량 → 지하철 입구(62.5, 39.2) → 계단 아래(62.5, 50.5) → 홀 53
    path = [(48.6, 36.6), (55.0, 37.0), (62.4, 38.6), (62.4, 40.2), (62.4, 47.8), (62.4, 51.2), (62.4, 53.5)]
    times = [0, 2.6, 5.6, 6.4, 10.2, 12.0, 14.0]
    def pos_at(tt):
        if tt <= times[0]: return np.array(path[0])
        for i in range(len(times) - 1):
            if tt <= times[i + 1]:
                k = (tt - times[i]) / (times[i + 1] - times[i]); return L3(path[i], path[i + 1], k)
        return np.array(path[-1])
    xz = pos_at(t)
    y = surf(xz[1]) if xz[0] > 60.5 else G + 1
    run = 1.0 if t < 5.6 else 0.6
    step = 0.32 if t < 5.6 else 0.45
    bob = abs(np.sin(t / step * np.pi)) * 0.08 * run * (t < 14)
    cam = np.array([xz[0], y + 1.55 + bob, xz[1]])
    sy, sp, sr = shake(gt, 2.2 * run, 9)
    back = ss(2.6, 3.4, t) * (1 - ss(5.0, 5.8, t))
    pa, pb = pos_at(max(0, t - 0.3)), pos_at(t + 0.3)
    fwd = math.atan2(pb[0] - pa[0], pb[1] - pa[1]) if t < 13.5 else 0.0
    tgtB = math.atan2(44.6 - xz[0], 47.9 - xz[1])
    dif = (tgtB - fwd + np.pi) % (2 * np.pi) - np.pi
    yaw = fwd + dif * back + sy
    pitch = -0.08 + sp + back * 0.08 - (0.35 if 6.4 <= t < 12 else 0)
    roll = sr + np.sin(t / step * np.pi / 2) * 0.05 * run
    # 감염된 B 가 일어남 (위장복 감염 인간)
    rise = ss(2.4, 4.6, t)
    sc.mob('InfectedHuman', (44.6, G, 47.9), 0.4, age=t, root=rx(np.pi / 2 * 0.98 * (1 - rise)) @ rz(0.1 * np.sin(t * 17) * rise * (1 - rise) * 4),
           tex=PARTNER_INF, e=dict(getAggroAnim=0.6 * rise))
    sc.mob('CorpseGlutton', (32.0, G + 6.0, 46.0 - t * 0.8), np.pi, age=t, la=t * 18, ld=1, e=dict(getRun=1.0, isAggressive=1.0, getClimb=1.0), root=rz(np.pi / 2))
    for i in range(9):
        k = ['InfectedHuman', 'InfectedHuman', 'Headless', 'BilePorter', 'TentacleBinder', 'InfectedHuman', 'Splitface', 'InfectedHuman', 'HeadCrawler'][i]
        Agent(k, (42 + i * 1.6, G, 62 + (i % 3) * 3), (50 + (i % 3), G, 39), 0.5 + i * 0.25, 2.2 + (i % 3) * 0.4, seed=80 + i).put(sc, t)
    # 동료: A, C 앞서 달림 (빠른 달리기)
    for nm, d0 in (('A', 1.2), ('C', 2.2)):
        p = pos_at(t + d0); py = surf(p[1]) if p[0] > 60.5 else G + 1
        nx = pos_at(t + d0 + 0.2); yw = yaw_to((p[0], 0, p[1]), (nx[0], 0, nx[1])) if t + d0 < 13.8 else 0.0
        sc.soldier((p[0] + (0.6 if nm == 'C' else -0.5), py, p[1]), yw, 'lowready', dict(ls=t * 12, la=0.9 * (t + d0 < 13.8), age=t * 20), **SQ[nm], gun_pitch=-0.7, gun_yaw=0.45)
    B3 = S.basis(yaw, pitch, roll)
    my_gun(sc, cam, B3, t, up=0.5, sway=np.sin(t * 6))
    env = dict(S.DAWN, amb_y=((G - 6, 0.1), (G + 0.5, 0.78)), flash=(0, 1.3) if t > 6 else None, fogd=(16, 70))
    if env['flash'] is None: env.pop('flash')
    else: env['flash_dir'] = B3[2]
    sub = None
    if 3.0 <= t < 5.4: sub = '[C] 베인스… B가 일어났어. 감염됐어!'
    if 6.0 <= t < 8.4: sub = '[리더] 보지 마! 계속 뛰어!'
    if 11.0 <= t < 13.5: sub = '[리더] 승강장으로! 뒤 막아!'
    return cam_spec(sc, cam, yaw, pitch, roll, env=env, sub=sub, breath=1)

HALL_ENV = None
def hall_env(B3, extra=()):
    e = dict(S.DAWN, amb_y=((G - 6, 0.12), (G + 0.5, 0.7)), flash=(0, 1.4), flash_dir=B3[2], fogd=(14, 60),
             points=[((62.5, G - 4.2, 60), None, 0.8, 9.0)] + list(extra))
    return e

def C9(t, gt):
    sc = Scene(); sc.boxes += props()
    me = np.array([62.6, G - 9, 55.0])
    # 계단으로 내려오는 감염체
    for i in range(10):
        k = ['InfectedHuman', 'InfectedHuman', 'Splitface', 'InfectedHuman', 'HeadCrawler'][i % 5]
        z0 = 41.0 - i * 0.8
        die = 2.5 + i * 0.75 if i not in (7, 9) else None
        a = Agent(k, (61.6 + (i % 3) * 0.9, surf(z0), z0), (61.6 + (i % 3) * 0.9, G - 9, 52.5), 0.4 + i * 0.5, 2.4, seed=90 + i, die=die)
        tt = t
        dist = max(0, (min(tt, a.die or 99) - a.t0) * a.speed); dist = min(dist, a.len)
        p = L3(a.p0, a.p1, dist / a.len)
        p[1] = surf(p[2]) if p[2] < 52 else G - 9
        sc.mob(k, p, np.pi * 0 + 0.0, age=t + i, la=dist * 2.4, ld=0.9 if dist < a.len else 0.1, e=dict(getAggroAnim=1.0, hurtTime=10 if (a.die and t > a.die - 0.3) else 0),
               root=death_root(t, a.die, side=(-1) ** i) if a.die else None)
    # 분대 사격 (계단 쪽 = -z)
    for nm, pos in (('A', (61.4, G - 9, 54.0)), ('C', (64.0, G - 9, 54.4))):
        st = 'aim'; kw = dict(age=t * 20, hp=12)
        if nm == 'C' and 2.6 <= t < 4.2: st = 'lowready'; kw = dict(age=t * 20, act='THROW_FLASH', at=(t - 2.6) * 20)
        h = sc.soldier(pos, np.pi, st, kw, **SQ[nm], gun_pitch=0.25, gun=None if st != 'aim' else SQ[nm]['dgun'])
        if st == 'aim' and int(t * 9 + (3 if nm == 'C' else 0)) % 3 == 0 and 'right_arm/lower' in h and t < 9:
            muzzle(sc, h['right_arm/lower'] + np.array([0, 0.25, -0.75]), t, int(t * 30), 0.7)
    flashk = ss(4.4, 4.5, t) * (1 - ss(5.0, 7.0, t))
    # 촉수 포박체가 천장에서, 살덩이 융합체가 홀 끝에서
    tb = ss(7.0, 7.8, t)
    sc.mob('TentacleBinder', (63.8, lerp(G - 3.5, G - 9, tb), 53.6), np.pi * 0.5, age=t, e=dict(getAggroAnim=1.0), atk=(t * 1.5) % 1 if t > 7.8 else 0)
    fa = ss(8.8, 12.4, t)
    sc.mob('FleshAmalgam', L3((62.5, G - 9, 67.5), (62.6, G - 9, 56.8), fa), np.pi, age=t, la=t * 8, ld=0.8 if fa < 1 else 0.2, e=dict(getAggroAnim=1.0), scale=1.5)
    turn = ss(9.4, 10.0, t)
    hit = 12.4; fall = ss(hit, hit + 0.8, t)
    sy, sp, sr = shake(gt, 1.3 + 3 * flashk + 2 * ss(8.8, 9.2, t) + 3 * fall, 10)
    cam = me + np.array([0, 1.6 - 1.38 * fall ** 1.4, -0.4 * fall])
    yaw = np.pi + turn * np.pi + sy + fall * 0.7
    pitch = 0.22 * (1 - turn) + sp + 0.1 * turn - 0.0 + fall * 0.7
    roll = sr - 1.2 * fall
    B3 = S.basis(yaw, pitch, roll)
    if fall < 0.5:
        kick = sum(np.exp(-(t - s0) * 22) * 0.03 for s0 in np.arange(0.5, 12.2, 0.12) if t >= s0 and not (4.4 < s0 < 6.2))
        mz = my_gun(sc, cam, B3, t, up=1.0, kick=kick * 10, aim=0.7)
        if int(t * 10) % 2 == 0 and not (4.4 < t < 6.2) and t < 12.2: muzzle(sc, mz, t, int(t * 40), 0.8, light=False)
    sub = None
    if 0.4 <= t < 2.4: sub = '[리더] 계단 막아! 발사!'
    if 2.6 <= t < 4.2: sub = '[C] 섬광탄!'
    if 7.6 <= t < 9.4: sub = '[C] 천장! 위에 있어—'
    if 10.0 <= t < 12.2: sub = '[리더] 뒤쪽! 뒤에서 온다!!'
    return cam_spec(sc, cam, yaw, pitch, roll, env=hall_env(B3), sub=sub, white=flashk, ring=ss(4.5, 5.0, t) * (1 - ss(8, 10, t)),
                    red=ss(hit, hit + 0.2, t) * 0.8, blur=fall * 0.6)

def C10(t, gt):
    sc = Scene(); sc.boxes += props()
    me = np.array([62.6, G - 9, 54.6])
    cam = me + np.array([0, 0.22, 0])
    app = ss(1.0, 5.6, t)
    sc.mob('InfectedHuman', L3((62.8, G - 9, 48.0 + 2), (62.7, G - 9, 52.9), app), 0.0, age=t, la=t * 5, ld=0.5 * (1 - ss(5.2, 5.8, t)),
           tex=PARTNER_INF, e=dict(getAggroAnim=ss(5.0, 6.0, t)), root=rx(-0.35 * ss(5.4, 6.6, t)), hp=-35 * ss(5.4, 6.6, t))
    sc.mob('FleshAmalgam', (62.6, G - 9, 57.4), np.pi, age=t, e=dict(getAggroAnim=1.0), scale=1.5)
    sc.mob('InfectedCrawler', (60.4, G - 9 + 0.1, 53.8), 1.2, age=t, la=t * 3, ld=0.3)
    sy, sp, sr = shake(gt, 0.25, 12)
    yaw = 0.0 + sy; pitch = 0.12 + sp; roll = -1.32 + sr
    B3 = S.basis(yaw, pitch, roll)
    flick = 0.5 + 0.5 * (np.sin(t * 37) > -0.6)
    env = hall_env(B3); env['flash'] = (0, 1.4 * flick)
    gl = lerp(0.15, 1.0, ss(2.0, 7.0, t))
    return cam_spec(sc, cam, yaw, pitch, roll, env=env, crack=True, glitch=gl, red=0.25, lost=ss(6.5, 7.0, t))

def D(t, gt):
    rng = np.random.default_rng(int(gt * 24))
    a = np.full((720, 1280, 3), 4.0) + rng.normal(0, lerp(40, 7, ss(0, 1.6, t)), (720, 1280, 1))
    img = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
    lay = Image.new('RGBA', (1280, 720), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    al1 = int(255 * ss(1.8, 2.8, t) * (1 - ss(6.4, 7.2, t))); al2 = int(255 * ss(3.0, 4.0, t) * (1 - ss(6.4, 7.2, t)))
    F = font(KR, 24)
    for i, (txt, al) in enumerate((('회수된 영상  ·  CAM-02', al1), ('2031-04-17  05:51:44  기록 종료', al2))):
        w = d.textlength(txt, font=F); d.text(((1280 - w) / 2, 320 + i * 40), txt, font=F, fill=(170, 170, 164, al))
    at = int(255 * ss(7.6, 8.2, t) * (1 - ss(13.8, 14.8, t)))
    if at > 0:
        Ft = font(BLACKKR, 120); txt = '잠식'; w = d.textlength(txt, font=Ft); x = (1280 - w) / 2; y = 260
        sh = 6 * (1 - ss(7.6, 8.8, t)) + 2
        d.text((x - sh, y), txt, font=Ft, fill=(120, 14, 20, at)); d.text((x + sh * 0.7, y), txt, font=Ft, fill=(30, 90, 110, at))
        d.text((x, y), txt, font=Ft, fill=(226, 222, 214, at))
        Fe = font(MONOB, 30); txt = 'E N C R O A C H'; w = d.textlength(txt, font=Fe)
        d.text(((1280 - w) / 2, 430), txt, font=Fe, fill=(160, 40, 44, int(at * ss(8.3, 9.0, t))))
    img = Image.alpha_composite(img.convert('RGBA'), lay).convert('RGB')
    if 7.6 <= t < 14 and rng.random() < 0.25: img = glitch_img(img, 0.25, int(gt * 24))
    return img

FN = {k: globals()[k] for k in ('A1', 'A2', 'A3', 'A4', 'B1', 'B2', 'B3', 'B4', 'B5', 'B6', 'C1', 'C2', 'C3', 'C4', 'C5', 'C6', 'C7', 'C8', 'C9', 'C10', 'D')}

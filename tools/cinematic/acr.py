"""ACR(아르케 제약 용병) 대원 — 모드의 PMC 관절 모델 + PmcPose 자세 계산(키프레임 표 그대로) + 장비 + 총(오리지널 디자인)."""
import re, numpy as np
import models as Mo
from eng import Box, rx, ry, rz

SRCN = '/home/claude/encroach/src/main/java/com/example/encroach/client/npc/'
D2R = np.pi / 180

# ---------------- 모델: createLayer(팔꿈치·무릎) + 바닐라 머리·모자·몸통
_MODEL = None
def model():
    global _MODEL
    if _MODEL: return _MODEL
    m = Mo.load(SRCN + 'PmcRenderer.java', 'createLayer')
    P = Mo.Part
    def cube(u, v, box, infl=0.0):
        return dict(u=u, v=v, min=np.array(box[:3], float), size=np.array(box[3:], float), infl=np.full(3, infl), mirror=False)
    m['parts']['head'] = P('head', None, [cube(0, 0, (-4, -8, -4, 8, 8, 8))], (0, 0, 0), (0, 0, 0))
    m['parts']['hat'] = P('hat', None, [cube(32, 0, (-4, -8, -4, 8, 8, 8), 0.5)], (0, 0, 0), (0, 0, 0))
    m['parts']['body'] = P('body', None, [cube(16, 16, (-4, 0, -2, 8, 12, 4))], (0, 0, 0), (0, 0, 0))
    _MODEL = m
    return m

# ---------------- 키프레임 표
_KEYS = None
def keys():
    global _KEYS
    if _KEYS: return _KEYS
    src = open(SRCN + 'PmcAnimTable.java', encoding='utf-8').read()
    src += open('/home/claude/encroach/src/main/resources/assets/encroach/npc/pmc_anim_keys.txt', encoding='utf-8').read()   # 12/12: 키프레임은 리소스 글
    LEN = [int(x) for x in re.search(r'LEN = \{([^}]*)\}', src).group(1).split(',')]
    LOOP = [x.strip() == 'true' for x in re.search(r'LOOP = \{([^}]*)\}', src).group(1).split(',')]
    SNAP = [x.strip() == 'true' for x in re.search(r'SNAP = \{([^}]*)\}', src).group(1).split(',')]
    names = re.findall(r'/\* ([A-Z_0-9]+) \*/', src)
    acts = {}
    body = src[src.index('KEYS = {'):]
    for i, nm in enumerate(names):
        a = body.index('/* ' + nm + ' */')
        b = body.index('/* ' + names[i + 1] + ' */') if i + 1 < len(names) else len(body)
        rows = re.findall(r'\{([-0-9.eF, ]+)\}', body[a:b])
        rows = [[float(x.strip().rstrip('F')) for x in r.split(',')] for r in rows]
        acts[nm] = dict(rows=rows, L=LEN[i + 1], loop=LOOP[i + 1], snap=SNAP[i + 1])
    _KEYS = acts
    return acts

def base(state, ls, la, age, hy, hp):
    b = np.zeros(27)
    rl = np.degrees(np.cos(ls * 0.6662) * 1.4 * la)
    bob = np.sin(age * 0.067) * 2.5
    b[0] = hp; b[1] = hy; b[12] = rl; b[15] = -rl
    b[25] = la * 50 * max(0, np.sin(ls * 0.6662)); b[26] = la * 50 * max(0, -np.sin(ls * 0.6662))
    if state == 'aim':
        b[4] = hy * 0.3; b[1] = hy * 0.7
        b[6] = -62 + hp; b[7] = -14 + hy * 0.7; b[23] = 32
        b[9] = -78 + hp; b[10] = 38 + hy * 0.7; b[24] = 18
    elif state == 'lowready':
        b[4] = hy * 0.35; b[1] = hy * 0.65
        b[6] = -22 + rl * 0.1; b[7] = -14; b[8] = 6 + bob; b[23] = 28
        b[9] = -34 - rl * 0.1; b[10] = 34; b[11] = -bob; b[24] = 34
    elif state == 'panic':
        b[3] = 16; b[0] = -6; b[1] = 40 * np.sin(age * 0.11)
        b[6] = -rl * 1.3 - 20; b[8] = 18 + bob * 3; b[23] = 70
        b[9] = rl * 1.3 - 20; b[11] = -18 - bob * 3; b[24] = 70
    else:
        b[6] = -rl * 0.7; b[8] = 3 + bob; b[9] = rl * 0.7; b[11] = -3 - bob; b[23] = 12; b[24] = 12
    return b

def smooth(x): return x * x * (3 - 2 * x)

def sample(act, t, bse):
    A = keys()[act]; rows, L, loop = A['rows'], A['L'], A['loop']
    raw = max(0, t); tt = t % L if loop else t
    tt = max(0, min(L, tt))
    i = 0
    while i + 1 < len(rows) and rows[i + 1][0] <= tt: i += 1
    a, b = rows[i], rows[min(i + 1, len(rows) - 1)]
    f = 0 if b[0] == a[0] else smooth((tt - a[0]) / (b[0] - a[0]))
    w = 1.0
    if raw < 4 and not A['snap']: w = smooth(raw / 4)
    if not loop and L - tt < 4: w = min(w, smooth(max(0, L - tt) / 4))
    out = np.zeros(27)
    for k in range(27):
        bv = bse[k]
        va = bv if a[k + 1] >= 1e8 else a[k + 1]
        vb = bv if b[k + 1] >= 1e8 else b[k + 1]
        v = va + (vb - va) * f
        out[k] = bv + (v - bv) * w
    return out

def channels(state='lowready', ls=0.0, la=0.0, age=0.0, hy=0.0, hp=0.0, act=None, at=0.0, add=None):
    b = base(state, ls, la, age, hy, hp)
    if act: b = sample(act, at, b)
    if add:
        for k, v in add.items(): b[k] += v
    return b

def place(x, y, z, px, py, pz):
    ox, oy, oz = x, y - 12, z
    c, s = np.cos(px), np.sin(px); oy, oz = oy * c - oz * s, oy * s + oz * c
    c, s = np.cos(py), np.sin(py); ox, oz = ox * c + oz * s, -ox * s + oz * c
    c, s = np.cos(pz), np.sin(pz); ox, oy = ox * c - oy * s, ox * s + oy * c
    return [ox, oy + 12, oz]

def frame(ch):
    r = ch * D2R
    tp, ty, tr = r[3], r[4], r[5]
    F = {}
    def put(k, pos, rot): F[k] = list(pos) + list(rot) + [1, 1, 1, 1]
    put('body', place(0, 0, 0, tp, ty, tr), (tp, ty, tr))
    hp_ = place(0, 0, 0, tp, ty, tr)
    put('head', hp_, (r[0] + tp, r[1] + ty, r[2] + tr)); put('hat', hp_, (r[0] + tp, r[1] + ty, r[2] + tr))
    put('right_arm', place(-5, 2, 0, tp, ty, tr), (r[6] + tp, r[7] + ty, r[8] + tr))
    put('left_arm', place(5, 2, 0, tp, ty, tr), (r[9] + tp, r[10] + ty, r[11] + tr))
    put('right_leg', (-1.9, 12, 0), (r[12], r[13], r[14]))
    put('left_leg', (1.9, 12, 0), (r[15], r[16], r[17]))
    put('right_arm/lower', (0, 4, 0), (-r[23], 0, 0)); put('left_arm/lower', (0, 4, 0), (-r[24], 0, 0))
    put('right_leg/lower', (0, 6, 0), (r[25], 0, 0)); put('left_leg/lower', (0, 6, 0), (r[26], 0, 0))
    return F

def root_of(ch):
    pitch, roll, dy, dz, yaw = ch[18:23]
    R = ry(-yaw * D2R) @ rx(-pitch * D2R) @ rz(-roll * D2R)
    return R, np.array([0, dy / 16.0, -dz / 16.0])

# ---------------- ACR 장비 (아르케 제약 용병: 검정·짙은 회색 + 청록 아르케 표식)
TEAL = (40, 176, 166); BLK = (30, 31, 33); CHAR = (46, 48, 50); PLATE = (58, 60, 56); POUCH = (70, 72, 64); WHITE = (226, 230, 228)

def hexdecal(c, t, axl, sgn, em):
    # 흰 바탕 + 청록 육각 + Λ (모든 면 공통, 큰 면만 의미)
    u = np.where(axl == 0, t[:, 2], t[:, 0]); v = np.where(axl == 1, t[:, 2], t[:, 1])
    c = c.copy(); c[:] = WHITE
    du, dv = u - 0.5, v - 0.5
    hexm = (np.abs(dv) < 0.36) & (np.abs(du) * 0.87 + np.abs(dv) * 0.5 < 0.36)
    c[hexm] = TEAL
    lam = hexm & (np.abs(np.abs(du) * 1.6 - (dv + 0.25) * 0.9) < 0.09) & (dv > -0.25)
    c[lam] = WHITE
    return c, em

def tealtape(c, t, axl, sgn, em):
    c = c.copy(); m = (t[:, 1] > 0.35) & (t[:, 1] < 0.65); c[m] = TEAL; return c, em

def C(box, col, var=0.12, decal=None, emit=0.0):
    return dict(min=np.array(box[:3], float), size=np.array(box[3:], float), infl=np.zeros(3), mirror=False,
                solid=col, var=var, decal=decal, emit=emit, u=0, v=0)

def gear(kind='rifleman', mask=True, pack=True):
    g = {
        'head': [C((-4.6, -8.9, -4.6, 9.2, 4.4, 9.2), CHAR, 0.08),                 # 헬멧
                 C((-4.7, -6.2, -4.7, 9.4, 0.6, 9.4), BLK, 0.05),                  # 헬멧 테
                 C((-1.1, -8.4, -5.3, 2.2, 1.8, 0.9), BLK, 0.05),                  # 야간투시경 마운트
                 C((-4.9, -7.6, -2.0, 0.4, 1.4, 4.0), BLK), C((4.5, -7.6, -2.0, 0.4, 1.4, 4.0), BLK),   # 레일
                 C((-0.8, -9.15, 1.2, 1.6, 0.3, 1.2), TEAL, 0.05),     # 식별 표식
                 C((-4.7, -7.0, 3.0, 9.4, 1.5, 1.8), (40, 42, 44))],             # 뒤 배터리 팩
        'body': [C((-4.4, 0.6, -3.0, 8.8, 8.6, 1.3), PLATE, 0.1),                  # 앞판
                 C((-4.4, 0.6, 1.8, 8.8, 8.6, 1.2), PLATE, 0.1),                   # 뒤판
                 C((-4.5, 4.0, -2.9, 9.0, 3.4, 5.8), (52, 54, 50), 0.08),          # 허리 커머번드
                 C((-3.7, 5.2, -4.1, 2.2, 3.4, 1.2), POUCH), C((-1.1, 5.2, -4.1, 2.2, 3.4, 1.2), POUCH),
                 C((1.5, 5.2, -4.1, 2.2, 3.4, 1.2), POUCH),                        # 탄창 주머니
                 C((-3.6, 1.4, -3.4, 2.4, 2.4, 0.5), (36, 38, 40)),                # 무전기
                 C((1.2, 1.4, -3.15, 2.4, 2.4, 0.2), WHITE, 0.0, hexdecal),        # 아르케 가슴 표식
                 C((-4.6, 0.0, -2.4, 1.6, 1.4, 4.8), PLATE), C((3.0, 0.0, -2.4, 1.6, 1.4, 4.8), PLATE)],   # 어깨끈
        'right_arm': [C((-3.35, -0.6, -1.7, 0.3, 2.8, 3.4), WHITE, 0.0, hexdecal)],   # 어깨 아르케 패치
        'left_arm': [C((-1.35, 1.2, -2.3, 4.7, 1.5, 4.6), BLK, 0.05, tealtape)],      # 완장 (검정 + 청록 줄)
        'right_leg': [C((-2.4, 3.0, -2.5, 1.2, 2.6, 3.0), POUCH)],                    # 허벅지 파우치
    }
    if mask: g['head'].append(C((-4.35, -4.0, -4.45, 8.7, 4.1, 1.1), BLK, 0.06))   # 얼굴 가리개
    if pack: g['body'].append(C((-3.6, 0.4, 3.0, 7.2, 8.2, 3.0), (48, 50, 46), 0.1))
    return g

# ---------------- 총 (오리지널 디자인 'ARC-9 카빈' — 실제 총기 아님). 총 좌표: x 오른쪽, y 위, z 앞 (블록 단위), 원점 = 손잡이
def carbine(supp=True):
    k = []
    def b(c, h, col, var=0.06, emit=0):
        k.append((np.array(c, float), np.array(h, float), col, var, emit))
    G1, G2, TAN = (34, 35, 37), (48, 50, 52), (96, 90, 74)
    b((0, 0.06, 0.02), (0.035, 0.045, 0.2), G1)          # 몸통
    b((0, 0.065, 0.32), (0.04, 0.04, 0.14), G2)          # 총열 덮개
    b((0, 0.065, 0.32), (0.042, 0.012, 0.14), BLK)       # 레일 줄
    b((0, 0.06, 0.52 if supp else 0.5), (0.022, 0.022, 0.1 if supp else 0.05), (28, 28, 30))   # 소음기/총구
    b((0, -0.04, 0.04), (0.022, 0.07, 0.035), G1)        # 탄창
    b((0, -0.06, 0.07), (0.022, 0.05, 0.03), G1)
    b((0, -0.03, -0.07), (0.02, 0.06, 0.025), G1)        # 손잡이
    b((0, 0.05, -0.27), (0.028, 0.045, 0.1), G1)         # 개머리판
    b((0, 0.03, -0.38), (0.03, 0.06, 0.02), BLK)
    b((0, 0.13, 0.08), (0.025, 0.025, 0.05), BLK)        # 조준경
    b((0, 0.13, 0.03), (0.018, 0.018, 0.004), TEAL, 0.0, 1.3)
    b((0, 0.0, 0.31), (0.015, 0.04, 0.02), G1)           # 앞손잡이
    b((0.042, 0.08, 0.36), (0.012, 0.02, 0.04), TAN)     # 레이저 박스
    return k

def gun_boxes(origin, R, supp=True, seed=900):
    out = []
    for i, (c, h, col, var, em) in enumerate(carbine(supp)):
        out.append(Box(origin + R @ c, h, R, col, var, seed + i, em))
    return out

def look(fwd, up=(0, 1, 0)):
    f = np.asarray(fwd, float); f = f / np.linalg.norm(f)
    x = np.cross(np.asarray(up, float), f)
    if np.linalg.norm(x) < 1e-6: x = np.array([1, 0, 0])
    x = x / np.linalg.norm(x); y = np.cross(f, x)
    return np.stack([x, y, f], 1)

def soldier(pos, yaw, ch, skin='acr/rifleman_0.png', gun='hands', mask=True, pack=True, supp=True, gun_pitch=None):
    """gun: 'hands' (오른손에 들고 상태에 맞게 겨눔) | None"""
    m = model()
    R, off = root_of(ch)
    Mo.GEAR['_active'] = gear(mask=mask, pack=pack)
    hand = {}
    def grab(key):
        def f(M2, o2, tow, Rws):
            hand[key] = (tow(o2 + M2 @ np.array([-1.0 if 'right' in key else 1.0, 6.0, 0.0])), Rws @ M2)
        return f
    try:
        out = Mo.build(m, skin, pos, yaw, frame=frame(ch), root=R, rootoff=off,
                       extra={'right_arm/lower': grab('right_arm/lower'), 'left_arm/lower': grab('left_arm/lower')})
    finally:
        Mo.GEAR['_active'] = {}
    if gun == 'hands' and 'right_arm/lower' in hand:
        hp, _ = hand['right_arm/lower']
        lp, _ = hand.get('left_arm/lower', (hp, None))
        # 총구 방향: 오른손 → 왼손(앞손) 방향을 주축으로, 수평 성분이 약하면 몸 앞쪽으로
        f = np.array([np.sin(yaw), 0, np.cos(yaw)])
        d = lp - hp
        if np.linalg.norm(d) < 0.12: d = f
        d = d / np.linalg.norm(d)
        d = d * 0.75 + f * 0.25
        if gun_pitch is not None:
            fh = np.array([d[0], 0, d[2]]); fh /= max(np.linalg.norm(fh), 1e-6)
            d = fh * np.cos(gun_pitch) + np.array([0, np.sin(gun_pitch), 0])
        Rg = look(d)
        out += gun_boxes(hp + Rg @ np.array([0, 0.03, 0.0]), Rg, supp)
    return out, hand

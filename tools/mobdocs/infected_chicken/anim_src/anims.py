"""코카트리스 애니메이션 원본 — 틱 t 의 자세(뼈 → r 라디안 더하기 / p px 더하기(Java 좌표, y 아래) / s 배율) + 발 IK 목표.
여기 한 곳만 고치면 Java · .bbmodel · 표 · 그림이 같이 바뀐다 (build.py). 프롬프트 7장 + 7-1 흔들림(늦게 따라옴)을 키프레임에 구움."""
import math, numpy as np
from scipy.optimize import least_squares
import fk
D = math.radians; S = math.sin; C = math.cos; TAU = 2 * math.pi
LEGS = fk.LEGS
ROOTS = ['body', 'neck', 'wing_r_1', 'wing_l', 'belly_sac', 'tail_1', 'leg_r_thigh', 'leg_l_thigh']
def sm(x): x = min(1.0, max(0.0, x)); return x * x * (3 - 2 * x)
def seg(t, a, b): return sm((t - a) / (b - a)) if b > a else float(t >= a)
def pulse(t, a, b): return S(math.pi * min(1, max(0, (t - a) / (b - a))))
def add(o, b, r=None, p=None, s=None):
    a = o.setdefault(b, {})
    if r is not None: a['r'] = tuple(np.add(a.get('r', (0, 0, 0)), r))
    if p is not None: a['p'] = tuple(np.add(a.get('p', (0, 0, 0)), p))
    if s is not None: a['s'] = tuple(np.multiply(a.get('s', (1, 1, 1)), s))
def whole(o, dy=0.0, dz=0.0, rx=0.0, rz=0.0, c=(0, 19, 1), legs=False):
    """몸 전체(바닐라 닭처럼 뼈가 따로 붙은 부위 모두)를 함께 옮김: c 를 중심으로 앞뒤 숙임 rx · 옆 굴림 rz + 이동"""
    c = np.array(c, float)
    Rz = fk.rz(rz); Rx = fk.rx(rx); R = Rz @ Rx
    for n in ROOTS:
        if n.startswith('leg') and not legs: continue
        P = fk.P[fk.KEY[n]].off
        q = R @ (P - c) + c - P + np.array([0, dy, dz])
        add(o, n, p=tuple(q), r=(rx, 0, rz))
# ── 7-1 흔들림: 늦게 따라오는 부위 (지연 = 위상 뒤짐, 출렁임 크기 = 프롬프트 표)
def jiggle(o, t, w, k=1.0, run=0.0):
    """w = 몸 움직임 위상(라디안/틱 기준 각), k = 세기"""
    add(o, 'beak_low', r=(D(5) * k * S(w - 0.5), 0, 0))
    sac = 0.5 - 0.5 * C(2 * w - 0.75)
    kk = min(k, 1.0)
    add(o, 'belly_sac', r=(0, 0, D(6) * k * S(w - 0.75)), s=(1 + 0.08 * kk * sac, 1 + 0.08 * kk * sac, 1 + 0.08 * kk * sac))
    for i in (1, 2, 3): add(o, 'egg_%d' % i, p=(0, 1.0 * k * S(2 * w - 1.0 - i), 0))
    add(o, 'wing_r_1', r=(D(14) * k * S(w - 1.0), 0, D(10) * k * S(w - 1.0)))
    add(o, 'wing_r_2', r=(D(20) * k * S(w - 1.5), 0, D(12) * k * S(w - 1.6)))
    add(o, 'wing_l', r=(0, 0, D(-5) * k * S(w - 0.25)))
    for i in (1, 2, 3, 4):
        a = D(10 + 8.3 * (i - 1)) * k
        add(o, 'tail_%d' % i, r=(a * S(w - 0.5 * i) - D(12) * run * (i == 1), 0, a * 0.8 * C(w - 0.5 * i)))
def breathe(o, t, L):
    b = 0.5 - 0.5 * C(TAU * t / 20 * round(L / 20) * 20 / L) if L >= 20 else 0.5 - 0.5 * C(TAU * t / L)
    add(o, 'body', s=(1 + 0.02 * b, 1 + 0.02 * b, 1 + 0.02 * b))
    add(o, 'belly_sac', s=(1 + 0.04 * (0.5 - 0.5 * C(TAU * t / max(L, 20) - 0.8)),) * 3)
def feet(dl=None):
    tg = {l: fk.REST[l].copy() for l in LEGS}
    if dl:
        for l, v in dl.items(): tg[l] = tg[l] + np.array(v, float)
    return tg
A = {}
def anim(name, ticks, loop, desc, marks=None):
    def deco(f): A[name] = dict(ticks=ticks, loop=loop, desc=desc, f=f, marks=marks or {}); return f
    return deco

@anim('IDLE', 30, True, '대기(반복): 고개를 끊어지듯 까딱 · 한쪽 눈씩 번갈아 봄 · 꼬리 촉수 S자 꿈틀 · 배 주머니 맥동 · 숨')
def idle(t):
    o = {}; w = TAU * t / 30
    step = [0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, -1, -1, -1, -1, -1, -1, 0, 0]          # 끊어지는 까딱 (고개 방향 계단)
    k = sm((t % 1.5) / 1.5)
    i0 = int(t / 1.5) % 20; v = step[i0] + (step[(i0 + 1) % 20] - step[i0]) * k
    add(o, 'head', r=(0, D(24) * v, D(8) * v))
    add(o, 'neck', r=(D(4) * S(w), 0, D(3) * C(w)))
    jiggle(o, t, w, 0.4); breathe(o, t, 30)
    return o, feet()

@anim('HEAD_LOCK', 12, True, '머리 고정(걸을 때 덧씌움, 반복): 몸이 나가도 머리는 공중에 멈춰 있다가 10~12틱에 몸을 따라 툭 이동')
def head_lock(t):
    o = {}
    lag = (t % 12) / 10.0 if (t % 12) <= 10 else 1 - ((t % 12) - 10) / 2.0
    add(o, 'neck', p=(0, 0, 2.0 * lag - 1.0))
    return o, None

def gait(t, L, stride, lift, jit=1.0):
    """바닐라 닭 걸음 + 두 다리 박자가 ±1틱 어긋남(프롬프트 7-1)"""
    tg = {}
    for l in LEGS:
        ph = (t / L + (0.0 if l == 'r' else 0.5 + jit / L)) % 1.0
        r = fk.REST[l].copy()
        if ph < 0.5: u = ph / 0.5; dz = -stride / 2 + stride * u; dy = 0.0
        else: u = (ph - 0.5) / 0.5; dz = stride / 2 - stride * (0.5 - 0.5 * C(math.pi * u)); dy = -lift * S(math.pi * u)
        tg[l] = r + np.array([0, dy, dz])
    return tg

@anim('WALK', 12, True, '걷기(걸음 기준 반복): 바닐라 닭 걸음 + 두 다리 박자 1틱 어긋남 · 딛는 쪽으로 기우뚱 · 늘어진 오른 날개 질질 · 배 주머니 출렁')
def walk(t):
    o = {}; w = TAU * t / 12
    whole(o, dy=0.4 * C(2 * w), rz=D(3) * S(w))
    jiggle(o, t, w, 1.0)
    add(o, 'wing_r_2', r=(D(-15), 0, 0))
    return o, gait(t, 12, 2.4, 1.2)

@anim('RUN', 8, True, '달리기(걸음 기준 반복): 앞으로 숙이고 큰 걸음 · 왼 날개 퍼덕 · 꼬리가 뒤로 휘날림 · 배 주머니가 크게 덜렁')
def run(t):
    o = {}; w = TAU * t / 8
    whole(o, dy=0.6 * C(2 * w), rx=D(10), rz=D(4) * S(w))
    jiggle(o, t, w, 1.5, run=1.0)
    add(o, 'wing_l', r=(0, 0, D(-35) * (0.5 + 0.5 * S(2 * w))))
    return o, gait(t, 8, 3.2, 1.5)

@anim('SCRATCH_PECK', 32, False, '땅 긁고 쪼기: 0~6 오른발로 땅 긁기 → 6~12 왼발 → 12~16 뒤로 한 걸음 → 16~20 · 22~26 쪼기 2번')
def scratch_peck(t):
    o = {}
    d = {}
    for l, a in (('r', 0), ('l', 6)):
        u = (t - a) / 6.0
        if 0 <= u <= 1: d[l] = (0, -1.5 * S(math.pi * min(1, u * 2)) * (u < 0.5), -1.5 + 4.0 * u)     # 앞으로 들었다 뒤로 긁어 당김
    back = seg(t, 12, 16)
    pk = pulse(t, 16, 20) + pulse(t, 22, 26)
    whole(o, dz=1.5 * back, rx=D(36) * pk, dy=0.2 * pk)
    add(o, 'neck', r=(D(55) * pk, 0, 0)); add(o, 'head', r=(D(20) * pk, 0, 0))
    jiggle(o, t, TAU * t / 16, 0.5)
    tg = feet(d)
    for l in LEGS: tg[l] = tg[l] + np.array([0, 0, 1.5 * back]) * (0 if l == 'r' and t < 14 else 1)
    return o, tg

@anim('PECK', 10, False, '기술① 쪼기: 0~6 고개를 뒤로 젖힘 → 6~8 찍음(8틱 판정, 부리 끝) → 8~10 제자리', {'PECK_HIT_TICK': 8})
def peck(t):
    o = {}
    pre = seg(t, 0, 6); hit = seg(t, 6, 8); back = seg(t, 8, 10)
    k = hit * (1 - back)
    whole(o, rx=D(-10) * pre * (1 - hit) + D(44) * k, dy=0.3 * k)
    add(o, 'neck', r=(D(-30) * pre * (1 - hit) + D(70) * k, 0, 0)); add(o, 'head', r=(D(35) * k, 0, 0))
    add(o, 'beak_low', r=(D(25) * pre * (1 - hit), 0, 0))
    jiggle(o, t, TAU * t / 10, 0.6)
    return o, feet()

@anim('POUNCE', 16, False, '기술② 날갯짓 덮치기: 0~8 웅크림(왼 날개만 퍼덕) → 8~14 뛰어올라 덮침(14틱 판정, 몸 앞) → 14~16 착지', {'POUNCE_HIT_TICK': 14})
def pounce(t):
    o = {}
    cr = seg(t, 0, 7) * (1 - seg(t, 8, 9)); up = pulse(t, 8, 15); land = seg(t, 14, 16)
    whole(o, dy=1.0 * cr - 4.0 * up, rx=D(-15) * up + D(25) * seg(t, 11, 14) * (1 - land), legs=False)
    add(o, 'wing_l', r=(0, 0, D(-40) - D(45) * S(t * 2.2)))                    # 왼 날개만 미친 듯이
    add(o, 'wing_r_1', r=(D(20) * up, 0, D(25) * up))
    add(o, 'neck', r=(D(30) * seg(t, 10, 14), 0, 0)); add(o, 'beak_low', r=(D(30) * seg(t, 9, 14), 0, 0))
    jiggle(o, t, TAU * t / 8, 1.2)
    tg = feet({l: (0, -4.0 * up, -1.5 * up) for l in LEGS})
    return o, tg

@anim('SPUR_KICK', 14, False, '기술⑤ 발톱 차기: 0~8 왼발로 서서 오른발을 뒤로 당김 → 8~10 앞으로 참(10틱 판정, 발 끝) → 10~14 제자리', {'KICK_HIT_TICK': 10})
def spur_kick(t):
    o = {}
    pull = seg(t, 0, 8) * (1 - seg(t, 8, 9)); kick = seg(t, 8, 10) * (1 - seg(t, 10, 14))
    whole(o, rx=D(-8) * pull + D(-12) * kick, rz=D(-5) * (pull + kick), dy=-0.3 * kick, dz=-1.5 * kick, legs=True)
    add(o, 'wing_l', r=(0, 0, D(-30) * (pull + kick)))
    jiggle(o, t, TAU * t / 14, 0.8)
    tg = feet({'r': (0, -2.0 * pull - 2.5 * kick, 1.8 * pull - 3.8 * kick)})
    return o, tg

@anim('TAIL_WRAP', 18, False, '기술⑥ 꼬리 촉수 휘감기: 0~10 꼬리를 높이 들어 올림 → 10~12 뒤로 내리쳐 발목을 감음(12틱 판정, 꼬리 끝) → 12~18 감은 채 풀림', {'TAIL_HIT_TICK': 12})
def tail_wrap(t):
    o = {}
    up = seg(t, 0, 10) * (1 - seg(t, 10, 11)); strike = seg(t, 10, 12) * (1 - seg(t, 13, 18))
    add(o, 'tail_1', r=(D(35) * up + D(-80) * strike, 0, 0))
    add(o, 'tail_2', r=(D(-25) * up + D(-35) * strike, 0, D(-20) * strike))
    add(o, 'tail_3', r=(D(-20) * up + D(-30) * strike, 0, D(25) * strike))
    add(o, 'tail_4', r=(D(-15) * up + D(-30) * strike, 0, D(35) * strike))
    whole(o, rx=D(10) * strike)
    jiggle(o, t, TAU * t / 18, 0.5)
    return o, feet()

@anim('ALARM', 24, False, '기술⑦ 경보 울음: 목을 길게 빼고 부리를 크게 벌려 울음(3번) · 왼 날개 퍼덕 · 몸을 세움')
def alarm(t):
    o = {}
    k = seg(t, 0, 5) * (1 - seg(t, 20, 24))
    whole(o, rx=D(-18) * k, dy=-0.8 * k)
    add(o, 'neck', r=(D(-35) * k, 0, D(-12) * k), p=(0, -1.2 * k, 0)); add(o, 'head', r=(D(-60) * k, 0, D(-50) * k))
    cr = abs(S(t * math.pi / 5)) * k
    add(o, 'beak_low', r=(D(45) * cr, 0, 0)); add(o, 'beak_upper', r=(D(-15) * cr, 0, 0))
    add(o, 'wing_l', r=(0, 0, D(-50) * k * (0.5 + 0.5 * S(t * 1.6))))
    jiggle(o, t, TAU * t / 12, 0.8)
    return o, feet()

@anim('STARTLE', 12, False, '깜짝 놀람: 왼 날개만 퍼덕이며 펄쩍(1~2칸) · 오른 날개는 축 늘어져 휘청 · 착지 뒤 주머니 · 꼬리가 출렁')
def startle(t):
    o = {}
    up = pulse(t, 1, 9)
    whole(o, dy=-4.5 * up, rx=D(-12) * up)
    add(o, 'wing_l', r=(0, 0, D(-45) - D(50) * S(t * 2.4) * (1 - seg(t, 9, 12))))
    add(o, 'neck', r=(D(-20) * up, 0, 0))
    jiggle(o, t, TAU * t / 6, 1.6 * (1 - seg(t, 8, 12)) + 0.6)
    return o, feet({l: (0, -4.5 * up + 1.5 * up, 0) for l in LEGS})

@anim('DUST_BATH', 60, True, '흙 목욕(반복): 바닥에 엎드려 몸을 좌우로 비빔 · 왼 날개로 흙을 끼얹음 · 배 주머니가 바닥에 끌림')
def dust_bath(t):
    o = {}; w = TAU * t / 60
    whole(o, dy=2.4, rz=D(12) * S(2 * w), rx=D(5))
    add(o, 'wing_l', r=(0, 0, D(-30) * (0.5 + 0.5 * S(6 * w))))
    add(o, 'belly_sac', s=(1.1, 0.75, 1.1))
    add(o, 'neck', r=(D(15) * S(2 * w + 1), 0, 0))
    jiggle(o, t, 2 * w, 0.6)
    return o, feet()

@anim('LAY_EGG', 40, False, '알 낳기(기술③): 0~10 쭈그려 앉음 → 10~30 몸을 떪 → 25~35 배 주머니가 ×0.6 으로 쪼그라들며 알 하나(egg_1)가 사라짐 → 35~40 일어남', {'EGG_SPAWN_TICK': 32})
def lay_egg(t):
    o = {}
    sq = seg(t, 0, 10) * (1 - seg(t, 35, 40)); sh = (seg(t, 10, 12) - seg(t, 30, 32)) * S(t * 3.1)
    whole(o, dy=1.4 * sq, rz=D(3) * sh, rx=D(-6) * sq)
    sac = 1 - 0.4 * seg(t, 25, 35)
    add(o, 'belly_sac', s=(sac, sac, sac))
    e = 1 - seg(t, 29, 32)
    add(o, 'egg_1', s=(e, e, e), p=(0, 2.0 * seg(t, 26, 31), 0))
    add(o, 'tail_1', r=(D(-25) * sq, 0, 0))
    jiggle(o, t, TAU * t / 20, 0.4)
    return o, feet()

@anim('BURY_EGG', 30, False, '알 숨기기(기술④): 양발을 번갈아 뒤로 긁어 흙 · 건초로 알을 덮음 (3번)')
def bury_egg(t):
    o = {}
    d = {}
    for l, a in (('r', 0), ('l', 5), ('r', 10), ('l', 15), ('r', 20), ('l', 25)):
        u = (t - a) / 5.0
        if 0 <= u <= 1: d[l] = (0, -1.5 * S(math.pi * u), -1.0 + 3.5 * u)
    whole(o, rx=D(12), dy=0.5)
    add(o, 'neck', r=(D(25), 0, 0))
    jiggle(o, t, TAU * t / 10, 0.6)
    return o, feet(d)

@anim('PLAY_DEAD', 20, True, '죽은 척(기술⑨, 반복): 옆으로 누워 다리를 뻗고 굳음 — 아주 가끔 꼬리 끝만 파르르')
def play_dead(t):
    o = {}
    whole(o, rz=D(-88), legs=True)
    for l in LEGS:
        add(o, 'leg_%s_thigh' % l, r=(D(-20), 0, 0)); add(o, 'leg_%s_shin' % l, r=(D(-25), 0, 0)); add(o, 'leg_%s_foot' % l, r=(D(30), 0, 0))
    add(o, 'neck', r=(D(25), 0, 0)); add(o, 'head', r=(D(30), 0, 0)); add(o, 'beak_low', r=(D(25), 0, 0))
    add(o, 'tail_4', r=(D(6) * S(TAU * t / 20 * 3) * (t > 14), 0, 0))
    o['_ground'] = True
    return o, None

@anim('ROOST', 40, True, '잠(반복): 높은 곳에서 다리를 접고 웅크림 · 고개가 꾸벅 떨어졌다(0~28) 번쩍 듦(30)')
def roost(t):
    o = {}
    whole(o, dy=1.6)
    nod = seg(t, 0, 28) * (1 - seg(t, 29, 31))
    add(o, 'neck', r=(D(45) * nod, 0, 0)); add(o, 'head', r=(D(20) * nod, 0, 0))
    add(o, 'wing_r_1', r=(D(-10), 0, D(-15)))
    jiggle(o, t, TAU * t / 40, 0.2)
    return o, feet()

@anim('DEATH', 20, False, '사망: 0~6 옆으로 쓰러짐 → 6~14 다리 버둥 → 10~16 배 주머니가 터지며 알이 굴러 나옴(깨진 상태) → 붉은 눈은 렌더러가 15틱부터 발광 끔. 렌더러 기본 사망 회전은 끌 것')
def death(t):
    o = {}
    f = seg(t, 0, 6)
    whole(o, rz=D(-88) * f, legs=True)
    kick = (seg(t, 6, 7) - seg(t, 13, 14)) * S(t * 2.6)
    for l, ph in (('r', 0), ('l', 1.4)):
        add(o, 'leg_%s_thigh' % l, r=(D(-25) * f + D(30) * kick * (1 if l == 'r' else -1), 0, 0))
        add(o, 'leg_%s_shin' % l, r=(D(-20) * f, 0, 0))
    burst = seg(t, 10, 13)
    add(o, 'belly_sac', s=(1 + 0.25 * pulse(t, 10, 13) - 0.45 * seg(t, 12, 16),) * 3)
    for i, v in ((1, (-1.5, 2.5, -2.0)), (2, (2.0, 3.0, 0.5)), (3, (-1.0, 2.5, 2.5))):
        add(o, 'egg_%d' % i, p=tuple(np.array(v) * seg(t, 11, 16)), r=(D(60) * seg(t, 11, 16), 0, D(40) * seg(t, 11, 16)))
    add(o, 'neck', r=(D(30) * f, 0, 0)); add(o, 'head', r=(D(35) * f, 0, 0)); add(o, 'beak_low', r=(D(30) * f, 0, 0))
    o['_ground'] = True
    return o, None

# ── IK (다리: 허벅지 · 정강이 → 발바닥이 목표에, 발은 평평하게)
def solve_leg(l, pose, target, x0):
    def apply(q, ps):
        ps = dict(ps)
        for n, v in (('thigh', q[0]), ('shin', q[1]), ('foot', -q[0] - q[1])):
            k = 'leg_%s_%s' % (l, n); r = list(ps.get(k, {}).get('r', (0, 0, 0))); r[0] += v
            ps[k] = dict(ps.get(k, {}), r=tuple(r))
        return ps
    def res(q):
        tp = fk.tip(l, apply(q, pose)) - target
        return np.array([tp[1], tp[2], 0.15 * q[0], 0.15 * q[1]])
    x0 = np.array([0.0, 0.2])
    s = least_squares(res, x0, method='trf', bounds=([-1.6, -0.45], [1.6, 1.7]))
    return s.x, apply(s.x, pose)
def lowest(o):
    ys = []
    for k, p in fk.P.items():
        n = k.split('/')[-1]
        M_, org = fk.xform(n, o)
        for c in p.cubes:
            cs = c['min'] + c['size'] * np.array([[a, b, d] for a in (0, 1) for b in (0, 1) for d in (0, 1)])
            sc = np.array(o.get(n, {}).get('s', (1, 1, 1)))
            ys.append((org + cs @ M_.T)[:, 1].max())
    return max(ys)
def evaluate(name, t, prev=None):
    o, tg = A[name]['f'](t)
    gr = o.pop('_ground', False)
    pose = {k: dict(v) for k, v in o.items()}
    q = {}
    if tg is not None:
        for l in LEGS:
            x0 = np.zeros(2)
            ql, pose = solve_leg(l, pose, np.asarray(tg[l], float), x0)
            q[l] = ql
    if gr:
        dy = 23.9 - lowest(pose)
        for n in ROOTS: add(pose, n, p=(0, dy, 0))
    return pose, q

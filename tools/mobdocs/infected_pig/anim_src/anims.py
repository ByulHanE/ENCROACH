"""토르크 트리아스 애니메이션 원본 — 틱 t 의 자세(뼈 → r 라디안 더하기 / p px 더하기(Java 좌표, y 아래 +, 앞 -z) / s 배율) + 발 IK 목표.
여기 한 곳만 고치면 Java · .bbmodel · 표 · 그림이 같이 바뀐다 (build.py). 프롬프트 7장 + 7-1 흔들림(늦게 따라옴 · 갈기 물결 · 숨)을 키프레임에 구움.
회전 부호: rx + = 앞(머리)이 아래로 · ry + = 앞이 몹 오른쪽으로 · rz + = 몹 왼쪽(+x)이 아래로."""
import math, numpy as np
from scipy.optimize import least_squares
import fk
D = math.radians; S = math.sin; C = math.cos; TAU = 2 * math.pi
LEGS = fk.LEGS
ROOTS = ['body']
def sm(x): x = min(1.0, max(0.0, x)); return x * x * (3 - 2 * x)
def seg(t, a, b): return sm((t - a) / (b - a)) if b > a else float(t >= a)
def pulse(t, a, b): return S(math.pi * min(1, max(0, (t - a) / (b - a))))
def add(o, b, r=None, p=None, s=None):
    a = o.setdefault(b, {})
    if r is not None: a['r'] = tuple(np.add(a.get('r', (0, 0, 0)), r))
    if p is not None: a['p'] = tuple(np.add(a.get('p', (0, 0, 0)), p))
    if s is not None: a['s'] = tuple(np.multiply(a.get('s', (1, 1, 1)), s))
BODY0 = fk.P[fk.KEY['body']].off.copy()
def whole(o, dy=0.0, dz=0.0, dx=0.0, rx=0.0, rz=0.0, ry=0.0, c=None):
    """몸통(모든 뼈의 뿌리)을 c(Java 좌표, 기본 = 몸통 중심) 중심으로 숙임 rx · 굴림 rz · 돌림 ry + 이동"""
    c = BODY0 if c is None else np.array(c, float)
    R = fk.rz(rz) @ fk.ry(ry) @ fk.rx(rx)
    q = R @ (BODY0 - c) + c - BODY0 + np.array([dx, dy, dz])
    add(o, 'body', p=tuple(q), r=(rx, ry, rz))
HIP_F = (0, 13, -9); HIP_H = (0, 13, 10)        # 앞 · 뒤 어깨/엉덩이 높이 (몸을 세우거나 숙일 때 중심)

# ── 7-1 흔들림: 몸 움직임 위상 w 를 늦게(위상 뒤짐) 따라오는 부위. k = 세기 (지연 2틱 ≈ 걸음 위상 0.6)
def jiggle(o, t, w, k=1.0, run=0.0, erect=0.0):
    kk = min(k, 1.3)
    add(o, 'head', r=(D(3) * k * S(w - 0.6), D(1.5) * k * S(0.5 * w - 0.6), 0))
    add(o, 'jaw', r=(D(6) * k * (0.5 + 0.5 * S(2 * w - 1.2)), 0, 0))                 # 턱이 덜렁 — 벌어졌다 닫힘
    for e, sg in (('ear_l', 1), ('ear_r', -1)):
        add(o, e, r=(D(10) * k * S(w - 1.0), 0, sg * D(15) * k * S(w - 1.0 + 0.4 * sg)))
    bf = 0.5 - 0.5 * C(2 * w - 1.0)
    add(o, 'back_flesh', s=(1 + 0.03 * kk * bf, 1 + 0.05 * kk * bf, 1 + 0.03 * kk * bf))
    for i in range(1, 9):                                                              # 갈기: 앞 → 뒤 물결 (뒤로 갈수록 늦게)
        lag = 0.3 + 0.17 * (i - 1)
        a = D(4) * k * S(w - lag) - D(18) * erect
        add(o, 'spike_%d' % i, r=(a, 0, 0)); add(o, 'spike_%db' % i, r=(a * 0.6, 0, 0))
    for j in (1, 2, 3):                                                                # 등 촉수: 마디마다 늦게 · 끝으로 갈수록 크게
        for m in (1, 2, 3):
            amp = D(10 + 10 * (m - 1)) * k
            add(o, 'back_t%d_%d' % (j, m), r=(amp * S(w - 0.6 * m - 0.9 * j), 0, amp * 0.7 * C(w - 0.6 * m - 0.9 * j)))
    for j in (1, 2):                                                                   # 배 밑 촉수: 질질 끌림
        for m in (1, 2, 3):
            add(o, 'belly_t%d_%d' % (j, m), r=(D(14) * k * S(w - 0.6 * m - 1.3 * j) + D(20) * run * (m == 1), 0, D(10) * k * C(w - 0.6 * m - 1.3 * j)))
    for m in (1, 2, 3):                                                                # 꼬리: 천천히 꿈틀 · 뛰면 뒤로
        add(o, 'tail_%d' % m, r=(D(12) * k * S(w - 0.6 * m) - D(25) * run * (m == 1), 0, D(18) * k * C(w - 0.6 * m)))
    for i in (1, 2, 3):                                                                # 흙덩이: 덜컥 들썩
        add(o, 'armor_%d' % i, p=(0, -0.6 * k * max(0.0, S(2 * w - 0.6 - 0.3 * i)), 0))
def breathe(o, t, L, rate=1.0, big=1.0):
    n = max(1, round(L / 40 * rate)) if L >= 20 else 1
    b = 0.5 - 0.5 * C(TAU * n * t / L)
    add(o, 'body', s=(1 + 0.02 * big * b, 1 + 0.02 * big * b, 1 + 0.02 * big * b))
    b2 = 0.5 - 0.5 * C(TAU * n * t / L - 0.9)
    add(o, 'back_flesh', s=(1 + 0.02 * big * b2, 1 + 0.05 * big * b2, 1 + 0.02 * big * b2))
def snort(o, t, L, n=2):
    """콧김 · 턱 딱딱"""
    k = abs(S(math.pi * n * t / L)) ** 6
    add(o, 'snout', r=(D(-10) * k, 0, 0), p=(0, -0.3 * k, 0)); add(o, 'jaw', r=(D(10) * k, 0, 0))
def feet(dl=None):
    tg = {l: fk.REST[l].copy() for l in LEGS}
    if dl:
        for l, v in dl.items(): tg[l] = tg[l] + np.array(v, float)
    return tg
A = {}
def anim(name, ticks, loop, desc, marks=None):
    def deco(f): A[name] = dict(ticks=ticks, loop=loop, desc=desc, f=f, marks=marks or {}); return f
    return deco

def gait(t, L, stride, lift, duty, offs, dz0=0.0):
    """네 다리 걸음: offs = 다리별 위상(0~1, 박자 ±1틱 어긋남 포함), duty = 땅을 딛는 비율"""
    tg = {}
    for l in LEGS:
        ph = (t / L + offs[l]) % 1.0
        r = fk.REST[l].copy()
        if ph < duty: u = ph / duty; dz = -stride / 2 + stride * u; dy = 0.0                       # 딛고 뒤로 밀기
        else:
            u = (ph - duty) / (1 - duty); dz = stride / 2 - stride * (0.5 - 0.5 * C(math.pi * u)); dy = -lift * S(math.pi * u)
        tg[l] = r + np.array([0, dy, dz + dz0])
    return tg
WALK_OFF = {'hl': 0.0, 'fl': 0.25 + 1 / 20, 'hr': 0.5, 'fr': 0.75 - 1 / 20}                  # 옆걸음 순서 + 박자 1틱 어긋남
TROT_OFF = {'fl': 0.0, 'hr': 0.0 + 1 / 12, 'fr': 0.5, 'hl': 0.5 - 1 / 12}                    # 대각 다리 짝(속보) + 1틱 어긋남
GAL_OFF = {'hl': 0.0, 'hr': 0.12, 'fl': 0.45, 'fr': 0.58}                                      # 돌진 질주
def stepsway(o, t, L, amp_roll=2.5, amp_dy=0.6, lagh=0.5):
    """발 딛는 쪽으로 기울고 1px 내려앉음 · 엉덩이가 반 박자 늦게 흔들림 (몸 하나라 기울기에 위상차를 섞음)"""
    w = TAU * t / L
    whole(o, dy=amp_dy * (0.5 + 0.5 * C(2 * w)), rz=D(amp_roll) * S(w), ry=D(amp_roll * 0.6) * S(w - lagh))

@anim('IDLE', 40, True, '대기(반복): 머리를 낮춘 채 씩씩거림(콧김 · 턱 딱딱) · 귀가 번갈아 까딱 · 등 생살 부풂 · 갈기 반쯤 곤두섬 · 숨')
def idle(t):
    o = {}; w = TAU * t / 40
    add(o, 'head', r=(D(8) + D(2) * S(w), 0, 0))
    snort(o, t, 40, 2)
    add(o, 'ear_l', r=(0, 0, D(14) * max(0, S(2 * w)) ** 4)); add(o, 'ear_r', r=(0, 0, D(-14) * max(0, S(2 * w + math.pi)) ** 4))
    jiggle(o, t, w, 0.35, erect=0.5); breathe(o, t, 40)
    return o, feet()

@anim('WALK', 20, True, '걷기(걸음 기준 반복): 옆걸음 순서 네 다리 · 박자 1틱씩 어긋남 · 딛는 쪽으로 기울고 내려앉음 · 엉덩이가 반 박자 늦게 · 배 밑 촉수 끌림', {})
def walk(t):
    o = {}; w = TAU * t / 20
    stepsway(o, t, 20, 2.5, 0.6)
    whole(o, dy=1.2)
    add(o, 'head', r=(D(2), D(3) * S(w - 0.6), 0))
    jiggle(o, t, w, 1.0); breathe(o, t, 20)
    return o, gait(t, 20, 6.0, 2.2, 0.68, WALK_OFF)

@anim('RUN', 12, True, '달리기(걸음 기준 반복): 대각 다리 짝 속보 · 몸 앞뒤 출렁 · 꼬리 · 촉수 뒤로 휘날림')
def run(t):
    o = {}; w = TAU * t / 12
    whole(o, dy=1.6 + 0.9 * (0.5 + 0.5 * C(2 * w)), rx=D(3) + D(2) * S(2 * w), rz=D(2) * S(w))
    add(o, 'head', r=(D(4), 0, 0))
    jiggle(o, t, w, 1.3, run=1.0)
    return o, gait(t, 12, 10.0, 3.2, 0.5, TROT_OFF)

@anim('ROOT', 30, True, '파헤치기(반복): 코를 땅에 박고 좌우로 파헤치며 천천히 전진(흙 튐 — 렌더러/서버 입자)')
def root(t):
    o = {}; w = TAU * t / 30
    whole(o, rx=D(3), dy=0.6, c=HIP_H)
    add(o, 'head', r=(D(13) + D(4) * S(2 * w), D(20) * S(w), D(6) * S(w)))
    add(o, 'snout', r=(D(-12) * abs(S(2 * w)), 0, 0))
    add(o, 'jaw', r=(D(8) * (0.5 + 0.5 * S(4 * w)), 0, 0))
    jiggle(o, t, w, 0.6)
    return o, gait(t, 30, 3.0, 1.6, 0.75, {k: (v + 0.0) for k, v in WALK_OFF.items()})

@anim('TRACK', 16, True, '냄새 추적(반복): 코를 땅에 박은 채 빠른 종종걸음 · 코 들썩')
def track(t):
    o = {}; w = TAU * t / 16
    whole(o, rx=D(2), dy=1.4 + 0.4 * C(2 * w), c=HIP_H)
    add(o, 'head', r=(D(9), D(8) * S(w), 0))
    add(o, 'snout', r=(D(-10) * abs(S(4 * w)), 0, 0))
    add(o, 'ear_l', r=(D(-10), 0, D(8))); add(o, 'ear_r', r=(D(-10), 0, D(-8)))
    jiggle(o, t, w, 0.8)
    return o, gait(t, 16, 5.0, 1.8, 0.6, TROT_OFF)

@anim('SNIFF_AIR', 24, False, '공기 냄새 맡기: 머리를 들고 코를 들썩이며 좌우로 킁킁 · 귀 쫑긋')
def sniff_air(t):
    o = {}
    k = seg(t, 0, 5) * (1 - seg(t, 19, 24))
    whole(o, rx=D(-5) * k, c=HIP_H)
    add(o, 'head', r=(D(-30) * k, D(18) * k * S(TAU * t / 12), 0))
    add(o, 'snout', r=(D(-14) * k * abs(S(TAU * t / 4)), 0, 0), p=(0, -0.4 * k * abs(S(TAU * t / 4)), 0))
    add(o, 'ear_l', r=(D(-20) * k, 0, D(18) * k)); add(o, 'ear_r', r=(D(-20) * k, 0, D(-18) * k))
    jiggle(o, t, TAU * t / 24, 0.3)
    return o, feet()

@anim('LISTEN', 20, False, '멈춰 듣기: 굳음 → 귀가 소리 쪽(오른쪽)으로 홱 → 고개 기울임 (렌더러가 소리 방향에 맞춰 좌우를 바꿈)')
def listen(t):
    o = {}
    a = seg(t, 2, 5); b = seg(t, 6, 12)
    k = 1 - seg(t, 16, 20)
    add(o, 'ear_r', r=(D(-25) * a * k, D(-30) * a * k, D(-20) * a * k)); add(o, 'ear_l', r=(D(-15) * a * k, D(-20) * a * k, D(10) * a * k))
    add(o, 'head', r=(D(-10) * b * k, D(15) * b * k, D(-14) * b * k))
    jiggle(o, t, 0.0, 0.0)
    return o, feet()

@anim('THREAT', 24, False, '위협: 앞발 쾅쾅 2번(왼 · 오른) · 갈기 완전히 곤두섬 · 턱 딱딱 · 머리를 좌우로 흔들며 엄니 과시')
def threat(t):
    o = {}
    k = seg(t, 0, 4) * (1 - seg(t, 20, 24))
    st = {}
    for l, a in (('fl', 2), ('fr', 10)):
        u = (t - a) / 7.0
        if 0 <= u <= 1: st[l] = (0, -3.5 * S(math.pi * min(1, u / 0.7)) if u < 0.7 else 0.0, -1.5 * S(math.pi * u))
    slam = pulse(t, 6.5, 8.5) + pulse(t, 14.5, 16.5)
    whole(o, rx=D(4) * k, dy=0.5 * slam, c=HIP_H)
    add(o, 'head', r=(D(4) * k, D(22) * k * S(TAU * t / 12), D(8) * k * S(TAU * t / 12)))
    add(o, 'jaw', r=(D(14) * k * abs(S(TAU * t / 6)), 0, 0))
    jiggle(o, t, TAU * t / 12, 0.6 + 0.8 * slam, erect=k)
    return o, feet(st)

@anim('CHARGE_PREP', 16, False, '돌진 준비: 오른 앞발로 땅 긁기 2번 → 머리를 낮추고 몸을 뒤로 당김 · 갈기 곤두섬')
def charge_prep(t):
    o = {}
    st = {}
    sc = seg(t, 0, 1.5) * (1 - seg(t, 11, 13))                                          # 긁기 2번: 들어 앞으로 → 딛고 뒤로 끌어당김 (이어짐)
    u = (t % 6) / 6.0
    if u < 0.4: dz = 2.0 - 4.0 * sm(u / 0.4); dy = -2.5 * S(math.pi * u / 0.4)
    else: dz = -2.0 + 4.0 * sm((u - 0.4) / 0.6); dy = 0.0
    st['fr'] = (0, dy * sc, dz * sc)
    low = seg(t, 8, 15)
    whole(o, dz=1.8 * low, dy=0.6 * low, rx=D(3) * low, c=HIP_H)
    add(o, 'head', r=(D(4) + D(10) * low, 0, 0))
    snort(o, t, 16, 3)
    jiggle(o, t, TAU * t / 8, 0.6, erect=seg(t, 0, 6))
    tg = feet(st)
    for l in LEGS: tg[l] = tg[l] + np.array([0, 0, 0])
    return o, tg

@anim('CHARGE', 10, True, '돌진(반복): 머리를 낮춘 질주 · 몸이 크게 출렁 · 갈기 · 촉수 · 꼬리가 뒤로 휘날림')
def charge(t):
    o = {}; w = TAU * t / 10
    whole(o, dy=1.6 + 1.2 * (0.5 + 0.5 * C(w)), rx=D(2) + D(3) * S(w + 0.6))
    add(o, 'head', r=(D(2) + D(3) * S(w), 0, 0))
    jiggle(o, t, w, 1.4, run=1.3, erect=0.8)
    return o, gait(t, 10, 13.0, 4.0, 0.42, GAL_OFF)

@anim('SKID_TURN', 14, False, '급선회: 흙을 튀기며 미끄러지듯 옆으로 몸을 비틂 — 앞발로 버티고 엉덩이가 돌아감 · 촉수 · 갈기가 크게 휘청')
def skid(t):
    o = {}
    k = pulse(t, 0, 14)
    whole(o, rz=D(-12) * k, ry=D(-35) * seg(t, 0, 7) * (1 - seg(t, 8, 14)), rx=D(-6) * k, c=HIP_F)
    add(o, 'head', r=(D(10), D(18) * k, 0))
    jiggle(o, t, TAU * t / 7, 1.6 * k + 0.4)
    return o, feet({'fl': (0, 0, -3.0 * k), 'fr': (0, 0, -3.0 * k), 'hl': (0, 0, 2.0 * k), 'hr': (0, 0, 2.0 * k)})

@anim('GORE', 14, False, '기술① 엄니 들이받기: 0~8 머리를 낮춤 → 8~10 아래에서 위로 쳐올림(10틱 판정, 머리 앞) → 10~14 제자리', {'GORE_HIT_TICK': 10})
def gore(t):
    o = {}
    low = seg(t, 0, 8) * (1 - seg(t, 8, 10)); up = seg(t, 8, 10) * (1 - seg(t, 10, 14))
    whole(o, dz=1.0 * low - 2.0 * up, dy=0.4 * low - 0.3 * up, rx=D(3) * low - D(6) * up, c=HIP_H)
    add(o, 'head', r=(D(14) * low - D(28) * up, 0, 0))
    add(o, 'jaw', r=(D(10) * up, 0, 0))
    jiggle(o, t, TAU * t / 7, 0.5 + 1.2 * up, erect=low + up)
    return o, feet()

@anim('TUSK_SWEEP', 16, False, '기술③ 엄니 휘두르기: 0~8 머리를 왼쪽으로 젖힘 → 8~12 오른쪽으로 크게 휘두름(11틱 판정, 엄니 끝 경로) → 12~16 제자리', {'SWEEP_HIT_TICK': 11})
def sweep(t):
    o = {}
    a = seg(t, 0, 8) * (1 - seg(t, 8, 10)); b = seg(t, 8, 12) * (1 - seg(t, 12, 16))
    yaw = D(-38) * a + D(50) * b
    whole(o, ry=yaw * 0.25, rz=-yaw * 0.12)
    add(o, 'head', r=(D(12), yaw, -yaw * 0.35))
    jiggle(o, t, TAU * t / 8, 0.6 + b)
    return o, feet()

@anim('TRAMPLE', 18, False, '기술④ 짓밟기: 0~10 몸을 세워 앞발을 높이 듦 → 10틱 내리찍음 → 11~14 다시 듦 → 16틱 내리찍음 (10 · 16틱 판정, 앞발 아래)', {'TRAMPLE_HIT_TICK': 10, 'TRAMPLE_HIT2_TICK': 16})
def trample(t):
    o = {}
    up = seg(t, 0, 8) * (1 - seg(t, 8.5, 10)) + seg(t, 11, 14) * (1 - seg(t, 14.5, 16)) * 0.7
    whole(o, rx=D(-24) * up, c=HIP_H)
    add(o, 'head', r=(D(-10) * up + D(10) * (1 - up), 0, 0)); add(o, 'jaw', r=(D(25) * up, 0, 0))
    slam = pulse(t, 9.5, 11.5) + pulse(t, 15.5, 17.5)
    jiggle(o, t, TAU * t / 9, 0.6 + 1.4 * slam, erect=1.0)
    lift = {l: (0, -9.0 * up, -2.0 * up) for l in ('fl', 'fr')}
    o['_free_front'] = up                       # 앞발은 들린 만큼 IK 목표를 몸과 함께 올림
    return o, feet(lift)

@anim('DIRT_KICK', 16, False, '기술⑤ 흙 뿌리기: 0~8 앞으로 숙여 뒷다리에 힘 → 8~12 두 뒷발로 뒤쪽에 흙을 참(12틱 판정, 흙덩이 3개) → 12~16 제자리', {'DIRT_HIT_TICK': 12})
def dirt_kick(t):
    o = {}
    a = seg(t, 0, 8) * (1 - seg(t, 8, 10)); b = seg(t, 9, 12) * (1 - seg(t, 12, 16))
    whole(o, rx=D(10) * a + D(14) * b, dy=0.6 * a, c=HIP_F)
    add(o, 'head', r=(D(12) * (a + b), 0, 0)); add(o, 'tail_1', r=(D(-30) * b, 0, 0))
    jiggle(o, t, TAU * t / 8, 0.6 + b)
    return o, feet({'hl': (0, -1.5 * a - 3.5 * b, -2.0 * a + 6.0 * b), 'hr': (0, -1.5 * a - 3.0 * b, -2.0 * a + 5.5 * b)})

@anim('RUB', 40, True, '몸 비비기(반복): 오른쪽 옆구리를 나무 · 벽에 대고 앞뒤로 비빔 · 눈을 감듯 머리를 젖힘')
def rub(t):
    o = {}; w = TAU * t / 40
    whole(o, rz=D(-9), dx=-1.5, dz=1.8 * S(2 * w), dy=0.4 * (0.5 + 0.5 * C(4 * w)))
    add(o, 'head', r=(D(-8), D(-10) * S(2 * w), D(-6)))
    jiggle(o, t, 2 * w, 0.5)
    return o, feet()

@anim('WALLOW', 60, True, '뒹굴기(반복): 옆으로 누워 등을 비비며 좌우로 굴러 흙 갑옷을 입음 · 다리를 버둥')
def wallow(t):
    o = {}; w = TAU * t / 60
    whole(o, rz=D(-78) + D(18) * S(2 * w), rx=D(4) * S(2 * w + 1))
    for l, ph in (('fl', 0.0), ('fr', 1.2), ('hl', 2.0), ('hr', 3.1)):
        add(o, 'leg_%s_up' % l, r=(D(20) * S(4 * w + ph), 0, 0)); add(o, 'leg_%s_low' % l, r=(D(-25) * S(4 * w + ph + 0.8), 0, 0))
    add(o, 'head', r=(D(-10), D(15) * S(2 * w + 0.6), 0))
    jiggle(o, t, 2 * w, 0.6)
    o['_ground'] = True
    return o, None

@anim('SHAKE', 20, False, '몸 털기: 개처럼 부르르 — 몸통 좌우로 빠르게 비틀었다 가라앉음 · 귀 · 촉수 · 흙덩이가 크게 휘청(흙 갑옷이 떨어지는 때)')
def shake(t):
    o = {}
    env = pulse(t, 0, 20) ** 0.6
    sh = S(TAU * t / 4) * env
    whole(o, rz=D(14) * sh, ry=D(5) * sh, dy=-0.4 * env)
    add(o, 'head', r=(0, D(-18) * S(TAU * t / 4 - 0.8) * env, D(-14) * S(TAU * t / 4 - 0.8) * env))
    for e, sg in (('ear_l', 1), ('ear_r', -1)): add(o, e, r=(0, 0, sg * D(35) * S(TAU * t / 4 - 1.2) * env))
    for i in (1, 2, 3): add(o, 'armor_%d' % i, p=(0.8 * S(TAU * t / 4 - 0.5 * i) * env, -1.0 * env * abs(S(TAU * t / 4)), 0))
    jiggle(o, t, TAU * t / 4, 1.5 * env)
    return o, feet()

@anim('SQUEAL', 20, False, '꽥(기술⑨ 무리 부르기): 머리를 쳐들고 턱을 크게 벌려 비명 · 몸을 세움 · 갈기 곤두섬')
def squeal(t):
    o = {}
    k = seg(t, 0, 5) * (1 - seg(t, 16, 20))
    whole(o, rx=D(-8) * k, c=HIP_H)
    add(o, 'head', r=(D(-42) * k, D(4) * k * S(t * 1.7), 0))
    add(o, 'jaw', r=(D(38) * k + D(4) * k * S(t * 2.3), 0, 0)); add(o, 'snout', r=(D(-15) * k, 0, 0))
    add(o, 'ear_l', r=(D(25) * k, 0, D(20) * k)); add(o, 'ear_r', r=(D(25) * k, 0, D(-20) * k))
    jiggle(o, t, TAU * t / 5, 0.4 + 0.5 * k, erect=k)
    return o, feet()

@anim('RAGE', 12, True, '분노 폭주(걷기 · 달리기 위에 덧씌움, 반복): 머리를 더 낮추고 몸 전체가 떨림 · 갈기 완전히 곤두섬 · 헐떡임(숨 2배)')
def rage(t):
    o = {}
    n = lambda f, ph: S(TAU * f * t / 12 + ph)
    add(o, 'body', r=(D(1.2) * n(5, 0.3), D(0.8) * n(4, 1.1), D(1.5) * n(6, 2.0)))
    add(o, 'head', r=(D(14) + D(2) * n(5, 0.7), D(2) * n(3, 0.2), 0))
    add(o, 'jaw', r=(D(10) + D(6) * abs(n(2, 0)), 0, 0))
    for i in range(1, 9): add(o, 'spike_%d' % i, r=(D(-18) + D(2) * n(6, i), 0, 0))
    for e in ('ear_l', 'ear_r'): add(o, e, r=(D(-25), 0, 0))
    b = 0.5 - 0.5 * C(TAU * 2 * t / 12)
    add(o, 'back_flesh', s=(1 + 0.03 * b, 1 + 0.06 * b, 1 + 0.03 * b))
    return o, None

@anim('EAT', 30, True, '먹기(반복): 코로 시체 · 작물을 들쑤시고 물어뜯어 당김 · 턱 씹기 (5초 무방비)')
def eat(t):
    o = {}; w = TAU * t / 30
    whole(o, rx=D(3), dy=0.4, c=HIP_H)
    tug = max(0.0, S(2 * w)) ** 2
    add(o, 'head', r=(D(18) - D(12) * tug, D(10) * S(w), D(6) * S(w)))
    add(o, 'jaw', r=(D(20) * (0.5 + 0.5 * S(6 * w)), 0, 0))
    jiggle(o, t, 2 * w, 0.5)
    return o, feet()

@anim('AMBUSH', 40, True, '진흙탕 매복(반복): 다리를 접고 배를 깔아 반쯤 잠김 · 눈만 내놓고 아주 느리게 숨 (서버가 이름표 · 체력바 숨김)')
def ambush(t):
    o = {}; w = TAU * t / 40
    whole(o, dy=7.0, rx=D(3))
    for l in ('fl', 'fr'): add(o, 'leg_%s_up' % l, r=(D(-60), 0, 0)); add(o, 'leg_%s_low' % l, r=(D(110), 0, 0))
    for l in ('hl', 'hr'): add(o, 'leg_%s_up' % l, r=(D(60), 0, 0)); add(o, 'leg_%s_low' % l, r=(D(-110), 0, 0))
    add(o, 'head', r=(D(4), 0, 0))
    add(o, 'ear_l', r=(D(-20), 0, D(10))); add(o, 'ear_r', r=(D(-20), 0, D(-10)))
    breathe(o, t, 40, 0.5)
    jiggle(o, t, w, 0.15)
    return o, None

@anim('PANT', 20, True, '헐떡임(반복, 분노 폭주가 끝나고 4초): 머리를 떨군 채 입을 벌리고 크게 들썩이며 숨 — 공격 기회')
def pant(t):
    o = {}; w = TAU * t / 20
    whole(o, rx=D(2), dy=0.8 + 0.5 * (0.5 - 0.5 * C(2 * w)), c=HIP_H)
    add(o, 'head', r=(D(8), 0, D(4)))
    add(o, 'jaw', r=(D(12) + D(6) * (0.5 - 0.5 * C(2 * w)), 0, 0))
    breathe(o, t, 20, 2.0, big=2.5)
    jiggle(o, t, 2 * w, 0.4)
    return o, feet()

@anim('HURT', 8, False, '맞음: 맞은 쪽 반대로 몸이 밀렸다 출렁 돌아옴 · 머리 홱 · 귀 · 턱 · 촉수가 크게 휘청 · 꼬리 빠르게')
def hurt(t):
    o = {}
    k = pulse(t, 0, 8) * (1 - 0.3 * seg(t, 4, 8))
    whole(o, rz=D(4) * k, dx=0.6 * k, rx=D(-3) * k)
    add(o, 'head', r=(D(-10) * k, D(16) * k, 0)); add(o, 'jaw', r=(D(18) * k, 0, 0))
    jiggle(o, t, TAU * t / 4, 1.4 * k)
    for m in (1, 2, 3): add(o, 'tail_%d' % m, r=(0, 0, D(18) * S(TAU * t / 5 - 0.8 * m) * k))
    return o, feet()

@anim('DEATH', 40, False, '사망: 0~10 마지막 돌진하듯 비틀 몇 걸음 → 10~18 앞무릎이 꺾여 고꾸라짐 → 18~28 옆으로 쓰러짐 → 26~36 흙 갑옷이 떨어짐 → 붉은 눈은 렌더러가 30틱부터 끔. 렌더러 기본 사망 회전은 끌 것')
def death(t):
    o = {}
    lurch = seg(t, 0, 10)
    knee = seg(t, 10, 18); fall = seg(t, 18, 28)
    whole(o, dz=-4.0 * lurch, rx=D(18) * knee * (1 - 0.5 * fall), rz=D(-86) * fall, dy=3.5 * knee)
    for l in ('fl', 'fr'): add(o, 'leg_%s_up' % l, r=(D(-35) * knee, 0, 0)); add(o, 'leg_%s_low' % l, r=(D(80) * knee, 0, 0))
    for l in ('hl', 'hr'): add(o, 'leg_%s_up' % l, r=(D(25) * knee * (1 - fall), 0, 0))
    kick = (seg(t, 28, 29) - seg(t, 34, 36)) * S(t * 2.1)
    add(o, 'leg_hr_low', r=(D(25) * kick, 0, 0)); add(o, 'leg_fr_low', r=(D(-15) * kick, 0, 0))
    add(o, 'head', r=(D(20) * knee - D(10) * fall, 0, D(10) * fall)); add(o, 'jaw', r=(D(30) * fall, 0, 0))
    for i, v in ((1, (3.0, 0, -1.0)), (2, (3.5, 0, 0.5)), (3, (3.0, 0, 1.0))):                    # 흙 갑옷이 쓰러진 몸에서 떨어짐 (몸 기준 +x = 위로 들린 쪽 → 아래로)
        f = seg(t, 25 + 2 * i, 33 + 2 * i)
        add(o, 'armor_%d' % i, p=tuple(np.array(v) * f * 1.6), r=(D(25) * f * (i - 2), 0, D(30) * f), s=(1 - 0.35 * f,) * 3)
    for j in (1, 2, 3): add(o, 'back_t%d_2' % j, r=(D(30) * fall, 0, 0)); add(o, 'back_t%d_3' % j, r=(D(30) * fall, 0, 0))
    jiggle(o, t, TAU * t / 10, 0.6 * (1 - fall))
    o['_ground'] = True
    tg = None
    return o, tg

# ── IK (다리: 허벅지 · 정강이 → 발굽 바닥이 목표에)
def solve_leg(l, pose, target, x0=None):
    def apply(q, ps):
        ps = dict(ps)
        for n, v in (('up', q[0]), ('low', q[1])):
            k = 'leg_%s_%s' % (l, n); r = list(ps.get(k, {}).get('r', (0, 0, 0))); r[0] += v
            ps[k] = dict(ps.get(k, {}), r=tuple(r))
        return ps
    def res(q):
        tp = fk.tip(l, apply(q, pose)) - target
        return np.array([tp[1], tp[2], 0.12 * q[0], 0.12 * q[1]])
    lo = -fk.P[fk.KEY['leg_%s_low' % l]].rot[0] + 0.12            # 무릎이 다 펴지거나 반대로 꺾이지 않게 (펴짐 = 특이점 → 뒤집힘)
    x0 = np.array([0.0, max(lo + 0.02, 0.0)]) if x0 is None else np.array([np.clip(x0[0], -2.1, 2.1), np.clip(x0[1], lo + 0.01, 2.1)])
    s = least_squares(res, x0, method='trf', bounds=([-2.2, lo], [2.2, 2.2]))
    return s.x, apply(s.x, pose)
def corners_of(pose, names=None):
    pts = []
    for k, p in fk.P.items():
        n = k.split('/')[-1]
        if names and n not in names: continue
        M_, org = fk.xform(n, pose)
        for c in p.cubes:
            cs = c['min'] + c['size'] * np.array([[a, b, d] for a in (0, 1) for b in (0, 1) for d in (0, 1)])
            pts.append(org + cs @ M_.T)
    return np.concatenate(pts)
def lowest(o): return corners_of(o)[:, 1].max()
GROUND = 24.0
def evaluate(name, t, prev=None):
    o, tg = A[name]['f'](t)
    gr = o.pop('_ground', False)
    free = o.pop('_free_front', 0.0)
    pose = {k: dict(v) for k, v in o.items()}
    q = {}
    if tg is not None:
        for l in LEGS:
            ql, pose = solve_leg(l, pose, np.asarray(tg[l], float), None if prev is None else prev.get(l))
            q[l] = ql
    if gr:
        dy = GROUND + 0.2 - lowest(pose)
        add(pose, 'body', p=(0, dy, 0))
    return pose, q

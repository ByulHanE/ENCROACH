"""조로구모 애니메이션 원본 — 틱 t 의 자세(뼈 → r(라디안 더하기)/p(px 더하기, Java 좌표)/s(배율)) + 다리 IK 목표.
여기 한 곳만 고치면 Java · .bbmodel · 표 · 그림이 같이 바뀐다 (build.py)."""
import math, numpy as np
from scipy.optimize import least_squares
import fk
D = math.radians; S = math.sin; C = math.cos; TAU = 2 * math.pi
LEGS = fk.LEGS
GROUP_A = ['l1', 'r2', 'l3', 'r4']   # 대각 4개씩 번갈아
def sm(x):  # smoothstep 0..1
    x = min(1.0, max(0.0, x)); return x * x * (3 - 2 * x)
def seg(t, a, b): return sm((t - a) / (b - a)) if b > a else float(t >= a)
def side(l): return -1.0 if l[0] == 'r' else 1.0   # Java x 부호 (r = -x)
def add(o, b, r=None, p=None, s=None):
    a = o.setdefault(b, {})
    if r is not None: a['r'] = tuple(np.add(a.get('r', (0, 0, 0)), r))
    if p is not None: a['p'] = tuple(np.add(a.get('p', (0, 0, 0)), p))
    if s is not None: a['s'] = tuple(s)
# ── 공통: 촉수 꿈틀
def wiggle(o, t, amp=1.0, speed=1.0, lean=0.0):
    pul = 0.5 - 0.5 * C(speed * t * 0.16)                 # 등 속살 맥동 1.0 ↔ 1.06 · 입 속 눈 1.0 ↔ 1.12
    add(o, 'back_flesh', s=(1 + 0.06 * pul, 1 + 0.06 * pul, 1 + 0.06 * pul))
    add(o, 'mouth_eye', s=(1 + 0.12 * pul, 1 + 0.12 * pul, 1 + 0.12 * pul))
    for i in range(6):
        ph = i * 1.7
        for k in (1, 2, 3):
            w = speed * t * 0.16 - k * 0.9 + ph
            add(o, 'bt%d_%d' % (i, k), r=(D(7 * k) * amp * S(w) + (D(-14) * lean if k == 1 else D(-8) * lean), 0, D(6 * k) * amp * C(w + i * 0.7)))
    for i in range(4):
        w = speed * t * 0.16 + i * 1.3          # 반복 이음새가 맞게 기본 주기의 정수 배
        add(o, 'sp%d_1' % i, r=(D(5) * amp * S(w), 0, 0)); add(o, 'sp%d_2' % i, r=(D(8) * amp * S(w - 0.8), 0, 0))
    for v in ('r1', 'l2', 'r3', 'l4'):
        w = 2 * speed * t * 0.16 + int(v[1]) * 1.1
        add(o, 'leg_%s_vine_3' % v, r=(D(10) * amp * S(w), 0, D(8) * amp * C(w))); add(o, 'leg_%s_vine_4' % v, r=(D(16) * amp * S(w - 1), 0, 0))
    for sd in ('l', 'r'):
        w = 2 * speed * t * 0.16 + (0 if sd == 'l' else 2.0)
        add(o, 'palp_%s_1' % sd, r=(D(6) * amp * S(w), 0, 0)); add(o, 'palp_%s_2' % sd, r=(D(10) * amp * S(w - 0.7), 0, 0))
def chel(o, open_=0.0, close=0.0, chatter=0.0):
    """협각 4갈래: open 1 = 쫙 벌림 · close 1 = 안으로 꽉 닫힘"""
    for n, x, outer in (('chLo', 3, 1), ('chLi', 1, 0), ('chRi', -1, 0), ('chRo', -3, 1)):
        sg = 1.0 if x > 0 else -1.0
        a = (D(35) if outer else D(15)) * open_ - (D(9) if outer else D(5)) * close + D(2.5) * chatter
        add(o, n, r=(-D(28) * open_ + D(10) * close, 0, -sg * a))
# ── 걸음
def gait(t, L, stride, lift, spread=1.0, ylift=0.0, phase_jit=0.0):
    tg = {}
    for l in LEGS:
        ph = (t / L + (0.0 if l in GROUP_A else 0.5) + phase_jit * (int(l[1]) - 2.5) * 0.04) % 1.0
        r = fk.REST[l].copy()
        r[0] *= spread
        if ph < 0.5:                   # 디딤: 발은 땅에, 몸 기준 뒤로
            u = ph / 0.5; dz = -stride / 2 + stride * u; dy = 0.0
        else:                          # 들기: 무릎 먼저, 발끝 마지막
            u = (ph - 0.5) / 0.5; dz = stride / 2 - stride * (0.5 - 0.5 * C(math.pi * u)); dy = -lift * S(math.pi * u) ** 0.8
        tg[l] = r + np.array([0, dy + ylift, dz])
    return tg
# ── 애니메이션 목록: 이름 → (길이 틱, 반복, 설명, 함수 t → (pose, 다리 목표 | None))
A = {}
def anim(name, ticks, loop, desc, ticks_mark=None):
    def deco(f): A[name] = dict(ticks=ticks, loop=loop, desc=desc, f=f, marks=ticks_mark or {}); return f
    return deco

@anim('IDLE', 40, True, '대기(반복): 몸 거의 정지 · 배가 숨 쉬듯 부풂 · 등 촉수 천천히 꿈틀 · 협각 미세하게 열렸다 닫힘 · 24~32틱에 오른 2번 다리를 한 번 고쳐 디딤')
def idle(t):
    o = {}; w = TAU * t / 40
    b = 0.5 - 0.5 * C(w)
    add(o, 'abdomen', s=(1 + 0.03 * b, 1 + 0.05 * b, 1 + 0.02 * b)); add(o, 'abdomen', r=(D(1.5) * b, 0, 0))
    add(o, 'body', p=(0, 0.2 * S(w), 0))
    wiggle(o, _wig_t(t, 40), amp=0.6, speed=1.0)
    chel(o, open_=0.08 * (0.5 - 0.5 * C(2 * w)))
    tg = {l: fk.REST[l].copy() for l in LEGS}
    u = seg(t, 24, 28) - seg(t, 28, 32)
    tg['r2'] = tg['r2'] + np.array([0, -4.0 * u, -1.5 * seg(t, 24, 30)]) + np.array([0, 0, 1.5 * seg(t, 30, 36)])
    return o, tg
def _wig_t(t, L): return t * (TAU / L) / 0.16      # 반복 길이에 맞춰 촉수 주기를 정수 배로

@anim('WALK', 16, True, '걷기(걸음 기준 반복): 실제 거미처럼 대각 4개씩 번갈아(L1·R2·L3·R4 ↔ R1·L2·R3·L4). 무릎이 먼저 들리고 발끝이 마지막에 디딤 · 몸 높이 거의 일정 · 등 촉수 출렁임')
def walk(t):
    o = {}; w = TAU * t / 16
    add(o, 'body', p=(0, 0.25 * C(2 * w), 0), r=(0, 0, D(1.2) * S(w)))
    add(o, 'abdomen', r=(D(2) * C(2 * w - math.pi / 2), D(2.5) * S(w - math.pi / 2), 0))   # 반 박자 늦게
    wiggle(o, _wig_t(t, 16), amp=0.8)
    chel(o, chatter=S(2 * w))
    return o, gait(t, 16, 7.0, 4.5)

@anim('RUN', 10, True, '달리기(걸음 기준 반복): 걷기를 빠르고 크게 + 몸을 1.5px 낮춤, 등 촉수가 뒤로 쏠림')
def run(t):
    o = {}; w = TAU * t / 10
    add(o, 'body', p=(0, 1.5 + 0.35 * C(2 * w), 0), r=(D(2), 0, D(1.5) * S(w)))
    add(o, 'abdomen', r=(D(-3) + D(3) * C(2 * w - math.pi / 2), D(3) * S(w - math.pi / 2), 0))
    wiggle(o, _wig_t(t, 10), amp=1.0, lean=-0.6)
    return o, gait(t, 10, 10.0, 5.5)

@anim('CLIMB', 16, True, '벽·천장 타기(반복): 다리를 넓게 벌려 붙고 몸을 면에 바짝 붙임, 발 드는 높이 낮음. 렌더러가 몸을 벽 쪽으로 세움')
def climb(t):
    o = {}; w = TAU * t / 16
    add(o, 'body', p=(0, 2.0, 0))
    wiggle(o, _wig_t(t, 16), amp=0.5)
    return o, gait(t, 16, 6.0, 2.5, spread=1.15, ylift=0.0)

@anim('BITE', 18, False, '공격① 4갈래 입 물기: 0~10 몸을 낮추고 협각을 4갈래로 쫙 벌림(입 속 붉은 눈 노출) → 10~12 앞으로 튀며 닫힘(12틱 판정) → 12~18 제자리', {'BITE_HIT_TICK': 12})
def bite(t):
    o = {}
    pre = seg(t, 0, 10); snap = seg(t, 10, 12); back = seg(t, 12, 18)
    lunge = snap * (1 - back)
    add(o, 'body', p=(0, 1.4 * pre * (1 - back), 1.5 * pre * (1 - snap) - 4.0 * lunge), r=(D(6) * pre * (1 - back) - D(4) * lunge, 0, 0))
    add(o, 'head', r=(D(-14) * pre * (1 - snap) + D(6) * lunge, 0, 0))
    chel(o, open_=pre * (1 - snap), close=lunge)
    wiggle(o, t, amp=0.5, lean=pre * (1 - back) * 0.8)   # 공격 때 등 촉수가 앞으로 쏠림
    add(o, 'abdomen', r=(D(8) * pre * (1 - back), 0, 0))
    return o, {l: fk.REST[l].copy() for l in LEGS}

@anim('STAB', 14, False, '공격② 앞다리 찍기: 0~8 앞다리 2개를 높이 치켜듦(몸 뒤로 젖힘) → 8~10 내리찍음(10틱 판정, 앞다리 끝 2곳) → 10~14 제자리', {'STAB_HIT_TICK': 10})
def stab(t):
    o = {}
    up = seg(t, 0, 8); hit = seg(t, 8, 10); back = seg(t, 10, 14)
    add(o, 'body', r=(D(-12) * up * (1 - hit) + D(5) * hit * (1 - back), 0, 0), p=(0, -1.0 * up * (1 - hit), 1.5 * up * (1 - hit) - 3.0 * hit * (1 - back)))
    chel(o, open_=0.5 * up * (1 - hit), close=0.6 * hit * (1 - back))
    wiggle(o, t, amp=0.5, lean=up * (1 - back) * 0.6)
    tg = {l: fk.REST[l].copy() for l in LEGS}
    for l in ('l1', 'r1'):
        r = fk.REST[l]
        hi = np.array([r[0] * 0.5, 24 - 27.0, r[2] + 3.0])
        dn = np.array([r[0] * 0.45, 24.0, -34.0])        # 발끝 앞 2.1칸 (+ 판정 반경 0.6 = 사거리 2.5칸)
        p = r + (hi - r) * up
        p = p + (dn - p) * hit
        p = p + (r - p) * back
        tg[l] = p
    return o, tg

@anim('SHOOT_WEB', 20, False, '공격③ 거미줄 쏘기: 0~14 머리를 숙이고 배 끝을 높이 들어 대상 쪽으로 겨눔 · 배 끝 촉수 벌어짐 → 14틱 발사(배가 움찔) → 14~20 제자리', {'WEB_FIRE_TICK': 14})
def web(t):
    o = {}
    aim = seg(t, 0, 12); fire = seg(t, 14, 15) - seg(t, 15, 17); back = seg(t, 15, 20)
    a = aim * (1 - back)
    add(o, 'body', r=(D(10) * a, 0, 0), p=(0, 1.0 * a, 0))
    add(o, 'abdomen', r=(D(55) * a + D(-8) * fire, 0, 0), p=(0, 0, -0.5 * fire))
    for i, x in enumerate((-1.2, 0, 1.2, -0.6)):
        sg = 0 if abs(x) < 0.1 else (1 if x > 0 else -1)
        add(o, 'sp%d_1' % i, r=(D(-25) * a, D(30) * sg * a, 0)); add(o, 'sp%d_2' % i, r=(D(-20) * a + D(-15) * fire, 0, 0))
    wiggle(o, t, amp=0.4)
    chel(o, open_=0.2 * a)
    return o, {l: fk.REST[l].copy() for l in LEGS}

@anim('HOIST', 24, True, '공격④ 천장 끌어올리기(반복): 천장에 매달린 채(렌더러가 뒤집음) 앞다리 2개로 번갈아 실을 잡아 끌어올림, 당길 때마다 몸이 들썩. 실을 내려 붙잡는 판정은 시작 12틱', {'HOIST_GRAB_TICK': 12})
def hoist(t):
    o = {}; w = TAU * t / 24
    add(o, 'abdomen', r=(D(20), 0, 0))
    add(o, 'body', p=(0, -0.6 * abs(S(w)), 0))
    for i in range(4):
        add(o, 'sp%d_1' % i, r=(D(-30), 0, 0))
    wiggle(o, _wig_t(t, 24), amp=0.6)
    chel(o, open_=0.15)
    tg = {l: fk.REST[l].copy() for l in LEGS}
    for l, off in (('l1', 0.0), ('r1', 0.5)):
        ph = (t / 24 + off) % 1.0
        sx = fk.REST[l][0] * 0.6
        reach = np.array([sx, 24 - 16.0, -17.0]); pull = np.array([sx, 24 - 6.0, -9.0])
        if ph < 0.5: u = sm(ph / 0.5); p = reach + (pull - reach) * u            # 잡고 당김
        else: u = sm((ph - 0.5) / 0.5); p = pull + (reach - pull) * u + np.array([sx * 0.3 * S(math.pi * u), 3 * S(math.pi * u), 0])
        tg[l] = p
    return o, tg

@anim('COCOON', 40, True, '고치 감싸기(반복): 앞다리 4개로 시체를 붙들고 굴리며, 배 끝을 아래·앞으로 말아 실을 감음. 머리 숙임')
def cocoon(t):
    o = {}; w = TAU * t / 40
    add(o, 'body', r=(D(8), 0, D(2) * S(2 * w)), p=(0, -0.2, 0))
    add(o, 'abdomen', r=(D(-17) + D(5) * S(2 * w), D(6) * S(w), 0))
    for i in range(4):
        add(o, 'sp%d_1' % i, r=(D(35) + D(10) * S(2 * w + i), 0, 0)); add(o, 'sp%d_2' % i, r=(D(20) * S(2 * w + i + 1), 0, 0))
    wiggle(o, _wig_t(t, 40), amp=0.5)
    chel(o, open_=0.25 + 0.1 * S(2 * w))
    tg = {l: fk.REST[l].copy() for l in LEGS}
    for l, ph0 in (('l1', 0.0), ('r1', 0.5), ('l2', 0.25), ('r2', 0.75)):
        a = TAU * (2 * t / 40 + ph0)
        cx = side(l) * (5.0 if l[1] == '1' else 8.0)
        cz = -15.0 if l[1] == '1' else -10.0
        tg[l] = np.array([cx, 19.5 + 3.0 * S(a), cz + 3.0 * C(a)])
    return o, tg

CURL = dict(coxa=(0, 0, 0), femur=(D(-38), 0, 0), patella=(D(-10), 0, 0), tibia=(D(-30), 0, 0), meta=(D(-10), 0, 0), tarsus=(D(-35), 0, 0))
def curl(o, k):
    for l in LEGS:
        for sgm, r in CURL.items():
            add(o, 'leg_%s_%s' % (l, sgm), r=tuple(np.array(r) * k))

@anim('HURT', 8, False, '피격: 0~3 다리를 반쯤 오그리고 몸이 움찔(들림·뒤로 젖힘) → 3~8 원래대로')
def hurt(t):
    o = {}
    k = seg(t, 0, 2) * (1 - seg(t, 3, 8))
    add(o, 'body', p=(0, -1.5 * k, 1.2 * k), r=(D(-8) * k, 0, D(3) * k))
    chel(o, open_=0.5 * k)
    wiggle(o, t * 3, amp=1.2 * k)
    tg = {l: fk.REST[l] * np.array([1 - 0.22 * k, 1, 1 - 0.15 * k]) + np.array([0, -2.0 * k * (l[1] in '14'), 0]) for l in LEGS}
    return o, tg

DEATH_LIFT = [None]
@anim('DEATH', 30, False, '사망: 0~10 다리가 안쪽으로 오그라듦 → 8~20 몸이 뒤집어짐(실제 거미처럼 등을 바닥에) → 18~26 등 촉수 축 늘어짐 → 24~30 입 속 붉은 눈 꺼짐. 렌더러의 기본 사망 회전은 끌 것')
def death(t):
    o = {}
    c = seg(t, 0, 10); f = seg(t, 8, 20); dr = seg(t, 18, 26); eye = seg(t, 24, 30)
    curl(o, c)
    add(o, 'body', r=(0, 0, math.pi * f))
    o['_ground'] = True
    chel(o, close=0.6 * c)
    for i in range(6):
        for k in (1, 2, 3):
            add(o, 'bt%d_%d' % (i, k), r=(D(-6 * k) * (1 - dr) * S(t * 0.9 + i) * (1 - c * 0.5) + D(40 if k == 1 else 25) * dr, 0, 0))
    for i in range(4): add(o, 'sp%d_1' % i, r=(D(30) * dr, 0, 0))
    s = max(0.0, 1 - eye)
    add(o, 'mouth_eye', s=(s, s, s))
    add(o, 'abdomen', r=(D(-6) * c, 0, 0))
    return o, None

# ── IK
IKB = ['coxa', 'femur', 'tibia']
def solve_leg(l, pose, target, x0):
    def res(q):
        ps = dict(pose)
        for b, v, ax in zip(IKB, q, (1, 0, 0)):
            n = 'leg_%s_%s' % (l, b); r = list(ps.get(n, {}).get('r', (0, 0, 0))); r[ax] += v
            ps[n] = dict(ps.get(n, {}), r=tuple(r))
        return np.concatenate([fk.tip(l, ps) - target, 0.6 * np.asarray(q)])
    s = least_squares(res, x0, method='lm')
    return s.x
def evaluate(name, t, prev=None):
    """틱 t 의 최종 자세 (다리 IK 풀이 포함)"""
    o, tg = A[name]['f'](t)
    gr = o.pop('_ground', False)
    pose = {k: dict(v) for k, v in o.items()}
    if gr:
        dy = 24.0 - lowest(pose)
        add(pose, 'body', p=(0, dy, 0))
    q = {}
    if tg is not None:
        for l in LEGS:
            x0 = prev[l] if prev else np.zeros(3)
            ql = solve_leg(l, pose, np.asarray(tg[l], float), x0)
            q[l] = ql
            for b, v, ax in zip(IKB, ql, (1, 0, 0)):
                n = 'leg_%s_%s' % (l, b); r = list(pose.get(n, {}).get('r', (0, 0, 0))); r[ax] += v
                pose[n] = dict(pose.get(n, {}), r=tuple(r))
    return pose, q
def lowest(o):
    ys = []
    for k, p in fk.P.items():
        n = k.split('/')[-1]
        M_, org = fk.xform(n, o)
        for c in p.cubes:
            mn = c['min']; sz = c['size']
            cs = mn + sz * np.array([[a, b, d] for a in (0, 1) for b in (0, 1) for d in (0, 1)])
            ys.append((org + cs @ M_.T)[:, 1].max())
    return max(ys)
def death_lift():
    """뒤집힌 뒤 등이 땅(y=24)에 닿게 몸을 내릴 양"""
    DEATH_LIFT[0] = None
    o, _ = death(20.0)
    ys = []
    for k, p in fk.P.items():
        n = k.split('/')[-1]
        M_, org = fk.xform(n, o)
        for c in p.cubes:
            mn = c['min']; sz = c['size']
            for cx in (0, 1):
                for cy in (0, 1):
                    for cz in (0, 1):
                        ys.append((org + M_ @ (mn + sz * np.array([cx, cy, cz])))[1])
    DEATH_LIFT[0] = 24.0 - max(ys)
    return DEATH_LIFT[0]

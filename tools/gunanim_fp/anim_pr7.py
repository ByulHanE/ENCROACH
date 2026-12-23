"""철관 저격총 PR-7 (4차, 갱단 개조 군용 볼트액션 · 단발) 1인칭 동작 (TaCZ).
단발이라 한 발 쏠 때마다 재장전: 손잡이 들어 → 뒤로 당김(빈 탄피 튐) → 왼손이 주머니에서 한 발 → 탄피 구멍에 엄지로 눌러 넣음 → 밀어 닫고 내림.
렌즈 덮개: 꺼낼 때 젖혀서 들고 있는 동안 열림, 넣을 때 닫음. 양각대는 접은 채.
소리: TaCZ 기본 팩 소리를 id 로만 가리킴 (파일 복사 없음) — kar98 노리쇠 · 탄 넣기, m700 들기 · 끝."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, '/home/claude/encroach/tools/gundocs')
from fpanim import Anim
from geolib import Model, Rbed
import pr7v4_design as DZ

M_ = Model('x', S=0.47, Z0=27.8, Y0=10.75, YB=13.0); g = M_.g
AX = DZ.AX
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
RIGHT_REST = g(33.6, 7.9, -0.2)                  # 권총 손잡이 (주먹 가운데)
LEFT_REST = g(68.0, 8.8, 0.3)                    # 앞나무 아래를 받침
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
DR0 = unit((-0.28, -0.42, 0.86)); DL0 = unit((0.42, -0.5, 0.76))
DL_DOWN = unit((0.25, -0.95, 0.15)); DL_UP = unit((0.38, -0.55, 0.74))
DR_BOLT = unit((-0.55, -0.6, 0.58))
POUCH = LEFT_REST + np.array([2.5, -6.0, 5.0])   # 화면 아래 (주머니)
BOLT_PIV = g(34.0, AX, 0.0)
KNOB0 = g(DZ.BOLT_KNOB[0], DZ.BOLT_KNOB[1], -2.95)
LIFT = 72.0                                      # 손잡이 들어 올림 (z 축 회전)
PULL = 4.3                                       # 뒤로 당김 (geo, ≈ 9cm)
BUL0 = g(51.6, AX, 0.0)                          # 약실 속 탄 (bullet_in_barrel 가운데)
PORT = g(46.6, AX + 0.55, -1.35)                 # 오른쪽 탄피 구멍 (탄을 눌러 넣는 자리)
OPEN = {'cap_rear': (110, 0, 0), 'cap_front': (-110, 0, 0)}

def knob_at(lift, pull):
    """손잡이 쇠공의 위치 (geo) — 들어 올림 각 · 당긴 거리."""
    R = Rbed([0, 0, lift])
    return R @ (KNOB0 - BOLT_PIV) + BOLT_PIV + np.array([0, 0, pull])

def new(name, length, caps=True):
    a = Anim(name, length, REST)
    a.hands['righthand'].aim(0, DR0, 0, 'lin'); a.hands['lefthand'].aim(0, DL0, 0, 'lin')
    if caps:
        for b, v in OPEN.items(): a.tr(b, 'rotation').k(0, v, 'lin')
    return a

def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    return a

def shoot():
    """긴 저격총 — 어깨로 받는 묵직한 반동, 총구가 크게 들림."""
    a = new('shoot', 0.7); a.hands_on = False
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (7.5, -1.2, 2.5), 'snap').k(0.12, (4.0, 0.5, -1.2)).k(0.26, (-0.8, -0.2, 0.4)).k(0.42, (0.2, 0, -0.1)).k(0.7, (0, 0, 0))
    p.k(0.0333, (0.1, 0.4, 2.6), 'snap').k(0.12, (0.05, 0.25, 1.3)).k(0.26, (0, -0.05, 0.2)).k(0.7, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.0333, (2.2, 0.4, 1.6), 'snap').k(0.08, (-1.0, -0.2, -0.8)).k(0.16, (0.4, 0.1, 0.3)).k(0.3, (0, 0, 0))
    a.sounds[0.55] = 'tacz:kar98/kar98_reload_empty_shell_impact'
    return a

def draw():
    a = new('draw', 0.75, caps=False)
    a.tr('root', 'rotation').k(0, (-38, 22, 26), 'lin').k(0.36, (3, -2, -3), 'out').k(0.52, (-0.6, 0.4, 0.6)).k(0.75, (0, 0, 0))
    a.tr('root', 'position').k(0, (-2, -10, 3), 'lin').k(0.36, (0, 0.3, -0.3), 'out').k(0.75, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.18, (-0.6, 0.3, 0.6)).k(0.4, (0.2, 0, -0.2)).k(0.65, (0, 0, 0))
    for b, v in OPEN.items():                                     # 들어 올리면서 렌즈 덮개 젖힘 (엄지로 툭)
        a.tr(b, 'rotation').k(0.38, (0, 0, 0), 'lin').k(0.5, tuple(x * 1.08 for x in v), 'out').k(0.6, v)
    L = a.hands['lefthand']
    L.c.k(0, POUCH, 'lin').k(0.2, POUCH).k(0.5, LEFT_REST, 'out')
    L.aim(0, DL_DOWN, 0, 'lin').aim(0.2, DL_DOWN).aim(0.5, DL0, 0, 'out')
    a.sounds[0.0] = 'tacz:m700/m700_draw'
    return a

def put_away():
    a = new('put_away', 0.6)
    for b, v in OPEN.items(): a.tr(b, 'rotation').k(0.05, v, 'lin').k(0.2, (0, 0, 0), 'in')
    a.tr('root', 'rotation').k(0.15, (0, 0, 0), 'lin').k(0.6, (-40, 22, 26), 'in')
    a.tr('root', 'position').k(0.15, (0, 0, 0), 'lin').k(0.6, (-2, -10, 3), 'in')
    L = a.hands['lefthand']; L.c.k(0.3, POUCH, 'in'); L.aim(0.3, DL_DOWN, 0, 'in')
    a.tr('camera', 'rotation').k(0.2, (0.4, 0.2, -0.5)).k(0.6, (0, 0, 0))
    a.sounds[0.0] = 'tacz:m700/m700_put_away'
    return a

def bolt_cycle(a, t_grab, t_up, t_back, t_fwd, t_down, t_rel, insert=None):
    """오른손: 손잡이 잡기 → 들기 → 당기기 → (탄 넣기) → 밀기 → 내리기 → 손잡이 놓고 손잡이 자리로."""
    br = a.tr('bolt_rotate', 'rotation'); bp = a.tr('bolt', 'position')
    br.k(t_grab + 0.05, (0, 0, 0), 'lin').k(t_up, (0, 0, LIFT), 'out').k(t_down - 0.12, (0, 0, LIFT), 'lin').k(t_down, (0, 0, 0), 'in')
    bp.k(t_up, (0, 0, 0), 'lin').k(t_back, (0, 0, PULL), 'out').k(t_fwd - 0.2, (0, 0, PULL), 'lin').k(t_fwd, (0, 0, 0), 'in')
    R = a.hands['righthand']
    def lift_at(t): return float(br.at(t)[2])
    def pull_at(t): return float(bp.at(t)[2])
    GRIP = np.array([-0.25, -0.15, 0.2])                       # 쇠공을 손가락으로 감쌈
    R.c.k(t_grab - 0.15, RIGHT_REST + np.array([-0.5, 0.6, -0.8]), 'smooth')
    R.c.k(t_grab, knob_at(0, 0) + GRIP, 'out')
    for tt in np.arange(t_grab + 0.04, t_rel + 0.001, 0.04):
        R.c.k(round(float(tt), 3), knob_at(lift_at(tt), pull_at(tt)) + GRIP, 'lin')
    R.c.k(t_rel + 0.3, RIGHT_REST, 'smooth')
    R.aim(t_grab - 0.15, DR0).aim(t_grab, DR_BOLT, -20).aim(t_up, unit((-0.65, -0.35, 0.67)), -35).aim(t_back, unit((-0.6, -0.3, 0.74)), -35)
    R.aim(t_fwd, unit((-0.62, -0.35, 0.7)), -35).aim(t_down, DR_BOLT, -20).aim(t_rel + 0.3, DR0, 0)

def reload(name='reload_empty'):
    L = 2.4
    a = new(name, L)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    # 12/11 사용자: 어깨에 견착한 채로 총을 살짝 비틀고(왼쪽으로 기울임) 오른손으로 노리쇠 — 총을 내리거나 크게 돌리지 않음
    r.k(0.12, (-0.8, -1.5, 4.0)).k(0.32, (-2.2, -2.8, 11.0), 'out').k(0.5, (-1.6, -3.4, 12.5)).k(0.62, (-1.2, -3.0, 11.0))
    r.k(0.85, (-1.8, -2.2, 9.0)).k(1.3, (-2.0, -2.4, 9.5)).k(1.62, (-1.0, -3.2, 12.0)).k(1.78, (-1.8, -2.6, 10.5)).k(2.1, (-0.4, -0.4, 1.5)).k(L, (0, 0, 0))
    p.k(0.12, (-0.1, 0.05, 0.15)).k(0.5, (-0.3, 0.15, 0.55)).k(0.62, (-0.25, 0.1, 0.35)).k(1.3, (-0.3, 0.1, 0.3)).k(1.62, (-0.35, 0.15, 0.5))
    p.k(1.78, (-0.25, 0.1, 0.3)).k(2.1, (-0.05, 0, 0.05)).k(L, (0, 0, 0))
    # 12/11 사용자: 재장전 때 왼손은 움직이지 않음 — 왼손은 앞나무를 계속 받치고, 노리쇠 · 탄 넣기는 모두 오른손.
    # 0.18 쇠공 잡기 → 0.32 들기 → 0.5 당김(빈 탄피) → 오른손이 오른쪽 주머니에서 한 발 → 1.25 탄피 구멍에 엄지로 눌러 넣음
    # → 1.38 다시 쇠공 → 1.62 밀기 → 1.78 내림 → 2.05 손잡이로
    br = a.tr('bolt_rotate', 'rotation'); bp = a.tr('bolt', 'position')
    br.k(0.23, (0, 0, 0), 'lin').k(0.32, (0, 0, LIFT), 'out').k(1.66, (0, 0, LIFT), 'lin').k(1.78, (0, 0, 0), 'in')
    bp.k(0.32, (0, 0, 0), 'lin').k(0.5, (0, 0, PULL), 'out').k(1.44, (0, 0, PULL), 'lin').k(1.62, (0, 0, 0), 'in')
    Rh = a.hands['righthand']
    GRIP = np.array([-0.25, -0.15, 0.2])
    def knob_now(t): return knob_at(float(br.at(t)[2]), float(bp.at(t)[2])) + GRIP
    POUCH_R = RIGHT_REST + np.array([-2.2, -6.0, 3.0])         # 오른쪽 아래 (탄 주머니, 화면 밖)
    Rh.c.k(0.04, RIGHT_REST + np.array([-0.5, 0.6, -0.8]), 'smooth').k(0.18, knob_now(0.18), 'out')
    for tt in np.arange(0.22, 0.58, 0.04): Rh.c.k(round(float(tt), 3), knob_now(tt), 'lin')
    HELD_T = 0.95; IN_T = 1.25
    HOLD = PORT + np.array([-1.4, 1.0, 0.3])                      # 구멍 오른쪽 위 (손에 든 탄)
    PINCH = np.array([-0.35, -0.35, 0.3])                         # 엄지 · 검지로 탄을 쥔 손 위치 (탄 기준)
    Rh.c.k(0.68, POUCH_R, 'in').k(0.82, POUCH_R, 'lin').k(HELD_T + 0.1, HOLD + PINCH, 'out')
    Rh.c.k(IN_T - 0.06, PORT + np.array([-0.45, 0.35, 0.1]) + PINCH, 'smooth').k(IN_T, PORT + PINCH, 'snap')
    for tt in np.arange(1.38, 1.9, 0.04): Rh.c.k(round(float(tt), 3), knob_now(tt), 'smooth' if tt < 1.4 else 'lin')
    Rh.c.k(2.08, RIGHT_REST, 'smooth')
    Rh.aim(0.04, DR0).aim(0.18, DR_BOLT, -20).aim(0.32, unit((-0.65, -0.35, 0.67)), -35).aim(0.5, unit((-0.6, -0.3, 0.74)), -35)
    Rh.aim(0.7, unit((-0.3, -0.9, 0.3)), 0).aim(0.82, unit((-0.3, -0.9, 0.3)), 0).aim(HELD_T + 0.1, unit((-0.55, -0.55, 0.62)), -25).aim(IN_T, unit((-0.6, -0.45, 0.66)), -30)
    Rh.aim(1.38, unit((-0.6, -0.3, 0.74)), -35).aim(1.62, unit((-0.62, -0.35, 0.7)), -35).aim(1.78, DR_BOLT, -20).aim(2.08, DR0, 0)
    # 탄: 처음엔 없음(빈 약실) → 0.82 오른손에 쥐고 나타남 → 1.25 구멍에 눌러 넣음 → 노리쇠가 밀며 약실로
    bs = a.tr('bullet_in_barrel', 'scale'); bpz = a.tr('bullet_in_barrel', 'position')
    bs.k(0, (0, 0, 0), 'step').k(0.8, (0, 0, 0), 'lin').k(0.8001, (1, 1, 1), 'step')
    def bullet_off(pos): return tuple(pos - BUL0)
    bpz.k(0.8, bullet_off(POUCH_R - PINCH), 'step').k(HELD_T + 0.1, bullet_off(HOLD), 'out').k(IN_T - 0.06, bullet_off(PORT + np.array([-0.45, 0.35, 0.1])), 'smooth')
    bpz.k(IN_T, bullet_off(PORT), 'snap').k(1.46, bullet_off(PORT), 'lin').k(1.62, (0, 0, 0), 'in')
    c = a.tr('camera', 'rotation')
    c.k(0.25, (0.5, -0.3, -0.6)).k(0.45, (0, 0, 0))
    for t in (0.32, 0.5, IN_T, 1.62, 1.78):
        c.k(t, (0.5, 0.2, 0.6), 'snap').k(t + 0.1, (-0.2, 0, -0.25)).k(t + 0.2, (0, 0, 0))
    c.k(L - 0.25, (0.5, 0, 0.4)).k(L, (0, 0, 0))
    a.sounds.update({0.0: 'tacz:m700/m700_reload_raise', 0.3: 'tacz:kar98/kar98_reload_bolt_out', 0.62: 'tacz:kar98/kar98_reload_empty_shell_impact',
                     IN_T: 'tacz:kar98/kar98_reload_bullet_insert', 1.62: 'tacz:kar98/kar98_bolt_in', 2.05: 'tacz:m700/m700_reload_end'})
    return a

def inspect(empty=False):
    """왼쪽 면(새김 · 볼 받침) → 돌려 오른쪽 면(바퀴 칠) → 노리쇠를 살짝 열어 약실 확인 → 닫고 돌아옴."""
    L = 4.6
    a = new('inspect_empty' if empty else 'inspect', L)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.55, (6, -48, -24)).k(1.45, (8, -54, -27)).k(1.95, (2, 0, -4)).k(2.3, (-3, 16, 8)).k(3.9, (-4, 19, 9)).k(L, (0, 0, 0))
    p.k(0.55, (3.0, 0.6, -4.5)).k(1.45, (3.2, 0.8, -4.8)).k(1.95, (0.2, -0.6, -4.0)).k(2.3, (-1.2, 0.4, -2.2)).k(3.9, (-1.3, 0.5, -2.4)).k(L, (0, 0, 0))
    # 노리쇠 살짝 열어 약실 확인 (2.6 들기 · 2.8 반쯤 당김 · 3.35 밀기 · 3.5 내림)
    br = a.tr('bolt_rotate', 'rotation'); bp = a.tr('bolt', 'position')
    br.k(2.5, (0, 0, 0), 'lin').k(2.65, (0, 0, LIFT), 'out').k(3.38, (0, 0, LIFT), 'lin').k(3.52, (0, 0, 0), 'in')
    bp.k(2.65, (0, 0, 0), 'lin').k(2.85, (0, 0, PULL * 0.55), 'out').k(3.15, (0, 0, PULL * 0.55), 'lin').k(3.35, (0, 0, 0), 'in')
    R = a.hands['righthand']
    GRIP = np.array([-0.25, -0.15, 0.2])
    R.c.k(2.3, RIGHT_REST, 'lin').k(2.48, knob_at(0, 0) + GRIP, 'out')
    for tt in np.arange(2.52, 3.56, 0.04):
        R.c.k(round(float(tt), 3), knob_at(float(br.at(tt)[2]), float(bp.at(tt)[2])) + GRIP, 'lin')
    R.c.k(3.85, RIGHT_REST, 'smooth')
    R.aim(2.3, DR0).aim(2.48, DR_BOLT, -20).aim(2.65, unit((-0.65, -0.35, 0.67)), -35).aim(3.52, DR_BOLT, -20).aim(3.85, DR0, 0)
    Lh = a.hands['lefthand']
    Lh.c.k(0.3, LEFT_REST + np.array([0.3, 0.2, 2.0]), 'smooth').k(L - 0.4, LEFT_REST + np.array([0.3, 0.2, 2.0]), 'lin').k(L - 0.1, LEFT_REST, 'out')
    c = a.tr('camera', 'rotation')
    c.k(0.55, (0.5, -0.3, -0.6)).k(1.45, (0, 0, 0)).k(2.3, (-0.4, 0.4, 0.7)).k(2.65, (0.4, 0.2, 0.5), 'snap').k(2.8, (0, 0, 0)).k(3.52, (0.4, 0.1, 0.4), 'snap').k(3.7, (0, 0, 0)).k(L, (0, 0, 0))
    a.sounds.update({0.02: 'tacz:kar98/kar98_inspect_start', 1.95: 'tacz:kar98/kar98_inspect_rotate', 2.62: 'tacz:kar98/kar98_reload_bolt_out',
                     3.36: 'tacz:kar98/kar98_bolt_in', 4.1: 'tacz:kar98/kar98_inspect_end'})
    if empty:                                                   # 빈 약실: 탄 안 보임
        a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'step')
    return a

ALL = [static_idle, draw, put_away, shoot, lambda: reload('reload_empty'), lambda: reload('reload_tactical'), inspect, lambda: inspect(True)]
def build(): return [f() for f in ALL]
if __name__ == '__main__':
    out = {'format_version': '1.8.0', 'animations': {}}
    anims = build()
    for x in anims:
        e = x.export()
        if x.sounds:
            e['sound_effects'] = {f'{t:.4f}'.rstrip('0').rstrip('.') if t else '0.0': {'effect': s_} for t, s_ in sorted(x.sounds.items())}
        else: e.pop('sound_effects', None)
        out['animations'][x.name] = e
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pr7/pr7.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {x.name: x.length for x in anims})

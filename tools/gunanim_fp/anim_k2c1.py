"""K2C1 소총 1인칭 동작 (TaCZ) — 요구 #297.
손 방향 기준 = TaCZ M4A1 대기 자세의 손 회전 숫자(숫자만 참고, 파일 복사 없음). 소리는 TaCZ M4A1 소리 id 를 우리 시각에 맞춰 가리킴.
데이터: 재장전 feed 1.4 / 2.2 · cooldown 1.9 / 2.7, 꺼내기 0.45, 넣기 0.5, 750rpm(0.08초)."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from fpanim import Anim

S, Z0, Y0 = 0.5, 17.0, 9.5
def g(X, dy, Z=0.0): return np.array([Z * S, Y0 + dy * S, Z0 - X * S])      # 설계 cm (X 개머리 끝 0 → 앞, dy 총열 축 위+, Z 총의 왼쪽+)
def cm(v): return v * S

# ---------- 쉬는 자세: 오른손 = 권총 손잡이 위쪽, 왼손 = 총몸 덮개 아래 (앞쪽)
RIGHT_REST = g(34.0, -9.4, -1.0)
LEFT_REST = g(64.0, -4.3, 1.5)
REST = {'lefthand': ((-6, 19, 0), (96.9594, -29.1425, -146.85684), LEFT_REST),
        'righthand': ((6, 19, 0), (96.07, 8.95, -179.05), RIGHT_REST)}
DL0 = None; DR0 = None   # 아래에서 채움 (기준 팔 방향)

# ---------- 탄창 · 노리쇠
MAG_DROP = lambda d: np.array([0.0, -cm(d), -cm(d) * 0.18])          # 탄창 우물 축 (아래 · 살짝 앞)
MAG_GRIP = lambda d=0.0: g(47.6, -9.5, 1.45) + MAG_DROP(d)           # 탄창 왼쪽 면 가운데
MAG_SLAP = g(48.5, -16.6, 0.6)                                        # 탄창 바닥 손바닥
BOLT_REL = g(41.8, -1.6, 1.95)                                        # 왼쪽 노리쇠 멈치
PULL = cm(8.0)                                                        # 노리쇠 · 장전손잡이 뒤로 (8cm)
KNOB = g(48.3, 2.1, -3.6)                                             # 장전손잡이 끝 (오른쪽)

def new(name, length): return Anim(name, length, REST)
def _dirs():
    global DL0, DR0
    a = new('tmp', 0.1); DL0 = tuple(a.hands['lefthand'].d0); DR0 = tuple(a.hands['righthand'].d0)
_dirs()
from geolib import Rbed
def W2L(d, rot):   # 세계(화면) 기준 팔 방향 → 기울어진 총(부모) 기준
    v = np.asarray(d, float); v /= np.linalg.norm(v); return tuple(Rbed(rot).T @ v)
DR_KNOB = (-0.55, -0.55, 0.62)

def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    return a
def static_bolt_caught():
    a = new('static_bolt_caught', 0.1); a.loop = True
    a.tr('bolt', 'position').k(0, (0, 0, PULL), 'lin')
    a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin')
    return a

def shoot():
    a = new('shoot', 0.3); a.hands_on = False
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (2.6, -0.6, 1.8), 'snap').k(0.0667, (-0.6, 0.3, -0.6), 'smooth').k(0.1333, (0.3, -0.1, -0.8)).k(0.2, (0, 0, -0.3)).k(0.3, (0, 0, 0))
    p.k(0.0333, (0.05, -0.1, 1.25), 'snap').k(0.0667, (0.02, -0.18, 0.7)).k(0.1333, (0, -0.03, -0.15)).k(0.2, (0, -0.02, 0)).k(0.3, (0, 0, 0))
    a.tr('bolt', 'position').k(0.0333, (0, 0, PULL), 'snap').k(0.0667, (0, 0, 0), 'in')
    a.tr('camera', 'rotation').k(0.0333, (0.45, 0.1, 0.6), 'snap').k(0.0667, (-0.2, -0.05, -0.35)).k(0.1, (0.1, 0, 0.25)).k(0.1667, (0, 0, 0.05)).k(0.2333, (0, 0, 0))
    return a

def draw():
    a = new('draw', 0.7)
    a.tr('root', 'rotation').k(0, (-34, 18, 26), 'lin').k(0.42, (3, -2, -3), 'out').k(0.7, (0, 0, 0), 'smooth')
    a.tr('root', 'position').k(0, (-2.5, -12, 6), 'lin').k(0.42, (0, 0.3, -0.3), 'out').k(0.7, (0, 0, 0), 'smooth')
    a.tr('camera', 'rotation').k(0, (0, 0, 0)).k(0.28, (-0.6, 0.3, 0.6)).k(0.5, (0.2, 0, -0.2)).k(0.7, (0, 0, 0))
    L = a.hands['lefthand']
    L.c.k(0, LEFT_REST + (2.5, -6.0, 5.0), 'lin').k(0.22, LEFT_REST + (2.5, -6.0, 5.0)).k(0.55, LEFT_REST, 'out')
    L.aim(0, DL_DOWN, 0, 'lin').aim(0.22, DL_DOWN).aim(0.55, DL0, 0, 'out')
    return a

def put_away():
    a = new('put_away', 0.4333)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.4333, (-36, 18, 28), 'in')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.4333, (-2.5, -13, 6), 'in')
    L = a.hands['lefthand']
    L.c.k(0.12, LEFT_REST + (2.5, -6.0, 5.0), 'in'); L.aim(0.12, DL_DOWN, 0, 'in')
    return a

# ---------- 재장전: 총을 오른쪽으로 살짝 눕혀 탄창(왼쪽 면)이 보이게
TILT = (-22, -12, -34); TILT_P = (-1.0, 1.5, -0.2)   # TaCZ 소총 재장전 비율 (총구 들고 오른쪽으로 굴림)
TILT9 = tuple(v * 0.9 for v in TILT)
DL_MAG = W2L((0.35, -0.85, 0.45), TILT9); DL_DOWN = W2L((0.3, -0.94, 0.2), TILT9); DL_SLAP = W2L((0.25, -0.9, 0.35), TILT9)
DL_REL = W2L((0.3, -0.9, 0.3), (TILT[0] * 0.5, TILT[1] * 0.5, TILT[2] * 0.5))
def tilt(a, t_in, t_hold, t_out, t_end, rot=TILT, pos=TILT_P):
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(t_in, rot).k(t_hold, tuple(v * 0.9 for v in rot)).k(t_out, tuple(v * 0.25 for v in rot)).k(t_end, (0, 0, 0))
    p.k(t_in, pos).k(t_hold, tuple(v * 0.9 for v in pos)).k(t_out, tuple(v * 0.2 for v in pos)).k(t_end, (0, 0, 0))

def _mag_swap(a, L, M, t0, drop=False):
    """t0: 탄창 잡기 시작. 반환: 새 탄창 꽂힌 시각."""
    L.c.k(t0, MAG_GRIP(), 'smooth').k(t0 + 0.1, MAG_GRIP(), 'lin')
    L.aim(t0, DL_MAG)
    if drop:   # 빈 탄창: 멈치 누르면 떨어짐 → 왼손은 주머니로
        M.k(t0 - 0.12, (0, 0, 0), 'lin').k(t0 + 0.05, tuple(MAG_DROP(4.0)), 'in').k(t0 + 0.25, tuple(MAG_DROP(40.0) + (0.5, 0, 1.0)), 'in')
        L.c.k(t0, MAG_GRIP() + (0.5, -2.0, 0.4), 'smooth').k(t0 + 0.1, MAG_GRIP() + (0.5, -2.0, 0.4), 'lin')
    else:      # 남은 탄창: 잡아 빼서 아래로
        M.k(t0 + 0.1, (0, 0, 0), 'lin').k(t0 + 0.22, tuple(MAG_DROP(9.0)), 'snap')
        L.c.k(t0 + 0.22, MAG_GRIP(9.0), 'snap')
    t1 = t0 + 0.42   # 아래로 (주머니)
    POCKET = MAG_GRIP(20.0) + (2.5, -8.0, 3.5)
    L.c.k(t1, POCKET, 'in').k(t1 + 0.1, POCKET, 'lin'); L.aim(t1, DL_DOWN, 0, 'in')
    if not drop: M.k(t1, tuple(MAG_DROP(20.0) + (2.5, -8.0, 3.5)), 'in')
    MS = a.tr('mag_and_bullet', 'scale')
    tv = (t1 + 0.05) if not drop else (t0 + 0.26)
    MS.k(tv, (1, 1, 1), 'lin').k(tv + 0.01, (0, 0, 0), 'step').k(t1 + 0.09, (0, 0, 0), 'lin').k(t1 + 0.1, (1, 1, 1), 'step')
    M.k(t1 + 0.1, tuple(MAG_DROP(20.0) + (2.5, -8.0, 3.5)), 'step')
    t2 = t1 + 0.38   # 새 탄창 우물 입구로
    L.c.k(t2, MAG_GRIP(6.0), 'out').k(t2 + 0.06, MAG_GRIP(5.5), 'lin'); L.aim(t2, DL_MAG)
    M.k(t2, tuple(MAG_DROP(6.0)), 'out').k(t2 + 0.06, tuple(MAG_DROP(5.5)), 'lin')
    t3 = t2 + 0.12   # 밀어 넣음
    L.c.k(t3, MAG_GRIP(0.0), 'snap'); M.k(t3, (0, 0, 0), 'snap')
    L.c.k(t3 + 0.07, MAG_SLAP, 'smooth').k(t3 + 0.11, MAG_SLAP + (0, 0.25, 0), 'snap').k(t3 + 0.18, MAG_SLAP + (0.2, -0.3, 0)); L.aim(t3 + 0.07, DL_SLAP).aim(t3 + 0.18, DL_SLAP)
    M.k(t3 + 0.11, (0, cm(0.4), 0), 'snap').k(t3 + 0.16, (0, 0, 0))
    a.tr('camera', 'rotation').k(t3, (0.2, 0, -0.3)).k(t3 + 0.11, (-0.4, 0.1, 0.6), 'snap').k(t3 + 0.25, (0, 0, 0))
    return t3

def reload_tactical():
    a = new('reload_tactical', 1.95)
    tilt(a, 0.25, 1.25, 1.55, 1.9)
    L = a.hands['lefthand']; M = a.tr('mag_and_bullet', 'position')
    L.c.k(0.05, LEFT_REST + (0.2, -0.5, 0.3), 'smooth')
    t3 = _mag_swap(a, L, M, 0.22)
    L.c.k(1.5, LEFT_REST, 'smooth'); L.aim(1.5, DL0)
    a.tr('camera', 'rotation').k(0.25, (0.5, -0.3, -0.7)).k(0.44, (0.25, 0.2, 0.6), 'snap').k(0.6, (0, 0, -0.2))
    a.sounds = {0.0: 'tacz:m4a1/m4a1_reload_tactical_start', 0.34: 'tacz:m4a1/m4a1_reload_tactical_magout',
                round(t3 - 0.05, 3): 'tacz:m4a1/m4a1_reload_tactical_magin', round(t3 + 0.1, 3): 'tacz:m4a1/m4a1_reload_tactical_maghit',
                1.55: 'tacz:m4a1/m4a1_reload_tactical_end'}
    return a

def reload_empty():
    a = new('reload_empty', 2.7)
    tilt(a, 0.22, 1.35, 1.95, 2.55)
    L = a.hands['lefthand']; M = a.tr('mag_and_bullet', 'position')
    a.tr('mag_release', 'position').k(0.18, (0, 0, 0), 'lin').k(0.22, (cm(0.25), 0, 0), 'snap').k(0.4, (cm(0.25), 0, 0), 'lin').k(0.45, (0, 0, 0))   # 오른손 검지로 멈치
    t3 = _mag_swap(a, L, M, 0.22, drop=True)
    # 왼손 엄지로 노리쇠 멈치 누름 → 노리쇠 앞으로 철컥
    tr_ = t3 + 0.5
    L.c.k(tr_ - 0.22, BOLT_REL + (0.6, -0.3, 0.6), 'smooth').k(tr_ - 0.06, BOLT_REL + (0.25, 0, 0), 'smooth').k(tr_, BOLT_REL, 'snap').k(tr_ + 0.1, BOLT_REL + (0.4, -0.2, 0.2))
    L.aim(tr_ - 0.22, DL_REL).aim(tr_ + 0.1, DL_REL)
    L.c.k(tr_ + 0.45, LEFT_REST, 'smooth'); L.aim(tr_ + 0.45, DL0)
    a.tr('bolt', 'position').k(0, (0, 0, PULL), 'lin').k(tr_, (0, 0, PULL), 'lin').k(tr_ + 0.05, (0, 0, 0), 'in')
    a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin').k(tr_ + 0.04, (0, 0, 0), 'lin').k(tr_ + 0.05, (1, 1, 1), 'step')
    a.tr('root', 'position').k(tr_ + 0.05, (TILT_P[0] * 0.6, TILT_P[1] * 0.6, TILT_P[2] * 0.6 + 0.5), 'snap')
    a.tr('camera', 'rotation').k(0.25, (0.5, -0.3, -0.7)).k(0.6, (0, 0, -0.2)).k(tr_, (0, 0, 0)).k(tr_ + 0.05, (0.6, 0.2, -0.9), 'snap').k(tr_ + 0.25, (0, 0, 0))
    a.sounds = {0.0: 'tacz:m4a1/m4a1_reload_empty_raise', 0.2: 'tacz:m4a1/m4a1_reload_empty_magout',
                round(t3 - 0.05, 3): 'tacz:m4a1/m4a1_reload_empty_magin', round(t3 + 0.1, 3): 'tacz:m4a1/m4a1_reload_empty_maghit',
                round(tr_ - 0.02, 3): 'tacz:m4a1/m4a1_reload_empty_charge', 2.3: 'tacz:m4a1/m4a1_reload_empty_end'}
    a.feed = tr_ + 0.05
    return a

def inspect(empty=False):
    L_ = 5.0 if not empty else 5.6
    a = new('inspect_empty' if empty else 'inspect', L_)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    # 1) 왼쪽 면 (탄창 · 노리쇠 멈치 · 조정간)  2) 탄창 살짝 빼서 확인  3) 오른쪽 면 (장전손잡이 · 배출구)  4) 위로 들어 총구 쪽 보고 돌아옴
    r.k(0.6, (8, -38, -34)).k(1.2, (10, -42, -38)).k(1.27, (12, -42, -36), 'snap').k(1.4, (9, -40, -38))
    T3 = 3.0
    r.k(T3 - 0.5, (8, -40, -36)).k(T3 - 0.1, (-2, -14, 8)).k(T3 + 0.3, (-10, 10, 56)).k(T3 + 1.0, (-12, 12, 60))
    end = L_ - 0.35
    r.k(end - 0.55, (6, 4, 6)).k(end, (0, 0, 0))
    p.k(0.6, (2.0, 1.2, -2.4)).k(T3 - 0.5, (2.2, 1.3, -2.5)).k(T3 - 0.1, (1.0, 1.6, -1.8)).k(T3 + 0.3, (0, 2.0, -1.0)).k(T3 + 1.0, (0, 2.1, -1.1)).k(end - 0.55, (0.2, 0.6, -0.6)).k(end, (0, 0, 0))
    L = a.hands['lefthand']; M = a.tr('mag_and_bullet', 'position')
    t_out = 1.6; t_in = 2.45
    L.c.k(t_out - 0.3, MAG_GRIP(), 'smooth').k(t_out, MAG_GRIP(), 'lin').k(t_out + 0.15, MAG_GRIP(5.0), 'snap').k(t_in - 0.2, MAG_GRIP(5.5), 'smooth').k(t_in, MAG_GRIP(0.0), 'snap')
    L.c.k(t_in + 0.07, MAG_SLAP, 'smooth').k(t_in + 0.4, LEFT_REST, 'smooth')
    L.aim(t_out - 0.3, DL_MAG).aim(t_in - 0.2, DL_MAG).aim(t_in + 0.07, DL_SLAP).aim(t_in + 0.4, DL0)
    M.k(t_out, (0, 0, 0), 'lin').k(t_out + 0.15, tuple(MAG_DROP(5.0)), 'snap').k(t_in - 0.2, tuple(MAG_DROP(5.5)), 'smooth').k(t_in, (0, 0, 0), 'snap')
    R = a.hands['righthand']; ROLL2 = (-11, 11, 58)
    DR_R2 = W2L((-0.25, -0.92, 0.3), ROLL2)
    R.aim(T3 - 0.1, DR0).aim(T3 + 0.3, DR_R2).aim(end - 0.55, DR_R2).aim(end, DR0)
    sounds = {0.0: 'tacz:m4a1/m4a1_inspect_lift', 1.25: 'tacz:m4a1/m4a1_inspect_empty_rattle', 1.62: 'tacz:m4a1/m4a1_inspect_magout',
              2.42: 'tacz:m4a1/m4a1_inspect_magin', 2.75: 'tacz:m4a1/m4a1_inspect_rotate', round(end - 0.4, 3): 'tacz:m4a1/m4a1_inspect_end'}
    if empty:   # 빈 총: 장전손잡이를 살짝 당겨 약실 확인 (노리쇠는 이미 뒤) → 놓음
        B = a.tr('bolt', 'position'); DRK = W2L((-0.35, -0.85, 0.4), ROLL2)
        B.k(0, (0, 0, PULL), 'lin').k(3.55, (0, 0, PULL), 'lin').k(3.65, (0, 0, PULL + cm(0.8)), 'out').k(4.2, (0, 0, PULL + cm(0.8)), 'lin').k(4.26, (0, 0, PULL), 'in')
        a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin')
        K = KNOB + np.array([0, 0, PULL])
        R.c.k(3.25, RIGHT_REST, 'lin').k(3.5, K, 'smooth').k(3.65, K + (0, 0, cm(0.8)), 'out').k(4.2, K + (0, 0, cm(0.8)), 'lin').k(4.28, K, 'in').k(4.65, RIGHT_REST, 'smooth')
        R.aim(3.5, DRK).aim(4.28, DRK, 0, 'lin').aim(4.65, DR_R2)
        sounds[3.6] = 'tacz:m4a1/m4a1_inspect_empty_rackcheck'; sounds[4.25] = 'tacz:m4a1/m4a1_inspect_rackrelase'
    a.sounds = sounds
    a.tr('camera', 'rotation').k(0.6, (0.6, -0.3, -0.6)).k(1.27, (0.2, 0.2, 0.5), 'snap').k(1.4, (0, 0, 0)).k(t_out + 0.15, (0.3, 0.2, 0.5), 'snap').k(t_out + 0.3, (0, 0, 0)).k(T3 + 0.3, (-0.4, 0.4, 0.8)).k(end, (0, 0, 0))
    return a

ALL = [static_idle, static_bolt_caught, draw, put_away, shoot, reload_tactical, reload_empty, inspect, lambda: inspect(True)]
def build():
    return [f() for f in ALL]
if __name__ == '__main__':
    anims = build()
    out = {'format_version': '1.8.0', 'animations': {}}
    for a in anims:
        out['animations'][a.name] = a.export()
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/k2c1a/k2c1.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {a.name: round(a.length, 3) for a in anims})

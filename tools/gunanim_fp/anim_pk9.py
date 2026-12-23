"""철관 카빈 PK-9 1인칭 동작 (TaCZ) — 2차 모델(pk9v2.py, 요구 #282)에 맞춘 손 자리. 소리는 TaCZ 기본 UZI 소리를 쓰므로 소리 신호 시각에 맞춤."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from fpanim import Anim, Track

S, Z0, Y0, YB = 0.47, 24.25, 10.75, 13.0
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
def cm(v): return v * S
PULL = cm(39.6 - 28.6)          # 장전손잡이 뒤로 당긴 거리 (geo) — 2차 홈 27.5~40.8
# 손 기준 (MP5 기본 자세에서 가져온 손 방향) + 쉬는 자세 닿는 점
RIGHT_REST = np.array([-0.5, 7.65, 9.7])      # 각목 손잡이 가운데 (2차: X 32.2, 15° 누움)
LEFT_REST = np.array([1.9, 9.46, g(55.5, 0)[2]]) # 방열 덮개(Ø3.0) 아래 왼쪽
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
# 자주 쓰는 손 자리
MAG_END = lambda out=0.0: np.array([cm(9.3 + out) + 0.35, 11.75, g(38.8, 0)[2]])    # 탄창 위 (잡는 곳) — 2차 20발 탄창
MAG_SLAP = np.array([cm(16.8) + 0.5, 10.75, g(38.8, 0)[2] + 0.2])                 # 탄창 바닥 손바닥
DL0 = (0.2845, -0.4332, 0.8552); DR0 = (-0.1564, -0.1032, 0.9823)
DL_MAG = (0.5, -0.82, 0.28); DL_DOWN = (0.25, -0.95, 0.15); DL_SLAP = (0.62, -0.72, 0.3); DR_KNOB = (-0.5, -0.6, 0.62)
KNOB = np.array([-cm(3.4) - 0.45, 10.75 + cm(0.5), g(39.6, 0)[2]])                # 장전손잡이(볼트 머리) 오른쪽

def new(name, length): return Anim(name, length, REST)

def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    return a
def static_bolt_caught():
    a = new('static_bolt_caught', 0.1); a.loop = True
    a.tr('pull', 'position').k(0, (0, 0, PULL), 'lin'); a.tr('bolt', 'position').k(0, (0, 0, PULL), 'lin')
    a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin')
    return a

def shoot():
    a = new('shoot', 0.3667); a.hands_on = False   # TaCZ 가 사격 동작을 대기 자세 위에 더함 → 손 키 넣으면 팔이 휘적거림
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (4.4, -1.6, 5.8), 'snap').k(0.0667, (-1.2, 0.7, -1.4), 'smooth').k(0.1333, (0.4, -0.3, -2.4)).k(0.2333, (0, 0, -1.4)).k(0.3667, (0, 0, 0))
    p.k(0.0333, (0.2, -0.2, 1.9), 'snap').k(0.0667, (0.05, -0.35, 1.3)).k(0.1333, (0, -0.05, -0.3)).k(0.2333, (0, -0.06, -0.05)).k(0.3667, (0, 0, 0))
    a.tr('pull', 'position').k(0.0333, (0, 0, PULL), 'snap').k(0.0667, (0, 0, 0), 'in')
    a.tr('bolt', 'position').k(0.0333, (0, 0, PULL), 'snap').k(0.0667, (0, 0, 0), 'in')
    a.tr('camera', 'rotation').k(0.0333, (0.7, 0.2, 1.2), 'snap').k(0.0667, (-0.35, -0.1, -0.7)).k(0.1, (0.2, 0, 0.55)).k(0.1667, (0, 0, 0.1)).k(0.2333, (0, 0, 0))
    return a

def draw():
    a = new('draw', 0.6)
    a.tr('root', 'rotation').k(0, (-38, 22, 30), 'lin').k(0.38, (3, -2, -3), 'out').k(0.6, (0, 0, 0), 'smooth')
    a.tr('root', 'position').k(0, (-3, -11, 5), 'lin').k(0.38, (0, 0.3, -0.3), 'out').k(0.6, (0, 0, 0), 'smooth')
    a.tr('camera', 'rotation').k(0, (0, 0, 0)).k(0.25, (-0.6, 0.3, 0.6)).k(0.45, (0.2, 0, -0.2)).k(0.6, (0, 0, 0))
    # 왼손은 늦게 덮개를 잡으러 옴
    L = a.hands['lefthand']
    L.c.k(0, LEFT_REST + (2.5, -5.5, 4.0), 'lin').k(0.2, LEFT_REST + (2.5, -5.5, 4.0)).k(0.5, LEFT_REST, 'out')
    L.aim(0, DL_DOWN, 0, 'lin').aim(0.2, DL_DOWN).aim(0.5, DL0, 0, 'out')
    return a

def put_away():
    a = new('put_away', 0.4333)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.4333, (-40, 20, 32), 'in')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.4333, (-3, -12, 5), 'in')
    L = a.hands['lefthand']
    L.c.k(0.12, LEFT_REST + (2.5, -5.5, 4.0), 'in'); L.aim(0.12, DL_DOWN, 0, 'in')
    return a

# ---------- 재장전 공통: 총을 오른쪽으로 눕혀 왼쪽(탄창) 면이 보이게
TILT = (6, -14, -24)          # 쏠림 (위로 · 오른쪽 · 시계 방향으로 굴림)
TILT_P = (1.2, 1.0, -0.6)
def tilt(a, t_in, t_hold, t_out, t_end, rot=TILT, pos=TILT_P):
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(t_in, rot).k(t_hold, tuple(v * 0.9 for v in rot)).k(t_out, tuple(v * 0.25 for v in rot)).k(t_end, (0, 0, 0))
    p.k(t_in, pos).k(t_hold, tuple(v * 0.9 for v in pos)).k(t_out, tuple(v * 0.2 for v in pos)).k(t_end, (0, 0, 0))

def reload_tactical():
    a = new('reload_tactical', 2.1333)
    a.sounds = {0.0333: 'raise', 0.2333: 'tilt', 0.5: 'magout', 0.9333: 'magin', 1.3333: 'end'}
    tilt(a, 0.3, 1.1, 1.45, 1.85)
    L = a.hands['lefthand']; M = a.tr('mag_and_bullet', 'position')
    # 왼손: 덮개 → 탄창 위 (0.1~0.42) → 잡아 뺌 (0.5~0.62) → 아래로 (0.62~0.8) → 새 탄창 들고 옴 (0.8~0.9) → 꽂음 0.93 → 손바닥으로 침 1.0 → 덮개로 1.35
    L.c.k(0.1, LEFT_REST + (0.3, -0.6, 0.4), 'smooth').k(0.42, MAG_END(), 'smooth').k(0.5, MAG_END(), 'lin')
    L.c.k(0.62, MAG_END(10.0), 'snap').k(0.8, MAG_END(14.0) + (2.0, -9.0, 3.0), 'in').k(0.86, MAG_END(14.0) + (2.0, -9.0, 3.0), 'lin')
    L.c.k(0.92, MAG_END(6.0), 'out').k(0.96, MAG_END(0.3), 'snap').k(1.02, MAG_SLAP, 'smooth').k(1.06, MAG_SLAP + (0.25, 0, 0), 'snap').k(1.12, MAG_SLAP + (0.6, 0, 0)).k(1.4, LEFT_REST, 'smooth')
    L.aim(0.42, DL_MAG).aim(0.62, DL_MAG).aim(0.8, DL_DOWN, 0, 'in').aim(0.92, DL_MAG).aim(1.02, DL_SLAP).aim(1.12, DL_SLAP).aim(1.4, DL0)
    M.k(0.5, (0, 0, 0), 'lin').k(0.62, (cm(10.0), 0, 0), 'snap').k(0.8, (cm(14.0) + 2.0, -9.0, 3.0), 'in').k(0.86, (cm(14.0) + 2.0, -9.0, 3.0), 'lin')
    M.k(0.92, (cm(6.0), 0, 0), 'out').k(0.96, (cm(0.3), 0, 0), 'snap').k(1.06, (0, 0, 0), 'snap')
    a.tr('camera', 'rotation').k(0.3, (0.5, -0.4, -0.8)).k(0.62, (0.2, 0.2, 0.6), 'snap').k(0.7, (0.3, -0.2, -0.6)).k(0.96, (0.2, 0, -0.2)).k(1.06, (-0.4, 0.1, 0.7), 'snap').k(1.2, (0, 0, 0)).k(1.85, (0, 0, 0))
    a.tr('root', 'position').k(1.06, (TILT_P[0] * 0.9 + 0.25, TILT_P[1] * 0.9 - 0.15, TILT_P[2] * 0.9), 'snap')
    # 사제총답게 느긋하게: TaCZ RPK 재장전 소리 시각(탄창 빼기 0.53 · 꽂기 1.8 · 끝 2.57)에 맞춰 늘림
    a.warp([(0, 0), (0.3, 0.35), (0.5, 0.53), (0.62, 0.7), (0.8, 1.2), (0.92, 1.62), (0.96, 1.8), (1.06, 1.95), (1.4, 2.45), (1.85, 2.9), (2.1333, 3.2)], 3.2)
    a.sounds = {0.5333: 'tacz:rpk/rpk_reload_tactical_magdown', 1.2667: 'tacz:ak47/ak47_reload_mvt', 1.8: 'tacz:rpk/rpk_reload_tactical_magin', 2.5667: 'tacz:rpk/rpk_reload_tactical_end'}
    return a

def reload_empty():
    a = new('reload_empty', 3.0667)
    a.sounds = {0.0: 'raise', 0.2333: 'magout', 0.9333: 'rattle', 0.9667: 'drop', 1.3: 'tilt', 1.8333: 'charge', 2.3333: 'end'}
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.2, TILT).k(1.05, tuple(v * 0.9 for v in TILT)).k(1.4, (2, 4, 16)).k(1.8, (2, 5, 20)).k(2.25, (2, 5, 20)).k(2.45, (1, 2, 6)).k(2.75, (0, 0, 0))
    p.k(0.2, TILT_P).k(1.05, tuple(v * 0.9 for v in TILT_P)).k(1.4, (-0.3, -0.4, -0.3)).k(1.8, (-0.4, -0.5, -0.4)).k(1.9, (-0.4, -0.5, 0.3), 'snap').k(2.25, (-0.4, -0.5, -0.2)).k(2.45, (-0.2, 0.2, -0.1)).k(2.75, (0, 0, 0))
    L = a.hands['lefthand']; M = a.tr('mag_and_bullet', 'position'); MS = a.tr('mag_and_bullet', 'scale')
    # 빈 탄창: 잡아 빼서 아래로 던짐 → 새 탄창
    L.c.k(0.1, MAG_END(), 'smooth').k(0.23, MAG_END(), 'lin').k(0.34, MAG_END(11.0), 'snap').k(0.5, MAG_END(16.0) + (2.5, -10.0, 3.0), 'in')
    L.c.k(0.62, MAG_END(14.0) + (2.0, -9.0, 3.0), 'lin').k(0.86, MAG_END(6.0), 'out').k(0.93, MAG_END(0.3), 'snap').k(1.0, MAG_SLAP, 'smooth').k(1.04, MAG_SLAP + (0.25, 0, 0), 'snap').k(1.1, MAG_SLAP + (0.6, 0, 0)).k(1.4, LEFT_REST, 'smooth')
    L.aim(0.1, DL_MAG).aim(0.34, DL_MAG).aim(0.5, DL_DOWN, 0, 'in').aim(0.62, DL_DOWN).aim(0.86, DL_MAG).aim(1.0, DL_SLAP).aim(1.1, DL_SLAP).aim(1.4, DL0)
    M.k(0.23, (0, 0, 0), 'lin').k(0.34, (cm(11.0), 0, 0), 'snap').k(0.5, (cm(16.0) + 2.5, -10.0, 3.0), 'in').k(0.62, (cm(14.0) + 2.0, -9.0, 3.0), 'lin')
    M.k(0.86, (cm(6.0), 0, 0), 'out').k(0.93, (cm(0.3), 0, 0), 'snap').k(1.04, (0, 0, 0), 'snap')
    MS.k(0.5, (1, 1, 1), 'lin').k(0.51, (0, 0, 0), 'step').k(0.6, (0, 0, 0), 'lin').k(0.61, (1, 1, 1), 'step')
    # 빈 상태: 장전손잡이 · 노리쇠가 뒤에 걸려 있음 → 오른손이 당겼다 놓음
    a.tr('pull', 'position').k(0, (0, 0, PULL), 'lin').k(1.9, (0, 0, PULL), 'lin').k(1.95, (0, 0, PULL + cm(0.8)), 'out').k(2.2, (0, 0, PULL + cm(0.8)), 'lin').k(2.25, (0, 0, 0), 'in')
    a.tr('bolt', 'position').k(0, (0, 0, PULL), 'lin').k(1.95, (0, 0, PULL + cm(0.8)), 'out').k(2.2, (0, 0, PULL + cm(0.8)), 'lin').k(2.25, (0, 0, 0), 'in')
    a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin').k(2.2, (0, 0, 0), 'lin').k(2.21, (1, 1, 1), 'step')
    R = a.hands['righthand']
    R.c.k(1.45, RIGHT_REST, 'lin').k(1.75, KNOB + np.array([0, 0, PULL]), 'smooth').k(1.82, KNOB + np.array([0, 0, PULL]), 'lin').k(1.95, KNOB + np.array([0, 0, PULL + cm(0.8)]), 'out')
    R.c.k(2.2, KNOB + np.array([0, 0, PULL + cm(0.8)]), 'lin').k(2.28, KNOB + np.array([-0.6, 0.2, PULL + cm(2.0)]), 'snap').k(2.55, RIGHT_REST, 'smooth')
    R.aim(1.45, DR0, 0, 'lin').aim(1.75, DR_KNOB).aim(2.2, DR_KNOB, 0, 'lin').aim(2.28, DR_KNOB, 0, 'snap').aim(2.55, DR0)
    a.tr('camera', 'rotation').k(0.34, (0.3, 0.3, 0.8), 'snap').k(0.5, (-0.2, -0.2, -0.4)).k(0.93, (0.2, 0, -0.3)).k(1.04, (-0.4, 0.1, 0.7), 'snap').k(1.2, (0, 0, 0)).k(1.95, (0.5, 0.2, -0.9), 'snap').k(2.1, (0, 0, 0)).k(2.25, (-0.5, -0.1, 0.7), 'snap').k(2.45, (0, 0, 0))
    # RPK 소리 시각: 탄창 빼기 0.3 · 빈 탄창 떨어짐 1.03 · 꽂기 1.73 · 장전손잡이 2.67 · 끝 3.17
    a.warp([(0, 0), (0.23, 0.3), (0.34, 0.42), (0.5, 0.85), (0.62, 1.15), (0.86, 1.55), (0.93, 1.73), (1.04, 1.88), (1.4, 2.2), (1.82, 2.55), (1.95, 2.7), (2.2, 2.85), (2.25, 2.9), (2.55, 3.3), (2.75, 3.6), (3.0667, 4.0333)], 4.0333)
    a.sounds = {0.3: 'tacz:rpk/rpk_reload_tactical_magdown', 1.0333: 'tacz:mag_drop_sound/mag_drup_large_drum_dirt', 1.7333: 'tacz:rpk/rpk_reload_tactical_magin', 2.6667: 'tacz:rpk/rpk_reload_empty_charge', 3.1667: 'tacz:rpk/rpk_reload_empty_end'}
    return a

def inspect(empty=False):
    L_ = 6.6 if empty else 5.1
    a = new('inspect_empty' if empty else 'inspect', L_)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    # 1) 왼쪽 면 보기 (탄창 · '09' · 녹)  2) 탄창 살짝 빼서 확인 → 다시  3) 오른쪽 면 (배출구 · 테이프)  4) 돌아옴
    r.k(0.6, (8, -42, -38)).k(1.1, (10, -46, -42)).k(1.17, (12, -46, -40), 'snap').k(1.3, (9, -44, -42))
    T3 = 3.3 if not empty else 3.1
    r.k(T3 - 0.6, (8, -44, -40)).k(T3 + 0.2, (-4, 34, 30)).k(T3 + 1.0, (-6, 38, 34))
    end = 4.6 if not empty else 6.1
    r.k(end, (0, 0, 0))
    p.k(0.6, (2.0, 1.2, -2.5)).k(T3 - 0.6, (2.2, 1.3, -2.6)).k(T3 + 0.2, (-0.8, 1.2, -2.0)).k(T3 + 1.0, (-1.0, 1.3, -2.2)).k(end, (0, 0, 0))
    L = a.hands['lefthand']; M = a.tr('mag_and_bullet', 'position')
    t_out = 1.5667; t_in = 2.6333 if not empty else 5.4667
    L.c.k(t_out - 0.3, MAG_END(), 'smooth').k(t_out, MAG_END(), 'lin').k(t_out + 0.15, MAG_END(5.0), 'snap').k(t_in - 0.2, MAG_END(5.5), 'smooth').k(t_in, MAG_END(0.3), 'snap').k(t_in + 0.06, MAG_SLAP, 'smooth').k(t_in + 0.35, LEFT_REST, 'smooth')
    L.aim(t_out - 0.3, DL_MAG).aim(t_in - 0.2, DL_MAG).aim(t_in + 0.06, DL_SLAP).aim(t_in + 0.35, DL0)
    M.k(t_out, (0, 0, 0), 'lin').k(t_out + 0.15, (cm(5.0), 0, 0), 'snap').k(t_in - 0.2, (cm(5.5), 0, 0), 'smooth').k(t_in, (cm(0.3), 0, 0), 'snap').k(t_in + 0.08, (0, 0, 0), 'snap')
    if empty:
        a.tr('pull', 'position').k(0, (0, 0, PULL), 'lin').k(3.87, (0, 0, PULL), 'lin').k(3.95, (0, 0, PULL + cm(0.8)), 'out').k(4.55, (0, 0, PULL + cm(0.8)), 'lin').k(4.6, (0, 0, PULL), 'in')
        a.tr('bolt', 'position').k(0, (0, 0, PULL), 'lin').k(3.95, (0, 0, PULL + cm(0.8)), 'out').k(4.55, (0, 0, PULL + cm(0.8)), 'lin').k(4.6, (0, 0, PULL), 'in')
        a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin')
        R = a.hands['righthand']
        R.c.k(3.5, RIGHT_REST, 'lin').k(3.8, KNOB + np.array([0, 0, PULL]), 'smooth').k(3.95, KNOB + np.array([0, 0, PULL + cm(0.8)]), 'out').k(4.55, KNOB + np.array([0, 0, PULL + cm(0.8)]), 'lin').k(4.62, KNOB + np.array([0, 0, PULL]), 'in').k(4.95, RIGHT_REST, 'smooth')
        R.aim(3.5, DR0, 0, 'lin').aim(3.8, DR_KNOB).aim(4.62, DR_KNOB, 0, 'lin').aim(4.95, DR0)
    a.tr('camera', 'rotation').k(0.6, (0.6, -0.3, -0.6)).k(1.17, (0.2, 0.2, 0.5), 'snap').k(1.3, (0, 0, 0)).k(t_out + 0.15, (0.3, 0.2, 0.5), 'snap').k(t_out + 0.3, (0, 0, 0)).k(T3 + 0.2, (-0.4, 0.4, 0.8)).k(end, (0, 0, 0))
    return a

ALL = [static_idle, static_bolt_caught, draw, put_away, shoot, reload_tactical, reload_empty, inspect, lambda: inspect(True)]
def build():
    return [f() for f in ALL]
if __name__ == '__main__':
    anims = build()
    out = {'format_version': '1.8.0', 'animations': {}}
    for a in anims:
        e = a.export()
        if not any(':' in str(v) for v in a.sounds.values()): e.pop('sound_effects', None)   # 이름표만 있는 건 안 넣음(통짜 소리 사용)
        out['animations'][a.name] = e
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pk9/pk9.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {a.name: a.length for a in anims})

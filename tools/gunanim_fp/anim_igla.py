"""9K38 이글라 1인칭 동작 (TaCZ, 요구 #273). 소리: 발사 · 재장전 = SBW 이글라, 꺼내기 · 넣기 · 살펴보기 = TaCZ RPG-7.
SBW 재장전 소리(4.4초): 0.5~1.02 BCU 돌려 뺌(1.02 큰 소리) · 3.36 새 BCU 끼움. 관 교체(1.5~2.85)는 소리 없음."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
# 손 (모델 좌표): 오른손 = 그립스톡 손잡이, 왼손 = BCU(전지 · 냉각 장치) 아래 (mag_and_lefthand 의 자식 → BCU 와 같이 움직임)
RIGHT_REST = np.array([-5.6, 0.6, -13.6])
LEFT_REST = np.array([-4.4, 4.6, -27.0])
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
DL0 = unit((0.3, -0.62, 0.72)); DR0 = unit((-0.25, -0.35, 0.9))
DL_DOWN = unit((0.3, -0.9, 0.3)); DL_TUBE = unit((0.5, -0.7, 0.5))
TUBE_GRAB = np.array([-3.6, 6.4, -18.0])        # 발사관 앞쪽 왼쪽 아래 (관 잡는 곳)
AWAY = np.array([7.0, -14.0, 6.0])               # BCU 를 빼서 치우는 곳 (mag_and_lefthand 위치)

def new(name, length):
    a = Anim(name, length, REST)
    a.hands['lefthand'].aim(0, DL0, 0, 'lin'); a.hands['righthand'].aim(0, DR0, 0, 'lin')
    return a
def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    return a
def static_bolt_caught():                        # 쏜 뒤: 관 속 미사일 머리 없음
    a = new('static_bolt_caught', 0.1); a.loop = True
    a.tr('bullet_in_mag', 'scale').k(0, (0, 0, 0), 'lin')
    return a

def shoot():
    a = new('shoot', 0.8); a.hands_on = False
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (5.0, -1.0, 2.5), 'snap').k(0.1, (-1.2, 0.5, -1.2)).k(0.2, (1.0, -0.3, 0.7)).k(0.35, (-0.3, 0.1, -0.2)).k(0.8, (0, 0, 0))
    p.k(0.0333, (0.3, 0.4, 3.0), 'snap').k(0.1, (0.1, -0.3, 1.4)).k(0.2, (0, 0.1, 0.4)).k(0.8, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.0333, (1.4, 0.5, 2.0), 'snap').k(0.0667, (-0.9, -0.3, -1.4)).k(0.1333, (0.6, 0.2, 0.9)).k(0.3, (0, 0, 0))
    bm = a.tr('bullet_in_mag', 'position'); bs = a.tr('bullet_in_mag', 'scale')
    bm.k(0.0333, (0, 0, -4), 'in').k(0.1, (0, 0.3, -34), 'in'); bs.k(0.1, (1, 1, 1), 'lin').k(0.1333, (0, 0, 0), 'step')
    return a

def draw():
    a = new('draw', 1.4)
    a.tr('root', 'rotation').k(0, (-40, 30, 38), 'lin').k(0.55, (4, -4, -6), 'out').k(0.85, (-1.5, 1, 1.5)).k(1.15, (0, 0, 0))
    a.tr('root', 'position').k(0, (-6, -18, 6), 'lin').k(0.55, (0.3, 0.6, -0.8), 'out').k(0.85, (0, -0.2, 0.2)).k(1.15, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.3, (-0.6, 0.4, 0.8)).k(0.55, (0.6, -0.2, -0.9), 'snap').k(0.8, (-0.2, 0, 0.3)).k(1.1, (0, 0, 0))
    L = a.hands['lefthand']
    L.c.k(0, LEFT_REST + (3, -8, 4), 'lin').k(0.45, LEFT_REST + (3, -8, 4)).k(0.85, LEFT_REST, 'out')
    L.aim(0.45, DL_DOWN, 0).aim(0.85, DL0, 0, 'out')
    return a
def put_away():
    a = new('put_away', 0.7333)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.7333, (-42, 30, 38), 'in')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.7333, (-6, -18, 6), 'in')
    L = a.hands['lefthand']; L.c.k(0.25, LEFT_REST + (3, -8, 4), 'in'); L.aim(0.25, DL_DOWN, 0, 'in')
    a.tr('camera', 'rotation').k(0.15, (0.4, 0.2, -0.5)).k(0.7333, (0, 0, 0))
    return a

def reload_empty(name='reload_empty'):
    """BCU 돌려 빼서 치움(1.02) → 빈 관을 굴려 뺌 → 새 관 끼움(2.85) → 새 BCU 끼움(3.36) → 제자리."""
    a = new(name, 4.5)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    TILT = (12, -16, -22); TP = (1.5, 2.5, -2.0)
    r.k(0.35, TILT).k(1.02, (13, -17, -23)).k(1.08, (12, -16.4, -22.5), 'snap').k(2.85, (12, -16, -22)).k(2.9, (13, -16.5, -23), 'snap').k(3.36, (12, -16, -22))
    r.k(3.42, (13.5, -16.8, -23.3), 'snap').k(3.6, (12, -16, -22)).k(4.1, (2, -3, -4)).k(4.5, (0, 0, 0))
    p.k(0.35, TP).k(3.6, TP).k(4.5, (0, 0, 0))
    # BCU + 왼손 묶음
    G = a.tr('mag_and_lefthand', 'position'); GR = a.tr('mag_and_lefthand', 'rotation'); BS = a.tr('bcu', 'scale')
    GR.k(0.4, (0, 0, 0), 'lin').k(0.95, (0, 0, -40), 'smooth').k(1.02, (0, 0, -44), 'snap').k(1.4, (10, 20, -80), 'in').k(1.401, (0, 0, 0), 'step')
    G.k(1.02, (0, 0, 0), 'lin').k(1.08, (0.3, -0.4, -0.6), 'snap').k(1.4, tuple(AWAY), 'in').k(1.401, (0, 0, 0), 'step')
    BS.k(1.4, (1, 1, 1), 'lin').k(1.401, (0, 0, 0), 'step').k(3.0, (0, 0, 0), 'lin').k(3.001, (1, 1, 1), 'step')
    G.k(3.0, (0, 0, 0), 'lin').k(3.001, tuple(AWAY), 'step').k(3.3, (0.4, -0.6, 0.4), 'out').k(3.36, (0, 0, 0), 'snap')
    GR.k(3.0, (0, 0, 0), 'lin').k(3.001, (0, 0, -40), 'step').k(3.3, (0, 0, -36), 'out').k(3.36, (0, 0, 0), 'snap')
    # 발사관
    M = a.tr('magazine', 'position'); MR = a.tr('magazine', 'rotation'); MS = a.tr('magazine', 'scale')
    OUT1 = np.array((-1.0, -2.0, 1.5)); OUT2 = np.array((-7.0, -11.0, 6.0)); IN0 = np.array((-6.0, -10.0, 8.0)); IN1 = np.array((-1.0, -2.5, 3.0))
    M.k(1.6, (0, 0, 0), 'lin').k(1.72, tuple(OUT1), 'out').k(2.0, tuple(OUT2), 'in').k(2.25, tuple(IN0), 'step').k(2.6, tuple(IN1), 'out').k(2.85, (0, 0, 0), 'snap')
    MR.k(1.6, (0, 0, 0), 'lin').k(2.0, (10, 0, -55), 'in').k(2.25, (8, 0, -45), 'step').k(2.6, (1, 0, -6), 'out').k(2.85, (0, 0, 0), 'snap')
    MS.k(2.0, (1, 1, 1), 'lin').k(2.001, (0, 0, 0), 'step').k(2.25, (0, 0, 0), 'lin').k(2.251, (1, 1, 1), 'step')
    a.tr('bullet_in_mag', 'scale').k(0, (0, 0, 0), 'lin').k(2.24, (0, 0, 0), 'lin').k(2.241, (1, 1, 1), 'step')
    # 왼손: BCU 잡고(0.4) 돌려 뺌 → 치움(1.4, 묶음과 같이) → 빈 손으로 관 앞 잡음(1.6) → 관과 같이 빼고 · 새 관 끼움(2.85)
    #       → 새 BCU 가지러(3.0, 묶음과 같이 올라옴) → 끼움(3.36) → 제자리
    L = a.hands['lefthand']
    away_c = LEFT_REST + AWAY                       # 1.4 에 묶음이 제자리로 돌아올 때 손이 같은 곳에 있게
    L.c.k(1.4, LEFT_REST, 'lin').k(1.401, away_c, 'step').k(1.6, TUBE_GRAB, 'smooth').k(1.72, TUBE_GRAB + OUT1, 'out').k(2.0, TUBE_GRAB + OUT2, 'in')
    L.c.k(2.25, TUBE_GRAB + IN0, 'lin').k(2.6, TUBE_GRAB + IN1, 'out').k(2.85, TUBE_GRAB, 'snap').k(2.999, LEFT_REST + AWAY, 'smooth').k(3.0, LEFT_REST, 'step').k(4.5, LEFT_REST, 'lin')
    L.aim(0.4, DL0, 0, 'lin').aim(1.4, DL_DOWN).aim(1.6, DL_TUBE).aim(2.85, DL_TUBE, 0, 'lin').aim(3.0, DL_DOWN).aim(3.36, DL0)
    a.tr('camera', 'rotation').k(0.35, (0.4, -0.3, -0.7)).k(1.02, (0.6, 0.3, 0.9), 'snap').k(1.2, (-0.2, -0.1, -0.3)).k(1.5, (0, 0, 0))
    a.tr('camera', 'rotation').k(2.85, (-0.6, 0.2, 0.9), 'snap').k(3.05, (0.1, 0, -0.2)).k(3.36, (0.7, -0.2, -1.0), 'snap').k(3.6, (-0.2, 0, 0.3)).k(3.9, (0, 0, 0))
    return a
def reload_tactical(): return reload_empty('reload_tactical')

INSPECT_KEYS = [(0.7, (14, -22, -30), (2.0, 3.0, -3.0)), (1.5, (16, -25, -33), (2.1, 3.1, -3.1)), (1.7667, (15, -24, -32), (2.1, 3.1, -3.1)),
                (2.1, (8, -4, -8), (-2.0, -8.0, -6.0)), (2.4, (3, 30, -2), (-3.0, -7.0, -12.0)), (2.7, (0, 58, 2), (-2.0, -3.0, -16.0)),
                (3.9, (2, 62, 4), (-2.2, -3.2, -16.5)), (4.2, (4, 30, 0), (-3.0, -7.0, -12.0)), (4.6, (4, 2, 2), (-1.5, -5.0, -4.0)), (5.4, (0, 0, 0), (0, 0, 0))]
def inspect(empty=False):
    a = new('inspect_empty' if empty else 'inspect', 5.8667)
    if empty: a.tr('bullet_in_mag', 'scale').k(0, (0, 0, 0), 'lin')
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    for t_, rv, pv in INSPECT_KEYS: r.k(t_, rv); p.k(t_, pv)
    a.tr('camera', 'rotation').k(0.7, (0.5, -0.4, -0.6)).k(1.7667, (0.3, 0.2, 0.4), 'snap').k(2.0, (0, 0, 0)).k(2.5, (-0.4, 0.4, 0.6)).k(4.4, (0.2, -0.2, -0.3)).k(5.4, (0, 0, 0))
    return a

ALL = [static_idle, static_bolt_caught, draw, put_away, shoot, reload_empty, reload_tactical, inspect, lambda: inspect(True)]
def build(): return [f() for f in ALL]
if __name__ == '__main__':
    out = {'format_version': '1.8.0', 'animations': {}}
    anims = build()
    for x in anims:
        e = x.export(); e.pop('sound_effects', None); out['animations'][x.name] = e
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/igla/igla.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {x.name: x.length for x in anims})

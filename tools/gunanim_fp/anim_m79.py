"""M79 유탄발사기 1인칭 동작 (TaCZ, 요구 #271). 소리: 발사 · 재장전 = SBW M79 소리, 꺼내기 · 넣기 · 살펴보기 = TaCZ M320 소리.
SBW 재장전 소리(3.0초) 박자: 0.56 총열 꺾임 · 1.06 빈 탄피 빠짐 · 1.84 새 탄 끼움 · 2.42 닫힘."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim
from geolib import Rbed

def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
# 손 (모델 좌표, −z 앞 · +x 총의 왼쪽): 오른손 = 권총손잡이, 왼손 = 나무 앞손잡이 (총열 쪽이라 꺾이면 같이 움직임)
RIGHT_REST = np.array([-0.3, -0.6, 12.4])
LEFT_REST = np.array([0.5, -0.7, -4.2])
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
DL0 = unit((0.34, -0.78, 0.52)); DR0 = unit((-0.1564, -0.1032, 0.9823))     # 왼팔을 아래로 가파르게 (#274: 1인칭에서 왼팔이 카메라 옆을 지나 너무 크게 보였음)
DL_DOWN = unit((0.25, -0.95, 0.15))
BREAK = 45.0                                    # 총열 꺾는 각 (mag_and_lefthand X +)
RB = Rbed([BREAK, 0, 0])
def local(d, ang=BREAK):                        # 총열이 꺾인 동안 팔 방향(세계) → 총열 좌표
    return Rbed([ang, 0, 0]).T @ unit(d)
BREECH = np.array([2.0, 1.2, 6.6])              # 약실 쪽 탄 왼쪽 옆 (잡는 곳, 총열 좌표)
DL_BREECH = unit((0.4, -0.85, 0.35))

def new(name, length): return Anim(name, length, REST)

def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    return a
def static_bolt_caught():                       # 쏜 뒤: 약실에 빈 탄피 (탄두 없음)
    a = new('static_bolt_caught', 0.1); a.loop = True
    a.tr('bullet_in_mag', 'scale').k(0, (0, 0, 0), 'lin')
    return a

def shoot():
    """무거운 '퉁' — 어깨로 밀리며 총구가 크게 들림."""
    a = new('shoot', 0.6); a.hands_on = False
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (7.5, -1.5, 4.0), 'snap').k(0.1, (3.0, 0.6, -1.5)).k(0.2, (-1.0, -0.3, 0.8)).k(0.35, (0.3, 0, -0.2)).k(0.6, (0, 0, 0))
    p.k(0.0333, (0.3, 0.4, 2.6), 'snap').k(0.1, (0.1, 0.1, 1.2)).k(0.2, (0, -0.1, 0.2)).k(0.6, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.0333, (1.4, 0.4, 1.8), 'snap').k(0.0667, (-0.7, -0.2, -1.0)).k(0.1333, (0.4, 0.1, 0.6)).k(0.25, (0, 0, 0))
    return a

def draw():
    a = new('draw', 1.0)
    a.tr('root', 'rotation').k(0, (-36, 24, 30), 'lin').k(0.45, (3, -2, -3), 'out').k(0.7, (-0.8, 0.5, 0.8)).k(1.0, (0, 0, 0))
    a.tr('root', 'position').k(0, (-3, -11, 5), 'lin').k(0.45, (0, 0.3, -0.3), 'out').k(1.0, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.25, (-0.6, 0.3, 0.6)).k(0.5, (0.2, 0, -0.2)).k(0.8, (0, 0, 0))
    L = a.hands['lefthand']
    L.c.k(0, LEFT_REST + (2.5, -5.5, 4.0), 'lin').k(0.3, LEFT_REST + (2.5, -5.5, 4.0)).k(0.65, LEFT_REST, 'out')
    L.aim(0, DL_DOWN, 0, 'lin').aim(0.3, DL_DOWN).aim(0.65, DL0, 0, 'out')
    return a

def put_away():
    a = new('put_away', 0.7)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.7, (-40, 22, 32), 'in')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.7, (-3, -12, 5), 'in')
    L = a.hands['lefthand']; L.c.k(0.2, LEFT_REST + (2.5, -5.5, 4.0), 'in'); L.aim(0.2, DL_DOWN, 0, 'in')
    a.tr('camera', 'rotation').k(0.15, (0.4, 0.2, -0.5)).k(0.7, (0, 0, 0))
    return a

def reload_empty(name='reload_empty'):
    """걸쇠 돌림 → 총열 꺾음(0.56) → 빈 탄피 뽑아 버림(1.06) → 새 탄 꺼내 끼움(1.84) → 총열 올려 닫음(2.42) → 걸쇠 제자리."""
    a = new(name, 3.2)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    T1 = (0, -15, -10); P1 = (3.0, -2.5, -14.0)              # 앞으로 내밀어 내리고 왼쪽으로 조금 돌림 → 꺾인 약실이 화면 가운데
    def rk(t, k=1.0, e='smooth'): r.k(t, tuple(v * k for v in T1), e)
    def pk(t, k=1.0, e='smooth'): p.k(t, tuple(v * k for v in P1), e)
    rk(0.35); r.k(0.56, (2, -16, -11), 'snap'); rk(0.62); rk(1.84); r.k(1.9, (1.5, -15.5, -10.5), 'snap'); rk(2.3)
    r.k(2.42, (-3, -12, -8), 'snap'); rk(2.6, 0.6); r.k(3.2, (0, 0, 0))
    pk(0.35); p.k(0.56, (3.0, -2.9, -14.2), 'snap'); pk(0.62); pk(2.3); p.k(2.42, (3.0, -2.1, -13.6), 'snap'); pk(2.6, 0.6); p.k(3.2, (0, 0, 0))
    # 걸쇠 · 총열
    a.tr('latch', 'rotation').k(0.15, (0, 0, 0), 'lin').k(0.22, (0, -47.5, 0), 'snap').k(2.42, (0, -47.5, 0), 'lin').k(2.47, (0, 0, 0), 'in')
    br = a.tr('mag_and_lefthand', 'rotation')
    br.k(0.3, (0, 0, 0), 'lin').k(0.56, (BREAK, 0, 0), 'in').k(0.62, (BREAK - 3, 0, 0), 'out').k(0.7, (BREAK, 0, 0)).k(2.25, (BREAK, 0, 0), 'lin').k(2.42, (0, 0, 0), 'in')
    # 탄: 빈 탄피(탄두 없음) 뽑힘 → 숨김 → 새 탄(탄두 있음) 손에 들고 와 끼움
    M = a.tr('magazine', 'position'); MS = a.tr('magazine', 'scale'); BH = a.tr('bullet_in_mag', 'scale')
    BH.k(0, (0, 0, 0), 'lin').k(1.3, (0, 0, 0), 'lin').k(1.3001, (1, 1, 1), 'step')
    OUT = np.array((0.0, 0.0, 3.4)); TOSS = RB.T @ np.array((9.0, -7.0, 3.0)); FROM = RB.T @ np.array((7.0, -9.0, 1.0))   # 던짐 · 새 탄 오는 곳 = 세계 방향(왼쪽 아래) → 총열 좌표
    M.k(0.85, (0, 0, 0), 'lin').k(1.06, tuple(OUT), 'out').k(1.25, tuple(OUT + TOSS), 'in').k(1.3, tuple(FROM), 'step').k(1.62, tuple(OUT * 1.1), 'out').k(1.84, (0, 0, 0), 'snap')
    MS.k(1.25, (1, 1, 1), 'lin').k(1.2501, (0, 0, 0), 'step').k(1.3, (0, 0, 0), 'lin').k(1.3001, (1, 1, 1), 'step')
    L = a.hands['lefthand']
    # 왼손: 앞손잡이(총열 따라 꺾임) → 약실 → 탄피 뽑아 던짐 → 새 탄 → 끼움 → 앞손잡이 → 총열 올림
    L.c.k(0.62, LEFT_REST, 'lin').k(0.82, BREECH + (0.6, 0.4, 0.8), 'smooth').k(0.88, BREECH, 'snap')
    L.c.k(1.06, BREECH + OUT, 'out').k(1.25, BREECH + OUT + TOSS, 'in').k(1.3, BREECH + FROM, 'lin').k(1.62, BREECH + OUT * 1.1, 'out').k(1.84, BREECH + (0, 0, 0.6), 'snap')
    L.c.k(2.05, LEFT_REST + (0.4, -0.4, 0.6), 'smooth').k(2.15, LEFT_REST, 'snap').k(3.2, LEFT_REST, 'lin')
    L.aim(0.62, local(DL0), 0, 'lin').aim(0.82, local(DL_BREECH)).aim(1.84, local(DL_BREECH), 0, 'lin').aim(2.15, local(DL0)).aim(2.25, local(DL0), 0, 'lin').aim(2.42, DL0, 0, 'in')
    a.tr('camera', 'rotation').k(0.35, (0.4, -0.3, -0.7)).k(0.56, (0.6, 0.2, 0.9), 'snap').k(0.75, (-0.2, -0.1, -0.3)).k(1.06, (0.3, 0, 0.4), 'snap').k(1.3, (0, 0, 0))
    a.tr('camera', 'rotation').k(1.84, (-0.5, 0.2, 0.8), 'snap').k(2.05, (0.2, 0, -0.3)).k(2.42, (0.8, -0.2, -1.0), 'snap').k(2.65, (-0.2, 0, 0.3)).k(2.9, (0, 0, 0))
    return a
def reload_tactical(): return reload_empty('reload_tactical')

def inspect(empty=False):
    """왼쪽 면 보기 → 돌려 오른쪽 면(가늠자 · 걸쇠) → 돌아옴."""
    a = new('inspect_empty' if empty else 'inspect', 4.0)
    if empty: a.tr('bullet_in_mag', 'scale').k(0, (0, 0, 0), 'lin')
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.6, (5, -58, -30)).k(1.5, (7, -62, -33)).k(2.1, (4, 0, -5)).k(2.4, (0, 55, 6)).k(3.2, (-2, 62, 10)).k(4.0, (0, 0, 0))
    p.k(0.6, (4.0, 0.0, -8.0)).k(1.5, (4.2, 0.2, -8.2)).k(2.1, (0.0, -3.0, -10.0)).k(2.4, (-3.0, 0.0, -11.0)).k(3.2, (-3.2, 0.3, -11.5)).k(4.0, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.6, (0.5, -0.3, -0.6)).k(1.5, (0, 0, 0)).k(2.4, (-0.4, 0.4, 0.7)).k(4.0, (0, 0, 0))
    return a

ALL = [static_idle, static_bolt_caught, draw, put_away, shoot, reload_empty, reload_tactical, inspect, lambda: inspect(True)]
def build(): return [f() for f in ALL]
if __name__ == '__main__':
    out = {'format_version': '1.8.0', 'animations': {}}
    anims = build()
    for x in anims:
        e = x.export(); e.pop('sound_effects', None); out['animations'][x.name] = e
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/m79/m79.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {x.name: x.length for x in anims})

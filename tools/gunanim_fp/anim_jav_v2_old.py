"""FGM-148 재블린 1인칭 동작 (TaCZ). 소리는 TaCZ 기본 RPG-7 통짜 소리(표시 파일 sounds)를 쓰므로 그 소리의 박자에 맞춤.
RPG-7 소리 길이: 꺼내기 1.51 · 넣기 0.74 · 재장전 3.58(끼움 1.07 · 1.53 · 1.80, 끝 2.03, 딸깍 2.47) · 살펴보기 5.93(돌림 1.77 · 끝 4.40) · 사격 3.52"""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from fpanim import Anim

S, Z0, Y0, YB = 0.47, 28.4, 10.0, 0.0
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
def cm(v): return v * S
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
# 손: 조준 장치 손잡이 2개 (오른손 = 방아쇠 쪽, 발사관 가까운 쪽)
RIGHT_REST = g(80.9, -17.4, 11.5)
LEFT_REST = g(80.9, -17.4, 33.5)
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
DL0 = unit((0.32, -0.5, 0.8)); DR0 = unit((-0.32, -0.5, 0.8))
DL_TUBE = unit((0.45, -0.7, 0.55)); DL_DOWN = unit((0.3, -0.9, 0.3)); DL_PUSH = unit((0.35, -0.45, 0.82))
TUBE_GRAB = g(50, -5.4, 4.6)        # 발사관 가운데 왼쪽 아래 (잡는 곳 — 조준 장치 뒤, 눈에 보이는 자리)
THUMB = g(82.4, -14.6, 35.8)        # 왼손 엄지 스위치

def new(name, length):
    a = Anim(name, length, REST)
    a.hands['lefthand'].aim(0, DL0, 0, 'lin'); a.hands['righthand'].aim(0, DR0, 0, 'lin')
    return a
def covers(a, t, on):
    """발사관 앞뒤 덮개 · 미사일 (쏜 뒤 빈 관 = 숨김)."""
    v = (1, 1, 1) if on else (0, 0, 0)
    for b in ('front_cover', 'rear_cover', 'bullet_in_mag'):
        a.tr(b, 'scale').k(t, v, 'step' if t > 0 else 'lin')

# 모습 3가지 (전용 상태 기계가 고름): 덮개 벗김(관에 장전됨) = static_idle · 앞 덮개 씌움(새 관, 아직 안 벗김) = static_cap_on · 빈 관 = static_bolt_caught
def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    a.tr('front_cover', 'scale').k(0, (0, 0, 0), 'lin')          # 앞 덮개는 벗긴 상태
    return a
def static_cap_on():
    a = new('static_cap_on', 0.1); a.loop = True
    a.tr('front_cover', 'scale').k(0, (1, 1, 1), 'lin')
    return a
def static_bolt_caught():
    a = new('static_bolt_caught', 0.1); a.loop = True
    covers(a, 0, False)
    return a

def shoot():
    """무거운 발사: 어깨로 밀림 · 들림 → 앞 덮개는 앞으로, 뒤 덮개는 뒤로 날아감 · 미사일이 관을 빠져나감."""
    a = new('shoot', 0.7667); a.hands_on = False
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (5.5, -1.2, 3.0), 'snap').k(0.1, (-1.5, 0.6, -1.4)).k(0.2, (1.2, -0.3, 0.8)).k(0.35, (-0.4, 0.1, -0.3)).k(0.55, (0.15, 0, 0.1)).k(0.7667, (0, 0, 0))
    p.k(0.0333, (0.3, 0.4, 3.2), 'snap').k(0.1, (0.1, -0.3, 1.6)).k(0.2, (0, 0.1, 0.4)).k(0.35, (0, -0.05, 0.1)).k(0.7667, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.0333, (1.6, 0.5, 2.2), 'snap').k(0.0667, (-1.0, -0.4, -1.6)).k(0.1333, (0.7, 0.3, 1.0)).k(0.2, (-0.4, -0.1, -0.5)).k(0.3, (0.2, 0, 0.25)).k(0.45, (0, 0, 0))
    # 덮개 · 미사일 (발사관 축 방향 = magazine 공간의 -z)
    # 앞 덮개는 쏘기 전에 손으로 벗김 (bolt 동작) — 여기서는 뒤 덮개만 날아감
    rc = a.tr('rear_cover', 'position'); rr = a.tr('rear_cover', 'rotation'); rs = a.tr('rear_cover', 'scale')
    rc.k(0.0333, (-0.5, -0.3, 8), 'snap').k(0.2, (-2.5, -3.0, 52), 'out'); rr.k(0.0333, (-12, 20, 0), 'snap').k(0.2, (-90, 200, 30), 'lin')
    rs.k(0.2, (1, 1, 1), 'lin').k(0.2333, (0, 0, 0), 'step')
    bm = a.tr('bullet_in_mag', 'position'); bs = a.tr('bullet_in_mag', 'scale')
    bm.k(0.0333, (0, 0, -4), 'in').k(0.1, (0, 0.3, -30), 'in'); bs.k(0.1, (1, 1, 1), 'lin').k(0.1333, (0, 0, 0), 'step')
    return a

def bolt():
    """앞 덮개 벗기기 (TaCZ 장전 단계 = 덮개가 씌워진 새 관에서 사격 키를 누르면 나옴).
    왼손이 앞으로 뻗어 앞 완충 덮개 왼쪽을 잡음 → 비틀어 앞으로 빼냄 → 왼쪽 아래로 던짐 → 손잡이로."""
    a = new('bolt', 1.2)
    CAP = g(112, 2.4, 13.6)                                   # 앞 덮개 왼쪽 가장자리 (5° 기울기로 약간 높음)
    DL_REACH = unit((0.15, -0.3, 0.94))
    L = a.hands['lefthand']
    L.c.k(0.1, LEFT_REST + (0.4, 0.8, -1.5), 'smooth').k(0.38, CAP + (0.6, 0.6, 0.8), 'smooth').k(0.45, CAP, 'snap')
    # 덮개를 잡은 손은 덮개와 함께 움직임 (덮개 위치 = front_cover 이동량)
    P1 = (0.8, 1.2, -3.2); P2 = (3.5, 5.0, -1.5); P3 = (12.0, -8.0, 4.0)   # 앞으로 빼서 → 위 왼쪽으로 들어 → 왼쪽 아래로 던짐
    L.c.k(0.62, CAP + P1, 'out').k(0.8, CAP + P2, 'smooth').k(0.86, CAP + P2 + (0.6, -1.0, 0.3), 'snap').k(1.18, LEFT_REST, 'smooth')
    L.aim(0.38, DL_REACH).aim(0.62, DL_REACH).aim(0.8, DL_TUBE).aim(1.18, DL0)
    fc = a.tr('front_cover', 'position'); fr = a.tr('front_cover', 'rotation'); fs = a.tr('front_cover', 'scale')
    fs.k(0, (1, 1, 1), 'lin')
    fr.k(0.45, (0, 0, 0), 'lin').k(0.55, (0, 0, -28), 'snap').k(0.62, (4, 6, -32), 'out').k(0.8, (18, 24, -55)).k(1.05, (70, 60, -140), 'in')
    fc.k(0.45, (0, 0, 0), 'lin').k(0.55, (0.2, 0, -0.4), 'snap').k(0.62, P1, 'out').k(0.8, P2, 'smooth').k(1.05, P3, 'in')
    fs.k(1.05, (1, 1, 1), 'lin').k(1.0667, (0, 0, 0), 'step')
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    # 앞을 들어 올리고 오른쪽으로 살짝 돌려 조준 장치 · 관에 가린 앞 덮개가 보이게
    r.k(0.35, (-18, 10, -3)).k(0.55, (-19, 11, -4)).k(0.62, (-17, 10, -2.5), 'snap').k(0.85, (-12, 7, -2)).k(1.2, (0, 0, 0))
    p.k(0.35, (-2.5, -1, -3.5)).k(0.62, (-2.4, -1.1, -3.2), 'snap').k(0.85, (-1.8, -0.8, -2.4)).k(1.2, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.45, (0, 0, 0)).k(0.55, (0.3, 0.2, 0.6), 'snap').k(0.7, (-0.2, 0, -0.3)).k(0.9, (0, 0, 0))
    a.sounds = {0.55: 'tacz:mag_drop_sound/mag_drup_large_drum_dirt'}
    return a

def draw():
    """오른쪽 아래에서 어깨 위로 올려 멤."""
    a = new('draw', 1.4)
    a.tr('root', 'rotation').k(0, (-40, 30, 38), 'lin').k(0.55, (4, -4, -6), 'out').k(0.85, (-1.5, 1, 1.5)).k(1.15, (0, 0, 0))
    a.tr('root', 'position').k(0, (-6, -16, 6), 'lin').k(0.55, (0.3, 0.6, -0.8), 'out').k(0.85, (0, -0.2, 0.2)).k(1.15, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.3, (-0.6, 0.4, 0.8)).k(0.55, (0.6, -0.2, -0.9), 'snap').k(0.8, (-0.2, 0, 0.3)).k(1.1, (0, 0, 0))
    L = a.hands['lefthand']
    L.c.k(0, LEFT_REST + (3, -6, 4), 'lin').k(0.45, LEFT_REST + (3, -6, 4)).k(0.85, LEFT_REST, 'out')
    L.aim(0.45, DL_DOWN, 0).aim(0.85, DL0, 0, 'out')
    return a

def put_away():
    a = new('put_away', 0.7333)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.7333, (-42, 30, 38), 'in')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.7333, (-6, -16, 6), 'in')
    L = a.hands['lefthand']
    L.c.k(0.25, LEFT_REST + (3, -6, 4), 'in'); L.aim(0.25, DL_DOWN, 0, 'in')
    a.tr('camera', 'rotation').k(0.15, (0.4, 0.2, -0.5)).k(0.7333, (0, 0, 0))
    return a

def reload_empty(name='reload_empty'):
    """빈 관 떼어내기 → 새 관 붙이기. 조준 장치는 오른손이 계속 잡고, 왼손이 관을 바꿈.
    소리(RPG-7 재장전): 0 들어올림 · 1.07 · 1.53 · 1.80 끼움 · 2.03 끝 · 2.47 딸깍"""
    a = new(name, 3.5333)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    TILT = (15, -20, -35); TP = (2.0, 3.0, -3.0)          # 들어 올려 오른쪽으로 굴림 → 손 · 관과 조준 장치 연결부가 보이게
    r.k(0.35, TILT).k(1.0, (16, -21, -37)).k(1.0667, (15, -20.4, -36), 'snap').k(1.5333, (14, -20, -35)).k(1.8, (12.6, -19, -33.4), 'snap')
    r.k(2.0333, (10, -15, -26)).k(2.4667, (3, -4, -8)).k(2.55, (1.6, -2, -4.4), 'snap').k(3.0, (0, 0, 0))
    p.k(0.35, TP).k(1.0, TP).k(1.8, (1.9, 2.9, -2.9)).k(1.85, (2.0, 2.6, -2.5), 'snap').k(2.4667, (0.4, 0.6, -0.5)).k(3.0, (0, 0, 0))
    M = a.tr('magazine', 'position'); MS = a.tr('magazine', 'scale')
    # 빈 관: 아래 오른쪽으로 빼서 치움 (0.45 ~ 0.8) → 숨김 → 새 관 아래에서 올라옴 (0.85 ~ 1.0667) → 밀어 끼움 (1.5333) → 걸림 (1.8)
    OUT1 = (-1.0, -3.0, 2.0); OUT2 = (-10.0, -20.0, 10.0); IN0 = (-6.0, -18.0, 8.0); IN1 = (-0.6, -2.6, 4.0); IN2 = (-0.1, -0.4, 1.0)
    M.k(0.45, (0, 0, 0), 'lin').k(0.58, OUT1, 'out').k(0.8, OUT2, 'in').k(0.85, IN0, 'step').k(1.0667, IN1, 'out').k(1.5333, IN2, 'smooth').k(1.8, (0, 0, 0), 'snap')
    MS.k(0.8, (1, 1, 1), 'lin').k(0.8001, (0, 0, 0), 'step').k(0.85, (0, 0, 0), 'lin').k(0.8501, (1, 1, 1), 'step')
    for b in ('front_cover', 'rear_cover', 'bullet_in_mag'):              # 새 관에는 덮개 · 미사일이 있음
        a.tr(b, 'scale').k(0, (0, 0, 0), 'lin').k(0.82, (0, 0, 0), 'lin').k(0.8201, (1, 1, 1), 'step')
    L = a.hands['lefthand']
    def tube(off): return TUBE_GRAB + np.asarray(off, float)
    L.c.k(0.1, LEFT_REST + (0.5, -1.0, 1.0), 'smooth').k(0.45, tube((0, 0, 0)), 'smooth').k(0.58, tube(OUT1), 'out').k(0.8, tube(OUT2), 'in')
    L.c.k(0.85, tube(IN0), 'lin').k(1.0667, tube(IN1), 'out').k(1.5333, tube(IN2), 'smooth').k(1.8, tube((0, 0, 0)), 'snap')
    L.c.k(1.88, tube((0.6, -0.6, 0.6)), 'out').k(2.25, THUMB + (0.2, -0.4, 0.6), 'smooth').k(2.4667, THUMB, 'in').k(2.55, THUMB + (0.1, -0.2, 0.3), 'out').k(2.9, LEFT_REST, 'smooth')
    L.aim(0.45, DL_TUBE).aim(0.8, DL_DOWN, 0, 'in').aim(0.85, DL_DOWN, 0, 'lin').aim(1.0667, DL_TUBE).aim(1.5333, DL_PUSH).aim(1.8, DL_PUSH).aim(2.25, DL0).aim(2.9, DL0)
    a.tr('camera', 'rotation').k(0.35, (0.4, -0.3, -0.7)).k(0.58, (0.3, 0.3, 0.6), 'snap').k(0.75, (-0.2, -0.1, -0.3)).k(1.0667, (0.4, 0.1, 0.5), 'snap')
    a.tr('camera', 'rotation').k(1.3, (0, 0, 0)).k(1.8, (-0.7, 0.2, 1.0), 'snap').k(2.0, (0.2, 0, -0.3)).k(2.4667, (0, 0, 0)).k(2.55, (0.25, 0, -0.3), 'snap').k(2.75, (0, 0, 0))
    return a
def reload_tactical():
    return reload_empty('reload_tactical')

# 살펴보기 자세: (시각, 회전, 위치). 돌리는 사이(2.0~2.5, 4.0~4.6)는 낮추고 오른쪽으로 비켜 뒤 완충 덮개가 눈앞을 지나가지 않게
INSPECT_KEYS = [(0.7, (14, -22, -30), (2.0, 3.0, -3.0)), (1.5, (16, -25, -33), (2.1, 3.1, -3.1)), (1.7667, (15, -24, -32), (2.1, 3.1, -3.1)),
                (2.1, (8, -6, -8), (-2.0, -7.0, -3.0)), (2.4, (6, 14, 22), (-6.0, -7.0, -2.0)), (2.7, (10, 22, 38), (-3.0, 4.0, -2.0)),
                (3.9, (12, 25, 41), (-3.2, 4.2, -2.2)), (4.25, (8, 14, 22), (-6.0, -7.0, -2.0)), (4.6, (4, 2, 4), (-2.0, -6.0, -2.0)), (5.4, (0, 0, 0), (0, 0, 0))]
def inspect(empty=False):
    """조준 장치 왼쪽 면(렌즈 · 폼) 보기 → 1.77 돌려서 발사관 오른쪽 면(어깨 받침 · 번호) 보기 → 4.4 돌아옴."""
    a = new('inspect_empty' if empty else 'inspect', 5.8667)
    if empty: covers(a, 0, False)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    # 돌리는 사이에 낮추고 앞으로 밀어 뒤 완충 덮개가 눈앞(카메라)을 지나가지 않게 함
    for t_, rv, pv in INSPECT_KEYS: r.k(t_, rv); p.k(t_, pv)
    L = a.hands['lefthand']
    # 돌리는 동안 왼손으로 발사관을 받쳐 듦
    L.c.k(0.5, LEFT_REST, 'lin').k(1.6, LEFT_REST, 'lin').k(2.0, TUBE_GRAB + (0.5, -0.6, 2.0), 'smooth').k(3.9, TUBE_GRAB + (0.5, -0.6, 2.0), 'lin').k(4.6, LEFT_REST, 'smooth')
    L.aim(1.6, DL0, 0, 'lin').aim(2.0, DL_TUBE).aim(3.9, DL_TUBE, 0, 'lin').aim(4.6, DL0)
    a.tr('camera', 'rotation').k(0.7, (0.5, -0.4, -0.6)).k(1.7667, (0.3, 0.2, 0.4), 'snap').k(2.0, (0, 0, 0)).k(2.5, (-0.4, 0.4, 0.6)).k(4.4, (0.2, -0.2, -0.3)).k(5.4, (0, 0, 0))
    return a

ALL = [static_idle, static_cap_on, static_bolt_caught, bolt, draw, put_away, shoot, reload_empty, reload_tactical, inspect, lambda: inspect(True)]
def build(): return [f() for f in ALL]
if __name__ == '__main__':
    anims = build()
    out = {'format_version': '1.8.0', 'animations': {}}
    for a in anims:
        e = a.export()
        if not any(':' in str(v) for v in a.sounds.values()): e.pop('sound_effects', None)   # 통짜 소리(RPG-7)를 쓰는 동작은 키 소리 없음
        out['animations'][a.name] = e
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jv/javelin.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {a.name: a.length for a in anims})

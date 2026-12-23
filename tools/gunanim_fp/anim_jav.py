"""FGM-148 재블린 1인칭 동작 (TaCZ). 소리는 TaCZ 기본 RPG-7 통짜 소리(표시 파일 sounds)를 쓰므로 그 소리의 박자에 맞춤.
RPG-7 소리 길이: 꺼내기 1.51 · 넣기 0.74 · 재장전 3.58(끼움 1.07 · 1.53 · 1.80, 끝 2.03, 딸깍 2.47) · 살펴보기 5.93(돌림 1.77 · 끝 4.40) · 사격 3.52"""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from fpanim import Anim

sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from geolib import Rbed
# 3차 모델 (SBW 바탕) 좌표: −z 앞, +x 총의 왼쪽, y 위. 발사관은 tong 피벗에서 X −13° 기울어짐.
K = 4.0 / 3.0
TP = np.array([-4.5 * K, 9.16871 * K, -2.48078 * K]); TR = Rbed([-13, 0, 0])
AXX, AXY = -4.4743 * K, 9.00614 * K                     # 관 축 (기울기 전)
def tube(z, ang=0.0, r=0.0):
    """관 위의 점: z = 기울기 전 z, ang = 축 둘레 각도(0 = 총의 왼쪽 +x, 90 = 위, −90 = 아래), r = 축에서 거리."""
    a = math.radians(ang); p = np.array([AXX + r * math.cos(a), AXY + r * math.sin(a), z])
    return TR @ (p - TP) + TP
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
# 손: 조준 장치(CLU) 아래 세로 손잡이 2개 (왼쪽 +x · 오른쪽 −x = 방아쇠)
LEFT_REST = np.array([8.4, 0.9, -4.0]); RIGHT_REST = np.array([-7.3, 0.9, -4.0])
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
DL0 = unit((0.32, -0.5, 0.8)); DR0 = unit((-0.32, -0.5, 0.8))
DL_TUBE = unit((0.6, -0.65, 0.45)); DL_DOWN = unit((0.3, -0.9, 0.3)); DL_PUSH = unit((0.45, -0.5, 0.74))
TUBE_GRAB = tube(5.0, -35, 4.8)     # 발사관 왼쪽 아래 (조준 장치 바로 뒤)
CAP_GRIP = tube(-16.0, 10, 7.8)     # 앞 완충 덮개 왼쪽 테두리 (왼손이 잡는 곳)
SWITCH = np.array([12.0, 9.0, -2.0])   # 조준 장치 왼쪽 옆 스위치 자리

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
    """앞 덮개 벗기기 (덮개가 씌워진 새 관에서 사격 키를 누르면 나옴).
    발사관 앞을 왼쪽으로 돌려 끌어오고 → 왼손이 앞 완충 덮개 당김 손잡이를 잡아 → 앞으로 비틀어 빼서 → 왼쪽 아래로 던짐 → 손잡이로."""
    a = new('bolt', 1.2)
    ROT = (-8, -12, 0); POS = (0.0, -3.0, 4.0)                 # 앞을 들고 왼쪽으로 조금 돌려 앞 덮개가 보이게
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.32, ROT).k(0.52, (-8.5, -12.5, 0.5)).k(0.6, (-7, -11, -1.5), 'snap').k(0.85, (-4, -6, -0.5)).k(1.2, (0, 0, 0))
    p.k(0.32, POS).k(0.52, POS).k(0.6, (0, -2.8, 3.6), 'snap').k(0.85, (0, -1.6, 2.0)).k(1.2, (0, 0, 0))
    L = a.hands['lefthand']; DL_REACH = unit((0.2, -0.35, 0.92))
    P1 = np.array((0.5, 0.3, -3.5)); P2 = np.array((5.0, 2.5, -4.0)); P3 = np.array((16.0, -14.0, 0.0))   # 앞으로 빼서 → 왼쪽 위 → 왼쪽 아래로 던짐
    L.c.k(0.12, LEFT_REST + (1.5, 2.5, -2.0), 'smooth').k(0.36, CAP_GRIP + (1.2, 0.6, 1.5), 'smooth').k(0.44, CAP_GRIP, 'snap')
    L.c.k(0.6, CAP_GRIP + P1, 'out').k(0.76, CAP_GRIP + P2, 'smooth').k(0.82, CAP_GRIP + P2 + (1.5, -1.5, 0.8), 'snap').k(1.15, LEFT_REST, 'smooth')
    L.aim(0.36, DL_REACH).aim(0.6, DL_REACH).aim(0.8, DL_TUBE).aim(1.15, DL0)
    fc = a.tr('front_cover', 'position'); fr = a.tr('front_cover', 'rotation'); fs = a.tr('front_cover', 'scale')
    fs.k(0, (1, 1, 1), 'lin')
    fr.k(0.44, (0, 0, 0), 'lin').k(0.52, (0, 0, -25), 'snap').k(0.6, (6, 4, -30), 'out').k(0.76, (20, 22, -55)).k(1.02, (80, 70, -150), 'in')
    fc.k(0.44, (0, 0, 0), 'lin').k(0.52, (0, 0, -0.4), 'snap').k(0.6, P1, 'out').k(0.76, P2, 'smooth').k(1.02, P3, 'in')
    fs.k(1.02, (1, 1, 1), 'lin').k(1.0334, (0, 0, 0), 'step')
    a.tr('camera', 'rotation').k(0.44, (0, 0, 0)).k(0.52, (0.3, 0.2, 0.6), 'snap').k(0.68, (-0.2, 0, -0.3)).k(0.9, (0, 0, 0))
    a.sounds = {0.52: 'tacz:mag_drop_sound/mag_drup_large_drum_dirt'}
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
    """빈 관 떼어내기 → 새 관 붙이기. 오른손은 조준 장치 손잡이를 계속 잡고, 왼손이 관을 잡아 굴리며 빼고 새 관을 끼움
    (mag_and_lefthand 를 움직이면 관과 왼손이 함께 움직임). 소리(RPG-7 재장전): 1.07 · 1.53 · 1.80 끼움 · 2.03 끝 · 2.47 딸깍"""
    a = new(name, 3.5333)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    TILT = (12, -16, -24); TPOS = (1.5, 2.5, -2.0)            # 들어 올려 오른쪽으로 굴림 → 관과 조준 장치 연결부가 보이게
    r.k(0.35, TILT).k(1.0, (13, -17, -25.5)).k(1.0667, (12, -16.4, -24.5), 'snap').k(1.5333, (11.5, -16, -24)).k(1.8, (10.4, -15, -22.6), 'snap')
    r.k(2.0333, (8, -12, -18)).k(2.4667, (3, -4, -6)).k(2.55, (1.6, -2, -3.4), 'snap').k(3.0, (0, 0, 0))
    p.k(0.35, TPOS).k(1.0, TPOS).k(1.8, (1.4, 2.4, -1.9)).k(1.85, (1.5, 2.1, -1.6), 'snap').k(2.4667, (0.3, 0.5, -0.4)).k(3.0, (0, 0, 0))
    M = a.tr('mag_and_lefthand', 'position'); MR = a.tr('mag_and_lefthand', 'rotation'); MS = a.tr('magazine', 'scale')
    # 빈 관: 오른쪽 아래로 굴려 빼서 치움 (0.45 ~ 0.8) → 숨김 → 새 관이 아래에서 올라옴 (0.85 ~ 1.0667) → 밀어 끼움 (1.5333) → 걸림 (1.8)
    OUT1 = (-1.5, -2.5, 1.5); OUT2 = (-12.0, -24.0, 8.0); IN0 = (-8.0, -22.0, 10.0); IN1 = (-1.2, -3.0, 3.5); IN2 = (-0.2, -0.5, 0.8)
    M.k(0.45, (0, 0, 0), 'lin').k(0.58, OUT1, 'out').k(0.8, OUT2, 'in').k(0.85, IN0, 'step').k(1.0667, IN1, 'out').k(1.5333, IN2, 'smooth').k(1.8, (0, 0, 0), 'snap')
    MR.k(0.45, (0, 0, 0), 'lin').k(0.58, (2, 0, -8), 'out').k(0.8, (20, 10, -70), 'in').k(0.85, (15, 8, -50), 'step').k(1.0667, (3, 2, -10), 'out').k(1.5333, (0.5, 0, -1.5), 'smooth').k(1.8, (0, 0, 0), 'snap')
    MS.k(0.8, (1, 1, 1), 'lin').k(0.8001, (0, 0, 0), 'step').k(0.85, (0, 0, 0), 'lin').k(0.8501, (1, 1, 1), 'step')
    for b in ('front_cover', 'rear_cover', 'bullet_in_mag'):              # 새 관에는 덮개 · 미사일이 있음
        a.tr(b, 'scale').k(0, (0, 0, 0), 'lin').k(0.82, (0, 0, 0), 'lin').k(0.8201, (1, 1, 1), 'step')
    L = a.hands['lefthand']
    L.c.k(0.1, LEFT_REST + (0.5, -1.0, 1.0), 'smooth').k(0.42, TUBE_GRAB, 'smooth').k(1.8, TUBE_GRAB, 'lin')
    L.c.k(1.9, TUBE_GRAB + (1.0, -0.8, 0.8), 'out').k(2.25, SWITCH + (1.0, -0.6, 1.0), 'smooth').k(2.4667, SWITCH, 'in').k(2.55, SWITCH + (0.4, -0.2, 0.4), 'out').k(2.95, LEFT_REST, 'smooth')
    L.aim(0.42, DL_TUBE).aim(1.5333, DL_PUSH).aim(1.8, DL_PUSH).aim(2.25, unit((0.5, -0.5, 0.7))).aim(2.95, DL0)
    a.tr('camera', 'rotation').k(0.35, (0.4, -0.3, -0.7)).k(0.58, (0.3, 0.3, 0.6), 'snap').k(0.75, (-0.2, -0.1, -0.3)).k(1.0667, (0.4, 0.1, 0.5), 'snap')
    a.tr('camera', 'rotation').k(1.3, (0, 0, 0)).k(1.8, (-0.7, 0.2, 1.0), 'snap').k(2.0, (0.2, 0, -0.3)).k(2.4667, (0, 0, 0)).k(2.55, (0.25, 0, -0.3), 'snap').k(2.75, (0, 0, 0))
    return a
def reload_tactical():
    return reload_empty('reload_tactical')

# 재장전 소리를 SBW 재블린 소리(3.6초: 1.2 빠짐 · 1.82 끼움 · 2.78 걸림)로 바꿈 (요구 #270) → 동작 시간을 소리 박자에 맞춰 늘림
_reload_build = reload_empty
def reload_empty(name='reload_empty'):
    return _reload_build(name).warp([(0, 0), (0.45, 1.0), (0.58, 1.2), (1.0667, 1.82), (1.8, 2.78), (2.4667, 3.35), (3.5333, 4.3)], 4.3)

# 살펴보기 자세: (시각, 회전, 위치). 돌리는 사이(2.0~2.5, 4.0~4.6)는 낮추고 오른쪽으로 비켜 뒤 완충 덮개가 눈앞을 지나가지 않게
# 살펴보기 자세: (시각, 회전, 위치). ① 조준 장치 왼쪽 면 → 돌리는 사이(2.0~2.6)는 낮추고 앞으로 밀어 뒤 완충 덮개가 눈앞을 지나가지 않게
# → ② 발사관 오른쪽 면(운반 손잡이 · 띠 · 뒤 덮개) → 4.6 돌아옴
INSPECT_KEYS = [(0.7, (14, -22, -30), (2.0, 3.0, -3.0)), (1.5, (16, -25, -33), (2.1, 3.1, -3.1)), (1.7667, (15, -24, -32), (2.1, 3.1, -3.1)),
                (2.1, (8, -4, -8), (-2.0, -8.0, -6.0)), (2.4, (3, 30, -2), (-3.0, -7.0, -12.0)), (2.7, (0, 58, 2), (-2.0, -3.0, -14.0)),
                (3.9, (2, 62, 4), (-2.2, -3.2, -14.5)), (4.2, (4, 30, 0), (-3.0, -7.0, -12.0)), (4.6, (4, 2, 2), (-1.5, -5.0, -4.0)), (5.4, (0, 0, 0), (0, 0, 0))]
def inspect(empty=False):
    """조준 장치 왼쪽 면(렌즈 · 폼) 보기 → 1.77 돌려서 발사관 오른쪽 면(어깨 받침 · 번호) 보기 → 4.4 돌아옴."""
    a = new('inspect_empty' if empty else 'inspect', 5.8667)
    if empty: covers(a, 0, False)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    # 돌리는 사이에 낮추고 앞으로 밀어 뒤 완충 덮개가 눈앞(카메라)을 지나가지 않게 함
    for t_, rv, pv in INSPECT_KEYS: r.k(t_, rv); p.k(t_, pv)
    L = a.hands['lefthand']
    # 돌리는 동안 왼손으로 발사관을 받쳐 듦
    L.c.k(0.5, LEFT_REST, 'lin').k(1.6, LEFT_REST, 'lin').k(2.0, TUBE_GRAB, 'smooth').k(3.9, TUBE_GRAB, 'lin').k(4.6, LEFT_REST, 'smooth')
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

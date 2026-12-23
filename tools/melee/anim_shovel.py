"""삽 1인칭 동작 (잠식 자체 — 원작 키프레임 복사 없음). 5단계: 꺼내기 · 넣기 · 왼쪽 사선 내려치기 2종 · 오른쪽 날 끝 아래 찍기 · 살펴보기 · 대기 · 이동.
피해 시점: 왼쪽 8틱 = 0.40초 · 오른쪽 11틱 = 0.55초. 소방도끼 교훈: 화면 밖으로 들었다가 앞으로 뻗으며 치고, 날 넓은 면이 진행 방향.
모델: D 손잡이 끝(y 0) → 날 끝(y 45.4). 피벗 y 14.0(왼손 바로 아래), 오른손 y 0.5(D 가로대) · 왼손 y 16(자루 가운데). 피벗 → 날 끝 31.4. D 끝은 피벗 뒤 14 → 자세마다 손을 날보다 화면 아래에 두어 D 가 화면 밖(아래)으로 가게.
face=(화면 오른쪽, 위, 앞) = 날 앞면(오목한 면, 모델 −z)이 향할 쪽."""
import sys, os, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_anim import *
from melee_anim import face_roll
GRIP, CAM, LEN = (0, 14.0, 0), (6, 22.0, 12), 31.4
def screen_pose(grip, tip, face):
    sx, sy, dg = grip; g = np.array([-sx * dg, sy * dg, -dg]); tx, ty = tip
    u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - LEN ** 2
    zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_); dv = u * zt - g
    return tuple(dv / np.linalg.norm(dv)), tuple(g - (np.array(GRIP, float) - np.array(CAM, float))), face_roll(dv, face)
IDLE = screen_pose((0.62, -0.72, 12), (-0.4, 0.42), (-0.6, 0.3, -0.7))                # 대기: 자루를 비스듬히 들고 날 앞면이 이쪽
C = Cfg(grip=GRIP, cam=CAM, right=(0, 0.5, 0), left=(0, 16.0, 0), length=LEN, idle=IDLE, snd='encroach_gun:melee/shovel/')
S = C.SND

def draw():
    """꺼내기 (22틱 = 1.1초): 오른쪽 어깨에 걸쳐 멘 삽을 앞으로 내려 → 날이 오른쪽 위에서 들어와 살짝 지나쳤다 돌아옴 → 왼손이 자루를 잡음."""
    a = Melee(C, 'draw', 1.1)
    a.on_screen(0.0, (1.5, 0.75, 9), (1.7, 1.9), ease='lin', face=(-0.3, 0.2, 0.9))          # 어깨 위 (화면 밖 오른쪽 위)
    a.on_screen(0.3, (1.2, 0.3, 11), (1.0, 1.15), ease='in', face=(-0.5, 0.1, 0.85))
    a.on_screen(0.55, (0.85, -0.45, 11), (0.05, 0.75), face=(-0.6, 0.25, -0.2))               # 날이 위에서 들어옴
    a.on_screen(0.78, (0.6, -0.78, 12), (-0.5, 0.35), face=(-0.6, 0.3, -0.7))                # 살짝 지나침
    a.idle_key(1.1)
    L = a.hands['lefthand']; a.free['lefthand'] = [(0, 0.62)]
    L.c.k(0, C.REST['lefthand'][2] + (6, -14, 6), 'lin').k(0.45, C.REST['lefthand'][2] + (6, -14, 6)).k(0.82, C.REST['lefthand'][2], 'out')
    L.aim(0, (0.3, -0.9, 0.3), 0, 'lin').aim(0.45, (0.3, -0.9, 0.3))
    a.tr('camera', 'rotation').k(0.3, (-0.8, -0.4, -0.6)).k(0.6, (1.0, 0.4, 0.6)).k(0.85, (-0.3, 0, -0.2)).k(1.05, (0, 0, 0))
    a.sounds[0.05] = S + 'shovel_draw'; a.sounds[0.75] = S + 'shovel_grip'; a.auto_arms(); return a

def put_away():
    """넣기 (14틱 = 0.7초): 왼손을 놓고 삽을 오른쪽 어깨 위로 걸쳐 멤."""
    a = Melee(C, 'put_away', 0.7); a.idle_key(0, 'lin')
    a.on_screen(0.3, (1.05, 0.0, 12), (0.75, 1.1), face=(-0.5, 0.1, 0.85))
    a.on_screen(0.7, (1.55, 0.8, 9), (1.75, 1.95), ease='in', face=(-0.3, 0.2, 0.9))
    L = a.hands['lefthand']; a.free['lefthand'] = [(0.1, 0.7)]
    L.c.k(0.08, C.REST['lefthand'][2], 'lin').k(0.45, C.REST['lefthand'][2] + (6, -14, 6), 'in'); L.aim(0.1, (0.3, -0.9, 0.3))
    a.sounds[0.0] = S + 'shovel_putaway'; a.auto_arms(); return a

def melee_1():
    """왼쪽 클릭 ① — 사선 내려치기 (0.95초, 맞음 0.40초 = delay 8): 오른쪽 어깨 위로 들어(화면 밖) → 날이 오른쪽 위에서 들어와
    팔을 앞으로 뻗으며 앞 가운데를 비스듬히 내려침 → 왼쪽 아래로 빠짐 → 아래에서 거둬들임. 날 넓은 면(앞면)이 진행 방향."""
    a = new(C, 'melee_1', 0.95)
    a.on_screen(0.16, (1.5, 0.85, 11), (1.6, 1.9), ease='out', face=(-0.4, 0.3, 0.85))
    a.on_screen(0.26, (1.55, 0.9, 11), (1.65, 2.0), face=(-0.4, 0.3, 0.85))                  # 버팀 (무거움)
    a.on_screen(0.32, (1.1, 0.45, 11), (1.0, 1.15), ease='in', face=(-0.45, 0.0, 0.85))
    a.on_screen(0.36, (0.85, -0.25, 10), (0.25, 0.5), ease='lin', face=(-0.5, -0.5, 0.7))      # 날이 오른쪽 위에서 들어옴
    a.on_screen(0.40, (0.6, -0.75, 9), (-0.75, -0.05), ease='lin', face=(-0.25, -0.75, 0.6))   # 앞 가운데 — 맞음
    a.on_screen(0.46, (0.35, -1.0, 9), (-1.15, -0.55), ease='out', face=(-0.2, -0.85, 0.5))
    a.on_screen(0.58, (0.02, -1.05, 11), (-0.9, -1.0), face=(-0.4, -0.8, 0.3))
    a.on_screen(0.76, (0.55, -1.1, 12), (0.2, -0.85), face=(-0.7, -0.2, 0.5))               # 아래에서 거둬들임
    a.idle_key(0.95)
    a.tr('camera', 'rotation').k(0.16, (-2.0, -0.5, -0.6)).k(0.28, (-2.4, -0.6, -0.7)).k(0.40, (3.4, 0.8, 1.6), 'snap').k(0.52, (-0.8, -0.2, -0.4)).k(0.85, (0, 0, 0))
    a.sounds[0.30] = S + 'shovel_swing_1'; a.auto_arms(); return a

def melee_2():
    """왼쪽 클릭 ② — 반대쪽 사선 내려치기: 왼쪽 어깨 위로 넘겨 들었다가 왼쪽 위에서 오른쪽 아래로 (0.40초)."""
    a = new(C, 'melee_2', 0.95)
    a.on_screen(0.16, (-1.9, 1.1, 13), (-1.9, 2.1), ease='out', face=(0.4, 0.3, 0.85))
    a.on_screen(0.26, (-1.95, 1.15, 13), (-1.95, 2.2), face=(0.4, 0.3, 0.85))
    a.on_screen(0.32, (-0.75, 0.45, 11), (-0.7, 1.15), ease='in', face=(0.45, 0.0, 0.85))
    a.on_screen(0.36, (-0.2, -0.25, 10), (0.25, 0.5), ease='lin', face=(0.5, -0.5, 0.7))
    a.on_screen(0.40, (0.1, -0.75, 9), (1.0, -0.05), ease='lin', face=(0.25, -0.75, 0.6))   # 맞음
    a.on_screen(0.46, (0.35, -1.0, 9), (1.35, -0.55), ease='out', face=(0.2, -0.85, 0.5))
    a.on_screen(0.58, (0.5, -1.05, 11), (1.3, -1.0), face=(0.4, -0.8, 0.3))
    a.on_screen(0.76, (0.62, -1.1, 12), (0.75, -0.85), face=(-0.3, -0.2, 0.8))
    a.idle_key(0.95)
    a.tr('camera', 'rotation').k(0.16, (-2.0, 0.5, 0.6)).k(0.28, (-2.4, 0.6, 0.7)).k(0.40, (3.4, -0.8, -1.6), 'snap').k(0.52, (-0.8, 0.2, 0.4)).k(0.85, (0, 0, 0))
    a.sounds[0.30] = S + 'shovel_swing_2'; a.auto_arms(); return a

def melee_3():
    """오른쪽 클릭 — 날 끝으로 아래 찍기 (1.6초, 맞음 0.55초 = delay 11): 삽을 세워 높이 들었다가 →
    앞 아래(발 앞 · 넘어진 적)를 날 끝으로 푹 찍음 → 박힌 채 잠깐 → 비틀어 뽑음. 날 뒷면(골 · 발판)이 이쪽."""
    a = new(C, 'melee_3', 1.6)
    a.on_screen(0.28, (0.7, -0.6, 9), (0.4, 0.75), ease='out', face=(0.0, 0.25, 1.0))      # 세워 높이 듦
    a.on_screen(0.45, (0.72, -0.5, 9), (0.42, 0.9), face=(0.0, 0.25, 1.0))                 # 버팀
    a.on_screen(0.5, (0.55, -0.95, 9), (0.25, 0.05), ease='in', face=(0.0, -0.1, 1.0))
    a.on_screen(0.55, (0.4, -1.35, 8), (0.08, -0.5), ease='lin', face=(0.0, -0.3, 0.95))   # 앞 아래 찍음 — 맞음
    a.on_screen(0.62, (0.4, -1.45, 8), (0.08, -0.58), ease='out', face=(0.0, -0.3, 0.95))  # 박힘
    a.on_screen(0.72, (0.4, -1.42, 8), (0.08, -0.56), face=(0.0, -0.3, 0.95))
    a.on_screen(0.95, (0.4, -1.43, 8), (0.08, -0.57), face=(0.0, -0.3, 0.95))
    a.on_screen(1.1, (0.45, -1.2, 8.5), (0.15, -0.35), ease='out', face=(0.3, -0.25, 0.9))  # 비틀어 뽑음
    a.idle_key(1.6)
    a.tr('camera', 'rotation').k(0.28, (-2.6, 0, 0)).k(0.45, (-3.0, 0, 0)).k(0.55, (5.0, 0.3, -1.2), 'snap').k(0.66, (-1.2, -0.1, 0.4)).k(0.85, (0.3, 0, 0)).k(1.1, (-0.8, 0.4, 0.4)).k(1.35, (0, 0, 0))
    a.sounds[0.47] = S + 'shovel_swing_heavy'; a.sounds[0.55] = S + 'shovel_stab'; a.sounds[1.05] = S + 'shovel_pull'; a.auto_arms(); return a

def inspect():
    """살펴보기 (3.2초): 날을 눈앞으로 당겨 앞면(녹 · 흙)을 봄 → 손안에서 돌려 뒷면(골 · 발판) → 날 끝을 바닥에 툭툭 두 번 쳐 흙을 털고 → 대기."""
    a = new(C, 'inspect', 3.2)
    a.on_screen(0.5, (0.55, -0.95, 7), (-0.55, 0.2), ease='out', face=(0.05, 0.1, -1.0))  # 앞면이 이쪽
    a.on_screen(1.25, (0.55, -0.93, 7), (-0.52, 0.22), face=(0.15, 0.1, -1.0))
    a.on_screen(1.55, (0.55, -0.93, 7), (-0.53, 0.21), face=(1.0, 0.05, 0.0))                # 돌리는 중
    a.on_screen(1.85, (0.55, -0.93, 7), (-0.53, 0.21), face=(0.05, 0.1, 1.0))                # 뒷면이 이쪽
    a.on_screen(2.3, (0.56, -0.93, 7), (-0.5, 0.23), face=(-0.1, 0.1, 1.0))
    a.on_screen(2.5, (0.45, -1.3, 8.5), (0.05, -0.3), ease='in', face=(0.0, -0.3, 0.95))       # 날 끝을 아래로
    a.on_screen(2.58, (0.45, -1.38, 8.5), (0.05, -0.45), ease='out', face=(0.0, -0.3, 0.95))   # 툭
    a.on_screen(2.68, (0.45, -1.3, 8.5), (0.05, -0.32), face=(0.0, -0.3, 0.95))
    a.on_screen(2.76, (0.45, -1.38, 8.5), (0.05, -0.45), ease='out', face=(0.0, -0.3, 0.95))   # 툭
    a.idle_key(3.2)
    a.tr('camera', 'rotation').k(0.5, (0.6, 0.4, 0.2)).k(1.85, (0.3, 0.6, -0.2)).k(2.58, (0.6, 0, 0)).k(2.76, (0.6, 0, 0)).k(3.1, (0, 0, 0))
    a.sounds[0.1] = S + 'shovel_turn'; a.sounds[1.5] = S + 'shovel_turn'; a.sounds[2.58] = S + 'shovel_tap'; a.sounds[2.76] = S + 'shovel_tap'
    a.auto_arms(); return a

ALL = [lambda: static_idle(C), draw, put_away, melee_1, melee_2, melee_3, inspect, lambda: idle(C)] + run_set(C, (-20, 0, -40), (-2, -3, -1)) + walk_set(C, 1.1)
if __name__ == '__main__': print('ok', export(ALL, sys.argv[1]))

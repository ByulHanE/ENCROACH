"""도로 표지판 1인칭 동작 (잠식 자체 — 원작 키프레임 복사 없음). 5단계: 꺼내기 · 넣기 · 왼쪽 가로 휩쓸기 2종 · 오른쪽 판 면 내려찍기 · 살펴보기 · 대기 · 이동.
피해 시점: 왼쪽 10틱 = 0.50초 · 오른쪽 14틱 = 0.70초. 교훈: 화면과 나란히 쓸지 말고 앞쪽 멀리서 둥글게 휩쓸기, 판은 비스듬히 기울여 면이 보이게.
모델: 기둥 아래 끝(y 0) → 위 끝(y 50.6), 판 가운데 y 40 (반지름 11, 판 앞면 = 모델 −z). 피벗 y 8.0(앞손), 뒷손 y 1.5. 피벗 → 판 가운데 32.
on_screen 의 tip = 판 가운데. face=(화면 오른쪽, 위, 앞) = 표지 면이 향할 쪽."""
import sys, os, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_anim import *
from melee_anim import face_roll
GRIP, CAM, LEN = (0, 8.0, 0), (6, 16.0, 12), 32.0
def screen_pose(grip, tip, face):
    sx, sy, dg = grip; g = np.array([-sx * dg, sy * dg, -dg]); tx, ty = tip
    u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - LEN ** 2
    zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_); dv = u * zt - g
    return tuple(dv / np.linalg.norm(dv)), tuple(g - (np.array(GRIP, float) - np.array(CAM, float))), face_roll(dv, face)
IDLE = screen_pose((0.7, -0.8, 13), (-0.2, 0.32), (-0.3, 0.2, -0.95))      # 대기: 기둥을 비스듬히 들고 표지 면이 이쪽
C = Cfg(grip=GRIP, cam=CAM, right=(0, 1.5, 0), left=(0, 8.0, 0), length=LEN, idle=IDLE, snd='encroach_gun:melee/road_sign/')
S = C.SND
IDLE_FACE = (-0.3, 0.2, -0.95)

def draw():
    """꺼내기 (26틱 = 1.3초): 등 뒤 · 오른쪽 어깨에서 끌어 올려 앞으로 → 판이 오른쪽 위에서 들어와 살짝 지나쳤다 돌아옴 → 두 손."""
    a = Melee(C, 'draw', 1.3)
    a.on_screen(0.0, (1.5, 0.7, 9), (1.75, 1.8), ease='lin', face=(-0.3, 0.2, 0.9))
    a.on_screen(0.35, (1.2, 0.25, 11), (1.05, 1.1), ease='in', face=(-0.5, 0.1, 0.85))
    a.on_screen(0.65, (0.9, -0.5, 12), (0.1, 0.7), face=(-0.6, 0.25, -0.5))                 # 판이 오른쪽 위에서 들어옴
    a.on_screen(0.9, (0.68, -0.85, 13), (-0.32, 0.25), face=(-0.35, 0.2, -0.9))             # 무게로 살짝 지나침
    a.idle_key(1.3)
    L = a.hands['lefthand']; a.free['lefthand'] = [(0, 0.7)]
    L.c.k(0, C.REST['lefthand'][2] + (6, -14, 6), 'lin').k(0.5, C.REST['lefthand'][2] + (6, -14, 6)).k(0.92, C.REST['lefthand'][2], 'out')
    L.aim(0, (0.3, -0.9, 0.3), 0, 'lin').aim(0.5, (0.3, -0.9, 0.3))
    a.tr('camera', 'rotation').k(0.35, (-0.8, -0.4, -0.6)).k(0.7, (1.2, 0.5, 0.8)).k(0.95, (-0.4, 0, -0.2)).k(1.2, (0, 0, 0))
    a.sounds[0.05] = S + 'sign_draw'; a.sounds[0.85] = S + 'sign_grip'; a.auto_arms(); return a

def put_away():
    """넣기 (16틱 = 0.8초): 왼손을 놓고 오른쪽 어깨 뒤로 넘겨 멤."""
    a = Melee(C, 'put_away', 0.8); a.idle_key(0, 'lin')
    a.on_screen(0.35, (1.05, 0.0, 12), (0.8, 1.1), face=(-0.5, 0.1, 0.85))
    a.on_screen(0.8, (1.55, 0.75, 9), (1.8, 1.9), ease='in', face=(-0.3, 0.2, 0.9))
    L = a.hands['lefthand']; a.free['lefthand'] = [(0.1, 0.8)]
    L.c.k(0.08, C.REST['lefthand'][2], 'lin').k(0.5, C.REST['lefthand'][2] + (6, -14, 6), 'in'); L.aim(0.1, (0.3, -0.9, 0.3))
    a.sounds[0.0] = S + 'sign_putaway'; a.auto_arms(); return a

def melee_1():
    """왼쪽 클릭 ① — 오른쪽 → 왼쪽 가로 크게 휩쓸기 (1.25초, 맞음 0.50초 = delay 10): 오른쪽 어깨 뒤로 크게 젖힘(화면 밖) →
    판이 오른쪽에서 들어와 앞쪽 멀리서 둥글게 화면을 가로지름 → 왼쪽 밖으로 빠짐(무게에 끌려감) → 아래로 돌아옴.
    판은 진행 방향(왼쪽)으로 면을 세우되 이쪽으로 조금 기울여 표지 면이 비스듬히 보임."""
    a = new(C, 'melee_1', 1.25)
    a.on_screen(0.22, (1.2, -0.7, 11), (1.7, -0.1), ease='out', face=(-0.7, 0.1, 0.7))     # 오른쪽 뒤로 젖힘 (화면 밖)
    a.on_screen(0.36, (1.25, -0.68, 11), (1.75, -0.08), face=(-0.7, 0.1, 0.7))                   # 버팀 (무거움)
    a.on_screen(0.44, (0.85, -0.8, 12), (0.95, -0.15), ease='in', face=(-0.8, 0.05, -0.55))  # 판이 오른쪽에서 들어옴
    a.on_screen(0.50, (0.45, -0.9, 12), (-0.05, -0.2), ease='lin', face=(-0.75, 0.05, -0.65))  # 앞 가운데 — 맞음
    a.on_screen(0.56, (0.1, -0.95, 12), (-0.95, -0.25), ease='out', face=(-0.7, 0.0, -0.7))
    a.on_screen(0.68, (-0.15, -1.0, 12), (-1.65, -0.3), face=(-0.6, 0.0, -0.8))             # 왼쪽 밖으로 끌려감
    a.on_screen(0.9, (0.3, -1.1, 12), (-0.6, -0.5), face=(-0.4, 0.2, -0.9))                # 아래로 돌아옴
    a.idle_key(1.25)
    a.tr('camera', 'rotation').k(0.22, (-0.8, -1.5, -1.2)).k(0.36, (-1.0, -1.8, -1.4)).k(0.50, (1.2, 2.6, 2.2), 'snap').k(0.66, (0.2, 1.2, 0.6)).k(1.0, (0, 0, 0))
    a.sounds[0.40] = S + 'sign_swing_1'; a.auto_arms(); return a

def melee_2():
    """왼쪽 클릭 ② — 왼쪽 → 오른쪽 되돌려 휩쓸기 (1.25초, 맞음 0.50초): 왼쪽 어깨 쪽으로 넘겨 들었다가 앞쪽 멀리서 오른쪽으로 크게."""
    a = new(C, 'melee_2', 1.25)
    a.on_screen(0.22, (-0.95, -0.95, 12), (-1.75, -0.15), ease='out', face=(0.7, 0.1, 0.7))
    a.on_screen(0.36, (-0.97, -0.93, 12), (-1.8, -0.12), face=(0.7, 0.1, 0.7))
    a.on_screen(0.44, (-0.4, -0.92, 12), (-0.9, -0.18), ease='in', face=(0.5, 0.05, -0.85))
    a.on_screen(0.50, (-0.05, -0.92, 12), (0.3, -0.22), ease='lin', face=(0.4, 0.05, -0.9))   # 맞음
    a.on_screen(0.56, (0.3, -0.95, 12), (1.05, -0.27), ease='out', face=(0.4, 0.0, -0.9))
    a.on_screen(0.68, (0.7, -0.98, 12), (1.7, -0.32), face=(0.4, 0.0, -0.9))
    a.on_screen(0.9, (0.85, -1.05, 12), (0.5, -0.3), face=(-0.1, 0.2, -0.95))
    a.idle_key(1.25)
    a.tr('camera', 'rotation').k(0.22, (-0.8, 1.5, 1.2)).k(0.36, (-1.0, 1.8, 1.4)).k(0.50, (1.2, -2.6, -2.2), 'snap').k(0.66, (0.2, -1.2, -0.6)).k(1.0, (0, 0, 0))
    a.sounds[0.40] = S + 'sign_swing_2'; a.auto_arms(); return a

def melee_3():
    """오른쪽 클릭 — 판 면으로 정면 내려찍기 (1.9초, 맞음 0.70초 = delay 14): 오른쪽 머리 위로 크게 들어(화면 밖) → 판이 위에서 떨어지며
    앞 아래를 판 면으로 '쾅' → 땅에 닿은 채 잠깐 → 다시 들어 대기. 판 뒷면(고정 쇠)이 보임."""
    a = new(C, 'melee_3', 1.9)
    a.on_screen(0.35, (1.8, 1.0, 12), (1.6, 2.2), ease='out', face=(-0.2, 0.3, 0.93))       # 머리 위로 크게 (화면 밖)
    a.on_screen(0.55, (1.85, 1.05, 12), (1.65, 2.3), face=(-0.2, 0.3, 0.93))                 # 버팀
    a.on_screen(0.64, (0.95, 0.2, 11), (0.4, 1.05), ease='in', face=(-0.1, -0.2, 0.97))    # 판이 위에서 떨어짐
    a.on_screen(0.70, (0.42, -0.95, 9), (0.05, -0.45), ease='lin', face=(0.0, -0.75, 0.65))  # 앞 아래를 쾅 — 맞음
    a.on_screen(0.76, (0.42, -1.02, 9), (0.05, -0.56), ease='out', face=(0.0, -0.8, 0.6))   # 튕김
    a.on_screen(0.84, (0.42, -0.99, 9), (0.05, -0.51), face=(0.0, -0.78, 0.62))
    a.on_screen(1.15, (0.42, -1.0, 9), (0.05, -0.53), face=(0.0, -0.78, 0.62))
    a.on_screen(1.45, (0.55, -0.85, 11), (-0.1, 0.05), face=(-0.2, -0.2, -0.95))   # 다시 들어 올림
    a.idle_key(1.9)
    a.tr('camera', 'rotation').k(0.35, (-2.8, 0, 0)).k(0.55, (-3.2, 0, 0)).k(0.70, (5.5, 0.4, -1.5), 'snap').k(0.8, (-1.5, -0.1, 0.5)).k(0.95, (0.4, 0, 0)).k(1.2, (0, 0, 0))
    a.sounds[0.6] = S + 'sign_swing_heavy'; a.sounds[0.71] = S + 'sign_wobble'; a.auto_arms(); return a

def inspect():
    """살펴보기 (3.4초): 판을 눈앞으로 당겨 표지 면(벗겨진 칠 · 총알 구멍) → 돌려 뒷면(고정 쇠 · 볼트) → 다시 앞면 → 손가락으로 판을 튕김(웅 · 떨림) → 대기."""
    a = new(C, 'inspect', 3.4)
    a.on_screen(0.6, (0.5, -1.0, 8), (-0.35, 0.15), ease='out', face=(0.05, 0.1, -1.0))     # 표지 면이 이쪽
    a.on_screen(1.3, (0.5, -0.98, 8), (-0.32, 0.18), face=(0.15, 0.1, -1.0))
    a.on_screen(1.6, (0.5, -0.98, 8), (-0.33, 0.17), face=(1.0, 0.05, 0.0))                  # 돌리는 중
    a.on_screen(1.9, (0.5, -0.98, 8), (-0.33, 0.17), face=(0.05, 0.1, 1.0))                  # 뒷면
    a.on_screen(2.3, (0.51, -0.98, 8), (-0.3, 0.19), face=(-0.1, 0.1, 1.0))
    a.on_screen(2.55, (0.5, -0.98, 8), (-0.33, 0.17), face=(0.0, 0.1, -1.0))                 # 다시 앞면
    for k, t in enumerate((2.7, 2.76, 2.82, 2.88, 2.96)):                                    # 튕김 → 떨림 (점점 작게)
        amp = 0.05 * (0.6 ** k) * (1 if k % 2 == 0 else -1)
        a.on_screen(t, (0.5, -0.98, 8), (-0.33 + amp, 0.17 + amp * 0.5), face=(0.0, 0.1, -1.0))
    a.idle_key(3.4)
    a.tr('camera', 'rotation').k(0.6, (0.6, 0.4, 0.2)).k(1.9, (0.3, 0.6, -0.2)).k(2.55, (0.4, 0.2, 0)).k(3.3, (0, 0, 0))
    a.sounds[0.1] = S + 'sign_turn'; a.sounds[1.55] = S + 'sign_turn'; a.sounds[2.68] = S + 'sign_wobble'
    a.auto_arms(); return a

ALL = [lambda: static_idle(C), draw, put_away, melee_1, melee_2, melee_3, inspect, lambda: idle(C)] + run_set(C, (-18, 0, -35), (-2, -3, -1)) + walk_set(C, 1.2)
if __name__ == '__main__': print('ok', export(ALL, sys.argv[1]))

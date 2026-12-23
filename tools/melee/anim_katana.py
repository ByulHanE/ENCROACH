"""카타나 1인칭 동작 (잠식 자체 — 원작 키프레임 복사 없음). 5단계: 꺼내기 · 넣기 · 왼쪽 베기 2종 · 오른쪽 내려베기 · 살펴보기 · 대기 · 이동.
피해 시점(index delay): 왼쪽 4틱 = 0.20초 · 오른쪽 11틱 = 0.55초. 소방도끼 교훈: 앞으로 뻗으며 베고, 칼날이 진행 방향.
모델: 손잡이 끝(y 0) → 칼끝(y 37.4). 피벗 y 5.0, 오른손 y 7.6(코등이 밑) · 왼손 y 2.0(손잡이 끝). 피벗 → 칼끝 32.4.
칼날(모델 −z)이 향할 쪽 = face=(화면 오른쪽, 위, 앞)."""
import sys, os, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_anim import *
from melee_anim import face_roll
GRIP, CAM, LEN = (0, 5.0, 0), (6, 13.0, 12), 32.4
def screen_pose(grip, tip, face):
    """on_screen 과 같은 계산으로 (방향, 위치, 비틀기) — 대기 자세(Cfg.idle)용."""
    sx, sy, dg = grip; g = np.array([-sx * dg, sy * dg, -dg]); tx, ty = tip
    u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - LEN ** 2
    zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_); dv = u * zt - g
    return tuple(dv / np.linalg.norm(dv)), tuple(g - (np.array(GRIP, float) - np.array(CAM, float))), face_roll(dv, face)
IDLE = screen_pose((0.6, -0.55, 12), (-0.5, 0.35), (-0.55, -0.8, 0.0))              # 중단 자세: 손 오른쪽 아래, 칼끝 화면 가운데 위, 날 아래
C = Cfg(grip=GRIP, cam=CAM, right=(0, 7.6, 0), left=(0, 2.0, 0), length=LEN, idle=IDLE, snd='encroach_gun:melee/katana/')
S = C.SND

EDGE_UP = (0.15, 0.9, 0.35)                                                         # 칼집에서 뽑을 때 · 넣을 때 (날이 위)

def draw():
    """꺼내기 (draw_time 18틱 = 0.9초): 왼쪽 허리 칼집에서 날을 위로 한 채 비스듬히 뽑아 올림 → 손목을 돌려 날을 아래로 → 중단 자세.
    왼손은 처음에 칼집을 잡고 있다가(화면 밖) 0.55초에 손잡이 끝으로 옴."""
    a = Melee(C, 'draw', 0.9)
    a.on_screen(0.0, (-0.35, -1.35, 9), (-1.5, -1.15), ease='lin', face=EDGE_UP)          # 화면 밖 왼쪽 아래 (칼집 속)
    a.on_screen(0.12, (-0.1, -1.15, 9.5), (-1.45, -0.95), ease='in', face=EDGE_UP)
    a.on_screen(0.32, (0.35, -0.75, 10.5), (-0.9, -0.05), ease='out', face=EDGE_UP)       # 뽑아 올림 (칼날이 화면을 가로질러 위로)
    a.on_screen(0.40, (0.5, -0.62, 11), (-0.75, 0.25), face=(-0.6, 0.65, 0.3))
    a.on_screen(0.48, (0.6, -0.5, 11.5), (-0.45, 0.48), face=(-1.0, 0.0, 0.15))           # 손목을 돌리는 중
    a.on_screen(0.64, (0.62, -0.53, 12), (-0.55, 0.4), face=(-0.5, -0.85, 0.0))           # 날 아래 — 살짝 지나침
    a.idle_key(0.9)
    L = a.hands['lefthand']; a.free['lefthand'] = [(0, 0.55)]
    L.c.k(0, C.REST['lefthand'][2] + (-4, -10, 4), 'lin').k(0.4, C.REST['lefthand'][2] + (-4, -10, 4)).k(0.68, C.REST['lefthand'][2], 'out')
    L.aim(0, (0.3, -0.9, 0.3), 0, 'lin').aim(0.4, (0.3, -0.9, 0.3))
    a.tr('camera', 'rotation').k(0.3, (-0.8, 0.6, 0.6)).k(0.55, (0.5, -0.3, -0.3)).k(0.85, (0, 0, 0))
    a.sounds[0.05] = S + 'katana_draw'; a.sounds[0.62] = S + 'katana_grip'; a.auto_arms(); return a

def put_away():
    """넣기 (put_away_time 12틱 = 0.6초): 날을 위로 돌리며 왼쪽 허리로 내려 칼집에 꽂음."""
    a = Melee(C, 'put_away', 0.6); a.idle_key(0, 'lin')
    a.on_screen(0.18, (0.35, -0.75, 10.5), (-0.85, 0.0), face=(-1.0, 0.0, 0.15))
    a.on_screen(0.36, (-0.05, -1.1, 9.5), (-1.35, -0.85), ease='in', face=EDGE_UP)
    a.on_screen(0.6, (-0.35, -1.4, 9), (-1.5, -1.2), face=EDGE_UP)
    L = a.hands['lefthand']; a.free['lefthand'] = [(0.12, 0.6)]
    L.c.k(0.1, C.REST['lefthand'][2], 'lin').k(0.4, C.REST['lefthand'][2] + (-4, -10, 4), 'in'); L.aim(0.12, (0.3, -0.9, 0.3))
    a.sounds[0.2] = S + 'katana_sheathe'; a.auto_arms(); return a

def melee_1():
    """왼쪽 클릭 ① — 오른쪽 위 → 왼쪽 아래 대각선 베기 (0.65초, 맞음 0.20초 = delay 4틱).
    오른쪽 어깨 위로 짧게 들었다가 팔을 앞으로 뻗으며 칼끝이 화면을 비스듬히 크게 가로지름. 칼날은 늘 진행 방향(왼쪽 아래 앞)."""
    a = new(C, 'melee_1', 0.65)
    a.on_screen(0.10, (1.5, 0.5, 13), (0.75, 1.15), ease='out', face=(-0.55, 0.3, 0.75))   # 오른쪽 어깨 위로 듦 (칼끝 화면 밖 위)
    a.on_screen(0.16, (0.95, 0.05, 12), (0.15, 0.62), ease='in', face=(-0.65, -0.3, 0.7))
    a.on_screen(0.20, (0.42, -0.4, 11), (-0.6, 0.1), ease='lin', face=(-0.6, -0.7, 0.35))    # 가운데를 비스듬히 — 맞음
    a.on_screen(0.25, (0.18, -0.68, 11), (-1.15, -0.4), ease='out', face=(-0.4, -0.85, 0.3))
    a.on_screen(0.34, (0.02, -0.88, 11.5), (-1.4, -0.85), face=(-0.3, -0.9, 0.3))            # 왼쪽 아래까지 흘림
    a.on_screen(0.48, (0.35, -0.85, 12), (-0.9, -0.25), face=(-0.5, -0.85, 0.1))             # 거둬들임 (아래쪽으로)
    a.idle_key(0.65)
    a.tr('camera', 'rotation').k(0.1, (-0.8, -0.4, -0.5)).k(0.20, (1.2, 0.6, 1.0), 'snap').k(0.32, (-0.3, -0.2, -0.3)).k(0.55, (0, 0, 0))
    a.sounds[0.11] = S + 'katana_swing_1'; a.auto_arms(); return a

def melee_2():
    """왼쪽 클릭 ② — 왼쪽 아래 → 오른쪽 위 걷어 베기 (0.65초, 맞음 0.20초). 칼을 왼쪽 아래로 내렸다가 날을 위로 세워 올려 벰."""
    a = new(C, 'melee_2', 0.65)
    a.on_screen(0.10, (0.05, -0.8, 11), (-1.35, -0.55), ease='out', face=(0.3, 0.85, 0.4))   # 왼쪽 아래로 내림 (날 위)
    a.on_screen(0.16, (0.2, -0.68, 11), (-0.95, 0.05), ease='in', face=(0.5, 0.8, 0.3))
    a.on_screen(0.20, (0.42, -0.5, 11), (-0.35, 0.5), ease='lin', face=(0.7, 0.65, 0.25))     # 가운데를 올려 벰 — 맞음
    a.on_screen(0.25, (0.7, -0.28, 11), (0.45, 0.85), ease='out', face=(0.85, 0.4, 0.3))
    a.on_screen(0.34, (0.95, -0.1, 11.5), (1.2, 1.05), face=(0.85, 0.3, 0.4))                 # 오른쪽 위로 빠짐
    a.on_screen(0.48, (0.75, -0.3, 12), (0.4, 0.75), face=(-0.2, -0.9, 0.2))                  # 날을 아래로 돌리며 내려옴
    a.idle_key(0.65)
    a.tr('camera', 'rotation').k(0.1, (0.6, 0.4, 0.5)).k(0.20, (-1.0, -0.6, -1.0), 'snap').k(0.32, (0.3, 0.2, 0.3)).k(0.55, (0, 0, 0))
    a.sounds[0.11] = S + 'katana_swing_2'; a.auto_arms(); return a

def melee_3():
    """오른쪽 클릭 — 정면 크게 내려베기 (1.5초, 맞음 0.55초 = delay 11틱): 오른쪽 머리 위로 크게 들어(손 · 칼 화면 밖) →
    앞으로 뻗으며 정면을 내려벰 (칼이 화면에 보이게 살짝 왼쪽 아래로 기울여 끝남) → 아래에서 멈춤 → 칼을 털어(피 털기) 중단 자세."""
    a = new(C, 'melee_3', 1.5)
    a.on_screen(0.3, (1.5, 0.9, 10), (1.45, 2.0), ease='out', face=(-0.3, 0.25, 0.9))       # 머리 위로 크게 듦 (손 · 칼 화면 위 밖)
    a.on_screen(0.45, (1.55, 0.95, 10), (1.5, 2.1), face=(-0.3, 0.25, 0.9))               # 버팀
    a.on_screen(0.5, (0.75, 0.25, 10), (0.45, 0.95), ease='in', face=(-0.3, -0.2, 0.93))
    a.on_screen(0.55, (0.38, -0.5, 10.5), (-0.3, -0.1), ease='lin', face=(-0.35, -0.75, 0.55))  # 정면 내려벰 — 맞음
    a.on_screen(0.62, (0.3, -0.72, 10.5), (-0.6, -0.62), ease='out', face=(-0.3, -0.85, 0.4))
    a.on_screen(0.85, (0.31, -0.7, 10.5), (-0.58, -0.58), face=(-0.3, -0.85, 0.4))            # 멈춤 (잔심)
    a.on_screen(1.0, (0.5, -0.7, 11), (1.1, -0.45), ease='in', face=(0.6, -0.75, 0.2))     # 칼 털기 — 오른쪽으로 휙
    a.on_screen(1.1, (0.6, -0.8, 11), (1.3, -0.8), ease='out', face=(0.6, -0.75, 0.2))
    a.idle_key(1.5)
    a.tr('camera', 'rotation').k(0.3, (-2.5, 0, 0)).k(0.45, (-2.8, 0, 0)).k(0.55, (4.0, 0.3, -0.8), 'snap').k(0.68, (-1.0, -0.1, 0.3)).k(0.9, (0.3, 0, 0)).k(1.05, (0, 0.6, 0.5)).k(1.3, (0, 0, 0))
    a.sounds[0.47] = S + 'katana_swing_heavy'; a.sounds[0.98] = S + 'katana_flick'; a.auto_arms(); return a

def inspect():
    """살펴보기 (3.2초): 칼을 눈앞에 가로로 눕혀 옆면(담금질 무늬) → 칼등을 굴려 반대 면 → 칼끝을 당겨 날선을 빛에 비춰 봄 → 손목으로 한 번 털고 중단 자세."""
    a = new(C, 'inspect', 3.2)
    a.on_screen(0.5, (0.5, -0.45, 10), (-1.0, 0.02), ease='out', face=(0.0, -1.0, 0.1))     # 가로로 눕힘 — 날 아래, 옆면
    a.on_screen(1.2, (0.48, -0.43, 10), (-0.97, 0.05), face=(0.05, -1.0, 0.1))
    a.on_screen(1.45, (0.48, -0.43, 10), (-0.98, 0.04), face=(0.05, 0.05, 1.0))             # 굴리는 중 (날이 저쪽)
    a.on_screen(1.7, (0.48, -0.42, 10), (-0.97, 0.06), face=(0.0, 1.0, 0.1))                # 반대 면 (날 위)
    a.on_screen(2.2, (0.47, -0.42, 10), (-0.95, 0.08), face=(-0.05, 1.0, 0.1))
    a.on_screen(2.5, (0.45, -0.55, 8.5), (-0.35, 0.25), face=(0.35, 0.4, -0.85))            # 칼끝을 당겨 날선을 이쪽으로
    a.on_screen(2.75, (0.45, -0.55, 8.5), (-0.38, 0.28), face=(0.55, 0.25, -0.8))           # 빛에 비춰 봄
    a.on_screen(2.92, (0.6, -0.6, 11), (0.5, -0.1), ease='in', face=(0.85, -0.45, 0.2))     # 손목 털기
    a.idle_key(3.2)
    a.tr('camera', 'rotation').k(0.5, (0.6, 0.4, 0.2)).k(1.7, (0.3, 0.6, -0.2)).k(2.5, (-0.6, 0.5, 0.2)).k(2.92, (0.3, -0.3, -0.2)).k(3.1, (0, 0, 0))
    a.sounds[0.1] = S + 'katana_turn'; a.sounds[1.4] = S + 'katana_turn'; a.sounds[2.55] = S + 'katana_edge'; a.sounds[2.88] = S + 'katana_flick'
    a.auto_arms(); return a

ALL = [lambda: static_idle(C), draw, put_away, melee_1, melee_2, melee_3, inspect, lambda: idle(C)] + run_set(C, (-20, 0, -40), (-2, -3, -1)) + walk_set(C, 1.0)
if __name__ == '__main__': print('ok', export(ALL, sys.argv[1]))

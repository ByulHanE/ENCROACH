"""곤봉 4종 1인칭 동작 (잠식 자체 — 원작 키프레임 복사 없음). 한 손 무기: 오른손만, 왼손은 크기 0 으로 숨김.
  python3 anim_baton.py <kind> <out.json>     kind = wood_club | pipe_club | riot_baton | expandable_baton
5단계: 꺼내기(삼단봉 철컥 펼침) · 넣기(접기) · 왼쪽 빠른 내려치기 2종 · 오른쪽 찌르고 밀쳐내기 · 살펴보기 · 대기 · 이동.
시간은 종류마다 index 수치(쿨 · delay)에 맞춤 — TM 표. 피벗 y 2.6(오른손) → 끝까지 LEN.
face=(화면 오른쪽, 위, 앞) = 모델 −z 가 향할 쪽 (곤봉은 둥글어 크게 상관없음 · 삼단봉 끝 · 쇠파이프 마개 방향만)."""
import sys, os, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_anim import *
from melee_anim import face_roll
KINDS = ('wood_club', 'pipe_club', 'riot_baton', 'expandable_baton')
KIND = sys.argv[1] if len(sys.argv) > 1 and sys.argv[1] in KINDS else os.environ.get('BATON', 'wood_club')
GRIP, CAM = (0, 2.6, 0), (6, 10.6, 12)
LEN = {'wood_club': 18.0, 'pipe_club': 19.3, 'riot_baton': 19.4, 'expandable_baton': 19.1}[KIND]
def screen_pose(grip, tip, face):
    sx, sy, dg = grip; g = np.array([-sx * dg, sy * dg, -dg]); tx, ty = tip
    u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - LEN ** 2
    zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_); dv = u * zt - g
    return tuple(dv / np.linalg.norm(dv)), tuple(g - (np.array(GRIP, float) - np.array(CAM, float))), face_roll(dv, face)
IDLE = screen_pose((0.6, -0.72, 7.5), (-0.1, 0.12), (-0.6, 0.2, -0.7))      # 대기: 오른손 오른쪽 아래, 곤봉 끝이 화면 가운데 위쪽
C = Cfg(grip=GRIP, cam=CAM, right=(0, 2.6, 0), left=(0, 2.6, 0), length=LEN, idle=IDLE, snd=f'encroach_gun:melee/{KIND}/')
S = C.SND
_new, _static = new, static_idle
def one_hand(a):
    """왼손 숨김 (크기 0) — 한 손 무기."""
    a.hands['lefthand'].scale = (0, 0, 0); a.free['lefthand'] = [(0, a.length)]; return a
def new(cfg, name, length): return one_hand(_new(cfg, name, length))
def static_idle(cfg):
    a = one_hand(Melee(cfg, 'static_idle', 0.1)); a.idle_key(0, 'lin'); a.loop = True; a.auto_arms(); return a
# 종류별 시간 (초): 왼쪽 길이 = 쿨다운, 맞음 = delay, 오른쪽 길이 · 맞음, 꺼내기 · 넣기
TM = {'wood_club': dict(L=0.55, LH=0.20, R=1.1, RH=0.35, DR=0.7, PU=0.5),
      'pipe_club': dict(L=0.65, LH=0.25, R=1.2, RH=0.40, DR=0.8, PU=0.5),
      'riot_baton': dict(L=0.5, LH=0.20, R=1.0, RH=0.35, DR=0.7, PU=0.5),
      'expandable_baton': dict(L=0.5, LH=0.20, R=1.0, RH=0.35, DR=0.7, PU=0.5)}[KIND]
TELE = KIND == 'expandable_baton'
SEG2, SEG3 = 7.0, 5.6                     # 접힐 때 마디가 들어가는 길이 (seg2 는 손잡이 안으로, seg3 는 seg2 안으로)

def tele(a, keys):
    """삼단봉 마디: keys = [(t, 펼침 0~1, ease)]."""
    if not TELE: return
    p2, p3 = a.tr('seg2', 'position'), a.tr('seg3', 'position')
    for t, e, ease in keys:
        p2.k(t, (0, -SEG2 * (1 - e), 0), ease); p3.k(t, (0, -SEG3 * (1 - e), 0), ease)

def draw():
    """꺼내기: 오른쪽 허리에서 뽑아 손목으로 휙 돌려 잡음. 삼단봉은 휘두르는 순간 '철컥' 펼쳐짐."""
    D = TM['DR']; a = one_hand(Melee(C, 'draw', D))
    a.on_screen(0.0, (1.05, -1.25, 7), (1.45, -0.7), ease='lin', face=(-0.6, 0.2, -0.7))      # 화면 밖 오른쪽 아래 (허리)
    a.on_screen(D * 0.36, (0.8, -0.85, 7.5), (0.75, -0.1), ease='in', face=(-0.6, 0.2, -0.7))
    a.on_screen(D * 0.52, (0.62, -0.62, 7.5), (-0.35, 0.3), ease='out', face=(-0.6, 0.2, -0.7))  # 손목으로 휙 — 살짝 지나침
    a.idle_key(D)
    tele(a, [(0, 0, 'lin'), (D * 0.38, 0, 'lin'), (D * 0.5, 1, 'out')])
    a.tr('camera', 'rotation').k(D * 0.5, (0.8, -0.4, -0.5)).k(D * 0.8, (-0.2, 0, 0)).k(D, (0, 0, 0))
    a.sounds[0.0] = S + 'baton_draw'
    if TELE: a.sounds[round(D * 0.44, 2)] = S + 'baton_snap'
    a.auto_arms(); return a

def put_away():
    """넣기: (삼단봉은 끝을 아래로 툭 쳐 접고) 오른쪽 허리로."""
    P = TM['PU']; a = new(C, 'put_away', P)
    if TELE:
        a.on_screen(P * 0.3, (0.6, -0.72, 7.5), (-0.35, -0.6), ease='in', face=(-0.6, 0.2, -0.7))   # 끝을 아래로 툭
        tele(a, [(0, 1, 'lin'), (P * 0.28, 1, 'lin'), (P * 0.4, 0, 'out'), (P, 0, 'lin')])
        a.sounds[round(P * 0.3, 2)] = S + 'baton_snap'
    a.on_screen(P, (1.05, -1.3, 7), (1.45, -0.75), ease='in', face=(-0.6, 0.2, -0.7))
    a.sounds[0.0] = S + 'baton_putaway'; a.auto_arms(); return a

def melee_1():
    """왼쪽 클릭 ① — 오른쪽 위 → 앞 가운데 → 왼쪽 아래로 짧게 끊어 내려치기 (한 손 · 빠름)."""
    L, H = TM['L'], TM['LH']; a = new(C, 'melee_1', L)
    a.on_screen(H * 0.5, (1.35, 0.35, 10), (1.25, 1.25), ease='out', face=(-0.5, 0.2, 0.8))        # 손목을 젖혀 듦
    a.on_screen(H * 0.8, (0.95, -0.05, 9), (0.55, 0.6), ease='in', face=(-0.5, -0.2, 0.8))
    a.on_screen(H, (0.5, -0.58, 8), (-0.15, -0.1), ease='lin', face=(-0.5, -0.6, 0.6))           # 앞 가운데 — 맞음
    a.on_screen(H + 0.05, (0.38, -0.75, 8), (-0.55, -0.55), ease='out', face=(-0.4, -0.8, 0.4))
    a.on_screen(H + 0.13, (0.36, -0.8, 8), (-0.62, -0.65), face=(-0.4, -0.8, 0.4))               # 멈춤 (끊어 침)
    a.idle_key(L)
    a.tr('camera', 'rotation').k(H * 0.5, (-0.5, -0.3, -0.3)).k(H, (1.4, 0.4, 0.8), 'snap').k(H + 0.12, (-0.3, 0, 0)).k(L, (0, 0, 0))
    a.sounds[round(H * 0.55, 2)] = S + 'baton_swing_1'; a.auto_arms(); return a

def melee_2():
    """왼쪽 클릭 ② — 왼쪽 위(손등 쪽) → 앞 가운데 → 오른쪽 아래로 되받아 치기."""
    L, H = TM['L'], TM['LH']; a = new(C, 'melee_2', L)
    a.on_screen(H * 0.5, (0.2, 0.2, 11), (-0.75, 0.95), ease='out', face=(0.5, 0.2, 0.8))
    a.on_screen(H * 0.8, (0.3, -0.15, 10), (-0.3, 0.55), ease='in', face=(0.5, -0.2, 0.8))
    a.on_screen(H, (0.55, -0.58, 8), (0.35, -0.12), ease='lin', face=(0.5, -0.6, 0.6))            # 맞음
    a.on_screen(H + 0.05, (0.7, -0.8, 8), (1.35, -0.45), ease='out', face=(0.4, -0.8, 0.4))
    a.on_screen(H + 0.13, (0.72, -0.85, 8), (1.45, -0.6), face=(0.4, -0.8, 0.4))
    a.idle_key(L)
    a.tr('camera', 'rotation').k(H * 0.5, (-0.5, 0.3, 0.3)).k(H, (1.4, -0.4, -0.8), 'snap').k(H + 0.12, (-0.3, 0, 0)).k(L, (0, 0, 0))
    a.sounds[round(H * 0.55, 2)] = S + 'baton_swing_2'; a.auto_arms(); return a

def melee_3():
    """오른쪽 클릭 — 끝으로 명치 찌르기 → 밀쳐내기: 팔을 끌어당겨 곤봉을 겨눴다가 앞으로 곧게 찌르고, 한 번 더 밀어 올려 떼어냄."""
    R, H = TM['R'], TM['RH']; a = new(C, 'melee_3', R)
    a.on_screen(H * 0.45, (0.72, -0.72, 5.5), (0.22, -0.12), ease='out', face=(-0.6, 0.2, -0.7))   # 끌어당겨 겨눔
    a.on_screen(H * 0.85, (0.74, -0.74, 5.2), (0.22, -0.13), face=(-0.6, 0.2, -0.7))
    a.on_screen(H, (0.18, -0.3, 13.5), (0.02, -0.06), ease='lin', face=(-0.6, 0.2, -0.7))         # 앞으로 곧게 — 맞음
    a.on_screen(H + 0.07, (0.15, -0.27, 15), (0.0, -0.04), ease='out', face=(-0.6, 0.2, -0.7))   # 끝까지 밀어 넣음
    a.on_screen(H + 0.22, (0.3, -0.25, 13), (0.15, 0.25), ease='out', face=(-0.6, 0.2, -0.7))    # 밀어 올려 떼어냄
    a.on_screen(H + 0.4, (0.45, -0.5, 10), (0.05, 0.2), face=(-0.6, 0.2, -0.7))
    a.idle_key(R)
    a.tr('camera', 'rotation').k(H * 0.5, (-0.6, 0, 0)).k(H, (1.6, 0.2, 0), 'snap').k(H + 0.22, (-1.2, 0.3, 0.4)).k(H + 0.45, (0.2, 0, 0)).k(R, (0, 0, 0))
    a.tr('camera', 'position').k(H * 0.5, (0, 0, 0.3)).k(H, (0, 0, -0.6), 'snap').k(H + 0.3, (0, 0, 0))
    a.sounds[round(H * 0.6, 2)] = S + 'baton_thrust'; a.auto_arms(); return a

def inspect():
    """살펴보기 (3.0초): 곤봉을 눈앞으로 기울여 끝(피 · 자국)을 보고 → 손목으로 돌려 반대쪽 → 손목 털기 두 번 (무게 느끼기) → 대기."""
    a = new(C, 'inspect', 3.0)
    a.on_screen(0.5, (0.5, -0.7, 6.5), (-0.45, 0.12), ease='out', face=(-0.2, 0.3, -0.9))
    a.on_screen(1.2, (0.52, -0.72, 6.3), (-0.4, 0.18), face=(0.2, 0.3, -0.9))
    a.on_screen(1.5, (0.55, -0.78, 6), (-0.15, 0.35), face=(0.6, 0.2, -0.75))                    # 끝을 가까이 · 돌려 봄
    a.on_screen(2.0, (0.55, -0.78, 6), (-0.13, 0.37), face=(0.9, 0.1, -0.4))
    a.on_screen(2.25, (0.65, -0.55, 8), (0.25, 0.65), ease='in', face=(-0.6, 0.2, -0.7))         # 손목 털기 ①
    a.on_screen(2.35, (0.6, -0.65, 8), (-0.05, 0.05), ease='out', face=(-0.6, 0.2, -0.7))
    a.on_screen(2.5, (0.65, -0.55, 8), (0.25, 0.65), ease='in', face=(-0.6, 0.2, -0.7))          # ②
    a.on_screen(2.6, (0.6, -0.65, 8), (-0.05, 0.05), ease='out', face=(-0.6, 0.2, -0.7))
    a.idle_key(3.0)
    a.tr('camera', 'rotation').k(0.5, (0.5, 0.3, 0.2)).k(2.0, (0.3, 0.5, -0.2)).k(2.35, (0.5, 0, 0)).k(2.6, (0.5, 0, 0)).k(2.9, (0, 0, 0))
    a.sounds[0.1] = S + 'baton_turn'; a.sounds[1.45] = S + 'baton_turn'; a.sounds[2.33] = S + 'baton_tap'; a.sounds[2.58] = S + 'baton_tap'
    a.auto_arms(); return a

def ALL():
    return [lambda: static_idle(C), draw, put_away, melee_1, melee_2, melee_3, inspect, lambda: idle(C)] + run_set(C, (-15, 0, -25), (-1.5, -2, -1)) + walk_set(C, 0.9)
if __name__ == '__main__': print('ok', export(ALL(), sys.argv[-1]))

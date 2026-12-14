"""글록 18C 1인칭 동작 (TaCZ) — 요구 #302 · 5단계.
기준 숫자 = TaCZ 기본 팩 glock_17 동작의 숫자만 참고(손 쉬는 자세 회전 · 슬라이드 후퇴 1.63 · 사격 반동 · 재장전 기울기 · 꺼내기/넣기 경로). 파일 복사 없음.
소리 = TaCZ glock_17 소리 id 를 우리 시각에 맞춰 가리킴.
데이터: 재장전 feed 1.05 / 1.63 · cooldown 1.5 / 1.88, 꺼내기 0.32, 넣기 0.35, 1200rpm(0.05초)."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim
from geolib import Rbed

S, Z0, Y0 = 0.5, 3.0, 5.35
def g(X, dy, Z=0.0): return np.array([Z * S, Y0 + dy * S, Z0 - X * S])      # 설계 cm (X 프레임 뒤 0 → 앞, dy 총열 축 위+, Z 총의 왼쪽+)
def cm(v): return v * S
GA = math.radians(19.0)                                                      # 손잡이 · 탄창 기울기

# ---------- 쉬는 자세 (TaCZ 글록 17 손 회전 숫자 · 닿는 점은 우리 손잡이에 맞춤)
RIGHT_REST = np.array([-0.74, 2.42, -0.95])
LEFT_REST = np.array([1.66, 1.5, -1.45])
REST = {'lefthand': ((-6, 19, 0), (-77.29, -168.44, -0.67), LEFT_REST),
        'righthand': ((6, 19, 0), (-83.42, 173.71, 3.34), RIGHT_REST)}

# ---------- 탄창 · 슬라이드
def MAG_DROP(d): return np.array([0.0, -cm(d) * math.cos(GA), cm(d) * math.sin(GA)])   # 탄창 축 (아래 · 뒤)
def MAG_GRIP(d=0.0): return g(3.0, -12.9, 1.8) + MAG_DROP(d)                # 탄창 바닥 왼쪽 아래 (왼손 · 큰 팔 상자가 손잡이를 가리지 않게)
MAG_SLAP = g(3.0, -13.3, 0.6)                                               # 바닥판 아래 손바닥
PULL = 1.63                                                                 # 슬라이드 후퇴 (geo, 3.3cm)
RACK = g(2.6, 1.6, 0.0)                                                     # 슬라이드 뒤 위 (왼손으로 잡아 당김)

def new(name, length): return Anim(name, length, REST)
_a = new('tmp', 0.1); DL0 = tuple(_a.hands['lefthand'].d0); DR0 = tuple(_a.hands['righthand'].d0)
def W2L(d, rot):
    v = np.asarray(d, float); v /= np.linalg.norm(v); return tuple(Rbed(rot).T @ v)

def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.025, 0.2, 0.2), 'lin')
    return a
def static_bolt_caught():
    a = new('static_bolt_caught', 0.1); a.loop = True
    a.tr('slide', 'position').k(0, (0, 0, PULL), 'lin')
    a.tr('barrel', 'rotation').k(0, (-2.5, 0, 0), 'lin')
    a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin')
    return a

def shoot():
    """1200발/분 = 0.05초마다 → 슬라이드는 0.017 에 뒤 끝, 0.045 에 제자리."""
    a = new('shoot', 0.4); a.hands_on = False
    a.tr('slide', 'position').k(0.0167, (0, 0, PULL), 'snap').k(0.045, (0, 0, 0), 'in')
    a.tr('barrel', 'rotation').k(0.0167, (-2.5, 0, 0), 'snap').k(0.04, (-2.5, 0, 0), 'lin').k(0.05, (0, 0, 0))
    a.tr('barrel', 'position').k(0.0167, (0, 0, 0.18), 'snap').k(0.045, (0, 0, 0), 'in')
    a.tr('trigger', 'rotation').k(0.008, (-9, 0, 0), 'snap').k(0.05, (0, 0, 0))
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0167, (-7, 0.6, 2.2), 'snap').k(0.075, (-3.2, 0.5, 0.4)).k(0.15, (0, -0.1, -1.6)).k(0.22, (0.7, 0, 0.8)).k(0.3, (-0.3, 0, 0.3)).k(0.4, (0, 0, 0))
    p.k(0.0167, (0, 0, 0.85), 'snap').k(0.065, (0, 0.12, 0.38)).k(0.12, (0, 0.05, -0.15)).k(0.2, (0, -0.04, 0.12)).k(0.3, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.0167, (0.35, 0.08, 0.5), 'snap').k(0.06, (-0.15, -0.05, -0.3)).k(0.12, (0.06, 0, 0.18)).k(0.2, (0, 0, 0))
    return a

def draw():
    a = new('draw', 0.7)
    a.tr('root', 'rotation').k(0, (47.5, 0, 0), 'lin').k(0.2, (-6.7, -5.2, 7.6), 'out').k(0.27, (-6.8, -3.7, 5.6)).k(0.43, (1.1, 0, 0)).k(0.56, (-0.57, -0.6, 0)).k(0.7, (0, 0, 0))
    a.tr('root', 'position').k(0, (-4.5, -6.45, 4.05), 'lin').k(0.07, (-4.6, -2.4, 1.8), 'out').k(0.3, (-0.8, -0.57, -0.15)).k(0.43, (0.06, -0.17, -0.21)).k(0.7, (0, 0, 0))
    a.tr('slide', 'position').k(0.1, (0, 0, 0), 'lin')
    a.tr('camera', 'rotation').k(0, (0, 0, 0)).k(0.2, (-0.5, 0.2, 0.6)).k(0.42, (0.15, 0, -0.2)).k(0.7, (0, 0, 0))
    return a

def put_away():
    a = new('put_away', 0.4)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.2, (5.3, -25, 23.7), 'in').k(0.4, (6.4, -54.4, 36.7), 'lin')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.2, (-3.4, -2.1, 1.8), 'in').k(0.4, (-7.2, -6.85, 3.7), 'lin')
    return a

# ---------- 재장전 · 살펴보기: TaCZ 권총처럼 '총(g18c 뼈)'만 굴리고 앞으로 당겨 손 앞에 띄움 → 큰 팔 상자가 손잡이를 가리지 않음.
#   탄창 뼈는 총과 같은 회전 + 총 기준 이동으로 따라오게, 왼손 닿는 점도 총 기준 → 매 프레임 계산.
from fpanim import Track, FPS
PG = g(3.6, -6.0)                                                           # g18c 뼈 회전 중심
PM = g(3.3, -6.5)                                                           # mag_and_bullet 뼈 회전 중심
class GunFrame:
    def __init__(self, a):
        self.a = a; self.R = Track((0, 0, 0)).k(0, (0, 0, 0), 'lin'); self.P = Track((0, 0, 0)).k(0, (0, 0, 0), 'lin')
        self.M = Track((0, 0, 0)).k(0, (0, 0, 0), 'lin')                    # 탄창 (총 기준 이동)
        self.L = None; self.Lw = 0.0                                         # 왼손 닿는 점 (총 기준) · 총에 붙는 비율
        self.Rf = Track((0.0,)).k(0, (0.0,), 'lin')                          # 오른손이 손잡이를 따라가는 비율
        self.RO = Track((0, 0, 0)).k(0, (0, 0, 0), 'lin')                    # 오른손 닿는 점 이동 (총 기준: 손잡이 오른쪽 뒤로 → 팔 상자가 총 뒤에)
    def to_world(self, t, x):
        R = Rbed(self.R.at(t)); return PG + R @ (np.asarray(x, float) - PG) + self.P.at(t)
    def finish(self, L=None):
        a = self.a; ts = a.times()
        GR = a.tr('g18c', 'rotation'); GP = a.tr('g18c', 'position'); MR = a.tr('mag_and_bullet', 'rotation'); MP = a.tr('mag_and_bullet', 'position')
        RH = a.hands['righthand']
        for t in ts:
            rot = self.R.at(t); R = Rbed(rot); tg = self.P.at(t); dl = self.M.at(t)
            GR.k(t, rot, 'lin'); GP.k(t, tg, 'lin'); MR.k(t, rot, 'lin')
            MP.k(t, PG - PM + R @ (PM - PG) + R @ dl + tg, 'lin')
            f = float(self.Rf.at(t)[0])
            cg = RIGHT_REST + self.RO.at(t)
            RH.c.k(t, cg + f * (self.to_world(t, cg) - cg), 'lin')
            d = (1 - 0.6 * f) * np.asarray(DR0) + 0.6 * f * (R @ np.asarray(DR0)); RH.aim(t, d / np.linalg.norm(d), 0, 'lin')
            if L is not None:
                c = L.at(t); w = float(self.Lw.at(t)[0]) if hasattr(self.Lw, 'at') else self.Lw
                a.hands['lefthand'].c.k(t, c + w * (self.to_world(t, c) - c), 'lin')
TILT = (24, -42, -62); TILT_P = (-3.4, 5.4, 2.4); RO_T = (-1.6, -0.6, 0.4)                             # 총을 오른쪽으로 굴려 탄창 구멍을 왼손 쪽으로 + 손 앞으로 띄움
def tilt(G, t_in, t_hold, t_out, t_end, rot=TILT, pos=TILT_P):
    G.R.k(t_in, rot).k(t_hold, tuple(v * 0.92 for v in rot)).k(t_out, tuple(v * 0.2 for v in rot)).k(t_end, (0, 0, 0))
    G.P.k(t_in, pos).k(t_hold, tuple(v * 0.92 for v in pos)).k(t_out, tuple(v * 0.2 for v in pos)).k(t_end, (0, 0, 0))
    G.Rf.k(t_in, (1.0,)).k(t_out, (1.0,)).k(t_end, (0.0,))
    G.RO.k(t_in, RO_T).k(t_hold, RO_T).k(t_out, tuple(v * 0.3 for v in RO_T)).k(t_end, (0, 0, 0))
DL_MAG = (0.25, -0.93, 0.27); DL_DOWN = (0.3, -0.9, 0.3); DL_SLAP = (0.2, -0.95, 0.24)

def _mag_swap(a, G, LC, Lh, t0, empty):
    """LC: 왼손 닿는 점 (총 기준 Track). 반환: 새 탄창 꽂힌 시각."""
    M = G.M
    a.tr('mag_release', 'position').k(t0 - 0.04, (0, 0, 0), 'lin').k(t0, (-cm(0.2), 0, 0), 'snap').k(t0 + 0.12, (-cm(0.2), 0, 0), 'lin').k(t0 + 0.16, (0, 0, 0))
    if empty:
        M.k(t0, (0, 0, 0), 'lin').k(t0 + 0.08, tuple(MAG_DROP(3.0)), 'in').k(t0 + 0.28, tuple(MAG_DROP(45.0) + (2.5, -3, 0)), 'in')
        LC.k(t0, LEFT_REST + (2.0, -6.0, 0.5), 'smooth'); Lh.aim(t0, DL_DOWN)
    else:
        LC.k(t0 - 0.12, MAG_GRIP(), 'smooth').k(t0 + 0.02, MAG_GRIP(), 'lin'); Lh.aim(t0 - 0.12, DL_MAG)
        M.k(t0 + 0.02, (0, 0, 0), 'lin').k(t0 + 0.14, tuple(MAG_DROP(8.0)), 'snap')
        LC.k(t0 + 0.14, MAG_GRIP(8.0), 'snap')
    t1 = t0 + 0.34
    POCKET = MAG_GRIP(18.0) + (3.0, -9.0, 3.0)
    LC.k(t1, POCKET, 'in').k(t1 + 0.06, POCKET, 'lin'); Lh.aim(t1, DL_DOWN, 0, 'in')
    if not empty: M.k(t1, tuple(MAG_DROP(18.0) + (3.0, -9.0, 3.0)), 'in')
    MS = a.tr('mag_and_bullet', 'scale')
    tv = (t1 - 0.02) if not empty else (t0 + 0.29)
    MS.k(tv, (1, 1, 1), 'lin').k(tv + 0.01, (0, 0, 0), 'step').k(t1 + 0.05, (0, 0, 0), 'lin').k(t1 + 0.06, (1, 1, 1), 'step')
    M.k(t1 + 0.06, tuple(MAG_DROP(18.0) + (3.0, -9.0, 3.0)), 'step')
    t2 = t1 + 0.3
    LC.k(t2, MAG_GRIP(5.0), 'out').k(t2 + 0.05, MAG_GRIP(4.5), 'lin'); Lh.aim(t2, DL_MAG)
    M.k(t2, tuple(MAG_DROP(5.0)), 'out').k(t2 + 0.05, tuple(MAG_DROP(4.5)), 'lin')
    t3 = t2 + 0.1
    LC.k(t3, MAG_GRIP(0.0), 'snap'); M.k(t3, (0, 0, 0), 'snap')
    LC.k(t3 + 0.06, MAG_SLAP, 'smooth').k(t3 + 0.1, MAG_SLAP + (0, 0.2, 0), 'snap').k(t3 + 0.16, MAG_SLAP + (0.2, -0.3, 0)); Lh.aim(t3 + 0.06, DL_SLAP).aim(t3 + 0.16, DL_SLAP)
    M.k(t3 + 0.1, (0, cm(0.3), 0), 'snap').k(t3 + 0.14, (0, 0, 0))
    a.tr('camera', 'rotation').k(t3, (0.2, 0, -0.3)).k(t3 + 0.1, (-0.4, 0.1, 0.6), 'snap').k(t3 + 0.25, (0, 0, 0))
    return t3

def reload_tactical():
    a = new('reload_tactical', 1.9); G = GunFrame(a)
    tilt(G, 0.22, 1.05, 1.4, 1.8)
    Lh = a.hands['lefthand']; LC = Track(LEFT_REST).k(0, LEFT_REST, 'lin')
    t3 = _mag_swap(a, G, LC, Lh, 0.3, empty=False)
    LC.k(1.35, LEFT_REST, 'smooth'); Lh.aim(1.35, DL0)
    G.Lw = Track((0.0,)).k(0, (0.0,), 'lin').k(0.15, (1.0,)).k(1.3, (1.0,), 'lin').k(1.45, (0.0,))
    G.finish(LC)
    a.tr('camera', 'rotation').k(0.22, (0.5, -0.3, -0.7)).k(0.45, (0.2, 0.2, 0.5), 'snap').k(0.6, (0, 0, -0.2))
    a.sounds = {0.0: 'tacz:glock_17/glock17_reload_start', 0.32: 'tacz:glock_17/glock17_reload_magout',
                round(t3 - 0.05, 3): 'tacz:glock_17/glock17_reload_magin', 1.3: 'tacz:glock_17/glock17_reload_end'}
    return a

def reload_empty():
    a = new('reload_empty', 2.25); G = GunFrame(a)
    tilt(G, 0.2, 1.0, 1.75, 2.15)
    Lh = a.hands['lefthand']; LC = Track(LEFT_REST).k(0, LEFT_REST, 'lin')
    t3 = _mag_swap(a, G, LC, Lh, 0.22, empty=True)
    # 오른손 엄지로 노리쇠 멈치(슬라이드 멈치)를 눌러 내림 → 슬라이드 앞으로 철컥 (글록 빈 탄창 재장전의 흔한 방법)
    tr_ = t3 + 0.42
    LC.k(t3 + 0.35, LEFT_REST + (1.0, -2.5, 0.6), 'smooth'); Lh.aim(t3 + 0.35, DL_DOWN)
    LC.k(tr_ + 0.4, LEFT_REST, 'smooth'); Lh.aim(tr_ + 0.4, DL0)
    G.R.k(tr_ - 0.12, (14, -30, -36)).k(tr_ + 0.06, (8, -20, -24))
    a.tr('slide_stop', 'position').k(tr_ - 0.06, (0, 0, 0), 'lin').k(tr_ - 0.01, (0, -cm(0.15), 0), 'snap').k(tr_ + 0.1, (0, -cm(0.15), 0), 'lin').k(tr_ + 0.14, (0, 0, 0))
    G.Lw = Track((0.0,)).k(0, (0.0,), 'lin').k(0.5, (0.0,), 'lin').k(0.75, (1.0,)).k(t3 + 0.3, (1.0,), 'lin').k(t3 + 0.5, (0.0,))
    G.finish(LC)
    SP = a.tr('slide', 'position')
    SP.k(0, (0, 0, PULL), 'lin').k(tr_, (0, 0, PULL), 'lin').k(tr_ + 0.05, (0, 0, 0), 'in')
    a.tr('barrel', 'rotation').k(0, (-2.5, 0, 0), 'lin').k(tr_, (-2.5, 0, 0), 'lin').k(tr_ + 0.05, (0, 0, 0), 'in')
    a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin').k(tr_ + 0.04, (0, 0, 0), 'lin').k(tr_ + 0.05, (1, 1, 1), 'step')
    a.tr('camera', 'rotation').k(0.2, (0.5, -0.3, -0.7)).k(0.6, (0, 0, -0.2)).k(tr_, (0, 0, 0)).k(tr_ + 0.05, (0.6, 0.2, -0.9), 'snap').k(tr_ + 0.25, (0, 0, 0))
    a.sounds = {0.0: 'tacz:glock_17/glock17_reload_empty_magout', round(t3 - 0.05, 3): 'tacz:glock_17/glock17_reload_empty_magin',
                round(tr_ - 0.02, 3): 'tacz:glock_17/glock17_reload_empty_charge', 1.95: 'tacz:glock_17/glock17_reload_empty_end'}
    return a

def inspect(empty=False):
    """1) 왼쪽 면 (조정간 · 노리쇠 멈치) — 오른손 엄지로 조정간 연발 ↔ 단발 딸깍  2) 탄창 빼서 확인  3) 오른쪽 면 · 슬라이드 살짝 당겨 약실 확인  4) 돌아옴."""
    L_ = 5.2 if not empty else 5.6
    a = new('inspect_empty' if empty else 'inspect', L_); G = GunFrame(a)
    T3 = 3.0; end = L_ - 0.35
    G.R.k(0.55, (6, -44, -34)).k(1.5, (8, -46, -36)).k(T3 - 0.45, (6, -44, -34)).k(T3 - 0.05, (-4, -10, 10)).k(T3 + 0.35, (-6, 28, 50)).k(T3 + 1.3, (-8, 30, 52)).k(end - 0.5, (3, 4, 5)).k(end, (0, 0, 0))
    G.P.k(0.55, (-2.4, 4.8, 2.6)).k(T3 - 0.45, (-2.6, 4.9, 2.7)).k(T3 - 0.05, (-0.6, 2.2, 2.0)).k(T3 + 0.35, (1.4, 2.6, 2.6)).k(T3 + 1.3, (1.4, 2.7, 2.6)).k(end - 0.5, (0.1, 0.4, 0.3)).k(end, (0, 0, 0))
    G.Rf.k(0.55, (1.0,)).k(T3 + 1.3, (1.0,)).k(end, (0.0,))
    G.RO.k(0.55, RO_T).k(T3 - 0.45, RO_T).k(T3 + 0.35, (1.2, -0.6, 0.4)).k(T3 + 1.3, (1.2, -0.6, 0.4)).k(end, (0, 0, 0))
    SL = a.tr('selector_lever', 'rotation')
    SL.k(0.9, (0, 0, 0), 'lin').k(1.0, (-84, 0, 0), 'snap').k(1.35, (-84, 0, 0), 'lin').k(1.45, (0, 0, 0), 'snap')
    Lh = a.hands['lefthand']; LC = Track(LEFT_REST).k(0, LEFT_REST, 'lin'); M = G.M
    t_out = 1.75; t_in = 2.45
    a.tr('mag_release', 'position').k(t_out - 0.04, (0, 0, 0), 'lin').k(t_out, (-cm(0.2), 0, 0), 'snap').k(t_out + 0.12, (0, 0, 0))
    LC.k(t_out - 0.25, MAG_GRIP(), 'smooth').k(t_out, MAG_GRIP(), 'lin').k(t_out + 0.14, MAG_GRIP(4.5), 'snap').k(t_in - 0.2, MAG_GRIP(5.0), 'smooth').k(t_in, MAG_GRIP(0.0), 'snap')
    LC.k(t_in + 0.06, MAG_SLAP, 'smooth').k(t_in + 0.4, LEFT_REST + (1.0, -2.0, 1.5), 'smooth')
    Lh.aim(t_out - 0.25, DL_MAG).aim(t_in - 0.2, DL_MAG).aim(t_in + 0.06, DL_SLAP).aim(t_in + 0.4, DL0)
    M.k(t_out, (0, 0, 0), 'lin').k(t_out + 0.14, tuple(MAG_DROP(4.5)), 'snap').k(t_in - 0.2, tuple(MAG_DROP(5.0)), 'smooth').k(t_in, (0, 0, 0), 'snap')
    SP = a.tr('slide', 'position'); base = PULL if empty else 0.0
    tc = T3 + 0.6
    LC.k(t_in + 0.4, LEFT_REST + (1.0, -2.0, 1.5), 'smooth').k(end - 0.4, LEFT_REST + (1.0, -2.0, 1.5), 'lin').k(end, LEFT_REST, 'smooth')
    Lh.aim(t_in + 0.4, DL_DOWN).aim(end - 0.4, DL_DOWN).aim(end, DL0)
    G.Lw = Track((0.0,)).k(0, (0.0,), 'lin').k(t_out - 0.3, (0.0,), 'lin').k(t_out - 0.25, (1.0,)).k(t_in + 0.1, (1.0,), 'lin').k(t_in + 0.4, (0.0,))
    G.finish(LC)
    SP.k(0, (0, 0, base), 'lin')
    if empty:
        a.tr('barrel', 'rotation').k(0, (-2.5, 0, 0), 'lin')
        a.tr('bullet_in_barrel', 'scale').k(0, (0, 0, 0), 'lin')
    a.sounds = {0.0: 'tacz:glock_17/glock17_inspect_raise', 0.98: 'tacz:glock_17/glock17_inspect_tilt', 1.72: 'tacz:glock_17/glock17_inspect_magout',
                2.42: 'tacz:glock_17/glock17_inspect_magin', 2.75: 'tacz:glock_17/glock17_inspect_turn',
                round(end - 0.4, 3): 'tacz:glock_17/glock17_inspect_end'}
    a.tr('camera', 'rotation').k(0.55, (0.5, -0.3, -0.5)).k(1.0, (0.15, 0.1, 0.25), 'snap').k(1.1, (0, 0, 0)).k(t_out + 0.14, (0.3, 0.2, 0.5), 'snap').k(t_out + 0.3, (0, 0, 0)).k(T3 + 0.35, (-0.4, 0.4, 0.8)).k(end, (0, 0, 0))
    return a

ALL = [static_idle, static_bolt_caught, draw, put_away, shoot, reload_tactical, reload_empty, inspect, lambda: inspect(True)]
def build():
    return [f() for f in ALL]
if __name__ == '__main__':
    anims = build()
    out = {'format_version': '1.8.0', 'animations': {}}
    for a in anims:
        out['animations'][a.name] = a.export()
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/g18ca/g18c.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {a.name: round(a.length, 3) for a in anims})

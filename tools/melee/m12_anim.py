"""근접무기 12종 1인칭 동작 (요구 #305) — 잠식 자체, 원작 키프레임 복사 없음.
  python3 m12_anim.py <id> <out.json>
한 손 무기: 자세를 '손잡이 화면 위치(x, y, 깊이) + 무기 끝 방향(화면 오른쪽 · 위 · 앞)'으로 적음 (길이에 상관없이 같은 느낌).
두 손 긴 무기(오함마 · 쇠스랑 · 나무 창): 끝의 화면 위치로 적음 (삽 · 표지판 방식). 팔은 auto_arms 로 어깨 쪽.
시간: 왼쪽 길이 = 쿨, 맞음 = delay (m12_spec), 오른쪽도 같음. face = 날 · 때리는 면(모델 −z)이 향할 화면 방향."""
import sys, os, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_anim import Cfg, Melee, new as _new, idle, run_set, walk_set, export, face_roll, unit
import m12_spec as SP

WID = sys.argv[1]; OUT = sys.argv[-1]
S = SP.get(WID); CM = SP.CM
GY = S['grip'] * CM; LEN = (S['L'] - S['grip']) * CM
GRIP = (0, GY, 0); CAM = (6, GY + 8.0, 12)
TWO = S['two']
LH = (S['left'] if S['left'] else S['grip']) * CM
C = Cfg(grip=GRIP, cam=CAM, right=(0, GY, 0), left=(0, LH, 0), length=LEN, idle=None, snd=f'encroach_gun:melee/{WID}/')
SND = C.SND
L, LHIT = S['cd'] / 20, SP.delay(S['cd']) / 20
R, RHIT = S['rcd'] / 20, SP.delay(S['rcd'], True) / 20


def cam_dir(r, u, f): return unit(np.array([-r, u, -f], float))           # 화면 (오른쪽, 위, 앞) → 모델


def grip_rel(sx, sy, dg): return np.array([-sx * dg, sy * dg, -dg], float)


def P(a, t, grip, d, face, ease='smooth'):
    """한 손: grip = (화면 x, y, 깊이), d = 끝 방향 (오른쪽, 위, 앞), face = 날 방향 (오른쪽, 위, 앞)"""
    dv = cam_dir(*d); return a.at_cam(t, dv, grip_rel(*grip), ease=ease, face=face)


def idle_pose():
    if TWO:
        sx, sy, dg = IDLE2[0]; g = grip_rel(sx, sy, dg); tx, ty = IDLE2[1]
        u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - LEN ** 2
        zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_); dv = u * zt - g
        return tuple(unit(dv)), tuple(g - (np.array(GRIP, float) - np.array(CAM, float))), face_roll(dv, IDLE2[2])
    dv = cam_dir(*IDLE1[1]); g = grip_rel(*IDLE1[0])
    return tuple(dv), tuple(g - (np.array(GRIP, float) - np.array(CAM, float))), face_roll(dv, IDLE1[2])


# 대기 자세
DEPTH = 6.5 + min(4.0, LEN * 0.18)
IDLE1 = ((0.62, -0.62, DEPTH), (-0.3, 0.75, 0.6), (-0.55, -0.1, 0.8))
if WID == 'boxing_gloves': IDLE1 = ((0.42, -0.42, 6.0), (-0.1, 0.25, 1.0), (0, 0, 1))
if WID == 'frying_pan': IDLE1 = ((0.6, -0.6, 7.5), (-0.35, 0.6, 0.7), (-0.2, 0.7, -0.6))
IDLE2 = {'sledgehammer': ((0.62, -0.75, 11), (-0.35, 0.4), (-0.6, 0.3, -0.7)),
         'pitchfork': ((0.6, -0.78, 9), (-0.1, -0.08), (0, 1, 0)),
         'wood_spear': ((0.6, -0.78, 9), (-0.1, -0.06), (0, 1, 0))}.get(WID)
C.IDLE = idle_pose()
if not TWO: C.REST['lefthand'] = C.REST['lefthand']


def one_hand(a):
    if not TWO: a.hands['lefthand'].scale = (0, 0, 0); a.free['lefthand'] = [(0, a.length)]
    return a


def new(name, length): return one_hand(_new(C, name, length))


def static_idle():
    a = one_hand(Melee(C, 'static_idle', 0.1)); a.idle_key(0, 'lin'); a.loop = True; a.auto_arms(); return a


def scr(a, t, grip, tip, face, ease='smooth'): return a.on_screen(t, grip, tip, ease=ease, face=face)


# ---------------------------------------------------------------- 꺼내기 · 넣기 · 살펴보기
def draw():
    D = 0.7 if not TWO else 1.0; a = one_hand(Melee(C, 'draw', D))
    if TWO:
        scr(a, 0.0, (1.5, 0.6, 9), (1.7, 1.8), (-0.3, 0.2, 0.9), 'lin')
        scr(a, D * 0.45, (1.0, -0.2, 10), (0.6, 0.8), (-0.5, 0.2, 0.5), 'in')
        a.idle_key(D)
        Lh = a.hands['lefthand']; a.free['lefthand'] = [(0, D * 0.6)]
        Lh.c.k(0, C.REST['lefthand'][2] + (6, -14, 6), 'lin').k(D * 0.4, C.REST['lefthand'][2] + (6, -14, 6)).k(D * 0.75, C.REST['lefthand'][2], 'out')
        Lh.aim(0, (0.3, -0.9, 0.3), 0, 'lin').aim(D * 0.4, (0.3, -0.9, 0.3))
    else:
        P(a, 0.0, (1.1, -1.3, 7), (0.6, 0.2, 0.5), (-0.6, 0.2, -0.7), 'lin')
        P(a, D * 0.45, (0.8, -0.85, 7), (0.1, 0.8, 0.5), (-0.6, 0.0, 0.7), 'in')
        a.idle_key(D)
    a.tr('camera', 'rotation').k(D * 0.5, (0.8, -0.4, -0.5)).k(D * 0.8, (-0.2, 0, 0)).k(D, (0, 0, 0))
    a.sounds[0.0] = SND + 'draw'; a.auto_arms(); return a


def put_away():
    Pu = 0.5 if not TWO else 0.7; a = new('put_away', Pu)
    if TWO:
        scr(a, Pu, (1.55, 0.7, 9), (1.75, 1.9), (-0.3, 0.2, 0.9), 'in')
        Lh = a.hands['lefthand']; a.free['lefthand'] = [(0.1, Pu)]
        Lh.c.k(0.08, C.REST['lefthand'][2], 'lin').k(0.45, C.REST['lefthand'][2] + (6, -14, 6), 'in'); Lh.aim(0.1, (0.3, -0.9, 0.3))
    else:
        P(a, Pu, (1.1, -1.35, 7), (0.6, 0.2, 0.5), (-0.6, 0.2, -0.7), 'in')
    a.sounds[0.0] = SND + 'putaway'; a.auto_arms(); return a


def inspect():
    T = 3.0; a = new('inspect', T)
    if TWO:
        scr(a, 0.6, (0.4, -0.55, 10), (-0.7, 0.1), (0.2, 0.3, -0.9))
        scr(a, 1.4, (0.4, -0.55, 10), (-0.65, 0.15), (-0.8, 0.3, -0.5))
        scr(a, 2.2, (0.55, -0.7, 9), (-0.3, 0.3), (0.6, 0.3, -0.7))
    else:
        P(a, 0.5, (0.45, -0.55, 6.0), (-0.75, 0.45, 0.45), (-0.1, 0.2, -0.95), 'out')       # 눈앞으로 눕혀 옆면
        P(a, 1.3, (0.47, -0.57, 6.0), (-0.72, 0.5, 0.45), (0.1, 0.4, -0.9))
        P(a, 1.7, (0.5, -0.6, 6.0), (-0.6, 0.55, 0.55), (0.8, 0.2, -0.5))                   # 돌려 반대 면
        P(a, 2.3, (0.5, -0.6, 6.0), (-0.58, 0.55, 0.57), (0.9, 0.1, -0.35))
    a.idle_key(T)
    a.tr('camera', 'rotation').k(0.5, (0.5, 0.3, 0.2)).k(2.0, (0.3, 0.5, -0.2)).k(2.9, (0, 0, 0))
    a.sounds[0.1] = SND + 'turn'; a.sounds[1.6] = SND + 'turn'; a.auto_arms(); return a


# ---------------------------------------------------------------- 왼쪽 (번갈아)
def swing(name, side):
    a = new(name, L); H = LHIT; s = 1 if side == 1 else -1
    if WID == 'boxing_gloves':                                                                       # 잽 · 스트레이트
        P(a, H * 0.55, (0.55, -0.5, 4.8), (-0.05, 0.2, 1), (0, 0, 1), 'out')
        P(a, H, (0.12 if s > 0 else 0.3, -0.22, 10.5), (-0.05, 0.1, 1), (0, 0, 1), 'lin')
        P(a, H + 0.06, (0.15 if s > 0 else 0.32, -0.25, 9.5), (-0.05, 0.1, 1), (0, 0, 1))
    elif TWO and S['rstyle'] in ('thrust', 'throw'):                                               # 긴 자루: 찌르기
        scr(a, H * 0.6, (0.7, -0.8, 6.5), (-0.05, -0.05), (0, 1, 0), 'out')
        scr(a, H, (0.35, -0.5, 14), (-0.02, -0.03), (0, 1, 0), 'lin')
        scr(a, H + 0.08, (0.33, -0.48, 15), (-0.02, -0.03), (0, 1, 0), 'out')
    elif TWO:                                                                                        # 오함마: 가로로 크게 휘두름
        scr(a, H * 0.55, (1.5, 0.1, 10), (1.9, 0.5), (-0.9, 0.1, 0.4) if s > 0 else (0.9, 0.1, 0.4), 'out')
        scr(a, H, (0.6, -0.55, 10) if s > 0 else (0.5, -0.5, 10), (-0.4, -0.05) if s > 0 else (0.5, -0.05), (-0.8, 0, 0.6) if s > 0 else (0.8, 0, 0.6), 'lin')
        scr(a, H + 0.12, (0.1, -0.7, 10) if s > 0 else (1.0, -0.7, 10), (-1.4, -0.3) if s > 0 else (1.5, -0.3), (-0.8, 0, 0.4) if s > 0 else (0.8, 0, 0.4), 'out')
    else:                                                                                            # 한 손 사선 (좌우 번갈아)
        if s > 0:
            P(a, H * 0.5, (1.3, 0.35, 9.5), (0.45, 0.8, 0.35), (-0.4, 0.3, 0.8), 'out')
            P(a, H, (0.55, -0.55, 8.5), (-0.6, 0.25, 0.75), (-0.5, -0.6, 0.6), 'lin')
            P(a, H + 0.06, (0.38, -0.78, 8), (-0.8, -0.35, 0.45), (-0.4, -0.8, 0.4), 'out')
        else:
            P(a, H * 0.5, (0.2, 0.25, 10.5), (-0.55, 0.75, 0.35), (0.4, 0.3, 0.8), 'out')
            P(a, H, (0.55, -0.55, 8.5), (0.6, 0.25, 0.75), (0.5, -0.6, 0.6), 'lin')
            P(a, H + 0.06, (0.75, -0.85, 8), (0.8, -0.35, 0.45), (0.4, -0.8, 0.4), 'out')
    a.idle_key(L)
    a.tr('camera', 'rotation').k(H * 0.5, (-0.5, -0.3 * s, -0.3 * s)).k(H, (1.2, 0.4 * s, 0.7 * s), 'snap').k(min(L, H + 0.12), (-0.3, 0, 0)).k(L, (0, 0, 0))
    a.sounds[round(H * 0.5, 2)] = SND + f'swing_{1 if s > 0 else 2}'; a.auto_arms(); return a


# ---------------------------------------------------------------- 오른쪽 (강공격)
def throw_ready():
    """나무 창: 오른쪽을 누르는 동안 — 0.4초에 어깨 위로 들어 창끝을 앞으로 겨누고 2.6초까지 버팀 (놓으면 자바가 던짐)"""
    T = 3.0; a = Melee(C, 'melee_3', T); a.idle_key(0, 'lin')
    scr(a, 0.4, (0.72, 0.02, 10.5), (0.0, 0.05), (0, 1, 0), 'out')
    for k in range(1, 6): scr(a, 0.4 + k * 0.44, (0.73, 0.03 + 0.01 * (k % 2), 10.3 - 0.06 * k), (0.0, 0.05), (0, 1, 0))   # 살짝 떨림 (힘 줌)
    a.idle_key(T)
    Lh = a.hands['lefthand']; a.free['lefthand'] = [(0.25, 2.7)]
    Lh.c.k(0.0, C.REST['lefthand'][2], 'lin').k(0.3, C.REST['lefthand'][2] + (-3, -6, 4), 'out').k(2.6, C.REST['lefthand'][2] + (-3, -6, 4)).k(T, C.REST['lefthand'][2])
    Lh.aim(0.3, (-0.2, -0.9, 0.4)).aim(2.6, (-0.2, -0.9, 0.4))
    a.tr('camera', 'rotation').k(0.4, (-1.0, 0, 0)).k(2.6, (-1.0, 0, 0)).k(T, (0, 0, 0))
    a.sounds[0.05] = SND + 'ready'; a.auto_arms(); return a


def heavy():
    if WID == 'wood_spear': return throw_ready()
    a = new('melee_3', R); H = RHIT; st = S['rstyle']
    if st in ('thrust', 'throw') and TWO:
        scr(a, H * 0.5, (0.8, -0.85, 5.5), (-0.05, -0.02), (0, 1, 0), 'out')
        scr(a, H * 0.85, (0.82, -0.86, 5.2), (-0.05, -0.02), (0, 1, 0))
        scr(a, H, (0.3, -0.45, 16), (-0.02, -0.02), (0, 1, 0), 'lin')
        scr(a, H + 0.1, (0.28, -0.42, 17), (-0.02, -0.01), (0, 1, 0), 'out')
        scr(a, H + 0.3, (0.4, -0.5, 13), (-0.05, 0.15), (0, 1, 0), 'out')
    elif st == 'thrust':
        P(a, H * 0.45, (0.72, -0.72, 5.0), (0.0, 0.1, 1.0), (0, -1, 0), 'out')
        P(a, H * 0.85, (0.74, -0.74, 4.8), (0.0, 0.1, 1.0), (0, -1, 0))
        P(a, H, (0.18, -0.3, 12.5), (-0.05, 0.05, 1.0), (0, -1, 0), 'lin')
        P(a, H + 0.08, (0.15, -0.27, 13.5), (-0.05, 0.05, 1.0), (0, -1, 0), 'out')
        P(a, H + 0.3, (0.4, -0.5, 9), (-0.2, 0.4, 0.8), (0, -1, 0))
    elif st == 'hook':                                                                              # 글러브 오른 훅
        P(a, H * 0.55, (1.25, -0.3, 6.0), (-0.85, 0.15, 0.4), (-1, 0, 0.2), 'out')
        P(a, H, (0.12, -0.18, 9.5), (-0.6, 0.1, 0.8), (-0.7, 0, 0.7), 'lin')
        P(a, H + 0.08, (-0.15, -0.25, 8.5), (-0.8, 0.0, 0.6), (-0.8, 0, 0.5), 'out')
    elif st == 'pull':                                                                              # 낫: 걸어 당겨 베기
        P(a, H * 0.6, (0.25, 0.05, 13), (-0.5, 0.5, 0.7), (0.3, -0.5, -0.8), 'out')
        P(a, H, (0.55, -0.5, 7.0), (-0.65, 0.35, 0.65), (0.3, -0.6, -0.75), 'lin')
        P(a, H + 0.12, (0.8, -0.8, 5.5), (-0.6, 0.2, 0.7), (0.3, -0.6, -0.75), 'out')
    else:                                                                                            # 머리 위에서 내려찍기 (claw = 못뽑이 쪽)
        f_dn = (0, -0.6, 0.8) if st != 'claw' else (0, 0.6, -0.8)
        if TWO:
            scr(a, H * 0.6, (1.0, 1.0, 9), (0.6, 2.0), (0, 0.6, -0.8), 'out')
            scr(a, H * 0.85, (1.0, 1.05, 9), (0.55, 2.1), (0, 0.6, -0.8))
            scr(a, H, (0.35, -0.6, 11), (0.0, -0.45), (0, -0.4, 0.9), 'lin')
            scr(a, H + 0.15, (0.35, -0.65, 11), (0.0, -0.5), (0, -0.4, 0.9), 'out')
        else:
            fb = (0, -0.6, 0.8) if st != 'claw' else (0, 0.6, -0.8)                 # 들 때 날(또는 못뽑이)이 앞쪽
            fh = (-0.2, -0.75, -0.6) if st != 'claw' else (0.2, 0.75, 0.6)              # 맞을 때 날이 아래 · 앞으로
            P(a, H * 0.6, (0.95, 0.62, 12.0), (0.2, 0.65, -0.73), fb, 'out')
            P(a, H * 0.85, (0.98, 0.66, 12.0), (0.2, 0.6, -0.77), fb)
            P(a, H, (0.32, -0.36, 10.5), (-0.35, -0.42, 0.84), fh, 'lin')
            P(a, H + 0.1, (0.3, -0.5, 10.0), (-0.35, -0.6, 0.72), fh, 'out')
    a.idle_key(R)
    a.tr('camera', 'rotation').k(H * 0.5, (-1.5, 0, 0)).k(H, (2.4, 0.3, 0.5), 'snap').k(min(R, H + 0.25), (-0.5, 0, 0)).k(R, (0, 0, 0))
    a.sounds[round(H * 0.55, 2)] = SND + 'heavy'; a.auto_arms(); return a


# ---------------------------------------------------------------- 권투 글러브: 두 주먹을 직접 움직임 (root 고정, 글러브는 손 뼈에 붙어 있음)
def W_(sx, sy, dg): return np.array(CAM, float) + grip_rel(sx, sy, dg)
GR, GL = (0.52, -0.5, 10.5), (-0.42, -0.45, 11.0)                  # 가드: 턱 앞 (오른손 조금 뒤)


def gl_new(name, length):
    a = Melee(C, name, length); a.key(0, (0, 1, 0), (0, 0, 0), ease='lin'); a.key(length, (0, 1, 0), (0, 0, 0)); return a


def fists(a, keys):
    """keys = [(t, 손 'R'/'L', (sx, sy, 깊이), ease)]"""
    for k in keys:
        t, h, p = k[:3]; e = k[3] if len(k) > 3 else 'smooth'
        a.hands['righthand' if h == 'R' else 'lefthand'].c.k(t, W_(*p), e)
    return a


def gl_idle():
    a = gl_new('static_idle', 0.1); a.loop = True; fists(a, [(0, 'R', GR, 'lin'), (0, 'L', GL, 'lin')]); a.auto_arms(); return a


def gl_draw():
    D = 0.7; a = gl_new('draw', D)
    fists(a, [(0, 'R', (0.6, -1.4, 5), 'lin'), (0, 'L', (-0.5, -1.4, 5), 'lin'), (D * 0.55, 'L', GL, 'out'), (D * 0.75, 'R', GR, 'out'),
              (D, 'R', GR, 'lin'), (D, 'L', GL, 'lin')])
    a.hands['lefthand'].c.k(D * 0.62, W_(-0.33, -0.35, 6.2)).k(D * 0.7, W_(*GL))                   # 두 주먹 툭 맞부딪침
    a.hands['righthand'].c.k(D * 0.62, W_(0.0, -0.33, 6.0))
    a.sounds[0.0] = SND + 'draw'; a.sounds[round(D * 0.62, 2)] = SND + 'tap'; a.auto_arms(); return a


def gl_put():
    P_ = 0.5; a = gl_new('put_away', P_)
    fists(a, [(0, 'R', GR, 'lin'), (0, 'L', GL, 'lin'), (P_, 'R', (0.6, -1.4, 5), 'in'), (P_, 'L', (-0.5, -1.4, 5), 'in')])
    a.sounds[0.0] = SND + 'putaway'; a.auto_arms(); return a


def gl_punch(name, hand):
    a = gl_new(name, L); H = LHIT
    g0 = GR if hand == 'R' else GL; other = GL if hand == 'R' else GR
    tgt = (0.1, -0.18, 15.5) if hand == 'R' else (-0.06, -0.18, 15.0)
    fists(a, [(0, hand, g0, 'lin'), (H * 0.45, hand, (g0[0] * 1.05, g0[1] - 0.04, g0[2] - 0.4), 'out'), (H, hand, tgt, 'lin'),
              (H + 0.05, hand, tgt, 'lin'), (L, hand, g0, 'smooth'),
              (0, 'L' if hand == 'R' else 'R', other, 'lin'), (H, 'L' if hand == 'R' else 'R', (other[0] * 0.95, other[1] + 0.02, other[2] - 0.4), 'out'),
              (L, 'L' if hand == 'R' else 'R', other, 'smooth')])
    s_ = 1 if hand == 'R' else -1
    a.tr('camera', 'rotation').k(H, (0.8, 0.5 * s_, 0.6 * s_), 'snap').k(L, (0, 0, 0))
    a.sounds[round(H * 0.4, 2)] = SND + ('swing_1' if hand == 'L' else 'swing_2'); a.auto_arms(); return a


def gl_hook():
    a = gl_new('melee_3', R); H = RHIT
    fists(a, [(0, 'R', GR, 'lin'), (H * 0.5, 'R', (0.95, -0.28, 6.4), 'out'), (H * 0.85, 'R', (0.75, -0.22, 8.0), 'in'), (H, 'R', (0.02, -0.2, 9.2), 'lin'),
              (H + 0.08, 'R', (-0.32, -0.28, 8.2), 'out'), (R, 'R', GR, 'smooth'),
              (0, 'L', GL, 'lin'), (H, 'L', (-0.36, -0.36, 5.4), 'out'), (R, 'L', GL)])
    a.tr('camera', 'rotation').k(H * 0.5, (0, -2.0, -1.0)).k(H, (1.0, 2.5, 1.5), 'snap').k(R, (0, 0, 0))
    a.sounds[round(H * 0.6, 2)] = SND + 'heavy'; a.auto_arms(); return a


def gl_inspect():
    T = 2.6; a = gl_new('inspect', T)
    fists(a, [(0, 'R', GR, 'lin'), (0, 'L', GL, 'lin'), (0.5, 'R', (0.2, -0.32, 8.0), 'out'), (0.5, 'L', (-0.2, -0.32, 8.0), 'out'),
              (1.0, 'R', (0.22, -0.3, 7.8)), (1.0, 'L', (-0.22, -0.3, 7.8))])
    for k, t in enumerate((1.3, 1.6)):                                                            # 두 주먹 맞부딪침 두 번
        a.hands['righthand'].c.k(t - 0.12, W_(0.3, -0.3, 8.0)).k(t, W_(0.12, -0.32, 8.0), 'in').k(t + 0.12, W_(0.26, -0.31, 8.0))
        a.hands['lefthand'].c.k(t - 0.12, W_(-0.3, -0.3, 8.0)).k(t, W_(-0.12, -0.32, 8.0), 'in').k(t + 0.12, W_(-0.26, -0.31, 8.0))
        a.sounds[round(t, 2)] = SND + 'tap'
    fists(a, [(T, 'R', GR), (T, 'L', GL)]); a.auto_arms(); return a


def ALL():
    if WID == 'boxing_gloves':
        return [gl_idle, gl_draw, gl_put, lambda: gl_punch('melee_1', 'L'), lambda: gl_punch('melee_2', 'R'), gl_hook, gl_inspect, lambda: idle(C)] + \
            run_set(C, (-8, 0, -6), (-0.5, -1.0, -0.5)) + walk_set(C, 0.7)
    return [static_idle, draw, put_away, lambda: swing('melee_1', 1), lambda: swing('melee_2', -1), heavy, inspect, lambda: idle(C)] + \
        run_set(C, (-15, 0, -25), (-1.5, -2, -1)) + walk_set(C, 0.9)


if __name__ == '__main__':
    print('ok', export(ALL(), OUT))

"""근접무기 3인칭 관절 동작 (12/7 모션 개편 2단계) — 의료품 3인칭과 같은 방식 (GunPose 값 36개 + 팔 IK · 팔꿈치 · 가슴 · 머리 관절).
게임: client.gun.MeleeAnim 이 LR 근접 공격 신호(MeleePreAttackEvent: 왼쪽 · 오른쪽 · 몇 번째)를 받아 동작을 틀고, 들고 있는 동안은 '쥔 자세'.
무기 방향: LR 근접 모델은 총과 같은 길(BEWLR, Z 180°)로 그려져서 모델 +y(자루 → 머리) = 총 틀의 '위', 모델 −z(날 · 때리는 면) = 총 틀의 '앞'.
  python3 mrw_tp.py            → assets/encroach/meleepose/<종류>.json + index.json, /tmp/mrw/tp_<종류>.png 미리보기
좌표: 모델 px, 오른쪽 −x · 위 −y · 앞 −z. 방향은 (오른쪽 r, 위 u, 앞 f) 로 적고 바꿈."""
import os, sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim')
import gunpose as GP
GP.POCKET = np.array([-3.4, 0.6, -2.4])
JPOCKET = np.array([-3.4, 0.6, -2.4])
OUT = '/home/claude/encroach/src/main/resources/assets/encroach/meleepose'
DATA = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun/index/melee'
POLE_R = (-0.7, 1.0, 0.35); POLE_L = (0.7, 1.0, 0.35)
REST_L = (6.0, 10.0, -0.5)


def m(r, u, f): v = np.array([-r, -u, -f], float); return v / np.linalg.norm(v)


def gun_angles(d, face):
    """모델 방향: 위 = d(자루 → 머리), 앞 = face → GunPose (yaw, pitch, roll)"""
    U = d / np.linalg.norm(d); F = face - U * (face @ U)
    if np.linalg.norm(F) < 1e-6: F = np.cross(U, [1, 0, 0])
    F = F / np.linalg.norm(F)
    c1, c2 = -U, -F; c0 = np.cross(c1, c2)
    M = np.stack([c0, c1, c2], 1)
    b = math.asin(max(-1, min(1, -M[1, 2]))); c = math.atan2(M[1, 0], M[1, 1]); a = math.atan2(M[0, 2], M[2, 2])
    yaw, pitch, roll = math.degrees(a), -math.degrees(b), math.degrees(c)
    r_, u_, f_ = GP.gun_frame(yaw, pitch, roll)
    assert np.allclose(u_, U, atol=1e-4) and np.allclose(f_, F, atol=1e-4), (u_, U, f_, F)
    return yaw, pitch, roll


def V(grip, d, face, left=None, lmode='free', chest=(4, 0, 0), head=(10, 0, 0), torso=(2, 0, 0), pole_r=POLE_R, pole_l=POLE_L):
    """grip = 오른손 (모델 px), d · face = (r,u,f), left: lmode 'free' → 모델 px / 'shaft' → 자루 따라 거리(px, + = 머리 쪽)"""
    D = m(*d); Fc = m(*face)
    p = dict(Torso=torso, Chest=chest, Head=head)
    grip, left = fit(p, np.array(grip, float), D, left, lmode)
    v = np.zeros(GP.NP)
    v[0:3] = torso; v[3:6] = chest; v[6:9] = head
    v[9:12] = np.array(grip, float) - GP.chest_point(p, JPOCKET)
    v[12:15] = gun_angles(D, Fc)
    if lmode == 'shaft': v[15] = 0; v[16:19] = (0, left, 0)
    else: v[15] = 1; v[16:19] = left if left is not None else REST_L
    v[30:33] = pole_r; v[33:36] = pole_l
    return v


REACH = 7.5
ARM_R0, ARM_L0 = np.array([-6.0, 2.0, 0.0]), np.array([6.0, 2.0, 0.0])


def fit(p, G, U, left, lmode):
    """마크 팔(어깨 → 손 8px)이 닿게: 손 목표를 어깨 쪽으로 당김 (두 손이면 무기를 통째로 옮겨 두 손 다 닿게)"""
    SR = GP.chest_point(p, ARM_R0) + np.array([0, 0, -1.2]); SL = GP.chest_point(p, ARM_L0) + np.array([0, 0, -1.2])   # 어깨를 앞으로 조금 내밀 수 있음
    for _ in range(80):
        mv = np.zeros(3); ok = True
        r1 = np.linalg.norm(G - SR)
        if r1 > REACH: mv += (SR - G) / r1 * (r1 - REACH); ok = False
        if lmode == 'shaft' and left is not None:
            Lp = G + U * left; r2 = np.linalg.norm(Lp - SL)
            if r2 > REACH: mv += (SL - Lp) / r2 * (r2 - REACH); ok = False
        if ok: break
        G = G + mv * 0.5
    if lmode == 'free' and left is not None:
        Lp = np.array(left, float); r2 = np.linalg.norm(Lp - SL)
        if r2 > REACH: Lp = SL + (Lp - SL) / r2 * REACH
        left = tuple(Lp)
    return tuple(G), left


def tick(s): return round(s * 20, 2)


# ------------------------------------------------------------------ 종류별 동작 (시간: 틱)
def one_hand(L, H, R, RH, kind):
    """칼 · 둔기 · 곤봉 · 팬 · 낫 (한 손)"""
    F = (0, -0.6, 0.8)
    hold = V((-5.6, 7.6, -4.6), (0.0, 0.75, 0.65), F, chest=(3, 0, 0), head=(6, 0, 0))
    if kind == 'knife':
        a1 = [(H * 0.5, V((-9.0, 4.0, -2.5), (0.55, 0.15, 0.8), (0.3, -0.2, 0.9), chest=(4, -18, 0), torso=(2, -8, 0))),
              (H, V((-1.5, 4.5, -10.0), (-0.75, -0.1, 0.65), (-0.95, -0.2, -0.2), chest=(6, 12, 0), torso=(3, 6, 0))),
              (H + 1.6, V((3.5, 6.0, -7.0), (-0.9, -0.2, 0.35), (-0.4, -0.2, -0.9), chest=(6, 22, 0), torso=(3, 10, 0)))]
        a2 = [(H * 0.5, V((1.5, 4.0, -5.0), (-0.75, 0.15, 0.62), (-0.3, -0.2, 0.9), chest=(4, 20, 0), torso=(2, 8, 0))),
              (H, V((-6.0, 4.5, -10.0), (0.75, -0.1, 0.65), (0.95, -0.2, -0.2), chest=(6, -12, 0), torso=(3, -6, 0))),
              (H + 1.6, V((-9.5, 6.5, -6.0), (0.85, -0.2, 0.45), (0.4, -0.2, -0.9), chest=(6, -22, 0), torso=(3, -10, 0)))]
        r = [(RH * 0.45, V((-6.0, 9.0, -1.0), (-0.05, 0.1, 1.0), (0, -1, 0.1), chest=(2, -12, 0), torso=(0, -6, 0))),
             (RH * 0.85, V((-6.0, 9.2, -0.5), (-0.05, 0.1, 1.0), (0, -1, 0.1), chest=(2, -14, 0), torso=(0, -7, 0))),
             (RH, V((-2.0, 5.0, -12.5), (-0.08, 0.05, 1.0), (0, -1, 0.05), chest=(10, 8, 0), torso=(6, 4, 0))),
             (RH + 4, V((-3.5, 6.0, -9.0), (-0.2, 0.25, 0.95), (0, -1, 0.1), chest=(6, 2, 0)))]
    else:
        a1 = [(H * 0.45, V((-7.5, 0.5, -1.5), (0.4, 0.6, -0.69), (0.2, 0.4, 0.9), chest=(-2, -20, 0), torso=(0, -8, 0), pole_r=(-0.9, 0.6, 0.3))),
              (H, V((-2.0, 6.0, -9.5), (-0.75, -0.25, 0.6), (-0.6, -0.75, -0.2), chest=(8, 14, 0), torso=(4, 7, 0))),
              (H + 2, V((3.0, 9.5, -6.0), (-0.8, -0.55, 0.2), (-0.45, -0.5, -0.74), chest=(10, 24, 0), torso=(5, 10, 0)))]
        a2 = [(H * 0.45, V((2.0, 1.0, -4.0), (-0.65, 0.6, -0.45), (-0.2, 0.4, 0.9), chest=(-2, 22, 0), torso=(0, 9, 0), pole_r=(-0.4, 0.8, 0.5))),
              (H, V((-5.5, 6.0, -9.5), (0.75, -0.25, 0.6), (0.6, -0.75, -0.2), chest=(8, -12, 0), torso=(4, -6, 0))),
              (H + 2, V((-8.5, 9.5, -5.0), (0.8, -0.55, 0.25), (0.45, -0.5, -0.74), chest=(10, -22, 0), torso=(5, -9, 0)))]
        r = [(RH * 0.55, V((-4.0, -6.0, -1.5), (0.1, 0.5, -0.86), (0, 0.85, 0.5), chest=(-12, -8, 0), torso=(-4, -3, 0), head=(0, 0, 0), pole_r=(-1.0, 0.3, 0.2))),
             (RH * 0.85, V((-4.0, -6.5, -1.0), (0.1, 0.42, -0.9), (0, 0.9, 0.42), chest=(-14, -8, 0), torso=(-5, -3, 0), head=(0, 0, 0), pole_r=(-1.0, 0.3, 0.2))),
             (RH, V((-3.0, 5.0, -10.0), (-0.1, -0.75, 0.65), (0, -0.65, -0.75), chest=(22, 4, 0), torso=(8, 2, 0), head=(14, 0, 0))),
             (RH + 3, V((-3.0, 8.5, -8.5), (-0.1, -0.95, 0.3), (0, -0.3, -0.95), chest=(24, 4, 0), torso=(9, 2, 0), head=(16, 0, 0)))]
    return hold, a1, a2, r


def two_hand(L, H, R, RH, kind, D):
    """도끼 · 오함마 · 삽 · 표지판 · 각목(두 손) — 오른손 = 자루 끝, 왼손 = 자루 따라 D px"""
    hold = V((-4.6, 10.0, -4.0), (-0.55, 0.65, 0.5), (-0.3, -0.4, 0.85), D, 'shaft', chest=(3, 4, 0), head=(6, 0, 0))
    a1 = [(H * 0.5, V((-8.0, 4.0, 0.0), (0.4, 0.75, -0.5), (0.2, 0.45, 0.85), D, 'shaft', chest=(-3, -28, 0), torso=(0, -12, 0))),
          (H, V((-3.0, 9.0, -8.0), (-0.7, -0.25, 0.65), (-0.6, -0.75, -0.2), D, 'shaft', chest=(10, 12, 0), torso=(5, 6, 0))),
          (H + 2.4, V((1.0, 11.0, -6.0), (-0.85, -0.45, 0.25), (-0.45, -0.55, -0.7), D, 'shaft', chest=(12, 26, 0), torso=(6, 11, 0)))]
    a2 = [(H * 0.5, V((-1.0, 5.0, -2.0), (-0.45, 0.75, -0.45), (-0.2, 0.45, 0.85), D, 'shaft', chest=(-3, 22, 0), torso=(0, 9, 0))),
          (H, V((-5.0, 9.0, -8.0), (0.7, -0.25, 0.65), (0.6, -0.75, -0.2), D, 'shaft', chest=(10, -10, 0), torso=(5, -5, 0))),
          (H + 2.4, V((-8.0, 11.0, -5.0), (0.85, -0.45, 0.25), (0.45, -0.55, -0.7), D, 'shaft', chest=(12, -24, 0), torso=(6, -10, 0)))]
    Dm = max(2.5, D * 0.4) if kind != 'bat' else D
    r = [(RH * 0.55, V((-3.0, -4.0, -1.0), (0.1, 0.55, -0.83), (0, 0.85, 0.5), D, 'shaft', chest=(-14, -4, 0), torso=(-5, -2, 0), head=(0, 0, 0), pole_r=(-1.0, 0.2, 0.2), pole_l=(1.0, 0.2, 0.2))),
         (RH * 0.85, V((-3.0, -4.5, -0.5), (0.1, 0.45, -0.89), (0, 0.9, 0.42), D, 'shaft', chest=(-16, -4, 0), torso=(-6, -2, 0), head=(0, 0, 0), pole_r=(-1.0, 0.2, 0.2), pole_l=(1.0, 0.2, 0.2))),
         (RH, V((-3.0, 9.0, -9.0), (0.0, -0.35, 0.94), (0, -0.94, -0.35), Dm, 'shaft', chest=(24, 2, 0), torso=(10, 1, 0), head=(16, 0, 0))),
         (RH + 3, V((-3.0, 11.0, -8.0), (0.0, -0.65, 0.76), (0, -0.76, -0.65), Dm, 'shaft', chest=(26, 2, 0), torso=(11, 1, 0), head=(18, 0, 0)))]
    return hold, a1, a2, r


def katana(L, H, R, RH, D):
    """일본도: 오른손 = 코등이 쪽, 왼손 = 자루 끝 (자루 따라 −D)"""
    hold = V((-1.5, 7.0, -8.5), (-0.05, 0.5, 0.87), (0, -0.87, 0.5), -D, 'shaft', chest=(3, 6, 0), head=(6, 0, 0))
    a1 = [(H * 0.5, V((-5.0, -2.0, -3.0), (0.35, 0.6, -0.72), (0.15, 0.55, 0.82), -D, 'shaft', chest=(-6, -14, 0), torso=(-2, -6, 0), head=(2, 0, 0))),
          (H, V((-0.5, 7.0, -10.5), (-0.75, -0.3, 0.6), (-0.6, -0.75, -0.2), -D, 'shaft', chest=(12, 12, 0), torso=(6, 6, 0))),
          (H + 2, V((2.0, 10.0, -8.0), (-0.8, -0.55, 0.25), (-0.45, -0.55, -0.7), -D, 'shaft', chest=(14, 20, 0), torso=(7, 9, 0)))]
    a2 = [(H * 0.5, V((1.5, -2.0, -3.5), (-0.4, 0.6, -0.69), (-0.15, 0.55, 0.82), -D, 'shaft', chest=(-6, 14, 0), torso=(-2, 6, 0), head=(2, 0, 0))),
          (H, V((-4.0, 7.0, -10.5), (0.75, -0.3, 0.6), (0.6, -0.75, -0.2), -D, 'shaft', chest=(12, -12, 0), torso=(6, -6, 0))),
          (H + 2, V((-6.5, 10.0, -8.0), (0.8, -0.55, 0.25), (0.45, -0.55, -0.7), -D, 'shaft', chest=(14, -20, 0), torso=(7, -9, 0)))]
    r = [(RH * 0.55, V((-2.0, -6.0, -2.5), (0.05, 0.5, -0.86), (0, 0.85, 0.5), -D, 'shaft', chest=(-12, 0, 0), torso=(-4, 0, 0), head=(0, 0, 0), pole_r=(-1.0, 0.3, 0.2), pole_l=(1.0, 0.3, 0.2))),
         (RH * 0.85, V((-2.0, -6.5, -2.0), (0.05, 0.42, -0.9), (0, 0.9, 0.42), -D, 'shaft', chest=(-13, 0, 0), torso=(-5, 0, 0), head=(0, 0, 0), pole_r=(-1.0, 0.3, 0.2), pole_l=(1.0, 0.3, 0.2))),
         (RH, V((-1.5, 6.0, -11.0), (-0.08, -0.2, 0.97), (0, -0.97, -0.2), -D, 'shaft', chest=(18, 0, 0), torso=(8, 0, 0), head=(14, 0, 0))),
         (RH + 3, V((-1.5, 8.0, -10.0), (-0.1, -0.42, 0.9), (0, -0.9, -0.42), -D, 'shaft', chest=(20, 0, 0), torso=(9, 0, 0), head=(16, 0, 0)))]
    return hold, a1, a2, r


def pole(L, H, R, RH, D):
    """창 · 쇠스랑: 오른손 = 끝 (허리), 왼손 = 앞 (자루 따라 D), 찌르면 왼손이 미끄러짐"""
    F = (0, 1, 0)
    hold = V((-5.0, 10.0, -1.0), (-0.1, 0.12, 0.99), F, D, 'shaft', chest=(3, 10, 0), torso=(1, 6, 0), head=(4, -6, 0))
    def th(t, back, fwd_y, d, ch):
        return (t, V((-4.5, fwd_y, back), (-0.08, 0.1, 0.99), F, d, 'shaft', chest=ch, torso=(ch[0] * 0.4, ch[1] * 0.5, 0), head=(4, -ch[1] * 0.6, 0)))
    a1 = [th(H * 0.55, 1.5, 10.0, D + 1.5, (0, 14, 0)), th(H, -8.5, 8.5, max(3.0, D - 8.0), (12, 2, 0)), th(H + 1.6, -9.0, 8.5, max(3.0, D - 8.5), (12, 2, 0))]
    a2 = [th(H * 0.55, 1.5, 9.5, D + 1.5, (0, 14, 0)), th(H, -8.5, 6.5, max(3.0, D - 8.0), (8, 2, 0)), th(H + 1.6, -9.0, 6.5, max(3.0, D - 8.5), (8, 2, 0))]
    r = [th(RH * 0.5, 2.5, 10.5, D + 2.0, (-2, 18, 0)), th(RH * 0.85, 3.0, 10.5, D + 2.0, (-2, 19, 0)), th(RH, -11.0, 8.0, 2.5, (16, 0, 0)), th(RH + 4, -10.0, 8.5, 3.0, (14, 2, 0))]
    return hold, a1, a2, r


def gloves(L, H, R, RH):
    """권투: 두 주먹 (무기 방향은 아무 값 — 글러브는 손에 붙음)"""
    G = dict(d=(0, 1, 0.2), face=(0, 0, 1))
    GRD_R, GRD_L = (-2.6, 1.2, -5.6), (2.4, 0.8, -6.6)
    def P(rh, lh, ch=(4, 0, 0), pr=(-0.7, 1.0, 0.35), pl=(0.7, 1.0, 0.35), hd=(4, 0, 0)):
        return V(rh, G['d'], G['face'], lh, chest=ch, head=hd, torso=(ch[0] * 0.4, ch[1] * 0.5, 0), pole_r=pr, pole_l=pl)
    hold = P(GRD_R, GRD_L)
    a1 = [(H * 0.4, P(GRD_R, (2.6, 1.0, -6.0), (4, 4, 0))), (H, P(GRD_R, (1.0, 0.6, -12.5), (6, 12, 0), pl=(0.9, 0.6, 0.2))), (H + 1.2, P(GRD_R, (1.0, 0.6, -12.3), (6, 12, 0), pl=(0.9, 0.6, 0.2)))]
    a2 = [(H * 0.4, P((-2.8, 1.4, -5.0), GRD_L, (4, -4, 0))), (H, P((-1.0, 0.8, -12.8), (2.6, 0.8, -6.0), (8, 18, 0), pr=(-0.9, 0.6, 0.2))), (H + 1.2, P((-1.0, 0.8, -12.6), (2.6, 0.8, -6.0), (8, 18, 0), pr=(-0.9, 0.6, 0.2)))]
    hk = (-1.0, 0.0, 0.2)                                            # 훅: 팔꿈치가 옆으로 (어깨 높이)
    r = [(RH * 0.5, P((-6.5, 1.5, -4.0), GRD_L, (4, -20, 0), pr=hk)), (RH * 0.85, P((-6.0, 1.4, -6.5), GRD_L, (4, -10, 0), pr=hk)),
         (RH, P((0.8, 1.0, -8.0), (2.6, 0.8, -6.0), (6, 24, 0), pr=hk)), (RH + 1.6, P((2.5, 1.2, -6.5), (2.6, 0.8, -6.0), (6, 30, 0), pr=hk))]
    return hold, a1, a2, r


# 종류 · 무기 (mrw_anim.CFG 와 같은 나눔), D = 두 손 사이 px
KIND = {'box_cutter': 'knife', 'sashimi': 'knife', 'cleaver': 'blade', 'machete': 'blade', 'claw_hammer': 'blade', 'pipe_wrench': 'blade',
        'frying_pan': 'blade', 'wood_club': 'blade', 'pipe_club': 'blade', 'riot_baton': 'blade', 'expandable_baton': 'blade', 'sickle': 'blade',
        'boxing_gloves': 'gloves', 'fire_axe': 'heavy', 'sledgehammer': 'heavy', 'shovel': 'heavy_long', 'road_sign': 'heavy_long', 'wood_plank': 'bat',
        'katana': 'katana', 'pitchfork': 'pole', 'wood_spear': 'pole'}
DIST = {'heavy': 5.0, 'heavy_long': 5.5, 'bat': 2.4, 'katana': 3.0, 'pole': 6.0}


def build(kind, L, H, R, RH):
    if kind in ('knife', 'blade'): return one_hand(L, H, R, RH, kind)
    if kind in ('heavy', 'heavy_long', 'bat'): return two_hand(L, H, R, RH, kind, DIST[kind])
    if kind == 'katana': return katana(L, H, R, RH, DIST[kind])
    if kind == 'pole': return pole(L, H, R, RH, DIST[kind])
    return gloves(L, H, R, RH)


def event(hold, keys, length):
    ks = [(0.0, hold)] + [(tick(t / 20) if False else round(t, 2), v) for t, v in keys] + [(round(length, 2), hold)]
    return {'len': round(length, 2), 'loop': False, 'additive': False, 'keys': [[t, [round(float(x), 4) for x in v]] for t, v in ks]}, ks


def timings(wid):
    d = json.load(open(f'{DATA}/{wid}.json'))['data']['attack']
    return d['attack_left']['cooldown'], d['attack_left']['delay'], d['attack_right']['cooldown'], d['attack_right']['delay']


def export():
    os.makedirs(OUT, exist_ok=True); idx = {}; res = {}
    for wid, kind in KIND.items():
        L, H, R, RH = timings(wid)                                                        # 틱
        hold, a1, a2, r = build(kind, L, H, R, RH)
        e1, k1 = event(hold, a1, L); e2, k2 = event(hold, a2, L); e3, k3 = event(hold, r, R)
        errs = [GP.build(v)[2] for _, v in k1 + k2 + k3] + [GP.build(hold)[2]]
        json.dump({'hold': [round(float(x), 4) for x in hold], 'left1': e1, 'left2': e2, 'right': e3}, open(f'{OUT}/{wid}.json', 'w'), separators=(',', ':'))
        idx[wid] = kind; res[wid] = round(max(errs), 2)
    json.dump(idx, open(f'{OUT}/index.json', 'w'), indent=1)
    return res


def preview(wid, out):
    """옆 · 앞 비스듬히: 쥔 자세 · 왼① (들기 · 맞음) · 왼② 맞음 · 오른 (들기 · 맞음) — 무기는 자루(갈색) + 머리(회색) 막대로"""
    sys.path.insert(0, '/home/claude/encroach/tools/gunanim')
    import jav_tp_preview as JP
    from PIL import Image, ImageDraw
    kind = KIND[wid]; L, H, R, RH = timings(wid)
    hold, a1, a2, r = build(kind, L, H, R, RH)
    _, k1 = event(hold, a1, L); _, k2 = event(hold, a2, L); _, k3 = event(hold, r, R)
    shots = [('쥔 자세', hold), ('왼① 들기', GP.sample(k1, H * 0.5)), ('왼① 맞음', GP.sample(k1, H)), ('왼② 맞음', GP.sample(k2, H)),
             ('오른 들기', GP.sample(k3, RH * 0.6)), ('오른 맞음', GP.sample(k3, RH))]
    LEN = {'knife': 6, 'blade': 10, 'heavy': 16, 'heavy_long': 22, 'bat': 15, 'katana': 18, 'pole': 28, 'gloves': 0}[kind]
    back = {'katana': 3.5, 'pole': 1.0}.get(kind, 0.5)
    W, Hh, SC = 300, 360, 9.0
    views = ((-40, 8), (-90, 0))
    img = Image.new('RGB', (W * len(shots), (Hh + 26) * len(views)), (30, 32, 36)); d = ImageDraw.Draw(img); F = JP.font(16)
    for c, (lab, v) in enumerate(shots):
        Lr, root, err = GP.build(v); wR, wP = GP.fk(Lr, root)
        Q = []
        def quad(cs, col, R_):
            for a, b, cc, dd, n in [(0, 1, 3, 2, (-1, 0, 0)), (4, 5, 7, 6, (1, 0, 0)), (0, 1, 5, 4, (0, -1, 0)), (2, 3, 7, 6, (0, 1, 0)), (0, 2, 6, 4, (0, 0, -1)), (1, 3, 7, 5, (0, 0, 1))]:
                Q.append((cs[[a, b, cc, dd]], col, R_ @ np.array(n, float)))
        def box(j, x0, y0, z0, x1, y1, z1, col):
            R_, P_, r0 = wR[GP.J[j]], wP[GP.J[j]], GP.REST[GP.J[j]]
            cs = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], float)
            quad((cs - r0) @ R_.T + P_, col, R_)
        for bx in JP.BOXES: box(*bx)
        for (x0, y0), (x1, y1), col in JP.FACE: box('Head', x0, y0, -4.05, x1, y1, -4.0, col)
        if LEN:
            rr, uu, ff = GP.gun_frame(*v[12:15]); g = wP[GP.J['Tool_R']]
            Rw = np.stack([rr, uu, ff], 1)
            def stick(a0, a1_, w, col):
                cs = np.array([[x, y, z] for x in (-w, w) for y in (a0, a1_) for z in (-w, w)], float) @ Rw.T + g
                quad(cs, col, Rw)
            stick(-back, LEN * 0.8, 0.35, (120, 86, 52)); stick(LEN * 0.8, LEN, 0.6, (150, 150, 158))
            stick(LEN * 0.8, LEN, 0.15, (150, 150, 158))
        T = np.zeros((2, 2, 4), np.uint8)
        for rI, (yaw, pitch) in enumerate(views):
            Vm = JP.view_mat(yaw, pitch)
            im = JP.draw(Q, T, Vm, W, Hh, SC, Vm @ np.array([0, 6.0, -4.0]))
            img.paste(im, (c * W, rI * (Hh + 26) + 26))
            d.text((c * W + 6, rI * (Hh + 26) + 4), f'{wid} · {lab}' if rI == 0 else '옆', font=F, fill=(235, 235, 235))
    img.save(out); return out


if __name__ == '__main__':
    print(export())
    os.makedirs('/tmp/mrw', exist_ok=True)
    for w in (sys.argv[1:] or ['machete', 'fire_axe', 'katana', 'pitchfork']): preview(w, f'/tmp/mrw/tp_{w}.png')

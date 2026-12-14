"""담배 3인칭 미리보기 — SmokeClient.third() 와 같은 계산 (바닐라 손, 요구 #173).
1인칭 손 자세(시점 공간)에서 '소품의 맞출 점'(담배 필터 · 불꽃 · 성냥 머리 …)을 머리 틀(모델 px, y 아래)로 옮기고(배율 · 앞당김),
어깨에서 바닐라 팔 한 줄(팔꿈치 없음, 길이 8~13px 로 늘고 줆)을 그 점으로 돌림. 손(팔 끝) 회전 = 1인칭 손 회전을 팔 방향으로 가장 적게 돌린 것.
python3 preview3p.py [틱들] [m] [ang=도]  → /tmp/smoke_3p.png"""
import math, sys
import numpy as np
from PIL import Image
import preview2 as P

S_PX = 16 / 0.9375                       # 블록 → 모델 px (플레이어 모델은 0.9375 배로 그림)
EYE = np.array([0, -3.65, 0])            # 목 회전 중심에서 눈 (모델 px, y 아래)
MV = np.diag([-1.0, -1, 1])              # 시점(오른쪽 +x, 위 +y, 앞 -z) → 모델(왼쪽 +x, 아래 +y, 앞 -z)
MOUTH_FP = np.array([0.0, -0.16, -0.2])  # 1인칭 입술 (시점 공간, anim_build.MOUTH)
MOUTH_TP = np.array([0.0, -0.13, -0.25]) # 3인칭에서 그 점 (얼굴 앞면 바로 앞 · 입 높이)
SQ = np.array([0.85, 0.8, 0.5])          # 입술 기준으로 줄이는 배율 x · y · z (앞뒤를 많이 줄여 손이 얼굴 옆 · 앞에 붙음)
TIP_R = 0.15                             # 입에 문 담배 끝 가까이(블록)는 줄이지 않고 그대로 (라이터 · 성냥 불이 담배 끝에 닿게)
LMIN, LMAX = 6.5, 13.0                   # 바닐라 팔 끝(어깨 회전 중심에서, 원래 10) 늘고 주는 범위 (px)
ANCHOR = {"cig": ("smoke_cig_0", (3.3, 8, 8)), "lighter": ("smoke_flame", (8, 10.6, 8)), "match": ("smoke_match", (8, 11.6, 8)),
          "match_burnt": ("smoke_match", (8, 11.6, 8)), "pack": ("smoke_packcig_2", (7.9, 13.4, 8.1)), "matchbox": ("smoke_matchbox", (8, 8, 8))}


def anchor_local(item, f):
    """손에 든 소품의 맞출 점 (주먹 틀 px) — 없으면 주먹 가운데"""
    if item not in ANCHOR: return np.zeros(3)
    nm, p = ANCHOR[item]
    return P.anchor(nm, p, f) * 16


def tp_point(v):
    """1인칭 시점 공간 점(블록) → 3인칭 머리 틀 모델 px (고개 숙임 · 돌림은 게임에서 곱함)"""
    v = np.asarray(v, float)
    q = MOUTH_TP + (v - MOUTH_FP) * SQ
    tf, tt = mouth_tip()
    w = max(0.0, 1 - np.linalg.norm(v - tf) / TIP_R)
    if w > 0: q = q * (1 - w) + (tt + (v - tf)) * w                     # 담배 끝 둘레는 그대로 옮김
    return MV @ q * S_PX + EYE
_TIP = []
def mouth_tip():
    """입에 문 담배 끝: (1인칭 점, 3인칭에서의 같은 점 — 시점 공간 단위)"""
    if not _TIP:
        Hf = P.hand(P.A["poses"]["MOUTH_CIG"], 1)
        fil, tip = (Hf @ np.array([*P.anchor("smoke_cig_0", (3.3, 8, 8)), 1]))[:3], (Hf @ np.array([*P.anchor("smoke_cig_0", (13.2, 8, 8)), 1]))[:3]
        f_tp = MOUTH_TP + (fil - MOUTH_FP) * SQ
        _TIP.extend([tip, f_tp + (tip - fil)])
    return _TIP


def align(a, b):
    """단위 벡터 a 를 b 로 돌리는 가장 작은 회전"""
    a = a / np.linalg.norm(a); b = b / np.linalg.norm(b)
    v = np.cross(a, b); c = float(a @ b)
    if c < -0.9999: return np.diag([1.0, -1, -1])
    K = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]])
    return np.eye(3) + K + K @ K / (1 + c)


def tp_arm(k, f, item):
    """→ (R 소품 · 손 회전, Ra 팔 회전, S 어깨 px, Le 팔 끝 px, 주먹 px).
    소품은 1인칭 손 회전 그대로(맞출 점이 1인칭과 같은 곳), 팔은 어깨에서 주먹으로 — 팔과 손이 어긋난 만큼 손목이 꺾인 것처럼 보임"""
    Hf = P.hand(k, f)
    a = anchor_local(item, f)
    At = tp_point((Hf @ np.array([*(a / 16), 1]))[:3])
    R = MV @ Hf[:3, :3]
    fist = At - R @ a
    S = np.array([-5.0 * f, 2.0, 0.0]); cx = -1.0 * f
    Ra = R
    for _ in range(4):
        Ra = align(R[:, 1], fist - S - Ra[:, 0] * cx) @ R
    Le = min(LMAX, max(LMIN, float(np.linalg.norm(fist - S - Ra[:, 0] * cx)) + 1))
    return R, Ra, S, Le, fist

L1, L2 = 4.0, 5.0                        # 관절 팔 (PlayerJoints 와 같은 모델): 어깨 회전 중심 → 팔꿈치 4px, 팔꿈치 → 주먹 가운데 5px
def frame(y, xref):
    y = y / np.linalg.norm(y); x = xref - y * (xref @ y); x /= np.linalg.norm(x)
    return np.column_stack([x, y, np.cross(x, y)])
def tp_ik(k, f, item, info=None):
    """두 마디 팔 IK (요구 #176). 바닐라 팔은 손목이 없으니 손(=아래팔 끝) 회전과 소품 회전이 같아야 1인칭처럼 쥔 모양이 됨:
    팔꿈치는 어깨(4px) · 주먹(5px) 두 구 위 원에서 '1인칭 아래팔 방향'에 가장 가까운 점(+ 아래 · 바깥으로 조금),
    아래팔 회전 Rl = 1인칭 손 회전 R 을 그 방향으로 최소 회전 — 소품도 Rl 로 그려서 손에 붙은 채, 맞출 점(불 · 필터)은 반복으로 다시 맞춤.
    → (Rl 손 · 소품, Ru 위팔, S 어깨, E 팔꿈치, 주먹 자리)"""
    Hf = P.hand(k, f)
    a = anchor_local(item, f)
    At = tp_point((Hf @ np.array([*(a / 16), 1]))[:3])
    R = MV @ Hf[:3, :3]
    S = np.array([-5.0 * f, 2.0, 0.0]); c = np.array([-1.0 * f, 0, 0])
    pole = np.array([-0.5 * f, 1.0, 0.3]); pole /= np.linalg.norm(pole)
    Rl = R
    for _ in range(8):
        T = At - Rl @ a - Rl @ c                                           # 주먹 높이의 뼈 줄 점
        d = T - S; D = float(np.linalg.norm(d)); dn = d / D
        D = min(max(D, abs(L1 - L2) + 0.5), L1 + L2 - 0.05)
        Tb = S + dn * D
        ah = (L1 * L1 - L2 * L2 + D * D) / (2 * D); h = math.sqrt(max(0.0, L1 * L1 - ah * ah))
        C = S + dn * ah
        want = (T - Rl[:, 1] * L2) - C; want -= dn * (want @ dn)
        pl = pole - dn * (pole @ dn)
        v = (want / max(1e-6, np.linalg.norm(want))) + 0.35 * pl / max(1e-6, np.linalg.norm(pl))
        v /= max(1e-6, np.linalg.norm(v))
        E = C + v * h
        Rl = align(R[:, 1], (Tb - E) / np.linalg.norm(Tb - E)) @ R
    Ru = frame(E - S, Rl[:, 0])
    fist = Tb + Rl @ c
    if info is not None:
        info.append((math.degrees(math.acos(np.clip(R[:, 1] @ Rl[:, 1], -1, 1))), float(np.linalg.norm(At - (fist + Rl @ a)))))
    return Rl, Ru, S, E, fist

INFO = []
IK_FN = None
def tp_ideal(k, f, item):
    """팔에 매이지 않은 소품 자리 (손 없이 입에 문 담배)"""
    Hf = P.hand(k, f); a = anchor_local(item, f)
    At = tp_point((Hf @ np.array([*(a / 16), 1]))[:3])
    R0 = MV @ Hf[:3, :3]
    return R0, At - R0 @ a


def M4(R, p, s=1 / 16):
    m = np.eye(4); m[:3, :3] = R; m[:3, 3] = np.array(p) * s; return m


def scene3(t, puffs=3, match=False, ang=200, k=0, dist=1.15):
    st = P.state(t, puffs, match, k); I = st["I"]
    W = np.diag([-0.9375, -0.9375, 0.9375, 1])          # 모델 → 세계 (블록, y 위)
    W[:3, 3] = (0, 1.406, 0)
    cam = P.T(0, -0.05, -dist) @ P.RX(8) @ P.RY(ang) @ P.T(0, -1.35, 0)
    sc = P.Scene(cam)
    SKIN, SHIRT, PANTS, HAIR = (214, 168, 132), (70, 110, 140), (60, 60, 90), (70, 50, 40)
    B = lambda fr, to, col, M=np.eye(4): sc.box(W @ M, tuple(v / 16 for v in fr), tuple(v / 16 for v in to), col)
    B((-4, -8, -4), (4, 0, 4), SKIN); B((-4.2, -8.2, -4.2), (4.2, -5.5, 4.2), HAIR)
    B((-2.2, -4.6, -4.05), (-0.8, -3.8, -4.0), (40, 40, 60)); B((0.8, -4.6, -4.05), (2.2, -3.8, -4.0), (40, 40, 60))
    B((-1.2, -2.1, -4.05), (1.2, -1.5, -4.0), (150, 90, 80))          # 입
    B((-4, 0, -2), (4, 12, 2), SHIRT); B((-4, 12, -2), (0, 24, 2), PANTS); B((0, 12, -2), (4, 24, 2), PANTS)
    def cig(Mfist):
        L = min(4, int(st["burn"] * 4.999)) if st["lit"] else 0
        sc.model(W @ Mfist, f"smoke_cig_{L}", 1)
        if st["lit"]: sc.model(W @ Mfist, f"smoke_ember_{L}", 1); sc.model(W @ Mfist, f"smoke_ash_{L}", 1)
    for f, kk, itm in ((1, st["R"], st["Ri"]), (-1, st["L"], st["Li"])):
        if kk[1] < -1.2:                                            # 내린 팔 (바닐라 그대로)
            B((-3 if f > 0 else -1, -2, -2), (1 if f > 0 else 3, 10, 2), SKIN, P.T(-5 / 16 * f, 2 / 16, 0)); continue
        _rf = []
        Rl, Ru, S, E, fist = (IK_FN or tp_ik)(kk, f, itm, _rf) if IK_FN else tp_ik(kk, f, itm)
        Rfa = _rf[0] if _rf and not isinstance(_rf[0], tuple) else Rl
        cx = -1.0 * f
        B((cx - 2, -2, -2), (cx + 2, 4, 2), SHIRT, M4(Ru, S))                             # 위팔 (소매)
        B((cx - 2, 0, -2), (cx + 2, 6, 2), SKIN, M4(Rfa, E))                              # 아래팔 + 손
        Mf = M4(Rl, fist)
        tt = st["lt"]
        if itm == "pack":
            sc.model(W @ Mf, "smoke_pack", f)
            if st["cig"] == "pack": sc.model(W @ Mf, f"smoke_packcig_{min(2, int(P.track(I['out'], tt)[0]))}", f)
        elif itm == "lighter":
            sc.model(W @ Mf, "smoke_lighter_open" if P.track(I["lid"], tt)[0] > 0.5 else "smoke_lighter", f)
            if P.track(I["flame"], tt)[0] > 0.5: sc.model(W @ Mf, "smoke_flame", f)
        elif itm in ("match", "match_burnt"):
            sc.model(W @ Mf, "smoke_" + itm, f)
            if itm == "match" and P.track(I["flame"], tt)[0] > 0.5: sc.model(W @ Mf, "smoke_match_flame", f)
        elif itm == "matchbox":
            sc.model(W @ Mf, "smoke_matchbox", f); sc.model(W @ Mf, f"smoke_tray_{min(2, int(P.track(I['tray'], tt)[0] + 0.5))}", f)
        elif itm == "cig":
            cig(Mf)
    if st["cig"] == "mouth":
        R, p = tp_ideal(P.A["poses"]["MOUTH_CIG"], 1, "cig")
        cig(M4(R, p))
    return sc.render(f"t={t} {st['ph']}:{st['lt']:.0f} {st['Ri']}/{st['Li']}", bg=False)


if __name__ == "__main__":
    args = sys.argv[1:]
    match = "m" in args
    ang = int(next((a[4:] for a in args if a.startswith("ang=")), "200"))
    dist = float(next((a[5:] for a in args if a.startswith("dist=")), "1.15"))
    ticks = [int(a) for a in args if a.lstrip("-").isdigit()]
    P.W, P.H = 360, 360
    ims = [scene3(t, 3, match, ang, dist=dist) for t in ticks]
    cols = min(4, len(ims)); rows = (len(ims) + cols - 1) // cols
    sheet = Image.new("RGB", (P.W * cols, P.H * rows))
    for i, im in enumerate(ims): sheet.paste(im, ((i % cols) * P.W, (i // cols) * P.H))
    sheet.save("/tmp/smoke_3p.png"); print("ok", len(ims), [(round(x), round(y, 2)) for x, y in INFO])

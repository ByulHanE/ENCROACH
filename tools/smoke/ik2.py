"""요구 #192: 3인칭 팔 IK 안정화 — 팔꿈치는 자연스러운 방향(아래 · 바깥 · 뒤)을 주로 따르고, 위팔 비틀림은 팔꿈치 경첩축으로, 팔을 너무 접지 않음"""
import math, numpy as np
import preview2 as P, preview3p as Q
L1, L2 = Q.L1, Q.L2
DMIN = 3.9                                  # 어깨 ~ 주먹 최소 거리 (팔꿈치 최대 약 130° 접힘)
W_HINT, W_POLE = 0.30, 1.0                  # 1인칭 아래팔 방향 힌트 · 자연 방향 비중
DFLT = np.array([0.0, 0.55, -0.85]); DFLT /= np.linalg.norm(DFLT)   # 어깨에서 앞 · 조금 아래 (모델: y 아래, -z 앞)
def tp_ik2(k, f, item, info=None):
    Hf = P.hand(k, f)
    a = Q.anchor_local(item, f)
    At = Q.tp_point((Hf @ np.array([*(a / 16), 1]))[:3])
    R = Q.MV @ Hf[:3, :3]
    S = np.array([-5.0 * f, 2.0, 0.0]); c = np.array([-1.0 * f, 0, 0])
    pole = np.array([-0.6 * f, 1.0, 0.45]); pole /= np.linalg.norm(pole)
    Rl = R
    for _ in range(8):
        T = At - Rl @ a - Rl @ c
        d = T - S; D = float(np.linalg.norm(d))
        if D < DMIN + 2.0:                                                   # 주먹이 어깨에 가까우면 방향이 흔들림 → 앞 · 아래로 밀어 안정
            d = d + DFLT * (DMIN + 2.0 - D)
        dn = d / np.linalg.norm(d)
        D = min(max(D, DMIN), L1 + L2 - 0.05)
        Tb = S + dn * D
        ah = (L1 * L1 - L2 * L2 + D * D) / (2 * D); h = math.sqrt(max(0.0, L1 * L1 - ah * ah))
        C = S + dn * ah
        want = (T - Rl[:, 1] * L2) - C; want -= dn * (want @ dn)
        pl = pole - dn * (pole @ dn)
        nw, npl = np.linalg.norm(want), np.linalg.norm(pl)
        v = (want / nw if nw > 1e-6 else 0) * W_HINT + (pl / npl if npl > 1e-6 else 0) * W_POLE
        v = np.asarray(v, float); v /= max(1e-6, np.linalg.norm(v))
        E = C + v * h
        Rl = Q.align(R[:, 1], (Tb - E) / np.linalg.norm(Tb - E)) @ R
    up = (E - S) / np.linalg.norm(E - S); fo = (Tb - E) / np.linalg.norm(Tb - E)
    xh = np.cross(up, fo); s = np.linalg.norm(xh)
    xr = Rl[:, 0] - up * (Rl[:, 0] @ up); xr /= max(1e-6, np.linalg.norm(xr))
    if s > 1e-4:
        xh /= s
        if -(np.cross(xh, up)) @ fo < 0: xh = -xh                        # 팔 앞면(-z) 쪽으로 굽게
        if xr @ xh < 0: xr = -xr
        w = min(1.0, max(0.0, (math.degrees(math.asin(min(1, s))) - 4) / 12))
        x = xh * w + xr * (1 - w); x /= np.linalg.norm(x)
    else: x = xr
    Ru = np.column_stack([x, up, np.cross(x, up)])
    # 아래팔(손 포함) 상자: 팔꿈치 경첩과 같은 축으로 (비틀림 없음) — 소품은 손 회전 Rl 그대로
    fo = Rl[:, 1]; xh = x - fo * (x @ fo); xh /= max(1e-6, np.linalg.norm(xh))
    tw = math.atan2(np.cross(xh, Rl[:, 0]) @ fo, xh @ Rl[:, 0]); tw = max(-math.radians(35), min(math.radians(35), tw))
    xf = xh * math.cos(tw) + np.cross(fo, xh) * math.sin(tw); xf /= np.linalg.norm(xf)
    Rf = np.column_stack([xf, fo, np.cross(xf, fo)])
    fist = Tb + Rl @ c
    if info is not None: info.append(Rf)
    return Rl, Ru, S, E, fist

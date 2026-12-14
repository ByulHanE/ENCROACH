"""담배 연출용 진짜 손 (손바닥 + 손가락 4개 × 3마디 + 엄지 3마디) — preview2 · anim_build · SmokeHands(Java) 공용 정의.
틀 = 주먹 틀(px): +y 손가락 방향, +x 손바닥 쪽, -z 엄지 쪽 (바닐라 오른팔: 손바닥 +x 몸 안쪽, 엄지 -z 앞). 손목은 y = WRIST.
뼈 회전은 ModelPart 와 같은 순서 T(pivot) · RZ · RY · RX (도), 손가락은 손바닥 쪽(+x)으로 굽힘 = RZ(-각).
쥐는 모양(grip) = 손가락 4개 [벌림, 첫마디, 둘째, 끝마디] + 엄지 [벌림, 밑마디, 가운데, 끝] (도)."""
import math
import numpy as np

def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def RX(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]])
def RY(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]])
def RZ(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]])

def euler_zyx(M):
    """회전 행렬 → (x, y, z)도, M = RZ(z)·RY(y)·RX(x)"""
    y = math.asin(max(-1, min(1, -M[2, 0])))
    x = math.atan2(M[2, 1], M[2, 2]); z = math.atan2(M[1, 0], M[0, 0])
    return [round(math.degrees(x), 3), round(math.degrees(y), 3), round(math.degrees(z), 3)]

WRIST = -2.7
FX = -0.2                                                    # 손가락 뿌리 x (손바닥 두께 가운데)
# 손가락: 이름, z(엄지 쪽 -), 뿌리 y, 마디 길이, 굵기
FINGERS = [("index", -1.46, 0.0, (1.3, 0.85, 0.7), 0.82),
           ("middle", -0.49, 0.12, (1.4, 0.9, 0.75), 0.84),
           ("ring", 0.48, 0.0, (1.3, 0.85, 0.7), 0.8),
           ("pinky", 1.42, -0.3, (1.0, 0.65, 0.6), 0.72)]
THUMB_PIVOT = (0.15, -2.0, -1.3)
THUMB_LEN = (1.2, 1.0, 0.85)

def _thumb_base():
    a = np.array([0.3, 0.72, -0.62]); a /= np.linalg.norm(a)           # 엄지 방향 (손바닥 쪽 · 손가락 쪽 · 바깥)
    c = np.array([0.55, 0.1, 0.83]); c -= a * (c @ a); c /= np.linalg.norm(c)   # 굽히는 쪽 (검지 뿌리 쪽)
    z = np.cross(c, a)
    M = np.eye(4); M[:3, :3] = np.column_stack([c, a, z])
    return euler_zyx(M)
THUMB_BASE = _thumb_base()

# 뼈: [이름, 부모 번호, 회전 중심(px), 기본 회전(도 x,y,z), 상자(from, to) 또는 None, 텍스처 종류]
BONES = []
def bone(name, parent, pivot, rot, box, uv):
    BONES.append([name, parent, list(pivot), list(rot), box, uv]); return len(BONES) - 1
PALM = bone("palm", -1, (0, 0, 0), (0, 0, 0), [[-0.9, WRIST - 0.4, -2.0], [0.5, 0.15, 2.0]], "palm")
bone("pad", PALM, (0, 0, 0), (0, 0, 0), [[0.4, WRIST + 0.1, -1.95], [0.85, -0.8, -0.35]], "palm")           # 엄지 두덩
bone("heel", PALM, (0, 0, 0), (0, 0, 0), [[0.4, WRIST + 0.1, 0.2], [0.7, -1.0, 1.95]], "palm")        # 새끼 두덩
FB = {}
for i, (nm, z, y0, L, w) in enumerate(FINGERS):
    h = w / 2; d = 0.86 / 2
    a = bone(nm + "0", PALM, (FX, y0, z), (0, 0, 0), [[-h, -0.25, -d], [h, L[0], d]], "finger")
    b = bone(nm + "1", a, (0, L[0], 0), (0, 0, 0), [[-h + 0.02, -0.2, -d + 0.02], [h - 0.02, L[1], d - 0.02]], "finger")
    c = bone(nm + "2", b, (0, L[1], 0), (0, 0, 0), [[-h + 0.05, -0.2, -d + 0.04], [h - 0.05, L[2], d - 0.04]], "tip")
    FB[i] = (a, b, c)
TB = bone("thumb", PALM, THUMB_PIVOT, THUMB_BASE, None, "")
t0 = bone("thumb0", TB, (0, 0, 0), (0, 0, 0), [[-0.52, -0.3, -0.52], [0.52, THUMB_LEN[0], 0.52]], "finger")
t1 = bone("thumb1", t0, (0, THUMB_LEN[0], 0), (0, 0, 0), [[-0.48, -0.2, -0.48], [0.48, THUMB_LEN[1], 0.48]], "finger")
t2 = bone("thumb2", t1, (0, THUMB_LEN[1], 0), (0, 0, 0), [[-0.44, -0.2, -0.44], [0.44, THUMB_LEN[2], 0.44]], "tip")
THB = (t0, t1, t2)

def g(f, t): return [v for row in f for v in row] + list(t)
GRIPS = {   # 엄지 4값은 rig.solve_thumb 로 엄지 끝이 닿을 자리를 풀어 넣은 값
    # 편히 둠
    "RELAX": [4, 14, 22, 12, 0, 16, 24, 14, -4, 22, 28, 16, -9, 28, 32, 18, 16.5, -6.5, 31.7, 33.0],
    # 편 손 (튕긴 뒤)
    "OPEN": [8, 4, 4, 2, 1, 3, 4, 2, -6, 5, 5, 3, -13, 8, 6, 3, -15, 0, 0, 0],
    # 담배를 검지 · 중지 사이에 (약지 · 새끼는 말아 넣음, 영상처럼)
    "CIG": [9, 12, 18, 10, -4, 14, 20, 12, -8, 58, 80, 40, -12, 64, 82, 42, 18.1, -26.9, 46.7, 53.5],
    # 담뱃갑: 네 손가락이 윗면을 넘어 감싸고 엄지가 앞면을 누름
    "PACK": [2, 40, 95, 40, 0, 42, 95, 42, -2, 46, 95, 44, -4, 52, 95, 46, -8.4, 4.0, 49.9, 38.6],
    # 라이터: 주먹으로 쥐고 엄지를 뚜껑 · 부싯돌 쪽으로
    "LIGHTER": [0, 55, 95, 45, 0, 58, 95, 45, -2, 62, 95, 46, -4, 66, 95, 48, -7.0, -12.9, 23.4, 29.3],
    # 성냥갑: 손바닥에 얹고 손가락이 위를 감쌈, 엄지는 앞면
    "BOX": [2, 30, 95, 40, 0, 32, 95, 42, -2, 36, 95, 44, -4, 40, 95, 46, -4.7, 8.0, 56.9, 40.4],
    # 성냥: 엄지 살 · 검지 끝으로 집음
    "PINCH": [6, 40, 55, 25, 0, 58, 80, 40, -3, 72, 95, 45, -6, 78, 95, 46, 3.1, 28.7, 4.4, -7.4],
}
ITEM_GRIP = {"none": "RELAX", "pack": "PACK", "lighter": "LIGHTER", "match": "PINCH", "match_burnt": "PINCH", "matchbox": "BOX", "cig": "CIG", "open": "OPEN"}
BLEND = 4.0                                                  # 쥐는 모양 바뀌는 틱

def var_rot(i, grip):
    """뼈 i 의 손가락 회전(도 x,y,z) — 기본 회전에 더함"""
    for f, (a, b, c) in FB.items():
        s, m, p, d = grip[f * 4:f * 4 + 4]
        if i == a: return (-s, 0, -m)          # 벌림 + = 엄지 쪽(-z)
        if i == b: return (0, 0, -p)
        if i == c: return (0, 0, -d)
    ab, f0, f1, f2 = grip[16:20]
    if i == THB[0]: return (ab, 0, -f0)
    if i == THB[1]: return (0, 0, -f1)
    if i == THB[2]: return (0, 0, -f2)
    return (0, 0, 0)

def fk(grip):
    """뼈마다 주먹 틀 행렬 (단위 블록)"""
    out = []
    for i, (nm, par, pv, rot, box, uv) in enumerate(BONES):
        v = var_rot(i, grip)
        L = T(pv[0] / 16, pv[1] / 16, pv[2] / 16) @ RZ(rot[2] + v[2]) @ RY(rot[1] + v[1]) @ RX(rot[0] + v[0])
        out.append((out[par] @ L) if par >= 0 else L)
    return out

def bone_point(grip, name, p):
    """뼈 name 의 점 p(px) → 주먹 틀(블록)"""
    i = next(k for k, b in enumerate(BONES) if b[0] == name)
    return (fk(grip)[i] @ np.array([p[0] / 16, p[1] / 16, p[2] / 16, 1]))[:3]

def blend(a, b, u): return [x + (y - x) * u for x, y in zip(GRIPS[a] if isinstance(a, str) else a, GRIPS[b] if isinstance(b, str) else b)]
def grip_at(items, t):
    """손에 든 소품 바뀜 [[틱, 소품]...] → 지금 쥐는 모양 (바뀐 뒤 BLEND 틱 동안 이어 바꿈)"""
    cur, prev, at = items[0][1], items[0][1], -1e9
    for k in items:
        if t >= k[0] and k[1] != cur: prev, cur, at = cur, k[1], k[0]
    u = max(0.0, min(1.0, (t - at) / BLEND)); u = u * u * (3 - 2 * u)
    return blend(ITEM_GRIP.get(prev, "RELAX"), ITEM_GRIP.get(cur, "RELAX"), u)

def export():
    return {"wrist": WRIST, "blend": BLEND, "item_grip": ITEM_GRIP, "grips": GRIPS,
            "bones": [[nm, par, *pv, *rot, *(box[0] + box[1] if box else []), uv] for nm, par, pv, rot, box, uv in BONES]}

# ───────────────── 소품을 손에 붙이는 자리 (주먹 틀): [x,y,z(px), rx,ry,rz, 크기], 변환 = T · RY · RX · RZ · S (모델 가운데 8,8,8)
def orient(ax, ay):
    """모델 x 축 → ax, 모델 y 축 → ay 가 되는 회전 [rx, ry, rz] (RY·RX·RZ)"""
    y = np.array(ay, float); y /= np.linalg.norm(y)
    x = np.array(ax, float); x -= y * (x @ y); x /= np.linalg.norm(x)
    M = np.column_stack([x, y, np.cross(x, y)])
    return rot_yxz(M)
def rot_yxz(M):
    """회전 행렬 → [rx, ry, rz] (M = RY·RX·RZ), 짐벌 잠김(rx = ±90)도 처리"""
    rx = math.degrees(math.asin(max(-1, min(1, -M[1, 2]))))
    if abs(M[1, 2]) > 0.9999:
        ry = math.degrees(math.atan2(-M[2, 0], M[0, 0])); rz = 0.0
    else:
        ry = math.degrees(math.atan2(M[0, 2], M[2, 2])); rz = math.degrees(math.atan2(M[1, 0], M[1, 1]))
    return [round(rx, 3), round(ry, 3), round(rz, 3)]
def gmat(g): return T(g[0] / 16, g[1] / 16, g[2] / 16) @ RY(g[4]) @ RX(g[3]) @ RZ(g[5]) @ np.diag([g[6], g[6], g[6], 1.0])
def place(at, model_pt, ax, ay, sc):
    """모델 점 model_pt(px 0~16) 이 주먹 틀 at(px) 에 오도록"""
    r = orient(ax, ay); g = [0, 0, 0, *r, sc]
    v = gmat(g) @ np.array([(model_pt[0] - 8) / 16, (model_pt[1] - 8) / 16, (model_pt[2] - 8) / 16, 1])
    return [round(at[0] - v[0] * 16, 3), round(at[1] - v[1] * 16, 3), round(at[2] - v[2] * 16, 3), *r, sc]

def solve_thumb(grip, target, pad=0.5):
    """엄지 끝(살) 이 target(px) 에 닿도록 엄지 4값 [벌림, 밑, 가운데, 끝] 풀기 (작은 각 선호)"""
    from scipy.optimize import minimize
    tgt = np.array(target) / 16
    def cost(v):
        g = list(grip[:16]) + list(v)
        p = bone_point(g, "thumb2", (pad * 0.44, THUMB_LEN[2] * 0.75, 0))
        return np.sum((p - tgt) ** 2) * 256 + 1e-5 * np.sum(np.array(v) ** 2)
    best = None
    for s in ([0, 20, 15, 10], [30, 30, 20, 10], [-30, 10, 10, 5], [0, 50, 40, 20]):
        r = minimize(cost, s, bounds=[(-60, 60), (-30, 80), (-10, 80), (-10, 70)])
        if best is None or r.fun < best.fun: best = r
    return [round(float(x), 1) for x in best.x], round(float(best.fun) ** 0.5, 3)


def prop_grips():
    """소품마다 주먹 틀에 붙이는 자리 (anim_build → smoke_anim.json grip)"""
    G = GRIPS
    cig_at = (bone_point(G["CIG"], "index0", (0, 0.75, 0)) + bone_point(G["CIG"], "middle0", (0, 0.75, 0))) / 2 * 16
    cig = place(cig_at, (5.0, 8, 8), (-1, 0.35, 0), (0.35, 1, 0), 0.55)        # 검지 · 중지 사이, 필터는 손바닥 쪽, 불 끝은 손등 너머
    pack = place((1.1, -0.5, -2.1), (8, 6, 8), (0, 1, 0), (0, 0, -1), 0.42)    # 갑 위(뚜껑) → 엄지 쪽, 두께 → 손바닥 앞
    lighter = place((0.95, -0.35, -1.9), (8, 6.75, 8), (0, 1, 0), (0, 0, -1), 0.4)
    box = place((1.0, -0.6, -0.4), (8, 8, 8), (0, 0, -1), (1, 0, 0), 0.5)       # 서랍 → 엄지 쪽, 마찰면(모델 z 10.5) → 손목 쪽
    tip = bone_point(G["PINCH"], "index2", (0.3, 0.6, 0)) * 16
    match = place(tip, (8, 4, 8), (0, 0, 1), (0.6, 0.3, -0.5), 0.42)            # 엄지 · 검지 끝 사이, 머리는 앞 · 엄지 쪽
    return {"smoke_cig": cig, "cig_rest": cig, "smoke_ember": cig, "smoke_ash": cig, "smoke_butt": cig,
            "smoke_pack": pack, "smoke_lighter": lighter, "smoke_flame": lighter,
            "smoke_match": match, "smoke_matchbox": box, "smoke_tray": box}


# ───────────────── 바닐라 손(팔 상자 4×12×4 의 끝 = 주먹, y -11..+1 px)용 소품 자리 (요구 #173: 바닐라 손 사용)
# 주먹 틀: +y 손끝(위 끝면 y=+1), +x 손바닥 쪽, -z 엄지 쪽. 바닐라 아이템처럼 소품 아래쪽이 주먹 속에 들어가고 위로 나옴.
def vanilla_grips():
    cig = place((2.0, 0.4, -1.1), (5.0, 8, 8), (-0.7, 0.72, 0), (0.72, 0.7, 0), 0.55)      # 손끝 사이: 필터는 손바닥 쪽으로 살짝, 불 끝은 손등 너머 위로
    pack = place((0.2, 1.6, -0.1), (8, 6, 8), (1, 0, 0), (0, 1, 0), 0.42)                 # 갑: 아래 반은 주먹 속, 위(뚜껑)는 위로 · 앞면은 엄지 쪽
    lighter = place((0.4, 1.4, -0.6), (8, 6.75, 8), (1, 0, 0), (0, 1, 0), 0.4)            # 라이터: 세워 쥐고 뚜껑이 위
    match = place((0.8, 1.0, -1.7), (8, 4, 8), (1, 0, 0), (0, 0.8, -0.6), 0.42)           # 성냥: 손끝 엄지 쪽 모서리에 집고 머리는 위 · 앞
    box = place((0.3, 1.4, 0.0), (8, 8, 8), (0, 1, 0), (1, 0, 0), 0.5)                    # 성냥갑: 세워 쥐고 서랍이 위로 · 마찰면은 엄지 쪽/새끼 쪽
    return {"smoke_cig": cig, "cig_rest": cig, "smoke_ember": cig, "smoke_ash": cig, "smoke_butt": cig,
            "smoke_pack": pack, "smoke_lighter": lighter, "smoke_flame": lighter,
            "smoke_match": match, "smoke_matchbox": box, "smoke_tray": box}

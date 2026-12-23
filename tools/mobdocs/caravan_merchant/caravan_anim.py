"""캐러밴 상인 애니메이션 (12/10) — 키프레임 정의 · 미리보기(관절 리그 렌더) · Java 표(PmcAction / PmcAnimTable) 덧붙이기.
채널은 PmcPose 와 같음 (34개, 도 / px): 머리 0-2, 몸통(허리) 3-5, 오른팔 6-8, 왼팔 9-11, 오른다리 12-14, 왼다리 15-17,
 루트 18-22(넘어짐 · 기울기 · 위 px · 앞 px · 돎), 팔꿈치 23-24, 무릎 25-26, 가슴 27-29, 어깨 30-33(오른 위 · 앞, 왼 위 · 앞).
키프레임: 적은 채널은 다음에 바꿀 때까지 유지(None = 기본 자세로). 0틱은 기본 자세.
배낭 연출(CaravanPackLayer 와 같은 계산): UNPACK 은 SWING 구간에 배낭을 가슴 앞으로 돌려 내리고 mark 틱에 땅에 놓음(PACK_GROUND),
 PACK 은 mark 틱에 땅의 배낭을 들어 올리고 SWING 구간에 등으로 넘김.
쓰기: python3 caravan_anim.py preview   — 미리보기 이미지
      python3 caravan_anim.py java      — PmcAction · PmcAnimTable · CaravanAnim.java 갱신"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))

CH = 34
NAMES = ["head_x", "head_y", "head_z", "body_x", "body_y", "body_z", "rarm_x", "rarm_y", "rarm_z", "larm_x", "larm_y", "larm_z",
         "rleg_x", "rleg_y", "rleg_z", "lleg_x", "lleg_y", "lleg_z", "root_pitch", "root_roll", "root_up", "root_fwd", "root_yaw",
         "relbow", "lelbow", "rknee", "lknee", "chest_x", "chest_y", "chest_z", "rsh_up", "rsh_fwd", "lsh_up", "lsh_fwd"]
IDX = {n: i for i, n in enumerate(NAMES)}
CROUCH = dict(root_up=-5.1, rleg_x=-72, lleg_x=-72, rknee=108, lknee=108, rleg_z=7, lleg_z=-7, body_x=14)        # 쪼그려 앉기 (두 무릎 · 엉덩이 · 허리)
STAND = dict(root_up=None, rleg_x=None, lleg_x=None, rknee=None, lknee=None, rleg_z=None, lleg_z=None, body_x=None)

# ---------------------------------------------------------------- 동작 정의: 이름 → (길이, 반복, mark, [(틱, {채널: 값})])
ACTIONS = {
    # 1) 짐 풀기: 끈을 잡고 → 어깨에서 빼며 배낭을 앞으로 돌림(16~28) → 쪼그려 앉아 땅에 놓음(mark 42) → 일어나 손을 턴다
    "CARAVAN_UNPACK": (64, False, 42, [
        (0, {}),
        (8, dict(rarm_x=-38, rarm_z=8, relbow=128, larm_x=-38, larm_z=-8, lelbow=128, head_x=8)),              # 두 손이 가슴 끈에
        (14, dict(rsh_up=1.2, lsh_up=1.2, rarm_x=-30, relbow=120, larm_x=-30, lelbow=120, chest_x=-6)),        # 어깨를 으쓱하며 끈을 벗김
        (20, dict(rsh_up=0, lsh_up=0, chest_x=10, body_y=-24, rarm_x=-52, rarm_y=-20, rarm_z=14, relbow=70,
                  larm_x=-46, larm_y=20, larm_z=-6, lelbow=60, head_y=-18)),                                     # 몸을 틀며 배낭을 옆으로 돌림
        (28, dict(body_y=0, head_y=0, chest_x=14, rarm_x=-58, rarm_y=-12, rarm_z=-6, relbow=48,
                  larm_x=-58, larm_y=12, larm_z=6, lelbow=48, head_x=22)),                                       # 배낭이 가슴 앞, 두 손으로 틀을 잡음
        (36, dict(CROUCH, chest_x=16, rarm_x=-40, relbow=34, larm_x=-40, lelbow=34, head_x=8)),               # 쪼그려 앉아 내림
        (42, dict(chest_x=18, rarm_x=-28, relbow=24, larm_x=-28, lelbow=24)),                                    # 땅에 닿음 (mark)
        (48, dict(chest_x=10, rarm_x=-16, relbow=18, larm_x=-16, lelbow=18, head_x=14)),
        (54, dict(STAND, chest_x=0, head_x=4, rarm_x=-46, rarm_y=-28, rarm_z=0, relbow=70,
                  larm_x=-46, larm_y=28, larm_z=0, lelbow=70)),                                                  # 일어나 두 손을 모아
        (57, dict(rarm_y=-38, larm_y=38)), (59, dict(rarm_y=-24, larm_y=24)), (61, dict(rarm_y=-36, larm_y=36)),   # 탁탁 턴다
        (64, dict(rarm_x=None, rarm_y=None, rarm_z=None, relbow=None, larm_x=None, larm_y=None, larm_z=None, lelbow=None,
                  head_x=None, chest_x=None))]),
    # 2) 짐 싸기: 쪼그려 앉아 틀을 잡고(mark 14 에 들어 올림) → 일어나며 들고 → 몸을 틀어 등으로 넘김(24~36) → 으쓱 · 끈 당기기
    "CARAVAN_PACK": (58, False, 14, [
        (0, {}),
        (10, dict(CROUCH, chest_x=18, head_x=8, rarm_x=-28, relbow=24, larm_x=-28, lelbow=24)),
        (14, dict(chest_x=16, rarm_x=-34, relbow=30, larm_x=-34, lelbow=30)),                                    # 잡음 (mark)
        (22, dict(STAND, chest_x=12, head_x=14, rarm_x=-58, rarm_y=-12, rarm_z=-6, relbow=48,
                  larm_x=-58, larm_y=12, larm_z=6, lelbow=48)),                                                  # 들고 일어섬 (배낭 가슴 앞)
        (30, dict(chest_x=6, body_y=26, head_y=18, head_x=0, rarm_x=-120, rarm_y=-24, rarm_z=24, relbow=96,
                  larm_x=-70, larm_y=30, larm_z=-14, lelbow=80)),                                                # 몸을 틀며 머리 위로 넘김
        (36, dict(body_y=0, head_y=0, chest_x=16, rarm_x=-40, rarm_y=0, rarm_z=10, relbow=124,
                  larm_x=-40, larm_y=0, larm_z=-10, lelbow=124)),                                                # 등에 얹고 끈을 잡음 (상체 숙임)
        (41, dict(chest_x=-4, rsh_up=1.4, lsh_up=1.4)), (45, dict(chest_x=6, rsh_up=0, lsh_up=0)),             # 으쓱 — 무게 맞추기
        (50, dict(chest_x=0, rarm_x=-30, relbow=112, larm_x=-30, lelbow=112)),                                  # 끈 당기기
        (52, dict(rarm_x=-26, relbow=100, larm_x=-26, lelbow=100)),
        (58, dict(rarm_x=None, rarm_y=None, rarm_z=None, relbow=None, larm_x=None, larm_y=None, larm_z=None, lelbow=None,
                  chest_x=None, head_x=None))]),
    # 3) 경계 대기 (반복): 천천히 좌우를 살피고 · 가끔 방독면 필터를 툭툭 — 다리는 걷기 그대로(1e9)
    "CARAVAN_WATCH": (160, True, -1, [
        (0, dict(head_y=0, head_x=4, body_y=0)),
        (24, dict(head_y=-42, body_y=-8, head_x=2)), (46, dict(head_y=-40, body_y=-8, head_x=6)),
        (70, dict(head_y=38, body_y=8, head_x=2)), (92, dict(head_y=40, body_y=8, head_x=0)),
        (104, dict(head_y=6, body_y=0, head_x=6, rarm_x=None, relbow=None)),
        (112, dict(rarm_x=-60, rarm_y=-14, rarm_z=-2, relbow=124, head_x=0)),                                  # 오른손을 필터로
        (116, dict(rarm_x=-66, relbow=132)), (119, dict(rarm_x=-60, relbow=124)), (122, dict(rarm_x=-66, relbow=132)),   # 툭 · 툭
        (130, dict(rarm_x=None, rarm_y=None, rarm_z=None, relbow=None, head_x=4)),
        (160, dict(head_y=0, body_y=0, head_x=4))]),
    # 4) 거래: 손님 쪽으로 손바닥을 내밀었다 거둠
    "CARAVAN_OFFER": (30, False, 12, [
        (0, {}),
        (8, dict(rarm_x=-70, rarm_y=-6, rarm_z=-4, relbow=30, chest_x=6, head_x=10)),
        (16, dict(rarm_x=-74, relbow=24)),
        (24, dict(rarm_x=-40, relbow=40, chest_x=2)),
        (30, dict(rarm_x=None, rarm_y=None, rarm_z=None, relbow=None, chest_x=None, head_x=None))]),
    # 5) 경계 (반복, 감염체 가까이): 반쯤 웅크리고 두 팔을 앞으로, 머리를 빠르게 돌림
    "CARAVAN_ALERT": (40, True, -1, [
        (0, dict(root_up=-1.5, rknee=34, lknee=34, rleg_x=-14, lleg_x=-14, body_x=12, chest_x=6,
                 rarm_x=-46, rarm_z=12, relbow=70, larm_x=-40, larm_z=-12, lelbow=76, head_y=-26, head_x=-4)),
        (10, dict(head_y=-30)), (16, dict(head_y=24)), (28, dict(head_y=28)), (34, dict(head_y=-24)),
        (40, dict(head_y=-26))]),
}
# 배낭 연출 구간 (틱): UNPACK 에서 등→앞 돌리기, PACK 에서 앞→등 넘기기
SWING = {"CARAVAN_UNPACK": (16, 28), "CARAVAN_PACK": (24, 36)}
FRONT_DY = 2.0                                   # 가슴 앞으로 돌린 배낭을 2px 아래로
DROP = 4.55                                       # mark 틱에 배낭 바닥이 땅에 닿도록 더 내리는 양 (가슴 지역 px) — probe 로 맞춤
LIFT_END = 22                                    # PACK: 들고 일어서기 끝
GROUND_FWD = 2.25                                 # 땅에 놓인 배낭 앞 거리 px — probe 로 맞춤

# ---------------------------------------------------------------- 키 → 행 (유지 규칙)
def rows(name):
    L, loop, mark, keys = ACTIONS[name]
    cur = [1e9] * CH; out = []
    for t, d in keys:
        for k, v in d.items(): cur[IDX[k]] = 1e9 if v is None else float(v)
        out.append([float(t)] + list(cur))
    return out
def smooth(x): return x * x * (3 - 2 * x)
def base_pose(age=0.0):
    b = [0.0] * CH
    bob = math.sin(age * 0.067) * 2.5
    b[8] = 3 + bob; b[11] = -3 - bob; b[23] = 12; b[24] = 12
    return b
def sample(name, t, base):
    L, loop, mark, _ = ACTIONS[name]; R = rows(name)
    raw = max(0, t); tt = t % L if loop else t; tt = max(0, min(L, tt))
    i = 0
    while i + 1 < len(R) and R[i + 1][0] <= tt: i += 1
    a, b = R[i], R[min(i + 1, len(R) - 1)]
    f = 0 if b[0] == a[0] else smooth((tt - a[0]) / (b[0] - a[0]))
    w = 1.0
    if raw < 4: w = smooth(raw / 4)
    if not loop and L - tt < 4: w = min(w, smooth(max(0, L - tt) / 4))
    out = []
    for k in range(CH):
        bv = base[k]
        va = bv if a[k + 1] >= 1e8 else a[k + 1]; vb = bv if b[k + 1] >= 1e8 else b[k + 1]
        v = va + (vb - va) * f
        out.append(bv + (v - bv) * w)
    return out

# ---------------------------------------------------------------- 배낭 위치 (CaravanPackLayer 와 같은 계산)
CAMP = {"CARAVAN_WATCH", "CARAVAN_OFFER"}          # 캠프를 편 동안 하는 동작 (미리보기: 배낭은 땅에)
def pack_state(name, t):
    """('back', θ도, dy, 앞쪽 비율) 가슴에 붙음 / ('ground',) 땅"""
    if name in CAMP: return ("ground",)
    if name not in SWING: return ("back", 0.0, 0.0, 0.0)
    L, loop, mark, _ = ACTIONS[name]; s0, s1 = SWING[name]
    if name == "CARAVAN_UNPACK":
        if t >= mark: return ("ground",)
        u = smooth(max(0, min(1, (t - s0) / (s1 - s0))))
        low = smooth(max(0, min(1, (t - s1) / (mark - s1))))                # 쪼그려 앉으며 땅까지 내림
        return ("back", 180 * u, FRONT_DY * u + DROP * low, u)
    else:
        if t < mark: return ("ground",)
        u = smooth(max(0, min(1, (t - s0) / (s1 - s0))))
        low = 1 - smooth(max(0, min(1, (t - mark) / (LIFT_END - mark))))     # 들고 일어서며 올림
        return ("back", 180 * (1 - u), FRONT_DY * (1 - u) + DROP * low, 1 - u)

# ---------------------------------------------------------------- 리그 (모델 좌표 px: y 아래 +, 앞 -z, 발바닥 y=24)
def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def RX(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1.0]])
def RY(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1.0]])
def RZ(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1.0]])
def R3(x, y, z): return RZ(z) @ RY(y) @ RX(x)
def about(p, M): return T(*p) @ M @ T(-p[0], -p[1], -p[2])

def frames(b):
    root = T(0, -b[20], -b[21]) @ about((0, 24, 0), RY(b[22]))
    waist = root @ about((0, 12, 0), R3(b[3], b[4], b[5]))
    chest = waist @ about((0, 6, 0), R3(b[27], b[28], b[29]))
    head = chest @ R3(b[0], b[1], b[2])
    ra = chest @ T(-5, 2 - b[30], -b[31]) @ R3(b[6], b[7], b[8]); ral = ra @ T(0, 4, 0) @ RX(-b[23])
    la = chest @ T(5, 2 - b[32], -b[33]) @ R3(b[9], b[10], b[11]); lal = la @ T(0, 4, 0) @ RX(-b[24])
    rl = root @ T(-1.9, 12, 0) @ R3(b[12], b[13], b[14]); rll = rl @ T(0, 6, 0) @ RX(b[25])
    ll = root @ T(1.9, 12, 0) @ R3(b[15], b[16], b[17]); lll = ll @ T(0, 6, 0) @ RX(b[26])
    return dict(root=root, waist=waist, chest=chest, head=head, ra=ra, ral=ral, la=la, lal=lal, rl=rl, rll=rll, ll=ll, lll=lll)

import merchant_design_v2 as D
import pack_model as PM
SKIN = PM.skin; ATLAS = PM.atlas
def faces_of(img, u, v, w, h, d, r0, r1):
    fr = D.face_rects(u, v, w, h, d); out = {}
    for k, (x, y, fw, fh) in fr.items():
        if k in ("top",) and r0 != 0: continue
        if k == "bottom" and r1 != h: continue
        if k in ("top", "bottom"): out[k] = img.crop((x, y, x + fw, y + fh))
        else: out[k] = img.crop((x, y + r0, x + fw, y + r1))
    return out
# (틀, from, to, 부풀림, 면들)
BODY = [
    ("head", (-4, -8, -4), (4, 0, 4), 0, faces_of(SKIN, 0, 0, 8, 8, 8, 0, 8)),
    ("head", (-4, -8, -4), (4, 0, 4), 0.5, faces_of(SKIN, 32, 0, 8, 8, 8, 0, 8)),
    ("chest", (-4, 0, -2), (4, 6, 2), 0, faces_of(SKIN, 16, 16, 8, 12, 4, 0, 6)),
    ("waist", (-4, 6, -2), (4, 12, 2), 0, faces_of(SKIN, 16, 16, 8, 12, 4, 6, 12)),
    ("ra", (-3, -2, -2), (1, 4, 2), 0, faces_of(SKIN, 40, 16, 4, 12, 4, 0, 6)),
    ("ral", (-3, 0, -2), (1, 6, 2), 0, faces_of(SKIN, 40, 16, 4, 12, 4, 6, 12)),
    ("la", (-1, -2, -2), (3, 4, 2), 0, faces_of(SKIN, 32, 48, 4, 12, 4, 0, 6)),
    ("lal", (-1, 0, -2), (3, 6, 2), 0, faces_of(SKIN, 32, 48, 4, 12, 4, 6, 12)),
    ("rl", (-2, 0, -2), (2, 6, 2), 0, faces_of(SKIN, 0, 16, 4, 12, 4, 0, 6)),
    ("rll", (-2, 0, -2), (2, 6, 2), 0, faces_of(SKIN, 0, 16, 4, 12, 4, 6, 12)),
    ("ll", (-2, 0, -2), (2, 6, 2), 0, faces_of(SKIN, 16, 48, 4, 12, 4, 0, 6)),
    ("lll", (-2, 0, -2), (2, 6, 2), 0, faces_of(SKIN, 16, 48, 4, 12, 4, 6, 12)),
]
def pack_boxes(part):
    out = []
    for name, p, bx, by, bz, w, h, d, g, fn in PM.B:
        if p != part: continue
        u, v = PM.uv[name]
        out.append(((bx, by, bz), (bx + w, by + h, bz + d), g, faces_of(ATLAS, u, v, w, h, d, 0, h)))
    return out
PACK_HEAD, PACK_ARM, PACK_BODY, PACK_DANGLE = pack_boxes("head"), pack_boxes("arm"), pack_boxes("body"), pack_boxes("dangle")
PACK_PIVOT = (0, 6, 0)                                                   # 배낭 돌리는 중심 (가슴 지역)
def pack_local(theta, dy, lean=0.0):
    """CaravanPackLayer.swing 과 같은 행렬: 가슴 지역 → 돌린 배낭. lean = 허리+가슴 숙임(도) 만큼 되돌려 배낭을 똑바로 세움, dy 는 세운 틀에서 아래로"""
    return about(PACK_PIVOT, RX(-lean)) @ T(0, dy, 0) @ about(PACK_PIVOT, RY(theta))
def ground_matrix(root):
    """땅에 놓인 배낭 (엔티티 지역): 가슴 앞으로 돌린 모양 그대로, 바닥이 땅(y 24), 앞으로 GROUND_FWD px"""
    return root @ T(0, 24 - 12.5 - FRONT_DY, -GROUND_FWD) @ pack_local(180, FRONT_DY)

def box_faces(M, f0, t0, g, faces):
    (x0, y0, z0), (x1, y1, z1) = [a - g for a in f0], [b + g for b in t0]
    C = {"front": [(x0, y0, z0), (x1, y0, z0), (x0, y1, z0)], "back": [(x1, y0, z1), (x0, y0, z1), (x1, y1, z1)],
         "right": [(x0, y0, z1), (x0, y0, z0), (x0, y1, z1)], "left": [(x1, y0, z0), (x1, y0, z1), (x1, y1, z0)],
         "top": [(x0, y0, z1), (x1, y0, z1), (x0, y0, z0)], "bottom": [(x0, y1, z1), (x1, y1, z1), (x0, y1, z0)]}
    cen = np.array([(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, 1])
    out = []
    for k, tex in faces.items():
        p = [M @ np.array([*c, 1.0]) for c in C[k]]
        p3 = p[1][:3] + p[2][:3] - p[0][:3]
        fc = (p[1][:3] + p[2][:3]) / 2
        out.append((k, tex, p[0][:3], p[1][:3], p[2][:3], p3, fc, (M @ cen)[:3]))
    return out

def render(b, name, t, view_yaw=-35, S=9, W=300, H=330, ground=True):
    F = frames(b); V = RY(view_yaw)
    faces = []
    for part, f0, t0, g, fs in BODY: faces += box_faces(V @ F[part], f0, t0, g, fs)
    for f0, t0, g, fs in PACK_HEAD: faces += box_faces(V @ F["head"], f0, t0, g, fs)
    for f0, t0, g, fs in PACK_ARM: faces += box_faces(V @ F["ra"], f0, t0, g, fs)
    st = pack_state(name, t)
    if st[0] == "back":
        Mb = V @ F["chest"] @ pack_local(st[1], st[2], (b[3] + b[27]) * st[3])
    else:
        Mb = V @ ground_matrix(T(0, 0, 0))
    dang = Mb @ T(0, 10.5, 4.5) @ RX(math.degrees(0.04 * math.sin(t * 0.3)))
    for f0, t0, g, fs in PACK_BODY: faces += box_faces(Mb, f0, t0, g, fs)
    for f0, t0, g, fs in PACK_DANGLE: faces += box_faces(dang, f0, t0, g, fs)
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); dr = ImageDraw.Draw(img)
    ox, oy = W / 2, H - 22 - 24 * S
    if ground:                                                              # 땅 그림자 선
        dr.ellipse((ox - 9 * S, oy + 24 * S - 10, ox + 9 * S, oy + 24 * S + 10), fill=(26, 28, 32, 255))
    vis = []
    for k, tex, a, bb, c, d, fc, cen in faces:
        n = np.cross(bb - a, c - a)
        if np.linalg.norm(n) < 1e-6: continue
        if n @ (fc - cen) < 0: n = -n
        if n[2] >= -1e-4: continue                                          # 카메라는 -z 쪽
        vis.append((fc[2], tex, a, bb, c, d))
    for _, tex, a, bb, c, d in sorted(vis, key=lambda e: -e[0]):
        P = [(ox + q[0] * S, oy + q[1] * S) for q in (a, bb, d, c)]
        xs = [p[0] for p in P]; ys = [p[1] for p in P]
        x0, y0 = int(math.floor(min(xs))), int(math.floor(min(ys))); x1, y1 = int(math.ceil(max(xs))) + 1, int(math.ceil(max(ys))) + 1
        if x1 - x0 < 1 or y1 - y0 < 1: continue
        tw, th = tex.size
        A = np.array([[P[1][0] - P[0][0], P[3][0] - P[0][0]], [P[1][1] - P[0][1], P[3][1] - P[0][1]]])
        if abs(np.linalg.det(A)) < 1e-6: continue
        Ai = np.linalg.inv(A)
        # 화면(x0+X, y0+Y) → (s, r) 비율 → 텍스처 (s*tw, r*th)
        cx, cy = x0 - P[0][0], y0 - P[0][1]
        a_ = Ai[0, 0] * tw; b_ = Ai[0, 1] * tw; c_ = (Ai[0, 0] * cx + Ai[0, 1] * cy) * tw
        d_ = Ai[1, 0] * th; e_ = Ai[1, 1] * th; f_ = (Ai[1, 0] * cx + Ai[1, 1] * cy) * th
        patch = tex.convert("RGBA").transform((x1 - x0, y1 - y0), Image.AFFINE, (a_, b_, c_, d_, e_, f_), resample=Image.NEAREST)
        mask = Image.new("L", (x1 - x0, y1 - y0), 0)
        ImageDraw.Draw(mask).polygon([(p[0] - x0, p[1] - y0) for p in P], fill=255)
        pa = patch.split()[3]
        mask = Image.fromarray(np.minimum(np.array(mask), np.array(pa)))
        img.paste(patch, (x0, y0), mask)
    return img

def pack_center_at(name, t):
    """mark 틱에 가슴 앞 배낭 중심(엔티티 지역 px) — 땅 놓기 위치 맞춤"""
    b = sample(name, t, base_pose())
    F = frames(b); st = pack_state(name, t - 1e-3) if name == "CARAVAN_UNPACK" else pack_state(name, t)
    M = F["chest"] @ pack_local(st[1], st[2], (b[3] + b[27]) * st[3])
    bottom = M @ np.array([0, 12.5, 4.25, 1]); center = M @ np.array([0, 4, 4.25, 1])   # 배낭 바닥(깡통 아래) · 가운데
    return bottom[:3], center[:3]

def fit():
    """손에 든 배낭(UNPACK mark 직전)의 바닥이 땅에 닿게 DROP, 땅 배낭이 그 자리에 오게 GROUND_FWD 를 정함 (PACK mark 도 같은 자리)"""
    global DROP, GROUND_FWD
    DROP = 0.0
    bot, cen = pack_center_at("CARAVAN_UNPACK", ACTIONS["CARAVAN_UNPACK"][2])
    DROP = round(24 - bot[1], 3)
    bot, cen = pack_center_at("CARAVAN_UNPACK", ACTIONS["CARAVAN_UNPACK"][2])
    GROUND_FWD = round(-bot[2] - 4.25, 3)
fit()

def sheet(name, ticks, views=(-35,), label=""):
    cells = []
    for t in ticks:
        b = sample(name, t, base_pose(t))
        for vy in views: cells.append((t, vy, render(b, name, t, view_yaw=vy)))
    cw, chh = cells[0][2].size
    cols = len(ticks)
    s = Image.new("RGB", (cw * cols, (chh + 30) * len(views) + 44), (33, 35, 41)); d = ImageDraw.Draw(s)
    d.text((10, 10), label, font=D.font(20), fill=(240, 220, 160))
    for i, (t, vy, im) in enumerate(cells):
        c = i // len(views); r = i % len(views)
        x, y = c * cw, 44 + r * (chh + 30)
        s.paste(im, (x, y + 24), im)
        st = pack_state(name, t)
        tag = "" if name not in SWING else ("  배낭: 땅" if st[0] == "ground" else ("  배낭: 등" if st[1] < 1 else "  배낭: 돌리는 중" if st[1] < 179 else "  배낭: 앞"))
        d.text((x + 8, y + 2), "%d틱%s" % (t, tag), font=D.font(14), fill=(210, 210, 215))
    return s

# ---------------------------------------------------------------- Java
JDIR = os.path.join(ROOT, "src/main/java/com/example/encroach")
def jf(v): return "1e9F" if v >= 1e8 else (("%.3f" % v).rstrip("0").rstrip(".") + "F")
def write_java():
    names = list(ACTIONS)
    # 1) PmcAction: 끝(WAVE 다음)에 덧붙이거나 바꿈
    p = os.path.join(JDIR, "entity/npc/PmcAction.java"); s = open(p).read()
    import re
    s = re.sub(r"\n    // ---- 캐러밴 상인 \(tools/mobdocs/caravan_merchant/caravan_anim\.py\) ----\n(    CARAVAN_[A-Z_]+\(.*\n)+", "\n", s)
    i = s.index("    WAVE(")
    GM = "    // ---- 갱단 (tools/mobdocs/gangs/gang_anim.py) ----"                     # 12/11: 갱단 동작이 뒤에 있으면 그 앞에 끼움 (번호 유지)
    j = s.index(GM, i) - 1 if GM in s else s.index(";", i)
    head, tail = s[:j], s[j:]
    body = ",\n    // ---- 캐러밴 상인 (tools/mobdocs/caravan_merchant/caravan_anim.py) ----\n" + ",\n".join(
        "    %s(%d, %s, %d)" % (n, ACTIONS[n][0], "true" if ACTIONS[n][1] else "false", ACTIONS[n][2]) for n in names) + "\n"
    head = head.rstrip().rstrip(",")
    s = head + body.rstrip("\n") + ",\n" + tail.lstrip("\n") if tail.lstrip().startswith("// ---- 갱단") else head + body + tail.lstrip()
    s = s.replace("\n;", ";", 1) if "\n;" in s[:s.index("public final int len")] else s
    s = s.replace("    public boolean throwing()", "    public boolean caravan() { return name().startsWith(\"CARAVAN_\"); }\n    public boolean throwing()") if "boolean caravan()" not in s else s
    open(p, "w").write(s)
    # 2) PmcAnimTable: 앞쪽 원래 동작 수 = WAVE 까지
    p = os.path.join(JDIR, "client/npc/PmcAnimTable.java"); s = open(p).read()
    def arr_items(key):
        m = re.search(r"(public static final \w+\[\] %s = \{)([^}]*)(\};)" % key, s); return m
    nbase = None
    for key, vals in (("LEN", [str(ACTIONS[n][0]) for n in names]), ("LOOP", ["true" if ACTIONS[n][1] else "false" for n in names]), ("SNAP", ["false"] * len(names))):
        m = arr_items(key); items = [x.strip() for x in m.group(2).split(",") if x.strip()]
        if nbase is None:
            # 원래 동작 수: PmcAction 의 CARAVAN 앞까지 (NONE..WAVE = 26)
            nbase = 26
        items = items[:nbase] + vals + items[nbase + len(names):]                 # 뒤(갱단)는 그대로
        s = s[:m.start(2)] + ", ".join(items) + s[m.end(2):]
    open(p, "w").write(s)
    p = os.path.join(ROOT, "src/main/resources/assets/encroach/npc/pmc_anim_keys.txt"); s = open(p, encoding="utf-8").read()   # 12/12: 키프레임은 리소스 글 (code too large)
    marker = "        /* ---- 캐러밴 상인 ---- */"
    GK = "        /* ---- 갱단 ---- */"
    if marker in s: s = s[:s.index(marker)] + s[(s.index(GK) if GK in s else s.index("    };", s.index(marker))):]
    rows_java = [marker]
    for n in names:
        rs = ["{" + ", ".join(jf(v) for v in r) + "}" for r in rows(n)]
        rows_java.append("        /* %s */ {%s}," % (n, ", ".join(rs)))
    k = s.index(GK) if GK in s else s.index("    };", s.index("public static final float[][][] KEYS"))
    prev = s[:k].rstrip()
    if not prev.endswith(","): prev += ","
    s = prev + "\n" + "\n".join(rows_java) + "\n" + s[k:]
    open(p, "w", encoding="utf-8").write(s)
    # 3) CaravanAnim.java (배낭 연출 상수 · 계산)
    u0, u1 = SWING["CARAVAN_UNPACK"]; p0, p1 = SWING["CARAVAN_PACK"]
    um = ACTIONS["CARAVAN_UNPACK"][2]; pm = ACTIONS["CARAVAN_PACK"][2]
    java = CARAVAN_ANIM_JAVA % dict(FRONT_DY=jf(FRONT_DY), DROP=jf(DROP), GROUND_FWD=jf(GROUND_FWD), PIVOT_Y=jf(PACK_PIVOT[1]),
                                    U0=u0, U1=u1, UM=um, P0=p0, P1=p1, PM=pm, LIFT=LIFT_END)
    open(os.path.join(JDIR, "client/npc/CaravanAnim.java"), "w").write(java)

CARAVAN_ANIM_JAVA = """package com.example.encroach.client.npc;

import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/**
 * 캐러밴 상인 배낭 연출 — tools/mobdocs/caravan_merchant/caravan_anim.py 가 만듦(미리보기와 같은 계산). 직접 고치지 말 것.
 * 짐 풀기: %%(U0)d~%%(U1)d틱에 배낭을 등에서 가슴 앞으로 돌리고(θ 0→180) %%(U1)d~%%(UM)d틱에 땅까지 내림, %%(UM)d틱(mark)에 땅에 놓음.
 * 짐 싸기: %%(PM)d틱(mark)에 땅의 배낭을 들고 %%(PM)d~%%(LIFT)d틱에 들어 올리며, %%(P0)d~%%(P1)d틱에 등으로 넘김.
 * 앞으로 돌린 동안은 허리+가슴 숙임만큼 되돌려 배낭을 똑바로 세움 — 땅에 놓인 자리(ground)와 손에 든 자리가 mark 틱에 딱 맞음.
 */
public final class CaravanAnim {
    public static final float FRONT_DY = %%(FRONT_DY)s, DROP = %%(DROP)s, GROUND_FWD = %%(GROUND_FWD)s, PIVOT_Y = %%(PIVOT_Y)s;

    static float sm(float x) { x = Math.max(0F, Math.min(1F, x)); return x * x * (3 - 2 * x); }

    /** 배낭이 몸(가슴)에 붙어 있으면 {θ도, dy px, 앞쪽 비율}, 땅에 있으면 null */
    public static float[] onBody(PmcEntity e, float pt) {
        PmcAction a = e.action();
        if (a == PmcAction.CARAVAN_UNPACK) {
            float t = e.actionTime(pt);
            if (t >= %%(UM)d) return null;
            float u = sm((t - %%(U0)d) / %%(U0U1)s), low = sm((t - %%(U1)d) / %%(U1UM)s);
            return new float[]{180F * u, FRONT_DY * u + DROP * low, u};
        }
        if (a == PmcAction.CARAVAN_PACK) {
            float t = e.actionTime(pt);
            if (t < %%(PM)d) return null;
            float u = sm((t - %%(P0)d) / %%(P0P1)s), low = 1F - sm((t - %%(PM)d) / %%(PMLIFT)s);
            return new float[]{180F * (1 - u), FRONT_DY * (1 - u) + DROP * low, 1 - u};
        }
        return e.packedDown() ? null : ZERO;
    }
    private static final float[] ZERO = {0, 0, 0};

    /** 가슴 지역(px) → 돌린 배낭: about(P, RX(-lean)) · T(0,dy,0) · about(P, RY(θ)) */
    public static void apply(PoseStack pose, float theta, float dy, float lean) {
        if (theta == 0 && dy == 0 && lean == 0) return;
        float py = PIVOT_Y / 16F;
        pose.translate(0, py, 0); pose.mulPose(Axis.XP.rotationDegrees(-lean)); pose.translate(0, -py, 0);
        pose.translate(0, dy / 16F, 0);
        pose.translate(0, py, 0); pose.mulPose(Axis.YP.rotationDegrees(theta)); pose.translate(0, -py, 0);
    }

    /** 땅에 놓인 배낭: 사람 모델 공간(발바닥 y 24px)에서 */
    public static void ground(PoseStack pose) {
        pose.translate(0, (24F - 12.5F - FRONT_DY) / 16F, -GROUND_FWD / 16F);
        apply(pose, 180F, FRONT_DY, 0F);
    }

    private CaravanAnim() {}
}
"""
_orig_write = write_java
def write_java():
    global CARAVAN_ANIM_JAVA
    u0, u1 = SWING["CARAVAN_UNPACK"]; p0, p1 = SWING["CARAVAN_PACK"]
    um = ACTIONS["CARAVAN_UNPACK"][2]; pm = ACTIONS["CARAVAN_PACK"][2]
    CARAVAN_ANIM_JAVA = CARAVAN_ANIM_JAVA.replace("%%(U0U1)s", jf(u1 - u0)).replace("%%(U1UM)s", jf(um - u1)).replace("%%(P0P1)s", jf(p1 - p0)).replace("%%(PMLIFT)s", jf(LIFT_END - pm)).replace("%%", "%")
    _orig_write()

if __name__ == "__main__":
    mode = sys.argv[1] if len(sys.argv) > 1 else "preview"
    if mode == "probe":
        print("손에 든 배낭(mark 직전):", pack_center_at("CARAVAN_UNPACK", ACTIONS["CARAVAN_UNPACK"][2]))
        G = ground_matrix(T(0, 0, 0)); print("땅:", (G @ np.array([0, 12.5, 4.25, 1]))[:3], (G @ np.array([0, 4, 4.25, 1]))[:3]); sys.exit()
    out = os.path.join(HERE, "anim"); os.makedirs(out, exist_ok=True)
    if mode == "preview":
        S = [("CARAVAN_UNPACK", [0, 8, 14, 20, 28, 36, 42, 54, 64], (-35, -90), "① 짐 풀기 (64틱 · 42틱에 땅에 놓음) — 위: 앞 3/4 · 아래: 옆"),
             ("CARAVAN_PACK", [0, 10, 14, 22, 30, 36, 41, 50, 58], (-35, -90), "② 짐 싸기 (58틱 · 14틱에 들어 올림)"),
             ("CARAVAN_WATCH", [6, 24, 46, 70, 92, 112, 116, 122, 140], (-35,), "③ 경계 대기 (160틱 반복 · 두리번 · 필터 툭툭)"),
             ("CARAVAN_OFFER", [0, 8, 16, 24, 30], (-35, -90), "④ 거래 (손 내밀기)"),
             ("CARAVAN_ALERT", [6, 10, 16, 28, 34], (-35,), "⑤ 경계 (감염체 가까이 · 반쯤 웅크림)")]
        for i, (n, ticks, views, lab) in enumerate(S):
            sheet(n, ticks, views, lab).save(os.path.join(out, "%d_%s.png" % (i + 1, n.lower())))
        # GIF (짐 풀기 → 경계 → 짐 싸기)
        fr = []
        for n, L in (("CARAVAN_UNPACK", 64), ("CARAVAN_WATCH", 160), ("CARAVAN_PACK", 58)):
            for t in range(0, L + 1, 2):
                im = render(sample(n, t, base_pose(t)), n, t, view_yaw=-35)
                bg = Image.new("RGB", im.size, (33, 35, 41)); bg.paste(im, (0, 0), im); fr.append(bg.convert("P", palette=Image.ADAPTIVE))
        fr[0].save(os.path.join(out, "caravan_anim.gif"), save_all=True, append_images=fr[1:], duration=100, loop=0)
        print("ok")
    if mode == "java":
        write_java(); print("java ok")

"""잠식 근접무기 ② 소방도끼 (encroach_gun:fire_axe) — 모델 + 텍스처를 처음부터 만듦 (원작 복사 없음, 요구 #290).
사용자 결정: 전리품 위주 · 소방도끼는 '새것' (6종 중 이것만, 요구 #291). 실물 비율: 길이 약 92cm(34단위), 머리 한쪽 날 + 반대쪽 피크,
깨끗한 빨간 칠 머리 · 연마한 날 · 니스 칠한 나무 자루 · 검은 고무 손잡이(홈 줄).
좌표: 세로(y) — 자루 끝 아래(y 0) → 머리 위(y 33.9). 날 = −z(앞), 피크 = +z(뒤). +x = 도끼의 왼쪽. 1단위 ≈ 2.7cm."""
import sys, os, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_lib import Tex, Model, flat, wood, endgrain, paint, steel, tape, melee_bones, save_geo
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/axe'; os.makedirs(OUT, exist_ok=True)
T = Tex(1024, 1024, 12); M = Model(T)
RED = (168, 36, 34); HW = (184, 140, 88); HG = (150, 108, 66)
GRIP = (0, 4.5, 0); CAM = (6, 12.5, 12)
# ── 자루 (나무 · 손때 · 위쪽은 빨간 칠이 흘러내린 자국)
def handle(f, u, v, w, h, r):
    if f in ('up', 'down'): endgrain(T, u, v, w, h, r); return
    wood(T, u, v, w, h, r, base=(206, 162, 104), grain=(176, 128, 78), knots=False, dirt=0.0)
    for j in range(h):                                                    # 니스 광택 (가운데 세로 밝은 줄)
        for i in range(w):
            g = max(0.0, 1 - abs(i - w * 0.4) / (w * 0.25)); T.T[v + j, u + i, :3] = T.T[v + j, u + i, :3] * (1 + 0.12 * g)
M.box((-0.55, 7.0, -0.75), (1.1, 26.6, 1.5), handle, 1)                 # 테이프 위 ~ 머리 속
M.box((-0.55, 1.2, -0.75), (1.1, 6.0, 1.5), handle, 2, inflate=-0.003) # 테이프 속
# 자루 끝 손잡이 혹 (부풀어 나온 끝)
def knob(f, u, v, w, h, r):
    if f == 'down': endgrain(T, u, v, w, h, r, light=(170, 128, 82), dark=(110, 76, 44)); return
    wood(T, u, v, w, h, r, base=(196, 152, 96), grain=(166, 120, 74), knots=False)
M.box((-0.7, 0.0, -0.95), (1.4, 1.3, 1.9), knob, 3)
# 검은 고무 손잡이 (새것: 가로 홈 줄 · 아래 · 위 테두리)
def rubber(f, u, v, w, h, r):
    if f in ('up', 'down'): flat(T, u, v, w, h, (34, 34, 36), r, 3); return
    for j in range(h):
        for i in range(w):
            c = 38 + r.uniform(-3, 3) + (14 if (j % 9) < 2 else 0); T.T[v + j, u + i, :3] = (c, c, c + 2); T.T[v + j, u + i, 3] = 255
M.box((-0.55, 1.3, -0.75), (1.1, 5.9, 1.5), rubber, 4, inflate=0.07)
M.box((-0.55, 6.9, -0.75), (1.1, 0.35, 1.5), rubber, 5, inflate=0.11)
M.box((-0.55, 1.3, -0.75), (1.1, 0.35, 1.5), rubber, 6, inflate=0.11)
# ── 머리 (눈 · 칠 벗겨진 빨강)
def head_paint(f, u, v, w, h, r):                                     # 새 칠: 벗겨짐 · 녹 없음, 윗면 · 모서리 쪽 살짝 밝게(광택)
    paint(T, u, v, w, h, r, (184, 30, 30), chip=0, rust=0, scratch=0)
    for j in range(h):
        for i in range(w):
            if i < 2 or j < 2: T.T[v + j, u + i, :3] = __import__('numpy').minimum(255, T.T[v + j, u + i, :3] * 1.18)
M.box((-0.8, 29.4, -1.1), (1.6, 4.2, 2.2), head_paint, 10)
def wedge(f, u, v, w, h, r):
    if f == 'up': endgrain(T, u, v, w, h, r)
    else: wood(T, u, v, w, h, r, base=HW, grain=HG, knots=False)
M.box((-0.5, 33.6, -0.7), (1.0, 0.3, 1.4), wedge, 11)                    # 머리 위로 나온 자루 끝 (쐐기)
# 날 (요구 #292 · #293 더욱 매끄럽게): ① 얇은 조각 40개로 속을 채우고 ② 테두리(아랫선 · 피크 위아래 선)는 선을 따라 기울인 얇은 띠 큐브로 덮어
#   계단이 아예 보이지 않게 — 조각 아래끝은 띠 안쪽(선보다 살짝 위)에서 끝나므로 계단이 띠에 가려짐. 두께도 조각마다 조금씩 얇아짐.
import math
def bevel_steel(f, u, v, w, h, r): steel(T, u, v, w, h, r, base=(168, 172, 176), bright=(200, 204, 208), nicks=0, rust=0.0)
def slice_paint(f, u, v, w, h, r): paint(T, u, v, w, h, r, (184, 30, 30), chip=0, rust=0, scratch=0)
Z0, Z1 = -1.1, -6.3; L = Z0 - Z1
def ybot(t): return 29.6 - 1.85 * t ** 1.6                                # 아랫선 (자루 쪽으로 벌어지는 턱)
def ytop(t): return 33.4 + 0.3 * t
def thick(t): return 1.3 - 0.9 * t
STEEL_FROM = 0.75                                                           # 앞 25% 는 칠 없는 연마면
N = 40
for k in range(N):
    t0, t1 = k / N, (k + 1) / N; tm = (t0 + t1) / 2
    yb = max(ybot(t0), ybot(t1)) + 0.08                                     # 띠 안쪽에서 끝남
    yt = min(ytop(t0), ytop(t1))
    M.box((-thick(tm) / 2, yb, Z0 - L * t1), (thick(tm), yt - yb, L / N), slice_paint if tm < STEEL_FROM else bevel_steel, 100 + k)
# 아랫선 띠: 8토막, 토막마다 선 기울기대로 돌림 (두께는 조각보다 살짝 두껍게 → 조각 옆면 계단을 덮음)
NB = 8
for k in range(NB):
    t0, t1 = k / NB, (k + 1) / NB
    zA, zB = Z0 - L * t0, Z0 - L * t1; yA, yB = ybot(t0), ybot(t1)
    seg = math.hypot(zA - zB, yA - yB); ang = math.degrees(math.atan2(yA - yB, zA - zB))     # 앞(−z)으로 갈수록 내려감 → X+ 회전
    tm = (t0 + t1) / 2; th = thick(t0) + 0.04; hgt = 0.45
    if k == NB - 1: seg -= 0.12
    M.box((-th / 2, yA, zA - seg), (th, hgt, seg), slice_paint if tm < STEEL_FROM else bevel_steel, 200 + k, rot=[ang, 0, 0], pivot=[0, yA, zA])
def edge(f, u, v, w, h, r): steel(T, u, v, w, h, r, base=(206, 210, 214), bright=(236, 238, 240), nicks=0, rust=0.0)
M.box((-0.12, 27.66, -6.62), (0.24, 6.1, 0.36), edge, 60)                  # 날 끝 (새로 간 날)
# 피크: 조각 24개 + 윗선 · 아랫선 띠 (끝으로 좁아지고 얇아지며 살짝 처짐)
def pick_steel(f, u, v, w, h, r): steel(T, u, v, w, h, r, base=(150, 152, 156), bright=(190, 192, 196), nicks=0, rust=0.0)
P0, PL = 1.1, 4.9
def pc(t): return 31.7 - 0.7 * t ** 2
def ph(t): return 1.1 * (1 - t) ** 1.1 + 0.12
def pth(t): return 1.3 - 1.0 * t
NP = 24
for k in range(NP):
    t0, t1 = k / NP, (k + 1) / NP; tm = (t0 + t1) / 2
    top = min(pc(t0) + ph(t0), pc(t1) + ph(t1)) - 0.06; bot = max(pc(t0) - ph(t0), pc(t1) - ph(t1)) + 0.06
    M.box((-pth(tm) / 2, bot, P0 + PL * t0), (pth(tm), max(0.05, top - bot), PL / NP), slice_paint if tm < 0.6 else pick_steel, 300 + k)
NPB = 5
for side in (1, -1):
    for k in range(NPB):
        t0, t1 = k / NPB, (k + 1) / NPB; tm = (t0 + t1) / 2
        zA, zB = P0 + PL * t0, P0 + PL * t1; yA, yB = pc(t0) + side * ph(t0), pc(t1) + side * ph(t1)
        seg = math.hypot(zB - zA, yB - yA); ang = math.degrees(math.atan2(yB - yA, zB - zA))    # +z 끝이 내려가면 X− (X+ 는 −z 끝을 내림)
        th = pth(t0) + 0.04; hgt = 0.3
        oy = yA - (hgt if side > 0 else 0)
        M.box((-th / 2, oy, zA), (th, hgt, seg), slice_paint if tm < 0.6 else pick_steel, 400 + k + (0 if side > 0 else 50), rot=[ang, 0, 0], pivot=[0, yA, zA])
# 머리 고정 핀 (양옆 리벳)
def rivet(f, u, v, w, h, r): flat(T, u, v, w, h, (96, 94, 92), r, 8)
for sx in (-0.84, 0.8): M.box((sx, 31.2, -0.25), (0.04, 0.5, 0.5), rivet, 50)
# 팔 자리 큐브 살색
AU, AV, _, _ = T.slot(2, 2); flat(T, AU, AV, 2, 2, (214, 170, 136), random.Random(1))
T.save(f'{OUT}/fire_axe_uv.png')
save_geo(f'{OUT}/fire_axe_geo.json', 'geometry.fire_axe', T, melee_bones(M.cubes, GRIP, CAM, arm_uv=(AU, AV), tp=(0, 4.8, -2)))
print('cubes', len(M.cubes), 'tex rows', T.used())

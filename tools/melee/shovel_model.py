"""잠식 근접무기 ④ 삽 (encroach_gun:shovel) — 모델 + 텍스처를 처음부터 만듦 (원작 복사 없음).
사용자 결정: (가) 공사용 둥근 삽 · (ㄱ) 오래 쓴 삽 그대로 · 왼쪽 = 사선 내려치기 · 오른쪽 = 날 끝으로 아래 찍기.
실물 비율: 전체 약 123cm(45.4단위) · 날 29 × 23cm · 자루 69cm(Ø 3.4cm) · D자 손잡이 11cm. 1단위 ≈ 2.7cm.
좌표: 세로(y) — D 손잡이 끝(y 0) → 날 끝(y 45.4). 날 넓은 면은 x-y 평면(폭 = x), 떠 담는 오목한 앞면 = −z(앞), 발판 · 골 = +z(뒤).
날은 가운데 판 + 양옆 날개(앞으로 15° 접힘) = 앞면이 오목한 날. 날 끝 둥근 부분은 0.2 높이 조각으로 (윤곽 매끄럽게).
낡음: 날에 녹 · 흙 얼룩(위치 함수 노이즈라 조각 사이 이어짐), 날 끝 닳아 반짝, 자루 손때 · 갈라짐, D 손잡이 검은 칠 벗겨짐."""
import sys, os, math, random
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_lib import Tex, Model, flat, wood, endgrain, melee_bones, save_geo
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/shovel'; os.makedirs(OUT, exist_ok=True)
T = Tex(1024, 512, 12); M = Model(T)
GRIP = (0, 14.0, 0); CAM = (6, 22.0, 12)

# ── 위치 노이즈 (조각이 달라도 무늬가 이어짐)
def _h(ix, iy, s): return ((math.sin(ix * 127.1 + iy * 311.7 + s * 74.7) * 43758.5453) % 1.0)
def vnoise(x, y, s=0):
    ix, iy = math.floor(x), math.floor(y); fx, fy = x - ix, y - iy; fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
    a, b, c, d = _h(ix, iy, s), _h(ix + 1, iy, s), _h(ix, iy + 1, s), _h(ix + 1, iy + 1, s)
    return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy
def fbm(x, y, s=0): return 0.55 * vnoise(x, y, s) + 0.3 * vnoise(x * 2.1, y * 2.1, s + 3) + 0.15 * vnoise(x * 4.3, y * 4.3, s + 7)

# ── 날 모양 (y 34.5 → 45.4): 폭 반 = hw(y)
YB0, YB1, YR = 34.5, 45.4, 40.6            # 날 시작 · 끝 · 둥글어지기 시작
HW = 4.3
def hw(y):
    if y <= YR: return HW - 0.1 * (y - YB0) / (YR - YB0)
    s = (y - YR) / (YB1 - YR); return (HW - 0.1) * math.sqrt(max(0.0, 1 - s ** 1.8))
WING = 15.0; CEN = 1.9                     # 가운데 판 반폭 · 날개 접힘 각
TH = 0.16                                  # 날 두께 (4.3mm)

def blade_col(x, y, face):
    """날 색: 오래 쓴 강철 — 칠 거의 다 벗겨진 회색 쇠 + 녹 얼룩 + 흙(아래쪽) + 날 끝 닳아 반짝."""
    base = np.array([108, 112, 116], float) + 10 * (fbm(x * 1.3, y * 0.7, 1) - 0.5)
    scr = vnoise(x * 6, y * 0.8, 9)                                        # 흙 긁힌 결 (세로 줄)
    base += 8 * (scr - 0.5)
    r = fbm(x * 0.9 + 3, y * 0.9, 2)
    if r > 0.58: k = min(1.0, (r - 0.58) / 0.12); base = base * (1 - 0.75 * k) + np.array([132, 72, 38]) * 0.75 * k
    if face == 'front':                                                    # 앞면 (흙 담는 면): 아래쪽 흙 얼룩
        dmask = fbm(x * 0.7, y * 0.6, 4) * min(1.0, max(0.0, (y - 37.5) / 5))
        if dmask > 0.32: k = min(1.0, (dmask - 0.32) / 0.2); base = base * (1 - 0.6 * k) + np.array([96, 78, 56]) * 0.6 * k
    dist = hw(y) - abs(x) if y > YR - 1.5 else 9
    if y > YR - 1.5 and dist < 0.45: base = base * 0.3 + np.array([200, 204, 208]) * 0.7     # 날 끝 닳아 반짝
    return base
def world_painter(x0, x1, y0, y1, face_kind, xmap=None):
    """옆면이 아닌 큰 면(north/south)은 위치로 칠함. xmap: 텍스처 u → 세계 x 변환 (날개는 접힌 폭)."""
    def P(f, u, v, w, h, r):
        for j in range(h):
            for i in range(w):
                fu = (i + 0.5) / w; fv = (j + 0.5) / h
                if f in ('north', 'south'):
                    x = x0 + (x1 - x0) * (fu if f == 'north' else 1 - fu); y = y1 - (y1 - y0) * fv
                    c = blade_col(x if xmap is None else xmap(x), y, 'front' if f == 'north' else 'back')
                else:
                    y = y1 - (y1 - y0) * fv; c = blade_col(x1, y, 'edge') * 0.85 + 30          # 날 두께 면
                T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    return P

# 날: 가운데 판 + 양옆 날개 (둥근 끝은 조각)
def blade_row(y0, y1, k):
    ym = (y0 + y1) / 2; h = hw(ym)
    c = min(CEN, h)
    M.box((-c, y0, -TH / 2), (2 * c, y1 - y0 + 0.005, TH), world_painter(-c, c, y0, y1, 'c'), 500 + k)
    if h > CEN + 0.02:
        wl = (h - CEN) / math.cos(math.radians(WING))
        for sgn in (1, -1):
            if sgn > 0:
                M.box((CEN, y0, -TH / 2), (wl, y1 - y0 + 0.005, TH), world_painter(CEN, CEN + wl, y0, y1, 'w'), 600 + k,
                      rot=[0, WING, 0], pivot=[CEN, ym, 0])
            else:
                M.box((-CEN - wl, y0, -TH / 2), (wl, y1 - y0 + 0.005, TH), world_painter(-CEN - wl, -CEN, y0, y1, 'w'), 700 + k,
                      rot=[0, -WING, 0], pivot=[-CEN, ym, 0])
blade_row(YB0 + 0.6, YR, 0)
NR = 24
for k in range(NR):
    y0 = YR + (YB1 - YR) * k / NR; y1 = YR + (YB1 - YR) * (k + 1) / NR; blade_row(y0, y1, k + 1)

def steel_dark(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([84, 88, 92]) + r.uniform(-6, 6)
            if r.random() < 0.08: c = c * 0.5 + np.array([130, 72, 38]) * 0.5
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
# 발판 (날 위 테두리를 뒤로 접은 것) · 가운데 골(뒤) · 소켓 · 목
M.box((-HW, YB0, -TH / 2), (2 * HW, 0.6, 0.55), steel_dark, 40)
M.box((-0.32, YB0 + 0.5, TH / 2 - 0.02), (0.64, 5.6, 0.22), steel_dark, 41)
for k, (y0, y1, wx, wz) in enumerate([(33.6, 34.5, 3.0, 0.9), (32.8, 33.6, 2.1, 1.0), (31.4, 32.8, 1.5, 1.15), (29.3, 31.4, 1.42, 1.42)]):
    M.box((-wx / 2, y0, -wz / 2 + 0.1), (wx, y1 - y0, wz), steel_dark, 42 + k)
def rivet(f, u, v, w, h, r): flat(T, u, v, w, h, (150, 150, 146), r, 10)
for sx in (-0.73, 0.71): M.box((sx, 30.2, -0.06), (0.02, 0.32, 0.32), rivet, 48)

# ── 자루 (나무 · 손때 · 갈라짐)
def shaft(f, u, v, w, h, r):
    if f in ('up', 'down'): endgrain(T, u, v, w, h, r); return
    wood(T, u, v, w, h, r, base=(168, 128, 84), grain=(130, 94, 58), knots=True, dirt=0.0)
    PX = T.PX; L = h / PX
    for j in range(h):
        yy = 29.4 - j / PX                                                # 위(v 0) = y 29.4
        g = 0.0
        for c0, c1 in ((14.0, 20.0), (4.0, 7.0)):                       # 손때 (왼손 · 오른손 근처)
            if c0 < yy < c1: g = max(g, math.sin(math.pi * (yy - c0) / (c1 - c0)))
        g = g * 0.35 + 0.08 * fbm(yy * 0.5, r.random(), 5)
        T.T[v + j, u:u + w, :3] *= (1 - g)
    for _ in range(2):                                                   # 갈라진 금
        i0, j0, L2 = r.randrange(w), r.randrange(h - 60), r.randint(30, 60)
        for t in range(L2):
            i = int(i0 + 0.6 * math.sin(t * 0.2)); j = j0 + t
            if 0 <= i < w and j < h: T.T[v + j, u + i, :3] *= 0.55
M.box((-0.62, 3.9, -0.62), (1.24, 25.6, 1.24), shaft, 10)
# ── D 손잡이: 검은 칠 쇠 띠 두 갈래 + 나무 가로대
def dpaint(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([38, 38, 40]) + r.uniform(-4, 4)
            if fbm(i * 0.21 + u * 0.01, j * 0.21 + v * 0.01, 6) > 0.6: c = np.array([118, 104, 92]) + r.uniform(-8, 8)   # 칠 벗겨짐 → 녹슨 쇠
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
DY0, DY1, DX = 0.3, 3.9, 2.1
for sgn in (1, -1):
    ax, ay, bx, by = sgn * DX, DY0 + 0.4, sgn * 0.45, DY1
    L = math.hypot(bx - ax, by - ay); ang = math.degrees(math.atan2(bx - ax, by - ay))      # +y 에서 x 쪽으로 기울어진 각
    M.box((ax - 0.2, ay, -0.32), (0.4, L, 0.64), dpaint, 20 + (sgn > 0), rot=[0, 0, ang], pivot=[ax, ay, 0])
M.box((-DX - 0.25, 0.0, -0.32), (0.5, 1.05, 0.64), dpaint, 22); M.box((DX - 0.25, 0.0, -0.32), (0.5, 1.05, 0.64), dpaint, 23)
M.box((-0.6, DY1 - 0.4, -0.66), (1.2, 0.7, 1.32), dpaint, 24)                                 # 자루 물림 쇠
def crossbar(f, u, v, w, h, r):
    if f in ('east', 'west'): endgrain(T, u, v, w, h, r); return
    wood(T, u, v, w, h, r, base=(150, 112, 74), grain=(112, 80, 50), along='u', knots=False)
    for j in range(h): T.T[v + j, u:u + w, :3] *= 0.82                    # 손때로 어두움
M.box((-DX + 0.2, 0.15, -0.42), (2 * DX - 0.4, 0.75, 0.84), crossbar, 25)

AU, AV, _, _ = T.slot(2, 2); flat(T, AU, AV, 2, 2, (214, 170, 136), random.Random(1))
T.save(f'{OUT}/shovel_uv.png')
save_geo(f'{OUT}/shovel_geo.json', 'geometry.shovel', T, melee_bones(M.cubes, GRIP, CAM, arm_uv=(AU, AV), tp=(0, 14.3, -2)))
print('cubes', len(M.cubes), 'tex rows', T.used())

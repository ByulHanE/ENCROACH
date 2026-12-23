"""잠식 근접무기 ③ 카타나 (encroach_gun:katana) — 모델 + 텍스처를 처음부터 만듦 (원작 복사 없음).
사용자 결정: 실제 카타나(진검) · 그림보다 실물스럽게 · 날이 매우 매끄럽게. 오른쪽 클릭 = 정면 크게 내려베기. 전리품은 나중에.
실물 비율: 전체 약 100cm(37단위) · 날 72cm · 휨 1.7cm · 손잡이 25cm · 코등이 지름 7.8cm. 1단위 ≈ 2.7cm.
좌표: 세로(y) — 손잡이 끝(y 0) → 칼끝(y ≈ 37.4). 날(칼날 쪽) = −z(앞), 칼등 = +z. +x = 칼의 왼쪽 면.
매끄러운 날: 0.3 높이 조각 90개 — 휨 때문에 조각마다 z 가 조금씩(최대 0.05 = 0.6픽셀) 밀려 계단이 화면에 안 보임.
  조각 옆면은 조각 위치(t)와 폭 방향 위치로만 칠해(무작위 무늬 없음) 조각 사이 줄무늬가 생기지 않음. 칼끝은 0.06 높이로 더 잘게."""
import sys, os, math, random
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_lib import Tex, Model, flat, melee_bones, save_geo
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/katana'; os.makedirs(OUT, exist_ok=True)
T = Tex(1024, 256, 12); M = Model(T)
GRIP = (0, 5.0, 0); CAM = (6, 13.0, 12)

# ── 날 모양
Y0, BL = 10.5, 26.9                    # 칼 밑(하바키 위) ~ 칼끝
KISS = 1.35                            # 칼끝(요코테 위) 길이
K = 2.1                                # 휨: 등선이 y 위로 갈수록 +z 로 (칼끝에서 2.1 = 5.7cm, 현 대비 휨 약 0.55)
def zc(t): return K * t * t            # 등선 이동
def width(t): return 1.18 - 0.30 * t   # 3.2cm → 2.4cm
ZS0 = 0.42                             # 칼등 z (t=0)
def spine(t): return ZS0 + zc(t)
def edge(t):
    y = t * BL; yk = BL - KISS
    base = spine(t) - width(t)
    if y <= yk: return base
    s = (y - yk) / KISS                # 칼끝: 날선이 둥글게 올라가 칼등 끝과 만남
    return base + (spine(1.0) - 0.02 - (spine(1.0) - width(1.0))) * (1 - math.sqrt(max(0.0, 1 - s * s)))
SHINO = 0.34                           # 칼등에서 시노기(능선)까지 폭 비율
TH_M, TH_E = 0.27, 0.11                # 두께: 칼등~능선 0.27(0.73cm), 날 쪽 0.11
EDGE_BAND = 0.42                       # 날 쪽 얇은 띠 폭(연마 경사면 · 하몬)

def hamon(t):                          # 하몬 높이(날선에서 위로, 폭 대비) — 완만한 물결 (노타레)
    return 0.34 + 0.07 * math.sin(t * 24) + 0.025 * math.sin(t * 47 + 1.3)

def blade_paint(t, z0, z1, part):
    """옆면(east/west) = z 방향 폭 × 높이. u 가 z 를 따라 감 (west 는 +z → −z 방향, east 는 −z → +z). 무작위 없음 → 조각 사이 줄 없음."""
    def P(f, u, v, w, h, r):
        for j in range(h):
            for i in range(w):
                if f in ('east', 'west'):
                    fr = (i + 0.5) / w; z = (z0 + (z1 - z0) * fr) if f == 'east' else (z1 - (z1 - z0) * fr)
                    e, s = edge(t), spine(t); q = (z - e) / max(1e-6, s - e)      # 0 = 날선, 1 = 칼등
                    # 매끄럽게: 모든 경계를 부드러운 섞임으로 (조각마다 픽셀이 달라도 줄이 안 생김)
                    def sm(x, a0, a1): x = min(1.0, max(0.0, (x - a0) / (a1 - a0))); return x * x * (3 - 2 * x)
                    JI, HA, SJ, RIDGE, EDGE = (np.array(v_, float) for v_ in ((160, 168, 180), (232, 234, 237), (200, 206, 213), (224, 228, 233), (246, 247, 249)))
                    hz = hamon(t) * (s - e)                                         # 하몬 높이 (날선에서)
                    zz = z - e
                    c = JI + (SJ - JI) * sm(q, 1 - SHINO - 0.04, 1 - SHINO + 0.08)  # 바탕(지) → 칼등 쪽 면(시노기지)
                    c = c + (RIDGE - c) * max(0.0, 1 - abs(q - (1 - SHINO)) / 0.07) * 0.8   # 능선 빛
                    c = c + (HA - c) * (1 - sm(zz, hz - 0.08, hz + 0.14))            # 하몬 (흰 물결, 흐린 경계)
                    c = c + (EDGE - c) * (1 - sm(zz, 0.0, 0.06))                     # 날선 빛
                    c = c * (0.97 + 0.03 * q)
                    c = c + 3 * math.sin(t * 9 + j * 0.05)                              # 아주 약한 결
                elif f in ('north',):  c = np.array([232, 234, 236])                    # 날선 쪽 (−z)
                elif f == 'south': c = np.array([150, 156, 164])                       # 칼등 (+z) 어둡게
                else: c = np.array([180, 186, 192])
                T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    return P

def slice_at(t0, t1, k):
    tm = (t0 + t1) / 2; y0, y1 = Y0 + BL * t0, Y0 + BL * t1
    e, s = edge(tm), spine(tm); wdt = s - e
    if wdt < 0.03: return
    eb = min(EDGE_BAND, wdt * 0.55)
    zm = e + eb                                                             # 날 띠 / 몸 경계
    th_m = TH_M * (1 - 0.45 * tm) if (Y0 + BL * tm) < Y0 + BL - KISS else TH_M * 0.55 * max(0.35, wdt / width(1.0))
    th_e = max(0.06, TH_E * (1 - 0.3 * tm))
    e0, s0 = edge(t0), spine(t0); w0 = s0 - e0; zm0 = e0 + min(EDGE_BAND, w0 * 0.55)
    ang = math.degrees(math.atan2(spine(t1) - spine(t0), y1 - y0))         # 휨 따라 조각을 기울임 → 위아래 조각이 이어져 계단 없음
    rot = [-ang, 0, 0] if ang > 0.05 else None; pv = [0, y0, s0]
    M.box((-th_m / 2, y0, zm0), (th_m, y1 - y0 + 0.01, s0 - zm0), blade_paint(tm, zm0, s0, 'body'), 1000 + k, rot=rot, pivot=pv)
    M.box((-th_e / 2, y0, e0), (th_e, y1 - y0 + 0.01, zm0 - e0 + 0.004), blade_paint(tm, e0, zm0, 'edge'), 3000 + k, rot=rot, pivot=pv)

N = 85; yk = (BL - KISS) / BL
for k in range(N): slice_at(yk * k / N, yk * (k + 1) / N, k)
NK = 22
for k in range(NK): slice_at(yk + (1 - yk) * k / NK, yk + (1 - yk) * (k + 1) / NK, N + k)

# ── 하바키 (황동 칼 밑 쇠)
def brass(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([196, 156, 78]) + 18 * math.sin(i * 0.5 + j * 0.2) + r.uniform(-4, 4)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
M.box((-0.21, 9.62, edge(0) - 0.08), (0.42, 0.9, width(0) + 0.16), brass, 50)
# ── 코등이 (철 · 타원판, 22.5° 씩 돌린 판 4장 = 팔각 → 둥글게 보임) + 세파(얇은 동 와셔) 위아래
def iron(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([54, 50, 46]) + r.uniform(-5, 5) + 5 * math.sin(i * 0.9) * math.sin(j * 0.7)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    if f == 'up' or f == 'down':                                        # 귀(테두리) 살짝 밝게
        for j in range(h):
            for i in range(w):
                if i < 2 or j < 2 or i >= w - 2 or j >= h - 2: T.T[v + j, u + i, :3] += 22
TZ, TX_, TT = 2.9, 2.6, 0.22                                           # 지름 (z) 7.8cm · (x) 7.0cm · 두께 0.6cm
ZT = spine(0) - width(0) / 2 - 0.05                                    # 코등이 가운데 z (날 가운데쯤)
RT = 1.36; NT = 11                                                       # 코등이: z 방향 띠 11줄로 둥근 판 (위에서 보면 둥근 계단)
for k in range(NT):
    za, zb = -RT + 2 * RT * k / NT, -RT + 2 * RT * (k + 1) / NT; zz = max(abs(za), abs(zb)) if za * zb > 0 else 0
    hx = math.sqrt(max(0.0, RT * RT - (min(abs(za), abs(zb)) if za * zb > 0 else 0) ** 2)) * 0.94
    M.box((-hx, 9.32, ZT + za), (2 * hx, TT, zb - za + 0.002), iron, 60 + k)
for yy in (9.24, 9.54):
    def seppa(f, u, v, w, h, r): flat(T, u, v, w, h, (178, 120, 70), r, 6)
    M.box((-0.52, yy, ZT - 0.7), (1.04, 0.08, 1.4), seppa, 70 + int(yy * 10))

# ── 손잡이: 흰 상어가죽(사메) 바탕 + 검은 비단 끈 마름모 감기 (히네리마키) · 메누키 · 메쿠기
TL0, TL1 = 0.32, 8.95; TW, TD = 0.96, 1.22                              # 타원 단면 2.6 × 3.3cm
ZH = ZT
def tsuka(f, u, v, w, h, r):
    """옆면: 끈이 교차하며 감긴 마름모 — 마름모 창(흰 사메)이 한 줄로 보임. 앞뒤(날 · 칼등)면은 끈 교차 매듭."""
    PX = T.PX; pitch = 0.82 * PX; L = TL1 - TL0
    for j in range(h):
        for i in range(w):
            yy = (h - 1 - j) / PX; xx = (i + 0.5) / w                      # 0~1 폭
            ph = (yy % 0.82) / 0.82; dx = abs(xx - 0.5) * 2
            if f in ('east', 'west'):
                win = dx < 0.62 * (1 - abs(ph * 2 - 1) * 1.0) and abs(ph - 0.5) < 0.42
                if win:                                                     # 사메: 흰 바탕 + 작은 알갱이
                    c = np.array([226, 222, 206]) + r.uniform(-10, 6)
                    if r.random() < 0.18: c = c + 16
                else:                                                       # 끈: 비스듬한 결 + 가장자리 어둡게 + 해진 곳 약간
                    band = math.sin((xx * 3 + yy * 4.2) * 6.0) * 6
                    edgeF = max(0, 1 - min(abs(dx - 0.62 * (1 - abs(ph * 2 - 1))), 0.25) / 0.25) * 14
                    c = np.array([34, 32, 34]) + band - edgeF * 0.6 + r.uniform(-3, 3)
                    if r.random() < 0.006: c = c + 30                       # 실 보풀
            else:                                                           # 날 · 칼등 쪽: 끈이 꼬여 교차 (매듭)
                k2 = math.sin((yy * 7.6 + xx * 2.0)) * 8
                c = np.array([36, 34, 36]) + k2 + r.uniform(-3, 3)
                if abs(ph - 0.5) < 0.06: c = c - 10
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
M.box((-TW / 2, TL0, ZH - TD / 2), (TW, TL1 - TL0, TD), tsuka, 80)
def dark_metal(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([44, 40, 36]) + r.uniform(-4, 4) + (10 if (i + j) % 7 == 0 else 0)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
M.box((-TW / 2, 0.0, ZH - TD / 2), (TW, 0.34, TD), dark_metal, 81, inflate=0.04)          # 카시라 (손잡이 끝 쇠)
M.box((-TW / 2, 8.93, ZH - TD / 2), (TW, 0.33, TD), dark_metal, 82, inflate=0.05)         # 후치 (손잡이 앞 쇠)
def menuki(f, u, v, w, h, r): flat(T, u, v, w, h, (128, 104, 56), r, 10)
M.box((TW / 2 - 0.02, 5.7, ZH - 0.2), (0.07, 0.8, 0.4), menuki, 83)                     # 메누키 (끈 밑 장식, 양쪽 엇갈림)
M.box((-TW / 2 - 0.05, 3.3, ZH - 0.2), (0.07, 0.8, 0.4), menuki, 84)
def peg(f, u, v, w, h, r): flat(T, u, v, w, h, (120, 98, 64), r, 6)
M.box((-TW / 2 - 0.03, 7.75, ZH - 0.12), (TW + 0.06, 0.24, 0.24), peg, 85)              # 메쿠기 (대나무 못)

AU, AV, _, _ = T.slot(2, 2); flat(T, AU, AV, 2, 2, (214, 170, 136), random.Random(1))
T.save(f'{OUT}/katana_uv.png')
save_geo(f'{OUT}/katana_geo.json', 'geometry.katana', T, melee_bones(M.cubes, GRIP, CAM, arm_uv=(AU, AV), tp=(0, 5.3, -2)))
print('cubes', len(M.cubes), 'tex rows', T.used(), 'tip y', Y0 + BL, 'tip z', spine(1))

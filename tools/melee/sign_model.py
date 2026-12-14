"""잠식 근접무기 ⑤ 도로 표지판 (encroach_gun:road_sign) — 모델 + 텍스처를 처음부터 만듦 (원작 복사 없음).
사용자 결정: (나) 동그라미 진입 금지(빨강 원 · 흰 가로줄, 글자 없음) · (ㄱ) 뽑아서 바로 쓴 표지판 · 왼쪽 = 가로 크게 휩쓸기 · 오른쪽 = 판 면으로 정면 내려찍기.
실물 비율: 판 지름 60cm(22단위) · 알루미늄 판 + 뒤 테두리 · 아연 도금 쇠기둥 Ø 4.9cm(1.8) · 기둥 약 137cm. 1단위 ≈ 2.7cm.
좌표: 세로(y) — 기둥 아래 끝(y 0, 뜯겨 휨) → 기둥 위 끝(y 50.6). 판 가운데 y 40, 판 앞면(표지) = −z, 기둥은 판 뒤(+z).
판은 가로 띠 0.4 높이 55줄(둥근 윤곽), 앞면 무늬 · 낡음은 위치 함수로 칠해 띠 사이에서 끊기지 않음.
낡음: 칠 벗겨져 알루미늄이 보이는 곳 · 긁힘 · 총알 구멍 2 · 눌린 자국(어두운 얼룩) · 흙 줄 · 반사 필름 가장자리 들뜸, 기둥 녹 · 아래 끝 뜯겨 휨 · 검은 테이프 손잡이."""
import sys, os, math, random
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_lib import Tex, Model, flat, endgrain, melee_bones, save_geo
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/road_sign'; os.makedirs(OUT, exist_ok=True)
T = Tex(1024, 1024, 12); M = Model(T)
GRIP = (0, 8.0, 0); CAM = (6, 16.0, 12)

def _h(ix, iy, s): return ((math.sin(ix * 127.1 + iy * 311.7 + s * 74.7) * 43758.5453) % 1.0)
def vnoise(x, y, s=0):
    ix, iy = math.floor(x), math.floor(y); fx, fy = x - ix, y - iy; fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
    a, b, c, d = _h(ix, iy, s), _h(ix + 1, iy, s), _h(ix, iy + 1, s), _h(ix + 1, iy + 1, s)
    return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy
def fbm(x, y, s=0): return 0.55 * vnoise(x, y, s) + 0.3 * vnoise(x * 2.1, y * 2.1, s + 3) + 0.15 * vnoise(x * 4.3, y * 4.3, s + 7)

YC, R, TH = 40.0, 11.0, 0.14            # 판 가운데 · 반지름 · 두께 (알루미늄 2mm 보다 두껍게 — 마크 픽셀)
ZF = -1.05                               # 판 앞면 z (기둥 앞)
HOLES = [(-5.2, 43.6, 0.32), (3.9, 35.8, 0.26)]          # 총알 구멍 (x, y, 반지름)
DENTS = [(4.5, 45.0, 2.2), (-6.5, 36.0, 1.6)]            # 눌린 자국
def front_col(x, y):
    """판 앞면: 빨강 반사 필름 + 흰 가로줄. 낡음을 위치로."""
    rr = math.hypot(x, y - YC) / R
    bar = abs(y - YC) < 0.16 * R and abs(x) < 0.66 * R
    c = np.array([238, 238, 232], float) if bar else np.array([192, 30, 36], float)
    c *= 0.94 + 0.08 * fbm(x * 0.6, y * 0.6, 1)                                   # 바랜 얼룩
    if rr > 0.965: c = c * 0.75 + np.array([150, 150, 146]) * 0.25                 # 가장자리 필름 들뜸
    chip = fbm(x * 0.45 + 7, y * 0.45, 2) + 0.25 * max(0.0, rr - 0.7)             # 칠 벗겨짐 → 알루미늄
    if chip > 0.71: c = np.array([158, 160, 158]) + 12 * (vnoise(x * 5, y * 5, 3) - 0.5)
    sc = abs(math.sin(x * 0.9 + y * 2.3 + 3 * vnoise(x * 0.3, y * 0.3, 4)))       # 긁힘 (비스듬한 가는 줄)
    if sc < 0.03 and vnoise(x * 0.7, y * 0.7, 5) > 0.55: c = c * 0.4 + np.array([190, 192, 190]) * 0.6
    for dx, dy, dr in DENTS:                                                       # 눌린 자국 (그늘)
        q = math.hypot(x - dx, y - dy) / dr
        if q < 1: c = c * (1 - 0.22 * (1 - q) ** 1.5)
    if y < YC - 3: c = c * (1 - 0.15 * fbm(x * 2.5, y * 0.3, 6) * min(1, (YC - 3 - y) / 6))   # 아래쪽 흙 줄 (흘러내림)
    for hx, hy, hr in HOLES:
        q = math.hypot(x - hx, y - hy)
        if q < hr: c = np.array([22, 20, 20])
        elif q < hr + 0.22: c = np.array([196, 198, 196])                          # 구멍 둘레 찢긴 알루미늄 (밝음)
    return c
def back_col(x, y):
    c = np.array([150, 152, 150], float) + 14 * (fbm(x * 0.5, y * 0.5, 8) - 0.5)
    if math.hypot(x, y - YC) / R > 0.93: c = c * 0.86                              # 뒤 테두리
    for hx, hy, hr in HOLES:
        q = math.hypot(x - hx, y - hy)
        if q < hr * 0.9: c = np.array([22, 20, 20])
        elif q < hr + 0.35: c = np.array([176, 178, 176])                          # 뒤로 터진 구멍
    for dx, dy, dr in DENTS:
        q = math.hypot(x - dx, y - dy) / dr
        if q < 1: c = c * (1 + 0.1 * (1 - q))                                      # 뒤로 볼록
    c = c * (1 - 0.18 * max(0.0, fbm(x * 0.8 + 3, y * 0.4, 9) - 0.55) * 3)
    return c
def plate_painter(x0, x1, y0, y1):
    def P(f, u, v, w, h, r):
        for j in range(h):
            for i in range(w):
                fu = (i + 0.5) / w; fv = (j + 0.5) / h; y = y1 - (y1 - y0) * fv
                if f == 'north': c = front_col(x0 + (x1 - x0) * fu, y)
                elif f == 'south': c = back_col(x1 - (x1 - x0) * fu, y)
                else: c = np.array([170, 172, 170]) if (i + j) % 5 else np.array([140, 142, 140])   # 판 두께 면 (알루미늄)
                T.T[v + j, u + i, :3] = np.clip(c, 0, 255); T.T[v + j, u + i, 3] = 255
    return P
NROW = 55
for k in range(NROW):
    y0 = YC - R + 2 * R * k / NROW; y1 = YC - R + 2 * R * (k + 1) / NROW
    yy = min(abs(y0 - YC), abs(y1 - YC)) if (y0 - YC) * (y1 - YC) > 0 else 0.0
    hw = math.sqrt(max(0.0, R * R - yy * yy))
    if hw < 0.15: continue
    M.box((-hw, y0, ZF), (2 * hw, y1 - y0 + 0.003, TH), plate_painter(-hw, hw, y0, y1), 100 + k)
# 뒤 보강 테 (판 뒤 가장자리 고리 — 위아래 · 좌우 4 조각) + 가로 보강 채널 2
def alu_dark(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([128, 130, 128]) + r.uniform(-6, 6) + (8 if (i * 3 + j) % 11 == 0 else 0)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
for yy in (YC - 4.6, YC + 4.6):
    hw = math.sqrt(R * R - 4.6 ** 2) - 0.6
    M.box((-hw, yy - 0.5, ZF + TH), (2 * hw, 1.0, 0.32), alu_dark, 60 + int(yy))

# ── 기둥 (아연 도금 쇠 · 얼룩 · 긁힘 · 아래쪽 녹)
PW = 1.8; ZP = ZF + TH + 0.32 + PW / 2 - 0.05           # 기둥 가운데 z (판 뒤 채널에 붙음)
def pole(f, u, v, w, h, r):
    if f in ('up', 'down'):
        for j in range(h):
            for i in range(w):
                q = max(abs(i - w / 2 + 0.5), abs(j - h / 2 + 0.5)) / (w / 2)
                c = np.array([70, 68, 66]) if q < 0.72 else np.array([150, 150, 146])   # 속이 빈 관
                T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
        return
    PX = T.PX
    for j in range(h):
        yy = 50.6 - j / PX
        for i in range(w):
            c = np.array([162, 166, 166], float) + 16 * (vnoise(i * 0.35, j * 0.35, 11 + 'nsew'.index(f[0])) - 0.5)   # 도금 얼룩(스팽글)
            rust = fbm(i * 0.12 + 'nsew'.index(f[0]) * 5, yy * 0.5, 12) * min(1.0, max(0.0, (16 - yy) / 12) + 0.25)
            if rust > 0.55: k = min(1, (rust - 0.55) / 0.12); c = c * (1 - 0.7 * k) + np.array([136, 76, 40]) * 0.7 * k
            if abs(math.sin(yy * 1.7 + i * 0.4)) < 0.025 and vnoise(yy, i * 0.2, 13) > 0.6: c = c * 0.6 + 80
            T.T[v + j, u + i, :3] = np.clip(c, 0, 255); T.T[v + j, u + i, 3] = 255
M.box((-PW / 2, 0.0, ZP - PW / 2), (PW, 50.6, PW), pole, 10)
def cap(f, u, v, w, h, r): flat(T, u, v, w, h, (60, 62, 64), r, 6)
M.box((-PW / 2, 50.6, ZP - PW / 2), (PW, 0.25, PW), cap, 11, inflate=0.06)          # 위 마개
# 아래 끝: 땅에서 뜯겨 휘어진 조각 (비스듬히) + 찢긴 가장자리
M.box((-PW / 2, -2.2, ZP - PW / 2), (PW, 2.3, PW), pole, 12, rot=[14, 0, 6], pivot=[0, 0.05, ZP])
def tear(f, u, v, w, h, r): flat(T, u, v, w, h, (110, 70, 40), r, 18)
M.box((-PW / 2 - 0.05, -2.45, ZP - PW / 2 - 0.05), (PW + 0.1, 0.35, PW + 0.1), tear, 13, rot=[14, 0, 6], pivot=[0, 0.05, ZP])
# 테이프 손잡이 (검은 전기 테이프, 비스듬히 감긴 줄 · 들뜬 끝)
def tape(f, u, v, w, h, r):
    if f in ('up', 'down'): flat(T, u, v, w, h, (30, 30, 32), r, 4); return
    for j in range(h):
        for i in range(w):
            band = ((j + i * 0.6) % 14) < 1.2
            c = np.array([30, 30, 33]) + r.uniform(-3, 3) + (22 if band else 0)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
M.box((-PW / 2, 0.3, ZP - PW / 2), (PW, 9.0, PW), tape, 14, inflate=0.08)
M.box((PW / 2 + 0.02, 9.0, ZP - 0.3), (0.12, 0.9, 0.6), tape, 15, rot=[0, 0, -20], pivot=[PW / 2, 9.2, ZP])   # 들뜬 테이프 끝
# U 자 고정 쇠 2 (판 뒤 채널 · 기둥을 감싸고 볼트 두 개)
def clamp(f, u, v, w, h, r):
    for j in range(h):
        for i in range(w):
            c = np.array([118, 120, 122]) + r.uniform(-8, 8)
            if r.random() < 0.06: c = np.array([130, 78, 44])
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
for yy in (YC - 4.6, YC + 4.6):
    M.box((-PW / 2 - 0.25, yy - 0.45, ZP - PW / 2 - 0.1), (PW + 0.5, 0.9, PW + 0.35), clamp, 20 + int(yy))
    for sx in (-1.6, 1.6):
        M.box((sx - 0.22, yy - 0.22, ZF + TH + 0.3), (0.44, 0.44, 0.5), clamp, 30 + int(yy) + int(sx * 10))   # 볼트 · 너트

AU, AV, _, _ = T.slot(2, 2); flat(T, AU, AV, 2, 2, (214, 170, 136), random.Random(1))
T.save(f'{OUT}/road_sign_uv.png')
save_geo(f'{OUT}/road_sign_geo.json', 'geometry.road_sign', T, melee_bones(M.cubes, GRIP, CAM, arm_uv=(AU, AV), tp=(0, 8.3, -2)))
print('cubes', len(M.cubes), 'tex rows', T.used())

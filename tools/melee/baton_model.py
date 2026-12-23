"""잠식 근접무기 ⑥ 곤봉 4종 — 모델 + 텍스처를 처음부터 만듦 (원작 복사 없음). 사용자 결정: 종류 4가지 전부 · (ㄱ) 오래 쓴 그대로 ·
왼쪽 = 빠른 내려치기 연타 · 오른쪽 = 끝으로 찌르고 밀쳐내기. 한 손 무기 (오른손만).
  python3 baton_model.py <kind> [out]   kind = wood_club | pipe_club | riot_baton | expandable_baton
좌표: 세로(y) — 손잡이 끝(y 0) → 곤봉 끝(y ≈ 21). 오른손 y ≈ 2.6. 단면은 원에 내접한 네모 4개(rbox)로 둥글게, 길이 방향은 얇은 조각(0.4)을 쌓아 굵기 변화가 매끄럽게 (사용자: 곤봉 매끄럽게).
낡음(공통): 찍힌 자국 · 끝쪽 마른 피 얼룩 · 손잡이 손때 — 위치 노이즈로 칠해 조각 사이 이어짐.
삼단봉은 마디 두 개를 따로 뼈(seg2 · seg3)로 두어 꺼내기 때 '철컥' 펼치는 동작을 줄 수 있음 (기본 자세 = 펼친 상태)."""
import sys, os, math, random
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_lib import Tex, Model, flat, wood, endgrain, melee_bones, save_geo, bone
KIND = sys.argv[1] if len(sys.argv) > 1 else 'wood_club'
OUT = sys.argv[2] if len(sys.argv) > 2 else f'/tmp/{KIND}'; os.makedirs(OUT, exist_ok=True)
T = Tex(1024, 256, 12); M = Model(T)
GRIP = (0, 2.6, 0); CAM = (6, 10.6, 12)

def _h(ix, iy, s): return ((math.sin(ix * 127.1 + iy * 311.7 + s * 74.7) * 43758.5453) % 1.0)
def vnoise(x, y, s=0):
    ix, iy = math.floor(x), math.floor(y); fx, fy = x - ix, y - iy; fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
    a, b, c, d = _h(ix, iy, s), _h(ix + 1, iy, s), _h(ix, iy + 1, s), _h(ix + 1, iy + 1, s)
    return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy
def fbm(x, y, s=0): return 0.55 * vnoise(x, y, s) + 0.3 * vnoise(x * 2.1, y * 2.1, s + 3) + 0.15 * vnoise(x * 4.3, y * 4.3, s + 7)
RND = ((0.95, 0.31), (0.31, 0.95), (0.81, 0.59), (0.59, 0.81))      # 원에 내접한 네모 4개 (반폭 x, z) → 합치면 16각에 가까운 둥근 단면
def rbox(y0, h, r, painter, seed, inflate=0.0, zc=0.0):
    """둥근 막대 조각: 원(반지름 r)에 내접한 네모 4개를 겹침 — 위 · 옆에서 보면 모서리가 깎여 둥글게 보임."""
    for q, (hx, hz) in enumerate(RND):
        M.box((-hx * r, y0, zc - hz * r), (2 * hx * r, h, 2 * hz * r), painter, seed * 7 + q, inflate=inflate)
FACE_OFF = {'north': 0.0, 'east': 7.3, 'south': 14.1, 'west': 21.7}       # 면마다 노이즈 자리를 다르게 (같은 무늬 복사 방지)

def wear(c, f, u_, yy, blood_from, grime=(0.4, 5.6), dent=True, s=0):
    """공통 낡음: 손때(손잡이) · 찍힌 자국 · 끝쪽 마른 피."""
    o = FACE_OFF.get(f, 3.3)
    if grime[0] < yy < grime[1]: c = c * (0.86 + 0.08 * vnoise(u_ * 2 + o, yy * 2, s + 1))
    if dent and yy > blood_from - 6:
        q = vnoise(u_ * 3.1 + o, yy * 1.7, s + 2)
        if q > 0.88: c = c * (1 - 0.22 * min(1.0, (q - 0.88) / 0.05))
    b = fbm(u_ * 1.4 + o, yy * 0.8, s + 3) * min(1.0, max(0.0, (yy - blood_from) / 3.0))
    if b > 0.5: k = min(1.0, (b - 0.5) / 0.12); c = c * (1 - 0.7 * k) + np.array([86, 24, 20]) * 0.7 * k
    return c

def slice_stack(prof, y0, y1, n, base_col, seed, blood_from, kind_paint=None, grime=(0.4, 5.6)):
    """prof(y) = 반폭. y0~y1 을 n 조각 네모로 쌓음. base_col(f, u_, yy) → 색."""
    for k in range(n):
        a, b = y0 + (y1 - y0) * k / n, y0 + (y1 - y0) * (k + 1) / n; r = prof((a + b) / 2)
        def P(f, u, v, w, h, rr, a=a, b=b, r=r):
            for j in range(h):
                yy = b - (b - a) * (j + 0.5) / h if f not in ('up', 'down') else (b if f == 'up' else a)
                for i in range(w):
                    u_ = (i + 0.5) / w * 2 * r
                    c = np.array(base_col(f, u_, yy), float)
                    c = wear(c, f, u_, yy, blood_from, grime, s=seed)
                    T.T[v + j, u + i, :3] = np.clip(c, 0, 255); T.T[v + j, u + i, 3] = 255
        rbox(a, b - a + 0.004, r, P, seed * 100 + k)

segs = {}
if KIND == 'wood_club':
    L = 20.6
    def prof(y): return 0.55 + 0.45 * max(0.0, (y - 6.0) / (L - 6.8)) ** 1.25 if y < L - 0.8 else 1.0 * math.sqrt(max(0.05, 1 - ((y - (L - 0.8)) / 0.8) ** 2))
    def col(f, u_, yy):
        o = FACE_OFF.get(f, 0)
        g = vnoise(u_ * 1.2 + o, yy * 0.18, 21) * 0.6 + vnoise(u_ * 6 + o, yy * 0.05, 22) * 0.4          # 세로 나뭇결
        c = np.array([118, 76, 42]) * (0.86 + 0.24 * g)
        if yy < 5.6 and (yy % 0.95) < 0.12: c = c * 0.7                                                  # 손잡이 홈
        if f in ('up', 'down'): c = np.array([150, 104, 62]) * (0.9 + 0.1 * math.sin(u_ * 9))           # 끝 나이테
        return c
    slice_stack(prof, 0.0, L - 0.8, 40, col, 1, 13.0)
    slice_stack(prof, L - 0.8, L, 4, col, 2, 13.0)
    def leather(f, u, v, w, h, r): flat(T, u, v, w, h, (78, 50, 32), r, 14)
    M.box((-0.12, -2.4, -0.7), (0.24, 0.24, 1.4), leather, 90)                                           # 가죽 끈 고리 (손잡이 끝 구멍에)
    M.box((-0.12, -2.4, -0.7), (0.24, 2.5, 0.24), leather, 91); M.box((-0.12, -2.4, 0.46), (0.24, 2.5, 0.24), leather, 92)
    M.box((-0.2, -0.2, -0.2), (0.4, 0.3, 0.4), leather, 93)
elif KIND == 'pipe_club':
    L = 21.0; R = 0.65
    def prof(y): return R
    def col(f, u_, yy):
        o = FACE_OFF.get(f, 0)
        c = np.array([116, 118, 120]) * (0.9 + 0.15 * vnoise(u_ * 2 + o, yy * 0.4, 31))
        rr = fbm(u_ * 1.1 + o, yy * 0.45, 32)
        if rr > 0.6: k = min(1, (rr - 0.6) / 0.12); c = c * (1 - 0.75 * k) + np.array([134, 74, 38]) * 0.75 * k
        if abs(math.sin(yy * 2.1 + u_ * 0.7 + o)) < 0.02: c = c * 0.5 + 90                                  # 긁힘
        if f in ('up', 'down'): c = np.array([60, 58, 56]) if abs(u_ - R) < R * 0.68 else np.array([120, 120, 118])
        return c
    slice_stack(prof, 7.0, L, 14, col, 1, 14.5, grime=(-1, -1))
    def tape(f, u, v, w, h, r):
        for j in range(h):
            for i in range(w):
                c = np.array([34, 34, 36]) + r.uniform(-3, 3) + (20 if ((j + i * 0.7) % 13) < 1.1 else 0)
                T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    rbox(0.0, 7.0, R + 0.07, tape, 80)
    rbox(-0.15, 0.4, R + 0.1, tape, 81)                                     # 아래 끝도 테이프로 막음
    def capc(f, u, v, w, h, r):
        for j in range(h):
            for i in range(w):
                c = np.array([84, 86, 88]) + r.uniform(-6, 6) - (14 if (j % 3 == 0 and f not in ('up', 'down')) else 0)   # 나사산 줄
                if r.random() < 0.08: c = np.array([126, 70, 36])
                T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    rbox(L - 0.4, 1.0, 0.85, capc, 82)                                                                    # 끝 마개 (나사식)
    rbox(L + 0.6, 0.25, 0.55, capc, 83)
elif KIND == 'riot_baton':
    L = 22.0; R = 0.6
    def prof(y): return R if y < L - 0.6 else R * math.sqrt(max(0.1, 1 - ((y - (L - 0.6)) / 0.6) ** 2))
    def col(f, u_, yy):
        o = FACE_OFF.get(f, 0)
        c = np.array([34, 34, 37]) * (0.92 + 0.12 * vnoise(u_ * 3 + o, yy * 0.5, 41))
        if yy < 7.0 and (yy % 0.8) < 0.14: c = c * 0.6                                                       # 손잡이 고리 홈
        sc = abs(math.sin(yy * 1.3 + u_ * 2.2 + 3 * vnoise(yy * 0.2, u_ + o, 42)))
        if yy > 8 and sc < 0.03 and vnoise(yy * 0.6, u_ * 2 + o, 43) > 0.5: c = np.array([96, 96, 100])       # 긁혀 하얗게 된 줄
        return c
    slice_stack(prof, 0.0, L - 0.6, 18, col, 1, 15.0, grime=(-1, -1))
    slice_stack(prof, L - 0.6, L, 3, col, 2, 15.0, grime=(-1, -1))
    def knob(f, u, v, w, h, r): flat(T, u, v, w, h, (46, 46, 50), r, 6)
    rbox(-0.35, 0.4, 0.75, knob, 85)                                               # 아래 손잡이 끝 둥근 마개
else:  # expandable_baton
    def foam(f, u, v, w, h, r):
        for j in range(h):
            for i in range(w):
                c = np.array([30, 30, 32]) + r.uniform(-5, 5) + (10 if (i * 7 + j * 3) % 9 == 0 else 0)          # 거친 고무 손잡이
                if (j // 4 + i // 4) % 2 == 0: c = c * 0.92
                T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    def steel(blood_from, s):
        def P(f, u, v, w, h, r):
            for j in range(h):
                for i in range(w):
                    yy = 20 - j / T.PX
                    c = np.array([104, 108, 114]) + 14 * (vnoise(i * 0.2 + FACE_OFF.get(f, 0), j * 0.05, s) - 0.5)
                    if abs(math.sin(j * 0.33 + i * 0.6 + FACE_OFF.get(f, 0))) < 0.03: c = c * 0.6 + 70
                    c = wear(c, f, i * 0.1, yy, blood_from, (-1, -1), s=s)
                    T.T[v + j, u + i, :3] = np.clip(c, 0, 255); T.T[v + j, u + i, 3] = 255
            return None
        return P
    rbox(0.0, 8.0, 0.62, foam, 70)
    def endcap(f, u, v, w, h, r): flat(T, u, v, w, h, (58, 60, 64), r, 8)
    rbox(-0.3, 0.35, 0.7, endcap, 71); rbox(7.8, 0.4, 0.68, endcap, 72)
    n0 = len(M.cubes)
    rbox(8.2, 7.0, 0.44, steel(12, 51), 73)                                                              # 둘째 마디
    rbox(14.9, 0.3, 0.5, endcap, 74)
    n1 = len(M.cubes)
    rbox(15.2, 5.6, 0.32, steel(16, 52), 75)                                                              # 셋째 마디
    rbox(20.8, 0.9, 0.52, steel(16, 53), 76)                                                              # 끝 쇠구슬
    rbox(21.7, 0.15, 0.35, steel(16, 53), 77)
    segs = {'seg2': (M.cubes[n0:n1], (0, 8.2, 0)), 'seg3': (M.cubes[n1:], (0, 15.2, 0))}
    M.cubes[:] = M.cubes[:n0]

AU, AV, _, _ = T.slot(2, 2); flat(T, AU, AV, 2, 2, (214, 170, 136), random.Random(1))
T.save(f'{OUT}/{KIND}_uv.png')
bs = melee_bones(M.cubes, GRIP, CAM, arm_uv=(AU, AV), tp=(0, 2.9, -2))
if segs:                                                     # 삼단봉 마디 뼈: weapon → seg2 → seg3 (펼침 · 접힘 애니메이션용)
    i = [b['name'] for b in bs].index('weapon') + 1
    bs[i:i] = [bone('seg2', 'weapon', segs['seg2'][1], cubes=segs['seg2'][0]), bone('seg3', 'seg2', segs['seg3'][1], cubes=segs['seg3'][0])]
save_geo(f'{OUT}/{KIND}_geo.json', f'geometry.{KIND}', T, bs)
print(KIND, 'cubes', len(M.cubes) + sum(len(c) for c, _ in segs.values()), 'tex rows', T.used())

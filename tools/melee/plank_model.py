"""잠식 근접무기 ① 나무 각목 (encroach_gun:wood_plank) — 모델 + 텍스처를 처음부터 만듦 (원작 복사 없음).
사용자 결정(#286): (가) 각목 + 손잡이 검은 테이프 · 4.5cm 정사각 · 방망이보다 약하게 · 제작법.
좌표: 세로(y) — 손잡이 끝 아래(y 2.7) → 톱으로 자른 끝 위(y 32.7). 길이 30 · 단면 1.65 정사각. 텍스처 128×512, 12px/단위."""
import json, math, random, sys
import numpy as np
from PIL import Image, ImageDraw
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/plank'
TW, TH = 128, 512; PX = 12          # 텍스처 크기 · 1단위당 픽셀
A = 1.65; Y0, Y1 = 2.7, 32.7; TAPE = 7.0; YT = Y0 + TAPE
rnd = random.Random(286)
tex = Image.new('RGBA', (TW, TH), (0, 0, 0, 0)); T = np.zeros((TH, TW, 4), float)
alloc = {'x': 0, 'y': 0, 'row': 0}
def slot(w, h):
    """텍스처 영역을 왼쪽 위부터 차례로 배정 (픽셀)."""
    w, h = int(math.ceil(w)), int(math.ceil(h))
    if alloc['x'] + w > TW: alloc['x'] = 0; alloc['y'] += alloc['row']; alloc['row'] = 0
    u, v = alloc['x'], alloc['y']; alloc['x'] += w; alloc['row'] = max(alloc['row'], h)
    assert v + h <= TH, 'texture full'
    return u, v, w, h
# ── 칠하기 도구
WOOD = np.array([200, 156, 104]); GRAIN = np.array([168, 122, 74]); DARK = np.array([132, 92, 54]); LIGHT = np.array([216, 176, 124])
def paint_wood(u, v, w, h, seed, along='v', end=False, dirt=0.0):
    r = random.Random(seed)
    if end:   # 나무 끝면: 나이테 (가운데가 한쪽으로 치우친 원)
        cx, cy = w * r.uniform(-0.3, 0.2), h * r.uniform(1.1, 1.4)
        for j in range(h):
            for i in range(w):
                d = math.hypot(i - cx, j - cy); ring = (math.sin(d * 1.15) + 1) / 2
                c = LIGHT * (1 - 0.35 * ring) + DARK * 0.35 * ring
                T[v + j, u + i, :3] = c + r.uniform(-6, 6); T[v + j, u + i, 3] = 255
        return
    lines = [r.uniform(0, w if along == 'v' else h) for _ in range(5)]
    for j in range(h):
        for i in range(w):
            a, b = (i, j) if along == 'v' else (j, i)          # a = 결에 수직 좌표, b = 결 방향
            g = 0.0
            for k, L in enumerate(lines):
                wob = L + 0.9 * math.sin(b * 0.045 + k * 1.7) + 0.5 * math.sin(b * 0.13 + k)
                g = max(g, max(0, 1 - abs(a - wob) / 0.9))
            c = WOOD * (1 - 0.55 * g) + GRAIN * 0.55 * g
            c = c + r.uniform(-7, 7) + 4 * math.sin(b * 0.3 + a)
            T[v + j, u + i, :3] = c; T[v + j, u + i, 3] = 255
    # 옹이
    for _ in range(r.choice((0, 1, 1, 2))):
        kx, ky = r.uniform(2, w - 2), r.uniform(10, h - 10); rx, ry = (1.8, 4.0) if along == 'v' else (4.0, 1.8)
        for j in range(max(0, int(ky - 8)), min(h, int(ky + 8))):
            for i in range(max(0, int(kx - 6)), min(w, int(kx + 6))):
                dd = ((i - kx) / rx) ** 2 + ((j - ky) / ry) ** 2
                if dd < 1: T[v + j, u + i, :3] = DARK * 0.85 + (dd * 25)
                elif dd < 2.2: T[v + j, u + i, :3] = T[v + j, u + i, :3] * 0.88
    # 때 · 긁힘 (끝 쪽 dirt 비율)
    for _ in range(int(w * h * 0.012)):
        i, j = r.randrange(w), r.randrange(h); T[v + j, u + i, :3] *= r.uniform(0.78, 0.9)
    for _ in range(r.randint(1, 3)):   # 긁힌 자국 (밝은 짧은 선)
        i0, j0 = r.uniform(1, w - 2), r.uniform(4, h - 12); L = r.randint(4, 9)
        for t in range(L):
            i, j = int(i0 + t * 0.25), int(j0 + t)
            if 0 <= i < w and 0 <= j < h: T[v + j, u + i, :3] = LIGHT + 10
    if dirt:
        for j in range(h):
            f = dirt * max(0, 1 - j / (h * 0.25))
            T[v + j, u:u + w, :3] *= (1 - 0.25 * f)
def paint_tape(u, v, w, h, seed, side):
    r = random.Random(seed)
    for j in range(h):
        for i in range(w):
            c = np.array([46, 46, 49]) + r.uniform(-4, 4)
            # 감은 이음 줄: 비스듬히 (면마다 위상 이어짐)
            s = (j + i * 0.45 + side * w * 0.45) % (PX * 1.0)
            if s < 1.2: c = c + 26
            elif s < 2.4: c = c - 10
            if i in (0, w - 1): c = c - 6
            T[v + j, u + i, :3] = c; T[v + j, u + i, 3] = 255
    for _ in range(int(w * h * 0.01)):   # 먼지 · 해짐
        i, j = r.randrange(w), r.randrange(h); T[v + j, u + i, :3] += r.uniform(10, 22)
def paint_flat(u, v, w, h, col, seed, n=5):
    r = random.Random(seed)
    for j in range(h):
        for i in range(w): T[v + j, u + i, :3] = np.array(col) + r.uniform(-n, n); T[v + j, u + i, 3] = 255
# ── 큐브
cubes = []
def cube(origin, size, faces, rot=None, pivot=None, inflate=0):
    c = {'origin': [round(x, 4) for x in origin], 'size': [round(x, 4) for x in size], 'uv': faces}
    if rot: c['rotation'] = rot; c['pivot'] = [round(x, 4) for x in pivot]
    if inflate: c['inflate'] = inflate
    cubes.append(c); return c
def box(origin, size, painter, seed, rot=None, pivot=None, inflate=0, end_wood=False):
    """면마다 텍스처 영역을 따로 잡아 칠함. painter(face, u, v, w, h, seed)."""
    sx, sy, sz = size; faces = {}
    dims = {'north': (sx, sy), 'south': (sx, sy), 'east': (sz, sy), 'west': (sz, sy), 'up': (sx, sz), 'down': (sx, sz)}
    for k, (f, (fw, fh)) in enumerate(dims.items()):
        u, v, w, h = slot(max(1, fw * PX), max(1, fh * PX)); painter(f, u, v, w, h, seed + k)
        faces[f] = {'uv': [u, v], 'uv_size': [round(fw * PX, 3), round(fh * PX, 3)]}
    return cube(origin, size, faces, rot, pivot, inflate)
h = A / 2
# 1) 나무 몸통 (테이프 위 ~ 끝) — 결은 길이 방향
def wood_painter(f, u, v, w, hh, s):
    if f in ('up', 'down'): paint_wood(u, v, w, hh, s, end=True)
    else: paint_wood(u, v, w, hh, s, along='v', dirt=0.6)
box((-h, YT - 0.2, -h), (A, Y1 - YT + 0.2, A), wood_painter, 10)
# 2) 손잡이 속 나무 (테이프 아래 끝면만 보임)
box((-h, Y0, -h), (A, TAPE, A), lambda f, u, v, w, hh, s: paint_wood(u, v, w, hh, s, end=(f in ('up', 'down'))), 20, inflate=-0.002)
# 3) 테이프 감음 (두께 +0.05)
SIDE = {'north': 0, 'east': 1, 'south': 2, 'west': 3}
def tape_painter(f, u, v, w, hh, s):
    if f in ('up', 'down'): paint_flat(u, v, w, hh, (40, 40, 43), s)
    else: paint_tape(u, v, w, hh, s, SIDE[f])
box((-h, Y0 + 0.15, -h), (A, TAPE - 0.15, A), tape_painter, 30, inflate=0.05)
# 4) 테이프 끝 겹친 두 바퀴 (살짝 두꺼운 띠) · 아래쪽 끝 한 바퀴
box((-h, YT - 0.55, -h), (A, 0.45, A), tape_painter, 40, inflate=0.09)
box((-h, Y0 + 0.15, -h), (A, 0.4, A), tape_painter, 50, inflate=0.08)
# 5) 테이프 끝 들뜬 자락 (한쪽 면에서 살짝 떨어짐)
box((h + 0.05, YT - 0.6, -0.5), (0.03, 0.55, 0.85), tape_painter, 60, rot=[0, 0, -14], pivot=[h + 0.05, YT - 0.6, 0])
# 6) 톱으로 자른 끝의 거스러미 (가는 나무 조각 3개)
def splinter_painter(f, u, v, w, hh, s): paint_wood(u, v, w, hh, s, along='v')
box((h - 0.25, Y1 - 0.15, -h + 0.1), (0.2, 0.55, 0.12), splinter_painter, 70, rot=[8, 0, -16], pivot=[h, Y1 - 0.15, -h])
box((-h + 0.05, Y1 - 0.1, h - 0.22), (0.14, 0.4, 0.16), splinter_painter, 80, rot=[-10, 0, 12], pivot=[-h, Y1 - 0.1, h])
box((-0.3, Y1 - 0.05, -h - 0.02), (0.5, 0.3, 0.1), splinter_painter, 90, rot=[-18, 0, 0], pivot=[0, Y1 - 0.05, -h])
# 7) 모서리 찍힌 자국 2곳 (어두운 얕은 홈 — 살짝 안쪽 큐브)
def dent_painter(f, u, v, w, hh, s): paint_flat(u, v, w, hh, (142, 100, 60), s, 8)
box((h - 0.18, 24.0, -h - 0.01), (0.2, 0.9, 0.2), dent_painter, 100, inflate=0.003)
box((-h - 0.01, 28.4, h - 0.22), (0.24, 0.7, 0.24), dent_painter, 110, inflate=0.003)
# 8) 팔 자리 큐브용 살색 2×2 (TaCZ 처럼 righthand_pos / lefthand_pos 에 팔 자리 큐브 — 게임에선 플레이어 팔로 바뀜)
ARM_U, ARM_V, _, _ = slot(2, 2); paint_flat(ARM_U, ARM_V, 2, 2, (214, 170, 136), 1)
T = np.clip(T, 0, 255)
Image.fromarray(T.astype(np.uint8), 'RGBA').save(f'{OUT}/wood_plank_uv.png')
# ── 뼈 (LR 근접 형식 · 방망이처럼 두 손)
def bone(name, parent=None, pivot=(0, 0, 0), rotation=None, cubes=None):
    b = {'name': name, 'pivot': list(pivot)}
    if parent: b['parent'] = parent
    if rotation: b['rotation'] = rotation
    if cubes: b['cubes'] = cubes
    return b
GRIP = 6.2   # 손잡이 가운데 = 손안에서 돌리는 축 · 동작의 기준점
def armcube(x0):
    return [{'origin': [x0, 8, 6], 'size': [3, 12, 4], 'uv': {f: {'uv': [ARM_U, ARM_V], 'uv_size': [2, 2]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]
CAM = (6, 14.2, 12)
bones = [bone('root', pivot=(0, GRIP, 0)), bone('staff', 'root', (0, GRIP, 0)),
         bone('weapon', 'staff', (0, GRIP, 0), cubes=cubes),
         bone('righthand', 'staff', (6, 19, 8)), bone('righthand_pos', 'righthand', (0, 8, 8), cubes=armcube(4)),
         bone('lefthand', 'staff', (-6, 19, 8)), bone('lefthand_pos', 'lefthand', (0, 8, 8), cubes=armcube(-7)),
         bone('camera', pivot=CAM), bone('views'), bone('idle_view', 'views', CAM),
         bone('positioning', pivot=(-3.025, -8.95, -11.225)), bone('ground', 'positioning', (0, -15, 0)),
         bone('fixed', 'positioning', (1.5, 8, 0), rotation=[0, 90, 0]), bone('thirdperson_hand', 'positioning', (0, 6.5, -2))]
geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.wood_plank', 'texture_width': TW, 'texture_height': TH,
        'visible_bounds_width': 6, 'visible_bounds_height': 5, 'visible_bounds_offset': [0, 1.5, 0]}, 'bones': bones}]}
json.dump(geo, open(f'{OUT}/wood_plank_geo.json', 'w'), indent=1)
names = [b['name'] for b in bones]; assert len(names) == len(set(names))
print('cubes', len(cubes), 'tex used rows to', alloc['y'] + alloc['row'])

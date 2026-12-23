"""잠식 근접무기 모델 공용 도구 (요구 #290~) — plank_model.py 방식을 묶음: 텍스처 영역 배정 · 칠하기 · 면별 UV 큐브 · LR 근접 뼈 · geo 저장.
좌표 규칙(각목과 같음): 손잡이 쪽이 아래(y 작음), 무기 끝이 위(+y). 무기의 '앞(날이 향하는 쪽)' = −z. +x = 무기의 왼쪽."""
import json, math, random
import numpy as np
from PIL import Image

class Tex:
    def __init__(self, w, h, px):
        self.W, self.H, self.PX = w, h, px; self.T = np.zeros((h, w, 4), float); self.x = self.y = self.row = 0
    def slot(self, w, h):
        w, h = int(math.ceil(w)), int(math.ceil(h))
        if self.x + w > self.W: self.x = 0; self.y += self.row; self.row = 0
        u, v = self.x, self.y; self.x += w; self.row = max(self.row, h)
        assert v + h <= self.H, f'texture full ({self.W}x{self.H})'
        return u, v, w, h
    def save(self, path):
        Image.fromarray(np.clip(self.T, 0, 255).astype(np.uint8), 'RGBA').save(path)
    def used(self): return self.y + self.row

# ── 칠하기 (r = random.Random)
def flat(T, u, v, w, h, col, r, n=6):
    for j in range(h):
        for i in range(w): T.T[v + j, u + i, :3] = np.array(col, float) + r.uniform(-n, n); T.T[v + j, u + i, 3] = 255
def wood(T, u, v, w, h, r, base=(196, 150, 98), grain=(164, 118, 72), along='v', knots=True, dirt=0.0):
    base = np.array(base, float); grain = np.array(grain, float); dark = grain * 0.8
    lines = [r.uniform(0, w if along == 'v' else h) for _ in range(max(3, (w if along == 'v' else h) // 3))]
    for j in range(h):
        for i in range(w):
            a, b = (i, j) if along == 'v' else (j, i); g = 0.0
            for k, L in enumerate(lines):
                wob = L + 0.9 * math.sin(b * 0.045 + k * 1.7) + 0.5 * math.sin(b * 0.13 + k); g = max(g, max(0, 1 - abs(a - wob) / 0.9))
            c = base * (1 - 0.55 * g) + grain * 0.55 * g + r.uniform(-7, 7) + 4 * math.sin(b * 0.3 + a)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    if knots and w > 4 and h > 20:
        for _ in range(r.choice((0, 1, 1))):
            kx, ky = r.uniform(2, w - 2), r.uniform(8, h - 8)
            for j in range(max(0, int(ky - 6)), min(h, int(ky + 6))):
                for i in range(max(0, int(kx - 4)), min(w, int(kx + 4))):
                    dd = ((i - kx) / 1.6) ** 2 + ((j - ky) / 3.5) ** 2
                    if dd < 1: T.T[v + j, u + i, :3] = dark + dd * 20
    for _ in range(int(w * h * 0.012)):
        i, j = r.randrange(w), r.randrange(h); T.T[v + j, u + i, :3] *= r.uniform(0.78, 0.9)
    if dirt:
        for j in range(h): T.T[v + j, u:u + w, :3] *= (1 - 0.25 * dirt * max(0, 1 - j / (h * 0.3)))
def endgrain(T, u, v, w, h, r, light=(216, 176, 124), dark=(132, 92, 54)):
    cx, cy = w * r.uniform(-0.3, 0.2), h * r.uniform(1.1, 1.4)
    for j in range(h):
        for i in range(w):
            ring = (math.sin(math.hypot(i - cx, j - cy) * 1.15) + 1) / 2
            T.T[v + j, u + i, :3] = np.array(light) * (1 - 0.35 * ring) + np.array(dark) * 0.35 * ring + r.uniform(-6, 6); T.T[v + j, u + i, 3] = 255
def paint(T, u, v, w, h, r, col, chip=0.25, under=(70, 70, 74), rust=0.15, scratch=3):
    """칠한 쇠: 칠 벗겨짐(아래 쇠색) · 녹 얼룩 · 긁힘."""
    col = np.array(col, float); under = np.array(under, float); RUST = np.array([128, 70, 38], float)
    for j in range(h):
        for i in range(w): T.T[v + j, u + i, :3] = col + r.uniform(-7, 7) + 5 * math.sin(i * 0.7 + j * 0.4); T.T[v + j, u + i, 3] = 255
    for _ in range(int(w * h * chip / 18) + (1 if chip else 0)):          # 벗겨진 자리 (불규칙 덩어리)
        cx, cy, rr = r.uniform(0, w), r.uniform(0, h), r.uniform(0.8, 2.6)
        for j in range(max(0, int(cy - rr - 1)), min(h, int(cy + rr + 2))):
            for i in range(max(0, int(cx - rr - 1)), min(w, int(cx + rr + 2))):
                if math.hypot((i - cx) * 1.2, j - cy) + r.uniform(-0.6, 0.6) < rr: T.T[v + j, u + i, :3] = under + r.uniform(-8, 8)
    for _ in range(int(w * h * rust / 30) + (1 if rust else 0)):
        cx, cy, rr = r.uniform(0, w), r.uniform(0, h), r.uniform(0.6, 2.0)
        for j in range(max(0, int(cy - rr - 1)), min(h, int(cy + rr + 2))):
            for i in range(max(0, int(cx - rr - 1)), min(w, int(cx + rr + 2))):
                if math.hypot(i - cx, j - cy) < rr * r.uniform(0.7, 1.1): T.T[v + j, u + i, :3] = T.T[v + j, u + i, :3] * 0.4 + RUST * 0.6 + r.uniform(-6, 6)
    for _ in range(scratch):
        i0, j0, L, ang = r.uniform(0, w), r.uniform(0, h), r.randint(3, 8), r.uniform(-0.6, 0.6)
        for t in range(L):
            i, j = int(i0 + t * math.cos(ang)), int(j0 + t * math.sin(ang))
            if 0 <= i < w and 0 <= j < h: T.T[v + j, u + i, :3] = np.minimum(255, T.T[v + j, u + i, :3] * 0.5 + np.array([170, 170, 172]) * 0.5)
def steel(T, u, v, w, h, r, base=(150, 154, 158), bright=(205, 208, 212), edge_side=None, nicks=2, rust=0.08):
    """연마한 쇠: 결 방향 미세 줄 + 한쪽 가장자리 밝게(날) + 이 빠짐 · 녹 점."""
    base = np.array(base, float); bright = np.array(bright, float)
    for j in range(h):
        for i in range(w):
            c = base + r.uniform(-6, 6) + 6 * math.sin(j * 1.3 + i * 0.2)
            if edge_side == 'u0' and i < 2 or edge_side == 'u1' and i >= w - 2 or edge_side == 'v0' and j < 2 or edge_side == 'v1' and j >= h - 2: c = bright + r.uniform(-5, 5)
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    for _ in range(nicks):
        i, j = r.randrange(w), r.randrange(h); T.T[v + j, u + i, :3] = base * 0.55
    for _ in range(int(w * h * rust / 20)):
        i, j = r.randrange(w), r.randrange(h); T.T[v + j, u + i, :3] = T.T[v + j, u + i, :3] * 0.5 + np.array([128, 70, 38]) * 0.5
def tape(T, u, v, w, h, r, side, col=(46, 46, 49), torn=0.0):
    PX = T.PX
    for j in range(h):
        for i in range(w):
            c = np.array(col, float) + r.uniform(-4, 4); s = (j + i * 0.45 + side * w * 0.45) % PX
            if s < 1.2: c = c + 26
            elif s < 2.4: c = c - 10
            T.T[v + j, u + i, :3] = c; T.T[v + j, u + i, 3] = 255
    for _ in range(int(w * h * 0.01)):
        i, j = r.randrange(w), r.randrange(h); T.T[v + j, u + i, :3] += r.uniform(10, 22)

class Model:
    def __init__(self, tex): self.T = tex; self.cubes = []; self.extra = {}
    def box(self, origin, size, painter, seed, rot=None, pivot=None, inflate=0, bone='weapon'):
        """painter(face, u, v, w, h, r)"""
        sx, sy, sz = size; faces = {}; PX = self.T.PX
        dims = {'north': (sx, sy), 'south': (sx, sy), 'east': (sz, sy), 'west': (sz, sy), 'up': (sx, sz), 'down': (sx, sz)}
        for k, (f, (fw, fh)) in enumerate(dims.items()):
            u, v, w, h = self.T.slot(max(1, fw * PX), max(1, fh * PX)); painter(f, u, v, w, h, random.Random(seed * 31 + k))
            faces[f] = {'uv': [u, v], 'uv_size': [round(fw * PX, 3), round(fh * PX, 3)]}
        c = {'origin': [round(x, 4) for x in origin], 'size': [round(x, 4) for x in size], 'uv': faces}
        if rot: c['rotation'] = list(rot); c['pivot'] = [round(x, 4) for x in pivot]
        if inflate: c['inflate'] = inflate
        (self.cubes if bone == 'weapon' else self.extra.setdefault(bone, [])).append(c); return c

def bone(name, parent=None, pivot=(0, 0, 0), rotation=None, cubes=None):
    b = {'name': name, 'pivot': [round(x, 4) for x in pivot]}
    if parent: b['parent'] = parent
    if rotation: b['rotation'] = rotation
    if cubes: b['cubes'] = cubes
    return b
def armcube(x0, u, v):
    return [{'origin': [x0, 8, 6], 'size': [3, 12, 4], 'uv': {f: {'uv': [u, v], 'uv_size': [2, 2]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]
def save_geo(path, ident, tex, bones):
    names = [b['name'] for b in bones]; assert len(names) == len(set(names)), 'duplicate bone'
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': ident, 'texture_width': tex.W, 'texture_height': tex.H,
            'visible_bounds_width': 6, 'visible_bounds_height': 5, 'visible_bounds_offset': [0, 1.5, 0]}, 'bones': bones}]}
    json.dump(geo, open(path, 'w'), indent=1)
def melee_bones(cubes, grip, cam, extra=None, right=(6, 19, 8), left=(-6, 19, 8), arm_uv=(0, 0), tp=(0, 6.5, -2)):
    """LR 근접 뼈 (각목과 같은 구조): root(피벗 = 손잡이) → staff → weapon / righthand · lefthand(→ _pos 팔 자리) / camera · idle_view / positioning."""
    extra = extra or {}
    bs = [bone('root', pivot=grip), bone('staff', 'root', grip), bone('weapon', 'staff', grip, cubes=cubes),
          bone('righthand', 'staff', right), bone('righthand_pos', 'righthand', (0, 8, 8), cubes=armcube(4, *arm_uv) + extra.get('righthand_pos', [])),
          bone('lefthand', 'staff', left), bone('lefthand_pos', 'lefthand', (0, 8, 8), cubes=armcube(-7, *arm_uv) + extra.get('lefthand_pos', [])),
          bone('camera', pivot=cam), bone('views'), bone('idle_view', 'views', cam),
          bone('positioning', pivot=(-3.025, -8.95, -11.225)), bone('ground', 'positioning', (0, -15, 0)),
          bone('fixed', 'positioning', (1.5, 8, 0), rotation=[0, 90, 0]), bone('thirdperson_hand', 'positioning', tp)]
    return bs

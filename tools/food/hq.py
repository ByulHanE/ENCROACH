"""고퀄리티 음식·조리도구·가스버너 3D (tools/food/hq.py) — 공용 도구.
 - 텍스처 64×64 (1칸 = 4px). 그리기 도구: 단색·그라데이션·잡음·원·고리·가짜 글씨·하이라이트
 - 16각 기둥 cyl(): 가로 막대 8개(0°, ±22.5°, ±45° 회전)의 합 → 옆면 16장. 옆면마다 라벨 띠의 다른 세로 줄을 붙여 라벨이 한 바퀴 이어짐
 - 윗면·바닥은 원형(가운데 대칭) 그림을 막대 크기만큼 잘라 붙임 → 겹쳐도 어긋나지 않음
 - write(): 모델 가운데 맞추고 표시 변환(인벤토리도 3D) 자동, models/item/<id>.json
"""
import json, math, os, random
import numpy as np
from PIL import Image

RES = "/home/claude/encroach/src/main/resources/assets/encroach"
os.makedirs(f"{RES}/models/item/food3d", exist_ok=True)
os.makedirs(f"{RES}/textures/item/food3d", exist_ok=True)

def C(h, a=255):
    h = h.lstrip("#"); return np.array([int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a], float)
def mix(a, b, t): return a + (b - a) * t
def dk(c, k=.25): return np.array([*(c[:3] * (1 - k)), c[3]])
def lt(c, k=.25): return np.array([*(c[:3] + (255 - c[:3]) * k), c[3]])

# ───────────────────────────────────────────── 텍스처
class Tex:
    def __init__(s, name, size=64):
        s.name = name; s.N = size; s.a = np.zeros((size, size, 4), float)
        s.r = random.Random(name); s.np = np.random.default_rng(abs(hash_s(name)))
        s.regions = {}
    # 영역(px) 등록 → uv
    def reg(s, key, x, y, w, h): s.regions[key] = (x, y, w, h); return key
    def uv(s, key):
        x, y, w, h = s.regions[key]; k = 16 / s.N
        return [x * k, y * k, (x + w) * k, (y + h) * k]
    def sub(s, key, fx0, fy0, fx1, fy1):
        """영역의 일부(0~1 비율) → uv"""
        x, y, w, h = s.regions[key]; k = 16 / s.N
        return [(x + w * fx0) * k, (y + h * fy0) * k, (x + w * fx1) * k, (y + h * fy1) * k]
    # 그리기 (좌표는 영역 안 px)
    def _xy(s, key): return s.regions[key][:2]
    def rect(s, key, x, y, w, h, c, noise=0.0):
        ox, oy = s._xy(key)
        x0, y0 = int(ox + x), int(oy + y)
        blk = s.a[y0:y0 + int(h), x0:x0 + int(w)]
        blk[...] = c
        if noise:
            n = s.np.normal(0, noise * 255, blk.shape[:2])
            blk[..., :3] = np.clip(blk[..., :3] + n[..., None], 0, 255)
    def fill(s, key, c, noise=0.03):
        x, y, w, h = s.regions[key]; s.rect(key, 0, 0, w, h, c, noise)
    def vgrad(s, key, c0, c1, x=0, y=0, w=None, h=None, noise=0.02):
        X, Y, W, Hh = s.regions[key]; w = w or W; h = h or Hh
        for i in range(int(h)): s.rect(key, x, y + i, w, 1, mix(c0, c1, i / max(1, h - 1)), noise)
    def hgrad(s, key, c0, c1, x=0, y=0, w=None, h=None, noise=0.02):
        X, Y, W, Hh = s.regions[key]; w = w or W; h = h or Hh
        for i in range(int(w)): s.rect(key, x + i, y, 1, h, mix(c0, c1, i / max(1, w - 1)), noise)
    def px(s, key, x, y, c):
        ox, oy = s._xy(key); X, Y, W, Hh = s.regions[key]
        if 0 <= x < W and 0 <= y < Hh: s.a[int(oy + y), int(ox + x)] = c
    def blend(s, key, x, y, c, t):
        ox, oy = s._xy(key); X, Y, W, Hh = s.regions[key]
        if 0 <= x < W and 0 <= y < Hh:
            p = s.a[int(oy + y), int(ox + x)]; s.a[int(oy + y), int(ox + x)] = mix(p, c, t)
    def disc(s, key, cx, cy, r, c, r0=0.0, noise=0.0):
        """원 (r0 > 0 이면 고리)"""
        X, Y, W, Hh = s.regions[key]
        for y in range(Hh):
            for x in range(W):
                d = math.hypot(x + .5 - cx, y + .5 - cy)
                if r0 <= d <= r:
                    cc = c.copy()
                    if noise: cc[:3] = np.clip(cc[:3] + s.r.gauss(0, noise * 255), 0, 255)
                    s.px(key, x, y, cc)
    def ellipse(s, key, cx, cy, rx, ry, c, noise=0.0):
        X, Y, W, Hh = s.regions[key]
        for y in range(Hh):
            for x in range(W):
                if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1:
                    cc = c.copy()
                    if noise: cc[:3] = np.clip(cc[:3] + s.r.gauss(0, noise * 255), 0, 255)
                    s.px(key, x, y, cc)
    def text(s, key, x, y, w, c, rows=1, gap=3, seed=0):
        """가짜 글씨 줄 (글자처럼 보이는 1~3px 덩어리)"""
        rr = random.Random(f"{s.name}{key}{x}{y}{seed}")
        for row in range(rows):
            xx = x
            while xx < x + w - 1:
                lw = rr.choice((1, 2, 2, 3))
                if xx + lw > x + w: break
                for i in range(lw):
                    s.blend(key, xx + i, y + row * gap, c, 0.7)
                    if rr.random() < 0.3: s.blend(key, xx + i, y + row * gap + 1, c, 0.45)
                xx += lw + rr.choice((1, 1, 2))
    def speckle(s, key, c, n, seed=0, pad=0):
        X, Y, W, Hh = s.regions[key]; rr = random.Random(f"{s.name}{key}{seed}")
        for _ in range(n): s.px(key, rr.randint(pad, W - 1 - pad), rr.randint(pad, Hh - 1 - pad), c)
    def shade_cols(s, key, k=0.10, cols=16):
        """라벨 띠에 세로 하이라이트 (금속·비닐 광택) — 한 바퀴 중 두 군데 밝게"""
        X, Y, W, Hh = s.regions[key]
        for x in range(W):
            a = (x / W) * 2 * math.pi
            f = 1 + k * (math.cos(a * 2 - 0.6) * 0.6 + max(0, math.cos(a * 2 - 0.6)) ** 8 * 1.6)
            col = s.a[Y:Y + Hh, X + x, :3]
            s.a[Y:Y + Hh, X + x, :3] = np.clip(col * f, 0, 255)
    def save(s):
        Image.fromarray(np.clip(s.a, 0, 255).astype(np.uint8), "RGBA").save(f"{RES}/textures/item/food3d/{s.name}.png")

def hash_s(t):
    h = 7
    for ch in t: h = (h * 131 + ord(ch)) % 2_147_483_647
    return h

# ───────────────────────────────────────────── 모델
ANG = [(0, 'x'), (0, 'z'), (22.5, 'x'), (22.5, 'z'), (-22.5, 'x'), (-22.5, 'z'), (45, 'x'), (-45, 'x')]
NORM = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}

class Model:
    def __init__(s, tex): s.el = []; s.T = tex
    def box(s, f, t, faces, rot=None, origin=None):
        """faces: {면: uv 목록 또는 영역 키 또는 (영역, fx0,fy0,fx1,fy1)}"""
        fd = {}
        for k, v in faces.items():
            if v is None: continue
            if isinstance(v, str): v = s.T.uv(v)
            elif isinstance(v, tuple): v = s.T.sub(*v)
            fd[k] = {"uv": [round(x, 4) for x in v], "texture": "#t"}
        e = {"from": [round(x, 4) for x in f], "to": [round(x, 4) for x in t], "faces": fd}
        if rot: e["rotation"] = {"origin": [round(x, 4) for x in origin], "axis": "y", "angle": rot}
        s.el.append(e)
        return e
    def cube(s, f, t, key, only=None, rot=None, origin=None):
        """한 영역을 모든 면에"""
        faces = {k: key for k in ("north", "south", "east", "west", "up", "down") if not only or k in only}
        return s.box(f, t, faces, rot, origin)
    def cyl(s, cx, cz, r, y0, y1, side=None, top=None, bot=None, v=(0, 1), sides16=True):
        """16각 기둥. side: 라벨 띠 영역 키(한 바퀴로 감김) 또는 ('tile', 키)
        top/bot: 원형 그림 영역 키(가운데가 기둥 중심) 또는 ('tile', 키). v: 띠의 세로 범위(0~1)"""
        a = r * math.tan(math.radians(11.25))
        for i, (ang, axis) in enumerate(ANG):
            hx, hz = (r, a) if axis == 'x' else (a, r)
            dy = i * 0.004                                                  # 위·아래 면이 겹쳐 깜빡이지 않게
            f = (cx - hx, y0 + dy * 0.5, cz - hz); t = (cx + hx, y1 - dy, cz + hz)
            faces = {}
            ends = ("east", "west") if axis == 'x' else ("north", "south")
            for fc in ends:
                if side is None: continue
                if isinstance(side, tuple): faces[fc] = side[1]; continue
                nx, nz = NORM[fc]
                th = math.radians(ang)                                      # 오른손 +Y 회전 (마크와 같음)
                wx, wz = nx * math.cos(th) + nz * math.sin(th), -nx * math.sin(th) + nz * math.cos(th)
                phi = math.degrees(math.atan2(wz, wx))
                col = int(round((-phi - 90) / 22.5)) % 16
                faces[fc] = (side, col / 16, v[0], (col + 1) / 16, v[1])
            for fc, src in (("up", top), ("down", bot)):
                if src is None: continue
                if isinstance(src, tuple): faces[fc] = src[1]; continue
                # 원형 그림: 영역 = 지름 2r 정사각형, 막대 크기만큼 가운데에서 잘라 냄
                faces[fc] = (src, 0.5 - hx / (2 * r), 0.5 - hz / (2 * r), 0.5 + hx / (2 * r), 0.5 + hz / (2 * r))
            s.box(f, t, faces, rot=ang if ang else None, origin=(cx, y0, cz))
    def center(s):
        P = np.array([e["from"] for e in s.el] + [e["to"] for e in s.el], float)
        lo, hi = P.min(0), P.max(0)
        d = 8 - (lo + hi) / 2
        s.shift(d)
        return hi - lo
    def floor(s):
        """블록용: 바닥 y=0, x·z 가운데 8"""
        P = np.array([e["from"] for e in s.el] + [e["to"] for e in s.el], float)
        lo, hi = P.min(0), P.max(0)
        d = np.array([8 - (lo[0] + hi[0]) / 2, -lo[1], 8 - (lo[2] + hi[2]) / 2])
        s.shift(d); return d
    def shift(s, d):
        for e in s.el:
            e["from"] = [round(v + d[i], 4) for i, v in enumerate(e["from"])]
            e["to"] = [round(v + d[i], 4) for i, v in enumerate(e["to"])]
            if "rotation" in e: e["rotation"]["origin"] = [round(v + d[i], 4) for i, v in enumerate(e["rotation"]["origin"])]

def display(size, kind="item"):
    m = max(size)
    g = min(1.25, 0.66 * 16 / m)                                            # 인벤토리 칸을 꽉 채우게
    hand = min(1.0, 0.62 * 10 / m)
    gnd = min(0.7, 0.42 * 10 / m)
    return {
        "gui": {"rotation": [28, 225, 0], "translation": [0, 0, 0], "scale": [g, g, g]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [gnd, gnd, gnd]},
        "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [g * 0.9] * 3},
        "head": {"rotation": [0, 180, 0], "translation": [0, 13, 0], "scale": [g * 0.9] * 3},
        "thirdperson_righthand": {"rotation": [70, 45, 0], "translation": [0, 2.5, 0.5], "scale": [hand * 0.85] * 3},
        "thirdperson_lefthand": {"rotation": [70, 45, 0], "translation": [0, 2.5, 0.5], "scale": [hand * 0.85] * 3},
        "firstperson_righthand": {"rotation": [0, 35, 0], "translation": [0, 2, 0], "scale": [hand] * 3},
        "firstperson_lefthand": {"rotation": [0, 35, 0], "translation": [0, 2, 0], "scale": [hand] * 3},
    }

FULL_3D = {"camp_stove", "cooking_pot", "frying_pan"}                       # 주방 도구는 인벤토리도 3D
def write(name, m, translucent=False):
    size = m.center()
    m.T.save()
    model = {"textures": {"t": f"encroach:item/food3d/{m.T.name}", "particle": f"encroach:item/food3d/{m.T.name}"},
             "elements": m.el, "display": display(size)}
    if translucent: model["render_type"] = "minecraft:translucent"
    json.dump(model, open(f"{RES}/models/item/food3d/{name}.json", "w"), indent=1)
    # 인벤토리 칸은 Farmer's Delight 느낌 16×16 그림(textures/item/<id>.png, sprites.py · sprites_world.py), 손·땅·액자는 3D
    # (2026-11-28 요청) 손에 들어도 평면 — 인벤토리 · 손 · 땅 · 액자 모두 16×16 그림 (3D 모델은 food3d 에 남겨 둠: 놓는 요리 블록 등에서 씀)
    if name not in FULL_3D and os.path.exists(f"{RES}/textures/item/{name}.png"):
        item = {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{name}"}}
    else:
        item = {"parent": f"encroach:item/food3d/{name}"}
    json.dump(item, open(f"{RES}/models/item/{name}.json", "w"), indent=2)
    return size

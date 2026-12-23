"""전기 블록 모델 도구 (12/8) — 상자(element) + 면마다 칠한 그림 영역 → 블록 모델 JSON · 그림 · 3/4 미리보기 렌더.
 모델은 북쪽(-z)을 앞으로 만들고, 블록 상태에서 y 회전으로 돌림. 그림 좌표는 마크 UV 규칙(보는 사람 기준 위 왼쪽 = (0,0))."""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
from cosframe import Tex, Face, C, dk, lt, CLEAR

RES = "/home/claude/encroach/src/main/resources/assets/encroach"

class Ext:
    """다른 모드(Create)의 그림을 그대로 가리킴 — 파일은 복사하지 않음. uv 는 면 크기만큼 (0~16 안에서 가운데 맞춤 또는 전체)"""
    def __init__(s, var, path, full=False): s.var, s.path, s.full = var, path, full
    def uv(s, f, t, face):
        if s.full: return (0, 0, 16, 16)
        w, h = fdims(f, t, face)
        if face in ("north", "south"): x0, y0 = (f[0] if face == "south" else 16 - t[0]), 16 - t[1]
        elif face in ("east", "west"): x0, y0 = (f[2] if face == "west" else 16 - t[2]), 16 - t[1]
        else: x0, y0 = f[0], f[2]
        x0, y0 = max(0, min(16 - w, x0)), max(0, min(16 - h, y0))
        return (round(x0, 3), round(y0, 3), round(x0 + w, 3), round(y0 + h, 3))
EXT_DIR = "/tmp/createtex/assets"
def ext_image(path):
    ns, p = path.split(":")
    return Image.open(f"{EXT_DIR}/{ns}/textures/{p}.png").convert("RGBA")

def fdims(f, t, face):
    dx, dy, dz = t[0] - f[0], t[1] - f[1], t[2] - f[2]
    return {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy), "up": (dx, dz), "down": (dx, dz)}[face]

class BM:
    def __init__(s, name, size=64, folder="electric"):
        s.folder = folder; s.name = name; s.T = Tex(size, size); s.els = []; s.cx = s.cy = s.rowh = 0; s.size = size; s.cutout = False; s.translucent = False; s.ext = {}; s.particle = None
    def alloc(s, w, h):
        w, h = max(1, int(math.ceil(w - 1e-6))), max(1, int(math.ceil(h - 1e-6)))
        if s.cx + w > s.size: s.cx = 0; s.cy += s.rowh; s.rowh = 0
        if s.cy + h > s.size: raise RuntimeError(f"{s.name}: 그림 칸 모자람 ({s.size})")
        x, y = s.cx, s.cy; s.cx += w; s.rowh = max(s.rowh, h)
        return x, y, w, h
    def el(s, f, t, paint, faces=("north", "south", "east", "west", "up", "down"), rot=None, shade=True, glow=False):
        """paint: 함수(Face, 면이름) · Ext(바깥 그림) 또는 {면이름: …}. glow = 어두운 곳에서도 밝게 (켜진 전구 등)"""
        fd = {}
        for face in faces:
            w, h = fdims(f, t, face)
            if w <= 0 or h <= 0: continue
            p = paint.get(face, paint.get("all")) if isinstance(paint, dict) else paint
            if p is None: continue
            if isinstance(p, Ext):
                s.ext[p.var] = p.path
                fd[face] = {"uv": list(p.uv(f, t, face)), "texture": "#" + p.var}
                continue
            x, y, pw, ph = s.alloc(w, h)
            p(Face(s.T, (x, y, pw, ph)), face)
            k = 16 / s.size
            fd[face] = {"uv": [round(x * k, 4), round(y * k, 4), round((x + w) * k, 4), round((y + h) * k, 4)], "texture": "#t"}
        if min(list(f) + list(t)) < -16 or max(list(f) + list(t)) > 32:        # 마크 모델 한계 — 넘으면 게임에서 보라·검정 깨진 모델
            raise RuntimeError(f"{s.name}: 모델 범위(-16~32) 밖 {f} {t}")
        if not fd: return                                                       # 면이 하나도 없는 상자 — 게임이 모델 전체를 못 읽음 (12/9 전등 벽걸이 사고)
        e = {"from": [round(v, 4) for v in f], "to": [round(v, 4) for v in t], "faces": fd}
        if not shade: e["shade"] = False
        if glow: e["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        if rot: e["rotation"] = {"origin": list(rot[0]), "axis": rot[1], "angle": rot[2]}
        s.els.append(e)
        return e
    def save(s, model_name=None, tex_name=None):
        n = model_name or s.name; tn = tex_name or s.name
        F = s.folder
        os.makedirs(f"{RES}/textures/block/{F}", exist_ok=True)
        s.T.save(f"{RES}/textures/block/{F}/{tn}.png")
        j = {"parent": "minecraft:block/block", "textures": {"t": f"encroach:block/{F}/{tn}", "particle": s.particle or f"encroach:block/{F}/{tn}", **s.ext}, "elements": s.els}
        if s.translucent: j["render_type"] = "minecraft:translucent"
        elif s.cutout: j["render_type"] = "minecraft:cutout"
        os.makedirs(f"{RES}/models/block/{F}", exist_ok=True)
        json.dump(j, open(f"{RES}/models/block/{F}/{n}.json", "w"), indent=1)

# ───────────────────────────────────────────── 재질 칠하기
def flat(c, border=None, hi=None):
    def p(f, face):
        f.fill(c)
        if border is not None and f.w > 2 and f.h > 2:
            for x in range(f.w): f.px(x, 0, hi or lt(c, .15)); f.px(x, f.h - 1, border)
            for y in range(f.h): f.px(0, y, hi or lt(c, .1)); f.px(f.w - 1, y, border)
    return p
def steel(c=C("8e969c")):
    def p(f, face):
        f.fill(c)
        if f.w > 3 and f.h > 3:
            for x in range(f.w): f.px(x, 0, lt(c, .2)); f.px(x, f.h - 1, dk(c, .3))
            for y in range(f.h): f.px(0, y, lt(c, .12)); f.px(f.w - 1, y, dk(c, .25))
            if f.w > 6 and f.h > 6:
                for (x, y) in ((1, 1), (f.w - 2, 1), (1, f.h - 2), (f.w - 2, f.h - 2)): f.px(x, y, dk(c, .35))
    return p
def casing(frame=C("7a5a38"), inner=C("8c8c88")):
    """Create 안데사이트 외장 느낌: 나무 테 + 안데사이트 판"""
    def p(f, face):
        f.fill(inner)
        for (x, y) in [(3, 4), (7, 9), (11, 5), (5, 12), (12, 11), (9, 2)]: f.px(x % max(1, f.w), y % max(1, f.h), dk(inner, .12))
        if f.w > 4 and f.h > 4:
            f.rect(0, 0, f.w, 2, frame); f.rect(0, f.h - 2, f.w, 2, dk(frame, .15)); f.rect(0, 0, 2, f.h, frame); f.rect(f.w - 2, 0, 2, f.h, dk(frame, .1))
            f.row(0, lt(frame, .2)); f.col(0, lt(frame, .15))
            for (x, y) in ((0, 0), (f.w - 2, 0), (0, f.h - 2), (f.w - 2, f.h - 2)): f.rect(x, y, 2, 2, C("a8a8a4"))   # 모서리 쇠
    return p
def copper(c=C("c8703a")):
    def p(f, face):
        f.fill(c)
        for y in range(0, f.h, 2): f.row(y, lt(c, .12))
        if f.w > 2: f.col(f.w - 1, dk(c, .3))
    return p
def terminal(red):
    c = C("c8302a") if red else C("2a64d0")
    def p(f, face):
        f.fill(c)
        if face == "up": f.fill(lt(c, .25)); f.px(f.w // 2, f.h // 2, C("e8e8e8"))
        else: f.row(0, lt(c, .2))
    return p
def hazard(f, face):
    f.fill(C("e8b820"))
    for y in range(f.h):
        for x in range(f.w):
            if (x + y) % 4 < 2: f.px(x, y, C("1e1e1e"))

# ───────────────────────────────────────────── 3/4 미리보기 (북쪽 앞 · 동쪽 옆 · 위)
VIEW = np.array([-1.0, -0.9, 1.0]); VIEW /= np.linalg.norm(VIEW)                 # 카메라가 바라보는 방향 (북동쪽 위에서)
RIGHT = np.cross(VIEW, [0, 1, 0]); RIGHT /= np.linalg.norm(RIGHT)
UPV = np.cross(RIGHT, VIEW)
CEN = np.array([8.0, 8.0, 8.0])
NORMALS = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}
def corners(f, t, face):
    x0, y0, z0 = f; x1, y1, z1 = t
    return {"north": [(x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)], "south": [(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)],
            "west": [(x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)], "east": [(x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)],
            "up": [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], "down": [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)]}[face]
def rot_pt(p, r):
    if not r: return np.array(p, float)
    (ox, oy, oz), ax, ang = r["origin"], r["axis"], math.radians(r["angle"])
    v = np.array(p, float) - [ox, oy, oz]; c, s = math.cos(ang), math.sin(ang)
    if ax == "x": v = [v[0], v[1] * c - v[2] * s, v[1] * s + v[2] * c]
    elif ax == "y": v = [v[0] * c + v[2] * s, v[1], -v[0] * s + v[2] * c]
    else: v = [v[0] * c - v[1] * s, v[0] * s + v[1] * c, v[2]]
    return np.array(v) + [ox, oy, oz]
def coeffs(dst, src):
    A, B = [], []
    for (x, y), (u, v) in zip(dst, src):
        A.append([x, y, 1, 0, 0, 0, -u * x, -u * y]); A.append([0, 0, 0, x, y, 1, -v * x, -v * y]); B += [u, v]
    return np.linalg.solve(np.array(A, float), np.array(B, float)).tolist()
def yrot(p, deg):
    a = math.radians(deg); x, y, z = p[0] - 8, p[1], p[2] - 8
    return np.array([x * math.cos(a) - z * math.sin(a) + 8, y, x * math.sin(a) + z * math.cos(a) + 8])
_EXT = {}
def render(models, S=14, W=40, H=40, yaw=0, light=True):
    """models: [(모델 dict, 그림 PIL, (dx,dy,dz))] — 픽셀 미리보기 (그림을 면에 원근 변환으로 붙임)"""
    img = Image.new("RGBA", (W * S, H * S), (0, 0, 0, 0))
    polys = []
    for m, tex, off in models:
        tw = tex.width
        for e in m["elements"]:
            for face, fd in e["faces"].items():
                pts = [yrot(rot_pt(p, e.get("rotation")), yaw) + off for p in corners(e["from"], e["to"], face)]
                n = -np.cross(pts[1] - pts[0], pts[3] - pts[0])
                if np.linalg.norm(n) < 1e-9: n = np.array(NORMALS[face], float)
                if np.dot(n, VIEW) >= 0: continue
                scr = [((np.dot(p - CEN, RIGHT)) * S + W * S / 2, (-np.dot(p - CEN, UPV)) * S + H * S / 2) for p in pts]
                depth = np.mean([np.dot(p, VIEW) for p in pts])
                ftex = tex
                if fd["texture"] != "#t":
                    path = m.get("textures", {}).get(fd["texture"][1:])
                    if path not in _EXT: _EXT[path] = ext_image(path)
                    ftex = _EXT[path]
                fw = ftex.width
                u0, v0, u1, v1 = [c * fw / 16 for c in fd["uv"]]
                src = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
                bright = {"up": 1.0, "north": 0.82, "south": 0.82, "east": 0.68, "west": 0.68, "down": 0.5}
                b = 1.0 if not light else max(0.5, min(1.0, 0.55 + 0.45 * float(np.dot(n / max(1e-6, np.linalg.norm(n)), -VIEW)) + (0.15 if n[1] > 0.5 else 0)))
                polys.append((depth, scr, src, ftex, b if not e.get("neoforge_data") else 1.0, e.get("shade", True), pts))
    # z-버퍼: 면마다 화면 픽셀 → 그림 좌표(원근 계수) · 깊이(평면) 계산
    Wp, Hp = img.size
    rgb = np.zeros((Hp, Wp, 4), np.uint8); zb = np.full((Hp, Wp), 1e9)
    for depth, scr, src, tex, b, sh, pts3 in polys:
        xs = [p[0] for p in scr]; ys = [p[1] for p in scr]
        bx0, by0, bx1, by1 = max(0, int(min(xs)) - 1), max(0, int(min(ys)) - 1), min(Wp, int(max(xs)) + 2), min(Hp, int(max(ys)) + 2)
        if bx1 - bx0 < 1 or by1 - by0 < 1: continue
        try: c = coeffs(scr, src)
        except np.linalg.LinAlgError: continue
        X, Y = np.meshgrid(np.arange(bx0, bx1) + 0.5, np.arange(by0, by1) + 0.5)
        den = c[6] * X + c[7] * Y + 1
        U = (c[0] * X + c[1] * Y + c[2]) / den; V = (c[3] * X + c[4] * Y + c[5]) / den
        u0, v0 = src[0]; u1, v1 = src[2]
        inside = (U >= min(u0, u1) - 1e-6) & (U <= max(u0, u1) + 1e-6) & (V >= min(v0, v1) - 1e-6) & (V <= max(v0, v1) + 1e-6)
        # 깊이: 화면 (x, y) 에서 평면 위 점의 VIEW 방향 성분 (직교 투영이라 일차식)
        A = np.array([[scr[i][0], scr[i][1], 1] for i in range(3)]); dz = np.array([np.dot(pts3[i], VIEW) for i in range(3)])
        try: pa = np.linalg.solve(A, dz)
        except np.linalg.LinAlgError: continue
        Z = pa[0] * X + pa[1] * Y + pa[2]
        ta = np.array(tex)
        ui = np.clip(np.floor(U).astype(int), 0, ta.shape[1] - 1); vi = np.clip(np.floor(V).astype(int), 0, ta.shape[0] - 1)
        col = ta[vi, ui]
        ok = inside & (col[..., 3] > 10) & (Z < zb[by0:by1, bx0:bx1] - 1e-4)
        col = col.astype(float)
        if sh and b < 0.999: col[..., :3] *= b
        sub = rgb[by0:by1, bx0:bx1]; zs = zb[by0:by1, bx0:bx1]
        sub[ok] = col[ok].clip(0, 255).astype(np.uint8); zs[ok] = Z[ok]
    img = Image.fromarray(rgb, "RGBA")
    return img

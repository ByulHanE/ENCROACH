"""오브젝트(소품 블록) 생성기 핵심: 상자 목록 → 텍스처 아틀라스 + 마인크래프트 블록 모델 JSON.
좌표는 1/16 블록 단위, 정면 = 북쪽(z 작은 쪽). D = 1 단위당 텍셀 수(2 → 바닐라의 2배 해상도).
"""
import json, math, os, random
from PIL import Image, ImageDraw

D = 2
ROOT = "/home/claude/encroach/src/main/resources/assets/encroach"
FACES = ("north", "south", "east", "west", "up", "down")


def _split_glass(m):
    """반투명 모델을 cutout(속) + translucent(유리) 로 나눔 — 셰이더에서 진열장 속이 안 보이던 문제 (요구 #181, split_glass.py)"""
    import importlib, sys
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    sg = importlib.import_module("split_glass")
    sg._cache.clear()
    return sg.split(m)


class Box:
    def __init__(s, frm, to, mat, faces=None, decal=None, rot=None, tag="", cap=True, order=0, tint=None, glow=False):
        s.f = list(frm); s.t = list(to); s.mat = mat; s.glow = glow
        s.faces = faces or FACES
        s.decal = decal or {}          # face -> fn(img, w, h, box)  (덧그림)
        s.rot = rot                    # y축 회전 각도(-45, -22.5, 0, 22.5, 45)
        s.tag = tag; s.cap = cap; s.order = order; s.tint = tint

    def size(s, face):
        dx, dy, dz = (s.t[i] - s.f[i] for i in range(3))
        return {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy), "up": (dx, dz), "down": (dx, dz)}[face]


def octagon(cx, cz, r, y0, y1, mat, decal=None, tag="", order=0):
    """y축 팔각 기둥: 직사각 두 개(0°) + 두 개(45°). 윗면·아랫면은 첫 상자만"""
    a = r * math.tan(math.radians(22.5))
    out = []
    for i, (hx, hz, rot) in enumerate(((a, r, None), (r, a, None), (a, r, 45), (r, a, 45))):
        faces = FACES if i == 0 else ("north", "south", "east", "west")
        b = Box((cx - hx, y0, cz - hz), (cx + hx, y1, cz + hz), mat, faces=faces, decal=decal if i == 0 else None, rot=rot, tag=tag, order=order)
        b.origin = (cx, y0, cz)
        out.append(b)
    return out


# ------------------------------------------------------------------ 재질 (16 단위 → D 배 텍셀)
def _rng(seed):
    return random.Random(seed)


def noise_fill(img, base, amp, seed, alpha=255):
    r = _rng(seed); px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            k = r.randint(-amp, amp)
            px[x, y] = (max(0, min(255, base[0] + k)), max(0, min(255, base[1] + k)), max(0, min(255, base[2] + k)), alpha)


def shade_edges(img, k=0.82, width=1):
    px = img.load(); w, h = img.size
    for y in range(h):
        for x in range(w):
            if x < width or y < width or x >= w - width or y >= h - width:
                r, g, b, a = px[x, y]; px[x, y] = (int(r * k), int(g * k), int(b * k), a)


def _vnoise(w, h, cell, seed):
    """부드러운 값 잡음 0..1"""
    r = _rng(seed)
    gw, gh = w // cell + 2, h // cell + 2
    g = [[r.random() for _ in range(gw)] for _ in range(gh)]
    out = [[0.0] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            fx, fy = x / cell, y / cell; ix, iy = int(fx), int(fy); tx, ty = fx - ix, fy - iy
            tx = tx * tx * (3 - 2 * tx); ty = ty * ty * (3 - 2 * ty)
            a = g[iy][ix] * (1 - tx) + g[iy][ix + 1] * tx; b = g[iy + 1][ix] * (1 - tx) + g[iy + 1][ix + 1] * tx
            out[y][x] = a * (1 - ty) + b * ty
    return out


def grime(img, seed, amount=0.06, bottom=True, col=(92, 74, 52)):
    """때: 부드러운 얼룩(아래로 갈수록 짙음) + 드문 점"""
    if amount <= 0: return
    r = _rng(seed); px = img.load(); w, h = img.size
    n = _vnoise(w, h, 5, seed)
    for y in range(h):
        hb = (0.3 + 1.0 * y / max(1, h - 1)) if bottom else 0.8
        for x in range(w):
            t = max(0.0, n[y][x] - 0.55) * 2.2 * amount * 4 * hb
            if r.random() < amount * 0.15: t = max(t, 0.35)
            t = min(0.55, t)
            if t <= 0: continue
            cr, cg, cb, a = px[x, y]
            px[x, y] = (int(cr * (1 - t) + col[0] * t), int(cg * (1 - t) + col[1] * t), int(cb * (1 - t) + col[2] * t), a)


def streaks(img, seed, col, n=3, alpha=0.35):
    """녹물 줄: 위에서 아래로 흘러내린 자국"""
    r = _rng(seed); px = img.load(); w, h = img.size
    for _ in range(n):
        x = r.randrange(w); y0 = r.randrange(max(1, h // 2)); L = r.randint(h // 4, h)
        for y in range(y0, min(h, y0 + L)):
            cr, cg, cb, a = px[x, y]
            t = alpha * (1 - (y - y0) / L)
            px[x, y] = (int(cr * (1 - t) + col[0] * t), int(cg * (1 - t) + col[1] * t), int(cb * (1 - t) + col[2] * t), a)



import numpy as _np
MAXS = 512                                # 오브젝트 텍스처 한 장 최대 크기 (블록 아틀라스 한도)
DH = 4                                   # 고해상도 재질 텍셀/단위 (덧그림은 D 기준으로 그린 뒤 확대해 합성)


def vn(w, h, cell, seed):
    """부드러운 값 잡음 -1..1 (numpy, 크기 w×h)"""
    r = _np.random.RandomState(seed & 0x7fffffff)
    gw, gh = max(2, int(w / cell) + 3), max(2, int(h / cell) + 3)
    g = (r.rand(gh, gw) * 255).astype(_np.uint8)
    im = Image.fromarray(g, "L").resize((int(gw * cell), int(gh * cell)), Image.BICUBIC)
    a = _np.asarray(im, _np.float32)[:h, :w] / 127.5 - 1
    if a.shape != (h, w): a = _np.pad(a, ((0, h - a.shape[0]), (0, w - a.shape[1])), mode="edge")
    return a


def finish(a, face, edge, seed, bw=None):
    """모서리 하이라이트·그늘 + 옆면 아래쪽 차폐(AO). a: h×w×3 float"""
    h, w = a.shape[:2]
    if bw is None: bw = max(1, min(w, h) // 10, 1)
    bw = min(bw, max(1, w // 4), max(1, h // 4))
    if edge:
        k = 1 - edge
        a[:bw] *= 1 + k * 0.9; a[:, :bw] *= 1 + k * 0.4
        a[-bw:] *= 1 - k * 1.0; a[:, -bw:] *= 1 - k * 0.7
    if face in ("north", "south", "east", "west") and h >= 4:
        y = _np.linspace(0, 1, h)[:, None, None]
        a *= 1 - 0.13 * y ** 2.2
    if face == "down": a *= 0.82
    return a


def solid(base, amp, edge=0.82, dirt=0.05, rust=None, brushed=False):
    """층 잡음(얼룩·중간·고운 결) + 모서리 마감 + 때 + (도장 금속) 모서리 벗겨짐·녹물 + (금속) 결·긁힘"""
    base = _np.array(base, _np.float32)
    def fn(w, h, face, box, seed):
        r = _np.random.RandomState(seed & 0x7fffffff)
        a = _np.ones((h, w, 3), _np.float32) * base
        lum = (vn(w, h, 7 * DH, seed) * 1.5 + vn(w, h, 2.2 * DH, seed + 1) * 0.8)[..., None]
        a += lum * amp * 1.1
        a += r.randn(h, w, 1) * amp * 0.45
        if brushed:
            row = _np.cumsum(r.randn(h) * 0.9); row -= row.mean()
            a += (row[:, None, None] * 1.2 + vn(w, h, 1.2 * DH, seed + 9)[..., None] * 3)
            for _ in range(max(1, w * h // 400)):                       # 긁힘
                x0, y0 = r.randint(0, w), r.randint(0, h); L = r.randint(3, 4 + w // 3)
                for t in range(L):
                    x, y = x0 + t, y0 + (t // 4)
                    if 0 <= x < w and 0 <= y < h: a[y, x] += 26
        a = finish(a, face, edge, seed)
        if dirt:
            n = vn(w, h, 3.5 * DH, seed + 3)
            yy = _np.linspace(0.35, 1.25, h)[:, None] if face not in ("up", "down") else 0.9
            t = _np.clip((n - 0.15) * 1.3 * dirt * 4 * yy, 0, 0.55)
            spk = r.rand(h, w) < dirt * 0.12
            t = _np.where(spk, _np.maximum(t, 0.3), t)[..., None]
            a = a * (1 - t) + _np.array((88, 72, 52), _np.float32) * t
        if rust is not None and not brushed:
            rc = _np.array(rust, _np.float32)
            ed = _np.zeros((h, w), _np.float32); e = max(1, min(w, h) // 8)
            ed[:e] = 1; ed[-e:] = 1; ed[:, :e] = 1; ed[:, -e:] = 1
            chip = (vn(w, h, 1.6 * DH, seed + 11) > 0.55) & (ed > 0)
            chip |= (vn(w, h, 1.3 * DH, seed + 12) > 0.93)
            a[chip] = a[chip] * 0.5 + rc * 0.5
            for _ in range(int(r.rand() < 0.6) * max(1, w // 24)):            # 녹물 줄
                x = r.randint(0, w); y0 = r.randint(0, max(1, h // 2)); L = r.randint(max(1, h // 4), h + 1)
                ww = 1 + (r.rand() < 0.4)
                for y in range(y0, min(h, y0 + L)):
                    t = 0.26 * (1 - (y - y0) / L)
                    a[y, x:x + ww] = a[y, x:x + ww] * (1 - t) + rc * t
        out = _np.concatenate([_np.clip(a, 0, 255), _np.full((h, w, 1), 255, _np.float32)], -1).astype(_np.uint8)
        return Image.fromarray(out, "RGBA").copy()
    fn.hires = True
    return fn


MATS = {}


def mat(name):
    def deco(fn):
        MATS[name] = fn
        return fn
    return deco


MATS.update({
    "enamel": solid((224, 222, 212), 4, 0.84, 0.05, rust=(140, 96, 52)),
    "enamel_clean": solid((230, 229, 222), 3, 0.86, 0.02),
    "steel": solid((150, 156, 162), 5, 0.8, 0.04, brushed=True),
    "steel_dark": solid((86, 90, 96), 4, 0.8, 0.04, brushed=True),
    "dark": solid((46, 48, 52), 3, 0.85, 0.02),
    "black": solid((24, 24, 26), 2, 0.9, 0.0),
    "beige": solid((198, 186, 160), 4, 0.84, 0.05),
    "gray": solid((120, 124, 130), 4, 0.82, 0.04),
    "lgray": solid((176, 178, 180), 4, 0.84, 0.04),
    "red": solid((168, 34, 30), 5, 0.8, 0.05, rust=(80, 40, 30)),
    "yellow": solid((214, 172, 30), 6, 0.8, 0.06),
    "blue_drum": solid((44, 82, 138), 5, 0.8, 0.07, rust=(130, 80, 40)),
    "olive_drum": solid((88, 98, 60), 5, 0.8, 0.07, rust=(130, 80, 40)),
    "rubber": solid((30, 30, 33), 2, 0.9, 0.0),
    "chrome": solid((196, 200, 206), 6, 0.75, 0.0, brushed=True),
    "fabric": solid((52, 56, 66), 6, 0.85, 0.03),
    "wood": solid((118, 84, 52), 6, 0.85, 0.04),
    "green": solid((40, 140, 70), 5, 0.85, 0.02),
    "white": solid((238, 238, 236), 3, 0.88, 0.03),
    "copper": solid((160, 100, 60), 6, 0.8, 0.03),
    "cardboard": solid((174, 138, 90), 7, 0.85, 0.05),
})


def glass_fn(tint=(190, 225, 235), alpha=80):
    def fn(w, h, face, box, seed):
        img = Image.new("RGBA", (w, h), tint + (alpha,))
        px = img.load(); r = _rng(seed)
        for y in range(h):
            for x in range(w):
                if (x + y * 0.6) % max(6, w // 2) < 1.5: px[x, y] = (240, 250, 255, 150)   # 반사 줄
                elif x == 0 or y == 0 or x == w - 1 or y == h - 1: px[x, y] = (160, 180, 190, 170)
                elif r.random() < 0.03: px[x, y] = (120, 110, 90, 140)                       # 먼지
        return img
    return fn


MATS["glass"] = glass_fn()
MATS["glass_dirty"] = glass_fn((170, 190, 180), 110)


def fluid_fn(base, alpha, bubbles=True):
    def fn(w, h, face, box, seed):
        img = Image.new("RGBA", (w, h))
        noise_fill(img, base, 8, seed, alpha)
        if bubbles and face != "up":
            r = _rng(seed + 1); d = ImageDraw.Draw(img)
            for _ in range(max(2, w * h // 60)):
                x = r.randrange(w); y = r.randrange(h)
                d.point((x, y), fill=(min(255, base[0] + 90), min(255, base[1] + 80), min(255, base[2] + 60), min(255, alpha + 60)))
        return img
    return fn


MATS["water"] = fluid_fn((110, 160, 215), 150)
MATS["culture"] = fluid_fn((112, 176, 70), 205)
MATS["culture_dark"] = fluid_fn((56, 88, 40), 230, False)


# ------------------------------------------------------------------ LabPBR 1.3 재질 (_s: R 매끈함, G 반사율/금속, B 다공성, A 발광 / _n: 법선 + AO + 높이)
SPEC = {  # 재질: (매끈함, 금속 여부/반사율 G)
    "enamel": (150, 10), "enamel_clean": (175, 10), "white": (140, 10), "steel": (165, 230), "steel_dark": (130, 230), "chrome": (225, 255),
    "dark": (120, 10), "black": (190, 10), "beige": (90, 10), "gray": (140, 230), "lgray": (120, 10), "red": (130, 10), "yellow": (120, 10),
    "blue_drum": (110, 230), "olive_drum": (110, 230), "rubber": (40, 10), "fabric": (30, 10), "wood": (55, 10), "green": (110, 10),
    "copper": (150, 234), "cardboard": (25, 10), "glass": (245, 10), "glass_dirty": (200, 10), "water": (250, 5), "culture": (240, 5),
    "culture_dark": (200, 5), "trashbag": (165, 10), "concrete": (35, 10), "asphalt_dark": (40, 10), "wood_pole": (40, 10), "dkgreen": (110, 230),
    "blue_box": (120, 230), "orange": (110, 10), "school_green": (60, 10), "mattress": (40, 10), "machine": (120, 230),
    "car_glass": (235, 10), "tire": (45, 10), "lamp_lit": (230, 10), "red_lit": (230, 10), "amber": (220, 10), "green_dark": (220, 10),
}
def spec_for(img, mat_name, glow):
    import numpy as np
    a = np.asarray(img.convert("RGBA"), np.float32)
    sm, g = SPEC.get(mat_name if isinstance(mat_name, str) else "", (100, 10))
    if isinstance(mat_name, str) and mat_name.startswith("paint_"): sm, g = 125, 10
    if isinstance(mat_name, str) and mat_name.startswith("goods"): sm, g = 90, 10
    lum = a[..., :3].mean(-1)
    base = np.median(lum) + 1
    rough = np.clip(lum / base, 0.55, 1.05)                         # 어두운 때·녹은 덜 매끈함
    R = np.clip(sm * rough, 0, 255)
    G = np.full(lum.shape, g, np.float32)
    rusty = (a[..., 0] > a[..., 2] + 40) & (a[..., 1] < a[..., 0] * 0.75) & (g >= 230)
    G[rusty] = 10; R[rusty] = 30                                      # 녹 = 비금속·거칢
    B = np.zeros(lum.shape, np.float32)
    A = np.full(lum.shape, 255, np.float32)
    if glow:
        mx = a[..., :3].max(-1)
        e = np.clip((mx - 110) * 1.6, 0, 254)
        A = np.where(e > 8, e, 255)
    out = np.stack([R, G, B, np.where(a[..., 3] > 0, A, 255)], -1).astype(np.uint8)
    return Image.fromarray(out, "RGBA")
def normal_for(img, strength=1.6):
    import numpy as np
    a = np.asarray(img.convert("RGBA"), np.float32)
    h = a[..., :3].mean(-1) / 255.0
    gx = np.zeros_like(h); gy = np.zeros_like(h)
    gx[:, 1:-1] = (h[:, 2:] - h[:, :-2]) * 0.5; gy[1:-1, :] = (h[2:, :] - h[:-2, :]) * 0.5
    nx = -gx * strength; ny = -gy * strength; nz = np.ones_like(h)
    L = np.sqrt(nx * nx + ny * ny + nz * nz); nx /= L; ny /= L
    out = np.stack([(nx * 0.5 + 0.5) * 255, (ny * 0.5 + 0.5) * 255, np.full_like(h, 255), np.full_like(h, 255)], -1).astype(np.uint8)
    return Image.fromarray(out, "RGBA")


# ------------------------------------------------------------------ 아틀라스·모델
def build(name, boxes, variant_paint=None, render="", seed=0, tall=False, display=None, write=True, yrange=(-16, 48)):
    """상자 목록을 텍스처 아틀라스에 굽고 모델(들)을 씀. tall=True 면 y 16 에서 잘라 _lower/_upper 모델.
    variant_paint: {접미사: dict(mat 재정의 / decal 재정의)} → 같은 아틀라스 배치로 텍스처만 다른 변형"""
    boxes = sorted(boxes, key=lambda b: b.order)     # 반투명(order 큰 것)은 뒤에
    # 1) 면 크기 모으기
    rects = []
    for bi, b in enumerate(boxes):
        for face in b.faces:
            if face in ("up", "down") and not b.cap: continue
            u, v = b.size(face)
            w = max(1, int(round(u * DH))); h = max(1, int(round(v * DH)))
            rects.append((bi, face, w, h))
    # 2) 선반 채우기
    S = 32
    while True:
        place = {}; x = y = rowh = 0; ok = True
        for bi, face, w, h in sorted(rects, key=lambda r: -r[3]):
            if w > S: ok = False; break
            if x + w > S: x = 0; y += rowh; rowh = 0
            if y + h > S: ok = False; break
            place[(bi, face)] = (x, y, w, h); x += w; rowh = max(rowh, h)
        if ok: break
        S *= 2
    variants = {"": {}}
    if variant_paint: variants.update(variant_paint)
    texnames = {}
    for suf, over in variants.items():
        atlas = Image.new("RGBA", (S, S), (0, 0, 0, 0))
        satlas = Image.new("RGBA", (S, S), (0, 0, 0, 255))
        natlas = Image.new("RGBA", (S, S), (128, 128, 255, 255))
        for (bi, face), (x, y, w, h) in place.items():
            b = boxes[bi]
            m = over.get("mat", {}).get(b.tag, b.mat) if b.tag else b.mat
            fn = MATS[m] if isinstance(m, str) else m
            sd = seed + bi * 31 + FACES.index(face) * 7 + len(name)
            u, v = b.size(face)
            w2 = max(1, int(round(u * D))); h2 = max(1, int(round(v * D)))
            dec = b.decal
            if b.tag and b.tag in over.get("decal", {}): dec = over["decal"][b.tag]
            hires = getattr(fn, "hires", False)
            img = fn(w, h, face, b, sd) if hires else fn(w2, h2, face, b, sd).resize((w, h), Image.NEAREST)
            if face in dec:                                                  # 덧그림: 저해상도 바탕에 그린 뒤 바뀐 픽셀만 확대해 합성
                lo = fn(w2, h2, face, b, sd)
                layer = Image.new("RGBA", lo.size, (0, 0, 0, 0))                # 덧그림은 투명 층에 그려 바탕 위에 겹침 (반투명 선이 구멍이 되지 않게)
                dec[face](layer, w2, h2, b)
                mask = (_np.array(layer)[..., 3] > 0).astype(_np.uint8) * 255
                lo = Image.alpha_composite(lo.convert("RGBA"), layer)
                up = lo.resize((w, h), Image.NEAREST); mk = Image.fromarray(mask, "L").resize((w, h), Image.NEAREST)
                img.paste(up, (0, 0), mk)
            atlas.paste(img, (x, y))
            glow = b.glow
            if b.tag and b.tag in over.get("glow", {}): glow = over["glow"][b.tag]
            if isinstance(glow, (set, tuple, list)): glow = face in glow
            satlas.paste(spec_for(img, m if isinstance(m, str) else "", glow), (x, y))
            natlas.paste(normal_for(img), (x, y))
        tex = f"prop/{name}{suf}"
        texnames[suf] = tex
        if write:
            os.makedirs(f"{ROOT}/textures/block/prop", exist_ok=True)
            if S > MAXS:                                                     # 블록 아틀라스가 넘치지 않게 (넘치면 게임이 켜지다 꺼짐): 한 장 최대 MAXS
                atlas = atlas.resize((MAXS, MAXS), Image.LANCZOS); satlas = satlas.resize((MAXS, MAXS), Image.LANCZOS); natlas = natlas.resize((MAXS, MAXS), Image.LANCZOS)
            atlas.save(f"{ROOT}/textures/block/{tex}.png", optimize=True)
            satlas.save(f"{ROOT}/textures/block/{tex}_s.png", optimize=True)                 # LabPBR (셰이더: BSL·Complementary·Insanity) — 블록 아틀라스에선 빠짐 (assets/minecraft/atlases/blocks.json)
            natlas.save(f"{ROOT}/textures/block/{tex}_n.png", optimize=True)
    # 3) 요소
    def element(b, f, t, crop=None):
        e = {"from": [round(v, 4) for v in f], "to": [round(v, 4) for v in t], "faces": {}}
        if b.rot:
            o = getattr(b, "origin", ((f[0] + t[0]) / 2, f[1], (f[2] + t[2]) / 2))
            e["rotation"] = {"angle": b.rot, "axis": "y", "origin": [round(o[0], 4), round(o[1], 4) if crop is None else round(o[1] - crop, 4), round(o[2], 4)]}
        return e

    def uv_of(px, py, pw, ph):
        k = 16.0 / S
        return [round(px * k, 4), round(py * k, 4), round((px + pw) * k, 4), round((py + ph) * k, 4)]

    def elements(ylo, yhi, shift):
        out = []
        for bi, b in enumerate(boxes):
            f0, t0 = b.f[1], b.t[1]
            lo, hi = max(f0, ylo), min(t0, yhi)
            if hi - lo <= 1e-6: continue
            f = [b.f[0], lo - shift, b.f[2]]; t = [b.t[0], hi - shift, b.t[2]]
            e = element(b, f, t, shift)
            for face in b.faces:
                if face in ("up", "down") and not b.cap: continue
                if face == "up" and hi < t0 - 1e-6: continue
                if face == "down" and lo > f0 + 1e-6: continue
                x, y, w, h = place[(bi, face)]
                if face in ("up", "down"):
                    e["faces"][face] = {"uv": uv_of(x, y, w, h), "texture": "#t"}
                else:
                    H = t0 - f0
                    top = (t0 - hi) / H; bot = (t0 - lo) / H     # 세로 비율 (위 = 0)
                    e["faces"][face] = {"uv": uv_of(x, y + top * h, w, (bot - top) * h), "texture": "#t"}
                if b.tint: e["faces"][face]["tintindex"] = 0          # 블록 색 처리기로 칠함 (컨테이너 색 등)
            if e["faces"]: out.append(e)
        return out

    models = {}
    for suf, tex in texnames.items():
        base = {"parent": "minecraft:block/block", "textures": {"t": f"encroach:block/{tex}", "particle": f"encroach:block/{tex}"}}
        if render: base["render_type"] = render
        if tall:
            for part, (lo, hi, sh) in {"lower": (-16, 16, 0), "upper": (16, 48, 16)}.items():
                m = dict(base); m["elements"] = elements(lo, hi, sh)
                models[f"{name}{suf}_{part}"] = m
        else:
            m = dict(base); m["elements"] = elements(yrange[0], yrange[1], 0)
            models[f"{name}{suf}"] = m
        # 아이템 모델(전체 높이)
        if suf == "":
            it = {"parent": "minecraft:block/block", "textures": base["textures"], "elements": elements(yrange[0], yrange[1], 0)}
            if render: it["render_type"] = render
            it["display"] = display or default_display(boxes)
            models["__item__"] = it
    if write:
        os.makedirs(f"{ROOT}/models/block/prop", exist_ok=True)
        for k, m in models.items():
            if k == "__item__":
                json.dump(m, open(f"{ROOT}/models/item/{name}.json", "w"), indent=1)
            else:
                json.dump(_split_glass(m), open(f"{ROOT}/models/block/prop/{k}.json", "w"), indent=1)
    return models, S


def default_display(boxes):
    top = max(b.t[1] for b in boxes); bot = min(b.f[1] for b in boxes)
    h = (top - bot) / 16.0
    g = 0.625 / max(1.0, h * 0.95)
    gy = -(h - 1) * 16 * g * 0.5 if h > 1 else 0
    return {
        "gui": {"rotation": [30, 225, 0], "translation": [0, round(gy, 2), 0], "scale": [round(g, 3)] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25] * 3},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [round(0.5 / max(1, h), 3)] * 3},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [round(0.375 / max(1, h), 3)] * 3},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [round(0.4 / max(1, h), 3)] * 3},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [round(0.4 / max(1, h), 3)] * 3},
    }


def shapes(boxes, tall):
    """충돌 모양(정면 북쪽): 회전 요소는 외곽 사각형으로. 반환 {"": [...]} 또는 {"lower": [...], "upper": [...]}"""
    def bb(b):
        if not b.rot: return [b.f[0], b.f[1], b.f[2], b.t[0], b.t[1], b.t[2]]
        o = getattr(b, "origin", ((b.f[0] + b.t[0]) / 2, 0, (b.f[2] + b.t[2]) / 2))
        a = math.radians(b.rot); c, s = math.cos(a), math.sin(a)
        pts = [(x, z) for x in (b.f[0], b.t[0]) for z in (b.f[2], b.t[2])]
        rp = [((x - o[0]) * c + (z - o[2]) * s + o[0], -(x - o[0]) * s + (z - o[2]) * c + o[2]) for x, z in pts]
        xs = [p[0] for p in rp]; zs = [p[1] for p in rp]
        return [min(xs), b.f[1], min(zs), max(xs), b.t[1], max(zs)]
    raw = [bb(b) for b in boxes if b.order < 5]       # 유리·액체 같은 안쪽 상자 제외 안 함(order 5 이상 = 장식 전용)
    def clamp(v): return max(0.0, min(16.0, round(v, 2)))
    if not tall:
        return {"": [[clamp(v) for v in r] for r in raw if r[4] - r[1] > 0.3 or True]}
    lo, up = [], []
    for r in raw:
        if r[1] < 16: lo.append([clamp(r[0]), clamp(r[1]), clamp(r[2]), clamp(r[3]), clamp(min(r[4], 16)), clamp(r[5])])
        if r[4] > 16: up.append([clamp(r[0]), clamp(max(r[1], 16) - 16), clamp(r[2]), clamp(r[3]), clamp(r[4] - 16), clamp(r[5])])
    return {"lower": lo, "upper": up}


# ------------------------------------------------------------------ 여러 칸 오브젝트 (차량·신호등·버스 정류장 등)
def _face_axes(face):
    """면 그림의 (u 축, u 방향, v 축, v 방향): 축 0=x 1=y 2=z, 방향 +1 = 좌표 증가 쪽이 그림 오른쪽/아래"""
    return {"north": (0, -1, 1, -1), "south": (0, 1, 1, -1), "east": (2, -1, 1, -1), "west": (2, 1, 1, -1),
            "up": (0, 1, 2, 1), "down": (0, 1, 2, -1)}[face]


def build_multi(name, boxes, size, render="", seed=0, variants=None, write=True):
    """size = (w, h, d) 칸. 정면 북쪽 기준 칸 (i, j, k) = (x, y, z) 방향. 부품 번호 = i + w*(j + h*k).
    빈 칸(요소 없음)은 부품 목록에서 빠짐 → 반환값 parts = [(번호, i, j, k)] 와 부품별 충돌 상자"""
    W, Hh, Dd = size
    models, S = build(name + "__full", boxes, variants, render, seed=seed, write=False, yrange=(-1e9, 1e9))
    # build() 가 아틀라스 배치를 다시 하도록 같은 정렬로 다시 계산 (place 재현)
    boxes_sorted = sorted(boxes, key=lambda b: b.order)
    full = models[name + "__full"]
    # 요소 i 는 boxes_sorted 의 상자와 1:1 (y 범위 전체라 잘리지 않음)
    elems = full["elements"]
    out_models = {}; parts = []; shapes_by = {}
    for k in range(Dd):
        for j in range(Hh):
            for i in range(W):
                lo = (16 * i, 16 * j, 16 * k); hi = (16 * i + 16, 16 * j + 16, 16 * k + 16)
                el_out = []; sh = []
                for b, e in zip(boxes_sorted, elems):
                    f = e["from"]; t = e["to"]
                    if b.rot:                                                       # y축 회전 상자: x·z 는 중심 칸에, y 는 칸마다 잘라 넣음 (모델 범위 -16..32 를 넘지 않게)
                        c = [(f[a] + t[a]) / 2 for a in range(3)]
                        if not (lo[0] <= c[0] < hi[0] and lo[2] <= c[2] < hi[2]): continue
                        y0, y1 = max(f[1], lo[1]), min(t[1], hi[1])
                        if y1 - y0 <= 1e-6: continue
                        ne = json.loads(json.dumps(e))
                        ne["from"] = [round(f[0] - lo[0], 4), round(y0 - lo[1], 4), round(f[2] - lo[2], 4)]
                        ne["to"] = [round(t[0] - lo[0], 4), round(y1 - lo[1], 4), round(t[2] - lo[2], 4)]
                        o = e["rotation"]["origin"]; ne["rotation"]["origin"] = [round(o[0] - lo[0], 4), round(o[1] - lo[1], 4), round(o[2] - lo[2], 4)]
                        L = t[1] - f[1]
                        for face in list(ne["faces"].keys()):
                            if face == "down" and y0 > f[1] + 1e-6 or face == "up" and y1 < t[1] - 1e-6: del ne["faces"][face]; continue
                            if face in ("up", "down"): continue
                            u0, v0, u1, v1 = e["faces"][face]["uv"]
                            p0, p1 = (t[1] - y1) / L, (t[1] - y0) / L                    # 옆면 v 는 위→아래
                            ne["faces"][face]["uv"] = [u0, round(v0 + (v1 - v0) * p0, 4), u1, round(v0 + (v1 - v0) * p1, 4)]
                        if ne["faces"]: el_out.append(ne)
                        continue
                    cf = [max(f[a], lo[a]) for a in range(3)]; ct = [min(t[a], hi[a]) for a in range(3)]
                    if any(ct[a] - cf[a] <= 1e-6 for a in range(3)): continue
                    ne = {"from": [round(cf[a] - lo[a], 4) for a in range(3)], "to": [round(ct[a] - lo[a], 4) for a in range(3)], "faces": {}}
                    for face, fd in e["faces"].items():
                        ua, ud, va, vd = _face_axes(face)
                        # 이 면이 잘린 상자의 바깥면인지 (원래 상자 경계에 있어야 그림)
                        if face == "north" and cf[2] > f[2] + 1e-6: continue
                        if face == "south" and ct[2] < t[2] - 1e-6: continue
                        if face == "west" and cf[0] > f[0] + 1e-6: continue
                        if face == "east" and ct[0] < t[0] - 1e-6: continue
                        if face == "down" and cf[1] > f[1] + 1e-6: continue
                        if face == "up" and ct[1] < t[1] - 1e-6: continue
                        u0, v0, u1, v1 = fd["uv"]
                        def frac(axis, d, a0, a1):
                            L = t[axis] - f[axis]
                            if L <= 0: return 0, 1
                            p0 = (a0 - f[axis]) / L; p1 = (a1 - f[axis]) / L
                            return (p0, p1) if d > 0 else (1 - p1, 1 - p0)
                        fu0, fu1 = frac(ua, ud, cf[ua], ct[ua]); fv0, fv1 = frac(va, vd, cf[va], ct[va])
                        ne["faces"][face] = {"uv": [round(u0 + (u1 - u0) * fu0, 4), round(v0 + (v1 - v0) * fv0, 4),
                                                    round(u0 + (u1 - u0) * fu1, 4), round(v0 + (v1 - v0) * fv1, 4)], "texture": "#t"}
                        if "tintindex" in fd: ne["faces"][face]["tintindex"] = fd["tintindex"]
                    if ne["faces"]: el_out.append(ne)
                    if b.order < 5 and not getattr(b, "nocoll", False):
                        sh.append([round(v, 2) for v in ne["from"] + ne["to"]])
                if not el_out: continue
                idx = i + W * (j + Hh * k)
                parts.append((idx, i, j, k)); shapes_by[idx] = sh
                for suf in (variants or {}).keys() | {""}:
                    tex = f"encroach:block/prop/{name}{suf}"
                    m = {"parent": "minecraft:block/block", "textures": {"t": tex, "particle": tex}, "elements": el_out}
                    if render: m["render_type"] = render
                    out_models[f"{name}{suf}_p{idx}"] = m
    # 텍스처 (이름 바꿔 저장) + 아이템 모델(축소)
    if write:
        os.makedirs(f"{ROOT}/models/block/prop", exist_ok=True)
        for suf in (variants or {}).keys() | {""}:
            src = f"{ROOT}/textures/block/prop/{name}__full{suf}.png"
        build(name, boxes, variants, render, seed=seed, write=True, yrange=(-1e9, 1e9))   # 텍스처 + (사용 안 하는) 단일 모델
        for k2, m in out_models.items():
            json.dump(_split_glass(m), open(f"{ROOT}/models/block/prop/{k2}.json", "w"), indent=1)
        # 아이템 모델: 전체를 48 안에 들어오게 줄임
        it = json.loads(json.dumps(models["__item__"]))
        dims = [max(e["to"][a] for e in it["elements"]) - min(e["from"][a] for e in it["elements"]) for a in range(3)]
        mins = [min(e["from"][a] for e in it["elements"]) for a in range(3)]
        sc = min(1.0, 46.0 / max(dims))
        for e in it["elements"]:
            for key in ("from", "to"):
                e[key] = [round(-15 + (e[key][a] - mins[a]) * sc + ((46 - dims[a] * sc) / 2 if a != 1 else 0), 3) for a in range(3)]
            if "rotation" in e:
                o = e["rotation"]["origin"]; e["rotation"]["origin"] = [round(-15 + (o[a] - mins[a]) * sc + ((46 - dims[a] * sc) / 2 if a != 1 else 0), 3) for a in range(3)]
        it["textures"] = {"t": f"encroach:block/prop/{name}", "particle": f"encroach:block/prop/{name}"}
        it["display"] = {"gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.36, 0.36, 0.36]},
                         "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.15] * 3},
                         "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.3] * 3},
                         "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.2] * 3},
                         "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.22] * 3},
                         "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.22] * 3}}
        json.dump(it, open(f"{ROOT}/models/item/{name}.json", "w"), indent=1)
        p = f"{ROOT}/models/block/prop/{name}.json"
        if os.path.exists(p): os.remove(p)
    return parts, shapes_by, S

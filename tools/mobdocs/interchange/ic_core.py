"""인터체인지(ULTRA 몰) 오브젝트 제작 공통 (12/13 · 도면 v6 7장 목록).
좌표 = 블록 모델 그대로: 1칸 = 16px, x 동(+) · y 위(+) · z 남(+). 정면 = 북(-z, z=0 쪽). 크기 '가로×세로×높이' = x × z × y 칸.
상자 Box(name, f, t, mat) — mat: 재질 함수 fn(w, h, face, R) → w×h 그림 (1px = 모델 1px, 마크 기본 도트 밀도).
면 그림 방향: 그림 왼쪽 위 = 바깥에서 그 면을 봤을 때 왼쪽 위 (마크 UV 와 같음).
"""
import math, random, os
import numpy as np
from PIL import Image, ImageDraw, ImageFont

FACES = ("north", "south", "west", "east", "up", "down")

def C(h): h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def cl(v): return max(0, min(255, int(v)))
def mix(a, b, t): return tuple(cl(a[i] + (b[i] - a[i]) * t) for i in range(3))
def shade(c, k): return tuple(cl(v * k) for v in c)

def font(sz, bold=True):
    return ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-%s.ttc" % ("Bold" if bold else "Regular"), sz, index=1)

# ------------------------------------------------------------------ 재질
def _noise(w, h, R, base, k):
    a = np.zeros((h, w, 3), np.float32); a[:] = base
    a += np.array([[R.uniform(-k, k) for _ in range(w)] for _ in range(h)])[:, :, None]
    return a

def _img(a, alpha=255):
    a = np.clip(a, 0, 255).astype(np.uint8)
    im = Image.fromarray(a, 'RGB').convert('RGBA')
    if alpha != 255: im.putalpha(alpha)
    return im

def flat(col, k=6, alpha=255):
    """민무늬 + 아주 옅은 도트 흔들림"""
    def fn(w, h, face, R): return _img(_noise(w, h, R, col, k), alpha)
    return fn

def paint(col, wear=0.08, rust=None, k=7):
    """칠한 철판: 도트 흔들림 + 긁힘(밝은 점) + 군데군데 녹 · 때"""
    rust = rust or (122, 70, 40)
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k)
        for _ in range(int(w * h * wear * 0.05)):
            x, y = R.randrange(w), R.randrange(h); a[y, x] = mix(col, (200, 200, 196), 0.22)
        for _ in range(int(w * h * wear * 0.08)):
            x, y = R.randrange(w), R.randrange(h); a[y, x] = mix(col, rust, R.uniform(0.4, 0.9))
        if h > 3 and face not in ("up", "down"):                         # 아래쪽 때
            for x in range(w):
                for y in range(h - max(1, h // 8), h): a[y, x] *= 0.86
        return _img(a)
    return fn

def metal(col=(150, 152, 155), k=10, brushed=True):
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k * 0.5)
        if brushed:
            for y in range(h): a[y] += R.uniform(-k, k)
        return _img(a)
    return fn

def rusty(col=(118, 74, 46), k=14):
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k)
        for _ in range(w * h // 10):
            x, y = R.randrange(w), R.randrange(h); a[y, x] = mix(col, (70, 40, 24), R.random())
        for _ in range(w * h // 18):
            x, y = R.randrange(w), R.randrange(h); a[y, x] = mix(col, (170, 96, 50), R.random())
        return _img(a)
    return fn

def concrete(col=(150, 150, 146), k=9):
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k)
        for _ in range(w * h // 25):
            x, y = R.randrange(w), R.randrange(h); a[y, x] *= R.uniform(0.75, 0.9)
        return _img(a)
    return fn

def wood(col=(150, 112, 70), k=8, along='x'):
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k * 0.5)
        horiz = (along == 'x' and face in ('north', 'south', 'up', 'down')) or (along == 'z' and face in ('west', 'east', 'up', 'down') and False) or along == 'h'
        if along == 'y': horiz = False
        n = h if horiz else w
        for i in range(n):
            d = R.uniform(-k, k) + (-14 if R.random() < 0.12 else 0)
            if horiz: a[i] += d
            else: a[:, i] += d
        return _img(a)
    return fn

def cardboard(col=(176, 136, 88)):
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, 6)
        if face in ('up',) and w > 4: a[:, w // 2] = shade(col, 0.7)            # 테이프 자리
        if face in ('north', 'south', 'west', 'east') and h > 6:
            a[h // 2 - 1:h // 2 + 1, max(0, w // 2 - 3):w // 2 + 3] = (230, 220, 200)   # 라벨
        return _img(a)
    return fn

def fabric(col, k=8):
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k)
        for y in range(0, h, 2): a[y] *= 0.95
        return _img(a)
    return fn

def glass(tint=(170, 210, 220), alpha=96, frame=None):
    """유리 (반투명 · 셰이더 투과) — 가장자리 1px 진하게, 사선 반사 한 줄"""
    def fn(w, h, face, R):
        a = np.zeros((h, w, 4), np.float32); a[:, :, :3] = tint; a[:, :, 3] = alpha
        for i in range(min(w, h)):
            x, y = i + w // 3, i
            if 0 <= x < w and 0 <= y < h: a[y, x, :3] = (235, 245, 250); a[y, x, 3] = alpha + 70
        if frame:
            a[0, :, :3] = frame; a[-1, :, :3] = frame; a[:, 0, :3] = frame; a[:, -1, :3] = frame
            a[0, :, 3] = a[-1, :, 3] = a[:, 0, 3] = a[:, -1, 3] = 255
        return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')
    fn.translucent = True
    return fn

def glow(col, k=8):
    """빛나는 면 (네온 · 표시등 · 장식) — 가운데 밝게 · 굽기에서 스스로 빛남(block_light 15)"""
    def fn(w, h, face, R):
        a = _noise(w, h, R, col, k)
        for y in range(h):
            for x in range(w):
                d = min(x, y, w - 1 - x, h - 1 - y)
                if d >= 1: a[y, x] = mix(col, (255, 255, 240), 0.35)
        return _img(a)
    fn.emissive = True
    return fn

# ---- 장식 (재질 위에 덧그림)
def ribs(mat, step=3, axis='v', dark=0.78, faces=('north', 'south', 'west', 'east')):
    """골판 (컨테이너 벽 · 셔터): step 마다 어두운 줄"""
    def fn(w, h, face, R):
        im = mat(w, h, face, R)
        if face in faces:
            px = im.load()
            n = w if axis == 'v' else h
            for i in range(0, n, step):
                for j in range(h if axis == 'v' else w):
                    x, y = (i, j) if axis == 'v' else (j, i)
                    c = px[x, y]; px[x, y] = (cl(c[0] * dark), cl(c[1] * dark), cl(c[2] * dark), c[3])
        return im
    fn.emissive = getattr(mat, 'emissive', False); fn.translucent = getattr(mat, 'translucent', False)
    return fn

def edged(mat, col, faces=FACES, width=1):
    def fn(w, h, face, R):
        im = mat(w, h, face, R)
        if face in faces and w > 2 and h > 2:
            d = ImageDraw.Draw(im); d.rectangle((0, 0, w - 1, h - 1), outline=col + (255,), width=width)
        return im
    fn.emissive = getattr(mat, 'emissive', False); fn.translucent = getattr(mat, 'translucent', False)
    return fn

def deco(mat, painter):
    """painter(img, w, h, face, R) 로 마음대로 덧그림"""
    def fn(w, h, face, R):
        im = mat(w, h, face, R)
        try: painter(im, w, h, face, R)
        except (IndexError, ValueError, ZeroDivisionError): pass         # 아주 작은 면은 덧그림 생략
        return im
    fn.emissive = getattr(mat, 'emissive', False); fn.translucent = getattr(mat, 'translucent', False)
    return fn

def per_face(default, **faces):
    def fn(w, h, face, R): return (faces.get(face) or default)(w, h, face, R)
    fn.emissive = getattr(default, 'emissive', False) and all(getattr(v, 'emissive', False) for v in faces.values())
    fn.translucent = getattr(default, 'translucent', False) or any(getattr(v, 'translucent', False) for v in faces.values())
    return fn

def text_on(im, txt, col, box=None, size=None):
    """작은 면에 글씨 (도트로 보이게 작게 그려서 NEAREST 확대 없이)"""
    w, h = im.size
    x0, y0, x1, y1 = box or (0, 0, w, h)
    sz = size or max(5, int((y1 - y0) * 0.9))
    f = font(sz)
    tw = f.getlength(txt)
    if tw > (x1 - x0) and size is None:
        sz = max(5, int(sz * (x1 - x0) / tw)); f = font(sz); tw = f.getlength(txt)
    ImageDraw.Draw(im).text((x0 + (x1 - x0 - tw) / 2, y0 + (y1 - y0 - sz) / 2 - sz * 0.15), txt, font=f, fill=col + (255,))

# ------------------------------------------------------------------ 모델
class Model:
    def __init__(s, key, title, size, note='', seed=1):
        s.key, s.title, s.size, s.note = key, title, size, note       # size = (가로 x, 세로 z, 높이 y) 칸
        s.boxes = []; s.seed = seed
    def box(s, name, f, t, mat):
        f = [float(v) for v in f]; t = [float(v) for v in t]
        lo = [min(f[i], t[i]) for i in range(3)]; hi = [max(f[i], t[i]) for i in range(3)]
        if min(hi[i] - lo[i] for i in range(3)) <= 0.01: return
        s.boxes.append((name, lo, hi, mat))
    def bounds(s):
        lo = [min(b[1][i] for b in s.boxes) for i in range(3)]; hi = [max(b[2][i] for b in s.boxes) for i in range(3)]
        return lo, hi
    # 편의: 기둥(사각 관) · 원통 근사(팔각 단면 3상자) · 줄 따라 반복
    def post(s, name, x, z, y0, y1, r, mat):
        s.box(name, (x - r, y0, z - r), (x + r, y1, z + r), mat)
    def cyl_y(s, name, cx, cz, y0, y1, r, mat):
        """세로 원통 (팔각 근사)"""
        k = r * 0.42
        s.box(name + '_a', (cx - r, y0, cz - k), (cx + r, y1, cz + k), mat)
        s.box(name + '_b', (cx - k, y0, cz - r), (cx + k, y1, cz + r), mat)
        s.box(name + '_c', (cx - r * 0.72, y0, cz - r * 0.72), (cx + r * 0.72, y1, cz + r * 0.72), mat)
    def cyl_x(s, name, x0, x1, cy, cz, r, mat):
        k = r * 0.42
        s.box(name + '_a', (x0, cy - r, cz - k), (x1, cy + r, cz + k), mat)
        s.box(name + '_b', (x0, cy - k, cz - r), (x1, cy + k, cz + r), mat)
        s.box(name + '_c', (x0, cy - r * 0.72, cz - r * 0.72), (x1, cy + r * 0.72, cz + r * 0.72), mat)
    def cyl_z(s, name, z0, z1, cx, cy, r, mat):
        k = r * 0.42
        s.box(name + '_a', (cx - r, cy - k, z0), (cx + r, cy + k, z1), mat)
        s.box(name + '_b', (cx - k, cy - r, z0), (cx + k, cy + r, z1), mat)
        s.box(name + '_c', (cx - r * 0.72, cy - r * 0.72, z0), (cx + r * 0.72, cy + r * 0.72, z1), mat)

# ------------------------------------------------------------------ 그림 (미리보기)
def _rot(yaw, pitch):
    a, b = math.radians(yaw), math.radians(-pitch)
    Ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    Rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    return Rx @ Ry

def face_geom(lo, hi):
    """면마다 (그림 왼쪽 위 꼭짓점 O, 그림 가로 방향 U, 그림 세로(아래) 방향 V, 바깥 법선)"""
    x0, y0, z0 = lo; x1, y1, z1 = hi
    return {
        "north": (np.array([x1, y1, z0]), np.array([x0 - x1, 0, 0]), np.array([0, y0 - y1, 0]), np.array([0, 0, -1])),
        "south": (np.array([x0, y1, z1]), np.array([x1 - x0, 0, 0]), np.array([0, y0 - y1, 0]), np.array([0, 0, 1])),
        "west": (np.array([x0, y1, z0]), np.array([0, 0, z1 - z0]), np.array([0, y0 - y1, 0]), np.array([-1, 0, 0])),
        "east": (np.array([x1, y1, z1]), np.array([0, 0, z0 - z1]), np.array([0, y0 - y1, 0]), np.array([1, 0, 0])),
        "up": (np.array([x0, y1, z0]), np.array([x1 - x0, 0, 0]), np.array([0, 0, z1 - z0]), np.array([0, 1, 0])),
        "down": (np.array([x0, y0, z1]), np.array([x1 - x0, 0, 0]), np.array([0, 0, z0 - z1]), np.array([0, -1, 0])),
    }

def face_px(lo, hi, face):
    w = hi[0] - lo[0]; h = hi[1] - lo[1]; d = hi[2] - lo[2]
    return {"north": (w, h), "south": (w, h), "west": (d, h), "east": (d, h), "up": (w, d), "down": (w, d)}[face]

LIGHT = {"up": 1.0, "north": 0.86, "south": 0.72, "west": 0.8, "east": 0.68, "down": 0.55}

def textures(m):
    """상자 · 면마다 그림 (같은 모델은 늘 같은 그림)"""
    R = random.Random(m.seed); out = []
    ts = getattr(m, 'texscale', 1.0)                                      # 아주 큰 것은 텍스처 밀도를 줄임 (블록 아틀라스 크기)
    for name, lo, hi, mat in m.boxes:
        fx = {}
        for f in FACES:
            w, h = face_px(lo, hi, f)
            fx[f] = mat(max(1, int(round(w * ts))), max(1, int(round(h * ts))), f, R)
        out.append(fx)
    return out

def render(m, yaw=-35, pitch=28, scale=None, W=None, H=None, tex=None, bg=None):
    tex = tex or textures(m)
    M = _rot(yaw, pitch)
    lo, hi = m.bounds()
    corners = np.array([[x, y, z] for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])])
    P = corners @ M.T
    span = max(P[:, 0].max() - P[:, 0].min(), P[:, 1].max() - P[:, 1].min())
    if scale is None: scale = min(6.0, (min(W or 420, H or 420) - 30) / max(span, 1))
    W = W or int((P[:, 0].max() - P[:, 0].min()) * scale + 30); H = H or int((P[:, 1].max() - P[:, 1].min()) * scale + 30)
    cx = (P[:, 0].max() + P[:, 0].min()) / 2; cy = (P[:, 1].max() + P[:, 1].min()) / 2
    def scr(p): q = M @ p; return (W / 2 - (q[0] - cx) * scale, H / 2 - (q[1] - cy) * scale, q[2])   # 화면 x 는 -x' (오른손 좌표: 거울상 방지)
    img = Image.new("RGBA", (W, H), bg or (0, 0, 0, 0))
    view = M.T @ np.array([0, 0, 1.0])                        # 화면 안쪽 방향 (세계 좌표)
    polys = []
    for (name, lo_, hi_, mat), fx in zip(m.boxes, tex):
        for f, (O, U, V, N) in face_geom(lo_, hi_).items():
            if N @ view >= -1e-6: continue                      # 뒤를 보는 면
            c = O + U / 2 + V / 2
            depth = (M @ c)[2]
            polys.append((depth, fx[f], O, U, V, f))
    # z 버퍼: 불투명 먼저 (앞이 이김) → 반투명(유리)은 뒤에서 앞으로 겹쳐 그림
    zb = np.full((H, W), np.inf, np.float32)
    base = np.zeros((H, W, 4), np.float32)
    trans = []
    for depth, im, O, U, V, f in polys:
        p0 = scr(O); p1 = scr(O + U); p3 = scr(O + V)
        tw, th = im.size
        A = np.array([[p1[0] - p0[0], p3[0] - p0[0]], [p1[1] - p0[1], p3[1] - p0[1]]])
        if abs(np.linalg.det(A)) < 1e-6: continue
        xs = [p0[0], p1[0], p3[0], p1[0] + p3[0] - p0[0]]; ys = [p0[1], p1[1], p3[1], p1[1] + p3[1] - p0[1]]
        x0, y0 = max(0, int(math.floor(min(xs)))), max(0, int(math.floor(min(ys)))); x1, y1 = min(W, int(math.ceil(max(xs))) + 1), min(H, int(math.ceil(max(ys))) + 1)
        if x1 - x0 < 1 or y1 - y0 < 1: continue
        Ai = np.linalg.inv(A)
        gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5 - p0[0], np.arange(y0, y1) + 0.5 - p0[1])
        u = Ai[0, 0] * gx + Ai[0, 1] * gy; v = Ai[1, 0] * gx + Ai[1, 1] * gy
        inside = (u >= -1e-4) & (u <= 1 + 1e-4) & (v >= -1e-4) & (v <= 1 + 1e-4)
        if not inside.any(): continue
        dz = p0[2] + u * (p1[2] - p0[2]) + v * (p3[2] - p0[2])
        arr = np.asarray(im.convert("RGBA"), np.float32)
        ti = np.clip((u * tw).astype(int), 0, tw - 1); tj = np.clip((v * th).astype(int), 0, th - 1)
        col = arr[tj, ti]; L = LIGHT[f]; col[..., :3] *= L
        al = col[..., 3] / 255.0
        if (arr[..., 3] < 250).any() and (arr[..., 3] > 5).any() and (arr[..., 3] < 250).mean() > 0.3:
            trans.append((depth, x0, y0, x1, y1, inside, dz, col)); continue
        ok = inside & (al > 0.5) & (dz < zb[y0:y1, x0:x1] - 1e-3)
        zb[y0:y1, x0:x1][ok] = dz[ok]
        reg = base[y0:y1, x0:x1]; reg[ok] = col[ok]; reg[ok, 3] = 255
    for depth, x0, y0, x1, y1, inside, dz, col in sorted(trans, key=lambda e: -e[0]):
        ok = inside & (dz < zb[y0:y1, x0:x1] - 1e-3) & (col[..., 3] > 3)
        reg = base[y0:y1, x0:x1]; a = (col[..., 3] / 255.0)[..., None]
        mixd = reg[..., :3] * (1 - a) + col[..., :3] * a
        newa = np.maximum(reg[..., 3], col[..., 3])
        reg[ok, :3] = mixd[ok]; reg[ok, 3] = newa[ok]
    img = Image.fromarray(np.clip(base, 0, 255).astype(np.uint8), "RGBA")
    if bg: b2 = Image.new("RGBA", img.size, bg); b2.alpha_composite(img); img = b2
    return img

def card(m, views=None, cw=360, ch=300, idx=None):
    """오브젝트 한 장: 정면 3/4 + 뒤 3/4 + 이름 · 크기"""
    views = views or getattr(m, "views", None) or ((-35, 28), (145, 28))
    BG = (36, 38, 44)
    im = Image.new("RGB", (cw * len(views), ch + 46), BG); d = ImageDraw.Draw(im)
    tex = textures(m)
    for i, (yw, pt) in enumerate(views):
        p = render(m, yw, pt, W=cw - 10, H=ch - 10, tex=tex)
        im.paste(p, (i * cw + 5, 40), p)
    head = ("%d. " % idx if idx else "") + m.title
    d.text((10, 6), head, font=font(17), fill=(240, 222, 160))
    sx, sz, sy = m.size
    d.text((10, 27), "%d×%d×%d칸 (가로×세로×높이) · 상자 %d개 %s" % (sx, sz, sy, len(m.boxes), ('· ' + m.note) if m.note else ''), font=font(11, False), fill=(170, 174, 182))
    return im

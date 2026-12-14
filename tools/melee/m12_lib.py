"""근접무기 12종 모델 공용 (요구 #305) — '실물처럼 · 날카롭고 매끄럽게'.
- 좌표: 길이 = +y (손잡이 끝 y 0 → 무기 끝), 앞(날 · 때리는 쪽) = −z, 두께 = x (+x = 무기의 왼쪽). 설계는 cm, geo 는 1단위 = 2.7cm (각목 기준).
- 매끄러움: 윤곽 함수를 얇은 조각(0.3~0.5cm)으로 썰어 쌓고(같은 조각은 합침), 둥근 단면은 원에 내접한 네모 4개(16각에 가까움).
- 날카로움: 날은 두께가 다른 층 3개(몸 · 연마 띠 · 날선)로 쌓아 끝으로 갈수록 얇게.
- 칠: 면마다 따로 그리지 않고 '그 픽셀의 세계 위치'로 칠함(위치 노이즈) → 조각 사이가 이어지고 같은 무늬 복사가 없음."""
import os, sys, json, math
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from melee_lib import melee_bones, save_geo, bone
from geolib import Rbed, face_t, face_dims, FACES

CM = 1 / 2.7
RND = ((0.95, 0.31), (0.31, 0.95), (0.81, 0.59), (0.59, 0.81))


# ------------------------------------------------------------------ 노이즈 (벡터)
def _hash(i, s):
    return np.modf(np.abs(np.sin(i[..., 0] * 127.1 + i[..., 1] * 311.7 + i[..., 2] * 74.7 + s * 17.31) * 43758.5453))[0]


def vn(p, s=0):
    p = np.asarray(p, float); i = np.floor(p); f = p - i; f = f * f * (3 - 2 * f)
    out = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (f[..., 0] if dx else 1 - f[..., 0]) * (f[..., 1] if dy else 1 - f[..., 1]) * (f[..., 2] if dz else 1 - f[..., 2])
                out = out + w * _hash(i + np.array([dx, dy, dz]), s)
    return out


def fbm(p, s=0, o=3):
    p = np.asarray(p, float); a, t, n = 0.55, 0, 0
    for k in range(o): t = t + a * vn(p * (2.03 ** k), s + k * 7); n += a; a *= 0.5
    return t / n


# ------------------------------------------------------------------ 모델
class WM:
    def __init__(self, px=12):
        self.PX = px; self.cubes = {}; self.faces = []      # 칠은 나중에 (텍스처 크기를 다 모은 뒤)

    def box(self, lo, hi, col, rot=None, pivot=None, bone='weapon', faces=FACES, inflate=0.0):
        """lo/hi = cm (x, y, z). col(face, P(N,3) cm, n(3)) → (N,3) RGB"""
        X = getattr(self, 'xf', None)                                     # 옮김 · 대각 뒤집기 (글러브를 손 뼈에 붙일 때) — m = 축마다 ±1
        if X:
            off, m, bone = np.asarray(X['off'], float), np.asarray(X['m'], float), X['bone']
            lo = np.asarray(lo, float) * m + off; hi = np.asarray(hi, float) * m + off
            if pivot is not None: pivot = np.asarray(pivot, float) * m + off
            if rot is not None: rot = tuple(r * m[(i + 1) % 3] * m[(i + 2) % 3] for i, r in enumerate(rot))
            c0 = col; col = lambda f, P, n, c0=c0, off=off, m=m: c0(f, (P - off) * m, n * m)
        lo = np.asarray(lo, float) * CM; hi = np.asarray(hi, float) * CM
        lo, hi = np.minimum(lo, hi), np.maximum(lo, hi); size = hi - lo
        size = np.maximum(size, 0.035); hi = lo + size
        c = {'origin': [round(float(v), 4) for v in lo], 'size': [round(float(v), 4) for v in size], 'uv': {}}
        pv = None
        if rot is not None:
            pv = np.asarray(pivot, float) * CM if pivot is not None else (lo + hi) / 2
            c['rotation'] = [round(float(v), 3) for v in rot]; c['pivot'] = [round(float(v), 4) for v in pv]
        if inflate: c['inflate'] = inflate
        for f in faces: self.faces.append((c, f, lo, size, rot, pv, col))
        self.cubes.setdefault(bone, []).append(c); return c

    def paint(self, max_w=2048):
        """면 크기를 모아 텍스처 크기를 정하고(가로 1024/2048 × 세로 2^n) 세계 위치로 칠함"""
        dims = []
        for c, f, lo, size, rot, pv, col in self.faces:
            fw, fh = face_dims(f, size); dims.append((max(1, int(math.ceil(fw * self.PX))), max(1, int(math.ceil(fh * self.PX)))))
        for W in (512, 1024, 2048):
            if W > max_w: break
            x = y = row = 0; pos = []
            for w, h in dims:
                if x + w > W: x = 0; y += row; row = 0
                pos.append((x, y)); x += w; row = max(row, h)
            Hn = y + row
            H = 64
            while H < Hn: H *= 2
            if H <= W * 2: break
        self.W, self.H = W, H
        T = np.zeros((H, W, 4), float)
        for (c, f, lo, size, rot, pv, col), (w, h), (u, v) in zip(self.faces, dims, pos):
            a = (np.arange(w) + 0.5) / w; b = (np.arange(h) + 0.5) / h
            A, B = np.meshgrid(a, b)
            t = face_t(f, A, B)
            P = lo + t * size
            n = np.zeros(3); ax = {'north': 2, 'south': 2, 'west': 0, 'east': 0, 'up': 1, 'down': 1}[f]
            n[ax] = 1 if f in ('south', 'east', 'up') else -1
            if rot is not None:
                R = Rbed(rot); P = pv + (P - pv) @ R.T; n = R @ n
            rgb = col(f, P.reshape(-1, 3) / CM, n).reshape(h, w, 3)
            T[v:v + h, u:u + w, :3] = rgb; T[v:v + h, u:u + w, 3] = 255
            fw, fh = face_dims(f, size)
            c['uv'][f] = {'uv': [u, v], 'uv_size': [round(fw * self.PX, 3), round(fh * self.PX, 3)]}
        self.T = T
        return W, H

    # ---- 모양 도구 (cm)
    def prism_y(self, y0, y1, step, rects, col, bone='weapon', tol=0.04):
        """y 를 step 으로 썰고 rects(y) = [(x0, x1, z0, z1), ...] 를 쌓음. 이웃 조각이 같으면 합침."""
        n = max(1, int(round((y1 - y0) / step))); open_ = {}
        def flush(k):
            ya, yb, r = open_.pop(k); self.box((r[0], ya, r[2]), (r[1], yb, r[3]), col, bone=bone)
        for i in range(n):
            a, b = y0 + (y1 - y0) * i / n, y0 + (y1 - y0) * (i + 1) / n
            rs = rects((a + b) / 2) or []
            for k in list(open_):
                if k >= len(rs) or rs[k] is None or max(abs(np.subtract(rs[k], open_[k][2]))) > tol: flush(k)
            for k, r in enumerate(rs):
                if r is None or r[1] - r[0] <= 1e-4 or r[3] - r[2] <= 1e-4: continue
                if k in open_: open_[k] = (open_[k][0], b, open_[k][2])
                else: open_[k] = (a, b, r)
        for k in list(open_): flush(k)

    def round_y(self, y0, y1, step, rfn, col, cx=0.0, cz=0.0, ex=1.0, ez=1.0, bone='weapon', tol=0.04, quads=4):
        """둥근 막대 (반지름 rfn(y), 단면 비율 ex · ez, 가운데 (cx, cz(y) 함수 가능))"""
        czf = cz if callable(cz) else (lambda y: cz)
        def rects(y):
            r = rfn(y); z = czf(y)
            if r <= 0: return []
            return [(cx - hx * r * ex, cx + hx * r * ex, z - hz * r * ez, z + hz * r * ez) for hx, hz in (RND if quads == 4 else ((0.92, 0.38), (0.38, 0.92)))]
        self.prism_y(y0, y1, step, rects, col, bone, tol)

    def round_axis(self, axis, a0, a1, step, rfn, col, c=(0, 0, 0), e=(1, 1), bone='weapon'):
        """x 또는 z 방향 둥근 막대 (망치 머리 등). c = 가운데 (x, y, z)"""
        n = max(1, int(round((a1 - a0) / step)))
        for i in range(n):
            a, b = a0 + (a1 - a0) * i / n, a0 + (a1 - a0) * (i + 1) / n; r = rfn((a + b) / 2)
            for hx, hz in RND:
                p, q = hx * r * e[0], hz * r * e[1]
                if axis == 'z': lo, hi = (c[0] - p, c[1] - q, a), (c[0] + p, c[1] + q, b)
                else: lo, hi = (a, c[1] - p, c[2] - q), (b, c[1] + p, c[2] + q)
                self.box(lo, hi, col, bone=bone)

    def save(self, ident, out_dir, wid, grip_cm, cam=None, tp=(0, 6.5, -2), extra_bones=(), wrot=None):
        W, H = self.paint()
        grip = np.array(grip_cm, float) * CM
        cam = cam if cam is not None else (6, grip[1] + 8.0, 12)
        cubes = self.cubes.pop('weapon', [])
        extra = {k: self.cubes[k] for k in ('righthand_pos', 'lefthand_pos') if k in self.cubes}
        bs = melee_bones(cubes, tuple(grip), cam, tp=tp, extra=extra)
        if wrot:                                    # 무기 뼈만 손잡이 기준으로 돌림 (12/7: 팬 · 렌치 뒤집힘 고침)
            for b in bs:
                if b['name'] == 'weapon': b['rotation'] = list(wrot)
        for name, parent, pivot_cm in extra_bones:
            bs.append(bone(name, parent, tuple(np.asarray(pivot_cm, float) * CM), cubes=self.cubes.get(name, [])))
        class _T: pass
        t = _T(); t.W, t.H = W, H
        os.makedirs(out_dir, exist_ok=True)
        save_geo(f'{out_dir}/{wid}_geo.json', ident, t, bs)
        Image.fromarray(np.clip(self.T, 0, 255).astype(np.uint8), 'RGBA').save(f'{out_dir}/{wid}_uv.png')
        n = sum(len(b.get('cubes', [])) for b in bs)
        print(wid, 'cubes', n, 'tex', W, H)
        return n


# ------------------------------------------------------------------ 재질 (벡터 칠)
def shade(base, k): return np.clip(np.asarray(base, float)[None, :] * k[:, None], 0, 255)


def m_steel(base=(196, 200, 207), streak=0.06, s=1, haze=0.0, rust=0.0, scratches=0.0, zgrad=None):
    """연마 쇠: 길이 방향 머리카락 결 + (안개 연마) + 녹 · 긁힘. zgrad = (z0, z1, k0, k1) 높이에 따라 밝기"""
    base = np.array(base, float)
    def col(f, P, n):
        y = P[:, 1]; z = P[:, 2]; x = P[:, 0]
        g = vn(np.stack([x * 2, y * 0.25, z * 3.5], 1), s)              # 길이 방향 결 (부드럽게)
        k = 1 - streak + 2 * streak * g
        if zgrad:
            z0, z1, k0, k1 = zgrad; t = np.clip((z - z0) / (z1 - z0), 0, 1); k = k * (k0 + (k1 - k0) * t)
        c = base[None, :] * k[:, None]
        if haze:
            h = fbm(np.stack([x * 0.8, y * 0.35, z * 0.8], 1), s + 5)
            c = c * (1 - 0.35 * haze) + 238 * 0.35 * haze * h[:, None]
        if scratches:
            sc = np.abs(np.sin(y * 3.1 + z * 7.3 + vn(np.stack([y, z, x], 1) * 2, s + 9) * 4)) < 0.03 * scratches
            c[sc] = c[sc] * 0.7 + 70
        if rust:
            r = fbm(np.stack([x * 2.2, y * 1.3, z * 2.2], 1), s + 11)
            m = np.clip((r - (0.66 - 0.1 * rust)) / 0.05, 0, 1)[:, None]
            c = c * (1 - 0.7 * m) + np.array([122, 68, 38]) * 0.7 * m
        return c
    return col


def m_wood(base=(178, 132, 82), grain=(132, 90, 52), s=2, scale=1.0, end=(196, 156, 106), dirt=0.0, dirt_from=None):
    base = np.array(base, float); grain = np.array(grain, float)
    def col(f, P, n):
        x, y, z = P[:, 0], P[:, 1], P[:, 2]
        if f in ('up', 'down'):
            r = np.hypot(x, z) * 9 * scale; ring = (np.sin(r + vn(np.stack([x, z, y], 1) * 3, s) * 2) + 1) / 2
            return np.asarray(end, float)[None, :] * (0.82 + 0.18 * ring[:, None])
        w = vn(np.stack([x * 2 * scale, y * 0.08, z * 2 * scale], 1), s) * 6
        lines = (np.sin((x + z) * 14 * scale + w) + 1) / 2
        lines = lines ** 6
        c = base[None, :] * (1 - lines[:, None]) + grain[None, :] * lines[:, None]
        c = c * (0.93 + 0.1 * vn(np.stack([x * 6, y * 1.5, z * 6], 1), s + 3))[:, None]
        if dirt:
            d = fbm(np.stack([x * 1.2, y * 0.5, z * 1.2], 1), s + 4)
            m = np.clip((d - 0.5) / 0.15, 0, 1) * dirt
            if dirt_from is not None: m = m * np.clip((y - dirt_from) / 4, 0, 1)
            c = c * (1 - 0.45 * m[:, None])
        return c
    return col


def m_flat(base, var=0.06, s=3, sc=3.0):
    base = np.array(base, float)
    def col(f, P, n):
        g = vn(P * sc, s); return base[None, :] * (1 - var + 2 * var * g)[:, None]
    return col


def m_rubber(base=(40, 40, 43), s=4, ribs=None):
    base = np.array(base, float)
    def col(f, P, n):
        y = P[:, 1]; g = vn(P * 7, s)
        c = base[None, :] * (0.88 + 0.2 * g)[:, None]
        if ribs:
            r0, r1, per = ribs; m = (y > r0) & (y < r1) & ((y - r0) % per < per * 0.3)
            c[m] *= 0.62
        return c
    return col


def blood(colf, amount=0.5, s=21, y_from=None, y_to=None):
    """마른 피 덧칠"""
    def col(f, P, n):
        c = colf(f, P, n); b = fbm(P * np.array([1.1, 0.55, 1.1]), s)
        m = np.clip((b - (0.66 - 0.16 * amount)) / 0.07, 0, 1)
        if y_from is not None: m = m * np.clip((P[:, 1] - y_from) / 3, 0, 1)
        if y_to is not None: m = m * np.clip((y_to - P[:, 1]) / 3, 0, 1)
        return c * (1 - 0.75 * m[:, None]) + np.array([84, 18, 16]) * 0.75 * m[:, None]
    return col


def lerp_profile(pts):
    """[(y, v), ...] 사이를 smoothstep 으로 이은 함수"""
    pts = sorted(pts)
    def f(y):
        if y <= pts[0][0]: return pts[0][1]
        for (a, va), (b, vb) in zip(pts, pts[1:]):
            if y <= b: t = (y - a) / (b - a); t = t * t * (3 - 2 * t); return va + (vb - va) * t
        return pts[-1][1]
    return f

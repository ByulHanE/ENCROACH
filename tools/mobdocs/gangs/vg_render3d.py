"""비스듬히 본 3D 미리보기 (z-버퍼) — 상자 목록을 실제 텍스처로 그려서 네모가 드러나는지 확인용.
parts: (name, bone, f, t, fn) · fn(w, h, face, R) → 면 그림 (GA 와 같은 규칙, 반 픽셀 K 배).
면 방향 (마크 ModelPart.Cube 와 같음): front = z0 (앞 −z) · back = z1 · right = x0 (몹 오른쪽 −x) · left = x1 · top = y0 (첫 줄 = 뒤) · bottom = y1 (첫 줄 = 앞).
마크처럼 면마다 밝기를 조금 다르게 (위 1.0 · 앞뒤 0.85 · 옆 0.72 · 밑 0.55)."""
import math, random
import numpy as np
from PIL import Image

FACE_L = {"top": 1.0, "front": 0.86, "back": 0.86, "right": 0.74, "left": 0.74, "bottom": 0.55}

def faces_of(f, t):
    (x0, y0, z0), (x1, y1, z1) = f, t
    return {  # 면: (원점, u 끝, v 끝, 법선)
        "front": ((x0, y0, z0), (x1, y0, z0), (x0, y1, z0), (0, 0, -1)),
        "back": ((x1, y0, z1), (x0, y0, z1), (x1, y1, z1), (0, 0, 1)),
        "right": ((x0, y0, z1), (x0, y0, z0), (x0, y1, z1), (-1, 0, 0)),
        "left": ((x1, y0, z0), (x1, y0, z1), (x1, y1, z0), (1, 0, 0)),
        "top": ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0), (0, -1, 0)),          # 마크: 윗면 텍스처 첫 줄 = 뒤 (+z)
        "bottom": ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1), (0, 1, 0)),
    }

def render(parts, yaw=35, pitch=18, S=20, K=2, size=None, center=(0, -4, 0), extra=None, cache=None):
    """yaw: 왼쪽으로 돌려 몹의 오른쪽 앞을 봄 (도). extra = [(f, t, img_fn)] 1px 상자도 같이."""
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    def proj(p, M=None):
        if M is not None: p = (M @ np.array([p[0], p[1], p[2], 1.0]))[:3]
        x, y, z = p[0] - center[0], p[1] - center[1], p[2] - center[2]
        x2 = x * cy + z * sy; z2 = -x * sy + z * cy           # 둘레 회전 (보는 쪽: −z 앞)
        y2 = y * cp - z2 * sp; z3 = y * sp + z2 * cp           # 내려다봄
        return x2, y2, z3                                     # 화면 x · 화면 y(아래 +) · 깊이 (작을수록 가까움)
    W, H = size or (int(26 * S), int(30 * S))
    ox, oy = W / 2, H / 2
    col = np.zeros((H, W, 3), np.float32); dep = np.full((H, W), 1e9, np.float32); alpha = np.zeros((H, W), bool)
    view = np.array(proj((0, 0, -1))) - np.array(proj((0, 0, 0)))   # 카메라 쪽 방향 확인용
    R = random.Random(3)
    items = [(p_[2], p_[3], p_[4], K, p_[5] if len(p_) > 5 else None) for p_ in parts] + \
            [(e[0], e[1], e[2], 1, e[3] if len(e) > 3 else None) for e in (extra or [])]
    for f, t, fn, k, M in items:
        w, h, d = (abs(t[i] - f[i]) for i in range(3))
        for face, (o, u, v, n) in faces_of(f, t).items():
            if M is not None:
                c0 = np.array(o, float); nz = proj(c0 + np.array(n, float), M)[2] - proj(c0, M)[2]
            else: nz = proj(n)[2] - proj((0, 0, 0))[2]
            if nz >= -1e-6: continue                          # 뒤를 보는 면
            fw, fh = {"front": (w, h), "back": (w, h), "right": (d, h), "left": (d, h), "top": (w, d), "bottom": (w, d)}[face]
            iw, ih = max(1, round(fw * k)), max(1, round(fh * k))
            ck = (id(fn), iw, ih, face)
            if cache is not None and ck in cache: img = cache[ck]
            else:
                img = np.asarray(fn(iw, ih, face, R).convert("RGBA"), np.float32)
                if cache is not None: cache[ck] = img
            ih, iw = img.shape[:2]
            P0, Pu, Pv = (np.array(proj(p, M)) for p in (o, u, v))
            a = (Pu - P0)[:2] * S; b = (Pv - P0)[:2] * S; s0 = P0[:2] * S + (ox, oy)
            pts = np.array([s0, s0 + a, s0 + b, s0 + a + b])
            xa, ya = np.floor(pts.min(0)).astype(int); xb, yb = np.ceil(pts.max(0)).astype(int)
            xa, ya = max(xa, 0), max(ya, 0); xb, yb = min(xb, W - 1), min(yb, H - 1)
            if xb < xa or yb < ya: continue
            det = a[0] * b[1] - a[1] * b[0]
            if abs(det) < 1e-9: continue
            X, Y = np.meshgrid(np.arange(xa, xb + 1) + 0.5, np.arange(ya, yb + 1) + 0.5)
            px, py = X - s0[0], Y - s0[1]
            A_ = (px * b[1] - py * b[0]) / det; B_ = (a[0] * py - a[1] * px) / det
            m = (A_ >= 0) & (A_ < 1) & (B_ >= 0) & (B_ < 1)
            if not m.any(): continue
            Z = P0[2] + A_ * (Pu - P0)[2] + B_ * (Pv - P0)[2]
            sub = dep[ya:yb + 1, xa:xb + 1]
            iu = np.clip((A_ * iw).astype(int), 0, iw - 1); iv = np.clip((B_ * ih).astype(int), 0, ih - 1)
            tex = img[iv, iu]
            m &= (tex[..., 3] > 8) & (Z < sub - 1e-4)
            if not m.any(): continue
            sub[m] = Z[m]
            col[ya:yb + 1, xa:xb + 1][m] = tex[..., :3][m] * FACE_L[face]
            alpha[ya:yb + 1, xa:xb + 1][m] = True
    out = np.zeros((H, W, 4), np.uint8)
    out[..., :3] = np.clip(col, 0, 255).astype(np.uint8); out[..., 3] = alpha * 255
    return Image.fromarray(out, "RGBA")

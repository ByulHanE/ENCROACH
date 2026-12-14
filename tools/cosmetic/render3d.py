"""치장 3/4 미리보기 렌더러 (12/8 · 51) — 비스듬히 내려다본 각도 · 부드러운 빛 · 그림자 · 계단 없는(2배 그려 줄임) 모습.
 cosframe 의 상자 · 묶음 변환을 그대로 써서 게임과 같은 모양을 그림. 미리보기 인형은 귀여운 꼬마 (실존 캐릭터 아님)."""
import math
import numpy as np
from PIL import Image, ImageFilter
from cosframe import (Tex, Box, part, faces, cube_transform, BONE_ORIGIN, SKIN, REST, REST_SLIM, OUTER, C, lt, dk)

def _face_param(face, X0, X1, Y0, Y1, Z0, Z1):
    dx, dy, dz = X1 - X0, Y1 - Y0, Z1 - Z0
    return {
        "front": lambda a, b: (X0 + a * dx, Y0 + b * dy, Z0),
        "back": lambda a, b: (X1 - a * dx, Y0 + b * dy, Z1),
        "right": lambda a, b: (X0, Y0 + b * dy, Z1 - a * dz),
        "left": lambda a, b: (X1, Y0 + b * dy, Z0 + a * dz),
        "top": lambda a, b: (X0 + a * dx, Y0, Z1 - b * dz),
        "bottom": lambda a, b: (X0 + a * dx, Y1, Z0 + b * dz)}[face]

class Scene:
    def __init__(s): s.quads = []           # (corners[4] world (a,b)=(0,0),(1,0),(1,1),(0,1), tex, (fx,fy,fw,fh) HD, mode, k)
    def box(s, tex, sc, x0, y0, z0, w, h, d, uv, uvdim, inf=0.0, T=None, origin=(0, 0, 0), mode="solid", k=1.0, grow=(0, 0, 0)):
        tw, th, td = uvdim
        X0, X1 = x0 - inf - grow[0], x0 + w + inf + grow[0]
        Y0, Y1 = y0 - inf - grow[1], y0 + h + inf + grow[1]
        Z0, Z1 = z0 - inf - grow[2], z0 + d + inf + grow[2]
        for face, (fx, fy, fw, fh) in faces(uv[0], uv[1], tw, th, td).items():
            if fw <= 0 or fh <= 0: continue
            P = _face_param(face, X0, X1, Y0, Y1, Z0, Z1)
            pts = []
            for (a, b) in ((0, 0), (1, 0), (1, 1), (0, 1)):
                p = P(a, b)
                if T: p = T(p)
                pts.append((p[0] + origin[0], p[1] + origin[1], p[2] + origin[2]))
            s.quads.append((np.array(pts, float), tex, (fx * sc, fy * sc, fw * sc, fh * sc), mode, k))

def render(scene, W=520, H=600, scale=22, yaw=-28, pitch=16, center=(0, 4, 0), bg=("ffe9f2", "e6e4ff"), ss=2, shadow=True):
    """scene → PIL 이미지. yaw: 왼쪽으로 돌려 봄(도), pitch: 내려다봄(음수)"""
    Wb, Hb, S = W * ss, H * ss, scale * ss
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    def proj(P):
        x, y, z = P[:, 0] - center[0], P[:, 1] - center[1], P[:, 2] - center[2]
        x1, z1 = x * cy + z * sy, -x * sy + z * cy                      # y 축 돌림
        y2, z2 = y * cp - z1 * sp, y * sp + z1 * cp                      # x 축 (내려다봄)
        return np.stack([x1 * S + Wb / 2, y2 * S + Hb / 2, z2], 1)
    img = np.zeros((Hb, Wb, 3), np.float32); zb = np.full((Hb, Wb), 1e9, np.float32); cover = np.zeros((Hb, Wb), bool)
    c0, c1 = np.array(C(bg[0])[:3], np.float32), np.array(C(bg[1])[:3], np.float32)
    t = np.linspace(0, 1, Hb)[:, None, None]
    img[:] = c0 * (1 - t) + c1 * t
    L = np.array([-0.45, -0.75, -0.5]); L /= np.linalg.norm(L)          # 빛: 왼쪽 위 앞
    if shadow:                                                            # 발밑 그림자
        gy = proj(np.array([[0, 24.05, 0]]))[0]
        yy, xx = np.mgrid[0:Hb, 0:Wb]
        e = ((xx - gy[0]) / (S * 7.5)) ** 2 + ((yy - gy[1]) / (S * 2.6)) ** 2
        img *= (1 - 0.16 * np.clip(1 - e, 0, 1) ** 1.5)[..., None]
    later = []
    for (pts, tex, (fx, fy, fw, fh), mode, k) in scene.quads:
        if mode != "solid": later.append((pts, tex, (fx, fy, fw, fh), mode, k)); continue
        _raster(img, zb, cover, proj(pts), pts, tex, fx, fy, fw, fh, L, "solid", 1.0)
    later.sort(key=lambda q: -proj(q[0])[:, 2].mean())
    for (pts, tex, (fx, fy, fw, fh), mode, k) in later: _raster(img, zb, cover, proj(pts), pts, tex, fx, fy, fw, fh, L, mode, k)
    # 바깥 윤곽선 (부드러운 테두리)
    edge = cover & ~(np.roll(cover, 1, 0) & np.roll(cover, -1, 0) & np.roll(cover, 1, 1) & np.roll(cover, -1, 1))
    img[edge] = img[edge] * 0.72
    out = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB")
    return out.resize((W, H), Image.LANCZOS)

def _raster(img, zb, cover, Q, P3, tex, fx, fy, fw, fh, L, mode, k):
    n = np.cross(P3[1] - P3[0], P3[3] - P3[0]); nl = np.linalg.norm(n)
    if nl < 1e-9: return
    n /= nl
    view = np.array([0, 0, 1.0])
    # 카메라 쪽을 보는 면이 되게 (양면 그림)
    lam = abs(float(np.dot(n, L)))
    shade = 0.8 + 0.22 * lam + (0.05 if n[1] < -0.5 else 0)
    Ht, Wt = tex.shape[:2]
    for tri in ((0, 1, 2), (0, 2, 3)):
        A, B, Cc = Q[tri[0]], Q[tri[1]], Q[tri[2]]
        uvs = [((0, 0), (1, 0), (1, 1), (0, 1))[i] for i in tri]
        x0, x1 = int(max(0, math.floor(min(A[0], B[0], Cc[0])))), int(min(img.shape[1] - 1, math.ceil(max(A[0], B[0], Cc[0]))))
        y0, y1 = int(max(0, math.floor(min(A[1], B[1], Cc[1])))), int(min(img.shape[0] - 1, math.ceil(max(A[1], B[1], Cc[1]))))
        if x1 < x0 or y1 < y0: continue
        yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1].astype(np.float32) + 0.5
        den = (B[1] - Cc[1]) * (A[0] - Cc[0]) + (Cc[0] - B[0]) * (A[1] - Cc[1])
        if abs(den) < 1e-9: continue
        w0 = ((B[1] - Cc[1]) * (xx - Cc[0]) + (Cc[0] - B[0]) * (yy - Cc[1])) / den
        w1 = ((Cc[1] - A[1]) * (xx - Cc[0]) + (A[0] - Cc[0]) * (yy - Cc[1])) / den
        w2 = 1 - w0 - w1
        m = (w0 >= -1e-4) & (w1 >= -1e-4) & (w2 >= -1e-4)
        if not m.any(): continue
        z = w0 * A[2] + w1 * B[2] + w2 * Cc[2]
        a = w0 * uvs[0][0] + w1 * uvs[1][0] + w2 * uvs[2][0]
        b = w0 * uvs[0][1] + w1 * uvs[1][1] + w2 * uvs[2][1]
        tx = np.clip((fx + np.clip(a, 0, 0.9999) * fw).astype(int), 0, Wt - 1)
        ty = np.clip((fy + np.clip(b, 0, 0.9999) * fh).astype(int), 0, Ht - 1)
        col = tex[ty, tx].astype(np.float32)
        alpha = col[..., 3] / 255
        sub_z = zb[y0:y1 + 1, x0:x1 + 1]; sub_i = img[y0:y1 + 1, x0:x1 + 1]; sub_c = cover[y0:y1 + 1, x0:x1 + 1]
        if mode == "glow":
            ok = m & (alpha > 0.04) & (z < sub_z + 0.3)
            sub_i[ok] = np.minimum(255, sub_i[ok] + col[..., :3][ok] * alpha[ok, None] * k * 0.9)
            continue
        if mode == "trans":
            ok = m & (alpha > 0.04) & (z < sub_z)
            sub_i[ok] = sub_i[ok] * (1 - alpha[ok, None]) + col[..., :3][ok] * shade * alpha[ok, None]
            continue
        ok = m & (alpha > 0.5) & (z < sub_z)
        trans = ok & (alpha < 0.97)
        opaque = ok & ~trans
        sub_i[opaque] = col[..., :3][opaque] * shade; sub_z[opaque] = z[opaque]; sub_c[opaque] = True
        sub_i[trans] = sub_i[trans] * (1 - alpha[trans, None]) + col[..., :3][trans] * shade * alpha[trans, None]

def chibi_skin():
    """미리보기 인형: 큰 눈 꼬마 (밝은 갈색 단발 · 흰 티 · 하늘색 반바지) — 실존 캐릭터 아님"""
    T = Tex(64, 64)
    SK, SKD, HA, HAD = C("ffe2cc"), C("f2c8ac"), C("8a5a44"), C("6e4434")
    for n in ("head", "body", "rarm", "larm", "rleg", "lleg"): part(T, n).all(SK)
    h = part(T, "head")
    for k in ("top", "back", "right", "left"): h[k].fill(HA)
    for k in ("right", "left"): h[k].rect(0, 6, 8, 2, SK); h[k].rect(2, 5, 4, 1, SK)
    f = h["front"]; f.rect(0, 0, 8, 2, HA); f.px(0, 2, HA); f.px(7, 2, HA); f.px(0, 3, HA); f.px(7, 3, HA); f.px(3, 2, HA)
    for x in (2, 5):                                                      # 눈 (세로 2칸 · 반짝)
        f.px(x, 4, C("3a2a34")); f.px(x, 5, C("3a2a34")); f.px(x - (1 if x == 2 else -1), 4, SK)
    f.px(1, 6, C("ffb8c4")); f.px(6, 6, C("ffb8c4"))
    f.px(3, 6, C("e88a98")); f.px(4, 6, SK)
    hat = part(T, "hat"); hat["back"].rect(0, 6, 8, 2, HAD); hat["right"].rect(5, 0, 3, 3, HAD); hat["left"].rect(0, 0, 3, 3, HAD)
    b = part(T, "body"); b.band(0, 12, C("fffaf4")); b.band(0, 1, C("ffe4ec")); b.band(9, 3, C("a8d4f4"))
    for n in ("rarm", "larm"): p = part(T, n); p.band(0, 3, C("fffaf4"))
    for n in ("rleg", "lleg"): p = part(T, n); p.band(0, 4, C("a8d4f4")); p.band(10, 2, C("ffffff")); p.band(11, 1, C("f2a8be")); p["bottom"].fill(C("f2a8be"))
    return T

def scene_for(c, sim=None, body=True):
    from cosframe import AnimSim
    sc_ = Scene()
    if body:
        sk = chibi_skin()
        for n, (x, y, z, w, h, d) in REST.items():
            sc_.box(sk.a, 1, x, y, z, w, h, d, SKIN[n][:2], SKIN[n][2:])
            o = OUTER[n]
            sc_.box(sk.a, 1, x, y, z, w, h, d, SKIN[o][:2], SKIN[o][2:], inf=0.25 if n != "head" else 0.5)
    if c.outfit is not None:
        for n, (x, y, z, w, h, d) in REST.items():
            if n == "head": continue
            sc_.box(c.outfit.a, c.outfit.sc, x, y, z, w, h, d, SKIN[n][:2], SKIN[n][2:], inf=0.32)
            sc_.box(c.outfit.a, c.outfit.sc, x, y, z, w, h, d, SKIN[OUTER[n]][:2], SKIN[OUTER[n]][2:], inf=0.62)
    for cb in c.cubes:
        T, vis, moved = cube_transform(c, cb, sim)
        if not vis: continue
        (x, y, z), (w, h, d) = cb["from"], cb["size"]
        mode, k = "solid", 1.0
        if "glow" in cb:
            mode = "glow"; k = sim.glow(cb["glow"]) if sim else 1.0
            if k < 0.02: continue
        sc_.box(c.T.a, c.T.sc, x, y, z, w, h, d, cb["uv"], (int(w), int(h), int(d)), cb.get("inflate", 0), T, BONE_ORIGIN[cb["bone"]], mode, k, tuple(cb.get("grow", (0, 0, 0))))
    return sc_

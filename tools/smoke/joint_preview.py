"""관절(팔꿈치 · 무릎) 텍스처 미리보기 — 스킨을 입힌 두 마디 팔을 굽혀 그림 (요구 #178).
마인크래프트 상자 UV(texOffs u,v / 크기 w,h,d) 그대로, 텍셀마다 사각형 · 뒤에서부터 그림(painter).
python3 joint_preview.py [스킨.png] [old|new]  → /tmp/joint.png"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw

SKIN = sys.argv[1] if len(sys.argv) > 1 and sys.argv[1].endswith(".png") else \
    "/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/acr/rifleman_0.png"
tex = Image.open(SKIN).convert("RGBA")
T = np.array(tex)
if "test" in sys.argv:                                   # 시험 스킨: 팔 옆면 위 반 = 파란 옷, 아래 반 = 살색(줄마다 명암), 끝면 = 빨강(어깨) · 초록(손)
    T = np.zeros((64, 64, 4), np.uint8)
    for r in range(20, 32):
        base = (60, 90, 170) if r < 26 else (205, 160, 120)
        k = 1 - 0.06 * (r % 2)
        T[r, 40:56] = (*[int(c * k) for c in base], 255)
    T[16:20, 44:48] = (200, 40, 40, 255); T[16:20, 48:52] = (40, 170, 60, 255)


def RX(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def RY(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def cube_faces(u, v, x0, y0, z0, w, h, d, infl=0.0):
    """MC ModelPart.Cube 와 같은 면 · UV. infl = 한 값 또는 (x, y, z). 반환: [(4 꼭짓점(모델 px), uv 사각형 (u0,v0,u1,v1), 면 법선)]"""
    ix, iy, iz = infl if isinstance(infl, tuple) else (infl, infl, infl)
    X0, Y0, Z0 = x0 - ix, y0 - iy, z0 - iz
    X1, Y1, Z1 = x0 + w + ix, y0 + h + iy, z0 + d + iz
    f, f1, f2, f3, f4, f5 = u, u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
    g, g1, g2 = v, v + d, v + d + h
    P = lambda x, y, z: np.array([x, y, z], float)
    return [
        # 위(y 작은 쪽, 모델은 y 아래로) — MC 'down' 다각형이 (f1,g)-(f2,g1) 이고 y0 면
        ([P(X1, Y0, Z1), P(X0, Y0, Z1), P(X0, Y0, Z0), P(X1, Y0, Z0)], (f1, g, f2, g1), (0, -1, 0)),
        ([P(X1, Y1, Z0), P(X0, Y1, Z0), P(X0, Y1, Z1), P(X1, Y1, Z1)], (f2, g1, f3, g), (0, 1, 0)),
        ([P(X0, Y0, Z0), P(X0, Y0, Z1), P(X0, Y1, Z1), P(X0, Y1, Z0)], (f, g1, f1, g2), (-1, 0, 0)),
        ([P(X1, Y0, Z0), P(X0, Y0, Z0), P(X0, Y1, Z0), P(X1, Y1, Z0)], (f1, g1, f2, g2), (0, 0, -1)),
        ([P(X1, Y0, Z1), P(X1, Y0, Z0), P(X1, Y1, Z0), P(X1, Y1, Z1)], (f2, g1, f4, g2), (1, 0, 0)),
        ([P(X0, Y0, Z1), P(X1, Y0, Z1), P(X1, Y1, Z1), P(X0, Y1, Z1)], (f4, g1, f5, g2), (0, 0, 1)),
    ]


def texels(quad, uvr):
    """면을 텍셀 격자로 나눔 → (꼭짓점 4, 색)"""
    a, b, c, dd = quad
    u0, v0, u1, v1 = uvr
    nu, nv = int(round(abs(u1 - u0))), int(round(abs(v1 - v0)))
    out = []
    for i in range(nu):
        for j in range(nv):
            s0, s1, t0, t1 = i / nu, (i + 1) / nu, j / nv, (j + 1) / nv
            def L(s, t):  # a→b 가 u 방향(왼→오 = u0→u1), a→d 가 v 방향
                return a + (b - a) * s + (dd - a) * t
            tu = int(min(u0, u1) + (i if u1 > u0 else nu - 1 - i))
            tv = int(min(v0, v1) + (j if v1 > v0 else nv - 1 - j))
            col = T[tv % 64, tu % 64]
            if col[3] < 10: continue
            out.append(([L(s0, t0), L(s1, t0), L(s1, t1), L(s0, t1)], tuple(int(x) for x in col[:3])))
    return out


def arm_parts(bend, mode, u=40, v=16, su=40, sv=32, x0=-3, w=4, sleeve=True):
    """팔 위 · 아래 마디 (+ 새 방식이면 팔꿈치 채움) — (텍셀들, 변환) 목록"""
    parts = []
    lower = RX(-bend)
    off = np.array([0, 4, 0.0])
    layers = [(u, v, 0.0)] + ([(su, sv, 0.25)] if sleeve else [])
    for (uu, vv, inf) in layers:
        up = cube_faces(uu, vv, x0, -2, -2, w, 6, 4, inf)
        if mode == "edge":                                   # 아래 마디 회전 중심 = 팔꿈치 뒤 모서리 (z +2)
            lo = cube_faces(uu, vv + 6, x0, 0, -4, w, 6, 4, inf)
            parts.append((up, np.eye(3), np.zeros(3))); parts.append((lo, lower, np.array([0, 4, 2.0])))
            continue
        if mode == "new":                                    # 요구 #178: 아래 마디 x 를 살짝 안으로(겹치는 곳 깜빡임 없앰) + 서로 2px 파고드는 채움 상자
            parts.append((up, np.eye(3), np.zeros(3)))
            parts.append((cube_faces(uu, vv + 6, x0, 0, -2, w, 6, 4, (inf - 0.02, inf, inf)), lower, off))
            parts.append((cube_faces(uu, vv + 4, x0, -2, -2, w, 2, 4, (inf - 0.05, inf - 0.05, inf - 0.05)), lower, off))
            parts.append((cube_faces(uu, vv + 6, x0, 4, -2, w, 2, 4, (inf - 0.08, inf - 0.05, inf - 0.05)), np.eye(3), np.zeros(3)))
            continue
        lo = cube_faces(uu, vv + 6, x0, 0, -2, w, 6, 4, inf)
        parts.append((up, np.eye(3), np.zeros(3)))
        parts.append((lo, lower, off))
    return parts


def tri(zb, cb, P3, col):
    """z 버퍼 삼각형 (P3: 화면 x, y, 깊이)"""
    (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = P3
    xa, xb = int(max(0, math.floor(min(x0, x1, x2)))), int(min(zb.shape[1] - 1, math.ceil(max(x0, x1, x2))))
    ya, yb = int(max(0, math.floor(min(y0, y1, y2)))), int(min(zb.shape[0] - 1, math.ceil(max(y0, y1, y2))))
    if xa > xb or ya > yb: return
    X, Y = np.meshgrid(np.arange(xa, xb + 1) + 0.5, np.arange(ya, yb + 1) + 0.5)
    d = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
    if abs(d) < 1e-9: return
    a = ((y1 - y2) * (X - x2) + (x2 - x1) * (Y - y2)) / d
    b = ((y2 - y0) * (X - x2) + (x0 - x2) * (Y - y2)) / d
    c = 1 - a - b
    m = (a >= -1e-6) & (b >= -1e-6) & (c >= -1e-6)
    z = a * z0 + b * z1 + c * z2
    sub = zb[ya:yb + 1, xa:xb + 1]
    m &= z < sub
    sub[m] = z[m]
    cb[ya:yb + 1, xa:xb + 1][m] = col


def render(bend, mode, yaw, size=360, sc=22):
    zb = np.full((size, size), 1e9); cb = np.zeros((size, size, 3), np.uint8); cb[:] = (120, 150, 190)
    V = RX(math.radians(12)) @ RY(math.radians(yaw))
    for faces, R, o in arm_parts(math.radians(bend), mode, sleeve=False):
        for quad, uvr, n in faces:
            nn = V @ (R @ np.array(n, float))
            if nn[2] > 0: continue
            shade = 0.6 + 0.4 * max(0, -nn[2])
            for pts, col in texels(quad, uvr):
                w_ = [V @ (R @ p + o) for p in pts]
                S = [(size / 2 + p[0] * sc, size * 0.35 + p[1] * sc, p[2]) for p in w_]
                cc = tuple(int(c * shade) for c in col)
                tri(zb, cb, (S[0], S[1], S[2]), cc); tri(zb, cb, (S[0], S[2], S[3]), cc)
    img = Image.fromarray(cb)
    ImageDraw.Draw(img).text((6, 6), f"{mode} bend={bend} yaw={yaw}", fill=(255, 255, 255))
    return img


if __name__ == "__main__":
    modes = [m for m in ("old", "new", "edge") if m in sys.argv] or ["old", "new"]
    ims = [render(b, m, y) for m in modes for b, y in ((70, 90), (70, 140), (110, 200))]
    sheet = Image.new("RGB", (360 * 3, 360 * len(modes)))
    for i, im in enumerate(ims): sheet.paste(im, ((i % 3) * 360, (i // 3) * 360))
    sheet.save("/tmp/joint.png"); print("ok")

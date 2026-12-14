"""한 장면 원근 렌더 (12/10) — 사람 리그(caravan_anim) · 블록 모델(blockmodel BM)을 같은 월드에 세우고 카메라 하나로 그림 (z-버퍼 · 원근 텍스처).
월드 좌표: px (1칸 = 16), x 동 · y 위 · z 남, 땅 y = 0.
엔티티 모델 공간(y 아래, 발 y 24, 앞 -z) → 월드: 마크 렌더러와 같은 뒤집기 (x, y) → (-x, 24 - y), 그 다음 몸 방향(yaw: 0 = 북쪽을 봄, 180 = 남쪽)."""
import math, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, "/home/claude/encroach/tools/mobdocs/caravan_merchant"); sys.path.insert(0, "/home/claude/encroach/tools/electric")
import caravan_anim as A
from blockmodel import corners, rot_pt

FLIP = np.array([[-1, 0, 0, 0], [0, -1, 0, 24], [0, 0, 1, 0], [0, 0, 0, 1.0]])
def place(x, z, yaw):
    """yaw 0 = 북(-z)을 봄. 마크 yRot 은 시계 방향(위에서 볼 때) → 월드 y 축으로 -yaw"""
    return A.T(x, 0, z) @ A.RY(-yaw)

class Scene:
    def __init__(s): s.faces = []          # (pts 4 [tl,tr,br,bl] 월드, tex ndarray, src 4, shade, glow)
    def quad(s, pts, tex, src, glow=False):
        s.faces.append((np.array(pts, float), tex, src, glow))
    # ---------------- 사람
    def person(s, pose, body, head_boxes, arm_boxes, pack_boxes, dangle_boxes, x, z, yaw, pack_state=("back", 0, 0, 0)):
        W = place(x, z, yaw) @ FLIP
        F = A.frames(pose)
        def add(M, f0, t0, g, faces):
            for k, tex, a, b, c, d, fc, cen in A.box_faces(M, f0, t0, g, faces):
                w, h = tex.size
                s.faces.append((np.array([a, b, d, c]), np.array(tex.convert("RGBA")), [(0, 0), (w, 0), (w, h), (0, h)], False, cen))
        for part, f0, t0, g, fs in body: add(W @ F[part], f0, t0, g, fs)
        for f0, t0, g, fs in head_boxes: add(W @ F["head"], f0, t0, g, fs)
        for f0, t0, g, fs in arm_boxes: add(W @ F["ra"], f0, t0, g, fs)
        if pack_boxes:
            if pack_state[0] == "back": Mb = W @ F["chest"] @ A.pack_local(pack_state[1], pack_state[2], (pose[3] + pose[27]) * pack_state[3])
            else: Mb = W @ A.ground_matrix(A.T(0, 0, 0))
            for f0, t0, g, fs in pack_boxes: add(Mb, f0, t0, g, fs)
            for f0, t0, g, fs in dangle_boxes: add(Mb @ A.T(0, 10.5, 4.5), f0, t0, g, fs)
    # ---------------- 블록 모델 (BM) — 칸 (cx, cz), 블록 상태 y 회전(도)
    def block(s, bm, cx, cz, yrot=0, dy=0):
        tex = np.array(bm.T.img().convert("RGBA")); tw = tex.shape[1]
        cxw, czw = cx * 16, cz * 16
        for e in bm.els:
            for face, fd in e["faces"].items():
                if fd["texture"] != "#t": continue
                pts = [rot_pt(p, e.get("rotation")) for p in corners(e["from"], e["to"], face)]
                pts = [self_rot(p, yrot) + [cxw, dy, czw] for p in pts]
                u0, v0, u1, v1 = [c * tw / 16 for c in fd["uv"]]
                cen = np.mean([self_rot(rot_pt(p, e.get("rotation")), yrot) + [cxw, dy, czw] for p in (e["from"], e["to"])], axis=0)
                s.faces.append((np.array(pts), tex, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)], bool(e.get("neoforge_data")), cen))
    def ground(s, tex, size=40, tile=4):
        t = np.array(tex.convert("RGBA")); h = size * 16
        n = size // tile
        for i in range(-n, n):
            for j in range(-n, n):
                x0, z0, d = i * tile * 16, j * tile * 16, tile * 16
                s.faces.append((np.array([[x0, 0, z0], [x0 + d, 0, z0], [x0 + d, 0, z0 + d], [x0, 0, z0 + d]], float), t,
                                [(0, 0), (t.shape[1], 0), (t.shape[1], t.shape[0]), (0, t.shape[0])], False, np.array([x0 + d / 2, -1, z0 + d / 2])))

def self_rot(p, yrot):
    """블록 상태 y 회전 (칸 가운데 8,8 기준, 마크처럼 시계 방향)"""
    if not yrot: return np.array(p, float)
    a = math.radians(yrot); x, y, z = p[0] - 8, p[1], p[2] - 8
    return np.array([x * math.cos(a) - z * math.sin(a) + 8, y, x * math.sin(a) + z * math.cos(a) + 8])

def look(cam, target):
    f = np.array(target, float) - cam; f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0]); r /= np.linalg.norm(r)
    u = np.cross(r, f)
    return r, u, f

def coeffs(dst, src):
    Am, B = [], []
    for (x, y), (u, v) in zip(dst, src):
        Am.append([x, y, 1, 0, 0, 0, -u * x, -u * y]); Am.append([0, 0, 0, x, y, 1, -v * x, -v * y]); B += [u, v]
    return np.linalg.solve(np.array(Am, float), np.array(B, float))

def render(scene, cam, target, W=1600, H=900, fov=70, sky=((150, 160, 168), (196, 190, 176)), bg=None, fog=(160, 900, 0.55)):
    cam = np.array(cam, float); r, u, f = look(cam, target)
    foc = (H / 2) / math.tan(math.radians(fov / 2))
    rgb = np.zeros((H, W, 3), np.float32); zb = np.full((H, W), 1e9, np.float32)
    if bg is not None: rgb[:] = np.array(bg.convert("RGB").resize((W, H)), np.float32)
    else:
        for y in range(H):
            t = y / H; rgb[y, :] = [sky[0][k] + (sky[1][k] - sky[0][k]) * t for k in range(3)]
    L = np.array([0.35, 0.85, -0.4]); L /= np.linalg.norm(L)
    for item in scene.faces:
        pts, tex, src, glow, cen = item
        P = [(np.dot(p - cam, r), np.dot(p - cam, u), np.dot(p - cam, f)) for p in pts]
        if min(q[2] for q in P) < 1.0: continue                                   # 카메라 뒤 · 너무 가까움
        n = np.cross(pts[1] - pts[0], pts[3] - pts[0]); nl = np.linalg.norm(n)
        if nl < 1e-9: continue
        n /= nl
        mid = pts.mean(axis=0)
        if np.dot(n, mid - cen) < 0: n = -n                                       # 바깥쪽
        if np.dot(n, mid - cam) > 0 and np.linalg.norm(mid - cen) > 1e-3: continue   # 뒷면
        scr = [(W / 2 + q[0] / q[2] * foc, H / 2 - q[1] / q[2] * foc) for q in P]
        xs = [p[0] for p in scr]; ys = [p[1] for p in scr]
        bx0, by0, bx1, by1 = max(0, int(min(xs)) - 1), max(0, int(min(ys)) - 1), min(W, int(max(xs)) + 2), min(H, int(max(ys)) + 2)
        if bx1 - bx0 < 1 or by1 - by0 < 1: continue
        try: c = coeffs(scr, src)
        except np.linalg.LinAlgError: continue
        X, Y = np.meshgrid(np.arange(bx0, bx1) + 0.5, np.arange(by0, by1) + 0.5)
        den = c[6] * X + c[7] * Y + 1
        U = (c[0] * X + c[1] * Y + c[2]) / den; V = (c[3] * X + c[4] * Y + c[5]) / den
        us = [q[0] for q in src]; vs = [q[1] for q in src]
        inside = (U >= min(us) - 1e-4) & (U <= max(us) + 1e-4) & (V >= min(vs) - 1e-4) & (V <= max(vs) + 1e-4)
        # 깊이: 화면 점의 시선과 면 평면의 교점 (카메라 공간 z)
        nc = np.array([np.dot(n, r), np.dot(n, u), np.dot(n, f)]); d0 = np.dot(nc, P[0])
        dx = (X - W / 2) / foc; dy = -(Y - H / 2) / foc
        den2 = nc[0] * dx + nc[1] * dy + nc[2]
        with np.errstate(divide="ignore", invalid="ignore"): Z = d0 / den2
        ui = np.clip(np.floor(U).astype(int), 0, tex.shape[1] - 1); vi = np.clip(np.floor(V).astype(int), 0, tex.shape[0] - 1)
        col = tex[vi, ui]
        ok = inside & (col[..., 3] > 10) & (Z > 0) & (Z < zb[by0:by1, bx0:bx1] - 1e-3)
        b = 1.0 if glow else 0.55 + 0.45 * max(0.0, float(np.dot(n, L))) + (0.12 if n[1] > 0.7 else 0)
        fk = np.clip((Z - fog[0]) / fog[1], 0, fog[2])[..., None]
        cc = col[..., :3].astype(np.float32) * min(1.0, b)
        cc = cc * (1 - fk) + np.array(sky[1], np.float32) * fk
        sub = rgb[by0:by1, bx0:bx1]; zs = zb[by0:by1, bx0:bx1]
        sub[ok] = cc[ok]; zs[ok] = Z[ok]
    return Image.fromarray(rgb.clip(0, 255).astype(np.uint8))

"""TaCZ Bedrock geo 미리보기 렌더러 (정사영, z-버퍼, 텍스처, 간단 조명). 게임과 같은 회전 규칙(geolib.Rbed)."""
import json, math, sys
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Rbed, FSPEC, face_t

CORN = {  # 면 꼭짓점 (t 좌표) — 반시계 순서 상관없이 사각형
    'north': [(0, 0, 0), (1, 0, 0), (1, 1, 0), (0, 1, 0)], 'south': [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)],
    'west': [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)], 'east': [(1, 0, 0), (1, 0, 1), (1, 1, 1), (1, 1, 0)],
    'up': [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)], 'down': [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]}

def load(path):
    d = json.load(open(path)); g = d['minecraft:geometry'][0]
    return g, {b['name']: b for b in g['bones']}

def bone_mats(bones, pose=None, hide=()):
    pose = pose or {}; M = {}
    def get(n):
        if n in M: return M[n]
        b = bones[n]; piv = np.array(b.get('pivot', [0, 0, 0]), float)
        R = Rbed(b.get('rotation')); T = np.zeros(3)
        e = pose.get(n)
        if e:
            if 'rot' in e: R = R @ Rbed(e['rot'])
            if 'pos' in e: T = np.asarray(e['pos'], float)
            if 'scale' in e: R = R @ np.diag(np.maximum(np.asarray(e['scale'], float), 1e-4))
        lt = piv - R @ piv + T
        if b.get('parent'):
            PR, Pt = get(b['parent']); M[n] = (PR @ R, PR @ lt + Pt)
        else: M[n] = (R, lt)
        return M[n]
    for n in bones: get(n)
    return M

def hidden(bones, n, hide):
    while n:
        if n in hide: return True
        n = bones[n].get('parent')
    return False

def tris(path, tex, pose=None, hide=()):
    g, bones = load(path); TW = g['description']['texture_width']; TH = g['description']['texture_height']
    T = np.asarray(Image.open(tex).convert('RGBA')).astype(float) if isinstance(tex, str) else tex
    sx, sy = T.shape[1] / TW, T.shape[0] / TH
    M = bone_mats(bones, pose)
    out = []
    def zero(n):
        while n:
            e = (pose or {}).get(n)
            if e and 'scale' in e and min(e['scale']) < 0.01: return True
            n = bones[n].get('parent')
        return False
    for n, b in bones.items():
        if hidden(bones, n, hide) or zero(n): continue
        BR, Bt = M[n]
        for c in b.get('cubes', []):
            o = np.array(c['origin'], float); s = np.array(c['size'], float); inf = c.get('inflate', 0)
            o -= inf; s += 2 * inf
            Rc = Rbed(c.get('rotation')); pc = np.array(c.get('pivot', o + s / 2), float)
            uv = c['uv']
            for f, fu in uv.items():
                if fu.get('uv_size', [0, 0]) == [0, 0]: continue
                ts = np.array(CORN[f], float)
                p = o + ts * s; p = pc + (p - pc) @ Rc.T; p = p @ BR.T + Bt
                ax, sg, fa, fb = FSPEC[f]
                a = np.array([fa(t) for t in ts]); bb = np.array([fb(t) for t in ts])
                U = (fu['uv'][0] + fu['uv_size'][0] * a) * sx; V = (fu['uv'][1] + fu['uv_size'][1] * bb) * sy
                nl = np.zeros(3); nl[ax] = sg; nw = BR @ Rc @ nl; nw = nw / (np.linalg.norm(nw) + 1e-9)
                out.append((p, U, V, nw, n))
    return out, T

def render(path, tex, view, W=1400, H=500, scale=None, center=None, pose=None, hide=(), bg=(0, 0, 0, 0), light=(-0.4, 0.8, 0.45), outline=True, unlit=False):
    """view: 3x3 행렬 (모델 → 화면: x 오른, y 위, z 화면 밖으로). 정사영."""
    Q, T = tris(path, tex, pose, hide)
    TH, TW = T.shape[:2]
    pts = np.concatenate([q[0] for q in Q]) @ view.T
    if center is None: center = (pts.min(0) + pts.max(0)) / 2
    if scale is None:
        ext = pts.max(0) - pts.min(0); scale = 0.9 * min(W / ext[0], H / ext[1])
    img = np.zeros((H, W, 4)); img[:] = bg; Z = np.full((H, W), -1e9)
    L = np.array(light, float); L /= np.linalg.norm(L)
    for p, U, V, nw, bn in Q:
        q = (p @ view.T - center) * scale
        X = q[:, 0] + W / 2; Y = H / 2 - q[:, 1]; D = q[:, 2]
        nv = view @ nw
        if nv[2] <= 1e-6: continue   # 뒷면
        sh = 1.0 if unlit else 0.42 + 0.58 * max(0.0, float(nw @ L)) + 0.12 * max(0.0, float(nw[1]))
        for tri in ((0, 1, 2), (0, 2, 3)):
            xs, ys = X[list(tri)], Y[list(tri)]
            x0, x1 = int(max(0, math.floor(xs.min()))), int(min(W - 1, math.ceil(xs.max())))
            y0, y1 = int(max(0, math.floor(ys.min()))), int(min(H - 1, math.ceil(ys.max())))
            if x1 < x0 or y1 < y0: continue
            gy, gx = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
            (ax_, ay_), (bx_, by_), (cx_, cy_) = [(X[i], Y[i]) for i in tri]
            den = (by_ - cy_) * (ax_ - cx_) + (cx_ - bx_) * (ay_ - cy_)
            if abs(den) < 1e-9: continue
            w0 = ((by_ - cy_) * (gx - cx_) + (cx_ - bx_) * (gy - cy_)) / den
            w1 = ((cy_ - ay_) * (gx - cx_) + (ax_ - cx_) * (gy - cy_)) / den
            w2 = 1 - w0 - w1
            m = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
            if not m.any(): continue
            d = w0 * D[tri[0]] + w1 * D[tri[1]] + w2 * D[tri[2]]
            uu = w0 * U[tri[0]] + w1 * U[tri[1]] + w2 * U[tri[2]]
            vv = w0 * V[tri[0]] + w1 * V[tri[1]] + w2 * V[tri[2]]
            iu = np.clip(np.floor(uu).astype(int), 0, TW - 1); iv = np.clip(np.floor(vv).astype(int), 0, TH - 1)
            px = T[iv, iu]
            m &= px[..., 3] > 8
            sub = Z[y0:y1 + 1, x0:x1 + 1]
            m &= d > sub
            if not m.any(): continue
            sub[m] = d[m]
            col = px[..., :3] * sh
            tgt = img[y0:y1 + 1, x0:x1 + 1]
            tgt[m, :3] = np.clip(col[m], 0, 255); tgt[m, 3] = 255
    if outline:
        a = img[..., 3] > 0
        e = a & ~(np.roll(a, 1, 0) & np.roll(a, -1, 0) & np.roll(a, 1, 1) & np.roll(a, -1, 1))
        img[e, :3] *= 0.35
    return Image.fromarray(img.astype(np.uint8), 'RGBA'), scale, center

# 표준 시점 (모델 → 화면)
def V_right():   # 총의 오른쪽(-x)에서 봄: 총구(-z) 가 화면 오른쪽
    return np.array([[0, 0, -1], [0, 1, 0], [-1, 0, 0]], float)
def V_left():    # 왼쪽(+x)에서, 3면도처럼 좌우 뒤집음 → 총구 화면 왼쪽
    return np.array([[0, 0, 1], [0, 1, 0], [1, 0, 0]], float)
def V_top():     # 위에서: 총구 오른쪽, 총의 왼쪽(+x) 이 화면 위
    return np.array([[0, 0, -1], [1, 0, 0], [0, 1, 0]], float)
def V_front():   # 총구 쪽에서: 총의 왼쪽(+x) 이 화면 오른쪽
    return np.array([[1, 0, 0], [0, 1, 0], [0, 0, -1]], float)
def V_persp(yaw, pitch):
    """회전 후 정사영. yaw: 위축 회전, pitch: 내려다봄."""
    R = np.array(V_right())
    return (rx_(pitch) @ ry_(yaw) @ R)
def rx_(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry_(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])

def render_cam(path, tex, cam, fov=60, W=960, H=540, pose=None, hide=(), bg=(0, 0, 0, 0), light=(-0.4, 0.8, 0.45),
               extra=None, cam_rot=None):
    """1인칭 카메라(cam 위치에서 -z 를 봄, 화면 오른쪽 = 모델 -x). extra: [(p4,U,V,nw,name)] 추가 사각형, cam_rot: 카메라 회전(도)."""
    Q, T = tris(path, tex, pose, hide)
    if extra: Q = Q + extra
    TH, TW = T.shape[:2]
    f = (H / 2) / math.tan(math.radians(fov) / 2)
    img = np.zeros((H, W, 4)); img[:] = bg; Z = np.full((H, W), 1e9)
    L = np.array(light, float); L /= np.linalg.norm(L)
    cam = np.asarray(cam, float)
    CR = Rbed(cam_rot) if cam_rot else np.eye(3)
    NEAR = 0.3
    for p, U, V, nw, bn in Q:
        q = (p - cam) @ CR      # 카메라 회전 역
        dep = -q[:, 2]
        if (dep < NEAR).all(): continue
        # 가까운 면 자르기 (Sutherland-Hodgman)
        poly = [(q[i], dep[i], U[i], V[i]) for i in range(4)]
        if (dep < NEAR).any():
            outp = []
            for i in range(len(poly)):
                A = poly[i]; Bp = poly[(i + 1) % len(poly)]
                ain = A[1] >= NEAR; bin_ = Bp[1] >= NEAR
                if ain: outp.append(A)
                if ain != bin_:
                    t = (NEAR - A[1]) / (Bp[1] - A[1])
                    outp.append((A[0] + (Bp[0] - A[0]) * t, NEAR, A[2] + (Bp[2] - A[2]) * t, A[3] + (Bp[3] - A[3]) * t))
            poly = outp
            if len(poly) < 3: continue
        qq = np.array([pp[0] for pp in poly]); dd = np.array([pp[1] for pp in poly])
        UU = np.array([pp[2] for pp in poly]); VV = np.array([pp[3] for pp in poly])
        X = W / 2 + f * (-qq[:, 0]) / dd; Y = H / 2 - f * qq[:, 1] / dd
        sh = 0.42 + 0.58 * max(0.0, float(nw @ L)) + 0.12 * max(0.0, float(nw[1]))
        for k in range(1, len(poly) - 1):
            tri = (0, k, k + 1)
            xs, ys = X[list(tri)], Y[list(tri)]
            x0, x1 = int(max(0, math.floor(xs.min()))), int(min(W - 1, math.ceil(xs.max())))
            y0, y1 = int(max(0, math.floor(ys.min()))), int(min(H - 1, math.ceil(ys.max())))
            if x1 < x0 or y1 < y0: continue
            gy, gx = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
            (ax_, ay_), (bx_, by_), (cx_, cy_) = [(X[i], Y[i]) for i in tri]
            den = (by_ - cy_) * (ax_ - cx_) + (cx_ - bx_) * (ay_ - cy_)
            if abs(den) < 1e-9: continue
            w0 = ((by_ - cy_) * (gx - cx_) + (cx_ - bx_) * (gy - cy_)) / den
            w1 = ((cy_ - ay_) * (gx - cx_) + (ax_ - cx_) * (gy - cy_)) / den
            w2 = 1 - w0 - w1
            m = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
            if not m.any(): continue
            iz = [1 / dd[i] for i in tri]
            zi = w0 * iz[0] + w1 * iz[1] + w2 * iz[2]
            d = 1 / np.maximum(zi, 1e-9)
            uu = (w0 * UU[tri[0]] * iz[0] + w1 * UU[tri[1]] * iz[1] + w2 * UU[tri[2]] * iz[2]) * d
            vv = (w0 * VV[tri[0]] * iz[0] + w1 * VV[tri[1]] * iz[1] + w2 * VV[tri[2]] * iz[2]) * d
            iu = np.clip(np.floor(np.nan_to_num(uu)).astype(int), 0, TW - 1); iv = np.clip(np.floor(np.nan_to_num(vv)).astype(int), 0, TH - 1)
            px = T[iv, iu]
            m &= px[..., 3] > 8
            sub = Z[y0:y1 + 1, x0:x1 + 1]
            m &= d < sub
            if not m.any(): continue
            sub[m] = d[m]
            tgt = img[y0:y1 + 1, x0:x1 + 1]
            tgt[m, :3] = np.clip(px[..., :3][m] * sh, 0, 255); tgt[m, 3] = 255
    return Image.fromarray(img.astype(np.uint8), 'RGBA')

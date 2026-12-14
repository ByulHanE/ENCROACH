"""재블린 3인칭 자세 미리보기 (요구 #277) — 게임과 같은 식(gunpose IK + PlayerJoints 총 위치)으로 사람 상자 + 실제 재블린 모델을 그림.

총 위치 (게임 PlayerJoints.toHand · TaCZ GunItemTransforms):
  손잡이 관절(Tool_R) → 총구 쪽 2px · 위 2px (×GUN_K) = thirdperson_hand 노드 점, 총 크기 = 표시 크기 0.8 × GUN_K.
  총 모델 축: +x(총 왼쪽) → r, +y → u, −z(앞) → f  (gunpose.gun_frame).
쓰기: python3 jav_tp_preview.py <출력 png> [상태 ...]
"""
import sys, math, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, __file__.rsplit('/', 1)[0]); sys.path.insert(0, __file__.rsplit('/', 2)[0] + '/gunmodel')
import gunpose as GP
from render import tris

ROOT = __file__.rsplit('/tools/', 1)[0]
PACK = ROOT + '/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/'
GEO = PACK + 'geo_models/gun/javelin_geo.json'; TEX = PACK + 'textures/gun/uv/javelin.png'
DISP = 0.8                                   # javelin_display.json thirdperson 크기
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand')

# 사람 상자: (관절, x0, y0, z0, x1, y1, z1, 색)
SKIN, SHIRT, SLEEVE, PANTS, HAIR, BOOT = (206, 160, 128), (92, 104, 72), (82, 94, 64), (64, 66, 74), (70, 50, 34), (44, 40, 36)
BOXES = [('Head', -4, -8, -4, 4, 0, 4, SKIN), ('Head', -4.3, -8.3, -4.3, 4.3, -6, 4.3, HAIR), ('Head', -4.3, -6, -0.5, 4.3, -2, 4.3, HAIR),
         ('Chest', -4, 0, -2, 4, 6, 2, SHIRT), ('Torso', -4, 6, -2, 4, 12, 2, SHIRT),
         ('Arm_R', -8, 0, -2, -4, 6, 2, SLEEVE), ('Hand_R', -8, 6, -2, -4, 9.5, 2, SLEEVE), ('Hand_R', -8, 9.5, -2, -4, 12, 2, SKIN),
         ('Arm_L', 4, 0, -2, 8, 6, 2, SLEEVE), ('Hand_L', 4, 6, -2, 8, 9.5, 2, SLEEVE), ('Hand_L', 4, 9.5, -2, 8, 12, 2, SKIN),
         ('Thigh_R', -3.9, 12, -2, 0.1, 18, 2, PANTS), ('Leg_R', -3.9, 18, -2, 0.1, 22, 2, PANTS), ('Leg_R', -3.9, 22, -2, 0.1, 24, 2, BOOT),
         ('Thigh_L', -0.1, 12, -2, 3.9, 18, 2, PANTS), ('Leg_L', -0.1, 18, -2, 3.9, 22, 2, PANTS), ('Leg_L', -0.1, 22, -2, 3.9, 24, 2, BOOT)]
FACE = [((-2.6, -4.4), (-1.0, -3.4), (30, 30, 40)), ((1.0, -4.4), (2.6, -3.4), (30, 30, 40))]   # 눈 (앞면)

def node_pivot():
    g = json.load(open(GEO))['minecraft:geometry'][0]['bones']
    return np.array([b for b in g if b['name'] == 'thirdperson_hand'][0]['pivot'], float)

def scene(v):
    """자세 값 배열 → 세계(모델 px, y 아래) 사각형 목록 [(꼭짓점 4, 색 또는 (U,V), 법선)] + 총 텍스처"""
    L, root, err = GP.build(v)
    wR, wP = GP.fk(L, root)
    out = []
    def quad_box(j, x0, y0, z0, x1, y1, z1, col):
        R, P, r0 = wR[GP.J[j]], wP[GP.J[j]], GP.REST[GP.J[j]]
        c = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], float)
        w = (c - r0) @ R.T + P
        faces = [(0, 1, 3, 2, (-1, 0, 0)), (4, 5, 7, 6, (1, 0, 0)), (0, 1, 5, 4, (0, -1, 0)), (2, 3, 7, 6, (0, 1, 0)), (0, 2, 6, 4, (0, 0, -1)), (1, 3, 7, 5, (0, 0, 1))]
        for a, b, cc, d, n in faces: out.append((w[[a, b, cc, d]], col, R @ np.array(n, float)))
    for bx in BOXES: quad_box(*bx)
    for (x0, y0), (x1, y1), col in FACE: quad_box('Head', x0, y0, -4.05, x1, y1, -4.0, col)
    # 총
    tR = wR[GP.J['Hand_R']] @ L[GP.J['Tool_R']]           # Tool 세계 회전 = [r?, f, −u] 열
    f = tR[:, 1]; u = -tR[:, 2]; r = np.cross(u, f)
    tool = wP[GP.J['Tool_R']]
    node = tool + GP.GUN_K * (GP.HAND_OFF[0] * f + GP.HAND_OFF[1] * u)
    s = DISP * GP.GUN_K; npv = node_pivot()
    M = np.stack([r, u, -f], 1)                           # 모델 (x, y, z) → 세계
    Q, T = tris(GEO, TEX, hide=HIDE)
    for p, U, V, nw, bn in Q:
        out.append(((p - npv) @ M.T * s + node, (U, V), M @ nw))
    return out, T, err, dict(tool=tool, left=wP[GP.J['Tool_L']], f=f, u=u, r=r, node=node, s=s, npv=npv, M=M)

def view_mat(yaw, pitch=0):
    """세계(y 아래, 앞 −z) → 화면(x 오른, y 위, z 보는 쪽). yaw 0 = 정면(얼굴), 90 = 캐릭터 오른쪽에서"""
    a, b = math.radians(yaw), math.radians(pitch)
    base = np.array([[1, 0, 0], [0, -1, 0], [0, 0, -1]], float)
    Ry = np.array([[math.cos(a), 0, -math.sin(a)], [0, 1, 0], [math.sin(a), 0, math.cos(a)]])
    Rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    return Rx @ Ry @ base

def draw(quads, T, V, W, H, scale, center, bg=(214, 220, 226)):
    img = np.zeros((H, W, 3)); img[:] = bg; Z = np.full((H, W), -1e9)
    TH, TW = T.shape[:2]; Lg = np.array([-0.35, 0.8, 0.5]); Lg /= np.linalg.norm(Lg)
    for p, col, n in quads:
        q = (p @ V.T - center) * scale
        X = q[:, 0] + W / 2; Y = H / 2 - q[:, 1]; D = q[:, 2]
        nv = V @ n
        if nv[2] <= 1e-6: continue
        sh = 0.45 + 0.55 * max(0.0, float(nv @ Lg))
        for tri in ((0, 1, 2), (0, 2, 3)):
            xs, ys = X[list(tri)], Y[list(tri)]
            x0, x1 = int(max(0, math.floor(xs.min()))), int(min(W - 1, math.ceil(xs.max())))
            y0, y1 = int(max(0, math.floor(ys.min()))), int(min(H - 1, math.ceil(ys.max())))
            if x1 < x0 or y1 < y0: continue
            gy, gx = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
            (ax, ay), (bx, by), (cx, cy) = [(X[i], Y[i]) for i in tri]
            den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
            if abs(den) < 1e-9: continue
            w0 = ((by - cy) * (gx - cx) + (cx - bx) * (gy - cy)) / den; w1 = ((cy - ay) * (gx - cx) + (ax - cx) * (gy - cy)) / den; w2 = 1 - w0 - w1
            m = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
            if not m.any(): continue
            d = w0 * D[tri[0]] + w1 * D[tri[1]] + w2 * D[tri[2]]
            sub = Z[y0:y1 + 1, x0:x1 + 1]
            if isinstance(col[0], np.ndarray):
                U, Vv = col
                uu = w0 * U[tri[0]] + w1 * U[tri[1]] + w2 * U[tri[2]]; vv = w0 * Vv[tri[0]] + w1 * Vv[tri[1]] + w2 * Vv[tri[2]]
                px = T[np.clip(vv.astype(int), 0, TH - 1), np.clip(uu.astype(int), 0, TW - 1)]
                m &= px[..., 3] > 8; c = px[..., :3]
            else:
                c = np.broadcast_to(np.array(col, float), d.shape + (3,))
            m &= d > sub
            if not m.any(): continue
            sub[m] = d[m]; img[y0:y1 + 1, x0:x1 + 1][m] = np.clip(c[m] * sh, 0, 255)
    return Image.fromarray(img.astype(np.uint8))

FP = '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'
def font(n):
    import glob
    for f in [FP] + glob.glob('/usr/share/fonts/**/*CJK*Bold*', recursive=True) + glob.glob('/usr/share/fonts/**/*CJK*', recursive=True):
        try: return ImageFont.truetype(f, n)
        except Exception: pass
    return ImageFont.load_default()

def sheet(poses, out, views=((-35, 8, '앞 (오른쪽 비스듬히)'), (-90, 0, '오른쪽 옆'), (35, 8, '앞 (왼쪽 비스듬히)'), (180 + 35, 10, '뒤 (오른쪽 비스듬히)'))):
    W, H, SC = 420, 520, 13.0
    F = font(22); FS = font(17)
    rows = []
    for title, v in poses:
        Q, T, err, info = scene(v)
        row = Image.new('RGB', (W * len(views), H + 40), (30, 32, 36)); d = ImageDraw.Draw(row)
        d.text((10, 6), f'{title}   (IK 손 오차 {err:.2f}px)', font=F, fill=(240, 240, 240))
        for i, (yaw, pitch, name) in enumerate(views):
            V = view_mat(yaw, pitch)
            im = draw(Q, T, V, W, H, SC, np.array([0, -8.0, 0]) @ np.eye(3) if False else V @ np.array([0, 6.0, 0]))
            row.paste(im, (i * W, 40)); ImageDraw.Draw(row).text((i * W + 10, 48), name, font=FS, fill=(30, 30, 30))
        rows.append(row)
    S = Image.new('RGB', (rows[0].width, sum(r.height for r in rows)))
    y = 0
    for r in rows: S.paste(r, (0, y)); y += r.height
    S.save(out); return out

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jtp.png'
    names = sys.argv[2:] or ['aim', 'ready', 'low', 'port']
    style = json.load(open(GP.OUT + '/javelin.json'))
    poses = [(k, np.array(style['states'][k])) for k in names]
    print(sheet(poses, out))

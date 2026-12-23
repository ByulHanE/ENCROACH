"""Bedrock(GeckoLib·TaCZ) geo 모델 읽기 → 레이트레이서 상자. ZeroContact 장비 / TaCZ 총 / LR 장비에 사용."""
import json, re, numpy as np
from PIL import Image
from eng import Box, rx, ry, rz

ZC = '/tmp/zc/assets/zerocontact/'
TZ = '/tmp/tacz/x/assets/tacz/custom/tacz_default_gun/assets/tacz/'
LR = '/tmp/lr/assets/lrtactical/'
YF = np.diag([1.0, -1.0, 1.0])
D2R = np.pi / 180

def _load_json(p):
    txt = open(p, encoding='utf-8').read()
    txt = re.sub(r'^\s*//.*$', '', txt, flags=re.M)
    return json.loads(txt)

_TEX = {}
def tex(p):
    if p not in _TEX: _TEX[p] = np.asarray(Image.open(p).convert('RGBA')).astype(float)
    return _TEX[p]

class Geo:
    def __init__(self, path):
        d = _load_json(path)
        g = d['minecraft:geometry'][0]
        self.tw = g['description'].get('texture_width', 64); self.th = g['description'].get('texture_height', 64)
        self.bones = {b['name']: b for b in g['bones']}
        self.children = {}
        for b in g['bones']:
            self.children.setdefault(b.get('parent'), []).append(b['name'])

def Rb(rot):
    """bedrock 회전(도) → java 쪽(y 아래) 좌표에서의 회전행렬 (GeckoLib 변환 규칙에서 유도)."""
    if not rot: return np.eye(3)
    r = np.array(rot, float) * D2R
    return rz(r[2]) @ ry(-r[1]) @ rx(r[0])

def face_uv_fn(cube, T, tw, th, emit=0.0, E=None):
    TH, TW = T.shape[:2]; sx, sy = TW / tw, TH / th
    size = np.array(cube['size'], float)
    uv = cube.get('uv', [0, 0]); mir = cube.get('mirror', False)
    boxuv = isinstance(uv, list)
    w, h, d = size
    def fn(cc, lp, axl, sgn, hh):
        t = (lp + hh) / (2 * hh)
        tx, ty, tz = t[:, 0], t[:, 1], t[:, 2]   # bedrock cube 좌표 (y 위)
        if mir: tx = 1 - tx
        n = len(t); U = np.zeros(n); V = np.zeros(n); ok = np.ones(n, bool)
        if boxuv:
            u0, v0 = uv
            f4, f5, f6, f7, f8, f9 = u0, u0 + d, u0 + d + w, u0 + d + w + w, u0 + d + w + d, u0 + d + w + d + w
            f10, f11 = v0, v0 + d
            tyd = 1 - ty
            m = (axl == 1) & (sgn > 0); U[m] = f5 + w * tx[m]; V[m] = f10 + d * (1 - tz[m])
            m = (axl == 1) & (sgn < 0); U[m] = f6 + w * tx[m]; V[m] = f11 - d * tz[m]
            m = (axl == 0) & (sgn < 0); U[m] = f4 + d * (1 - tz[m]); V[m] = f11 + h * tyd[m]
            m = (axl == 0) & (sgn > 0); U[m] = f6 + d * tz[m]; V[m] = f11 + h * tyd[m]
            m = (axl == 2) & (sgn < 0); U[m] = f5 + w * tx[m]; V[m] = f11 + h * tyd[m]
            m = (axl == 2) & (sgn > 0); U[m] = f8 + w * (1 - tx[m]); V[m] = f11 + h * tyd[m]
        else:
            spec = {'north': ((axl == 2) & (sgn < 0), tx, 1 - ty), 'south': ((axl == 2) & (sgn > 0), 1 - tx, 1 - ty),
                    'west': ((axl == 0) & (sgn < 0), 1 - tz, 1 - ty), 'east': ((axl == 0) & (sgn > 0), tz, 1 - ty),
                    'up': ((axl == 1) & (sgn > 0), tx, 1 - tz), 'down': ((axl == 1) & (sgn < 0), tx, tz)}
            for k, (m, a, b) in spec.items():
                f = uv.get(k)
                if f is None: ok[m] = False; continue
                u0, v0 = f['uv']; us, vs = f.get('uv_size', [0, 0])
                U[m] = u0 + us * a[m]; V[m] = v0 + vs * b[m]
        iu = np.clip(np.floor(U * sx - 1e-4).astype(int), 0, TW - 1)
        iv = np.clip(np.floor(V * sy - 1e-4).astype(int), 0, TH - 1)
        px = T[iv, iu]
        al = (px[:, 3] > 8) & ok
        em = np.full(n, emit)
        col = px[:, :3]
        if E is not None:
            ep = E[iv, iu]; eo = ep[:, 3] > 8
            col = np.where(eo[:, None], ep[:, :3], col); em = np.where(eo, 1.5, em); al |= eo
        return col, al, em
    return fn

def boxes_under(geo, texpath, root_bone, place, scale=1.0, emit=0.0, skip=()):
    """root_bone 아래 모든 큐브. place(java_local_point_px) → world, place.R = (world ← java local) 회전.
    java local 좌표: root_bone 피벗 기준, x 같음, y 아래(-), z 같음, 단위 px."""
    T = tex(texpath)
    rootP = np.array(geo.bones[root_bone].get('pivot', [0, 0, 0]), float)
    out = []
    def j(p):  # bedrock 절대 → java local
        q = np.asarray(p, float) - rootP; return np.array([q[0], -q[1], q[2]])
    def walk(name, M, o):
        b = geo.bones[name]
        if any(s in name.lower() for s in skip): return
        piv = j(b.get('pivot', rootP))
        R = Rb(b.get('rotation')) if name != root_bone else np.eye(3)
        M2 = M @ R; o2 = o + M @ piv - M2 @ piv     # 피벗 둘레 회전
        for c in b.get('cubes', []):
            org = np.array(c['origin'], float); sz = np.array(c['size'], float); infl = float(c.get('inflate', 0))
            cen_b = org + sz / 2
            cen = j(cen_b)
            Rc = np.eye(3); oc = np.zeros(3)
            if c.get('rotation'):
                cp = j(c.get('pivot', cen_b)); Rc = Rb(c['rotation']); oc = cp - Rc @ cp
            cw = o2 + M2 @ (oc + Rc @ cen)
            Rw = place.R @ M2 @ Rc @ YF
            half = (np.maximum(sz, 0.0) / 2 + infl) / 16 * scale
            half = np.maximum(half, 0.003)
            out.append(Box(place(cw), half, Rw, (128, 128, 128), 0, 0, 0, face_uv_fn(c, T, geo.tw, geo.th, emit)))
        for ch in geo.children.get(name, []): walk(ch, M2, o2)
    walk(root_bone, np.eye(3), np.zeros(3))
    return out

_G = {}
def geo(path):
    if path not in _G: _G[path] = Geo(path)
    return _G[path]

# ---------------- ZeroContact 장비 세트 (ACR 블랙 세트)
ACR_SET = {
    'helmet': ('geo/helmet/helmet_bastion_black.geo.json', 'textures/models/helmet/helmet_bastion_black.png'),
    'vest': ('geo/vest/vest_thor_black.geo.json', 'textures/models/vest/vest_thor_black.png'),
    'rig': ('geo/rigs/rig_fast_tac_vest_olive.geo.json', 'textures/models/rigs/rig_fast_tac_vest_olive.png'),
    'mask': ('geo/mask/mask_cold_fear_black.geo.json', 'textures/models/mask/mask_cold_fear_black.png'),
    'pack': ('geo/backpack/backpack_t20_umbra.geo.json', 'textures/models/backpack/backpack_t20_umbra.png'),
    'armband': ('geo/armband/armband_black.geo.json', 'textures/models/armband/armband_black.png'),
}
BIPED = {'bipedHead': 'head', 'bipedBody': 'body', 'bipedRightArm': 'right_arm', 'bipedLeftArm': 'left_arm',
         'bipedRightLeg': 'right_leg', 'bipedLeftLeg': 'left_leg'}

def gear_hooks(items=('helmet', 'vest', 'rig', 'mask', 'pack', 'armband')):
    """PMC 모델 부위 → (geo, tex, root bone) 목록"""
    out = {}
    for it in items:
        gp, tp = ACR_SET[it]
        g = geo(ZC + gp)
        for bn, part in BIPED.items():
            if bn in g.bones and g.children.get(bn):
                # 비어 있는 뼈만 있는 경우 건너뜀
                has = any(geo_has_cubes(g, c) for c in g.children.get(bn, []))
                if has: out.setdefault(part, []).append((g, ZC + tp, bn))
    return out

def geo_has_cubes(g, name):
    if g.bones[name].get('cubes'): return True
    return any(geo_has_cubes(g, c) for c in g.children.get(name, []))

# ---------------- TaCZ 총
def gun(name='hk416d', lod=True):
    if lod:
        return geo(TZ + f'geo_models/gun/lod/{name}.json'), TZ + f'textures/gun/lod/{name}.png'
    return geo(TZ + f'geo_models/gun/{name}_geo.json'), TZ + f'textures/gun/uv/{name}.png'

def gun_boxes(name, hand_world, Rworld, scale=0.6, lod=True):
    """Rworld: 총 좌표(x 오른쪽, y 위, z 앞) → 세계. 손잡이(thirdperson_hand) 를 hand_world 에."""
    g, tp = gun(name, lod)
    root = [n for n in g.children[None] if n != 'positioning'][0]
    hp = np.array(g.bones['thirdperson_hand']['pivot'], float)
    rp = np.array(g.bones[root].get('pivot', [0, 0, 0]), float)
    # bedrock 총: 앞 = -z, 위 = +y. java local(y 아래) 에서 앞 = -z, 위 = -y.
    # 총 좌표(x 오른, y 위, z 앞) ← java local : x→-x? (오른쪽은 bedrock -x 로 봄) y→-y, z→-z
    Gm = np.diag([1.0, -1.0, -1.0])
    def place(p):
        q = (p + np.array([rp[0] - hp[0], -(rp[1] - hp[1]), rp[2] - hp[2]])) / 16 * scale
        return hand_world + Rworld @ (Gm @ q)
    place.R = Rworld @ Gm
    return boxes_under(g, tp, root, place, scale)

def item_boxes(path, texpath, bone, pos, Rworld, scale=1.0):
    """임의 geo 의 bone 아래 큐브를 bone 피벗이 pos 에 오도록 (Rworld: x 오른, y 위, z 앞)."""
    g = geo(path)
    Gm = np.diag([1.0, -1.0, -1.0])
    def place(p):
        return np.asarray(pos, float) + Rworld @ (Gm @ (p / 16 * scale))
    place.R = Rworld @ Gm
    return boxes_under(g, texpath, bone, place, scale)

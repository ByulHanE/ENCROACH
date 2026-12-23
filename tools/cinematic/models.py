"""모드 Java 모델(createBodyLayer)을 그대로 읽어 레이트레이서용 상자로 바꿈. 텍스처·UV 그대로."""
import re, numpy as np
from PIL import Image
from eng import Box, rx, ry, rz

SRC = '/home/claude/encroach/src/main/java/com/example/encroach/client/model/'
TEXD = '/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/'
NUM = r'-?\d+(?:\.\d+)?(?:[eE]-?\d+)?[fFdD]?'

def fnum(s): return float(s.rstrip('fFdD'))

class Part:
    def __init__(s, name, parent, cubes, off, rot):
        s.name, s.parent, s.cubes, s.off, s.rot = name, parent, cubes, np.array(off, float), np.array(rot, float)
        s.children = []

def parse_cubes(chain, defs):
    cubes = []; u = v = 0; mirror = False
    for m in re.finditer(r'\.(texOffs|mirror|addBox)\(([^()]*(?:\([^()]*\)[^()]*)*)\)', chain):
        k, a = m.group(1), m.group(2)
        if k == 'texOffs':
            u, v = [fnum(x) for x in re.findall(NUM, a)[:2]]
        elif k == 'mirror':
            mirror = (a.strip() != 'false')
        else:
            a2 = re.sub(r'^\s*"[^"]*"\s*,', '', a)
            infl = np.zeros(3)
            dm = re.search(r'new CubeDeformation\(([^)]*)\)', a2)
            if dm:
                vals = [fnum(x) for x in re.findall(NUM, dm.group(1))]
                infl = np.array(vals * 3 if len(vals) == 1 else vals[:3]); a2 = a2[:dm.start()]
            else:
                names = re.findall(r'\b([A-Z][A-Z_0-9]*)\s*$', a2.strip().rstrip(','))
                if names and names[0] in defs:
                    infl = defs[names[0]]; a2 = re.sub(r',\s*' + names[0] + r'\s*$', '', a2.strip())
            nums = [fnum(x) for x in re.findall(NUM, a2)]
            x, y, z, w, h, d = nums[:6]
            cubes.append(dict(u=u, v=v, min=np.array([x, y, z]), size=np.array([w, h, d]), infl=infl, mirror=mirror))
    return cubes

def load(cls, method='createBodyLayer'):
    src = open(SRC + cls + '.java', encoding='utf-8').read() if '/' not in cls else open(cls, encoding='utf-8').read()
    i = src.index(method + '(')
    j = src.index('LayerDefinition.create(', i)
    body = src[i:j]
    tw, th = [int(x) for x in re.findall(r'\d+', src[j:j + 80])[-2:]]
    defs = {}
    for m in re.finditer(r'(\w+)\s*=\s*new CubeDeformation\(([^)]*)\)', body):
        vals = [fnum(x) for x in re.findall(NUM, m.group(2))]; defs[m.group(1)] = np.array(vals * 3 if len(vals) == 1 else vals[:3])
    rootvar = re.search(r'PartDefinition\s+(\w+)\s*=\s*\w+\.getRoot\(\)', body).group(1)
    var2name = {rootvar: None}
    parts = {}
    stmt = re.compile(r'(?:PartDefinition\s+(\w+)\s*=\s*)?(\w+)\.addOrReplaceChild\(\s*"(\w+)"\s*,\s*CubeListBuilder\.create\(\)(.*?),\s*PartPose\.(\w+)\(([^)]*)\)\s*\)\s*;', re.S)
    for m in stmt.finditer(body):
        var, pvar, name, chain, ptype, pargs = m.groups()
        parent = var2name.get(pvar, None) if pvar != rootvar else None
        key = name if parent is None else parent + '/' + name
        a = [fnum(x) for x in re.findall(NUM, pargs)]
        if ptype == 'offset': off, rot = a[:3], [0, 0, 0]
        elif ptype == 'offsetAndRotation': off, rot = a[:3], a[3:6]
        elif ptype == 'rotation': off, rot = [0, 0, 0], a[:3]
        else: off, rot = [0, 0, 0], [0, 0, 0]
        p = Part(key, parent, parse_cubes(chain, defs), off, rot)
        parts[key] = p
        if parent: parts[parent].children.append(key)
        if var: var2name[var] = key
    return dict(parts=parts, tw=tw, th=th)

_TEX = {}
def tex(name):
    if name not in _TEX:
        im = np.asarray(Image.open(name if name.startswith('/') else TEXD + name).convert('RGBA')).astype(float)
        _TEX[name] = im
    return _TEX[name]

def solid_fn(cube):
    col = np.array(cube['solid'], float); var = cube.get('var', 0.1); dec = cube.get('decal'); em0 = cube.get('emit', 0.0)
    def fn(cc, lp, axl, sgn, hh):
        t = (lp + hh) / (2 * hh)
        q = np.floor(t * np.maximum(cube['size'], 1)[None]).astype(int)
        n = ((q[:, 0] * 73 + q[:, 1] * 37 + q[:, 2] * 101 + int(col.sum())) % 17) / 16.0
        c = col[None] * (1 + (n[:, None] - 0.5) * 2 * var)
        em = np.full(len(t), em0)
        if dec is not None: c, em = dec(c, t, axl, sgn, em)
        return c, np.ones(len(t), bool), em
    return fn

def uv_fn(cube, T, E, tw, th, emit_gain=1.6):
    u0, v0 = cube['u'], cube['v']; w, h, d = cube['size']; mn = cube['min']; mir = cube['mirror']
    TH, TW = T.shape[:2]; sx, sy = TW / tw, TH / th
    f4, f5, f6, f7, f8, f9 = u0, u0 + d, u0 + d + w, u0 + d + w + w, u0 + d + w + d, u0 + d + w + d + w
    f10, f11, f12 = v0, v0 + d, v0 + d + h
    def fn(cc, lp, axl, sgn, hh):
        t = (lp + hh) / (2 * hh)
        tx, ty, tz = t[:, 0], t[:, 1], t[:, 2]
        if mir: tx = 1 - tx
        s = sgn.copy()
        if mir: s = np.where(axl == 0, -s, s)
        U = np.zeros(len(t)); V = np.zeros(len(t))
        # y- DOWN(top region)
        m = (axl == 1) & (s < 0); U[m] = f5 + w * tx[m]; V[m] = f10 + d * (1 - tz[m])
        m = (axl == 1) & (s > 0); U[m] = f6 + w * tx[m]; V[m] = f11 - d * tz[m]
        m = (axl == 0) & (s < 0); U[m] = f4 + d * (1 - tz[m]); V[m] = f11 + h * ty[m]
        m = (axl == 0) & (s > 0); U[m] = f6 + d * tz[m]; V[m] = f11 + h * ty[m]
        m = (axl == 2) & (s < 0); U[m] = f5 + w * tx[m]; V[m] = f11 + h * ty[m]
        m = (axl == 2) & (s > 0); U[m] = f8 + w * (1 - tx[m]); V[m] = f11 + h * ty[m]
        iu = np.clip(np.floor(U * sx - 1e-4).astype(int), 0, TW - 1)
        iv = np.clip(np.floor(V * sy - 1e-4).astype(int), 0, TH - 1)
        px = T[iv, iu]
        col = px[:, :3]; al = px[:, 3] > 8
        em = np.zeros(len(t))
        if E is not None:
            ep = E[iv, iu]; eo = ep[:, 3] > 8
            col = np.where(eo[:, None], ep[:, :3], col); em = np.where(eo, emit_gain, 0.0)
            al = al | eo
        return col, al, em
    return fn

def Rzyx(r):
    return rz(r[2]) @ ry(r[1]) @ rx(r[0])

S_FLIP = np.diag([-1.0, -1.0, 1.0])

def build(model, texname, pos, yaw=0.0, pose=None, root=None, eyes=None, scale=1.0, hide=(), lift=0.0, frame=None, emit_gain=1.6, rootoff=None, extra=None):
    """frame: animjs 결과(부위키 → [x,y,z,xr,yr,zr,xs,ys,zs,vis]); pose: 추가 회전 {key|짧은이름: (dx,dy,dz)}"""
    pose = pose or {}
    parts = model['parts']; tw, th = model['tw'], model['th']
    import os as _os
    T = tex(texname); E = tex(eyes) if (eyes and _os.path.exists(eyes if eyes.startswith('/') else TEXD + eyes)) else None
    Ryaw = ry(np.pi + yaw)
    Rent = Ryaw @ (root if root is not None else np.eye(3))
    pos = np.asarray(pos, float)
    if rootoff is not None: pos = pos + Ryaw @ np.asarray(rootoff, float)
    out = []
    xtra = extra or {}
    def walk(key, M, o):
        p = parts[key]
        if any(key == hdn or key.startswith(hdn + '/') or key.split('/')[-1] == hdn for hdn in hide): return
        rot = p.rot.copy(); off = p.off.copy(); sc = np.ones(3)
        if frame is not None and key in frame:
            fv = frame[key]
            off = np.array(fv[0:3], float); rot = np.array(fv[3:6], float); sc = np.array(fv[6:9], float)
            if fv[9] == 0: return
        ps = pose.get(key) or pose.get(key.split('/')[-1])
        if ps is not None:
            if isinstance(ps, dict):
                if 'rot' in ps: rot = np.array(ps['rot'], float)
                if 'add' in ps: rot = rot + np.array(ps['add'], float)
                if 'off' in ps: off = np.array(ps['off'], float)
                if 'offadd' in ps: off = off + np.array(ps['offadd'], float)
            else: rot = rot + np.array(ps, float)
        if np.abs(sc).min() < 1e-3: return
        M2 = M @ Rzyx(rot) @ np.diag(sc); o2 = o + M @ off
        if key in xtra: xtra[key](M2, o2, lambda P: pos + Rent @ (S_FLIP @ P / 16 * scale + np.array([0, (1.501 + lift) * scale, 0])), Rent @ S_FLIP)
        for c in p.cubes + extra_cubes(key):
            g = c['infl']; size = c['size']; mn = c['min']
            cen = mn + size / 2
            Q, Rr = np.linalg.qr(M2)
            sg = np.sign(np.diag(Rr)); sg[sg == 0] = 1
            Q = Q * sg; colsc = np.abs(np.diag(Rr))
            half = (size / 2 + g) * colsc / 16 * scale
            half = np.maximum(half, 0.0012)
            pc = o2 + M2 @ cen
            wc = pos + Rent @ (S_FLIP @ pc / 16 * scale + np.array([0, (1.501 + lift) * scale, 0]))
            Rw = Rent @ S_FLIP @ Q
            out.append(Box(wc, half, Rw, (128, 128, 128), 0, 0, 0, solid_fn(c) if 'solid' in c else uv_fn(c, T, E, tw, th, emit_gain)))
        for ch in p.children: walk(ch, M2, o2)
    for k, p in parts.items():
        if p.parent is None: walk(k, np.eye(3), np.zeros(3))
    return out

GEAR = {}
def extra_cubes(key):
    return GEAR.get('_active', {}).get(key, [])

HUMANOID = None
def humanoid():
    """플레이어/PMC 사람 모델 (바닐라 HumanoidModel 64x64 + 모자층)."""
    global HUMANOID
    if HUMANOID: return HUMANOID
    def P(name, u, v, box, off, infl=0.0):
        return Part(name, None, [dict(u=u, v=v, min=np.array(box[:3], float), size=np.array(box[3:], float), infl=np.full(3, infl), mirror=False)], off, [0, 0, 0])
    ps = [P('head', 0, 0, (-4, -8, -4, 8, 8, 8), (0, 0, 0)), P('hat', 32, 0, (-4, -8, -4, 8, 8, 8), (0, 0, 0), 0.5),
          P('body', 16, 16, (-4, 0, -2, 8, 12, 4), (0, 0, 0)), P('jacket', 16, 32, (-4, 0, -2, 8, 12, 4), (0, 0, 0), 0.25),
          P('right_arm', 40, 16, (-3, -2, -2, 4, 12, 4), (-5, 2, 0)), P('left_arm', 32, 48, (-1, -2, -2, 4, 12, 4), (5, 2, 0)),
          P('right_leg', 0, 16, (-2, 0, -2, 4, 12, 4), (-1.9, 12, 0)), P('left_leg', 16, 48, (-2, 0, -2, 4, 12, 4), (1.9, 12, 0)),
          P('right_sleeve', 40, 32, (-3, -2, -2, 4, 12, 4), (-5, 2, 0), 0.25), P('left_sleeve', 48, 48, (-1, -2, -2, 4, 12, 4), (5, 2, 0), 0.25),
          P('right_pants', 0, 32, (-2, 0, -2, 4, 12, 4), (-1.9, 12, 0), 0.25), P('left_pants', 0, 48, (-2, 0, -2, 4, 12, 4), (1.9, 12, 0), 0.25)]
    HUMANOID = dict(parts={p.name: p for p in ps}, tw=64, th=64)
    return HUMANOID

def humanoid_pose(head=(0, 0, 0), ra=(0, 0, 0), la=(0, 0, 0), rl=(0, 0, 0), ll=(0, 0, 0), body=(0, 0, 0)):
    d = dict(head=head, hat=head, right_arm=ra, right_sleeve=ra, left_arm=la, left_sleeve=la,
             right_leg=rl, right_pants=rl, left_leg=ll, left_pants=ll, body=body, jacket=body)
    return d

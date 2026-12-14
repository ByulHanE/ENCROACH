"""잠식 총기 모델 공용 도구 — TaCZ Bedrock geo 를 코드로 만들고, UV 를 자동 배치하고, 위치 지도(텍스처 칠하기용)를 만든다.

좌표: 총 설계는 cm (X = 개머리 끝 0 → 총구, Y = 위, Z = 총의 왼쪽 +).
geo 변환: gx = Z*S, gy = Y0 + (Y-YB)*S, gz = Z0 - X*S  (TaCZ: 앞 = -z, 위 = +y, 총의 왼쪽 = +x)
"""
import json, math
import numpy as np

D2R = math.pi / 180
def rx(a): c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a): c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a): c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def Rbed(rot):
    """bedrock 회전값(도) → bedrock 좌표(y 위) 회전행렬. (geo.py / TaCZ 규칙: java 쪽 rz(r2)ry(-r1)rx(r0), y 뒤집기)"""
    if rot is None or len(rot) == 0: return np.eye(3)
    r0, r1, r2 = [v * D2R for v in rot]
    return rz(-r2) @ ry(r1) @ rx(-r0)

FACES = ['north', 'south', 'west', 'east', 'up', 'down']
# face → (축, 부호, a(t), b(t))  t = 큐브 안 0..1 좌표 (bedrock 축)
FSPEC = {
    'north': (2, -1, lambda t: t[0], lambda t: 1 - t[1]),
    'south': (2, +1, lambda t: 1 - t[0], lambda t: 1 - t[1]),
    'west': (0, -1, lambda t: 1 - t[2], lambda t: 1 - t[1]),
    'east': (0, +1, lambda t: t[2], lambda t: 1 - t[1]),
    'up': (1, +1, lambda t: t[0], lambda t: 1 - t[2]),
    'down': (1, -1, lambda t: t[0], lambda t: t[2]),
}
def face_t(face, a, b):
    """면 위 (a,b) → 큐브 안 t(3)."""
    ax, sg, _, _ = FSPEC[face]
    t = np.zeros(np.broadcast(a, b).shape + (3,))
    fixed = 1.0 if sg > 0 else 0.0
    if face == 'north': t[..., 0] = a; t[..., 1] = 1 - b; t[..., 2] = 0
    if face == 'south': t[..., 0] = 1 - a; t[..., 1] = 1 - b; t[..., 2] = 1
    if face == 'west': t[..., 2] = 1 - a; t[..., 1] = 1 - b; t[..., 0] = 0
    if face == 'east': t[..., 2] = a; t[..., 1] = 1 - b; t[..., 0] = 1
    if face == 'up': t[..., 0] = a; t[..., 2] = 1 - b; t[..., 1] = 1
    if face == 'down': t[..., 0] = a; t[..., 2] = b; t[..., 1] = 0
    return t
def face_dims(face, size):
    w, h, d = size
    return {'north': (w, h), 'south': (w, h), 'west': (d, h), 'east': (d, h), 'up': (w, d), 'down': (w, d)}[face]

class Model:
    def __init__(self, ident, S, Z0, Y0, YB, lod=False, lod_skip=()):
        self.lod = lod; self.lod_skip = set(lod_skip)
        self.ident = ident; self.S = S; self.Z0 = Z0; self.Y0 = Y0; self.YB = YB
        self.bones = {}; self.order = []
        self.cubes = []   # (bone, cube dict, meta)
    # ---- 좌표
    def g(self, X, Y, Z=0.0):
        return np.array([Z * self.S, self.Y0 + (Y - self.YB) * self.S, self.Z0 - X * self.S])
    def bone(self, name, parent=None, pivot=(0, 0, 0), rot=None, geo_pivot=True):
        p = list(map(float, pivot))
        b = {'name': name, 'pivot': [round(v, 5) for v in p]}
        if parent: b['parent'] = parent
        if rot: b['rotation'] = [round(v, 4) for v in rot]
        self.bones[name] = b; self.order.append(name); return name
    def bone_cm(self, name, parent, X, Y, Z=0.0, rot=None):
        return self.bone(name, parent, self.g(X, Y, Z), rot)
    # ---- 큐브 (geo 단위)
    def cube_geo(self, bone, lo, hi, mat, part, faces=FACES, rot=None, pivot=None, inflate=0.0):
        if self.lod and (part in self.lod_skip or bone in self.lod_skip): return None
        lo0 = np.asarray(lo, float); hi0 = np.asarray(hi, float)
        lo = np.minimum(lo0, hi0); hi = np.maximum(lo0, hi0)
        c = {'origin': [round(float(v), 5) for v in lo], 'size': [round(float(v), 5) for v in (np.asarray(hi) - lo)]}
        if rot is not None and any(abs(v) > 1e-6 for v in rot):
            c['pivot'] = [round(float(v), 5) for v in (pivot if pivot is not None else (lo + hi) / 2)]
            c['rotation'] = [round(float(v), 4) for v in rot]
        if inflate: c['inflate'] = inflate
        self.cubes.append((bone, c, {'mat': mat, 'part': part, 'faces': list(faces)}))
        return c
    # ---- 큐브 (cm 범위)
    def box(self, bone, X0, X1, Y0, Y1, Z0, Z1, mat, part, faces=FACES, rot=None, pivot_cm=None):
        a = self.g(X0, Y0, Z0); b = self.g(X1, Y1, Z1)
        lo = np.minimum(a, b); hi = np.maximum(a, b)
        piv = self.g(*pivot_cm) if pivot_cm is not None else None
        return self.cube_geo(bone, lo, hi, mat, part, faces, rot, piv)
    def tube(self, bone, X0, X1, Yc, Zc, r, n, mat, part, caps=(True, True), phase=0.0):
        """길이 방향(geo z) n각 원통. n/2 개 판. r = 꼭짓점 아닌 면까지 거리(apothem)."""
        if self.lod: n = min(n, 8 if r > 0.6 else 4)
        S = self.S; c = self.g(0, Yc, Zc); za = self.g(X1, Yc, Zc)[2]; zb = self.g(X0, Yc, Zc)[2]
        s = 2 * r * math.tan(math.pi / n) * S; R = r * S
        faces = ['up', 'down'] + (['north'] if caps[1] else []) + (['south'] if caps[0] else [])
        for i in range(n // 2):
            ang = phase + i * 360.0 / n
            lo = np.array([c[0] - s / 2, c[1] - R, min(za, zb)]); hi = np.array([c[0] + s / 2, c[1] + R, max(za, zb)])
            self.cube_geo(bone, lo, hi, mat, part, faces, [0, 0, ang], np.array([c[0], c[1], (za + zb) / 2]))
    def vtube(self, bone, Xc, Y0, Y1, Zc, r, n, mat, part, caps=(True, True), phase=0.0):
        """세로(geo y) n각 기둥."""
        if self.lod: n = min(n, 8 if r > 0.6 else 4)
        S = self.S; c = self.g(Xc, 0, Zc); ya = self.g(0, Y0)[1]; yb = self.g(0, Y1)[1]
        s = 2 * r * math.tan(math.pi / n) * S; R = r * S
        faces = ['north', 'south'] + (['down'] if caps[0] else []) + (['up'] if caps[1] else [])
        for i in range(n // 2):
            ang = phase + i * 360.0 / n
            lo = np.array([c[0] - s / 2, ya, c[2] - R]); hi = np.array([c[0] + s / 2, yb, c[2] + R])
            self.cube_geo(bone, lo, hi, mat, part, faces, [0, ang, 0], np.array([c[0], (ya + yb) / 2, c[2]]))
    def ltube(self, bone, Xc, Yc, Z0, Z1, r, n, mat, part, caps=(True, True), phase=0.0):
        """좌우(geo x) n각 기둥."""
        if self.lod: n = min(n, 8 if r > 0.6 else 4)
        S = self.S; c = self.g(Xc, Yc, 0); xa = Z0 * S; xb = Z1 * S
        s = 2 * r * math.tan(math.pi / n) * S; R = r * S
        faces = ['north', 'south'] + (['west'] if caps[0] else []) + (['east'] if caps[1] else [])
        for i in range(n // 2):
            ang = phase + i * 360.0 / n
            lo = np.array([min(xa, xb), c[1] - R, c[2] - s / 2]); hi = np.array([max(xa, xb), c[1] + R, c[2] + s / 2])
            self.cube_geo(bone, lo, hi, mat, part, ['up', 'down'] + (['west'] if caps[0] else []) + (['east'] if caps[1] else []),
                          [ang, 0, 0], np.array([(xa + xb) / 2, c[1], c[2]]))
    def rod(self, parent, name, P0, P1, Zc, r, n, mat, part, caps=(True, True)):
        """X-Y 평면에서 비스듬한 막대: 회전한 자식 뼈 + 길이방향 tube."""
        p0 = self.g(P0[0], P0[1], Zc); p1 = self.g(P1[0], P1[1], Zc)
        d = p1 - p0; L = float(np.linalg.norm(d))
        ang = math.degrees(math.atan2(d[1], d[2]))   # +z 를 +y 쪽으로
        self.bone(name, parent, p0, [ang, 0, 0])
        S = self.S; s = 2 * r * math.tan(math.pi / n) * S; R = r * S
        faces = ['up', 'down'] + (['south'] if caps[1] else []) + (['north'] if caps[0] else [])
        for i in range(n // 2):
            lo = np.array([p0[0] - s / 2, p0[1] - R, p0[2]]); hi = np.array([p0[0] + s / 2, p0[1] + R, p0[2] + L])
            self.cube_geo(name, lo, hi, mat, part, faces, [0, 0, i * 360.0 / n], np.array([p0[0], p0[1], p0[2] + L / 2]))
        return name

    def rod3(self, parent, name, P0, P1, r, n, mat, part, caps=(True, True)):
        """3차원 비스듬한 막대 (cm 점 P0→P1). 뼈 두 개: 좌우 돌림(y) → 위아래 기울임(x)."""
        if self.lod: n = min(n, 8 if r > 0.6 else 4)
        p0 = self.g(*P0); p1 = self.g(*P1)
        d = p1 - p0; L = float(np.linalg.norm(d)); u = d / L
        pitch = math.degrees(math.asin(max(-1.0, min(1.0, u[1])))); yaw = math.degrees(math.atan2(u[0], u[2]))
        self.bone(name + '_y', parent, p0, [0, yaw, 0])
        self.bone(name, name + '_y', p0, [pitch, 0, 0])
        S = self.S; s = 2 * r * math.tan(math.pi / n) * S; R = r * S
        faces = ['up', 'down'] + (['south'] if caps[1] else []) + (['north'] if caps[0] else [])
        for i in range(n // 2):
            lo = np.array([p0[0] - s / 2, p0[1] - R, p0[2]]); hi = np.array([p0[0] + s / 2, p0[1] + R, p0[2] + L])
            self.cube_geo(name, lo, hi, mat, part, faces, [0, 0, i * 360.0 / n], np.array([p0[0], p0[1], p0[2] + L / 2]))
        return name

    # ---- 변환 (rest pose)
    def bone_mats(self, pose=None):
        pose = pose or {}
        M = {}
        def get(name):
            if name in M: return M[name]
            b = self.bones[name]
            piv = np.array(b['pivot'], float)
            rot = list(b.get('rotation', [0, 0, 0]))
            extra = pose.get(name)
            R = Rbed(rot); T = np.zeros(3)
            if extra:
                if 'rot' in extra: R = R @ Rbed(extra['rot'])
                if 'pos' in extra: T = np.asarray(extra['pos'], float)
            loc_R = R; loc_t = piv - R @ piv + T
            if b.get('parent'):
                PR, Pt = get(b['parent'])
                M[name] = (PR @ loc_R, PR @ loc_t + Pt)
            else:
                M[name] = (loc_R, loc_t)
            return M[name]
        for n in self.order: get(n)
        return M
    def cube_xform(self, c, M_bone):
        """큐브 안 t(0..1) → 모델 좌표 함수, 회전행렬."""
        BR, Bt = M_bone
        o = np.array(c['origin'], float); s = np.array(c['size'], float); inf = c.get('inflate', 0.0)
        o = o - inf; s = s + 2 * inf
        Rc = Rbed(c.get('rotation')); pc = np.array(c.get('pivot', o + s / 2), float)
        def f(t):
            p = o + t * s
            p = pc + (p - pc) @ Rc.T
            return p @ BR.T + Bt
        return f, BR @ Rc

    # ---- UV 배치 + 위치지도
    def layout(self, TW=256, TH=256, D=None, small_px=3, shared=None, shared_parts=('arm',), tiny_shared=True):
        """면마다 텍스처 자리. 작은 면은 재질 공용 자리(shared)."""
        M = self.bone_mats()
        mats = sorted({m['mat'] for _, _, m in self.cubes})
        rects = []   # (h, w, idx, face)
        for i, (bn, c, m) in enumerate(self.cubes):
            for f in m['faces']:
                fw, fh = face_dims(f, c['size'])
                rects.append((fw, fh, i, f))
        def try_pack(D):
            sw = 6   # 공용 자리 크기
            # 공용 자리: 위쪽 한 줄
            shared_pos = {}
            x = 0; y = 0
            for k in mats:
                if x + sw > TW: x = 0; y += sw
                shared_pos[k] = (x, y); x += sw
            top = y + sw
            big = []; small = []
            for fw, fh, i, f in rects:
                pw = int(math.ceil(fw * D - 1e-6)); ph = int(math.ceil(fh * D - 1e-6))
                if self.cubes[i][2]['part'] in shared_parts or max(pw, ph) < small_px or tiny_shared and min(fw, fh) * D < 1.0 and max(pw, ph) < 8: small.append((i, f))
                else: big.append((max(pw, 1), max(ph, 1), i, f))
            big.sort(key=lambda r: (-r[1], -r[0]))
            place = {}
            x = 0; y = top; rowh = 0
            for pw, ph, i, f in big:
                if pw > TW: return None
                if x + pw > TW: x = 0; y += rowh; rowh = 0
                if y + ph > TH: return None
                place[(i, f)] = (x, y, pw, ph); x += pw; rowh = max(rowh, ph)
            return place, small, shared_pos, sw
        if D is None:
            for D in [20, 18, 16, 14, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2.5, 2, 1.5, 1]:
                r = try_pack(D)
                if r: break
        else:
            r = try_pack(D)
        place, small, shared_pos, sw = r
        self.D = D; self.TW = TW; self.TH = TH
        # uv 기록
        for i, (bn, c, m) in enumerate(self.cubes):
            uv = {}
            for f in m['faces']:
                if (i, f) in place:
                    x, y, pw, ph = place[(i, f)]
                    uv[f] = {'uv': [x, y], 'uv_size': [pw, ph]}
                else:
                    sx, sy = shared_pos[m['mat']]
                    uv[f] = {'uv': [sx + 1, sy + 1], 'uv_size': [sw - 2, sw - 2]}
            c['uv'] = uv
        # 위치지도: 텍스처 픽셀 → 모델 좌표, 법선, 재질, 부품
        P = np.full((TH, TW, 3), np.nan); N = np.zeros((TH, TW, 3)); MAT = np.full((TH, TW), -1, int)
        PART = np.full((TH, TW), -1, int); AB = np.zeros((TH, TW, 2)); FW = np.zeros((TH, TW, 2))
        parts = sorted({m['part'] for _, _, m in self.cubes})
        for k in mats:
            sx, sy = shared_pos[k]; MAT[sy:sy + sw, sx:sx + sw] = mats.index(k)
        for (i, f), (x, y, pw, ph) in place.items():
            bn, c, m = self.cubes[i]
            fxf, R = self.cube_xform(c, M[bn])
            ys, xs = np.mgrid[y:y + ph, x:x + pw]
            a = (xs + 0.5 - x) / pw; b = (ys + 0.5 - y) / ph
            t = face_t(f, a, b)
            P[y:y + ph, x:x + pw] = fxf(t)
            ax, sg, _, _ = FSPEC[f]; nl = np.zeros(3); nl[ax] = sg
            N[y:y + ph, x:x + pw] = R @ nl
            MAT[y:y + ph, x:x + pw] = mats.index(m['mat']); PART[y:y + ph, x:x + pw] = parts.index(m['part'])
            AB[y:y + ph, x:x + pw, 0] = a; AB[y:y + ph, x:x + pw, 1] = b
            fw, fh = face_dims(f, c['size']); FW[y:y + ph, x:x + pw] = (fw, fh)
        self.maps = dict(P=P, N=N, MAT=MAT, PART=PART, AB=AB, FW=FW, mats=mats, parts=parts)
        return D

    def export(self, path, extra_desc=None):
        bones = []
        for n in self.order:
            b = dict(self.bones[n]); cs = [c for bn, c, _ in self.cubes if bn == n]
            if cs: b['cubes'] = cs
            bones.append(b)
        desc = {'identifier': self.ident, 'texture_width': self.TW, 'texture_height': self.TH,
                'visible_bounds_width': 4, 'visible_bounds_height': 2.5, 'visible_bounds_offset': [0, 0.75, 0]}
        if extra_desc: desc.update(extra_desc)
        d = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': desc, 'bones': bones}]}
        json.dump(d, open(path, 'w'), indent=1)
        return len(self.cubes)

# ---- 둥근 모서리 상자 (요구 #297 K2C1 — 매끈하게)
def rbox(m, bone, axis, X0, X1, Y0, Y1, Z0, Z1, r, mat, part, n=2, faces=None):
    """cm 범위 상자를 axis('x'|'y'|'z', cm 축) 방향으로 뽑은 '둥근 모서리' 단면. r = 모서리 반지름(cm), n = 모서리당 조각 수.
    r 이 단면 반폭과 같으면 원 · 타원기둥. 가운데 상자 2개 + 모서리마다 접선 조각 n개 (뼈 회전 안에서도 그대로 씀)."""
    a = m.g(X0, Y0, Z0); b = m.g(X1, Y1, Z1); lo = np.minimum(a, b); hi = np.maximum(a, b)
    if m.lod: n = 1
    ga = {'x': 2, 'y': 1, 'z': 0}[axis]
    p, q = {2: (0, 1), 1: (0, 2), 0: (1, 2)}[ga]
    c = (lo + hi) / 2; h = (hi - lo) / 2
    R = min(r * m.S, h[p] * 0.999, h[q] * 0.999)
    fc = faces or FACES
    if R <= 1e-4:
        return m.cube_geo(bone, lo, hi, mat, part, fc)
    l1 = lo.copy(); h1 = hi.copy(); l1[q] += R; h1[q] -= R
    l2 = lo.copy(); h2 = hi.copy(); l2[p] += R; h2[p] -= R
    if h1[q] - l1[q] > 1e-4: m.cube_geo(bone, l1, h1, mat, part, fc)
    if h2[p] - l2[p] > 1e-4: m.cube_geo(bone, l2, h2, mat, part, fc)
    t = R * 0.999; L = 2 * R * math.tan(math.radians(45.0 / n)) * 1.04
    for su in (-1, 1):
        for sv in (-1, 1):
            ac = c.copy(); ac[p] += su * (h[p] - R); ac[q] += sv * (h[q] - R)
            for k in range(n):
                ph = math.radians((k + 0.5) / n * 90.0)
                du, dv = su * math.cos(ph), sv * math.sin(ph)
                psi = math.degrees(math.atan2(dv, du))
                ctr = ac.copy(); ctr[p] += du * (R - t / 2); ctr[q] += dv * (R - t / 2)
                sz = np.zeros(3); sz[ga] = hi[ga] - lo[ga]; sz[p] = t; sz[q] = L
                rot = [0, 0, 0]; rot[ga] = -psi
                m.cube_geo(bone, ctr - sz / 2, ctr + sz / 2, mat, part, fc, rot=rot, pivot=ctr)
Model.rbox = rbox

# ---- 외곽선 뽑아 만들기 (요구 #297 K2C1 — 기준 그림 외곽선을 그대로 따라감)
def _rings_inside(rings, x, y):
    c = False
    for ring in rings:
        n = len(ring)
        for i in range(n):
            (xa, ya), (xb, yb) = ring[i], ring[(i + 1) % n]
            if (ya > y) != (yb > y) and x < xa + (y - ya) / (yb - ya) * (xb - xa): c = not c
    return c

def outline_solid(m, parent, prefix, outer, holes=(), zc=0.0, wz=1.5, tb=1.0, r=0.5, mat='poly', fill_mat=None, part='outline',
                  fill_part=None, fill_angle=0.0, fill_step=0.5, inset=0.6, n=2, skip=None, Yfn=None, fill_fn=None, hole_tb=0.42):
    """옆모습 외곽선(cm, X 앞+ · Y 위+) 을 Z 두께 2*wz 로 세운 덩어리.
    가장자리 = 구간마다 그 각도로 놓인 '둥근 띠'(두께 tb, 단면 모서리 r) → 꺾이는 위치 · 각도가 외곽선과 같고 손에 닿는 모서리가 둥금.
    안쪽 = fill_angle 방향 조각으로 채움 (가장자리에서 inset 안쪽 → 띠 뒤로 숨음). holes = 뚫린 구멍(창) 외곽선들.
    Yfn: cm Y → 모델 Y (보통 lambda y: AX + y). skip(x, y) 가 참인 구간은 띠를 안 만듦. fill_fn(xc_world, yc_world) → (mat, part) 로 채움 재질을 바꿈."""
    Yfn = Yfn or (lambda y: y)
    rings = [list(map(tuple, outer))] + [list(map(tuple, h)) for h in holes]
    if m.lod: rings = [r_[::2] if len(r_) > 8 else r_ for r_ in rings]; fill_step *= 2; inset = 0.0
    k = 0
    for ri, ring in enumerate(rings):
        N = len(ring); tbr = tb if ri == 0 else hole_tb
        for i in range(N):
            (x0, y0), (x1, y1) = ring[i], ring[(i + 1) % N]
            mx, my = (x0 + x1) / 2, (y0 + y1) / 2
            if skip and skip(mx, my): continue
            if m.lod: continue                                                   # 저해상: 띠 없이 채움만
            Ls = math.hypot(x1 - x0, y1 - y0)
            if Ls < 1e-3: continue
            ux, uy = (x1 - x0) / Ls, (y1 - y0) / Ls; nx, ny = -uy, ux                 # 왼쪽 법선
            left_in = _rings_inside(rings, mx + nx * 0.06, my + ny * 0.06)
            phi = math.degrees(math.atan2(y1 - y0, x1 - x0))
            bn = f'{prefix}_e{k}'; k += 1
            m.bone_cm(bn, parent, x0, Yfn(y0), zc, rot=[-phi, 0, 0])
            ov = min(0.15, Ls * 0.3) if ri == 0 else 0.0
            sgn = 1 if left_in else -1; tl = tbr                                     # 띠 두께 ≤ 그 자리 재료 두께 (얇은 곳에서 구멍으로 삐져나오지 않게)
            for frac in (0.15, 0.5, 0.85):
                px, py = x0 + (x1 - x0) * frac, y0 + (y1 - y0) * frac; t = 0.04
                while t < tbr and _rings_inside(rings, px + sgn * nx * t, py + sgn * ny * t): t += 0.04
                tl = min(tl, max(0.12, t - 0.04))
            yl, yh = (y0, y0 + tl) if left_in else (y0 - tl, y0)
            m.rbox(bn, 'x', x0 - ov, x0 + Ls + ov, Yfn(yl), Yfn(yh), zc - wz, zc + wz, r, mat, part, n=n)
    # 채움
    th = math.radians(fill_angle); c_, s_ = math.cos(th), math.sin(th)
    xs_ = [p[0] for p in outer]; ys_ = [p[1] for p in outer]
    PV = ((min(xs_) + max(xs_)) / 2, (min(ys_) + max(ys_)) / 2)
    def loc(p): dx, dy = p[0] - PV[0], p[1] - PV[1]; return (PV[0] + c_ * dx - s_ * dy, PV[1] + s_ * dx + c_ * dy)
    Lr = [[loc(p) for p in ring] for ring in rings]
    fb = f'{prefix}_fill'
    m.bone_cm(fb, parent, PV[0], Yfn(PV[1]), zc, rot=[fill_angle, 0, 0] if fill_angle else None)
    ly = [p[1] for p in Lr[0]]; y1 = max(ly); ybot = min(ly)
    while y1 > ybot:
        y0 = max(ybot, y1 - fill_step); yc = (y0 + y1) / 2
        xs = []
        for ring in Lr:
            for i in range(len(ring)):
                (xa, ya), (xb, yb) = ring[i], ring[(i + 1) % len(ring)]
                if (ya - yc) * (yb - yc) < 0: xs.append(xa + (yc - ya) / (yb - ya) * (xb - xa))
        xs.sort()
        for j in range(0, len(xs) - 1, 2):
            a, b = xs[j] + inset, xs[j + 1] - inset
            if b - a < 0.15: continue
            fm, fp = fill_mat or mat, fill_part or part
            if fill_fn:
                xw = PV[0] + c_ * ((a + b) / 2 - PV[0]) + s_ * (yc - PV[1]); yw = PV[1] - s_ * ((a + b) / 2 - PV[0]) + c_ * (yc - PV[1])
                fm, fp = fill_fn(xw, yw)
            m.box(fb, a, b, Yfn(y0 - 0.02), Yfn(y1 + 0.02), zc - wz + 0.03, zc + wz - 0.03, fm, fp)
        y1 = y0
    return k

def ring_span(ring, y):
    xs = []
    for i in range(len(ring)):
        (xa, ya), (xb, yb) = ring[i], ring[(i + 1) % len(ring)]
        if (ya - y) * (yb - y) <= 0 and ya != yb: xs.append(xa + (y - ya) / (yb - ya) * (xb - xa))
    return (min(xs), max(xs)) if len(xs) >= 2 else None
Model.outline_solid = outline_solid

# ---- 매끄러운 덩어리 (요구 #300 K2C1 손잡이 · 개머리): 옆모습 외곽선(구멍 포함)을 angle 방향 얇은 조각으로 썰어
#      조각마다 '둥근 모서리 단면'(앞뒤 · 구멍 가장자리가 둥금) 상자를 놓음 → 띠 방식의 뾰족한 모서리 없이 매끄러움.
def loft_solid(m, parent, prefix, outer, holes=(), angle=0.0, step=0.3, zc=0.0, wz=1.5, r=0.6, mat='poly', part='loft',
               n=2, Yfn=None, ov=0.03, pivot=None, part_fn=None, min_w=0.12, dmax=0.07, hmin=0.05):
    """angle: 조각을 쌓는 축(국소 Y)이 세계 Y 에서 기운 각(도, fill_angle 과 같은 규칙). part_fn(xw, yw) → (mat, part) | None."""
    Yfn = Yfn or (lambda y: y)
    rings = [list(map(tuple, outer))] + [list(map(tuple, h)) for h in holes]
    if m.lod: step *= 3.0; n = 1; r = 0.0
    th = math.radians(angle); c_, s_ = math.cos(th), math.sin(th)
    xs_ = [p[0] for p in outer]; ys_ = [p[1] for p in outer]
    PV = pivot or ((min(xs_) + max(xs_)) / 2, (min(ys_) + max(ys_)) / 2)
    def loc(p): dx, dy = p[0] - PV[0], p[1] - PV[1]; return (PV[0] + c_ * dx - s_ * dy, PV[1] + s_ * dx + c_ * dy)
    Lr = [[loc(p) for p in ring] for ring in rings]
    fb = f'{prefix}_loft'
    m.bone_cm(fb, parent, PV[0], Yfn(PV[1]), zc, rot=[angle, 0, 0] if angle else None)
    ly = [p[1] for p in Lr[0]]; ytop = max(ly); ybot = min(ly)
    def cuts(yc):
        xs = []
        for ring in Lr:
            for i in range(len(ring)):
                (xa, ya), (xb, yb) = ring[i], ring[(i + 1) % len(ring)]
                if (ya - yc) * (yb - yc) < 0: xs.append(xa + (yc - ya) / (yb - ya) * (xb - xa))
        return sorted(xs)
    # 조각 나누기: 외곽선이 조각 축과 많이 어긋난 곳(계단이 커지는 곳)은 더 얇게 (계단 ≤ dmax)
    if m.lod: dmax, hmin = 0.3, 0.25
    nsl = max(1, int(math.ceil((ytop - ybot) / step))); st = (ytop - ybot) / nsl
    slices = []
    def add(y0, y1):
        e = (y1 - y0) * 0.02
        A0, A1 = cuts(y0 + e), cuts(y1 - e)
        if (y1 - y0) > hmin * 1.9 and (len(A0) != len(A1) or any(abs(u - v) > dmax for u, v in zip(A0, A1))):
            ym = (y0 + y1) / 2; add(y0, ym); add(ym, y1); return
        slices.append((y0, y1))
    for k in range(nsl): add(ybot + k * st, ybot + (k + 1) * st)
    cnt = 0
    for (y0, y1) in slices:
        yc = (y0 + y1) / 2
        xs = cuts(yc)
        for j in range(0, len(xs) - 1, 2):
            a, b = xs[j], xs[j + 1]
            if b - a < min_w: continue
            fm, fp = mat, part
            if part_fn:
                xw = PV[0] + c_ * ((a + b) / 2 - PV[0]) + s_ * (yc - PV[1]); yw = PV[1] - s_ * ((a + b) / 2 - PV[0]) + c_ * (yc - PV[1])
                rr = part_fn(xw, yw)
                if rr: fm, fp = rr
            m.rbox(fb, 'y', a, b, Yfn(y0 - ov), Yfn(y1 + ov), zc - wz, zc + wz, min(r, (b - a) / 2), fm, fp, n=n)
            cnt += 1
    return cnt
Model.loft_solid = loft_solid

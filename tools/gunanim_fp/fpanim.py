"""TaCZ 1인칭 동작 만들기 도구: 시간표(키) → 30fps 촘촘한 Bedrock 애니메이션 JSON.
손은 '총 위의 닿는 점(geo 좌표) + 손 방향(기준 자세에 더하는 모델 공간 회전)'으로 적는다."""
import math, json, sys
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from geolib import Rbed

FPS = 30
def euler_from(R):
    b = math.asin(max(-1, min(1, -R[2, 0])))
    a = math.atan2(R[1, 0], R[0, 0]); c = math.atan2(R[2, 1], R[2, 2])
    return np.array([-math.degrees(c), math.degrees(b), -math.degrees(a)])   # (r0, r1, r2)
def unwrap(prev, cur):
    if prev is None: return cur
    out = cur.copy()
    for i in range(3):
        while out[i] - prev[i] > 180: out[i] -= 360
        while out[i] - prev[i] < -180: out[i] += 360
    return out

EASE = {
    'lin': lambda u: u,
    'smooth': lambda u: u * u * (3 - 2 * u),
    'in': lambda u: u * u,
    'out': lambda u: 1 - (1 - u) ** 2,
    'snap': lambda u: 1 - (1 - u) ** 4,
    'back': lambda u: 1 + 2.2 * (u - 1) ** 3 + 1.2 * (u - 1) ** 2,   # 살짝 넘쳤다 돌아옴
    'step': lambda u: 1.0 if u >= 1 else 0.0,
}

class Track:
    """키: (t, 값(배열), ease) — ease 는 '이 키로 들어오는' 곡선."""
    def __init__(self, default):
        self.keys = []; self.default = np.asarray(default, float)
    def k(self, t, v, ease='smooth'):
        self.keys = [kk for kk in self.keys if abs(kk[0] - t) > 1e-6]
        self.keys.append((t, np.asarray(v, float), ease)); self.keys.sort(key=lambda x: x[0]); return self
    def at(self, t):
        if not self.keys: return self.default
        if t <= self.keys[0][0]: return self.keys[0][1]
        for (t0, v0, _), (t1, v1, e) in zip(self.keys, self.keys[1:]):
            if t0 <= t <= t1:
                u = 0 if t1 == t0 else (t - t0) / (t1 - t0)
                w = EASE[e](u); return v0 + (v1 - v0) * w
        return self.keys[-1][1]

def rot_to(a, b):
    """a → b 최소 회전."""
    a = a / np.linalg.norm(a); b = b / np.linalg.norm(b)
    v = np.cross(a, b); c = float(a @ b)
    if c < -0.9999: return -np.eye(3)
    K = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]])
    return np.eye(3) + K + K @ K / (1 + c)
def axis_rot(ax, deg):
    ax = ax / np.linalg.norm(ax); a = math.radians(deg)
    K = np.array([[0, -ax[2], ax[1]], [ax[2], 0, -ax[0]], [-ax[1], ax[0], 0]])
    return np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K
class Hand:
    """c: 손이 닿는 점, d: 팔이 나가는 방향(손 → 팔꿈치), roll: 팔 축 둘레 손목 돌림(도)."""
    def __init__(self, pivot, base_rot, rest_contact, scale=(1, 1.5, 1)):
        self.pivot = np.asarray(pivot, float); self.base = Rbed(base_rot)
        self.d0 = self.base @ np.array([0, -1.0, 0])
        self.c = Track(rest_contact); self.d = Track(self.d0); self.roll = Track((0,)); self.scale = scale
        self.c.k(0, rest_contact, 'lin'); self.d.k(0, self.d0, 'lin'); self.roll.k(0, (0,), 'lin')
    def aim(self, t, d, roll=0.0, ease='smooth'):
        self.d.k(t, np.asarray(d, float) / np.linalg.norm(d), ease); self.roll.k(t, (roll,), ease); return self
    def sample(self, t, prev):
        c = self.c.at(t); d = self.d.at(t); d = d / np.linalg.norm(d); rl = float(self.roll.at(t)[0])
        R = axis_rot(d, rl) @ rot_to(self.d0, d) @ self.base
        rot = unwrap(prev, euler_from(R))
        return rot, c - self.pivot

class Anim:
    def __init__(self, name, length, rest):
        self.name = name; self.length = length; self.rest = rest
        self.tracks = {}   # (bone, channel) → Track
        self.hands = {'lefthand': Hand(*rest['lefthand']), 'righthand': Hand(*rest['righthand'])}
        self.sounds = {}
        self.loop = False
        self.hands_on = True   # 덧입히는(additive) 동작(사격 등)은 손을 넣으면 손 회전이 두 번 더해져 팔이 휘청임 → False
    def warp(self, anchors, new_len):
        """시간 늘이기/줄이기: anchors = [(예전 시각, 새 시각), ...] 사이를 직선으로."""
        A = sorted(anchors)
        def f(t):
            for (a0, b0), (a1, b1) in zip(A, A[1:]):
                if a0 <= t <= a1: return b0 + (b1 - b0) * (t - a0) / (a1 - a0 if a1 > a0 else 1)
            return A[-1][1] + (t - A[-1][0])
        trs = list(self.tracks.values())
        for h in self.hands.values(): trs += [h.c, h.d, h.roll]
        for trk in trs: trk.keys = [(round(f(t), 4), v, e) for t, v, e in trk.keys]
        self.length = new_len
        return self
    def tr(self, bone, ch, default=(0, 0, 0)):
        key = (bone, ch)
        if key not in self.tracks:
            d = (1, 1, 1) if ch == 'scale' else default
            self.tracks[key] = Track(d).k(0, d, 'lin')
        return self.tracks[key]
    def times(self):
        n = int(round(self.length * FPS))
        return [round(i / FPS, 4) for i in range(n + 1)]
    def pose_at(self, t, prev=None):
        """미리보기용 pose (render 형식)."""
        pose = {}
        for (b, ch), trk in self.tracks.items():
            v = trk.at(t); pose.setdefault(b, {})
            pose[b]['rot' if ch == 'rotation' else 'pos' if ch == 'position' else 'scale'] = list(v)
        for hn, h in self.hands.items():
            rot, pos = h.sample(t, (prev or {}).get(hn))
            pose.setdefault(hn, {}); pose[hn]['rot'] = list(rot); pose[hn]['pos'] = list(pos); pose[hn]['scale'] = list(h.scale)
        return pose
    def export(self):
        bones = {}
        ts = self.times()
        for (b, ch), trk in self.tracks.items():
            vals = [trk.at(t) for t in ts]
            if all(np.allclose(v, vals[0], atol=1e-4) for v in vals):
                if np.allclose(vals[0], trk.default): continue
                bones.setdefault(b, {})[ch] = [round(float(x), 4) for x in vals[0]]; continue
            d = {}
            last = None
            for i, (t, v) in enumerate(zip(ts, vals)):
                # 변화 없는 중간 키 생략
                if last is not None and i < len(ts) - 1 and np.allclose(v, last, atol=1e-4) and np.allclose(vals[i + 1], v, atol=1e-4):
                    continue
                d[f'{t:.4f}'.rstrip('0').rstrip('.') if t else '0.0'] = [round(float(x), 4) for x in v]; last = v
            bones.setdefault(b, {})[ch] = d
        for hn, h in (self.hands.items() if self.hands_on else []):
            rd = {}; pd = {}; prev = None
            for t in ts:
                rot, pos = h.sample(t, prev); prev = rot
                key = f'{t:.4f}'.rstrip('0').rstrip('.') if t else '0.0'
                rd[key] = [round(float(x), 4) for x in rot]; pd[key] = [round(float(x), 4) for x in pos]
            if len({tuple(v) for v in rd.values()}) == 1: rd = list(rd.values())[0]
            if len({tuple(v) for v in pd.values()}) == 1: pd = list(pd.values())[0]
            bones[hn] = {'rotation': rd, 'position': pd, 'scale': list(h.scale)}
        out = {'animation_length': round(self.length, 4), 'bones': bones}
        if self.loop: out['loop'] = True
        if self.sounds: out['sound_effects'] = {f'{t}': {'effect': s} for t, s in sorted(self.sounds.items())}
        return out

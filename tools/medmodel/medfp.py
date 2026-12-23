"""잠식 의료품 1인칭 동작 도구 (요구 #304 ⑤).
좌표: 카메라 기준 rel (모델 축: 화면 오른쪽 = −x, 위 = +y, 앞 = −z). S(sx, sy, 깊이) = 화면 비율 좌표 → rel.
 - 물건(root): 키 = (위치 rel, 긴 축 방향, 윗면 방향) 또는 왼팔 위 자리(arm).
 - 손: 키 = ('w', rel) 화면에 고정 | ('i', 물건 국소점) 물건에 붙음 | ('arm', 손목에서 거리) 왼팔 손목 근처.
 - 부품 따라가기: follow(뼈, 'R'|'L', t0, t1, off) → 그동안 뼈 피벗이 손 위치(+off)로.
 - 왼팔 따라가기: on_arm(뼈, t0, t1, k) → 뼈를 왼 손목(주먹에서 팔 쪽으로 k)에 팔 방향으로 세움 (감은 붕대 고리 · 지혈대 띠).
매 프레임(30fps) 계산해 fpanim.Anim 으로 내보냄 (손 = 닿는 점 + 팔 방향, 팔은 어깨 쪽)."""
import sys, json, math, bisect
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim, Track, EASE, euler_from, unwrap, rot_to, FPS
from render import load, bone_mats
from geolib import Rbed

CAM = np.array([6.0, 8.0, 12.0])
SH_R = np.array([-7.0, -14.0, 3.0]); SH_L = np.array([7.0, -14.0, 3.0])
REST = {'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), (0, 0, 0)), 'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), (0, 0, 0))}
RIGHT, UP, BACK = np.array([-1.0, 0, 0]), np.array([0, 1.0, 0]), np.array([0, 0, 1.0])


def S(sx, sy, dz): return np.array([-sx * dz, sy * dz, -dz], float)
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)


def frame_of(ln, top):
    """root 회전: root +y → ln(긴 축), root +z → top(윗면)."""
    y = unit(ln); z = np.asarray(top, float) - y * (np.asarray(top, float) @ y)
    if np.linalg.norm(z) < 1e-6: z = np.cross(y, [1, 0, 0])
    z = unit(z); x = np.cross(y, z)
    return np.stack([x, y, z], 1)


class Keys:
    """(t, 값, ease) — 값은 무엇이든 (보간은 lerp 함수로)."""
    def __init__(self): self.k = []
    def add(self, t, v, ease='smooth'):
        self.k = [q for q in self.k if abs(q[0] - t) > 1e-6]; self.k.append((t, v, ease)); self.k.sort(key=lambda q: q[0]); return self
    def at(self, t, ev):
        """ev(값) → 배열. 앞 · 뒤 키를 계산해 ease 로 섞음."""
        if not self.k: return None
        if t <= self.k[0][0]: return ev(self.k[0][1])
        for (t0, v0, _), (t1, v1, e) in zip(self.k, self.k[1:]):
            if t0 <= t <= t1:
                u = 0 if t1 == t0 else (t - t0) / (t1 - t0); w = EASE[e](u)
                a, b = ev(v0), ev(v1); return a + (b - a) * w
        return ev(self.k[-1][1])


class Clip:
    def __init__(self, item, name, length, geo):
        self.item = item; self.name = name; self.length = length
        self.g, self.bones = load(geo)
        self.root = Keys(); self.hand = {'L': Keys(), 'R': Keys()}
        self.ldir = Keys()        # 왼팔 방향 덮어쓰기 (주먹 → 팔꿈치, 화면 기준) — 치료받는 팔을 화면을 가로질러 눕힐 때
        self.raw = {}             # (뼈, 채널) → Track
        self.fol = []             # (뼈, 손, t0, t1, off)
        self.arm = []             # (뼈, t0, t1, k, side)
        self.sounds = {}; self.loop = False; self.cam = Track((0, 0, 0)).k(0, (0, 0, 0), 'lin')
    # ---- 키 적기
    def item_at(self, t, rel, ln, top, ease='smooth'): self.root.add(t, ('w', np.asarray(rel, float), unit(ln), unit(top)), ease); return self
    def item_on_arm(self, t, k, side, ln_sign=1, top='out', ease='smooth'):
        """왼팔 위 자리: 주먹에서 팔 쪽으로 k, 팔에서 side 만큼 (+ = 팔 위쪽 · 화면 쪽), 긴 축 = 팔 방향(ln_sign), 윗면 = 팔 바깥(out) / 팔 쪽(in)."""
        self.root.add(t, ('arm', k, side, ln_sign, top, t), ease); return self
    def h(self, side, t, spec, ease='smooth'): self.hand[side].add(t, spec, ease); return self
    def larm(self, t, d, ease='smooth'):
        """왼팔 방향 키. d = None 이면 어깨 쪽(기본)."""
        self.ldir.add(t, d, ease); return self
    def _ldir(self, t, WL):
        sh = unit((CAM + SH_L) - WL)
        if not self.ldir.k: return sh
        return unit(self.ldir.at(t, lambda v: sh if v is None else unit(v)))
    def tr(self, bone, ch, t, v, ease='smooth'):
        key = (bone, ch)
        if key not in self.raw:
            d = (1, 1, 1) if ch == 'scale' else (0, 0, 0); self.raw[key] = Track(d).k(0, d, 'lin')
        self.raw[key].k(t, v, ease); return self
    def follow(self, bone, side, t0, t1, off=(0, 0, 0)): self.fol.append((bone, side, t0, t1, np.asarray(off, float))); return self
    def on_arm(self, bone, t0, t1, k): self.arm.append((bone, t0, t1, k)); return self
    def snd(self, t, name): self.sounds[round(t, 3)] = f'encroach_gun:consumable/{self.item}/{name}'; return self

    # ---- 계산
    def left_arm(self, t, R, P, hand_world):
        WL = hand_world('L', t, R, P)
        d = unit((CAM + SH_L) - WL)
        return WL, d

    def bake(self):
        ts = [round(i / FPS, 4) for i in range(int(round(self.length * FPS)) + 1)]
        a = Anim(self.name, self.length, REST); a.loop = self.loop
        prev_root = None
        frames = []
        for t in ts:
            # 1) 왼손(화면 고정 키만이면 물건과 무관) → 왼팔
            def hw(side, tt, R, P):
                def ev(spec):
                    kind = spec[0]
                    if kind == 'w': return CAM + spec[1]
                    if kind == 'i': return P + R @ np.asarray(spec[1], float)
                    if kind == 'iw': return P + R @ np.asarray(spec[1], float) + np.asarray(spec[2], float)   # 물건 점 + 화면 기준 덧 (주먹을 물건 뒤로)
                    if kind == 'arm':
                        WL, dL = self._lw
                        return WL + dL * spec[1] + np.asarray(spec[2] if len(spec) > 2 else (0, 0, 0), float)
                    if kind == 'orb':                                   # 왼 손목 둘레 원: ('orb', k, 반지름, 각도°) — 0° = 화면 쪽(앞), 90° = 위
                        WL, dL = self._lw
                        u = unit(np.cross(dL, RIGHT)); u = u if u @ UP > 0 else -u; v = unit(np.cross(dL, u)); v = v if v @ BACK > 0 else -v
                        th = math.radians(spec[3]); ex = np.asarray(spec[4], float) if len(spec) > 4 else 0
                        return WL + dL * spec[1] + (v * math.cos(th) + u * math.sin(th)) * spec[2] + ex
                    if kind == 'bp':                                    # 부품 위 점: ('bp', 뼈, geo 점[, 화면 덧]) — 그 순간 부품 자세로
                        M = self._mraw()
                        BR, Bt = M[spec[1]]; return BR @ np.asarray(spec[2], float) + Bt + (np.asarray(spec[3], float) if len(spec) > 3 else 0)
                    raise ValueError(kind)
                return self.hand[side].at(tt, ev)
            # 왼손 먼저: 'i' 키가 섞이면 물건 위치가 필요 → 이전 프레임 물건 값으로 근사 (왼손을 물건에 붙이는 구간은 물건이 화면 키일 때만 씀)
            Rp, Pp = (frames[-1][0], frames[-1][1]) if frames else (np.eye(3), CAM + S(0.4, -0.3, 5))
            def root_ev(spec):
                if spec[0] == 'w':
                    R = frame_of(spec[2], spec[3]); return np.concatenate([CAM + spec[1], R.reshape(-1)])
                _, k, side, sgn, top, tk = spec
                # 그 키 시각의 왼팔 (왼손이 화면 고정 키일 때) — 지금 프레임 왼팔을 쓰면 물건 ↔ 왼손이 서로 따라가며 흩어짐
                WL = self.hand['L'].at(tk, lambda sp: CAM + sp[1] if sp[0] == 'w' else None)
                if WL is None: WL, dL = self._lw
                else: dL = self._ldir(tk, WL)
                n = unit(np.cross(dL, RIGHT)); n = n if n @ UP > 0 else -n      # 팔에 수직 · 위쪽
                if isinstance(side, tuple):                                     # (방향 벡터, 거리)
                    sd = unit(np.asarray(side[0], float)); sd = unit(sd - dL * (sd @ dL)); pos = WL + dL * k + sd * side[1]
                    R = frame_of(dL * sgn, -sd if top == 'in' else sd)
                    return np.concatenate([pos, R.reshape(-1)])
                pos = WL + dL * k + n * side
                R = frame_of(dL * sgn, n if top == 'out' else -n)
                return np.concatenate([pos, R.reshape(-1)])
            # 왼팔: 물건이 이전 프레임 자리라 가정하고 먼저 구함
            WL0 = hw('L', t, Rp, Pp); self._lw = (WL0, self._ldir(t, WL0))
            v = self.root.at(t, root_ev)
            P = v[:3]; R = v[3:].reshape(3, 3); U_, _, Vt = np.linalg.svd(R); R = U_ @ Vt       # 섞인 회전 바로잡기
            WL = hw('L', t, R, P); self._lw = (WL, self._ldir(t, WL))
            rot0 = unwrap(prev_root, euler_from(R))
            praw = {'root': {'rot': list(rot0), 'pos': list(P)}}
            for (b, ch), trk in self.raw.items():
                praw.setdefault(b, {})['rot' if ch == 'rotation' else 'pos' if ch == 'position' else 'scale'] = list(trk.at(t))
            cache = {}
            def _mraw():
                if 'M' not in cache: cache['M'] = bone_mats(self.bones, praw)
                return cache['M']
            self._mraw = _mraw
            WR = hw('R', t, R, P)
            frames.append((R, P, WL, WR))
            rot = unwrap(prev_root, euler_from(R)); prev_root = rot
            a.tr('root', 'rotation').k(t, rot, 'lin'); a.tr('root', 'position').k(t, P, 'lin')
            for side, W, sh, hn in (('L', WL, SH_L, 'lefthand'), ('R', WR, SH_R, 'righthand')):
                c = R.T @ (W - P); dd = R.T @ (self._lw[1] if side == 'L' else unit((CAM + sh) - W))
                a.hands[hn].c.k(t, c, 'lin'); a.hands[hn].d.k(t, dd, 'lin')
            # 2) 부품 원값
            pose = {'root': {'rot': list(rot), 'pos': list(P)}}
            for (b, ch), trk in self.raw.items():
                pose.setdefault(b, {})['rot' if ch == 'rotation' else 'pos' if ch == 'position' else 'scale'] = list(trk.at(t))
            # 3) 왼팔 따라가기 (뼈의 부모 = root)
            for b, t0, t1, k in self.arm:
                if not (t0 - 1e-6 <= t <= t1 + 1e-6): continue
                Rw = frame_of(self._lw[1], np.cross(self._lw[1], RIGHT))
                Pw = self._lw[0] + self._lw[1] * k
                piv = np.array(self.bones[b]['pivot'], float)
                Rb = R.T @ Rw; T = R.T @ (Pw - P) - piv
                e = pose.setdefault(b, {}); e['rot'] = list(euler_from(Rb)); e['pos'] = list(T)
            # 4) 손 따라가기
            for b, side, t0, t1, off in self.fol:
                if not (t0 - 1e-6 <= t <= t1 + 1e-6): continue
                M = bone_mats(self.bones, pose)
                par = self.bones[b].get('parent'); PR, Pt = M[par] if par else (np.eye(3), np.zeros(3))
                piv = np.array(self.bones[b]['pivot'], float)
                W = (WL if side == 'L' else WR) + off
                T = np.linalg.solve(PR, W - Pt) - piv
                pose.setdefault(b, {})['pos'] = list(T)
            for b, e in pose.items():
                if b == 'root': continue
                for kk, ch in (('rot', 'rotation'), ('pos', 'position'), ('scale', 'scale')):
                    if kk in e: a.tr(b, ch).k(t, e[kk], 'lin')
        a.tr('camera', 'rotation').keys = self.cam.keys
        a.sounds = dict(self.sounds)
        self.anim = a; self.frames = frames
        return a


def screen_item(clip, t, sx, sy, dz, ln, top, ease='smooth'):
    return clip.item_at(t, S(sx, sy, dz), ln, top, ease)

"""근접무기 모션 개편 (12/7) 공용 — 관절(팔꿈치) 팔 + 쥔 손 방향 + 쿼터니언 보간.

예전 방식의 문제 (게임에서 '어울리지 않는 각도'):
  ① 팔 큐브가 늘 어깨를 곧게 가리킴 (팔꿈치 없음) → 무기와 아래팔이 거의 일직선이 되거나 손목이 꺾인 채로 보임
  ② 주먹이 자루 둘레로 아무렇게나 돌아 있음 (roll 0)
  ③ 자세 사이를 오일러 각으로 직선 보간 → 휘두르는 도중 엉뚱한 각도를 지나감
고침:
  ① 2관절 IK: 어깨 → 팔꿈치(위팔 L1) → 손(아래팔 L2). 팔꿈치는 아래 · 바깥쪽 (오른팔 오른쪽 아래, 왼팔 왼쪽 아래)
  ② 주먹 구멍 축(손 국소 −z, 엄지 쪽 = 무기 머리)을 자루 방향에 맞추도록 아래팔 축 둘레 roll 계산
  ③ 무기 자세는 회전행렬 키 → 쿼터니언 Catmull-Rom (자세를 부드럽게 지나감), 손 위치도 Catmull-Rom
  + 손목 각 검사: 아래팔(팔꿈치 → 손)과 자루(손 → 머리) 사이 각을 매 프레임 계산 (자연스러운 범위 40°~150°)
좌표: 화면 (오른쪽 r, 위 u, 앞 f) ↔ 모델 (−r, u, −f). 카메라 CAM 에서 −z 를 봄.
"""
import sys, os, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim, euler_from, unwrap, rot_to, axis_rot, EASE, FPS
from geolib import Rbed

A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'


def unit(v):
    v = np.asarray(v, float); n = np.linalg.norm(v); return v / n if n > 1e-9 else v


def scr(r, u, f): return unit(np.array([-r, u, -f], float))                 # 화면 방향 → 모델


REST_R = ((6, 19, 8), (96.07, 8.95, -179.05))
REST_L = ((-6, 19, 8), (107.07, -26.54, -157.79))
G_LOC = np.array([0, 0, -1.0])                                                # 주먹 구멍 축 (엄지 쪽) — 손 국소


# ------------------------------------------------------------------ 쿼터니언
def quat(R):
    t = np.trace(R)
    if t > 0:
        s = math.sqrt(t + 1) * 2; q = np.array([0.25 * s, (R[2, 1] - R[1, 2]) / s, (R[0, 2] - R[2, 0]) / s, (R[1, 0] - R[0, 1]) / s])
    else:
        i = int(np.argmax([R[0, 0], R[1, 1], R[2, 2]])); j, k = (i + 1) % 3, (i + 2) % 3
        s = math.sqrt(max(1e-12, 1 + R[i, i] - R[j, j] - R[k, k])) * 2; q = np.zeros(4)
        q[0] = (R[k, j] - R[j, k]) / s; q[1 + i] = 0.25 * s; q[1 + j] = (R[j, i] + R[i, j]) / s; q[1 + k] = (R[k, i] + R[i, k]) / s
    return q / np.linalg.norm(q)


def qmat(q):
    w, x, y, z = q / np.linalg.norm(q)
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def cr(p0, p1, p2, p3, u):
    """Catmull-Rom (중심형) — 끝에서는 p0=p1 / p3=p2 로 넣음"""
    return 0.5 * ((2 * p1) + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (-p0 + 3 * p1 - 3 * p2 + p3) * u ** 3)


def orient(d, face):
    """자루(+y) → d, 때리는 면(−z) → face 쪽 (d 에 수직으로 맞춤). d · face 는 모델 좌표."""
    y = unit(d); f = np.asarray(face, float); f = f - y * (f @ y)
    if np.linalg.norm(f) < 1e-6:
        f = np.cross(y, [1, 0, 0]) if abs(y[0]) < 0.9 else np.cross(y, [0, 0, 1])
    z = -unit(f); x = np.cross(y, z)
    return np.stack([x, y, z], 1)


# ------------------------------------------------------------------ 무기 정보
class Weapon:
    def __init__(self, wid, right_y=None, left_y=None, two=False, L1=8.5, L2=10.5, sh_r=(-6.5, -9.5, 2.5), sh_l=(5.5, -9.5, 2.5)):
        self.id = wid
        g = json.load(open(f'{A}/geo_models/melee/{wid}_geo.json'))['minecraft:geometry'][0]
        self.B = {b['name']: b for b in g['bones']}
        self.GRIP = np.array(self.B['root']['pivot'], float)
        self.CAM = np.array(self.B['idle_view']['pivot'], float)
        skip = {'righthand', 'lefthand', 'righthand_pos', 'lefthand_pos', 'camera', 'views', 'idle_view', 'positioning', 'ground', 'fixed',
                'thirdperson_hand', 'root', 'staff', 'glove_r', 'glove_l'}
        ys = [0.0]
        for b in g['bones']:
            if b['name'] in skip: continue
            for c in b.get('cubes', []): ys += [c['origin'][1], c['origin'][1] + c['size'][1]]
        self.Y0, self.Y1 = min(ys), max(ys)
        self.RY = self.GRIP[1] if right_y is None else right_y
        self.LY = left_y if left_y is not None else self.RY
        self.two = two
        self.HR = np.array([self.GRIP[0], self.RY, self.GRIP[2]]); self.HL = np.array([self.GRIP[0], self.LY, self.GRIP[2]])
        self.LEN = self.Y1 - self.RY                                       # 오른손 → 끝
        self.SH_R = self.CAM + np.array(sh_r, float); self.SH_L = self.CAM + np.array(sh_l, float)
        self.L1, self.L2 = L1, L2; self.clamp_lo = 50.0
        self.old = json.load(open(f'{A}/animations/melee/{wid}.animation.json'))['animations']
        dd = json.load(open(f'{D}/index/melee/{wid}.json'))['data']['attack']
        self.LCD, self.LHIT = dd['attack_left']['cooldown'] / 20, dd['attack_left']['delay'] / 20
        self.RCD, self.RHIT = dd['attack_right']['cooldown'] / 20, dd['attack_right']['delay'] / 20
        self.SND = f'encroach_gun:melee/{wid}/'

    def rest(self):
        return {'righthand': (*REST_R, self.HR), 'lefthand': (*REST_L, self.HL)}

    def old_len(self, clip, default):
        return self.old.get(clip, {}).get('animation_length', default)

    def old_sounds(self, clip):
        se = self.old.get(clip, {}).get('sound_effects', {})
        return {float(t): v['effect'] for t, v in se.items()}


# ------------------------------------------------------------------ IK
def ik_elbow(S, H, L1, L2, pole):
    v = H - S; Dd = np.linalg.norm(v); u = v / Dd
    if Dd >= L1 + L2 - 1e-3: return S + u * L1 * Dd / (L1 + L2), 0.0
    Dd = max(Dd, abs(L1 - L2) + 1e-3)
    a = (L1 * L1 - L2 * L2 + Dd * Dd) / (2 * Dd); h = math.sqrt(max(0.0, L1 * L1 - a * a))
    p = np.asarray(pole, float); p = unit(p - u * (p @ u))
    E = S + u * a + p * h
    return E, math.degrees(math.acos(max(-1, min(1, ((S - E) @ (H - E)) / (np.linalg.norm(S - E) * np.linalg.norm(H - E))))))


# ------------------------------------------------------------------ 동작
class Clip(Anim):
    """키: wkey(t, 오른손 화면 (x, y, 깊이), 자루 방향 (r,u,f), 면 방향 (r,u,f), ease) — 오른손 닿는 점을 그 자리에 둠.
    free(손, t, 화면 위치, 주먹 축 방향(r,u,f)) — 무기에서 손을 떼고 그 자리로 (그 동안 IK)."""
    def __init__(self, W, name, length, loop=False):
        super().__init__(name, length, W.rest()); self.W = W; self.loop = loop
        self.wk = None; self.raw = []    # raw: (t, 손 화면, 자루 방향(모델), 면, ease) → wk: (t, R, 오른손 월드, ease)
        self.fk = {'righthand': [], 'lefthand': []}       # (t, 월드 점 or None(무기에 쥠), 축(모델), ease)
        self.slide = {'righthand': [], 'lefthand': []}    # (t, 자루 위 y, ease)
        self.cam_keys = []; self.clamp = True
        self.check = []

    def hand_world(self, sx, sy, dg): return self.W.CAM + np.array([-sx * dg, sy * dg, -dg], float)

    def wkey(self, t, hand, d, face, ease='smooth'):
        """face = (r,u,f) 또는 'n' / 'p' / 'm' (끝이 다음 키로 · 앞 키에서 · 앞뒤로 가는 쪽 = 날이 앞장섬)"""
        self.raw.append((t, np.asarray(hand, float), scr(*d), face, ease)); self.raw.sort(key=lambda k: k[0]); self.wk = None; return self

    def _wrist_clamp(self, hand_w, d, lo=50.0, hi=150.0):
        """손목이 꺾일 수 있는 범위로 (아래팔 ↔ 자루 각 lo~hi°) — 오른손 팔꿈치는 IK 로 구함"""
        E, _ = ik_elbow(self.W.SH_R, hand_w, self.W.L1, self.W.L2, np.array([-0.9, -1.0, 0.35]))
        fore = unit(hand_w - E); a = math.degrees(math.acos(max(-1, min(1, fore @ d))))
        if lo <= a <= hi: return d
        ax = np.cross(fore, d)
        if np.linalg.norm(ax) < 1e-6: ax = np.cross(fore, [0, 1, 0])
        tgt = lo if a < lo else hi
        return unit(axis_rot(unit(ax), tgt) @ fore)

    def _build(self):
        K = [(t, h, (self._wrist_clamp(self.hand_world(*h), d, self.W.clamp_lo) if self.clamp else d), f, e) for t, h, d, f, e in self.raw]; out = []
        tips = [self.hand_world(*k[1]) + k[2] * self.W.LEN for k in K]
        for i, (t, hand, d, face, ease) in enumerate(K):
            if isinstance(face, str):
                neg = face.startswith('-'); fm = face.lstrip('-')
                a = tips[max(0, i - 1)] if fm in ('p', 'm') else tips[i]
                b = tips[min(len(K) - 1, i + 1)] if fm in ('n', 'm') else tips[i]
                f = (b - a) * (-1 if neg else 1)
                if np.linalg.norm(f - d * (f @ d)) < 1e-3: f = scr(0, -1, 0)
            else: f = scr(*face)
            out.append((t, orient(d, f), self.hand_world(*hand), ease))
        self.wk = out

    def free(self, hand, t, pos, axis=(0, 1, 0), ease='smooth'):
        self.fk[hand].append((t, None if pos is None else self.hand_world(*pos), None if axis is None else scr(*axis), ease)); self.fk[hand].sort(key=lambda k: k[0]); return self

    def grip_y(self, hand, t, y, ease='smooth'):
        self.slide[hand].append((t, float(y), ease)); self.slide[hand].sort(key=lambda k: k[0]); return self

    def cam(self, t, rot, ease='smooth'): self.tr('camera', 'rotation').k(t, rot, ease); return self

    # --- 보간
    def _seg(self, keys, t):
        if t <= keys[0][0]: return 0, 0, 0.0
        for i in range(len(keys) - 1):
            if keys[i][0] <= t <= keys[i + 1][0]:
                t0, t1 = keys[i][0], keys[i + 1][0]; u = 0 if t1 == t0 else (t - t0) / (t1 - t0)
                return i, i + 1, u
        n = len(keys) - 1; return n, n, 0.0

    def weapon_at(self, t):
        if self.wk is None: self._build()
        K = self.wk
        i, j, u = self._seg(K, t)
        if i == j: return K[i][1], K[i][2]
        e = K[j][3]; w = EASE[e](u)
        a = K[max(0, i - 1)] if K[i][3] == 'lin' or e == 'lin' else K[i]
        b = K[min(len(K) - 1, j + 1)] if (j + 1 < len(K) and K[j + 1][3] == 'lin') or e == 'lin' else K[j]
        qs = [quat(k[1]) for k in (a, K[i], K[j], b)]
        for n in range(1, 4):
            if qs[n] @ qs[n - 1] < 0: qs[n] = -qs[n]
        q = cr(*qs, w); P = cr(a[2], K[i][2], K[j][2], b[2], w)
        return qmat(q), P

    def _contact_y(self, hand, t):
        S = self.slide[hand]
        base = (self.W.HR if hand == 'righthand' else self.W.HL)[1]
        if not S: return base
        if t <= S[0][0]: return S[0][1]
        for (t0, y0, _), (t1, y1, e) in zip(S, S[1:]):
            if t0 <= t <= t1: return y0 + (y1 - y0) * EASE[e](0 if t1 == t0 else (t - t0) / (t1 - t0))
        return S[-1][1]

    def _free_at(self, hand, t, held_world, axis_held):
        """손 월드 위치 · 주먹 축 — 키 사이 섞기 (None = 무기에 쥔 자리)"""
        K = self.fk[hand]
        if not K: return held_world, axis_held, False
        def val(k): return (held_world if k[1] is None else k[1]), (axis_held if k[1] is None else k[2])
        i, j, u = self._seg(K, t)
        if i == j:
            p, a = val(K[i]); return p, a, K[i][1] is not None
        w = EASE[K[j][3]](u); p0, a0 = val(K[i]); p1, a1 = val(K[j])
        return p0 + (p1 - p0) * w, unit(a0 + (a1 - a0) * w), (K[i][1] is not None or K[j][1] is not None)

    ROLL_LIM = 105.0      # 아래팔 비틀기 (엎침 · 뒤침) 한계 — 사람 손목은 쉼 자세에서 ±90° 남짓
    ROLL_RATE = 24.0      # 한 프레임(1/30초)에 돌 수 있는 최대 각 — 순간 한 바퀴 도는 것 막음
    TWIST_LIM = 80.0      # 한 동작 안에서 아래팔을 비트는 한계 (쉼 자세 기준 ±) — 공격 중 팔이 한 바퀴 돌아오던 것 막음

    @staticmethod
    def _roll_filter(raw):
        """raw = [(목표 roll 도, 무게 0~1)] → 한계 · 속도 제한 · 무게(자루가 아래팔과 거의 나란하면 0 = 앞 값 유지) 적용"""
        out = []; prev = None
        for r, w in raw:
            r = ((r + 180) % 360) - 180                                     # 같은 자세 중 −180~180
            if prev is not None:                                             # 한계 안에서 앞 값에 가까운 쪽
                cands = [c for c in (r - 360, r, r + 360) if -Clip.ROLL_LIM - 60 <= c <= Clip.ROLL_LIM + 60] or [r]
                r = min(cands, key=lambda c: abs(c - prev))
            r = max(-Clip.ROLL_LIM, min(Clip.ROLL_LIM, r))
            if prev is not None:
                r = prev + (r - prev) * w
                r = prev + max(-Clip.ROLL_RATE, min(Clip.ROLL_RATE, r - prev))
            out.append(r); prev = r
        return out

    def bake(self):
        W = self.W; prev_rot = None; rolls = {'righthand': None, 'lefthand': None}
        raw = {'righthand': [], 'lefthand': []}
        for t in self.times():
            R, Pw = self.weapon_at(t)
            hr = np.array([W.HR[0], self._contact_y('righthand', t), W.HR[2]])
            P = Pw - W.GRIP - R @ (hr - W.GRIP)                                  # 오른손 닿는 점 = Pw
            rot = unwrap(prev_rot, euler_from(R)); prev_rot = rot
            R = Rbed(list(rot))
            self.tr('root', 'rotation').k(t, rot, 'lin'); self.tr('root', 'position').k(t, P, 'lin')
            for hn, S_, out in (('righthand', W.SH_R, -1), ('lefthand', W.SH_L, 1)):
                h = self.hands[hn]
                cy = self._contact_y(hn, t)
                c_held = np.array([W.GRIP[0], cy, W.GRIP[2]])
                held_world = W.GRIP + R @ (c_held - W.GRIP) + P
                hw, axis_w, is_free = self._free_at(hn, t, held_world, R @ np.array([0, 1.0, 0]))
                c_loc = W.GRIP + R.T @ (hw - W.GRIP - P)
                pole = np.array([out * 0.9, -1.0, 0.35])
                E, ang = ik_elbow(S_, hw, W.L1, W.L2, pole)
                d_loc = unit(R.T @ (E - hw))
                Rb = rot_to(h.d0, d_loc) @ h.base
                A_ = Rb @ G_LOC; Y = R.T @ axis_w
                A_ = A_ - d_loc * (A_ @ d_loc); Y = Y - d_loc * (Y @ d_loc)
                ny = float(np.linalg.norm(Y))
                raw[hn].append((R.copy(), d_loc, Y, min(1.0, max(0.0, (ny - 0.2) / 0.4))))   # 자루가 아래팔과 거의 나란하면(ny 작음) 주먹을 돌리지 않음
                h.c.k(t, c_loc, 'lin'); h.d.k(t, d_loc, 'lin')
                if hn == 'righthand' or W.two:
                    fore = unit(hw - E); wrist = math.degrees(math.acos(max(-1, min(1, fore @ axis_w))))
                    self.check.append((t, hn, wrist, ang))
        for hn in ('righthand', 'lefthand'):
            for t, r in zip(self.times(), self._fist_rolls(self.hands[hn], raw[hn])): self.hands[hn].roll.k(t, (r,), 'lin')
        return self

    @staticmethod
    def _fist_rolls(h, raw):
        """주먹 구멍 축(엄지 쪽)을 세상 기준으로 이어서 돌림 — 프레임마다 앞 프레임 축에서 목표(자루 방향) 쪽으로 최대 ROLL_RATE° 만.
        roll 은 Hand.sample 의 식(axis_rot(d, roll) · rot_to(d0, d) · base)이 그 주먹 방향을 정확히 내도록 거꾸로 구함 →
        rot_to 가 팔 방향이 크게 바뀔 때 생기는 비틀림(한 프레임 150° 넘게 돎)이 사라짐."""
        out = []; g_prev_w = None; prev_rl = None; cum = 0.0      # cum = 클립 처음부터 아래팔을 비튼 양 (손목은 ±TWIST_LIM 넘게 못 비틂)
        for R, d, Y, w in raw:
            d = unit(d)
            tgt = Y - d * (Y @ d)
            tgt = unit(tgt) if np.linalg.norm(tgt) > 1e-6 else None
            if g_prev_w is None:
                g = tgt if tgt is not None else unit(np.cross(d, [1.0, 0, 0]))
            else:
                g0 = R.T @ g_prev_w; g0 = g0 - d * (g0 @ d)
                g0 = unit(g0) if np.linalg.norm(g0) > 1e-6 else (tgt if tgt is not None else unit(np.cross(d, [1.0, 0, 0])))
                if tgt is None or w <= 0: g = g0
                else:
                    a = math.degrees(math.atan2(np.cross(g0, tgt) @ d, g0 @ tgt)) * w
                    a = max(-Clip.ROLL_RATE, min(Clip.ROLL_RATE, a))
                    a = max(-Clip.TWIST_LIM - cum, min(Clip.TWIST_LIM - cum, a))
                    cum += a
                    g = axis_rot(d, a) @ g0
            g_prev_w = R @ g
            B = rot_to(h.d0, d) @ h.base
            v = B @ G_LOC; v = unit(v - d * (v @ d))
            rl = math.degrees(math.atan2(np.cross(v, g) @ d, v @ g))
            if prev_rl is not None:
                while rl - prev_rl > 180: rl -= 360
                while rl - prev_rl < -180: rl += 360
            out.append(rl); prev_rl = rl
        return out

    def report(self):
        if not self.check: return ''
        w = [c[2] for c in self.check]; e = [c[3] for c in self.check if c[3] > 0]
        return f'{self.name}: 손목 {min(w):.0f}~{max(w):.0f}° 팔꿈치 {min(e) if e else 180:.0f}~{max(e) if e else 180:.0f}°'


def export(W, clips, path, keep=('idle', 'run_start', 'run', 'run_hold', 'run_end', 'walk_forward', 'walk_sideway', 'walk_backward')):
    out = {'format_version': '1.8.0', 'animations': {}}
    for c in clips: out['animations'][c.name] = c.export()
    for k in keep:
        if k in W.old and k not in out['animations']: out['animations'][k] = W.old[k]
    json.dump(out, open(path, 'w'), indent=1)

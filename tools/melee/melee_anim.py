"""잠식 근접무기 1인칭 동작 공용 (각목 anim_plank.py 방식을 무기마다 쓸 수 있게) — 요구 #294~.
무기 설정 Cfg: grip(root 피벗 = 손잡이), cam(idle_view), 손 자리(오른손 · 왼손, 모델 좌표), length(손잡이 → 끝 길이), idle 자세, 소리 경로.
자세는 화면 기준(on_screen) 또는 카메라 기준(at_cam)으로 적고, 팔은 매 순간 어깨 쪽으로 자동(auto_arms)."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim, euler_from, unwrap, rot_to, axis_rot
from geolib import Rbed
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)

class Cfg:
    def __init__(self, grip, cam, right, left, length, idle, snd, sh_r=(-7.0, -14.0, 3.0), sh_l=(2.0, -14.0, 3.0), one_hand=False):
        self.GRIP = np.asarray(grip, float); self.CAM = np.asarray(cam, float); self.LEN = length; self.IDLE = idle; self.SND = snd
        self.REST = {'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), np.asarray(right, float)),
                     'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), np.asarray(left, float))}
        self.SH_R = self.CAM + np.asarray(sh_r, float); self.SH_L = self.CAM + np.asarray(sh_l, float); self.one_hand = one_hand

def face_roll(d, face):
    """날(모델 −z)이 face 쪽을 보도록 끝 방향 d 둘레로 돌릴 각도. face = (화면 오른쪽, 위, 앞) — 모델로는 (−a, b, −c)."""
    d = unit(d); R0 = rot_to(np.array([0, 1.0, 0]), d); b0 = R0 @ np.array([0, 0, -1.0])
    f = np.array([-face[0], face[1], -face[2]], float); f = f - d * (f @ d)
    if np.linalg.norm(f) < 1e-6: return 0.0
    f = unit(f); b0 = unit(b0 - d * (b0 @ d))
    return math.degrees(math.atan2(np.cross(b0, f) @ d, b0 @ f))
def pose(d, pos, roll=0.0, face=None):
    d = unit(d)
    if face is not None: roll = face_roll(d, face)
    R = axis_rot(d, roll) @ rot_to(np.array([0, 1.0, 0]), d)
    return euler_from(R), np.asarray(pos, float)

class Melee(Anim):
    def __init__(self, cfg, name, length):
        super().__init__(name, length, cfg.REST); self.c = cfg; self.prev_rot = None; self.free = {}
    def key(self, t, d, pos, roll=0.0, ease='smooth', face=None):
        rot, p = pose(d, pos, roll, face); rot = unwrap(self.prev_rot, rot); self.prev_rot = rot
        self.tr('root', 'rotation').k(t, rot, ease); self.tr('root', 'position').k(t, p, ease); return self
    def idle_key(self, t, ease='smooth'): return self.key(t, *self.c.IDLE, ease=ease)
    def at_cam(self, t, d, rel, roll=0.0, ease='smooth', face=None):
        return self.key(t, d, np.asarray(rel, float) - (self.c.GRIP - self.c.CAM), roll, ease, face)
    def on_screen(self, t, grip, tip, roll=0.0, ease='smooth', face=None):
        """grip = (화면 x, 화면 y, 깊이), tip = 끝의 화면 (x, y) — FOV 70 · 16:9 에서 화면 끝 x ±1.25, y ±0.70."""
        sx, sy, dg = grip; g = np.array([-sx * dg, sy * dg, -dg]); tx, ty = tip
        u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - self.c.LEN ** 2
        zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_)
        return self.at_cam(t, u * zt - g, g, roll, ease, face)
    def auto_arms(self, step=1 / 15):
        n = int(round(self.length / step))
        for hn, sh in (('righthand', self.c.SH_R), ('lefthand', self.c.SH_L)):
            h = self.hands[hn]
            for i in range(n + 1):
                t = min(self.length, i * step)
                if any(a <= t <= b for a, b in self.free.get(hn, [])): continue
                R = Rbed(self.tr('root', 'rotation').at(t)); P = self.tr('root', 'position').at(t)
                hw = self.c.GRIP + R @ (h.c.at(t) - self.c.GRIP) + P
                h.d.k(t, R.T @ unit(sh - hw), 'lin')
        return self

def new(cfg, name, length):
    a = Melee(cfg, name, length); a.idle_key(0, 'lin'); return a
def static_idle(cfg):
    a = new(cfg, 'static_idle', 0.1); a.loop = True; a.auto_arms(); return a

# ── 이동 (덧입히기 · root 차이값만)
def _add(cfg, name, length, loop):
    a = Anim(name, length, cfg.REST); a.hands_on = False; a.loop = loop; return a
def idle(cfg):
    a = _add(cfg, 'idle', 3.0, True)
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(1.5, (0, 0.18, 0.05)).k(3.0, (0, 0, 0))
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(1.5, (0.6, 0, -0.4)).k(3.0, (0, 0, 0)); return a
def run_set(cfg, run_r, run_p):
    def run_start():
        a = _add(cfg, 'run_start', 0.35, False); a.tr('root', 'rotation').k(0.35, run_r, 'out'); a.tr('root', 'position').k(0.35, run_p, 'out'); return a
    def run():
        a = _add(cfg, 'run', 0.8, True); r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
        for t, s in ((0, 0), (0.2, 1), (0.4, 0), (0.6, -1), (0.8, 0)):
            r.k(t, (run_r[0] + 2.0 * abs(s), run_r[1] + 3.0 * s, run_r[2] + 1.5 * s), 'smooth' if t else 'lin')
            p.k(t, (run_p[0] + 0.5 * s, run_p[1] - 0.7 * abs(s), run_p[2]), 'smooth' if t else 'lin')
        return a
    def run_hold():
        a = _add(cfg, 'run_hold', 0.8, False); a.tr('root', 'rotation').k(0, run_r, 'lin'); a.tr('root', 'position').k(0, run_p, 'lin'); return a
    def run_end():
        a = _add(cfg, 'run_end', 0.35, False)
        a.tr('root', 'rotation').k(0, run_r, 'lin').k(0.35, (0, 0, 0), 'smooth'); a.tr('root', 'position').k(0, run_p, 'lin').k(0.35, (0, 0, 0), 'smooth'); return a
    return [run_start, run, run_hold, run_end]
def walk_set(cfg, amp=1.0):
    def mk(name, sx, sz):
        def f():
            a = _add(cfg, name, 1.0, True); r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
            for t, s in ((0, 0), (0.25, 1), (0.5, 0), (0.75, -1), (1.0, 0)):
                p.k(t, (0.35 * s * sx * amp, -0.3 * abs(s) * amp, 0.2 * abs(s) * sz * amp), 'smooth' if t else 'lin')
                r.k(t, (0.8 * abs(s) * amp, 1.2 * s * sx * amp, 0.8 * s * amp), 'smooth' if t else 'lin')
            return a
        return f
    return [mk('walk_forward', 1, 1), mk('walk_sideway', 1.6, 0.4), mk('walk_backward', 0.8, -1)]

def export(fns, path):
    out = {'format_version': '1.8.0', 'animations': {}}
    for f in fns:
        a = f(); out['animations'][a.name] = a.export()
    json.dump(out, open(path, 'w'), indent=1)
    return {k: v['animation_length'] for k, v in out['animations'].items()}

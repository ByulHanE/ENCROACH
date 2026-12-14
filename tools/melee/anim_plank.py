"""나무 각목 1인칭 동작 (LR 근접 상태 기계 이름 · 요구 #286 5단계). 잠식 자체 — 원작 키프레임 복사 없음.
좌표: 각목은 모델에서 세로(y 2.7 → 32.7), 손잡이 가운데 y 6.2 = root 피벗. +x = 화면 왼쪽, −z = 앞(멀어짐), 카메라 (6, 14.2, 12).
자세는 '각목 끝이 가리키는 방향(dir) + 손잡이 위치(pos) + 축 둘레 돌림(roll)'로 적고, 팔은 매 순간 어깨 쪽을 향하게 자동으로 맞춤.
피해 시점 (index delay): 왼쪽 7틱 = 0.35초 · 오른쪽 12틱 = 0.60초 → 동작에서 각목이 정면을 지나는 순간을 같은 시각에 둠.
이동 동작(idle · run · walk)은 LR 상태 기계가 덧입히기(additive)로 틀므로 root 의 차이값만 넣음."""
import sys, json, math
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim, euler_from, unwrap, rot_to, axis_rot
from geolib import Rbed
def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
GRIP = np.array([0.0, 6.2, 0.0]); CAM = np.array([6.0, 14.2, 12.0])
RIGHT_REST = np.array([0.0, 4.4, 0.0])      # 오른손: 테이프 아래쪽
LEFT_REST = np.array([0.0, 8.3, 0.0])       # 왼손: 테이프 위쪽 (두 주먹이 안 겹치게)
REST = {'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST),
        'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST)}
SH_R = CAM + np.array([-7.0, -14.0, 3.0]); SH_L = CAM + np.array([2.0, -14.0, 3.0])   # 어깨 (화면 밖 아래 · 두 손으로 쥐어 왼어깨가 안쪽으로 돎)
SND = 'encroach_gun:melee/wood_plank/'
def pose(d, pos, roll=0.0):
    """각목 끝 방향 d · 손잡이 이동 pos · 축 둘레 roll → root (rotation, position)."""
    d = unit(d); R = axis_rot(d, roll) @ rot_to(np.array([0, 1.0, 0]), d)
    return euler_from(R), np.asarray(pos, float)
IDLE = ((0.55, 0.8, -0.25), (2.5, 0, -3), 0)
class Melee(Anim):
    def __init__(self, name, length):
        super().__init__(name, length, REST); self.prev_rot = None; self.free = {}   # free: 손 이름 → [(t0, t1)] 자동 팔 맞춤 안 하는 구간
    def key(self, t, d, pos, roll=0.0, ease='smooth'):
        rot, p = pose(d, pos, roll); rot = unwrap(self.prev_rot, rot); self.prev_rot = rot
        self.tr('root', 'rotation').k(t, rot, ease); self.tr('root', 'position').k(t, p, ease); return self
    def at_cam(self, t, d, rel, roll=0.0, ease='smooth'):
        """손잡이 위치를 카메라 기준(오른쪽 −x · 아래 −y · 앞 −z)으로 적음."""
        return self.key(t, d, np.asarray(rel, float) - (GRIP - CAM), roll, ease)
    def on_screen(self, t, grip, tip, roll=0.0, ease='smooth'):
        """화면 기준으로 적기: grip = (화면 x, 화면 y, 깊이), tip = 각목 끝의 화면 (x, y). 화면 x 오른쪽 +, y 위 +,
        값은 깊이로 나눈 비율 (FOV 70 · 16:9 → 화면 끝 x ±1.25, y ±0.70). 각목 끝까지 길이 26.5 로 끝 깊이를 풂."""
        sx, sy, dg = grip; g = np.array([-sx * dg, sy * dg, -dg]); tx, ty = tip
        u = np.array([-tx, ty, -1.0]); A_ = u @ u; B_ = -2 * (u @ g); C_ = g @ g - 26.5 ** 2
        zt = (-B_ + math.sqrt(max(0.0, B_ * B_ - 4 * A_ * C_))) / (2 * A_)
        return self.at_cam(t, u * zt - g, g, roll, ease)
    def auto_arms(self, step=1 / 15):
        """팔(손 → 팔꿈치 방향)을 매 순간 어깨 쪽으로: root 가 크게 돌아도 팔이 엉뚱하게 꺾이지 않게."""
        n = int(round(self.length / step))
        for hn, sh in (('righthand', SH_R), ('lefthand', SH_L)):
            h = self.hands[hn]
            for i in range(n + 1):
                t = min(self.length, i * step)
                if any(a <= t <= b for a, b in self.free.get(hn, [])): continue
                R = Rbed(self.tr('root', 'rotation').at(t)); P = self.tr('root', 'position').at(t)
                c = h.c.at(t); hw = GRIP + R @ (c - GRIP) + P
                dl = R.T @ unit(sh - hw); h.d.k(t, dl, 'lin')
        return self
def new(name, length):
    a = Melee(name, length); a.key(0, *IDLE, ease='lin'); return a

def static_idle():
    a = new('static_idle', 0.1); a.loop = True; a.auto_arms(); return a

def draw():
    """꺼내기 (draw_time 20틱 = 1.0초): 오른손에 든 채 아래에서 올라와 → 왼손이 와서 잡음."""
    a = Melee('draw', 1.0)
    a.key(0, (-0.3, 0.5, 0.8), (-6, -14, 4), 0, 'lin').key(0.35, (0.2, 0.9, 0.2), (-1, -2, -1), 0, 'out')
    a.key(0.55, (0.6, 0.78, -0.2), (3, 0.6, -3.4), 0).key(0.75, (0.53, 0.8, -0.28), (2.3, -0.2, -2.9)).key(1.0, *IDLE)
    L = a.hands['lefthand']; a.free['lefthand'] = [(0, 0.62)]
    L.c.k(0, LEFT_REST + (6, -12, 6), 'lin').k(0.4, LEFT_REST + (6, -12, 6)).k(0.66, LEFT_REST, 'out')
    L.aim(0, (0.3, -0.9, 0.3), 0, 'lin').aim(0.4, (0.3, -0.9, 0.3))
    a.tr('camera', 'rotation').k(0.35, (-0.8, 0.4, 0.6)).k(0.6, (0.3, -0.2, -0.3)).k(0.9, (0, 0, 0))
    a.sounds[0.0] = SND + 'plank_draw'; a.auto_arms(); return a

def put_away():
    """넣기 (put_away_time 12틱 = 0.6초): 왼손 놓고 아래로."""
    a = Melee('put_away', 0.6)
    a.key(0.25, (0.2, 0.9, 0.2), (-1, -3, -1), 0).key(0.6, (-0.3, 0.5, 0.8), (-6, -15, 4), 0, 'in')
    L = a.hands['lefthand']; a.free['lefthand'] = [(0.2, 0.6)]
    L.c.k(0.15, LEFT_REST, 'lin').k(0.45, LEFT_REST + (6, -12, 6), 'in'); L.aim(0.2, (0.3, -0.9, 0.3))
    a.sounds[0.0] = SND + 'plank_putaway'; a.auto_arms(); return a

def melee_1():
    """왼쪽 클릭 ① (요구 #290 다시 만듦) — 오른쪽 어깨 위로 치켜들었다가 왼쪽 아래로 대각선 내려치기 (가운데 통과 0.35초 = delay 7틱)."""
    a = new('melee_1', 0.9)
    a.on_screen(0.14, (0.55, -0.25, 12), (1.0, 0.9), 0, 'out')               # 오른쪽 어깨 위로 치켜듦
    a.on_screen(0.22, (0.6, -0.15, 12), (0.95, 1.1), 0)                       # 힘 모음
    a.on_screen(0.30, (0.5, -0.35, 12), (0.55, 0.6), 0, 'in')             # 내려오기 시작
    a.on_screen(0.35, (0.35, -0.5, 12), (-0.6, 0.05), 0, 'lin')           # 가운데 대각선 통과 — 맞음
    a.on_screen(0.42, (0.1, -0.7, 12), (-1.2, -0.4), 0, 'out')          # 왼쪽 아래로 지나감
    a.on_screen(0.55, (-0.05, -0.85, 12.5), (-1.3, -0.8), 0)                # 왼쪽 아래 끝
    a.key(0.9, *IDLE)
    a.tr('camera', 'rotation').k(0.14, (-0.8, -0.6, -0.6)).k(0.35, (1.4, 1.0, 1.4), 'snap').k(0.5, (-0.4, -0.3, -0.4)).k(0.8, (0, 0, 0))
    a.sounds[0.26] = SND + 'plank_swing_1'; a.auto_arms(); return a

def melee_2():
    """왼쪽 클릭 ② (#290) — 왼쪽 아래로 내렸다가 오른쪽 위로 대각선 걷어 올려치기 (가운데 통과 0.35초)."""
    a = new('melee_2', 0.9)
    a.on_screen(0.16, (0.0, -0.7, 12), (-1.15, -0.6), 0, 'out')           # 왼쪽 아래로 내림
    a.on_screen(0.22, (-0.05, -0.75, 12), (-1.2, -0.7), 0)
    a.on_screen(0.30, (0.1, -0.6, 12), (-0.75, -0.15), 0, 'in')
    a.on_screen(0.35, (0.3, -0.5, 12), (0.85, 0.4), 0, 'lin')              # 가운데 대각선 통과 — 맞음
    a.on_screen(0.42, (0.5, -0.35, 12), (1.25, 0.75), 0, 'out')           # 오른쪽 위로 지나감
    a.on_screen(0.55, (0.55, -0.25, 12), (1.15, 1.0), 0)
    a.key(0.9, *IDLE)
    a.tr('camera', 'rotation').k(0.16, (0.8, 0.6, 0.6)).k(0.35, (-1.2, -1.0, -1.3), 'snap').k(0.5, (0.4, 0.3, 0.4)).k(0.8, (0, 0, 0))
    a.sounds[0.26] = SND + 'plank_swing_2'; a.auto_arms(); return a

def melee_3():
    """오른쪽 클릭 — 머리 위로 들어 내리치기 (내려찍는 순간 0.60초 = delay 12틱, 쿨다운 1.7초)."""
    a = new('melee_3', 1.6)
    a.at_cam(0.30, (0.35, 0.75, 0.55), (-8, -4, -7), 0, 'out')               # 오른쪽 어깨 위로 크게 젖혀 듦
    a.at_cam(0.48, (0.38, 0.72, 0.58), (-8.3, -3.5, -6.5), 0)                     # 버팀
    a.on_screen(0.56, (0.55, -0.2, 10.5), (0.1, 0.65), 0, 'in')              # 내려오는 중
    a.on_screen(0.60, (0.45, -0.68, 11), (0.0, -0.12), 0, 'lin')            # 내려찍음 — 맞음
    a.on_screen(0.66, (0.45, -0.74, 11), (0.0, -0.18), 0, 'out')            # 반동으로 살짝 더
    a.on_screen(0.72, (0.45, -0.67, 11), (0.0, -0.11), 0)                   # 튕김
    a.on_screen(0.95, (0.45, -0.7, 11), (0.0, -0.15), 0)                  # 박힌 채 잠깐
    a.on_screen(1.35, (0.35, -0.55, 14), (-0.2, 0.5), 0)                    # 들어 올림
    a.key(1.6, *IDLE)
    a.tr('camera', 'rotation').k(0.3, (-2.5, 0, 0)).k(0.5, (-3.0, 0, 0)).k(0.6, (4.5, 0.3, -1.5), 'snap').k(0.7, (-1.2, -0.2, 0.6)).k(0.82, (0.6, 0, -0.2)).k(1.1, (0, 0, 0))
    a.sounds[0.50] = SND + 'plank_swing_heavy'; a.auto_arms(); return a

def inspect():
    """살펴보기 (3.2초): 각목을 가로로 들어 보고 → 축으로 돌려 반대 면 → 끝(톱 자른 면)을 들여다봄 → 왼손으로 두 번 툭툭 → 제자리."""
    a = new('inspect', 3.2)
    a.key(0.5, (0.95, 0.15, -0.25), (1.0, 3.0, -4.0), 0, 'out')
    a.key(0.9, (0.95, 0.12, -0.28), (1.0, 3.0, -4.2), 10)
    a.key(1.4, (0.95, 0.15, -0.25), (1.0, 3.2, -4.0), 120)                  # 축 둘레로 돌려 반대 면
    a.key(2.0, (0.5, 0.55, 0.15), (0.5, 0.0, -5.0), 120)                    # 끝을 들어 자른 면을 봄
    a.key(2.5, (0.55, 0.6, 0.1), (0.8, 0.2, -5.2), 120)
    a.key(3.2, *IDLE)
    L = a.hands['lefthand']; a.free['lefthand'] = [(2.0, 2.65)]
    TAP = np.array([0.95, 18.0, 0.0])                                         # 각목 가운데 옆면
    L.c.k(2.0, LEFT_REST, 'lin').k(2.15, TAP + (0.8, 0, 0), 'smooth').k(2.22, TAP, 'snap').k(2.3, TAP + (0.8, 0, 0)).k(2.37, TAP, 'snap').k(2.5, TAP + (1.0, 0, 0)).k(2.75, LEFT_REST, 'smooth')
    L.aim(2.15, (0.6, -0.6, 0.5)).aim(2.5, (0.6, -0.6, 0.5))
    a.tr('camera', 'rotation').k(0.5, (0.6, 0.6, 0.0)).k(2.0, (-0.6, 0.8, 0.2)).k(2.5, (-0.4, 0.4, 0)).k(3.1, (0, 0, 0))
    a.sounds[0.05] = SND + 'plank_draw'; a.sounds[1.0] = SND + 'plank_turn'; a.sounds[2.2] = SND + 'plank_tap'; a.sounds[2.36] = SND + 'plank_tap'
    a.auto_arms(); return a

# ── 이동 (덧입히기 · root 차이값만)
def _add(name, length, loop):
    a = Anim(name, length, REST); a.hands_on = False; a.loop = loop; return a
def idle():
    a = _add('idle', 3.0, True)
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(1.5, (0, 0.18, 0.05)).k(3.0, (0, 0, 0))
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(1.5, (0.6, 0, -0.4)).k(3.0, (0, 0, 0)); return a
RUN_R, RUN_P = (-25, 0, -50), (-2, -3, -1)     # 달릴 때: 끝을 오른쪽 어깨 쪽으로 눕혀 세움 (덧입히기 차이값, 미리보기로 맞춤)
def run_start():
    a = _add('run_start', 0.35, False)
    a.tr('root', 'rotation').k(0.35, RUN_R, 'out'); a.tr('root', 'position').k(0.35, RUN_P, 'out'); return a
def run():
    a = _add('run', 0.8, True); r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    for t, s in ((0, 0), (0.2, 1), (0.4, 0), (0.6, -1), (0.8, 0)):
        r.k(t, (RUN_R[0] + 2.0 * abs(s), RUN_R[1] + 3.0 * s, RUN_R[2] + 1.5 * s), 'smooth' if t else 'lin')
        p.k(t, (RUN_P[0] + 0.5 * s, RUN_P[1] - 0.7 * abs(s), RUN_P[2]), 'smooth' if t else 'lin')
    return a
def run_hold():
    a = _add('run_hold', 0.8, False); a.tr('root', 'rotation').k(0, RUN_R, 'lin'); a.tr('root', 'position').k(0, RUN_P, 'lin'); return a
def run_end():
    a = _add('run_end', 0.35, False)
    a.tr('root', 'rotation').k(0, RUN_R, 'lin').k(0.35, (0, 0, 0), 'smooth'); a.tr('root', 'position').k(0, RUN_P, 'lin').k(0.35, (0, 0, 0), 'smooth'); return a
def _walk(name, sx, sz):
    a = _add(name, 1.0, True); r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    for t, s in ((0, 0), (0.25, 1), (0.5, 0), (0.75, -1), (1.0, 0)):
        p.k(t, (0.35 * s * sx, -0.3 * abs(s), 0.2 * abs(s) * sz), 'smooth' if t else 'lin')
        r.k(t, (0.8 * abs(s), 1.2 * s * sx, 0.8 * s), 'smooth' if t else 'lin')
    return a
def walk_forward(): return _walk('walk_forward', 1, 1)
def walk_sideway(): return _walk('walk_sideway', 1.6, 0.4)
def walk_backward(): return _walk('walk_backward', 0.8, -1)
ALL = [static_idle, draw, put_away, melee_1, melee_2, melee_3, inspect, idle, run_start, run, run_hold, run_end, walk_forward, walk_sideway, walk_backward]
if __name__ == '__main__':
    out = {'format_version': '1.8.0', 'animations': {}}
    for f in ALL:
        a = f(); out['animations'][a.name] = a.export()
    json.dump(out, open(sys.argv[1], 'w'), indent=1); print('ok', {k: v['animation_length'] for k, v in out['animations'].items()})

"""사제 파이프 샷건 1인칭 동작 (TaCZ, 요구 #278). 소리: 발사 · 재장전 = SBW 수제 산탄총, 꺼내기 · 넣기 · 살펴보기 = TaCZ 쌍열 산탄총.
재장전 = SBW 처럼 총구로 넣는 전장식: 총구를 세움 → 왼손이 탄을 가져와 총구에 꽂음 → 판 아래 꽂을대를 뽑아 → 관마다 다짐 → 꽂을대 제자리 → 내림.
SBW 소리 박자 — 빈 재장전(3.86초): 0.85 · 1.10 탄 꽂음, 1.55 꽂을대 뽑음, 1.80 · 2.25 · 2.45 다짐, 2.80 꽂을대 제자리.
               한 발 재장전(3.36초): 0.85 탄 꽂음, 1.45 꽂을대 뽑음, 1.70 다짐, 2.30 꽂을대 제자리."""
import sys, json
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp'); sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from fpanim import Anim

def unit(v): v = np.asarray(v, float); return v / np.linalg.norm(v)
# 모델 좌표 (−z 앞, +x 총의 왼쪽, ×1.2 적용 뒤)
PIPE = {'l': np.array([0.912, 5.304]), 'r': np.array([-0.912, 5.304])}
MUZ_Z = -4.81
ROD_FRONT = np.array([0.03, 3.53, -3.44])       # 꽂을대 앞끝 (판 아래)
RIGHT_REST = np.array([-0.25, 1.9, 7.3])         # 권총 손잡이 (주먹 가운데)
LEFT_REST = np.array([0.7, 2.7, 1.8])            # 판 아래 · 방아쇠 단추 앞을 받침
REST = {'lefthand': ((-6, 19, 8), (107.07, -26.54, -157.79), LEFT_REST),
        'righthand': ((6, 19, 8), (96.07, 8.95, -179.05), RIGHT_REST)}
DR0 = unit((-0.28, -0.42, 0.86)); DL0 = unit((0.42, -0.5, 0.76))
DL_DOWN = unit((0.25, -0.95, 0.15)); DL_UP = unit((0.38, -0.55, 0.74))
SHELL_IN = -9.5                                   # 탄 앞끝이 총구 밖으로 반쯤 나온 위치 (원래 자리에서 z 이동)
SHELL_OUT = -13.0                                 # 총구 앞 (손에 든 채)
ROD_PULL = -10.5                                  # 판 아래에서 앞으로 다 뽑은 위치 (뒤끝이 총구 앞)
SLOW = 1.25                                       # 재장전 전체를 1.25배 느리게 (사용자: 장전이 조금 빠름) — 소리도 같은 비율로 늘림(ps_pack.py)

def new(name, length):
    a = Anim(name, length, REST)
    a.hands['righthand'].aim(0, DR0, 0, 'lin'); a.hands['lefthand'].aim(0, DL0, 0, 'lin')
    return a

def static_idle():
    a = new('static_idle', 0.1); a.loop = True
    a.tr('constraint', 'rotation').k(0, (0.2, 0.2, 0.2), 'lin'); a.tr('constraint', 'position').k(0, (0.1, 0.1, 0.1), 'lin')
    return a

def shoot():
    """권총만 한 산탄총 — 손목이 크게 꺾여 튀어오름."""
    a = new('shoot', 0.5); a.hands_on = False
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.0333, (11.0, -2.0, 5.0), 'snap').k(0.1, (4.0, 0.8, -2.0)).k(0.2, (-1.2, -0.3, 0.8)).k(0.32, (0.3, 0, -0.2)).k(0.5, (0, 0, 0))
    p.k(0.0333, (0.2, 0.6, 2.2), 'snap').k(0.1, (0.1, 0.2, 1.0)).k(0.2, (0, -0.1, 0.2)).k(0.5, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.0333, (1.8, 0.4, 2.2), 'snap').k(0.0667, (-0.9, -0.2, -1.2)).k(0.1333, (0.4, 0.1, 0.6)).k(0.25, (0, 0, 0))
    return a

def draw():
    a = new('draw', 0.6)
    a.tr('root', 'rotation').k(0, (-40, 20, 25), 'lin').k(0.3, (4, -2, -3), 'out').k(0.45, (-0.8, 0.5, 0.8)).k(0.6, (0, 0, 0))
    a.tr('root', 'position').k(0, (-2, -9, 3), 'lin').k(0.3, (0, 0.3, -0.3), 'out').k(0.6, (0, 0, 0))
    a.tr('camera', 'rotation').k(0.15, (-0.6, 0.3, 0.6)).k(0.35, (0.2, 0, -0.2)).k(0.55, (0, 0, 0))
    L = a.hands['lefthand']
    L.c.k(0, LEFT_REST + (2.5, -6.0, 4.0), 'lin').k(0.15, LEFT_REST + (2.5, -6.0, 4.0)).k(0.42, LEFT_REST, 'out')
    L.aim(0, DL_DOWN, 0, 'lin').aim(0.15, DL_DOWN).aim(0.42, DL0, 0, 'out')
    return a

def put_away():
    a = new('put_away', 0.4)
    a.tr('root', 'rotation').k(0, (0, 0, 0), 'lin').k(0.4, (-42, 20, 26), 'in')
    a.tr('root', 'position').k(0, (0, 0, 0), 'lin').k(0.4, (-2, -10, 3), 'in')
    L = a.hands['lefthand']; L.c.k(0.15, LEFT_REST + (2.5, -6.0, 4.0), 'in'); L.aim(0.15, DL_DOWN, 0, 'in')
    a.tr('camera', 'rotation').k(0.1, (0.4, 0.2, -0.5)).k(0.4, (0, 0, 0))
    return a

def rod_at(pipe, dz):
    """꽂을대를 관(pipe) 안에 꽂은 위치 (뒤끝이 관 안쪽 dz)."""
    x, y = PIPE[pipe]; return np.array([x - ROD_FRONT[0], y - ROD_FRONT[1], dz])

def reload(empty=True):
    L = 4.2 if empty else 3.3
    a = new('reload_empty' if empty else 'reload_tactical', L)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    UP = (-38, -26, 24); UPP = (-2.5, -2.5, -2.0)                      # 총구를 세우고 조금 앞 · 아래 · 가운데로
    down_t = 3.05 if empty else 2.35
    r.k(0.1, (3, -2, 1)).k(0.45, UP, 'out').k(down_t, UP, 'lin').k(L - 0.3, (-3, 1, 1), 'smooth').k(L, (0, 0, 0))
    p.k(0.45, UPP, 'out').k(down_t, UPP, 'lin').k(L - 0.3, (0, 0.3, 0)).k(L, (0, 0, 0))
    # 탄: 원래 관 속(안 보임) → 왼손이 들고 와 총구에 꽂음 → 다질 때 뒤로 밀려 들어감
    shells = ['r', 'l'] if empty else ['r']                            # 카메라 쪽(오른쪽) 관부터 — 꽂을대가 잘 보이게
    insert_t = {'r': 0.85, 'l': 1.10}
    ram = {'r': (1.80, 2.25), 'l': (2.25, 2.62)} if empty else {'r': (1.62, 2.05)}
    for s in ('l', 'r'):
        sp = a.tr('shell_' + s, 'position'); ss = a.tr('shell_' + s, 'scale')
        if s not in shells: continue
        ss.k(0, (1, 1, 1), 'lin').k(0.3, (1, 1, 1), 'lin').k(0.3001, (0, 0, 0), 'step').k(0.5, (0, 0, 0), 'lin').k(0.5001, (1, 1, 1), 'step')
        t_in = insert_t[s]; r0, r1 = ram[s]
        HOLD = np.array([0.0 if s == 'r' else -1.8, -1.6, SHELL_OUT])          # 손에 든 탄 (두 발이면 나란히)
        sp.k(0.5, tuple(HOLD + (2.5, -6.0, 6.0)), 'step').k(t_in - 0.12, tuple(HOLD), 'out').k(t_in, (0, 0, SHELL_IN), 'snap')
        sp.k(r0, (0, 0, SHELL_IN), 'lin').k(r1, (0, 0, 0), 'smooth')
    # 꽂을대
    rp = a.tr('ramrod', 'position')
    t_grab = 1.25 if empty else 1.12; t_out = 1.55 if empty else 1.45; t_back = 2.80 if empty else 2.30
    rp.k(t_grab, (0, 0, 0), 'lin').k(t_out - 0.1, (0, 0, ROD_PULL), 'in').k(t_out, (0, -0.4, ROD_PULL - 0.4), 'out')
    seq = [('r', 1.80, 2.25, 3), ('l', 2.25, 2.62, 2)] if empty else [('r', 1.62, 2.05, 3)]
    ra = a.tr('ramrod', 'rotation')
    def tamp(pipe, t0, t1, n):
        rp.k(t0 - 0.12, tuple(rod_at(pipe, -9.5)), 'smooth').k(t0, tuple(rod_at(pipe, -4.6)), 'snap')
        for i in range(n):
            u0 = t0 + (t1 - t0) * (i + 0.5) / n; u1 = t0 + (t1 - t0) * (i + 1) / n
            rp.k(u0, tuple(rod_at(pipe, -6.0)), 'smooth').k(u1, tuple(rod_at(pipe, -4.2)), 'snap')
    for pipe, t0, t1, n in seq: tamp(pipe, t0, t1, n)
    last_t1 = seq[-1][2]
    rp.k(last_t1 + 0.12, tuple(rod_at(seq[-1][0], -10.0)), 'smooth').k(t_back - 0.18, (0, -0.4, ROD_PULL - 0.4), 'smooth').k(t_back, (0, 0, 0), 'snap')
    ra.k(t_out, (0, 0, 0), 'lin').k(t_out + 0.12, (-6, 3, 0)).k(seq[0][1] - 0.12, (0, 0, 0)).k(last_t1 + 0.12, (0, 0, 0), 'lin').k(last_t1 + 0.3, (-5, -3, 0)).k(t_back - 0.18, (0, 0, 0))
    # 왼손: 받침 → 아래(탄 꺼냄) → 탄 들고 총구 → 꽂음 → 꽂을대 앞끝 잡아 뽑음 → 다짐 → 제자리 → 받침
    Lh = a.hands['lefthand']
    def rod_hand(t):                                 # 꽂을대 앞끝 바로 뒤를 잡음 (모델 좌표)
        return ROD_FRONT + rp.at(t) + np.array([0.15, -0.45, -0.2])
    Lh.c.k(0.12, LEFT_REST, 'lin').k(0.32, LEFT_REST + (2.5, -6.0, 4.0), 'in').k(0.5, LEFT_REST + (2.5, -6.0, 4.0), 'lin')
    def shell_world(s, t):                           # 탄 뒤끝 (모델 좌표)
        return np.array([PIPE[s][0], PIPE[s][1], 6.3]) + a.tr('shell_' + s, 'position').at(t)
    GRAB = np.array([0.35, -0.75, 0.2])               # 탄 뒤끝을 손가락으로 쥠
    Lh.c.k(insert_t[shells[0]] - 0.12, shell_world(shells[0], insert_t[shells[0]] - 0.12) + GRAB, 'out')
    for s in shells: Lh.c.k(insert_t[s], shell_world(s, insert_t[s]) + GRAB, 'snap')
    Lh.c.k(t_grab, rod_hand(t_grab), 'smooth')
    for tt in np.arange(t_grab + 0.05, t_back + 0.001, 0.05): Lh.c.k(round(float(tt), 3), rod_hand(tt), 'lin')
    Lh.c.k(t_back + 0.25, LEFT_REST + (0.5, -1.0, 1.0), 'smooth').k(down_t + 0.1, LEFT_REST, 'smooth')
    Lh.aim(0.12, DL0, 0, 'lin').aim(0.32, DL_DOWN, 0, 'in').aim(0.55, DL_DOWN, 0, 'lin').aim(insert_t[shells[0]] - 0.12, DL_UP)
    Lh.aim(t_grab, unit((0.4, -0.75, 0.55))).aim(t_out, unit((0.35, -0.6, 0.72))).aim(seq[0][1], DL_UP).aim(t_back, unit((0.4, -0.75, 0.55))).aim(down_t + 0.1, DL0)
    # 카메라 (탄 꽂음 · 다짐 · 꽂을대 제자리 박자)
    c = a.tr('camera', 'rotation')
    c.k(0.45, (0.5, -0.3, -0.6)).k(0.7, (0, 0, 0))
    for t in ([0.85, 1.10, 1.80, 2.25, 2.45, 2.80] if empty else [0.85, 1.70, 2.30]):
        c.k(t, (0.5, 0.2, 0.7), 'snap').k(t + 0.12, (-0.2, 0, -0.3)).k(t + 0.22, (0, 0, 0))
    c.k(L - 0.25, (0.6, 0, 0.5)).k(L, (0, 0, 0))
    a.warp([(0, 0), (L, L * SLOW)], round(L * SLOW, 4))
    return a

def inspect(empty=False):
    """왼쪽 면 · 총구 쪽 보기 → 돌려 오른쪽 면(전선 · 마개) → 돌아옴."""
    a = new('inspect_empty' if empty else 'inspect', 3.6)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.5, (6, -55, -28)).k(1.3, (8, -60, -31)).k(1.8, (4, 0, -5)).k(2.1, (0, 50, 8)).k(2.9, (-2, 58, 12)).k(3.6, (0, 0, 0))
    p.k(0.5, (3.0, 0.5, -5.0)).k(1.3, (3.2, 0.7, -5.2)).k(1.8, (0.0, -1.5, -6.0)).k(2.1, (-2.6, 0.2, -6.5)).k(2.9, (-2.8, 0.4, -6.8)).k(3.6, (0, 0, 0))
    Lh = a.hands['lefthand']
    Lh.c.k(0.25, LEFT_REST + (2.5, -6.0, 4.0), 'in').k(3.25, LEFT_REST + (2.5, -6.0, 4.0), 'lin').k(3.55, LEFT_REST, 'out')
    Lh.aim(0.25, DL_DOWN, 0, 'in').aim(3.25, DL_DOWN, 0, 'lin').aim(3.55, DL0, 0, 'out')
    a.tr('camera', 'rotation').k(0.5, (0.5, -0.3, -0.6)).k(1.3, (0, 0, 0)).k(2.1, (-0.4, 0.4, 0.7)).k(3.6, (0, 0, 0))
    return a

def reload_full():
    """탄 2발이 다 들어 있을 때 R: 장전 없이 총을 살짝 들어 총구 쪽을 한 번 보고 끝 (요구 #283, TaCZ 윈체스터 1866 처럼)."""
    a = new('reload_full', 1.1)
    r = a.tr('root', 'rotation'); p = a.tr('root', 'position')
    r.k(0.3, (-16, -14, 18), 'out').k(0.65, (-18, -16, 21)).k(1.1, (0, 0, 0), 'smooth')
    p.k(0.3, (-1.0, 0.6, -1.2), 'out').k(0.65, (-1.1, 0.7, -1.3)).k(1.1, (0, 0, 0), 'smooth')
    a.tr('camera', 'rotation').k(0.3, (0.4, -0.2, -0.5)).k(0.7, (0, 0, 0))
    return a

ALL = [static_idle, draw, put_away, shoot, lambda: reload(True), lambda: reload(False), reload_full, inspect, lambda: inspect(True)]
def build(): return [f() for f in ALL]
if __name__ == '__main__':
    out = {'format_version': '1.8.0', 'animations': {}}
    anims = build()
    for x in anims:
        e = x.export(); e.pop('sound_effects', None); out['animations'][x.name] = e
    path = sys.argv[1] if len(sys.argv) > 1 else '/tmp/ps/pipe_shotgun.animation.json'
    json.dump(out, open(path, 'w'), separators=(',', ':'))
    print('ok', path, {x.name: x.length for x in anims})

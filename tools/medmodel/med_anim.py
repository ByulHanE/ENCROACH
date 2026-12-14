"""잠식 의료품 1인칭 동작 (요구 #304 ⑤) — 잠식 자체 (LR · 타르코프 키프레임 안 씀).
  python3 med_anim.py <id> <out.json>
도구 medfp.py: 물건 · 양손을 화면 기준으로 적고 30fps 로 계산. 왼팔 = 치료받는 팔(손목에 감음).
  무균 붕대 2.5초: 포장 끝 찢기 → 롤 꺼내기 → 포장 버림 → 왼 손목 2바퀴 반 감기 → 끝 눌러 붙임
  군용 붕대 2.5초: 찢기 → 패드 붕대 꺼냄 → 손목에 패드 대고 두 바퀴 → 압박 고리 걸기
  회전식 지혈대 3.5초: 왼팔에 끼움 → 띠 당겨 조임 → 막대 한 바퀴 반 돌림 → 걸쇠에 끼움 → 시간 띠 툭
  지혈 과립 주입기 3초: 왼손이 캡 뺌 → 아래(상처)로 → 밀대 1칸 밀기 → 올림 → 캡 다시 끼움
  고정 부목 5초: 날개 벌림 → 왼팔 아래 댐 → 날개 오므림 → 찍찍이 띠 2개 덮어 붙임 → 툭툭
  알루미늄 부목 4초: 끝 풀어 펴기 → 구부리기 → 왼팔 아래 댐 → 눌러 맞춤"""
import sys, os, json, math
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from medfp import Clip, S, unit, RIGHT, UP, BACK, CAM
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from geolib import Rbed

A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
ID = sys.argv[1]; OUT = sys.argv[2] if len(sys.argv) > 2 else None
GEO = f'{A}/geo_models/consumable/{ID}_geo.json'
META = json.load(open(f'/tmp/med6/{ID}_meta.json')); HALF = META['len'] / 2
LEFT = -RIGHT; FWD = -BACK; DOWN = -UP
RI = Rbed([-90, 0, 0])
_g = json.load(open(GEO))['minecraft:geometry'][0]; BP = {b['name']: np.array(b['pivot'], float) for b in _g['bones']}
def loc(b, add=(0, 0, 0)): return RI @ BP[b] + np.asarray(add, float)       # 뼈 피벗의 root 국소 좌표 (쉼 자세)
def gp(b, add=(0, 0, 0)): return BP[b] + np.asarray(add, float)             # 뼈 피벗의 geo 좌표 (+ geo 덧)
L_OFF = ('w', S(-0.75, -1.25, 8.0)); L_ARM = ('w', S(0.2, -0.02, 10.0)); L_ARM2 = ('w', S(0.22, -0.08, 10.1))
ARM_DIR = unit(LEFT + DOWN * 0.3 + BACK * 0.2)   # 치료받는 왼 아래팔: 화면을 왼쪽으로 가로지름
def present(c, t0, t1, t_end, ease='out'):
    c.larm(t0, None, 'lin'); c.larm(t1, ARM_DIR, ease); c.larm(t_end, ARM_DIR, 'lin'); return c
K = 3.4          # 주먹에서 손목 감는 곳까지 (팔 큐브 위 손목)
BEHIND = FWD * 1.2 + DOWN * 2.7   # 주먹을 물건 뒤 · 아래로 (물건이 주먹 앞에 보이게)
def g_(local, extra=(0, 0, 0)): return ('iw', np.asarray(local, float), BEHIND + np.asarray(extra, float))
WR = 50.0        # 감은 고리 확대 (geo 는 1/50)
from med_pack import SCALE
KS = SCALE.get(ID, 1.0)   # 물건 크기 줄임 배율 (12/7)
def arm_d(d): return 1.6 + (d - 1.6) * KS + 0.12 * (1 - KS)   # 팔 중심~물건 중심 거리: 팔 반지름 1.6 + 물건 반 두께(줄인 만큼)

HOLD = {   # 대기: (화면 x, y, 깊이), 긴 축, 윗면, 오른손 물건 국소점
    'aseptic_bandage': ((0.36, -0.28, 6.5), unit(UP + LEFT * 0.35 + BACK * 0.1), unit(BACK + RIGHT * 0.45), (0, -(HALF + 1.0), 0)),
    'army_bandage': ((0.38, -0.3, 7.5), unit(UP + LEFT * 0.3), unit(BACK + RIGHT * 0.5), (0, -(HALF + 0.8), 0)),
    'tourniquet': ((0.4, -0.3, 8.0), unit(UP + LEFT * 0.4), unit(BACK + RIGHT * 0.3), (0, -(HALF + 0.8) if KS == 1 else -HALF * 0.55, 0)),
    'hemostatic': ((0.42, -0.32, 8.5), unit(UP + LEFT * 0.3 + FWD * 0.1), unit(BACK + RIGHT * 0.4), (0, -0.3, -1.2)),
    'splint': ((0.42, -0.3, 8.0), unit(UP + LEFT * 0.25), unit(BACK + RIGHT * 0.5), (0, -(HALF - 3.0) if KS == 1 else -HALF * 0.45, -1.4 * KS)),
    'alu_splint': ((0.36, -0.28, 6.0), unit(UP + LEFT * 0.3), unit(BACK + RIGHT * 0.5), (0, -(HALF + 1.2) if KS == 1 else -HALF * 0.3, 0)),
}[ID]
USE = {'aseptic_bandage': 2.5, 'army_bandage': 2.5, 'tourniquet': 3.5, 'hemostatic': 3.0, 'splint': 5.0, 'alu_splint': 4.0}[ID]


def new(name, length):
    c = Clip(ID, name, length, GEO); return c
def idle_at(c, t, ease='smooth', dx=0.0, dy=0.0):
    (sx, sy, dz), ln, top, rh = HOLD
    c.item_at(t, S(sx + dx, sy + dy, dz), ln, top, ease); c.h('R', t, g_(rh), ease); return c
def hide_wrap(c):
    c.tr('wrap', 'scale', 0, (0, 0, 0), 'lin'); return c


# ---------------------------------------------------------------- 공통: 대기 · 꺼내기 · 넣기
def static_idle():
    c = new('static_idle', 0.1); c.loop = True; idle_at(c, 0, 'lin'); c.h('L', 0, L_OFF, 'lin'); return c.bake()
def draw():
    D = 0.6; c = new('draw', D)
    idle_at(c, 0, 'lin', 0.45, -0.95); idle_at(c, D * 0.65, 'out', -0.02, 0.03); idle_at(c, D)
    c.h('L', 0, L_OFF, 'lin'); c.snd(0.0, 'draw')
    c.cam.k(D * 0.5, (0.6, -0.3, -0.4)).k(D, (0, 0, 0)); return c.bake()
def put_away():
    P = 0.5; c = new('put_away', P)
    idle_at(c, 0, 'lin'); idle_at(c, P, 'in', 0.45, -0.95); c.h('L', 0, L_OFF, 'lin'); c.snd(0.0, 'putaway'); return c.bake()


# ---------------------------------------------------------------- 붕대 (무균 · 군용)
def bandage_use(army):
    U = USE; c = new('use', U)
    TOP = loc('pack_top'); BOT = (0, -(HALF + 0.6), 0)
    idle_at(c, 0, 'lin'); c.h('L', 0, L_OFF, 'lin')
    mid = S(0.06, -0.12, 7.5 if not army else 8.5)
    c.item_at(0.3, mid, unit(UP + LEFT * 0.1), unit(BACK + RIGHT * 0.15))
    c.h('L', 0.3, g_(BOT, LEFT * 0.3)); c.h('R', 0.3, g_(TOP + np.array([0, 0.3, 0]), RIGHT * 0.3))
    c.snd(0.08, 'grab')
    # 찢기: 오른손이 윗끝을 비틀어 뜯어 오른쪽 위로 → 휙 버림
    c.h('R', 0.42, g_(TOP + np.array([0, 0.3, 0]), RIGHT * 0.3))
    c.follow('pack_top', 'R', 0.42, 0.7, -BEHIND - RIGHT * 0.3)
    c.tr('pack_top', 'rotation', 0.42, (0, 0, 0), 'lin').tr('pack_top', 'rotation', 0.58, (0, 0, -35))
    c.h('R', 0.58, ('w', mid + np.array([-1.3, 1.2, 0])))
    c.tr('pack_top', 'scale', 0.62, (1, 1, 1), 'lin').tr('pack_top', 'scale', 0.7, (0, 0, 0), 'in')
    c.snd(0.44, 'tear')
    c.cam.k(0.45, (0.4, 0.2, 0.6)).k(0.7, (0, 0, 0))
    # 롤 꺼내기
    RO = loc('roll')
    c.h('R', 0.76, g_(RO + np.array([0, HALF * 0.6, 0])))
    c.follow('roll', 'R', 0.84, 2.3, -BEHIND)
    c.h('R', 1.0, ('w', mid + np.array([-0.8, 2.4, 0.4])))
    c.snd(0.86, 'pull')
    c.tr('tail', 'scale', 0.8, (1, 1, 1), 'lin').tr('tail', 'scale', 0.84, (0, 0, 0), 'lin')
    # 포장 버림: 왼손이 포장을 아래로 떨어뜨림 → 사라짐
    c.follow('pack', 'L', 0.9, 1.12, -BEHIND)
    c.h('L', 0.9, g_(BOT)); c.h('L', 1.12, ('w', S(-0.2, -1.4, 7.5)), 'in')
    c.tr('pack', 'scale', 1.1, (1, 1, 1), 'lin').tr('pack', 'scale', 1.14, (0, 0, 0), 'lin')
    # 왼팔 내밀기
    c.h('L', 1.38, L_ARM, 'out'); present(c, 1.12, 1.38, U)
    # 감기: 손목 둘레를 돈다 (군용: 먼저 패드를 손목에 댐)
    T0 = 1.42; T1 = 2.12; turns = 2.5 if not army else 2.0
    if army:
        c.h('R', T0, ('orb', K, 2.9, 100, BEHIND)); c.snd(T0, 'pad')
        T0 += 0.12
    c.h('R', T0, ('orb', K, 3.0, 90, BEHIND))
    n = int(turns * 8)
    for k in range(1, n + 1):
        c.h('R', T0 + (T1 - T0) * k / n, ('orb', K, 3.0, 90 + 360 * turns * k / n, BEHIND), 'lin')
    for k in range(int(turns) + 1):
        tt = T0 + (T1 - T0) * min(1, (k + 0.05) / turns); c.snd(tt, 'wrap%d' % (k % 3 + 1))
    hide_wrap(c)
    c.on_arm('wrap', T0 - 0.02, U, K)
    c.tr('wrap', 'scale', T0 - 0.02, (0, 0, 0), 'lin').tr('wrap', 'scale', T0, (WR, WR * 0.2, WR), 'lin').tr('wrap', 'scale', T1, (WR, WR, WR), 'lin')
    c.tr('roll', 'scale', T0, (1, 1, 1), 'lin').tr('roll', 'scale', T1, (0.7, 0.7, 0.7), 'lin')
    # 마무리: 끝을 눌러 붙임 (군용: 압박 고리에 걸어 당김)
    c.h('R', T1 + 0.12, ('orb', K, 2.6, 100, BEHIND)); c.tr('roll', 'scale', T1 + 0.12, (0.6, 0.6, 0.6), 'lin').tr('roll', 'scale', T1 + 0.16, (0, 0, 0), 'lin')
    c.snd(T1 + 0.1, 'hook' if army else 'tuck')
    c.cam.k(T1 + 0.1, (0.3, 0, 0)).k(U, (0, 0, 0))
    c.h('R', U, ('w', S(0.55, -0.6, 8.0))); c.h('L', U, L_ARM2)
    return c.bake()


# ---------------------------------------------------------------- 회전식 지혈대
def tourniquet_use():
    U = USE; c = new('use', U)
    TQ = FWD * 1.4 + UP * 2.2 + RIGHT * 1.8         # 팔 위에서 일할 때 주먹은 물건 뒤 · 위 (물건이 보이게)
    idle_at(c, 0, 'lin'); c.h('L', 0, L_OFF, 'lin'); hide_wrap(c)
    c.h('L', 0.35, L_ARM, 'out'); present(c, 0.0, 0.35, U); c.snd(0.05, 'grab')
    c.item_at(0.35, S(0.3, -0.05, 8.5), unit(UP + LEFT * 0.6), unit(BACK))
    c.h('R', 0.35, ('i', HOLD[3]))
    # 왼팔에 끼워 손목으로 밀어 올림 (물건 = 팔 위, 긴 축 = 팔 방향, 받침판이 바깥)
    c.item_on_arm(0.75, 0.6, arm_d(2.6), 1, 'out'); c.item_on_arm(1.0, K, arm_d(2.6), 1, 'out')
    c.h('R', 0.75, ('iw', (0, -1.0 * KS, 2.2 * KS), TQ)); c.h('R', 1.0, ('iw', (0, -0.6 * KS, 2.2 * KS), TQ))
    c.on_arm('wrap', 0.7, U, K)
    c.tr('wrap', 'scale', 0.7, (0, 0, 0), 'lin').tr('wrap', 'scale', 0.72, (WR * 1.15, WR, WR * 1.15), 'lin').tr('wrap', 'scale', 1.4, (WR, WR, WR))
    c.item_on_arm(U, K, arm_d(2.6), 1, 'out', 'lin')
    c.snd(0.7, 'slide')
    # 띠 당기기: 오른손이 빨간 탭을 잡고 당김
    TAB = loc('tab', (0, 0.6 * KS, -0.3 * KS))
    c.h('R', 1.12, ('iw', TAB, TQ)); c.follow('tab', 'R', 1.12, 1.48, -TQ)
    c.h('R', 1.32, ('iw', TAB + np.array([0, 1.6, -0.6]) * max(KS, 0.7), TQ), 'out'); c.h('R', 1.48, ('iw', TAB, TQ))
    c.snd(1.16, 'strap_pull'); c.cam.k(1.3, (0.6, 0.3, 0)).k(1.5, (0, 0, 0))
    # 막대 돌리기 (받침판 수직 축) 한 바퀴 반 → 걸쇠
    WL_END = gp('windlass', (0, 0.5 * KS, -2.0 * KS))
    c.tr('windlass', 'rotation', 1.55, (0, 0, 0), 'lin')
    c.h('R', 1.6, ('bp', 'windlass', WL_END, TQ))
    ang = [(1.95, 180), (2.35, 360), (2.7, 540)]
    for tt, a_ in ang:
        c.tr('windlass', 'rotation', tt, (0, a_, 0), 'smooth')
    for k in range(1, 22):
        tt = 1.6 + (2.7 - 1.6) * k / 21; c.h('R', tt, ('bp', 'windlass', WL_END, TQ), 'lin')
    c.snd(1.75, 'twist1'); c.snd(2.15, 'twist2'); c.snd(2.55, 'twist3')
    c.snd(2.78, 'clip'); c.cam.k(2.78, (0.5, -0.2, 0.3)).k(2.95, (0, 0, 0))
    c.h('R', 2.95, ('iw', np.array((0, 0.6, 2.6)) * KS, TQ)); c.h('R', 3.15, ('iw', np.array((0, 0.4, 2.3)) * KS, TQ * 0.8)); c.snd(3.1, 'pat')
    c.h('R', U, ('w', S(0.55, -0.6, 8.5))); c.h('L', U, L_ARM2)
    return c.bake()


# ---------------------------------------------------------------- 지혈 과립 주입기
def hemostatic_use():
    U = USE; c = new('use', U)
    idle_at(c, 0, 'lin'); c.h('L', 0, L_OFF, 'lin')
    up_ln = unit(UP + LEFT * 0.15); mid = S(0.12, -0.08, 9.5)
    LG = FWD * 1.5 + UP * 1.6 + LEFT * 1.0      # 왼손은 캡 뒤 · 위에서 집음
    c.item_at(0.3, mid, up_ln, unit(BACK + RIGHT * 0.2))
    CAP = loc('cap')
    STEEP = unit(DOWN + LEFT * 0.35 + BACK * 0.4)          # 캡 집을 때 왼팔은 거의 아래로 (화면을 가로막지 않게)
    for t0, t1, t2, t3 in ((0.12, 0.32, 0.8, 1.0), (2.3, 2.5, 2.9, 3.0)):
        c.larm(t0, None, 'lin'); c.larm(t1, STEEP); c.larm(t2, STEEP, 'lin'); c.larm(t3, None)
    c.h('L', 0.32, ('iw', CAP, LG)); c.follow('cap', 'L', 0.34, 0.85, -LG)
    c.h('L', 0.5, ('iw', CAP, LG)); c.h('L', 0.68, ('w', mid + LG + np.array([1.8, 3.0, 0.0])), 'out'); c.h('L', 0.85, L_OFF, 'in')
    c.tr('cap', 'scale', 0.82, (1, 1, 1), 'lin').tr('cap', 'scale', 0.86, (0, 0, 0), 'lin')
    c.snd(0.42, 'cap_off')
    # 아래(허벅지 · 배 상처)로 — 주둥이가 아래 · 앞
    down = S(-0.05, -0.42, 10.5)
    c.item_at(1.1, down, unit(DOWN * 0.6 + FWD + LEFT * 0.7), unit(UP + BACK * 0.3))
    c.h('L', 1.15, ('w', S(-0.45, -0.85, 10.0)))
    # 엄지로 밀대 1칸 밀기 (두 번에 나눠)
    TH = loc('plunger', (0, -2.45, 0)); RG = RIGHT * 0.9 + DOWN * 0.4 + FWD * 0.6
    c.h('R', 1.2, ('iw', TH, RG)); c.h('R', 1.55, ('iw', TH + np.array([0, 0.7, 0]), RG), 'out'); c.h('R', 1.72, ('iw', TH + np.array([0, 0.7, 0]), RG))
    c.h('R', 2.0, ('iw', TH + np.array([0, 1.36, 0]), RG), 'out')
    c.tr('plunger', 'position', 1.2, (0, 0, 0), 'lin').tr('plunger', 'position', 1.55, (0, 0, -0.7), 'out').tr('plunger', 'position', 1.72, (0, 0, -0.7), 'lin').tr('plunger', 'position', 2.0, (0, 0, -1.36), 'out')
    c.snd(1.22, 'push1'); c.snd(1.74, 'push2'); c.cam.k(1.5, (0.4, 0, 0)).k(2.0, (0.6, 0, 0)).k(2.3, (0, 0, 0))
    # 올리고 캡 다시 끼움
    c.item_at(2.35, mid, up_ln, unit(BACK + RIGHT * 0.2))
    c.h('R', 2.35, g_(HOLD[3]))
    c.tr('cap', 'scale', 2.42, (0, 0, 0), 'lin').tr('cap', 'scale', 2.46, (1, 1, 1), 'lin')
    c.follow('cap', 'L', 2.44, 2.82, -LG)
    c.h('L', 2.44, ('w', mid + LG + np.array([1.8, 3.2, 0.0]))); c.h('L', 2.82, ('iw', CAP, LG), 'out')
    c.tr('plunger', 'position', U, (0, 0, -1.36), 'lin')
    c.snd(2.78, 'cap_on'); c.h('L', U, L_OFF, 'in')
    c.item_at(U, mid, up_ln, unit(BACK + RIGHT * 0.2))
    return c.bake()


# ---------------------------------------------------------------- 고정 부목
def splint_use():
    U = USE; c = new('use', U)
    idle_at(c, 0, 'lin'); c.h('L', 0, L_OFF, 'lin')
    c.h('L', 0.55, L_ARM, 'out'); present(c, 0.0, 0.55, U); c.snd(0.05, 'grab')
    c.item_at(0.5, S(0.3, -0.2, 11.0 - 3.5 * (1 - KS)), unit(UP + LEFT * 0.7), unit(BACK + UP * 0.2))
    # 날개 벌림
    for side, sg in (('side_l', 1), ('side_r', -1)):
        c.tr(side, 'rotation', 0.35, (0, 0, 0), 'lin').tr(side, 'rotation', 0.75, (0, 0, 32 * sg)).tr(side, 'rotation', 1.45, (0, 0, 32 * sg), 'lin').tr(side, 'rotation', 1.8, (0, 0, -9 * sg)).tr(side, 'rotation', U, (0, 0, -9 * sg), 'lin')
    c.snd(0.5, 'unfold')
    for st in ('strap1_top', 'strap2_top'):
        c.tr(st, 'rotation', 0.0, (0, 0, 0), 'lin').tr(st, 'rotation', 0.5, (0, 0, 150))
    # 왼팔 아래에 댐 (홈이 팔 쪽)
    SP = (unit(DOWN * 0.55 + BACK * 0.85), 2.0 if KS == 1 else 2.05)
    c.item_on_arm(1.3, 4.2 * (0.6 + 0.4 * KS), SP, 1, 'in')
    c.h('R', 0.5, ('i', np.array((0, -2.5, -1.5)) * KS)); c.h('R', 1.3, ('i', np.array((0, -1.0, -2.2)) * KS))
    c.snd(1.3, 'place'); c.snd(1.75, 'fold')
    c.item_on_arm(U, 4.2 * (0.6 + 0.4 * KS), SP, 1, 'in', 'lin')
    # 찍찍이 띠 두 개 덮어 붙임 (오른손이 띠 끝을 잡고 넘김)
    for st, t0 in (('strap1_top', 2.0), ('strap2_top', 3.1)):
        END = gp(st, (0, 0.3 * KS, 0))
        c.h('R', t0, ('bp', st, END))
        c.tr(st, 'rotation', t0, (0, 0, 150), 'lin').tr(st, 'rotation', t0 + 0.6, (0, 0, 0), 'smooth')
        for k in range(1, 9): c.h('R', t0 + 0.6 * k / 8, ('bp', st, END), 'lin')
        c.h('R', t0 + 0.8, ('bp', st, gp(st, (0, -0.2 * KS, 0))))
        c.snd(t0 + 0.1, 'strap'); c.snd(t0 + 0.62, 'velcro'); c.cam.k(t0 + 0.62, (0.3, 0, 0)).k(t0 + 0.85, (0, 0, 0))
    c.h('R', 4.2, ('i', (0, 0, 1.0 * KS + 0.3))); c.h('R', 4.35, ('i', (0, 0, 0.6 * KS + 0.2))); c.h('R', 4.5, ('i', (0, 0, 1.0 * KS + 0.3))); c.snd(4.32, 'pat')
    c.h('R', U, ('w', S(0.6, -0.6, 9.0))); c.h('L', U, L_ARM2)
    return c.bake()


# ---------------------------------------------------------------- 알루미늄 부목
def alu_use():
    """알루미늄 부목: 왼손이 판 끝을 잡고 오른손이 두루마리를 굴려 15cm 펴기 → 양옆을 접어 U자 홈 → 왼팔 아래 대고 눌러 맞춤.
    펴진 판 = 뼈 flat (+ 날개 flat_l/flat_r, 평소 1/50) — 굴러가는 두루마리 뒤로 길이 방향으로 자라남."""
    from med_pack import FLAT_L
    U = USE; c = new('use', U)
    idle_at(c, 0, 'lin'); c.h('L', 0, L_OFF, 'lin')
    c.tr('flat', 'scale', 0, (0, 0, 0), 'lin')
    pos = S(-0.12, -0.2, 9.5); LN = unit(RIGHT + FWD * 0.25 + DOWN * 0.1); TOP = unit(UP + BACK * 0.55)
    c.item_at(0.35, pos, LN, TOP); c.snd(0.05, 'grab')
    START = gp('flat'); RC = gp('roll')
    c.h('L', 0.35, ('bp', 'flat', START, BEHIND + LEFT * 0.5))
    c.h('R', 0.35, ('bp', 'roll', RC, BEHIND + RIGHT * 0.4))
    T0, T1, RR = 0.45, 1.25, 2.94 * KS                                    # 펴기 시작 · 끝, 두루마리 바깥 반지름(cm)
    c.tr('flat', 'scale', T0 - 0.01, (0, 0, 0), 'lin')
    n = 16
    for j in range(n + 1):
        f = j / n; t = T0 + (T1 - T0) * f
        sr = 1 - 0.62 * f                                            # 두루마리는 풀리며 작아짐 (판 위에 닿은 채)
        c.tr('flat', 'scale', t, (50, 50, 50 * max(f, 0.02)), 'lin')
        c.tr('roll', 'position', t, (0, -(1 - sr) * RR * S_CM, -FLAT_L * KS * f * S_CM), 'lin')
        c.tr('roll', 'scale', t, (sr, sr, sr), 'lin')
        c.tr('roll', 'rotation', t, (-math.degrees(FLAT_L * KS * f / (RR * (1 - 0.31 * f))), 0, 0), 'lin')
        if 0 < j < n: c.h('R', t, ('bp', 'roll', RC, BEHIND + RIGHT * 0.4), 'lin')
    c.h('R', T1, ('bp', 'roll', RC, BEHIND + RIGHT * 0.4), 'lin')
    c.tr('roll', 'scale', T1 + 0.06, (0, 0, 0), 'lin')               # 마지막 끝까지 풀림
    c.snd(T0, 'unroll')
    # 양옆 접기: U자 홈 (두 손 엄지로 접는 선을 눌러 올림)
    c.tr('flat_l', 'rotation', 1.35, (0, 0, 0), 'lin').tr('flat_l', 'rotation', 1.7, (0, 0, -58))
    c.tr('flat_r', 'rotation', 1.35, (0, 0, 0), 'lin').tr('flat_r', 'rotation', 1.7, (0, 0, -58))
    c.item_at(1.7, S(-0.08, -0.16, 9.0), LN, unit(UP + BACK * 0.9), 'smooth')
    c.h('R', 1.45, ('bp', 'roll', RC, BEHIND + RIGHT * 0.4 + UP * 0.4)); c.h('R', 1.75, ('bp', 'roll', RC, BEHIND + RIGHT * 0.4))
    c.snd(1.35, 'bend')
    # 왼팔 아래로 옮겨 맞춤 (오른손이 판을 들고, 왼팔이 홈 위로 들어옴)
    c.h('L', 1.75, ('bp', 'flat', START, BEHIND + LEFT * 0.5)); c.h('L', 2.15, L_ARM, 'out'); present(c, 1.75, 2.15, U)
    AP = (unit(DOWN * 0.5 + BACK * 0.85), 2.1 if KS == 1 else 1.85)
    c.item_on_arm(2.2, ALU_K * (0.5 + 0.5 * KS), AP, 1, 'in'); c.item_on_arm(U, ALU_K * (0.5 + 0.5 * KS), AP, 1, 'in', 'lin')
    c.h('R', 2.2, ('bp', 'roll', RC, BEHIND + RIGHT * 0.4))
    PR = FWD * 1.0 + UP * 1.8 + RIGHT * 1.2
    c.h('R', 2.5, ('orb', 3.0, 2.6, 30, PR)); c.h('R', 2.75, ('orb', 4.6, 2.3, 30, PR)); c.h('R', 3.0, ('orb', 2.4, 2.3, 30, PR)); c.h('R', 3.25, ('orb', 4.0, 2.2, 30, PR))
    c.snd(2.5, 'press'); c.snd(3.0, 'press'); c.cam.k(2.5, (0.3, 0, 0)).k(2.8, (0, 0, 0))
    c.h('R', U, ('w', S(0.55, -0.6, 8.0))); c.h('L', U, L_ARM2)
    return c.bake()


S_CM = 1 / 2.2
ALU_K = 2.4


USEFN = {'aseptic_bandage': lambda: bandage_use(False), 'army_bandage': lambda: bandage_use(True), 'tourniquet': tourniquet_use,
         'hemostatic': hemostatic_use, 'splint': splint_use, 'alu_splint': alu_use}


def build():
    return {'static_idle': static_idle(), 'draw': draw(), 'use': USEFN[ID](), 'put_away': put_away()}


if __name__ == '__main__' and OUT:
    an = build()
    out = {'format_version': '1.8.0', 'animations': {k: a.export() for k, a in an.items()}}
    json.dump(out, open(OUT, 'w'), indent=1)
    print({k: v['animation_length'] for k, v in out['animations'].items()})

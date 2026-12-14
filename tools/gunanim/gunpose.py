"""잠식 3인칭 총기 자세 — 자세 값(파라미터) 방식 (요구 #252).

예전(make_anims.py): 동작마다 관절 회전을 미리 구워 두고 게임에서 관절별로 섞음 → 서로 다른 자세 사이를 섞으면
  손이 총에서 떨어지고 팔이 이상하게 꺾임(사용자: "모션이 섞여서 이상하게 표출").
지금: 자세 = 몸 각도 · 총 손잡이 위치 · 총 방향 · 왼손 위치(총 위 좌표) 같은 '값'. 게임(client.gun.GunPose)이 이 값들을 섞은 뒤
  매 프레임 팔을 해석적 IK 로 풀어서 섞는 중간에도 두 손이 늘 총에 붙어 있음.
이 파일 = 자세 값 정의 + 같은 IK(자바와 똑같은 식) + 미리보기용 관절 계산 + 내보내기(assets/encroach/gunpose/<스타일>.json).

좌표: 모델 px (y 아래 +, 앞 −z, 캐릭터 오른쪽 −x). 관절 = client.HumanRig.
각도: Torso · Chest · Head (x 숙임+, y 오른어깨 뒤로+, z 기울임) 도. 총 방향 gun = (yaw, pitch, roll) 도: yaw + = 총구가 캐릭터 오른쪽, pitch + = 총구 위.
왼손 left = ('gun', 총구 쪽, 총 위 쪽, 캐릭터 왼쪽) 손잡이 기준 px  또는 ('free', x, y, z) 모델 px.
"""
import json, os, numpy as np

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/encroach/gunpose')
NAMES = ["Root", "Thigh_R", "Leg_R", "Knee_R", "Thigh_L", "Leg_L", "Knee_L", "Torso", "Chest", "Head", "Shoulder_R", "Arm_R", "Hand_R", "Tool_R",
         "Elbow_R", "Shoulder_L", "Arm_L", "Hand_L", "Tool_L", "Elbow_L"]
J = {n: i for i, n in enumerate(NAMES)}
PARENT = [-1, 0, 1, 1, 0, 4, 4, 0, 7, 8, 8, 10, 11, 12, 11, 8, 15, 16, 17, 16]
REST = np.array([[0, 12, 0], [-1.9, 12, 0], [-1.9, 18, 0], [-1.9, 18, 0], [1.9, 12, 0], [1.9, 18, 0], [1.9, 18, 0],
                 [0, 11, 0], [0, 6, 0], [0, 0, 0], [0, 0, 0], [-6, 2, 0], [-6, 6, 0], [-6, 10, 0], [-6, 6, 0],
                 [0, 0, 0], [6, 2, 0], [6, 6, 0], [6, 10, 0], [6, 6, 0]], float)

def rx(a): c, s = np.cos(a), np.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a): c, s = np.cos(a), np.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a): c, s = np.cos(a), np.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def R3(x, y, z): x, y, z = np.radians([x, y, z]); return rz(z) @ ry(y) @ rx(x)

def fk(L, root, rest=REST):
    wR, wP = [None] * 20, [None] * 20
    for j in range(20):
        p = PARENT[j]
        if p < 0: wR[j] = L[j]; wP[j] = np.array(root, float); continue
        wR[j] = wR[p] @ L[j]; wP[j] = wP[p] + wR[p] @ (rest[j] - rest[p])
    return wR, wP

def gun_frame(yaw, pitch, roll):
    R = ry(np.radians(yaw)) @ rx(np.radians(-pitch)) @ rz(np.radians(roll))
    fwd = R @ np.array([0, 0, -1.0]); up = R @ np.array([0, -1.0, 0]); right = np.cross(up, fwd)
    return right, up, fwd

# ---------------------------------------------------------------- 자세 값 (자바 GunPose 와 같은 배열 순서)
# 0-2 Torso · 3-5 Chest · 6-8 Head · 9-11 grip · 12-14 gun · 15 왼손 방식(0 총 위, 1 자유) · 16-18 left ·
# 19-21 Thigh_R · 22-24 Thigh_L · 25 Leg_R · 26 Leg_L · 27-29 root_off · 30-32 팔꿈치 방향 오른 · 33-35 왼
NP = 36
POLE_R = (-0.6, 1.0, 0.3); POLE_L = (0.6, 1.0, 0.3)

# ---- 견착 (요구 #252): 3인칭 총 크기 · 개머리 위치
# TaCZ 3인칭 총은 0.6 배라 마크 몸(팔 길이)에 비해 1.4 배쯤 큼 → 잠식 동작 중엔 GUN_K 만큼 더 줄여 실제 비율(소총 ≈ 16px ≈ 85cm)로.
# 그래야 개머리판이 어깨 주머니에 붙은 채 손이 손잡이 · 덮개에 닿음. (자바: PlayerJointConfig.GUN_SCALE)
GUN_K = 0.66
# 대표 총(TaCZ 기본 총, 0.6 배 기준 px): 손잡이 → 개머리 끝 뒤 거리, 개머리 판 가운데 높이(총 위 +)
STOCK = {'rifle': (10.22, -1.58), 'smg': (3.51, 1.77), 'mg': (10.17, 0.6), 'sniper': (10.09, -0.4), 'dmr': (8.77, -0.17), 'special': (10.79, -0.29)}
POCKET = np.array([-4.0, 0.6, -2.4])       # 오른 어깨 앞 오목한 곳 (쉼 자세 모델 px) — 손잡이는 이 점(가슴을 따라 움직임) 기준으로 저장
UNDERARM = np.array([-4.4, 5.4, 1.2])      # 기관총 겨드랑이 끼우기: 개머리 끝이 오른 겨드랑이 뒤 갈비 옆

def chest_point(p, pt):
    """p 의 허리 · 가슴 각도에서 쉼 자세 점 pt 의 세계 위치 (루트는 쉼)"""
    L = [np.eye(3) for _ in range(20)]
    L[J['Torso']] = R3(*p.get('Torso', (0, 0, 0))); L[J['Chest']] = R3(*p.get('Chest', (0, 0, 0)))
    wR, wP = fk(L, REST[0])
    return wP[J['Chest']] + wR[J['Chest']] @ (pt - REST[J['Chest']])

# 게임에서 총(thirdperson_hand 점)은 손잡이 관절(Tool)보다 총구 쪽 2px · 위 2px 에 놓임 (바닐라 ItemInHandLayer 의 손 위치 이동 ×GUN_K)
HAND_OFF = (2.0, 2.0)

def shoulder(p, s, anchor=None):
    """개머리 끝을 어깨 주머니(또는 겨드랑이)에 붙이는 손잡이 관절 위치"""
    back, mid = STOCK[s]; back *= GUN_K; mid *= GUN_K
    _, u, f = gun_frame(*p['gun'])
    pivot = chest_point(p, POCKET if anchor is None else anchor) + f * back - u * mid
    q = dict(p); q['grip'] = tuple(pivot - GUN_K * (f * HAND_OFF[0] + u * HAND_OFF[1])); return q

def vec(p):
    """자세 dict → 값 배열. grip 은 어깨 주머니 기준으로, 왼손 총 위 좌표는 GUN_K 배로 바꿔 저장"""
    v = np.zeros(NP)
    v[0:3] = p.get('Torso', (0, 0, 0)); v[3:6] = p.get('Chest', (0, 0, 0)); v[6:9] = p.get('Head', (0, 0, 0))
    v[9:12] = np.array(p['grip'], float) - chest_point(p, POCKET); v[12:15] = p['gun']
    l = p['left']; v[15] = 0 if l[0] == 'gun' else 1; v[16:19] = np.array(l[1:], float) * (GUN_K if l[0] == 'gun' else 1)
    v[19:22] = p.get('Thigh_R', (0, 0, 0)); v[22:25] = p.get('Thigh_L', (0, 0, 0))
    v[25] = p.get('Leg_R', 0); v[26] = p.get('Leg_L', 0); v[27:30] = p.get('root_off', (0, 0, 0))
    v[30:33] = p.get('pole_r', POLE_R); v[33:36] = p.get('pole_l', POLE_L)
    return v

def to_free(v):
    """왼손 '총 위' 좌표 → 모델 좌표"""
    if v[15] > 0.5: return v
    r, u, f = gun_frame(*v[12:15]); g = v[9:12] + chest_point(dict(Torso=v[0:3], Chest=v[3:6]), POCKET)
    w = v.copy(); w[15] = 1; w[16:19] = g + f * v[16] + u * v[17] + r * v[18]; return w

def lerp(a, b, t):
    """두 자세 값 섞기 (t 0~1 그대로, 부드럽게 하는 건 부르는 쪽). 왼손 방식이 다르면 둘 다 모델 좌표로."""
    if a[15] != b[15]: a, b = to_free(a), to_free(b)
    return a + (b - a) * t

def smooth(t): t = min(1.0, max(0.0, t)); return t * t * (3 - 2 * t)

def sample(keys, t, loop_len=None):
    """keys: [(틱, 값 배열)] — 구간마다 smoothstep"""
    if loop_len: t = t % loop_len
    if t <= keys[0][0]: return keys[0][1]
    for (ta, a), (tb, b) in zip(keys, keys[1:]):
        if ta <= t <= tb: return lerp(a, b, smooth(0 if tb == ta else (t - ta) / (tb - ta)))
    return keys[-1][1]

# ---------------------------------------------------------------- 해석적 팔 IK (자바 GunPose.solveArm 과 같은 식)
ARM_A = 4.0; ARM_B = 4.0

def solve_arm(wR, wP, side, target, pole_local, rest=REST):
    """어깨(Shoulder) 부모 = 가슴(Chest). 돌려줌: Shoulder · Arm · Hand 국소 회전, 손끝(Tool) 세계 위치."""
    c = J['Chest']; sh = J['Shoulder_' + side]; arm = J['Arm_' + side]; hand = J['Hand_' + side]; tool = J['Tool_' + side]
    Rc = wR[c]; Ps = wP[c] + Rc @ (rest[sh] - rest[c])
    off = rest[arm] - rest[sh]
    a = np.linalg.norm(rest[hand] - rest[arm]); b = np.linalg.norm(rest[tool] - rest[hand]); reach = a + b
    sign = -1 if side == 'R' else 1
    best = None
    for k in range(11):                                    # 어깨 앞으로 내밀기: 0, 3, … 30° (오른 −, 왼 +)
        s = sign * 3.0 * k
        A = Ps + Rc @ ry(np.radians(s)) @ off
        d = np.linalg.norm(target - A)
        if d <= reach - 0.15: best = (s, A); break
        if best is None or d < best[2]: best = (s, A, d)
    s, A = best[0], best[1]
    Rs = Rc @ ry(np.radians(s))
    D = target - A; d = np.linalg.norm(D)
    dirv = D / d if d > 1e-6 else Rs @ np.array([0, 1.0, 0])
    d = min(max(d, abs(a - b) + 0.3), reach - 1e-3)
    x = (a * a - b * b + d * d) / (2 * d); r = np.sqrt(max(0.0, a * a - x * x))
    P = Rc @ np.array(pole_local, float); P = P - dirv * (P @ dirv)
    if np.linalg.norm(P) < 1e-6: P = Rc @ np.array([0, 0, 1.0]); P = P - dirv * (P @ dirv)
    P /= np.linalg.norm(P)
    E = A + dirv * x + P * r
    T = A + dirv * d
    u = (E - A) / a; f = (T - E) / b
    cos = float(np.clip(u @ f, -1, 1))
    w = f - u * cos; nw = np.linalg.norm(w)
    w = w / nw if nw > 1e-6 else -(Rc @ np.array([0, 0, 1.0]))
    zc = -w; xc = np.cross(u, zc)
    Rarm = np.stack([xc, u, zc], 1)
    theta = -np.arccos(cos)
    return ry(np.radians(s)), Rs.T @ Rarm, rx(theta)

def build(v, rest=REST, base_root=None):
    """자세 값 → 관절 국소 회전 20개 + 루트 (다리 값도 씀)"""
    L = [np.eye(3) for _ in range(20)]
    L[J['Torso']] = R3(*v[0:3]); L[J['Chest']] = R3(*v[3:6]); L[J['Head']] = R3(*v[6:9])
    L[J['Thigh_R']] = R3(*v[19:22]); L[J['Thigh_L']] = R3(*v[22:25]); L[J['Leg_R']] = rx(np.radians(v[25])); L[J['Leg_L']] = rx(np.radians(v[26]))
    root = (rest[0] if base_root is None else base_root) + v[27:30]
    shift = root - rest[0]                                      # 손잡이 · 왼손 목표는 루트를 따라감
    wR, wP = fk(L, root, rest)
    pocket = wP[J['Chest']] + wR[J['Chest']] @ (POCKET - rest[J['Chest']])
    r, u, f = gun_frame(*v[12:15]); grip = v[9:12] + pocket
    left = (grip + f * v[16] + u * v[17] + r * v[18]) if v[15] < 0.5 else v[16:19] + shift
    for side, tgt, pole in (('R', grip, v[30:33]), ('L', left, v[33:36])):
        Ls, La, Lh = solve_arm(wR, wP, side, tgt, pole, rest)
        L[J['Shoulder_' + side]] = Ls; L[J['Arm_' + side]] = La; L[J['Hand_' + side]] = Lh
    wR, wP = fk(L, root, rest)
    Rt = np.stack([np.cross(u, f), f, -u], 1)
    L[J['Tool_R']] = wR[J['Hand_R']].T @ Rt
    err = max(np.linalg.norm(wP[J['Tool_R']] - grip), np.linalg.norm(wP[J['Tool_L']] - left))
    return L, root, err

def add(p, **d):
    q = dict(p)
    for k, val in d.items():
        if k in q and isinstance(q[k], (tuple, list)) and not isinstance(val, str) and k != 'left':
            q[k] = tuple(np.array(q[k], float) + np.array(val, float))
        else: q[k] = val
    return q

# ================================================================ 종류별 자세 (실제 교범 · 교육 자료 참고)
# 공통 이름: low 평소(걷기 · 서있기) · ready 사격 준비(조준 안 하고 쏠 때 = 허리/어깨 사격) · aim 조준 · port 달리기 · crouch 웅크림 보정(더하기)
# 다리: stand 서있기(제자리) · kneel 웅크려 멈춤(한쪽 무릎)
LEGS = {
    'iso':    dict(Thigh_R=(-3, 0, 4), Thigh_L=(-3, 0, -4), Leg_R=10, Leg_L=10, root_off=(0, 0.4, 0)),              # 권총 이등변: 발 어깨너비 · 무릎 살짝 · 앞으로
    'bladed': dict(Thigh_R=(5, -6, 4), Thigh_L=(-12, 8, -4), Leg_R=8, Leg_L=14, root_off=(0, 0.3, 0)),             # 소총: 왼발 반 걸음 앞
    'cqb':    dict(Thigh_R=(-2, -4, 4), Thigh_L=(-16, 6, -4), Leg_R=18, Leg_L=22, root_off=(0, 0.8, 0)),           # 기관단총: 무릎 더 굽혀 낮게
    'braced': dict(Thigh_R=(10, -10, 9), Thigh_L=(-14, 12, -8), Leg_R=12, Leg_L=18, root_off=(0, 0.6, 0)),         # 기관총: 넓게 · 앞발 굽혀 버팀
    'long':   dict(Thigh_R=(6, -12, 6), Thigh_L=(-10, 14, -6), Leg_R=6, Leg_L=10, root_off=(0, 0.2, 0)),           # 저격 · 지정사수: 넓고 안정
}
KNEEL = dict(Thigh_R=(32, -6, 5), Leg_R=96, Thigh_L=(-68, 8, -5), Leg_L=78, root_off=(0, 4.4, 0))                # 한쪽(오른) 무릎 꿇기 · 왼 허벅지 땅과 나란히

AIM_POLE_R = (-1.0, 0.55, 0.25)          # 조준할 때 오른 팔꿈치는 바깥 · 아래 45° 쯤 (총을 어깨 주머니에 당김)
def rifle_like(tw, ch, grip, lf, lean=0, cheek=8, look=6, pole=AIM_POLE_R):
    """어깨 사격 공통: tw 허리 비틀기, ch 가슴 비틀기, grip 손잡이, lf 왼손 총 위 앞 거리"""
    return dict(Torso=(lean, tw, 0), Chest=(-lean * 0.3, ch, 0), Head=(look, -(tw + ch), cheek), grip=grip, gun=(0, 0, 0), left=('gun', lf, -1.0, 0),
                pole_r=pole)

S = {}
# ---- 권총 (#280: 손이 얼굴보다 높아 보여 내림 — 조준 2.8px(손이 턱 아래 · 머리를 숙여 가늠자를 봄), 준비 · 평소 · 달리기 1px): 이등변 자세(두 팔 앞으로, 몸 정면, 살짝 앞으로) · 준비 = 가슴 앞 압축 자세(팔꿈치 몸에 붙임) · 평소 = 낮춘 준비(총구 아래 45°)
S['pistol'] = dict(
    aim=dict(Torso=(7, 0, 0), Chest=(-2, 0, 0), Head=(10, 0, 0), grip=(-1.6, 1.4, -7.6), gun=(0, 0, 0), left=('gun', 0.3, -0.3, 1.3),
             pole_r=(-1.0, 0.6, 0.2), pole_l=(1.0, 0.6, 0.2)),
    ready=dict(Torso=(4, 0, 0), Chest=(0, 0, 0), Head=(0, 0, 0), grip=(-0.8, 5.6, -4.6), gun=(0, 0, 0), left=('gun', 0.2, -0.3, 1.3),
               pole_r=(-0.4, 1.0, 0.5), pole_l=(0.4, 1.0, 0.5)),
    low=dict(Torso=(2, 0, 0), Chest=(0, 0, 0), Head=(4, 0, 0), grip=(-0.8, 7.6, -3.8), gun=(0, -45, 0), left=('gun', 0.2, -0.3, 1.3),
             pole_r=(-0.4, 1.0, 0.5), pole_l=(0.4, 1.0, 0.5)),
    port=dict(Torso=(10, 0, 0), Chest=(2, 0, 0), Head=(-10, 0, 0), grip=(-1.2, 6.6, -3.4), gun=(0, -25, 0), left=('free', 4.6, 9.4, -1.6)),
    crouch=dict(Torso=(12, 0, 0), Head=(-10, 0, 0)), legs='iso')
# ---- 돌격소총: 어깨에 개머리 · 볼 붙여 조준 / 준비 = 개머리 어깨, 총구 표적 높이(시선 아래) / 평소 = 로우레디(총구 아래 30°) / 달리기 = 변형 받들어총(가슴 앞 비스듬히)
S['rifle'] = dict(
    aim=rifle_like(20, 14, (-3.0, 3.0, -3.4), 5.6, cheek=10, look=15),
    ready=dict(rifle_like(20, 12, (-3.0, 4.2, -3.6), 5.6, cheek=0, look=0)),
    low=dict(rifle_like(18, 10, (-2.6, 4.4, -3.0), 5.0, cheek=0, look=4), gun=(-6, -30, 0)),
    port=dict(Torso=(8, 10, 0), Chest=(2, 6, 0), Head=(-6, -16, 0), grip=(-2.4, 7.0, -3.2), gun=(-50, 38, -25), left=('gun', 4.6, -1.0, 0)),
    crouch=dict(Torso=(12, 0, 0), Head=(-10, 0, 0)), legs='bladed')
# ---- 기관단총(MP5 식 근접전): 몸 정면 · 앞으로 숙여 공격적 · 총을 몸 가까이 / 평소 = 가슴 앞 압축 로우레디 / 달리기 = 총구 위로 세워 가슴 앞
S['smg'] = dict(
    aim=rifle_like(10, 8, (-2.4, 2.6, -2.8), 4.2, lean=10, cheek=8, look=14),
    ready=rifle_like(10, 6, (-2.4, 3.8, -3.0), 4.2, lean=8, cheek=0, look=2),
    low=dict(rifle_like(10, 6, (-2.0, 5.2, -3.4), 3.8, lean=5, cheek=0, look=4, pole=POLE_R), gun=(-4, -20, 0)),
    port=dict(Torso=(10, 4, 0), Chest=(2, 2, 0), Head=(-10, -6, 0), grip=(-2.4, 6.0, -3.4), gun=(-18, 62, -8), left=('gun', 3.2, -1.0, 0)),
    crouch=dict(Torso=(12, 0, 0), Head=(-10, 0, 0)), legs='cqb')
# ---- 기관총(M249): 조준 = 어깨 사격 · 크게 기대 버팀 / 준비 = 겨드랑이 끼워 허리 높이 사격(돌격 사격) / 평소 · 달리기 = 허리 높이로 들고 총구 아래
S['mg'] = dict(
    aim=rifle_like(22, 10, (-3.2, 3.4, -3.2), 6.4, lean=12, cheek=8, look=12),
    ready=dict(Torso=(12, 16, 0), Chest=(2, 6, 0), Head=(-12, -22, 0), grip=(-3.6, 7.6, -3.2), gun=(-4, 2, 0), left=('gun', 5.6, -0.4, 0),
               pole_r=(-0.3, 1.0, 0.6), pole_l=(0.5, 1.0, 0.2)),
    low=dict(Torso=(8, 14, 0), Chest=(2, 6, 0), Head=(-8, -20, 0), grip=(-2.2, 8.0, -2.8), gun=(-14, -18, 0), left=('gun', 5.0, -0.4, 0),
             pole_r=(-0.3, 1.0, 0.6), pole_l=(0.5, 1.0, 0.2)),
    port=dict(Torso=(14, 8, 0), Chest=(4, 4, 0), Head=(-16, -12, 0), grip=(-1.8, 8.2, -2.6), gun=(-18, -24, 0), left=('gun', 4.6, -0.4, 0),
              pole_r=(-0.3, 1.0, 0.6), pole_l=(0.5, 1.0, 0.2)),
    crouch=dict(Torso=(10, 0, 0), Head=(-8, 0, 0)), legs='braced')
# ---- 저격소총(볼트식): 조준 = 크게 비스듬히 · 머리를 개머리에 눌러 붙임 / 평소 = 전술 휴대(개머리 허리, 총구 위 앞) / 달리기 = 총을 세워 가슴 앞
S['sniper'] = dict(
    aim=rifle_like(24, 14, (-3.0, 2.6, -3.0), 6.6, lean=2, cheek=14, look=17),
    ready=rifle_like(24, 12, (-3.0, 3.8, -3.2), 6.4, cheek=4, look=2),
    low=dict(Torso=(0, 12, 0), Chest=(0, 6, 0), Head=(2, -18, 0), grip=(-2.6, 7.6, -3.4), gun=(-18, 55, 0), left=('gun', 4.6, -1.0, 0)),
    port=dict(Torso=(10, 6, 0), Chest=(2, 4, 0), Head=(-10, -10, 0), grip=(-2.6, 6.8, -3.4), gun=(-14, 68, -10), left=('gun', 4.0, -1.0, 0)),
    crouch=dict(Torso=(12, 0, 0), Head=(-10, 0, 0)), legs='long')
# ---- 지정사수소총: 조준 = 앞으로 기대 비스듬히 · 볼 붙임 / 평소 = 깊은 로우레디(총구 아래 40°) / 달리기 = 받들어총
S['dmr'] = dict(
    aim=rifle_like(22, 12, (-3.0, 2.8, -3.2), 6.0, lean=6, cheek=12, look=15),
    ready=rifle_like(22, 10, (-3.0, 4.0, -3.4), 6.0, lean=4, cheek=0, look=0),
    low=dict(rifle_like(18, 8, (-1.4, 5.0, -2.6), 4.4, cheek=0, look=6, pole=POLE_R), gun=(-8, -40, 0)),
    port=dict(Torso=(8, 10, 0), Chest=(2, 6, 0), Head=(-6, -16, 0), grip=(-2.4, 7.2, -3.2), gun=(-52, 40, -25), left=('gun', 4.8, -1.0, 0)),
    crouch=dict(Torso=(12, 0, 0), Head=(-10, 0, 0)), legs='long')
# ---- 산탄총(펌프식): 조준 = 몸 정면 · 크게 앞으로 기대 밀고 당기기 / 평소 = 하이레디(개머리 허리, 총구 위 35°) / 달리기 = 받들어총
S['special'] = dict(
    aim=rifle_like(12, 8, (-2.8, 3.0, -3.4), 5.0, lean=12, cheek=8, look=14),
    ready=rifle_like(12, 6, (-2.8, 4.2, -3.6), 5.0, lean=10, cheek=0, look=0),
    low=dict(Torso=(4, 12, 0), Chest=(0, 6, 0), Head=(0, -18, 0), grip=(-2.6, 6.6, -3.8), gun=(-6, 35, 0), left=('gun', 4.4, -1.0, 0)),
    port=dict(Torso=(8, 10, 0), Chest=(2, 6, 0), Head=(-6, -16, 0), grip=(-2.4, 7.0, -3.2), gun=(-50, 40, -25), left=('gun', 4.4, -1.0, 0)),
    crouch=dict(Torso=(12, 0, 0), Head=(-10, 0, 0)), legs='bladed')
# ---- 발사기(RPG-7): 늘 오른 어깨 위 · 왼손은 앞 손잡이 아래를 받치고 팔꿈치를 몸에 / 평소 · 달리기 = 어깨에 얹고 앞을 들어 올림
S['launcher'] = dict(
    aim=dict(Torso=(2, 18, 0), Chest=(-2, 10, 0), Head=(6, -26, 14), grip=(-4.6, 0.8, -3.6), gun=(0, 0, 0), left=('gun', 3.4, -1.4, 0),
             pole_r=(-1.0, 0.6, 0.2), pole_l=(0.2, 1.0, 0.1)),
    ready=dict(Torso=(2, 16, 0), Chest=(-2, 8, 0), Head=(2, -24, 6), grip=(-4.0, 1.2, -3.4), gun=(0, 4, 0), left=('gun', 3.4, -1.4, 0),
               pole_r=(-1.0, 0.6, 0.2), pole_l=(0.2, 1.0, 0.1)),
    low=dict(Torso=(0, 12, 0), Chest=(0, 6, 0), Head=(0, -18, 6), grip=(-4.4, 1.6, -3.0), gun=(-8, 22, 0), left=('gun', 3.0, -1.4, 0),
             pole_r=(-1.0, 0.6, 0.2), pole_l=(0.2, 1.0, 0.1)),
    port=dict(Torso=(10, 6, 0), Chest=(2, 4, 0), Head=(-10, -10, 4), grip=(-3.8, 1.8, -2.8), gun=(-10, 32, 0), left=('gun', 2.6, -1.4, 0),
              pole_r=(-1.0, 0.6, 0.2), pole_l=(0.2, 1.0, 0.1)),
    crouch=dict(Torso=(10, 0, 0), Head=(-8, 0, 0)), legs='long')

# ---- 재블린 (요구 #277): 두 손이 조준 장치(CLU) 양옆 세로 손잡이를 잡고, CLU 접안경을 오른눈 앞에 · 발사관은 오른 어깨 위
#   (실제 사진: 팔꿈치를 아래로 내리고 주먹이 얼굴 양옆 아래). 모델 thirdperson_hand 점 = 오른 손잡이 (javelin_geo.json, jav_sbw.py)
JAV = dict(disp=0.8, grip_r=(-10.6, 1.5, -3.0), grip_l=(11.7, 1.5, -3.0), eye=(2.95, 10.0, 2.2))    # 총 px (TaCZ 모델 좌표)
def jav_left():
    d = np.subtract(JAV['grip_l'], JAV['grip_r']) * JAV['disp']
    return ('gun', -d[2], d[1], d[0])
def jav_grip(p, eye_local, gun):
    """접안경(뒤 렌즈)을 머리 기준 점 eye_local 에 두는 손잡이 관절 위치 (p 의 Torso · Chest · Head 적용)"""
    L = [np.eye(3) for _ in range(20)]
    L[J['Torso']] = R3(*p.get('Torso', (0, 0, 0))); L[J['Chest']] = R3(*p.get('Chest', (0, 0, 0))); L[J['Head']] = R3(*p.get('Head', (0, 0, 0)))
    wR, wP = fk(L, REST[0])
    E = wP[J['Head']] + wR[J['Head']] @ np.array(eye_local, float)
    r, u, f = gun_frame(*gun); d = np.subtract(JAV['eye'], JAV['grip_r']) * JAV['disp'] * GUN_K
    return tuple(E - (r * d[0] + u * d[1] - f * d[2]))
def jav_state(eye_local, gun=(0, 0, 0), **body):
    p = dict(Torso=(0, 0, 0), Chest=(0, 0, 0), Head=(0, 0, 0), gun=gun, left=jav_left(), pole_r=(-0.45, 1.0, 0.15), pole_l=(0.45, 1.0, 0.15))
    p.update(body); p['grip'] = jav_grip(p, eye_local, gun); return p
S['javelin'] = dict(
    aim=jav_state((-2.4, -4.0, -4.9), gun=(0, -5, 0), Torso=(4, 0, 0), Chest=(2, 0, 0), Head=(0, 0, 0)),
    ready=jav_state((-2.4, -2.8, -5.6), gun=(0, -5, 0), Torso=(3, 0, 0), Chest=(1, 0, 0), Head=(-4, 0, 0)),
    low=jav_state((-2.4, -1.2, -5.6), gun=(0, -8, 0), Torso=(2, 0, 0), Head=(4, 0, 0)),
    port=jav_state((-2.4, -1.0, -5.4), gun=(0, 14, 0), Torso=(8, 0, 0), Chest=(2, 0, 0), Head=(-8, 0, 0)),
    crouch=dict(Torso=(10, 0, 0), Head=(-8, 0, 0)), legs='long')

# ---- 견착: 개머리를 어깨(기관총 허리 사격은 겨드랑이)에 붙이도록 손잡이 위치를 계산해 덮어씀
SHOULDERED = {'rifle': {'aim': None, 'ready': None, 'low': None}, 'smg': {'aim': None, 'ready': None},
              'mg': {'aim': None, 'ready': UNDERARM, 'low': UNDERARM, 'port': UNDERARM},
              'sniper': {'aim': None, 'ready': None}, 'dmr': {'aim': None, 'ready': None, 'low': None}, 'special': {'aim': None, 'ready': None}}
POCKET[0] = -3.4                            # 주머니는 어깨 관절보다 안쪽(가슴 쪽)
def fit(p, s, anc):
    """견착 뒤 왼손이 덮개에 닿을 만큼만 몸을 더 비스듬히(허리 6 : 가슴 4) — 머리는 그만큼 반대로 돌려 정면"""
    for extra in range(0, 31, 2):
        q = add(p, Torso=(0, extra * 0.6, 0), Chest=(0, extra * 0.4, 0), Head=(0, -extra, 0))
        q = shoulder(q, s, anc)
        if build(vec(q))[2] < 0.2: return q
    return q
for _s, _d in SHOULDERED.items():
    for _k, _anc in _d.items(): S[_s][_k] = fit(S[_s][_k], _s, _anc)

# ================================================================ 사건 (발사 반동 · 노리쇠 · 재장전 · 근접 · 꺼내기)
# 발사 = 더하기(지금 자세에 반동만 더함) — [(틱, 더할 값 dict)] / 나머지 = 절대 자세 열쇠 [(틱, 자세 dict)] (사건 무게로 지금 자세와 섞음)
# 반동: (총구 들림°, 뒤로 px, 가슴 젖힘°, 길이 틱)
RECOIL = {'pistol': (12, 0.7, 2, 5), 'rifle': (4, 0.6, 1.5, 4), 'smg': (2.5, 0.4, 1, 3), 'mg': (2.5, 0.6, 2, 3), 'sniper': (14, 1.6, 5, 9),
          'dmr': (8, 1.0, 3, 6), 'special': (12, 1.6, 5, 6), 'launcher': (6, 2.4, 6, 10), 'javelin': (5, 1.6, 5, 10)}
POUCH = ('free', 3.0, 8.6, -2.8)          # 왼쪽 허리 앞 탄창 주머니
CHEST_POUCH = ('free', 1.6, 4.6, -4.6)    # 가슴 탄창 주머니

def shoot_keys(s):
    kick, back, ch, L = RECOIL[s]
    k = [(0, {}), (1, dict(gun=(0, kick, 0), grip=(0, -kick * 0.03, back), Chest=(-ch, 0, 0), Head=(ch * 0.4, 0, 0))),
         (max(2, L // 2), dict(gun=(0, kick * 0.25, 0), grip=(0, 0, back * 0.2))), (L, {})]
    if s == 'mg': k.insert(2, (2, dict(gun=(1.0, kick * 0.6, 0), grip=(0.2, 0, back * 0.6), Chest=(-ch * 0.6, 0, 0))))
    if s in ('launcher', 'javelin'): k[1] = (1, dict(gun=(0, kick, 0), grip=(0, -0.4, back), Torso=(-6, 0, 0), Chest=(-ch, 0, 0), Head=(3, 0, 0)))
    return k

def bolt_keys(s, R):
    """노리쇠 · 펌프 (TaCZ 볼팅 중) — 저격: 개머리는 어깨에 둔 채 총을 오른쪽으로 살짝 기울이고 오른손이 노리쇠를 당겼다 밂"""
    if s == 'special':
        return [(0, R), (3, add(R, left=('gun', R['left'][1] - 2.6, R['left'][2], R['left'][3]))), (6, R)], 6
    if s == 'javelin':   # 앞 덮개 벗기기 (TaCZ 볼팅 1.1초): 발사기를 조금 내리고 왼손이 CLU 왼쪽을 따라 앞으로 뻗어 덮개를 잡아 당겨 뺌 → 손잡이로 (마크 팔 길이로는 관 앞끝까지 안 닿음)
        W = add(R, grip=(0, 1.6, 1.2), gun=(0, -6, 0), Head=(8, 0, 0))
        return [(0, R), (5, add(W, left=('gun', 2.5, 2.5, 16.0))), (9, add(W, left=('gun', 4.0, 3.0, 15.0))), (13, add(W, left=('gun', 5.5, 3.2, 15.2))),
                (16, add(W, left=('free', 6.0, 1.0, -9.0))), (19, add(W, left=jav_left())), (22, R)], 22
    up = add(R, gun=(0, 0, 14), grip=(0.4, -0.8, 0.4))
    return [(0, R), (3, up), (6, add(up, grip=(0.3, -0.2, 2.2))), (9, add(up, grip=(0.2, -0.4, 0.2))), (12, R)], 12

def reload_keys(s, R):
    """재장전 = 몸 가까이 작업 공간으로 총을 당기고 탄창 쪽으로 기울임 → 빼기 → 주머니 → 끼우기 → 장전"""
    W = add(R, grip=(0.6, -0.6, 1.6), gun=(0, 6, 22), Head=(12, 8, 0))
    lv = R['left']
    def L_(a, b, c=0.4): return ('gun', a, b, c)
    if s == 'pistol':
        W = add(R, grip=(0.4, -1.4, 3.0), gun=(0, 18, 14), Head=(10, 0, 0))
        k = [(0, R), (5, add(W, left=L_(0.0, -2.6, 1.0))), (10, add(W, left=POUCH)), (16, add(W, left=POUCH)),
             (21, add(W, left=L_(0.0, -2.6, 1.0))), (25, add(W, left=L_(-1.2, 1.4, 0.6))), (28, add(W, left=L_(0.8, 1.4, 0.4))), (33, R)]
    elif s == 'smg':   # HK 식: 장전손잡이 뒤로 걸기 → 탄창 → 손잡이 내려치기
        k = [(0, R), (5, add(W, left=L_(4.2, 0.9, 0.8))), (9, add(W, left=L_(2.6, 0.9, 0.8))), (13, add(W, left=L_(1.6, -2.6, 0.4))),
             (18, add(W, left=CHEST_POUCH)), (24, add(W, left=CHEST_POUCH)), (29, add(W, left=L_(1.6, -2.6, 0.4))),
             (33, add(W, left=L_(2.6, 1.8, 0.8))), (35, add(W, left=L_(2.6, 0.6, 0.8))), (40, R)]
    elif s == 'mg':    # 덮개 열기 → 탄통 빼기 → 새 탄통 · 탄띠 걸기 → 덮개 닫기 → 장전손잡이
        W = add(R, grip=(0.4, -0.4, 1.2), gun=(0, -6, -8), Torso=(6, 0, 0), Head=(14, 6, 0))
        k = [(0, R), (8, add(W, left=L_(1.4, 2.2, 0.6))), (14, add(W, left=L_(1.4, 3.6, -0.2))), (22, add(W, left=L_(1.8, -2.6, 0.4))),
             (30, add(W, left=POUCH)), (42, add(W, left=POUCH)), (50, add(W, left=L_(1.8, -2.6, 0.4))), (58, add(W, left=L_(1.4, 1.6, 0.6))),
             (64, add(W, left=L_(1.4, 3.4, -0.2))), (68, add(W, left=L_(1.4, 1.2, 0.6))), (74, add(W, left=L_(3.4, 0.2, 1.4))), (82, R)]
    elif s == 'special':  # 한 발씩: 총을 옆으로 굴려 아래 탄입구를 왼손 쪽으로, 옆구리 탄 → 밀어 넣기 (반복)
        W = add(R, grip=(0.8, -0.6, 1.4), gun=(0, 10, 75), Head=(12, 10, 0))
        k = [(0, add(W, left=L_(2.2, -1.6, 0.6))), (5, add(W, left=('free', 2.6, 7.6, -3.0))), (9, add(W, left=L_(1.4, -1.8, 0.6))),
             (12, add(W, left=L_(2.4, -1.6, 0.6)))]
        return k, 12, True
    elif s == 'launcher':  # 어깨에서 내려 앞을 들고 · 로켓을 총구에 꽂기
        W = add(R, grip=(0.8, 3.2, 1.4), gun=(0, 18, 0), Head=(14, 10, 0))
        k = [(0, R), (10, add(W, left=L_(3.0, -1.4, 0))), (18, add(W, left=('free', 3.6, 8.4, -1.0))), (28, add(W, left=L_(7.6, 0.6, 0))),
             (38, add(W, left=L_(5.6, 0.4, 0))), (48, add(W, left=L_(3.0, -1.4, 0))), (60, R)]
    elif s == 'javelin':  # 발사관 교체: 내려서 왼손이 CLU 앞(관 잡는 곳)으로 → 허리 옆 새 관 → 다시 CLU 앞에 끼우고 → 왼쪽 손잡이로
        W = add(R, grip=(0.4, 3.0, 1.6), gun=(0, -10, 0), Head=(14, 0, 0))
        k = [(0, R), (10, W), (18, add(W, left=('gun', 4.0, 3.0, 15.0))), (30, add(W, left=('free', 3.6, 8.4, -1.0))), (46, add(W, left=('free', 3.6, 8.4, -1.0))),
             (56, add(W, left=('gun', 4.0, 3.0, 15.0))), (66, add(W, left=jav_left())), (76, R)]
    elif s == 'sniper':  # 노리쇠 열고 탄창 교체 · 노리쇠 닫기
        k = [(0, R), (6, add(R, gun=(0, 0, 14), grip=(0.6, -0.6, 2.0))), (11, add(W, left=L_(2.4, -2.6, 0.4))), (16, add(W, left=L_(2.4, -5.0, 0.6))),
             (22, add(W, left=POUCH)), (30, add(W, left=POUCH)), (36, add(W, left=L_(2.4, -5.0, 0.6))), (40, add(W, left=L_(2.4, -2.6, 0.4))),
             (46, add(R, gun=(0, 0, 14), grip=(0.6, -0.6, 2.0))), (52, R)]
    else:              # 돌격소총 · 지정사수: 탄창 빼기 → 주머니 → 끼우기 → 노리쇠 멈치 누르기
        k = [(0, R), (5, add(W, left=L_(2.4, -2.6, 0.4))), (9, add(W, left=L_(2.4, -5.0, 0.6))), (15, add(W, left=POUCH)),
             (21, add(W, left=POUCH)), (27, add(W, left=L_(2.4, -5.0, 0.6))), (31, add(W, left=L_(2.4, -2.6, 0.4))),
             (35, add(W, left=L_(0.8, -0.4, 1.4))), (41, R)]
    return k, k[-1][0], False

def melee_keys(s, R):
    if s == 'pistol':   # 권총으로 내리찍기
        return [(0, R), (4, add(R, grip=(0, -3.0, 1.6), gun=(0, 40, 0), Chest=(-6, 0, 0))), (7, add(R, grip=(0, 2.2, -2.0), gun=(0, -30, 0), Chest=(10, 0, 0))), (14, R)], 14
    if s in ('mg', 'launcher', 'javelin'):   # 무거운 총: 몸통째 밀어치기
        return [(0, R), (5, add(R, grip=(0.6, -0.4, 1.6), Torso=(-4, 8, 0))), (8, add(R, grip=(-0.4, -0.2, -1.8), Torso=(10, -6, 0))), (16, R)], 16
    # 개머리판 치기: 총을 세우며 개머리를 앞으로
    return [(0, R), (4, add(R, gun=(0, 20, -20), grip=(1.0, 0.4, 1.6), Torso=(0, 6, 0))),
            (7, add(R, gun=(0, 48, -30), grip=(0.4, -1.0, -1.0), Torso=(8, -6, 0), Chest=(6, -6, 0))), (14, R)], 14

def draw_keys(s, Lw):
    """꺼내기: 권총 = 허리 권총집에서 / 긴 총 = 등 · 어깨에서 당겨 내림"""
    if s == 'pistol':
        return [(0, add(Lw, grip=(-4.8, 3.0, 4.0), gun=(0, -45, 0), left=('free', 4.0, 7.0, -1.0))), (5, add(Lw, grip=(-2.0, 0.6, 2.0), gun=(0, 30, 0), left=('free', 2.0, 5.0, -3.4))), (11, Lw)], 11
    return [(0, add(Lw, grip=(-0.6, 0.4, 3.6), gun=(-50, 50, 70), left=('free', 3.6, 6.0, -3.0))), (8, add(Lw, grip=(0.4, 0.6, 1.0))), (14, Lw)], 14

# ================================================================ 내보내기
def jpose(p):
    v = vec(p)
    return [round(float(x), 4) for x in v]

def export():
    os.makedirs(OUT, exist_ok=True)
    for s, d in S.items():
        R = d['ready']; Lw = d['low']
        legs = LEGS[d['legs']]
        out = {'states': {k: jpose(d[k]) for k in ('low', 'ready', 'aim', 'port')},
               'crouch': jpose(dict(grip=(0, 0, 0), gun=(0, 0, 0), left=('gun', 0, 0, 0), pole_r=(0, 0, 0), pole_l=(0, 0, 0), **d['crouch'])),
               'legs': {'stand': jpose(dict(R, **legs)), 'kneel': jpose(dict(R, **KNEEL))}}
        ev = {}
        zero = vec(dict(grip=(0, 0, 0), gun=(0, 0, 0), left=('gun', 0, 0, 0), pole_r=(0, 0, 0), pole_l=(0, 0, 0)))
        sk = shoot_keys(s)
        ev['shoot'] = {'len': sk[-1][0], 'loop': False, 'additive': True,
                       'keys': [[t, [round(float(x), 4) for x in (vec(dict(dict(grip=(0, 0, 0), gun=(0, 0, 0), left=('gun', 0, 0, 0), pole_r=(0, 0, 0), pole_l=(0, 0, 0)), **dd)) - zero)]] for t, dd in sk]}
        for name, (keys, L, *lp) in (('bolt', bolt_keys(s, R)), ('reload', reload_keys(s, R)), ('melee', melee_keys(s, R)), ('draw', draw_keys(s, Lw))):
            ev[name] = {'len': L, 'loop': bool(lp and lp[0]), 'additive': False, 'keys': [[t, jpose(p)] for t, p in keys]}
        out['events'] = ev
        json.dump(out, open(f'{OUT}/{s}.json', 'w'), separators=(',', ':'))
    return OUT

if __name__ == '__main__':
    print(export())

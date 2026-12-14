"""담배 연출 시간표 만들기 → assets/encroach/smoke_anim.json (손 기준 틀 방식, preview2.py · SmokeClient 공용)
손 = 마인크래프트 바닐라 팔(4×12×4 상자, 주먹 끝면 y = +1px). 소품은 주먹 끝에 쥔 것처럼 붙임 (GRIP 아래). rig.py 는 회전 계산 도구만 씀.
자세는 '소품이 어디를 향하고 어느 점이 어디에 닿는가'로 풀어 정함 (ppose) — 손은 따라옴.
python3 anim_build.py && python3 preview2.py"""
import json, math
import numpy as np
import rig

RES = "/home/claude/encroach/src/main/resources/assets/encroach"
OUT = f"{RES}/smoke_anim.json"

# 주먹 틀(px): 팔 상자 x −2..2(+x 손바닥 · −x 손등), y −11..+1(+y 주먹 끝), z −2..2(−z 엄지 쪽)
P_ = rig.place
CIG = P_((0.7, 1.55, -0.9), (6, 8, 8), (-1, 0.32, 0.06), (0.32, 1, 0), 0.68)        # 주먹 끝 위로 가로질러 쥠: 필터는 손바닥 쪽, 불 끝은 손등 너머 (영상처럼)
GRIP = {"smoke_cig": CIG, "cig_rest": CIG, "smoke_ember": CIG, "smoke_ash": CIG, "smoke_butt": CIG,
        "smoke_pack": P_((0.5, 0.9, 0.0), (8, 3.5, 8), (0, 0, 1), (0, 1, 0), 0.5),     # 갑: 밑이 주먹 안, 위(뚜껑)가 주먹 끝 위로
        "smoke_lighter": P_((0.5, 0.9, -0.2), (8, 4.5, 8), (0, 0, 1), (0, 1, 0), 0.5),
        "smoke_flame": P_((0.5, 0.9, -0.2), (8, 4.5, 8), (0, 0, 1), (0, 1, 0), 0.5),
        "smoke_match": P_((0.9, 0.4, -1.75), (8, 4.2, 8), (0, 0.2, 1), (0.3, 1, -0.35), 0.45),   # 성냥: 엄지 · 검지 사이에 끝을 깊이 물려 쥐고 주먹 끝 위로 비스듬히 (요구 #176)
        "smoke_matchbox": P_((0.6, 2.1, -0.6), (8, 8, 8), (0, 0, -1), (1, 0, 0), 0.5),     # 성냥갑: 주먹 끝에 가로로 얹음, 서랍은 엄지 쪽
        "smoke_tray": P_((0.6, 2.1, -0.6), (8, 8, 8), (0, 0, -1), (1, 0, 0), 0.5)}
A = {"_": "tools/smoke/anim_build.py 로 만든 파일 — 손으로 고치지 말 것", "grip": GRIP, "poses": {}}
json.dump(A, open(OUT, "w"), indent=1)          # preview2 가 grip 을 읽도록 먼저 씀
import importlib, preview2 as P
importlib.reload(P)
MXv = np.diag([-1.0, 1, 1])

def look(palm, fing, f=1):
    """손바닥(+x 틀) · 손가락(+y 틀) 방향(시점 공간) → 자세 회전 [rx, ry, rz] (R = RY·RX·RZ·C). 왼손은 거울로 풀어 줌"""
    y = np.array(fing, float); x = np.array(palm, float)
    if f < 0: y = MXv @ y; x = -(MXv @ x)            # 왼손 손 모양은 x 거울 → 손바닥 축 부호가 바뀜
    y /= np.linalg.norm(y); x -= y * (x @ y); x /= np.linalg.norm(x)
    M = np.column_stack([x, y, np.cross(x, y)]) @ np.linalg.inv(P.C[:3, :3])
    return rig.rot_yxz(M)
def at(p, palm, fing, f=1): return [*p, *look(palm, fing, f)]

def gr(name):
    key = next(k for k in sorted(GRIP, key=len, reverse=True) if name.startswith(k))
    g = GRIP[key]; return (P.RY(g[4]) @ P.RX(g[3]) @ P.RZ(g[5]))[:3, :3]
def prot(ax, ay, name, f=1):
    """소품 모델 x 축 → ax, y 축 → ay (시점 공간) 가 되게 하는 손 회전"""
    ax, ay = np.array(ax, float), np.array(ay, float)
    if f < 0: ax, ay = -(MXv @ ax), MXv @ ay
    y = ay / np.linalg.norm(ay); x = ax - y * (ax @ y); x /= np.linalg.norm(x)
    Rp = np.column_stack([x, y, np.cross(x, y)])
    return rig.rot_yxz(Rp @ gr(name).T @ np.linalg.inv(P.C[:3, :3]))
def mirror_pos(k, f):
    """왼손 자세는 위치도 거울 좌표 (hand(k, -1) = MX · H · MX)"""
    if f < 0: k = [-k[0], *k[1:]]
    return k
def prot_hint(ay, name, fing, f=1):
    """소품 y 축 → ay 로 두고, 그 둘레 돌림은 손가락(+y 틀)이 fing 쪽을 보게 고름"""
    ay = np.array(ay, float); ay /= np.linalg.norm(ay)
    p0 = np.cross(ay, [0.3, 0.5, 0.8]); p0 /= np.linalg.norm(p0); p1 = np.cross(ay, p0)
    fing = np.array(fing, float); fing /= np.linalg.norm(fing)
    best = None
    for d in range(0, 360, 3):
        a_ = math.radians(d); ax = p0 * math.cos(a_) + p1 * math.sin(a_)
        r = prot(ax, ay, name, f); y = P.hand([0, 0, 0, *r], f)[:3, 1]
        s = y @ fing
        if best is None or s > best[0]: best = (s, r)
    return best[1]
def ppose(target, ax, ay, name, p, f=1):
    """소품 name 의 모델 점 p 가 target 에, 소품 축이 (ax, ay) 로"""
    return mirror_pos(P.solve(target, prot(ax, ay, name, f), name, p, f), f)
def fist_solve(target, rot, pt, f=1):
    """주먹 틀 점 pt(px) 가 target 에 오도록 (손가락 끝 맞추기)"""
    Hm = P.hand([0, 0, 0, *rot], f)
    q = np.array([pt[0] / 16, pt[1] / 16, pt[2] / 16, 1])
    if f < 0: q[0] = -q[0]
    a = Hm @ q
    return mirror_pos([round(float(x), 4) for x in np.array(target) - a[:3]] + list(rot), f)
def tip(*_):
    """주먹 끝 엄지 쪽 모서리 (서랍을 밀고 당기는 곳)"""
    return np.array([1.4, 1.2, -1.4])

CIGF = (3.3, 8, 8)                              # 담배 필터 끝 (입술에 닿는 점)
CIGT = (13.2, 8, 8)                             # 담배 불 끝
MOUTH = np.array([0.0, -0.16, -0.2])            # 입술 (시점 공간)
poses = {"OFF": [0.35, -1.5, -0.4, 0, 0, 0]}

# ───────── 입에 댐: 손바닥이 입을 가리고(나를 봄) 손가락은 위 · 화면 가운데 쪽, 필터 끝이 입술
poses["MOUTH"] = ppose(MOUTH, [0.06, -0.2, -1], [-0.42, 1, -0.12], "smoke_cig", CIGF)     # 담배는 앞 · 살짝 아래
poses["MOUTH_CIG"] = poses["MOUTH"]             # 손 없이 입에 문 담배도 같은 자리 (손이 와서 그대로 잡음)
Hm = P.hand(poses["MOUTH_CIG"])
TIP = (Hm @ np.array([*P.anchor("smoke_cig_0", CIGT), 1]))[:3]
# ───────── 들고 있음 (영상): 손을 어깨 · 얼굴 높이 오른쪽에 세우고, 손바닥은 얼굴 쪽, 담배는 손등 너머 위 · 오른쪽으로
poses["HOLD"] = at([0.36, -0.1, -0.62], [-0.95, -0.05, 0.3], [0.15, 1, 0.05])
poses["TO_MOUTH"] = at([0.17, -0.2, -0.32], [-0.45, -0.15, 0.9], [-0.25, 1, 0.12])
poses["FROM_MOUTH"] = at([0.27, -0.26, -0.38], [-0.55, -0.2, 0.8], [0.05, 1, 0.0])
# 털기 (버릴 때): 손목을 젖혔다가 앞으로 튕김
poses["FLICK0"] = at([0.3, -0.16, -0.45], [-0.8, 0.3, 0.5], [0.4, 0.9, 0.3])
poses["FLICK1"] = at([0.34, -0.2, -0.58], [-0.6, -0.4, 0.4], [-0.1, 0.7, -0.7])
poses["FLICK2"] = at([0.38, -0.32, -0.6], [-0.4, -0.6, 0.4], [0.0, 0.5, -0.85])

# ───────── 담뱃갑: 위(뚜껑)가 위, 앞면이 나를 봄 → 털기 → 갑에서 나온 한 개비를 입술로
PK = (8, 6, 8)
poses["UP"] = ppose([0.22, -0.25, -0.55], [0.97, 0, 0.25], [0, 1, 0.12], "smoke_pack", PK)
poses["TAP"] = ppose([0.22, -0.285, -0.55], [0.97, 0.15, 0.25], [-0.12, 1, 0.12], "smoke_pack", PK)
poses["PACKM"] = ppose(MOUTH + np.array([0, -0.004, -0.01]), [1, 0, 0], [0, 0.45, 1], "smoke_packcig_2", (7.9, 13.4, 8.1))
poses["AWAY"] = ppose([0.45, -0.6, -0.45], [0.9, -0.3, 0.3], [0.2, 1, 0.3], "smoke_pack", PK)
# ───────── 라이터: 똑바로 세워 불꽃 가운데를 담배 끝 바로 아래에
FL = (8, 10.6, 8)
poses["LIGHTER"] = ppose(TIP + np.array([0, -0.014, 0]), [0.96, 0, 0.3], [0, 1, 0], "smoke_flame", FL)
poses["LIGHTER_IN"] = ppose(TIP + np.array([0.12, -0.2, -0.1]), [0.96, 0, 0.3], [0.1, 1, 0], "smoke_flame", FL)
# ───────── 성냥: 왼손 = 성냥갑을 손바닥에 눕혀 듦(서랍 → 오른쪽, 마찰면 → 나를 봄), 오른손 = 서랍 빼기 · 한 개비 집기 · 긋기 · 끝에 대기 · 털어 끄기
BOXC = (8, 8, 8)
poses["BOX_UP"] = ppose([-0.2, -0.24, -0.66], [1, 0.05, -0.12], [0, 1, 0.55], "smoke_matchbox", BOXC, -1)
poses["BOX_LOW"] = ppose([-0.22, -0.3, -0.64], [1, 0.0, -0.12], [0, 1, 0.5], "smoke_matchbox", BOXC, -1)
def box_pt(p, pose="BOX_UP", d=0):
    Hb = P.hand(poses[pose], -1)
    return (Hb @ np.array([*P.anchor("smoke_matchbox", (p[0] + d, p[1], p[2]), -1), 1]))[:3]
poses["R_READY"] = at([0.16, -0.34, -0.56], [-0.6, -0.6, 0.2], [-0.4, 0.45, -0.75])
PUSHR = look([-0.6, -0.6, 0.2], [-0.5, 0.4, -0.75])
poses["R_PUSH"] = fist_solve(box_pt((11.3, 8.0, 8.0)), PUSHR, tip("RELAX"))                  # 서랍 끝을 손가락으로
poses["R_PUSHED"] = fist_solve(box_pt((11.3, 8.0, 8.0), d=3.5), PUSHR, tip("RELAX"))         # 당겨 꺼냄
MR = prot([0, 0, 1], [-0.9, 0.35, -0.2], "smoke_match")                                         # 성냥 머리가 왼쪽 · 조금 위
poses["R_PICK"] = P.solve(box_pt((13.8, 8.6, 8.0)), MR, "smoke_match", (8, 11.6, 8))             # 서랍 안 성냥 머리를 집음
poses["R_LIFT"] = ppose([0.12, -0.2, -0.56], [0, 0, 1], [-0.7, 0.7, -0.1], "smoke_match", (8, 6, 8))
ST = prot_hint([-0.65, 0.6, -0.45], "smoke_match", [-0.4, 0.6, -0.7])                                       # 긋는 각 (머리가 마찰면에 비스듬히)
S0 = box_pt((5.4, 8.0, 10.6)); S1 = box_pt((10.6, 8.0, 10.6))                                    # 나를 보는 마찰면
poses["R_STRIKE0"] = P.solve(S0 + np.array([0, 0, 0.004]), ST, "smoke_match", (8, 11.7, 8))
poses["R_STRIKE1"] = P.solve(S1 + np.array([0, 0.004, 0.01]), ST, "smoke_match", (8, 11.7, 8))
poses["R_LIFT_S"] = [poses["R_STRIKE1"][0], round(poses["R_STRIKE1"][1] + 0.035, 4), round(poses["R_STRIKE1"][2] + 0.01, 4), *poses["R_STRIKE1"][3:]]
poses["R_MATCHTIP"] = ppose(TIP + np.array([0, -0.016, 0]), [0, 0, 1], [-0.75, 0.55, -0.3], "smoke_match_flame", (8, 12.4, 8))
poses["R_SHAKE0"] = ppose([0.2, -0.22, -0.6], [0, 0, 1], [-0.3, 1, 0], "smoke_match", (8, 6, 8))
poses["R_SHAKE1"] = ppose([0.24, -0.25, -0.6], [0, 0, 1], [0.4, 1, 0], "smoke_match", (8, 6, 8))
A["poses"] = poses

LIT_L = 82
A["lighter"] = {
    "len": 130, "pack_at": 40, "fire_at": 70, "lit": LIT_L,
    "R": [[0, "OFF"], [10, "UP"], [13, "TAP"], [16, "UP"], [19, "TAP"], [22, "UP"], [28, "UP"], [38, "PACKM"], [42, "PACKM"], [47, "AWAY"], [54, "OFF"],
          [60, "LIGHTER_IN"], [66, "LIGHTER"], [90, "LIGHTER"], [96, "LIGHTER_IN"], [104, "OFF"], [112, "TO_MOUTH"], [118, "MOUTH"], [124, "FROM_MOUTH"], [132, "HOLD"]],
    "L": [[0, "OFF"]],
    "Ritem": [[0, "pack"], [54, "lighter"], [104, "none"], [118, "cig"]],
    "Litem": [[0, "none"]],
    "cig": [[0, "none"], [22, "pack"], [42, "mouth"], [118, "R"]],
    "out": [[22, 0], [28, 2]], "lid": [[0, 0], [62, 0], [63, 1], [90, 1], [91, 0]], "flame": [[0, 0], [70, 0], [71, 1], [89, 1], [90, 0]],
    "sounds": [[12, "rustle"], [18, "rustle"], [40, "pull"], [63, "lid_open"], [70, "strike"], [82, "inhale"], [91, "lid_close"]],
    "first_exhale": [122, 150], "first_sounds": [[122, "exhale"]],
    "cm": [[0, 1]],
}
A["lighter"]["len"] = 132
A["match"] = {
    "len": 190, "pack_at": 40, "fire_at": 100, "lit": 114,
    "R": [[0, "OFF"], [10, "UP"], [13, "TAP"], [16, "UP"], [19, "TAP"], [22, "UP"], [28, "UP"], [38, "PACKM"], [42, "PACKM"], [47, "AWAY"], [54, "OFF"],
          [62, "R_READY"], [68, "R_PUSH"], [76, "R_PUSHED"], [80, "R_PICK"], [84, "R_PICK"], [90, "R_LIFT"], [95, "R_STRIKE0"], [97, "R_STRIKE0"],
          [100, "R_STRIKE1"], [104, "R_LIFT"], [110, "R_MATCHTIP"], [120, "R_MATCHTIP"], [124, "R_SHAKE0"], [126, "R_SHAKE1"], [128, "R_SHAKE0"],
          [130, "R_SHAKE1"], [134, "R_READY"], [140, "R_PUSHED"], [148, "R_PUSH"], [154, "R_READY"], [162, "OFF"], [170, "TO_MOUTH"], [176, "MOUTH"], [182, "FROM_MOUTH"], [190, "HOLD"]],
    "L": [[0, "OFF"], [54, "OFF"], [62, "BOX_UP"], [104, "BOX_UP"], [110, "BOX_LOW"], [134, "BOX_LOW"], [140, "BOX_UP"], [150, "BOX_UP"], [160, "OFF"]],
    "Ritem": [[0, "pack"], [54, "none"], [82, "match"], [126, "match_burnt"], [136, "none"], [176, "cig"]],
    "Litem": [[0, "none"], [56, "matchbox"], [158, "none"]],
    "cig": [[0, "none"], [22, "pack"], [42, "mouth"], [176, "R"]],
    "out": [[22, 0], [28, 2]], "tray": [[0, 0], [68, 0], [76, 2], [140, 2], [148, 0]], "flame": [[0, 0], [99, 0], [100, 1], [125, 1], [126, 0]],
    "sounds": [[12, "rustle"], [18, "rustle"], [40, "pull"], [70, "pull"], [98, "match"], [114, "inhale"], [125, "shake"], [144, "pull"]],
    "first_exhale": [180, 208], "first_sounds": [[180, "exhale"]],
    "cm": [[0, 1]],
    # 성냥이 줄수록 불이 잘 안 붙음: 97틱(마찰면 왼쪽 끝)에서 '헛긋기' 12틱을 서버가 정한 횟수만큼 끼워 넣음
    "restrike": {"at": 97, "len": 12, "R": [[0, "R_STRIKE0"], [3, "R_STRIKE1"], [7, "R_LIFT_S"], [12, "R_STRIKE0"]], "sounds": [[2, "scrape"]]},
}
# 한 모금 (영상): 세운 손 → 입으로 올려 손바닥으로 입을 가림 → 깊게 들이마심 → 손을 떼며 내뿜음 → 다시 세움
A["puff"] = {"len": 64, "R": [[0, "HOLD"], [8, "HOLD"], [14, "TO_MOUTH"], [20, "MOUTH"], [38, "MOUTH"], [44, "FROM_MOUTH"], [54, "HOLD"], [64, "HOLD"]],
             "inhale": [20, 38], "exhale": [42, 64], "sounds": [[20, "inhale"], [42, "exhale"]],
             "cm": [[0, 1]]}
A["outro"] = {"len": 26, "release": 9, "cm": [[0, 1]], "R": [[0, "HOLD"], [6, "FLICK0"], [9, "FLICK1"], [14, "FLICK2"], [26, "OFF"]], "sounds": [[9, "flick"]]}

# 오일러 각이 키프레임 사이에서 한 바퀴 돌지 않도록 HOLD 기준 ±180 으로 맞춤
ref = poses["HOLD"]
for k, v in poses.items():
    for i in (3, 4, 5):
        while v[i] - ref[i] > 180: v[i] -= 360
        while v[i] - ref[i] < -180: v[i] += 360
    poses[k] = [round(float(x), 4) for x in v]
json.dump(A, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok", "TIP", np.round(TIP, 3), P.screen(TIP), "mouth", P.screen(MOUTH))

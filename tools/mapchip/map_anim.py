"""데이터칩 읽기 1인칭 동작 (사용 시간을 0~1로, 기준 100틱):
  0.00~0.10 왼손이 단말기를 들어 화면을 내 쪽으로, 오른손은 칩을 들어 올려 살펴봄
  0.10~0.18 칩을 단말기 오른쪽 옆 슬롯 입구에 맞춤
  0.18~0.24 꾹 밀어 넣음 → 0.24 '딸깍' (단말기 살짝 밀림, 화면 움찔)
  0.24~0.30 손을 놓고 단말기 앞 버튼 쪽으로
  0.30~0.74 버튼을 몇 번 누르며 읽는 동안 기다림 (단말기 화면에 진행률)  ← 긴 칩은 이 구간만 늘어남
  0.74~0.80 칩 손잡이를 다시 잡음 → 0.80~0.88 빼냄 → 0.88~1.00 양팔 내림
게임과 같은 변환 순서로 팔·단말기·칩을 그려 프레임을 만들고, 자바 키프레임을 뽑음"""
import math, json, sys, os
import numpy as np
sys.path.insert(0, "/home/claude/tools/injector")
import sim, raster
from sim import T, R, aim, armM, S
from scipy.optimize import minimize
from PIL import Image, ImageDraw
A = "/home/claude/encroach/src/main/resources/assets/encroach"

def handM(left=False): return R('x', -90) @ R('y', 180) @ T((-1 if left else 1) / 16, 0.125, -0.625)
def dispM(d): r, t, s = d["rotation"], d["translation"], d["scale"]; return T(t[0] / 16, t[1] / 16, t[2] / 16) @ R('x', r[0]) @ R('y', r[1]) @ R('z', r[2]) @ S(*s) @ T(-.5, -.5, -.5)
def load(path, tint=None):
    m = json.load(open(path)); texs = {}
    for k, v in m["textures"].items():
        if k == "particle": continue
        texs["#" + k] = np.asarray(Image.open(f"{A}/textures/{v.split(':')[1]}.png").convert("RGBA")).astype(np.float32) / 255
    q = []
    for e in m["elements"]:
        f = np.array(e["from"]); t = np.array(e["to"]); x0, y0, z0 = f; x1, y1, z1 = t
        for face, fd in e["faces"].items():
            V = {"north": [(x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)], "south": [(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)],
                 "east": [(x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)], "west": [(x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)],
                 "up": [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], "down": [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)]}[face]
            img = texs[fd["texture"]]
            if fd.get("tintindex") == 1 and tint is not None: img = img * np.array([*tint, 1.0], np.float32)
            u0, v0, u1, v1 = fd["uv"]; th, tw = img.shape[:2]
            q.append((np.array(V, float)[::-1] / 16, (np.array([(u0, v0), (u1, v0), (u1, v1), (u0, v1)]) / 16.0)[::-1], img, {"up": 1, "down": .5}.get(face, .8)))   # 바깥쪽 감기로 (래스터 뒷면 버리기와 맞춤)
    return q, m["display"]
TERM, TERM_D = load(f"{A}/models/item/med_terminal_device.json")
CHIP, CHIP_D = load(f"{A}/models/item/map_chip_3d.json")
DT = dispM(TERM_D["thirdperson_lefthand"])

def rot_from(a, b, c): return R('y', a) @ R('x', b) @ R('y', c)
# ---------------------------------------------------------------- 왼팔: 단말기를 들고 화면을 내 쪽으로
TERM_C = np.array([-0.17, -0.20, -0.62])          # 단말기 가운데 (시점 기준 블록)
def term_M(L): return armM(L) @ handM(True) @ DT
def solve_left(center, want_n=(0.18, 0.15, 1.0), want_up=(0, 1, 0.12)):
    wn = np.array(want_n) / np.linalg.norm(want_n); wu = np.array(want_up) / np.linalg.norm(want_up)
    def cost(q):
        M = term_M(q)
        c = (M @ np.array([0.5, 6 / 16, 8.25 / 16, 1]))[:3]
        n = (M @ np.array([0, 0, 1, 0]))[:3]; n /= np.linalg.norm(n)
        u = (M @ np.array([0, 1, 0, 0]))[:3]; u /= np.linalg.norm(u)
        return 400 * np.sum((c - center) ** 2) + 4 * (1 - n @ wn) + 2 * (1 - u @ wu) + 0.5 * np.sum((np.array(q[:3]) - np.array([-0.42, -0.66, -0.52])) ** 2)
    best = None
    for a in (-160, -100, 100, 160):
        for b in (40, 80, 110):
            for c in (0, 90, 180, 270):
                r = minimize(cost, np.array([-0.42, -0.66, -0.52, a, b, c], float), method="Nelder-Mead", options={"maxiter": 6000, "xatol": 1e-7, "fatol": 1e-10})
                if best is None or r.fun < best.fun: best = r
    return list(best.x)
L_HOLD = solve_left(TERM_C)
L_OFF = list(L_HOLD); L_OFF[1] -= 0.80; L_OFF[0] -= 0.10
L_CLICK = list(L_HOLD); L_CLICK[0] -= 0.012; L_CLICK[2] -= 0.008

# ---------------------------------------------------------------- 슬롯 안의 칩 자세: 칩 → 단말기 (모델 좌표, px). 칩 -y(접점 쪽)가 단말기 -x 로 들어감
def chip_in_term(s):
    Arot = np.eye(4); Arot[:3, :3] = [[0, 1, 0], [-1, 0, 0], [0, 0, 1]]
    b = np.array([11.4 - s - 2, 14, 0.4]) / 16
    # m(블록) = A·c + b  → ItemRenderer 의 -0.5 를 감안한 행렬 (칩 블록 좌표 c → 단말기 블록 좌표)
    return T(*b) @ Arot
def chip_world_in(L, s): return term_M(L) @ chip_in_term(s)                         # term_M 은 단말기 블록 좌표(0~1)를 받음
# 오른팔 자연스러운 꽂는 자세 → 손→칩 표시 자세(display)를 거꾸로 풀어 모델에 기록
SR = np.array([0.40, -0.62, -0.50])
def natural_right(target_pt, roll):
    a, b, _ = aim(SR, target_pt, 0)
    return [*SR, a, b, roll]
HAND_TIP = np.array([-1 / 16, 10 / 16, 0, 1])
M_IN = chip_world_in(L_HOLD, 6.0)
grip_pt = (M_IN @ np.array([0.5, 12 / 16, 0.5, 1]))[:3]                       # 칩 손잡이 (밖으로 나온 끝)
def chip_disp_from(Rp):
    X = np.linalg.inv(armM(Rp) @ handM()) @ M_IN                                  # 손 → 칩 (블록, -0.5 포함)
    Y = X @ T(.5, .5, .5) @ S(1 / 0.6)
    t = Y[:3, 3] * 16; Rm = Y[:3, :3]
    # Rx·Ry·Rz 로 분해
    b = math.asin(max(-1, min(1, Rm[0, 2]))); a = math.atan2(-Rm[1, 2], Rm[2, 2]); c = math.atan2(-Rm[0, 1], Rm[0, 0])
    return {"rotation": [round(math.degrees(a), 2), round(math.degrees(b), 2), round(math.degrees(c), 2)], "translation": [round(v, 3) for v in t], "scale": [0.6, 0.6, 0.6]}
best = None
for roll in range(0, 360, 5):                                                     # 손이 손잡이를 쥘 수 있고 표시 이동값이 작은 roll
    Rp = natural_right(grip_pt + np.array([0.03, -0.02, 0.05]), roll)
    d = chip_disp_from(Rp)
    tip = (armM(Rp) @ HAND_TIP)[:3]
    score = np.linalg.norm(d["translation"]) + 40 * np.linalg.norm(tip - grip_pt)
    if best is None or score < best[0]: best = (score, roll, d, Rp)
_, ROLL, CHIP_DISP, R_IN = best

DC = dispM(CHIP_DISP)
def chip_M(Rp): return armM(Rp) @ handM() @ DC
# 슬롯 축 (단말기 +x 방향, 시점 공간)
AX = (term_M(L_HOLD) @ np.array([1, 0, 0, 0]))[:3]; AX /= np.linalg.norm(AX)
def shifted(P, d): q = list(P); q[0] += d[0]; q[1] += d[1]; q[2] += d[2]; return q
R_ALIGN = shifted(R_IN, AX * (9.0 / 16 * 0.6))                                    # 입구 밖 3px (6+3=9px 차이 × 단말기 크기 0.6)
R_AT = shifted(R_IN, AX * (6.5 / 16 * 0.6))                                       # 접점만 입구에 닿음
R_SHOW = shifted(R_ALIGN, np.array([0.10, -0.06, 0.10])); R_SHOW[5] += 25          # 앞에 들고 살펴봄
R_OFF = shifted(R_SHOW, np.array([0.15, -0.55, 0.05]))
R_REL = shifted(R_IN, AX * 0.06 + np.array([0.02, -0.03, 0.04]))                 # 손을 뗌
# 버튼 누르기: 손끝을 단말기 앞 버튼(모델 7.95, 3.35, 9.8)로
BTN = (term_M(L_HOLD) @ np.array([7.95 / 16, 3.35 / 16, 9.8 / 16, 1]))[:3]
NRM = (term_M(L_HOLD) @ np.array([0, 0, 1, 0]))[:3]; NRM /= np.linalg.norm(NRM)
def tap_pose(depth):
    want = BTN + NRM * depth
    def cost(q):
        tip = (armM(q) @ HAND_TIP)[:3]
        return 600 * np.sum((tip - want) ** 2) + 0.8 * np.sum((np.array(q[:3]) - SR) ** 2)
    g = natural_right(BTN, ROLL)
    r = minimize(cost, np.array(g, float), method="Nelder-Mead", options={"maxiter": 6000, "xatol": 1e-7, "fatol": 1e-10})
    return list(r.x)
R_HOV = tap_pose(0.045); R_TAP = tap_pose(0.004)
R_OUT = shifted(R_IN, AX * (10.5 / 16 * 0.6) + np.array([0.0, 0.02, 0.03]))       # 빼냄 (완전히 빠짐)
R_LOOK = shifted(R_OUT, np.array([0.06, 0.04, 0.06]))

# ---- 게임에 들어간 데이터칩 자세를 그대로 씀 (꽂기 · 빼기 구간이 데이터칩과 같아야 칩이 슬롯에 맞물림)
GL = {0.0: [-0.1307, -1.0346, -0.1606, 187.9211, 81.4464, 1.9723], 0.1: [-0.0507, -0.4846, -0.1606, 187.9211, 81.4464, 1.9723], 0.245: [-0.0627, -0.4846, -0.1686, 187.9211, 81.4464, 1.9723]}
L_OFF, L_HOLD, L_CLICK = GL[0.0], GL[0.1], GL[0.245]
GR = {0.0: [0.9838, -1.2415, -0.3982, -111.5115, 36.1260, 195.0], 0.1: [0.8338, -0.6915, -0.4482, -111.5115, 36.1260, 195.0], 0.16: [0.7338, -0.6315, -0.5482, -111.5115, 36.1260, 170.0],
      0.19: [0.6411, -0.6283, -0.5348, -111.5115, 36.1260, 170.0], 0.24: [0.4, -0.62, -0.5, -111.5115, 36.1260, 170.0], 0.27: [0.4793, -0.6520, -0.4686, -111.5115, 36.1260, 170.0],
      0.3: [0.3835, -0.6105, -0.5004, -97.5801, 57.5844, 156.0851], 0.86: [0.7895, -0.6134, -0.5262, -111.5115, 36.1260, 170.0], 0.9: [0.8495, -0.5734, -0.4662, -111.5115, 36.1260, 170.0]}
R_OFF, R_SHOW, R_ALIGN, R_AT, R_IN, R_REL, R_HOV0, R_OUT, R_LOOK = (GR[k] for k in (0.0, 0.1, 0.16, 0.19, 0.24, 0.27, 0.3, 0.86, 0.9))
CHIP_DISP = json.load(open(f"{A}/models/item/map_chip_3d.json"))["display"]["thirdperson_righthand"]; DC = dispM(CHIP_DISP)
def natural_right(target_pt, roll): return list(R_HOV0)
# ---- 지역 지도 칩 (요구 #187): 꽂은 뒤 단말기를 얼굴 쪽으로 기울여 들고, 검지로 화면을 좌→우 · 위→아래로 밀고 한 번 톡
L_READ = solve_left(TERM_C + np.array([0.03, 0.07, 0.10]), want_n=(0.10, 0.30, 1.0), want_up=(0, 1, 0.35))
def touch(L, sx, sy, depth):
    P = (term_M(L) @ np.array([sx / 16, sy / 16, 9.65 / 16, 1]))[:3]
    N = (term_M(L) @ np.array([0, 0, 1, 0]))[:3]; N /= np.linalg.norm(N)
    want = P + N * depth
    def cost(q):
        tip = (armM(q) @ HAND_TIP)[:3]
        ang = np.array(q[3:]) - np.array(R_HOV0[3:])
        return 600 * np.sum((tip - want) ** 2) + 0.8 * np.sum((np.array(q[:3]) - SR) ** 2) + 4e-4 * np.sum(ang ** 2) + 2e-3 * ang[2] ** 2
    g = natural_right(P, ROLL)
    r = minimize(cost, np.array(g, float), method="Nelder-Mead", options={"maxiter": 20000, "xatol": 1e-8, "fatol": 1e-12})
    tip = (armM(r.x) @ HAND_TIP)[:3]; print("touch", sx, sy, depth, "err", round(float(np.linalg.norm(tip - want)), 4), np.round(r.x[3:], 1))
    return list(r.x)
H1 = touch(L_READ, 6.4, 5.9, 0.035); S1a = touch(L_READ, 6.4, 5.9, 0.004); S1b = touch(L_READ, 9.4, 5.9, 0.004); H1b = touch(L_READ, 9.4, 5.9, 0.035)
H2 = touch(L_READ, 9.7, 9.2, 0.035); S2a = touch(L_READ, 9.7, 9.2, 0.004); S2b = touch(L_READ, 9.7, 6.0, 0.004); H2b = touch(L_READ, 9.7, 6.0, 0.035)
HT = touch(L_READ, 9.1, 5.9, 0.035); TT = touch(L_READ, 9.1, 5.9, 0.003)
KF_L = [(0.00, L_OFF), (0.10, L_HOLD), (0.235, L_HOLD), (0.245, L_CLICK), (0.27, L_HOLD), (0.31, L_READ), (0.70, L_READ), (0.74, L_HOLD),
        (0.80, L_HOLD), (0.82, L_CLICK), (0.85, L_HOLD), (0.90, L_HOLD), (1.00, L_OFF)]
KF_R = [(0.00, R_OFF), (0.10, R_SHOW), (0.16, R_ALIGN), (0.19, R_AT), (0.24, R_IN), (0.27, R_REL), (0.31, H1), (0.34, S1a), (0.42, S1b), (0.45, H1b),
        (0.49, H2), (0.51, S2a), (0.59, S2b), (0.62, H2b), (0.645, HT), (0.66, TT), (0.68, HT),
        (0.74, R_REL), (0.78, R_IN), (0.86, R_OUT), (0.90, R_LOOK), (1.00, R_OFF)]
EASE_IN = {(0.19, 0.24), (0.31, 0.34), (0.49, 0.51), (0.645, 0.66)}
T_IN, T_OUT = 0.27, 0.74                                                          # 이 사이엔 칩이 손을 떠나 슬롯에 꽂혀 있음

def unwrap(kf):
    out = []; prev = None
    for t, p in kf:
        p = list(p)
        if prev is not None:
            for i in (3, 4, 5):
                while p[i] - prev[i] > 180: p[i] -= 360
                while p[i] - prev[i] < -180: p[i] += 360
        out.append((t, p)); prev = p
    return out
KF_L = unwrap(KF_L); KF_R = unwrap(KF_R)
def sample(kf, t):
    for i in range(len(kf) - 1):
        t0, a = kf[i]; t1, b = kf[i + 1]
        if t <= t1 or i == len(kf) - 2:
            u = 0 if t1 == t0 else min(1, max(0, (t - t0) / (t1 - t0)))
            u = u * u if (t0, t1) in EASE_IN else u * u * (3 - 2 * u)
            return [a[j] + (b[j] - a[j]) * u for j in range(6)]

def frame(t):
    c = raster.Canvas()
    L = sample(KF_L, t); Rr = sample(KF_R, t)
    c.draw(arm_quads(False), armM(L)); c.draw(arm_quads(True), armM(Rr))
    c.draw(TERM, term_M(L))
    c.draw(CHIP, chip_world_in(L, 6.0) if T_IN <= t <= T_OUT else chip_M(Rr))
    c.flush()
    im = c.image(); d = ImageDraw.Draw(im)
    d.text((10, 10), f"t={t:.2f}", fill=(255, 255, 255))
    return im
SKIN = (206, 156, 122); SLEEVE = (58, 72, 62)
def arm_quads(right):
    f, t = sim.ARM_R if right else sim.ARM_L
    qs = raster.box_quads((f[0], f[1], f[2]), (t[0], 4, t[2]), SLEEVE) + raster.box_quads((f[0], 4, f[2]), (t[0], t[1], t[2]), SKIN)
    return [(V[::-1], UV[::-1], img, sh) for V, UV, img, sh in qs]

def java(name, kf):
    rows = ",\n            ".join("{%.3fF, %s}" % (t, ", ".join("%.4fF" % v for v in p)) for t, p in kf)
    return f"    private static final float[][] {name} = {{\n            {rows}}};\n"

if __name__ == "__main__":
    print("L_HOLD", np.round(L_HOLD, 3), "R_IN", np.round(R_IN, 3), "roll", ROLL, "disp", CHIP_DISP)
    print("chip pos err at R_IN", np.round((chip_M(R_IN) - chip_world_in(L_HOLD, 6.0))[:3, 3], 4))
    open("/tmp/map_java.txt", "w").write(java("KF_L", KF_L) + java("KF_R", KF_R))
    ts = [float(a) for a in sys.argv[1:]] or [0.10, 0.24, 0.31, 0.34, 0.38, 0.42, 0.51, 0.55, 0.59, 0.66, 0.74, 0.86]
    ims = [frame(t).resize((480, 270)) for t in ts]
    cols = 4; rows = (len(ims) + cols - 1) // cols
    sheet = Image.new("RGB", (480 * cols, 270 * rows), (0, 0, 0))
    for i, im in enumerate(ims): sheet.paste(im, ((i % cols) * 480, (i // cols) * 270))
    sheet.save("/tmp/map_anim.png"); print(sheet.size)

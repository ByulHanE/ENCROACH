"""담배 1인칭 연출 미리보기 — 게임과 같은 변환(바닐라 팔 · 손에 든 아이템 · 소품 모델 JSON · smoke_anim.json 키프레임)으로 상자를 그려 봄.
python3 tools/smoke/preview.py [틱들...] → /tmp/smoke_pv.png"""
import json, math, sys
import numpy as np
from PIL import Image, ImageDraw

RES = "/home/claude/encroach/src/main/resources/assets/encroach"
A = json.load(open(f"{RES}/smoke_anim.json", encoding="utf-8"))
PROPS = Image.open(f"{RES}/textures/item/smoke_props.png").convert("RGBA")
W, H = 480, 270
FOV = 70

def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def S(x, y, z): return np.diag([x, y, z, 1.0])
def RX(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]])
def RY(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]])
def RZ(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]])

def smooth(u): return u * u * (3 - 2 * u)
def resolve(kf, match=False):
    out = []
    for k in kf:
        if isinstance(k[1], str):
            n = k[1]
            if n == "LIGHT": n = "MATCH" if match else "LIGHTER"
            out.append([k[0], *A["poses"][n]])
        else: out.append(k)
    return out
def track(kf, t, match=False):
    kf = resolve(kf, match)
    if t <= kf[0][0]: return kf[0][1:]
    for a, b in zip(kf, kf[1:]):
        if t <= b[0]:
            u = smooth((t - a[0]) / max(1e-6, b[0] - a[0]))
            return [x + (y - x) * u for x, y in zip(a[1:], b[1:])]
    return kf[-1][1:]
def step(kf, t):
    v = kf[0][1]
    for k in kf:
        if t >= k[0]: v = k[1]
    return v

def pre(k, f):
    """키프레임 → 화면 공간 앞 변환 (손목 기준 회전). f = 1 오른손, -1 왼손 (좌우 반전)"""
    x, y, z, rx, ry, rz = k
    P = (f * 0.56, -0.52, -0.72)
    return T(f * x, y, z) @ T(*P) @ RY(f * ry) @ RX(rx) @ RZ(f * rz) @ T(-P[0], -P[1], -P[2])

def arm_matrix(M, f):
    """바닐라 ItemInHandRenderer.renderPlayerArm (휘두름 0, 꺼냄 0) + 팔 모델 부분"""
    M = M @ T(f * 0.64000005, -0.6, -0.71999997) @ RY(f * 45)
    M = M @ T(f * -1.0, 3.6, 3.5) @ RZ(f * 120) @ RX(200) @ RY(f * -135) @ T(f * 5.6, 0, 0)
    M = M @ T(-f * 5 / 16, 2 / 16, 0) @ RZ(math.degrees(f * 0.1))                     # 팔 회전 중심 · 숨쉬기 기울기
    return M

def item_matrix(M, f, name):
    """손에 든 아이템: applyItemArmTransform + 모델 JSON 의 firstperson 표시 변환"""
    d = json.load(open(f"{RES}/models/item/{name}.json"))["display"]["firstperson_righthand" if f > 0 else "firstperson_lefthand"]
    t, r, sc = d["translation"], d["rotation"], d["scale"]
    M = M @ T(f * 0.56, -0.52, -0.72)
    ry, rz = (r[1], r[2]) if f > 0 else (-r[1], -r[2])          # 바닐라 ItemTransform.apply: 왼손이면 y·z 회전 · x 이동 반전
    M = M @ T(f * t[0] / 16, t[1] / 16, t[2] / 16) @ RX(r[0]) @ RY(ry) @ RZ(rz) @ S(*sc)
    return M @ T(-0.5, -0.5, -0.5)

def model_boxes(name):
    j = json.load(open(f"{RES}/models/item/{name}.json"))
    out = []
    for e in j["elements"]:
        fr, to = np.array(e["from"]) / 16, np.array(e["to"]) / 16
        u0, v0 = e["faces"][next(iter(e["faces"]))]["uv"][:2]
        col = PROPS.getpixel((int(u0 * 2) + 1, int(v0 * 2) + 1))
        R = np.eye(4)
        if "rotation" in e:
            o = np.array(e["rotation"]["origin"]) / 16; ang = e["rotation"]["angle"]; ax = e["rotation"]["axis"]
            r = {"x": RX, "y": RY, "z": RZ}[ax](ang)
            R = T(*o) @ r @ T(*(-o))
        out.append((fr, to, R, col[:3], e.get("shade", True)))
    return out

FACES = [((0, 1, 3, 2), (-1, 0, 0)), ((4, 6, 7, 5), (1, 0, 0)), ((0, 4, 5, 1), (0, -1, 0)), ((2, 3, 7, 6), (0, 1, 0)), ((0, 2, 6, 4), (0, 0, -1)), ((1, 5, 7, 3), (0, 0, 1))]
def corners(fr, to): return [np.array([fr[0] if i & 4 == 0 else to[0], fr[1] if i & 2 == 0 else to[1], fr[2] if i & 1 == 0 else to[2], 1.0]) for i in range(8)]

class Scene:
    def __init__(s): s.polys = []
    def box(s, M, fr, to, col, shade=True):
        cs = [M @ c for c in corners(fr, to)]
        for idx, n in FACES:
            pts = [cs[i][:3] for i in idx]
            nn = np.cross(pts[1] - pts[0], pts[2] - pts[0])
            cen = sum(pts) / 4
            if np.dot(nn, -cen) >= 0 and False: continue
            light = 1.0
            if shade:
                nw = nn / (np.linalg.norm(nn) + 1e-9)
                light = 0.55 + 0.45 * max(0, np.dot(nw, np.array([0.3, 0.8, 0.5]) / np.linalg.norm([0.3, 0.8, 0.5])))
            s.polys.append((cen[2], pts, tuple(int(c * light) for c in col)))
    def model(s, M, name, f=None):
        if f is not None: M = item_matrix(M, f, name)
        for fr, to, R, col, sh in model_boxes(name): s.box(M @ R, fr, to, col, sh)
    def render(s, label):
        im = Image.new("RGB", (W, H), (120, 150, 190)); d = ImageDraw.Draw(im)
        d.rectangle([0, H * 0.62, W, H], fill=(96, 120, 70))
        th = math.tan(math.radians(FOV / 2))
        for z, pts, col in sorted(s.polys, key=lambda p: p[0]):
            if any(p[2] > -0.04 for p in pts): continue
            q = [((p[0] / -p[2]) / (th * W / H) * W / 2 + W / 2, -(p[1] / -p[2]) / th * H / 2 + H / 2) for p in pts]
            d.polygon(q, fill=col, outline=tuple(max(0, c - 30) for c in col))
        d.text((6, 4), label, fill=(255, 255, 255))
        return im

ARM_R = ((-3 / 16, -2 / 16, -2 / 16), (1 / 16, 10 / 16, 2 / 16))
ARM_L = ((-1 / 16, -2 / 16, -2 / 16), (3 / 16, 10 / 16, 2 / 16))
def draw_arm(sc, M, f):
    lo, hi = ARM_R if f > 0 else ARM_L
    sc.box(arm_matrix(M, f), lo, hi, (214, 168, 132))
    sc.box(arm_matrix(M, f), (lo[0] - 0.01, 6.5 / 16, lo[2] - 0.01), (hi[0] + 0.01, 10.02 / 16, hi[2] + 0.01), (70, 90, 110))   # 소매

def frame(t, puffs=3, match=False):
    """t = 전체 틱 (intro → puff × n → outro)"""
    I, P, O = A["intro_len"], A["puff_len"], A["outro_len"]
    sc = Scene()
    burn = 0
    if t < I: ph, lt = "intro", t; kR = track(A["intro"]["R"], t, match); kL = [0, -0.75, 0, 0, 0, 0]
    elif t < I + P * puffs: ph = "puff"; lt = (t - I) % P; kR = track(A["puff"]["R"], lt); kL = [0, -0.75, 0, 0, 0, 0]; burn = ((t - I) // P + lt / P) / puffs
    else: ph, lt = "outro", t - I - P * puffs; kR = track(A["outro"]["R"], lt); kL = [0, -0.75, 0, 0, 0, 0]; burn = 1
    it = A["intro"]
    ritem = step(it["Ritem"], t) if ph == "intro" else ("cig" if ph == "puff" or lt < A["outro"]["release"] else "none")
    litem = "none"
    cig = step(it["cig"], t) if ph == "intro" else ("R" if ritem == "cig" else "none")
    lit = t >= it["lit"]
    L = min(4, int(burn * 4.999)) if lit else 0
    for f, k, itm in ((1, kR, ritem), (-1, kL, litem)):
        if k[1] < -0.6: continue
        M = pre(k, f)
        draw_arm(sc, M, f)
        IM = M
        if itm == "pack":
            sc.model(IM, "smoke_pack", f)
            if cig == "pack":
                o = track(it["out"], t)[0]; sc.model(IM, f"smoke_packcig_{min(2, int(o))}", f)
        elif itm == "light":
            nm = "smoke_match" if match else ("smoke_lighter_open" if track(it["lid"], t)[0] > 0.5 else "smoke_lighter")
            sc.model(IM, nm, f)
            if track(it["flame"], t)[0] > 0.5: sc.model(IM, "smoke_match_flame" if match else "smoke_flame", f)
        if itm == "cig" or (cig == ("R" if f > 0 else "L") and itm == "cig"):
            sc.model(IM, f"smoke_cig_{L}", f)
            if lit: sc.model(IM, f"smoke_ember_{L}", f); sc.model(IM, f"smoke_ash_{L}", f)
    if cig == "mouth":
        M = pre(A["poses"]["MOUTH"], 1)
        sc.model(M, f"smoke_cig_{L}", 1)
        if lit: sc.model(M, f"smoke_ember_{L}", 1); sc.model(M, f"smoke_ash_{L}", 1)
    return sc.render(f"t={t} {ph}:{lt} R={ritem} L={litem} cig={cig}")

def screen(M, p):
    v = M @ np.array([p[0], p[1], p[2], 1.0]); th = math.tan(math.radians(FOV / 2))
    return (round((v[0] / -v[2]) / (th * W / H) * W / 2 + W / 2), round(-(v[1] / -v[2]) / th * H / 2 + H / 2), round(-v[2], 3))
def cig_ends(k, f=1):
    """손 자세 k 에서 담배 필터 끝 · 불 끝 화면 좌표 (길이 0단계)"""
    M = item_matrix(pre(k, f), f, "smoke_cig_0")
    c = math.cos(math.radians(45)); s_ = math.sin(math.radians(45))
    def diag(x): x = (x - 8) / 16; return (0.5 + x * c, 0.5 + x * s_, 0.5)
    return screen(M, diag(3)), screen(M, diag(13))

def mouth_matrix():
    """입에 문 담배: 필터가 입(화면 아래 가운데), 불붙는 끝이 앞쪽으로 살짝 아래"""
    m = A["mouth"]
    return T(m[0], m[1], m[2]) @ RY(90 + m[4]) @ RZ(m[3]) @ S(m[5], m[5], m[5]) @ T(0.3125, 0, 0) @ RZ(-45) @ T(-0.5, -0.5, -0.5)

if __name__ == "__main__":
    args = sys.argv[1:]
    match = "m" in args; args = [a for a in args if a != "m"]
    ticks = [int(x) for x in args] or [0, 14, 26, 34, 40, 48, 60, 72, 84, 98, 110, 116, 124, 140, 152, 162, 176, 316, 319, 330]
    ims = [frame(t, 3, match) for t in ticks]
    cols = 4; rows = (len(ims) + cols - 1) // cols
    sheet = Image.new("RGB", (W * cols, H * rows))
    for i, im in enumerate(ims): sheet.paste(im, ((i % cols) * W, (i // cols) * H))
    sheet.save("/tmp/smoke_pv.png"); print("ok")

"""담배 1인칭 연출 미리보기 v2 — 손 기준 틀 방식 (SmokeClient 와 같은 계산).
  손 자세 [px,py,pz, rx,ry,rz]: 주먹 가운데가 시점 공간 (px,py,pz)(블록), 방향 = RY·RX·RZ·C
  C(기본 방향) = 손가락이 위(+y), 손바닥이 화면 가운데(-x) 쪽, 손 앞(엄지 쪽 -z)이 나를 봄
  소품은 주먹 틀에서 G(소품별 위치·회전·크기)로 붙여 그림 (모델 가운데 8,8,8)
  왼손 = 오른손 자세를 좌우 거울 (Mx · H · Mx)
python3 preview2.py [틱들] [m] [side]   → /tmp/smoke_pv.png"""
import json, math, sys
import numpy as np
from PIL import Image, ImageDraw

RES = "/home/claude/encroach/src/main/resources/assets/encroach"
A = json.load(open(f"{RES}/smoke_anim.json", encoding="utf-8"))
PROPS = Image.open(f"{RES}/textures/item/smoke_props.png").convert("RGBA")
W, H = 480, 270
FOV = 70

def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def S(x, y=None, z=None): return np.diag([x, x if y is None else y, x if z is None else z, 1.0])
def RX(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]])
def RY(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]])
def RZ(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]])
MX = np.diag([-1.0, 1, 1, 1])
C = np.array([[-1, 0, 0, 0], [0, 1, 0, 0], [0, 0, -1, 0], [0, 0, 0, 1.0]])

def hand(k, f=1):
    """손 자세 → 주먹 틀 (시점 공간)"""
    Hm = T(k[0], k[1], k[2]) @ RY(k[4]) @ RX(k[3]) @ RZ(k[5]) @ C
    return Hm if f > 0 else MX @ Hm @ MX

# 소품 G: 주먹 틀에서 [x,y,z(픽셀/16), rx,ry,rz, 크기]  (오른손 기준, 왼손은 거울)
G = A["grip"]
CM = [1.0]                                       # 담배 쥐는 자리: 1 = 입에 댈 때, 0 = 들고 있을 때 (시간표 cm)
CIG = ("smoke_cig", "smoke_ember", "smoke_ash")
def gmat(name):
    if name.startswith(CIG):
        w = CM[0]; g = [a * w + b * (1 - w) for a, b in zip(G["smoke_cig"], G["cig_rest"])]
    else:
        key = next(k for k in sorted(G, key=len, reverse=True) if name.startswith(k))
        g = G[key]
    return T(g[0] / 16, g[1] / 16, g[2] / 16) @ RY(g[4]) @ RX(g[3]) @ RZ(g[5]) @ S(g[6])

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
            R = T(*o) @ {"x": RX, "y": RY, "z": RZ}[ax](ang) @ T(*(-o))
        out.append((fr, to, R, col[:3], e.get("shade", True)))
    return out

FACES = [((0, 1, 3, 2), 0), ((4, 6, 7, 5), 0), ((0, 4, 5, 1), 0), ((2, 3, 7, 6), 0), ((0, 2, 6, 4), 0), ((1, 5, 7, 3), 0)]
def corners(fr, to): return [np.array([fr[0] if i & 4 == 0 else to[0], fr[1] if i & 2 == 0 else to[1], fr[2] if i & 1 == 0 else to[2], 1.0]) for i in range(8)]
LDIR = np.array([0.3, 0.8, 0.5]) / np.linalg.norm([0.3, 0.8, 0.5])

class Scene:
    def __init__(s, view=np.eye(4)): s.polys = []; s.view = view
    def box(s, M, fr, to, col, shade=True):
        cs = [s.view @ M @ c for c in corners(fr, to)]
        for idx, _ in FACES:
            pts = [cs[i][:3] for i in idx]
            nn = np.cross(pts[1] - pts[0], pts[2] - pts[0]); cen = sum(pts) / 4
            light = 1.0
            if shade: light = 0.55 + 0.45 * abs(np.dot(nn / (np.linalg.norm(nn) + 1e-9), LDIR))
            s.polys.append((cen[2], pts, tuple(int(c * light) for c in col)))
    def model(s, M, name, f=1):
        M = M @ (gmat(name) if f > 0 else MX @ gmat(name) @ MX) @ T(-0.5, -0.5, -0.5)
        for fr, to, R, col, sh in model_boxes(name): s.box(M @ R, fr, to, col, sh)
    def render(s, label, bg=True):
        """깊이 버퍼로 그림 (면 번호 경계에 외곽선)"""
        th = math.tan(math.radians(FOV / 2))
        Z = np.full((H, W), -1e9); ID = np.full((H, W), -1, int); IMG = np.zeros((H, W, 3), np.uint8)
        IMG[:] = (120, 150, 190)
        if bg: IMG[int(H * 0.62):] = (96, 120, 70)
        for n, (z, pts, col) in enumerate(s.polys):
            if any(p[2] > -0.02 for p in pts): continue
            q = np.array([((p[0] / -p[2]) / (th * W / H) * W / 2 + W / 2, -(p[1] / -p[2]) / th * H / 2 + H / 2, 1 / p[2]) for p in pts])
            for tri in ((0, 1, 2), (0, 2, 3)):
                a, b, c = q[list(tri)]
                x0, x1 = int(max(0, min(a[0], b[0], c[0]))), int(min(W - 1, max(a[0], b[0], c[0]) + 1))
                y0, y1 = int(max(0, min(a[1], b[1], c[1]))), int(min(H - 1, max(a[1], b[1], c[1]) + 1))
                if x1 < x0 or y1 < y0: continue
                den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
                if abs(den) < 1e-9: continue
                X, Y = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
                w0 = ((b[1] - c[1]) * (X - c[0]) + (c[0] - b[0]) * (Y - c[1])) / den
                w1 = ((c[1] - a[1]) * (X - c[0]) + (a[0] - c[0]) * (Y - c[1])) / den
                w2 = 1 - w0 - w1
                m = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
                iz = w0 * a[2] + w1 * b[2] + w2 * c[2]          # 1/z (z<0) → 클수록 가까움... -1/|z|: 가까울수록 더 작음
                d = -1 / iz                                     # 거리(양수)
                sub = Z[y0:y1 + 1, x0:x1 + 1]
                upd = m & (-d > sub)
                sub[upd] = -d[upd]
                ID[y0:y1 + 1, x0:x1 + 1][upd] = n
                IMG[y0:y1 + 1, x0:x1 + 1][upd] = col
        e = np.zeros((H, W), bool)
        e[:, 1:] |= ID[:, 1:] != ID[:, :-1]; e[1:, :] |= ID[1:, :] != ID[:-1, :]
        e &= ID >= 0
        IMG[e] = (IMG[e] * 0.72).astype(np.uint8)
        im = Image.fromarray(IMG); d = ImageDraw.Draw(im)
        d.ellipse([W / 2 - 2, H / 2 - 2, W / 2 + 2, H / 2 + 2], outline=(255, 255, 255))
        d.text((6, 4), label, fill=(255, 255, 255))
        return im

SKIN, SLEEVE = (214, 168, 132), (70, 90, 110)
ELBOW_Y = -4.5                                     # 주먹 틀에서 팔꿈치 (px): 아래팔 = 팔꿈치 → 손끝(+1), 손과 한 몸
SHOULDER = (0.55, -0.8, 0.1)                       # 1인칭 어깨 (시점 공간, 오른손 기준 · 화면 밖)
def upper_frame(E, S, xref):
    """어깨 S → 팔꿈치 E 위팔 틀 (+y = 팔꿈치 쪽, 원점 = 어깨), 길이"""
    d = E - S; L = float(np.linalg.norm(d)); y = d / L
    x = xref - y * (xref @ y); x /= np.linalg.norm(x)
    M = np.eye(4); M[:3, :3] = np.column_stack([x, y, np.cross(x, y)]); M[:3, 3] = S
    return M, L
def draw_arm(sc, Hm, f=1, grip=None):
    """관절 팔 (요구 #174): 아래팔(팔꿈치 → 주먹, 손과 한 몸) + 위팔(어깨 → 팔꿈치). 주먹 틀 기준 손끝면 y=+1"""
    sc.box(Hm, (-2 / 16, (ELBOW_Y - 1) / 16, -2 / 16), (2 / 16, 1 / 16, 2 / 16), SKIN)                       # 아래팔 + 손
    E = (Hm @ np.array([0, ELBOW_Y / 16, 0, 1]))[:3]
    S = np.array([SHOULDER[0] * f, SHOULDER[1], SHOULDER[2]])
    U, L = upper_frame(E, S, Hm[:3, 0])
    sc.box(U, (-2.1 / 16, 0, -2.1 / 16), (2.1 / 16, L + 1.2 / 16, 2.1 / 16), SLEEVE)                            # 위팔 (소매)
    sc.box(U, (-1.9 / 16, L - 0.6 / 16, -1.9 / 16), (1.9 / 16, L + 1.4 / 16, 1.9 / 16), SKIN)                 # 팔꿈치

# ---------------------------------------------------------------- 시간표
def smooth(u): return u * u * (3 - 2 * u)
def kval(k):
    if isinstance(k[1], str): return A["poses"][k[1]]
    return k[1:]
def track(kf, t):
    if t <= kf[0][0]: return kval(kf[0])
    for a, b in zip(kf, kf[1:]):
        if t <= b[0]:
            u = smooth((t - a[0]) / max(1e-6, b[0] - a[0]))
            x, y = kval(a), kval(b)
            return [p + (q - p) * u for p, q in zip(x, y)]
    return kval(kf[-1])
def step(kf, t):
    v = kf[0][1]
    for k in kf:
        if t >= k[0]: v = k[1]
    return v

def state(t, puffs, match, k=0):
    I = dict(A["match" if match else "lighter"])
    rs = I.get("restrike") if match else None
    if rs and k:                                                    # 헛긋기 k번 끼워 넣기
        at, rl = rs["at"], rs["len"]
        if at <= t < at + k * rl:
            st = state(at, puffs, match, 0); st["R"] = track(rs["R"], (t - at) % rl); st["lt"] = t; st["loop"] = True; st["gt"] = at
            return st
        if t >= at + k * rl: t -= k * rl
        I["len"] = I["len"]
    P, O = A["puff"], A["outro"]
    st = {}
    if t < I["len"]:
        CM[0] = track(I["cm"], t)[0]
        st.update(ph="intro", lt=t, gt=t, RI=I["Ritem"], LI=I["Litem"], R=track(I["R"], t), L=track(I["L"], t), Ri=step(I["Ritem"], t), Li=step(I["Litem"], t), cig=step(I["cig"], t), lit=t >= I["lit"], burn=0)
    elif t < I["len"] + P["len"] * puffs:
        lt = (t - I["len"]) % P["len"]
        CM[0] = track(P["cm"], lt)[0]
        st.update(ph="puff", lt=lt, gt=lt, RI=[[0, "cig"]], LI=[[0, "none"]], R=track(P["R"], lt), L=A["poses"]["OFF"], Ri="cig", Li="none", cig="R", lit=True, burn=(t - I["len"]) / (P["len"] * puffs))
    else:
        lt = t - I["len"] - P["len"] * puffs
        held = lt < O["release"]
        CM[0] = 0.0
        st.update(ph="outro", lt=lt, gt=lt, RI=[[0, "cig"], [O["release"], "open"]], LI=[[0, "none"]], R=track(O["R"], lt), L=A["poses"]["OFF"], Ri="cig" if held else "none", Li="none", cig="R" if held else "none", lit=True, burn=1)
    st["I"] = I
    return st

def frame(t, puffs=3, match=False, view=np.eye(4), k=0, sc=None):
    st = state(t, puffs, match, k); I = st["I"]
    sc = sc or Scene(view)
    if view is not None and not np.allclose(view, np.eye(4)):                          # 밖에서 볼 때: 머리(눈 = 원점) 표시
        sc.box(np.eye(4), (-0.25, -0.3, -0.25), (0.25, 0.2, 0.25), (190, 150, 120))
    L = min(4, int(st["burn"] * 4.999)) if st["lit"] else 0
    def cig(Mh, f=1):
        sc.model(Mh, f"smoke_cig_{L}", f)
        if st["lit"]: sc.model(Mh, f"smoke_ember_{L}", f); sc.model(Mh, f"smoke_ash_{L}", f)
    for f, k, itm, ev in ((1, st["R"], st["Ri"], st["RI"]), (-1, st["L"], st["Li"], st["LI"])):
        if k[1] < -1.2: continue
        Hm = hand(k, f)
        draw_arm(sc, Hm, f)
        tt = st["lt"]
        if itm == "pack":
            sc.model(Hm, "smoke_pack", f)
            if st["cig"] == "pack": sc.model(Hm, f"smoke_packcig_{min(2, int(track(I['out'], tt)[0]))}", f)
        elif itm == "lighter":
            sc.model(Hm, "smoke_lighter_open" if track(I["lid"], tt)[0] > 0.5 else "smoke_lighter", f)
            if track(I["flame"], tt)[0] > 0.5: sc.model(Hm, "smoke_flame", f)
        elif itm in ("match", "match_burnt"):
            sc.model(Hm, "smoke_" + itm, f)
            if itm == "match" and track(I["flame"], tt)[0] > 0.5: sc.model(Hm, "smoke_match_flame", f)
        elif itm == "matchbox":
            sc.model(Hm, "smoke_matchbox", f)
            sc.model(Hm, f"smoke_tray_{min(2, int(track(I['tray'], tt)[0] + 0.5))}", f)
        elif itm == "cig":
            cig(Hm, f)
    if st["cig"] == "mouth":
        CM[0] = 1.0
        cig(hand(A["poses"]["MOUTH_CIG"]), 1)
    return sc.render(f"t={t} {st['ph']}:{st['lt']:.0f} R={st['Ri']} L={st['Li']} cig={st['cig']}")

def anchor(name, p, f=1):
    """소품 모델 점 p(픽셀, 0~16) → 주먹 틀 좌표"""
    g = gmat(name) if f > 0 else MX @ gmat(name) @ MX
    v = g @ T(-0.5, -0.5, -0.5) @ np.array([p[0] / 16, p[1] / 16, p[2] / 16, 1])
    return v[:3]
def solve(target, rot, name, p, f=1):
    """자세 회전 rot 에서 소품 점 p 가 시점 좌표 target 에 오도록 주먹 위치 계산"""
    Hm = hand([0, 0, 0, *rot], f)
    a = Hm @ np.array([*anchor(name, p, f), 1])
    return [round(float(x), 4) for x in np.array(target) - a[:3]] + list(rot)
def screen(v):
    th = math.tan(math.radians(FOV / 2))
    return (round((v[0] / -v[2]) / (th * W / H) * W / 2 + W / 2), round(-(v[1] / -v[2]) / th * H / 2 + H / 2), round(-v[2], 3))

if __name__ == "__main__":
    args = sys.argv[1:]
    match = "m" in args; side = "side" in args; front = "front" in args
    args = [a for a in args if a not in ("m", "side", "front") and not a.startswith("k")]
    I = A["match" if match else "lighter"]
    ticks = [int(x) for x in args] or list(range(0, I["len"] + 20, 8))
    view = (T(0, 0, -0.6) @ RY(-70) @ T(0, 0, 0.6)) if side else (T(0, 0.15, -1.9) @ RY(150) @ T(0, 0.3, 0)) if front else np.eye(4)
    K = int(next((a[1:] for a in sys.argv[1:] if a.startswith("k")), "0") or 0)
    ims = [frame(t, 3, match, view, K) for t in ticks]
    cols = 4; rows = (len(ims) + cols - 1) // cols
    sheet = Image.new("RGB", (W * cols, H * rows))
    for i, im in enumerate(ims): sheet.paste(im, ((i % cols) * W, (i // cols) * H))
    sheet.save("/tmp/smoke_pv.png"); print("ok", len(ims))

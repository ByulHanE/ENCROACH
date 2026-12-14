"""치장 도구 (12/7) — 상자 모델 + 그림 만들기 · 의상(플레이어 스킨 배치) 칠하기 · 미리보기(정면 · 옆 · 뒤 3면도) 렌더러.
 좌표는 바닐라 플레이어 부위 기준 px (CosmeticClient 주석 참고). 그림 방향은 마크 상자 UV 그대로:
   윗면 (u+d, v) w×d · 아랫면 (u+d+w, v) · 오른쪽(−x, 플레이어 오른쪽) (u, v+d) d×h · 앞(−z) (u+d, v+d) w×h · 왼쪽(+x) (u+d+w, v+d) · 뒤(+z) (u+2d+w, v+d)
"""
import json, math, os
import numpy as np
from PIL import Image

RES = "/home/claude/encroach/src/main/resources/assets/encroach"

def C(h, a=255):
    h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)
def dk(c, k=.2): return (int(c[0] * (1 - k)), int(c[1] * (1 - k)), int(c[2] * (1 - k)), c[3])
def lt(c, k=.2): return (int(c[0] + (255 - c[0]) * k), int(c[1] + (255 - c[1]) * k), int(c[2] + (255 - c[2]) * k), c[3])
CLEAR = (0, 0, 0, 0)

# ───────────────────────────────────────────── 그림 (영역 붙여 칠하기)
HD_SC = 4                                                            # 치장 그림 해상도: 1칸 = 4×4 (12/8 · 47 HD)
class Tex:
    """그림. sc = 한 칸(px)을 몇×몇으로 그릴지 — 좌표는 늘 칸 단위, 저장은 sc 배 해상도 (마크 UV 는 비율이라 그대로 맞음)"""
    def __init__(s, w=64, h=64, sc=1): s.w, s.h, s.sc = w, h, sc; s.a = np.zeros((h * sc, w * sc, 4), np.uint8)
    def px(s, x, y, c):
        x, y = int(x), int(y)
        if 0 <= x < s.w and 0 <= y < s.h: s.a[y * s.sc:(y + 1) * s.sc, x * s.sc:(x + 1) * s.sc] = c
    def rect(s, x, y, w, h, c):
        x0, y0, x1, y1 = max(0, int(x)), max(0, int(y)), min(s.w, int(x + w)), min(s.h, int(y + h))
        if x1 > x0 and y1 > y0: s.a[y0 * s.sc:y1 * s.sc, x0 * s.sc:x1 * s.sc] = c
    def save(s, path):
        os.makedirs(os.path.dirname(path), exist_ok=True); Image.fromarray(s.a, "RGBA").save(path)
    def img(s): return Image.fromarray(s.a, "RGBA")

def faces(u, v, w, h, d):
    """상자 UV 의 면 → (x, y, 너비, 높이)"""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}

class Face:
    """한 면에 칠하기 — 좌표는 면 안 (0,0 = 위 왼쪽, 보는 사람 기준)"""
    def __init__(s, T, rect): s.T = T; s.x, s.y, s.w, s.h = rect
    def fill(s, c): s.T.rect(s.x, s.y, s.w, s.h, c)
    def rect(s, x, y, w, h, c):
        for yy in range(max(0, int(y)), min(s.h, int(y + h))):
            for xx in range(max(0, int(x)), min(s.w, int(x + w))): s.T.px(s.x + xx, s.y + yy, c)
    def px(s, x, y, c):
        if 0 <= x < s.w and 0 <= y < s.h: s.T.px(s.x + x, s.y + y, c)
    def row(s, y, c): s.rect(0, y, s.w, 1, c)
    def col(s, x, c): s.rect(x, 0, 1, s.h, c)
    def hpx(s, hx, hy, c):
        """HD 한 점 (면 안 HD 좌표 — 한 칸 = sc 점)"""
        sc = s.T.sc; hx, hy = int(hx), int(hy)
        if 0 <= hx < s.w * sc and 0 <= hy < s.h * sc: s.T.a[s.y * sc + hy, s.x * sc + hx] = c
    def spr(s, hx, hy, pat, cols):
        """HD 작은 그림 (하트 · 별 · 반짝이): pat 줄 문자열, 숫자 = cols 번호 (0 = 빈칸)"""
        for j, row in enumerate(pat):
            for i, ch in enumerate(row):
                if ch not in "0 .": s.hpx(hx + i, hy + j, cols[int(ch) - 1])
    def hgrad(s, c0, c1, vertical=True):
        """HD 부드러운 그라데이션 채우기"""
        sc = s.T.sc; H, W = s.h * sc, s.w * sc
        for j in range(H):
            for i in range(W):
                t = j / max(1, H - 1) if vertical else i / max(1, W - 1)
                s.hpx(i, j, tuple(int(c0[k] + (c1[k] - c0[k]) * t) for k in range(4)))
HEART = ["01010", "12121", "11111", "01110", "00100"]
HEART_S = ["0101", "1111", "0110"]
STAR = ["00100", "00100", "11111", "01110", "01010"]
SPARK = ["010", "121", "010"]

class Box:
    """상자 하나의 면들"""
    def __init__(s, T, u, v, w, h, d): s.T = T; s.dim = (w, h, d); s.f = {k: Face(T, r) for k, r in faces(u, v, w, h, d).items()}
    def __getitem__(s, k): return s.f[k]
    def all(s, c, top=None, bottom=None):
        for k, f in s.f.items(): f.fill(top if k == "top" and top else bottom if k == "bottom" and bottom else c)
    def sides(s): return [s.f[k] for k in ("right", "front", "left", "back")]
    def band(s, y, h, c):
        """옆 네 면을 가로로 두르는 띠"""
        for f in s.sides(): f.rect(0, y, f.w, h, c)
    def shade(s, k=0.12):
        """아래로 갈수록 살짝 어둡게 (옆면)"""
        sc = s.T.sc
        for f in s.sides():
            R = s.T.a[f.y * sc:(f.y + f.h) * sc, f.x * sc:(f.x + f.w) * sc]
            if R.size == 0: continue
            g = 1 - k * np.linspace(0, 1, R.shape[0])[:, None]
            R[..., :3] = (R[..., :3] * g[..., None]).clip(0, 255).astype(np.uint8)

# ───────────────────────────────────────────── 치장 (부위 상자 모델)
BONE_ORIGIN = {"head": (0, 0, 0), "body": (0, 0, 0), "waist": (0, 6, 0), "right_arm": (-5, 2, 0), "right_forearm": (-5, 6, 0),
               "left_arm": (5, 2, 0), "left_forearm": (5, 6, 0), "right_leg": (-1.9, 12, 0), "right_shin": (-1.9, 18, 0),
               "left_leg": (1.9, 12, 0), "left_shin": (1.9, 18, 0)}

class Cos:
    def __init__(s, id, w=64, h=64):
        s.id = id; s.T = Tex(w, h, HD_SC); s.cubes = []; s.cx = s.cy = s.rowh = 0; s.outfit = None; s.translucent = False; s.covers = []; s.groups = []
        s.faces = []; s.outfit_mat = "cloth"; s.round = False
    def alloc(s, w, h, d):
        W, H = int(math.ceil(2 * d + 2 * w)), int(math.ceil(d + h))
        if s.cx + W > s.T.w: s.cx = 0; s.cy += s.rowh; s.rowh = 0
        u, v = s.cx, s.cy
        s.cx += W; s.rowh = max(s.rowh, H)
        assert s.cy + H <= s.T.h, f"{s.id}: 그림 칸 모자람"
        return u, v
    def group(s, name, bone, pivot, rot=None, parent=None, **anim):
        """움직이는 묶음 (12/8 · 47): pivot 은 뼈 기준 절대 좌표, 부모를 주면 사슬. anim = spring{…} · hang · wiggle · breathe · scale · twitch · blink (CosmeticAnim 참고)"""
        g = {"name": name, "bone": bone, "pivot": list(pivot)}
        if rot: g["rot"] = list(rot)
        if parent: g["parent"] = parent
        if anim: g["anim"] = anim
        s.groups.append(g); return name
    def gdef(s, name): return next(g for g in s.groups if g["name"] == name)
    def cube(s, bone, frm, size, inflate=0.0, pivot=None, rot=None, group=None, glow=None, mat="cloth", rnd=None):
        # 그림 칸은 정수 크기여야 마크 UV 와 맞음 → 소수 크기는 올림한 상자를 축마다 줄여(grow < 0) 같은 크기로 (12/8 · 47)
        frm, grow, isize = list(frm), [0.0, 0.0, 0.0], []
        for i, dd in enumerate(size):
            n = math.ceil(dd - 1e-6) if dd > 0 else 0
            if n != dd: g = (dd - n) / 2; grow[i] = round(g, 4); frm[i] = round(frm[i] + g, 4)
            isize.append(n)
        w, h, d = isize
        u, v = s.alloc(w, h, d)
        if group: bone = s.gdef(group)["bone"]
        c = {"bone": bone, "from": frm, "size": isize, "uv": [u, v]}
        if any(grow): c["grow"] = grow
        if inflate: c["inflate"] = inflate
        if rot: c["pivot"] = list(pivot); c["rot"] = list(rot)
        if group: c["group"] = group
        if glow is not None: c["glow"] = glow
        bx = Box(s.T, u, v, int(w), int(h), int(d))
        s.faces.append((bx, None if glow is not None else mat, s.round if rnd is None else rnd))
        s.cubes.append(c)
        return bx
    def save(s):
        hd_finish_cos(s)
        j = {}
        if s.cubes:
            s.T.save(f"{RES}/textures/cosmetic/{s.id}.png")
            j.update({"texture": f"encroach:textures/cosmetic/{s.id}.png", "w": s.T.w, "h": s.T.h, "cubes": s.cubes})
            if s.translucent: j["translucent"] = True
            if s.groups: j["groups"] = s.groups
        if s.covers: j["covers"] = list(s.covers)
        if s.outfit is not None:
            s.outfit.save(f"{RES}/textures/cosmetic/{s.id}_outfit.png")
            j["outfit"] = f"encroach:textures/cosmetic/{s.id}_outfit.png"
        os.makedirs(f"{RES}/cosmetic", exist_ok=True)
        json.dump(j, open(f"{RES}/cosmetic/{s.id}.json", "w"), indent=1)

# ───────────────────────────────────────────── 플레이어 스킨 배치 (의상)
SKIN = {"head": (0, 0, 8, 8, 8), "hat": (32, 0, 8, 8, 8), "body": (16, 16, 8, 12, 4), "jacket": (16, 32, 8, 12, 4),
        "rarm": (40, 16, 4, 12, 4), "rsleeve": (40, 32, 4, 12, 4), "larm": (32, 48, 4, 12, 4), "lsleeve": (48, 48, 4, 12, 4),
        "rleg": (0, 16, 4, 12, 4), "rpants": (0, 32, 4, 12, 4), "lleg": (16, 48, 4, 12, 4), "lpants": (0, 48, 4, 12, 4)}
def part(T, name): return Box(T, *SKIN[name])

# ───────────────────────────────────────────── 미리보기 렌더러 (직교 3면도, z-버퍼)
# 플레이어 쉬는 자세 상자 (세계 px): 머리 · 몸 · 팔 · 다리
REST = {"head": (-4, -8, -4, 8, 8, 8), "body": (-4, 0, -2, 8, 12, 4), "rarm": (-8, 0, -2, 4, 12, 4), "larm": (4, 0, -2, 4, 12, 4),
        "rleg": (-3.9, 12, -2, 4, 12, 4), "lleg": (-0.1, 12, -2, 4, 12, 4)}
OUTER = {"head": "hat", "body": "jacket", "rarm": "rsleeve", "larm": "lsleeve", "rleg": "rpants", "lleg": "lpants"}

class View:
    def __init__(s, kind, S=6, W=34, H=48, ox=17, oy=19):
        s.kind, s.S = kind, S
        s.img = np.zeros((H * S, W * S, 4), np.uint8); s.z = np.full((H * S, W * S), 1e9)
        s.ox, s.oy = ox, oy
    def box(s, tex, x0, y0, z0, w, h, d, uv, uvdim=None, inf=0.0, sc=1):
        """세계 상자(x0..x0+w …) + 그림(tex np 배열, uv = (u, v), uvdim = 그림 크기 w,h,d)"""
        tw, th, td = uvdim or (w, h, d)
        X0, X1, Y0, Y1, Z0, Z1 = x0 - inf, x0 + w + inf, y0 - inf, y0 + h + inf, z0 - inf, z0 + d + inf
        F = faces(uv[0], uv[1], tw, th, td)
        if s.kind == "front":
            r, (sx0, sx1), depth = F["front"], (X0, X1), Z0
            mapu = lambda t: t                                     # 화면 왼쪽 = 그림 왼쪽
        elif s.kind == "back":
            r, (sx0, sx1), depth = F["back"], (-X1, -X0), -Z1
            mapu = lambda t: t
        else:                                                      # 오른쪽 옆에서 (앞이 오른쪽)
            r, (sx0, sx1), depth = F["right"], (-Z1, -Z0), X0
            mapu = lambda t: t
        fx, fy, fw, fh = r
        if fw <= 0 or fh <= 0: return
        S = s.S
        px0, px1 = int(round((sx0 + s.ox) * S)), int(round((sx1 + s.ox) * S))
        py0, py1 = int(round((Y0 + s.oy) * S)), int(round((Y1 + s.oy) * S))
        for py in range(max(0, py0), min(s.img.shape[0], py1)):
            ty = fy * sc + min(fh * sc - 1, int((py - py0) / max(1, py1 - py0) * fh * sc))
            for pxx in range(max(0, px0), min(s.img.shape[1], px1)):
                tx = fx * sc + min(fw * sc - 1, int(mapu((pxx - px0) / max(1, px1 - px0)) * fw * sc))
                if not (0 <= ty < tex.shape[0] and 0 <= tx < tex.shape[1]): continue
                c = tex[ty, tx]
                if c[3] < 10 or depth >= s.z[py, pxx]: continue
                if c[3] < 250:                                    # 반투명 (렌즈 등): 섞기, 깊이는 안 씀
                    a = c[3] / 255; s.img[py, pxx, :3] = (s.img[py, pxx, :3] * (1 - a) + c[:3] * a).astype(np.uint8); s.img[py, pxx, 3] = 255
                    continue
                s.img[py, pxx] = c; s.z[py, pxx] = depth
    def shade(s):
        """옆 보기는 살짝 어둡게 (마크 빛 방향 느낌)"""
        if s.kind == "side": s.img[..., :3] = (s.img[..., :3] * 0.86).astype(np.uint8)
    def image(s): return Image.fromarray(s.img, "RGBA")

def mannequin_skin():
    """미리보기 인형 스킨 (실존 캐릭터 아님): 살구색 몸 · 갈색 머리 · 회색 속옷"""
    T = Tex(64, 64)
    SK, SKD, HAIR, UND = C("e0b48c"), C("c8966c"), C("4a3020"), C("6a6e74")
    for n in ("head", "body", "rarm", "larm", "rleg", "lleg"): part(T, n).all(SK, top=lt(SK, .05))
    h = part(T, "head")
    h["top"].fill(HAIR); h["back"].fill(HAIR); h["right"].rect(0, 0, 8, 4, HAIR); h["left"].rect(0, 0, 8, 4, HAIR); h["front"].rect(0, 0, 8, 2, HAIR)
    h["right"].rect(0, 4, 2, 2, HAIR); h["left"].rect(6, 4, 2, 2, HAIR)
    f = h["front"]; f.px(2, 4, C("ffffff")); f.px(3, 4, C("3a5a8a")); f.px(4, 4, C("3a5a8a")); f.px(5, 4, C("ffffff"))
    f.rect(3, 6, 2, 1, C("b06a5a")); f.px(1, 5, SKD); f.px(6, 5, SKD)
    b = part(T, "body"); b.band(0, 7, UND); b.band(8, 4, dk(UND, .2))
    for n in ("rleg", "lleg"): part(T, n).band(0, 4, dk(UND, .2)); part(T, n).band(11, 1, C("3a3a3e")); part(T, n)["bottom"].fill(C("3a3a3e"))
    for n in ("rarm", "larm"): part(T, n).band(0, 2, UND)
    return T

REST_SLIM = dict(REST, rarm=(-7, 0, -2, 3, 12, 4), larm=(4, 0, -2, 3, 12, 4))
def female_skin():
    """미리보기 인형 (여성, 가는 팔 · 긴 머리) — 실존 캐릭터 아님"""
    T = Tex(64, 64)
    SK, HAIR, HD = C("ecc4a0"), C("5a3424"), C("44261a")
    for n in ("head", "body"): part(T, n).all(SK)
    for (u, v) in ((40, 16), (32, 48)): Box(T, u, v, 3, 12, 4).all(SK)
    for n in ("rleg", "lleg"): part(T, n).all(SK)
    h = part(T, "head")
    h["top"].fill(HAIR); h["back"].fill(HAIR); h["right"].fill(HAIR); h["left"].fill(HAIR); h["front"].rect(0, 0, 8, 2, HAIR)
    h["right"].rect(0, 5, 2, 3, SK); h["left"].rect(6, 5, 2, 3, SK)
    f = h["front"]; f.px(0, 2, HAIR); f.px(7, 2, HAIR); f.rect(0, 3, 1, 5, HAIR); f.rect(7, 3, 1, 5, HAIR)
    f.px(2, 4, C("ffffff")); f.px(3, 4, C("4a6a3a")); f.px(4, 4, C("4a6a3a")); f.px(5, 4, C("ffffff"))
    f.px(2, 3, HD); f.px(5, 3, HD); f.rect(3, 6, 2, 1, C("c86a6a"))
    hat = part(T, "hat"); hat["back"].fill(HAIR); hat["back"].row(7, HD)                    # 등 뒤로 내린 머리 (겉층)
    b = part(T, "body"); b["back"].rect(1, 0, 6, 5, HAIR)
    return T

def render_player(cos_list, kind, S=6, skin=None, slim=False):
    """인형 + 의상 + 치장 상자들을 한 방향에서"""
    V = View(kind, S)
    sk = (skin or (female_skin() if slim else mannequin_skin())).a
    rest = REST_SLIM if slim else REST
    for n, (x, y, z, w, h, d) in rest.items(): V.box(sk, x, y, z, w, h, d, SKIN[n][:2])
    if slim: V.box(sk, -4, -8, -4, 8, 8, 8, SKIN["hat"][:2], inf=0.5)
    for c in cos_list:
        if c.outfit is not None:
            ot = c.outfit.a
            for n, (x, y, z, w, h, d) in REST.items():
                if n == "head": continue
                V.box(ot, x, y, z, w, h, d, SKIN[n][:2], inf=0.32, sc=c.outfit.sc)
                V.box(ot, x, y, z, w, h, d, SKIN[OUTER[n]][:2], inf=0.62, sc=c.outfit.sc)
        for cb in c.cubes:
            if "rot" in cb: continue                               # 돌린 상자는 아래에서
            ox, oy, oz = BONE_ORIGIN[cb["bone"]]
            (x, y, z), (w, h, d) = cb["from"], cb["size"]
            gx, gy, gz = cb.get("grow", (0, 0, 0))
            V.box(c.T.a, x + ox - gx, y + oy - gy, z + oz - gz, w + 2 * gx, h + 2 * gy, d + 2 * gz, cb["uv"], (int(w), int(h), int(d)), cb.get("inflate", 0), sc=c.T.sc)
        for cb in c.cubes:                                         # 돌린 상자: 모서리 8점을 돌려 감싸는 상자로 근사 (미리보기 전용)
            if "rot" not in cb: continue
            ox, oy, oz = BONE_ORIGIN[cb["bone"]]
            draw_rotated(V, c.T.a, cb, (ox, oy, oz), c.T.sc)
    V.shade()
    return V.image()

def draw_rotated(V, tex, cb, origin, sc=1):
    """돌린 상자: 작은 점들로 찍어서 그림 (미리보기용 — 앞면 그림 한 장을 돌려 찍음)"""
    (x, y, z), (w, h, d) = cb["from"], cb["size"]
    pv, rt = cb["pivot"], [math.radians(a) for a in cb["rot"]]
    F = faces(cb["uv"][0], cb["uv"][1], int(w), int(h), int(d))
    inf = cb.get("inflate", 0); gx, gy, gz = cb.get("grow", (0, 0, 0))
    def R(p):
        px_, py_, pz_ = p[0] - pv[0], p[1] - pv[1], p[2] - pv[2]
        # 마크 ModelPart: rotationZYX → 점에는 X 먼저, 그다음 Y, Z
        cx, sx = math.cos(rt[0]), math.sin(rt[0]); py_, pz_ = py_ * cx - pz_ * sx, py_ * sx + pz_ * cx
        cy, sy = math.cos(rt[1]), math.sin(rt[1]); px_, pz_ = px_ * cy + pz_ * sy, -px_ * sy + pz_ * cy
        cz, sz = math.cos(rt[2]), math.sin(rt[2]); px_, py_ = px_ * cz - py_ * sz, px_ * sz + py_ * cz
        return px_ + pv[0] + origin[0], py_ + pv[1] + origin[1], pz_ + pv[2] + origin[2]
    S = V.S; steps = 4 * sc
    for face, (fx, fy, fw, fh) in F.items():
        if fw <= 0 or fh <= 0: continue
        for ty in range(fh * steps):
            for tx in range(fw * steps):
                a, b = (tx + .5) / (fw * steps), (ty + .5) / (fh * steps)
                X0, X1, Y0, Y1, Z0, Z1 = x - inf - gx, x + w + inf + gx, y - inf - gy, y + h + inf + gy, z - inf - gz, z + d + inf + gz
                if face == "front": p = (X0 + a * (X1 - X0), Y0 + b * (Y1 - Y0), Z0)
                elif face == "back": p = (X1 - a * (X1 - X0), Y0 + b * (Y1 - Y0), Z1)
                elif face == "right": p = (X0, Y0 + b * (Y1 - Y0), Z1 - a * (Z1 - Z0))
                elif face == "left": p = (X1, Y0 + b * (Y1 - Y0), Z0 + a * (Z1 - Z0))
                elif face == "top": p = (X0 + a * (X1 - X0), Y0, Z1 - b * (Z1 - Z0))
                else: p = (X0 + a * (X1 - X0), Y1, Z0 + b * (Z1 - Z0))
                c = tex[fy * sc + int(b * fh * sc), fx * sc + int(a * fw * sc)]
                if c[3] < 10: continue
                X, Y, Z = R(p)
                if V.kind == "front": sx_, dep = X, Z
                elif V.kind == "back": sx_, dep = -X, -Z
                else: sx_, dep = -Z, X
                pxx, pyy = int((sx_ + V.ox) * S), int((Y + V.oy) * S)
                for yy in range(pyy - 1, pyy + 2):
                    for xx in range(pxx - 1, pxx + 2):
                        if 0 <= yy < V.img.shape[0] and 0 <= xx < V.img.shape[1] and dep - 0.01 < V.z[yy, xx]:
                            V.img[yy, xx] = c; V.z[yy, xx] = dep - 0.01


# ───────────────────────────────────────────── 움직임 미리보기 (12/8 · 47) — CosmeticAnim.java 와 같은 식을 파이썬으로 흉내
def _rot(p, deg):
    rx, ry, rz = [math.radians(a) for a in deg]
    x, y, z = p
    c, s_ = math.cos(rx), math.sin(rx); y, z = y * c - z * s_, y * s_ + z * c
    c, s_ = math.cos(ry), math.sin(ry); x, z = x * c + z * s_, -x * s_ + z * c
    c, s_ = math.cos(rz), math.sin(rz); x, y = x * c - y * s_, x * s_ + y * c
    return x, y, z

class AnimSim:
    """걷는 인형 흉내: 앞으로 걸으며(속도 0.16칸/틱) 가끔 돌고 멈춤 — 묶음별 각도 · 크기 · 보임"""
    def __init__(s, c, seed=7):
        s.c = c; s.springs = {}; s.t = 0; s.walk = 0.0; s.walkAmt = 0.0; s.fwd = s.side = s.up = s.turn = 0.0
    def motion(s, t):
        cyc = t % 120
        moving = cyc < 80
        tgt = 0.16 if moving else 0.0
        s.fwd += (tgt - s.fwd) * 0.5
        s.walkAmt += ((0.9 if moving else 0) - s.walkAmt) * 0.4
        s.walk += 0.9 * s.walkAmt
        s.turn += ((6.0 if 40 <= cyc < 52 else 0) - s.turn) * 0.4
        s.up = 0.12 if cyc in (60, 61) else (-0.1 if cyc in (66, 67) else 0)
    def step(s):
        s.motion(s.t)
        for g in s.c.groups:
            a = g.get("anim", {})
            if "spring" not in a: continue
            sp = a["spring"]; st = s.springs.setdefault(g["name"], [0, 0, 0, 0, 0, 0])
            mx, k, d = sp.get("max", 70), sp.get("k", 0.28), sp.get("d", 0.32)
            bob = math.sin(s.walk * 0.6662 * 2) * s.walkAmt
            tx = s.fwd * sp.get("fwd", 0) + s.up * sp.get("up", 0) + bob * sp.get("walk", 0) + abs(s.fwd) * sp.get("speed", 0)
            tz = s.side * sp.get("side", 0) + s.turn * sp.get("turn", 0) + math.cos(s.walk * 0.6662) * s.walkAmt * sp.get("sway", 0)
            ty = s.turn * sp.get("turnY", 0)
            for i, tg in enumerate((tx, ty, tz)):
                tg = max(-mx, min(mx, tg))
                st[3 + i] += k * (tg - st[i]) - d * st[3 + i]; st[i] += st[3 + i]
        s.t += 1
    def pose(s, g):
        a = g.get("anim", {}); t = s.t
        r = list(g.get("rot", [0, 0, 0])); sc = [1, 1, 1]; vis = True
        st = s.springs.get(g["name"])
        if st: r = [r[0] + st[0], r[1] + st[1], r[2] + st[2]]
        if "wiggle" in a:
            w = a["wiggle"]; sp_ = w[3]; ph = w[4] if len(w) > 4 else 0
            r[0] += w[0] * math.sin(t * sp_ + ph); r[1] += w[1] * math.sin(t * sp_ * 0.73 + ph + 1.3); r[2] += w[2] * math.cos(t * sp_ * 0.91 + ph)
        if "twitch" in a:
            w = a["twitch"]; per = w[3] * 20; ln = w[4]; x = (t + (hash(g["name"]) % 37)) % per
            if x < ln: k = math.sin(x / ln * math.pi); r = [r[0] + w[0] * k, r[1] + w[1] * k, r[2] + w[2] * k]
        if "breathe" in a:
            w = a["breathe"]; k = w[0] * math.sin(t * w[1] + (w[2] if len(w) > 2 else 0)); ax = a.get("scale", [1, 1, 1])
            sc = [1 + k * ax[0], 1 + k * ax[1], 1 + k * ax[2]]
        if "blink" in a:
            w = a["blink"]; per = w[0] * 20; ph = (w[2] if len(w) > 2 else 0) * 20
            if (t + ph) % per < w[1]: vis = False
        if "lid" in a:
            w = a["lid"]; per = w[0] * 20; ph = (w[2] if len(w) > 2 else 0) * 20
            vis = (t + ph) % per < w[1]
        return r, sc, vis
    def glow(s, spec):
        t = s.t; v = spec.get("base", 1.0)
        if "pulse" in spec: a = spec["pulse"]; v += a[0] * math.sin(t * a[1] + (a[2] if len(a) > 2 else 0))
        if "flash" in spec:
            a = spec["flash"]; per, ln, ph = a[0] * 20, a[1] * 20, (a[2] if len(a) > 2 else 0) * 20
            x = (t - ph) % per; v += math.sin(x / ln * math.pi) * (a[3] if len(a) > 3 else 1) if x < ln else 0
        if "blink" in spec:
            a = spec["blink"]; per = a[0] * 20; ph = (a[2] if len(a) > 2 else 0) * 20
            if (t + ph) % per < a[1]: v = 0
        return max(0, min(1, v))

def cube_transform(c, cb, sim=None):
    """상자 점 → 뼈 기준 좌표 변환 함수 (묶음 사슬 · 예전 돌림) 와 보임 여부"""
    chain = []
    g = cb.get("group")
    vis = True
    while g:
        gd = c.gdef(g)
        if sim: r, sc, v = sim.pose(gd)
        else: r, sc, v = gd.get("rot", [0, 0, 0]), [1, 1, 1], True
        vis &= v
        chain.append((gd["pivot"], r, sc))
        g = gd.get("parent")
    own = (cb["pivot"], cb["rot"]) if "rot" in cb else None
    def T(p):
        if own:
            pv = own[0]; q = _rot((p[0] - pv[0], p[1] - pv[1], p[2] - pv[2]), own[1]); p = (q[0] + pv[0], q[1] + pv[1], q[2] + pv[2])
        for pv, r, sc in chain:
            q = ((p[0] - pv[0]) * sc[0], (p[1] - pv[1]) * sc[1], (p[2] - pv[2]) * sc[2])
            q = _rot(q, r); p = (q[0] + pv[0], q[1] + pv[1], q[2] + pv[2])
        return p
    return T, vis, bool(own or chain)

def splat(V, tex, cb, origin, T, add=0.0, sc=1):
    """변환된 상자를 점으로 찍어 그림 (add > 0 이면 빛을 더함 — 발광)"""
    (x, y, z), (w, h, d) = cb["from"], cb["size"]
    F = faces(cb["uv"][0], cb["uv"][1], int(w), int(h), int(d))
    inf = cb.get("inflate", 0); S = V.S; steps = 3 * sc
    gx, gy, gz = cb.get("grow", (0, 0, 0))
    X0, X1, Y0, Y1, Z0, Z1 = x - inf - gx, x + w + inf + gx, y - inf - gy, y + h + inf + gy, z - inf - gz, z + d + inf + gz
    for face, (fx, fy, fw, fh) in F.items():
        if fw <= 0 or fh <= 0: continue
        for ty in range(fh * steps):
            for tx in range(fw * steps):
                a, b = (tx + .5) / (fw * steps), (ty + .5) / (fh * steps)
                if face == "front": p = (X0 + a * (X1 - X0), Y0 + b * (Y1 - Y0), Z0)
                elif face == "back": p = (X1 - a * (X1 - X0), Y0 + b * (Y1 - Y0), Z1)
                elif face == "right": p = (X0, Y0 + b * (Y1 - Y0), Z1 - a * (Z1 - Z0))
                elif face == "left": p = (X1, Y0 + b * (Y1 - Y0), Z0 + a * (Z1 - Z0))
                elif face == "top": p = (X0 + a * (X1 - X0), Y0, Z1 - b * (Z1 - Z0))
                else: p = (X0 + a * (X1 - X0), Y1, Z0 + b * (Z1 - Z0))
                col = tex[fy * sc + int(b * fh * sc), fx * sc + int(a * fw * sc)]
                if col[3] < 10: continue
                X, Y, Z = T(p); X += origin[0]; Y += origin[1]; Z += origin[2]
                if V.kind == "front": sx_, dep = X, Z
                elif V.kind == "back": sx_, dep = -X, -Z
                else: sx_, dep = -Z, X
                pxx, pyy = int((sx_ + V.ox) * S), int((Y + V.oy) * S)
                for yy in range(pyy - 1, pyy + 2):
                    for xx in range(pxx - 1, pxx + 2):
                        if not (0 <= yy < V.img.shape[0] and 0 <= xx < V.img.shape[1]): continue
                        if add > 0:
                            if dep - 0.05 < V.z[yy, xx] + 0.6:
                                V.img[yy, xx, :3] = np.minimum(255, V.img[yy, xx, :3].astype(int) + (col[:3] * add).astype(int)); V.img[yy, xx, 3] = 255
                        elif dep - 0.01 < V.z[yy, xx]:
                            if col[3] < 250:
                                al = col[3] / 255; V.img[yy, xx, :3] = (V.img[yy, xx, :3] * (1 - al) + col[:3] * al).astype(np.uint8); V.img[yy, xx, 3] = 255
                            else: V.img[yy, xx] = col; V.z[yy, xx] = dep - 0.01

def render_anim(c, kind, S, sim=None, slim=False):
    """인형 + 치장 1개 (움직임 포함) 한 방향"""
    V = View(kind, S)
    sk = (female_skin() if slim else mannequin_skin()).a
    rest = REST_SLIM if slim else REST
    for n, (x, y, z, w, h, d) in rest.items(): V.box(sk, x, y, z, w, h, d, SKIN[n][:2])
    if slim: V.box(sk, -4, -8, -4, 8, 8, 8, SKIN["hat"][:2], inf=0.5)
    if c.outfit is not None:
        ot = c.outfit.a
        for n, (x, y, z, w, h, d) in REST.items():
            if n == "head": continue
            V.box(ot, x, y, z, w, h, d, SKIN[n][:2], inf=0.32, sc=c.outfit.sc)
            V.box(ot, x, y, z, w, h, d, SKIN[OUTER[n]][:2], inf=0.62, sc=c.outfit.sc)
    glows = []
    for cb in c.cubes:
        ox, oy, oz = BONE_ORIGIN[cb["bone"]]
        T, vis, moved = cube_transform(c, cb, sim)
        if not vis: continue
        if "glow" in cb: glows.append((cb, T)); continue
        if not moved:
            (x, y, z), (w, h, d) = cb["from"], cb["size"]
            gx, gy, gz = cb.get("grow", (0, 0, 0)); inf = cb.get("inflate", 0)
            V.box(c.T.a, x + ox - gx, y + oy - gy, z + oz - gz, w + 2 * gx, h + 2 * gy, d + 2 * gz, cb["uv"], (int(w), int(h), int(d)), inf, sc=c.T.sc)
        else: splat(V, c.T.a, cb, (ox, oy, oz), T, sc=c.T.sc)
    for cb, T in glows:
        k = sim.glow(cb["glow"]) if sim else 1.0
        if k > 0.02: splat(V, c.T.a, cb, BONE_ORIGIN[cb["bone"]], T, add=k, sc=c.T.sc)
    V.shade()
    return V.image()


# ───────────────────────────────────────────── HD 마감 (12/8 · 47): 칸 그림을 4배로 키운 뒤 면마다 결 · 명암 · 모서리 빛 · 경계선을 넣음
def _hash(h, w, seed):
    y, x = np.mgrid[0:h, 0:w]
    v = np.sin(x * 12.9898 + y * 78.233 + seed * 37.719) * 43758.5453
    return (v - np.floor(v)) * 2 - 1
def hd_face(T, x, y, w, h, kind, mat, seed=0, rnd=False):
    if mat == "pixel": return                                                            # 도트 (12/8 · 51): 칠한 그대로 (마크 기본 느낌)
    sc = T.sc
    if w <= 0 or h <= 0 or sc < 2: return
    R = T.a[y * sc:(y + h) * sc, x * sc:(x + w) * sc]
    A = R[..., 3]
    solid = A >= 250
    if not solid.any(): return
    H, W = R.shape[:2]
    rgb = R[..., :3].astype(np.float32)
    lum = rgb @ np.array([0.299, 0.587, 0.114], np.float32)
    k = np.ones((H, W), np.float32)
    yy = np.linspace(0, 1, H)[:, None] * np.ones((1, W)); xx = np.ones((H, 1)) * np.linspace(0, 1, W)[None, :]
    if kind in ("right", "front", "left", "back"): k *= 1.05 - 0.10 * yy                  # 위가 밝고 아래로 어두워짐 (부드럽게)
    elif kind == "top": k *= 1.04
    elif kind == "bottom": k *= 0.9
    n = _hash(H, W, seed)
    sub_y = (np.arange(H) % sc)[:, None] * np.ones((1, W)); sub_x = np.ones((H, 1)) * (np.arange(W) % sc)[None, :]
    if mat == "cloth":                                                                   # 천: 가는 짜임 (사선 결) + 잔 얼룩
        k *= 1 + 0.008 * n                                                              # 깔끔하게 (12/8 · 50)
    elif mat == "knit":                                                                  # 뜨개: 칸마다 V 자 코 (두 가닥이 아래로 모임)
        k *= 1 + 0.01 * n
    elif mat == "fur":                                                                   # 털: 세로 가닥
        k *= 1 + 0.10 * _hash(1, W, seed + 5) + 0.05 * n
    elif mat == "leather":                                                               # 가죽: 오톨도톨 결
        k *= 1 + 0.06 * np.sign(n) * (np.abs(n) > 0.6) + 0.02 * n
    elif mat == "metal":                                                                 # 금속: 비스듬한 반사 줄
        band = np.exp(-((xx - yy * 0.6 - 0.25) ** 2) / 0.01)
        k *= 0.92 + 0.35 * band + 0.02 * n
    elif mat == "satin":                                                                 # 새틴: 부드러운 세로 광택
        band = np.exp(-((xx - 0.3) ** 2) / 0.02)
        k *= 0.95 + 0.28 * band + 0.01 * n
    elif mat == "rubber":
        k *= 1 + 0.015 * n
    elif mat == "flesh":                                                                 # 살: 축축한 얼룩 + 핏기
        k *= 1 + 0.08 * _hash(H, W, seed + 9) * (np.abs(n) > 0.3)
    # 베개 명암: 같은 색 덩어리마다 위쪽 테두리는 밝게, 아래쪽 테두리는 어둡게 (2~3 HD 칸에 걸쳐 부드럽게) — 그림이 도톰해 보임
    if mat == "smooth":                                                                  # 매끈 (12/8 · 51): 칠 그대로, 모서리만 둥글게
        k[:] = 1.0
        if rnd: pass
    if mat not in ("rubber", "smooth"):
        def diff(dy, dx):
            sh = np.roll(np.roll(rgb, dy, 0), dx, 1)
            dd = np.abs(sh - rgb).max(axis=2) > (60 if mat == "fur" else 34)
            if dy > 0: dd[:dy, :] = False
            if dy < 0: dd[dy:, :] = False
            if dx > 0: dd[:, :dx] = False
            if dx < 0: dd[:, dx:] = False
            return dd
        for dist, wgt in ((1, 1.0), (2, 0.6), (3, 0.3)):
            k *= np.where(diff(dist, 0), 1 + 0.10 * wgt, 1)                               # 위에 다른 색 → 밝은 테
            k *= np.where(diff(-dist, 0), 1 - 0.13 * wgt, 1)                              # 아래에 다른 색 → 그늘
            k *= np.where(diff(0, dist), 1 + 0.04 * wgt, 1)
            k *= np.where(diff(0, -dist), 1 - 0.06 * wgt, 1)
    # 모서리 빛 (위 · 왼쪽 밝게, 아래 · 오른쪽 어둡게) — 1 HD 칸
    if mat != "smooth":
        if H >= sc * 2: k[0, :] *= 1.16; k[-1, :] *= 0.84
        if W >= sc * 2: k[:, 0] *= 1.07; k[:, -1] *= 0.9
    # 경계선: 칸 사이 밝기 차가 크면 어두운 쪽 가장자리를 한 줄 진하게 (세밀한 윤곽)
    L = lum[::sc, ::sc]
    for ax in ((0, 1) if mat != "smooth" else ()):
        d = np.diff(L, axis=ax)
        idx = np.argwhere(np.abs(d) > (999 if mat == "fur" else 55))
        for (i, j) in idx:
            if ax == 0:
                if d[i, j] > 0: k[(i + 1) * sc - 1, j * sc:(j + 1) * sc] *= 0.8          # 위 칸이 더 어두움 → 위 칸 아래 줄
                else: k[(i + 1) * sc, j * sc:(j + 1) * sc] *= 0.8
            else:
                if d[i, j] > 0: k[i * sc:(i + 1) * sc, (j + 1) * sc - 1] *= 0.8
                else: k[i * sc:(i + 1) * sc, (j + 1) * sc] *= 0.8
    if rnd and mat != "smooth":                                                          # 둥글둥글 (12/8 · 49): 가운데가 볼록하게 밝고 · 모서리는 둥글게 깎음
        dx = (np.arange(W)[None, :] + 0.5) / W * 2 - 1; dy = (np.arange(H)[:, None] + 0.5) / H * 2 - 1
        k *= 1.07 - 0.13 * (dx * dx * (W / max(W, H)) + dy * dy * (H / max(W, H)))
    out = np.clip(rgb * k[..., None], 0, 255).astype(np.uint8)
    R[..., :3] = np.where(solid[..., None], out, R[..., :3])
    if rnd and min(W, H) >= 3:
        r = max(1.0, min(min(W, H) * 0.3, 2.2 * sc))
        for (cy, cx, sy, sx) in ((r, r, 0, 0), (r, W - r, 0, 1), (H - r, r, 1, 0), (H - r, W - r, 1, 1)):
            for j in range(int(math.ceil(r)) + 1):
                for i in range(int(math.ceil(r)) + 1):
                    yy = j if sy == 0 else H - 1 - j; xx = i if sx == 0 else W - 1 - i
                    if 0 <= yy < H and 0 <= xx < W and (yy + 0.5 - cy) ** 2 + (xx + 0.5 - cx) ** 2 > r * r and ((yy + 0.5 < cy) == (sy == 0)) and ((xx + 0.5 < cx) == (sx == 0)):
                        R[yy, xx, 3] = 0
def hd_finish_cos(c):
    for i, (bx, mat, rnd) in enumerate(c.faces):
        if mat is None: continue
        for kind, f in bx.f.items(): hd_face(c.T, f.x, f.y, f.w, f.h, kind, mat, seed=i * 7 + len(kind), rnd=rnd)
    if c.outfit is not None and c.outfit.sc > 1:
        for j, name in enumerate(SKIN):
            if name == "head" or name == "hat": continue
            bx = part(c.outfit, name)
            for kind, f in bx.f.items(): hd_face(c.outfit, f.x, f.y, f.w, f.h, kind, c.outfit_mat, seed=100 + j)

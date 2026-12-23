"""잿빛 이빨 (도시 약탈단, 12/11) — 콘셉트 스킨(64×64 사람 스킨) + 덧붙는 상자(두건 매듭 · 타이어 보호대 · 깡통 방독면 · 이빨 목걸이) + 3면도.
캐러밴 상인(merchant_design_v2.py)과 같은 형식 → 기존 사람 NPC 관절 · 동작을 그대로 씀.
가상 디자인: 실제 조직의 이름 · 문양 · 색 조합 없음 (두건은 빨강 · 파랑을 쓰지 않음). 등판 그림은 손으로 뿌린 톱니 줄.
python3 tools/mobdocs/gangs/ash_teeth_design.py <출력폴더>"""
import random, sys, os
from PIL import Image, ImageDraw, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__))

def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def sh(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)

ASH, ASH_D, ASH_L = C("8a8a86"), C("6e6e6a"), C("a8a8a2")             # 잿빛 스프레이
SHIRT, SHIRT_D = C("2e2e2c"), C("242422")
GLOVE = C("262422")
CHAIN, CHAIN_L = C("5c5e60"), C("8e9094")
TIRE, TIRE_L, TIRE_D = C("232323"), C("3a3a3a"), C("161616")
CORD, TOOTH, TOOTH_D = C("3a2e24"), C("d8d0b8"), C("b0a68c")
TIN, TIN_D, TIN_L, RUST = C("8a8c8a"), C("626462"), C("b4b6b2"), C("8a4a2a")
RUBBER, RUBBER_L = C("2a2a2c"), C("3e3e42")
TAPE, TAPE_D = C("9a9a94"), C("7a7a74")
BOOT, SOLE = C("2e2722"), C("1a1614")
STAIN = C("5a1a18")

def face_rects(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}

class Skin:
    def __init__(s, seed):
        s.R = random.Random(seed); s.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); s.px = s.img.load()
    def jit(s, c, k=6): d = s.R.randint(-k, k); return tuple(max(0, min(255, v + d)) for v in c)
    def put(s, x, y, c): s.px[x, y] = c + (255,)
    def clear(s, x, y): s.px[x, y] = (0, 0, 0, 0)
    def rect(s, x, y, w, h, c, k=5):
        for j in range(y, y + h):
            for i in range(x, x + w): s.put(i, j, s.jit(c, k))
    def spray(s, x, y, w, h, amount, drip=True):
        """잿빛 스프레이: 대충 그은 굵은 획(비스듬히) + 가장자리 흩뿌림 + 흘러내린 줄. amount 클수록 획이 많음"""
        if amount <= 0: return
        n = max(1, round(amount * (w + h) / 2.2))
        for _ in range(n):
            x0, y0 = x + s.R.randrange(w), y + s.R.randrange(max(1, h // 2))            # 윗부분(어깨 · 가슴) 위주
            dx = s.R.choice((-1, 1)); ln = s.R.randint(2, max(3, w))
            for k in range(ln):
                cx, cy = x0 + k * dx, y0 + (k // 2) * s.R.choice((0, 1))
                for b in (0, 1):
                    if x <= cx < x + w and y <= cy + b < y + h: s.put(cx, cy + b, s.jit(ASH if b == 0 else ASH_D, 4))
                if s.R.random() < 0.25 and x <= cx < x + w and y <= cy - 1 < y + h: s.put(cx, cy - 1, s.jit(ASH_L, 4))   # 획 위 가장자리
                if drip and s.R.random() < 0.18:
                    for t in range(2, s.R.randint(3, 5)):
                        if x <= cx < x + w and cy + t < y + h: s.put(cx, cy + t, s.jit(ASH_D, 3))
        for _ in range(int(w * h * amount * 0.3)):                                   # 흩뿌린 점
            s.put(x + s.R.randrange(w), y + s.R.randrange(h), s.jit(ASH, 6))

def D_seed(k):
    import zlib
    return zlib.crc32(k.encode()) % 1000

def build(p, seed):
    """p: 사람 하나의 설정 (dict)"""
    S = Skin(seed); R = S.R
    skin, skin_d, hair = p["skin"], sh(p["skin"], 0.8), p["hair"]
    # ---------------- 머리
    H = face_rects(0, 0, 8, 8, 8)
    for k, (x, y, w, h) in H.items(): S.rect(x, y, w, h, skin, 4)
    for k in ("top", "back", "right", "left"):
        x, y, w, h = H[k]
        hl = p.get("hair_len", 2)
        S.rect(x, y, w, h if k == "top" else 6 if k == "back" else hl + 1, hair, 3)
        if k in ("right", "left"):
            S.put(x + (6 if k == "right" else 1), y + hl + 1, hair); S.put(x + (6 if k == "right" else 1), y + hl + 2, hair)   # 구레나룻
            S.put(x + 3, y + 4, skin_d); S.put(x + 4, y + 4, skin_d); S.put(x + 3, y + 5, skin_d)                              # 귀
    fx, fy, _, _ = H["front"]
    S.rect(fx, fy, 8, p.get("hair_len", 2), hair, 3)
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 3, sh(hair, 1.15))                  # 눈썹 (찌푸림: 안쪽이 낮음)
    S.put(fx + 3, fy + 3, skin_d); S.put(fx + 4, fy + 3, skin_d)
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 4, (214, 208, 196))
    for i in (2, 5): S.put(fx + i, fy + 4, C("231e1a"))
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 5, skin_d)
    if p.get("scar"): S.put(fx + 1, fy + 2, C("8a4a40")); S.put(fx + 2, fy + 3, C("8a4a40")); S.put(fx + 2, fy + 5, C("8a4a40"))
    S.put(fx + 3, fy + 6, skin_d); S.put(fx + 4, fy + 6, skin_d)                  # 코 그늘
    for i in range(2, 6): S.put(fx + i, fy + 7, C("5a3a2e"))                       # 입 (일자)
    if p.get("stubble"):
        for i in range(1, 7):
            if R.random() < 0.6: S.put(fx + i, fy + 7 if i in (1, 6) else fy + 6 if i in (2, 5) and R.random() < 0.3 else fy + 7, S.jit(sh(hair, 1.1), 6))
    # ---------------- 모자 층: 두건 · 깡통 방독면
    HT = face_rects(32, 0, 8, 8, 8)
    hx, hy, _, _ = HT["front"]
    face = p.get("face", "bandana")
    if face == "bandana":
        bc = p["bandana"]; pat = p.get("pattern", "plain")
        def bpx(i, j):
            c = bc
            if pat == "stripe" and j % 2 == 1: c = sh(bc, 0.72)
            if pat == "dots" and (i + j * 2) % 4 == 0: c = sh(bc, 1.35)
            return S.jit(c, 4)
        for k in ("front", "right", "left", "back"):
            x, y, w, h = HT[k]
            for j in range(5, 8):
                for i in range(w):
                    if pat == "torn" and j == 7 and (i * 3 + (k == "front")) % 4 == 0: continue
                    S.put(x + i, y + j, bpx(i, j))
            if k == "front":
                for i in range(1, 7): S.put(x + i, y + 5, sh(bc, 1.15))          # 콧등 위로 접힌 자리
                S.put(x + 3, y + 6, sh(bc, 0.8)); S.put(x + 4, y + 6, sh(bc, 0.8))   # 입김 자국
        bx, by, _, _ = HT["back"]
        for j in (5, 6): S.put(bx + 3, by + j, sh(bc, 0.6)); S.put(bx + 4, by + j, sh(bc, 0.6))   # 뒤 매듭
        S.put(bx + 3, by + 7, sh(bc, 0.85))
    elif face == "canmask":
        for k in ("right", "left", "back"):
            x, y, w, h = HT[k]
            for i in range(w): S.put(x + i, y + 5, C("5a4a34"))                  # 천 끈
            if k == "back":
                for i in (3, 4): S.put(x + i, y + 5, C("3e3324")); S.put(x + i, y + 6, C("3e3324"))
        for j in (5, 6, 7):
            for i in range(1, 7): S.put(hx + i, hy + j, S.jit(RUBBER, 3))
        for i in (1, 6): S.put(hx + i, hy + 5, TAPE); S.put(hx + i, hy + 6, TAPE_D)  # 테이프로 감은 가장자리
        S.put(hx + 1, hy + 7, TAPE); S.put(hx + 6, hy + 7, TAPE)
        S.put(hx, hy + 5, C("5a4a34")); S.put(hx + 7, hy + 5, C("5a4a34"))
    # ---------------- 몸통 (기본 층 = 티셔츠 · 벨트)
    B = face_rects(16, 16, 8, 12, 4)
    for k, (x, y, w, h) in B.items(): S.rect(x, y, w, h, SHIRT, 3)
    bx, by, _, _ = B["front"]
    for i in range(8): S.put(bx + i, by + 9, C("2a221c"))
    S.put(bx + 3, by + 9, C("7a766a")); S.put(bx + 4, by + 9, C("7a766a"))
    S.rect(bx + 5, by + 10, 3, 2, C("3c3a2c"), 3)                                   # 허리 파우치
    # ---------------- 겉옷 층 = 재킷 (우두머리는 긴 코트)
    J = face_rects(16, 32, 8, 12, 4)
    jc = p["jacket"]
    for k in ("front", "back", "right", "left", "top"):
        x, y, w, h = J[k]
        for j in range(h):
            for i in range(w):
                c = sh(jc, 0.85) if (i * 5 + j * 3) % 13 == 0 else jc
                if k != "top" and j == 0: c = sh(jc, 1.15)                       # 깃
                S.put(x + i, y + j, S.jit(c, 5))
        if k != "top": S.spray(x, y, w, h, p.get("spray", 0.12))
    jx, jy, _, _ = J["front"]
    for j in range(1, 12):                                                          # 앞트임 (지퍼 열림)
        S.clear(jx + 3, jy + j); S.clear(jx + 4, jy + j)
    for j in range(2, 12, 2): S.put(jx + 2, jy + j, C("8a8a80"))                    # 지퍼 이
    xb, yb, _, _ = J["back"]                                                         # 등: 손으로 뿌린 톱니 줄 (가상 표시, 미끼는 없음)
    if not p.get("decoy_tell"):
        for j in range(2, 7):
            for i in range(8): S.put(xb + i, yb + j, S.jit(jc, 5))                   # 표시 둘레는 바탕색 (잘 보이게)
        teeth = ["X.X.X.X.", "XXXXXXXX", ".X.X.X.X"]
        for j, row in enumerate(teeth):
            for i, ch in enumerate(row):
                if ch == "X": S.put(xb + i, yb + 3 + j, S.jit(ASH_L, 6))
        S.put(xb + 2, yb + 6, ASH); S.put(xb + 5, yb + 7, ASH_D)                     # 흘러내림
    if p.get("leader"):                                                              # 우두머리: 짐승 이빨 목걸이 (재킷 앞 위)
        for (i, j) in ((1, 1), (2, 2), (5, 2), (6, 1)): S.put(jx + i, jy + j, CORD)
        S.put(jx + 2, jy + 3, TOOTH); S.put(jx + 5, jy + 3, TOOTH)
        S.put(jx + 3, jy + 3, CORD); S.put(jx + 4, jy + 3, CORD)
        S.put(jx + 3, jy + 4, TOOTH); S.put(jx + 4, jy + 4, TOOTH_D); S.put(jx + 3, jy + 5, TOOTH_D)
    if "chain_chest" in p.get("guards", ()):                                         # 어깨에서 허리로 두른 체인
        for k in range(8):
            xx, yy = jx + (7 - k) if k < 8 else jx, jy + 1 + k
            if 0 <= xx - jx < 8 and not (3 <= xx - jx <= 4): S.put(xx, yy, CHAIN if k % 2 else CHAIN_L)
    # ---------------- 팔 (기본 = 맨팔 · 장갑, 겉옷 = 재킷 소매)
    def arm(u, v, su, sv, side):
        A = face_rects(u, v, 4, 12, 4)
        for k, (x, y, w, h) in A.items():
            if k == "top": S.rect(x, y, w, h, SHIRT, 3); continue
            if k == "bottom": S.rect(x, y, w, h, GLOVE, 3); continue
            S.rect(x, y, w, h, skin, 4)
            S.rect(x, y + 9, w, 3, GLOVE, 3)
            for i in range(w):
                if i % 2: S.put(x + i, y + 11, skin_d)                              # 손가락 없는 장갑
        Sl = face_rects(su, sv, 4, 12, 4)
        for k in ("front", "back", "right", "left", "top"):
            x, y, w, h = Sl[k]
            for j in range(h if k == "top" else 9):
                for i in range(w): S.put(x + i, y + j, S.jit(jc if j < 8 else sh(jc, 0.8), 5))
            if k != "top": S.spray(x, y, w, 9, p.get("spray", 0.12) * 0.8)
        if f"chain_{side}" in p.get("guards", ()):                                   # 팔뚝에 감은 체인
            for k in ("front", "back", "right", "left"):
                x, y, w, h = Sl[k]
                for i in range(w): S.put(x + i, y + 6, CHAIN_L if (i + (k == "front")) % 2 else CHAIN); S.put(x + i, y + 7, CHAIN if i % 2 else CHAIN_L)
        if p.get("decoy_tell") and side == "r":                                       # 미끼: 소매 끝에 묻은 잿빛 페인트 (단서)
            x, y, w, h = Sl["front"]; S.put(x + 1, y + 8, ASH_L); S.put(x + 2, y + 8, ASH); S.put(x + 2, y + 7, ASH_D)
    arm(40, 16, 40, 32, "r"); arm(32, 48, 48, 48, "l")
    # ---------------- 다리 (기본 = 바지 · 신발, 겉옷 = 우두머리 코트 자락 · 찢어진 무릎)
    pc = p["pants"]
    def leg(u, v, su, sv, side):
        L = face_rects(u, v, 4, 12, 4)
        for k, (x, y, w, h) in L.items():
            if k == "top": S.rect(x, y, w, h, pc, 4); continue
            if k == "bottom": S.rect(x, y, w, h, SOLE, 2); continue
            S.rect(x, y, w, h, pc, 5)
            for i in range(w):
                if (i + k.__len__()) % 3 == 0: S.put(x + i, y + 6, sh(pc, 0.85))
            S.rect(x, y + 9, w, 3, BOOT, 3); S.rect(x, y + 11, w, 1, SOLE, 2)
        if p.get(f"rip_{side}"):
            x, y, _, _ = L["front"]; S.put(x + 1, y + 4, skin); S.put(x + 2, y + 4, skin_d); S.put(x + 2, y + 5, skin)
        Sp = face_rects(su, sv, 4, 12, 4)
        if p.get("leader"):                                                           # 코트 자락
            for k in ("front", "back", "right", "left"):
                x, y, w, h = Sp[k]
                for j in range(0, 8):
                    for i in range(w):
                        if k == "front" and ((u == 0 and i == 3) or (u != 0 and i == 0)): continue
                        S.put(x + i, y + j, S.jit(jc if j < 7 else sh(jc, 0.75), 5))
                S.spray(x, y, w, 8, p.get("spray", 0.12) * 0.7)
        if f"shin_{side}" in p.get("guards", ()):                                    # 정강이에 끈으로 묶은 타이어 조각
            x, y, w, h = Sp["front"]
            for j in range(5, 9):
                for i in range(w): S.put(x + i, y + j, TIRE_L if (i + j) % 3 == 0 else TIRE)
            for i in range(w): S.put(x + i, y + 5, C("4a3a2a")); S.put(x + i, y + 8, C("4a3a2a"))
    leg(0, 16, 0, 32, "r"); leg(16, 48, 0, 48, "l")
    return S.img

# ---------------------------------------------------------------- 덧붙는 상자 (모델 좌표 px: y 아래 +, 앞 -z, 몹 오른쪽 -x)
def tex_tire(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), TIRE_L if (i + j * 2) % 4 == 0 else TIRE_D if (i * 3 + j) % 5 == 0 else TIRE)
    return im
def tex_tin(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w):
            c = TIN_L if j % 3 == 0 else TIN if j % 3 == 1 else TIN_D                  # 깡통 골
            if R.random() < 0.18: c = RUST
            im.putpixel((i, j), c)
    if face == "front" and w >= 3 and h >= 3:                                         # 깡통 바닥: 테두리 + 송곳으로 뚫은 가로 숨구멍 한 줄
        for i in range(w): im.putpixel((i, 0), TIN_D); im.putpixel((i, h - 1), TIN_D)
        for j in range(h): im.putpixel((0, j), TIN_D); im.putpixel((w - 1, j), TIN_D)
        for i in range(1, w - 1): im.putpixel((i, h // 2), C("1e1e1e") if i % 2 else TIN_D)
    return im
def tex_flat(c, k=5):
    def f(w, h, face, R):
        im = Image.new("RGB", (w, h))
        for j in range(h):
            for i in range(w): d = R.randint(-k, k); im.putpixel((i, j), tuple(max(0, min(255, v + d)) for v in c))
        return im
    return f
def tex_tooth(w, h, face, R):
    im = Image.new("RGB", (w, h), TOOTH)
    for i in range(w): im.putpixel((i, h - 1), TOOTH_D)
    return im

def boxes(p):
    out = []
    g = p.get("guards", ())
    if p.get("face", "bandana") == "bandana":
        out += [("knot", (-1.0, -3.2, 4.0), (1.0, -1.8, 4.8), tex_flat(sh(p["bandana"], 0.6))),
                ("tail1", (-1.2, -1.8, 4.2), (-0.2, 1.0, 4.7), tex_flat(sh(p["bandana"], 0.8))),
                ("tail2", (0.3, -1.8, 4.2), (1.3, 0.4, 4.7), tex_flat(sh(p["bandana"], 0.8)))]
    if p.get("face") == "canmask":
        out += [("can", (-1.6, -2.9, -6.6), (1.6, 0.1, -4.4), tex_tin), ("can_rim", (-2.0, -3.1, -4.6), (2.0, 0.3, -4.2), tex_flat(RUBBER_L, 3)),
                ("can_tape", (-1.7, -1.7, -6.0), (1.7, -1.1, -4.3), tex_flat(TAPE, 3))]
    if p.get("leader"):
        out += [("neck_rubber", (-2.6, -0.1, -2.9), (2.6, 1.3, -2.2), tex_flat(RUBBER, 3)),
                ("neck_can", (-1.4, 0.6, -4.3), (1.4, 3.2, -2.6), tex_tin),
                ("tire_pauldron", (3.6, -1.0, -2.8), (8.8, 2.4, 2.8), tex_tire)]
    if "elbow_r" in g: out.append(("elbow_r", (-8.7, 4.4, -2.7), (-5.4, 7.0, 2.7), tex_tire))
    if "elbow_l" in g: out.append(("elbow_l", (5.4, 4.4, -2.7), (8.7, 7.0, 2.7), tex_tire))
    if "knee_r" in g: out.append(("knee_r", (-4.5, 17.0, -2.9), (0.3, 19.6, -1.6), tex_tire))
    if "knee_l" in g: out.append(("knee_l", (-0.3, 17.0, -2.9), (4.5, 19.6, -1.6), tex_tire))
    if "shoulder_r" in g: out.append(("shoulder_r", (-8.8, -1.0, -2.8), (-3.6, 2.4, 2.8), tex_tire))
    return out

PARTS = [((-4, -8, -4), (4, 0, 4), (0, 0), (8, 8, 8), 0), ((-4, -8, -4), (4, 0, 4), (32, 0), (8, 8, 8), 0.5),
         ((-4, 0, -2), (4, 12, 2), (16, 16), (8, 12, 4), 0), ((-4, 0, -2), (4, 12, 2), (16, 32), (8, 12, 4), 0.25),
         ((-8, 0, -2), (-4, 12, 2), (40, 16), (4, 12, 4), 0), ((-8, 0, -2), (-4, 12, 2), (40, 32), (4, 12, 4), 0.25),
         ((4, 0, -2), (8, 12, 2), (32, 48), (4, 12, 4), 0), ((4, 0, -2), (8, 12, 2), (48, 48), (4, 12, 4), 0.25),
         ((-4, 12, -2), (0, 24, 2), (0, 16), (4, 12, 4), 0), ((-4, 12, -2), (0, 24, 2), (0, 32), (4, 12, 4), 0.25),
         ((0, 12, -2), (4, 24, 2), (16, 48), (4, 12, 4), 0), ((0, 12, -2), (4, 24, 2), (0, 48), (4, 12, 4), 0.25)]
def uvface(img, u, v, w, h, d, face):
    x, y, ww, hh = face_rects(u, v, w, h, d)[face]
    return img.crop((x, y, x + ww, y + hh)).convert("RGBA")
def render(img, bx, view, seed, S=12, pad=40):
    R = random.Random(seed); cache = {}
    q = []
    def add(f, t, imf):
        (x0, y0, z0), (x1, y1, z1) = f, t
        if view == "front": q.append((z0, x0, y0, x1, y1, imf("front")))
        elif view == "back": q.append((-z1, -x1, y0, -x0, y1, imf("back")))
        else: q.append((x0, -z1, y0, -z0, y1, imf("right")))
    for f, t, (u, v), (w, h, d), inf in PARTS:
        add(tuple(a - inf for a in f), tuple(b + inf for b in t), lambda face, u=u, v=v, w=w, h=h, d=d: uvface(img, u, v, w, h, d, face))
    for name, f, t, fn in bx:
        w = abs(t[0] - f[0]); h = abs(t[1] - f[1]); d = abs(t[2] - f[2])
        def imf(face, name=name, fn=fn, w=w, h=h, d=d):
            ww = w if face in ("front", "back") else d
            k = (name, face)
            if k not in cache: cache[k] = fn(max(1, round(ww)), max(1, round(h)), face, R)
            return cache[k].convert("RGBA")
        add(f, t, imf)
    W, H = 26 * S + 2 * pad, 34 * S + 2 * pad
    out = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ox, oy = W // 2, pad + 10 * S
    for _, x0, y0, x1, y1, im in sorted(q, key=lambda e: -e[0]):
        w = max(1, round((x1 - x0) * S)); h = max(1, round((y1 - y0) * S))
        out.alpha_composite(im.resize((w, h), Image.NEAREST), (round(ox + x0 * S), round(oy + y0 * S)))
    return out

def font(sz, bold=True):
    return ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-%s.ttc" % ("Bold" if bold else "Regular"), sz, index=1)

SKIN_L, SKIN_M, SKIN_D = C("c89a78"), C("b07f5e"), C("7a5238")
HAIR_B, HAIR_D, HAIR_G = C("2a221c"), C("3e2e22"), C("5a5650")
PEOPLE = {
    "leader": dict(title="우두머리", skin=SKIN_M, hair=HAIR_G, hair_len=2, scar=True, stubble=True, face="none", leader=True,
                   jacket=C("3e2e24"), spray=0.32, pants=C("2e2e30"), guards=("elbow_r",), rip_l=False),
    "gunner_a": dict(title="총잡이 A — 두건(민무늬)", skin=SKIN_L, hair=HAIR_B, bandana=C("6e6e6a"), pattern="plain",
                     jacket=C("343a48"), spray=0.24, pants=C("3a4250"), guards=("elbow_l", "knee_r", "chain_r"), rip_l=True),
    "gunner_b": dict(title="총잡이 B — 두건(줄무늬)", skin=SKIN_D, hair=HAIR_D, bandana=C("3a3a3c"), pattern="stripe",
                     jacket=C("4e5236"), spray=0.2, pants=C("4a4436"), guards=("shoulder_r", "shin_l"), rip_r=True),
    "rusher": dict(title="돌격조 — 깡통 방독면", skin=SKIN_M, hair=HAIR_B, hair_len=3, face="canmask",
                   jacket=C("5a4232"), spray=0.28, pants=C("2e2e30"), guards=("knee_l", "knee_r", "chain_chest", "elbow_r")),
    "gunner_c": dict(title="총잡이 C — 두건(점박이 · 해짐)", skin=SKIN_L, hair=HAIR_G, bandana=C("8a7a4a"), pattern="dots",
                     jacket=C("2a2a2c"), spray=0.245, pants=C("4a4436"), guards=("shin_r", "chain_l")),
    "leader_b": dict(title="우두머리 B — 검은 코트", skin=SKIN_D, hair=HAIR_B, hair_len=1, scar=True, stubble=False, face="none", leader=True,
                     jacket=C("2a2826"), spray=0.32, pants=C("3a3a36"), guards=("elbow_l",)),
    "gunner_d": dict(title="총잡이 D — 두건(숯색 · 해짐)", skin=SKIN_M, hair=HAIR_D, bandana=C("3a3a3c"), pattern="torn",
                     jacket=C("5a4232"), spray=0.24, pants=C("3a4250"), guards=("knee_l",), rip_r=True),
    "gunner_e": dict(title="총잡이 E — 깡통 방독면", skin=SKIN_D, hair=HAIR_B, hair_len=3, face="canmask",
                     jacket=C("4e5236"), spray=0.22, pants=C("2e2e30"), guards=("elbow_r", "shin_l")),
    "gunner_f": dict(title="총잡이 F — 깡통 방독면", skin=SKIN_L, hair=HAIR_G, face="canmask",
                     jacket=C("343a48"), spray=0.26, pants=C("4a4436"), guards=("chain_l", "knee_r")),
    "rusher_b": dict(title="돌격조 B — 두건(잿빛 줄무늬)", skin=SKIN_D, hair=HAIR_D, bandana=C("6e6e6a"), pattern="stripe",
                     jacket=C("2a2a2c"), spray=0.28, pants=C("4a4436"), guards=("knee_l", "knee_r", "chain_chest")),
    "decoy_b": dict(title="미끼 B — 평범한 생존자 차림", skin=SKIN_M, hair=HAIR_B, hair_len=2, face="none", stubble=False,
                    jacket=C("4a5a62"), spray=0.0, pants=C("4a4436"), guards=(), decoy_tell=True),
    "decoy": dict(title="미끼 — 평범한 생존자 차림", skin=SKIN_L, hair=HAIR_D, hair_len=3, face="none", stubble=True,
                  jacket=C("6a6252"), spray=0.0, pants=C("3a4250"), guards=(), decoy_tell=True),
}

def sheet(key, out_dir):
    p = PEOPLE[key]; img = build(p, D_seed(key)); bx = boxes(p)
    views = [render(img, bx, v, 3) for v in ("front", "right", "back")]
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=font(22), fill=(230, 230, 235), anchor="mm"); sh_.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), "잿빛 이빨\n" + p["title"].split(" — ")[0], font=font(15), fill=(200, 200, 205))
    sh_.save(os.path.join(out_dir, f"ash_teeth_{key}_3view.png"))
    img.save(os.path.join(out_dir, f"ash_teeth_{key}_skin.png"))
    return img, bx

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE
    imgs = {k: sheet(k, out) for k in PEOPLE}
    for k in [k for k in PEOPLE if k not in ("leader", "gunner_a", "gunner_b", "gunner_c", "rusher", "decoy")]:   # 변형은 3면도 파일 대신 스킨만
        os.remove(os.path.join(out, f"ash_teeth_{k}_3view.png"))
    # 한 줄 비교 (정면 · 후면)
    order = ["leader", "gunner_a", "gunner_b", "gunner_c", "rusher", "decoy"]
    cols = []
    for k in order:
        img, bx = imgs[k]
        cols.append((render(img, bx, "front", 3, S=8, pad=20), render(img, bx, "back", 3, S=8, pad=20), PEOPLE[k]["title"]))
    cw = cols[0][0].width; ch = cols[0][0].height
    W = len(cols) * (cw + 10) + 40; H = ch * 2 + 170
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    d.text((20, 14), "잿빛 이빨 — 같은 차림, 사람마다 조금씩 (위: 정면 · 아래: 후면)", font=font(22), fill=(236, 232, 220))
    for i, (f, b, t) in enumerate(cols):
        x = 20 + i * (cw + 10)
        sh_.paste(f, (x, 60), f); sh_.paste(b, (x, 60 + ch), b)
        for j, line in enumerate(t.split(" — ")):
            d.text((x + cw // 2, 70 + ch * 2 + j * 24), line, font=font(16 if j == 0 else 13, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170), anchor="mm")
    sh_.save(os.path.join(out, "ash_teeth_lineup.png"))
    print("ok")

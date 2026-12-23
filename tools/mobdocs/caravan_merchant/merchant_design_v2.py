"""캐러밴 상인 (떠돌이 상인 캠프, 12/10) — 스킨(64×64 표준 사람 스킨) + 틀 배낭(추가 모델 상자) 설계와 3면도.
스킨은 기존 사람 NPC(PmcRenderer, textures/entity/state/trader_N.png)와 같은 형식 → 잠식 관절 뼈대 · 동작을 그대로 씀.
배낭은 몸통(body)에 붙는 상자들 — 모델 단계에서 PmcRenderer 레이어로 옮김. 실제 상표 · 기관 표시 없음(배낭 뒤 그림 = 손으로 그린 주전자)."""
import random, sys, os
from PIL import Image, ImageDraw, ImageFont
R = random.Random(7)
HERE = os.path.dirname(os.path.abspath(__file__))

def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def jit(c, k=6): d = R.randint(-k, k); return tuple(max(0, min(255, v + d)) for v in c)
def sh(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)

# ---------------------------------------------------------------- 스킨 v2 (아포칼립스 생존자 상인)
SKIN, SKIN_D = C("b48a68"), C("8e6a50")
HAIR = C("2e2620")
HOOD, HOOD_D, HOOD_L = C("4e4a40"), C("3a372f"), C("625d50")
RESP, RESP_L, VALVE = C("2a2a2c"), C("3e3e42"), C("6a6a6e")
GOG_STRAP, GOG_RIM, GOG_LENS, CRACK = C("2c2824"), C("4a4a4e"), C("7a8a6a"), C("c8d0b8")
COAT, COAT_D, COAT_L = C("5a4e42"), C("40372e"), C("6e604f")
SHIRT = C("3c3e3a")
PLATE, PLATE_D, RUST, RIVET = C("74726c"), C("55534e"), C("8a4a2a"), C("a8a6a0")
TAPE, TAPE_D = C("9a9a94"), C("7a7a74")
RUBBER, RUBBER_L = C("222222"), C("3a3a3a")
BANDAGE, BANDAGE_D = C("b8b09a"), C("948c76")
STAIN, STAIN_D = C("6a1e1c"), C("4a1414")
GLOVE = C("2a2826")
PANTS, PANTS_D = C("55533f"), C("43412f")
BOOT, SOLE = C("3a2e24"), C("201a16")
STRAP, BUCKLE = C("3a3026"), C("8a8678")
POUCH = C("4a4a36")

img = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); px = img.load()
def rect(x, y, w, h, c, k=5):
    for j in range(y, y + h):
        for i in range(x, x + w): px[i, j] = jit(c, k) + (255,)
def put(x, y, c): px[x, y] = c + (255,)
def face_rects(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}
def stains(x, y, w, h, n):
    for _ in range(n):
        i, j = R.randrange(w), R.randrange(h); put(x + i, y + j, R.choice((STAIN, STAIN_D)))

# --- 머리: 피곤한 눈, 흉터
H = face_rects(0, 0, 8, 8, 8)
for k, (x, y, w, h) in H.items(): rect(x, y, w, h, SKIN, 4)
for k in ("top", "back", "right", "left"):
    x, y, w, h = H[k]; rect(x, y, w, h if k == "top" else 3, HAIR, 3)
fx, fy, _, _ = H["front"]
rect(fx, fy, 8, 3, HAIR, 3)
for i in (1, 2, 5, 6): put(fx + i, fy + 3, sh(HAIR, 1.1))                   # 눈썹
for i in (1, 2, 5, 6): put(fx + i, fy + 4, (214, 208, 196))                 # 눈
for i in (2, 5): put(fx + i, fy + 4, C("2e2a22"))
for i in (1, 2, 5, 6): put(fx + i, fy + 5, SKIN_D)                          # 다크서클
put(fx + 6, fy + 2, C("8a5a4a")); put(fx + 6, fy + 3, C("8a5a4a"))          # 왼눈 위 흉터
for i in range(1, 7): put(fx + i, fy + 7, jit(C("4a3a30"), 5))             # 수염 그늘
# --- 모자 층: 후드 + 반면 방독면 + 금 간 고글
HT = face_rects(32, 0, 8, 8, 8)
for k in ("top", "back", "right", "left"):
    x, y, w, h = HT[k]
    for j in range(h):
        for i in range(w): put(x + i, y + j, jit(HOOD_D if (i * 7 + j * 3) % 13 == 0 else HOOD, 5))
bx_, by_, _, _ = HT["back"]
for j in range(8): put(bx_ + 4, by_ + j, HOOD_D)                            # 후드 솔기
for k in ("right", "left"):
    x, y, w, h = HT[k]
    for i in range(w): put(x + i, y + 5, STRAP)                              # 방독면 끈
    for i in range(w): put(x + i, y + 1, GOG_STRAP)                          # 고글 끈
hx, hy, _, _ = HT["front"]
for i in range(8): put(hx + i, hy, jit(HOOD_L, 4))                          # 후드 테두리
for j in range(8): put(hx, hy + j, jit(HOOD, 4)); put(hx + 7, hy + j, jit(HOOD, 4))
for i in range(1, 7): put(hx + i, hy + 1, GOG_STRAP)                         # 이마에 올린 고글
for i in (1, 2, 5, 6): put(hx + i, hy + 2, GOG_RIM)
put(hx + 2, hy + 1, GOG_RIM); put(hx + 5, hy + 1, GOG_RIM)
put(hx + 1, hy + 2, GOG_LENS); put(hx + 2, hy + 2, GOG_LENS); put(hx + 5, hy + 2, GOG_LENS); put(hx + 6, hy + 2, CRACK)  # 오른쪽 렌즈 금
for j in (5, 6, 7):
    for i in range(1, 7): put(hx + i, hy + j, jit(RESP, 3))
for i in (2, 5): put(hx + i, hy + 5, RESP_L)
put(hx + 3, hy + 6, VALVE); put(hx + 4, hy + 6, VALVE); put(hx + 3, hy + 7, RESP_L); put(hx + 4, hy + 7, RESP_L)
put(hx + 1, hy + 7, TAPE)                                                   # 테이프로 때운 방독면

# --- 몸통 + 코트 (겉옷 층)
B = face_rects(16, 16, 8, 12, 4)
for k, (x, y, w, h) in B.items(): rect(x, y, w, h, SHIRT, 3)
bx, by, _, _ = B["front"]
for i in range(8): put(bx + i, by + 9, STRAP)
put(bx + 3, by + 9, BUCKLE); put(bx + 4, by + 9, BUCKLE)
rect(bx, by + 10, 3, 2, POUCH, 3); rect(bx + 5, by + 10, 3, 2, POUCH, 3)     # 허리 파우치
J = face_rects(16, 32, 8, 12, 4)
for k in ("front", "back", "right", "left", "top"):
    x, y, w, h = J[k]
    for j in range(h):
        for i in range(w):
            c = COAT_D if (i * 5 + j * 3) % 11 == 0 else COAT
            if k != "top" and j == 0: c = COAT_L
            put(x + i, y + j, jit(c, 6))
jx, jy, _, _ = J["front"]
for j in range(7, 12): px[jx + 3, jy + j] = (0, 0, 0, 0); px[jx + 4, jy + j] = (0, 0, 0, 0)   # 코트 앞트임
rect(jx + 1, jy + 1, 6, 5, PLATE, 6)                                        # 고철 가슴판
for i in range(1, 7): put(jx + i, jy + 1, sh(PLATE, 1.12))
for (a, b2) in ((1, 1), (6, 1), (1, 5), (6, 5)): put(jx + a, jy + b2, RIVET)
for (a, b2) in ((2, 4), (3, 4), (5, 2), (5, 3), (4, 5)): put(jx + a, jy + b2, R.choice((RUST, sh(RUST, 0.8))))
put(jx + 3, jy + 2, PLATE_D); put(jx + 4, jy + 3, PLATE_D)                  # 움푹 팬 자국
for j in range(0, 7): put(jx, jy + j, STRAP); put(jx + 7, jy + j, STRAP)    # 배낭 끈
put(jx, jy + 6, BUCKLE); put(jx + 7, jy + 6, BUCKLE)
stains(jx, jy + 8, 3, 4, 3); stains(jx + 5, jy + 9, 3, 3, 2)               # 감염 얼룩(마른 핏자국)
x, y, w, h = J["left"]; rect(x + 1, y + 5, 2, 3, TAPE, 3); put(x + 1, y + 6, TAPE_D)   # 덕트테이프 땜질
x, y, w, h = J["back"]
for j in range(0, 12): put(x + 1, y + j, STRAP); put(x + 6, y + j, STRAP)
stains(x + 2, y + 9, 4, 3, 2)

# --- 팔: 오른팔 = 타이어 고무 팔보호대, 왼팔 = 붕대
def arm(u, v, su, sv, kind):
    A = face_rects(u, v, 4, 12, 4)
    for k, (x, y, w, h) in A.items():
        if k == "top": rect(x, y, w, h, COAT, 4); continue
        if k == "bottom": rect(x, y, w, h, GLOVE, 3); continue
        rect(x, y, w, h, COAT, 5)
        rect(x, y + 9, w, 3, GLOVE, 3)
        for i in range(w): put(x + i, y + 11, SKIN_D if i % 2 else GLOVE)
    S = face_rects(su, sv, 4, 12, 4)
    for k in ("front", "back", "right", "left"):
        x, y, w, h = S[k]
        if kind == "rubber":
            for j in range(5, 9):
                for i in range(w): put(x + i, y + j, RUBBER_L if (i + j) % 2 == 0 and j in (6, 7) else RUBBER)
            for i in range(w): put(x + i, y + 5, STRAP)
        else:
            for j in range(3, 9):
                for i in range(w):
                    if (j + i // 2) % 3 != 2: put(x + i, y + j, jit(BANDAGE if j % 2 else BANDAGE_D, 5))
            if k == "front": put(x + 1, y + 5, STAIN); put(x + 2, y + 5, STAIN_D); put(x + 2, y + 6, STAIN)
arm(40, 16, 40, 32, "rubber"); arm(32, 48, 48, 48, "bandage")

# --- 다리: 카고 바지, 코트 자락, 타이어 무릎 보호대, 테이프 감은 장화
def leg(u, v, su, sv, side):
    L = face_rects(u, v, 4, 12, 4)
    for k, (x, y, w, h) in L.items():
        if k == "top": rect(x, y, w, h, PANTS, 4); continue
        if k == "bottom": rect(x, y, w, h, SOLE, 2); continue
        rect(x, y, w, h, PANTS, 5)
        rect(x, y + 8, w, 4, BOOT, 3); rect(x, y + 11, w, 1, SOLE, 2)
        for i in range(w): put(x + i, y + 9, TAPE if (i + (k == "front")) % 3 else TAPE_D)
    x, y, w, h = L[side]; rect(x, y + 3, 3, 3, PANTS_D, 3); put(x + 1, y + 3, POUCH)   # 카고 주머니
    S = face_rects(su, sv, 4, 12, 4)
    for k in ("front", "back", "right", "left"):
        x, y, w, h = S[k]
        for j in range(0, 3):                                                # 코트 자락
            for i in range(w):
                if k == "front" and ((u == 0 and i == 3) or (u != 0 and i == 0)): continue
                put(x + i, y + j, jit(COAT if j < 2 else COAT_D, 5))
        if k == "front":
            rect(x, y + 5, 4, 2, RUBBER, 2); put(x + 1, y + 5, RUBBER_L); put(x + 3, y + 6, RUBBER_L)
            stains(x, y + 2, 4, 6, 2)
leg(0, 16, 0, 32, "right"); leg(16, 48, 0, 48, "left")

# ---------------------------------------------------------------- 추가 상자 (머리 · 어깨 · 배낭). 모델 좌표: y 아래 +, 앞 -z
CANVAS, CANVAS_D, CANVAS_L = C("4c4a36"), C("38362a"), C("5e5c46")
TARP, ROPE = C("4a5868"), C("9a8a62")
REBAR, STEEL = C("6a4a36"), C("4a4c50")
JERRY = C("4e5a3a")
WOOD = C("6a4a2e")
SPRAY = C("d8782a")
def tex_plain(c, k=5, edge=None, rusty=0):
    def f(w, h, face):
        im = Image.new("RGB", (w, h))
        for j in range(h):
            for i in range(w):
                v = jit(c, k)
                if rusty and R.random() < rusty: v = jit(RUST, 8)
                im.putpixel((i, j), v)
        if edge:
            for i in range(w): im.putpixel((i, 0), edge)
        return im
    return f
def tex_pack(w, h, face):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), jit(CANVAS, 5))
    for i in range(w): im.putpixel((i, 0), CANVAS_L); im.putpixel((i, h - 1), CANVAS_D)
    if face in ("left", "right") and w > 3:
        for j in range(3, min(h, 6)):
            for i in range(1, 3): im.putpixel((i, j), TAPE)                    # 테이프 땜질
    return im
def tex_sign(w, h, face):
    """골함석 판 + 주황 스프레이 저울(거래 표시). 실제 상표 아님"""
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w):
            c = PLATE if i % 2 == 0 else PLATE_D
            if R.random() < 0.18: c = RUST
            im.putpixel((i, j), jit(c, 6))
    if face == "back" and w >= 8 and h >= 6:
        ox, oy = (w - 8) // 2, (h - 6) // 2
        art = ["..X.....", ".XXXXXX.", "..X.....", ".....X..", ".XXXXXX.", ".....X.."]   # 맞바꿈 화살표(거래 표시)
        for j, row in enumerate(art):
            for i, ch in enumerate(row):
                if ch == "X": im.putpixel((ox + i, oy + j), jit(SPRAY, 10))
    return im
def tex_tarp(w, h, face):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), jit(TARP if (i // 2) % 4 else sh(TARP, 0.85), 4))
    if face in ("front", "back", "top", "bottom"):
        for j in range(h): im.putpixel((2, j), ROPE); im.putpixel((w - 3, j), ROPE)
    return im
def tex_wire(w, h, face):
    im = Image.new("RGB", (w, h), (0, 0, 0))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), jit(STEEL, 6) if (i + j) % 2 == 0 else jit(sh(STEEL, 0.6), 4))
    for _ in range(max(1, w * h // 5)): im.putpixel((R.randrange(w), R.randrange(h)), C("9a9ca0"))
    return im
def tex_rubber(w, h, face):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), RUBBER_L if (i + j) % 3 == 0 else RUBBER)
    return im
def tex_jerry(w, h, face):
    im = tex_plain(JERRY, 5, rusty=0.12)(w, h, face)
    if face in ("left", "right", "front", "back") and h > 3:
        for i in range(w): im.putpixel((i, h // 2), sh(JERRY, 0.75))            # X자 대신 가로 홈(표시 없음)
    return im
BOX = [
    # 머리: 방독면 필터 통 2개
    ("filter_r", (-3.6, -2.6, -5.6), (-1.6, -0.6, -4.5), tex_plain(C("4a5a3a"), 4, C("5c6c4a"))),
    ("filter_l", (1.6, -2.6, -5.6), (3.6, -0.6, -4.5), tex_plain(C("4a5a3a"), 4, C("5c6c4a"))),
    # 오른 어깨: 타이어 고무 어깨받이
    ("pauldron", (-8.6, -0.8, -2.6), (-3.6, 2.6, 2.6), tex_rubber),
    # 배낭
    ("pack", (-4.5, 0.5, 2.0), (4.5, 10.5, 6.5), tex_pack),
    ("sign", (-4.0, 1.2, 6.5), (4.0, 7.2, 7.0), tex_sign),
    ("tarp", (-6.0, -2.5, 2.5), (6.0, 0.5, 5.5), tex_tarp),
    ("rebar_r", (-4.6, -6.0, 7.0), (-3.6, 11.0, 8.0), tex_plain(REBAR, 6, rusty=0.3)),
    ("rebar_l", (3.6, -6.0, 7.0), (4.6, 11.0, 8.0), tex_plain(REBAR, 6, rusty=0.3)),
    ("rebar_top", (-4.6, -6.0, 7.0), (4.6, -5.0, 8.0), tex_plain(REBAR, 6, rusty=0.3)),
    ("jerry", (4.5, 3.5, 2.5), (7.5, 10.0, 6.0), tex_jerry),
    ("jerry_cap", (5.5, 2.8, 4.8), (6.5, 3.5, 5.8), tex_plain(C("2a2a2a"), 2)),
    ("wire", (-7.6, 1.5, 3.0), (-4.5, 6.0, 6.0), tex_wire),
    ("crowbar", (-5.6, -3.0, 6.2), (-4.8, 10.5, 7.0), tex_plain(STEEL, 4)),
    ("crowbar_tip", (-6.4, -3.0, 6.2), (-5.6, -2.2, 7.0), tex_plain(C("7a2a22"), 4)),
    ("gun_barrel", (5.2, -8.0, 6.6), (6.2, 1.5, 7.6), tex_plain(C("2c2e30"), 3)),
    ("gun_tape", (5.1, -3.0, 6.5), (6.3, -1.8, 7.7), tex_plain(TAPE, 3)),
    ("gun_stock", (5.0, 1.5, 6.4), (6.4, 9.0, 7.8), tex_plain(WOOD, 6)),
    ("can1", (-3.0, 10.5, 4.0), (-1.5, 12.5, 5.5), tex_plain(C("8a8a84"), 6, rusty=0.25)),
    ("can2", (-0.5, 10.5, 4.0), (1.0, 12.0, 5.5), tex_plain(C("8a8a84"), 6, rusty=0.25)),
    ("can3", (2.0, 10.5, 4.0), (3.5, 13.0, 5.5), tex_plain(C("8a8a84"), 6, rusty=0.25)),
]
TEX_CACHE = {}
def box_tex(name, fn, w, h, face):
    k = (name, face, w, h)
    if k not in TEX_CACHE: TEX_CACHE[k] = fn(max(1, round(w)), max(1, round(h)), face)
    return TEX_CACHE[k]

# ---------------------------------------------------------------- 사람 모델 상자 (모델 좌표 px)
def uvface(u, v, w, h, d, face, img_):
    x, y, ww, hh = face_rects(u, v, w, h, d)[face]
    return img_.crop((x, y, x + ww, y + hh)).convert("RGBA")
PARTS = [  # (from, to, uv u,v, 크기 w,h,d, 부풀림)
    ((-4, -8, -4), (4, 0, 4), (0, 0), (8, 8, 8), 0),
    ((-4, -8, -4), (4, 0, 4), (32, 0), (8, 8, 8), 0.5),
    ((-4, 0, -2), (4, 12, 2), (16, 16), (8, 12, 4), 0),
    ((-4, 0, -2), (4, 12, 2), (16, 32), (8, 12, 4), 0.25),
    ((-8, 0, -2), (-4, 12, 2), (40, 16), (4, 12, 4), 0),
    ((-8, 0, -2), (-4, 12, 2), (40, 32), (4, 12, 4), 0.25),
    ((4, 0, -2), (8, 12, 2), (32, 48), (4, 12, 4), 0),
    ((4, 0, -2), (8, 12, 2), (48, 48), (4, 12, 4), 0.25),
    ((-4, 12, -2), (0, 24, 2), (0, 16), (4, 12, 4), 0),
    ((-4, 12, -2), (0, 24, 2), (0, 32), (4, 12, 4), 0.25),
    ((0, 12, -2), (4, 24, 2), (16, 48), (4, 12, 4), 0),
    ((0, 12, -2), (4, 24, 2), (0, 48), (4, 12, 4), 0.25),
]
def quads(view, with_pack=True):
    """보이는 면들: (깊이, 화면 x0, y0, x1, y1, 그림) — 깊이 큰 것(먼 것)부터 그림"""
    q = []
    def add(f, t, imf):
        (x0, y0, z0), (x1, y1, z1) = f, t
        if view == "front": q.append((z0, x0, y0, x1, y1, imf("front")))
        elif view == "back": q.append((-z1, -x1, y0, -x0, y1, imf("back")))
        else: q.append((x0, -z1, y0, -z0, y1, imf("right")))            # 오른쪽 옆: 앞(-z)이 화면 오른쪽
    for f, t, (u, v), (w, h, d), inf in PARTS:
        f2 = tuple(a - inf for a in f); t2 = tuple(b + inf for b in t)
        add(f2, t2, lambda face, u=u, v=v, w=w, h=h, d=d: uvface(u, v, w, h, d, face, img))
    if with_pack:
        for name, f, t, fn in BOX:
            w = abs(t[0] - f[0]); h = abs(t[1] - f[1]); d = abs(t[2] - f[2])
            def imf(face, name=name, fn=fn, w=w, h=h, d=d):
                ww = w if face in ("front", "back") else d
                return box_tex(name, fn, ww, h, face).convert("RGBA")
            add(f, t, imf)
    return sorted(q, key=lambda e: -e[0])
def render(view, S=12, pad=40):
    W, H = 26 * S + 2 * pad, 34 * S + 2 * pad
    out = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ox, oy = W // 2, pad + 10 * S
    for _, x0, y0, x1, y1, im in quads(view):
        w = max(1, round((x1 - x0) * S)); h = max(1, round((y1 - y0) * S))
        t = im.resize((w, h), Image.NEAREST)
        if view == "back" and im.size[0] > 0: pass
        out.alpha_composite(t, (round(ox + x0 * S), round(oy + y0 * S)))
    return out
def font(sz):
    for f in ("/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf", "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"):
        try: return ImageFont.truetype(f, sz)
        except Exception: pass
if __name__ == "__main__":
    out_dir = sys.argv[1] if len(sys.argv) > 1 else HERE
    img.save(os.path.join(out_dir, "caravan_merchant_skin_v2.png"))
    views = [render(v) for v in ("front", "right", "back")]
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    sheet = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sheet)
    x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=font(22), fill=(230, 230, 235), anchor="mm")
        sheet.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), "캐러밴\n상인", font=font(15), fill=(200, 200, 205))
    sheet.save(os.path.join(out_dir, "caravan_merchant_concept_3view_v2.png"))
    img.resize((512, 512), Image.NEAREST).save(os.path.join(out_dir, "caravan_merchant_skin_v2_x8.png"))
    print("ok", sheet.size)

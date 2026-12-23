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

# ---------------------------------------------------------------- 스킨
SKIN, SKIN_D = C("c69670"), C("a87a5a")
HAIR, BEARD = C("3a2c22"), C("5c4636")
PONCHO, PONCHO_D, PONCHO_L = C("8e7656"), C("6e5c42"), C("a8906a")
BAND1, BAND2 = C("8a3a2a"), C("c8a860")
SHIRT, SHIRT_D = C("58604a"), C("444a38")
GLOVE = C("34302c")
PANTS, PANTS_D = C("64624f"), C("4c4a3c")
PATCH1, PATCH2 = C("845f46"), C("5a6478")
BOOT, SOLE = C("4e3a2a"), C("2c241e")
STRAP, BUCKLE = C("46392a"), C("a09678")
MASK, MASK_D = C("c4c0b6"), C("9e9a90")
GOG_STRAP, GOG_RIM, GOG_LENS = C("3c342c"), C("46464a"), C("b2803a")

img = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); px = img.load()
def rect(x, y, w, h, c, k=5):
    for j in range(y, y + h):
        for i in range(x, x + w): px[i, j] = jit(c, k) + (255,)
def put(x, y, c): px[x, y] = c + (255,)
def face_rects(u, v, w, h, d):
    """상자 UV 자리: top, bottom, right, front, left, back → (x, y, w, h)"""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}

# --- 머리 (0,0) 8×8×8
H = face_rects(0, 0, 8, 8, 8)
for k, (x, y, w, h) in H.items(): rect(x, y, w, h, SKIN, 4)
for k in ("top", "back", "right", "left"):
    x, y, w, h = H[k]; rect(x, y, w, h if k == "top" else 3, HAIR, 4)
x, y, w, h = H["back"]; rect(x, y + 3, w, 2, HAIR, 4)
for k in ("right", "left"):
    x, y, w, h = H[k]; rect(x, y + 3, 2 if k == "left" else 2, 2, HAIR, 3)
fx, fy, _, _ = H["front"]
rect(fx, fy, 8, 2, HAIR, 4)                                             # 앞머리
for i in (1, 2, 5, 6): put(fx + i, fy + 4, (236, 232, 224))             # 눈 흰자
for i in (2, 5): put(fx + i, fy + 4, C("3c2a1e"))                      # 눈동자
for i in (1, 2, 5, 6): put(fx + i, fy + 3, sh(HAIR, 1.2))               # 눈썹
put(fx + 3, fy + 5, SKIN_D); put(fx + 4, fy + 5, SKIN_D)                # 코 그늘
for i in range(1, 7): put(fx + i, fy + 7, jit(BEARD, 6))               # 수염
for i in (0, 7): put(fx + i, fy + 6, jit(BEARD, 6)); put(fx + i, fy + 7, jit(BEARD, 6))
for i in range(2, 6): put(fx + i, fy + 6, jit(BEARD, 6))
put(fx + 3, fy + 6, C("6a3a32")); put(fx + 4, fy + 6, C("6a3a32"))      # 입
for k, cols in (("right", (5, 6, 7)), ("left", (0, 1, 2))):            # 옆얼굴: 구레나룻 · 수염 · 귀
    x, y, w, h = H[k]
    for c in cols:
        for r in (5, 6, 7): put(x + c, y + r, jit(BEARD, 6))
    fc = cols[-1] if k == "right" else cols[0]
    for r in (3, 4): put(x + fc, y + r, jit(BEARD, 6))
    ec = 3 if k == "right" else 4
    put(x + ec, y + 4, SKIN_D); put(x + ec, y + 3, sh(SKIN, 1.05))
# --- 모자 층 (32,0): 이마의 고글 + 끈
HT = face_rects(32, 0, 8, 8, 8)
hx, hy, _, _ = HT["front"]
for i in range(8): put(hx + i, hy + 2, GOG_STRAP)
for i in (1, 2, 5, 6): put(hx + i, hy + 1, GOG_RIM); put(hx + i, hy + 2, GOG_LENS if i in (2, 5) else GOG_RIM)
put(hx + 1, hy + 2, GOG_RIM); put(hx + 6, hy + 2, GOG_RIM); put(hx + 2, hy + 1, sh(GOG_LENS, 1.25)); put(hx + 5, hy + 1, sh(GOG_LENS, 1.25))
put(hx + 3, hy + 2, GOG_RIM); put(hx + 4, hy + 2, GOG_RIM)
for k in ("right", "left", "back"):
    x, y, w, h = HT[k]
    for i in range(w): put(x + i, y + 2, GOG_STRAP)
rbx, rby, _, _ = HT["back"]; put(rbx + 3, rby + 2, BUCKLE); put(rbx + 4, rby + 2, BUCKLE)

# --- 몸통 (16,16) 8×12×4: 판초 아래 셔츠
B = face_rects(16, 16, 8, 12, 4)
for k, (x, y, w, h) in B.items(): rect(x, y, w, h, SHIRT, 4)
bx, by, _, _ = B["front"]
for i in range(8): put(bx + i, by + 10, STRAP); put(bx + i, by + 11, PANTS)    # 허리띠 · 바지
put(bx + 3, by + 10, BUCKLE); put(bx + 4, by + 10, BUCKLE)
# --- 겉옷 층 (16,32): 판초 (위 9줄) · 술 · 마스크 · 배낭 끈
J = face_rects(16, 32, 8, 12, 4)
def poncho(x, y, w, h, side=False):
    for j in range(h):
        for i in range(w):
            c = PONCHO
            if j in (5, 6): c = BAND1 if (i + j) % 3 else BAND2             # 짠 띠
            elif (i * 3 + j * 5) % 11 == 0: c = PONCHO_D
            elif j == 0: c = PONCHO_L
            put(x + i, y + j, jit(c, 5))
for k in ("front", "back", "right", "left"):
    x, y, w, h = J[k]
    poncho(x, y, w, 9)
    for i in range(w):                                                   # 술 (끝이 들쭉날쭉)
        if i % 2 == 0: put(x + i, y + 9, jit(PONCHO_D, 4))
x, y, w, h = J["top"]; poncho(x, y, w, h)
jx, jy, _, _ = J["front"]
for j in range(0, 9): put(jx + 3, jy + j, (0, 0, 0)) if False else None
for j in range(1, 9):                                                    # 앞트임: 안의 셔츠
    px[jx + 3, jy + j] = (0, 0, 0, 0); px[jx + 4, jy + j] = (0, 0, 0, 0)
for i in range(1, 7): put(jx + i, jy + 0, jit(MASK, 3))                  # 목에 건 방진 마스크
for i in range(2, 6): put(jx + i, jy + 1, jit(MASK_D, 3))
for j in range(0, 9): put(jx + 1, jy + j, jit(STRAP, 3)); put(jx + 6, jy + j, jit(STRAP, 3))   # 배낭 끈
put(jx + 1, jy + 5, BUCKLE); put(jx + 6, jy + 5, BUCKLE)
bkx, bky, _, _ = J["back"]
for j in range(0, 9): put(bkx + 1, bky + j, jit(STRAP, 3)); put(bkx + 6, bky + j, jit(STRAP, 3))

# --- 팔: 오른팔 (40,16) / 왼팔 (32,48) 4×12×4, 소매 층 (40,32) / (48,48)
def arm(u, v, su, sv):
    A = face_rects(u, v, 4, 12, 4)
    for k, (x, y, w, h) in A.items():
        if k in ("top",): rect(x, y, w, h, SHIRT, 4); continue
        if k == "bottom": rect(x, y, w, h, GLOVE, 3); continue
        rect(x, y, w, h, SHIRT, 4)
        rect(x, y + 8, w, 4, GLOVE, 3)                                     # 손가락 없는 장갑
        for i in range(w): put(x + i, y + 11, SKIN if i % 2 == 0 else SKIN_D)
        rect(x, y + 6, w, 2, SHIRT_D, 3)                                   # 걷은 소매
    S = face_rects(su, sv, 4, 12, 4)
    for k in ("front", "back", "right", "left", "top"):
        x, y, w, h = S[k]
        hh = h if k == "top" else 4
        for j in range(hh):
            for i in range(w):
                c = PONCHO_L if j == 0 else PONCHO
                if k != "top" and j == 3 and i % 2 == 1: continue          # 판초 자락 술
                put(x + i, y + j, jit(c, 5))
arm(40, 16, 40, 32); arm(32, 48, 48, 48)

# --- 다리: 오른다리 (0,16) / 왼다리 (16,48), 바지 층 (0,32) / (0,48)
def leg(u, v, su, sv, patch):
    L = face_rects(u, v, 4, 12, 4)
    for k, (x, y, w, h) in L.items():
        if k == "top": rect(x, y, w, h, PANTS, 4); continue
        if k == "bottom": rect(x, y, w, h, SOLE, 2); continue
        rect(x, y, w, h, PANTS, 4)
        rect(x, y + 8, w, 4, BOOT, 3); rect(x, y + 11, w, 1, SOLE, 2)
        for i in range(w): put(x + i, y + 8, sh(BOOT, 1.2))               # 부츠 목
    x, y, w, h = L["front"]; rect(x, y + 4, 3, 3, patch, 4)              # 무릎 덧댄 천
    put(x, y + 4, sh(patch, 0.7)); put(x + 2, y + 6, sh(patch, 0.7))
    x, y, w, h = L["right" if u == 0 else "left"]; rect(x + 1, y + 2, 2, 3, PANTS_D, 3)   # 옆 주머니
leg(0, 16, 0, 32, PATCH1); leg(16, 48, 0, 48, PATCH2)

# ---------------------------------------------------------------- 배낭 (몸통에 붙는 상자, 모델 좌표: y 아래 +, 앞 -z, 몸통 뒷면 z = +2)
BAG, BAG_D, BAG_L = C("5e5a3e"), C("46432e"), C("74704e")
FRAME, ROLL, ROLL_B = C("8a8a8e"), C("7a3830"), C("2e2a26")
POT, CABLE, CABLE2, UMB, CAN = C("3e3e42"), C("c06a2a"), C("2a2a2a"), C("2e3a58"), C("b8b8bc")
def tex_plain(c, k=5, edge=None):
    def f(w, h, face):
        im = Image.new("RGB", (w, h))
        for j in range(h):
            for i in range(w): im.putpixel((i, j), jit(c, k))
        if edge:
            for i in range(w): im.putpixel((i, 0), edge); im.putpixel((i, h - 1), sh(edge, 0.9))
        return im
    return f
def tex_bag(w, h, face):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), jit(BAG, 5))
    for i in range(w): im.putpixel((i, 0), BAG_L); im.putpixel((i, h - 1), BAG_D)
    if face == "back":                                                   # 손으로 그린 주전자 + 주머니 덮개
        for i in range(w): im.putpixel((i, 2), BAG_D); im.putpixel((i, 3), BAG_D)
        kx, ky = w // 2 - 2, 5
        ink = C("d8c89a")
        for (a, b) in [(1, 0), (2, 0), (0, 1), (3, 1), (0, 2), (1, 2), (2, 2), (3, 2), (4, 1), (5, 0), (-1, 1)]:
            if 0 <= kx + a < w and 0 <= ky + b < h: im.putpixel((kx + a, ky + b), ink)
        for (a, b) in [(1, 3), (2, 3)]:
            if 0 <= ky + b < h: im.putpixel((kx + a, ky + b), ink)
        for j in range(5, h - 1): im.putpixel((0, j), BAG_D); im.putpixel((w - 1, j), BAG_D)
    if face in ("left", "right"):
        for j in range(2, h - 2): im.putpixel((w // 2, j), BAG_D)
    return im
def tex_roll(w, h, face):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), jit(ROLL if (i // 2) % 3 else sh(ROLL, 0.8), 4))
    if face in ("front", "back", "top", "bottom"):
        for j in range(h): im.putpixel((2, j), ROLL_B); im.putpixel((w - 3, j), ROLL_B)   # 묶은 끈
    return im
def tex_cable(w, h, face):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), CABLE if (i + j) % 3 else CABLE2)
    return im
BOX = [  # (이름, from, to, 칠하기)
    ("bag", (-4.5, 0.5, 2.0), (4.5, 11.0, 6.5), tex_bag),
    ("bag_pocket", (-3.0, 5.0, 6.5), (3.0, 10.0, 7.5), tex_plain(BAG_D, 4, BAG_L)),
    ("roll", (-6.0, -2.5, 2.5), (6.0, 0.5, 5.5), tex_roll),
    ("rod_r", (-4.5, -6.0, 7.5), (-3.5, 11.0, 8.5), tex_plain(FRAME, 4)),
    ("rod_l", (3.5, -6.0, 7.5), (4.5, 11.0, 8.5), tex_plain(FRAME, 4)),
    ("rod_top", (-4.5, -6.0, 7.5), (4.5, -5.0, 8.5), tex_plain(FRAME, 4)),
    ("pot", (4.5, 6.0, 3.0), (7.5, 9.0, 6.0), tex_plain(POT, 4, C("56565c"))),
    ("pot_lid", (4.3, 5.5, 2.8), (7.7, 6.0, 6.2), tex_plain(C("56565c"), 3)),
    ("cable", (-7.0, 3.0, 3.0), (-4.5, 7.0, 6.0), tex_cable),
    ("umbrella", (-5.6, -4.0, 6.4), (-4.6, 10.0, 7.4), tex_plain(UMB, 4)),
    ("umb_hook", (-5.6, 10.0, 6.0), (-4.6, 11.0, 7.4), tex_plain(C("2a2a2a"), 2)),
    ("can1", (-3.0, 11.0, 4.0), (-1.5, 13.0, 5.5), tex_plain(CAN, 6)),
    ("can2", (-0.5, 11.0, 4.0), (1.0, 12.5, 5.5), tex_plain(CAN, 6)),
    ("can3", (2.0, 11.0, 4.0), (3.5, 13.5, 5.5), tex_plain(C("a83a2e"), 6)),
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
    img.save(os.path.join(out_dir, "caravan_merchant_skin.png"))
    views = [render(v) for v in ("front", "right", "back")]
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    sheet = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sheet)
    x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=font(22), fill=(230, 230, 235), anchor="mm")
        sheet.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), "캐러밴\n상인", font=font(15), fill=(200, 200, 205))
    sheet.save(os.path.join(out_dir, "caravan_merchant_concept_3view.png"))
    img.resize((512, 512), Image.NEAREST).save(os.path.join(out_dir, "caravan_merchant_skin_x8.png"))
    print("ok", sheet.size)

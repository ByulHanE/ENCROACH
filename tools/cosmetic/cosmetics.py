"""치장 26종 — 모델(JSON) · 그림 · 의상 그림 · 아이콘 · 언어 · 3면도 미리보기. python3 tools/cosmetic/cosmetics.py [이름...]
 실존 상표 · 글씨 · 캐릭터 없음. 칸: 머리 HEAD · 얼굴 FACE · 몸 BODY · 의상 OUTFIT (cosmetic/Cosmetics.java LIST 와 같은 순서)"""
import sys, json, collections, random
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
from cosframe import *

D = collections.OrderedDict()
def cos(fn): D[fn.__name__] = fn; return fn

def knit(f, c):
    """뜨개 결: 세로 골"""
    f.fill(c)
    for x in range(0, f.w, 2): f.col(x, dk(c, .14))
def speckle(f, cols, n, seed=1):
    r = random.Random(seed)
    for _ in range(n): f.px(r.randrange(f.w), r.randrange(f.h), r.choice(cols))
def camo(f, cols, seed=1, n=None):
    r = random.Random(seed)
    for _ in range(n or max(2, f.w * f.h // 10)):
        x, y, c = r.randrange(f.w), r.randrange(f.h), r.choice(cols)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1), (-1, 0))[: r.randint(2, 5)]: f.px(x + dx, y + dy, c)

# ═════════════════════════════════════════════ 칠하기 도우미 (12/8 · 48: 귀엽고 사랑스럽게 — 파스텔 · 둥근 모양 · 하트 · 별 · 리본)
def hn(x, y, seed=0):
    v = math.sin(x * 12.9898 + y * 78.233 + seed * 37.719) * 43758.5453
    return (v - math.floor(v)) * 2 - 1
def mul(c, k): return (max(0, min(255, int(c[0] * k))), max(0, min(255, int(c[1] * k))), max(0, min(255, int(c[2] * k))), c[3])
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))
def cloth(f, base, noise=0.04, grad=0.12, seed=0, top=False):
    """깔끔한 천 (12/8 · 50): 얼룩 없이 HD 로 부드러운 위아래 명암만"""
    sc = f.T.sc; H, W = f.h * sc, f.w * sc
    for y in range(H):
        g = 1 + grad * 0.5 - grad * (y / max(1, H - 1)) if not top else 1.05
        c = mul(base, g)
        for x in range(W): f.hpx(x, y, c)
def fab(b, base, noise=0.04, grad=0.12, seed=0, under=0.78):
    for k, f in b.f.items():
        if k == "top": cloth(f, mul(base, 1.06), noise, 0, seed, top=True)
        elif k == "bottom": cloth(f, mul(base, under), noise, 0, seed)
        else: cloth(f, base, noise, grad, seed)
def outline(f, c):
    for x in range(f.w): f.px(x, 0, c); f.px(x, f.h - 1, c)
    for y in range(f.h): f.px(0, y, c); f.px(f.w - 1, y, c)
def stitch(f, y, c, step=2):
    for x in range(0, f.w, step): f.px(x, y, c)
def knit2(f, c, seed=0):
    """부드러운 세로 골 (깔끔)"""
    sc = f.T.sc; H, W = f.h * sc, f.w * sc
    for y in range(H):
        for x in range(W): f.hpx(x, y, mul(c, (1.03 if (x // sc) % 2 == 0 else 0.95) * (1.05 - 0.1 * y / max(1, H - 1)) * (0.94 if x % sc == 0 else 1)))
def metal(f, c, seed=0):
    for y in range(f.h):
        for x in range(f.w): f.px(x, y, mul(c, 1.2 - 0.4 * y / max(1, f.h - 1)))
    if f.w > 1 and f.h > 1: f.px(min(f.w - 1, 1), 0, lt(c, .6))
def dots(f, col, step=3, seed=0, pat=None):
    """HD 하트 · 별 무늬를 고르게 흩뿌림"""
    sc = f.T.sc
    for j in range(0, f.h * sc - 3, step * sc):
        for i in range(((j // (step * sc)) % 2) * (step * sc // 2), f.w * sc - 3, step * sc):
            f.spr(i, j, pat or HEART_S, [col, col])
def fluff(b, base, seed=0):
    """북슬 털 (방울 · 꼬리): HD 로 부드러운 둥근 명암 + 잔털 점"""
    for k, f in b.f.items():
        sc = f.T.sc; H, W = f.h * sc, f.w * sc
        for y in range(H):
            for x in range(W):
                dx, dy = (x + 0.5) / W - 0.4, (y + 0.5) / H - 0.35
                g = 1.06 - 0.22 * (dx * dx + dy * dy) - (0.08 if k == "bottom" else 0) + 0.025 * hn(x, y, seed)
                f.hpx(x, y, mul(base, g))
WHITE_GLOW = C("ffffff")
PINK, PINKD, PINKL = C("ff9ab8"), C("e0628c"), C("ffd0de")
MINT, MINTD = C("9fe3c8"), C("5cb89a")
LAV, LAVD = C("c4b2f2"), C("8e78d0")
SKY, SKYD = C("a6d6fa"), C("5e9ed8")
BUTTER, BUTTERD = C("ffe49a"), C("e8b84a")
CREAM, CREAMD = C("fff4e4"), C("e8d6bc")
CHERRY = C("e8485e")
COCOA = C("7a5240")

def pom(c, bone, cx, cy, cz, r, col, group=None, seed=0):
    """둥근 방울: 십자로 겹친 상자 셋"""
    out = []
    for (sx, sy, sz) in ((r * 2, r * 1.6, r * 1.6), (r * 1.6, r * 2, r * 1.6), (r * 1.6, r * 1.6, r * 2)):
        b = c.cube(bone, (cx - sx / 2, cy - sy / 2, cz - sz / 2), (sx, sy, sz), group=group, mat="rubber", rnd=True); fluff(b, col, seed); out.append(b)
    return out
def dome(c, bone, y, half, col, inflate=0.0, mat="cloth", paint=None, group=None):
    """모자 꼭대기를 둥글게: 위에 조금 작은 판을 얹어 볼록하게"""
    d = c.cube(bone, (-half, y - 0.7, -half), (half * 2, 0.7, half * 2), inflate=inflate, mat=mat, group=group, rnd=True)
    if paint: paint(d)
    else: fab(d, col, 0.02, 0.06, 301)
    d["bottom"].fill(CLEAR)
    return d
def bow(c, bone, cx, cy, z, col, s=1.0, back=False, name="bow", tails=True, spring=None):
    """3D 리본: 가운데 매듭 + 양쪽 고리(통통 튐) + 꼬리 두 갈래(펄럭). back = 몸 뒤쪽(+z)에 달림"""
    dz = 1 if back else -1
    zf = z if not back else z
    sp = spring or {"walk": 10, "fwd": 40 * (1 if back else -1), "up": -50, "max": 20, "k": 0.3, "d": 0.16}
    g = c.group(name, bone, (cx, cy, z), spring=sp, wiggle=[1.5, 0, 2, 0.18])
    k = c.cube(bone, (cx - 0.6 * s, cy - 0.6 * s, z + (0 if back else -0.8 * s)), (1.2 * s, 1.2 * s, 0.8 * s), group=g, rnd=True)
    fab(k, mul(col, 0.92), 0.02, 0.06, 201)
    for side in (-1, 1):
        lg = c.group(f"{name}_l{side}", bone, (cx + side * 0.6 * s, cy, z), parent=g, rot=(0, 0, side * 8),
                     spring={"walk": side * 6, "sway": 8, "max": 14, "k": 0.28, "d": 0.14}, wiggle=[0, 2, side * 3, 0.16, side])
        x0 = cx + (0.4 * s if side > 0 else -2.6 * s)
        lp = c.cube(bone, (x0, cy - 1.0 * s, z + (0.1 if back else -0.7 * s)), (2.2 * s, 2.0 * s, 0.6 * s), group=lg, rnd=False)
        fab(lp, col, 0.02, 0.18, 202 + side)
        for kf in ("front", "back"):                                                  # 리본 고리 모양: 바깥은 둥글게 부풀고 매듭 쪽은 오므라듦
            f = lp[kf]; sc = f.T.sc; W, H = f.w * sc, f.h * sc
            outer_right = (side > 0) == (kf == ("front" if not back else "back"))
            for yy in range(H):
                for xx in range(W):
                    t = (xx + 0.5) / W if outer_right else 1 - (xx + 0.5) / W        # 0 = 매듭 쪽, 1 = 바깥
                    v = abs((yy + 0.5) / H - 0.5) * 2
                    half = 0.32 + 0.68 * math.sin(min(1.0, t * 1.15) * math.pi * 0.62)
                    if v > half or (t > 0.86 and v > 0.86 * (1.2 - t) * 4): f.hpx(xx, yy, CLEAR)
                    elif v > half - 0.18 or t < 0.08: f.hpx(xx, yy, mul(col, 0.82))
            f = lp["back" if back else "front"]
            f.spr(W // 2 - 1, H // 2 - 1, ["11", "11"], [lt(col, .35)])
        if tails:
            tg = c.group(f"{name}_t{side}", bone, (cx + side * 0.3 * s, cy + 0.5 * s, z), parent=g, rot=(0, 0, side * 22), hang=0.6,
                         spring={"fwd": 80 * (1 if back else -0.4), "walk": 12, "side": 40, "max": 40, "k": 0.24, "d": 0.14}, wiggle=[5, 0, 6, 0.3, side * 1.3])
            tl = c.cube(bone, (cx + side * 0.3 * s - 0.45 * s, cy + 0.5 * s, z + (0.1 if back else -0.5 * s)), (0.9 * s, 2.2 * s, 0.3), group=tg)
            fab(tl, col, 0.02, 0.2, 204 + side)
            for ff in (tl["front"], tl["back"]): ff.px(0, ff.h - 1, CLEAR) if side < 0 else ff.px(ff.w - 1, ff.h - 1, CLEAR)
    return g
def sparkle(c, bone, x, y, z, period=3.0, phase=0.0, col=None, group=None, face="front", size=1.2):
    """반짝 별 (가끔 빛남)"""
    g = c.cube(bone, (x, y, z), (size, size, 0), group=group, glow={"base": 0.0, "flash": [period, 0.5, phase, 1.0]})
    ff = g[face]; ff.fill(CLEAR); g["back" if face == "front" else "front"].fill(CLEAR)
    ff.spr(0, 0, STAR if ff.w * ff.T.sc >= 5 else SPARK, [col or C("fff6c0"), col or C("fff6c0")])
    return g

# ═════════════════════════════════════════════ 머리
# ═════════════════════════════════════════════ 얼굴
def lens_flash(c, x0, y0, z, w, h, period=5.0, strength=0.9, col=WHITE_GLOW):
    for i in range(3):
        g = c.cube("head", (x0 + i * w / 3, y0, z - 0.02), (max(0.5, w / 3), h, 0), glow={"base": 0, "flash": [period, 0.45, i * 0.09, strength]})
        f = g["front"]; f.fill(CLEAR)
        sc = f.T.sc
        for y in range(f.h * sc):
            for x in range(f.w * sc):
                if (x + y) % 4 == 0: f.hpx(x, y, col)
        g["back"].fill(CLEAR)
def temples(c, col):
    for x in (-4.56, 4.56):
        a = c.cube("head", (x, -5, -4.5), (0, 1, 4)); a["right"].fill(col); a["left"].fill(col)
        a["right"].px(3, 0, lt(col, .3)); a["left"].px(3, 0, lt(col, .3))
# ═════════════════════════════════════════════ 몸
# ═════════════════════════════════════════════ 장신구 (12/8 · 50: 큼직하고 말랑한 · 귀여운 소품)
def cute_face(f, hx, hy, gap=10, eye=None, blush=True, mouth="smile", big=False):
    """HD 귀여운 얼굴: 동그란 눈(하이라이트) · 볼터치 · 입 — hx, hy = 두 눈 가운데 (면 안 HD 좌표)"""
    E = eye or C("2a2026")
    ew = 3 if big else 2; eh = 4 if big else 3
    for sx in (-1, 1):
        x0 = hx + sx * gap // 2 - ew // 2
        for j in range(eh):
            for i in range(ew):
                if not ((j == 0 or j == eh - 1) and (i == 0 or i == ew - 1) and big): f.hpx(x0 + i, hy + j, E)
        f.hpx(x0, hy, C("ffffff"))
        if blush:
            for i in range(3): f.hpx(x0 - 1 + i + sx, hy + eh + 1, C("ff9ab8")); f.hpx(x0 + i + sx, hy + eh + 2, C("ffb8cc"))
    my = hy + eh + 1
    if mouth == "smile": f.spr(hx - 2, my, ["1001", "0110"], [C("6a3a3a")])
    elif mouth == "cat": f.spr(hx - 3, my, ["1001001", "0110110"], [C("6a3a3a")])
    elif mouth == "o": f.spr(hx - 1, my, ["11", "11"], [C("c84a6a")])
def ring(f, cx, cy, r0, r1, col, fill=None):
    """HD 동그란 테 (속 채우기 선택)"""
    for y in range(int(cy - r1 - 1), int(cy + r1 + 2)):
        for x in range(int(cx - r1 - 1), int(cx + r1 + 2)):
            d = ((x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2) ** 0.5
            if r0 <= d < r1: f.hpx(x, y, col)
            elif d < r0 and fill is not None: f.hpx(x, y, fill)

def lens_flash(c, x0, y0, z, w, h, period=5.0, strength=0.9, col=WHITE_GLOW):
    for i in range(3):
        g = c.cube("head", (x0 + i * w / 3, y0, z - 0.02), (max(0.5, w / 3), h, 0), glow={"base": 0, "flash": [period, 0.45, i * 0.09, strength]})
        f = g["front"]; f.fill(CLEAR)
        sc = f.T.sc
        for y in range(f.h * sc):
            for x in range(f.w * sc):
                if (x + y) % 4 == 0: f.hpx(x, y, col)
        g["back"].fill(CLEAR)

def blob(c, bone, cx, cy, cz, rx, ry, rz, col, layers=4, group=None, half="full", shade=0.16, paint=None, mat="smooth", hi=None):
    """둥근 덩어리 (12/8 · 51): 가로로 얇게 썬 판을 쌓아 타원체처럼 — 판마다 모서리를 둥글게 깎고, 위는 밝고 아래는 그늘.
    half = "top"(위 반쪽 · 돔) / "bottom" / "full". 돌려주는 값 = 판 상자 목록 (위에서 아래로)"""
    y_top, y_bot = (cy - ry, cy + ry) if half == "full" else ((cy - ry, cy) if half == "top" else (cy, cy + ry))
    hl = hi or lt(col, .22)
    out = []
    for i in range(layers):
        ya, yb = y_top + (y_bot - y_top) * i / layers, y_top + (y_bot - y_top) * (i + 1) / layers
        ym = (ya + yb) / 2
        f = max(0.18, math.sqrt(max(0.0, 1 - ((ym - cy) / ry) ** 2)))
        if half == "top" and i == layers - 1: f = 1.0
        if half == "bottom" and i == 0: f = 1.0
        w, d = 2 * rx * f, 2 * rz * f
        b = c.cube(bone, (cx - w / 2, ya, cz - d / 2), (w, yb - ya, d), group=group, mat=mat, rnd=True)
        tv = (ym - y_top) / max(1e-6, (y_bot - y_top))
        base = mix(hl, col, min(1, tv * 1.6)) if tv < 0.6 else mix(col, mul(col, 1 - shade), (tv - 0.6) / 0.4)
        for k_, ff in b.f.items():
            if k_ == "top": hd_paint(ff, lambda u, v, base=base: mix(lt(base, .12), base, min(1, ((u - 0.5) ** 2 + (v - 0.5) ** 2) * 3)))
            elif k_ == "bottom": ff.fill(mul(base, 0.82))
            else: hd_paint(ff, lambda u, v, base=base: mix(lt(base, .06), mul(base, 0.96), abs(u - 0.5) * 2))
        if paint: paint(b, i)
        out.append(b)
    return out

def paint_all(b, fn):
    for k, f in b.f.items(): fn(f, k)
def soft(b, col, grad=0.12):
    """깔끔한 말랑 칠 (윗면 밝게, 아랫면 살짝 어둡게)"""
    fab(b, col, 0, grad)
def hd_mask(f, keep):
    """keep(u, v) 가 거짓인 HD 점은 비움 (u, v = 0~1)"""
    sc = f.T.sc; W, H = f.w * sc, f.h * sc
    for y in range(H):
        for x in range(W):
            if not keep((x + 0.5) / W, (y + 0.5) / H): f.hpx(x, y, CLEAR)
def hd_paint(f, fn):
    """fn(u, v) → 색 또는 None (그대로)"""
    sc = f.T.sc; W, H = f.w * sc, f.h * sc
    for y in range(H):
        for x in range(W):
            c_ = fn((x + 0.5) / W, (y + 0.5) / H)
            if c_ is not None: f.hpx(x, y, c_)
def hood(c, col, inner=None, face_hole=True, y0=-9.2, size=(10, 9.6, 9.8), name=None, paint=None):
    """머리를 폭 감싸는 후드 껍데기 (앞은 얼굴 구멍)"""
    w, h, d = size
    hb = c.cube("head", (-w / 2, y0, -d / 2 - 0.2), (w, h, d), group=name, mat="rubber")
    soft(hb, col, 0.1)
    if paint: paint(hb)
    fr = hb["front"]
    if face_hole:
        hd_paint(fr, lambda u, v: CLEAR if (0.16 < u < 0.84 and v > 0.2) else ((inner or mul(col, 0.85)) if (0.12 < u < 0.88 and v > 0.16) else None))
    hb["bottom"].fill(CLEAR)
    return hb
def eye_ball(c, bone, x, y, z, r, group, iris=C("2a2026"), blink=None, look=None):
    """동그란 눈알 (흰자 + 눈동자, 눈동자는 깜빡)"""
    e = c.cube(bone, (x - r, y - r, z - r), (2 * r, 2 * r, 2 * r), group=group, rnd=True); fab(e, C("ffffff"), 0, 0.06)
    pg = c.group(group + "_p", bone, (x, y, z - r), parent=group, blink=blink) if blink else group
    p = c.cube(bone, (x - r * 0.45, y - r * 0.5, z - r - 0.15), (r * 0.9, r, 0.2), group=pg, rnd=True); p.all(iris); p["front"].hpx(0, 0, C("ffffff"))
    return e

# ═════════════════════════════════════════════ 도트 칠하기 (12/8 · 51): 마크 기본 도트 느낌 — 한 칸 = 2×2 점, 잡티 없이 깔끔한 면 (개구리 비니 기준)
DD = 2
INK, WH = C("263452"), C("ffffff")
MOUTH = C("5a2e3a")
BLUSH, BLUSHL = C("ff98b2"), C("ffc6d6")
def dot(f, x, y, col):
    b = f.T.sc // DD
    for j in range(b):
        for i in range(b): f.hpx(x * b + i, y * b + j, col)
def pat(f, x, y, rows, cols):
    """점 그림: 숫자 = cols 번호 (0 · 공백 · . = 그대로)"""
    for j, r in enumerate(rows):
        for i, ch in enumerate(r):
            if ch not in "0 .": dot(f, x + i, y + j, cols[int(ch) - 1])
def dw(f): return f.w * DD
def dh(f): return f.h * DD
def pfill(f, base, hi=None, lo=None):
    """깔끔한 면: 맨 윗줄 밝게 · 맨 아랫줄 어둡게 (선택)"""
    W, H = dw(f), dh(f)
    for y in range(H):
        col = hi if (hi is not None and y == 0) else (lo if (lo is not None and y == H - 1 and H > 2) else base)
        for x in range(W): dot(f, x, y, col)
def pbox(b, base, hi=None, lo=None, top=None, bottom=None, clear=()):
    for k, f in b.f.items():
        if k in clear: f.fill(CLEAR)
        elif k == "top": pfill(f, top if top is not None else (hi if hi is not None else base))
        elif k == "bottom": pfill(f, bottom if bottom is not None else (lo if lo is not None else base))
        else: pfill(f, base, hi, lo)
def scatter(f, rows, cols, step=6, off=0, skip=None):
    """고르게 엇갈려 찍는 무늬 (별 · 씨 · 물방울)"""
    W, H = dw(f), dh(f); pw, ph = len(rows[0]), len(rows)
    for j, y in enumerate(range(1 + off % 2, H - ph + 1, step)):
        for x in range(1 + ((j % 2) * step) // 2, W - pw + 1, step):
            if skip and skip(x, y): continue
            pat(f, x, y, rows, cols)
def peyes(f, cx, ey, gap=6, eye=INK, closed=False, blush=True, mouth="smile", mouth_col=MOUTH):
    """도트 얼굴: 세로 2점 눈(위 왼쪽에 작은 반짝) · 볼터치 · 입. cx = 얼굴 가운데 (점 칸 경계), ey = 눈 윗줄"""
    b = f.T.sc // DD
    xl, xr = cx - gap // 2 - 1, cx + gap // 2
    for ex in (xl, xr):
        if closed: pat(f, ex - 1, ey, ["101", "010"], [eye])                          # 감은 눈 ‿
        else:
            pat(f, ex, ey, ["1", "1"], [eye]); f.hpx(ex * b, ey * b, WH)
    if blush:
        pat(f, xl - 2, ey + 2, ["12"], [BLUSH, BLUSHL]); pat(f, xr + 1, ey + 2, ["21"], [BLUSHL, BLUSH])
    if mouth == "smile": pat(f, cx - 2, ey + 2, ["1001", "0110"], [mouth_col])
    elif mouth == "tiny": pat(f, cx - 1, ey + 2, ["11"], [mouth_col])
    elif mouth == "w": pat(f, cx - 3, ey + 2, ["100001", "011110"], [mouth_col])
    elif mouth == "o": pat(f, cx - 1, ey + 2, ["11", "11"], [C("e05a7a")])
STAR6 = ["00100", "01110", "11111", "01110", "01010"]
HEART6 = ["01010", "11111", "11111", "01110", "00100"]
PLUS = ["010", "111", "010"]
def psparkle(c, bone, x, y, z, period=3.0, phase=0.0, col=C("fff6c0"), group=None):
    """가끔 반짝이는 십자 별 (빛 칸)"""
    g = c.cube(bone, (x, y, z), (2, 2, 0), group=group, glow={"base": 0.0, "flash": [period, 0.5, phase, 1.0]}, mat="pixel")
    for f in g.f.values(): f.fill(CLEAR)
    for k_ in ("front", "back"): pat(g[k_], 0, 0, PLUS, [col])
    return g
def pcherry(c, bone, x, y, z, parent, name="cherry"):
    """통통 튀는 체리 (꼭지 포함)"""
    c.group(name, bone, (x + 1, y + 2, z + 1), parent=parent, spring={"walk": 20, "fwd": 90, "up": -130, "max": 40, "k": 0.3, "d": 0.11})
    ch = c.cube(bone, (x, y, z), (2, 2, 2), group=name, mat="pixel")
    pbox(ch, C("ee3a52"), C("ff7088"), C("c02840"))
    for k_ in ("front", "back", "right", "left"): ch[k_].hpx(2, 2, WH); ch[k_].hpx(3, 2, WH)
    st = c.cube(bone, (x + 0.5, y - 2, z + 1), (1, 2, 0), group=name, mat="pixel")
    for k_ in ("front", "back"): st[k_].fill(CLEAR); pat(st[k_], 0, 0, ["01", "01", "10", "10"], [C("4e9a3e")])
def hood8(c, col, hi, lo, name="hood", paint=None):
    """머리를 폭 감싸는 도트 후드 (얼굴 구멍) — 걸으면 살짝 통통"""
    c.group(name, "head", (0, -4, 0), spring={"walk": 3, "up": 40, "max": 5, "k": 0.34, "d": 0.14})
    hb = c.cube("head", (-4, -8, -4), (8, 8, 8), inflate=0.6, group=name, mat="pixel")
    for k, f in hb.f.items():
        if k == "bottom": f.fill(CLEAR); continue
        pfill(f, col, hi if k != "top" else None, lo if k != "top" else None)
        if paint: paint(f, k)
    fr = hb["front"]
    for y in range(4, 16):
        for x in range(2, 14): dot(fr, x, y, CLEAR)
    for x in range(2, 14): dot(fr, x, 3, lo)
    for y in range(4, 16): dot(fr, 1, y, lo); dot(fr, 14, y, lo)
    return hb
def beanie(c, col, hi, lo, h=4, name="hat"):
    """머리에 꼭 맞는 도트 모자 (개구리 비니와 같은 틀)"""
    c.group(name, "head", (0, -4.6, 0), spring={"walk": 3, "up": 40, "max": 5, "k": 0.34, "d": 0.14})
    b = c.cube("head", (-4, -8, -4), (8, h, 8), inflate=0.55, group=name, mat="pixel")
    pbox(b, col, hi, lo, top=col, clear=("bottom",))
    return b
def pstraps(c, col, hi):
    """배낭 멜빵 (앞 · 어깨)"""
    for x in (-3, 1):
        s2 = c.cube("body", (x, -0.2, -2.3), (2, 7, 0), mat="pixel")
        for k_ in ("front", "back"): pfill(s2[k_], col, hi)
        pat(s2["front"], 0, 9, ["1001", "1111", "0110"], [BLUSH])
        sh = c.cube("body", (x, -0.3, -2.3), (2, 0, 4.6), mat="pixel")
        for k_ in ("top", "bottom"): pfill(sh[k_], col)

# ═════════════════════════════════════════════ 머리 (모자 · 후드) — 12/8 · 51 도트 스타일
@cos
def pudding_hat(c):
    """탱글 푸딩 모자: 하얀 접시 위 커스터드 푸딩(캐러멜이 주르륵 · 웃는 얼굴) · 생크림 · 꼭대기 체리(통통) — 걸을 때마다 말랑말랑"""
    CU, CUL, CUD, CA, CAL, CAD = C("ffe07a"), C("fff2b0"), C("f2c252"), C("b4622e"), C("d48a4a"), C("8a4420")
    pl = c.cube("head", (-5, -8.5, -5), (10, 1, 10), mat="pixel")                    # 접시
    pbox(pl, WH, None, C("dfe6f0"), top=WH, bottom=C("dfe6f0"))
    c.group("pud", "head", (0, -8.5, 0), breathe=[0.05, 0.18], scale=[1.0, -0.8, 1.0], spring={"walk": 6, "fwd": -30, "up": 60, "sway": 6, "max": 10, "k": 0.32, "d": 0.12}, wiggle=[1.5, 0, 1.5, 0.2])
    b = c.cube("head", (-4, -12.5, -4), (8, 4, 8), group="pud", mat="pixel")
    for k, f in b.f.items():
        if k == "top":
            pfill(f, CA); pat(f, 3, 3, ["11", "1"], [CAL]); pat(f, 10, 9, ["1"], [CAL])
        elif k == "bottom": pfill(f, CUD)
        else:
            pfill(f, CU, None, CUD)
            for x in range(16):
                drip = 2 + (1 if x % 5 in (1, 2) else 0) + (1 if x % 5 == 1 else 0)
                for y in range(drip): dot(f, x, y, CA if y else CAD)
            for y in (4, 5): dot(f, 1, y, CUL)
    peyes(b["front"], 8, 4, gap=6, mouth="smile")
    cr = c.cube("head", (-2, -13.5, -2), (4, 1, 4), group="pud", mat="pixel")      # 생크림
    pbox(cr, WH, None, C("efe6da"))
    for f in cr.sides(): [dot(f, x, 0, CLEAR) for x in range(0, 8, 3)]
    pcherry(c, "head", -1, -15.5, -1, "pud")
    psparkle(c, "head", 2.6, -12.2, -4.1, period=3.2, group="pud")

@cos
def strawberry_hood(c):
    """딸기 후드: 머리를 폭 감싼 새빨간 딸기 후드(노란 씨 콕콕) · 꼭대기 초록 꽃받침 잎 넷(살랑) · 꼭지 (통통)"""
    R, RL, RD = C("f04a60"), C("ff7c8c"), C("c8304a")
    G, GL, GD = C("62c860"), C("8ade80"), C("44a04a")
    hood8(c, R, RL, RD, paint=lambda f, k: scatter(f, ["1"], [C("ffe070")], step=4))
    for i in range(4):
        g = c.group(f"leaf{i}", "head", (0, -8.8, 0), rot=(0, i * 90, 0), parent="hood", spring={"walk": 8, "up": 40, "max": 14, "k": 0.3, "d": 0.14}, wiggle=[6, 0, 0, 0.12, i])
        lf = c.cube("head", (-1, -9.4, -4.4), (2, 1, 3), group=g, mat="pixel")
        pbox(lf, G, GL, GD, top=G)
        pat(lf["top"], 1, 0, ["11", "11", "11", "11"], [GD]); dot(lf["top"], 0, 0, CLEAR); dot(lf["top"], 3, 0, CLEAR)
    ce = c.cube("head", (-1.5, -9.6, -1.5), (3, 1, 3), group="hood", mat="pixel"); pbox(ce, G, GL, GD, top=GL)
    c.group("stem", "head", (0, -9.6, 0), parent="hood", spring={"walk": 14, "fwd": -80, "up": 90, "max": 30, "k": 0.3, "d": 0.12})
    s = c.cube("head", (-0.5, -11.6, -0.5), (1, 2, 1), group="stem", mat="pixel"); pbox(s, GD, G, None, top=G)
    psparkle(c, "head", 2.4, -7.4, -4.7, period=3.6, group="hood")

@cos
def dumpling_hood(c):
    """만두 후드: 말랑하고 하얀 만두 후드(위로 모이는 주름 · 이마에 웃는 얼굴) · 꼭대기 주름 꼭지(통통 · 빙글)"""
    DW, DWD, DWDD = C("fffaf0"), C("ece0cc"), C("d6c4a8")
    def pleats(f, k):
        if k == "top":
            for t in range(1, 8):
                for dx, dy in ((1, 1), (-1, 1), (1, -1), (-1, -1), (0, 1), (1, 0), (0, -1), (-1, 0)):
                    if t > 2: dot(f, 8 + dx * t - (1 if dx < 0 else 0), 8 + dy * t - (1 if dy < 0 else 0), DWD)
        elif k != "front":
            for x in range(1, 16, 4):
                for y in range(5): dot(f, x + (1 if y > 2 else 0), y, DWD)
    hb = hood8(c, DW, WH, DWD, paint=pleats)
    peyes(hb["front"], 8, 0, gap=8, mouth="tiny", blush=False)
    pat(hb["front"], 2, 2, ["11"], [BLUSH]); pat(hb["front"], 12, 2, ["11"], [BLUSH])
    c.group("knot", "head", (0, -8.8, 0), parent="hood", spring={"walk": 14, "fwd": -70, "up": 110, "max": 26, "k": 0.3, "d": 0.12}, wiggle=[0, 10, 0, 0.08])
    for i, (w, y) in enumerate(((4, -9.6), (2, -10.6), (1, -11.4))):
        p = c.cube("head", (-w / 2, y, -w / 2), (w, 1, w), group="knot", mat="pixel")
        pbox(p, DW, WH, DWD, top=WH)
        for f in p.sides(): [dot(f, x, 1, DWD) for x in range(0, dw(f), 2)]

@cos
def penguin_hat(c):
    """펭귄 모자: 머리에 꼭 맞는 남색 펭귄 모자 · 하얀 얼굴(동글 눈 · 볼터치) · 주황 부리 · 양옆 날개 파닥 · 정수리 깃털 한 가닥 (통통)"""
    BK, BKL, BKD = C("34405e"), C("4c5a7c"), C("262e46")
    OR, ORL, ORD = C("ffa63e"), C("ffc46e"), C("e68224")
    b = beanie(c, BK, BKL, BKD)
    fr = b["front"]
    pat(fr, 4, 1, ["00111111", "11111111", "11111111", "11111111", "11111111", "11111111", "11111111"][:7], [WH])
    pat(fr, 3, 2, ["1", "1", "1", "1", "1", "1"], [WH]); pat(fr, 12, 2, ["1", "1", "1", "1", "1", "1"], [WH])
    for x in range(3, 13): dot(fr, x, 7, C("e4ecf4"))
    peyes(fr, 8, 3, gap=6, mouth=None)
    bk = c.cube("head", (-1, -6.4, -5.0), (2, 1, 1), group="hat", mat="pixel"); pbox(bk, OR, ORL, ORD)
    for side in (-1, 1):
        g = c.group(f"flip{side}", "head", (side * 4.6, -7.4, 0), parent="hat", rot=(0, 0, side * -8), wiggle=[0, 0, side * 8, 0.22, side], spring={"walk": side * 14, "max": 18, "k": 0.3, "d": 0.12})
        fl = c.cube("head", (side * 4.6 - (0 if side > 0 else 1), -7.4, -1.5), (1, 3, 3), group=g, mat="pixel")
        pbox(fl, BK, BKL, BKD)
    c.group("tuft", "head", (0, -8.6, 0), parent="hat", spring={"walk": 20, "fwd": -100, "up": 130, "max": 40, "k": 0.28, "d": 0.11}, wiggle=[6, 0, 8, 0.15])
    t = c.cube("head", (-0.5, -10.6, -0.5), (1, 2, 1), group="tuft", mat="pixel"); pbox(t, BK, BKL)
    t2 = c.cube("head", (0.5, -11.1, -0.5), (1, 1, 1), group="tuft", mat="pixel"); pbox(t2, BK, BKL)

@cos
def frog_hat(c):
    """개구리 비니: 머리에 꼭 맞는 초록 뜨개 비니(연두 개구리 점 · 아래 골진 단에 ω 입 · 볼터치 · 쏙 내민 혀) · 정수리 동글 개구리 눈(깜빡이면 ‿) · 뒤통수 새싹 — 걸으면 눈 통통, 새싹 살랑"""
    # 12/8 (51): 2배 도트 (한 칸 = 2×2 점) — 마크 도트 느낌은 그대로, 눈 · 입만 또렷하게. 잡티 · 잔무늬 없이 깔끔한 면
    G, GL, GLL, GD, GDD = C("6cd066"), C("8ade7c"), C("b0eea0"), C("54b656"), C("3a9446")
    MINT, MINTD = C("caf4b2"), C("ade49a")
    PK, PKL, PKD, WH = C("ff98b2"), C("ffc6d6"), C("e26a8c"), C("ffffff")
    INK, BLUE = C("263452"), C("4a7ee8")
    D, blk = 2, HD_SC // 2
    def dot(f, x, y, col):
        for j in range(blk):
            for i in range(blk): f.hpx(x * blk + i, y * blk + j, col)
    def pat(f, x, y, rows, cols):
        for j, r in enumerate(rows):
            for i, ch in enumerate(r):
                if ch not in "0 .": dot(f, x + i, y + j, cols[int(ch) - 1])
    def body(f, band_from=None, spots=(), top_hi=True):
        W, H = f.w * D, f.h * D
        for y in range(H):
            for x in range(W):
                if band_from is not None and y >= band_from:
                    col = GL if y == band_from else (GD if x % 3 == 2 else G)
                    if y == H - 1: col = GD
                else: col = GL if (top_hi and y == 0) else G
                dot(f, x, y, col)
        for sx, sy in spots: pat(f, sx, sy, ["12", "11"], [GL, GLL])
    c.group("hat", "head", (0, -4.6, 0), spring={"walk": 3, "up": 40, "max": 5, "k": 0.34, "d": 0.14})
    b = c.cube("head", (-4, -8, -4), (8, 4, 8), inflate=0.55, group="hat", mat="pixel")
    SP = {"top": ((2, 3), (11, 2), (6, 9), (12, 12), (3, 13)), "front": ((12, 1),), "back": ((3, 1), (11, 2)),
          "left": ((4, 1), (12, 2)), "right": ((2, 2), (10, 1))}
    for k_, f in b.f.items():
        if k_ == "bottom": f.fill(CLEAR)
        elif k_ == "top": body(f, spots=SP["top"], top_hi=False)
        else: body(f, band_from=4, spots=SP.get(k_, ()))
    fr = b["front"]                                                                   # 앞 단: 민트 배색 + ω 입 + 볼터치
    for y in range(4, 8):
        for x in range(16): dot(fr, x, y, MINT if y == 4 else (MINTD if x % 3 == 2 else MINT))
    pat(fr, 5, 5, ["100001", "011110"], [GDD])                                         # 작게 방긋
    pat(fr, 1, 5, ["12"], [PK, PKL]); pat(fr, 13, 5, ["21"], [PKL, PK])
    tg = c.group("tongue", "head", (0, -4.0, -4.6), parent="hat", spring={"walk": 10, "fwd": 40, "max": 16, "k": 0.3, "d": 0.12})
    t = c.cube("head", (-1, -4.2, -4.75), (2, 1, 1), group=tg, mat="pixel")       # 쏙 내민 혀
    for k_, f in t.f.items(): f.fill(PK)
    pat(t["front"], 0, 0, ["2111", "1113"], [PK, PKL, PKD]); t["bottom"].fill(PKD)
    sg = c.group("sprout", "head", (0, -8.6, 2.5), parent="hat", wiggle=[0, 0, 8, 0.12],
                 spring={"walk": 10, "fwd": -40, "max": 18, "k": 0.26, "d": 0.12})   # 뒤통수 새싹
    st = c.cube("head", (-0.5, -9.6, 2), (1, 1, 1), group=sg, mat="pixel")
    for k_, f in st.f.items(): f.fill(GD)
    for sd in (-1, 1):
        lf_ = c.cube("head", (-0.5 + sd, -10.4, 2), (1, 1, 1), group=sg, mat="pixel")
        for k_, f in lf_.f.items(): f.fill(GL); pat(f, 0, 0, ["1"], [GLL])
    for i, x in enumerate((-4.4, 1.4)):
        g = c.group(f"eye{i}", "head", (x + 1.5, -8.6, -2.9), parent="hat", spring={"walk": 12, "up": -70, "fwd": 30, "max": 14, "k": 0.3, "d": 0.11})
        e = c.cube("head", (x, -11.2, -4.6), (3, 3, 3), group=g, mat="pixel")
        for k_, f in e.f.items():
            if k_ == "top": f.fill(GL); pat(f, 1, 1, ["1"], [GLL])
            else:
                body(f)
                for xx in range(6): dot(f, xx, 5, GD)
        fr = e["front"]                                                               # 동글 흰자 + 큰 눈동자 + 반짝 한 점
        pat(fr, 0, 0, ["011110", "111111", "111111", "111111", "111111", "011110"], [WH])
        pat(fr, 2, 1, ["11", "11", "22"], [INK, BLUE])                               # 세로로 긴 눈동자 (아래 파랑)
        fr.hpx(2 * blk, 1 * blk, WH)                                                  # 작은 반짝 한 점
        for xx in (0, 5): dot(fr, xx, 0, G); dot(fr, xx, 5, GD)
        for xx in range(1, 5): dot(fr, xx, 5, WH)
        lg = c.group(f"lid{i}", "head", (x + 1.5, -10.0, -4.65), parent=g, lid=[4.4, 4, 0])
        ld = c.cube("head", (x, -11.2, -4.66), (3, 3, 0), group=lg, mat="pixel")      # 깜빡: 감은 눈 ‿
        ld["back"].fill(CLEAR); lf = ld["front"]; lf.fill(CLEAR)
        body(lf); pat(lf, 1, 2, ["1001", "0110"], [GDD])
        for xx in range(6): dot(lf, xx, 5, GD)

@cos
def chick_hat(c):
    """병아리 모자: 머리에 꼭 맞는 노랑 병아리 모자(동글 눈 · 볼터치 · 작은 부리) · 정수리 깃털 세 가닥(통통) · 아래 깨진 달걀 껍데기 테"""
    Y, YL, YD = C("ffe060"), C("fff29e"), C("f0bc38")
    OR, ORD = C("ff9a3a"), C("e07a24")
    b = beanie(c, Y, YL, YD, h=3)
    pat(b["top"], 3, 4, ["11", "1"], [YL]); pat(b["top"], 11, 10, ["1"], [YL])
    peyes(b["front"], 8, 1, gap=6, mouth=None)
    bk = c.cube("head", (-1, -6.9, -5.0), (2, 1, 1), group="hat", mat="pixel"); pbox(bk, OR, C("ffb868"), ORD)
    for i in range(3):
        g = c.group(f"tuft{i}", "head", (-1 + i, -8.6, 0), parent="hat", rot=(0, 0, -22 + i * 22), spring={"walk": 18, "fwd": -90, "up": 120, "max": 36, "k": 0.28, "d": 0.11}, wiggle=[4, 0, 6, 0.16, i])
        t = c.cube("head", (-1.5 + i, -10.6, -0.5), (1, 2, 1), group=g, mat="pixel"); pbox(t, YD, Y)
    sh = c.cube("head", (-4, -6, -4), (8, 2, 8), inflate=0.75, group="hat", mat="pixel")      # 달걀 껍데기 (위 지그재그)
    for k, f in sh.f.items():
        if k in ("top", "bottom"): f.fill(CLEAR); continue
        pfill(f, WH, None, C("ece6da"))
        for x in range(dw(f)):
            if x % 4 == 0: dot(f, x, 0, CLEAR); dot(f, x, 1, CLEAR)
            elif x % 4 in (1, 3): dot(f, x, 0, CLEAR)
        for x in range(1, dw(f), 7): dot(f, x, 3, C("e2dccc"))

@cos
def icecream_hat(c):
    """아이스크림 모자: 딸기 스쿱(웃는 얼굴 · 머리로 주르륵 흘러내림 · 알록달록 스프링클) · 민트 스쿱 · 웨하스 과자 · 체리 — 말랑 흔들"""
    PK, PKL, PKD = C("ffaac4"), C("ffd0de"), C("f080a0")
    MT, MTL, MTD = C("a8ecd2"), C("d2f8e8"), C("70ccac")
    SPR = [C("ff5a7a"), C("5aa8ff"), C("ffd84a"), WH]
    c.group("ice", "head", (0, -8, 0), spring={"walk": 7, "fwd": -30, "up": 70, "sway": 7, "max": 12, "k": 0.3, "d": 0.12}, wiggle=[1, 0, 2, 0.18])
    dr = c.cube("head", (-4, -8, -4), (8, 2, 8), inflate=0.55, mat="pixel")           # 흘러내린 딸기 (머리에 붙음)
    for k, f in dr.f.items():
        if k == "top": pfill(f, PK); continue                                         # 윗면을 덮어 흔들려도 머리가 안 보이게 (12/8 · 51 고침)
        if k == "bottom": f.fill(CLEAR); continue
        f.fill(CLEAR)
        for x in range(dw(f)):
            n = 1 + (2 if x % 6 in (1, 2) else 0) + (1 if x % 6 == 1 else 0)
            for y in range(n): dot(f, x, y, PKD if y == n - 1 and n > 1 else PK)
    def sprinkles(f, seed):
        for i, (x, y) in enumerate(((2, 2), (6, 1), (11, 3), (14, 1), (4, 4), (9, 2))):
            if x < dw(f) - 1 and y < dh(f) - 1: pat(f, x, y, ["1"], [SPR[(i + seed) % 4]])
    for i, (col, hi, lo, y, w) in enumerate(((PK, PKL, PKD, -11, 8), (MT, MTL, MTD, -14, 6))):
        s = c.cube("head", (-w / 2, y, -w / 2), (w, 3, w), group="ice", mat="pixel")
        pbox(s, col, hi, lo, top=col)
        for k, f in s.f.items():
            if k != "bottom": sprinkles(f, i + len(k))
        if i == 0:
            fr = s["front"]
            for x in range(4, 13): dot(fr, x, 1, PK)
            for x in range(3, 13): dot(fr, x, 2, PK)
            peyes(fr, 8, 1, gap=6, mouth="smile")
    wf = c.cube("head", (1, -16.5, -1), (1, 3, 2), group="ice", mat="pixel", pivot=(1.5, -14, 0), rot=(0, 0, 18))     # 웨하스
    CN, CND = C("eab070"), C("c88a48")
    for f in wf.f.values():
        pfill(f, CN)
        for y in range(1, dh(f), 2): [dot(f, x, y, CND) for x in range(dw(f))]
    pcherry(c, "head", -1.5, -16, -1, "ice")
    psparkle(c, "head", 2.4, -10.4, -4.2, period=3.0, group="ice")

TIPX, TIPZ = (-30, -40, -45), (-8, -10, -10)                                 # 뒤로 축 늘어짐 (x 음수 = 뒤)
@cos
def sleepy_nightcap(c):
    """꿈나라 고깔모자: 하늘색 별무늬 잠꼬깔 · 몽실한 흰 테 · 뒤로 축 늘어진 끝(세 마디로 흐느적) · 끝에 빛나는 별 방울"""
    SB, SBL, SBD = C("a8ccff"), C("c8e0ff"), C("80a8e8")
    SY, SYD = C("fff0a0"), C("f2cc50")
    def stars(f): scatter(f, PLUS, [SY], step=7)
    b = beanie(c, SB, SBL, SBD, h=3)
    for k, f in b.f.items():
        if k != "bottom": stars(f)
    cf = c.cube("head", (-4, -6, -4), (8, 2, 8), inflate=0.8, group="hat", mat="pixel")     # 몽실 흰 테
    for k, f in cf.f.items():
        if k in ("top", "bottom"): f.fill(CLEAR); continue
        pfill(f, WH, None, C("e6ecf6"))
        for x in range(0, dw(f), 3): dot(f, x, 0, CLEAR)
    prev, y0 = "hat", -8.4
    for i, w in enumerate((6, 4, 2)):
        g = c.group(f"tip{i}", "head", (0, y0, 0.5 * i), parent=prev, rot=(TIPX[i], 0, TIPZ[i]),
                    spring={"walk": 10 + i * 6, "fwd": 60 + i * 30, "up": -60, "side": 30, "max": 25 + i * 8, "k": 0.26, "d": 0.12}, wiggle=[2 + i * 2, 0, 3 + i * 2, 0.12, i])
        seg = c.cube("head", (-w / 2, y0 - 2, -w / 2 + 0.5 * i), (w, 2, w), group=g, mat="pixel")
        pbox(seg, SB, None, SBD, top=SBL, clear=("bottom",))
        for k, f in seg.f.items():
            if k != "bottom" and dw(f) >= 6: stars(f)
        prev, y0 = g, y0 - 2
    st = c.cube("head", (-1, y0 - 2, 0), (2, 2, 2), group=prev, mat="pixel")
    pbox(st, SY, C("fffad0"), SYD)
    gl = c.cube("head", (-1, y0 - 2, -0.05), (2, 2, 0), group=prev, glow={"base": 0.5, "pulse": [0.35, 0.1]}, mat="pixel")
    for f in gl.f.values(): f.fill(CLEAR)
    pat(gl["front"], 0, 0, ["0110", "1111", "1111", "0110"], [C("fffbe0")])

# ═════════════════════════════════════════════ 얼굴 (모자와 함께 쓸 수 있음)
@cos
def sleep_mask(c):
    """꿈나라 안대: 라벤더 안대(하얀 레이스 · 감은 눈 ‿ · 볼터치 · 가운데 작은 별) · 머리 위로 Zzz 가 둥실 (반짝)"""
    LV, LVL, LVD, LN = C("d8c8fa"), C("ece2ff"), C("b4a0e8"), C("5a4680")
    m = c.cube("head", (-4.5, -5, -4.8), (9, 3, 1), mat="pixel")
    pbox(m, LV, None, LVD, top=LVL)
    fr = m["front"]
    for x in range(dw(fr)): dot(fr, x, 0, WH if x % 2 == 0 else LVL)
    for ex in (2, 10): pat(fr, ex, 2, ["100001", "011110"], [LN]); pat(fr, ex + (-1 if ex < 9 else 6), 4, ["1"], [BLUSH])
    s = c.cube("head", (-4, -4.6, -4), (8, 1, 8), inflate=0.5, mat="pixel")
    pbox(s, LVD, clear=("top", "bottom", "front"))
    for i in range(3):
        n = 2 if i < 2 else 3
        g = c.group(f"z{i}", "head", (3.6 + i * 2.4, -9.0 - i * 2.8, -2.0), wiggle=[0, 0, 10, 0.1, i * 1.4], breathe=[0.25, 0.08, i * 1.1])
        z = c.cube("head", (3.0 + i * 2.4, -10.0 - i * 2.8, -2.0), (n, n, 0), group=g, glow={"base": 0.5, "pulse": [0.45, 0.08, i * 1.2]}, mat="pixel")
        for f in z.f.values(): f.fill(CLEAR)
        zz = ["1111", "0010", "0100", "1111"] if n == 2 else ["111111", "000010", "000100", "001000", "010000", "111111"]
        pat(z["front"], 0, 0, zz, [C("cfc2ff")])

@cos
def star_clips(c):
    """별 머리핀 세트: 양옆 머리에 꽂은 알록달록 별 · 하트 핀 다섯 개 (톡톡 흔들 · 반짝)"""
    pins = [(-1, -7.0, -2.6, STAR6, C("ffe46a")), (-1, -5.4, -0.4, HEART6, C("ff9ab8")), (-1, -7.6, 1.4, STAR6, C("8ee0c0")),
            (1, -6.8, -2.0, HEART6, C("c4b2f2")), (1, -5.2, 0.6, STAR6, C("8ec8ff"))]
    for i, (side, y, z, shape, col) in enumerate(pins):
        x = side * 4.6
        g = c.group(f"pin{i}", "head", (x, y + 1.5, z + 1.5), spring={"walk": 8, "max": 10, "k": 0.32, "d": 0.12}, wiggle=[0, 0, side * 5, 0.2, i])
        p = c.cube("head", (x, y, z), (0, 3, 3), group=g, mat="pixel")
        for k_, f in p.f.items():
            f.fill(CLEAR)
            if k_ in ("right", "left"):
                pat(f, 0, 0, shape, [col]); pat(f, 2, 2 if shape is STAR6 else 1, ["1"], [lt(col, .55)])
                for yy, row in enumerate(shape):
                    for xx, ch in enumerate(row):
                        if ch == "1" and (yy + 1 >= len(shape) or shape[yy + 1][xx] == "0"): dot(f, xx, yy, mul(col, 0.82))
        gl = c.cube("head", (x + side * 0.05, y, z), (0, 3, 3), group=g, glow={"base": 0, "flash": [3.0, 0.4, i * 0.5, 0.8]}, mat="pixel")
        for k_, f in gl.f.items():
            f.fill(CLEAR)
            if k_ in ("right", "left"): pat(f, 1, 1, PLUS, [WH])

@cos
def blush_stickers(c):
    """볼터치 스티커: 양 볼에 분홍 하트 볼터치 · 눈가에 노란 별 콕 · 가끔 반짝"""
    s = c.cube("head", (-4, -3, -4.05), (8, 2, 0), mat="pixel")
    s["back"].fill(CLEAR); f = s["front"]; f.fill(CLEAR)
    for x in (0, 12): pat(f, x, 1, ["1101", "1111", "0110"][:3], [C("ff8ab0")]); dot(f, x, 1, C("ffc6d6"))
    for x in (4, 11): pat(f, x, 3, ["1"], [C("ffd84a")])
    gl = c.cube("head", (-4, -3.5, -4.1), (8, 2, 0), glow={"base": 0, "flash": [4.0, 0.4, 0, 0.6]}, mat="pixel")
    for ff in gl.f.values(): ff.fill(CLEAR)
    for x in (3, 10): pat(gl["front"], x, 2, PLUS, [C("fff6c0")])

@cos
def round_specs(c):
    """왕 동그란 안경: 크림색 동그란 도트 테 · 맑은 하늘빛 렌즈 · 테 위 작은 하트 — 렌즈에 반짝"""
    c.translucent = True
    RG, RGD = C("f2c49c"), C("d29a6a")
    g = c.cube("head", (-4.5, -6, -4.65), (9, 4, 0), mat="pixel")
    fr = g["front"]; fr.fill(CLEAR); g["back"].fill(CLEAR)
    ring_ = ["011110", "111111", "110011", "110011", "111111", "011110"]
    for lx in (1, 11):
        pat(fr, lx, 2, ring_, [RG])
        pat(fr, lx + 2, 4, ["11", "11"], [C("dff2ff", 90)])
        for xx in range(lx + 1, lx + 5): dot(fr, xx, 7, RGD)
        pat(fr, lx + 2, 4, ["1"], [C("ffffff", 230)])
    for x in range(7, 11): dot(fr, x, 4, RG)
    pat(fr, 0, 0, ["101", "010"], [BLUSH]); pat(fr, 15, 0, ["101", "010"], [BLUSH])
    for x in (-4.6, 4.6):
        a = c.cube("head", (x, -5, -4.5), (0, 1, 4), mat="pixel")
        for k_, f in a.f.items(): pfill(f, RG) if k_ in ("right", "left") else f.fill(CLEAR)
    for i, lx in enumerate((-4.0, 1.0)):
        gl = c.cube("head", (lx, -5.0, -4.72), (3, 3, 0), glow={"base": 0, "flash": [5.0, 0.45, i * 0.12, 0.6]}, mat="pixel")
        for f in gl.f.values(): f.fill(CLEAR)
        pat(gl["front"], 1, 1, ["001", "010", "100"], [WH])

# ═════════════════════════════════════════════ 몸 (배낭 · 소품)
@cos
def steamer_backpack(c):
    """찜기 배낭: 대나무 찜기 두 층 · 뚜껑 위에 앉은 만두 친구(웃는 얼굴 · 가끔 고개 빼꼼) · 솔솔 김 — 걸음마다 통통"""
    BA, BAL, BAD, BADD = C("ecc88a"), C("f8dca8"), C("c8a062"), C("a88048")
    DW, DWD = C("fffaf0"), C("ece0cc")
    c.group("pack", "body", (0, 1.0, 2.3), spring={"walk": 4.5, "fwd": 26, "up": -50, "max": 12, "k": 0.3, "d": 0.14})
    for y in (5, 1):
        t = c.cube("body", (-4, y, 2), (8, 4, 4), group="pack", mat="pixel")
        for k, f in t.f.items():
            if k in ("top", "bottom"): pfill(f, BAD); continue
            pfill(f, BA, BADD, BADD)
            for x in range(2, dw(f), 3):
                for yy in range(1, dh(f) - 1): dot(f, x, yy, BAD)
            for x in range(0, dw(f), 3): dot(f, x, 1, BAL)
    lid = c.cube("body", (-4.5, 0, 1.5), (9, 1, 5), group="pack", mat="pixel")
    pbox(lid, BAL, None, BAD, top=BAL)
    for f in lid.sides(): [dot(f, x, 1, BAD) for x in range(0, dw(f), 2)]
    c.group("peek", "body", (0, 0, 4), parent="pack", spring={"walk": 10, "up": -70, "max": 14, "k": 0.3, "d": 0.12}, twitch=[-20, 0, 0, 3.8, 10])
    d = c.cube("body", (-2, -2, 2.5), (4, 2, 3), group="peek", mat="pixel")          # 만두 친구
    pbox(d, DW, WH, DWD, top=WH)
    for x in (2, 3, 4, 5): dot(d["top"], x, 2 + (x % 2), DWD)
    for k_ in ("back", "front"): peyes(d[k_], 4, 0, gap=4, mouth="tiny")
    for i, (x, ph) in enumerate(((-3, 0.0), (2, 1.8))):
        g = c.group(f"steam{i}", "body", (x + 0.5, 0.0, 4.6), parent="pack", wiggle=[0, 0, 14, 0.12, ph], breathe=[0.2, 0.1, ph], scale=[0.4, 1, 0.4])
        w = c.cube("body", (x, -3.0, 4.6), (1, 3, 0), group=g, glow={"base": 0.12, "pulse": [0.12, 0.1, ph]}, mat="pixel")
        for k_ in ("front", "back"): w[k_].fill(CLEAR); pat(w[k_], 0, 0, ["10", "01", "01", "10", "10", "01"], [C("eef4ff")])
    pstraps(c, BAD, BA)

@cos
def lilypad_backpack(c):
    """연잎 배낭: 등에 업은 동글 연잎(잎맥) · 가운데 분홍 연꽃(꽃잎 넷이 살랑) · 작은 물방울(반짝)"""
    LG, LGL, LGD = C("7ccc7a"), C("a2e09a"), C("5aaa62")
    PK, PKL, PKD, YE = C("ffaac8"), C("ffd4e2"), C("f07aa2"), C("ffe46a")
    c.group("pack", "body", (0, 4.0, 2.3), spring={"walk": 4, "fwd": 24, "up": -40, "max": 10, "k": 0.3, "d": 0.14})
    def leaf(b):
        for k, f in b.f.items():
            pfill(f, LG if k in ("front", "back") else LGD)
            if k in ("front", "back"):
                W, H = dw(f), dh(f)
                for y in range(H):
                    for x in range(W):
                        u, v = x + 0.5 - W / 2, y + 0.5 - H / 2                       # 가운데에서 뻗는 잎맥 6 갈래
                        r = math.hypot(u, v); a = (math.degrees(math.atan2(v, u)) + 360) % 60
                        if 2.5 < r and min(a, 60 - a) * r < 22: dot(f, x, y, LGL if k == "back" else LGD)
                for x in range(W): dot(f, x, 0, LGD); dot(f, x, H - 1, LGD)
                for y in range(H): dot(f, 0, y, LGD); dot(f, W - 1, y, LGD)
    a = c.cube("body", (-3, 0, 2), (6, 8, 0.9), group="pack", mat="pixel"); leaf(a)
    b = c.cube("body", (-4, 1, 2), (8, 6, 1), group="pack", mat="pixel"); leaf(b)
    ce = c.cube("body", (-1, 3, 3), (2, 2, 1), group="pack", mat="pixel"); pbox(ce, YE, C("fff4a8"), C("f0c040"))
    for i, (dx, dy) in enumerate(((0, -2), (2, 0), (0, 2), (-2, 0))):
        g = c.group(f"pet{i}", "body", (0, 4, 3), parent="pack", wiggle=[8 if dx == 0 else 0, 0, 0 if dx == 0 else 8, 0.14, i])
        p = c.cube("body", (-1 + dx, 3 + dy, 2.8), (2, 2, 1), group=g, mat="pixel")
        pbox(p, PK, PKL, PKD)
        dot(p["back"], 1, 1, WH)
    dr = c.cube("body", (2.2, 6.4, 3), (1, 1, 1), group="pack", mat="pixel"); pbox(dr, C("bfe8ff"), WH, C("8ccaf0"))
    gl = c.cube("body", (2.2, 6.4, 4.05), (1, 1, 0), group="pack", glow={"base": 0, "flash": [3.4, 0.4, 0, 0.9]}, mat="pixel")
    for f in gl.f.values(): f.fill(CLEAR)
    pat(gl["back"], 0, 0, ["10", "00"], [WH])
    pstraps(c, LGD, LG)

WFLIP = True
@cos
def chick_wings(c):
    """병아리 날개: 등에 달린 보송보송 노란 날개 한 쌍(끝이 몽글몽글) — 걸으면 파닥파닥, 멈추면 살랑"""
    Y, YL, YD = C("ffe060"), C("fff29e"), C("f0bc38")
    WING = ["0011111100", "0111111110", "1111111111", "1111111111", "1111111111", "1111111111",
            "1111111111", "1111111111", "1111111111", "1111111111", "1111111111", "0110110110"]      # 위는 동글, 아래는 몽글 깃털 셋 (좌우 대칭)
    for side in (-1, 1):
        g = c.group(f"wing{side}", "body", (side * 1.0, 2.0, 2.3), rot=(0, 0, side * 20), wiggle=[0, side * 4, side * 5, 0.18, side], spring={"walk": 0, "sway": side * 18, "fwd": 16, "max": 22, "k": 0.3, "d": 0.12})
        x0 = side * 1.0 - (0 if side > 0 else 5)
        w = c.cube("body", (x0, 1, 2.2), (5, 6, 1), group=g, mat="pixel")
        pbox(w, Y, YL, YD)
        for k_ in ("front", "back"):
            f = w[k_]; f.fill(CLEAR)
            flip = (side > 0) != (k_ == "back") ^ WFLIP
            for y, row in enumerate(WING):
                r = row[::-1] if flip else row
                for x, ch in enumerate(r):
                    if ch == "1":
                        edge = y + 1 >= len(WING) or (WING[y + 1][::-1] if flip else WING[y + 1])[x] == "0"
                        dot(f, x, y, YD if edge else (YL if y < 2 else Y))
            for x in range(1, 9): dot(f, x, 5, YL) if (x % 3) else None
        for k_ in ("right", "left", "top", "bottom"): w[k_].fill(Y)

@cos
def cloud_armwarmers(c):
    """구름 팔토시: 양팔에 몽글몽글 하얀 구름 토시(하늘색 별) · 손목에 무지개 띠 (구름이 살짝 부풀었다 꺼짐)"""
    CW, CWD = WH, C("e2ecf8")
    RB = [C("ff9ab8"), C("ffe46a"), C("a8ecd0"), C("a6d6fa")]
    for bone, x0, out in (("right_forearm", -3, -1), ("left_forearm", -1, 1)):
        g = c.group(f"cl_{bone}", bone, (x0 + 2, 2.5, 0), breathe=[0.04, 0.1, 0 if out < 0 else 1.5])
        b = c.cube(bone, (x0, 0.5, -2), (4, 3, 4), inflate=0.45, group=g, mat="pixel")
        pbox(b, CW, None, CWD, clear=("top", "bottom"))
        for f in b.sides(): pat(f, 3, 1, PLUS, [C("8ec8ff")])
        for (dx, dy, dz, sz) in (((-1.4 if out < 0 else 3.4), 1.0, -1, (2, 2, 2)), (1, 1.2, -3.0, (2, 2, 1)), (1, 1.2, 2.0, (2, 2, 1))):
            p = c.cube(bone, (x0 + dx, dy, dz), sz, group=g, mat="pixel")
            pbox(p, CW, None, CWD)
        rb = c.cube(bone, (x0, 3.6, -2), (4, 2, 4), inflate=0.5, mat="pixel")
        for k, f in rb.f.items():
            if k in ("top", "bottom"): f.fill(CLEAR); continue
            for y in range(4):
                for x in range(dw(f)): dot(f, x, y, RB[y])

@cos
def pudding_pouch(c):
    """푸딩 미니 가방: 어깨에 멘 크림색 끈 · 옆구리에 달랑이는 작은 푸딩 가방(캐러멜 주르륵 · 웃는 얼굴 · 체리)"""
    CU, CUD, CA, CAD = C("ffe07a"), C("f2c252"), C("b4622e"), C("8a4420")
    st = c.cube("body", (-6, 2, -2.5), (12, 1, 5), pivot=(0, 2.5, 0), rot=(0, 0, 38), mat="pixel")
    pbox(st, C("fff4e4"), None, C("ead8bc"))
    for k_ in ("top", "bottom"):
        for y in range(2, 8):
            for x in range(24): dot(st[k_], x, y, CLEAR)
    c.group("bag", "body", (3.6, 6.8, -2.4), hang=1, spring={"walk": 14, "fwd": 60, "sway": 18, "max": 28, "k": 0.26, "d": 0.12})
    p = c.cube("body", (2, 7, -4.6), (4, 4, 3), group="bag", mat="pixel")             # 끈이 끝나는 쪽 옆구리에 (12/8 · 51 고침)
    for k, f in p.f.items():
        if k == "top": pfill(f, CA); continue
        if k == "bottom": pfill(f, CUD); continue
        pfill(f, CU, None, CUD)
        for x in range(dw(f)):
            n = 2 + (1 if x % 4 in (1, 2) else 0)
            for y in range(n): dot(f, x, y, CA if y else CAD)
    peyes(p["front"], 4, 3, gap=4, mouth="tiny")
    pcherry(c, "body", 3, 5, -4, "bag")

@cos
def moon_pillow_backpack(c):
    """보름달 쿠션 배낭: 등에 업은 동글 노란 달 쿠션(새근새근 자는 얼굴 · 볼터치 · 작은 구멍 무늬) · 별 장식 두 개가 달랑 (반짝)"""
    MY, MYL, MYD = C("ffe68a"), C("fff4c0"), C("f0c450")
    c.group("pack", "body", (0, 4.0, 2.3), spring={"walk": 4, "fwd": 24, "up": -40, "max": 10, "k": 0.3, "d": 0.14}, breathe=[0.03, 0.08])
    a = c.cube("body", (-3, 0, 2), (6, 9, 1.9), group="pack", mat="pixel"); pbox(a, MY, MYL, MYD)
    b = c.cube("body", (-4, 1, 2), (8, 7, 2), group="pack", mat="pixel"); pbox(b, MY, None, MYD)
    for f, pts in ((a["back"], ((2, 1), (9, 15))), (b["back"], ((2, 2), (12, 10), (3, 11)))):
        for x, y in pts: pat(f, x, y, ["11", "11"], [MYD])
    fb = b["back"]
    peyes(fb, 8, 5, gap=6, closed=True, mouth="tiny")
    for i, x in enumerate((-2.5, 1.5)):
        g = c.group(f"star{i}", "body", (x + 0.5, 9, 4.6), parent="pack", hang=1, spring={"walk": 22, "fwd": 90, "side": 50, "max": 40, "k": 0.24, "d": 0.11})
        cd = c.cube("body", (x + 0.5, 9, 4.6), (0, 1 + i, 1), group=g, mat="pixel")
        for k_, f in cd.f.items(): f.fill(C("fff4e4")) if k_ in ("right", "left") else f.fill(CLEAR)
        sy = 10 + i
        s = c.cube("body", (x - 1, sy, 4.6), (3, 3, 0), group=g, mat="pixel")
        for k_, f in s.f.items(): f.fill(CLEAR)
        for k_ in ("front", "back"): pat(s[k_], 0, 0, STAR6, [C("ffe46a")]); dot(s[k_], 2, 2, C("fff8d0"))
        gl = c.cube("body", (x - 1, sy, 4.65), (3, 3, 0), group=g, glow={"base": 0.2, "flash": [3.0, 0.4, i, 0.8]}, mat="pixel")
        for f in gl.f.values(): f.fill(CLEAR)
        pat(gl["back"], 1, 1, PLUS, [WH])
    pstraps(c, C("f2d070"), MY)

# ═════════════════════════════════════════════ 의상 (잠옷 · 우주복 · 우비 · 원피스) — 도트 스타일
def outfit_tex(): return Tex(64, 64, HD_SC)
def ofill(T, n, col, hi=None, lo=None):
    p = part(T, n)
    for k, f in p.f.items(): pfill(f, col, hi if k not in ("top", "bottom") else None, lo if k not in ("top", "bottom") else None)
    return p
def orows(T, n, y0, y1, col):
    """옆 네 면의 점 줄 y0 ~ y1-1 을 한 색으로"""
    for f in part(T, n).sides():
        for y in range(y0, y1):
            for x in range(dw(f)): dot(f, x, y, col)

@cos
def star_pajamas(c):
    """별빛 잠옷: 라벤더 잠옷에 노란 별 콕콕 · 흰 동글 깃(3D) · 하얀 별 단추 · 소매 · 바지 끝 흰 단 · 발에 분홍 토끼 슬리퍼(귀 쫑긋)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    LV, LVD, YE = C("cbbcf4"), C("b0a0e6"), C("ffe46a")
    for n in ("body", "rarm", "larm", "rleg", "lleg"):
        p = ofill(T, n, LV)
        for k, f in p.f.items():
            if k not in ("top", "bottom"): scatter(f, PLUS, [YE], step=7)
    f = part(T, "body")["front"]
    for x in range(dw(f)): dot(f, x, 0, LVD)
    for y in (5, 11, 17): pat(f, 7, y, ["11", "11"], [WH])
    for n in ("rarm", "larm", "rleg", "lleg"): orows(T, n, 21, 24, WH)
    c.outfit = T
    col = c.cube("body", (-4, -0.6, -2.5), (8, 1, 5), mat="pixel")
    pbox(col, WH, None, C("e8e2f4"))
    for k_ in ("top", "bottom"):
        for y in range(2, 8):
            for x in range(2, 14): dot(col[k_], x, y, CLEAR)
    PS, PSD = C("ffd6e2"), C("f4aac0")
    for side in ("right", "left"):
        s = c.cube(f"{side}_shin", (-2, 4, -3.2), (4, 2, 5), inflate=0.2, mat="pixel")
        pbox(s, PS, WH, PSD, top=PS)
        peyes(s["front"], 4, 0, gap=4, mouth=None, blush=False)
        dot(s["front"], 3, 2, BLUSH); dot(s["front"], 4, 2, BLUSH)
        for i, x in enumerate((-1.5, 0.5)):
            g = c.group(f"{side}_ear{i}", f"{side}_shin", (x + 0.5, 4.0, -1.6), rot=(-25, 0, (-1 if i == 0 else 1) * 10), spring={"walk": 20, "fwd": 80, "max": 30, "k": 0.28, "d": 0.11})
            e = c.cube(f"{side}_shin", (x, 2, -2), (1, 2, 1), group=g, mat="pixel")
            pbox(e, PS, WH, None)
            dot(e["front"], 0, 1, BLUSH); dot(e["front"], 0, 2, BLUSH)

@cos
def penguin_onesie(c):
    """펭귄 우주복: 남색 펭귄 잠옷 · 동글 하얀 배 · 주황 발 · 엉덩이에 짧은 꼬리 (실룩) · 소매 끝이 작은 날개 (파닥)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    BK, BKL, BKD = C("3a4462"), C("4e5a7e"), C("2a3248")
    OR, ORL, ORD = C("ffa44a"), C("ffc070"), C("e68224")
    for n in ("body", "rarm", "larm", "rleg", "lleg"): ofill(T, n, BK, BKL)
    f = part(T, "body")["front"]
    for y in range(3, 23):
        for x in range(16):
            if ((x - 7.5) / 6.2) ** 2 + ((y - 13.5) / 10.5) ** 2 < 1: dot(f, x, y, WH)
    for n in ("rleg", "lleg"): orows(T, n, 22, 24, OR)
    c.outfit = T
    c.group("tail", "waist", (0, 5.0, 2.4), spring={"walk": 22, "sway": 26, "fwd": 60, "max": 30, "k": 0.3, "d": 0.12}, twitch=[0, 20, 14, 2.6, 6])
    t = c.cube("waist", (-1, 4, 2), (2, 1, 2), group="tail", mat="pixel"); pbox(t, BK, BKL, BKD)
    for side, bone, x in ((-1, "right_forearm", -4), (1, "left_forearm", 2)):
        g = c.group(f"flip{side}", bone, (x + 1, 2.0, 0), wiggle=[0, 0, side * 8, 0.24, side], spring={"walk": side * 16, "max": 18, "d": 0.12})
        fl = c.cube(bone, (x, 2, -1.5), (2, 3, 3), group=g, mat="pixel"); pbox(fl, BK, BKL, BKD)
    for side in ("right", "left"):
        ft = c.cube(f"{side}_shin", (-2, 5, -3.6), (4, 1, 6), inflate=0.1, mat="pixel")
        pbox(ft, OR, ORL, ORD, top=ORL)
        for x in (2, 5): dot(ft["front"], x, 1, ORD)

@cos
def chick_raincoat(c):
    """병아리 우비: 반들반들 노란 우비(빗방울 무늬 · 동그란 흰 단추) · 하늘색 장화 · 등 뒤 병아리 후드(동글 눈 · 작은 부리 · 깃털, 통통)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    Y, YL, YD = C("ffe060"), C("fff29e"), C("f0b830")
    SB, SBL, SBD = C("8ac4ff"), C("b4daff"), C("5e9ee6")
    for n in ("body", "rarm", "larm"):
        p = ofill(T, n, Y, YL, YD)
        for k, f in p.f.items():
            if k in ("top", "bottom"): continue
            scatter(f, ["1", "1"], [SBL], step=8, off=1)
    f = part(T, "body")["front"]
    for y in range(dh(f)): dot(f, 8, y, YD)
    for y in (4, 10, 16): pat(f, 5, y, ["11", "11"], [WH]); pat(f, 10, y, ["11", "11"], [WH])
    for n in ("rleg", "lleg"):
        ofill(T, n, C("f2ece0")); orows(T, n, 10, 24, SB); orows(T, n, 10, 11, SBL); orows(T, n, 23, 24, SBD)
    c.outfit = T
    c.group("hood", "body", (0, 0.2, 2.2), spring={"fwd": 70, "walk": 10, "up": -80, "max": 30, "k": 0.28, "d": 0.13})
    h = c.cube("body", (-3.5, 0.2, 2.1), (7, 5, 2), group="hood", mat="pixel"); pbox(h, Y, YL, YD)     # 등에 늘어진 후드 = 병아리 얼굴
    peyes(h["back"], 7, 3, gap=6, mouth=None)
    bk = c.cube("body", (-1, 2.6, 4.1), (2, 1, 1), group="hood", mat="pixel"); pbox(bk, C("ff9a3a"), C("ffb868"), C("e07a24"))
    for i in range(3):
        g = c.group(f"tuft{i}", "body", (-1 + i, 0.2, 3.1), parent="hood", rot=(0, 0, -20 + i * 20), spring={"walk": 16, "fwd": -60, "max": 30, "k": 0.28, "d": 0.11})
        t = c.cube("body", (-1.5 + i, -1.6, 2.6), (1, 2, 1), group=g, mat="pixel"); pbox(t, YD, Y)

@cos
def strawberry_dress(c):
    """딸기 원피스: 빨간 딸기 원피스(노란 씨 콕콕) · 초록 잎 깃(3D, 살랑) · 자락 4장이 걸음마다 퍼지는 치마(하얀 단) · 하얀 양말 · 빨간 구두"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    R, RL, RD = C("f04a60"), C("ff7c8c"), C("c8304a")
    G, GL, GD = C("62c860"), C("8ade80"), C("44a04a")
    SE = C("ffe070")
    b = ofill(T, "body", R, RL)
    for k, f in b.f.items():
        if k not in ("top", "bottom"): scatter(f, ["1"], [SE], step=4)
    for n in ("rarm", "larm"): orows(T, n, 0, 5, R); orows(T, n, 5, 7, WH)
    for n in ("rleg", "lleg"): orows(T, n, 10, 22, WH); orows(T, n, 22, 24, RD)
    c.outfit = T
    for i in range(5):
        g = c.group(f"leaf{i}", "body", (-3.5 + i * 1.75, -0.2, -2.4), wiggle=[6, 0, 0, 0.14, i], spring={"walk": 6, "max": 10})
        lf = c.cube("body", (-4.5 + i * 1.75, 0.05, -3.0), (2, 1, 2), group=g, mat="pixel")
        pbox(lf, G, GL, GD, top=G)
        dot(lf["top"], 0, 3, CLEAR); dot(lf["top"], 3, 3, CLEAR)
    panels = (("front", (-5, 0, -3.3), (10, 5, 1), (0, 0, -2.8), {"fwd": -70, "walk": 14, "max": 25}),
              ("back", (-5, 0, 2.3), (10, 5, 1), (0, 0, 2.8), {"fwd": 100, "walk": -14, "max": 30}),
              ("right", (-5.5, 0, -2.3), (1, 5, 4.6), (-5, 0, 0), {"sway": 16, "side": 50, "max": 20}),
              ("left", (4.5, 0, -2.3), (1, 5, 4.6), (5, 0, 0), {"sway": -16, "side": 50, "max": 20}))
    for name, frm, size, pv, sp in panels:
        g = c.group("sk_" + name, "waist", pv, spring=dict(sp, k=0.3, d=0.14), wiggle=[1, 0, 1, 0.15])
        p = c.cube("waist", frm, size, group=g, mat="pixel")
        for kk, ff in p.f.items():
            if kk in ("top", "bottom"): ff.fill(CLEAR if kk == "top" else RD); continue
            pfill(ff, R, None, None)
            scatter(ff, ["1"], [SE], step=4)
            W, H = dw(ff), dh(ff)
            for x in range(W):
                dot(ff, x, H - 2, WH); dot(ff, x, H - 1, WH if x % 3 else CLEAR)
            for x in range(W): dot(ff, x, 0, RD)

# ═════════════════════════════════════════════ 12/8 · 52 추가 치장 10종 (같은 도트 스타일)
@cos
def bunny_beanie(c):
    """토끼 비니: 머리에 꼭 맞는 하얀 뜨개 비니(분홍 골진 단에 ω 입 · 콩 코) · 길쭉한 토끼 귀 두 개 — 걸으면 귀 끝이 뒤로 폴짝 접혔다 펴짐"""
    W, WL, WD = C("fdfbff"), C("ffffff"), C("e6e0ee")
    PK, PKL, PKD = C("ffb4c8"), C("ffd4e0"), C("f08aa8")
    b = beanie(c, W, WL, WD)
    for k, f in b.f.items():
        if k in ("top", "bottom"): continue
        for y in range(4, 8):
            for x in range(dw(f)): dot(f, x, y, PKL if y == 4 else (PKD if x % 3 == 2 else PK))
    fr = b["front"]
    pat(fr, 7, 5, ["11"], [C("e05a7a")]); pat(fr, 5, 6, ["100001", "011110"], [MOUTH])
    for side in (-1, 1):
        x0 = side * 2 - 1
        g = c.group(f"ear{side}", "head", (side * 2, -8.4, 0), parent="hat", rot=(-8, 0, side * 14),
                    spring={"walk": 16, "fwd": 70, "up": -60, "side": 30, "max": 30, "k": 0.28, "d": 0.12}, wiggle=[3, 0, side * 4, 0.14, side])
        e1 = c.cube("head", (x0, -12.4, -0.5), (2, 4, 1), group=g, mat="pixel")
        pbox(e1, W, WL, None)
        for k_ in ("front", "back"):
            for y in range(1, 8): dot(e1[k_], 1, y, PK); dot(e1[k_], 2, y, PK)
        t = c.group(f"tip{side}", "head", (side * 2, -12.4, 0), parent=g, rot=(-30, 0, side * 6),
                    spring={"walk": 24, "fwd": 110, "up": -90, "side": 40, "max": 45, "k": 0.24, "d": 0.11}, wiggle=[5, 0, side * 5, 0.14, side + 1])
        e2 = c.cube("head", (x0, -15.4, -0.5), (2, 3, 1), group=t, mat="pixel")
        pbox(e2, W, None, None, top=WL)
        for k_ in ("front", "back"):
            f = e2[k_]
            for y in range(1, 6): dot(f, 1, y, PK); dot(f, 2, y, PK)
            dot(f, 0, 0, CLEAR); dot(f, 3, 0, CLEAR)

@cos
def bear_hood(c):
    """곰돌이 후드: 머리를 폭 감싼 갈색 곰 후드(동글 귀 둘 · 이마에 크림색 주둥이와 까만 콩 코 · 동글 눈) — 걸으면 귀가 통통"""
    BR, BRL, BRD = C("b07a4c"), C("c89464"), C("8a5a36")
    CR, CRD = C("f6e2c4"), C("e2c8a2")
    hb = hood8(c, BR, BRL, BRD)
    fr = hb["front"]
    pat(fr, 5, 0, ["011110", "111111", "111111"], [CR])
    pat(fr, 7, 0, ["11"], [C("3a2620")]); pat(fr, 7, 2, ["11"], [CRD])
    peyes(fr, 8, 1, gap=10, mouth=None, blush=False)
    for side in (-1, 1):
        g = c.group(f"ear{side}", "head", (side * 3, -8.6, -0.5), parent="hood", spring={"walk": 12, "fwd": -40, "up": 70, "max": 18, "k": 0.3, "d": 0.12}, wiggle=[0, 0, side * 4, 0.2, side])
        e = c.cube("head", (side * 3 - 1, -10.6, -1), (2, 2, 1), group=g, mat="pixel")
        pbox(e, BR, BRL, BRD)
        pat(e["front"], 1, 1, ["11", "11"], [CR])
        for k_ in ("front", "back"): dot(e[k_], 0, 0, CLEAR); dot(e[k_], 3, 0, CLEAR)

@cos
def mushroom_hat(c):
    """빨간 버섯 모자: 동글 납작한 빨간 버섯 갓(하얀 점 · 갓 끝에 웃는 얼굴 · 아래 크림색 주름) — 걸을 때마다 말랑말랑 통통"""
    R, RL, RD = C("ee4a52"), C("ff7a7e"), C("c83038")
    CR, CRD = C("fff2dc"), C("ead6b4")
    cap = c.cube("head", (-4, -8.6, -4), (8, 1, 8), inflate=0.5, mat="pixel")         # 머리 윗면을 덮는 받침 (흔들려도 머리가 안 보이게)
    pbox(cap, CR, None, None, clear=("bottom",))
    c.group("cap", "head", (0, -9, 0), breathe=[0.05, 0.16], scale=[1.0, -0.8, 1.0], spring={"walk": 6, "fwd": -30, "up": 60, "sway": 6, "max": 10, "k": 0.32, "d": 0.12}, wiggle=[1.5, 0, 1.5, 0.2])
    b = c.cube("head", (-5, -11, -5), (10, 2, 10), group="cap", mat="pixel")
    t = c.cube("head", (-4, -12, -4), (8, 1, 8), group="cap", mat="pixel")
    for bx in (b, t):
        for k, f in bx.f.items():
            if k == "bottom":
                pfill(f, CR)
                for x in range(1, dw(f) - 1, 2): [dot(f, x, y, CRD) for y in range(1, dh(f) - 1)]
            else: pfill(f, R, RL if k != "top" else None, RD if k != "top" else None)
    pat(t["top"], 3, 3, ["011", "111", "110"], [WH]); pat(t["top"], 10, 9, ["11", "11"], [WH]); pat(t["top"], 11, 2, ["1"], [WH])
    for k in ("right", "left", "back"): pat(b[k], 3, 1, ["11", "11"], [WH]); pat(b[k], 13, 1, ["1"], [WH])
    peyes(b["front"], 10, 0, gap=6, mouth="smile")
    pat(t["front"], 2, 0, ["11"], [WH]); pat(t["front"], 12, 0, ["1"], [WH])
    psparkle(c, "head", 3.0, -11.6, -5.1, period=3.4, group="cap")

@cos
def heart_shades(c):
    """하트 선글라스: 분홍 하트 렌즈(비침) · 진분홍 테 · 렌즈에 반짝 — 가끔 반짝 빛이 스침"""
    c.translucent = True
    PKD = C("e8507e")
    g = c.cube("head", (-4.5, -6, -4.65), (9, 3, 0), mat="pixel")
    fr = g["front"]; fr.fill(CLEAR); g["back"].fill(CLEAR)
    H = ["0110110", "1111111", "1111111", "0111110", "0011100", "0001000"]
    for lx in (1, 10):
        for y, row in enumerate(H):
            for x, ch in enumerate(row):
                if ch != "1": continue
                edge = any(not (0 <= yy < 6 and 0 <= xx < 7 and H[yy][xx] == "1") for xx, yy in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)))
                dot(fr, lx + x, y, PKD if edge else C("ff86b0", 170))
        dot(fr, lx + 2, 1, C("ffffff", 230)); dot(fr, lx + 1, 2, C("ffffff", 200))
    for x in (8, 9): dot(fr, x, 1, PKD)
    for x in (-4.6, 4.6):
        a = c.cube("head", (x, -5.5, -4.5), (0, 1, 4), mat="pixel")
        for k_, f in a.f.items(): pfill(f, PKD) if k_ in ("right", "left") else f.fill(CLEAR)
    for i, lx in enumerate((-4.0, 0.5)):
        gl = c.cube("head", (lx, -6.0, -4.72), (3, 3, 0), glow={"base": 0, "flash": [4.6, 0.45, i * 0.12, 0.6]}, mat="pixel")
        for f in gl.f.values(): f.fill(CLEAR)
        pat(gl["front"], 1, 1, ["001", "010", "100"], [WH])

@cos
def kitty_whiskers(c):
    """고양이 수염 스티커: 코끝에 분홍 하트 코 · ω 입 · 양 볼에 수염 세 가닥 (살랑살랑)"""
    s = c.cube("head", (-4, -2.2, -4.05), (8, 2, 0), mat="pixel")
    s["back"].fill(CLEAR); f = s["front"]; f.fill(CLEAR)
    pat(f, 7, 0, ["11", "11"], [C("ff8ab0")]); dot(f, 7, 0, C("ffc6d6"))
    pat(f, 5, 2, ["100001", "011110"], [MOUTH])
    WC = C("5a4248")
    for side in (-1, 1):
        g = c.group(f"wh{side}", "head", (side * 3.5, -1.4, -4.1), wiggle=[0, 0, side * 6, 0.12, side], spring={"walk": side * 8, "max": 10, "k": 0.3, "d": 0.12})
        w = c.cube("head", (side * 3.5 - (0 if side > 0 else 3), -2.2, -4.12), (3, 2, 0), group=g, mat="pixel")
        for ff in w.f.values(): ff.fill(CLEAR)
        rows = ["000111", "111000", "000000", "111111"] if side < 0 else ["111000", "000111", "000000", "111111"]
        pat(w["front"], 0, 0, rows, [WC])

@cos
def star_cape(c):
    """별밤 망토: 남색 망토에 노란 별 · 작은 점 별 · 아래 끝은 몽글 물결 · 목에 별 브로치(반짝) — 걸으면 뒤로 펄럭"""
    NV, NVL, NVD = C("3c4386"), C("525aa8"), C("2c3166")
    YE = C("ffe46a")
    col = c.cube("body", (-4.5, 0, -2.5), (9, 1, 5), mat="pixel")                       # 어깨 깃
    pbox(col, NV, NVL, NVD)
    for k_ in ("top", "bottom"):
        for y in range(2, 8):
            for x in range(2, 16): dot(col[k_], x, y, CLEAR)
    for x in range(dw(col["front"])): dot(col["front"], x, 1, YE)
    prev = None
    for i, (y0, h) in enumerate(((0.5, 6), (6.5, 6))):
        g = c.group(f"cape{i}", "body", (0, y0, 2.6), parent=prev, spring={"walk": 8 + i * 6, "fwd": 80 + i * 40, "up": -40, "max": 30 + i * 15, "k": 0.26, "d": 0.12}, wiggle=[2 + i * 2, 0, 1 + i, 0.12, i])
        p = c.cube("body", (-4.5, y0, 2.3), (9, h, 1), group=g, mat="pixel")
        pbox(p, NV, NVL if i == 0 else None, None)
        for k_ in ("back", "front"):
            f = p[k_]
            scatter(f, PLUS, [YE], step=8, off=i)
            scatter(f, ["1"], [C("c8d0ff")], step=5, off=i + 1)
            if i == 1:
                for x in range(dw(f)):
                    if x % 4 in (0, 3): dot(f, x, dh(f) - 1, CLEAR)
                    dot(f, x, dh(f) - 2 if x % 4 in (0, 3) else dh(f) - 1, NVD)
        prev = g
    br = c.cube("body", (-1, 0.6, -2.7), (2, 2, 0), mat="pixel")
    for f in br.f.values(): f.fill(CLEAR)
    pat(br["front"], 0, 0, ["0110", "1111", "0110", "1001"], [YE]); dot(br["front"], 1, 1, C("fff8d0"))
    psparkle(c, "body", -1, 0.6, -2.75, period=3.2)

@cos
def teddy_backpack(c):
    """곰인형 배낭: 등에 업힌 갈색 곰인형(동글 귀 · 크림 주둥이 · 자는 듯 웃는 얼굴 · 짧은 팔다리) — 걸음마다 통통, 가끔 고개 갸웃"""
    BR, BRL, BRD = C("c08654"), C("d8a070"), C("9a643c")
    CR = C("f6e2c4")
    c.group("bear", "body", (0, 6, 2.4), spring={"walk": 4.5, "fwd": 26, "up": -50, "max": 12, "k": 0.3, "d": 0.14})
    bd = c.cube("body", (-2.5, 5, 2.2), (5, 5, 3), group="bear", mat="pixel"); pbox(bd, BR, BRL, BRD)
    pat(bd["back"], 3, 2, ["0110", "1111", "1111", "0110"], [CR])
    c.group("head", "body", (0, 5, 3.6), parent="bear", twitch=[0, 0, 14, 4.2, 12], spring={"walk": 10, "fwd": 40, "max": 16, "k": 0.3, "d": 0.12})
    hd = c.cube("body", (-3, 0, 2.2), (6, 5, 3), group="head", mat="pixel"); pbox(hd, BR, BRL, BRD)
    fb = hd["back"]
    pat(fb, 4, 5, ["0111", "1111", "0110"], [CR]); pat(fb, 5, 5, ["11"], [C("3a2620")])
    peyes(fb, 6, 2, gap=6, closed=True, mouth=None)
    for side in (-1, 1):
        e = c.cube("body", (side * 2.5 - 1, -1, 3), (2, 1, 1), group="head", mat="pixel"); pbox(e, BR, BRL, BRD)
        pat(e["back"], 1, 0, ["11"], [CR])
        a = c.cube("body", (side * 3 - (0 if side > 0 else 1), 5.5, 2.6), (1, 3, 2), group="bear", mat="pixel"); pbox(a, BR, BRL, BRD)
        l = c.cube("body", (side * 1.5 - 1, 9.5, 3.4), (2, 1, 2), group="bear", mat="pixel"); pbox(l, BR, BRL, BRD)
        pat(l["back"], 1, 0, ["11"], [CR])
    pstraps(c, BRD, BR)

@cos
def bee_wings(c):
    """꿀벌 날개: 등에 달린 맑은 하늘빛 날개 두 쌍(비침 · 하얀 잎맥) — 쉴 새 없이 파르르 떨고 가끔 반짝"""
    c.translucent = True
    WG, WGE = C("bfe6ff", 205), C("7cbfec", 255)
    UP = ["000111111100", "011111111110", "111111111111", "111111111111", "111111111111", "111111111111", "111111111111", "011111111110", "001111111100", "000011110000"]
    LO = ["00111111", "01111111", "11111111", "11111111", "11111110", "01111100"]
    for side in (-1, 1):
        for j, (shape, y, w, h, rz) in enumerate(((UP, 0, 6, 5, 28), (LO, 4.5, 4, 3, -12))):
            g = c.group(f"w{side}{j}", "body", (side * 0.8, y + 1, 2.3), rot=(0, side * -15, side * rz), wiggle=[0, side * 22, 0, 0.9, j * 0.5], spring={"walk": 0, "sway": side * 10, "max": 14})
            x0 = side * 0.8 - (0 if side > 0 else w)
            p = c.cube("body", (x0, y, 2.3), (w, h, 0), group=g, mat="pixel")
            for k_, f in p.f.items():
                f.fill(CLEAR)
                if k_ not in ("front", "back"): continue
                for yy, row in enumerate(shape):
                    for xx, ch in enumerate(row):
                        if ch != "1": continue
                        edge = any(not (0 <= b_ < len(shape) and 0 <= a_ < len(row) and shape[b_][a_] == "1") for a_, b_ in ((xx - 1, yy), (xx + 1, yy), (xx, yy - 1), (xx, yy + 1)))
                        dot(f, xx, yy, WGE if edge else (C("ffffff", 200) if yy == len(shape) // 2 and 1 < xx < len(row) - 2 else WG))
    psparkle(c, "body", 2.5, 1.5, 2.4, period=3.6, col=C("ffffff"))

def stripes(f, a, b, step=4, y0=0, y1=None):
    for y in range(y0, y1 if y1 is not None else dh(f)):
        for x in range(dw(f)): dot(f, x, y, a if ((y - y0) // (step // 2)) % 2 == 0 else b)

@cos
def bee_suit(c):
    """꿀벌 옷: 노랑 · 까만 줄무늬 꿀벌 옷(앞에 하트 주머니) · 반바지 · 노란 양말 · 엉덩이에 동글 침 꼬리 (실룩)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    Y, YL, BK, BKL = C("ffd84a"), C("ffe88a"), C("3a3440"), C("4e4856")
    for n in ("body", "rarm", "larm"):
        p = part(T, n)
        for k, f in p.f.items():
            if k in ("top", "bottom"): pfill(f, Y); continue
            stripes(f, Y, BK, 6, 0, dh(f) if n == "body" else 8)
    f = part(T, "body")["front"]
    pat(f, 5, 10, ["011011", "111111", "111111", "011110", "001100"], [C("ff8ab0")])
    for n in ("rleg", "lleg"):
        orows(T, n, 0, 8, BK); orows(T, n, 16, 22, YL); orows(T, n, 22, 24, Y)
    c.outfit = T
    c.group("sting", "waist", (0, 4.5, 2.2), spring={"walk": 22, "sway": 26, "fwd": 60, "max": 30, "k": 0.3, "d": 0.12}, twitch=[0, 20, 14, 2.8, 6])
    s1 = c.cube("waist", (-1, 3.5, 2.1), (2, 2, 1), group="sting", mat="pixel"); pbox(s1, Y, YL, C("e8b830"))
    for k_ in ("back", "right", "left"): [dot(s1[k_], x, 2, BK) for x in range(dw(s1[k_]))]
    s2 = c.cube("waist", (-0.5, 4, 3.1), (1, 1, 1), group="sting", mat="pixel"); pbox(s2, BK, BKL)

@cos
def bear_onesie(c):
    """곰돌이 우주복: 갈색 곰 잠옷 · 크림색 동글 배 · 손발 끝 크림 발바닥(분홍 젤리) · 엉덩이에 동글 꼬리 (실룩)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    BR, BRL, BRD = C("b07a4c"), C("c89464"), C("8a5a36")
    CR, PK = C("f6e2c4"), C("ff9ab8")
    for n in ("body", "rarm", "larm", "rleg", "lleg"): ofill(T, n, BR, BRL)
    f = part(T, "body")["front"]
    for y in range(4, 23):
        for x in range(16):
            if ((x - 7.5) / 5.8) ** 2 + ((y - 14) / 9.5) ** 2 < 1: dot(f, x, y, CR)
    for n in ("rarm", "larm"): orows(T, n, 20, 24, CR)
    for n in ("rleg", "lleg"):
        orows(T, n, 22, 24, BRD)
        lf = part(T, n)["front"]
        pat(lf, 2, 17, ["1001", "0000", "0110", "0110"], [PK])
        part(T, n)["bottom"].fill(CR)
    c.outfit = T
    c.group("tail", "waist", (0, 4.5, 2.4), spring={"walk": 22, "sway": 26, "fwd": 60, "max": 30, "k": 0.3, "d": 0.12}, twitch=[0, 20, 14, 2.6, 6])
    t = c.cube("waist", (-1, 3.5, 2.2), (2, 2, 1), group="tail", mat="pixel"); pbox(t, BR, BRL, BRD)
    for k_ in ("back",): [dot(t[k_], x, y, CLEAR) for x, y in ((0, 0), (3, 0), (0, 3), (3, 3))]

# ═════════════════════════════════════════════ 12/8 · 53 칸마다 10종씩 — 머리 10
def tri_ear(c, name, parent, x, y, z, col, hi, lo, inner, w=3, h=2, twitch=None, side=1):
    """세모 귀 (고양이 · 여우 · 시바): 도트 계단 — 아래 넓은 칸 + 위로 갈수록 좁은 칸, 앞면 안쪽 색"""
    g = c.group(name, "head", (x + w / 2, y + h, z + 0.5), parent=parent, rot=(0, 0, side * 6),
                spring={"walk": 10, "fwd": -40, "up": 60, "max": 16, "k": 0.3, "d": 0.12}, **({"twitch": twitch} if twitch else {}))
    for i in range(h):
        ww = max(1, w - 2 * i) if h <= 2 else max(1, w - i)
        cx = x + (w - ww) / 2
        e = c.cube("head", (cx, y + h - 1 - i, z), (ww, 1, 1), group=g, mat="pixel")
        pbox(e, col, hi if i == h - 1 else None, None, top=hi)
        if ww >= 2: [dot(e["front"], xx, yy, inner) for xx in range(1, ww * DD - 1) for yy in range(0, 2)]
    return g

@cos
def cat_beanie(c):
    """고양이 비니: 머리에 꼭 맞는 주황 줄무늬 고양이 비니 · 세모 귀(가끔 쫑긋) · 크림 단에 분홍 코 · ω 입 · 수염"""
    OR, ORL, ORD = C("ffb066"), C("ffc88a"), C("e48a44")
    CR, CRD = C("fff0dc"), C("efd8bc")
    b = beanie(c, OR, ORL, ORD)
    for k, f in b.f.items():
        if k == "bottom": continue
        if k in ("top", "back"):
            for x in (4, 7, 10):
                for y in range(0, 3 if k == "top" else 3): dot(f, x, y if k == "back" else y, ORD)
        if k != "top":
            for y in range(4, 8):
                for x in range(dw(f)): dot(f, x, y, CR if y < 7 else CRD)
    fr = b["front"]
    pat(fr, 7, 4, ["11"], [C("ff8aa8")]); pat(fr, 5, 5, ["100001", "011110"], [MOUTH])
    for x0, rows in ((0, ["1110", "0001"]), (12, ["0111", "1000"])): pat(fr, x0, 5, rows, [C("8a6a58")])
    for side in (-1, 1):
        tri_ear(c, f"ear{side}", "hat", side * 2.4 - 2, -11.4, -2.0, OR, ORL, ORD, C("ffb0c0"), w=4, h=3, twitch=[-14, 0, side * 10, 3.4 + side * 0.4, 6], side=side)

@cos
def shiba_hood(c):
    """시바견 후드: 머리를 폭 감싼 주황 시바 후드(얼굴 둘레 크림 털 · 이마에 크림 눈썹 점) · 뾰족 세모 귀 — 걸으면 귀가 통통"""
    OR, ORL, ORD = C("f0a050"), C("ffbe78"), C("d08038")
    CR = C("fff2de")
    hb = hood8(c, OR, ORL, ORD)
    fr = hb["front"]
    for x in range(2, 14): dot(fr, x, 3, CR)
    for y in range(3, 16): dot(fr, 1, y, CR); dot(fr, 14, y, CR)
    pat(fr, 5, 1, ["11"], [CR]); pat(fr, 9, 1, ["11"], [CR])
    for side in (-1, 1):
        tri_ear(c, f"ear{side}", "hood", side * 2.4 - 2, -12.6, -1.5, OR, ORL, ORD, CR, w=4, h=4, side=side)

@cos
def panda_hat(c):
    """판다 모자: 머리에 꼭 맞는 하얀 판다 모자(단에 까만 눈 무늬 · 반짝 눈 · 콩 코) · 동글 까만 귀 (통통)"""
    W, WD, BK, BKL = C("fdfdfb"), C("e8e8ee"), C("2e2e38"), C("46465a")
    b = beanie(c, W, WH, WD)
    fr = b["front"]
    for x0 in (2, 10): pat(fr, x0, 3, ["0110", "1111", "1111", "0110"], [BK])
    for x0 in (3, 11): dot(fr, x0, 4, WH); fr.hpx(x0 * 2, 4 * 2, WH)
    pat(fr, 7, 5, ["11"], [BK]); pat(fr, 7, 7, ["11"], [BLUSH])
    for side in (-1, 1):
        g = c.group(f"ear{side}", "head", (side * 3, -8.6, -0.5), parent="hat", spring={"walk": 12, "fwd": -40, "up": 70, "max": 18, "k": 0.3, "d": 0.12}, wiggle=[0, 0, side * 4, 0.2, side])
        e = c.cube("head", (side * 3 - 1, -10.6, -1), (2, 2, 1), group=g, mat="pixel"); pbox(e, BK, BKL, None)
        for k_ in ("front", "back"): dot(e[k_], 0, 0, CLEAR); dot(e[k_], 3, 0, CLEAR)

@cos
def sheep_hood(c):
    """양 후드: 몽실몽실 하얀 양털 후드(동글동글 털 뭉치 · 꼭대기 털 방울 셋) · 양옆 돌돌 말린 뿔 — 걸으면 털이 몽실"""
    WO, WOL, WOD = C("fbf6ee"), C("ffffff"), C("e6ddd0")
    HN, HND = C("e8c08a"), C("c89a60")
    def wool(f, k): scatter(f, ["21", "12"], [WOD, WOL], step=4)
    hb = hood8(c, WO, WOL, WOD, paint=wool)
    c.group("puff", "head", (0, -8.6, 0), parent="hood", breathe=[0.06, 0.12], scale=[1, -1, 1], spring={"walk": 8, "up": 50, "max": 10, "k": 0.3, "d": 0.12})
    for x, z in ((-2.5, -1.5), (0.5, -2), (-1, 1)):
        p = c.cube("head", (x, -10.4, z), (2, 2, 2), group="puff", mat="pixel"); pbox(p, WO, WOL, WOD); pat(p["front"], 1, 1, ["1"], [WOD])
    for side in (-1, 1):
        h = c.cube("head", (side * 4.4 - (0 if side > 0 else 2), -7, -1.5), (2, 3, 3), group="hood", mat="pixel")
        pbox(h, HN, C("f4d4a4"), HND)
        for k_ in ("right", "left"): pat(h[k_], 1, 1, ["1111", "1001", "1101", "0001"], [HND])

@cos
def cupcake_hat(c):
    """컵케이크 모자: 머리에 꼭 맞는 분홍 줄무늬 종이컵(웃는 얼굴) · 위로 빙글 쌓인 딸기 크림 세 단(스프링클) · 꼭대기 체리 — 말랑 흔들"""
    PP, PPL = C("ffc4d4"), C("ffe0e8")
    FR, FRL, FRD = C("fff0f4"), C("ffffff"), C("f4d2dc")
    SPR = [C("ff5a7a"), C("5aa8ff"), C("ffd84a"), C("8ee0a0")]
    b = beanie(c, PP, None, None, h=4)
    for k, f in b.f.items():
        if k in ("bottom", "top"): continue
        for x in range(dw(f)):
            for y in range(dh(f)): dot(f, x, y, PPL if x % 4 < 2 else PP)
        for x in range(dw(f)): dot(f, x, 0, FRD)
    peyes(b["front"], 8, 3, gap=6, mouth="smile")
    c.group("cream", "head", (0, -8.6, 0), parent="hat", breathe=[0.05, 0.16], scale=[1, -0.8, 1], spring={"walk": 7, "fwd": -30, "up": 70, "sway": 7, "max": 12, "k": 0.3, "d": 0.12}, wiggle=[1, 0, 2, 0.18])
    for i, (w, y) in enumerate(((9, -10.6), (7, -12.6), (4, -14.6))):
        t = c.cube("head", (-w / 2, y, -w / 2), (w, 2, w), group="cream", mat="pixel")
        pbox(t, FR, FRL, FRD, top=FR)
        for k_, f in t.f.items():
            if k_ == "bottom": continue
            for j, (x, yy) in enumerate(((2, 1), (7, 2), (11, 1), (15, 2), (5, 0))):
                if x < dw(f) and yy < dh(f): dot(f, x, yy, SPR[(j + i) % 4])
            if k_ != "top":
                for x in range(0, dw(f), 3): dot(f, x, dh(f) - 1, CLEAR)
    pcherry(c, "head", -1, -16.6, -1, "cream")

@cos
def toast_hat(c):
    """식빵 모자: 머리 위에 얹은 폭신한 식빵 한 장(노릇한 테두리 · 웃는 얼굴) · 가운데 녹아내리는 버터 (말랑 · 반짝)"""
    BR, BRL, BRD = C("d89050"), C("eaa868"), C("b06e34")
    IN, IND = C("fff0cc"), C("f4dcaa")
    pl = c.cube("head", (-4, -8.6, -4), (8, 1, 8), inflate=0.5, mat="pixel"); pbox(pl, IN, None, None, clear=("bottom",))
    c.group("toast", "head", (0, -8.6, 0), breathe=[0.05, 0.16], scale=[1, -0.8, 1], spring={"walk": 6, "fwd": -30, "up": 60, "sway": 6, "max": 10, "k": 0.32, "d": 0.12}, wiggle=[1.5, 0, 1.5, 0.2])
    b = c.cube("head", (-5, -10.6, -5), (10, 2, 10), group="toast", mat="pixel")
    pbox(b, BR, BRL, BRD, top=IN, bottom=BRD)
    tf = b["top"]
    for i in range(dw(tf)): dot(tf, i, 0, BR); dot(tf, i, dh(tf) - 1, BR); dot(tf, 0, i, BR); dot(tf, dw(tf) - 1, i, BR)
    scatter(tf, ["1"], [IND], step=5)
    hump = c.cube("head", (-4, -11.6, -1), (8, 1, 6), group="toast", mat="pixel")     # 뒤쪽 식빵 봉긋한 머리
    pbox(hump, BR, BRL, BRD, top=BRL)
    peyes(b["front"], 10, 0, gap=6, mouth="smile")
    bt = c.cube("head", (-1, -11.4, -3.5), (2, 1, 2), group="toast", mat="pixel"); pbox(bt, C("ffe46a"), C("fff4b0"), C("f0c040"))
    psparkle(c, "head", 1.0, -12.4, -3.6, period=3.0, group="toast")

@cos
def watermelon_hat(c):
    """수박 모자: 머리에 쏙 씌운 반쪽 수박(초록 줄무늬 · 아래 하얀 속껍질과 빨간 속살 · 까만 씨) · 꼭대기 꼭지와 동글 덩굴 (살랑)"""
    G, GL, GD = C("5cc062"), C("7ed47c"), C("3a8e48")
    RE, RED = C("ff5a6a"), C("e03a50")
    b = beanie(c, G, GL, GD, h=4)
    for k, f in b.f.items():
        if k == "bottom": continue
        for x in range(dw(f)):
            for y in range(dh(f)):
                if (x + (y // 2)) % 5 in (0, 1): dot(f, x, y, GD)
    r = c.cube("head", (-4, -5, -4), (8, 1, 8), inflate=0.75, group="hat", mat="pixel")
    for k, f in r.f.items():
        if k in ("top", "bottom"): f.fill(CLEAR); continue
        for x in range(dw(f)): dot(f, x, 0, WH); dot(f, x, 1, RE)
        for x in range(2, dw(f), 5): dot(f, x, 1, C("2a2a2a"))
    c.group("stem", "head", (0, -8.6, 0), parent="hat", spring={"walk": 14, "fwd": -80, "up": 90, "max": 30, "k": 0.3, "d": 0.12}, wiggle=[4, 0, 6, 0.14])
    s = c.cube("head", (-0.5, -10.6, -0.5), (1, 2, 1), group="stem", mat="pixel"); pbox(s, C("6a8a3a"), C("8aa850"))
    v = c.cube("head", (0.5, -10.6, -0.5), (2, 2, 0), group="stem", mat="pixel")
    for f in v.f.values(): f.fill(CLEAR)
    for k_ in ("front", "back"): pat(v[k_], 0, 0, ["0110", "1001", "0001", "0110"], [GL])

@cos
def duck_cap(c):
    """오리 모자: 머리에 꼭 맞는 노란 오리 모자 · 앞으로 쭉 내민 주황 부리 챙 · 동글 눈 · 정수리 깃털 한 가닥 (통통)"""
    Y, YL, YD = C("ffe060"), C("fff29e"), C("f0bc38")
    OR, ORL, ORD = C("ff9a3a"), C("ffb868"), C("e07a24")
    b = beanie(c, Y, YL, YD)
    peyes(b["front"], 8, 1, gap=8, mouth=None)
    c.group("bill", "head", (0, -4.6, -4.4), parent="hat", spring={"walk": 6, "up": 40, "max": 8, "k": 0.3, "d": 0.12})
    bl = c.cube("head", (-3, -5, -7.4), (6, 1, 3), group="bill", mat="pixel"); pbox(bl, OR, ORL, ORD, top=OR)
    pat(bl["top"], 3, 1, ["1", "0", "0", "0"], [ORD]); pat(bl["top"], 8, 1, ["1"], [ORD])
    for k_ in ("top",):
        f = bl[k_]; dot(f, 0, 0, CLEAR); dot(f, dw(f) - 1, 0, CLEAR)
    c.group("tuft", "head", (0, -8.6, 0), parent="hat", spring={"walk": 20, "fwd": -100, "up": 130, "max": 40, "k": 0.28, "d": 0.11}, wiggle=[6, 0, 8, 0.15])
    t = c.cube("head", (-0.5, -10.6, -0.5), (1, 2, 1), group="tuft", mat="pixel"); pbox(t, YD, Y)
    t2 = c.cube("head", (0.5, -11.1, -0.5), (1, 1, 1), group="tuft", mat="pixel"); pbox(t2, YD, Y)

@cos
def star_headband(c):
    """별 더듬이 머리띠: 분홍 머리띠(하얀 땡땡이) 위로 통통 튀는 용수철 더듬이 둘 · 끝에 반짝 빛나는 노란 별"""
    PK, PKL, PKD = C("ff9ab8"), C("ffc6d6"), C("e0628c")
    YE, YED = C("ffe46a"), C("f0c040")
    for frm, size in (((-4, -8.6, -1), (8, 1, 2)), ((-4.6, -8, -1), (1, 4, 2)), ((3.6, -8, -1), (1, 4, 2))):
        bb = c.cube("head", frm, size, mat="pixel"); pbox(bb, PK, PKL, PKD)
        for f in bb.f.values(): scatter(f, ["1"], [WH], step=4)
    for side in (-1, 1):
        g1 = c.group(f"ant{side}", "head", (side * 2, -8.6, 0), rot=(0, 0, side * 16), spring={"walk": 16, "fwd": 70, "up": -70, "side": 30, "max": 30, "k": 0.24, "d": 0.1})
        st = c.cube("head", (side * 2 - 0.5, -11.6, -0.5), (1, 3, 0), group=g1, mat="pixel")
        for f in st.f.values(): f.fill(CLEAR)
        for k_ in ("front", "back"): pat(st[k_], 0, 0, ["10", "01", "10", "01", "10", "01"], [PKD])
        g2 = c.group(f"star{side}", "head", (side * 2, -11.6, 0), parent=g1, spring={"walk": 24, "fwd": 100, "up": -100, "side": 40, "max": 40, "k": 0.22, "d": 0.1}, wiggle=[0, 0, side * 8, 0.16, side])
        s = c.cube("head", (side * 2 - 1.5, -14.6, 0), (3, 3, 0), group=g2, mat="pixel")
        for f in s.f.values(): f.fill(CLEAR)
        for k_ in ("front", "back"): pat(s[k_], 0, 0, STAR6, [YE]); dot(s[k_], 2, 2, C("fff8d0")); dot(s[k_], 1, 3, YED); dot(s[k_], 3, 3, YED)
        gl = c.cube("head", (side * 2 - 1.5, -14.6, -0.05), (3, 3, 0), group=g2, glow={"base": 0.3, "flash": [2.6, 0.4, side * 0.6, 0.9]}, mat="pixel")
        for f in gl.f.values(): f.fill(CLEAR)
        pat(gl["front"], 1, 1, PLUS, [C("fffbe0")])

@cos
def flower_crown(c):
    """꽃 화관: 머리에 두른 초록 덩굴 · 빙 둘러 핀 분홍 · 노랑 · 하양 작은 꽃 여덟 송이 (살랑살랑)"""
    G, GL, GD = C("6cc866"), C("92dc84"), C("4aa050")
    FL = [(C("ff9ab8"), C("ffd0de")), (C("ffe46a"), C("fff4b0")), (WH, C("f2f2f8")), (C("c4b2f2"), C("e2d8ff"))]
    r = c.cube("head", (-4, -8, -4), (8, 1, 8), inflate=0.7, mat="pixel")
    for k, f in r.f.items():
        if k in ("top", "bottom"): f.fill(CLEAR); continue
        pfill(f, G); [dot(f, x, 0 if x % 3 else 1, GL) for x in range(dw(f))]
    spots = [((-1, -8.9, -5.3), "front"), ((-3.6, -8.9, -5.2), "front"), ((1.6, -8.9, -5.2), "front"), ((-5.3, -8.9, -1), "right"),
             ((4.3, -8.9, -1), "left"), ((-1, -8.9, 4.3), "back"), ((-5.3, -8.9, 2.2), "right"), ((4.3, -8.9, 2.2), "left")]
    for i, ((x, y, z), face) in enumerate(spots):
        col, hi = FL[i % 4]
        size = (2, 2, 1) if face in ("front", "back") else (1, 2, 2)
        g = c.group(f"fl{i}", "head", (x + size[0] / 2, y + 2, z + size[2] / 2), wiggle=[0, 0, 6, 0.14, i] if face in ("front", "back") else [6, 0, 0, 0.14, i])
        fl = c.cube("head", (x, y, z), size, group=g, mat="pixel")
        for k_, f in fl.f.items():
            pfill(f, col)
            pat(f, 0, 0, ["0110", "1221", "1221", "0110"][:dh(f)] if dw(f) >= 4 else ["1"], [col, C("ffd84a") if col != C("ffe46a") else C("ff9a3a")])
            dot(f, 0, 0, CLEAR) if dw(f) >= 4 else None; dot(f, 3, 0, CLEAR) if dw(f) >= 4 else None
            dot(f, 0, 3, CLEAR) if dw(f) >= 4 and dh(f) >= 4 else None; dot(f, 3, 3, CLEAR) if dw(f) >= 4 and dh(f) >= 4 else None

# ═════════════════════════════════════════════ 12/8 · 53 — 얼굴 10
def shades(c, shape, lens, rim, hi_pos=((2, 1), (1, 2)), y0=-6, temple=None):
    """모양 렌즈 안경 (하트 · 별 · 고양이 눈): shape = 점 문자열 (1 = 렌즈), 테두리는 자동"""
    c.translucent = True
    H, W = len(shape), len(shape[0])
    g = c.cube("head", (-4.5, y0, -4.65), (9, (H + 1) // 2, 0), mat="pixel")
    fr = g["front"]; fr.fill(CLEAR); g["back"].fill(CLEAR)
    for lx in (1, 17 - W):
        for y, row in enumerate(shape):
            for x, ch in enumerate(row if lx == 1 else row[::-1]):
                if ch != "1": continue
                rr = shape
                src = (lambda xx, yy: 0 <= yy < H and 0 <= xx < W and (rr[yy] if lx == 1 else rr[yy][::-1])[xx] == "1")
                edge = not all(src(a_, b_) for a_, b_ in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)))
                dot(fr, lx + x, y, rim if edge else lens)
        for hx, hy in hi_pos: dot(fr, lx + (hx if lx == 1 else W - 1 - hx), hy, C("ffffff", 230))
    for x in range(W + 1, 17 - W): dot(fr, x, 1, rim)
    for x in (-4.6, 4.6):
        a = c.cube("head", (x, y0 + 0.5, -4.5), (0, 1, 4), mat="pixel")
        for k_, f in a.f.items(): pfill(f, temple or rim) if k_ in ("right", "left") else f.fill(CLEAR)
    for i, lx in enumerate((-4.0, 0.5)):
        gl = c.cube("head", (lx, y0, -4.72), (3, 3, 0), glow={"base": 0, "flash": [4.6, 0.45, i * 0.12, 0.6]}, mat="pixel")
        for f in gl.f.values(): f.fill(CLEAR)
        pat(gl["front"], 1, 1, ["001", "010", "100"], [WH])

@cos
def star_shades(c):
    """별 선글라스: 비치는 노란 별 렌즈 · 주황 테 · 렌즈에 반짝 — 가끔 반짝 빛이 스침"""
    shades(c, ["0001000", "0011100", "1111111", "0111110", "0111110", "1100011"], C("ffe46a", 215), C("f29a3a"), hi_pos=((3, 2), (2, 3)))

@cos
def cateye_specs(c):
    """고양이 눈 안경: 바깥 끝이 고양이 귀처럼 쏙 올라간 분홍 테 · 맑은 렌즈 · 반짝"""
    shades(c, ["1000000", "1100000", "1111111", "1111111", "1111111", "0111110"], C("eaf6ff", 90), C("ff7aa4"), hi_pos=((2, 3), (3, 3)))

@cos
def heart_eyes(c):
    """하트 눈 스티커: 두 눈 위에 콩닥콩닥 뛰는 빨강 하트 (반짝 빛)"""
    for i, x in enumerate((-3.0, 1.0)):
        g = c.group(f"h{i}", "head", (x + 1.25, -3.0, -4.06), breathe=[0.22, 0.25, i * 0.1], scale=[1, 1, 0])
        h = c.cube("head", (x, -4.0, -4.06), (2.5, 2, 0), group=g, mat="pixel")
        for f in h.f.values(): f.fill(CLEAR)
        pat(h["front"], 0, 0, ["01010", "11111", "01110", "00100"], [C("ff4a6a")]); dot(h["front"], 1, 1, C("ffb4c4"))
        gl = c.cube("head", (x, -4.0, -4.1), (2.5, 2, 0), group=g, glow={"base": 0.25, "pulse": [0.3, 0.25, i * 0.1]}, mat="pixel")
        for f in gl.f.values(): f.fill(CLEAR)
        pat(gl["front"], 0, 0, ["01010", "11111", "01110", "00100"], [C("ff6a8a")])

@cos
def bandaid_stickers(c):
    """반창고 스티커: 볼에 비스듬히 붙인 하트 반창고 · 코에 작은 별 반창고 — 가끔 반짝"""
    BA, BAD = C("ffe2c4"), C("f2c49a")
    s = c.cube("head", (0.5, -2.5, -4.05), (3, 2, 0), mat="pixel")
    s["back"].fill(CLEAR); f = s["front"]; f.fill(CLEAR)
    pat(f, 0, 0, ["000111", "001111", "011111", "111110"][:4], [BA])
    pat(f, 0, 0, ["000110", "001000", "010000", "100000"], [BAD])
    pat(f, 2, 1, ["11", "1"], [C("ff8ab0")])
    n = c.cube("head", (-1, -2.6, -4.06), (2, 1, 0), mat="pixel")
    n["back"].fill(CLEAR); nf = n["front"]; nf.fill(CLEAR)
    pat(nf, 0, 0, ["1111", "1111"], [BA]); dot(nf, 1, 0, C("ffd84a")); dot(nf, 2, 1, C("ffd84a"))
    psparkle(c, "head", 2.8, -3.8, -4.1, period=4.0)

@cos
def bunny_teeth(c):
    """토끼 앞니 스티커: 분홍 콩 코 · ω 입 아래 하얀 앞니 두 개가 쏙 · 짧은 수염 (코가 씰룩)"""
    s = c.cube("head", (-4, -2.2, -4.05), (8, 2, 0), mat="pixel")
    s["back"].fill(CLEAR); f = s["front"]; f.fill(CLEAR)
    pat(f, 5, 1, ["100001", "011110"], [MOUTH])
    for x0, rows in ((1, ["1100", "0011"]), (11, ["0011", "1100"])): pat(f, x0, 1, rows, [C("8a6a58")])
    c.group("nose", "head", (0, -2.0, -4.1), twitch=[0, 0, 0, 1.8, 4], breathe=[0.15, 0.4], scale=[1, 0.6, 0])
    n = c.cube("head", (-0.5, -2.4, -4.08), (1, 1, 0), group="nose", mat="pixel")
    for ff in n.f.values(): ff.fill(CLEAR)
    pat(n["front"], 0, 0, ["11", "11"], [C("ff8aa8")]); dot(n["front"], 0, 0, C("ffc6d6"))
    t = c.cube("head", (-1, -1.2, -4.3), (2, 1, 0.3), mat="pixel")
    pbox(t, WH, None, C("e8e8ee"))
    for k_ in ("front",): [dot(t[k_], 2, y, C("d8d8e0")) for y in range(2)]

@cos
def cat_mask(c):
    """고양이 마스크: 입을 가린 민트 마스크(ω 고양이 입 · 분홍 코 · 수염) · 양옆 귀걸이 끈"""
    MT, MTL, MTD = C("b8f0dc"), C("d8fff0"), C("8cd8bc")
    m = c.cube("head", (-4, -2.4, -4.6), (8, 2, 1), mat="pixel")
    pbox(m, MT, MTL, MTD)
    fr = m["front"]
    pat(fr, 7, 0, ["11"], [C("ff8aa8")]); pat(fr, 5, 1, ["100001", "011110"], [C("4a6a5e")])
    for x0, rows in ((0, ["1110", "0001"]), (12, ["0111", "1000"])): pat(fr, x0, 1, rows, [C("6a9a88")])
    for x in (-4.6, 4.6):
        a = c.cube("head", (x, -3.0, -4.4), (0, 1, 4), mat="pixel")
        for k_, f in a.f.items(): pfill(f, MTD) if k_ in ("right", "left") else f.fill(CLEAR)

@cos
def lollipop(c):
    """막대사탕: 입에 문 하얀 막대 끝에 분홍 · 하양 빙글 소용돌이 사탕 (살랑 · 반짝)"""
    c.group("pop", "head", (1.5, -1.2, -4.2), rot=(0, -20, -10), spring={"walk": 10, "fwd": -30, "max": 14, "k": 0.3, "d": 0.12}, wiggle=[0, 4, 6, 0.16])
    st = c.cube("head", (1, -1.5, -7), (1, 1, 3), group="pop", mat="pixel"); pbox(st, WH, None, C("e6e6ee"))
    cd = c.cube("head", (-0.5, -4, -8), (4, 4, 1), group="pop", mat="pixel")
    SW = ["00122100", "01211210", "12112121", "21121112", "21211212", "12121121", "01212210", "00122100"]
    for k_, f in cd.f.items():
        if k_ in ("front", "back"): f.fill(CLEAR); pat(f, 0, 0, SW, [C("ff7aa4"), WH])
        else: pfill(f, C("ff7aa4"))
    dot(cd["front"], 2, 2, C("ffffff", 250))
    psparkle(c, "head", 2.0, -4.6, -8.1, period=3.4, group="pop")

@cos
def bubble_gum(c):
    """풍선껌: 입 앞에서 분홍 풍선껌이 부풀었다 작아졌다 (반질 반짝)"""
    c.translucent = True
    PK, PKL, PKD = C("ff8ab8", 235), C("ffc0dc", 235), C("f06a9e", 235)
    c.group("gum", "head", (0, -1.6, -4.2), breathe=[0.35, 0.12], scale=[1, 1, 1])
    for frm, size in (((-1.5, -3.2, -6.6), (3, 3, 2)), ((-1, -3.7, -6.4), (2, 4, 1.6)), ((-2, -2.7, -6.4), (4, 2, 1.6))):
        b = c.cube("head", frm, size, group="gum", mat="pixel"); pbox(b, PK, PKL, PKD)
    for k_ in ("front",):
        pass
    gl = c.cube("head", (-1.0, -3.0, -6.65), (1, 1, 0), group="gum", glow={"base": 0.4, "pulse": [0.3, 0.12]}, mat="pixel")
    for f in gl.f.values(): f.fill(CLEAR)
    pat(gl["front"], 0, 0, ["1"], [WH])

@cos
def swim_goggles(c):
    """물안경: 동글 하늘빛 렌즈 두 개(비침 · 반짝) · 민트 테 · 머리 뒤로 두른 줄"""
    c.translucent = True
    MT, MTD = C("7ee0c0"), C("4cb894")
    LS = C("a8dcff", 150)
    for i, x in enumerate((-3.6, 0.6)):
        l = c.cube("head", (x, -5.0, -5.0), (3, 3, 1), mat="pixel")
        pbox(l, MT, None, MTD)
        f = l["front"]
        pat(f, 1, 1, ["1111", "1111", "1111", "1111"], [LS]); dot(f, 0, 0, CLEAR); dot(f, 5, 0, CLEAR); dot(f, 0, 5, CLEAR); dot(f, 5, 5, CLEAR)
        dot(f, 1, 1, C("ffffff", 230)); dot(f, 2, 1, C("ffffff", 200))
    br = c.cube("head", (-0.6, -4.0, -4.8), (1.2, 1, 1), mat="pixel"); pbox(br, MTD)
    s = c.cube("head", (-4, -4.4, -4), (8, 1, 8), inflate=0.45, mat="pixel")
    pbox(s, MTD, clear=("top", "bottom", "front"))
    for k_ in ("right", "left", "back"): scatter(s[k_], ["1"], [MT], step=3)

@cos
def flower_pin(c):
    """꽃 머리핀: 왼쪽 머리에 커다란 분홍 다섯잎 꽃(노란 꽃술) · 초록 잎 · 오른쪽엔 작은 하얀 꽃 (살랑 · 반짝)"""
    PK, PKL, PKD = C("ff9ab8"), C("ffd0de"), C("e0628c")
    FLW = ["00011000", "01111110", "01122110", "11233211", "11233211", "01122110", "01111110", "00011000"]
    for side, (x, y, z, n, cols) in ((-1, (-4.6, -7.8, -2.4, 4, [PK, PKL, C("ffd84a")])), (1, (4.6, -7.0, -0.4, 2, [WH, C("f2f2f8"), C("ffd84a")]))):
        g = c.group(f"fl{side}", "head", (x, y + n / 2, z + n / 2), wiggle=[side * 5, 0, 0, 0.16, side], spring={"walk": 8, "max": 10, "k": 0.3, "d": 0.12})
        p = c.cube("head", (x, y, z), (0, n, n), group=g, mat="pixel")
        for k_, f in p.f.items():
            f.fill(CLEAR)
            if k_ in ("right", "left"):
                if n == 4: pat(f, 0, 0, FLW, cols)
                else: pat(f, 0, 0, ["0110", "1231", "1321", "0110"], cols)
        if side < 0:
            lf = c.cube("head", (x, y + 3, z - 1.4), (0, 2, 2), group=g, mat="pixel")
            for k_, f in lf.f.items():
                f.fill(CLEAR)
                if k_ in ("right", "left"): pat(f, 0, 0, ["0011", "0111", "1110", "1100"], [C("6cc866")])
        gl = c.cube("head", (x + side * 0.05, y, z), (0, 2, 2), group=g, glow={"base": 0, "flash": [3.4, 0.4, side * 0.7, 0.8]}, mat="pixel")
        for k_, f in gl.f.items():
            f.fill(CLEAR)
            if k_ in ("right", "left"): pat(f, 0, 0, PLUS, [WH])

# ═════════════════════════════════════════════ 12/8 · 53 — 몸 10
@cos
def bunny_backpack(c):
    """토끼 배낭: 등에 업은 분홍 토끼 얼굴 가방(동글 눈 · 볼터치 · 콩 코) · 위로 쫑긋 선 긴 귀 (걸으면 귀가 폴짝 접힘)"""
    PK, PKL, PKD = C("ffc4d6"), C("ffe0ea"), C("f29ab6")
    c.group("pack", "body", (0, 2.0, 2.3), spring={"walk": 4.5, "fwd": 26, "up": -50, "max": 12, "k": 0.3, "d": 0.14})
    b = c.cube("body", (-3.5, 2, 2.2), (7, 7, 3), group="pack", mat="pixel"); pbox(b, PK, PKL, PKD)
    fb = b["back"]
    for xy in ((0, 0), (13, 0), (0, 13), (13, 13)): dot(fb, *xy, CLEAR)
    peyes(fb, 7, 5, gap=6, mouth="w")
    pat(fb, 6, 6, ["11"], [C("f06a8e")])
    for side in (-1, 1):
        g = c.group(f"ear{side}", "body", (side * 1.5, 2.0, 4.7), parent="pack", rot=(-10, 0, side * 10),
                    spring={"walk": 16, "fwd": 70, "up": -60, "side": 30, "max": 30, "k": 0.28, "d": 0.12}, wiggle=[3, 0, side * 4, 0.14, side])
        e = c.cube("body", (side * 1.5 - 1, -2, 4.2), (2, 4, 1), group=g, mat="pixel"); pbox(e, PK, PKL, None)
        for y in range(1, 8): dot(e["back"], 1, y, C("ff9ab8")); dot(e["back"], 2, y, C("ff9ab8"))
        dot(e["back"], 0, 0, CLEAR); dot(e["back"], 3, 0, CLEAR); dot(e["front"], 0, 0, CLEAR); dot(e["front"], 3, 0, CLEAR)
    pstraps(c, PKD, PK)

@cos
def taiyaki_bag(c):
    """붕어빵 가방: 어깨끈에 달랑이는 노릇노릇 붕어빵(비늘 무늬 · 동글 눈 · 꼬리 살랑)"""
    BR, BRL, BRD = C("e8a860"), C("f6c47e"), C("c07e3c")
    st = c.cube("body", (-6, 2, -2.5), (12, 1, 5), pivot=(0, 2.5, 0), rot=(0, 0, 38), mat="pixel")
    pbox(st, C("8a5a3a"), C("a87050"), None)
    for k_ in ("top", "bottom"):
        for y in range(2, 8):
            for x in range(24): dot(st[k_], x, y, CLEAR)
    c.group("fish", "body", (3.6, 6.8, -2.4), hang=1, spring={"walk": 14, "fwd": 60, "sway": 18, "max": 28, "k": 0.26, "d": 0.12})
    p = c.cube("body", (1, 7, -3.8), (5, 3, 1), group="fish", mat="pixel")
    for k, f in p.f.items():
        pfill(f, BR, BRL, BRD)
        if k in ("front", "back"):
            for y in range(1, 5):
                for x in range(3, 9):
                    if (x + y) % 3 == 0: dot(f, x, y, BRD)
            dot(f, 0, 0, CLEAR); dot(f, 0, 5, CLEAR); dot(f, 9, 0, CLEAR); dot(f, 9, 5, CLEAR)
    peyes(p["front"], 2, 1, gap=0, mouth=None, blush=False)
    tg = c.group("tail", "body", (6, 8.5, -3.3), parent="fish", wiggle=[0, 14, 0, 0.3])
    t = c.cube("body", (6, 7.5, -3.8), (1, 2, 1), group=tg, mat="pixel"); pbox(t, BR, BRL, BRD)
    t2 = c.cube("body", (7, 7, -3.8), (1, 3, 1), group=tg, mat="pixel"); pbox(t2, BRL, None, BRD)

@cos
def turtle_shell(c):
    """거북이 등껍질 배낭: 등에 업은 동글 초록 등껍질(육각 무늬) · 아래로 빼꼼 나온 짧은 꼬리 (살랑)"""
    G, GL, GD, GDD = C("7cc46c"), C("9ed88a"), C("5aa052"), C("447e40")
    c.group("pack", "body", (0, 4.0, 2.3), spring={"walk": 4, "fwd": 24, "up": -40, "max": 10, "k": 0.3, "d": 0.14})
    a = c.cube("body", (-3, 1, 2), (6, 9, 2.9), group="pack", mat="pixel")
    b = c.cube("body", (-4, 2, 2), (8, 7, 3), group="pack", mat="pixel")
    for bx in (a, b):
        pbox(bx, G, GL, GD)
        f = bx["back"]
        W_, H_ = dw(f), dh(f)
        for y in range(H_):
            for x in range(W_):
                gx, gy = (x + (2 if (y // 5) % 2 else 0)) % 5, y % 5                  # 엇갈린 등딱지 판 (가운데 밝게)
                if gx == 0 or gy == 0: dot(f, x, y, GDD)
                elif gx == 2 and gy == 2: dot(f, x, y, GL)
    rim = c.cube("body", (-4.5, 8.5, 1.9), (9, 1, 3.3), group="pack", mat="pixel"); pbox(rim, C("e8d498"), C("f4e4b0"), C("c8b070"))
    tg = c.group("tail", "body", (0, 10, 4), parent="pack", wiggle=[0, 0, 14, 0.24], spring={"walk": 14, "fwd": 40, "max": 20})
    t = c.cube("body", (-0.5, 9.5, 3.5), (1, 2, 1), group=tg, mat="pixel"); pbox(t, C("b8e0a0"), None, C("8ac07a"))
    pstraps(c, GD, G)

def feather_wing(c, name, side, col, hi, lo, y=1, w=5, h=6, rz=20, flap=0.18, glow=None):
    """작은 날개 (천사 · 악마): 좌우 대칭 모양, V 로 펼침"""
    WING = ["0011111100", "0111111110", "1111111111", "1111111111", "1111111111", "1111111111",
            "1111111111", "1111111111", "1111111111", "1111111111", "1111111111", "0110110110"][:h * 2]
    g = c.group(f"{name}{side}", "body", (side * 1.0, y + 1, 2.3), rot=(0, 0, side * rz), wiggle=[0, side * 6, side * 6, flap, side], spring={"walk": 0, "sway": side * 18, "fwd": 16, "max": 22, "k": 0.3, "d": 0.12})
    x0 = side * 1.0 - (0 if side > 0 else w)
    p = c.cube("body", (x0, y, 2.2), (w, h, 1), group=g, mat="pixel")
    pbox(p, col, hi, lo)
    for k_ in ("front", "back"):
        f = p[k_]; f.fill(CLEAR)
        for yy, row in enumerate(WING):
            for xx, ch in enumerate(row[:w * 2]):
                if ch == "1":
                    edge = yy + 1 >= len(WING) or WING[yy + 1][xx] == "0"
                    dot(f, xx, yy, lo if edge else (hi if yy < 2 else col))
        for xx in range(1, w * 2 - 1):
            if xx % 3: dot(f, xx, 5, hi)
    return g

@cos
def angel_wings(c):
    """천사 날개: 등에 달린 보송한 하얀 날개 한 쌍(끝이 몽글) · 머리 위 동동 뜬 금빛 고리(빛남)"""
    for side in (-1, 1): feather_wing(c, "wing", side, C("f4f6ff"), WH, C("b8c2e8"))
    c.group("halo", "body", (0, -10.5, 0), wiggle=[0, 0, 0, 0.1], breathe=[0.05, 0.1], scale=[1, 0, 1], spring={"walk": 10, "up": -60, "max": 10, "k": 0.3, "d": 0.12})
    h = c.cube("body", (-3, -11, -3), (6, 0.5, 6), group="halo", mat="pixel")
    for k_, f in h.f.items():
        f.fill(C("ffe46a"))
        if k_ in ("top", "bottom"):
            for y in range(2, 10):
                for x in range(2, 10): dot(f, x, y, CLEAR)
    gl = c.cube("body", (-3, -11.05, -3), (6, 0, 6), group="halo", glow={"base": 0.5, "pulse": [0.3, 0.1]}, mat="pixel")
    for k_, f in gl.f.items():
        f.fill(CLEAR)
        if k_ == "top":
            for i in range(12): dot(f, i, 0, C("fff4b0")); dot(f, i, 11, C("fff4b0")); dot(f, 0, i, C("fff4b0")); dot(f, 11, i, C("fff4b0"))

@cos
def devil_wings(c):
    """꼬마 악마 날개: 등에 달린 보라 박쥐 날개 한 쌍(파닥) · 엉덩이에 하트 끝 꼬리 (살랑)"""
    PU, PUL, PUD = C("9a6ad8"), C("b48ae8"), C("6e48a8")
    BAT = ["100000000000", "110000000001", "111000000011", "111100000111", "111111111111", "111111111111", "111111111111", "111111111111", "110111011101", "100010001000"]
    for side in (-1, 1):
        g = c.group(f"wing{side}", "body", (side * 1.0, 2.0, 2.3), rot=(0, 0, side * 15), wiggle=[0, side * 6, side * 8, 0.3, side], spring={"walk": 0, "sway": side * 18, "fwd": 16, "max": 22, "k": 0.3, "d": 0.12})
        x0 = side * 1.0 - (0 if side > 0 else 6)
        p = c.cube("body", (x0, 1, 2.2), (6, 5, 0), group=g, mat="pixel")
        for k_, f in p.f.items():
            f.fill(CLEAR)
            if k_ not in ("front", "back"): continue
            flip = (side < 0) == (k_ == "back")
            for yy, row in enumerate(BAT):
                r = row[::-1] if flip else row
                for xx, ch in enumerate(r):
                    if ch == "1": dot(f, xx, yy, PUD if yy == 0 or (xx % 3 == 0 and yy > 2) else (PUL if yy < 3 else PU))
    prev = None
    for i in range(3):
        g = c.group(f"tail{i}", "waist", (0, 5 + i * 1.5, 2.2 + i * 1.0), parent=prev, rot=(30 if i == 0 else 15, 0, 0), wiggle=[4, 0, 10, 0.18, i * 0.7], spring={"walk": 10 + i * 5, "fwd": 50, "max": 25})
        t = c.cube("waist", (-0.5, 5 + i * 1.5, 2.2 + i * 1.0), (1, 1.5, 1), group=g, mat="pixel"); pbox(t, PUD, PU)
        prev = g
    hp = c.cube("waist", (-1, 9.5, 5.1), (2, 2, 0), group=prev, mat="pixel")
    for f in hp.f.values(): f.fill(CLEAR)
    for k_ in ("front", "back"): pat(hp[k_], 0, 0, ["0110", "1111", "0110", "0000"][:2] + ["1111", "0110"][:0] + ["0110", "0000"], [C("ff5a8a")])
    pat(hp["back"], 0, 0, ["1001", "1111", "0110"][:0] + ["0110", "1111"], [C("ff5a8a")])

@cos
def heart_balloon(c):
    """하트 풍선: 등 뒤로 끈에 매달려 둥실둥실 떠오른 분홍 하트 풍선 (반질 반짝 · 흔들흔들)"""
    PK, PKL, PKD = C("ff6a9a"), C("ffa0c0"), C("e04a7a")
    c.group("str", "body", (2.5, 4, 2.2), rot=(-14, 0, 8), spring={"walk": 14, "fwd": 70, "side": 30, "max": 25, "k": 0.2, "d": 0.08}, wiggle=[4, 0, 6, 0.08])
    s = c.cube("body", (2.5, -12, 2.2), (0, 16, 0.5), group="str", mat="pixel")
    for k_, f in s.f.items(): f.fill(C("f4f4f8")) if k_ in ("right", "left") else f.fill(CLEAR)
    c.group("bal", "body", (2.5, -12, 2.4), parent="str", wiggle=[0, 0, 8, 0.1, 1], breathe=[0.03, 0.12], scale=[1, 1, 1])
    HT = ["0110110", "1111111", "1111111", "1111111", "0111110", "0011100", "0001000"]
    for j, (dz, rows) in enumerate(((0, HT), )):
        b = c.cube("body", (-1, -18.5, 1.4), (7, 7, 2), group="bal", mat="pixel")
        for k_, f in b.f.items():
            if k_ in ("front", "back"):
                f.fill(CLEAR)
                for yy, row in enumerate(HT):
                    for xx, ch in enumerate(row):
                        if ch == "1":
                            for a in range(2):
                                for bb in range(2): dot(f, xx * 2 + a, yy * 2 + bb, PK)
                pat(f, 3, 2, ["11", "1"], [PKL]); dot(f, 2, 3, WH)
            else: f.fill(CLEAR)
    kn = c.cube("body", (2, -12, 2.2), (1, 1, 1), group="bal", mat="pixel"); pbox(kn, PKD)

@cos
def knit_scarf(c):
    """줄무늬 뜨개 목도리: 목에 폭 두른 빨강 · 하양 줄무늬 목도리 · 앞으로 늘어진 끝 두 가닥(술 달림, 걸으면 펄럭)"""
    R, RL, RD = C("f05a6a"), C("ff8a96"), C("c83a4a")
    def stripe(f):
        for y in range(dh(f)):
            for x in range(dw(f)): dot(f, x, y, WH if (x // 3) % 2 else (RD if x % 3 == 2 else R))
    n = c.cube("body", (-4, -0.5, -2.5), (8, 2, 5), inflate=0.3, mat="pixel")
    for k_, f in n.f.items():
        if k_ in ("top", "bottom"):
            pfill(f, R)
            for y in range(2, 8):
                for x in range(2, 14): dot(f, x, y, CLEAR)
        else: stripe(f)
    for i, (x, rot) in enumerate(((-2.5, 8), (-0.8, -6))):
        g = c.group(f"end{i}", "body", (x + 1, 1.5, -2.8), rot=(0, 0, rot), spring={"walk": 14 + i * 4, "fwd": -60, "side": 30, "max": 28, "k": 0.26, "d": 0.12}, wiggle=[3, 0, 4, 0.14, i])
        e = c.cube("body", (x, 1.5, -3.3), (2, 5 - i, 1), group=g, mat="pixel")
        for k_, f in e.f.items():
            for y in range(dh(f)):
                for xx in range(dw(f)): dot(f, xx, y, WH if (y // 2) % 2 else R)
            if k_ in ("front", "back", "right", "left"):
                for xx in range(0, dw(f), 2): dot(f, xx, dh(f) - 1, CLEAR)

@cos
def carrot_pouch(c):
    """당근 크로스백: 어깨에 멘 초록 끈 · 옆구리에 달랑이는 통통 당근 가방(웃는 얼굴 · 잎사귀 살랑)"""
    OR, ORL, ORD = C("ff9a3a"), C("ffb868"), C("e07a24")
    G, GL = C("6cc866"), C("92dc84")
    st = c.cube("body", (-6, 2, -2.5), (12, 1, 5), pivot=(0, 2.5, 0), rot=(0, 0, 38), mat="pixel")
    pbox(st, G, GL, None)
    for k_ in ("top", "bottom"):
        for y in range(2, 8):
            for x in range(24): dot(st[k_], x, y, CLEAR)
    c.group("bag", "body", (3.6, 6.8, -2.4), hang=1, spring={"walk": 14, "fwd": 60, "sway": 18, "max": 28, "k": 0.26, "d": 0.12})
    for frm, size in (((2, 7, -4.2), (3, 2, 2)), ((2.5, 9, -4.0), (2, 1, 1.6)), ((3, 10, -3.8), (1, 1, 1.2))):
        b = c.cube("body", frm, size, group="bag", mat="pixel"); pbox(b, OR, ORL, ORD)
        for f in b.sides(): [dot(f, x, 1, ORD) for x in range(0, dw(f), 3)]
    peyes(c.faces[-3][0]["front"], 3, 0, gap=2, mouth="tiny", blush=False)
    lg = c.group("leaf", "body", (3.5, 7, -3.2), parent="bag", wiggle=[0, 0, 12, 0.2], spring={"walk": 18, "fwd": 60, "max": 24})
    for dx in (-0.5, 0.5):
        l = c.cube("body", (3 + dx, 5, -3.5), (1, 2, 1), group=lg, mat="pixel"); pbox(l, G, GL, None)

@cos
def snail_shell(c):
    """달팽이 집 배낭: 등에 업은 동글 달팽이 껍데기(빙글 소용돌이 무늬) · 위로 쏙 나온 말랑 더듬이 둘 (통통)"""
    SH, SHL, SHD = C("f2b87a"), C("ffd29e"), C("c88a50")
    c.group("pack", "body", (0, 4.0, 2.3), spring={"walk": 4, "fwd": 24, "up": -40, "max": 10, "k": 0.3, "d": 0.14})
    a = c.cube("body", (-3, 1, 2), (6, 8, 2.9), group="pack", mat="pixel")
    b = c.cube("body", (-4, 2, 2), (8, 6, 3), group="pack", mat="pixel")
    SP = ["0000000000000000", "0000111111110000", "0011100000011100", "0110001111000110", "0100110000110010", "1101100110011011",
          "1001001001001001", "1001001101001001", "1001001001001001", "1101100110011011", "0100110000110010", "0110001111000110", "0011100000011100", "0000111111110000"]
    for bx in (a, b):
        pbox(bx, SH, SHL, SHD)
    fb = b["back"]
    for y, row in enumerate(SP[1:13]):
        for x, ch in enumerate(row):
            if ch == "1": dot(fb, x, y, SHD)
    for side in (-1, 1):
        g = c.group(f"ant{side}", "body", (side * 1.5, 1, 3.5), parent="pack", rot=(-15, 0, side * 15), spring={"walk": 18, "fwd": 80, "max": 30, "k": 0.26, "d": 0.11}, wiggle=[4, 0, side * 6, 0.16, side])
        s = c.cube("body", (side * 1.5 - 0.5, -2, 3), (1, 3, 1), group=g, mat="pixel"); pbox(s, C("b8e0a0"), C("d0f0c0"), None)
        t = c.cube("body", (side * 1.5 - 1, -3, 2.5), (2, 1, 2), group=g, mat="pixel"); pbox(t, C("b8e0a0"), C("d0f0c0"))
        dot(t["back"], 1, 0, INK); dot(t["front"], 1, 0, INK)
    pstraps(c, SHD, SH)

@cos
def jellyfish_backpack(c):
    """해파리 배낭: 등에 업은 말랑 비치는 분홍 해파리(동글 갓 · 자는 얼굴) · 아래로 하늘하늘 흔들리는 다리 넷 (은은히 빛남)"""
    c.translucent = True
    JP, JPL, JPD = C("ffb4d4", 215), C("ffd8ea", 225), C("f088b4", 225)
    c.group("pack", "body", (0, 3.0, 2.3), spring={"walk": 4, "fwd": 24, "up": -40, "max": 10, "k": 0.3, "d": 0.14}, breathe=[0.05, 0.1], scale=[1, -0.6, 1])
    a = c.cube("body", (-3, 1, 2.1), (6, 5, 3), group="pack", mat="pixel"); pbox(a, JP, JPL, JPD)
    b = c.cube("body", (-4, 2, 2), (8, 4, 3.4), group="pack", mat="pixel"); pbox(b, JP, JPL, JPD)
    peyes(b["back"], 8, 2, gap=6, closed=True, mouth="tiny")
    scatter(a["top"], ["1"], [WH], step=4)
    for i, x in enumerate((-3, -1, 1, 3)):
        prev = "pack"
        for j in range(2):
            g = c.group(f"leg{i}{j}", "body", (x, 6 + j * 2.5, 3.6), parent=prev, wiggle=[8 + j * 6, 0, 6, 0.12, i * 0.8 + j * 0.5], spring={"walk": 10 + j * 8, "fwd": 60, "max": 25})
            l = c.cube("body", (x - 0.5, 6 + j * 2.5, 3.2), (1, 2.5, 0.8), group=g, mat="pixel"); pbox(l, JPL, None, JPD)
            prev = g
    gl = c.cube("body", (-4, 2, 5.45), (8, 4, 0), group="pack", glow={"base": 0.15, "pulse": [0.15, 0.08]}, mat="pixel")
    for f in gl.f.values(): f.fill(CLEAR)
    scatter(gl["back"], ["1"], [C("ffd0e4")], step=5)
    pstraps(c, C("f088b4"), C("ffb4d4"))

# ═════════════════════════════════════════════ 12/8 · 53 — 의상 10
def ptail(c, cols, segs, name="tail", y=4.5, z=2.2, tip=None, spikes=None, rx=(20, 12)):
    """꼬리 사슬 (우주복): segs = [(가로, 세로, 길이), …] 마디마다 뒤로 내려가며 살랑. tip = 끝 마디 색"""
    col, hi, lo = cols
    prev, zz, yy = None, z, y
    for i, (w, h, l) in enumerate(segs):
        g = c.group(f"{name}{i}", "waist", (0, yy, zz), parent=prev, rot=((rx[0] if i == 0 else rx[1]), 0, 0),
                    wiggle=[3, 0, 10 + i * 4, 0.16, i * 0.6], spring={"walk": 14 + i * 6, "sway": 20, "fwd": 50, "max": 25 + i * 6, "k": 0.28, "d": 0.12})
        t = c.cube("waist", (-w / 2, yy - h / 2, zz), (w, h, l), group=g, mat="pixel")
        pbox(t, tip if (tip is not None and i == len(segs) - 1) else col, hi, lo)
        if spikes:
            sp = c.cube("waist", (-0.5, yy - h / 2 - 1, zz + l / 2 - 0.5), (1, 1, 1), group=g, mat="pixel"); pbox(sp, spikes, None, None)
        prev, zz = g, zz + l
    return prev
def skirt(c, col, lo, hem, paint=None, y0=0):
    panels = (("front", (-5, y0, -3.3), (10, 5, 1), (0, y0, -2.8), {"fwd": -70, "walk": 14, "max": 25}),
              ("back", (-5, y0, 2.3), (10, 5, 1), (0, y0, 2.8), {"fwd": 100, "walk": -14, "max": 30}),
              ("right", (-5.5, y0, -2.3), (1, 5, 4.6), (-5, y0, 0), {"sway": 16, "side": 50, "max": 20}),
              ("left", (4.5, y0, -2.3), (1, 5, 4.6), (5, y0, 0), {"sway": -16, "side": 50, "max": 20}))
    for name, frm, size, pv, sp in panels:
        g = c.group("sk_" + name, "waist", pv, spring=dict(sp, k=0.3, d=0.14), wiggle=[1, 0, 1, 0.15])
        p = c.cube("waist", frm, size, group=g, mat="pixel")
        for kk, ff in p.f.items():
            if kk in ("top", "bottom"): ff.fill(CLEAR if kk == "top" else lo); continue
            pfill(ff, col)
            if paint: paint(ff)
            W, H = dw(ff), dh(ff)
            for x in range(W): dot(ff, x, H - 2, hem); dot(ff, x, H - 1, hem if x % 3 else CLEAR); dot(ff, x, 0, lo)
def collar(c, col, lo=None, h=1):
    k = c.cube("body", (-4, 0, -2.5), (8, h, 5), mat="pixel")
    pbox(k, col, None, lo)
    for k_ in ("top", "bottom"):
        for y in range(2, 8):
            for x in range(2, 14): dot(k[k_], x, y, CLEAR)
    return k
def suit(T, parts, col, hi=None):
    for n in parts: ofill(T, n, col, hi)

@cos
def bunny_pajamas(c):
    """토끼 잠옷: 분홍 잠옷에 하얀 하트 콕콕 · 당근 단추 · 하얀 프릴 깃(3D) · 소매 · 바지 끝 흰 단 · 엉덩이에 몽실 하얀 꼬리 (실룩)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    PK, PKD = C("ffc4d6"), C("f2a0bc")
    for n in ("body", "rarm", "larm", "rleg", "lleg"):
        p = ofill(T, n, PK)
        for k, f in p.f.items():
            if k not in ("top", "bottom"): scatter(f, ["101", "111", "010"], [WH], step=7)
    f = part(T, "body")["front"]
    for y in (5, 11, 17): pat(f, 7, y, ["11", "11", "0"], [C("ff9a3a")]); dot(f, 7, y - 1, C("6cc866")); dot(f, 8, y - 1, C("6cc866"))
    for n in ("rarm", "larm", "rleg", "lleg"): orows(T, n, 21, 24, WH)
    c.outfit = T
    k = collar(c, WH, C("ece6f0"))
    for f in k.sides(): [dot(f, x, 1, CLEAR) for x in range(0, dw(f), 3)]
    c.group("tail", "waist", (0, 4.5, 2.4), spring={"walk": 22, "sway": 26, "fwd": 60, "max": 30, "k": 0.3, "d": 0.12}, twitch=[0, 20, 14, 2.6, 6], breathe=[0.06, 0.2])
    t = c.cube("waist", (-1, 3.5, 2.2), (2, 2, 2), group="tail", mat="pixel"); pbox(t, WH, None, C("ece6f0"))
    for f in t.f.values(): dot(f, 0, 0, C("f4f0f8")); dot(f, 3, 3, C("e6e0ec"))

@cos
def cat_onesie(c):
    """고양이 우주복: 회색 고양이 잠옷(하얀 배 · 하얀 손발) · 엉덩이에 길게 살랑이는 꼬리 세 마디 (끝은 하양)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    GR, GRL, GRD = C("a8acbc"), C("c0c4d2"), C("868a9c")
    suit(T, ("body", "rarm", "larm", "rleg", "lleg"), GR, GRL)
    f = part(T, "body")["front"]
    for y in range(4, 23):
        for x in range(16):
            if ((x - 7.5) / 5.4) ** 2 + ((y - 14) / 9.5) ** 2 < 1: dot(f, x, y, WH)
    for n in ("body", "rarm", "larm"):
        for ff in part(T, n).sides():
            if n == "body" and ff is f: continue
            for x in range(1, dw(ff), 5):
                for y in (2, 3, 8, 9): dot(ff, x, y, GRD)
    for n in ("rarm", "larm", "rleg", "lleg"): orows(T, n, 20, 24, WH)
    c.outfit = T
    ptail(c, (GR, GRL, GRD), [(1.5, 1.5, 3), (1.5, 1.5, 3), (1.5, 1.5, 3)], tip=WH, rx=(-30, 28))

@cos
def dino_onesie(c):
    """공룡 우주복: 초록 공룡 잠옷(연두 줄무늬 배) · 등에 노란 뿔 가시 셋 · 엉덩이에 굵은 꼬리 (가시 달림 · 살랑)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    G, GL, GD = C("6cc866"), C("92dc84"), C("4aa050")
    YE = C("ffd84a")
    suit(T, ("body", "rarm", "larm", "rleg", "lleg"), G, GL)
    f = part(T, "body")["front"]
    for y in range(4, 23):
        for x in range(3, 13): dot(f, x, y, C("d4f0a0") if (y // 2) % 2 == 0 else C("c0e888"))
    for n in ("rleg", "lleg"): orows(T, n, 22, 24, GD)
    c.outfit = T
    for i, y in enumerate((1, 4, 7)):
        g = c.group(f"spk{i}", "body", (0, y + 1, 2.2), spring={"walk": 8, "max": 8})
        s1 = c.cube("body", (-1, y, 2), (2, 2, 1), group=g, mat="pixel"); pbox(s1, YE, C("ffe88a"), C("f0bc38"))
        s2 = c.cube("body", (-0.5, y + 0.5, 3), (1, 1, 1), group=g, mat="pixel"); pbox(s2, YE, C("ffe88a"))
    ptail(c, (G, GL, GD), [(3, 3, 3), (2, 2, 3), (1, 1, 2)], spikes=YE, rx=(-40, -6))

@cos
def denim_overalls(c):
    """멜빵바지: 노란 반팔 셔츠 위 파란 청 멜빵바지(노란 단추 · 앞 하트 주머니) · 등에 엇갈린 멜빵 · 접어 올린 바짓단"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    DN, DNL, DND = C("6a9ae0"), C("8ab4f0"), C("4a7ac0")
    Y, YL = C("ffe46a"), C("fff2a8")
    ofill(T, "body", Y, YL)
    for n in ("rarm", "larm"): orows(T, n, 0, 7, Y); orows(T, n, 6, 7, YL)
    b = part(T, "body")
    f = b["front"]
    for y in range(8, 24):
        for x in range(dw(f)): dot(f, x, y, DN)
    for y in range(3, 9):
        for x in range(3, 13): dot(f, x, y, DN)
    for y in range(0, 3): dot(f, 4, y, DN); dot(f, 5, y, DN); dot(f, 10, y, DN); dot(f, 11, y, DN)
    pat(f, 4, 3, ["1"], [Y]); pat(f, 11, 3, ["1"], [Y])
    pat(f, 6, 5, ["1101", "1111", "0110"][:0] + ["11011", "11111", "01110", "00100"], [C("ff8ab0")])
    for x in range(dw(f)): dot(f, x, 8, DND)
    bk = b["back"]
    for y in range(8, 24):
        for x in range(dw(bk)): dot(bk, x, y, DN)
    for i in range(9): dot(bk, 3 + i, i, DN); dot(bk, 12 - i, i, DN); dot(bk, 4 + i, i, DN); dot(bk, 11 - i, i, DN)
    for k in ("right", "left"):
        ff = b[k]
        for y in range(8, 24):
            for x in range(dw(ff)): dot(ff, x, y, DN)
    for n in ("rleg", "lleg"):
        ofill(T, n, DN, None); orows(T, n, 20, 23, DNL); orows(T, n, 23, 24, DND)
        for ff in part(T, n).sides(): [dot(ff, x, 6, DND) for x in range(0, dw(ff), 2)]
    c.outfit = T

@cos
def bakery_apron(c):
    """빵집 앞치마: 크림색 셔츠(소매 접음) 위 분홍 앞치마(하얀 프릴 · 하트 주머니 · 빵 무늬) · 허리 뒤 큼직한 리본 매듭 (살랑)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    CR, CRD = C("fff4e4"), C("ead8bc")
    PK, PKL, PKD = C("ffb4c8"), C("ffd4e0"), C("f08aa8")
    ofill(T, "body", CR)
    for n in ("rarm", "larm"): orows(T, n, 0, 10, CR); orows(T, n, 8, 10, CRD)
    f = part(T, "body")["front"]
    for y in range(6, 24):
        for x in range(2, 14): dot(f, x, y, PK)
    for x in range(2, 14): dot(f, x, 6, PKL); dot(f, x, 23, WH if x % 2 else PKL)
    for y in range(6, 24): dot(f, 2, y, WH if y % 2 else PKL); dot(f, 13, y, WH if y % 2 else PKL)
    for y in range(0, 6): dot(f, 4, y, PK); dot(f, 11, y, PK)
    pat(f, 5, 14, ["011110", "111111", "111111", "011110"], [PKD]); pat(f, 7, 15, ["11", "11"], [C("ffe0ea")])
    pat(f, 5, 9, ["0110", "1111"], [C("e8a860")]); pat(f, 10, 9, ["0110", "1111"], [C("e8a860")])
    for n in ("rleg", "lleg"): ofill(T, n, C("8a6a58"), C("a08068")); orows(T, n, 22, 24, C("5a4038"))
    c.outfit = T
    c.group("bow", "waist", (0, 1, 2.3), wiggle=[0, 0, 6, 0.16], spring={"walk": 10, "fwd": 50, "max": 20, "k": 0.3, "d": 0.12})
    for side in (-1, 1):
        l = c.cube("waist", (side * 1 - (0 if side > 0 else 2), 0, 2.1), (2, 2, 1), group="bow", mat="pixel"); pbox(l, PK, PKL, PKD)
        tl = c.cube("waist", (side * 0.8 - 0.5, 2, 2.2), (1, 2.5, 0.5), group="bow", mat="pixel"); pbox(tl, PK, None, PKD)
    k = c.cube("waist", (-0.5, 0.5, 2.0), (1, 1, 1.2), group="bow", mat="pixel"); pbox(k, PKD)

@cos
def puppy_hoodie(c):
    """강아지 후드티: 크림색 후드티(갈색 발자국 무늬 · 앞 주머니) · 청바지 · 등에 늘어진 강아지 얼굴 후드(축 처진 갈색 귀가 달랑)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    CR, CRL, CRD = C("fff0dc"), C("fffaf0"), C("ead6b8")
    BR, BRL, BRD = C("b07a4c"), C("c89464"), C("8a5a36")
    PAW = ["0101", "0000", "0110", "0110"]
    for n in ("body", "rarm", "larm"):
        p = ofill(T, n, CR, CRL)
        for k, f in p.f.items():
            if k not in ("top", "bottom"): scatter(f, PAW, [C("c89a70")], step=8)
    f = part(T, "body")["front"]
    for y in range(14, 21):
        for x in range(3, 13): dot(f, x, y, CRD if y in (14, 20) or x in (3, 12) else CR)
    for n in ("body", "rarm", "larm"): orows(T, n, 22, 24, CRD)
    for n in ("rleg", "lleg"): ofill(T, n, C("7aa0d8"), C("94b8e8")); orows(T, n, 22, 24, C("5a80b8"))
    c.outfit = T
    c.group("hood", "body", (0, 0.2, 2.2), spring={"fwd": 70, "walk": 10, "up": -80, "max": 30, "k": 0.28, "d": 0.13})
    h = c.cube("body", (-3.5, 0.2, 2.1), (7, 5, 2), group="hood", mat="pixel"); pbox(h, CR, CRL, CRD)
    hb = h["back"]
    pat(hb, 5, 6, ["0110", "1111"], [C("fff8ec")]); pat(hb, 6, 6, ["11"], [C("3a2620")])
    peyes(hb, 7, 3, gap=6, mouth=None)
    for side in (-1, 1):
        g = c.group(f"ear{side}", "body", (side * 3.5, 0.6, 3.1), parent="hood", hang=0.6, rot=(0, 0, side * -12), spring={"walk": 16, "fwd": 60, "side": 40, "max": 30, "k": 0.26, "d": 0.12}, wiggle=[3, 0, side * 6, 0.16, side])
        e = c.cube("body", (side * 3.5 - (0 if side > 0 else 1.5), 0.6, 2.6), (1.5, 3, 1), group=g, mat="pixel"); pbox(e, BR, BRL, BRD)

@cos
def lemon_dress(c):
    """레몬 원피스: 노란 원피스에 동글 레몬 조각 무늬 · 초록 잎 깃(3D, 살랑) · 걸음마다 퍼지는 치마(하얀 단) · 하얀 양말 · 초록 구두"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    Y, YL, YD = C("ffe46a"), C("fff2a8"), C("f0c040")
    G, GL, GD = C("6cc866"), C("92dc84"), C("4aa050")
    LEM = ["0110", "1221", "1221", "0110"]
    b = ofill(T, "body", Y, YL)
    for k, f in b.f.items():
        if k not in ("top", "bottom"): scatter(f, LEM, [WH, C("ffd02a")], step=7)
    for n in ("rarm", "larm"): orows(T, n, 0, 5, Y); orows(T, n, 5, 7, WH)
    for n in ("rleg", "lleg"): orows(T, n, 10, 22, WH); orows(T, n, 22, 24, GD)
    c.outfit = T
    for i in range(5):
        g = c.group(f"leaf{i}", "body", (-3.5 + i * 1.75, -0.2, -2.4), wiggle=[6, 0, 0, 0.14, i], spring={"walk": 6, "max": 10})
        lf = c.cube("body", (-4.5 + i * 1.75, 0.05, -3.0), (2, 1, 2), group=g, mat="pixel")
        pbox(lf, G, GL, GD, top=G)
        dot(lf["top"], 0, 3, CLEAR); dot(lf["top"], 3, 3, CLEAR)
    skirt(c, Y, YD, WH, paint=lambda ff: scatter(ff, LEM, [WH, C("ffd02a")], step=6))

@cos
def heart_sweater(c):
    """하트 니트: 포근한 크림 니트 스웨터(빨간 하트 줄 무늬 · 골진 소매 · 밑단) · 목을 감싼 터틀넥 · 청바지"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    CR, CRL, CRD = C("fff2e2"), C("fffaf2"), C("ecdcc4")
    RD = C("f05a6a")
    HT = ["1010", "1110", "0100"]
    for n in ("body", "rarm", "larm"):
        p = ofill(T, n, CR, CRL)
        for k, f in p.f.items():
            if k in ("top", "bottom"): continue
            for x in range(dw(f)):
                for y in range(dh(f)):
                    if (x + y) % 2 == 0 and y not in range(8, 13): dot(f, x, y, CRL)
            for x0 in range(0, dw(f) - 2, 4): pat(f, x0, 9, ["101", "111", "010"], [RD])
            for x in range(dw(f)):
                for y in (21, 22, 23): dot(f, x, y, CRD if x % 2 else CR)
    for n in ("rleg", "lleg"): ofill(T, n, C("7aa0d8"), C("94b8e8")); orows(T, n, 22, 24, C("5a80b8"))
    c.outfit = T
    k = collar(c, CR, CRD, h=1)
    for f in k.sides(): [dot(f, x, y, CRD) for x in range(1, dw(f), 2) for y in range(2)]

@cos
def fox_onesie(c):
    """여우 우주복: 주황 여우 잠옷(크림색 가슴 · 배) · 까만 장갑 · 양말 · 엉덩이에 북슬북슬 큰 꼬리 (끝은 하양 · 살랑)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    OR, ORL, ORD = C("ff9a4a"), C("ffb46e"), C("e07a2a")
    CR = C("fff4e4")
    DK = C("4a3a38")
    suit(T, ("body", "rarm", "larm", "rleg", "lleg"), OR, ORL)
    f = part(T, "body")["front"]
    for y in range(0, 22):
        w = 2 + min(4, y // 2) if y < 10 else 6 - max(0, (y - 16))
        for x in range(8 - w, 8 + w): dot(f, x, y, CR)
    for n in ("rarm", "larm"): orows(T, n, 18, 24, DK)
    for n in ("rleg", "lleg"): orows(T, n, 16, 24, DK)
    c.outfit = T
    ptail(c, (OR, ORL, ORD), [(3, 3, 3), (4, 4, 3), (3, 3, 3)], tip=CR, rx=(-40, 10))

@cos
def mintchoco_pajamas(c):
    """민트초코 잠옷: 민트 잠옷에 콕콕 박힌 초코칩 · 초코 단추 · 초코색 깃(3D) · 소매 · 바지 끝 초코 단"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    MT, MTL = C("a8ecd2"), C("c8f6e4")
    CH, CHL = C("7a4e3a"), C("9a6a50")
    for n in ("body", "rarm", "larm", "rleg", "lleg"):
        p = ofill(T, n, MT, MTL)
        for k, f in p.f.items():
            if k not in ("top", "bottom"):
                scatter(f, ["11", "10"], [CH], step=5)
    f = part(T, "body")["front"]
    for y in (5, 11, 17): pat(f, 7, y, ["11", "11"], [CHL])
    for n in ("rarm", "larm", "rleg", "lleg"): orows(T, n, 21, 24, CH)
    c.outfit = T
    collar(c, CH, C("5e3a2a"))

@cos
def bunny_girl(c):
    """바니걸 (여성용 · 사용자 참고 그림 기준): 어깨가 드러나는 까만 바니 수트(가슴 위 하트 곡선 · 반짝 가장자리) · 까만 초커에 작은 나비 넥타이 · 팔 아래쪽 하얀 커프스(금 단추) · 망사 스타킹 · 까만 하이힐 · 뒤로 눕듯 기운 토끼 귀 머리띠(걸으면 폴짝) · 몽실 하얀 꼬리 (실룩)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    BK, BKL, BKD = C("26242e"), C("3e3a4a"), C("18161e")
    GD = C("d8b04a")
    b = part(T, "body")
    TOP = {"front": [5, 4, 3, 3, 4, 5, 5, 4, 3, 3, 4, 5, 5, 4, 3, 3], "back": [4] * 16, "right": [4] * 8, "left": [4] * 8}   # 가슴 위 하트 곡선 (점 줄)
    for k, f in b.f.items():
        if k in ("top", "bottom"): f.fill(BK if k == "bottom" else CLEAR); continue
        f.fill(CLEAR)
        tops = TOP[k]
        for x in range(dw(f)):
            for y in range(tops[x % len(tops)] if k != "front" else tops[x], dh(f)):
                dot(f, x, y, BK)
            t0 = tops[x % len(tops)] if k != "front" else tops[x]
            dot(f, x, t0, BKL)
        if k in ("front", "back"):
            for y in range(6, dh(f)): dot(f, 0, y, BKL); dot(f, dw(f) - 1, y, BKL)
    f = b["front"]
    for y in range(20, 24):                                                                # 다리 쪽으로 높게 파인 선
        for x in list(range(0, 2 + (y - 20))) + list(range(dw(f) - 2 - (y - 20), dw(f))): dot(f, x, y, CLEAR)
    for n in ("rarm", "larm"):
        p = part(T, n)
        for k_, ff in p.f.items():
            ff.fill(CLEAR)
            if k_ in ("top", "bottom"): continue
            for x in range(dw(ff)):
                for y in (15, 16, 17): dot(ff, x, y, WH)
                dot(ff, x, 18, C("dcd8e4"))
            if k_ in ("right", "left"): dot(ff, 4, 16, GD)
    for n in ("rleg", "lleg"):
        p = part(T, n)
        for k_, ff in p.f.items():
            ff.fill(CLEAR)
            if k_ == "bottom": ff.fill(BK); continue
            if k_ == "top": continue
            for y in range(dh(ff)):
                for x in range(dw(ff)):
                    dot(ff, x, y, C("2e2a36") if ((x // 2) + (y // 2)) % 2 == 0 else C("e4ccbe"))   # 망사 스타킹 (사이는 살구빛 — 바지 입은 스킨이어도 같게 보임)
            for x in range(dw(ff)):
                for y in (21, 22, 23): dot(ff, x, y, BK)
                dot(ff, x, 21, BKL)
    c.outfit = T
    k = c.cube("body", (-2.5, -0.3, -2.4), (5, 1, 4.8), mat="pixel")                     # 까만 초커
    pbox(k, BK, BKL, BKD)
    for k_ in ("top", "bottom"):
        for y in range(1, 9):
            for x in range(1, 9): dot(k[k_], x, y, CLEAR)
    c.group("tie", "body", (0, 0.2, -2.6), wiggle=[0, 0, 5, 0.18], spring={"walk": 8, "max": 10})
    for side in (-1, 1):
        l = c.cube("body", (side * 0.4 - (0 if side > 0 else 1), -0.2, -2.8), (1, 1, 0.4), group="tie", mat="pixel"); pbox(l, BK, BKL, BKD)
    kn = c.cube("body", (-0.4, 0.0, -2.9), (0.8, 0.6, 0.5), group="tie", mat="pixel"); pbox(kn, BKL)
    hb = c.cube("head", (-4, -8.6, -1), (8, 1, 2), mat="pixel"); pbox(hb, BK, BKL, BKD)
    for x in (-4.6, 3.6):
        sb = c.cube("head", (x, -8, -1), (1, 3, 2), mat="pixel"); pbox(sb, BK, BKL, BKD)
    PKL = C("ffc0d4")
    for side in (-1, 1):
        x0 = side * 2 - 1
        g = c.group(f"ear{side}", "head", (side * 2, -8.6, 0), rot=(-55, 0, side * 12),
                    spring={"walk": 14, "fwd": 60, "up": -50, "side": 24, "max": 24, "k": 0.28, "d": 0.12}, wiggle=[3, 0, side * 3, 0.14, side])
        e1 = c.cube("head", (x0, -12.6, -0.5), (2, 4, 1), group=g, mat="pixel"); pbox(e1, WH, None, None)
        for k_ in ("front", "back"):
            for y in range(1, 8): dot(e1[k_], 1, y, PKL); dot(e1[k_], 2, y, PKL)
            for y in range(8): dot(e1[k_], 0, y, BK); dot(e1[k_], 3, y, BK)
        t = c.group(f"tip{side}", "head", (side * 2, -12.6, 0), parent=g, rot=(-20, 0, side * 4),
                    spring={"walk": 22, "fwd": 100, "up": -80, "side": 36, "max": 40, "k": 0.24, "d": 0.11}, wiggle=[4, 0, side * 4, 0.14, side + 1])
        e2 = c.cube("head", (x0, -15.6, -0.5), (2, 3, 1), group=t, mat="pixel"); pbox(e2, WH, None, None)
        for k_ in ("front", "back"):
            ff = e2[k_]
            for y in range(1, 6): dot(ff, 1, y, PKL); dot(ff, 2, y, PKL)
            for y in range(6): dot(ff, 0, y, BK); dot(ff, 3, y, BK)
            dot(ff, 0, 0, CLEAR); dot(ff, 3, 0, CLEAR); dot(ff, 1, 0, BK); dot(ff, 2, 0, BK)
        for k_ in ("right", "left", "top"): pfill(e1[k_], BK); pfill(e2[k_], BK)
    c.group("tail", "waist", (0, 4.5, 2.4), spring={"walk": 22, "sway": 26, "fwd": 60, "max": 30, "k": 0.3, "d": 0.12}, twitch=[0, 20, 14, 2.6, 6], breathe=[0.06, 0.2])
    tl = c.cube("waist", (-1, 3.5, 2.6), (2, 2, 2), group="tail", mat="pixel"); pbox(tl, WH, None, C("ece6f0"))
    for ff in tl.f.values(): dot(ff, 0, 0, C("f4f0f8")); dot(ff, 3, 3, C("e6e0ec"))
    psparkle(c, "body", 1.2, 1.0, -2.6, period=3.6)

# ═════════════════════════════════════════════ 12/8 · 55 의상 7종 (교복 · 제복 · 유카타 · 기모노 · 치파오 · 유치원복 · 경찰복)
def plaid(f, a, b, line, step=4):
    """체크 무늬: 바탕 a · 굵은 줄 b (한 점) · 겹치는 곳 line"""
    for y in range(dh(f)):
        for x in range(dw(f)):
            cx, cy = x % step == 1, y % step == 1
            dot(f, x, y, line if (cx and cy) else (b if (cx or cy) else a))
def wide_sleeves(c, col, hi, lo, paint=None, h=5, name="slv"):
    """늘어진 넓은 소매 (유카타 · 기모노): 팔 아래로 흔들흔들"""
    for side, bone, x0 in ((-1, "right_forearm", -3.5), (1, "left_forearm", -1.5)):
        g = c.group(f"{name}{side}", bone, (x0 + 2.5, 0, 0), hang=0.5, spring={"walk": 14, "fwd": 50, "sway": 16, "max": 22, "k": 0.26, "d": 0.12}, wiggle=[2, 0, side * 2, 0.14, side])
        s = c.cube(bone, (x0, -0.5, -2.5), (5, h, 5), group=g, mat="pixel")
        pbox(s, col, hi, lo, clear=("bottom",))
        if paint:
            for k_, f in s.f.items():
                if k_ != "bottom": paint(f)
        for f in s.sides(): [dot(f, x, dh(f) - 1, lo) for x in range(dw(f))]
def peaked_cap(c, top, band, visor, badge, top_hi=None):
    """챙 모자 (제복 · 경찰): 납작한 윗판 · 띠 · 앞 챙 · 가운데 배지"""
    cr = c.cube("head", (-4, -9, -4), (8, 2, 8), inflate=0.55, mat="pixel")
    pbox(cr, band, None, None, top=top, clear=("bottom",))
    for k, f in cr.f.items():
        if k in ("top", "bottom"): continue
        for x in range(dw(f)): dot(f, x, 0, top); dot(f, x, 1, top_hi or top)
    tp = c.cube("head", (-4.5, -10, -4.5), (9, 1, 9), mat="pixel"); pbox(tp, top, top_hi, None, top=top)
    vs = c.cube("head", (-3.5, -7.2, -6.6), (7, 0.6, 2.4), mat="pixel"); pbox(vs, visor, None, None, top=visor)
    dot(vs["top"], 1, 1, C("6a6a7a"))
    bd = c.cube("head", (-1, -9.2, -4.62), (2, 2, 0), mat="pixel")
    for f in bd.f.values(): f.fill(CLEAR)
    pat(bd["front"], 0, 0, ["0110", "1111", "1111", "0110"], [badge]); dot(bd["front"], 1, 1, C("fff4c0"))
    gl = c.cube("head", (-1, -9.2, -4.66), (2, 2, 0), glow={"base": 0, "flash": [4.0, 0.4, 0, 0.7]}, mat="pixel")
    for f in gl.f.values(): f.fill(CLEAR)
    pat(gl["front"], 1, 1, ["1"], [WH])

@cos
def school_uniform(c):
    """교복: 남색 재킷(하얀 셔츠 깃 · 빨간 리본 · 금 단추 · 가슴 주머니) · 빨강 · 남색 체크 치마(걸음마다 퍼짐) · 하얀 무릎 양말 · 갈색 구두"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    NV, NVL, NVD = C("343c64"), C("48527e"), C("262c4c")
    RD, RDD = C("e04a5a"), C("b03040")
    ofill(T, "body", NV, NVL)
    for n in ("rarm", "larm"): ofill(T, n, NV, NVL); orows(T, n, 21, 24, NVD)
    f = part(T, "body")["front"]
    for y in range(0, 10):
        w = max(0, 5 - y // 2)
        for x in range(8 - w, 8 + w): dot(f, x, y, WH)
    for x in (5, 10): dot(f, x, 0, WH); dot(f, x, 1, WH)
    pat(f, 5, 3, ["110011", "111111", "011110", "001100"][:2] + ["001100"], [RD]); pat(f, 7, 5, ["11", "11"], [RDD])
    for y in (11, 15, 19): dot(f, 6, y, C("e8c050")); dot(f, 9, y, C("e8c050"))
    for x in range(1, 5): dot(f, x, 8, NVD)
    for y in range(dh(f)): dot(f, 7, y, NVD) if y >= 10 else None
    for n in ("rleg", "lleg"): orows(T, n, 8, 20, WH); orows(T, n, 20, 24, C("6a4630")); orows(T, n, 20, 21, C("8a6048"))
    c.outfit = T
    skirt(c, NV, NVD, C("f2d8dc"), paint=lambda ff: plaid(ff, NV, RD, C("f2a8b4"), 4), y0=3)

@cos
def dress_uniform(c):
    """제복: 남색 정복(금 단추 두 줄 · 금빛 견장 술 · 가슴 금줄 장식) · 하얀 장갑 · 하얀 허리띠 · 금줄 바지 · 까만 구두 · 하얀 챙 모자(금 배지 반짝)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    NV, NVL, NVD = C("2c3456"), C("404a74"), C("20263e")
    GD, GDL = C("e8c050"), C("fff0a0")
    ofill(T, "body", NV, NVL)
    f = part(T, "body")["front"]
    for y in range(4, 22, 4): dot(f, 4, y, GD); dot(f, 11, y, GD)
    for i in range(6): dot(f, 2 + i, 3 + i // 2, GD)
    for x in range(dw(f)): dot(f, x, 0, NVD)
    for x in range(dw(f)):
        for y in (14, 15): dot(f, x, y, WH)
    pat(f, 7, 14, ["11", "11"], [GD])
    for k in ("back", "right", "left"):
        ff = part(T, "body")[k]
        for x in range(dw(ff)):
            for y in (14, 15): dot(ff, x, y, WH)
    for n in ("rarm", "larm"):
        ofill(T, n, NV, NVL); orows(T, n, 17, 18, GD); orows(T, n, 18, 24, WH)
    for n in ("rleg", "lleg"):
        ofill(T, n, NV, NVL); orows(T, n, 21, 24, C("1e1c24"))
        for k_ in ("right", "left"):
            ff = part(T, n)[k_]
            for y in range(0, 21): dot(ff, 3, y, GD); dot(ff, 4, y, GD)
    c.outfit = T
    for side, bone, x0 in ((-1, "right_arm", -3.5), (1, "left_arm", -0.5)):
        ep = c.cube(bone, (x0, -2.6, -2.3), (4, 1, 4.6), mat="pixel"); pbox(ep, GD, GDL, C("c89a30"))
        g = c.group(f"fr{side}", bone, (x0 + 2, -1.6, 0), hang=1, wiggle=[3, 0, side * 3, 0.2, side], spring={"walk": 10, "sway": 10, "max": 14})
        fr = c.cube(bone, (x0 + (0 if side < 0 else 3.5), -1.6, -2.3), (0.5, 1.2, 4.6), group=g, mat="pixel")
        pbox(fr, GD, None, C("c89a30"))
    peaked_cap(c, WH, NV, C("1e1c24"), GD, top_hi=C("f0f2f8"))

@cos
def yukata(c):
    """유카타: 하늘빛 무명 유카타(작은 금붕어 · 물방울 무늬 · 앞섶 겹침) · 분홍 오비 허리띠(등에 큼직한 나비 매듭, 살랑) · 넓게 늘어진 소매 · 나막신"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    SK, SKL, SKD = C("cfe8fa"), C("e6f4fe"), C("a8cce8")
    PK, PKL, PKD = C("ff9ab8"), C("ffc6d6"), C("e0628c")
    FISH = ["0110", "1111", "0110", "1001"]
    def print_(ff):
        scatter(ff, FISH, [C("ff7a5a")], step=8)
        scatter(ff, ["1"], [C("7ab8ea")], step=5, off=1)
    for n in ("body", "rarm", "larm", "rleg", "lleg"):
        p = ofill(T, n, SK, SKL)
        for k, ff in p.f.items():
            if k not in ("top", "bottom"): print_(ff)
    f = part(T, "body")["front"]
    for y in range(0, 24): dot(f, min(15, 4 + y // 2), y, SKD)
    for y in range(0, 8): dot(f, 7 - y // 2, y, SKD); dot(f, 8 + y // 2, y, SKD)
    for k in ("front", "back", "right", "left"):
        ff = part(T, "body")[k]
        for x in range(dw(ff)):
            for y in range(12, 17): dot(ff, x, y, PK if y not in (12, 16) else PKD)
    for n in ("rleg", "lleg"):
        orows(T, n, 21, 22, SKD); orows(T, n, 22, 23, C("d8b07a")); orows(T, n, 23, 24, C("a87a4a"))
        part(T, n)["bottom"].fill(C("a87a4a"))
    c.outfit = T
    wide_sleeves(c, SK, SKL, SKD, paint=print_)
    c.group("obi", "body", (0, 7, 2.3), wiggle=[0, 0, 4, 0.16], spring={"walk": 8, "fwd": 40, "max": 14, "k": 0.3, "d": 0.12})
    for side in (-1, 1):
        l = c.cube("body", (side * 0.8 - (0 if side > 0 else 3), 5, 2.2), (3, 3, 1), group="obi", mat="pixel"); pbox(l, PK, PKL, PKD)
        dot(l["back"], 1, 1, PKL)
        tl = c.cube("body", (side * 0.6 - 0.5, 8, 2.4), (1, 3, 0.5), group="obi", mat="pixel"); pbox(tl, PK, None, PKD)
    k = c.cube("body", (-1, 5.5, 2.1), (2, 2, 1.3), group="obi", mat="pixel"); pbox(k, PKD, PK)

@cos
def kimono(c):
    """기모노: 진분홍 비단 기모노(하얀 벚꽃 · 금빛 물결 무늬 · 하얀 깃 겹침) · 금빛 오비(가운데 빨간 끈) · 길게 늘어진 소매(살랑) · 하얀 버선 · 짚신"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    KM, KML, KMD = C("e8507a"), C("ff7a9a"), C("c03860")
    GD, GDL, GDD = C("f0c860"), C("ffe496"), C("c89a30")
    SAK = ["01010", "11111", "01210", "11111", "01010"]
    def print_(ff):
        scatter(ff, SAK, [WH, C("ffd84a")], step=9)
        for x in range(dw(ff)):
            if dh(ff) > 20: dot(ff, x, dh(ff) - 3 - (1 if x % 4 < 2 else 0), GD)
    for n in ("body", "rarm", "larm", "rleg", "lleg"):
        p = ofill(T, n, KM, KML)
        for k, ff in p.f.items():
            if k not in ("top", "bottom"): print_(ff)
    f = part(T, "body")["front"]
    for y in range(0, 12):
        dot(f, 6 - y // 3, y, WH) if y < 12 else None
        dot(f, 7 - y // 3, y, WH); dot(f, 8 + y // 3, y, KMD)
    for k in ("front", "back", "right", "left"):
        ff = part(T, "body")[k]
        for x in range(dw(ff)):
            for y in range(11, 17): dot(ff, x, y, GD if y not in (11, 16) else GDD)
            dot(ff, x, 13, C("e03a4a")) if k == "front" else dot(ff, x, 13, GDL)
    for n in ("rleg", "lleg"):
        orows(T, n, 20, 22, WH); orows(T, n, 22, 24, C("d8c08a"))
        part(T, n)["bottom"].fill(C("c8a868"))
    c.outfit = T
    wide_sleeves(c, KM, KML, KMD, paint=lambda ff: scatter(ff, SAK, [WH, C("ffd84a")], step=9), h=7)
    ob = c.cube("body", (-2, 5.5, 2.1), (4, 3, 1.2), mat="pixel"); pbox(ob, GD, GDL, GDD)
    pat(ob["back"], 2, 2, ["1111", "1001", "1111"], [GDD])

@cos
def qipao(c):
    """치파오: 빨간 비단 치파오(금빛 꽃 무늬 · 비스듬한 앞섶에 매듭 단추 · 금 테두리) · 3D 차이나 깃 · 짧은 소매 · 옆이 트인 긴 치마 · 까만 단화"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    RD, RDL, RDD = C("e03a4a"), C("f2606a"), C("b02838")
    GD, GDL = C("f0c860"), C("ffe496")
    FLR = ["01010", "10101", "01110", "10101", "01010"]
    def print_(ff): scatter(ff, FLR, [GD], step=9)
    b = ofill(T, "body", RD, RDL)
    for k, ff in b.f.items():
        if k not in ("top", "bottom"): print_(ff)
    f = b["front"]
    for i in range(8): dot(f, 8 + i, 2 + i // 2, GD); dot(f, 8 + i, 3 + i // 2, GDL) if i % 2 else None
    for y in (4, 7, 10): pat(f, 12, y, ["111"], [GD])
    for x in range(dw(f)): dot(f, x, 0, GD)
    for n in ("rarm", "larm"): orows(T, n, 0, 6, RD); orows(T, n, 6, 7, GD)
    for n in ("rleg", "lleg"):
        p = part(T, n)
        for k_, ff in p.f.items():
            if k_ in ("top", "bottom"): continue
            slit = (k_ == "right" and n == "rleg") or (k_ == "left" and n == "lleg")
            for y in range(0, 19):
                for x in range(dw(ff)):
                    if slit and y > 6 and 2 <= x <= 5: continue
                    dot(ff, x, y, RD)
            if not slit: print_(ff)
            for x in range(dw(ff)): dot(ff, x, 18, GD)
            if slit:
                for y in range(7, 19): dot(ff, 1, y, GD); dot(ff, 6, y, GD)
            for x in range(dw(ff)):
                for y in (22, 23): dot(ff, x, y, C("26242e"))
        p["bottom"].fill(C("26242e"))
    c.outfit = T
    k = c.cube("body", (-2.5, -0.8, -2.4), (5, 1, 4.8), mat="pixel")                     # 차이나 깃
    pbox(k, RD, GD, None)
    for k_ in ("top", "bottom"):
        for y in range(1, 9):
            for x in range(1, 9): dot(k[k_], x, y, CLEAR)
    psparkle(c, "body", 1.5, 1.5, -2.5, period=3.8)

@cos
def kindergarten_uniform(c):
    """유치원복: 하늘색 원복(동글 하얀 깃 · 빨간 리본 · 가슴에 분홍 튤립 이름표) · 남색 반바지 · 하얀 양말 · 빨간 운동화 · 동글 노란 모자(빨간 띠 · 챙이 살랑)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    SB, SBL, SBD = C("9ccaf4"), C("bcdcfa"), C("78a8da")
    Y, YL, YD = C("ffe060"), C("fff29e"), C("f0bc38")
    ofill(T, "body", SB, SBL)
    for n in ("rarm", "larm"): orows(T, n, 0, 8, SB); orows(T, n, 7, 8, WH)
    f = part(T, "body")["front"]
    for y in range(0, 4):
        for x in range(2 + y, 14 - y): dot(f, x, y, WH)
    pat(f, 6, 3, ["11011", "11111", "01110"][:2] + ["00100"], [C("e04a5a")])
    pat(f, 10, 9, ["0101", "1111", "1111", "0110"], [C("ff9ab8")]); pat(f, 11, 13, ["1", "1"], [C("6cc866")])
    for y in range(16, 24):
        for x in range(dw(f)): dot(f, x, y, SBD if y == 16 else SB)
    for n in ("rleg", "lleg"):
        orows(T, n, 0, 6, C("3c4470")); orows(T, n, 14, 21, WH); orows(T, n, 21, 24, C("e84a5a")); orows(T, n, 23, 24, WH)
    c.outfit = T
    c.group("hat", "head", (0, -8.6, 0), spring={"walk": 4, "up": 40, "max": 6, "k": 0.34, "d": 0.14})
    cr = c.cube("head", (-4, -10, -4), (8, 2, 8), inflate=0.3, group="hat", mat="pixel"); pbox(cr, Y, YL, YD, top=Y)
    pat(cr["top"], 3, 3, ["11", "1"], [YL])
    for x in range(dw(cr["front"])): dot(cr["front"], x, 3, C("e04a5a"))                  # 빨간 모자 띠
    c.group("brim", "head", (0, -8.2, 0), parent="hat", spring={"walk": 8, "fwd": 30, "up": 50, "max": 10, "k": 0.3, "d": 0.12}, wiggle=[1.5, 0, 1.5, 0.18])
    br = c.cube("head", (-5.5, -8.4, -5.5), (11, 0.6, 11), group="brim", mat="pixel"); pbox(br, Y, YL, YD, top=Y)
    for k_ in ("top", "bottom"):
        for y in range(3, 19):
            for x in range(3, 19): dot(br[k_], x, y, CLEAR)
    for k_ in ("back", "right", "left"): [dot(cr[k_], x, 3, C("e04a5a")) for x in range(dw(cr[k_]))]

@cos
def police_uniform(c):
    """경찰복: 남색 경찰 제복 셔츠(금빛 별 배지 · 어깨 하늘색 견장 · 가슴 주머니 · 넥타이) · 까만 허리띠 · 남색 바지 · 까만 구두 · 남색 챙 모자(금빛 별 배지 반짝)"""
    T = outfit_tex(); c.outfit_mat = "pixel"
    NV, NVL, NVD = C("2e3a60"), C("44527e"), C("222a48")
    GD = C("f0c860")
    ofill(T, "body", NV, NVL)
    f = part(T, "body")["front"]
    pat(f, 6, 0, ["1111", "0110"], [C("dfe6f2")])
    for y in range(2, 13): dot(f, 7, y, NVD); dot(f, 8, y, NVD)
    for x0 in (1, 10): pat(f, x0, 5, ["11111", "10001", "11111"], [NVD])
    pat(f, 11, 1, ["010", "111", "010"][:0] + ["00100", "01110", "11111", "01110", "01010"], [GD])
    for k in ("front", "back", "right", "left"):
        ff = part(T, "body")[k]
        for x in range(dw(ff)):
            for y in (17, 18): dot(ff, x, y, C("1e1c24"))
        if k == "front": pat(ff, 7, 17, ["11", "11"], [C("c8c8d0")])
    for n in ("rarm", "larm"):
        ofill(T, n, NV, NVL)
        for ff in part(T, n).sides():
            for y in range(1, 5):
                for x in range(1, 7): dot(ff, x, y, C("8ec8f0"))
        orows(T, n, 21, 24, NVD)
    for n in ("rleg", "lleg"): ofill(T, n, NV, NVL); orows(T, n, 21, 24, C("1e1c24"))
    c.outfit = T
    for side, bone, x0 in ((-1, "right_arm", -3.5), (1, "left_arm", -0.5)):
        ep = c.cube(bone, (x0, -2.6, -2.3), (4, 0.6, 4.6), mat="pixel"); pbox(ep, NVD, NV, None)
    peaked_cap(c, NV, NVD, C("1e1c24"), GD, top_hi=NVL)

# ═════════════════════════════════════════════ 언어
KO = {'pudding_hat': '탱글 푸딩 모자', 'strawberry_hood': '딸기 후드', 'dumpling_hood': '만두 후드', 'penguin_hat': '펭귄 모자', 'frog_hat': '개구리 모자', 'chick_hat': '병아리 모자', 'icecream_hat': '아이스크림 모자', 'sleepy_nightcap': '꿈나라 고깔모자', 'sleep_mask': '꿈나라 안대', 'star_clips': '별 머리핀 세트', 'blush_stickers': '볼터치 스티커', 'round_specs': '왕 동그란 안경', 'steamer_backpack': '찜기 배낭', 'lilypad_backpack': '연잎 배낭', 'chick_wings': '병아리 날개', 'cloud_armwarmers': '구름 팔토시', 'pudding_pouch': '푸딩 미니 가방', 'moon_pillow_backpack': '달 쿠션 배낭', 'star_pajamas': '별빛 잠옷', 'penguin_onesie': '펭귄 우주복', 'chick_raincoat': '병아리 우비', 'strawberry_dress': '딸기 원피스', 'bunny_beanie': '토끼 비니', 'bear_hood': '곰돌이 후드', 'mushroom_hat': '빨간 버섯 모자', 'heart_shades': '하트 선글라스', 'kitty_whiskers': '고양이 수염 스티커', 'star_cape': '별밤 망토', 'teddy_backpack': '곰인형 배낭', 'bee_wings': '꿀벌 날개', 'bee_suit': '꿀벌 옷', 'bear_onesie': '곰돌이 우주복', 'cat_beanie': '고양이 비니', 'shiba_hood': '시바견 후드', 'panda_hat': '판다 모자', 'sheep_hood': '양 후드', 'cupcake_hat': '컵케이크 모자', 'toast_hat': '식빵 모자', 'watermelon_hat': '수박 모자', 'duck_cap': '오리 모자', 'star_headband': '별 더듬이 머리띠', 'flower_crown': '꽃 화관', 'star_shades': '별 선글라스', 'cateye_specs': '고양이 눈 안경', 'heart_eyes': '하트 눈 스티커', 'bandaid_stickers': '반창고 스티커', 'bunny_teeth': '토끼 앞니 스티커', 'cat_mask': '고양이 마스크', 'lollipop': '막대사탕', 'bubble_gum': '풍선껌', 'swim_goggles': '물안경', 'flower_pin': '꽃 머리핀', 'bunny_backpack': '토끼 배낭', 'taiyaki_bag': '붕어빵 가방', 'turtle_shell': '거북이 등껍질 배낭', 'angel_wings': '천사 날개', 'devil_wings': '꼬마 악마 날개', 'heart_balloon': '하트 풍선', 'knit_scarf': '줄무늬 뜨개 목도리', 'carrot_pouch': '당근 크로스백', 'snail_shell': '달팽이 집 배낭', 'jellyfish_backpack': '해파리 배낭', 'bunny_pajamas': '토끼 잠옷', 'cat_onesie': '고양이 우주복', 'dino_onesie': '공룡 우주복', 'denim_overalls': '멜빵바지', 'bakery_apron': '빵집 앞치마', 'puppy_hoodie': '강아지 후드티', 'lemon_dress': '레몬 원피스', 'heart_sweater': '하트 니트', 'fox_onesie': '여우 우주복', 'mintchoco_pajamas': '민트초코 잠옷', 'bunny_girl': '바니걸', 'school_uniform': '교복', 'dress_uniform': '제복', 'yukata': '유카타', 'kimono': '기모노', 'qipao': '치파오', 'kindergarten_uniform': '유치원복', 'police_uniform': '경찰복'}
EN = {'pudding_hat': 'Wobbly Pudding Hat', 'strawberry_hood': 'Strawberry Hood', 'dumpling_hood': 'Dumpling Hood', 'penguin_hat': 'Penguin Hat', 'frog_hat': 'Frog Hat', 'chick_hat': 'Chick Hat', 'icecream_hat': 'Ice Cream Hat', 'sleepy_nightcap': 'Dreamy Nightcap', 'sleep_mask': 'Dreamy Sleep Mask', 'star_clips': 'Star Hair Clips', 'blush_stickers': 'Blush Stickers', 'round_specs': 'Big Round Specs', 'steamer_backpack': 'Steamer Backpack', 'lilypad_backpack': 'Lily Pad Backpack', 'chick_wings': 'Chick Wings', 'cloud_armwarmers': 'Cloud Arm Warmers', 'pudding_pouch': 'Pudding Mini Bag', 'moon_pillow_backpack': 'Moon Pillow Backpack', 'star_pajamas': 'Starlight Pajamas', 'penguin_onesie': 'Penguin Onesie', 'chick_raincoat': 'Chick Raincoat', 'strawberry_dress': 'Strawberry Dress', 'bunny_beanie': 'Bunny Beanie', 'bear_hood': 'Teddy Hood', 'mushroom_hat': 'Red Mushroom Hat', 'heart_shades': 'Heart Shades', 'kitty_whiskers': 'Kitty Whisker Stickers', 'star_cape': 'Starry Night Cape', 'teddy_backpack': 'Teddy Backpack', 'bee_wings': 'Bee Wings', 'bee_suit': 'Bee Suit', 'bear_onesie': 'Teddy Onesie', 'cat_beanie': 'Kitty Beanie', 'shiba_hood': 'Shiba Hood', 'panda_hat': 'Panda Hat', 'sheep_hood': 'Sheep Hood', 'cupcake_hat': 'Cupcake Hat', 'toast_hat': 'Toast Hat', 'watermelon_hat': 'Watermelon Hat', 'duck_cap': 'Duck Cap', 'star_headband': 'Star Antenna Headband', 'flower_crown': 'Flower Crown', 'star_shades': 'Star Shades', 'cateye_specs': 'Cat-Eye Specs', 'heart_eyes': 'Heart Eye Stickers', 'bandaid_stickers': 'Bandage Stickers', 'bunny_teeth': 'Bunny Teeth Stickers', 'cat_mask': 'Kitty Face Mask', 'lollipop': 'Lollipop', 'bubble_gum': 'Bubble Gum', 'swim_goggles': 'Swim Goggles', 'flower_pin': 'Flower Hairpin', 'bunny_backpack': 'Bunny Backpack', 'taiyaki_bag': 'Fish Bun Bag', 'turtle_shell': 'Turtle Shell Backpack', 'angel_wings': 'Angel Wings', 'devil_wings': 'Little Devil Wings', 'heart_balloon': 'Heart Balloon', 'knit_scarf': 'Striped Knit Scarf', 'carrot_pouch': 'Carrot Crossbody Bag', 'snail_shell': 'Snail Shell Backpack', 'jellyfish_backpack': 'Jellyfish Backpack', 'bunny_pajamas': 'Bunny Pajamas', 'cat_onesie': 'Kitty Onesie', 'dino_onesie': 'Dino Onesie', 'denim_overalls': 'Denim Overalls', 'bakery_apron': 'Bakery Apron', 'puppy_hoodie': 'Puppy Hoodie', 'lemon_dress': 'Lemon Dress', 'heart_sweater': 'Heart Sweater', 'fox_onesie': 'Fox Onesie', 'mintchoco_pajamas': 'Mint Choco Pajamas', 'bunny_girl': 'Bunny Girl', 'school_uniform': 'School Uniform', 'dress_uniform': 'Dress Uniform', 'yukata': 'Yukata', 'kimono': 'Kimono', 'qipao': 'Qipao', 'kindergarten_uniform': 'Kindergarten Uniform', 'police_uniform': 'Police Uniform'}
GUI_KO = {"gui.encroach.cosmetic.title": "치장", "gui.encroach.cosmetic.hint": "거울을 끌면 돌아감", "gui.encroach.cosmetic.armor": "치장 아래 갑옷은 안 보임 (방어력 그대로)",
          "gui.encroach.cosmetic.slot.head": "머리", "gui.encroach.cosmetic.slot.face": "얼굴", "gui.encroach.cosmetic.slot.body": "몸", "gui.encroach.cosmetic.slot.outfit": "의상",
          "tooltip.encroach.cosmetic.slot": "치장 — %s 칸 (능력치 없음)", "tooltip.encroach.cosmetic.how": "오른쪽 클릭으로 바로 입기 · U 키 = 치장 창",
          "key.encroach.cosmetic": "치장 창"}
GUI_EN = {"gui.encroach.cosmetic.title": "Wardrobe", "gui.encroach.cosmetic.hint": "Drag the mirror to turn", "gui.encroach.cosmetic.armor": "Armor under cosmetics is hidden (still protects)",
          "gui.encroach.cosmetic.slot.head": "Head", "gui.encroach.cosmetic.slot.face": "Face", "gui.encroach.cosmetic.slot.body": "Body", "gui.encroach.cosmetic.slot.outfit": "Outfit",
          "tooltip.encroach.cosmetic.slot": "Cosmetic — %s slot (no stats)", "tooltip.encroach.cosmetic.how": "Right-click to wear · U = wardrobe",
          "key.encroach.cosmetic": "Wardrobe"}


# ═════════════════════════════════════════════ 조합법 · 상자
M_ = "minecraft:"
RECIPES = {'pudding_hat': ['yellow_wool', 'yellow_wool', 'brown_dye', 'sweet_berries'], 'strawberry_hood': ['red_wool', 'red_wool', 'red_wool', 'green_dye', 'yellow_dye'], 'dumpling_hood': ['white_wool', 'white_wool', 'white_wool', 'wheat'], 'penguin_hat': ['black_wool', 'black_wool', 'white_wool', 'orange_dye'], 'frog_hat': ['lime_wool', 'lime_wool', 'white_wool', 'black_dye'], 'chick_hat': ['yellow_wool', 'yellow_wool', 'feather', 'orange_dye'], 'icecream_hat': ['pink_wool', 'light_blue_wool', 'wheat', 'sweet_berries'], 'sleepy_nightcap': ['light_blue_wool', 'light_blue_wool', 'white_wool', 'glowstone_dust'], 'sleep_mask': ['purple_wool', 'string', 'black_dye'], 'star_clips': ['iron_nugget', 'yellow_dye', 'pink_dye', 'light_blue_dye'], 'blush_stickers': ['paper', 'pink_dye', 'yellow_dye'], 'round_specs': ['glass_pane', 'glass_pane', 'iron_nugget', 'pink_dye'], 'steamer_backpack': ['bamboo', 'bamboo', 'bamboo', 'white_wool', 'string'], 'lilypad_backpack': ['lily_pad', 'pink_tulip', 'string'], 'chick_wings': ['yellow_wool', 'feather', 'feather'], 'cloud_armwarmers': ['white_wool', 'white_wool', 'light_blue_dye', 'yellow_dye'], 'pudding_pouch': ['yellow_wool', 'brown_dye', 'string', 'sweet_berries'], 'moon_pillow_backpack': ['yellow_wool', 'yellow_wool', 'white_wool', 'string', 'glowstone_dust'], 'star_pajamas': ['purple_wool', 'purple_wool', 'purple_wool', 'yellow_dye', 'pink_wool'], 'penguin_onesie': ['blue_wool', 'blue_wool', 'black_wool', 'white_wool', 'orange_dye'], 'chick_raincoat': ['yellow_wool', 'yellow_wool', 'yellow_wool', 'slime_ball', 'light_blue_dye'], 'strawberry_dress': ['red_wool', 'red_wool', 'red_wool', 'green_wool', 'white_wool'], 'bunny_beanie': ['white_wool', 'white_wool', 'pink_wool', 'pink_dye'], 'bear_hood': ['brown_wool', 'brown_wool', 'brown_wool', 'white_wool'], 'mushroom_hat': ['red_mushroom', 'red_wool', 'red_wool', 'white_dye'], 'heart_shades': ['glass_pane', 'glass_pane', 'pink_dye', 'iron_nugget'], 'kitty_whiskers': ['paper', 'pink_dye', 'black_dye'], 'star_cape': ['blue_wool', 'blue_wool', 'blue_wool', 'yellow_dye', 'glowstone_dust'], 'teddy_backpack': ['brown_wool', 'brown_wool', 'white_wool', 'string'], 'bee_wings': ['glass_pane', 'light_blue_dye', 'string'], 'bee_suit': ['yellow_wool', 'yellow_wool', 'black_wool', 'honeycomb'], 'bear_onesie': ['brown_wool', 'brown_wool', 'brown_wool', 'white_wool', 'pink_dye'], 'cat_beanie': ['orange_wool', 'orange_wool', 'white_wool', 'pink_dye'], 'shiba_hood': ['orange_wool', 'orange_wool', 'orange_wool', 'white_wool'], 'panda_hat': ['white_wool', 'white_wool', 'black_wool', 'bamboo'], 'sheep_hood': ['white_wool', 'white_wool', 'white_wool', 'wheat'], 'cupcake_hat': ['pink_wool', 'white_wool', 'sugar', 'sweet_berries'], 'toast_hat': ['bread', 'bread', 'yellow_dye'], 'watermelon_hat': ['melon_slice', 'melon_slice', 'lime_wool', 'green_dye'], 'duck_cap': ['yellow_wool', 'yellow_wool', 'orange_dye', 'feather'], 'star_headband': ['pink_wool', 'iron_nugget', 'yellow_dye', 'glowstone_dust'], 'flower_crown': ['vine', 'poppy', 'dandelion', 'oxeye_daisy'], 'star_shades': ['glass_pane', 'glass_pane', 'yellow_dye', 'orange_dye'], 'cateye_specs': ['glass_pane', 'glass_pane', 'pink_dye', 'iron_nugget'], 'heart_eyes': ['paper', 'red_dye', 'pink_dye'], 'bandaid_stickers': ['paper', 'paper', 'pink_dye', 'yellow_dye'], 'bunny_teeth': ['paper', 'white_dye', 'pink_dye'], 'cat_mask': ['white_wool', 'lime_dye', 'string'], 'lollipop': ['sugar', 'sugar', 'stick', 'pink_dye'], 'bubble_gum': ['sugar', 'slime_ball', 'pink_dye'], 'swim_goggles': ['glass_pane', 'glass_pane', 'cyan_dye', 'string'], 'flower_pin': ['pink_tulip', 'oxeye_daisy', 'iron_nugget'], 'bunny_backpack': ['pink_wool', 'pink_wool', 'white_wool', 'string'], 'taiyaki_bag': ['bread', 'cod', 'string'], 'turtle_shell': ['green_wool', 'green_wool', 'lime_wool', 'string'], 'angel_wings': ['white_wool', 'feather', 'feather', 'gold_nugget'], 'devil_wings': ['purple_wool', 'purple_wool', 'pink_dye', 'string'], 'heart_balloon': ['pink_wool', 'slime_ball', 'string', 'string'], 'knit_scarf': ['red_wool', 'red_wool', 'white_wool', 'string'], 'carrot_pouch': ['carrot', 'orange_wool', 'green_dye', 'string'], 'snail_shell': ['orange_wool', 'orange_wool', 'lime_dye', 'string'], 'jellyfish_backpack': ['pink_wool', 'glass_pane', 'glowstone_dust', 'string'], 'bunny_pajamas': ['pink_wool', 'pink_wool', 'pink_wool', 'white_wool', 'carrot'], 'cat_onesie': ['gray_wool', 'gray_wool', 'gray_wool', 'white_wool', 'string'], 'dino_onesie': ['green_wool', 'green_wool', 'green_wool', 'lime_wool', 'yellow_dye'], 'denim_overalls': ['blue_wool', 'blue_wool', 'yellow_wool', 'gold_nugget'], 'bakery_apron': ['pink_wool', 'white_wool', 'bread', 'string'], 'puppy_hoodie': ['white_wool', 'white_wool', 'brown_wool', 'blue_wool', 'bone'], 'lemon_dress': ['yellow_wool', 'yellow_wool', 'yellow_wool', 'green_wool', 'white_wool'], 'heart_sweater': ['white_wool', 'white_wool', 'red_dye', 'blue_wool'], 'fox_onesie': ['orange_wool', 'orange_wool', 'orange_wool', 'white_wool', 'black_wool'], 'mintchoco_pajamas': ['cyan_wool', 'cyan_wool', 'cyan_wool', 'cocoa_beans'], 'bunny_girl': ['black_wool', 'black_wool', 'white_wool', 'rabbit_hide', 'pink_dye'], 'school_uniform': ['blue_wool', 'blue_wool', 'white_wool', 'red_wool', 'gold_nugget'], 'dress_uniform': ['blue_wool', 'blue_wool', 'white_wool', 'gold_ingot'], 'yukata': ['light_blue_wool', 'light_blue_wool', 'light_blue_wool', 'pink_wool', 'orange_dye'], 'kimono': ['pink_wool', 'pink_wool', 'pink_wool', 'yellow_wool', 'white_dye'], 'qipao': ['red_wool', 'red_wool', 'red_wool', 'gold_nugget'], 'kindergarten_uniform': ['light_blue_wool', 'light_blue_wool', 'yellow_wool', 'white_wool'], 'police_uniform': ['blue_wool', 'blue_wool', 'blue_wool', 'black_wool', 'gold_nugget']}
LOOT = {'city_house': (0.12, ['pudding_hat', 'strawberry_hood', 'dumpling_hood', 'penguin_hat', 'frog_hat', 'chick_hat', 'icecream_hat', 'sleepy_nightcap', 'sleep_mask', 'star_clips', 'blush_stickers', 'round_specs', 'steamer_backpack', 'lilypad_backpack', 'chick_wings', 'cloud_armwarmers', 'pudding_pouch', 'moon_pillow_backpack', 'star_pajamas', 'penguin_onesie', 'chick_raincoat', 'strawberry_dress']), 'city_apartment': (0.12, ['pudding_hat', 'strawberry_hood', 'dumpling_hood', 'penguin_hat', 'frog_hat', 'chick_hat', 'icecream_hat', 'sleepy_nightcap', 'sleep_mask', 'star_clips', 'blush_stickers', 'round_specs', 'steamer_backpack', 'lilypad_backpack', 'chick_wings', 'cloud_armwarmers', 'pudding_pouch', 'moon_pillow_backpack', 'star_pajamas', 'penguin_onesie', 'chick_raincoat', 'strawberry_dress']), 'city_office': (0.1, ['round_specs', 'star_clips', 'blush_stickers', 'pudding_pouch', 'sleep_mask', 'penguin_hat']), 'arche_lab': (0.1, ['round_specs', 'sleep_mask', 'frog_hat', 'penguin_onesie']), 'city_medicine': (0.1, ['sleep_mask', 'blush_stickers', 'cloud_armwarmers', 'dumpling_hood']), 'acr_supply': (0.08, ['chick_raincoat', 'frog_hat', 'steamer_backpack', 'lilypad_backpack']), 'state_shelter': (0.08, ['sleepy_nightcap', 'star_pajamas', 'moon_pillow_backpack', 'chick_hat']), 'city_warehouse': (0.06, ['icecream_hat', 'pudding_hat', 'strawberry_hood', 'strawberry_dress', 'chick_wings'])}
NEW52 = ['bunny_beanie', 'bear_hood', 'mushroom_hat', 'heart_shades', 'kitty_whiskers', 'star_cape', 'teddy_backpack', 'bee_wings', 'bee_suit', 'bear_onesie']   # 12/8 · 52 추가
for _t, _more in (("city_house", NEW52), ("city_apartment", NEW52), ("arche_lab", ["heart_shades"]), ("state_shelter", ["star_cape", "bear_onesie", "teddy_backpack"]),
                  ("city_warehouse", ["mushroom_hat", "bee_suit", "bee_wings"]), ("city_medicine", ["kitty_whiskers"]), ("acr_supply", ["bear_hood", "bunny_beanie"]), ("city_office", ["heart_shades"])):
    LOOT[_t] = (LOOT[_t][0], LOOT[_t][1] + [i for i in _more if i not in LOOT[_t][1]])
NEW53 = ['cat_beanie', 'shiba_hood', 'panda_hat', 'sheep_hood', 'cupcake_hat', 'toast_hat', 'watermelon_hat', 'duck_cap', 'star_headband', 'flower_crown', 'star_shades', 'cateye_specs', 'heart_eyes', 'bandaid_stickers', 'bunny_teeth', 'cat_mask', 'lollipop', 'bubble_gum', 'swim_goggles', 'flower_pin', 'bunny_backpack', 'taiyaki_bag', 'turtle_shell', 'angel_wings', 'devil_wings', 'heart_balloon', 'knit_scarf', 'carrot_pouch', 'snail_shell', 'jellyfish_backpack', 'bunny_pajamas', 'cat_onesie', 'dino_onesie', 'denim_overalls', 'bakery_apron', 'puppy_hoodie', 'lemon_dress', 'heart_sweater', 'fox_onesie', 'mintchoco_pajamas']   # 12/8 · 53 칸마다 10종
for _t, _more in (("city_house", NEW53), ("city_apartment", NEW53), ("arche_lab", ["cateye_specs", "swim_goggles", "jellyfish_backpack"]),
                  ("state_shelter", ["bunny_pajamas", "mintchoco_pajamas", "heart_sweater", "sheep_hood", "angel_wings"]),
                  ("city_warehouse", ["cupcake_hat", "toast_hat", "watermelon_hat", "lollipop", "bubble_gum", "taiyaki_bag", "carrot_pouch"]),
                  ("city_medicine", ["bandaid_stickers", "heart_eyes", "cat_mask"]), ("acr_supply", ["denim_overalls", "duck_cap", "turtle_shell"]),
                  ("city_office", ["cateye_specs", "star_shades", "knit_scarf", "bakery_apron"])):
    LOOT[_t] = (LOOT[_t][0], LOOT[_t][1] + [i for i in _more if i not in LOOT[_t][1]])
for _t in ("city_house", "city_apartment", "city_warehouse"):                       # 12/8 · 54 바니걸
    LOOT[_t] = (LOOT[_t][0], LOOT[_t][1] + ["bunny_girl"])
NEW55 = ['school_uniform', 'dress_uniform', 'yukata', 'kimono', 'qipao', 'kindergarten_uniform', 'police_uniform']   # 12/8 · 55 의상 7종
for _t, _more in (("city_house", NEW55), ("city_apartment", NEW55), ("city_office", ["school_uniform", "dress_uniform", "police_uniform"]),
                  ("state_shelter", ["kindergarten_uniform", "yukata"]), ("city_warehouse", ["kimono", "qipao"]), ("acr_supply", ["police_uniform", "dress_uniform"])):
    LOOT[_t] = (LOOT[_t][0], LOOT[_t][1] + [i for i in _more if i not in LOOT[_t][1]])
def data():
    DATA = "/home/claude/encroach/src/main/resources/data/encroach"
    for n, ings in RECIPES.items():
        json.dump({"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [{"item": M_ + i} for i in ings],
                   "result": {"id": "encroach:" + n, "count": 1}}, open(f"{DATA}/recipe/cosmetic_{n}.json", "w"), indent=2)
    import glob, os as _os
    OLD = ["beanie", "baseball_cap", "bandana", "boonie_hat", "bunny_ears", "head_bandage", "round_glasses", "sunglasses", "gas_mask", "surgical_mask", "ski_goggles", "eyepatch",
           "scarf", "armband", "hiking_backpack", "bandolier", "infected_tendrils", "arm_bandage", "school_blazer", "sailor_uniform", "bunny_suit", "military_fatigues",
           "business_suit", "lab_coat", "hazmat_suit", "hoodie_jeans", "bunny_girl"]                    # 12/8 · 50 에 없앤 예전 치장
    CN = {"encroach:" + n for n in list(D) + OLD}
    for f in sorted(glob.glob(f"{DATA}/loot_table/chests/*.json")):
        name = _os.path.basename(f)[:-5]
        j = json.load(open(f))
        j["pools"] = [p for p in j["pools"] if not all(en.get("name") in CN for en in p["entries"])]
        if name in LOOT:
            ch, ids = LOOT[name]
            j["pools"].append({"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": ch}],
                               "entries": [{"type": "minecraft:item", "name": "encroach:" + i, "weight": 1} for i in ids]})
        json.dump(j, open(f, "w"), indent=2)

def build(names):
    out = {}
    for n in names:
        c = Cos(n); D[n](c); c.save(); out[n] = c
    return out

if __name__ == "__main__":
    names = sys.argv[1:] or list(D)
    built = build(names)
    if not sys.argv[1:]:
        data()
        for f, N, G in (("ko_kr.json", KO, GUI_KO), ("en_us.json", EN, GUI_EN)):
            p = f"{RES}/lang/{f}"
            j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
            for k, v in N.items(): j[f"item.encroach.{k}"] = v
            j.update(G)
            json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    # 3면도 (정면 · 옆 · 뒤)
    S = 5
    cells = []
    for n, c in built.items():
        row = [render_player([c], k, S) for k in ("front", "side", "back")]
        cells.append((n, row))
    cw = 3 * 34 * S + 20; ch = 42 * S + 10
    cols = 3
    sheet = Image.new("RGBA", (cols * cw + 10, ((len(cells) + cols - 1) // cols) * ch + 10), (58, 62, 66, 255))
    for i, (n, row) in enumerate(cells):
        x0, y0 = 10 + (i % cols) * cw, 10 + (i // cols) * ch
        for k, im in enumerate(row): sheet.paste(im, (x0 + k * 34 * S, y0), im)
    sheet.save("/tmp/cos_sheet.png")
    print(len(built), "cosmetics")

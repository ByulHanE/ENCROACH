"""바닐라·Farmer's Delight 느낌의 16×16 음식 그림 (tools/food/sprites.py).
 규칙: 검은 테두리 없음 — 가장자리는 그 물체의 가장 어두운 색(아래·오른쪽) / 한 단계 어두운 색(위·왼쪽),
       빛은 왼쪽 위, 재질마다 5단 색(램프), 잡음 없이 또렷하게. 그릇은 살짝 위에서 본 모습.
 python3 tools/food/sprites.py → textures/item/<id>.png, /tmp/sprites.png (8배) + /tmp/sprites_1x.png (실제 크기 인벤토리 느낌)"""
import math
from PIL import Image

OUT = "/home/claude/encroach/src/main/resources/assets/encroach/textures/item"

def H(h): h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)
def R(*hs): return [H(h) for h in hs]                       # 램프: 0 가장 어두움 → 4 가장 밝음

# ── 재질 램프
WOOD = R("3b2412", "5a3a1e", "7a5230", "9a6a3e", "b48452")
CLAY = R("2a160c", "43281a", "5e3a26", "7a5036", "966848")
CERAMIC = R("7a8288", "a9b0b6", "cfd5d9", "e9ecee", "ffffff")
BLUE_RIM = R("1a3466", "24488a", "3462b0", "4f80cc", "79a6e6")
TIN = R("464c52", "71787f", "9da5ac", "c7ced3", "eef1f3")
PLATE = R("8d9399", "b8bec3", "dde1e4", "f1f3f4", "ffffff")

class Sprite:
    def __init__(s): s.px = {}                              # (x, y) → 색
    # 모양 (점 집합)
    @staticmethod
    def ellipse(cx, cy, rx, ry):
        return {(x, y) for y in range(16) for x in range(16) if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1}
    @staticmethod
    def rect(x0, y0, x1, y1): return {(x, y) for y in range(y0, y1 + 1) for x in range(x0, x1 + 1)}
    @staticmethod
    def rows(spans):
        """{y: (x0, x1)} 줄마다 범위"""
        return {(x, y) for y, (a, b) in spans.items() for x in range(a, b + 1)}
    @staticmethod
    def poly(pts):
        out = set()
        for y in range(16):
            for x in range(16):
                px, py = x + .5, y + .5; inside = False
                for i in range(len(pts)):
                    (x1, y1), (x2, y2) = pts[i], pts[(i + 1) % len(pts)]
                    if (y1 > py) != (y2 > py) and px < (x2 - x1) * (py - y1) / (y2 - y1) + x1: inside = not inside
                if inside: out.add((x, y))
        return out
    # 칠하기
    def paint(s, pts, ramp, shade="sphere", edge=True, lo=1, hi=4, bias=0.0, light=(-0.7, -0.7)):
        """shade: sphere(둥근) / cyl(세로 원통) / hcyl(가로 원통) / flat / vgrad(위가 밝음)"""
        if not pts: return
        xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
        cx, cy = (min(xs) + max(xs) + 1) / 2, (min(ys) + max(ys) + 1) / 2
        rx, ry = max(1, (max(xs) - min(xs) + 1) / 2), max(1, (max(ys) - min(ys) + 1) / 2)
        for (x, y) in pts:
            dx, dy = (x + .5 - cx) / rx, (y + .5 - cy) / ry
            if shade == "sphere": v = 0.5 - 0.55 * (dx * -light[0] + dy * -light[1]) * 0.7 - 0.15 * (dx * dx + dy * dy)
            elif shade == "cyl": v = 0.55 - 0.5 * dx - 0.25 * dx * dx
            elif shade == "hcyl": v = 0.55 - 0.5 * dy - 0.2 * dy * dy
            elif shade == "vgrad": v = 0.6 - 0.45 * dy
            else: v = 0.5
            v += bias
            i = lo + int(max(0, min(0.999, v)) * (hi - lo + 1))
            s.px[(x, y)] = ramp[max(lo, min(hi, i))]
        if edge:
            for (x, y) in pts:
                if (x + 1, y) not in pts or (x, y + 1) not in pts: s.px[(x, y)] = ramp[0]
                elif (x - 1, y) not in pts or (x, y - 1) not in pts: s.px[(x, y)] = ramp[max(0, lo)]
    def put(s, pts, c):
        for p in pts:
            if 0 <= p[0] < 16 and 0 <= p[1] < 16: s.px[p] = c
    def dot(s, x, y, c): s.put({(x, y)}, c)
    def erase(s, pts):
        for p in pts: s.px.pop(p, None)
    def image(s):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for (x, y), c in s.px.items():
            if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), brighten(c))
        return im

# 밝기 보정 (게임에서 전체적으로 어둡다는 요청): 명도 감마 0.75 · 채도 ×1.06 — 어두운 색일수록 많이 밝아지고 명암 순서는 그대로
BRIGHT_GAMMA, BRIGHT_SAT = 0.75, 1.06
def brighten(c):
    import colorsys
    r, g, b, a = c
    h, l, sat = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
    r2, g2, b2 = colorsys.hls_to_rgb(h, l ** BRIGHT_GAMMA, min(1.0, sat * BRIGHT_SAT))
    return (round(r2 * 255), round(g2 * 255), round(b2 * 255), a)

# ───────────────────────────────────────────── 공용 그릇·접시
BOWL_BODY = {9: (1, 14), 10: (1, 14), 11: (2, 13), 12: (3, 12), 13: (4, 11), 14: (5, 10)}
def bowl(s, ramp=WOOD, rim=None):
    body = Sprite.rows(BOWL_BODY)
    s.paint(body, ramp, "cyl")
    s.put(Sprite.rows({9: (2, 13)}), ramp[3])                                  # 앞 테 밝게
    s.dot(2, 10, ramp[4]); s.dot(3, 11, ramp[3])
    if rim:
        s.put(Sprite.rows({10: (2, 13)}), rim[2]); s.dot(13, 10, rim[1]); s.dot(2, 10, rim[3])
        for x in (5, 8, 11): s.dot(x, 12, rim[3])                                     # 작은 무늬
def soup(s, ramp, top=8.0):
    """그릇 안 국물 (위에서 본 타원)"""
    pts = {p for p in Sprite.ellipse(8, top - 0.6, 6.5, 2.7) if p[1] <= 8} | Sprite.rows({8: (2, 13)})
    s.paint(pts, ramp, "sphere", edge=False, lo=1, hi=4, bias=-0.05)
    top_y = min(p[1] for p in pts)
    for (x, y) in pts:
        if y == top_y or (x - 1, y) not in pts and y < 8: s.px[(x, y)] = ramp[1]
        if (x + 1, y) not in pts: s.px[(x, y)] = ramp[1]
def plate(s):
    body = Sprite.ellipse(8, 11.3, 7.5, 3.6)
    s.paint(body, PLATE, "flat", lo=3, hi=3)
    s.put({(x, y) for (x, y) in body if y >= 13}, PLATE[2])
    s.put({(x, y) for (x, y) in body if y == 14}, PLATE[1])
    inner = Sprite.ellipse(8, 11.0, 5.2, 2.2)
    s.put(inner, PLATE[2]); s.put({p for p in inner if p[1] <= 9}, PLATE[1])
def chunk(s, x, y, ramp, w=2, h=2):
    s.paint(Sprite.rect(x, y, x + w - 1, y + h - 1), ramp, "flat", lo=2, hi=2)
    s.dot(x, y, ramp[4]); s.dot(x + w - 1, y + h - 1, ramp[1])

# ───────────────────────────────────────────── 재료 색
BROTH = R("4a2410", "6e3a1a", "8e5228", "aa6a38", "c88a52")
REDSOUP = R("5a1208", "8a2010", "b8321e", "d8503a", "f0806a")
RAMEN = R("6a2a10", "9a4a1e", "c8642e", "e08a4a", "f0b070")
NOODLE = R("8a6a20", "b8902e", "e0bc4e", "f2d47a", "fff0b0")
RICE = R("a8a294", "cfc9ba", "ebe6d8", "f8f5ec", "ffffff")
FRIEDRICE = R("8a5a1e", "b8822e", "d8a84a", "ecc874", "f8e0a0")
MILKY = R("8a7048", "b0946a", "d0b88a", "e6d0a6", "f6e6c6")
MEAT = R("4a1a10", "6e2a1a", "9a3b2e", "b85a48", "d07a68")
CARROT = R("7a2e08", "a84410", "d86a1a", "f08a30", "ffb060")
POTATO = R("7a5a28", "a88440", "d0aa60", "e8c880", "f6e0a8")
GREEN = R("1e4a14", "2e6a1e", "4a8a2a", "6fae3a", "9ad05a")
EGGW = R("a89a7a", "d0c4a4", "efe6cc", "f8f2e2", "fffcf2")
YOLK = R("a86808", "d08a10", "f2a812", "f8c440", "ffe08a")
SAUS = R("4a1608", "7a2a14", "a84a2a", "c86a48", "e08a68")
SPAM = R("7a3a32", "b0605a", "d8968c", "eab0a8", "fad0ca")
CRUST = R("5a3410", "8a5420", "b8732f", "d0904a", "e8b06a")
CRUMB = R("b8a070", "d8c090", "f0dcaa", "f8ecc8", "fffae8")
PANC = R("8a5a1e", "b8822e", "d9a95e", "eac680", "f6e0a8")
BEAN = R("8a6a3a", "b89a6a", "e0cc9e", "efe0b8", "fff4d8")
FISH = R("a89888", "c8bcb0", "e8e0d6", "f6f0ea", "ffffff")

ITEMS = {}
def item(fn): ITEMS[fn.__name__] = fn; return fn

def rice_mound(s, ramp, bits=()):
    m = Sprite.ellipse(8, 8.2, 5.8, 4.2) - Sprite.rect(0, 9, 15, 15)
    m |= Sprite.rows({9: (2, 13)})
    s.paint(m, ramp, "sphere", lo=1, hi=4, bias=0.05)
    for (x, y) in [(5, 6), (8, 5), (10, 7), (6, 8), (11, 8), (7, 7), (9, 6)]: s.dot(x, y, ramp[4])
    for (x, y) in [(6, 7), (9, 8), (12, 7)]: s.dot(x, y, ramp[1])
    for (x, y, r) in bits: s.dot(x, y, r[2]); s.dot(x, y - 1, r[3]) if y > 5 else None

@item
def cooked_rice(s):
    bowl(s, CERAMIC, BLUE_RIM); rice_mound(s, RICE)
@item
def fried_rice(s):
    bowl(s, CERAMIC, BLUE_RIM); rice_mound(s, FRIEDRICE, [(5, 7, GREEN), (9, 6, CARROT), (11, 8, GREEN), (7, 8, YOLK), (8, 5, YOLK), (10, 8, CARROT)])

def noodle_soup(s, egg=False):
    bowl(s, CERAMIC, BLUE_RIM); soup(s, RAMEN, 7.6)
    for (y, xs) in [(7, (3, 5, 9, 11)), (8, (4, 6, 8, 10, 12)), (6, (6, 8, 10))]:
        for x in xs: s.dot(x, y, NOODLE[3]); s.dot(x + 1, y, NOODLE[2])
    s.dot(4, 6, GREEN[3]); s.dot(12, 7, GREEN[3]); s.dot(11, 6, GREEN[2])
    chunk(s, 3, 7, SPAM, 2, 1)
    if egg:
        e = Sprite.ellipse(9.5, 6.5, 2.6, 1.8); s.paint(e, EGGW, "sphere", lo=2, hi=4)
        y = Sprite.ellipse(9.5, 6.6, 1.3, 1.0); s.paint(y, YOLK, "sphere", edge=False, lo=2, hi=4)
@item
def cooked_ramen(s): noodle_soup(s)
@item
def egg_ramen(s): noodle_soup(s, egg=True)

def clay_stew(s, broth, chunks, extra=None):
    bowl(s, CLAY); soup(s, broth, 7.8)
    for (x, y, ramp, w, h) in chunks: chunk(s, x, y, ramp, w, h)
    if extra: extra(s)
@item
def meat_stew(s): clay_stew(s, BROTH, [(3, 6, MEAT, 2, 2), (6, 7, CARROT, 2, 2), (9, 5, POTATO, 2, 2), (11, 7, MEAT, 2, 2), (8, 8, CARROT, 1, 1)],
                            lambda s: (s.dot(5, 6, GREEN[3]), s.dot(12, 6, GREEN[3])))
@item
def bean_soup(s):
    clay_stew(s, R("5a2a10", "8a4a20", "b8662e", "d0884a", "e8a868"), [])
    for (x, y) in [(4, 7), (6, 6), (8, 7), (10, 6), (12, 7), (5, 8), (9, 8), (11, 8), (7, 7)]: s.dot(x, y, BEAN[3]); s.dot(x + 1, y, BEAN[2])
    s.dot(8, 6, CARROT[3]); s.dot(11, 7, GREEN[3])
@item
def fish_soup(s): clay_stew(s, MILKY, [(4, 6, FISH, 3, 2), (9, 7, FISH, 2, 2), (11, 6, CARROT, 1, 1)],
                            lambda s: (s.dot(7, 6, GREEN[3]), s.dot(12, 7, GREEN[3]), s.dot(6, 8, REDSOUP[3])))
@item
def scrap_stew(s):
    clay_stew(s, REDSOUP, [(3, 6, SPAM, 3, 2), (10, 6, SPAM, 2, 2)])
    for x in (6, 7, 8, 9): s.dot(x, 8 - (x % 2), NOODLE[3])
    s.dot(5, 8, BEAN[3]); s.dot(12, 8, GREEN[3]); s.dot(8, 6, GREEN[3])
@item
def mixed_stew(s): clay_stew(s, R("3a2a14", "5a4220", "7a5a30", "947440", "ae8e58"), [(3, 7, CARROT, 1, 1), (5, 6, MEAT, 2, 2), (8, 7, POTATO, 2, 1), (11, 6, GREEN, 1, 2), (10, 8, BEAN, 1, 1)],
                            lambda s: s.dot(7, 6, YOLK[3]))

@item
def fried_egg(s):
    plate(s)
    w = Sprite.ellipse(8, 10.6, 6.0, 3.0) | Sprite.ellipse(5.0, 10.0, 2.8, 2.0) | Sprite.ellipse(11.2, 11.4, 2.4, 1.8)
    s.paint(w, EGGW, "flat", lo=3, hi=3); s.put({p for p in w if p[1] >= 12}, EGGW[2])
    s.put({(x, y) for (x, y) in w if (x + 1, y) not in w or (x, y + 1) not in w}, EGGW[1])
    y = Sprite.ellipse(8.5, 9.8, 2.6, 2.0); s.paint(y, YOLK, "sphere", lo=1, hi=4)
    s.dot(7, 9, YOLK[4]); s.dot(8, 9, YOLK[4]); s.dot(7, 10, YOLK[3])
def capsule(s, x0, y0, L, ramp, h=2):
    pts = Sprite.rect(x0 + 1, y0, x0 + L - 2, y0 + h - 1) | Sprite.rect(x0, y0 + (1 if h > 2 else 0), x0 + L - 1, y0 + h - (2 if h > 2 else 1))
    s.paint(pts, ramp, "hcyl", lo=1, hi=4)
    s.dot(x0 + 2, y0, ramp[4]); s.dot(x0 + 3, y0, ramp[4])
@item
def fried_sausage(s):
    plate(s)
    capsule(s, 3, 11, 7, SAUS, 3); capsule(s, 6, 9, 7, SAUS, 3); capsule(s, 4, 7, 6, SAUS, 3)
    for (x, y) in [(5, 12), (9, 10), (7, 8)]: s.dot(x, y, SAUS[1])                      # 칼집
    s.dot(12, 12, GREEN[3]); s.dot(11, 13, GREEN[2]); s.dot(3, 10, R("c8b878","e0d498","f2eab8","faf4d8","ffffff")[3])
@item
def pancake(s):
    plate(s)
    p = Sprite.ellipse(8, 10.0, 5.8, 3.0)
    s.paint(p, PANC, "sphere", lo=1, hi=4, bias=0.05)
    for (x, y) in [(5, 9), (8, 10), (10, 9), (6, 11), (11, 11), (8, 8)]: s.dot(x, y, GREEN[3]); s.dot(x + 1, y, GREEN[2])
    for (x, y) in [(7, 9), (9, 11), (4, 10), (10, 10)]: s.dot(x, y, CRUST[2])
@item
def grilled_spam(s):
    plate(s)
    for (x0, y0) in [(5, 7), (2, 10), (8, 10)]:
        r = Sprite.rect(x0, y0, x0 + 5, y0 + 2)
        s.paint(r, SPAM, "flat", lo=3, hi=3)
        s.put(Sprite.rect(x0, y0, x0 + 5, y0), SPAM[4]); s.put(Sprite.rect(x0, y0 + 2, x0 + 5, y0 + 2), SPAM[2])
        s.put(Sprite.rect(x0, y0 + 3, x0 + 5, y0 + 3), SPAM[0])
        s.dot(x0 + 2, y0 + 1, SPAM[1]); s.dot(x0 + 3, y0 + 1, SPAM[1]); s.dot(x0 + 4, y0 + 2, SPAM[1])          # 석쇠 자국 한 줄
    s.dot(12, 13, GREEN[3]); s.dot(13, 12, GREEN[2])
@item
def mixed_stir_fry(s):
    plate(s)
    heap = Sprite.ellipse(8, 10.0, 4.8, 2.4)
    s.paint(heap, R("4a2a10", "6e4420", "8e5a2e", "a8743e", "c09058"), "sphere", lo=1, hi=4)
    for (x, y, r) in [(5, 9, GREEN), (7, 8, CARROT), (9, 9, SAUS), (11, 10, GREEN), (6, 11, POTATO), (9, 11, CARROT), (8, 10, YOLK)]:
        s.dot(x, y, r[3]); s.dot(x + 1, y, r[2])

# ───────────────────────────────────────────── 통조림·캔 (앞에서 본 원통 + 위 타원)
def can(s, x0, x1, y0, y1, label, art=None, lid_ramp=TIN, band=None, tab=False):
    """x0~x1 너비, y0 윗면 타원 위, y1 바닥"""
    cx = (x0 + x1 + 1) / 2; rx = (x1 - x0 + 1) / 2
    body = Sprite.rect(x0, y0 + 1, x1, y1 - 1) | Sprite.rect(x0 + 1, y1, x1 - 1, y1)
    s.paint(body, label, "cyl", lo=1, hi=4)
    rim_b = Sprite.rect(x0, y1 - 1, x1, y1 - 1) | Sprite.rect(x0 + 1, y1, x1 - 1, y1)       # 아래 테
    s.paint(rim_b, lid_ramp, "cyl", lo=1, hi=4)
    s.put({(x, y1) for x in range(x0 + 1, x1)}, lid_ramp[0])
    rim_t = Sprite.rect(x0, y0 + 2, x1, y0 + 2)                                            # 위 테
    s.paint(rim_t, lid_ramp, "cyl", edge=False, lo=1, hi=4)
    top = Sprite.ellipse(cx, y0 + 1.5, rx, 1.6)
    s.paint(top, lid_ramp, "flat", lo=3, hi=3)
    s.put({(x, y) for (x, y) in top if y == y0 + 1 and x0 + 1 < x < x1 - 1}, lid_ramp[2])
    s.put({(x, y) for (x, y) in top if (x, y - 1) not in top}, lid_ramp[1])
    if band: s.put(Sprite.rect(x0, band[0], x1, band[0] + band[1] - 1), band[2]); s.dot(x1, band[0], band[3]) if len(band) > 3 else None
    if tab: s.dot(int(cx) - 1, y0 + 1, lid_ramp[1]); s.dot(int(cx), y0 + 1, lid_ramp[1]); s.dot(int(cx), y0, lid_ramp[2])
    if art: art(s)
    for y in range(y0 + 3, y1 - 1): s.dot(x0, y, label[1]); s.dot(x1, y, label[0])        # 원통 가장자리

BLUE = R("173a6a", "1f4f8a", "2f6fb0", "4a8ad0", "7ab0e8")
REDL = R("5e1410", "8f1d19", "b82a24", "d8443a", "ee7a6a")
BEANL = R("5a1e10", "7a2a1a", "a8432c", "c86a4c", "e0906e")
ORANGEL = R("7a3608", "a8501c", "e0742e", "f29a5a", "ffc08a")
BLACKL = R("0e1012", "1a1d20", "2a2f34", "3a4046", "4f565c")
WHITE = R("9a968c", "c4c0b6", "e6e2d8", "f4f2ec", "ffffff")

@item
def canned_tuna(s):
    can(s, 2, 13, 5, 13, BLUE, band=(11, 1, H("f2c14e")))
    s.put(Sprite.ellipse(7.5, 9.0, 2.8, 1.3), H("e9f2f9")); s.dot(10, 8, H("e9f2f9")); s.dot(10, 10, H("e9f2f9")); s.dot(10, 9, H("bcd6ec"))
    s.dot(6, 9, H("12304f")); s.dot(5, 8, H("ffffff"))
@item
def canned_beans(s):
    can(s, 3, 12, 2, 14, BEANL, band=(12, 1, H("f3e6c4")))
    s.put(Sprite.ellipse(7.5, 8.6, 3.2, 1.4), H("efe6d2")); s.put(Sprite.ellipse(7.5, 7.8, 2.6, 0.9), H("8a3a1e"))
    for (x, y) in [(6, 7), (8, 7), (7, 6), (9, 7)]: s.dot(x, y, H("f2b06a"))
    s.put(Sprite.rect(4, 5, 9, 5), H("f3e6c4"))
@item
def canned_peaches(s):
    can(s, 3, 12, 3, 14, ORANGEL, band=(12, 1, H("5a9a3a")))
    for ox in (6, 9):
        s.put(Sprite.ellipse(ox + .5, 8.5, 1.8, 1.8), H("ffd08a")); s.dot(ox, 8, H("fff0d0")); s.dot(ox + 1, 9, H("e07a2e"))
    s.dot(8, 6, H("6b4a2a")); s.dot(9, 5, H("6fae3a")); s.dot(10, 5, H("8fce5a"))
@item
def canned_meat(s):
    """둥근 모서리 사각 깡통 (앞모습) + 위 뚜껑 + 감는 열쇠"""
    MEATL = R("3e0c14", "5e1420", "7a2430", "9a3a48", "b85a66")
    top = Sprite.rows({4: (3, 12), 5: (2, 13)}); s.paint(top, TIN, "flat", lo=3, hi=3); s.put(Sprite.rows({4: (4, 11)}), TIN[4])
    body = Sprite.rect(2, 6, 13, 12) | Sprite.rect(3, 13, 12, 13)
    s.paint(body, MEATL, "cyl", lo=1, hi=4)
    s.paint(Sprite.rect(2, 6, 13, 6), TIN, "cyl", edge=False, lo=1, hi=4); s.paint(Sprite.rect(2, 12, 13, 12) | Sprite.rect(3, 13, 12, 13), TIN, "cyl", lo=1, hi=4)
    s.put(Sprite.rect(4, 8, 10, 10), H("e7a3a0")); s.put(Sprite.rect(4, 8, 10, 8), H("f5c9c4")); s.put(Sprite.rect(4, 10, 10, 10), H("c97b7a"))
    s.dot(6, 9, H("d98a88")); s.dot(9, 9, H("c97b7a")); s.put(Sprite.rect(2, 11, 13, 11), H("e8c25a"))
    s.put(Sprite.rect(13, 4, 15, 4), TIN[2]); s.dot(15, 3, TIN[1]); s.dot(15, 5, TIN[1])
@item
def soda_can(s):
    can(s, 4, 11, 2, 14, REDL, tab=True)
    for x in range(4, 12): y = 9 + int(round(1.5 * math.sin((x - 4) * 0.8))); s.dot(x, y, H("f6f2ea")); s.dot(x, y + 1, H("d8d2c8"))
    s.dot(7, 6, H("ffd25a")); s.dot(8, 6, H("ffd25a"))
@item
def energy_drink(s):
    can(s, 5, 10, 1, 14, BLACKL, tab=True)
    for (x, y) in [(8, 4), (7, 5), (7, 6), (8, 6), (9, 6), (8, 7), (8, 8), (7, 9), (7, 10)]: s.dot(x, y, H("9cf23c"))
    s.dot(6, 11, H("5ab81e")); s.dot(9, 11, H("5ab81e"))
@item
def empty_can(s):
    can(s, 4, 11, 4, 14, TIN)
    top = Sprite.ellipse(8, 5.5, 4, 1.6); s.put(top, H("2b2d31")); s.put({p for p in top if p[1] == 6}, H("3c4046"))
    lid = Sprite.poly([(9, 5), (13, 0), (15, 1), (11, 6)]); s.paint(lid, TIN, "flat", lo=3, hi=3)
    for (x, y) in [(6, 9), (7, 10), (9, 12)]: s.dot(x, y, H("8a5a3a"))
@item
def butane_canister(s):
    can(s, 5, 10, 2, 14, WHITE)
    s.put(Sprite.rect(5, 7, 10, 10), H("e0742e")); s.put(Sprite.rect(5, 7, 10, 7), H("f29a5a")); s.dot(10, 8, H("a8501c")); s.dot(10, 9, H("a8501c"))
    s.dot(7, 8, H("ffffff")); s.dot(8, 9, H("ffd25a")); s.put(Sprite.rect(7, 0, 8, 1), TIN[2]); s.dot(8, 0, TIN[1])

# ───────────────────────────────────────────── 병
def bottle(s, body_ramp, cap, label=None, alpha=255):
    neck = Sprite.rect(7, 3, 8, 4); sh = Sprite.rows({5: (6, 9), 6: (5, 10)})
    body = Sprite.rect(4, 7, 11, 14) - {(4, 14), (11, 14)}
    for part, sd in ((neck, "cyl"), (sh, "cyl"), (body, "cyl")): s.paint(part, body_ramp, sd, lo=1, hi=4)
    s.paint(Sprite.rect(6, 1, 9, 2), cap, "cyl", lo=1, hi=4); s.dot(6, 1, cap[3])
    for y in range(7, 14): s.dot(5, y, body_ramp[4])
    if label: s.paint(Sprite.rect(4, 9, 11, 12), label, "cyl", lo=1, hi=4)
    if alpha < 255:
        for k, c in list(s.px.items()):
            if c in body_ramp: s.px[k] = c[:3] + (alpha,)
@item
def bottled_water(s):
    bottle(s, R("6a9ab8", "8ec3e0", "a9d6ef", "c8e6f8", "eef8ff"), R("1a3a7a", "2a4f9a", "2a63b8", "4f86d6", "7aa8ec"),
           R("173a6a", "1f5a99", "2a7fd0", "5da3e6", "8ec3f0"), alpha=200)
    s.dot(7, 10, H("ffffff")); s.dot(8, 10, H("ffffff")); s.dot(8, 11, H("cfe9ff"))
@item
def cooking_oil(s):
    bottle(s, R("8a6a10", "b8901c", "e8c23a", "f2d45a", "fff0a0"), R("1d5a24", "246a2c", "2f8a3a", "4aa850", "6ac870"),
           R("124a18", "1d5a24", "2f8a3a", "4aa850", "6ac870"), alpha=225)
    s.dot(7, 10, H("f7e48a")); s.dot(8, 11, H("f7e48a")); s.paint(Sprite.rect(12, 7, 12, 10), R("124a18", "1d5a24", "2f8a3a", "4aa850", "6ac870"), "flat", lo=2, hi=2)

# ───────────────────────────────────────────── 포장 식품
def bag(s, x0, x1, y0, y1, ramp, crimp=TIN, puff=1):
    body = Sprite.rect(x0, y0 + 1, x1, y1 - 1) | Sprite.rect(x0 - puff, y0 + 3, x1 + puff, y1 - 3)
    s.paint(body, ramp, "sphere", lo=1, hi=4, bias=0.05)
    for y in (y0, y1):
        for x in range(x0, x1 + 1): s.dot(x, y, crimp[3] if x % 2 else crimp[1])
@item
def mre(s):
    TAN = R("4d4430", "6b5e3d", "8a7a52", "a99a6c", "c4b787")
    bag(s, 3, 12, 1, 14, TAN, crimp=TAN, puff=0)
    s.put(Sprite.rect(5, 5, 10, 8), H("3d3524")); s.put(Sprite.rect(6, 6, 9, 6), H("d8cfa8")); s.put(Sprite.rect(6, 7, 8, 7), H("a89a70"))
    for x in range(5, 11, 2): s.dot(x, 11, TAN[1]); s.dot(x, 12, TAN[1])
@item
def hardtack(s):
    OL = R("3a4224", "4c5530", "6e7a48", "8f9c62", "aab878")
    bag(s, 2, 9, 4, 14, OL, crimp=OL, puff=0)
    s.put(Sprite.rect(3, 8, 8, 11), H("e6d7a6")); s.put(Sprite.rect(3, 8, 8, 8), H("f6ecc8"))
    BIS = R("8e5f26", "b07d3a", "d9a95e", "ecc584", "f8e0a8")
    for (x0, y0) in [(9, 2), (11, 6), (8, 10)]:
        r = Sprite.rect(x0, y0, x0 + 4, y0 + 3); s.paint(r, BIS, "sphere", lo=1, hi=4)
        s.dot(x0 + 1, y0 + 1, BIS[0]); s.dot(x0 + 3, y0 + 1, BIS[0]); s.dot(x0 + 2, y0 + 2, BIS[0])
@item
def energy_bar(s):
    G = R("123a24", "1d5c3a", "2f8a5a", "57b583", "8ad4ac")
    for i in range(10):
        x, y = 3 + i, 12 - i
        s.paint(Sprite.rect(x, y - 1, x + 2, y + 1), G, "flat", edge=False, lo=2, hi=2)
    for i in range(10):
        x, y = 3 + i, 12 - i
        s.dot(x, y - 1, G[3]); s.dot(x + 2, y + 1, G[0]); s.dot(x + 1, y, H("f2e27a") if 2 < i < 8 else G[2])
    for (x, y) in [(1, 13), (2, 14), (2, 12), (1, 14)]: s.dot(x, y, TIN[3])
    for (x, y) in [(13, 1), (14, 2), (14, 1), (15, 2)]: s.dot(x, y, TIN[3])
@item
def potato_chips(s):
    Y = R("8a6a10", "c09020", "f0c030", "f8d860", "fff0a0")
    bag(s, 3, 12, 1, 14, Y, puff=1)
    s.put(Sprite.rect(2, 4, 13, 6), H("c0392b")); s.put(Sprite.rect(2, 4, 13, 4), H("e05a4a")); s.put(Sprite.rect(4, 5, 11, 5), H("f6d0c0"))
    CH = R("a8802a", "d0a848", "f0d078", "f8e4a0", "fff4d0")
    for (cx, cy) in [(6.5, 10), (9.5, 11)]: s.paint(Sprite.ellipse(cx, cy, 2.4, 1.6), CH, "sphere", lo=1, hi=4)
@item
def instant_ramen(s):
    O = R("7a3608", "a8501c", "e0742e", "f29a5a", "ffc08a")
    bag(s, 2, 13, 3, 13, O, puff=0)
    s.put(Sprite.rect(2, 4, 13, 5), H("c0291b")); s.put(Sprite.rect(4, 5, 11, 5), H("ffe08a"))
    s.put(Sprite.ellipse(8, 9.6, 4.2, 2.3), H("f4f1e8")); s.put(Sprite.ellipse(8, 9.0, 3.4, 1.4), RAMEN[2])
    for x in range(5, 11, 2): s.dot(x, 9, NOODLE[3]); s.dot(x + 1, 8, NOODLE[3])
    s.dot(9, 8, GREEN[3])
@item
def chocolate_bar(s):
    CH = R("2e140a", "4a2614", "6b3a1f", "8a5230", "a86a40")
    WR = R("5e1410", "8f1c1e", "c0302c", "e05a50", "f08a80")
    choc = Sprite.rect(2, 6, 8, 11); s.paint(choc, CH, "flat", lo=2, hi=2)
    for x in (2, 5): 
        for y in (6, 9): s.dot(x, y, CH[3]); s.dot(x + 1, y, CH[3]); s.dot(x + 2, y + 2, CH[1]); s.dot(x, y + 1, CH[3])
    s.put({(x, y) for (x, y) in choc if x == 8 or y == 11}, CH[0])
    s.paint(Sprite.rect(9, 5, 10, 12), TIN, "cyl", lo=2, hi=4)
    wrap = Sprite.rect(11, 5, 14, 12); s.paint(wrap, WR, "cyl", lo=1, hi=4)
    s.dot(12, 8, H("f2d47a")); s.dot(13, 8, H("f2d47a")); s.dot(12, 9, H("f2d47a"))
def sack(s, ramp, label):
    body = Sprite.rows({4: (5, 10), 5: (4, 11), 6: (3, 12)}) | Sprite.rect(3, 7, 12, 13) | Sprite.rect(4, 14, 11, 14)
    s.paint(body, ramp, "sphere", lo=1, hi=4, bias=0.08)
    s.paint(Sprite.rect(6, 2, 9, 3), ramp, "flat", lo=2, hi=3); s.put(Sprite.rect(5, 3, 10, 3), H("b8732f")); s.dot(10, 3, H("8a5420"))
    label(s)
@item
def rice_bag(s):
    sack(s, R("8a8478", "c4beb2", "e6e2d8", "f4f2ec", "ffffff"), lambda s: (s.put(Sprite.rect(4, 8, 11, 11), H("2a63b8")), s.put(Sprite.rect(4, 8, 11, 8), H("4f86d6")),
         [s.dot(x, 10, H("ffffff")) for x in (6, 8, 10)], [s.dot(x, 9, H("ffffff")) for x in (7, 9)]))
@item
def flour_bag(s):
    sack(s, R("8a7a58", "bfae86", "e8dcc0", "f4ecd8", "fffaf0"), lambda s: (s.put(Sprite.rect(4, 9, 11, 11), H("c0392b")), s.put(Sprite.rect(5, 10, 10, 10), H("f6eedb")),
         s.put(Sprite.ellipse(8, 6.8, 1.6, 1.2), H("d9b45a")), s.dot(8, 5, H("b8902e"))))

# ───────────────────────────────────────────── 신선식품
@item
def sliced_bread(s):
    loaf = Sprite.rows({3: (5, 11), 4: (4, 13), 5: (3, 14)}) | Sprite.rect(3, 6, 14, 12)
    s.paint(loaf, CRUST, "sphere", lo=1, hi=4, bias=0.05)
    for x in (6, 9, 12): s.put({(x, y) for y in range(5, 12)}, CRUST[1])                       # 자른 금
    s.put(Sprite.rect(3, 12, 14, 12), CRUST[0])
    sl = Sprite.rows({5: (2, 5), 6: (1, 6)}) | Sprite.rect(1, 7, 6, 13)                         # 앞 한 장
    s.paint(sl, CRUST, "flat", lo=2, hi=2)
    s.paint(Sprite.rows({6: (2, 5)}) | Sprite.rect(2, 7, 5, 12), CRUMB, "sphere", edge=False, lo=2, hi=4)
    s.dot(3, 8, CRUMB[1]); s.dot(4, 11, CRUMB[1]); s.dot(3, 10, CRUMB[4])
@item
def rice_ball(s):
    tri = Sprite.poly([(8, 1.5), (14.8, 13.2), (1.2, 13.2)])
    s.paint(tri, RICE, "sphere", lo=1, hi=4, bias=0.12)
    for (x, y) in [(7, 5), (9, 7), (6, 9), (11, 10), (5, 11), (8, 6)]: s.dot(x, y, RICE[4])
    for (x, y) in [(8, 8), (10, 8), (4, 12)]: s.dot(x, y, RICE[1])
    NORI = R("0e1612", "1a2620", "26362c", "33443a", "44584c")
    s.paint(Sprite.rect(5, 9, 10, 13), NORI, "flat", lo=2, hi=2); s.put(Sprite.rect(5, 9, 10, 9), NORI[3]); s.put(Sprite.rect(5, 13, 10, 13), NORI[0])
    s.dot(6, 11, NORI[4]); s.dot(9, 12, NORI[4])
@item
def onion(s):
    SK = R("6a3a10", "9a5a20", "c98a3a", "dba25a", "f0c888")
    b = Sprite.ellipse(8, 9.6, 5.3, 4.9) | Sprite.rows({4: (7, 8)})
    s.paint(b, SK, "sphere", lo=1, hi=4)
    for x in (6, 10): s.put({(x, y) for y in range(6, 13) if (x, y) in b}, SK[2])
    s.put({(8, y) for y in range(5, 14)}, SK[1])
    s.dot(5, 7, SK[4]); s.dot(6, 6, SK[4])
    s.put(Sprite.rect(7, 2, 8, 3), GREEN[3]); s.dot(9, 1, GREEN[3]); s.dot(8, 1, GREEN[2]); s.dot(6, 2, GREEN[2])
    s.put(Sprite.rect(7, 14, 8, 14), H("e8dcb0")); s.dot(6, 15, H("d8ccA0".lower())); s.dot(9, 15, H("d8cca0"))
@item
def sausage(s):
    RAW = R("5a1a10", "8a3020", "b8543a", "d07a5a", "eaa080")
    capsule(s, 2, 9, 11, RAW, 3); capsule(s, 4, 5, 10, RAW, 3)
    for (x, y) in [(1, 10), (13, 10), (3, 6), (14, 6)]: s.dot(x, y, H("e8d39a"))                # 묶은 끝
    s.dot(7, 12, RAW[1]); s.dot(8, 8, RAW[1])
# ───────────────────────────────────────────── 컵라면·샌드위치·상한 음식
CUP = R("a8a294", "cfc9ba", "ece8de", "f6f3ec", "ffffff")
def cup(s, cooked):
    body = Sprite.rows({y: (3 + (y - 4) // 4, 12 - (y - 4) // 4) for y in range(4, 15)})
    s.paint(body, CUP, "cyl", lo=1, hi=4)
    band = {p for p in body if 8 <= p[1] <= 10}; s.paint(band, REDL, "cyl", lo=1, hi=4, edge=False)
    s.dot(7, 9, H("ffd15c")); s.dot(8, 9, H("ffd15c"))
    if not cooked:
        lid = Sprite.ellipse(8, 3.6, 6.2, 1.6); s.paint(lid, CUP, "flat", lo=3, hi=3); s.put({p for p in lid if p[1] == 4}, CUP[2])
        s.dot(7, 3, REDL[2]); s.dot(8, 3, REDL[2]); s.dot(14, 3, CUP[3]); s.dot(15, 2, CUP[3])
    else:
        top = Sprite.ellipse(8, 3.8, 5.6, 1.6); s.put(top, RAMEN[2])
        for x in (4, 6, 8, 10, 12): s.dot(x, 3, NOODLE[3]); s.dot(x - 1, 4, NOODLE[2])
        s.dot(7, 3, GREEN[3]); s.dot(10, 4, SPAM[3])
        for i in range(7): s.dot(9 + i, 3 - i // 2, H("c9a46a")); s.dot(10 + i, 4 - i // 2, H("a8844a"))   # 젓가락
@item
def cup_noodle(s): cup(s, False)
@item
def cooked_cup_noodle(s): cup(s, True)
@item
def tuna_sandwich(s):
    BR = CRUMB
    for (ox, oy, fl) in [(1, 3, False), (6, 4, True)]:
        tri = Sprite.poly([(ox, oy + 10), (ox + 9, oy + 10), (ox + (9 if fl else 0), oy)])
        s.paint(tri, BR, "sphere", lo=1, hi=4, bias=0.1)
        s.put({(x, y) for (x, y) in tri if (x - 1, y) not in tri or (x + 1, y) not in tri}, CRUST[2])
        mid = {(x, oy + 6) for x in range(16) if (x, oy + 6) in tri}
        s.put(mid, H("e8d39a")); s.put({(x, oy + 7) for x in range(16) if (x, oy + 7) in tri and x % 2}, GREEN[3])
        s.put({(x, oy + 10) for x in range(16) if (x, oy + 9) in tri}, CRUST[1])
@item
def spoiled_food(s):
    MO = R("2e2a14", "4a4626", "6f6a3a", "8a8650", "a8a470")
    b = Sprite.ellipse(8, 10.5, 6.2, 4.0) | Sprite.ellipse(7, 7.8, 3.6, 2.4)
    s.paint(b, MO, "sphere", lo=1, hi=4)
    for (x, y) in [(4, 9), (6, 7), (10, 10), (11, 8), (8, 12), (5, 12)]: s.dot(x, y, H("9fb07a")); s.dot(x + 1, y, H("c8d6a2"))
    for (x, y) in [(7, 10), (11, 12)]: s.dot(x, y, H("4e2f4a"))
    s.dot(12, 3, H("1a1a1a")); s.dot(13, 2, H("c9d6e0")); s.dot(11, 2, H("c9d6e0")); s.dot(4, 3, H("1a1a1a")); s.dot(8, 4, H("88a058"))


if __name__ == "__main__":
    for n, fn in ITEMS.items():
        sp = Sprite(); fn(sp); sp.image().save(f"{OUT}/{n}.png")
    print(len(ITEMS), "sprites")

"""치장 26종 아이콘 16×16 (tools/food/sprites.py 규칙) + 아이템 모델. python3 tools/cosmetic/icons.py"""
import sys, json, os
sys.path.insert(0, "/home/claude/encroach/tools/food")
from sprites import Sprite, R, H, OUT
from PIL import Image

RES = "/home/claude/encroach/src/main/resources/assets/encroach"
I = {}
def icon(fn): I[fn.__name__] = fn; return fn

MAROON = R("3a0c10", "5e161c", "8a2a2e", "b04448", "d07074")
NAVY = R("0a1224", "141e38", "1e2e4e", "34487a", "5a70a8")
RED = R("4a0a0c", "7a1418", "b8262a", "d8484a", "f07a7a")
OLIVE = R("1e2414", "343e22", "5a6a3a", "76864e", "9aaa70")
BLACK = R("0a0a0c", "141416", "1e1e22", "2e2e34", "46464e")
WHITE = R("8a867c", "b8b2a6", "e0dace", "ece6da", "fffaf0")
YEL = R("6a5008", "a07c10", "d8a81e", "f2c22a", "ffe070")
ORANGE = R("5a240a", "8a3a14", "c0561e", "d8682a", "f2944a")
GRAY = R("2a2e34", "40464e", "5a6068", "7a8088", "a0a6ae")
LEATHER = R("2a1a0c", "44280e", "6a4424", "8a5a32", "aa7a4a")
CRIM = R("2a0408", "5a0a12", "8a1420", "b02838", "e05a6a")
LBLUE = R("4a6a88", "7a9ab8", "a8cce8", "c8e0f2", "eef6ff")
CAMO = R("1e2414", "2e3420", "4e5a32", "6e7442", "8e9462")
CHAR = R("141418", "1e2026", "34363c", "4a4c54", "666874")
YELS = R("6a5008", "a8840e", "f2c81e", "f8da50", "fff090")
JEAN = R("142440", "1e3658", "3a5a8a", "5a7aaa", "8aa6d0")

def hat_shape(s, ramp, brim=None, brim_ramp=None):
    dome = Sprite.ellipse(8, 9.0, 5.6, 5.0) - Sprite.rect(0, 10, 15, 15)
    s.paint(dome, ramp, "sphere", lo=1, hi=4)
    if brim: s.paint(brim, brim_ramp or ramp, "flat", lo=2, hi=3)

@icon
def beanie(s):
    dome = Sprite.ellipse(8, 9.5, 6, 6) - Sprite.rect(0, 11, 15, 15)
    s.paint(dome, MAROON, "sphere", lo=1, hi=4)
    for x in range(3, 14, 2): s.put({(x, y) for y in range(5, 11) if (x, y) in dome}, MAROON[1])
    cuff = Sprite.rect(2, 10, 13, 12); s.paint(cuff, MAROON, "hcyl", lo=1, hi=3)
    for x in range(2, 14, 2): s.dot(x, 11, MAROON[0])
    s.paint(Sprite.ellipse(8, 3.2, 1.8, 1.6), MAROON, "sphere", lo=3, hi=4)
@icon
def baseball_cap(s):
    hat_shape(s, NAVY)
    s.paint(Sprite.rows({10: (3, 15), 11: (5, 15)}), NAVY, "flat", lo=1, hi=2)                 # 챙
    s.put(Sprite.rect(6, 6, 8, 7), H("e8e2d0")); s.dot(8, 4, NAVY[0])
@icon
def bandana(s):
    tri = Sprite.poly([(2, 4), (14, 4), (8, 13)])
    s.paint(tri, RED, "sphere", lo=1, hi=4)
    for (x, y) in [(5, 6), (8, 5), (11, 6), (7, 8), (9, 9), (8, 11), (4, 5)]: s.dot(x, y, H("f2ece0"))
    s.put({(1, 3), (2, 3), (14, 3), (15, 4)}, RED[2])
@icon
def boonie_hat(s):
    s.paint(Sprite.ellipse(8, 10.5, 7.5, 2.6), OLIVE, "flat", lo=1, hi=2)
    hat_shape(s, OLIVE)
    s.put(Sprite.rect(3, 8, 12, 8), OLIVE[0])
    for (x, y) in [(5, 6), (9, 5), (11, 7), (3, 11), (12, 11)]: s.dot(x, y, CAMO[1])
@icon
def bunny_ears(s):
    band = Sprite.ellipse(8, 14, 6.5, 4.0) - Sprite.ellipse(8, 14, 5.4, 3.0) - Sprite.rect(0, 14, 15, 15)
    s.put(band, BLACK[3])
    for ox, tilt in ((5, -1), (11, 1)):
        e = Sprite.ellipse(ox + tilt * 0.6, 6.0, 1.9, 5.0); s.paint(e, BLACK, "sphere", lo=1, hi=3)
        s.put(Sprite.ellipse(ox + tilt * 0.6, 6.3, 0.9, 3.4), H("e8a0b0"))
@icon
def head_bandage(s):
    r = Sprite.ellipse(8, 8, 6.5, 5.5) - Sprite.ellipse(8, 8, 3.8, 3.0)
    s.paint(r, WHITE, "sphere", lo=1, hi=4)
    for (x, y) in [(3, 6), (5, 3), (11, 3), (13, 8), (10, 12)]: s.dot(x, y, WHITE[1])
    s.put({(12, 5), (13, 6), (12, 6)}, H("9a2a24"))
    s.put({(3, 12), (2, 13), (2, 14), (4, 13)}, WHITE[3])
@icon
def round_glasses(s):
    for ox in (4.5, 11.5):
        ring = Sprite.ellipse(ox, 8.5, 3.2, 3.0) - Sprite.ellipse(ox, 8.5, 2.0, 1.8)
        s.put(ring, H("3a2a1e")); s.put(Sprite.ellipse(ox, 8.5, 2.0, 1.8), H("cfe6f2")); s.dot(int(ox) - 1, 7, H("ffffff"))
    s.put({(7, 7), (8, 7), (9, 7)}, H("3a2a1e")); s.put({(0, 7), (1, 7)}, H("3a2a1e")); s.put({(15, 7), (14, 7)}, H("3a2a1e"))
@icon
def sunglasses(s):
    for ox in (2, 9):
        l = Sprite.rows({6: (ox, ox + 4), 7: (ox, ox + 4), 8: (ox, ox + 4), 9: (ox + 1, ox + 3)})
        s.paint(l, BLACK, "flat", lo=1, hi=1); s.dot(ox + 1, 7, H("6a7a8a")); s.dot(ox + 2, 7, H("4a5a6a"))
    s.put(Sprite.rect(1, 5, 14, 5), BLACK[3]); s.put({(0, 5), (15, 5)}, BLACK[3])
@icon
def gas_mask(s):
    m = Sprite.ellipse(8, 7.5, 6, 6.2); s.paint(m, R("101210", "1e221e", "2a2e2a", "3e443e", "5a605a"), "sphere", lo=1, hi=4)
    for ox in (5, 11):
        s.put(Sprite.ellipse(ox, 6.5, 1.8, 1.8), H("8aa8b8")); s.dot(ox - 1, 6, H("d8eef8"))
    c = Sprite.rect(6, 11, 10, 15); s.paint(c, OLIVE, "cyl", lo=1, hi=4); s.put(Sprite.rect(6, 12, 10, 12), OLIVE[0])
@icon
def surgical_mask(s):
    m = Sprite.rect(2, 5, 13, 11); s.paint(m, LBLUE, "sphere", lo=2, hi=4)
    for y in (7, 9): s.put(Sprite.rect(2, y, 13, y), LBLUE[1])
    s.put(Sprite.rect(6, 5, 9, 5), H("e8eef2"))
    for side in (0, 15): s.put({(side, 5), (side, 6), (side, 9), (side, 10), (side, 7), (side, 8)}, H("f2f2f2"))
    s.put({(1, 5), (14, 5), (1, 10), (14, 10)}, H("f2f2f2"))
@icon
def ski_goggles(s):
    s.put(Sprite.rect(0, 7, 15, 8), BLACK[3]); s.put(Sprite.rect(0, 7, 15, 7), H("c8302a"))
    g = Sprite.rows({5: (3, 12), 6: (2, 13), 7: (2, 13), 8: (2, 13), 9: (2, 13), 10: (3, 12)})
    s.paint(g, BLACK, "flat", lo=2, hi=2)
    s.paint(Sprite.rect(3, 6, 12, 9) - {(7, 9), (8, 9)}, ORANGE, "hcyl", lo=2, hi=4); s.dot(4, 6, H("ffe0b0")); s.dot(5, 6, H("ffe0b0"))
@icon
def eyepatch(s):
    for i in range(16): s.dot(i, 4 + i // 3, BLACK[2])
    p = Sprite.ellipse(6, 9, 3.4, 2.8); s.paint(p, BLACK, "sphere", lo=1, hi=4)
@icon
def scarf(s):
    loop = Sprite.ellipse(8, 6, 6.5, 3.4) - Sprite.ellipse(8, 5.6, 4.2, 1.8)
    s.paint(loop, RED, "sphere", lo=1, hi=4)
    tail = Sprite.rect(9, 7, 11, 14); s.paint(tail, RED, "cyl", lo=1, hi=4)
    for (x, y) in [(3, 5), (6, 8), (10, 9), (10, 12), (12, 4)]: s.dot(x, y, H("2a4a3a"))
    s.put(Sprite.rect(9, 15, 11, 15), H("f2e8d0"))
@icon
def armband(s):
    b = Sprite.rect(3, 4, 12, 11); s.paint(b, YEL, "hcyl", lo=1, hi=4)
    s.put(Sprite.rect(3, 4, 12, 4), H("1a1a1a")); s.put(Sprite.rect(3, 11, 12, 11), H("1a1a1a"))
    s.put(Sprite.rect(6, 7, 9, 8), H("1a1a1a"))
@icon
def hiking_backpack(s):
    p = Sprite.rows({2: (5, 10), 3: (4, 11)}) | Sprite.rect(3, 4, 12, 14)
    s.paint(p, ORANGE, "sphere", lo=1, hi=4)
    s.paint(Sprite.rect(4, 2, 11, 4), GRAY, "flat", lo=2, hi=3)
    s.paint(Sprite.rect(5, 8, 10, 12), ORANGE, "flat", lo=1, hi=2); s.put(Sprite.rect(5, 8, 10, 8), GRAY[2])
    s.paint(Sprite.rect(13, 7, 14, 12), R("0e2a40", "1a4a6a", "3a8ac0", "5aaae0", "8ac8f0"), "cyl", lo=1, hi=4)
@icon
def bandolier(s):
    for i in range(13):
        x, y = 2 + i, 2 + i
        s.paint(Sprite.rect(x - 1, y - 1, x + 1, y + 1), LEATHER, "flat", edge=False, lo=2, hi=2)
    for i in range(1, 13, 2):
        x, y = 2 + i, 2 + i
        s.dot(x + 1, y - 2, YEL[3]); s.dot(x + 1, y - 1, YEL[1]); s.dot(x, y - 2, YEL[4])
    for i in range(13): s.dot(2 + i - 1, 2 + i + 1, LEATHER[0])
@icon
def infected_tendrils(s):
    for k, (x0, y0, dx) in enumerate([(4, 14, 1), (8, 14, 0), (12, 14, -1)]):
        for i in range(10):
            x = x0 + dx * i * 0.4 + 1.5 * __import__("math").sin(i * 0.8 + k); y = y0 - i * 1.2
            s.paint(Sprite.ellipse(x, y, 1.3 - i * 0.06, 1.3 - i * 0.06), CRIM, "sphere", edge=False, lo=1, hi=4)
        s.dot(int(x0 + dx * 4 + 1), 2, H("f0ece0"))
    s.dot(8, 9, H("f2d02a"))
@icon
def arm_bandage(s):
    a = Sprite.rect(4, 1, 11, 15); s.paint(a, R("7a5a3a", "a8784e", "d0a074", "e0b48c", "f0d0b0"), "cyl", lo=1, hi=4)
    b = Sprite.rect(3, 5, 12, 12); s.paint(b, WHITE, "cyl", lo=1, hi=4)
    for y in range(5, 13): s.dot(3 + (y * 2) % 9, y, WHITE[1])
    s.put({(6, 8), (7, 8), (7, 9)}, H("9a2a24"))

def garment(s, ramp, sleeves=True, collar=None, legs_ramp=None):
    """접어 놓은 옷 (윗옷 + 바지/치마)"""
    top = Sprite.rows({2: (4, 11), 3: (2, 13)}) | Sprite.rect(2, 4, 13, 8)
    if sleeves: top |= Sprite.rect(0, 3, 1, 7) | Sprite.rect(14, 3, 15, 7)
    s.paint(top, ramp, "sphere", lo=1, hi=4)
    if collar: s.put(collar, H("f2f2ee"))
    if legs_ramp:
        lg = Sprite.rect(3, 9, 7, 15) | Sprite.rect(8, 9, 12, 15); s.paint(lg, legs_ramp, "cyl", lo=1, hi=4)
        s.put(Sprite.rect(7, 10, 8, 15), (0, 0, 0, 0))
@icon
def school_blazer(s):
    garment(s, NAVY, collar={(6, 2), (7, 3), (8, 3), (9, 2), (7, 4), (8, 4)}, legs_ramp=GRAY)
    s.put({(7, 4), (8, 4), (7, 5), (8, 6)}, H("a82a30")); s.dot(10, 6, H("d8b03a"))
@icon
def sailor_uniform(s):
    garment(s, WHITE, legs_ramp=None)
    s.put(Sprite.rows({2: (4, 11), 3: (2, 13), 4: (4, 6)}) | {(9, 4), (10, 4), (11, 4)}, NAVY[2]); s.put({(7, 5), (8, 5), (6, 6), (9, 6)}, H("c02a30"))
    sk = Sprite.rows({9: (3, 12), 10: (2, 13), 11: (2, 13), 12: (1, 14), 13: (1, 14)}); s.paint(sk, NAVY, "flat", lo=2, hi=2)
    for x in range(2, 14, 2): s.put({(x, y) for y in range(10, 14) if (x, y) in sk}, NAVY[1])
@icon
def bunny_suit(s):
    garment(s, BLACK, sleeves=False, legs_ramp=R("140e0e", "201818", "2e2626", "403636", "564a4a"))
    s.put({(6, 2), (7, 2), (8, 2), (9, 2)}, H("f4f4f0")); s.put({(7, 3), (8, 3), (6, 3), (9, 3)}, H("b8202a"))
    for x in (0, 14): s.put(Sprite.rect(x, 5, x + 1, 6), H("f4f4f0"))
    s.paint(Sprite.ellipse(13.5, 9.5, 1.8, 1.8), WHITE, "sphere", lo=2, hi=4)
@icon
def bunny_girl(s):
    for ox, tilt in ((6, -1), (10, 1)):                                                   # 귀
        e = Sprite.ellipse(ox + tilt * 0.5, 2.6, 1.2, 2.8); s.paint(e, BLACK, "flat", lo=2, hi=2)
        s.put(Sprite.ellipse(ox + tilt * 0.5, 2.8, 0.5, 1.8), H("f0a8bc"))
    body = Sprite.rows({6: (5, 10), 7: (5, 10)}) | Sprite.rect(5, 8, 10, 9) | Sprite.rows({10: (6, 9), 11: (7, 8)})
    s.paint(body, BLACK, "sphere", lo=1, hi=4)
    s.put({(6, 5), (7, 5), (8, 5), (9, 5)}, H("f6f6f2")); s.put({(7, 6), (8, 6)}, H("c0182a"))
    legs = Sprite.rect(5, 11, 6, 15) | Sprite.rect(9, 11, 10, 15)
    s.paint(legs, R("2a2224", "3e3436", "564a4c", "6a5c5e", "806e70"), "cyl", lo=1, hi=3)
    s.put({(5, 15), (6, 15), (9, 15), (10, 15)}, BLACK[0])
    s.paint(Sprite.ellipse(11.8, 9.5, 1.3, 1.3), WHITE, "sphere", lo=2, hi=4)
    for x in (3, 12): s.put(Sprite.rect(x, 9, x + 1, 9), H("f6f6f2"))
@icon
def military_fatigues(s):
    garment(s, CAMO, legs_ramp=CAMO)
    for (x, y) in [(3, 5), (6, 4), (10, 6), (12, 4), (5, 11), (10, 13), (4, 14), (11, 10)]: s.dot(x, y, LEATHER[2])
    s.put(Sprite.rect(2, 8, 13, 8), H("2a2418"))
@icon
def business_suit(s):
    garment(s, CHAR, collar={(6, 2), (7, 3), (8, 3), (9, 2), (7, 4), (8, 4), (6, 3), (9, 3)}, legs_ramp=CHAR)
    s.put({(7, 4), (8, 4), (7, 5), (8, 5), (7, 6)}, H("6a1a24"))
@icon
def lab_coat(s):
    coat = Sprite.rows({2: (4, 11), 3: (2, 13)}) | Sprite.rect(2, 4, 13, 14) | Sprite.rect(0, 3, 1, 9) | Sprite.rect(14, 3, 15, 9)
    s.paint(coat, WHITE, "sphere", lo=1, hi=4, bias=0.1)
    s.put(Sprite.rect(7, 3, 8, 14), H("9ac0e0")); s.put(Sprite.rect(7, 3, 7, 14), WHITE[1])
    s.put(Sprite.rect(3, 9, 5, 10), WHITE[1]); s.put(Sprite.rect(10, 9, 12, 10), WHITE[1]); s.dot(4, 6, H("2a5ab0")); s.dot(4, 7, H("2a5ab0"))
@icon
def hazmat_suit(s):
    suit = Sprite.ellipse(8, 4, 3.6, 3.4) | Sprite.rect(3, 6, 12, 11) | Sprite.rect(1, 6, 2, 10) | Sprite.rect(13, 6, 14, 10) | Sprite.rect(4, 12, 7, 15) | Sprite.rect(8, 12, 11, 15)
    s.paint(suit, YELS, "sphere", lo=1, hi=4, bias=0.05)
    s.put(Sprite.rect(6, 3, 10, 4), H("c8e0e8")); s.put(Sprite.rect(1, 10, 2, 10) | Sprite.rect(13, 10, 14, 10), BLACK[2])
    s.put(Sprite.rect(4, 14, 7, 15) | Sprite.rect(8, 14, 11, 15), BLACK[2]); s.put(Sprite.rect(7, 6, 8, 6), BLACK[3])
@icon
def hoodie_jeans(s):
    garment(s, GRAY, legs_ramp=JEAN)
    s.put(Sprite.rect(5, 6, 10, 8), GRAY[1]); s.put({(7, 3), (7, 4), (8, 3), (8, 5)}, H("eeeeea"))
    s.put(Sprite.rect(3, 15, 7, 15) | Sprite.rect(8, 15, 12, 15), H("eeeeea"))

if __name__ == "__main__":
    names = list(I)
    for n in names:
        sp = Sprite(); I[n](sp); sp.image().save(f"{OUT}/{n}.png")
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}}, open(f"{RES}/models/item/{n}.json", "w"), indent=2)
    Z, cols = 7, 9
    sheet = Image.new("RGBA", (cols * (16 * Z + 8) + 8, ((len(names) + cols - 1) // cols) * (16 * Z + 8) + 8), (139, 139, 139, 255))
    for i, n in enumerate(names):
        im = Image.open(f"{OUT}/{n}.png").resize((16 * Z, 16 * Z), Image.NEAREST)
        sheet.paste(im, (8 + (i % cols) * (16 * Z + 8), 8 + (i // cols) * (16 * Z + 8)), im)
    sheet.save("/tmp/cos_icons.png"); print(len(names), "icons")

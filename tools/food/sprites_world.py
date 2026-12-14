"""세계 요리 10종 + 재료·중간 재료 + 한 조각 — Farmer's Delight 느낌 16×16 (sprites.py 규칙·도구 그대로).
 검은 테두리 없음 · 빛 왼쪽 위 · 재질마다 5단 램프 · 잡음 없음 · 그릇은 살짝 위에서 본 모습.
 python3 tools/food/sprites_world.py [이름...] → textures/item/<id>.png, /tmp/sprites_world.png (10배)"""
import sys
sys.path.insert(0, "/home/claude/encroach/tools/food")
from sprites import *
from PIL import Image

W = {}
def item(fn): W[fn.__name__] = fn; return fn

# ── 램프
TOFU = R("a8a08a", "cfc8b0", "ece6d4", "f6f2e6", "ffffff")
STALK = R("7a8a5a", "aabb88", "d8e4c0", "ecf4dc", "fbfff0")
LEAF = R("1a4a16", "2a6a22", "3f8a2e", "62ae44", "8ed068")
GARLIC = R("8a7a6a", "b8a898", "e0d4c4", "f2eae0", "fffaf4")
TOMATO = R("5a0e08", "8a1a10", "c8301e", "e8503a", "ff8a70")
LETTUCE = R("3a6a1e", "5a8e2e", "8ab84a", "b0d878", "d8f0a8")
KIMCHI = R("5a1008", "8a2010", "c03a1a", "e0603a", "f29a70")
CHEESE = R("8a5a08", "c08a18", "f0b830", "f8d050", "fff0a0")
OCTO = R("4a1a3a", "7a3060", "a85088", "c878a8", "e8a8c8")
BUN = R("6a3a10", "a0601e", "d08a34", "e8a850", "f6c878")
DOUGH = R("a89870", "d0c098", "eee2c0", "f8f0dc", "fffaf0")
BATTER = R("a8884a", "c8a868", "e6cc8e", "f2e0b0", "fff4d8")
PATTY_RAW = R("6a1a20", "9a3038", "c85860", "e08088", "f4b0b0")
PATTY = R("2a140a", "4a2414", "6a3a20", "8a5030", "a86a44")
FRIED = R("6a3a08", "9a5a14", "c8822a", "e0a448", "f4c878")
COAT = R("a8987a", "cfc0a0", "ece2c8", "f6f0e0", "ffffff")
MALA = R("4a0a04", "7a1408", "b02a12", "d84a22", "f27a48")
CHUN = R("0a0604", "1a120c", "2e2016", "44321e", "5e4a30")
JJAJANG = R("120a04", "24160c", "3a2614", "52381e", "6a4c2c")
TSAUCE = R("5a0e06", "8a1c0e", "b8301a", "d84a2a", "f07a50")
PASTA = R("8a6420", "b8902e", "e0bc58", "f0d47e", "fae8a8")
GLAZE = R("7a3a06", "b05a10", "e08a20", "f2a83a", "ffd070")
GLASS = R("8a9aa0", "b8c4c8", "dce6ea", "eef4f6", "ffffff")
CUCUMBER = R("1a4a1e", "2a6a2e", "4a8a3e", "7ab060", "b0d890")
BOARD = R("5a3418", "7a4a26", "9a6638", "b8824e", "d0a068")
PAPER = R("a8a090", "cdc6b6", "ece6d8", "f6f2ea", "ffffff")

def bowl_soup(s, kind, broth, top=7.6):
    if kind == "clay": bowl(s, CLAY)
    else: bowl(s, CERAMIC, BLUE_RIM)
    soup(s, broth, top)

# ───────────────────────────────────────────── 양념·건면 (포장)
@item
def mala_sauce(s):
    RED = R("4a0806", "7a120c", "b02218", "d8402a", "f07050")
    bag(s, 3, 12, 2, 14, RED, crimp=R("7a5a10", "a8801c", "d8a83a", "f2c85a", "ffe890"), puff=1)
    s.put(Sprite.rect(3, 4, 12, 6), H("1a1210")); s.put(Sprite.rect(5, 5, 10, 5), H("f2c84a"))   # 검은 띠 + 금색 글씨
    pot = Sprite.ellipse(8, 10.2, 3.6, 2.2); s.paint(pot, R("3a0604", "5a0a06", "8a1408", "b8281a", "e05a3a"), "sphere", lo=1, hi=4)
    for (x, y) in [(6, 9), (9, 10), (8, 11)]: s.dot(x, y, H("ff6a2a"))
    s.dot(10, 9, H("4a8a2a")); s.dot(7, 10, H("2a1a10"))

@item
def chunjang(s):
    TUB = R("1a120a", "2a1e14", "3e2e20", "54402c", "6e5640")
    body = Sprite.rect(3, 6, 12, 13) | Sprite.rect(4, 14, 11, 14)
    s.paint(body, TUB, "cyl", lo=1, hi=4)
    lid = Sprite.ellipse(8, 5.2, 5.2, 1.8); s.paint(lid, R("7a5a10", "a8801c", "d8a83a", "f2c85a", "ffe890"), "flat", lo=3, hi=3)
    s.put({p for p in lid if (p[0], p[1] - 1) not in lid}, H("f2c85a")); s.put({p for p in lid if (p[0], p[1] + 1) not in lid}, H("a8801c"))
    s.put(Sprite.rect(4, 8, 11, 11), H("d8b04a")); s.put(Sprite.rect(4, 8, 11, 8), H("f2d47a"))   # 라벨
    s.put(Sprite.ellipse(7.5, 10.3, 2.4, 1.0), H("1a120c")); s.dot(6, 10, H("4a3a2a"))
    for y in range(7, 13): s.dot(3, y, TUB[2]); s.dot(12, y, TUB[0])

@item
def glass_noodles(s):
    bag(s, 3, 12, 1, 14, GLASS, crimp=R("5e1410", "8f1c1e", "c0302c", "e05a50", "f08a80"), puff=1)
    for (y, xs) in [(6, (4, 7, 10)), (7, (5, 8, 11)), (8, (4, 6, 9, 12)), (9, (5, 7, 10)), (10, (4, 8, 11)), (11, (6, 9)), (12, (5, 10))]:
        for x in xs: s.dot(x, y, H("a8b4b8"))
    s.put(Sprite.rect(3, 3, 12, 4), H("c0302c")); s.put(Sprite.rect(5, 3, 10, 3), H("ffe8a0"))
    s.dot(4, 6, H("ffffff")); s.dot(4, 7, H("ffffff"))

@item
def dry_pasta(s):
    BOX = R("0e2650", "16386e", "1f4a8a", "3a6ab0", "5e8ed0")
    box = Sprite.rect(5, 1, 10, 14); s.paint(box, BOX, "cyl", lo=1, hi=4)
    s.put(Sprite.rect(6, 4, 9, 11), H("e0bc58"))                                               # 창 속 스파게티
    for x in (6, 8): s.put({(x, y) for y in range(4, 12)}, H("c8a040"))
    s.put(Sprite.rect(6, 4, 9, 4), H("f6e0a0"))
    s.put(Sprite.rect(5, 2, 10, 2), H("f2f2f0")); s.put(Sprite.rect(5, 13, 10, 13), H("c0302c")); s.dot(10, 13, H("8f1c1e"))
    for (x, y) in [(11, 0), (12, 1), (12, 0)]: s.dot(x, y, PASTA[3])                          # 튀어나온 면 몇 가닥
    s.dot(13, 0, PASTA[2])

@item
def potato_starch(s):
    sack(s, R("8a8478", "c4beb2", "ece8e0", "f6f4ee", "ffffff"), lambda s: (
        s.put(Sprite.rect(4, 8, 11, 12), H("2f8a3a")), s.put(Sprite.rect(4, 8, 11, 8), H("5ab85a")),
        s.paint(Sprite.ellipse(7, 10.5, 1.8, 1.3), POTATO, "sphere", lo=2, hi=4), s.paint(Sprite.ellipse(9.8, 10.8, 1.5, 1.1), POTATO, "sphere", lo=2, hi=4)))

@item
def soy_sauce(s):
    bottle(s, R("0e0602", "1e0c04", "2e1408", "4a2412", "6e3a1e"), R("5e1410", "8f1c1e", "c0302c", "e05a50", "f08a80"),
           R("8a7a5a", "c8b890", "f2e8d0", "f8f2e6", "ffffff"))
    s.put(Sprite.rect(6, 10, 9, 11), H("c0302c")); s.dot(5, 8, H("8a4a24"))

@item
def vinegar(s):
    bottle(s, R("8a7a3a", "c8b870", "efe2a8", "f8f0cc", "fffbe8"), R("1d5a24", "246a2c", "2f8a3a", "4aa850", "6ac870"),
           R("9a968c", "c4c0b6", "f4f2ea", "faf8f2", "ffffff"), alpha=190)
    s.put(Sprite.rect(6, 10, 9, 10), H("2f8a3a")); s.dot(7, 11, H("f2d47a")); s.dot(8, 11, H("f2d47a"))

# ───────────────────────────────────────────── 신선 재료
@item
def tofu(s):
    top = Sprite.poly([(2.5, 6), (10, 3.5), (14, 5.5), (6.5, 8.2)])
    front = Sprite.poly([(2.5, 6), (6.5, 8.2), (6.5, 13.5), (2.5, 11.2)])
    side = Sprite.poly([(6.5, 8.2), (14, 5.5), (14, 10.8), (6.5, 13.5)])
    s.paint(side, TOFU, "flat", lo=1, hi=1); s.paint(front, TOFU, "flat", lo=2, hi=2); s.paint(top, TOFU, "flat", lo=4, hi=4)
    for (x, y) in [(6, 5), (9, 5), (11, 6)]: s.dot(x, y, TOFU[3])
    s.dot(4, 9, TOFU[3]); s.dot(10, 9, TOFU[2])

@item
def bok_choy(s):
    st = Sprite.rows({y: (6, 9) for y in range(9, 15)}) | Sprite.rows({15: (7, 8)})
    s.paint(st, STALK, "cyl", lo=1, hi=4)
    for (cx, cy, rx, ry) in [(5, 5.5, 3.2, 4.8), (11, 5.5, 3.2, 4.8), (8, 4.5, 3.4, 5.2)]:
        s.paint(Sprite.ellipse(cx, cy, rx, ry), LEAF, "sphere", lo=1, hi=4)
    for y in range(2, 10): s.dot(8, y, STALK[3])
    for (x, y) in [(5, 4), (5, 7), (11, 5), (11, 8)]: s.dot(x, y, LEAF[4])
    s.put({(x, 9) for x in range(5, 11)}, STALK[2])

@item
def green_onion(s):
    for i in range(12):                                                                            # 대각선 대 2개
        for (dx, dy) in ((0, 0), (2, 1)):
            x, y = 2 + i + dx, 13 - i + dy
            ramp = STALK if i < 6 else (R("6a8a3a", "8aaa4a", "b0d070", "c8e090", "e0f0b8") if i < 8 else LEAF)
            s.dot(x, y, ramp[3]); s.dot(x + 1, y, ramp[1]); s.dot(x, y + 1, ramp[2]) if i < 11 else None
    for (x, y) in [(1, 15), (2, 15), (3, 15), (1, 14)]: s.dot(x, y, H("d8ccb0"))                  # 뿌리

@item
def garlic(s):
    b = Sprite.ellipse(8, 10.2, 5.6, 4.6)
    tip = Sprite.rows({5: (6, 9), 4: (7, 8), 3: (7, 8), 2: (8, 8)})
    s.paint(b | tip, GARLIC, "sphere", lo=1, hi=4)
    for (x0, y0) in [(5, 7), (8, 6), (11, 7)]:                                                     # 쪽 사이 골
        for k in range(6): s.dot(x0 + (1 if (x0 < 8 and k > 3) else (-1 if (x0 > 8 and k > 3) else 0)), y0 + k, GARLIC[2]) if (x0, y0 + k) in b else None
    for (x, y) in [(6, 10), (10, 11), (9, 8)]: s.dot(x, y, H("c8a0b8"))                             # 보랏빛 결
    s.dot(5, 8, GARLIC[4]); s.dot(6, 7, GARLIC[4])
    s.put(Sprite.rect(6, 15, 9, 15), H("c8b898")); s.dot(5, 14, H("d8ccb0")); s.dot(10, 14, H("d8ccb0"))   # 뿌리

@item
def tomato(s):
    b = Sprite.ellipse(8, 9.4, 6.0, 5.4)
    s.paint(b, TOMATO, "sphere", lo=1, hi=4)
    s.dot(5, 6, TOMATO[4]); s.dot(6, 6, TOMATO[4]); s.dot(5, 7, TOMATO[3])
    for (x, y) in [(6, 4), (7, 4), (9, 4), (10, 4), (8, 3), (8, 5), (5, 5), (11, 5)]: s.dot(x, y, LEAF[3])
    s.dot(8, 2, LEAF[2]); s.dot(8, 1, LEAF[1])

@item
def lettuce(s):
    b = Sprite.ellipse(8, 9, 6.6, 6.0)
    s.paint(b, LETTUCE, "sphere", lo=1, hi=4)
    for (cx, cy) in [(5, 7), (10, 6), (8, 11), (12, 10)]:                                          # 잎 겹 선
        for k in range(-2, 3): s.dot(cx + k, cy + abs(k) // 2, LETTUCE[1])
    for (x, y) in [(5, 5), (6, 4), (8, 8), (11, 4)]: s.dot(x, y, LETTUCE[4])

@item
def kimchi(s):
    plate(s)
    heap = Sprite.ellipse(8, 8.6, 5.4, 3.6)
    s.paint(heap, KIMCHI, "sphere", lo=1, hi=4)
    for (x, y) in [(5, 8), (8, 7), (11, 9), (7, 10), (10, 7)]:                                      # 배추 줄기(흰 부분)
        s.dot(x, y, H("f6e8c8")); s.dot(x + 1, y, H("f2d0a8"))
    s.dot(6, 6, KIMCHI[4]); s.dot(9, 6, KIMCHI[4])

@item
def cheese(s):
    top = Sprite.poly([(1, 11), (11, 4), (15, 7)])                                                   # 쐐기 윗면 (뾰족한 끝 왼쪽)
    front = Sprite.poly([(1, 11), (15, 7), (15, 11.5), (1, 14.5)])                                   # 자른 면 (구멍)
    end = Sprite.poly([(11, 4), (15, 7), (15, 11.5), (11, 8.5)])                                     # 오른쪽 껍질 면
    s.paint(end, CHEESE, "flat", lo=1, hi=1); s.paint(front, CHEESE, "flat", lo=3, hi=3); s.paint(top, CHEESE, "flat", lo=4, hi=4)
    s.put({p for p in front if (p[0], p[1] + 1) not in front}, CHEESE[1])
    s.put({p for p in top if (p[0], p[1] + 1) not in top and p in front}, CHEESE[4])
    for (x, y) in [(4, 12), (8, 11), (11, 10), (12, 12), (6, 13)]: s.dot(x, y, CHEESE[2]); s.dot(x, y + 1, CHEESE[1]) if (x, y + 1) in front else None
    s.dot(13, 8, CHEESE[0])

@item
def raw_octopus(s):
    # 굵은 뿌리에서 끝으로 가늘어지며 말려 올라가는 다리
    path = [(3.0, 12.5, 2.4), (5.0, 11.5, 2.3), (7.0, 10.8, 2.1), (9.0, 10.2, 1.9), (10.8, 9.0, 1.7), (12.0, 7.4, 1.5), (12.2, 5.6, 1.3),
            (11.2, 4.4, 1.1), (9.8, 4.4, 0.9), (9.2, 5.4, 0.8)]
    body = set()
    for (x, y, r) in path: body |= Sprite.ellipse(x, y, r, r)
    s.paint(body, OCTO, "sphere", lo=1, hi=4)
    under = set()
    for (x, y, r) in path[:7]: under |= {(int(x), int(y + r - 0.6))}
    for (x, y) in under: s.dot(x, y, H("f2d8d8")); s.dot(x + 1, y, H("e0b0c0"))                     # 아래 빨판 줄
    for (x, y) in [(3, 11), (6, 10), (9, 9)]: s.dot(x, y, OCTO[4])
    for (x, y) in [(5, 12), (8, 11), (11, 8)]: s.dot(x, y, OCTO[1])

@item
def burger_bun(s):
    top = Sprite.ellipse(8, 8.2, 6.4, 4.8) - Sprite.rect(0, 10, 15, 15)
    s.paint(top, BUN, "sphere", lo=1, hi=4, bias=0.08)
    s.paint(Sprite.rect(2, 10, 13, 12) | Sprite.rect(3, 13, 12, 13), BUN, "cyl", lo=1, hi=3)
    s.put(Sprite.rect(2, 10, 13, 10), H("f6e0b0"))                                                  # 자른 단면
    for (x, y) in [(5, 6), (8, 5), (10, 7), (7, 8), (11, 5)]: s.dot(x, y, H("fff4d8"))              # 깨

# ───────────────────────────────────────────── 손질한 재료
@item
def dough(s):
    b = Sprite.ellipse(8, 10, 6.6, 4.6)
    s.paint(b, DOUGH, "sphere", lo=1, hi=4, bias=0.1)
    s.dot(6, 8, DOUGH[4]); s.dot(9, 7, DOUGH[4])
    for (x, y) in [(1, 14), (14, 13), (13, 15), (2, 15)]: s.dot(x, y, H("f8f2e0"))                  # 덧가루

@item
def batter(s):
    bowl_soup(s, "white", BATTER, 7.6)
    s.put({(x, 7) for x in (5, 6)}, BATTER[4]); s.dot(9, 6, BATTER[3])
    for i in range(6): s.dot(10 + i // 2, 7 - i, TIN[3 if i % 2 else 2])                          # 거품기
    s.put(Sprite.rect(12, 0, 13, 1), TIN[1])

@item
def fresh_noodles(s):
    nest = Sprite.ellipse(8, 9.6, 6.2, 4.2)
    s.paint(nest, PASTA, "sphere", lo=1, hi=4)
    for y in range(6, 14):
        for x in range(2, 15):
            if (x, y) in nest and (x * 2 + y * 3) % 5 == 0: s.dot(x, y, PASTA[1])
    for (x, y) in [(5, 7), (9, 6), (11, 9)]: s.dot(x, y, H("fffaf0"))
    for (x, y) in [(1, 13), (14, 14)]: s.dot(x, y, H("f8f2e0"))

def paper(s):
    sh = Sprite.poly([(1, 10), (9, 6.5), (15, 9.5), (7, 14)])
    s.paint(sh, PAPER, "flat", lo=3, hi=3)
    s.put({p for p in sh if (p[0], p[1] + 1) not in sh}, PAPER[1])

@item
def raw_patty(s):
    paper(s)
    for (dy, dx) in ((0, 1), (-3, -1)):
        d = Sprite.ellipse(8 + dx, 9.2 + dy, 4.8, 2.4); s.paint(d, PATTY_RAW, "flat", lo=3, hi=3)
        s.put({(x, y) for (x, y) in Sprite.ellipse(8 + dx, 10.2 + dy, 4.8, 2.0) if (x, y) not in d}, PATTY_RAW[1])
        for (x, y) in [(6 + dx, 8 + dy), (9 + dx, 9 + dy), (10 + dx, 8 + dy)]: s.dot(x, y, PATTY_RAW[4])

def tray(s):
    t = Sprite.ellipse(8, 11.0, 7.4, 3.8)
    s.paint(t, TIN, "flat", lo=2, hi=2)
    s.put({p for p in t if p[1] >= 13}, TIN[1]); s.put({p for p in t if (p[0], p[1] + 1) not in t}, TIN[0])
    s.put(Sprite.ellipse(8, 10.6, 6.0, 2.6), TIN[3]); s.put({p for p in Sprite.ellipse(8, 10.6, 6.0, 2.6) if p[1] <= 8}, TIN[2])

@item
def coated_chicken(s):
    tray(s)
    for (cx, cy) in [(5.5, 9.0), (10.2, 8.4), (8, 10.8)]:
        s.paint(Sprite.ellipse(cx, cy, 2.9, 2.2), COAT, "sphere", lo=1, hi=4)
        s.dot(int(cx) - 1, int(cy) - 1, COAT[4]); s.dot(int(cx) + 1, int(cy) + 1, H("e0c890"))
    s.put(Sprite.rect(12, 4, 12, 6), H("f2ece0")); s.put(Sprite.rect(12, 3, 13, 3), H("ffffff"))   # 닭다리 뼈 끝

@item
def coated_pork(s):
    tray(s)
    for (x, y) in [(3, 7), (8, 7), (5, 10)]:
        p = Sprite.ellipse(x + 2.6, y + 1.2, 3.0, 1.6); s.paint(p, COAT, "sphere", lo=1, hi=4)
        s.dot(x + 1, y + 1, COAT[4]); s.dot(x + 3, y + 2, H("e8c8c0"))

# ───────────────────────────────────────────── 불로 만든 중간 재료
@item
def mala_broth(s):
    bowl_soup(s, "white", MALA)
    for (x, y) in [(4, 6), (8, 5), (11, 7), (6, 7), (10, 5)]: s.dot(x, y, H("ff7a3a"))
    s.dot(7, 6, H("ffd070")); s.dot(12, 6, LEAF[3]); s.dot(5, 5, H("2a1a0a"))

@item
def fried_chunjang(s):
    bowl_soup(s, "white", CHUN)
    m = Sprite.ellipse(8, 6.4, 3.6, 1.8); s.paint(m, CHUN, "sphere", lo=1, hi=4, bias=0.1)
    s.dot(6, 6, CHUN[4]); s.dot(9, 5, CHUN[4])

@item
def jjajang_sauce(s):
    bowl_soup(s, "white", JJAJANG)
    for (x, y) in [(5, 6), (9, 7), (11, 5)]: s.dot(x, y, H("e8d8a8"))                               # 양파
    for (x, y) in [(7, 5), (4, 7), (10, 6)]: chunk(s, x, y, R("1a0c06", "2e180c", "4a2a16", "62401e", "7a5430"), 1, 1)
    s.dot(6, 6, JJAJANG[4])

@item
def tomato_sauce(s):
    body = Sprite.rect(4, 5, 11, 13) | Sprite.rect(5, 14, 10, 14)
    s.paint(body, TSAUCE, "cyl", lo=1, hi=4)
    s.put(Sprite.rect(4, 8, 11, 11), H("f4ead2")); s.put(Sprite.rect(4, 8, 11, 8), H("ffffff")); s.put(Sprite.rect(4, 11, 11, 11), H("c8b890"))
    s.paint(Sprite.ellipse(7.5, 9.8, 1.6, 1.2), TOMATO, "sphere", lo=2, hi=4); s.dot(7, 8, LEAF[3])
    lid = Sprite.rect(4, 2, 11, 4); s.paint(lid, R("6a4a10", "9a7a1c", "c8a040", "e0c060", "f6e090"), "cyl", lo=1, hi=4)
    for y in range(5, 13): s.dot(5, y, TSAUCE[4]) if y not in (8, 9, 10, 11) else None

@item
def grilled_patty(s):
    plate(s)
    d = Sprite.ellipse(8, 9.0, 5.2, 2.6); s.paint(d, PATTY, "flat", lo=3, hi=3)
    s.put({(x, y) for (x, y) in Sprite.ellipse(8, 10.2, 5.2, 2.4) if (x, y) not in d}, PATTY[1])
    for x in (5, 8, 11): s.dot(x, 8, PATTY[0]); s.dot(x + 1, 9, PATTY[0])                            # 석쇠 자국
    s.dot(6, 7, PATTY[4])

@item
def boiled_pasta(s):
    plate(s)
    n = Sprite.ellipse(8, 8.4, 4.8, 3.2); s.paint(n, PASTA, "sphere", lo=1, hi=4)
    for (x, y) in [(5, 8), (7, 7), (9, 9), (10, 7), (6, 10), (8, 6)]: s.dot(x, y, PASTA[1])
    s.dot(6, 6, PASTA[4])

# ───────────────────────────────────────────── 완성 요리
@item
def mala_tang(s):
    bowl_soup(s, "white", MALA)
    chunk(s, 3, 6, TOFU, 2, 2); chunk(s, 9, 7, TOFU, 2, 2)                                           # 두부
    for (x, y) in [(6, 5), (7, 5), (8, 6)]: s.dot(x, y, LEAF[3])                                     # 청경채
    s.dot(6, 6, LEAF[2]); chunk(s, 11, 5, MEAT, 2, 1)
    for (x, y) in [(5, 8), (7, 7), (9, 6)]: s.dot(x, y, GLASS[2])                                    # 당면
    s.dot(12, 7, H("ff7a3a")); s.dot(4, 5, H("ffd070"))

@item
def mala_xiang_guo(s):
    plate(s)
    heap = Sprite.ellipse(8, 8.2, 5.4, 3.6); s.paint(heap, MALA, "sphere", lo=1, hi=4)
    for (x, y, c) in [(5, 7, LEAF[3]), (6, 6, LEAF[4]), (10, 6, LEAF[3]), (8, 9, GLASS[2]), (9, 8, GLASS[3]), (11, 8, MEAT[3]), (7, 8, POTATO[3])]:
        s.dot(x, y, c)
    for (x, y) in [(4, 9), (12, 7)]: s.dot(x, y, H("3a0a04")); s.dot(x + 1, y, H("d8201a"))        # 마른 고추

@item
def guo_bao_rou(s):
    plate(s)
    for (x, y) in [(3, 8), (8, 7), (5, 10), (9, 10)]:
        sl = Sprite.ellipse(x + 2.5, y + 1, 3.0, 1.5); s.paint(sl, GLAZE, "sphere", lo=1, hi=4)
        s.dot(x + 1, y, GLAZE[4])
    for (x, y) in [(12, 7), (13, 8)]: s.dot(x, y, CARROT[3])                                         # 채 썬 당근
    s.dot(2, 10, LEAF[3])

@item
def jjajangmyeon(s):
    bowl_soup(s, "white", PASTA, 7.8)
    for (x, y) in [(3, 7), (4, 8), (12, 7), (11, 8), (13, 8)]: s.dot(x, y, PASTA[1])
    m = Sprite.ellipse(8, 6.2, 4.4, 2.4); s.paint(m, JJAJANG, "sphere", lo=1, hi=4, bias=0.05)
    for (x, y) in [(6, 5), (9, 6)]: s.dot(x, y, H("e8d8a8"))
    for i in range(4): s.dot(7 + i, 3 + (i % 2), CUCUMBER[3]); s.dot(7 + i, 4 + (i % 2), CUCUMBER[1])   # 오이채

@item
def hamburger(s):
    s.paint(Sprite.rect(2, 12, 13, 13) | Sprite.rect(3, 14, 12, 14), BUN, "cyl", lo=1, hi=3)        # 아래 빵
    lt = Sprite.rect(1, 11, 14, 11); s.put(lt, LETTUCE[3])
    for x in (1, 4, 7, 10, 13): s.dot(x, 12, LETTUCE[2])
    p = Sprite.rect(2, 9, 13, 10); s.paint(p, PATTY, "cyl", lo=1, hi=3)
    ch = Sprite.rect(2, 8, 13, 8) | {(3, 9), (9, 9), (12, 9)}; s.put(ch, CHEESE[3]); s.dot(9, 10, CHEESE[2])
    s.put(Sprite.rect(3, 7, 12, 7), TOMATO[2]); s.dot(4, 7, TOMATO[4])
    top = Sprite.ellipse(8, 5.6, 6.4, 4.2) - Sprite.rect(0, 7, 15, 15)
    s.paint(top, BUN, "sphere", lo=1, hi=4, bias=0.08)
    for (x, y) in [(5, 3), (8, 2), (10, 4), (7, 4), (11, 2)]: s.dot(x, y, H("fff4d8"))

@item
def pizza(s):
    base = Sprite.ellipse(8, 9.2, 7.2, 4.4)
    s.paint(base, CRUST, "flat", lo=2, hi=2)
    s.put({(x, y) for (x, y) in base if y >= 12}, CRUST[1]); s.put({(x, y) for (x, y) in base if (x, y + 1) not in base}, CRUST[0])
    top = Sprite.ellipse(8, 8.6, 6.0, 3.4)
    s.paint(top, CHEESE, "sphere", edge=False, lo=2, hi=4)
    s.put({p for p in top if (p[0], p[1] - 1) not in top}, CRUST[3])
    for (x, y) in [(4, 8), (8, 6), (11, 7), (6, 10), (10, 10), (13, 9)]:                           # 소시지
        s.dot(x, y, SAUS[2]); s.dot(x + 1, y, SAUS[3]); s.dot(x, y + 1, SAUS[1])
    for (x, y) in [(7, 8), (11, 9), (5, 7)]: s.dot(x, y, LEAF[3])
    for (x, y) in [(9, 9), (6, 9)]: s.dot(x, y, H("8a6a4a"))
    for (x0, y0, x1, y1) in [(8, 9, 8, 12), (8, 9, 3, 7), (8, 9, 13, 7)]:                           # 자른 금
        n = max(abs(x1 - x0), abs(y1 - y0))
        for k in range(n + 1):
            x, y = round(x0 + (x1 - x0) * k / n), round(y0 + (y1 - y0) * k / n)
            if (x, y) in top: s.dot(x, y, CHEESE[1])

@item
def fried_chicken(s):
    BOX = R("6a0e0a", "a01a14", "c8281e", "e04a3a", "f07a6a")
    box = Sprite.rows({y: (3 + (y - 7) // 4, 12 - (y - 7) // 4) for y in range(7, 15)})
    s.paint(box, PAPER, "cyl", lo=2, hi=4)
    for x in (4, 7, 10): s.put({(xx, y) for (xx, y) in box if xx in (x, x + 1)}, BOX[2])         # 줄무늬
    s.put({(x, 14) for x in range(4, 12)}, BOX[0])
    for (cx, cy, r) in [(5, 5.5, 2.4), (9, 4.8, 2.6), (12, 6, 2.0), (7.5, 7, 2.2)]:
        s.paint(Sprite.ellipse(cx, cy, r, r * 0.85), FRIED, "sphere", lo=1, hi=4)
    s.dot(8, 4, FRIED[4]); s.dot(5, 4, FRIED[4])
    s.put(Sprite.rect(11, 1, 11, 3), H("f2ece0")); s.dot(12, 1, H("ffffff"))                       # 닭다리 뼈

@item
def kimchi_jjigae(s):
    bowl_soup(s, "clay", REDSOUP)
    chunk(s, 3, 6, TOFU, 2, 2); chunk(s, 10, 7, TOFU, 2, 2)
    for (x, y) in [(6, 5), (7, 6), (8, 5)]: s.dot(x, y, KIMCHI[3])
    s.dot(7, 7, H("f6e8c8")); chunk(s, 12, 5, SPAM, 1, 1)
    for (x, y) in [(9, 6), (5, 8), (12, 8)]: s.dot(x, y, LEAF[3])                                    # 대파

@item
def takoyaki(s):
    boat = Sprite.rows({11: (1, 14), 12: (2, 13), 13: (3, 12)})
    s.paint(boat, BOARD, "flat", lo=2, hi=3); s.put(Sprite.rect(1, 11, 14, 11), BOARD[4]); s.put(Sprite.rect(3, 13, 12, 13), BOARD[0])
    for (cx, cy) in [(4.5, 9.4), (8, 9.6), (11.5, 9.4), (6.2, 7.4), (9.8, 7.4)]:
        b = Sprite.ellipse(cx, cy, 2.2, 2.0); s.paint(b, R("4a2410", "6a3818", "8a4e22", "b8782e", "e0a050"), "sphere", lo=1, hi=4)
    for x in range(3, 13): s.dot(x, 8 + (x % 2), H("fff8e0")) if x % 3 else None                    # 마요
    for (x, y) in [(5, 7), (9, 6), (11, 9), (7, 9)]: s.dot(x, y, H("e8b8a0"))                       # 가쓰오부시
    for (x, y) in [(6, 9), (10, 8), (4, 8)]: s.dot(x, y, LEAF[3])                                    # 파래
    s.put(Sprite.rect(13, 3, 13, 9), H("e8d8b0")); s.dot(13, 2, H("f6ecd0"))                         # 이쑤시개

@item
def tomato_pasta(s):
    plate(s)
    n = Sprite.ellipse(8, 8.4, 4.8, 3.2); s.paint(n, PASTA, "sphere", lo=1, hi=4)
    sc = Sprite.ellipse(8, 7.8, 3.0, 1.8); s.paint(sc, TSAUCE, "sphere", edge=False, lo=2, hi=4)
    for (x, y) in [(4, 9), (11, 9), (6, 10), (10, 10)]: s.dot(x, y, PASTA[1])
    s.dot(7, 6, LEAF[3]); s.dot(8, 6, LEAF[4]); s.dot(9, 7, H("f6f0d8"))

# ───────────────────────────────────────────── 놓는 요리에서 덜어 낸 한 조각
@item
def pizza_slice(s):
    tri = Sprite.poly([(2, 13.5), (14, 13.5), (8, 2)])
    s.paint(tri, CHEESE, "sphere", edge=False, lo=2, hi=4)
    s.put({(x, y) for (x, y) in tri if y >= 12}, CRUST[2]); s.put({(x, 13) for x in range(16) if (x, 13) in tri}, CRUST[1])
    s.put({(x, y) for (x, y) in tri if (x - 1, y) not in tri or (x + 1, y) not in tri}, CRUST[3])
    for (x, y) in [(7, 7), (9, 9), (6, 10), (10, 11)]: s.dot(x, y, SAUS[2]); s.dot(x + 1, y, SAUS[3])
    s.dot(8, 5, LEAF[3]); s.dot(8, 12, CHEESE[4])
    for y in (14, 15): s.dot(8, y, CHEESE[3])                                                         # 늘어난 치즈

@item
def fried_chicken_piece(s):
    meat = Sprite.ellipse(6.6, 9.4, 4.6, 4.2)
    s.paint(meat, FRIED, "sphere", lo=1, hi=4)
    for (x, y) in [(5, 7), (7, 10), (4, 10), (8, 8)]: s.dot(x, y, FRIED[4])
    for (x, y) in [(6, 11), (9, 10)]: s.dot(x, y, FRIED[1])
    for i in range(4): s.dot(10 + i, 6 - i, H("f2ece0")); s.dot(11 + i, 6 - i, H("cfc6b0"))          # 뼈
    s.put(Sprite.rect(13, 1, 14, 2), H("ffffff")); s.dot(15, 1, H("e8e0d0"))

@item
def guo_bao_rou_piece(s):
    sl = Sprite.ellipse(8, 9, 6.4, 3.4); s.paint(sl, GLAZE, "sphere", lo=1, hi=4)
    for (x, y) in [(5, 7), (9, 7), (11, 9)]: s.dot(x, y, GLAZE[4])
    for (x, y) in [(7, 10), (10, 11)]: s.dot(x, y, GLAZE[1])
    s.dot(12, 6, CARROT[3]); s.dot(13, 7, CARROT[3])

if __name__ == "__main__":
    names = sys.argv[1:] or list(W)
    Z, cols = 10, 7
    sheet = Image.new("RGBA", (cols * (16 * Z + 12), ((len(names) + cols - 1) // cols) * (16 * Z + 12)), (139, 139, 139, 255))
    small = Image.new("RGBA", (len(names) * 20 + 8, 28), (139, 139, 139, 255))
    for i, n in enumerate(names):
        sp = Sprite(); W[n](sp); im = sp.image(); im.save(f"{OUT}/{n}.png")
        b = im.resize((16 * Z, 16 * Z), Image.NEAREST); x, y = (i % cols) * (16 * Z + 12) + 6, (i // cols) * (16 * Z + 12) + 6
        sheet.paste(b, (x, y), b); small.paste(im, (4 + i * 20, 6), im)
    sheet.save("/tmp/sprites_world.png"); small.resize((small.width * 3, small.height * 3), Image.NEAREST).save("/tmp/sprites_world_1x.png")
    print(len(names), "sprites")

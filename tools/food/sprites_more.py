"""12/7 추가 음식 27종 — 통조림·음료·샌드위치·김밥·빵·생선 요리. Farmer's Delight 느낌 16×16 (sprites.py 규칙·도구 그대로).
 검은 테두리 없음 · 빛 왼쪽 위 · 재질마다 5단 램프 · 실제 상표·글씨 없음 (가짜 글씨 줄·그림만).
 python3 tools/food/sprites_more.py [이름...] → textures/item/<id>.png, /tmp/sprites_more.png (10배) + /tmp/sprites_more_1x.png"""
import sys, math
sys.path.insert(0, "/home/claude/encroach/tools/food")
from sprites import *
from PIL import Image

M = {}
def item(fn): M[fn.__name__] = fn; return fn

# ── 램프
TOMATO = R("5a0e08", "8a1a10", "c8301e", "e8503a", "ff8a70")
LEAF = R("1a4a16", "2a6a22", "3f8a2e", "62ae44", "8ed068")
LETTUCE = R("3a6a1e", "5a8e2e", "8ab84a", "b0d878", "d8f0a8")
CHEESE = R("8a5a08", "c08a18", "f0b830", "f8d050", "fff0a0")
FRIED = R("6a3a08", "9a5a14", "c8822a", "e0a448", "f4c878")
TOAST = R("5a300c", "8a4e18", "c07a2a", "dc9c44", "f0c070")
NORI = R("0a120e", "14201a", "1e2e26", "2a3c32", "3a4e42")
SALMON = R("8a2a10", "c04a22", "e8703a", "f49060", "ffc0a0")
SAUCE = R("3a0e04", "5a1a08", "8a2e10", "aa4420", "c8643a")
JERKY = R("2a0c06", "44160c", "642414", "823420", "a04a30")
GOLD = R("6a4a08", "9a7010", "c89a20", "e8c040", "fae890")
GREENTEA = R("123a1a", "1e5a28", "2e7a3a", "4ea050", "84c878")
AMBER = R("3a1a04", "6a3208", "a0560e", "c8801e", "eab050")
CLEAR = R("7a8a90", "a8b8be", "cfdde2", "e8f2f4", "ffffff")
COLA = R("140604", "24100a", "3a1a10", "52281a", "6a3a28")
MILK = R("9aa2a6", "c6cdd0", "e6eaec", "f4f6f7", "ffffff")
NAVY = R("0a1428", "122040", "1c3060", "2a4880", "4466a8")
DGRAY = R("101214", "1c1f22", "2c3034", "3e4448", "565e64")
BROWNL = R("3a1808", "5a2a10", "7a3c1a", "9a5428", "b8703a")
CREAM = R("8a7a58", "b8a880", "e0d2a8", "f0e6c8", "fff8e6")
DGREEN = R("0c2414", "163a20", "22522e", "346e40", "4e8e58")
HERRING = R("1a2e3e", "2a4458", "3e6078", "5a82a0", "86aac4")
BREADY = R("7a4a14", "a8681e", "d08e34", "e8ae54", "f8d080")
SOBORO = R("6a3a0c", "9a5a18", "c8842c", "e2a650", "f6cc80")

def can_body(s, x0, x1, y0, y1, label, lid=TIN, tab=False):
    can(s, x0, x1, y0, y1, label, lid_ramp=lid, tab=tab)

def drops(s, pts):
    """찬 캔 겉의 물방울 (시원함)"""
    for (x, y) in pts: s.dot(x, y, H("e8f6ff")); s.dot(x, y + 1, H("a8d0e8"))

# ───────────────────────────────────────────── 통조림 · 포장
@item
def canned_tomato_soup(s):
    TS = R("5a1a06", "8a2c0c", "c04a18", "dc6a2e", "f29a5a")
    can(s, 3, 12, 2, 14, TS, band=(4, 1, H("3a7a2a")))
    s.put(Sprite.rect(3, 12, 12, 12), H("3a7a2a"))
    t = Sprite.ellipse(7.5, 8.6, 2.6, 2.3); s.paint(t, TOMATO, "sphere", lo=1, hi=4)          # 토마토 한 알
    s.dot(6, 7, TOMATO[4]); s.put({(7, 6), (8, 6)}, LEAF[3]); s.dot(9, 5, LEAF[2]); s.dot(6, 6, LEAF[2])
    s.put(Sprite.rect(5, 11, 10, 11), H("fbe0c0"))                                            # 가짜 글씨 한 줄
@item
def canned_beef_stew(s):
    can(s, 3, 12, 2, 14, BROWNL, band=(11, 2, H("e8c25a")))
    s.put(Sprite.ellipse(7.5, 8.2, 3.4, 1.7), H("efe6d2"))                                    # 접시
    s.put(Sprite.ellipse(7.5, 7.7, 2.7, 1.0), BROTH[2])
    for (x, y, r) in [(6, 7, MEAT), (8, 7, CARROT), (9, 8, POTATO), (7, 8, MEAT)]: s.dot(x, y, r[3])
    s.put(Sprite.rect(5, 4, 10, 4), H("f2d8a8"))
@item
def canned_herring(s):
    """납작한 둥근 사각 깡통 (위에서 비스듬히) — 따개 고리 + 뚜껑에 물고기 그림 종이"""
    top = Sprite.rows({4: (3, 12), 5: (2, 13), 6: (1, 14), 7: (1, 14), 8: (1, 14), 9: (1, 14), 10: (2, 13)})
    s.paint(top, HERRING, "flat", lo=3, hi=3)
    s.put({(x, y) for (x, y) in top if (x, y - 1) not in top}, HERRING[4])
    s.put({(x, y) for (x, y) in top if (x + 1, y) not in top}, HERRING[1])
    side = Sprite.rows({11: (2, 13), 12: (3, 12)}); s.paint(side, TIN, "cyl", lo=1, hi=4)
    s.put(Sprite.rows({12: (3, 12)}), TIN[0]); s.dot(1, 10, TIN[2]); s.dot(14, 10, TIN[1])
    fish = Sprite.ellipse(7.0, 7.6, 3.6, 1.4); s.paint(fish, R("8a96a0", "aab6c0", "ccd6de", "e2eaf0", "ffffff"), "sphere", lo=2, hi=4)
    for i, y in enumerate((6, 7, 8, 9)): s.dot(11 + (i in (0, 3)), y, H("ccd6de"))                # 꼬리
    s.dot(5, 7, H("102030")); s.put({(4, 5), (5, 5), (6, 5)}, H("f2c14e"))
    s.put(Sprite.rect(4, 9, 9, 9), H("bcd6ec"))
    ring = Sprite.ellipse(13.3, 4.0, 1.8, 1.3) - {(13, 4)}; s.put(ring, TIN[3]); s.dot(14, 4, TIN[1]); s.dot(12, 5, TIN[2])
@item
def canned_duck_pate(s):
    """작고 넓적한 원형 깡통 — 진녹색 라벨 + 금색 띠 + 오리 실루엣"""
    can(s, 2, 13, 5, 13, DGREEN, lid_ramp=GOLD, band=(10, 1, GOLD[3]))
    duck = {(6, 8), (7, 8), (8, 8), (9, 8), (7, 9), (8, 9), (9, 9), (10, 7), (10, 8), (11, 7)}
    s.put(duck, H("f0e2b0")); s.dot(12, 7, H("e8a040")); s.dot(10, 6, H("f0e2b0"))
    s.dot(5, 7, H("f0e2b0"))
@item
def beef_jerky(s):
    bag(s, 3, 12, 1, 14, JERKY, crimp=R("2a0c06", "44160c", "642414", "823420", "a04a30"), puff=1)
    s.put(Sprite.rect(3, 3, 12, 4), H("e8c25a")); s.put(Sprite.rect(5, 3, 10, 3), H("fff0c0"))
    win = Sprite.rect(4, 7, 11, 12); s.put(win, H("d8cab8"))                                   # 투명 창
    for (x0, y0, L) in [(4, 8, 7), (5, 10, 6), (4, 12, 5)]:
        for i in range(L): s.dot(x0 + i, y0 - (i // 3), R("3a1208", "5a1e10", "7a2e1a", "9a4028", "b85a3a")[2 + (i % 2)])
    s.dot(10, 8, H("ffffff")); s.dot(11, 9, H("ffffff"))

# ───────────────────────────────────────────── 음료
@item
def canned_green_tea(s):
    can(s, 5, 10, 1, 14, GREENTEA, tab=True)
    s.put(Sprite.rect(5, 9, 10, 10), H("f2f0e0")); s.dot(10, 9, H("c8c6b6")); s.dot(10, 10, H("c8c6b6"))
    lf = {(7, 5), (8, 5), (7, 6), (8, 6), (8, 4), (6, 6), (7, 7)}; s.put(lf, LEAF[4]); s.dot(9, 3, LEAF[3]); s.dot(6, 7, LEAF[2])
    drops(s, [(6, 11), (9, 12), (6, 4)])
@item
def hot_rod(s):
    """핫 로드 — 오리지널 디자인 (진남색 캔 + 주황 불꽃 줄무늬 + 은색 번개)"""
    can(s, 5, 10, 1, 14, NAVY, tab=True)
    for (x, y) in [(5, 12), (6, 11), (7, 10), (8, 9), (9, 8), (10, 7), (5, 11), (6, 10), (7, 9), (8, 8), (9, 7), (10, 6)]:
        s.dot(x, y, H("f2782a") if (x + y) % 2 else H("ffb040"))
    for (x, y) in [(8, 3), (7, 4), (8, 5), (7, 6)]: s.dot(x, y, H("e8eef2"))
@item
def cola(s):
    """콜라 — 투명 페트병 속 검은 탄산 + 빨간 뚜껑 + 은회색 라벨 (상표 없음)"""
    bottle(s, COLA, REDL, R("5a646c", "8a949c", "b8c2c8", "d6dee2", "f2f6f8"))
    s.put(Sprite.rect(5, 10, 10, 10), REDL[3]); s.dot(11, 10, REDL[1])
    for (x, y) in [(6, 7), (9, 8), (7, 13)]: s.dot(x, y, H("8a5a40"))                         # 거품
    s.dot(5, 7, H("c8b0a0"))
@item
def milk_carton(s):
    """우유 — 삼각 지붕 종이팩 (흰색 + 파란 띠 + 물방울 그림)"""
    roof = Sprite.poly([(3.5, 6), (8, 1.5), (12.5, 6)])
    s.paint(roof, MILK, "flat", lo=3, hi=3)
    s.put({(x, y) for (x, y) in roof if x >= 8}, MILK[2])
    s.put(Sprite.rect(7, 0, 8, 1), MILK[2]); s.dot(8, 1, MILK[1])
    front = Sprite.rect(3, 6, 8, 14); side = Sprite.rect(9, 6, 12, 14)
    s.paint(front, MILK, "flat", lo=3, hi=3); s.paint(side, MILK, "flat", lo=2, hi=2)
    s.put(Sprite.rect(3, 10, 8, 12), BLUE[3]); s.put(Sprite.rect(9, 10, 12, 12), BLUE[2])
    s.put({(5, 7), (5, 8), (4, 8), (6, 8)}, BLUE[3]); s.dot(5, 6, BLUE[2]); s.dot(4, 8, BLUE[2])   # 우유 방울 (물방울 모양)
    s.put(Sprite.rect(3, 14, 12, 14), MILK[1]); s.put({(12, y) for y in range(6, 15)}, MILK[1])
    s.put({(x, 6) for x in range(3, 13)}, MILK[2])
@item
def vodka(s):
    """보드카 — 길쭉한 투명 유리병 + 흰 라벨 + 은색 뚜껑"""
    neck = Sprite.rect(7, 2, 8, 5); body = Sprite.rect(5, 6, 10, 14) - {(5, 14), (10, 14)}
    s.paint(neck, CLEAR, "cyl", lo=1, hi=4); s.paint(body, CLEAR, "cyl", lo=1, hi=4)
    s.paint(Sprite.rect(7, 0, 8, 1), TIN, "cyl", lo=1, hi=4)
    s.put(Sprite.rect(5, 9, 10, 12), H("f6f4ee")); s.put(Sprite.rect(5, 9, 10, 9), H("c8301e")); s.dot(10, 10, H("c8c4b8")); s.dot(10, 11, H("c8c4b8"))
    s.put(Sprite.rect(6, 11, 9, 11), H("8a8a90"))
    for y in range(6, 14): s.dot(6, y, H("ffffff")) if y not in (9, 10, 11, 12) else None
    for k, c in list(s.px.items()):
        if c in CLEAR: s.px[k] = c[:3] + (190,)
@item
def whiskey(s):
    """위스키 — 넓적한 호박색 유리병 + 검은 라벨 + 나무 마개"""
    neck = Sprite.rect(7, 3, 8, 5); sh = Sprite.rows({6: (5, 10)})
    body = Sprite.rect(3, 7, 12, 14) - {(3, 14), (12, 14)}
    for p in (neck, sh, body): s.paint(p, AMBER, "cyl", lo=1, hi=4)
    s.paint(Sprite.rect(6, 1, 9, 2), WOOD, "cyl", lo=1, hi=4)
    s.put(Sprite.rect(4, 9, 11, 12), H("1a1a1c")); s.put(Sprite.rect(5, 10, 10, 10), H("e8d8a8")); s.put(Sprite.rect(6, 11, 9, 11), H("a08850"))
    for y in range(7, 14): s.dot(4, y, AMBER[4]) if y < 9 or y > 12 else None
@item
def canned_beer(s):
    """캔 맥주 — 금색 캔 + 흰 띠 + 보리 이삭 (상표 없음)"""
    can(s, 4, 11, 2, 14, GOLD, tab=True)
    s.put(Sprite.rect(4, 8, 11, 10), H("f6f2ea")); s.dot(11, 8, H("d0ccc0")); s.dot(11, 9, H("d0ccc0")); s.dot(11, 10, H("d0ccc0"))
    for (x, y) in [(7, 4), (8, 4), (7, 5), (8, 5), (7, 6), (8, 6)]: s.dot(x, y, H("fff0b0") if (x + y) % 2 else H("b88a1a"))
    s.dot(7, 7, H("8a6a10")); s.put(Sprite.rect(6, 9, 9, 9), H("c8a030"))
    drops(s, [(5, 12), (10, 5)])

# ───────────────────────────────────────────── 샌드위치 (삼각 두 쪽, 속 재료만 다르게)
def sandwich(s, layers, bread=CRUMB, crust=CRUST):
    """layers: 위에서부터 (색 램프, 줄 수) — 삼각 단면 가운데 줄에 그려 넣음"""
    for (ox, oy, fl) in [(1, 3, False), (6, 4, True)]:
        tri = Sprite.poly([(ox, oy + 10), (ox + 9, oy + 10), (ox + (9 if fl else 0), oy)])
        s.paint(tri, bread, "sphere", lo=1, hi=4, bias=0.1)
        s.put({(x, y) for (x, y) in tri if (x - 1, y) not in tri or (x + 1, y) not in tri}, crust[2])
        y = oy + 5
        for ramp, n in layers:
            for k in range(n):
                row = {(x, y) for x in range(16) if (x, y) in tri and (x - 1, y) in tri and (x + 1, y) in tri}
                s.put({p for p in row if p[0] % 2}, ramp[3]); s.put({p for p in row if not p[0] % 2}, ramp[2])
                y += 1
        s.put({(x, oy + 10) for x in range(16) if (x, oy + 9) in tri}, crust[1])
@item
def ham_sandwich(s): sandwich(s, [(LETTUCE, 1), (R("8a3a3a", "b85a5a", "e08a88", "f0aaa8", "ffd0d0"), 2)])
@item
def egg_sandwich(s): sandwich(s, [(YOLK, 1), (R("b0a070", "d8c890", "f6e8a8", "fbf2c8", "ffffff"), 2)])
@item
def cheese_sandwich(s):
    sandwich(s, [(CHEESE, 2)], bread=TOAST, crust=R("3a1a06", "5a2a0c", "7a4218", "9a5a28", "b8783a"))
    for (x, y) in [(3, 12), (9, 13), (10, 14)]: s.dot(x, y, CHEESE[3])                         # 흘러내린 치즈
@item
def blt_sandwich(s): sandwich(s, [(LETTUCE, 1), (TOMATO, 1), (R("4a1a10", "7a2e1a", "a8482a", "c86a48", "e8907a"), 1)])

# ───────────────────────────────────────────── 김밥 (도마 위 썬 조각 + 통 한 줄)
@item
def gimbap(s):
    board = Sprite.rows({12: (1, 14), 13: (0, 15), 14: (1, 14)}); BOARD = R("5a3418", "7a4a26", "9a6638", "b8824e", "d0a068")
    s.paint(board, BOARD, "flat", lo=3, hi=3); s.put(Sprite.rows({14: (1, 14)}), BOARD[1]); s.put(Sprite.rows({12: (1, 14)}), BOARD[4])
    for (cx, cy) in [(5.0, 6.0), (11.0, 6.0), (3.0, 10.0), (8.0, 10.0), (13.0, 10.0)]:            # 썬 김밥 다섯 조각 (뒤 2 · 앞 3)
        ring = Sprite.ellipse(cx, cy, 2.6, 2.5); s.put(ring, NORI[2])
        s.put({(x, y) for (x, y) in ring if (x + 1, y) not in ring or (x, y + 1) not in ring}, NORI[0])
        rice = Sprite.ellipse(cx, cy, 2.0, 1.9); s.put(rice, RICE[3])
        s.put({(x, y) for (x, y) in rice if (x - 1, y) not in rice or (x, y - 1) not in rice}, RICE[4])
        c, yy = int(cx - 0.5), int(cy - 0.5)
        s.dot(c, yy, YOLK[3]); s.dot(c + 1, yy, CARROT[3]); s.dot(c, yy + 1, GREEN[3]); s.dot(c + 1, yy + 1, SAUS[3])

# ───────────────────────────────────────────── 빵
@item
def toast(s):
    sl = Sprite.rows({2: (4, 11), 3: (3, 12)}) | Sprite.rect(2, 4, 13, 13) | Sprite.rows({14: (3, 12)})
    s.paint(sl, R("3a1a06", "5a2a0c", "7a4218", "9a5a28", "b8783a"), "flat", lo=2, hi=2)       # 겉 테두리 (구운 껍질)
    inner = Sprite.rows({3: (5, 10), 4: (4, 11)}) | Sprite.rect(3, 5, 12, 12) | Sprite.rows({13: (4, 11)})
    s.paint(inner, TOAST, "sphere", edge=False, lo=2, hi=4, bias=0.05)
    for (x, y) in [(5, 6), (9, 8), (7, 11), (11, 6), (4, 10)]: s.dot(x, y, TOAST[1])
    b = Sprite.rect(6, 7, 9, 9); s.paint(b, R("c8a030", "e8c850", "f8e078", "fff0a0", "fffadc"), "flat", lo=3, hi=3)   # 버터 한 조각
    s.dot(6, 7, H("fffadc")); s.dot(9, 9, H("d8b040")); s.dot(10, 10, H("f0d060"))
@item
def garlic_bread(s):
    for (x0, y0) in [(1, 7), (6, 4), (8, 9)]:
        sl = Sprite.ellipse(x0 + 3.5, y0 + 2.5, 3.6, 2.6)
        s.paint(sl, BREADY, "flat", lo=2, hi=2)
        top = Sprite.ellipse(x0 + 3.5, y0 + 2.2, 2.7, 1.8); s.paint(top, TOAST, "sphere", edge=False, lo=3, hi=4)
        for (dx, dy) in [(2, 1), (4, 2), (3, 3), (5, 1)]: s.dot(x0 + dx, y0 + dy, LEAF[3])
        s.dot(x0 + 3, y0 + 2, H("fff0a0"))
@item
def baguette(s):
    loaf = set()
    for i in range(12):
        x, y = 2 + i, 13 - i
        loaf |= Sprite.rect(x - 1, y - 1, x + 1, y + 1)
    loaf -= {(1, 14), (1, 13), (2, 14), (14, 1), (13, 1), (14, 2)}
    s.paint(loaf, CRUST, "flat", lo=3, hi=3)
    for i in range(12):
        x, y = 2 + i, 13 - i
        s.dot(x - 1, y - 1, CRUST[4]); s.dot(x, y - 1, CRUST[4]); s.dot(x + 1, y + 1, CRUST[1]); s.dot(x + 1, y, CRUST[2])
    for k in range(4):                                                                          # 칼집 (쿠프)
        x, y = 4 + k * 3, 11 - k * 3
        s.dot(x, y, CRUMB[3]); s.dot(x + 1, y - 1, CRUMB[2]); s.dot(x - 1, y, CRUMB[2])

@item
def croissant(s):
    body = set()
    for i, (cx, cy, rx, ry) in enumerate([(3.5, 10.5, 2.0, 1.8), (5.8, 8.6, 2.4, 2.4), (8, 7.6, 2.8, 3.0), (10.2, 8.6, 2.4, 2.4), (12.5, 10.5, 2.0, 1.8)]):
        seg = Sprite.ellipse(cx, cy, rx, ry); s.paint(seg, BREADY, "sphere", lo=1, hi=4, bias=0.05)
        for (x, y) in seg:
            if (x, y + 1) not in seg and y < cy + ry - 0.5: pass
        body |= seg
    for x in (5, 7, 9, 11): s.put({(x, y) for y in range(6, 12) if (x, y) in body and (x - 1, y) in body}, BREADY[1])   # 겹 자국
    s.dot(7, 5, BREADY[4]); s.dot(8, 5, BREADY[4]); s.dot(5, 7, BREADY[4])
@item
def soboro_bread(s):
    bun = Sprite.ellipse(8, 9.6, 6.2, 4.6); s.paint(bun, SOBORO, "sphere", lo=1, hi=4, bias=0.05)
    rr = __import__("random").Random(7)
    for (x, y) in bun:                                                                          # 울퉁불퉁 소보로
        if y < 12 and rr.random() < 0.45: s.dot(x, y, SOBORO[4] if rr.random() < 0.5 else SOBORO[2])
    s.put({(x, y) for (x, y) in bun if y >= 13}, SOBORO[1])

# ───────────────────────────────────────────── 생선 요리
def fish_shape(cx, cy, L=10, h=3.0):
    body = Sprite.ellipse(cx, cy, L / 2 - 1, h / 2)
    tail = Sprite.poly([(cx + L / 2 - 2, cy), (cx + L / 2 + 1, cy - 2), (cx + L / 2 + 1, cy + 2)])
    return body, tail
@item
def grilled_fish(s):
    plate(s)
    GF = R("3a2410", "6a4220", "9a6a38", "c09058", "e0b880")
    body, tail = fish_shape(7.5, 10.0, 11, 3.6)
    s.paint(body, GF, "sphere", lo=1, hi=4); s.paint(tail, GF, "flat", lo=1, hi=1)
    for x in (5, 8, 11): s.dot(x, 9, GF[0]); s.dot(x - 1, 10, GF[0])                              # 석쇠 자국
    s.dot(3, 9, H("f6f0e0")); s.dot(3, 10, H("1a1a1a"))
    s.dot(12, 13, LEAF[3]); s.dot(13, 12, LEAF[2]); s.dot(2, 12, YOLK[4])
@item
def fish_cutlet(s):
    plate(s)
    for (cx, cy) in [(5.5, 9.6), (9.5, 10.6)]:
        c = Sprite.ellipse(cx, cy, 3.4, 2.2); s.paint(c, FRIED, "sphere", lo=1, hi=4)
        for (dx, dy) in [(-1, -1), (1, 0), (0, 1)]: s.dot(int(cx) + dx, int(cy) + dy, FRIED[4])
    s.put({(9, 9), (10, 9), (11, 9), (8, 10)}, SAUCE[2])                                       # 소스 한 줄
    s.put({(12, 12), (13, 12), (12, 13)}, LETTUCE[3])
@item
def braised_fish(s):
    bowl(s, CLAY); soup(s, SAUCE, 7.8)
    for (x, y) in [(3, 6), (9, 6)]:
        chunk(s, x, y, R("a89070", "d0bca0", "ece0cc", "f6f0e6", "ffffff"), 3, 2)
        s.dot(x, y, H("6a5a50"))                                                                 # 껍질
    s.put({(7, 7), (8, 7)}, R("c8b8a0", "e0d4c0", "f0e8d8", "f8f4ec", "ffffff")[3])              # 무
    s.dot(6, 6, LEAF[3]); s.dot(12, 7, LEAF[3]); s.dot(11, 8, H("e85a3a"))
@item
def fish_and_chips(s):
    tray = Sprite.rows({10: (1, 14), 11: (1, 14), 12: (2, 13), 13: (2, 13), 14: (3, 12)})
    s.paint(tray, R("6a6458", "a8a090", "d8d0c0", "ece6d8", "ffffff"), "flat", lo=3, hi=3)      # 종이 그릇
    s.put(Sprite.rows({13: (2, 13), 14: (3, 12)}), H("c8302a")); s.put({(x, 13) for x in range(2, 14, 2)}, H("f6f2ea"))
    for (x, y) in [(2, 7), (3, 6), (4, 8), (12, 6), (13, 8), (11, 7)]:                            # 감자튀김
        s.put({(x, y), (x, y + 1), (x, y + 2)}, H("f2c84a")); s.dot(x, y, H("fff0a0"))
    f = Sprite.ellipse(7.5, 8.2, 4.6, 2.4); s.paint(f, FRIED, "sphere", lo=1, hi=4)
    for (x, y) in [(5, 7), (8, 8), (10, 7), (6, 9)]: s.dot(x, y, FRIED[4])
@item
def salmon_sushi(s):
    board = Sprite.rows({11: (1, 14), 12: (0, 15), 13: (0, 15), 14: (1, 14)})
    s.paint(board, R("5a3418", "7a4a26", "9a6638", "b8824e", "d0a068"), "flat", lo=3, hi=3)
    s.put(Sprite.rows({14: (1, 14)}), H("5a3418")); s.put({(1, 15), (14, 15)}, H("3a2010"))   # 게타 다리
    for x0 in (2, 8):
        rice = Sprite.rect(x0, 8, x0 + 5, 10) - {(x0, 10), (x0 + 5, 10)}; s.paint(rice, RICE, "sphere", lo=1, hi=4)
        fish = Sprite.rect(x0 - 0, 6, x0 + 5, 7) | Sprite.rect(x0 + 1, 5, x0 + 4, 5)
        s.paint(fish, SALMON, "sphere", lo=1, hi=4)
        for k in (1, 3, 5): s.dot(x0 + k, 6 + (k % 2 == 1), H("ffe0d0"))                        # 흰 지방 줄
    s.dot(14, 10, R("5a8a2a", "7ab03a", "9ad050", "b8e870", "d8ff98")[2]); s.dot(14, 9, H("8ac040"))   # 와사비

if __name__ == "__main__":
    names = sys.argv[1:] or list(M)
    Z, cols = 10, 7
    sheet = Image.new("RGBA", (cols * (16 * Z + 12), ((len(names) + cols - 1) // cols) * (16 * Z + 12)), (139, 139, 139, 255))
    small = Image.new("RGBA", (min(len(names), 14) * 20 + 8, ((len(names) + 13) // 14) * 22 + 6), (139, 139, 139, 255))
    for i, n in enumerate(names):
        sp = Sprite(); M[n](sp); im = sp.image(); im.save(f"{OUT}/{n}.png")
        b = im.resize((16 * Z, 16 * Z), Image.NEAREST); x, y = (i % cols) * (16 * Z + 12) + 6, (i // cols) * (16 * Z + 12) + 6
        sheet.paste(b, (x, y), b); small.paste(im, (4 + (i % 14) * 20, 4 + (i // 14) * 22), im)
    sheet.save("/tmp/sprites_more.png"); small.resize((small.width * 4, small.height * 4), Image.NEAREST).save("/tmp/sprites_more_1x.png")
    print(len(names), "sprites")

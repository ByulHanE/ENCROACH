"""세계 요리 10종 + 재료·중간 재료 3D 모델 (hq.py / hq_items.py 도구 사용). python3 tools/food/hq_world.py [이름...]
재료 39종: 양념·건면(포장) · 신선 재료 · 손질한 재료 · 불로 만든 중간 재료 · 완성 요리"""
import sys, math, random
sys.path.insert(0, "/home/claude/encroach/tools/food")
from hq import *
from hq_items import std, pouch_layout, pouch, crimp_tile, sack, bowl_dish, plate_dish, tile, noodles, PANELS

ALL = {}
def reg(fn): ALL[fn.__name__] = fn; return fn

# ───────────────────────────────────────────── 공용 모양
def ball(m, cx, cz, R, y0, H, side, top=None, bot=None, N=10, flat=0.92, cap=None):
    """구(아래가 조금 납작) = 16각 기둥 N단. side 는 ('tile', 키) 또는 띠 키.
    cap: 단과 단 사이 턱(위·아래 면)에 붙일 ('tile', 키) — 없으면 side 가 tile 일 때 그것"""
    if cap is None and isinstance(side, tuple): cap = side
    rs = []
    for i in range(N):
        a, b = i * H / N, (i + 1) * H / N
        t = ((a + b) / 2 - H * 0.47) / (H * 0.53)
        rs.append(max(0.35, R * math.sqrt(max(0.0, 1 - t * t)) * (flat if t < 0 else 1.0)))
    for i in range(N):
        a, b = i * H / N, (i + 1) * H / N
        up = top if i == N - 1 else (cap if rs[i + 1] < rs[i] else None)
        dn = bot if i == 0 else (cap if rs[i - 1] < rs[i] else None)
        m.cyl(cx, cz, rs[i], y0 + a, y0 + b, side, up, dn, v=(1 - b / H, 1 - a / H) if not isinstance(side, tuple) else (0, 1))

def lump(m, x, y, z, w, h, d, key, rot=None):
    m.box((x, y, z), (x + w, y + h, z + d), {f: key for f in ("north", "south", "east", "west", "up", "down")}, rot=rot, origin=(x + w / 2, y, z + d / 2))

def bottle(name, liquid, label, cap, art, alpha=215):
    """양념병 (간장·식초): 몸통 띠 라벨 + 어깨 + 뚜껑"""
    T = Tex(name); std(T)
    T.reg("B", 0, 24, 24, 16); T.reg("cap", 24, 24, 8, 8); T.reg("capt", 32, 24, 8, 8)
    T.vgrad("L", lt(liquid, .1), dk(liquid, .2)); T.a[0:24, :, 3] = alpha
    for x in range(0, 64, 6): T.rect("L", x, 0, 1, 24, lt(liquid, .45))
    T.rect("L", 0, 7, 64, 11, label, .02); T.rect("L", 0, 7, 64, 1, lt(label, .3)); T.rect("L", 0, 17, 64, 1, dk(label, .35))
    for cx in PANELS: art(T, cx)
    T.fill("B", liquid, .01); T.a[24:40, 0:24, 3] = alpha
    T.fill("cap", cap, .02)
    for x in range(0, 8, 2): T.rect("cap", x, 0, 1, 8, dk(cap, .25))
    T.fill("capt", cap); T.disc("capt", 4, 4, 2.6, lt(cap, .2))
    m = Model(T)
    m.cyl(0, 0, 1.8, 0, 6.4, "L", ("tile", "B"), ("tile", "B"))
    m.cyl(0, 0, 1.4, 6.4, 7.2, ("tile", "B"), ("tile", "B"), None)
    m.cyl(0, 0, 0.75, 7.2, 8.6, ("tile", "B"), None, None)
    m.cyl(0, 0, 0.9, 8.6, 9.6, ("tile", "cap"), ("tile", "capt"), ("tile", "cap"))
    write(name, m, translucent=True)

def jar(name, fill, lid, art, bits=()):
    """유리병 (토마토 소스): 내용물 기둥 + 투명 유리 + 금속 뚜껑"""
    T = Tex(name); std(T)
    T.vgrad("L", lt(fill, .08), dk(fill, .15), noise=.04)
    for c, n in bits: T.speckle("L", c, n)
    T.rect("L", 0, 8, 64, 9, C("f4ead2"), .02); T.rect("L", 0, 8, 64, 1, C("ffffff")); T.rect("L", 0, 16, 64, 1, C("c8b890"))
    for cx in PANELS: art(T, cx)
    T.fill("t0", C("e8f4f8", 70), .0); T.fill("t1", lid, .02); T.rect("t1", 0, 0, 8, 1, lt(lid, .3))
    T.fill("top", lid); T.disc("top", 12, 12, 11, lt(lid, .15)); T.disc("top", 12, 12, 7, dk(lid, .1), r0=6.2)
    T.fill("bot", dk(fill, .25))
    m = Model(T)
    m.cyl(0, 0, 2.6, 0, 6.2, "L", None, "bot")
    m.cyl(0, 0, 2.1, 6.2, 6.9, ("tile", "t0"), None, None)
    m.cyl(0, 0, 2.35, 6.9, 8.0, ("tile", "t1"), "top", None)
    write(name, m)

# ───────────────────────────────────────────── 포장 양념·건면
@reg
def mala_sauce():
    T = Tex("mala_sauce"); pouch_layout(T)
    r = C("b8221a")
    for k in ("F", "K", "S"): T.vgrad(k, lt(r, .12), dk(r, .25), noise=.025)
    T.fill("tp", r); crimp_tile(T, C("d8a33a"))
    T.rect("F", 0, 4, 28, 8, C("1a1210"), .02); T.text("F", 3, 6, 22, C("f2c84a"), rows=2, gap=3)     # 검은 띠 + 금색 글씨
    T.ellipse("F", 14, 25, 10, 7, C("6a0e0a")); T.ellipse("F", 14, 24, 8.5, 5.5, C("d8321a"))         # 붉은 기름 냄비
    for (x, y) in [(9, 22), (12, 25), (17, 23), (19, 26), (14, 21), (10, 27)]:                       # 고추·산초
        T.rect("F", x, y, 3, 1, C("ff5a2a")); T.px("F", x + 3, y, C("4a8a2a"))
    for (x, y) in [(16, 27), (11, 24), (18, 21)]: T.px("F", x, y, C("2a1a10"))
    T.text("F", 4, 35, 20, C("f2c84a"))
    T.text("K", 4, 6, 20, C("f0b0a0"), rows=9, seed=3)
    m = Model(T); pouch(m, T, 6.0, 7.5, 1.4, puff=0.45); write("mala_sauce", m)

@reg
def chunjang():
    T = Tex("chunjang"); pouch_layout(T)
    b = C("2a1d14")
    for k in ("F", "K", "S"): T.vgrad(k, lt(b, .1), dk(b, .1), noise=.02)
    T.fill("tp", b); crimp_tile(T, C("c9cfd4"))
    T.rect("F", 3, 4, 22, 10, C("d8b04a"), .02); T.rect("F", 3, 4, 22, 1, C("f2d47a")); T.text("F", 5, 7, 18, C("3a2410"), rows=2, gap=3)
    T.ellipse("F", 14, 25, 9, 6, C("e8e2d8")); T.ellipse("F", 14, 24, 7.5, 4.2, C("1a120c"))         # 그릇 속 춘장
    T.px("F", 11, 23, C("4a3a2a")); T.px("F", 16, 22, C("4a3a2a"))
    T.text("F", 5, 34, 18, C("d8b04a"))
    T.text("K", 4, 6, 20, C("8a7a5a"), rows=9, seed=8)
    m = Model(T); pouch(m, T, 6.5, 8.0, 2.2, puff=0.5); write("chunjang", m)

@reg
def glass_noodles():
    T = Tex("glass_noodles"); pouch_layout(T)
    cl = C("dfe8ec", 235)
    for k in ("F", "K", "S"): T.fill(k, cl, .02)
    T.fill("tp", cl); crimp_tile(T, C("c0302c"))
    for y in range(12, 38):                                                                           # 비치는 반투명 당면 다발
        for x in range(2, 26):
            if (x * 3 + int(2 * math.sin(y * 0.7 + x))) % 4 == 0: T.px("F", x, y, C("b8c4c8"))
            elif (x + y) % 5 == 0: T.px("F", x, y, C("f8fbfc"))
    T.rect("F", 0, 2, 28, 8, C("c0302c"), .02); T.text("F", 3, 4, 22, C("ffe8a0"), rows=2)
    T.text("K", 4, 14, 20, C("8a9498"), rows=7, seed=2)
    m = Model(T); pouch(m, T, 7.0, 9.0, 1.6, puff=0.4); write("glass_noodles", m)

@reg
def dry_pasta():
    T = Tex("dry_pasta"); pouch_layout(T)
    bl = C("1f4a8a")
    for k in ("F", "K", "S"): T.vgrad(k, lt(bl, .12), dk(bl, .2), noise=.02)
    T.fill("tp", bl); crimp_tile(T, lt(bl, .1))
    T.rect("F", 5, 10, 18, 24, C("e8d08a")); T.rect("F", 5, 10, 18, 1, C("f8e8b0"))                   # 창으로 보이는 스파게티
    for x in range(6, 22, 2): T.rect("F", x, 10, 1, 24, C("d8b860"))
    T.rect("F", 0, 2, 28, 6, C("f2f2f0"), .01); T.text("F", 3, 4, 22, C("1f4a8a"))
    T.rect("F", 0, 36, 28, 3, C("c0302c")); T.rect("F", 0, 38, 28, 1, C("2a8a3a"))
    T.text("K", 4, 6, 20, C("a0b8e0"), rows=9, seed=6)
    m = Model(T); pouch(m, T, 3.6, 11.5, 1.4, crimp=0.4, puff=0.2); write("dry_pasta", m)

def starch_art(T):
    T.rect("F", 3, 13, 22, 15, C("2f8a3a"), .02); T.rect("F", 3, 13, 22, 1, C("5ab85a"))
    T.ellipse("F", 11, 21, 4, 3, C("c8a060")); T.ellipse("F", 17, 22, 3.5, 2.6, C("d8b070"))           # 감자
    T.px("F", 10, 20, C("8a6a30")); T.px("F", 17, 21, C("8a6a30"))
    T.text("F", 5, 6, 18, C("6a6a60"), rows=2); T.text("F", 5, 31, 18, C("6a6a60"))
@reg
def potato_starch(): sack("potato_starch", C("f4f2ec"), starch_art, C("2f8a3a"))

@reg
def soy_sauce():
    def art(T, cx):
        T.text("L", cx - 6, 9, 12, C("f2e8d0")); T.rect("L", cx - 3, 12, 6, 4, C("e8e0c8")); T.rect("L", cx - 2, 13, 4, 2, C("3a1a0a"))
    bottle("soy_sauce", C("2a1206"), C("c0302c"), C("c0302c"), art, alpha=235)

@reg
def vinegar():
    def art(T, cx):
        T.text("L", cx - 6, 9, 12, C("2f5a2a")); T.ellipse("L", cx, 14, 3, 2, C("f2d47a")); T.px("L", cx, 13, C("ffffff"))
    bottle("vinegar", C("efe2a8"), C("f6f4ea"), C("3a8a3a"), art, alpha=150)

# ───────────────────────────────────────────── 신선 재료
@reg
def tofu():
    T = Tex("tofu"); std(T)
    T.fill("t0", C("f6f2e4"), .02); T.rect("t0", 0, 0, 8, 1, C("ffffff")); T.speckle("t0", C("e8e0c8"), 6)
    T.fill("t1", C("eee8d6"), .02)
    T.fill("t2", C("dfeef2", 150), .0); T.rect("t2", 0, 0, 8, 1, C("ffffff", 200))
    T.fill("t3", C("2a7fd0"), .02); T.text("t3", 1, 3, 6, C("ffffff"))
    m = Model(T)
    lump(m, 0.4, 0.4, 0.4, 6.2, 3.4, 4.6, "t0")
    m.box((0, 0, 0), (7.0, 4.0, 5.4), {"north": "t2", "south": "t2", "east": "t2", "west": "t2", "up": "t2", "down": "t1"})   # 포장 그릇
    m.box((0, 4.0, 0), (7.0, 4.15, 5.4), {"up": "t3", "north": "t3", "south": "t3"})
    write("tofu", m, translucent=True)

@reg
def bok_choy():
    T = Tex("bok_choy"); std(T)
    tile(T, "t0", C("eef4dc")); T.rect("t0", 3, 0, 1, 8, C("d8e8b8"))
    tile(T, "t1", C("4a9a3a")); T.rect("t1", 3, 0, 1, 8, C("8ac86a"))
    tile(T, "t2", C("2f7a2a")); T.rect("t2", 4, 0, 1, 8, C("6ab04a"))
    m = Model(T)
    m.cyl(0, 0, 1.9, 0, 0.6, ("tile", "t0"), ("tile", "t0"), ("tile", "t0"))
    m.cyl(0, 0, 1.6, 0.6, 3.6, ("tile", "t0"), None, None)
    for i, a in enumerate((0, 72, 144, 216, 288)):                                            # 잎 다섯 장
        x, z = math.cos(math.radians(a)) * 1.2, math.sin(math.radians(a)) * 1.2
        k = "t1" if i % 2 else "t2"
        m.box((x - 1.1, 3.0, z - 0.25), (x + 1.1, 8.6 - i * 0.3, z + 0.25), {f: k for f in ("north", "south", "east", "west", "up")},
              rot=(-45, -22.5, 0, 22.5, 45)[i], origin=(x, 3.0, z))
    m.cyl(0, 0, 1.3, 3.6, 7.2, ("tile", "t1"), ("tile", "t2"), None)
    write("bok_choy", m)

@reg
def green_onion():
    T = Tex("green_onion"); std(T)
    tile(T, "t0", C("f4f6ec")); tile(T, "t1", C("b8d88a")); tile(T, "t2", C("3f8a2e")); T.rect("t2", 0, 3, 8, 1, C("6ab04a"))
    T.fill("t3", C("e8e2c8"), .05)
    m = Model(T)
    for z, L in ((0, 14.0), (1.6, 13.0)):
        m.cube((0, 0, z), (5.2, 1.3, z + 1.3), "t0")
        m.cube((5.2, 0.05, z + 0.05), (7.0, 1.25, z + 1.25), "t1")
        m.cube((7.0, 0.1, z + 0.1), (L, 1.0, z + 0.65), "t2"); m.cube((7.0, 0.1, z + 0.65), (L - 1.2, 1.2, z + 1.2), "t2")
        for dz in (0.2, 0.6, 1.0): m.cube((-0.8, 0.4, z + dz), (0, 0.6, z + dz + 0.15), "t3")   # 뿌리
    write("green_onion", m)

@reg
def garlic():
    T = Tex("garlic"); std(T)
    T.vgrad("L", C("f6f0e4"), C("e0d0c0"), noise=.03)
    for x in range(0, 64, 8): T.rect("L", x, 0, 1, 24, C("c8a0b8")); T.rect("L", x + 4, 4, 1, 16, C("fbf6ee"))   # 쪽 사이 보랏빛 줄
    T.fill("top", C("e8dccc")); T.fill("bot", C("d8c8b0")); T.disc("bot", 12, 12, 4, C("b8a080"))
    T.fill("t0", C("d8c8a8"), .04)
    m = Model(T)
    T.reg("cp", 48, 48, 8, 8); T.fill("cp", C("efe4d4"), .03)
    ball(m, 0, 0, 3.0, 0, 5.6, "L", "top", "bot", N=12, cap=("tile", "cp"))
    m.cyl(0, 0, 0.6, 5.4, 7.0, ("tile", "t0"), ("tile", "t0"), None)
    write("garlic", m)

@reg
def tomato():
    T = Tex("tomato"); std(T)
    T.vgrad("L", C("f0402a"), C("b81e14"), noise=.03)
    for x in range(0, 64, 16): T.rect("L", x + 3, 3, 2, 6, C("ff8a70"))                      # 광택
    T.fill("top", C("d8301e")); T.disc("top", 12, 12, 5, C("e84a30"))
    T.fill("bot", C("a81a10"))
    tile(T, "t0", C("3a8a2a"))
    m = Model(T)
    T.reg("cp", 48, 48, 8, 8); T.fill("cp", C("d8301e"), .03)
    ball(m, 0, 0, 3.6, 0, 6.4, "L", "top", "bot", N=12, flat=0.85, cap=("tile", "cp"))
    for a in range(0, 360, 72):                                                               # 꼭지 잎
        x, z = math.cos(math.radians(a)) * 0.9, math.sin(math.radians(a)) * 0.9
        m.box((x - 0.9, 6.3, z - 0.25), (x + 0.9, 6.6, z + 0.25), {f: "t0" for f in ("north", "south", "east", "west", "up")}, rot=[-45, -22.5, 0, 22.5, 45][a // 72], origin=(x, 6.3, z))
    m.cube((-0.3, 6.4, -0.3), (0.3, 7.6, 0.3), "t0")
    write("tomato", m)

@reg
def lettuce():
    T = Tex("lettuce"); std(T)
    T.vgrad("L", C("c8e89a"), C("8ac25a"), noise=.04)
    for x in range(0, 64, 6):
        for y in range(24): T.px("L", x + int(1.5 * math.sin(y * 0.6)), y, C("e8f6c8"))       # 잎맥
    T.fill("top", C("b8e08a")); T.disc("top", 12, 12, 8, C("d8f0b0"), r0=7); T.disc("top", 12, 12, 3, C("e8f8c8"))
    T.fill("bot", C("e8f0d0"))
    tile(T, "t0", C("6ab04a"))
    m = Model(T)
    T.reg("cp", 48, 48, 8, 8); T.fill("cp", C("b0d888"), .04)
    ball(m, 0, 0, 4.2, 0, 7.4, "L", "top", "bot", N=12, flat=0.8, cap=("tile", "cp"))
    write("lettuce", m)

@reg
def kimchi():
    T = Tex("kimchi"); std(T)
    T.reg("pt", 0, 24, 24, 24); T.fill("pt", C("f4f6f4")); T.disc("pt", 12, 12, 12, C("fdfdfb")); T.disc("pt", 12, 12, 9.4, C("e4e8e6"), r0=8.8)
    T.reg("plate", 24, 24, 8, 8); T.vgrad("plate", C("fbfbf8"), C("d8dcdc"))
    tile(T, "t0", C("d8401e")); T.speckle("t0", C("8a1a0a"), 6)
    tile(T, "t1", C("e8a070")); T.rect("t1", 0, 3, 8, 2, C("f6e8c8"))                     # 줄기(흰 부분 + 양념)
    tile(T, "t2", C("c0301a")); T.speckle("t2", C("f2c8a0"), 5)
    T.fill("t3", C("b8281a", 220), .03)
    m = Model(T)
    m.cyl(0, 0, 2.6, 0, 0.3, ("tile", "plate"), "pt", ("tile", "plate"))
    m.cyl(0, 0, 3.8, 0.3, 0.7, ("tile", "plate"), "pt", ("tile", "plate"))
    m.cyl(0, 0, 3.0, 0.7, 0.85, None, ("tile", "t3"), None)                                      # 국물
    rr = random.Random(4)
    for k in range(11):
        a = rr.random() * 6.28; r = rr.random() * 2.0
        x, z = math.cos(a) * r - 0.9, math.sin(a) * r - 0.6
        y = 0.8 + (2.0 - r) * 0.7 + rr.random() * 0.4
        lump(m, x, y, z, 1.6 + rr.random() * 0.6, 0.55, 1.0 + rr.random() * 0.5, ("t0", "t1", "t2")[k % 3], rot=rr.choice((-45, -22.5, 0, 22.5, 45)))
    write("kimchi", m)

@reg
def cheese():
    T = Tex("cheese"); std(T)
    T.fill("t0", C("f6c840"), .03); T.rect("t0", 0, 0, 8, 1, C("ffe080"))
    for (x, y, r) in [(2, 3, 1.2), (5.5, 5.5, 0.9)]: T.disc("t0", x, y, r, C("d8a020"))           # 구멍
    T.fill("t1", C("eebc38"), .03); T.disc("t1", 5, 3, 1.1, C("c89018")); T.disc("t1", 2, 6, 0.7, C("c89018"))
    T.fill("t2", C("e8a020"), .02); T.rect("t2", 0, 0, 8, 2, C("d89018"))                       # 껍질
    m = Model(T)
    m.box((0, 0, 0), (6.4, 3.6, 4.4), {"north": "t0", "south": "t1", "east": "t0", "west": "t2", "up": "t2", "down": "t1"})
    m.box((6.9, 0, 0.3), (8.0, 3.4, 4.1), {"north": "t1", "south": "t1", "east": "t0", "west": "t0", "up": "t2", "down": "t1"}, rot=-22.5, origin=(7.4, 0, 2.2))  # 자른 한 장
    write("cheese", m)

@reg
def raw_octopus():
    T = Tex("raw_octopus"); std(T)
    tile(T, "t0", C("b05a82")); T.speckle("t0", C("7a2a5a"), 10); T.speckle("t0", C("d88aaa"), 6, seed=2)
    T.fill("t1", C("f2d8d8"), .03); T.disc("t1", 4, 4, 2.4, C("e0b0b8")); T.disc("t1", 4, 4, 1.0, C("c88898"))   # 빨판
    tile(T, "t2", C("c87098"))
    m = Model(T)
    for k, (ox, oz, ang0, turn) in enumerate([(0, 0, 0, 34), (0.6, 2.4, 200, -30)]):       # 말려 올라가는 다리 두 개
        x, z, ang, w, y = ox, oz, ang0, 2.2 - k * 0.3, 0.0
        for i in range(9):
            h = w * 0.85
            m.box((x - w / 2, y, z - w / 2), (x + w / 2, y + h, z + w / 2), {"north": "t0", "south": "t0", "east": "t2", "west": "t2", "up": "t0", "down": "t1"})
            m.cube((x - w * 0.32, y - 0.12, z - w * 0.32), (x + w * 0.32, y + 0.02, z + w * 0.32), "t1")
            x += math.cos(math.radians(ang)) * w * 0.8; z += math.sin(math.radians(ang)) * w * 0.8
            ang += turn; w = max(0.55, w * 0.86)
            if i >= 5: y += 0.45
    write("raw_octopus", m)

@reg
def burger_bun():
    T = Tex("burger_bun"); std(T)
    T.vgrad("L", C("e8a250"), C("b8682a"), noise=.03)
    for cx in range(4, 64, 7): T.rect("L", cx, 4, 1, 1, C("fff4d8")); T.rect("L", cx + 3, 9, 1, 1, C("fff4d8"))   # 깨
    T.fill("top", C("d8862e")); T.disc("top", 12, 12, 11, C("e4963a"))
    for (x, y) in [(8, 6), (14, 9), (10, 14), (16, 15), (6, 12), (13, 4), (18, 10)]: T.rect("top", x, y, 2, 1, C("fff4d8"))
    T.fill("bot", C("f2dcae")); T.speckle("bot", C("e8c88a"), 30)
    tile(T, "t0", C("f2dcae"))
    m = Model(T)
    m.cyl(0, 0, 3.6, 0, 1.1, ("tile", "t0"), ("tile", "t0"), "bot")                             # 아래 빵
    for r, a, b in [(3.7, 1.25, 2.4), (3.4, 2.4, 3.2), (2.8, 3.2, 3.8), (1.8, 3.8, 4.2)]:        # 위 빵 (둥근 지붕)
        m.cyl(0, 0, r, a, b, "L", "top", "bot" if a == 1.25 else None, v=(1 - (b - 1.25) / 2.95, 1 - (a - 1.25) / 2.95))
    write("burger_bun", m)

# ───────────────────────────────────────────── 손질한 재료 (조합대)
@reg
def dough():
    T = Tex("dough"); std(T)
    T.vgrad("L", C("f6eed8"), C("e2d4b0"), noise=.025); T.speckle("L", C("fffaf0"), 40)
    T.fill("top", C("f8f0dc")); T.speckle("top", C("fffaf0"), 30); T.fill("bot", C("e8d8b8"))
    T.fill("t0", C("f6f0e0", 200), .04)
    m = Model(T)
    T.reg("cp", 48, 48, 8, 8); T.fill("cp", C("f2e8d0"), .03)
    ball(m, 0, 0, 3.8, 0, 4.2, "L", "top", "bot", N=10, flat=0.95, cap=("tile", "cp"))
    for (x, z) in [(-4.6, -1), (3.8, 2.6), (1.6, -4.4)]: m.cube((x, 0, z), (x + 1.0, 0.1, z + 1.4), "t0")   # 덧가루
    write("dough", m)

@reg
def batter():
    def det(T):
        for y in range(16):
            for x in range(16):
                if (x + y * 2) % 7 == 0: T.px("soup", x, y, C("f8ecc0"))
        T.disc("soup", 10, 6, 2, C("fff4d0"), r0=1.2)
    bowl_dish("batter", "white", C("ecd8a0"), [(1.0, -2.6, 0.4, 2.2, 0.4, C("b8bcc0"), 22.5), (1.1, -2.7, 0.9, 0.35, 0.9, C("8a9096"))], detail=det)

@reg
def fresh_noodles():
    T = Tex("fresh_noodles"); std(T)
    T.reg("nd", 0, 0, 32, 16); T.fill("nd", C("f2e6b8"), .03)
    for y in range(16):
        for x in range(32):
            if (x + int(2 * math.sin(y * 0.8 + x * 0.25))) % 3 == 0: T.px("nd", x, y, C("dcc890"))
    T.speckle("nd", C("ffffff"), 30)
    tile(T, "t0", C("efe0b0")); T.fill("t1", C("f8f2e0", 210), .04)
    m = Model(T)
    for i, (r, a, b) in enumerate([(3.6, 0, 1.2), (3.2, 1.2, 2.2), (2.4, 2.2, 2.9)]):           # 똬리 튼 면 뭉치
        m.cyl(0, 0, r, a, b, ("tile", "t0"), ("tile", "t0"), ("tile", "t0") if i == 0 else None)
    for k in range(7):
        a = k * 51
        x, z = math.cos(math.radians(a)) * 2.0, math.sin(math.radians(a)) * 2.0
        m.box((x - 2.2, 2.6 + (k % 3) * 0.15, z - 0.2), (x + 2.2, 2.9 + (k % 3) * 0.15, z + 0.2), {f: ("nd", 0, 0, .5, .25) for f in ("north", "south", "east", "west", "up")},
              rot=[-45, -22.5, 0, 22.5, 45][k % 5], origin=(x, 2.6, z))
    for (x, z) in [(-4.4, 1.2), (3.0, -3.8)]: m.cube((x, 0, z), (x + 1.2, 0.1, z + 1.0), "t1")
    write("fresh_noodles", m)

def paper_sheet(m, T, key="t5"):
    T.fill(key, C("f2ece0"), .02); T.rect(key, 0, 0, 8, 1, C("ffffff"))
    m.cube((-4.0, 0, -4.0), (4.0, 0.15, 4.0), key)

@reg
def raw_patty():
    T = Tex("raw_patty"); std(T)
    T.fill("top", C("d86a6a"), .05); T.speckle("top", C("f2b0a8"), 70); T.speckle("top", C("a83a3a"), 40, seed=2)
    T.fill("bot", C("c05a5a")); tile(T, "t0", C("c86060")); T.speckle("t0", C("f0a8a0"), 10)
    m = Model(T)
    paper_sheet(m, T)
    for i, y in enumerate((0.15, 1.45)):                                                     # 두 장 겹침
        m.cyl(0.4 * i, -0.3 * i, 3.2, y, y + 1.25, ("tile", "t0"), "top", "bot")
    write("raw_patty", m)

def tray(m, T, key="plate"):
    """손질 재료 받침 (스테인리스 쟁반)"""
    T.reg(key, 24, 24, 8, 8); T.vgrad(key, C("e4e8ec"), C("9aa2a8"))
    T.reg("tr", 0, 24, 24, 24); T.fill("tr", C("cfd5da"), .015); T.rect("tr", 0, 0, 24, 1, C("eef2f4")); T.rect("tr", 0, 23, 24, 1, C("8a9298"))
    m.box((-4.6, 0, -3.6), (4.6, 0.35, 3.6), {"up": "tr", "down": key, "north": key, "south": key, "east": key, "west": key})
    for (a, b) in [((-4.6, 0.35, -3.6), (4.6, 0.9, -3.2)), ((-4.6, 0.35, 3.2), (4.6, 0.9, 3.6)), ((-4.6, 0.35, -3.2), (-4.2, 0.9, 3.2)), ((4.2, 0.35, -3.2), (4.6, 0.9, 3.2))]:
        m.cube(a, b, key)

@reg
def coated_chicken():
    T = Tex("coated_chicken"); std(T)
    tile(T, "t0", C("f2e4c0")); T.speckle("t0", C("fffaf0"), 10); T.speckle("t0", C("e0c890"), 6, seed=3)
    tile(T, "t1", C("ecd8b0")); T.speckle("t1", C("fff4e0"), 10)
    m = Model(T); tray(m, T)
    for (x, z, w, d, h, r) in [(-3.4, -2.4, 2.8, 2.0, 1.6, 22.5), (-0.2, -2.0, 2.4, 2.2, 1.8, -22.5), (-2.6, 0.6, 2.6, 2.2, 1.7, 0), (0.8, 0.8, 2.6, 1.8, 1.5, 45)]:
        lump(m, x, 0.35, z, w, h, d, "t0", rot=r)
        lump(m, x + 0.4, 0.35 + h, z + 0.3, w - 0.8, 0.5, d - 0.6, "t1", rot=r)
    m.cube((2.6, 0.35, -2.8), (3.2, 2.6, -2.2), "t1"); m.cube((2.7, 2.6, -2.7), (3.1, 3.2, -2.3), "t0")   # 닭다리 뼈 끝
    write("coated_chicken", m)

@reg
def coated_pork():
    T = Tex("coated_pork"); std(T)
    T.reg("sl", 0, 0, 16, 16); T.fill("sl", C("f6f0e6"), .02); T.speckle("sl", C("e8c8c0"), 25); T.speckle("sl", C("ffffff"), 20, seed=2)
    tile(T, "t0", C("eee4d8")); T.rect("t0", 0, 3, 8, 1, C("e0b8b0"))
    m = Model(T); tray(m, T)
    for i, (x, z, r) in enumerate([(-3.4, -2.6, 22.5), (-0.6, -1.4, -22.5), (-2.8, 0.4, 0), (0.2, 0.6, 45)]):
        y = 0.35 + i * 0.12
        m.box((x, y, z), (x + 3.6, y + 0.55, z + 2.4), {"up": "sl", "down": "sl", "north": "t0", "south": "t0", "east": "t0", "west": "t0"}, rot=r, origin=(x + 1.8, y, z + 1.2))
    write("coated_pork", m)

# ───────────────────────────────────────────── 불로 만든 중간 재료
def chili_bits(T):
    T.speckle("soup", C("f24a1a"), 26); T.speckle("soup", C("ffd070"), 14, seed=2); T.speckle("soup", C("3a1a0a"), 10, seed=4)
    for (x, y) in [(3, 4), (11, 9), (6, 12)]: T.rect("soup", x, y, 3, 1, C("d8201a")); T.px("soup", x + 3, y, C("3a8a2a"))

@reg
def mala_broth():
    bowl_dish("mala_broth", "white", C("c8281a"), [(-2.2, -1.6, 1.4, 0.3, 0.45, C("e8301a"), 22.5), (1.0, 0.8, 1.4, 0.3, 0.45, C("e8301a"), -22.5),
                                                   (0.4, -2.4, 1.0, 0.25, 0.25, C("6ab04a"))], detail=chili_bits)

def paste_detail(T):
    T.speckle("soup", C("3a2a1e"), 30); T.speckle("soup", C("120c08"), 20, seed=3)
    T.disc("soup", 6, 6, 2, C("4a3a2a"), r0=1.4)

@reg
def fried_chunjang():
    bowl_dish("fried_chunjang", "white", C("1e140e"), [(-1.4, -1.2, 2.6, 0.6, 2.2, C("2a1c12")), (-0.6, -0.4, 1.4, 0.5, 1.2, C("3a2818"))], detail=paste_detail)

def jjajang_detail(T):
    T.speckle("soup", C("4a3420"), 30); T.speckle("soup", C("120c08"), 15, seed=4)
    for (x, y) in [(3, 3), (10, 6), (6, 11), (12, 12)]: T.rect("soup", x, y, 2, 2, C("3a2818"))
    for (x, y) in [(5, 7), (12, 3), (8, 13)]: T.rect("soup", x, y, 2, 1, C("e8d8a8"))           # 양파
@reg
def jjajang_sauce():
    bowl_dish("jjajang_sauce", "white", C("24180e"), [(-2.0, -1.4, 1.0, 0.5, 1.0, C("3a2414")), (0.8, 0.6, 1.0, 0.5, 1.0, C("d8c8a0")),
                                                      (-0.6, 1.4, 0.9, 0.45, 0.9, C("4a3018")), (1.2, -2.0, 0.9, 0.4, 0.8, C("d8c8a0"))], detail=jjajang_detail)

@reg
def tomato_sauce():
    def art(T, cx):
        T.disc("L", cx, 12, 3, C("d8301e")); T.px("L", cx - 1, 11, C("ff8a70")); T.rect("L", cx - 1, 8, 2, 1, C("3a8a2a"))
        T.text("L", cx - 7, 9, 4, C("8a2a1a")); T.text("L", cx + 4, 13, 4, C("8a2a1a"))
    jar("tomato_sauce", C("b8281a"), C("c8a040"), art, bits=[(C("e84a2a"), 40), (C("7a1a0e"), 20), (C("4a8a2a"), 8)])

@reg
def grilled_patty():
    def build(m, T):
        T.reg("pf", 0, 0, 24, 24); T.fill("pf", C("6a3a20"), .05); T.speckle("pf", C("8a5030"), 60)
        for y in (5, 10, 15, 20): T.rect("pf", 2, y, 20, 1, C("2a160c"))                     # 석쇠 자국
        tile(T, "t0", C("5a3018")); T.speckle("t0", C("8a5030"), 8)
        m.cyl(0, 0, 3.4, 0.7, 2.0, ("tile", "t0"), "pf", None)
    plate_dish("grilled_patty", build)

@reg
def boiled_pasta():
    def build(m, T):
        T.reg("nd", 0, 0, 24, 24); T.fill("nd", C("f0dc98"), .03)
        for y in range(24):
            for x in range(24):
                if (x + int(3 * math.sin(y * 0.5 + x * 0.3))) % 3 == 0: T.px("nd", x, y, C("dcc078"))
        tile(T, "t0", C("ecd690"))
        for r, a, b in [(3.6, 0.7, 1.5), (3.0, 1.5, 2.3), (2.0, 2.3, 2.9)]: m.cyl(0, 0, r, a, b, ("tile", "t0"), "nd", None)
    plate_dish("boiled_pasta", build)

# ───────────────────────────────────────────── 완성 요리
def malatang_detail(T):
    T.speckle("soup", C("f25a2a"), 30); T.speckle("soup", C("ffd070"), 20, seed=2); T.speckle("soup", C("2a1a0a"), 8, seed=4)
    for y in range(16):
        for x in range(16):
            if (x * 2 + int(3 * math.sin(y * 0.9 + x * 0.3))) % 7 == 0: T.px("soup", x, y, C("e8dcc8"))   # 당면
@reg
def mala_tang():
    bowl_dish("mala_tang", "white", C("c0301a"), [
        (-2.4, -1.8, 1.4, 0.9, 1.4, C("f4f0e0")),                     # 두부
        (0.8, 0.6, 1.3, 0.8, 1.3, C("f4f0e0")),
        (0.2, -2.8, 2.2, 0.35, 1.2, C("b86a5a"), 22.5),               # 고기
        (-2.6, 0.8, 2.4, 0.5, 0.9, C("3f8a2e"), -22.5),               # 청경채
        (1.4, -1.2, 1.6, 0.3, 0.5, C("e8dcc8"), 45)], detail=malatang_detail)

@reg
def mala_xiang_guo():
    def build(m, T):
        cols = [C("b8301a"), C("d8401e"), C("3f8a2e"), C("e8dcc8"), C("a84a30"), C("f2d070")]
        for i, c in enumerate(cols): tile(T, f"t{i}", c); T.speckle(f"t{i}", C("7a1a0a"), 5)
        m.cyl(0, 0, 3.0, 0.7, 1.3, ("tile", "t0"), ("tile", "t1"), None); m.cyl(0.2, -0.2, 2.2, 1.3, 2.0, ("tile", "t0"), ("tile", "t1"), None)
        rr = random.Random(21)
        for k in range(16):
            a = rr.random() * 6.28; r = rr.random() * 2.8
            x, z = math.cos(a) * r - 0.5, math.sin(a) * r - 0.5
            key = f"t{rr.choice((1, 2, 2, 3, 4, 5))}"
            lump(m, x, 1.3 + rr.random() * 0.8, z, 0.7 + rr.random() * 0.9, 0.35 + rr.random() * 0.3, 0.4 + rr.random() * 0.4, key, rot=rr.choice((-45, -22.5, 0, 22.5, 45)))
        for (x, z) in [(-1.0, -1.0), (0.8, 0.4)]: m.cube((x, 2.2, z), (x + 0.3, 2.5, z + 1.2), "t1")   # 마른 고추
    plate_dish("mala_xiang_guo", build)

@reg
def guo_bao_rou():
    def build(m, T):
        T.reg("sl", 0, 0, 16, 16); T.fill("sl", C("f0c478"), .03); T.speckle("sl", C("fff0c0"), 30); T.speckle("sl", C("d89a40"), 20, seed=2)
        T.reg("gl", 16, 0, 16, 16); T.fill("gl", C("e8b060", 255), .02); T.speckle("gl", C("fff8d8"), 18)
        tile(T, "t0", C("e0a850")); tile(T, "t1", C("e8742e")); tile(T, "t2", C("3f8a2e"))
        for i, (x, z, r) in enumerate([(-3.6, -2.6, 22.5), (-0.8, -2.4, -22.5), (-3.0, 0.2, 0), (0.0, 0.4, 45), (-1.6, -1.0, -45)]):
            y = 0.7 + i * 0.32
            m.box((x, y, z), (x + 3.8, y + 0.5, z + 2.6), {"up": "gl" if i % 2 else "sl", "down": "sl", "north": "t0", "south": "t0", "east": "t0", "west": "t0"},
                  rot=r, origin=(x + 1.9, y, z + 1.3))
        for (x, z, k) in [(1.6, -2.6, "t1"), (2.0, 1.8, "t1"), (-3.4, 2.4, "t2")]:          # 채 썬 당근·파
            m.cube((x, 0.7, z), (x + 1.6, 0.95, z + 0.25), k)
    plate_dish("guo_bao_rou", build)

def jjajangmyeon_detail(T):
    for y in range(16):                                                                    # 면 위에 짜장
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d > 5.5 and (x * 2 + int(2 * math.sin(y + x * 0.4))) % 4 < 2: T.px("soup", x, y, C("f2dca0"))
    T.disc("soup", 8, 8, 5.4, C("24160c")); T.speckle("soup", C("3a2414"), 10)
@reg
def jjajangmyeon():
    bowl_dish("jjajangmyeon", "white", C("f2dca0"), [
        (-1.6, -1.6, 3.2, 0.7, 3.2, C("24160c")),                     # 짜장 소스 더미
        (-0.8, -0.8, 1.6, 0.5, 1.6, C("2e1c10")),
        (0.8, -2.6, 1.8, 0.3, 0.35, C("6ab04a"), 22.5),               # 오이채
        (1.2, -2.2, 1.8, 0.3, 0.35, C("8ac86a"), -22.5),
        (-0.2, 0.4, 0.8, 0.4, 0.8, C("d8c8a0"))], detail=jjajangmyeon_detail)

@reg
def hamburger():
    T = Tex("hamburger"); std(T)
    T.vgrad("L", C("e8a250"), C("b8682a"), noise=.03)
    for cx in range(4, 64, 7): T.rect("L", cx, 4, 1, 1, C("fff4d8")); T.rect("L", cx + 3, 9, 1, 1, C("fff4d8"))
    T.fill("top", C("d8862e")); T.disc("top", 12, 12, 11, C("e4963a"))
    for (x, y) in [(8, 6), (14, 9), (10, 14), (16, 15), (6, 12), (13, 4), (18, 10)]: T.rect("top", x, y, 2, 1, C("fff4d8"))
    T.fill("bot", C("c87a34"))
    tile(T, "t0", C("f2dcae"))                                                               # 빵 속
    tile(T, "t1", C("6ab04a")); T.speckle("t1", C("a8d878"), 10)                            # 양상추
    tile(T, "t2", C("5a3018")); T.speckle("t2", C("8a5030"), 10)                            # 패티
    T.fill("t3", C("f6c030"), .02); T.rect("t3", 0, 0, 8, 1, C("ffe070"))                   # 치즈
    tile(T, "t4", C("e0301e")); T.rect("t4", 2, 2, 4, 4, C("f06a50"))                       # 토마토
    T.reg("pt", 48, 48, 16, 16); T.fill("pt", C("8a5030")); T.speckle("pt", C("5a3018"), 40)
    m = Model(T)
    m.cyl(0, 0, 3.7, 0, 1.2, ("tile", "t0"), ("tile", "t0"), "bot")                          # 아래 빵
    m.cyl(0, 0, 4.1, 1.2, 1.55, ("tile", "t1"), ("tile", "t1"), None)                        # 양상추 (넓게 삐져나옴)
    for a in range(0, 360, 60): m.box((math.cos(math.radians(a)) * 3.6 - 0.7, 1.15, math.sin(math.radians(a)) * 3.6 - 0.7),
                                      (math.cos(math.radians(a)) * 3.6 + 0.7, 1.45, math.sin(math.radians(a)) * 3.6 + 0.7), {f: "t1" for f in ("north", "south", "east", "west", "up")})
    m.cyl(0, 0, 3.8, 1.55, 2.75, ("tile", "t2"), ("tile", "pt"), None)                       # 패티
    m.box((-3.3, 2.75, -3.3), (3.3, 3.05, 3.3), {f: "t3" for f in ("north", "south", "east", "west", "up", "down")}, rot=22.5, origin=(0, 2.75, 0))   # 치즈 (모서리가 흘러내림)
    for (x, z) in [(3.0, 0.6), (-1.2, 3.0)]: m.cube((x, 2.1, z), (x + 0.5, 2.8, z + 0.5), "t3")
    m.cyl(0, 0, 3.4, 3.05, 3.45, ("tile", "t4"), ("tile", "t4"), None)                       # 토마토
    for r, a, b in [(3.9, 3.45, 4.6), (3.6, 4.6, 5.5), (3.0, 5.5, 6.2), (2.0, 6.2, 6.7)]:     # 위 빵
        m.cyl(0, 0, r, a, b, "L", "top", "bot" if a == 3.45 else None, v=(1 - (b - 3.45) / 3.25, 1 - (a - 3.45) / 3.25))
    write("hamburger", m)

@reg
def pizza():
    T = Tex("pizza"); std(T)
    T.reg("pz", 0, 24, 24, 24)
    T.fill("pz", C("d8902e")); T.disc("pz", 12, 12, 12, C("c8782a")); T.disc("pz", 12, 12, 10.6, C("e8b048"), noise=.02)
    T.disc("pz", 12, 12, 9.8, C("f4d478"), noise=.03)                                         # 녹은 치즈
    for (x, y) in [(7, 8), (15, 6), (12, 13), (6, 15), (17, 15), (11, 18), (18, 10)]:         # 소시지
        T.disc("pz", x, y, 1.6, C("b8301a")); T.px("pz", x - 1, y - 1, C("e05a3a"))
    for (x, y) in [(10, 7), (14, 16), (8, 12), (16, 11)]: T.rect("pz", x, y, 2, 1, C("8a6a4a"))   # 버섯
    for (x, y) in [(13, 9), (9, 16), (16, 13)]: T.px("pz", x, y, C("3a8a2a"))
    T.speckle("pz", C("e8501e"), 14, pad=5)
    tile(T, "t0", C("d8902e")); T.rect("t0", 0, 0, 8, 2, C("e8a850"))                       # 크러스트
    T.reg("bd", 24, 24, 24, 24); T.fill("bd", C("b88a5a"), .04)
    for y in range(0, 24, 4): T.rect("bd", 0, y, 24, 1, C("9a6e44"))                         # 나무 도마
    tile(T, "t1", C("a87a4a"))
    m = Model(T)
    m.box((-5.4, 0, -5.4), (5.4, 0.5, 5.4), {"up": "bd", "down": "bd", "north": "t1", "south": "t1", "east": "t1", "west": "t1"})
    m.cube((5.4, 0, -0.8), (7.2, 0.5, 0.8), "t1")                                            # 손잡이
    m.cyl(0, 0, 5.0, 0.5, 1.0, ("tile", "t0"), "pz", None)
    m.cyl(0, 0, 5.0, 1.0, 1.35, ("tile", "t0"), None, None)
    m.cyl(0, 0, 4.4, 1.0, 1.15, None, "pz", None)
    write("pizza", m)

@reg
def fried_chicken():
    T = Tex("fried_chicken"); std(T)
    T.reg("bx", 0, 0, 32, 24); T.fill("bx", C("f6f2ea"), .01)
    for x in range(0, 32, 8): T.rect("bx", x, 0, 4, 24, C("c8281e"))                        # 빨강·하양 줄무늬 상자
    T.rect("bx", 6, 8, 20, 9, C("f6f2ea")); T.text("bx", 8, 10, 16, C("c8281e"), rows=2, gap=3)
    T.fill("t0", C("c87a28"), .05); T.speckle("t0", C("e8a848"), 14); T.speckle("t0", C("8a4a14"), 8, seed=2)
    T.fill("t1", C("d88a30"), .05); T.speckle("t1", C("f0b858"), 12)
    T.fill("t2", C("f2ece0"), .02); T.rect("t2", 0, 0, 8, 1, C("ffffff"))                   # 상자 안쪽
    m = Model(T)
    m.box((-3.6, 0, -2.8), (3.6, 4.6, 2.8), {"north": "bx", "south": "bx", "east": ("bx", 0, 0, .6, 1), "west": ("bx", 0, 0, .6, 1), "down": "t2", "up": "t2"})
    m.box((-4.2, 4.6, -3.2), (4.2, 5.2, -2.8), {f: ("bx", 0, 0, 1, .2) for f in ("north", "south", "east", "west", "up")})   # 앞 날개
    rr = random.Random(3)
    for k, (x, z) in enumerate([(-2.8, -1.8), (-0.4, -2.0), (1.4, -0.6), (-2.2, 0.4), (0.2, 0.8), (1.8, 1.4)]):
        y = 4.4 + rr.random() * 0.8
        lump(m, x, y, z, 1.8 + rr.random() * 0.6, 1.4 + rr.random() * 0.5, 1.5 + rr.random() * 0.5, "t0" if k % 2 else "t1", rot=rr.choice((-22.5, 0, 22.5, 45)))
    m.cube((1.0, 5.6, -2.2), (1.5, 7.4, -1.7), "t2"); m.cube((0.9, 7.2, -2.3), (1.6, 7.8, -1.6), "t2")   # 닭다리 뼈
    write("fried_chicken", m)

def jjigae_detail(T):
    T.speckle("soup", C("e8501e"), 24); T.speckle("soup", C("f2b070"), 12, seed=2); T.speckle("soup", C("7a1a0a"), 10, seed=4)
@reg
def kimchi_jjigae():
    bowl_dish("kimchi_jjigae", "clay", C("c0301a"), [
        (-2.4, -1.4, 1.5, 0.9, 1.5, C("f4f0e0")),                     # 두부
        (0.6, 0.8, 1.4, 0.8, 1.4, C("f4f0e0")),
        (-0.4, -2.8, 2.4, 0.4, 1.3, C("d8401e"), 22.5),               # 김치
        (1.2, -1.4, 1.4, 0.6, 1.0, C("d8a0a0")),                      # 돼지고기
        (-2.6, 1.0, 1.8, 0.3, 0.4, C("4a9a3a"), -22.5)], detail=jjigae_detail)

@reg
def takoyaki():
    T = Tex("takoyaki"); std(T)
    T.reg("bt", 0, 0, 32, 16); T.fill("bt", C("e8dcc0"), .02)
    for x in range(0, 32, 3): T.rect("bt", x, 0, 1, 16, C("d8c8a0"))                         # 나무 배 접시 결
    T.reg("ball", 32, 0, 16, 16); T.fill("ball", C("c8782a"), .04); T.speckle("ball", C("e8a050"), 20)
    T.reg("bt2", 48, 0, 16, 16)                                                                # 소스 + 마요 + 가쓰오부시 + 파래
    T.fill("bt2", C("4a2410"), .04)
    for x in range(16): T.px("bt2", x, 5 + int(2 * math.sin(x * 1.2)), C("fff8e0")); T.px("bt2", x, 11 + int(2 * math.sin(x * 1.2 + 2)), C("fff8e0"))
    T.speckle("bt2", C("e8b8a0"), 18, seed=3); T.speckle("bt2", C("3a8a2a"), 10, seed=5)
    tile(T, "t0", C("d8c8a0"))
    m = Model(T)
    m.box((-4.4, 0, -2.8), (4.4, 0.4, 2.8), {"up": "bt", "down": "bt", "north": "t0", "south": "t0", "east": "t0", "west": "t0"})
    for (a, b) in [((-4.4, 0.4, -2.8), (4.4, 1.3, -2.4)), ((-4.4, 0.4, 2.4), (4.4, 1.3, 2.8)), ((-4.8, 0.2, -2.4), (-4.4, 1.0, 2.4)), ((4.4, 0.2, -2.4), (4.8, 1.0, 2.4))]:
        m.cube(a, b, "t0")
    for (x, z) in [(-2.8, -1.2), (0, -1.2), (2.8, -1.2), (-2.8, 1.2), (0, 1.2), (2.8, 1.2)]:  # 여섯 알
        ball(m, x, z, 1.3, 0.4, 2.4, ("tile", "ball"), ("tile", "bt2"), None, N=5)
    m.cube((3.2, 1.6, -2.2), (3.4, 1.8, 2.6), "t0")                                          # 이쑤시개
    write("takoyaki", m)

@reg
def tomato_pasta():
    def build(m, T):
        T.reg("nd", 0, 0, 24, 24); T.fill("nd", C("e8c078"), .03)
        for y in range(24):
            for x in range(24):
                if (x + int(3 * math.sin(y * 0.5 + x * 0.3))) % 3 == 0: T.px("nd", x, y, C("d8a858"))
        T.reg("sc", 24, 0, 24, 24); T.fill("sc", C("c8301e"), .04); T.speckle("sc", C("e85a3a"), 40); T.speckle("sc", C("f2c070"), 25, seed=2)
        for y in range(24):
            for x in range(24):
                if math.hypot(x - 11.5, y - 11.5) > 8 and (x + y) % 3 == 0: T.px("sc", x, y, C("e8c078"))
        tile(T, "t0", C("e0b870")); T.rect("t0", 0, 0, 8, 3, C("c8301e"))
        tile(T, "t1", C("3a8a2a")); tile(T, "t2", C("f6f0d8"))
        for r, a, b in [(3.6, 0.7, 1.5), (3.0, 1.5, 2.3), (2.0, 2.3, 2.9)]: m.cyl(0, 0, r, a, b, ("tile", "t0"), "sc", None)
        for (x, z) in [(-0.4, -0.6), (0.4, 0.2)]: m.cube((x, 2.9, z), (x + 1.0, 3.1, z + 0.6), "t1")   # 바질
        for (x, z) in [(-1.2, 0.6), (0.8, -1.0)]: m.cube((x, 2.85, z), (x + 0.5, 3.0, z + 0.5), "t2")  # 치즈 가루
    plate_dish("tomato_pasta", build)

if __name__ == "__main__":
    names = sys.argv[1:] or list(ALL)
    for n in names: ALL[n]()
    print(len(names), "done")

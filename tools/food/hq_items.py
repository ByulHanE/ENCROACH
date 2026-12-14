"""고퀄리티 음식·조리도구 모델 (tools/food/hq.py 사용). python3 tools/food/hq_items.py [이름...]"""
import sys, math
sys.path.insert(0, "/home/claude/encroach/tools/food")
from hq import *

PANELS = (24, 56)                                    # 라벨 그림 두 군데 (띠 64px 중 가운데 x) — 56 = 인벤토리에서 보이는 쪽

def std(T):
    """기본 배치: 라벨 띠 L(64×24), 윗면 top·바닥 bot(24×24), 8×8 칸 t0~t5, u0~u7, w0~w7"""
    T.reg("L", 0, 0, 64, 24); T.reg("top", 0, 24, 24, 24); T.reg("bot", 24, 24, 24, 24)
    for i, (x, y) in enumerate([(48, 24), (56, 24), (48, 32), (56, 32), (48, 40), (56, 40)]): T.reg(f"t{i}", x, y, 8, 8)
    for i in range(8): T.reg(f"u{i}", i * 8, 48, 8, 8); T.reg(f"w{i}", i * 8, 56, 8, 8)

# ───────────────────────────────────────────── 금속 공용
STEEL = C("c3c9ce"); STEEL_D = C("7d848b"); STEEL_L = C("eef1f3"); STEEL_DD = C("4f555b")
def lid(T, key="top", style="easy", base=STEEL):
    """원형 뚜껑 (가운데 대칭): 바깥 테·홈·안쪽 판 동심원 (+ 따개 구멍 자리)"""
    T.fill(key, dk(base, .05), .02)
    T.disc(key, 12, 12, 12, lt(base, .25)); T.disc(key, 12, 12, 11, dk(base, .35)); T.disc(key, 12, 12, 10, base, noise=.015)
    for r in (8.5, 6.5) if style == "easy" else (8,):
        T.disc(key, 12, 12, r, dk(base, .12), r0=r - 0.7)
    T.disc(key, 12, 12, 3.2, lt(base, .12)); T.disc(key, 12, 12, 1.6, dk(base, .1))
def bottom(T, key="bot", base=STEEL):
    T.fill(key, dk(base, .2), .02)
    T.disc(key, 12, 12, 12, dk(base, .05)); T.disc(key, 12, 12, 10, dk(base, .25), noise=.015)
    for r in (7, 4): T.disc(key, 12, 12, r, dk(base, .35), r0=r - .8)
def rim_tile(T, key, base=STEEL):
    T.vgrad(key, lt(base, .35), dk(base, .3))
    T.rect(key, 0, 3, 8, 1, lt(base, .5)); T.rect(key, 0, 6, 8, 1, dk(base, .45))

def label_base(T, c_top, c_bot, band=None):
    T.vgrad("L", c_top, c_bot, noise=.02)
    T.rect("L", 0, 0, 64, 1, lt(c_top, .3)); T.rect("L", 0, 23, 64, 1, dk(c_bot, .35))
    if band is not None: T.rect("L", 0, 19, 64, 2, band, .02)

def can(name, h, height, paint, tab="ring", lidbase=STEEL):
    T = Tex(name); std(T)
    paint(T)
    T.shade_cols("L", .10)
    lid(T, "top", base=lidbase); bottom(T); rim_tile(T, "t0"); T.fill("t1", STEEL_DD, .02)
    m = Model(T)
    m.cyl(0, 0, h, 0.55, height - 0.55, "L", "top", "bot")
    m.cyl(0, 0, h + 0.14, height - 0.7, height + 0.25, ("tile", "t0"), "top", "bot")   # 위 테 (뚜껑보다 높게 → 오목)
    m.cyl(0, 0, h + 0.14, 0, 0.7, ("tile", "t0"), "bot", "bot")                       # 아래 테
    m.cyl(0, 0, h - 0.35, height, height + 0.08, None, "top", None)                  # 뚜껑 판
    if tab == "ring":                                                              # 따개 고리 (반지 모양)
        y = height + 0.08
        m.cube((-0.55, y, -h * 0.55), (0.55, y + 0.22, -h * 0.05), "t0")
        m.cube((-0.9, y, -h * 0.75), (0.9, y + 0.18, -h * 0.55), "t0")
        m.cube((-0.9, y, -h * 0.95), (0.9, y + 0.18, -h * 0.82), "t0")
        m.cube((-0.95, y, -h * 0.95), (-0.65, y + 0.18, -h * 0.55), "t0"); m.cube((0.65, y, -h * 0.95), (0.95, y + 0.18, -h * 0.55), "t0")
    elif tab == "soda":
        y = height + 0.08
        m.cube((-0.7, y, -1.1), (0.7, y + 0.16, 0.5), "t0"); m.cube((-0.35, y + 0.16, -0.9), (0.35, y + 0.22, 0.1), "t1")
    return m, T

def fish(T, cx, cy, c, cd):
    T.ellipse("L", cx, cy, 6.5, 3.2, c)
    for i in range(4): T.rect("L", cx + 6 + i, cy - 1 - i * .7, 1, 2 + i * 1.4, c)   # 꼬리
    T.rect("L", cx - 2, cy - 4, 4, 1, c); T.rect("L", cx - 1, cy - 5, 2, 1, c)        # 등지느러미
    T.ellipse("L", cx + 0.5, cy + 1.2, 5, 1.2, cd)                                     # 배 그늘
    T.px("L", int(cx - 4), int(cy - 1), C("12304f")); T.px("L", int(cx - 5), int(cy), C("cfe2f2"))
    for i in range(3): T.px("L", int(cx - 2 + i * 2), int(cy - 2), lt(c, .4))

def canned_tuna():
    def paint(T):
        label_base(T, C("3a86cc"), C("1d4f86"))
        T.rect("L", 0, 16, 64, 4, C("e9f2f9"), .02); T.rect("L", 0, 16, 64, 1, C("ffffff"))
        for x in range(0, 64, 4): T.rect("L", x, 15, 2, 1, C("e9f2f9"))                   # 물결
        T.rect("L", 0, 20, 64, 2, C("f2c14e"), .02)
        for cx in PANELS:
            fish(T, cx + 1, 9, C("eaf3fb"), C("a9c9e4"))
            T.text("L", cx - 9, 2, 18, C("ffffff")); T.text("L", cx - 6, 17, 12, C("1d4f86"))
        T.text("L", 4, 4, 10, C("bcd8f0"), rows=3, seed=2); T.text("L", 36, 4, 10, C("bcd8f0"), rows=3, seed=3)
    m, T = can("canned_tuna", 3.6, 3.4, paint); write("canned_tuna", m)

def canned_beans():
    def paint(T):
        label_base(T, C("c0543a"), C("7a2a1a"))
        T.rect("L", 0, 3, 64, 1, C("f3e6c4")); T.rect("L", 0, 20, 64, 2, C("f3e6c4"), .02)
        for cx in PANELS:
            T.ellipse("L", cx, 12, 7, 3.5, C("efe6d2")); T.ellipse("L", cx, 11, 6, 2, C("8a3a1e"))     # 그릇 + 콩
            for dx, dy in [(-4, 10), (-2, 9), (0, 10), (2, 9), (4, 10), (-3, 11), (1, 11), (3, 11), (-1, 9)]:
                T.px("L", cx + dx, dy, C("d98a4a")); T.px("L", cx + dx, dy - 1, C("f2b06a"))
            T.text("L", cx - 8, 5, 16, C("fff3d6")); T.text("L", cx - 5, 17, 10, C("f3e6c4"))
        T.text("L", 4, 6, 10, C("f0b8a0"), rows=3); T.text("L", 36, 6, 10, C("f0b8a0"), rows=3)
    m, T = can("canned_beans", 2.8, 7.6, paint); write("canned_beans", m)

def canned_peaches():
    def paint(T):
        label_base(T, C("f2a24a"), C("c0641e"))
        T.rect("L", 0, 19, 64, 3, C("5a9a3a"), .02); T.rect("L", 0, 19, 64, 1, C("7cc04a"))
        for cx in PANELS:
            for ox in (-3, 3):
                T.disc("L", cx + ox, 11, 3.6, C("ffd08a")); T.disc("L", cx + ox, 11, 1.4, C("e07a2e")); T.px("L", cx + ox - 1, 9, C("fff0d0"))
            T.rect("L", cx, 5, 1, 2, C("6b4a2a")); T.rect("L", cx + 1, 5, 3, 1, C("6fae3a")); T.rect("L", cx + 2, 4, 2, 1, C("6fae3a"))
            T.text("L", cx - 8, 2, 16, C("fff6e0")); T.text("L", cx - 6, 16, 12, C("8a3a0a"))
        T.text("L", 4, 6, 10, C("ffe6c0"), rows=3); T.text("L", 36, 6, 10, C("ffe6c0"), rows=3)
    m, T = can("canned_peaches", 2.8, 7.0, paint); write("canned_peaches", m)

def canned_meat():
    """둥근 모서리 사각 깡통 (모서리 = 작은 16각 기둥 4개) + 옆에 감는 열쇠"""
    T = Tex("canned_meat"); std(T)
    T.reg("F", 0, 0, 32, 16); T.reg("S", 32, 0, 16, 16); T.reg("lidr", 48, 0, 16, 16)
    T.vgrad("F", C("9a2a38"), C("5e1420"))
    T.rect("F", 0, 13, 32, 2, C("e8c25a"), .02); T.rect("F", 0, 0, 32, 1, C("c04a58"))
    T.rect("F", 6, 4, 14, 7, C("e7a3a0"), .03); T.rect("F", 6, 4, 14, 1, C("f5c9c4")); T.rect("F", 6, 10, 14, 1, C("c97b7a"))  # 고기 덩어리
    T.rect("F", 20, 4, 5, 7, C("f0b8b0")); T.px("F", 9, 6, C("c97b7a")); T.px("F", 15, 8, C("c97b7a")); T.px("F", 12, 7, C("d98a88"))
    T.text("F", 3, 1, 26, C("ffe6a0")); T.text("F", 22, 6, 8, C("f5c9c4"), rows=2)
    T.vgrad("S", C("8a2232"), C("5e1420")); T.rect("S", 0, 13, 16, 2, C("e8c25a")); T.text("S", 2, 4, 12, C("e0a0a8"), rows=3)
    T.fill("lidr", STEEL, .02); T.rect("lidr", 1, 1, 14, 14, lt(STEEL, .15)); T.rect("lidr", 3, 3, 10, 10, dk(STEEL, .08))
    rim_tile(T, "t0"); T.fill("t1", STEEL_DD); T.fill("t2", dk(STEEL, .1), .02)
    m = Model(T)
    W, D, Hh, r = 8.0, 4.6, 4.0, 0.7
    m.box((r, 0.5, 0), (W - r, Hh - 0.5, D), {"north": "F", "south": "F", "up": "lidr", "down": "t2"})
    m.box((0, 0.5, r), (W, Hh - 0.5, D - r), {"east": "S", "west": "S", "up": "lidr", "down": "t2"})
    for (x, z) in [(r, r), (W - r, r), (r, D - r), (W - r, D - r)]: m.cyl(x, z, r, 0.5, Hh - 0.5, ("tile", "t2"), ("tile", "t2"), ("tile", "t2"))
    m.box((-0.15, Hh - 0.6, -0.15), (W + 0.15, Hh, D + 0.15), {k: "t0" for k in ("north", "south", "east", "west")} | {"up": "lidr", "down": "t2"})
    m.box((-0.15, 0, -0.15), (W + 0.15, 0.6, D + 0.15), {k: "t0" for k in ("north", "south", "east", "west")} | {"up": "t2", "down": "t2"})
    m.cube((W + 0.15, Hh - 0.45, D / 2 - 0.15), (W + 1.6, Hh - 0.25, D / 2 + 0.15), "t0")              # 열쇠
    m.cube((W + 1.6, Hh - 0.6, D / 2 - 0.7), (W + 1.9, Hh - 0.1, D / 2 + 0.7), "t0")
    write("canned_meat", m)

def soda_can():
    def paint(T):
        label_base(T, C("e03a32"), C("a41a16"))
        for x in range(64):                                                            # 흰 물결 띠 (한 바퀴)
            y = 12 + 3.2 * math.sin(x / 64 * 4 * math.pi)
            T.rect("L", x, int(y), 1, 3, C("f6f2ea")); T.px("L", x, int(y) + 3, C("d8d2c8"))
        for cx in PANELS:
            T.disc("L", cx, 6, 3, C("ffd25a")); T.disc("L", cx, 6, 1.8, C("ffe89a"))
            T.text("L", cx - 7, 18, 14, C("ffffff"))
    m, T = can("soda_can", 2.4, 7.6, paint, tab="soda")
    m.cyl(0, 0, 2.0, 7.6, 8.0, ("tile", "t0"), "top", None)                           # 위가 좁아지는 목
    write("soda_can", m)

def energy_drink():
    def paint(T):
        label_base(T, C("2a2f34"), C("121416"))
        for cx in PANELS:
            for k, dx in enumerate((-3, 0, 3)):                                         # 발톱 자국 (녹색, 창작)
                for i in range(14):
                    x = cx + dx + i * 0.35 - 2; y = 4 + i
                    T.px("L", int(x), y, C("9cf23c")); T.px("L", int(x) + 1, y, C("5ab81e"))
            T.text("L", cx - 6, 20, 12, C("9cf23c"))
        T.text("L", 4, 6, 10, C("6f7a80"), rows=4); T.text("L", 36, 6, 10, C("6f7a80"), rows=4)
    m, T = can("energy_drink", 1.9, 9.0, paint, tab="soda")
    m.cyl(0, 0, 1.6, 9.0, 9.35, ("tile", "t0"), "top", None)
    write("energy_drink", m)

def empty_can():
    T = Tex("empty_can"); std(T)
    T.vgrad("L", C("cfd5da"), C("8a9198"), noise=.03); T.shade_cols("L", .14)
    for x, y in [(6, 8), (7, 9), (20, 14), (21, 14), (38, 6), (50, 12), (51, 13), (30, 18)]: T.rect("L", x, y, 2, 2, C("8a5a3a"), .05)  # 녹
    for x in (3, 17, 33, 45, 59): T.rect("L", x, 2, 1, 18, dk(C("b9c0c6"), .12))           # 라벨 벗긴 자국
    T.fill("top", C("2b2d31"), .02); T.disc("top", 12, 12, 11, C("3c4046")); T.disc("top", 12, 12, 7, C("2b2d31"))   # 속
    bottom(T); rim_tile(T, "t0"); T.fill("t1", STEEL, .03); T.rect("t1", 0, 0, 8, 1, STEEL_L)
    m = Model(T)
    m.cyl(0, 0, 2.8, 0.55, 7.4, "L", "top", "bot")
    m.cyl(0, 0, 2.94, 6.8, 7.4, ("tile", "t0"), "top", None); m.cyl(0, 0, 2.94, 0, 0.7, ("tile", "t0"), "bot", "bot")
    m.cube((-2.3, 7.3, 2.7), (2.3, 11.6, 2.86), "t1")                                     # 들린 뚜껑 (세워짐)
    m.cube((-1.6, 11.6, 2.7), (1.6, 12.0, 2.86), "t1")
    write("empty_can", m)

def butane_canister():
    T = Tex("butane_canister"); std(T)
    T.vgrad("L", C("f4f2ec"), C("d8d4ca")); T.rect("L", 0, 8, 64, 8, C("e0742e"), .02); T.rect("L", 0, 8, 64, 1, C("f29a5a"))
    for cx in PANELS:
        T.rect("L", cx - 1, 9, 3, 6, C("ffffff")); T.ellipse("L", cx, 10, 2, 2.2, C("ffd25a")); T.px("L", cx, 10, C("ffffff"))   # 불꽃 표시
        T.text("L", cx - 7, 3, 14, C("c0461a")); T.text("L", cx - 7, 18, 14, C("8a8478"), rows=2)
    T.text("L", 4, 4, 10, C("b0aa9c"), rows=5); T.text("L", 36, 4, 10, C("b0aa9c"), rows=5)
    T.shade_cols("L", .1)
    lid(T, "top"); bottom(T); rim_tile(T, "t0"); T.fill("t1", C("2a2d31")); T.fill("t2", C("e0742e"), .02)
    m = Model(T)
    m.cyl(0, 0, 1.7, 0.5, 10.0, "L", "top", "bot")
    m.cyl(0, 0, 1.8, 0, 0.6, ("tile", "t0"), "bot", "bot")
    m.cyl(0, 0, 1.45, 10.0, 10.7, ("tile", "t0"), "top", None)
    m.cyl(0, 0, 1.0, 10.7, 11.2, ("tile", "t2"), ("tile", "t2"), None)                   # 주황 목
    m.cube((-0.25, 11.2, -0.8), (0.25, 11.6, 0.25), "t1")                                # 노즐
    m.cube((-0.4, 10.9, 0.9), (0.4, 11.3, 1.5), "t1")                                    # 홈 (버너에 끼우는 자리)
    write("butane_canister", m)

def bottle_water():
    T = Tex("bottled_water"); std(T)
    T.reg("B", 0, 24, 24, 16); T.reg("cap", 24, 24, 8, 8); T.reg("capt", 32, 24, 8, 8); T.reg("disc", 40, 24, 8, 8)
    water = C("a9d6ef", 140)
    T.fill("L", water, .01)
    for x in range(0, 64, 4): T.rect("L", x, 0, 1, 24, C("e8f6ff", 175))                 # 세로 반짝임
    T.rect("L", 0, 7, 64, 9, C("2a7fd0", 255), .02); T.rect("L", 0, 7, 64, 1, C("5da3e6", 255)); T.rect("L", 0, 15, 64, 1, C("1d5a99", 255))
    for cx in PANELS:
        for i in range(5): T.rect("L", cx - 4 + i, 12 - abs(2 - i), 1, 1, C("ffffff", 255))   # 산 그림
        T.rect("L", cx - 6, 13, 12, 1, C("ffffff", 255)); T.text("L", cx - 6, 9, 12, C("d0e8ff", 255))
    T.fill("B", C("8ec3e0", 150), .01)
    T.fill("cap", C("2a63b8"), .02)
    for x in range(0, 8, 2): T.rect("cap", x, 0, 1, 8, C("1d4a8a"))                       # 뚜껑 홈
    T.fill("capt", C("3a73c8")); T.disc("capt", 4, 4, 3, C("4f86d6"))
    T.fill("disc", C("c8e6f8", 150)); T.disc("disc", 4, 4, 3.5, C("e8f6ff", 160))
    m = Model(T)
    m.cyl(0, 0, 2.3, 0.2, 2.4, "L", ("tile", "disc"), ("tile", "disc"), v=(0, .25))
    m.cyl(0, 0, 2.15, 2.4, 2.8, ("tile", "B"), None, None)                               # 잘록한 골
    m.cyl(0, 0, 2.3, 2.8, 6.6, "L", None, None, v=(.25, .75))
    m.cyl(0, 0, 2.15, 6.6, 7.0, ("tile", "B"), None, None)
    m.cyl(0, 0, 2.3, 7.0, 8.4, "L", ("tile", "disc"), None, v=(.75, 1))
    m.cyl(0, 0, 1.75, 8.4, 9.1, ("tile", "B"), ("tile", "disc"), None)                   # 어깨
    m.cyl(0, 0, 1.15, 9.1, 9.8, ("tile", "B"), ("tile", "disc"), None)
    m.cyl(0, 0, 0.85, 9.8, 10.4, ("tile", "B"), None, None)
    m.cyl(0, 0, 1.0, 10.4, 11.6, ("tile", "cap"), ("tile", "capt"), ("tile", "cap"))
    write("bottled_water", m, translucent=True)

def cooking_oil():
    T = Tex("cooking_oil"); std(T)
    T.reg("B", 0, 24, 24, 16); T.reg("cap", 24, 24, 8, 8); T.reg("capt", 32, 24, 8, 8); T.reg("hd", 40, 24, 8, 8)
    oil = C("e8c23a", 200)
    T.vgrad("L", C("f2d45a", 210), C("c89a1c", 220))
    for x in range(0, 64, 5): T.rect("L", x, 0, 1, 24, C("fff0a0", 200))
    T.rect("L", 0, 6, 64, 11, C("2f8a3a", 255), .02); T.rect("L", 0, 6, 64, 1, C("5ab85a", 255)); T.rect("L", 0, 16, 64, 1, C("1d5a24", 255))
    for cx in PANELS:
        T.ellipse("L", cx, 11, 2.2, 3.2, C("f7e48a", 255)); T.px("L", cx, 9, C("ffffff", 255))     # 기름 방울
        T.text("L", cx - 7, 8, 5, C("e8f5d0", 255)); T.text("L", cx + 3, 13, 5, C("e8f5d0", 255))
    T.fill("B", oil, .01); T.fill("cap", C("2f8a3a"), .02); T.fill("capt", C("3a9a44")); T.disc("capt", 4, 4, 2.5, C("5ab85a")); T.fill("hd", C("2f8a3a"), .03)
    m = Model(T)
    m.cyl(0, 0, 2.1, 0, 7.0, "L", ("tile", "B"), ("tile", "B"))
    m.cyl(0, 0, 1.5, 7.0, 8.0, ("tile", "B"), ("tile", "B"), None)
    m.cyl(0, 0, 0.8, 8.0, 9.2, ("tile", "B"), None, None)
    m.cyl(0, 0, 0.95, 9.2, 10.3, ("tile", "cap"), ("tile", "capt"), ("tile", "cap"))
    m.cube((1.9, 5.0, -0.45), (2.6, 7.4, 0.45), "hd"); m.cube((1.4, 7.2, -0.45), (2.6, 7.6, 0.45), "hd"); m.cube((1.4, 4.8, -0.45), (2.6, 5.2, 0.45), "hd")  # 손잡이
    write("cooking_oil", m, translucent=True)

CANS = {"canned_tuna": canned_tuna, "canned_beans": canned_beans, "canned_peaches": canned_peaches, "canned_meat": canned_meat,
        "soda_can": soda_can, "energy_drink": energy_drink, "empty_can": empty_can, "butane_canister": butane_canister,
        "bottled_water": bottle_water, "cooking_oil": cooking_oil}
ALL = dict(CANS)

# ───────────────────────────────────────────── 포장 식품 (앞면 그림이 부푼 겹마다 이어지게)
def pouch_layout(T):
    T.reg("F", 0, 0, 28, 40); T.reg("K", 28, 0, 28, 40); T.reg("S", 56, 0, 8, 40)
    T.reg("cr", 0, 40, 32, 8); T.reg("tp", 32, 40, 16, 8)
    for i in range(6): T.reg(f"t{i}", 48 + (i % 2) * 8, 40 + (i // 2) * 8, 8, 8)
    for i in range(6): T.reg(f"u{i}", i * 8, 56, 8, 8)

def pouch(m, T, w, h, d, crimp=0.9, puff=0.35):
    """몸통 + 부푼 겹 2단 + 위·아래 열봉합. 앞(북)·뒤(남)는 F·K 그림을 겹 크기만큼 잘라 붙임"""
    def face(x0, x1, y0, y1, key):
        return (key, x0 / w, 1 - y1 / h, x1 / w, 1 - y0 / h)
    def layer(x0, x1, y0, y1, z0, z1):
        m.box((x0, y0, z0), (x1, y1, z1), {"north": face(w - x1, w - x0, y0, y1, "F"), "south": face(x0, x1, y0, y1, "K"),
                                           "east": "S", "west": "S", "up": "tp", "down": "tp"})
    layer(0, w, crimp, h - crimp, 0, d)
    layer(w * 0.06, w * 0.94, crimp + 0.5, h - crimp - 0.5, -puff, d + puff)
    layer(w * 0.16, w * 0.84, crimp + 1.4, h - crimp - 1.4, -puff * 1.8, d + puff * 1.8)
    for y0, y1 in ((h - crimp, h), (0, crimp)):
        m.box((-0.15, y0, d * 0.3), (w + 0.15, y1, d * 0.7), {"north": "cr", "south": "cr", "east": "cr", "west": "cr", "up": "cr", "down": "cr"})

def crimp_tile(T, c):
    T.fill("cr", c, .02)
    for x in range(0, 32, 2): T.rect("cr", x, 0, 1, 8, dk(c, .22))
    T.rect("cr", 0, 0, 32, 1, lt(c, .3))

def mre():
    T = Tex("mre"); pouch_layout(T)
    tan = C("9a8a5e")
    for k in ("F", "K", "S"): T.vgrad(k, lt(tan, .08), dk(tan, .12), noise=.035)
    T.fill("tp", tan, .03); crimp_tile(T, C("b0a070"))
    T.rect("F", 4, 8, 20, 12, C("3d3524"), .02); T.rect("F", 5, 9, 18, 1, C("d8cfa8"))
    T.text("F", 6, 11, 16, C("d8cfa8"), rows=3, gap=3); T.text("F", 4, 24, 20, C("4d4430"), rows=4, gap=3, seed=4)
    for x in range(6, 22): T.rect("F", x, 36, 1, 3 if x % 3 else 2, C("2a251a"))        # 바코드
    T.text("K", 4, 6, 20, C("4d4430"), rows=9, gap=3, seed=7)
    m = Model(T); pouch(m, T, 6.5, 10, 1.6); write("mre", m)

def hardtack():
    T = Tex("hardtack"); pouch_layout(T)
    ol = C("6e7a48")
    for k in ("F", "K", "S"): T.vgrad(k, lt(ol, .1), dk(ol, .15), noise=.03)
    T.fill("tp", ol); crimp_tile(T, C("8f9c62"))
    T.rect("F", 5, 12, 18, 14, C("c8d0b8", 255), .01); T.rect("F", 5, 12, 18, 1, C("e8f0dc"))  # 창
    for (x, y) in [(6, 13), (13, 14), (8, 19), (15, 19)]:
        T.rect("F", x, y, 6, 5, C("d9a95e"), .03); T.rect("F", x, y, 6, 1, C("ecc584")); T.px("F", x + 2, y + 2, C("8e5f26")); T.px("F", x + 4, y + 2, C("8e5f26"))
    T.text("F", 5, 4, 18, C("e8ecd0"), rows=2); T.text("F", 5, 30, 18, C("4c5530"), rows=2, seed=3)
    T.text("K", 4, 6, 20, C("4c5530"), rows=8, seed=5)
    bis = "t0"; T.fill(bis, C("d9a95e"), .04); T.rect(bis, 0, 0, 8, 1, C("ecc584")); T.rect(bis, 0, 7, 8, 1, C("a8783a"))
    T.px(bis, 2, 3, C("8e5f26")); T.px(bis, 5, 3, C("8e5f26")); T.px(bis, 2, 5, C("8e5f26")); T.px(bis, 5, 5, C("8e5f26"))
    m = Model(T); pouch(m, T, 5.2, 7.6, 1.6)
    for (x, y, z) in [(5.8, 0, -0.4), (6.2, 0.8, 0.5), (5.6, 0, 2.0)]: m.cube((x, y, z), (x + 2.4, y + 0.8, z + 2.4), bis)
    write("hardtack", m)

def energy_bar():
    T = Tex("energy_bar"); pouch_layout(T)
    g = C("2f8a5a")
    for k in ("F", "K", "S"): T.vgrad(k, lt(g, .12), dk(g, .2), noise=.025)
    T.fill("tp", g); crimp_tile(T, C("c0c8cc"))
    for y in range(40): T.px("F", 9 + int(4 * math.sin(y / 5)), y, C("f2e27a")); T.px("F", 10 + int(4 * math.sin(y / 5)), y, C("f2e27a"))
    T.text("F", 15, 10, 10, C("e8fff0"), rows=6, gap=3); T.rect("F", 4, 30, 20, 6, C("f2e27a")); T.text("F", 5, 32, 18, C("2f5a3a"))
    T.text("K", 4, 6, 20, C("a0d8b8"), rows=9, seed=2)
    m = Model(T); pouch(m, T, 3.0, 10.5, 1.3, crimp=0.9, puff=0.25); write("energy_bar", m)

def potato_chips():
    T = Tex("potato_chips"); pouch_layout(T)
    y = C("f0c030")
    for k in ("F", "K", "S"): T.vgrad(k, lt(y, .15), dk(y, .15), noise=.02)
    T.fill("tp", y); crimp_tile(T, C("c9cfd4"))
    T.rect("F", 0, 6, 28, 6, C("c0392b"), .02); T.rect("F", 0, 6, 28, 1, C("e05a4a")); T.text("F", 3, 8, 22, C("fff0c0"))
    for (cx, cy, r) in [(10, 24, 6), (18, 27, 5), (12, 31, 4.5)]:                         # 감자칩 더미
        T.ellipse("F", cx, cy, r, r * 0.7, C("f6dd8a")); T.ellipse("F", cx - 1, cy - 1, r * 0.6, r * 0.4, C("fff0b0"))
        T.px("F", int(cx + 1), int(cy + 1), C("d9b25a")); T.px("F", int(cx - 2), int(cy), C("d9b25a"))
    T.text("K", 4, 6, 20, C("9a7a1a"), rows=9, seed=4)
    m = Model(T); pouch(m, T, 7.0, 9.5, 2.0, puff=0.7); write("potato_chips", m)

def instant_ramen():
    T = Tex("instant_ramen"); pouch_layout(T)
    o = C("e8742e")
    for k in ("F", "K", "S"): T.vgrad(k, lt(o, .1), dk(o, .2), noise=.02)
    T.fill("tp", o); crimp_tile(T, C("c9cfd4"))
    T.rect("F", 0, 3, 28, 7, C("c0291b"), .02); T.text("F", 3, 5, 22, C("ffe08a"))
    T.ellipse("F", 14, 25, 11, 8, C("f4f1e8")); T.ellipse("F", 14, 23, 9.5, 5, C("c8642e"))     # 그릇 + 국물
    for i in range(8): T.rect("F", 6 + i * 2, 21 + (i % 2), 2, 1, C("f2d47a")); T.rect("F", 7 + i * 2, 24 - (i % 2), 1, 1, C("f2d47a"))
    T.px("F", 10, 22, C("5a9a3a")); T.px("F", 17, 23, C("5a9a3a")); T.px("F", 13, 21, C("f6f2e6")); T.px("F", 14, 21, C("f2b322"))
    T.text("F", 4, 35, 20, C("ffe0c0"), rows=1)
    T.text("K", 4, 6, 20, C("ffd0a0"), rows=9, seed=6)
    m = Model(T); pouch(m, T, 8.5, 8.0, 1.6, puff=0.3); write("instant_ramen", m)

def sack(name, base, art, tie):
    T = Tex(name); pouch_layout(T)
    for k in ("F", "K", "S"): T.vgrad(k, lt(base, .05), dk(base, .15), noise=.04)
    for y in range(0, 40, 3): T.rect("S", 0, y, 8, 1, dk(base, .1))                      # 직물 결
    T.fill("tp", base, .04); T.fill("cr", base, .05); art(T)
    T.fill("t0", tie, .05); T.rect("t0", 0, 0, 8, 1, lt(tie, .3))
    m = Model(T)
    w, h, d = 6.0, 7.5, 3.4
    pouch(m, T, w, h, d, crimp=0.01, puff=0.3)
    m.cube((w / 2 - 1.6, h, d / 2 - 1.0), (w / 2 + 1.6, h + 0.8, d / 2 + 1.0), "tp")           # 묶은 윗부분
    m.cube((w / 2 - 1.0, h + 0.8, d / 2 - 0.6), (w / 2 + 1.0, h + 2.0, d / 2 + 0.6), "tp")
    m.cube((w / 2 - 1.2, h + 0.7, d / 2 - 0.8), (w / 2 + 1.2, h + 1.1, d / 2 + 0.8), "t0")
    write(name, m)
def rice_art(T):
    T.rect("F", 3, 14, 22, 14, C("2a63b8"), .02); T.rect("F", 3, 14, 22, 1, C("4f86d6"))
    for (x, y) in [(10, 20), (13, 19), (16, 20), (12, 22), (15, 22)]: T.ellipse("F", x, y, 1.2, 0.8, C("ffffff"))
    T.text("F", 5, 25, 18, C("d0e0ff")); T.text("F", 4, 6, 20, C("8a8478"), rows=2)
def flour_art(T):
    T.rect("F", 3, 16, 22, 10, C("c0392b"), .02); T.text("F", 5, 18, 18, C("fff0e0"), rows=2, gap=4)
    T.ellipse("F", 14, 9, 4, 3, C("e8d8a8")); T.rect("F", 13, 5, 2, 4, C("b8a060"))         # 밀 이삭
    T.text("F", 4, 32, 20, C("a89878"), rows=2)

def chocolate_bar():
    T = Tex("chocolate_bar"); pouch_layout(T)
    ch, chd, chl = C("6b3a1f"), C("4a2614"), C("8a5230")
    T.fill("t0", ch, .03); T.rect("t0", 0, 0, 8, 1, chl); T.rect("t0", 0, 0, 1, 8, chl); T.rect("t0", 0, 7, 8, 1, chd); T.rect("t0", 7, 0, 1, 8, chd)
    T.fill("t1", chd, .03)
    T.fill("F", C("c0302c"), .02); T.rect("F", 0, 0, 28, 1, C("e05a50")); T.text("F", 4, 10, 20, C("f2d47a"), rows=2, gap=4)
    T.ellipse("F", 14, 24, 7, 4, C("f2d47a")); T.ellipse("F", 14, 24, 5, 2.4, C("c0302c")); T.text("F", 10, 24, 8, C("f2d47a"))
    T.fill("K", C("a82420"), .02); T.text("K", 4, 6, 20, C("f0a0a0"), rows=9)
    T.fill("S", C("a82420")); T.fill("tp", C("c0302c")); T.fill("t2", C("d9dde0"), .03); T.rect("t2", 0, 0, 8, 1, C("ffffff"))
    m = Model(T)
    m.cube((0, 0, 0), (4.2, 4.8, 1.0), "t1")                                                  # 초콜릿 판
    for i in range(2):
        for j in range(3):
            m.cube((0.25 + i * 2.0, 0.25 + j * 1.5, -0.3), (1.95 + i * 2.0, 1.55 + j * 1.5, 0.0), "t0")   # 볼록한 칸
            m.cube((0.25 + i * 2.0, 0.25 + j * 1.5, 1.0), (1.95 + i * 2.0, 1.55 + j * 1.5, 1.3), "t0")
    m.cube((-0.15, 4.6, -0.35), (4.35, 5.2, 1.35), "t2")                                       # 은박
    m.box((-0.3, 5.1, -0.45), (4.5, 10.5, 1.45), {"north": "F", "south": "K", "east": "S", "west": "S", "up": "tp", "down": "tp"})
    write("chocolate_bar", m)

# ───────────────────────────────────────────── 신선식품
def sliced_bread():
    T = Tex("sliced_bread"); std(T)
    T.reg("end", 0, 0, 24, 24); T.reg("side", 24, 0, 40, 20); T.reg("crown", 0, 24, 40, 16)
    crust, crd, crumb = C("b8732f"), C("7a4518"), C("f3dfae")
    T.fill("end", crumb, .03)
    for i in range(24): T.px("end", i, 0, crust); T.px("end", 0, i, crust); T.px("end", 23, i, crust); T.px("end", i, 23, crd)
    for i in range(24): T.px("end", i, 1, lt(crust, .2))
    T.speckle("end", C("e2c98f"), 40, pad=2); T.speckle("end", C("fff4d6"), 25, seed=2, pad=2)
    T.vgrad("side", lt(crust, .1), dk(crust, .2), noise=.03)
    for x in range(0, 40, 5): T.rect("side", x, 0, 1, 20, crd)                                # 자른 금
    T.vgrad("crown", C("d08a40"), C("a8642a"), noise=.04); T.speckle("crown", C("e8a45a"), 40)
    for x in range(0, 40, 5): T.rect("crown", x, 0, 1, 16, crd)
    T.fill("t0", crd, .03); T.fill("t1", crumb, .03)
    m = Model(T)
    L, W, Hh = 8.5, 5.6, 4.6
    m.box((0, 0, 0), (W, Hh, L), {"north": "end", "south": "end", "east": "side", "west": "side", "up": "crown", "down": "t0"})
    m.box((-0.3, Hh - 0.6, 0.1), (W + 0.3, Hh + 0.9, L - 0.1), {"north": ("end", 0, 0, 1, .3), "south": ("end", 0, 0, 1, .3), "east": "crown", "west": "crown", "up": "crown", "down": "t0"})
    m.box((0.5, Hh + 0.9, 0.2), (W - 0.5, Hh + 1.5, L - 0.2), {"north": ("end", 0, 0, 1, .15), "south": ("end", 0, 0, 1, .15), "east": "crown", "west": "crown", "up": "crown"})
    m.box((0.2, 0, -1.9), (W - 0.2, Hh + 1.1, -1.1), {"north": "end", "south": "end", "east": "t1", "west": "t1", "up": "crown", "down": "t0"})   # 한 장
    write("sliced_bread", m)

def rice_ball():
    T = Tex("rice_ball"); std(T)
    T.reg("R", 0, 0, 32, 32); T.reg("N", 32, 0, 32, 24); T.reg("tag", 32, 24, 16, 8)
    T.fill("R", C("f4f1e8"), .03)
    rr = random.Random(5)
    for _ in range(160):
        x, y = rr.randint(0, 31), rr.randint(0, 31)
        T.px("R", x, y, C("ffffff")); T.px("R", x + 1, y, C("e6e0d0"))
    T.fill("N", C("1f2a22"), .03)
    for y in range(0, 24, 3): T.rect("N", 0, y, 32, 1, C("2a3a2e"))
    T.speckle("N", C("3e5546"), 30)
    T.fill("tag", C("c0302c")); T.text("tag", 2, 3, 12, C("ffffff"))
    m = Model(T)
    N, H = 22, 7.4
    for i in range(N):
        y0, y1 = i * H / N, (i + 1) * H / N
        w = 7.6 * (1 - (i + 0.6) / N) + 0.7
        f0 = y0 / H; f1 = y1 / H
        m.box((-w / 2, y0, 0.2), (w / 2, y1, 2.8), {"north": ("R", .5 - w / 16.6, 1 - f1, .5 + w / 16.6, 1 - f0), "south": ("R", .5 - w / 16.6, 1 - f1, .5 + w / 16.6, 1 - f0),
                                                  "east": "R", "west": "R", "up": "R", "down": "R"})
    m.box((-2.1, -0.06, 0.06), (2.1, 3.6, 2.94), {"north": "N", "south": "N", "down": "N", "up": "N"})     # 김
    m.cube((-0.5, 3.6, 0.06), (0.5, 4.2, 2.94), "tag")
    write("rice_ball", m)

def onion():
    T = Tex("onion"); std(T)
    T.vgrad("L", C("d29a48"), C("a8642a"), noise=.04)
    for x in range(0, 64, 4): T.rect("L", x, 0, 1, 24, C("9a5a20")); T.rect("L", x + 2, 2, 1, 18, C("e6b46a"))   # 껍질 결
    T.fill("top", C("c08a40")); T.disc("top", 12, 12, 3, C("8a6a30")); T.fill("bot", C("b07a3a")); T.disc("bot", 12, 12, 4, C("e8dcb0"))
    T.fill("t0", C("5a9a3a"), .04); T.rect("t0", 0, 0, 8, 2, C("7cc04a")); T.fill("t1", C("e8dcb0"), .05)
    m = Model(T)
    prof = []
    N, Ht, R = 14, 6.7, 3.45
    for i in range(N):                                                                     # 아래가 조금 납작한 구
        y0, y1 = i * Ht / N, (i + 1) * Ht / N
        t = ((y0 + y1) / 2 - Ht * 0.45) / (Ht * 0.55)
        prof.append((max(0.5, R * math.sqrt(max(0.0, 1 - t * t)) * (0.92 if t < 0 else 1.0)), y0, y1))
    for r, y0, y1 in prof:
        m.cyl(0, 0, r, y0, y1, "L", "top", "bot", v=(1 - y1 / 6.7, 1 - y0 / 6.7))
    m.cube((-0.3, 6.7, -0.3), (0.3, 8.6, 0.3), "t0"); m.cube((-0.2, 8.2, 0.1), (0.2, 9.2, 0.5), "t0")
    for dx in (-0.5, 0.0, 0.5): m.cube((dx - 0.12, -0.5, -0.12), (dx + 0.12, 0.05, 0.12), "t1")   # 뿌리
    write("onion", m)

def sausage():
    T = Tex("sausage"); std(T)
    T.reg("sk", 0, 0, 32, 16); T.reg("end", 32, 0, 8, 8)
    T.vgrad("sk", C("d27a5a"), C("8a3a24"), noise=.03); T.rect("sk", 0, 3, 32, 1, C("f0a07a"))
    for x in range(2, 32, 7): T.rect("sk", x, 6, 2, 1, C("7a2a18"))                       # 구운 자국
    T.fill("end", C("e8d39a")); T.disc("end", 4, 4, 3, C("c8a870"))
    m = Model(T)
    for i, z in enumerate((0, 2.4, 4.8)):
        L = 9.0 - i * 0.6
        m.box((0, 0.3, z + 0.3), (L, 1.9, z + 1.9), {"north": "sk", "south": "sk", "up": "sk", "down": "sk", "east": "end", "west": "end"})
        m.box((0.4, 0, z), (L - 0.4, 2.2, z + 2.2), {"north": "sk", "south": "sk", "up": "sk", "down": "sk"})
        m.cube((-0.4, 0.8, z + 0.8), (0.0, 1.4, z + 1.4), "end"); m.cube((L, 0.8, z + 0.8), (L + 0.4, 1.4, z + 1.4), "end")
    write("sausage", m)

# ───────────────────────────────────────────── 컵라면
def cup_noodle(name, cooked):
    T = Tex(name); std(T)
    paper = C("f3efe6")
    T.vgrad("L", lt(paper, .3), dk(paper, .08), noise=.02)
    T.rect("L", 0, 8, 64, 8, C("d23a2e"), .02); T.rect("L", 0, 8, 64, 1, C("e86a5a")); T.rect("L", 0, 15, 64, 1, C("9e2620"))
    for cx in PANELS:
        T.text("L", cx - 7, 10, 14, C("ffd15c"), rows=2, gap=3)
        T.ellipse("L", cx, 4, 6, 2.5, C("c8642e")); T.rect("L", cx - 5, 3, 10, 1, C("f2d47a"))
        T.text("L", cx - 6, 19, 12, C("a09888"))
    T.shade_cols("L", .07)
    T.fill("top", C("e7e2d7"), .02); T.disc("top", 12, 12, 12, C("f8f4ec")); T.disc("top", 12, 12, 9, C("d23a2e"), r0=7.5); T.disc("top", 12, 12, 4, C("ffd15c"))
    T.fill("bot", C("d8d2c5")); T.disc("bot", 12, 12, 9, C("e8e2d6"))
    T.reg("soup", 0, 48, 16, 16)
    T.fill("soup", C("a8642a"), .05)
    for y in range(16):
        for x in range(16):
            if (x * 3 + y * 5 + (x * y) % 7) % 9 < 4: T.px("soup", x, y, C("f2d47a") if (x + y) % 3 else C("e8c25e"))
    for (x, y, c) in [(3, 4, C("5a9a3a")), (11, 9, C("5a9a3a")), (7, 12, C("d0573a")), (12, 3, C("f6f2e6")), (13, 3, C("f2b322"))]: T.rect("soup", x, y, 2, 2, c)
    T.fill("t0", C("c9a46a"), .04); T.rect("t0", 0, 0, 8, 1, C("e0c08a")); T.fill("t1", C("f8f4ec"), .02)
    m = Model(T)
    tiers = [(1.9, 0.0, 1.5), (2.15, 1.5, 3.0), (2.4, 3.0, 4.5), (2.65, 4.5, 6.0), (2.9, 6.0, 7.4)]
    for r, y0, y1 in tiers: m.cyl(0, 0, r, y0, y1, "L", "top" if not cooked else ("tile", "soup"), "bot", v=(1 - y1 / 7.4, 1 - y0 / 7.4))
    m.cyl(0, 0, 3.05, 7.4, 7.75, ("tile", "t1"), "top" if not cooked else ("tile", "t1"), None)     # 테두리 말림
    if not cooked:
        m.cyl(0, 0, 3.0, 7.75, 7.9, ("tile", "t1"), "top", None)
        m.cube((2.9, 7.75, -0.7), (4.6, 7.9, 0.7), "t1")                                     # 뚜껑 손잡이
    else:
        m.box((-2.1, 7.6, -2.1), (2.1, 7.95, 2.1), {"up": ("soup", 0, 0, 1, 1)} | {k: "t1" for k in ("north", "south", "east", "west")})
        for (x, z, w, d) in [(-1.6, -0.6, 3.2, 0.35), (-1.2, 0.5, 2.6, 0.35), (-0.4, -1.5, 0.35, 2.4)]:
            m.cube((x, 7.95, z), (x + w, 8.25, z + d), ("soup", .1, .1, .5, .3))
        for dx in (-0.45, 0.45):
            m.box((dx - 0.18, 8.2, -5.0), (dx + 0.18, 8.55, 5.0), {k: "t0" for k in ("north", "south", "east", "west", "up", "down")}, rot=22.5, origin=(0, 8.2, 0))
    write(name, m)

# ───────────────────────────────────────────── 샌드위치 (잘린 면 그림이 계단마다 이어짐)
def tuna_sandwich():
    T = Tex("tuna_sandwich"); std(T)
    T.reg("cut", 0, 0, 32, 32); T.reg("crust", 32, 0, 16, 16); T.reg("wrap", 48, 0, 16, 16)
    T.fill("cut", C("f2dfae"), .03); T.speckle("cut", C("e2c98f"), 50)
    T.reg("fill_", 0, 32, 32, 8); T.fill("fill_", C("e8d39a"), .06); T.speckle("fill_", C("e0a890"), 30); T.speckle("fill_", C("7fae4a"), 18, seed=3)
    T.fill("crust", C("c08040"), .04); T.rect("crust", 0, 0, 16, 2, C("d89a58"))
    T.fill("wrap", C("dfe9ee", 90), .01)
    m = Model(T)
    N, H, L = 22, 7.4, 8.2
    for half, z0 in ((0, 0.0), (1, 3.1)):
        for i in range(N):
            y0, y1 = i * H / N, (i + 1) * H / N
            w = L * (1 - (i + 0.5) / N) + 0.3
            x0, x1 = (0, w) if not half else (L - w, L)
            uvs = lambda a, b: ("cut", x0 / L, 1 - y1 / H, x1 / L, 1 - y0 / H)
            m.box((x0, y0, z0), (x1, y1, z0 + 0.95), {"north": uvs(0, 0), "south": uvs(0, 0), "east": "crust", "west": "crust", "up": "crust", "down": "crust"})
            m.box((x0 + 0.12, y0, z0 + 0.95), (x1 - 0.12, y1 - 0.05, z0 + 1.75), {"east": "fill_", "west": "fill_", "up": "fill_"})
            m.box((x0, y0, z0 + 1.75), (x1, y1, z0 + 2.7), {"north": uvs(0, 0), "south": uvs(0, 0), "east": "crust", "west": "crust", "up": "crust", "down": "crust"})
    write("tuna_sandwich", m)

def spoiled_food():
    T = Tex("spoiled_food"); std(T)
    T.fill("t0", C("6f6a3a"), .07); T.speckle("t0", C("9fb07a"), 14); T.speckle("t0", C("4e2f4a"), 6, seed=2)
    T.fill("t1", C("9fb07a"), .08); T.speckle("t1", C("c8d6a2"), 14); T.speckle("t1", C("4e2f4a"), 5, seed=3)
    T.fill("t2", C("4e2f4a"), .06); T.speckle("t2", C("6a4a64"), 10)
    T.fill("t3", C("c8d6a2", 200), .05)
    m = Model(T)
    m.cyl(0, 0, 3.2, 0, 1.6, ("tile", "t0"), ("tile", "t1"), ("tile", "t0"))
    m.cyl(0.4, -0.3, 2.5, 1.6, 2.8, ("tile", "t0"), ("tile", "t1"), None)
    m.cyl(-0.6, 0.5, 1.6, 2.8, 3.6, ("tile", "t1"), ("tile", "t3"), None)
    for (x, z, r) in [(2.4, 1.6, 1.0), (-2.2, -1.4, 0.9), (1.2, -2.4, 0.7)]: m.cyl(x, z, r, 1.0, 2.2, ("tile", "t2"), ("tile", "t3"), None)
    write("spoiled_food", m)

ALL.update({"mre": mre, "hardtack": hardtack, "energy_bar": energy_bar, "potato_chips": potato_chips, "instant_ramen": instant_ramen,
            "rice_bag": lambda: sack("rice_bag", C("f1eee6"), rice_art, C("b8732f")), "flour_bag": lambda: sack("flour_bag", C("e8dcc0"), flour_art, C("bfae86")),
            "chocolate_bar": chocolate_bar, "sliced_bread": sliced_bread, "rice_ball": rice_ball, "onion": onion, "sausage": sausage,
            "cup_noodle": lambda: cup_noodle("cup_noodle", False), "cooked_cup_noodle": lambda: cup_noodle("cooked_cup_noodle", True),
            "tuna_sandwich": tuna_sandwich, "spoiled_food": spoiled_food})

# ───────────────────────────────────────────── 그릇 요리 · 접시 요리
def bowl_tex(T, kind):
    """kind: 'white' 흰 사기(파란 띠) / 'clay' 뚝배기"""
    if kind == "white":
        T.vgrad("L", C("fbfbf8"), C("d8dcdc"), noise=.01)
        T.rect("L", 0, 3, 64, 2, C("2a5aa8")); T.rect("L", 0, 6, 64, 1, C("2a5aa8"))
        for x in range(2, 64, 8): T.rect("L", x, 10, 3, 3, C("4a7ac8")); T.px("L", x + 1, 11, C("fbfbf8"))   # 무늬
        T.fill("top", C("f4f6f4")); T.disc("top", 12, 12, 12, C("fbfbf8")); T.disc("top", 12, 12, 11, C("2a5aa8"), r0=10.3)
        T.fill("bot", C("c8ccc8")); T.disc("bot", 12, 12, 7, C("b8bcb8"), r0=6)
        T.fill("t0", C("e8ece8"), .01)
    else:
        T.vgrad("L", C("5a3a26"), C("2e1c12"), noise=.04)
        for y in (4, 9, 14): T.rect("L", 0, y, 64, 1, C("3a2416"))
        T.speckle("L", C("7a5236"), 60)
        T.fill("top", C("4a2e1e")); T.disc("top", 12, 12, 12, C("6a4430"), noise=.03); T.disc("top", 12, 12, 10.5, C("3a2416"), r0=9.8)
        T.fill("bot", C("2a1a10")); T.fill("t0", C("4a2e1e"), .04)
    T.shade_cols("L", .08)

def bowl_dish(name, kind, soup, bits, mound=None, detail=None):
    """bits: [(x, z, w, h, d, 칸 색)] 건더기, mound: 쌓인 밥(색), detail: 국물 위 그림 함수"""
    T = Tex(name); std(T); bowl_tex(T, kind)
    T.reg("soup", 0, 48, 16, 16); T.fill("soup", soup, .04)
    T.reg("sd", 16, 48, 16, 16); T.fill("sd", soup, .03)
    if detail: detail(T)
    for i, c in enumerate(bits_colors := [b[5] for b in bits]):
        k = f"t{1 + i % 5}"; T.fill(k, c, .05); T.rect(k, 0, 0, 8, 2, lt(c, .25)); T.rect(k, 0, 6, 8, 2, dk(c, .2))
    m = Model(T)
    for r, y0, y1 in [(1.9, 0, 0.55), (2.8, 0.55, 1.4), (3.5, 1.4, 2.3), (4.05, 2.3, 3.2), (4.4, 3.2, 4.0)]:
        m.cyl(0, 0, r, y0, y1, "L", "top" if r > 4 else ("tile", "t0"), "bot", v=(y0 / 4.0 * 0 + max(0, 1 - y1 / 4.0), 1 - y0 / 4.0))
    m.cyl(0, 0, 4.55, 3.7, 4.02, "L", "top", None, v=(0, .2))                          # 입술 (국물보다 낮게)
    m.cyl(0, 0, 3.95, 3.9, 4.1, None, ("tile", "sd"), None)                              # 국물 (가장자리)
    m.box((-2.75, 3.95, -2.75), (2.75, 4.13, 2.75), {"up": "soup"})                      # 국물 (가운데 그림)
    if mound is not None:
        T.reg("rice", 32, 48, 16, 16); T.fill("rice", mound, .03); T.speckle("rice", C("ffffff"), 60); T.speckle("rice", dk(mound, .12), 30, seed=3)
        for r, y0, y1 in [(3.6, 3.9, 4.6), (3.1, 4.6, 5.3), (2.4, 5.3, 5.9), (1.4, 5.9, 6.3)]:
            m.cyl(0, 0, r, y0, y1, ("tile", "rice"), ("tile", "rice"), None)
    k = 0
    for (x, z, w, h, d, c, *r) in bits:
        y = 4.1 if mound is None else 6.2 - 0.5 * (abs(x + w / 2) + abs(z + d / 2)) / 2
        m.box((x, y, z), (x + w, y + h, z + d), {f: f"t{1 + k % 5}" for f in ("north", "south", "east", "west", "up", "down")},
              rot=r[0] if r else None, origin=(x + w / 2, y, z + d / 2))
        k += 1
    write(name, m)

def noodles(T):
    for y in range(16):
        for x in range(16):
            if (x * 2 + int(3 * math.sin(y * 0.9 + x * 0.3))) % 5 < 2: T.px("soup", x, y, C("f2d47a") if (x + y) % 4 else C("e0b850"))
def fish_bits(T):
    T.speckle("soup", C("f6ead8"), 20); T.speckle("soup", C("e0a888"), 10, seed=2)
def stew_bits(T):
    T.speckle("soup", lt(C("7a4320"), .2), 25); T.speckle("soup", C("e8a050"), 8, seed=4)
def red_bits(T):
    T.speckle("soup", C("e85a3a"), 30); T.speckle("soup", C("f2d47a"), 12, seed=5)
    noodles(T)

def plate(m, T):
    T.reg("plate", 32, 48, 16, 16)
    T.fill("plate", C("fbfbf8"))
    T.reg("pt", 48, 48, 16, 16); T.fill("pt", C("f4f6f4")); T.disc("pt", 8, 8, 8, C("fdfdfb")); T.disc("pt", 8, 8, 6.2, C("e4e8e6"), r0=5.6)
    m.cyl(0, 0, 3.0, 0, 0.3, ("tile", "plate"), ("tile", "pt"), ("tile", "plate"))
    m.cyl(0, 0, 5.0, 0.3, 0.7, ("tile", "plate"), "pt", ("tile", "plate"))

def plate_dish(name, build):
    T = Tex(name); std(T)
    T.reg("pt", 0, 24, 24, 24); T.fill("pt", C("f4f6f4")); T.disc("pt", 12, 12, 12, C("fdfdfb")); T.disc("pt", 12, 12, 9.4, C("e4e8e6"), r0=8.8)
    T.reg("plate", 24, 24, 8, 8); T.vgrad("plate", C("fbfbf8"), C("d8dcdc"))
    m = Model(T)
    m.cyl(0, 0, 3.0, 0, 0.3, ("tile", "plate"), "pt", ("tile", "plate"))
    m.cyl(0, 0, 5.0, 0.3, 0.7, ("tile", "plate"), "pt", ("tile", "plate"))
    build(m, T)
    write(name, m)

def tile(T, key, c, hi=.25, lo=.2, noise=.04):
    T.fill(key, c, noise); T.rect(key, 0, 0, 8, 1, lt(c, hi)); T.rect(key, 0, 7, 8, 1, dk(c, lo))

def fried_egg(m, T):
    T.reg("white", 0, 0, 24, 24); T.fill("white", C("f8f4ea"), .02); T.disc("white", 12, 12, 12, C("fbf8f0")); T.disc("white", 12, 12, 11.5, C("e8d8b0"), r0=11)
    T.reg("yolk", 24, 0, 16, 16); T.fill("yolk", C("f2a812")); T.disc("yolk", 8, 8, 8, C("f6b822")); T.disc("yolk", 6, 5, 2.5, C("ffe08a"))
    m.cyl(0, 0, 3.6, 0.7, 1.0, "white", "white", None, v=(.45, .55))
    m.cyl(0.9, 0.6, 2.6, 0.7, 1.05, "white", "white", None, v=(.45, .55))
    m.cyl(-0.3, -0.3, 1.3, 1.0, 1.5, ("tile", "yolk"), "yolk", None)
    m.cyl(-0.3, -0.3, 0.85, 1.5, 1.75, ("tile", "yolk"), "yolk", None)

def fried_sausage(m, T):
    tile(T, "t0", C("b8543a")); T.rect("t0", 1, 3, 6, 1, C("7a2a18")); tile(T, "t1", C("f2e6b8")); tile(T, "t2", C("6fae3a"))
    for (x, z, ang) in [(-3.2, -1.6, 22.5), (-0.6, 0.2, -22.5), (-2.0, -3.0, 0)]:
        m.box((x, 0.7, z), (x + 4.2, 1.9, z + 1.2), {f: "t0" for f in ("north", "south", "east", "west", "up", "down")}, rot=ang or None, origin=(x + 2.1, 0.7, z + 0.6))
    for (x, z) in [(1.4, -2.2), (2.2, 1.4), (-2.6, 2.0)]: m.cyl(x, z, 0.9, 0.7, 1.0, ("tile", "t1"), ("tile", "t1"), None)
    for (x, z) in [(0.6, 2.6), (2.8, -0.6)]: m.cube((x, 0.7, z), (x + 0.5, 1.0, z + 0.5), "t2")

def pancake(m, T):
    T.reg("pc", 0, 0, 24, 24); T.fill("pc", C("e8c27a"), .04); T.disc("pc", 12, 12, 12, C("d9a95e")); T.disc("pc", 12, 12, 11, C("eecb84"), noise=.04)
    T.speckle("pc", C("6fae3a"), 30, pad=3); T.speckle("pc", C("b8732f"), 25, seed=2, pad=3); T.speckle("pc", C("f6dca0"), 20, seed=3, pad=3)
    T.reg("pcs", 24, 0, 8, 8); T.vgrad("pcs", C("d9a95e"), C("a8742e"))
    m.cyl(0, 0, 4.0, 0.7, 1.25, ("tile", "pcs"), "pc", None)
    m.cube((2.0, 1.25, -1.0), (2.4, 1.45, 1.6), "pcs"); m.cube((-1.8, 1.25, -2.4), (-1.4, 1.45, 0.4), "pcs")   # 칼집

def grilled_spam(m, T):
    T.reg("sl", 0, 0, 16, 8); T.fill("sl", C("d98a80"), .03); T.rect("sl", 0, 0, 16, 1, C("e8a8a0"))
    for x in (2, 6, 10, 14): T.rect("sl", x, 1, 1, 6, C("6a2a1a"))                     # 석쇠 자국
    T.reg("ss", 16, 0, 8, 8); T.vgrad("ss", C("c87a70"), C("9a4a40"))
    for i, (x, z) in enumerate([(-3.4, -1.8), (-0.4, -1.8), (-1.9, 0.4)]):
        y = 0.7 + i * 0.15
        m.box((x, y, z), (x + 3.2, y + 0.75, z + 1.9), {"up": "sl", "north": "ss", "south": "ss", "east": "ss", "west": "ss", "down": "ss"})
    tile(T, "t2", C("6fae3a")); m.cube((1.6, 0.7, 1.8), (2.2, 1.0, 2.4), "t2")

def stir_fry(m, T):
    cols = [C("8a5a2a"), C("6fae3a"), C("d0573a"), C("f2d47a"), C("b8543a"), C("a86a3a")]
    for i, c in enumerate(cols): tile(T, f"t{i}", c)
    m.cyl(0, 0, 2.7, 0.7, 1.1, ("tile", "t0"), ("tile", "t5"), None); m.cyl(0.3, -0.2, 1.9, 1.1, 1.6, ("tile", "t0"), ("tile", "t0"), None)
    rr = random.Random(9)
    for k in range(14):
        a = rr.random() * 6.28; r = rr.random() * 2.6
        x, z = math.cos(a) * r - 0.4, math.sin(a) * r - 0.4
        w = 0.6 + rr.random() * 0.6
        m.cube((x, 1.1 + rr.random() * 0.4, z), (x + w, 1.6 + rr.random() * 0.4, z + 0.5 + rr.random() * 0.4), f"t{rr.randint(1, 5)}")

ALL.update({
    "cooked_rice": lambda: bowl_dish("cooked_rice", "white", C("f4f1e8"), [(-0.4, -0.3, 0.6, 0.3, 0.6, C("fbfbf8"))], mound=C("f6f3ea")),
    "fried_rice": lambda: bowl_dish("fried_rice", "white", C("e8c27a"), [(-1.6, -0.8, 0.7, 0.6, 0.7, C("f2b322")), (0.6, -1.4, 0.7, 0.6, 0.7, C("6fae3a")),
                     (0.2, 0.8, 0.7, 0.6, 0.7, C("d0573a")), (-1.0, 1.2, 0.9, 0.5, 0.8, C("f6f2e6")), (1.4, 0.2, 0.6, 0.6, 0.6, C("b8543a"))], mound=C("e8c27a")),
    "cooked_ramen": lambda: bowl_dish("cooked_ramen", "white", C("c8642e"), [(-2.2, -2.6, 0.9, 0.35, 0.9, C("5a9a3a")), (1.4, 1.2, 0.9, 0.35, 0.9, C("5a9a3a")),
                     (-1.0, 1.6, 1.6, 0.3, 0.5, C("f2d47a"), 22.5), (0.4, -2.0, 1.8, 0.3, 0.5, C("f2d47a"), -22.5)], detail=noodles),
    "egg_ramen": lambda: bowl_dish("egg_ramen", "white", C("c8642e"), [(0.2, -2.4, 2.2, 0.45, 2.2, C("f6f2e6")), (0.8, -1.8, 1.0, 0.7, 1.0, C("f2b322")),
                     (-2.4, 1.4, 0.9, 0.35, 0.9, C("5a9a3a")), (-1.6, -1.0, 1.8, 0.3, 0.5, C("f2d47a"), 22.5)], detail=noodles),
    "fish_soup": lambda: bowl_dish("fish_soup", "clay", C("d8b88a"), [(-2.2, -1.2, 2.2, 0.7, 1.4, C("f2e6d8")), (0.6, 0.4, 2.0, 0.7, 1.2, C("e8a088")),
                     (-1.0, 1.8, 0.9, 0.35, 0.9, C("5a9a3a")), (1.4, -2.4, 0.8, 0.3, 0.8, C("e85a3a"))], detail=fish_bits),
    "meat_stew": lambda: bowl_dish("meat_stew", "clay", C("7a4320"), [(-2.2, -1.0, 1.3, 0.8, 1.2, C("9a3b2e")), (0.6, 0.8, 1.3, 0.8, 1.1, C("c9752e")),
                     (-0.6, -2.6, 1.1, 0.7, 1.1, C("e8b04a")), (1.6, -1.8, 1.0, 0.7, 1.0, C("9a3b2e")), (-2.4, 1.4, 1.1, 0.7, 1.0, C("c9752e")), (0.2, 2.2, 0.8, 0.4, 0.8, C("5f8f2e"))], detail=stew_bits),
    "bean_soup": lambda: bowl_dish("bean_soup", "clay", C("b8662e"), [(-2.0, -1.5, 0.9, 0.5, 0.9, C("efe0b0")), (0.4, -2.4, 0.9, 0.5, 0.9, C("efe0b0")), (1.6, 0.4, 0.9, 0.5, 0.9, C("efe0b0")),
                     (-1.0, 1.4, 0.9, 0.5, 0.9, C("efe0b0")), (-0.4, -0.4, 1.0, 0.5, 1.0, C("e3542e")), (2.0, -1.6, 0.8, 0.4, 0.8, C("6f9a34"))], detail=stew_bits),
    "scrap_stew": lambda: bowl_dish("scrap_stew", "clay", C("c8321e"), [(0.6, -2.8, 2.0, 0.6, 1.4, C("e8a3a0")), (-2.4, -2.6, 1.6, 0.6, 1.2, C("e8a3a0")),
                     (1.6, 0.8, 0.9, 0.5, 0.9, C("efe0b0")), (-0.6, 2.4, 1.0, 0.4, 0.6, C("5a9a3a")), (-2.6, 0.4, 1.8, 0.3, 0.5, C("f2d47a"), 22.5)], detail=red_bits),
    "mixed_stew": lambda: bowl_dish("mixed_stew", "clay", C("6a5a3a"), [(-2.4, -1.4, 1.1, 0.7, 1.1, C("c9752e")), (0.4, 0.6, 1.2, 0.7, 1.1, C("9a3b2e")),
                     (-0.8, -2.6, 1.0, 0.6, 1.0, C("efe0b0")), (1.6, -1.8, 0.9, 0.5, 0.9, C("5f8f2e")), (-2.0, 1.2, 1.0, 0.6, 1.0, C("f2d47a"))], detail=stew_bits),
    "fried_egg": lambda: plate_dish("fried_egg", fried_egg), "fried_sausage": lambda: plate_dish("fried_sausage", fried_sausage),
    "pancake": lambda: plate_dish("pancake", pancake), "grilled_spam": lambda: plate_dish("grilled_spam", grilled_spam),
    "mixed_stir_fry": lambda: plate_dish("mixed_stir_fry", stir_fry),
})

# ───────────────────────────────────────────── 조리도구 · 가스버너 (아이템 + 블록)
def pot_paint(T):
    T.reg("PL", 0, 0, 64, 16); T.reg("lid", 0, 16, 24, 24); T.reg("in", 24, 16, 24, 24); T.reg("pb", 48, 16, 16, 16)
    T.vgrad("PL", C("e4e8ec"), C("8a9198"), noise=.015)
    for x in range(64):                                                                   # 결 따라 반사
        f = 1 + 0.18 * math.cos(x / 64 * 4 * math.pi - 0.5) + 0.25 * max(0, math.cos(x / 64 * 4 * math.pi - 0.5)) ** 12
        T.a[0:16, x, :3] = np.clip(T.a[0:16, x, :3] * f, 0, 255)
    T.rect("PL", 0, 4, 64, 1, C("a0a8b0")); T.rect("PL", 0, 14, 64, 1, C("6d737a"))
    T.fill("lid", C("b8c0c6")); T.disc("lid", 12, 12, 12, C("dfe4e8")); T.disc("lid", 12, 12, 11, C("9aa2a8"), r0=10.4)
    for r in (8, 5): T.disc("lid", 12, 12, r, lt(C("c8cfd4"), .2), r0=r - 0.6)
    T.fill("in", C("3c4046")); T.disc("in", 12, 12, 12, C("c8ced2")); T.disc("in", 12, 12, 10.8, C("6a7076")); T.disc("in", 12, 12, 9.8, C("4a4f55"), noise=.02)
    T.fill("pb", C("7d848b")); T.disc("pb", 8, 8, 7, C("6d737a")); T.disc("pb", 8, 8, 4, C("8a9198"), r0=3.4)
    T.reg("bk", 0, 40, 8, 8); T.vgrad("bk", C("3a3d42"), C("16181a")); T.rect("bk", 0, 1, 8, 1, C("5a5f66"))   # 손잡이
    T.reg("rv", 8, 40, 8, 8); T.fill("rv", C("d8dde0")); T.rect("rv", 0, 0, 8, 1, C("ffffff"))
def pot_geom(m, cx, y0, cz, lid=True):
    m.cyl(cx, cz, 3.0, y0, y0 + 0.35, "PL", "pb", "pb", v=(.9, 1))
    m.cyl(cx, cz, 3.25, y0 + 0.35, y0 + 4.3, "PL", "in", "pb", v=(.1, .9))
    m.cyl(cx, cz, 3.42, y0 + 4.1, y0 + 4.5, "PL", "in", None, v=(0, .1))                  # 말린 테
    for sgn in (-1, 1):                                                                    # 고리 손잡이 + 리벳
        x0 = cx + sgn * 3.25
        m.cube((min(x0, x0 + sgn * 1.4), y0 + 3.2, cz - 0.9), (max(x0, x0 + sgn * 1.4), y0 + 3.6, cz + 0.9), "bk")
        m.cube((min(x0 + sgn * 1.0, x0 + sgn * 1.4), y0 + 2.7, cz - 0.9), (max(x0 + sgn * 1.0, x0 + sgn * 1.4), y0 + 3.2, cz + 0.9), "bk")
        m.cube((min(x0, x0 + sgn * 0.25), y0 + 3.0, cz - 0.35), (max(x0, x0 + sgn * 0.25), y0 + 3.4, cz + 0.35), "rv")
    if lid: lid_geom(m, cx, y0 + 4.5, cz)
def lid_geom(m, cx, y, cz):
    m.cyl(cx, cz, 3.35, y, y + 0.25, "PL", "lid", "in", v=(0, .1))
    m.cyl(cx, cz, 2.6, y + 0.25, y + 0.55, "PL", "lid", None, v=(.1, .3))
    m.cyl(cx, cz, 1.4, y + 0.55, y + 0.75, "PL", "lid", None, v=(.3, .4))
    m.cyl(cx, cz, 0.55, y + 0.75, y + 1.35, ("tile", "bk"), ("tile", "bk"), None)          # 꼭지
    m.cyl(cx, cz, 0.9, y + 1.35, y + 1.6, ("tile", "bk"), ("tile", "bk"), ("tile", "bk"))

def pan_paint(T):
    T.reg("PL", 0, 0, 64, 16); T.reg("in", 0, 16, 24, 24); T.reg("pb", 24, 16, 24, 24)
    T.vgrad("PL", C("4a4f55"), C("1c1f22"), noise=.02); T.rect("PL", 0, 0, 64, 2, C("8a9198")); T.shade_cols("PL", .12)
    T.fill("in", C("2a2d31")); T.disc("in", 12, 12, 12, C("8a9198")); T.disc("in", 12, 12, 11, C("33373c")); T.disc("in", 12, 12, 9, C("2a2d31"), noise=.02)
    for r in (7, 4.5, 2): T.disc("in", 12, 12, r, C("3a3e44"), r0=r - .5)
    T.speckle("in", C("4a4f55"), 30, pad=4)
    T.fill("pb", C("6d737a")); T.disc("pb", 12, 12, 10, C("8a9198"), r0=8.5); T.disc("pb", 12, 12, 6, C("7d848b"), r0=5.4)
    T.reg("bk", 48, 16, 8, 8); T.vgrad("bk", C("3a3d42"), C("16181a")); T.rect("bk", 0, 1, 8, 1, C("5a5f66"))
    T.reg("rv", 56, 16, 8, 8); T.fill("rv", C("c8ced2")); T.rect("rv", 0, 0, 8, 1, C("ffffff"))
    T.reg("hl", 48, 24, 8, 8); T.fill("hl", C("16181a"))
def pan_geom(m, cx, y0, cz):
    m.cyl(cx, cz, 3.4, y0, y0 + 0.3, "PL", "in", "pb", v=(.7, 1))
    m.cyl(cx, cz, 3.75, y0 + 0.3, y0 + 0.75, "PL", "in", None, v=(.35, .7))
    m.cyl(cx, cz, 4.0, y0 + 0.75, y0 + 1.2, "PL", "in", None, v=(0, .35))
    m.cube((cx + 3.9, y0 + 0.75, cz - 0.45), (cx + 5.2, y0 + 1.15, cz + 0.45), "rv")      # 연결 쇠
    m.cube((cx + 5.2, y0 + 0.8, cz - 0.6), (cx + 10.2, y0 + 1.4, cz + 0.6), "bk")           # 손잡이
    m.cube((cx + 9.0, y0 + 1.39, cz - 0.25), (cx + 9.6, y0 + 1.41, cz + 0.25), "hl")       # 거는 구멍
    m.cube((cx + 4.4, y0 + 1.15, cz - 0.15), (cx + 4.7, y0 + 1.25, cz + 0.15), "rv")

def stove_paint(T):
    T.reg("front", 0, 0, 48, 14); T.reg("side", 48, 0, 16, 14); T.reg("back", 0, 14, 48, 14)
    T.reg("plate", 0, 28, 24, 24); T.reg("burn", 24, 28, 16, 16); T.reg("head", 40, 28, 16, 16)
    T.reg("gas", 24, 44, 16, 8); T.reg("sup", 56, 28, 8, 8); T.reg("knob", 56, 36, 8, 8); T.reg("foot", 56, 44, 8, 8)
    T.reg("bot", 0, 52, 24, 12); T.reg("edge", 24, 52, 16, 4); T.reg("lever", 40, 52, 8, 8)
    body = C("343a40")
    for k in ("front", "side", "back"): T.vgrad(k, lt(body, .12), dk(body, .25), noise=.02)
    for k in ("front", "side", "back"): T.rect(k, 0, 0, T.regions[k][2], 1, C("6a7178"))
    # 앞판: 왼쪽 가스통 문 / 가운데 통풍구 / 오른쪽 조절판
    T.rect("front", 2, 3, 17, 9, C("2a2f34")); T.rect("front", 2, 3, 17, 1, C("4a5158")); T.rect("front", 18, 3, 1, 9, C("1c1f22"))
    T.rect("front", 4, 6, 4, 3, C("e0742e")); T.rect("front", 4, 6, 4, 1, C("f29a5a"))     # 문 손잡이
    T.text("front", 10, 6, 7, C("8a9198"), rows=2)
    for x in range(21, 31, 2): T.rect("front", x, 4, 1, 7, C("16181a"))                   # 통풍구
    T.rect("front", 33, 2, 13, 10, C("c8ced2")); T.rect("front", 33, 2, 13, 1, C("eef1f3")); T.rect("front", 33, 11, 13, 1, C("8a9198"))
    for i, c in enumerate((C("4fa8ff"), C("4fa8ff"), C("f2c14e"), C("e0532e"))): T.rect("front", 35 + i * 2, 9, 1, 2, c)   # 화력 눈금
    T.ellipse("front", 39, 5, 1.6, 2.2, C("4fa8ff")); T.px("front", 39, 5, C("bfe3ff"))      # 불꽃 표시
    for x in range(1, 16, 3): T.rect("side", x, 4, 1, 6, C("16181a"))
    T.text("back", 4, 4, 40, C("6a7178"), rows=3)
    # 상판 (가운데 대칭 아님 → 축 정렬 상자에만)
    T.fill("plate", C("aab2b8"), .015)
    for y in range(24): T.rect("plate", 0, y, 24, 1, C("aab2b8") * (1 + 0.04 * math.sin(y * 1.7)) if False else mix(C("b8c0c6"), C("9aa2a8"), (y % 3) / 3))
    T.rect("plate", 0, 0, 24, 1, C("dfe4e8")); T.rect("plate", 0, 23, 24, 1, C("6d737a"))
    T.fill("burn", C("1c1f22")); T.disc("burn", 8, 8, 8, C("3a3e44")); T.disc("burn", 8, 8, 7, C("1c1f22")); T.disc("burn", 8, 8, 5, C("2a2d31"), r0=4.4)
    T.fill("head", C("b8903a")); T.disc("head", 8, 8, 8, C("c8a050"))
    for k in range(16):                                                                   # 불구멍
        a = k / 16 * 2 * math.pi; T.px("head", int(8 + 6.2 * math.cos(a)), int(8 + 6.2 * math.sin(a)), C("3a2a10"))
    T.disc("head", 8, 8, 3.5, C("8a6a2a")); T.disc("head", 8, 8, 2, C("d8b060"))
    T.fill("gas", C("2a2f34"), .02); T.rect("gas", 0, 0, 16, 1, C("4a5158")); T.rect("gas", 0, 4, 16, 1, C("1c1f22"))
    T.vgrad("sup", C("dde2e6"), C("8a9198")); T.fill("knob", C("c0302c"), .02); T.rect("knob", 0, 0, 8, 1, C("e86a5a")); T.rect("knob", 3, 1, 2, 4, C("ffffff"))
    T.fill("foot", C("16181a")); T.fill("bot", C("1c1f22"), .02); T.vgrad("edge", C("8a9198"), C("4a5158")); T.fill("lever", C("e0742e")); T.rect("lever", 0, 0, 8, 1, C("f29a5a"))

BURNER = (7.6, 4.3)           # 버너 가운데 (몸통 좌표)
SUP_Y = 5.15                   # 냄비 받침 위
def stove_geom(m):
    W, Hh, D = 12.0, 3.4, 8.6
    def face(key): return key
    m.box((0, 0.4, 0), (W, Hh, D), {"south": "front", "north": "back", "east": "side", "west": "side", "down": "bot", "up": "plate"})
    m.box((0.25, Hh, 0.25), (W - 0.25, Hh + 0.3, D - 0.25), {"north": "edge", "south": "edge", "east": "edge", "west": "edge", "up": "plate"})
    for (x, z) in [(0.9, 0.9), (W - 0.9, 0.9), (0.9, D - 0.9), (W - 0.9, D - 0.9)]: m.cyl(x, z, 0.55, 0, 0.45, ("tile", "foot"), ("tile", "foot"), ("tile", "foot"))
    m.box((0.6, Hh + 0.3, 0.7), (3.9, Hh + 0.6, D - 0.7), {"north": "gas", "south": "gas", "east": "gas", "west": "gas", "up": "gas"})   # 가스통 칸 뚜껑
    m.cube((1.6, Hh + 0.6, D - 1.6), (2.9, Hh + 0.8, D - 0.6), "lever")                                    # 잠금 손잡이
    cx, cz = BURNER
    m.cyl(cx, cz, 2.6, Hh + 0.3, Hh + 0.5, ("tile", "edge"), "burn", None)                                # 버너 받침 접시
    m.cyl(cx, cz, 1.5, Hh + 0.5, Hh + 1.0, ("tile", "sup"), "head", None)                                  # 버너 머리
    m.cyl(cx, cz, 0.8, Hh + 1.0, Hh + 1.2, ("tile", "sup"), "head", None)
    top = SUP_Y
    for side in (1, -1):                                                                                  # 냄비 받침 4개 (대각선)
        for ang in (45, -45):
            x0, x1 = (cx + 1.8, cx + 3.7) if side > 0 else (cx - 3.7, cx - 1.8)
            m.box((x0, top - 0.4, cz - 0.17), (x1, top, cz + 0.17), {k: "sup" for k in ("north", "south", "east", "west", "up", "down")}, rot=ang, origin=(cx, top, cz))
            xl = (cx + 3.35, cx + 3.7) if side > 0 else (cx - 3.7, cx - 3.35)
            m.box((xl[0], Hh + 0.3, cz - 0.17), (xl[1], top, cz + 0.17), {k: "sup" for k in ("north", "south", "east", "west", "up", "down")}, rot=ang, origin=(cx, top, cz))
    m.box((9.1, 0.9, D), (10.9, 2.7, D + 0.6), {k: "knob" for k in ("north", "south", "east", "west", "up", "down")})   # 조절 손잡이
    m.box((9.5, 1.3, D + 0.6), (10.5, 2.3, D + 1.0), {k: "knob" for k in ("north", "south", "east", "west", "up", "down")})

def flame_tex():
    """움직이는 불꽃 (16×16 4장) + .mcmeta"""
    N = 16
    im = np.zeros((N * 4, N, 4), float)
    rr = random.Random(3)
    for f in range(4):
        for x in range(N):
            hgt = 9 + 4 * math.sin(x * 0.9 + f * 1.6) + rr.random() * 2
            for y in range(N):
                yy = N - 1 - y
                if yy < hgt:
                    t = yy / hgt
                    c = mix(C("1d5ad8", 230), C("8fd0ff", 210), t) if t < .75 else mix(C("bfe3ff", 180), C("ffffff", 60), (t - .75) * 4)
                    if x in (0, N - 1): c = c * np.array([1, 1, 1, .4])
                    im[f * N + y, x] = c
    Image.fromarray(np.clip(im, 0, 255).astype(np.uint8), "RGBA").save(f"{RES}/textures/item/food3d/stove_flame.png")
    json.dump({"animation": {"frametime": 2, "interpolate": True}}, open(f"{RES}/textures/item/food3d/stove_flame.png.mcmeta", "w"))

def cooking_pot():
    T = Tex("cooking_pot"); std_free = None; pot_paint(T)
    m = Model(T); pot_geom(m, 0, 0, 0, lid=True); write("cooking_pot", m)
def frying_pan():
    T = Tex("frying_pan"); pan_paint(T)
    m = Model(T); pan_geom(m, 0, 0, 0); write("frying_pan", m)
def camp_stove_item():
    T = Tex("camp_stove"); stove_paint(T)
    m = Model(T); stove_geom(m); write("camp_stove", m)

def block_models():
    """설치한 버너 블록: 몸통 / 냄비(뚜껑 없음) / 냄비 뚜껑(끓일 때) / 팬 / 불꽃 + 블록 상태"""
    os.makedirs(f"{RES}/models/block", exist_ok=True)
    flame_tex()
    T = Tex("camp_stove"); stove_paint(T)
    m = Model(T); stove_geom(m)
    d = m.floor()
    bx, by, bz = BURNER[0] + d[0], SUP_Y + d[1], BURNER[1] + d[2]
    def save(name, model, tex, translucent=False):
        j = {"textures": {"t": f"encroach:item/food3d/{tex}", "particle": f"encroach:item/food3d/{tex}"}, "elements": model.el}
        if translucent: j["render_type"] = "minecraft:translucent"
        json.dump(j, open(f"{RES}/models/block/{name}.json", "w"), indent=1)
    save("camp_stove", m, "camp_stove")
    Tp = Tex("cooking_pot"); pot_paint(Tp)
    mp = Model(Tp); pot_geom(mp, bx, by, bz, lid=False); save("camp_stove_pot", mp, "cooking_pot")
    ml = Model(Tp); lid_geom(ml, bx, by + 4.5, bz); save("camp_stove_pot_lid", ml, "cooking_pot")
    Tn = Tex("frying_pan"); pan_paint(Tn)
    mn = Model(Tn); pan_geom(mn, bx, by, bz); save("camp_stove_pan", mn, "frying_pan")
    # 불꽃: 버너 머리 둘레 혀 8개 (판 두 장씩 엇갈림)
    Tf = Tex("stove_flame", 16); Tf.reg("f", 0, 0, 16, 16)
    mf = Model(Tf)
    hy = by - (SUP_Y - 3.4 - 1.0)                                                       # 버너 머리 위
    for k in range(8):
        a = k * math.pi / 4
        x, z = bx + math.cos(a) * 1.35, bz + math.sin(a) * 1.35
        if k % 2 == 0:
            mf.box((x - 0.45, hy - 0.2, z - 0.01), (x + 0.45, hy + 0.9, z + 0.01), {"north": [0, 0, 16, 16], "south": [0, 0, 16, 16]})
            mf.box((x - 0.01, hy - 0.2, z - 0.45), (x + 0.01, hy + 0.9, z + 0.45), {"east": [0, 0, 16, 16], "west": [0, 0, 16, 16]})
        else:
            mf.box((x - 0.45, hy - 0.2, z - 0.01), (x + 0.45, hy + 0.9, z + 0.01), {"north": [0, 0, 16, 16], "south": [0, 0, 16, 16]}, rot=45, origin=(x, hy, z))
            mf.box((x - 0.45, hy - 0.2, z - 0.01), (x + 0.45, hy + 0.9, z + 0.01), {"north": [0, 0, 16, 16], "south": [0, 0, 16, 16]}, rot=-45, origin=(x, hy, z))
    json.dump({"textures": {"t": "encroach:item/food3d/stove_flame", "particle": "encroach:item/food3d/stove_flame"}, "elements": mf.el,
               "render_type": "minecraft:translucent"}, open(f"{RES}/models/block/camp_stove_flame.json", "w"), indent=1)
    rot = {"south": 0, "west": 90, "north": 180, "east": 270}
    parts = []
    for f, y in rot.items():
        parts.append({"when": {"facing": f}, "apply": {"model": "encroach:block/camp_stove", "y": y}})
        parts.append({"when": {"facing": f, "tool": "pot"}, "apply": {"model": "encroach:block/camp_stove_pot", "y": y}})
        parts.append({"when": {"facing": f, "tool": "pot", "lit": "true"}, "apply": {"model": "encroach:block/camp_stove_pot_lid", "y": y}})
        parts.append({"when": {"facing": f, "tool": "pan"}, "apply": {"model": "encroach:block/camp_stove_pan", "y": y}})
        parts.append({"when": {"facing": f, "lit": "true"}, "apply": {"model": "encroach:block/camp_stove_flame", "y": y}})
    json.dump({"multipart": parts}, open(f"{RES}/blockstates/camp_stove.json", "w"), indent=1)
    print("burner(block) at", round(bx, 2), round(by, 2), round(bz, 2), "flame y", round(hy, 2))

ALL.update({"cooking_pot": cooking_pot, "frying_pan": frying_pan, "camp_stove": camp_stove_item, "_block": block_models})

if __name__ == "__main__":
    names = sys.argv[1:] or list(ALL)
    for n in names: ALL[n]()
    print(len(names), "done")

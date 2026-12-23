"""잠식 전기 (12/8) 블록 · 아이템 자원 만들기: 모델 · 그림 · 블록 상태 · 아이템 모델 · 언어 · 조합법 · 드롭 · 태그 · 미리보기.
 python3 tools/electric/build.py  →  /tmp/elec_*.png 미리보기
 단자 색: 빨강 = 입력(IN), 파랑 = 출력(OUT) — Spec.java 의 단자 자리와 같은 곳에 작은 상자로."""
import sys, json, os, collections, math
sys.path.insert(0, "/home/claude/encroach/tools/electric")
from blockmodel import *

DATA = "/home/claude/encroach/src/main/resources/data"
M = collections.OrderedDict()        # 이름 → 함수(on) → BM
def model(fn): M[fn.__name__] = fn; return fn

BLACK, DARK, STEEL, GRAY = C("1e1f22"), C("34383c"), C("8e969c"), C("5a6066")
RED, BLUE, YEL, GLASS = C("c8302a"), C("2a64d0"), C("e8b820"), C("a8c8d8", 150)

def term(b, x, y, z, red, face="S", r=1.0):
    """단자 상자 (단자 점이 바깥쪽 끝)"""
    if face == "S": b.el((x - r, y - r, z - 1.2), (x + r, y + r, z), terminal(red))
    elif face == "N": b.el((x - r, y - r, z), (x + r, y + r, z + 1.2), terminal(red))
    elif face == "U": b.el((x - r, y - 1.2, z - r), (x + r, y, z + r), terminal(red))
    elif face == "W": b.el((x, y - r, z - r), (x + 1.2, y + r, z + r), terminal(red))
    elif face == "E": b.el((x - 1.2, y - r, z - r), (x, y + r, z + r), terminal(red))

# ═════════════════════════════════════════════ 발전
@model
def gas_generator(on):
    b = BM("gas_generator", 128)
    PIPE = C("2a2c30")
    for (x, z) in ((1, 1), (14, 1), (1, 14), (14, 14)): b.el((x, 0, z), (x + 1, 13, z + 1), flat(PIPE))       # 관 틀
    for z in (1, 14): b.el((1, 12, z), (15, 13, z + 1), flat(PIPE))
    for x in (1, 14): b.el((x, 12, 2), (x + 1, 13, 14), flat(PIPE))
    b.el((1, 0, 2), (15, 1, 14), flat(DARK))
    b.el((3, 1, 4), (13, 7, 13), {"all": steel(C("3e4246")), "north": lambda f, k: (steel(C("3e4246"))(f, k), [f.px(x, 2, C("1a1a1c")) for x in range(1, f.w - 1, 2)])})   # 엔진
    tank = C("b8262a")
    def tankp(f, k):
        f.fill(tank); f.row(0, lt(tank, .25)); f.row(f.h - 1, dk(tank, .3))
        if k == "up": f.rect(f.w - 4, 2, 2, 2, C("1a1a1c")); f.px(f.w - 4, 2, C("8a8a8a"))
        if k == "north": f.rect(2, 1, 6, 1, lt(tank, .15))
    b.el((3, 7, 3), (13, 11.5, 12), tankp)                                                                    # 연료 탱크
    def panel(f, k):
        f.fill(C("26282c")); f.rect(1, 1, 2, 2, C("e8e8e0")); f.px(1, 1, C("1a1a1a"))                       # 콘센트
        f.rect(f.w - 3, 1, 2, 2, C("3aff6a") if on else C("2a4a30"))                                          # 작동 등
        f.rect(4, 2, 2, 1, C("c8c8c0"))
    b.el((4, 2, 2.8), (12, 6, 4), {"all": flat(C("26282c")), "north": panel})
    b.el((12.5, 4, 5), (14.5, 7, 11), steel(C("b8bcc0")))                                                    # 소음기
    b.el((13, 7, 10), (14, 11, 11), flat(C("9aa0a4")))                                                       # 배기관
    term(b, 8, 9, 16, False)
    return b
@model
def wind_turbine(on):
    b = BM("wind_turbine", 64)
    W_ = C("e8e8e2")
    b.el((4, 0, 4), (12, 1, 12), steel(C("7a8086")))
    b.el((6.5, 1, 6.5), (9.5, 11, 9.5), {"all": flat(W_, border=C("b8b8b2")), "up": None, "down": None})
    b.el((5.5, 10.5, 3), (10.5, 14.5, 12), {"all": flat(W_, border=C("b0b0aa")), "north": flat(C("c8c8c2"))})   # 발전기 몸통
    b.el((6.5, 11.5, 12), (9.5, 13.5, 14), flat(C("c8c8c2")))                                                     # 꼬리
    b.el((7.5, 12, 1.8), (8.5, 13, 3), flat(C("9a9a94")))                                                     # 축 끝 (날개는 렌더러가)
    term(b, 8, 3, 11, False)
    return b
@model
def solar_panel(on):
    b = BM("solar_panel", 128)
    b.cutout = True
    for (x, z) in ((1.5, 2), (13.5, 2), (1.5, 13), (13.5, 13)): b.el((x, 0, z), (x + 1, 4 if z < 8 else 6, z + 1), flat(C("6a7076")))
    def cells(f, k):
        f.fill(C("1a2a4a"))
        for x in range(f.w):
            for y in range(f.h):
                if x % 4 == 0 or y % 4 == 0: f.px(x, y, C("8a9aaa"))
                elif (x + y) % 7 == 0: f.px(x, y, C("2e4a7a"))
        f.row(0, C("c8ccd0")); f.row(f.h - 1, C("c8ccd0")); f.col(0, C("c8ccd0")); f.col(f.w - 1, C("c8ccd0"))
    b.el((0, 4.5, 0), (16, 5.5, 16), {"all": flat(C("b8bcc0")), "up": cells, "down": flat(C("6a7076"))}, rot=((8, 5, 8), "x", 22.5))
    b.el((6, 1, 12.5), (10, 4, 14.5), flat(C("2a2c30")))                                                     # 접속함
    term(b, 8, 3, 15.6, False)
    return b

# ═════════════════════════════════════════════ 저장 · 분배
@model
def car_battery(on):
    b = BM("car_battery", 64)
    def body(f, k):
        f.fill(C("26282c"))
        if k in ("north", "south"): f.rect(0, 3, f.w, 3, C("d8d8d0")); f.rect(1, 4, 3, 1, C("3a8a3a")); f.rect(5, 4, 5, 1, C("8a8a80"))   # 띠 · 표시 (글씨 없음)
        f.row(0, C("3a3c40"))
    b.el((2, 0, 4), (14, 8, 12), body)
    b.el((2.5, 8, 4.5), (13.5, 9, 11.5), flat(C("3a3c40")))
    term(b, 4.5, 10, 8, True, "U"); term(b, 11.5, 10, 8, False, "U")
    b.el((6.5, 9, 7.5), (9.5, 9.6, 8.5), flat(C("1a1a1a")))                                                  # 손잡이
    return b
@model
def accumulator(on):
    b = BM("accumulator", 128)
    def front(f, k):
        steel(C("6e7a80"))(f, k)
        f.rect(4, 3, 6, 9, C("101214")); [f.rect(5, 11 - i, 4, 1, C("3aff6a") if i < 6 else C("1e3a26")) for i in range(8)]   # 충전 막대
        f.rect(2, 1, 10, 1, YEL)
    b.el((1, 0, 1), (15, 16, 15), {"all": steel(C("6e7a80")), "north": front, "up": steel(C("7e8a90"))})
    for y in (2, 13): b.el((0.6, y, 0.6), (15.4, y + 1, 15.4), flat(C("2a2c30")))
    term(b, -0.5, 8, 8, True, "W"); term(b, 16.5, 8, 8, False, "E")
    return b
def junction(name, ins, outs, on):
    b = BM(name, 64)
    def face(f, k):
        steel(C("a86a3a"))(f, k)
        if k == "north":
            for i in range(3): f.px(f.w // 2 - 1 + i, f.h // 2, C("f2e8d0"))
            f.px(f.w // 2 + (1 if name == "combiner" else -1), f.h // 2 - 1, C("f2e8d0")); f.px(f.w // 2 + (1 if name == "combiner" else -1), f.h // 2 + 1, C("f2e8d0"))
    b.el((2, 2, 3), (14, 13, 13), face)
    b.el((3, 0, 4), (13, 2, 12), flat(C("4a4e52")))
    for x in ins: term(b, x, 8, 14, True)
    for x in outs: term(b, x, 8, 2, False, "N")
    return b
@model
def combiner(on): return junction("combiner", (4, 8, 12), (8,), on)
@model
def splitter(on): return junction("splitter", (8,), (4, 8, 12), on)
@model
def power_switch(on):
    b = BM("power_switch_on" if on else "power_switch", 64)
    def face(f, k):
        steel(C("c8c8c0"))(f, k)
        if k == "north": f.rect(2, 1, f.w - 4, 1, C("3aff6a") if on else C("ff4a3a"))
    b.el((4, 3, 10), (12, 13, 16), face)
    b.el((7, 6, 9), (9, 10, 10), flat(C("2a2c30")))
    lever = C("c8302a")
    b.el((7.25, 8 if on else 4, 6), (8.75, 12 if on else 8, 7.5), flat(lever), rot=((8, 8, 9.5), "x", -22.5 if on else 22.5))
    b.el((7.5, 7.5, 7.5), (8.5, 8.5, 9.5), flat(C("6a6e72")))
    term(b, 3, 8, 13, True, "W"); term(b, 13, 8, 13, False, "E")
    return b
@model
def fe_terminal(on):
    b = BM("fe_terminal", 128)
    def side(f, k):
        casing(C("b06a3a"), C("8c8c88"))(f, k)
        if k in ("north", "south", "east", "west"): f.rect(5, 5, 6, 6, C("d8a83a")); f.rect(7, 7, 2, 2, C("3a2a1a"))   # FE 접점 판
    b.el((1, 0, 1), (15, 15, 15), side)
    term(b, 4.5, 16, 8, True, "U"); term(b, 11.5, 16, 8, False, "U")
    return b

# ═════════════════════════════════════════════ 사용
@model
def electric_lamp(on):
    b = BM("electric_lamp_on" if on else "electric_lamp", 64)
    b.el((5.5, 15, 5.5), (10.5, 16, 10.5), flat(C("4a4e52")))
    b.el((7.5, 12, 7.5), (8.5, 15, 8.5), flat(C("2a2c30")))
    shade = C("3a6a4a")
    b.el((4, 10, 4), (12, 12, 12), {"all": flat(shade, border=dk(shade, .3)), "down": flat(C("e8e8e0") if on else C("9a9a90"))})
    b.el((5, 9, 5), (11, 10, 11), flat(shade))
    bulb = C("fff2b0") if on else C("b8b8a8")
    b.el((6, 6, 6), (10, 9, 10), flat(bulb, border=dk(bulb, .15)), shade=not on)
    term(b, 8, 16.6, 8, True, "U", r=0.8)
    return b
@model
def floodlight(on):
    b = BM("floodlight_on" if on else "floodlight", 64)
    b.el((5, 0, 5), (11, 1.5, 11), flat(C("2a2c30")))
    b.el((7, 1.5, 7), (9, 5, 9), flat(C("3a3e42")))
    for x in (3.5, 11.5): b.el((x, 4, 6.5), (x + 1, 10, 8.5), flat(C("3a3e42")))                           # 멍에
    def head(f, k):
        f.fill(C("2e3236"))
        if k == "north":
            f.fill(C("c8c8c0")); f.rect(1, 1, f.w - 2, f.h - 2, C("fff8d0") if on else C("8a9098"))
            for x in range(2, f.w - 2, 2): f.col(x, C("ffffff") if on else C("aab0b8"))
    b.el((4.5, 5, 4), (11.5, 12, 10), head, shade=True)
    b.el((5.5, 6, 10), (10.5, 11, 11), flat(C("1e2024")))                                                    # 방열판
    b.el((7, 1, 11), (9, 3, 12.6), flat(C("1e2024")))
    term(b, 8, 2, 13, True)
    return b
@model
def fence_energizer(on):
    b = BM("fence_energizer_on" if on else "fence_energizer", 64)
    case = C("4a6a3a")
    def front(f, k):
        f.fill(case); f.row(0, lt(case, .2))
        tri = [(4, 1), (3, 2), (5, 2), (2, 3), (6, 3), (1, 4), (7, 4), (1, 5), (2, 5), (3, 5), (4, 5), (5, 5), (6, 5), (7, 5)]   # 경고 삼각형
        for (x, y) in tri: f.px(x + 1, y + 1, YEL)
        f.px(5, 3, BLACK); f.px(4, 4, BLACK); f.px(5, 5, BLACK)                                              # 번개
        f.rect(f.w - 3, 2, 2, 2, C("ff3a2a") if on else C("4a1e1e"))
    b.el((3, 0, 4), (13, 12, 13), {"all": flat(case, border=dk(case, .3)), "north": front})
    for x in (5, 11): b.el((x - .5, 12, 7), (x + .5, 14, 8), flat(C("c8a83a")))                              # 울타리 단자 (장식)
    term(b, 8, 6, 14, True)
    return b
@model
def charger(on):
    b = BM("charger", 64)
    def top(f, k):
        f.fill(C("26282c")); f.rect(2, 2, f.w - 4, f.h - 4, C("3a3e44"))
        for x in range(3, f.w - 3, 2): f.col(x, C("2e3238"))
    def front(f, k): f.fill(C("26282c")); f.rect(2, 2, 2, 1, C("3aff6a")); f.rect(5, 2, 2, 1, C("1e3a26"))
    b.el((2, 0, 3), (14, 6, 13), {"all": flat(C("26282c")), "up": top, "north": front})
    term(b, 8, 4, 14, True)
    return b
@model
def electric_range(on):
    b = BM("electric_range_on" if on else "electric_range", 64)
    W_ = C("eeeeea")
    def top(f, k):
        f.fill(C("1e1f22"))
        coil = C("ff6a2a") if on else C("6a6a6e")
        cx, cy = f.w // 2, f.h // 2
        for r in (2, 4, 6):
            for a in range(0, 360, 10):
                f.px(int(cx + r * math.cos(math.radians(a))), int(cy + r * math.sin(math.radians(a))), coil)
        f.row(0, W_); f.row(f.h - 1, W_); f.col(0, W_); f.col(f.w - 1, W_)
    def front(f, k):
        f.fill(W_)
        for x in (3, 7, 11): f.rect(x, 1, 2, 2, C("2a2c30"))
        f.px(14, 1, C("ff3a2a") if on else C("5a2a2a"))
    b.el((0, 0, 0), (16, 4, 15), {"all": flat(W_, border=C("b8b8b2")), "up": top, "north": front}, shade=True)
    b.el((7, 1, 15), (9, 3, 15.4), flat(C("2a2c30")))
    term(b, 8, 2, 16, True)
    return b
@model
def alarm_siren(on):
    b = BM("alarm_siren_on" if on else "alarm_siren", 64)
    b.el((4, 0, 6), (12, 2, 13), flat(C("2a2c30")))
    body = C("b8262a")
    b.el((5, 2, 5), (11, 9, 12), flat(body, border=dk(body, .3)))
    def grille(f, k):
        f.fill(C("8a9096"))
        for y in range(1, f.h, 2): f.row(y, C("3a3e42"))
    b.el((4, 3, 2.5), (12, 10, 5), {"all": steel(C("a8acb0")), "north": grille})
    b.el((6.5, 9, 7), (9.5, 11.5, 10), flat(C("ff4a3a") if on else C("7a2a2a")), shade=not on)
    term(b, 8, 4, 13, True)
    return b

# ═════════════════════════════════════════════ Create (축 반쪽은 Create 가 그림)
def kinetic(name, motor):
    b = BM(name, 128)
    hole = lambda f, k: (casing(C("7a5a38") if not motor else C("4a5a7a"))(f, k), f.rect(5, 5, 6, 6, C("1a1a1a")), f.rect(6, 6, 4, 4, C("2a2a2a")))
    def side(f, k):
        casing(C("7a5a38") if not motor else C("4a5a7a"))(f, k)
        if not motor: f.rect(3, 4, 10, 8, C("c8703a")); [f.row(y, C("e08a4a")) for y in range(5, 12, 2)]          # 구리 코일 창
        else: [f.rect(3, y, 10, 1, C("2a2e34")) for y in range(4, 13, 2)]                                          # 냉각 핀
    b.el((0, 0, 0), (16, 16, 16), {"all": side, "north": hole, "south": casing(C("7a5a38") if not motor else C("4a5a7a")), "up": casing(C("7a5a38") if not motor else C("4a5a7a")), "down": casing(C("7a5a38") if not motor else C("4a5a7a"))})
    term(b, 8, 8, 17.2, motor)
    b.el((6, 6, 16), (10, 10, 16.4), flat(C("2a2c30")))
    return b
@model
def kinetic_generator(on): return kinetic("kinetic_generator", False)

from models_v2 import M2                # 2판 (12/8 품질)
M.clear(); M.update(M2)
HAS_ON = {"cable_junction", "gas_generator", "power_switch", "electric_lamp", "floodlight", "fence_energizer", "electric_range", "alarm_siren"}
KINETIC = {"kinetic_generator"}
DEVICES = ["gas_generator", "wind_turbine", "solar_panel", "car_battery", "accumulator", "combiner", "splitter", "power_switch", "fe_terminal",
           "electric_lamp", "floodlight", "fence_energizer", "charger", "electric_range", "alarm_siren", "cable_junction"]

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

def blockstates():
    Y = {"north": 0, "east": 90, "south": 180, "west": 270}
    for n in DEVICES:
        v = {}
        for f, y in Y.items():
            for lit in ("false", "true"):
                mn = f"encroach:block/electric/{n}" + ("_on" if lit == "true" and n in HAS_ON else "")
                d = {"model": mn}
                if y: d["y"] = y
                if n == "electric_lamp":                                         # 천장 · 벽 × 전구 있음/없음 (12/8)
                    for wall in ("false", "true"):
                        w = "_wall" if wall == "true" else ""
                        for bl in ("true", "false"):
                            m = f"encroach:block/electric/electric_lamp{w}" + (("_on" if lit == "true" else "") if bl == "true" else "_nobulb")
                            dd = {"model": m}
                            if y: dd["y"] = y
                            v[f"bulb={bl},facing={f},lit={lit},wall={wall}"] = dd
                else: v[f"facing={f},lit={lit}"] = d
        wjson(f"{RES}/blockstates/{n}.json", {"variants": v})
        wjson(f"{RES}/models/item/{n}.json", {"parent": f"encroach:block/electric/{n}"})
    for n in KINETIC:
        v = {"facing=north": {"model": f"encroach:block/electric/{n}"}, "facing=east": {"model": f"encroach:block/electric/{n}", "y": 90},
             "facing=south": {"model": f"encroach:block/electric/{n}", "y": 180}, "facing=west": {"model": f"encroach:block/electric/{n}", "y": 270},
             "facing=up": {"model": f"encroach:block/electric/{n}", "x": 270}, "facing=down": {"model": f"encroach:block/electric/{n}", "x": 90}}
        wjson(f"{RES}/blockstates/{n}.json", {"variants": v})
        wjson(f"{RES}/models/item/{n}.json", {"parent": f"encroach:block/electric/{n}"})

def fence():
    """전기 울타리: 쇠창살 모델에 철조망 그림만 바꿈"""
    from PIL import Image as I
    T = Tex(16, 16)
    for y in (2, 7, 12):                                                         # 가로 철사 3줄 + 가시
        for x in range(16): T.px(x, y, C("7a8086") if x % 3 else C("a8b0b6"))
        for x in range(2, 16, 5): T.px(x, y - 1, C("9aa2a8")); T.px(x + 1, y + 1, C("9aa2a8"))
    for y in range(16): T.px(7, y, C("5a5e62")); T.px(8, y, C("6a6e72"))       # 가운데 기둥
    T.save(f"{RES}/textures/block/electric/electric_fence.png")
    E = Tex(16, 16)
    for y in range(16): E.px(7, y, C("5a5e62")); E.px(8, y, C("6a6e72"))
    E.save(f"{RES}/textures/block/electric/electric_fence_edge.png")
    tex = {"particle": "encroach:block/electric/electric_fence", "bars": "encroach:block/electric/electric_fence", "edge": "encroach:block/electric/electric_fence_edge"}
    for part in ("post_ends", "post", "cap", "cap_alt", "side", "side_alt"):
        wjson(f"{RES}/models/block/electric/electric_fence_{part}.json", {"parent": f"minecraft:block/iron_bars_{part}", "textures": tex, "render_type": "minecraft:cutout_mipped"})
    P = lambda part: f"encroach:block/electric/electric_fence_{part}"
    wjson(f"{RES}/blockstates/electric_fence.json", {"multipart": [
        {"apply": {"model": P("post_ends")}},
        {"when": {"north": "false", "west": "false", "south": "false", "east": "false"}, "apply": {"model": P("post")}},
        {"when": {"north": "true", "west": "false", "south": "false", "east": "false"}, "apply": {"model": P("cap")}},
        {"when": {"north": "false", "west": "false", "south": "false", "east": "true"}, "apply": {"model": P("cap"), "y": 90}},
        {"when": {"north": "false", "west": "false", "south": "true", "east": "false"}, "apply": {"model": P("cap_alt")}},
        {"when": {"north": "false", "west": "true", "south": "false", "east": "false"}, "apply": {"model": P("cap_alt"), "y": 90}},
        {"when": {"north": "true"}, "apply": {"model": P("side")}},
        {"when": {"east": "true"}, "apply": {"model": P("side"), "y": 90}},
        {"when": {"south": "true"}, "apply": {"model": P("side_alt")}},
        {"when": {"west": "true"}, "apply": {"model": P("side_alt"), "y": 90}}]})
    wjson(f"{RES}/models/item/electric_fence.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "encroach:block/electric/electric_fence"}})
    W = Tex(16, 16); W.rect(0, 0, 16, 16, C("ffffff")); W.save(f"{RES}/textures/block/electric/white.png")

def items():
    sys.path.insert(0, "/home/claude/encroach/tools/food")
    from sprites import Sprite, R, H, OUT
    def wire(s):
        RB = R("0a0a0c", "18181c", "26262c", "3a3a42", "54545e")
        ring = Sprite.ellipse(8, 8.5, 6.5, 5.2) - Sprite.ellipse(8, 8.5, 3.0, 2.2)
        s.paint(ring, RB, "sphere", lo=1, hi=4)
        for a in range(0, 360, 40): s.dot(int(8 + 4.8 * math.cos(math.radians(a))), int(8.5 + 3.8 * math.sin(math.radians(a))), RB[0])
        s.put({(13, 12), (14, 13), (15, 13)}, RB[3]); s.put({(15, 14)}, H("d8803a")); s.put({(14, 14)}, H("e8a050"))   # 구리 끝
    def cutter(s):
        G = R("3a3e42", "5a6066", "8a9298", "b0b8be", "dde3e8")
        HD = R("6a0a0a", "9a1a14", "c8302a", "e05a4a", "f08a7a")
        for i in range(6): s.dot(3 + i, 3 + i, G[3]); s.dot(4 + i, 3 + i, G[1]); s.dot(9 - i + 3, 3 + i, G[2]); s.dot(10 - i + 3, 3 + i, G[1])
        for i in range(6): s.paint(Sprite.rect(8 + i // 2 - 4 + i, 9 + i, 9 + i // 2 - 4 + i, 9 + i), HD, "flat", edge=False, lo=2, hi=3)
        s.put(Sprite.rect(5, 9, 6, 14), HD[2]); s.put(Sprite.rect(10, 9, 11, 14), HD[2]); s.put({(5, 9), (10, 9)}, HD[4])
        s.dot(8, 8, G[0])
    def gas(s):
        RD = R("4a0a08", "7a1410", "b02a20", "d04a3a", "f07a6a")
        body = Sprite.rect(3, 4, 12, 14) - {(3, 14), (12, 14)}
        s.paint(body, RD, "sphere", lo=1, hi=4)
        for y in (6, 9, 12): s.put(Sprite.rect(4, y, 11, y), RD[1])
        s.put(Sprite.rect(5, 1, 8, 3), H("2a2c30")); s.put({(5, 1), (8, 1)}, H("5a5e62"))                       # 손잡이
        s.put(Sprite.rect(10, 1, 11, 3), H("c8c8c0")); s.dot(12, 1, H("8a8a80"))                                 # 주둥이
        s.put(Sprite.rect(5, 8, 10, 10), H("e8c040")); s.dot(7, 9, RD[1])
    for n, fn in (("electric_wire", wire), ("wire_cutter", cutter), ("gasoline_can", gas)):
        sp = Sprite(); fn(sp); sp.image().save(f"{OUT}/{n}.png")
        wjson(f"{RES}/models/item/{n}.json", {"parent": "minecraft:item/handheld" if n == "wire_cutter" else "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}})

KO = {"kinetic_generator": "회전 발전기", "gas_generator": "휘발유 발전기", "wind_turbine": "풍력 발전기", "solar_panel": "태양광 패널",
      "car_battery": "자동차 배터리", "accumulator": "축전기", "combiner": "합류기", "splitter": "분배기", "power_switch": "전원 스위치", "fe_terminal": "FE 단자",
      "electric_lamp": "전등", "floodlight": "투광등", "fence_energizer": "울타리 발전기", "charger": "충전기", "electric_range": "전기 레인지", "alarm_siren": "경보 사이렌", "cable_junction": "지중 단자함", "buried_cable": "지중 전선",
      "electric_fence": "전기 울타리", "electric_wire": "전선", "wire_cutter": "전선 절단기", "gasoline_can": "휘발유 통"}
EN = {"kinetic_generator": "Kinetic Generator", "gas_generator": "Gasoline Generator", "wind_turbine": "Wind Turbine", "solar_panel": "Solar Panel",
      "car_battery": "Car Battery", "accumulator": "Accumulator", "combiner": "Combiner", "splitter": "Splitter", "power_switch": "Power Switch", "fe_terminal": "FE Terminal",
      "electric_lamp": "Electric Lamp", "floodlight": "Floodlight", "fence_energizer": "Fence Energizer", "charger": "Charger", "electric_range": "Electric Range", "alarm_siren": "Alarm Siren", "cable_junction": "Cable Junction Box", "buried_cable": "Buried Cable",
      "electric_fence": "Electric Fence", "electric_wire": "Electric Wire", "wire_cutter": "Wire Cutter", "gasoline_can": "Gasoline Can"}
TIP_KO = {"kinetic_generator": "Create 축으로 돌리면 전기를 만듦 (|RPM|×0.25 FE/t, 부하 8 su/RPM) · 뒤 파랑 = 출력",
          "gas_generator": "휘발유 통(80 FE/t, 5분) · 화로 연료(40 FE/t)를 넣으면 발전 · 뒤 파랑 = 출력",
          "wind_turbine": "하늘이 보이면 발전, 높을수록 · 비 · 뇌우일수록 셈 (최대 32 FE/t 정도)", "solar_panel": "낮에 하늘이 보이면 24 FE/t (비 8)",
          "car_battery": "12만 FE 저장 · 빨강 입력 · 파랑 출력 · 다른 모드 FE 와도 주고받음", "accumulator": "120만 FE 저장 · 왼쪽 빨강 입력 · 오른쪽 파랑 출력",
          "combiner": "뒤 빨강 3개로 받아 앞 파랑 1개로 합쳐 보냄", "splitter": "뒤 빨강 1개로 받아 앞 파랑 3개로 나눠 보냄",
          "power_switch": "빈손 클릭 = 켜기 · 끄기 (레드스톤 신호가 오면 켜짐)", "fe_terminal": "옆에 붙은 다른 모드 기계와 FE 를 주고받음 (위 빨강 입력 · 파랑 출력)",
          "electric_lamp": "2 FE/t · 밝기 15 · 천장 밑면에 놓으면 천장등, 벽에 놓으면 벽등 · 전구를 갈아 끼움",
          "cable_junction": "땅에 묻은 지중 전선 끝에 둠 · 빨강에 전선을 꽂으면 땅속으로 보내고, 파랑에 꽂으면 땅속에서 받아 내보냄 (틱마다 최대 1024)",
          "buried_cable": "땅에 묻는 굵은 피복 전선 · 서로 6방향으로 이어지고 흙으로 덮어도 됨 · 양 끝에 지중 단자함",
          "floodlight": "6 FE/t · 앞쪽 15칸까지 비춤", "fence_energizer": "전기 울타리에 대고 우클릭하면 그 울타리 칸에 일체형으로 설치 · 함 아래 빨간 단자에 전선 · 전기를 저장하지 않음(끊기면 바로 꺼짐) · 4 FE/t, 감전 펄스 한 번 40 FE",
          "charger": "FE 아이템을 올려 충전 (빈손 클릭 = 꺼내기)", "electric_range": "위에 휴대용 가스버너를 올리면 부탄가스 없이 조리 (조리 중 30 FE/t)",
          "alarm_siren": "웨이브(호드 · 레드 문 · 습격) 중에만 작동 · 24칸 안에 감염체가 오면 경보 + 레드스톤 신호", "electric_fence": "이어 놓고 울타리 하나에 울타리 발전기를 대고 우클릭해 설치하세요",
          "gasoline_can": "휘발유 발전기 연료 (5분)"}
TIP_EN = {"kinetic_generator": "Turn with a Create shaft to make power (|RPM|×0.25 FE/t, 8 su/RPM) · blue back = output",
          "gas_generator": "Gasoline can (80 FE/t, 5 min) or furnace fuel (40 FE/t) · blue back = output",
          "wind_turbine": "Needs sky; stronger when higher and in rain/thunder (up to ~32 FE/t)", "solar_panel": "24 FE/t in daylight under open sky (8 in rain)",
          "car_battery": "Stores 120k FE · red in · blue out · FE compatible", "accumulator": "Stores 1.2M FE · left red in · right blue out",
          "combiner": "3 red inputs on the back → 1 blue output", "splitter": "1 red input on the back → 3 blue outputs",
          "power_switch": "Empty hand toggles (redstone signal turns it on)", "fe_terminal": "Exchanges FE with adjacent machines from other mods",
          "electric_lamp": "2 FE/t · light 15 · place under a ceiling or on a wall · replaceable bulb",
          "cable_junction": "Put at the ends of buried cable · wire the red port to send power underground, the blue port to take it out (1024 FE/t)",
          "buried_cable": "Thick insulated cable you can bury · connects in 6 directions · put a junction box at each end",
          "floodlight": "6 FE/t · lights up to 15 blocks ahead", "fence_energizer": "Right-click an electric fence to install it into that fence block · wire the red port under the box · stores no power (stops the moment supply stops) · 4 FE/t, 40 FE per shock pulse",
          "charger": "Charges FE items placed on it (empty hand to take)", "electric_range": "A camp stove on top cooks without butane (30 FE/t while cooking)",
          "alarm_siren": "Works only during waves (horde · red moon · raid) · alarm + redstone signal when infected come within 24 blocks", "electric_fence": "Right-click one fence block with a fence energizer to install it",
          "gasoline_can": "Fuel for the gasoline generator (5 min)"}
MSG_KO = {"itemGroup.encroach.electric": "잠식: 전기",
          "message.encroach.elec.need_out": "먼저 기기의 출력 단자(파랑)를 누르세요", "message.encroach.elec.need_in": "입력 단자(빨강)를 누르세요",
          "message.encroach.elec.busy": "이 단자에는 이미 전선이 꽂혀 있어요", "message.encroach.elec.start": "전선 시작 — 벽 · 바닥을 눌러 고정점, 입력 단자(빨강)를 누르면 연결 · 웅크리고 클릭 = 되돌리기",
          "message.encroach.elec.lost": "시작한 기기가 없어져서 배선을 취소했어요", "message.encroach.elec.same": "같은 기기끼리는 잇지 않아요",
          "message.encroach.elec.too_long": "전선이 너무 길어요 (%s / %s 블록)", "message.encroach.elec.connected": "연결됨 — 전선 %s 블록",
          "message.encroach.elec.max_pts": "고정점을 더 박을 수 없어요 (최대 24개)", "message.encroach.elec.point": "고정점 %s/%s · 길이 %s / %s 블록",
          "message.encroach.elec.cancel": "배선 취소", "message.encroach.elec.undo": "고정점 되돌림 (%s/%s)", "message.encroach.elec.cut_none": "이 단자에는 전선이 없어요",
          "message.encroach.elec.switch_on": "켜짐", "message.encroach.elec.switch_off": "꺼짐", "message.encroach.elec.no_fuel": "연료 없음",
          "message.encroach.elec.running": "돌아가는 중", "message.encroach.elec.stopped": "멈춤 (전기 부족)", "message.encroach.elec.overstressed": "과부하",
          "goggles.encroach.elec.title": "전기", "goggles.encroach.elec.stored": "저장: %s / %s FE", "goggles.encroach.elec.no_store": "저장 없음 — 들어오는 전기를 바로 씀", "message.encroach.elec.energizer_fence": "전기 울타리에 대고 우클릭해서 설치하세요", "message.encroach.elec.siren_wave": "웨이브 중 — 감시", "message.encroach.elec.siren_idle": "대기 (웨이브 때만 작동)", "goggles.encroach.elec.flow": "들어옴 %s · 나감 %s · 사용 %s FE/t",
          "goggles.encroach.elec.ports": "입력 %s/%s · 출력 %s/%s 연결", "goggles.encroach.elec.fuel": "연료: %s · 남은 시간 %s초",
          "goggles.encroach.elec.wind": "바람: %s FE/t", "goggles.encroach.elec.solar": "햇빛: %s FE/t", "goggles.encroach.elec.alarm": "경보 중!", "goggles.encroach.elec.quiet": "조용함",
          "goggles.encroach.elec.motor": "%s RPM · %s FE/t · %s", "goggles.encroach.elec.kgen": "발전: %s FE/t",
          "tooltip.encroach.wire.0": "① 기기의 파랑(출력) 단자를 오른쪽 클릭", "tooltip.encroach.wire.1": "② 벽 · 바닥 · 천장을 눌러 고정점 (최대 24개 · 32블록)",
          "tooltip.encroach.wire.2": "③ 다른 기기의 빨강(입력) 단자를 누르면 연결 · 웅크리고 클릭 = 되돌리기",
          "tooltip.encroach.wire.routing": "배선 중 — 고정점 %s개", "tooltip.encroach.wire_cutter": "단자를 오른쪽 클릭 → 꽂힌 전선을 떼어 돌려받음"}
MSG_EN = {"itemGroup.encroach.electric": "Encroach: Electricity",
          "message.encroach.elec.need_out": "Click a device's blue (output) port first", "message.encroach.elec.need_in": "Click a red (input) port",
          "message.encroach.elec.busy": "That port already has a wire", "message.encroach.elec.start": "Wire started — click walls/floors to pin, a red input port to connect · sneak-click to undo",
          "message.encroach.elec.lost": "The start device is gone — wiring cancelled", "message.encroach.elec.same": "Can't connect a device to itself",
          "message.encroach.elec.too_long": "Wire too long (%s / %s blocks)", "message.encroach.elec.connected": "Connected — %s blocks of wire",
          "message.encroach.elec.max_pts": "No more pins (max 24)", "message.encroach.elec.point": "Pin %s/%s · length %s / %s",
          "message.encroach.elec.cancel": "Wiring cancelled", "message.encroach.elec.undo": "Pin removed (%s/%s)", "message.encroach.elec.cut_none": "No wire on this port",
          "message.encroach.elec.switch_on": "On", "message.encroach.elec.switch_off": "Off", "message.encroach.elec.no_fuel": "No fuel",
          "message.encroach.elec.running": "Running", "message.encroach.elec.stopped": "Stopped (no power)", "message.encroach.elec.overstressed": "Overstressed",
          "goggles.encroach.elec.title": "Electricity", "goggles.encroach.elec.stored": "Stored: %s / %s FE", "goggles.encroach.elec.no_store": "No storage — uses power as it arrives", "message.encroach.elec.energizer_fence": "Right-click an electric fence to install it", "message.encroach.elec.siren_wave": "Wave — watching", "message.encroach.elec.siren_idle": "Standby (works during waves only)", "goggles.encroach.elec.flow": "In %s · Out %s · Use %s FE/t",
          "goggles.encroach.elec.ports": "Inputs %s/%s · Outputs %s/%s wired", "goggles.encroach.elec.fuel": "Fuel: %s · %s s left",
          "goggles.encroach.elec.wind": "Wind: %s FE/t", "goggles.encroach.elec.solar": "Sun: %s FE/t", "goggles.encroach.elec.alarm": "ALARM!", "goggles.encroach.elec.quiet": "Quiet",
          "goggles.encroach.elec.motor": "%s RPM · %s FE/t · %s", "goggles.encroach.elec.kgen": "Output: %s FE/t",
          "tooltip.encroach.wire.0": "1) Right-click a device's blue (output) port", "tooltip.encroach.wire.1": "2) Click walls/floors/ceilings to pin (max 24 · 32 blocks)",
          "tooltip.encroach.wire.2": "3) Click another device's red (input) port · sneak-click to undo",
          "tooltip.encroach.wire.routing": "Wiring — %s pins", "tooltip.encroach.wire_cutter": "Right-click a port to remove its wire"}

def lang():
    for f, N, T, G in (("ko_kr.json", KO, TIP_KO, MSG_KO), ("en_us.json", EN, TIP_EN, MSG_EN)):
        p = f"{RES}/lang/{f}"
        j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
        for k, v in N.items():
            j[("item." if k in ("electric_wire", "wire_cutter", "gasoline_can") else "block.") + "encroach." + k] = v
        for k, v in T.items():
            j[("item." if k in ("electric_wire", "wire_cutter", "gasoline_can") else "block.") + "encroach." + k + ".how"] = v
        j.update(G)
        json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

CR = "create:"
RECIPES = {   # 조합대 (Create 부품 사용) — 모양 없는 조합
    "electric_wire": (["copper_ingot", "copper_ingot", "string", "black_dye"], 4),
    "wire_cutter": (["iron_ingot", "iron_ingot", "red_dye", "stick"], 1),
    "kinetic_generator": ([CR + "andesite_casing", CR + "shaft", CR + "electron_tube", "copper_block", "copper_ingot"], 1),
    "gas_generator": ([CR + "andesite_casing", "iron_ingot", "iron_ingot", CR + "electron_tube", "bucket", "copper_ingot"], 1),
    "wind_turbine": ([CR + "propeller", "iron_ingot", "iron_ingot", "iron_ingot", CR + "electron_tube"], 1),
    "solar_panel": (["daylight_detector", "glass_pane", "glass_pane", "copper_ingot", CR + "electron_tube"], 1),
    "car_battery": (["iron_ingot", "copper_ingot", "copper_ingot", "redstone", "redstone", "black_dye"], 1),
    "accumulator": ([CR + "brass_casing", "encroach:car_battery", "encroach:car_battery", "redstone_block"], 1),
    "combiner": ([CR + "copper_casing", "encroach:electric_wire", "redstone"], 1),
    "splitter": ([CR + "copper_casing", "encroach:electric_wire", "redstone", "quartz"], 1),
    "power_switch": (["lever", "iron_ingot", "encroach:electric_wire"], 1),
    "fe_terminal": ([CR + "copper_casing", CR + "electron_tube", "gold_ingot", "redstone"], 1),
    "electric_lamp": (["encroach:light_bulb", "copper_ingot", "black_dye", "gold_nugget"], 1),
    "cable_junction": ([CR + "andesite_casing", "encroach:electric_wire", "encroach:electric_wire", "copper_ingot", CR + "electron_tube"], 1),
    "buried_cable": (["encroach:electric_wire", "encroach:electric_wire", "black_dye", "clay_ball", "iron_nugget"], 8),
    "floodlight": (["glass", "glass", "glowstone", "iron_ingot", "iron_ingot", "copper_ingot"], 1),
    "fence_energizer": ([CR + "andesite_casing", CR + "electron_tube", "redstone", "redstone", "copper_ingot"], 1),
    "charger": (["iron_ingot", "iron_ingot", "copper_ingot", "redstone", CR + "electron_tube"], 1),
    "electric_range": (["iron_ingot", "iron_ingot", "iron_ingot", "copper_ingot", "copper_ingot", "redstone"], 1),
    "alarm_siren": (["note_block", "iron_ingot", "red_dye", "redstone", CR + "electron_tube"], 1),
    "electric_fence": (["iron_bars", "iron_bars", "iron_bars", "copper_ingot"], 6)}
LOOT_ADD = {"city_warehouse": (0.18, [("gasoline_can", 4, 1, 2), ("electric_wire", 4, 2, 6), ("car_battery", 2, 1, 1), ("electric_lamp", 2, 1, 2), ("wire_cutter", 1, 1, 1)]),
            "city_house": (0.12, [("gasoline_can", 3, 1, 1), ("electric_wire", 3, 1, 3), ("car_battery", 1, 1, 1), ("electric_lamp", 2, 1, 1)]),
            "city_apartment": (0.12, [("gasoline_can", 3, 1, 1), ("electric_wire", 3, 1, 3), ("electric_lamp", 2, 1, 1)]),
            "state_shelter": (0.15, [("gasoline_can", 3, 1, 2), ("car_battery", 2, 1, 1), ("electric_wire", 3, 2, 4), ("floodlight", 1, 1, 1)]),
            "acr_supply": (0.12, [("gasoline_can", 3, 1, 2), ("electric_wire", 2, 2, 4), ("alarm_siren", 1, 1, 1)])}
def data():
    for n, (ings, cnt) in RECIPES.items():
        wjson(f"{DATA}/encroach/recipe/elec_{n}.json", {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "create"}],
              "type": "minecraft:crafting_shapeless", "category": "redstone",
              "ingredients": [{"item": i if ":" in i else "minecraft:" + i} for i in ings], "result": {"id": "encroach:" + n, "count": cnt}})
    blocks = DEVICES + list(KINETIC) + ["electric_fence"]
    for n in blocks:
        wjson(f"{DATA}/encroach/loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
              "entries": [{"type": "minecraft:item", "name": "encroach:" + n}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = f"{DATA}/minecraft/tags/block/mineable/pickaxe.json"
    j = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
    for n in blocks:
        e = {"id": "encroach:" + n, "required": False}
        if not any((v.get("id") if isinstance(v, dict) else v) == "encroach:" + n for v in j["values"]): j["values"].append(e)
    wjson(p, j)
    import glob
    EN_ = {"encroach:" + n for n in ("gasoline_can", "electric_wire", "car_battery", "electric_lamp", "wire_cutter", "floodlight", "alarm_siren")}
    for f in sorted(glob.glob(f"{DATA}/encroach/loot_table/chests/*.json")):
        name = os.path.basename(f)[:-5]
        j = json.load(open(f))
        j["pools"] = [pl for pl in j["pools"] if not all(en.get("name") in EN_ for en in pl["entries"])]
        if False and name in LOOT_ADD:                                                    # 상자 전리품은 코드에서 (Create 없으면 아이템이 없어 표 전체가 깨지므로) — Electric.loot
            ch, ents = LOOT_ADD[name]
            es = []
            for (n, w, lo, hi) in ents:
                e = {"type": "minecraft:item", "name": "encroach:" + n, "weight": w}
                if hi > 1: e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
                es.append(e)
            j["pools"].append({"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": ch}], "entries": es})
        json.dump(j, open(f, "w"), indent=2)

def buried():
    """지중 전선 (12/8 · 45): 둥근 피복 전선 + 갈래 자리 접속함 · 곧게 지나가는 칸은 접속함 없이 이어짐 · 덮개(흙 · 돌 …)로 덮이면 그 블록 모델"""
    import itertools
    from models_v2 import buried_cable_joint, buried_cable_straight, buried_cable_arm
    from blockmodel import Tex
    buried_cable_joint().save("buried_cable_joint"); buried_cable_straight().save("buried_cable_straight"); buried_cable_arm().save("buried_cable_arm")
    E = "encroach:block/electric/"
    D6 = ["north", "east", "south", "west", "up", "down"]
    R = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    OPP = [("north", "south", {}), ("east", "west", {"y": 90}), ("up", "down", {"x": 90})]
    parts = []
    joint_when = []
    for combo in itertools.product((False, True), repeat=6):
        on = {d for d, v in zip(D6, combo) if v}
        straight = any(on == {a, b} for a, b, _ in OPP)
        if not straight: joint_when.append({"cover": "none", **{d: ("true" if d in on else "false") for d in D6}})
    parts.append({"when": {"OR": joint_when}, "apply": {"model": E + "buried_cable_joint"}})
    for a, b, r in OPP:
        parts.append({"when": {"cover": "none", **{d: ("true" if d in (a, b) else "false") for d in D6}}, "apply": {"model": E + "buried_cable_straight", **r}})
    for d, r in R.items(): parts.append({"when": {d: "true", "cover": "none"}, "apply": {"model": E + "buried_cable_arm", **r}})
    COVERS = ["dirt", "coarse_dirt", "rooted_dirt", "grass_block", "podzol", "mud", "packed_mud", "clay", "gravel", "sand", "red_sand", "stone", "cobblestone",
              "deepslate", "cobbled_deepslate", "tuff", "andesite", "granite", "diorite", "netherrack", "snow_block"]
    for c in COVERS:
        wjson(f"{RES}/models/block/electric/buried_cover_{c}.json", {"parent": f"minecraft:block/{c}", "render_type": "minecraft:cutout_mipped"})
        parts.append({"when": {"cover": c}, "apply": {"model": E + f"buried_cover_{c}"}})
    wjson(f"{RES}/blockstates/buried_cable.json", {"multipart": parts})
    st = json.load(open(f"{RES}/models/block/electric/buried_cable_straight.json"))
    arm = json.load(open(f"{RES}/models/block/electric/buried_cable_arm.json"))
    els = list(st["elements"])
    for e in arm["elements"]:
        for zz in ((0, 5.2), (10.8, 16)):
            e2 = json.loads(json.dumps(e)); e2["from"][2], e2["to"][2] = zz
            for fd in e2["faces"].values(): fd["texture"] = "#a"
            els.append(e2)
    wjson(f"{RES}/models/item/buried_cable.json", {"parent": "minecraft:block/block", "textures": {"t": st["textures"]["t"], "a": arm["textures"]["t"], "particle": st["textures"]["t"]}, "elements": els,
          "display": {"gui": {"rotation": [30, 45, 0], "scale": [0.9, 0.9, 0.9]}}})
    wjson(f"{DATA}/encroach/loot_table/blocks/buried_cable.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "encroach:buried_cable"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for tool in ("pickaxe", "shovel"):                                                      # 덮개가 흙이면 삽, 돌이면 곡괭이
        p = f"{DATA}/minecraft/tags/block/mineable/{tool}.json"
        t = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
        if not any((v.get("id") if isinstance(v, dict) else v) == "encroach:buried_cable" for v in t["values"]): t["values"].append({"id": "encroach:buried_cable", "required": False})
        wjson(p, t)

def bulbs():
    """전구 · 탄 전구 (12/8) — 아이템 그림 · 모델 · 이름 · 만드는 법 (유리판 + 구리 조각 + 철 조각 → 2개)"""
    import subprocess
    os.makedirs(f"{RES}/textures/item", exist_ok=True)
    subprocess.run([sys.executable, os.path.join(os.path.dirname(os.path.abspath(__file__)), "bulb_sprite.py"), f"{RES}/textures/item"], check=True)
    for it in ("light_bulb", "burnt_bulb"):
        wjson(f"{RES}/models/item/{it}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{it}"}})
    for f, T in (("ko_kr.json", {"item.encroach.light_bulb": "전구", "item.encroach.burnt_bulb": "탄 전구",
                 "item.encroach.light_bulb.life": "남은 수명 %s분 %s초 (켜진 시간)",
                 "item.encroach.light_bulb.how": "전등 · 투광등 · 감시 탐조등에 들고 우클릭해 끼움 (웅크리고 빈손 = 빼기)",
                 "item.encroach.burnt_bulb.how": "다 탄 전구 — 고물 분해기로 철 조각 · 유리판을 되찾음",
                 "goggles.encroach.bulb.life": "전구 수명 %s%%", "goggles.encroach.bulb.burnt": "전구가 탔음 — 새 전구로 갈아 끼우기",
                 "goggles.encroach.bulb.none": "전구 없음",
                 "goggles.encroach.elec.junction_in": "보내는 쪽 → 이어진 단자함 %s개 (지중 전선 %s칸)", "goggles.encroach.elec.junction_out": "받는 쪽 ← 이어진 단자함 %s개 (지중 전선 %s칸)"}),
                 ("en_us.json", {"item.encroach.light_bulb": "Light Bulb", "item.encroach.burnt_bulb": "Burnt-out Bulb",
                 "item.encroach.light_bulb.life": "Life left: %sm %ss of light",
                 "item.encroach.light_bulb.how": "Right-click a lamp, floodlight or searchlight to fit it (sneak + empty hand to remove)",
                 "item.encroach.burnt_bulb.how": "Burnt out — recycle in a Scrap Recycler",
                 "goggles.encroach.bulb.life": "Bulb life %s%%", "goggles.encroach.bulb.burnt": "Bulb burnt out — replace it",
                 "goggles.encroach.bulb.none": "No bulb",
                 "goggles.encroach.elec.junction_in": "Sending → %s linked boxes (%s cable blocks)", "goggles.encroach.elec.junction_out": "Receiving ← %s linked boxes (%s cable blocks)"})):
        p = f"{RES}/lang/{f}"
        j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
        j.update(T)
        json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    wjson(f"{DATA}/encroach/recipe/elec_light_bulb.json", {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "create"}],
          "type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" G ", "GCG", " N "],
          "key": {"G": {"item": "minecraft:glass_pane"}, "C": {"item": "create:copper_nugget"}, "N": {"item": "minecraft:iron_nugget"}},
          "result": {"count": 1, "id": "encroach:light_bulb"}})

def energizer_inline():
    """울타리 발전기 (12/8 · 44): 전기 울타리 칸 일체형 — 울타리 모델(이어짐) + 방향별 함 모델. 부수면 발전기 + 전기 울타리"""
    P = lambda part: f"encroach:block/electric/electric_fence_{part}"
    mp = [
        {"apply": {"model": P("post_ends")}},
        {"when": {"north": "false", "west": "false", "south": "false", "east": "false"}, "apply": {"model": P("post")}},
        {"when": {"north": "true", "west": "false", "south": "false", "east": "false"}, "apply": {"model": P("cap")}},
        {"when": {"north": "false", "west": "false", "south": "false", "east": "true"}, "apply": {"model": P("cap"), "y": 90}},
        {"when": {"north": "false", "west": "false", "south": "true", "east": "false"}, "apply": {"model": P("cap_alt")}},
        {"when": {"north": "false", "west": "true", "south": "false", "east": "false"}, "apply": {"model": P("cap_alt"), "y": 90}},
        {"when": {"north": "true"}, "apply": {"model": P("side")}},
        {"when": {"east": "true"}, "apply": {"model": P("side"), "y": 90}},
        {"when": {"south": "true"}, "apply": {"model": P("side_alt")}},
        {"when": {"west": "true"}, "apply": {"model": P("side_alt"), "y": 90}}]
    for f, y in {"north": 0, "east": 90, "south": 180, "west": 270}.items():
        for lit in ("false", "true"):
            d = {"model": "encroach:block/electric/fence_energizer" + ("_on" if lit == "true" else "")}
            if y: d["y"] = y
            mp.append({"when": {"facing": f, "lit": lit}, "apply": d})
    wjson(f"{RES}/blockstates/fence_energizer.json", {"multipart": mp})
    j = json.load(open(f"{RES}/models/block/electric/fence_energizer.json"))                      # 손에 든 모양: 함 + 기둥 한 토막
    j["textures"]["post"] = "encroach:block/electric/electric_fence_edge"
    j["elements"].append({"from": [7, 0, 7], "to": [9, 16, 9], "faces": {k: {"uv": [7, 0, 9, 16] if k not in ("up", "down") else [7, 7, 9, 9], "texture": "#post"} for k in ("north", "south", "east", "west", "up", "down")}})
    j["render_type"] = "minecraft:cutout_mipped"
    wjson(f"{RES}/models/item/fence_energizer.json", j)
    wjson(f"{DATA}/encroach/loot_table/blocks/fence_energizer.json", {"type": "minecraft:block", "pools": [
        {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "encroach:fence_energizer"}], "conditions": [{"condition": "minecraft:survives_explosion"}]},
        {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "encroach:electric_fence"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

if __name__ == "__main__":
    built = {}
    for n, fn in M.items():
        b = fn(False); b.save(n, b.name); built[n] = b
        if n in HAS_ON:
            b2 = fn(True); b2.save(n + "_on", b2.name); built[n + "_on"] = b2
    M["electric_lamp"](False, bulb=False).save("electric_lamp_nobulb")                  # 전구 뺀 전등 (12/8)
    buried()
    for on_, bl_ in ((False, True), (True, True), (False, False)):                       # 벽등
        bb = M["electric_lamp"](on_, bulb=bl_, wall=True); bb.save(bb.name)
    blockstates(); fence(); items(); lang(); data(); bulbs()
    energizer_inline()
    # 미리보기: 기기마다 3/4 그림 (켜진 판이 있으면 나란히)
    from PIL import Image as I, ImageDraw as D, ImageFont as F
    font = F.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 20, index=1)
    names = list(M)
    cw, ch = 260, 270
    cols = 5
    sheet = I.new("RGB", (cols * cw + 20, ((len(names) + cols - 1) // cols) * ch + 20), (48, 52, 58))
    d = D.Draw(sheet)
    for i, n in enumerate(names):
        x0, y0 = 10 + (i % cols) * cw, 10 + (i // cols) * ch
        d.rectangle([x0, y0, x0 + cw - 10, y0 + ch - 10], fill=(66, 72, 80))
        key = n + "_on" if n in HAS_ON else n
        b = built[key]
        mj = {"elements": b.els, "textures": b.ext}
        img = render([(mj, b.T.img(), (0, 0, 0))], S=9, W=26, H=26)
        if n == "wind_turbine":                                                        # 날개 (렌더러가 그리는 것 미리보기 근사)
            dr = D.Draw(img)
            cx, cy = img.width // 2 - 30, img.height // 2 - 70
            for k in range(3):
                a = math.radians(90 + k * 120)
                dr.line([(cx, cy), (cx + 95 * math.cos(a), cy - 95 * math.sin(a))], fill=(236, 236, 230, 255), width=7)
        sheet.paste(img, (x0 + (cw - 10 - img.width) // 2, y0 + 4), img)
        d.text((x0 + 8, y0 + ch - 40), KO[n], font=font, fill=(255, 255, 255))
    sheet.save("/tmp/elec_blocks.png")
    print(len(built), "models")

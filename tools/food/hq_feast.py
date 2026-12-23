"""놓는 요리 3종 (피자·치킨·꿔바로우) 블록 모델 4단계 + 블록 상태 + 부술 때 전리품 + 한 조각 아이템 3D.
python3 tools/food/hq_feast.py"""
import sys, json, math, os, random
sys.path.insert(0, "/home/claude/encroach/tools/food")
from hq import *
from hq_items import std, tile

D = "/home/claude/encroach/src/main/resources"
os.makedirs(f"{RES}/models/block", exist_ok=True)
os.makedirs(f"{D}/data/encroach/loot_table/blocks", exist_ok=True)

def save_block(name, m, tex):
    json.dump({"textures": {"t": f"encroach:item/food3d/{tex}", "particle": f"encroach:item/food3d/{tex}"}, "elements": m.el},
              open(f"{RES}/models/block/{name}.json", "w"), indent=1)

def states_and_loot(block, dish):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    v = {f"facing={f},servings={n}": {"model": f"encroach:block/{block}_{n}", "y": y} for f, y in rot.items() for n in range(1, 5)}
    json.dump({"variants": v}, open(f"{RES}/blockstates/{block}.json", "w"), indent=1)
    json.dump({"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"encroach:{dish}"}],
               "conditions": [{"condition": "minecraft:block_state_property", "block": f"encroach:{block}", "properties": {"servings": "4"}}]}],
               "random_sequence": f"encroach:blocks/{block}"}, open(f"{D}/data/encroach/loot_table/blocks/{block}.json", "w"), indent=1)

def quadrant(m, cx, cz, r, y0, y1, sx, sz, top, side, cut=None, strips=6):
    """원판 1/4 (sx, sz = ±1 방향). 윗면은 원판 그림 영역 top 에서 위치대로 잘라 붙임"""
    x0r, z0r = m.T.regions[top][:2]
    for i in range(strips):
        za, zb = i * r / strips, (i + 1) * r / strips
        w = r * math.sqrt(max(0.0, 1 - ((za + zb) / 2 / r) ** 2))
        xa, xb = (cx, cx + w) if sx > 0 else (cx - w, cx)
        z_a, z_b = (cz + za, cz + zb) if sz > 0 else (cz - zb, cz - za)
        u = lambda x: (x - (cx - r)) / (2 * r); v = lambda z: (z - (cz - r)) / (2 * r)
        faces = {"up": (top, u(xa), v(z_a), u(xb), v(z_b)), "north": side, "south": side, "east": side, "west": side}
        if cut: faces["down"] = side
        m.box((xa, y0, z_a), (xb, y1, z_b), faces)

# ───────────────────────────────────────────── 피자 (도마 위 4조각)
def pizza_tex(name):
    T = Tex(name); std(T)
    T.reg("pz", 0, 24, 24, 24)
    T.fill("pz", C("d8902e")); T.disc("pz", 12, 12, 12, C("c8782a")); T.disc("pz", 12, 12, 10.6, C("e8b048"), noise=.02)
    T.disc("pz", 12, 12, 9.8, C("f4d478"), noise=.03)
    for (x, y) in [(7, 8), (15, 6), (12, 13), (6, 15), (17, 15), (11, 18), (18, 10), (8, 11)]:
        T.disc("pz", x, y, 1.6, C("b8301a")); T.px("pz", x - 1, y - 1, C("e05a3a"))
    for (x, y) in [(10, 7), (14, 16), (8, 12), (16, 11)]: T.rect("pz", x, y, 2, 1, C("8a6a4a"))
    for (x, y) in [(13, 9), (9, 16), (16, 13)]: T.px("pz", x, y, C("3a8a2a"))
    for i in range(24): T.px("pz", 12, i, C("d8a040")); T.px("pz", i, 12, C("d8a040"))         # 자른 금
    tile(T, "t0", C("d8902e")); T.rect("t0", 0, 0, 8, 2, C("f4d478"))                       # 옆면 (치즈 층)
    T.reg("bd", 24, 24, 24, 24); T.fill("bd", C("b88a5a"), .04)
    for y in range(0, 24, 4): T.rect("bd", 0, y, 24, 1, C("9a6e44"))
    tile(T, "t1", C("a87a4a"))
    return T

def pizza_block():
    T = pizza_tex("placed_pizza"); T.save()
    for n in range(1, 5):
        m = Model(T)
        m.box((1.5, 0, 1.5), (14.5, 1.0, 14.5), {"up": "bd", "down": "bd", "north": "t1", "south": "t1", "east": "t1", "west": "t1"})
        m.cube((14.5, 0, 7), (16, 1.0, 9), "t1")                                                 # 손잡이
        for k, (sx, sz) in enumerate([(1, 1), (-1, 1), (-1, -1), (1, -1)]):
            if k < n: quadrant(m, 8, 8, 6.2, 1.0, 1.9, sx, sz, "pz", "t0")
        save_block(f"placed_pizza_{n}", m, "placed_pizza")
    states_and_loot("placed_pizza", "pizza")

def pizza_slice():
    T = pizza_tex("pizza_slice")
    m = Model(T)
    quadrant(m, 0, 0, 6.2, 0, 0.9, 1, 1, "pz", "t0", cut=True)
    write("pizza_slice", m)

# ───────────────────────────────────────────── 치킨 (줄무늬 상자, 위에 조각)
def chicken_tex(name):
    T = Tex(name); std(T)
    T.reg("bx", 0, 0, 32, 24); T.fill("bx", C("f6f2ea"), .01)
    for x in range(0, 32, 8): T.rect("bx", x, 0, 4, 24, C("c8281e"))
    T.rect("bx", 6, 8, 20, 9, C("f6f2ea")); T.text("bx", 8, 10, 16, C("c8281e"), rows=2, gap=3)
    T.fill("t0", C("c87a28"), .05); T.speckle("t0", C("e8a848"), 14); T.speckle("t0", C("8a4a14"), 8, seed=2)
    T.fill("t1", C("d88a30"), .05); T.speckle("t1", C("f0b858"), 12)
    T.fill("t2", C("f2ece0"), .02); T.rect("t2", 0, 0, 8, 1, C("ffffff"))
    T.fill("t3", C("8a4a14"), .04)
    return T

PIECES = [(5.2, 9.0, 5.2), (9.2, 9.2, 5.0), (5.4, 9.2, 9.4), (9.4, 9.0, 9.6)]
def chicken_piece_geom(m, x, y, z, k=0):
    m.box((x - 1.4, y, z - 1.2), (x + 1.4, y + 2.0, z + 1.2), {f: ("t0" if k % 2 else "t1") for f in ("north", "south", "east", "west", "up", "down")}, rot=(-22.5, 22.5, 45, 0)[k % 4], origin=(x, y, z))
    m.box((x - 1.0, y + 1.6, z - 0.9), (x + 1.0, y + 2.4, z + 0.9), {f: "t0" for f in ("north", "south", "east", "west", "up")}, rot=(-22.5, 22.5, 45, 0)[k % 4], origin=(x, y, z))
    m.cube((x + 1.0, y + 1.2, z - 0.25), (x + 2.8, y + 1.7, z + 0.25), "t2"); m.cube((x + 2.6, y + 1.0, z - 0.4), (x + 3.2, y + 1.9, z + 0.4), "t2")   # 뼈

def chicken_block():
    T = chicken_tex("placed_fried_chicken"); T.save()
    for n in range(1, 5):
        m = Model(T)
        m.box((3, 0, 3), (13, 7, 13), {"north": "bx", "south": "bx", "east": "bx", "west": "bx", "down": "t2", "up": "t3"})
        m.box((2.6, 7, 2.6), (13.4, 7.6, 3.0), {f: ("bx", 0, 0, 1, .2) for f in ("north", "south", "east", "west", "up")})
        for k in range(n):
            x, y, z = PIECES[k]
            chicken_piece_geom(m, x, 6.6 + (0.4 if k % 2 else 0), z, k)
        save_block(f"placed_fried_chicken_{n}", m, "placed_fried_chicken")
    states_and_loot("placed_fried_chicken", "fried_chicken")

def fried_chicken_piece():
    T = chicken_tex("fried_chicken_piece")
    m = Model(T); chicken_piece_geom(m, 0, 0, 0, 1)
    write("fried_chicken_piece", m)

# ───────────────────────────────────────────── 꿔바로우 (큰 접시, 조각 4)
def guo_tex(name):
    T = Tex(name); std(T)
    T.reg("sl", 0, 0, 16, 16); T.fill("sl", C("f0c478"), .03); T.speckle("sl", C("fff0c0"), 30); T.speckle("sl", C("d89a40"), 20, seed=2)
    T.reg("gl", 16, 0, 16, 16); T.fill("gl", C("e8b060"), .02); T.speckle("gl", C("fff8d8"), 18)
    tile(T, "t0", C("e0a850")); tile(T, "t1", C("e8742e")); tile(T, "t2", C("3f8a2e"))
    T.reg("pt", 0, 24, 24, 24); T.fill("pt", C("f4f6f4")); T.disc("pt", 12, 12, 12, C("fdfdfb")); T.disc("pt", 12, 12, 9.4, C("e4e8e6"), r0=8.8)
    T.reg("plate", 24, 24, 8, 8); T.vgrad("plate", C("fbfbf8"), C("d8dcdc"))
    return T

SLABS = [(4.0, 3.6, 22.5), (8.4, 4.2, -22.5), (3.8, 8.0, 0), (8.2, 8.6, 45)]
def slab(m, x, y, z, r, k):
    m.box((x, y, z), (x + 4.4, y + 0.7, z + 3.0), {"up": "gl" if k % 2 else "sl", "down": "sl", "north": "t0", "south": "t0", "east": "t0", "west": "t0"}, rot=r, origin=(x + 2.2, y, z + 1.5))

def guo_block():
    T = guo_tex("placed_guo_bao_rou"); T.save()
    for n in range(1, 5):
        m = Model(T)
        m.cyl(8, 8, 4.2, 0, 0.4, ("tile", "plate"), "pt", ("tile", "plate"))
        m.cyl(8, 8, 7.0, 0.4, 0.9, ("tile", "plate"), "pt", ("tile", "plate"))
        for k in range(n):
            x, z, r = SLABS[k]; slab(m, x, 0.9 + k * 0.35, z, r, k)
        for (x, z, key) in [(11.6, 3.4, "t1"), (12.2, 11.6, "t1"), (2.6, 11.8, "t2")]: m.cube((x, 0.9, z), (x + 1.8, 1.15, z + 0.3), key)
        save_block(f"placed_guo_bao_rou_{n}", m, "placed_guo_bao_rou")
    states_and_loot("placed_guo_bao_rou", "guo_bao_rou")

def guo_bao_rou_piece():
    T = guo_tex("guo_bao_rou_piece")
    m = Model(T); slab(m, 0, 0, 0, None, 1)
    m.cube((1.0, 0.7, 0.8), (2.6, 0.95, 1.05), "t1")
    write("guo_bao_rou_piece", m)

if __name__ == "__main__":
    pizza_block(); pizza_slice(); chicken_block(); fried_chicken_piece(); guo_block(); guo_bao_rou_piece()
    print("feasts ok")

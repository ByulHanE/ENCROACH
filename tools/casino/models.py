"""㈜임도혁 전용 단말기(태블릿) 아이템 3D + 룰렛 머신 블록 모델 (tools/food/hq.py 도구).
python3 tools/casino/models.py  (먼저 make_gui.py — 로고·휠 그림을 텍스처에 붙여 씀)
머신은 아래칸 모델 하나가 2칸 높이(y 0~32)를 다 그림, 위칸 블록 상태는 빈 모델. 휠·공은 블록 엔티티 렌더러가 돌림."""
import sys, json, math, os
sys.path.insert(0, "/home/claude/encroach/tools/food")
from hq import *
import numpy as np
from PIL import Image

GUI = f"{RES}/textures/gui/casino"

def paste(T, key, img_path, box=None, keep_bg=True):
    """영역(또는 영역 안 box=(x,y,w,h))에 그림을 줄여 붙임 (알파 합성)"""
    x, y, w, h = T.regions[key]
    if box: x, y, w, h = x + box[0], y + box[1], box[2], box[3]
    im = Image.open(img_path).convert("RGBA")
    r = min(w / im.width, h / im.height)
    im = im.resize((max(1, int(im.width * r)), max(1, int(im.height * r))), Image.LANCZOS)
    ox, oy = x + (w - im.width) // 2, y + (h - im.height) // 2
    a = np.array(im, float)
    dst = T.a[oy:oy + im.height, ox:ox + im.width]
    al = a[..., 3:4] / 255.0
    dst[..., :3] = dst[..., :3] * (1 - al) + a[..., :3] * al
    dst[..., 3:4] = np.maximum(dst[..., 3:4], a[..., 3:4])

def boxr(m, f, t, faces, axis, angle, origin):
    e = m.box(f, t, faces)
    e["rotation"] = {"origin": [round(v, 4) for v in origin], "axis": axis, "angle": angle}
    return e

# ───────────────────────────────────────────── 태블릿
def tablet():
    T = Tex("idh_tablet")
    T.reg("scr", 0, 0, 40, 28); T.reg("back", 0, 28, 40, 28); T.reg("edge", 40, 0, 8, 8); T.reg("cam", 48, 0, 8, 8); T.reg("btn", 56, 0, 8, 8)
    T.vgrad("scr", C("101a3a"), C("05070f"))
    paste(T, "scr", f"{GUI}/logo_emblem.png", (14, 3, 12, 12)); paste(T, "scr", f"{GUI}/logo_word.png", (6, 15, 28, 7))
    for i, c in enumerate([C("b8221a"), C("1e6a3a"), C("3c2a8a"), C("8a1a1a"), C("1e3f7a")]): T.rect("scr", 4 + i * 7, 23, 6, 3, c)   # 메뉴 타일
    T.rect("scr", 0, 0, 40, 1, C("2a3a6a"))
    T.vgrad("back", C("2a2c34"), C("15161a")); paste(T, "back", f"{GUI}/logo_emblem.png", (14, 6, 12, 12))
    T.rect("back", 3, 3, 4, 4, C("0c0c10")); T.disc("back", 5, 5, 1.4, C("3a4a6a"))
    T.fill("edge", C("2e3038"), .01); T.rect("edge", 0, 0, 8, 1, C("5a5e6a"))
    T.fill("cam", C("0a0a0e")); T.fill("btn", C("c8a040"))
    m = Model(T)
    W, H, D = 11.0, 7.4, 0.55
    m.box((0, 0, 0), (W, H, D), {"south": "scr", "north": "back", "east": "edge", "west": "edge", "up": "edge", "down": "edge"})
    m.box((-0.25, 0.25, 0.05), (0, H - 0.25, D - 0.05), {f: "edge" for f in ("north", "south", "east", "west", "up", "down")})
    m.box((W, 0.25, 0.05), (W + 0.25, H - 0.25, D - 0.05), {f: "edge" for f in ("north", "south", "east", "west", "up", "down")})
    m.box((0.25, H, 0.05), (W - 0.25, H + 0.25, D - 0.05), {f: "edge" for f in ("north", "south", "east", "west", "up", "down")})
    m.box((0.25, -0.25, 0.05), (W - 0.25, 0, D - 0.05), {f: "edge" for f in ("north", "south", "east", "west", "up", "down")})
    m.cube((W * 0.7, H + 0.25, 0.15), (W * 0.82, H + 0.45, 0.4), "btn")
    write("idh_tablet", m)

# ───────────────────────────────────────────── 룰렛 머신
def machine():
    T = Tex("idh_roulette_machine", 128)
    # 영역 (128px)
    T.reg("front", 0, 0, 56, 48); T.reg("side", 56, 0, 48, 48); T.reg("disp", 0, 48, 56, 64); T.reg("marq", 56, 48, 72, 16)
    T.reg("gold", 104, 0, 8, 8); T.reg("dark", 112, 0, 8, 8); T.reg("red", 120, 0, 8, 8); T.reg("felt", 104, 8, 24, 24)
    T.reg("panel", 56, 64, 56, 24); T.reg("wood", 104, 32, 24, 16); T.reg("chrome", 112, 64, 16, 16); T.reg("bulb", 112, 80, 8, 8)
    T.reg("bulb2", 120, 80, 8, 8); T.reg("dispb", 56, 88, 40, 24); T.reg("glass", 96, 88, 16, 16); T.reg("top", 0, 112, 64, 16)
    RED, REDD, GOLDC = C("8e0f1c"), C("4a0710"), C("e0b048")
    # 앞판: 붉은 래커 + 금 테 + 엠블럼 + 가로 띠
    T.vgrad("front", lt(RED, .08), dk(RED, .3), noise=.01)
    for k in (0, 1, 46, 47): T.rect("front", 0, k, 56, 1, GOLDC)
    for k in (0, 1, 54, 55): T.rect("front", k, 0, 1, 48, GOLDC)
    T.rect("front", 4, 17, 48, 1, GOLDC)
    paste(T, "front", f"{GUI}/logo_emblem.png", (4, 19, 16, 18)); paste(T, "front", f"{GUI}/logo_word.png", (21, 22, 31, 11))
    T.rect("front", 4, 38, 48, 1, GOLDC)
    for x in range(6, 52, 6): T.rect("front", x, 40, 3, 4, C("2a0408")); T.rect("front", x, 40, 3, 1, C("6a1018"))   # 통풍구
    T.vgrad("side", dk(RED, .05), dk(RED, .4), noise=.01)
    for k in (0, 1, 46, 47): T.rect("side", 0, k, 48, 1, GOLDC)
    T.rect("side", 6, 6, 36, 34, dk(RED, .2)); T.rect("side", 6, 6, 36, 1, GOLDC); T.rect("side", 6, 39, 36, 1, GOLDC)
    T.rect("side", 6, 6, 1, 34, GOLDC); T.rect("side", 41, 6, 1, 34, GOLDC)
    # 뒤 전광판: 남색 + 로고 엠블럼 + 글자 로고 + 전구 테두리
    T.vgrad("disp", C("142048"), C("060a1c"))
    paste(T, "disp", f"{GUI}/logo_emblem.png", (14, 4, 28, 28)); paste(T, "disp", f"{GUI}/logo_word.png", (3, 34, 50, 16))
    for x in range(1, 56, 4): T.disc("disp", x + 1, 1.5, 1.3, C("ffe08a")); T.disc("disp", x + 1, 62.5, 1.3, C("ffe08a"))
    for y in range(5, 62, 4): T.disc("disp", 1.5, y, 1.3, C("ffe08a")); T.disc("disp", 54.5, y, 1.3, C("ffe08a"))
    T.rect("disp", 8, 53, 40, 6, C("2a0a10")); T.text("disp", 10, 55, 36, C("ff5a4a"))
    T.vgrad("dispb", C("2a2c34"), C("15161a"))
    # 지붕 띠: 전구
    T.fill("marq", C("1a1c24"))
    for x in range(2, 72, 5): T.disc("marq", x + 1, 8, 2.1, C("ffd860") if (x // 5) % 2 else C("ff6a50")); T.disc("marq", x + 0.4, 7.2, 0.7, C("fff8e0"))
    T.rect("marq", 0, 0, 72, 1, GOLDC); T.rect("marq", 0, 15, 72, 1, GOLDC)
    T.vgrad("top", C("2a2c34"), C("101114"))
    T.fill("gold", GOLDC, .02); T.rect("gold", 0, 0, 8, 2, C("fff0b0")); T.rect("gold", 0, 6, 8, 2, C("8a6018"))
    T.fill("dark", C("16171c"), .02); T.fill("red", RED, .02)
    T.fill("felt", C("0e5a2e"), .03); T.rect("felt", 0, 0, 24, 1, C("1e8a48"))
    # 베팅 버튼 판
    T.fill("panel", C("1a1c22"))
    for i, c in enumerate([C("e0302a"), C("20202a"), C("2a9a4a"), C("e0b048"), C("3a6ad0"), C("e0302a"), C("f0f0f0")]):
        T.disc("panel", 5 + i * 7.5, 9, 3.0, dk(c, .35)); T.disc("panel", 5 + i * 7.5, 8.5, 2.5, c); T.disc("panel", 4.2 + i * 7.5, 7.6, 0.8, lt(c, .5))
    T.rect("panel", 3, 16, 50, 5, C("05080a")); T.text("panel", 5, 18, 44, C("7affb0"))      # 작은 표시창
    T.vgrad("wood", C("8a5228"), C("4a2810"), noise=.03)
    for y in range(0, 16, 3): T.rect("wood", 0, y, 24, 1, C("6a3a18"))
    T.vgrad("chrome", C("f2f4f6"), C("7a8088"))
    T.fill("bulb", C("ffe08a")); T.disc("bulb", 3, 3, 1.5, C("fffbe8"))
    T.fill("bulb2", C("ff6a50")); T.disc("bulb2", 3, 3, 1.5, C("ffe0d8"))
    T.fill("glass", C("cfe8ff", 70))

    m = Model(T)
    A = ("north", "south", "east", "west", "up", "down")
    # ── 아래칸: 받침 · 캐비닛 · 비스듬한 베팅판 · 칩 받침
    m.box((0.5, 0, 1.0), (15.5, 1.5, 15.5), {f: "dark" for f in A})
    m.box((1.0, 1.5, 3.0), (15.0, 13.0, 15.0), {"north": "front", "south": "side", "east": "side", "west": "side", "down": "dark", "up": "dark"})
    m.box((0.8, 12.6, 2.8), (15.2, 13.2, 15.2), {f: "gold" for f in A})                       # 금 테
    boxr(m, (1.0, 10.0, 0.6), (15.0, 11.0, 6.0), {"up": "panel", "north": "gold", "south": "dark", "east": "dark", "west": "dark", "down": "dark"}, "x", 22.5, (8, 10.0, 3.0))
    m.box((2.0, 8.6, 0.8), (14.0, 9.2, 3.0), {f: "chrome" for f in A})                        # 손 받침
    for i in range(7): m.cube((2.2 + i * 1.65, 11.3, 2.2), (3.2 + i * 1.65, 11.8, 3.2), "bulb" if i % 2 else "bulb2")
    # ── 위: 룰렛 그릇 (나무 테 + 초록 펠트, 휠은 렌더러) · 금 기둥 · 뒤 전광판 · 지붕 띠
    m.cyl(8, 9, 6.6, 13.2, 14.6, ("tile", "wood"), ("tile", "felt"), ("tile", "dark"))
    m.cyl(8, 9, 6.9, 14.6, 15.4, ("tile", "gold"), None, None)
    for (x, z) in [(1.4, 3.4), (13.6, 3.4)]:
        m.box((x, 13.2, z), (x + 1.0, 29.0, z + 1.0), {f: "gold" for f in A})
        m.cube((x - 0.2, 13.2, z - 0.2), (x + 1.2, 14.2, z + 1.2), "dark")
    m.box((1.0, 13.2, 14.2), (15.0, 30.0, 15.8), {"north": "disp", "south": "dispb", "east": "dark", "west": "dark", "up": "dark", "down": "dark"})
    m.box((0.5, 29.0, 2.8), (15.5, 31.6, 16.0), {"north": "marq", "south": "marq", "east": ("marq", 0, 0, .6, 1), "west": ("marq", 0, 0, .6, 1), "up": "top", "down": "dark"})
    for (x, z) in [(2, 3.6), (14, 3.6)]: m.cube((x - 0.6, 31.6, z - 0.6), (x + 0.6, 32.0, z + 0.6), "bulb")
    T.save()
    os.makedirs(f"{RES}/models/block", exist_ok=True)
    json.dump({"textures": {"t": "encroach:item/food3d/idh_roulette_machine", "particle": "encroach:item/food3d/idh_roulette_machine"}, "elements": m.el},
              open(f"{RES}/models/block/idh_roulette_machine.json", "w"), indent=1)
    json.dump({"textures": {"particle": "encroach:item/food3d/idh_roulette_machine"}, "elements": []},
              open(f"{RES}/models/block/idh_roulette_machine_top.json", "w"), indent=1)
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    v = {}
    for f, y in rot.items():
        v[f"facing={f},half=lower"] = {"model": "encroach:block/idh_roulette_machine", "y": y}
        v[f"facing={f},half=upper"] = {"model": "encroach:block/idh_roulette_machine_top", "y": y}
    json.dump({"variants": v}, open(f"{RES}/blockstates/idh_roulette_machine.json", "w"), indent=1)
    # 아이템: 블록 모델을 줄여서
    json.dump({"parent": "encroach:block/idh_roulette_machine", "display": {
        "gui": {"rotation": [25, 210, 0], "translation": [0, -3.2, 0], "scale": [0.42, 0.42, 0.42]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.3, 0.3, 0.3]},
        "fixed": {"rotation": [0, 180, 0], "translation": [0, -3, 0], "scale": [0.45, 0.45, 0.45]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 1.5, 0], "scale": [0.3, 0.3, 0.3]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.32, 0.32, 0.32]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.32, 0.32, 0.32]}}},
        open(f"{RES}/models/item/idh_roulette_machine.json", "w"), indent=2)
    # 부수면 머신 (아래칸만 떨굼)
    D = "/home/claude/encroach/src/main/resources/data/encroach/loot_table/blocks"
    os.makedirs(D, exist_ok=True)
    json.dump({"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "encroach:idh_roulette_machine"}],
               "conditions": [{"condition": "minecraft:block_state_property", "block": "encroach:idh_roulette_machine", "properties": {"half": "lower"}},
                              {"condition": "minecraft:survives_explosion"}]}], "random_sequence": "encroach:blocks/idh_roulette_machine"},
              open(f"{D}/idh_roulette_machine.json", "w"), indent=1)

if __name__ == "__main__":
    tablet(); machine(); print("ok")

def tablet_icon():
    """인벤토리용 16×16 (Farmer's Delight 규칙: 검은 테두리 대신 재질의 어두운 색)"""
    from PIL import Image
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); p = im.load()
    def H(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
    for y in range(3, 14):
        for x in range(1, 15):
            if (x, y) in ((1, 3), (14, 3), (1, 13), (14, 13)): continue
            p[x, y] = H("2a2c34")
    for x in range(2, 14): p[x, 3] = H("5a5e6a"); p[x, 13] = H("15161a")
    for y in range(4, 13): p[1, y] = H("3e414c"); p[14, y] = H("15161a")
    for y in range(4, 12):
        for x in range(2, 14): p[x, y] = H("142048") if y < 8 else H("0a1230")
    for (x, y, c) in [(7, 5, "f7d678"), (8, 5, "f7d678"), (6, 6, "d6a23a"), (7, 6, "fff4c4"), (8, 6, "f7d678"), (9, 6, "d6a23a"), (7, 7, "d6a23a"), (8, 7, "96621a")]:
        p[x, y] = H(c)
    for i, c in enumerate(["b8221a", "1e8a48", "5a3ab0", "e0b048"]): p[3 + i * 3, 10] = H(c); p[4 + i * 3, 10] = H(c)
    p[5, 8] = H("e0b048"); p[6, 8] = H("e0b048"); p[7, 8] = H("e0b048"); p[8, 8] = H("e0b048"); p[9, 8] = H("e0b048"); p[10, 8] = H("e0b048")
    p[11, 13] = H("c8a040"); p[12, 13] = H("c8a040")
    im.save(f"{RES}/textures/item/idh_tablet.png")

if __name__ == "__main__":
    tablet_icon(); tablet(); print("icon ok")

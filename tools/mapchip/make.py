"""지역 지도 칩 (요구 #187): 데이터칩과 같은 크기(슬롯에 맞음) — 남색 기판 · 호박색 손잡이 · 양면에 접힌 지도 라벨 (녹색 땅 · 파란 물 · 빨간 길 · 핀)"""
import json
from PIL import Image
A = "/home/claude/encroach/src/main/resources/assets/encroach"
T = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); P = T.load()
def rect(x0, y0, x1, y1, f):
    for y in range(y0, y1):
        for x in range(x0, x1): P[x, y] = f(x - x0, y - y0)
PCB = [(22, 30, 56), (30, 42, 76), (44, 62, 104)]
rect(0, 0, 12, 20, lambda x, y: (PCB[2] if (x in (2, 3) and y > 3) or (y == 8 and x > 1) or (x == 9 and 8 < y < 16) else PCB[1] if (x * 3 + y) % 5 else PCB[0]) + (255,))
# 지도 라벨 8x8: 종이 테두리 + 땅/물/길/핀
MAP = ["PPPPPPPP",
       "PGGGWWWP",
       "PGRRRWWP",
       "PGGRGWWP",
       "PRRRGGWP",
       "PGGRGXGP",
       "PGGRGGGP",
       "PPPPPPPP"]
C = {"P": (236, 224, 190), "G": (120, 170, 96), "W": (80, 140, 200), "R": (200, 60, 44), "X": (240, 200, 40)}
rect(12, 0, 20, 8, lambda x, y: C[MAP[y][x]] + (255,))
rect(20, 0, 30, 3, lambda x, y: ((226, 186, 80) if x % 2 == 0 else (150, 118, 40)) + (255,))   # 금 접점
rect(20, 4, 24, 8, lambda x, y: (24, 24, 26, 255) if (x, y) != (0, 0) else (90, 90, 96, 255)) # IC
rect(24, 4, 26, 6, lambda x, y: (60, 255, 120, 255))                                          # LED (녹색)
rect(0, 20, 12, 24, lambda x, y: ((240, 170, 50) if y == 0 else (196, 128, 30)) + (255,))      # 호박색 손잡이
rect(12, 8, 16, 28, lambda x, y: (26, 30, 44, 255))
rect(26, 4, 30, 8, lambda x, y: (12, 12, 14, 255))
T.save(f"{A}/textures/item/map_chip_3d.png")
m = json.load(open(f"{A}/models/item/skill_chip_3d.json"))
m["credit"] = "encroach — 지역 지도 칩 (손에 든 3D)"
m["textures"] = {"t": "encroach:item/map_chip_3d", "particle": "encroach:item/map_chip_3d"}
for e in m["elements"]:
    for f in e["faces"].values(): f.pop("tintindex", None)
json.dump(m, open(f"{A}/models/item/map_chip_3d.json", "w"), indent=2, ensure_ascii=False)
# 인벤토리 아이콘 16x16: 칩 몸체 + 큰 지도 라벨
I = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); Q = I.load()
for y in range(1, 15):
    for x in range(4, 12): Q[x, y] = PCB[1] + (255,) if (x + y) % 4 else PCB[0] + (255,)
for x in range(4, 12): Q[x, 1] = (240, 170, 50, 255); Q[x, 2] = (196, 128, 30, 255)
for x in range(5, 11): Q[x, 14] = (226, 186, 80, 255) if x % 2 else (150, 118, 40, 255)
for y in range(4, 12):
    for x in range(3, 13):
        Q[x, y] = (236, 224, 190, 255)
LBL = ["GGWWWWWW", "GRRRWWWW", "GGGRGWWW", "RRRRGGWW", "GGGRGXGW", "GGGRGGGG"]
for j, row in enumerate(LBL):
    for i, ch in enumerate(row): Q[4 + i, 5 + j] = C[ch] + (255,)
for x in range(3, 13): Q[x, 4] = (180, 166, 130, 255); Q[x, 11] = (180, 166, 130, 255)
Q[10, 9] = (255, 230, 60, 255); Q[10, 8] = (220, 40, 30, 255)
I.save(f"{A}/textures/item/map_chip.png")
json.dump({"loader": "neoforge:separate_transforms", "base": {"parent": "encroach:item/map_chip_3d"},
           "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": "encroach:item/map_chip"}}}},
          open(f"{A}/models/item/map_chip.json", "w"), indent=2)
I.resize((128, 128), Image.NEAREST).save("/tmp/map_chip_icon.png"); T.resize((256, 256), Image.NEAREST).save("/tmp/map_chip_tex.png")
print("ok")

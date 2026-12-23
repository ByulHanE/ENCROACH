"""방독면 · 방독면 필터 아이템 (12/11): 아이템 그림(16×16) · 3D 아이템 모델 · lang · 조합법
캐러밴 상인 방독면(H 몸통 + 양 볼 필터)과 같은 색 · 모양. python3 tools/gasmask/make_item.py"""
import json, os, sys
from PIL import Image
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
sys.path.insert(0, os.path.join(ROOT, "tools/mobdocs/caravan_merchant"))
import merchant_design_v2 as D
RES = os.path.join(ROOT, "src/main/resources")
TEX = os.path.join(RES, "assets/encroach/textures/item"); MOD = os.path.join(RES, "assets/encroach/models/item"); REC = os.path.join(RES, "data/encroach/recipe")
RUB, RUB_L, RUB_D = (60, 62, 66), (90, 93, 98), (42, 43, 46)
OLV, OLV_L, OLV_D = (110, 116, 88), (156, 160, 132), (86, 91, 69)
def px(c, k=4): return D.jit(c, k) + (255,)

# ---- 방독면 그림: 4×4 칸 조각
t = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
def fill(x0, y0, w, h, f):
    for j in range(h):
        for i in range(w): t.putpixel((x0 + i, y0 + j), f(i, j))
fill(0, 0, 4, 4, lambda i, j: px(RUB_L if j == 0 else RUB, 3))                       # 고무 (A)
fill(4, 0, 4, 4, lambda i, j: px(RUB_D, 2))                                             # 짙은 고무 (B)
fill(8, 0, 4, 4, lambda i, j: px(RUB_L if j % 2 == 0 else (34, 35, 38), 2))            # 밸브 가로 틈 (C)
fill(12, 0, 4, 4, lambda i, j: px(OLV_D, 2) if i in (0, 3) and j in (0, 3) else px(OLV_L, 3) if i in (0, 3) or j in (0, 3) else px((48, 50, 40), 2))   # 필터 앞 (D)
fill(0, 4, 8, 4, lambda i, j: px(OLV_L if j == 0 else OLV_D if j == 3 else OLV, 3))    # 필터 옆 (E)
fill(8, 4, 8, 4, lambda i, j: px(RUB_L if j == 0 else RUB_D if (i in (0, 7)) else RUB, 3))   # 몸통 앞 (F)
fill(0, 8, 8, 2, lambda i, j: px((58, 48, 38), 3))                                     # 끈 (G)
t.save(os.path.join(TEX, "gas_mask.png"))
UV = {"A": [0, 0, 4, 4], "B": [4, 0, 8, 4], "C": [8, 0, 12, 4], "D": [12, 0, 16, 4], "E": [0, 4, 8, 8], "F": [8, 4, 16, 8], "G": [0, 8, 8, 10]}
def el(f, to, front, side="A", back="B", top="A", bot="B"):
    fc = {"north": front, "south": back, "east": side, "west": side, "up": top, "down": bot}
    return {"from": f, "to": to, "faces": {k: {"texture": "#t", "uv": UV[v]} for k, v in fc.items()}}
# 아이템 공간 (0~16, 앞 = north). 머리 지역 → ×1.5
els = [
    el([3.5, 5.75, 7.7], [12.5, 10.25, 9.2], "F"),                 # 고무 몸통
    el([6.5, 6.35, 6.65], [9.5, 9.35, 7.7], "C"),                  # 날숨 밸브
    el([2.3, 6.05, 7.1], [5.3, 9.05, 8.6], "B", "B", "B", "B", "B"),   # 볼 연결부
    el([10.7, 6.05, 7.1], [13.7, 9.05, 8.6], "B", "B", "B", "B", "B"),
    el([0.2, 5.4, 5.6], [4.7, 9.9, 8.6], "D", "E", "B", "E", "E"),     # 필터 (오른 · 왼)
    el([11.3, 5.4, 5.6], [15.8, 9.9, 8.6], "D", "E", "B", "E", "E"),
    el([3.5, 7.0, 9.2], [12.5, 7.75, 10.4], "G", "G", "G", "G", "G"),  # 머리 끈 (뒤로)
]
disp = {"gui": {"rotation": [18, 200, 0], "translation": [0, 0.5, 0], "scale": [1.05, 1.05, 1.05]},
        "fixed": {"rotation": [0, 180, 0], "scale": [1, 1, 1]},
        "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
        "head": {"scale": [0, 0, 0]},                                                   # 머리에 쓴 모습은 GasMaskLayer 가 그림
        "thirdperson_righthand": {"rotation": [0, 160, 0], "translation": [0, 2, 1], "scale": [0.55, 0.55, 0.55]},
        "thirdperson_lefthand": {"rotation": [0, 160, 0], "translation": [0, 2, 1], "scale": [0.55, 0.55, 0.55]},
        "firstperson_righthand": {"rotation": [0, 150, 0], "translation": [1, 3, 0], "scale": [0.6, 0.6, 0.6]},
        "firstperson_lefthand": {"rotation": [0, 210, 0], "translation": [1, 3, 0], "scale": [0.6, 0.6, 0.6]}}
json.dump({"gui_light": "front", "textures": {"t": "encroach:item/gas_mask", "particle": "encroach:item/gas_mask"}, "elements": els, "display": disp},
          open(os.path.join(MOD, "gas_mask.json"), "w"), indent=1)

# ---- 필터 그림 · 모델 (올리브 깡통 + 그물 앞 뚜껑)
f = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for j in range(8):
    for i in range(8): f.putpixel((i, j), px(OLV_D, 2) if i in (0, 7) and j in (0, 7) else px(OLV_L, 3) if i in (0, 7) or j in (0, 7) else px((48, 50, 40) if (i + j) % 2 else (70, 74, 58), 2))
for j in range(8):
    for i in range(8): f.putpixel((8 + i, j), px(OLV_L if j in (0, 1) else OLV_D if j == 7 else OLV, 3))
for j in range(4):
    for i in range(8): f.putpixel((i, 8 + j), px(RUB_D, 2))
f.save(os.path.join(TEX, "gas_mask_filter.png"))
U2 = {"F": [0, 0, 8, 8], "S": [8, 0, 16, 8], "R": [0, 8, 8, 12]}
def el2(a, b, front, side="S", back="R", top="S", bot="S"):
    fc = {"north": front, "south": back, "east": side, "west": side, "up": top, "down": bot}
    return {"from": a, "to": b, "faces": {k: {"texture": "#t", "uv": U2[v]} for k, v in fc.items()}}
els2 = [el2([4, 4, 4], [12, 12, 10], "F"), el2([5.5, 5.5, 10], [10.5, 10.5, 12], "R", "R", "R", "R", "R")]
disp2 = dict(disp); disp2 = {k: v for k, v in disp.items() if k != "head"}
disp2["gui"] = {"rotation": [25, 210, 0], "scale": [0.95, 0.95, 0.95]}
json.dump({"gui_light": "front", "textures": {"t": "encroach:item/gas_mask_filter", "particle": "encroach:item/gas_mask_filter"}, "elements": els2, "display": disp2},
          open(os.path.join(MOD, "gas_mask_filter.json"), "w"), indent=1)

# ---- 조합법 (실제 상표 · 기관 표시 없음)
json.dump({"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": [" S ", "FIF", " L "],
           "key": {"S": {"item": "minecraft:string"}, "F": {"item": "encroach:gas_mask_filter"}, "I": {"item": "minecraft:iron_ingot"}, "L": {"item": "minecraft:leather"}},
           "result": {"id": "encroach:gas_mask", "count": 1}}, open(os.path.join(REC, "gas_mask.json"), "w"), indent=2)
json.dump({"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" N ", "PCP", " N "],
           "key": {"N": {"item": "minecraft:iron_nugget"}, "P": {"item": "minecraft:paper"}, "C": {"item": "minecraft:charcoal"}},
           "result": {"id": "encroach:gas_mask_filter", "count": 2}}, open(os.path.join(REC, "gas_mask_filter.json"), "w"), indent=2)

# ---- lang
L = {"item.encroach.gas_mask": ("방독면", "Gas Mask"),
     "item.encroach.gas_mask_filter": ("방독면 필터", "Gas Mask Filter"),
     "tooltip.encroach.gas_mask": ("필터 %s%%", "Filter %s%%"),
     "tooltip.encroach.gas_mask.how": ("머리에 쓰면 포자 · 포자 구름을 막음 (막을 때마다 필터가 닳음)", "Worn on the head: blocks spores and spore clouds (uses up the filter)"),
     "tooltip.encroach.gas_mask_filter": ("들고 우클릭: 쓰고 있는 방독면 필터 갈아 끼우기", "Right-click: replace the filter of the gas mask you are wearing"),
     "message.encroach.gas_mask.empty": ("방독면 필터가 다 됐다 — 이제 아무것도 못 막는다", "Gas mask filter used up - it no longer protects you"),
     "message.encroach.gas_mask.no_mask": ("방독면을 쓰거나 다른 손에 들고 있어야 한다", "Wear a gas mask or hold one in your other hand"),
     "message.encroach.gas_mask.full": ("필터가 아직 새것이다", "The filter is still fresh"),
     "message.encroach.gas_mask.swapped": ("필터를 새것으로 갈아 끼웠다", "Filter replaced")}
for code, k in (("ko_kr", 0), ("en_us", 1)):
    p = os.path.join(RES, f"assets/encroach/lang/{code}.json"); d = json.load(open(p, encoding="utf-8"))
    for key, v in L.items(): d[key] = v[k]
    json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok")

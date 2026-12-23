"""담뱃갑 · 라이터 · 성냥갑을 손에 들었을 때 3D (인벤토리 칸은 2D 그림 그대로) — python3 held3d.py
재질은 연출 소품과 같은 smoke_props.png (props.py)"""
import json, sys
A = "/home/claude/encroach/src/main/resources/assets/encroach"
SW = {"paper": (0, 0), "filter": (4, 0), "steel": (16, 0), "gold": (12, 4), "pack": (4, 4), "packw": (8, 4), "box": (16, 4), "strike": (20, 4), "head": (0, 4), "wood": (28, 0), "red": (20, 0)}
def uv(n): u, v = SW[n]; return [u / 2, v / 2, u / 2 + 2, v / 2 + 2]
def box(fr, to, mat, faces=None, rot=None):
    fs = faces or ("north", "south", "east", "west", "up", "down")
    e = {"from": fr, "to": to, "faces": {f: {"uv": uv(mat), "texture": "#t"} for f in fs}}
    if rot: e["rotation"] = rot
    return e
DISP = {"firstperson_righthand": {"rotation": [0, -20, 0], "translation": [1.5, 3.5, 0], "scale": [0.6, 0.6, 0.6]},
        "firstperson_lefthand": {"rotation": [0, 20, 0], "translation": [-1.5, 3.5, 0], "scale": [0.6, 0.6, 0.6]},
        "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 2.5, 1.0], "scale": [0.45, 0.45, 0.45]},
        "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 2.5, 1.0], "scale": [0.45, 0.45, 0.45]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
        "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
        "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]}}
def write(name, els, sprite, disp=None):
    d = json.loads(json.dumps(DISP))
    if disp: d.update(disp)
    json.dump({"textures": {"t": "encroach:item/smoke_props", "particle": "encroach:item/smoke_props"}, "elements": els, "display": d},
              open(f"{A}/models/item/{name}_3d.json", "w"), indent=1)
    json.dump({"loader": "neoforge:separate_transforms", "base": {"parent": f"encroach:item/{name}_3d"},
               "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{sprite}"}}}},
              open(f"{A}/models/item/{name}.json", "w"), indent=2)
# 담뱃갑 (뚜껑 닫힘): 몸통 · 금박 띠 · 뚜껑 · 앞면 흰 상표 띠
write("cigarette_pack", [box([5, 3, 6.5], [11, 11, 9.5], "pack"), box([4.95, 8.6, 6.45], [11.05, 9.2, 9.55], "gold"),
                         box([4.95, 11, 6.45], [11.05, 13, 9.55], "pack"), box([4.9, 10.9, 6.4], [11.1, 11.1, 9.6], "packw"),
                         box([6, 5, 9.5], [10, 7.6, 9.56], "packw", ("south",))], "cigarette_pack")
# 기름 라이터 (뚜껑 닫힘): 몸통 · 뚜껑 · 경첩 띠
write("lighter", [box([6.5, 3, 7], [9.5, 8.5, 9], "steel"), box([6.5, 8.6, 7], [9.5, 10.6, 9], "steel"), box([6.4, 8.45, 6.95], [9.6, 8.65, 9.05], "gold"),
                  box([9.5, 8.2, 7.6], [9.8, 9.0, 8.4], "steel")], "lighter",
      {"firstperson_righthand": {"rotation": [0, -20, 0], "translation": [1.5, 3.5, 0], "scale": [0.7, 0.7, 0.7]},
       "firstperson_lefthand": {"rotation": [0, 20, 0], "translation": [-1.5, 3.5, 0], "scale": [0.7, 0.7, 0.7]}})
# 성냥갑 (세워 들기): 겉 껍데기 · 양옆 마찰면 · 상표 · 위로 살짝 나온 서랍과 성냥 머리
write("matches", [box([5.5, 3, 7], [10.5, 11, 9], "box"), box([5.35, 3.4, 7.2], [5.5, 10.6, 8.8], "strike"), box([10.5, 3.4, 7.2], [10.65, 10.6, 8.8], "strike"),
                  box([6.4, 5, 9], [9.6, 9, 9.06], "packw", ("south",)), box([5.7, 11, 7.2], [10.3, 11.8, 8.8], "packw"),
                  box([6.2, 11.8, 7.6], [6.9, 12.4, 8.3], "head"), box([7.4, 11.8, 7.6], [8.1, 12.4, 8.3], "head"), box([8.6, 11.8, 7.6], [9.3, 12.4, 8.3], "head")], "matches")
print("ok")

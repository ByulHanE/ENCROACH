"""담뱃갑 · 라이터 · 성냥갑을 손에 들었을 때(1인칭 · 3인칭) · 땅 · 액자의 3D 모델 — 1인칭 연출 소품(smoke_*)과 같은 모양 · 재질
python3 tools/smoke/held_models.py && python3 tools/smoke/resources.py"""
import json, copy
A = "/home/claude/encroach/src/main/resources/assets/encroach/models/item"
def els(name): return copy.deepcopy(json.load(open(f"{A}/{name}.json"))["elements"])
def uv(n):
    SW = {"pack": (4, 4), "gold": (12, 4), "packw": (8, 4), "filter": (4, 0)}
    u, v = SW[n]; return [u / 2, v / 2, u / 2 + 2, v / 2 + 2]
def box(fr, to, mat):
    return {"from": fr, "to": to, "faces": {f: {"uv": uv(mat), "texture": "#t"} for f in ("north", "south", "east", "west", "up", "down")}}
def disp(fp, tp, rot_fp=(5, -25, 0), tr_fp=(2.0, 3.5, -1.5)):
    return {"firstperson_righthand": {"rotation": list(rot_fp), "translation": list(tr_fp), "scale": [fp] * 3},
            "firstperson_lefthand": {"rotation": [rot_fp[0], -rot_fp[1], -rot_fp[2]], "translation": [-tr_fp[0], tr_fp[1], tr_fp[2]], "scale": [fp] * 3},
            "thirdperson_righthand": {"rotation": [-10, 0, 0], "translation": [0, 2.5, 1.5], "scale": [tp] * 3},
            "thirdperson_lefthand": {"rotation": [-10, 0, 0], "translation": [0, 2.5, 1.5], "scale": [tp] * 3},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.8, 0.8, 0.8]},
            "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [1.4, 1.4, 1.4]},
            "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]}}
TEX = {"t": "encroach:item/smoke_props", "particle": "encroach:item/smoke_props"}
# 닫힌 담뱃갑: 몸통 + 금박 띠 + 닫힌 뚜껑 + 필터 세 개가 살짝 비침
pack = [box([5, 2, 6.5], [11, 10, 9.5], "pack"), box([5.05, 7.6, 6.45], [10.95, 8.2, 9.55], "gold"),
        box([4.95, 10, 6.45], [11.05, 12, 9.55], "pack"), box([5.1, 9.85, 6.4], [10.9, 10.1, 9.6], "packw"),
        box([6, 3, 9.5], [10, 5.2, 9.58], "packw"), box([6, 3, 6.42], [10, 5.2, 6.5], "packw"), box([6.8, 3.6, 9.58], [9.2, 4.6, 9.62], "filter")]
json.dump({"credit": "encroach — 담뱃갑 (손에 든 3D)", "textures": TEX, "elements": pack, "display": disp(1.0, 0.75)}, open(f"{A}/cigarette_pack_held.json", "w"), indent=1)
json.dump({"credit": "encroach — 기름 라이터 (손에 든 3D)", "textures": TEX, "elements": els("smoke_lighter"), "display": disp(1.25, 0.95, tr_fp=(2.0, 3.0, -1.5))},
          open(f"{A}/lighter_held.json", "w"), indent=1)
mb = els("smoke_matchbox") + els("smoke_tray_0")
json.dump({"credit": "encroach — 성냥갑 (손에 든 3D)", "textures": TEX, "elements": mb, "display": disp(1.2, 0.9, rot_fp=(-50, -25, 0), tr_fp=(2.0, 4.0, -1.0))},
          open(f"{A}/matches_held.json", "w"), indent=1)
print("ok")

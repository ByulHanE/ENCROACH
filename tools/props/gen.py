"""모든 오브젝트를 굽고(텍스처·모델·아이템 모델), 블록스테이트·전리품·언어·충돌 모양(Java)을 씀. 미리보기 한 장도 그림."""
import json, os, sys, math
sys.path.insert(0, os.path.dirname(__file__))
from core import build, shapes, ROOT
from specs import ALL

DATA = "/home/claude/encroach/src/main/resources/data/encroach"
JAVA = "/home/claude/encroach/src/main/java/com/example/encroach/block/prop/PropShapes.java"
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}

def blockstate(name, tall, variants, extra):
    v = {}
    for f, y in ROT.items():
        parts = [("lower", "upper")] if tall else [None]
        if extra == "lit":
            for lit in ("false", "true"):
                m = f"encroach:block/prop/{name}{'_lit' if lit == 'true' else ''}"
                v[f"facing={f},lit={lit}"] = {"model": m, "y": y}
        elif extra in ("stock", "level"):
            prop = "stock" if extra == "stock" else "level"
            for k in range(4):
                suf = "_empty" if k == 0 else ""
                for half in ("lower", "upper"):
                    v[f"facing={f},half={half},{prop}={k}"] = {"model": f"encroach:block/prop/{name}{suf}_{half}", "y": y}
        elif tall:
            for half in ("lower", "upper"):
                v[f"facing={f},half={half}"] = {"model": f"encroach:block/prop/{name}_{half}", "y": y}
        else:
            v[f"facing={f}"] = {"model": f"encroach:block/prop/{name}", "y": y}
    return {"variants": v}

def loot(name, tall):
    e = {"type": "minecraft:item", "name": f"encroach:{name}"}
    pool = {"rolls": 1, "entries": [e], "conditions": [{"condition": "minecraft:survives_explosion"}]}
    if tall:
        pool["conditions"].append({"condition": "minecraft:block_state_property", "block": f"encroach:{name}", "properties": {"half": "lower"}})
    return {"type": "minecraft:block", "pools": [pool]}

EXTRA = {"ceiling_light": "lit", "vending_machine": "stock", "water_cooler": "level"}
java_shapes = []
for name, boxes, tall, render, variants, ko, en in ALL:
    models, S = build(name, boxes, variants, render, seed=sum(map(ord, name)) * 7, tall=tall)
    json.dump(blockstate(name, tall, variants, EXTRA.get(name)), open(f"{ROOT}/blockstates/{name}.json", "w"), indent=1)
    os.makedirs(f"{DATA}/loot_table/blocks", exist_ok=True)
    json.dump(loot(name, tall), open(f"{DATA}/loot_table/blocks/{name}.json", "w"), indent=1)
    sh = shapes(boxes, tall)
    for part, lst in sh.items():
        key = name.upper() + ("_" + part.upper() if part else "")
        rows = ",\n            ".join("{" + ", ".join(f"{v}" for v in r) + "}" for r in lst if r[3] > r[0] and r[4] > r[1] and r[5] > r[2])
        java_shapes.append(f"    public static final double[][] {key} = {{\n            {rows}}};")
    print(f"{name:18s} atlas {S}  models {len(models)}")

# 언어
for lang, idx in (("ko_kr", 5), ("en_us", 6)):
    p = f"{ROOT}/lang/{lang}.json"; d = json.load(open(p, encoding="utf-8"))
    for row in ALL: d[f"block.encroach.{row[0]}"] = row[idx]
    json.dump(d, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

os.makedirs(os.path.dirname(JAVA), exist_ok=True)
open(JAVA, "w").write("package com.example.encroach.block.prop;\n\n/** 자동 생성 (tools/props/gen.py): 오브젝트 충돌 상자 (1/16 단위, 정면 북쪽) — 직접 고치지 말 것 */\n"
                      "public final class PropShapes {\n    private PropShapes() {}\n" + "\n".join(java_shapes) + "\n}\n")
print("ok")

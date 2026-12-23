"""23차 오브젝트(새솔빛여고 확장판 학교 집기, 요구 #205)만 생성 → 텍스처·모델·블록 상태·전리품·언어 + PropShapes14.java (gen2 를 다시 돌리지 않게 따로)"""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from core import build_multi, ROOT
from specs23 import ALL23 as ALL12
DATA = "/home/claude/encroach/src/main/resources/data/encroach"
JAVA = "/home/claude/encroach/src/main/java/com/example/encroach/block/prop/PropShapes14.java"
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
java = []; meta = []
from removed import REMOVED; ALL12 = [a for a in ALL12 if a[0] not in REMOVED]          # 요구 #145: 지운 오브젝트는 다시 만들지 않음
for name, boxes, size, render, ko, en, cat in ALL12:
    seed = sum(map(ord, name)) * 7
    w, h, d = size
    parts, shp, S = build_multi(name, boxes, size, render, seed=seed)
    have = {p[0] for p in parts}; n = w * h * d
    bs = {"variants": {}}
    for f, y in ROT.items():
        for idx in range(max(2, n)):                                        # 1칸짜리도 part 0~1 상태가 있음 (MultiPropBlock)
            bs["variants"][f"facing={f},part={idx}"] = {"model": f"encroach:block/prop/{name}_p{idx}" if idx in have else "encroach:block/prop/empty", "y": y}
    rows = [";".join(",".join(map(str, r)) for r in shp.get(idx, [])) for idx in range(n)]
    java.append(f'    public static final double[][][] {name.upper()} = PropShapes2.s3("' + "|".join(rows) + '");')
    java.append(f'    public static final int[] {name.upper()}_PARTS = PropShapes2.ia("' + ",".join(str(p[0]) for p in sorted(parts)) + '");')
    json.dump(bs, open(f"{ROOT}/blockstates/{name}.json", "w"), indent=1)
    json.dump({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"encroach:{name}"}],
               "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, open(f"{DATA}/loot_table/blocks/{name}.json", "w"), indent=1)
    meta.append((name, ko, en)); print(f"{name:26s} {size} S={S}")
for lang, idx in (("ko_kr", 1), ("en_us", 2)):
    p = f"{ROOT}/lang/{lang}.json"; dd = json.load(open(p, encoding="utf-8"))
    for m in meta: dd[f"block.encroach.{m[0]}"] = m[idx]
    json.dump(dd, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
open(JAVA, "w").write("package com.example.encroach.block.prop;\n\n/** 자동 생성 (tools/props/gen23.py): 23차 오브젝트 충돌 상자 — 직접 고치지 말 것 */\n"
                      "public final class PropShapes14 {\n    private PropShapes14() {}\n" + "\n".join(java) + "\n}\n")
print("ok", len(meta))

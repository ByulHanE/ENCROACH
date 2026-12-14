"""2차 오브젝트 생성: 한 칸짜리는 PropBlock, 여러 칸은 MultiPropBlock(부품 번호 part)."""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from core import build, build_multi, shapes, ROOT
from specs2 import ALL2
from specs3 import ALL3
from specs4 import ALL4
from specs5 import ALL5
from specs6 import ALL6
from specs7 import ALL7
from specs8 import ALL8
from specs9 import ALL9
from specs10 import ALL10
from specs11 import ALL11
ALL2 = [a for a in ALL2 if not a[0].startswith("logo_")] + ALL3 + ALL4 + ALL5 + ALL6 + ALL7 + ALL8 + ALL9 + ALL10 + ALL11
_seen = {}
for _a in ALL2: _seen[_a[0]] = _a          # 같은 이름은 나중 것(개조판)으로
ALL2 = list(_seen.values())

DATA = "/home/claude/encroach/src/main/resources/data/encroach"
JAVA = "/home/claude/encroach/src/main/java/com/example/encroach/block/prop/PropShapes2.java"
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
os.makedirs(f"{ROOT}/models/block/prop", exist_ok=True)
json.dump({"parent": "minecraft:block/block", "textures": {"particle": "minecraft:block/stone"}, "elements": []}, open(f"{ROOT}/models/block/prop/empty.json", "w"))
java = []; meta = []
from removed import REMOVED; ALL2 = [a for a in ALL2 if a[0] not in REMOVED]          # 요구 #145: 지운 오브젝트는 다시 만들지 않음
for name, boxes, size, render, ko, en, cat in ALL2:
    seed = sum(map(ord, name)) * 7
    w, h, d = size
    if size == (1, 1, 1):
        build(name, boxes, None, render, seed=seed)
        bs = {"variants": {f"facing={f}": {"model": f"encroach:block/prop/{name}", "y": y} for f, y in ROT.items()}}
        sh = shapes(boxes, False)[""]
        java.append(f'    public static final double[][] {name.upper()} = s2("' + ";".join(",".join(map(str, r)) for r in sh) + '");')
        n = 1
    else:
        parts, shp, S = build_multi(name, boxes, size, render, seed=seed)
        have = {p[0] for p in parts}
        n = w * h * d
        bs = {"variants": {}}
        for f, y in ROT.items():
            for idx in range(max(2, n)):                                    # 1칸짜리도 part 0~1 상태가 있음
                bs["variants"][f"facing={f},part={idx}"] = {"model": f"encroach:block/prop/{name}_p{idx}" if idx in have else "encroach:block/prop/empty", "y": y}
        rows = []
        for idx in range(n):
            lst = shp.get(idx, [])
            rows.append(";".join(",".join(map(str, r)) for r in lst))
        java.append(f'    public static final double[][][] {name.upper()} = s3("' + "|".join(rows) + '");')
        java.append(f'    public static final int[] {name.upper()}_PARTS = ia("' + ",".join(str(p[0]) for p in sorted(parts)) + '");')
    json.dump(bs, open(f"{ROOT}/blockstates/{name}.json", "w"), indent=1)
    json.dump({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"encroach:{name}"}],
               "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, open(f"{DATA}/loot_table/blocks/{name}.json", "w"), indent=1)
    meta.append((name, size, ko, en, cat))
    print(f"{name:22s} {size} parts {n}")
for lang, idx in (("ko_kr", 2), ("en_us", 3)):
    p = f"{ROOT}/lang/{lang}.json"; dd = json.load(open(p, encoding="utf-8"))
    for m in meta: dd[f"block.encroach.{m[0]}"] = m[idx]
    json.dump(dd, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
HELP = """    /** 문자열로 담아 둔 충돌 상자 풀기 (정적 초기화 코드가 64KB 를 넘지 않게) */
    static double[][] s2(String s) {
        if (s.isEmpty()) return new double[0][];
        String[] b = s.split(";"); double[][] o = new double[b.length][];
        for (int i = 0; i < b.length; i++) { String[] v = b[i].split(","); o[i] = new double[v.length]; for (int k = 0; k < v.length; k++) o[i][k] = Double.parseDouble(v[k]); }
        return o;
    }
    static double[][][] s3(String s) {
        String[] p = s.split("\\\\|", -1); double[][][] o = new double[p.length][][];
        for (int i = 0; i < p.length; i++) o[i] = s2(p[i]);
        return o;
    }
    static int[] ia(String s) {
        String[] v = s.split(","); int[] o = new int[v.length];
        for (int i = 0; i < v.length; i++) o[i] = Integer.parseInt(v[i].trim());
        return o;
    }
"""
open(JAVA, "w").write("package com.example.encroach.block.prop;\n\n/** 자동 생성 (tools/props/gen2.py): 2차 오브젝트 충돌 상자. 여러 칸은 [부품][상자][6] — 직접 고치지 말 것 */\n"
                      "public final class PropShapes2 {\n    private PropShapes2() {}\n" + HELP + "\n".join(java) + "\n}\n")
json.dump(meta, open("/home/claude/tools/props/meta2.json", "w"), ensure_ascii=False)
print("ok", len(meta))

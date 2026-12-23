"""반 블록 위에 놓는 '낮은' 소품 (12/12): 아스팔트 · 차선 반 블록 도로에서 폐차 · 콘크리트 방벽 · 기름통 · 라바콘이 반 칸 떠 보이던 것.
원래 모델의 모든 상자를 아래로 8px 내린 모델 · 블록 상태를 만듦 (블록: wheel.LowProps).  python3 tools/props/low_variants.py"""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
A = os.path.join(ROOT, "src/main/resources/assets/encroach")
NAMES = ["wrecked_sedan", "jersey_barrier", "oil_drum", "traffic_cone"]
def low_name(model_path, name):
    ns, p = model_path.split(":")
    base = p.split("/")[-1]
    if base == "empty": return model_path
    return "%s:%s/%s" % (ns, "/".join(p.split("/")[:-1]), base.replace(name, name + "_low", 1))
n_models = 0
for name in NAMES:
    bs = json.load(open(os.path.join(A, "blockstates", name + ".json")))
    out = {"variants": {}}
    for k, v in bs["variants"].items():
        v2 = dict(v); v2["model"] = low_name(v["model"], name); out["variants"][k] = v2
        src = v["model"]
        if src.endswith("/empty"): continue
        ns, p = src.split(":")
        mp = os.path.join(A, "models", p + ".json")
        dst = os.path.join(A, "models", low_name(src, name).split(":")[1] + ".json")
        if os.path.exists(dst) and os.path.getmtime(dst) > os.path.getmtime(mp): continue
        m = json.load(open(mp))
        for e in m.get("elements", []):
            e["from"][1] -= 8; e["to"][1] -= 8
            if "rotation" in e and "origin" in e["rotation"]: e["rotation"]["origin"][1] -= 8
            assert e["from"][1] >= -16, (src, e["from"])
        json.dump(m, open(dst, "w"), indent=1); n_models += 1
    json.dump(out, open(os.path.join(A, "blockstates", name + "_low.json"), "w"), indent=1)
print("ok", len(NAMES), "blockstates", n_models, "models")

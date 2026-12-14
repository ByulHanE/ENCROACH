"""보급 상자 전리품 표 4종 (12/9 · 63). 탄약·붕대는 AmmoGrade / MeleeLoot 가 코드로 끼워 넣음."""
import json, os, re, glob
ROOT = os.path.join(os.path.dirname(__file__), "..", "..")
OUT = os.path.join(ROOT, "src/main/resources/data/encroach/loot_table/chests")
def it(n, w, lo=1, hi=1):
    e = {"type": "minecraft:item", "name": n if ":" in n else "encroach:" + n, "weight": w}
    if hi > 1: e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e
def pool(lo, hi, *es): return {"rolls": {"type": "minecraft:uniform", "min": lo, "max": hi}, "entries": list(es)}
FOOD = [it("bottled_water", 12, 2, 4), it("purified_water", 8, 1, 3), it("canned_beans", 8, 1, 3), it("canned_meat", 7, 1, 2),
        it("canned_tuna", 6, 1, 2), it("canned_peaches", 5, 1, 2), it("canned_beef_stew", 5, 1, 2), it("canned_tomato_soup", 5, 1, 2),
        it("canned_herring", 4, 1, 2), it("cup_noodle", 5, 1, 3), it("energy_bar", 7, 2, 4), it("beef_jerky", 5, 1, 3),
        it("chocolate_bar", 4, 1, 2), it("energy_drink", 3, 1, 2)]
T = {
 "basic":   [pool(6, 9, *FOOD), pool(1, 2, it("minecraft:torch", 6, 4, 12), it("gasoline_can", 2), it("electric_wire", 3, 2, 6), it("light_bulb", 3, 1, 3), it("minecraft:paper", 2, 2, 5))],
 "medical": [pool(2, 4, *FOOD[:6]), pool(3, 5, it("first_aid_kit", 10, 1, 2), it("antidote", 9, 1, 3), it("concentrated_antidote", 4), it("detox_injection", 5, 1, 2),
             it("mycelium_suppressant", 6, 1, 2), it("purge_serum", 2))],
 "military":[pool(2, 4, *FOOD[:8]), pool(1, 2, it("tactical_vest", 3), it("first_aid_kit", 6), it("antidote", 5, 1, 2), it("gasoline_can", 3), it("car_battery", 2))],
 "special": [pool(3, 5, *FOOD), pool(2, 3, it("first_aid_kit", 6, 1, 2), it("concentrated_antidote", 4, 1, 2), it("purge_serum", 3), it("tactical_vest", 3)),
             pool(1, 1, it("gas_generator", 3), it("solar_panel", 3), it("floodlight", 3), it("battery_rack", 2), it("electric_purifier", 2), it("shortwave_radio", 2), it("air_conditioner", 1))],
}
# 아이템 id 검사 (없는 이름 쓰면 멈춤)
src = "".join(open(f, encoding="utf-8").read() for f in glob.glob(os.path.join(ROOT, "src/main/java/**/*.java"), recursive=True))
for k, ps in T.items():
    for p in ps:
        for e in p["entries"]:
            ns, n = e["name"].split(":")
            if ns == "encroach" and f'"{n}"' not in src: raise SystemExit("없는 아이템: " + n)
    json.dump({"type": "minecraft:chest", "pools": ps}, open(os.path.join(OUT, f"supply_{k}.json"), "w"), indent=2)
print("ok", list(T))

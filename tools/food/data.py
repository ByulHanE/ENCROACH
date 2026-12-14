"""음식 데이터: 아이템 모델·조합법·태그·언어. python3 tools/food/data.py"""
import json, os, collections
R = "/home/claude/encroach/src/main/resources"
ITEMS = ["canned_tuna", "canned_beans", "canned_meat", "canned_peaches", "mre", "hardtack", "energy_bar", "bottled_water", "energy_drink",
         "cup_noodle", "potato_chips", "chocolate_bar", "soda_can", "sliced_bread", "rice_ball",
         "cooked_cup_noodle", "meat_stew", "bean_soup", "scrap_stew", "tuna_sandwich", "empty_can", "camp_stove", "spoiled_food"]
SEALED = ["canned_tuna", "canned_beans", "canned_meat", "canned_peaches", "mre", "hardtack", "energy_bar", "bottled_water", "energy_drink",
          "cup_noodle", "potato_chips", "chocolate_bar", "soda_can"]
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

for n in []:   # 모델은 tools/food/models3d.py 가 만듦 (3D + 평면 아이콘)
    w(f"{R}/assets/encroach/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}})

# 밀봉 태그 (오염 안 됨)
tag = json.load(open(f"{R}/data/encroach/tags/item/sealed_food.json"))
for n in SEALED:
    if f"encroach:{n}" not in tag["values"]: tag["values"].append(f"encroach:{n}")
w(f"{R}/data/encroach/tags/item/sealed_food.json", tag)
w(f"{R}/data/c/tags/item/foods/canned.json", {"replace": False, "values": [f"encroach:{n}" for n in ["canned_tuna", "canned_beans", "canned_meat", "canned_peaches"]]})

def shapeless(name, ings, result, n=1, cat="misc"):
    w(f"{R}/data/encroach/recipe/{name}.json", {"type": "minecraft:crafting_shapeless", "category": cat,
        "ingredients": [{"item": i} if ":" in i else {"tag": i[1:]} for i in ings], "result": {"id": result, "count": n}})
E = lambda n: "encroach:" + n
# 휴대용 버너
w(f"{R}/data/encroach/recipe/camp_stove.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
    "pattern": ["ICI", "IFI"], "key": {"I": {"item": "minecraft:iron_ingot"}, "C": {"item": "minecraft:copper_ingot"}, "F": {"item": "minecraft:flint_and_steel"}},
    "result": {"id": E("camp_stove"), "count": 1}})
# 요리는 설치한 가스버너에서만 (tools/food/stove_recipes.py) — 조리도구
w(f"{R}/data/encroach/recipe/cooking_pot.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
    "pattern": ["I I", "III"], "key": {"I": {"item": "minecraft:iron_ingot"}}, "result": {"id": E("cooking_pot"), "count": 1}})
w(f"{R}/data/encroach/recipe/frying_pan.json", {"neoforge:conditions": [{"type": "neoforge:not", "value": {"type": "neoforge:mod_loaded", "modid": "lrtactical"}}], "type": "minecraft:crafting_shaped", "category": "equipment",
    "pattern": ["II ", "IIS"], "key": {"I": {"item": "minecraft:iron_ingot"}, "S": {"item": "minecraft:stick"}}, "result": {"id": E("frying_pan"), "count": 1}})  # LR 있으면 frying_pan_melee.json (근접무기 팬, 요구 #305)
shapeless("tuna_sandwich", [E("sliced_bread"), E("sliced_bread"), E("canned_tuna")], E("tuna_sandwich"), 2, cat="misc")
shapeless("sliced_bread", ["minecraft:bread", "minecraft:bread"], E("sliced_bread"), 3, cat="misc")
# 빈 깡통 → 쇠 조각
for kind, t in (("smelting", 200), ("blasting", 100)):
    w(f"{R}/data/encroach/recipe/empty_can_{kind}.json", {"type": f"minecraft:{kind}", "category": "misc", "ingredient": {"item": E("empty_can")},
        "result": {"id": "minecraft:iron_nugget", "count": 1}, "experience": 0.1, "cookingtime": t})
print("ok")

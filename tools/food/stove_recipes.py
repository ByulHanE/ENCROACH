"""가스버너 레시피 JSON (data/encroach/recipe/stove/*.json). python3 tools/food/stove_recipes.py"""
import json, os, glob
R = "/home/claude/encroach/src/main/resources/data/encroach"
D = f"{R}/recipe/stove"
os.makedirs(D, exist_ok=True)
for f in glob.glob(D + "/*.json"):
    if not f.endswith("/dog_food.json"): os.remove(f)                          # 반려견 사료는 따로 (companion_dog)
for n in ("cooked_cup_noodle", "meat_stew", "bean_soup", "scrap_stew"):          # 조합대 요리 제거 (가스버너로만)
    p = f"{R}/recipe/{n}.json"
    if os.path.exists(p): os.remove(p)
E = lambda n: "encroach:" + n
def ing(x):
    if isinstance(x, list): return [{"item": i} for i in x]                     # 둘 중 아무거나
    return {"tag": x[1:]} if x.startswith("#") else {"item": x}
def rec(name, tool, ings, result, time, bowl=False, count=1, ordered=False):
    j = {"type": "encroach:stove", "tool": tool, "ingredients": [ing(i) for i in ings],
         "result": {"id": result, "count": count}, "time": time, "bowl": bowl}
    if ordered: j["ordered"] = True
    json.dump(j, open(f"{D}/{name}.json", "w"), indent=2)
def seq(name, tool, ings, result, time, bowl=False, count=1):
    """실제 조리 순서대로 넣어야 하는 레시피 (재료 칸 왼쪽 위부터)"""
    rec(name, tool, ings, result, time, bowl, count, ordered=True)
W = E("bottled_water")
WORLD_INGR = ["mala_sauce", "chunjang", "glass_noodles", "dry_pasta", "potato_starch", "soy_sauce", "vinegar", "dough", "batter", "fresh_noodles",
              "raw_patty", "coated_chicken", "coated_pork", "mala_broth", "fried_chunjang", "jjajang_sauce", "tomato_sauce"]
# ── 냄비
rec("cooked_rice", "pot", [E("rice_bag"), W], E("cooked_rice"), 240, True)
rec("cooked_ramen", "pot", [E("instant_ramen"), W], E("cooked_ramen"), 160, True)
rec("egg_ramen", "pot", [E("instant_ramen"), W, "minecraft:egg"], E("egg_ramen"), 180, True)
rec("cooked_cup_noodle", "pot", [E("cup_noodle"), W], E("cooked_cup_noodle"), 100)
rec("meat_stew", "pot", [E("canned_meat"), "minecraft:potato", "minecraft:carrot", W], E("meat_stew"), 300, True)
rec("bean_soup", "pot", [E("canned_beans"), "minecraft:carrot", W], E("bean_soup"), 240, True)
rec("scrap_stew", "pot", [[E("cup_noodle"), E("instant_ramen")], E("canned_meat"), E("canned_beans"), W], E("scrap_stew"), 300, True)
rec("fish_soup", "pot", [["minecraft:cod", "minecraft:salmon"], E("onion"), W], E("fish_soup"), 260, True)
rec("boiled_potato", "pot", ["minecraft:potato", W], "minecraft:baked_potato", 200)
# ── 프라이팬
rec("fried_egg", "pan", ["minecraft:egg", E("cooking_oil")], E("fried_egg"), 100)
rec("fried_rice", "pan", [E("cooked_rice"), "minecraft:egg", E("onion"), E("cooking_oil")], E("fried_rice"), 220, True)   # 밥 그릇은 재료 칸에 남음 (12/7)
rec("fried_sausage", "pan", [E("sausage"), E("onion"), E("cooking_oil")], E("fried_sausage"), 140)
rec("pancake", "pan", [E("flour_bag"), W, E("onion"), E("cooking_oil")], E("pancake"), 200)
rec("grilled_spam", "pan", [E("canned_meat"), E("cooking_oil")], E("grilled_spam"), 120)
for raw, cooked in [("beef", "cooked_beef"), ("porkchop", "cooked_porkchop"), ("chicken", "cooked_chicken"), ("mutton", "cooked_mutton"),
                    ("rabbit", "cooked_rabbit"), ("cod", "cooked_cod"), ("salmon", "cooked_salmon")]:
    rec("pan_" + cooked, "pan", ["minecraft:" + raw], "minecraft:" + cooked, 160)
rec("pan_baked_potato", "pan", ["minecraft:potato", E("cooking_oil")], "minecraft:baked_potato", 160)
# ── 세계 요리 (조리 순서 레시피) — 순서는 실제 조리법 기준 (tools/food/WORLD_DISHES.md)
OIL, M = E("cooking_oil"), "minecraft:"
AROMA = [E("green_onion"), E("garlic")]                                        # 파기름·마늘기름
MEAT = [M + "beef", M + "porkchop", M + "mutton", E("sausage")]
# 마라탕: ① 기름에 파(마늘) → 마라 소스 볶기 → 물 = 마라 육수  ② 육수 → 두부(단단한 것) → 당면 → 고기 → 청경채(마지막)
seq("mala_broth", "pot", [OIL, AROMA, E("mala_sauce"), W], E("mala_broth"), 160)
seq("mala_tang", "pot", [E("mala_broth"), E("tofu"), E("glass_noodles"), MEAT + [E("canned_meat")], E("bok_choy")], E("mala_tang"), 280, True)
# 마라샹궈: 기름 → 파(마늘) 기름 → 고기 먼저 → 불린 당면 → 마라 소스 → 청경채(아삭하게 마지막)
seq("mala_xiang_guo", "pan", [OIL, AROMA, MEAT, E("glass_noodles"), E("mala_sauce"), E("bok_choy")], E("mala_xiang_guo"), 260)
# 꿔바로우: (조합대) 돼지고기 + 감자 전분 + 물 = 전분 옷 → 넉넉한 기름(2)에 두 번 튀김 → 설탕 → 식초 → 간장 소스에 버무림
seq("guo_bao_rou", "pan", [OIL, OIL, E("coated_pork"), M + "sugar", E("vinegar"), E("soy_sauce")], E("guo_bao_rou"), 300)
# 짜장면: ① 기름에 춘장 튀기듯 볶기  ② 기름 → 돼지고기 → 양파 → 볶은 춘장 → 물 → 전분(물전분) = 짜장 소스  ③ 물 끓이고 → 면 삶고 → 소스 올림
seq("fried_chunjang", "pan", [OIL, E("chunjang")], E("fried_chunjang"), 140)
seq("jjajang_sauce", "pan", [OIL, M + "porkchop", E("onion"), E("fried_chunjang"), W, E("potato_starch")], E("jjajang_sauce"), 260)
seq("jjajangmyeon", "pot", [W, E("fresh_noodles"), E("jjajang_sauce")], E("jjajangmyeon"), 220, True)
# 햄버거: (조합대) 다진 고기 + 양파 + 달걀 = 패티 → 기름 두른 팬에 굽기 / 반죽 + 달걀물 = 번 → 아래 번부터 쌓기: 번 → 양상추 → 패티 → 치즈(녹임) → 토마토 → 위 번
seq("grilled_patty", "pan", [OIL, E("raw_patty")], E("grilled_patty"), 160)
seq("burger_bun", "pan", [E("dough"), M + "egg"], E("burger_bun"), 200, count=2)
seq("hamburger", "pan", [E("burger_bun"), E("lettuce"), E("grilled_patty"), E("cheese"), E("tomato"), E("burger_bun")], E("hamburger"), 80)
# 피자 (팬 피자, 뚜껑 덮어 굽기): 기름 → 반죽 펴기 → 토마토 소스 → 치즈 → 토핑
seq("pizza", "pan", [OIL, E("dough"), E("tomato_sauce"), E("cheese"), [E("sausage"), M + "brown_mushroom", M + "red_mushroom", E("onion"), E("canned_meat")]], E("pizza"), 300)
# 치킨: (조합대) 닭 + 튀김 반죽 = 튀김옷 입힌 닭 → 넉넉한 기름(2)에 두 번 튀김
seq("fried_chicken", "pan", [OIL, OIL, E("coated_chicken")], E("fried_chicken"), 300)
# 김치찌개: 기름 → 돼지고기(스팸·참치) 볶기 → 김치 볶기 → 물 → 두부 → 대파(마지막)
seq("kimchi_jjigae", "pot", [OIL, [M + "porkchop", E("canned_meat"), E("canned_tuna")], E("kimchi"), W, E("tofu"), E("green_onion")], E("kimchi_jjigae"), 320, True)
# 타코야키: 틀에 기름 → 반죽 절반 → 문어 → 파 → 반죽 더 붓고 굴림 → 소스
seq("takoyaki", "pan", [OIL, E("batter"), E("raw_octopus"), E("green_onion"), E("batter"), E("soy_sauce")], E("takoyaki"), 240)
# 파스타: ① 기름 → 마늘 → 양파 → 토마토 = 토마토 소스  ② 냄비: 물 → 면 = 삶은 면  ③ 팬: 기름 → 마늘 → 소스 → 면 버무림
seq("tomato_sauce", "pan", [OIL, E("garlic"), E("onion"), E("tomato")], E("tomato_sauce"), 180)
seq("boiled_pasta", "pot", [W, [E("dry_pasta"), E("fresh_noodles")]], E("boiled_pasta"), 200)
seq("tomato_pasta", "pan", [OIL, E("garlic"), E("tomato_sauce"), E("boiled_pasta")], E("tomato_pasta"), 160)
# 치즈 (간이 리코타): 우유 → 식초 (양동이는 칸에 남음)
seq("cheese", "pot", [M + "milk_bucket", E("vinegar")], E("cheese"), 200, count=2)

# 태그
json.dump({"values": [E("rice_bag"), E("flour_bag"), E("cooking_oil"), "minecraft:egg", "minecraft:sugar", "minecraft:wheat", "minecraft:brown_mushroom",
                      "minecraft:red_mushroom", "minecraft:milk_bucket"] + [E(x) for x in WORLD_INGR]}, open(f"{R}/tags/item/cooking_ingredients.json", "w"), indent=2)
t = json.load(open(f"{R}/tags/item/sealed_food.json"))
if E("instant_ramen") not in t["values"]: t["values"].append(E("instant_ramen"))
json.dump(t, open(f"{R}/tags/item/sealed_food.json", "w"), indent=2)
import runpy                                                                    # 12/7 추가 음식 (tools/food/more_foods.py) 다시 씀
runpy.run_path("/home/claude/encroach/tools/food/more_foods.py")
print(len(glob.glob(D + "/*.json")), "stove recipes")

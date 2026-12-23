"""12/7 추가 음식 27종 데이터: 아이템 모델 · 조합대/가스버너 레시피 · 태그 · 언어(이름·만드는 법). python3 tools/food/more_foods.py
 그림은 tools/food/sprites_more.py, 상자 전리품은 tools/food/loot.py, 상인은 econ/Trades.java, 값은 food/FoodDefs.java
 (stove_recipes.py 는 stove 폴더를 비우고 다시 쓰므로 여기서는 새 파일만 씀)"""
import json, os, collections
R = "/home/claude/encroach/src/main/resources"
E = lambda n: "encroach:" + n
M = "minecraft:"
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
def ing(x):
    if isinstance(x, list): return [{"item": i} for i in x]
    return {"tag": x[1:]} if x.startswith("#") else {"item": x}

SEALED = ["canned_tomato_soup", "canned_beef_stew", "canned_herring", "canned_duck_pate", "beef_jerky"]
DRINKS = ["canned_green_tea", "hot_rod", "cola", "milk_carton", "vodka", "whiskey", "canned_beer"]
DISHES = ["ham_sandwich", "egg_sandwich", "cheese_sandwich", "blt_sandwich", "gimbap",
          "toast", "garlic_bread", "baguette", "croissant", "soboro_bread",
          "grilled_fish", "fish_cutlet", "braised_fish", "fish_and_chips", "salmon_sushi"]
ALL = SEALED + DRINKS + DISHES

# ── 아이템 모델 (평면 16×16 — 인벤토리·손·땅 모두)
for n in ALL:
    w(f"{R}/assets/encroach/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}})

# ── 조합대 (불 없이 만드는 것)
def shapeless(name, ings, result, n=1):
    w(f"{R}/data/encroach/recipe/{name}.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [ing(i) for i in ings], "result": {"id": result, "count": n}})
BREAD = E("sliced_bread")
shapeless("ham_sandwich", [BREAD, BREAD, [E("canned_meat"), M + "cooked_porkchop", E("grilled_spam")], E("lettuce")], E("ham_sandwich"), 2)
shapeless("egg_sandwich", [BREAD, BREAD, E("fried_egg")], E("egg_sandwich"), 2)
shapeless("blt_sandwich", [BREAD, BREAD, M + "cooked_porkchop", E("lettuce"), E("tomato")], E("blt_sandwich"), 2)
# 김밥: 김(말린 다시마) 2 + 밥(그릇은 남음) + 달걀부침 + 햄·참치·스팸 + 당근·대파 → 2줄
shapeless("gimbap", [M + "dried_kelp", M + "dried_kelp", E("cooked_rice"), E("fried_egg"), [E("sausage"), E("canned_tuna"), E("canned_meat")],
                     [M + "carrot", E("green_onion"), E("lettuce")]], E("gimbap"), 2)
# 연어 초밥: 밥(그릇은 남음) + 식초 + 생연어 → 2
shapeless("salmon_sushi", [E("cooked_rice"), E("vinegar"), M + "salmon"], E("salmon_sushi"), 2)

# ── 가스버너 (재료 칸 수 = 레시피 재료 수, ordered 는 왼쪽 위 칸부터 순서대로)
D = f"{R}/data/encroach/recipe/stove"
def rec(name, tool, ings, result, time, bowl=False, count=1, ordered=False):
    j = {"type": "encroach:stove", "tool": tool, "ingredients": [ing(i) for i in ings], "result": {"id": result, "count": count}, "time": time, "bowl": bowl}
    if ordered: j["ordered"] = True
    w(f"{D}/{name}.json", j)
OIL, W = E("cooking_oil"), E("bottled_water")
FISH = [M + "cod", M + "salmon"]
rec("cheese_sandwich", "pan", [BREAD, E("cheese"), BREAD, OIL], E("cheese_sandwich"), 140)                 # 구운 치즈 샌드위치
rec("toast", "pan", [BREAD, OIL], E("toast"), 100, count=1)
rec("garlic_bread", "pan", [BREAD, E("garlic"), OIL], E("garlic_bread"), 140, count=2)
rec("baguette", "pan", [E("dough"), E("dough"), W], E("baguette"), 320)                                   # 뚜껑 덮고 물 조금 = 김으로 굽기
rec("croissant", "pan", [E("dough"), OIL, OIL], E("croissant"), 280, count=2)                             # 기름(버터) 겹겹이
rec("soboro_bread", "pan", [E("dough"), M + "sugar", M + "egg", E("flour_bag")], E("soboro_bread"), 280, count=2)
rec("grilled_fish", "pan", [FISH, OIL], E("grilled_fish"), 180)
rec("fish_cutlet", "pan", [FISH, E("batter"), OIL, OIL], E("fish_cutlet"), 240)
rec("fish_and_chips", "pan", [M + "cod", E("batter"), M + "potato", OIL, OIL], E("fish_and_chips"), 280)
# 생선조림: 물 → 간장 → 마늘 → 생선 → 대파 (졸이기)
rec("braised_fish", "pot", [W, E("soy_sauce"), E("garlic"), FISH, E("green_onion")], E("braised_fish"), 300, bowl=True, ordered=True)
# 밥은 그릇째 들어가므로 볶음밥도 그릇 필요 (밥 그릇은 버너 재료 칸에 남음)
fr = f"{D}/fried_rice.json"
j = json.load(open(fr)); j["bowl"] = True; w(fr, j)

# ── 태그
p = f"{R}/data/encroach/tags/item/sealed_food.json"
t = json.load(open(p))
for n in SEALED + [d for d in DRINKS if d != "milk_carton"]:
    if E(n) not in t["values"]: t["values"].append(E(n))
w(p, t)
p = f"{R}/data/c/tags/item/foods/canned.json"
t = json.load(open(p))
for n in ["canned_tomato_soup", "canned_beef_stew", "canned_herring", "canned_duck_pate"]:
    if E(n) not in t["values"]: t["values"].append(E(n))
w(p, t)

# ── 언어
KO = {"canned_tomato_soup": "토마토 수프 통조림", "canned_beef_stew": "쇠고기 스튜 통조림", "canned_herring": "청어 통조림",
      "canned_duck_pate": "오리 파테 통조림", "beef_jerky": "육포",
      "canned_green_tea": "시원한 캔 녹차", "hot_rod": "핫 로드", "cola": "콜라", "milk_carton": "우유", "vodka": "보드카", "whiskey": "위스키",
      "canned_beer": "캔 맥주",
      "ham_sandwich": "햄 샌드위치", "egg_sandwich": "에그 샌드위치", "cheese_sandwich": "구운 치즈 샌드위치", "blt_sandwich": "BLT 샌드위치",
      "gimbap": "김밥", "toast": "버터 토스트", "garlic_bread": "마늘빵", "baguette": "바게트", "croissant": "크루아상", "soboro_bread": "소보로빵",
      "grilled_fish": "생선구이", "fish_cutlet": "생선가스", "braised_fish": "생선조림", "fish_and_chips": "피시 앤 칩스", "salmon_sushi": "연어 초밥",
      "cooked_rice": "흰 밥"}
EN = {"canned_tomato_soup": "Canned Tomato Soup", "canned_beef_stew": "Canned Beef Stew", "canned_herring": "Canned Herring",
      "canned_duck_pate": "Canned Duck Pâté", "beef_jerky": "Beef Jerky",
      "canned_green_tea": "Chilled Canned Green Tea", "hot_rod": "Hot Rod Energy", "cola": "Cola", "milk_carton": "Milk Carton", "vodka": "Vodka",
      "whiskey": "Whiskey", "canned_beer": "Canned Beer",
      "ham_sandwich": "Ham Sandwich", "egg_sandwich": "Egg Sandwich", "cheese_sandwich": "Grilled Cheese Sandwich", "blt_sandwich": "BLT Sandwich",
      "gimbap": "Gimbap", "toast": "Butter Toast", "garlic_bread": "Garlic Bread", "baguette": "Baguette", "croissant": "Croissant", "soboro_bread": "Soboro Bread",
      "grilled_fish": "Grilled Fish", "fish_cutlet": "Fish Cutlet", "braised_fish": "Braised Fish", "fish_and_chips": "Fish and Chips", "salmon_sushi": "Salmon Sushi",
      "cooked_rice": "White Rice"}
KO_TIP = {"ham_sandwich": "조합대: 식빵 2 + 스팸(통조림 고기)·구운 돼지고기·구운 스팸 + 양상추 → 2개",
          "egg_sandwich": "조합대: 식빵 2 + 달걀 프라이 → 2개", "blt_sandwich": "조합대: 식빵 2 + 구운 돼지고기 + 양상추 + 토마토 → 2개",
          "cheese_sandwich": "팬: 식빵 2 + 치즈 + 식용유", "gimbap": "조합대: 말린 다시마(김) 2 + 흰 밥 + 달걀 프라이 + 소시지·참치·스팸 + 당근·대파·양상추 → 2줄 (그릇은 남음)",
          "toast": "팬: 식빵 + 식용유", "garlic_bread": "팬: 식빵 + 마늘 + 식용유 → 2개", "baguette": "팬(뚜껑): 밀가루 반죽 2 + 생수",
          "croissant": "팬: 밀가루 반죽 + 식용유 2 → 2개", "soboro_bread": "팬: 밀가루 반죽 + 설탕 + 달걀 + 밀가루 → 2개",
          "grilled_fish": "팬: 생대구·생연어 + 식용유", "fish_cutlet": "팬: 생대구·생연어 + 튀김 반죽 + 식용유 2",
          "fish_and_chips": "팬: 생대구 + 튀김 반죽 + 감자 + 식용유 2", "braised_fish": "냄비(순서): 생수 → 간장 → 마늘 → 생대구·생연어 → 대파 (그릇 필요)",
          "salmon_sushi": "조합대: 흰 밥 + 식초 + 생연어 → 2개 (그릇은 남음)",
          "milk_carton": "마시면 독·멀미(숙취)가 풀림", "vodka": "몸이 버티는 힘이 붙지만 취함 — 우유로 풀 수 있음",
          "whiskey": "힘이 나고 조금 회복되지만 취함 — 우유로 풀 수 있음", "canned_beer": "조금 취함 — 우유로 풀 수 있음",
          "hot_rod": "지구력이 크게 차고 한동안 빨라짐", "canned_green_tea": "수분이 많이 참", "beef_jerky": "짜서 목이 마름"}
EN_TIP = {"ham_sandwich": "Crafting: 2 bread + spam/cooked pork/grilled spam + lettuce → 2", "egg_sandwich": "Crafting: 2 bread + fried egg → 2",
          "blt_sandwich": "Crafting: 2 bread + cooked pork + lettuce + tomato → 2", "cheese_sandwich": "Pan: 2 bread + cheese + oil",
          "gimbap": "Crafting: 2 dried kelp + white rice + fried egg + sausage/tuna/spam + carrot/green onion/lettuce → 2 (bowl returned)",
          "toast": "Pan: bread + oil", "garlic_bread": "Pan: bread + garlic + oil → 2", "baguette": "Pan (lid): 2 dough + water",
          "croissant": "Pan: dough + 2 oil → 2", "soboro_bread": "Pan: dough + sugar + egg + flour → 2",
          "grilled_fish": "Pan: raw cod/salmon + oil", "fish_cutlet": "Pan: raw cod/salmon + batter + 2 oil",
          "fish_and_chips": "Pan: raw cod + batter + potato + 2 oil", "braised_fish": "Pot (in order): water → soy sauce → garlic → cod/salmon → green onion (bowl)",
          "salmon_sushi": "Crafting: white rice + vinegar + raw salmon → 2 (bowl returned)",
          "milk_carton": "Cures poison and nausea (hangover)", "vodka": "Resistance, but you get drunk — milk sobers you up",
          "whiskey": "Strength and a little regen, but you get drunk — milk sobers you up", "canned_beer": "A little tipsy — milk sobers you up",
          "hot_rod": "Big stamina boost and speed for a while", "canned_green_tea": "Very hydrating", "beef_jerky": "Salty — makes you thirsty"}
for f, names, tips in (("ko_kr.json", KO, KO_TIP), ("en_us.json", EN, EN_TIP)):
    p = f"{R}/assets/encroach/lang/{f}"
    j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
    for k, v in names.items(): j[f"item.encroach.{k}"] = v
    for k, v in tips.items(): j[f"item.encroach.{k}.how"] = v
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok", len(ALL))

"""세계 요리 10종 데이터: 조합대 손질 레시피 · 오징어 드롭(문어 다리) · 언어. python3 tools/food/world_dishes.py
가스버너 레시피는 tools/food/stove_recipes.py, 상자 전리품은 tools/food/loot.py, 모델은 tools/food/hq_world.py"""
import json, os, collections
R = "/home/claude/encroach/src/main/resources"
E = lambda n: "encroach:" + n
M = "minecraft:"
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
def ing(x):
    if isinstance(x, list): return [{"item": i} for i in x]
    return {"item": x}
def shapeless(name, ings, result, n=1):
    w(f"{R}/data/encroach/recipe/{name}.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [ing(i) for i in ings], "result": {"id": result, "count": n}})

W = E("bottled_water")
# ── 조합대 손질 (불 없이 섞고·썰고·묻히는 단계)
shapeless("dough", [E("flour_bag"), W, E("cooking_oil")], E("dough"), 2)                         # 밀가루 + 물 + 기름 = 반죽
shapeless("batter", [E("flour_bag"), M + "egg", W], E("batter"), 2)                              # 밀가루 + 달걀 + 물 = 튀김·타코야키 반죽
shapeless("fresh_noodles", [E("dough"), E("flour_bag")], E("fresh_noodles"), 2)                 # 반죽 + 덧가루 → 썰어 생면
shapeless("raw_patty", [[M + "beef", M + "porkchop"], E("onion"), M + "egg"], E("raw_patty"), 2) # 다진 고기 + 양파 + 달걀
shapeless("coated_chicken", [M + "chicken", E("batter")], E("coated_chicken"))                  # 닭 + 튀김 반죽
shapeless("coated_pork", [M + "porkchop", E("potato_starch"), W], E("coated_pork"))              # 돼지고기 + 전분 + 물 (전분 옷)
shapeless("potato_starch", [M + "potato", M + "potato", M + "potato"], E("potato_starch"))      # 감자를 갈아 가라앉힌 녹말

# ── 오징어 → 문어 다리 (바닐라 오징어 전리품 + 다리)
w(f"{R}/data/minecraft/loot_table/entities/squid.json", {
    "type": "minecraft:entity",
    "pools": [
        {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "minecraft:ink_sac", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}, "add": False},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]},
        {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": E("raw_octopus"), "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}, "add": False},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}],
    "random_sequence": "minecraft:entities/squid"})

# ── 언어
KO = {
    "tofu": "두부", "bok_choy": "청경채", "green_onion": "대파", "garlic": "마늘", "tomato": "토마토", "lettuce": "양상추", "kimchi": "김치",
    "cheese": "치즈", "raw_octopus": "문어 다리", "burger_bun": "햄버거 빵",
    "mala_sauce": "마라 소스", "chunjang": "춘장", "glass_noodles": "중국 당면", "dry_pasta": "스파게티 면", "potato_starch": "감자 전분",
    "soy_sauce": "간장", "vinegar": "식초",
    "dough": "밀가루 반죽", "batter": "튀김 반죽", "fresh_noodles": "생면", "raw_patty": "햄버거 패티 (생)", "coated_chicken": "튀김옷 입힌 닭",
    "coated_pork": "전분 옷 입힌 돼지고기", "mala_broth": "마라 육수", "fried_chunjang": "볶은 춘장", "jjajang_sauce": "짜장 소스",
    "tomato_sauce": "토마토 소스", "grilled_patty": "구운 패티", "boiled_pasta": "삶은 면",
    "mala_tang": "마라탕", "mala_xiang_guo": "마라샹궈", "guo_bao_rou": "꿔바로우", "jjajangmyeon": "짜장면", "hamburger": "햄버거",
    "pizza": "피자", "fried_chicken": "후라이드 치킨", "kimchi_jjigae": "김치찌개", "takoyaki": "타코야키", "tomato_pasta": "토마토 파스타"}
EN = {
    "tofu": "Tofu", "bok_choy": "Bok Choy", "green_onion": "Green Onion", "garlic": "Garlic", "tomato": "Tomato", "lettuce": "Lettuce", "kimchi": "Kimchi",
    "cheese": "Cheese", "raw_octopus": "Octopus Leg", "burger_bun": "Burger Bun",
    "mala_sauce": "Mala Sauce", "chunjang": "Black Bean Paste", "glass_noodles": "Glass Noodles", "dry_pasta": "Dry Spaghetti", "potato_starch": "Potato Starch",
    "soy_sauce": "Soy Sauce", "vinegar": "Vinegar",
    "dough": "Dough", "batter": "Batter", "fresh_noodles": "Fresh Noodles", "raw_patty": "Raw Patty", "coated_chicken": "Battered Chicken",
    "coated_pork": "Starch-Coated Pork", "mala_broth": "Mala Broth", "fried_chunjang": "Fried Black Bean Paste", "jjajang_sauce": "Jjajang Sauce",
    "tomato_sauce": "Tomato Sauce", "grilled_patty": "Grilled Patty", "boiled_pasta": "Boiled Noodles",
    "mala_tang": "Malatang", "mala_xiang_guo": "Mala Xiang Guo", "guo_bao_rou": "Guo Bao Rou", "jjajangmyeon": "Jjajangmyeon", "hamburger": "Hamburger",
    "pizza": "Pizza", "fried_chicken": "Fried Chicken", "kimchi_jjigae": "Kimchi Jjigae", "takoyaki": "Takoyaki", "tomato_pasta": "Tomato Pasta"}
# 아이템 설명 (어디서 · 무엇에 · 순서)
KO_TIP = {
    "dough": "조합대: 밀가루 + 생수 + 식용유", "batter": "조합대: 밀가루 + 달걀 + 생수", "fresh_noodles": "조합대: 밀가루 반죽 + 밀가루",
    "raw_patty": "조합대: 소고기 또는 돼지고기 + 양파 + 달걀", "coated_chicken": "조합대: 생닭 + 튀김 반죽",
    "coated_pork": "조합대: 생돼지고기 + 감자 전분 + 생수", "potato_starch": "조합대: 감자 3개로도 만들 수 있음",
    "raw_octopus": "오징어를 잡으면 얻음", "cheese": "냄비: 우유 → 식초 순서로 끓여도 만들 수 있음",
    "mala_broth": "냄비: 식용유 → 대파·마늘 → 마라 소스 → 생수", "fried_chunjang": "팬: 식용유 → 춘장",
    "jjajang_sauce": "팬: 식용유 → 돼지고기 → 양파 → 볶은 춘장 → 생수 → 감자 전분", "tomato_sauce": "팬: 식용유 → 마늘 → 양파 → 토마토",
    "grilled_patty": "팬: 식용유 → 패티", "burger_bun": "팬: 밀가루 반죽 → 달걀", "boiled_pasta": "냄비: 생수 → 스파게티 면·생면"}
EN_TIP = {
    "dough": "Crafting: flour + water + cooking oil", "batter": "Crafting: flour + egg + water", "fresh_noodles": "Crafting: dough + flour",
    "raw_patty": "Crafting: beef or pork + onion + egg", "coated_chicken": "Crafting: raw chicken + batter",
    "coated_pork": "Crafting: raw pork + potato starch + water", "potato_starch": "Can also be crafted from 3 potatoes",
    "raw_octopus": "Dropped by squid", "cheese": "Pot: milk → vinegar also makes it",
    "mala_broth": "Pot: oil → green onion/garlic → mala sauce → water", "fried_chunjang": "Pan: oil → black bean paste",
    "jjajang_sauce": "Pan: oil → pork → onion → fried paste → water → starch", "tomato_sauce": "Pan: oil → garlic → onion → tomato",
    "grilled_patty": "Pan: oil → patty", "burger_bun": "Pan: dough → egg", "boiled_pasta": "Pot: water → spaghetti or fresh noodles"}
KO.update({"pizza_slice": "피자 한 조각", "fried_chicken_piece": "치킨 한 조각", "guo_bao_rou_piece": "꿔바로우 한 점"})
EN.update({"pizza_slice": "Pizza Slice", "fried_chicken_piece": "Fried Chicken Piece", "guo_bao_rou_piece": "Guo Bao Rou Piece"})
for d in ("pizza", "fried_chicken", "guo_bao_rou"):
    KO_TIP[d] = "웅크리고 바닥에 오른쪽 클릭 = 상에 올려놓기 (4조각, 빈손으로 덜어 먹기)"
    EN_TIP[d] = "Sneak + right-click a floor to set it on the table (4 servings, take with an empty hand)"
GUI_KO = {"gui.encroach.stove.ordered": "순서 레시피 — 재료 칸 왼쪽 위부터 이 순서대로 넣으세요",
          "gui.encroach.stove.need.wrong_order": "재료는 맞는데 넣은 순서가 달라요 (레시피 번호 순서대로)",
          "message.encroach.stove.wrong_order": "재료 순서가 레시피와 달라요 — 왼쪽 위 칸부터 조리 순서대로 넣으세요",
          "tooltip.encroach.how": "만드는 법: %s",
          "block.encroach.placed_pizza": "피자 (상에 놓음)", "block.encroach.placed_fried_chicken": "후라이드 치킨 (상에 놓음)",
          "block.encroach.placed_guo_bao_rou": "꿔바로우 (상에 놓음)",
          "message.encroach.feast.take": "%s 을(를) 덜었어요 — 남은 조각 %s",
          "message.encroach.feast.tainted": "오염된 요리는 상에 올릴 수 없어요"}
GUI_EN = {"gui.encroach.stove.ordered": "Ordered recipe — fill the ingredient slots from the top-left in this order",
          "gui.encroach.stove.need.wrong_order": "Right ingredients, wrong order (follow the recipe numbers)",
          "message.encroach.stove.wrong_order": "Wrong ingredient order — fill slots from the top-left in cooking order",
          "tooltip.encroach.how": "How: %s",
          "block.encroach.placed_pizza": "Pizza (served)", "block.encroach.placed_fried_chicken": "Fried Chicken (served)",
          "block.encroach.placed_guo_bao_rou": "Guo Bao Rou (served)",
          "message.encroach.feast.take": "Took %s — %s left",
          "message.encroach.feast.tainted": "Contaminated food can't be served"}
for f, names, tips, gui in (("ko_kr.json", KO, KO_TIP, GUI_KO), ("en_us.json", EN, EN_TIP, GUI_EN)):
    p = f"{R}/assets/encroach/lang/{f}"
    j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
    for k, v in names.items(): j[f"item.encroach.{k}"] = v
    for k, v in tips.items(): j[f"item.encroach.{k}.how"] = v
    j.update(gui)
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok", len(KO))

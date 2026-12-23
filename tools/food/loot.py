"""도시·세력 상자에 음식 추가 + 신선식품은 이미 묵은 상태로 (encroach:age_food). 여러 번 돌려도 같은 결과"""
import json, glob
R = "/home/claude/encroach/src/main/resources/data/encroach/loot_table/chests"
PERISH = {"minecraft:beef", "minecraft:porkchop", "minecraft:chicken", "minecraft:mutton", "minecraft:rabbit", "minecraft:cod", "minecraft:salmon",
          "minecraft:cooked_beef", "minecraft:cooked_porkchop", "minecraft:cooked_chicken", "minecraft:cooked_mutton", "minecraft:cooked_rabbit",
          "minecraft:cooked_cod", "minecraft:cooked_salmon", "minecraft:bread", "minecraft:baked_potato", "minecraft:pumpkin_pie", "minecraft:cookie",
          "minecraft:mushroom_stew", "minecraft:rabbit_stew", "minecraft:beetroot_soup", "minecraft:apple", "minecraft:carrot", "minecraft:potato",
          "minecraft:beetroot", "minecraft:melon_slice", "minecraft:sweet_berries", "minecraft:glow_berries",
          "encroach:sliced_bread", "encroach:rice_ball", "encroach:cooked_cup_noodle", "encroach:meat_stew", "encroach:bean_soup",
          "encroach:scrap_stew", "encroach:tuna_sandwich", "encroach:onion", "encroach:sausage",
          "encroach:tofu", "encroach:bok_choy", "encroach:green_onion", "encroach:garlic", "encroach:tomato", "encroach:lettuce", "encroach:kimchi",
          "encroach:cheese", "encroach:burger_bun",
          "encroach:milk_carton", "encroach:ham_sandwich", "encroach:egg_sandwich", "encroach:baguette", "encroach:croissant"}
AGE = {"city_fridge": (0.3, 1.3), "city_house": (0.4, 1.3), "city_apartment": (0.4, 1.3), "city_office": (0.4, 1.3),
       "city_warehouse": (0.5, 1.4), "city_government": (0.4, 1.2), "city_medicine": (0.4, 1.2),
       "state_shelter": (0.1, 0.7), "acr_supply": (0.05, 0.6), "arche_lab": (0.3, 1.2)}
def e(n, w, lo=1, hi=1):
    d = {"type": "minecraft:item", "name": "encroach:" + n, "weight": w}
    if hi > 1: d["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return d
POOLS = {
    "city_fridge": ((1, 3), [e("sliced_bread", 6), e("rice_ball", 6, 1, 2), e("soda_can", 5, 1, 3), e("bottled_water", 6, 1, 3), e("canned_peaches", 2), e("chocolate_bar", 3),
                             e("onion", 5, 1, 3), e("sausage", 4, 1, 2),
                             e("tofu", 4), e("bok_choy", 3, 1, 2), e("green_onion", 4, 1, 3), e("garlic", 4, 1, 3), e("tomato", 4, 1, 3),
                             e("lettuce", 3), e("kimchi", 4, 1, 2), e("cheese", 3, 1, 2), e("burger_bun", 2, 1, 2),
                             e("milk_carton", 5, 1, 2), e("cola", 4, 1, 2), e("canned_green_tea", 4, 1, 2), e("canned_beer", 4, 1, 3),
                             e("ham_sandwich", 2), e("egg_sandwich", 2)]),
    "city_house": ((1, 3), [e("canned_tuna", 5, 1, 2), e("canned_beans", 5, 1, 2), e("canned_meat", 4), e("canned_peaches", 3), e("cup_noodle", 6, 1, 3),
                            e("potato_chips", 4), e("chocolate_bar", 3), e("soda_can", 3, 1, 2), e("bottled_water", 5, 1, 3), e("sliced_bread", 3),
                            e("energy_bar", 2), e("camp_stove", 1), e("empty_can", 3, 1, 3), e("instant_ramen", 5, 1, 3), e("rice_bag", 3),
                            e("flour_bag", 2), e("cooking_oil", 3), e("onion", 3, 1, 2), e("butane_canister", 3), e("cooking_pot", 1), e("frying_pan", 1),
                            e("mala_sauce", 2), e("chunjang", 2), e("glass_noodles", 2), e("dry_pasta", 3), e("potato_starch", 2), e("soy_sauce", 3),
                            e("vinegar", 2), e("garlic", 2, 1, 3), e("kimchi", 2),
                            e("canned_tomato_soup", 4, 1, 2), e("canned_beef_stew", 4, 1, 2), e("canned_herring", 3, 1, 2), e("canned_duck_pate", 2),
                            e("beef_jerky", 3), e("cola", 3, 1, 2), e("canned_beer", 3, 1, 3), e("vodka", 1), e("whiskey", 1), e("baguette", 2)]),
    "city_apartment": None,
    "city_office": ((1, 2), [e("cup_noodle", 6, 1, 3), e("potato_chips", 5), e("chocolate_bar", 5), e("soda_can", 5, 1, 2), e("energy_drink", 4),
                             e("bottled_water", 5, 1, 2), e("energy_bar", 3), e("rice_ball", 2),
                             e("canned_green_tea", 5, 1, 2), e("hot_rod", 4), e("cola", 4, 1, 2), e("beef_jerky", 3), e("croissant", 2)]),
    "city_warehouse": ((1, 3), [e("canned_tuna", 4, 2, 5), e("canned_beans", 4, 2, 5), e("canned_meat", 3, 2, 4), e("bottled_water", 5, 2, 6),
                                e("hardtack", 3, 1, 3), e("cup_noodle", 4, 2, 6), e("camp_stove", 2), e("potato_chips", 2, 1, 3),
                                e("instant_ramen", 4, 2, 6), e("rice_bag", 3, 1, 3), e("butane_canister", 4, 1, 3), e("cooking_oil", 2, 1, 2),
                                e("mala_sauce", 2, 1, 3), e("chunjang", 2, 1, 3), e("glass_noodles", 2, 1, 3), e("dry_pasta", 3, 1, 4),
                                e("potato_starch", 2, 1, 2), e("soy_sauce", 2, 1, 2), e("vinegar", 2, 1, 2),
                                e("canned_tomato_soup", 3, 2, 5), e("canned_beef_stew", 3, 2, 4), e("canned_herring", 3, 2, 5), e("beef_jerky", 2, 1, 3),
                                e("canned_beer", 2, 2, 6), e("vodka", 1, 1, 2)]),
    "city_government": ((0, 2), [e("mre", 3), e("hardtack", 4, 1, 2), e("bottled_water", 5, 1, 2), e("canned_beans", 3), e("energy_bar", 3), e("canned_beef_stew", 2)]),
    "state_shelter": ((1, 3), [e("mre", 5, 1, 2), e("hardtack", 6, 1, 3), e("bottled_water", 6, 1, 3), e("canned_tuna", 3), e("canned_beans", 3),
                               e("canned_meat", 3), e("camp_stove", 1), e("butane_canister", 2), e("rice_bag", 2), e("instant_ramen", 3, 1, 2), e("cooking_pot", 1),
                               e("canned_beef_stew", 3), e("canned_tomato_soup", 3), e("beef_jerky", 3, 1, 2)]),
    "acr_supply": ((1, 2), [e("mre", 6, 1, 2), e("energy_bar", 4, 1, 2), e("energy_drink", 3), e("bottled_water", 5, 1, 2), e("hardtack", 3, 1, 2), e("hot_rod", 3), e("beef_jerky", 3, 1, 2)]),
    "arche_lab": ((0, 1), [e("energy_drink", 4), e("energy_bar", 3), e("cup_noodle", 3), e("bottled_water", 4), e("hot_rod", 3), e("canned_green_tea", 2)]),
    "city_medicine": ((0, 1), [e("bottled_water", 5, 1, 2), e("energy_bar", 2)]),
}
POOLS["city_apartment"] = POOLS["city_house"]
TAG = "encroach_food"
for f in sorted(glob.glob(R + "/*.json")):
    name = f.split("/")[-1][:-5]
    j = json.load(open(f))
    FOODN = {"encroach:" + x for x in ["canned_tuna", "canned_beans", "canned_meat", "canned_peaches", "mre", "hardtack", "energy_bar", "bottled_water",
             "energy_drink", "cup_noodle", "potato_chips", "chocolate_bar", "soda_can", "sliced_bread", "rice_ball", "camp_stove", "empty_can",
             "onion", "sausage", "instant_ramen", "rice_bag", "flour_bag", "cooking_oil", "butane_canister", "cooking_pot", "frying_pan",
             "tofu", "bok_choy", "green_onion", "garlic", "tomato", "lettuce", "kimchi", "cheese", "burger_bun", "mala_sauce", "chunjang",
             "glass_noodles", "dry_pasta", "potato_starch", "soy_sauce", "vinegar",
             "canned_tomato_soup", "canned_beef_stew", "canned_herring", "canned_duck_pate", "beef_jerky", "canned_green_tea", "hot_rod", "cola",
             "milk_carton", "vodka", "whiskey", "canned_beer", "ham_sandwich", "egg_sandwich", "baguette", "croissant"]}
    j["pools"] = [p for p in j["pools"] if p.pop("__pool", None) != TAG and not all(en.get("name") in FOODN for en in p["entries"])]
    if name in POOLS:
        (lo, hi), ents = POOLS[name]
        j["pools"].append({"rolls": {"type": "minecraft:uniform", "min": lo, "max": hi}, "entries": ents})
    a = AGE.get(name)
    for p in j["pools"]:
        for en in p["entries"]:
            fs = [fn for fn in en.get("functions", []) if fn.get("function") != "encroach:age_food"]
            if a and en.get("name") in PERISH: fs.append({"function": "encroach:age_food", "min": a[0], "max": a[1]})
            if fs: en["functions"] = fs
            elif "functions" in en: del en["functions"]
    json.dump(j, open(f, "w"), indent=2)
    print(name, len(j["pools"]))

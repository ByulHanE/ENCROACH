"""담배 아이템 리소스: 언어(ko/en) · 인벤토리 모델(2D) · 상자 전리품 — python3 tools/smoke/resources.py"""
import json, collections
ROOT = "/home/claude/encroach/src/main/resources"
A = f"{ROOT}/assets/encroach"

KO = {
 "item.encroach.cigarette_pack": "담배 한 갑", "item.encroach.cigarette_pack.left": "남은 개비: %s",
 "item.encroach.cigarette_pack.desc": "라이터나 성냥을 가진 채 우클릭 — 한 개비 피움 · 피우는 중 칸을 바꾸면 꽁초를 버림",
 "item.encroach.cigarette_pack.no_fire": "불이 없다 — 라이터나 성냥이 필요하다",
 "item.encroach.lighter": "기름 라이터", "item.encroach.lighter.desc": "담배 불붙이기 · 남은 기름 %s회",
 "item.encroach.matches": "성냥갑", "item.encroach.matches.desc": "담배 불붙이기 · 남은 성냥 %s개비",
 "entity.encroach.cigarette_butt": "담배꽁초",
 "subtitles.encroach.smoke.rustle": "담뱃갑 바스락", "subtitles.encroach.smoke.pull": "담배를 뽑음",
 "subtitles.encroach.smoke.lid_open": "라이터 뚜껑 열림", "subtitles.encroach.smoke.lid_close": "라이터 뚜껑 닫힘",
 "subtitles.encroach.smoke.strike": "라이터를 켬", "subtitles.encroach.smoke.match": "성냥을 그음", "subtitles.encroach.smoke.shake": "성냥을 털어 끔",
 "subtitles.encroach.smoke.inhale": "담배를 빪", "subtitles.encroach.smoke.exhale": "연기를 내뿜음",
 "subtitles.encroach.smoke.scrape": "성냥을 헛그음", "subtitles.encroach.smoke.flick": "꽁초를 튕김", "subtitles.encroach.smoke.land": "꽁초가 떨어짐",
}
EN = {
 "item.encroach.cigarette_pack": "Pack of Cigarettes", "item.encroach.cigarette_pack.left": "Cigarettes left: %s",
 "item.encroach.cigarette_pack.desc": "Right-click with a lighter or matches on you to smoke one · switching slots mid-smoke flicks the butt away",
 "item.encroach.cigarette_pack.no_fire": "No fire — you need a lighter or matches",
 "item.encroach.lighter": "Oil Lighter", "item.encroach.lighter.desc": "Lights cigarettes · %s uses of fuel left",
 "item.encroach.matches": "Box of Matches", "item.encroach.matches.desc": "Lights cigarettes · %s matches left",
 "entity.encroach.cigarette_butt": "Cigarette Butt",
 "subtitles.encroach.smoke.rustle": "Cigarette pack rustles", "subtitles.encroach.smoke.pull": "Cigarette pulled out",
 "subtitles.encroach.smoke.lid_open": "Lighter lid opens", "subtitles.encroach.smoke.lid_close": "Lighter lid snaps shut",
 "subtitles.encroach.smoke.strike": "Lighter sparks", "subtitles.encroach.smoke.match": "Match strikes", "subtitles.encroach.smoke.shake": "Match shaken out",
 "subtitles.encroach.smoke.inhale": "Cigarette drag", "subtitles.encroach.smoke.exhale": "Smoke exhaled",
 "subtitles.encroach.smoke.scrape": "Match scrapes", "subtitles.encroach.smoke.flick": "Butt flicked", "subtitles.encroach.smoke.land": "Butt lands",
}
for fn, D in (("ko_kr", KO), ("en_us", EN)):
    p = f"{A}/lang/{fn}.json"
    j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
    j.update(D)
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

# 인벤토리는 2D 그림, 손 · 땅 · 액자는 3D (tools/smoke/held_models.py 가 만든 <이름>_held 모델)
for n in ("cigarette_pack", "lighter", "matches"):
    json.dump({"loader": "neoforge:separate_transforms", "base": {"parent": f"encroach:item/{n}_held"},
               "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}}}},
              open(f"{A}/models/item/{n}.json", "w"), indent=2)

# 상자 전리품: 첫 풀에 덜 찬 갑 · 라이터 · 성냥 (내구도 무작위)
def entry(name, w, dmin, dmax):
    return {"type": "minecraft:item", "name": f"encroach:{name}", "weight": w,
            "functions": [{"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": dmin, "max": dmax}}]}
LOOT = {"city_house": (4, 3, 3), "city_apartment": (4, 3, 3), "city_office": (5, 3, 2), "city_warehouse": (4, 4, 3), "city_government": (2, 2, 1)}
for f, (wp, wl, wm) in LOOT.items():
    p = f"{ROOT}/data/encroach/loot_table/chests/{f}.json"
    j = json.load(open(p, encoding="utf-8"))
    es = j["pools"][0]["entries"]
    es[:] = [e for e in es if e.get("name") not in ("encroach:cigarette_pack", "encroach:lighter", "encroach:matches")]
    es += [entry("cigarette_pack", wp, 0.1, 0.9), entry("lighter", wl, 0.2, 0.95), entry("matches", wm, 0.1, 0.8)]
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False)
print("ok")

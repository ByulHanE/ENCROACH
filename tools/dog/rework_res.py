"""반려견 리워크 · 호루라기 · 단말기 · 의료용 스마트 워치(손목) 리소스: 언어 · 호루라기 그림 · 모델 · 조합법 · 상자 전리품
python3 tools/dog/rework_res.py"""
import json, collections
from PIL import Image
ROOT = "/home/claude/encroach/src/main/resources"
A = f"{ROOT}/assets/encroach"
KO = {
 "item.encroach.whistle": "개 호루라기", "item.encroach.whistle.desc": "우클릭 또는 목걸이 칸(Curios)에 걸고 [휘슬 불기] 키 — 멀리 있는 내 개들이 뛰어서 달려옴",
 "message.encroach.whistle.called": "개 %s마리가 소리를 듣고 달려온다", "message.encroach.whistle.none": "호루라기 소리를 들은 개가 없다",
 "subtitles.encroach.dog.whistle": "호루라기 소리",
 "message.encroach.dog.wary_food": "떠돌이 개가 잔뜩 경계한다 — 손에서는 받지 않는다. 반려 그릇에 사료와 물을 채우고 멀리 떨어져 보자",
 "message.encroach.dog.tamed": "그릇을 채워 준 당신을 믿게 된 개가 꼬리를 흔든다 — 이제 당신을 따른다",
 "key.categories.encroach": "잠식", "key.encroach.whistle": "휘슬 불기 (목걸이 칸)",
 "gauge.encroach.open_med": "의료 정밀 진단 ▶",
 "curios.identifier.wrist": "손목", "curios.modifiers.wrist": "손목에 찼을 때:",
 "gui.encroach.casino.ad.hint": "오른쪽 위 X 로 닫기",
 "item.encroach.med_terminal": "의료용 스마트 워치", "med.encroach.model": "의료용 스마트 워치 MD-4",
 "item.encroach.med_terminal.desc": "워치 자체로는 조작할 수 없음 · 손목 칸(Curios)에 차거나 지니고 잠식 측정기 [F2] 생체 정보의 [의료 정밀 진단] 버튼으로 연다",
 "message.encroach.med.no_watch": "의료용 스마트 워치가 없습니다 — 손목에 차거나 지니고 있어야 합니다",
 "message.encroach.chip_no_terminal": "데이터를 읽을 잠식 측정기가 없습니다",
 "skill.encroach.diagnosis.desc": "내 몸 상태를 읽어 내는 능력. 의료용 스마트 워치 정밀 진단(잠식 측정기 [F2] 생체 정보)에서 보이는 정보가 지식에 따라 늘어난다 (1 체력·허기, 2 심전도·방어·산소, 3 이상 이름, 4 이상 자세히, 5 권장 처치).",
 "skill.encroach.diagnosis.xp": "이상이 있을 때 잠식 측정기로 의료용 스마트 워치 진단을 열어 자가 진단 (1분에 한 번, 이상이 많을수록 많이)",
 "item.encroach.skill_chip.knowledge": "의료용 스마트 워치 지식 Lv%s 까지 정보 공개",
}
EN = {
 "item.encroach.whistle": "Dog Whistle", "item.encroach.whistle.desc": "Right-click, or wear it in the necklace slot (Curios) and press [Blow Whistle] — your dogs come running from afar",
 "message.encroach.whistle.called": "%s dog(s) heard you and are running over", "message.encroach.whistle.none": "No dog heard the whistle",
 "subtitles.encroach.dog.whistle": "Whistle blows",
 "message.encroach.dog.wary_food": "The stray is on edge — it won't take food from your hand. Fill a pet bowl with food and water and keep your distance",
 "message.encroach.dog.tamed": "The dog has come to trust the one who filled its bowl — it follows you now",
 "key.categories.encroach": "Encroach", "key.encroach.whistle": "Blow Whistle (necklace slot)",
 "gauge.encroach.open_med": "Medical scan ▶",
 "curios.identifier.wrist": "Wrist", "curios.modifiers.wrist": "When worn on wrist:",
 "gui.encroach.casino.ad.hint": "Close with X (top right)",
 "item.encroach.med_terminal": "Medical Smartwatch", "med.encroach.model": "Medical Smartwatch MD-4",
 "item.encroach.med_terminal.desc": "Can't be operated on its own · wear it in the wrist slot (Curios) or carry it, then use [Medical scan] in the gauge's [F2] vitals tab",
 "message.encroach.med.no_watch": "No medical smartwatch — wear it on your wrist or carry it",
 "message.encroach.chip_no_terminal": "No gauge to read the data with",
 "skill.encroach.diagnosis.desc": "Reading your own body. The medical smartwatch scan (gauge [F2] vitals tab) shows more as this rises (1 health/hunger, 2 ECG/armor/oxygen, 3 condition names, 4 condition details, 5 suggested treatment).",
 "skill.encroach.diagnosis.xp": "Open the medical smartwatch scan from the gauge while something is wrong (once a minute, more for more problems)",
 "item.encroach.skill_chip.knowledge": "Reveals info up to Medical Smartwatch knowledge Lv%s",
}
for fn, D in (("ko_kr", KO), ("en_us", EN)):
    p = f"{A}/lang/{fn}.json"
    j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict); j.update(D)
    j.pop("key.encroach.med_watch", None)                                   # 손목 칸 키 삭제 (워치는 측정기 버튼으로만 열림)
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

# 호루라기 그림: 쇠 호루라기 + 올리브 끈
def H(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); P = im.load()
cord = [(2, 2), (3, 2), (4, 3), (5, 3), (6, 4), (2, 3), (1, 4), (1, 5), (2, 6), (3, 7), (4, 7)]
for x, y in cord: P[x, y] = H("4c5a3a")
for y in range(7, 13):
    for x in range(5, 14):
        if (x - 9.5) ** 2 / 20 + (y - 10) ** 2 / 7 <= 1.0: P[x, y] = H("b8c0c8") if y < 10 else H("8a949e")
for x in range(9, 15): P[x, 7] = H("d4dadf"); P[x, 8] = H("a8b0b8")
P[14, 7] = H("5e6670"); P[14, 8] = H("5e6670")
P[8, 9] = H("2a2e32"); P[9, 9] = H("2a2e32")                  # 구멍
P[6, 8] = H("e4e8ec"); P[7, 8] = H("e4e8ec")
P[5, 7] = H("8a949e")
im.save(f"{A}/textures/item/whistle.png")
json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "encroach:item/whistle"}}, open(f"{A}/models/item/whistle.json", "w"), indent=2)
json.dump({"type": "minecraft:crafting_shaped", "category": "tools", "pattern": [" S", "NN"],
           "key": {"N": {"item": "minecraft:iron_nugget"}, "S": {"item": "minecraft:string"}},
           "result": {"id": "encroach:whistle", "count": 1}}, open(f"{ROOT}/data/encroach/recipe/whistle.json", "w"), indent=2)
for f, w in (("city_house", 2), ("city_apartment", 2), ("city_warehouse", 1)):
    p = f"{ROOT}/data/encroach/loot_table/chests/{f}.json"
    j = json.load(open(p, encoding="utf-8"))
    es = j["pools"][0]["entries"]
    es[:] = [e for e in es if e.get("name") != "encroach:whistle"]
    es.append({"type": "minecraft:item", "name": "encroach:whistle", "weight": w})
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False)
print("ok")

"""잠식 전기 확장 (12/9 · 56~) 자원 만들기: 새 전기 설비의 모델 · 그림 · 블록 상태 · 아이템 모델 · 언어 · 조합법 · 드롭 · 곡괭이 태그 · 미리보기.
 python3 tools/electric/build_ext.py  →  /tmp/elec_ext.png (켜짐 · 꺼짐 미리보기)
 (원래 build.py 는 기존 기기 담당 — 이 파일은 새 기기만 건드림)"""
import sys, json, os, collections, glob
sys.path.insert(0, "/home/claude/encroach/tools/electric")
from models_grid import *
from blockmodel import render

DATA = "/home/claude/encroach/src/main/resources/data"
Y = {"north": 0, "east": 90, "south": 180, "west": 270}
def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
def var(model, y):
    d = {"model": "encroach:block/electric/" + model}
    if y: d["y"] = y
    return d

# 기기 목록: 이름 → (켜짐 모델 있음?)
DEV = collections.OrderedDict([("transformer", True), ("utility_pole", False), ("circuit_breaker", True), ("transfer_switch", True), ("battery_rack", False),
                               ("pedal_generator", True), ("electric_street_lamp", False),
                               # 12/9 · 59 생활 · 생존
                               ("electric_purifier", True), ("air_conditioner", True), ("washing_machine", True), ("microwave", True),
                               ("vacuum_sealer", True), ("electric_kettle", True), ("shortwave_radio", True), ("electric_grill", True)])
LIFE = ["electric_purifier", "air_conditioner", "washing_machine", "microwave", "vacuum_sealer", "electric_kettle", "shortwave_radio", "electric_grill"]

def models():
    built = {}
    for n, has_on in DEV.items():
        b = G[n](False); b.save(b.name); built[b.name] = b
        if has_on: b2 = G[n](True); b2.save(b2.name); built[b2.name] = b2
    for top in ("utility_pole_top", "electric_street_lamp_top"):
        b = G[top](False); b.save(b.name); built[b.name] = b
        if top == "electric_street_lamp_top": b2 = G[top](True); b2.save(b2.name); built[b2.name] = b2
    wjson(f"{RES}/models/block/electric/empty.json", empty_model())
    return built

def guard_ids():
    """다른 블록과 이름이 겹치면 멈춤 — 12/9 가로등 · 배터리 뱅크가 오브젝트 블록과 이름이 같아 게임이 켜지지 않았음"""
    import subprocess
    for n in list(DEV) + ["utility_pole_part", "electric_street_lamp_part"]:
        p = f"{RES}/blockstates/{n}.json"
        if os.path.exists(p) and "block/electric/" not in open(p, encoding="utf-8").read():
            raise SystemExit(f"이름 겹침: {n} — 이미 다른 블록이 쓰는 이름 (blockstates/{n}.json)")
        # 등록하는 줄만 봄 (register("이름" · reg("이름" · block("이름" …) — 아이템 id 를 읽기만 하는 곳(EncroachMod.id("이름") 등)은 겹침 아님 (12/10)
        hit = subprocess.run(["grep", "-rlE", f'(register|reg|block|registerBlock|item)\\(\\s*"{n}"', "/home/claude/encroach/src/main/java", "--include=*.java"], capture_output=True, text=True).stdout.split()
        hit = [h for h in hit if "/compat/create/electric/" not in h and "/world/city/" not in h]
        if hit: raise SystemExit(f"이름 겹침 의심: {n} — {hit}")

def blockstates():
    guard_ids()
    for n, has_on in DEV.items():
        v = {}
        for f, y in Y.items():
            for lit in ("false", "true"):
                v[f"facing={f},lit={lit}"] = var(n + ("_on" if lit == "true" and has_on else ""), y)
        wjson(f"{RES}/blockstates/{n}.json", {"variants": v})
        wjson(f"{RES}/models/item/{n}.json", {"parent": "encroach:block/electric/" + n})
    for part, top, top_on in (("utility_pole_part", "utility_pole_top", "utility_pole_top"), ("electric_street_lamp_part", "electric_street_lamp_top", "electric_street_lamp_top_on")):
        v = {}
        for f, y in Y.items():
            for lit in ("false", "true"):
                v[f"facing={f},lit={lit},part=1"] = {"model": "encroach:block/electric/empty"}
                v[f"facing={f},lit={lit},part=2"] = var(top_on if lit == "true" else top, y)
        wjson(f"{RES}/blockstates/{part}.json", {"variants": v})

KO = {"transformer": "변압기", "utility_pole": "전신주", "circuit_breaker": "차단기", "transfer_switch": "자동 전환 스위치", "battery_rack": "대용량 축전지",
      "pedal_generator": "페달 발전기", "electric_street_lamp": "전기 가로등",
      "utility_pole_part": "전신주", "electric_street_lamp_part": "전기 가로등"}
EN = {"transformer": "Transformer", "utility_pole": "Utility Pole", "circuit_breaker": "Circuit Breaker", "transfer_switch": "Automatic Transfer Switch", "battery_rack": "Battery Rack",
      "pedal_generator": "Pedal Generator", "electric_street_lamp": "Electric Street Lamp",
      "utility_pole_part": "Utility Pole", "electric_street_lamp_part": "Electric Street Lamp"}
TIP_KO = {"transformer": "위 빨강으로 받아 파랑으로 보냄 (손실 3%, 한 줄로 4096 FE/t) · 빈손 클릭 = 승압 / 강압 · 승압은 강압 변압기에게만 보냄 (다른 기기에 꽂으면 불꽃)",
          "utility_pole": "3칸 높이 · 가로대 애자 3개마다 빨강(받기) · 파랑(보내기) · 전신주끼리는 전선이 64칸까지",
          "circuit_breaker": "벽에 붙음 · 아래 빨강 입력 · 위 파랑 출력 · 1초에 흐르는 양이 한도를 넘으면 끊김(레드스톤 신호) · 빈손 클릭 = 다시 올림 · 웅크리고 클릭 = 한도 바꾸기",
          "transfer_switch": "뒤 빨강 왼쪽 = 주 전원 · 오른쪽 = 예비 전원 · 파랑 = 출력 · 주 전원이 끊기면 바로 예비로, 돌아오면 10초 뒤 되돌림",
          "battery_rack": "40만 FE 저장 (받기 · 보내기 512 FE/t) · 왼쪽 빨강 입력 · 오른쪽 파랑 출력 · 비교기로 남은 양을 읽음",
          "pedal_generator": "우클릭해 올라타고 W 를 누르는 동안 페달을 밟아 12 FE/t 발전 (지구력을 씀) · 자체 저장은 작고 점점 새어 나가니 뒤 파랑 출력을 축전지에 이어 두세요 · Shift = 내림",
          "electric_street_lamp": "3칸 높이 · 밤 · 뇌우에 저절로 켜짐 (레드스톤으로 강제로 켬) · 12 FE/t · 전구를 갈아 끼움",
         }
TIP_EN = {"transformer": "Red top in, blue top out (3% loss, 4096 FE/t on one wire) · empty hand = step-up / step-down · step-up only feeds a step-down transformer (sparks otherwise)",
          "utility_pole": "3 blocks tall · each of the 3 insulators has red (in) and blue (out) · wires between poles can be 64 blocks long",
          "circuit_breaker": "Wall-mounted · red bottom in, blue top out · trips (redstone signal) when the 1-second flow exceeds the limit · empty hand = reset · sneak = change limit",
          "transfer_switch": "Back red left = main power, right = backup, blue = output · switches to backup instantly when main fails, back to main 10 s after it returns",
          "battery_rack": "Stores 400k FE (512 FE/t in/out) · left red in, right blue out · comparator reads the charge",
          "pedal_generator": "Right-click to get on, hold W to pedal: 12 FE/t (uses stamina) · its own storage is tiny and slowly leaks, so wire the blue back output to a battery · Shift = get off",
          "electric_street_lamp": "3 blocks tall · turns on by itself at night and in thunderstorms (redstone forces it on) · 12 FE/t · replaceable bulb",
         }
MSG_KO = {"message.encroach.elec.step_up": "승압 (변압기로만 보냄)", "message.encroach.elec.step_down": "강압 (기기로 보냄)",
          "message.encroach.elec.limit": "한도 %s FE/t", "message.encroach.elec.tripped": "끊김! (한도 %s FE/t) — 빈손 클릭으로 올리기", "message.encroach.elec.closed": "이어짐 (한도 %s FE/t)",
          "message.encroach.elec.breaker_reset": "차단기를 올렸어요", "message.encroach.elec.on_main": "주 전원 사용 중", "message.encroach.elec.on_backup": "예비 전원 사용 중",
          "message.encroach.elec.pedal": "페달 %s FE/t · 저장 %s FE → 축전지로", "message.encroach.elec.pedal_leak": "페달 %s FE/t · 저장 %s FE (새어 나가는 중 — 축전지에 연결하세요)", "message.encroach.elec.pedal_mount": "W 를 누르면 페달을 밟아요 · Shift 로 내림", "message.encroach.elec.pedal_taken": "누가 이미 타고 있어요", "entity.encroach.pedal_seat": "페달 자전거 안장", "message.encroach.elec.pedal_tired": "너무 지쳐서 페달을 못 밟아요",
          "message.encroach.elec.dir.north": "북", "message.encroach.elec.dir.south": "남", "message.encroach.elec.dir.east": "동", "message.encroach.elec.dir.west": "서"}
MSG_EN = {"message.encroach.elec.step_up": "Step-up (feeds transformers only)", "message.encroach.elec.step_down": "Step-down (feeds devices)",
          "message.encroach.elec.limit": "Limit %s FE/t", "message.encroach.elec.tripped": "TRIPPED! (limit %s FE/t) — empty hand to reset", "message.encroach.elec.closed": "Closed (limit %s FE/t)",
          "message.encroach.elec.breaker_reset": "Breaker reset", "message.encroach.elec.on_main": "On main power", "message.encroach.elec.on_backup": "On backup power",
          "message.encroach.elec.pedal": "Pedaling %s FE/t · stored %s FE → battery", "message.encroach.elec.pedal_leak": "Pedaling %s FE/t · stored %s FE (leaking — connect a battery)", "message.encroach.elec.pedal_mount": "Hold W to pedal · Shift to get off", "message.encroach.elec.pedal_taken": "Someone is already on it", "entity.encroach.pedal_seat": "Pedal Bike Seat", "message.encroach.elec.pedal_tired": "Too exhausted to pedal",
          "message.encroach.elec.dir.north": "north", "message.encroach.elec.dir.south": "south", "message.encroach.elec.dir.east": "east", "message.encroach.elec.dir.west": "west"}


# ── 12/9 · 59 생활 · 생존
KO.update({"electric_purifier": "전기 정수기", "air_conditioner": "에어컨", "washing_machine": "세탁기", "microwave": "전자레인지",
           "vacuum_sealer": "진공 포장기", "electric_kettle": "전기 주전자", "shortwave_radio": "라디오", "electric_grill": "전기 그릴"})
EN.update({"electric_purifier": "Electric Water Purifier", "air_conditioner": "Air Conditioner", "washing_machine": "Washing Machine", "microwave": "Microwave",
           "vacuum_sealer": "Vacuum Sealer", "electric_kettle": "Electric Kettle", "shortwave_radio": "Radio", "electric_grill": "Electric Grill"})
TIP_KO.update({
    "electric_purifier": "옆(또는 아래 가마솥)에 물이 있으면 5초마다 정수 물 1칸 (최대 8) · 유리병 = 정수 물 · 물 양동이 · 물병을 부어도 됨 · 8 FE/t",
    "air_conditioner": "벽에 붙음 · 20 FE/t · 6칸 안 상자 · 통 속 음식이 반만 상함 · 안에 있는 사람 지구력 회복 +30% · 레드스톤 = 끔",
    "washing_machine": "오염된 옷 · 장비 · 재료를 넣으면 물 1칸 · 30초로 오염 제거 (음식은 안 됨) · 물은 옆 수원에서 저절로 · 물 양동이로 채워도 됨 · 30 FE/t · 빈손 = 꺼내기 (도는 중엔 웅크려서)",
    "microwave": "음식(화로로 익히는 것)을 8개까지 넣으면 빠르게 익힘 · 익힌 음식은 오염 없음 · 금속(주괴 · 조각 · 통조림)을 넣으면 불꽃 + 10초 멈춤 · 60 FE/t",
    "vacuum_sealer": "종이를 채워 두고 상하는 음식을 넣으면 보관 기간 2배 (4개마다 종이 1장) · 이미 포장한 것 · 상한 것은 안 됨 · 20 FE/t",
    "electric_kettle": "정수 물 · 물병을 넣으면 10초에 끓임 (최대 4잔) · 컵라면을 들고 클릭 = 익힌 컵라면 · 빈손 = 따뜻한 차 (지구력 · 수분 · 정신력) · 30 FE/t",
    "shortwave_radio": "6 FE/t · 켜 두면 2~4분마다 여러 가지 소식을 방송 (날씨 · 해 질 녘 경고 · 이 근방 위험도 · 붉은 달 · 사연 · 음악) · 보급이 생기면 보급 방송 · 8칸 안 사람 정신력 천천히 회복 · 우클릭 = 켜기/끄기 · 레드스톤 = 끔",
    "electric_grill": "위 4칸에 고기 · 생선 등 모닥불 재료를 올리면 모닥불 2배 빠르기로 구움 · 연기 적음 · 40 FE/t · 빈손 = 다 익은 것 꺼내기 (웅크리면 안 익은 것도)"})
TIP_EN.update({
    "electric_purifier": "With water beside it (or a water cauldron below) makes 1 unit of purified water every 5 s (max 8) · glass bottle = purified water · water bucket / bottle can be poured in · 8 FE/t",
    "air_conditioner": "Wall-mounted · 20 FE/t · food in chests/containers within 6 blocks spoils at half speed · people inside regain stamina 30% faster · redstone = off",
    "washing_machine": "Insert contaminated clothes/gear/materials: 1 water + 30 s removes contamination (not food) · fills itself from adjacent water or a water bucket · 30 FE/t · empty hand = take out (sneak while running)",
    "microwave": "Up to 8 food items with a furnace recipe cook fast · result is never contaminated · metal (ingots, nuggets, cans) sparks and stops it for 10 s · 60 FE/t",
    "vacuum_sealer": "Load paper, insert perishable food: shelf life x2 (1 paper per 4 items) · not twice, not spoiled food · 20 FE/t",
    "electric_kettle": "Pour purified water / water bottles in, boils in 10 s (max 4 cups) · click with a cup noodle = cooked cup noodle · empty hand = hot tea (stamina, hydration, sanity) · 30 FE/t",
    "shortwave_radio": "6 FE/t · while on, broadcasts all kinds of news every 2–4 min (weather · dusk warning · local danger · red moon · stories · music) · supply broadcasts when a drop happens · slowly restores sanity within 8 blocks · right-click = on/off · redstone = off",
    "electric_grill": "Put up to 4 campfire-cookable items on top: grills twice as fast as a campfire · little smoke · 40 FE/t · empty hand = take cooked (sneak for raw too)"})
MSG_KO.update({"message.encroach.life.purifier_empty": "정수 물이 아직 없어요", "message.encroach.life.busy": "이미 뭔가 들어 있어요 (빈손 클릭 = 꺼내기)", "message.encroach.life.washer_no": "오염된 물건만 빨 수 있어요 (음식은 전자레인지로)",
    "message.encroach.life.micro_metal": "파직! 금속이에요 — 10초 멈춤", "message.encroach.life.micro_no": "전자레인지로 익힐 수 없는 거예요",
    "message.encroach.life.sealer_paper_full": "종이가 가득해요", "message.encroach.life.sealer_no": "상하는 음식만 포장해요",
    "message.encroach.life.sealer_already": "이미 진공 포장한 음식이에요", "message.encroach.life.sealer_spoiled": "이미 상한 음식이에요",
    "message.encroach.life.sealer_need_paper": "종이가 모자라요 (4개마다 1장)", "message.encroach.life.kettle_cold": "끓은 물이 없어요",
    "message.encroach.life.kettle_tea": "따뜻한 차를 마셨어요 ☕", "message.encroach.life.grill_full": "그릴이 가득 찼어요", "message.encroach.life.working": "도는 중이에요 (웅크리고 클릭 = 멈추고 꺼내기)",
    "message.encroach.life.radio_moon": "[긴급] 붉은 달이 떴습니다. 감염체가 몰려옵니다. 문을 잠그고 불을 끄십시오.",
    "message.encroach.life.radio_drop": "[보급 방송] 보급품을 떨어뜨렸습니다 — X %s, Z %s 근처",
    "message.encroach.life.st_purifier": "정수 물 %s / %s", "message.encroach.life.st_aircon": "냉방 중 · 6칸",
    "message.encroach.life.st_washer": "물 %s / %s · %s · %s", "message.encroach.life.st_slot": "%s · %s", "message.encroach.life.st_sealer": "종이 %s · %s · %s",
    "message.encroach.life.st_kettle": "찬물 %s · 끓은 물 %s", "message.encroach.life.st_radio": "잡음 섞인 방송…", "message.encroach.life.st_radio_drop": "보급 위치 X %s, Z %s",
    "message.encroach.life.st_grill": "올린 것 %s / 4"})
MSG_EN.update({"message.encroach.life.purifier_empty": "No purified water yet", "message.encroach.life.busy": "Something is already inside (empty hand = take out)", "message.encroach.life.washer_no": "Only contaminated items can be washed (food goes in the microwave)",
    "message.encroach.life.micro_metal": "Zap! That's metal — stopped for 10 s", "message.encroach.life.micro_no": "That can't be cooked in a microwave",
    "message.encroach.life.sealer_paper_full": "Paper is full", "message.encroach.life.sealer_no": "Only perishable food can be sealed",
    "message.encroach.life.sealer_already": "Already vacuum sealed", "message.encroach.life.sealer_spoiled": "That food has already spoiled",
    "message.encroach.life.sealer_need_paper": "Not enough paper (1 per 4 items)", "message.encroach.life.kettle_cold": "No boiled water",
    "message.encroach.life.kettle_tea": "You drank a hot tea ☕", "message.encroach.life.grill_full": "The grill is full", "message.encroach.life.working": "Running (sneak-click to stop and take out)",
    "message.encroach.life.radio_moon": "[EMERGENCY] The red moon has risen. The infected are coming. Lock your doors and kill the lights.",
    "message.encroach.life.radio_drop": "[SUPPLY BROADCAST] Supplies dropped near X %s, Z %s",
    "message.encroach.life.st_purifier": "Purified water %s / %s", "message.encroach.life.st_aircon": "Cooling · 6 blocks",
    "message.encroach.life.st_washer": "Water %s / %s · %s · %s", "message.encroach.life.st_slot": "%s · %s", "message.encroach.life.st_sealer": "Paper %s · %s · %s",
    "message.encroach.life.st_kettle": "Cold %s · boiled %s", "message.encroach.life.st_radio": "Static-laced broadcast…", "message.encroach.life.st_radio_drop": "Supply at X %s, Z %s",
    "message.encroach.life.st_grill": "On grill %s / 4"})

def lang():
    for f, N, T, G_ in (("ko_kr.json", KO, TIP_KO, MSG_KO), ("en_us.json", EN, TIP_EN, MSG_EN)):
        p = f"{RES}/lang/{f}"
        j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
        for k, v in N.items(): j["block.encroach." + k] = v
        for k, v in T.items(): j["block.encroach." + k + ".how"] = v
        j.update(G_)
        json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

CR = "create:"
RECIPES = {
    "transformer": (["iron_block", "copper_block", "copper_block", "encroach:electric_wire", "encroach:electric_wire", CR + "electron_tube"], 1),
    "utility_pole": (["oak_log", "oak_log", "oak_log", "iron_ingot", "white_terracotta", "white_terracotta", "white_terracotta"], 1),
    "circuit_breaker": (["iron_ingot", "iron_ingot", "lever", "encroach:electric_wire", "redstone"], 1),
    "transfer_switch": (["iron_ingot", "iron_ingot", "lever", "lever", "comparator", "encroach:electric_wire"], 1),
    "battery_rack": (["encroach:car_battery", "encroach:car_battery", "iron_ingot", "iron_ingot", "encroach:electric_wire"], 1),
    "pedal_generator": (["iron_ingot", "iron_ingot", "iron_ingot", "copper_ingot", "leather", "encroach:electric_wire"], 1),
    "electric_street_lamp": (["iron_ingot", "iron_ingot", "iron_ingot", "iron_bars", "iron_bars", "encroach:light_bulb", "encroach:electric_wire"], 1),
    "electric_purifier": (["iron_ingot", "iron_ingot", "encroach:water_purifier", "glass_bottle", "glass_bottle", "encroach:electric_wire"], 1),
    "air_conditioner": (["iron_ingot", "iron_ingot", "iron_ingot", "copper_ingot", "copper_ingot", "snowball", "copper_ingot", "encroach:electric_wire"], 1),
    "washing_machine": (["iron_ingot", "iron_ingot", "iron_ingot", "iron_ingot", "glass", "piston", "encroach:electric_wire"], 1),
    "microwave": (["iron_ingot", "iron_ingot", "iron_ingot", "glass_pane", "redstone", "redstone", "encroach:electric_wire"], 1),
    "vacuum_sealer": (["iron_ingot", "iron_ingot", "glass_pane", "redstone", "paper", "encroach:electric_wire"], 1),
    "electric_kettle": (["iron_ingot", "iron_ingot", "iron_ingot", "redstone", "encroach:electric_wire"], 1),
    "shortwave_radio": (["oak_planks", "oak_planks", "iron_ingot", "redstone", "redstone", "copper_ingot", "encroach:electric_wire"], 1),
    "electric_grill": (["iron_ingot", "iron_ingot", "iron_ingot", "iron_bars", "redstone", "encroach:electric_wire"], 1)}

def data():
    for n, (ings, cnt) in RECIPES.items():
        wjson(f"{DATA}/encroach/recipe/elec_{n}.json", {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "create"}],
              "type": "minecraft:crafting_shapeless", "category": "redstone",
              "ingredients": [{"item": i if ":" in i else "minecraft:" + i} for i in ings], "result": {"id": "encroach:" + n, "count": cnt}})
    for n in DEV:
        wjson(f"{DATA}/encroach/loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
              "entries": [{"type": "minecraft:item", "name": "encroach:" + n}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = f"{DATA}/minecraft/tags/block/mineable/pickaxe.json"
    j = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
    for n in list(DEV) + ["utility_pole_part", "electric_street_lamp_part"]:
        if not any((v.get("id") if isinstance(v, dict) else v) == "encroach:" + n for v in j["values"]): j["values"].append({"id": "encroach:" + n, "required": False})
    wjson(p, j)

def preview(built, names, out, cols=5):
    from PIL import Image as I, ImageDraw as D, ImageFont as F
    font = F.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 20, index=1)
    cw, ch = 300, 330
    sheet = I.new("RGB", (cols * cw + 20, ((len(names) + cols - 1) // cols) * ch + 20), (48, 52, 58))
    d = D.Draw(sheet)
    for i, (label, parts) in enumerate(names):
        x0, y0 = 10 + (i % cols) * cw, 10 + (i // cols) * ch
        d.rectangle([x0, y0, x0 + cw - 10, y0 + ch - 10], fill=(66, 72, 80))
        tall = any(off[1] for _, off in parts)
        def tex(k):
            im = built[k].T.img()
            if k.startswith("neon_sign"):                                           # 미리보기: 네온 색칠(tint) 흉내 — 흰 관을 분홍으로
                import numpy as np
                a = np.array(im).astype(float); m = (a[..., 0] > 250) & (a[..., 1] > 250) & (a[..., 2] > 250)
                a[m, 0], a[m, 1], a[m, 2] = 255, 90, 180
                im = I.fromarray(a.astype("uint8"), "RGBA")
            return im
        ms = [({"elements": built[k].els, "textures": built[k].ext}, tex(k), (off[0], off[1] - (22 if tall else 0), off[2])) for k, off in parts]
        img = render(ms, S=5 if tall else 8, W=52 if tall else 34, H=60 if tall else 34)
        sheet.paste(img, (x0 + (cw - 10 - img.width) // 2, y0 + 4), img)
        d.text((x0 + 8, y0 + ch - 40), label, font=font, fill=(255, 255, 255))
    sheet.save(out)

if __name__ == "__main__":
    built = models(); blockstates(); lang(); data()
    import numpy as np
    T = np.array([0, 32, 0])
    rows = []
    for n, has_on in DEV.items():
        if n in ("utility_pole",): rows.append((KO[n], [("utility_pole", (0, 0, 0)), ("utility_pole_top", (0, 32, 0))]))
        elif n == "electric_street_lamp":
            rows.append((KO[n], [("electric_street_lamp", (0, 0, 0)), ("electric_street_lamp_top", (0, 32, 0))]))
            rows.append((KO[n] + " (켜짐)", [("electric_street_lamp", (0, 0, 0)), ("electric_street_lamp_top_on", (0, 32, 0))]))
        else:
            rows.append((KO[n], [(n, (0, 0, 0))]))
            if has_on: rows.append((KO[n] + " (켜짐)", [(n + "_on", (0, 0, 0))]))
    preview(built, rows, "/tmp/elec_ext.png")
    life = []
    for n in LIFE: life.append((KO[n], [(n, (0, 0, 0))])); life.append((KO[n] + " (켜짐)", [(n + "_on", (0, 0, 0))]))
    preview(built, life, "/tmp/elec_life.png", cols=4)
    print(len(built), "models")

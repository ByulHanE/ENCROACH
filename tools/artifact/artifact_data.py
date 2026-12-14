"""아티팩트 15종 — 16×16 그림 · 아이템 모델 · Curios 칸/태그 · 언어 · 상자 전리품. python3 tools/artifact/artifact_data.py
 능력치·드롭은 src/main/java/com/example/encroach/artifact/Artifacts.java, 상인은 econ/Trades.java (고물상 뒷주머니)
 그림 규칙은 tools/food/sprites.py 와 같음 (검은 테두리 없음 · 빛 왼쪽 위 · 5단 램프 · 글씨·상표 없음)"""
import sys, json, os, glob, collections, math, random
sys.path.insert(0, "/home/claude/encroach/tools/food")
from sprites import Sprite, R, H, OUT, TIN
from PIL import Image

RES = "/home/claude/encroach/src/main/resources"
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

A = {}
def art(fn): A[fn.__name__] = fn; return fn

CRIMSON = R("2a0408", "5a0a12", "8a1420", "c02838", "f05a6a")
FLESH = R("3a1214", "6a2428", "9a3a3a", "c05a54", "e08a7a")
GLOW = R("8a6a00", "c8a000", "f0d020", "fff060", "ffffc0")
TEAL = R("0a2a2a", "145050", "1e7a74", "3aa89a", "7ad8c8")
BONE = R("7a7260", "a89e88", "d0c8b0", "ece6d4", "fffaf0")
AMBERC = R("5a2a04", "8a4a08", "c07a14", "e8a830", "ffd870")
VIOLET = R("1a0a30", "34165a", "5a2a8a", "8a50c0", "c090f0")
OLIVE = R("1e2414", "343e22", "4c5832", "6a7a48", "8e9e68")
BLACKR = R("0c0c0e", "18181c", "26262c", "383840", "50505a")
STEEL = R("464c52", "71787f", "9da5ac", "c7ced3", "eef1f3")
REDC = R("4a0a0a", "7a1414", "b02020", "d84040", "f07070")
BLUEI = R("102040", "1c3a6a", "2e5a9a", "4a82c8", "7ab0ee")
SEA = R("061a24", "0e3444", "18586a", "2e8a98", "6ac8cc")

@art
def pulsing_heartstone(s):
    heart = Sprite.ellipse(5.8, 6.2, 3.4, 3.2) | Sprite.ellipse(10.2, 6.2, 3.4, 3.2) | Sprite.poly([(2.4, 7), (13.6, 7), (8, 14.2)])
    s.paint(heart, CRIMSON, "sphere", lo=1, hi=4)
    for (x, y) in [(6, 7), (7, 8), (8, 9), (9, 8), (10, 7), (8, 10), (8, 11), (5, 6)]: s.dot(x, y, GLOW[3])        # 빛나는 핏줄
    s.dot(8, 8, GLOW[4]); s.dot(4, 4, CRIMSON[4]); s.dot(5, 4, CRIMSON[4])
    for (x, y) in [(3, 9), (12, 9), (10, 12)]: s.dot(x, y, CRIMSON[0])                                        # 깨진 결
@art
def spore_crystal(s):
    for (pts, b) in [([(7, 1), (10, 4), (9, 13), (6, 13), (5, 4)], 0.05), ([(3, 6), (5, 7), (6, 13), (3, 13), (2, 8)], -0.05), ([(12, 5), (14, 8), (13, 13), (10, 13), (10, 7)], -0.1)]:
        c = Sprite.poly(pts); s.paint(c, TEAL, "cyl", lo=1, hi=4, bias=b)
    for x in (7, 8): s.put({(x, y) for y in range(3, 12)}, TEAL[4] if x == 7 else TEAL[3])
    for (x, y) in [(4, 4), (11, 3), (2, 4), (13, 2), (9, 2)]: s.dot(x, y, H("c8f0a0"))                          # 떠다니는 포자
    s.put(Sprite.rect(2, 13, 13, 14), FLESH[2]); s.put(Sprite.rect(3, 14, 12, 14), FLESH[1])
@art
def tendril_knot(s):
    for i in range(40):                                                                                       # 촉수 두 가닥이 꼬인 매듭
        t = i / 40 * 2 * math.pi
        x = 8 + 5 * math.cos(t); y = 8 + 4.2 * math.sin(2 * t)
        s.paint(Sprite.ellipse(x, y, 1.4, 1.4), CRIMSON, "sphere", edge=False, lo=1 + (i % 3 == 0), hi=4)
    for (x, y) in [(3, 3), (13, 13)]: s.paint(Sprite.ellipse(x + .5, y + .5, 1.2, 1.2), CRIMSON, "sphere", lo=2, hi=3)
    for (x, y) in [(8, 7), (8, 8)]: s.dot(x, y, CRIMSON[0])
    s.dot(13, 12, H("f0f0e0")); s.dot(14, 13, H("f0f0e0"))                                                     # 네모 이빨 하나
@art
def watcher_eye(s):
    sock = Sprite.ellipse(8, 8.5, 6.6, 5.6); s.paint(sock, FLESH, "sphere", lo=1, hi=3)
    ball = Sprite.ellipse(8, 8.2, 4.6, 4.2); s.paint(ball, R("8a8478", "c0b8a8", "e6e0d2", "f4f0e6", "ffffff"), "sphere", lo=2, hi=4)
    iris = Sprite.ellipse(8.6, 8.2, 2.4, 2.6); s.paint(iris, GLOW, "sphere", edge=False, lo=1, hi=4)
    s.put({(8, 8), (9, 8), (8, 9)}, H("1a0a04")); s.dot(9, 7, H("ffffff"))
    for (x, y) in [(4, 7), (5, 10), (11, 11), (12, 6)]: s.dot(x, y, CRIMSON[3])                                # 실핏줄
@art
def blood_amber(s):
    g = Sprite.poly([(8, 1.5), (13.5, 5), (13, 11), (8, 14.5), (3, 11), (2.5, 5)])
    s.paint(g, AMBERC, "sphere", lo=1, hi=4)
    blob = Sprite.ellipse(8.5, 9.0, 2.6, 3.2) | Sprite.ellipse(7.0, 6.6, 1.4, 1.6)               # 안에 갇힌 핏방울
    s.paint(blob, CRIMSON, "sphere", edge=False, lo=1, hi=3)
    s.dot(8, 8, CRIMSON[4]); s.dot(5, 4, AMBERC[4]); s.dot(6, 3, AMBERC[4]); s.dot(5, 5, H("ffffff")); s.dot(11, 12, AMBERC[1])
@art
def bone_quill(s):
    for i in range(12):
        x, y = 3 + i, 13 - i
        vane = {(x - 2, y - 1), (x - 1, y - 2), (x + 1, y + 2), (x + 2, y + 1)} if 2 < i < 11 else set()
        s.put({p for p in vane if 0 <= p[0] < 16 and 0 <= p[1] < 16}, BONE[3] if i % 2 else BONE[2])
    for i in range(13):
        x, y = 2 + i, 14 - i
        s.dot(x, y, BONE[4]); s.dot(x + 1, y, BONE[1])
    for (x, y) in [(6, 8), (9, 5), (11, 4)]: s.dot(x, y, CRIMSON[2])                                           # 붉은 얼룩
@art
def resonant_shard(s):
    sh = Sprite.poly([(9, 1), (12, 6), (9, 15), (6, 9), (7, 4)])
    s.paint(sh, VIOLET, "cyl", lo=1, hi=4)
    s.put({(8, y) for y in range(4, 12)}, VIOLET[4])
    for r in (5.5, 7.2):                                                                                     # 공명 고리
        for a in range(0, 360, 20):
            x, y = 9 + r * math.cos(math.radians(a)), 8 + r * 0.5 * math.sin(math.radians(a))
            p = (int(x), int(y))
            if p not in sh and 0 <= p[0] < 16: s.dot(*p, H("b8a0ff") if r < 6 else H("7a60c8"))
@art
def lucky_charm(s):
    pouch = Sprite.rows({5: (5, 10), 6: (4, 11)}) | Sprite.rect(4, 7, 11, 13) | Sprite.rows({14: (5, 10)})
    s.paint(pouch, REDC, "sphere", lo=1, hi=4, bias=0.05)
    s.put(Sprite.rect(4, 8, 11, 8), H("e8c040")); s.put(Sprite.rect(6, 10, 9, 12), H("f6e6c0")); s.dot(9, 12, H("c8b890"))   # 금색 띠 · 흰 천 (글씨 없음)
    s.put({(7, 3), (8, 3), (6, 4), (9, 4), (7, 2), (8, 1)}, H("e8c040")); s.dot(7, 4, H("a88020"))                      # 매듭 끈
@art
def dog_tags(s):
    for i in range(12):                                                                          # 볼 체인 (V자)
        x = 2 + i; y = 1 + abs(i - 5) if i <= 5 else 1 + (i - 5)
        y = 6 - abs(5.5 - i) * 0.9
        s.dot(x, int(y), STEEL[3] if i % 2 else STEEL[1])
    for (x0, y0) in [(3, 6), (7, 7)]:
        tg = Sprite.rect(x0, y0, x0 + 5, y0 + 7) - {(x0, y0), (x0 + 5, y0), (x0, y0 + 7), (x0 + 5, y0 + 7)}
        s.paint(tg, STEEL, "sphere", lo=1, hi=4, bias=0.05)
        for yy in (y0 + 3, y0 + 5): s.put(Sprite.rect(x0 + 1, yy, x0 + 4, yy), STEEL[2])      # 찍힌 줄 (글씨 아님)
        s.dot(x0 + 1, y0 + 1, STEEL[1])
@art
def tactical_gloves(s):
    palm = Sprite.rows({6: (4, 11), 7: (3, 11)}) | Sprite.rect(3, 8, 11, 11) | Sprite.rows({12: (4, 10)})
    s.paint(palm, OLIVE, "sphere", lo=1, hi=4)
    for k, (x, top) in enumerate([(4, 2), (6, 1), (8, 1), (10, 2)]):                            # 손가락 넷 (끝은 잘린 장갑)
        f = Sprite.rect(x, top, x + 1, 6); s.paint(f, OLIVE, "cyl", lo=1, hi=4)
        s.put({(x, top), (x + 1, top)}, FLESH[3])
    th = Sprite.rows({8: (12, 13), 9: (12, 14), 10: (12, 14), 11: (12, 13)}); s.paint(th, OLIVE, "sphere", lo=1, hi=3)
    s.put(Sprite.rect(4, 7, 10, 8), BLACKR[3]); s.put(Sprite.rect(4, 8, 10, 8), BLACKR[1])     # 손등 보호대
    s.put(Sprite.rect(3, 13, 11, 14), BLACKR[2]); s.put(Sprite.rect(3, 14, 11, 14), BLACKR[1]); s.dot(10, 13, STEEL[3])   # 손목 밴드 · 찍찍이
@art
def knee_pads(s):
    strap = Sprite.rect(1, 6, 14, 7) | Sprite.rect(1, 11, 14, 12); s.paint(strap, BLACKR, "flat", lo=2, hi=2)
    pad = Sprite.ellipse(8, 9, 4.6, 5.4); s.paint(pad, BLACKR, "sphere", lo=1, hi=4, bias=0.1)
    cap = Sprite.ellipse(8, 8.4, 3.0, 3.4); s.paint(cap, R("1a1a20", "2c2c34", "44444e", "606070", "8a8a9a"), "sphere", lo=2, hi=4)
    s.put({(1, 6), (14, 11)}, STEEL[3])                                                                       # 버클
@art
def running_insoles(s):
    for ox in (2, 8):
        sole = Sprite.rows({2: (ox + 1, ox + 4), 3: (ox, ox + 5)}) | Sprite.rect(ox, 4, ox + 5, 8) | Sprite.rect(ox + 1, 9, ox + 4, 12) | Sprite.rows({13: (ox + 1, ox + 4), 14: (ox + 2, ox + 3)})
        s.paint(sole, BLUEI, "flat", lo=3, hi=3)
        s.put({(x, y) for (x, y) in sole if (x + 1, y) not in sole or (x, y + 1) not in sole}, BLUEI[1])
        s.put(Sprite.rect(ox + 1, 10, ox + 4, 13) & sole, H("f2a030"))                                         # 뒤꿈치 쿠션
        for (x, y) in [(ox + 2, 4), (ox + 3, 6), (ox + 2, 7)]: s.dot(x, y, BLUEI[2])
@art
def grafvitnir_fang(s):
    for i in range(13):                                                                                      # 휜 송곳니
        t = i / 12
        cx, cy = 4 + 8 * t + 2 * math.sin(t * math.pi), 2 + 11 * t
        r = 2.6 * (1 - t) + 0.6
        s.paint(Sprite.ellipse(cx, cy, r, r * 0.9), BONE, "sphere", edge=False, lo=1, hi=4)
    s.paint(Sprite.ellipse(4.2, 2.6, 3.2, 2.2), CRIMSON, "sphere", lo=1, hi=4)                                 # 뿌리 살점
    s.dot(3, 2, CRIMSON[4]); s.dot(13, 14, BONE[1]); s.dot(6, 6, BONE[4]); s.dot(7, 8, BONE[4])
@art
def elder_scale(s):
    sc = Sprite.ellipse(8, 8.6, 6.2, 6.4) - Sprite.rect(0, 0, 15, 2)
    s.paint(sc, SEA, "sphere", lo=1, hi=4)
    for i, y in enumerate(range(5, 14, 2)):                                                    # 무지갯빛 성장선 (위로 볼록)
        half = 2 + i
        for x in range(8 - half, 8 + half + 1):
            yy = y + int(round(abs(x - 8) * 0.35))
            if (x, yy) in sc: s.dot(x, yy, H("b890e0") if i % 2 else H("7ad8c8"))
    s.dot(5, 4, H("e0fff8")); s.dot(6, 4, H("e0fff8"))
@art
def mother_sac(s):
    sac = Sprite.ellipse(8, 9, 6.2, 5.8); s.paint(sac, R("4a2a2a", "7a4a44", "a87064", "c8968a", "e8c0b4"), "sphere", lo=1, hi=4)
    for (x, y, r) in [(5, 9, 1.3), (7, 12, 1.1), (9, 7, 1.0), (11, 11, 1.4), (10, 13, 0.9), (6, 6, 0.8)]:    # 안에 비치는 알 (흩어짐)
        s.paint(Sprite.ellipse(x + .5, y + .5, r, r), CRIMSON, "sphere", edge=False, lo=2, hi=3)
    s.dot(11, 10, GLOW[3])
    for (x, y) in [(4, 12), (12, 7), (7, 10)]: s.dot(x, y, R("4a2a2a", "7a4a44", "a87064", "c8968a", "e8c0b4")[1])   # 핏줄
    s.put({(8, 2), (8, 3), (7, 1), (9, 1)}, FLESH[2])
    s.dot(4, 6, H("f8e0d8")); s.dot(5, 5, H("f8e0d8"))

KO = {"pulsing_heartstone": ("맥동하는 심장석", ["+ 최대 체력 +6 (하트 3칸)", "- 배가 빨리 고파짐", "감염체 몸속에서 굳은 심장. 아직도 뛴다."]),
      "spore_crystal": ("포자 결정", ["+ 독 · 허기 효과에 걸리지 않음", "- 최대 체력 -2", "포자가 굳어 생긴 결정. 몸속 독을 빨아들인다."]),
      "tendril_knot": ("촉수 매듭", ["+ 공격력 +20%", "- 방어력 -2", "스스로 꼬인 촉수. 쥐면 손이 근질거린다."]),
      "watcher_eye": ("감시자의 눈", ["+ 어둠 속에서도 보임 (야간 투시)", "+ 20칸 안의 감염체가 빛나 보임", "- 정신력이 조금씩 줄어듦", "감기지 않는 눈. 늘 무언가를 보고 있다."]),
      "blood_amber": ("핏빛 호박", ["+ 출혈로 잃는 체력 절반 (피가 빨리 굳음)", "+ 체력이 30% 아래가 되면 저항 II 5초 (1분에 한 번)", "- 최대 체력 -2", "피가 갇힌 호박. 상처 위에서 따뜻해진다."]),
      "bone_quill": ("뼈 깃털", ["+ 낙하 피해 -60% · 안전 낙하 +3칸", "+ 점프 조금 높아짐", "- 방어력 -1", "날지 못하는 것의 깃털."]),
      "resonant_shard": ("공명 파편", ["+ 이동 속도 +12%", "- 정신력이 조금씩 줄어듦", "공명핵의 조각. 귀에서 웅웅 소리가 난다."]),
      "lucky_charm": ("행운의 부적", ["+ 행운 +1.5 (상자 · 낚시 보상)", "누군가의 소원이 담긴 작은 주머니."]),
      "dog_tags": ("전우의 군번줄", ["+ 방어력 +1", "+ 정신력이 천천히 회복", "이름이 닳아 읽을 수 없다."]),
      "tactical_gloves": ("전술 장갑", ["+ 공격 속도 +8%", "+ 블록 캐는 속도 +15%"]),
      "knee_pads": ("무릎 보호대", ["+ 안전 낙하 +2칸", "+ 웅크려 걷기 빨라짐"]),
      "running_insoles": ("러닝 깔창", ["+ 이동 속도 +5%"]),
      "grafvitnir_fang": ("그라프비트니르의 송곳니", ["+ 공격력 +3", "+ 공격 속도 +10%", "땅속의 거대 기생체를 쓰러뜨린 증거."]),
      "elder_scale": ("심해 장로의 비늘", ["+ 물속 숨 오래 참기", "+ 물속 이동 · 캐기 빨라짐", "+ 방어력 +2", "깊은 바다의 빛을 머금은 비늘."]),
      "mother_sac": ("군체 어미의 알주머니", ["+ 최대 체력 +4 · 체력이 계속 재생", "- 정신력이 줄어듦", "아직 무언가가 꿈틀거린다."])}
EN = {"pulsing_heartstone": ("Pulsing Heartstone", ["+ Max health +6", "- You get hungry faster", "A heart hardened inside an infected. It still beats."]),
      "spore_crystal": ("Spore Crystal", ["+ Immune to poison and hunger effects", "- Max health -2", "Crystallized spores that drink poison."]),
      "tendril_knot": ("Tendril Knot", ["+ Attack damage +20%", "- Armor -2", "A tendril that tied itself."]),
      "watcher_eye": ("Watcher's Eye", ["+ Night vision", "+ Infected within 20 blocks glow", "- Slowly drains sanity", "An eye that never closes."]),
      "blood_amber": ("Blood Amber", ["+ Bleeding drains half as much", "+ Resistance II for 5s when below 30% health (once a minute)", "- Max health -2", "Amber with blood trapped inside."]),
      "bone_quill": ("Bone Quill", ["+ Fall damage -60%, safe fall +3", "+ Slightly higher jumps", "- Armor -1", "A feather from something that never flew."]),
      "resonant_shard": ("Resonant Shard", ["+ Movement speed +12%", "- Slowly drains sanity", "A piece of a resonance core. It hums."]),
      "lucky_charm": ("Lucky Charm", ["+ Luck +1.5 (loot, fishing)", "A small pouch holding someone's wish."]),
      "dog_tags": ("Comrade's Dog Tags", ["+ Armor +1", "+ Slowly restores sanity", "The name is worn away."]),
      "tactical_gloves": ("Tactical Gloves", ["+ Attack speed +8%", "+ Mining speed +15%"]),
      "knee_pads": ("Knee Pads", ["+ Safe fall +2", "+ Faster sneaking"]),
      "running_insoles": ("Running Insoles", ["+ Movement speed +5%"]),
      "grafvitnir_fang": ("Grafvitnir's Fang", ["+ Attack damage +3", "+ Attack speed +10%", "Proof of felling the giant burrowing parasite."]),
      "elder_scale": ("Abyssal Elder Scale", ["+ Hold breath longer", "+ Faster underwater movement and mining", "+ Armor +2", "A scale holding the light of the deep."]),
      "mother_sac": ("Colony Mother's Egg Sac", ["+ Max health +4, constant regeneration", "- Drains sanity", "Something inside still squirms."])}
GUI_KO = {"tooltip.encroach.artifact.kind.anomaly": "변이 유물 — 강하지만 부작용이 있음", "tooltip.encroach.artifact.kind.real": "현실 장비",
          "tooltip.encroach.artifact.kind.boss": "보스 유물", "tooltip.encroach.artifact.slot": "Curios '아티팩트' 칸에 넣으면 적용 (3칸)",
          "tooltip.encroach.artifact.offhand": "왼손에 들면 적용", "curios.identifier.artifact": "아티팩트", "curios.modifiers.artifact": "아티팩트 칸에 있을 때:"}
GUI_EN = {"tooltip.encroach.artifact.kind.anomaly": "Anomaly — strong, with side effects", "tooltip.encroach.artifact.kind.real": "Field gear",
          "tooltip.encroach.artifact.kind.boss": "Boss relic", "tooltip.encroach.artifact.slot": "Works in a Curios 'Artifact' slot (3 slots)",
          "tooltip.encroach.artifact.offhand": "Works while held in the off hand", "curios.identifier.artifact": "Artifact", "curios.modifiers.artifact": "When in artifact slot:"}

ANOM = ["pulsing_heartstone", "spore_crystal", "tendril_knot", "watcher_eye", "blood_amber", "bone_quill"]
REAL = ["lucky_charm", "dog_tags", "tactical_gloves", "knee_pads", "running_insoles"]

def slot_icon():
    """Curios 빈 칸 그림: 흐린 다이아몬드 결정 윤곽"""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for (x, y) in Sprite.poly([(8, 2), (13, 7), (8, 14), (3, 7)]):
        edge = any((x + dx, y + dy) not in Sprite.poly([(8, 2), (13, 7), (8, 14), (3, 7)]) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if edge: im.putpixel((x, y), (60, 60, 60, 150))
    for y in range(5, 11): im.putpixel((8, y), (60, 60, 60, 90))
    im.save(f"{RES}/assets/encroach/textures/slot/empty_artifact_slot.png")

if __name__ == "__main__":
    names = list(A)
    for n in names:
        sp = Sprite(); A[n](sp); sp.image().save(f"{OUT}/{n}.png")
        w(f"{RES}/assets/encroach/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}})
    slot_icon()
    # Curios: 아티팩트 칸 3개 + 태그
    w(f"{RES}/data/encroach/curios/slots/artifact.json", {"order": 130, "size": 3, "icon": "encroach:slot/empty_artifact_slot", "validators": ["curios:tag"]})
    p = f"{RES}/data/encroach/curios/entities/player_slots.json"; j = json.load(open(p))
    if "artifact" not in j["slots"]: j["slots"].append("artifact")
    w(p, j)
    w(f"{RES}/data/curios/tags/item/artifact.json", {"replace": False, "values": [f"encroach:{n}" for n in names]})
    # 언어
    for f, D, G in (("ko_kr.json", KO, GUI_KO), ("en_us.json", EN, GUI_EN)):
        p = f"{RES}/assets/encroach/lang/{f}"
        j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
        for k in [k for k in j if k.startswith("item.encroach.") and ".tip." in k and k.split(".")[2] in D]: del j[k]
        for n, (name, tips) in D.items():
            j[f"item.encroach.{n}"] = name
            for i, t in enumerate(tips): j[f"item.encroach.{n}.tip.{i}"] = t
        j.update(G)
        json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    # 상자: 연구소 = 변이 유물, 도시·보급 = 현실 장비 (따로 한 풀, 다시 돌려도 같은 결과)
    E = lambda n, wt: {"type": "minecraft:item", "name": "encroach:" + n, "weight": wt}
    POOLS = {"arche_lab": (0.25, [E(n, 3) for n in ANOM] + [E("lucky_charm", 2)]),
             "acr_supply": (0.2, [E("dog_tags", 4), E("tactical_gloves", 4), E("knee_pads", 4), E("running_insoles", 2)]),
             "state_shelter": (0.08, [E("dog_tags", 3), E("knee_pads", 3), E("tactical_gloves", 2)]),
             "city_house": (0.05, [E("lucky_charm", 4), E("running_insoles", 3), E("knee_pads", 2)]),
             "city_apartment": (0.05, [E("lucky_charm", 4), E("running_insoles", 3), E("knee_pads", 2)]),
             "city_office": (0.05, [E("lucky_charm", 3), E("running_insoles", 3)]),
             "city_warehouse": (0.07, [E("tactical_gloves", 4), E("knee_pads", 4), E("running_insoles", 2)]),
             "city_government": (0.06, [E("dog_tags", 3), E("lucky_charm", 2)])}
    ARTN = {"encroach:" + n for n in names}
    for f in sorted(glob.glob(f"{RES}/data/encroach/loot_table/chests/*.json")):
        name = os.path.basename(f)[:-5]
        j = json.load(open(f))
        j["pools"] = [p for p in j["pools"] if not all(en.get("name") in ARTN for en in p["entries"])]
        if name in POOLS:
            ch, ents = POOLS[name]
            j["pools"].append({"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": ch}], "entries": ents})
        json.dump(j, open(f, "w"), indent=2)
    # 미리보기 (10배)
    Z, cols = 8, 5
    sheet = Image.new("RGBA", (cols * (16 * Z + 10) + 10, ((len(names) + cols - 1) // cols) * (16 * Z + 10) + 10), (139, 139, 139, 255))
    for i, n in enumerate(names):
        im = Image.open(f"{OUT}/{n}.png").resize((16 * Z, 16 * Z), Image.NEAREST)
        sheet.paste(im, (10 + (i % cols) * (16 * Z + 10), 10 + (i // cols) * (16 * Z + 10)), im)
    sheet.save("/tmp/artifacts.png")
    print(len(names), "artifacts")

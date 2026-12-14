"""보급 이벤트 모델 (12/9 · 63) — 보급 상자 4등급 (닫힘 · 열림) · 신호 연막통. 낙하산은 둥근 모양이라 렌더러(SupplyDropRenderer)가 직접 그림 (무조건 흰색).
모델은 북쪽(-z)이 앞. 실제 군 표식 · 상표 · 글자 없음 (등급은 색 띠 · 무늬로만).
 생필품 = 나무 + 초록 띠 · 의료 = 흰 상자 + 빨간 십자 · 군용 = 국방색 + 진한 띠 · 특수 = 검정 + 빨간 띠"""
import sys, json, os, math
sys.path.insert(0, "/home/claude/encroach/tools/electric")
from blockmodel import BM, RES, render
from models_v2 import mat, then, only, bolts
from cosframe import C, dk, lt
from PIL import Image, ImageDraw, ImageFont

TIERS = [  # 이름, 몸통, 띠, 금속
    ("basic", C("8a6a42"), C("3aa04a"), C("6a6e72")),
    ("medical", C("e6e4dc"), C("d83a3a"), C("9aa0a6")),
    ("military", C("5a6a3a"), C("3a4428"), C("4a4e44")),
    ("special", C("2a2c30"), C("c82a2a"), C("5a5e64")),
]
CHUTE = {"white": C("e8e6dc"), "olive": C("6a7a44"), "red": C("c83a3a")}
def chute_of(t): return "white" if t < 2 else "olive" if t == 2 else "red"

def planks(c):
    def p(f, k):
        mat(c, 0.06, vgrad=0.08)(f, k)
        for y in range(0, f.h, 6): f.row(y, dk(c, 0.22))
        for y in range(3, f.h, 6):
            for x in range((y * 7) % 11, f.w, 13): f.px(x, y, dk(c, 0.15))
    return p

def crate(tier, opened):
    name, body, band, metal = TIERS[tier]
    b = BM(f"supply_crate_{name}" + ("_open" if opened else ""), 128, folder="supply")
    skin = planks(body) if tier == 0 else then(mat(body, 0.035, vgrad=0.12, grime=0.06), lambda f, k: None)
    def side(f, k):
        skin(f, k)
        if tier == 1 and k in ("north", "south", "east", "west"):                       # 빨간 십자 (의료 — 글자 없음)
            cx, cy, s = f.w // 2, f.h // 2, max(2, f.h // 6)
            f.rect(cx - s * 2, cy - s // 2 - 1, s * 4, s + 2, band); f.rect(cx - s // 2 - 1, cy - s * 2, s + 2, s * 4, band)
        if tier == 3 and k in ("north", "south"):                                        # 특수: 노랑 · 검정 빗금 테두리 아래
            for x in range(0, f.w, 6): f.rect(x, f.h - 4, 3, 3, C("e8c020"))
    b.el((1, 0, 2), (15, 11, 14), side)                                                   # 몸통
    if tier != 1: b.el((0.8, 4.5, 1.8), (15.2, 6.5, 14.2), mat(band, 0.03), faces=("north", "south", "east", "west"))   # 등급 띠
    for x in (0.6, 13.6):                                                                 # 금속 모서리 (앞 · 뒤)
        for z in (1.6, 12.6):
            b.el((x, 0, z), (x + 1.8, 11.2, z + 1.8), then(mat(metal, 0.03), bolts(C("c8ccd0"), 1)))
    b.el((0.6, 0, 1.6), (15.4, 0.8, 14.4), mat(dk(metal, 0.2)))                          # 바닥 받침
    for x in (3.5, 11.5):                                                                 # 앞 걸쇠
        b.el((x - 0.8, 8.5, 1.4), (x + 0.8, 11.6, 2.0), mat(C("b8bec4"), 0.02))
    for zc in (8,):                                                                       # 옆 손잡이
        b.el((0.2, 7, zc - 2), (1.0, 8, zc + 2), mat(dk(metal, 0.3))); b.el((15.0, 7, zc - 2), (15.8, 8, zc + 2), mat(dk(metal, 0.3)))
    lid = then(skin, only(("up",), lambda f, k: (f.rect(2, f.h // 2 - 1, f.w - 4, 2, band) if tier != 1 else (f.rect(f.w // 2 - 6, f.h // 2 - 2, 12, 4, band), f.rect(f.w // 2 - 2, f.h // 2 - 6, 4, 12, band)))))
    if opened:
        b.el((0.8, 11, 1.8), (15.2, 12.6, 14.2), lid, rot=((8, 11, 14.2), "x", 22.5))     # 뚜껑 열림 (뒤 경첩)
        def inside(f, k):
            f.fill(dk(body, 0.45))
            for x in range(1, f.w - 1, 5): f.rect(x, 1, 3, f.h - 2, C("8a7a58"))         # 안쪽 상자 · 짐
        b.el((1.6, 10.4, 2.6), (14.4, 10.6, 13.4), inside, faces=("up",))
    else:
        b.el((0.8, 11, 1.8), (15.2, 12.6, 14.2), lid)
    ch = CHUTE["white"]                                                                   # 옆에 내려앉은 낙하산 천 (낙하산은 무조건 흰색 · 12/9)
    def cloth(f, k):
        mat(ch, 0.05, vgrad=0.15)(f, k)
        for x in range(0, f.w, 7): f.col(x, dk(ch, 0.18))
    b.el((10.5, 0, -0.6), (16, 1.2, 4.5), cloth)
    b.el((12.5, 1.2, 0.4), (16, 2.2, 3.2), cloth)
    b.el((-0.0, 0, 13.4), (4.5, 0.8, 16), cloth)
    b.particle = None
    return b

def parachute(color):
    """공중에서 상자 위에 붙는 낙하산 (따로 불러 그리는 모델 · 줄은 렌더러가 그림): 둥근 지붕 3층 + 테두리 띠"""
    b = BM(f"supply_parachute_{color}", 256, folder="supply"); b.cutout = True
    c = CHUTE[color]
    c2 = lt(c, 0.18) if color != "white" else C("c8463c")                    # 흰 낙하산은 빨강 · 흰 줄무늬 조각
    def canopy(f, k):
        mat(c, 0.03, vgrad=0.15)(f, k)
        if k in ("up", "down"):                                                 # 가운데에서 퍼지는 조각 (번갈아 두 색)
            cx, cy = f.w / 2, f.h / 2
            for y in range(f.h):
                for x in range(f.w):
                    a = math.atan2(y + .5 - cy, x + .5 - cx)
                    if int((a + math.pi) / (math.pi / 6)) % 2: f.px(x, y, c2)
        else:
            for x in range(0, f.w):
                if (x // 6) % 2: f.col(x, c2)
    b.el((-14, 24, -14), (30, 26, 30), canopy)
    b.el((-10, 26, -10), (26, 28.5, 26), canopy)
    b.el((-4, 28.5, -4), (20, 30.5, 20), canopy)
    b.el((2, 30.5, 2), (14, 31.5, 14), canopy)
    b.el((-14.4, 23.4, -14.4), (30.4, 24, 30.4), mat(dk(c, 0.3)), faces=("north", "south", "east", "west", "down"))   # 테두리
    return b

def flare():
    """신호 연막통: 땅에 꽂힌 빨간 원통 + 위 불꽃 (켜짐 = 빛남)"""
    b = BM("supply_flare", 64, folder="supply")
    b.el((6.5, 0, 6.5), (9.5, 7, 9.5), then(mat(C("c82a2a"), 0.04, vgrad=0.2), only(("north", "south", "east", "west"), lambda f, k: f.rect(0, 2, f.w, 1, C("e8e6dc")))))
    b.el((6.8, 7, 6.8), (9.2, 8, 9.2), mat(C("3a3c40")))
    b.el((7.2, 8, 7.2), (8.8, 10, 8.8), mat(C("ffd070")), glow=True)
    b.el((7.5, 10, 7.5), (8.5, 11.5, 8.5), mat(C("ff6a3a")), glow=True)
    return b

def wjson(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w", encoding="utf-8"), indent=2)

if __name__ == "__main__":
    built = {}
    for t in range(4):
        for o in (False, True):
            b = crate(t, o); b.save(); built[b.name] = b
    b = flare(); b.save(); built[b.name] = b
    Y = {"north": 0, "east": 90, "south": 180, "west": 270}
    v = {}
    for f, y in Y.items():
        for t in range(4):
            for o in ("false", "true"):
                d = {"model": f"encroach:block/supply/supply_crate_{TIERS[t][0]}" + ("_open" if o == "true" else "")}
                if y: d["y"] = y
                v[f"facing={f},open={o},tier={t}"] = d
    import glob as _g, os as _o                                       # 이름 겹침 막기 (12/9 · 65): 다른 곳에서 같은 블록 이름을 쓰면 멈춤
    _src = "".join(open(f, encoding="utf-8").read() for f in _g.glob(_o.path.join(_o.path.dirname(__file__), "../../src/main/java/**/*.java"), recursive=True) if "/supply/" not in f.replace("\\", "/"))
    for _n in ("airdrop_crate", "airdrop_flare"):
        if f'"{_n}"' in _src: raise SystemExit("이미 쓰는 블록 이름: " + _n)
    wjson(f"{RES}/blockstates/airdrop_crate.json", {"variants": v})
    wjson(f"{RES}/blockstates/airdrop_flare.json", {"variants": {"": {"model": "encroach:block/supply/supply_flare"}}})
    # 미리보기
    font = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 22, index=1)
    names = [("생필품", "supply_crate_basic"), ("의료", "supply_crate_medical"), ("군용", "supply_crate_military"), ("특수", "supply_crate_special"),
             ("생필품 (열림)", "supply_crate_basic_open"), ("의료 (열림)", "supply_crate_medical_open"), ("군용 (열림)", "supply_crate_military_open"), ("특수 (열림)", "supply_crate_special_open")]
    cw, chh = 300, 300
    sheet = Image.new("RGB", (cw * 4 + 20, chh * 3 + 70), (48, 52, 58)); d = ImageDraw.Draw(sheet)
    d.text((14, 12), "업데이트 63 · 보급 상자 4등급 · 낙하산 · 신호 연막통", font=font, fill=(255, 230, 150))
    for i, (lab, n) in enumerate(names):
        x0, y0 = 10 + (i % 4) * cw, 50 + (i // 4) * chh
        d.rectangle([x0, y0, x0 + cw - 10, y0 + chh - 10], fill=(66, 72, 80))
        bb = built[n]; img = render([({"elements": bb.els, "textures": bb.ext}, bb.T.img(), (0, 0, 0))], S=8, W=34, H=32)
        sheet.paste(img, (x0 + (cw - 10 - img.width) // 2, y0 + 6), img); d.text((x0 + 10, y0 + chh - 44), lab, font=font, fill=(255, 255, 255))
    for i, (lab, parts) in enumerate([("신호 연막통", ["supply_flare"])]):
        x0, y0 = 10 + i * cw, 50 + 2 * chh
        d.rectangle([x0, y0, x0 + cw - 10, y0 + chh - 10], fill=(66, 72, 80))
        ms = []
        for j, n in enumerate(parts):
            bb = built[n]; ms.append(({"elements": bb.els, "textures": bb.ext}, bb.T.img(), (0, (16 if j else 0) - 14, 0)))
        img = render(ms, S=4 if len(parts) > 1 else 8, W=70 if len(parts) > 1 else 34, H=70 if len(parts) > 1 else 32)
        sheet.paste(img, (x0 + (cw - 10 - img.width) // 2, y0 + 4), img); d.text((x0 + 10, y0 + chh - 44), lab, font=font, fill=(255, 255, 255))
    sheet.save("/tmp/supply_models.png")
    print(len(built), "models")

"""7차 오브젝트 (v3): 편의점 실내 (참고: 한국 편의점 — 상표·로고·실제 상품 디자인 없음, 전부 오리지날).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 벽에 붙는 물건은 뒤가 z=16."""
import random
from PIL import ImageDraw
from core import Box, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot
from specs2 import text

MATS.update({
    "store_white": solid((236, 238, 236), 2, 0.9, 0.02),
    "store_dark": solid((44, 46, 50), 2, 0.88, 0.02),
    "lime_top": solid((176, 214, 66), 3, 0.9, 0.02),
    "basket_blue": solid((40, 70, 170), 3, 0.9, 0.0),
    "cabinet_beige": solid((214, 204, 178), 3, 0.88, 0.03),
    "cooler_frame": solid((70, 74, 80), 3, 0.82, 0.02, brushed=True),
    "inner_lit": solid((228, 236, 240), 1, 0.95, 0.0),
    "awning_teal": solid((120, 200, 196), 3, 0.9, 0.02),
})
MATS["store_glass"] = glass_fn((205, 230, 236), 60)
PACK = [(200, 50, 44), (232, 190, 48), (48, 96, 190), (60, 150, 80), (232, 120, 40), (130, 70, 160), (240, 240, 232), (150, 96, 56), (220, 90, 140), (40, 160, 170)]
for i, c in enumerate(PACK):
    MATS[f"pack{i}"] = solid(c, 6, 0.88, 0.02)
BOTTLE = [(60, 30, 24), (240, 150, 40), (90, 180, 80), (150, 200, 230), (236, 236, 228), (200, 50, 60), (240, 220, 90)]
for i, c in enumerate(BOTTLE):
    MATS[f"bottle{i}"] = solid(c, 4, 0.95, 0.0)


def label(img, w, h, b):
    """포장 앞면: 가운데 흰 띠 + 작은 무늬 (상표 없음)"""
    W, H = w / D, h / D
    if W < 1 or H < 1.5: return
    rect(img, 0, H * 0.35, W, H * 0.62, (250, 250, 244, 210))
    if W >= 2: rect(img, W * 0.3, H * 0.42, W * 0.7, H * 0.55, (0, 0, 0, 90))


def products(x0, x1, y, z0, z1, seed, hmin=3.0, hmax=7.5):
    """선반 위 상품 줄: 폭·높이 제각각인 포장 상자들 (같은 품목끼리 2~3개 묶음)"""
    r = random.Random(seed)
    out, x = [], x0 + 0.2
    while x < x1 - 1.2:
        w = r.choice([1.6, 2.0, 2.4, 3.0])
        h = r.uniform(hmin, hmax)
        m = f"pack{r.randrange(len(PACK))}"
        n = r.choice([1, 2, 2, 3])
        for _ in range(n):
            if x + w > x1 - 0.2: break
            out.append(Box((x, y, z0), (x + w - 0.15, y + h, z1), m, decal={"north": label, "south": label}))
            x += w
        x += 0.25
    return out


# ------------------------------------------------------------------ 1. 음료 냉장 쇼케이스 (유리문, 3칸 높이)
def cooler_header(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (238, 242, 244, 255)); rect(img, 0, H * 0.6, W, H, (60, 140, 210, 255))
def cooler_back(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (236, 242, 246, 255))
def _cooler():
    bx = [Box((0, 0, 1), (16, 3, 16), "store_dark"),
          Box((0, 3, 2), (1, 45, 16), "cooler_frame"), Box((15, 3, 2), (16, 45, 16), "cooler_frame"),
          Box((0, 45, 1), (16, 48, 16), "store_white", decal={"north": cooler_header}, glow=True),
          Box((1, 3, 14.5), (15, 45, 15.5), "inner_lit", decal={"north": cooler_back}, glow=True)]
    r = random.Random(71)
    for k, y in enumerate([3, 13.5, 24, 34.5]):
        bx.append(Box((1, y, 3), (15, y + 0.6, 14.5), "chrome"))
        x = 1.6
        while x < 14:
            m = f"bottle{r.randrange(len(BOTTLE))}"
            hb = r.choice([6.5, 7.5, 8.5])
            for zz in (4, 8):
                bx.append(Box((x, y + 0.6, zz), (x + 1.6, y + 0.6 + hb, zz + 1.8), m))
                bx.append(Box((x + 0.5, y + 0.6 + hb, zz + 0.5), (x + 1.1, y + 1.4 + hb, zz + 1.3), "white"))
            x += 2.1
    bx += [Box((1, 3, 1.4), (15, 45, 2), "store_glass", order=9),
           Box((0.6, 3, 1.2), (1.4, 45, 2.2), "cooler_frame"), Box((14.6, 3, 1.2), (15.4, 45, 2.2), "cooler_frame"),
           Box((13, 16, 0.4), (13.8, 32, 1.2), "chrome")]
    return bx
COOLER = _cooler()


# ------------------------------------------------------------------ 2. 벽 진열대 (과자·라면, 3칸 높이)
def shelf_header(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (232, 72, 60, 255)); hline(img, H * 0.5, (255, 255, 255, 120))
def _wall_shelf():
    bx = [Box((0, 0, 14), (16, 44, 16), "store_white"), Box((0, 0, 4), (16, 4, 16), "store_dark"),
          Box((0, 44, 11), (16, 48, 16), "store_white", decal={"north": shelf_header}, glow=True)]
    for k, y in enumerate([4, 14, 24, 34]):
        if k: bx.append(Box((0, y - 0.8, 4), (16, y, 14), "store_white"))
        bx.append(Box((0, y - 2.2, 3.6), (16, y - 0.8, 4.2), "chrome") if k else Box((0, 2.5, 3.6), (16, 4, 4.2), "chrome"))
        bx += products(0, 16, y, 5, 13.5, 100 + k, 4, 8.5)
    return bx
WALL_SHELF = _wall_shelf()


# ------------------------------------------------------------------ 3. 아일랜드 곤돌라 (양면 진열대, 2칸 높이)
def _gondola():
    bx = [Box((0, 0, 1), (16, 3, 15), "store_dark"), Box((0, 3, 7.2), (16, 27, 8.8), "store_white"),
          Box((0, 27, 6.8), (16, 28.5, 9.2), "store_white")]
    for k, y in enumerate([3, 11.5, 19.5]):
        if k:
            bx.append(Box((0, y - 0.7, 1), (16, y, 7.2), "store_white")); bx.append(Box((0, y - 0.7, 8.8), (16, y, 15), "store_white"))
        bx.append(Box((0, y - 1.6, 0.6), (16, y - 0.4, 1.0), "chrome")); bx.append(Box((0, y - 1.6, 15), (16, y - 0.4, 15.4), "chrome"))
        hh = 7.5 if k < 2 else 7
        bx += products(0, 16, y, 1.5, 6.8, 200 + k, 3.5, hh)
        bx += products(0, 16, y, 9.2, 14.5, 300 + k, 3.5, hh)
    return bx
GONDOLA = _gondola()


# ------------------------------------------------------------------ 4. 곤돌라 끝 매대 (1+1 행사, 2칸 높이)
def promo(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (240, 60, 50, 255)); text(img, "1+1", W / 2, H / 2, 1, (255, 240, 120, 255))
def _end_cap():
    bx = [Box((1, 0, 0), (15, 3, 16), "store_dark"), Box((1, 3, 14), (15, 27, 16), "store_white"),
          Box((2, 27, 13.5), (14, 31, 15), "store_white", decal={"north": promo, "south": promo}, glow=True)]
    for k, y in enumerate([3, 11.5, 19.5]):
        if k: bx.append(Box((1, y - 0.7, 3), (15, y, 14), "store_white"))
        bx += products(1, 15, y, 4, 13.5, 400 + k, 4, 7.5)
    return bx
END_CAP = _end_cap()


# ------------------------------------------------------------------ 5. 오픈 냉장 진열대 (샌드위치·디저트, 줄무늬 차양)
def awning(img, w, h, b):
    W = w / D
    for k in range(0, int(W) + 2, 3): rect(img, k, 0, k + 1.5, h / D, (250, 250, 246, 255))
def _open_case():
    bx = [Box((0, 0, 3), (16, 10, 16), "store_dark"), Box((0, 10, 13.5), (16, 28, 16), "inner_lit", glow=True),
          Box((0, 10, 3), (0.8, 28, 13.5), "store_glass", order=9), Box((15.2, 10, 3), (16, 28, 13.5), "store_glass", order=9),
          Box((0, 28, 1), (16, 30, 16), "awning_teal", decal={"north": awning, "up": awning}),
          Box((0, 10, 3), (16, 10.6, 13.5), "chrome")]
    r = random.Random(77)
    for k, y in enumerate([10.6, 16, 21.5]):
        z0 = 4 + k * 2.5
        if k: bx.append(Box((0.8, y - 0.5, z0), (15.2, y, 13.5), "chrome"))
        x = 1.2
        while x < 14:
            m = r.choice(["store_white", "pack6", "pack1", "pack8", "pack7"])
            bx.append(Box((x, y, z0 + 0.5), (x + 2.6, y + r.choice([2.2, 3, 3.6]), z0 + 3.5), m, decal={"north": label}))
            x += 3.0
    return bx
OPEN_CASE = _open_case()


# ------------------------------------------------------------------ 6. 아이스크림 냉동고 (2칸 폭, 유리 미닫이 뚜껑)
def snow(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (240, 244, 248, 255)); rect(img, 0, H * 0.25, W, H * 0.75, (40, 90, 170, 255))
    d = ImageDraw.Draw(img)
    for cx in (W * 0.25, W * 0.75):
        x, y, r = P(cx), P(H / 2), P(H * 0.22)
        for a in range(3):
            import math
            t = math.radians(a * 60)
            d.line((x - r * math.cos(t), y - r * math.sin(t), x + r * math.cos(t), y + r * math.sin(t)), fill=(255, 255, 255, 255), width=1)
def tubs(img, w, h, b):
    W, H = w / D, h / D
    r = random.Random(81)
    for i in range(int(W / 2.2)):
        for j in range(int(H / 2.2)):
            c = PACK[r.randrange(len(PACK))]
            rect(img, i * 2.2 + 0.2, j * 2.2 + 0.2, i * 2.2 + 2.0, j * 2.2 + 2.0, c + (255,))
FREEZER = [Box((0, 0, 2), (32, 12, 15), "store_white", decal={"north": snow, "south": snow}),
           Box((1, 9.5, 3), (31, 10, 14), "store_white", decal={"up": tubs}),
           Box((0, 12, 2), (32, 13, 15), "chrome"),
           Box((1, 12.2, 2.8), (31, 12.8, 14.2), "store_glass", order=9),
           Box((15.6, 12.8, 2.5), (16.4, 13.4, 14.5), "chrome")]


# ------------------------------------------------------------------ 7. 계산대 (포스 단말기·카드 단말기·영수증)
def drawers(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0.6, 1, W - 0.6, H - 1, None, (0, 0, 0, 50)); hline(img, H * 0.5, (0, 0, 0, 50))
def pos_screen(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (20, 24, 30, 255)); rect(img, 0.6, 0.6, W - 0.6, H * 0.4, (70, 150, 220, 255))
    for k in range(3): rect(img, 0.6 + k * W / 3, H * 0.55, W / 3 - 0.2 + k * W / 3, H * 0.9, (200, 210, 220, 255))
POS_COUNTER = [Box((0, 0, 1), (16, 14, 16), "store_white", decal={"north": drawers}),
               Box((0, 14, 0), (16, 15.5, 16), "lime_top"),
               Box((5, 15.5, 9), (12, 17, 14), "store_dark"), Box((6, 17, 10.5), (11, 23, 11.5), "store_dark", decal={"south": pos_screen}, glow={"south"}),
               Box((3, 15.5, 2), (6, 16.5, 5.5), "store_dark"), Box((3.4, 16.5, 3), (5.6, 17.5, 4.6), "black", decal={"up": lambda i, w, h, b: rect(i, 0.2, 0.2, w / D - 0.2, h / D * 0.5, (120, 200, 120, 255))}),
               Box((12.5, 15.5, 3), (14.5, 17, 6), "store_white")]
COUNTER = [Box((0, 0, 1), (16, 14, 16), "store_white", decal={"north": drawers}), Box((0, 14, 0), (16, 15.5, 16), "lime_top"),
           Box((2, 15.5, 2), (6, 16.2, 6), "store_white"), Box((10, 15.5, 9), (14, 18, 13), "basket_blue")]


# ------------------------------------------------------------------ 8. 담배 진열장 (계산대 뒤 벽, 2칸 높이)
def packs(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (24, 26, 30, 255))
    r = random.Random(91)
    rows = 4
    for j in range(rows):
        y = 1 + j * (H - 2) / rows
        x = 0.6
        while x < W - 1.2:
            c = r.choice([(230, 230, 226), (60, 90, 160), (200, 60, 50), (60, 140, 90), (220, 200, 120), (90, 90, 96)])
            rect(img, x, y, x + 1.3, y + (H - 2) / rows - 0.6, c + (255,))
            x += 1.6
def lit_band(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (40, 120, 200, 255)); rect(img, 0, H * 0.4, W, H * 0.6, (240, 240, 244, 255))
CIG_CABINET = [Box((0, 0, 5), (16, 14, 16), "cabinet_beige", decal={"north": drawers}), Box((0, 14, 5), (16, 15, 16), "lime_top"),
               Box((0, 15, 11), (16, 29, 16), "store_dark", decal={"north": packs}, glow={"north"}),
               Box((0, 15, 10.4), (16, 29, 11), "store_glass", order=9),
               Box((0, 29, 9), (16, 32, 16), "store_white", decal={"north": lit_band}, glow={"north"})]


# ------------------------------------------------------------------ 9. 간편식 코너 (전자레인지 두 대, 2칸 높이)
def mw_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (190, 194, 198, 255)); rect(img, 0.6, 0.6, W * 0.68, H - 0.6, (30, 32, 36, 255))
    rect(img, W * 0.74, 1, W - 0.6, H * 0.4, (20, 40, 30, 255)); text(img, "8", W * 0.86, H * 0.22, 1, (90, 230, 120, 255))
    for k in range(3): rect(img, W * 0.74, H * 0.5 + k * 1.2, W - 0.6, H * 0.5 + k * 1.2 + 0.8, (120, 124, 128, 255))
MICROWAVE = [Box((0, 0, 1), (16, 14, 16), "store_white", decal={"north": drawers}), Box((0, 14, 0), (16, 15.5, 16), "lime_top"),
             Box((1, 15.5, 4), (15, 23, 15), "steel", decal={"north": mw_front}),
             Box((0, 24, 3), (16, 25, 16), "store_white"),
             Box((1, 25, 4), (15, 32, 15), "steel", decal={"north": mw_front})]


# ------------------------------------------------------------------ 10. 온수기 + 컵 (2칸 높이)
def hw_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (236, 238, 240, 255)); rect(img, W * 0.2, H * 0.1, W * 0.8, H * 0.35, (220, 60, 50, 255))
    text(img, "HOT", W / 2, H * 0.22, 1, (255, 255, 255, 255))
HOT_WATER = [Box((0, 0, 1), (16, 14, 16), "store_white", decal={"north": drawers}), Box((0, 14, 0), (16, 15.5, 16), "lime_top"),
             Box((4, 15.5, 6), (12, 29, 15), "store_white", decal={"north": hw_front}),
             Box((7, 19, 5), (9, 20.5, 6), "chrome"), Box((5, 15.5, 4.5), (11, 16, 6), "steel_dark"),
             Box((12.5, 15.5, 5), (15, 22, 7.5), "white"), Box((1, 15.5, 5), (3.5, 21, 7.5), "white")]


# ------------------------------------------------------------------ 11. 장바구니 더미
def _baskets():
    bx = []
    for k in range(4):
        y = k * 2.6
        bx += [Box((2, y, 3), (14, y + 0.6, 13), "basket_blue"),
               Box((2, y + 0.6, 3), (2.6, y + 3.2, 13), "basket_blue"), Box((13.4, y + 0.6, 3), (14, y + 3.2, 13), "basket_blue"),
               Box((2, y + 0.6, 3), (14, y + 3.2, 3.6), "basket_blue"), Box((2, y + 0.6, 12.4), (14, y + 3.2, 13), "basket_blue")]
    bx += [Box((7.4, 10.8, 3), (8.6, 14, 3.6), "black"), Box((7.4, 10.8, 12.4), (8.6, 14, 13), "black"), Box((7.4, 13.4, 3), (8.6, 14, 13), "black")]
    return bx
BASKETS = _baskets()


# ------------------------------------------------------------------ 12. 종이 상자 더미 (창고방·물류창고)
MATS["cardboard_dark"] = solid((150, 112, 70), 6, 0.86, 0.04)
def tape(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.45, 0, W * 0.55, H, (196, 170, 120, 255))
def lbl(img, w, h, b):
    W, H = w / D, h / D
    if W > 4 and H > 3: rect(img, W * 0.15, H * 0.2, W * 0.45, H * 0.5, (236, 234, 226, 255)); hline(img, H * 0.35, (40, 40, 40, 120), W * 0.18, W * 0.42)
CARDBOARD_BOXES = [Box((1, 0, 1), (9, 7, 9), "cardboard", decal={"up": tape, "north": lbl}),
                   Box((8.5, 0, 2), (15, 6, 14), "cardboard_dark", decal={"up": tape}),
                   Box((2, 7, 2), (8, 12, 8), "cardboard", decal={"up": tape, "east": lbl}),
                   Box((1, 0, 9.5), (8, 5, 15), "cardboard", decal={"up": tape})]

ALL7 = [
    ("cardboard_boxes", CARDBOARD_BOXES, (1, 1, 1), "", "종이 상자 더미", "Cardboard Boxes", "facility"),
    ("drink_cooler", COOLER, (1, 3, 1), "minecraft:translucent", "음료 냉장 쇼케이스", "Drink Cooler", "facility"),
    ("snack_wall_shelf", WALL_SHELF, (1, 3, 1), "", "벽 진열대", "Wall Shelf", "facility"),
    ("gondola_shelf", GONDOLA, (1, 2, 1), "", "양면 곤돌라 진열대", "Gondola Shelf", "facility"),
    ("gondola_end", END_CAP, (1, 2, 1), "", "곤돌라 끝 행사 매대", "Promo End Cap", "facility"),
    ("open_case", OPEN_CASE, (1, 2, 1), "minecraft:translucent", "오픈 냉장 진열대", "Open Chiller Case", "facility"),
    ("ice_freezer", FREEZER, (2, 1, 1), "minecraft:translucent", "아이스크림 냉동고", "Ice Cream Freezer", "facility"),
    ("pos_counter", POS_COUNTER, (1, 2, 1), "", "포스 계산대", "POS Counter", "facility"),
    ("store_counter", COUNTER, (1, 2, 1), "", "편의점 카운터", "Store Counter", "facility"),
    ("cigarette_cabinet", CIG_CABINET, (1, 2, 1), "minecraft:translucent", "담배 진열장", "Tobacco Cabinet", "facility"),
    ("microwave_station", MICROWAVE, (1, 2, 1), "", "전자레인지 코너", "Microwave Station", "facility"),
    ("hot_water_station", HOT_WATER, (1, 2, 1), "", "온수기 코너", "Hot Water Station", "facility"),
    ("basket_stack", BASKETS, (1, 1, 1), "", "장바구니 더미", "Basket Stack", "facility"),
]

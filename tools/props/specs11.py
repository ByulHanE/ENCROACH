"""11차 오브젝트 (v3): 화분대 개조(덩굴진 회양목 덤불), 카페 셀프 주문 키오스크, 옷가게 집기(전신 거울·액세서리 회전대·큐브 선반·원형 옷걸이·소품 테이블),
로비 가구(안내 데스크·라운지 의자·낮은 탁자·벽 그림). 전부 오리지날. 단위 1/16, 정면 = 북쪽, 벽걸이는 뒤가 z 16."""
import random, math
from PIL import ImageDraw
from core import Box, D, MATS, solid
from specs import P, rect, hline, vline, dot
from specs8 import tiny, fit, NOBOT, garments, CLOTH

MATS.update({
    "leaf_dark": solid((38, 78, 36), 16, 0.9, 0.0), "leaf_mid": solid((56, 104, 46), 16, 0.9, 0.0), "leaf_light": solid((86, 138, 58), 14, 0.9, 0.0),
    "planter_conc": solid((150, 148, 142), 6, 0.84, 0.05), "mulch": solid((74, 54, 38), 12, 0.9, 0.0),
    "kiosk_white": solid((236, 236, 232), 2, 0.9, 0.04), "mirror": solid((196, 210, 218), 1, 0.97, 0.0),
    "leather_tan": solid((150, 104, 66), 5, 0.86, 0.02), "leather_black": solid((40, 38, 38), 4, 0.86, 0.02),
    "felt_gray": solid((120, 122, 126), 6, 0.88, 0.02), "stone_top": solid((214, 210, 202), 4, 0.86, 0.04),
})


# ================================================================== 화분대 (개조): 낮은 콘크리트 화분 + 꽉 찬 덤불 (흙에서부터 덩어리를 겹쳐 쌓음 — 떠 있지 않게)
def _planter():
    bx = [Box((1, 0, 1), (15, 6.5, 15), "planter_conc", faces=NOBOT()),
          Box((0.6, 6.5, 0.6), (15.4, 7.5, 15.4), "planter_conc", faces=["up", "north", "south", "east", "west", "down"]),
          Box((2, 7, 2), (14, 7.6, 14), "mulch", faces=["up"])]
    r = random.Random(17)
    bx.append(Box((3, 7.4, 3), (13, 12.5, 13), "leaf_mid"))                                   # 덤불 몸통 (흙에 붙음)
    for k in range(14):                                                                     # 겉 덩어리
        a = r.uniform(0, 2 * math.pi); rad = r.uniform(2.5, 4.6)
        cx, cz = 8 + math.cos(a) * rad, 8 + math.sin(a) * rad
        s = r.uniform(3.2, 5.2); y0 = r.uniform(7.4, 10.5); y1 = min(15.6, y0 + r.uniform(3.5, 5.5))
        bx.append(Box((max(1.6, cx - s / 2), y0, max(1.6, cz - s / 2)), (min(14.4, cx + s / 2), y1, min(14.4, cz + s / 2)),
                      r.choice(["leaf_dark", "leaf_mid", "leaf_light"]), rot=r.choice([0, 22.5, -22.5, 45])))
    for k in range(5):                                                                      # 윗머리
        cx, cz = 8 + r.uniform(-2.5, 2.5), 8 + r.uniform(-2.5, 2.5); s = r.uniform(3, 4.5)
        bx.append(Box((cx - s / 2, 11, cz - s / 2), (cx + s / 2, r.uniform(14.5, 16), cz + s / 2), r.choice(["leaf_mid", "leaf_light"]), rot=r.choice([0, 45])))
    return bx
PLANTER_BOX = _planter()


# ================================================================== 셀프 주문 키오스크 (카페 계산대 앞)
def kiosk_screen(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (20, 22, 26, 255))
    rect(img, 0.4, 0.4, W - 0.4, H * 0.16, (90, 60, 40, 255)); tiny(img, "ORDER", W / 2, H * 0.08, (250, 236, 210, 255))
    cols = [(196, 150, 100), (120, 80, 50), (230, 210, 170), (160, 110, 70), (210, 120, 90), (110, 150, 90)]
    for i in range(2):
        for j in range(3):
            x0 = 0.8 + i * (W - 1.6) / 2; y0 = H * 0.2 + j * H * 0.2
            rect(img, x0 + 0.2, y0 + 0.2, x0 + (W - 1.6) / 2 - 0.2, y0 + H * 0.2 - 0.3, (245, 245, 240, 255))
            rect(img, x0 + 0.6, y0 + 0.6, x0 + (W - 1.6) / 2 - 0.6, y0 + H * 0.12, cols[i * 3 + j] + (255,))
    rect(img, W * 0.15, H * 0.83, W * 0.85, H * 0.95, (40, 150, 80, 255)); tiny(img, "PAY", W / 2, H * 0.89, (255, 255, 255, 255))
ORDER_KIOSK = [Box((3, 0, 4), (13, 1, 12), "pump_trim", faces=NOBOT()), Box((6.5, 1, 7.5), (9.5, 13, 10.5), "kiosk_white"),
               Box((4, 13, 7), (12, 17, 11), "kiosk_white"),                                                      # 아래 함 (카드·영수증)
               Box((5.5, 14.5, 6.6), (8.5, 15.5, 7), "dark"), Box((9, 15.6, 6.7), (11, 16.2, 7), "black"),
               Box((3.5, 17, 6), (12.5, 30, 10), "kiosk_white"),                                                 # 화면 틀
               Box((4.2, 17.8, 5.7), (11.8, 29.2, 6), "screen", decal={"north": kiosk_screen}, glow={"north"}),
               Box((3.5, 30, 6), (12.5, 31, 10), "pump_trim")]


# ================================================================== 옷가게 집기
FULL_MIRROR = [Box((1.5, 0, 13), (14.5, 1, 16), "walnut"), Box((1.5, 1, 14), (14.5, 31, 15.6), "walnut"),
               Box((2.5, 2, 13.6), (13.5, 30, 14), "mirror", decal={"north": lambda i, w, h, b: [ImageDraw.Draw(i).line((P(k), 0, P(k) + P(h / D * 0.5), P(h / D)), fill=(255, 255, 255, 60)) for k in (2, 4)]}),
               Box((1.5, 31, 13.8), (14.5, 32, 15.8), "walnut")]

def _acc_stand():
    """액세서리 회전대: 가운데 기둥 + 3단 원판(모자·가방·스카프)"""
    bx = [Box((4, 0, 4), (12, 1, 12), "chrome", faces=NOBOT()), Box((7.3, 1, 7.3), (8.7, 30, 8.7), "chrome")]
    r = random.Random(23)
    for t, y in enumerate((9, 18, 26)):
        bx.append(Box((2, y, 2), (14, y + 0.6, 14), "walnut")); bx.append(Box((3, y, 1), (13, y + 0.6, 15), "walnut")); bx.append(Box((1, y, 3), (15, y + 0.6, 13), "walnut"))
        for k in range(4):
            a = k * math.pi / 2 + t * 0.4; cx, cz = 8 + math.cos(a) * 4, 8 + math.sin(a) * 4
            m = r.choice(["leather_tan", "leather_black", "fabric_red", "canvas_cream", "fabric_blue"])
            if t == 0: bx.append(Box((cx - 2, y + 0.6, cz - 1.5), (cx + 2, y + 4, cz + 1.5), m))                       # 가방
            elif t == 1: bx += [Box((cx - 1.8, y + 0.6, cz - 1.8), (cx + 1.8, y + 2.4, cz + 1.8), m), Box((cx - 2.6, y + 0.6, cz - 2.6), (cx + 2.6, y + 1, cz + 2.6), m)]   # 모자
            else: bx.append(Box((cx - 0.6, y - 5, cz - 1.6), (cx + 0.6, y + 0.6, cz + 1.6), m))                       # 스카프
    return bx
ACCESSORY_STAND = _acc_stand()

def _cube_shelf():
    """큐브 선반 1×2×1 (벽 앞): 흰 칸 3×4 (칸막이·선반은 실제 판), 칸마다 개킨 옷·신발 상자"""
    bx = [Box((0, 0, 14.5), (16, 31, 16), "kiosk_white", faces=["north", "east", "west", "up"]),
          Box((0, 0, 4), (0.8, 31, 14.5), "kiosk_white"), Box((15.2, 0, 4), (16, 31, 14.5), "kiosk_white"),
          Box((5.0, 0.8, 4), (5.8, 30.2, 14.5), "kiosk_white"), Box((10.2, 0.8, 4), (11, 30.2, 14.5), "kiosk_white")]
    for j in range(5):
        y = j * 7.5
        bx.append(Box((0, y, 4), (16, y + 0.8, 14.5), "kiosk_white"))
    r = random.Random(31)
    for i in range(3):
        for j in range(4):
            x0, y0 = 0.8 + i * 5.2, 0.8 + j * 7.5
            k = r.random()
            if k < 0.55:
                for n in range(r.randint(1, 3)): bx.append(Box((x0 + 0.4, y0 + n * 1.3, 5.5), (x0 + 4, y0 + n * 1.3 + 1.2, 13), CLOTH[(i + j + n) % len(CLOTH)]))
            elif k < 0.8: bx.append(Box((x0 + 0.4, y0, 6), (x0 + 3.8, y0 + 2.6, 13), "carton"))
    return bx
CUBE_SHELF = _cube_shelf()

def _round_rack():
    bx = [Box((5, 0, 5), (11, 0.8, 11), "chrome", faces=NOBOT()), Box((7.4, 0.8, 7.4), (8.6, 15, 8.6), "chrome"),
          Box((1, 14.4, 1), (15, 15, 2), "chrome"), Box((1, 14.4, 14), (15, 15, 15), "chrome"), Box((1, 14.4, 1), (2, 15, 15), "chrome"), Box((14, 14.4, 1), (15, 15, 15), "chrome")]
    r = random.Random(41)
    for side in range(4):
        for k in range(6):
            m = r.choice(CLOTH); ln = r.uniform(7, 11)
            t = 2 + k * 2
            if side == 0: bx.append(Box((t, 14.4 - ln, 0.6), (t + 1.2, 14.4, 3.2), m))
            elif side == 1: bx.append(Box((t, 14.4 - ln, 12.8), (t + 1.2, 14.4, 15.4), m))
            elif side == 2: bx.append(Box((0.6, 14.4 - ln, t), (3.2, 14.4, t + 1.2), m))
            else: bx.append(Box((12.8, 14.4 - ln, t), (15.4, 14.4, t + 1.2), m))
    return bx
ROUND_RACK = _round_rack()

ACCESSORY_TABLE = [Box((2, 0, 2), (14, 10, 14), "walnut", faces=NOBOT()), Box((1, 10, 1), (15, 11, 15), "stone_top"),
                   Box((2.5, 11, 2.5), (7, 14.5, 5.5), "leather_tan"), Box((3.5, 14.5, 3.6), (6, 15.4, 4.4), "leather_tan"),
                   Box((9, 11, 2.5), (13.5, 13, 7), "leather_black"), Box((9.4, 13, 3.4), (13, 14.2, 6), "leather_black"),
                   Box((3, 11, 9), (6, 12.2, 13.5), "fabric_red"), Box((3, 12.2, 11.5), (6, 13.6, 13.5), "fabric_red"),
                   Box((8.5, 11, 9.5), (13.5, 11.6, 13.5), "canvas_cream"), Box((9, 11.6, 10), (13, 12.2, 13), "fabric_blue")]


# ================================================================== 로비 가구
def desk_front(img, w, h, b):
    W, H = w / D, h / D
    for x in range(0, int(W), 2): vline(img, x + 1, (0, 0, 0, 30))
    rect(img, 0, H * 0.06, W, H * 0.14, (255, 236, 190, 255))
RECEPTION_DESK = [Box((0, 0, 4), (32, 17, 14), "walnut", decal={"north": desk_front}, glow={"north"}, faces=["north", "east", "west", "up"]),
                  Box((-0.5, 17, 3), (32.5, 18.5, 9), "stone_top"),                                                  # 높은 접수 선반
                  Box((0, 12, 9), (32, 13, 16), "stone_top"),                                                         # 안쪽 업무대
                  Box((5, 13, 11), (11, 14, 15), "dark"), Box((6, 14, 13), (10, 21, 14), "screen", decal={"north": lambda i, w, h, b: rect(i, 0.3, 0.3, w / D - 0.3, h / D - 0.3, (70, 130, 200, 255))}, glow={"north"}),
                  Box((21, 13, 11), (27, 14, 15), "dark"), Box((22, 14, 13), (26, 21, 14), "screen"),
                  Box((14, 18.5, 4), (18, 19.5, 7), "kiosk_white"), Box((28, 18.5, 4.5), (30, 22, 6.5), "leaf_mid")]
LOUNGE_CHAIR = [Box((2, 0, 2), (3, 4, 3), "chrome"), Box((13, 0, 2), (14, 4, 3), "chrome"), Box((2, 0, 13), (3, 4, 14), "chrome"), Box((13, 0, 13), (14, 4, 14), "chrome"),
                Box((1.5, 4, 1.5), (14.5, 8, 14.5), "leather_tan"), Box((1.5, 8, 11.5), (14.5, 18, 14.5), "leather_tan"),
                Box((1.5, 8, 1.5), (4, 12, 11.5), "leather_tan"), Box((12, 8, 1.5), (14.5, 12, 11.5), "leather_tan"),
                Box((4, 8, 2), (12, 9.5, 11.5), "felt_gray")]
COFFEE_TABLE = [Box((2, 0, 2), (3, 5, 3), "walnut"), Box((13, 0, 2), (14, 5, 3), "walnut"), Box((2, 0, 13), (3, 5, 14), "walnut"), Box((13, 0, 13), (14, 5, 14), "walnut"),
                Box((1, 5, 1), (15, 6.2, 15), "stone_top"), Box((2, 1.5, 2), (14, 2.2, 14), "walnut"),
                Box((3, 6.2, 4), (8, 6.8, 11), "fabric_red"), Box((3.4, 6.8, 4.5), (8.4, 7.3, 10.5), "canvas_cream"),
                Box((10, 6.2, 9), (12.5, 9, 11.5), "kiosk_white"), Box((10.6, 9, 9.6), (11.9, 11.5, 10.9), "leaf_mid")]
def art(seed):
    def fn(img, w, h, b):
        r = random.Random(seed); W, H = w / D, h / D
        rect(img, 0, 0, W, H, (236, 230, 216, 255))
        for k in range(6):
            c = r.choice([(200, 80, 60), (40, 70, 120), (220, 180, 60), (60, 110, 90), (30, 30, 30), (180, 140, 110)])
            x0, y0 = r.uniform(0, W * 0.7), r.uniform(0, H * 0.7)
            rect(img, x0, y0, x0 + r.uniform(1.5, W * 0.5), y0 + r.uniform(1.5, H * 0.5), c + (255,))
    return fn
WALL_ART = [Box((1, 3, 15), (15, 14, 16), "walnut"), Box((1.6, 3.6, 14.6), (14.4, 13.4, 15), "kiosk_white", decal={"north": art(5)})]


ALL11 = [
    ("planter_box", PLANTER_BOX, (1, 1, 1), "minecraft:cutout", "화분대", "Planter Box", "facility"),
    ("order_kiosk", ORDER_KIOSK, (1, 2, 1), "", "셀프 주문 키오스크", "Self-Order Kiosk", "facility"),
    ("full_mirror", FULL_MIRROR, (1, 2, 1), "", "전신 거울", "Full-Length Mirror", "facility"),
    ("accessory_stand", ACCESSORY_STAND, (1, 2, 1), "", "액세서리 회전대", "Accessory Stand", "facility"),
    ("cube_shelf", CUBE_SHELF, (1, 2, 1), "", "큐브 선반", "Cube Shelf", "facility"),
    ("round_rack", ROUND_RACK, (1, 1, 1), "", "원형 옷걸이", "Round Clothes Rack", "facility"),
    ("accessory_table", ACCESSORY_TABLE, (1, 1, 1), "", "소품 진열 테이블", "Accessory Table", "facility"),
    ("reception_desk", RECEPTION_DESK, (2, 2, 1), "", "안내 데스크", "Reception Desk", "facility"),
    ("lounge_chair", LOUNGE_CHAIR, (1, 2, 1), "", "라운지 의자", "Lounge Chair", "facility"),
    ("coffee_table", COFFEE_TABLE, (1, 1, 1), "", "낮은 탁자", "Coffee Table", "facility"),
    ("wall_art", WALL_ART, (1, 1, 1), "", "벽 그림", "Wall Art", "facility"),
]

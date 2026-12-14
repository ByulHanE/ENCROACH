"""5차 오브젝트: 건물 실내용 (욕실·주방·거실·침실·사무실·회의실·휴게실·화장실). 전부 오리지날.
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 벽에 붙는 물건은 뒤가 z=16."""
import math
from PIL import ImageDraw
from core import Box, octagon, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot, ring

MATS.update({
    "porcelain": solid((236, 238, 236), 2, 0.9, 0.015),
    "laminate": solid((214, 204, 184), 4, 0.88, 0.03),
    "oak_veneer": solid((150, 112, 72), 6, 0.86, 0.03),
    "walnut": solid((92, 62, 40), 6, 0.86, 0.03),
    "linen": solid((214, 208, 194), 6, 0.88, 0.03),
    "sofa_blue": solid((58, 78, 108), 8, 0.84, 0.03),
    "sofa_green": solid((70, 96, 70), 8, 0.84, 0.03),
    "cubicle": solid((132, 138, 146), 9, 0.9, 0.02),
    "screen": solid((14, 16, 20), 1, 0.95, 0.0),
    "mirror": solid((180, 196, 204), 3, 0.95, 0.0),
    "tile_bath": solid((220, 228, 230), 3, 0.9, 0.02),
    "board_white": solid((244, 246, 244), 1, 0.97, 0.01),
    "plastic_dark": solid((54, 56, 60), 3, 0.88, 0.02),
    "brass": solid((180, 150, 80), 5, 0.82, 0.0),
})
MATS["water_clear"] = glass_fn((140, 190, 210), 120)


def drawer_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0.6, 0.6, W - 0.6, H - 0.6, None, (0, 0, 0, 70))
    hline(img, H * 0.45, (0, 0, 0, 60))
    rect(img, W / 2 - 1.5, H * 0.22, W / 2 + 1.5, H * 0.22 + 0.6, (190, 190, 186, 255)); rect(img, W / 2 - 1.5, H * 0.68, W / 2 + 1.5, H * 0.68 + 0.6, (190, 190, 186, 255))
def door_front(img, w, h, b):
    W, H = w / D, h / D
    vline(img, W / 2, (0, 0, 0, 80)); rect(img, 0.6, 0.6, W - 0.6, H - 0.6, None, (0, 0, 0, 60))
    rect(img, W / 2 - 1.4, H * 0.45, W / 2 - 0.8, H * 0.6, (200, 200, 196, 255)); rect(img, W / 2 + 0.8, H * 0.45, W / 2 + 1.4, H * 0.6, (200, 200, 196, 255))
def tiles(img, w, h, b):
    for k in range(0, int(w / D) + 1, 4): vline(img, k, (0, 0, 0, 35))
    for k in range(0, int(h / D) + 1, 4): hline(img, k, (0, 0, 0, 35))
def bowl_top(img, w, h, b):
    d = ImageDraw.Draw(img); W, H = img.size
    d.ellipse((P(1), P(1), W - P(1), H - P(1)), fill=(210, 216, 216, 255)); d.ellipse((P(2.5), P(2.5), W - P(2.5), H - P(2.5)), fill=(150, 190, 205, 255))
def basin_top(img, w, h, b):
    d = ImageDraw.Draw(img); W, H = img.size
    d.rounded_rectangle((P(1.5), P(1.5), W - P(1.5), H - P(1.5)), radius=P(2), fill=(200, 206, 208, 255)); dot(img, w / D / 2, h / D / 2, (90, 90, 90, 255), 1)
def tub_top(img, w, h, b):
    d = ImageDraw.Draw(img); W, H = img.size
    d.rounded_rectangle((P(1.5), P(1.5), W - P(1.5), H - P(1.5)), radius=P(3), fill=(205, 212, 214, 255))
    d.rounded_rectangle((P(2.5), P(2.5), W - P(2.5), H - P(2.5)), radius=P(3), fill=(176, 186, 190, 255))
    dot(img, w / D / 2, h / D - 4, (90, 90, 90, 255), 1)
def cooktop(img, w, h, b):
    for cx, cy in ((4, 4), (12, 4), (4, 11), (12, 11)): ring(img, cx, cy, 2.2, (40, 40, 40, 255), 1)
def tv_screen(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((14, 16, 20, 255), (0, 0, W, H)); rect(img, 0.4, 0.4, w / D - 0.4, h / D - 0.4, None, (40, 42, 46, 255))
    d.line((P(2), P(1.5), P(8), P(7)), fill=(60, 66, 76, 255), width=1)        # 반사
    d.line((P(9), P(3), P(15), P(6.5)), fill=(80, 84, 90, 255), width=1)        # 금 간 자국
    d.line((P(12), P(4.6), P(11), P(8)), fill=(80, 84, 90, 255), width=1)
def monitor_front(img, w, h, b):
    rect(img, 0.4, 0.4, w / D - 0.4, h / D - 0.4, (16, 20, 26, 255), (50, 52, 56, 255))
def keyboard(img, w, h, b):
    for r in range(3): hline(img, 1 + r * 1.2, (90, 92, 96, 255), 0.5, w / D - 0.5)
def whiteboard(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img)
    rect(img, 1, 1, w / D - 1, h / D - 1, (246, 248, 246, 255), (160, 164, 168, 255))
    # 지워지다 만 회의 흔적: 상자·화살표·선 그래프 (글자 없음)
    d.rectangle((P(3), P(3), P(10), P(8)), outline=(40, 80, 170, 255), width=1)
    d.rectangle((P(14), P(3), P(21), P(8)), outline=(40, 80, 170, 255), width=1)
    d.line((P(10), P(5.5), P(14), P(5.5)), fill=(40, 80, 170, 255), width=1)
    d.line([(P(4), P(22)), (P(9), P(17)), (P(13), P(19)), (P(19), P(12)), (P(26), P(14))], fill=(190, 40, 40, 255), width=2)
    d.line((P(3), P(24), P(28), P(24)), fill=(30, 30, 30, 255), width=1); d.line((P(3), P(11), P(3), P(24)), fill=(30, 30, 30, 255), width=1)
    d.ellipse((P(22), P(3), P(28), P(9)), outline=(40, 140, 60, 255), width=1)
def copier_panel(img, w, h, b):
    rect(img, 1, 1, 6, 4, (30, 60, 50, 255)); [dot(img, 8 + k * 1.6, 2.5, (200, 200, 200, 255)) for k in range(4)]
def coffee_front(img, w, h, b):
    rect(img, 2, 2, w / D - 2, 6, (24, 26, 30, 255)); dot(img, 4, 4, (220, 60, 40, 255), 1); dot(img, w / D - 4, 4, (60, 200, 90, 255))
def lampshade(img, w, h, b): pass


# ------------------------------------------------------------------ 욕실
TOILET = [Box((4, 0, 6), (12, 7, 13), "porcelain"),                                     # 받침
          Box((3, 7, 2), (13, 9, 13), "porcelain", decal={"up": bowl_top}),             # 변기 그릇
          Box((3, 9, 9.5), (13, 9.6, 13), "porcelain"),                                 # 뚜껑(열림 쪽 뒤)
          Box((3, 9, 13), (13, 19, 16), "porcelain"),                                   # 물탱크
          Box((2.6, 19, 12.6), (13.4, 20, 16), "porcelain"), Box((11, 17, 12.4), (12.5, 17.6, 13), "chrome")]
BATHTUB = [Box((1, 0, 1), (15, 9, 31), "porcelain", decal={"up": tub_top, "north": tiles, "east": tiles, "west": tiles}),
           Box((2.5, 6, 2.5), (13.5, 7, 29.5), "water_clear", order=9),
           Box((7, 9, 28.5), (9, 11.5, 30.5), "chrome"), Box((7.5, 10.5, 25.5), (8.5, 11.5, 28.5), "chrome")]
VANITY = [Box((1, 0, 6), (15, 13, 16), "oak_veneer", decal={"north": door_front}),
          Box((0.5, 13, 5), (15.5, 14.5, 16), "porcelain", decal={"up": basin_top}),
          Box((7.3, 14.5, 13.5), (8.7, 18, 14.5), "chrome"), Box((7.3, 17, 11), (8.7, 18, 14.5), "chrome"),
          Box((2, 20, 15), (14, 31, 16), "mirror"), Box((1.5, 19.5, 15.2), (14.5, 20, 16), "chrome"), Box((1.5, 31, 15.2), (14.5, 31.5, 16), "chrome")]
def stall_face(img, w, h, b):
    rect(img, 0.5, 0.5, w / D - 0.5, h / D - 0.5, None, (0, 0, 0, 50)); dot(img, w / D - 2.5, h / D * 0.55, (180, 180, 180, 255), 1)
STALL = [Box((0, 2, 15), (16, 28, 16.0), "plastic_dark", decal={"north": stall_face, "south": stall_face}),
         Box((0, 0, 15), (1, 30, 16), "chrome"), Box((15, 0, 15), (16, 30, 16), "chrome")]
URINAL = [Box((4, 8, 9), (12, 22, 16), "porcelain", decal={"north": lambda i, w, h, b: rect(i, 1, 2, w / D - 1, h / D - 3, (210, 216, 216, 255))}),
          Box((5, 22, 14), (11, 24, 16), "chrome"), Box((7, 6, 13), (9, 8, 16), "chrome")]

# ------------------------------------------------------------------ 주방
KITCHEN_CABINET = [Box((0, 0, 2), (16, 14, 16), "laminate", decal={"north": drawer_front}),
                   Box((0, 14, 1), (16, 15.5, 16), "walnut"), Box((0, 0, 2.6), (16, 1.4, 16), "plastic_dark")]
KITCHEN_SINK = [Box((0, 0, 2), (16, 14, 16), "laminate", decal={"north": door_front}),
                Box((0, 14, 1), (16, 15.5, 16), "walnut", decal={"up": basin_top}),
                Box((7.3, 15.5, 13), (8.7, 20, 14.4), "chrome"), Box((7.3, 19, 9), (8.7, 20, 14.4), "chrome"), Box((0, 0, 2.6), (16, 1.4, 16), "plastic_dark")]
UPPER_CABINET = [Box((0, 4, 9), (16, 15, 16), "laminate", decal={"north": door_front, "down": lambda i, w, h, b: dot(i, w / D / 2, h / D / 2, (255, 240, 200, 255), 2)}, glow=False)]
COFFEE_MACHINE = [Box((4, 0, 5), (12, 11, 13), "plastic_dark", decal={"north": coffee_front}), Box((4, 11, 5), (12, 12.5, 13), "chrome"),
                  Box((6, 0, 3.5), (10, 0.6, 7), "chrome"), Box((6.7, 0.6, 4.2), (9.3, 3.6, 6.8), "white")]

# ------------------------------------------------------------------ 거실·침실
def cushion(img, w, h, b): vline(img, w / D / 2, (0, 0, 0, 45)); hline(img, 0.6, (255, 255, 255, 25))
SOFA = [Box((0, 2, 4), (32, 7, 14), "sofa_blue", decal={"up": cushion}), Box((0, 7, 11), (32, 15, 15), "sofa_blue"),
        Box((0, 2, 4), (3, 10, 15), "sofa_blue"), Box((29, 2, 4), (32, 10, 15), "sofa_blue")] + \
       [Box((x, 0, z), (x + 1.4, 2, z + 1.4), "walnut") for x in (1, 29.6) for z in (4.6, 12.6)]
COFFEE_TABLE = [Box((1, 5, 3), (15, 6.4, 13), "walnut"), Box((2, 1.6, 4), (14, 2.4, 12), "walnut")] + \
               [Box((x, 0, z), (x + 1.2, 5, z + 1.2), "walnut") for x in (1.6, 13.2) for z in (3.6, 11.2)] + \
               [Box((4, 6.4, 6), (7, 6.9, 10), "linen"), Box((10, 6.4, 7), (12, 8.4, 9), "porcelain")]
TV_FLAT = [Box((0, 0, 5), (16, 6, 14), "walnut", decal={"north": drawer_front}),
           Box((7, 6, 9), (9, 8, 11), "plastic_dark"), Box((5, 6, 8), (11, 6.4, 12), "plastic_dark"),
           Box((-4, 8, 9.4), (20, 21, 10.6), "screen", decal={"north": tv_screen})]
FLOOR_LAMP = [Box((5, 0, 5), (11, 1, 11), "brass"), Box((7.5, 1, 7.5), (8.5, 24, 8.5), "brass"),
              Box((4, 24, 4), (12, 31, 12), "linen", glow=True), Box((5, 30, 5), (11, 31.4, 11), "linen")]
NIGHTSTAND = [Box((2, 0, 3), (14, 9, 14), "oak_veneer", decal={"north": drawer_front}), Box((1.5, 9, 2.5), (14.5, 10, 14.5), "walnut"),
              Box((9, 10, 8), (12, 11, 11), "brass"), Box((10, 11, 9), (11, 14, 10), "brass"), Box((8.5, 14, 7.5), (12.5, 17, 11.5), "linen", glow=True)]
WARDROBE = [Box((0.5, 0, 3), (15.5, 30, 16), "oak_veneer", decal={"north": door_front}), Box((0, 30, 2.5), (16, 31.5, 16), "walnut"),
            Box((0, 0, 2.6), (16, 1, 16), "walnut")]
COAT_RACK = [Box((7.3, 0, 7.3), (8.7, 26, 8.7), "walnut"), Box((4, 0, 7.5), (12, 1, 8.5), "walnut"), Box((7.5, 0, 4), (8.5, 1, 12), "walnut"),
             Box((4, 24, 7.6), (12, 25, 8.4), "walnut"), Box((7.6, 24, 4), (8.4, 25, 12), "walnut"),
             Box((3, 14, 6), (7, 24, 9), "sofa_green"), Box((9, 16, 7), (13, 24, 10), "fabric")]
DINING_TABLE = [Box((0, 12, 1), (32, 13.5, 15), "oak_veneer")] + [Box((x, 0, z), (x + 1.6, 12, z + 1.6), "walnut") for x in (1, 29.4) for z in (2, 12.4)] + \
               [Box((4, 13.5, 4), (9, 13.8, 12), "linen"), Box((23, 13.5, 4), (28, 13.8, 12), "linen"), Box((14, 13.5, 6), (18, 17, 10), "glass", order=9)]
DINING_CHAIR = [Box((3, 7, 3), (13, 8.5, 13), "oak_veneer"), Box((3, 8.5, 11.6), (13, 19, 13), "oak_veneer")] + \
               [Box((x, 0, z), (x + 1.2, 7, z + 1.2), "walnut") for x in (3.2, 11.6) for z in (3.2, 11.6)]

# ------------------------------------------------------------------ 사무실
def partition(img, w, h, b):
    for k in range(0, int(h / D), 2): hline(img, k, (0, 0, 0, 22))
CUBICLE = [Box((0, 11.5, 0.5), (16, 12.5, 11), "laminate"),                               # 책상판
           Box((0, 0, 14.5), (16, 22, 16), "cubicle", decal={"north": partition, "south": partition}),   # 뒤 칸막이
           Box((14.5, 0, 0), (16, 22, 14.5), "cubicle", decal={"west": partition, "east": partition}),   # 옆 칸막이
           Box((0.5, 0, 1), (2, 11.5, 10.5), "plastic_dark"), Box((10, 0, 1), (14, 11.5, 10.5), "laminate", decal={"north": drawer_front}),
           Box((4, 12.5, 8), (12, 13, 10), "plastic_dark"), Box((7, 13, 9), (9, 15, 10), "plastic_dark"),
           Box((3, 15, 8.6), (13, 22, 9.4), "screen", decal={"north": monitor_front}),
           Box((4, 12.5, 3), (11, 12.9, 6), "plastic_dark", decal={"up": keyboard}), Box((1, 12.5, 2), (3.5, 14, 4.5), "white")]
OFFICE_DESK = [Box((0, 12, 1), (32, 13.5, 15), "walnut"), Box((0.5, 0, 2), (6, 12, 14), "walnut", decal={"north": drawer_front}),
               Box((26, 0, 2), (31.5, 12, 14), "walnut", decal={"north": drawer_front}), Box((6, 3, 13), (26, 12, 14), "walnut"),
               Box((12, 13.5, 9), (20, 14, 11), "plastic_dark"), Box((15, 14, 10), (17, 16, 11), "plastic_dark"),
               Box((10, 16, 9.6), (22, 23, 10.4), "screen", decal={"north": monitor_front}), Box((24, 13.5, 3), (29, 14.2, 8), "linen")]
MEETING_TABLE = [Box((1, 12, 1), (31, 13.5, 31), "walnut")] + [Box((x, 0, z), (x + 2, 12, z + 2), "steel_dark") for x in (4, 26) for z in (4, 26)] + \
                [Box((12, 13.5, 13), (20, 14, 19), "plastic_dark"), Box((6, 13.5, 6), (10, 13.8, 11), "linen"), Box((22, 13.5, 21), (26, 13.8, 26), "linen")]
WHITEBOARD = [Box((1, 6, 14.6), (31, 30, 16), "board_white", decal={"north": whiteboard}), Box((2, 6, 13), (30, 6.8, 16), "chrome"),
              Box((8, 6.8, 13.4), (11, 7.4, 14.2), "red"), Box((12, 6.8, 13.4), (15, 7.4, 14.2), "plastic_dark")]
COPIER = [Box((1, 0, 2), (15, 10, 14), "porcelain", decal={"north": drawer_front}), Box((1, 10, 2), (15, 14, 14), "lgray"),
          Box((1, 14, 4), (15, 15, 14), "plastic_dark"), Box((2, 14, 1), (12, 14.6, 5), "lgray", decal={"up": copier_panel}),
          Box((15, 11, 4), (17, 12, 12), "lgray")]
WATER_DISPENSER = None

ALL5 = [
    ("toilet", TOILET, (1, 2, 1), "", "변기", "Toilet", "facility"),
    ("bathtub", BATHTUB, (1, 1, 2), "minecraft:translucent", "욕조", "Bathtub", "facility"),
    ("vanity_sink", VANITY, (1, 2, 1), "", "욕실 세면대", "Vanity Sink", "facility"),
    ("restroom_stall", STALL, (1, 2, 1), "", "화장실 칸막이", "Restroom Stall", "facility"),
    ("urinal", URINAL, (1, 2, 1), "", "소변기", "Urinal", "facility"),
    ("kitchen_cabinet", KITCHEN_CABINET, (1, 1, 1), "", "주방 하부장", "Kitchen Cabinet", "facility"),
    ("kitchen_sink", KITCHEN_SINK, (1, 2, 1), "", "주방 싱크대", "Kitchen Sink", "facility"),
    ("upper_cabinet", UPPER_CABINET, (1, 1, 1), "", "주방 상부장", "Upper Cabinet", "facility"),
    ("coffee_machine", COFFEE_MACHINE, (1, 1, 1), "", "커피 머신", "Coffee Machine", "facility"),
    ("sofa", SOFA, (2, 1, 1), "", "소파", "Sofa", "facility"),
    ("coffee_table", COFFEE_TABLE, (1, 1, 1), "minecraft:translucent", "거실 탁자", "Coffee Table", "facility"),
    ("flat_tv", TV_FLAT, (1, 2, 1), "", "평면 TV", "Flat TV", "facility"),
    ("floor_lamp", FLOOR_LAMP, (1, 2, 1), "", "스탠드 조명", "Floor Lamp", "facility"),
    ("nightstand", NIGHTSTAND, (1, 2, 1), "", "협탁", "Nightstand", "facility"),
    ("wardrobe", WARDROBE, (1, 2, 1), "", "옷장", "Wardrobe", "facility"),
    ("coat_rack", COAT_RACK, (1, 2, 1), "", "코트 걸이", "Coat Rack", "facility"),
    ("dining_table", DINING_TABLE, (2, 2, 1), "minecraft:translucent", "식탁", "Dining Table", "facility"),
    ("dining_chair", DINING_CHAIR, (1, 2, 1), "", "식탁 의자", "Dining Chair", "facility"),
    ("cubicle_desk", CUBICLE, (1, 2, 1), "", "칸막이 책상", "Cubicle Desk", "facility"),
    ("office_desk", OFFICE_DESK, (2, 2, 1), "", "임원 책상", "Executive Desk", "facility"),
    ("meeting_table", MEETING_TABLE, (2, 1, 2), "", "회의 테이블", "Meeting Table", "facility"),
    ("whiteboard", WHITEBOARD, (2, 2, 1), "", "화이트보드", "Whiteboard", "facility"),
    ("copier", COPIER, (1, 1, 1), "", "복합기", "Copier", "facility"),
]

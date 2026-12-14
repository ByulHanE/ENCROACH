"""2차 오브젝트: 거리·차량·시설 실내·시설 간판·가상 회사 로고 (전부 오리지날, 실제 상표 없음).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 여러 칸 오브젝트는 (w, h, d) 칸 크기."""
import math, random
from PIL import ImageDraw
from core import Box, octagon, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot, ring, SEAM, DARK, CHROME

# ------------------------------------------------------------------ 재질 추가
MATS.update({
    "concrete": solid((168, 166, 158), 7, 0.86, 0.08),
    "asphalt_dark": solid((48, 48, 50), 4, 0.9, 0.02),
    "wood_pole": solid((92, 70, 48), 7, 0.85, 0.05),
    "dkgreen": solid((40, 70, 52), 5, 0.82, 0.05, rust=(90, 70, 40)),
    "blue_box": solid((36, 70, 140), 5, 0.82, 0.05, rust=(110, 80, 50)),
    "orange": solid((226, 110, 24), 6, 0.84, 0.05),
    "school_green": solid((34, 74, 52), 4, 0.9, 0.02),
    "mattress": solid((228, 228, 222), 4, 0.9, 0.04),
    "machine": solid((86, 112, 98), 5, 0.8, 0.06, rust=(110, 80, 50)),
    "paint_white": solid((222, 222, 216), 5, 0.84, 0.07, rust=(120, 80, 46)),
    "paint_black": solid((28, 30, 34), 4, 0.84, 0.03, rust=(120, 80, 46)),
    "paint_red": solid((160, 30, 28), 6, 0.82, 0.07, rust=(100, 60, 40)),
    "paint_blue": solid((52, 84, 140), 6, 0.82, 0.07, rust=(110, 80, 50)),
    "paint_green": solid((70, 104, 70), 6, 0.82, 0.07, rust=(110, 80, 50)),
    "paint_beige": solid((190, 176, 140), 6, 0.82, 0.07, rust=(110, 80, 50)),
    "paint_yellow": solid((214, 172, 40), 6, 0.82, 0.07, rust=(110, 80, 50)),
    "car_glass": solid((38, 50, 60), 3, 0.92, 0.0),
    "tire": solid((26, 26, 28), 3, 0.9, 0.0),
    "lamp_lit": solid((255, 244, 200), 2, 0.96, 0.0),
    "red_lit": solid((255, 70, 50), 2, 0.95, 0.0),
    "amber": solid((120, 90, 30), 3, 0.95, 0.0),
    "green_dark": solid((30, 70, 40), 3, 0.95, 0.0),
})
for i, c in enumerate([(200, 60, 50), (60, 110, 200), (230, 200, 60), (70, 160, 80), (230, 140, 50), (180, 80, 170), (236, 236, 230), (120, 80, 50)]):
    MATS[f"goods{i}"] = solid(c, 10, 0.75, 0.0)

# ------------------------------------------------------------------ 5×7 글꼴 (간판용)
FONT = {
    "A": ["01110", "10001", "10001", "11111", "10001", "10001", "10001"], "B": ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    "C": ["01111", "10000", "10000", "10000", "10000", "10000", "01111"], "D": ["11110", "10001", "10001", "10001", "10001", "10001", "11110"],
    "E": ["11111", "10000", "10000", "11110", "10000", "10000", "11111"], "F": ["11111", "10000", "10000", "11110", "10000", "10000", "10000"],
    "G": ["01111", "10000", "10000", "10011", "10001", "10001", "01111"], "H": ["10001", "10001", "10001", "11111", "10001", "10001", "10001"],
    "I": ["11111", "00100", "00100", "00100", "00100", "00100", "11111"], "K": ["10001", "10010", "10100", "11000", "10100", "10010", "10001"],
    "L": ["10000", "10000", "10000", "10000", "10000", "10000", "11111"], "M": ["10001", "11011", "10101", "10101", "10001", "10001", "10001"],
    "N": ["10001", "11001", "10101", "10011", "10001", "10001", "10001"], "O": ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    "P": ["11110", "10001", "10001", "11110", "10000", "10000", "10000"], "R": ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    "S": ["01111", "10000", "10000", "01110", "00001", "00001", "11110"], "T": ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    "U": ["10001", "10001", "10001", "10001", "10001", "10001", "01110"], "V": ["10001", "10001", "10001", "10001", "10001", "01010", "00100"],
    "W": ["10001", "10001", "10001", "10101", "10101", "11011", "10001"], "X": ["10001", "10001", "01010", "00100", "01010", "10001", "10001"],
    "Y": ["10001", "10001", "01010", "00100", "00100", "00100", "00100"], ".": ["00000", "00000", "00000", "00000", "00000", "00000", "00100"],
    "Z": ["11111", "00001", "00010", "00100", "01000", "10000", "11111"], "J": ["00111", "00010", "00010", "00010", "00010", "10010", "01100"],
    "Q": ["01110", "10001", "10001", "10001", "10101", "10010", "01101"],
    "0": ["01110", "10011", "10101", "10101", "11001", "10001", "01110"], "1": ["00100", "01100", "00100", "00100", "00100", "00100", "01110"],
    "2": ["01110", "10001", "00001", "00010", "00100", "01000", "11111"], "3": ["11110", "00001", "00001", "01110", "00001", "00001", "11110"],
    "4": ["00010", "00110", "01010", "10010", "11111", "00010", "00010"], "5": ["11111", "10000", "11110", "00001", "00001", "10001", "01110"],
    "6": ["00110", "01000", "10000", "11110", "10001", "10001", "01110"], "7": ["11111", "00001", "00010", "00100", "01000", "01000", "01000"],
    "8": ["01110", "10001", "10001", "01110", "10001", "10001", "01110"], "9": ["01110", "10001", "10001", "01111", "00001", "00010", "01100"],
    " ": ["00000"] * 7, "-": ["00000", "00000", "00000", "11111", "00000", "00000", "00000"],
}
def text(img, s, cx, cy, px, col):
    """가운데 (cx, cy) 단위, 글자 한 칸 = px 픽셀"""
    w = len(s) * 6 * px - px; x0 = int(P(cx) - w / 2); y0 = int(P(cy) - 7 * px / 2)
    d = ImageDraw.Draw(img)
    for i, ch in enumerate(s.upper()):
        g = FONT.get(ch, FONT[" "])
        for r, row in enumerate(g):
            for c, bit in enumerate(row):
                if bit == "1": d.rectangle((x0 + (i * 6 + c) * px, y0 + r * px, x0 + (i * 6 + c) * px + px - 1, y0 + r * px + px - 1), fill=col)

# ------------------------------------------------------------------ 거리 오브젝트
def lenses(img, w, h, b):
    for k, c in enumerate([(255, 60, 40, 255), (110, 84, 24, 255), (28, 66, 36, 255)]):
        dot(img, 3, 2.3 + k * 4, c, 4)
    dot(img, 2.5, 1.8, (255, 200, 190, 255), 1)
TRAFFIC_LIGHT = octagon(8, 8, 1.3, 0, 34, "steel_dark") + [
    Box((5, 34, 6), (11, 47, 10), "paint_yellow", decal={"north": lenses}, glow={"north"}),
    Box((5.2, 44.5, 5), (10.8, 45, 6), "dark"), Box((5.2, 40.5, 5), (10.8, 41, 6), "dark"), Box((5.2, 36.5, 5), (10.8, 37, 6), "dark"),
    Box((6.5, 18, 9.6), (9.5, 22, 11.5), "dark", decal={"south": lambda i, w, h, b: dot(i, 1.5, 1.4, (240, 150, 40, 255), 2)}),
    Box((7, 47, 7.5), (9, 48, 8.5), "steel_dark"),
]
def lamp_under(img, w, h, b):
    rect(img, 1, 1, w / D - 1, h / D - 1, (255, 246, 210, 255))
STREET_LAMP = octagon(8, 24, 2.3, 0, 40, "steel_dark") + octagon(8, 24, 1.6, 40, 122, "steel_dark") + [
    Box((6.4, 0, 22.4), (9.6, 4, 25.6), "steel_dark"), Box((5.5, 0, 21.5), (10.5, 1, 26.5), "concrete"),
    Box((7, 118, 9), (9, 120.5, 25), "steel_dark"), Box((7.4, 112, 21), (8.6, 118, 22.2), "steel_dark"),
    Box((4, 115, 2), (12, 118.5, 14), "steel_dark"),
    Box((4.5, 114.4, 2.5), (11.5, 115, 13.5), "steel_dark", decal={"down": lamp_under}, glow={"down"}),
    Box((7.2, 122, 23.2), (8.8, 123, 24.8), "steel_dark"),
]
def hyd_cap(img, w, h, b): ring(img, w / D / 2, h / D / 2, 3, (140, 30, 26, 255), 1)
HYDRANT = octagon(8, 8, 3, 1.5, 10, "red") + [
    Box((4.5, 0, 4.5), (11.5, 1.5, 11.5), "red"), Box((5.5, 10, 5.5), (10.5, 12, 10.5), "red", decal={"up": hyd_cap}),
    Box((7, 12, 7), (9, 13, 9), "yellow"), Box((3.6, 5.5, 7), (5, 8, 9), "yellow"), Box((11, 5.5, 7), (12.4, 8, 9), "yellow"),
    Box((7, 5, 3.8), (9, 8, 5), "yellow"),
]
def ad_panel(img, w, h, b):
    rect(img, 1, 1, w / D - 1, h / D - 1, (220, 214, 196, 255))
    text(img, "STAY INSIDE", w / D / 2, h / D * 0.35, 2, (160, 30, 26, 255))
    text(img, "ZONE 4", w / D / 2, h / D * 0.65, 2, (40, 40, 40, 255))
BUS_STOP = [Box((x, 0, z), (x + 1.4, 28, z + 1.4), "steel_dark") for x in (1, 45.6) for z in (1.5, 13)] + [
    Box((0, 28, 0), (48, 30, 16), "steel_dark"),
    Box((2.4, 4, 13.2), (45.6, 27, 14), "glass", order=9),
    Box((8, 6.5, 8), (40, 7.5, 13), "wood"), Box((9, 0, 9), (10, 6.5, 12), "steel_dark"), Box((38, 0, 9), (39, 6.5, 12), "steel_dark"),
    Box((46, 6, 1.6), (48, 24, 2.6), "white", decal={"north": ad_panel}),
]
def slats(img, w, h, b):
    for k in range(1, int(h / D), 2): hline(img, k, (70, 50, 30, 255))
BENCH = [Box((1, 6, 4), (31, 7, 11), "wood", decal={"up": slats}), Box((1, 8.5, 11), (31, 14, 12.4), "wood", decal={"north": slats}),
         Box((3, 0, 4), (4.4, 6, 11), "steel_dark"), Box((27.6, 0, 4), (29, 6, 11), "steel_dark"),
         Box((3, 6, 11), (4.4, 14, 12.4), "steel_dark"), Box((27.6, 6, 11), (29, 14, 12.4), "steel_dark")]
TRASH_CAN = octagon(8, 8, 4.5, 0, 12.5, "dkgreen") + [Box((3.5, 12.5, 3.5), (12.5, 14, 12.5), "dark"), Box((6, 14, 7), (10, 14.8, 9), "dark")]
def barrier_stripe(img, w, h, b):
    for k in range(0, int(w / D), 8): rect(img, k, 0, k + 4, h / D, (200, 196, 186, 255))
JERSEY = [Box((0, 0, 2.5), (32, 4, 13.5), "concrete"), Box((0, 4, 4.5), (32, 10, 11.5), "concrete"), Box((0, 10, 5.5), (32, 13, 10.5), "concrete")]
POWER_POLE = octagon(8, 9, 1.9, 0, 78, "wood_pole") + [
    Box((0, 70, 8), (16, 71.6, 10), "wood_pole"),
    Box((1, 71.6, 8.5), (2.2, 73.6, 9.5), "white"), Box((7.4, 71.6, 8.5), (8.6, 73.6, 9.5), "white"), Box((13.8, 71.6, 8.5), (15, 73.6, 9.5), "white"),
] + octagon(8, 4, 2.5, 58, 66, "lgray") + [Box((7, 62, 6.3), (9, 63, 7.4), "lgray")]
RAIL = [Box((0, 0, z), (16, 1, z + 2.6), "wood") for z in (0.7, 4.7, 8.7, 12.7)] + [
    Box((3, 1, 0), (4.4, 2.4, 16), "steel"), Box((11.6, 1, 0), (13, 2.4, 16), "steel")]
def mh(img, w, h, b):
    for k in range(2, int(w / D) - 1, 2): hline(img, k, (30, 30, 32, 255), 1, w / D - 1)
    ring(img, w / D / 2, h / D / 2, int(w / 2) - 1, (30, 30, 32, 255), 1)
MANHOLE = [Box((2, 0, 2), (14, 0.5, 14), "steel_dark", decal={"up": mh})]
def cone_stripe(img, w, h, b): hline(img, h / D * 0.45, (240, 240, 240, 255)); hline(img, h / D * 0.45 + 0.5, (240, 240, 240, 255))
CONE = [Box((3.5, 0, 3.5), (12.5, 1, 12.5), "orange")] + octagon(8, 8, 2.8, 1, 5, "orange", decal={"north": cone_stripe}) + octagon(8, 8, 1.8, 5, 9, "orange") + octagon(8, 8, 0.9, 9, 12, "orange")
def mail_front(img, w, h, b):
    rect(img, 2, 2, w / D - 2, 3.4, (24, 24, 26, 255)); text(img, "MAIL", w / D / 2, 7, 1, (230, 230, 230, 255))
MAILBOX = [Box((3, 4, 4), (13, 15, 12), "blue_box", decal={"north": mail_front}), Box((3.5, 15, 4.5), (12.5, 16, 11.5), "blue_box"),
           Box((3.5, 0, 4.5), (5, 4, 6), "steel_dark"), Box((11, 0, 4.5), (12.5, 4, 6), "steel_dark"), Box((3.5, 0, 10), (5, 4, 11.5), "steel_dark"), Box((11, 0, 10), (12.5, 4, 11.5), "steel_dark")]
def meter_face(img, w, h, b): rect(img, 1, 1, w / D - 1, 3, (30, 50, 40, 255)); dot(img, w / D / 2, 4.2, (200, 60, 50, 255), 1)
METER = [Box((7.3, 0, 7.3), (8.7, 11, 8.7), "steel_dark"), Box((5.5, 11, 6), (10.5, 17, 10), "lgray", decal={"north": meter_face})]

# ------------------------------------------------------------------ 차량 (부서지고 녹슨)
def windows_side(img, w, h, b):
    W = w / D; Hh = h / D
    for k in range(3): rect(img, 1 + k * (W - 2) / 3 + 0.5, 1, 1 + (k + 1) * (W - 2) / 3 - 0.5, Hh - 1, (40, 54, 66, 255))
    r = random.Random(int(W * 7)); d = ImageDraw.Draw(img)
    for _ in range(3):
        x = r.uniform(2, W - 2); d.line((P(x), P(1.2), P(x + r.uniform(-2, 2)), P(Hh - 1.2)), fill=(150, 160, 170, 255))
def windshield(img, w, h, b):
    rect(img, 1, 1, w / D - 1, h / D - 1, (44, 58, 70, 255))
    d = ImageDraw.Draw(img); cx, cy = P(w / D * 0.4), P(h / D * 0.5)
    for a in range(0, 360, 50): d.line((cx, cy, cx + int(P(5) * math.cos(math.radians(a))), cy + int(P(3) * math.sin(math.radians(a)))), fill=(170, 180, 190, 255))
def headlights(img, w, h, b):
    W = w / D
    rect(img, 1.5, 1.5, 6, 4, (230, 226, 200, 255)); rect(img, W - 6, 1.5, W - 1.5, 4, (190, 186, 170, 255))
    rect(img, 8, 2, W - 8, 4.5, (30, 30, 30, 255))
def taillights(img, w, h, b):
    W = w / D; rect(img, 1.5, 1.5, 5.5, 4, (160, 30, 30, 255)); rect(img, W - 5.5, 1.5, W - 1.5, 4, (160, 30, 30, 255))
def rustpatch(img, w, h, b):
    r = random.Random(int(w * 13 + h)); d = ImageDraw.Draw(img)
    for _ in range(max(2, w * h // 300)):
        x = r.randrange(w); y = r.randrange(h); s = r.randint(2, 6)
        d.ellipse((x, y, x + s, y + s * 0.7), fill=(118, 70, 40, 255))
def police_door(img, w, h, b):
    rect(img, w / D * 0.3, 0, w / D * 0.75, h / D, (236, 236, 232, 255))
    text(img, "POLICE", w / D * 0.52, h / D * 0.5, 1, (20, 30, 60, 255))
def wheels(xs, zs, r=3.4, y=0):
    out = []
    for x in xs:
        for z in zs: out.append(Box((x, y, z - r), (x + 3, y + 2 * r, z + r), "tire", decal={"east": lambda i, w, h, b: ring(i, w / D / 2, h / D / 2, 3, (90, 90, 92, 255), 2),
                                                                                       "west": lambda i, w, h, b: ring(i, w / D / 2, h / D / 2, 3, (90, 90, 92, 255), 2)}))
    return out
def car(paint, extra=None, door=None):
    side = {"east": rustpatch, "west": rustpatch}
    if door: side = {"east": door, "west": door}
    bx = [
        Box((2, 3, 3), (30, 11, 61), paint, decal={"north": headlights, "south": taillights, **side}),
        Box((2, 3, 1.8), (30, 7, 3), "dark"), Box((2, 3, 61), (30, 7, 62.2), "dark"),
        Box((4, 11, 21), (28, 19.5, 46), "car_glass", decal={"north": windshield, "south": windshield, "east": windows_side, "west": windows_side}),
        Box((4.5, 19.5, 22), (27.5, 20.6, 45), paint),
        Box((3, 11, 19), (29, 11.4, 21), paint),
    ] + wheels((0.5, 28.5), (13, 51))
    return bx + (extra or [])
SEDAN = car("paint_blue")
POLICE_CAR = car("paint_black", [Box((8, 20.6, 31), (24, 22.4, 34), "dark", decal={"north": lambda i, w, h, b: (rect(i, 0.5, 0.4, w / D / 2, h / D - 0.4, (200, 40, 40, 255)), rect(i, w / D / 2, 0.4, w / D - 0.5, h / D - 0.4, (40, 70, 200, 255)))})], police_door)
def amb_side(img, w, h, b):
    hline(img, h / D * 0.55, (210, 120, 30, 255)); hline(img, h / D * 0.55 + 0.5, (210, 120, 30, 255)); hline(img, h / D * 0.55 + 1, (210, 120, 30, 255))
    text(img, "AMBULANCE", w / D * 0.5, h / D * 0.3, 1, (200, 40, 40, 255))
    rustpatch(img, w, h, b)
def amb_back(img, w, h, b):
    vline(img, w / D / 2, (120, 120, 120, 255)); rect(img, 3, 3, w / D / 2 - 1, 10, (40, 54, 66, 255)); rect(img, w / D / 2 + 1, 3, w / D - 3, 10, (40, 54, 66, 255))
AMBULANCE = [
    Box((2, 3, 22), (30, 30, 78), "paint_white", decal={"east": amb_side, "west": amb_side, "south": amb_back}),
    Box((2, 3, 3), (30, 13, 22), "paint_white", decal={"north": headlights}), Box((2, 3, 1.8), (30, 7, 3), "dark"),
    Box((3, 13, 8), (29, 24, 22), "car_glass", decal={"north": windshield, "east": windows_side, "west": windows_side}),
    Box((3, 24, 8), (29, 25, 22), "paint_white"),
    Box((6, 30, 40), (26, 31.6, 43), "dark", decal={"north": lambda i, w, h, b: (rect(i, 0.5, 0.3, w / D / 2, h / D - 0.3, (220, 50, 40, 255)), rect(i, w / D / 2, 0.3, w / D - 0.5, h / D - 0.3, (230, 160, 40, 255)))}),
] + wheels((0.5, 28.5), (14, 64))
def ft_side(img, w, h, b):
    for k in range(5): rect(img, 2 + k * (w / D - 4) / 5 + 0.6, 4, 2 + (k + 1) * (w / D - 4) / 5 - 0.6, h / D - 3, (130, 22, 20, 255))
    hline(img, h / D - 2, (220, 220, 200, 255)); rustpatch(img, w, h, b)
FIRE_TRUCK = [
    Box((3, 4, 3), (45, 18, 32), "paint_red", decal={"north": headlights}),
    Box((4, 18, 6), (44, 30, 32), "car_glass", decal={"north": windshield, "east": windows_side, "west": windows_side}),
    Box((4, 30, 6), (44, 31.5, 32), "paint_red"),
    Box((3, 4, 32), (45, 28, 140), "paint_red", decal={"east": ft_side, "west": ft_side}),
    Box((3, 4, 1.6), (45, 9, 3), "chrome"),
    Box((12, 28, 36), (14, 32, 136), "chrome"), Box((34, 28, 36), (36, 32, 136), "chrome"),
] + [Box((14, 29.5, z), (34, 30.5, z + 1.2), "chrome") for z in range(40, 134, 8)] + wheels((1, 44), (18, 96, 122), 4.5)
def bus_side(img, w, h, b):
    W = w / D; Hh = h / D
    for k in range(int(W // 14)): rect(img, 3 + k * 14, 14, 3 + k * 14 + 12, 28, (40, 54, 66, 255))
    hline(img, 31, (190, 40, 36, 255)); hline(img, 31.5, (190, 40, 36, 255)); hline(img, 32, (190, 40, 36, 255))
    rustpatch(img, w, h, b)
def bus_front(img, w, h, b):
    rect(img, 3, 3, w / D - 3, 6, (20, 20, 22, 255)); text(img, "OUT OF SERVICE", w / D / 2, 4.6, 1, (255, 170, 40, 255))
    rect(img, 3, 8, w / D - 3, 24, (44, 58, 70, 255)); headlights(img, w, int(h), b)
BUS = [Box((2, 4, 2), (46, 42, 158), "paint_white", decal={"east": bus_side, "west": bus_side, "north": bus_front, "south": taillights}),
       Box((4, 42, 20), (44, 44, 60), "lgray"), Box((2, 4, 0.8), (46, 9, 2), "dark")] + wheels((0, 45), (26, 130), 5)

# ------------------------------------------------------------------ 시설 실내
SCHOOL_DESK = [Box((2, 11, 2), (14, 12, 9), "wood"), Box((2.5, 0, 2.5), (3.5, 11, 3.5), "steel_dark"), Box((12.5, 0, 2.5), (13.5, 11, 3.5), "steel_dark"),
               Box((2.5, 0, 7.5), (3.5, 11, 8.5), "steel_dark"), Box((12.5, 0, 7.5), (13.5, 11, 8.5), "steel_dark"),
               Box((3.5, 7, 10), (12.5, 8, 14.5), "wood"), Box((3.5, 8, 14.5), (12.5, 14, 15.5), "wood"),
               Box((4, 0, 10.5), (5, 7, 11.5), "steel_dark"), Box((11, 0, 10.5), (12, 7, 11.5), "steel_dark"), Box((4, 0, 14), (5, 8, 15), "steel_dark"), Box((11, 0, 14), (12, 8, 15), "steel_dark")]
def chalk(img, w, h, b):
    r = random.Random(4); d = ImageDraw.Draw(img); W = w / D; Hh = h / D
    for k in range(6):
        y = 3 + k * 3; x = 3 + r.random() * 4
        d.line((P(x), P(y), P(x + r.uniform(8, W - 12)), P(y)), fill=(210, 220, 210, 255))
    text(img, "STAY CALM", W * 0.72, Hh * 0.75, 1, (220, 230, 220, 255))
CHALKBOARD = [Box((0, 4, 14), (48, 28, 16), "wood"), Box((1, 5, 13.5), (47, 27, 14), "school_green", decal={"north": chalk}), Box((1, 4, 12.4), (47, 5, 14), "wood")]
HOSP_BED = [Box((1, 4, 1), (15, 7, 31), "steel"), Box((1.5, 7, 1.5), (14.5, 9.6, 30.5), "mattress"),
            Box((3, 9.6, 24), (13, 11, 30), "white"), Box((1, 4, 29.5), (15, 16, 31), "steel"), Box((1, 4, 1), (15, 11, 2.2), "steel"),
            Box((0.4, 9, 8), (1, 12, 22), "chrome"), Box((15, 9, 8), (15.6, 12, 22), "chrome")] + \
           [Box((x, 0, z), (x + 2, 4, z + 2), "rubber") for x in (1.5, 12.5) for z in (2, 28)]
IV_STAND = [Box((7.5, 0.6, 7.5), (8.5, 29, 8.5), "chrome"), Box((4, 0, 7.4), (12, 0.6, 8.6), "steel_dark"), Box((7.4, 0, 4), (8.6, 0.6, 12), "steel_dark"),
            Box((5, 28.4, 7.6), (11, 29, 8.4), "chrome"), Box((5.6, 21.5, 7.2), (8.2, 27.4, 8.8), "glass_dirty", order=9), Box((6.6, 15, 7.8), (7.2, 21.5, 8.2), "glass_dirty", order=9)]
def goods_boxes():
    out = []; r = random.Random(12)
    for side in (0, 1):
        z0, z1 = (2.5, 7.3) if side == 0 else (8.7, 13.5)
        for y in (2.6, 9.6, 16.6, 23.6):
            x = 0.6
            while x < 15:
                wdt = r.uniform(1.6, 3.6); hgt = r.uniform(3, 6)
                if r.random() > 0.25:
                    out.append(Box((x, y, z0 + r.uniform(0, 1)), (min(15.4, x + wdt), y + hgt, z1 - r.uniform(0, 1)), f"goods{r.randrange(8)}"))
                x += wdt + 0.3
    return out
STORE_SHELF = [Box((0, 0, 2), (16, 2, 14), "lgray"), Box((0, 2, 7.4), (16, 30, 8.6), "lgray")] + \
    [Box((0, y, 2), (16, y + 0.6, 14), "lgray") for y in (2, 9, 16, 23)] + goods_boxes()
def register(img, w, h, b): rect(img, 1, 1, w / D - 1, 3, (30, 50, 40, 255)); [dot(img, 1.5 + k, 2, (100, 230, 140, 255)) for k in range(4)]
CHECKOUT = [Box((1, 0, 0), (15, 13, 32), "lgray"), Box((2, 13, 1), (14, 13.6, 20), "rubber"), Box((3, 13, 22), (11, 18, 28), "beige", decal={"north": register}),
            Box((11.5, 13, 23), (14, 14, 27), "dark")]
def pump_face(img, w, h, b):
    rect(img, 1, 2, w / D - 1, 7, (20, 24, 22, 255)); text(img, "0.00", w / D / 2, 4.5, 1, (220, 90, 50, 255))
    rect(img, 1.5, 10, w / D - 1.5, 13, (190, 40, 36, 255))
GAS_PUMP = [Box((3, 0, 4), (13, 24, 12), "paint_white", decal={"north": pump_face, "south": pump_face}),
            Box((2.5, 24, 3.5), (13.5, 30, 12.5), "paint_red", decal={"north": lambda i, w, h, b: text(i, "GAS", w / D / 2, h / D / 2, 1, (250, 250, 250, 255))}),
            Box((13, 10, 6), (14.5, 14, 8), "dark"), Box((13.2, 3, 6.4), (14, 10, 7.4), "rubber"), Box((2, 0, 3), (14, 1, 13), "concrete")]
def machine_panel(img, w, h, b):
    rect(img, 1, 1, w / D - 1, h / D - 1, (40, 44, 42, 255)); [dot(img, 2 + k * 2, 2, (200, 60, 50, 255) if k == 0 else (80, 200, 90, 255), 1) for k in range(3)]
LATHE = [Box((1, 0, 1), (15, 10, 31), "machine"), Box((2, 10, 2), (14, 19, 11), "machine"), Box((3, 10, 11), (13, 11.6, 30), "steel"),
         Box((5, 13, 11), (11, 15, 22), "chrome"), Box((3.5, 11.6, 24), (12.5, 17, 30), "machine"), Box((14, 11, 3), (15.6, 18, 9), "dark", decal={"east": machine_panel})]
CONVEYOR = [Box((0, 7, 1), (16, 9, 15), "steel_dark"), Box((0, 9, 2), (16, 9.6, 14), "rubber")] + \
    [Box((x, 0, z), (x + 1.4, 7, z + 1.4), "steel_dark") for x in (1, 13.6) for z in (1.5, 13)]

# ------------------------------------------------------------------ 시설 간판 (벽걸이 3칸)
def sign_face(word, bg, fg, mark=None):
    def fn(img, w, h, b):
        rect(img, 0, 0, w / D, h / D, bg + (255,)); rect(img, 0.5, 0.5, w / D - 0.5, h / D - 0.5, None, fg + (255,))
        room = w - (P(9) if mark else P(2))
        px = 2 if len(word) * 12 <= room else 1
        text(img, word, w / D / 2 + (4 if mark else 0), h / D / 2, px, fg + (255,))
        if mark: mark(img, w, h, b)
    return fn
def badge(img, w, h, b):
    d = ImageDraw.Draw(img); cx, cy = P(4.5), P(6)
    pts = [(cx + P(3) * math.cos(math.radians(90 + k * 36)) * (1 if k % 2 == 0 else 0.45), cy - P(3) * math.sin(math.radians(90 + k * 36)) * (1 if k % 2 == 0 else 0.45)) for k in range(10)]
    d.polygon(pts, fill=(230, 196, 70, 255))
def cross(img, w, h, b):
    cx, cy = 4.5, 6; rect(img, cx - 0.9, cy - 3, cx + 0.9, cy + 3, (40, 160, 80, 255)); rect(img, cx - 3, cy - 0.9, cx + 3, cy + 0.9, (40, 160, 80, 255))
def flame(img, w, h, b):
    d = ImageDraw.Draw(img); cx, cy = P(4.5), P(6)
    d.polygon([(cx, cy - P(3.5)), (cx + P(2.2), cy + P(1)), (cx + P(1.2), cy + P(3)), (cx - P(1.2), cy + P(3)), (cx - P(2.2), cy + P(1))], fill=(250, 200, 60, 255))
def sign(word, bg, fg, mark=None):
    return [Box((0, 2, 14), (48, 14, 16), "white", decal={"north": sign_face(word, bg, fg, mark)}), Box((2, 14, 15), (3, 16, 16), "steel_dark"), Box((45, 14, 15), (46, 16, 16), "steel_dark")]
SIGNS = {
    "police_sign": sign("POLICE", (28, 52, 110), (240, 240, 240), badge),
    "fire_sign": sign("FIRE DEPT.", (150, 28, 24), (250, 236, 200), flame),
    "hospital_sign": sign("HOSPITAL", (236, 236, 232), (30, 110, 60), cross),
    "school_sign": sign("SCHOOL", (36, 84, 60), (240, 230, 160)),
    "market_sign": sign("MARKET", (210, 110, 30), (255, 250, 236)),
    "gas_sign": sign("GAS", (190, 40, 36), (255, 255, 255)),
}

# ------------------------------------------------------------------ 가상 회사 로고 (벽걸이 3×3칸)
def logo_plate(draw_logo, name, bg, fg):
    def fn(img, w, h, b):
        rect(img, 0, 0, w / D, h / D, bg + (255,))
        rect(img, 0.6, 0.6, w / D - 0.6, h / D - 0.6, None, fg + (255,))
        draw_logo(ImageDraw.Draw(img), P(24), P(19), P(12), fg + (255,), bg + (255,))
        text(img, name, 24, 40.5, 2 if len(name) <= 7 else 1, fg + (255,))
    return fn
def lg_halcyon(d, cx, cy, r, fg, bg):          # 날개 쐐기
    for k in range(3):
        o = k * r * 0.35
        d.polygon([(cx - r, cy - r * 0.3 + o), (cx, cy + r * 0.25 + o), (cx + r, cy - r * 0.3 + o), (cx + r, cy - r * 0.05 + o), (cx, cy + r * 0.5 + o), (cx - r, cy - r * 0.05 + o)], fill=fg)
def lg_northriver(d, cx, cy, r, fg, bg):       # I-빔 + 물결
    d.rectangle((cx - r * 0.8, cy - r, cx + r * 0.8, cy - r * 0.7), fill=fg); d.rectangle((cx - r * 0.15, cy - r, cx + r * 0.15, cy + r * 0.3), fill=fg)
    d.rectangle((cx - r * 0.8, cy + r * 0.1, cx + r * 0.8, cy + r * 0.3), fill=fg)
    for k in range(3): d.arc((cx - r + k * r * 0.66, cy + r * 0.45, cx - r + (k + 1) * r * 0.66, cy + r * 0.95), 180, 360, fill=fg, width=3)
def lg_corvane(d, cx, cy, r, fg, bg):          # 원 안 불꽃
    d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=fg, width=4)
    d.polygon([(cx, cy - r * 0.75), (cx + r * 0.45, cy + r * 0.1), (cx + r * 0.25, cy + r * 0.6), (cx - r * 0.25, cy + r * 0.6), (cx - r * 0.45, cy + r * 0.1)], fill=fg)
    d.polygon([(cx, cy - r * 0.1), (cx + r * 0.18, cy + r * 0.3), (cx, cy + r * 0.55), (cx - r * 0.18, cy + r * 0.3)], fill=bg)
def lg_pellmark(d, cx, cy, r, fg, bg):         # 이삭
    d.line((cx, cy + r, cx, cy - r), fill=fg, width=3)
    for k in range(5):
        y = cy - r * 0.8 + k * r * 0.35
        d.ellipse((cx - r * 0.55, y - r * 0.12, cx - r * 0.05, y + r * 0.12), fill=fg); d.ellipse((cx + r * 0.05, y - r * 0.12, cx + r * 0.55, y + r * 0.12), fill=fg)
def lg_orison(d, cx, cy, r, fg, bg):           # 겹 호 + 점
    for k in range(3): d.arc((cx - r + k * r * 0.3, cy - r + k * r * 0.3, cx + r - k * r * 0.3, cy + r - k * r * 0.3), 200, 340, fill=fg, width=4)
    d.ellipse((cx - r * 0.18, cy - r * 0.18, cx + r * 0.18, cy + r * 0.18), fill=fg)
    d.rectangle((cx - r, cy + r * 0.45, cx + r, cy + r * 0.6), fill=fg)
def lg_meridian(d, cx, cy, r, fg, bg):         # 지구 자오선 + 화살표
    d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=fg, width=3)
    d.ellipse((cx - r * 0.45, cy - r, cx + r * 0.45, cy + r), outline=fg, width=2); d.line((cx - r, cy, cx + r, cy), fill=fg, width=2)
    d.polygon([(cx + r * 0.6, cy - r * 1.05), (cx + r * 1.15, cy - r * 0.75), (cx + r * 0.7, cy - r * 0.45)], fill=fg)
def lg_arche(d, cx, cy, r, fg, bg):            # 육각 + Λ (아르케)
    pts = [(cx + r * math.cos(math.radians(90 + 60 * k)), cy - r * math.sin(math.radians(90 + 60 * k))) for k in range(6)]
    d.polygon(pts, outline=fg, width=4); d.line((cx - r * 0.45, cy + r * 0.45, cx, cy - r * 0.5, cx + r * 0.45, cy + r * 0.45), fill=fg, width=4)
COMPANIES = [  # 이름표, 영문, 한글, 업종, 본사 도시, 그림, 바탕, 글자
    ("halcyon", "HALCYON", "핼시온 모터스", "자동차", "Detroit", lg_halcyon, (24, 40, 80), (220, 232, 250)),
    ("northriver", "NORTHRIVER", "노스리버 철강", "철강", "Pittsburgh", lg_northriver, (52, 60, 66), (210, 220, 224)),
    ("corvane", "CORVANE", "코베인 에너지", "에너지·정유", "Houston", lg_corvane, (30, 30, 34), (240, 150, 40)),
    ("pellmark", "PELLMARK", "펠마크 식품", "식품", "Chicago", lg_pellmark, (236, 228, 200), (110, 120, 40)),
    ("orison", "ORISON", "오리존 전자", "전자", "San Jose", lg_orison, (40, 26, 60), (200, 170, 240)),
    ("meridian", "MERIDIAN", "메리디안 물류", "물류·항만", "Los Angeles", lg_meridian, (230, 232, 236), (24, 46, 96)),
    ("arche", "ARCHE", "아르케 제약", "제약", "", lg_arche, (236, 240, 240), (20, 120, 120)),
]
LOGOS = {f"logo_{c[0]}": [Box((0, 1, 14.2), (48, 47, 16), "white", decal={"north": logo_plate(c[5], c[1], c[6], c[7])})] for c in COMPANIES}

# 이름, 상자, (w,h,d), 렌더, 한국어, 영어, 분류
# ================================================================== 3단계 리워크 (크기 그대로, 모양·디테일 강화)
def _ribs(img, w, h, b):
    for k in range(1, int(h / D)): 
        if k % 2: hline(img, k, (24, 48, 34, 255))
TRASH_CAN = octagon(8, 8, 4.2, 0, 0.8, "dark") + octagon(8, 8, 4.6, 0.8, 12.6, "dkgreen", decal={"north": _ribs}) + \
    octagon(8, 8, 4.9, 2, 2.8, "steel_dark") + octagon(8, 8, 4.9, 10, 10.8, "steel_dark") + \
    octagon(8, 8, 4.8, 12.6, 13.6, "dark") + octagon(8, 8, 3.9, 13.6, 14.8, "dark") + octagon(8, 8, 2.2, 14.8, 15.4, "dark") + \
    [Box((5.2, 13.2, 3.0), (10.8, 14.4, 3.6), "black"), Box((5.6, 12.6, 3.3), (10.4, 13.2, 4.3), "black")]

def _meter_face(img, w, h, b):
    rect(img, 0.6, 0.6, w / D - 0.6, 3.2, (26, 44, 36, 255)); text(img, "2HR", w / D / 2, 1.9, 1, (120, 230, 150, 255))
    rect(img, 1.2, 4.2, w / D - 1.2, 4.8, (30, 30, 32, 255))                         # 동전 투입구
    rect(img, 1.4, 5.6, w / D - 1.4, 6.6, (200, 196, 60, 255))                       # 카드 단말 띠
    dot(img, w / D / 2, 7.6, (200, 60, 50, 255), 1)
METER = octagon(8, 8, 2.2, 0, 0.8, "concrete") + octagon(8, 8, 0.9, 0.8, 18, "steel_dark") + [
    Box((5, 18, 5.6), (11, 26, 10.4), "lgray", decal={"north": _meter_face}),
    Box((5.4, 26, 6), (10.6, 27.4, 10), "lgray"), Box((6.2, 27.4, 6.8), (9.8, 28, 9.2), "steel"),
    Box((5.6, 19.2, 5.0), (10.4, 24.6, 5.6), "car_glass", order=6),
    Box((11, 20, 7.2), (11.6, 23, 8.8), "steel_dark"), Box((4.4, 20, 7.2), (5, 23, 8.8), "steel_dark")]

def _belt(img, w, h, b):
    for k in range(0, int(w / D), 2): vline(img, k, (18, 18, 20, 255))
def _scan(img, w, h, b):
    rect(img, 0.3, 0.3, w / D - 0.3, h / D - 0.3, (20, 24, 30, 255))
    for k in (0.35, 0.5, 0.65): hline(img, h / D * k, (200, 40, 36, 255), 1, w / D - 1)
def _pos_screen(img, w, h, b):
    rect(img, 0.4, 0.4, w / D - 0.4, h / D - 0.4, (18, 30, 40, 255))
    rect(img, 1, 1, w / D - 1, 2, (70, 140, 200, 255)); [hline(img, 3 + k * 1.1, (120, 170, 210, 255), 1, w / D - 2 - k) for k in range(3)]
def _lane(img, w, h, b):
    rect(img, 0, 0, w / D, h / D, (34, 34, 38, 255)); text(img, "3", w / D / 2, h / D / 2, 2, (255, 236, 150, 255))
def _panel_lines(img, w, h, b):
    for k in range(8, int(w / D), 8): vline(img, k, (130, 132, 134, 255))
    hline(img, 1, (60, 60, 64, 255))
CHECKOUT = [Box((1, 1, 0.5), (15, 12, 31.5), "lgray", decal={"east": _panel_lines, "west": _panel_lines}),
            Box((1.5, 0, 1), (14.5, 1, 31), "dark"),
            Box((0.6, 12, 0), (15.4, 12.8, 32), "steel"),                                   # 스테인리스 상판
            Box((2.2, 12.8, 0.8), (13.8, 13.4, 17.5), "rubber", decal={"up": _belt}),       # 벨트
            Box((1.4, 12.8, 0.6), (2.2, 14, 17.8), "chrome"), Box((13.8, 12.8, 0.6), (14.6, 14, 17.8), "chrome"),
            Box((3, 12.8, 18.5), (13, 13.0, 22.5), "car_glass", decal={"up": _scan}, glow={"up"}),   # 스캐너 창
            Box((3, 13, 23), (11, 16, 29), "beige", decal={"north": register}),              # 금전등록기
            Box((3.5, 16, 24), (10.5, 16.6, 28), "steel_dark"),
            Box((6.4, 16.6, 25.5), (7.6, 21, 26.5), "steel_dark"),                          # 화면 기둥
            Box((3.5, 20, 24.5), (10.5, 25, 25.5), "dark", decal={"north": _pos_screen}, glow={"north"}),
            Box((11.6, 12.8, 20), (13.2, 16, 21.4), "steel_dark"),                          # 카드 단말
            Box((11.2, 16, 19.6), (13.6, 18.4, 21.6), "dark", decal={"north": lambda i, w, h, b: rect(i, 0.4, 0.4, w / D - 0.4, 1.4, (60, 150, 90, 255))}),
            Box((14, 12.8, 29.4), (14.8, 30, 30.2), "steel_dark"),                          # 계산대 번호등 기둥
            Box((13.2, 26, 28.8), (15.6, 30, 30.8), "dark", decal={"north": _lane, "south": _lane}, glow={"north", "south"}),
            Box((2, 12.8, 30), (14, 18, 31), "steel")]                                      # 봉투 거치대

def _lathe_panel(img, w, h, b):
    rect(img, 0.5, 0.5, w / D - 0.5, h / D - 0.5, (34, 38, 36, 255))
    for k, c in enumerate([(220, 50, 40, 255), (80, 200, 90, 255), (230, 190, 60, 255)]): dot(img, 1.6 + k * 1.8, 1.6, c, 1)
    rect(img, 1, 3, w / D - 1, 4, (150, 150, 150, 255))
    for k in range(3): dot(img, 2 + k * 2.2, 5.8, (180, 180, 186, 255), 1)
LATHE = [Box((1.5, 0, 1), (14.5, 11, 9), "machine"), Box((1.5, 0, 23), (14.5, 11, 31), "machine"),     # 받침 장
         Box((1, 11, 1), (15, 12, 31), "steel_dark"),                                                 # 칩 받이
         Box((3.5, 12, 2), (12.5, 14, 30), "machine"),                                                # 베드
         Box((4, 14, 9), (5.2, 14.6, 30), "chrome"), Box((10.8, 14, 9), (12, 14.6, 30), "chrome"),     # 미끄럼 면
         Box((2, 12, 1.2), (14, 23, 9), "machine", decal={"east": _lathe_panel}),                    # 주축대
         Box((2.5, 23, 2), (13.5, 24, 8.5), "machine"),
         Box((4.5, 14.5, 9), (11.5, 21.5, 10.6), "chrome"),                                           # 척
         Box((7.3, 20.5, 10.6), (8.7, 22, 11.6), "dark"), Box((7.3, 14, 10.6), (8.7, 15.5, 11.6), "dark"),
         Box((4, 17.3, 10.6), (5.5, 18.7, 11.6), "dark"), Box((10.5, 17.3, 10.6), (12, 18.7, 11.6), "dark"),
         Box((7.4, 17.4, 11.6), (8.6, 18.6, 15), "steel"),                                            # 공작물
         Box((2.5, 14.6, 15), (13.5, 16, 20), "steel"),                                               # 왕복대
         Box((5, 16, 15.5), (11, 17.4, 19.5), "steel_dark"), Box((7, 17.4, 16.4), (9, 19.6, 18.6), "dark"),
         Box((1.2, 13, 16.5), (2.5, 16, 18.5), "chrome"),                                             # 핸들
         Box((4.5, 14.6, 24.5), (11.5, 20, 29.5), "machine"), Box((7.2, 16.6, 21.5), (8.8, 18.2, 24.5), "chrome"),   # 심압대
         Box((6, 15.5, 29.5), (10, 19.5, 30.2), "chrome"),
         Box((12.6, 12.4, 9), (13.4, 13.2, 30), "chrome"),                                            # 이송 나사
         Box((14.4, 12, 9), (14.9, 21, 23), "machine")]                                               # 뒤 가림판

def _rollers(img, w, h, b):
    for k in range(1, int(w / D), 3): vline(img, k, (110, 114, 120, 255))
CONVEYOR = [Box((0, 6.5, 1.2), (16, 10, 2.4), "steel_dark"), Box((0, 6.5, 13.6), (16, 10, 14.8), "steel_dark"),   # 옆 채널
            Box((0, 9, 2.4), (16, 9.7, 13.6), "rubber", decal={"up": _rollers}),
            Box((0, 7.3, 2.6), (16, 9, 13.4), "steel"),
            Box((0, 10.8, 0.9), (16, 11.4, 1.5), "chrome"), Box((0, 10.8, 14.5), (16, 11.4, 15.1), "chrome"),          # 가드 레일
            Box((7.5, 10, 0.9), (8.5, 10.8, 1.5), "chrome"), Box((7.5, 10, 14.5), (8.5, 10.8, 15.1), "chrome"),
            Box((10, 3, 9), (14.5, 6.5, 13.4), "machine"), Box((11, 4, 13.4), (13.5, 5.5, 14.2), "dark")] + \
    [Box((x, 0, z), (x + 1.4, 6.5, z + 1.4), "steel_dark") for x in (1, 13.6) for z in (1.2, 13.4)] + \
    [Box((1, 2.5, 2.6), (2.4, 3.3, 13.4), "steel_dark"), Box((13.6, 2.5, 2.6), (15, 3.3, 13.4), "steel_dark")] + \
    [Box((x - 0.8, 0, z - 0.8), (x + 2.2, 0.4, z + 2.2), "steel_dark") for x in (1, 13.6) for z in (1.2, 13.4)]




def scaled(boxes, k, size):
    """차량 키우기 (v3: 플레이어에 비해 너무 작음): 좌표 k배, 새 칸 크기 안 가운데 정렬"""
    import copy
    mnx = min(b.f[0] for b in boxes); mxx = max(b.t[0] for b in boxes)
    mnz = min(b.f[2] for b in boxes)
    ox = (size[0] * 16 - (mxx - mnx) * k) / 2 - mnx * k
    oz = 1 - mnz * k
    out = []
    for b in boxes:
        c = copy.copy(b)
        c.f = [b.f[0] * k + ox, b.f[1] * k, b.f[2] * k + oz]
        c.t = [b.t[0] * k + ox, b.t[1] * k, b.t[2] * k + oz]
        out.append(c)
    return out

ALL2 = [
    ("traffic_light", TRAFFIC_LIGHT, (1, 3, 1), "", "신호등", "Traffic Light", "street"),
    ("street_lamp", STREET_LAMP, (1, 8, 2), "", "가로등", "Street Lamp", "street"),
    ("fire_hydrant", HYDRANT, (1, 1, 1), "", "소화전", "Fire Hydrant", "street"),
    ("bus_stop", BUS_STOP, (3, 2, 1), "minecraft:translucent", "버스 정류장", "Bus Stop", "street"),
    ("park_bench", BENCH, (2, 1, 1), "", "거리 벤치", "Park Bench", "street"),
    ("street_trashcan", TRASH_CAN, (1, 1, 1), "", "거리 쓰레기통", "Street Trash Can", "street"),
    ("jersey_barrier", JERSEY, (2, 1, 1), "", "콘크리트 차단벽", "Concrete Barrier", "street"),
    ("power_pole", POWER_POLE, (1, 5, 1), "", "전신주", "Power Pole", "street"),
    ("railroad_track", RAIL, (1, 1, 1), "", "철도 선로", "Railroad Track", "street"),
    ("manhole", MANHOLE, (1, 1, 1), "", "맨홀 뚜껑", "Manhole Cover", "street"),
    ("traffic_cone", CONE, (1, 1, 1), "", "라바콘", "Traffic Cone", "street"),
    ("mailbox", MAILBOX, (1, 1, 1), "", "우체통", "Mailbox", "street"),
    ("parking_meter", METER, (1, 2, 1), "", "주차 요금기", "Parking Meter", "street"),
    ("wrecked_sedan", scaled(SEDAN, 1.4, (3, 2, 6)), (3, 2, 6), "", "버려진 승용차", "Wrecked Sedan", "vehicle"),
    ("wrecked_police_car", scaled(POLICE_CAR, 1.4, (3, 2, 6)), (3, 2, 6), "", "버려진 경찰차", "Wrecked Police Car", "vehicle"),
    ("wrecked_ambulance", scaled(AMBULANCE, 1.4, (3, 3, 7)), (3, 3, 7), "", "버려진 구급차", "Wrecked Ambulance", "vehicle"),
    ("wrecked_fire_truck", scaled(FIRE_TRUCK, 1.3, (4, 3, 12)), (4, 3, 12), "", "버려진 소방차", "Wrecked Fire Truck", "vehicle"),
    ("wrecked_bus", scaled(BUS, 1.3, (4, 4, 13)), (4, 4, 13), "", "버려진 버스", "Wrecked Bus", "vehicle"),
    ("school_desk", SCHOOL_DESK, (1, 1, 1), "", "학생 책상", "School Desk", "facility"),
    ("chalkboard", CHALKBOARD, (3, 2, 1), "", "칠판", "Chalkboard", "facility"),
    ("hospital_bed", HOSP_BED, (1, 1, 2), "", "병원 침대", "Hospital Bed", "facility"),
    ("iv_stand", IV_STAND, (1, 2, 1), "minecraft:translucent", "링거 걸이", "IV Stand", "facility"),
    ("store_shelf", STORE_SHELF, (1, 2, 1), "minecraft:translucent", "매장 진열대", "Store Shelf", "facility"),
    ("checkout_counter", CHECKOUT, (1, 2, 2), "minecraft:translucent", "계산대", "Checkout Counter", "facility"),
    ("gas_pump", GAS_PUMP, (1, 2, 1), "", "주유기", "Gas Pump", "facility"),
    ("lathe", LATHE, (1, 2, 2), "minecraft:translucent", "공작 기계", "Machine Lathe", "facility"),
    ("conveyor", CONVEYOR, (1, 1, 1), "", "컨베이어", "Conveyor", "facility"),
] + [(k, v, (3, 1, 1), "", {"police_sign": "경찰서 간판", "fire_sign": "소방서 간판", "hospital_sign": "병원 간판", "school_sign": "학교 간판",
                            "market_sign": "마트 간판", "gas_sign": "주유소 간판"}[k], k.replace("_", " ").title(), "sign") for k, v in SIGNS.items()] + \
    [(k, v, (3, 3, 1), "", [c for c in COMPANIES if "logo_" + c[0] == k][0][2] + " 로고", [c for c in COMPANIES if "logo_" + c[0] == k][0][1].title() + " Logo", "logo") for k, v in LOGOS.items()]

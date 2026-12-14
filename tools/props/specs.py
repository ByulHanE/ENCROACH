"""잠식 오리지날 오브젝트 20종 설계 (정면 = 북쪽). 상표·실제 로고 없음, 그림 기호는 직접 그린 단순 도형."""
import math, random
from PIL import ImageDraw
from core import Box, octagon, D, MATS, solid, glass_fn, fluid_fn


# ------------------------------------------------------------------ 덧그림 도우미 (단위 → 픽셀, 면 그림의 왼쪽 위 기준)
def P(v): return int(round(v * D))
def rect(img, x0, y0, x1, y1, col, outline=None):
    d = ImageDraw.Draw(img)
    d.rectangle((P(x0), P(y0), max(P(x0), P(x1) - 1), max(P(y0), P(y1) - 1)), fill=col, outline=outline)
def hline(img, y, col, x0=0, x1=None):
    w = img.size[0]; d = ImageDraw.Draw(img)
    d.line((P(x0), P(y), (w - 1) if x1 is None else P(x1) - 1, P(y)), fill=col)
def vline(img, x, col, y0=0, y1=None):
    h = img.size[1]; d = ImageDraw.Draw(img)
    d.line((P(x), P(y0), P(x), (h - 1) if y1 is None else P(y1) - 1), fill=col)
def dot(img, x, y, col, r=0):
    d = ImageDraw.Draw(img)
    if r <= 0: d.point((P(x), P(y)), fill=col)
    else: d.ellipse((P(x) - r, P(y) - r, P(x) + r, P(y) + r), fill=col)
def ring(img, cx, cy, r, col, width=1):
    d = ImageDraw.Draw(img); d.ellipse((P(cx) - r, P(cy) - r, P(cx) + r, P(cy) + r), outline=col, width=width)


SEAM = (150, 148, 140, 255); DARK = (40, 42, 46, 255); CHROME = (200, 204, 210, 255)


# ------------------------------------------------------------------ 1 냉장고 (2칸)
def fridge_notes(img, w, h, b):
    rect(img, 3, 2, 6.5, 6.5, (236, 232, 210, 255)); [hline(img, 3 + i, (120, 120, 140, 255), 3.5, 6) for i in range(3)]
    rect(img, 8, 3, 10.5, 5.5, (210, 90, 70, 255)); dot(img, 9.2, 4.2, (250, 230, 120, 255), 1)          # 아이 그림
    rect(img, 4.5, 1.6, 5.2, 2.3, (60, 120, 200, 255))                                                  # 자석
def door_edge(img, w, h, b):
    hline(img, 0, SEAM); hline(img, h / D - 0.5, (120, 118, 110, 255))

FRIDGE = [
    Box((1, 1.5, 3), (15, 31, 15), "enamel"),
    Box((1, 0, 2.5), (15, 1.5, 15), "dark", decal={"north": lambda i, w, h, b: [vline(i, 1 + k, (20, 20, 22, 255), 0.2, 1.3) for k in range(0, 14, 1)]}),
    Box((1.1, 1.6, 2.4), (14.9, 19.6, 3), "enamel", decal={"north": door_edge}),
    Box((1.1, 19.8, 2.4), (14.9, 30.9, 3), "enamel", decal={"north": fridge_notes}),
    Box((12, 9, 1.4), (13, 18, 2.4), "chrome"), Box((12, 21, 1.4), (13, 28, 2.4), "chrome"),
    Box((12.2, 17.2, 1.4), (12.8, 18, 2.4), "chrome"),
]

# ------------------------------------------------------------------ 2 가스레인지
def stove_front(img, w, h, b):
    rect(img, 0, 0, 14, 3, (196, 196, 190, 255))                         # 조작부 띠
    rect(img, 2, 5, 12, 12, (30, 30, 32, 255), outline=(90, 90, 92, 255)) # 오븐 창
    rect(img, 3, 6, 6, 7, (70, 74, 80, 255))                              # 반사
    hline(img, 12.8, SEAM)
def stove_top(img, w, h, b):
    rect(img, 0.3, 0.3, 13.7, 12.7, (34, 34, 36, 255))
    for cx, cy, r in ((4, 3.6, 5), (10, 3.6, 4), (4, 9.4, 4), (10, 9.4, 5)):
        ring(img, cx, cy, r, (110, 110, 114, 255), 2); ring(img, cx, cy, max(1, r - 3), (70, 70, 74, 255), 1)
    rect(img, 6.6, 11.5, 7.4, 12.3, (200, 60, 30, 255))                  # 불씨 표시등(꺼짐)
def backsplash(img, w, h, b):
    rect(img, 5.5, 0.6, 8.5, 2.2, (24, 40, 30, 255)); [dot(img, 6.1 + k * 0.6, 1.4, (60, 150, 90, 255)) for k in range(4)]

STOVE = [
    Box((1, 0, 2), (15, 14, 15), "enamel", decal={"north": stove_front, "up": stove_top}),
    Box((1, 14, 13), (15, 17, 15), "steel", decal={"north": backsplash}),
    Box((2.5, 9.6, 1.1), (13.5, 10.4, 1.9), "chrome"),
    Box((2.5, 9.6, 1.9), (3.3, 10.4, 2), "chrome"), Box((12.7, 9.6, 1.9), (13.5, 10.4, 2), "chrome"),
] + [Box((2.6 + i * 3, 12, 1.3), (4.0 + i * 3, 13.4, 2), "dark") for i in range(4)] + \
    [Box((x0, 14, z0), (x0 + 4.6, 14.6, z0 + 4.6), "steel_dark", faces=("north", "south", "east", "west", "up")) for x0, z0 in ((1.7, 3.3), (8.7, 3.3), (1.7, 9.0), (8.7, 9.0))]

# ------------------------------------------------------------------ 3 브라운관 TV
def static(img, w, h, b):
    r = random.Random(5); px = img.load()
    for y in range(h):
        for x in range(w):
            k = 22 + r.randint(0, 22) + (8 if y % 2 else 0)
            px[x, y] = (k, k + 4, k + 2, 255)
    d = ImageDraw.Draw(img); d.line((1, 2, w - 3, h - 2), fill=(120, 130, 125, 255))          # 금
    d.line((w // 2, 1, w // 2 + 3, h // 2), fill=(100, 110, 105, 255))
def tv_front(img, w, h, b):
    rect(img, 0.6, 0.6, 11.4, 9.4, (70, 66, 58, 255))
    for i in range(3): dot(img, 2 + i * 1.6, 10.2, (60, 60, 60, 255), 1)
    rect(img, 8.5, 9.8, 11, 10.5, (40, 40, 40, 255))

TV = [
    Box((2, 0, 4), (14, 11, 13.5), "beige", decal={"north": tv_front}),
    Box((4, 1.5, 13.5), (12, 9, 16), "beige"),
    Box((3, 1.4, 3.6), (13, 9.6, 4), "dark", decal={"north": static}),
    Box((7.5, 11, 9), (8.5, 11.6, 10), "dark"),
]

# ------------------------------------------------------------------ 4 컴퓨터 (모니터 + 키보드 + 마우스)
def monitor(img, w, h, b):
    rect(img, 0.5, 0.5, 11.5, 7.6, (14, 18, 22, 255))
    d = ImageDraw.Draw(img); d.line((P(2), P(1.5), P(6), P(6.5)), fill=(70, 84, 96, 255)); d.line((P(6), P(6.5), P(10.5), P(5)), fill=(60, 74, 86, 255))
    dot(img, 6, 7.9, (80, 200, 110, 255))
def keys(img, w, h, b):
    for r in range(3):
        for c in range(10):
            rect(img, 0.4 + c * 1.07, 0.5 + r * 1.1, 0.4 + c * 1.07 + 0.8, 0.5 + r * 1.1 + 0.8, (88, 90, 94, 255))

COMPUTER = [
    Box((5, 0, 9), (11, 0.6, 13), "dark"), Box((7.5, 0.6, 10.5), (8.5, 4, 11.5), "dark"),
    Box((2, 3, 9.5), (14, 11.4, 10.5), "black", decal={"north": monitor}),
    Box((2.5, 0, 2), (13.5, 0.6, 6), "gray", decal={"up": keys}),
    Box((14, 0, 3), (15.4, 0.5, 5), "gray"),
]

# ------------------------------------------------------------------ 5 서류 캐비닛
def cabinet_front(img, w, h, b):
    for yy in (5.3, 10.6): hline(img, yy, (70, 72, 76, 255))
    for yy in (1.3, 6.6):
        rect(img, 4.8, yy + 0.4, 7.2, yy + 1.6, (220, 216, 200, 255), outline=(90, 92, 96, 255))
def papers(img, w, h, b):
    r = random.Random(3)
    for i in range(6):
        x = 0.4 + i * 1.8; rect(img, x, 0.2, x + 1.2, h / D - 0.3, (236, 232, 220, 255) if i % 2 else (210, 196, 150, 255))
        if r.random() < 0.5: rect(img, x, 0.2, x + 1.2, 0.6, (200, 70, 60, 255))

FILING = [
    Box((2, 0, 2), (14, 16, 15), "gray", decal={"north": cabinet_front}),
    Box((2.3, 11.2, 0.4), (13.7, 15.6, 2), "gray", decal={"up": papers}),           # 반쯤 열린 맨 위 서랍
    Box((6, 13, -0.4), (10, 13.8, 0.4), "chrome"),
    Box((6, 8, 1.2), (10, 8.8, 2), "chrome"), Box((6, 2.8, 1.2), (10, 3.6, 2), "chrome"),
]

# ------------------------------------------------------------------ 6 사무용 의자
def stitch(img, w, h, b):
    hline(img, h / D / 2, (40, 42, 50, 255))
OFFICE_CHAIR = [
    Box((2.5, 0.6, 7.3), (13.5, 1.4, 8.7), "dark"), Box((7.3, 0.6, 2.5), (8.7, 1.4, 13.5), "dark"),
    Box((2, 0, 7), (3.4, 1, 9), "rubber"), Box((12.6, 0, 7), (14, 1, 9), "rubber"),
    Box((7, 0, 2), (9, 1, 3.4), "rubber"), Box((7, 0, 12.6), (9, 1, 14), "rubber"),
    Box((7.4, 1.4, 7.4), (8.6, 6, 8.6), "chrome"),
    Box((3, 6, 3), (13, 8, 13), "fabric", decal={"up": stitch}),
    Box((7, 7, 12.6), (9, 12, 13.8), "dark"),
    Box((3.5, 9.5, 12.4), (12.5, 18, 13.8), "fabric", decal={"north": stitch}),
    Box((2, 8, 5), (3, 8.6, 11), "dark"), Box((13, 8, 5), (14, 8.6, 11), "dark"),
    Box((2.3, 6.5, 8), (2.8, 8, 9), "dark"), Box((13.2, 6.5, 8), (13.7, 8, 9), "dark"),
]

# ------------------------------------------------------------------ 7 정수기 (2칸, 물 / 빈 통)
def cooler_front(img, w, h, b):
    rect(img, 1, 3, 9, 9.5, (196, 198, 196, 255), outline=(150, 152, 150, 255))   # 컵 받이 오목
    rect(img, 3.2, 10.6, 6.8, 11.8, (40, 120, 70, 255)); dot(img, 5, 11.2, (140, 240, 170, 255))   # 작은 표시창
COOLER = [
    Box((3, 0, 3), (13, 17, 13), "enamel_clean", decal={"north": cooler_front}),
    Box((4, 6.6, 2.2), (12, 7.2, 3), "dark"),
    Box((4.8, 11.5, 2), (6.4, 13, 3), "red"), Box((9.6, 11.5, 2), (11.2, 13, 3), "blue_drum"),
    Box((5, 17, 5), (11, 18, 11), "steel"),
] + octagon(8, 8, 4.6, 18, 28.5, "water", tag="bottle", order=9) + [Box((6, 28.5, 6), (10, 29.4, 10), "water", tag="bottle", order=9)]

# ------------------------------------------------------------------ 8 자판기 (2칸, 채움 / 빔)
def vend_window(img, w, h, b, empty=False):
    rect(img, 4.5, 1.5, 14.5, 20, (18, 20, 26, 255))          # 안쪽 어둠 (그림 좌우 = 동→서)
    cols = [(210, 40, 40), (40, 110, 200), (240, 200, 40), (60, 170, 80), (240, 240, 240), (230, 110, 30)]
    r = random.Random(11)
    for row in range(5):
        y = 2.2 + row * 3.6
        hline(img, y + 3.0, (120, 124, 130, 255), 4.5, 14.5)
        for c in range(5):
            if empty and r.random() < 0.85: continue
            if not empty and r.random() < 0.12: continue
            x = 5.2 + c * 1.9; col = cols[(row * 2 + c) % len(cols)]
            rect(img, x, y + 0.6, x + 1.3, y + 3.0, col + (255,))
            rect(img, x + 0.25, y + 0.6, x + 0.6, y + 2.6, tuple(min(255, k + 60) for k in col) + (255,))
    rect(img, 4.5, 23.5, 14.5, 28.5, (20, 20, 22, 255)); hline(img, 24.5, (70, 70, 74, 255), 4.8, 14.2)   # 꺼내는 곳
def vend_panel(img, w, h, b, empty=False):
    rect(img, 0.4, 0.4, 2.6, 1.6, (20, 60, 30, 255) if not empty else (16, 18, 16, 255))
    if not empty: [dot(img, 0.8 + k * 0.45, 1.0, (90, 230, 120, 255)) for k in range(4)]
    for r_ in range(4):
        for c in range(3): rect(img, 0.4 + c * 0.75, 2.4 + r_ * 0.9, 0.4 + c * 0.75 + 0.55, 2.4 + r_ * 0.9 + 0.6, (200, 200, 196, 255))
    rect(img, 1, 6.6, 2, 8.6, (14, 14, 14, 255)); rect(img, 0.6, 9.4, 2.4, 10.4, (30, 30, 32, 255))
def vend_header(img, w, h, b, empty=False):
    rect(img, 0, 0, 16, 2, (30, 30, 34, 255))
    d = ImageDraw.Draw(img); c = (250, 250, 250, 255) if not empty else (90, 90, 96, 255)
    for k in range(4):                                      # 물결 무늬(가상 상표 없음)
        x0 = P(2 + k * 3); d.arc((x0, 0, x0 + P(3), P(2.2)), 200, 340, fill=c)
VEND = [
    Box((0, 0, 3), (16, 31, 16), "red", decal={"north": vend_window}, tag="body"),
    Box((1.5, 2.5, 2.2), (11.5, 7.5, 3), "dark"),
    Box((12, 13, 2.4), (15, 24, 3), "dark", decal={"north": vend_panel}, tag="panel", glow={"north"}),
    Box((0, 29, 2.4), (16, 31, 3), "dark", decal={"north": vend_header}, tag="header", glow={"north"}),
    Box((1.5, 10, 2.3), (11.5, 28.5, 2.6), "glass_dirty", faces=("north", "south"), order=9),
]

# ------------------------------------------------------------------ 9 소화기
def ext_label(img, w, h, b, face="north"):
    if face != "north": return
    rect(img, 0.6, 3, w / D - 0.6, 6, (236, 232, 220, 255)); hline(img, 4.5, (40, 40, 40, 255), 1, w / D - 1)
EXT = octagon(8, 13, 2.3, 0, 9.5, "red", decal={"north": ext_label}) + [
    Box((7.2, 9.5, 12.2), (8.8, 10.8, 13.8), "dark"),
    Box((6.2, 10.8, 12.6), (9.6, 11.3, 13.4), "chrome"),
    Box((9.6, 6.5, 12.6), (10.3, 10.4, 13.3), "rubber"), Box((9.2, 5.2, 12.2), (10.7, 6.5, 13.7), "dark"),
    Box((7, 3, 15.3), (9, 8, 16), "dark"),
]

# ------------------------------------------------------------------ 10 비상구 표시등 (천장에 매다는 양면)
def exit_face(img, w, h, b):
    px = img.load()
    for y in range(h):
        for x in range(w): px[x, y] = (40, 200, 100, 255)
    d = ImageDraw.Draw(img)
    d.rectangle((P(1.2), P(0.9), P(4.4), P(4.6)), outline=(235, 255, 240, 255))    # 문틀
    d.rectangle((P(1.9), P(1.6), P(3.7), P(4.6)), fill=(235, 255, 240, 255))      # 열린 문
    d.line((P(5.6), P(2.75), P(10.4), P(2.75)), fill=(235, 255, 240, 255), width=2)   # 화살표
    d.polygon(((P(10.8), P(2.75)), (P(9.2), P(1.3)), (P(9.2), P(4.2))), fill=(235, 255, 240, 255))
EXIT_SIGN = [
    Box((2, 8, 7.2), (14, 13.5, 8.8), "white", decal={"north": exit_face, "south": exit_face}, glow={"north", "south"}),
    Box((3.8, 13.5, 7.6), (4.6, 16, 8.4), "steel_dark"), Box((11.4, 13.5, 7.6), (12.2, 16, 8.4), "steel_dark"),
]

# ------------------------------------------------------------------ 11 천장 형광등 (꺼짐 / 켜짐)
def tube(img, w, h, b, lit=False):
    c = (255, 252, 236, 255) if lit else (150, 152, 150, 255)
    rect(img, 0, 0, w / D, h / D, (226, 226, 222, 255) if lit else (120, 122, 122, 255))
    for yy in (1.2, 3.4): rect(img, 0.4, yy, w / D - 0.4, yy + 0.9, c)
CEIL = [
    Box((1, 15, 5), (15, 16, 11), "lgray"),
    Box((1.5, 14.3, 5.5), (14.5, 15, 10.5), "lgray", decal={"down": tube}, tag="diff", glow=False),
]

# ------------------------------------------------------------------ 12 쓰레기봉투
def sheen(w, h, face, box, seed):
    img = solid((28, 28, 31), 3, 0.9, 0.0)(w, h, face, box, seed)
    r = random.Random(seed); d = ImageDraw.Draw(img)
    for _ in range(max(2, w // 4)):
        x = r.randrange(w); y = r.randrange(h); d.line((x, y, x + r.randint(1, 3), y + r.randint(2, 5)), fill=(70, 72, 80, 255))
    return img
MATS["trashbag"] = sheen
TRASH = [
    Box((1, 0, 1), (8, 6, 8), "trashbag", rot=22.5), Box((4, 6, 4), (5, 7.4, 5), "trashbag", rot=22.5),
    Box((7, 0, 6), (15, 7, 14), "trashbag", rot=-22.5), Box((10.5, 7, 9.5), (11.5, 8.4, 10.5), "trashbag", rot=-22.5),
    Box((2, 0, 9), (8, 4.5, 15), "trashbag"), Box((9, 0, 1.5), (13, 2.5, 5), "cardboard"),
]

# ------------------------------------------------------------------ 13 원심분리기
def cf_panel(img, w, h, b):
    rect(img, 1, 0.5, 6, 1.6, (16, 30, 22, 255)); [dot(img, 1.6 + k * 0.7, 1.05, (100, 230, 140, 255)) for k in range(5)]
    for k in range(3): dot(img, 8 + k * 1.6, 1.05, (200, 60, 50, 255) if k == 0 else (90, 90, 96, 255), 1)
CENTRIFUGE = [
    Box((2, 0, 4), (14, 6, 14), "enamel_clean"),
    Box((2, 0, 1.5), (14, 3.5, 4), "lgray", decal={"north": cf_panel, "up": cf_panel}),
] + octagon(8, 9, 4.6, 6, 7.6, "lgray") + [Box((7.2, 7.6, 8.2), (8.8, 8.2, 9.8), "dark")]

# ------------------------------------------------------------------ 14 현미경
MICRO = [
    Box((4, 0, 4), (12, 1.4, 13), "enamel_clean"),
    Box((6.6, 1.4, 10.4), (9.4, 10.5, 12.4), "enamel_clean"),
    Box((5, 5, 4.5), (11, 5.7, 10.4), "dark"),
    Box((7, 6.6, 6), (9, 8, 8), "chrome"), Box((7.6, 5.7, 6.6), (8.4, 6.6, 7.4), "chrome"),
    Box((7, 8, 6.4), (9, 12.5, 8.4), "enamel_clean"),
    Box((7, 10.5, 8.4), (9, 12.5, 10.4), "enamel_clean"),
    Box((7.4, 12.5, 6.8), (8.6, 14.8, 8), "dark"),
    Box((5.4, 3.6, 10.6), (6.6, 4.8, 11.8), "dark"), Box((9.4, 3.6, 10.6), (10.6, 4.8, 11.8), "dark"),
    Box((7.4, 1.4, 6), (8.6, 1.8, 7.2), "white"),
]

# ------------------------------------------------------------------ 15 배양 용기 (2칸, 빛남)
def cap_label(img, w, h, b):
    rect(img, 4, 0.8, 10, 2.4, (214, 172, 30, 255)); [vline(img, 4.4 + k, (30, 30, 30, 255), 0.9, 2.3) for k in range(0, 6, 2)]
VAT = [
    Box((1, 0, 1), (15, 4, 15), "steel_dark", decal={"north": cap_label}),
    Box((1, 28, 1), (15, 32, 15), "steel_dark"),
    Box((14, 29, 6.8), (16, 31, 9.2), "steel"), Box((0, 29, 6.8), (1, 31, 9.2), "steel"),
    Box((6.5, 4, 1.4), (9.5, 5, 2.4), "dark"),
] + octagon(8, 8, 2.2, 9, 21, "culture_dark", order=7) + [setattr(b_, "glow", True) or b_ for b_ in octagon(8, 8, 5.4, 4.2, 26.5, "culture", order=8)] \
    + octagon(8, 8, 6.1, 4, 28, "glass", order=9)

# ------------------------------------------------------------------ 16 생물 폐기물 통
def trefoil(img, w, h, b):
    cx, cy = w / D / 2, 4.6
    rect(img, 0, h / D - 2.2, w / D, h / D - 1.2, (30, 30, 30, 255))
    for k in range(0, int(w / D), 2): rect(img, k, h / D - 2.2, k + 1, h / D - 1.2, (214, 172, 30, 255))
    d = ImageDraw.Draw(img)
    for a in (90, 210, 330):
        x = cx + 1.25 * math.cos(math.radians(a)); y = cy - 1.25 * math.sin(math.radians(a))
        d.ellipse((P(x) - 3, P(y) - 3, P(x) + 3, P(y) + 3), outline=(20, 20, 20, 255), width=1)
    d.ellipse((P(cx) - 1, P(cy) - 1, P(cx) + 1, P(cy) + 1), fill=(20, 20, 20, 255))
    ring(img, cx, cy, 5, (20, 20, 20, 255), 1)
BIN = [
    Box((3, 0, 3), (13, 11, 13), "yellow", decal={"north": trefoil}),
    Box((2.6, 11, 2.6), (13.4, 12.4, 13.4), "yellow"),
    Box((6, 0, 1.6), (10, 0.8, 3), "dark"), Box((7, 12.4, 3), (9, 12.9, 4), "dark"),
]

# ------------------------------------------------------------------ 17 의약품 보관함 (벽걸이)
def med_door(img, w, h, b):
    cx, cy = w / D / 2, h / D / 2
    rect(img, cx - 1, cy - 3, cx + 1, cy + 3, (40, 160, 80, 255)); rect(img, cx - 3, cy - 1, cx + 3, cy + 1, (40, 160, 80, 255))
    hline(img, 0.4, SEAM)
MED = [
    Box((2, 2, 12), (14, 14, 16), "enamel_clean"),
    Box((2.3, 2.3, 11.4), (13.7, 13.7, 12), "white", decal={"north": med_door}),
    Box((12.2, 7, 10.8), (12.9, 9.5, 11.4), "chrome"),
]

# ------------------------------------------------------------------ 18 드럼통
def drum_side(img, w, h, b):
    for yy in (4.5, 11): hline(img, yy, (20, 30, 50, 255)); hline(img, yy + 0.5, (90, 120, 170, 255))
def drum_top(img, w, h, b):
    ring(img, w / D / 2, h / D / 2, int(w / 2) - 1, (24, 40, 70, 255), 1)
    dot(img, w / D * 0.3, h / D * 0.35, (20, 20, 24, 255), 1); dot(img, w / D * 0.7, h / D * 0.65, (20, 20, 24, 255), 2)
DRUM = octagon(8, 8, 7, 0, 16, "blue_drum", decal={"north": drum_side, "up": drum_top})
for bx in DRUM[1:]: bx.decal = {"north": drum_side, "south": drum_side, "east": drum_side, "west": drum_side}
DRUM[0].decal = {"north": drum_side, "south": drum_side, "east": drum_side, "west": drum_side, "up": drum_top}

# ------------------------------------------------------------------ 19 공구함
def drawers(img, w, h, b):
    ys = [1.5, 3.5, 5.5, 8, 10.5]
    for y in ys: hline(img, y, (90, 20, 18, 255))
    rect(img, 1, 11.6, 5, 12.6, (230, 228, 220, 255))
TOOL = [
    Box((1, 1.5, 3), (15, 13, 14), "red", decal={"north": drawers}),
    Box((1, 13, 3), (15, 15, 14), "red"), Box((1.3, 15, 3.3), (14.7, 15.4, 13.7), "rubber"),
    Box((15, 8, 6), (16, 9, 11), "chrome"), Box((15, 8, 5.5), (15.6, 9, 6), "chrome"), Box((15, 8, 11), (15.6, 9, 11.5), "chrome"),
] + [Box((4, 2.2 + i * 2.1 if i < 3 else (8.8 if i == 3 else 11.2), 2.4), (12, (2.2 + i * 2.1 if i < 3 else (8.8 if i == 3 else 11.2)) + 0.6, 3), "chrome") for i in range(5)] + \
    [Box((x, 0, z), (x + 1.6, 1.5, z + 1.6), "rubber") for x in (1.6, 12.8) for z in (3.6, 11.8)]

# ------------------------------------------------------------------ 20 철제 선반
SHELF = [Box((x, 0, z), (x + 1, 16, z + 1), "steel_dark") for x in (1, 14) for z in (2, 13)] + \
    [Box((1, y, 2), (15, y + 0.6, 14), "steel") for y in (1, 8, 15.2)] + [
    Box((2.5, 1.6, 4), (7.5, 6.5, 12), "cardboard"), Box((8.5, 1.6, 5), (13.5, 5.2, 11), "cardboard"),
    Box((9, 8.6, 4), (14, 12.8, 10), "cardboard"),
] + octagon(4.2, 7, 1.6, 8.6, 11.4, "blue_drum") + octagon(6.6, 10, 1.6, 8.6, 11.4, "red")


# ================================================================== 3단계 리워크
def _crt_front(img, w, h, b):
    rect(img, 0, 0, w / D, h / D, (196, 186, 160, 255))
    rect(img, 1.1, 0.9, w / D - 1.1, h / D - 2.6, (150, 140, 118, 255))
    rect(img, 1.5, 1.3, w / D - 1.5, h / D - 3.0, (40, 40, 38, 255))
    hline(img, h / D - 1.4, (150, 140, 118, 255), 1, w / D - 1)
    for i in range(3): dot(img, w / D - 2.2 - i * 1.6, h / D - 0.9, (70, 66, 58, 255), 1)
    dot(img, 1.6, h / D - 0.9, (200, 60, 40, 255))
def _vents(img, w, h, b):
    for k in range(2, int(w / D) - 1, 1): vline(img, k, (150, 140, 118, 255), 1, h / D * 0.5)
TV = [
    Box((1.5, 1, 3), (14.5, 12.5, 5), "beige", decal={"north": _crt_front}),
    Box((3.0, 3.6, 2.6), (13, 10.9, 3), "dark", decal={"north": static}),
    Box((2.5, 1.5, 5), (13.5, 12, 9.5), "beige", decal={"up": _vents}),
    Box((4, 2.5, 9.5), (12, 11, 13), "beige", decal={"up": _vents}),
    Box((5.5, 3.5, 13), (10.5, 9.5, 15), "beige"),
    Box((4, 0, 4), (12, 1, 12), "dark"),
    Box((11.3, 1.4, 2.6), (12.3, 2.4, 3), "steel_dark"), Box((9.8, 1.4, 2.6), (10.8, 2.4, 3), "steel_dark"),
    Box((6.4, 12.5, 7.5), (9.6, 13.2, 9.5), "dark"),
    Box((6.9, 13.2, 8.2), (7.4, 16, 8.7), "chrome"), Box((8.6, 13.2, 8.2), (9.1, 16, 8.7), "chrome"),
]
def tube(img, w, h, b, lit=False):
    c = (255, 252, 236, 255) if lit else (150, 152, 150, 255)
    rect(img, 0, 0, w / D, h / D, (230, 230, 226, 255) if lit else (120, 122, 122, 255))
    for yy in (1.0, 3.6): rect(img, 0.4, yy, w / D - 0.4, yy + 1.2, c)
    g = (186, 188, 186, 255) if lit else (92, 94, 96, 255)                     # 루버 격자
    for xx in range(2, int(w / D), 2): vline(img, xx, g)
    hline(img, h / D / 2, g)
CEIL = [
    Box((1, 15.4, 4.4), (15, 16, 11.6), "lgray"),
    Box((1, 14.4, 4.4), (15, 15.4, 5.0), "lgray"), Box((1, 14.4, 11.0), (15, 15.4, 11.6), "lgray"),
    Box((1, 14.4, 5.0), (1.6, 15.4, 11.0), "lgray"), Box((14.4, 14.4, 5.0), (15, 15.4, 11.0), "lgray"),
    Box((1.6, 14.8, 5.0), (14.4, 15.4, 11.0), "lgray", decal={"down": tube}, tag="diff", glow=False),
]

# name, boxes, tall, render, variants, 한국어, 영어
ALL = [
    ("fridge", FRIDGE, True, "", None, "냉장고", "Refrigerator"),
    ("stove", STOVE, False, "", None, "가스레인지", "Gas Stove"),
    ("crt_tv", TV, False, "", None, "브라운관 TV", "CRT Television"),
    ("computer", COMPUTER, False, "", None, "사무용 컴퓨터", "Office Computer"),
    ("filing_cabinet", FILING, False, "", None, "서류 캐비닛", "Filing Cabinet"),
    ("office_chair", OFFICE_CHAIR, False, "", None, "사무용 의자", "Office Chair"),
    ("water_cooler", COOLER, True, "minecraft:translucent", {"_empty": {"mat": {"bottle": "glass_dirty"}}}, "정수기", "Water Cooler"),
    ("vending_machine", VEND, True, "minecraft:translucent",
     {"_empty": {"decal": {"body": {"north": lambda i, w, h, b: vend_window(i, w, h, b, True)},
                           "panel": {"north": lambda i, w, h, b: vend_panel(i, w, h, b, True)},
                           "header": {"north": lambda i, w, h, b: vend_header(i, w, h, b, True)}}, "glow": {"panel": False, "header": False}}}, "자판기", "Vending Machine"),
    ("fire_extinguisher", EXT, False, "", None, "소화기", "Fire Extinguisher"),
    ("exit_sign", EXIT_SIGN, False, "", None, "비상구 표시등", "Exit Sign"),
    ("ceiling_light", CEIL, False, "", {"_lit": {"decal": {"diff": {"down": lambda i, w, h, b: tube(i, w, h, b, True)}}, "glow": {"diff": {"down"}}}}, "천장 형광등", "Ceiling Light"),
    ("trash_bags", TRASH, False, "", None, "쓰레기봉투 더미", "Trash Bags"),
    ("centrifuge", CENTRIFUGE, False, "", None, "원심분리기", "Centrifuge"),
    ("microscope", MICRO, False, "", None, "현미경", "Microscope"),
    ("culture_vat", VAT, True, "minecraft:translucent", None, "배양 용기", "Culture Vat"),
    ("biohazard_bin", BIN, False, "", None, "생물 폐기물 통", "Biohazard Bin"),
    ("medicine_cabinet", MED, False, "", None, "의약품 보관함", "Medicine Cabinet"),
    ("oil_drum", DRUM, False, "", None, "드럼통", "Oil Drum"),
    ("tool_chest", TOOL, False, "", None, "공구함", "Tool Chest"),
    ("metal_shelf", SHELF, False, "", None, "철제 선반", "Metal Shelf"),
]

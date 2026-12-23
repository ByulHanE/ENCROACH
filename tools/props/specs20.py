"""20차 오브젝트 (요구 #199 정읍 양·한옥 저택): 한옥 별채 살림 — 전부 오리지날.
 소반(둥근 상) · 방석 · 6폭 병풍(산수 먹그림) · 장독(옹기 항아리) · 석등 · 반닫이(놋쇠 장식 궤)
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽)."""
import math, random
from PIL import ImageDraw
from core import Box, DH, MATS, solid, octagon
import specs2, specs6, specs8, specs11, specs16, specs17                                                   # 재질 (walnut · paper 등)
from specs17 import hires

MATS.update({
    "soban_wood": solid((128, 82, 44), 4, 0.86, 0.01),
    "soban_dark": solid((84, 52, 30), 4, 0.86, 0.01),
    "cushion_red": solid((150, 34, 40), 4, 0.9, 0.01),
    "cushion_gold": solid((206, 164, 70), 3, 0.9, 0.0),
    "cushion_navy": solid((32, 44, 86), 4, 0.9, 0.01),
    "onggi": solid((82, 50, 32), 5, 0.82, 0.02),
    "onggi_glaze": solid((62, 38, 26), 4, 0.84, 0.01),
    "granite_lantern": solid((156, 154, 146), 7, 0.84, 0.06),
    "hanji": solid((236, 228, 206), 2, 0.95, 0.0),
    "brass": solid((198, 160, 74), 4, 0.84, 0.01, brushed=True),
    "screen_frame": solid((60, 36, 24), 3, 0.86, 0.0),
})


# ------------------------------------------------------------------ 소반: 둥근(팔각) 상판 · 테 · 휜 다리 넷 · 아래 가로대
SOBAN = (octagon(8, 8, 6.6, 7, 8.2, "soban_wood") + octagon(8, 8, 6.9, 7.8, 8.6, "soban_dark") + octagon(8, 8, 6.0, 6.2, 7, "soban_dark")
         + [Box((x - 0.6, 0, z - 0.6), (x + 0.6, 6.2, z + 0.6), "soban_dark") for x, z in ((4, 4), (12, 4), (4, 12), (12, 12))]
         + [Box((x - 0.9, 0, z - 0.9), (x + 0.9, 0.8, z + 0.9), "soban_dark") for x, z in ((3.4, 3.4), (12.6, 3.4), (3.4, 12.6), (12.6, 12.6))]
         + [Box((4, 2, 3.6), (12, 2.8, 4.4), "soban_dark"), Box((4, 2, 11.6), (12, 2.8, 12.4), "soban_dark")])


# ------------------------------------------------------------------ 방석: 네모 솜방석 + 금색 테 + 가운데 매듭
def cushion_top(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w - 1, h - 1), outline=(206, 164, 70, 255), width=max(2, w // 14))
    c = w / 2
    for r in (w * 0.18, w * 0.1):
        d.ellipse((c - r, c - r, c + r, c + r), outline=(206, 164, 70, 255), width=max(1, w // 40))
    for k in range(8):                                                                    # 여덟 갈래 꽃무늬
        a = k * math.pi / 4; x, y = c + math.cos(a) * w * 0.3, c + math.sin(a) * w * 0.3
        d.ellipse((x - w * 0.035, y - w * 0.035, x + w * 0.035, y + w * 0.035), fill=(226, 190, 96, 255))
BANGSEOK = [Box((2, 0, 2), (14, 2.2, 14), hires("cushion_red", cushion_top, faces=("up",))),
            Box((1.6, 0, 1.6), (14.4, 1.2, 14.4), "cushion_gold"), Box((7.2, 2.2, 7.2), (8.8, 2.8, 8.8), "cushion_gold")]
BANGSEOK_NAVY = [Box((2, 0, 2), (14, 2.2, 14), hires("cushion_navy", cushion_top, faces=("up",))),
                 Box((1.6, 0, 1.6), (14.4, 1.2, 14.4), "cushion_gold"), Box((7.2, 2.2, 7.2), (8.8, 2.8, 8.8), "cushion_gold")]


# ------------------------------------------------------------------ 8폭 병풍 (3×2칸): 접힌 지그재그 + 산수(먼 산 · 소나무 · 달) 먹그림, 폭마다 다른 장면
def panel_painter(k):
    def paint(img, face):
        w, h = img.size; d = ImageDraw.Draw(img); rnd = random.Random(k * 31 + 7)
        d.rectangle((0, 0, w, h), fill=(236, 228, 206, 255))
        m = max(2, w // 10)
        d.rectangle((0, 0, w - 1, h - 1), outline=(120, 70, 40, 255), width=m)               # 비단 테두리
        ink = (40, 40, 44, 255); wash = (150, 150, 150, 255)
        base = h * 0.78
        for layer, col in ((0.42, wash), (0.62, ink)):                                    # 먼 산 · 가까운 산
            pts = [(m, base)]
            for i in range(7):
                x = m + (w - 2 * m) * i / 6
                y = h * layer + rnd.uniform(-h * 0.1, h * 0.08) + (h * 0.1 if i in (0, 6) else 0)
                pts.append((x, y))
            pts.append((w - m, base)); d.polygon(pts, fill=col)
        if k in (0, 3):                                                                   # 달
            r = w * 0.12; d.ellipse((w * 0.62 - r, h * 0.16 - r, w * 0.62 + r, h * 0.16 + r), fill=(250, 246, 230, 255), outline=wash)
        if k in (1, 4):                                                                   # 소나무
            tx = w * (0.3 + 0.4 * rnd.random())
            d.line((tx, base, tx + w * 0.04, h * 0.4), fill=ink, width=max(2, w // 22))
            for j in range(3):
                yy = h * (0.42 + j * 0.1)
                d.ellipse((tx - w * 0.2, yy - h * 0.03, tx + w * 0.24, yy + h * 0.03), fill=(56, 74, 52, 255))
        if k in (2, 5):                                                                   # 물 위 돛단배
            d.line((m, h * 0.84, w - m, h * 0.84), fill=wash, width=1)
            bx = w * 0.45; d.polygon([(bx, h * 0.83), (bx + w * 0.2, h * 0.83), (bx + w * 0.16, h * 0.86), (bx + w * 0.04, h * 0.86)], fill=ink)
            d.line((bx + w * 0.1, h * 0.83, bx + w * 0.1, h * 0.72), fill=ink, width=1)
        d.rectangle((w * 0.12, h * 0.06, w * 0.2, h * 0.3), fill=(176, 40, 36, 255))     # 낙관 (붉은 도장)
    return paint
BYEONGPUNG = []
for k in range(8):
    x0 = 2 + k * 5.5; x1 = x0 + 5.5
    z = 6.6 if k % 2 == 0 else 8.4
    BYEONGPUNG += [Box((x0, 1.5, z), (x1, 26, z + 1), hires("hanji", panel_painter(k % 6), faces=("north",))),
                   Box((x0, 26, z - 0.2), (x1, 27, z + 1.2), "screen_frame"), Box((x0, 0, z - 0.2), (x1, 1.5, z + 1.2), "screen_frame"),
                   Box((x0, 0, z - 0.3), (x0 + 0.5, 27, z + 1.3), "screen_frame")]
BYEONGPUNG.append(Box((45.5, 0, 6.3), (46, 27, 7.9), "screen_frame"))


# ------------------------------------------------------------------ 장독 (옹기 항아리): 부푼 배 · 좁은 어깨 · 뚜껑 + 손잡이, 윗면 유약 줄
def jar(scale=1.0):
    s = scale; out = []
    for y0, y1, r in ((0, 1.2, 4.2), (1.2, 3, 5.6), (3, 6, 6.6), (6, 9.5, 7.0), (9.5, 11.5, 6.4), (11.5, 12.6, 5.2), (12.6, 13.4, 4.2)):
        out += octagon(8, 8, r * s, y0 * s, y1 * s, "onggi" if y1 < 9.5 else "onggi_glaze")
    out += octagon(8, 8, 4.8 * s, 13.4 * s, 14.2 * s, "onggi_glaze") + octagon(8, 8, 1.4 * s, 14.2 * s, 15.2 * s, "onggi")
    out += octagon(8, 8, 7.1 * s, 7.6 * s, 8.0 * s, "onggi_glaze")                      # 배 둘레 유약 띠
    return out
JANGDOK = jar(1.0)
JANGDOK_SMALL = jar(0.72)


# ------------------------------------------------------------------ 석등 (1×2칸): 팔각 받침 · 기둥 · 받침돌 · 화사석(불창 4, 은은한 빛) · 팔각 지붕 · 보주
LANTERN_STONE = (octagon(8, 8, 6.2, 0, 2.4, "granite_lantern") + octagon(8, 8, 4.6, 2.4, 4, "granite_lantern")
                 + octagon(8, 8, 2.2, 4, 14, "granite_lantern") + octagon(8, 8, 5.4, 14, 16.4, "granite_lantern")
                 + octagon(8, 8, 3.8, 16.4, 23, "granite_lantern")
                 + [Box((5.6, 17.4, 4.0), (10.4, 22, 12.0), "hanji", glow=True), Box((4.0, 17.4, 5.6), (12.0, 22, 10.4), "hanji", glow=True)]
                 + octagon(8, 8, 7.0, 23, 24.4, "granite_lantern") + octagon(8, 8, 5.2, 24.4, 25.8, "granite_lantern")
                 + octagon(8, 8, 2.6, 25.8, 27, "granite_lantern") + octagon(8, 8, 1.6, 27, 29.4, "granite_lantern"))


# ------------------------------------------------------------------ 반닫이 (놋쇠 장식 궤): 앞판 위쪽 반이 열리는 문 · 경첩 · 자물쇠 앞바탕
def bandaji_front(img, face):
    w, h = img.size; d = ImageDraw.Draw(img); g = (198, 160, 74, 255); u = w / 16
    d.rectangle((u, h * 0.08, w - u, h * 0.5), outline=(50, 30, 18, 255), width=max(1, int(u * 0.4)))   # 위 반 문짝
    for x in (w * 0.22, w * 0.78):                                                                       # 경첩 (나비 모양)
        d.polygon([(x - u * 1.4, h * 0.5), (x + u * 1.4, h * 0.5), (x + u * 0.8, h * 0.66), (x - u * 0.8, h * 0.66)], fill=g)
    cx = w / 2                                                                                            # 자물쇠 앞바탕 (둥근 판)
    d.ellipse((cx - u * 2.2, h * 0.16, cx + u * 2.2, h * 0.16 + u * 4.4), fill=g)
    d.rectangle((cx - u * 0.4, h * 0.3, cx + u * 0.4, h * 0.42), fill=(60, 40, 20, 255))
    for x in (u * 1.6, w - u * 1.6):                                                                      # 모서리 감잡이
        for y in (h * 0.1, h * 0.86):
            d.rectangle((x - u * 0.9, y - u * 0.6, x + u * 0.9, y + u * 0.6), fill=g)
BANDAJI = [Box((1, 1.4, 3), (15, 12.6, 14), hires("walnut", bandaji_front, faces=("north",))),
           Box((0.6, 12.6, 2.6), (15.4, 13.4, 14.4), "soban_dark"),
           Box((1.2, 0, 3.2), (2.6, 1.4, 4.6), "soban_dark"), Box((13.4, 0, 3.2), (14.8, 1.4, 4.6), "soban_dark"),
           Box((1.2, 0, 12.4), (2.6, 1.4, 13.8), "soban_dark"), Box((13.4, 0, 12.4), (14.8, 1.4, 13.8), "soban_dark")]

ALL20 = [
    ("soban_table", SOBAN, (1, 1, 1), "", "소반 (둥근 상)", "Round Low Table (Soban)", "facility"),
    ("bangseok_red", BANGSEOK, (1, 1, 1), "", "방석 (다홍)", "Floor Cushion (Crimson)", "facility"),
    ("bangseok_navy", BANGSEOK_NAVY, (1, 1, 1), "", "방석 (남색)", "Floor Cushion (Navy)", "facility"),
    ("byeongpung", BYEONGPUNG, (3, 2, 1), "", "8폭 산수 병풍", "Eight-Panel Folding Screen", "facility"),
    ("jangdok", JANGDOK, (1, 1, 1), "", "장독 (옹기 항아리)", "Onggi Storage Jar", "facility"),
    ("jangdok_small", JANGDOK_SMALL, (1, 1, 1), "", "작은 장독", "Small Onggi Jar", "facility"),
    ("stone_lantern", LANTERN_STONE, (1, 2, 1), "", "석등", "Stone Lantern", "street"),
    ("bandaji_chest", BANDAJI, (1, 1, 1), "", "반닫이 (놋쇠 장식 궤)", "Bandaji Chest", "facility"),
]

# ================================================================== 요구 #199-3 가구 배치 상세용 (모던 주택 · 한옥)
MATS.update({
    "sofa_gray": solid((132, 128, 122), 4, 0.88, 0.01), "sofa_cushion": solid((150, 146, 140), 4, 0.9, 0.0),
    "tv_black": solid((18, 18, 20), 1, 0.95, 0.0), "console_oak": solid((176, 140, 96), 4, 0.86, 0.01),
    "shower_tile": solid((226, 228, 226), 2, 0.92, 0.0), "lounger_white": solid((236, 234, 228), 2, 0.9, 0.01),
    "linen": solid((238, 234, 222), 2, 0.95, 0.0), "quilt_blue": solid((70, 96, 140), 4, 0.9, 0.0),
    "lamp_black": solid((30, 30, 32), 2, 0.9, 0.0), "bulb": solid((255, 236, 190), 1, 1.0, 0.0),
})
def screen_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(16, 18, 22, 255))
    d.polygon([(w * 0.55, 0), (w, 0), (w, h * 0.45)], fill=(40, 46, 56, 255))         # 반사
def tv_unit(n):
    """TV장 + 벽걸이 TV (n칸 폭, 정면 북쪽): 낮은 원목 장 · 검은 다리 · 위에 얇은 TV"""
    W = 16 * n
    b = [Box((0.5, 1, 9), (W - 0.5, 7, 15.5), "console_oak"), Box((0.5, 0, 9.5), (1.5, 1, 15), "lamp_black"), Box((W - 1.5, 0, 9.5), (W - 0.5, 1, 15), "lamp_black"),
         Box((1, 3.6, 8.8), (W - 1, 4, 9), "lamp_black")]
    tw = min(W - 4, 14 * n); x0 = (W - tw) / 2
    b += [Box((x0, 9, 13.2), (x0 + tw, 9 + tw * 0.42, 14.2), hires("tv_black", screen_face, faces=("north",))),
          Box((W / 2 - 2, 7, 13.6), (W / 2 + 2, 9, 14.6), "lamp_black")]
    return b
TV_CONSOLE = tv_unit(3)
TV_CONSOLE_SMALL = tv_unit(2)
SOFA_THREE = ([Box((0.5, 1, 2), (47.5, 6, 15), "sofa_gray"), Box((0.5, 6, 10), (47.5, 15, 15), "sofa_gray"),
               Box((0.5, 6, 2), (3, 11, 10), "sofa_gray"), Box((45, 6, 2), (47.5, 11, 10), "sofa_gray")]
              + [Box((3 + k * 14, 6, 2.5), (3 + k * 14 + 13.6, 8, 10), "sofa_cushion") for k in range(3)]
              + [Box((3.5 + k * 14, 8, 8.4), (3 + k * 14 + 13, 14, 10), "sofa_cushion") for k in range(3)]
              + [Box((x, 0, z), (x + 1.2, 1, z + 1.2), "lamp_black") for x in (1.5, 45.3) for z in (3, 13)])
BAR_STOOL = [Box((4, 10.5, 4), (12, 12.5, 12), "leather_black"), Box((7.2, 1.2, 7.2), (8.8, 10.5, 8.8), "chrome"), Box((4.5, 0, 4.5), (11.5, 1.2, 11.5), "chrome"),
             Box((5, 4.6, 5), (11, 5.2, 11), "chrome"), Box((6, 5.2, 6), (10, 4.6 + 0.6, 10), "chrome")]
SHOWER = [Box((0.5, 0, 0.5), (15.5, 1.2, 15.5), "shower_tile"), Box((15, 1.2, 0.5), (15.6, 30, 15.5), "shower_tile"),
          Box((0.4, 1.2, 0.4), (15, 30, 1), "door_glass"), Box((0.4, 1.2, 1), (1, 30, 15.5), "door_glass"),
          Box((0.2, 1.2, 0.2), (1.2, 30.4, 1.2), "chrome"), Box((0.2, 29.6, 0.2), (15.6, 30.4, 1.2), "chrome"),
          Box((13.8, 18, 7), (15, 26, 8), "chrome"), Box((9, 25.2, 5), (14, 26, 10), "chrome")]
SHOE_CABINET = [Box((1, 0, 4), (15, 13, 15.5), "paint_white"), Box((1.4, 0.6, 3.6), (7.8, 12.4, 4), "paint_white"), Box((8.2, 0.6, 3.6), (14.6, 12.4, 4), "paint_white"),
                Box((7, 5, 3.2), (7.6, 9, 3.6), "chrome"), Box((8.4, 5, 3.2), (9, 9, 3.6), "chrome"), Box((0.6, 13, 3.6), (15.4, 14, 15.8), "console_oak")]
CONSOLE_TABLE = [Box((1, 11, 9), (15, 12.4, 15.5), "console_oak"), Box((1.5, 0, 9.5), (2.5, 11, 10.5), "lamp_black"), Box((13.5, 0, 9.5), (14.5, 11, 10.5), "lamp_black"),
                 Box((1.5, 0, 14), (2.5, 11, 15), "lamp_black"), Box((13.5, 0, 14), (14.5, 11, 15), "lamp_black")] + octagon(11, 12.2, 2.2, 12.4, 17, "paint_white") + \
                [Box((9, 17, 10.4), (13, 22, 14), "leaves_green") if "leaves_green" in MATS else Box((9, 17, 10.4), (13, 22, 14), "dkgreen"), Box((3, 12.4, 11), (7, 13.4, 14), "paper")]
PENDANT = [Box((7.6, 9, 7.6), (8.4, 16, 8.4), "lamp_black"), Box((4, 4, 4), (12, 9, 12), "lamp_black"), Box((5, 3.4, 5), (11, 4, 11), "bulb", glow=True), Box((6.5, 16 - 0.6, 6.5), (9.5, 16, 9.5), "lamp_black")]
SUN_LOUNGER = ([Box((1.5, 4, 2), (14.5, 6, 30), "lounger_white"), Box((1.5, 6, 21), (14.5, 7, 30), "linen"),
                Box((1.5, 6, 30 - 9), (14.5, 7.4, 30), "linen")]
               + [Box((1.5, 6 + k * 2.2, 22 + k * 2.6), (14.5, 8.4 + k * 2.2, 25 + k * 2.6), "lounger_white") for k in range(3)]
               + [Box((x, 0, z), (x + 1.4, 4, z + 1.4), "chrome") for x in (2, 12.6) for z in (3, 27)] + [Box((3, 6, 4), (13, 7, 20), "linen")])
LONG_TABLE = ([Box((0.5, 13, 1), (47.5, 14.4, 15), "walnut")]
              + [Box((x, 0, z), (x + 1.6, 13, z + 1.6), "lamp_black") for x in (2, 44.4) for z in (2.5, 11.9)]
              + [Box((2, 11.4, 7.4), (46, 12.2, 8.6), "lamp_black")])
DRESSING = [Box((1, 0, 9), (15, 12, 15.5), "paint_white"), Box((1, 12, 9), (15, 13, 15.5), "console_oak"),
            Box((3, 13, 14.2), (13, 27, 15.2), "mirror"), Box((2.4, 13, 14), (13.6, 27.6, 15.4), "console_oak", faces=("east", "west", "up", "down")),
            Box((4, 0, 2), (12, 7, 8), "fabric_tan"), Box((4.6, 0, 2.6), (11.4, 0.6, 7.4), "chrome"), Box((5, 13, 10)  , (7, 15, 12), "plastic_white")]
YO = [Box((1, 0, 1), (15, 2, 31), "linen"), Box((1.2, 2, 1.2), (14.8, 3, 22), "quilt_blue"), Box((3, 2, 24), (13, 4.4, 30), "linen")]
SEOAN = [Box((1, 7, 3), (15, 8.4, 13), "soban_wood"), Box((1, 0, 3), (2.4, 7, 13), "soban_dark"), Box((13.6, 0, 3), (15, 7, 13), "soban_dark"),
         Box((2.4, 4, 3.2), (13.6, 7, 12.8), "soban_wood"), Box((7, 5, 2.8), (9, 6, 3.2), "brass"), Box((3, 8.4, 6), (7, 8.8, 10), "paper"), Box((10, 8.4, 6), (11, 11, 7), "soban_dark")]
LOW_TABLE_LONG = ([Box((2, 6.6, 2), (14, 8, 30), "soban_wood"), Box((1.6, 7.6, 1.6), (14.4, 8.4, 30.4), "soban_dark")]
                  + [Box((x, 0, z), (x + 1.4, 6.6, z + 1.4), "soban_dark") for x in (3, 11.6) for z in (3, 27.6)])

ALL20 += [
    ("sofa_three", SOFA_THREE, (3, 1, 1), "", "3인 소파", "Three-Seat Sofa", "facility"),
    ("tv_console", TV_CONSOLE, (3, 2, 1), "", "TV장 + TV (3칸)", "TV Console (Wide)", "facility"),
    ("tv_console_small", TV_CONSOLE_SMALL, (2, 2, 1), "", "TV장 + TV (2칸)", "TV Console", "facility"),
    ("bar_stool", BAR_STOOL, (1, 1, 1), "", "바 스툴", "Bar Stool", "facility"),
    ("shower_booth", SHOWER, (1, 2, 1), "minecraft:translucent", "샤워부스", "Shower Booth", "facility"),
    ("shoe_cabinet", SHOE_CABINET, (1, 1, 1), "", "신발장", "Shoe Cabinet", "facility"),
    ("console_table", CONSOLE_TABLE, (1, 1, 1), "", "콘솔 + 화분", "Console Table with Plant", "facility"),
    ("pendant_lamp", PENDANT, (1, 1, 1), "", "펜던트 조명", "Pendant Lamp", "facility"),
    ("sun_lounger", SUN_LOUNGER, (1, 1, 2), "", "선베드", "Sun Lounger", "facility"),
    ("dining_table_long", LONG_TABLE, (3, 1, 1), "", "긴 식탁 (3칸)", "Long Dining Table", "facility"),
    ("dressing_table", DRESSING, (1, 2, 1), "", "화장대 + 의자", "Dressing Table", "facility"),
    ("yo_bedding", YO, (1, 1, 2), "", "요 (바닥 침구)", "Floor Bedding (Yo)", "facility"),
    ("seoan_desk", SEOAN, (1, 1, 1), "", "서안 (좌식 책상)", "Low Writing Desk (Seoan)", "facility"),
    ("low_table_long", LOW_TABLE_LONG, (1, 1, 2), "", "좌탁 (긴 좌식 상)", "Long Low Table", "facility"),
]

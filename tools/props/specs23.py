"""23차 오브젝트 (요구 #205 확장판 · 개방감): 새솔빛여자고등학교 1.5배 판 학교 집기 — 전부 오리지날, 이 학교 공간 용도에 맞춰 새로 만듦.
테이블 · 의자는 각각 따로. 유리 들어간 것(음료 냉장고 · 약품장 · 시약장 · 배식대 가림막 · 민원 칸막이)은 반투명(셰이더에서 안이 비침).
기존 것 중 이 학교 전용으로 만들었던 칠판(class_board) · 교탁(teacher_lectern) · 사물함(school_locker) · 그랜드 피아노만 그대로 씀.
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽) = 쓰는 사람 쪽(의자는 앉아서 보는 쪽, 벽 붙이는 것은 뒤가 남쪽 z16). 여러 칸: x 0..16w, y 0..16h, z 0..16d."""
import random
from PIL import ImageDraw
from core import Box, MATS, solid
import specs22
from specs22 import legs, cyl, piped, books, screen_face, G, BOOKS
from specs17 import hires, txt
from specs21 import rounded

MATS.update({
    "sch_steel": solid((150, 156, 162), 3, 0.86, 0.01, brushed=True), "sch_steel_d": solid((88, 94, 100), 3, 0.86, 0.01),
    "sch_gray": solid((176, 180, 182), 3, 0.9, 0.01), "sch_gray_d": solid((120, 124, 128), 3, 0.9, 0.01),
    "sch_navy": solid((40, 56, 98), 3, 0.9, 0.0), "sch_brick": solid((152, 66, 50), 4, 0.88, 0.0),
    "sch_cream": solid((238, 230, 210), 3, 0.92, 0.0), "sch_ply": solid((214, 186, 140), 6, 0.86, 0.0),
    "sch_ply_edge": solid((178, 150, 104), 3, 0.86, 0.0), "sch_seat_r": solid((178, 46, 50), 3, 0.9, 0.0),
    "sch_seat_r_d": solid((128, 30, 34), 3, 0.9, 0.0), "sch_orange": solid((226, 120, 40), 3, 0.92, 0.0),
    "sch_mesh": solid((54, 58, 64), 6, 0.9, 0.0), "sch_epoxy": solid((34, 36, 38), 2, 0.94, 0.0),
    "sch_lab_w": solid((226, 228, 226), 2, 0.94, 0.0), "sch_green_b": solid((44, 86, 66), 3, 0.92, 0.0),
    "sch_cork": solid((176, 132, 84), 9, 0.84, 0.0), "sch_led": solid((60, 220, 120), 1, 1.0, 0.0),
    "sch_led_r": solid((230, 60, 50), 1, 1.0, 0.0), "sch_tray": solid((96, 132, 168), 2, 0.92, 0.0),
    "sch_rice": solid((244, 242, 236), 4, 0.9, 0.0), "sch_soup": solid((196, 84, 50), 4, 0.9, 0.0),
    "sch_kimchi": solid((190, 60, 40), 7, 0.86, 0.0), "sch_veg": solid((96, 150, 70), 7, 0.86, 0.0),
    "sch_curtain": solid((236, 240, 238), 3, 0.92, 0.0), "sch_mattress": solid((232, 236, 240), 2, 0.94, 0.0),
    "sch_sheet_b": solid((178, 206, 226), 2, 0.94, 0.0), "sch_leather_b": solid((92, 58, 40), 3, 0.9, 0.0),
    "sch_screen_w": solid((246, 246, 244), 1, 0.98, 0.0), "sch_board": solid((40, 70, 56), 4, 0.9, 0.0),
    "sch_cushion_r": solid((196, 52, 56), 4, 0.9, 0.0), "sch_cushion_d": solid((140, 34, 40), 3, 0.9, 0.0),
    "sch_birch": solid((222, 206, 164), 5, 0.88, 0.0), "sch_blue": solid((52, 104, 170), 3, 0.92, 0.0),
    "sch_globe": solid((70, 130, 190), 6, 0.9, 0.0), "sch_wood_red": solid((150, 70, 42), 5, 0.88, 0.0),
})
NUM = lambda: None


# ================================================================== 화장실
# 변기 칸 (1×2, 정면 = 칸 문): 양옆 흰 칸막이(받침 다리) · 자작나무 칸 문(위아래 틈) · 안쪽 양변기 · 휴지걸이 · 옷걸이 고리
def _stall():
    out = [Box((0, 1.6, 0.4), (1, 30, 16), "white"), Box((15, 1.6, 0.4), (16, 30, 16), "white"),
           Box((0.2, 0, 1), (0.8, 1.6, 2), "chrome"), Box((15.2, 0, 1), (15.8, 1.6, 2), "chrome"),
           Box((0, 30, 0.2), (16, 30.8, 1.2), "chrome"),                                                                 # 위 가로대
           Box((1.2, 2, 0.6), (14.8, 28.4, 1.4), "sch_birch"), Box((1, 2, 0.4), (1.4, 28.4, 1.6), "chrome"),
           Box((12.4, 14, 0.1), (14, 15.4, 0.6), "chrome"), Box((12.6, 16, 0.2), (13.8, 17, 0.6), "sch_led_r"),           # 손잡이 · 사용 표시
           Box((7, 24, 1.4), (9, 25, 2.4), "chrome")]                                                                    # 옷걸이 고리
    out += [Box((4.6, 0, 8.6), (11.4, 6, 14), "ceramic_w"), Box((4, 6, 6.2), (12, 8, 14.2), "ceramic_w"),
            Box((5, 7.4, 7), (11, 8.1, 13), "glass_dark"), Box((4.2, 8, 13.4), (11.8, 18, 15.8), "ceramic_w"),
            Box((5.6, 17, 13.8), (10.4, 17.6, 14.6), "chrome"),
            Box((1, 11, 9), (3.4, 14, 12), "chrome"), Box((1.2, 11.4, 9.4), (3, 13.6, 11.6), "paper")]                    # 휴지
    return out
STALL = _stall()

# 세면대 (1×2, 벽 붙음): 흰 인조대리석 상판 · 사각 도기 볼 · 자동 수전 · 아래 배관 덮개 · 위 거울(금속 테) · 물비누
def _school_basin():
    out = [Box((0, 12.6, 5), (16, 14, 16), "counter_white"), Box((0, 10.6, 13), (16, 12.6, 16), "counter_white"),
           Box((3, 10, 6.4), (13, 13.2, 12.6), "ceramic_w"), Box((4, 13.2, 7.4), (12, 13.4, 11.6), "glass_dark"),
           Box((7.2, 14, 12.4), (8.8, 17, 13.8), "chrome"), Box((7.2, 16.2, 10.4), (8.8, 17, 12.4), "chrome"),
           Box((7.6, 15.4, 12.2), (8.4, 15.8, 12.4), "lens_blue" if "lens_blue" in MATS else "glass_dark"),
           Box((6, 0, 11), (10, 10.6, 15), "chrome"), Box((12.4, 14, 12), (14.4, 18, 14), "plastic_white"),
           Box((12.9, 18, 12.6), (13.9, 19, 13.4), "chrome")]
    out += [Box((1.4, 19, 15.2), (14.6, 30, 15.6), "mirror"), Box((1, 18.6, 15.6), (15, 30.4, 16), "chrome")]
    return out
SCHOOL_BASIN = _school_basin()


# ================================================================== 매점
def _drink_fridge():
    rnd = random.Random(231)
    out = [Box((0, 0, 1.2), (16, 2.4, 16), "matte_black"), Box((0, 2.4, 1.6), (1, 46, 16), "sch_blue"), Box((15, 2.4, 1.6), (16, 46, 16), "sch_blue"),
           Box((0, 46, 1.2), (16, 48, 16), "sch_blue"), Box((1, 2.4, 15), (15, 46, 16), "white"),
           Box((1, 42, 1.4), (15, 45.6, 1.8), hires("sch_blue", lambda im, f: txt(im, "COLD DRINKS", im.size[0] / 2, im.size[1] / 2, im.size[1] * 0.6, (255, 255, 255, 255), maxw=im.size[0] * 0.9))),
           Box((1, 2.4, 1.2), (15, 41.6, 1.6), G, order=9), Box((13.4, 12, 0.6), (14.2, 34, 1.2), "chrome")]
    for y in (3, 13, 23, 33):                                                                                          # 칸 선반 + 음료 (유리문 너머 비침)
        out.append(Box((1, y - 0.4, 2), (15, y, 15), "steel"))
        x = 1.4
        while x < 14:
            r = rnd.choice((1.1, 1.3)); h = rnd.choice((5.5, 6.5, 7.5)); m = rnd.choice(["bottle0", "bottle1", "bottle2", "bottle3", "bottle5", "goods1", "goods6"])
            for z in (4.5, 9.5):
                out += cyl(x + r, z, r, y, y + h, m)
            x += 2 * r + 0.4
        out.append(Box((1, y + 8.6, 1.7), (15, y + 9, 2.2), "lamp_lit" if "lamp_lit" in MATS else "led_w", glow=True)) if y == 33 else None
    return out
DRINK_FRIDGE = _drink_fridge()

def _snack_shelf():
    rnd = random.Random(232)
    out = [Box((0.4, 0, 10), (15.6, 31, 16), "shelf_white"), Box((0, 0, 3), (0.6, 31, 16), "sch_gray"), Box((15.4, 0, 3), (16, 31, 16), "sch_gray"),
           Box((0.6, 0, 3), (15.4, 2, 10), "sch_gray")]
    for y in (2, 11, 20):
        out += [Box((0.6, y, 3), (15.4, y + 0.6, 10), "shelf_white"), Box((0.6, y + 0.6, 2.6), (15.4, y + 1.8, 3), "sch_orange")]   # 가격표 띠
        x = 1
        while x < 14.6:
            bw = rnd.choice((2.4, 3, 3.6)); bh = rnd.choice((4.4, 5.6, 6.8))
            out.append(Box((x, y + 0.6, 4), (min(x + bw, 15), y + 0.6 + bh, 9), rnd.choice(["pack0", "pack1", "pack2", "pack4", "pack5", "pack7", "pack8", "goods3"])))
            x += bw + 0.3
    out += [Box((0.6, 29, 2.6), (15.4, 31, 3.2), hires("sch_orange", lambda im, f: txt(im, "SNACK", im.size[0] / 2, im.size[1] / 2, im.size[1] * 0.7, (255, 255, 255, 255))))]
    return out
SNACK_SHELF = _snack_shelf()

def _snack_counter(pos):
    out = [Box((0, 0, 1.6), (16, 1, 15), "matte_black"), Box((0, 1, 1.2), (16, 14.6, 3), "sch_brick"),
           Box((0, 1, 3), (16, 14.6, 15), "shelf_white", faces=("south", "east", "west")),
           Box((0, 14.6, 0.6), (16, 15.8, 16), "oak_nat"), Box((0, 8, 0.9), (16, 8.6, 1.2), "sch_cream")]
    if pos:
        out += [Box((3, 15.8, 8), (13, 16.4, 13), "matte_black"), Box((7, 16.4, 11), (9, 19, 12), "matte_black"),
                Box((2.6, 18, 11.6), (13.4, 25, 12.4), hires("matte_black", screen_face, faces=("south",)), faces=("north", "south", "east", "west", "up")),
                Box((4, 15.8, 2.6), (8, 17, 6.6), "plastic_dark"), Box((4.4, 17, 3), (7.6, 17.4, 5), "screen"),
                Box((9.4, 15.8, 2), (14, 21, 6), "plastic_white"), Box((10, 21, 2.6), (13.4, 22, 5.4), "goods5")]   # 껌 진열 상자
    else:
        out += [Box((2, 15.8, 3), (7, 18, 8), "basket_blue" if "basket_blue" in MATS else "plastic_blue"), Box((2.6, 18, 3.6), (6.4, 19, 7.4), "pack3"),
                Box((9, 15.8, 4), (14, 16.4, 10), "paper")]
    return out
SNACK_COUNTER, SNACK_COUNTER_POS = _snack_counter(False), _snack_counter(True)


# ================================================================== 보건실
# 환자 침대 (1×2, 정면 = 발 쪽, 머리 남쪽): 흰 철제 프레임 · 바퀴 · 머리 쪽 등판 올림 · 흰 매트리스 · 하늘색 시트 · 베개 · 옆 접이 난간
def _inf_bed():
    out = [Box((1, 3, 1), (15, 5, 31), "white"), Box((1.6, 5, 1.6), (14.4, 8.6, 30.4), "sch_mattress"),
           Box((1.4, 8.6, 1.4), (14.6, 9.4, 20), "sch_sheet_b"), Box((1.2, 5, 1.2), (14.8, 9.2, 2), "sch_sheet_b"),
           Box((3, 8.6, 24), (13, 11, 29.4), "sch_mattress"), Box((2.8, 10.6, 23.8), (13.2, 11.2, 29.6), "white"),
           Box((0.6, 3, 30.6), (15.4, 20, 31.6), "white"), Box((0.6, 3, 0.4), (15.4, 13, 1.2), "white"),
           Box((2, 14, 30.4), (14, 18, 30.6), "sch_sheet_b")]                                                         # 머리판 · 발판
    for x in (1.5, 14.5):
        for z in (2.5, 29.5):
            out += [Box((x - 0.7, 1.4, z - 0.7), (x + 0.7, 3, z + 0.7), "chrome"), Box((x - 0.9, 0, z - 1.2), (x + 0.9, 1.4, z + 1.2), "rubber_k")]
    out += [Box((14.8, 9, 8), (15.4, 13, 24), "chrome"), Box((14.8, 12.6, 7.6), (15.4, 13.4, 24.4), "chrome")]       # 접이 난간 (한쪽)
    out += [Box((0.6, 9, 8), (1.2, 13, 24), "chrome"), Box((0.6, 12.6, 7.6), (1.2, 13.4, 24.4), "chrome")]
    return out
INF_BED = _inf_bed()

# 약품장 · 시약장 (1×3, 벽 붙음): 아래 철제 문 두 짝 · 위 유리문 두 짝(안 약병 비침) · 위 표지
def _glass_cab(kind):
    rnd = random.Random(240 + len(kind))
    body = "white" if kind == "med" else "sch_lab_w"
    out = [Box((0.4, 0, 3), (15.6, 1.2, 16), "matte_black"), Box((0.2, 1.2, 3), (15.8, 47, 16), body, faces=("south", "east", "west", "up", "down")),
           Box((0.4, 1.4, 2.6), (7.9, 16, 3), body), Box((8.1, 1.4, 2.6), (15.6, 16, 3), body),
           Box((6.6, 9, 2.2), (7.2, 13, 2.6), "chrome"), Box((8.8, 9, 2.2), (9.4, 13, 2.6), "chrome"),
           Box((0.2, 16, 2.6), (15.8, 17, 16), body), Box((0.2, 43.6, 2.4), (15.8, 47, 16), body),
           Box((0.6, 17, 2.8), (7.8, 43.4, 3.2), G, order=9), Box((8.2, 17, 2.8), (15.4, 43.4, 3.2), G, order=9),
           Box((0.2, 17, 2.6), (0.6, 43.6, 3.4), body), Box((7.8, 17, 2.6), (8.2, 43.6, 3.4), body), Box((15.4, 17, 2.6), (15.8, 43.6, 3.4), body),
           Box((6.8, 28, 2.4), (7.4, 32, 2.8), "chrome"), Box((8.6, 28, 2.4), (9.2, 32, 2.8), "chrome")]
    if kind == "med":
        def cross(im, f):
            w, h = im.size; d = ImageDraw.Draw(im); d.rectangle((0, 0, w, h), fill=(248, 248, 248, 255))
            d.rectangle((w * 0.08, h * 0.3, w * 0.22, h * 0.7), fill=(206, 40, 40, 255)); d.rectangle((w * 0.03, h * 0.42, w * 0.27, h * 0.58), fill=(206, 40, 40, 255))
            txt(im, "의약품", w * 0.62, h / 2, h * 0.55, (60, 60, 60, 255), maxw=w * 0.6)
        out.append(Box((1.4, 44.2, 2.2), (14.6, 46.4, 2.4), hires("white", cross)))
        mats = ["bottle0", "bottle2", "bottle4", "plastic_white", "goods6", "pack1", "pack4"]
    else:
        def haz(im, f):
            w, h = im.size; d = ImageDraw.Draw(im); d.rectangle((0, 0, w, h), fill=(250, 250, 250, 255))
            d.polygon([(w * 0.04, h * 0.85), (w * 0.15, h * 0.12), (w * 0.26, h * 0.85)], fill=(240, 196, 30, 255), outline=(30, 30, 30, 255))
            txt(im, "시약 · 위험", w * 0.62, h / 2, h * 0.55, (180, 30, 30, 255), maxw=w * 0.6)
        out.append(Box((1.4, 44.2, 2.2), (14.6, 46.4, 2.4), hires("white", haz)))
        mats = ["bottle1", "bottle3", "bottle5", "bottle6", "glass", "plastic_white"]
    for y in (17, 30):
        out.append(Box((0.6, y + 13 - 0.6, 3.4), (15.4, y + 13, 15.6), "clear_glass" if kind == "lab" else "shelf_white")) if y == 17 else None
        x = 1.2
        while x < 14.2:
            r = rnd.choice((0.9, 1.1, 1.4)); h = rnd.choice((3.6, 4.6, 6))
            out += cyl(x + r, rnd.choice((6, 10)), r, y + 0.1 if y == 17 else y + 0.1, y + h, rnd.choice(mats))
            x += 2 * r + 0.5
    return out
MED_CAB = _glass_cab("med")
REAGENT_CAB = _glass_cab("lab")


# ================================================================== 사무 · 교무
def _staff_desk():
    """교직원 책상 (2×1, 정면 = 앉는 쪽): 회색 철제 몸통 · 밝은 베니어 상판 · 오른쪽 3단 서랍 · 왼쪽 가림판 · 모니터 · 서류 · 머그"""
    out = [Box((0.4, 12, 0.6), (31.6, 13.2, 15.8), "oak_light" if "oak_light" in MATS else "oak_nat"),
           Box((0.6, 0, 1), (2.2, 12, 15.4), "sch_gray"), Box((2.2, 4, 14.4), (20, 12, 15.4), "sch_gray"),
           Box((20, 0, 1.4), (31.4, 12, 15.4), "sch_gray")]
    for k in range(3):
        y0 = 0.6 + k * 3.8
        out += [Box((20.4, y0, 1), (31, y0 + 3.4, 1.4), "sch_gray"), Box((24.6, y0 + 2.2, 0.6), (26.8, y0 + 2.8, 1), "chrome")]
    out += [Box((4, 13.2, 9.6), (12, 13.8, 13.6), "matte_black"), Box((7.2, 13.8, 12), (8.8, 16.6, 13), "matte_black"),
            Box((1.6, 16, 12.6), (14.4, 24, 13.4), hires("matte_black", screen_face, faces=("north",))),
            Box((3, 13.2, 3.4), (12, 13.6, 7), "matte_black"), Box((13, 13.2, 4.4), (15, 13.8, 6.6), "plastic_white"),
            Box((18, 13.2, 4), (26, 13.5, 11), "paper"), Box((18.4, 13.5, 4.6), (25.4, 13.8, 10.4), "paper"),
            Box((27, 13.2, 10), (31, 17.4, 15), "plastic_blue"), Box((27.2, 13.2, 10.4), (30.8, 18.4, 11.4), "paper")]       # 서류꽂이
    out += cyl(16.4, 11, 1.2, 13.2, 15.8, "ceramic_w")
    return out
STAFF_DESK = _staff_desk()

def _principal_desk():
    """교장 집무 책상 (3×1): 짙은 원목 · 양쪽 서랍장 · 앞 가림판 몸돌림 · 가죽 매트 · 명패 · 스탠드 · 태극 문양 없는 펜꽂이"""
    W = 48
    out = [Box((0, 12.8, 0.2), (W, 14.4, 16), "exec_wood"), Box((0.4, 0, 0.8), (12, 12.8, 15.6), "exec_wood"),
           Box((W - 12, 0, 0.8), (W - 0.4, 12.8, 15.6), "exec_wood"), Box((12, 3, 14.4), (W - 12, 12.8, 15.6), "exec_wood"),
           Box((0, 0, 15.4), (W, 12.8, 16), "walnut_d")]
    for x0 in (0.8, W - 11.6):
        for k in range(3):
            out += [Box((x0, 0.8 + k * 4, 0.4), (x0 + 10.8, 4.4 + k * 4, 0.8), "exec_wood"), Box((x0 + 4.4, 3 + k * 4, 0), (x0 + 6.4, 3.6 + k * 4, 0.4), "brass_b")]
    out += [Box((10, 14.4, 2.4), (38, 14.6, 11), "sch_leather_b"),
            Box((20, 14.4, 13.4), (28, 17, 15.4), hires("brass_b", lambda im, f: txt(im, "교 장", im.size[0] / 2, im.size[1] / 2, im.size[1] * 0.6, (40, 30, 20, 255)), faces=("north",))),
            Box((40, 14.4, 11), (44, 15, 15), "brass_b"), Box((41.6, 15, 12.6), (42.4, 23, 13.4), "brass_b"),
            Box((38.6, 22, 10), (45.4, 26, 15.4), "sch_green_b"), Box((3, 14.4, 10), (8, 20, 14), "exec_wood"),
            Box((4, 20, 11), (5, 23, 12), "matte_black"), Box((6, 20, 11.6), (7, 22.4, 12.6), "brass_b"),
            Box((14, 14.6, 4), (22, 14.9, 10), "paper")]
    return out
PRINCIPAL_DESK = _principal_desk()

def _office_chair():
    out = cyl(8, 8, 1.1, 2.2, 8.4, "chrome") + [Box((7.4, 0.8, 1.2), (8.6, 2.2, 14.8), "matte_black"), Box((1.2, 0.8, 7.4), (14.8, 2.2, 8.6), "matte_black")]
    out += [Box((x - 1, 0, z - 1), (x + 1, 0.8, z + 1), "rubber_k") for x, z in ((1.6, 8), (14.4, 8), (8, 1.6), (8, 14.4))]
    out += piped(2.6, 8.4, 2.4, 13.4, 10.4, 13, "sch_mesh", "matte_black")
    out += [Box((3, 11.4, 13), (13, 23, 14.2), "sch_mesh"), Box((2.6, 11, 13.8), (3.2, 23.4, 14.6), "matte_black"), Box((12.8, 11, 13.8), (13.4, 23.4, 14.6), "matte_black"),
            Box((2.6, 22.8, 13.6), (13.4, 23.6, 14.6), "matte_black"), Box((5, 14, 14.2), (11, 16, 14.8), "matte_black"),
            Box((7.4, 8.4, 13.2), (8.6, 12, 14.2), "chrome"),
            Box((1.6, 10.4, 6), (2.6, 14, 7.2), "matte_black"), Box((13.4, 10.4, 6), (14.4, 14, 7.2), "matte_black"),
            Box((1.2, 14, 4.4), (3, 14.8, 10), "matte_black"), Box((13, 14, 4.4), (14.8, 14.8, 10), "matte_black")]
    return out
OFFICE_CHAIR = _office_chair()

def _principal_chair():
    out = cyl(8, 8, 1.3, 2.4, 8.4, "chrome") + [Box((7.3, 0.8, 1), (8.7, 2.4, 15), "chrome"), Box((1, 0.8, 7.3), (15, 2.4, 8.7), "chrome")]
    out += [Box((x - 1.1, 0, z - 1.1), (x + 1.1, 0.8, z + 1.1), "rubber_k") for x, z in ((1.6, 8), (14.4, 8), (8, 1.6), (8, 14.4))]
    out += piped(2, 8.4, 2, 14, 11.4, 13.6, "leather_black", "matte_black")
    out += [Box((2.4, 11.4, 12.6), (13.6, 30, 15.2), "leather_black"), Box((3, 30, 12.8), (13, 31.6, 15), "leather_black"),
            Box((3.4, 14, 12.4), (12.6, 14.4, 12.6), "matte_black"), Box((3.4, 20, 12.4), (12.6, 20.4, 12.6), "matte_black"),
            Box((0.6, 11.4, 3.4), (2.4, 16, 12.6), "leather_black"), Box((13.6, 11.4, 3.4), (15.4, 16, 12.6), "leather_black"),
            Box((0.4, 16, 3), (2.6, 16.8, 12.8), "chrome"), Box((13.4, 16, 3), (15.6, 16.8, 12.8), "chrome")]
    return out
PRINCIPAL_CHAIR = _principal_chair()

def _meeting_table():
    """회의 · 열람 테이블 (1칸, 이어 붙이면 긴 테이블): 상판 칸 끝까지 · 가운데 받침 기둥 + 십자 발 · 가운데 전선 덮개"""
    return ([Box((0, 12, 0), (16, 13.4, 16), "oak_veneer" if "oak_veneer" in MATS else "oak_nat"), Box((0, 11.4, 1), (16, 12, 15), "sch_gray_d", faces=("down", "north", "south")),
             Box((6.6, 1, 6.6), (9.4, 11.4, 9.4), "sch_gray_d"), Box((2, 0, 7), (14, 1, 9), "sch_gray_d"), Box((7, 0, 2), (9, 1, 14), "sch_gray_d"),
             Box((6, 13.4, 6), (10, 13.6, 10), "sch_gray"), Box((6.6, 13.6, 7.6), (7.4, 13.8, 8.4), "matte_black")])
MEETING_TABLE = _meeting_table()

def _meeting_chair():
    out = legs(3, 3, 13, 13, 0, 7.6, "chrome", 1) + [Box((3, 3, 2.6), (13, 3.6, 3.4), "chrome"), Box((3, 3, 12.6), (13, 3.6, 13.4), "chrome")]
    out += piped(2.4, 7.6, 2.2, 13.6, 9.8, 13.2, "sch_navy", "fab_navy_d")
    out += [Box((2.6, 9.8, 12.2), (13.4, 20.4, 13.8), "sch_navy"), Box((2.4, 9.8, 13.8), (13.6, 20.8, 14.2), "chrome"),
            Box((3, 19.4, 11.8), (13, 20.4, 12.2), "fab_navy_d")]
    return out
MEETING_CHAIR = _meeting_chair()

# 신발장 (1×2, 정면 = 칸 열린 쪽): 밝은 자작 합판 · 3열 × 4단 칸 · 칸마다 실내화
def _shoe_locker():
    rnd = random.Random(250)
    out = [Box((0, 0, 2), (16, 31, 16), "sch_ply", faces=("south", "up", "down")), Box((0, 0, 2), (0.8, 31, 16), "sch_ply"), Box((15.2, 0, 2), (16, 31, 16), "sch_ply"),
           Box((0, 30.2, 1.6), (16, 31.4, 16), "sch_ply_edge"), Box((0, 0, 1.6), (16, 1.6, 16), "sch_ply_edge")]
    for r in range(1, 4): out.append(Box((0.8, 1.6 + r * 7.2 - 0.4, 2), (15.2, 1.6 + r * 7.2, 16), "sch_ply"))
    for c in range(1, 3): out.append(Box((c * 16 / 3 - 0.3, 1.6, 2), (c * 16 / 3 + 0.3, 30.2, 16), "sch_ply"))
    for r in range(4):
        for c in range(3):
            x0 = 0.8 + c * 16 / 3; y0 = 1.6 + r * 7.2
            out.append(Box((x0 + 0.8, y0 + 2.4, 1.7), (x0 + 3.6, y0 + 3.6, 1.9), "paper"))                              # 번호 칸
            if rnd.random() < 0.75:
                m = rnd.choice(["sock_white", "sch_lab_w", "plastic_white"]); t = rnd.choice(["sch_blue", "sock_orange", "sch_seat_r", "plastic_green"])
                out += [Box((x0 + 0.6, y0, 4), (x0 + 2.2, y0 + 2.2, 14), m), Box((x0 + 2.6, y0, 4.4), (x0 + 4.2, y0 + 2.2, 14.4), m),
                        Box((x0 + 0.6, y0 + 2.2, 4), (x0 + 2.2, y0 + 2.8, 6), t), Box((x0 + 2.6, y0 + 2.2, 4.4), (x0 + 4.2, y0 + 2.8, 6.4), t)]
    return out
SHOE_LOCKER = _shoe_locker()

def _info_desk():
    """로비 안내 데스크 (1칸 이어 붙임): 크림 앞판 + 벽돌색 띠 · 원목 높은 턱 · 안쪽 낮은 작업면 · 방명록"""
    return [Box((0, 0, 1.6), (16, 1, 15), "matte_black"), Box((0, 1, 1), (16, 17, 3), "sch_cream"), Box((0, 6, 0.8), (16, 8.4, 1), "sch_brick"),
            Box((0, 17, 0.4), (16, 18.4, 6), "oak_nat"), Box((0, 1, 3), (16, 12, 15.6), "shelf_white", faces=("south", "east", "west")),
            Box((0, 12, 3), (16, 13, 16), "oak_nat"), Box((3, 18.4, 1.4), (9, 18.8, 5), "paper"), Box((9.6, 18.4, 2.4), (10.2, 18.6, 4.6), "matte_black"),
            Box((4, 13, 8), (12, 13.6, 13), "matte_black"), Box((7, 13, 13), (9, 17, 14), "matte_black")]
INFO_DESK = _info_desk()

def _file_cab():
    """철제 서류장 (1×2, 정면 = 서랍): 회색 4단 서랍 · 손잡이 · 이름표 칸 · 위 서류함"""
    out = [Box((0.4, 0, 2), (15.6, 1.2, 16), "matte_black"), Box((0.2, 1.2, 1.6), (15.8, 30, 16), "sch_gray", faces=("south", "east", "west", "up"))]
    for k in range(4):
        y0 = 1.6 + k * 7.1
        out += [Box((0.4, y0, 1.2), (15.6, y0 + 6.6, 1.6), "sch_gray"), Box((5, y0 + 3.6, 0.6), (11, y0 + 4.4, 1.2), "chrome"),
                Box((6, y0 + 4.8, 1.0), (10, y0 + 6, 1.2), "paper")]
    out += [Box((1, 30, 4), (8, 33, 13), "plastic_blue"), Box((1.4, 30, 4.6), (7.6, 34, 5.4), "paper"), Box((9, 30, 4), (15, 31, 12), "paper")]
    return out
FILE_CAB = _file_cab()

def _safe_cab():
    """금고 · 서류장 (1×3): 아래 짙은 금고(다이얼 · 손잡이) · 위 2단 철제 서랍"""
    def dial(im, f):
        w, h = im.size; d = ImageDraw.Draw(im)
        d.ellipse((w * 0.32, h * 0.18, w * 0.68, h * 0.54), fill=(180, 184, 186, 255), outline=(40, 40, 40, 255), width=max(1, w // 40))
        for k in range(12):
            import math
            a = k * math.pi / 6; cx, cy = w * 0.5, h * 0.36
            d.line((cx + math.cos(a) * w * 0.14, cy + math.sin(a) * w * 0.14, cx + math.cos(a) * w * 0.17, cy + math.sin(a) * w * 0.17), fill=(30, 30, 30, 255))
        d.rectangle((w * 0.2, h * 0.72, w * 0.8, h * 0.8), fill=(150, 150, 150, 255))
    out = [Box((0.4, 0, 1.6), (15.6, 22, 16), hires("sch_steel_d", dial)), Box((0.8, 1, 1.2), (15.2, 21, 1.6), "sch_steel_d"),
           Box((12, 8, 0.6), (13, 14, 1.2), "chrome"), Box((0.2, 22, 1.6), (15.8, 47, 16), "sch_gray", faces=("south", "east", "west", "up"))]
    for k in range(3):
        y0 = 22.4 + k * 8.1
        out += [Box((0.4, y0, 1.2), (15.6, y0 + 7.6, 1.6), "sch_gray"), Box((5, y0 + 4.4, 0.6), (11, y0 + 5.2, 1.2), "chrome"), Box((6, y0 + 5.6, 1), (10, y0 + 7, 1.2), "paper")]
    return out
SAFE_CAB = _safe_cab()

def _admin_counter():
    """행정실 민원 카운터 (1칸 이어 붙임): 높은 앞판 · 상판 · 위 투명 칸막이(셰이더에서 비침) · 민원 서류 꽂이"""
    return [Box((0, 0, 1.6), (16, 1, 15), "matte_black"), Box((0, 1, 1), (16, 17, 3), "sch_cream"), Box((0, 15, 0.8), (16, 16, 1), "sch_brick"),
            Box((0, 17, 0), (16, 18.4, 8), "counter_white"), Box((0, 1, 3), (16, 12, 15.6), "shelf_white", faces=("south", "east", "west")),
            Box((0, 12, 3), (16, 13, 16), "counter_white"),
            Box((0, 18.4, 5.4), (16, 34, 6), G, order=9), Box((0, 34, 5.2), (16, 34.6, 6.2), "chrome"),
            Box((0, 18.4, 5.2), (16, 19.2, 6.2), "chrome"), Box((5, 18.4, 5.3), (11, 20.4, 6.1), "matte_black", faces=("up",)),
            Box((1, 18.4, 1), (4, 23, 4), "plastic_white"), Box((1.3, 18.4, 1.3), (3.7, 24, 3.4), "paper"),
            Box((11, 18.4, 1.2), (14.6, 18.7, 4), "paper"), Box((12.4, 18.7, 2), (13, 19, 3.6), "matte_black")]
ADMIN_COUNTER = _admin_counter()


# ================================================================== 급식실
def _serving():
    """배식대 (1칸 이어 붙임, 정면 = 학생 쪽): 스테인리스 몸통 · 앞 식판 미끄럼 선반 · 위 반찬통(밥 · 국 · 김치 · 나물) · 투명 가림막"""
    pans = {0: "sch_rice", 1: "sch_soup", 2: "sch_kimchi", 3: "sch_veg"}
    k = 0
    out = [Box((0, 0, 4), (16, 1, 15.6), "steel_dark"), Box((0, 1, 4), (16, 13.6, 16), "stainless"),
           Box((0, 12.4, 0), (16, 13.2, 4.4), "stainless"), Box((0, 10.4, 0.4), (16, 12.4, 0.8), "stainless"),
           Box((0, 13.6, 4), (16, 14.4, 16), "stainless")]
    for i, x0 in enumerate((1, 8.6)):
        out += [Box((x0, 13.2, 6), (x0 + 6.4, 14.6, 14), "steel"), Box((x0 + 0.4, 14.2, 6.4), (x0 + 6, 14.7, 13.6), pans[i * 2]),
                Box((x0 + 2, 14.7, 9), (x0 + 4.4, 15.2, 10), "chrome")]
    out += [Box((0, 22, 3.4), (16, 22.6, 6.6), G, order=9), Box((0, 14.4, 6.4), (16, 22.6, 7), G, order=9),
            Box((0.2, 14.4, 6.2), (1, 23, 7.2), "chrome"), Box((15, 14.4, 6.2), (15.8, 23, 7.2), "chrome"),
            Box((2, 13.2, 0.6), (13, 13.6, 3.8), "sch_tray")]
    return out
SERVING = _serving()

def _cafe_table():
    """급식실 긴 식탁 (1칸 이어 붙임): 흰 상판 · 철제 다리(칸 가운데 한 쌍) · 식판 · 수저"""
    return ([Box((0, 12, 0.6), (16, 13.2, 15.4), "laminate"), Box((0, 11, 1.6), (16, 12, 14.4), "sch_gray_d", faces=("down", "north", "south")),
             Box((7, 0, 1.6), (9, 11, 3), "sch_gray_d"), Box((7, 0, 13), (9, 11, 14.4), "sch_gray_d"), Box((7.2, 0, 1.6), (8.8, 0.8, 14.4), "sch_gray_d"),
             Box((2, 13.2, 1.6), (12, 13.6, 6.4), "sch_tray"), Box((2.6, 13.6, 2.2), (6, 14, 5.8), "sch_rice"), Box((7, 13.6, 2.2), (11.4, 14, 3.8), "sch_kimchi"),
             Box((7, 13.6, 4.2), (11.4, 14, 5.8), "sch_veg"), Box((12.4, 13.2, 2), (12.8, 13.4, 6), "chrome"), Box((13.2, 13.2, 2), (13.6, 13.4, 6), "chrome"),
             Box((4, 13.2, 9.6), (14, 13.6, 14.4), "sch_tray"), Box((4.6, 13.6, 10.2), (8, 14, 13.8), "sch_soup")])
CAFE_TABLE = _cafe_table()

CAFE_STOOL = (rounded(3.4, 3.4, 12.6, 12.6, 8.4, 9.8, "sch_orange", 2.4) + rounded(4.2, 4.2, 11.8, 11.8, 7.8, 8.4, "matte_black", 2) + cyl(8, 8, 0.9, 1, 7.8, "chrome")
              + [Box((3.6, 0, 7.2), (12.4, 1, 8.8), "chrome"), Box((7.2, 0, 3.6), (8.8, 1, 12.4), "chrome"),
                 Box((4, 3.4, 7.6), (12, 4, 8.4), "chrome")])


# ================================================================== 방송실
def _console():
    """방송 콘솔 (1칸 이어 붙임): 기울어진 믹서 판(페이더 · 노브 · LED) · 아래 장비 서랍 · 뒤 모니터"""
    rnd = random.Random(260)
    out = [Box((0, 0, 2), (16, 11, 16), "sch_gray_d"), Box((0, 11, 0.6), (16, 12.2, 16), "matte_black"),
           Box((0, 12.2, 2), (16, 13.6, 10), "steel_dark"), Box((0, 13.6, 6), (16, 15.4, 10), "steel_dark")]
    for c in range(6):
        x = 1.4 + c * 2.4
        out += [Box((x, 13.6, 2.6), (x + 0.6, 13.8, 5.6), "matte_black"), Box((x - 0.4, 13.8, 3 + rnd.random() * 2), (x + 1, 14.4, 3.8 + rnd.random() * 2), "white"),
                Box((x - 0.2, 15.4, 6.8), (x + 0.8, 16.2, 7.8), rnd.choice(["sch_seat_r", "sch_blue", "white", "safety_yellow"])),
                Box((x, 15.4, 8.6), (x + 0.6, 15.6, 9.2), rnd.choice(["sch_led", "sch_led_r", "led_amber"]), glow=True)]
    out += [Box((3, 12.2, 12), (13, 12.6, 15), "matte_black"), Box((7, 12.6, 13.6), (9, 16, 14.4), "matte_black"),
            Box((1.6, 15, 14), (14.4, 24, 14.8), hires("matte_black", screen_face, faces=("north",))),
            Box((1, 2, 1.6), (15, 5, 2), "sch_gray_d"), Box((1, 6, 1.6), (15, 9, 2), "sch_gray_d"),
            Box((6, 3.2, 1.2), (10, 3.8, 1.6), "chrome"), Box((6, 7.2, 1.2), (10, 7.8, 1.6), "chrome")]
    return out
CONSOLE = _console()

def _mic_desk():
    """녹음 부스 마이크 책상 (2×1): 원목 상판 · 철제 다리 · 마이크 붐 두 개 · 팝 필터 · 헤드폰 · 원고"""
    out = [Box((0.4, 12, 0.6), (31.6, 13.4, 15.6), "walnut")] + legs(1.6, 1.6, 30.4, 14.6, 0, 12, "matte_black", 1.4)
    out += [Box((1.6, 4, 14), (30.4, 5, 15), "matte_black")]
    for x in (9, 23):
        out += [Box((x - 1.5, 13.4, 12), (x + 1.5, 14, 15), "matte_black"), Box((x - 0.4, 14, 13), (x + 0.4, 22, 13.8), "steel"),
                Box((x - 0.4, 21.6, 7), (x + 0.4, 22.4, 13.8), "steel"), Box((x - 1.4, 17, 5), (x + 1.4, 22, 7.6), "matte_black"),
                Box((x - 1.2, 17.4, 4.2), (x + 1.2, 21.6, 4.6), "sch_mesh"), Box((x - 2.6, 13.4, 1.6), (x + 2.6, 13.7, 6.4), "paper")]
    out += [Box((14, 13.4, 9), (18, 15, 11), "matte_black"), Box((13.6, 13.4, 8.6), (14.4, 16, 11.4), "matte_black"), Box((17.6, 13.4, 8.6), (18.4, 16, 11.4), "matte_black")]
    return out
MIC_DESK = _mic_desk()

def _eq_rack():
    """장비 랙 (1×3): 검정 19인치 랙 · 위아래 통풍 · 장비 단 (앰프 · 스위치 · 녹음기, LED)"""
    rnd = random.Random(262)
    out = [Box((0.4, 0, 1.6), (15.6, 1.4, 16), "matte_black"), Box((0.4, 1.4, 1.6), (1.6, 47, 16), "matte_black"),
           Box((14.4, 1.4, 1.6), (15.6, 47, 16), "matte_black"), Box((0.4, 46, 1.6), (15.6, 48, 16), "matte_black"),
           Box((1.6, 1.4, 15), (14.4, 46, 16), "matte_black")]
    y = 2.4
    while y < 44:
        h = rnd.choice((2.8, 3.6, 5.4))
        if y + h > 45: break
        out += [Box((1.6, y, 1.8), (14.4, y + h - 0.3, 14), rnd.choice(["steel_dark", "matte_black", "sch_gray_d"])),
                Box((2.2, y + 0.6, 1.6), (3, y + 1.2, 1.8), rnd.choice(["sch_led", "sch_led", "led_amber"]), glow=True),
                Box((4, y + 0.5, 1.6), (12, y + h - 1, 1.8), rnd.choice(["sch_mesh", "matte_black", "screen"]))]
        y += h + rnd.choice((0, 0.4, 1.2))
    return out
EQ_RACK = _eq_rack()


# ================================================================== 교장실 응접
def _rec_sofa():
    W = 48
    out = [Box((0.5, 1.6, 1.5), (W - 0.5, 4.5, 15.5), "sch_leather_b"),
           Box((0.3, 1.6, 1.2), (2.8, 12, 15.5), "sch_leather_b"), Box((W - 2.8, 1.6, 1.2), (W - 0.3, 12, 15.5), "sch_leather_b"),
           Box((2.8, 4.5, 12), (W - 2.8, 17, 15.5), "sch_leather_b")]
    for k in range(3):
        x0 = 2.8 + k * (W - 5.6) / 3
        out += piped(x0 + 0.2, 4.5, 1.8, x0 + (W - 5.6) / 3 - 0.2, 7.8, 12, "leather_cognac", "sch_leather_b")
        out += [Box((x0 + 0.4, 7.8, 11.2), (x0 + (W - 5.6) / 3 - 0.4, 16, 12.2), "leather_cognac")]
        for b in range(2):
            out.append(Box((x0 + 3 + b * 6, 13, 11), (x0 + 3.8 + b * 6, 13.6, 11.2), "brass_b"))                          # 단추
    out += [Box((x, 0, z), (x + 1.4, 1.6, z + 1.4), "brass_b") for x in (2, W - 3.4) for z in (2, 13)]
    return out
REC_SOFA = _rec_sofa()
REC_TABLE = (specs22.table(3, 1, "exec_wood", "walnut_d", h=7.4, thick=1.4, inset=2.2, legw=1.6)
             + [Box((3, 2.4, 3), (45, 3, 13), "walnut_d"), Box((6, 7.4, 4), (16, 7.6, 12), "sch_green_b")]
             + cyl(12, 8, 1.4, 7.6, 9.4, "ceramic_w") + cyl(16.5, 8, 1, 7.6, 8.8, "ceramic_w") + cyl(20, 8, 1, 7.6, 8.8, "ceramic_w")
             + cyl(36, 8, 2.4, 7.4, 9.4, "ceramic_g") + [Box((34.4, 9.4, 6.4), (37.6, 11, 9.6), "fried" if "fried" in MATS else "goods5")])


# ================================================================== 도서관
def _lib_shelf(double):
    rnd = random.Random(270 + double)
    out = [Box((0, 0, 0 if double else 3), (1, 46, 16), "sch_ply"), Box((15, 0, 0 if double else 3), (16, 46, 16), "sch_ply"),
           Box((0, 45, 0 if double else 3), (16, 46.6, 16), "sch_ply_edge"), Box((1, 0, 0 if double else 3), (15, 1.6, 16), "sch_ply_edge")]
    out.append(Box((1, 1.6, 7.6), (15, 45, 8.4), "sch_ply") if double else Box((1, 1.6, 15), (15, 45, 16), "sch_ply"))
    for y in (1.6, 10.4, 19.2, 28, 36.8):
        out.append(Box((1, y, 0.4 if double else 3.4), (15, y + 0.6, 15.6), "sch_ply"))
        out += books(1.2, 14.8, y + 0.6, 7.6 - 6.4 if double else 4.4, 7.6 if double else 14.8, rnd, 5, 8)
        if double: out += books(1.2, 14.8, y + 0.6, 8.4, 14.6, rnd, 5, 8)
    lab = hires("sch_ply", lambda im, f: (ImageDraw.Draw(im).rectangle((im.size[0] * 0.2, im.size[1] * 0.3, im.size[0] * 0.8, im.size[1] * 0.7), fill=(30, 60, 110, 255)),
                                          txt(im, "800", im.size[0] / 2, im.size[1] / 2, im.size[1] * 0.3, (255, 255, 255, 255))), faces=("west", "east"))
    out.append(Box((-0.1, 38, 5), (16.1, 43, 11), lab, faces=("west", "east")))
    return out
LIB_SHELF, LIB_SHELF2 = _lib_shelf(False), _lib_shelf(True)

def _lib_table():
    """열람 테이블 (1칸 이어 붙임): 두꺼운 원목 상판 · 판 다리(칸 양쪽 반쪽) · 가운데 독서등 받침 · 책"""
    rnd = random.Random(272)
    out = [Box((0, 12, 0.4), (16, 13.6, 15.6), "oak_nat"), Box((0, 10.6, 1.4), (16, 12, 2.2), "oak_nat_d"), Box((0, 10.6, 13.8), (16, 12, 14.6), "oak_nat_d"),
           Box((6.8, 0, 2), (9.2, 12, 14), "oak_nat_d"), Box((6, 0, 1.6), (10, 1, 14.4), "oak_nat_d")]
    out += [Box((7, 13.6, 7), (9, 14, 9), "brass_b"), Box((7.6, 14, 7.6), (8.4, 19, 8.4), "brass_b"),
            Box((5, 18.6, 6.6), (11, 20.2, 9.4), "sch_green_b"), Box((5.4, 18.4, 7), (10.6, 18.6, 9), "led_w", glow=True)]
    out += [Box((1.6, 13.6, 2), (5.6, 14.4, 6.4), rnd.choice(BOOKS)), Box((11, 13.6, 10), (14.6, 15, 14), rnd.choice(BOOKS)), Box((11.2, 15, 10.4), (14, 15.8, 13.6), rnd.choice(BOOKS))]
    return out
LIB_TABLE = _lib_table()

LIB_CHAIR = (legs(3, 3, 13, 13, 0, 7.8, "oak_nat_d", 1.4) + [Box((2.4, 7.8, 2.4), (13.6, 9, 13.6), "oak_nat"),
             Box((2.4, 9, 12), (3.8, 15, 13.6), "oak_nat_d"), Box((12.2, 9, 12), (13.6, 15, 13.6), "oak_nat_d"),
             Box((2.4, 15, 11.6), (13.6, 19.6, 13.6), "oak_nat"), Box((3.8, 10.4, 12.4), (12.2, 11.4, 13.2), "oak_nat_d"),
             Box((2.6, 3.2, 3), (13.4, 3.8, 3.6), "oak_nat_d"), Box((2.6, 3.2, 12.4), (13.4, 3.8, 13)  , "oak_nat_d")]
             + piped(3.2, 9, 3, 12.8, 9.8, 11.6, "sch_green_b", "oak_nat_d"))


# ================================================================== 교실 · 특별실
def _student_desk():
    """학생 책상 (1칸): 밝은 합판 상판(모서리 둥근 띠) · 회색 철제 각관 다리 · 아래 책 받이 · 옆 가방 고리 · 교과서"""
    rnd = random.Random(280)
    out = [Box((0.8, 11.6, 1.6), (15.2, 12.8, 14.4), "sch_ply"), Box((0.6, 11.6, 1.4), (15.4, 12.8, 1.8), "sch_ply_edge"),
           Box((0.6, 11.6, 14.2), (15.4, 12.8, 14.6), "sch_ply_edge")]
    out += legs(1.8, 2.8, 14.2, 13.2, 0, 11.6, "sch_steel_d", 1.2)
    out += [Box((1.8, 8, 3), (14.2, 8.6, 13.4), "sch_steel_d"), Box((1.8, 8.6, 12.8), (14.2, 11.6, 13.4), "sch_steel_d"),
            Box((1.2, 2.2, 2.8), (2.4, 2.8, 13.2), "sch_steel_d"), Box((13.6, 2.2, 2.8), (14.8, 2.8, 13.2), "sch_steel_d"),
            Box((15, 9, 7.6), (15.8, 9.6, 8.4), "chrome"), Box((15.4, 7, 7.6), (16, 9.6, 8.4), "chrome")]
    out += [Box((3, 8.6, 5), (9, 10.2, 12), rnd.choice(BOOKS)), Box((9.4, 8.6, 5.4), (13, 9.6, 11.6), rnd.choice(BOOKS)),
            Box((4, 12.8, 5), (11, 13.2, 10.4), "book_w"), Box((11.6, 12.8, 6), (12, 13, 10), "sch_blue")]
    return out
STUDENT_DESK = _student_desk()

def _student_chair():
    out = [Box((x - 0.6, 0, z - 0.6), (x + 0.6, 7.8, z + 0.6), "sch_steel_d") for x, z in ((3, 3), (13, 3), (3, 12.6), (13, 12.6))]
    out += [Box((2.4, 0, 2.4), (3.6, 0.6, 13.2), "sch_steel_d"), Box((12.4, 0, 2.4), (13.6, 0.6, 13.2), "sch_steel_d"),
            Box((2.2, 7.8, 2.2), (13.8, 9, 13.4), "sch_ply"), Box((2.2, 7.6, 2.2), (13.8, 7.8, 13.4), "sch_ply_edge"),
            Box((2.4, 9, 12.4), (3.6, 18, 13.6), "sch_steel_d"), Box((12.4, 9, 12.4), (13.6, 18, 13.6), "sch_steel_d"),
            Box((2.2, 13, 12.6), (13.8, 18.6, 13.6), "sch_ply"), Box((6.4, 16.8, 12.4), (9.6, 17.4, 12.6), "sch_ply_edge")]
    return out
STUDENT_CHAIR = _student_chair()

def _staff_board():
    """오선 칠판 (1×2 이어 붙임, 벽 붙음): 녹색 칠판에 흰 오선 두 묶음 · 알루미늄 테(위아래) · 분필 받침 · 음표 몇 개"""
    def staff(im, f):
        w, h = im.size; d = ImageDraw.Draw(im)
        for base in (0.22, 0.6):
            for k in range(5):
                y = h * (base + k * 0.045); d.line((0, y, w, y), fill=(232, 236, 230, 255), width=max(1, h // 160))
        for (x, y) in ((0.25, 0.27), (0.5, 0.31), (0.75, 0.24), (0.35, 0.65)):
            d.ellipse((w * x - w * 0.04, h * y - h * 0.018, w * x + w * 0.04, h * y + h * 0.018), fill=(240, 240, 230, 255))
            d.line((w * x + w * 0.035, h * y, w * x + w * 0.035, h * y - h * 0.1), fill=(240, 240, 230, 255), width=max(1, w // 60))
    return [Box((0, 2, 15), (16, 29.4, 15.6), hires("sch_board", staff)), Box((0, 29.4, 14.6), (16, 30.4, 16), "alu" if "alu" in MATS else "chrome"),
            Box((0, 1, 14.6), (16, 2, 16), "alu" if "alu" in MATS else "chrome"), Box((0, 1, 12.4), (16, 1.6, 15), "alu" if "alu" in MATS else "chrome"),
            Box((3, 1.6, 13), (5.6, 2.4, 13.8), "chalk_w"), Box((9, 1.6, 13.2), (12, 2.6, 14.4), "felt_eraser")]
STAFF_BOARD = _staff_board()

def _bulletin():
    """게시판 (1×2 이어 붙임, 벽 붙음): 코르크 판 · 원목 테 · 알림장 · 시간표 · 압정"""
    rnd = random.Random(290)
    out = [Box((0, 4, 15), (16, 29, 15.6), "sch_cork"), Box((0, 29, 14.6), (16, 30, 16), "oak_nat_d"), Box((0, 3, 14.6), (16, 4, 16), "oak_nat_d")]
    cols = [(250, 250, 246), (250, 238, 150), (190, 220, 250), (250, 200, 210), (210, 240, 200)]
    for k in range(4):
        x0 = rnd.uniform(0.8, 9); y0 = rnd.uniform(5, 21); w = rnd.uniform(4, 6); h = rnd.uniform(5, 7)
        c = rnd.choice(cols)
        def pn(im, f, c=c, k=k):
            W, H = im.size; d = ImageDraw.Draw(im); d.rectangle((0, 0, W, H), fill=c + (255,))
            for r in range(5): d.line((W * 0.12, H * (0.25 + r * 0.14), W * 0.88, H * (0.25 + r * 0.14)), fill=(120, 120, 130, 255), width=max(1, H // 50))
            d.rectangle((W * 0.12, H * 0.06, W * 0.6, H * 0.16), fill=(60, 80, 140, 255))
        out += [Box((x0, y0, 14.7), (x0 + w, y0 + h, 15), hires("paper", pn)), Box((x0 + w / 2 - 0.4, y0 + h - 1.2, 14.4), (x0 + w / 2 + 0.4, y0 + h - 0.4, 14.7), rnd.choice(["sch_led_r", "sch_blue", "safety_yellow"]))]
    return out
BULLETIN = _bulletin()

def _instrument_cab():
    """악기장 (1×3, 벽 붙음): 원목 칸 · 아래 작은북 · 가운데 통기타(옆) · 위 바이올린 케이스 · 리코더 통 · 유리 없음"""
    out = [Box((0, 0, 2), (1, 47, 16), "oak_nat_d"), Box((15, 0, 2), (16, 47, 16), "oak_nat_d"), Box((1, 46, 2), (15, 47.6, 16), "oak_nat_d"),
           Box((1, 0, 15), (15, 46, 16), "oak_nat"), Box((1, 0, 2), (15, 1.6, 16), "oak_nat_d")]
    for y in (14, 30):
        out.append(Box((1, y, 2), (15, y + 0.8, 15), "oak_nat_d"))
    out += cyl(8, 9, 5.2, 1.6, 7.6, "sch_seat_r") + cyl(8, 9, 5.4, 7.6, 8, "white") + [Box((7.6, 8, 3), (8.4, 9, 15), "oak_nat")]      # 작은북 + 북채
    out += [Box((3, 15, 6), (13, 18, 12), "sch_wood_red"), Box((4, 18, 6.4), (12, 23, 11.6), "sch_wood_red"),
            Box((6.6, 18.4, 5.8), (9.4, 21.2, 6), "matte_black"), Box((7.2, 23, 7.6), (8.8, 29.6, 10.4), "walnut_d")]           # 통기타 (세워 둠)
    out += [Box((2, 30.8, 4), (14, 34.4, 12), "matte_black"), Box((2.4, 34.4, 5), (5, 35.2, 11), "matte_black"),
            Box((3, 30.8, 3.6), (13, 34, 4), "fabric_red" if "fabric_red" in MATS else "sch_seat_r")]                      # 바이올린 케이스
    out += cyl(11, 10, 2, 35, 40, "plastic_white") + [Box((x, 39, 9.4), (x + 0.6, 44, 10.4), "sch_cream") for x in (10, 11, 12)]
    return out
INSTRUMENT_CAB = _instrument_cab()

def _aid_shelf():
    """교구 선반 (1×3, 벽 붙음): 회색 철제 · 지구본 · 인체 모형 · 말아 둔 지도 · 자 · 교구 상자"""
    rnd = random.Random(300)
    out = [Box((x, 0, z), (x + 1, 47, z + 1), "sch_steel_d") for x in (0.4, 14.6) for z in (2, 14.6)]
    for y in (1, 15.6, 31, 46):
        out.append(Box((0.4, y, 2), (15.6, y + 0.8, 15.6), "sch_gray"))
    out += cyl(5, 9, 0.5, 1.8, 4, "brass_b") + [Box((2.4, 4, 6.4), (7.6, 9.2, 11.6), "sch_globe"), Box((3, 3.6, 7), (7, 9.6, 11), "sch_globe"),
                                                Box((4.6, 4.6, 6), (5.4, 9, 6.4), "brass_b")]
    out += [Box((9, 1.8, 5), (14, 7, 13), "cardboard"), Box((9.4, 7, 5.4), (13.6, 9, 12.6), "cardboard_dark")]
    out += [Box((3, 16.4, 8), (6, 20, 11), "sch_lab_w"), Box((3.4, 20, 8.6), (5.6, 27, 10.6), "sch_seat_r"), Box((3.8, 27, 8.8), (5.2, 29.6, 10.4), "sch_lab_w")]   # 인체 모형
    for k in range(4):
        out += cyl(9 + k * 1.6, 9, 0.7, 16.4, 28, rnd.choice(["paper", "sch_cream", "sch_lab_w"]))                              # 말아 둔 괘도
    out += [Box((1.6, 31.8, 4), (14, 32.4, 6), "oak_nat"), Box((2, 31.8, 7), (8, 37, 13), "plastic_blue"), Box((9, 31.8, 7), (14, 35, 13), "plastic_green")]
    return out
AID_SHELF = _aid_shelf()

def _wall_screen():
    """벽 스크린 (1×2 이어 붙임, 벽 붙음): 흰 스크린 · 위 검정 말이 통 · 아래 검정 띠 (칸을 이어도 한 장)"""
    return [Box((0, 2, 15.2), (16, 28, 15.6), "sch_screen_w"), Box((0, 28, 14.2), (16, 31, 16), "matte_black"),
            Box((0, 1.4, 15), (16, 2.2, 15.8), "matte_black"), Box((0, 26.4, 15.1), (16, 28, 15.3), "matte_black")]
WALL_SCREEN = _wall_screen()

def _stage_screen():
    """무대 스크린 (1×3 이어 붙임): 검정 테 LED 화면 · 남색 띠에 교명 · 아래 무대 장막 끝"""
    def scr(im, f):
        w, h = im.size; d = ImageDraw.Draw(im)
        for k in range(h):
            t = k / h; d.line((0, k, w, k), fill=(int(30 + 40 * t), int(52 + 50 * t), int(110 + 60 * t), 255))
        d.rectangle((0, h * 0.82, w, h * 0.9), fill=(240, 200, 80, 255))
    return [Box((0, 6, 15.2), (16, 44, 15.6), hires("matte_black", scr)), Box((0, 44, 14.4), (16, 46, 16), "matte_black"),
            Box((0, 4.4, 14.4), (16, 6, 16), "matte_black"), Box((0, 0, 14), (16, 4.4, 15.4), "sch_seat_r_d")]
STAGE_SCREEN = _stage_screen()

def _aud_seat():
    """강당 객석 (1칸 이어 붙임): 접이 좌석(빨강) · 등받이 · 팔걸이 겸 칸막이 · 바닥 고정 받침"""
    return ([Box((0, 0, 9), (1.2, 14, 15), "sch_steel_d"), Box((0, 14, 4), (1.4, 15, 15), "matte_black"),
             Box((1.2, 0, 11), (14.8, 1, 13), "sch_steel_d")]
            + piped(1.8, 7, 2.6, 14.2, 9.2, 12.6, "sch_seat_r", "sch_seat_r_d")
            + [Box((1.8, 6.4, 2.6), (14.2, 7, 12.6), "matte_black"), Box((1.8, 9, 12.6), (14.2, 22, 14.4), "sch_seat_r"),
               Box((1.6, 8, 14.4), (14.4, 22.6, 15.2), "matte_black"), Box((5, 20.6, 15.2), (11, 21.6, 15.4), "brass_b")])
AUD_SEAT = _aud_seat()

COMMONS_TABLE = (specs22.table(1, 1, "laminate", "chrome", h=12.4, thick=0.8, round_=True)
                 + [Box((4, 12.4, 5), (9, 12.8, 10), "book_y"), Box((4.4, 12.8, 5.4), (8.6, 13.4, 9.6), "book_b")] + cyl(11.4, 10, 1, 12.4, 14.6, "ceramic_w"))
COMMONS_CHAIR = ([Box((x - 0.5, 0, z - 0.5), (x + 0.5, 7.6, z + 0.5), "chrome") for x, z in ((3.4, 3.4), (12.6, 3.4), (3.4, 12.6), (12.6, 12.6))]
                 + rounded(2.4, 2.4, 13.6, 13.6, 7.6, 9, "sch_cushion_r", 2.2) + rounded(3, 3, 13, 13, 9, 10, "sch_cushion_d", 2)
                 + [Box((2.6, 10, 11.8), (13.4, 18.4, 13.6), "sch_cushion_r"), Box((3, 18.4, 12), (13, 19, 13.4), "sch_cushion_d"),
                    Box((2.6, 7.4, 11.8), (13.4, 10, 13.6), "chrome", faces=("south",))])

def _pc_desk():
    """PC 책상 (1칸 이어 붙임, 정면 = 학생 쪽): 흰 상판 · 회색 측판 · 모니터 · 키보드 · 마우스 · 아래 본체 · 칸 사이 칸막이 없음"""
    return [Box((0, 12, 0.4), (16, 13.2, 15.6), "laminate"), Box((0, 0, 14.6), (16, 12, 15.4), "sch_gray"),
            Box((0.4, 0, 1), (1.4, 12, 15), "sch_gray"),
            Box((5, 13.2, 10.4), (11, 13.6, 13.4), "matte_black"), Box((7.4, 13.6, 12.2), (8.6, 16, 13), "matte_black"),
            Box((1.8, 15.6, 12.8), (14.2, 24, 13.6), hires("matte_black", screen_face, faces=("north",))),
            Box((2.6, 13.2, 3.6), (11.4, 13.6, 7.2), "matte_black"), Box((12.4, 13.2, 4.4), (14, 13.8, 6.6), "matte_black"),
            Box((10, 1, 4), (14.6, 11, 13), "matte_black"), Box((10.6, 8, 3.8), (11.4, 8.6, 4), "sch_led", glow=True)]
PC_DESK = _pc_desk()
PC_CHAIR = ([b for b in OFFICE_CHAIR if b.mat != "sch_mesh"] + piped(2.6, 8.4, 2.4, 13.4, 10.4, 13, "sch_blue", "matte_black")
            + [Box((3, 11.4, 13), (13, 20, 14.2), "sch_blue")])

def _carrel():
    """칸막이 책상 (1칸 이어 붙임, 정면 = 앉는 쪽, 앞 = 북쪽 벽): 합판 상판 · 앞 · 오른쪽 자작나무 칸막이 · 위 선반 · 독서등"""
    rnd = random.Random(310)
    return ([Box((0, 12, 0.6), (16, 13.2, 15.6), "sch_ply"), Box((0, 13.2, 14.6), (16, 30, 15.6), "sch_birch"),
             Box((15, 13.2, 3), (16, 28, 15.6), "sch_birch"), Box((15, 0, 2), (16, 12, 15.6), "sch_birch"),
             Box((0, 24, 10.4), (15, 24.6, 14.6), "sch_ply"), Box((0.4, 0, 2), (1.2, 12, 14), "sch_steel_d"),
             Box((2, 13.2, 3), (9, 13.6, 9), "book_w"), Box((9.4, 13.2, 4), (13, 13.4, 8), "paper")]
            + books(1, 13, 24.6, 11, 14.4, rnd, 3.6, 5.4)
            + [Box((12, 21, 11), (14, 24, 13), "matte_black"), Box((11, 20.4, 7), (14.6, 21.2, 13), "matte_black"),
               Box((11.4, 20.2, 7.4), (14.2, 20.4, 12), "led_w", glow=True)])
CARREL = _carrel()

def _book_locker():
    """책 사물함 (1×2, 정면 = 문): 작은 문 2열 × 3단 · 번호 · 열쇠 구멍 · 남색 몸통"""
    out = [Box((0.2, 0, 2), (15.8, 30, 16), "sch_navy", faces=("south", "east", "west", "up", "down")), Box((0, 30, 1.6), (16, 31, 16), "sch_navy")]
    n = 1
    for r in range(3):
        for c in range(2):
            x0 = 0.6 + c * 7.6; y0 = 0.8 + r * 9.6
            def num(im, f, n=n):
                w, h = im.size; ImageDraw.Draw(im).rectangle((w * 0.3, h * 0.08, w * 0.7, h * 0.26), fill=(244, 244, 240, 255))
                txt(im, str(n), w / 2, h * 0.17, h * 0.14, (30, 40, 80, 255))
            out += [Box((x0, y0, 1.6), (x0 + 7.2, y0 + 9, 2), hires("sch_navy", num)), Box((x0 + 5.4, y0 + 4, 1.2), (x0 + 6.2, y0 + 5.2, 1.6), "chrome"),
                    Box((x0 + 1, y0 + 1.2, 1.4), (x0 + 6, y0 + 1.6, 1.6), "matte_black")]
            n += 1
    return out
BOOK_LOCKER = _book_locker()

def _lab_counter(sink):
    """실험 조리대 (1칸 이어 붙임, 벽 붙음): 흰 하부장 · 검정 에폭시 상판 · 뒤 시약 선반 · (개수대: 깊은 싱크 + 거위목 수전 + 눈 세척기)"""
    out = [Box((0, 0, 2), (16, 1.2, 15.6), "matte_black"), Box((0, 1.2, 1.6), (16, 13.4, 16), "sch_lab_w", faces=("south", "east", "west")),
           Box((0.3, 1.6, 1.2), (7.8, 13, 1.6), "sch_lab_w"), Box((8.2, 1.6, 1.2), (15.7, 13, 1.6), "sch_lab_w"),
           Box((6.4, 9, 0.8), (7.2, 12, 1.2), "chrome"), Box((8.8, 9, 0.8), (9.6, 12, 1.2), "chrome"),
           Box((0, 13.4, 0.4), (16, 14.8, 16), "sch_epoxy"), Box((0, 14.8, 13), (16, 20, 16), "sch_epoxy"),
           Box((0, 22, 12), (16, 22.6, 16), "sch_steel")]
    if sink:
        out += [Box((3, 12, 3), (13, 14.9, 11), "sch_epoxy"), Box((3.6, 14.4, 3.6), (12.4, 14.9, 10.4), "glass_dark"),
                Box((7.4, 14.8, 11.4), (8.6, 21, 12.6), "chrome"), Box((7.4, 20, 8.6), (8.6, 21, 12.6), "chrome"), Box((7.6, 18.4, 8.6), (8.4, 20, 9.4), "chrome"),
                Box((13.4, 14.8, 11), (15, 17, 12.6), "safety_yellow"), Box((13.2, 17, 10.6), (15.2, 17.6, 12.8), "plastic_green")]
    else:
        out += cyl(4, 7, 1.6, 14.8, 16.4, "clear_glass") + cyl(4, 7, 0.6, 16.4, 19, "clear_glass") + cyl(10, 8, 1.2, 14.8, 18.6, "glass") + \
               [Box((12, 14.8, 4), (15, 15.6, 7), "sch_lab_w")]
    rnd = random.Random(320 + sink)
    x = 0.8
    while x < 14.6:
        r = rnd.choice((0.8, 1.0)); out += cyl(x + r, 14.2, r, 22.6, 22.6 + rnd.choice((2.4, 3.4)), rnd.choice(["bottle1", "bottle3", "bottle5", "plastic_white"])); x += 2 * r + 0.6
    return out
LAB_COUNTER, LAB_SINK = _lab_counter(False), _lab_counter(True)

def _lab_bench():
    """실험대 (2×2): 흰 몸통 · 검정 에폭시 상판 · 가운데 개수대 · 가스 꼭지 넷 · 전원 탑 · 비커 · 알코올램프 · 현미경"""
    W = 32
    out = [Box((0.6, 0, 0.6), (W - 0.6, 1.2, W - 0.6), "matte_black"), Box((0.4, 1.2, 0.4), (W - 0.4, 13.4, W - 0.4), "sch_lab_w"),
           Box((0, 13.4, 0), (W, 14.8, W), "sch_epoxy")]
    for x0 in (0.2, 16.2):
        for z0 in (0.1, 31.5):
            out.append(Box((x0 + 1, 2, z0), (x0 + 14.6, 12.6, z0 + 0.4), "sch_lab_w"))
            out.append(Box((x0 + 6.6, 9, z0 - 0.3 if z0 < 1 else z0 + 0.4), (x0 + 9.4, 9.6, z0 if z0 < 1 else z0 + 0.7), "chrome"))
    out += [Box((12, 12, 12), (20, 14.9, 20), "sch_epoxy"), Box((12.6, 14.4, 12.6), (19.4, 14.9, 19.4), "glass_dark"),
            Box((13.6, 14.8, 15.2), (18.4, 22, 16.8), "sch_steel"), Box((14, 20.6, 14), (18, 21.4, 18), "sch_steel"),
            Box((15.4, 22, 15.4), (16.6, 26, 16.6), "chrome")]
    for (x, z) in ((8, 15), (24, 15)):
        out += [Box((x - 0.6, 14.8, z), (x + 0.6, 16.6, z + 2), "safety_yellow"), Box((x - 1, 16.6, z + 0.4), (x + 1, 17, z + 1.6), "chrome")]
    out += cyl(6, 6, 1.8, 14.8, 18, "clear_glass") + cyl(10, 5, 1.2, 14.8, 17, "clear_glass") + cyl(26, 26, 1.4, 14.8, 17, "clear_glass") + \
           cyl(26, 26, 0.3, 17, 18.6, "white")
    out += [Box((22, 14.8, 4), (28, 15.6, 9), "sch_lab_w"), Box((24.4, 15.6, 7), (25.6, 21, 8.2), "sch_lab_w"), Box((23, 20, 4.6), (25.4, 21.4, 7.4), "sch_lab_w"),
            Box((23.4, 16.4, 4.4), (25, 20, 5.2), "matte_black")]                                                       # 현미경
    return out
LAB_BENCH = _lab_bench()

LAB_STOOL = (rounded(3.6, 3.6, 12.4, 12.4, 11, 12.6, "sch_epoxy", 2.4) + cyl(8, 8, 0.8, 1, 11, "chrome") + rounded(4.4, 4.4, 11.6, 11.6, 5, 5.6, "chrome", 1.8)
             + [Box((3, 0, 7.2), (13, 1, 8.8), "chrome"), Box((7.2, 0, 3), (8.8, 1, 13), "chrome")])


ALL23 = [
    ("school_toilet_stall", STALL, (1, 2, 1), "", "학교 변기 칸", "School Toilet Stall", "facility"),
    ("school_washbasin", SCHOOL_BASIN, (1, 2, 1), "", "학교 세면대 (거울)", "School Washbasin", "facility"),
    ("snack_drink_fridge", DRINK_FRIDGE, (1, 3, 1), "minecraft:translucent", "매점 음료 냉장고", "Snack Bar Drink Fridge", "facility"),
    ("snack_wall_rack", SNACK_SHELF, (1, 2, 1), "", "매점 벽 진열대", "Snack Bar Wall Rack", "facility"),
    ("snack_counter", SNACK_COUNTER, (1, 1, 1), "", "매점 계산대", "Snack Bar Counter", "facility"),
    ("snack_counter_pos", SNACK_COUNTER_POS, (1, 1, 1), "", "매점 계산대 (포스)", "Snack Bar POS Counter", "facility"),
    ("infirmary_bed", INF_BED, (1, 1, 2), "", "보건실 침대", "Infirmary Bed", "facility"),
    ("medicine_cabinet_glass", MED_CAB, (1, 3, 1), "minecraft:translucent", "보건실 약품장", "Medicine Cabinet", "facility"),
    ("reagent_cabinet", REAGENT_CAB, (1, 3, 1), "minecraft:translucent", "과학실 시약장", "Reagent Cabinet", "facility"),
    ("staff_desk", STAFF_DESK, (2, 1, 1), "", "교직원 책상", "Staff Desk", "facility"),
    ("principal_desk", PRINCIPAL_DESK, (3, 1, 1), "", "교장 집무 책상", "Principal's Desk", "facility"),
    ("office_chair_mesh", OFFICE_CHAIR, (1, 1, 1), "", "사무 의자 (메시)", "Mesh Office Chair", "facility"),
    ("principal_chair", PRINCIPAL_CHAIR, (1, 1, 1), "", "교장 의자", "Principal's Chair", "facility"),
    ("meeting_table_seg", MEETING_TABLE, (1, 1, 1), "", "회의 테이블 (이어 붙임)", "Meeting Table Segment", "facility"),
    ("meeting_chair", MEETING_CHAIR, (1, 1, 1), "", "회의 의자", "Meeting Chair", "facility"),
    ("school_shoe_locker", SHOE_LOCKER, (1, 2, 1), "", "학교 신발장", "School Shoe Locker", "facility"),
    ("lobby_info_desk", INFO_DESK, (1, 1, 1), "", "로비 안내 데스크", "Lobby Info Desk", "facility"),
    ("steel_file_cabinet", FILE_CAB, (1, 2, 1), "", "철제 서류장", "Steel File Cabinet", "facility"),
    ("safe_cabinet", SAFE_CAB, (1, 3, 1), "", "금고 · 서류장", "Safe Cabinet", "facility"),
    ("admin_counter", ADMIN_COUNTER, (1, 1, 1), "minecraft:translucent", "행정실 민원 카운터", "Admin Service Counter", "facility"),
    ("serving_counter", SERVING, (1, 1, 1), "minecraft:translucent", "급식 배식대", "Cafeteria Serving Counter", "facility"),
    ("cafeteria_table", CAFE_TABLE, (1, 1, 1), "", "급식실 식탁 (이어 붙임)", "Cafeteria Table", "facility"),
    ("cafeteria_stool", CAFE_STOOL, (1, 1, 1), "", "급식실 의자", "Cafeteria Stool", "facility"),
    ("broadcast_console", CONSOLE, (1, 1, 1), "", "방송 콘솔", "Broadcast Console", "facility"),
    ("mic_desk", MIC_DESK, (2, 1, 1), "", "녹음 부스 마이크 책상", "Recording Mic Desk", "facility"),
    ("equipment_rack", EQ_RACK, (1, 3, 1), "", "방송 장비 랙", "Equipment Rack", "facility"),
    ("reception_sofa_3", REC_SOFA, (3, 1, 1), "", "응접 소파 (가죽)", "Reception Sofa", "facility"),
    ("reception_table_3", REC_TABLE, (3, 1, 1), "", "응접 테이블", "Reception Table", "facility"),
    ("library_shelf", LIB_SHELF, (1, 3, 1), "", "도서관 벽 서가", "Library Wall Shelf", "facility"),
    ("library_shelf_double", LIB_SHELF2, (1, 3, 1), "", "도서관 양면 서가", "Library Double Shelf", "facility"),
    ("reading_table_seg", LIB_TABLE, (1, 1, 1), "", "열람 테이블 (이어 붙임)", "Reading Table Segment", "facility"),
    ("library_chair", LIB_CHAIR, (1, 1, 1), "", "열람 의자", "Library Chair", "facility"),
    ("student_desk", STUDENT_DESK, (1, 1, 1), "", "학생 책상", "Student Desk", "facility"),
    ("student_chair", STUDENT_CHAIR, (1, 1, 1), "", "학생 의자", "Student Chair", "facility"),
    ("staff_board", STAFF_BOARD, (1, 2, 1), "", "오선 칠판", "Music Staff Board", "facility"),
    ("bulletin_board", BULLETIN, (1, 2, 1), "", "게시판", "Bulletin Board", "facility"),
    ("instrument_cabinet", INSTRUMENT_CAB, (1, 3, 1), "", "악기장", "Instrument Cabinet", "facility"),
    ("teaching_aid_shelf", AID_SHELF, (1, 3, 1), "", "교구 선반", "Teaching Aid Shelf", "facility"),
    ("wall_screen", WALL_SCREEN, (1, 2, 1), "", "벽 스크린 (이어 붙임)", "Wall Screen", "facility"),
    ("stage_screen", STAGE_SCREEN, (1, 3, 1), "", "무대 스크린", "Stage Screen", "facility"),
    ("auditorium_seat", AUD_SEAT, (1, 1, 1), "", "강당 객석", "Auditorium Seat", "facility"),
    ("commons_table", COMMONS_TABLE, (1, 1, 1), "", "러닝커먼즈 원형 테이블", "Commons Round Table", "facility"),
    ("commons_chair", COMMONS_CHAIR, (1, 1, 1), "", "러닝커먼즈 의자 (빨간 쿠션)", "Commons Chair", "facility"),
    ("pc_desk", PC_DESK, (1, 1, 1), "", "컴퓨터실 PC 책상", "Computer Lab Desk", "facility"),
    ("pc_chair", PC_CHAIR, (1, 1, 1), "", "컴퓨터실 의자", "Computer Lab Chair", "facility"),
    ("study_carrel", CARREL, (1, 1, 1), "", "칸막이 책상", "Study Carrel", "facility"),
    ("book_locker", BOOK_LOCKER, (1, 2, 1), "", "책 사물함", "Book Locker", "facility"),
    ("lab_counter", LAB_COUNTER, (1, 1, 1), "", "실험 조리대", "Lab Counter", "facility"),
    ("lab_sink_counter", LAB_SINK, (1, 1, 1), "", "실험 개수대", "Lab Sink Counter", "facility"),
    ("lab_bench", LAB_BENCH, (2, 1, 2), "", "실험대", "Lab Bench", "facility"),
    ("lab_stool", LAB_STOOL, (1, 1, 1), "", "실험 의자", "Lab Stool", "facility"),
]

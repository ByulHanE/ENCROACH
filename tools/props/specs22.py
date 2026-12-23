"""22차 오브젝트 (요구 #205 확장판 · 개방감): 민트숲약국 새 집기 + 주택 · 원룸 · 아파트 · 오피스텔 가구 — 전부 오리지날.
기존 오브젝트를 돌려 쓰지 않고 공간 용도에 맞게 새로 만듦 (테이블 · 의자는 각각 따로). 유리 들어간 것은 반투명(셰이더에서 안이 비침).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 여러 칸: x 0..16w, y 0..16h, z 0..16d."""
import math, random
from PIL import Image, ImageDraw
from core import Box, MATS, solid, octagon
import specs2, specs6, specs8, specs11, specs16, specs17, specs20, specs21                       # 재질
from specs17 import hires, txt
from specs21 import rounded, paste_img, LOGO_PH

G = "clear_glass"
MATS.update({
    # 패브릭 · 가죽
    "fab_gray": solid((128, 130, 134), 4, 0.9, 0.0), "fab_gray_d": solid((96, 98, 102), 3, 0.9, 0.0),
    "fab_beige": solid((206, 190, 164), 4, 0.9, 0.0), "fab_beige_d": solid((176, 160, 134), 3, 0.9, 0.0),
    "fab_navy": solid((46, 58, 92), 4, 0.9, 0.0), "fab_navy_d": solid((32, 40, 66), 3, 0.9, 0.0),
    "fab_mint": solid((96, 178, 160), 4, 0.9, 0.0), "fab_mint_d": solid((66, 140, 124), 3, 0.9, 0.0),
    "fab_cream": solid((232, 226, 210), 3, 0.92, 0.0), "fab_mustard": solid((206, 158, 52), 4, 0.9, 0.0),
    "leather_cognac": solid((150, 86, 44), 4, 0.88, 0.0), "rattan": solid((176, 136, 84), 7, 0.82, 0.01),
    # 나무 · 돌 · 금속
    "oak_nat": solid((186, 146, 98), 5, 0.86, 0.0), "oak_nat_d": solid((150, 112, 70), 4, 0.86, 0.0),
    "walnut_d": solid((92, 62, 40), 4, 0.86, 0.0), "ash_white": solid((222, 206, 178), 4, 0.88, 0.0),
    "teak": solid((140, 96, 58), 6, 0.84, 0.01), "marble_w": solid((236, 234, 230), 3, 0.94, 0.0),
    "marble_vein": solid((182, 180, 176), 2, 0.94, 0.0), "lacquer_w": solid((240, 240, 236), 1, 0.96, 0.0),
    "lacquer_g": solid((84, 90, 92), 2, 0.94, 0.0), "lacquer_sage": solid((150, 166, 146), 2, 0.94, 0.0),
    "matte_black": solid((30, 30, 32), 2, 0.92, 0.0), "brass_b": solid((190, 152, 80), 3, 0.86, 0.0, brushed=True),
    "inox": solid((196, 200, 204), 3, 0.84, 0.01, brushed=True), "glass_dark": solid((30, 36, 40), 1, 0.96, 0.0),
    "ceramic_w": solid((246, 246, 244), 1, 0.97, 0.0), "ceramic_g": solid((210, 212, 210), 2, 0.95, 0.0),
    "rubber_k": solid((36, 36, 36), 2, 0.92, 0.0), "pot_terra": solid((176, 102, 70), 5, 0.84, 0.01),
    "pot_conc": solid((150, 150, 146), 6, 0.84, 0.02), "led_w": solid((252, 250, 240), 1, 1.0, 0.0),
    "car_white": solid((232, 234, 236), 2, 0.94, 0.0), "car_silver": solid((168, 172, 178), 3, 0.9, 0.0, brushed=True),
    "car_tire": solid((34, 34, 34), 3, 0.9, 0.0), "car_rim": solid((150, 154, 158), 3, 0.86, 0.0),
    "lamp_red": solid((200, 30, 30), 1, 0.96, 0.0), "lamp_amber2": solid((240, 160, 30), 1, 0.96, 0.0),
    "towel_w": solid((240, 238, 232), 4, 0.9, 0.0), "towel_g": solid((150, 176, 160), 4, 0.9, 0.0),
    "sheet_w": solid((244, 244, 240), 2, 0.95, 0.0), "duvet_gray": solid((176, 180, 186), 3, 0.92, 0.0),
    "duvet_beige": solid((220, 206, 182), 3, 0.92, 0.0), "duvet_sage": solid((168, 184, 160), 3, 0.92, 0.0),
    "duvet_blue": solid((150, 170, 196), 3, 0.92, 0.0), "throw_mustard": solid((200, 150, 60), 4, 0.9, 0.0),
    "book_r": solid((150, 50, 46), 2, 0.9, 0.0), "book_b": solid((50, 72, 120), 2, 0.9, 0.0), "book_g": solid((62, 104, 70), 2, 0.9, 0.0),
    "book_y": solid((206, 170, 70), 2, 0.9, 0.0), "book_w": solid((232, 228, 216), 2, 0.9, 0.0), "book_k": solid((40, 40, 44), 2, 0.9, 0.0),
    "leaf_a": solid((70, 120, 60), 8, 0.82, 0.0), "leaf_b": solid((96, 146, 72), 8, 0.82, 0.0), "leaf_c": solid((52, 96, 52), 7, 0.82, 0.0),
    "bin_blue": solid((40, 96, 170), 2, 0.92, 0.0), "bin_yellow": solid((226, 180, 40), 2, 0.92, 0.0), "bin_green": solid((60, 140, 80), 2, 0.92, 0.0),
})
BOOKS = ["book_r", "book_b", "book_g", "book_y", "book_w", "book_k", "goods1", "goods3", "goods5"]


# ================================================================== 공통 도우미
def legs(x0, z0, x1, z1, y0, y1, mat, t=1.2):
    return [Box((x - t / 2, y0, z - t / 2), (x + t / 2, y1, z + t / 2), mat) for x in (x0, x1) for z in (z0, z1)]

def cyl(cx, cz, r, y0, y1, mat, order=0):
    return octagon(cx, cz, r, y0, y1, mat, order=order) if r > 0.9 else [Box((cx - r, y0, cz - r), (cx + r, y1, cz + r), mat)]

def piped(x0, y0, z0, x1, y1, z1, mat, pipe):
    """쿠션 (윗면 테두리에 이음매 줄)"""
    return [Box((x0, y0, z0), (x1, y1, z1), mat),
            Box((x0 - 0.15, y1 - 0.5, z0 - 0.15), (x1 + 0.15, y1 - 0.2, z0 + 0.15), pipe),
            Box((x0 - 0.15, y1 - 0.5, z1 - 0.15), (x1 + 0.15, y1 - 0.2, z1 + 0.15), pipe)]

def books(x0, x1, y, z0, z1, rnd, hmin=4, hmax=7.5):
    out = []; x = x0
    while x < x1 - 0.8:
        w = rnd.choice((0.8, 1.0, 1.2, 1.4)); h = rnd.uniform(hmin, hmax)
        if rnd.random() < 0.08: x += 1.2; continue
        out.append(Box((x, y, z0 + rnd.uniform(0, 1.2)), (min(x + w, x1), y + h, z1), rnd.choice(BOOKS)))
        x += w + 0.05
    return out

def frame_face(img, face, col=(40, 40, 40), w=None):
    d = ImageDraw.Draw(img); W, H = img.size
    d.rectangle((0, 0, W - 1, H - 1), outline=col, width=w or max(1, W // 40))


# ================================================================== 민트숲약국
# 정수기 (1×2): 흰 몸통 · 앞 터치 판 · 온수(빨강)/정수(파랑) 꼭지 · 물받이 · 옆 컵 디스펜서
def purifier_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(240, 242, 242, 255))
    d.rounded_rectangle((w * 0.16, h * 0.08, w * 0.84, h * 0.3), radius=int(w * 0.06), fill=(30, 36, 44, 255))
    txt(img, "12°C", w * 0.36, h * 0.17, h * 0.08, (120, 200, 255, 255)); txt(img, "85°C", w * 0.64, h * 0.17, h * 0.08, (255, 120, 90, 255))
    for k, c in enumerate(((60, 140, 230), (230, 70, 60), (120, 200, 120))):
        d.ellipse((w * (0.22 + 0.22 * k), h * 0.24, w * (0.32 + 0.22 * k), h * 0.28), fill=c + (255,))
    txt(img, "민트숲", w * 0.5, h * 0.92, h * 0.05, (52, 142, 124, 255))
PURIFIER = ([Box((3, 0, 3), (13, 30, 14.5), "machine_white"), Box((3.2, 18, 2.6), (12.8, 29.6, 3), hires("machine_white", purifier_face))]
            + [Box((3, 30, 3), (13, 31, 14.5), "mint")]
            + [Box((5.2, 14, 2.4), (7.2, 18, 4), "machine_white"), Box((8.8, 14, 2.4), (10.8, 18, 4), "machine_white"),
               Box((5.8, 13, 2.8), (6.6, 14, 3.4), "chrome"), Box((9.4, 13, 2.8), (10.2, 14, 3.4), "chrome"),
               Box((5.4, 16.6, 2.2), (6.9, 17.4, 2.4), "lamp_red", glow=True), Box((9, 16.6, 2.2), (10.6, 17.4, 2.4), "bin_blue"),
               Box((4, 7, 1.6), (12, 8, 6), "plastic_gray"), Box((4.4, 8, 1.8), (11.6, 8.3, 5.8), "rubber_k"),       # 물받이 + 고무 망
               Box((13, 12, 7), (15, 26, 10), "plastic_white"), Box((13.2, 24, 7.4), (14.8, 26, 9.6), G, order=8),     # 옆 컵 디스펜서
               Box((13.4, 11, 7.6), (14.6, 12, 9.4), "plastic_white"), Box((4, 0, 3.4), (12, 0.6, 14), "rubber_k")])

# 브로셔 · 영양제 랙 (1×2, 벽 붙음): 민트 옆판 · 비스듬한 칸 4단에 안내 책자 · 아래 칸 영양제 상자
def brochure(c, title):
    def fn(img, face):
        w, h = img.size; d = ImageDraw.Draw(img)
        d.rectangle((0, 0, w, h), fill=(250, 250, 246, 255)); d.rectangle((0, 0, w, h * 0.32), fill=c + (255,))
        txt(img, title, w / 2, h * 0.16, h * 0.18, (255, 255, 255, 255), maxw=w * 0.9)
        for k in range(4): d.line((w * 0.12, h * (0.45 + 0.12 * k), w * 0.88, h * (0.45 + 0.12 * k)), fill=(150, 150, 150, 255), width=1)
    return fn
def _brochure_rack():
    out = [Box((0.5, 0, 11), (15.5, 31, 16), "mint_light"), Box((0, 0, 4), (1.2, 31, 16), "mint"), Box((14.8, 0, 4), (16, 31, 16), "mint"),
           Box((0, 31, 3.6), (16, 32, 16), "mint"), Box((1.2, 0, 4.6), (14.8, 1.4, 16), "mint")]
    titles = [((52, 142, 124), "혈압"), ((210, 110, 60), "당뇨"), ((70, 110, 180), "금연"), ((180, 70, 110), "여성건강"),
              ((120, 150, 60), "비타민"), ((90, 90, 160), "수면"), ((200, 150, 40), "관절"), ((60, 150, 170), "어린이약")]
    for r, y in enumerate((14, 19, 24)):
        out.append(Box((1.2, y - 0.4, 6), (14.8, y, 11), "shelf_white"))
        out.append(Box((1.2, y, 5.4), (14.8, y + 2.2, 6), G, order=8))                                         # 앞 투명 칸막이
        for k in range(2):
            c, t = titles[(r * 2 + k) % len(titles)]
            out.append(Box((1.8 + k * 6.6, y, 7.6), (7.6 + k * 6.6, y + 7.4, 8.4), hires("paper", brochure(c, t), faces=("north",))))
    rnd = random.Random(22); x = 1.6
    for y in (1.4, 7.4):
        out.append(Box((1.2, y + 5.6, 4.6), (14.8, y + 6, 11), "shelf_white")) if y == 1.4 else None
        x = 1.6
        while x < 13.8:
            bw = rnd.choice((2.4, 3.0, 3.6)); bh = rnd.choice((3.0, 3.8, 4.4))
            out.append(Box((x, y, 6), (min(x + bw, 14.4), y + bh, 10), rnd.choice(["goods0", "goods2", "goods4", "goods6", "pack1", "pack3", "plastic_white"])))
            x += bw + 0.4
    return out
BROCHURE_RACK = _brochure_rack()

# 대기 의자 (1칸, 이어 놓는 빔 의자): 민트 패브릭 좌석 · 등받이 · 크롬 빔 · 다리 (칸마다 다리 하나씩)
WAIT_CHAIR = (piped(1.2, 6.4, 1.5, 14.8, 8.4, 13.5, "fab_mint", "fab_mint_d")
              + [Box((1.2, 8.4, 11.8), (14.8, 19, 13.6), "fab_mint"), Box((1.6, 9, 13.6), (14.4, 18.4, 14.2), "fab_mint_d"),
                 Box((0, 5.2, 6.8), (16, 6.4, 8.4), "chrome"), Box((0, 5.2, 12.4), (16, 6.4, 13.6), "chrome"),          # 가로 빔 둘 (옆 의자와 이어짐)
                 Box((7.2, 0, 6.8), (8.8, 5.2, 8.4), "chrome"), Box((7.2, 0, 12.4), (8.8, 5.2, 13.6), "chrome"),
                 Box((4.4, 0, 6), (11.6, 0.6, 14.4), "chrome"), Box((6, 6.4, 12.6), (10, 9, 13.4), "chrome")])

# 상담 · 계산 카운터 (1칸 이어 붙임, 정면 = 손님 쪽): 민트 앞판(가로 홈) · 흰 인조대리석 상판 · 뒤(약사 쪽) 선반 · 걸레받이
def _counter(pos=False):
    out = [Box((0, 1, 1.2), (16, 15, 3), "mint"), Box((0, 0, 1.6), (16, 1, 15.5), "matte_black"),
           Box((0, 1, 3), (16, 15, 15.5), "shelf_white", faces=("south", "up", "down", "east", "west")),
           Box((0, 15, 0.4), (16, 16.4, 16), "counter_white"), Box((0, 15.6, 0), (16, 16.4, 0.4), "counter_white"),
           Box((0, 6.8, 0.9), (16, 7.4, 1.2), "mint_light"), Box((0, 10.4, 0.9), (16, 11, 1.2), "mint_light"),         # 앞판 가로 홈
           Box((0.5, 7, 4), (15.5, 7.6, 15), "shelf_white"), Box((0, 1, 15), (16, 15, 15.5), "shelf_white", faces=("south",))]
    rnd = random.Random(31 + pos)
    x = 1
    while x < 14.5:                                                                                               # 뒤 선반 위 약 봉투 · 처방전 상자
        bw = rnd.choice((2.2, 3.0, 3.6)); out.append(Box((x, 7.6, 6), (min(x + bw, 15), 7.6 + rnd.choice((2.4, 3.2, 4.0)), 13), rnd.choice(["paper", "pack0", "pack4", "plastic_white"])))
        x += bw + 0.6
    if pos:
        out += [Box((3, 16.4, 9), (13, 17, 13), "matte_black"), Box((7, 17, 10.4), (9, 21, 11.6), "matte_black"),          # 모니터 받침 · 목
                Box((2.6, 20, 9.6), (13.4, 28, 10.6), hires("matte_black", lambda im, f: (ImageDraw.Draw(im).rectangle((im.size[0] * 0.05, im.size[1] * 0.07, im.size[0] * 0.95, im.size[1] * 0.93), fill=(40, 120, 150, 255)),
                                                                                txt(im, "POS", im.size[0] / 2, im.size[1] / 2, im.size[1] * 0.3, (230, 250, 255, 255))), faces=("south",)), faces=("north", "south", "east", "west", "up")),
                Box((2.6, 20, 9.4), (13.4, 28, 9.6), "matte_black"),
                Box((1.4, 16.4, 3), (5, 17.4, 7.4), "matte_black"), Box((1.8, 17.4, 3.4), (4.6, 18, 5.6), "screen"),        # 카드 단말기
                Box((11.5, 16.4, 2.4), (14, 21, 4.6), "plastic_white"), Box((12.2, 21, 3), (13.3, 22.6, 4), "promo_pink")]  # 손소독제
    else:
        out += [Box((4, 16.4, 3), (12, 16.8, 9), "paper"), Box((10.5, 16.4, 9.5), (12.5, 19.5, 11.5), "goods3")]
    return out
PH_COUNTER = _counter(False)
PH_COUNTER_POS = _counter(True)

# 건강 포스터대 (2×2): 크롬 받침 · 두 기둥 · 앞뒤 포스터 판(앞: 독감 예방 접종 · 뒤: 복약 안내)
def poster(title, sub, c):
    def fn(img, face):
        w, h = img.size; d = ImageDraw.Draw(img)
        d.rectangle((0, 0, w, h), fill=(250, 250, 246, 255))
        d.rectangle((0, 0, w, h * 0.3), fill=c + (255,))
        txt(img, title, w / 2, h * 0.15, h * 0.12, (255, 255, 255, 255), maxw=w * 0.9)
        txt(img, sub, w / 2, h * 0.4, h * 0.06, (60, 60, 60, 255), maxw=w * 0.86)
        d.ellipse((w * 0.32, h * 0.5, w * 0.68, h * 0.78), fill=c + (255,)); d.rectangle((w * 0.46, h * 0.55, w * 0.54, h * 0.73), fill=(255, 255, 255, 255))
        d.rectangle((w * 0.38, h * 0.61, w * 0.62, h * 0.67), fill=(255, 255, 255, 255))
        txt(img, "민트숲약국", w / 2, h * 0.9, h * 0.05, c + (255,))
    return fn
POSTER_STAND = ([Box((3, 0, 5), (29, 1, 11), "chrome"), Box((5, 1, 7.4), (6.4, 30, 8.6), "chrome"), Box((25.6, 1, 7.4), (27, 30, 8.6), "chrome"),
                 Box((6.4, 6, 7.2), (25.6, 30, 8.8), "chrome", faces=("up", "down", "east", "west")),
                 Box((6.8, 6.4, 6.8), (25.2, 29.6, 7.2), hires("paper", poster("독감 예방접종", "약국에서 상담하세요", (52, 142, 124)), faces=("north",))),
                 Box((6.8, 6.4, 8.8), (25.2, 29.6, 9.2), hires("paper", poster("올바른 복약", "식후 30분 · 정해진 양", (70, 110, 180)), faces=("south",)))]
                + [Box((x, 29.6, 6.6), (x + 1.2, 30.4, 9.4), "chrome") for x in (5.4, 25.6)])

# 낮은 곤돌라 진열대 (1칸 이어 붙임): 흰 몸통 · 2단 · 앞 가격표 띠(민트) · 상품(밴드 · 파스 · 마스크)
def _gondola():
    rnd = random.Random(41)
    out = [Box((0, 0, 2), (16, 1.6, 14), "matte_black"), Box((0, 1.6, 7), (16, 13, 9), "shelf_white"),
           Box((0, 1.6, 2.4), (16, 2.4, 13.6), "shelf_white"), Box((0, 7.2, 2.4), (16, 8, 13.6), "shelf_white"),
           Box((0, 13, 2), (16, 14, 14), "shelf_white"), Box((0, 6.4, 1.8), (16, 7.6, 2.4), "mint"), Box((0, 1.6, 1.8), (16, 2.8, 2.4), "mint")]
    for y in (2.4, 8.0):
        for side in ((2.6, 6.8), (9.2, 13.4)):
            x = 0.6
            while x < 15:
                bw = rnd.choice((2.0, 2.6, 3.2)); bh = rnd.choice((2.4, 3.2, 4.2))
                out.append(Box((x, y, side[0]), (min(x + bw, 15.6), y + bh, side[1]), rnd.choice(["goods1", "goods2", "goods5", "goods7", "pack2", "pack5", "plastic_white", "promo_yellow"])))
                x += bw + 0.35
    out += [Box((2, 14, 5), (6, 16, 11), "pack3"), Box((7, 14, 5), (10, 17, 11), "goods4")]
    return out
GONDOLA_LOW = _gondola()

# 조제대 (2×1, 정면 = 약사): 흰 몸통 서랍 6 · 스테인리스 상판 · 알약 세는 판 · 주걱 · 약병 · 라벨 프린터 · 막자사발
DISP_TABLE = ([Box((0.5, 0, 2), (31.5, 1, 15), "matte_black"), Box((0.5, 1, 2), (31.5, 14, 15.5), "machine_white"),
               Box((0, 14, 0.8), (32, 15.2, 16), "inox")]
              + [Box((1.4 + c * 10, 1.8 + r * 6, 1.6), (10.6 + c * 10, 7 + r * 6, 2), "machine_white") for c in range(3) for r in range(2)]
              + [Box((5 + c * 10, 4 + r * 6, 1.2), (7 + c * 10, 4.6 + r * 6, 1.6), "chrome") for c in range(3) for r in range(2)]
              + [Box((3, 15.2, 4), (11, 15.8, 10), "plastic_dark"), Box((3.6, 15.8, 4.6), (10.4, 16, 9.4), "goods3"),        # 알약 세는 판
                 Box((5, 16, 5.4), (9.4, 16.3, 6.2), "chrome"),
                 Box((14, 15.2, 9), (19, 19.6, 14), "machine_white"), Box((14.6, 16, 8.6), (18.4, 17, 9), "matte_black"),      # 라벨 프린터
                 Box((15, 17.4, 8.6), (18, 18, 8.8), "paper")]
              + cyl(23, 6, 1.4, 15.2, 19.5, "bin_green") + cyl(26, 6, 1.4, 15.2, 18.6, "goods6") + cyl(29, 6, 1.2, 15.2, 18, "plastic_white")
              + cyl(25, 11, 2.2, 15.2, 17, "ceramic_w") + [Box((24.6, 16.4, 10.6), (25.4, 20, 11.4), "ceramic_w")])               # 막자사발 + 막자

# 약사용 서랍장 (1×3, 벽 붙음): 아래 작은 서랍 4×4(이름표) · 가운데 작업 칸(상판) · 위 민트 상부장 유리문(안 약병 비침)
def drawer_labels(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(236, 236, 230, 255))
    for r in range(4):
        for c in range(3):
            x0, y0 = w * (0.02 + c * 0.33), h * (0.02 + r * 0.245)
            d.rectangle((x0, y0, x0 + w * 0.3, y0 + h * 0.225), fill=(248, 248, 244, 255), outline=(170, 170, 160, 255))
            d.rectangle((x0 + w * 0.08, y0 + h * 0.04, x0 + w * 0.22, y0 + h * 0.09), fill=(255, 255, 255, 255), outline=(120, 120, 120, 255))
            d.rectangle((x0 + w * 0.12, y0 + h * 0.15, x0 + w * 0.18, y0 + h * 0.18), fill=(150, 150, 150, 255))
def _drawer():
    out = [Box((0.4, 0, 3), (15.6, 1, 16), "matte_black"), Box((0.4, 1, 3), (15.6, 15, 16), "shelf_white"),
           Box((0.6, 1.4, 2.6), (15.4, 14.6, 3), hires("shelf_white", drawer_labels)),
           Box((0, 15, 1.6), (16, 16.2, 16), "counter_white"),                                                       # 작업 상판
           Box((0.4, 16.2, 14), (15.6, 24, 16), "mint_light"),                                                       # 뒤판 (가운데 칸)
           Box((2, 16.2, 6), (6, 21, 11), "paper"), Box((7, 16.2, 9), (12, 18, 13), "plastic_white"),
           Box((0.4, 24, 6), (15.6, 47, 16), "mint"), Box((0.8, 24.6, 5.4), (7.8, 46.4, 6), G, order=9),
           Box((8.2, 24.6, 5.4), (15.2, 46.4, 6), G, order=9),
           Box((0.4, 24, 5.4), (0.8, 47, 6), "mint"), Box((7.8, 24, 5.4), (8.2, 47, 6), "mint"), Box((15.2, 24, 5.4), (15.6, 47, 6), "mint"),
           Box((0.4, 46.4, 5.4), (15.6, 47, 6), "mint"), Box((0.4, 24, 5.4), (15.6, 24.6, 6), "mint"),
           Box((6.8, 34, 4.8), (7.4, 37, 5.4), "chrome"), Box((8.6, 34, 4.8), (9.2, 37, 5.4), "chrome"),
           Box((1, 35, 6.4), (15, 35.6, 15.6), "shelf_white")]
    rnd = random.Random(52)
    for y in (24.6, 35.6):                                                                                       # 유리문 안 약병 (비쳐 보임)
        x = 1.2
        while x < 14.4:
            r = rnd.choice((1.0, 1.2, 1.5)); hh = rnd.choice((4, 5, 6.5))
            out += cyl(x + r, 10, r, y, y + hh, rnd.choice(["bottle0", "bottle2", "bottle4", "plastic_white", "goods6"]))
            x += 2 * r + 0.5
    return out
DRAWER_CAB = _drawer()

# 분리수거함 (3×1): 파랑(플라스틱) · 노랑(캔) · 초록(종이) 통 · 둥근 투입구 · 라벨
def bin_label(word, c):
    def fn(img, face):
        w, h = img.size; d = ImageDraw.Draw(img)
        d.rectangle((0, 0, w, h), fill=c + (255,))
        d.rounded_rectangle((w * 0.12, h * 0.2, w * 0.88, h * 0.55), radius=int(w * 0.05), fill=(255, 255, 255, 255))
        txt(img, word, w / 2, h * 0.37, h * 0.18, c + (255,), maxw=w * 0.7)
    return fn
def _bins():
    out = []
    for k, (m, word, c) in enumerate((("bin_blue", "플라스틱", (40, 96, 170)), ("bin_yellow", "캔 · 병", (226, 180, 40)), ("bin_green", "종이", (60, 140, 80)))):
        x0 = k * 16
        out += [Box((x0 + 1.4, 0, 2.4), (x0 + 14.6, 14, 14.6), hires(m, bin_label(word, c), faces=("north",))),
                Box((x0 + 1, 14, 2), (x0 + 15, 15.4, 15), "lgray" if "lgray" in MATS else "plastic_gray"),
                Box((x0 + 5, 15.4, 5), (x0 + 11, 15.6, 11), "rubber_k"), Box((x0 + 2, 0, 3), (x0 + 14, 0.6, 14), "rubber_k")]
    return out
RECYCLE3 = _bins()


# ================================================================== 거실: 소파 · 안락의자
def sofa(n, fab, dark, leg="oak_nat_d", arms=(True, True), back=("south",), seat_h=7.5):
    W = 16 * n
    out = [Box((0.5, 1.6, 1.5), (W - 0.5, 4.5, 15.5), dark)]                                                 # 몸통 아래 틀
    ax0 = 2.6 if arms[0] else 0.3; ax1 = W - 2.6 if arms[1] else W - 0.3
    if arms[0]: out += [Box((0.3, 1.6, 1.2), (2.6, 11.5, 15.5), fab), Box((0.2, 11.5, 1.2), (2.7, 12.1, 15.5), dark)]
    if arms[1]: out += [Box((W - 2.6, 1.6, 1.2), (W - 0.3, 11.5, 15.5), fab), Box((W - 2.7, 11.5, 1.2), (W - 0.2, 12.1, 15.5), dark)]
    if "south" in back: out += [Box((ax0, 4.5, 12), (ax1, 16.5, 15.5), fab)]
    nseat = max(1, round((ax1 - ax0) / 15))
    sw = (ax1 - ax0) / nseat
    for k in range(nseat):
        x0 = ax0 + k * sw + 0.15
        out += piped(x0, 4.5, 1.6, x0 + sw - 0.3, seat_h, 12, fab, dark)                                       # 앉는 쿠션
        if "south" in back: out += [Box((x0 + 0.3, seat_h, 9.4), (x0 + sw - 0.6, 15.6, 12), fab), Box((x0 + 0.6, 15.6, 9.8), (x0 + sw - 0.9, 16.2, 11.8), fab)]
    if "west" in back: out += [Box((0.3, 4.5, 1.2), (3.6, 16.5, 15.5), fab), Box((3.6, seat_h, 1.6), (6.2, 15.6, 12), fab)]
    out += legs(2, 2.6, W - 2, 14.4, 0, 1.6, leg, 1.4)
    if n >= 3:
        out += [Box((W * 0.1, 1.6 if False else 7.5, 9.0), (W * 0.1 + 6, 12.5, 11.0), "throw_mustard" if fab != "fab_beige" else "fab_cream")]  # 쿠션 하나
    return out
SOFA_G2, SOFA_G3, SOFA_G4 = sofa(2, "fab_gray", "fab_gray_d"), sofa(3, "fab_gray", "fab_gray_d"), sofa(4, "fab_gray", "fab_gray_d")
SOFA_CORNER = sofa(1, "fab_gray", "fab_gray_d", arms=(False, False), back=("south", "west"))
SOFA_B3 = sofa(3, "fab_beige", "fab_beige_d", leg="walnut_d")
SOFA_N2 = sofa(2, "fab_navy", "fab_navy_d", leg="matte_black")
ARMCHAIR = (rounded(1, 4.5, 15, 15.5, 1.6, 4.6, "leather_cognac", 1.5) if False else []) + \
    [Box((1.5, 4, 2), (14.5, 5.4, 14.5), "walnut_d"), Box((1.5, 5.4, 1.6), (3.4, 11.6, 14.5), "leather_cognac"), Box((12.6, 5.4, 1.6), (14.5, 11.6, 14.5), "leather_cognac"),
     Box((1.5, 5.4, 12), (14.5, 17, 14.8), "leather_cognac"), Box((3, 17, 12.6), (13, 18, 14.4), "leather_cognac")] + \
    piped(3.4, 5.4, 2, 12.6, 8.2, 12, "leather_cognac", "walnut_d") + [Box((3.8, 8.2, 10), (12.2, 15, 12), "leather_cognac")] + \
    [Box((x, 0, z), (x + 1.2, 4, z + 1.2), "walnut_d") for x in (2, 12.8) for z in (2.4, 12.8)]


# ================================================================== 테이블
def table(w, d, top, leg, h=12.5, thick=1.2, inset=1.6, legw=1.3, low=False, round_=False, apron=None):
    W, D = 16 * w, 16 * d
    r = min(W, D) / 2 - 0.6
    out = [Box((0.4, h - thick, 0.4), (W - 0.4, h, D - 0.4), top)] if not round_ else rounded(W / 2 - r, D / 2 - r, W / 2 + r, D / 2 + r, h - thick, h, top, r * 0.42)
    if apron: out += [Box((inset, h - thick - 2, inset), (W - inset, h - thick, D - inset), apron, faces=("north", "south", "east", "west", "down"))]
    if round_:
        out += cyl(W / 2, D / 2, 1.2, 1, h - thick, leg) + rounded(W / 2 - 4.5, D / 2 - 4.5, W / 2 + 4.5, D / 2 + 4.5, 0, 1, leg, 1.9)
    else:
        out += legs(inset + legw / 2, inset + legw / 2, W - inset - legw / 2, D - inset - legw / 2, 0, h - thick, leg, legw)
    return out
def table_dressing(b, items):
    return b + items
COFFEE2 = table(2, 1, "walnut", "matte_black", h=7, thick=1.4, inset=2) + [Box((3, 2, 3), (29, 2.8, 13), "walnut", faces=("up", "north", "south", "east", "west")),
          Box((6, 7, 4), (12, 7.8, 10), "book_b"), Box((6.4, 7.8, 4.4), (11.6, 8.4, 9.6), "book_w")] + cyl(22, 8, 2, 7, 9.5, "ceramic_w") + [Box((20.6, 9.5, 6.6), (23.4, 12, 9.4), "leaf_b")]
COFFEE3 = table(3, 1, "marble_w", "brass_b", h=7, thick=1.6, inset=2.4) + [Box((3, 7, 5), (45, 7.2, 11), "marble_vein", faces=("up",)),
          Box((10, 7, 4), (16, 7.8, 10), "book_k"), Box((10.4, 7.8, 4.4), (15.4, 8.6, 9.6), "book_y")] + cyl(34, 8, 2.4, 7, 10, "pot_conc") + [Box((32.4, 10, 6.4), (35.6, 13.4, 9.6), "leaf_a")]
SOFA_TABLE2 = table(2, 1, "oak_nat", "oak_nat_d", h=7.5, thick=1.4, inset=1.8) + [Box((2.4, 2, 2.4), (29.6, 2.8, 13.6), "oak_nat")] + \
    [Box((5, 7.5, 5), (9, 8.3, 11), "paper")] + cyl(24, 8, 1.8, 7.5, 9.6, "ceramic_g")
LOW_SQUARE = table(2, 2, "oak_nat", "oak_nat_d", h=6, thick=1.6, inset=2.4, legw=2) + [Box((6, 6, 6), (12, 6.8, 12), "paper")] + cyl(20, 20, 2.4, 6, 7.4, "ceramic_w") + cyl(20, 20, 1.6, 7.4, 8.2, "tteok" if "tteok" in MATS else "goods5")
LOW_SMALL = table(1, 1, "oak_nat", "oak_nat_d", h=6, thick=1.4, inset=1.8) + cyl(8, 8, 1.8, 6, 8.6, "ceramic_w")
SIDE_ROUND = table(1, 1, "marble_w", "brass_b", h=10, thick=1, round_=True) + cyl(8, 8, 1.4, 10, 13, "ceramic_w") + [Box((6.8, 13, 6.8), (9.2, 16, 9.2), "leaf_b")]
CONSOLE_SLIM = ([Box((0.5, 12, 8), (15.5, 13.2, 15.5), "walnut_d"), Box((1.5, 8, 8.5), (14.5, 9, 15), "walnut_d")]
                + legs(1.4, 8.8, 14.6, 14.7, 0, 12, "brass_b", 1) + cyl(4.5, 12, 1.6, 13.2, 19, "ceramic_w") + [Box((3, 19, 10.4), (6, 23, 13.6), "leaf_a"),
                Box((8, 13.2, 9.5), (14, 14, 14), "book_k"), Box((9, 14, 10), (13, 16, 12.5), "brass_b")])
OUT_TABLE2 = table(2, 1, "teak", "teak", h=12, thick=1.2, inset=1.4, legw=1.6) + [Box((x, 10.8, 1), (x + 2.2, 11.6, 15), "teak") for x in range(1, 30, 3)] + cyl(16, 8, 2, 12, 14, "pot_terra") + [Box((14.6, 14, 6.6), (17.4, 16.4, 9.4), "leaf_b")]
OUT_TABLE_SQ = table(2, 2, "teak", "teak", h=12, thick=1.2, inset=2, legw=1.8) + cyl(16, 16, 0.8, 12, 30, "lgray" if "lgray" in MATS else "steel") + rounded(2, 2, 30, 30, 27.6, 28.6, "canvas_cream", 5) + rounded(6, 6, 26, 26, 28.6, 29.6, "canvas_cream", 4) + rounded(11, 11, 21, 21, 29.6, 30.6, "canvas_cream", 2.4) + cyl(16, 16, 0.6, 31, 32, "teak")
CAFE_TABLE = table(1, 1, "marble_w", "matte_black", h=12, thick=0.8, round_=True) + cyl(8, 8, 1.2, 12, 14.5, "ceramic_w")
DINING2 = table(2, 1, "oak_nat", "oak_nat_d", h=12.5) + [Box((6, 12.5, 4), (12, 12.8, 12), "linen"), Box((20, 12.5, 4), (26, 12.8, 12), "linen")] + cyl(16, 8, 1.4, 12.5, 15.5, "ceramic_g")
DINING_SMALL = table(1, 1, "ash_white", "oak_nat_d", h=12.5, round_=True) + cyl(8, 8, 1.2, 12.5, 14, "ceramic_w")
DINING_LONG3 = table(3, 1, "walnut", "matte_black", h=12.5, thick=1.4, inset=2.2, legw=1.6, apron="walnut_d") + \
    [Box((6 + k * 14, 12.5, 4.5), (12 + k * 14, 12.8, 11.5), "linen") for k in range(3)] + cyl(24, 8, 1.6, 12.5, 16, "ceramic_w") + [Box((22.6, 16, 6.6), (25.4, 19, 9.4), "leaf_b")]
DINING6 = table(3, 2, "oak_nat", "oak_nat_d", h=12.5, thick=1.6, inset=2.4, legw=2, apron="oak_nat_d") + \
    [Box((6 + k * 14, 12.5, 3), (12 + k * 14, 12.8, 9), "linen") for k in range(3)] + [Box((6 + k * 14, 12.5, 23), (12 + k * 14, 12.8, 29), "linen") for k in range(3)] + \
    [Box((10, 12.5, 14), (38, 12.7, 18), "fab_cream")] + cyl(24, 16, 2, 12.7, 16, "ceramic_g") + cyl(16, 16, 1, 12.7, 15, "brass_b") + cyl(32, 16, 1, 12.7, 15, "brass_b")
def _island():
    out = [Box((1, 0, 1.5), (63, 1, 15), "matte_black"), Box((0.5, 1, 1), (63.5, 14.6, 15.5), "lacquer_g"),
           Box((0, 14.6, 0), (64, 16, 16), "marble_w"), Box((0, 15.9, 6), (64, 16, 6.6), "marble_vein", faces=("up",)),
           Box((20, 15.9, 2), (21, 16, 14), "marble_vein", faces=("up",))]
    out += [Box((1.4 + k * 15.6, 2, 15.5), (15.4 + k * 15.6, 13.6, 15.9), "lacquer_g") for k in range(4)]          # 뒤(주방 쪽) 문 4
    out += [Box((7 + k * 15.6, 12, 15.9), (10 + k * 15.6, 12.6, 16.3), "brass_b") for k in range(4)]
    out += [Box((-0.2, 12.6, 0), (64.2, 14.6, 0.6), "lacquer_g")]
    out += cyl(10, 8, 3.2, 16, 18, "ceramic_w") + [Box((8, 18, 7), (12, 19, 9), "goods3"), Box((9, 18, 6), (11, 19.4, 7.4), "goods5")]   # 과일 그릇
    out += cyl(52, 8, 1.4, 16, 21, "glass") + [Box((51.2, 21, 7.2), (52.8, 24, 8.8), "leaf_a")]
    return out
ISLAND4 = _island()
def _home_bar():
    out = [Box((1, 0, 2), (15, 1, 15), "matte_black"), Box((0.6, 1, 1.6), (15.4, 15, 15.4), "walnut_d"),
           Box((0, 15, 0), (16, 16.4, 16), "marble_w"), Box((0, 13, 0), (16, 15, 1.6), "walnut_d"),
           Box((1.4, 2, 1.2), (14.6, 12, 1.6), "glass_dark"),                                                        # 와인 셀러 문(진한 유리)
           Box((1.4, 2, 1.6), (14.6, 12, 2), G, order=8)]
    for r in range(3):
        for c in range(4):
            out += [Box((2.4 + c * 3.2, 3 + r * 3, 2.2), (4.6 + c * 3.2, 5.2 + r * 3, 12), "bottle4" if (r + c) % 2 else "bottle1")]
    out += [Box((3, 16.4, 4), (5, 22, 6), "bottle2"), Box((3.6, 22, 4.6), (4.4, 24, 5.4), "bottle2")] + cyl(11, 9, 1.2, 16.4, 20, G)
    return out
HOME_BAR = _home_bar()


# ================================================================== 의자 · 스툴
def chair_wood(seat="oak_nat", frame="oak_nat_d", cushion=None):
    """식탁 의자 (정면 북쪽 = 앉는 쪽, 등받이 남쪽): 다리 4 · 가로대 · 둥근 좌판 · 살 3개 등받이 · 등 띠"""
    out = legs(3.2, 3.2, 12.8, 12.8, 0, 7.6, frame, 1.4) + [Box((2.4, 7.6, 2.4), (13.6, 8.8, 13.6), seat),
          Box((3.2, 3, 3.6), (12.8, 3.8, 4.2), frame), Box((3.2, 3, 11.8), (12.8, 3.8, 12.4), frame),
          Box((12.1, 8.8, 12.1), (13.5, 19, 13.5), frame), Box((2.5, 8.8, 12.1), (3.9, 19, 13.5), frame),
          Box((3.9, 16.4, 12.2), (12.1, 18.8, 13.4), seat)]
    out += [Box((5.6 + k * 2, 8.8, 12.5), (6.4 + k * 2, 16.4, 13.1), frame) for k in range(3)]
    if cushion: out += piped(3, 8.8, 3, 13, 10, 12, cushion, frame)
    return out
CHAIR_WOOD = chair_wood()
def chair_fabric():
    out = legs(3.4, 3.4, 12.6, 12.6, 0, 7.4, "walnut_d", 1.2)
    out += [Box((2.6, 7.4, 2.4), (13.4, 9.6, 13.4), "fab_beige"), Box((2.6, 9.6, 11.6), (13.4, 20, 13.6), "fab_beige"),
            Box((2.4, 7.2, 2.2), (13.6, 7.6, 13.6), "walnut_d"), Box((3, 19.6, 11.8), (13, 20.4, 13.4), "fab_beige_d"),
            Box((7.6, 10.4, 13.6), (8.4, 18, 13.8), "fab_beige_d")]                                                  # 뒤 박음질
    return out
CHAIR_FABRIC = chair_fabric()
STOOL_WOOD = (cyl(8, 8, 5, 15, 16.4, "oak_nat") + cyl(8, 8, 4.4, 14.4, 15, "oak_nat_d")
              + [Box((x - 0.6, 0, z - 0.6), (x + 0.6, 14.4, z + 0.6), "matte_black") for x, z in ((4.6, 4.6), (11.4, 4.6), (4.6, 11.4), (11.4, 11.4))]
              + [Box((4.6, 5, 4), (11.4, 5.6, 4.6), "matte_black"), Box((4.6, 5, 11.4), (11.4, 5.6, 12), "matte_black"),
                 Box((4, 5, 4.6), (4.6, 5.6, 11.4), "matte_black"), Box((11.4, 5, 4.6), (12, 5.6, 11.4), "matte_black"),
                 Box((4.6, 16.4, 12), (11.4, 20, 12.8), "oak_nat")])                                                    # 낮은 등받이
OUT_CHAIR = ([Box((2, 0, 2), (3.2, 7.2, 3.2), "teak"), Box((12.8, 0, 2), (14, 7.2, 3.2), "teak"), Box((2, 0, 12.8), (3.2, 7.2, 14), "teak"), Box((12.8, 0, 12.8), (14, 7.2, 14), "teak")]
             + [Box((2, 7.2, 2), (14, 8.2, 14), "rattan")] + [Box((2.6 + k * 2.2, 8.2, 2.6), (3.8 + k * 2.2, 8.4, 13.4), "teak") for k in range(5)]
             + [Box((2, 8.2, 12.6), (14, 17, 14), "rattan"), Box((2, 8.2, 2), (3.2, 12, 12.6), "teak"), Box((12.8, 8.2, 2), (14, 12, 12.6), "teak"),
                Box((1.6, 12, 2), (3.6, 12.8, 14), "teak"), Box((12.4, 12, 2), (14.4, 12.8, 14), "teak")]
             + piped(3.4, 8.4, 3, 12.6, 10, 12.4, "canvas_cream", "fab_beige_d"))
CAFE_CHAIR = (cyl(8, 8, 5.2, 7.6, 8.6, "matte_black") + piped(4, 8.6, 4, 12, 9.4, 12, "fab_mustard", "matte_black")
              + [Box((x - 0.5, 0, z - 0.5), (x + 0.5, 7.6, z + 0.5), "matte_black") for x, z in ((4, 4), (12, 4), (4, 12), (12, 12))]
              + [Box((3.6, 8.6, 12), (12.4, 17, 12.8), "matte_black", faces=("north", "south", "up", "east", "west")),
                 Box((4, 11, 11.8), (12, 16, 12), "matte_black")]
              + [Box((4.6 + k * 1.8, 9, 12.1), (5.4 + k * 1.8, 16, 12.7), "matte_black") for k in range(4)])
BENCH_WOOD = ([Box((0, 7.6, 2), (16, 9, 14), "oak_nat")] + [Box((0, 7.6, 2 + k * 3), (16, 9.2, 2.3 + k * 3), "oak_nat_d") for k in range(1, 4)]
              + [Box((7, 0, 3), (9, 7.6, 13), "matte_black"), Box((6, 0, 2.6), (10, 0.6, 13.4), "matte_black"), Box((7, 6.4, 2.2), (9, 7.6, 13.8), "matte_black")])
DESK_CHAIR = (cyl(8, 8, 1.1, 2.2, 8, "chrome") + [Box((7.4, 0.8, 1), (8.6, 2.2, 15), "matte_black"), Box((1, 0.8, 7.4), (15, 2.2, 8.6), "matte_black")]
              + [Box((x - 1, 0, z - 1), (x + 1, 0.8, z + 1), "rubber_k") for x, z in ((1.6, 8), (14.4, 8), (8, 1.6), (8, 14.4))]
              + piped(2.6, 8, 2.4, 13.4, 10.2, 13, "fab_gray_d", "matte_black")
              + [Box((3, 11, 12.6), (13, 22, 14.2), "fab_gray_d"), Box((3.4, 12, 14.2), (12.6, 21, 14.6), "matte_black"),
                 Box((7.4, 8.6, 13), (8.6, 12, 14.2), "chrome"),
                 Box((1.6, 10.2, 5), (2.6, 14, 6.2), "matte_black"), Box((13.4, 10.2, 5), (14.4, 14, 6.2), "matte_black"),
                 Box((1.2, 14, 4), (3, 14.8, 10), "matte_black"), Box((13, 14, 4), (14.8, 14.8, 10), "matte_black")])


# ================================================================== TV · 책장 · 수납
def screen_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(16, 18, 22, 255))
    for k in range(int(h * 0.92)):                                                                        # 어두운 화면에 하늘 그라데이션 반사
        t = k / (h * 0.92); c = (int(24 + 30 * t), int(30 + 40 * t), int(44 + 50 * t), 255)
        d.line((w * 0.02, h * 0.04 + k, w * 0.98, h * 0.04 + k), fill=c)
    d.polygon([(w * 0.6, h * 0.04), (w * 0.75, h * 0.04), (w * 0.45, h * 0.96), (w * 0.3, h * 0.96)], fill=(70, 80, 96, 90))
def tv_unit(n):
    W = 16 * n
    out = [Box((0.5, 1.2, 8), (W - 0.5, 7.6, 15.5), "ash_white"), Box((0.3, 7.6, 7.8), (W - 0.3, 8.4, 15.7), "oak_nat"),
           Box((1, 0, 9), (W - 1, 1.2, 15), "matte_black")]
    for k in range(n * 2):                                                                                # 서랍 / 문
        x0 = 0.8 + k * (W - 1.6) / (n * 2)
        out += [Box((x0 + 0.2, 1.6, 7.6), (x0 + (W - 1.6) / (n * 2) - 0.2, 7.2, 8), "ash_white"),
                Box((x0 + (W - 1.6) / (n * 4) - 1.5, 6.2, 7.3), (x0 + (W - 1.6) / (n * 4) + 1.5, 6.6, 7.6), "brass_b")]
    tw = W - 6; x0 = 3; th = tw * 0.5
    out += [Box((x0, 10, 13.6), (x0 + tw, 10 + th, 14.4), hires("matte_black", screen_face, faces=("north",))),
            Box((x0 - 0.3, 9.7, 14.4), (x0 + tw + 0.3, 10.3 + th, 14.8), "matte_black"),
            Box((W / 2 - 3, 8.4, 11), (W / 2 + 3, 8.8, 14), "matte_black"), Box((W / 2 - 1, 8.8, 13.6), (W / 2 + 1, 10, 14.2), "matte_black"),
            Box((2, 8.4, 9), (7, 9.6, 13), "matte_black"), Box((2.4, 9.6, 9.4), (4, 10.2, 10), "led_w")]           # 셋톱 박스
    out += cyl(W - 4, 11, 1.6, 8.4, 13, "ceramic_g") + [Box((W - 5.4, 13, 9.6), (W - 2.6, 16, 12.4), "leaf_a")]
    return out
TV2, TV3 = tv_unit(2), tv_unit(3)
TV_WALL1 = ([Box((0.6, 6, 14.4), (15.4, 15.6, 15.2), hires("matte_black", screen_face, faces=("north",))),
             Box((0.4, 5.8, 15.2), (15.6, 15.8, 15.6), "matte_black"), Box((5, 8, 15.6), (11, 13, 16), "steel_dark" if "steel_dark" in MATS else "matte_black"),
             Box((1, 0, 10), (15, 3, 16), "ash_white"), Box((1.2, 0.4, 9.6), (14.8, 2.6, 10), "ash_white"),
             Box((7, 1.2, 9.3), (9, 1.6, 9.6), "brass_b"), Box((3, 3, 11), (7, 4, 14), "matte_black")])
def _bookcase():
    rnd = random.Random(61)
    out = [Box((0, 0, 3), (1.2, 48, 16), "walnut_d"), Box((14.8, 0, 3), (16, 48, 16), "walnut_d"), Box((0, 46.8, 3), (16, 48, 16), "walnut_d"),
           Box((1.2, 0, 3), (14.8, 2, 16), "walnut_d"), Box((1.2, 2, 15), (14.8, 46.8, 16), "oak_nat_d")]
    for y in (2, 11.2, 20.4, 29.6, 38.8):
        out.append(Box((1.2, y, 3.4), (14.8, y + 0.8, 15), "walnut_d"))
        if rnd.random() < 0.25 and y > 2:
            out += cyl(8, 9, 2.2, y + 0.8, y + 5.6, rnd.choice(["ceramic_w", "pot_terra", "ceramic_g"]))
        else:
            out += books(1.6, 14.4, y + 0.8, 5, 14.6, rnd, 5, 8)
    return out
BOOKCASE = _bookcase()
def _wardrobe():
    out = [Box((0.2, 0, 1.4), (15.8, 1.4, 16), "matte_black"), Box((0, 1.4, 1.6), (16, 47, 16), "lacquer_w"),
           Box((0.2, 1.6, 1.2), (7.9, 46.6, 1.6), "lacquer_w"), Box((8.1, 1.6, 1.2), (15.8, 46.6, 1.6), "lacquer_w"),
           Box((7.9, 1.6, 1.1), (8.1, 46.6, 1.6), "ceramic_g"), Box((0, 47, 1.2), (16, 48, 16), "ash_white"),
           Box((6.6, 18, 0.6), (7.2, 32, 1.2), "brass_b"), Box((8.8, 18, 0.6), (9.4, 32, 1.2), "brass_b")]
    return out
WARDROBE = _wardrobe()
def _tall_cab(col="ash_white"):
    return [Box((0.4, 0, 2), (15.6, 1.2, 16), "matte_black"), Box((0.2, 1.2, 1.8), (15.8, 47.6, 16), col),
            Box((0.4, 1.4, 1.4), (15.6, 23.4, 1.8), col), Box((0.4, 23.8, 1.4), (15.6, 47.2, 1.8), col),
            Box((0.4, 23.4, 1.3), (15.6, 23.8, 1.8), "ceramic_g"), Box((12.6, 18, 0.8), (13.2, 23, 1.4), "brass_b"), Box((12.6, 24.4, 0.8), (13.2, 29, 1.4), "brass_b")]
TALL_CAB = _tall_cab()
def _shoe():
    out = [Box((0.4, 0, 2), (15.6, 2, 16), "matte_black"), Box((0.2, 2, 2), (15.8, 31, 16), "ash_white")]
    for k in range(3):
        y0 = 2.4 + k * 9.6
        out += [Box((0.4, y0, 1.6), (15.6, y0 + 9, 2), "ash_white"), Box((1.4, y0 + 7.4, 1.1), (14.6, y0 + 7.8, 1.6), "matte_black")]   # 플랩 문 + 손잡이 홈
    out += [Box((0, 31, 1.2), (16, 32, 16), "oak_nat"), Box((3, 32, 6), (6, 33, 12), "ceramic_w"), Box((3.6, 33, 8), (5.4, 33.4, 10), "brass_b")]   # 열쇠 접시
    return out
SHOE_TALL = _shoe()
def _rack():
    rnd = random.Random(71)
    out = [Box((x, 0, z), (x + 1, 48, z + 1), "steel") for x in (0.4, 14.6) for z in (1, 14.6)]
    for y in (1, 12.5, 24, 35.5, 46.8):
        out.append(Box((0.4, y, 1), (15.6, y + 0.8, 15.6), "steel"))
        if y < 46:
            x = 1.2
            while x < 14:
                bw = rnd.choice((3, 4, 5)); bh = rnd.choice((4, 6, 8)); m = rnd.choice(["cardboard", "cardboard_dark", "plastic_white", "plastic_blue", "goods2", "goods6", "crate_olive"])
                out.append(Box((x, y + 0.8, 2.4), (min(x + bw, 14.8), y + 0.8 + bh, 14)  , m)); x += bw + 0.6
    return out
STORAGE_RACK = _rack()


# ================================================================== 주방
def k_base(top="marble_w", body="lacquer_sage"):
    return [Box((0.6, 0, 2.2), (15.4, 1.4, 15.6), "matte_black"), Box((0, 1.4, 1.2), (16, 14.6, 16), body),
            Box((0.3, 1.8, 0.8), (7.8, 14.2, 1.2), body), Box((8.2, 1.8, 0.8), (15.7, 14.2, 1.2), body),
            Box((6.4, 11.6, 0.3), (7.4, 12.2, 0.8), "brass_b"), Box((8.6, 11.6, 0.3), (9.6, 12.2, 0.8), "brass_b"),
            Box((0, 14.6, 0), (16, 16, 16), top)]
K_BASE = k_base()
K_SINK = ([b for b in k_base() if b.f[1] < 14.6]
          + [Box((0, 14.6, 0), (16, 16, 2.4), "marble_w"), Box((0, 14.6, 13), (16, 16, 16), "marble_w"), Box((0, 14.6, 2.4), (2.2, 16, 13), "marble_w"),
             Box((13.8, 14.6, 2.4), (16, 16, 13), "marble_w"), Box((2.2, 9, 2.4), (13.8, 10, 13), "inox"),               # 개수대 (안쪽 바닥)
             Box((2.2, 10, 2.4), (2.6, 15.8, 13), "inox"), Box((13.4, 10, 2.4), (13.8, 15.8, 13), "inox"), Box((2.6, 10, 2.4), (13.4, 15.8, 2.8), "inox"), Box((2.6, 10, 12.6), (13.4, 15.8, 13), "inox"),
             Box((7.4, 10, 7), (8.6, 10.1, 8.2), "matte_black")]
          + cyl(8, 14.4, 0.9, 16, 24, "inox") + [Box((7.4, 23, 7.4), (8.6, 24, 14.4), "inox"), Box((7.6, 21.4, 7.6), (8.4, 23, 8.4), "inox"),
             Box((10.4, 16, 13.6), (11.6, 19, 15), "inox")])
K_COOK = ([b for b in k_base() if b.f[1] < 14.6]
          + [Box((0, 14.6, 0), (16, 16, 16), "marble_w"), Box((1.4, 16, 1.6), (14.6, 16.4, 14), "glass_dark")]
          + [b for cx, cz in ((5, 5), (11, 5), (5, 10.6), (11, 10.6)) for b in octagon(cx, cz, 2.2, 16.4, 16.5, "matte_black") + octagon(cx, cz, 1.6, 16.45, 16.55, "red_lit" if (cx + cz) % 3 == 0 else "glass_dark")]
          + [Box((2, 16.4, 0.6), (14, 16.6, 1.4), "led_w")] + octagon(11, 5, 2, 16.5, 19, "inox") + [Box((13, 18, 4.6), (16, 18.6, 5.4), "matte_black")])   # 냄비
def _upper(hood=False):
    if hood:
        return ([Box((1, 6, 6), (15, 8, 16), "inox"), Box((4, 8, 9), (12, 32, 15), "inox"), Box((1.6, 6.4, 5.6), (14.4, 6.6, 6), "led_w"),
                 Box((2, 5.8, 7), (14, 6, 15), "matte_black")])
    return [Box((0, 2, 8), (16, 31.4, 16), "lacquer_w"), Box((0.2, 2.4, 7.6), (7.9, 31, 8), "lacquer_w"), Box((8.1, 2.4, 7.6), (15.8, 31, 8), "lacquer_w"),
            Box((7.9, 2.4, 7.5), (8.1, 31, 8), "ceramic_g"), Box((6.4, 3.6, 7.1), (7.4, 4.2, 7.6), "brass_b"), Box((8.6, 3.6, 7.1), (9.6, 4.2, 7.6), "brass_b"),
            Box((0, 1.4, 8.4), (16, 2, 15.6), "led_w", glow=True)]
K_UPPER, K_HOOD = _upper(), _upper(True)
def fridge(n):
    W = 16 * n
    out = [Box((0.4, 0, 2), (W - 0.4, 1.4, 16), "matte_black"), Box((0.2, 1.4, 1.6), (W - 0.2, 47.6, 16), "inox")]
    if n == 1:
        out += [Box((0.3, 18, 1.2), (15.7, 47.4, 1.6), "inox"), Box((0.3, 1.6, 1.2), (15.7, 17.6, 1.6), "inox"),
                Box((13.4, 20, 0.4), (14.2, 36, 1.2), "chrome"), Box((13.4, 6, 0.4), (14.2, 15, 1.2), "chrome"),
                Box((3, 38, 1.0), (9, 42, 1.2), "screen")]
    else:
        out += [Box((0.3, 1.6, 1.2), (W / 2 - 0.2, 47.4, 1.6), "inox"), Box((W / 2 + 0.2, 1.6, 1.2), (W - 0.3, 47.4, 1.6), "inox"),
                Box((W / 2 - 1.8, 14, 0.4), (W / 2 - 1, 36, 1.2), "chrome"), Box((W / 2 + 1, 14, 0.4), (W / 2 + 1.8, 36, 1.2), "chrome"),
                Box((4, 26, 0.9), (11, 36, 1.2), "screen"), Box((5, 22, 0.7), (10, 25, 1.2), "matte_black")]           # 정수 · 얼음 칸
    return out
FRIDGE1, FRIDGE2 = fridge(1), fridge(2)


# ================================================================== 침실
def bed(w, d, duvet, head="walnut_d", frame="walnut_d", pillows=2):
    W, D = 16 * w, 16 * d
    out = [Box((0.4, 1.6, 0.6), (W - 0.4, 4.6, D - 1.6), frame), Box((1, 0, 1.2), (W - 1, 1.6, D - 2.2), "matte_black"),
           Box((0.4, 1.6, D - 1.6), (W - 0.4, 18, D), head), Box((1.4, 5.6, D - 2.4), (W - 1.4, 16, D - 1.6), "fab_cream" if head != "fab_gray" else "fab_gray_d"),   # 패브릭 헤드보드 판
           Box((1, 4.6, 1), (W - 1, 8.6, D - 1.8), "mattress")]
    out += [Box((0.8, 8.6, 0.8), (W - 0.8, 10, D * 0.68), duvet), Box((0.6, 4.6, 0.6), (W - 0.6, 10, 1.6), duvet),      # 이불 (앞으로 흘러내림)
            Box((0.6, 4.6, 1.6), (1, 9.6, D * 0.68), duvet), Box((W - 1, 4.6, 1.6), (W - 0.6, 9.6, D * 0.68), duvet),
            Box((0.8, 9.6, D * 0.55), (W - 0.8, 10.6, D * 0.68), "sheet_w")]                                       # 접은 끝
    pw = (W - 4) / pillows
    for k in range(pillows):
        x0 = 2 + k * pw
        out += [Box((x0 + 0.3, 8.6, D - 7), (x0 + pw - 0.3, 11.6, D - 2.4), "sheet_w"), Box((x0 + 1, 11.6, D - 6.4), (x0 + pw - 1, 12, D - 3), "sheet_w")]
    out += [Box((2, 10, 4), (W - 2, 11, 8), "throw_mustard" if duvet != "duvet_beige" else "fab_cream")]
    return out
BED_DOUBLE = bed(2, 2, "duvet_beige")
BED_QUEEN = bed(2, 2, "duvet_gray", head="fab_gray", frame="ash_white")
BED_KING = bed(2, 3, "duvet_sage", head="walnut_d", frame="walnut_d")
BED_LONG = bed(2, 3, "duvet_blue", head="ash_white", frame="ash_white")
BED_SINGLE = bed(1, 2, "duvet_blue", head="oak_nat", frame="oak_nat", pillows=1)
NIGHTSTAND = ([Box((1.5, 1.2, 2), (14.5, 10, 15.5), "walnut_d"), Box((1.8, 5.8, 1.6), (14.2, 9.6, 2), "walnut_d"), Box((1.8, 1.6, 1.6), (14.2, 5.4, 2), "walnut_d"),
               Box((6.8, 7.4, 1.0), (9.2, 8, 1.6), "brass_b"), Box((6.8, 3.2, 1.0), (9.2, 3.8, 1.6), "brass_b"), Box((1, 10, 1.6), (15, 11, 16), "oak_nat")]
              + legs(2.4, 3, 13.6, 14.6, 0, 1.2, "brass_b", 1)
              + cyl(10, 10, 1.8, 11, 12, "brass_b") + cyl(10, 10, 0.5, 12, 17, "brass_b") + octagon(10, 10, 3.2, 17, 21, "fab_cream") + [Box((8.8, 16.6, 8.8), (11.2, 17.6, 11.2), "bulb", glow=True),
               Box((3, 11, 4), (7, 12, 9), "book_b"), Box((3.4, 12, 4.4), (6.6, 12.6, 8.6), "book_r")])
VANITY = ([Box((1, 10, 3), (15, 11.2, 15.5), "ash_white"), Box((1.6, 7, 3.4), (14.4, 10, 15), "ash_white"), Box((1.8, 7.2, 3), (14.2, 9.8, 3.4), "ash_white"),
           Box((7, 8.2, 2.6), (9, 8.8, 3), "brass_b")] + legs(2.2, 4, 13.8, 14.5, 0, 7, "brass_b", 1)
          + [Box((4, 11.2, 13), (12, 12, 15), "brass_b"), Box((4.4, 12, 13.8), (11.6, 22, 14.6), "mirror"), Box((4, 12, 13.6), (4.4, 22.4, 14.8), "brass_b"),
             Box((11.6, 12, 13.6), (12, 22.4, 14.8), "brass_b"), Box((4, 22, 13.6), (12, 22.4, 14.8), "brass_b"),
             Box((2.4, 11.2, 5), (4, 14, 6.6), "promo_pink"), Box((12.4, 11.2, 5), (13.6, 13, 6.2), "bottle3"), Box((9, 11.2, 5), (11, 11.8, 8), "ceramic_w")])
def _desk(n):
    W = 16 * n
    out = [Box((0.4, 12, 0.8), (W - 0.4, 13.2, 15.6), "oak_nat"), Box((0.8, 0, 1.4), (2.4, 12, 15), "matte_black", faces=("north", "south", "east", "west")),
           Box((W - 2.4, 0, 1.4), (W - 0.8, 12, 15), "matte_black", faces=("north", "south", "east", "west")),
           Box((2.4, 9, 13.8), (W - 2.4, 11.6, 14.4), "matte_black"), Box((W - 12, 7.6, 2), (W - 2.6, 12, 15), "oak_nat_d"),     # 서랍 박스
           Box((W - 11.6, 8, 1.6), (W - 3, 11.6, 2), "oak_nat_d"), Box((W - 8.2, 9.6, 1.2), (W - 6.4, 10.2, 1.6), "brass_b")]
    out += [Box((4, 13.2, 9), (14, 13.8, 13), "matte_black"), Box((8, 13.8, 11.6), (10, 17, 12.6), "matte_black"),               # 모니터
            Box((3, 16, 12.2), (15, 23, 13), hires("matte_black", screen_face, faces=("north",))),
            Box((4, 13.2, 4), (12, 13.6, 7.6), "matte_black"), Box((13, 13.2, 5), (15, 13.6, 7.4), "plastic_white")]               # 키보드 · 마우스
    out += cyl(W - 6, 10, 1.4, 13.2, 15.6, "ceramic_w") + books(W - 14, W - 8, 13.2, 10, 15, random.Random(n), 3, 6)
    return out
DESK2, DESK3 = _desk(2), _desk(3)
YO2 = ([Box((1, 0, 1), (31, 2.2, 31), "sheet_w"), Box((1.2, 2.2, 1.2), (30.8, 3.4, 22), "quilt_blue"), Box((1.2, 2.2, 22), (30.8, 3.2, 24), "sheet_w")]
       + [Box((4 + k * 13, 2.2, 25), (15 + k * 13, 5, 30), "hanji") for k in range(2)] + [Box((1.4, 3.4, 4), (30.6, 3.6, 5), "cushion_navy")])
BANDAJI_T = ([Box((1, 0, 2), (15, 30, 15.5), "soban_wood"), Box((0.6, 30, 1.6), (15.4, 31.4, 15.9), "soban_dark"),
              Box((1.4, 15, 1.6), (14.6, 29, 2), "soban_wood"), Box((1.4, 1, 1.6), (14.6, 14, 2), "soban_wood")]
             + [Box((x, y, 1.1), (x + 2.4, y + 2.4, 1.6), "brass") for x in (1.6, 12) for y in (1.6, 11, 16, 26.4)]                  # 놋쇠 모서리 장식
             + [Box((6.4, 20, 1), (9.6, 24.4, 1.6), "brass"), Box((7.4, 21, 0.6), (8.6, 23.4, 1), "soban_dark"),
                Box((6.4, 6, 1), (9.6, 10.4, 1.6), "brass"), Box((7.4, 7, 0.6), (8.6, 9.4, 1), "soban_dark"),
                Box((1, 14, 1.4), (15, 15, 2), "soban_dark")])


# ================================================================== 욕실 · 다용도
TOILET = ([Box((4, 0, 4), (12, 6, 11), "ceramic_w"), Box((3.4, 6, 1.8), (12.6, 8, 11.6), "ceramic_w"), Box((4.4, 7.4, 3), (11.6, 8.1, 10), "glass_dark"),
           Box((3.2, 8, 1.6), (12.8, 8.8, 11.6), "ceramic_w"), Box((3.4, 8.8, 10.6), (12.6, 10, 11.8), "ceramic_w"),
           Box((3, 6, 11.6), (13, 17, 15.6), "ceramic_w"), Box((2.8, 17, 11.4), (13.2, 17.8, 15.8), "ceramic_w"),
           Box((7, 17.8, 13), (9, 18.2, 14.4), "chrome")] + octagon(8, 6, 4.6, 0, 1, "ceramic_w"))
def _basin():
    return ([Box((1, 2, 6), (15, 10, 15.8), "walnut_d"), Box((1.2, 2.4, 5.6), (14.8, 9.6, 6), "walnut_d"), Box((5, 7.6, 5.2), (11, 8.2, 5.6), "brass_b"),
             Box((0.6, 10, 2.4), (15.4, 11, 16), "marble_w")]
            + octagon(8, 8.4, 4.4, 11, 13.4, "ceramic_w") + octagon(8, 8.4, 3.4, 13.2, 13.5, "ceramic_g")
            + [Box((7.4, 11, 13.6), (8.6, 16, 14.8), "brass_b"), Box((7.4, 15, 9.6), (8.6, 16, 14.8), "brass_b"),
               Box((11.6, 11, 12), (13.6, 15, 14), "plastic_white"), Box((2.4, 11, 12), (4.6, 13.6, 14.4), "towel_g")])
BASIN = _basin()
BATH_MIRROR = ([Box((1.6, 1, 15.2), (14.4, 15, 15.6), "mirror"), Box((1.2, 0.6, 15.6), (14.8, 15.4, 16), "led_w", glow=True)]
               + [Box((1.2, 0.6, 15), (14.8, 1, 15.6), "chrome"), Box((1.2, 15, 15), (14.8, 15.4, 15.6), "chrome"),
                  Box((1.2, 1, 15), (1.6, 15, 15.6), "chrome"), Box((14.4, 1, 15), (14.8, 15, 15.6), "chrome")])
def _shower():
    out = [Box((0.2, 0, 0.2), (15.8, 1, 15.8), "shower_tile"), Box((15, 1, 0.2), (15.8, 46, 15.8), "shower_tile", faces=("west",)),
           Box((0.4, 1, 0.4), (15, 44, 0.9), G, order=9), Box((0.4, 1, 0.9), (0.9, 44, 15.8), G, order=9),
           Box((0.2, 1, 0.2), (1, 44.6, 1), "chrome"), Box((0.2, 44, 0.2), (15.8, 44.6, 1), "chrome"), Box((0.2, 44, 1), (1, 44.6, 15.8), "chrome"),
           Box((13.6, 1, 7.4), (14.4, 34, 8.2), "chrome"), Box((9, 34, 4), (14.4, 34.8, 12), "chrome"), Box((9.6, 33.6, 4.6), (13.8, 34, 11.4), "inox"),
           Box((14, 16, 6.6), (15, 18, 9), "chrome"), Box((14, 20, 3), (15, 22, 6), "inox"),
           Box((12, 20.6, 3.2), (14, 23.6, 4.6), "plastic_white"), Box((12, 20.6, 5), (14, 22.8, 6), "bottle1"),
           Box((6.8, 1, 6.8), (9.2, 1.1, 9.2), "chrome")]
    return out
SHOWER = _shower()
def _tub(w, d):
    W, D = 16 * w, 16 * d
    out = [Box((0.4, 0, 0.4), (W - 0.4, 3, D - 0.4), "ceramic_w"), Box((2, 3, 2), (W - 2, 7.6, D - 2), "water", order=8),
           Box((0.4, 3, 0.4), (W - 0.4, 9, 2), "ceramic_w"), Box((0.4, 3, D - 2), (W - 0.4, 9, D - 0.4), "ceramic_w"),
           Box((0.4, 3, 2), (2, 9, D - 2), "ceramic_w"), Box((W - 2, 3, 2), (W - 0.4, 9, D - 2), "ceramic_w"),
           Box((0.4, 9, 0.4), (W - 0.4, 10, 2), "ceramic_w"), Box((0.4, 9, D - 2), (W - 0.4, 10, D - 0.4), "ceramic_w"),
           Box((0.4, 9, 2), (2, 10, D - 2), "ceramic_w"), Box((W - 2, 9, 2), (W - 0.4, 10, D - 2), "ceramic_w")]
    out += [Box((W - 1.6, 10, D / 2 - 1), (W + 0, 13, D / 2 + 1), "chrome"), Box((W - 4, 12.4, D / 2 - 0.6), (W - 1.6, 13, D / 2 + 0.6), "chrome"),
            Box((W * 0.15, 10, 0.6), (W * 0.15 + 5, 10.8, 2), "towel_w")]
    return out
TUB_LARGE, TUB = _tub(3, 2), _tub(2, 1)
def washer_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(236, 238, 240, 255))
    d.rectangle((w * 0.08, h * 0.04, w * 0.92, h * 0.16), fill=(60, 64, 70, 255))
    d.ellipse((w * 0.72, h * 0.06, w * 0.86, h * 0.14), fill=(200, 200, 200, 255)); d.rectangle((w * 0.14, h * 0.08, w * 0.5, h * 0.12), fill=(90, 200, 230, 255))
    d.ellipse((w * 0.14, h * 0.26, w * 0.86, h * 0.9), fill=(180, 184, 188, 255)); d.ellipse((w * 0.22, h * 0.34, w * 0.78, h * 0.82), fill=(40, 48, 56, 255))
    d.ellipse((w * 0.3, h * 0.42, w * 0.7, h * 0.74), fill=(80, 96, 110, 255))
def washer(stack):
    out = [Box((0.6, 0, 1.6), (15.4, 15.6, 16), "machine_white"), Box((0.8, 0.4, 1.2), (15.2, 15.2, 1.6), hires("machine_white", washer_face))]
    if stack:
        out += [Box((0.6, 15.6, 1.6), (15.4, 16.4, 16), "matte_black"), Box((0.6, 16.4, 1.6), (15.4, 31.6, 16), "machine_white"),
                Box((0.8, 16.8, 1.2), (15.2, 31.2, 1.6), hires("machine_white", washer_face))]
    else:
        out += [Box((3, 15.6, 5), (9, 17, 11), "towel_w"), Box((10, 15.6, 6), (13, 19, 9), "bottle0")]
    return out
WASHER_DRYER, WASHER = washer(True), washer(False)
def boiler_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(242, 242, 240, 255))
    d.rectangle((w * 0.3, h * 0.32, w * 0.7, h * 0.44), fill=(30, 40, 50, 255)); txt(img, "45°", w * 0.5, h * 0.38, h * 0.06, (120, 220, 140, 255))
    for k in range(3): d.ellipse((w * (0.32 + 0.13 * k), h * 0.5, w * (0.4 + 0.13 * k), h * 0.54), fill=(160, 160, 160, 255))
BOILER = ([Box((2, 14, 8), (14, 30, 16), hires("machine_white", boiler_face)), Box((2, 13, 9), (14, 14, 15), "plastic_gray")]
          + [Box((x, 3, 11), (x + 1.2, 13, 12.2), "copper") for x in (4, 6.5, 9, 11.5)]
          + [Box((3.4, 3, 11), (13, 4.2, 12.2), "copper"), Box((7.2, 30, 11), (8.8, 32, 12.6), "steel")])


# ================================================================== 바깥 · 기타
SUNBED = ([Box((1.5, 4, 1.5), (14.5, 5.4, 30.5), "teak")] + [Box((2, 5.4, 2 + k * 2.4), (14, 5.8, 3.6 + k * 2.4), "teak") for k in range(8)]
          + [Box((x, 0, z), (x + 1.6, 4, z + 1.6), "teak") for x in (2, 12.4) for z in (2, 28)]
          + piped(2.2, 5.8, 2.2, 13.8, 7.4, 20, "canvas_cream", "fab_beige_d")
          + [Box((2.2, 6.4 + k * 2.4, 20 + k * 2.8), (13.8, 9.2 + k * 2.4, 23 + k * 2.8), "canvas_cream") for k in range(3)]
          + [Box((3.2, 13, 27.6), (12.8, 16, 30), "canvas_cream"), Box((5, 1, 30.5), (11, 3, 31.5), "rubber_k")])
SUNBED_DOUBLE = ([b for k in range(2) for b in [Box((1.5 + k * 16, 4, 1.5), (14.5 + k * 16, 5.4, 30.5), "teak")]
                  + piped(2.2 + k * 16, 5.4, 2.2, 13.8 + k * 16, 7.2, 20, "canvas_cream", "fab_beige_d")
                  + [Box((2.2 + k * 16, 6.2 + j * 2.4, 20 + j * 2.8), (13.8 + k * 16, 9 + j * 2.4, 23 + j * 2.8), "canvas_cream") for j in range(3)]
                  + [Box((x + k * 16, 0, z), (x + 1.6 + k * 16, 4, z + 1.6), "teak") for x in (2, 12.4) for z in (2, 28)]]
                 + [Box((14.5, 4, 8), (17.5, 9, 14), "teak"), Box((14.2, 9, 7.6), (17.8, 9.6, 14.4), "teak")] + cyl(16, 11, 1, 9.6, 12, G))
def _plant():
    out = octagon(8, 8, 4.6, 0, 11, "pot_conc") + octagon(8, 8, 4.2, 10.6, 11.2, "soil")
    out += [Box((7.4, 11, 7.4), (8.6, 18, 8.6), "wood_pole" if "wood_pole" in MATS else "walnut_d")]
    rnd = random.Random(91)
    for k in range(10):
        a = k * 0.63; r = rnd.uniform(2, 5); y = rnd.uniform(16, 28)
        cx, cz = 8 + r * math.cos(a), 8 + r * math.sin(a)
        out.append(Box((cx - 2.2, y, cz - 2.2), (cx + 2.2, y + rnd.uniform(2, 3.6), cz + 2.2), rnd.choice(["leaf_a", "leaf_b", "leaf_c"])))
    out += [Box((5, 28, 5), (11, 31, 11), "leaf_b")]
    return out
PLANT_TALL = _plant()
PENDANT_GLOBE = (cyl(8, 8, 0.25, 6, 16, "matte_black") + octagon(8, 8, 1.4, 15, 16, "brass_b") + octagon(8, 8, 1, 5, 6.4, "brass_b")
                 + octagon(8, 8, 4.4, 1.2, 5.4, "glass") + octagon(8, 8, 3.4, 0.4, 6, "glass") + [Box((6.6, 2, 6.6), (9.4, 4.8, 9.4), "bulb", glow=True)])
CHANDELIER = (cyl(8, 8, 0.4, 8, 16, "brass_b") + octagon(8, 8, 1.6, 15, 16, "brass_b")
              + [b for k in range(8) for a in [k * math.pi / 4] for b in
                 [Box((8 + 6 * math.cos(a) - 0.6, 4, 8 + 6 * math.sin(a) - 0.6), (8 + 6 * math.cos(a) + 0.6, 7, 8 + 6 * math.sin(a) + 0.6), "bulb", glow=True),
                  Box((8 + 6 * math.cos(a) - 0.8, 3.4, 8 + 6 * math.sin(a) - 0.8), (8 + 6 * math.cos(a) + 0.8, 4, 8 + 6 * math.sin(a) + 0.8), "brass_b")]]
              + [Box((1.4, 3, 7.6), (14.6, 3.6, 8.4), "brass_b"), Box((7.6, 3, 1.4), (8.4, 3.6, 14.6), "brass_b")] + octagon(8, 8, 2, 2.4, 8, "brass_b"))
CEIL_PANEL = ([Box((2, 15, 2), (14, 16, 14), "machine_white"), Box((2.6, 14.6, 2.6), (13.4, 15, 13.4), "led_w", glow=True)])
def _sedan():
    """승용차 (2×2×4, 정면 북쪽 = 차 앞): 흰 차체 · 짙은 유리 · 바퀴 4 · 전조등 · 후미등 · 번호판 · 사이드미러"""
    W, D = 32, 64
    out = [Box((2, 3, 2), (30, 11, 62), "car_white"), Box((2.4, 1.6, 4), (29.6, 3, 60), "matte_black"),
           Box((4, 11, 18), (28, 18.4, 46), G, order=9), Box((4.2, 18.4, 20), (27.8, 19.4, 44), "car_white"),
           Box((3.6, 11, 17.6), (4.2, 18.6, 46.4), "car_white"), Box((27.8, 11, 17.6), (28.4, 18.6, 46.4), "car_white"),
           Box((4, 11, 32), (28, 18.4, 32.8), "car_white"),                                                            # 가운데 기둥
           Box((5, 11, 21), (27, 15, 30), "leather_black"), Box((5, 11, 35), (27, 15, 44), "leather_black"),          # 좌석 (유리 너머)
           Box((3, 3, 1.4), (29, 9, 2), "matte_black"), Box((4, 8, 1.2), (10, 10, 2), "led_w", glow=True), Box((22, 8, 1.2), (28, 10, 2), "led_w", glow=True),
           Box((12, 4, 1.2), (20, 6.4, 1.6), "plaque_white"), Box((4, 8, 62), (10, 10, 62.8), "lamp_red", glow=True), Box((22, 8, 62), (28, 10, 62.8), "lamp_red", glow=True),
           Box((12, 4, 62.4), (20, 6.4, 62.8), "plaque_white"),
           Box((0.6, 12, 18), (2, 14, 21), "car_white"), Box((30, 12, 18), (31.4, 14, 21), "car_white")]
    for x in (1, 25.4):
        for z in (10, 47):
            out += [Box((x, 0, z), (x + 5.6, 7, z + 7), "car_tire"), Box((x + (-0.2 if x < 5 else 5.4), 1.4, z + 1.4), (x + (0.2 if x < 5 else 5.8), 5.6, z + 5.6), "car_rim")]
    return out
SEDAN = _sedan()


ALL22 = [
    # 약국
    ("pharm_water_purifier", PURIFIER, (1, 2, 1), "minecraft:translucent", "정수기 (약국)", "Water Purifier", "facility"),
    ("pharm_brochure_rack", BROCHURE_RACK, (1, 2, 1), "minecraft:translucent", "브로셔 · 영양제 랙", "Brochure & Supplement Rack", "facility"),
    ("pharm_wait_chair", WAIT_CHAIR, (1, 1, 1), "", "대기 의자 (민트)", "Pharmacy Waiting Chair", "facility"),
    ("pharm_counter", PH_COUNTER, (1, 1, 1), "", "약국 상담 카운터", "Pharmacy Counter", "facility"),
    ("pharm_counter_pos", PH_COUNTER_POS, (1, 1, 1), "", "약국 계산 카운터 (POS)", "Pharmacy POS Counter", "facility"),
    ("pharm_poster_stand", POSTER_STAND, (2, 2, 1), "", "건강 포스터대", "Health Poster Stand", "facility"),
    ("pharm_gondola_low", GONDOLA_LOW, (1, 1, 1), "", "낮은 곤돌라 진열대", "Low Gondola Shelf", "facility"),
    ("pharm_dispensing_table", DISP_TABLE, (2, 1, 1), "", "조제대", "Dispensing Table", "facility"),
    ("pharm_drawer_cabinet", DRAWER_CAB, (1, 3, 1), "minecraft:translucent", "약사용 서랍장 (유리 상부장)", "Pharmacist Drawer Cabinet", "facility"),
    ("pharm_recycle_bins", RECYCLE3, (3, 1, 1), "", "분리수거함 (3구)", "Recycling Bins", "facility"),
    # 거실
    ("sofa_gray_2", SOFA_G2, (2, 1, 1), "", "2인 소파 (회색)", "Gray Loveseat", "facility"),
    ("sofa_gray_3", SOFA_G3, (3, 1, 1), "", "3인 소파 (회색)", "Gray Three-Seat Sofa", "facility"),
    ("sofa_gray_4", SOFA_G4, (4, 1, 1), "", "4인 소파 (회색)", "Gray Four-Seat Sofa", "facility"),
    ("sofa_corner_gray", SOFA_CORNER, (1, 1, 1), "", "소파 모서리 (회색)", "Gray Sofa Corner", "facility"),
    ("sofa_beige_3", SOFA_B3, (3, 1, 1), "", "3인 소파 (베이지)", "Beige Three-Seat Sofa", "facility"),
    ("sofa_navy_2", SOFA_N2, (2, 1, 1), "", "2인 소파 (남색)", "Navy Loveseat", "facility"),
    ("armchair_lounge", ARMCHAIR, (1, 1, 1), "", "가죽 1인 라운지 체어", "Leather Lounge Chair", "facility"),
    ("coffee_table_2", COFFEE2, (2, 1, 1), "", "거실 테이블 (2칸)", "Coffee Table", "facility"),
    ("coffee_table_3", COFFEE3, (3, 1, 1), "", "대리석 거실 테이블 (3칸)", "Marble Coffee Table", "facility"),
    ("sofa_table_2", SOFA_TABLE2, (2, 1, 1), "", "소파 테이블", "Sofa Table", "facility"),
    ("low_table_square", LOW_SQUARE, (2, 1, 2), "", "좌식 테이블 (정사각)", "Square Floor Table", "facility"),
    ("low_table_small", LOW_SMALL, (1, 1, 1), "", "좌식 테이블 (작은)", "Small Floor Table", "facility"),
    ("side_table_round", SIDE_ROUND, (1, 1, 1), "", "원형 사이드 테이블", "Round Side Table", "facility"),
    ("console_slim", CONSOLE_SLIM, (1, 1, 1), "", "현관 콘솔", "Slim Console", "facility"),
    ("tv_unit_2", TV2, (2, 2, 1), "", "TV장 + TV (2칸)", "TV Unit (2)", "facility"),
    ("tv_unit_3", TV3, (3, 2, 1), "", "TV장 + TV (3칸)", "TV Unit (3)", "facility"),
    ("tv_wall_1", TV_WALL1, (1, 2, 1), "", "벽걸이 TV + 낮은 장", "Wall TV", "facility"),
    ("bookcase_tall", BOOKCASE, (1, 3, 1), "", "원목 책장", "Tall Bookcase", "facility"),
    ("plant_tall", PLANT_TALL, (1, 2, 1), "", "큰 화분 (실내)", "Tall Potted Plant", "facility"),
    ("pendant_globe", PENDANT_GLOBE, (1, 1, 1), "minecraft:translucent", "유리 구 펜던트 조명", "Glass Globe Pendant", "facility"),
    ("chandelier_ring", CHANDELIER, (1, 1, 1), "", "링 샹들리에", "Ring Chandelier", "facility"),
    ("ceiling_panel", CEIL_PANEL, (1, 1, 1), "", "천장 판 조명", "Ceiling Panel Light", "facility"),
    # 주방
    ("kitchen_base", K_BASE, (1, 1, 1), "", "주방 하부장", "Kitchen Base Cabinet", "facility"),
    ("kitchen_sink_unit", K_SINK, (1, 1, 1), "", "주방 싱크", "Kitchen Sink", "facility"),
    ("kitchen_cooktop", K_COOK, (1, 1, 1), "", "주방 쿡탑", "Kitchen Cooktop", "facility"),
    ("kitchen_upper", K_UPPER, (1, 2, 1), "", "주방 상부장", "Kitchen Wall Cabinet", "facility"),
    ("kitchen_hood", K_HOOD, (1, 2, 1), "", "주방 후드", "Kitchen Hood", "facility"),
    ("fridge_single", FRIDGE1, (1, 3, 1), "", "냉장고 (한 문)", "Refrigerator", "facility"),
    ("fridge_double", FRIDGE2, (2, 3, 1), "", "양문 냉장고", "Double-Door Refrigerator", "facility"),
    ("tall_pantry", TALL_CAB, (1, 3, 1), "", "키큰장", "Tall Pantry", "facility"),
    ("storage_cabinet_tall", _tall_cab("lacquer_sage"), (1, 3, 1), "", "수납장 (키큰)", "Tall Storage Cabinet", "facility"),
    ("island_marble_4", ISLAND4, (4, 1, 1), "", "대리석 아일랜드", "Marble Kitchen Island", "facility"),
    ("bar_stool_wood", STOOL_WOOD, (1, 1, 1), "", "아일랜드 스툴", "Wooden Bar Stool", "facility"),
    ("home_bar", HOME_BAR, (1, 1, 1), "minecraft:translucent", "홈바 (와인 셀러)", "Home Bar", "facility"),
    ("dining_table_6", DINING6, (3, 1, 2), "", "6인 식탁", "Six-Seat Dining Table", "facility"),
    ("dining_table_long3", DINING_LONG3, (3, 1, 1), "", "긴 식탁 (3칸)", "Long Dining Table", "facility"),
    ("dining_table_2", DINING2, (2, 1, 1), "", "4인 식탁", "Four-Seat Dining Table", "facility"),
    ("dining_table_small", DINING_SMALL, (1, 1, 1), "", "2인 원형 식탁", "Small Round Dining Table", "facility"),
    ("dining_chair_wood", CHAIR_WOOD, (1, 1, 1), "", "원목 식탁 의자", "Wooden Dining Chair", "facility"),
    ("dining_chair_fabric", CHAIR_FABRIC, (1, 1, 1), "", "패브릭 식탁 의자", "Fabric Dining Chair", "facility"),
    # 침실
    ("bed_double", BED_DOUBLE, (2, 1, 2), "", "더블 침대", "Double Bed", "facility"),
    ("bed_queen", BED_QUEEN, (2, 1, 2), "", "퀸 침대", "Queen Bed", "facility"),
    ("bed_king", BED_KING, (2, 1, 3), "", "킹 침대", "King Bed", "facility"),
    ("bed_long_double", BED_LONG, (2, 1, 3), "", "더블 침대 (긴)", "Long Double Bed", "facility"),
    ("bed_single", BED_SINGLE, (1, 1, 2), "", "싱글 침대", "Single Bed", "facility"),
    ("nightstand_lamp", NIGHTSTAND, (1, 1, 1), "", "협탁 (스탠드)", "Nightstand", "facility"),
    ("wardrobe_tall", WARDROBE, (1, 3, 1), "", "붙박이 옷장", "Wardrobe", "facility"),
    ("vanity_table", VANITY, (1, 1, 1), "", "화장대", "Vanity Table", "facility"),
    ("desk_2", DESK2, (2, 1, 1), "", "책상 (2칸)", "Desk (2)", "facility"),
    ("desk_3", DESK3, (3, 1, 1), "", "책상 (3칸)", "Desk (3)", "facility"),
    ("desk_chair", DESK_CHAIR, (1, 1, 1), "", "책상 의자", "Desk Chair", "facility"),
    ("yo_bedding_2", YO2, (2, 1, 2), "", "요 (2인 바닥 침구)", "Floor Bedding (2)", "facility"),
    ("bandaji_tall", BANDAJI_T, (1, 2, 1), "", "반닫이 (2단)", "Tall Bandaji Chest", "facility"),
    # 욕실 · 다용도
    ("toilet_modern", TOILET, (1, 1, 1), "", "양변기", "Toilet", "facility"),
    ("washbasin_vanity", BASIN, (1, 1, 1), "", "세면대 (하부장)", "Vanity Washbasin", "facility"),
    ("bath_mirror", BATH_MIRROR, (1, 1, 1), "", "욕실 거울 (조명)", "Bathroom Mirror", "facility"),
    ("shower_glass", SHOWER, (1, 3, 1), "minecraft:translucent", "유리 샤워부스", "Glass Shower", "facility"),
    ("bathtub_large", TUB_LARGE, (3, 1, 2), "minecraft:translucent", "큰 욕조", "Large Bathtub", "facility"),
    ("bathtub_compact", TUB, (2, 1, 1), "minecraft:translucent", "욕조", "Bathtub", "facility"),
    ("washer_dryer", WASHER_DRYER, (1, 2, 1), "", "세탁기 · 건조기", "Washer & Dryer Stack", "facility"),
    ("washer", WASHER, (1, 1, 1), "", "세탁기", "Washing Machine", "facility"),
    ("boiler", BOILER, (1, 2, 1), "", "보일러", "Wall Boiler", "facility"),
    ("shoe_cabinet_tall", SHOE_TALL, (1, 2, 1), "", "신발장 (2단)", "Tall Shoe Cabinet", "facility"),
    ("storage_rack", STORAGE_RACK, (1, 3, 1), "", "창고 선반", "Storage Rack", "facility"),
    # 바깥
    ("outdoor_chair", OUT_CHAIR, (1, 1, 1), "", "야외 라탄 의자", "Outdoor Rattan Chair", "facility"),
    ("outdoor_table_2", OUT_TABLE2, (2, 1, 1), "", "야외 티크 테이블", "Outdoor Teak Table", "facility"),
    ("outdoor_table_square", OUT_TABLE_SQ, (2, 1, 2), "", "야외 테이블 (파라솔)", "Outdoor Table with Parasol", "facility"),
    ("sunbed", SUNBED, (1, 1, 2), "", "선베드", "Sun Bed", "facility"),
    ("sunbed_double", SUNBED_DOUBLE, (2, 1, 2), "minecraft:translucent", "선베드 2개 + 협탁", "Double Sun Bed", "facility"),
    ("cafe_chair", CAFE_CHAIR, (1, 1, 1), "", "카페 의자", "Cafe Chair", "facility"),
    ("cafe_table_round", CAFE_TABLE, (1, 1, 1), "", "카페 원형 테이블", "Cafe Table", "facility"),
    ("bench_wood", BENCH_WOOD, (1, 1, 1), "", "원목 벤치", "Wooden Bench", "facility"),
    ("parked_sedan", SEDAN, (2, 2, 4), "minecraft:translucent", "승용차 (흰색)", "White Sedan", "facility"),
]

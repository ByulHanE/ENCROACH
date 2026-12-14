"""8차 오브젝트 (v3): 주유소(주유기 개조·섬·부대시설) / 가게 앞(자동문·차양·파라솔 테이블·얼음 냉장고)
/ 쇼핑몰(난간·입구 캐노피·매장 간판 10종·매장별 집기). 전부 오리지날 — 실제 상표·로고 없음.
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 벽에 붙는 물건은 뒤가 z = 16·d."""
import random, math
from PIL import ImageDraw
from core import Box, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot
from specs2 import text
from specs7 import products, label, PACK, drawers

MATS.update({
    "pump_body": solid((226, 228, 226), 3, 0.86, 0.04),
    "pump_trim": solid((60, 64, 70), 3, 0.84, 0.03, brushed=True),
    "safety_yellow": solid((228, 186, 36), 5, 0.82, 0.06),
    "curb": solid((176, 174, 168), 6, 0.84, 0.06),
    "alu": solid((176, 182, 188), 4, 0.8, 0.02, brushed=True),
    "canvas_green": solid((46, 120, 88), 5, 0.88, 0.04),
    "canvas_cream": solid((236, 226, 200), 5, 0.88, 0.04),
    "plastic_white": solid((232, 232, 226), 3, 0.9, 0.05),
    "plastic_green": solid((60, 140, 80), 3, 0.9, 0.04),
    "plastic_blue": solid((40, 96, 170), 3, 0.9, 0.04),
    "plastic_gray": solid((110, 114, 118), 3, 0.9, 0.04),
    "walnut": solid((92, 62, 40), 5, 0.86, 0.02),
    "oak_light": solid((196, 160, 112), 5, 0.86, 0.02),
    "terrazzo": solid((206, 202, 194), 7, 0.86, 0.03),
    "cushion": solid((70, 76, 92), 6, 0.86, 0.02),
    "leaf": solid((58, 108, 50), 14, 0.9, 0.0),
    "soil": solid((70, 52, 36), 10, 0.9, 0.0),
    "lightbox": solid((240, 240, 236), 1, 0.95, 0.0),
    "screen": solid((16, 18, 22), 1, 0.95, 0.0),
    "cage": solid((120, 126, 130), 4, 0.8, 0.04, brushed=True),
    "propane": solid((220, 220, 214), 4, 0.84, 0.05),
    "fabric_red": solid((150, 40, 40), 6, 0.85, 0.02),
    "fabric_tan": solid((170, 140, 100), 6, 0.85, 0.02),
    "fabric_blue": solid((60, 80, 130), 6, 0.85, 0.02),
    "fabric_black": solid((40, 40, 44), 5, 0.85, 0.02),
})
MATS["door_glass"] = glass_fn((200, 226, 232), 50)
MATS["case_glass"] = glass_fn((214, 232, 236), 40)

# ------------------------------------------------------------------ 작은 글꼴 (3×5): 좁은 화면용 — 칸 밖으로 안 나가게
TINY = {
    "0": ["111", "101", "101", "101", "111"], "1": ["010", "110", "010", "010", "111"], "2": ["111", "001", "111", "100", "111"],
    "3": ["111", "001", "111", "001", "111"], "4": ["101", "101", "111", "001", "001"], "5": ["111", "100", "111", "001", "111"],
    "6": ["111", "100", "111", "101", "111"], "7": ["111", "001", "010", "010", "010"], "8": ["111", "101", "111", "101", "111"],
    "9": ["111", "101", "111", "001", "111"], ".": ["000", "000", "000", "000", "010"], " ": ["000"] * 5,
    "F": ["111", "100", "110", "100", "100"], "U": ["101", "101", "101", "101", "111"], "E": ["111", "100", "110", "100", "111"],
    "L": ["100", "100", "100", "100", "111"], "I": ["111", "010", "010", "010", "111"], "C": ["111", "100", "100", "100", "111"],
    "A": ["010", "101", "111", "101", "101"], "R": ["110", "101", "110", "101", "101"], "P": ["110", "101", "110", "100", "100"],
    "O": ["111", "101", "101", "101", "111"], "N": ["101", "111", "111", "111", "101"], "S": ["111", "100", "111", "001", "111"],
    "G": ["111", "100", "101", "101", "111"], "D": ["110", "101", "101", "101", "110"], "W": ["101", "101", "111", "111", "101"],
    "T": ["111", "010", "010", "010", "010"], "H": ["101", "101", "111", "101", "101"], "K": ["101", "110", "100", "110", "101"],
    "M": ["101", "111", "111", "101", "101"], "B": ["110", "101", "110", "101", "110"], "Y": ["101", "101", "010", "010", "010"],
    "+": ["000", "010", "111", "010", "000"], "%": ["101", "001", "010", "100", "101"], "$": ["011", "110", "010", "011", "110"],
}
def tiny(img, s, cx, cy, col, px=1):
    w = len(s) * 4 * px - px; x0 = int(P(cx) - w / 2); y0 = int(P(cy) - 5 * px / 2)
    d = ImageDraw.Draw(img)
    for i, ch in enumerate(s.upper()):
        for r, row in enumerate(TINY.get(ch, TINY[" "])):
            for c, bit in enumerate(row):
                if bit == "1": d.rectangle((x0 + (i * 4 + c) * px, y0 + r * px, x0 + (i * 4 + c) * px + px - 1, y0 + r * px + px - 1), fill=col)
def fit(img, s, cx, cy, maxw, maxh, col):
    """글씨가 maxw×maxh(단위) 안에 들어가는 가장 큰 크기로 (5×7 → 3×5 작은 글꼴 순)"""
    for px in (3, 2, 1):
        if (len(s) * 6 * px - px) <= P(maxw) and 7 * px <= P(maxh): text(img, s, cx, cy, px, col); return
    for px in (2, 1):
        if (len(s) * 4 * px - px) <= P(maxw) and 5 * px <= P(maxh): tiny(img, s, cx, cy, col, px); return


def NOBOT(): return ["north", "south", "east", "west", "up"]          # 바닥에 붙은 상자: 아랫면 생략 (텍스처 절약)


# ================================================================== 1. 주유기 (개조): 섬 위 이중 주유기, 화면 2단·유종 버튼·카드 단말기·양옆 노즐+호스
def pump_head(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (50, 54, 60, 255))
    rect(img, 1, 1, W - 1, H * 0.52, (14, 16, 18, 255))                       # 화면
    tiny(img, "12.40", W / 2, H * 0.17, (240, 120, 50, 255))
    tiny(img, "9.31", W / 2, H * 0.38, (120, 220, 140, 255))
    for k, c in enumerate([(70, 170, 80), (230, 190, 50), (200, 60, 50)]):   # 유종 버튼
        rect(img, 1.2 + k * (W - 2.4) / 3 + 0.3, H * 0.62, 1.2 + (k + 1) * (W - 2.4) / 3 - 0.3, H * 0.8, c + (255,))
    rect(img, W * 0.3, H * 0.86, W * 0.7, H * 0.95, (90, 96, 104, 255))       # 카드 투입구
def pump_lower(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0.6, 0.6, W - 0.6, H - 0.6, None, (0, 0, 0, 60)); vline(img, W / 2, (0, 0, 0, 50), 0.6, H - 0.6)
    rect(img, 0, H * 0.12, W, H * 0.24, (200, 40, 36, 255))                   # 띠
    dot(img, W * 0.75, H * 0.7, (40, 40, 44, 255), 1)
def pump_cap(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (200, 40, 36, 255)); rect(img, 0, H * 0.7, W, H, (240, 240, 236, 255))
    tiny(img, "FUEL", W / 2, H * 0.36, (255, 255, 255, 255))
def hose(x, side):
    """노즐 걸이 + 노즐 + 늘어진 호스 (side -1 서쪽 / +1 동쪽)"""
    s = 1 if side > 0 else -1
    x0 = x if s > 0 else x - 1.6
    bx = [Box((x0, 14, 5.5), (x0 + 1.6, 17.5, 10.5), "pump_trim"),                          # 걸이
          Box((x0 + (0.2 if s > 0 else 0), 14.5, 6.5), (x0 + 1.4, 19, 9.5), "black"),          # 노즐 손잡이
          Box((x0 + (0.4 if s > 0 else 0.2), 12, 7.4), (x0 + 1.2, 14.5, 8.6), "chrome")]       # 노즐 끝
    hx = x0 + (0.4 if s > 0 else 0.4)
    bx += [Box((hx, 4, 7.5), (hx + 0.8, 14, 8.5), "rubber"),
           Box((hx - (1.5 if s < 0 else 0), 3.2, 7.5), (hx + 0.8 + (1.5 if s > 0 else 0), 4, 8.5), "rubber"),
           Box((hx + (1.5 if s > 0 else -1.5), 4, 7.5), (hx + 0.8 + (1.5 if s > 0 else -1.5), 22, 8.5), "rubber"),
           Box((min(hx + (1.5 if s > 0 else -1.5), 12.5 if s > 0 else 3), 21, 7.5), (max(hx + 0.8 + (1.5 if s > 0 else -1.5), 13 if s > 0 else 3.5), 22, 8.5), "rubber")]
    return bx
GAS_PUMP = [Box((2, 0, 3.5), (14, 2, 12.5), "pump_trim", faces=NOBOT()),
            Box((3.5, 2, 4.5), (12.5, 17, 11.5), "pump_body", decal={"north": pump_lower, "south": pump_lower}),
            Box((3, 17, 4), (13, 27, 12), "pump_trim", decal={"north": pump_head, "south": pump_head}, glow={"north", "south"}),
            Box((2.5, 27, 3.5), (13.5, 31, 12.5), "pump_body", decal={"north": pump_cap, "south": pump_cap, "east": pump_cap, "west": pump_cap}, glow=True),
            Box((4, 2, 4.2), (12, 3, 4.5), "chrome"), Box((4, 2, 11.5), (12, 3, 11.8), "chrome")] + hose(12.5, 1) + hose(3.5, -1)


# ================================================================== 2. 주유 섬: 연석 / 연석 끝 보호 기둥 / 섬 쓰레기통·창 닦개
def stripe(img, w, h, b):
    W, H = w / D, h / D
    for k in range(-4, int(W + H) + 4, 3): ImageDraw.Draw(img).polygon([(P(k), 0), (P(k + 1.5), 0), (P(k + 1.5 - H), P(H)), (P(k - H), P(H))], fill=(30, 30, 32, 255))
PUMP_CURB = [Box((0, 0, 2.5), (16, 3, 13.5), "curb", faces=NOBOT()), Box((0, 3, 3), (16, 3.3, 13), "concrete", faces=["up"])]
PUMP_BOLLARD = [Box((0, 0, 2.5), (12, 3, 13.5), "curb", faces=NOBOT()),
                Box((12, 0, 4), (14.5, 3, 12), "safety_yellow", decal={"east": stripe, "north": stripe, "south": stripe}, faces=NOBOT()),
                Box((5, 3, 5), (10, 18, 10), "safety_yellow", decal={"north": stripe, "south": stripe, "east": stripe, "west": stripe}),
                Box((5.4, 18, 5.4), (9.6, 18.8, 9.6), "safety_yellow")]
def bin_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.2, H * 0.2, W * 0.8, H * 0.45, (240, 240, 236, 255)); tiny(img, "BIN", W / 2, H * 0.32, (60, 60, 64, 255))
ISLAND_BIN = [Box((0, 0, 2.5), (16, 3, 13.5), "curb", faces=NOBOT()),
              Box((2, 3, 4), (9, 15, 11), "plastic_green", decal={"north": bin_front}), Box((1.7, 15, 3.7), (9.3, 16.2, 11.3), "dark"),
              Box((11, 3, 6), (14, 9, 10), "plastic_blue"), Box((11.4, 8, 6.4), (13.6, 8.6, 9.6), "water", faces=["up"]),
              Box((12, 8.6, 7.6), (12.6, 17, 8.2), "black"), Box((11, 16, 6.6), (13.6, 17, 9.2), "rubber"),
              Box((10.5, 3, 11.5), (14.5, 14, 13.5), "pump_trim"), Box((11, 9, 11), (14, 13, 11.5), "white")]


# ================================================================== 3. 공기·물 주입기 / 프로판 가스 보관장 / 얼음 냉장고
def air_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (190, 36, 32, 255))
    rect(img, 1, 1, W - 1, H * 0.3, (240, 240, 236, 255)); fit(img, "AIR", W / 2, H * 0.15, W - 2.4, H * 0.26, (190, 36, 32, 255))
    import math as _m
    d = ImageDraw.Draw(img); cx, cy, r = P(W / 2), P(H * 0.55), P(min(W, H) * 0.16)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(240, 240, 232, 255), outline=(30, 30, 30, 255))
    d.line((cx, cy, cx + r * 0.7, cy - r * 0.5), fill=(200, 30, 30, 255))
    rect(img, W * 0.3, H * 0.78, W * 0.7, H * 0.88, (30, 30, 34, 255))
def coil():
    bx = []
    for k in range(5):
        a = k * math.pi / 2.5
        bx.append(Box((13 + 1.4 * math.cos(a), 10 + 1.4 * math.sin(a) * 0.6 + k * 0.2, 5), (14 + 1.4 * math.cos(a), 11 + 1.4 * math.sin(a) * 0.6 + k * 0.2, 11), "rubber"))
    return bx
AIR_STATION = [Box((2, 0, 3), (14, 2, 13), "concrete", faces=NOBOT()),
               Box((3, 2, 4), (13, 26, 12), "red", decal={"north": air_face}),
               Box((2.6, 26, 3.6), (13.4, 27.5, 12.4), "pump_trim"),
               Box((13, 14, 6), (14.5, 18, 10), "pump_trim"), Box((13.2, 6, 7.4), (14, 14, 8.6), "rubber"),
               Box((1.5, 14, 6.5), (3, 18, 9.5), "pump_trim"), Box((1.8, 8, 7.4), (2.6, 14, 8.6), "rubber"), Box((1.7, 7, 7.2), (2.7, 8, 8.8), "chrome")] + coil()

def cage_mesh(img, w, h, b):
    W, H = w / D, h / D
    for x in range(0, int(W) + 1, 2): vline(img, x, (150, 156, 160, 255))
    for y in range(0, int(H) + 1, 2): hline(img, y, (150, 156, 160, 255))
def propane_sign(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (240, 240, 236, 255)); fit(img, "PROPANE", W / 2, H / 2, W - 1, H - 1, (40, 80, 160, 255))
def _propane():
    bx = [Box((0, 0, 1), (32, 2, 15), "cage", faces=NOBOT()), Box((0, 2, 1), (32, 26, 15), "cage", decal={k: cage_mesh for k in ("north", "south", "east", "west")}, order=9, faces=["north", "east", "west", "south"]),
          Box((0, 26, 0.5), (32, 28, 15.5), "cage"), Box((0, 14, 1), (32, 15, 15), "cage", faces=["up", "down"]),
          Box((6, 20, 0.2), (26, 25, 1), "white", decal={"north": propane_sign})]
    for k in range(4):
        for row, y in ((0, 2), (1, 15)):
            x = 2.5 + k * 7.2
            bx += [Box((x, y, 5), (x + 5, y + 9, 10), "propane"), Box((x + 1.2, y + 9, 6.2), (x + 3.8, y + 10.5, 8.8), "pump_trim"),
                   Box((x + 1.8, y + 10.5, 6.8), (x + 3.2, y + 11.5, 8.2), "chrome")]
    return bx
PROPANE_CAGE = _propane()

def ice_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (238, 244, 248, 255))
    rect(img, 1.5, 1.5, W - 1.5, H * 0.62, (40, 110, 190, 255))
    fit(img, "ICE", W / 2, H * 0.32, W - 6, H * 0.5, (255, 255, 255, 255))
    for k in range(5): dot(img, 3 + k * (W - 6) / 4, H * 0.75, (150, 200, 240, 255), 1)
    vline(img, W / 2, (90, 96, 104, 255), 0.5, H - 0.5); rect(img, 0.4, 0.4, W - 0.4, H - 0.4, None, (150, 156, 162, 255))
ICE_CHEST = [Box((0.5, 0, 2), (31.5, 2, 14.5), "pump_trim", faces=NOBOT()),
             Box((1, 2, 2.5), (31, 26, 14), "plastic_white", decal={"north": ice_face, "east": drawers, "west": drawers}),
             Box((0.6, 26, 2.1), (31.4, 28, 14.4), "plastic_white"),
             Box((13.5, 12, 1.4), (14.5, 18, 2.1), "chrome"), Box((17.5, 12, 1.4), (18.5, 18, 2.1), "chrome"),
             Box((28, 23, 1.6), (30, 25, 2.1), "pump_trim")]


# ================================================================== 4. 가게 앞: 자동문(열린 미닫이) / 차양 / 파라솔 테이블 / 입간판 / 분리수거함 / 화분
def sensor(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.42, H * 0.25, W * 0.58, H * 0.75, (24, 24, 28, 255)); dot(img, W * 0.5, H * 0.5, (200, 40, 40, 255), 1)
def mat_top(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (44, 46, 50, 255))
    for y in range(1, int(H), 2): hline(img, y, (64, 66, 70, 255), 1, W - 1)
def door_decal(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.1, H * 0.5, W * 0.9, H * 0.53, (255, 255, 255, 70))
AUTO_DOOR = [  # 3칸 폭 × 3칸 높이: 가운데 칸 + 옆으로 밀린 유리 두 짝(양쪽 칸), 위 헤더·센서, 바닥 레일·발판
    Box((0, 40, 4), (48, 48, 12), "alu", decal={"north": sensor}),
    Box((0, 0, 4), (2, 40, 12), "alu"), Box((46, 0, 4), (48, 40, 12), "alu"),
    Box((15, 0, 5), (16.4, 40, 11), "alu"), Box((31.6, 0, 5), (33, 40, 11), "alu"),
    Box((2, 0, 5), (16, 0.6, 11), "alu", faces=["up"]), Box((32, 0, 5), (46, 0.6, 11), "alu", faces=["up"]),
    Box((2, 1, 6.6), (15, 40, 7.6), "door_glass", decal={"north": door_decal}, order=4),           # 열린 왼짝 (고정창 앞)
    Box((2, 1, 8.6), (15, 40, 9.6), "door_glass", order=4),
    Box((33, 1, 6.6), (46, 40, 7.6), "door_glass", decal={"north": door_decal}, order=4),
    Box((33, 1, 8.6), (46, 40, 9.6), "door_glass", order=4),
    Box((16.4, 39, 6), (31.6, 40, 10), "alu"),
    Box((16.4, 0, 0), (31.6, 0.4, 16), "rubber", decal={"up": mat_top}, faces=["up", "north", "south"])]  # 문턱 발판

def awning_stripe(img, w, h, b):
    W, H = w / D, h / D
    for k in range(0, int(W) + 4, 4): rect(img, k, 0, k + 2, H, (240, 236, 222, 255))
def valance(img, w, h, b):
    W, H = w / D, h / D
    d = ImageDraw.Draw(img)
    for k in range(0, int(W) + 4, 4):
        d.rectangle((P(k), 0, P(k + 2) - 1, P(H)), fill=(240, 236, 222, 255))
STORE_AWNING = [  # 3칸 폭 × 1칸 × 2칸 깊이 (z 0..32): 벽(z 32) 쪽이 높고 바깥(z 0)으로 기욺
    Box((0, 8, 28), (48, 16, 32), "pump_trim")] + \
    [Box((0, 14 - k * 1.5, 28 - (k + 1) * 4), (48, 15.6 - k * 1.5, 28 - k * 4), "canvas_green", decal={"up": awning_stripe, "down": awning_stripe}) for k in range(7)] + \
    [Box((0, 1, 0), (48, 5, 1), "canvas_green", decal={"north": valance}),
     Box((1, 5, 1), (2, 15, 28), "pump_trim"), Box((46, 5, 1), (47, 15, 28), "pump_trim")]

def _patio():
    """파라솔 테이블 세트: 가운데 칸 테이블(+파라솔), 양옆 칸 의자 (3칸 폭 × 3칸 높이 × 1칸)"""
    bx = [Box((19, 0, 3), (29, 0.8, 13), "plastic_gray", faces=NOBOT()), Box((23.4, 0.8, 7.4), (24.6, 11, 8.6), "plastic_gray"),
          Box((17, 11, 1), (31, 12, 15), "plastic_white"),
          Box((23.6, 12, 7.6), (24.4, 38, 8.4), "alu")]
    for k in range(8):                                     # 파라솔 천 (계단식 원뿔)
        r = 22 - k * 2.6
        bx.append(Box((24 - r, 36 + k * 0.8, 8 - r * 0.62), (24 + r, 36.8 + k * 0.8, 8 + r * 0.62), "canvas_cream" if k % 2 == 0 else "canvas_green"))
    bx.append(Box((23, 42.4, 7), (25, 43.6, 9), "alu"))
    for cx, face in ((7, 1), (41, -1)):                     # 의자: 테이블 쪽을 봄
        bx += [Box((cx - 5, 7, 3), (cx + 5, 8, 13), "plastic_green")]
        bx += [Box((cx - 5 + dx, 0, z), (cx - 5 + dx + 1.2, 7, z + 1.2), "plastic_green") for dx in (0.3, 8.5) for z in (3.3, 11.5)]
        back = cx - 5 if face > 0 else cx + 4
        bx += [Box((back, 8, 3), (back + 1, 17, 13), "plastic_green")]
    return bx
PATIO_SET = _patio()

def aframe_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (30, 34, 32, 255)); rect(img, 0.6, 0.6, W - 0.6, H - 0.6, None, (200, 170, 110, 255))
    tiny(img, "OPEN", W / 2, H * 0.2, (240, 200, 80, 255))
    tiny(img, "1+1", W / 2, H * 0.45, (255, 255, 255, 255)); tiny(img, "$2.50", W / 2, H * 0.7, (120, 220, 160, 255))
A_FRAME = [Box((3, 0, 6), (13, 14, 7), "walnut", decal={"north": aframe_face}), Box((3, 0, 9), (13, 14, 10), "walnut", decal={"south": aframe_face}),
           Box((3, 14, 6), (13, 15, 10), "walnut"), Box((3.5, 0, 7), (4.5, 1, 9), "chrome"), Box((11.5, 0, 7), (12.5, 1, 9), "chrome")]

def recycle(col, word):
    def fn(img, w, h, b):
        W, H = w / D, h / D
        rect(img, 0, 0, W, H, col + (255,)); fit(img, word, W / 2, H * 0.3, W - 0.8, H * 0.3, (255, 255, 255, 255))
    return fn
RECYCLE_BINS = []
for i, (m, c, wd) in enumerate([("plastic_blue", (40, 96, 170), "CAN"), ("plastic_green", (60, 140, 80), "PET"), ("plastic_gray", (110, 114, 118), "ETC")]):
    x = 0.5 + i * 5.1
    RECYCLE_BINS += [Box((x, 0, 4), (x + 4.8, 14, 12), m, decal={"north": recycle(c, wd)}), Box((x - 0.1, 14, 3.9), (x + 4.9, 15, 12.1), "dark"),
                     Box((x + 1.2, 14, 3.7), (x + 3.6, 15.1, 5), "black")]

def _planter():
    bx = [Box((1, 0, 1), (15, 10, 15), "concrete", faces=NOBOT()), Box((1.6, 9.6, 1.6), (14.4, 10, 14.4), "soil", faces=["up"])]
    r = random.Random(5)
    for k in range(9):
        x, z, s = r.uniform(3, 11), r.uniform(3, 11), r.uniform(3, 5)
        y = 10 + r.uniform(0, 6)
        bx.append(Box((x - s / 2, y, z - s / 2), (x + s / 2, y + s * 0.8, z + s / 2), "leaf", rot=r.choice([0, 22.5, 45])))
    return bx
PLANTER = _planter()


# ================================================================== 5. 쇼핑몰: 난간 / 입구 캐노피
MALL_RAILING = [  # 북쪽 가장자리(뚫린 쪽)에 붙은 유리 난간: 양끝 기둥 + 손잡이 + 걸레받이
    Box((0, 0, 0), (16, 2.5, 2.4), "terrazzo", faces=NOBOT()),
    Box((0, 2.5, 0.8), (16, 15, 1.6), "case_glass", order=4),
    Box((0, 15, 0.2), (16, 16.6, 2.2), "chrome"), Box((0, 13.4, 2.2), (16, 14.2, 3.0), "chrome"),
    Box((0, 2.5, 0.4), (1.4, 15, 2.0), "alu"), Box((14.6, 2.5, 0.4), (16, 15, 2.0), "alu"),
    Box((0.4, 9, 2.0), (1.0, 13.4, 2.8), "alu"), Box((15, 9, 2.0), (15.6, 13.4, 2.8), "alu")]

def canopy_under(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (60, 64, 70, 255))
    for x in range(6, int(W), 12):
        for z in range(6, int(H), 12): dot(img, x, z, (255, 244, 210, 255), 2)
MALL_CANOPY = [  # 5칸 폭 × 1 × 3칸 깊이, 뒤(z 48)가 벽. 유리 지붕 + 강철 보 + 벽 쪽 인장 막대
    Box((0, 6, 2), (80, 9, 48), "pump_trim", decal={"down": canopy_under}, glow={"down"}),
    Box((0, 9, 2), (80, 10, 48), "case_glass", order=9),
    Box((0, 4, 0), (80, 10, 2), "alu"),
    Box((1, 10, 2), (3, 12, 48), "alu"), Box((39, 10, 2), (41, 12, 48), "alu"), Box((77, 10, 2), (79, 12, 48), "alu")] + \
    [Box((xx, 12 + k * 2, 4 + k * 7), (xx + 1, 14 + k * 2, 11 + k * 7), "chrome") for xx in (1.5, 39.5, 77.5) for k in range(2)]


# ================================================================== 6. 매장 간판 10종 + 임대 (5칸 폭 벽걸이 라이트박스, 글씨는 칸 안에 맞춤)
def icon(kind, col):
    def fn(img, cx, cy):
        d = ImageDraw.Draw(img); x, y, r = P(cx), P(cy), P(4.2)
        c = col + (255,)
        if kind == "hanger": d.line((x - r, y + r * 0.6, x, y - r * 0.2, x + r, y + r * 0.6, x - r, y + r * 0.6), fill=c, width=2); d.arc((x - 3, y - r, x + 3, y - r * 0.2), 180, 90, fill=c, width=2)
        elif kind == "shoe": d.polygon([(x - r, y - r * 0.2), (x - r * 0.3, y - r * 0.2), (x + r, y + r * 0.3), (x + r, y + r * 0.6), (x - r, y + r * 0.6)], fill=c)
        elif kind == "bolt": d.polygon([(x + r * 0.2, y - r), (x - r * 0.6, y + r * 0.1), (x, y + r * 0.1), (x - r * 0.2, y + r), (x + r * 0.6, y - r * 0.1), (x, y - r * 0.1)], fill=c)
        elif kind == "book": d.polygon([(x - r, y - r * 0.6), (x, y - r * 0.3), (x + r, y - r * 0.6), (x + r, y + r * 0.6), (x, y + r * 0.9), (x - r, y + r * 0.6)], outline=c, width=2); d.line((x, y - r * 0.3, x, y + r * 0.9), fill=c, width=2)
        elif kind == "cup": d.rectangle((x - r * 0.6, y - r * 0.4, x + r * 0.5, y + r * 0.8), fill=c); d.arc((x + r * 0.2, y - r * 0.2, x + r, y + r * 0.5), 270, 90, fill=c, width=2); [d.line((x - r * 0.3 + k * 4, y - r, x - r * 0.3 + k * 4, y - r * 0.6), fill=c, width=1) for k in range(3)]
        elif kind == "bowl": d.pieslice((x - r, y - r * 0.6, x + r, y + r), 0, 180, fill=c); d.line((x - r * 0.2, y - r, x + r * 0.6, y - r * 0.1), fill=c, width=2); d.line((x + r * 0.1, y - r, x + r * 0.9, y - r * 0.1), fill=c, width=2)
        elif kind == "star": d.polygon([(x + r * math.cos(math.radians(90 + k * 36)) * (1 if k % 2 == 0 else 0.45), y - r * math.sin(math.radians(90 + k * 36)) * (1 if k % 2 == 0 else 0.45)) for k in range(10)], fill=c)
        elif kind == "drop": d.polygon([(x, y - r), (x + r * 0.7, y + r * 0.2), (x, y + r), (x - r * 0.7, y + r * 0.2)], fill=c)
        elif kind == "peak": d.polygon([(x - r, y + r * 0.7), (x - r * 0.2, y - r * 0.8), (x + r * 0.2, y - r * 0.1), (x + r * 0.5, y - r * 0.5), (x + r, y + r * 0.7)], fill=c)
        elif kind == "basket": d.polygon([(x - r, y - r * 0.2), (x + r, y - r * 0.2), (x + r * 0.7, y + r * 0.8), (x - r * 0.7, y + r * 0.8)], fill=c); d.arc((x - r * 0.6, y - r, x + r * 0.6, y + r * 0.2), 180, 360, fill=c, width=2)
        elif kind == "bread": d.ellipse((x - r, y - r * 0.5, x + r, y + r * 0.7), fill=c); [d.line((x - r * 0.5 + k * r * 0.5, y - r * 0.3, x - r * 0.3 + k * r * 0.5, y + r * 0.3), fill=(0, 0, 0, 120), width=1) for k in range(3)]
        elif kind == "cross": d.rectangle((x - r * 0.3, y - r, x + r * 0.3, y + r), fill=c); d.rectangle((x - r, y - r * 0.3, x + r, y + r * 0.3), fill=c)
        elif kind == "coin": d.ellipse((x - r, y - r, x + r, y + r), outline=c, width=2); d.rectangle((x - r * 0.15, y - r * 0.6, x + r * 0.15, y + r * 0.6), fill=c)
        elif kind == "flower": [d.ellipse((x + r * 0.55 * math.cos(k * 1.2566) - r * 0.4, y + r * 0.55 * math.sin(k * 1.2566) - r * 0.4, x + r * 0.55 * math.cos(k * 1.2566) + r * 0.4, y + r * 0.55 * math.sin(k * 1.2566) + r * 0.4), fill=c) for k in range(5)]
        elif kind == "house": d.polygon([(x - r, y), (x, y - r), (x + r, y), (x + r * 0.7, y), (x + r * 0.7, y + r * 0.8), (x - r * 0.7, y + r * 0.8), (x - r * 0.7, y)], fill=c)
    return fn
STORES = [  # (이름, 바탕, 글자, 아이콘) — 지어낸 이름
    ("vestora", "VESTORA", (34, 34, 38), (236, 230, 216), "hanger"),
    ("kicklane", "KICKLANE", (210, 70, 40), (255, 255, 255), "shoe"),
    ("voltiq", "VOLTIQ", (20, 40, 80), (110, 220, 255), "bolt"),
    ("inkberry", "INKBERRY", (60, 30, 60), (240, 214, 160), "book"),
    ("mokkaloop", "MOKKALOOP", (70, 46, 30), (244, 226, 190), "cup"),
    ("noodlark", "NOODLARK", (180, 40, 36), (255, 220, 120), "bowl"),
    ("toybloom", "TOYBLOOM", (250, 200, 60), (40, 90, 180), "star"),
    ("lumiesse", "LUMIESSE", (240, 220, 226), (150, 60, 90), "drop"),
    ("trailknot", "TRAILKNOT", (30, 80, 60), (230, 240, 220), "peak"),
    ("nestoria", "NESTORIA", (220, 214, 200), (70, 80, 70), "house"),
    ("for_lease", "FOR LEASE", (236, 236, 232), (190, 40, 36), None),
    ("cornerly", "CORNERLY", (30, 110, 70), (255, 255, 255), "basket"),
    ("doughmere", "DOUGHMERE", (236, 214, 170), (120, 70, 30), "bread"),
    ("remeda", "REMEDA", (255, 255, 255), (30, 140, 90), "cross"),
    ("quillbank", "QUILLBANK", (24, 40, 70), (220, 190, 110), "coin"),
    ("fernleaf", "FERNLEAF", (250, 240, 236), (60, 120, 70), "flower"),
]
def store_face(word, bg, fg, ic):
    def fn(img, w, h, b):
        W, H = w / D, h / D
        rect(img, 0, 0, W, H, bg + (255,)); rect(img, 0.8, 0.8, W - 0.8, H - 0.8, None, fg + (120,))
        if ic: icon(ic, fg)(img, 7, H / 2); fit(img, word, (W + 12) / 2, H / 2, W - 16, H - 3, fg + (255,))
        else: fit(img, word, W / 2, H / 2, W - 4, H - 3, fg + (255,))
    return fn
def store_sign(word, bg, fg, ic):
    return [Box((0, 0, 15.4), (80, 16, 16), "pump_trim", faces=["north"]),                      # 뒤판 (벽에 박혀도 틈이 안 보이게)
            Box((1, 3, 12), (79, 14, 15.4), "lightbox", decal={"north": store_face(word, bg, fg, ic)}, glow={"north"}),
            Box((0.5, 2.5, 11.5), (79.5, 3, 16), "pump_trim"), Box((0.5, 14, 11.5), (79.5, 14.5, 16), "pump_trim")]


# ================================================================== 7. 매장 집기
SHOP_COUNTER = [Box((0, 0, 2), (16, 14, 15), "walnut", decal={"north": drawers}, faces=NOBOT()), Box((-0.2, 14, 1.5), (16.2, 15.4, 15.5), "terrazzo"),
                Box((5, 15.4, 9), (12, 16.6, 13), "screen"), Box((6, 16.6, 10.5), (11, 22, 11.3), "screen", decal={"south": lambda i, w, h, b: rect(i, 0.4, 0.4, w / D - 0.4, h / D - 0.4, (60, 130, 200, 255))}, glow={"south"}),
                Box((1.5, 15.4, 3), (4.5, 16.4, 6), "screen"), Box((12.5, 15.4, 2.5), (15, 19, 5), "white")]

def garments(x0, x1, y_top, z0, z1, seed, mats):
    r = random.Random(seed); out = []; x = x0
    while x < x1 - 1:
        m = r.choice(mats); ln = r.uniform(9, 14)
        out.append(Box((x, y_top - ln, z0), (x + 1.1, y_top, z1), m)); x += 1.4
    return out
CLOTH = ["fabric_red", "fabric_tan", "fabric_blue", "fabric_black", "canvas_cream", "white"]
CLOTHES_WALL = [Box((0, 0, 14), (16, 40, 16), "oak_light", faces=["north", "east", "west", "up"]),
                Box((0, 0, 4), (16, 4, 16), "walnut", faces=NOBOT()),
                Box((0, 29, 6), (16, 30, 14), "oak_light"), Box((1, 26, 9), (15, 26.6, 9.6), "chrome")] + \
               garments(1.2, 15, 26, 7, 12, 11, CLOTH) + \
               [Box((1 + k * 5, 30, 7), (5 + k * 5, 30 + 1.2 * (j + 1), 13), CLOTH[(k + j) % len(CLOTH)]) for k in range(3) for j in range(2)][:3] + \
               [Box((1, 4, 6 + 0.2), (15, 4.6, 14), "oak_light")] + \
               [Box((1.5 + k * 3.5, 4.6, 7), (4.5 + k * 3.5, 6 + (k % 2), 13), CLOTH[k % len(CLOTH)]) for k in range(4)]

def curtain(img, w, h, b):
    W, H = w / D, h / D
    for x in range(0, int(W) + 1, 2): vline(img, x, (0, 0, 0, 40))
FITTING_ROOM = [Box((0, 0, 0), (1, 40, 16), "oak_light"), Box((15, 0, 0), (16, 40, 16), "oak_light"), Box((0, 0, 15), (16, 40, 16), "oak_light", faces=["north"]),
                Box((0, 40, 0), (16, 41, 16), "oak_light"), Box((1, 37, 1), (15, 37.5, 1.5), "chrome"),
                Box((1.5, 8, 1.2), (14.5, 37, 2), "fabric_blue", decal={"north": curtain, "south": curtain}),
                Box((5, 16, 14.5), (11, 34, 15), "chrome"), Box((2, 6, 11), (14, 7, 15), "walnut"), Box((2, 0, 11), (3, 6, 12), "walnut"), Box((13, 0, 11), (14, 6, 12), "walnut")]

FOLD_TABLE = [Box((1, 0, 1), (15, 10, 15), "walnut", faces=NOBOT()), Box((0.5, 10, 0.5), (15.5, 11, 15.5), "oak_light")] + \
             [Box((1.5 + (k % 3) * 4.5, 11 + (k // 3) * 0.0, 2 + (k // 3) * 6.5), (5.5 + (k % 3) * 4.5, 11 + 1.2 * (1 + k % 2), 7.5 + (k // 3) * 6.5), CLOTH[k % len(CLOTH)]) for k in range(6)]

def shoes(y, seed):
    r = random.Random(seed); out = []
    for k in range(4):
        x = 1 + k * 3.6; m = r.choice(["fabric_black", "white", "fabric_red", "fabric_tan", "fabric_blue"])
        out += [Box((x, y, 6), (x + 3, y + 1.6, 12), m), Box((x, y + 1.6, 9.5), (x + 3, y + 3.4, 12), m)]
    return out
SHOE_WALL = [Box((0, 0, 14), (16, 40, 16), "white", faces=["north", "east", "west", "up"]), Box((0, 0, 4), (16, 3, 16), "pump_trim", faces=NOBOT())] + \
            sum([[Box((0.5, y, 5), (15.5, y + 0.6, 14), "case_glass", order=9)] + shoes(y + 0.6, 30 + k) for k, y in enumerate([3, 10, 17, 24, 31])], []) + \
            [Box((0, 38, 12), (16, 40, 14), "lightbox", glow=True)]
SHOE_BENCH = [Box((2, 0, 3), (14, 7, 13), "walnut", faces=NOBOT()), Box((1.5, 7, 2.5), (14.5, 9.5, 13.5), "cushion"),
              Box((11, 0, 14), (15, 22, 15.5), "chrome", decal={"north": lambda i, w, h, b: rect(i, 0.3, 0.3, w / D - 0.3, h / D - 0.3, (190, 205, 215, 255))})]

def laptop(x, z):
    return [Box((x, 11, z), (x + 4, 11.4, z + 3), "alu"), Box((x, 11.4, z + 2.8), (x + 4, 14.2, z + 3.1), "alu", decal={"north": lambda i, w, h, b: rect(i, 0.2, 0.2, w / D - 0.2, h / D - 0.2, (60, 130, 210, 255))}, glow={"north"})]
TECH_TABLE = [Box((1, 0, 1), (15, 10, 15), "plastic_white", faces=NOBOT()), Box((0.5, 10, 0.5), (15.5, 11, 15.5), "oak_light")] + \
             laptop(1.5, 2) + laptop(10.5, 2) + \
             [Box((2 + k * 3.2, 11, 10), (4 + k * 3.2, 11.3, 13.5), "screen", decal={"up": lambda i, w, h, b: rect(i, 0.2, 0.3, w / D - 0.2, h / D - 0.3, (90, 150, 220, 255))}, glow={"up"}) for k in range(4)]
def tv_img(seed):
    def fn(img, w, h, b):
        r = random.Random(seed); W, H = w / D, h / D
        c1 = r.choice([(40, 120, 200), (220, 120, 50), (60, 170, 110), (180, 60, 160)])
        rect(img, 0.4, 0.4, W - 0.4, H - 0.4, c1 + (255,)); rect(img, 0.4, H * 0.6, W - 0.4, H - 0.4, (30, 40, 60, 255))
    return fn
TV_WALL = [Box((0, 0, 14.5), (16, 40, 16), "pump_trim", faces=["north", "east", "west", "up"]), Box((0, 0, 6), (16, 9, 16), "walnut", faces=NOBOT()),
           Box((1, 12, 13), (15, 22, 14.5), "screen", decal={"north": tv_img(1)}, glow={"north"}),
           Box((2, 25, 13), (14, 33, 14.5), "screen", decal={"north": tv_img(2)}, glow={"north"}),
           Box((3, 9, 9), (13, 10, 13), "screen"), Box((4, 9, 7), (7, 11, 9), "pump_trim"), Box((9, 9, 7), (12, 10.5, 9), "screen")]

def books(x0, x1, y, z0, z1, seed):
    r = random.Random(seed); out = []; x = x0
    cols = ["fabric_red", "fabric_blue", "fabric_black", "fabric_tan", "canvas_green", "canvas_cream", "walnut"]
    while x < x1 - 0.8:
        t = r.choice([0.8, 1.0, 1.2]); hh = r.uniform(4.5, 6.5)
        out.append(Box((x, y, z0 + r.uniform(0, 1)), (x + t, y + hh, z1), r.choice(cols))); x += t + 0.05
        if r.random() < 0.08: x += 1.5
    return out
BOOK_SHELF = [Box((0, 0, 14), (16, 40, 16), "walnut", faces=["north", "east", "west", "up"]),
              Box((0, 0, 5), (1, 40, 14), "walnut"), Box((15, 0, 5), (16, 40, 14), "walnut"), Box((0, 39, 5), (16, 40, 14), "walnut")] + \
             sum([[Box((1, y - 0.8, 5), (15, y, 14), "walnut")] + books(1.1, 15, y, 6.5, 13.5, 50 + k) for k, y in enumerate([1.6, 11, 20, 29])], [])
BOOK_TABLE = [Box((1, 0, 1), (15, 10, 15), "walnut", faces=NOBOT()), Box((0.5, 10, 0.5), (15.5, 11, 15.5), "walnut")] + \
             [Box((1.5 + (k % 3) * 4.6, 11, 1.5 + (k // 3) * 6.8), (5.5 + (k % 3) * 4.6, 11 + 1 + (k * 7 % 4), 7.5 + (k // 3) * 6.8), ["fabric_red", "fabric_blue", "canvas_cream", "fabric_tan", "canvas_green", "fabric_black"][k]) for k in range(6)]

def menu_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (34, 38, 36, 255)); rect(img, 0.5, 0.5, W - 0.5, H - 0.5, None, (180, 150, 100, 255))
    for k in range(5):
        y = 2 + k * (H - 3) / 5
        hline(img, y + 1, (200, 200, 190, 255), 1.5, W * 0.6); tiny(img, f"{k + 3}.{k * 2}0", W * 0.8, y + 1, (240, 200, 90, 255))
ESPRESSO = [Box((2, 15.4, 8), (10, 22, 14), "chrome"), Box((2.5, 22, 8.5), (9.5, 23, 13.5), "pump_trim"), Box((3, 17, 7), (4, 18, 8), "black"), Box((7, 17, 7), (8, 18, 8), "black"),
            Box((11, 15.4, 9), (14.5, 23, 13), "black"), Box((11.5, 23, 9.5), (14, 25, 12.5), "case_glass", order=9)]
CAFE_COUNTER = [Box((0, 0, 2), (16, 14, 15), "oak_light", decal={"north": drawers}, faces=NOBOT()), Box((-0.2, 14, 1.5), (16.2, 15.4, 15.5), "walnut")] + ESPRESSO
PASTRY_CASE = [Box((0, 0, 2), (16, 9, 15), "oak_light", faces=NOBOT()), Box((0, 9, 2), (16, 10, 15), "chrome"),
               Box((0.5, 10, 2.5), (15.5, 20, 14.5), "case_glass", order=9), Box((0, 20, 2), (16, 21, 15), "chrome"),
               Box((1, 15, 3), (15, 15.4, 14), "chrome")] + \
              [Box((1.5 + k * 3.4, y, 5), (4 + k * 3.4, y + 1.8, 8.5), ["fabric_tan", "canvas_cream", "fabric_red", "walnut"][(k + int(y)) % 4]) for k in range(4) for y in (10, 15.4)]
def _cafe_table():
    bx = [Box((7, 0, 7), (9, 9.5, 9), "pump_trim"), Box((5, 0, 5), (11, 0.6, 11), "pump_trim", faces=NOBOT()),
          Box((3.5, 9.5, 3.5), (12.5, 10.3, 12.5), "terrazzo"),
          Box((6, 10.3, 5), (8, 11.6, 7), "white"), Box((9, 10.3, 9), (11, 11.4, 11), "white")]
    for x0 in (0.3, 12.2):                                   # 의자 둘 (동서 끝, 테이블을 봄)
        bx += [Box((x0, 5.5, 4.5), (x0 + 3.5, 6.3, 11.5), "walnut")]
        bx += [Box((x0 + dx, 0, z), (x0 + dx + 0.7, 5.5, z + 0.7), "pump_trim") for dx in (0.2, 2.6) for z in (4.8, 10.5)]
        bk = x0 if x0 < 5 else x0 + 2.8
        bx += [Box((bk, 6.3, 4.5), (bk + 0.7, 13, 11.5), "walnut")]
    return bx
CAFE_TABLE = _cafe_table()
MENU_BOARD = [Box((1, 2, 14.5), (15, 14, 16), "walnut", decal={"north": menu_face}, glow={"north"})]
def heatlamp(img, w, h, b): rect(img, 0, 0, w / D, h / D, (255, 170, 80, 255))
KITCHEN_PASS = [Box((0, 0, 2), (16, 14, 15), "steel", faces=NOBOT(), decal={"north": drawers}), Box((-0.2, 14, 1.5), (16.2, 15, 15.5), "chrome"),
                Box((1, 26, 6), (15, 27.5, 10), "steel_dark", decal={"down": heatlamp}, glow={"down"}), Box((1.5, 15, 7.5), (2.3, 26, 8.5), "chrome"), Box((13.7, 15, 7.5), (14.5, 26, 8.5), "chrome"),
                Box((3, 15, 5), (7, 17, 9), "white"), Box((3.4, 17, 5.4), (6.6, 17.4, 8.6), "fabric_tan", faces=["up"]), Box((9, 15, 6), (13, 16.5, 10), "white"),
                Box((9.3, 16.5, 6.3), (12.7, 16.9, 9.7), "fabric_red", faces=["up"])]

def toy_boxes(y, seed):
    r = random.Random(seed); out = []; x = 0.8
    while x < 14.5:
        w = r.choice([2.5, 3.2, 4.0]); hh = r.uniform(3.5, 6.5)
        if x + w > 15.4: break
        out.append(Box((x, y, 6), (x + w, y + hh, 13), f"pack{r.randrange(len(PACK))}", decal={"north": label})); x += w + 0.3
    return out
TOY_SHELF = [Box((0, 0, 14), (16, 40, 16), "plastic_white", faces=["north", "east", "west", "up"]), Box((0, 0, 4), (16, 3, 16), "plastic_blue", faces=NOBOT())] + \
            sum([[Box((0, y - 0.8, 5), (16, y, 14), "plastic_white")] + toy_boxes(y, 60 + k) for k, y in enumerate([3, 12, 21, 30])], []) + \
            [Box((0, 38, 11), (16, 40, 16), "pack1", glow=True)]
def bottles(y, seed):
    r = random.Random(seed); out = []; x = 1
    while x < 14.5:
        m = r.choice(["white", "fabric_red", "canvas_cream", "fabric_black", "chrome"]); hh = r.uniform(2.5, 5)
        out += [Box((x, y, 8), (x + 1.3, y + hh, 9.3), m), Box((x + 0.35, y + hh, 8.35), (x + 0.95, y + hh + 0.8, 8.95), "chrome")]; x += 1.8
    return out
BEAUTY_SHELF = [Box((0, 0, 14), (16, 40, 16), "white", faces=["north", "east", "west", "up"]), Box((0, 0, 6), (16, 3, 16), "white", faces=NOBOT()),
                Box((0, 34, 10), (16, 40, 16), "lightbox", glow=True, decal={"north": lambda i, w, h, b: rect(i, 0, h / D * 0.4, w / D, h / D * 0.6, (220, 170, 190, 255))})] + \
               sum([[Box((0, y - 0.6, 6.5), (16, y, 14), "case_glass", order=9)] + bottles(y, 70 + k) for k, y in enumerate([4, 12, 20, 28])], [])
BEAUTY_TABLE = [Box((1, 0, 1), (15, 9, 15), "white", faces=NOBOT()), Box((0.5, 9, 0.5), (15.5, 10, 15.5), "terrazzo"),
                Box((6, 10, 6), (10, 18, 7), "chrome", decal={"north": lambda i, w, h, b: rect(i, 0.3, 0.3, w / D - 0.3, h / D - 0.3, (200, 214, 222, 255)), "south": lambda i, w, h, b: rect(i, 0.3, 0.3, w / D - 0.3, h / D - 0.3, (200, 214, 222, 255))})] + \
               bottles(10, 81)[:6] + [Box((2 + k * 4, 10, 11), (4 + k * 4, 11.5, 14), "fabric_red" if k % 2 else "fabric_black") for k in range(3)]
def ball(x, y, z, r, m): return [Box((x - r, y, z - r * 0.7), (x + r, y + 2 * r, z + r * 0.7), m), Box((x - r * 0.7, y, z - r), (x + r * 0.7, y + 2 * r, z + r), m), Box((x - r * 0.7, y + 0.3 * r, z - r * 0.7), (x + r * 0.7, y + 1.7 * r, z + r * 0.7), m)]
SPORT_RACK = [Box((0, 0, 14), (16, 40, 16), "pump_trim", faces=["north", "east", "west", "up"]), Box((0, 0, 3), (16, 2, 16), "pump_trim", faces=NOBOT()),
              Box((0, 2, 3), (16, 12, 4), "cage", decal={"north": cage_mesh}), Box((0, 2, 3), (1, 12, 14), "cage"), Box((15, 2, 3), (16, 12, 14), "cage")] + \
             ball(4, 2, 8, 3, "fabric_tan") + ball(11, 2, 9, 3, "white") + ball(8, 7.5, 7, 2.6, "safety_yellow") + \
             [Box((0, 20, 6), (16, 20.8, 14), "pump_trim")] + \
             [Box((1 + k * 5, 20.8, 7), (5 + k * 5, 28, 13), ["fabric_blue", "canvas_green", "fabric_red"][k]) for k in range(3)] + \
             [Box((1, 32, 11), (15, 32.6, 12), "chrome")] + garments(1.5, 15, 32, 9, 13, 90, ["canvas_green", "fabric_black", "fabric_blue"])


ALL8 = [
    ("gas_pump", GAS_PUMP, (1, 2, 1), "", "주유기", "Fuel Dispenser", "facility"),
    ("pump_curb", PUMP_CURB, (1, 1, 1), "", "주유 섬 연석", "Pump Island Curb", "facility"),
    ("pump_bollard", PUMP_BOLLARD, (1, 1, 1), "", "주유 섬 보호 기둥", "Pump Island Bollard", "facility"),
    ("island_bin", ISLAND_BIN, (1, 1, 1), "", "주유 섬 쓰레기통", "Pump Island Bin", "facility"),
    ("air_station", AIR_STATION, (1, 2, 1), "", "공기 주입기", "Air Station", "facility"),
    ("propane_cage", PROPANE_CAGE, (2, 2, 1), "minecraft:cutout", "프로판 가스 보관장", "Propane Cage", "facility"),
    ("ice_chest", ICE_CHEST, (2, 2, 1), "", "얼음 냉장고", "Ice Merchandiser", "facility"),
    ("auto_door", AUTO_DOOR, (3, 3, 1), "minecraft:translucent", "자동문", "Automatic Door", "facility"),
    ("store_awning", STORE_AWNING, (3, 1, 2), "", "가게 차양", "Store Awning", "facility"),
    ("patio_set", PATIO_SET, (3, 3, 1), "", "파라솔 테이블", "Patio Set", "facility"),
    ("a_frame_sign", A_FRAME, (1, 1, 1), "", "입간판", "A-Frame Sign", "facility"),
    ("recycle_bins", RECYCLE_BINS, (1, 1, 1), "", "분리수거함", "Recycling Bins", "facility"),
    ("planter_box", PLANTER, (1, 1, 1), "minecraft:cutout", "화분대", "Planter Box", "facility"),
    ("mall_railing", MALL_RAILING, (1, 1, 1), "minecraft:translucent", "몰 유리 난간", "Mall Glass Railing", "facility"),
    ("mall_canopy", MALL_CANOPY, (5, 1, 3), "minecraft:translucent", "몰 입구 캐노피", "Mall Entrance Canopy", "facility"),
    ("shop_counter", SHOP_COUNTER, (1, 2, 1), "", "매장 계산대", "Shop Counter", "facility"),
    ("clothes_wall", CLOTHES_WALL, (1, 3, 1), "", "옷 벽 진열대", "Clothing Wall", "facility"),
    ("fitting_room", FITTING_ROOM, (1, 3, 1), "", "탈의실", "Fitting Room", "facility"),
    ("fold_table", FOLD_TABLE, (1, 1, 1), "", "옷 진열 테이블", "Folded Clothes Table", "facility"),
    ("shoe_wall", SHOE_WALL, (1, 3, 1), "minecraft:translucent", "신발 벽 진열대", "Shoe Wall", "facility"),
    ("shoe_bench", SHOE_BENCH, (1, 2, 1), "", "신발 시착 의자", "Shoe Bench", "facility"),
    ("tech_table", TECH_TABLE, (1, 1, 1), "", "전자기기 진열대", "Tech Display Table", "facility"),
    ("tv_wall", TV_WALL, (1, 3, 1), "", "TV 진열벽", "TV Wall", "facility"),
    ("book_shelf", BOOK_SHELF, (1, 3, 1), "", "서가", "Bookshelf", "facility"),
    ("book_table", BOOK_TABLE, (1, 1, 1), "", "신간 매대", "Book Table", "facility"),
    ("cafe_counter", CAFE_COUNTER, (1, 2, 1), "minecraft:translucent", "카페 카운터", "Cafe Counter", "facility"),
    ("pastry_case", PASTRY_CASE, (1, 2, 1), "minecraft:translucent", "빵 진열장", "Pastry Case", "facility"),
    ("cafe_table", CAFE_TABLE, (1, 1, 1), "", "카페 테이블", "Cafe Table", "facility"),
    ("menu_board", MENU_BOARD, (1, 1, 1), "", "메뉴판", "Menu Board", "facility"),
    ("kitchen_pass", KITCHEN_PASS, (1, 2, 1), "", "주방 배식대", "Kitchen Pass", "facility"),
    ("toy_shelf", TOY_SHELF, (1, 3, 1), "", "장난감 진열대", "Toy Shelf", "facility"),
    ("beauty_shelf", BEAUTY_SHELF, (1, 3, 1), "minecraft:translucent", "화장품 진열대", "Cosmetics Wall", "facility"),
    ("beauty_table", BEAUTY_TABLE, (1, 2, 1), "", "화장품 테이블", "Cosmetics Table", "facility"),
    ("sport_rack", SPORT_RACK, (1, 3, 1), "minecraft:cutout", "스포츠 용품 진열대", "Sports Rack", "facility"),
] + [(f"mall_sign_{k}", store_sign(w, bg, fg, ic), (5, 1, 1), "", f"매장 간판 ({w})", f"Store Sign ({w})", "sign") for k, w, bg, fg, ic in STORES]

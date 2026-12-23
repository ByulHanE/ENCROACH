"""14차 오브젝트 (v4 4단계 공항): 대기석·탑승구 표지 8종·체크인 카운터·보안 검색대(엑스레이·문형 탐지기)·
수하물 견인차·수하물 카트·스텝카·급유차·풍향계·공항 표지석·유도로 표지·활주로 정지 표지.
전부 오리지날 (실제 항공사·공항 상표 없음). 단위 1/16, 정면 = 북쪽(z 작은 쪽)."""
import random
from PIL import ImageDraw
from core import Box, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot
from specs2 import text
from specs8 import tiny, fit, stripe, NOBOT

MATS.update({
    "seat_blue": solid((46, 84, 140), 4, 0.86, 0.03),
    "seat_frame": solid((150, 156, 162), 4, 0.8, 0.02, brushed=True),
    "counter_white": solid((228, 228, 222), 3, 0.88, 0.04),
    "counter_wood": solid((150, 112, 72), 5, 0.86, 0.02),
    "xray_body": solid((196, 198, 194), 3, 0.86, 0.05),
    "belt": solid((34, 34, 36), 2, 0.9, 0.0),
    "tug_white": solid((222, 222, 214), 4, 0.84, 0.08, rust=(120, 90, 60)),
    "tug_orange": solid((222, 118, 30), 5, 0.82, 0.07, rust=(110, 70, 40)),
    "stair_gray": solid((150, 152, 150), 5, 0.82, 0.06, rust=(120, 84, 56)),
    "fuel_red": solid((176, 40, 34), 5, 0.82, 0.07, rust=(90, 50, 36)),
    "tank_white": solid((230, 230, 224), 3, 0.86, 0.06, rust=(140, 110, 80)),
    "sock_orange": solid((236, 110, 30), 4, 0.9, 0.04),
    "sock_white": solid((236, 234, 226), 3, 0.9, 0.04),
    "sign_black": solid((22, 22, 24), 1, 0.95, 0.0),
    "sign_yellow": solid((240, 196, 30), 2, 0.92, 0.0),
    "sign_red": solid((190, 30, 30), 2, 0.92, 0.0),
    "navy": solid((26, 44, 86), 3, 0.9, 0.02),
    "stone_light": solid((214, 210, 200), 4, 0.88, 0.04),
    "case_red": solid((150, 40, 40), 4, 0.86, 0.03), "case_navy": solid((40, 52, 84), 4, 0.86, 0.03),
    "case_green": solid((52, 96, 64), 4, 0.86, 0.03), "case_tan": solid((170, 140, 100), 4, 0.86, 0.03),
})
MATS["win_glass"] = glass_fn((150, 190, 210), 120)
YEL, BLK, WHT = (240, 196, 30, 255), (22, 22, 24, 255), (240, 240, 236, 255)


def wheel(x, z, r=3.2, w=2.6):
    return [Box((x, 0, z - r), (x + w, 2 * r, z + r), "rubber"), Box((x - 0.1, r - 1, z - 1), (x + w + 0.1, r + 1, z + 1), "chrome")]


# ------------------------------------------------------------------ 1. 대기석 (3인)
def _seats():
    bx = [Box((1, 3, 6), (47, 4.4, 9), "seat_frame"),                                             # 가로 들보
          Box((4, 0, 5), (6, 3, 10), "seat_frame"), Box((42, 0, 5), (44, 3, 10), "seat_frame"),   # 다리
          Box((2, 0, 4), (8, 0.6, 11), "seat_frame"), Box((40, 0, 4), (46, 0.6, 11), "seat_frame")]
    for k in range(3):
        x0 = 1.5 + k * 15.3
        bx += [Box((x0, 6, 2), (x0 + 14, 7.6, 12.5), "seat_blue"),                                # 앉는 판
               Box((x0, 7.6, 11), (x0 + 14, 19, 12.6), "seat_blue"),                              # 등받이
               Box((x0 + 1, 4.4, 5), (x0 + 13, 6, 11), "seat_frame")]
    for k in range(4):                                                                         # 팔걸이
        x = 0.8 + k * 15.3
        bx += [Box((x, 10, 3), (x + 1.2, 11, 12), "seat_frame"), Box((x, 6, 5), (x + 1.2, 10, 6), "seat_frame")]
    return bx
SEATS = _seats()


# ------------------------------------------------------------------ 2. 탑승구 표지 (천장에 매달림, 앞뒤 같은 글씨)
def gate_face(label):
    def f(img, w, h, b):
        W, H = w / D, h / D
        rect(img, 0, 0, W, H, BLK)
        rect(img, 1.2, 1.2, 9.5, H - 1.2, YEL)
        text(img, label, 5.35, H / 2, 1, BLK)
        fit(img, "GATE", 15.5, H / 2, 9, H - 3, YEL)
        d = ImageDraw.Draw(img)                                                                    # 화살표
        cx, cy = P(26.5), P(H / 2)
        d.polygon([(cx - P(3), cy - P(1)), (cx + P(0.5), cy - P(1)), (cx + P(0.5), cy - P(2.5)), (cx + P(3.2), cy), (cx + P(0.5), cy + P(2.5)), (cx + P(0.5), cy + P(1)), (cx - P(3), cy + P(1))], fill=YEL)
    return f
def gate_sign(label):
    f = gate_face(label)
    return [Box((0.5, 4, 6), (31.5, 13, 10), "sign_black", decal={"north": f, "south": f}, glow={"north", "south"}),
            Box((6, 13, 7.5), (7, 16, 8.5), "seat_frame"), Box((25, 13, 7.5), (26, 16, 8.5), "seat_frame")]


# ------------------------------------------------------------------ 3. 체크인 카운터 (손님 = 북쪽, 직원 = 남쪽)
def counter_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, H * 0.72, W, H * 0.8, (36, 70, 130, 255))
    rect(img, W * 0.08, H * 0.2, W * 0.32, H * 0.55, (40, 44, 50, 255)); text(img, "12", W * 0.2, H * 0.37, 1, (240, 200, 60, 255))
def checkin_panel(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (30, 50, 96, 255)); fit(img, "CHECK-IN", W / 2, H / 2, W - 2, H - 2, WHT)
def screen_on(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0.5, 0.5, W - 0.5, H - 0.5, (30, 60, 90, 255)); [hline(img, y, (140, 200, 230, 255), 1.2, W - 1.2) for y in (2, 3.5, 5)]
CHECKIN = [Box((0, 0, 5), (32, 16, 15), "counter_white", decal={"north": counter_front}, faces=NOBOT()),
           Box((0, 16, 4), (32, 17.4, 15.6), "counter_wood"),
           Box((2, 0, 0.5), (13, 2, 5), "chrome"), Box((2, 2, 0.5), (13, 2.4, 5), "belt", faces=["up"]),                  # 수하물 저울
           Box((19, 17.4, 11), (29, 25, 12), "black", decal={"south": screen_on}, glow={"south"}), Box((23, 17.4, 12), (25, 20, 13), "dark"),
           Box((6, 17.4, 14.6), (7, 30, 15.4), "seat_frame"), Box((25, 17.4, 14.6), (26, 30, 15.4), "seat_frame"),
           Box((3, 26, 14.4), (29, 32, 15.6), "lightbox", decal={"north": checkin_panel, "south": checkin_panel}, glow={"north", "south"})]


# ------------------------------------------------------------------ 4. 엑스레이 검색대 (짐이 북 → 남으로 지나감)
def strip_curtain(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.15, H * 0.3, W * 0.85, H * 0.78, (20, 20, 22, 255))
    for x in range(int(W * 0.15) + 1, int(W * 0.85), 2): vline(img, x, (70, 70, 74, 255), H * 0.3, H * 0.78)
def xray_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.3, H * 0.2, W * 0.7, H * 0.32, (230, 190, 40, 255)); tiny(img, "X-RAY", W * 0.5, H * 0.26, BLK)
    rect(img, W * 0.1, H * 0.85, W * 0.9, H * 0.9, (60, 60, 64, 255))
SCANNER = [Box((1, 0, 14), (15, 24, 34), "xray_body", decal={"north": strip_curtain, "south": strip_curtain, "east": xray_side, "west": xray_side}),
           Box((0.6, 24, 13.6), (15.4, 25, 34.4), "dark"),
           Box((2, 8, 0), (14, 10.6, 14), "seat_frame"), Box((2.4, 10.6, 0), (13.6, 11, 14), "belt", faces=["up"]),
           Box((2, 8, 34), (14, 10.6, 48), "seat_frame"), Box((2.4, 10.6, 34), (13.6, 11, 48), "belt", faces=["up"])]
for z in (2, 12, 36, 46): SCANNER += [Box((3, 0, z), (4.4, 8, z + 1.4), "seat_frame"), Box((11.6, 0, z), (13, 8, z + 1.4), "seat_frame")]
SCANNER += [Box((4, 11, 3), (10, 15, 9), "case_navy"), Box((5, 11, 38), (12, 13.5, 44), "case_red")]          # 올려 둔 가방


# ------------------------------------------------------------------ 5. 문형 금속 탐지기 (가운데로 지나감)
def det_side(img, w, h, b):
    W, H = w / D, h / D
    for k in range(6): rect(img, W * 0.3, 3 + k * 4.6, W * 0.7, 5 + k * 4.6, (70, 74, 80, 255))
def det_top(img, w, h, b):
    W, H = w / D, h / D
    dot(img, W * 0.3, H / 2, (60, 220, 90, 255), 0.8); dot(img, W * 0.7, H / 2, (230, 50, 40, 255), 0.8)
DETECTOR = [Box((0, 0, 4), (2.6, 34, 12), "xray_body", decal={"east": det_side}), Box((13.4, 0, 4), (16, 34, 12), "xray_body", decal={"west": det_side}),
            Box((0, 34, 4), (16, 39, 12), "xray_body", decal={"north": det_top, "south": det_top}, glow={"north", "south"}),
            Box((0, 0, 3), (3, 1, 13), "dark"), Box((13, 0, 3), (16, 1, 13), "dark")]


# ------------------------------------------------------------------ 6. 수하물 견인차 (앞 = 북)
def tug_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, H * 0.55, W, H * 0.7, (222, 118, 30, 255)); tiny(img, "GSE", W * 0.5, H * 0.35, (60, 60, 60, 255))
def _tug():
    bx = [Box((3, 3, 4), (29, 11, 44), "tug_white", decal={"east": tug_side, "west": tug_side}),
          Box((2, 3, 2), (30, 7, 4), "dark"), Box((2, 3, 44), (30, 7, 46), "dark"),                       # 범퍼
          Box((4, 11, 4), (28, 16, 16), "tug_white"),                                                     # 엔진 덮개
          Box((9, 11, 24), (23, 14, 32), "black"), Box((10, 14, 30), (22, 22, 32.5), "black"),             # 의자
          Box((14, 11, 17), (18, 18, 20), "dark"), Box((11, 18, 16.5), (21, 19, 20.5), "black")]           # 핸들
    for x in (4, 26.6):
        for z in (17, 40): bx.append(Box((x, 11, z), (x + 1.4, 36, z + 1.4), "dark"))
    bx += [Box((3.4, 36, 16.4), (28.6, 37.4, 42), "tug_orange"),
           Box((4, 11.4, 16.4), (28, 30, 17), "win_glass", faces=["north", "south"]),
           Box((13, 3, 46), (19, 5, 49), "dark"), Box((15, 5, 47), (17, 7, 48.6), "chrome")]                  # 견인 고리
    bx += wheel(1, 12, 3.6) + wheel(28.4, 12, 3.6) + wheel(1, 37, 3.6) + wheel(28.4, 37, 3.6)
    bx += [Box((5, 8, 1.6), (9, 10, 2), "lightbox", glow=True), Box((23, 8, 1.6), (27, 10, 2), "lightbox", glow=True),
           Box((14, 37.4, 28), (18, 39.4, 32), "tug_orange", glow=True)]                                # 경광등
    return bx
TUG = _tug()


# ------------------------------------------------------------------ 7. 수하물 카트 (짐 실림)
def _cart(seed=5):
    r = random.Random(seed)
    bx = [Box((2, 5, 2), (30, 7, 46), "seat_frame"), Box((3, 7, 3), (29, 7.6, 45), "dark", faces=["up"])]
    for x in (2, 28.6):
        for z in (2, 23, 44.6): bx.append(Box((x, 7, z), (x + 1.4, 28, z + 1.4), "seat_frame"))
    bx += [Box((2, 28, 2), (30, 29.4, 46), "seat_frame"),
           Box((2, 29.4, 2), (30, 30, 46), "canvas_tan" if "canvas_tan" in MATS else "case_tan", faces=["up", "north", "south", "east", "west"]),
           Box((14, 3, 0), (18, 5, 2), "seat_frame")]                                                     # 견인봉
    cases = ["case_red", "case_navy", "case_green", "case_tan", "black"]
    for row in range(3):
        for col in range(2):
            if r.random() < 0.2: continue
            x0 = 4 + col * 12.5 + r.uniform(-0.5, 0.5); z0 = 4 + row * 13.5
            hh = r.choice([6, 7.5, 9])
            bx.append(Box((x0, 7.6, z0), (x0 + 11, 7.6 + hh, z0 + 12), r.choice(cases)))
            if r.random() < 0.5: bx.append(Box((x0 + 1, 7.6 + hh, z0 + 1), (x0 + 9, 7.6 + hh + 5, z0 + 7), r.choice(cases)))
    bx += wheel(1, 8, 2.6, 2) + wheel(29, 8, 2.6, 2) + wheel(1, 40, 2.6, 2) + wheel(29, 40, 2.6, 2)
    return bx
CART = _cart()


# ------------------------------------------------------------------ 8. 스텝카 (앞 = 북: 운전석 위 발판 → 비행기 문, 계단은 뒤로 내려옴) 높이 4칸 발판
def stair_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.05, H * 0.1, W * 0.95, H * 0.2, (230, 190, 40, 255))
def _airstair():
    bx = [Box((3, 4, 0.8), (29, 26, 24), "tug_white", decal={"east": tug_side, "west": tug_side}),     # 운전석
          Box((4, 15, 0.2), (28, 24, 0.8), "win_glass", faces=["north"]),
          Box((3, 4, 24), (29, 10, 92), "dark"),                                                        # 차대
          Box((2, 2, 0), (30, 4, 1.6), "dark")]
    bx += wheel(1, 12, 4) + wheel(28.4, 12, 4) + wheel(1, 80, 4) + wheel(28.4, 80, 4)
    # 발판 (운전석 위)
    bx += [Box((2, 60, 0), (30, 64, 26), "stair_gray"), Box((2, 64, 0), (3.4, 78, 26), "stair_gray"), Box((28.6, 64, 0), (30, 78, 26), "stair_gray"),
           Box((2, 76.6, 0), (30, 78, 1.4), "stair_gray", decal={"north": stripe})]
    # 계단 (뒤로 내려감): 칸마다 높이 3.5, 깊이 4.2
    n = 15
    for k in range(n):
        y = 60 - (k + 1) * 3.5; z = 26 + k * 4.2
        bx.append(Box((5, y, z), (27, y + 1.2, z + 4.2), "stair_gray"))
    bx += [Box((4, 10, 26), (5.4, 64, 90), "stair_gray", decal={"west": stair_side}), Box((26.6, 10, 26), (28, 64, 90), "stair_gray", decal={"east": stair_side})]
    for k in range(0, n, 3):                                                                         # 난간
        y = 60 - (k + 1) * 3.5; z = 26 + k * 4.2
        bx += [Box((3.6, y + 1.2, z), (5, y + 15, z + 1.2), "stair_gray"), Box((27, y + 1.2, z), (28.4, y + 15, z + 1.2), "stair_gray")]
    for k in range(n - 1):
        y = 60 - (k + 1) * 3.5 + 14; z = 26 + k * 4.2
        bx += [Box((3.6, y, z), (5, y + 1.2, z + 4.4), "stair_gray"), Box((27, y, z), (28.4, y + 1.2, z + 4.4), "stair_gray")]
    for x in (6, 22):                                                                                # 발판 받침
        bx.append(Box((x, 26, 6), (x + 4, 60, 10), "dark"))
    return bx
AIRSTAIR = _airstair()


# ------------------------------------------------------------------ 9. 급유차 (3칸 폭, 8칸 길이)
def tank_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, H * 0.42, W, H * 0.52, (176, 40, 34, 255))
    fit(img, "JET A-1", W * 0.35, H * 0.25, W * 0.4, H * 0.18, (176, 40, 34, 255))
    d = ImageDraw.Draw(img); cx, cy, s = P(W * 0.8), P(H * 0.25), P(H * 0.13)           # 위험 표지 마름모
    d.polygon([(cx, cy - s), (cx + s, cy), (cx, cy + s), (cx - s, cy)], fill=(214, 40, 30, 255)); tiny(img, "3", W * 0.8, H * 0.25, WHT)
    tiny(img, "FLAMMABLE", W * 0.35, H * 0.66, (40, 40, 40, 255))
def _fueler():
    bx = [Box((4, 6, 0.8), (44, 34, 28), "fuel_red", decal={"east": tug_side, "west": tug_side}),
          Box((6, 20, 0.2), (42, 32, 0.8), "win_glass", faces=["north"]),
          Box((4, 6, 28), (44, 12, 124), "dark"), Box((3, 3, 0), (45, 6, 1.6), "dark")]
    # 탱크 (둥근 단면을 상자 세 개로)
    bx += [Box((6, 12, 32), (42, 44, 122), "tank_white", decal={"east": tank_side, "west": tank_side}),
           Box((9, 44, 34), (39, 47, 120), "tank_white"), Box((9, 9.5, 34), (39, 12, 120), "tank_white"),
           Box((3.5, 15, 34), (6, 41, 120), "tank_white"), Box((42, 15, 34), (44.5, 41, 120), "tank_white"),
           Box((7, 12, 122), (41, 43, 125), "chrome"),
           Box((18, 47, 50), (30, 49, 62), "chrome"), Box((18, 47, 90), (30, 49, 102), "chrome"),                 # 맨홀
           Box((4, 47, 40), (5.4, 52, 116), "seat_frame"), Box((42.6, 47, 40), (44, 52, 116), "seat_frame"),     # 난간
           Box((10, 14, 124), (22, 26, 128), "dark"), Box((26, 14, 124), (38, 26, 128), "dark")]                 # 뒤 호스함
    bx += wheel(1, 14, 5, 3) + wheel(44, 14, 5, 3) + wheel(1, 88, 5, 3) + wheel(44, 88, 5, 3) + wheel(1, 104, 5, 3) + wheel(44, 104, 5, 3)
    bx += [Box((18, 34, 10), (30, 36, 16), "tug_orange", glow=True)]
    return bx
FUELER = _fueler()


# ------------------------------------------------------------------ 10. 풍향계 (자루는 남쪽으로 날림)
def _windsock():
    bx = [Box((7, 0, 7), (9, 88, 9), "seat_frame"), Box((5, 0, 5), (11, 2, 11), "dark"),
          Box((6, 86, 6), (10, 88, 10), "seat_frame"), Box((7.4, 88, 7.4), (8.6, 92, 8.6), "sign_red", glow=True)]
    # 자루: 다섯 마디, 갈수록 가늘고 살짝 처짐
    for k in range(5):
        r = 5.2 - k * 0.65; z0 = 10 + k * 7.4; cy = 82 - k * 1.2
        m = "sock_orange" if k % 2 == 0 else "sock_white"
        bx += [Box((8 - r, cy - r, z0), (8 + r, cy + r, z0 + 7.4), m, faces=["north", "south", "east", "west", "up", "down"] if k == 4 else ["east", "west", "up", "down"])]
    bx += [Box((2.2, 76, 9), (13.8, 88, 10.2), "seat_frame", faces=["north", "south"])]                    # 고리
    return bx
WINDSOCK = _windsock()


# ------------------------------------------------------------------ 11. 공항 표지석 (6칸)
def airport_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (26, 44, 86, 255))
    d = ImageDraw.Draw(img)                                                                         # 비행기 그림 (위에서 본 모양, 오른쪽 위로)
    cx, cy, s = P(12), P(H / 2), P(H * 0.36)
    pts = [(0, -1), (0.12, -0.6), (0.12, -0.15), (0.95, 0.25), (0.95, 0.42), (0.12, 0.2), (0.1, 0.72), (0.38, 0.9), (0.38, 1.0), (0, 0.92),
           (-0.38, 1.0), (-0.38, 0.9), (-0.1, 0.72), (-0.12, 0.2), (-0.95, 0.42), (-0.95, 0.25), (-0.12, -0.15), (-0.12, -0.6)]
    import math
    a = math.radians(40)
    d.polygon([(cx + (x * math.cos(a) - y * math.sin(a)) * s, cy + (x * math.sin(a) + y * math.cos(a)) * s) for x, y in pts], fill=WHT)
    fit(img, "AIRPORT", 55, H * 0.36, 60, H * 0.42, WHT)
    fit(img, "DEPARTURES  ARRIVALS", 55, H * 0.75, 62, H * 0.2, (190, 206, 230, 255))
AIRPORT_SIGN = [Box((0, 0, 2), (96, 5, 14), "stone_light", faces=NOBOT()),
                Box((3, 5, 5), (93, 30, 11), "navy", decal={"north": airport_face, "south": airport_face}, glow={"north", "south"}),
                Box((2, 30, 4), (94, 32, 12), "stone_light")]


# ------------------------------------------------------------------ 12·13. 유도로 표지 / 활주로 정지 표지 (낮은 판, 다리 두 개)
def taxi_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W * 0.4, H, BLK); rect(img, 0.6, 0.6, W * 0.4 - 0.6, H - 0.6, None, YEL); text(img, "A", W * 0.2, H / 2, 1, YEL)
    rect(img, W * 0.4, 0, W, H, YEL); text(img, "B", W * 0.58, H / 2, 1, BLK)
    d = ImageDraw.Draw(img); cx, cy = P(W * 0.82), P(H / 2)
    d.polygon([(cx - P(2.4), cy - P(0.7)), (cx, cy - P(0.7)), (cx, cy - P(1.8)), (cx + P(2.4), cy), (cx, cy + P(1.8)), (cx, cy + P(0.7)), (cx - P(2.4), cy + P(0.7))], fill=BLK)
def hold_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (190, 30, 30, 255)); fit(img, "09-27", W / 2, H / 2, W - 3, H - 3, WHT)
def low_sign(face):
    return [Box((0.5, 3, 6), (31.5, 13, 10), "sign_black", decal={"north": face, "south": face}, glow={"north", "south"}),
            Box((4, 0, 7), (6, 3, 9), "seat_frame"), Box((26, 0, 7), (28, 3, 9), "seat_frame")]


GATES = ["A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8"]
ALL14 = [
    ("airport_seats", SEATS, (3, 1, 1), "", "공항 대기석", "Airport Seats", "facility"),
    ("checkin_counter", CHECKIN, (2, 2, 1), "", "체크인 카운터", "Check-in Counter", "facility"),
    ("xray_scanner", SCANNER, (1, 2, 3), "", "엑스레이 검색대", "X-ray Scanner", "facility"),
    ("metal_detector", DETECTOR, (1, 3, 1), "", "문형 금속 탐지기", "Walk-through Detector", "facility"),
    ("baggage_tug", TUG, (2, 3, 3), "minecraft:translucent", "수하물 견인차", "Baggage Tug", "vehicle"),
    ("baggage_cart", CART, (2, 2, 3), "", "수하물 카트", "Baggage Cart", "vehicle"),
    ("airstair_truck", AIRSTAIR, (2, 5, 6), "minecraft:translucent", "스텝카", "Airstair Truck", "vehicle"),
    ("fuel_truck", FUELER, (3, 4, 8), "minecraft:translucent", "급유차", "Fuel Truck", "vehicle"),
    ("windsock", WINDSOCK, (1, 6, 3), "", "풍향계", "Windsock", "street"),
    ("airport_sign", AIRPORT_SIGN, (6, 2, 1), "", "공항 표지석", "Airport Sign", "street"),
    ("taxi_sign", low_sign(taxi_face), (2, 1, 1), "", "유도로 표지", "Taxiway Sign", "street"),
    ("hold_sign", low_sign(hold_face), (2, 1, 1), "", "활주로 정지 표지", "Runway Hold Sign", "street"),
] + [(f"gate_sign_{g.lower()}", gate_sign(g), (2, 1, 1), "", f"탑승구 표지 {g}", f"Gate Sign {g}", "facility") for g in GATES]

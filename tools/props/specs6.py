"""6차 오브젝트 (v3): 지하철역·공항·경기장. 전부 오리지날 디자인 (실제 노선 기호·회사 표지 없음).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 벽에 붙는 물건은 뒤가 z=16."""
import math
from PIL import ImageDraw
from core import Box, octagon, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot, ring
from specs2 import text, sign

MATS.update({
    "metro_green": solid((30, 74, 60), 4, 0.86, 0.04, rust=(100, 80, 50)),
    "stainless": solid((188, 192, 196), 5, 0.78, 0.02, brushed=True),
    "panel_black": solid((18, 20, 24), 1, 0.95, 0.0),
    "led_amber": solid((60, 40, 14), 2, 0.95, 0.0),
    "buffer_red": solid((176, 36, 30), 5, 0.82, 0.05, rust=(90, 50, 30)),
    "seat_blue": solid((40, 86, 150), 5, 0.88, 0.02),
    "seat_red": solid((170, 44, 40), 5, 0.88, 0.02),
    "lens_white": solid((236, 236, 220), 2, 0.95, 0.0),
    "lens_blue": solid((70, 120, 220), 2, 0.95, 0.0),
})
MATS["smoked"] = glass_fn((60, 70, 80), 140)


# ------------------------------------------------------------------ 지하철 입구 기둥 (오리지날: 둥근 등 + 열차 앞모습 그림)
def metro_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (240, 238, 226, 255))
    d = ImageDraw.Draw(img)
    cx, cy = P(W / 2), P(H * 0.5)
    r = P(min(W, H) * 0.44)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(30, 74, 60, 255))
    # 열차 앞모습 (둥근 사각형 + 창 + 전조등 두 개)
    tw, th = r * 0.95, r * 1.1
    d.rounded_rectangle((cx - tw / 2, cy - th / 2, cx + tw / 2, cy + th / 2), radius=P(1.2), fill=(240, 238, 226, 255))
    d.rectangle((cx - tw / 2 + P(0.8), cy - th / 2 + P(0.8), cx + tw / 2 - P(0.8), cy - th / 2 + th * 0.45), fill=(30, 74, 60, 255))
    for sx in (-1, 1): d.ellipse((cx + sx * tw * 0.28 - P(0.6), cy + th * 0.22 - P(0.6), cx + sx * tw * 0.28 + P(0.6), cy + th * 0.22 + P(0.6)), fill=(30, 74, 60, 255))
SUBWAY_SIGN = [Box((6, 0, 6), (10, 1, 10), "metro_green"), Box((7, 1, 7), (9, 34, 9), "metro_green"),
               Box((6, 33, 6), (10, 34.6, 10), "metro_green"),
               Box((2, 34.6, 6.5), (14, 46.6, 9.5), "lens_white", decal={"north": metro_face, "south": metro_face}, glow={"north", "south", "east", "west"}),
               Box((1.6, 46.6, 6), (14.4, 47.4, 10), "metro_green"), Box((1.6, 33.8, 6), (14.4, 34.6, 10), "metro_green")]


# ------------------------------------------------------------------ 개찰구 (삼발이 회전 막대 + 초록 화살표 표시등)
def gate_top(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (190, 194, 198, 255))
    rect(img, W * 0.2, H * 0.15, W * 0.8, H * 0.55, (20, 22, 26, 255))
    d = ImageDraw.Draw(img); cx, cy = P(W * 0.5), P(H * 0.35)
    d.polygon([(cx, cy - P(1.6)), (cx - P(1.4), cy + P(0.6)), (cx + P(1.4), cy + P(0.6))], fill=(60, 220, 110, 255))
    rect(img, W * 0.3, H * 0.7, W * 0.7, H * 0.82, (60, 60, 64, 255))      # 표 넣는 곳
def gate_side(img, w, h, b):
    W, H = w / D, h / D
    hline(img, H * 0.2, (0, 0, 0, 60)); hline(img, H * 0.85, (0, 0, 0, 60))
FARE_GATE = [Box((0, 0, 3), (4, 15, 13), "stainless", decal={"up": gate_top, "east": gate_side, "west": gate_side}),
             Box((0.6, 15, 4), (3.4, 15.6, 12), "panel_black", glow=True),
             Box((4, 9, 7.2), (5.4, 11, 8.8), "dark"),                              # 회전축
             Box((5.4, 9.6, 7.6), (15, 10.4, 8.4), "chrome"),                          # 막대(가로로 막음)
             Box((4.6, 11, 7.6), (5.4, 13.5, 8.4), "chrome"), Box((4.6, 6.5, 7.6), (5.4, 9, 8.4), "chrome"),
             Box((14, 0, 6), (16, 12, 10), "stainless")]                               # 맞은편 가드


# ------------------------------------------------------------------ 승차권 발매기
def tm_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (40, 86, 70, 255))
    rect(img, 2, 3, W - 2, 12, (16, 18, 22, 255))                                      # 화면
    rect(img, 3, 4, W - 3, 6, (60, 140, 200, 255)); text(img, "TICKETS", W / 2, 9, 1, (230, 236, 240, 255))
    for k in range(9): rect(img, 3 + (k % 3) * 3.4, 14 + (k // 3) * 3, 5.4 + (k % 3) * 3.4, 16.2 + (k // 3) * 3, (200, 204, 208, 255))
    rect(img, 4, 25, W - 4, 26.2, (10, 10, 12, 255))                                    # 표 나오는 곳
    rect(img, W - 5, 14, W - 3, 20, (180, 150, 70, 255))                                # 동전 넣는 곳
TICKET_MACHINE = [Box((1, 0, 4), (15, 30, 16), "metro_green", decal={"north": tm_face}),
                  Box((1, 30, 3), (15, 32, 16), "dark"), Box((2, 17, 3), (14, 18, 4), "stainless")]


# ------------------------------------------------------------------ 노선도 (벽, 2×2)
def route_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (238, 238, 232, 255))
    rect(img, 0, 0, W, 4, (30, 74, 60, 255)); text(img, "SYSTEM MAP", W / 2, 2, 1, (240, 240, 230, 255))
    d = ImageDraw.Draw(img)
    cols = [(178, 50, 46), (46, 138, 84), (44, 88, 168), (224, 150, 40)]
    lines = [[(3, 8), (12, 8), (16, 14), (16, 26), (29, 26)], [(16, 6), (16, 14), (24, 18), (29, 18)],
             [(3, 22), (10, 22), (16, 14), (22, 10), (29, 10)], [(6, 29), (6, 22), (16, 26), (22, 30)]]
    for c, pts in zip(cols, lines):
        d.line([(P(x), P(y)) for x, y in pts], fill=c + (255,), width=P(0.9))
        for x, y in pts[::2]: d.ellipse((P(x) - P(0.7), P(y) - P(0.7), P(x) + P(0.7), P(y) + P(0.7)), fill=(255, 255, 255, 255), outline=(30, 30, 30, 255))
    d.ellipse((P(16) - P(1.2), P(14) - P(1.2), P(16) + P(1.2), P(14) + P(1.2)), fill=(255, 255, 255, 255), outline=(20, 20, 20, 255), width=2)
ROUTE_MAP = [Box((0, 2, 15), (32, 30, 16), "white", decal={"north": route_face}, glow={"north"}),
             Box((-0.4, 1.6, 14.6), (32.4, 2, 16), "stainless"), Box((-0.4, 30, 14.6), (32.4, 30.4, 16), "stainless")]


# ------------------------------------------------------------------ 출발 안내 전광판 (천장에 매다는 2칸, 앞뒤 화면)
def board_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (8, 8, 10, 255))
    text(img, "NO SERVICE", W / 2, H * 0.34, 1, (255, 170, 40, 255))
    text(img, "-- : --", W / 2, H * 0.72, 1, (255, 120, 30, 255))
DEPARTURE_BOARD = [Box((1, 3, 6), (31, 11, 10), "led_amber", decal={"north": board_face, "south": board_face}, glow={"north", "south"}),
                   Box((0.5, 2.5, 5.5), (31.5, 3, 10.5), "panel_black"), Box((0.5, 11, 5.5), (31.5, 11.5, 10.5), "panel_black"),
                   Box((5, 11.5, 7.5), (6, 16, 8.5), "steel_dark"), Box((26, 11.5, 7.5), (27, 16, 8.5), "steel_dark")]


# ------------------------------------------------------------------ 선로 끝 차막이 (빨강·흰 줄무늬)
def stripes(img, w, h, b):
    d = ImageDraw.Draw(img)
    for k in range(-8, 20, 4): d.polygon([(P(k), 0), (P(k + 2), 0), (P(k + 2 + h / D), h), (P(k + h / D), h)], fill=(240, 236, 226, 255))
BUFFER_STOP = [Box((1, 0, 10), (15, 2, 16), "steel_dark"),
               Box((2, 2, 12), (4, 12, 14), "buffer_red"), Box((12, 2, 12), (14, 12, 14), "buffer_red"),
               Box((1, 7, 9), (15, 12, 12), "buffer_red", decal={"north": stripes}),
               Box((3, 8.5, 5), (5, 10.5, 9), "dark"), Box((11, 8.5, 5), (13, 10.5, 9), "dark"),
               Box((2.4, 8, 4), (5.6, 11, 5), "steel"), Box((10.4, 8, 4), (13.6, 11, 5), "steel"),
               Box((7, 12, 11), (9, 14, 13), "red_lit", glow=True)]


# ------------------------------------------------------------------ 활주로 등 (바닥에 박힌 매립등)
RUNWAY_LIGHT = [Box((4, 0, 4), (12, 2, 12), "steel_dark"), Box((5, 2, 5), (11, 3, 11), "lens_blue", glow=True)]


# ------------------------------------------------------------------ 경기장 좌석 (계단식 관람석 한 칸)
SEAT_BLUE = [Box((2, 0, 9), (14, 1, 13), "steel_dark"), Box((7, 1, 10), (9, 5, 12), "steel_dark"),
             Box((1.5, 5, 4), (14.5, 6.4, 13), "seat_blue"), Box((1.5, 6.4, 12), (14.5, 13, 13.6), "seat_blue")]


# ------------------------------------------------------------------ 전력 제어반 (벽: 차단기 손잡이 + 빨간 'POWER' 표시등) — 눌러서 노선 선로 전원 복구
def panel_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (96, 104, 112, 255)); rect(img, 0.6, 0.6, W - 0.6, H - 0.6, None, (60, 64, 70, 255))
    rect(img, 1.6, 1.0, W - 1.6, 4.6, (230, 196, 40, 255))
    d = ImageDraw.Draw(img); cx = P(W / 2)
    d.polygon([(cx + P(0.6), P(1.3)), (cx - P(1.4), P(3.0)), (cx - P(0.1), P(3.0)), (cx - P(0.7), P(4.3)), (cx + P(1.4), P(2.4)), (cx + P(0.1), P(2.4))], fill=(30, 30, 30, 255))
    for k in range(4):
        rect(img, 2 + k * 2.6, 6, 3.6 + k * 2.6, 10, (34, 36, 40, 255)); rect(img, 2.3 + k * 2.6, 6.4 + (k % 2) * 2, 3.3 + k * 2.6, 7.6 + (k % 2) * 2, (220, 220, 214, 255))
    dot(img, W * 0.3, 12.6, (230, 40, 30, 255), 2); dot(img, W * 0.7, 12.6, (60, 200, 90, 255), 2)
SUBWAY_PANEL = [Box((2, 1, 11), (14, 15, 16), "steel", decal={"north": panel_face}),
                Box((6.5, 6, 10), (9.5, 9, 11), "red"), Box((7.4, 9, 10.2), (8.6, 12, 10.8), "dark"),
                Box((3, 15, 13), (5, 16, 16), "steel_dark"), Box((11, 15, 13), (13, 16, 16), "steel_dark")]


# ------------------------------------------------------------------ 터널 입구 글자판 (콘크리트 위 검은 글자)
TUNNEL_SIGN = sign("TUNNEL", (206, 204, 196), (36, 38, 40))

# ------------------------------------------------------------------ 바닐라 상자 대신 (v3): 나무 트렁크 · 군용 보급 상자
MATS.update({
    "trunk_wood": solid((122, 86, 54), 8, 0.84, 0.05),
    "trunk_band": solid((64, 62, 60), 3, 0.8, 0.04, rust=(110, 70, 40)),
    "crate_olive": solid((84, 92, 58), 6, 0.82, 0.06, rust=(110, 80, 50)),
})
def planks(img, w, h, b):
    for k in range(1, int(h / D)): hline(img, k * 3.2, (0, 0, 0, 55))
def stencil(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.18, H * 0.3, W * 0.82, H * 0.7, None, (220, 214, 180, 255))
    text(img, "SUP", W / 2, H / 2, 1, (220, 214, 180, 255))
STORAGE_TRUNK = [Box((1, 0, 3), (15, 9, 13), "trunk_wood", decal={"north": planks, "south": planks, "east": planks, "west": planks}),
                 Box((0.6, 9, 2.6), (15.4, 11.5, 13.4), "trunk_wood"),
                 Box((0.5, 0, 2.5), (1.5, 11.6, 3.5), "trunk_band"), Box((14.5, 0, 2.5), (15.5, 11.6, 3.5), "trunk_band"),
                 Box((0.5, 0, 12.5), (1.5, 11.6, 13.5), "trunk_band"), Box((14.5, 0, 12.5), (15.5, 11.6, 13.5), "trunk_band"),
                 Box((4, 4.5, 2.4), (5, 11.6, 3), "trunk_band"), Box((11, 4.5, 2.4), (12, 11.6, 3), "trunk_band"),
                 Box((7, 7.5, 2.2), (9, 10, 3), "brass" if "brass" in MATS else "copper")]
SUPPLY_CRATE = [Box((1, 0, 1), (15, 12, 15), "crate_olive", decal={"north": stencil, "south": stencil}),
                Box((0.6, 12, 0.6), (15.4, 13.2, 15.4), "crate_olive"),
                Box((0.4, 1, 0.4), (15.6, 2.4, 15.6), "trunk_band"), Box((0.4, 9, 0.4), (15.6, 10.4, 15.6), "trunk_band"),
                Box((6, 13.2, 3), (10, 14, 4), "trunk_band"), Box((6, 13.2, 12), (10, 14, 13), "trunk_band")]

ALL6 = [
    ("storage_trunk", STORAGE_TRUNK, (1, 1, 1), "", "나무 수납 트렁크", "Storage Trunk", "facility"),
    ("supply_crate", SUPPLY_CRATE, (1, 1, 1), "", "보급 상자", "Supply Crate", "facility"),
    ("tunnel_sign", TUNNEL_SIGN, (3, 1, 1), "", "터널 입구 글자판", "Tunnel Portal Lettering", "sign"),
    ("subway_panel", SUBWAY_PANEL, (1, 1, 1), "", "지하철 전력 제어반", "Subway Power Panel", "facility"),
    ("subway_sign", SUBWAY_SIGN, (1, 3, 1), "", "지하철 입구 표지", "Subway Entrance Post", "street"),
    ("fare_gate", FARE_GATE, (1, 1, 1), "", "개찰구", "Fare Gate", "facility"),
    ("ticket_machine", TICKET_MACHINE, (1, 2, 1), "", "승차권 발매기", "Ticket Machine", "facility"),
    ("route_map", ROUTE_MAP, (2, 2, 1), "", "지하철 노선도", "Subway Route Map", "facility"),
    ("departure_board", DEPARTURE_BOARD, (2, 1, 1), "", "출발 안내 전광판", "Departure Board", "facility"),
    ("buffer_stop", BUFFER_STOP, (1, 1, 1), "", "선로 차막이", "Buffer Stop", "street"),
    ("runway_light", RUNWAY_LIGHT, (1, 1, 1), "", "활주로 매립등", "Runway Light", "street"),
    ("stadium_seat", SEAT_BLUE, (1, 1, 1), "", "경기장 좌석", "Stadium Seat", "facility"),
]

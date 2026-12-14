"""3차 오브젝트: 고속도로·항구·쇼핑몰 (전부 오리지날 디자인, 실제 상표·도로 표지 디자인 없음).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽)."""
import math
from PIL import ImageDraw
from core import Box, octagon, D, MATS, solid
from specs import P, rect, hline, vline, dot, ring
from specs2 import text, sign

MATS.update({
    "sign_green": solid((26, 92, 58), 4, 0.88, 0.05, rust=(100, 80, 50)),
    "galv": solid((150, 156, 158), 6, 0.84, 0.05, rust=(120, 84, 50)),
    "plastic_w": solid((226, 222, 214), 4, 0.9, 0.05),
    "tile_mall": solid((200, 196, 186), 5, 0.88, 0.06),
})
for i, c in enumerate([(170, 40, 50), (40, 70, 120), (210, 190, 140), (60, 110, 80), (30, 30, 34), (200, 120, 60)]):
    MATS[f"cloth{i}"] = solid(c, 12, 0.8, 0.02)


# ------------------------------------------------------------------ 고속도로
def evac_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (26, 92, 58, 255)); rect(img, 0.7, 0.7, W - 0.7, H - 0.7, None, (236, 240, 236, 255))
    text(img, "EVAC", W * 0.64, H * 0.24, 2, (240, 244, 240, 255))
    text(img, "ROUTE", W * 0.64, H * 0.52, 2, (240, 244, 240, 255))
    d = ImageDraw.Draw(img)                              # 오른쪽 위 화살표
    cx, cy = P(W * 0.8), P(H * 0.8)
    d.line((cx - P(3.5), cy + P(3), cx + P(2), cy - P(2)), fill=(240, 244, 240, 255), width=P(1.2))
    d.polygon([(cx + P(3.4), cy - P(3.4)), (cx - P(0.6), cy - P(2.8)), (cx + P(2.8), cy + P(0.6))], fill=(240, 244, 240, 255))
    # 원형 표지(육각 방패, 가상 노선 번호)
    hx, hy, r = P(W * 0.2), P(H * 0.45), P(6.5)
    d.polygon([(hx + r * math.cos(math.radians(30 + 60 * k)), hy + r * math.sin(math.radians(30 + 60 * k))) for k in range(6)], fill=(236, 240, 236, 255))
    text(img, "7", W * 0.2, H * 0.45, 2, (26, 92, 58, 255))
HIGHWAY_SIGN = [Box((x, 0, 9), (x + 2, 46, 11), "galv") for x in (5, 41)] + [
    Box((0, 18, 7), (48, 46, 9), "sign_green", decal={"north": evac_face}),
    Box((2, 22, 9), (46, 23, 9.6), "galv"), Box((2, 40, 9), (46, 41, 9.6), "galv"),
]
def shield(img, w, h, b):
    W, H = w / D, h / D
    d = ImageDraw.Draw(img)
    rect(img, 0, 0, W, H, (230, 230, 226, 255))
    cx, cy, r = P(W / 2), P(H / 2), P(min(W, H) / 2 - 0.6)
    d.polygon([(cx + r * math.cos(math.radians(60 * k)), cy + r * math.sin(math.radians(60 * k)) * 0.9) for k in range(6)], fill=(36, 58, 110, 255))
    text(img, "CN", W / 2, H / 2 - 2.2, 1, (240, 240, 240, 255))
    text(img, "7", W / 2, H / 2 + 2.2, 2, (240, 240, 240, 255))
ROUTE_MARKER = [Box((7.2, 0, 8.6), (8.8, 30, 10), "galv"), Box((2, 17, 7), (14, 30, 8.6), "white", decal={"north": shield})]
def wbeam(img, w, h, b):
    hline(img, h / D * 0.5, (110, 114, 116, 255)); hline(img, h / D * 0.5 - 0.5, (180, 186, 188, 255))
GUARDRAIL = [Box((7, 0, 9), (9, 10, 11), "galv"), Box((0, 5.5, 7.4), (16, 9.5, 9), "galv", decal={"north": wbeam, "south": wbeam}),
             Box((7, 6, 9), (9, 9, 9.6), "galv")]


# ------------------------------------------------------------------ 항구
BOLLARD = octagon(8, 8, 5, 0, 3, "paint_black") + octagon(8, 8, 3, 3, 9, "paint_black") + octagon(8, 8, 4.4, 9, 11, "paint_black")
def ring_face(img, w, h, b):
    W, H = w / D, h / D
    for k in range(8):
        a0 = k * 45
        d = ImageDraw.Draw(img)
        d.pieslice((P(W / 2 - 6), P(H / 2 - 6), P(W / 2 + 6), P(H / 2 + 6)), a0, a0 + 45, fill=(236, 100, 30, 255) if k % 2 == 0 else (236, 236, 230, 255))
    d.ellipse((P(W / 2 - 3.4), P(H / 2 - 3.4), P(W / 2 + 3.4), P(H / 2 + 3.4)), fill=(0, 0, 0, 0))
LIFE_RING = [Box((1.5, 2, 14), (14.5, 15, 15.6), "orange", decal={"north": ring_face, "south": ring_face}, order=5),
             Box((7, 13, 15.6), (9, 15, 16), "steel_dark")]


# ------------------------------------------------------------------ 쇼핑몰
# 에스컬레이터: 폭 2, 높이 7, 길이 9칸. 정면(북) 아래 승강장 → 남쪽으로 6칸 오름. 디딤판 1칸에 두 단(0.43칸씩) → 걸어서 오르내림.
def grooves(img, w, h, b):
    for k in range(0, int(w / D), 2): vline(img, k + 0.5, (40, 42, 46, 255))
def comb(img, w, h, b):
    rect(img, 0, 0, w / D, 1.4, (214, 180, 40, 255)); grooves(img, w, h, b)
ESCALATOR = []
RISE = 96.0 / 14
ESCALATOR += [Box((0, 0, 0), (32, 1, 16), "steel", decal={"up": comb}),                                   # 아래 승강장
              Box((0, 92, 128), (32, 96, 144), "steel", decal={"up": comb})]                              # 위 승강장 (윗층 바닥 높이)
for n in range(14):
    yt = RISE * (n + 1); z0 = 16 + 8 * n; z1 = z0 + 8
    ESCALATOR += [
        Box((3, yt - 1.6, z0), (29, yt, z1), "steel_dark", decal={"up": grooves}),                      # 디딤판
        Box((3, max(0, yt - 14), z0), (29, yt - 1.6, z1), "steel_dark"),                                 # 밑판
        Box((0, max(0, yt - 16), z0), (3, yt + 2, z1), "steel"), Box((29, max(0, yt - 16), z0), (32, yt + 2, z1), "steel"),   # 옆 판
        Box((1, yt + 2, z0), (2, yt + 15, z1), "glass", order=9), Box((30, yt + 2, z0), (31, yt + 15, z1), "glass", order=9),  # 유리 난간
        Box((0.4, yt + 15, z0), (2.6, yt + 16.6, z1), "rubber"), Box((29.4, yt + 15, z0), (31.6, yt + 16.6, z1), "rubber"),    # 손잡이
    ]
for x in (0, 29):
    ESCALATOR += [Box((x, 1, 0), (x + 3, 4, 16), "steel"), Box((x + 0.4, 15, 4), (x + 2.6, 16.6, 16), "rubber"),
                  Box((x + 1, 4, 6), (x + 2, 15, 16), "glass", order=9),
                  Box((x, 96, 128), (x + 3, 98, 140), "steel"), Box((x + 0.4, 110, 128), (x + 2.6, 111.6, 138), "rubber"),
                  Box((x + 1, 98, 128), (x + 2, 110, 136), "glass", order=9)]

def mannequin_shirt(img, w, h, b): hline(img, h / D * 0.3, (0, 0, 0, 60))
MANNEQUIN = octagon(8, 8, 4.5, 0, 1, "steel_dark") + [Box((7.4, 1, 7.4), (8.6, 12, 8.6), "chrome"),
             Box((5, 12, 6.4), (11, 15, 9.6), "plastic_w"), Box((4.4, 15, 6), (11.6, 24, 10), "cloth1", decal={"north": mannequin_shirt}),
             Box((3, 22, 6.6), (13, 25, 9.4), "cloth1"), Box((2.6, 13, 7), (4, 22, 9), "plastic_w"), Box((12, 13, 7), (13.4, 22, 9), "plastic_w"),
             Box((7.2, 25, 7.2), (8.8, 26.5, 8.8), "plastic_w"), Box((6, 26.5, 6), (10, 31, 10), "plastic_w")]
CLOTHES_RACK = [Box((1, 0, 7), (2.4, 15, 9), "chrome"), Box((29.6, 0, 7), (31, 15, 9), "chrome"), Box((1, 14, 7.4), (31, 15, 8.6), "chrome"),
                Box((0, 0, 4), (3.4, 0.8, 12), "chrome"), Box((28.6, 0, 4), (32, 0.8, 12), "chrome")] + \
               [Box((3.5 + k * 2.6, 3 + (k * 7) % 4, 4.5), (5.7 + k * 2.6, 14, 11.5), f"cloth{(k * 5) % 6}") for k in range(10)]
FOOD_TABLE = octagon(8, 8, 5, 10, 11, "plastic_w") + [Box((7.2, 0, 7.2), (8.8, 10, 8.8), "chrome"), Box((5, 0, 5), (11, 0.6, 11), "chrome")] + \
    [Box((x, 0, 6.5), (x + 3, 6, 9.5), "chrome") for x in (0.5, 12.5)] + [Box((x - 0.5, 6, 6), (x + 3.5, 7, 10), "red") for x in (0.5, 12.5)]
def awning(img, w, h, b):
    for k in range(0, int(w / D), 4): rect(img, k, 0, k + 2, h / D, (240, 236, 226, 255))
KIOSK = [Box((2, 0, 4), (30, 14, 28), "wood"), Box((1, 14, 3), (31, 15.4, 29), "beige"),
         Box((2, 15.4, 4), (3.4, 30, 5.4), "steel_dark"), Box((28.6, 15.4, 4), (30, 30, 5.4), "steel_dark"),
         Box((2, 15.4, 26.6), (3.4, 30, 28), "steel_dark"), Box((28.6, 15.4, 26.6), (30, 30, 28), "steel_dark"),
         Box((0, 30, 2), (32, 32, 30), "paint_red", decal={"up": awning, "north": awning, "south": awning}),
         Box((5, 15.4, 8), (13, 19, 14), "glass", order=9), Box((19, 15.4, 8), (27, 18, 14), "goods3"),
         Box((4, 15.4, 18), (28, 16.4, 24), "goods6")]
def dir_map(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (24, 30, 40, 255))
    text(img, "MAP", W / 2, 3.5, 1, (240, 220, 150, 255))
    for k, c in enumerate([(200, 90, 70), (80, 140, 200), (120, 180, 100), (220, 190, 90)]):
        rect(img, 1.2 + (k % 2) * (W / 2 - 1), 6 + (k // 2) * 7, W / 2 - 0.6 + (k % 2) * (W / 2 - 1), 12 + (k // 2) * 7, c + (255,))
    dot(img, W / 2, 13, (255, 60, 50, 255), 1)
DIRECTORY = [Box((3, 0, 6), (13, 2, 10), "steel_dark"), Box((3.5, 2, 6.5), (12.5, 30, 9.5), "steel_dark", decal={"north": dir_map, "south": dir_map}, glow={"north", "south"})]
CART = [Box((2, 6, 1), (14, 7, 15), "chrome"), Box((2, 7, 1), (2.6, 14, 15), "chrome"), Box((13.4, 7, 1), (14, 14, 15), "chrome"),
        Box((2, 7, 1), (14, 14, 1.6), "chrome"), Box((2, 7, 14.4), (14, 14, 15), "chrome"), Box((3, 14, 14.4), (13, 15.4, 15.6), "red")] + \
       [Box((x, 0, z), (x + 1.4, 2.4, z + 2.4), "tire") for x in (2.5, 12.1) for z in (1.5, 12.5)] + \
       [Box((x, 2.4, z), (x + 1, 6, z + 1), "chrome") for x in (2.7, 12.3) for z in (2, 13)]
SIGNS3 = {"mall_sign": sign("PLAZA MALL", (64, 40, 96), (250, 220, 140))}

ALL3 = [
    ("highway_sign", HIGHWAY_SIGN, (3, 3, 1), "", "고속도로 대피로 표지판", "Evacuation Route Sign", "street"),
    ("route_marker", ROUTE_MARKER, (1, 2, 1), "", "도로 번호 표지", "Route Marker", "street"),
    ("guardrail", GUARDRAIL, (1, 1, 1), "", "가드레일", "Guardrail", "street"),
    ("mooring_bollard", BOLLARD, (1, 1, 1), "", "계류 기둥", "Mooring Bollard", "street"),
    ("life_ring", LIFE_RING, (1, 1, 1), "", "구명 튜브", "Life Ring", "street"),
    ("escalator", ESCALATOR, (2, 7, 9), "minecraft:translucent", "에스컬레이터", "Escalator", "facility"),
    ("mannequin", MANNEQUIN, (1, 2, 1), "", "마네킹", "Mannequin", "facility"),
    ("clothes_rack", CLOTHES_RACK, (2, 1, 1), "", "옷걸이 진열대", "Clothes Rack", "facility"),
    ("food_court_table", FOOD_TABLE, (1, 1, 1), "", "푸드코트 테이블", "Food Court Table", "facility"),
    ("mall_kiosk", KIOSK, (2, 2, 2), "minecraft:translucent", "쇼핑몰 매대", "Mall Kiosk", "facility"),
    ("mall_directory", DIRECTORY, (1, 2, 1), "", "층별 안내판", "Mall Directory", "facility"),
    ("shopping_cart", CART, (1, 1, 1), "", "쇼핑 카트", "Shopping Cart", "facility"),
    ("mall_sign", SIGNS3["mall_sign"], (3, 1, 1), "", "쇼핑몰 간판", "Mall Sign", "sign"),
]

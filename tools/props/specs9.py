"""9차 오브젝트 (v3 항구): 해상 컨테이너(3×3×6, 색은 블록 색 처리기로 칸마다 다르게 — 텍스처 하나), 야적장 조명탑(받침·기둥·투광등 머리).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽) = 컨테이너 문 쪽."""
import random
from PIL import ImageDraw
from core import Box, D, MATS, solid
from specs import P, rect, hline, vline, dot
from specs8 import tiny, fit

MATS.update({
    "cont_paint": solid((232, 232, 230), 6, 0.84, 0.05),        # 회색 칠 (색 처리기로 곱해서 빨강·파랑…)
    "cont_steel": solid((70, 72, 74), 4, 0.82, 0.04, brushed=True),
    "galv": solid((168, 172, 170), 5, 0.8, 0.04, brushed=True),
    "lamp_lens": solid((255, 250, 228), 1, 0.95, 0.0),
})


# ================================================================== 해상 컨테이너
def ribs_side(img, w, h, b):
    """옆면: 세로 골(주름) — 밝은 줄·어두운 줄 번갈아, 아래쪽 녹물·때"""
    W, H = w / D, h / D
    r = random.Random(int(W * 7 + H))
    for x in range(0, int(W)):
        if x % 3 == 0: vline(img, x + 0.5, (0, 0, 0, 46))
        elif x % 3 == 1: vline(img, x + 0.5, (255, 255, 255, 30))
    for k in range(int(W / 6)):                                                # 녹물 줄
        x = r.uniform(1, W - 1); L = r.uniform(H * 0.15, H * 0.6)
        rect(img, x, H - L, x + 0.5, H, (90, 50, 30, r.randint(20, 60)))
    rect(img, 0, H * 0.82, W, H, (60, 50, 40, 50))
def ribs_top(img, w, h, b):
    W, H = w / D, h / D
    for y in range(0, int(H)):
        if y % 4 == 0: hline(img, y + 0.5, (0, 0, 0, 40))
    r = random.Random(3)
    for k in range(10): dot(img, r.uniform(2, W - 2), r.uniform(2, H - 2), (70, 60, 50, 60), r.uniform(1, 3))
def door_end(img, w, h, b):
    """문 쪽 끝: 두 짝 문, 짝마다 세로 골 4줄, 식별 번호(지어낸 코드)·무게 표"""
    W, H = w / D, h / D
    vline(img, W / 2, (0, 0, 0, 120), 0, H)
    for x in range(0, int(W)):
        if x % 5 in (1, 2): vline(img, x + 0.5, (0, 0, 0, 34), H * 0.08, H * 0.92)
    rect(img, W * 0.56, H * 0.08, W * 0.94, H * 0.24, (0, 0, 0, 40))
    tiny(img, "ZQTU", W * 0.75, H * 0.12, (250, 250, 250, 255))
    tiny(img, "204517", W * 0.75, H * 0.19, (250, 250, 250, 255))
    tiny(img, "45G1", W * 0.25, H * 0.15, (250, 250, 250, 255))
    rect(img, W * 0.08, H * 0.72, W * 0.42, H * 0.86, (0, 0, 0, 40))
    tiny(img, "30480", W * 0.25, H * 0.79, (250, 250, 250, 220))
    rect(img, 0, H * 0.9, W, H, (60, 50, 40, 60))
def back_end(img, w, h, b):
    W, H = w / D, h / D
    for x in range(0, int(W)):
        if x % 3 == 0: vline(img, x + 0.5, (0, 0, 0, 40))
    rect(img, 0, H * 0.85, W, H, (60, 50, 40, 50))

def _container():
    L = 96
    bx = [Box((1, 2.5, 1.2), (47, 45.5, L - 1), "cont_paint", tint=True,
              decal={"east": ribs_side, "west": ribs_side, "up": ribs_top, "north": door_end, "south": back_end}, faces=["north", "south", "east", "west", "up"])]
    # 바닥 틀·윗 틀·모서리 기둥 (칠한 강철, 조금 더 어둡게 = 칠 + 때)
    bx += [Box((0, 0, 0), (48, 2.5, L), "cont_steel", faces=["north", "south", "east", "west"]),
           Box((0, 45.5, 0), (48, 47, 3), "cont_paint", tint=True), Box((0, 45.5, L - 3), (48, 47, L), "cont_paint", tint=True),
           Box((0, 45.5, 0), (2, 47, L), "cont_paint", tint=True), Box((46, 45.5, 0), (48, 47, L), "cont_paint", tint=True)]
    for x0 in (0, 45):
        for z0 in (0, L - 3):
            bx.append(Box((x0, 2.5, z0), (x0 + 3, 45.5, z0 + 3), "cont_paint", tint=True))         # 모서리 기둥
            for y0 in (0, 44):
                bx.append(Box((x0 - 0.1, y0, z0 - 0.1), (x0 + 3.1, y0 + 3, z0 + 3.1), "cont_steel"))   # 모서리 쇠붙이 (쌓을 때 맞물림)
    # 문 잠금 막대 4개 + 손잡이 + 경첩
    for xx in (6, 17, 30, 41):
        bx += [Box((xx, 4, 0.2), (xx + 1.2, 44, 1.2), "galv"),
               Box((xx - 0.6, 4, 0.0), (xx + 1.8, 6, 1.2), "galv"), Box((xx - 0.6, 42, 0.0), (xx + 1.8, 44, 1.2), "galv"),
               Box((xx + 1.2, 18, -0.4), (xx + 4.2, 19.2, 0.6), "galv")]
    for xx in (2.6, 44.2):
        for yy in (8, 20, 32, 40):
            bx.append(Box((xx, yy, 0.4), (xx + 1.2, yy + 2, 1.2), "cont_steel"))
    # 바닥 지게차 구멍
    for zz in (34, 54):
        bx.append(Box((3, 0.6, zz), (45, 2.0, zz + 8), "black", faces=["east", "west"]))
    return bx
SHIPPING_CONTAINER = _container()


# ================================================================== 야적장 조명탑 (받침 + 기둥 칸 반복 + 투광등 머리)
def hatch(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.25, H * 0.15, W * 0.75, H * 0.85, None, (40, 42, 44, 255)); dot(img, W * 0.65, H * 0.5, (40, 42, 44, 255), 0.6)
MAST_BASE = [Box((1, 0, 1), (15, 4, 15), "concrete", faces=["north", "south", "east", "west", "up"]),
             Box((3, 4, 3), (13, 5, 13), "galv"),
             Box((5, 5, 5), (11, 16, 11), "galv", decal={"north": hatch})] + \
            [Box((x, 4, z), (x + 1.4, 5.6, z + 1.4), "cont_steel") for x in (3.4, 11.2) for z in (3.4, 11.2)]
MAST_POLE = [Box((5.5, 0, 5.5), (10.5, 16, 10.5), "galv"),
             Box((7, 0, 10.5), (7.6, 16, 12.6), "cont_steel"), Box((8.4, 0, 10.5), (9, 16, 12.6), "cont_steel"),     # 사다리
             Box((7, 2, 11.8), (9, 2.6, 12.6), "cont_steel"), Box((7, 6, 11.8), (9, 6.6, 12.6), "cont_steel"),
             Box((7, 10, 11.8), (9, 10.6, 12.6), "cont_steel"), Box((7, 14, 11.8), (9, 14.6, 12.6), "cont_steel")]
def _head():
    """3×2×3: 기둥 꼭대기 + 원형 작업대(난간) + 투광등 8개 (아래로 기울임, 렌즈 발광)"""
    bx = [Box((21.5, 0, 21.5), (26.5, 10, 26.5), "galv"),
          Box((8, 10, 8), (40, 11.5, 40), "cont_steel", faces=["up", "down", "north", "south", "east", "west"]),
          Box((8, 11.5, 8), (40, 12, 9), "galv"), Box((8, 11.5, 39), (40, 12, 40), "galv"),
          Box((8, 11.5, 8), (9, 12, 40), "galv"), Box((39, 11.5, 8), (40, 12, 40), "galv"),
          Box((8, 17, 8), (40, 17.8, 9), "galv"), Box((8, 17, 39), (40, 17.8, 40), "galv"),
          Box((8, 17, 8), (9, 17.8, 40), "galv"), Box((39, 17, 8), (40, 17.8, 40), "galv")]
    for x in (8, 39):
        for z in (8, 39): bx.append(Box((x, 12, z), (x + 1, 17, z + 1), "galv"))
    bx += [Box((10, 22, 22), (38, 24, 26), "galv"), Box((22, 22, 10), (26, 24, 38), "galv"), Box((22.5, 12, 22.5), (25.5, 22, 25.5), "galv")]
    # 네모 테 들보 (등을 얹음)
    bx += [Box((10, 22, 10), (38, 24, 12), "galv"), Box((10, 22, 36), (38, 24, 38), "galv"), Box((10, 22, 10), (12, 24, 38), "galv"), Box((36, 22, 10), (38, 24, 38), "galv")]
    # 투광등 8개: 테 네 변에 둘씩, 바깥을 보고 렌즈가 아래로 살짝 (앞면 발광)
    for c in (17, 31):
        bx += [Box((c - 3, 24, 9), (c + 3, 29, 13), "cont_steel"), Box((c - 2.5, 24.4, 8.6), (c + 2.5, 28.6, 9), "lamp_lens", glow=True),
               Box((c - 3, 24, 35), (c + 3, 29, 39), "cont_steel"), Box((c - 2.5, 24.4, 39), (c + 2.5, 28.6, 39.4), "lamp_lens", glow=True),
               Box((9, 24, c - 3), (13, 29, c + 3), "cont_steel"), Box((8.6, 24.4, c - 2.5), (9, 28.6, c + 2.5), "lamp_lens", glow=True),
               Box((35, 24, c - 3), (39, 29, c + 3), "cont_steel"), Box((39, 24.4, c - 2.5), (39.4, 28.6, c + 2.5), "lamp_lens", glow=True)]
        bx += [Box((c - 3.5, 29, 8.5), (c + 3.5, 29.6, 13.5), "cont_steel"), Box((c - 3.5, 29, 34.5), (c + 3.5, 29.6, 39.5), "cont_steel"),
               Box((8.5, 29, c - 3.5), (13.5, 29.6, c + 3.5), "cont_steel"), Box((34.5, 29, c - 3.5), (39.5, 29.6, c + 3.5), "cont_steel")]   # 차양
    return bx
MAST_HEAD = _head()


ALL9 = [
    ("shipping_container", SHIPPING_CONTAINER, (3, 3, 6), "", "해상 컨테이너", "Shipping Container", "facility"),
    ("mast_base", MAST_BASE, (1, 1, 1), "", "조명탑 받침", "Light Mast Base", "facility"),
    ("mast_pole", MAST_POLE, (1, 1, 1), "", "조명탑 기둥", "Light Mast Pole", "facility"),
    ("mast_head", MAST_HEAD, (3, 2, 3), "", "조명탑 투광등", "Light Mast Head", "facility"),
]

"""10차 오브젝트 (v3 공장·물류창고): 팔레트(상자 포장)·빈 팔레트 더미·팔레트 랙(2×4)·지게차·작업대(공구판)·제어반·안전 난간·핸드카.
전부 오리지날 (상표 없음). 단위 1/16, 정면 = 북쪽."""
import random
from PIL import ImageDraw
from core import Box, D, MATS, solid
from specs import P, rect, hline, vline, dot
from specs8 import tiny, fit, stripe, NOBOT

MATS.update({
    "pallet_wood": solid((170, 132, 86), 9, 0.86, 0.02),
    "carton": solid((178, 140, 96), 7, 0.88, 0.02),
    "wrap": solid((220, 226, 230), 3, 0.9, 0.0),
    "rack_blue": solid((40, 80, 150), 4, 0.84, 0.05),
    "rack_orange": solid((220, 110, 30), 4, 0.84, 0.05),
    "fork_yellow": solid((232, 176, 30), 4, 0.84, 0.06),
    "panel_gray": solid((190, 194, 190), 4, 0.86, 0.04),
    "pegboard": solid((150, 120, 84), 6, 0.86, 0.01),
})


def carton_side(img, w, h, b):
    W, H = w / D, h / D
    hline(img, H * 0.5, (120, 90, 60, 160)); vline(img, W * 0.5, (190, 160, 120, 150))
    rect(img, W * 0.1, H * 0.12, W * 0.4, H * 0.3, (240, 236, 226, 255)); hline(img, H * 0.2, (60, 60, 60, 255), W * 0.14, W * 0.36)
    dot(img, W * 0.8, H * 0.8, (40, 40, 40, 200), 0.6)
def wrap_side(img, w, h, b):
    W, H = w / D, h / D
    r = random.Random(int(W * 13 + H))
    for k in range(5): hline(img, r.uniform(0, H), (255, 255, 255, 60))
def pallet(y=0, x0=0.5, x1=15.5, z0=0.5, z1=15.5):
    out = [Box((x0, y + 2.6, z0), (x1, y + 3.4, z1), "pallet_wood", faces=["up", "north", "south", "east", "west"])]
    for zz in (z0, (z0 + z1) / 2 - 1.2, z1 - 2.4):
        out.append(Box((x0, y + 0.8, zz), (x1, y + 2.6, zz + 2.4), "pallet_wood", faces=["north", "south", "east", "west"]))
    out.append(Box((x0, y, z0), (x1, y + 0.8, z1), "pallet_wood", faces=["north", "south", "east", "west", "up"]))
    return out
def cartons(y, x0, x1, z0, z1, layers, seed):
    r = random.Random(seed); out = []
    xs = [x0, (x0 + x1) / 2, x1]; zs = [z0, (z0 + z1) / 2, z1]
    for L in range(layers):
        for i in range(2):
            for k in range(2):
                if L == layers - 1 and r.random() < 0.25: continue
                out.append(Box((xs[i] + 0.15, y + L * 4.2, zs[k] + 0.15), (xs[i + 1] - 0.15, y + L * 4.2 + 4.0, zs[k + 1] - 0.15), "carton",
                               decal={"north": carton_side, "south": carton_side, "east": carton_side, "west": carton_side}))
    return out
PALLET_BOXES = pallet() + cartons(3.4, 1, 15, 1, 15, 3, 11) + \
               [Box((0.9, 3.4, 0.9), (15.1, 15.6, 15.1), "wrap", decal={k: wrap_side for k in ("north", "south", "east", "west")}, order=9, faces=["north", "south", "east", "west"])]
PALLET_STACK = sum([pallet(k * 3.5) for k in range(4)], [])


def rack_label(img, w, h, b):
    W, H = w / D, h / D
    for k in range(int(W / 8)):
        rect(img, 1 + k * 8, H * 0.15, 6 + k * 8, H * 0.85, (240, 240, 236, 255)); tiny(img, f"A{k + 1}", 3.5 + k * 8, H * 0.5, (30, 30, 30, 255))
def _rack():
    """팔레트 랙 2칸 폭 × 4칸 높이 × 1칸 깊이: 파란 기둥(앞뒤 2쌍 + 가운데), 주황 들보 3단, 단마다 팔레트 2개 (맨 아래는 바닥)"""
    bx = []
    for x in (0, 15.2, 30.4):
        for z in (0.5, 13.5):
            bx.append(Box((x, 0, z), (x + 1.6, 64, z + 2), "rack_blue"))
        for y in range(4, 64, 8): bx.append(Box((x + 0.4, y, 2.5), (x + 1.2, y + 0.6, 13.5), "rack_blue"))   # 가로 버팀
    r = random.Random(4)
    for lv, y in enumerate((0, 17, 34, 51)):
        if lv > 0:
            bx += [Box((0, y - 2.4, 0.2), (32, y, 1.8), "rack_orange", decal={"north": rack_label}), Box((0, y - 2.4, 13.8), (32, y, 15.4), "rack_orange")]
        for i in range(2):
            x0 = 1.8 + i * 15.2
            if r.random() < (0.15 if lv else 0.3): continue
            bx += pallet(y, x0, x0 + 12.6, 1, 15)
            bx += cartons(y + 3.4, x0 + 0.4, x0 + 12.2, 1.5, 14.5, r.choice([2, 3]), 20 + lv * 3 + i)
    bx.append(Box((0, 0, 0), (32, 0.4, 2), "fork_yellow", decal={"up": stripe}, faces=["up"]))
    return bx
PALLET_RACK = _rack()


def fork_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.1, H * 0.55, W * 0.6, H * 0.7, (30, 30, 30, 255)); fit(img, "LIFT 2T", W * 0.35, H * 0.62, W * 0.48, H * 0.14, (240, 200, 60, 255))
def wheel(x, z, r=3.2, w=2.6):
    return [Box((x, 0, z - r), (x + w, 2 * r, z + r), "rubber"), Box((x - 0.1, r - 1, z - 1), (x + w + 0.1, r + 1, z + 1), "chrome")]
def _forklift():
    """지게차 2칸 폭 × 3칸 높이 × 3칸 길이: 앞(북) 포크·마스트, 가운데 운전석·지붕 보호대, 뒤 평형추"""
    bx = [Box((3, 3, 14), (29, 13, 44), "fork_yellow", decal={"east": fork_side, "west": fork_side}),          # 차체
          Box((2, 3, 38), (30, 16, 47), "dark"),                                                                 # 평형추
          Box((9, 13, 24), (23, 15, 34), "black"), Box((10, 15, 30), (22, 24, 33), "black"),                     # 의자
          Box((13, 13, 17), (19, 20, 20), "dark"), Box((15, 20, 18), (17, 21.5, 19), "black"),                    # 핸들 기둥
          Box((12, 21.5, 16.5), (20, 22.3, 20.5), "black")]
    for x in (4, 27):                                                                                          # 지붕 보호대 기둥
        bx += [Box((x, 13, 16), (x + 1.4, 38, 17.4), "dark"), Box((x, 13, 36), (x + 1.4, 38, 37.4), "dark")]
    bx += [Box((4, 37, 16), (28.4, 38.2, 37.4), "dark")] + [Box((5 + k * 3.8, 37.6, 17), (6 + k * 3.8, 38.4, 36.4), "dark") for k in range(6)]
    bx += [Box((5, 0, 11), (7, 44, 13), "dark"), Box((25, 0, 11), (27, 44, 13), "dark"),                     # 마스트
           Box((5, 10, 10), (27, 12, 11), "dark"), Box((5, 40, 10), (27, 42, 11), "dark"),
           Box((6, 1, 9), (26, 9, 10), "dark"),                                                                   # 포크 받이
           Box((8, 1, 0.5), (11, 2, 10), "chrome"), Box((21, 1, 0.5), (24, 2, 10), "chrome"),                      # 포크
           Box((8, 2, 9), (11, 8, 10), "chrome"), Box((21, 2, 9), (24, 8, 10), "chrome")]
    bx += wheel(1, 20, 3.4) + wheel(28.4, 20, 3.4) + wheel(1.2, 41, 2.8) + wheel(28.2, 41, 2.8)
    bx += [Box((3, 24, 46.6), (6, 26, 47.2), "red", glow=True), Box((26, 24, 46.6), (29, 26, 47.2), "red", glow=True)]
    return bx
FORKLIFT = _forklift()


def peg(img, w, h, b):
    W, H = w / D, h / D
    for x in range(1, int(W), 2):
        for y in range(1, int(H), 2): dot(img, x, y, (90, 70, 50, 255), 0.25)
def tools_on_board():
    out = []
    for k, (x, y, w, h, m) in enumerate([(3, 22, 1, 6, "red"), (6, 21, 4, 1.2, "chrome"), (6, 24, 1, 5, "chrome"), (11, 20, 2, 8, "black"),
                                          (16, 22, 6, 1.4, "chrome"), (18, 23.4, 1, 4, "red"), (24, 21, 1.4, 7, "chrome"), (27, 22, 2.5, 2.5, "dark")]):
        out.append(Box((x, y, 14.2), (x + w, y + h, 15), m))
    return out
WORKBENCH = [Box((0, 13, 1), (32, 15, 15), "pallet_wood"), Box((1, 0, 2), (3, 13, 4), "dark"), Box((29, 0, 2), (31, 13, 4), "dark"),
             Box((1, 0, 12), (3, 13, 14), "dark"), Box((29, 0, 12), (31, 13, 14), "dark"), Box((3, 4, 3), (29, 5, 13), "dark"),
             Box((2, 6, 3), (12, 12.6, 14), "red", decal={"north": lambda i, w, h, b: [hline(i, y, (0, 0, 0, 120), 0.5, w / D - 0.5) for y in (2, 4, 6)]}),   # 서랍장
             Box((0, 15, 15), (32, 32, 16), "pegboard", decal={"north": peg}), Box((0, 31, 13), (32, 32, 16), "dark"),
             Box((22, 15, 3), (27, 17.5, 7), "dark"), Box((23, 17.5, 3.4), (26, 20, 6.6), "dark"), Box((24, 18, 1), (25, 19, 3.4), "chrome"),   # 바이스
             Box((5, 15, 5), (10, 16.2, 9), "chrome"), Box((14, 15, 4), (17, 18, 8), "fork_yellow")] + tools_on_board()

def cabinet_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0.6, 0.6, W - 0.6, H - 0.6, None, (60, 60, 60, 255)); vline(img, W / 2, (60, 60, 60, 255), 0.6, H - 0.6)
    for k, c in enumerate([(60, 200, 80), (230, 60, 50), (240, 200, 60)]): dot(img, 3 + k * 2.4, H * 0.86, c + (255,), 0.8)
    rect(img, 2, H * 0.6, 9, H * 0.74, (240, 210, 40, 255)); tiny(img, "HV", 5.5, H * 0.67, (20, 20, 20, 255))
    rect(img, W - 4, H * 0.45, W - 3, H * 0.55, (40, 40, 40, 255))
CONTROL_CABINET = [Box((1, 0, 5), (15, 2, 15), "dark", faces=NOBOT()), Box((1, 2, 5), (15, 30, 15), "panel_gray", decal={"north": cabinet_face}, glow={"north"}),
                   Box((0.6, 30, 4.6), (15.4, 31, 15.4), "panel_gray"), Box((6, 31, 9), (10, 32, 13), "dark")]

SAFETY_RAIL = [Box((1, 0, 6), (3, 14, 8), "fork_yellow"), Box((13, 0, 6), (15, 14, 8), "fork_yellow"),
               Box((0, 12, 6.2), (16, 14, 7.8), "fork_yellow", decal={"north": stripe, "south": stripe}),
               Box((0, 6, 6.4), (16, 7.6, 7.6), "fork_yellow"), Box((0.6, 0, 5.4), (3.4, 0.6, 8.6), "dark"), Box((12.6, 0, 5.4), (15.4, 0.6, 8.6), "dark")]

HAND_TRUCK = [Box((4, 0, 4), (12, 1, 9), "dark"), Box((4, 1, 10), (5, 22, 11), "red"), Box((11, 1, 10), (12, 22, 11), "red"),
              Box((5, 8, 10.2), (11, 9, 10.8), "red"), Box((5, 15, 10.2), (11, 16, 10.8), "red"), Box((4, 20, 10), (12, 21, 12), "black"),
              Box((2.4, 0, 9.5), (4, 3.6, 13.1), "rubber"), Box((12, 0, 9.5), (13.6, 3.6, 13.1), "rubber")] + cartons(1, 4.5, 11.5, 4.2, 9.8, 2, 77)


ALL10 = [
    ("pallet_boxes", PALLET_BOXES, (1, 1, 1), "minecraft:translucent", "포장 팔레트", "Wrapped Pallet", "facility"),
    ("pallet_stack", PALLET_STACK, (1, 1, 1), "", "빈 팔레트 더미", "Pallet Stack", "facility"),
    ("pallet_rack", PALLET_RACK, (2, 4, 1), "", "팔레트 랙", "Pallet Rack", "facility"),
    ("forklift", FORKLIFT, (2, 3, 3), "", "지게차", "Forklift", "vehicle"),
    ("workbench", WORKBENCH, (2, 2, 1), "", "공구 작업대", "Tool Workbench", "facility"),
    ("control_cabinet", CONTROL_CABINET, (1, 2, 1), "", "제어반", "Control Cabinet", "facility"),
    ("safety_rail", SAFETY_RAIL, (1, 1, 1), "", "안전 난간", "Safety Rail", "facility"),
    ("hand_truck", HAND_TRUCK, (1, 2, 1), "", "핸드카", "Hand Truck", "facility"),
]

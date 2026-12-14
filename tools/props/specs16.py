"""16차 오브젝트 (요구 #168 경찰서): 참고 이미지(경찰서 외관 · 형사계/강력계 · 유치장 · 서장실 · 간부 회의실 · 증거 보관실 · 영안실 ·
면회실 · 기자 회견장 · 사건 전담반 · 취조실 · 권총+수갑+신분증 · 촬영 카메라+삼각대 · 전기 충격기)를 보고 만든 오리지날 오브젝트.
실존 기관 문장 · 국기 · 상표(테이저 등) 없음 — 경찰 깃발/문장은 가상의 방패+별 문양, 글씨는 영어(북미 도시).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 벽에 붙는 물건은 뒤가 z=16."""
import math, random
from PIL import ImageDraw
from core import Box, octagon, D, MATS, solid, glass_fn
from specs import P, rect, hline, vline, dot, ring
from specs2 import text
from specs5 import monitor_front, keyboard, drawer_front, partition
from specs8 import tiny, fit
import specs2, specs6, specs8, specs11, specs13, specs14                                                # 재질 (lens_white · rail_steel 등)

MATS.update({
    "police_navy": solid((22, 40, 86), 3, 0.9, 0.02),
    "police_gold": solid((214, 172, 60), 4, 0.86, 0.02),
    "flag_cloth": solid((30, 52, 110), 3, 0.92, 0.01),
    "flag_white": solid((236, 236, 230), 2, 0.92, 0.01),
    "exec_wood": solid((92, 56, 34), 5, 0.86, 0.02),
    "panel_wood": solid((132, 92, 58), 5, 0.86, 0.02),
    "desk_gray": solid((176, 178, 176), 3, 0.88, 0.03),
    "cork": solid((168, 124, 78), 8, 0.86, 0.02),
    "sheet_stained": solid((222, 218, 206), 3, 0.92, 0.02),
    "steel_brushed": solid((176, 180, 184), 5, 0.8, 0.03, brushed=True),
    "camera_black": solid((28, 28, 30), 2, 0.9, 0.0),
    "taser_yellow": solid((226, 196, 40), 3, 0.88, 0.02),
    "paper": solid((240, 236, 224), 2, 0.95, 0.01),
    "booth_white": solid((226, 228, 224), 3, 0.88, 0.05, rust=(120, 100, 80)),
    "gate_steel": solid((120, 126, 130), 5, 0.8, 0.05, rust=(110, 80, 50)),
    "laminate": MATS.get("laminate") or solid((196, 186, 168), 3, 0.9, 0.02),
    "plastic_dark": MATS.get("plastic_dark") or solid((40, 42, 46), 2, 0.9, 0.01),
})
MATS["tinted"] = glass_fn((60, 70, 80), 150)
MATS["clear_glass"] = glass_fn((190, 220, 230), 70)
NAVY, GOLD, WHITE, RED, BLACK = (22, 40, 86, 255), (214, 172, 60, 255), (240, 240, 234, 255), (150, 14, 14, 255), (20, 20, 22, 255)


# ------------------------------------------------------------------ 가상의 경찰 문장: 금색 방패 + 가운데 별 + 위 띠
def badge(img, cx, cy, r, bg=NAVY):
    d = ImageDraw.Draw(img)
    x, y, R = P(cx), P(cy), P(r)
    d.polygon([(x - R, y - R * 0.8), (x + R, y - R * 0.8), (x + R * 0.95, y + R * 0.15), (x, y + R), (x - R * 0.95, y + R * 0.15)], fill=GOLD)
    R2 = R * 0.72
    d.polygon([(x - R2, y - R2 * 0.75), (x + R2, y - R2 * 0.75), (x + R2 * 0.95, y + R2 * 0.12), (x, y + R2), (x - R2 * 0.95, y + R2 * 0.12)], fill=bg)
    pts = []
    for k in range(10):
        a = -math.pi / 2 + k * math.pi / 5; rr = R2 * (0.55 if k % 2 == 0 else 0.23)
        pts.append((x + rr * math.cos(a), y - R * 0.05 + rr * math.sin(a)))
    d.polygon(pts, fill=GOLD)
def police_flag_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, NAVY)
    rect(img, 0, H - 1.2, W, H, GOLD); rect(img, 0, 0, W, 0.6, GOLD)
    badge(img, W / 2, H * 0.45, min(W, H) * 0.3)
def city_flag_face(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, WHITE)
    rect(img, 0, H * 0.72, W, H, (40, 110, 70, 255)); rect(img, 0, 0, W, H * 0.12, (40, 110, 70, 255))
    d = ImageDraw.Draw(img); cx, cy = P(W / 2), P(H * 0.42); r = P(H * 0.2)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=(40, 110, 70, 255), width=2)
    d.polygon([(cx, cy - r * 0.7), (cx - r * 0.6, cy + r * 0.5), (cx + r * 0.6, cy + r * 0.5)], fill=(40, 110, 70, 255))   # 산 (오리지날 시 문장)
def flag(face):
    return [Box((5, 0, 5), (11, 1.2, 11), "police_gold"), Box((6, 1.2, 6), (10, 3, 10), "steel_dark"),
            Box((7.5, 3, 7.5), (8.5, 44, 8.5), "chrome"), Box((7, 44, 7), (9, 46.5, 9), "police_gold"),
            Box((8.5, 22, 7.7), (16, 42, 8.3), "flag_cloth" if face is police_flag_face else "flag_white", decal={"north": face, "south": face}),
            Box((8.4, 24, 7.5), (10, 26, 8.5), "police_gold")]                       # 늘어진 술
POLICE_FLAG = flag(police_flag_face)
CITY_FLAG = flag(city_flag_face)


# ------------------------------------------------------------------ 유치장 감시 데스크 (모니터 둘에 CCTV 격자, 무전기, 전화)
def cctv(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (8, 10, 12, 255))
    for i in range(2):
        for j in range(2):
            x0, y0 = 0.3 + i * (W - 0.6) / 2, 0.3 + j * (H - 0.6) / 2
            rect(img, x0 + 0.15, y0 + 0.15, x0 + (W - 0.6) / 2 - 0.15, y0 + (H - 0.6) / 2 - 0.15, (40 + 10 * i, 58, 52 + 8 * j, 255))
            vline(img, x0 + 0.8, (90, 100, 96, 255), y0 + 0.5, y0 + 1.6)                               # 쇠창살 그림자
    tiny(img, "REC", W - 1.6, 0.9, (230, 40, 30, 255))
def desk_panel(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, NAVY); hline(img, 1.2, GOLD); badge(img, W / 2, H * 0.55, H * 0.28)
CUSTODY_DESK = [Box((0, 0, 3), (32, 14, 6), "police_navy", decal={"north": desk_panel}),
                Box((0, 14, 2), (32, 15.5, 15), "desk_gray"), Box((0, 0, 13), (2, 14, 15), "steel_dark"), Box((30, 0, 13), (32, 14, 15), "steel_dark"),
                Box((5, 15.5, 11), (13, 16, 13), "plastic_dark"), Box((8, 16, 12), (10, 18, 13), "plastic_dark"),
                Box((3, 18, 11.6), (15, 26, 12.4), "screen", decal={"south": cctv}, glow={"south"}),
                Box((19, 15.5, 11), (27, 16, 13), "plastic_dark"), Box((22, 16, 12), (24, 18, 13), "plastic_dark"),
                Box((17, 18, 11.6), (29, 26, 12.4), "screen", decal={"south": cctv}, glow={"south"}),
                Box((10, 15.5, 6), (22, 15.9, 9), "plastic_dark", decal={"up": keyboard}),
                Box((25, 15.5, 4), (28, 17, 7), "plastic_dark"), Box((3, 15.5, 4), (5, 19, 6), "camera_black"), Box((3.6, 19, 4.6), (4.2, 22, 5.2), "camera_black")]


# ------------------------------------------------------------------ 유치실 침상 · 변기 겸 세면대
CELL_BUNK = [Box((1, 6, 1), (15, 8, 31), "steel_brushed"), Box((1.5, 8, 1.5), (14.5, 9.2, 30.5), "fabric_blue"),
             Box((2, 9.2, 26), (14, 10.4, 30), "flag_white")] + [Box((x, 0, z), (x + 1.4, 6, z + 1.4), "steel_dark") for x in (1.5, 13.1) for z in (2, 28.6)]
CELL_TOILET = [Box((3, 0, 6), (13, 9, 16), "steel_brushed"), Box((4, 9, 6.5), (12, 9.6, 14), "steel_dark"),
               Box((3, 9, 13), (13, 20, 16), "steel_brushed"), Box((5, 17, 12), (11, 18.5, 13), "steel_dark"), Box((7.5, 18.5, 12.2), (8.5, 19.5, 13), "chrome")]


# ------------------------------------------------------------------ 면회 창구: 카운터 + 유리 칸막이 + 통화 구멍 + 거위목 마이크
def grille(img, w, h, b):
    W, H = w / D, h / D
    for r in range(1, 4): ring(img, W / 2, H * 0.62, r * 0.55, (70, 74, 78, 255))
    dot(img, W / 2, H * 0.62, (60, 64, 68, 255), 1)
    rect(img, W * 0.25, H * 0.12, W * 0.75, H * 0.3, (230, 232, 236, 255)); tiny(img, "TALK", W / 2, H * 0.21, NAVY)
VISIT_BOOTH = [Box((0, 0, 6), (16, 13, 16), "booth_white"), Box((0, 13, 2), (16, 14.5, 16), "desk_gray"),
               Box((0, 14.5, 12), (16, 44, 13), "clear_glass", order=9), Box((0, 14.5, 11.5), (1, 44, 13.5), "steel_dark"), Box((15, 14.5, 11.5), (16, 44, 13.5), "steel_dark"),
               Box((5, 20, 11.6), (11, 28, 12), "steel_brushed", decal={"north": grille}),
               Box((3, 14.5, 6), (6, 15.2, 9), "plastic_dark"), Box((4.2, 15.2, 7.2), (4.8, 20, 7.8), "plastic_dark"), Box((3.8, 20, 7), (5.2, 22, 8.6), "camera_black"),
               Box((11, 14.5, 5), (14, 17, 8), "plastic_dark")]


# ------------------------------------------------------------------ 증거물 보관함 (번호 칸 3열 × 6단)
def lockers(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (150, 156, 160, 255))
    cw, ch = W / 3, H / 6
    for i in range(3):
        for j in range(6):
            x0, y0 = i * cw, j * ch
            rect(img, x0 + 0.2, y0 + 0.2, x0 + cw - 0.2, y0 + ch - 0.2, (176, 182, 186, 255), (90, 94, 98, 255))
            tiny(img, str(j * 3 + i + 1), x0 + 1.4, y0 + 1.6, (40, 44, 50, 255))
            dot(img, x0 + cw - 1.2, y0 + ch / 2, (60, 60, 64, 255), 1)
            if (i * 7 + j * 3) % 5 == 0: rect(img, x0 + 0.6, y0 + ch - 1.4, x0 + 2.6, y0 + ch - 0.7, (200, 40, 40, 255))   # 붉은 봉인 띠
EVIDENCE_LOCKER = [Box((0.4, 0, 3), (15.6, 46, 16), "steel_brushed", decal={"north": lockers}), Box((0, 46, 2.6), (16, 47, 16), "steel_dark")]


# ------------------------------------------------------------------ 영안실 냉장 시신 칸 (3단) · 부검대(시트 덮인 시신, 핏자국)
def drawers3(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (184, 188, 190, 255))
    for j in range(3):
        y0 = 0.4 + j * (H - 0.8) / 3
        rect(img, 0.6, y0 + 0.3, W - 0.6, y0 + (H - 0.8) / 3 - 0.3, (200, 204, 206, 255), (110, 114, 118, 255))
        rect(img, W / 2 - 2, y0 + 1.2, W / 2 + 2, y0 + 1.8, (60, 64, 68, 255))                     # 손잡이
        rect(img, W / 2 - 1.6, y0 + 2.4, W / 2 + 1.6, y0 + 4.0, WHITE); hline(img, y0 + 3.2, (40, 40, 40, 255), W / 2 - 1.2, W / 2 + 1.2)   # 이름표
        if j == 1: rect(img, 2.4, y0 + 6.5, 4.0, y0 + 9.2, (120, 10, 10, 200))                       # 문 틈 핏물 자국
MORGUE_DRAWERS = [Box((0, 0, 2), (16, 46, 16), "steel_brushed", decal={"north": drawers3}), Box((0, 46, 1.6), (16, 47.5, 16), "steel_dark")]
def stained(img, w, h, b):
    W, H = w / D, h / D
    rnd = random.Random(1616)
    for _ in range(9):
        x, y, r = rnd.uniform(1, W - 1), rnd.uniform(1, H - 1), rnd.uniform(0.6, 2.2)
        d = ImageDraw.Draw(img); d.ellipse((P(x - r), P(y - r * 0.7), P(x + r), P(y + r * 0.7)), fill=(110 + rnd.randint(0, 40), 8, 10, 230))
    for k in range(0, int(W), 3): vline(img, k + 0.5, (0, 0, 0, 18))
AUTOPSY_TABLE = [Box((1, 10, 1), (15, 11.5, 31), "steel_brushed"), Box((1, 11.5, 1), (15, 12.5, 2), "steel_brushed"), Box((1, 11.5, 30), (15, 12.5, 31), "steel_brushed"),
                 Box((1, 11.5, 2), (2, 12.5, 30), "steel_brushed"), Box((14, 11.5, 2), (15, 12.5, 30), "steel_brushed"),
                 Box((6, 0, 13), (10, 10, 19), "steel_dark"), Box((4, 0, 11), (12, 1, 21), "steel_dark"), Box((7.2, 9, 29), (8.8, 11, 31), "chrome"),
                 Box((3, 11.5, 4), (13, 15, 28), "sheet_stained", decal={"up": stained, "east": stained, "west": stained}),
                 Box((4.5, 15, 23), (11.5, 17.5, 28), "sheet_stained", decal={"up": stained}),                    # 머리 쪽 볼록
                 Box((5.5, 11.5, 2.5), (7, 14, 4), "flag_white")]                                                   # 발가락 이름표


# ------------------------------------------------------------------ 기자 회견 연단 (문장 · 마이크 둘)
def podium_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (96, 60, 36, 255)); rect(img, 1, 1, W - 1, H - 1, None, (60, 36, 20, 255))
    badge(img, W / 2, H * 0.32, W * 0.3)
    tiny(img, "POLICE", W / 2, H * 0.64, GOLD)
PRESS_PODIUM = [Box((2, 0, 5), (14, 22, 14), "exec_wood", decal={"north": podium_front}), Box((1, 22, 3), (15, 23.5, 15), "exec_wood"),
                Box((1, 0, 4), (15, 1, 15), "exec_wood")] + \
               [Box((x, 23.5, 4), (x + 1.4, 24.5, 6), "plastic_dark") for x in (5, 9.6)] + \
               [Box((x + 0.4, 24.5, 4.4), (x + 1, 30, 5), "plastic_dark") for x in (5, 9.6)] + \
               [Box((x - 0.2, 30, 3.6), (x + 1.6, 32, 5.2), "camera_black") for x in (5, 9.6)]


# ------------------------------------------------------------------ 촬영 카메라 + 삼각대
def lens_face(img, w, h, b):
    W, H = w / D, h / D
    ring(img, W / 2, H / 2, min(W, H) * 0.42, (60, 64, 70, 255), 2); dot(img, W / 2, H / 2, (40, 70, 120, 255), 2); dot(img, W / 2 - 0.5, H / 2 - 0.5, (180, 200, 230, 255), 0)
def cam_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, W * 0.55, H * 0.25, W * 0.85, H * 0.6, (60, 62, 66, 255)); dot(img, W * 0.2, H * 0.3, (230, 40, 30, 255), 0)
    tiny(img, "HD", W * 0.3, H * 0.7, (200, 200, 200, 255))
CAMERA_TRIPOD = [Box((7, 0, 3), (8, 18, 4), "steel_dark", rot=-22.5), Box((8, 0, 12), (9, 18, 13), "steel_dark", rot=22.5), Box((12, 0, 7.5), (13, 18, 8.5), "steel_dark"),
                 Box((3.2, 0, 7.5), (4.2, 18, 8.5), "steel_dark"),
                 Box((6.5, 17, 6.5), (9.5, 20, 9.5), "steel_dark"), Box((7.5, 20, 7.5), (8.5, 21, 8.5), "chrome"),
                 Box((5.5, 21, 4), (10.5, 26, 13), "camera_black", decal={"east": cam_side, "west": cam_side}),
                 Box((6, 21.5, 0.5), (10, 25.5, 4), "camera_black", decal={"north": lens_face}),
                 Box((6.5, 26, 6), (9.5, 27, 11), "camera_black"), Box((7.2, 27, 6), (8.8, 28.5, 7), "camera_black"), Box((7.2, 27, 10), (8.8, 28.5, 11), "camera_black"),
                 Box((10.5, 23, 10), (13, 25.5, 12.5), "camera_black"), Box((9, 9, 9), (12, 9.6, 14), "plastic_dark")]


# ------------------------------------------------------------------ 서장 책상 (짙은 원목, 명패 · 모니터 · 전화 · 서류함 · 탁상 깃발 둘)
def nameplate(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, GOLD); rect(img, 0.3, 0.3, W - 0.3, H - 0.3, (30, 30, 30, 255)); tiny(img, "CHIEF", W / 2, H / 2, GOLD)
def exec_front(img, w, h, b):
    W, H = w / D, h / D
    for x0 in (1, W / 2 + 0.5): rect(img, x0, 1, x0 + W / 2 - 1.5, H - 1, None, (60, 34, 20, 255))
CHIEF_DESK = [Box((0, 0, 4), (32, 13, 15), "exec_wood", decal={"north": exec_front}), Box((-0.5, 13, 2), (32.5, 14.5, 16), "exec_wood"),
              Box((12, 14.5, 3), (20, 16.2, 4.5), "police_gold", decal={"north": nameplate}),
              Box((22, 14.5, 10), (28, 15, 13), "plastic_dark"), Box((24.3, 15, 11.5), (25.7, 17, 12.5), "plastic_dark"),
              Box((21, 17, 11.6), (29, 22.5, 12.4), "screen", decal={"north": monitor_front}),
              Box((4, 14.5, 9), (8, 16, 13), "plastic_dark"), Box((9, 14.5, 10), (13, 16.5, 14), "paper"),
              Box((2.4, 14.5, 3.4), (3.4, 21, 4.4), "chrome"), Box((3.4, 17.5, 3.8), (7, 20.5, 4.2), "flag_cloth", decal={"north": police_flag_face}),
              Box((28.6, 14.5, 3.4), (29.6, 21, 4.4), "chrome"), Box((25, 17.5, 3.8), (28.6, 20.5, 4.2), "flag_white", decal={"north": city_flag_face})]


# ------------------------------------------------------------------ 족자 액자 (흰 종이 위 오리지날 붓글씨 획)
def brush(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (246, 242, 230, 255))
    d = ImageDraw.Draw(img); x = P(W / 2)
    def s(pts, wd): d.line([(P(a), P(c)) for a, c in pts], fill=(20, 18, 16, 255), width=wd)
    for yy, x0, x1 in ((0.14, 0.24, 0.78), (0.3, 0.3, 0.7), (0.46, 0.22, 0.8)): s([(W * x0, H * yy), (W * x1, H * (yy + 0.015))], 2)   # 가로획
    s([(W * 0.36, H * 0.3), (W * 0.34, H * 0.58)], 2); s([(W * 0.64, H * 0.3), (W * 0.66, H * 0.58)], 2)                                    # 세로획
    s([(W * 0.5, H * 0.08), (W * 0.5, H * 0.46)], 3)
    s([(W * 0.42, H * 0.6), (W * 0.26, H * 0.8)], 2); s([(W * 0.56, H * 0.6), (W * 0.74, H * 0.8)], 2); s([(W * 0.3, H * 0.68), (W * 0.7, H * 0.68)], 2)
    rect(img, W * 0.62, H * 0.86, W * 0.76, H * 0.94, (190, 30, 30, 255))                       # 낙관
CALLIGRAPHY = [Box((3, 4, 14.5), (13, 30, 16), "exec_wood"), Box((4, 5, 14), (12, 29, 14.6), "paper", decal={"north": brush})]


# ------------------------------------------------------------------ 회의 책상 한 자리 (앞판 원목 · 노트북 · 거위목 마이크 · 생수 · 이름표)
def laptop_screen(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (30, 34, 40, 255)); rect(img, 0.4, 0.4, W - 0.4, H - 0.4, (50, 80, 140, 255)); badge(img, W / 2, H / 2, H * 0.3, (50, 80, 140, 255))
def name_card(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, WHITE); hline(img, H / 2, (30, 30, 30, 255), 0.6, W - 0.6)
def wood_panel(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 1, 1, W - 1, H - 1, None, (90, 56, 32, 255))
CONFERENCE_DESK = [Box((0, 0, 2), (16, 12, 3.5), "panel_wood", decal={"north": wood_panel}), Box((0, 12, 1), (16, 13.5, 16), "panel_wood"),
                   Box((0, 0, 14), (1, 12, 16), "panel_wood"), Box((15, 0, 14), (16, 12, 16), "panel_wood"),
                   Box((4, 13.5, 7), (12, 13.9, 12), "plastic_dark", decal={"up": keyboard}),
                   Box((4, 13.9, 11.6), (12, 19, 12.2), "plastic_dark", decal={"south": laptop_screen}, glow={"south"}),
                   Box((12.5, 13.5, 11), (14.5, 14, 13), "plastic_dark"), Box((13.2, 14, 11.8), (13.8, 20, 12.4), "plastic_dark"),
                   Box((12.6, 20, 11.2), (14.4, 21.4, 13), "camera_black"),
                   Box((1.5, 13.5, 11), (3.2, 18.5, 12.7), "clear_glass", order=8), Box((1.7, 18.5, 11.2), (3, 19.4, 12.5), "plastic_blue"),
                   Box((5, 13.5, 13.5), (11, 15.5, 14.2), "flag_white", decal={"south": name_card})]
# 기자석 (흰 접이식 책상 + 노트북 + 수첩)
PRESS_DESK = [Box((0, 12, 2), (16, 13, 14), "plastic_white")] + [Box((x, 0, z), (x + 1, 12, z + 1), "steel_dark") for x in (1, 14) for z in (3, 12)] + \
             [Box((4, 13, 3), (11, 13.4, 7.5), "plastic_dark", decal={"up": keyboard}),
              Box((4, 13.4, 7.2), (11, 18, 7.8), "plastic_dark", decal={"north": laptop_screen}, glow={"north"}),
              Box((12, 13, 4), (15, 13.6, 8), "paper"), Box((12.5, 13.6, 4.5), (14.5, 13.8, 5), "red")]


# ------------------------------------------------------------------ 취조 관찰 책상 (모니터 셋 · 키보드 · 스탠드)
def room_feed(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (16, 18, 22, 255)); rect(img, 0.4, 0.4, W - 0.4, H - 0.4, (120, 124, 120, 255))
    rect(img, W * 0.3, H * 0.55, W * 0.7, H * 0.65, (80, 70, 60, 255))                        # 탁자
    dot(img, W * 0.25, H * 0.45, (40, 40, 44, 255), 1); dot(img, W * 0.75, H * 0.45, (40, 40, 44, 255), 1)   # 마주 앉은 둘
    tiny(img, "CAM", W * 0.25, H * 0.15, (230, 40, 30, 255))
OBSERVATION_DESK = [Box((0, 12, 1), (32, 13.5, 15), "desk_gray"), Box((0.5, 0, 2), (6, 12, 14), "desk_gray", decal={"north": drawer_front}),
                    Box((26, 0, 2), (31.5, 12, 14), "desk_gray", decal={"north": drawer_front})] + \
                   [Box((x, 13.5, 9), (x + 6, 14, 11), "plastic_dark") for x in (2, 13, 24)] + [Box((x + 2.3, 14, 10), (x + 3.7, 16, 11), "plastic_dark") for x in (2, 13, 24)] + \
                   [Box((x, 16, 9.6), (x + 9.4, 22, 10.4), "screen", decal={"north": room_feed}, glow={"north"}) for x in (0.5, 11.3, 22.1)] + \
                   [Box((10, 13.5, 3), (22, 13.9, 6.5), "plastic_dark", decal={"up": keyboard}),
                    Box((28, 13.5, 3), (30, 14.5, 5), "steel_dark"), Box((28.6, 14.5, 3.6), (29.4, 20, 4.4), "steel_dark"), Box((26, 19, 2.6), (30, 20.5, 5.4), "steel_dark")]


# ------------------------------------------------------------------ 전기 충격기 충전 거치대 (오리지날 'VK-3' 노랑·검정 충격기 셋)
def stun_side(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (226, 196, 40, 255)); rect(img, W * 0.55, 0, W, H, (28, 28, 30, 255)); tiny(img, "VK3", W * 0.28, H / 2, BLACK)
def rack_back(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (70, 74, 80, 255))
    for k in range(3): dot(img, 2.4 + k * 5, H - 1.4, (60, 220, 90, 255), 0)                  # 충전 표시등
STUN_RACK = [Box((0.5, 10, 13), (15.5, 26, 16), "steel_dark", decal={"north": rack_back}, glow={"north"}),
             Box((0.5, 10, 9), (15.5, 11, 13), "steel_dark")] + \
            [b for k in range(3) for b in (Box((1.6 + k * 5, 11, 9.5), (4.2 + k * 5, 18, 12.5), "taser_yellow", decal={"east": stun_side, "west": stun_side}),
                                            Box((1.6 + k * 5, 18, 9.5), (4.2 + k * 5, 22, 11), "camera_black"))]


# ------------------------------------------------------------------ 압수 장비 탁자: 은색 리볼버 · 수갑 · 경찰 신분증 지갑
def id_card(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (40, 30, 24, 255)); rect(img, W * 0.52, 0.4, W - 0.4, H - 0.4, WHITE)
    rect(img, W * 0.56, 0.8, W * 0.72, H * 0.6, (150, 160, 170, 255)); hline(img, H * 0.75, (30, 30, 30, 255), W * 0.56, W - 0.8)
    badge(img, W * 0.26, H / 2, H * 0.34, (40, 30, 24, 255))
GEAR_TABLE = [Box((1, 11, 1), (15, 12.5, 15), "steel_brushed")] + [Box((x, 0, z), (x + 1.2, 11, z + 1.2), "steel_dark") for x in (1.5, 13.3) for z in (1.5, 13.3)] + \
             [Box((2, 12.5, 2), (14, 13, 14), "fabric_black"),
              Box((3, 13, 4), (11, 14.2, 5.6), "chrome"), Box((3, 13, 3.6), (4, 14.6, 6), "chrome"),                      # 리볼버 총신 · 가늠쇠
              Box((9.5, 13, 3.4), (12, 15, 6.4), "chrome"), Box((11.5, 13, 5.6), (14, 14.6, 8.5), "camera_black", rot=22.5),  # 실린더 · 손잡이
              Box((3, 13, 9), (6, 13.6, 12), "chrome"), Box((6, 13, 10), (7.5, 13.4, 11), "chrome"), Box((7.5, 13, 9), (10.5, 13.6, 12), "chrome"),  # 수갑
              Box((10.5, 13, 8.5), (14, 13.5, 13), "camera_black", decal={"up": id_card})]


# ------------------------------------------------------------------ 사건 상황판 (코르크 · 사진 · 메모 · 붉은 실)
def case_board(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 0, 0, W, H, (168, 124, 78, 255))
    rnd = random.Random(168)
    pins = []
    for k in range(9):
        x, y = rnd.uniform(2, W - 5), rnd.uniform(2, H - 5)
        photo = k % 3 != 2
        rect(img, x, y, x + 3.2, y + (3.6 if photo else 2.6), WHITE if photo else (250, 230, 120, 255))
        if photo: rect(img, x + 0.3, y + 0.3, x + 2.9, y + 2.7, (rnd.randint(60, 120), rnd.randint(60, 110), rnd.randint(60, 110), 255))
        else: hline(img, y + 1.0, (60, 60, 60, 255), x + 0.4, x + 2.8); hline(img, y + 1.8, (60, 60, 60, 255), x + 0.4, x + 2.2)
        pins.append((x + 1.6, y + 0.4)); dot(img, x + 1.6, y + 0.4, (200, 20, 20, 255), 0)
    d = ImageDraw.Draw(img)
    for a, c in ((0, 3), (3, 5), (5, 1), (1, 7), (7, 4)): d.line([(P(pins[a][0]), P(pins[a][1])), (P(pins[c][0]), P(pins[c][1]))], fill=(190, 20, 20, 255), width=1)
    rect(img, W * 0.38, H * 0.04, W * 0.62, H * 0.13, WHITE); tiny(img, "CASE", W / 2, H * 0.085, (20, 20, 20, 255))
CASE_BOARD = [Box((1, 6, 14.4), (31, 30, 16), "cork", decal={"north": case_board}), Box((0.5, 5.4, 14), (31.5, 6.2, 16), "exec_wood"),
              Box((0.5, 30, 14), (31.5, 30.8, 16), "exec_wood"), Box((0.5, 6, 14), (1.3, 30, 16), "exec_wood"), Box((30.7, 6, 14), (31.5, 30, 16), "exec_wood")]


# ------------------------------------------------------------------ 천장에 매단 부서 표지판 (남색 · 흰 글씨 · 문장)
def dept_face(word):
    def f(img, w, h, b):
        W, H = w / D, h / D
        rect(img, 0, 0, W, H, (30, 70, 150, 255)); rect(img, 0, 0, W, 0.6, WHITE); rect(img, 0, H - 0.6, W, H, WHITE)
        badge(img, 2.6, H / 2, H * 0.32, (30, 70, 150, 255))
        fit(img, word, W / 2 + 1.6, H / 2, W - 7, H - 2, WHITE)
    return f
def dept(word):
    face = dept_face(word)
    return [Box((1, 5, 7.2), (31, 12, 8.8), "lens_white", decal={"north": face, "south": face}, glow={"north", "south"}),
            Box((4, 12, 7.6), (4.6, 16, 8.4), "chrome"), Box((27.4, 12, 7.6), (28, 16, 8.4), "chrome")]


# ------------------------------------------------------------------ 정문 초소 · 접이식 철문 (외관)
def booth_front(img, w, h, b):
    W, H = w / D, h / D
    rect(img, 1, H * 0.3, W - 1, H * 0.7, (120, 160, 190, 255), (60, 64, 70, 255))               # 창
    rect(img, W * 0.2, H * 0.08, W * 0.8, H * 0.2, (30, 70, 150, 255)); tiny(img, "POLICE", W / 2, H * 0.14, WHITE)
GUARD_BOOTH = [Box((1, 0, 1), (31, 2, 31), "concrete"), Box((2, 2, 2), (30, 38, 30), "booth_white", decal={"north": booth_front, "east": booth_front}),
               Box((0, 38, 0), (32, 41, 32), "police_navy"), Box((12, 2, 1.6), (20, 32, 2), "clear_glass", order=8),
               Box((3, 41, 3), (29, 42, 29), "steel_dark"), Box((14, 42, 14), (18, 45, 18), "red_lit", glow=True)]
def gate_face(img, w, h, b):
    W, H = w / D, h / D
    d = ImageDraw.Draw(img)
    for k in range(int(W / 1.6) + 1):                                                       # X 자 접이식 살
        x = k * 1.6
        d.line([(P(x), P(0.5)), (P(x + 1.6), P(H - 0.5))], fill=(90, 96, 100, 255), width=1)
        d.line([(P(x + 1.6), P(0.5)), (P(x), P(H - 0.5))], fill=(90, 96, 100, 255), width=1)
ACCORDION_GATE = [Box((0, 2, 7), (48, 26, 9), "gate_steel", decal={"north": gate_face, "south": gate_face}),
                  Box((0, 26, 6.5), (48, 27.5, 9.5), "steel_dark"), Box((0, 0, 7.5), (48, 2, 8.5), "rail_steel")] + \
                 [Box((x, 0, 6), (x + 2, 3, 10), "rubber") for x in (2, 23, 44)] + [Box((46, 2, 6.5), (48, 30, 9.5), "police_navy")]


ALL16 = [
    ("police_flag", POLICE_FLAG, (1, 3, 1), "", "경찰 깃발", "Police Flag", "facility"),
    ("city_flag", CITY_FLAG, (1, 3, 1), "", "시 깃발", "City Flag", "facility"),
    ("custody_desk", CUSTODY_DESK, (2, 2, 1), "", "유치장 감시 데스크", "Custody Desk", "facility"),
    ("cell_bunk", CELL_BUNK, (1, 1, 2), "", "유치실 침상", "Cell Bunk", "facility"),
    ("cell_toilet", CELL_TOILET, (1, 2, 1), "", "유치실 변기 세면대", "Cell Toilet", "facility"),
    ("visit_booth", VISIT_BOOTH, (1, 3, 1), "minecraft:translucent", "면회 창구", "Visitation Booth", "facility"),
    ("evidence_locker", EVIDENCE_LOCKER, (1, 3, 1), "", "증거물 보관함", "Evidence Lockers", "facility"),
    ("morgue_drawers", MORGUE_DRAWERS, (1, 3, 1), "", "영안실 시신 냉장칸", "Morgue Drawers", "facility"),
    ("autopsy_table", AUTOPSY_TABLE, (1, 2, 2), "", "부검대", "Autopsy Table", "facility"),
    ("press_podium", PRESS_PODIUM, (1, 2, 1), "", "기자 회견 연단", "Press Podium", "facility"),
    ("camera_tripod", CAMERA_TRIPOD, (1, 2, 1), "", "촬영 카메라 · 삼각대", "Camera on Tripod", "facility"),
    ("chief_desk", CHIEF_DESK, (2, 2, 1), "", "서장 책상", "Chief's Desk", "facility"),
    ("calligraphy_frame", CALLIGRAPHY, (1, 2, 1), "", "족자 액자", "Calligraphy Scroll", "facility"),
    ("conference_desk", CONFERENCE_DESK, (1, 2, 1), "minecraft:translucent", "회의 책상 (노트북 · 마이크)", "Conference Desk", "facility"),
    ("press_desk", PRESS_DESK, (1, 2, 1), "", "기자석 책상", "Press Desk", "facility"),
    ("observation_desk", OBSERVATION_DESK, (2, 2, 1), "", "취조 관찰 책상", "Observation Desk", "facility"),
    ("stun_rack", STUN_RACK, (1, 2, 1), "", "전기 충격기 충전대", "Stun Gun Rack", "facility"),
    ("gear_table", GEAR_TABLE, (1, 1, 1), "", "압수 장비 탁자 (권총 · 수갑 · 신분증)", "Evidence Gear Table", "facility"),
    ("case_board", CASE_BOARD, (2, 2, 1), "", "사건 상황판", "Case Board", "facility"),
    ("dept_sign_detectives", dept("DETECTIVES"), (2, 1, 1), "", "부서 표지판 (형사과)", "Sign: Detectives", "facility"),
    ("dept_sign_major", dept("HOMICIDE"), (2, 1, 1), "", "부서 표지판 (강력팀)", "Sign: Major Crimes", "facility"),
    ("dept_sign_taskforce", dept("TASK FORCE"), (2, 1, 1), "", "부서 표지판 (사건 전담반)", "Sign: Task Force", "facility"),
    ("dept_sign_evidence", dept("EVIDENCE"), (2, 1, 1), "", "부서 표지판 (증거 보관실)", "Sign: Evidence", "facility"),
    ("dept_sign_holding", dept("HOLDING"), (2, 1, 1), "", "부서 표지판 (유치장)", "Sign: Holding", "facility"),
    ("dept_sign_press", dept("PRESS ROOM"), (2, 1, 1), "", "부서 표지판 (기자실)", "Sign: Press Room", "facility"),
    ("guard_booth", GUARD_BOOTH, (2, 3, 2), "minecraft:translucent", "경찰서 정문 초소", "Gate Booth", "facility"),
    ("accordion_gate", ACCORDION_GATE, (3, 2, 1), "", "접이식 철문", "Accordion Gate", "facility"),
]

"""19차 오브젝트 (요구 #185 공장 개편): 분야별 공장 설비 + 산업단지 — 참고 tools/reference/factory (01~20).
 자동차: 산업용 로봇 팔(주황 · 노랑 · 흰색), 맨 차체(용접 지그 위), 행거에 매달린 도장 차(색 4가지), 안전 펜스
 공통: 알루미늄 작업대(초록 판 · 부품통 판), 제어 패널(HMI + 신호등), AGV(무인 운반차), 배관 랙, 박스 트럭
 식품: 병 묶음 컨베이어(바닥 · 높은 것), 스테인리스 믹싱 탱크
 철강: 노란 롤러 컨베이어(빈 · H빔 실린), 강판 코일
 화학 · 플라스틱: 압출기(호퍼 · 배럴), 냉각 수조, 인취기(노란 무한궤도)
 전자: SMT 실장기(유리 창 · 레일), 제약: 정제 타정기, 블리스터 포장기
 산업단지 안내판(5칸): 단지 지도 + 6개 분야 범례
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽). 줄로 이어 놓는 설비(컨베이어 · 배관 · 수조 · 롤러)는 양 끝이 칸 경계에 닿아 이어짐."""
import math, random
from PIL import Image, ImageDraw
from core import Box, DH, MATS, solid, glass_fn, octagon
import specs2, specs6, specs8, specs11, specs13, specs14, specs16, specs17, specs18      # 재질
from specs17 import hires, txt

MATS.update({
    "robot_orange": solid((232, 116, 28), 3, 0.86, 0.02),
    "robot_yellow": solid((240, 192, 30), 3, 0.86, 0.02),
    "robot_white": solid((228, 232, 236), 2, 0.9, 0.01),
    "robot_joint": solid((50, 54, 60), 3, 0.85, 0.02),
    "robot_blue": solid((40, 100, 200), 3, 0.86, 0.01),
    "biw_steel": solid((176, 182, 188), 4, 0.84, 0.03, brushed=True),
    "jig_blue": solid((40, 70, 140), 3, 0.86, 0.03),
    "paint_white": solid((236, 238, 240), 2, 0.92, 0.0),
    "paint_silver": solid((180, 186, 194), 3, 0.88, 0.0, brushed=True),
    "paint_navy": solid((30, 50, 100), 2, 0.9, 0.0),
    "paint_red": solid((170, 26, 30), 2, 0.9, 0.0),
    "hanger_cream": solid((226, 222, 206), 3, 0.88, 0.02),
    "fence_yellow": solid((236, 196, 30), 3, 0.86, 0.04),
    "alu": solid((190, 196, 202), 3, 0.86, 0.02, brushed=True),
    "bench_green": solid((70, 190, 90), 2, 0.92, 0.0),
    "panel_gray": solid((196, 200, 204), 3, 0.88, 0.02),
    "belt_dark": solid((40, 42, 46), 3, 0.9, 0.0),
    "shrink_wrap": solid((214, 230, 240), 3, 0.9, 0.0),
    "cap_blue": solid((40, 110, 210), 2, 0.9, 0.0),
    "machine_blue": solid((30, 110, 200), 3, 0.86, 0.03),
    "machine_beige": solid((222, 218, 204), 3, 0.88, 0.02),
    "roller_yellow": solid((240, 196, 30), 3, 0.86, 0.05),
    "roller_gray": solid((120, 124, 130), 4, 0.86, 0.04),
    "coil_steel": solid((150, 156, 164), 5, 0.84, 0.03, brushed=True),
    "beam_steel": solid((90, 92, 96), 4, 0.84, 0.06),
    "pipe_gray": solid((150, 154, 158), 3, 0.86, 0.03),
    "pipe_yellow": solid((230, 190, 40), 3, 0.86, 0.04),
    "pipe_blue": solid((50, 110, 190), 3, 0.86, 0.03),
    "pipe_red": solid((190, 40, 40), 3, 0.86, 0.03),
    "water_tank": solid((90, 150, 190), 2, 0.95, 0.0),
    "profile_white": solid((238, 238, 236), 2, 0.92, 0.0),
    "truck_white": solid((236, 236, 232), 2, 0.9, 0.03),
    "truck_cab": solid((40, 80, 150), 3, 0.88, 0.02),
    "agv_body": solid((236, 120, 30), 3, 0.88, 0.02),
})
MATS["guard_glass"] = glass_fn((200, 226, 236), 70)
MATS["dark_window"] = glass_fn((30, 40, 50), 150)


# ------------------------------------------------------------------ 산업용 로봇 팔 (1×2칸): 받침 · 몸통 · 비스듬한 위팔 · 앞으로 뻗은 아래팔 · 손목 · 그리퍼 · 검정 케이블
def robot(mat, joint="robot_joint"):
    """자세: 위팔은 뒤(+z)로 기울어 올라가고, 팔꿈치에서 아래팔이 앞(−z)으로 길게 뻗은 뒤 손목이 아래를 봄 (ʔ 모양)"""
    b = [Box((2, 0, 2), (14, 1, 14), "steel_dark")]
    b += octagon(8, 8, 4.6, 1, 5, mat)
    b += [Box((3.4, 5, 3.4), (12.6, 9, 12.6), mat),                                      # 회전 몸통
          Box((2.4, 7, 7), (3.6, 12.6, 12.6), joint), Box((12.4, 7, 7), (13.6, 12.6, 12.6), joint),   # 어깨 모터
          Box((5.6, 9, 2.2), (10.4, 12, 6.2), joint),                                        # 앞 평형추
          Box((5.8, 9, 7.6), (10.2, 14, 11.6), mat), Box((5.8, 14, 8.6), (10.2, 19, 12.6), mat), Box((5.8, 19, 9.6), (10.2, 23, 13.6), mat),   # 위팔 (뒤로 기울어짐)
          Box((5.2, 22, 9.2), (10.8, 27, 14.8), joint),                                     # 팔꿈치
          Box((6.6, 23.6, 14.8), (9.4, 26.6, 15.8), joint),                                 # 아래팔 모터 (뒤)
          Box((6, 23, 2.6), (10, 26.4, 9.2), mat), Box((6.4, 23.4, 0.6), (9.6, 26, 2.6), mat),   # 아래팔 (앞으로 길게)
          Box((6.6, 19.6, 0.4), (9.4, 23.4, 3.2), joint),                                   # 손목 (아래로)
          Box((6.2, 18, 0.2), (9.8, 19.6, 3.4), "chrome"), Box((6.4, 15.6, 0.6), (7.2, 18, 1.4), "chrome"), Box((8.8, 15.6, 2.2), (9.6, 18, 3), "chrome"),   # 그리퍼
          Box((10.2, 10, 11.6), (10.9, 23, 12.3), "rubber"), Box((7.6, 26.4, 3), (8.4, 27.2, 9.2), "rubber")]   # 케이블
    return b
ROBOT_ORANGE, ROBOT_YELLOW = robot("robot_orange"), robot("robot_yellow")
ROBOT_WHITE = robot("robot_white", "robot_blue")


# ------------------------------------------------------------------ 맨 차체 (2×2×4칸, 용접 지그 위): 바닥판 · 문틀 기둥 · 지붕 · 바퀴 구멍(바퀴 없음) · 용접 점
def weld_dots(img, face):
    w, h = img.size; d = ImageDraw.Draw(img); rnd = random.Random(w * 7 + h)
    for _ in range(max(2, w * h // 220)):
        x, y = rnd.randrange(w), rnd.randrange(h); d.point((x, y), fill=(120, 110, 100, 255))
def car_body(mat, x0=3, z0=4, painted=False):
    W, L = 26, 56                                                                     # 차 폭 · 길이 (단위)
    X0, X1, Z0, Z1 = x0, x0 + W, z0, z0 + L
    m = mat if painted else hires(mat, weld_dots, faces=("north", "south", "east", "west", "up"))
    b = [Box((X0, 4, Z0 + 2), (X1, 6, Z1 - 2), m),                                      # 바닥판
         Box((X0, 6, Z0), (X1, 13, Z0 + 12), m), Box((X0, 6, Z1 - 11), (X1, 13, Z1), m),  # 앞 · 뒤 (보닛 · 트렁크)
         Box((X0, 6, Z0 + 12), (X0 + 1.2, 12, Z1 - 11), m), Box((X1 - 1.2, 6, Z0 + 12), (X1, 12, Z1 - 11), m),   # 문턱
         Box((X0 + 0.6, 13, Z0 + 16), (X0 + 2, 23, Z0 + 18), m), Box((X1 - 2, 13, Z0 + 16), (X1 - 0.6, 23, Z0 + 18), m),   # A 기둥
         Box((X0 + 0.6, 12, Z0 + 30), (X0 + 2, 23, Z0 + 32), m), Box((X1 - 2, 12, Z0 + 30), (X1 - 0.6, 23, Z0 + 32), m),   # B 기둥
         Box((X0 + 0.6, 13, Z1 - 15), (X0 + 2, 22, Z1 - 13), m), Box((X1 - 2, 13, Z1 - 15), (X1 - 0.6, 22, Z1 - 13), m),   # C 기둥
         Box((X0 + 1, 22.4, Z0 + 16), (X1 - 1, 24, Z1 - 13), m)]                          # 지붕
    if painted:
        b += [Box((X0 + 1.2, 13, Z0 + 18), (X1 - 1.2, 22.4, Z0 + 18.6), "car_glass"),                 # 앞 유리
              Box((X0 + 0.8, 13.4, Z0 + 18), (X0 + 1.2, 22, Z1 - 15), "car_glass"), Box((X1 - 1.2, 13.4, Z0 + 18), (X1 - 0.8, 22, Z1 - 15), "car_glass"),
              Box((X0 + 1.2, 13, Z1 - 15.6), (X1 - 1.2, 22, Z1 - 15), "car_glass"),
              Box((X0 + 1, 6, Z0 + 12), (X0 + 1.4, 12.4, Z1 - 11), mat), Box((X1 - 1.4, 6, Z0 + 12), (X1 - 1, 12.4, Z1 - 11), mat),   # 문
              Box((X0 + 2, 9, Z0 - 0.2), (X0 + 6, 11, Z0), "lens_white", glow=True), Box((X1 - 6, 9, Z0 - 0.2), (X1 - 2, 11, Z0), "lens_white", glow=True)]
        for zz in (Z0 + 6, Z1 - 12):
            for xx in (X0 - 0.4, X1 - 2.6):
                b.append(Box((xx, 0.6, zz), (xx + 3, 6.6, zz + 6), "tire"))
    return b
def jig():
    b = [Box((1, 0, 2), (31, 1.2, 62), "jig_blue"), Box((2, 1.2, 8), (30, 4, 10), "jig_blue"), Box((2, 1.2, 52), (30, 4, 54), "jig_blue")]
    for zz in (10, 30, 50):
        for xx in (1.5, 28.5): b.append(Box((xx, 1.2, zz), (xx + 2, 10, zz + 2), "steel_dark"))      # 고정 클램프 기둥
    return b
CAR_BIW = jig() + car_body("biw_steel")


# ------------------------------------------------------------------ 행거에 매달린 도장 차 (2×3×4칸): 천장 레일 + C 행거 두 개 + 바퀴 단 차
def hanger(mat):
    b = [Box((14, 44, 0), (18, 48, 64), "rail_steel"), Box((13, 43, 0), (19, 44, 64), "steel_dark")]
    for zz in (8, 50):
        b += [Box((14.5, 30, zz), (17.5, 43, zz + 4), "hanger_cream"),                            # 드롭
              Box((2, 30, zz), (30, 33, zz + 4), "hanger_cream"),                                  # 윗 가로대
              Box((0, 9, zz), (3, 33, zz + 4), "hanger_cream"), Box((29, 9, zz), (32, 33, zz + 4), "hanger_cream"),   # C 팔
              Box((0, 9, zz), (8, 11, zz + 4), "hanger_cream"), Box((24, 9, zz), (32, 11, zz + 4), "hanger_cream"),   # 받침 손
              Box((14, 40, zz + 1), (18, 42, zz + 3), "robot_yellow")]                             # 노란 모터
    car = car_body(mat, 3, 4, painted=True)
    for bx in car: bx.f[1] += 10; bx.t[1] += 10
    return b + car
CAR_HANGERS = {c: hanger(m) for c, m in (("white", "paint_white"), ("silver", "paint_silver"), ("navy", "paint_navy"), ("red", "paint_red"))}


# ------------------------------------------------------------------ 안전 펜스 (1×2칸): 노란 기둥 + 철망 판 (가운데, x 방향으로 이어짐)
def mesh(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    for x in range(0, w, 3): d.line((x, 0, x, h), fill=(60, 64, 70, 255))
    for y in range(0, h, 3): d.line((0, y, w, y), fill=(60, 64, 70, 255))
mesh_m = lambda: (lambda w, h, face, box, seed: _mesh(w, h, face))
def _mesh(w, h, face):
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0)); mesh(img, face); return img
_mesh_fn = lambda w, h, face, box, seed: _mesh(w, h, face)
_mesh_fn.hires = True
FENCE = [Box((0, 0, 7), (1.6, 30, 9), "fence_yellow"), Box((14.4, 0, 7), (16, 30, 9), "fence_yellow"),
         Box((1.6, 2, 7.8), (14.4, 29, 8.2), _mesh_fn, order=8),
         Box((0, 29, 7.2), (16, 30, 8.8), "fence_yellow"), Box((0, 0, 7.2), (16, 2, 8.8), "fence_yellow"),
         Box((0, 0, 5), (2.6, 0.6, 11), "steel_dark"), Box((13.4, 0, 5), (16, 0.6, 11), "steel_dark")]


# ------------------------------------------------------------------ 알루미늄 작업대 (2×2칸, 참고 17): 초록 판 · 아래 선반 · 뒤 틀 · 파란 부품통 판 · 위 등
def bins(img, face):
    w, h = img.size; d = ImageDraw.Draw(img); u = DH
    d.rectangle((0, 0, w, h), fill=(210, 214, 220, 255))
    for r in range(3):
        for c in range(int(w / (2.4 * u))):
            x, y = c * 2.4 * u + 0.3 * u, r * h / 3 + 0.4 * u
            d.rectangle((x, y, x + 2 * u, y + h / 3 - 1.2 * u), fill=(40, 90, 200, 255), outline=(20, 50, 130, 255))
BENCH = [Box((1, 0, 2), (31, 1, 14), "alu", faces=("up",))]
for xx in (1, 29.6):
    for zz in (2, 12.6): BENCH.append(Box((xx, 0, zz), (xx + 1.4, 13, zz + 1.4), "alu"))
BENCH += [Box((0.6, 13, 1.6), (31.4, 14, 14.4), "bench_green"), Box((1, 3, 2), (31, 3.6, 14), "alu"),
          Box((1, 14, 13), (2.2, 30, 14.2), "alu"), Box((29.8, 14, 13), (31, 30, 14.2), "alu"), Box((1, 29, 13), (31, 30, 14.2), "alu"),
          Box((2.2, 17, 13.4), (29.8, 26, 14), hires("panel_gray", bins)), Box((2.2, 16, 9), (29.8, 16.6, 13.4), "alu"),
          Box((3, 28.2, 9), (29, 29, 13), "lamp_lit", glow=True), Box((2, 29, 8.6), (30, 30, 13.4), "alu"),
          Box((5, 14, 4), (9, 15, 8), "case_teal"), Box((20, 14, 5), (26, 14.4, 10), "paper"), Box((12, 14, 6), (14, 16, 8), "robot_orange")]


# ------------------------------------------------------------------ 제어 패널 (1×2칸): 회색 함 + 화면 + 비상 정지 + 신호등 탑
def hmi(img, face):
    w, h = img.size; d = ImageDraw.Draw(img); u = DH
    d.rectangle((0, 0, w, h), fill=(16, 20, 26, 255))
    d.rectangle((0.5 * u, 0.5 * u, w - 0.5 * u, 1.6 * u), fill=(40, 120, 200, 255))
    for k in range(3):
        y = 2.2 * u + k * 1.4 * u
        d.rectangle((0.6 * u, y, w * (0.3 + 0.2 * k), y + 0.8 * u), fill=((60, 200, 90), (230, 190, 40), (60, 200, 90))[k] + (255,))
    d.rectangle((w * 0.62, 2.2 * u, w - 0.6 * u, h - 0.6 * u), fill=(30, 40, 52, 255), outline=(90, 110, 130, 255))
HMI = [Box((3, 0, 4), (13, 18, 12), "panel_gray"), Box((3.6, 18, 4.4), (12.4, 19, 11.6), "panel_gray"),
       Box((3.8, 11, 3.6), (12.2, 17, 4), hires("screen", hmi), glow={"north"}),
       Box((5, 7.4, 3.4), (7, 9.4, 4), "red_lit", glow=True), Box((9, 7, 3.6), (11, 9, 4), "safety_yellow"),
       Box((7.2, 19, 7.2), (8.8, 21, 8.8), "steel_dark"),
       Box((6.8, 21, 6.8), (9.2, 23, 9.2), "red_lit", glow=True), Box((6.8, 23, 6.8), (9.2, 25, 9.2), "lamp_amber", glow=True),
       Box((6.8, 25, 6.8), (9.2, 27, 9.2), "green", glow=True), Box((7.4, 27, 7.4), (8.6, 27.6, 8.6), "steel_dark")]


# ------------------------------------------------------------------ AGV (1칸): 낮은 주황 운반차 + 라이다 + 위 짐판(상자)
AGV = [Box((1.5, 0.4, 1), (14.5, 4.4, 15), "agv_body"), Box((1.2, 0, 1.4), (14.8, 0.8, 14.6), "robot_joint"),
       Box((2, 4.4, 1.5), (14, 5, 14.5), "steel_dark"), Box((7, 5, 1.6), (9, 6.4, 3.6), "robot_joint"),
       Box((1.5, 1.6, 0.8), (14.5, 2.2, 1), "lamp_lit", glow=True), Box((1.5, 1.6, 15), (14.5, 2.2, 15.2), "red_lit", glow=True),
       Box((3, 5, 5), (13, 11, 13), "cardboard"), Box((4, 11, 6), (10, 14, 11), "cardboard")]


# ------------------------------------------------------------------ 배관 랙 (1×2칸): 양옆 기둥 + 가로보 두 단 + x 방향 배관 6줄 (이어 놓으면 끝없이)
PIPE_RACK = [Box((7, 0, 1), (9, 30, 3), "steel_dark"), Box((7, 0, 13), (9, 30, 15), "steel_dark"),
             Box((6.6, 15, 0.6), (9.4, 16, 15.4), "steel_dark"), Box((6.6, 28, 0.6), (9.4, 29, 15.4), "steel_dark"),
             Box((6, 0, 0.4), (10, 0.6, 3.6), "concrete"), Box((6, 0, 12.4), (10, 0.6, 15.6), "concrete")]
for i, (z, mat, r) in enumerate(((3.6, "pipe_gray", 1.6), (7.4, "pipe_yellow", 1.2), (11, "pipe_blue", 1.6))):
    PIPE_RACK.append(Box((0, 16, z), (16, 16 + 2 * r, z + 2 * r), mat))
for i, (z, mat, r) in enumerate(((3.2, "pipe_red", 1.4), (7, "pipe_gray", 2.2), (12, "pipe_gray", 1.0))):
    PIPE_RACK.append(Box((0, 29, z), (16, 29 + 2 * r, z + 2 * r), mat))
PIPE_RACK += [Box((3, 15.6, 3.2), (4, 16.4, 13.6), "steel_dark"), Box((12, 15.6, 3.2), (13, 16.4, 13.6), "steel_dark")]   # 배관 받침


# ------------------------------------------------------------------ 병 묶음 컨베이어 (참고 10): 다리 · 벨트(x 방향) · 옆 가이드 · 6개들이 생수 묶음
def bottle_pack(x, y, z):
    b = [Box((x, y, z), (x + 4.4, y + 4.6, z + 3.2), "shrink_wrap")]
    for i in range(3):
        for j in range(2): b.append(Box((x + 0.5 + i * 1.4, y + 4.6, z + 0.5 + j * 1.4), (x + 1.3 + i * 1.4, y + 5.2, z + 1.3 + j * 1.4), "cap_blue"))
    return b
def conveyor(y, legs=True):
    b = [Box((0, y, 4), (16, y + 1, 12), "belt_dark"), Box((0, y - 1.2, 3.4), (16, y, 12.6), "steel_brushed"),
         Box((0, y + 1, 3.4), (16, y + 2.4, 4), "steel_brushed"), Box((0, y + 1, 12), (16, y + 2.4, 12.6), "steel_brushed")]
    if legs:
        for xx in (1, 13.6):
            b += [Box((xx, 0, 4.2), (xx + 1.4, y - 1.2, 5.6), "steel_brushed"), Box((xx, 0, 10.4), (xx + 1.4, y - 1.2, 11.8), "steel_brushed"),
                  Box((xx, 2, 5.6), (xx + 1.4, 2.6, 10.4), "steel_brushed")]
    b += bottle_pack(1.4, y + 1, 5.6) + bottle_pack(9.4, y + 1, 6.4)
    return b
CONVEYOR_LOW = conveyor(9)
CONVEYOR_HIGH = conveyor(24) + [Box((1, 12, 4.2), (15, 12.4, 11.8), "steel_brushed")]


# ------------------------------------------------------------------ 스테인리스 믹싱 탱크 (1×2칸): 팔각 몸통 · 원뿔 바닥 · 다리 · 위 모터 · 맨홀 · 계기
MIX_TANK = octagon(8, 8, 6.6, 6, 26, "stainless") + octagon(8, 8, 4.6, 4, 6, "stainless") + octagon(8, 8, 2, 2, 4, "stainless") + [
    Box((1.6, 0, 1.6), (2.8, 8, 2.8), "stainless"), Box((13.2, 0, 1.6), (14.4, 8, 2.8), "stainless"),
    Box((1.6, 0, 13.2), (2.8, 8, 14.4), "stainless"), Box((13.2, 0, 13.2), (14.4, 8, 14.4), "stainless"),
    Box((5.6, 26, 5.6), (10.4, 27, 10.4), "stainless"), Box((6.4, 27, 6.4), (9.6, 31, 9.6), "machine_blue"), Box((7, 31, 7), (9, 32, 9), "steel_dark"),
    Box((10.6, 26, 3), (13.6, 26.8, 6), "steel_dark"),                                  # 맨홀
    Box((6.6, 16, 1.2), (9.4, 18.8, 1.6), hires("paper", lambda img, f: ImageDraw.Draw(img).ellipse((1, 1, img.size[0] - 2, img.size[1] - 2), outline=(30, 30, 30, 255)))),
    Box((7.4, 2, 1.6), (8.6, 4, 8), "stainless")]                                      # 배출관


# ------------------------------------------------------------------ 철강: 노란 롤러 컨베이어 (1칸, z 방향으로 이어짐) · H빔 실린 것 · 강판 코일
def roller(beam=False):
    b = [Box((0.6, 0, 0), (2.4, 8, 16), "roller_yellow"), Box((13.6, 0, 0), (15.4, 8, 16), "roller_yellow"),
         Box((0.6, 0, 6), (15.4, 1, 10), "roller_yellow")]
    for zz in (1.5, 5.5, 9.5, 13.5): b.append(Box((2.4, 6.4, zz), (13.6, 8, zz + 1.6), "roller_gray"))
    if beam:
        b += [Box((4, 8, 0), (12, 8.8, 16), "beam_steel"), Box((7.4, 8.8, 0), (8.6, 15.2, 16), "beam_steel"), Box((4, 15.2, 0), (12, 16, 16), "beam_steel")]
    return b
ROLLER, ROLLER_BEAM = roller(), roller(True)
COIL = [Box((2, 0, 3), (14, 2, 13), "beam_steel"), Box((2, 2, 3), (3.4, 5, 13), "beam_steel"), Box((12.6, 2, 3), (14, 5, 13), "beam_steel"),
        Box((3, 2, 4.8), (13, 13.2, 11.2), "coil_steel"), Box((3, 4, 2.2), (13, 11.2, 13.8), "coil_steel"),
        Box((3, 3, 3.2), (13, 12.2, 12.8), "coil_steel"), Box((2.8, 6.2, 6.6), (13.2, 9.2, 9.4), "steel_dark")]   # 가운데 구멍


# ------------------------------------------------------------------ 플라스틱 압출 라인 (참고 12 · 13): 압출기 (1×2×2) · 냉각 수조 (1칸, z 로 이어짐) · 인취기 (1칸)
EXTRUDER = [Box((1, 0, 1), (15, 13, 31), "machine_blue"), Box((1.6, 2, 0.6), (14.4, 11, 1), hires("panel_gray", hmi)),
            Box((3, 13, 3), (13, 16, 26), "steel_dark"), Box((5.6, 16, 4), (10.4, 20, 30), "chrome")] + [
            Box((5.2, 16.4, 6 + 4 * k), (10.8, 19.6, 7.2 + 4 * k), "red_lit") for k in range(6)] + [            # 히터 띠
            Box((4, 20, 22), (12, 22, 28), "machine_blue"), Box((3, 22, 21), (13, 28, 29), "machine_blue"), Box((2, 28, 20), (14, 31, 30), "machine_blue"),   # 호퍼
            Box((6, 16, 30), (10, 18, 32), "chrome"), Box((2, 13, 26), (14, 20, 31), "robot_yellow")]       # 다이 · 기어박스
COOL_BATH = [Box((1, 0, 0.5), (2.2, 9, 1.7), "machine_blue"), Box((13.8, 0, 0.5), (15, 9, 1.7), "machine_blue"),
             Box((1, 0, 14.3), (2.2, 9, 15.5), "machine_blue"), Box((13.8, 0, 14.3), (15, 9, 15.5), "machine_blue"),
             Box((1, 9, 0), (15, 10, 16), "machine_blue"), Box((1, 10, 0), (2, 14, 16), "machine_blue"), Box((14, 10, 0), (15, 14, 16), "machine_blue"),
             Box((2, 10, 0), (14, 12.6, 16), "water_tank"), Box((6.6, 12.6, 0), (9.4, 13.4, 16), "profile_white")]
HAULOFF = [Box((1, 0, 2), (15, 10, 14), "machine_blue"), Box((2, 10, 2.5), (14, 13, 13.5), "robot_yellow"), Box((2, 15, 2.5), (14, 18, 13.5), "robot_yellow"),
           Box((3, 13, 0), (13, 15, 16), "rubber"), Box((6.6, 13.2, 0), (9.4, 14.8, 16), "profile_white"), Box((4, 18, 6), (12, 20, 10), "steel_dark")]


# ------------------------------------------------------------------ 전자: SMT 실장기 (1×2×2, z 로 이어지는 레일) / 제약: 타정기 (1×2) · 블리스터 포장기 (1×1×2)
SMT = [Box((0.5, 0, 1), (15.5, 14, 31), "machine_beige"), Box((0.5, 14, 1), (15.5, 22, 31), "machine_beige", faces=("east", "west", "up")),
       Box((0.5, 14, 1), (15.5, 22, 2), "dark_window", order=8), Box((0.5, 14, 30), (15.5, 22, 31), "dark_window", order=8),
       Box((1, 15, 4), (15, 21, 27), "guard_glass", faces=("east", "west"), order=8),
       Box((3, 14, 8), (13, 18, 24), "steel_dark"), Box((6, 18, 12), (10, 21, 20), "robot_joint"),
       Box((0, 11, 0), (16, 12, 32), "chrome", faces=("up", "east", "west")), Box((2, 12, 0), (14, 12.3, 32), "green"),     # 레일 + 기판
       Box((14.4, 6, 3), (15.6, 12, 9), hires("screen", hmi, faces=("east",)), glow={"east"}),
       Box((2, 22, 26), (3.6, 28, 27.6), "steel_dark"), Box((1.8, 24, 25.8), (3.8, 26, 27.8), "green", glow=True), Box((1.8, 26, 25.8), (3.8, 28, 27.8), "lamp_amber", glow=True)]
TABLET_PRESS = [Box((2, 0, 2), (14, 12, 14), "stainless"), Box((2, 12, 2), (14, 22, 14), "guard_glass", order=8),
                Box((4, 13, 4), (12, 15, 12), "chrome")] + octagon(8, 8, 3.4, 15, 20, "stainless") + [
                Box((5, 22, 5), (11, 24, 11), "stainless"), Box((6, 24, 6), (10, 30, 10), "stainless"), Box((5, 30, 5), (11, 31, 11), "stainless"),
                Box((3, 4, 1.6), (9, 9, 2), hires("screen", hmi), glow={"north"})]
BLISTER = [Box((1, 0, 1), (15, 10, 31), "stainless"), Box((1, 10, 1), (15, 16, 31), "guard_glass", order=8),
           Box((2, 10, 2), (14, 11, 30), "chrome"), Box((5, 11, 4), (11, 12, 28), "paper")] + [
           Box((4, 12, 6 + 4 * k), (12, 13.5, 8.4 + 4 * k), "chrome") for k in range(5)] + [
           Box((3, 16, 3), (13, 22, 9), "stainless"), Box((5, 16, 22), (11, 22, 28), "chrome"),                  # 호퍼 · 호일 롤
           Box((15, 4, 12), (15.4, 9, 20), hires("screen", hmi, faces=("east",)), glow={"east"})]


# ------------------------------------------------------------------ 박스 트럭 (2×2×5칸): 파란 운전석 + 흰 화물칸 (정면 = 북쪽)
TRUCK = [Box((3, 4, 2), (29, 22, 18), "truck_cab"), Box((4, 14, 1.6), (28, 21, 2), "car_glass"), Box((3, 4, 1.6), (29, 7, 2), "chrome"),
         Box((3.4, 8, 1.4), (7, 10, 1.6), "lens_white", glow=True), Box((25, 8, 1.4), (28.6, 10, 1.6), "lens_white", glow=True),
         Box((2, 4, 19), (30, 30, 78), hires("truck_white", lambda img, f: ImageDraw.Draw(img).rectangle((0, img.size[1] * 0.78, img.size[0], img.size[1] * 0.86), fill=(40, 80, 150, 255)), faces=("east", "west"))),
         Box((1, 2.6, 18), (31, 4, 79), "steel_dark"), Box((2, 4, 78), (30, 30, 78.4), "steel_dark")]
for zz in (6, 52, 66):
    for xx in (1, 28): TRUCK.append(Box((xx, 0, zz), (xx + 3, 7, zz + 7), "tire"))


# ------------------------------------------------------------------ 산업단지 안내판 (5×3칸): 단지 지도 + 분야 범례 6
SECT = [("자동차", (232, 116, 28)), ("철강", (110, 116, 126)), ("화학 · 에너지", (200, 60, 50)), ("식품", (70, 170, 90)), ("전자", (40, 100, 200)), ("제약", (150, 110, 190))]
def park_board(img, face):
    w, h = img.size; u = DH; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(240, 242, 238, 255))
    d.rectangle((0, 0, w, 9 * u), fill=(24, 60, 110, 255))
    txt(img, "산업단지 안내도", w * 0.36, 4.5 * u, 6 * u, (255, 255, 255, 255), maxw=w * 0.6)
    txt(img, "INDUSTRIAL COMPLEX", w * 0.8, 4.5 * u, 2.6 * u, (190, 210, 236, 255), fname="sans_bold", maxw=w * 0.34)
    mx0, my0, mx1, my1 = 3 * u, 12 * u, w * 0.58, h - 3 * u
    road = 5 * u                                                                     # 아래 단지 진입로 띠 (현위치)
    d.rectangle((mx0, my0, mx1, my1), fill=(214, 218, 210, 255))
    cols, rows = 4, 3; cw, rh = (mx1 - mx0) / cols, (my1 - my0 - road) / rows
    for r in range(rows):
        for c in range(cols):
            x0, y0 = mx0 + c * cw + 1.2 * u, my0 + r * rh + 1.2 * u
            k = (r * cols + c * 5) % 6
            d.rectangle((x0, y0, x0 + cw - 2.4 * u, y0 + rh - 2.4 * u), fill=SECT[k][1] + (255,))
    d.rectangle((mx0, my1 - road, mx1, my1), fill=(250, 250, 250, 255))
    tx = mx0 + 3 * u
    d.polygon([(tx, my1 - road + 0.8 * u), (tx - 1.6 * u, my1 - 0.8 * u), (tx + 1.6 * u, my1 - 0.8 * u)], fill=(220, 30, 30, 255))
    txt(img, "현위치", tx + 2.6 * u, my1 - road / 2, 3 * u, (200, 20, 20, 255), anchor="lm", maxw=12 * u)
    lx = w * 0.62; step = (my1 - my0) / 6
    for i, (nm, col) in enumerate(SECT):                                             # 범례 (요구 #184 글씨 크기)
        y = my0 + i * step
        d.rectangle((lx, y + step * 0.15, lx + 4 * u, y + step * 0.85), fill=col + (255,))
        txt(img, nm, lx + 6 * u, y + step / 2, min(3.4 * u, step * 0.72), (30, 34, 40, 255), anchor="lm", maxw=w - lx - 8 * u)
PARK_SIGN = [Box((2, 14, 7), (78, 46, 9), hires("paint_white", park_board, faces=("north", "south"))),
             Box((2, 46, 6.6), (78, 47.5, 9.4), "steel_dark"), Box((2, 12.6, 6.6), (78, 14, 9.4), "steel_dark"),
             Box((6, 0, 6.4), (9, 14, 9.6), "steel_dark"), Box((71, 0, 6.4), (74, 14, 9.6), "steel_dark"),
             Box((4, 0, 4.4), (11, 1, 11.6), "concrete"), Box((69, 0, 4.4), (76, 1, 11.6), "concrete")]

ALL19 = [
    ("robot_arm_orange", ROBOT_ORANGE, (1, 2, 1), "", "산업용 로봇 팔 (주황)", "Industrial Robot Arm (Orange)", "facility"),
    ("robot_arm_yellow", ROBOT_YELLOW, (1, 2, 1), "", "산업용 로봇 팔 (노랑)", "Industrial Robot Arm (Yellow)", "facility"),
    ("robot_arm_white", ROBOT_WHITE, (1, 2, 1), "", "클린룸 로봇 팔 (흰색)", "Cleanroom Robot Arm", "facility"),
    ("car_body_jig", CAR_BIW, (2, 2, 4), "", "용접 지그 위 맨 차체", "Body-in-White on Jig", "facility"),
    ("car_hanger_white", CAR_HANGERS["white"], (2, 3, 4), "minecraft:translucent", "행거에 매달린 차 (흰색)", "Hanger Car (White)", "facility"),
    ("car_hanger_silver", CAR_HANGERS["silver"], (2, 3, 4), "minecraft:translucent", "행거에 매달린 차 (은색)", "Hanger Car (Silver)", "facility"),
    ("car_hanger_navy", CAR_HANGERS["navy"], (2, 3, 4), "minecraft:translucent", "행거에 매달린 차 (남색)", "Hanger Car (Navy)", "facility"),
    ("car_hanger_red", CAR_HANGERS["red"], (2, 3, 4), "minecraft:translucent", "행거에 매달린 차 (빨강)", "Hanger Car (Red)", "facility"),
    ("safety_fence", FENCE, (1, 2, 1), "minecraft:cutout", "공장 안전 펜스", "Factory Safety Fence", "facility"),
    ("alu_workbench", BENCH, (2, 2, 1), "", "알루미늄 조립 작업대", "Aluminum Assembly Bench", "facility"),
    ("hmi_panel", HMI, (1, 2, 1), "", "라인 제어 패널", "Line Control Panel (HMI)", "facility"),
    ("agv_cart", AGV, (1, 1, 1), "", "무인 운반차 (AGV)", "AGV Cart", "facility"),
    ("pipe_rack", PIPE_RACK, (1, 2, 1), "", "배관 랙", "Pipe Rack", "facility"),
    ("bottle_conveyor", CONVEYOR_LOW, (1, 1, 1), "", "생수 묶음 컨베이어", "Bottle Pack Conveyor", "facility"),
    ("bottle_conveyor_high", CONVEYOR_HIGH, (1, 2, 1), "", "높은 생수 묶음 컨베이어", "Elevated Bottle Pack Conveyor", "facility"),
    ("mixing_tank", MIX_TANK, (1, 2, 1), "", "스테인리스 믹싱 탱크", "Stainless Mixing Tank", "facility"),
    ("roller_conveyor", ROLLER, (1, 1, 1), "", "롤러 컨베이어", "Roller Conveyor", "facility"),
    ("roller_conveyor_beam", ROLLER_BEAM, (1, 1, 1), "", "H빔 실린 롤러 컨베이어", "Roller Conveyor with H-Beam", "facility"),
    ("steel_coil", COIL, (1, 1, 1), "", "강판 코일", "Steel Coil", "facility"),
    ("extruder", EXTRUDER, (1, 2, 2), "", "플라스틱 압출기", "Plastic Extruder", "facility"),
    ("cooling_bath", COOL_BATH, (1, 1, 1), "minecraft:translucent", "압출 냉각 수조", "Extrusion Cooling Bath", "facility"),
    ("haul_off", HAULOFF, (1, 2, 1), "", "인취기", "Haul-off Unit", "facility"),
    ("smt_machine", SMT, (1, 2, 2), "minecraft:translucent", "SMT 실장기", "SMT Pick-and-Place", "facility"),
    ("tablet_press", TABLET_PRESS, (1, 2, 1), "minecraft:translucent", "정제 타정기", "Tablet Press", "facility"),
    ("blister_packer", BLISTER, (1, 2, 2), "minecraft:translucent", "블리스터 포장기", "Blister Packer", "facility"),
    ("box_truck", TRUCK, (2, 2, 5), "", "박스 트럭", "Box Truck", "vehicle"),
    ("park_sign", PARK_SIGN, (5, 3, 1), "", "산업단지 안내판", "Industrial Complex Sign", "sign"),
]

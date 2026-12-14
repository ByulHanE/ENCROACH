"""21차 오브젝트 (요구 #203 새솔빛여자고등학교 · 민트숲약국) — 전부 오리지날 (학교 · 약국 이름과 로고는 이 건축물용으로 새로 만든 것).
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽)."""
import math
from PIL import Image, ImageDraw
from core import Box, MATS, solid, octagon
import specs2, specs6, specs8, specs11, specs16, specs17, specs20                                         # 재질
from specs17 import hires, txt

REF = "/home/claude/encroach/tools/reference"
LOGO_SCHOOL = f"{REF}/07_새솔빛여고/로고/07_학교로고_엠블럼.png"
LOGO_SCHOOL_H = f"{REF}/07_새솔빛여고/로고/08_학교로고_가로형.png"
LOGO_PH = f"{REF}/08_민트숲약국/로고/04_약국로고_엠블럼.png"
SIGN_PH = f"{REF}/08_민트숲약국/로고/05_약국간판_가로형.png"

MATS.update({
    "board_green": solid((38, 64, 52), 3, 0.92, 0.0), "chalk_tray": solid((150, 152, 150), 3, 0.86, 0.01),
    "locker_gray": solid((118, 128, 138), 3, 0.86, 0.02, brushed=True), "locker_dark": solid((70, 76, 84), 2, 0.9, 0.0),
    "piano_black": solid((14, 14, 16), 1, 0.96, 0.0), "piano_key": solid((240, 238, 230), 1, 0.98, 0.0),
    "speaker_black": solid((28, 28, 30), 2, 0.92, 0.0), "speaker_cone": solid((52, 52, 56), 2, 0.95, 0.0),
    "plaque_white": solid((246, 246, 242), 1, 0.96, 0.0), "navy_trim": solid((30, 56, 96), 2, 0.92, 0.0),
    "mint": solid((52, 142, 124), 3, 0.9, 0.0), "mint_light": solid((150, 214, 196), 2, 0.92, 0.0),
    "shelf_white": solid((236, 236, 232), 2, 0.92, 0.0), "promo_yellow": solid((244, 200, 60), 2, 0.94, 0.0),
    "promo_pink": solid((236, 140, 168), 2, 0.94, 0.0), "machine_white": solid((228, 230, 232), 2, 0.92, 0.0),
    "frame_gold": solid((190, 156, 80), 3, 0.86, 0.0),
})


def paste_img(path, pad=0.0, bg=None):
    """그림 파일을 면 크기에 맞춰 붙임 (비율 유지, pad = 둘레 여백 비율)"""
    src = Image.open(path).convert("RGBA")
    def fn(img, face):
        w, h = img.size
        if bg: img.paste(bg + (255,), (0, 0, w, h))
        aw, ah = w * (1 - 2 * pad), h * (1 - 2 * pad)
        s = min(aw / src.width, ah / src.height)
        im = src.resize((max(1, int(src.width * s)), max(1, int(src.height * s))), Image.LANCZOS)
        img.alpha_composite(im, ((w - im.width) // 2, (h - im.height) // 2))
    return fn


# ------------------------------------------------------------------ 새솔빛여고: 교표 (3×3, 투명 둘레) · 현판 (8×2) · 칠판 (4×2) · 사물함 · 그랜드 피아노 · 스피커
MATS.update({"alu_frame": solid((176, 180, 184), 3, 0.84, 0.01, brushed=True), "felt_eraser": solid((60, 66, 120), 3, 0.92, 0.0),
             "chalk_w": solid((244, 244, 238), 1, 0.98, 0.0), "chalk_y": solid((246, 220, 96), 1, 0.98, 0.0), "chalk_p": solid((236, 150, 170), 1, 0.98, 0.0),
             "magnet_r": solid((210, 52, 48), 1, 0.95, 0.0), "magnet_b": solid((48, 96, 200), 1, 0.95, 0.0), "magnet_y": solid((240, 200, 40), 1, 0.95, 0.0),
             "grille": solid((34, 34, 36), 2, 0.95, 0.0), "piano_brass": solid((196, 158, 72), 3, 0.84, 0.0, brushed=True),
             "piano_red": solid((120, 26, 30), 2, 0.92, 0.0)})
SCH_EMBLEM = ([Box((0, 0, 14.2), (48, 48, 15.6), hires((0, 0, 0, 0), paste_img(LOGO_SCHOOL), faces=("north", "south")), faces=("north", "south"))]
              + [Box((x - 1.2, y - 1.2, 15.6), (x + 1.2, y + 1.2, 16), "chrome") for x, y in ((24, 44), (24, 4), (4, 24), (44, 24))])   # 벽 고정 볼트 4개 (둘레 띠 뒤)
SCH_PLAQUE = ([Box((1.5, 2.5, 13.4), (126.5, 29.5, 14.6), hires("plaque_white", paste_img(LOGO_SCHOOL_H, 0.03, (250, 250, 246)), faces=("north",)))]
              + [Box((0, 1, 14.6), (128, 31, 16), "navy_trim"),                                                            # 뒤판
                 Box((0, 1, 13), (128, 2.5, 14.6), "navy_trim"), Box((0, 29.5, 13), (128, 31, 14.6), "navy_trim"),          # 위아래 테
                 Box((0, 2.5, 13), (1.5, 29.5, 14.6), "navy_trim"), Box((126.5, 2.5, 13), (128, 29.5, 14.6), "navy_trim"),  # 좌우 테
                 Box((2, 30.6, 12.8), (126, 31.2, 13.4), "piano_brass"), Box((2, 0.8, 12.8), (126, 1.4, 13.4), "piano_brass")]   # 금색 가는 선
              + [Box((x - 1, y - 1, 12.6), (x + 1, y + 1, 13.4), "chrome") for x in (5, 123) for y in (6, 26)])                 # 모서리 볼트 캡


def board_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(38, 64, 52, 255))
    import random as _r; rnd = _r.Random(7)
    for k in range(40):                                                                 # 지운 분필 얼룩
        x, y = rnd.uniform(0, w), rnd.uniform(0, h); r = rnd.uniform(w * 0.01, w * 0.05)
        d.ellipse((x - r * 2, y - r * 0.4, x + r * 2, y + r * 0.4), fill=(48, 76, 62, 255))
    d.line((w * 0.62, h * 0.06, w * 0.62, h * 0.94), fill=(200, 200, 190, 255), width=max(1, w // 300))   # 가운데 나눔 선
    txt(img, "11월 29일 (일)", w * 0.84, h * 0.1, h * 0.06, (236, 236, 226, 255), maxw=w * 0.3)
    txt(img, "주번: 3번 · 17번", w * 0.84, h * 0.2, h * 0.05, (236, 236, 226, 255), maxw=w * 0.3)
    txt(img, "D-30", w * 0.84, h * 0.36, h * 0.12, (250, 214, 90, 255))
    txt(img, "수행평가 제출", w * 0.84, h * 0.52, h * 0.05, (240, 160, 170, 255), maxw=w * 0.3)
    txt(img, "y = ax² + bx + c", w * 0.3, h * 0.2, h * 0.08, (240, 240, 232, 255), maxw=w * 0.5)
    txt(img, "x = (−b ± √D) / 2a", w * 0.3, h * 0.36, h * 0.07, (240, 240, 232, 255), maxw=w * 0.5)
    d.arc((w * 0.12, h * 0.48, w * 0.48, h * 1.1), 200, 340, fill=(246, 220, 96, 255), width=max(1, w // 200))
    d.line((w * 0.1, h * 0.84, w * 0.5, h * 0.84), fill=(230, 230, 220, 255), width=max(1, w // 300))
    d.line((w * 0.3, h * 0.46, w * 0.3, h * 0.9), fill=(230, 230, 220, 255), width=max(1, w // 300))
CLASS_BOARD = ([Box((1, 6.6, 14.6), (63, 29.4, 15.4), hires("board_green", board_face, faces=("north",))), Box((0, 5, 15.4), (64, 31, 16), "alu_frame")]
               + [Box((0, 29.4, 14.2), (64, 31, 15.4), "alu_frame"), Box((0, 5.8, 14.2), (1, 29.4, 15.4), "alu_frame"), Box((63, 5.8, 14.2), (64, 29.4, 15.4), "alu_frame")]
               + [Box((0, 5, 12.4), (64, 5.8, 15.4), "alu_frame"), Box((0, 5.8, 12.4), (64, 6.6, 12.9), "alu_frame")]          # 분필 받침
               + [Box((x, 5.8, 13), (x + 2.2, 6.4, 13.6), m) for x, m in ((8, "chalk_w"), (11, "chalk_y"), (13.6, "chalk_w"), (41, "chalk_p"), (44, "chalk_w"))]
               + [Box((22, 5.8, 12.9), (27, 7.2, 14.6), "felt_eraser"), Box((22, 7.2, 12.9), (27, 7.8, 14.6), "oak_veneer" if "oak_veneer" in MATS else "wood")]
               + [Box((x, y, 14.1), (x + 1.4, y + 1.4, 14.6), m) for x, y, m in ((34, 26, "magnet_r"), (37, 26, "magnet_b"), (52, 12, "magnet_y"), (55, 12, "magnet_r"))]
               + [Box((40, 18, 14.4), (46, 25, 14.6), "paper"), Box((48, 18.6, 14.4), (53.5, 25, 14.6), "paper")])               # 붙인 안내문 두 장


def locker_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img); lw = max(1, w // 80)
    for c in range(2):
        for r in range(3):
            x0, y0 = w * c / 2, h * r / 3
            d.rectangle((x0 + lw, y0 + lw, x0 + w / 2 - lw, y0 + h / 3 - lw), outline=(62, 68, 76, 255), width=lw)
            for v in range(4): d.rectangle((x0 + w * 0.08, y0 + h * (0.035 + 0.03 * v), x0 + w * 0.34, y0 + h * (0.045 + 0.03 * v)), fill=(70, 76, 84, 255))
            d.rectangle((x0 + w * 0.12, y0 + h * 0.2, x0 + w * 0.3, y0 + h * 0.26), fill=(236, 236, 228, 255))      # 이름표
            txt(img, f"{r * 2 + c + 1:02d}", x0 + w * 0.21, y0 + h * 0.23, h * 0.045, (40, 40, 40, 255))
LOCKER = ([Box((0.5, 1.5, 6.4), (15.5, 30, 16), "locker_gray"), Box((0.6, 1.6, 6), (15.4, 29.9, 6.4), hires("locker_gray", locker_face, faces=("north",)))]
          + [Box((0.3, 30, 5.6), (15.7, 31.4, 16), "locker_dark"), Box((0.5, 0, 6.6), (15.5, 1.5, 15.6), "locker_dark")]              # 윗 마감 · 걸레받이
          + [Box((x, 2 + r * 9.5 + 3.4, 5.4), (x + 0.8, 2 + r * 9.5 + 6.4, 6), "chrome") for x in (6.2, 14) for r in range(3)]         # 손잡이 6개
          + [Box((x, 2 + r * 9.5 + 4.4, 5.6), (x + 1.2, 2 + r * 9.5 + 5.4, 6), "black") for x in (4.4, 12.2) for r in range(3)])      # 자물쇠 구멍


def _piano_shape():
    """그랜드 피아노 (2×1×2, 정면 = 북쪽 건반): 오른쪽 곡선 옆판 · 열린 뚜껑 · 보면대 · 다리 셋 · 페달 · 건반"""
    out = []
    z0, z1 = 7.0, 31.0
    for k in range(12):                                                                 # 몸통: 뒤로 갈수록 오른쪽이 휘어 좁아짐
        za, zb = z0 + (z1 - z0) * k / 12, z0 + (z1 - z0) * (k + 1) / 12
        t = (k + 0.5) / 12
        xr = 31 - 15 * math.sin(t * math.pi / 2) ** 2.2
        if k >= 10: xr = min(xr, 18 - (k - 10) * 3)
        xl = 1 if k < 11 else 3
        out.append(Box((xl, 9.6, za), (xr, 14, zb), "piano_black"))
        out.append(Box((xl + 0.8, 13.4, za), (xr - 0.8, 13.6, zb), "piano_brass", faces=("up",)))      # 안쪽 금색 프레임 (뚜껑 틈으로 보임)
    out += [Box((1, 9.6, 1.4), (31, 14, 7), "piano_black"),                             # 건반 받침 몸통
            Box((1, 8.6, 1.2), (31, 9.6, 6.6), "piano_black"),
            Box((1, 10.4, 0.6), (3, 13.2, 6.6), "piano_black"), Box((29, 10.4, 0.6), (31, 13.2, 6.6), "piano_black"),   # 건반 양옆 볼
            Box((3, 10.6, 1.0), (29, 11.4, 6.0), hires("piano_key", keys_top, faces=("up", "north"))),                   # 건반 (흰·검은)
            Box((3, 11.4, 4.8), (29, 13.2, 6.6), "piano_black"),                            # 건반 뚜껑 접힘
            Box((3, 11.6, 4.4), (29, 12.0, 4.8), "piano_red")]                               # 붉은 펠트 띠
    for st in range(4):                                                                 # 보면대 (뒤로 기움)
        out.append(Box((6, 14 + st * 1.6, 8.2 + st * 0.5), (26, 15.6 + st * 1.6, 8.8 + st * 0.5), "piano_black"))
    out.append(Box((8, 14.2, 7.6), (24, 14.8, 8.6), "piano_black"))
    for k in range(12):                                                                 # 닫힌 뚜껑: 몸통 곡선을 그대로 따라감 + 앞 덮개(접힌 판)
        za, zb = z0 + (z1 - z0) * k / 12, z0 + (z1 - z0) * (k + 1) / 12
        t = (k + 0.5) / 12
        xr = 31 - 15 * math.sin(t * math.pi / 2) ** 2.2
        if k >= 10: xr = min(xr, 18 - (k - 10) * 3)
        out.append(Box((1 if k < 11 else 3, 14, za), (xr + 0.2, 14.7, zb), "piano_black"))
    out += [Box((1, 14.7, 9), (29, 15.1, 13), "piano_black"),                             # 앞 덮개 (접혀 겹친 판)
            Box((2, 14.75, 13.6), (3.4, 15.0, 15.2), "piano_brass"), Box((2, 14.75, 24.6), (3.4, 15.0, 26.2), "piano_brass"),   # 경첩
            Box((10, 14.7, 16), (18, 14.8, 22), "paper")]                                 # 뚜껑 위 악보
    for (x, z) in ((3, 3.4), (27, 3.4), (5, 26)):                                       # 다리 셋 + 바퀴
        out += [Box((x, 1.2, z), (x + 2.4, 8.6, z + 2.4), "piano_black"), Box((x - 0.3, 6.6, z - 0.3), (x + 2.7, 8.6, z + 2.7), "piano_black"),
                Box((x + 0.4, 0, z + 0.4), (x + 2, 1.2, z + 2), "piano_brass")]
    out += [Box((14.6, 1.6, 4.4), (17.4, 8.6, 5.4), "piano_black"), Box((13, 1.4, 4), (19, 2.4, 6), "piano_black")]   # 페달 리라
    out += [Box((x, 1.6, 2.6), (x + 1.2, 2.2, 4.4), "piano_brass") for x in (13.6, 15.4, 17.2)]                   # 페달 셋
    return out


def keys_top(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(244, 242, 234, 255))
    n = 36
    for i in range(n + 1): d.line((w * i / n, 0, w * i / n, h), fill=(150, 150, 146, 255), width=1)
    if face == "up":
        for i in range(n):
            if i % 7 in (0, 1, 3, 4, 5):
                x = w * (i + 0.68) / n
                d.rectangle((x, 0, x + w * 0.62 / n, h * 0.6), fill=(18, 18, 20, 255))
PIANO = _piano_shape()


def grille_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(30, 30, 32, 255))
    step = max(2, w // 40)
    for y in range(0, h, step):
        for x in range(0, w, step): d.point((x, y), fill=(52, 52, 56, 255))
    for cy, r in ((h * 0.22, w * 0.36), (h * 0.58, w * 0.36)):                           # 우퍼 둘 (테두리 · 콘 · 먼지 덮개)
        cx = w / 2
        d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(20, 20, 22, 255), outline=(80, 80, 86, 255), width=max(1, w // 60))
        d.ellipse((cx - r * 0.78, cy - r * 0.78, cx + r * 0.78, cy + r * 0.78), fill=(42, 42, 46, 255))
        for k in range(1, 4): d.ellipse((cx - r * 0.78 * k / 4, cy - r * 0.78 * k / 4, cx + r * 0.78 * k / 4, cy + r * 0.78 * k / 4), outline=(56, 56, 60, 255), width=1)
        d.ellipse((cx - r * 0.2, cy - r * 0.2, cx + r * 0.2, cy + r * 0.2), fill=(70, 70, 74, 255))
    cx, cy, r = w / 2, h * 0.84, w * 0.14                                                # 트위터 (나팔)
    d.rectangle((cx - r * 2, cy - r, cx + r * 2, cy + r), fill=(18, 18, 20, 255), outline=(80, 80, 86, 255), width=1)
    d.ellipse((cx - r * 0.6, cy - r * 0.6, cx + r * 0.6, cy + r * 0.6), fill=(90, 90, 96, 255))
    d.rectangle((w * 0.4, h * 0.95, w * 0.6, h * 0.98), fill=(180, 180, 186, 255))       # 이름판
SPEAKER = ([Box((2, 2, 4.6), (14, 31, 14), "speaker_black"), Box((2.4, 2.4, 4.2), (13.6, 30.6, 4.6), hires("grille", grille_face, faces=("north",)))]
           + [Box((1.6, 2, 4.4), (2.2, 31, 14), "speaker_black"), Box((13.8, 2, 4.4), (14.4, 31, 14), "speaker_black"),   # 둥근 모서리 느낌 덧판
              Box((2, 31, 5), (14, 31.4, 13.6), "speaker_black"), Box((5, 30.6, 13.6), (11, 31.6, 14.4), "chrome")]         # 손잡이
           + [Box((x, 0, z), (x + 2, 2, z + 2), "rubber") for x in (3, 11) for z in (5.5, 11.5)]                             # 받침 발
           + [Box((6, 6, 14), (10, 9, 14.6), "chrome"), Box((7, 7, 14.6), (9, 8, 15.2), "black")])                           # 뒤 단자


# ------------------------------------------------------------------ 민트숲약국: 가로 간판 (6×1) · 로고 (2×2) · '약' 원형 돌출 간판 · 약 진열 선반 · 원통 홍보대 · 약 포장기 · 면허 액자
PH_SIGN = ([Box((1, 1.2, 12.4), (95, 14.8, 13.2), hires("mint", paste_img(SIGN_PH, 0.0, (50, 142, 124)), faces=("north",)), glow={"north"})]
           + [Box((0, 0, 12), (96, 1.2, 16), "chrome"), Box((0, 14.8, 12), (96, 16, 16), "chrome"),                      # 라이트박스 테
              Box((0, 1.2, 12), (1, 14.8, 16), "chrome"), Box((95, 1.2, 12), (96, 14.8, 16), "chrome"),
              Box((1, 1.2, 13.2), (95, 14.8, 16), "mint")])
PH_EMBLEM = ([Box((0.5, 0.5, 14.4), (31.5, 31.5, 15.4), hires((0, 0, 0, 0), paste_img(LOGO_PH, 0.02), faces=("north",)), faces=("north", "south"), glow={"north"})]
             + [Box((x - 0.8, y - 0.8, 15.4), (x + 0.8, y + 0.8, 16), "chrome") for x in (5, 27) for y in (5, 27)])


def yak_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.ellipse((0, 0, w - 1, h - 1), fill=(250, 250, 248, 255))
    d.ellipse((w * 0.07, h * 0.07, w * 0.93, h * 0.93), outline=(50, 142, 124, 255), width=max(2, w // 16))
    txt(img, "약", w / 2, h / 2, h * 0.56, (50, 142, 124, 255))
YAK_SIGN = ([Box((7.2, 1, 1.5), (8.8, 13, 13.5), hires((0, 0, 0, 0), yak_face, faces=("east", "west")), faces=("east", "west"), glow={"east", "west"})]
            + [Box((7.4, 6.4, 1), (8.6, 7.6, 1.5), "mint"), Box((7.4, 6.4, 13.5), (8.6, 7.6, 14), "mint"),               # 테 두께 (앞뒤 끝)
               Box((7.4, 13, 7), (8.6, 13.6, 8), "mint"), Box((7.4, 0.4, 7), (8.6, 1, 8), "mint")]
            + [Box((7.6, 14.2, 3), (8.4, 15, 16), "steel_dark"), Box((7, 13.2, 15), (9, 16, 16), "steel_dark"),           # 벽에서 나온 팔 + 벽 판
               Box((7.8, 13.6, 4), (8.2, 14.2, 4.6), "chrome"), Box((7.8, 13.6, 11.4), (8.2, 14.2, 12), "chrome")])         # 고리 둘


def _med_shelf():
    """약 진열 선반 (1×3, 정면 북쪽): 흰 옆판 · 4단 선반 위 약 상자들(높이·색 제각각) · 가격표 띠 · 민트 상부장(문 둘 · 손잡이)"""
    import random as _r; rnd = _r.Random(21)
    out = [Box((0, 0, 4), (1, 34, 16), "shelf_white"), Box((15, 0, 4), (16, 34, 16), "shelf_white"),
           Box((1, 0, 15), (15, 34, 16), "mint_light"), Box((1, 0, 4.4), (15, 1.6, 15), "mint")]                       # 뒤판 · 걸레받이
    cols = ["goods0", "goods1", "goods2", "goods3", "goods4", "goods5", "goods6", "goods7", "pack0", "pack2", "pack4", "pack6", "plastic_white"]
    for lv, y in enumerate((1.6, 9.6, 17.6, 25.6)):
        out.append(Box((1, y, 4), (15, y + 0.8, 15), "shelf_white"))
        out.append(Box((1, y - 0.6, 3.6), (15, y + 0.8, 4.0), "promo_yellow" if lv % 2 == 0 else "mint"))      # 가격표 띠
        x = 1.4
        while x < 14.2:
            bw = rnd.choice((1.6, 2.0, 2.4, 3.0)); bh = rnd.choice((3.2, 4.0, 4.8, 5.6, 6.0)); bd = rnd.choice((4, 6, 8))
            if x + bw > 14.6: bw = 14.6 - x
            out.append(Box((x, y + 0.8, 5), (x + bw, y + 0.8 + bh, 5 + bd), rnd.choice(cols)))
            x += bw + 0.3
    out += [Box((0, 34, 4), (16, 46, 16), "mint"), Box((0.6, 34.6, 3.4), (7.8, 45.4, 4), "mint"), Box((8.2, 34.6, 3.4), (15.4, 45.4, 4), "mint"),
            Box((6.6, 38, 2.8), (7.2, 42, 3.4), "chrome"), Box((8.8, 38, 2.8), (9.4, 42, 3.4), "chrome"),
            Box((0, 46, 3.4), (16, 47, 16), "shelf_white"), Box((0, 33.4, 3.2), (16, 34, 16), "shelf_white")]
    return out
MED_SHELF = _med_shelf()


def promo_band(word, sub, c):
    def fn(img, face):
        w, h = img.size; d = ImageDraw.Draw(img)
        d.rectangle((0, 0, w, h), fill=(250, 250, 246, 255))
        txt(img, word, w / 2, h * 0.38, h * 0.42, c + (255,), maxw=w * 0.92)
        txt(img, sub, w / 2, h * 0.78, h * 0.22, (60, 60, 60, 255), maxw=w * 0.9)
    return fn
def promo(mat, word, sub, c, goods):
    o = octagon(8, 8, 5.4, 1.2, 25, mat) + octagon(8, 8, 5.9, 0, 1.2, "shelf_white") + octagon(8, 8, 6.2, 25, 26.2, "shelf_white")
    o += [Box((3, 14, 2.4), (13, 21, 2.9), hires("shelf_white", promo_band(word, sub, c), faces=("north",)), faces=("north",))]   # 앞면 홍보 띠
    o += octagon(5.6, 8, 1.6, 26.2, 31, goods[0]) + octagon(10.4, 8, 1.6, 26.2, 30, goods[1]) + [Box((6.6, 26.2, 10.4), (9.6, 29, 13), goods[2]), Box((6.6, 26.2, 3), (9.6, 28, 5.6), goods[1])]
    return o
PROMO_Y = promo("promo_yellow", "비타민", "1+1 행사", (210, 150, 20), ("goods3", "goods5", "goods1"))
PROMO_P = promo("promo_pink", "유산균", "장 건강", (200, 70, 110), ("goods1", "goods6", "goods4"))


def packager_face(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(232, 236, 238, 255))
    d.rectangle((w * 0.12, h * 0.1, w * 0.88, h * 0.32), fill=(24, 30, 40, 255))           # 터치 화면
    d.rectangle((w * 0.16, h * 0.13, w * 0.84, h * 0.16), fill=(52, 142, 124, 255))
    for k in range(3): d.rectangle((w * 0.18, h * (0.19 + 0.04 * k), w * (0.5 + 0.1 * k), h * (0.21 + 0.04 * k)), fill=(140, 200, 220, 255))
    d.ellipse((w * 0.78, h * 0.4, w * 0.86, h * 0.44), fill=(80, 210, 120, 255))         # 상태 등
    for k in range(6): d.line((w * 0.1, h * (0.86 + 0.02 * k), w * 0.4, h * (0.86 + 0.02 * k)), fill=(170, 176, 180, 255), width=1)   # 통풍구
    txt(img, "AUTO PACK", w * 0.5, h * 0.37, h * 0.035, (90, 96, 100, 255))
PACKAGER = ([Box((1, 1, 3), (15, 20, 15), "machine_white"), Box((1.2, 1.2, 2.6), (14.8, 19.8, 3), hires("machine_white", packager_face, faces=("north",)))]
            + [Box((1, 20, 4), (15, 21, 15), "plastic_gray"), Box((1, 21, 5), (15, 28, 15), "clear_glass" if "clear_glass" in MATS else "glass", order=8)]
            + [Box((2 + c * 2.2, 21.2, 6 + r * 2.8), (3.8 + c * 2.2, 26 + (c % 2), 8.2 + r * 2.8), m)                   # 약 카세트 6×3 (색 다른 알약)
               for c in range(6) for r in range(3) for m in [("goods%d" % ((c + r * 2) % 8))]]
            + [Box((1, 28, 4.6), (15, 29, 15.4), "machine_white"), Box((4, 9, 1.8), (12, 12.4, 2.6), "plastic_dark"),
               Box((5, 10.6, 1.2), (11, 11.2, 1.8), "paper"), Box((6, 7.4, 1.4), (10, 10.6, 1.6), "paper")]                 # 배출구 + 약 봉투 줄
            + [Box((x, 0, z), (x + 2, 1, z + 2), "rubber") for x in (2, 12) for z in (4, 12)])


def license_face(title):
    def fn(img, face):
        w, h = img.size; d = ImageDraw.Draw(img)
        d.rectangle((0, 0, w, h), fill=(248, 246, 238, 255))
        d.rectangle((w * 0.05, h * 0.05, w * 0.95, h * 0.95), outline=(160, 130, 70, 255), width=max(1, w // 60))
        txt(img, title, w / 2, h * 0.2, h * 0.11, (30, 30, 30, 255), maxw=w * 0.8)
        for v in range(5): d.line((w * 0.14, h * (0.38 + 0.09 * v), w * 0.86, h * (0.38 + 0.09 * v)), fill=(150, 150, 150, 255), width=1)
        d.ellipse((w * 0.62, h * 0.74, w * 0.82, h * 0.92), outline=(200, 60, 50, 255), width=max(1, w // 50))
        txt(img, "민트숲", w * 0.72, h * 0.83, h * 0.06, (200, 60, 50, 255))
    return fn
def frame(x0, title):
    return [Box((x0 + 1.6, 4.6, 14.8), (x0 + 12.4, 13.4, 15.2), hires("paper", license_face(title), faces=("north",))),
            Box((x0 + 0.8, 3.8, 15.2), (x0 + 13.2, 14.2, 16), "paper"),
            Box((x0, 3, 14.2), (x0 + 14, 3.8, 16), "frame_gold"), Box((x0, 14.2, 14.2), (x0 + 14, 15, 16), "frame_gold"),
            Box((x0, 3.8, 14.2), (x0 + 0.8, 14.2, 16), "frame_gold"), Box((x0 + 13.2, 3.8, 14.2), (x0 + 14, 14.2, 16), "frame_gold"),
            Box((x0 + 0.8, 3.8, 14.6), (x0 + 13.2, 14.2, 14.7), "clear_glass" if "clear_glass" in MATS else "glass", order=8)]
LICENSE = frame(1, "약사 면허증") + frame(17, "사업자등록증")

def _showcase():
    """일반약 유리 진열 카운터 (1×1×1, 정면 북쪽 = 손님): 민트 틀 · 앞·위·옆 반투명 유리 · 안쪽 선반 2단에 약 상자 (셰이더에서 비쳐 보임) · 석영 상판 테두리"""
    import random as _r; rnd = _r.Random(5)
    G = "clear_glass"
    out = [Box((0, 0, 0), (16, 2, 16), "mint"),                                                   # 걸레받이 · 바닥판
           Box((0, 2, 0), (1, 15, 1), "mint"), Box((15, 2, 0), (16, 15, 1), "mint"),               # 앞 기둥
           Box((0, 2, 15), (16, 15, 16), "mint"), Box((0, 15, 0), (16, 16, 16), "counter_white", faces=("north", "south", "east", "west", "down")),
           Box((1, 15.2, 1), (15, 16, 15), G, order=9),                                            # 위 유리 (상판 가운데)
           Box((1, 2, 0.4), (15, 15, 0.9), G, order=9), Box((0.4, 2, 1), (0.9, 15, 15), G, order=9), Box((15.1, 2, 1), (15.6, 15, 15), G, order=9),
           Box((1, 8, 1), (15, 8.6, 15), G, order=8),                                              # 가운데 유리 선반
           Box((1, 2, 1), (15, 2.4, 15), "shelf_white")]
    cols = ["goods0", "goods1", "goods2", "goods3", "goods4", "goods5", "pack1", "pack3", "pack5", "plastic_white"]
    for y in (2.4, 8.6):
        x = 1.6
        while x < 14:
            bw = rnd.choice((1.8, 2.2, 2.8)); bh = rnd.choice((2.4, 3.2, 4.0, 4.6)); z0 = rnd.choice((3, 5, 7))
            out.append(Box((x, y, z0), (min(x + bw, 14.4), y + bh, z0 + rnd.choice((3, 4, 5))), rnd.choice(cols)))
            x += bw + 0.5
    out += [Box((2, 15.8, 6), (5, 17, 9), "plastic_white"), Box((2.6, 17, 7), (4.4, 18.2, 8), "promo_pink")]   # 위 손소독제
    return out
OTC_SHOWCASE = _showcase()


# ------------------------------------------------------------------ 교탁 (2×1, 정면 북쪽 = 학생 쪽) · 빈백 · 원형 바닥 쿠션
MATS.update({"lectern_wood": solid((150, 104, 62), 4, 0.86, 0.01), "lectern_dark": solid((96, 64, 38), 3, 0.88, 0.0),
             "bean_red": solid((176, 40, 44), 5, 0.9, 0.0), "bean_seam": solid((130, 26, 30), 2, 0.92, 0.0)})
def lectern_front(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(150, 104, 62, 255))
    for k in range(2):
        x0 = w * (0.04 + 0.5 * k); d.rectangle((x0, h * 0.08, x0 + w * 0.42, h * 0.92), outline=(110, 74, 42, 255), width=max(1, w // 90))
    src = Image.open(LOGO_SCHOOL).convert("RGBA"); r = int(h * 0.5)
    im = src.resize((r, r), Image.LANCZOS); img.alpha_composite(im, (int(w / 2 - r / 2), int(h * 0.2)))
LECTERN = ([Box((1, 0, 3), (31, 13, 15), hires("lectern_wood", lectern_front, faces=("north",)))]
           + [Box((0.4, 13, 2.4), (31.6, 14.2, 15.6), "lectern_dark"),                                 # 상판 (가장자리 짙은 테)
              Box((2, 14.2, 9), (14, 15.6, 15), "lectern_dark"), Box((3, 15.6, 10), (13, 16, 14), "paper"),   # 비스듬한 출석부 받침 + 출석부
              Box((20, 14.2, 6), (22, 17, 8), "plastic_white"), Box((20.3, 17, 6.3), (21.7, 17.6, 7.7), "chalk_y"),   # 분필통
              Box((25, 14.2, 9), (30, 15.4, 13), "felt_eraser"),
              Box((1, 0, 15), (31, 13, 15.6), "lectern_dark"), Box((14, 4, 15.6), (18, 9, 16), "chrome")])     # 뒤판 · 서랍 손잡이
def rounded(x0, z0, x1, z1, y0, y1, mat, r=1.5):
    """모서리를 깎은 둥근 판 (축 맞춤 상자 3개 — 셰이더에서도 윗면이 다 막힘)"""
    return [Box((x0 + r, y0, z0), (x1 - r, y1, z1), mat), Box((x0, y0, z0 + r), (x1, y1, z1 - r), mat),
            Box((x0 + r * 0.45, y0, z0 + r * 0.45), (x1 - r * 0.45, y1, z1 - r * 0.45), mat)]
BEANBAG = (rounded(1.5, 1.5, 14.5, 14.5, 0, 2, "bean_red", 3) + rounded(0.8, 0.8, 15.2, 15.2, 2, 6.5, "bean_red", 3.5)
           + rounded(1.6, 1.6, 14.4, 14.4, 6.5, 8, "bean_red", 3.2)                                   # 앉는 곳 (살짝 꺼짐)
           + rounded(1.2, 7.5, 14.8, 15.4, 8, 11.5, "bean_red", 3.2) + rounded(2.4, 9, 13.6, 15, 11.5, 13.2, "bean_red", 2.8)   # 등받이 쪽 불룩 (넓고 낮게)
           + [Box((0.6, 6.0, 7.6), (15.4, 6.6, 8.4), "bean_seam"), Box((7.6, 1, 0.6), (8.4, 6.5, 1.0), "bean_seam"),
              Box((6.6, 13.2, 11.4), (9.4, 13.6, 12.6), "bean_seam")])
CUSHION_ROUND = (rounded(1, 1, 15, 15, 0, 2.2, "bean_red", 3.4) + rounded(2, 2, 14, 14, 2.2, 3.0, "bean_red", 3)
                 + [Box((7.2, 3.0, 7.2), (8.8, 3.5, 8.8), "bean_seam"), Box((1, 1.2, 7.7), (15, 1.7, 8.3), "bean_seam")])

ALL21 = [
    ("saesolbit_emblem", SCH_EMBLEM, (3, 3, 1), "minecraft:cutout", "새솔빛여고 교표", "Saesolbit Girls' High Emblem", "sign"),
    ("saesolbit_plaque", SCH_PLAQUE, (8, 2, 1), "", "새솔빛여고 현판", "Saesolbit Girls' High Name Plaque", "sign"),
    ("class_board", CLASS_BOARD, (4, 2, 1), "", "교실 칠판 (4칸)", "Classroom Chalkboard", "facility"),
    ("school_locker", LOCKER, (1, 2, 1), "", "학생 사물함", "Student Locker", "facility"),
    ("grand_piano", PIANO, (2, 1, 2), "", "그랜드 피아노", "Grand Piano", "facility"),
    ("stage_speaker", SPEAKER, (1, 2, 1), "", "무대 스피커", "Stage Speaker", "facility"),
    ("mintforest_sign", PH_SIGN, (6, 1, 1), "", "민트숲약국 간판", "Mint Forest Pharmacy Sign", "sign"),
    ("mintforest_emblem", PH_EMBLEM, (2, 2, 1), "minecraft:cutout", "민트숲약국 로고", "Mint Forest Pharmacy Logo", "sign"),
    ("yak_sign", YAK_SIGN, (1, 1, 1), "minecraft:cutout", "'약' 원형 돌출 간판", "Round Pharmacy Sign", "sign"),
    ("med_shelf", MED_SHELF, (1, 3, 1), "", "약 진열 선반 (상부장)", "Medicine Shelf", "facility"),
    ("promo_cylinder_yellow", PROMO_Y, (1, 2, 1), "", "원통 홍보 진열대 (노랑)", "Promo Cylinder (Yellow)", "facility"),
    ("promo_cylinder_pink", PROMO_P, (1, 2, 1), "", "원통 홍보 진열대 (분홍)", "Promo Cylinder (Pink)", "facility"),
    ("pill_packager", PACKAGER, (1, 2, 1), "minecraft:translucent", "자동조제기 (약 포장기)", "Pill Packager", "facility"),
    ("teacher_lectern", LECTERN, (2, 1, 1), "", "교탁", "Teacher's Desk", "facility"),
    ("beanbag_red", BEANBAG, (1, 1, 1), "", "빈백 (빨강)", "Red Beanbag", "facility"),
    ("round_cushion_red", CUSHION_ROUND, (1, 1, 1), "", "원형 바닥 쿠션 (빨강)", "Red Round Floor Cushion", "facility"),
    ("otc_showcase", OTC_SHOWCASE, (1, 1, 1), "minecraft:translucent", "일반약 유리 진열 카운터", "OTC Glass Showcase", "facility"),
    ("license_frames", LICENSE, (2, 1, 1), "minecraft:translucent", "약사 면허 · 사업자등록증 액자", "License Frames", "facility"),
]

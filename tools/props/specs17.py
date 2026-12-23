"""17차 오브젝트 (요구 #172 지하철 분식집): 가상의 분식 체인 '빨간솥 분식 (RED POT)' — 이름 · 로고 · 간판 · 메뉴판 · 입간판 + 분식 조리대.
실존 분식 프랜차이즈 상호 · 로고와 겹치지 않는 오리지날 (빨간 무쇠솥에서 떡볶이가 김을 내며 고개를 내민 문양).
로고: 노란 원 + 빨간 솥(두 귀 · 검은 뚜껑이 살짝 들림 · 틈으로 떡 두 가락) + 김 세 줄기.
글꼴: 상호 '빨간솥' = 굵은 고딕(크림색 + 진한 팥색 테두리), '분식' = 노란 이름표 안 빨간 글씨, 아래 띠 = 메뉴 다섯 가지.
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽), 벽에 붙는 물건은 뒤가 z=16. 글씨 · 로고는 고해상도(DH) 재질로 직접 그림."""
import math, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from core import Box, DH, MATS, solid, glass_fn
from specs13 import font
import specs2, specs6, specs8, specs11, specs13, specs14, specs16                      # 재질 (steel_brushed · steel_dark · chrome · red_lit …)

RED, RED_D, RED_L = (200, 38, 28), (120, 18, 14), (226, 70, 48)
CREAM, YELLOW, YELLOW_D, INK = (255, 244, 214), (255, 200, 58), (226, 150, 26), (44, 22, 18)
MATS.update({
    "sign_red": solid((118, 26, 20), 3, 0.86, 0.02),
    "sauce": solid((196, 52, 22), 4, 0.95, 0.0),
    "broth": solid((176, 132, 76), 3, 0.95, 0.0),
    "tteok": solid((236, 150, 120), 3, 0.92, 0.0),
    "fishcake": solid((214, 170, 104), 4, 0.9, 0.0),
    "egg": solid((236, 214, 170), 2, 0.92, 0.0),
    "skewer": solid((214, 186, 130), 2, 0.9, 0.0),
    "laver": solid((22, 30, 22), 3, 0.9, 0.0),
    "cutting_board": solid((206, 168, 112), 5, 0.88, 0.02),
    "fried": solid((206, 146, 56), 9, 0.88, 0.0),
    "fried_dark": solid((170, 104, 36), 9, 0.88, 0.0),
    "steel_counter": solid((190, 194, 196), 4, 0.82, 0.03, brushed=True),
    "board_black": solid((34, 38, 36), 3, 0.9, 0.02),
    "frame_wood": solid((110, 70, 40), 5, 0.86, 0.02),
    "lamp_amber": solid((255, 170, 70), 2, 0.95, 0.0),
})
MATS["case_glass"] = glass_fn((210, 230, 236), 60)


# ------------------------------------------------------------------ 그리기 도구 (고해상도: 1 단위 = DH 픽셀)
def hires(base, painter, faces=("north",)):
    """faces 면만 painter(img) 로 직접 그리고 나머지는 base 재질"""
    def fn(w, h, face, box, seed):
        img = MATS[base](w, h, face, box, seed).convert("RGBA") if isinstance(base, str) else Image.new("RGBA", (w, h), base)
        if face in faces: painter(img, face)
        return img
    fn.hires = True
    return fn


def txt(img, s, cx, cy, px, fill, fname="sans_black", stroke=0, stroke_fill=None, maxw=None, anchor="mm"):
    """가운데(cx, cy) 기준 글자. maxw 를 넘으면 줄여 맞춤"""
    d = ImageDraw.Draw(img)
    f = font(fname, max(6, int(px)))
    if maxw:
        while px > 6 and d.textlength(s, font=f) + 2 * stroke > maxw:
            px *= 0.93; f = font(fname, int(px))
    d.text((cx, cy), s, font=f, fill=fill, anchor=anchor, stroke_width=int(stroke), stroke_fill=stroke_fill)
    LOG.setdefault(id(img), []).append((s, d.textbbox((cx, cy), s, font=f, anchor=anchor, stroke_width=int(stroke))))   # 글씨 겹침 검사용 (tools/props/text_check.py)
    return d.textlength(s, font=f)
LOG = {}


def logo(img, cx, cy, R):
    """빨간솥 문양: 노란 원 + 빨간 솥 + 들린 뚜껑 + 떡 두 가락 + 김 세 줄기 (반지름 R 픽셀)"""
    S = 4                                                                   # 4배로 그려 줄임 (매끈한 가장자리)
    n = int(R * 2 * S) + 4
    L = Image.new("RGBA", (n, n), (0, 0, 0, 0)); d = ImageDraw.Draw(L)
    c, r = n / 2, R * S
    d.ellipse((c - r, c - r, c + r, c + r), fill=YELLOW_D + (255,))
    d.ellipse((c - r * 0.9, c - r * 0.9, c + r * 0.9, c + r * 0.9), fill=YELLOW + (255,))
    d.ellipse((c - r * 0.82, c - r * 0.82, c + r * 0.82, c + r * 0.82), outline=(255, 236, 170, 255), width=max(1, int(r * 0.03)))
    # 솥 몸통 (아래가 둥근 솥) + 귀 + 테
    bw, y0, y1 = r * 0.64, c + r * 0.14, c + r * 0.72
    for sx in (-1, 1):
        d.rounded_rectangle((c + sx * bw - r * 0.17 if sx > 0 else c - bw - r * 0.17, y0 + r * 0.06, c + bw + r * 0.17 if sx > 0 else c - bw + r * 0.17, y0 + r * 0.2),
                            radius=r * 0.06, fill=RED_D + (255,))
    d.chord((c - bw, y0 - (y1 - y0), c + bw, y1), 0, 180, fill=RED + (255,))
    d.chord((c - bw * 0.82, y0 - (y1 - y0) * 0.7, c - bw * 0.1, y1 - r * 0.08), 95, 175, fill=RED_L + (255,))      # 빛
    d.rounded_rectangle((c - bw - r * 0.05, y0 - r * 0.07, c + bw + r * 0.05, y0 + r * 0.04), radius=r * 0.03, fill=RED_D + (255,))   # 테
    # 떡 두 가락 (들린 뚜껑 틈으로 고개를 내밂)
    for dx, ang in ((0.12, -8), (0.38, -26)):
        tw_, th_ = int(r * 0.2), int(r * 0.46)
        t = Image.new("RGBA", (tw_ + 4, th_ + 4), (0, 0, 0, 0)); td = ImageDraw.Draw(t)
        td.rounded_rectangle((2, 2, tw_ + 1, th_ + 1), radius=tw_ // 2, fill=(252, 244, 236, 255), outline=(170, 40, 24, 255), width=max(1, int(r * 0.025)))
        td.rounded_rectangle((2, 2 + th_ * 0.5, tw_ + 1, th_ + 1), radius=tw_ // 2, fill=(214, 56, 30, 255))
        td.ellipse((2 + tw_ * 0.25, 2 + th_ * 0.1, 2 + tw_ * 0.5, 2 + th_ * 0.3), fill=(255, 255, 255, 255))
        t = t.rotate(ang, expand=True, resample=Image.BICUBIC)
        L.alpha_composite(t, (int(c + dx * r - t.width / 2), int(y0 - r * 0.46)))
    # 뚜껑 (오른쪽이 들림) + 꼭지
    lw, lh = int(r * 1.4), int(r * 0.42)
    lid = Image.new("RGBA", (lw, lh), (0, 0, 0, 0)); ld = ImageDraw.Draw(lid)
    ld.chord((0, lh * 0.28, lw - 1, lh * 1.7), 180, 360, fill=INK + (255,))
    ld.rounded_rectangle((lw * 0.42, 0, lw * 0.58, lh * 0.38), radius=lh * 0.1, fill=INK + (255,))
    ld.arc((lw * 0.1, lh * 0.45, lw * 0.6, lh * 1.4), 205, 250, fill=(130, 104, 96, 255), width=max(1, int(r * 0.035)))
    lid = lid.rotate(16, expand=True, resample=Image.BICUBIC)
    L.alpha_composite(lid, (int(c - lid.width / 2 - r * 0.06), int(y0 - lid.height + r * 0.02 - r * 0.12)))
    # 김 세 줄기
    for k, dx in enumerate((-0.12, 0.16, 0.44)):
        pts = []
        for i in range(17):
            tt = i / 16
            pts.append((c + dx * r + math.sin(tt * math.pi * 2 + k) * r * 0.06, c - r * 0.6 - tt * r * 0.24 - (0.04 if k == 1 else 0) * r))
        d.line(pts, fill=(255, 255, 255, 240), width=max(2, int(r * 0.065)), joint="curve")
    L = L.resize((int(R * 2) + 1, int(R * 2) + 1), Image.LANCZOS)
    img.alpha_composite(L, (int(cx - L.width / 2), int(cy - L.height / 2)))
    LOG.setdefault(id(img), []).append(("[로고]", (cx - R * 0.95, cy - R * 0.95, cx + R * 0.95, cy + R * 0.95)))


# ------------------------------------------------------------------ 가게 앞 간판 띠 (2 · 3 · 4칸 폭)
def sign_painter(nb):
    def paint(img, face):
        w, h = img.size
        a = np.zeros((h, w, 4), np.float32)
        yy = np.linspace(0, 1, h)[:, None]
        base = np.array(RED, np.float32)
        a[..., :3] = base * (1.08 - 0.16 * yy)[..., None]
        a[..., 3] = 255
        im = Image.fromarray(a.clip(0, 255).astype(np.uint8), "RGBA")
        img.paste(im, (0, 0))
        d = ImageDraw.Draw(img)
        u = DH                                                              # 1 단위 픽셀
        d.rectangle((0, 0, w, int(0.7 * u)), fill=(236, 214, 180, 255))     # 위 크림 띠
        d.rectangle((0, h - int(0.8 * u), w, h), fill=INK + (255,))        # 아래 몰딩
        d.rectangle((0, 0, int(0.6 * u), h), fill=INK + (255,)); d.rectangle((w - int(0.6 * u), 0, w, h), fill=INK + (255,))
        R = 6.2 * u
        lx = int(0.6 * u + R + 1.2 * u)
        if nb >= 3:
            logo(img, lx, h / 2, R)
            band = nb >= 4
            top = h * (0.36 if band else 0.5)                               # 요구 #184: 메뉴 띠가 있으면 상호를 위로 (겹침 없게)
            x0 = lx + R + 1.6 * u
            tagw = 11.5 * u
            room = w - x0 - tagw - 2.2 * u
            tw = txt(img, "빨간솥", x0 + room / 2, top, (7.2 if band else 9.6) * u, CREAM, stroke=0.5 * u, stroke_fill=RED_D, maxw=room)
            tx = x0 + room / 2 + tw / 2 + 1.2 * u
            d.rounded_rectangle((tx, top - 3.4 * u, tx + tagw - 1 * u, top + 3.4 * u), radius=1.6 * u, fill=YELLOW + (255,), outline=YELLOW_D + (255,), width=max(1, u // 2))
            txt(img, "분식", tx + (tagw - 1 * u) / 2, top, 5.2 * u, RED, maxw=tagw - 2 * u)
            if band:
                d.rounded_rectangle((x0 - 0.4 * u, h - 5.4 * u, w - 1.4 * u, h - 1.5 * u), radius=1.2 * u, fill=RED_D + (255,))
                txt(img, "떡볶이 · 김밥 · 튀김 · 순대 · 어묵", (x0 + w - 1.8 * u) / 2, h - 3.45 * u, 2.9 * u, (255, 226, 160, 255), fname="sans_bold", maxw=w - x0 - 3 * u)
        else:
            R = 5.6 * u; lx = int(0.6 * u + R + 0.8 * u)
            logo(img, lx, h / 2, R)
            x0 = lx + R + 1.0 * u; room = w - x0 - 1.4 * u
            txt(img, "빨간솥", x0 + room / 2, h * 0.38, 7.2 * u, CREAM, stroke=0.45 * u, stroke_fill=RED_D, maxw=room)
            d.rounded_rectangle((x0 + room / 2 - 5 * u, h * 0.66, x0 + room / 2 + 5 * u, h * 0.66 + 4.2 * u), radius=1.4 * u, fill=YELLOW + (255,))
            txt(img, "분식", x0 + room / 2, h * 0.66 + 2.1 * u, 3.4 * u, RED)
        # 밤에 빛나는 듯한 글자 둘레 (아주 옅게)
    return paint


def sign_boxes(nb):
    W = nb * 16
    return [Box((0, 0, 0.5), (W, 16, 16), hires("steel_dark", sign_painter(nb)), glow={"north"}),
            Box((0, 15.2, 0), (W, 16, 0.5), "steel_dark"), Box((0, 0, 0), (W, 0.8, 0.5), "steel_dark")]


# ------------------------------------------------------------------ 메뉴판 (벽걸이 2칸, 불 켜짐)
MENU = [("떡볶이", "3,500"), ("순대", "4,000"), ("튀김", "3,000"),
        ("어묵", "1,500"), ("김밥", "3,000"), ("라볶이", "5,000")]
ICON = [0, 1, 2, 3, 4, 5]
def food_icon(d, x, y, s, k):
    """작은 음식 그림 (k: 0 떡볶이 · 1 순대 · 2 튀김 · 3 어묵 · 4 김밥 · 5 라볶이 · 6 쫄면 · 7 세트)"""
    if k in (0, 5, 7):
        d.ellipse((x, y + s * 0.3, x + s, y + s), fill=(240, 240, 236, 255))
        d.ellipse((x + s * 0.1, y + s * 0.38, x + s * 0.9, y + s * 0.88), fill=(206, 56, 26, 255))
        for i in range(3): d.rectangle((x + s * (0.2 + i * 0.22), y + s * 0.5, x + s * (0.32 + i * 0.22), y + s * 0.74), fill=(250, 210, 190, 255))
        if k == 5: d.arc((x + s * 0.2, y + s * 0.45, x + s * 0.8, y + s * 0.8), 0, 300, fill=(250, 230, 150, 255), width=1)
    elif k == 1:
        for i in range(3): d.ellipse((x + i * s * 0.3, y + s * 0.4, x + i * s * 0.3 + s * 0.38, y + s * 0.78), fill=(70, 40, 50, 255), outline=(150, 110, 120, 255))
    elif k == 2:
        for i in range(3): d.rounded_rectangle((x + i * s * 0.3, y + s * (0.3 + 0.1 * i), x + i * s * 0.3 + s * 0.4, y + s * 0.95), radius=2, fill=(214, 150, 60, 255), outline=(160, 100, 30, 255))
    elif k == 3:
        d.line((x + s * 0.5, y, x + s * 0.5, y + s), fill=(214, 186, 130, 255), width=1)
        for i in range(3): d.rectangle((x + s * 0.22, y + s * (0.15 + 0.25 * i), x + s * 0.78, y + s * (0.32 + 0.25 * i)), fill=(214, 170, 104, 255))
    elif k == 4:
        for i in range(3):
            cx = x + s * (0.18 + i * 0.32); d.ellipse((cx - s * 0.17, y + s * 0.4, cx + s * 0.17, y + s * 0.74), fill=(20, 26, 20, 255))
            d.ellipse((cx - s * 0.12, y + s * 0.45, cx + s * 0.12, y + s * 0.69), fill=(250, 250, 244, 255))
            d.ellipse((cx - s * 0.05, y + s * 0.52, cx + s * 0.05, y + s * 0.62), fill=(240, 150, 40, 255))
    elif k == 6:
        d.ellipse((x, y + s * 0.3, x + s, y + s), fill=(240, 240, 236, 255))
        for i in range(4): d.arc((x + s * 0.15, y + s * (0.4 + i * 0.1), x + s * 0.85, y + s * (0.7 + i * 0.05)), 190, 350, fill=(250, 220, 140, 255), width=1)
        d.ellipse((x + s * 0.4, y + s * 0.45, x + s * 0.62, y + s * 0.6), fill=(220, 60, 30, 255))
def menu_painter(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(30, 26, 24, 255))
    d.rectangle((0, 0, w, int(3.6 * u)), fill=RED + (255,))
    logo(img, 2.4 * u, 1.8 * u, 1.6 * u)
    txt(img, "빨간솥 분식  MENU", w / 2 + 1.2 * u, 1.85 * u, 2.6 * u, CREAM, maxw=w - 8 * u)
    cols, rows = 2, 3
    cw, top, rh = (w - 1.2 * u) / cols, 4.4 * u, (h - 5.2 * u) / rows
    for i, (nm, pr) in enumerate(MENU):
        cx0 = 0.6 * u + (i // rows) * cw; y = top + (i % rows) * rh
        food_icon(d, cx0 + 0.4 * u, y + 0.3 * u, rh - 0.8 * u, ICON[i])
        txt(img, nm, cx0 + rh + 0.2 * u, y + rh / 2, 2.7 * u, (250, 244, 228, 255), fname="sans_black", anchor="lm", maxw=cw * 0.38)
        txt(img, pr, cx0 + cw - 0.6 * u, y + rh / 2, 2.6 * u, YELLOW + (255,), fname="sans_black", anchor="rm", maxw=cw * 0.34)
        if i % rows != rows - 1: d.line((cx0 + 0.4 * u, y + rh - 1, cx0 + cw - 0.6 * u, y + rh - 1), fill=(70, 60, 56, 255), width=1)
    d.line((w / 2, top, w / 2, h - 0.8 * u), fill=(80, 66, 60, 255), width=1)
MENU_BOARD = [Box((0.5, 1, 13.6), (31.5, 15, 16), hires("board_black", menu_painter), glow={"north"}),
              Box((0, 0.4, 13.2), (32, 1, 16), "frame_wood"), Box((0, 15, 13.2), (32, 15.6, 16), "frame_wood"),
              Box((0, 1, 13.2), (0.5, 15, 16), "frame_wood"), Box((31.5, 1, 13.2), (32, 15, 16), "frame_wood")]


# ------------------------------------------------------------------ 입간판 (가게 앞 통로, 칠판)
def aboard_painter(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(40, 46, 42, 255))
    rnd = random.Random(1702)
    for _ in range(140):                                                     # 칠판 지운 자국
        x, y = rnd.randrange(w), rnd.randrange(h); d.point((x, y), fill=(70, 78, 72, 255))
    logo(img, w / 2, 2.3 * u, 1.9 * u)
    txt(img, "오늘의", w / 2, 5.3 * u, 1.9 * u, (240, 240, 230, 255), fname="sans_black")
    txt(img, "떡볶이", w / 2, 7.9 * u, 2.9 * u, (255, 120, 100, 255), fname="sans_black", maxw=w - 0.8 * u)
    txt(img, "3,500원", w / 2, 11.4 * u, 2.1 * u, YELLOW + (255,), fname="sans_black", maxw=w - 1 * u)
A_BOARD = [Box((1.5, 0.5, 5.6), (14.5, 14, 6.8), hires("frame_wood", aboard_painter), faces=("north", "south", "east", "west", "up")),
           Box((1.5, 0.5, 9.2), (14.5, 14, 10.4), "frame_wood"),
           Box((1.2, 14, 5.4), (14.8, 15, 10.6), "frame_wood"),
           Box((1.5, 0, 5.2), (2.5, 1, 6.8), "rubber"), Box((13.5, 0, 5.2), (14.5, 1, 6.8), "rubber"),
           Box((1.5, 0, 9.2), (2.5, 1, 10.8), "rubber"), Box((13.5, 0, 9.2), (14.5, 1, 10.8), "rubber")]


# ------------------------------------------------------------------ 조리대 공통: 스테인리스 몸통 + 앞판 빨간 띠 글씨
def counter_front(label):
    def paint(img, face):
        w, h = img.size; u = DH
        d = ImageDraw.Draw(img)
        y0, y1 = int(h * 0.12), int(h * 0.5)
        d.rectangle((0, y0, w, y1), fill=RED + (255,))
        d.rectangle((0, y1, w, y1 + max(1, u // 2)), fill=YELLOW + (255,))
        R = (y1 - y0) * 0.42
        logo(img, 0.8 * u + R, (y0 + y1) / 2, R)
        txt(img, label, (2 * R + 1.2 * u + w) / 2, (y0 + y1) / 2, (y1 - y0) * 0.62, CREAM, maxw=w - 2 * R - 2.4 * u)
        for k in range(1, int(w / (16 * u)) + 1):                            # 칸 사이 문짝 선
            x = int(k * 16 * u - 1)
            if x < w - 2: d.line((x, y1 + u, x, h - u), fill=(130, 134, 138, 255), width=1)
        d.rectangle((0, h - int(1.2 * u), w, h), fill=(60, 62, 66, 255))     # 걸레받이
    return paint
def counter(W, label, top=14):
    return [Box((0, 0, 1), (W, top, 15), hires("steel_counter", counter_front(label))),
            Box((-0.3, top, 0.4), (W + 0.3, top + 1, 15.6), "steel_counter")]


# ------------------------------------------------------------------ 떡볶이 · 어묵 조리대 (2칸): 큰 철판에 떡볶이 + 사각 육수통에 꼬치 어묵
def sauce_top(img, face):
    w, h = img.size; u = DH
    rnd = random.Random(1717)
    d = ImageDraw.Draw(img)
    for _ in range(40):                                                     # 양념 결
        x, y = rnd.uniform(0, w), rnd.uniform(0, h); r = rnd.uniform(0.6, 1.8) * u
        d.ellipse((x - r, y - r * 0.6, x + r, y + r * 0.6), fill=(rnd.randint(170, 220), rnd.randint(40, 70), 20, 255))
    for _ in range(26):                                                     # 떡 (가래떡 토막)
        x, y = rnd.uniform(u, w - u), rnd.uniform(u, h - u); L = rnd.uniform(1.6, 2.6) * u; a = rnd.uniform(0, math.pi)
        dx, dy = math.cos(a) * L / 2, math.sin(a) * L / 2
        d.line((x - dx, y - dy, x + dx, y + dy), fill=(232, 120, 96, 255), width=int(0.9 * u))
        d.line((x - dx * 0.8, y - dy * 0.8 - u * 0.15, x + dx * 0.8, y + dy * 0.8 - u * 0.15), fill=(250, 186, 160, 255), width=max(1, int(0.3 * u)))
    for _ in range(7):                                                      # 어묵 조각
        x, y = rnd.uniform(u, w - u), rnd.uniform(u, h - u); s = rnd.uniform(1.0, 1.6) * u
        d.polygon([(x, y - s), (x + s, y + s * 0.6), (x - s, y + s * 0.6)], fill=(214, 160, 90, 255))
    for _ in range(4):                                                      # 대파
        x, y = rnd.uniform(u, w - u), rnd.uniform(u, h - u)
        d.ellipse((x - 0.4 * u, y - 0.4 * u, x + 0.4 * u, y + 0.4 * u), fill=(90, 160, 60, 255))
def broth_top(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img); rnd = random.Random(1718)
    for _ in range(18):
        x, y = rnd.uniform(0, w), rnd.uniform(0, h); r = rnd.uniform(0.3, 0.8) * u
        d.ellipse((x - r, y - r, x + r, y + r), fill=(204, 160, 96, 255))        # 기름 방울
    for _ in range(3):
        x, y = rnd.uniform(u, w - u), rnd.uniform(u, h - u)
        d.rectangle((x - 0.8 * u, y - 0.25 * u, x + 0.8 * u, y + 0.25 * u), fill=(90, 160, 60, 255))   # 파
def griddle():
    bx = counter(32, "떡볶이 · 어묵")
    T = 15
    bx += [Box((1, T, 2), (20, T + 0.6, 14), "steel_dark"),                              # 철판 바닥
           Box((1, T, 2), (20, T + 2.6, 2.6), "steel_dark"), Box((1, T, 13.4), (20, T + 2.6, 14), "steel_dark"),
           Box((1, T, 2.6), (1.6, T + 2.6, 13.4), "steel_dark"), Box((19.4, T, 2.6), (20, T + 2.6, 13.4), "steel_dark"),
           Box((1.6, T + 0.6, 2.6), (19.4, T + 1.9, 13.4), hires("sauce", sauce_top, faces=("up",)))]
    rnd = random.Random(1719)
    for k in range(9):                                                                  # 위로 솟은 떡
        x, z = rnd.uniform(2.5, 17), rnd.uniform(3.5, 11.5)
        bx.append(Box((x, T + 1.9, z), (x + 2.6, T + 2.8, z + 0.9), "tteok", rot=rnd.choice((-45, -22.5, 0, 22.5, 45))))
    bx += [Box((4, T + 1.9, 9.5), (5.8, T + 3.3, 11.3), "egg"), Box((13.5, T + 1.9, 4.2), (15.3, T + 3.3, 6), "egg"),   # 삶은 달걀
           Box((16, T + 2.6, 9), (21.5, T + 3, 10), "chrome", rot=-22.5), Box((15.4, T + 1.9, 8.6), (17.2, T + 2.7, 11.2), "chrome", rot=-22.5)]   # 뒤집개
    bx += [Box((21, T, 3), (31, T + 5, 3.6), "steel_brushed"), Box((21, T, 12.4), (31, T + 5, 13), "steel_brushed"),     # 육수통
           Box((21, T, 3.6), (21.6, T + 5, 12.4), "steel_brushed"), Box((30.4, T, 3.6), (31, T + 5, 12.4), "steel_brushed"),
           Box((21.6, T, 3.6), (30.4, T + 4.4, 12.4), hires("broth", broth_top, faces=("up",)))]
    for i, (x, z) in enumerate(((23, 5.2), (25.6, 6.6), (28.4, 5.0), (23.6, 9.6), (26.6, 10.4), (29.2, 9.0))):   # 꼬치 어묵
        bx += [Box((x, T + 3.2, z), (x + 0.4, T + 13 - (i % 2) * 1.5, z + 0.4), "skewer"),
               Box((x - 1, T + 4.4, z - 0.25), (x + 1.4, T + 9 - (i % 2) * 1.5, z + 0.65), "fishcake"),
               Box((x - 0.8, T + 5.2, z - 0.45), (x + 1.2, T + 8 - (i % 2) * 1.5, z + 0.85), "fishcake", rot=45)]
    bx += [Box((27, T + 4.4, 11), (32, T + 4.9, 11.6), "chrome", rot=22.5), Box((26, T + 3.6, 10.2), (27.8, T + 4.6, 12), "chrome")]   # 국자
    bx += [Box((1, T, 14.2), (5, T + 4, 15.4), "plastic_white"), Box((6, T, 14.2), (8.4, T + 5.5, 15.4), "red_lit")]   # 뒤쪽 그릇 · 양념통
    return bx
BUNSIK_GRIDDLE = griddle()


# ------------------------------------------------------------------ 김밥 말이대 (1칸): 도마 · 김밥 한 줄 · 썬 김밥 · 김발 · 포장 용기
def kimbap_slice(w, h, face, box, seed):
    img = Image.new("RGBA", (w, h), (22, 30, 22, 255))
    if face == "up":
        d = ImageDraw.Draw(img)
        d.ellipse((w * 0.08, h * 0.08, w * 0.92, h * 0.92), fill=(250, 250, 244, 255))
        cx, cy = w / 2, h / 2
        for k, col in enumerate(((240, 150, 40), (60, 150, 60), (230, 210, 60), (200, 60, 50), (150, 90, 50))):
            a = k * 2 * math.pi / 5; r = w * 0.17
            d.ellipse((cx + math.cos(a) * r - w * 0.09, cy + math.sin(a) * r - h * 0.09, cx + math.cos(a) * r + w * 0.09, cy + math.sin(a) * r + h * 0.09), fill=col + (255,))
    return img
kimbap_slice.hires = True
def kimbap_roll(w, h, face, box, seed):
    """김밥 한 줄: 김(검정) + 양 끝면만 단면"""
    if face in ("east", "west"): return kimbap_slice(w, h, "up", box, seed)
    img = MATS["laver"](w, h, face, box, seed).convert("RGBA")
    return img
kimbap_roll.hires = True
def bamboo(img, face):
    w, h = img.size; d = ImageDraw.Draw(img)
    for x in range(0, w, 3): d.line((x, 0, x, h), fill=(150, 160, 80, 255), width=1)
KIMBAP_STATION = counter(16, "김밥") + [
    Box((1, 15, 2), (10, 15.6, 13.5), "cutting_board"),
    Box((2, 15.6, 3.5), (9.5, 17.4, 5.3), kimbap_roll),                                 # 김밥 한 줄 (끝면 단면)
    Box((2, 15.6, 6.4), (9.5, 17.4, 8.2), kimbap_roll)] + [
    Box((1.6 + i * 1.95, 15.6, 9.4 + (i % 2) * 0.3), (3.4 + i * 1.95, 16.5, 11.2 + (i % 2) * 0.3), kimbap_slice) for i in range(4)] + [
    Box((10.6, 15, 2.5), (15.2, 15.3, 11), hires((190, 196, 110, 255), bamboo, faces=("up",))),
    Box((10.8, 15, 11.6), (15, 17.4, 14.8), "plastic_white"), Box((10.6, 17.4, 11.4), (15.2, 17.8, 15), "case_glass"),
    Box((4, 15.6, 13.8), (8, 16, 14.6), "chrome")]                                       # 칼


# ------------------------------------------------------------------ 튀김 진열대 (1칸): 유리장 두 단 + 보온 등
def fry_tag(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img); d.rectangle((0, 0, w, h), fill=YELLOW + (255,))
    txt(img, "튀김 5개 3,000", w / 2, h / 2, h * 0.7, RED, fname="sans_black", maxw=w - u)
def fry_items(y, seed):
    rnd = random.Random(seed); out = []
    for i in range(7):
        x, z = 1.6 + (i % 4) * 3.3 + rnd.uniform(-0.3, 0.3), 3 + (i // 4) * 5 + rnd.uniform(-0.4, 0.4)
        kind = i % 3
        if kind == 0: out.append(Box((x, y, z), (x + 3, y + 1.2, z + 1.4), "fried", rot=rnd.choice((-22.5, 0, 22.5))))          # 김말이
        elif kind == 1: out.append(Box((x, y, z), (x + 2.2, y + 1.0, z + 2.2), "fried_dark", rot=45))                          # 고구마
        else: out.append(Box((x, y, z), (x + 2.6, y + 1.4, z + 1.8), "fried", rot=rnd.choice((-45, 45))))                      # 오징어
    return out
FRY_CASE = counter(16, "튀김") + [
    Box((0.6, 15, 1.4), (15.4, 15.5, 14.6), "steel_brushed"),
    Box((0.6, 21, 2), (15.4, 21.4, 14), "steel_brushed")] + fry_items(15.5, 1720) + fry_items(21.4, 1721) + [
    Box((0.6, 27, 1.2), (15.4, 28.2, 14.8), "steel_dark"), Box((1.6, 26.6, 2.6), (14.4, 27, 13.4), "lamp_amber", glow=True),
    Box((0.4, 15, 1.2), (15.6, 27, 14.8), "case_glass", faces=("north", "east", "west", "south"), order=8),
    Box((3, 15.6, 0.9), (13, 17.6, 1.2), hires("plastic_white", fry_tag))]

ALL17 = [
    ("bunsik_sign_4", sign_boxes(4), (4, 1, 1), "", "빨간솥 분식 간판 (4칸)", "Red Pot Snack Bar Sign (4)", "sign"),
    ("bunsik_sign_3", sign_boxes(3), (3, 1, 1), "", "빨간솥 분식 간판 (3칸)", "Red Pot Snack Bar Sign (3)", "sign"),
    ("bunsik_sign_2", sign_boxes(2), (2, 1, 1), "", "빨간솥 분식 간판 (2칸)", "Red Pot Snack Bar Sign (2)", "sign"),
    ("bunsik_menu", MENU_BOARD, (2, 1, 1), "", "빨간솥 메뉴판", "Red Pot Menu Board", "sign"),
    ("bunsik_aboard", A_BOARD, (1, 1, 1), "", "분식집 입간판 (오늘의 떡볶이)", "Snack Bar A-Board", "sign"),
    ("bunsik_griddle", BUNSIK_GRIDDLE, (2, 2, 1), "", "떡볶이 · 어묵 조리대", "Tteokbokki & Fishcake Counter", "facility"),
    ("kimbap_station", KIMBAP_STATION, (1, 2, 1), "minecraft:translucent", "김밥 말이대", "Kimbap Station", "facility"),
    ("fry_case", FRY_CASE, (1, 2, 1), "minecraft:translucent", "튀김 진열대", "Fried Snack Case", "facility"),
]

"""4차 오브젝트: 회사 로고 간판(분야마다 여러 회사, 회사마다 모양·배치가 다름), 편의점 체인 간판, 주유소 브랜드 기둥 간판, 학교 간판.
전부 가상의 이름·그림 (실제 상표·로고를 본뜨지 않음). 단위 1/16 블록, 정면 = 북쪽."""
import math
from PIL import Image, ImageDraw, ImageChops
from core import Box, octagon, D, MATS, solid
from specs import P, rect, hline, vline, dot, ring
from specs2 import text, COMPANIES as OLD, lg_halcyon, lg_northriver, lg_corvane, lg_pellmark, lg_orison, lg_meridian, lg_arche

MATS.update({
    "sign_plastic": solid((236, 236, 232), 2, 0.95, 0.02),
    "brick_sign": solid((150, 70, 52), 10, 0.82, 0.06),
    "limestone": solid((214, 206, 186), 6, 0.86, 0.05),
})


# ------------------------------------------------------------------ 모양 틀 (알파로 잘라냄)
def shape_mask(size, kind):
    w, h = size
    m = Image.new("L", size, 0); d = ImageDraw.Draw(m)
    if kind == "disc": d.ellipse((0, 0, w - 1, h - 1), fill=255)
    elif kind == "hex": d.polygon([(w / 2 + (w / 2 - 0.5) * math.cos(math.radians(a)), h / 2 + (h / 2 - 0.5) * math.sin(math.radians(a))) for a in range(-90, 270, 60)], fill=255)
    elif kind == "hexflat": d.polygon([(w / 2 + (w / 2 - 0.5) * math.cos(math.radians(a)), h / 2 + (h / 2 - 0.5) * math.sin(math.radians(a))) for a in range(0, 360, 60)], fill=255)
    elif kind == "diamond": d.polygon([(w / 2, 0), (w - 1, h / 2), (w / 2, h - 1), (0, h / 2)], fill=255)
    elif kind == "shield":
        pts = [(0, 0), (w - 1, 0), (w - 1, h * 0.45)] + [(w / 2 + (w / 2 - 0.5) * math.cos(math.radians(a)), h * 0.45 + (h * 0.55 - 1) * math.sin(math.radians(a))) for a in range(0, 181, 10)] + [(0, h * 0.45)]
        d.polygon(pts, fill=255)
    elif kind == "arch": d.rectangle((0, h * 0.35, w - 1, h - 1), fill=255); d.ellipse((0, 0, w - 1, h * 0.7), fill=255)
    elif kind == "pill": d.rounded_rectangle((0, 0, w - 1, h - 1), radius=h // 2, fill=255)
    elif kind == "round": d.rounded_rectangle((0, 0, w - 1, h - 1), radius=max(2, min(w, h) // 6), fill=255)
    else: d.rectangle((0, 0, w - 1, h - 1), fill=255)
    return m


def cut(img, kind):
    a = img.split()[3]
    img.putalpha(ImageChops.multiply(a, shape_mask(img.size, kind)))


def inset_outline(img, kind, col, k=0.06):
    """모양 안쪽 테두리 선"""
    w, h = img.size
    m1 = shape_mask((w, h), kind)
    iw, ih = int(w * (1 - 2 * k)), int(h * (1 - 2 * k))
    m2 = Image.new("L", (w, h), 0); m2.paste(shape_mask((iw, ih), kind), ((w - iw) // 2, (h - ih) // 2))
    m3 = shape_mask((max(1, iw - 4), max(1, ih - 4)), kind); m2b = Image.new("L", (w, h), 0); m2b.paste(m3, ((w - iw) // 2 + 2, (h - ih) // 2 + 2))
    ring_m = ImageChops.subtract(m2, m2b)
    layer = Image.new("RGBA", (w, h), col); img.paste(layer, (0, 0), ring_m)


# ------------------------------------------------------------------ 새 회사 그림 (단순 기하 도형)
def lg_kestrel(d, cx, cy, r, fg, bg):            # 날개 펼친 새: 쐐기 세 개
    for k in (-1, 1):
        d.polygon([(cx, cy), (cx + k * r, cy - r * 0.5), (cx + k * r * 0.8, cy - r * 0.15)], fill=fg)
        d.polygon([(cx, cy + r * 0.1), (cx + k * r * 0.85, cy - r * 0.05), (cx + k * r * 0.6, cy + r * 0.25)], fill=fg)
    d.polygon([(cx - r * 0.12, cy - r * 0.2), (cx + r * 0.12, cy - r * 0.2), (cx, cy + r * 0.6)], fill=fg)
def lg_tallis(d, cx, cy, r, fg, bg):             # 원 안 굵은 T
    d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=fg, width=max(2, int(r * 0.15)))
    d.rectangle((cx - r * 0.6, cy - r * 0.55, cx + r * 0.6, cy - r * 0.3), fill=fg); d.rectangle((cx - r * 0.13, cy - r * 0.3, cx + r * 0.13, cy + r * 0.6), fill=fg)
def lg_ironvale(d, cx, cy, r, fg, bg):           # 겹친 산 두 개 + 아래 띠
    d.polygon([(cx - r, cy + r * 0.5), (cx - r * 0.25, cy - r * 0.7), (cx + r * 0.3, cy + r * 0.5)], fill=fg)
    d.polygon([(cx - r * 0.2, cy + r * 0.5), (cx + r * 0.45, cy - r * 0.3), (cx + r, cy + r * 0.5)], fill=fg)
    d.rectangle((cx - r, cy + r * 0.62, cx + r, cy + r * 0.8), fill=fg)
def lg_redforge(d, cx, cy, r, fg, bg):           # 모루 위 불꽃
    d.polygon([(cx - r * 0.9, cy + r * 0.2), (cx + r * 0.9, cy + r * 0.2), (cx + r * 0.5, cy + r * 0.45), (cx + r * 0.3, cy + r * 0.8), (cx - r * 0.3, cy + r * 0.8), (cx - r * 0.5, cy + r * 0.45)], fill=fg)
    d.polygon([(cx, cy - r), (cx + r * 0.4, cy - r * 0.2), (cx + r * 0.15, cy + r * 0.1), (cx - r * 0.15, cy + r * 0.1), (cx - r * 0.4, cy - r * 0.2)], fill=fg)
def lg_borealis(d, cx, cy, r, fg, bg):           # 오로라 물결 세 줄
    for k in range(3):
        pts = [(cx - r + i * r / 8, cy - r * 0.5 + k * r * 0.45 + math.sin(i * 0.8 + k) * r * 0.15) for i in range(17)]
        d.line(pts, fill=fg, width=max(2, int(r * 0.14)))
def lg_solenne(d, cx, cy, r, fg, bg):            # 해 + 햇살
    d.ellipse((cx - r * 0.45, cy - r * 0.45, cx + r * 0.45, cy + r * 0.45), fill=fg)
    for a in range(0, 360, 30):
        c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
        d.line((cx + c * r * 0.6, cy + s * r * 0.6, cx + c * r, cy + s * r), fill=fg, width=max(2, int(r * 0.1)))
def lg_goldfield(d, cx, cy, r, fg, bg):          # 지평선 위 반쪽 해 + 밭고랑
    d.pieslice((cx - r * 0.6, cy - r * 0.9, cx + r * 0.6, cy + r * 0.3), 180, 360, fill=fg)
    for k in range(3): d.line((cx - r, cy - r * 0.1 + k * r * 0.3 + r * 0.25, cx + r, cy + r * 0.1 + k * r * 0.3), fill=fg, width=max(2, int(r * 0.1)))
def lg_bramble(d, cx, cy, r, fg, bg):            # 열매 송이 + 잎
    for i, (ox, oy) in enumerate([(0, -0.35), (-0.32, 0), (0.32, 0), (0, 0.35), (-0.3, 0.6), (0.3, 0.6)][:5]):
        d.ellipse((cx + ox * r - r * 0.25, cy + oy * r - r * 0.25, cx + ox * r + r * 0.25, cy + oy * r + r * 0.25), fill=fg)
    d.polygon([(cx, cy - r * 0.55), (cx + r * 0.7, cy - r), (cx + r * 0.3, cy - r * 0.45)], fill=fg)
def lg_lumentra(d, cx, cy, r, fg, bg):           # 프리즘 삼각형 + 빛줄기
    d.polygon([(cx - r * 0.2, cy - r * 0.7), (cx + r * 0.4, cy + r * 0.6), (cx - r * 0.8, cy + r * 0.6)], outline=fg, width=max(2, int(r * 0.12)))
    for k in range(3): d.line((cx + r * 0.1, cy + k * r * 0.12 - r * 0.05, cx + r, cy - r * 0.3 + k * r * 0.3), fill=fg, width=max(1, int(r * 0.08)))
def lg_quillon(d, cx, cy, r, fg, bg):            # 깃펜 모양 Q
    d.ellipse((cx - r * 0.7, cy - r * 0.7, cx + r * 0.7, cy + r * 0.7), outline=fg, width=max(2, int(r * 0.18)))
    d.polygon([(cx + r * 0.2, cy + r * 0.2), (cx + r, cy + r * 0.95), (cx + r * 0.5, cy + r * 0.35)], fill=fg)
def lg_tidewell(d, cx, cy, r, fg, bg):           # 물결 위 배
    d.polygon([(cx - r * 0.8, cy), (cx + r * 0.8, cy), (cx + r * 0.55, cy + r * 0.35), (cx - r * 0.55, cy + r * 0.35)], fill=fg)
    d.rectangle((cx - r * 0.5, cy - r * 0.45, cx - r * 0.05, cy), fill=fg); d.rectangle((cx + r * 0.05, cy - r * 0.3, cx + r * 0.45, cy), fill=fg)
    d.line([(cx - r + i * r / 6, cy + r * 0.6 + math.sin(i * 1.3) * r * 0.1) for i in range(13)], fill=fg, width=max(2, int(r * 0.1)))
def lg_crosswind(d, cx, cy, r, fg, bg):          # 엇갈린 화살표 두 개
    for k in (1, -1):
        d.line((cx - r * 0.8, cy + k * r * 0.6, cx + r * 0.6, cy - k * r * 0.6), fill=fg, width=max(2, int(r * 0.16)))
        tx, ty = cx + r * 0.85, cy - k * r * 0.82
        d.polygon([(tx, ty), (tx - r * 0.45, ty + k * r * 0.05), (tx - r * 0.1, ty + k * r * 0.42)], fill=fg)
def lg_velamed(d, cx, cy, r, fg, bg):            # 십자 + 잎
    t = r * 0.22
    d.rectangle((cx - t, cy - r * 0.75, cx + t, cy + r * 0.75), fill=fg); d.rectangle((cx - r * 0.75, cy - t, cx + r * 0.75, cy + t), fill=fg)
    d.ellipse((cx + r * 0.25, cy - r * 0.95, cx + r * 0.95, cy - r * 0.45), fill=fg)
def lg_corinth(d, cx, cy, r, fg, bg):            # 이중 나선
    for ph in (0, math.pi):
        d.line([(cx + math.sin(i * 0.5 + ph) * r * 0.55, cy - r + i * r / 8) for i in range(17)], fill=fg, width=max(2, int(r * 0.12)))
    for i in range(1, 16, 3):
        y = cy - r + i * r / 8; x0 = cx + math.sin(i * 0.5) * r * 0.55; x1 = cx + math.sin(i * 0.5 + math.pi) * r * 0.55
        d.line((x0, y, x1, y), fill=fg, width=max(1, int(r * 0.06)))


# ------------------------------------------------------------------ 회사 목록: 이름표, 간판 글자, 한글, 분야, 본사 도시, 그림, 바탕, 글자색, 모양, 크기(w,h), 배치
COMPANIES = [
    ("halcyon", "HALCYON", "핼시온 모터스", "자동차", "Detroit", lg_halcyon, (24, 40, 80), (220, 232, 250), "rect", (5, 2), "left"),
    ("northriver", "NORTHRIVER", "노스리버 철강", "철강", "Pittsburgh", lg_northriver, (52, 60, 66), (210, 220, 224), "rect", (3, 3), "top"),
    ("corvane", "CORVANE", "코베인 에너지", "에너지", "Houston", lg_corvane, (30, 30, 34), (240, 150, 40), "hex", (3, 3), "top"),
    ("pellmark", "PELLMARK", "펠마크 식품", "식품", "Chicago", lg_pellmark, (236, 228, 200), (110, 120, 40), "arch", (3, 3), "top"),
    ("orison", "ORISON", "오리존 전자", "전자", "San Jose", lg_orison, (40, 26, 60), (200, 170, 240), "letters", (5, 1), "left"),
    ("meridian", "MERIDIAN", "메리디안 물류", "물류", "Los Angeles", lg_meridian, (230, 232, 236), (24, 46, 96), "disc", (3, 3), "ring"),
    ("arche", "ARCHE", "아르케 제약", "제약", "", lg_arche, (236, 240, 240), (20, 120, 120), "rect", (3, 3), "top"),
    ("kestrel", "KESTREL", "케스트럴 모터웍스", "자동차", "Nashville", lg_kestrel, (150, 24, 30), (250, 250, 250), "disc", (3, 3), "top"),
    ("tallis", "TALLIS", "탈리스 오토", "자동차", "Monterrey", lg_tallis, (20, 20, 22), (220, 200, 140), "pill", (5, 1), "left"),
    ("ironvale", "IRONVALE", "아이언베일 제강", "철강", "Cleveland", lg_ironvale, (90, 96, 102), (240, 120, 30), "hexflat", (3, 3), "top"),
    ("redforge", "REDFORGE", "레드포지", "철강", "Birmingham", lg_redforge, (110, 20, 20), (240, 200, 90), "shield", (3, 3), "top"),
    ("borealis", "BOREALIS", "보레알리스 석유", "에너지", "Calgary", lg_borealis, (16, 40, 70), (90, 230, 200), "arch", (4, 3), "top"),
    ("solenne", "SOLENNE", "솔렌 에너지", "에너지", "Dallas", lg_solenne, (250, 200, 40), (120, 50, 10), "round", (5, 2), "right"),
    ("goldfield", "GOLDFIELD", "골드필드 푸드", "식품", "Minneapolis", lg_goldfield, (40, 90, 40), (250, 220, 110), "round", (6, 2), "left"),
    ("bramble", "BRAMBLE", "브램블 앤 코", "식품", "Omaha", lg_bramble, (240, 232, 214), (100, 30, 80), "pill", (4, 1), "right"),
    ("lumentra", "LUMENTRA", "루멘트라", "전자", "Seattle", lg_lumentra, (12, 14, 20), (120, 220, 255), "rect", (4, 3), "top"),
    ("quillon", "QUILLON", "퀼론 시스템즈", "전자", "Austin", lg_quillon, (20, 24, 18), (170, 230, 60), "diamond", (3, 3), "center"),
    ("tidewell", "TIDEWELL", "타이드웰 해운", "물류", "Memphis", lg_tidewell, (20, 70, 140), (240, 246, 250), "rect", (5, 2), "right"),
    ("crosswind", "CROSSWIND", "크로스윈드 물류", "물류", "Atlanta", lg_crosswind, (230, 90, 30), (255, 255, 255), "letters", (5, 1), "right"),
    ("velamed", "VELAMED", "벨라메드", "제약", "Boston", lg_velamed, (250, 250, 250), (20, 140, 130), "round", (3, 3), "top"),
    ("corinth", "CORINTH", "코린스 바이오랩", "제약", "Philadelphia", lg_corinth, (50, 40, 110), (240, 240, 255), "disc", (3, 3), "ring"),
]


def logo_face(c):
    key, word, ko, sector, city, draw, bg, fg, shape, (w, h), layout = c
    bgA, fgA = bg + (255,), fg + (255,)
    def fn(img, ww, hh, b):
        W, H = img.size
        d = ImageDraw.Draw(img)
        if shape == "letters":                                                # 글자만 떠 있는 채널 간판
            img.paste((0, 0, 0, 0), (0, 0, W, H))
            r = H * 0.38
            if layout == "left":
                draw(d, H * 0.5, H * 0.5, r, fgA, bgA); text(img, word, (W / D + H / D) / 2, hh / D / 2 + 0.5, 2 if len(word) * 12 < W - H else 1, fgA)
            else:
                draw(d, W - H * 0.5, H * 0.5, r, fgA, bgA); text(img, word, (W / D - H / D) / 2, hh / D / 2 + 0.5, 2 if len(word) * 12 < W - H else 1, fgA)
            return
        img.paste(bgA, (0, 0, W, H))
        inset_outline(img, shape, fgA, 0.04)
        px = 2 if len(word) * 12 <= W * 0.86 else 1
        if layout == "top":
            r = min(W, H) * 0.26; draw(d, W / 2, H * 0.4, r, fgA, bgA); text(img, word, W / D / 2, H / D * 0.8, px, fgA)
        elif layout == "center":
            r = min(W, H) * 0.26; draw(d, W / 2, H * 0.42, r, fgA, bgA); text(img, word, W / D / 2, H / D * 0.74, 1, fgA)
        elif layout == "ring":
            r = min(W, H) * 0.22; draw(d, W / 2, H * 0.47, r, fgA, bgA)
            text(img, word, W / D / 2, H / D * 0.8, 1 if px == 1 or len(word) > 6 else 2, fgA)
        elif layout == "left":
            r = H * 0.33; draw(d, H * 0.52, H / 2, r, fgA, bgA)
            room = W - H * 1.05; px = 2 if len(word) * 12 <= room else 1
            text(img, word, (H * 1.0 + W) / 2 / D, H / D / 2, px, fgA)
        elif layout == "right":
            r = H * 0.33; draw(d, W - H * 0.52, H / 2, r, fgA, bgA)
            room = W - H * 1.05; px = 2 if len(word) * 12 <= room else 1
            text(img, word, (W - H * 1.0) / 2 / D, H / D / 2, px, fgA)
        cut(img, shape)
    return fn


def logo_boxes(c):
    shape, (w, h) = c[8], c[9]
    W, H = 16 * w, 16 * h
    cut_shape = shape not in ("rect",)
    face = logo_face(c)
    faces = ("north",) if shape == "letters" else (("north", "south") if cut_shape else None)
    boxes = [Box((0, 0.5, 14.4), (W, H - 0.5, 15.4), "sign_plastic", faces=faces, decal={"north": face}, glow={"north"} if shape in ("letters",) or c[0] in ("lumentra", "orison") else False)]
    if shape == "letters":                                                    # 글자 뒤 받침 레일
        boxes.append(Box((4, H / 2 - 1.5, 15.2), (W - 4, H / 2 + 1.5, 16), "steel_dark"))
    else:                                                                     # 벽 고정 브래킷
        for bx in (W * 0.25, W * 0.75):
            boxes.append(Box((bx - 1, H / 2 - 2, 15.4), (bx + 1, H / 2 + 2, 16), "steel_dark"))
    return boxes


# ------------------------------------------------------------------ 편의점 체인 (가상): 가로 간판(6×1) + 기둥 간판(2×4), 체인마다 로고 위치·무늬가 다름
def cv_ziplo(img, w, h, b):            # 주황 바탕 + 청록 사선 띠, 번개 배지 왼쪽, 이름 오른쪽, 24 작은 원
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((240, 120, 30, 255), (0, 0, W, H))
    d.polygon([(W * 0.18, 0), (W * 0.26, 0), (W * 0.14, H), (W * 0.06, H)], fill=(20, 150, 150, 255))
    d.ellipse((P(2), P(2), P(14), P(14)), fill=(255, 255, 255, 255))
    d.polygon([(P(9), P(3.5)), (P(5), P(8.5)), (P(8), P(8.5)), (P(6.5), P(12.5)), (P(11), P(7)), (P(8), P(7))], fill=(240, 120, 30, 255))
    text(img, "ZIPLO", 52, 8, 2, (255, 255, 255, 255))
    d.ellipse((P(80), P(3), P(91), P(14)), fill=(20, 150, 150, 255)); text(img, "24", 85.5, 8.5, 1, (255, 255, 255, 255))
def cv_minute(img, w, h, b):           # 흰 바탕, 위 빨강·아래 파랑 띠, 이름 왼쪽, 시계 상자 오른쪽
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((246, 246, 242, 255), (0, 0, W, H))
    d.rectangle((0, 0, W, P(3)), fill=(200, 30, 40, 255)); d.rectangle((0, H - P(3), W, H), fill=(30, 60, 150, 255))
    text(img, "MINUTEBOX", 36, 8, 1, (30, 60, 150, 255))
    d.rectangle((P(76), P(3.5), P(90), P(12.5)), outline=(200, 30, 40, 255), width=P(1))
    d.ellipse((P(79), P(4.5), P(87), P(11.5)), outline=(30, 60, 150, 255), width=2); d.line((P(83), P(8), P(83), P(5.6)), fill=(30, 60, 150, 255), width=2); d.line((P(83), P(8), P(85), P(8)), fill=(30, 60, 150, 255), width=2)
def cv_lumo(img, w, h, b):             # 초록 바탕, 이름을 가운데 로고가 둘로 가름 "LU ● MO", 양 끝 잎 무늬
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((30, 120, 70, 255), (0, 0, W, H))
    text(img, "LU", 38, 8, 2, (255, 255, 255, 255)); text(img, "MO", 58, 8, 2, (255, 255, 255, 255))
    d.ellipse((P(43), P(2.5), P(53), P(12.5)), fill=(250, 220, 60, 255)); d.ellipse((P(45.5), P(5), P(50.5), P(10)), fill=(30, 120, 70, 255))
    for x0 in (4, 82):
        d.ellipse((P(x0), P(4), P(x0 + 10), P(12)), fill=(120, 190, 90, 255)); d.line((P(x0 + 1), P(11), P(x0 + 9), P(5)), fill=(30, 120, 70, 255), width=2)
def cv_cubiq(img, w, h, b):            # 검정·보라, 아이소 상자 아이콘이 위쪽 가운데 걸침, 이름은 아래쪽으로 넓게
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((24, 18, 36, 255), (0, 0, W, H))
    d.rectangle((0, H - P(5), W, H), fill=(120, 60, 200, 255))
    cx, cy, s = P(16), P(7), P(5)
    d.polygon([(cx, cy - s), (cx + s, cy - s / 2), (cx, cy), (cx - s, cy - s / 2)], fill=(200, 170, 255, 255))
    d.polygon([(cx - s, cy - s / 2), (cx, cy), (cx, cy + s), (cx - s, cy + s / 2)], fill=(150, 100, 230, 255))
    d.polygon([(cx + s, cy - s / 2), (cx, cy), (cx, cy + s), (cx + s, cy + s / 2)], fill=(100, 60, 170, 255))
    text(img, "CUBIQ", 56, 6.5, 2, (255, 255, 255, 255))
    text(img, "OPEN 24", 56, 13.5, 1, (24, 18, 36, 255))
STORES = [("ziplo", "지플로 24", cv_ziplo, (240, 120, 30)), ("minutebox", "미닛박스", cv_minute, (200, 30, 40)),
          ("lumo", "루모", cv_lumo, (30, 120, 70)), ("cubiq", "큐빅", cv_cubiq, (120, 60, 200))]


def store_fascia(fn):
    return [Box((0, 0.5, 13.6), (96, 15.5, 16), "sign_plastic", decal={"north": fn}, glow={"north"})]


def pylon_top_ziplo(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img); img.paste((240, 120, 30, 255), (0, 0, W, H))
    d.ellipse((W / 2 - P(9), P(2), W / 2 + P(9), P(20)), fill=(255, 255, 255, 255))
    d.polygon([(W / 2 + P(2), P(4)), (W / 2 - P(5), P(12)), (W / 2, P(12)), (W / 2 - P(2.5), P(18.5)), (W / 2 + P(5), P(9.5)), (W / 2, P(9.5))], fill=(240, 120, 30, 255))
    text(img, "ZIPLO", w / D / 2, 27, 1, (255, 255, 255, 255)); text(img, "24", w / D / 2, 34, 2, (20, 150, 150, 255))
def pylon_top_minute(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img); img.paste((246, 246, 242, 255), (0, 0, W, H))
    d.rectangle((0, 0, W, P(6)), fill=(200, 30, 40, 255)); d.rectangle((0, H - P(6), W, H), fill=(30, 60, 150, 255))
    text(img, "MINUTE", w / D / 2, 13, 1, (30, 60, 150, 255)); text(img, "BOX", w / D / 2, 21, 2, (200, 30, 40, 255))
    d.rectangle((P(4), P(26), W - P(4), P(34)), fill=(20, 20, 20, 255)); text(img, "--.--", w / D / 2, 30, 1, (255, 80, 60, 255))
def pylon_top_lumo(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img); img.paste((30, 120, 70, 255), (0, 0, W, H))
    d.ellipse((W / 2 - P(10), P(3), W / 2 + P(10), P(23)), fill=(250, 220, 60, 255)); d.ellipse((W / 2 - P(5), P(8), W / 2 + P(5), P(18)), fill=(30, 120, 70, 255))
    text(img, "LUMO", w / D / 2, 31, 2, (255, 255, 255, 255))
def pylon_top_cubiq(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img); img.paste((24, 18, 36, 255), (0, 0, W, H))
    cx, cy, s = W / 2, P(13), P(9)
    d.polygon([(cx, cy - s), (cx + s, cy - s / 2), (cx, cy), (cx - s, cy - s / 2)], fill=(200, 170, 255, 255))
    d.polygon([(cx - s, cy - s / 2), (cx, cy), (cx, cy + s), (cx - s, cy + s / 2)], fill=(150, 100, 230, 255))
    d.polygon([(cx + s, cy - s / 2), (cx, cy), (cx, cy + s), (cx + s, cy + s / 2)], fill=(100, 60, 170, 255))
    text(img, "CUBIQ", w / D / 2, 32, 1, (255, 255, 255, 255))
PYLON_TOP = {"ziplo": (pylon_top_ziplo, "rect"), "minutebox": (pylon_top_minute, "rect"), "lumo": (pylon_top_lumo, "disc"), "cubiq": (pylon_top_cubiq, "diamond")}


def pylon(top_fn, shape, pole="steel_dark"):
    def face(img, w, h, b):
        top_fn(img, w, h, b)
        if shape != "rect": cut(img, shape)
    faces = None if shape == "rect" else ("north", "south")
    return [Box((14, 0, 6), (18, 26, 10), pole), Box((10, 0, 4), (22, 1.5, 12), "concrete"),
            Box((0, 26, 7), (32, 64, 9), "sign_plastic", faces=faces, decal={"north": face, "south": face}, glow={"north", "south"})]


# ------------------------------------------------------------------ 주유소 브랜드 기둥 간판 (에너지 회사 소유 → 로고 허용)
def gas_face(c):
    key, word, ko, sector, city, draw, bg, fg = c[:8]
    def fn(img, w, h, b):
        W, H = img.size; d = ImageDraw.Draw(img)
        img.paste(bg + (255,), (0, 0, W, H))
        draw(d, W / 2, P(10), P(7), fg + (255,), bg + (255,))
        text(img, word, w / D / 2, 21, 1, fg + (255,))
        for k, lab in enumerate(("REG", "DSL")):
            y = 27 + k * 7
            d.rectangle((P(2), P(y - 2.6), W - P(2), P(y + 2.6)), fill=(16, 16, 16, 255))
            text(img, lab, 7, y, 1, (230, 230, 230, 255)); text(img, "--.-", 22, y, 1, (255, 90, 50, 255))
    return fn
def gas_pylon(c):
    return [Box((13, 0, 6), (19, 22, 10), "steel_dark"), Box((10, 0, 4), (22, 1.5, 12), "concrete"),
            Box((1, 22, 6), (31, 62, 10), "sign_plastic", decal={"north": gas_face(c), "south": gas_face(c)}, glow={"north", "south"}),
            Box((0, 62, 5), (32, 64, 11), "steel_dark")]


# ------------------------------------------------------------------ 학교 간판: 외벽 큰 간판(6×2, 교표 + 학교 종류) + 정문 기념비(4×2, 벽돌 + 휴교 안내판)
def crest(d, cx, cy, r, c1, c2):
    """교표: 금테 방패 안에 펼친 책과 횃불, 아래 리본"""
    def shield(rr):
        return [(cx - rr, cy - rr), (cx + rr, cy - rr), (cx + rr, cy + rr * 0.1)] + \
               [(cx + rr * math.cos(math.radians(a)) * (1 - a / 400), cy + rr * 0.1 + rr * 1.0 * math.sin(math.radians(a))) for a in range(0, 181, 12)] + [(cx - rr, cy + rr * 0.1)]
    d.polygon(shield(r), fill=c2)
    d.polygon(shield(r * 0.84), fill=c1)
    wht = (250, 250, 246, 255)
    d.polygon([(cx - r * 0.62, cy + r * 0.05), (cx - r * 0.04, cy + r * 0.2), (cx - r * 0.04, cy + r * 0.62), (cx - r * 0.62, cy + r * 0.46)], fill=wht)
    d.polygon([(cx + r * 0.62, cy + r * 0.05), (cx + r * 0.04, cy + r * 0.2), (cx + r * 0.04, cy + r * 0.62), (cx + r * 0.62, cy + r * 0.46)], fill=wht)
    d.rectangle((cx - r * 0.07, cy - r * 0.45, cx + r * 0.07, cy + r * 0.02), fill=c2)
    d.ellipse((cx - r * 0.2, cy - r * 0.8, cx + r * 0.2, cy - r * 0.4), fill=(250, 150, 40, 255))
    d.ellipse((cx - r * 0.1, cy - r * 0.68, cx + r * 0.1, cy - r * 0.48), fill=(255, 230, 120, 255))
    d.polygon([(cx - r * 1.15, cy + r * 0.85), (cx + r * 1.15, cy + r * 0.85), (cx + r * 1.0, cy + r * 1.1), (cx - r * 1.0, cy + r * 1.1)], fill=c2)
SCHOOL_TYPES = [("elementary", "ELEMENTARY", "초등학교 간판", (30, 90, 160), (250, 210, 60)),
                ("middle", "MIDDLE", "중학교 간판", (30, 110, 70), (245, 245, 240)),
                ("high", "HIGH", "고등학교 간판", (120, 24, 36), (240, 200, 90))]
def school_face(word, c1, c2):
    def fn(img, w, h, b):
        W, H = img.size; d = ImageDraw.Draw(img)
        img.paste(c1 + (255,), (0, 0, W, H))
        d.rectangle((P(1.5), P(1.5), W - P(1.5), H - P(1.5)), outline=c2 + (255,), width=P(1))
        d.rectangle((0, H - P(7), W, H), fill=c2 + (255,))
        crest(d, P(22), P(20), P(14), c1 + (255,), c2 + (255,))
        room = W - P(46)
        px = 4 if len(word) * 24 <= room else 3 if len(word) * 18 <= room else 2
        cxu = (44 + 128) / 2
        text(img, word, cxu, 13, px, c2 + (255,))
        text(img, "SCHOOL", cxu, 29, 3, c2 + (255,))
        text(img, "EST. 19" + str(40 + len(word) * 3), cxu, 44.5, 1, c1 + (255,))
    return fn
def school_sign(word, c1, c2):
    return [Box((0, 0.5, 13.5), (128, 47.5, 16), "sign_plastic", decal={"north": school_face(word, c1, c2)}),
            Box((-0.01, 47.5, 12.5), (128.01, 48, 16), "steel_dark")]
def marquee(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((16, 16, 18, 255), (0, 0, W, H))
    text(img, "SCHOOL CLOSED", w / D / 2, 4, 1, (255, 255, 255, 255))
    text(img, "STAY SAFE", w / D / 2, 11, 1, (255, 200, 60, 255))
def monument_panel(img, w, h, b):
    W, H = img.size; d = ImageDraw.Draw(img)
    img.paste((40, 40, 46, 255), (0, 0, W, H))
    crest(d, P(9), P(7), P(5), (40, 40, 46, 255), (200, 170, 80, 255))
    text(img, "PUBLIC", 36, 5, 1, (230, 220, 180, 255)); text(img, "SCHOOLS", 36, 11, 2, (230, 220, 180, 255))
SCHOOL_MONUMENT = [
    Box((0, 0, 4), (64, 12, 12), "brick_sign"), Box((-1, 12, 3), (65, 14, 13), "limestone"),
    Box((2, 14, 5), (62, 30, 11), "brick_sign"), Box((6, 15, 4.4), (58, 29, 5), "dark", decal={"north": monument_panel}),
    Box((-1, 30, 3), (65, 32, 13), "limestone"),
    Box((8, 2, 3.4), (56, 11, 4), "dark", decal={"north": marquee}, glow={"north"}),
]

def _logo_entry(c):
    return (f"logo_{c[0]}", logo_boxes(c), (c[9][0], c[9][1], 1), "minecraft:cutout" if c[8] != "rect" else "", c[2] + " 로고 간판", c[1].title() + " Logo Sign", "logo")

ALL4 = [_logo_entry(c) for c in COMPANIES] + \
    [(f"store_sign_{s[0]}", store_fascia(s[2]), (6, 1, 1), "", s[1] + " 간판", s[0].title() + " Store Sign", "sign") for s in STORES] + \
    [(f"store_pylon_{s[0]}", pylon(*PYLON_TOP[s[0]]), (2, 4, 1), "minecraft:cutout", s[1] + " 기둥 간판", s[0].title() + " Pylon Sign", "sign") for s in STORES] + \
    [(f"gas_pylon_{c[0]}", gas_pylon(c), (2, 4, 1), "", c[2] + " 주유소 간판", c[1].title() + " Gas Sign", "sign") for c in COMPANIES if c[3] == "에너지"] + \
    [(f"school_sign_{k}", school_sign(word, c1, c2), (8, 3, 1), "", ko, k.title() + " School Sign", "sign") for k, word, ko, c1, c2 in SCHOOL_TYPES] + \
    [("school_monument", SCHOOL_MONUMENT, (4, 2, 1), "", "학교 정문 기념비 간판", "School Monument Sign", "sign")]

"""18차 오브젝트 (요구 #183 지하철 휴대폰 매장): 가상의 통신 3사가 함께 여는 통합 매장 '폰마루 (PHONE MARU)'.
참고: tools/reference/subway_phone_shop (01 · 02 입구 섬 매대 · 세움 배너, 03 매입한 중고폰 바구니, 04 매장 안 유리 진열장).
실존 통신사 · 매장 상호 · 로고(빨강 나비 · 빨강/검정 · 자홍 계열 등)와 겹치지 않는 오리지날:
  누리텔 NURITEL  — 청록 #12A8A2 · 둥근 네모 안 점 하나 + 퍼져 나가는 물결 두 줄
  온새 모바일 ONSAE — 연두 #78BE3C · 흰 원 안 두 잎이 겹친 새(날개)
  다솜 5G DASOM   — 군청 #2B58D2 · 동그라미 'd' 고리 + 노란 네 갈래 별
  폰마루 (매장)   — 남색 바탕 · 휴대폰 모양 안에 세 사 색 띠 지붕(마루) — 세 회사 '협업 매장' 표시
단위 1/16 블록, 정면 = 북쪽(z 작은 쪽), 벽에 붙는 물건은 뒤가 z=16. 글씨 · 로고는 고해상도(DH) 재질로 직접 그림."""
import math, random
import numpy as np
from PIL import Image, ImageDraw
from core import Box, DH, MATS, solid, glass_fn
from specs13 import font
import specs2, specs6, specs8, specs11, specs13, specs14, specs16, specs17     # 재질
from specs17 import hires, txt
import specs17

NURI, NURI_D = (18, 168, 162), (8, 110, 108)
ONSAE, ONSAE_D = (120, 190, 60), (70, 130, 34)
DASOM, DASOM_D, STAR = (43, 88, 210), (24, 52, 140), (255, 206, 48)
NAVY, NAVY_L, WHITE, GOLD = (16, 24, 48), (30, 44, 84), (250, 250, 246), (236, 196, 92)
PINK, YEL = (255, 120, 150), (255, 226, 70)
MATS.update({
    "phone_body_navy": solid((22, 30, 54), 3, 0.86, 0.02),
    "slatwall": solid((228, 228, 224), 3, 0.9, 0.02),
    "bin_white": solid((236, 236, 232), 3, 0.9, 0.03),
    "bin_pink": solid((236, 120, 160), 3, 0.9, 0.03),
    "desk_white": solid((240, 240, 236), 2, 0.92, 0.01),
    "phone_black": solid((20, 22, 26), 2, 0.85, 0.0),
    "phone_silver": solid((196, 200, 206), 3, 0.85, 0.01, brushed=True),
    "phone_gold": solid((214, 190, 150), 3, 0.85, 0.01, brushed=True),
    "phone_blue": solid((70, 100, 160), 3, 0.85, 0.01),
    "phone_pink": solid((230, 170, 180), 3, 0.85, 0.01),
    "case_lime": solid((150, 210, 90), 3, 0.9, 0.0),
    "case_teal": solid((40, 170, 170), 3, 0.9, 0.0),
    "case_purple": solid((130, 90, 180), 3, 0.9, 0.0),
    "case_clear": solid((210, 220, 226), 2, 0.9, 0.0),
    "showcase_floor": solid((236, 238, 240), 2, 0.95, 0.0),
})
MATS["show_glass"] = glass_fn((214, 232, 240), 56)
BRANDS = ("nuri", "onsae", "dasom")
BCOL = {"nuri": (NURI, NURI_D), "onsae": (ONSAE, ONSAE_D), "dasom": (DASOM, DASOM_D)}
BNAME = {"nuri": ("누리텔", "NURITEL"), "onsae": ("온새모바일", "ONSAE"), "dasom": ("다솜5G", "DASOM")}


# ------------------------------------------------------------------ 로고 (4배로 그려 줄임)
def _canvas(R):
    S = 4; n = int(R * 2 * S) + 4
    L = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    return L, ImageDraw.Draw(L), n / 2, R * S
def _paste(img, L, cx, cy, R):
    L = L.resize((int(R * 2) + 1, int(R * 2) + 1), Image.LANCZOS)
    img.alpha_composite(L, (int(cx - L.width / 2), int(cy - L.height / 2)))
    specs17.LOG.setdefault(id(img), []).append(("[로고]", (cx - R * 0.95, cy - R * 0.95, cx + R * 0.95, cy + R * 0.95)))

def logo_nuri(img, cx, cy, R):
    """누리텔 (누리 = 온 세상): 청록 둥근 네모 + 흰 지구 고리 + 고리를 가로지르는 물결 한 줄 + 오른쪽 위 작은 점(위성)"""
    L, d, c, r = _canvas(R)
    d.rounded_rectangle((c - r, c - r, c + r, c + r), radius=r * 0.42, fill=NURI + (255,))
    d.rounded_rectangle((c - r * 0.9, c - r * 0.9, c + r * 0.9, c - r * 0.05), radius=r * 0.36, fill=(36, 190, 182, 255))
    rr, lw = r * 0.56, max(2, int(r * 0.14))
    d.ellipse((c - rr, c - rr, c + rr, c + rr), outline=WHITE + (255,), width=lw)
    pts = [(c - rr * 1.25 + t * rr * 2.5 / 24, c + math.sin(t / 24 * math.pi * 2) * rr * 0.32) for t in range(25)]
    d.line(pts, fill=WHITE + (255,), width=lw, joint="curve")
    d.ellipse((c + r * 0.5, c - r * 0.78, c + r * 0.76, c - r * 0.52), fill=(255, 236, 120, 255))
    _paste(img, L, cx, cy, R)

def logo_onsae(img, cx, cy, R):
    """온새 (온 = 모든, 새): 연두 원 테 + 흰 원 + 오른쪽 위로 나는 제비(갈라진 꼬리 · 위로 든 날개) 실루엣"""
    L, d, c, r = _canvas(R)
    d.ellipse((c - r, c - r, c + r, c + r), fill=ONSAE + (255,))
    d.ellipse((c - r * 0.8, c - r * 0.8, c + r * 0.8, c + r * 0.8), fill=WHITE + (255,))
    P = [(0.56, -0.12), (0.74, -0.08), (0.56, 0.02), (0.12, 0.2), (-0.7, 0.5), (-0.4, 0.18), (-0.82, 0.16), (-0.2, 0.0),
         (-0.02, -0.04), (-0.38, -0.62), (0.22, -0.2), (0.4, -0.18)]
    d.polygon([(c + x * r * 0.78, c + y * r * 0.78 + r * 0.06) for x, y in P], fill=ONSAE_D + (255,))
    d.ellipse((c + r * 0.36, c - r * 0.1, c + r * 0.44, c - r * 0.02), fill=WHITE + (255,))                    # 눈
    _paste(img, L, cx, cy, R)

def logo_dasom(img, cx, cy, R):
    """다솜: 군청 원 + 흰 'd' 고리(동그라미 + 오른쪽 세로 획) + 오른쪽 위 노란 네 갈래 별"""
    L, d, c, r = _canvas(R)
    d.ellipse((c - r, c - r, c + r, c + r), fill=DASOM + (255,))
    rr, lw = r * 0.36, max(2, int(r * 0.17))
    ox, oy = c - r * 0.12, c + r * 0.14
    d.ellipse((ox - rr, oy - rr, ox + rr, oy + rr), outline=WHITE + (255,), width=lw)
    d.rounded_rectangle((ox + rr - lw, oy - rr * 1.9, ox + rr, oy + rr), radius=lw * 0.4, fill=WHITE + (255,))
    sx, sy, s = c + r * 0.5, c - r * 0.48, r * 0.3
    d.polygon([(sx, sy - s), (sx + s * 0.22, sy - s * 0.22), (sx + s, sy), (sx + s * 0.22, sy + s * 0.22), (sx, sy + s), (sx - s * 0.22, sy + s * 0.22), (sx - s, sy), (sx - s * 0.22, sy - s * 0.22)],
              fill=STAR + (255,))
    _paste(img, L, cx, cy, R)

LOGO = {"nuri": logo_nuri, "onsae": logo_onsae, "dasom": logo_dasom}

def logo_maru(img, cx, cy, R):
    """폰마루: 남색 원 안 흰 휴대폰 + 화면 위 세 사 색 띠로 된 지붕(마루) + 아래 홈 단추 점"""
    L, d, c, r = _canvas(R)
    d.ellipse((c - r, c - r, c + r, c + r), fill=NAVY_L + (255,))
    d.ellipse((c - r * 0.93, c - r * 0.93, c + r * 0.93, c + r * 0.93), outline=GOLD + (255,), width=max(1, int(r * 0.05)))
    pw, ph = r * 0.82, r * 1.3
    d.rounded_rectangle((c - pw / 2, c - ph / 2 + r * 0.08, c + pw / 2, c + ph / 2 + r * 0.08), radius=r * 0.14, fill=WHITE + (255,))
    for k, col in enumerate((NURI, ONSAE, DASOM)):                                   # 지붕 (세 줄 띠, 가운데가 솟음)
        y = c - ph / 2 + r * (0.32 + 0.15 * k)
        d.polygon([(c - pw / 2 + r * 0.08, y + r * 0.2), (c, y - r * 0.02), (c + pw / 2 - r * 0.08, y + r * 0.2), (c + pw / 2 - r * 0.08, y + r * 0.31), (c, y + r * 0.11), (c - pw / 2 + r * 0.08, y + r * 0.31)],
                  fill=col + (255,))
    d.ellipse((c - r * 0.07, c + ph / 2 - r * 0.12, c + r * 0.07, c + ph / 2 + r * 0.02), fill=NAVY_L + (255,))
    _paste(img, L, cx, cy, R)


def chip(img, x, cy, h, b, dark=False, maxw=None):
    """브랜드 칩: 로고 + 한글 이름 (+ 영문 작게). maxw = 칩 전체 폭 한도"""
    u = DH; R = h * 0.42
    LOGO[b](img, x + R, cy, R)
    ko, en = BNAME[b]
    col = WHITE if dark else BCOL[b][1]
    room = (maxw - 2 * R - 0.8 * u) if maxw else None
    w1 = txt(img, ko, x + 2 * R + 0.6 * u, cy - h * 0.14, h * 0.5, col, anchor="lm", maxw=room)
    txt(img, en, x + 2 * R + 0.7 * u, cy + h * 0.3, h * 0.26, (190, 200, 220) if dark else BCOL[b][0], fname="sans_bold", anchor="lm", maxw=room)
    return 2 * R + 0.6 * u + w1


# ------------------------------------------------------------------ 가게 앞 간판 띠 (2 · 3 · 4칸): 폰마루 + 3사 칩 + 서비스 띠
def sign_painter(nb):
    def paint(img, face):
        w, h = img.size; u = DH
        a = np.zeros((h, w, 4), np.float32)
        yy = np.linspace(0, 1, h)[:, None]
        a[..., :3] = np.array(NAVY, np.float32) * (1.25 - 0.4 * yy)[..., None]; a[..., 3] = 255
        img.paste(Image.fromarray(a.clip(0, 255).astype(np.uint8), "RGBA"), (0, 0))
        d = ImageDraw.Draw(img)
        bw = w / 3                                                                   # 위 세 사 색 띠 (협업 표시)
        for k, col in enumerate((NURI, ONSAE, DASOM)): d.rectangle((int(k * bw), 0, int((k + 1) * bw), int(0.8 * u)), fill=col + (255,))
        d.rectangle((0, h - int(0.8 * u), w, h), fill=(10, 12, 20, 255))
        d.rectangle((0, 0, int(0.6 * u), h), fill=(10, 12, 20, 255)); d.rectangle((w - int(0.6 * u), 0, w, h), fill=(10, 12, 20, 255))
        R = 5.6 * u if nb >= 3 else 5.0 * u
        lx = 0.6 * u + R + 1.0 * u
        logo_maru(img, lx, h * 0.46, R)
        x0 = lx + R + 1.2 * u
        if nb >= 3:
            nw = 30 * u if nb >= 4 else 22 * u
            tw = txt(img, "폰마루", x0, h * 0.36, 7.4 * u, WHITE, stroke=0.35 * u, stroke_fill=(6, 10, 24), anchor="lm", maxw=nw)
            txt(img, "3사 통합 공식 매장", x0, h * 0.7, 2.6 * u, GOLD + (255,), fname="sans_bold", anchor="lm", maxw=tw + 4 * u)
            cx = x0 + max(tw, 20 * u) + 2.4 * u
            room = w - cx - 1.6 * u
            if nb >= 4:                                                              # 칩 세 개(로고 위 · 이름 아래) + 아래 서비스 띠
                step = room / 3
                for k, b in enumerate(BRANDS):
                    x = cx + k * step
                    d.rounded_rectangle((x, h * 0.1, x + step - 0.8 * u, h * 0.62), radius=1.4 * u, fill=WHITE + (255,))
                    LOGO[b](img, x + (step - 0.8 * u) / 2, h * 0.29, 2.6 * u)
                    txt(img, BNAME[b][0], x + (step - 0.8 * u) / 2, h * 0.52, 1.9 * u, BCOL[b][1] + (255,), maxw=step - 1.6 * u)
                d.rounded_rectangle((cx, h * 0.67, w - 1.6 * u, h * 0.92), radius=1.2 * u, fill=(6, 10, 24, 255))
                txt(img, "번호이동 · 기기변경 · 중고폰 매입", (cx + w - 1.6 * u) / 2, h * 0.795, 2.6 * u, YEL + (255,), maxw=w - cx - 3 * u)
            else:                                                                    # 3칸: 칩 세 개 세로 줄
                d.rounded_rectangle((cx, h * 0.1, w - 1.6 * u, h * 0.9), radius=1.4 * u, fill=WHITE + (255,))
                for k, b in enumerate(BRANDS):
                    chip(img, cx + 0.8 * u, h * (0.24 + 0.26 * k), 3.6 * u, b, maxw=w - 1.6 * u - cx - 1.4 * u)
        else:                                                                        # 2칸: 상호 + 작은 로고 셋
            room = w - x0 - 1.4 * u
            txt(img, "폰마루", x0 + room / 2, h * 0.36, 6.6 * u, WHITE, stroke=0.3 * u, stroke_fill=(6, 10, 24), maxw=room)
            for k, b in enumerate(BRANDS):
                LOGO[b](img, x0 + room / 2 + (k - 1) * 4.6 * u, h * 0.72, 1.9 * u)
    return paint

def sign_boxes(nb):
    W = nb * 16
    return [Box((0, 0, 0.5), (W, 16, 16), hires("steel_dark", sign_painter(nb)), glow={"north"}),
            Box((0, 15.2, 0), (W, 16, 0.5), "steel_dark"), Box((0, 0, 0), (W, 0.8, 0.5), "steel_dark")]


# ------------------------------------------------------------------ 휴대폰 그림 (화면 · 뒷면)
WALL = [((40, 80, 200), (180, 90, 220)), ((250, 140, 60), (240, 60, 120)), ((30, 160, 140), (20, 60, 120)), ((60, 60, 70), (20, 20, 30)),
        ((120, 200, 250), (250, 250, 250)), ((40, 140, 60), (230, 220, 90)), ((200, 40, 60), (40, 20, 60)), ((230, 230, 240), (160, 170, 200))]
def phone_face(d, x, y, w, h, k, used=False, lit=True):
    """앞면: 테두리 · 화면(바탕 그라데이션 대신 위/아래 두 색 + 시계) — 중고는 금 간 화면 · 꺼진 화면"""
    d.rounded_rectangle((x, y, x + w, y + h), radius=max(1, w * 0.16), fill=(16, 16, 20, 255))
    sx0, sy0, sx1, sy1 = x + max(1, w * 0.08), y + max(1, h * 0.05), x + w - max(1, w * 0.08), y + h - max(1, h * 0.05)
    if lit:
        c0, c1 = WALL[k % len(WALL)]
        d.rectangle((sx0, sy0, sx1, (sy0 + sy1) / 2), fill=c0 + (255,)); d.rectangle((sx0, (sy0 + sy1) / 2, sx1, sy1), fill=c1 + (255,))
        if w >= 6: d.rectangle((sx0 + (sx1 - sx0) * 0.3, sy0 + (sy1 - sy0) * 0.16, sx1 - (sx1 - sx0) * 0.3, sy0 + (sy1 - sy0) * 0.22), fill=(255, 255, 255, 230))
    else:
        d.rectangle((sx0, sy0, sx1, sy1), fill=(28, 30, 36, 255))
        d.line((sx0, sy0 + (sy1 - sy0) * 0.3, sx1, sy0 + (sy1 - sy0) * 0.12), fill=(60, 64, 70, 255), width=1)
    if used and (k % 3 == 0):
        d.line((sx0 + (sx1 - sx0) * 0.2, sy0, sx1 - (sx1 - sx0) * 0.1, sy1), fill=(210, 214, 220, 255), width=1)        # 금 간 화면
        d.line((sx0 + (sx1 - sx0) * 0.6, sy0 + (sy1 - sy0) * 0.4, sx0, sy0 + (sy1 - sy0) * 0.7), fill=(210, 214, 220, 255), width=1)

def phones_top(n_rows, cols, seed, used=False):
    """진열장 바닥(위에서 봄): 누운 폰 줄 + 가격표"""
    def paint(img, face):
        w, h = img.size; u = DH
        d = ImageDraw.Draw(img); rnd = random.Random(seed)
        d.rectangle((0, 0, w, h), fill=(238, 240, 244, 255))
        pw, ph = w / cols, h / n_rows
        for r_ in range(n_rows):
            for c_ in range(cols):
                x, y = c_ * pw + pw * 0.14, r_ * ph + ph * 0.06
                phone_face(d, x, y, pw * 0.72, ph * 0.66, rnd.randrange(99), used=used, lit=not used or rnd.random() < 0.4)
                d.rectangle((x, y + ph * 0.72, x + pw * 0.72, y + ph * 0.9), fill=(255, 236, 90, 255) if rnd.random() < 0.6 else (255, 255, 255, 255))
                d.line((x + pw * 0.1, y + ph * 0.81, x + pw * 0.6, y + ph * 0.81), fill=(220, 40, 40, 255), width=1)
    return paint


# ------------------------------------------------------------------ 유리 진열 카운터 (1칸): 사진 04 — 검정 앞판 금빛 글씨 + 유리 안 폰 줄
def showcase_front(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(14, 14, 16, 255))
    d.rectangle((0, int(0.4 * u), w, int(0.8 * u)), fill=GOLD + (255,)); d.rectangle((0, h - int(1.6 * u), w, h - int(1.2 * u)), fill=GOLD + (255,))
    txt(img, "중고폰 최고가 매입", w / 2, h * 0.3, 2.9 * u, GOLD + (255,), maxw=w - 1.2 * u)
    txt(img, "USED PHONE", w / 2, h * 0.55, 1.9 * u, (230, 214, 160, 255), fname="sans_bold", maxw=w - 1.2 * u)
    for k, b in enumerate(BRANDS): LOGO[b](img, w / 2 + (k - 1) * 3.2 * u, h * 0.76, 1.1 * u)
SHOWCASE = [
    Box((0.4, 0, 1), (15.6, 9.6, 15), hires("phone_body_navy", showcase_front)),
    Box((0.4, 9.6, 1), (15.6, 10, 15), hires("showcase_floor", phones_top(2, 5, 1830), faces=("up",)), faces=("up",)),
    Box((0.2, 9.4, 0.8), (15.8, 10, 15.2), "chrome", faces=("north", "south", "east", "west", "down")),
    Box((0.4, 14.6, 1.2), (15.6, 14.9, 14.8), "lamp_lit", glow=True, faces=("down",)),                           # 천장 조명
    Box((0.2, 10, 0.8), (15.8, 15.2, 15.2), "show_glass", faces=("north", "east", "west", "up"), order=8),
    Box((0.2, 15.2, 0.8), (15.8, 15.5, 1.2), "chrome"), Box((0.2, 15.2, 14.8), (15.8, 15.5, 15.2), "chrome"),
    Box((0.2, 10, 0.8), (0.6, 15.2, 1.2), "chrome"), Box((15.4, 10, 0.8), (15.8, 15.2, 1.2), "chrome"),
    Box((0.6, 10, 14.6), (15.4, 15.2, 15.2), "phone_body_navy"),                                                  # 뒤판 (직원 쪽)
]


# ------------------------------------------------------------------ 입구 섬 매대 (1×2칸): 사진 01 · 02 — 포스터 두른 몸통 + 계단 진열대 + 뒤 기둥 광고등
def kiosk_front(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img)
    b = {"north": "dasom", "east": "nuri", "west": "onsae", "south": "nuri"}.get(face, "dasom")
    col, cd = BCOL[b]
    d.rectangle((0, 0, w, h), fill=WHITE + (255,))
    d.rectangle((0, 0, w, int(h * 0.3)), fill=col + (255,))
    LOGO[b](img, 2.2 * u, h * 0.15, 1.6 * u)
    txt(img, BNAME[b][0], w / 2 + 1.4 * u, h * 0.15, 2.4 * u, WHITE, maxw=w - 6 * u)
    if face == "north":                                                          # 앞: 최신폰 특가 포스터 (폰 그림)
        phone_face(d, w * 0.08, h * 0.36, w * 0.26, h * 0.5, 1)
        txt(img, "최신폰", w * 0.66, h * 0.41, 2.2 * u, cd + (255,), maxw=w * 0.56)
        txt(img, "특가", w * 0.66, h * 0.6, 2.6 * u, (220, 40, 50, 255), maxw=w * 0.56)
        d.rounded_rectangle((w * 0.4, h * 0.74, w * 0.94, h * 0.9), radius=u, fill=YEL + (255,))
        txt(img, "공짜폰!", w * 0.67, h * 0.82, 2.2 * u, (200, 30, 40, 255), maxw=w * 0.5)
    else:                                                                        # 옆 · 뒤: 요금제 포스터
        txt(img, "5G 요금제", w / 2, h * 0.45, 2.4 * u, cd + (255,), maxw=w - 1.2 * u)
        txt(img, "가족 결합 할인", w / 2, h * 0.62, 1.9 * u, (60, 60, 70, 255), fname="sans_bold", maxw=w - 1.2 * u)
        d.rectangle((0, h * 0.86, w, h), fill=cd + (255,))
def lightbox(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=WHITE + (255,))
    if face in ("north", "south"):
        d.rectangle((0, 0, w, h * 0.22), fill=NAVY + (255,))
        logo_maru(img, w / 2, h * 0.11, h * 0.09)
        for k, b in enumerate(BRANDS):
            LOGO[b](img, w / 2, h * (0.36 + 0.2 * k), min(w * 0.3, h * 0.08))
    else:                                                                        # 옆: 세로 글씨 '최상판매점'
        d.rectangle((0, 0, w, h), fill=(200, 30, 50, 255))
        for k, ch in enumerate("공식매장"):                                      # 요구 #184: 글자 사이가 겹치지 않게 네 글자
            txt(img, ch, w / 2, h * (0.14 + 0.24 * k), min(w * 0.7, h * 0.15), WHITE)
def tier_phones(y, z, n, seed, x0=1.4, x1=14.6):
    """계단 한 단: 받침 + 세운 폰 (앞면 = 북쪽)"""
    rnd = random.Random(seed); out = [Box((x0 - 0.4, y - 0.6, z - 0.6), (x1 + 0.4, y, z + 1.6), "plastic_white")]
    step = (x1 - x0) / n
    for i in range(n):
        x = x0 + i * step + step * 0.12; k = rnd.randrange(99)
        def pf(img, face, k=k):
            w, h = img.size; d = ImageDraw.Draw(img); d.rectangle((0, 0, w, h), fill=(16, 16, 20, 255)); phone_face(d, 0, 0, w - 1, h - 1, k)
        out.append(Box((x, y, z), (x + step * 0.76, y + 3.2, z + 0.35), hires(rnd.choice(("phone_black", "phone_silver", "phone_gold", "phone_blue", "phone_pink")), pf)))
        out.append(Box((x + step * 0.25, y, z + 0.35), (x + step * 0.5, y + 1.6, z + 1.2), "chrome"))                   # 거치대
        out.append(Box((x, y - 0.6, z - 0.62), (x + step * 0.76, y - 0.1, z - 0.6), hires("paper", lambda img, f: ImageDraw.Draw(img).rectangle((0, 0, img.size[0], img.size[1]), fill=YEL + (255,)))))
    return out
KIOSK = [
    Box((1, 0, 1), (15, 14, 15), hires("kiosk_white", kiosk_front, faces=("north", "east", "west", "south"))),
    Box((0.6, 14, 0.6), (15.4, 15, 15.4), "chrome"),
] + tier_phones(15.6, 2.0, 5, 1831) + tier_phones(17.6, 4.6, 5, 1832) + tier_phones(19.6, 7.2, 4, 1833, 2.4, 13.6) + [
    Box((1, 15, 3.4), (15, 15.6, 4.2), "plastic_white"), Box((1, 15, 3.4), (15, 17, 6.4), "plastic_white"), Box((2, 15, 6.4), (14, 19, 9), "plastic_white"),
    Box((7.2, 15, 11.6), (8.8, 22, 13.2), "chrome"),                                                             # 기둥
    Box((4.5, 22, 11), (11.5, 31.5, 14), hires("lightbox", lightbox, faces=("north", "south", "east", "west")), glow={"north", "south", "east", "west"}),
    Box((4.2, 31.5, 10.7), (11.8, 32, 14.3), "steel_dark"),
]


# ------------------------------------------------------------------ 세움 배너 (1×2칸): 사진 02 — 알뜰유심 요금제 · 통화/문자/데이터 무제한
def standee(img, face):
    w, h = img.size; u = DH
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=WHITE + (255,))
    d.rectangle((0, 0, w, h * 0.2), fill=(214, 36, 52, 255))
    txt(img, "알뜰유심", w / 2, h * 0.06, 2.3 * u, WHITE, maxw=w - u)
    txt(img, "요금제", w / 2, h * 0.148, 2.1 * u, YEL + (255,), maxw=w - u)
    rows = (("통화", "무제한"), ("문자", "무제한"), ("데이터", "무제한"))
    for k, (a, b) in enumerate(rows):                                          # 요구 #184: 줄 사이를 넓혀 겹치지 않게
        y = h * (0.27 + 0.19 * k)
        txt(img, a, w / 2, y, 2.1 * u, (30, 30, 40, 255), maxw=w - u)
        txt(img, b, w / 2, y + 2.8 * u, 2.4 * u, (214, 36, 52, 255), maxw=w - u)
        if k < 2: d.line((w * 0.15, y + 4.6 * u, w * 0.85, y + 4.6 * u), fill=(220, 220, 224, 255), width=1)
    txt(img, "월 9,900원~", w / 2, h * 0.835, 1.9 * u, NAVY + (255,), maxw=w - u)
    for k, b in enumerate(BRANDS): LOGO[b](img, w / 2 + (k - 1) * 3.2 * u, h * 0.935, 1.1 * u)
STANDEE = [
    Box((2, 0, 4), (14, 1.2, 12), "steel_dark"), Box((7.4, 1.2, 7.4), (8.6, 2, 8.6), "chrome"),
    Box((2.4, 2, 7.6), (13.6, 31, 8.4), hires("paper", standee, faces=("north", "south")), faces=("north", "south", "east", "west", "up")),
    Box((2.2, 31, 7.4), (13.8, 31.6, 8.6), "chrome"), Box((2.2, 1.4, 7.4), (13.8, 2, 8.6), "chrome"),
]


# ------------------------------------------------------------------ 벽 진열대 (1×2칸, 벽걸이): 슬랫월 + 케이스 · 충전기 + 시연폰 선반 + 브랜드 머리띠 (회사별 3가지)
def slat(img, face):
    w, h = img.size; u = DH; d = ImageDraw.Draw(img)
    for y in range(0, h, int(2 * u)): d.line((0, y, w, y), fill=(196, 196, 192, 255), width=max(1, u // 3))
def wall_header(b):
    def paint(img, face):
        w, h = img.size; u = DH; d = ImageDraw.Draw(img)
        col, cd = BCOL[b]
        d.rectangle((0, 0, w, h), fill=col + (255,)); d.rectangle((0, h - max(1, u // 2), w, h), fill=cd + (255,))
        R = h * 0.36
        LOGO[b](img, 1 * u + R, h / 2, R)
        txt(img, BNAME[b][0], (2 * R + w) / 2 + 0.5 * u, h / 2, h * 0.5, WHITE, maxw=w - 2 * R - 2 * u)
    return paint
def wall_poster(b):
    def paint(img, face):
        w, h = img.size; u = DH; d = ImageDraw.Draw(img)
        col, cd = BCOL[b]
        d.rectangle((0, 0, w, h), fill=WHITE + (255,)); d.rectangle((0, 0, w, h * 0.28), fill=cd + (255,))
        txt(img, {"nuri": "신규가입", "onsae": "번호이동", "dasom": "기기변경"}[b], w / 2, h * 0.14, h * 0.17, WHITE, maxw=w - u)
        phone_face(d, w * 0.3, h * 0.33, w * 0.4, h * 0.44, BRANDS.index(b) * 3 + 1)
        txt(img, "사은품", w / 2, h * 0.88, h * 0.12, cd + (255,), maxw=w - u)
    return paint
def phone_wall(b, seed):
    rnd = random.Random(seed)
    bx = [Box((0, 0, 15), (16, 32, 16), hires("slatwall", slat)),
          Box((0, 27.5, 14.2), (16, 32, 15), hires("steel_dark", wall_header(b)), glow={"north"}),
          Box((10.2, 14, 14.6), (15.4, 26, 15), hires("paper", wall_poster(b)))]
    cases = ("case_lime", "case_teal", "case_purple", "case_clear", "bin_pink", "phone_black")
    for r_ in range(3):                                                          # 걸린 케이스 · 충전기 (못 + 포장)
        for c_ in range(3 if r_ < 2 else 2):
            x, y = 0.8 + c_ * 3.1, 26 - r_ * 6.2
            bx.append(Box((x + 1.1, y - 0.4, 13.2), (x + 1.5, y, 15), "chrome"))
            bx.append(Box((x, y - 5.2, 13.4), (x + 2.6, y - 0.4, 14.2), rnd.choice(cases)))
            bx.append(Box((x + 0.3, y - 4.6, 13.3), (x + 2.3, y - 1.2, 13.4), "case_clear"))
    for k, x in enumerate((0.8, 5.6, 10.4)):                                     # 시연폰 선반 (아래)
        kk = rnd.randrange(99)
        def pf(img, face, kk=kk):
            w, h = img.size; d = ImageDraw.Draw(img); d.rectangle((0, 0, w, h), fill=(16, 16, 20, 255)); phone_face(d, 0, 0, w - 1, h - 1, kk)
        bx.append(Box((x + 0.6, 5.2, 12.6), (x + 3.4, 10.4, 13), hires(rnd.choice(("phone_black", "phone_silver", "phone_gold")), pf)))
        bx.append(Box((x + 1.4, 4.4, 13), (x + 2.6, 7.2, 14.4), "chrome"))
    bx += [Box((0.4, 3.8, 11.6), (15.6, 4.4, 15), "desk_white"), Box((0.8, 3.2, 11.4), (15.2, 3.8, 11.7), hires("paper", lambda img, f: ImageDraw.Draw(img).rectangle((0, 0, img.size[0], img.size[1]), fill=YEL + (255,))))]
    return bx


# ------------------------------------------------------------------ 중고폰 매입대 (1칸): 사진 03 — 낮은 탁자 위 바구니 두 개에 세워 꽂은 중고폰 + 앞판 '중고폰 매입'
def buyback_front(img, face):
    w, h = img.size; u = DH; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(255, 226, 70, 255))
    d.rectangle((0, 0, w, h * 0.12), fill=(200, 30, 40, 255)); d.rectangle((0, h * 0.88, w, h), fill=(200, 30, 40, 255))
    txt(img, "중고폰 매입", w / 2, h * 0.38, 2.5 * u, (200, 30, 40, 255), maxw=w - u)
    txt(img, "최고가 · 파손폰 OK", w / 2, h * 0.7, 1.5 * u, NAVY + (255,), fname="sans_bold", maxw=w - u)
def bin_phones(x0, z0, x1, z1, y, seed):
    rnd = random.Random(seed); out = []
    rows = 3; n = 7
    for r_ in range(rows):
        z = z0 + 0.5 + r_ * (z1 - z0 - 1) / rows
        for i in range(n):
            x = x0 + 0.4 + i * (x1 - x0 - 0.8) / n
            hgt = rnd.uniform(3.6, 4.6)
            kk = rnd.randrange(99)
            def pf(img, face, kk=kk):
                w, h = img.size; d = ImageDraw.Draw(img); d.rectangle((0, 0, w, h), fill=(20, 20, 24, 255)); phone_face(d, 0, 0, w - 1, h - 1, kk, used=True, lit=False)
            out.append(Box((x, y, z), (x + 0.42, y + hgt, z + (z1 - z0 - 1) / rows * 0.86),
                           hires(rnd.choice(("phone_black", "phone_silver", "phone_gold", "phone_blue", "phone_pink", "phone_black")), pf, faces=("east", "west"))))
    return out
BUYBACK = [
    Box((0.6, 0, 1), (15.4, 9, 15), hires("desk_white", buyback_front)),
    Box((0.3, 9, 0.7), (15.7, 9.6, 15.3), "desk_white"),
    Box((1, 9.6, 2), (8, 12, 14), "bin_white", faces=("north", "south", "east", "west", "down")),
    Box((8.4, 9.6, 2), (15, 12, 14), "bin_pink", faces=("north", "south", "east", "west", "down")),
    Box((1.3, 9.6, 2.3), (7.7, 9.9, 13.7), "phone_black", faces=("up",)), Box((8.7, 9.6, 2.3), (14.7, 9.9, 13.7), "phone_black", faces=("up",)),
] + bin_phones(1.3, 2.3, 7.7, 13.7, 9.9, 1834) + bin_phones(8.7, 2.3, 14.7, 13.7, 9.9, 1835)


# ------------------------------------------------------------------ 상담 테이블 (1칸): 흰 책상 + 모니터(요금제 비교) + 카드 단말기 · 서류 · 폰 + 앞판 3사 로고
def desk_front(img, face):
    w, h = img.size; u = DH; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=WHITE + (255,)); d.rectangle((0, 0, w, int(1.2 * u)), fill=NAVY + (255,))
    for k, b in enumerate(BRANDS): LOGO[b](img, w / 2 + (k - 1) * 4.4 * u, h * 0.42, 1.7 * u)
    txt(img, "가입 상담", w / 2, h * 0.75, 2.2 * u, NAVY + (255,), maxw=w - u)
def monitor(img, face):
    w, h = img.size; u = DH; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(240, 244, 250, 255)); d.rectangle((0, 0, w, h * 0.16), fill=NAVY + (255,))
    for k, b in enumerate(BRANDS):
        x = w * (0.06 + 0.31 * k); col = BCOL[b][0]
        d.rectangle((x, h * 0.24, x + w * 0.28, h * 0.92), fill=WHITE + (255,), outline=col + (255,))
        d.rectangle((x, h * 0.24, x + w * 0.28, h * 0.36), fill=col + (255,))
        for j in range(4): d.line((x + w * 0.03, h * (0.46 + j * 0.11), x + w * 0.24, h * (0.46 + j * 0.11)), fill=(150, 160, 176, 255), width=1)
CONSULT_DESK = [
    Box((0.6, 0, 3), (15.4, 11.4, 13), hires("desk_white", desk_front)),
    Box((0.2, 11.4, 2.4), (15.8, 12, 13.6), "desk_white"),
    Box((3, 12, 10.8), (13, 18.4, 11.4), hires("phone_black", monitor)), Box((7.3, 12, 11.4), (8.7, 14, 12.4), "steel_dark"), Box((6, 12, 11.6), (10, 12.3, 13), "steel_dark"),
    Box((1.4, 12, 4), (4.4, 12.8, 7.6), "phone_black"), Box((1.8, 12.8, 4.4), (4, 13, 5.4), "screen", glow=True),                # 카드 단말기
    Box((9.6, 12, 3.6), (14.2, 12.2, 9.4), "paper"), Box((10, 12.2, 4), (14.6, 12.4, 9.8), "paper", rot=22.5),            # 가입 서류
    Box((5.4, 12, 4), (7.4, 12.3, 7.8), "phone_silver"), Box((5.6, 12.3, 4.2), (7.2, 12.35, 7.6), "screen", glow=True),     # 폰
    Box((13.4, 12, 11.8), (14.6, 15, 13), "plastic_white"),                                                                 # 펜꽂이
]


# ------------------------------------------------------------------ 천장 걸이 '공짜폰!' (1×2칸): 사진 01 — 노란 카드 세 장이 줄에 매달림 (앞뒤 같은 글씨)
def free_card(img, face):
    w, h = img.size; u = DH; d = ImageDraw.Draw(img)
    d.rectangle((0, 0, w, h), fill=(255, 236, 60, 255)); d.rectangle((0, 0, w - 1, h - 1), outline=(230, 190, 20, 255), width=max(1, u // 2))
    txt(img, "공짜폰!", w / 2, h / 2, h * 0.52, (40, 120, 60, 255), maxw=w - u)
HANGING = [Box((7.8, 14, 7.8), (8.2, 32, 8.2), "rubber")] + [
    Box((2, 14 - k * 4.8 + 16 - 16, 7.6), (14, 18 - k * 4.8, 8.4), hires("paper", free_card, faces=("north", "south")))
    for k in range(3)] + [Box((7.8, 4.4, 7.8), (8.2, 14, 8.2), "rubber"), Box((6.6, 31.4, 6.6), (9.4, 32, 9.4), "chrome")]

ALL18 = [
    ("phone_sign_4", sign_boxes(4), (4, 1, 1), "", "폰마루 간판 (4칸)", "Phone Maru Sign (4)", "sign"),
    ("phone_sign_3", sign_boxes(3), (3, 1, 1), "", "폰마루 간판 (3칸)", "Phone Maru Sign (3)", "sign"),
    ("phone_sign_2", sign_boxes(2), (2, 1, 1), "", "폰마루 간판 (2칸)", "Phone Maru Sign (2)", "sign"),
    ("phone_showcase", SHOWCASE, (1, 1, 1), "minecraft:translucent", "휴대폰 유리 진열장", "Phone Glass Showcase", "facility"),
    ("phone_kiosk", KIOSK, (1, 2, 1), "", "휴대폰 섬 매대", "Phone Island Kiosk", "facility"),
    ("phone_standee", STANDEE, (1, 2, 1), "", "알뜰유심 세움 배너", "Budget SIM Standee", "sign"),
    ("phone_wall_nuri", phone_wall("nuri", 1836), (1, 2, 1), "", "누리텔 벽 진열대", "Nuritel Wall Display", "facility"),
    ("phone_wall_onsae", phone_wall("onsae", 1837), (1, 2, 1), "", "온새모바일 벽 진열대", "Onsae Wall Display", "facility"),
    ("phone_wall_dasom", phone_wall("dasom", 1838), (1, 2, 1), "", "다솜5G 벽 진열대", "Dasom 5G Wall Display", "facility"),
    ("phone_buyback", BUYBACK, (1, 1, 1), "", "중고폰 매입대", "Used Phone Buyback Table", "facility"),
    ("phone_desk", CONSULT_DESK, (1, 2, 1), "", "휴대폰 가입 상담 테이블", "Phone Plan Consult Desk", "facility"),
    ("phone_hanging", HANGING, (1, 2, 1), "", "공짜폰 걸이 광고", "Hanging 'Free Phone' Cards", "sign"),
]

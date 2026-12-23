"""㈜임도혁 단말기 그림 (textures/gui/casino/*.png): 로고(엠블럼·글자), 광고 3장, 메인 타일 6장, 룰렛 휠, 공, 로또 공, 말 실루엣.
python3 tools/casino/make_gui.py → /tmp/casino_gui.png 미리보기
모든 그림은 4배로 그린 뒤 줄여서 가장자리를 부드럽게. 실제 회사·상표를 흉내 내지 않은 오리지날 디자인."""
import math, os, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops

OUT = "/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/casino"
os.makedirs(OUT, exist_ok=True)
BLACK = "/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc"
BOLD = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
REG = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
SERIF = "/usr/share/fonts/opentype/noto/NotoSerifCJK-Bold.ttc"
def F(path, size): return ImageFont.truetype(path, size, index=1)                 # 1 = KR
GOLD = [(255, 244, 196), (247, 214, 120), (214, 162, 58), (150, 98, 22), (255, 232, 160)]
NAVY = (10, 16, 38)

def grad(w, h, stops, horizontal=False):
    im = Image.new("RGBA", (w, h)); px = im.load()
    n = w if horizontal else h
    for i in range(n):
        t = i / max(1, n - 1)
        for k in range(len(stops) - 1):
            a, b = k / (len(stops) - 1), (k + 1) / (len(stops) - 1)
            if a <= t <= b:
                u = (t - a) / (b - a); c = tuple(int(stops[k][j] + (stops[k + 1][j] - stops[k][j]) * u) for j in range(3)) + (255,); break
        if horizontal:
            for y in range(h): px[i, y] = c
        else:
            for x in range(w): px[x, i] = c
    return im

def gold_fill(mask, vertical=True):
    """마스크 모양에 금색 그라데이션 + 위쪽 반사광"""
    w, h = mask.size
    g = grad(w, h, [GOLD[0], GOLD[1], GOLD[2], GOLD[3], GOLD[1]])
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0)); out.paste(g, (0, 0), mask)
    return out

def text_mask(txt, font, size_hint=None, stroke=0):
    bb = font.getbbox(txt, stroke_width=stroke)
    m = Image.new("L", (bb[2] - bb[0] + 4, bb[3] - bb[1] + 4), 0)
    ImageDraw.Draw(m).text((2 - bb[0], 2 - bb[1]), txt, font=font, fill=255, stroke_width=stroke, stroke_fill=255)
    return m

def glow(img, radius, color, strength=1.0):
    a = img.split()[3].filter(ImageFilter.GaussianBlur(radius))
    if strength != 1: a = a.point(lambda v: min(255, int(v * strength)))
    g = Image.new("RGBA", img.size, color); g.putalpha(a)
    return g

def save(img, name, size=None):
    if size: img = img.resize(size, Image.LANCZOS)
    img.save(f"{OUT}/{name}.png"); return img

# ───────────────────────────────────────────── 로고: 엠블럼 (왕관을 쓴 다이아몬드 + 세 줄기 빛, 남색 방패)
def emblem(S=1024):
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    c = S / 2
    # 방패형 배지
    shield = [(c, S * 0.04), (S * 0.9, S * 0.2), (S * 0.86, S * 0.6), (c, S * 0.96), (S * 0.14, S * 0.6), (S * 0.1, S * 0.2)]
    m = Image.new("L", (S, S), 0); ImageDraw.Draw(m).polygon(shield, fill=255)
    im.paste(gold_fill(m), (0, 0), m)
    inner = [(c, S * 0.1), (S * 0.84, S * 0.235), (S * 0.8, S * 0.58), (c, S * 0.89), (S * 0.2, S * 0.58), (S * 0.16, S * 0.235)]
    m2 = Image.new("L", (S, S), 0); ImageDraw.Draw(m2).polygon(inner, fill=255)
    nav = grad(S, S, [(28, 44, 96), (12, 20, 48), (6, 10, 26)]); im.paste(nav, (0, 0), m2)
    # 가는 금 테 안쪽 선
    d.line(inner + [inner[0]], fill=(214, 162, 58, 255), width=int(S * 0.008))
    # 빛줄기 (뒤)
    rays = Image.new("L", (S, S), 0); rd = ImageDraw.Draw(rays)
    for k in range(-3, 4):
        a = math.radians(-90 + k * 18)
        rd.polygon([(c, S * 0.47), (c + math.cos(a - 0.04) * S * 0.4, S * 0.47 + math.sin(a - 0.04) * S * 0.4),
                    (c + math.cos(a + 0.04) * S * 0.4, S * 0.47 + math.sin(a + 0.04) * S * 0.4)], fill=60)
    rays = ImageChops.multiply(rays, m2)
    ray = Image.new("RGBA", (S, S), (255, 214, 120, 255)); ray.putalpha(rays); im.alpha_composite(ray)
    # 다이아몬드
    dia = [(c, S * 0.36), (S * 0.68, S * 0.52), (c, S * 0.79), (S * 0.32, S * 0.52)]
    md = Image.new("L", (S, S), 0); ImageDraw.Draw(md).polygon(dia, fill=255)
    im.alpha_composite(glow(Image.composite(Image.new("RGBA", (S, S), (255, 220, 140, 255)), Image.new("RGBA", (S, S), (0, 0, 0, 0)), md), S * 0.03, (255, 200, 90, 255), 0.9))
    im.paste(gold_fill(md), (0, 0), md)
    facets = [((c, S * 0.36), (S * 0.68, S * 0.52), (c, S * 0.52), (255, 250, 220, 120)), ((c, S * 0.36), (S * 0.32, S * 0.52), (c, S * 0.52), (255, 240, 200, 60)),
              ((S * 0.32, S * 0.52), (c, S * 0.79), (c, S * 0.52), (120, 70, 10, 110)), ((S * 0.68, S * 0.52), (c, S * 0.79), (c, S * 0.52), (90, 50, 5, 140))]
    ov = Image.new("RGBA", (S, S), (0, 0, 0, 0)); od = ImageDraw.Draw(ov)
    for a, b, e, col in facets: od.polygon([a, b, e], fill=col)
    im.alpha_composite(ov)
    d.line(dia + [dia[0]], fill=(120, 76, 14, 255), width=int(S * 0.006))
    # 왕관 (다이아몬드 위)
    cr = [(S * 0.36, S * 0.33), (S * 0.36, S * 0.2), (S * 0.43, S * 0.27), (c, S * 0.15), (S * 0.57, S * 0.27), (S * 0.64, S * 0.2), (S * 0.64, S * 0.33)]
    mc = Image.new("L", (S, S), 0); ImageDraw.Draw(mc).polygon(cr, fill=255)
    im.paste(gold_fill(mc), (0, 0), mc)
    for (x, y) in [(S * 0.36, S * 0.2), (c, S * 0.15), (S * 0.64, S * 0.2)]:
        r = S * 0.022; d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 246, 214, 255), outline=(150, 98, 22, 255), width=int(S * 0.004))
    d.rectangle([S * 0.36, S * 0.31, S * 0.64, S * 0.335], fill=(150, 98, 22, 255))
    # 아래 띠: IDH
    for k in (-1, 0, 1):                                                          # 아래 별 셋
        x, y, r = c + k * S * 0.075, S * 0.835 + abs(k) * -S * 0.012, S * 0.012
        d.polygon([(x, y - r * 2.2), (x + r * 0.6, y), (x, y + r * 2.2), (x - r * 0.6, y)], fill=(247, 214, 120, 255))
        d.polygon([(x - r * 2.2, y), (x, y + r * 0.6), (x + r * 2.2, y), (x, y - r * 0.6)], fill=(247, 214, 120, 255))
    # 반짝임
    for (x, y, r) in [(S * 0.6, S * 0.42, S * 0.03), (S * 0.27, S * 0.2, S * 0.018)]:
        d.polygon([(x, y - r * 2), (x + r * 0.35, y), (x, y + r * 2), (x - r * 0.35, y)], fill=(255, 255, 240, 230))
        d.polygon([(x - r * 2, y), (x, y + r * 0.35), (x + r * 2, y), (x, y - r * 0.35)], fill=(255, 255, 240, 230))
    shadow = glow(im, S * 0.02, (0, 0, 0, 255), 0.8)
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0)); base.alpha_composite(shadow, (int(S * 0.01), int(S * 0.015))); base.alpha_composite(im)
    return base

def wordmark(W=2048, H=512):
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    f = F(BLACK, 300)
    tm = text_mask("㈜임도혁", f)
    stroke = text_mask("㈜임도혁", f, stroke=14)
    x = (W - stroke.size[0]) // 2; y = 10
    dark = Image.new("RGBA", stroke.size, (40, 22, 4, 255)); im.paste(dark, (x, y), stroke)
    im.alpha_composite(gold_fill(tm), (x + 14, y + 14))
    hi = Image.new("RGBA", tm.size, (255, 255, 255, 0)); hm = tm.copy()
    hm = ImageChops.multiply(hm, grad(tm.size[0], tm.size[1], [(150, 150, 150), (40, 40, 40), (0, 0, 0)]).convert("L"))
    hi.putalpha(hm); im.alpha_composite(hi, (x + 14, y + 14))
    f2 = ImageFont.truetype("/usr/share/fonts/opentype/inter/InterDisplay-Medium.otf", 64) if os.path.exists("/usr/share/fonts/opentype/inter/InterDisplay-Medium.otf") else F(BOLD, 64)
    sub = "I M   D O H Y E O K   C O R P ."
    sm = text_mask(sub, f2)
    sx = (W - sm.size[0]) // 2; sy = y + stroke.size[1] + 22
    im.alpha_composite(gold_fill(sm), (sx, sy))
    d = ImageDraw.Draw(im)
    d.line([(sx - 260, sy + sm.size[1] // 2), (sx - 40, sy + sm.size[1] // 2)], fill=(214, 162, 58, 255), width=6)
    d.line([(sx + sm.size[0] + 40, sy + sm.size[1] // 2), (sx + sm.size[0] + 260, sy + sm.size[1] // 2)], fill=(214, 162, 58, 255), width=6)
    return im.crop(im.getbbox())

# ───────────────────────────────────────────── 광고 배너 (오리지날 일러스트)
def coin(d, x, y, r, tilt=0.55):
    d.ellipse([x - r, y - r * tilt + r * 0.18, x + r, y + r * tilt + r * 0.18], fill=(150, 98, 22, 255))
    d.ellipse([x - r, y - r * tilt, x + r, y + r * tilt], fill=(247, 214, 120, 255), outline=(150, 98, 22, 255), width=max(1, int(r * 0.08)))
    d.ellipse([x - r * 0.68, y - r * tilt * 0.68, x + r * 0.68, y + r * tilt * 0.68], outline=(214, 162, 58, 255), width=max(1, int(r * 0.06)))
    d.ellipse([x - r * 0.5, y - r * tilt * 0.6, x - r * 0.1, y - r * tilt * 0.3], fill=(255, 250, 220, 200))

def sparkle(d, x, y, r, c=(255, 250, 225, 235)):
    d.polygon([(x, y - r * 2), (x + r * 0.3, y), (x, y + r * 2), (x - r * 0.3, y)], fill=c)
    d.polygon([(x - r * 2, y), (x, y + r * 0.3), (x + r * 2, y), (x, y - r * 0.3)], fill=c)

def banner_base(W, H, c0, c1, c2):
    im = grad(W, H, [c0, c1, c2], horizontal=True)
    d = ImageDraw.Draw(im, "RGBA")
    rr = random.Random(W + H + c0[0])
    for _ in range(60):
        x, y, r = rr.randint(0, W), rr.randint(0, H), rr.randint(2, 6)
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, rr.randint(10, 40)))
    for k in range(12):                                                         # 사선 빛
        x = k * W / 10 - W * 0.2
        d.polygon([(x, 0), (x + W * 0.05, 0), (x + W * 0.05 - H * 0.6, H), (x - H * 0.6, H)], fill=(255, 255, 255, 10))
    return im, d

def title(im, txt, x, y, size, fill="gold", stroke=10, font=BLACK):
    f = F(font, size)
    tm = text_mask(txt, f); st = text_mask(txt, f, stroke=stroke)
    im.paste(Image.new("RGBA", st.size, (24, 10, 2, 255)), (x, y), st)
    if fill == "gold": im.alpha_composite(gold_fill(tm), (x + stroke, y + stroke))
    else: im.paste(Image.new("RGBA", tm.size, fill), (x + stroke, y + stroke), tm)
    return st.size

def ad_bonus():
    W, H = 1920, 960
    im, d = banner_base(W, H, (70, 10, 24), (150, 20, 40), (40, 6, 18))
    for (x, y, r) in [(1460, 640, 150), (1640, 700, 130), (1300, 760, 120), (1560, 520, 110), (1720, 520, 90), (1380, 560, 80), (1500, 800, 100)]:
        coin(d, x, y, r)
    # 배급표 → 포인트 화살표
    d.rounded_rectangle([1420, 120, 1700, 300], 30, fill=(240, 226, 190, 255), outline=(120, 80, 20, 255), width=8)   # 배급표
    d.line([1460, 180, 1660, 180], fill=(160, 120, 60, 255), width=10); d.line([1460, 240, 1610, 240], fill=(160, 120, 60, 255), width=10)
    d.polygon([(1580, 330), (1620, 410), (1540, 410)], fill=(255, 220, 120, 255))
    for (x, y, r) in [(1720, 200, 18), (1220, 470, 12), (1800, 380, 10)]: sparkle(d, x, y, r)
    title(im, "첫 충전 보너스", 110, 150, 180)
    title(im, "EVENT", 120, 430, 120, fill=(255, 240, 220, 255), stroke=8, font=BOLD)
    f = F(BOLD, 64); d.text((124, 640), "배급표를 포인트로 바꾸면 처음 한 번 추가 지급", font=f, fill=(255, 225, 200, 255))
    d.rounded_rectangle([118, 760, 700, 880], 60, fill=(247, 214, 120, 255), outline=(150, 98, 22, 255), width=6)
    d.text((170, 772), "지금 충전하기  ▶", font=F(BLACK, 72), fill=(70, 16, 8, 255))
    return im

def horse_silhouette(d, x, y, s, c):
    """질주하는 말 옆모습 (높이 ≈ 0.9 × 너비)"""
    P = [(1.00, 0.20), (0.97, 0.25), (0.90, 0.24), (0.84, 0.30), (0.80, 0.42), (0.79, 0.52), (0.85, 0.62), (0.93, 0.74), (1.00, 0.80),
         (0.98, 0.84), (0.91, 0.80), (0.82, 0.68), (0.75, 0.60), (0.66, 0.60), (0.48, 0.60), (0.40, 0.62), (0.32, 0.74), (0.20, 0.84),
         (0.06, 0.90), (0.04, 0.86), (0.17, 0.78), (0.26, 0.66), (0.27, 0.56), (0.24, 0.46), (0.18, 0.40), (0.06, 0.52), (0.02, 0.49),
         (0.12, 0.36), (0.22, 0.31), (0.30, 0.29), (0.62, 0.30), (0.68, 0.22), (0.77, 0.10), (0.83, 0.02), (0.85, 0.00), (0.86, 0.05),
         (0.92, 0.08), (0.97, 0.13)]
    d.polygon([(x + px * s, y + py * s) for px, py in P], fill=c)
    w = max(2, int(s * 0.035))
    for leg in ([(0.76, 0.56), (0.84, 0.70), (0.77, 0.79)], [(0.45, 0.58), (0.41, 0.75), (0.33, 0.86)]):   # 안쪽 다리
        d.line([(x + px * s, y + py * s) for px, py in leg], fill=c, width=w, joint="curve")

def ad_horse():
    W, H = 1920, 960
    im, d = banner_base(W, H, (8, 40, 28), (20, 90, 56), (6, 30, 20))
    d.rectangle([0, 760, W, H], fill=(34, 110, 50, 255))
    for x in range(0, W, 160): d.rectangle([x, 742, x + 12, 790], fill=(240, 240, 235, 255))   # 울타리
    d.rectangle([0, 750, W, 760], fill=(240, 240, 235, 255))
    for k, (x, y, s) in enumerate([(1000, 300, 520), (1360, 390, 420), (720, 430, 370)]):
        horse_silhouette(d, x, y, s, (20, 14, 10, 255) if k != 0 else (60, 30, 14, 255))
    title(im, "실시간 경마", 110, 120, 200)
    f = F(BOLD, 70); d.text((124, 400), "6마리의 질주 · 서버 공용 회차", font=f, fill=(225, 255, 230, 255))
    d.text((124, 500), "배당이 매 회차 달라집니다", font=F(REG, 58), fill=(190, 230, 200, 255))
    for (x, y, r) in [(1800, 160, 16), (600, 180, 10)]: sparkle(d, x, y, r)
    return im

def lotto_ball(d, x, y, r, col, num, f):
    d.ellipse([x - r, y - r, x + r, y + r], fill=col + (255,), outline=tuple(int(v * 0.6) for v in col) + (255,), width=max(2, int(r * 0.05)))
    d.ellipse([x - r * 0.62, y - r * 0.62, x + r * 0.62, y + r * 0.62], fill=(255, 255, 255, 255))
    d.ellipse([x - r * 0.75, y - r * 0.85, x - r * 0.2, y - r * 0.45], fill=(255, 255, 255, 110))
    bb = f.getbbox(str(num)); d.text((x - (bb[2] - bb[0]) / 2 - bb[0], y - (bb[3] - bb[1]) / 2 - bb[1]), str(num), font=f, fill=(30, 30, 40, 255))

BALL_COLS = [(250, 196, 0), (60, 130, 230), (230, 60, 60), (130, 130, 140), (60, 180, 80)]
def ball_col(n): return BALL_COLS[min(4, (n - 1) // 10)]

def ad_lotto():
    W, H = 1920, 960
    im, d = banner_base(W, H, (24, 20, 70), (60, 30, 130), (16, 12, 50))
    f = F(BLACK, 90)
    for k, n in enumerate([7, 13, 22, 31, 38, 44]):
        lotto_ball(d, 1060 + (k % 3) * 250 + (k // 3) * 120, 300 + (k // 3) * 260, 115, ball_col(n), n, f)
    title(im, "로또 1등", 110, 140, 190)
    title(im, "최대 2000배", 110, 400, 170, fill=(255, 236, 160, 255))
    d.text((124, 700), "번호 6개를 골라 추첨을 기다리세요", font=F(BOLD, 64), fill=(220, 215, 255, 255))
    for (x, y, r) in [(1820, 140, 18), (960, 820, 12)]: sparkle(d, x, y, r)
    return im

# ───────────────────────────────────────────── 메인 화면 타일
def tile(name, c0, c1, art):
    W, H = 960, 600
    im = grad(W, H, [c0, c1]); d = ImageDraw.Draw(im, "RGBA")
    for k in range(8): d.ellipse([W * 0.55 - k * 60, -k * 40, W * 1.3 + k * 30, H * 0.9 + k * 30], outline=(255, 255, 255, 8), width=20)
    art(im, d, W, H)
    return im

def art_roulette(im, d, W, H):
    wh = wheel(700).rotate(12, resample=Image.BICUBIC)
    im.alpha_composite(wh, (W - 640, 0 - 60))
    sh = Image.new("RGBA", (W, H), (0, 0, 0, 0))
def art_horse(im, d, W, H):
    d.rectangle([0, H * 0.78, W, H], fill=(30, 100, 46, 255))
    horse_silhouette(d, W * 0.42, H * 0.04, W * 0.52, (24, 14, 8, 255))
def art_lotto(im, d, W, H):
    f = F(BLACK, 70)
    for k, n in enumerate([3, 17, 26, 34, 42]):
        lotto_ball(d, W * 0.46 + (k % 3) * 160 + (k // 3) * 80, H * 0.3 + (k // 3) * 170, 82, ball_col(n), n, f)
def art_arena(im, d, W, H):
    d.line([W * 0.52, H * 0.18, W * 0.88, H * 0.72], fill=(220, 224, 232, 255), width=30)
    d.line([W * 0.88, H * 0.18, W * 0.52, H * 0.72], fill=(220, 224, 232, 255), width=30)
    for (x, y) in [(W * 0.56, H * 0.66), (W * 0.84, H * 0.66)]: d.rectangle([x - 50, y - 12, x + 50, y + 12], fill=(160, 110, 40, 255))
    for k in range(3): d.line([W * 0.6 + k * 40, H * 0.05, W * 0.52 + k * 40, H * 0.35], fill=(180, 20, 30, 255), width=18)   # 할퀸 자국
def art_ladder(im, d, W, H):
    xs = [W * 0.55, W * 0.85]
    for x in xs: d.line([x, H * 0.12, x, H * 0.88], fill=(250, 250, 250, 255), width=22)
    for k, y in enumerate([0.25, 0.42, 0.6, 0.76]): d.line([xs[0], H * y, xs[1], H * y], fill=(250, 210, 90, 255) if k % 2 else (250, 250, 250, 255), width=18)
    for (x, t, c) in [(xs[0], "좌", (60, 140, 255)), (xs[1], "우", (255, 80, 80))]:
        d.ellipse([x - 46, H * 0.02, x + 46, H * 0.02 + 92], fill=c + (255,)); d.text((x - 28, H * 0.02 + 8), t, font=F(BLACK, 56), fill=(255, 255, 255, 255))
    for (x, t, c) in [(xs[0], "홀", (60, 140, 255)), (xs[1], "짝", (255, 80, 80))]:
        d.rounded_rectangle([x - 50, H * 0.84, x + 50, H * 0.84 + 90], 20, fill=c + (255,)); d.text((x - 30, H * 0.84 + 8), t, font=F(BLACK, 56), fill=(255, 255, 255, 255))
def art_wallet(im, d, W, H):
    d.rounded_rectangle([W * 0.5, H * 0.25, W * 0.92, H * 0.78], 40, fill=(120, 70, 30, 255), outline=(70, 40, 14, 255), width=10)
    d.rounded_rectangle([W * 0.72, H * 0.42, W * 0.95, H * 0.62], 24, fill=(150, 90, 40, 255), outline=(70, 40, 14, 255), width=8)
    d.ellipse([W * 0.8, H * 0.48, W * 0.86, H * 0.56], fill=(247, 214, 120, 255))
    for (x, y, r) in [(W * 0.56, H * 0.2, 60), (W * 0.66, H * 0.14, 54), (W * 0.62, H * 0.26, 48)]: coin(d, x, y, r)
def art_admin(im, d, W, H):
    cx, cy, R = W * 0.72, H * 0.5, 190
    for k in range(8):
        a = k * math.pi / 4
        d.rectangle([cx + math.cos(a) * R - 40, cy + math.sin(a) * R - 40, cx + math.cos(a) * R + 40, cy + math.sin(a) * R + 40], fill=(200, 206, 216, 255))
    d.ellipse([cx - R, cy - R, cx + R, cy + R], fill=(200, 206, 216, 255)); d.ellipse([cx - 80, cy - 80, cx + 80, cy + 80], fill=(40, 44, 56, 255))

TILES = {"roulette": ((120, 14, 24), (40, 6, 12), art_roulette), "horse": ((14, 80, 44), (6, 30, 18), art_horse),
         "lotto": ((60, 30, 130), (18, 12, 50), art_lotto), "arena": ((90, 20, 20), (24, 8, 10), art_arena),
         "ladder": ((20, 60, 120), (8, 20, 46), art_ladder), "wallet": ((110, 80, 20), (40, 26, 6), art_wallet),
         "admin": ((50, 54, 66), (16, 18, 24), art_admin)}

# ───────────────────────────────────────────── 룰렛 휠 (유럽식 37칸)
ORDER = [0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26]
RED = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36}
def wheel(S=2048):
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    c = S / 2
    d.ellipse([0, 0, S, S], fill=(92, 50, 22, 255))                                      # 나무 테
    d.ellipse([S * 0.02, S * 0.02, S * 0.98, S * 0.98], fill=(130, 74, 34, 255))
    d.ellipse([S * 0.06, S * 0.06, S * 0.94, S * 0.94], fill=(214, 162, 58, 255))      # 금 테
    R1, R0 = S * 0.45, S * 0.3
    n = len(ORDER)
    f = ImageFont.truetype(BOLD, int(S * 0.04), index=1)
    for i, num in enumerate(ORDER):
        a0 = -90 - 180 / n + i * 360 / n; a1 = a0 + 360 / n
        col = (30, 140, 60) if num == 0 else ((190, 24, 30) if num in RED else (22, 22, 26))
        d.pieslice([c - R1, c - R1, c + R1, c + R1], a0, a1, fill=col + (255,), outline=(214, 162, 58, 255), width=int(S * 0.003))
        # 숫자 (바깥 쪽에서 안을 향해)
        tl = Image.new("RGBA", (int(S * 0.08), int(S * 0.06)), (0, 0, 0, 0)); td = ImageDraw.Draw(tl)
        bb = f.getbbox(str(num)); td.text(((tl.size[0] - (bb[2] - bb[0])) / 2 - bb[0], (tl.size[1] - (bb[3] - bb[1])) / 2 - bb[1]), str(num), font=f, fill=(255, 255, 255, 255))
        mid = math.radians((a0 + a1) / 2)
        tr = tl.rotate(-((a0 + a1) / 2 + 90), resample=Image.BICUBIC, expand=True)
        rr = S * 0.41
        im.alpha_composite(tr, (int(c + math.cos(mid) * rr - tr.size[0] / 2), int(c + math.sin(mid) * rr - tr.size[1] / 2)))
    # 공이 들어가는 칸 (안쪽 고리)
    d.ellipse([c - R0 * 1.12, c - R0 * 1.12, c + R0 * 1.12, c + R0 * 1.12], outline=(214, 162, 58, 255), width=int(S * 0.006))
    for i in range(n):
        a = math.radians(-90 - 180 / n + i * 360 / n)
        d.line([c + math.cos(a) * R0, c + math.sin(a) * R0, c + math.cos(a) * R0 * 1.36, c + math.sin(a) * R0 * 1.36], fill=(214, 162, 58, 255), width=int(S * 0.004))
    # 가운데 원뿔 + 손잡이
    cone = grad(int(R0 * 2), int(R0 * 2), [(160, 100, 50), (110, 62, 26), (70, 38, 14)])
    mk = Image.new("L", cone.size, 0); ImageDraw.Draw(mk).ellipse([0, 0, cone.size[0] - 1, cone.size[1] - 1], fill=255)
    im.paste(cone, (int(c - R0), int(c - R0)), mk)
    for k in range(4):
        a = k * math.pi / 2
        d.line([c, c, c + math.cos(a) * R0 * 0.9, c + math.sin(a) * R0 * 0.9], fill=(247, 214, 120, 255), width=int(S * 0.018))
        d.ellipse([c + math.cos(a) * R0 * 0.9 - S * 0.02, c + math.sin(a) * R0 * 0.9 - S * 0.02, c + math.cos(a) * R0 * 0.9 + S * 0.02, c + math.sin(a) * R0 * 0.9 + S * 0.02], fill=(255, 232, 160, 255))
    d.ellipse([c - S * 0.05, c - S * 0.05, c + S * 0.05, c + S * 0.05], fill=(247, 214, 120, 255), outline=(150, 98, 22, 255), width=int(S * 0.006))
    return im

def ball(S=256):
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); px = im.load()
    for y in range(S):
        for x in range(S):
            dx, dy = (x + .5) / S * 2 - 1, (y + .5) / S * 2 - 1
            r2 = dx * dx + dy * dy
            if r2 > 1: continue
            z = math.sqrt(1 - r2); l = max(0, (-dx * 0.5 - dy * 0.6 + z * 0.62))
            v = int(150 + 105 * l); spec = max(0, l - 0.85) * 6
            c = min(255, int(v + spec * 120))
            a = 255 if r2 < 0.96 else int(255 * (1 - r2) / 0.04)
            px[x, y] = (c, c, min(255, c + 6), a)
    return im

def lotto_blank(S=256):
    """회색조 공 (게임에서 색을 곱해 씀) + 가운데 흰 원"""
    im = ball(S); d = ImageDraw.Draw(im)
    d.ellipse([S * 0.22, S * 0.22, S * 0.78, S * 0.78], fill=(255, 255, 255, 255))
    return im

def horse_icon():
    im = Image.new("RGBA", (512, 470), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    horse_silhouette(d, 0, 0, 510, (255, 255, 255, 255))
    return im

if __name__ == "__main__":
    e = emblem(); save(e, "logo_emblem", (256, 256))
    w = wordmark(); save(w, "logo_word", (512, int(512 * w.size[1] / w.size[0])))
    save(ad_bonus(), "ad_bonus", (480, 240)); save(ad_horse(), "ad_horse", (480, 240)); save(ad_lotto(), "ad_lotto", (480, 240))
    for k, (c0, c1, art) in TILES.items(): save(tile(k, c0, c1, art), f"tile_{k}", (240, 150))
    save(wheel(), "wheel", (512, 512)); save(ball(), "ball", (32, 32)); save(lotto_blank(), "lotto_ball", (64, 64))
    save(horse_icon(), "horse_icon", (128, 118))
    # 미리보기
    names = ["logo_emblem", "logo_word", "ad_bonus", "ad_horse", "ad_lotto", "wheel"] + [f"tile_{k}" for k in TILES]
    sheet = Image.new("RGBA", (1500, 900), (30, 32, 40, 255)); x = y = 10; rowh = 0
    for n in names:
        im = Image.open(f"{OUT}/{n}.png")
        if im.width > 480: im = im.resize((480, int(480 * im.height / im.width)))
        if x + im.width > 1490: x = 10; y += rowh + 10; rowh = 0
        sheet.alpha_composite(im, (x, y)); x += im.width + 10; rowh = max(rowh, im.height)
    sheet.save("/tmp/casino_gui.png"); print("ok")

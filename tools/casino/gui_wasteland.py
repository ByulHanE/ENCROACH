"""㈜임도혁 단말기 그림 — '잠식' 시대 배경(감염 사태 뒤 배급 사회)에 맞춘 낡은 버전.
make_gui.py(원래 반짝이는 카지노 그림)의 로고·휠 모양은 그대로 쓰고, 색을 바래게 하고 긁힘·때를 입힘.
광고 = 낡은 종이 선전 포스터(두 가지 잉크 인쇄 · 망점 · 접힌 자국 · 테이프), 타일 = 녹슨 철판 위 스텐실 그림.
python3 tools/casino/gui_wasteland.py → textures/gui/casino/*.png, 미리보기 /tmp/casino_wasteland.png"""
import math, os, random, sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops, ImageOps, ImageEnhance
sys.path.insert(0, os.path.dirname(__file__))
import make_gui as M

OUT = M.OUT
F = M.F; BLACK, BOLD, REG, SERIF = M.BLACK, M.BOLD, M.REG, M.SERIF
INK = (38, 34, 28); RED = (160, 48, 30); MUSTARD = (196, 146, 52); PAPER = (214, 202, 168)
R = random.Random(7)

def noise(w, h, scale, seed, lo=0, hi=255):
    rr = random.Random(seed)
    sw, sh = max(2, w // scale), max(2, h // scale)
    im = Image.new("L", (sw, sh)); im.putdata([rr.randint(lo, hi) for _ in range(sw * sh)])
    return im.resize((w, h), Image.BICUBIC)

def grit(w, h, seed, amt=40):
    """잔 알갱이 + 큰 얼룩 (0~255, 128 = 그대로)"""
    a = noise(w, h, 2, seed, 128 - amt, 128 + amt)
    b = noise(w, h, max(8, w // 40), seed + 1, 128 - amt, 128 + amt)
    return ImageChops.add(ImageChops.subtract(a, Image.new("L", (w, h), 64)), ImageChops.subtract(b, Image.new("L", (w, h), 64)))

def overlay_l(im, m, strength=1.0):
    """회색 마스크(128 중심)로 밝기 흔들기"""
    w, h = im.size
    m = m.point(lambda v: int(128 + (v - 128) * strength))
    dark = m.point(lambda v: max(0, 128 - v) * 2); light = m.point(lambda v: max(0, v - 128) * 2)
    im.alpha_composite(Image.merge("RGBA", (Image.new("L", (w, h), 0),) * 3 + (dark.point(lambda v: v // 2),)))
    im.alpha_composite(Image.merge("RGBA", (Image.new("L", (w, h), 255),) * 3 + (light.point(lambda v: v // 4),)))

def scratches(im, n, seed, col=(255, 240, 210), alpha=(30, 90), length=(20, 160), width=(1, 3)):
    rr = random.Random(seed); w, h = im.size; lay = Image.new("RGBA", (w, h), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    for _ in range(n):
        x, y = rr.uniform(0, w), rr.uniform(0, h); a = rr.uniform(-0.6, 0.6) + (math.pi / 5 if rr.random() < 0.6 else 0)
        L = rr.uniform(*length) * w / 1000
        d.line([(x, y), (x + math.cos(a) * L, y + math.sin(a) * L)], fill=col + (rr.randint(*alpha),), width=rr.randint(*width))
    im.alpha_composite(lay)

def keep_alpha(im, src):
    a = src.split()[3]; out = im.copy(); out.putalpha(ImageChops.multiply(out.split()[3], a)); return out

def weather_logo(src, seed, fade=0.32):
    """금박 → 바랜 놋쇠, 남색 → 그을린 남색, 긁힘 · 때"""
    w, h = src.size
    gray = ImageOps.grayscale(src.convert("RGB"))
    brass = ImageOps.colorize(gray, (22, 20, 14), (226, 196, 128)).convert("RGBA")
    im = Image.blend(src.convert("RGBA"), brass, fade)
    im = ImageEnhance.Contrast(im).enhance(0.92)
    overlay_l(im, grit(w, h, seed, 46), 0.9)
    scratches(im, int(w * 0.25), seed, alpha=(40, 110), width=(1, max(1, w // 300)))
    scratches(im, int(w * 0.1), seed + 3, col=(20, 14, 8), alpha=(60, 140), width=(1, max(1, w // 260)))
    # 가장자리 그을음
    blot = noise(w, h, max(8, w // 16), seed + 9, 0, 255).point(lambda v: 255 if v > 205 else 0).filter(ImageFilter.GaussianBlur(w / 120))
    soot = Image.new("RGBA", (w, h), (20, 16, 10, 255)); soot.putalpha(blot.point(lambda v: int(v * 0.55))); im.alpha_composite(soot)
    return keep_alpha(im, src)

# ───────────────────────────────────────────── 종이 포스터
def paper(W, H, seed, base=PAPER):
    im = Image.new("RGBA", (W, H), base + (255,))
    overlay_l(im, grit(W, H, seed, 30), 1.0)
    lay = Image.new("RGBA", (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(lay); rr = random.Random(seed)
    for _ in range(9):                                                            # 물 얼룩 (테두리가 진한 고리)
        x, y, r = rr.uniform(0, W), rr.uniform(0, H), rr.uniform(H * 0.08, H * 0.32)
        d.ellipse([x - r, y - r * 0.8, x + r, y + r * 0.8], fill=(150, 110, 60, rr.randint(10, 26)))
        d.ellipse([x - r, y - r * 0.8, x + r, y + r * 0.8], outline=(120, 84, 40, rr.randint(20, 40)), width=int(H * 0.006))
    im.alpha_composite(lay); return im

def ink_layer(W, H):
    return Image.new("RGBA", (W, H), (0, 0, 0, 0))

def print_ink(im, layer, seed, fade=0.25):
    """잉크를 종이에 찍은 느낌: 군데군데 바래고 살짝 번짐"""
    W, H = im.size
    fadem = noise(W, H, max(6, W // 60), seed, int(255 * (1 - fade) - 40), 255)
    a = ImageChops.multiply(layer.split()[3], fadem)
    speck = noise(W, H, 1, seed + 5, 0, 255).point(lambda v: 0 if v > 238 else 255)   # 인쇄 빠진 점
    a = ImageChops.multiply(a, speck)
    layer.putalpha(a)
    sh = layer.filter(ImageFilter.GaussianBlur(1.2)); sh.putalpha(sh.split()[3].point(lambda v: v // 4))
    im.alpha_composite(sh); im.alpha_composite(layer)

def halftone(W, H, cx, cy, step, rmax, col, seed, falloff=1.0):
    lay = ink_layer(W, H); d = ImageDraw.Draw(lay)
    for y in range(0, H + step, step):
        for x in range(0, W + step, step):
            ox = (step // 2) if (y // step) % 2 else 0
            t = 1 - min(1, math.hypot(x + ox - cx, y - cy) / (max(W, H) * falloff))
            r = rmax * t
            if r > 0.6: d.ellipse([x + ox - r, y - r, x + ox + r, y + r], fill=col + (255,))
    return lay

def sunburst(W, H, cx, cy, n, col, a0=0):
    lay = ink_layer(W, H); d = ImageDraw.Draw(lay)
    for k in range(n):
        a = a0 + k * 2 * math.pi / n; b = a + math.pi / n
        L = max(W, H) * 1.5
        d.polygon([(cx, cy), (cx + math.cos(a) * L, cy + math.sin(a) * L), (cx + math.cos(b) * L, cy + math.sin(b) * L)], fill=col + (255,))
    return lay

def ink_text(lay, txt, x, y, size, col, font=BLACK, anchor="la", spacing=0):
    d = ImageDraw.Draw(lay); f = F(font, size)
    if spacing:
        for ch in txt:
            d.text((x, y), ch, font=f, fill=col + (255,), anchor=anchor); x += f.getlength(ch) + spacing
    else: d.text((x, y), txt, font=f, fill=col + (255,), anchor=anchor)

def skyline(d, W, base, h, col, seed, x0=-20):
    """무너진 도시 실루엣 (부러진 건물 · 기울어진 철골)"""
    rr = random.Random(seed); x = x0
    while x < W:
        bw = rr.randint(int(W * 0.03), int(W * 0.08)); bh = rr.uniform(0.3, 1.0) * h
        top = base - bh
        cut = rr.uniform(-0.25, 0.25) * bw                                       # 부서진 지붕 (비스듬히)
        d.polygon([(x, base), (x, top + max(0, cut)), (x + bw * 0.4, top + rr.uniform(0, bh * 0.2)), (x + bw, top + max(0, -cut)), (x + bw, base)], fill=col)
        if rr.random() < 0.35:                                                     # 삐죽 나온 철골
            sx = x + rr.uniform(0.2, 0.8) * bw
            d.line([(sx, top + 4), (sx + rr.uniform(-12, 12) * W / 1000, top - rr.uniform(10, 40) * W / 1000)], fill=col, width=max(2, W // 400))
        x += bw + rr.randint(-4, 10)

def horse(d, x, y, s, c):
    """질주하는 말 옆모습 (오른쪽을 봄). 너비 s, 높이 ≈ 0.86 s. 긴 목 · 긴 다리 · 흩날리는 꼬리"""
    P = lambda pts: [(x + px * s, y + py * s) for px, py in pts]
    body = [(0.30, 0.34), (0.44, 0.31), (0.62, 0.30), (0.68, 0.27), (0.74, 0.18), (0.80, 0.10), (0.82, 0.04), (0.815, -0.01), (0.845, 0.03),
            (0.86, 0.02), (0.88, 0.07), (0.94, 0.13), (1.00, 0.21), (0.995, 0.25), (0.96, 0.26), (0.91, 0.24), (0.87, 0.25), (0.82, 0.36),
            (0.78, 0.47), (0.72, 0.54), (0.56, 0.56), (0.42, 0.56), (0.33, 0.55), (0.27, 0.49), (0.26, 0.40)]
    d.polygon(P(body), fill=c)
    d.polygon(P([(0.29, 0.35), (0.20, 0.36), (0.10, 0.42), (0.02, 0.52), (0.08, 0.51), (0.15, 0.47), (0.10, 0.56), (0.20, 0.48), (0.28, 0.44)]), fill=c)   # 꼬리
    d.polygon(P([(0.74, 0.18), (0.70, 0.12), (0.76, 0.12), (0.73, 0.06), (0.80, 0.08)]), fill=c)                                        # 갈기
    w = max(2, int(s * 0.062))
    legs = [[(0.74, 0.50), (0.85, 0.60), (0.95, 0.57), (0.99, 0.60)],       # 앞다리 (앞으로 뻗음)
            [(0.70, 0.52), (0.76, 0.66), (0.74, 0.80), (0.78, 0.83)],       # 앞다리 (땅 짚음)
            [(0.34, 0.50), (0.22, 0.62), (0.13, 0.72), (0.06, 0.74)],       # 뒷다리 (뒤로 뻗음)
            [(0.40, 0.52), (0.44, 0.66), (0.38, 0.80), (0.42, 0.85)]]       # 뒷다리 (모음)
    for L in legs:
        d.line(P(L), fill=c, width=w, joint="curve")
        hx, hy = P([L[-1]])[0]; d.ellipse([hx - w * 0.7, hy - w * 0.6, hx + w * 0.7, hy + w * 0.6], fill=c)
    d.ellipse(P([(0.30, 0.38)])[0] + tuple(v + s * 0.12 for v in P([(0.30, 0.38)])[0]), fill=c)                                           # 엉덩이 둥글게

def tape(im, x, y, w, h, ang, seed):
    rr = random.Random(seed)
    t = Image.new("RGBA", (int(w), int(h)), (222, 214, 180, 150)); td = ImageDraw.Draw(t)
    for k in range(0, int(w), max(2, int(w / 14))): td.line([(k, 0), (k + rr.randint(-3, 3), rr.randint(0, 4))], fill=(0, 0, 0, 0), width=2)   # 찢긴 끝
    overlay_l(t, grit(int(w), int(h), seed, 26), 0.8)
    t = t.rotate(ang, expand=True, resample=Image.BICUBIC)
    im.alpha_composite(t, (int(x - t.width / 2), int(y - t.height / 2)))

def age_poster(im, seed, torn=True):
    W, H = im.size; fl = Image.new("RGBA", (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(fl); rr = random.Random(seed)
    # 접힌 자국 (가로 1 · 세로 1)
    for (a, b) in [((W * 0.5 + rr.uniform(-20, 20), 0), (W * 0.5 + rr.uniform(-20, 20), H)), ((0, H * 0.5), (W, H * 0.5 + rr.uniform(-10, 10)))]:
        d.line([a, b], fill=(255, 250, 230, 40), width=int(H * 0.006)); d.line([(a[0] + 3, a[1] + 3), (b[0] + 3, b[1] + 3)], fill=(60, 40, 20, 40), width=int(H * 0.004))
    im.alpha_composite(fl)
    scratches(im, 60, seed, col=(250, 240, 220), alpha=(20, 60), length=(30, 200))
    # 가장자리 그을림 (안쪽으로 갈수록 옅게)
    edge = Image.new("L", (W, H), 0); ed = ImageDraw.Draw(edge)
    m = int(H * 0.05); ed.rectangle([m, m, W - m, H - m], fill=255); edge = edge.filter(ImageFilter.GaussianBlur(H * 0.06))
    burn = Image.new("RGBA", (W, H), (70, 46, 22, 255)); burn.putalpha(ImageChops.invert(edge).point(lambda v: int(v * 0.6))); im.alpha_composite(burn)
    if torn:                                                                       # 찢긴 귀퉁이
        a = im.split()[3]; ad = ImageDraw.Draw(a)
        pts = [(W, H * 0.62)]
        for k in range(1, 12): t = k / 12; pts.append((W - t * W * 0.16 + rr.uniform(-8, 8), H * 0.62 + t * H * 0.38 + rr.uniform(-8, 8)))
        pts += [(W - W * 0.16, H), (W, H)]
        ad.polygon(pts, fill=0); im.putalpha(a)
    return im

def ration_ticket(d, x, y, w, h, ang_off=0, col=(232, 222, 190)):
    d.rectangle([x, y, x + w, y + h], fill=col + (255,), outline=INK + (255,), width=6)
    for k in range(int(y) + 14, int(y + h) - 10, 28): d.ellipse([x + w * 0.74 - 7, k - 7, x + w * 0.74 + 7, k + 7], fill=(0, 0, 0, 0) if False else INK + (255,))   # 절취선
    d.text((x + 28, y + 20), "배급표", font=F(BLACK, int(h * 0.3)), fill=INK + (255,))
    d.text((x + 28, y + h * 0.58), "No. 0417-" + str(int(x) % 97).zfill(2), font=F(BOLD, int(h * 0.16)), fill=RED + (255,))
    d.text((x + w * 0.8, y + h * 0.3), "1", font=F(BLACK, int(h * 0.44)), fill=INK + (255,))

def stamp(lay, cx, cy, r, txt_top, txt_mid, col, seed):
    d = ImageDraw.Draw(lay)
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=col + (255,), width=int(r * 0.09))
    d.ellipse([cx - r * 0.78, cy - r * 0.78, cx + r * 0.78, cy + r * 0.78], outline=col + (255,), width=int(r * 0.04))
    f = F(BLACK, int(r * 0.22))
    for k, ch in enumerate(txt_top):                                              # 둥글게 두른 글자
        a = math.radians(-150 + k * (120 / max(1, len(txt_top) - 1)))
        cl = Image.new("RGBA", (int(r * 0.4), int(r * 0.4)), (0, 0, 0, 0)); ImageDraw.Draw(cl).text((r * 0.2, r * 0.2), ch, font=f, fill=col + (255,), anchor="mm")
        cl = cl.rotate(-math.degrees(a) - 90, resample=Image.BICUBIC)
        lay.alpha_composite(cl, (int(cx + math.cos(a) * r * 0.89 - cl.width / 2), int(cy + math.sin(a) * r * 0.89 - cl.height / 2)))
    if txt_mid: d.text((cx, cy), txt_mid, font=F(BLACK, int(r * 0.42)), fill=col + (255,), anchor="mm")

def ad_bonus():
    W, H = 1920, 960
    im = paper(W, H, 11)
    print_ink(im, halftone(W, H, W * 0.78, H * 0.45, 26, 11, MUSTARD, 1, 0.75), 12, 0.3)
    lay = ink_layer(W, H); d = ImageDraw.Draw(lay)
    d.rectangle([0, 0, W, 120], fill=INK + (255,))                                # 머리 띠
    ink_text(lay, "㈜임도혁 배급 오락망 공지", 70, 60, 58, PAPER, BOLD, "lm", 6)
    ink_text(lay, "첫 충전", 90, 190, 230, RED)
    ink_text(lay, "보너스", 90, 440, 230, INK)
    ink_text(lay, "오늘의 배급표가 내일의 포인트가 됩니다", 96, 760, 60, INK, BOLD)
    ink_text(lay, "처음 한 번, 바꾼 만큼 더 드립니다", 96, 840, 52, RED, BOLD)
    print_ink(im, lay, 13, 0.22)
    # 배급표 다발 (오른쪽, 비스듬히)
    tk = ink_layer(900, 700); td = ImageDraw.Draw(tk)
    for k in range(4): ration_ticket(td, 120 + k * 26, 120 + k * 40, 560, 250)
    tk = tk.rotate(-8, resample=Image.BICUBIC, expand=False)
    print_ink(tk, tk.copy(), 14, 0.15)
    im.alpha_composite(tk, (1000, 60))
    tape(im, 1180, 200, 220, 64, 32, 15); tape(im, 1700, 600, 200, 60, -24, 16)
    # 보너스 % 는 게임 코드가 도장 자리(오른쪽 아래)에 찍음 → 빈 도장 테만
    st = ink_layer(W, H); stamp(st, 1580, 760, 170, "BONUS·EVENT", "", RED, 17)
    st = st.rotate(-10, center=(1580, 760), resample=Image.BICUBIC); print_ink(im, st, 18, 0.35)
    return age_poster(im, 19)

def ad_horse():
    W, H = 1920, 960
    im = paper(W, H, 21, (206, 190, 150))
    print_ink(im, sunburst(W, H, W * 0.64, H * 0.95, 26, MUSTARD, 0.05), 22, 0.35)
    lay = ink_layer(W, H); d = ImageDraw.Draw(lay)
    skyline(d, W, H * 0.86, H * 0.3, INK + (255,), 23, W * 0.44)
    d.rectangle([0, H * 0.84, W, H], fill=INK + (255,))
    for k, (x, y, s) in enumerate([(980, 250, 560), (1380, 360, 440), (700, 410, 380)]):
        horse(d, x, y, s, INK + (255,))
    for k in range(40):                                                            # 흙먼지
        x = R.uniform(900, 1800); y = R.uniform(H * 0.78, H * 0.86); r = R.uniform(6, 26)
        d.ellipse([x - r, y - r * 0.6, x + r, y + r * 0.6], fill=INK + (R.randint(60, 200),))
    d.rectangle([0, 0, W, 120], fill=RED + (255,))
    ink_text(lay, "매 회차 · 서버 공용 · 실시간 중계", 70, 60, 58, PAPER, BOLD, "lm", 6)
    print_ink(im, lay, 24, 0.22)
    lay2 = ink_layer(W, H)
    ink_text(lay2, "실시간", 90, 170, 150, INK)
    ink_text(lay2, "경마", 90, 330, 250, RED)
    ink_text(lay2, "여섯 마리 중 한 마리에 거세요", 96, 640, 54, INK, BOLD)
    print_ink(im, lay2, 25, 0.2)
    tape(im, 120, 150, 200, 60, -30, 26); tape(im, 1820, 160, 180, 56, 36, 27)
    return age_poster(im, 28)

def ad_lotto():
    W, H = 1920, 960
    im = paper(W, H, 31, (210, 198, 164))
    print_ink(im, halftone(W, H, W * 0.2, H * 0.2, 24, 10, (120, 140, 110), 32, 0.9), 33, 0.3)
    lay = ink_layer(W, H); d = ImageDraw.Draw(lay)
    f = F(BLACK, 92)
    cols = [(196, 146, 52), (74, 104, 120), (160, 48, 30), (110, 106, 96), (96, 124, 64)]
    for k, n in enumerate([4, 11, 23, 30, 37, 42]):
        x, y, r = 1060 + (k % 3) * 250 + (k // 3) * 110, 330 + (k // 3) * 250, 112
        c = cols[min(4, (n - 1) // 10)]
        d.ellipse([x - r, y - r, x + r, y + r], fill=c + (255,), outline=INK + (255,), width=8)
        d.ellipse([x - r * 0.6, y - r * 0.6, x + r * 0.6, y + r * 0.6], fill=PAPER + (255,), outline=INK + (255,), width=5)
        d.text((x, y + 4), str(n), font=f, fill=INK + (255,), anchor="mm")
    d.rectangle([0, 0, W, 120], fill=INK + (255,))
    ink_text(lay, "10분마다 추첨 · 1~45 중 여섯 개", 70, 60, 58, PAPER, BOLD, "lm", 6)
    ink_text(lay, "희망", 90, 170, 250, RED)
    ink_text(lay, "복권", 90, 430, 250, INK)
    ink_text(lay, "1등 최대 2000배", 96, 740, 76, INK, BLACK)
    ink_text(lay, "번호 여섯 개로 내일을 고르세요", 96, 850, 50, RED, BOLD)
    print_ink(im, lay, 34, 0.22)
    tape(im, 1000, 140, 190, 58, 20, 35); tape(im, 1840, 860, 200, 60, -40, 36)
    return age_poster(im, 37)

# ───────────────────────────────────────────── 타일: 녹슨 철판 + 스텐실
def plate(W, H, seed, base=(40, 42, 32)):
    im = Image.new("RGBA", (W, H), base + (255,))
    # 붓질 결 (가로)
    br = noise(W, H, 1, seed, 100, 156).resize((W // 8, H), Image.BICUBIC).resize((W, H), Image.BICUBIC)
    overlay_l(im, br, 0.8); overlay_l(im, grit(W, H, seed + 1, 34), 1.0)
    rust = noise(W, H, max(6, W // 40), seed + 2, 0, 255).point(lambda v: 255 if v > 214 else 0).filter(ImageFilter.GaussianBlur(W / 160))
    rl = Image.new("RGBA", (W, H), (120, 62, 30, 255)); rl.putalpha(rust.point(lambda v: int(v * 0.28))); im.alpha_composite(rl)
    scratches(im, 70, seed + 3, alpha=(20, 70))
    rv = Image.new("RGBA", (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(rv)
    for (x, y) in [(W * 0.04, H * 0.07), (W * 0.96, H * 0.07), (W * 0.04, H * 0.93), (W * 0.96, H * 0.93)]:   # 리벳
        r = W * 0.016
        d.ellipse([x - r, y - r, x + r, y + r], fill=(70, 72, 58, 255)); d.ellipse([x - r * 0.5, y - r * 0.6, x + r * 0.1, y], fill=(130, 130, 110, 160))
    im.alpha_composite(rv); return im

def stencil(lay):
    """스텐실 다리(끊긴 선) 효과: 가는 세로 틈"""
    W, H = lay.size; a = lay.split()[3]; ad = ImageDraw.Draw(a)
    return lay

TILE_W, TILE_H = 960, 576
def art_tile(name):
    W, H = TILE_W, TILE_H
    im = plate(W, H, hash(name) % 1000)
    lay = ink_layer(W, H); d = ImageDraw.Draw(lay)
    AMB = (214, 160, 70); PAP = (220, 210, 180); RST = (176, 70, 44)
    if name == "roulette":
        wh = M.wheel(760)
        g = ImageOps.grayscale(wh.convert("RGB")); wh2 = Image.blend(wh, ImageOps.colorize(g, (16, 14, 10), (200, 180, 140)).convert("RGBA"), 0.6); wh2 = keep_alpha(wh2, wh)
        wh2 = weather_logo(wh2, 41, 0.2).rotate(14, resample=Image.BICUBIC)
        im.alpha_composite(wh2, (W - 700, -110))
    elif name == "horse":
        skyline(d, W, H * 0.8, H * 0.32, (60, 62, 50, 255), 42)
        d.rectangle([0, H * 0.8, W, H], fill=(70, 58, 40, 255))
        horse(d, W * 0.40, H * 0.10, W * 0.52, PAP + (255,))
        for k in range(30): x = R.uniform(W * 0.38, W * 0.9); y = R.uniform(H * 0.72, H * 0.86); r = R.uniform(8, 24); d.ellipse([x - r, y - r * 0.6, x + r, y + r * 0.6], fill=(150, 130, 100, R.randint(60, 140)))
    elif name == "lotto":
        f = F(BLACK, 72); cols = [(196, 146, 52), (74, 104, 120), (160, 48, 30), (110, 106, 96), (96, 124, 64)]
        for k, n in enumerate([3, 17, 26, 34, 42]):
            x, y, r = W * 0.46 + (k % 3) * 160 + (k // 3) * 80, H * 0.3 + (k // 3) * 170, 80
            c = cols[min(4, (n - 1) // 10)]
            d.ellipse([x - r, y - r, x + r, y + r], fill=c + (255,), outline=(20, 18, 14, 255), width=6)
            d.ellipse([x - r * 0.6, y - r * 0.6, x + r * 0.6, y + r * 0.6], fill=PAP + (255,))
            d.text((x, y + 3), str(n), font=f, fill=(30, 26, 20, 255), anchor="mm")
    elif name == "arena":
        for k in range(-20, 40):                                                   # 철망
            x = k * 44
            d.line([(x, 0), (x + H, H)], fill=(150, 150, 130, 110), width=5); d.line([(x + H, 0), (x, H)], fill=(150, 150, 130, 110), width=5)
        d.line([W * 0.52, H * 0.2, W * 0.9, H * 0.8], fill=(170, 166, 150, 255), width=34)   # 쇠파이프
        d.line([W * 0.9, H * 0.2, W * 0.52, H * 0.8], fill=(130, 90, 50, 255), width=40)     # 각목
        for k in range(5): x = W * 0.86 - k * 0.075 * W * 0.5; y = H * 0.26 + k * H * 0.11; d.line([x, y, x - 30, y - 18], fill=(190, 190, 180, 255), width=8)   # 못
        for k in range(3): d.line([W * 0.58 + k * 46, H * 0.02, W * 0.48 + k * 46, H * 0.42], fill=RST + (230,), width=20)   # 할퀸 자국
    elif name == "ladder":
        xs = [W * 0.56, W * 0.86]
        for x in xs: d.line([x, H * 0.16, x, H * 0.84], fill=PAP + (255,), width=22)
        for k, y in enumerate([0.3, 0.46, 0.62]): d.line([xs[0], H * y, xs[1], H * y], fill=(AMB if k == 1 else PAP) + (255,), width=18)
        f = F(BLACK, 64)
        for (x, t, c) in [(xs[0], "좌", (90, 120, 130)), (xs[1], "우", RST)]:
            d.rectangle([x - 46, H * 0.02, x + 46, H * 0.02 + 86], fill=c + (255,)); d.text((x, H * 0.02 + 44), t, font=f, fill=PAP + (255,), anchor="mm")
        for (x, t, c) in [(xs[0], "홀", (90, 120, 130)), (xs[1], "짝", RST)]:
            d.rectangle([x - 46, H * 0.84, x + 46, H * 0.84 + 86], fill=c + (255,)); d.text((x, H * 0.84 + 44), t, font=f, fill=PAP + (255,), anchor="mm")
    elif name == "wallet":
        for k in range(4): ration_ticket(d, W * 0.44 + k * 22, H * 0.16 + k * 34, 440, 200, col=(214, 204, 172))
        d.rectangle([W * 0.36, H * 0.6, W * 0.62, H * 0.95], fill=(30, 32, 26, 255), outline=(90, 92, 76, 255), width=10)   # 단말기
        d.rectangle([W * 0.38, H * 0.64, W * 0.6, H * 0.88], fill=(56, 44, 20, 255))
        d.text((W * 0.49, H * 0.76), "P", font=F(BLACK, 96), fill=AMB + (255,), anchor="mm")
    elif name == "admin":
        for k in range(-4, 30):                                                    # 위험 줄무늬
            x = k * 80
            d.polygon([(x, H * 0.82), (x + 40, H * 0.82), (x + 40 - H * 0.18, H), (x - H * 0.18, H)], fill=(200, 160, 50, 255))
        d.rectangle([W * 0.55, H * 0.12, W * 0.88, H * 0.7], fill=(150, 140, 110, 255), outline=(40, 38, 30, 255), width=10)   # 서류판
        d.rectangle([W * 0.66, H * 0.07, W * 0.77, H * 0.17], fill=(80, 78, 66, 255))
        for k in range(5): d.line([W * 0.6, H * (0.24 + k * 0.08), W * 0.83, H * (0.24 + k * 0.08)], fill=(50, 46, 36, 255), width=10)
        d.ellipse([W * 0.42, H * 0.36, W * 0.58, H * 0.6], outline=(214, 160, 70, 255), width=26)   # 열쇠
        d.line([W * 0.56, H * 0.52, W * 0.74, H * 0.78], fill=(214, 160, 70, 255), width=26)
        d.line([W * 0.68, H * 0.7, W * 0.72, H * 0.64], fill=(214, 160, 70, 255), width=22)
    lay2 = lay.copy(); print_ink(im, lay2, hash(name) % 997, 0.18)
    overlay_l(im, grit(W, H, 77 + len(name), 24), 0.7)
    # 왼쪽 → 오른쪽 어두워지는 그늘 (글자 자리 확보: 아래쪽은 게임이 글자판을 덮음)
    sh = Image.new("L", (W, H)); sh.putdata([int(120 * max(0, 1 - x / (W * 0.55))) for y in range(H) for x in range(W)])
    shade = Image.new("RGBA", (W, H), (8, 8, 6, 255)); shade.putalpha(sh); im.alpha_composite(shade)
    return im

# ───────────────────────────────────────────── 화면 효과 (1배 픽셀 그림, 게임이 정수 배로 키움)
def crack(W=96, H=60):
    """화면 유리 오른쪽 위 금 (실금 몇 줄 + 충격점)"""
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(im); rr = random.Random(3)
    cx, cy = W - 18, 14
    d.ellipse([cx - 4, cy - 3, cx + 4, cy + 3], fill=(230, 235, 225, 70))
    for k in range(7):
        a = math.radians(100 + k * 22 + rr.uniform(-8, 8)); x, y = cx, cy
        for s in range(rr.randint(4, 7)):
            a += rr.uniform(-0.35, 0.35); L = rr.uniform(5, 14)
            nx, ny = x + math.cos(a) * L, y + math.sin(a) * L
            d.line([(x, y), (nx, ny)], fill=(235, 240, 230, rr.randint(40, 80)), width=1)
            if rr.random() < 0.25:
                b = a + rr.uniform(-1.2, 1.2); d.line([(nx, ny), (nx + math.cos(b) * 8, ny + math.sin(b) * 8)], fill=(235, 240, 230, 60), width=1)
            x, y = nx, ny
            if not (0 <= x < W and 0 <= y < H): break
    for r in (9, 15):                                                                 # 동심 금
        pts = [(cx + math.cos(math.radians(a)) * r * rr.uniform(0.85, 1.15), cy + math.sin(math.radians(a)) * r * rr.uniform(0.85, 1.15)) for a in range(90, 270, 24)]
        d.line(pts, fill=(235, 240, 230, 55), width=1)
    return im

def grime(W=504, H=304):
    """화면 위 먼지 · 지문 · 테두리 어두움 (아주 옅게)"""
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    blot = noise(W, H, 24, 5, 0, 255).point(lambda v: max(0, v - 150) * 2).filter(ImageFilter.GaussianBlur(6))
    l = Image.new("RGBA", (W, H), (200, 196, 170, 255)); l.putalpha(blot.point(lambda v: v // 14)); im.alpha_composite(l)
    v = Image.new("L", (W, H)); v.putdata([int(min(255, (max(abs(x / W - 0.5), abs(y / H - 0.5)) * 2) ** 3 * 120)) for y in range(H) for x in range(W)])
    k = Image.new("RGBA", (W, H), (0, 0, 0, 255)); k.putalpha(v); im.alpha_composite(k)
    d = ImageDraw.Draw(im); rr = random.Random(6)
    for _ in range(40): x, y = rr.randrange(W), rr.randrange(H); d.point((x, y), fill=(220, 215, 190, rr.randint(20, 50)))
    return im

def tape_px(W=46, H=13):
    im = Image.new("RGBA", (W, H), (150, 152, 140, 235)); d = ImageDraw.Draw(im); rr = random.Random(8)
    for x in range(W):
        for y in range(H):
            v = rr.randint(-14, 14); r, g, b, a = im.getpixel((x, y)); im.putpixel((x, y), (r + v, g + v, b + v, a))
    for y in range(H):
        if rr.random() < 0.5: im.putpixel((0, y), (0, 0, 0, 0))
        if rr.random() < 0.5: im.putpixel((W - 1, y), (0, 0, 0, 0))
    d.line([(0, 0), (W, 0)], fill=(190, 192, 180, 255)); d.line([(0, H - 1), (W, H - 1)], fill=(90, 92, 84, 255))
    for x in range(3, W, 5): d.line([(x, 2), (x, H - 3)], fill=(130, 132, 122, 255))
    return im

def tiles_px():
    """반복 무늬 (게임이 겹쳐 깔아 씀): 사선 빗금 · 철망 · 위험 띠 · 주사선"""
    h = Image.new("RGBA", (6, 6), (0, 0, 0, 0))
    for i in range(6): h.putpixel((i, 5 - i), (32, 35, 26, 255))
    h.save(f"{OUT}/hatch.png")
    f = Image.new("RGBA", (12, 12), (0, 0, 0, 0))
    for i in range(12): f.putpixel((i, i), (160, 160, 144, 48)); f.putpixel((11 - i, i), (160, 160, 144, 48))
    f.save(f"{OUT}/fence.png")
    z = Image.new("RGBA", (8, 8), (22, 20, 12, 255))
    for y in range(8):
        for x in range(8):
            if (x + y) % 8 < 4: z.putpixel((x, 7 - y), (192, 154, 48, 255))
    z.save(f"{OUT}/hazard.png")
    sc = Image.new("RGBA", (1, 2), (0, 0, 0, 0)); sc.putpixel((0, 0), (0, 0, 0, 12)); sc.save(f"{OUT}/scan.png")

def cabinet(W=456, H=300):
    """룰렛 머신 화면 바탕: 칠 벗겨진 붉은 래커 · 녹물 · 긁힘 · 놋쇠 테 (1배 픽셀 그림)"""
    rr = random.Random(11)
    im = Image.new("RGBA", (W, H)); px = im.load()
    for y in range(H):
        t = y / H
        for x in range(W):
            n = rr.randint(-6, 6)
            px[x, y] = (int(122 - 70 * t) + n, int(18 - 12 * t) + n // 2, int(26 - 16 * t) + n // 2, 255)
    d = ImageDraw.Draw(im)
    lay = Image.new("RGBA", (W, H), (0, 0, 0, 0)); ld = ImageDraw.Draw(lay)
    for k in range(140):                                                       # 벗겨진 칠: 밑칠(갈색) 테두리 + 안쪽 검은 쇠
        x, y = rr.randrange(W), rr.randrange(H); w, h = rr.randint(2, 12), rr.randint(1, 5)
        pts = [(x + rr.randint(-1, 1), y), (x + w, y + rr.randint(0, 1)), (x + w + rr.randint(-1, 1), y + h), (x, y + h + rr.randint(-1, 0))]
        ld.polygon(pts, fill=(110, 58, 34, 255))
        if w > 4 and h > 2: ld.polygon([(x + 1, y + 1), (x + w - 1, y + 1), (x + w - 1, y + h - 1), (x + 1, y + h - 1)], fill=(36, 20, 16, 255))
    for k in range(16):                                                        # 녹물 줄
        x, y, L = rr.randrange(4, W - 4), rr.randrange(0, H // 2), rr.randint(12, 60)
        for j in range(L): ld.point((x + (j // 11) % 2, y + j), fill=(106, 58, 20, max(0, 110 - j * 2)))
    for k in range(40):                                                        # 긁힘
        x, y, L = rr.randrange(W), rr.randrange(H), rr.randint(4, 24)
        ld.line([(x, y), (x + L, y + L // 3)], fill=(255, 220, 190, 34))
    im.alpha_composite(lay)
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, W - 1, H - 1], outline=(138, 106, 48, 255)); d.rectangle([2, 2, W - 3, H - 3], outline=(90, 68, 32, 255))
    for k in range(30):                                                        # 놋쇠 테 녹
        x = rr.randrange(W); d.line([(x, 0), (x + rr.randint(1, 4), 0)], fill=(70, 46, 16, 255)); x = rr.randrange(W); d.line([(x, H - 1), (x + rr.randint(1, 4), H - 1)], fill=(60, 40, 14, 255))
    return im

if __name__ == "__main__":
    tiles_px(); cabinet().save(f"{OUT}/cabinet.png")
    M.save(weather_logo(M.emblem(), 51), "logo_emblem", (256, 256))
    w = M.wordmark(); M.save(weather_logo(w, 52, 0.38), "logo_word", (512, int(512 * w.size[1] / w.size[0])))
    for n, f in (("ad_bonus", ad_bonus), ("ad_horse", ad_horse), ("ad_lotto", ad_lotto)): M.save(f(), n, (640, 320))
    for n in ("roulette", "horse", "lotto", "arena", "ladder", "wallet", "admin"): M.save(art_tile(n), "tile_" + n, (320, 192))
    hi = Image.new("RGBA", (512, 444), (0, 0, 0, 0)); horse(ImageDraw.Draw(hi), 0, 8, 500, (255, 255, 255, 255)); M.save(hi, "horse_icon", (128, 114))
    crack().save(f"{OUT}/crack.png"); grime().save(f"{OUT}/grime.png"); tape_px().save(f"{OUT}/tape.png")
    names = ["logo_emblem", "logo_word", "ad_bonus", "ad_horse", "ad_lotto"] + ["tile_" + n for n in ("roulette", "horse", "lotto", "arena", "ladder", "wallet", "admin")]
    sheet = Image.new("RGBA", (1340, 900), (24, 26, 20, 255)); x = y = 10; rowh = 0
    for n in names:
        im = Image.open(f"{OUT}/{n}.png")
        if n == "logo_emblem": im = im.resize((200, 200))
        if x + im.width > 1330: x = 10; y += rowh + 10; rowh = 0
        sheet.alpha_composite(im, (x, y)); x += im.width + 10; rowh = max(rowh, im.height)
    sheet.save("/tmp/casino_wasteland.png"); print("ok")

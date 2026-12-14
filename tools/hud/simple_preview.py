"""요구 #198 심플 HUD 미리보기 (VitalsHud 와 같은 칸 배치를 4배로 그림) → /tmp/hud2/hud_simple.png"""
import math
from PIL import Image, ImageDraw, ImageFont
S = 4
W, H = 81, 9
img = Image.new("RGBA", (182 * S + 40, 82 * S), (70, 88, 60, 255))
d = ImageDraw.Draw(img, "RGBA")
for k in range(0, img.width, 16):                       # 풀밭 느낌 배경
    for j in range(0, img.height, 16):
        v = (k * 7 + j * 13) % 23
        d.rectangle((k, j, k + 15, j + 15), fill=(66 + v, 86 + v, 54 + v // 2, 255))
def hexa(c): return ((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >> 24) & 255)
def shade(c, k):
    r, g, b, a = hexa(c); return (min(255, int(r * k)), min(255, int(g * k)), min(255, int(b * k)), a)
def fill(x0, y0, x1, y1, c, ox, oy):
    if x1 <= x0 or y1 <= y0: return
    col = hexa(c) if isinstance(c, int) else c
    d.rectangle((ox + x0 * S, oy + y0 * S, ox + x1 * S - 1, oy + y1 * S - 1), fill=col)
F = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", int(7 * S * 0.6))
def num(s, x, y, c, right, ox, oy):
    w = d.textlength(s, font=F)
    px = ox + x * S - (w if right else 0); py = oy + y * S - 3
    d.text((px + 2, py + 2), s, font=F, fill=(0, 0, 0, 200)); d.text((px, py), s, font=F, fill=hexa(c))
def well(x0, y0, x1, y1, ox, oy):
    fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF2B2B2B, ox, oy); fill(x0, y0, x1, y1, 0xA0000000, ox, oy)
def bar(x0, y0, x1, y1, c, ox, oy):
    fill(x0, y0, x1, y1, c, ox, oy); fill(x0, y0, x1, y0 + 1, shade(c, 1.35), ox, oy); fill(x0, y1 - 1, x1, y1, shade(c, 0.6), ox, oy)
def ticks(x0, y0, x1, y1, n, ox, oy):
    for i in range(1, n):
        sx = x0 + round((x1 - x0) * i / n); fill(sx, y0, sx + 1, y1, 0x50000000, ox, oy)
def cross(x, y, c, ox, oy):
    fill(x + 2, y, x + 5, y + 7, c, ox, oy); fill(x, y + 2, x + 7, y + 5, c, ox, oy)
    fill(x + 3, y + 1, x + 4, y + 6, shade(c, 1.4), ox, oy); fill(x + 1, y + 3, x + 6, y + 4, shade(c, 1.4), ox, oy)
def can(x, y, c, ox, oy):
    fill(x + 1, y, x + 6, y + 1, shade(c, 1.3), ox, oy); fill(x, y + 1, x + 7, y + 7, c, ox, oy)
    fill(x, y + 3, x + 7, y + 4, shade(c, 0.55), ox, oy); fill(x + 1, y + 6, x + 6, y + 7, shade(c, 0.7), ox, oy)
def heart_icon(hx, hy, hc, beat, ox, oy):
    if beat:
        for a in ((0, 0, 3, 3), (4, 0, 7, 3), (0, 2, 7, 4), (1, 4, 6, 5), (2, 5, 5, 6), (3, 6, 4, 7)): fill(hx + a[0], hy + a[1], hx + a[2], hy + a[3], hc, ox, oy)
def wave(t):                                            # Vitals.wave 근사 (P · QRS · T)
    t = t % 1.0
    return 0.25 * math.exp(-((t - 0.1) / 0.03) ** 2) + 1.0 * math.exp(-((t - 0.22) / 0.012) ** 2) - 0.3 * math.exp(-((t - 0.25) / 0.01) ** 2) + 0.35 * math.exp(-((t - 0.45) / 0.05) ** 2)
def health(x, y, hp, mx, lag, ox, oy, c=0xFFB3262B, absorb=0):
    cross(x, y + 1, 0xFFD8D2C8, ox, oy)
    x0, x1, y0, y1 = x + 10, x + W, y + 2, y + 7
    well(x0, y0, x1, y1, ox, oy); ww = x1 - x0
    fw, lw = ww * hp / mx, ww * lag / mx
    if lw > fw: fill(round(x0 + fw), y0, round(x0 + lw), y1, 0x99F2E6DA, ox, oy)
    bar(x0, y0, round(x0 + fw), y1, c, ox, oy); ticks(x0, y0, x1, y1, round(mx / 2), ox, oy)
    if absorb: fill(x0, y0 - 1, x0 + int(ww * absorb / mx), y0, 0xFFF0C040, ox, oy)
    num(str(hp) + (f"+{absorb}" if absorb else ""), x1 - 1, y0 + 0.4, 0xFFE6E0D4, True, ox, oy)
def food(x, y, f, sat, ox, oy, c=0xFFC8902A):
    can(x + W - 7, y + 1, 0xFFD8D2C8, ox, oy)
    x0, x1, y0, y1 = x, x + W - 10, y + 2, y + 7
    well(x0, y0, x1, y1, ox, oy); ww = x1 - x0; fw = ww * f / 20
    bar(round(x1 - fw), y0, x1, y1, c, ox, oy)
    sw = int(ww * sat / 20)
    if sw: fill(x1 - sw, y1, x1, y1 + 1, 0xFFF4E6A0, ox, oy)
    ticks(x0, y0, x1, y1, 10, ox, oy); num(str(f), x0 + 1, y0 + 0.4, 0xFFE6E0D4, False, ox, oy)
def heart(x, y, san, tier, bpm, ox, oy):
    tc = [0xFF6BE39A, 0xFFC8D860, 0xFFF0A840, 0xFFF05A44, 0xFFC8283C]; col = tc[tier]
    x0, x1, y0, y1 = x, x + W - 10, y + 1, y + 8
    well(x0, y0, x1, y1, ox, oy); mw = x1 - x0; base = y0 + 4; prev = base
    for i in range(mw):
        v = wave((mw - 1 - i) * 0.035 * bpm / 60.0)
        yy = max(y0, min(y1 - 2, base - round(v * 3.6)))
        a = max(60, i * 255 // mw); cc = 0xFFFFFFFF if i >= mw - 2 else col
        fill(x0 + i, min(prev, yy), x0 + i + 1, max(prev, yy) + 1, (cc & 0xFFFFFF) | (a << 24), ox, oy); prev = yy
    sw = int(mw * san / 100); fill(x1 - sw, y1 - 1, x1, y1, shade(col, 0.8), ox, oy)
    heart_icon(x + W - 7, y + 1, col if tier >= 3 else 0xFFC81E28, True, ox, oy)
    num(str(bpm), x0 + 1, y0 + 0.6, col, False, ox, oy)
ox, oy = 20, 6 * S
# 정상: 왼쪽 체력 · 오른쪽 허기 위 심박
health(0, 20, 16, 20, 19, ox, oy); food(101, 20, 15, 8, ox, oy); heart(101, 9, 82, 0, 72, ox, oy)
d.text((ox, oy + 32 * S), "정상 (체력 16 · 맞은 잔상 · 허기 15 · 심박 72)", font=ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", 22), fill=(255, 255, 255, 255))
# 위기: 체력 낮음 · 독 · 공황 심박
oy2 = oy + 44 * S
health(0, 0, 5, 20, 5, ox, oy2, c=0xFF6E9A2E, absorb=4); food(101, 10, 4, 0, ox, oy2); heart(101, -1, 18, 3, 138, ox, oy2)
d.text((ox, oy2 + 22 * S), "위기 (독 · 흡수 · 허기 4 · 공황 심박 138)", font=ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", 22), fill=(255, 255, 255, 255))
img.save("/tmp/hud2/hud_simple.png"); print(img.size)

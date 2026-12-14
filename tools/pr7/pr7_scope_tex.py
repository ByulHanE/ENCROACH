"""철관 저격총 PR-7 조준경 화면 (1024×1024, 가운데 둥근 구멍 + 손으로 그은 십자선 · 거리 눈금 점 3개 · 놋쇠 테 · 먼지). 글자 없음."""
import sys, math, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1]
N = 1024; c = N / 2; R = N * 0.34
y, x = np.mgrid[0:N, 0:N]; d = np.hypot(x - c, y - c)
a = np.clip((d - R) / 10.0, 0, 1)                                   # 바깥 검정 (부드러운 가장자리)
vign = np.clip((d - R * 0.62) / (R * 0.4), 0, 1) ** 2 * 0.55         # 안쪽 어두워짐
img = np.zeros((N, N, 4)); img[..., 3] = np.maximum(a, vign) * 255
img[..., 0:3] = 0
rim = (d > R - 9) & (d < R + 1.5)                                   # 놋쇠 테 (안쪽)
img[rim] = (120, 92, 44, 255)
im = Image.fromarray(img.astype(np.uint8), 'RGBA'); dr = ImageDraw.Draw(im)
rnd = random.Random(7)
def wobble_line(p0, p1, w):
    pts = []
    for i in range(41):
        t = i / 40; px = p0[0] + (p1[0] - p0[0]) * t; py = p0[1] + (p1[1] - p0[1]) * t
        j = math.sin(t * 9.1) * 0.9 + rnd.uniform(-0.4, 0.4)
        if p0[0] == p1[0]: px += j
        else: py += j
        pts.append((px, py))
    dr.line(pts, fill=(14, 14, 12, 235), width=w)
G = 14                                                               # 가운데 틈
wobble_line((c - R + 14, c + 1), (c - G, c + 1), 3); wobble_line((c + G, c - 1), (c + R - 14, c - 1), 3)     # 가로 (살짝 기움)
wobble_line((c, c - R + 14), (c, c - G), 3); wobble_line((c + 1, c + G), (c + 1, c + R - 14), 3)
for t in (-R * 0.55, R * 0.55):                                      # 굵은 바깥 기둥
    wobble_line((c + t * 1.0, c), (c + (R - 14) * (1 if t > 0 else -1), c), 8) if False else None
dr.line([(c - R + 14, c), (c - R * 0.58, c)], fill=(14, 14, 12, 245), width=9)
dr.line([(c + R * 0.58, c), (c + R - 14, c)], fill=(14, 14, 12, 245), width=9)
dr.line([(c, c + R * 0.58), (c, c + R - 14)], fill=(14, 14, 12, 245), width=9)
for k, yy in enumerate((c + 46, c + 92, c + 140)):                     # 손으로 찍은 거리 눈금 점 (아래로)
    r = 4.5 - k * 0.6
    dr.ellipse([c - r, yy - r, c + r, yy + r], fill=(18, 18, 16, 240))
for _ in range(60):                                                   # 렌즈 먼지 · 긁힘
    px, py = rnd.uniform(c - R, c + R), rnd.uniform(c - R, c + R)
    if math.hypot(px - c, py - c) > R - 20: continue
    if rnd.random() < 0.7: dr.point((px, py), fill=(40, 38, 34, rnd.randint(60, 140)))
    else: dr.line([(px, py), (px + rnd.uniform(-14, 14), py + rnd.uniform(-5, 5))], fill=(200, 200, 190, 40), width=1)
tint = Image.new('RGBA', (N, N), (60, 80, 70, 0)); tm = np.zeros((N, N), np.uint8); tm[d < R] = 18   # 옅은 렌즈 빛깔
tint.putalpha(Image.fromarray(tm)); im = Image.alpha_composite(tint, im)
im.save(OUT); print('ok')

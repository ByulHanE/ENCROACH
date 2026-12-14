"""글록 18C 실물(왼쪽 정측면 사진) ↔ 잠식 모델 같은 축척 겹쳐 보기. 사진: 슬라이드 뒤끝 (740,47) · 38.4 px/cm (사진 화면 800×600)."""
import sys, numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageEnhance
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left
G = '/tmp/g18c/g18c_geo.json'; T = '/tmp/g18c/g18c_tex.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3')
S, Z0, Y0, YB, AX = 0.5, 3.0, 5.35, 20.0, 20.0
def g(X, Y): return np.array([0.0, Y0 + (AX + Y - YB) * S, Z0 - X * S])
ph = Image.open('/tmp/g18c/ref/left_photo.jpg').convert('RGB'); W, H = ph.size
PX = 38.4
im, s, c = render(G, T, V_left(), W=W, H=H, scale=PX * 2, hide=HIDE, bg=(255, 255, 255, 255), light=(0.4, 0.8, 0.45), outline=False)
q = (g(0.7, 1.2) @ V_left().T - c) * s; ax, ay = W / 2 + q[0], H / 2 - q[1]
im = im.convert('RGB'); im = ImageEnhance.Brightness(im).enhance(1.5)
sh = Image.new('RGB', (W, H), (255, 255, 255)); sh.paste(im, (int(round(740 - ax)), int(round(47 - ay))))
# 윤곽 겹침: 모델 = 빨강 선, 사진 위에
md = np.asarray(sh.convert('L')) < 235
edge = md ^ np.roll(md, 1, 0) | md ^ np.roll(md, 1, 1)
ov = np.asarray(ph).copy(); ov[edge] = (230, 20, 20)
out = Image.new('RGB', (W * 3 + 40, H + 60), (240, 238, 230)); d = ImageDraw.Draw(out)
F = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 24)
for k, (img, t) in enumerate(((ph, '실물 사진 (18C 왼쪽)'), (sh, '잠식 모델 (같은 축척)'), (Image.fromarray(ov), '겹침: 빨간 선 = 모델 윤곽'))):
    out.paste(img, (10 + k * (W + 10), 50)); d.text((10 + k * (W + 10), 12), t, font=F, fill=(20, 20, 20))
out.save(sys.argv[1] if len(sys.argv) > 1 else '/tmp/g18c/cmp.png'); print('ok')
# 부위별 확대 (사진 ↔ 모델 같은 자리)
REG = [('조정간 · 뒤 미끄럼 홈 · 가늠자 · 손등받이 꼬리', (560, 20, 790, 190)),
       ('노리쇠 멈치 · 핀 · 방아쇠 · 울 뒤 · 탄창 멈치', (380, 120, 620, 320)),
       ('먼지 덮개 · 레일 홈 · 분해 레버 · 방아쇠울 앞', (10, 110, 380, 320)),
       ('앞손잡이 손가락 볼록 · 오돌토돌 판 · 뒤손잡이', (470, 250, 795, 575))]
rows = []
for t, (x0, y0, x1, y1) in REG:
    k = 2.2 if (x1 - x0) < 300 else 1.6
    a_ = ph.crop((x0, y0, x1, y1)).resize((int((x1 - x0) * k), int((y1 - y0) * k)), Image.LANCZOS)
    b_ = sh.crop((x0, y0, x1, y1)).resize(a_.size, Image.NEAREST)
    rows.append((t, a_, b_))
WW = max(r[1].width * 2 for r in rows) + 60; HH = sum(r[1].height + 60 for r in rows) + 70
o2 = Image.new('RGB', (WW, HH), (240, 238, 230)); d2 = ImageDraw.Draw(o2)
d2.text((20, 14), '글록 18C 부위별 확대 — 왼쪽: 실물 사진 · 오른쪽: 잠식 모델 (같은 축척 · 같은 자리)', font=F, fill=(20, 20, 20))
y = 60
for t, a_, b_ in rows:
    d2.text((20, y), t, font=ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 20), fill=(60, 30, 30))
    o2.paste(a_, (20, y + 30)); o2.paste(b_, (40 + a_.width, y + 30)); y += a_.height + 60
o2.save(sys.argv[2] if len(sys.argv) > 2 else '/tmp/g18c/regions.png'); print('regions ok')

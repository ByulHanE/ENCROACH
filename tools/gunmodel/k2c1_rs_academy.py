"""K2C1 가늠자 — 아카데미과학 K2C1 사진 14장(자료) ↔ 새 모델 비교 그림."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp, V_right, V_left
FB = [f for f in glob.glob('/usr/share/fonts/**/*CJK*Bold*', recursive=True)][0]; F = ImageFont.truetype(FB, 22); FT = ImageFont.truetype(FB, 32)
FS = ImageFont.truetype([f for f in glob.glob('/usr/share/fonts/**/*CJK*', recursive=True) if 'Bold' not in f][0], 17)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G = f'{A}/geo_models/gun/k2c1_geo.json'; T = f'{A}/textures/gun/uv/k2c1.png'
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
S, Z0, Y0 = 0.5, 17.0, 9.5
def gp(X, dy, Z=0.0): return np.array([Z * S, Y0 + dy * S, Z0 - X * S])
BG = (226, 220, 206, 255)
def close(view, sc, W, H, X=34.7, dy=5.0, Z=0.0, hide=HIDE):
    from PIL import ImageEnhance
    im = render(G, T, view, W=W, H=H, scale=sc, center=view @ gp(X, dy, Z), hide=hide, bg=BG, light=(0.3, 0.8, 0.5))[0].convert('RGB')
    return ImageEnhance.Brightness(im).enhance(1.9)          # 사진과 비교하기 쉽게 밝게 (게임 색은 그대로)
labels = json.load(open('/tmp/k2fb/acad/labels.json'))
img = Image.new('RGB', (1640, 1900), (232, 228, 216)); d = ImageDraw.Draw(img)
d.text((30, 16), 'K2C1 가늠자 — 아카데미과학 K2C1 사진 14장으로 다시 만듦', font=FT, fill=(25, 25, 25))
d.text((30, 58), '자료: 아카데미과학 제품 상세 그림 · 사용 후기 사진 (뒤 · 뒤 오른쪽 · 왼쪽 · 오른쪽 · 위 비스듬 · 가늠쇠). 길이 4.7cm · 레일 위 높이 2.2cm (레일 홈 10mm 간격으로 잼)', font=FS, fill=(60, 60, 60))
# 자료 14장
for k in range(14):
    im = Image.open(f'/tmp/k2fb/acad/{k:02d}.png'); im.thumbnail((225, 165))
    x = 30 + (k % 7) * 228; y = 90 + (k // 7) * 200
    c = Image.new('RGB', (225, 165), (40, 40, 40)); c.paste(im, ((225 - im.width) // 2, (165 - im.height) // 2)); img.paste(c, (x, y))
    d.text((x, y + 168), f'{k + 1}. {labels[k]}', font=FS, fill=(30, 30, 30))
# 비교: 같은 방향
y = 520; d.text((30, y), '같은 방향 비교 (왼쪽 = 사진, 오른쪽 = 새 모델 — 모양이 잘 보이게 밝게 그림)', font=F, fill=(30, 30, 30))
pairs = [(0, V_persp(55, 30), 105, '뒤 위 (오른쪽에서)'), (1, V_persp(125, 14), 105, '뒤 (왼쪽에서)'),
         (3, V_left(), 95, '왼쪽 옆'), (8, V_right(), 95, '오른쪽 옆')]
for k, (ri, view, sc, t) in enumerate(pairs):
    x = 30 + (k % 2) * 800; yy = y + 40 + (k // 2) * 330
    im = Image.open(f'/tmp/k2fb/acad/{ri:02d}.png'); im.thumbnail((380, 290))
    c = Image.new('RGB', (380, 290), (40, 40, 40)); c.paste(im, ((380 - im.width) // 2, (290 - im.height) // 2)); img.paste(c, (x, yy))
    img.paste(close(view, sc, 380, 290), (x + 390, yy))
    d.text((x, yy + 292), f'{t}', font=FS, fill=(30, 30, 30))
# 조준
y = 1240; d.text((30, y), '조준 화면 (눈 = 구멍 판 뒤 7cm, 조준 모델 시야 34°) — 구멍 Ø0.3 안을 가늠쇠울이 거의 채움', font=F, fill=(30, 30, 30))
aim = render_cam(G, T, P['iron_view'], fov=34, W=900, H=600, hide=HIDE, bg=(150, 170, 186, 255)).convert('RGB')
img.paste(aim.crop((150, 50, 750, 600)).resize((520, 477)), (30, y + 40))
img.paste(aim.crop((360, 210, 540, 390)).resize((477, 477), Image.LANCZOS), (570, y + 40))
ref = Image.open('/mnt/user-data/uploads/c95f4785-image.png').convert('RGB'); ref.thumbnail((300, 300)); img.paste(ref, (1070, y + 40))
d.text((1070, y + 350), '← 보내 준 조준 그림', font=FS, fill=(30, 30, 30))
img.save('/mnt/user-data/outputs/K2C1_가늠자_아카데미비교.png'); print('ok')

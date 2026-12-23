"""K2C1 피드백 1차 확인 그림: 조준 화면 · 가늠자 · 가늠쇠 · 탄창 · 너비."""
import sys, glob, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp, V_right, V_top, V_front
FB = [f for f in glob.glob('/usr/share/fonts/**/*CJK*Bold*', recursive=True)][0]; F = ImageFont.truetype(FB, 24); FT = ImageFont.truetype(FB, 34)
FS_ = ImageFont.truetype([f for f in glob.glob('/usr/share/fonts/**/*CJK*', recursive=True) if 'Bold' not in f][0], 20)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G = f'{A}/geo_models/gun/k2c1_geo.json'; T = f'{A}/textures/gun/uv/k2c1.png'
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
S, Z0, Y0 = 0.5, 17.0, 9.5
def gp(X, dy, Z=0.0): return np.array([Z * S, Y0 + dy * S, Z0 - X * S])
BG = (236, 232, 222, 255); SKY = (150, 170, 186, 255)
U = '/mnt/user-data/uploads/'
def ref(name, w, h):
    im = Image.open(U + name).convert('RGB'); im.thumbnail((w, h)); c = Image.new('RGB', (w, h), (255, 255, 255)); c.paste(im, ((w - im.width) // 2, (h - im.height) // 2)); return c
def close(view, X, dy, Z, sc, W=520, H=400, hide=HIDE, pose=None):
    return render(G, T, view, W=W, H=H, scale=sc, center=view @ gp(X, dy, Z), hide=hide, bg=BG, pose=pose)[0].convert('RGB')
img = Image.new('RGB', (1640, 2300), (232, 228, 216)); d = ImageDraw.Draw(img)
d.text((30, 18), 'K2C1 피드백 반영 — 조준 화면 · 가늠자 · 가늠쇠 · 탄창 · 너비', font=FT, fill=(25, 25, 25))
def lab(x, y, t): d.text((x, y), t, font=F, fill=(30, 30, 30))
# 1) 조준 화면
y = 70; lab(30, y, '① 조준 화면 — 보내 준 그림 / 새 모델 (조준 시점, TaCZ 조준 모델 시야 34°)')
img.paste(ref('c95f4785-image.png', 300, 300), (30, y + 40))
aim = render_cam(G, T, P['iron_view'], fov=34, W=900, H=600, hide=HIDE, bg=SKY).convert('RGB')
img.paste(aim.crop((150, 0, 750, 600)).resize((450, 450)), (350, y + 40))
z = aim.crop((330, 180, 570, 420)).resize((450, 450), Image.LANCZOS)
img.paste(z, (820, y + 40)); d.text((830, y + 45), '가운데 확대', font=FS_, fill=(20, 20, 20))
d.text((1290, y + 60), '가늠자 구멍(검은 반원 판)\n안에 가늠쇠울이 거의 꽉\n차고, 울 위 야광 점,\n가늠쇠 끝 = 울 중심', font=FS_, fill=(30, 30, 30))
# 2) 가늠자
y = 580; lab(30, y, '② 가늠자 — 실총 사진 / 새 모델 (양옆 보호 귀 · 가운데 구멍 판 · 왼쪽 톱니 손잡이)')
img.paste(ref('2231cf1b-image.jpg', 520, 300), (30, y + 40))
img.paste(close(V_persp(-140, 16), 34.2, 5.3, 0, 95, 520, 300, hide=HIDE + ('handguard',)), (570, y + 40))
img.paste(close(V_persp(-40, 14), 34.2, 5.3, 0, 90, 500, 300), (1110, y + 40))
# 3) 가늠쇠
y = 940; lab(30, y, '③ 가늠쇠 — 실총 사진 / 새 모델 (총열 · 가스관 감싸는 몸통 · 위 둥근 울 · 왼쪽 옆 마개 · 노란 화살표)')
img.paste(ref('a3aa29ac-image.jpg', 400, 300), (30, y + 40))
img.paste(ref('ca7a7fa1-image.jpg', 300, 300), (440, y + 40))
img.paste(close(V_persp(-140, 18), 83.0, 2.6, 0, 48, 420, 300), (750, y + 40))
img.paste(close(V_persp(-60, 12), 83.0, 2.6, 0, 48, 420, 300), (1190, y + 40))
# 4) 탄창
y = 1300; lab(30, y, '④ 탄창 — 곧은 윗부분 + 고른 휨 (조각을 휨대로 이어 찌그러짐 없음), 탄창 우물 입 = 탄창 너비')
img.paste(close(V_right(), 46.5, -10.0, 0, 21, 520, 420), (30, y + 40))
img.paste(close(V_persp(-35, -20), 46.5, -9.5, 0, 21, 520, 420), (570, y + 40))
img.paste(close(np.array([[-1, 0, 0], [0, 1, 0], [0, 0, 1]], float), 0, -5.5, 0, 44, 500, 420, hide=HIDE + ('stock', 'grip')), (1110, y + 40))
d.text((1120, y + 45), '뒤에서 본 탄창 우물 · 탄창 (틈 없음)', font=FS_, fill=(20, 20, 20))
# 5) 너비
y = 1790; lab(30, y, '⑤ 너비 (실총 기준) — 위에서 / 뒤에서')
img.paste(close(V_top(), 50.0, 0, 0, 13, 1000, 300), (30, y + 40))
img.paste(close(np.array([[-1, 0, 0], [0, 1, 0], [0, 0, 1]], float), 0, -2.0, 0, 26, 560, 420, hide=HIDE + ('stock',)), (1050, y + 40))
d.text((40, y + 350), '아랫총몸 4.2 → 3.3cm · 윗총몸 4.1(볼록 4.6) → 3.2(3.6)cm · 탄창 우물 3.9 → 3.0cm · 총몸덮개 4.9 → 4.4cm · 손잡이 3.0 → 2.9cm\n'
       '(AR 계열 아랫총몸 실측 ≈ 3.2cm, 탄창 우물 안쪽 ≈ 2.3 × 6.1cm — K2 는 같은 STANAG 탄창)', font=FS_, fill=(30, 30, 30))
img.save('/mnt/user-data/outputs/K2C1_피드백1_확인.png'); print('ok')

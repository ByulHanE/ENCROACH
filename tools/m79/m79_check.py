"""M79 4단계 — 팩에 넣은 모델 확인 그림."""
import sys, glob, json
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 20); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G = f'{A}/geo_models/gun/m79_geo.json'; T = f'{A}/textures/gun/uv/m79.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning'); BG = (232, 228, 216); SKY = (118, 140, 160, 255)
img = Image.new('RGB', (1860, 1480), BG); d = ImageDraw.Draw(img)
d.text((30, 18), 'M79 — 총기 팩에 넣은 모델 확인 (4단계)', font=FT, fill=(25, 25, 25))
d.text((30, 64), '원작 모델: Superb Warfare M79 (GPL-3.0) · 256 큐브 · 텍스처 256px (64 선언)', font=F, fill=(70, 70, 70))
def box(x, y, t, im): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
bg = BG + (255,)
box(30, 100, '① 입체', render(G, T, V_persp(-35, 18), W=600, H=360, hide=HIDE, bg=bg)[0])
box(640, 100, '② 재장전 — 걸쇠 돌리고 총열 꺾음', render(G, T, V_persp(-55, 15), W=600, H=360, hide=HIDE, bg=bg, pose={'mag_and_lefthand': {'rot': [45, 0, 0]}, 'latch': {'rot': [0, -47.5, 0]}})[0])
box(1250, 100, '③ 꺾인 총열 뒤 (탄 · 빈 탄피 자리)', render(G, T, V_persp(170, 35), W=580, H=360, hide=HIDE, bg=bg, pose={'mag_and_lefthand': {'rot': [45, 0, 0]}})[0])
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
box(30, 520, '④ 1인칭 (팔 없이, 대기 시점)', render_cam(G, T, P['idle_view'], fov=60, W=880, H=495, hide=HIDE, bg=SKY))
box(940, 520, '⑤ 조준 (가늠자 · 가늠쇠)', render_cam(G, T, P['iron_view'], fov=48, W=880, H=495, hide=HIDE, bg=SKY))
tex = Image.open(T).convert('RGBA').resize((360, 360), Image.NEAREST)
d.text((30, 1070), '⑥ 텍스처', font=FL, fill=(30, 30, 30)); img.paste(Image.new('RGB', (360, 360), (200, 196, 186)), (30, 1106)); img.paste(tex, (30, 1106), tex)
d.text((430, 1070), '⑦ 아이콘 (4배) / HUD', font=FL, fill=(30, 30, 30))
s = Image.open(f'{A}/textures/gun/slot/m79.png').convert('RGBA').resize((256, 256), Image.NEAREST)
img.paste(Image.new('RGB', (256, 256), (139, 139, 139)), (430, 1106)); img.paste(s, (430, 1106), s)
hud = Image.open(f'{A}/textures/gun/hud/m79.png').convert('RGBA').resize((768, 256))
img.paste(Image.new('RGB', (768, 256), (40, 40, 44)), (720, 1106)); img.paste(hud, (720, 1106), hud)
img.save('/mnt/user-data/outputs/M79_모델확인.png'); print('ok')

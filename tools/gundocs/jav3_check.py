"""재블린 3차 — 팩에 넣은 모델 확인 이미지 (입체 · 덮개 벗김 · 탄약 · 1인칭 · 조준 · 텍스처 · 아이콘)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 20); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
PK = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G = f'{PK}/geo_models/gun/javelin_geo.json'; T = f'{PK}/textures/gun/uv/javelin.png'
TG = f'{PK}/geo_models/ammo/javelin_tube.json'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
BG = (232, 228, 216); SKY = (118, 140, 160, 255)
W, H = 1860, 1500
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
d.text((30, 18), '재블린 3차 모델 — 총기 팩에 넣은 상태 확인', font=FT, fill=(25, 25, 25))
d.text((30, 64), '원작 모델: Superb Warfare (GPL-3.0) · 141 큐브 · 텍스처 256px', font=F, fill=(70, 70, 70))
def box(x, y, title, im):
    d.text((x, y), title, font=FL, fill=(30, 30, 30)); img.paste(im, (x, y + 36), im if im.mode == 'RGBA' else None)
bgA = BG + (255,)
box(30, 100, '① 입체 (덮개 씌움)', render(G, T, V_persp(-35, 18), W=600, H=380, hide=HIDE, bg=bgA)[0])
box(640, 100, '② 앞 덮개 벗김 — 미사일 머리 보임', render(G, T, V_persp(-150, 12), W=600, H=380, hide=HIDE + ('front_cover',), bg=bgA)[0])
box(1250, 100, '③ 탄약 (발사관만)', render(TG, T, V_persp(-35, 18), W=580, H=380, hide=HIDE, bg=bgA)[0])
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
box(30, 540, '④ 1인칭 (팔 없이, 대기 시점)', render_cam(G, T, P['idle_view'], fov=60, W=880, H=495, hide=HIDE, bg=SKY))
box(940, 540, '⑤ 조준 시점 (눈가리개)', render_cam(G, T, P['iron_view'], fov=60, W=880, H=495, hide=HIDE, bg=SKY))
tex = Image.open(T).convert('RGBA').resize((512, 512), Image.NEAREST)
d.text((30, 1090), '⑥ 텍스처', font=FL, fill=(30, 30, 30)); img.paste(Image.new('RGB', (360, 360), (200, 196, 186)), (30, 1126)); img.paste(tex.resize((360, 360), Image.NEAREST), (30, 1126), tex.resize((360, 360), Image.NEAREST))
d.text((430, 1090), '⑦ 아이콘 (총 · 탄약, 4배) / HUD', font=FL, fill=(30, 30, 30))
for i, p in enumerate((f'{PK}/textures/gun/slot/javelin.png', f'{PK}/textures/ammo/slot/javelin_tube.png')):
    s = Image.open(p).convert('RGBA').resize((256, 256), Image.NEAREST)
    img.paste(Image.new('RGB', (256, 256), (139, 139, 139)), (430 + i * 280, 1126)); img.paste(s, (430 + i * 280, 1126), s)
hud = Image.open(f'{PK}/textures/gun/hud/javelin.png').convert('RGBA').resize((768, 256))
img.paste(Image.new('RGB', (768, 256), (40, 40, 44)), (1000, 1126)); img.paste(hud, (1000, 1126), hud)
img.save('/mnt/user-data/outputs/재블린_모델확인_3차.png'); print('ok')

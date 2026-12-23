"""K2C1 4단계 — 총기 팩에 넣은 모델 확인 그림 (요구 #297)."""
import sys, glob, json
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp, V_right
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 20); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
G = f'{A}/geo_models/gun/k2c1_geo.json'; T = f'{A}/textures/gun/uv/k2c1.png'
GL = f'{A}/geo_models/gun/lod/k2c1.json'; TL = f'{A}/textures/gun/lod/k2c1.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
BG = (232, 228, 216); SKY = (118, 140, 160, 255)
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
nc = sum(len(b.get('cubes', [])) for b in g['bones']); nl = sum(len(b.get('cubes', [])) for b in json.load(open(GL))['minecraft:geometry'][0]['bones'])
dat = json.load(open(f'{D}/data/guns/k2c1_data.json'))
img = Image.new('RGB', (1860, 1680), BG); d = ImageDraw.Draw(img)
d.text((30, 18), 'K2C1 소총 — 총기 팩에 넣은 모델 확인 (4단계)', font=FT, fill=(25, 25, 25))
d.text((30, 64), f'encroach_gun:k2c1 · 큐브 {nc} (저해상 {nl}) · 텍스처 512px (2 px/단위, TaCZ 소총 기준) · 5.56 30발 · 750rpm · 연발/점사/단발 · 동작은 5단계', font=F, fill=(70, 70, 70))
def box(x, y, t, im): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
bg = BG + (255,)
box(30, 100, '① 입체', render(G, T, V_persp(-35, 18), W=600, H=360, hide=HIDE, bg=bg)[0])
box(640, 100, '② 확장 탄창 60발 + 조준경 달면 (가늠자 접힘)', render(G, T, V_persp(-35, 18), W=600, H=360, bg=bg,
    hide=tuple(h for h in HIDE if h not in ('mag_extended_3', 'sight_folded')) + ('mag_standard', 'sight'))[0])
box(1250, 100, '③ 개머리 옆으로 접음', render(G, T, V_persp(-35, 18), W=580, H=360, hide=HIDE, bg=bg, pose={'stock': {'rot': [0, -178, 0]}})[0])
box(30, 520, '④ 1인칭 (팔 없이, 대기 시점 idle_view)', render_cam(G, T, P['idle_view'], fov=60, W=880, H=495, hide=HIDE, bg=SKY))
box(940, 520, '⑤ 조준 (iron_view: 가늠자 구멍 → 가늠쇠 기둥)', render_cam(G, T, P['iron_view'], fov=40, W=880, H=495, hide=HIDE, bg=SKY))
tex = Image.open(T).convert('RGBA'); bb = tex.getbbox(); tex = tex.crop((0, 0, 512, bb[3]))
tex = tex.resize((360, int(360 * tex.height / 512)), Image.NEAREST)
d.text((30, 1070), f'⑥ 텍스처 512 (사용 {bb[3]}줄)', font=FL, fill=(30, 30, 30)); img.paste(Image.new('RGB', tex.size, (200, 196, 186)), (30, 1106)); img.paste(tex, (30, 1106), tex)
d.text((420, 1070), '⑦ 아이콘 (4배)', font=FL, fill=(30, 30, 30))
s = Image.open(f'{A}/textures/gun/slot/k2c1.png').convert('RGBA').resize((256, 256), Image.NEAREST)
img.paste(Image.new('RGB', (256, 256), (139, 139, 139)), (420, 1106)); img.paste(s, (420, 1106), s)
d.text((700, 1070), '⑧ HUD', font=FL, fill=(30, 30, 30))
hud = Image.open(f'{A}/textures/gun/hud/k2c1.png').convert('RGBA').resize((384, 128))
img.paste(Image.new('RGB', (384, 128), (40, 40, 44)), (700, 1106)); img.paste(hud, (700, 1106), hud)
box(1110, 1070, '⑨ 저해상', render(GL, TL, V_persp(-35, 18), W=320, H=220, hide=HIDE, bg=bg)[0])
iz = render_cam(G, T, P['iron_view'], fov=40, W=900, H=600, hide=HIDE, bg=SKY).crop((250, 120, 650, 420))
box(1450, 1070, '⑩ 조준 확대 (구멍 안 가늠쇠)', iz)
y = 1460
for t in ('넣은 파일: geo_models/gun/k2c1_geo.json · lod/k2c1.json · textures/gun/{uv,lod,hud,slot}/k2c1.png · index/guns/k2c1.json · data/guns/k2c1_data.json',
          'display/guns/k2c1_display.json · animations/k2c1.animation.json (자리 파일, 5단계) · tacz_tags/.../allow_attachments/k2c1.json · lang ko/en',
          f"수치: 피해 {dat['bullet']['damage']} (32칸) / 6.5 / 5 · 방어 무시 0.25 · 머리 ×1.5 → 감염 인간 머리 1발 · 흉부 3발 · 탄속 {dat['bullet']['speed']} · 무게 {dat['weight']}kg",
          '부착물: 조준경 · 총구 · 앞손잡이 · 레이저 · 확장 탄창(40/50/60) · 격자 크기: 소총 기본 4×2 · 얻는 법: 전리품 (제작법 없음) · 소리: 지금은 TaCZ M4A1 소리 id 를 가리킴'):
    d.text((30, y), t, font=F, fill=(40, 40, 40)); y += 34
img.save('/mnt/user-data/outputs/K2C1_모델확인.png'); print('ok')

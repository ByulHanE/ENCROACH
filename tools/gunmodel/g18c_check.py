"""글록 18C 4단계 — 총기 팩에 넣은 모델 확인 그림 (요구 #302)."""
import sys, glob, json
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp, V_right
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 20); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
G = f'{A}/geo_models/gun/g18c_geo.json'; T = f'{A}/textures/gun/uv/g18c.png'
GL = f'{A}/geo_models/gun/lod/g18c.json'; TL = f'{A}/textures/gun/lod/g18c.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3')
BG = (232, 228, 216); SKY = (118, 140, 160, 255)
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
nc = sum(len(b.get('cubes', [])) for b in g['bones']); nl = sum(len(b.get('cubes', [])) for b in json.load(open(GL))['minecraft:geometry'][0]['bones'])
dat = json.load(open(f'{D}/data/guns/g18c_data.json'))
img = Image.new('RGB', (1860, 1680), BG); d = ImageDraw.Draw(img)
d.text((30, 18), '글록 18C 기관권총 — 총기 팩에 넣은 모델 확인 (4단계)', font=FT, fill=(25, 25, 25))
d.text((30, 64), f'encroach_gun:g18c · 큐브 {nc} (저해상 {nl}) · 텍스처 512px (4 px/단위, 권총이라 2배) · 9mm 19발 · 1200rpm · 연발/단발 · 동작은 5단계 (지금은 TaCZ 기본 권총 동작)', font=F, fill=(70, 70, 70))
def box(x, y, t, im): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
bg = BG + (255,)
box(30, 100, '① 입체', render(G, T, V_persp(-35, 18), W=600, H=360, hide=HIDE, bg=bg)[0])
box(640, 100, '② 확장 탄창 33발', render(G, T, V_persp(-35, 18), W=600, H=360, bg=bg,
    hide=tuple(h for h in HIDE if h not in ('mag_extended_3')) + ('mag_standard', 'sight'))[0])
box(1250, 100, '③ 왼쪽 뒤 (조정간)', render(G, T, V_persp(140, 18), W=580, H=360, hide=HIDE, bg=bg, light=(0.4, 0.8, 0.45))[0])
box(30, 520, '④ 1인칭 (팔 없이, 대기 시점 idle_view)', render_cam(G, T, P['idle_view'], fov=60, W=880, H=495, hide=HIDE, bg=SKY))
box(940, 520, '⑤ 조준 (iron_view: 가늠자 U 홈 → 가늠쇠 흰 점)', render_cam(G, T, P['iron_view'], fov=40, W=880, H=495, hide=HIDE, bg=SKY))
tex = Image.open(T).convert('RGBA'); bb = tex.getbbox(); tex = tex.crop((0, 0, 512, bb[3]))
tex = tex.resize((360, int(360 * tex.height / 512)), Image.NEAREST)
d.text((30, 1070), f'⑥ 텍스처 512 (사용 {bb[3]}줄)', font=FL, fill=(30, 30, 30)); img.paste(Image.new('RGB', tex.size, (200, 196, 186)), (30, 1106)); img.paste(tex, (30, 1106), tex)
d.text((420, 1070), '⑦ 아이콘 (4배)', font=FL, fill=(30, 30, 30))
s = Image.open(f'{A}/textures/gun/slot/g18c.png').convert('RGBA').resize((256, 256), Image.NEAREST)
img.paste(Image.new('RGB', (256, 256), (139, 139, 139)), (420, 1106)); img.paste(s, (420, 1106), s)
d.text((700, 1070), '⑧ HUD', font=FL, fill=(30, 30, 30))
hud = Image.open(f'{A}/textures/gun/hud/g18c.png').convert('RGBA').resize((384, 128))
img.paste(Image.new('RGB', (384, 128), (40, 40, 44)), (700, 1106)); img.paste(hud, (700, 1106), hud)
box(1110, 1070, '⑨ 저해상', render(GL, TL, V_persp(-35, 18), W=320, H=220, hide=HIDE, bg=bg)[0])
iz = render_cam(G, T, P['iron_view'], fov=40, W=900, H=600, hide=HIDE, bg=SKY).crop((250, 120, 650, 420))
box(1450, 1070, '⑩ 조준 확대 (U 홈 안 가늠쇠)', iz)
y = 1460
for t in ('넣은 파일: geo_models/gun/g18c_geo.json · lod/g18c.json · textures/gun/{uv,lod,hud,slot}/g18c.png · index/guns/g18c.json · data/guns/g18c_data.json',
          'display/guns/g18c_display.json · tacz_tags/.../allow_attachments/g18c.json · lang ko/en (1인칭 동작 파일은 5단계)',
          f"수치: 피해 {dat['bullet']['damage']} (18칸 7 · 45칸 5 · 그 뒤 4) · 머리 ×1.5 · 탄속 {dat['bullet']['speed']} · 장전 1.05 / 1.63초 · 꺼내기 0.32 · 무게 {dat['weight']}kg (TaCZ 글록 17 수치 기준)",
          '부착물: 권총 조준기 · 권총 총구 · 가벼운 확장 탄창(24/31/33) · 권총 레이저 · 격자 크기: 권총 기본 2×1 · 얻는 법: 전리품 (제작법 없음) · 소리: TaCZ 글록 17 소리 id'):
    d.text((30, y), t, font=F, fill=(40, 40, 40)); y += 34
img.save('/mnt/user-data/outputs/글록18C_모델확인.png'); print('ok')

"""철관 저격총 PR-7 모델링 단계 — 총기 팩에 넣은 모델 확인 그림."""
import sys, glob, json
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, render_cam, V_persp, V_right
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 20); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
G = f'{A}/geo_models/gun/pr7_geo.json'; T = f'{A}/textures/gun/uv/pr7.png'
GL = f'{A}/geo_models/gun/lod/pr7.json'; TL = f'{A}/textures/gun/lod/pr7.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
BG = (232, 228, 216); SKY = (118, 140, 160, 255)
OPEN = {'cap_rear': {'rot': [110, 0, 0]}, 'cap_front': {'rot': [-110, 0, 0]}}
g = json.load(open(G))['minecraft:geometry'][0]; P = {b['name']: b['pivot'] for b in g['bones']}
nc = sum(len(b.get('cubes', [])) for b in g['bones']); nl = sum(len(b.get('cubes', [])) for b in json.load(open(GL))['minecraft:geometry'][0]['bones'])
dat = json.load(open(f'{D}/data/guns/pr7_data.json'))
img = Image.new('RGB', (1860, 1720), BG); d = ImageDraw.Draw(img)
d.text((30, 18), '철관 저격총 PR-7 — 총기 팩에 넣은 모델 확인 (모델링 단계)', font=FT, fill=(25, 25, 25))
d.text((30, 64), f'encroach_gun:pr7 · 큐브 {nc} (저해상 {nl}) · 텍스처 1024px (나무결) · .308 단발 · 분당 40 · 조준경 4배 · 동작은 다음 단계', font=F, fill=(70, 70, 70))
def box(x, y, t, im): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
bg = BG + (255,)
box(30, 100, '① 입체', render(G, T, V_persp(-35, 18), W=880, H=360, hide=HIDE, bg=bg)[0])
box(940, 100, '② 노리쇠 열기 (손잡이 들고 뒤로) · 렌즈 덮개 젖힘', render(G, T, V_persp(-35, 18), W=880, H=360, hide=HIDE, bg=bg,
    pose={**OPEN, 'bolt_rotate': {'rot': [0, 0, 70]}, 'bolt': {'pos': [0, 0, 4.2]}})[0])
box(30, 520, '③ 1인칭 (팔 없이, 대기 시점 idle_view)', render_cam(G, T, P['idle_view'], fov=60, W=880, H=495, hide=HIDE, bg=SKY))
box(940, 520, '④ 조준 (iron_view: 접안렌즈 뒤 — 게임에선 이때 조준경 화면이 덮음)', render_cam(G, T, P['iron_view'], fov=40, W=880, H=495, hide=HIDE, bg=SKY, pose=OPEN))
tex = Image.open(T).convert('RGBA'); bb = tex.getbbox(); tex = tex.crop((0, 0, tex.width, bb[3]))
tex = tex.resize((360, max(1, int(360 * tex.height / tex.width))), Image.NEAREST)
d.text((30, 1070), f'⑤ 텍스처 1024 (사용 {bb[3]}줄)', font=FL, fill=(30, 30, 30)); img.paste(Image.new('RGB', tex.size, (200, 196, 186)), (30, 1106)); img.paste(tex, (30, 1106), tex)
d.text((420, 1070), '⑥ 아이콘 (4배)', font=FL, fill=(30, 30, 30))
s = Image.open(f'{A}/textures/gun/slot/pr7.png').convert('RGBA').resize((256, 256), Image.NEAREST)
img.paste(Image.new('RGB', (256, 256), (139, 139, 139)), (420, 1106)); img.paste(s, (420, 1106), s)
d.text((700, 1070), '⑦ HUD', font=FL, fill=(30, 30, 30))
hud = Image.open(f'{A}/textures/gun/hud/pr7.png').convert('RGBA').resize((384, 128))
img.paste(Image.new('RGB', (384, 128), (40, 40, 44)), (700, 1106)); img.paste(hud, (700, 1106), hud)
box(1110, 1070, '⑧ 저해상', render(GL, TL, V_persp(-35, 18), W=320, H=220, hide=HIDE, bg=bg)[0])
sc = Image.open('/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/pr7/scope.png').convert('RGBA')
view = render_cam(G, T, P['iron_view'], fov=40 / 4, W=1024, H=1024, hide=HIDE, bg=(110, 140, 90, 255)) if False else Image.new('RGBA', (1024, 1024), (104, 132, 92, 255))
view.alpha_composite(sc); view = view.resize((340, 340))
box(1460, 1070, '⑨ 조준경 화면 (4배)', view)
y = 1480
for t in ('넣은 파일: geo_models/gun/pr7_geo.json · lod/pr7.json · textures/gun/{uv,lod,hud,slot}/pr7.png · index/guns/pr7.json · data/guns/pr7_data.json · display/guns/pr7_display.json',
          'animations/pr7.animation.json (자리 파일, 동작 단계에서 채움) · recipe/gun/pr7.json · allow_attachments/pr7.json (없음) · lang ko/en · textures/gui/pr7/scope.png',
          f"수치: 피해 {dat['bullet']['damage']} (60칸) / 15 / 11 · 방어 무시 0.3 · 머리 ×2 · 관통 2 · 탄속 {dat['bullet']['speed']} · 무게 {dat['weight']}kg · 반동 위로 큼 · 허리 사격 부정확",
          '단발: 한 발 쏠 때마다 재장전(빗장 열기 → 한 발 → 닫기, 2.4초) · 120발 쓰면 망가짐(설정 pr7Durability) · 총기 제작대: 철 주괴 5 · 망원경 1 · 판자 2 · 실 2 · 격자 5×2',
          '소리: 지금은 TaCZ 볼트액션 소총 소리 id 를 가리킴 (파일 복사 없음) — 잠식 소리 파일을 주시면 바꿈'):
    d.text((30, y), t, font=F, fill=(40, 40, 40)); y += 34
img.save(sys.argv[1] if len(sys.argv) > 1 else '/tmp/pr7/철관저격총_모델확인.png'); print('ok')

"""의료품 6종 ④ 모델 확인 그림 — 팩에 들어간 geo · 텍스처 · 슬롯 아이콘 · 1인칭 대기 자세 · 데이터 · 부위 치료 · 전리품."""
import sys, json, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_persp
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
DT = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 17); FL = ImageFont.truetype(FB, 22); FT = ImageFont.truetype(FB, 32)
IDS = ['aseptic_bandage', 'army_bandage', 'tourniquet', 'hemostatic', 'splint', 'alu_splint']
FX = {'aseptic_bandage': '가벼운 출혈 1곳 멈춤', 'army_bandage': '가벼운 출혈 1곳 멈춤 (2회)', 'tourniquet': '팔 · 다리 심한 출혈 1곳 멈춤',
      'hemostatic': '어디든 심한 출혈 1곳 멈춤 (3회)', 'splint': '팔 · 다리 골절 1곳 고정', 'alu_splint': '팔 · 다리 골절 1곳 고정 (3회)'}
LOOT = {'aseptic_bandage': '약국 32 · 대피소 16 · 집 10 · ACR 10%', 'army_bandage': 'ACR 20 · 약국 14 · 대피소 8%', 'tourniquet': 'ACR 15 · 약국 10 · 대피소 5%',
        'hemostatic': 'ACR 10 · 약국 6 · 연구소 6%', 'splint': '약국 10 · 대피소 6 · 창고 4%', 'alu_splint': 'ACR 8 · 약국 5 · 창고 3%'}
SIZE = {'tourniquet': '1×2', 'hemostatic': '1×2', 'splint': '1×3'}
ko = json.load(open(f'{A}/lang/ko_kr.json'))
W_, H_ = 2400, 330 * 6 + 90
img = Image.new('RGB', (W_, H_), (232, 228, 216)); d = ImageDraw.Draw(img)
d.text((30, 20), '잠식 의료품 6종 — 팩에 넣은 모델 확인 (④)  ·  LR 소모품: lrtactical:consumable + ConsumableId encroach_gun:<id>  ·  전리품만 (제작법 없음)', font=FT, fill=(25, 25, 25))
for k, i in enumerate(IDS):
    y0 = 80 + k * 330
    d.rectangle([20, y0, W_ - 20, y0 + 318], outline=(150, 145, 130), width=2)
    geo, tex = f'{A}/geo_models/consumable/{i}_geo.json', f'{A}/textures/consumable/{i}_uv.png'
    sl = Image.open(f'{A}/textures/consumable/slot/{i}.png').resize((192, 192), Image.NEAREST)
    bg = Image.new('RGB', (200, 200), (139, 139, 139)); bg.paste(sl, (4, 4), sl); img.paste(bg, (40, y0 + 60))
    d.text((40, y0 + 270), '슬롯 아이콘', font=F, fill=(60, 60, 60))
    for j, (yaw, pitch) in enumerate(((35, 25), (-140, 30))):
        im, _, _ = render(geo, tex, V_persp(yaw, pitch), W=420, H=290, hide=('camera', 'views', 'lefthand', 'righthand'), bg=(232, 228, 216, 0))
        img.paste(im, (270 + j * 430, y0 + 20), im)
    fp = Image.open(f'/tmp/med6/fp_{i}_static_idle_0.png').resize((480, 270)); img.paste(fp, (1140, y0 + 24))
    d.text((1140, y0 + 296), '1인칭 들고 있기 (④ 기본 자세 · ⑤에서 실제 동작)', font=F, fill=(60, 60, 60))
    x = json.load(open(f'{DT}/index/consumable/{i}.json'))['data']
    g = json.load(open(geo)); nc = sum(len(b.get('cubes', [])) for b in g['minecraft:geometry'][0]['bones'])
    tw = g['minecraft:geometry'][0]['description']['texture_width']
    lines = [ko[f'encroach_gun.consumable.{i}.name'], f'id  encroach_gun:{i}',
             f"사용 {x['use_duration'] / 20:.1f}초 · {'누르고 있기' if x['use_mode'] == 'hold' else '한 번 누르면 계속'} · 쿨다운 {x['cooldown'] / 20:.1f}초",
             f"묶음 {x['stack_size']} · 횟수 {x['max_durability'] or 1} · 가방 {SIZE.get(i, '1×1')} 칸",
             f'부위 치료: {FX[i]}', f'전리품: {LOOT[i]}', f'큐브 {nc} · 텍스처 {tw}', '고칠 곳 없으면 쓰기 시작 안 됨']
    for n, t in enumerate(lines): d.text((1650, y0 + 22 + n * 34), t, font=FL if n == 0 else F, fill=(25, 25, 25) if n == 0 else (50, 50, 50))
img.save(sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/의료품6종/의료품6종_모델확인.png')
print('ok')

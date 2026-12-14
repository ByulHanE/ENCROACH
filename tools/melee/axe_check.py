"""나무 각목 4단계 — 팩에 넣은 파일로 확인 그림: 1인칭 대기 · 인벤토리 아이콘 · 격자 크기 · 툴팁 · 파일 목록."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '.')
PK = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
import builtins; builtins.PLANK_GEO = None
import os
os.environ.update(MELEE_TMP='/tmp/axe_pv', MELEE_GEO='/tmp/fire_axe/fire_axe_geo.json', MELEE_TEX='/tmp/fire_axe/fire_axe_uv.png')
import preview_melee as P, anim_axe as AX
from melee_anim import static_idle
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 34); MC = ImageFont.truetype(FP[0], 22)
W, H = 1900, 1180; img = Image.new('RGB', (W, H), (232, 228, 216)); d = ImageDraw.Draw(img)
d.text((30, 16), '근접무기 ② 소방도끼 — 4단계 모델 확인 (팩에 넣은 파일로 그림)', font=FT, fill=(25, 25, 25))
d.text((30, 62), '1인칭 대기 자세는 임시 — 동작 · 손 모양은 5단계에서 다듬음', font=F, fill=(120, 30, 30))
fr = P.frame(static_idle(AX.C), 0, 1100, 620).convert('RGB'); img.paste(fr, (30, 140)); d.text((30, 102), '① 1인칭 (FOV 70, 손 · 소매는 미리보기 색)', font=FL, fill=(30, 30, 30))
x0 = 1170
d.text((x0, 102), '② 인벤토리 아이콘 (64×64)', font=FL, fill=(30, 30, 30))
sl = Image.open(f'{PK}/assets/encroach_gun/textures/melee/slot/fire_axe.png').convert('RGBA')
bg = Image.new('RGBA', (64, 64), (139, 139, 139, 255)); bg.alpha_composite(sl); img.paste(bg.resize((256, 256), Image.NEAREST), (x0, 140))
slot = Image.new('RGBA', (36, 36), (139, 139, 139, 255)); s2 = sl.resize((32, 32), Image.LANCZOS); slot.alpha_composite(s2, (2, 2)); img.paste(slot.resize((72, 72), Image.NEAREST), (x0 + 290, 140))
d.text((x0 + 290, 218), '실제 크기 ×2', font=F, fill=(60, 60, 60))
d.text((x0, 420), '③ 격자 인벤토리 크기 2×4', font=FL, fill=(30, 30, 30))
cs = 44
for j in range(5):
    for i in range(6): d.rectangle([x0 + i * cs, 460 + j * cs, x0 + (i + 1) * cs - 2, 460 + (j + 1) * cs - 2], fill=(62, 66, 60), outline=(90, 96, 86))
d.rectangle([x0 + 1 * cs, 460, x0 + 3 * cs - 2, 460 + 4 * cs - 2], fill=(84, 92, 74), outline=(200, 190, 120), width=2)
ic = sl.rotate(45, expand=True, resample=Image.BICUBIC); ic = ic.crop(ic.getbbox()); r_ = min((2 * cs - 6) / ic.width, (4 * cs - 6) / ic.height); ic = ic.resize((int(ic.width * r_), int(ic.height * r_)), Image.LANCZOS)
img.paste(ic, (x0 + cs + (2 * cs - ic.width) // 2, 460 + (4 * cs - ic.height) // 2), ic)
# 툴팁 (마크 모양 흉내) — 이름 · 설명 + LR 이 붙이는 공격 줄
d.text((x0, 700), '④ 툴팁 (LR 이 공격 줄을 자동으로 붙임)', font=FL, fill=(30, 30, 30))
ko = json.load(open(f'{PK}/assets/encroach_gun/lang/ko_kr.json'))
lines = [(ko['encroach_gun.melee.fire_axe.name'], (255, 255, 255)), ('건물 비상함에 걸려 있던 새 소방도끼.', (170, 170, 170)), ('문짝도 감염체도 한 번에 쪼갠다.', (170, 170, 170)),
         ('Left: 6 dmg, 1.0 cd  (비스듬히 내려찍기)', (85, 255, 255)), ('Right: 9 dmg, 1.9 cd  (수직 내려찍기)', (85, 255, 255)), ('내구도 250 / 250', (170, 170, 170))]
tw = 620; th_ = 20 + 30 * len(lines)
d.rectangle([x0, 740, x0 + tw, 740 + th_], fill=(16, 2, 16)); d.rectangle([x0 + 3, 743, x0 + tw - 3, 737 + th_], outline=(80, 0, 160), width=3)
for i, (t, c) in enumerate(lines): d.text((x0 + 14, 750 + i * 30), t, font=MC, fill=c)
d.text((x0, 960), 'LR 에 한국어 번역이 없어 공격 줄은 영어로 나올 수 있음', font=F, fill=(120, 30, 30))
# 파일 목록
fl = ['assets/encroach_gun/geo_models/melee/fire_axe_geo.json  (큐브 93 · 뼈 14)', 'assets/encroach_gun/textures/melee/fire_axe_uv.png  (1024×1024)',
      'assets/encroach_gun/textures/melee/slot/fire_axe.png  (64×64)', 'assets/encroach_gun/display/melee/fire_axe.json  (상태 기계 lrtactical 기본)',
      'assets/encroach_gun/animations/melee/fire_axe.animation.json  (지금은 대기 · 이동만)', 'data/encroach_gun/index/melee/fire_axe.json  (공격력 6 · 내구도 250 · 이동 −6%)',
      '전리품 (제작법 없음): 도시 창고 상자 6% · 관공서 상자 8% — compat/MeleeLoot.java (LR 있을 때만)', 'lang ko/en: 소방도끼 · Fire Axe', 'ItemSize.java: 소방도끼 2×4']
d.text((30, 790), '⑤ 팩에 넣은 파일 (백업: encroach_gun_before_fire_axe_20261206)', font=FL, fill=(30, 30, 30))
for i, t in enumerate(fl): d.text((40, 830 + i * 34), '· ' + t, font=F, fill=(40, 40, 40))
img.save('/mnt/user-data/outputs/소방도끼_모델확인.png'); print('ok')

"""근접무기 12종 모델 확인 (4단계): 팩에 들어간 모델 사선 렌더 + 슬롯 아이콘(64px → 128) + 격자 · 얻는 곳."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
import m12_spec as SP
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 16); FL = ImageFont.truetype(FB, 20); FT = ImageFont.truetype(FB, 30)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float); BG = (232, 228, 216)
LOOT = {'box_cutter': '사무실 · 창고 · 집', 'sashimi': '집 · 아파트', 'cleaver': '집 · 아파트 · 냉장고', 'machete': '창고 · ACR 보급', 'claw_hammer': '창고 · 집 · 관공서',
        'pipe_wrench': '창고 · 관공서', 'frying_pan': '집 · 아파트 · 제작(철 4 · 막대기) · 상인 (요리 겸용)', 'sledgehammer': '창고 · 관공서', 'boxing_gloves': '창고 · 집 · 아파트',
        'sickle': '창고 · 집', 'pitchfork': '창고 · 집', 'wood_spear': '제작 (막대기 3 · 실 · 부싯돌)'}
ids = list(SP.W); CW, CH = 620, 330
img = Image.new('RGB', (30 + 3 * (CW + 10), 120 + 4 * (CH + 10)), BG); d = ImageDraw.Draw(img)
d.text((30, 16), '근접무기 12종 — 모델 확인 (4단계: 총기 팩에 넣은 모델 · 슬롯 아이콘 · 격자 · 얻는 곳)', font=FT, fill=(25, 25, 25))
d.text((30, 62), 'lrtactical:melee + MeleeWeaponId encroach_gun:<id> · 상태 기계 lrtactical:default_melee_state_machine · 수치 = 연구 시트 제안값 · 동작 · 소리는 5단계', font=F, fill=(120, 30, 30))
for k, wid in enumerate(ids):
    s = SP.get(wid); x0, y0 = 30 + (k % 3) * (CW + 10), 100 + (k // 3) * (CH + 10)
    d.rounded_rectangle([x0, y0, x0 + CW, y0 + CH], radius=10, fill=(246, 244, 238), outline=(200, 196, 186), width=2)
    G, T = f'{A}/geo_models/melee/{wid}_geo.json', f'{A}/textures/melee/{wid}_uv.png'
    V = rx_(25) @ ry_(-35) @ VL; Lt = 0.85 * V[2] + 0.45 * V[1] + 0.25 * V[0]
    im, _, _ = render(G, T, V, W=440, H=250, hide=('camera', 'views', 'positioning', 'lefthand', 'righthand'), bg=(246, 244, 238, 255), light=tuple(Lt))
    img.paste(im, (x0 + 8, y0 + 40), im)
    sl = Image.open(f'{A}/textures/melee/slot/{wid}.png').resize((128, 128), Image.NEAREST)
    d.rectangle([x0 + CW - 150, y0 + 50, x0 + CW - 14, y0 + 186], fill=(139, 139, 139), outline=(60, 60, 60))
    img.paste(sl, (x0 + CW - 146, y0 + 54), sl)
    d.text((x0 + 14, y0 + 8), f"{k + 1}. {s['ko']}", font=FL, fill=(25, 25, 25))
    d.text((x0 + CW - 150, y0 + 192), '슬롯 아이콘', font=F, fill=(60, 60, 60))
    gw, gh = s['grid']
    for i in range(gw):
        for j in range(gh): d.rectangle([x0 + CW - 150 + i * 14, y0 + 220 + j * 14 - (gh * 14 - 84 if gh > 6 else 0), x0 + CW - 138 + i * 14, y0 + 232 + j * 14], outline=(90, 90, 90))
    d.text((x0 + CW - 100, y0 + 220), f'격자 {gw}×{gh}', font=F, fill=(60, 60, 60))
    n = sum(len(b.get('cubes', [])) for b in json.load(open(G))['minecraft:geometry'][0]['bones'])
    d.text((x0 + 14, y0 + 296), f"큐브 {n} · 피해 {s['D']} · 쿨 {s['cd']}틱 · {LOOT[wid]}", font=F, fill=(60, 60, 60))
img.save('/mnt/user-data/outputs/근접무기12종/근접무기12종_모델확인.png'); print(img.size)

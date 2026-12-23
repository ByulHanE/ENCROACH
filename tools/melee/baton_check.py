"""곤봉 4종 — 4단계 모델 확인 (팩에 넣은 파일로 그림)."""
import os, sys, json, glob, subprocess
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 24); FT = ImageFont.truetype(FB, 34); FM = ImageFont.truetype(FP[0], 17)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
ko = json.load(open(f'{A}/lang/ko_kr.json'))
KS = [('wood_club', '1×3'), ('pipe_club', '1×3'), ('riot_baton', '1×3'), ('expandable_baton', '1×2')]
W, H = 1900, 1640; BG = (232, 228, 216)
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
d.text((30, 18), '근접무기 ⑥ 곤봉 4종 — 4단계 모델 확인 (팩에 넣은 파일로 그림)', font=FT, fill=(25, 25, 25))
d.text((30, 64), '한 손 무기 — 왼손은 크기 0 으로 숨김 · 1인칭 대기 자세는 임시(5단계에서 다듬음) · 백업: encroach_gun_before_batons_20261206', font=F, fill=(120, 30, 30))
for i, (k, grid) in enumerate(KS):
    x0, y0 = 30 + (i % 2) * 940, 110 + (i // 2) * 760
    env = dict(os.environ, BATON=k, MELEE_TMP='/tmp/bt_pv', MELEE_GEO=f'{A}/geo_models/melee/{k}_geo.json', MELEE_TEX=f'{A}/textures/melee/{k}_uv.png')
    subprocess.run([sys.executable, '-c', f"import sys; sys.path.insert(0,'.'); import anim_baton as A, preview_melee as P; P.frame(A.static_idle(A.C),0,880,495).save('/tmp/{k}/fp.png')"], env=env, check=True)
    name = ko[f'encroach_gun.melee.{k}.name']; desc = ko[f'encroach_gun.melee.{k}.desc']
    d.text((x0, y0), f'{name}  ({k})', font=FL, fill=(30, 30, 30))
    img.paste(Image.open(f'/tmp/{k}/fp.png'), (x0, y0 + 36))
    ic = Image.open(f'{A}/textures/melee/slot/{k}.png').resize((128, 128), Image.NEAREST)
    d.rectangle([x0, y0 + 545, x0 + 136, y0 + 681], fill=(139, 139, 139)); img.paste(ic, (x0 + 4, y0 + 549), ic)
    idx = json.load(open(f'{D}/index/melee/{k}.json'))['data']; al, ar = idx['attack']['attack_left'], idx['attack']['attack_right']
    dmg = idx['attributes']['generic.attack_damage'] + 1
    tx, ty = x0 + 160, y0 + 545
    d.rectangle([tx, ty, tx + 720, ty + 150], fill=(16, 0, 16), outline=(80, 0, 160), width=3)
    lines = [(name, (255, 255, 255)), (desc, (170, 170, 170)),
             (f'Left: {dmg:g} dmg, {al["cooldown"] / 20:g} cd  (빠른 내려치기)', (85, 255, 255)),
             (f'Right: {dmg * 1.5:g} dmg, {ar["cooldown"] / 20:g} cd  (찌르고 밀쳐내기)', (85, 255, 255)),
             (f'내구도 {idx["max_durability"]} / {idx["max_durability"]}   ·   격자 {grid}', (170, 170, 170))]
    for j, (t, c) in enumerate(lines): d.text((tx + 10, ty + 6 + j * 28), t, font=FM, fill=c)
img.save('/mnt/user-data/outputs/곤봉4종_모델확인.png'); print('ok')

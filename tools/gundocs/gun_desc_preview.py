"""잠식 총 5종 아이템 설명(툴팁) 미리보기 — 마크 툴팁 모양 흉내 (요구 #284)."""
import glob, json
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True)
F = ImageFont.truetype(FP[0], 21); FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0], 22)
R = 'src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
ko = json.load(open(f'{R}/lang/ko_kr.json'))
EXTRA = {'pipe_shotgun': [('내구도 24 / 24', (170, 170, 170))]}
GUNS = ['pipe_shotgun', 'pk9', 'javelin', 'm79', 'igla']
def wrap(t, w):
    out, cur = [], ''
    for ch in t:
        if F.getlength(cur + ch) > w and cur: out.append(cur); cur = ch.lstrip() if ch == ' ' else ch
        else: cur += ch
    return out + [cur] if cur else out
W = 1400; rows = []
for g in GUNS:
    lines = [(ko[f'encroach_gun.gun.{g}.name'], (255, 255, 255))] + [(l, (170, 170, 170)) for l in wrap(ko[f'encroach_gun.gun.{g}.desc'], 820)] + EXTRA.get(g, [])
    rows.append((g, lines))
H = 2000
img = Image.new('RGB', (W, H), (52, 60, 48)); d = ImageDraw.Draw(img)
d.text((30, 10), '아이템 설명(툴팁) 미리보기 — 바뀐 설명 5종', font=FB, fill=(235, 235, 220))
y = 50
for g, lines in rows:
    s = Image.open(f'{R}/textures/gun/slot/{g}.png').convert('RGBA').resize((96, 96), Image.NEAREST)
    d.rectangle([30, y, 30 + 104, y + 104], fill=(139, 139, 139)); img.paste(s, (34, y + 4), s)
    x = 170; w = 860; h = 22 + 30 * len(lines)
    d.rectangle([x, y, x + w, y + h], fill=(16, 2, 16)); d.rectangle([x + 3, y + 3, x + w - 3, y + h - 3], outline=(80, 0, 160), width=3)
    for i, (t, c) in enumerate(lines): d.text((x + 16, y + 10 + i * 30), t, font=F, fill=c)
    y += max(h, 104) + 26
img = img.crop((0, 0, 1060, y)); img.save('/mnt/user-data/outputs/총기_설명_미리보기.png'); print('ok')

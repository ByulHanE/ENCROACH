"""④ 재블린 텍스처 확인 시트."""
import sys; sys.path.insert(0, __file__.rsplit('/', 1)[0])
from render import *
from PIL import Image, ImageDraw, ImageFont
import glob, numpy as np
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FPB = [f for f in FP if 'Bold' in f] or FP
F = ImageFont.truetype(FP[0], 20); FB = ImageFont.truetype(FPB[0], 28); FT = ImageFont.truetype(FPB[0], 36)
D = '/tmp/jv'; G = f'{D}/jav_geo.json'; T = f'{D}/jav_tex.png'
hide = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
W = 1900; BG = (232, 228, 216)
img = Image.new('RGB', (W, 3200), BG); d = ImageDraw.Draw(img)
d.text((40, 20), '④ 텍스처 확인 — FGM-148 재블린', font=FT, fill=(25, 25, 25))
d.text((40, 70), '올리브 유리섬유(감긴 결 · 얼룩 · 아래쪽 흙먼지) · 회색 폼(알갱이 · 구멍) · 무광 검정 조준 장치 · 누빔 패드 · 천 테이프 · 렌즈 코팅 — 글씨 · 번호는 모두 지어낸 것', font=F, fill=(70, 70, 70))
y = 110
for t, V in (('① 오른쪽 면', V_right()), ('② 왼쪽 면', V_left())):
    d.text((40, y), t, font=FB, fill=(30, 30, 30)); y += 40
    r, _, _ = render(G, T, V, W=1820, H=560, hide=hide, bg=BG + (255,)); img.paste(r, (40, y)); y += 570
d.text((40, y), '③ 입체 보기', font=FB, fill=(30, 30, 30)); y += 40
for i, (yaw, pit) in enumerate([(-35, 18), (150, 15)]):
    r, _, _ = render(G, T, V_persp(yaw, pit), W=900, H=520, hide=hide, bg=BG + (255,)); img.paste(r, (40 + i * 930, y))
y += 530
d.text((40, y), '④ 조준 장치 가까이 (앞 · 왼쪽 / 위)', font=FB, fill=(30, 30, 30)); y += 40
for i, (yaw, pit) in enumerate([(-125, 12), (-60, 55)]):
    r, _, _ = render(G, T, V_persp(yaw, pit), W=900, H=620, scale=None, hide=hide + ('mag_standard', 'bullet_in_mag'), bg=BG + (255,)); img.paste(r, (40 + i * 930, y))
y += 630
d.text((40, y), '⑤ 멀리서 보는 모델 (LOD 256²)', font=FB, fill=(30, 30, 30)); y += 40
r, _, _ = render(f'{D}/jav_lod.json', f'{D}/jav_lod_tex.png', V_persp(-35, 18), W=600, H=320, hide=hide, bg=BG + (255,)); img.paste(r, (40, y))
tex = Image.open(T).convert('RGBA').resize((320, 320), Image.NEAREST); img.paste(tex, (700, y), tex); d.text((1030, y), '텍스처 1024² (축소)', font=F, fill=(70, 70, 70))
y += 340
img = img.crop((0, 0, W, y)); img.save(sys.argv[1] if len(sys.argv) > 1 else f'{D}/tex_sheet.png'); print(img.size)

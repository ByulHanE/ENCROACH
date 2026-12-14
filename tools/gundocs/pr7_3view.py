"""철관 저격총 PR-7 3차 — 모델 3면도 + 콘셉트 비교 (모델링 단계 검수용)."""
import sys, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, '/home/claude/encroach/tools/gundocs')
from render import render, V_right, V_left, V_top, V_front, V_persp
import pr7v4_concept as CC

OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pr7/철관저격총_3면도.png'
G = '/tmp/pr7/pr7_geo.json'; T = '/tmp/pr7/pr7_geo_tex.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand', 'bullet_in_barrel')
OPEN = {'cap_rear': {'rot': [110, 0, 0]}, 'cap_front': {'rot': [-110, 0, 0]}}
BOLT = {'bolt_rotate': {'rot': [0, 0, 70]}, 'bolt': {'pos': [0, 0, 4.2]}}
BG = (234, 230, 220)
S = 16.0; SC = S / 0.47
def mdl(V, w, h, sc=SC, pose=None):
    im, _, _ = render(G, T, V, W=w, H=h, scale=sc, hide=HIDE, bg=(0, 0, 0, 0), pose=pose, outline=False)
    return im.crop(im.getbbox())
def con(im): return im.crop(im.getbbox())

W, H = 2100, 3260
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 30): d.line([(x, 0), (x, H)], fill=(226, 222, 211))
for y in range(0, H, 30): d.line([(0, y), (W, y)], fill=(226, 222, 211))
F = '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'; FR = '/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc'
FT = ImageFont.truetype(F, 40); FH = ImageFont.truetype(F, 28); FS = ImageFont.truetype(FR, 21); FK = ImageFont.truetype(F, 20)
import json
nc = sum(len(b.get('cubes', [])) for b in json.load(open(G))['minecraft:geometry'][0]['bones'])
d.text((40, 26), '잠식 총기 3면도 — 철관 저격총 PR-7 · 4차 모델 (갱단 개조 군용 저격총 · 콘셉트 그대로 옮김)', font=FT, fill=(28, 28, 28))
d.text((40, 80), f'위: 콘셉트 그림 · 아래: 실제 모델 렌더 (게임과 같은 큐브 · 텍스처 1024) · 큐브 {nc} · 곡선은 pr7v4_design.py 하나로 같이 씀', font=FS, fill=(70, 66, 60))
def head(x, y, t): d.text((x, y), t, font=FH, fill=(30, 30, 30))
def tag(x, y, t, c=(90, 90, 90)): d.text((x, y), t, font=FK, fill=c)
def paste(im, x, y): img.paste(im, (int(x), int(y)), im)
R_c = con(CC.finish(CC.side_view(S * CC.SS, side='R')))
L_c = con(CC.finish(CC.side_view(S * CC.SS, side='L')).transpose(Image.FLIP_LEFT_RIGHT))
T_c = con(CC.finish(CC.top_view(S * CC.SS)))
F_c = con(CC.finish(CC.front_view(30 * CC.SS)))
y = 130
for title, cim, mim in (('① 오른쪽 면', R_c, mdl(V_right(), 2000, 500)), ('② 왼쪽 면', L_c, mdl(V_left(), 2000, 500)), ('③ 위에서 (오른쪽 = 아래)', T_c, mdl(V_top(), 2000, 260))):
    head(40, y, title); y += 44
    tag(40, y, '콘셉트'); paste(cim, 120, y); y += cim.height + 16
    tag(40, y, '모델', (160, 40, 30)); paste(mim, 120, y); y += mim.height + 40
head(40, y, '④ 앞에서 (왼쪽 콘셉트 · 오른쪽 모델)'); y += 44
paste(F_c, 120, y); fm = mdl(V_front(), 600, 900, sc=30 / 0.47); paste(fm, 120 + F_c.width + 80, y)
yy = y
def fit(im, w): return im.resize((w, int(im.height * w / im.width)), Image.LANCZOS) if im.width > w else im
p1 = fit(mdl(V_persp(-35, 18), 2400, 1000, sc=15.5 / 0.47), 1240); head(820, yy - 44, '⑤ 입체'); paste(p1, 820, yy)
p2 = fit(mdl(V_persp(-35, 18), 2400, 1000, sc=15.5 / 0.47, pose={**OPEN, **BOLT}), 1240); head(820, yy + p1.height + 20, '⑥ 렌즈 덮개 젖힘 · 노리쇠 열림'); paste(p2, 820, yy + p1.height + 64)
y = max(y + max(F_c.height, fm.height), yy + p1.height + 64 + p2.height) + 30
d.text((40, y), '마감: 나무 가장자리는 외곽선을 따라 기운 둥근 막대로 덮어 계단 없음 · 쇠 부품 32각 / 끈 묶음 · 바퀴 칠 · 사살 표시 · 새김 · 구멍은 텍스처 / 노리쇠 · 덮개 · 방아쇠 · 양각대는 따로 움직이는 뼈', font=FS, fill=(60, 56, 50))
img = img.crop((0, 0, W, min(H, y + 60))); img.save(OUT); print(OUT, img.size)

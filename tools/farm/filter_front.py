"""정수 필터 정면도 (앞에서 똑바로) — 연결 자리 확인용: 배출구 · 주입구가 Create 파이프 자리(블록 면 가운데 4~12)와 맞는지 점선으로 표시 (12/9 · 64)"""
import json, sys
from PIL import Image, ImageDraw, ImageFont
A = '/home/claude/encroach/src/main/resources/assets/encroach'
M = json.load(open(f'{A}/models/block/water_purifier.json'))
def avg(t):
    im = Image.open(f'{A}/textures/{t.split(":")[1]}.png').convert('RGBA'); px = list(im.get_flattened_data() if hasattr(im, 'get_flattened_data') else im.getdata())
    w = max(1, sum(p[3] for p in px)); return tuple(int(sum(p[i] * p[3] for p in px) / w) for i in range(3)), sum(p[3] for p in px) / len(px) / 255
COL = {k: avg(v) for k, v in M['textures'].items()}
S, OX, OY = 14, 40 + 16 * 14, 60 + 34 * 14          # 모델 x −16~32 · y 0~32 → 화면
def R(x0, y0, x1, y1): return (OX + x0 * S, OY - y1 * S, OX + x1 * S, OY - y0 * S)
im = Image.new('RGB', (48 * S + 80, 34 * S + 140), (64, 86, 60)); d = ImageDraw.Draw(im, 'RGBA')
els = sorted(M['elements'], key=lambda e: -e['from'][2])           # 뒤 → 앞
for e in els:
    if 'north' not in e['faces']: continue
    c, a = COL[e['faces']['north']['texture'][1:]]
    sh = 1.0 if e['from'][2] <= 0.7 else 0.82
    d.rectangle(R(e['from'][0], e['from'][1], e['to'][0], e['to'][1]), fill=tuple(int(v * sh) for v in c) + (int(255 * max(0.35, a)),), outline=(0, 0, 0, 60))
for bx in (-16, 0, 16, 32): d.line([(OX + bx * S, OY), (OX + bx * S, OY - 32 * S)], fill=(255, 255, 255, 50))
for by in (0, 16, 32): d.line([(OX - 16 * S, OY - by * S), (OX + 32 * S, OY - by * S)], fill=(255, 255, 255, 50))
def dash(x0, y0, x1, y1, col):
    r = R(x0, y0, x1, y1)
    for i in range(int(r[0]), int(r[2]), 10): d.line([(i, r[1]), (min(i + 5, r[2]), r[1])], fill=col, width=3); d.line([(i, r[3]), (min(i + 5, r[2]), r[3])], fill=col, width=3)
    for i in range(int(r[1]), int(r[3]), 10): d.line([(r[0], i), (r[0], min(i + 5, r[3]))], fill=col, width=3); d.line([(r[2], i), (r[2], min(i + 5, r[3]))], fill=col, width=3)
dash(20, 4, 28, 12, (255, 230, 60, 255))                            # Create 파이프가 붙는 자리 (오른쪽 앞 아래칸 면 가운데)
try: f = ImageFont.truetype('/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf', 20)
except Exception: f = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 20)
d.text((20, 14), '정수 필터 정면 — 노란 점선 = Create 파이프 · 탱크가 붙는 자리 (블록 면 가운데)', font=f, fill=(255, 255, 255))
d.text((OX + 17 * S, OY + 14), '↑ 맑은 물 배출구', font=f, fill=(255, 230, 60))
d.text((OX - 16 * S, OY + 14), '왼쪽 원수 탱크', font=f, fill=(220, 220, 220)); d.text((OX + 1 * S, OY + 14), '톱니 자리', font=f, fill=(220, 220, 220))
im.save(sys.argv[1]); print(sys.argv[1])

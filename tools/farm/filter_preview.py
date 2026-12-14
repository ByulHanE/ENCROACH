"""정수 필터 큰 구조물 미리보기 (아이소 · 앞 오른쪽 위에서) — 모델 JSON 을 그대로 읽어 그림 + 물 · 톱니"""
import json, sys
from PIL import Image, ImageDraw, ImageFont
import glob
A = '/home/claude/encroach/src/main/resources/assets/encroach'
M = json.load(open(f'{A}/models/block/water_purifier.json'))
TEX = {k: v.split(':')[1] for k, v in M['textures'].items()}
def avg(t):
    im = Image.open(f'{A}/textures/{t}.png').convert('RGBA'); px = list(im.getdata())
    a = sum(p[3] for p in px) / len(px); s = [sum(p[i] * p[3] for p in px) / max(1, sum(p[3] for p in px)) for i in range(3)]
    return tuple(int(v) for v in s), a / 255
COL = {k: avg(v) for k, v in TEX.items()}
S = 7.0
def P(x, y, z):                                                       # 모델 좌표 → 화면 (u = x, w = −z)
    u, w = x, -z
    return (470 + (u - w) * 0.866 * S, 470 + (u + w) * 0.5 * S - y * S)
def faces(fr, to):
    x0, y0, z0 = fr; x1, y1, z1 = to
    return {'up': [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)],
            'north': [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)],
            'east': [(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)]}
SH = {'up': 1.0, 'north': 0.82, 'east': 0.66}
def render(fill, clean, on, cog=True):
    im = Image.new("RGBA", (900, 720), (70, 92, 64, 255))
    items = []
    for e in M['elements']:
        fr, to = e['from'], e['to']
        for fn, pts in faces(fr, to).items():
            if fn not in e['faces']: continue
            t = e['faces'][fn]['texture'][1:]
            c, a = COL[t]
            depth = (fr[0] + to[0]) / 2 - (fr[2] + to[2]) / 2 + (fr[1] + to[1]) / 2 * 0.5
            items.append((depth, pts, tuple(int(v * SH[fn]) for v in c) + (int(255 * (0.35 if t == 'glass' else 1.0)),)))
    def water(fr, to, col):
        for fn, pts in faces(fr, to).items():
            depth = (fr[0] + to[0]) / 2 - (fr[2] + to[2]) / 2 + (fr[1] + to[1]) / 2 * 0.5 - 0.01
            items.append((depth, pts, tuple(int(v * SH[fn]) for v in col[:3]) + (col[3],)))
    DIRTY, FILT, CLEAN = (88, 122, 140, 220), (112, 160, 200, 220), (74, 168, 240, 230)
    if fill > 0: water((-14, 2.5, 2), (-2, 2.5 + 25.8 * fill, 30), DIRTY)
    if clean > 0: water((18.5, 19, 3.5), (30.5, 19 + 10.8 * clean, 27.5), CLEAN)
    if on:
        water((-1.4, 26.2, 21.7), (1.9, 27.8, 23.3), DIRTY); water((14.1, 6.2, 21.7), (18.4, 7.8, 23.3), FILT)
        water((26.7, 16.6, 23.7), (28.3, 18.9, 25.3), CLEAN); water((28.2, 7.5, 0.7), (29.8, 19, 2.3), CLEAN)
    if cog:                                                                # Create 톱니 (앞, y6.5~9.5)
        for i in range(8):
            import math
            a = i * math.pi / 8
            cx, cz = 8, 8
            dx, dz = math.cos(a) * 9, math.sin(a) * 9
            water((cx - abs(dx) - 1.5 if abs(dx) > 1 else cx - 1.5, 6.5, cz - abs(dz) - 1.5 if abs(dz) > 1 else cz - 1.5), (cx + abs(dx) + 1.5 if abs(dx) > 1 else cx + 1.5, 9.5, cz + abs(dz) + 1.5 if abs(dz) > 1 else cz + 1.5), (150, 110, 60, 255))
        water((4, 6, 4), (12, 10, 12), (110, 80, 44, 255))
    items.sort(key=lambda t: t[0])
    for _, pts, c in items:
        lay = Image.new('RGBA', im.size, (0, 0, 0, 0)); ImageDraw.Draw(lay).polygon([P(*p) for p in pts], fill=c, outline=(0, 0, 0, 40))
        im = Image.alpha_composite(im, lay)
    return im
if __name__ == '__main__':
    fr = glob.glob('/usr/share/fonts/**/*CJK*Regular*', recursive=True)[0]
    f = ImageFont.truetype(fr, 20); ft = ImageFont.truetype(fr, 24)
    a = render(0.25, 0.0, False); b = render(0.8, 0.7, True)
    W = Image.new("RGB", (1800, 830), (36, 40, 44)); d = ImageDraw.Draw(W)
    W.paste(a.convert('RGB'), (0, 60)); W.paste(b.convert('RGB'), (900, 60))
    d.text((16, 12), '정수 필터 큰 구조물 (가로 3 · 깊이 2 · 높이 2 칸) — 왼쪽 원수 탱크 · 가운데 톱니 · 여과탑 · 오른쪽 역삼투 막 · 맑은 물 탱크', font=ft, fill=(240, 240, 240))
    d.text((30, 785), '멈춤 (물 25%, 회전 없음)', font=f, fill=(225, 225, 225)); d.text((930, 785), '정수 중 (물 80% · 투명관 물 흐름 · 맑은 물 탱크 차오름)', font=f, fill=(225, 225, 225))
    W.save(sys.argv[1])

"""오브젝트 배치 미리보기: 층별 입체 잘라 보기 (오브젝트 = 종류별 색 상자) + 위에서 본 배치도 (앞 방향 화살표)"""
import os, sys, numpy as np
from PIL import Image, ImageDraw, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_place, ic_shell_view as SV, ic_shell
from ic_plan import *

CAT = [  # (키 조각, 이름, 색)
    ('stairs', '계단', (70, 70, 74)), ('escalator', '에스컬레이터', (70, 70, 74)), ('kit_rack', 'IDEA 랙', (235, 140, 40)), ('kit_oli', 'OLI 랙', (225, 100, 30)),
    ('kit_gondola', '곤돌라', (110, 165, 225)), ('kit_', '벽 선반 · 진열장 · 난간', (215, 205, 120)), ('car_', '차량', (200, 60, 60)), ('container', '컨테이너', (60, 120, 175)),
    ('sandbag', '진지 · 방벽', (175, 155, 100)), ('jersey', '진지 · 방벽', (175, 155, 100)), ('shop_sign', '가게 간판', (255, 70, 220)), ('arcade', '게임기', (150, 80, 230)),
    ('claw', '게임기', (150, 80, 230)), ('box_pile', '잡동사니', (150, 110, 70)), ('pallet', '잡동사니', (150, 110, 70)), ('cart', '잡동사니', (150, 110, 70)),
    ('fallen', '잡동사니', (150, 110, 70)), ('trash', '잡동사니', (150, 110, 70)), ('drum', '잡동사니', (150, 110, 70)), ('supply', '잡동사니', (150, 110, 70)),
    ('', '매장 가구 · 기타', (40, 185, 160))]
def cat(key):
    for k, n, c in CAT:
        if k in key: return n, c

def main():
    pl = ic_place.Placer().run()
    V = SV.V.copy(); pal = list(SV.PAL); rgb = [tuple(r) for r in SV.RGB]
    def pid(col):
        name = 'obj:%d_%d_%d' % col
        if name not in pal: pal.append(name); rgb.append(col)
        return pal.index(name)
    for e in pl.out:
        x0, z0, fw, fd = e['rect']; n, col = cat(e['key'])
        front = tuple(min(255, int(c * 1.35 + 30)) for c in col)
        for x in range(x0, x0 + fw):
            for z in range(z0, z0 + fd):
                fr = {'N': z == z0, 'S': z == z0 + fd - 1, 'E': x == x0 + fw - 1, 'W': x == x0}[e['front']]
                for y in range(e['y'], e['y'] + e['h']):
                    yi = y - SV.Y0
                    if 0 <= yi < V.shape[0] and 0 <= x < V.shape[2] and 0 <= z < V.shape[1]: V[yi, z, x] = pid(front if fr else col)
    SV.V = V; SV.RGB = np.array(rgb, float); SV.PAL = pal
    out = os.path.join(HERE, 'results')
    for name, cut, t in (('12_배치_1층.png', 8, '오브젝트 배치 — 1층 (y 8 위 제거 · 밝은 면 = 앞)'), ('13_배치_2층.png', 18, '오브젝트 배치 — 2층 (y 18 위 제거)'),
                         ('14_배치_지하.png', -2, '오브젝트 배치 — 지하 주차장 (y -2 위 제거)')):
        im = SV.render(cut, title=t); im.save(os.path.join(out, name)); print(name)
    # 위에서 본 배치도 (5px/칸 · 화살표 = 앞)
    f = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 22, index=1)
    fs = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc', 15, index=1)
    S = 5
    P = ic_shell.load_all(); planes = {'1층': (pl.f1, 0), '2층': (pl.f2, 10), '지하': (pl.b1, -8)}
    for fname, (cls, y0) in planes.items():
        im = Image.new('RGB', (W * S + 230, H * S + 60), (250, 250, 248)); d = ImageDraw.Draw(im)
        colmap = {OUT: (250, 250, 248), WALL: (40, 40, 44), CLOSED: (120, 120, 128), FLOOR: (232, 232, 226), GDOOR: (90, 200, 230), SHUT: (230, 130, 60), DOOR: (200, 160, 100), VOID: (200, 160, 210), UNK: (255, 0, 255)}
        arr = np.zeros((H, W, 3), np.uint8)
        for k, c in colmap.items(): arr[cls == k] = c
        im.paste(Image.fromarray(arr).resize((W * S, H * S), Image.NEAREST), (0, 50))
        cnt = 0
        for e in pl.out:
            lv = 0 if -1 < e['y'] < 10 else (10 if e['y'] >= 10 else -8)
            if lv != y0: continue
            cnt += 1
            x0, z0, fw, fd = e['rect']; n, col = cat(e['key'])
            d.rectangle((x0 * S, 50 + z0 * S, (x0 + fw) * S - 1, 50 + (z0 + fd) * S - 1), fill=col, outline=(20, 20, 20))
            cx, cz = (x0 + fw / 2) * S, 50 + (z0 + fd / 2) * S
            dx, dz = {'N': (0, -1), 'S': (0, 1), 'E': (1, 0), 'W': (-1, 0)}[e['front']]
            L = min(fw, fd) * S / 2 + 2
            d.line((cx, cz, cx + dx * L, cz + dz * L), fill=(255, 255, 255), width=2)
            d.ellipse((cx + dx * L - 2, cz + dz * L - 2, cx + dx * L + 2, cz + dz * L + 2), fill=(255, 255, 255))
        d.text((10, 10), '배치도 — %s · 오브젝트 %d개 · 흰 선 = 앞면 방향 (북 = 위)' % (fname, cnt), fill=(20, 20, 20), font=f)
        yy = 60; seen = set()
        for k, n, c in CAT:
            if n in seen: continue
            seen.add(n); d.rectangle((W * S + 14, yy, W * S + 34, yy + 16), fill=c, outline=(20, 20, 20)); d.text((W * S + 42, yy - 2), n, fill=(20, 20, 20), font=fs); yy += 24
        im.save(os.path.join(out, '15_배치도_%s.png' % fname)); print(fname, cnt)

if __name__ == '__main__': main()

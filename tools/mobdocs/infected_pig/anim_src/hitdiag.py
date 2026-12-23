import sys, numpy as np
sys.path.insert(0, '/tmp/pig/anim'); sys.path.insert(0, '/tmp/cine')
import anims as A, fk
from review import corners, ALL, at
from post import font, KR
from PIL import Image, ImageDraw
from scipy.spatial import ConvexHull
BG = (236, 234, 228)
def panel(name, t, hits, title, view, S=300):
    p = at(name, t); pts = corners(p, ALL)
    W, H = 560, 440; im = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(im)
    def P(q):
        if view == 'top': return (W / 2 + q[0] * S, H - 70 - q[2] * S)
        return (W / 2 + q[2] * S, H - 70 - q[1] * S)
    Wq = np.stack([-pts[:, 0] / 16, (24 - pts[:, 1]) / 16, -pts[:, 2] / 16], 1)
    for i in range(0, len(Wq), 8):
        xy = np.array([P(q) for q in Wq[i:i + 8]])
        try: hl = ConvexHull(xy); d.polygon([tuple(xy[j]) for j in hl.vertices], fill=(110, 80, 74))
        except Exception: pass
    if view == 'side': d.line([(0, H - 70), (W, H - 70)], fill=(120, 120, 110), width=2)
    for (c, r, lab) in hits:
        x, y = P(c); d.ellipse([x - r * S, y - r * S, x + r * S, y + r * S], outline=(200, 30, 30), width=3); d.text((x + 6, y - 10), lab, font=font(KR, 15), fill=(180, 20, 20))
    o = P((0, 0, 0)); d.line([(o[0] - 6, o[1]), (o[0] + 6, o[1])], fill=(0, 0, 200), width=2); d.line([(o[0], o[1] - 6), (o[0], o[1] + 6)], fill=(0, 0, 200), width=2)
    d.text((10, 8), title, font=font(KR, 18), fill=(20, 20, 20))
    d.text((10, H - 40), ('옆모습 (오른쪽 = 앞)' if view == 'side' else '위에서 (위 = 앞)') + ' · 파란 + = 중심 · 1칸 = %dpx' % S, font=font(KR, 13), fill=(80, 80, 80))
    return im
ims = [panel('GORE', 10, [((0.0, 1.1, 1.5), 0.9, '반경 0.9')], '① 엄니 들이받기 10틱 — 머리 앞 1.5 · 높이 1.1', 'side', 110),
       panel('TUSK_SWEEP', 11, [((0.24, 0.77, 1.79), 0.8, ''), ((0.62, 0.69, 1.65), 0.8, '반경 0.8'), ((1.08, 0.51, 0.98), 0.8, '')], '③ 엄니 휘두르기 11틱 — 엄니 끝 경로 (위에서)', 'top', 110),
       panel('TRAMPLE', 10, [((0.0, 0.0, 0.56), 0.7, '반경 0.7 (양 앞발)')], '④ 짓밟기 10 · 16틱 — 앞발 아래 앞 0.56', 'side', 110),
       panel('DIRT_KICK', 12, [((0.0, 0.35, -1.0), 0.3, '흙덩이 3개 발사')], '⑤ 흙 뿌리기 12틱 — 뒷발 뒤 1.0 · 높이 0.35', 'side', 110)]
W = sum(i.width for i in ims); im = Image.new('RGB', (W, ims[0].height), BG); x = 0
for i in ims: im.paste(i, (x, 0)); x += i.width
im.save('/tmp/pig/anim/out/hit_diagram.png'); print('ok')

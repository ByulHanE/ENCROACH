"""건물 뼈대 미리보기: 남서쪽 위에서 본 입체도 (전체 · 층별 잘라 보기)"""
import os, sys, numpy as np
from PIL import Image, ImageDraw, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__))
d = np.load(os.path.join(HERE, 'baked', 'shell.npz')); V = d['V']; PAL = list(d['pal'])
from ic_shell import Y0
COL = {'stone': (125, 125, 125), 'smooth_stone': (160, 160, 160), 'gray_concrete': (62, 66, 70), 'light_gray_concrete': (125, 125, 115), 'white_concrete': (207, 213, 214),
       'polished_andesite': (132, 134, 133), 'polished_diorite': (192, 193, 194), 'purpur_block': (169, 125, 169), 'andesite': (136, 136, 136), 'stone_bricks': (122, 121, 122),
       'white_terracotta': (209, 178, 161), 'light_gray_terracotta': (135, 107, 98), 'pink_terracotta': (161, 78, 78), 'red_terracotta': (143, 61, 46),
       'yellow_concrete': (240, 175, 21), 'blue_concrete': (44, 46, 143), 'deepslate_tiles': (54, 54, 55), 'polished_deepslate': (72, 72, 73),
       'glass': (175, 215, 230), 'iron_block': (220, 220, 220), 'oak_planks': (162, 130, 78), 'birch_planks': (192, 175, 121), 'spruce_planks': (114, 84, 48),
       'smooth_quartz': (235, 229, 222), 'polished_blackstone': (53, 48, 56), 'stripped_birch_wood': (196, 176, 118), 'dark_oak_planks': (66, 43, 20), 'calcite': (223, 224, 220)}
RGB = np.array([(0, 0, 0)] + [COL.get(p.split(':')[1], (255, 0, 255)) for p in PAL[1:]], float)

def render(cut=99, s=4.0, title=''):
    A = V.copy()
    A[(np.arange(A.shape[0]) + Y0) > cut] = 0
    NY, H, W = A.shape
    solid = A != 0
    pad = np.pad(solid, 1)
    expo_top = solid & ~pad[2:, 1:-1, 1:-1]
    expo_s = solid & ~pad[1:-1, 2:, 1:-1]
    expo_w = solid & ~pad[1:-1, 1:-1, :-2]
    if cut < 99:                                                   # 자른 면은 조금 어둡게 (안 · 밖 구분)
        pass
    a, b, c = s * 0.866, s * 0.5, s
    top = NY + Y0 + 1
    def P(x, y, z): return (20 + (x + z) * a, 70 + W * b + top * c + (z - x) * b - y * c)
    Wimg = int((W + H) * a + 40); Himg = int((W + H) * b + (NY + 2) * c + 100)
    im = Image.new('RGB', (Wimg, Himg), (238, 240, 236)); dr = ImageDraw.Draw(im)
    faces = []
    for kind, m, sh in (('w', expo_w, 0.62), ('s', expo_s, 0.80), ('t', expo_top, 1.0)):
        ys, zs, xs = np.nonzero(m)
        for y, z, x in zip(ys, zs, xs):
            faces.append((-x + z + y, {'w': 0, 's': 1, 't': 2}[kind], kind, x, y + Y0, z, A[y, z, x], sh))
    faces.sort(key=lambda f: (f[0], f[1]))
    for _, _, kind, x, y, z, p, sh in faces:
        col = RGB[p] * sh
        if kind != 't' and y < -1 and cut >= -1: col = np.array((110, 88, 64)) * sh   # 땅 속
        if y == cut and kind == 't' and cut < 99: col = col * 0.85
        col = tuple(int(min(255, v)) for v in col)
        if kind == 't': pts = [P(x, y + 1, z), P(x + 1, y + 1, z), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)]
        elif kind == 's': pts = [P(x, y, z + 1), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)]
        else: pts = [P(x, y, z), P(x, y, z + 1), P(x, y + 1, z + 1), P(x, y + 1, z)]
        dr.polygon(pts, fill=col)
    try: f = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 34, index=1)
    except Exception: f = ImageFont.load_default()
    dr.text((24, 18), title, fill=(30, 30, 30), font=f)
    bb = im.getbbox(); return im

if __name__ == '__main__':
    out = os.path.join(HERE, 'results'); os.makedirs(out, exist_ok=True)
    for name, cut, t in (('07_건물뼈대_전체.png', 99, '인터체인지 건물 뼈대 — 남서쪽에서 본 모습'), ('08_건물뼈대_1층.png', 6, '1층 잘라 보기 (y 6 위 제거)'),
                         ('09_건물뼈대_2층.png', 16, '2층 잘라 보기 (y 16 위 제거)'), ('10_건물뼈대_지하.png', -3, '지하 주차장 잘라 보기 (y -3 위 제거)')):
        im = render(cut, title=t); im.save(os.path.join(out, name)); print(name, im.size)

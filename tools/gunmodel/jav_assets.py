"""재블린 그림 파일 일괄: 본 · LOD · 발사관(탄약) 텍스처, 슬롯 아이콘(총 · 탄약 64), HUD 그림(384×128)."""
import sys, pickle, math
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from paint_jav import paint
from render import render, V_right, V_left
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jv'
for k in ('geo', 'lod', 'tube'):
    maps = pickle.load(open(f'{D}/jav_{k}.json.maps.pkl', 'rb'))
    Image.fromarray(paint(maps), 'RGBA').save(f'{D}/jav_{k}_tex.png')
hide = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'lens_cap', 'sling_tail')
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def slot(G, T, out, ang=-28):
    im, _, _ = render(G, T, rz(ang) @ V_right(), W=640, H=640, hide=hide, outline=True, light=(-0.3, 0.9, 0.6))
    a_ = np.asarray(im).astype(float); a_[..., :3] = np.clip(a_[..., :3] * 1.35 + 14, 0, 255); im = Image.fromarray(a_.astype(np.uint8), 'RGBA')
    im = im.crop(im.getbbox()); s = 62 / max(im.size)
    im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
    sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(out)
slot(f'{D}/jav_geo.json', f'{D}/jav_geo_tex.png', f'{D}/jav_slot.png')
slot(f'{D}/jav_tube.json', f'{D}/jav_tube_tex.png', f'{D}/jav_tube_slot.png')
# HUD: 왼쪽 면, 밝은 회색 실루엣 + 약한 명암
G = f'{D}/jav_geo.json'
flat = np.zeros((1024, 1024, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(G, flat, V_left(), W=1600, H=560, hide=hide, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0
g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255)
im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height)
im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im)
hud.save(f'{D}/jav_hud.png'); print('ok')

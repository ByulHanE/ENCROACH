"""PK-9 그림 파일 일괄: 본 텍스처 · LOD 텍스처 · 슬롯 아이콘(64) · HUD 그림(384×128)."""
import sys, pickle, math
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from paint_pk9 import paint
from render import render, V_right, V_left
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pk9'
for k in ('geo', 'lod'):
    maps = pickle.load(open(f'{D}/pk9_{k}.json.maps.pkl', 'rb'))
    Image.fromarray(paint(maps), 'RGBA').save(f'{D}/pk9_{k}_tex.png')
G = f'{D}/pk9_geo.json'; T = f'{D}/pk9_geo_tex.png'
hide = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'bolt')
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
# 슬롯: 오른쪽 면, 총구 오른쪽 아래로 비스듬
im, _, _ = render(G, T, rz(-40) @ V_right(), W=512, H=512, hide=hide, outline=True, light=(-0.3, 0.9, 0.6))
a_ = np.asarray(im).astype(float); a_[..., :3] = np.clip(a_[..., :3] * 1.35 + 12, 0, 255); im = Image.fromarray(a_.astype(np.uint8), 'RGBA')
bb = im.getbbox(); im = im.crop(bb); s = 62 / max(im.size)
im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
slot = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); slot.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im)
slot.save(f'{D}/pk9_slot.png')
# HUD: 왼쪽 면(총구 왼쪽), 밝은 회색 실루엣 + 약한 명암
flat = np.zeros((512, 512, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(G, flat, V_left(), W=1600, H=560, hide=hide, outline=False)
a = np.asarray(im).astype(float)
g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[a[..., 3] > 0].min()) / max(1, np.ptp(g[a[..., 3] > 0])) * 105
a[..., :3] = np.clip(g, 0, 255)
im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height)
im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im)
hud.save(f'{D}/pk9_hud.png'); print('ok')

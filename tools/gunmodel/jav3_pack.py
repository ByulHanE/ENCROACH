"""재블린 3차 모델을 총기 팩에 넣기 (요구 #267).
jav_sbw.py 결과(/tmp/jv3/jav3_base.json · jav3_tex.png)를 받아
  · 총 본 모델 / LOD 모델(같은 모델) / 탄약(발사관만, 기울기 0) 모델
  · 텍스처 (256px, 모델은 128 로 선언 — SBW 와 같음)
  · 슬롯 아이콘(총 · 탄약 64px), HUD 그림(384×128)
을 만들어 팩 폴더에 씀. 원작: Superb Warfare (GPL-3.0) — README 에 표기."""
import json, copy, math, sys, shutil
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from render import render, V_right, V_left

SRC = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jv3'
PACK = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
geo = json.load(open(f'{SRC}/jav3_base.json')); tex = f'{SRC}/jav3_tex.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')

def bones(g): return g['minecraft:geometry'][0]['bones']
def subtree(bs, root):
    names = {root}; ch = True
    while ch:
        ch = False
        for b in bs:
            if b.get('parent') in names and b['name'] not in names: names.add(b['name']); ch = True
    return names

# 1) 총 본 모델 · LOD
json.dump(geo, open(f'{PACK}/geo_models/gun/javelin_geo.json', 'w'), indent=1)
lod = copy.deepcopy(geo); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.javelin_lod'
json.dump(lod, open(f'{PACK}/geo_models/gun/lod/javelin.json', 'w'), indent=1)
shutil.copy(tex, f'{PACK}/textures/gun/uv/javelin.png'); shutil.copy(tex, f'{PACK}/textures/gun/lod/javelin.png')

# 2) 탄약: 발사관만 (조준 장치 · 팔 자리 큐브 뺌, 기울기 0)
tube = copy.deepcopy(geo); bs = bones(tube)
tube['minecraft:geometry'][0]['description']['identifier'] = 'geometry.javelin_tube'
drop = subtree(bs, 'javelin') | {'lefthand_pos', 'righthand_pos'}
for b in bs:
    if b['name'] in drop: b.pop('cubes', None)
    if b['name'] in ('s_tong', 'thirdperson_hand'): b.pop('rotation', None)
json.dump(tube, open(f'{PACK}/geo_models/ammo/javelin_tube.json', 'w'), indent=1)
shutil.copy(tex, f'{PACK}/textures/ammo/uv/javelin_tube.png')

# 3) 슬롯 아이콘 · HUD
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def slot(G, out, ang=-30):
    im, _, _ = render(G, tex, rz(ang) @ V_left(), W=640, H=640, hide=HIDE, outline=True, light=(-0.3, 0.9, 0.6))
    a_ = np.asarray(im).astype(float); a_[..., :3] = np.clip(a_[..., :3] * 1.35 + 14, 0, 255); im = Image.fromarray(a_.astype(np.uint8), 'RGBA')
    im = im.crop(im.getbbox()).transpose(Image.FLIP_LEFT_RIGHT); s = 62 / max(im.size)   # 총구 오른쪽 위
    im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
    sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(out)
GP = f'{PACK}/geo_models/gun/javelin_geo.json'; TP = f'{PACK}/geo_models/ammo/javelin_tube.json'
slot(GP, f'{PACK}/textures/gun/slot/javelin.png'); slot(TP, f'{PACK}/textures/ammo/slot/javelin_tube.png', ang=-22)
flat = np.zeros((256, 256, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(GP, flat, V_left(), W=1600, H=560, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0
g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255)
im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height)
im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im)
hud.save(f'{PACK}/textures/gun/hud/javelin.png')
print('ok', sum(len(b.get('cubes', [])) for b in bones(geo)), 'cubes /', sum(len(b.get('cubes', [])) for b in bones(tube)), 'tube cubes')

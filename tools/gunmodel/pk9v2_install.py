"""PK-9 2차를 총기 팩에 넣기 (요구 #282): 모델 · LOD · 텍스처 · HUD · 슬롯 아이콘(slot_icons 방식) · 데이터(20발)."""
import sys, json, shutil, subprocess, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left
T = '/tmp/pk9'; os.makedirs(T, exist_ok=True)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
H = '/home/claude/encroach/tools/gunmodel'
subprocess.run(['python3', f'{H}/pk9v2.py', f'{T}/pk9_geo.json'], check=True)
for k in ('geo', 'lod'):
    subprocess.run(['python3', f'{H}/paint_pk9v2.py', f'{T}/pk9_{k}.json.maps.pkl', f'{T}/pk9_{k}_tex.png'], check=True)
shutil.copy(f'{T}/pk9_geo.json', f'{A}/geo_models/gun/pk9_geo.json')
lod = json.load(open(f'{T}/pk9_lod.json')); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.pk9_lod'
json.dump(lod, open(f'{A}/geo_models/gun/lod/pk9.json', 'w'), indent=1)
shutil.copy(f'{T}/pk9_geo_tex.png', f'{A}/textures/gun/uv/pk9.png'); shutil.copy(f'{T}/pk9_lod_tex.png', f'{A}/textures/gun/lod/pk9.png')
# HUD (왼쪽 면, 밝은 회색 실루엣)
hide = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'bolt')
flat = np.zeros((512, 512, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{T}/pk9_geo.json', flat, V_left(), W=1600, H=560, hide=hide, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/pk9.png')
# 슬롯 아이콘 (TaCZ 방식, 요구 #281)
from slot_icons import icon
icon('pk9')
# 데이터: 30 → 20발
p = f'{D}/data/guns/pk9_data.json'; s = open(p).read()
s = s.replace('"ammo_amount": 30,', '"ammo_amount": 20,')
import re
s = re.sub(r'"extended_mag_ammo_amount": \[\s*30,\s*30,\s*30\s*\]', '"extended_mag_ammo_amount": [\n    20,\n    20,\n    20\n  ]', s)
open(p, 'w').write(s); print('ok')

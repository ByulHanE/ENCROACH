"""K2C1 을 총기 팩에 넣기 (요구 #297 · 4단계): 모델 · LOD · 텍스처 · HUD · 슬롯 아이콘 · 색인 · 데이터 · 표시 · 부착물 태그 · 이름.
동작 파일 = anim_k2c1.py (빠진 동작은 use_default_animation rifle)."""
import sys, json, shutil, subprocess, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left, V_persp
T = '/tmp/k2c1'; os.makedirs(T, exist_ok=True)
P = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{P}/assets/encroach_gun'; D = f'{P}/data/encroach_gun'
H = '/home/claude/encroach/tools/gunmodel'
GID = 'k2c1'
subprocess.run(['python3', '-I', f'{H}/k2c1.py', f'{T}/k2c1_geo.json'], check=True)
subprocess.run(['python3', '-I', f'{H}/paint_k2c1.py', f'{T}/k2c1_geo.json.maps.pkl', f'{T}/k2c1_geo_tex.png', '2'], check=True)
subprocess.run(['python3', '-I', f'{H}/paint_k2c1.py', f'{T}/k2c1_lod.json.maps.pkl', f'{T}/k2c1_lod_tex.png', '0.5'], check=True)
json.dump(json.load(open(f'{T}/k2c1_geo.json')), open(f'{A}/geo_models/gun/{GID}_geo.json', 'w'), separators=(',', ':'))   # 줄바꿈 없이 (용량)
lod = json.load(open(f'{T}/k2c1_lod.json')); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.k2c1_lod'
json.dump(lod, open(f'{A}/geo_models/gun/lod/{GID}.json', 'w'), separators=(',', ':'))
shutil.copy(f'{T}/k2c1_geo_tex.png', f'{A}/textures/gun/uv/{GID}.png'); shutil.copy(f'{T}/k2c1_lod_tex.png', f'{A}/textures/gun/lod/{GID}.png')
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
# HUD (왼쪽 면, 밝은 회색 실루엣 384×128)
flat = np.zeros((512, 512, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{T}/k2c1_geo.json', flat, V_left(), W=1800, H=560, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/{GID}.png')
# 슬롯 아이콘 (TaCZ 방식: 오른쪽 면을 살짝 앞 · 위에서, 개머리 왼쪽 위 → 총구 오른쪽 아래, 64×64)
import slot_icons
slot_icons.HIDE = HIDE
slot_icons.icon(GID, tilt=24)
# 색인
json.dump({'name': 'encroach_gun.gun.k2c1.name', 'display': 'encroach_gun:k2c1_display', 'data': 'encroach_gun:k2c1_data',
           'tooltip': 'encroach_gun.gun.k2c1.desc', 'type': 'rifle', 'sort': 52}, open(f'{D}/index/guns/{GID}.json', 'w'), indent=2, ensure_ascii=False)
# 데이터 (TaCZ 5.56 소총 M4A1 · M16A1 · SCAR-L 사이 — 2단계 표 · 사용자 선택: 초안대로 + 점사)
data = {
    'allow_ammo_unload': True, 'ammo': 'tacz:556x45', 'rpm': 750,
    'bullet': {'life': 0.8, 'bullet_amount': 1, 'damage': 7.5, 'tracer_count_interval': 0,
               'extra_damage': {'armor_ignore': 0.25, 'head_shot_multiplier': 1.5,
                                'damage_adjust': [{'distance': 32, 'damage': 7.5}, {'distance': 64, 'damage': 6.5}, {'distance': 'infinite', 'damage': 5}]},
               'speed': 320, 'gravity': 0.15, 'knockback': 0, 'friction': 0.02, 'ignite': False, 'pierce': 1},
    'ammo_amount': 30, 'extended_mag_ammo_amount': [40, 50, 60], 'bolt': 'closed_bolt',
    'reload': {'type': 'magazine', 'feed': {'empty': 2.2, 'tactical': 1.4}, 'cooldown': {'empty': 2.7, 'tactical': 1.9}},
    'draw_time': 0.45, 'put_away_time': 0.5, 'aim_time': 0.22, 'sprint_time': 0.2, 'weight': 4.0,
    'movement_speed': {'base': 0.0, 'aim': -0.15, 'reload': -0.1}, 'crawl_recoil_multiplier': 0.6,
    'fire_mode': ['auto', 'burst', 'semi'],
    'burst_data': {'continuous_shoot': False, 'count': 3, 'bpm': 900, 'min_interval': 0.3},
    'allow_attachment_types': ['scope', 'muzzle', 'grip', 'laser', 'extended_mag'],
    'recoil': {'pitch': [{'time': 0, 'value': [0.55, 0.6]}, {'time': 0.3, 'value': [0.55, 0.6]}, {'time': 0.5, 'value': [-0.12, -0.12]}, {'time': 0.65, 'value': [0, 0]}],
               'yaw': [{'time': 0, 'value': [-0.25, 0.25]}, {'time': 0.3, 'value': [-0.25, 0.25]}, {'time': 0.5, 'value': [0, 0]}]},
    'inaccuracy': {'stand': 4.5, 'move': 5, 'sneak': 2.5, 'lie': 1.5, 'aim': 0.11},
    'melee': {'distance': 1, 'cooldown': 0.6, 'default': {'animation_type': 'melee_stock', 'distance': 1, 'range_angle': 30, 'cooldown': 0, 'damage': 3, 'knockback': 0.4, 'prep': 0.1}},
}
json.dump(data, open(f'{D}/data/guns/{GID}_data.json', 'w'), indent=2, ensure_ascii=False)
# 표시 (소리는 5단계에서 정함 — 지금은 TaCZ 기본 5.56 소총 소리 id 를 가리킴, 파일 복사 없음)
disp = {
    'state_machine': 'tacz:default_state_machine_v2', 'ads_preset': 'tacz:renew',
    'model': 'encroach_gun:gun/k2c1_geo', 'texture': 'encroach_gun:gun/uv/k2c1', 'hud': 'encroach_gun:gun/hud/k2c1',
    'lod': {'model': 'encroach_gun:gun/lod/k2c1', 'texture': 'encroach_gun:gun/lod/k2c1'}, 'slot': 'encroach_gun:gun/slot/k2c1',
    'animation': 'encroach_gun:k2c1', 'use_default_animation': 'rifle', 'third_person_animation': 'default',
    'transform': {'scale': {'thirdperson': [0.6, 0.6, 0.6], 'ground': [0.6, 0.6, 0.6], 'fixed': [1.1, 1.1, 1.1]}},
    'muzzle_flash': {'type': 'renew', 'texture': 'tacz:flash/common_muzzle_flash', 'scale': 0.65, 'smoke_scale': 1.25, 'initial_speed_scale': 1.5},
    'iron_zoom': 1.33, 'model_fov': 60, 'zoom_model_fov': 34,
    'shell': {'initial_velocity': [5, 2, 1], 'random_velocity': [1, 1, 0.25], 'acceleration': [0.0, -10, 0.0], 'angular_velocity': [360, -1200, 90], 'living_time': 1.0},
    'sounds': {'shoot': 'tacz:m4a1/m4a1_shoot', 'shoot_3p': 'tacz:m4a1/m4a1_shoot_3p', 'silence': 'tacz:m4a1/m4a1_silence', 'silence_3p': 'tacz:m4a1/m4a1_silence_3p',
               'draw': 'tacz:m4a1/m4a1_draw', 'put_away': 'tacz:m4a1/m4a1_put_away', 'melee_push': 'tacz:melee_stock/melee_stock_03', 'melee_stock': 'tacz:melee_stock/melee_stock_01'},
    'offhand_show': {'pos': [-1, 20, 4], 'rotate': [0, 0, 45], 'scale': [0.45, 0.45, 0.45]},
    'hotbar_show': {'0': {'pos': [-1, 16, -2], 'rotate': [0, 0, 20], 'scale': [0.45, 0.45, 0.45]}},
}
json.dump(disp, open(f'{A}/display/guns/{GID}_display.json', 'w'), indent=2, ensure_ascii=False)
# 1인칭 동작 (5단계: tools/gunanim_fp/anim_k2c1.py)
ap = f'{A}/animations/{GID}.animation.json'
import subprocess
subprocess.run([sys.executable, '-I', '/home/claude/encroach/tools/gunanim_fp/anim_k2c1.py', ap], check=True)
# 부착물 태그 (TaCZ 기본 태그를 가리킴)
json.dump(['#tacz:scope_scope', '#tacz:scope_sight', '#tacz:muzzle', '#tacz:extended_mag', '#tacz:grip', '#tacz:ar_laser', '#tacz:pistol_laser'],
          open(f'{D}/tacz_tags/attachments/allow_attachments/{GID}.json', 'w'), indent=2)
# 이름 · 설명
for lc, nm, ds in (('ko_kr', 'K2C1 소총', '대한민국 국군 제식 소총. 버려진 부대 무기고에서 나온, 아직 깨끗한 한 정.'),
                   ('en_us', 'K2C1 Rifle', 'Standard-issue rifle of the ROK Armed Forces. A clean one, taken from an abandoned armory.')):
    p = f'{A}/lang/{lc}.json'; L = json.load(open(p, encoding='utf-8'))
    L['encroach_gun.gun.k2c1.name'] = nm; L['encroach_gun.gun.k2c1.desc'] = ds
    json.dump(L, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
print('ok')

"""글록 18C 를 총기 팩에 넣기 (요구 #302 · 4단계): 모델 · LOD · 텍스처 · HUD · 슬롯 아이콘 · 색인 · 데이터 · 표시 · 부착물 태그 · 이름.
수치는 TaCZ 기본 팩 glock_17 데이터의 숫자만 참고 (파일 · 스크립트 복사 없음). 동작은 5단계(anim_g18c.py) — 지금은 use_default_animation pistol.
사용자 선택: 새것 깨끗한 검정 · 19발 기본 + 확장 24/31/33 · 이름 '글록 18C' · 전리품만 (제작법 없음)."""
import sys, json, shutil, subprocess, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left
T = '/tmp/g18c'; os.makedirs(T, exist_ok=True)
P = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{P}/assets/encroach_gun'; D = f'{P}/data/encroach_gun'
H = '/home/claude/encroach/tools/gunmodel'
GID = 'g18c'
subprocess.run(['python3', '-I', f'{H}/g18c.py', f'{T}/g18c_geo.json'], check=True)
subprocess.run(['python3', '-I', f'{H}/paint_g18c.py', f'{T}/g18c_geo.json.maps.pkl', f'{T}/g18c_geo_tex.png', '4'], check=True)
subprocess.run(['python3', '-I', f'{H}/paint_g18c.py', f'{T}/g18c_lod.json.maps.pkl', f'{T}/g18c_lod_tex.png', '0.5'], check=True)
json.dump(json.load(open(f'{T}/g18c_geo.json')), open(f'{A}/geo_models/gun/{GID}_geo.json', 'w'), separators=(',', ':'))
lod = json.load(open(f'{T}/g18c_lod.json')); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.g18c_lod'
json.dump(lod, open(f'{A}/geo_models/gun/lod/{GID}.json', 'w'), separators=(',', ':'))
shutil.copy(f'{T}/g18c_geo_tex.png', f'{A}/textures/gun/uv/{GID}.png'); shutil.copy(f'{T}/g18c_lod_tex.png', f'{A}/textures/gun/lod/{GID}.png')
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3')
# HUD (왼쪽 면, 밝은 회색 실루엣 384×128)
flat = np.zeros((512, 512, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{T}/g18c_geo.json', flat, V_left(), W=1400, H=1000, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/{GID}.png')
# 슬롯 아이콘 (64×64)
import slot_icons
slot_icons.HIDE = HIDE
slot_icons.icon(GID, tilt=10)
# 색인 (권총 → 격자 TaczSize pistol 기본 2×1)
json.dump({'name': 'encroach_gun.gun.g18c.name', 'display': 'encroach_gun:g18c_display', 'data': 'encroach_gun:g18c_data',
           'tooltip': 'encroach_gun.gun.g18c.desc', 'type': 'pistol', 'sort': 53}, open(f'{D}/index/guns/{GID}.json', 'w'), indent=2, ensure_ascii=False)
# 데이터 (TaCZ glock_17 숫자 기준 + 18C: 연발 1200rpm · 19발 · 확장 24/31/33 · 보정 포트로 반동 조금 낮춤, 연발이라 퍼짐은 조금 큼)
data = {
    'allow_ammo_unload': True, 'ammo': 'tacz:9mm', 'rpm': 1200,
    'bullet': {'life': 0.8, 'bullet_amount': 1, 'damage': 6, 'tracer_count_interval': 0,
               'extra_damage': {'armor_ignore': 0, 'head_shot_multiplier': 1.5,
                                'damage_adjust': [{'distance': 18, 'damage': 7}, {'distance': 45, 'damage': 5}, {'distance': 'infinite', 'damage': 4}]},
               'speed': 150, 'gravity': 0.15, 'knockback': 0, 'friction': 0.025, 'ignite': False, 'pierce': 1},
    'ammo_amount': 19, 'extended_mag_ammo_amount': [24, 31, 33], 'bolt': 'closed_bolt',
    'reload': {'type': 'magazine', 'feed': {'empty': 1.63, 'tactical': 1.05}, 'cooldown': {'empty': 1.88, 'tactical': 1.5}},
    'draw_time': 0.32, 'put_away_time': 0.35, 'aim_time': 0.16, 'sprint_time': 0.05, 'weight': 1.0,
    'movement_speed': {'base': 0.0, 'aim': 0, 'reload': 0.1}, 'crawl_recoil_multiplier': 0.75,
    'fire_mode': ['auto', 'semi'],
    'allow_attachment_types': ['scope', 'muzzle', 'extended_mag', 'laser'],
    'recoil': {'pitch': [{'time': 0, 'value': [0.75, 0.9]}, {'time': 0.06, 'value': [0.75, 0.9]}, {'time': 0.16, 'value': [0.08, 0.08]}, {'time': 0.22, 'value': [0, 0]}],
               'yaw': [{'time': 0, 'value': [-0.45, 0.45]}, {'time': 0.12, 'value': [0, 0]}, {'time': 0.2, 'value': [0, 0]}]},
    'inaccuracy': {'stand': 2.5, 'move': 3, 'sneak': 1.8, 'lie': 1.0, 'aim': 0.3},
}
json.dump(data, open(f'{D}/data/guns/{GID}_data.json', 'w'), indent=2, ensure_ascii=False)
# 표시 (소리 = TaCZ glock_17 소리 id 를 가리킴, 파일 복사 없음 · 1인칭 동작은 5단계에서 animation 추가)
disp = {
    'state_machine': 'tacz:default_state_machine_v2', 'ads_preset': 'tacz:renew',
    'model': 'encroach_gun:gun/g18c_geo', 'texture': 'encroach_gun:gun/uv/g18c', 'hud': 'encroach_gun:gun/hud/g18c',
    'lod': {'model': 'encroach_gun:gun/lod/g18c', 'texture': 'encroach_gun:gun/lod/g18c'}, 'slot': 'encroach_gun:gun/slot/g18c',
    'use_default_animation': 'pistol', 'player_animator_3rd': 'tacz:pistol_default.player_animation',
    'transform': {'scale': {'thirdperson': [0.6, 0.6, 0.6], 'ground': [0.6, 0.6, 0.6], 'fixed': [1.2, 1.2, 1.2]}},
    'muzzle_flash': {'type': 'renew', 'texture': 'tacz:flash/common_muzzle_flash', 'scale': 0.45, 'smoke_scale': 1, 'initial_speed_scale': 1},
    'iron_zoom': 1.2, 'model_fov': 60, 'zoom_model_fov': 45,
    'shell': {'initial_velocity': [8.0, 5.0, -0.5], 'random_velocity': [2.5, 1.5, 0.25], 'acceleration': [0.0, -20, 0.0], 'angular_velocity': [360, -720, 90], 'living_time': 1.0},
    'sounds': {'shoot': 'tacz:glock_17/glock17_shoot', 'shoot_3p': 'tacz:glock_17/glock17_shoot_3p', 'silence': 'tacz:glock_17/glock17_silence',
               'silence_3p': 'tacz:glock_17/glock17_silence_3p', 'draw': 'tacz:glock_17/glock17_draw'},
    'offhand_show': {'pos': [4, 13, -1], 'rotate': [-90, -35, 90], 'scale': [0.5, 0.5, 0.5]},
    'hotbar_show': {'0': {'pos': [-5, 13, -1], 'rotate': [-90, -35, 90], 'scale': [0.5, 0.5, 0.5]}},
}
json.dump(disp, open(f'{A}/display/guns/{GID}_display.json', 'w'), indent=2, ensure_ascii=False)
ap = '/home/claude/encroach/tools/gunanim_fp/anim_g18c.py'
if os.path.exists(ap):                                                      # 5단계: 1인칭 동작
    subprocess.run([sys.executable, '-I', ap, f'{A}/animations/{GID}.animation.json'], check=True)
    disp['animation'] = f'encroach_gun:{GID}'
    json.dump(disp, open(f'{A}/display/guns/{GID}_display.json', 'w'), indent=2, ensure_ascii=False)
# 부착물 태그 (TaCZ 기본 권총 태그를 가리킴)
json.dump(['#tacz:pistol_sight', '#tacz:pistol_muzzle', '#tacz:light_extended_mag', '#tacz:pistol_laser'],
          open(f'{D}/tacz_tags/attachments/allow_attachments/{GID}.json', 'w'), indent=2)
# 이름 · 설명
for lc, nm, ds in (('ko_kr', '글록 18C', '단발 · 연발 전환이 되는 기관권총. 슬라이드 위 보정 구멍으로 총구가 덜 뜬다. 상자째 남아 있던 새것.'),
                   ('en_us', 'Glock 18C', 'Select-fire machine pistol with a compensated slide. Found new, still in its case.')):
    p = f'{A}/lang/{lc}.json'; L = json.load(open(p, encoding='utf-8'))
    L['encroach_gun.gun.g18c.name'] = nm; L['encroach_gun.gun.g18c.desc'] = ds
    json.dump(L, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
print('ok')

"""RPK-16 (몰 보스 '비다'의 총) 을 총기 팩에 넣기: 모델 · LOD · 텍스처 · HUD · 슬롯 아이콘 · 색인 · 데이터 · 표시 · 동작 · 부착물 태그 · 이름.
기획표 gundocs/잠식_총기_기획표_04_RPK.md · 동작 = gunanim_fp/anim_rpk16.py (빠진 동작은 use_default_animation rifle).
얻는 법: 창작 탭만 (조합법 없음 — 사용자 12/12). 기본 조준경 = TaCZ sight_okp7 (builtin_attachments · id 로만, 파일 복사 없음)."""
import sys, json, shutil, subprocess, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left
T = '/tmp/rpk16i'; os.makedirs(T, exist_ok=True)
P = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{P}/assets/encroach_gun'; D = f'{P}/data/encroach_gun'
H = '/home/claude/encroach/tools/gunmodel'
GID = 'rpk16'
subprocess.run(['python3', '-I', f'{H}/rpk16.py', f'{T}/rpk16_geo.json'], check=True)
subprocess.run(['python3', '-I', f'{H}/paint_rpk16.py', f'{T}/rpk16_geo.json.maps.pkl', f'{T}/rpk16_geo_tex.png', '2'], check=True)
subprocess.run(['python3', '-I', f'{H}/paint_rpk16.py', f'{T}/rpk16_lod.json.maps.pkl', f'{T}/rpk16_lod_tex.png', '0.5'], check=True)
json.dump(json.load(open(f'{T}/rpk16_geo.json')), open(f'{A}/geo_models/gun/{GID}_geo.json', 'w'), separators=(',', ':'))
lod = json.load(open(f'{T}/rpk16_lod.json')); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.rpk16_lod'
json.dump(lod, open(f'{A}/geo_models/gun/lod/{GID}.json', 'w'), separators=(',', ':'))
shutil.copy(f'{T}/rpk16_geo_tex.png', f'{A}/textures/gun/uv/{GID}.png'); shutil.copy(f'{T}/rpk16_lod_tex.png', f'{A}/textures/gun/lod/{GID}.png')
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
# HUD (왼쪽 면 밝은 회색 실루엣 384×128)
flat = np.zeros((512, 512, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{T}/rpk16_geo.json', flat, V_left(), W=1800, H=560, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/{GID}.png')
import slot_icons
slot_icons.HIDE = HIDE
slot_icons.icon(GID, tilt=24)
# 색인 (TaCZ 기관총 칸 mg)
json.dump({'name': 'encroach_gun.gun.rpk16.name', 'display': 'encroach_gun:rpk16_display', 'data': 'encroach_gun:rpk16_data',
           'tooltip': 'encroach_gun.gun.rpk16.desc', 'type': 'mg', 'sort': 54}, open(f'{D}/index/guns/{GID}.json', 'w'), indent=2, ensure_ascii=False)
# 데이터 (기획표 04 §3: 5.45mm · 60발 · 700rpm · 피해 8→6.5→5 · 탄속 340 · 4.8kg · 재장전 3.3 / 4.2)
sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
import anim_rpk16 as AN
FEED_T = AN.reload_tactical().feed; FEED_E = AN.reload_empty().feed
data = {
    'allow_ammo_unload': True, 'ammo': 'tacz:545x39', 'rpm': 700,
    'bullet': {'life': 0.9, 'bullet_amount': 1, 'damage': 8, 'tracer_count_interval': 0,
               'extra_damage': {'armor_ignore': 0.3, 'head_shot_multiplier': 1.5,
                                'damage_adjust': [{'distance': 40, 'damage': 8}, {'distance': 80, 'damage': 6.5}, {'distance': 'infinite', 'damage': 5}]},
               'speed': 340, 'gravity': 0.15, 'knockback': 0, 'friction': 0.02, 'ignite': False, 'pierce': 1},
    'ammo_amount': 60, 'extended_mag_ammo_amount': [75, 90, 100], 'bolt': 'closed_bolt',
    'reload': {'type': 'magazine', 'feed': {'empty': FEED_E, 'tactical': FEED_T}, 'cooldown': {'empty': 4.2, 'tactical': 3.3}},
    'draw_time': 0.6, 'put_away_time': 0.5, 'aim_time': 0.26, 'sprint_time': 0.25, 'weight': 4.8,
    'movement_speed': {'base': -0.05, 'aim': -0.2, 'reload': -0.1}, 'crawl_recoil_multiplier': 0.3,
    'fire_mode': ['auto', 'semi'],
    'allow_attachment_types': ['scope', 'muzzle', 'grip', 'laser', 'extended_mag'],
    'builtin_attachments': {'scope': {'attachments': ['tacz:sight_okp7'], 'default_attached': 'tacz:sight_okp7'}},
    'recoil': {'pitch': [{'time': 0, 'value': [0.7, 0.75]}, {'time': 0.25, 'value': [0.7, 0.75]}, {'time': 0.6, 'value': [-0.16, -0.16]}, {'time': 0.75, 'value': [0, 0]}],
               'yaw': [{'time': 0, 'value': [-0.2, 0.2]}, {'time': 0.25, 'value': [-0.2, 0.2]}, {'time': 0.5, 'value': [0, 0]}]},
    'inaccuracy': {'stand': 4.5, 'move': 5.5, 'sneak': 2.8, 'lie': 1.2, 'aim': 0.12},
    'melee': {'distance': 1, 'cooldown': 0.7, 'default': {'animation_type': 'melee_stock', 'distance': 1, 'range_angle': 30, 'cooldown': 0, 'damage': 3.5, 'knockback': 0.5, 'prep': 0.12}},
}
json.dump(data, open(f'{D}/data/guns/{GID}_data.json', 'w'), indent=2, ensure_ascii=False)
disp = {
    'state_machine': 'tacz:default_state_machine_v2', 'ads_preset': 'tacz:renew',
    'model': 'encroach_gun:gun/rpk16_geo', 'texture': 'encroach_gun:gun/uv/rpk16', 'hud': 'encroach_gun:gun/hud/rpk16',
    'lod': {'model': 'encroach_gun:gun/lod/rpk16', 'texture': 'encroach_gun:gun/lod/rpk16'}, 'slot': 'encroach_gun:gun/slot/rpk16',
    'animation': 'encroach_gun:rpk16', 'use_default_animation': 'rifle', 'third_person_animation': 'default',
    'transform': {'scale': {'thirdperson': [0.6, 0.6, 0.6], 'ground': [0.6, 0.6, 0.6], 'fixed': [1.0, 1.0, 1.0]}},
    'muzzle_flash': {'type': 'renew', 'texture': 'tacz:flash/common_muzzle_flash', 'scale': 0.7, 'smoke_scale': 1.3, 'initial_speed_scale': 1.5},
    'iron_zoom': 1.33, 'model_fov': 60, 'zoom_model_fov': 34,
    'shell': {'initial_velocity': [5, 2, 1], 'random_velocity': [1, 1, 0.25], 'acceleration': [0.0, -10, 0.0], 'angular_velocity': [360, -1200, 90], 'living_time': 1.0},
    'sounds': {'shoot': 'tacz:rpk/rpk_shoot', 'shoot_3p': 'tacz:rpk/rpk_shoot_3p', 'silence': 'tacz:rpk/rpk_silence', 'silence_3p': 'tacz:rpk/rpk_silence_3p',
               'draw': 'tacz:rpk/rpk_draw', 'put_away': 'tacz:rpk/rpk_put_away', 'melee_push': 'tacz:melee_stock/melee_stock_03', 'melee_stock': 'tacz:melee_stock/melee_stock_01'},
    'offhand_show': {'pos': [-1, 20, 4], 'rotate': [0, 0, 45], 'scale': [0.42, 0.42, 0.42]},
    'hotbar_show': {'0': {'pos': [-1, 16, -2], 'rotate': [0, 0, 20], 'scale': [0.42, 0.42, 0.42]}},
}
json.dump(disp, open(f'{A}/display/guns/{GID}_display.json', 'w'), indent=2, ensure_ascii=False)
subprocess.run([sys.executable, '-I', '/home/claude/encroach/tools/gunanim_fp/anim_rpk16.py', f'{A}/animations/{GID}.animation.json'], check=True)
json.dump(['#tacz:scope_scope', '#tacz:scope_sight', '#tacz:muzzle', '#tacz:extended_mag', '#tacz:grip', '#tacz:ar_laser', '#tacz:pistol_laser'],
          open(f'{D}/tacz_tags/attachments/allow_attachments/{GID}.json', 'w'), indent=2)
for lc, nm, ds in (('ko_kr', 'RPK-16 경기관총', '몰을 차지한 \'비다\'가 쥐고 있던 경기관총. 60발 4열 탄창 · 긴 총열.'),
                   ('en_us', 'RPK-16 Light Machine Gun', 'The light machine gun carried by \'Vida\', who took over the mall. 60-round quad-stack magazine, long barrel.')):
    p = f'{A}/lang/{lc}.json'; L = json.load(open(p, encoding='utf-8'))
    L['encroach_gun.gun.rpk16.name'] = nm; L['encroach_gun.gun.rpk16.desc'] = ds
    json.dump(L, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
print('ok', FEED_T, FEED_E)

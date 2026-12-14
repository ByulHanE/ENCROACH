"""철관 저격총 PR-7 을 총기 팩에 넣기 (12/11 모델링 단계): 모델 · LOD · 텍스처 · HUD · 슬롯 아이콘 · 표시 · 데이터 · 색인 · 제작법 · 부착물(없음) · 이름.
동작 파일은 ⑤ 동작 단계에서 만듦 — 지금은 빈 대기 동작만 (TaCZ 기본 rifle 동작으로 대신)."""
import sys, json, shutil, subprocess, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left
T = '/tmp/pr7'; os.makedirs(T, exist_ok=True)
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
D = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/data/encroach_gun'
H = '/home/claude/encroach/tools/gunmodel'
subprocess.run(['python3', f'{H}/pr7.py', f'{T}/pr7_geo.json'], check=True)
for k in ('geo', 'lod'):
    subprocess.run(['python3', f'{H}/paint_pr7.py', f'{T}/pr7_{k}.json.maps.pkl', f'{T}/pr7_{k}_tex.png'], check=True)
shutil.copy(f'{T}/pr7_geo.json', f'{A}/geo_models/gun/pr7_geo.json')
lod = json.load(open(f'{T}/pr7_lod.json')); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.pr7_lod'
json.dump(lod, open(f'{A}/geo_models/gun/lod/pr7.json', 'w'), indent=1)
shutil.copy(f'{T}/pr7_geo_tex.png', f'{A}/textures/gun/uv/pr7.png'); shutil.copy(f'{T}/pr7_lod_tex.png', f'{A}/textures/gun/lod/pr7.png')
# HUD (왼쪽 면, 밝은 회색 실루엣)
hide = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'sling')
flat = np.zeros((512, 512, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{T}/pr7_geo.json', flat, V_left(), W=1800, H=520, hide=hide, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/pr7.png')
# 슬롯 아이콘 (TaCZ 방식) — 멜빵은 빼고 그림
import slot_icons
slot_icons.HIDE = slot_icons.HIDE + ('sling',)
slot_icons.icon('pr7', tilt=18, yaw=26, fill=1.0)
# 표시
disp = {
    "state_machine": "tacz:default_state_machine_v2",
    "ads_preset": "tacz:renew",
    "model": "encroach_gun:gun/pr7_geo", "texture": "encroach_gun:gun/uv/pr7", "hud": "encroach_gun:gun/hud/pr7",
    "lod": {"model": "encroach_gun:gun/lod/pr7", "texture": "encroach_gun:gun/lod/pr7"},
    "slot": "encroach_gun:gun/slot/pr7",
    "animation": "encroach_gun:pr7",
    "use_default_animation": "rifle",
    "third_person_animation": "default",
    "transform": {"scale": {"thirdperson": [0.75, 0.75, 0.75], "ground": [0.75, 0.75, 0.75], "fixed": [0.85, 0.85, 0.85]}},
    "muzzle_flash": {"type": "renew", "texture": "tacz:flash/common_muzzle_flash", "scale": 0.9, "smoke_scale": 2.0, "initial_speed_scale": 1.2},
    "iron_zoom": 4.0,
    "model_fov": 60, "zoom_model_fov": 30,
    "shell": {"initial_velocity": [4, 2, 1], "random_velocity": [1, 1, 0.25], "acceleration": [0.0, -10, 0.0], "angular_velocity": [360, -1200, 90], "living_time": 1.0},
    "sounds": {"shoot": "tacz:m700/m700_shoot", "shoot_3p": "tacz:m700/m700_shoot_3p", "draw": "tacz:m700/m700_draw", "put_away": "tacz:m700/m700_put_away",
               "silence": "tacz:m700/m700_silence", "silence_3p": "tacz:m700/m700_silence_3p",
               "melee_push": "tacz:melee_stock/melee_stock_03", "melee_stock": "tacz:melee_stock/melee_stock_01"},
    "offhand_show": {"pos": [-1, 20, 4], "rotate": [0, 0, 45], "scale": [0.45, 0.45, 0.45]},
    "hotbar_show": {"0": {"pos": [-1, 16, -2], "rotate": [0, 0, 20], "scale": [0.45, 0.45, 0.45]}},
}
json.dump(disp, open(f'{A}/display/guns/pr7_display.json', 'w'), indent=2, ensure_ascii=False)
# 동작 자리 (⑤ 동작 단계에서 채움)
anim = f'{A}/animations/pr7.animation.json'
subprocess.run(['python3', '/home/claude/encroach/tools/gunanim_fp/anim_pr7.py', anim], check=True)      # 1인칭 동작 (12/11 동작 단계)
# 데이터: .308 단발 · 18 피해(머리 ×2) · 분당 40 · 탄속 300 · 부착물 없음
data = {
    "allow_ammo_unload": True,
    "ammo": "tacz:308",
    "rpm": 40,
    "bullet": {"life": 2.0, "bullet_amount": 1, "damage": 18.0, "tracer_count_interval": 0,
               "extra_damage": {"armor_ignore": 0.3, "head_shot_multiplier": 2.0,
                                "damage_adjust": [{"distance": 60, "damage": 18.0}, {"distance": 120, "damage": 15.0}, {"distance": "infinite", "damage": 11.0}]},
               "speed": 300, "gravity": 0.08, "knockback": 0.2, "friction": 0.01, "ignite": False, "pierce": 2},
    "ammo_amount": 1,
    "extended_mag_ammo_amount": [1, 1, 1],
    "bolt": "open_bolt",
    "reload": {"type": "magazine", "feed": {"empty": 1.6, "tactical": 1.6}, "cooldown": {"empty": 2.4, "tactical": 2.4}},
    "draw_time": 0.75, "put_away_time": 0.6, "aim_time": 0.35, "sprint_time": 0.25,
    "weight": 5.5,
    "movement_speed": {"base": -0.04, "aim": -0.25, "reload": -0.05},
    "crawl_recoil_multiplier": 0.6,
    "fire_mode": ["semi"],
    "allow_attachment_types": [],
    "recoil": {"pitch": [{"time": 0, "value": [3.2, 3.6]}, {"time": 0.25, "value": [2.4, 2.8]}, {"time": 0.6, "value": [-0.4, -0.4]}, {"time": 0.9, "value": [0, 0]}],
               "yaw": [{"time": 0, "value": [-0.5, 0.5]}, {"time": 0.25, "value": [-0.35, 0.35]}, {"time": 0.6, "value": [0, 0]}]},
    "inaccuracy": {"stand": 9.0, "move": 11.0, "sneak": 6.0, "lie": 3.0, "aim": 0.08},
    "melee": {"distance": 1, "cooldown": 0.8, "default": {"animation_type": "melee_stock", "distance": 1, "range_angle": 40, "cooldown": 0.2, "damage": 2.5, "knockback": 0.6, "prep": 0.1}},
}
json.dump(data, open(f'{D}/data/guns/pr7_data.json', 'w'), indent=2)
json.dump({"name": "encroach_gun.gun.pr7.name", "display": "encroach_gun:pr7_display", "data": "encroach_gun:pr7_data",
           "tooltip": "encroach_gun.gun.pr7.desc", "type": "sniper", "sort": 50}, open(f'{D}/index/guns/pr7.json', 'w'), indent=2, ensure_ascii=False)
json.dump({"materials": [{"item": {"tag": "c:ingots/iron"}, "count": 5}, {"item": {"item": "minecraft:spyglass"}, "count": 1},
                         {"item": {"tag": "minecraft:planks"}, "count": 2}, {"item": {"item": "minecraft:string"}, "count": 2}],
           "result": {"type": "gun", "id": "encroach_gun:pr7"}, "type": "tacz:gun_smith_table_crafting"},
          open(f'{D}/recipe/gun/pr7.json', 'w'), indent=2)
open(f'{D}/tacz_tags/attachments/allow_attachments/pr7.json', 'w').write('[]')
# 이름 (총기 팩 lang)
for code, name, desc in (("ko_kr", "철관 저격총 PR-7", "정비소 공방에서 자동차 부품으로 만든 .308 단발 저격총. 한 발 쏘면 빗장을 당겨 한 발씩 넣는다. 망원경 반쪽 조준경은 생각보다 잘 맞는다."),
                         ("en_us", "Pipe Rifle PR-7", "A single-shot .308 rifle built from car parts in a garage workshop. Pull the bolt, load one round, repeat. The half-spyglass scope works better than it looks.")):
    for p in (f'{A}/lang/{code}.json',):
        d = json.load(open(p, encoding='utf-8')); d['encroach_gun.gun.pr7.name'] = name; d['encroach_gun.gun.pr7.desc'] = desc
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
print('ok')

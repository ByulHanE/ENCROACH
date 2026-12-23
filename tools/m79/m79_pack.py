"""M79 를 총기 팩에 넣기 (요구 #271): 모델 · LOD(같은 모델) · 텍스처 · 슬롯 아이콘 · HUD 그림 · 표시/데이터/색인 · 소리 · 이름.
원작: Superb Warfare M79 (GPL-3.0) — 총기 팩 README 에 표기."""
import json, copy, math, sys, shutil, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left, V_right
SRC = '/tmp/m79'; SBW = '/tmp/sbw_jar/x/assets/superbwarfare'
GP = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{GP}/assets/encroach_gun'; D = f'{GP}/data/encroach_gun'
geo = json.load(open(f'{SRC}/m79_geo.json')); tex = f'{SRC}/m79_tex.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
def W(p, obj): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(obj, open(p, 'w'), indent=2, ensure_ascii=False)
W(f'{A}/geo_models/gun/m79_geo.json', geo)
lod = copy.deepcopy(geo); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.m79_lod'; W(f'{A}/geo_models/gun/lod/m79.json', lod)
for d in ('uv', 'lod'): shutil.copy(tex, f'{A}/textures/gun/{d}/m79.png')
# 슬롯 아이콘 (총구 오른쪽 위) · HUD
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
im, _, _ = render(f'{A}/geo_models/gun/m79_geo.json', tex, rz(25) @ V_right(), W=640, H=640, hide=HIDE, outline=True, light=(-0.3, 0.9, 0.6))
a_ = np.asarray(im).astype(float); a_[..., :3] = np.clip(a_[..., :3] * 1.3 + 12, 0, 255); im = Image.fromarray(a_.astype(np.uint8), 'RGBA')
im = im.crop(im.getbbox()); s = 62 / max(im.size); im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(f'{A}/textures/gun/slot/m79.png')
flat = np.zeros((256, 256, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{A}/geo_models/gun/m79_geo.json', flat, V_left(), W=1600, H=560, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/m79.png')
# 소리 (SBW M79, GPL-3.0)
os.makedirs(f'{A}/tacz_sounds/m79', exist_ok=True)
for f in ('m_79_fire_1p', 'm_79_fire_3p', 'm_79_reload'): shutil.copy(f'{SBW}/sounds/gun/m_79/{f}.ogg', f'{A}/tacz_sounds/m79/{f}.ogg')
# 표시
W(f'{A}/display/guns/m79_display.json', {
    "state_machine": "tacz:default_state_machine_v2",
    "model": "encroach_gun:gun/m79_geo", "texture": "encroach_gun:gun/uv/m79", "hud": "encroach_gun:gun/hud/m79",
    "lod": {"model": "encroach_gun:gun/lod/m79", "texture": "encroach_gun:gun/lod/m79"},
    "slot": "encroach_gun:gun/slot/m79", "animation": "encroach_gun:m79", "use_default_animation": "rifle", "third_person_animation": "default",
    "transform": {"scale": {"thirdperson": [0.75, 0.75, 0.75], "ground": [0.75, 0.75, 0.75], "fixed": [1.0, 1.0, 1.0]}},
    "muzzle_flash": {"type": "renew", "texture": "tacz:flash/common_muzzle_flash", "scale": 0.7, "smoke_scale": 2.5, "initial_speed_scale": 1},
    "iron_zoom": 1.25, "model_fov": 60, "zoom_model_fov": 50,
    "sounds": {"shoot": "encroach_gun:m79/m_79_fire_1p", "shoot_3p": "encroach_gun:m79/m_79_fire_3p",
               "reload_empty": "encroach_gun:m79/m_79_reload", "reload_tactical": "encroach_gun:m79/m_79_reload",
               "inspect": "tacz:m320/m320_inspect", "inspect_empty": "tacz:m320/m320_inspect",
               "draw": "tacz:m320/m320_draw", "put_away": "tacz:m320/m320_put_away",
               "melee_push": "tacz:melee_stock/melee_stock_02", "melee_stock": "tacz:melee_stock/melee_stock_03"},
    "offhand_show": {"pos": [-1, 20, 4], "rotate": [0, 0, 45], "scale": [0.5, 0.5, 0.5]},
    "hotbar_show": {"0": {"pos": [-1, 16, -2], "rotate": [0, 0, 20], "scale": [0.5, 0.5, 0.5]}}})
# 데이터 (SBW 수치: 직격 100 · 폭발 80 반경 5 · 머리 ×2 · 분당 180 · 재장전 약 3.2초, 블록 부숨)
W(f'{D}/data/guns/m79_data.json', {
    "allow_ammo_unload": True, "ammo": "tacz:40mm", "rpm": 180, "ammo_amount": 1, "bolt": "open_bolt",
    "bullet": {"life": 6, "bullet_amount": 1, "damage": 100,
               "extra_damage": {"armor_ignore": 0.0, "head_shot_multiplier": 2.0},
               "speed": 75, "gravity": 0.15, "knockback": 0, "friction": 0.03, "ignite": False, "pierce": 0,
               "explosion": {"explode": True, "damage": 80, "radius": 5, "knockback": True, "destroy_block": True, "delay": 30}},
    "reload": {"type": "magazine", "feed": {"empty": 1.85, "tactical": 1.85}, "cooldown": {"empty": 3.2, "tactical": 3.2}},
    "draw_time": 1.0, "put_away_time": 0.7, "aim_time": 0.2, "sprint_time": 0.2, "weight": 3.0,
    "movement_speed": {"base": 0.0, "aim": -0.1, "reload": 0},
    "crawl_recoil_multiplier": 0.5, "can_slide": False, "fire_mode": ["semi"],
    "recoil": {"pitch": [{"time": 0, "value": [3.0, 3.0]}, {"time": 0.3, "value": [3.0, 3.0]}, {"time": 0.55, "value": [-0.75, -0.75]}, {"time": 0.8, "value": [0.25, 0.25]}, {"time": 1.2, "value": [0, 0]}],
               "yaw": [{"time": 0, "value": [-0.5, 0.5]}, {"time": 0.55, "value": [0, 0]}]},
    "inaccuracy": {"stand": 2.5, "move": 3.5, "sneak": 2.0, "lie": 1.0, "aim": 0.3}})
W(f'{D}/index/guns/m79.json', {"name": "encroach_gun.gun.m79.name", "display": "encroach_gun:m79_display", "data": "encroach_gun:m79_data",
                                "tooltip": "encroach_gun.gun.m79.desc", "type": "rpg", "sort": 61})
W(f'{D}/tacz_tags/attachments/allow_attachments/m79.json', [])
for lang, name, desc in (('ko_kr', 'M79 유탄발사기', '이게 어디야, 빨리 다 날려버리러 가자고..!'),
                         ('en_us', 'M79 Grenade Launcher', 'What luck! Let\'s go blow it all up, quick..!')):
    p = f'{A}/lang/{lang}.json'; d = json.load(open(p)); d['encroach_gun.gun.m79.name'] = name; d['encroach_gun.gun.m79.desc'] = desc; W(p, d)
print('ok')

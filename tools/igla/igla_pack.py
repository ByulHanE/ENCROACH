"""이글라를 총기 팩에 넣기 (요구 #273): 모델 · LOD · 탄약(발사관만) · 텍스처 · 아이콘 · HUD · 표시/데이터/색인 · 소리 · 이름.
원작: Superb Warfare 9K38 이글라 (GPL-3.0) — 총기 팩 README 에 표기."""
import json, copy, math, sys, shutil, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left, V_right
SRC = '/tmp/igla'; SBW = '/tmp/sbw_jar/x/assets/superbwarfare'
GP = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{GP}/assets/encroach_gun'; D = f'{GP}/data/encroach_gun'
geo = json.load(open(f'{SRC}/igla_geo.json')); tex = f'{SRC}/igla_tex.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
def W(p, obj): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(obj, open(p, 'w'), indent=2, ensure_ascii=False)
def bones(g): return g['minecraft:geometry'][0]['bones']
def subtree(bs, root):
    names = {root}; ch = True
    while ch:
        ch = False
        for b in bs:
            if b.get('parent') in names and b['name'] not in names: names.add(b['name']); ch = True
    return names
W(f'{A}/geo_models/gun/igla_geo.json', geo)
lod = copy.deepcopy(geo); lod['minecraft:geometry'][0]['description']['identifier'] = 'geometry.igla_lod'; W(f'{A}/geo_models/gun/lod/igla.json', lod)
for d in ('uv', 'lod'): shutil.copy(tex, f'{A}/textures/gun/{d}/igla.png')
# 탄약: 발사관만 (그립스톡 · BCU · 팔 큐브 뺌)
tube = copy.deepcopy(geo); bs = bones(tube); tube['minecraft:geometry'][0]['description']['identifier'] = 'geometry.igla_tube'
drop = subtree(bs, 'gun_and_righthand') | subtree(bs, 'mag_and_lefthand')
for b in bs:
    if b['name'] in drop: b.pop('cubes', None)
    if b['name'] == 'thirdperson_hand': b.pop('rotation', None)
W(f'{A}/geo_models/ammo/igla_tube.json', tube); shutil.copy(tex, f'{A}/textures/ammo/uv/igla_tube.png')
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def slot(G, out, ang):
    im, _, _ = render(G, tex, rz(ang) @ V_right(), W=640, H=640, hide=HIDE, outline=True, light=(-0.3, 0.9, 0.6))
    a_ = np.asarray(im).astype(float); a_[..., :3] = np.clip(a_[..., :3] * 1.35 + 14, 0, 255); im = Image.fromarray(a_.astype(np.uint8), 'RGBA')
    im = im.crop(im.getbbox()); s = 62 / max(im.size); im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
    sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(out)
slot(f'{A}/geo_models/gun/igla_geo.json', f'{A}/textures/gun/slot/igla.png', 30)
slot(f'{A}/geo_models/ammo/igla_tube.json', f'{A}/textures/ammo/slot/igla_tube.png', 25)
flat = np.zeros((256, 256, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{A}/geo_models/gun/igla_geo.json', flat, V_left(), W=1600, H=560, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/igla.png')
# 소리 (SBW 이글라, GPL-3.0) — 잠금 소리는 잠식 쪽(5단계)
os.makedirs(f'{A}/tacz_sounds/igla', exist_ok=True)
for f in ('igla_9k38_fire_1p', 'igla_9k38_fire_3p', 'igla_9k38_reload'): shutil.copy(f'{SBW}/sounds/gun/igla_9k38/{f}.ogg', f'{A}/tacz_sounds/igla/{f}.ogg')
W(f'{A}/display/guns/igla_display.json', {
    "state_machine": "tacz:default_state_machine_v2", "model": "encroach_gun:gun/igla_geo", "texture": "encroach_gun:gun/uv/igla", "hud": "encroach_gun:gun/hud/igla",
    "lod": {"model": "encroach_gun:gun/lod/igla", "texture": "encroach_gun:gun/lod/igla"},
    "slot": "encroach_gun:gun/slot/igla", "animation": "encroach_gun:igla", "use_default_animation": "rifle", "third_person_animation": "encroach_javelin",
    "transform": {"scale": {"thirdperson": [0.7, 0.7, 0.7], "ground": [0.7, 0.7, 0.7], "fixed": [0.8, 0.8, 0.8]}},
    "muzzle_flash": {"type": "renew", "texture": "tacz:flash/common_muzzle_flash", "scale": 0.5, "smoke_scale": 2, "initial_speed_scale": 1},
    "iron_zoom": 2.5, "model_fov": 60, "zoom_model_fov": 40,
    "sounds": {"shoot": "encroach_gun:igla/igla_9k38_fire_1p", "shoot_3p": "encroach_gun:igla/igla_9k38_fire_3p",
               "reload_empty": "encroach_gun:igla/igla_9k38_reload", "reload_tactical": "encroach_gun:igla/igla_9k38_reload",
               "inspect": "tacz:rpg7/rpg7_inspect", "inspect_empty": "tacz:rpg7/rpg7_inspect_empty", "draw": "tacz:rpg7/rpg7_draw", "put_away": "tacz:rpg7/rpg7_put_away",
               "melee_push": "tacz:melee_stock/melee_stock_02", "melee_stock": "tacz:melee_stock/melee_stock_03"},
    "offhand_show": {"pos": [6, 24, 4], "rotate": [0, 0, 45], "scale": [0.4, 0.4, 0.4]},
    "hotbar_show": {"0": {"pos": [6, 18, -2], "rotate": [0, 0, 20], "scale": [0.4, 0.4, 0.4]}}})
W(f'{A}/display/ammo/igla_missile_display.json', {"model": "encroach_gun:ammo/igla_tube", "texture": "encroach_gun:ammo/uv/igla_tube", "slot": "encroach_gun:ammo/slot/igla_tube",
    "tracer_color": "#FFB040", "transform": {"scale": {"thirdperson": [0.5, 0.5, 0.5], "ground": [0.5, 0.5, 0.5], "fixed": [0.6, 0.6, 0.6]}}})
# 데이터: TaCZ 탄은 잠식 미사일로 바꿔 쏨 (IglaRule, 5단계) — 여기 피해는 자리값
W(f'{D}/data/guns/igla_data.json', {
    "allow_ammo_unload": False, "ammo": "encroach_gun:igla_missile", "ammo_amount": 1, "rpm": 30, "bolt": "open_bolt",
    "bullet": {"life": 0.5, "bullet_amount": 1, "damage": 1, "extra_damage": {"armor_ignore": 0.0, "head_shot_multiplier": 1}, "speed": 10, "gravity": 0.0, "knockback": 0, "friction": 0.0, "ignite": False, "pierce": 0},
    "reload": {"type": "magazine", "feed": {"empty": 3.0, "tactical": 3.0}, "cooldown": {"empty": 4.4, "tactical": 4.4}},
    "draw_time": 1.2, "put_away_time": 0.73, "aim_time": 0.45, "sprint_time": 0.3, "weight": 10.0,
    "movement_speed": {"base": -0.15, "aim": -0.35, "reload": -0.25}, "crawl_recoil_multiplier": 0.5, "can_slide": False, "fire_mode": ["semi"],
    "recoil": {"pitch": [{"time": 0, "value": [1.6, 1.6]}, {"time": 0.25, "value": [1.6, 1.6]}, {"time": 0.5, "value": [-0.4, -0.4]}, {"time": 0.9, "value": [0, 0]}],
               "yaw": [{"time": 0, "value": [-0.3, 0.3]}, {"time": 0.4, "value": [0, 0]}]},
    "inaccuracy": {"stand": 2, "move": 3, "sneak": 1.5, "lie": 1, "aim": 0.1}})
W(f'{D}/index/guns/igla.json', {"name": "encroach_gun.gun.igla.name", "display": "encroach_gun:igla_display", "data": "encroach_gun:igla_data",
                                 "tooltip": "encroach_gun.gun.igla.desc", "type": "rpg", "sort": 62})
W(f'{D}/index/ammo/igla_missile.json', {"name": "encroach_gun.ammo.igla_missile.name", "display": "encroach_gun:igla_missile_display", "stack_size": 1, "sort": 111})
W(f'{D}/tacz_tags/attachments/allow_attachments/igla.json', [])
for lang, n, desc, am in (('ko_kr', '9K38 이글라', '내 친구 재블린을 만나면 전해 줘. 날틀은 더 이상 없다고.', '이글라 미사일 발사관'),
                          ('en_us', '9K38 Igla', 'If you ever meet my friend Javelin, tell him: nothing left flying.', 'Igla Missile Tube')):
    p = f'{A}/lang/{lang}.json'; d = json.load(open(p)); d['encroach_gun.gun.igla.name'] = n; d['encroach_gun.gun.igla.desc'] = desc; d['encroach_gun.ammo.igla_missile.name'] = am; W(p, d)
print('ok')

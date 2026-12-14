"""사제 파이프 샷건을 총기 팩에 넣기 (요구 #278): 모델 · LOD(같은 모델) · 텍스처 · 슬롯 아이콘 · HUD 그림 · 표시/데이터/색인 · 소리 · 이름.
원작: Superb Warfare 수제 산탄총 (GPL-3.0) — 총기 팩 README 에 표기."""
import json, copy, math, sys, shutil, os
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left, V_right
SRC = '/tmp/ps'; SBW = '/tmp/sbw_jar/x/assets/superbwarfare'
GP = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{GP}/assets/encroach_gun'; D = f'{GP}/data/encroach_gun'; ID = 'pipe_shotgun'
geo = json.load(open(f'{SRC}/ps_geo.json')); tex = f'{SRC}/ps_tex.png'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
def W(p, obj): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(obj, open(p, 'w'), indent=2, ensure_ascii=False)
W(f'{A}/geo_models/gun/{ID}_geo.json', geo)
lod = copy.deepcopy(geo); lod['minecraft:geometry'][0]['description']['identifier'] = f'geometry.{ID}_lod'; W(f'{A}/geo_models/gun/lod/{ID}.json', lod)
for d in ('uv', 'lod'): os.makedirs(f'{A}/textures/gun/{d}', exist_ok=True); shutil.copy(tex, f'{A}/textures/gun/{d}/{ID}.png')
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
im, _, _ = render(f'{A}/geo_models/gun/{ID}_geo.json', tex, rz(20) @ V_right(), W=640, H=640, hide=HIDE, outline=True, light=(-0.3, 0.9, 0.6))
a_ = np.asarray(im).astype(float); a_[..., :3] = np.clip(a_[..., :3] * 1.45 + 18, 0, 255); im = Image.fromarray(a_.astype(np.uint8), 'RGBA')
im = im.crop(im.getbbox()); s = 60 / max(im.size); im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(f'{A}/textures/gun/slot/{ID}.png')
flat = np.zeros((256, 256, 4), np.uint8); flat[...] = (215, 215, 215, 255)
im, _, _ = render(f'{A}/geo_models/gun/{ID}_geo.json', flat, V_left(), W=1600, H=900, hide=HIDE, outline=False)
a = np.asarray(im).astype(float); m = a[..., 3] > 0; g = a[..., :3].mean(-1, keepdims=True); g = 150 + (g - g[m].min()) / max(1, np.ptp(g[m])) * 105
a[..., :3] = np.clip(g, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA'); im = im.crop(im.getbbox())
s = min(376 / im.width, 120 / im.height); im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
hud = Image.new('RGBA', (384, 128), (0, 0, 0, 0)); hud.paste(im, ((384 - im.width) // 2, (128 - im.height) // 2), im); hud.save(f'{A}/textures/gun/hud/{ID}.png')
# 소리 (SBW 수제 산탄총, GPL-3.0)
os.makedirs(f'{A}/tacz_sounds/{ID}', exist_ok=True)
SLOW = 1.25                     # 재장전 1.25배 느리게 (사용자 요청) — 동작(anim_ps.SLOW) · 데이터 · 소리 같은 비율
for f in ('homemade_shotgun_fire_1p', 'homemade_shotgun_fire_3p'):
    shutil.copy(f'{SBW}/sounds/gun/homemade_shotgun/{f}.ogg', f'{A}/tacz_sounds/{ID}/{f}.ogg')
import subprocess
for f in ('homemade_shotgun_reload_normal', 'homemade_shotgun_reload_empty'):     # 음높이는 그대로, 길이만 늘림 (atempo)
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', f'{SBW}/sounds/gun/homemade_shotgun/{f}.ogg', '-filter:a', f'atempo={1 / SLOW:.4f}',
                    '-c:a', 'libvorbis', '-q:a', '5', f'{A}/tacz_sounds/{ID}/{f}.ogg'], check=True)
W(f'{A}/display/guns/{ID}_display.json', {
    "state_machine": "encroach_gun:pipe_shotgun_state_machine",   # 꽉 찼을 때 R = 바라보기 (요구 #283)
    "model": f"encroach_gun:gun/{ID}_geo", "texture": f"encroach_gun:gun/uv/{ID}", "hud": f"encroach_gun:gun/hud/{ID}",
    "lod": {"model": f"encroach_gun:gun/lod/{ID}", "texture": f"encroach_gun:gun/lod/{ID}"},
    "slot": f"encroach_gun:gun/slot/{ID}", "animation": f"encroach_gun:{ID}", "use_default_animation": "pistol", "third_person_animation": "default",
    "transform": {"scale": {"thirdperson": [0.7, 0.7, 0.7], "ground": [0.7, 0.7, 0.7], "fixed": [1.4, 1.4, 1.4]}},
    "muzzle_flash": {"type": "renew", "texture": "tacz:flash/common_muzzle_flash", "scale": 0.8, "smoke_scale": 2.5, "initial_speed_scale": 1.5, "smoke_particle_count": 24},
    "iron_zoom": 1.15, "model_fov": 60, "zoom_model_fov": 50,
    "sounds": {"shoot": f"encroach_gun:{ID}/homemade_shotgun_fire_1p", "shoot_3p": f"encroach_gun:{ID}/homemade_shotgun_fire_3p",
               "reload_empty": f"encroach_gun:{ID}/homemade_shotgun_reload_empty", "reload_tactical": f"encroach_gun:{ID}/homemade_shotgun_reload_normal",
               "inspect": "tacz:db_short/db_short_inspect", "inspect_empty": "tacz:db_short/db_short_inspect_empty",
               "draw": "tacz:db_short/db_short_draw", "put_away": "tacz:db_short/db_short_put_away"},
    "offhand_show": {"pos": [2, 20, 4], "rotate": [0, 0, 60], "scale": [0.5, 0.5, 0.5]},
    "hotbar_show": {"0": {"pos": [-2, 20, 3], "rotate": [-180, 0, 120], "scale": [0.5, 0.5, 0.5]}}})
# 데이터 (조금 약하게: SBW 합계 60 → 40, 퍼짐 크게, 머리 ×1.25 — 사용자 선택)
W(f'{D}/data/guns/{ID}_data.json', {
    "allow_ammo_unload": True, "ammo": "tacz:12g", "rpm": 300, "ammo_amount": 2, "bolt": "open_bolt", "force_aim_exit_on_reload": True,
    "bullet": {"life": 0.3, "bullet_amount": 12, "damage": 40,
               "extra_damage": {"armor_ignore": 0.15, "head_shot_multiplier": 1.25,
                                "damage_adjust": [{"distance": 6, "damage": 40}, {"distance": 12, "damage": 28}, {"distance": "infinite", "damage": 14}]},
               "speed": 110, "gravity": 0.18, "knockback": 0.6, "friction": 0.06, "ignite": False, "pierce": 1},
    "reload": {"type": "magazine", "feed": {"empty": round(3.3 * SLOW, 3), "tactical": round(2.5 * SLOW, 3)}, "cooldown": {"empty": round(4.2 * SLOW, 3), "tactical": round(3.3 * SLOW, 3)}},
    "draw_time": 0.45, "put_away_time": 0.3, "aim_time": 0.15, "sprint_time": 0.1, "weight": 1.2,
    "movement_speed": {"base": 0.0, "aim": 0, "reload": 0.1},
    "crawl_recoil_multiplier": 0.5, "can_slide": False, "fire_mode": ["semi"],
    "recoil": {"pitch": [{"time": 0, "value": [4.5, 4.5]}, {"time": 0.3, "value": [4.5, 4.5]}, {"time": 0.5, "value": [-1.3, -1.3]}, {"time": 0.7, "value": [0, 0]}],
               "yaw": [{"time": 0, "value": [-1.8, 1.8]}, {"time": 0.3, "value": [-1.8, 1.8]}, {"time": 0.5, "value": [0.2, 0.2]}, {"time": 0.7, "value": [0, 0]}]},
    "inaccuracy": {"stand": 5.5, "move": 6.0, "sneak": 5.0, "lie": 5.0, "aim": 4.8}})
W(f'{D}/index/guns/{ID}.json', {"name": f"encroach_gun.gun.{ID}.name", "display": f"encroach_gun:{ID}_display", "data": f"encroach_gun:{ID}_data",
                                "tooltip": f"encroach_gun.gun.{ID}.desc", "type": "shotgun", "sort": 40})
W(f'{D}/tacz_tags/attachments/allow_attachments/{ID}.json', [])
for lang, name, desc in (('ko_kr', '사제 파이프 샷건', '동아시아의 섬나라 ○○에서도 그 성능은 이미 증명됐다고 전해지지만, 급조한 만큼 오래 쓰기는 힘들어 보인다.'),
                         ('en_us', 'Pipe Shotgun', 'They say it already proved itself in ○○, an island nation in East Asia — but thrown together like this, it won\'t last long.')):
    p = f'{A}/lang/{lang}.json'; d = json.load(open(p)); d[f'encroach_gun.gun.{ID}.name'] = name; d[f'encroach_gun.gun.{ID}.desc'] = desc; W(p, d)
print('ok')

"""나무 각목(encroach_gun:wood_plank)을 잠식 총기 팩에 LR Tactical 근접무기로 넣음 (요구 #286, 4단계).
모델 · 텍스처 = plank_model.py (잠식 자체), 동작 = anim_plank.py, 수치 = 사용자 선택 '방망이보다 약하게'."""
import sys, os, json, math, shutil, subprocess
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_persp
ROOT = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{ROOT}/assets/encroach_gun'; DT = f'{ROOT}/data/encroach_gun'; ID = 'wood_plank'; TMP = '/tmp/plank'
HERE = os.path.dirname(os.path.abspath(__file__))
def W(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False); open(p, 'a').write('\n')
subprocess.run([sys.executable, f'{HERE}/plank_model.py', TMP], check=True)
os.makedirs(f'{A}/geo_models/melee', exist_ok=True); os.makedirs(f'{A}/textures/melee/slot', exist_ok=True)
shutil.copy(f'{TMP}/{ID}_geo.json', f'{A}/geo_models/melee/{ID}_geo.json')
shutil.copy(f'{TMP}/{ID}_uv.png', f'{A}/textures/melee/{ID}_uv.png')
# 1인칭 동작
os.makedirs(f'{A}/animations/melee', exist_ok=True)
subprocess.run([sys.executable, f'{HERE}/anim_plank.py', f'{A}/animations/melee/{ID}.animation.json'], check=True)
# 소리 (잠식 합성)
subprocess.run([sys.executable, f'{HERE}/plank_sounds.py', f'{A}/tacz_sounds/melee/{ID}'], check=True)
# 슬롯 아이콘 64×64 — 손잡이 왼쪽 아래 → 끝 오른쪽 위 대각선 (TaCZ 아이콘처럼 밝게 · 진한 테두리)
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
VS = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)
im, _, _ = render(f'{TMP}/{ID}_geo.json', f'{TMP}/{ID}_uv.png', rz(45) @ np.array([[1, 0, 0], [0, math.cos(0.35), -math.sin(0.35)], [0, math.sin(0.35), math.cos(0.35)]]) @ VS,
                  W=1400, H=1400, hide=('camera', 'views', 'positioning', 'lefthand', 'righthand'), outline=True, light=(-0.25, 0.85, 0.6))
a = np.asarray(im).astype(float); a[..., :3] = np.clip(a[..., :3] * 1.2 + 8, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA').crop(im.getbbox())
s = min(62 / im.width, 62 / im.height); im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(f'{A}/textures/melee/slot/{ID}.png')
# 표시 (display) — 형식은 LR Tactical 근접무기, 위치 값은 같은 세로 두 손 둔기(방망이) 배치에서 시작
W(f'{A}/display/melee/{ID}.json', {
    "model": f"encroach_gun:melee/{ID}_geo", "animation": f"encroach_gun:melee/{ID}", "state_machine": "lrtactical:default_melee_state_machine",
    "texture": f"encroach_gun:melee/{ID}_uv", "slot_texture": f"encroach_gun:melee/slot/{ID}",
    "sounds": {"crit": "minecraft:entity.player.attack.crit", "attack_left_hit": "minecraft:entity.player.attack.strong",
               "attack_right_hit": "minecraft:entity.zombie.attack_wooden_door"},
    "transforms": {"thirdperson_righthand": {"translation": [0, 2.5, 1]}, "thirdperson_lefthand": {"translation": [0, 2.5, 1]},
                   "ground": {"rotation": [45, 0, 0], "translation": [0, 6, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [4.5, 4, 0]},
                   "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [5.5, -5.5, 0], "scale": [0.8, 0.8, 0.8]}}})
# 수치 — 근접무기 기준(요구 #287): 감염 인간(체력 26 · 방어 2 · 머리 9.1 · 흉부 18.2) 머리 2방 · 몸통 4~5방
#   각목 왼쪽 5.5(방어 뒤 5.4) → 머리 2방 · 흉부 4방 · 복부 5방 / 오른쪽 ×1.5 = 8.25 → 머리 2방 · 흉부 3방
W(f'{DT}/index/melee/{ID}.json', {
    "sort": 10, "name": f"encroach_gun.melee.{ID}.name", "tooltip": f"encroach_gun.melee.{ID}.desc", "type": "lrtactical:normal", "base_item": "lrtactical:melee",
    "data": {"attributes": {"generic.attack_damage": 4.5, "minecraft:generic.movement_speed": {"amount": -0.03, "operation": "percent"}},
             "draw_time": 20, "put_away_time": 12, "max_durability": 120, "enchantment_value": 15,
             "attack": {"attack_left": {"factor": 1.0, "knockback": 0.25, "cooldown": 16, "delay": 7, "durability_damage": 1,
                                        "hitbox": {"type": "cone", "max_range": 4, "max_angle": 100, "exclude_self": True}},
                        "attack_right": {"factor": 1.5, "knockback": 0.35, "cooldown": 34, "delay": 12, "durability_damage": 2,
                                         "hitbox": {"type": "cone", "max_range": 4, "max_angle": 60, "exclude_self": True}}}}})
# 제작법 — LR 전술 제작대의 근접무기 탭: 판자 4 · 실 2 (테이프 대신)
W(f'{DT}/recipe/melee/{ID}.json', {"type": "tacz:gun_smith_table_crafting",
    "materials": [{"item": {"tag": "minecraft:planks"}, "count": 4}, {"item": {"tag": "c:strings"}, "count": 2}],
    "result": {"type": "custom", "group": "lrtactical:melee",
               "item": {"id": "lrtactical:melee", "components": {"minecraft:custom_data": {"MeleeWeaponId": f"encroach_gun:{ID}"}}}}})
for lang, name, desc in (('ko_kr', '나무 각목', '공사장에서 주워 온 각목. 손잡이에 테이프를 감았다. 없는 것보단 낫다.'),
                         ('en_us', 'Wooden Plank', 'A length of lumber picked up from a building site, tape wrapped round the grip. Better than nothing.')):
    p = f'{A}/lang/{lang}.json'; d = json.load(open(p)); d[f'encroach_gun.melee.{ID}.name'] = name; d[f'encroach_gun.melee.{ID}.desc'] = desc; W(p, d)
print('installed', ID)

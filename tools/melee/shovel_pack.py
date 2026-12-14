"""삽(encroach_gun:shovel) 설치 (4단계). 사용자 결정: 공사용 둥근 삽 · 오래 쓴 그대로 · 왼쪽 = 사선 내려치기 · 오른쪽 = 날 끝으로 아래 찍기.
수치(#287): 왼쪽 5.2 (방어 뒤 5.1 → 감염 인간 머리 2 · 흉부 4) — 기준 아래쪽 대신 넓고 밀침 큼. 오른쪽 ×1.5 = 7.8."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_pack import install
install({
    'id': 'shovel', 'model': 'shovel_model.py', 'anim': 'anim_shovel.py', 'sounds': 'shovel_sounds.py', 'sort': 13, 'icon_tilt': 45, 'icon_front': True, 'icon_pitch': 0,
    'display_sounds': {"crit": "minecraft:entity.player.attack.crit", "attack_left_hit": "minecraft:entity.player.attack.knockback", "attack_right_hit": "minecraft:entity.player.attack.strong"},
    'transforms': {"thirdperson_righthand": {"translation": [0, 2.5, 1]}, "thirdperson_lefthand": {"translation": [0, 2.5, 1]},
                   "ground": {"rotation": [45, 0, 0], "translation": [0, 6, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [4.5, 4, 0]},
                   "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [5.5, -5.5, 0], "scale": [0.65, 0.65, 0.65]}},
    'data': {"attributes": {"generic.attack_damage": 4.2, "minecraft:generic.movement_speed": {"amount": -0.05, "operation": "percent"}},
             "draw_time": 22, "put_away_time": 14, "max_durability": 180, "enchantment_value": 12,
             "attack": {"attack_left": {"factor": 1.0, "knockback": 0.6, "cooldown": 19, "delay": 8, "durability_damage": 1,
                                        "hitbox": {"type": "cone", "max_range": 3.8, "max_angle": 110, "exclude_self": True}},
                        "attack_right": {"factor": 1.5, "knockback": 0.3, "cooldown": 32, "delay": 11, "durability_damage": 2,
                                         "hitbox": {"type": "cone", "max_range": 4.0, "max_angle": 45, "exclude_self": True}}}},
    'lang': {'ko_kr': ('삽', '공사장 창고에서 굴러다니던 녹슨 삽. 흙 대신 감염체 머리를 퍼 담기에도 쓸 만하다.'),
             'en_us': ('Shovel', 'A rusty shovel left lying in a construction shed. Works for scooping infected heads as well as dirt.')},
})

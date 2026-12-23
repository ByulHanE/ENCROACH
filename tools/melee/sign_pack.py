"""도로 표지판(encroach_gun:road_sign) 설치 (4단계). 사용자 결정: 동그라미 진입 금지 · 뽑아서 바로 씀 · 왼쪽 = 가로 크게 휩쓸기 · 오른쪽 = 판 면으로 정면 내려찍기.
수치(#287): 왼쪽 6.0 (방어 뒤 5.9 → 감염 인간 머리 2 · 흉부 4) — 가장 세지만 가장 느림 · 가장 넓음. 오른쪽 ×1.5 = 9.0."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_pack import install
install({
    'id': 'road_sign', 'model': 'sign_model.py', 'anim': 'anim_sign.py', 'sounds': 'sign_sounds.py', 'sort': 14, 'icon_tilt': 45, 'icon_front': True, 'icon_pitch': 0,
    'display_sounds': {"crit": "minecraft:entity.player.attack.crit", "attack_left_hit": "minecraft:entity.player.attack.knockback", "attack_right_hit": "minecraft:entity.player.attack.strong"},
    'transforms': {"thirdperson_righthand": {"translation": [0, 2.5, 1]}, "thirdperson_lefthand": {"translation": [0, 2.5, 1]},
                   "ground": {"rotation": [45, 0, 0], "translation": [0, 6, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [4.5, 4, 0]},
                   "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [5.5, -5.5, 0], "scale": [0.6, 0.6, 0.6]}},
    'data': {"attributes": {"generic.attack_damage": 5.0, "minecraft:generic.movement_speed": {"amount": -0.10, "operation": "percent"}},
             "draw_time": 26, "put_away_time": 16, "max_durability": 160, "enchantment_value": 8,
             "attack": {"attack_left": {"factor": 1.0, "knockback": 0.8, "cooldown": 25, "delay": 10, "durability_damage": 1,
                                        "hitbox": {"type": "cone", "max_range": 3.8, "max_angle": 130, "exclude_self": True}},
                        "attack_right": {"factor": 1.5, "knockback": 0.5, "cooldown": 38, "delay": 14, "durability_damage": 2,
                                         "hitbox": {"type": "cone", "max_range": 3.8, "max_angle": 50, "exclude_self": True}}}},
    'lang': {'ko_kr': ('도로 표지판', '길가에서 뽑아 온 진입 금지 표지판. 들어오지 말라는 뜻을 아주 확실하게 전해 준다.'),
             'en_us': ('Road Sign', 'A no-entry sign torn out of the roadside. Gets the message across very clearly.')},
})

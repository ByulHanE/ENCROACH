"""소방도끼(encroach_gun:fire_axe) 설치 (요구 #294 4단계). 전리품 전용(제작법 없음) — 상자: compat/MeleeLoot.java.
수치 기준(#287): 감염 인간 머리 2방 · 몸통 4~5방. 무거운 무기 → 기준 위쪽 + 느림 + 좁고 깊게."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_pack import install
install({
    'id': 'fire_axe', 'model': 'axe_model.py', 'anim': 'anim_axe.py', 'sounds': 'axe_sounds.py', 'sort': 11, 'icon_tilt': 45,
    'display_sounds': {"crit": "minecraft:entity.player.attack.crit", "attack_left_hit": "minecraft:entity.player.attack.strong", "attack_right_hit": "minecraft:entity.zombie.break_wooden_door"},
    'transforms': {"thirdperson_righthand": {"translation": [0, 2.5, 1]}, "thirdperson_lefthand": {"translation": [0, 2.5, 1]},
                   "ground": {"rotation": [45, 0, 0], "translation": [0, 6, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [4.5, 4, 0]},
                   "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [5.5, -5.5, 0], "scale": [0.8, 0.8, 0.8]}},
    # 왼쪽 6.0 (방어 뒤 5.9): 감염 인간 머리 2 · 흉부 4 / 오른쪽 ×1.5 = 9.0 (8.86): 머리 2 · 흉부 3
    'data': {"attributes": {"generic.attack_damage": 5, "minecraft:generic.movement_speed": {"amount": -0.06, "operation": "percent"}},
             "draw_time": 24, "put_away_time": 14, "max_durability": 250, "enchantment_value": 14,
             "attack": {"attack_left": {"factor": 1.0, "knockback": 0.35, "cooldown": 20, "delay": 8, "durability_damage": 1,
                                        "hitbox": {"type": "cone", "max_range": 3.5, "max_angle": 90, "exclude_self": True}},
                        "attack_right": {"factor": 1.5, "knockback": 0.5, "cooldown": 38, "delay": 13, "durability_damage": 2,
                                         "hitbox": {"type": "cone", "max_range": 3.5, "max_angle": 40, "exclude_self": True}}}},
    'lang': {'ko_kr': ('소방도끼', '건물 비상함에 걸려 있던 새 소방도끼. 문짝도 감염체도 한 번에 쪼갠다.'),
             'en_us': ('Fire Axe', 'A brand-new fire axe taken from a building\'s emergency cabinet. Splits doors and the infected alike.')},
})

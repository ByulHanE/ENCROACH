"""카타나(encroach_gun:katana) 설치 (4단계). 사용자 결정: 실제 카타나 · 날 매끄럽게 · 오른쪽 = 정면 크게 내려베기 · 상자는 나중에(지금은 전리품 · 제작법 없음).
수치(#287): 왼쪽 5.8 (방어 뒤 5.7 → 감염 인간 머리 2 · 흉부 4), 빠름 0.65초 · 넓게 110°. 오른쪽 ×1.5 = 8.7, 1.5초, 원뿔 40°."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_pack import install
install({
    'id': 'katana', 'model': 'katana_model.py', 'anim': 'anim_katana.py', 'sounds': 'katana_sounds.py', 'sort': 12, 'icon_tilt': 45,
    'display_sounds': {"crit": "minecraft:entity.player.attack.crit", "attack_left_hit": "minecraft:entity.player.attack.sweep", "attack_right_hit": "minecraft:entity.player.attack.strong"},
    'transforms': {"thirdperson_righthand": {"translation": [0, 2.5, 1]}, "thirdperson_lefthand": {"translation": [0, 2.5, 1]},
                   "ground": {"rotation": [45, 0, 0], "translation": [0, 6, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [4.5, 4, 0]},
                   "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [5.5, -5.5, 0], "scale": [0.75, 0.75, 0.75]}},
    'data': {"attributes": {"generic.attack_damage": 4.8},
             "draw_time": 18, "put_away_time": 12, "max_durability": 200, "enchantment_value": 18,
             "attack": {"attack_left": {"factor": 1.0, "knockback": 0.15, "cooldown": 13, "delay": 4, "durability_damage": 1,
                                        "hitbox": {"type": "cone", "max_range": 3.5, "max_angle": 110, "exclude_self": True}},
                        "attack_right": {"factor": 1.5, "knockback": 0.3, "cooldown": 30, "delay": 11, "durability_damage": 2,
                                         "hitbox": {"type": "cone", "max_range": 3.5, "max_angle": 40, "exclude_self": True}}}},
    'lang': {'ko_kr': ('카타나', '누군가의 집 장식장에 걸려 있던 진짜 일본도. 손질이 잘 되어 있어 날이 아직 살아 있다.'),
             'en_us': ('Katana', 'A real Japanese sword that hung in someone\'s display cabinet. Well kept — the edge is still keen.')},
})

"""곤봉 4종 설치 (4단계). 사용자 결정: 종류 4가지 전부 · 오래 쓴 그대로 · 둥글고 매끄럽게 · 왼쪽 = 빠른 내려치기 연타 · 오른쪽 = 끝으로 찌르고 밀쳐내기. 한 손.
수치(#287): 감염 인간 방어 2 뒤 왼쪽 ≥ 4.55 이어야 머리 2방 → 원래 4.6 안은 방어 뒤 4.53 이라 4.65 로 올림.
  python3 baton_pack.py [kind ...]   (없으면 4종 모두)"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_pack import install
TF = {"thirdperson_righthand": {"translation": [0, 1.5, 1]}, "thirdperson_lefthand": {"translation": [0, 1.5, 1]},
      "ground": {"rotation": [45, 0, 0], "translation": [0, 4, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [3, 3, 0]},
      "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [4, -4, 0], "scale": [0.9, 0.9, 0.9]}}
SND = {"crit": "minecraft:entity.player.attack.crit", "attack_left_hit": "minecraft:entity.player.attack.strong", "attack_right_hit": "minecraft:entity.player.attack.knockback"}
def data(dmg, dur, ench, draw, put, lcd, ldel, rcd, rdel, move=0.0, lkb=0.3, rkb=1.0):
    d = {"attributes": {"generic.attack_damage": round(dmg - 1, 2)}, "draw_time": draw, "put_away_time": put, "max_durability": dur, "enchantment_value": ench,
         "attack": {"attack_left": {"factor": 1.0, "knockback": lkb, "cooldown": lcd, "delay": ldel, "durability_damage": 1,
                                    "hitbox": {"type": "cone", "max_range": 3.0, "max_angle": 90, "exclude_self": True}},
                    "attack_right": {"factor": 1.5, "knockback": rkb, "cooldown": rcd, "delay": rdel, "durability_damage": 1,
                                     "hitbox": {"type": "ray", "max_range": 3.0, "penetration": 0}}}}
    if move: d["attributes"]["minecraft:generic.movement_speed"] = {"amount": move, "operation": "percent"}
    return d
SPECS = {
    'wood_club': (15, data(4.8, 150, 10, 14, 10, 11, 4, 22, 7), ('나무 곤봉', '단단한 나무를 깎아 만든 곤봉. 끝에 묻은 얼룩은 아마 페인트는 아닐 것이다.'),
                  ('Wooden Club', 'A club carved from hard wood. The stain on the end is probably not paint.')),
    'pipe_club': (16, data(5.2, 260, 8, 16, 10, 13, 5, 24, 8, move=-0.03, lkb=0.35, rkb=1.1), ('쇠파이프 곤봉', '수도관 토막에 테이프를 감은 곤봉. 무겁고 녹슬었지만 부러질 일은 없다.'),
                  ('Pipe Club', 'A length of water pipe wrapped in tape. Heavy and rusty, but it will never break.')),
    'riot_baton': (17, data(4.65, 300, 10, 14, 10, 10, 4, 20, 7), ('진압봉', '검은 고무 진압봉. 가볍고 튼튼해 오래 휘둘러도 지치지 않는다.'),
                   ('Riot Baton', 'A black rubber baton. Light and tough — you can swing it all day.')),
    'expandable_baton': (18, data(4.65, 220, 12, 14, 10, 10, 4, 20, 7), ('삼단봉', '휘두르면 철컥 펼쳐지는 삼단봉. 접으면 주머니에도 들어간다.'),
                         ('Expandable Baton', 'Snaps open with a flick. Folded, it fits in a pocket.')),
}
for kind in (sys.argv[1:] or SPECS):
    sort, dat, ko, en = SPECS[kind]
    install({'id': kind, 'model': 'baton_model.py', 'model_args': [kind], 'anim': 'anim_baton.py', 'anim_args': [kind], 'sounds': 'baton_sounds.py', 'sound_args': [kind],
             'sort': sort, 'icon_tilt': 45, 'display_sounds': SND, 'transforms': TF, 'data': dat, 'lang': {'ko_kr': ko, 'en_us': en}})

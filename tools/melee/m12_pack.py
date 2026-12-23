"""근접무기 12종 설치 (요구 #305 ④) — melee_pack.install 공용. 수치 = 연구 시트 제안값 (m12_spec).
  python3 m12_pack.py [id ...]   (없으면 12종 모두)"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from melee_pack import install
import m12_spec as SP


def hitbox(h):
    if h[0] == 'cone': return {"type": "cone", "max_range": h[1], "max_angle": h[2], "exclude_self": True}
    return {"type": "ray", "max_range": h[1], "penetration": h[2]}


def data(s):
    d = {"attributes": {"generic.attack_damage": round(s['D'] - 1, 2)},
         "draw_time": 20 if s['two'] else 14, "put_away_time": 14 if s['two'] else 10, "max_durability": s['dur'], "enchantment_value": 12,
         "attack": {"attack_left": {"factor": 1.0, "knockback": s['kb'], "cooldown": s['cd'], "delay": SP.delay(s['cd']), "durability_damage": 1, "hitbox": hitbox(s['lhit'])},
                    "attack_right": {"factor": s['R'], "knockback": s['rkb'], "cooldown": s['rcd'], "delay": SP.delay(s['rcd'], True), "durability_damage": 2,
                                     "hitbox": hitbox(s['rhit'])}}}
    if s['mv']: d["attributes"]["minecraft:generic.movement_speed"] = {"amount": s['mv'] / 100, "operation": "percent"}
    return d


def tf(s):
    L = s['L']
    if L > 80:   # 두 손 긴 무기
        return {"thirdperson_righthand": {"translation": [0, 2.5, 1]}, "thirdperson_lefthand": {"translation": [0, 2.5, 1]},
                "ground": {"rotation": [45, 0, 0], "translation": [0, 6, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [4.5, 4, 0]},
                "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [5.5, -5.5, 0], "scale": [0.5, 0.5, 0.5]}}
    return {"thirdperson_righthand": {"translation": [0, 1.5, 1]}, "thirdperson_lefthand": {"translation": [0, 1.5, 1]},
            "ground": {"rotation": [45, 0, 0], "translation": [0, 4, 0]}, "gui": {"rotation": [0, 0, -45], "translation": [3, 3, 0]},
            "head": {"translation": [0, 4.75, 0]}, "fixed": {"rotation": [0, 0, 45], "translation": [4, -4, 0], "scale": [0.9, 0.9, 0.9]}}


BLUNT = {'claw_hammer', 'pipe_wrench', 'frying_pan', 'sledgehammer', 'boxing_gloves'}
for wid in (sys.argv[1:] or list(SP.W)):
    s = SP.get(wid)
    snd = {"crit": "minecraft:entity.player.attack.crit",
           "attack_left_hit": "minecraft:entity.player.attack.knockback" if wid in BLUNT else "minecraft:entity.player.attack.sweep",
           "attack_right_hit": "minecraft:entity.player.attack.strong"}
    install({'id': wid, 'model': 'm12_models.py', 'model_args': [wid], 'anim': 'm12_anim.py', 'anim_args': [wid], 'sounds': 'm12_sounds.py', 'sound_args': [wid],
             'sort': s['sort'], 'icon_tilt': 45, 'icon_glove': wid == 'boxing_gloves', 'icon_front': wid == 'frying_pan', 'icon_pitch': 0 if wid == 'frying_pan' else 20,
             'display_sounds': snd, 'transforms': tf(s), 'data': data(s),
             'lang': {'ko_kr': (s['ko'], s['dko']), 'en_us': (s['en'], s['den'])}})

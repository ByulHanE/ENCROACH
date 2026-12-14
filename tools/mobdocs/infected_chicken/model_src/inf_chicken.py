"""Infected chicken. Cause of death: its NECK WAS WRUNG - the head now dangles from a stretched, bare, broken neck
and lolls with every step. Rot and the oldest fungus grow around the broken neck. Feathers are plucked in patches,
one wing is stripped to the bone, the beak is split open. One eye burnt out, one glowing."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from inflib import *
FEA = [(150, 146, 136), (180, 176, 166), (204, 200, 190), (220, 216, 206)]
SKIN = [(150, 108, 100), (170, 124, 114), (188, 142, 130), (200, 156, 144)]
body = hide(FEA, rot90=True, blood=2, wounds=[
    {"face": "top", "cx": 0.5, "cy": 0.1, "rx": 0.45, "ry": 0.18, "kind": "raw", "decay": 1.3, "fuzz": 0.6},   # around the neck stump
    {"face": "left", "cx": 0.4, "cy": 0.6, "rx": 0.2, "ry": 0.15, "kind": "raw"},                              # plucked patches
    {"face": "right", "cx": 0.6, "cy": 0.3, "rx": 0.2, "ry": 0.18, "kind": "raw"}])
neck = hide(SKIN, blood=1, mottle=0.2, wounds=[{"face": "front", "cx": 0.5, "cy": 0.2, "rx": 0.6, "ry": 0.2, "kind": "raw"},
                                                 {"face": "back", "cx": 0.5, "cy": 0.85, "rx": 0.6, "ry": 0.2, "kind": "raw", "decay": 1.0}])
head = hide(FEA, blood=1, eyes=[("left", 0.3, 0.3, "glow"), ("right", 0.7, 0.3, "hollow"), ("front", 0.15, 0.25, "hollow"), ("front", 0.85, 0.25, "glow")])
beak = flat([(150, 110, 30), (190, 146, 46), (220, 176, 70), (236, 196, 96)])
wattle = flat([(90, 20, 24), (120, 30, 32), (146, 40, 40), (160, 52, 50)])
wing = hide(FEA, blood=2)
leg = flat([(150, 110, 30), (180, 136, 40), (206, 160, 56), (220, 176, 70)])
pnt = painters(body=body, neck=neck, head=head, beak=beak, wattle=wattle, wing=wing, leg=leg)
FUNGI = [mushroom("neck_shroom_a", (-1.8, -3.4, 3.1), (-1.57, -0.5, 0), 1, 3, "red"),      # rim of the broken neck
         mushroom("neck_shroom_b", (1.6, -3.0, 3.1), (-1.57, 0.55, 0), 1, 2, "brown_s"),
         mushroom("neck_shroom_c", (0.4, -1.6, 3.1), (-1.57, 0.2, 0), 1, 2, "red_s")]
parts = [
    part("body", (0, 16, 0), [cube((-3, -4, -3), (6, 8, 6), "body")], (1.5708, 0, 0), FUNGI),
    # bare neck, broken: bent forward, the head dangling from it
    part("neck", (0, 13, -3), [cube((-1, -4, -1), (2, 4, 2), "neck"), cube((-0.5, -2.5, 0.6), (1, 1, 1), "bone")], (-0.6, 0, 0.2), [
        part("head", (0, -4, 0), [cube((-2, -5, -2), (4, 5, 3), "head")], (1.1, 0, 1.0), [
            part("beak_upper", (0, -3, -2), [cube((-2, -1, -2), (4, 1, 2), "beak")], (-0.2, 0, 0)),
            part("beak_lower", (0, -2, -2), [cube((-1.5, 0, -2), (3, 1, 2), "beak")], (0.6, 0, 0)),
            part("wattle", (0, -1, -2), [cube((-1, 0, -1), (2, 2, 1), "wattle")])])]),
    part("right_wing", (-3, 13, 0), [cube((-1, 0, -2.5), (1, 1, 5), "bone"), cube((-1, 1, -0.5), (1, 3, 1), "bone")], (0, 0, 0.5)),   # stripped to bone
    part("left_wing", (3, 13, 0), [cube((0, 0, -3), (1, 4, 6), "wing")], (0, 0, -0.1)),
    part("right_leg", (-1.5, 19, 1), [cube((-0.5, 0, -0.5), (1, 4, 1), "leg"), cube((-1, 4, -2), (3, 1, 3), "leg")]),
    part("left_leg", (1.5, 19, 1), [cube((-0.5, 0, -0.5), (1, 4, 1), "leg"), cube((-1, 4, -2), (3, 1, 3), "leg")]),
]
anims = [
    ("right_leg", "pitch", f"cos({W})*1.4*limbDistance"), ("left_leg", "pitch", f"cos({W}+PI)*1.4*limbDistance"),
    # the broken neck: the head lolls and swings with every step, snaps up when it attacks
    ("neck", "pitch", f"-0.6+sin({W}*2.0)*0.25*limbDistance-{SNAP}*0.8+sin(age*0.1)*0.08"),
    ("neck", "roll", f"0.2+sin(age*0.07)*0.1+{TWITCH}*0.5"),
    ("head", "roll", f"1.0+sin({W})*0.5*limbDistance+sin(age*0.13)*0.15-{SNAP}*0.9"),
    ("head", "pitch", f"1.1+cos({W})*0.3*limbDistance-{SNAP}*0.7"),
    ("beak_lower", "pitch", f"0.6+abs(sin(age*0.6))*0.3*attack+{SNAP}*0.4"),
    ("right_wing", "roll", f"0.5+abs(sin(age*0.9))*0.6*attack+max(0.0,sin(age*0.27)-0.9)*5.0"),   # spasming bone wing
    ("left_wing", "roll", f"-0.1-abs(sin(age*0.9+1.0))*0.8*attack"),
    ("body", "roll", f"sin({W})*0.08*limbDistance+{SHUDDER}"),
]
TENT = []; JAVA_EXTRA = ""
m, pose, anims, tex, idx = build("감염 닭", parts, pnt, anims, TENT, seed=13)
HERO = (m, pose, anims, tex)

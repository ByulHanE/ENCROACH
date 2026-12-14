import sys, numpy as np
sys.path.insert(0, '/tmp/cine'); sys.path.insert(0, '/tmp/pig/anim')
import models as Mo, fk
from eng import render, Box
from PIL import Image
TEX = '/tmp/pig/src/textures/infected_pig.png'
EYES = '/tmp/pig/src/textures/infected_pig_eyes.png'
EMPTY = np.zeros((4, 4, 4), np.uint8)
def frame_of(pose):
    fr = {}
    for n, a in pose.items():
        k = fk.KEY[n]; p = fk.P[k]
        off = p.off + np.asarray(a.get('p', (0, 0, 0)), float); rot = p.rot + np.asarray(a.get('r', (0, 0, 0)), float)
        sc = np.asarray(a.get('s', (1, 1, 1)), float)
        fr[k] = list(off) + list(rot) + list(sc) + [1]
    return fr
def shot(pose, yaw_cam=np.pi - 0.75, pitch=0.25, dist=5.6, h=0.8, fov=28, size=(480, 320), eyes=True):
    bx = Mo.build(fk.M, TEX, (2.0, 0.0, 2.0), 0.0, frame=frame_of(pose), eyes=EYES if eyes else None)
    tgt = np.array([2.0, h, 2.0])
    cam = tgt + np.array([np.sin(yaw_cam) * np.cos(pitch), -np.sin(pitch), np.cos(yaw_cam) * np.cos(pitch)]) * dist * -1
    cy = np.arctan2(tgt[0] - cam[0], tgt[2] - cam[2]); cp = np.arctan2(tgt[1] - cam[1], np.hypot(tgt[0] - cam[0], tgt[2] - cam[2]))
    bg = (236, 234, 228)
    bx.append(Box((2.0, -0.02, 2.0), (8, 0.02, 8), None, bg, 0.0, 1, 1.0))
    env = dict(amb=1.05, fog=bg, fogd=(200, 300), sky=(bg, bg), maxd=30)
    return Image.fromarray(render(EMPTY, bx, cam, cy, cp, 0, fov, size, env))

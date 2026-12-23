import sys, numpy as np
sys.path.insert(0, '/tmp/cine'); sys.path.insert(0, '/tmp/chick/anim')
import models as Mo, fk
from eng import render, Box
from PIL import Image
TEX = '/tmp/chick/cock/infected_chicken.png'
EYES = '/tmp/chick/cock/infected_chicken_eyes.png'
EMPTY = np.zeros((4, 4, 4), np.uint8)
def frame_of(pose):
    fr = {}
    for n, a in pose.items():
        k = fk.KEY[n]; p = fk.P[k]
        off = p.off + np.asarray(a.get('p', (0, 0, 0)), float); rot = p.rot + np.asarray(a.get('r', (0, 0, 0)), float)
        sc = np.asarray(a.get('s', (1, 1, 1)), float)
        fr[k] = list(off) + list(rot) + list(sc) + [1]
    return fr
def shot(pose, yaw_cam=np.pi - 0.75, pitch=0.28, dist=3.3, h=0.62, fov=28, size=(480, 320), flip=False, wall=False):
    root = None; lift = 0.0
    if flip:   # 천장에 매달림: 몸을 뒤집어 위쪽에
        root = fk.rz(np.pi); lift = 0.0
    bx = Mo.build(fk.M, TEX, (2.0, 0.0 if not flip else 2.05, 2.0), 0.0, frame=frame_of(pose), root=root, eyes=EYES)
    tgt = np.array([2.0, h if not flip else 1.75, 2.0])
    cam = tgt + np.array([np.sin(yaw_cam) * np.cos(pitch), -np.sin(pitch), np.cos(yaw_cam) * np.cos(pitch)]) * dist * -1
    cy = np.arctan2(tgt[0] - cam[0], tgt[2] - cam[2]); cp = np.arctan2(tgt[1] - cam[1], np.hypot(tgt[0] - cam[0], tgt[2] - cam[2]))
    bg = (236, 234, 228)
    if flip: bx.append(Box((2.0, 2.55, 2.0), (6, 0.02, 6), None, (200, 198, 192), 0.0, 1, 1.0))
    else: bx.append(Box((2.0, -0.02, 2.0), (6, 0.02, 6), None, bg, 0.0, 1, 1.0))
    env = dict(amb=1.05, fog=bg, fogd=(200, 300), sky=(bg, bg), maxd=30)
    return Image.fromarray(render(EMPTY, bx, cam, cy, cp, 0, fov, size, env))

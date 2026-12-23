"""ACR 대원 v2: 모드 PMC 관절 모델 + PmcPose + ZeroContact 실제 장비 + TaCZ 실제 총."""
import numpy as np
import models as Mo, acr, geo as GE
from eng import rx, ry, rz

def look(fwd, up=(0, 1, 0)):
    f = np.asarray(fwd, float); f = f / np.linalg.norm(f)
    r = np.cross(f, np.asarray(up, float))
    if np.linalg.norm(r) < 1e-6: r = np.array([1.0, 0, 0])
    r /= np.linalg.norm(r); u = np.cross(r, f)
    return np.stack([r, u, f], 1)   # 열: 오른쪽, 위, 앞

HOOKS = None
def soldier(pos, yaw, ch, skin='acr/rifleman_0.png', gun='hk416d', items=('helmet', 'vest', 'rig', 'mask', 'pack', 'armband'),
            gun_mode='auto', gun_pitch=None, gun_yaw=0.0, lod=True):
    m = acr.model()
    R, off = acr.root_of(ch)
    hooks = GE.gear_hooks(items)
    gear_boxes = []; hand = {}
    def mk(part):
        def f(M2, o2, tow, Rws):
            if part in hooks:
                def place(p): return tow(o2 + M2 @ p)
                place.R = Rws @ M2
                for g, tp, bn in hooks[part]:
                    gear_boxes.extend(GE.boxes_under(g, tp, bn, place))
        return f
    def mkhand(key):
        def f(M2, o2, tow, Rws):
            hand[key] = tow(o2 + M2 @ np.array([-1.0 if 'right' in key else 1.0, 6.0, 0.0]))
        return f
    extra = {p: mk(p) for p in ('head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg')}
    extra['right_arm/lower'] = mkhand('right_arm/lower'); extra['left_arm/lower'] = mkhand('left_arm/lower')
    out = Mo.build(m, skin, pos, yaw, frame=acr.frame(ch), root=R, rootoff=off, extra=extra)
    out += gear_boxes
    if gun and 'right_arm/lower' in hand:
        hp = hand['right_arm/lower']; lp = hand.get('left_arm/lower', hp)
        f = np.array([np.sin(yaw), 0, np.cos(yaw)])
        if gun_mode == 'hands':
            d = lp - hp; d = d / max(np.linalg.norm(d), 1e-6)
        else:
            pitch = gun_pitch if gun_pitch is not None else 0.0
            yw = yaw + gun_yaw
            d = np.array([np.sin(yw) * np.cos(pitch), np.sin(pitch), np.cos(yw) * np.cos(pitch)])
        Rg = look(d)
        out += GE.gun_boxes(gun, hp, Rg, 0.6, lod)
    return out, hand

"""조로구모 FK / 다리 IK 도구 (모델 Java 좌표, px, y 아래 +, 앞 -z)."""
import sys, numpy as np
sys.path.insert(0, '/tmp/cine')
import models as Mo
J = '/tmp/cine/spider2/out/InfectedSpiderModel.java'
M = Mo.load(J); P = M['parts']
KEY = {k.split('/')[-1]: k for k in P}
CH = {}
for k, p in P.items():
    CH[k.split('/')[-1]] = [c.split('/')[-1] for c in p.children]
def rx(a): c, s = np.cos(a), np.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a): c, s = np.cos(a), np.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a): c, s = np.cos(a), np.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def Rz(r): return rz(r[2]) @ ry(r[1]) @ rx(r[0])
def local(name, pose):
    p = P[KEY[name]]; off = p.off.copy(); rot = p.rot.copy(); sc = np.ones(3)
    a = pose.get(name)
    if a:
        if 'r' in a: rot = rot + np.asarray(a['r'], float)
        if 'p' in a: off = off + np.asarray(a['p'], float)
        if 's' in a: sc = np.asarray(a['s'], float)
    return off, rot, sc
def chain(name):
    out = []
    k = KEY[name]
    while k:
        out.append(k.split('/')[-1]); k = P[k].parent
    return out[::-1]
def xform(name, pose, root=(np.eye(3), np.zeros(3))):
    M_, o = root
    for n in chain(name):
        off, rot, sc = local(n, pose)
        o = o + M_ @ off; M_ = M_ @ Rz(rot) @ np.diag(sc)
    return M_, o
def tip(leg, pose):
    M_, o = xform('leg_%s_tarsus' % leg, pose)
    return o + M_ @ np.array([0, 0, 2.5])
LEGS = ['r1', 'r2', 'r3', 'r4', 'l1', 'l2', 'l3', 'l4']
REST = {l: tip(l, {}) for l in LEGS}
if __name__ == '__main__':
    for l in LEGS: print(l, np.round(REST[l], 2))

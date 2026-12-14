"""안쪽 부품(롤 등)이 포장 큐브 밖으로 나오는지 검사 — 쉼 자세에서 안쪽 큐브 표면 점을 포장 큐브 합집합과 비교."""
import sys, json, numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import load, bone_mats, hidden
from geolib import Rbed
S = 1 / 2.2

def cubes(path, pred):
    g, b = load(path); M = bone_mats(b); out = []
    for n, bb in b.items():
        if not pred(b, n): continue
        BR, Bt = M[n]
        for c in bb.get('cubes', []):
            o = np.array(c['origin'], float); s = np.array(c['size'], float)
            Rc = Rbed(c.get('rotation')); pc = np.array(c.get('pivot', o + s / 2), float)
            out.append((o, s, Rc, pc, BR, Bt))
    return out

def surface_pts(cs, k=5):
    P = []
    t = np.linspace(0, 1, k)
    for o, s, Rc, pc, BR, Bt in cs:
        for a in t:
            for b_ in t:
                for f in range(6):
                    ax = f // 2; v = [a, b_]; q = np.insert(np.array(v), ax, f % 2)
                    p = o + q * s; p = pc + (p - pc) @ Rc.T; P.append(p @ BR.T + Bt)
    return np.array(P)

def inside(P, cs, margin):
    ok = np.zeros(len(P), bool)
    for o, s, Rc, pc, BR, Bt in cs:
        q = (P - Bt) @ BR; q = pc + (q - pc) @ Rc     # 역변환
        lo, hi = o + margin, o + s - margin
        ok |= np.all((q >= lo) & (q <= hi), axis=1)
    return ok

if __name__ == '__main__':
    path, outer, inner = sys.argv[1], sys.argv[2].split(','), sys.argv[3].split(',')
    margin = float(sys.argv[4]) if len(sys.argv) > 4 else 0.0
    O = cubes(path, lambda b, n: hidden(b, n, outer))
    I = cubes(path, lambda b, n: hidden(b, n, inner))
    P = surface_pts(I)
    ok = inside(P, O, margin * S)
    bad = P[~ok]
    print(f'안쪽 점 {len(P)} 중 밖으로 나온 점 {len(bad)}')
    if len(bad):
        cm = np.stack([-bad[:, 2] / S, bad[:, 1] / S, bad[:, 0] / S], 1)
        print('  나온 곳 (cm X,Y,Z) 예:', np.round(cm[:5], 2).tolist(), ' X 범위', cm[:, 0].min().round(2), cm[:, 0].max().round(2))

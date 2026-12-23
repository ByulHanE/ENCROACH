import sys; sys.path.insert(0, '.')
import preview as P, numpy as np, itertools
from scipy.optimize import minimize
B = [(-0.8, 0.2), (-0.4, 0.5), (-0.2, 0.8), (-110, 30), (-40, 90), (-70, 70)]
def err(v, tgt, f=1):
    for x, (lo, hi) in zip(v, B):
        if x < lo or x > hi: return 1e6
    a, b = P.cig_ends(list(v), f)
    return ((a[0]-tgt[0][0])/40)**2+((a[1]-tgt[0][1])/40)**2+((a[2]-tgt[0][2])/0.05)**2+((b[0]-tgt[1][0])/30)**2+((b[1]-tgt[1][1])/30)**2+((b[2]-tgt[1][2])/0.08)**2
def fit(tgt, f=1):
    best = None
    for rx, ry, rz in itertools.product((-90, -60, -30), (0, 40, 80), (-40, 0, 40)):
        r = minimize(err, [-0.5, 0.0, 0.4, rx, ry, rz], args=(tgt, f), method='Nelder-Mead', options={'maxiter': 3000})
        if best is None or r.fun < best.fun: best = r
    return [round(float(v), 3) for v in best.x], best.fun
if __name__ == "__main__":
    v, e = fit(((250, 300, 0.15), (292, 226, 0.42)))
    print("mouth R", v, e, P.cig_ends(v))

def pts(k, f, name, ps):
    M = P.item_matrix(P.pre(k, f), f, name)
    return [P.screen(M, (p[0] / 16, p[1] / 16, p[2] / 16)) for p in ps]
def fitpts(name, ps, tgt, f=1, start=(-0.4, 0.0, 0.2)):
    def e(v):
        for x, (lo, hi) in zip(v, B):
            if x < lo or x > hi: return 1e6
        s = 0
        for a, t in zip(pts(list(v), f, name, ps), tgt): s += ((a[0]-t[0])/30)**2 + ((a[1]-t[1])/30)**2 + ((a[2]-t[2])/0.06)**2
        return s
    best = None
    for rx, ry, rz in itertools.product((-40, 0, 20), (-20, 20, 60), (-30, 0, 30)):
        r = minimize(e, [*start, rx, ry, rz], method='Nelder-Mead', options={'maxiter': 3000})
        if best is None or r.fun < best.fun: best = r
    return [round(float(v), 3) for v in best.x], best.fun

"""자세 맞추기: 담배 · 불꽃 끝점이 화면의 목표 자리에 오도록 손 자세(x,y,z,rx,ry,rz) 찾기. 팔이 카메라에 너무 붙지 않게 벌점"""
import sys; sys.path.insert(0, '.')
import preview as P, numpy as np, itertools, json
from scipy.optimize import minimize
B = [(-1.0, 0.3), (-0.5, 0.5), (-0.3, 0.8), (-140, 60), (-90, 100), (-90, 90)]
def handdepth(k, f=1):
    M = P.pre(k, f); v = M @ np.array([f * 0.56, -0.52, -0.72, 1.0]); return -v[2]
def solve(getpts, tgt, f=1, mind=0.42, w=(25, 25, 0.05)):
    def e(v):
        for x, (lo, hi) in zip(v, B):
            if x < lo or x > hi: return 1e6
        s = sum(((a[0]-t[0])/w[0])**2 + ((a[1]-t[1])/w[1])**2 + ((a[2]-t[2])/w[2])**2 for a, t in zip(getpts(list(v)), tgt))
        d = handdepth(list(v), f)
        if d < mind: s += ((mind - d) / 0.03) ** 2
        return s
    best = None
    for rx, ry, rz in itertools.product((-90, -45, 0, 30), (-40, 10, 60), (-40, 0, 40)):
        for x0 in ((-0.4, 0.0, 0.1), (-0.2, -0.1, 0.0)):
            r = minimize(e, [*x0, rx, ry, rz], method='Nelder-Mead', options={'maxiter': 2500})
            if best is None or r.fun < best.fun: best = r
    return [round(float(v), 3) for v in best.x], round(best.fun, 2)
def pts(name, ps, f=1): return lambda k: [P.screen(P.item_matrix(P.pre(k, f), f, name), (p[0] / 16, p[1] / 16, p[2] / 16)) for p in ps]
cig = lambda k: list(P.cig_ends(k, 1))
if __name__ == "__main__":
    PK = [(7.9, 13.5, 8.1), (7.9, 6.5, 8.1)]
    packm, e1 = solve(pts("smoke_packcig_2", PK), [(255, 300, 0.33), (292, 205, 0.50)])
    got = pts("smoke_packcig_2", PK)(packm); print("PACKM", packm, e1, got, handdepth(packm))
    mouth, e2 = solve(cig, got, w=(12, 12, 0.03)); print("MOUTH", mouth, e2, cig(mouth), handdepth(mouth))
    tip = cig(mouth)[1]
    light, e3 = solve(pts("smoke_flame", [(8, 12.4, 8), (8, 3, 8)]), [(tip[0] - 2, tip[1] + 5, tip[2]), (tip[0] + 10, tip[1] + 70, tip[2])]); print("LIGHTER", light, e3, handdepth(light))
    match, e4 = solve(pts("smoke_match_flame", [(8, 14.2, 8), (8, 2, 8)]), [(tip[0] - 2, tip[1] + 5, tip[2]), (tip[0] + 40, tip[1] + 70, tip[2])]); print("MATCH", match, e4, handdepth(match))
    p = "/home/claude/encroach/src/main/resources/assets/encroach/smoke_anim.json"; j = json.load(open(p))
    j["poses"].update({"PACKM": packm, "MOUTH": mouth, "LIGHTER": light, "MATCH": match})
    json.dump(j, open(p, "w"), ensure_ascii=False, indent=1)

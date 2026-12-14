"""잠식 살 메시 (직접 만듦): 마크 플레이어 상자 모양을 관절 근처에서 잘게 나누고 관절 가중치를 우리가 정함."""
import json, sys
J = {n: i for i, n in enumerate(["Root","Thigh_R","Leg_R","Knee_R","Thigh_L","Leg_L","Knee_L","Torso","Chest","Head","Shoulder_R","Arm_R","Hand_R","Tool_R","Elbow_R","Shoulder_L","Arm_L","Hand_L","Tool_L","Elbow_L"])}
def blend(a, b, lo, hi):
    """y <= lo: a, y >= hi: b, 사이: 부드럽게 (smoothstep)"""
    def w(y):
        if y <= lo: return [(a, 1.0)]
        if y >= hi: return [(b, 1.0)]
        t = (y - lo) / (hi - lo); t = t * t * (3 - 2 * t)
        return [(a, round(1 - t, 4)), (b, round(t, 4))]
    return w
def build(slim):
    pos, uvs, nor, wts, parts = [], [], [], [], {}
    NORM = {'top': (0, -1, 0), 'bottom': (0, 1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}
    nidx = {k: i for i, k in enumerate(NORM)}
    for v in NORM.values(): nor += list(v)
    def vert(p, uv, wf):
        pos.extend(round(c, 4) for c in p); uvs.extend([round(uv[0] / 64, 6), round(uv[1] / 64, 6)])
        e = []
        for j, w in wf(p[1]): e += [J[j], w]
        wts.append(e); return len(wts) - 1
    def box(name, u, v, x0, y0, z0, w, h, d, g, wf, rings):
        tris = parts.setdefault(name, [])
        X0, Y0, Z0, X1, Y1, Z1 = x0 - g, y0 - g, z0 - g, x0 + w + g, y0 + h + g, z0 + d + g
        fu = [u, u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w]; fv = [v, v + d, v + d + h]
        def quad(face, pts):                      # pts: 4 x (pos, uv) 시계 · 반시계 상관없이 두 삼각형
            ids = [vert(p, uv, wf) for p, uv in pts]; n = nidx[face]
            for a, b, c in ((0, 1, 2), (0, 2, 3)): tris.extend([ids[a], ids[a], n, ids[b], ids[b], n, ids[c], ids[c], n])
        # 옆면: 고리(y)마다 띠로 나눔. 모델 y → 그림 v = fv[1] + (y - y0) (부풀림 g 는 그림에 안 넣음)
        ys = sorted(set([y0] + [r for r in rings if y0 < r < y0 + h] + [y0 + h]))
        def Y(y): return Y0 if y == y0 else Y1 if y == y0 + h else y
        for a, b in zip(ys, ys[1:]):
            va, vb = fv[1] + (a - y0), fv[1] + (b - y0)
            quad('north', [((X0, Y(a), Z0), (fu[1], va)), ((X1, Y(a), Z0), (fu[2], va)), ((X1, Y(b), Z0), (fu[2], vb)), ((X0, Y(b), Z0), (fu[1], vb))])
            quad('south', [((X1, Y(a), Z1), (fu[4], va)), ((X0, Y(a), Z1), (fu[5], va)), ((X0, Y(b), Z1), (fu[5], vb)), ((X1, Y(b), Z1), (fu[4], vb))])
            quad('west', [((X0, Y(a), Z1), (fu[0], va)), ((X0, Y(a), Z0), (fu[1], va)), ((X0, Y(b), Z0), (fu[1], vb)), ((X0, Y(b), Z1), (fu[0], vb))])
            quad('east', [((X1, Y(a), Z0), (fu[2], va)), ((X1, Y(a), Z1), (fu[4], va)), ((X1, Y(b), Z1), (fu[4], vb)), ((X1, Y(b), Z0), (fu[2], vb))])
        quad('top', [((X0, Y0, Z1), (fu[1], fv[0])), ((X1, Y0, Z1), (fu[2], fv[0])), ((X1, Y0, Z0), (fu[2], fv[1])), ((X0, Y0, Z0), (fu[1], fv[1]))])
        quad('bottom', [((X0, Y1, Z1), (fu[2], fv[0])), ((X1, Y1, Z1), (fu[3], fv[0])), ((X1, Y1, Z0), (fu[3], fv[1])), ((X0, Y1, Z0), (fu[2], fv[1]))])
    head = lambda y: [('Head', 1.0)]
    torso = blend('Chest', 'Torso', 4, 8); TR = [4, 5, 6, 7, 8]
    armR = blend('Arm_R', 'Hand_R', 4, 8); armL = blend('Arm_L', 'Hand_L', 4, 8); AR = [4, 5, 6, 7, 8]
    legR = blend('Thigh_R', 'Leg_R', 16, 20); legL = blend('Thigh_L', 'Leg_L', 16, 20); LR = [16, 17, 18, 19, 20]
    aw = 3 if slim else 4
    for name, u, v, g in (('head', 0, 0, 0), ('hat', 32, 0, 0.5)): box(name, u, v, -4, -8, -4, 8, 8, 8, g, head, [])
    for name, u, v, g in (('torso', 16, 16, 0), ('jacket', 16, 32, 0.25)): box(name, u, v, -4, 0, -2, 8, 12, 4, g, torso, TR)
    for name, u, v, g in (('rightArm', 40, 16, 0), ('rightSleeve', 40, 32, 0.25)): box(name, u, v, -4 - aw, 0, -2, aw, 12, 4, g, armR, AR)
    for name, u, v, g in (('leftArm', 32, 48, 0), ('leftSleeve', 48, 48, 0.25)): box(name, u, v, 4, 0, -2, aw, 12, 4, g, armL, AR)
    for name, u, v, g in (('rightLeg', 0, 16, 0), ('rightPants', 0, 32, 0.25)): box(name, u, v, -3.9, 12, -2, 4, 12, 4, g, legR, LR)
    for name, u, v, g in (('leftLeg', 16, 48, 0), ('leftPants', 0, 48, 0.25)): box(name, u, v, -0.1, 12, -2, 4, 12, 4, g, legL, LR)
    return {'positions': pos, 'uvs': uvs, 'normals': nor, 'weights': wts, 'parts': parts}
OUT = '/home/claude/encroach/src/main/resources/assets/encroach/rig/'
for slim, f in ((False, 'body_wide.json'), (True, 'body_slim.json')):
    m = build(slim); json.dump(m, open(OUT + f, 'w'), separators=(',', ':')); print(f, len(m['positions']) // 3, 'verts', {k: len(v) // 9 for k, v in m['parts'].items()})

"""토르크 트리아스 검수: 반복 이음새 · 땅 · 발 · 판정 지점"""
import sys, json, numpy as np
sys.path.insert(0, '/tmp/pig/anim')
import anims as A, fk
ALL = [k.split('/')[-1] for k in fk.P]
def corners(pose, names):
    pts = []
    for n in names:
        k = fk.KEY[n]; p = fk.P[k]; M_, o = fk.xform(n, pose)
        for c in p.cubes:
            cs = c['min'] + c['size'] * np.array([[a, b, d] for a in (0, 1) for b in (0, 1) for d in (0, 1)])
            pts.append(o + cs @ M_.T)
    return np.concatenate(pts)
def W(p): return [round(float(v), 2) for v in (-p[0] / 16, (24 - p[1]) / 16, -p[2] / 16)]   # 블록: 옆(+오른쪽) · 높이 · 앞
def run_seq(n):
    L = A.A[n]['ticks']; prev = None; out = []
    if A.A[n]['loop']:
        for t in range(0, L + 1): _, prev = A.evaluate(n, t, prev)
    for t in range(0, L + 1):
        p, prev = A.evaluate(n, t, prev); out.append((p, prev))
    return out
def at(n, t): return run_seq(n)[t][0]
def far(n, pose):
    """뼈 n 의 큐브 꼭짓점 중 회전 중심에서 가장 먼 점 (엄니 끝)"""
    k = fk.KEY[n]; p = fk.P[k]; M_, o = fk.xform(n, pose)
    best = None
    for c in p.cubes:
        cs = c['min'] + c['size'] * np.array([[a, b, d] for a in (0, 1) for b in (0, 1) for d in (0, 1)])
        for q in cs:
            if best is None or np.linalg.norm(q) > np.linalg.norm(best): best = q
    return o + M_ @ best
if __name__ == '__main__':
    rep = {}
    for n, a in A.A.items():
        L = a['ticks']; seq = [x[0] for x in run_seq(n)]
        low = [corners(p, ALL)[:, 1].max() for p in seq]
        r = dict(sink_px=round(max(low) - 24, 2))
        if n not in ('WALLOW', 'DEATH', 'AMBUSH'):
            tips = np.array([[fk.tip(l, p) for l in fk.LEGS] for p in seq])
            r['foot_err_px'] = round(float(np.abs(tips[:, :, 1] - np.array([fk.REST[l][1] for l in fk.LEGS])).max()), 2)
        if a['loop']:
            def vec(p): return np.concatenate([np.concatenate([v.get('r', (0, 0, 0)), v.get('p', (0, 0, 0)), v.get('s', (1, 1, 1))]) for k_, v in sorted(p.items())])
            r['seam'] = round(float(np.abs(vec(seq[-1]) - vec(seq[0])).max()), 3) if set(seq[-1]) == set(seq[0]) else -1
        r['max_step_deg'] = round(float(np.degrees(max(np.abs(np.array(seq[i + 1][k].get('r', (0, 0, 0))) - np.array(seq[i][k].get('r', (0, 0, 0)))).max() for i in range(L) for k in seq[i] if k in seq[i + 1]))), 1)
        rep[n] = r
    hit = {}
    p = at('GORE', 10); tl, tr = far('tusk_l_3', p), far('tusk_r_3', p)
    hit['GORE@10 엄니 끝 L'] = W(tl); hit['GORE@10 엄니 끝 R'] = W(tr)
    hit['GORE@10 코 끝'] = W(corners(p, ['snout'])[corners(p, ['snout'])[:, 2].argmin()])
    for t in (9, 10, 11, 12):
        p = at('TUSK_SWEEP', t); hit['SWEEP@%d 엄니 끝 L/R' % t] = [W(far('tusk_l_3', p)), W(far('tusk_r_3', p))]
    for t in (10, 16):
        p = at('TRAMPLE', t); hit['TRAMPLE@%d 앞발 L/R' % t] = [W(fk.tip('fl', p)), W(fk.tip('fr', p))]
    p = at('DIRT_KICK', 12); hit['DIRT@12 뒷발 L/R'] = [W(fk.tip('hl', p)), W(fk.tip('hr', p))]
    p = at('IDLE', 0); hit['IDLE 엄니 끝 L'] = W(far('tusk_l_3', p)); c = corners(p, ALL); hit['몸 길이 앞/뒤 · 높이'] = [W(c[c[:, 2].argmin()]), W(c[c[:, 2].argmax()]), W(c[c[:, 1].argmin()])]
    json.dump(dict(anim=rep, hit=hit), open('/tmp/pig/anim/review.json', 'w'), ensure_ascii=False, indent=1)
    for k, v in rep.items(): print(k, v)
    for k, v in hit.items(): print(k, v)

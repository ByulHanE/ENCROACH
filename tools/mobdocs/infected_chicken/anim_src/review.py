"""코카트리스 검수: 반복 이음새 · 땅 · 발 · 판정 지점"""
import sys, json, numpy as np
sys.path.insert(0, '/tmp/chick/anim')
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
def at(n, t):
    prev = None
    for k in range(0, t + 1): p, prev = A.evaluate(n, k, prev)
    return p
if __name__ == '__main__':
    rep = {}
    for n, a in A.A.items():
        L = a['ticks']; prev = None; seq = []
        if a['loop']:
            for t in range(0, L + 1): _, prev = A.evaluate(n, t, prev)
        for t in range(0, L + 1): p, prev = A.evaluate(n, t, prev); seq.append(p)
        low = [corners(p, ALL)[:, 1].max() for p in seq]
        r = dict(sink_px=round(max(low) - 24, 2))
        tips = np.array([[fk.tip(l, p) for l in fk.LEGS] for p in seq])
        r['foot_below_px'] = round(float(tips[:, :, 1].max() - 24), 2)
        if a['loop']:
            def vec(p): return np.concatenate([np.concatenate([v.get('r', (0, 0, 0)), v.get('p', (0, 0, 0)), v.get('s', (1, 1, 1))]) for k_, v in sorted(p.items())])
            r['seam'] = round(float(np.abs(vec(seq[-1]) - vec(seq[0])).max()), 3) if set(seq[-1]) == set(seq[0]) else -1
        r['max_step'] = round(max(float(np.abs(np.concatenate([np.concatenate([seq[i + 1][k].get('r', (0, 0, 0))]) - np.concatenate([seq[i][k].get('r', (0, 0, 0))]) for k in seq[i] if k in seq[i + 1]])).max()) for i in range(L)), 3)
        rep[n] = r
    hit = {}
    p = at('PECK', 8); M_, o = fk.xform('beak_upper', p); hit['PECK@8 부리 끝'] = W(o + M_ @ np.array([0, -0.5, -2]))
    p = at('POUNCE', 14); c = corners(p, ['body', 'neck', 'head']); f = c[c[:, 2].argmin()]; hit['POUNCE@14 몸 앞 끝'] = W(f)
    p = at('SPUR_KICK', 10); M_, o = fk.xform('leg_r_foot', p); hit['KICK@10 오른발 끝'] = W(o + M_ @ np.array([0.5, 0.5, -2]))
    p = at('TAIL_WRAP', 12); M_, o = fk.xform('tail_4', p); hit['TAIL@12 꼬리 끝'] = W(o + M_ @ np.array([0, -3, 0]))
    json.dump(dict(anim=rep, hit=hit), open('/tmp/chick/anim/review.json', 'w'), ensure_ascii=False, indent=1)
    for k, v in rep.items(): print(k, v)
    for k, v in hit.items(): print(k, v)

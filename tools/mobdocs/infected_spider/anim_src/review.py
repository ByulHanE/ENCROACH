"""조로구모 검수: 반복 이음새 · 땅 높이 · 발 미끄러짐 · 공격 판정 지점"""
import sys, json, numpy as np
sys.path.insert(0, '/tmp/cine/spider_anim')
import anims as A, fk
def corners(pose, names):
    pts = []
    for n in names:
        k = fk.KEY[n]; p = fk.P[k]; M_, o = fk.xform(n, pose)
        for c in p.cubes:
            mn = c['min']; sz = c['size']
            cs = mn + sz * np.array([[a, b, d] for a in (0, 1) for b in (0, 1) for d in (0, 1)])
            pts.append(o + cs @ M_.T)
    return np.concatenate(pts) if pts else np.zeros((0, 3))
ALL = [k.split('/')[-1] for k in fk.P]
def W(p): return np.array([-p[0] / 16, (24 - p[1]) / 16, -p[2] / 16])    # 블록: x 오른쪽 · y 위 · z 앞
rep = {}
for n, a in A.A.items():
    L = a['ticks']; prev = None; seq = []
    if a['loop']:
        for t in range(0, L + 1): _, prev = A.evaluate(n, t, prev)
    for t in range(0, L + 1):
        p, prev = A.evaluate(n, t, prev); seq.append(p)
    r = {}
    # 땅: 가장 낮은 점 (Java y 최대)
    low = [corners(p, ALL)[:, 1].max() for p in seq]
    r['lowest_px_below_ground'] = round(max(low) - 24, 2); r['highest_lowest'] = round(24 - min(low), 2)
    # 발끝 y (디딘 발)
    tips = np.array([[fk.tip(l, p) for l in fk.LEGS] for p in seq])
    r['foot_below_ground_px'] = round(float(tips[:, :, 1].max() - 24), 2)
    if a['loop']:
        def vec(p): return np.concatenate([np.concatenate([v.get('r', (0, 0, 0)), v.get('p', (0, 0, 0))]) for k_, v in sorted(p.items())])
        d_seam = np.abs(vec(seq[-1]) - vec(seq[0])).max() if set(seq[-1]) == set(seq[0]) else -1
        d_step = max(np.abs(vec(seq[i + 1]) - vec(seq[i])).max() for i in range(L - 1) if set(seq[i]) == set(seq[i + 1]))
        r['seam_jump'] = round(float(d_seam), 3); r['max_step'] = round(float(d_step), 3)
    rep[n] = r
# 공격 판정 지점
def at(n, t):
    prev = None
    for k in range(0, t + 1): p, prev = A.evaluate(n, k, prev)
    return p
hit = {}
p = at('BITE', 12)
fang = corners(p, ['chLo', 'chLi', 'chRi', 'chRo'])
f = fang[fang[:, 2].argmin()]
hit['BITE@12 협각 끝 (앞 · 높이 블록)'] = [round(-f[2] / 16, 2), round((24 - f[1]) / 16, 2)]
p0 = at('IDLE', 0); f0 = corners(p0, ['chLo', 'chLi', 'chRi', 'chRo']); f0 = f0[f0[:, 2].argmin()]
hit['IDLE 협각 끝 (앞 · 높이)'] = [round(-f0[2] / 16, 2), round((24 - f0[1]) / 16, 2)]
p = at('STAB', 10)
for l in ('l1', 'r1'): hit['STAB@10 %s 발끝 (옆 · 높이 · 앞)' % l] = [round(v, 2) for v in W(fk.tip(l, p))]
p = at('STAB', 6)
for l in ('l1',): hit['STAB@6 %s 발끝 최고 (옆 · 높이 · 앞)' % l] = [round(v, 2) for v in W(fk.tip(l, p))]
p = at('SHOOT_WEB', 14)
sp = corners(p, ['sp0_2', 'sp1_2', 'sp2_2', 'sp3_2']); c = sp.mean(0)
hit['WEB@14 배 끝 촉수 중심 (옆 · 높이 · 앞)'] = [round(v, 2) for v in W(c)]
json.dump(dict(anim=rep, hit=hit), open('/tmp/cine/spider_anim/review.json', 'w'), ensure_ascii=False, indent=1)
for k, v in rep.items(): print(k, v)
for k, v in hit.items(): print(k, v)

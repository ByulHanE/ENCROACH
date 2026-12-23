"""LR Tactical 근접무기 3종 원작 데이터 분석 (참고용 수치만 뽑음 — 원작 모델·텍스처는 복사하지 않음)."""
import sys, json, collections
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import tris, load
TX = '/tmp/lrt_jar/assets/lrtactical/textures/melee/'
W = {'dagger': 'dagger_uv', 'karambit': 'karambit_uv', 'baseball_bat': 'baseball_bat_uv'}
HIDE = ('camera', 'view', 'views', 'positioning', 'lefthand', 'righthand', 'left', 'right', 'constraint', 'bone38')
out = {}
for n, t in W.items():
    G = f'/tmp/lrt/{n}_geo.json'; Q, T = tris(G, TX + t + '.png', hide=HIDE)
    P = np.concatenate([q[0] for q in Q]); lo, hi = P.min(0), P.max(0); sz = hi - lo
    ax = int(np.argmax(sz)); g, bones = load(G)
    cubes = [(b['name'], c) for b in g['bones'] if not any(h in b['name'] for h in ('hand', 'left', 'right', 'camera', 'view', 'position', 'ground', 'fixed', 'constraint', 'bone38', 'muzzle'))
             for c in b.get('cubes', [])]
    rot = sum(1 for _, c in cubes if c.get('rotation') and any(abs(v) > 1e-6 for v in c['rotation']))
    inf = sorted(set(round(c.get('inflate', 0), 4) for _, c in cubes))
    smin = min(min(c['size'][i] for i in range(3) if c['size'][i] > 0) for _, c in cubes)
    # 단면 프로필: 긴 축을 따라 0.5 간격, 각 구간의 다른 두 축 폭
    o = [i for i in range(3) if i != ax]; prof = []
    step = 0.5 if sz[ax] < 20 else 1.0
    for a in np.arange(lo[ax], hi[ax], step):
        m = (P[:, ax] >= a) & (P[:, ax] < a + step)
        # 사각형 면을 구간과 겹치는지로 보기
        sel = [q[0] for q in Q if q[0][:, ax].min() < a + step and q[0][:, ax].max() > a]
        if not sel: prof.append((round(a, 2), 0, 0)); continue
        S = np.concatenate(sel)
        prof.append((round(float(a), 2), round(float(S[:, o[0]].max() - S[:, o[0]].min()), 2), round(float(S[:, o[1]].max() - S[:, o[1]].min()), 2)))
    # 팔레트: 면 넓이 가중 텍스처 평균색을 묶음
    cols = collections.Counter()                                   # 겉에 보이는 색만: 6방향 조명 없는 렌더의 픽셀
    from render import render, V_right, V_left, V_top, V_front, rx_, ry_
    for V in (V_right(), V_left(), V_top(), V_front(), rx_(180) @ V_top(), ry_(180) @ V_front()):
        im, _, _ = render(G, TX + t + '.png', V, W=600, H=600, hide=HIDE, unlit=True, outline=False)
        A = np.asarray(im).reshape(-1, 4); A = A[A[:, 3] > 0][:, :3]
        for c in A: cols[tuple((c // 16 * 16 + 8).astype(int))] += 1
    tot = sum(cols.values()); pal = [(('#%02x%02x%02x' % k), round(100 * v / tot, 1)) for k, v in cols.most_common(10)]
    bb = {}
    for q in Q: bb.setdefault(q[4], []).append(q[0])
    bonebb = {k: [list(np.round(np.concatenate(v).min(0), 2)), list(np.round(np.concatenate(v).max(0), 2))] for k, v in bb.items()}
    out[n] = dict(bbox=[list(np.round(lo, 2)), list(np.round(hi, 2))], size=list(np.round(sz, 2)), axis='xyz'[ax], cubes=len(cubes), rotated=rot,
                  inflate=inf, min_size=smin, profile=prof, palette=pal, bones=bonebb, tex=list(Image.open(TX + t + '.png').size),
                  tex_decl=[g['description']['texture_width'], g['description']['texture_height']])
    print(n, out[n]['size'], 'axis', out[n]['axis'], 'cubes', len(cubes), 'rot', rot, 'inflate', inf, 'min', smin)
    print('  pal', pal)
    print('  bones', bonebb)
json.dump(out, open('/tmp/lrt/analysis.json', 'w'), indent=1)

# ── 실루엣 프로필 (정사영 렌더로 정확히): 긴 축 방향 0.25 간격마다 옆면 높이 · 윗면 두께
from render import render, V_right, V_top, V_front
def silhouette(G, tex, V, sc=40):
    im, s, c = render(G, tex, V, W=1600, H=1600, scale=sc, hide=HIDE, unlit=True, outline=False)
    A = np.asarray(im)[..., 3] > 0
    return A, s, c
for n, t in W.items():
    G = f'/tmp/lrt/{n}_geo.json'; tex = TX + t + '.png'
    if n == 'baseball_bat':   # 세로(y) 긴 축: 앞에서 본 폭(x) · 옆에서 본 폭(z)
        A1, s, c = silhouette(G, tex, V_front()); A2, _, _ = silhouette(G, tex, V_right())
        rows = np.where(A1.any(1))[0]; prof = []
        for r in range(rows.min(), rows.max() + 1, 10):
            w1 = A1[r].sum() / s; w2 = A2[r].sum() / s; y = c[1] + (800 - r) / s
            prof.append((round(float(y), 2), round(float(w1), 2), round(float(w2), 2)))
    else:                     # 앞뒤(z) 긴 축: 옆에서 본 높이(y) · 위에서 본 두께(x)
        A1, s, c = silhouette(G, tex, V_right()); A2, s2, c2 = silhouette(G, tex, V_top())
        cols_ = np.where(A1.any(0))[0]; prof = []
        for col in range(cols_.min(), cols_.max() + 1, 10):
            h = A1[:, col].sum() / s
            # V_right: 화면 x = -z 방향 (총구 오른쪽). 화면열 → z
            z = -(c[0] + (col - 800) / s)
            col2 = int(round(800 + (-z - c2[0]) * s2)); th = A2[:, col2].sum() / s2 if 0 <= col2 < 1600 else 0
            prof.append((round(float(z), 2), round(float(h), 2), round(float(th), 2)))
    out[n]['silhouette'] = prof
    print(n, ' '.join(f'{p[0]}:{p[1]}/{p[2]}' for p in prof))
json.dump(out, open('/tmp/lrt/analysis.json', 'w'), indent=1)

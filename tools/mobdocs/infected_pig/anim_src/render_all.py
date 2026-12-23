import sys, os, math, numpy as np
sys.path.insert(0, '/tmp/pig/anim'); sys.path.insert(0, '/tmp/cine')
import anims as A, rend
from names import ORDER, KR
from post import font, KR as KRF
from PIL import Image, ImageDraw
OUT = '/tmp/pig/anim/out'
mode = sys.argv[1]
BG = (236, 234, 228)
SIDE = math.pi / 2 + 0.35
CAM = {n: (math.pi - 0.85, 0.22) for n in ORDER}
CAM.update({n: (SIDE, 0.12) for n in ('WALK', 'RUN', 'CHARGE', 'GORE', 'TRAMPLE', 'DIRT_KICK', 'CHARGE_PREP', 'TRACK', 'ROOT', 'DEATH')})
CAM.update({'TUSK_SWEEP': (math.pi - 0.3, 0.35), 'SHAKE': (math.pi - 0.2, 0.2), 'WALLOW': (math.pi - 0.6, 0.45), 'AMBUSH': (math.pi - 0.6, 0.3),
            'RUB': (math.pi + 0.9, 0.2), 'SKID_TURN': (math.pi - 0.5, 0.5), 'DEATH': (math.pi - 0.6, 0.4)})
def pose_seq(n, ts):
    prev = None
    if A.A[n]['loop']:
        for t in range(0, A.A[n]['ticks'] + 1, 2): _, prev = A.evaluate(n, t, prev)
    out = []
    for t in ts:
        p, prev = A.evaluate(n, min(t, A.A[n]['ticks']) if not A.A[n]['loop'] else t % A.A[n]['ticks'], prev); out.append(p)
    return out
if mode == 'strips':
    for n in ORDER[int(sys.argv[2])::int(sys.argv[3])]:
        L = A.A[n]['ticks']; mk = sorted(set(A.A[n]['marks'].values()))
        ts = sorted(set([round(L * i / 5) for i in range(6)] + mk))[:7] if not A.A[n]['loop'] else [round(L * i / 6) for i in range(6)]
        ps = pose_seq(n, ts); y, p = CAM[n]
        ims = [rend.shot(q, yaw_cam=y, pitch=p, size=(420, 300), dist=6.2, h=0.75) for q in ps]
        W, H = 420, 300
        im = Image.new('RGB', (W * len(ims), H + 70), BG); d = ImageDraw.Draw(im)
        d.text((14, 10), '%s (%s) — %d틱%s' % (KR[n], n, L, ' 반복' if A.A[n]['loop'] else ''), font=font(KRF, 24), fill=(25, 25, 25))
        for i, s in enumerate(ims):
            im.paste(s, (i * W, 60))
            lab = '%d틱' % ts[i] + (' ◀ 판정' if ts[i] in mk else '')
            d.text((i * W + 12, 66), lab, font=font(KRF, 18), fill=(170, 20, 20) if ts[i] in mk else (60, 60, 60))
        im.save(OUT + '/anim/%s.png' % n.lower()); print('strip', n, flush=True)
else:   # 영상 프레임
    os.makedirs(OUT + '/vid', exist_ok=True)
    plan = []
    for n in ORDER:
        L = A.A[n]['ticks']
        if A.A[n]['loop']: reps = max(2, math.ceil(40 / L)); ts = list(range(L * reps))
        else: ts = [-6 + i for i in range(6)] + list(range(L + 1)) + [L] * (16 if n == 'DEATH' else 6)
        plan += [(n, t) for t in ts]
    me, k = int(sys.argv[2]), int(sys.argv[3])
    cur = None; prev = None
    for idx, (n, t) in enumerate(plan):
        if idx % k != me: continue
        fn = OUT + '/vid/f_%05d.jpg' % idx
        if os.path.exists(fn): continue
        tt = max(0, t)
        if A.A[n]['loop']: tt = t % A.A[n]['ticks']
        p, prev = A.evaluate(n, tt, prev if cur == n else None); cur = n
        y, pi = CAM[n]
        s = rend.shot(p, yaw_cam=y, pitch=pi, size=(960, 600), dist=6.0, h=0.75)
        d = ImageDraw.Draw(s)
        d.text((24, 18), '토르크 트리아스 · %s (%s)' % (KR[n], n), font=font(KRF, 30), fill=(25, 25, 25))
        mk = A.A[n]['marks']; hit = [k_ for k_, v in mk.items() if v == t]
        d.text((24, 58), '%d / %d틱' % (max(0, t) if not A.A[n]['loop'] else t % A.A[n]['ticks'], A.A[n]['ticks']), font=font(KRF, 22), fill=(80, 80, 80))
        if hit: d.text((24, 88), '◀ 판정 (%s)' % hit[0], font=font(KRF, 22), fill=(190, 20, 20))
        if n == 'RAGE': d.text((24, 560), '걷기 · 달리기 위에 덧씌우는 떨림 · 자세만 표시', font=font(KRF, 20), fill=(90, 90, 90))
        s.save(fn, quality=92)
    print('done', me, len(plan))

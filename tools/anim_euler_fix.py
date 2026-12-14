"""동작 회전값 정리 (12/7 '모션 직후 팔이 360도 도는' 버그) — 모든 .animation.json 에 씀.

원인: 회전(오일러 각)을 30fps 로 구울 때 '앞 키와 가까운 값'으로만 이어 붙여서
  ① 동작 끝 값이 대기(static_idle) 값과 같은 자세인데 숫자는 ±360 차이 → 다음 동작/대기로 넘어갈 때 한 바퀴 돎
  ② 짐벌 근처(가운데 축 ±90°)에서 이웃 키가 x · z 를 크게 맞바꿈 → 키 사이에서 휙 돎
고침:
  - 같은 자세를 나타내는 값 후보 (v + 360k, (x+180, 180-y, z+180) + 360k) 중 앞 키와 가장 가까운 값을 고름
  - 첫 키는 대기 값에 가장 가까운 값으로 시작
  - 이웃 키 차이가 크면 사이를 쿼터니언으로 잘게 나눠 키를 더 넣음
  - 끝 자세가 대기 자세와 같으면 끝 키를 {pre: 이어진 값, post: 대기 값} 으로 → 다음 동작으로 넘어갈 때 돌지 않음
python3 anim_euler_fix.py <file.json ...>   (없으면 encroach_gun 동작 전부)
"""
import sys, json, glob, math, itertools
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, '/home/claude/encroach/tools/gunanim_fp')
from geolib import Rbed
from fpanim import euler_from

A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/animations'
SH = [np.array(s, float) * 360 for s in itertools.product((-2, -1, 0, 1, 2), repeat=3)]


def reps(v):
    v = np.asarray(v, float); alt = np.array([v[0] + 180, 180 - v[1], v[2] + 180])
    return [b + s for b in (v, alt) for s in SH]


def nearest(v, target):
    return min(reps(v), key=lambda c: float(np.sum((c - target) ** 2)))


def quat(R):
    t = np.trace(R)
    if t > 0:
        s = math.sqrt(t + 1) * 2; return np.array([0.25 * s, (R[2, 1] - R[1, 2]) / s, (R[0, 2] - R[2, 0]) / s, (R[1, 0] - R[0, 1]) / s])
    i = int(np.argmax([R[0, 0], R[1, 1], R[2, 2]])); j, k = (i + 1) % 3, (i + 2) % 3
    s = math.sqrt(1 + R[i, i] - R[j, j] - R[k, k]) * 2; q = np.zeros(4)
    q[0] = (R[k, j] - R[j, k]) / s; q[1 + i] = 0.25 * s; q[1 + j] = (R[j, i] + R[i, j]) / s; q[1 + k] = (R[k, i] + R[i, k]) / s
    return q


def qmat(q):
    w, x, y, z = q / np.linalg.norm(q)
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def slerp(a, b, f):
    if a @ b < 0: b = -b
    d = min(1.0, float(a @ b)); th = math.acos(d)
    if th < 1e-6: return a
    return (math.sin((1 - f) * th) * a + math.sin(f * th) * b) / math.sin(th)


def val(k):
    if isinstance(k, list): return k, k
    if isinstance(k, dict):
        pre = k.get('pre', k.get('vector', k.get('post'))); post = k.get('post', k.get('vector', k.get('pre')))
        return pre, post
    return None, None


def fix_channel(ch, ref):
    if not isinstance(ch, dict): return ch, 0
    items = sorted(((float(t), t, k) for t, k in ch.items()), key=lambda x: x[0])
    if any(isinstance(k, dict) and 'lerp_mode' in k for _, _, k in items): return ch, 0
    vals = []
    for tf, t, k in items:
        pre, post = val(k)
        if pre is None or isinstance(pre, str) or isinstance(post, str): return ch, 0
        vals.append((tf, np.array(post, float)))
    out = []; prev = None; added = 0
    for n, (tf, v) in enumerate(vals):
        cur = nearest(v, ref if prev is None and ref is not None else (prev if prev is not None else v))
        if prev is not None and np.max(np.abs(cur - prev)) > 45:                     # 사이를 잘게 (쿼터니언)
            ta = out[-1][0]; qa, qb = quat(Rbed(list(prev))), quat(Rbed(list(cur)))
            ang = 2 * math.degrees(math.acos(min(1.0, abs(float(qa @ qb)))))
            m = int(min(30, max(2, math.ceil(np.max(np.abs(cur - prev)) / 15))))
            p = prev
            for i in range(1, m):
                f = i / m; e = nearest(euler_from(qmat(slerp(qa, qb, f))), p)
                out.append((ta + (tf - ta) * f, e, None)); p = e; added += 1
            cur = nearest(v, p)
        out.append((tf, cur, None)); prev = cur
    if ref is not None:
        tf, last, _ = out[-1]
        canon = nearest(last, ref)                       # 끝 자세를 대기 값 쪽 숫자로 (자세는 같음)
        if np.max(np.abs(canon - last)) > 1e-3:
            out[-1] = (tf, last, canon)
    res = {}
    for tf, v, post in out:
        key = ('%.4f' % tf).rstrip('0').rstrip('.') if '.' in '%.4f' % tf else '%.4f' % tf
        if '.' not in key: key += '.0'
        vv = [round(float(x), 4) for x in v]
        res[key] = vv if post is None else {'pre': vv, 'post': [round(float(x), 4) for x in post]}
    return res, added


def fix_file(path, quiet=False):
    d = json.load(open(path)); an = d['animations']
    idle = an.get('static_idle', {}).get('bones', {})
    refs = {}
    for b, chs in idle.items():
        r = chs.get('rotation')
        if isinstance(r, list): refs[b] = np.array(r, float)
        elif isinstance(r, dict) and r:
            k = sorted(r.items(), key=lambda x: float(x[0]))[0][1]; pre, post = val(k)
            if pre is not None and not isinstance(pre, str): refs[b] = np.array(pre, float)
    tot = 0
    for name, a in an.items():
        for b, chs in a.get('bones', {}).items():
            if 'rotation' in chs:
                chs['rotation'], n = fix_channel(chs['rotation'], refs.get(b)); tot += n
    json.dump(d, open(path, 'w'), indent=1)
    if not quiet: print('fixed', path.split('/')[-1], '+keys', tot)


if __name__ == '__main__':
    fs = sys.argv[1:] or sorted(glob.glob(f'{A}/*.json') + glob.glob(f'{A}/*/*.json'))
    for f in fs: fix_file(f)

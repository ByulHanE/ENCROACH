"""카타나 1인칭 동작 미리보기 GIF (5단계)."""
import os
os.environ.update(MELEE_TMP='/tmp/kat_pv', MELEE_GEO='/tmp/katana/katana_geo.json', MELEE_TEX='/tmp/katana/katana_uv.png')
import sys; sys.path.insert(0, '.')
from preview_melee import *
import anim_katana as AP
A = {f().name: f for f in AP.ALL}
FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0], 22)
class Add:
    """덧입히기 동작 미리보기: 대기 자세 + root 차이값."""
    def __init__(s, base, a): s.b = base; s.a = a; s.length = a.length; s.name = a.name
    def pose_at(s, t, prev=None):
        p = s.b.pose_at(0)
        for bn, v in s.a.pose_at(t).items():
            if bn in ('righthand', 'lefthand'): continue
            for k, x in v.items():
                if k in ('rot', 'pos'): p.setdefault(bn, {})[k] = list(np.asarray(p.get(bn, {}).get(k, [0, 0, 0])) + np.asarray(x))
        return p
seq = [('draw', '꺼내기 — 칼집에서 뽑기 (0.9초)', None), ('static_idle', '대기 (중단 자세)', 0.5), ('melee_1', '왼쪽 ① 오른쪽 위 → 왼쪽 아래 베기 (0.20초 맞음)', None),
       ('melee_2', '왼쪽 ② 왼쪽 아래 → 오른쪽 위 걷어 베기', None), ('melee_1', '왼쪽 ① (연속)', None), ('static_idle', '대기', 0.3),
       ('melee_3', '오른쪽 — 크게 들어 정면 내려베기 → 칼 털기 (0.55초 맞음)', None), ('run', '달리기', 1.6),
       ('inspect', '살펴보기 (3.2초)', None), ('put_away', '넣기 — 칼집에', None)]
frames = []; step = 1 / 15
for name, label, dur in seq:
    a = A[name]()
    if name in ('run', 'idle'): a = Add(A['static_idle'](), a)
    total = dur if dur else a.length; n = int(round(total / step))
    for i in range(n + 1):
        t = (i * step) % a.length if dur and name != 'static_idle' else (0 if dur else min(a.length, i * step))
        im = frame(a, t, 640, 360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'카타나 · {label}', font=FB, fill=(236, 236, 236))
        frames.append(im.quantize(128))
out = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/카타나_1인칭동작.gif'
frames[0].save(out, save_all=True, append_images=frames[1:], duration=int(step * 1000), loop=0)
print(len(frames), out)

"""소방도끼 1인칭 동작 미리보기 GIF (5단계)."""
import os
os.environ.update(MELEE_TMP='/tmp/axe_pv', MELEE_GEO='/tmp/fire_axe/fire_axe_geo.json', MELEE_TEX='/tmp/fire_axe/fire_axe_uv.png')
import sys; sys.path.insert(0, '.')
from preview_melee import *
import anim_axe as AP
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
seq = [('draw', '꺼내기 (1.2초)', None), ('static_idle', '대기', 0.5), ('melee_1', '왼쪽 ① 오른쪽 어깨에서 비스듬히 (0.40초 맞음)', None),
       ('melee_2', '왼쪽 ② 왼쪽 어깨에서 비스듬히', None), ('static_idle', '대기', 0.3),
       ('melee_3', '오른쪽 — 어깨 위로 젖혀 수직 내려찍기 (0.65초 맞음)', None), ('run', '달리기', 1.6),
       ('inspect', '살펴보기 (3.6초)', None), ('put_away', '넣기', None)]
frames = []; step = 1 / 15
for name, label, dur in seq:
    a = A[name]()
    if name in ('run', 'idle'): a = Add(A['static_idle'](), a)
    total = dur if dur else a.length; n = int(round(total / step))
    for i in range(n + 1):
        t = (i * step) % a.length if dur and name != 'static_idle' else (0 if dur else min(a.length, i * step))
        im = frame(a, t, 640, 360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'소방도끼 · {label}', font=FB, fill=(236, 236, 236))
        frames.append(im.quantize(128))
out = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/소방도끼_1인칭동작.gif'
frames[0].save(out, save_all=True, append_images=frames[1:], duration=int(step * 1000), loop=0)
print(len(frames), out)

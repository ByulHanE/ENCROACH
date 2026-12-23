import sys; sys.path.insert(0, '.')
from preview_k2c1 import *
import anim_k2c1 as AP
A = {f().name: f for f in AP.ALL}
seq = [('draw', '꺼내기', 1, None), ('static_idle', '대기', 0.5, None), ('shoot', '연발 (750발/분)', 1.2, 0.08),
       ('static_idle', '대기', 0.3, None), ('shoot', '점사 (3발)', 0.6, 'burst'), ('shoot', '단발', 0.9, 0.3),
       ('reload_tactical', '재장전 (탄 남음)', 1, None), ('static_bolt_caught', '빈 총 (노리쇠 걸림)', 0.5, None),
       ('reload_empty', '재장전 (빈 탄창 → 노리쇠 멈치)', 1, None), ('inspect', '살펴보기', 1, None), ('put_away', '넣기', 1, None)]
FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0] if any('Bold' in f for f in FP) else FP[0], 22)
frames = []; step = 1 / 15
for name, label, rep, mode in seq:
    a = A[name]()
    static = name.startswith('static')
    total = a.length * rep if not static and mode is None else rep
    n = int(round(total / step))
    for i in range(n):
        T_ = i * step
        if static: t = 0
        elif mode == 'burst': t = (T_ % 0.0667) if T_ < 0.2 else min(a.length, T_ - 0.1333)
        elif mode: t = T_ % mode
        else: t = T_ % a.length
        im = frame(a, t, 640, 360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'K2C1 소총 · {label}', font=FB, fill=(236, 236, 236))
        frames.append(im.quantize(160))
out = '/mnt/user-data/outputs/K2C1_1인칭동작.gif'
frames[0].save(out, save_all=True, append_images=frames[1:], duration=int(step * 1000), loop=0)
print(len(frames))

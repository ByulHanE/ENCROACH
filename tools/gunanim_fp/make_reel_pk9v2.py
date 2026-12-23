import sys; sys.path.insert(0, '.')
from preview import *
import anim_pk9 as AP
A = {f().name: f for f in AP.ALL}
seq = [('draw', '꺼내기', 1), ('static_idle', '대기', 0.5), ('shoot', '사격 (연사)', 6), ('reload_tactical', '재장전 (탄 남음)', 1),
       ('reload_empty', '재장전 (빈 탄창 · 장전손잡이)', 1), ('inspect', '살펴보기', 1), ('put_away', '넣기', 1)]
FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0] if any('Bold' in f for f in FP) else FP[0], 22)
frames = []; step = 1 / 15
for name, label, rep in seq:
    a = A[name]()
    total = a.length * rep if name != 'static_idle' else rep
    n = int(round(total / step))
    for i in range(n):
        t = (i * step) % a.length if name != 'static_idle' else 0
        if name == 'shoot': t = (i * step) % 0.1          # 600발/분
        im = frame(a, t, 640, 360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'철관 카빈 PK-9 · {label}', font=FB, fill=(236, 236, 236))
        frames.append(im.quantize(160))
frames[0].save('/mnt/user-data/outputs/철관카빈_2차_1인칭동작.gif', save_all=True, append_images=frames[1:], duration=int(step * 1000), loop=0)
print(len(frames))

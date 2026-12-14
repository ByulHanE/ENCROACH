"""M79 1인칭 동작 미리보기 GIF."""
import sys; sys.path.insert(0, '.')
from preview_m79 import *
import anim_m79 as AJ
A = {f().name: f for f in AJ.ALL}
FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0] if any('Bold' in f for f in FP) else FP[0], 22)
CI = cam_of('idle_view'); CA = cam_of('iron_view')
class Merge:
    """게임처럼: 바탕 모습(static_*) 위에 동작을 덮어씀."""
    def __init__(s, base, a): s.b = base; s.a = a; s.length = a.length; s.name = a.name
    def pose_at(s, t, prev=None):
        p = s.b.pose_at(0)
        for k, v in s.a.pose_at(t).items(): p.setdefault(k, {}).update(v)
        return p
seq = [('draw', '꺼내기', None, 'static_idle'), ('static_idle', '대기', 0.5, None),
       ('aim', '조준 (가늠자 · 가늠쇠)', 1.2, None), ('shoot', '사격 — 퉁! (곡사 유탄)', None, 'static_idle'),
       ('static_bolt_caught', '쏜 뒤 (약실에 빈 탄피)', 0.4, None), ('reload_empty', '재장전 — 총열 꺾고 탄 갈기', None, 'static_bolt_caught'),
       ('static_idle', '대기', 0.4, None), ('inspect', '살펴보기', None, 'static_idle'), ('put_away', '넣기', None, 'static_idle')]
frames = []; step = 1 / 15
for name, label, dur, base in seq:
    if name == 'aim':
        a = A['static_idle'](); n = int(round(dur / step))
        for i in range(n):
            t = i * step; u = min(1, t / 0.3) if t < dur - 0.35 else max(0, (dur - t) / 0.35)
            u = u * u * (3 - 2 * u); cam = CI + (CA - CI) * u
            im = frame(a, 0, 640, 360, cam=cam, fov=60 - 20 * u).convert('RGB')
            d = ImageDraw.Draw(im); d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'M79 유탄발사기 · {label}', font=FB, fill=(236, 236, 236))
            frames.append(im.quantize(160))
        continue
    a = A[name]()
    if base: a = Merge(A[base](), a)
    total = dur if dur else a.length
    n = int(round(total / step))
    for i in range(n + (0 if dur else 1)):
        t = min(a.length, i * step) if not dur else 0
        im = frame(a, t, 640, 360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'M79 유탄발사기 · {label}', font=FB, fill=(236, 236, 236))
        frames.append(im.quantize(160))
out = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/M79_1인칭동작.gif'
frames[0].save(out, save_all=True, append_images=frames[1:], duration=int(step * 1000), loop=0)
print(len(frames), out)

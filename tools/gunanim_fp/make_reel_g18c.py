import sys; sys.path.insert(0, '.')
from preview_g18c import *
import anim_g18c as AP
A = {f().name: f for f in AP.ALL}
seq = [('draw', '꺼내기', 1, None, 'cam'), ('static_idle', '대기', 0.5, None, 'cam'), ('shoot', '연발 (1200발/분)', 1.0, 0.05, 'cam'),
       ('shoot', '연발 — 옆에서 (슬라이드 왕복 · 총열 기욺)', 0.8, 0.05, 'side'), ('static_idle', '대기', 0.3, None, 'cam'),
       ('shoot', '단발', 0.9, 0.3, 'cam'), ('reload_tactical', '재장전 (탄 남음)', 1, None, 'cam'),
       ('static_bolt_caught', '빈 총 (슬라이드 뒤에 걸림)', 0.5, None, 'cam'), ('static_bolt_caught', '빈 총 — 옆에서', 0.5, None, 'side'),
       ('reload_empty', '재장전 (빈 탄창 → 슬라이드 멈치 눌러 닫음)', 1, None, 'cam'),
       ('inspect', '살펴보기 (조정간 딸깍 · 탄창 확인 · 오른쪽 면)', 1, None, 'cam'), ('put_away', '넣기', 1, None, 'cam')]
FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0], 22)
frames = []; step = 1 / 15
def frame2(a, t, view):
    if view == 'cam': return frame(a, t, 640, 360)
    pose = a.pose_at(t)
    im, _, _ = render(G, T, V_right(), W=640, H=360, pose=pose, hide=HIDE + ('lefthand', 'righthand'), bg=(118, 140, 160, 255), scale=34, center=None)
    return im
for name, label, rep, mode, view in seq:
    a = A[name]()
    static = name.startswith('static')
    total = a.length * rep if not static and mode is None else rep
    if view == 'side' and mode: step_ = 1 / 60
    else: step_ = step
    n = int(round(total / step_))
    for i in range(n):
        T_ = i * step_
        if static: t = 0
        elif mode: t = T_ % mode
        else: t = T_ % a.length
        im = frame2(a, t, view).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'글록 18C · {label}', font=FB, fill=(236, 236, 236))
        if view == 'side' and mode: d.text((12, 330), '(1/4 속도)', font=F, fill=(240, 240, 240))
        frames.append(im.quantize(160))
out = '/mnt/user-data/outputs/글록18C_1인칭동작.gif'
frames[0].save(out, save_all=True, append_images=frames[1:], duration=int(step * 1000), loop=0)
print(len(frames))

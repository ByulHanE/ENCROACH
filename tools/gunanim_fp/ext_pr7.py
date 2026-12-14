"""PR-7 동작을 밖에서 본 장면 (오른쪽 비스듬히) — 손 · 노리쇠 · 탄 위치 확인."""
import sys; sys.path.insert(0, '.')
from preview_pr7 import *
from sheet_pr7 import Merge, A
from render import V_persp
name = sys.argv[1]; ts = [float(x) for x in sys.argv[2].split(',')]; out = sys.argv[3]
yaw = float(sys.argv[4]) if len(sys.argv) > 4 else -55
a = Merge(A['static_idle'](), A[name]())
cols = 4; W, H = 560, 360
img = Image.new('RGB', (cols * W, math.ceil(len(ts) / cols) * (H + 26)), (30, 30, 34)); d = ImageDraw.Draw(img)
for i, t in enumerate(ts):
    im, _, _ = render(G, T, V_persp(yaw, 18), W=W, H=H, scale=14, center=None, pose=a.pose_at(t), hide=HIDE + ('sling',), bg=BGC, outline=False)
    x = (i % cols) * W; y = (i // cols) * (H + 26)
    img.paste(im.convert('RGB'), (x, y + 26)); d.text((x + 8, y + 3), f'{t:.2f}초', font=F, fill=(230, 230, 230))
img.save(out); print(out)

"""재블린 조준 화면(CLU) 그림 — Superb Warfare 재블린 화면(GPL-3.0, Atsuishio · Roki27 · Light_Quanta 외)을 바탕으로 아주 조금만 바꿈 (요구 #269).
바꾼 점: ① 'NFOW' 단추 글자를 'NFOV' 로 (원작 V 글자를 옮겨 씀) ② 창 안 줄무늬 간격 5 → 4, 아주 옅은 녹색 기운
③ 십자선 색을 옅은 녹백색으로 ④ 녹색 단추 색을 조금 더 푸르게 ⑤ 잠금 틀 · 삼각형 색을 호박색으로.
출력: assets/encroach/textures/gui/javelin/*.png"""
import sys, os
import numpy as np
from PIL import Image

SRC = sys.argv[1] if len(sys.argv) > 1 else '/tmp/sbw_jar/x/assets/superbwarfare/textures/overlay'
OUT = '/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/javelin'
os.makedirs(OUT, exist_ok=True)

def load(p): return np.array(Image.open(f'{SRC}/{p}').convert('RGBA')).astype(float)
def save(a, name): Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA').save(f'{OUT}/{name}')

def greenshift(a):
    """녹색 계열 화소(g 가 r · b 보다 큼)를 조금 더 푸르게."""
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    m = (g > r + 30) & (g > b + 30)
    a[..., 0] = np.where(m, r * 0.92, r); a[..., 1] = np.where(m, np.minimum(255, g * 1.04), g); a[..., 2] = np.where(m, np.minimum(255, b * 1.18 + 6), b)
    return a
def amber(a):
    """살구색(주황) 화소 → 호박색."""
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    m = (r > 150) & (r > b + 40)
    a[..., 0] = np.where(m, 255, r); a[..., 1] = np.where(m, np.clip(g * 1.02 + 6, 0, 255), g); a[..., 2] = np.where(m, b * 0.45, b)
    return a

# ---- 본 화면
a = load('javelin/javelin_hud.png')
H, W = a.shape[:2]
# ① NFOW → NFOV: 단추 안 글자를 지우고 같은 크기 · 색으로 다시 씀
from PIL import ImageDraw, ImageFont
yy, xx = np.mgrid[0:H, 0:W]
inner = (yy - 100) ** 2 + (xx - 303) ** 2 < 25 ** 2
a[inner] = (0, 0, 0, 255)
t = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(t)
F = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSansCondensed-Bold.ttf', 15)
bb = d.textbbox((0, 0), 'NFOV', font=F); tw, th = bb[2] - bb[0], bb[3] - bb[1]
d.text((303 - tw / 2 - bb[0], 101 - th / 2 - bb[1]), 'NFOV', font=F, fill=(95, 175, 89, 255))
tt = np.array(t).astype(float); al = tt[..., 3:4] / 255
a[..., :3] = a[..., :3] * (1 - al) + tt[..., :3] * al
# ② ③ 창: 원래 줄무늬(검은 반투명)를 새로 칠함
win = a[..., 3] < 40                                                   # 창 안쪽 (가장자리 그림자는 원작 그대로)
yy = np.mgrid[0:H, 0:W][0]
cross = win & (a[..., 0] > 150)
line = (yy % 4 == 0)
a[win] = (8, 26, 12, 0)
a[..., 3] = np.where(win, np.where(line, 30, 9), a[..., 3])
a[cross] = (226, 246, 222, 245)
# ④
a = greenshift(a)
save(a, 'hud.png')

# 켜진 단추 · 미사일 · SEEK
for src, name in (('javelin/top.png', 'top.png'), ('javelin/dir.png', 'dir.png'), ('javelin/seek.png', 'seek.png'),
                  ('javelin/missile_green.png', 'missile_ok.png'), ('javelin/missile_red.png', 'missile_no.png')):
    save(greenshift(load(src)), name)
# 대상 틀 (64)
save(load('frame/frame.png'), 'frame.png')
save(amber(load('frame/frame_target_triangle.png')), 'frame_target.png')
save(amber(load('frame/frame_lock.png')), 'frame_lock.png')
print('ok', OUT)

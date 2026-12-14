"""글록 18C 실물 왼쪽 정측면 사진(화면 800×600, 원본 1280×918 의 0.625 배)에서 윤곽을 픽셀로 뽑아 모델 cm 좌표로 저장.
모델 좌표: X = 0.7 + (슬라이드 뒤끝 x − x)/ppc, Y = 1.2 − (y − 슬라이드 위 y)/ppc  (Y 는 총열 축 기준, 슬라이드 위 = +1.2)."""
import json, sys
import numpy as np
from PIL import Image, ImageDraw
SRC = sys.argv[1]; OUT = sys.argv[2]
a = np.asarray(Image.open(SRC).convert('L')).astype(int)
rgb = np.asarray(Image.open(SRC).convert('RGB')).astype(int)
H, W = a.shape; XM = 785; YM = 580                      # 오른쪽 · 아래 스크롤바 제외
obj = rgb.max(-1) < 170                                  # 빨간 격자선(R 255)은 빼고 총만
obj[:, XM:] = False; obj[YM:, :] = False; obj[:, :3] = False
# 슬라이드 앞 · 뒤 · 위 · 아래 (회색 슬라이드 80~140, 검은 프레임 < 75)
row = obj[60]; xs = np.where(row)[0]; XF, XR = xs.min(), xs.max()
YT = 47.5; YS = 130.0                                    # 슬라이드 위 · 아래 (col 400 밝기 변화)
ppc = (XR - XF) / 18.6
def X(x): return 0.7 + (XR - x) / ppc
def Y(y): return 1.2 - (y - YT) / ppc
# 슬라이드 밑 ~ 손잡이 바닥: 줄마다 바깥 왼쪽(앞) · 오른쪽(뒤)
rows = range(int(YS) + 1, 541)
left, right = [], []
for y in rows:
    xs = np.where(obj[y])[0]
    if len(xs) == 0: continue
    left.append((X(xs.min()), Y(y))); right.append((X(xs.max()), Y(y)))
# 방아쇠울 구멍: 울 앞벽 뒤 첫 흰 칸 ~ 뒤쪽 마지막 흰 칸 (방아쇠는 가운데 검정이라 무시)
hole_f, hole_r, trig = [], [], []
for y in rows:
    xs = np.where(obj[y])[0]
    if len(xs) == 0: continue
    x0 = xs.min()
    if x0 < 250 or x0 > 300: continue                     # 울 앞면이 바깥 왼쪽인 줄만
    seg = obj[y, x0:xs.max()]
    wh = np.where(~seg)[0]
    if len(wh) == 0: continue
    f = x0 + wh.min(); r = x0 + wh.max()
    if r - f < 20: continue
    hole_f.append((X(f), Y(y))); hole_r.append((X(r), Y(y)))
    inner = obj[y, f:r + 1]; dk = np.where(inner)[0]
    if len(dk) > 2: trig.append((X(f + dk.min()), X(f + dk.max()), Y(y)))
# 탄창 바닥판 (541~)
plate = []
for y in range(541, YM):
    xs = np.where(obj[y, 450:])[0]
    if len(xs): plate.append((X(450 + xs.min()), X(450 + xs.max()), Y(y)))
json.dump({'ppc': ppc, 'XF': int(XF), 'XR': int(XR), 'left': left, 'right': right, 'hole_front': hole_f, 'hole_rear': hole_r, 'plate': plate, 'trigger': trig, 'YT': YT, 'YS': YS}, open(OUT, 'w'))
print('ppc', round(ppc, 2), 'XF', XF, 'XR', XR, 'rows', len(left), 'hole rows', len(hole_f), 'plate rows', len(plate))
# 확인 그림
im = Image.open(SRC).convert('RGB'); d = ImageDraw.Draw(im)
def P(p): return (XR - (p[0] - 0.7) * ppc, YT + (1.2 - p[1]) * ppc)
for L in (left, right, hole_f, hole_r):
    d.line([P(p) for p in L], fill=(0, 200, 0), width=1)
im.save(OUT.replace('.json', '_check.png'))

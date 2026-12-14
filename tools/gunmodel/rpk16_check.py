"""RPK-16 사진 대조 (K2C1 방식): 고화질(8배 Lanczos + 대비) 사진 위에 ① 모델 왼쪽 면 윤곽(파랑) ② 사진에서 딴 선(빨강)을 겹쳐 그림 + 부위별 겹침 점수.
  python3 rpk16_check.py <hq8 사진> <출력 png>"""
import sys, json, os
import numpy as np, cv2
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from render import render, V_left
S, Z0, Y0, YB, AX = 0.5, 17.0, 9.5, 20.0, 20.0
PPC, K, XB, AY = 3.597, 8, 413.5, 39.0                       # 사진 보정 (rpk16_ref.py)
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
def uv(X, Y): return ((XB - X * PPC) * K, (AY - Y * PPC) * K)  # cm → 고화질 사진 px
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand', 'sight_folded', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3')
hq = cv2.imread(sys.argv[1]); H, W = hq.shape[:2]
V = V_left(); sc = PPC * K / S
tx, ty = uv(107.6, 0.0); pv = g(107.6, AX) @ V.T          # uv 는 총열 축 기준 Y
cen = np.array([pv[0] - (tx - W / 2) / sc, pv[1] - (H / 2 - ty) / sc, 0.0])   # 총구 · 총열 축이 사진 자리에 오게
im, s, c = render('/tmp/rpk16/rpk16_geo.json', '/tmp/rpk16/rpk16.png', V, W=W, H=H, scale=sc, center=cen, hide=HIDE, bg=(0, 0, 0, 0))
a = np.asarray(im)[..., 3]
mod = a > 127
out = (hq.astype(float) * 0.85).astype(np.uint8)
cnts, _ = cv2.findContours(mod.astype(np.uint8), cv2.RETR_CCOMP, cv2.CHAIN_APPROX_NONE)
cv2.drawContours(out, cnts, -1, (255, 200, 40), 2)                      # 모델 = 파랑(BGR)
T = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'rpk16_trace.json')))
def poly(pts, col, closed=True):
    q = np.array([uv(x, y) for x, y in pts], np.int32); cv2.polylines(out, [q], closed, col, 2)
for k_ in ('grip', 'stock_outer', 'stock_hole'): poly(T[k_], (60, 60, 255))
poly(T['mag_front'], (60, 60, 255), False); poly(T['mag_rear'], (60, 60, 255), False)
cv2.imwrite(sys.argv[2], out)
for n, (x0, x1, y0, y1) in {'rear': (240, 420, 10, 122), 'front': (15, 270, 5, 60), 'mid': (180, 345, 0, 70)}.items():
    cv2.imwrite(sys.argv[2].replace('.png', f'_{n}.png'), out[y0 * K:y1 * K, x0 * K:x1 * K])
print('ok')

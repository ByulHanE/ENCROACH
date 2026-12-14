"""K2C1 기준 그림(사용자 제공, 왼쪽 면 3840x2160)에서 부품 외곽선을 cm 로 뽑는 도구 (요구 #297).
가운데 총 기준: 1014mm = 1851 표시px (표시 = 원본 / 1.4907), 개머리 끝 표시 x 2169, 총열 축 표시 y 618.
  python3 -I k2c1_ref.py <기준 그림> <출력 json> [부품...]"""
import sys, json
import numpy as np
from PIL import Image
from scipy import ndimage
from skimage import measure
K = 3840 / 2576; PPC = 18.26
def disp(X, Y): return 2169 - PPC * X, 618 - PPC * Y
def cm(dx, dy): return (2169 - dx) / PPC, (618 - dy) / PPC
# 부품: (X 범위, Y 범위, 씨앗 점, 밝기 기준, 추가 조건)
PARTS = {
    'stock': dict(X=(-0.8, 17.9), Y=(-12.6, 2.4), seed=(10.0, -1.6), th=100, merge=1500, tol=0.075),
    'rear_sight': dict(X=(31.6, 37.8), Y=(4.05, 7.4), seed=(33.6, 5.0), th=100),
    'front_sight': dict(X=(81.55, 85.7), Y=(-3.4, 8.3), seed=(83.0, 6.5), th=104, tol=0.08),
    'mag': dict(X=(41.0, 53.0), Y=(-19.5, -6.35), seed=(47.0, -12.0), th=118, tol=0.06),
}
def extract(img, name, P):
    L = np.asarray(img.convert('L')).astype(float)
    (xa, xb), (ya, yb) = P['X'], P['Y']
    dx0, dy0 = disp(xb, yb); dx1, dy1 = disp(xa, ya)
    ox0, oy0, ox1, oy1 = int(dx0 * K), int(dy0 * K), int(dx1 * K), int(dy1 * K)
    sub = L[oy0:oy1, ox0:ox1]
    msk = sub < P['th']
    sx, sy = disp(*P['seed']); sx = int(sx * K) - ox0; sy = int(sy * K) - oy0
    lab, n = ndimage.label(msk); g = lab == lab[sy, sx]
    if P.get('merge'):                                                     # 근처 큰 덩어리도 합침 (어깨받침 위 고무 등)
        sz = ndimage.sum(np.ones_like(lab), lab, range(n + 1))
        for i in range(1, n + 1):
            if sz[i] > P['merge']: g |= lab == i
    g = ndimage.binary_closing(g, iterations=2)
    holes = ndimage.binary_fill_holes(g) & ~g
    holes = ndimage.binary_opening(holes, iterations=2)
    out = {'outer': None, 'holes': []}
    tol = P.get('tol', 0.03)
    def to_cm(c):
        X = (2169 - (ox0 + c[:, 1]) / K) / PPC; Y = (618 - (oy0 + c[:, 0]) / K) / PPC
        P2 = np.stack([X, Y], 1)
        d = np.r_[0, np.cumsum(np.linalg.norm(np.diff(P2, axis=0), axis=1))]
        t = np.arange(0, d[-1], 0.08); R = np.stack([np.interp(t, d, P2[:, 0]), np.interp(t, d, P2[:, 1])], 1)
        w = 5; k_ = np.ones(w) / w
        Rs = np.stack([np.convolve(np.r_[R[-w:, i], R[:, i], R[:w, i]], k_, 'same')[w:-w] for i in (0, 1)], 1)
        ap = measure.approximate_polygon(np.vstack([Rs, Rs[:1]]), tolerance=tol)[:-1]
        return np.round(ap, 3).tolist()
    gf = ndimage.binary_fill_holes(g)
    c = max(measure.find_contours(np.pad(gf, 2).astype(float), 0.5), key=len) - 2
    out['outer'] = to_cm(c)
    lab, n = ndimage.label(holes)
    for i in range(1, n + 1):
        h = lab == i
        if h.sum() < 60: continue
        c = max(measure.find_contours(np.pad(h, 2).astype(float), 0.5), key=len) - 2
        out['holes'].append(to_cm(c))
    out['mask_px'] = int(g.sum())
    return out, (ox0, oy0, g)

if __name__ == '__main__':
    img = Image.open(sys.argv[1]).convert('RGB')
    names = sys.argv[3:] or list(PARTS)
    res = json.load(open(sys.argv[2])) if len(sys.argv) > 2 and __import__('os').path.exists(sys.argv[2]) else {}
    for n in names:
        o, (ox0, oy0, g) = extract(img, n, PARTS[n]); res[n] = o
        print(n, 'outer', len(o['outer']), 'holes', [len(h) for h in o['holes']], 'px', o['mask_px'])
        a = np.asarray(img.crop((ox0, oy0, ox0 + g.shape[1], oy0 + g.shape[0]))).copy()
        a[g] = (a[g] * 0.4 + np.array([255, 60, 60]) * 0.6).astype(np.uint8)
        Image.fromarray(a).save(f'/tmp/k2c1/mask_{n}.png')
    res['_src'] = '사용자 기준 그림 K2C1 왼쪽 면 (가운데 총) — 밝기 분할 → 외곽선 → 0.08cm 재표본 · 이동평균 · 0.03cm 단순화'
    json.dump(res, open(sys.argv[2], 'w'), ensure_ascii=False)

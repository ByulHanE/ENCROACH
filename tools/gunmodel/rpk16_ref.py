"""RPK-16 기준 사진(사용자 제공 왼쪽 면 아이콘 442x127, 12/12)에서 총 실루엣 · 부위 외곽선을 cm 로 뽑는 도구 (K2C1 k2c1_ref.py 방식).
보정: 총구 끝 · 개머리 끝 = 실루엣의 왼쪽 · 오른쪽 끝 → 전체 107.6cm, 총열 축 = 총열(가늘고 긴 부분) 세로 가운데.
  python3 -I rpk16_ref.py <사진> <출력 json> <확인 그림 png>"""
import sys, json
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage
from skimage import measure

def silhouette(path):
    a = np.asarray(Image.open(path).convert('RGB')).astype(float); L = a.mean(2)
    k = 8                                                                    # 8배 키워서 (부드러운 외곽선)
    Lb = np.asarray(Image.fromarray(L.astype(np.uint8)).resize((L.shape[1] * k, L.shape[0] * k), Image.BICUBIC)).astype(float)
    bg = ndimage.median_filter(L, size=(1, 31)); bg = np.minimum(bg, ndimage.median_filter(L, size=(31, 1)))   # 배경 + 격자선 추정
    m = (L - np.minimum(bg, 18)) > 7.5
    m = ndimage.binary_opening(m, structure=np.ones((2, 2)))                 # 1px 격자선 지움
    lab, n = ndimage.label(m); sz = ndimage.sum(m, lab, range(n + 1)); g = lab == int(np.argmax(sz[1:]) + 1)
    g = ndimage.binary_closing(g, structure=np.ones((3, 3)), iterations=1)
    mk = np.asarray(Image.fromarray((g * 255).astype(np.uint8)).resize((L.shape[1] * k, L.shape[0] * k), Image.BILINEAR)) > 127
    return L, g, mk, k

if __name__ == '__main__':
    L, g, mk, k = silhouette(sys.argv[1])
    ys, xs = np.nonzero(g); x0, x1 = xs.min(), xs.max() + 1
    # 총열 축: 총열 구간(사진 x 100~165) 의 세로 가운데
    cols = [np.nonzero(g[:, x])[0] for x in range(100, 165)]
    axis = float(np.median([(c.min() + c.max() + 1) / 2 for c in cols if len(c)]))
    PPC = (x1 - x0) / 107.6
    def cm(px, py): return (x1 - px) / PPC, (axis - py) / PPC                  # 사진 px → (X 개머리 끝 0 · 총구 +, Y 위 +)
    cs = measure.find_contours(mk.astype(float), 0.5)
    out = {'_src': '사용자 RPK-16 사진 442x127 (왼쪽 면)', 'PPC': PPC, 'x0': int(x0), 'x1': int(x1), 'axis_y': axis, 'contours': []}
    for c in cs:
        if len(c) < 40: continue
        P = np.array([cm((p[1] + 0.5) / k, (p[0] + 0.5) / k) for p in c])
        out['contours'].append(np.round(P[::2], 3).tolist())
    json.dump(out, open(sys.argv[2], 'w'), ensure_ascii=False)
    print('PPC %.3f px/cm · 총구 x %d · 개머리 x %d · 축 y %.2f · 외곽선 %d개' % (PPC, x0, x1 - 1, axis, len(out['contours'])))
    # 확인 그림: 8배 사진 위에 외곽선 (빨강)
    im = Image.fromarray(np.clip(L * 2.2, 0, 255).astype(np.uint8)).resize((L.shape[1] * k, L.shape[0] * k), Image.NEAREST).convert('RGB')
    d = ImageDraw.Draw(im)
    for c in cs:
        if len(c) < 40: continue
        d.line([(p[1], p[0]) for p in c] + [(c[0][1], c[0][0])], fill=(255, 40, 40), width=2)
    d.line([(0, axis * k), (im.width, axis * k)], fill=(60, 200, 255), width=1)
    im.save(sys.argv[3])

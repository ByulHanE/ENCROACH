"""이글라 조준경 화면 그림 (요구 #273): SBW igla_scope.png(GPL-3.0)를 바탕으로 아주 조금 바꿈 — 렌즈(가운데 반투명) 를 옅은 호박색으로,
렌즈 둘레 검은 테에 가는 녹색 눈금 4개 (잠식 추가)."""
import numpy as np
from PIL import Image, ImageDraw
SRC = '/tmp/sbw_jar/x/assets/superbwarfare/textures/overlay/igla_9k38/igla_scope.png'
OUT = '/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/igla/scope.png'
im = Image.open(SRC).convert('RGBA'); a = np.array(im).astype(float); H, W = a.shape[:2]
al = a[..., 3]
# 렌즈: 반투명(알파 1~230) 이고 밝은 화소 → 호박색 쪽으로
yy, xx = np.mgrid[0:H, 0:W]
ring = (al > 200) & (a[..., :3].mean(-1) < 40)                         # 검은 테
ys0, xs0 = np.where(ring[H // 4:3 * H // 4, W // 4:3 * W // 4]); cx0, cy0 = xs0.mean() + W // 4, ys0.mean() + H // 4
lens = (al < 230) & ((xx - cx0) ** 2 + (yy - cy0) ** 2 < (0.14 * W) ** 2)
a[..., 3] = np.where(lens, np.maximum(al, 40), al)                     # 렌즈에 옅은 호박색 막 (투명도 40)
a[..., 0] = np.where(lens & (al < 40), 235, np.where(lens, np.minimum(255, a[..., 0] * 1.08 + 18), a[..., 0]))
a[..., 1] = np.where(lens & (al < 40), 170, np.where(lens, a[..., 1] * 0.98 + 6, a[..., 1]))
a[..., 2] = np.where(lens & (al < 40), 70, np.where(lens, a[..., 2] * 0.78, a[..., 2]))
out = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')
# 렌즈 중심 · 반지름 추정 (렌즈 화소의 무게중심 · 넓이)
ys, xs = np.where(lens); cx, cy = xs.mean(), ys.mean(); r = np.sqrt(lens.sum() / np.pi)
d = ImageDraw.Draw(out)
for ang in (0, 90, 180, 270):
    v = np.array([np.cos(np.radians(ang)), np.sin(np.radians(ang))])
    p0 = (cx + v[0] * r * 0.9, cy + v[1] * r * 0.9); p1 = (cx + v[0] * r * 0.78, cy + v[1] * r * 0.78)
    d.line([p0, p1], fill=(110, 220, 130, 220), width=max(2, int(W / 400)))
out.save(OUT); print('ok', round(cx), round(cy), round(r))

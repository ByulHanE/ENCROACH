"""글록 18C 탄창 결합 확인: 사진 ↔ 모델 손잡이 아래 · 아래에서 본 탄창 구멍 · 탄창 따로 · 탄창 4종 끼운 모습."""
import sys, numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageEnhance
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_left, V_persp
G = '/tmp/g18c/g18c_geo.json'; T = '/tmp/g18c/g18c_tex.png'
H0 = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning')
EXT = ('mag_extended_1', 'mag_extended_2', 'mag_extended_3')
GUN = ('frame', 'grip', 'slide', 'barrel', 'trigger', 'selector', 'slide_stop', 'mag_release')
FB = '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'; F = ImageFont.truetype(FB, 24); FS = ImageFont.truetype(FB, 19)
S, Z0, Y0, YB, AX = 0.5, 3.0, 5.35, 20.0, 20.0
def g(X, Y): return np.array([0.0, Y0 + (AX + Y - YB) * S, Z0 - X * S])
def R(V, w, h, hide, sc=None, center=None, light=(-0.3, 0.6, 0.6)):
    im = render(G, T, V, W=w, H=h, scale=sc, hide=hide, bg=(255, 255, 255, 255), light=light, center=center)[0].convert('RGB')
    return ImageEnhance.Brightness(im).enhance(1.5)
out = Image.new('RGB', (1800, 1500), (240, 238, 230)); d = ImageDraw.Draw(out)
d.text((20, 12), '글록 18C 탄창 결합 확인 — 바닥판 수평 · 손잡이 바닥과 어두운 결합선 · 몸통은 손잡이 앞면과 나란히', font=F, fill=(20, 20, 20))
# ① 사진 ↔ 모델 (같은 축척, 손잡이 아래)
ph = Image.open('/home/claude/refs_g18c/left_photo.jpg').convert('RGB')
im, s, c = render(G, T, V_left(), W=800, H=600, scale=38.12 * 2, hide=H0 + EXT, bg=(255, 255, 255, 255), light=(0.4, 0.8, 0.45), outline=False)
q = (g(0.7, 1.2) @ V_left().T - c) * s; ax, ay = 400 + q[0], 300 - q[1]
sh = Image.new('RGB', (800, 650), (255, 255, 255)); sh.paste(ImageEnhance.Brightness(im.convert('RGB')).enhance(1.5), (int(round(736 - ax)), int(round(47.5 - ay))))
box = (470, 380, 800, 580)
a_ = ph.crop(box).resize((660, 400), Image.LANCZOS); b_ = sh.crop(box).resize((660, 400), Image.NEAREST)
d.text((20, 55), '① 손잡이 아래 (왼쪽 면) — 실물 사진', font=FS, fill=(60, 30, 30)); out.paste(a_, (20, 85))
d.text((700, 55), '잠식 모델 (같은 축척 · 같은 자리)', font=FS, fill=(60, 30, 30)); out.paste(b_, (700, 85))
# ② 아래에서 본 탄창 구멍 · ③ 아래 비스듬
d.text((1380, 55), '② 아래에서 (앞 = 위)', font=FS, fill=(60, 30, 30)); out.paste(R(V_persp(-90, -88), 400, 400, H0 + EXT), (1380, 85))
d.text((20, 510), '③ 아래 비스듬 (오른쪽 앞)', font=FS, fill=(60, 30, 30)); out.paste(R(V_persp(-35, -28), 560, 440, H0 + EXT), (20, 540))
d.text((600, 510), '④ 아래 비스듬 (왼쪽 뒤)', font=FS, fill=(60, 30, 30)); out.paste(R(V_persp(145, -28), 560, 440, H0 + EXT, light=(0.4, 0.6, 0.6)), (600, 540))
d.text((1180, 510), '⑤ 탄창만 (19발)', font=FS, fill=(60, 30, 30)); out.paste(R(V_left(), 300, 440, H0 + GUN + EXT), (1180, 540))
d.text((1490, 510), '⑥ 탄창만 비스듬', font=FS, fill=(60, 30, 30)); out.paste(R(V_persp(-40, 15), 300, 440, H0 + GUN + EXT), (1490, 540))
# ⑦ 탄창 4종 끼운 모습
d.text((20, 1000), '⑦ 탄창 4종 끼운 모습 (19 · 24 · 31 · 33발)', font=FS, fill=(60, 30, 30))
for k, nm in enumerate(('mag_standard', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3')):
    hd = H0 + tuple(e for e in ('mag_standard',) + EXT if e != nm)
    out.paste(R(V_persp(-25, -10), 430, 450, hd, sc=24, center=g(8.0, -7.5)), (20 + k * 445, 1030))
out.save(sys.argv[1] if len(sys.argv) > 1 else '/tmp/g18c/magcheck.png'); print('ok')

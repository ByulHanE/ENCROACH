"""잠식 근접무기 ① 나무 각목 — 3면도 (3단계, 만든 모델을 그대로 렌더). 치수는 모델 단위(1 = 1/16 블록, 실물 약 2.7cm)."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36); FS = ImageFont.truetype(FP[0], 19)
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/plank'; OUT = sys.argv[2] if len(sys.argv) > 2 else '/mnt/user-data/outputs/각목_3면도.png'
G, TX = f'{D}/wood_plank_geo.json', f'{D}/wood_plank_uv.png'
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VS = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 옆면: 손잡이 끝 왼쪽 → 자른 끝 오른쪽, 위 = +x
VT = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 90° 돌려 본 면 (위 = +z)
VE = np.array([[1, 0, 0], [0, 0, 1], [0, -1, 0]], float)     # 손잡이 끝(아래)에서
VK = np.array([[-1, 0, 0], [0, 0, 1], [0, 1, 0]], float)     # 자른 끝(위)에서
W, H = 1900, 1560
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '잠식 근접무기 3면도 — 나무 각목 (두 손 둔기)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '잠식 자체 모델 (큐브 · 텍스처 새로 만듦) · 길이 · 쥐는 법 · 수치만 LR Tactical 야구 방망이 참고 · 4.5cm 정사각 각목 + 손잡이 검은 테이프', font=FS, fill=(120, 30, 30))
Ps = {}
def view(key, V, x0, y0, w, h, lab, sc):
    d.text((x0, y0), lab, font=FL, fill=(30, 30, 30))
    Lt = 0.85 * V[2] + 0.45 * V[1] + 0.25 * V[0]          # 보는 쪽에서 비추는 빛 (3면도 보기용)
    im, s, c = render(G, TX, V, W=w, H=h, scale=sc, hide=HIDE, bg=BG + (255,), light=tuple(Lt))
    img.paste(im, (x0, y0 + 40), im)
    Ps[key] = lambda p: (x0 + w / 2 + ((np.asarray(p, float) @ V.T - c) * s)[0], y0 + 40 + h / 2 - ((np.asarray(p, float) @ V.T - c) * s)[1])
def dim(key, a, b, txt, off):
    P = Ps[key]; pa, pb = P(a), P(b); horiz = abs(pa[0] - pb[0]) >= abs(pa[1] - pb[1])
    if horiz: pa = (pa[0], pa[1] + off); pb = (pb[0], pa[1])
    else: pa = (pa[0] + off, pa[1]); pb = (pa[0], pb[1])
    d.line([pa, pb], fill=(170, 30, 30), width=2)
    for p in (pa, pb):
        d.line([(p[0], p[1] - 9), (p[0], p[1] + 9)] if horiz else [(p[0] - 9, p[1]), (p[0] + 9, p[1])], fill=(170, 30, 30), width=2)
    bx = d.textbbox((0, 0), txt, font=F); tw = bx[2] - bx[0]; mx, my = (pa[0] + pb[0]) / 2, (pa[1] + pb[1]) / 2
    tx, ty = (mx - tw / 2, my + (8 if off > 0 else -30)) if horiz else (mx + (12 if off > 0 else -tw - 12), my - 12)
    d.rectangle([tx - 4, ty - 2, tx + tw + 4, ty + 24], fill=(250, 248, 240)); d.text((tx, ty), txt, font=F, fill=(150, 20, 20))
def lab(key, p, text, tx, ty):
    X, Y = Ps[key](p); bx = d.textbbox((0, 0), text, font=F); w = bx[2] - bx[0]
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
SC = 54
view('S', VS, 30, 110, 1840, 380, '① 옆면 (손잡이 끝 왼쪽 → 자른 끝 오른쪽)', SC)
view('T', VT, 30, 560, 1840, 260, '② 90° 돌려 본 면', SC)
view('E', VE, 40, 930, 300, 300, '③ 손잡이 끝에서', 110)
view('K', VK, 370, 930, 300, 300, '④ 자른 끝에서', 110)
view('P', rx_(25) @ ry_(-30) @ VS, 700, 930, 1170, 420, '⑤ 사선', 34)
h = 0.825
dim('S', (h + 0.1, 2.7, 0), (h + 0.1, 32.7, 0), '전체 길이 30.0 (약 81cm)', 205)
dim('S', (-h, 2.7, 0), (-h, 9.7, 0), '테이프 감음 7.0', 62)
dim('S', (-h, 9.7, 0), (-h, 32.7, 0), '나무 23.0', 62)
dim('S', (-h, 33.2, 0), (h, 33.2, 0), '단면 1.65 (약 4.5cm)', 0)
dim('T', (0, 20, -h), (0, 20, h), '1.65', 0)
lab('S', (h + 0.05, 5.0, 0), '오른손 (손잡이 아래)', 230, 175)
lab('S', (h + 0.05, 7.4, 0), '왼손 (바로 위)', 470, 175)
lab('S', (h + 0.09, 9.45, 0), '테이프 끝 두 겹', 690, 175)
lab('S', (h, 24.45, -h), '찍힌 자국', 1300, 175)
lab('S', (h, 32.4, -h + 0.3), '거스러미', 1640, 175)
lab('T', (0, 6.2, h), '손안에서 돌리는 축 (y 6.2)', 330, 840)
lab('T', (0, 3.0, h), '아래 끝 한 바퀴 더', 40, 840)
lab('T', (0, 20.5, h), '나뭇결 · 옹이 (면마다 다름)', 900, 840)
lab('T', (0, 32.7, 0.2), '톱으로 자른 끝면 (나이테)', 1460, 840)
d.text((40, 1390), '모델: 뼈 root → staff → weapon (큐브 11 · 회전 4) · right/left → 손 자리 · camera · idle_view · positioning — LR 근접무기 형식, 손안에서 돌리는 축 = 손잡이 가운데', font=F, fill=(40, 40, 40))
d.text((40, 1422), '텍스처 128 × 512 (12픽셀/단위) · 소나무 각목 #c89c68 바탕 + 결 #a87a4a · 옹이 #845c36 · 끝면 나이테 · 테이프 #2e2e31 (감은 이음 줄 밝게) · 끝 쪽 때', font=F, fill=(40, 40, 40))
d.text((40, 1454), '들뜬 테이프 자락 (테이프 끝 한쪽 면) · 모서리 찍힌 자국 2 · 거스러미 3 — 글자 · 상표 없음', font=F, fill=(40, 40, 40))
img.save(OUT); print(OUT)

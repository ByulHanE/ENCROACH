"""잠식 근접무기 3면도 — 소방도끼 (3단계, 만든 모델을 그대로 렌더)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36)
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/axe'; OUT = sys.argv[2] if len(sys.argv) > 2 else '/mnt/user-data/outputs/소방도끼_3면도.png'
G, TX = f'{D}/fire_axe_geo.json', f'{D}/fire_axe_uv.png'
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 왼쪽 면: 자루 끝 왼쪽 → 머리 오른쪽, 날 아래
VR = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0]], float)    # 오른쪽 면: 날 위
VF = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 날 쪽에서 (두께)
VT = np.array([[0, 0, 1], [1, 0, 0], [0, 1, 0]], float)      # 머리 위에서 (날 왼쪽 · 피크 오른쪽)
W, H = 1900, 1600
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '잠식 근접무기 3면도 — 소방도끼 (새것 · 두 손 · 무거움)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '잠식 자체 모델 (큐브 · 텍스처 새로) · 새것: 깨끗한 빨간 칠 · 새로 간 날 · 니스 칠 나무 자루 · 검은 고무 손잡이 — 글자 · 상표 없음', font=F, fill=(120, 30, 30))
Ps = {}
def view(key, V, x0, y0, w, h, lab, sc):
    d.text((x0, y0), lab, font=FL, fill=(30, 30, 30))
    Lt = 0.85 * V[2] + 0.45 * V[1] + 0.25 * V[0]
    im, s, c = render(G, TX, V, W=w, H=h, scale=sc, hide=HIDE, bg=BG + (255,), light=tuple(Lt))
    img.paste(im, (x0, y0 + 40), im)
    Ps[key] = lambda p: (x0 + w / 2 + ((np.asarray(p, float) @ V.T - c) * s)[0], y0 + 40 + h / 2 - ((np.asarray(p, float) @ V.T - c) * s)[1])
def dim(key, a, b, txt, off):
    P = Ps[key]; pa, pb = P(a), P(b); horiz = abs(pa[0] - pb[0]) >= abs(pa[1] - pb[1])
    if horiz: pa = (pa[0], pa[1] + off); pb = (pb[0], pa[1])
    else: pa = (pa[0] + off, pa[1]); pb = (pa[0], pb[1])
    d.line([pa, pb], fill=(170, 30, 30), width=2)
    for p in (pa, pb): d.line([(p[0], p[1] - 9), (p[0], p[1] + 9)] if horiz else [(p[0] - 9, p[1]), (p[0] + 9, p[1])], fill=(170, 30, 30), width=2)
    bx = d.textbbox((0, 0), txt, font=F); tw = bx[2] - bx[0]; mx, my = (pa[0] + pb[0]) / 2, (pa[1] + pb[1]) / 2
    tx, ty = (mx - tw / 2, my + (8 if off > 0 else -30)) if horiz else (mx + (12 if off > 0 else -tw - 12), my - 12)
    d.rectangle([tx - 4, ty - 2, tx + tw + 4, ty + 24], fill=(250, 248, 240)); d.text((tx, ty), txt, font=F, fill=(150, 20, 20))
def lab(key, p, text, tx, ty):
    X, Y = Ps[key](p); bx = d.textbbox((0, 0), text, font=F); w = bx[2] - bx[0]
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
SC = 46
view('L', VL, 30, 110, 1840, 680, '① 왼쪽 면 (자루 끝 왼쪽 → 머리 오른쪽, 날 아래 · 피크 위)', SC)
view('F', VF, 30, 860, 1840, 190, '② 날 쪽에서 본 면 (두께)', SC)
view('T', VT, 40, 1110, 400, 300, '③ 머리 위에서', 44)
view('R', VR, 470, 1110, 860, 300, '④ 오른쪽 면 (날 위)', 23)
view('P', rx_(20) @ ry_(-35) @ VL, 1350, 1110, 520, 330, '⑤ 사선', 15)
dim('L', (0, 0, -7.0), (0, 33.9, -7.0), '전체 길이 33.9 (약 92cm)', 20)
dim('L', (0, 26.4, -6.6), (0, 26.4, 6.0), '머리 폭 12.6 (약 34cm)', 0)
dim('L', (0, 1.3, -1.4), (0, 7.2, -1.4), '고무 손잡이 5.9', 40)
lab('L', (0, 3.0, 0.75), '오른손 (자루 끝)', 120, 220)
lab('L', (0, 8.5, 0.75), '왼손 (휘두를 땐 미끄러져 내려옴)', 330, 220)
lab('L', (0, 0.6, -0.95), '손잡이 혹 (나무)', 40, 700)
lab('L', (0, 7.0, -0.8), '고무 손잡이 테두리', 280, 700)
lab('L', (0, 18.0, -0.75), '니스 칠 자루', 650, 700)
lab('L', (0, 31.4, 0.3), '머리 고정 리벳', 1120, 220)
lab('L', (0, 33.85, 0), '쐐기 (자루 끝)', 1400, 160)
lab('L', (0, 31.3, 6.1), '피크 (끝 살짝 아래로)', 1620, 300)
lab('L', (0, 30.0, -3.0), '깨끗한 빨간 칠', 1100, 740)
lab('L', (0, 28.0, -6.5), '새로 간 날', 1560, 740)
n = len(json.load(open(G))['minecraft:geometry'][0]['bones'][2]['cubes'])
d.text((40, 1460), f'모델: 뼈 root(피벗 = 손잡이 y 4.5) → staff → weapon (큐브 {n}) · righthand · lefthand(팔 자리) · camera · idle_view · positioning — LR 근접무기 형식 (각목과 같은 구조)', font=F, fill=(40, 40, 40))
d.text((40, 1492), '날 (더욱 매끄럽게): 속은 얇은 조각 40개, 테두리는 선을 따라 기울인 띠 큐브로 덮어 계단 없음 · 앞 25% 연마면 + 날 끝 · 피크도 조각 24개 + 위아래 띠', font=F, fill=(40, 40, 40))
d.text((40, 1524), '텍스처 1024 × 1024 (12픽셀/단위) · 빨강 #b81e1e (모서리 광택) · 연마면 #a8acb0 → 날 끝 #eceef0 · 피크 쇠 #96989c · 자루 #cea268 니스 · 고무 손잡이 #262628 홈 줄', font=F, fill=(40, 40, 40))
img.save(OUT); print(OUT)

"""잠식 근접무기 3면도 — 삽 (3단계, 만든 모델을 그대로 렌더)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36)
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/shovel'; OUT = sys.argv[2] if len(sys.argv) > 2 else '/mnt/user-data/outputs/삽_3면도.png'
G, TX = f'{D}/shovel_geo.json', f'{D}/shovel_uv.png'
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 왼쪽 면: 손잡이 왼쪽 → 칼끝 오른쪽, 날 아래
VR = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0]], float)    # 오른쪽 면: 날 위
VF = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 날 쪽에서 (두께)
VT = np.array([[0, 0, 1], [1, 0, 0], [0, 1, 0]], float)      # 머리 위에서 (날 왼쪽 · 피크 오른쪽)
W, H = 1900, 1560
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '잠식 근접무기 3면도 — 삽 (공사용 둥근 삽 · 오래 씀 · 두 손)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '잠식 자체 모델 (큐브 · 텍스처 새로) · 오래 쓴 삽: 녹 · 흙 얼룩 · 닳아 반짝이는 날 끝 · 손때 묻고 갈라진 자루 · 칠 벗겨진 D 손잡이 — 글자 · 상표 없음', font=F, fill=(120, 30, 30))
Ps = {}
def view(key, V, x0, y0, w, h, lab, sc, center=None):
    d.text((x0, y0), lab, font=FL, fill=(30, 30, 30))
    Lt = 0.85 * V[2] + 0.45 * V[1] + 0.25 * V[0]
    im, s, c = render(G, TX, V, W=w, H=h, scale=sc, hide=HIDE, bg=BG + (255,), light=tuple(Lt), center=None if center is None else np.asarray(center, float) @ V.T)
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
VFr = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)    # 앞(−z, 떠 담는 면)에서
SC = 37
view('A', VFr, 30, 110, 1840, 470, '① 앞면 (떠 담는 오목한 면, D 손잡이 왼쪽 → 날 끝 오른쪽)', SC)
view('L', VL, 30, 650, 1840, 200, '② 옆면 (두께 — 날 양옆이 앞으로 15° 접혀 앞면이 오목함)', SC)
view('E', np.array([[1, 0, 0], [0, 0, -1], [0, 1, 0]], float), 40, 920, 400, 330, '③ 날 끝 쪽에서 (오목한 단면)', 40)
view('Z', VFr, 470, 920, 760, 330, '④ 날 확대 (녹 · 흙 · 닳은 날 끝)', 26, center=(0, 40.0, 0))
view('P', rx_(25) @ ry_(-35) @ VFr, 1260, 920, 620, 330, '⑤ 사선', 12)
dim('A', (0, 0, 0), (0, 45.4, 0), '전체 길이 45.4 (약 123cm)', 210)
dim('A', (0, 34.5, 0), (0, 45.4, 0), '날 10.9 (29cm)', -200)
dim('A', (-4.3, 37.0, 0), (4.3, 37.0, 0), '날 폭 8.6 (23cm)', 40)
dim('A', (0, 3.9, 0), (0, 29.4, 0), '자루 25.5 (69cm) · 굵기 3.4cm', -60)
lab('A', (1.6, 0.5, 0), '오른손 (D 손잡이 나무 가로대)', 60, 172)
lab('A', (0.6, 16.0, 0), '왼손 (자루 가운데 · 손때)', 520, 172)
lab('A', (-1.2, 2.0, 0), 'D 손잡이 (검은 칠 벗겨짐)', 40, 540)
lab('A', (-0.3, 19.0, 0), '갈라진 금', 640, 540)
lab('A', (0.5, 30.5, 0), '쇠 소켓 · 못', 1000, 540)
lab('A', (3.5, 34.8, 0), '발판 (뒤로 접힘)', 1150, 172)
lab('A', (2.0, 38.0, 0), '녹 얼룩', 1450, 172)
lab('A', (-1.5, 43.0, 0), '흙 얼룩', 1300, 540)
lab('A', (0, 45.1, 0), '닳아 반짝이는 날 끝', 1600, 540)
n = len(json.load(open(G))['minecraft:geometry'][0]['bones'][2]['cubes'])
d.text((40, 1300), f'모델: 뼈 root(피벗 = 자루 y 14.0) → staff → weapon (큐브 {n}) · righthand · lefthand(팔 자리) · camera · idle_view · positioning — LR 근접무기 형식', font=F, fill=(40, 40, 40))
d.text((40, 1332), '날: 가운데 판(폭 3.8) + 양옆 날개(앞으로 15°) = 오목한 날, 둥근 끝은 0.2 높이 조각 24줄 · 두께 0.16 (4.3mm) · 뒤에 가운데 골 · 위 테두리 발판', font=F, fill=(40, 40, 40))
d.text((40, 1364), '녹 · 흙 · 날 끝 반짝임은 위치 노이즈로 칠해 조각 사이에서 끊기지 않음 · 텍스처 1024 × 512 (12픽셀/단위)', font=F, fill=(40, 40, 40))
img.save(OUT); print(OUT)

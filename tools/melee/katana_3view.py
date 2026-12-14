"""잠식 근접무기 3면도 — 카타나 (3단계, 만든 모델을 그대로 렌더)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36)
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/katana'; OUT = sys.argv[2] if len(sys.argv) > 2 else '/mnt/user-data/outputs/카타나_3면도.png'
G, TX = f'{D}/katana_geo.json', f'{D}/katana_uv.png'
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 왼쪽 면: 손잡이 왼쪽 → 칼끝 오른쪽, 날 아래
VR = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0]], float)    # 오른쪽 면: 날 위
VF = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 날 쪽에서 (두께)
VT = np.array([[0, 0, 1], [1, 0, 0], [0, 1, 0]], float)      # 머리 위에서 (날 왼쪽 · 피크 오른쪽)
W, H = 1900, 1500
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '잠식 근접무기 3면도 — 카타나 (진검 · 두 손 · 빠르게 벰)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '잠식 자체 모델 (큐브 · 텍스처 새로) · 실물 비율 일본도: 휜 날 · 담금질 무늬 · 능선 · 황동 칼 밑 쇠 · 둥근 철 코등이 · 흰 바탕 + 검은 끈 손잡이 — 글자 · 문양 · 상표 없음', font=F, fill=(120, 30, 30))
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
SC = 46
view('L', VL, 30, 110, 1840, 560, '① 왼쪽 면 (손잡이 왼쪽 → 칼끝 오른쪽, 날 아래 · 칼등 위)', SC)
view('F', VF, 30, 740, 1840, 170, '② 날 쪽에서 본 면 (두께 — 칼등 0.73cm, 날 쪽으로 얇아짐)', SC)
view('T', np.array([[1, 0, 0], [0, 0, -1], [0, 1, 0]], float), 40, 970, 360, 330, '③ 칼끝 쪽에서 (코등이 · 단면)', 70)
view('Z', VL, 430, 970, 820, 330, '④ 칼끝 확대 (매끄러운 날선 · 담금질 무늬)', 75, center=(0, 34.6, 1.7))
view('P', rx_(25) @ ry_(-30) @ VL, 1270, 970, 610, 330, '⑤ 사선', 15)
dim('L', (0, 0, -1.4), (0, 37.4, -1.4), '전체 길이 37.4 (약 101cm)', 40)
dim('L', (0, 10.5, 3.2), (0, 37.4, 3.2), '날 26.9 (약 73cm) · 휨 약 1.7cm', -30)
dim('L', (0, 0, 1.0), (0, 9.27, 1.0), '손잡이 9.3 (25cm)', -60)
lab('L', (0, 2.0, 0.5), '왼손 (손잡이 끝)', 60, 160)
lab('L', (0, 7.6, 0.5), '오른손 (코등이 밑)', 300, 160)
lab('L', (0, 0.15, -0.6), '손잡이 끝 쇠', 40, 620)
lab('L', (0, 4.6, -0.3), '흰 바탕 + 검은 끈 마름모 감기', 200, 620)
lab('L', (0, 7.85, -0.25), '대나무 못', 520, 620)
lab('L', (0, 9.43, 1.3), '둥근 철 코등이 (지름 7.3cm)', 560, 160)
lab('L', (0, 10.1, 0.35), '황동 칼 밑 쇠', 880, 160)
lab('L', (0, 22.0, 0.74), '칼등 · 능선 (밝은 줄)', 1180, 160)
lab('L', (0, 20.0, 0.0), '담금질 무늬 (흰 물결 · 날 쪽)', 1000, 620)
lab('L', (0, 37.3, 2.45), '칼끝 (둥근 날선)', 1600, 160)
n = len(json.load(open(G))['minecraft:geometry'][0]['bones'][2]['cubes'])
d.text((40, 1340), f'모델: 뼈 root(피벗 = 손잡이 y 5.0) → staff → weapon (큐브 {n}) · righthand · lefthand(팔 자리) · camera · idle_view · positioning — LR 근접무기 형식 (각목 · 도끼와 같은 구조)', font=F, fill=(40, 40, 40))
d.text((40, 1372), '매끄러운 날: 0.3 높이 조각 85개 + 칼끝 22개, 조각마다 휨 기울기대로 돌려 위아래가 이어짐 (계단 없음) · 조각 옆면은 위치로만 칠해 줄무늬 없음', font=F, fill=(40, 40, 40))
d.text((40, 1404), '단면: 칼등 ~ 능선 두께 0.27 → 칼끝 쪽 0.15, 날 쪽 띠 0.11 (연마 경사) · 폭 3.2 → 2.4cm · 텍스처 1024 × 256 (12픽셀/단위)', font=F, fill=(40, 40, 40))
img.save(OUT); print(OUT)

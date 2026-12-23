"""잠식 근접무기 3면도 — 도로 표지판 (3단계, 만든 모델을 그대로 렌더)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36)
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/road_sign'; OUT = sys.argv[2] if len(sys.argv) > 2 else '/mnt/user-data/outputs/도로표지판_3면도.png'
G, TX = f'{D}/road_sign_geo.json', f'{D}/road_sign_uv.png'
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 왼쪽 면: 손잡이 왼쪽 → 칼끝 오른쪽, 날 아래
VR = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0]], float)    # 오른쪽 면: 날 위
VF = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 날 쪽에서 (두께)
VT = np.array([[0, 0, 1], [1, 0, 0], [0, 1, 0]], float)      # 머리 위에서 (날 왼쪽 · 피크 오른쪽)
W, H = 1900, 2050
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '잠식 근접무기 3면도 — 도로 표지판 (진입 금지 · 뽑아서 바로 씀 · 두 손 · 무거움)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '잠식 자체 모델 (큐브 · 텍스처 새로) · 빨강 원 + 흰 가로줄 (글자 · 기관 표시 없음) · 칠 벗겨짐 · 긁힘 · 총알 구멍 2 · 눌린 자국 · 녹슨 도금 기둥 · 테이프 손잡이', font=F, fill=(120, 30, 30))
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
VFr = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)    # 앞(−z, 표지 면)에서
VBk = np.array([[0, 1, 0], [-1, 0, 0], [0, 0, 1]], float)    # 뒤에서
SC = 22
view('A', VFr, 30, 110, 1840, 560, '① 앞면 (표지 면, 기둥 아래 끝 왼쪽 → 판 오른쪽)', 23)
view('B', VBk, 30, 740, 1840, 470, '② 뒷면 (보강 채널 · U 자 고정 쇠 · 볼트 · 총알이 뒤로 터진 자국)', 22)
view('L', VL, 30, 1280, 1840, 170, '③ 옆면 (판 두께 · 기둥이 판 뒤에 붙음 · 아래 끝 뜯겨 휨)', 30)
view('Z', VFr, 40, 1520, 700, 330, '④ 판 확대 (칠 벗겨짐 · 총알 구멍 · 눌린 자국 · 긁힘)', 13.5, center=(0, 40.0, 0))
view('P', rx_(20) @ ry_(-35) @ VFr, 760, 1520, 1100, 330, '⑤ 사선', 11)
dim('A', (0, -2.2, 0), (0, 50.8, 0), '전체 약 53 (≈ 143cm)', 230)
dim('A', (-11, 52.0, 0), (11, 52.0, 0), '판 지름 22 (60cm)', 20)
dim('A', (0, 0.3, 0), (0, 9.3, 0), '테이프 손잡이 9', -60)
lab('A', (0, 1.5, 0), '뒷손', 40, 160)
lab('A', (0, 8.0, 0), '앞손', 260, 160)
lab('A', (0, -1.6, 0), '뜯겨 휜 아래 끝', 40, 600)
lab('A', (0, 20.0, 0.9), '아연 도금 기둥 Ø 4.9cm (녹 · 긁힘)', 420, 600)
lab('A', (-5.2, 43.6, -1), '총알 구멍 (주위 찢긴 알루미늄)', 1000, 160)
lab('A', (0, 40.0, -1), '흰 가로줄 (글자 없음)', 1500, 160)
n = len(json.load(open(G))['minecraft:geometry'][0]['bones'][2]['cubes'])
d.text((40, 1880), f'모델: 뼈 root(피벗 = 기둥 y 8.0, 앞손) → staff → weapon (큐브 {n}) · righthand · lefthand(팔 자리) · camera · idle_view · positioning — LR 근접무기 형식', font=F, fill=(40, 40, 40))
d.text((40, 1912), '판: 가로 띠 0.4 높이 55줄로 둥근 윤곽 · 두께 0.14 · 앞면 무늬와 낡음은 위치 함수로 칠해 띠 사이에서 끊기지 않음 · 총알 구멍은 앞뒤 같은 자리(뒤는 터진 자국)', font=F, fill=(40, 40, 40))
d.text((40, 1944), '기둥: 1.8 각 50.6 + 마개 · 아래 끝 뜯긴 조각(비스듬히) · 테이프 9 + 들뜬 끝 · 텍스처 1024 × 1024 (12픽셀/단위)', font=F, fill=(40, 40, 40))
img.save(OUT); print(OUT)

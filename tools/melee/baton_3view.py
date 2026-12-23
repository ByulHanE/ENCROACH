"""잠식 근접무기 3면도 — 곤봉 4종 (3단계, 만든 모델을 그대로 렌더)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36)
OUT = '/mnt/user-data/outputs/곤봉4종_3면도.png'
G = TX = None
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 왼쪽 면: 손잡이 왼쪽 → 칼끝 오른쪽, 날 아래
VR = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0]], float)    # 오른쪽 면: 날 위
VF = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 날 쪽에서 (두께)
VT = np.array([[0, 0, 1], [1, 0, 0], [0, 1, 0]], float)      # 머리 위에서 (날 왼쪽 · 피크 오른쪽)
W, H = 1900, 1880
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '잠식 근접무기 3면도 — 곤봉 4종 (한 손 · 오래 씀)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '잠식 자체 모델 (큐브 · 텍스처 새로) · 공통 낡음: 찍힌 자국 · 끝쪽 마른 피 얼룩 · 손때 — 글자 · 상표 · 기관 표시 없음 · 오른손 위치 = 파란 원', font=F, fill=(120, 30, 30))
Ps = {}
def view(key, V, x0, y0, w, h, lab, sc, center=None):
    global G, TX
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
ITEMS = [('wood_club', '(가) 나무 곤봉 — 끝이 굵어지는 단단한 나무 · 손잡이 홈 · 가죽 끈 고리', '전체 20.6 (56cm) · 손잡이 Ø 3cm → 끝 Ø 5.4cm', 1.1),
         ('pipe_club', '(나) 쇠파이프 곤봉 — 수도관 토막 · 녹 · 긁힘 · 테이프 손잡이 · 나사식 끝 마개', '전체 21.9 (59cm) · Ø 3.5cm', 1.1),
         ('riot_baton', '(다) 검은 진압봉 — 고무 · 플라스틱 · 고리 홈 손잡이 · 긁혀 하얀 줄 (기관 표시 없음)', '전체 22.4 (60cm) · Ø 3.2cm', 1.1),
         ('expandable_baton', '(라) 삼단봉 — 고무 손잡이 + 쇠 마디 2 · 끝 쇠뭉치 (마디는 따로 뼈 → 꺼낼 때 철컥 펼침)', '펼침 21.7 (59cm) · 접힘 8.4 (23cm)', 1.0)]
y = 110
for k, (kid, title, dims, _) in enumerate(ITEMS):
    G, TX = f'/tmp/{kid}/{kid}_geo.json', f'/tmp/{kid}/{kid}_uv.png'
    view(f'L{k}', VL, 30, y, 1240, 300, title, 50)
    view(f'P{k}', rx_(22) @ ry_(-32) @ VL, 1290, y + 30, 580, 270, '', 22)
    P = Ps[f'L{k}']; X, Y = P((0, 2.6, 0)); d.ellipse([X - 11, Y - 11, X + 11, Y + 11], outline=(30, 90, 200), width=4)
    dim(f'L{k}', (0, -0.3 if kid != 'wood_club' else 0, -1.6), (0, {'wood_club': 20.6, 'pipe_club': 21.85, 'riot_baton': 22.0, 'expandable_baton': 21.7}[kid], -1.6), dims, 60)
    y += 430
d.text((40, 1830), '모델: 뼈 root(피벗 = 손잡이 y 2.6, 오른손) → staff → weapon (삼단봉은 weapon → seg2 → seg3) · LR 근접무기 형식 · 단면 = 원에 내접한 네모 4개(둥글게) · 텍스처 1024 × 256', font=F, fill=(40, 40, 40))
img.save(OUT); print(OUT)

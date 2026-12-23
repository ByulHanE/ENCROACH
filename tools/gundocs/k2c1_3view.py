"""K2C1 3면도 (3단계, 요구 #297) — 잠식 모델(k2c1.py)을 그대로 정사영으로 그림 + 치수 + 라벨 + 실총과 다른 점."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 38); FS = ImageFont.truetype(FP[0], 19)
G = '/tmp/k2c1/k2c1_geo.json'; T = '/tmp/k2c1/k2c1.png'; OUT = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/K2C1_3면도.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
BG = (232, 228, 216); RED = (165, 25, 25)
S, Z0, Y0, YB = 0.5, 17.0, 9.5, 20.0; AX = 20.0
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
W, H = 1900, 2240
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
nc = sum(len(b.get('cubes', [])) for b in __import__('json').load(open(G))['minecraft:geometry'][0]['bones'])
d.text((40, 20), '잠식 원거리 무기 3면도 — K2C1 소총 (기본형 465mm · 깨끗한 군용) · 3차', font=FT, fill=(25, 25, 25))
d.text((40, 74), f'사용자 기준 그림의 치수를 옮겨 새로 만든 잠식 모델 (TaCZ 큐브 안 씀) · 5.56mm 30발 · 전체 101.4cm · 큐브 {nc} (확장 탄창 · 접은 가늠자 포함) · 둥근 모서리 · 텍스처 TaCZ 기준 2px/단위 · 글자 없음', font=FS, fill=(60, 60, 60))
SC = 34.0
def view(V, x0, y0, w, h, title, sc=SC, pose=None, hide=HIDE, light=(-0.4, 0.8, 0.45)):
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    im, s, c = render(G, T, V, W=w, H=h, scale=sc, hide=hide, bg=BG + (255,), pose=pose, light=light)
    img.paste(im, (x0, y0 + 40), im)
    def P(p):
        q = (np.asarray(p, float) @ V.T - c) * s
        return (x0 + w / 2 + q[0], y0 + 40 + h / 2 - q[1])
    return P
def lab(P, pcm, text, tx, ty):
    X, Y = P(g(*pcm)); bx = d.textbbox((0, 0), text, font=F); w = bx[2] - bx[0]
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
def dim(P, a, b, txt, off, horiz=True):
    pa, pb = P(g(*a)), P(g(*b))
    if horiz: pa = (pa[0], pa[1] + off); pb = (pb[0], pa[1])
    else: pa = (pa[0] + off, pa[1]); pb = (pa[0], pb[1])
    d.line([pa, pb], fill=RED, width=2)
    for p in (pa, pb):
        if horiz: d.line([(p[0], p[1] - 8), (p[0], p[1] + 8)], fill=RED, width=2)
        else: d.line([(p[0] - 8, p[1]), (p[0] + 8, p[1])], fill=RED, width=2)
    bx = d.textbbox((0, 0), txt, font=F); tw = bx[2] - bx[0]; mx, my = (pa[0] + pb[0]) / 2, (pa[1] + pb[1]) / 2
    tx, ty = (mx - tw / 2, my + (6 if off > 0 else -28)) if horiz else ((mx + 8, my - 12) if off >= 0 else (mx - tw - 12, my - 12))
    d.rectangle([tx - 4, ty - 2, tx + tw + 4, ty + 24], fill=(250, 248, 240)); d.text((tx, ty), txt, font=F, fill=RED)

# ① 오른쪽 면
P = view(V_right(), 30, 110, 1840, 640, '① 오른쪽 면 (총구 → 오른쪽)', sc=33.0)
dim(P, (0, AX - 11.6), (101.4, AX - 11.6), '전체 101.4 cm (개머리 펼침 · 접어 넣음 94.0 · 옆으로 접음 73.0)', 196)
dim(P, (48.5, AX - 3.6), (94.0, AX - 3.6), '총열 46.5 (약실 ~ 소염기 앞, 덮개 안 포함)', 125)
dim(P, (94.0, AX + 2.6), (101.4, AX + 2.6), '소염기 7.4', -40)
dim(P, (51.6, AX - 3.4), (71.8, AX - 3.4), '총열덮개 20.2', 60)
dim(P, (103.2, AX + 7.5), (103.2, AX - 17.9), '높이 25.4', -1, horiz=False)
lab(P, (1.0, AX - 4.0, -2.1), '신축 개머리 (창 구멍 · 조절 레버)', 40, 180)
lab(P, (25.3, AX + 0.6, -2.2), '접이 축 (오른쪽으로 접힘)', 230, 140)
lab(P, (33.4, AX + 5.4, -1.0), '탈착식 접이 가늠자', 470, 140)
lab(P, (43.0, AX + 0.7, -2.4), '탄피 배출구 + 노리쇠', 690, 140)
lab(P, (48.3, AX + 2.1, -4.3), '장전손잡이 (노리쇠와 같이 움직임)', 860, 190)
lab(P, (60.0, AX + 3.9, -0.6), '위 레일 (윗총몸 ~ 덮개)', 1080, 140)
lab(P, (60.0, AX + 1.6, -2.45), '비스듬 구멍 10', 1150, 190)
lab(P, (83.0, AX + 7.3, -1.0), '가늠쇠 (둥근 고리 덮개)', 1380, 140)
lab(P, (84.8, AX + 2.0, -0.6), '가스 마개', 1500, 190)
lab(P, (77.0, AX + 2.3, -0.6), '노출 가스관', 1300, 240)
lab(P, (98.0, AX + 1.0, -0.6), '소염기 (뒤 홈 고리)', 1620, 190)
lab(P, (67.0, AX - 0.2, -3.2), '옆 짧은 레일 (레이저 자리)', 1350, 680)
lab(P, (60.0, AX - 1.65, -2.45), '둥근 구멍 10', 1060, 680)
lab(P, (58.2, AX - 3.4, -0.6), '아래 짧은 레일 (앞손잡이 자리)', 1130, 730)
lab(P, (44.4, AX - 4.0, -2.4), '탄창 멈치 (오른쪽)', 830, 690)
lab(P, (47.5, AX - 12.0, -1.2), '30발 STANAG 탄창 (세로 줄 3)', 820, 740)
lab(P, (32.0, AX - 10.0, -1.6), 'MOE 식 권총손잡이 (25°)', 430, 740)
lab(P, (39.0, AX - 8.1, -0.3), '방아쇠울', 560, 680)
# ② 왼쪽 면 (빛을 왼쪽에서)
P = view(V_left(), 30, 800, 1840, 560, '② 왼쪽 면 (기준 그림과 같은 방향)', sc=33.0, light=(0.4, 0.8, 0.45))
lab(P, (34.5, AX - 4.0, 2.4), '조정간 (안전 · 단발 · 점사 · 연발 = 글자 대신 색 점)', 1090, 1300)
lab(P, (41.7, AX - 1.5, 2.4), '노리쇠 멈치 레버 (줄무늬)', 760, 1330)
lab(P, (46.2, AX + 1.4, 2.4), '왼쪽 덧판', 760, 830)
lab(P, (44.4, AX - 4.0, 2.45), '왼쪽 둥근 단추 · 세로 판', 560, 1300)
lab(P, (35.9, AX + 4.25, 1.5), '가늠자 고정 손잡이', 1080, 830)
# ③ 윗면 · ④ 정면
P = view(V_top(), 30, 1410, 1240, 300, '③ 윗면 (총구 → 오른쪽, 위 = 총의 왼쪽)', sc=21)
P = view(V_front(), 1300, 1410, 560, 300, '④ 총구 쪽', sc=24)
# ⑤ 입체 · ⑥ 개머리 접음 · ⑦ 탄창 / 가늠자
P = view(V_persp(-35, 18), 30, 1760, 900, 400, '⑤ 입체', sc=15)
P = view(V_persp(-35, 18), 960, 1760, 540, 400, '⑥ 개머리 옆으로 접음', sc=11, pose={'stock': {'rot': [0, -178, 0]}})
P = view(V_right(), 1520, 1760, 360, 400, '⑦ 조준경 달면', sc=11,
         hide=tuple(h for h in HIDE if h != 'sight_folded') + ('sight',))
y = H - 74
d.text((40, y), '기준 그림(사용자 제공 K2C1 왼쪽 면)과 다른 점: 조정간 글자(안전 · 단발 · 연발) 대신 색 점 · 긁힘 · 칠 벗겨짐 없음(깨끗한 군용) · 큐브라 둥근 면은 16각.', font=FS, fill=(40, 40, 40))
d.text((40, y + 30), '숨김 부품 (그림에 없음): 확장 탄창 40 · 50 · 60발 (mag_extended_1~3), 재장전용 새 탄창 (additional_magazine), 접은 가늠자 (⑦ 에서만).', font=FS, fill=(40, 40, 40))
img.save(OUT); print(OUT)

"""글록 18C 3면도 (3단계, 요구 #302) — 잠식 모델(g18c.py)을 그대로 정사영으로 그림 + 치수 + 라벨 + 실총과 다른 점."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageEnhance
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 38); FS = ImageFont.truetype(FP[0], 19)
G = '/tmp/g18c/g18c_geo.json'; T = '/tmp/g18c/g18c_tex.png'; OUT = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/글록18C_3면도.png'
EXT = ('mag_extended_1', 'mag_extended_2', 'mag_extended_3')
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand') + EXT
BG = (232, 228, 216); RED = (165, 25, 25)
S, Z0, Y0, YB = 0.5, 3.0, 5.35, 20.0; AX = 20.0
def A(dy): return AX + dy
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
W, H = 1900, 2050
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
nc = sum(len(b.get('cubes', [])) for b in json.load(open(G))['minecraft:geometry'][0]['bones'])
d.text((40, 20), '잠식 원거리 무기 3면도 — 글록 18C 기관권총 (새것 · 깨끗한 검정)', font=FT, fill=(25, 25, 25))
d.text((40, 74), f'실총 제원 · 사진으로 새로 만든 잠식 모델 (TaCZ 파일 안 씀) · 9mm 19발 (확장 24 / 31 / 33) · 단발 ↔ 연발 · 전체 18.8cm · 큐브 {nc} (확장 탄창 포함) · 글자 · 상표 없음', font=FS, fill=(60, 60, 60))
CEN = None
def view(V, x0, y0, w, h, title, sc, hide=HIDE, light=(-0.4, 0.8, 0.45), center=None):
    if title: d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    im, s, c = render(G, T, V, W=w, H=h, scale=sc, hide=hide, bg=BG + (0,), light=light, center=center)
    rgb = ImageEnhance.Brightness(im.convert('RGB')).enhance(1.45); al = im.split()[3]
    img.paste(rgb, (x0, y0 + 40), al)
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

GRIP = (2.8, A(-7.5)); MAGB = (2.5, A(-12.1))
# ① 오른쪽 면
P = view(V_right(), 30, 110, 920, 800, '① 오른쪽 면 (총구 → 오른쪽)', sc=72)
dim(P, (0.6, A(-12.7)), (19.42, A(-12.7)), '전체 18.8 cm (슬라이드 18.6)', 30)
dim(P, (19.8, A(1.61)), (19.8, A(-12.36)), '높이 14.0 (탄창 포함)', 20, horiz=False)
lab(P, (8.9, A(1.0), -1.0), '탄피 배출구 (약실 덮개 보임)', 330, 150)
lab(P, (18.3, A(1.61), 0), '가늠쇠 (흰 점)', 700, 150)
lab(P, (1.85, A(1.61), 0), '가늠자 (흰 U)', 50, 150)
lab(P, (3.3, A(0.2), -1.27), '뒤 미끄럼 홈 7줄 (톱니)', 50, 400)
lab(P, (6.2, A(0.88), -1.3), '추출기', 280, 200)
lab(P, (19.1, A(-0.4), -1.27), '총구 0.12 나옴 · 앞 아래 비스듬', 600, 240)
lab(P, (15.4, A(-2.55), -0.8), '아래 레일 (홈 1) · 덮개 옆 홈 2줄', 600, 470)
lab(P, (8.8, A(-4.0), -0.2), '방아쇠 (안전 날)', 600, 560)
lab(P, (10.9, A(-1.8), -1.25), '분해 레버 (줄무늬)', 690, 410)
lab(P, (0.65, A(-1.4), -1.0), '손등받이 꼬리 → 뒤손잡이 오목', 40, 470)
lab(P, (GRIP[0], GRIP[1], -1.42), '손잡이 (앞 19° · 손가락 볼록 3 · 바닥 수평)', 330, 700)
lab(P, (7.2, A(-5.8), -1.2), '방아쇠울 → 앞손잡이 이음', 560, 640)
lab(P, (2.5, A(-12.1), -1.0), '19발 탄창 바닥판 (수평 · 앞 턱)', 60, 840)
# ② 왼쪽 면 (빛을 왼쪽에서)
P = view(V_left(), 950, 110, 920, 800, '② 왼쪽 면', sc=72, light=(0.4, 0.8, 0.45))
lab(P, (2.38, A(-0.07), 1.4), '조정간 원판 + 레버 (위앞 = 단발 점 1 · 아래앞 = 연발 점 2)', 1220, 200)
lab(P, (4.75, A(0.2), 1.27), '왼쪽 미끄럼 홈 4줄 (가운데는 조정간 판)', 1440, 420)
lab(P, (6.4, A(-1.2), 1.3), '노리쇠 멈치', 1250, 470)
lab(P, (6.95, A(-4.7), 1.45), '탄창 멈치 단추', 1240, 600)
lab(P, (10.9, A(-1.8), 1.25), '분해 레버 (양쪽)', 980, 400)
# ③ 윗면 · ④ 총구 쪽
P = view(V_top(), 30, 960, 1300, 280, '③ 윗면 (총구 → 오른쪽, 위 = 총의 왼쪽)', sc=60)
lab(P, (16.2, A(1.25), 0), '18C 보정 창 (총열 포트 4 보임)', 980, 1010)
lab(P, (8.9, A(1.25), -0.8), '배출구 (오른쪽)', 560, 1010)
dim(P, (13.0, A(1.25), -1.27), (13.0, A(1.25), 1.27), '슬라이드 너비 2.54', 230, horiz=False)
P = view(V_front(), 1380, 960, 490, 640, '④ 총구 쪽', sc=40)
dim(P, (0.0, A(-8.0), -1.42), (0.0, A(-8.0), 1.42), '손잡이 너비 2.84', 40)
# ⑤ 입체 · ⑥ 탄창 4종
P = view(V_persp(-35, 20), 30, 1290, 560, 520, '⑤ 입체', sc=None)
P = view(V_persp(140, 22), 600, 1290, 400, 520, '⑥ 뒤 비스듬', sc=None)
d.text((1020, 1620), '⑦ 탄창 4종 (재장전 때 바꿔 낌)', font=FL, fill=(30, 30, 30))
for k, (nm, t) in enumerate((('mag_standard', '19발 (기본)'), ('mag_extended_1', '24발'), ('mag_extended_2', '31발'), ('mag_extended_3', '33발'))):
    hd = tuple(h for h in HIDE if h != nm) + (() if nm == 'mag_standard' else ('mag_standard',))
    x0 = 1020 + k * 215
    view(V_right(), x0, 1630, 210, 300, '', sc=19, hide=hd, center=g(9.0, A(-6.0)))
    d.text((x0 + 70, 1965), t, font=F, fill=(30, 30, 30))
y = H - 62
d.text((40, y), '실물 사진 윤곽을 픽셀로 따서 그대로 옮김. 다른 점: 상표 · 글자(GLOCK · 18C · AUSTRIA · 9x19) · 손잡이 로고 없음 · 슬라이드는 새것 검정 · 큐브라 곡면은 계단.', font=FS, fill=(40, 40, 40))
d.text((40, y + 28), '숨김 부품 (①~⑥ 에 없음): 확장 탄창 24 · 31 · 33발 (mag_extended_1~3, ⑦), 재장전용 새 탄창 (additional_magazine).', font=FS, fill=(40, 40, 40))
img.save(OUT); print(OUT)

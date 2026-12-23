"""철관 카빈 PK-9 2차 3면도 — 새 모델(pk9v2.py)을 그대로 정사영으로 그림 + 1차와 비교."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, tris, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 28); FT = ImageFont.truetype(FB, 38); FS = ImageFont.truetype(FP[0], 19)
G = '/tmp/pk9v2/pk9_geo.json'; T = '/tmp/pk9v2/pk9_geo_tex.png'; OUT = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/철관카빈_2차_3면도.png'
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G1 = f'{A}/geo_models/gun/pk9_geo.json'; T1 = f'{A}/textures/gun/uv/pk9.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand', 'bolt'); BG = (232, 228, 216)
S, Z0, Y0, YB = 0.47, 24.25, 10.75, 13.0
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
W, H = 1900, 2060
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 20), '잠식 총기 3면도 (2차 · 처음부터 새로) — 철관 카빈 PK-9 (9mm 20발)', font=FT, fill=(25, 25, 25))
d.text((40, 74), '잠식 오리지널 — 기획표(잠식_총기_기획표_01_철관카빈.md, 2차)만 보고 다시 설계 · 전체 약 70cm (개머리 접으면 약 51cm) · 큐브 385', font=FS, fill=(60, 60, 60))
SC = 36.0
def view(V, x0, y0, w, h, title, sc=SC, geo=G, tex=T):
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    im, s, c = render(geo, tex, V, W=w, H=h, scale=sc, hide=HIDE, bg=BG + (255,))
    img.paste(im, (x0, y0 + 42), im)
    def P(p):
        q = (np.asarray(p, float) @ V.T - c) * s
        return (x0 + w / 2 + q[0], y0 + 42 + h / 2 - q[1])
    return P
def lab(P, pcm, text, tx, ty):
    X, Y = P(g(*pcm)); bx = d.textbbox((0, 0), text, font=F); w = bx[2] - bx[0]
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
P = view(V_right(), 30, 110, 1840, 420, '① 오른쪽 면')
lab(P, (1.4, 15.8, -1.3), '자전거 손잡이 고무 어깨받침 (둥근 · 홈)', 60, 130)
lab(P, (12.0, 14.5, 0), '철사 두 줄 접이 개머리 (아래 줄 꺾임 + 버팀 용접)', 250, 470)
lab(P, (19.9, 13.0, -2.2), '둥근 나사 마개 + 접이 축', 520, 130)
lab(P, (24.0, 17.6, -1.0), '구멍 뚫은 철판 가늠자', 720, 130)
lab(P, (33.0, 13.5, -2.1), '장전손잡이 홈', 760, 480)
lab(P, (36.2, 7.0, -0.3), '굽힌 철판 방아쇠울', 980, 520)
lab(P, (39.6, 13.5, -3.5), '볼트 머리 + 철사 고리 장전손잡이', 950, 130)
lab(P, (43.1, 13.2, -2.1), '탄피 배출구', 1180, 480)
lab(P, (45.6, 15.0, -2.0), '노랑·검정 경고 테이프', 1260, 130)
lab(P, (55.0, 14.3, -1.5), '큰 구멍 방열 덮개 Ø3cm', 1460, 480)
lab(P, (60.1, 16.9, 0), '볼트 가늠쇠', 1560, 130)
lab(P, (68.2, 13.0, -1.0), '총구 육각 너트', 1700, 480)
lab(P, (30.6, 5.0, -1.3), '각목 손잡이 + 절연 테이프 (15° 누움)', 470, 520)
P = view(V_left(), 30, 600, 1840, 380, '② 왼쪽 면')
lab(P, (28.0, 14.2, 2.0), '손으로 긁은 "09"', 1240, 620)
lab(P, (38.8, 13.0, 16.2), '20발 탄창 (왼쪽으로 꽂음, 1차 30발보다 짧음)', 760, 940)
lab(P, (36.4, 15.2, 2.1), '덧댄 철판 + 리벳', 980, 620)
P = view(V_top(), 30, 1030, 1240, 400, '③ 위에서 (탄창은 왼쪽)', sc=24)
P = view(V_front(), 1300, 1030, 560, 400, '④ 앞에서', sc=28)
P = view(V_persp(-35, 18), 30, 1480, 900, 420, '⑤ 입체 (2차)', sc=19)
P = view(V_persp(-35, 18), 960, 1480, 900, 420, '⑥ 참고: 1차 (지금 게임 속)', sc=19, geo=G1, tex=T1)
d.text((40, H - 60), '수치: 9mm 20발 (1차 30발) · 그 밖의 성능 · 탄 걸림 · 제작법은 그대로', font=FS, fill=(40, 40, 40))
img.save(OUT); print(OUT)

"""재블린 3차 3면도 — 실제 모델(jav_sbw.py 결과)을 정사영으로 그려 3면도와 모델이 같게. 라벨은 모델 좌표에 붙임."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 30); FT = ImageFont.truetype(FB, 40); FS = ImageFont.truetype(FP[0], 19)
G = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jv3/jav3_base.json'; T = sys.argv[2] if len(sys.argv) > 2 else '/tmp/jv3/jav3_tex.png'
OUT = sys.argv[3] if len(sys.argv) > 3 else '/mnt/user-data/outputs/재블린_3면도_3차.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand')
BG = (232, 228, 216)
W, H = 1900, 2330
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 20), '잠식 총기 3면도 (3차) — FGM-148 재블린', font=FT, fill=(25, 25, 25))
d.text((40, 76), 'Superb Warfare 재블린(GPL-3.0, Atsuishio · Roki27 · Light_Quanta 외)의 모델을 바탕으로 고침 — 전체는 같고 아주 조금만 다름 (아래 ⑤)', font=FS, fill=(60, 60, 60))
SC = 16.0
def view(V, x0, y0, w, h, title):
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    im, s, c = render(G, T, V, W=w, H=h, scale=SC, hide=HIDE, bg=BG + (255,))
    img.paste(im, (x0, y0 + 44), im)
    def P(p):
        q = (np.asarray(p, float) @ V.T - c) * s
        return (x0 + w / 2 + q[0], y0 + 44 + h / 2 - q[1])
    return P
def lab(P, p, text, tx, ty):
    X, Y = P(p)
    bb = d.textbbox((0, 0), text, font=F); w = bb[2] - bb[0]
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
# 모델 좌표 (TaCZ: −z 앞, +x 왼쪽)
FCAP = (-5.97, 15.4, -19.3); FRING = (-13.3, 15.0, -15.7); RBUMP = (-13.0, 3.2, 35.0); BAND = (-10.2, 11.24, -0.03); GOLDB = (-10.2, 4.5, 29.2)
UH = (-7.74, 1.8, 18.8); LOOP_F = (-5.97, 19.24, -11.33); LOOP_R = (-5.97, 9.99, 30.44); CLU = (12.38, 6.0, -0.74); LENS = (0.3, 6.1, -6.6)
EYE = (2.95, 10.0, 2.2); GRIP_L = (11.7, 1.5, -3.0); GRIP_R = (-10.6, 1.5, -3.0); STRIPE = (12.38, 10.25, -0.74); HOOD = (6.0, 13.2, -1.0)
P = view(V_right(), 30, 120, 1500, 470, '① 오른쪽 면')
lab(P, LOOP_F, '멜빵 고리', 1160, 150); lab(P, FRING, '앞 완충 덮개 — 통째로 벗겨야 발사 (잠식)', 1180, 260)
lab(P, RBUMP, '뒤 완충 덮개 (쏘면 날아감)', 60, 560); lab(P, GOLDB, '금빛 띠 (색을 아주 조금 바꿈)', 360, 590); lab(P, UH, 'U자 운반 손잡이', 700, 600)
lab(P, BAND, '밝은 마디 띠', 520, 170); lab(P, GRIP_R, '손잡이 (오른쪽 · 방아쇠)', 1150, 560)
P = view(V_left(), 30, 640, 1500, 470, '② 왼쪽 면 (조준 장치 쪽)')
lab(P, CLU, '조준 장치 CLU', 520, 1090); lab(P, EYE, '눈가리개 (뒤)', 1010, 700); lab(P, GRIP_L, '손잡이 (왼쪽)', 760, 1090); lab(P, STRIPE, '조준 장치 띠 (색을 아주 조금 바꿈)', 120, 700); lab(P, LOOP_R, '멜빵 고리', 1250, 700)
P = view(V_top(), 30, 1160, 1500, 470, '③ 위에서 (앞 → 오른쪽)')
lab(P, HOOD, '조준 장치 위 (열린 후드)', 980, 1200); lab(P, (-6.5, 14.0, 10.0), '발사관 (8각 · 13° 앞 들림)', 380, 1600)
P = view(V_front(), 30, 1680, 640, 470, '④ 앞에서')
lab(P, LENS, '열상 렌즈', 540, 2120); lab(P, FCAP, '앞 완충 덮개 + 당김 손잡이', 60, 2120)
im, _, _ = render(G, T, V_persp(-35, 18), W=700, H=440, hide=HIDE, bg=BG + (255,))
d.text((720, 1680), '입체', font=FL, fill=(30, 30, 30)); img.paste(im, (700, 1730), im)
X0, Y0 = 1420, 1700
d.text((X0, Y0), '⑤ SBW 원본과 다른 점', font=FL, fill=(30, 30, 30))
for i, t in enumerate(['· 앞 완충 덮개를 떼어 냄 + 당김 손잡이 (덮개 규칙)', '· 미사일 머리 (덮개를 벗기면 보임)', '· 뒤 완충 덮개를 따로 떼어 냄 (쏘면 날아감)',
                       '· 노란 띠 · 조준 장치 띠: 조금 더 깊은 금빛', '· 크기 ×4/3 (TaCZ 총 크기에 맞춤)', '· 그 밖의 모양 · 비율 · 13° 기울기는 같음']):
    d.text((X0, Y0 + 48 + i * 34), t, font=FS, fill=(50, 50, 50))
img.save(OUT); print(OUT)

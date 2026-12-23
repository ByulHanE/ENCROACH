"""사제 파이프 샷건 3면도 (3단계) — 실제 변환 모델(ps_sbw.py 결과)을 정사영으로 그림. 라벨은 뼈 위치에 붙임."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, tris, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 28); FT = ImageFont.truetype(FB, 38); FS = ImageFont.truetype(FP[0], 19)
G = '/tmp/ps/ps_geo.json'; T = '/tmp/ps/ps_tex.png'; OUT = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/사제샷건_3면도.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand'); BG = (232, 228, 216)
Q, _ = tris(G, T, hide=HIDE)
def bb(n): P = np.concatenate([q[0] for q in Q if q[4] == n]); return P.min(0), P.max(0)
def at(n, fx=0.5, fy=0.5, fz=0.5, side=None):
    lo, hi = bb(n); p = lo + (hi - lo) * np.array([fx, fy, fz])
    if side == 'R': p[0] = lo[0]
    if side == 'L': p[0] = hi[0]
    if side == 'U': p[1] = hi[1]
    return p
W, H = 1900, 1900
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 20), '잠식 총기 3면도 — 사제 파이프 샷건 (12게이지 2발)', font=FT, fill=(25, 25, 25))
d.text((40, 74), 'Superb Warfare 수제 산탄총 (GPL-3.0, Atsuishio · Roki27 · Light_Quanta 외) 모델을 바탕으로 고침 — 전체는 같고 아주 조금만 다름 (⑥)', font=FS, fill=(60, 60, 60))
SC = 62.0
def view(V, x0, y0, w, h, title, pose=None, sc=SC):
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    im, s, c = render(G, T, V, W=w, H=h, scale=sc, hide=HIDE, pose=pose, bg=BG + (255,))
    img.paste(im, (x0, y0 + 42), im)
    def P(p):
        q = (np.asarray(p, float) @ V.T - c) * s
        return (x0 + w / 2 + q[0], y0 + 42 + h / 2 - q[1])
    return P
def lab(P, p, text, tx, ty):
    X, Y = P(p); bx = d.textbbox((0, 0), text, font=F); w = bx[2] - bx[0]
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
P = view(V_right(), 30, 110, 1200, 560, '① 오른쪽 면')
lab(P, at('s_gai3', side='R'), '뒤 육각 마개', 120, 160)
lab(P, at('s_group10', 0.5, 1.0, 0.5, 'R'), '관을 판에 감은 테이프 (조금 회색)', 300, 140)
lab(P, at('yellow_tape', side='R'), '노란 테이프 한 줄 (잠식 추가)', 760, 140)
lab(P, at('rust_rings', side='R'), '총구 녹 띠 (잠식 추가)', 960, 220)
lab(P, (-1.56, 4.35, 2.4), '나무 판 (조금 따뜻한 색)', 820, 560)
lab(P, at('ramrod', 0.5, 0.5, 0.3, 'R'), '꽂을대 — 재장전 때 뽑아 탄을 다짐', 640, 620)
lab(P, at('s_body', 0.5, 0.1, 0.9, 'R'), '권총 손잡이 (오른손)', 120, 600)
P = view(V_top(), 1240, 110, 640, 560, '② 위에서 (관 2개)', sc=40)
P = view(V_left(), 30, 740, 1200, 520, '③ 왼쪽 면')
lab(P, at('s_body', 0.0, 0.85, 0.9, 'L'), '점화 전선 (빨강 · 초록)', 900, 780)
P = view(V_front(), 1240, 740, 640, 520, '④ 앞에서 (12게이지 총구 2개)', sc=60)
P = view(V_persp(-40, 18), 30, 1320, 1000, 460, '⑤ 입체', sc=44)
X0, Y0 = 1080, 1340
d.text((X0, Y0), '⑥ SBW 원본과 다른 점', font=FL, fill=(30, 30, 30))
for i, t in enumerate(['· 총구 끝 녹 띠 2개 (잠식 추가)', '· 관 앞쪽 노란 테이프 한 줄 (잠식 추가)', '· 나무 판 조금 따뜻한 색', '· 테이프 · 관 아주 조금 회색',
                       '· 크기 ×1.2 (약 27cm)', '· 그 밖의 모양 · 비율 같음']):
    d.text((X0, Y0 + 46 + i * 32), t, font=FS, fill=(50, 50, 50))
d.text((40, H - 60), '수치(조금 약하게): 산탄 12알 · 합계 피해 40(가까이) → 28 → 14 · 머리 ×1.25 · 2발 · 탄 TaCZ 12게이지 · 24발 쏘면 망가짐 · 제작법 있음', font=FS, fill=(40, 40, 40))
img.save(OUT); print(OUT)

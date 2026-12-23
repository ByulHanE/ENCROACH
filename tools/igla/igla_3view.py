"""이글라 3면도 (3단계) — 실제 변환 모델(m79_sbw.py 결과)을 정사영으로 그림. 라벨은 뼈 위치에 붙임."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, tris, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 28); FT = ImageFont.truetype(FB, 38); FS = ImageFont.truetype(FP[0], 19)
G = '/tmp/igla/igla_geo.json'; T = '/tmp/igla/igla_tex.png'; OUT = '/mnt/user-data/outputs/이글라_3면도.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand'); BG = (232, 228, 216)
Q, _ = tris(G, T, hide=HIDE)
def bb(n): P = np.concatenate([q[0] for q in Q if q[4] == n]); return P.min(0), P.max(0)
def at(n, fx=0.5, fy=0.5, fz=0.5, side=None):
    lo, hi = bb(n); p = lo + (hi - lo) * np.array([fx, fy, fz])
    if side == 'R': p[0] = lo[0]
    if side == 'L': p[0] = hi[0]
    if side == 'U': p[1] = hi[1]
    return p
W, H = 1900, 1960
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 20), '잠식 총기 3면도 — 9K38 이글라 (휴대용 대공 미사일)', font=FT, fill=(25, 25, 25))
d.text((40, 74), 'Superb Warfare 이글라 (GPL-3.0, Atsuishio · Roki27 · Light_Quanta 외) 모델을 바탕으로 고침 — 전체는 같고 아주 조금만 다름 (⑥)', font=FS, fill=(60, 60, 60))
SC = 15.0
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
P = view(V_right(), 30, 110, 1500, 380, '① 오른쪽 면 (앞 = 오른쪽)')
lab(P, at('s_octagon14', 0.5, 0.5, 0.75, 'R'), '발사관 (재장전 때 통째로 바꿈)', 260, 170)
lab(P, at('sling_ring', side='R'), '멜빵 고리 (잠식 추가)', 160, 450)
lab(P, at('s_bone21', 0.5, 0.4, 0.75, 'R'), '그립스톡 (오른손 · 방아쇠)', 560, 460)
lab(P, at('s_head', 0.5, 0.5, 0.5, 'R'), 'BCU 전지 · 냉각 장치 (흰 띠 — 잠식)', 1080, 460)
lab(P, at('s_octagon9', 0.5, 0.9, 0.5, 'R'), '관 앞 (속에 미사일 머리)', 1180, 130)
lab(P, at('s_deco', 0.5, 0.9, 0.5) if False else at('s_octagon2', 0.5, 1.0, 0.5, 'R'), '앞 고리 · 띠', 900, 130)
P = view(V_left(), 30, 540, 1500, 380, '② 왼쪽 면 (조준경 쪽)')
lab(P, at('s_bone27', 0.5, 1.0, 0.95, 'L'), '조준경 (렌즈 호박색 — 잠식)', 700, 560)
P = view(V_top(), 30, 970, 1500, 320, '③ 위에서')
P = view(V_front(), 30, 1340, 520, 420, '④ 앞에서', sc=13)
P = view(V_persp(-35, 18), 580, 1340, 820, 420, '⑤ 입체', sc=12)
X0, Y0 = 1430, 1360
d.text((X0, Y0), '⑥ SBW 원본과 다른 점', font=FL, fill=(30, 30, 30))
for i, t in enumerate(['· 조준경 렌즈 호박색', '· BCU 에 흰 띠', '· 관 속 미사일 머리', '· 관 뒤 아래 멜빵 고리', '· 올리브색 조금 갈색 쪽',
                       '· 크기 ×1.5 (실물 약 1.7m)', '· 그 밖의 모양 · 비율 같음']):
    d.text((X0, Y0 + 46 + i * 32), t, font=FS, fill=(50, 50, 50))
d.text((40, H - 60), '수치(SBW): 직격 260 · 폭발 90 (반경 6, 블록 부숨) · 머리 ×2 · 1발 · 재장전 약 4.4초 · 잠금: 날아다니는 대상만, 조준 유지 1.5초 · 잠겨야만 발사', font=FS, fill=(40, 40, 40))
img.save(OUT); print(OUT)

"""RPK-16 3면도 (12/12) — 잠식 모델(rpk16.py)을 그대로 정사영으로 그림 + 치수 + 라벨. 기획표 잠식_총기_기획표_04_RPK.md"""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_top, V_front, V_persp
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 38); FS = ImageFont.truetype(FP[0], 19)
G = '/tmp/rpk16/rpk16_geo.json'; T = '/tmp/rpk16/rpk16.png'; OUT = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/RPK16_3면도.png'
HIDE = ('camera', 'view', 'positioning', 'additional_magazine', 'lefthand', 'righthand', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'sight_folded')
BG = (232, 228, 216); RED = (165, 25, 25)
S, Z0, Y0, YB = 0.5, 17.0, 9.5, 20.0; AX = 20.0
def g(X, Y, Z=0.0): return np.array([Z * S, Y0 + (Y - YB) * S, Z0 - X * S])
W, H = 2000, 2920
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
nc = sum(len(b.get('cubes', [])) for b in json.load(open(G))['minecraft:geometry'][0]['bones'])
d.text((40, 20), '잠식 원거리 무기 3면도 — RPK-16 경기관총 (몰 보스 \'비다\') · 5차 (조정간 실물 부품 사진대로 · 작은 소염기)', font=FT, fill=(25, 25, 25))
d.text((40, 74), f'사용자 사진을 재서 만든 잠식 모델 (전체 93.0cm · 작은 소염기) · 5.45mm · 긴 총열 · 6L31 60발 4열 탄창 · 기본 조준경 TaCZ OKP-7 (id 로만) · 큐브 {nc} · 강철 = 각진 AK 판, 폴리머 = 둥근 모서리 · 글자 · 상표 없음', font=FS, fill=(60, 60, 60))
SC = 15.5
def view(V, x0, y0, w, h, title, sc=SC, hide=HIDE):
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    im, s, c = render(G, T, V, W=w, H=h, scale=sc, hide=hide, bg=BG + (255,), light=(-0.4, 0.8, 0.45))
    img.paste(im, (x0, y0 + 40), im)
    def P(p):
        q = (np.asarray(p, float) @ V.T - c) * s
        return (x0 + w / 2 + q[0], y0 + 40 + h / 2 - q[1])
    return P
def lab(P, pcm, text, dx, dy):
    X, Y = P(g(*pcm)); tx, ty = X + dx, Y + dy
    bx = d.textbbox((0, 0), text, font=F); w = bx[2] - bx[0]
    if dx < 0: tx -= w
    L, Tt, R, B = tx - 6, ty - 4, tx + w + 6, ty + 24
    ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt) if Y < Tt else ((R if X > R else L), (Tt + B) / 2)
    d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
    d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), text, font=F, fill=(30, 30, 30))
def dim(P, a, b, txt, off):
    pa, pb = P(g(*a)), P(g(*b)); y = max(pa[1], pb[1]) + off
    d.line([(pa[0], y), (pb[0], y)], fill=RED, width=2)
    for x in (pa[0], pb[0]): d.line([(x, y - 8), (x, y + 8)], fill=RED, width=2)
    bx = d.textbbox((0, 0), txt, font=F); d.text(((pa[0] + pb[0]) / 2 - (bx[2] - bx[0]) / 2, y + 6), txt, font=F, fill=RED)
A = lambda dy: AX + dy
# 왼쪽 면 (총구 왼쪽)
P = view(V_left(), 40, 120, 1920, 1000, '왼쪽 면', sc=33)
lab(P, (65.8, A(6.3)), '가늠쇠 (뚫린 고리 머리 · 안쪽 기둥 · 둥근 받침 + 핀)', -60, -170)
lab(P, (77.5, A(-1.2)), '총열 고리', 0, 90)
lab(P, (54.0, A(2.3), 2.08), '사선 숨구멍 2무리', 40, -150)
lab(P, (52.0, A(0.4), 2.1), '위 · 아래 덮개 사이 긴 홈', 60, 160)
lab(P, (25.1, A(5.7)), '뒤 가늠자 (구멍 · 양쪽 귀) — 기본 조준경 TaCZ OKP-7 을 떼면 보임', 40, -190)
lab(P, (35.0, A(0.4), 2.0), '왼쪽 조준경 받침', -60, -130)
lab(P, (21.5, A(2.2)), '덮개 뒤 끝 비스듬히', 40, -130)
lab(P, (10.0, A(0.0)), '개머리 위 몸통 (둥근 단면 · 관을 감쌈)', 40, -110)
lab(P, (9.0, A(-8.4)), '둥근 버팀대 · 발판 · 고무 받침', -60, 160)
lab(P, (23.0, A(-12.0)), '폴리머 손잡이 (사진 선 · 완만한 앞 굴곡)', 60, 170)
lab(P, (29.4, A(-5.6)), '방아쇠 · 방아쇠울', -20, 320)
lab(P, (40.6, A(-15.0)), '6L31 60발 4열 탄창 (위 AK 탄창 폭 → 아래로 부풂 · R42 휨)', 60, 300)
dim(P, (0.0, A(-21.5)), (93.0, A(-21.5)), '전체 93.0 cm (작은 소염기 · 개머리 편 채)', 120)
dim(P, (67.6, A(-2.0)), (88.4, A(-2.0)), '총열 (가늠쇠 앞) 20.8 cm', 130)
# 오른쪽 면 (총구 오른쪽)
P = view(V_right(), 40, 1240, 1920, 720, '오른쪽 면', sc=33)
lab(P, (26.5, A(0.2), -2.0), '조정간 (RPK-16 부품 사진 선 그대로 · 길이 6.85cm · 연발 16° 자세)', -160, -190)
lab(P, (37.65, A(0.32), -3.6), '장전 손잡이', 60, -150)
lab(P, (34.5, A(0.3), -1.8), '탄피 배출구', 80, 200)
lab(P, (19.2, A(-1.0), -1.4), '접이 고리 (오른쪽으로 접힘)', -60, 220)
# 위 · 앞 · 비스듬히
P = view(V_top(), 40, 2010, 1260, 360, '위', sc=22)
view(V_front(), 1320, 2010, 640, 360, '앞 (총구 쪽)', sc=16)
view(V_persp(-32, 16), 40, 2420, 1920, 460, '비스듬히', sc=17)
img.save(OUT)
print('ok', nc)

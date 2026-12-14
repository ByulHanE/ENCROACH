"""LR Tactical 근접무기 3종 — 원작 모델 참고 3면도 (분석용, 원작 복사 금지 표시). 치수는 모델 단위(1 = 1/16 블록 픽셀)."""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_top, V_front, V_persp, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36); FS = ImageFont.truetype(FP[0], 19)
TX = '/tmp/lrt_jar/assets/lrtactical/textures/melee/'
HIDE = ('camera', 'view', 'positioning', 'lefthand', 'righthand', 'left', 'right', 'constraint', 'bone38')
BG = (232, 228, 216)
A = json.load(open('/tmp/lrt/analysis.json'))
# 긴 축이 화면 가로가 되도록 시점
VB_side = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)    # 방망이: 손잡이 끝 왼쪽 → 머리 오른쪽, 위 = +x
VB_top = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 방망이: 90° 돌려 본 면 (위 = +z)
VB_end = np.array([[1, 0, 0], [0, 0, 1], [0, -1, 0]], float)     # 방망이: 손잡이 끝(아래)에서 본 면
def sheet(n, tex, title, sub, views, dims, notes, out, sc):
    G = f'/tmp/lrt/{n}_geo.json'; W, H = 1900, 1500
    img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
    for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
    for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
    d.text((40, 18), title, font=FT, fill=(25, 25, 25)); d.text((40, 66), sub, font=FS, fill=(120, 30, 30))
    Ps = {}
    for key, (V, x0, y0, w, h, lab, s) in views.items():
        d.text((x0, y0), lab, font=FL, fill=(30, 30, 30))
        im, s_, c = render(G, TX + tex, V, W=w, H=h, scale=s, hide=HIDE, bg=BG + (255,))
        img.paste(im, (x0, y0 + 40), im)
        Ps[key] = (lambda V, x0, y0, w, h, s_, c: (lambda p: ((np.asarray(p, float) @ V.T - c) * s_ * np.array([1, -1, 1]) + np.array([x0 + w / 2, y0 + 40 + h / 2, 0]))[:2]))(V, x0, y0, w, h, s_, c)
    for key, a, b, txt, off in dims:     # 치수선: 두 점 사이, off = 화면에서 띄울 거리(px, 세로/가로 자동)
        P = Ps[key]; pa, pb = P(a), P(b)
        horiz = abs(pa[0] - pb[0]) >= abs(pa[1] - pb[1])
        if horiz: pa = (pa[0], pa[1] + off); pb = (pb[0], pa[1])
        else: pa = (pa[0] + off, pa[1]); pb = (pa[0], pb[1])
        d.line([pa, pb], fill=(170, 30, 30), width=2)
        for p in (pa, pb):
            if horiz: d.line([(p[0], p[1] - 9), (p[0], p[1] + 9)], fill=(170, 30, 30), width=2)
            else: d.line([(p[0] - 9, p[1]), (p[0] + 9, p[1])], fill=(170, 30, 30), width=2)
        bx = d.textbbox((0, 0), txt, font=F); tw = bx[2] - bx[0]
        mx, my = (pa[0] + pb[0]) / 2, (pa[1] + pb[1]) / 2
        tx, ty = (mx - tw / 2, my + (8 if off > 0 else -30)) if horiz else (mx + (10 if off > 0 else -tw - 10), my - 12)
        d.rectangle([tx - 4, ty - 2, tx + tw + 4, ty + 24], fill=(250, 248, 240)); d.text((tx, ty), txt, font=F, fill=(150, 20, 20))
    y = H - 30 * len(notes) - 20
    for t in notes: d.text((40, y), t, font=F, fill=(40, 40, 40)); y += 30
    img.save(out); print(out)

SUB = '참고용 원작 분석 — LesRaisins Tactical Equipements 내장 팩 (팩 라이선스 All Rights Reserved) · 모델·텍스처·소리는 복사하지 않고 비율·치수만 참고해 새로 만듦'
OUTD = '/mnt/user-data/outputs/'
# ── 단검 (Dagger) — 긴 축 z, 칼끝 −z
sheet('dagger', 'dagger_uv.png', '근접무기 참고 3면도 ① 단검 (Dagger · lrtactical:dagger)', SUB,
      {'R': (V_right(), 40, 110, 1820, 520, '① 오른쪽 면 (칼끝 → 오른쪽, 날 아래)', 170),
       'T': (V_top(), 40, 690, 1820, 230, '② 윗면 (칼등 쪽에서, 두께)', 170),
       'F': (V_front(), 40, 960, 380, 380, '③ 칼끝 쪽', 120),
       'P': (V_persp(35, 20), 470, 960, 900, 380, '④ 사선', 95)},
      [('R', (0, -1.05, 3.86), (0, -1.05, -5.80), '전체 길이 9.66', 70),
       ('R', (0, 0.92, -0.89), (0, 0.92, -5.80), '날 4.91', -70),
       ('R', (0, 0.92, 3.86), (0, 0.92, -0.14), '손잡이(끝 고리 포함) 4.00', -70),
       ('R', (0, -1.05, -0.4), (0, 0.92, -0.4), '가드 높이 1.97', 0),
       ('T', (0.28, 0, 2.0), (-0.28, 0, 2.0), '손잡이 두께 0.50~0.57', 0),
       ('T', (0.1, 0, -3.0), (-0.1, 0, -3.0), '날 두께 0.20', 0)],
      ['모델 단위: 1 = 1/16 블록 (텍스처 32×32 선언, 실제 128×128 = 4배 해상도) · 뼈 weapon 하나에 큐브 103개 (94개가 회전 큐브) · inflate ±0.001~0.002 로 겹침 깜빡임 방지',
       '날 높이 1.00~1.12 · 칼끝 −4.4 부터 비스듬히 깎임(탄토형 꺾인 끝) · 가드는 아래로 튀어나온 손가락 받침 + 위 작은 턱 · 손잡이 높이 1.25~1.50 (가운데 오목) · 마름모 리벳 2 (z 0.1 · 2.5) · 끝 고리(랜야드 구멍)',
       '색: 손잡이 무광 검정 #383838 (54%) · 회흑 #585858 · 칼날 흑청 #282838 / #484858 · 날 세움 은색 #a8a8b8 (가장자리 얇은 띠)'], OUTD + '근접_참고3면도_단검.png', 170)

# ── 카람빗 (Karambit) — 긴 축 z (고리 +z, 칼끝 −z 위로 휨)
sheet('karambit', 'karambit_uv.png', '근접무기 참고 3면도 ② 카람빗 (Karambit · lrtactical:karambit)', SUB,
      {'R': (V_right(), 40, 110, 1820, 820, '① 오른쪽 면 (고리 왼쪽 · 칼끝 오른쪽 위)', 118),
       'T': (V_top(), 40, 960, 1100, 200, '② 윗면 (두께)', 110),
       'F': (V_front(), 1180, 960, 300, 380, '③ 칼끝 쪽', 60),
       'P': (V_persp(35, 20), 1500, 960, 380, 380, '④ 사선', 42)},
      [('R', (0, 8.66, 5.35), (0, 8.66, -2.46), '전체 길이 7.81', 40),
       ('R', (0, 8.66, -2.6), (0, 14.63, -2.6), '전체 높이 5.98', 70),
       ('R', (0, 10.75, 4.73), (0, 10.75, 3.29), '고리 바깥 1.44 (구멍 1.06)', -40),
       ('R', (0, 10.6, 3.3), (0, 10.6, 0.45), '손잡이 2.85 (손가락 홈 3)', -40),
       ('T', (0.25, 0, 2.0), (-0.25, 0, 2.0), '손잡이 0.50', 0)],
      ['모델 단위: 1 = 1/16 블록 · 텍스처 128×128 선언, 실제 512×512 (4배) · 뼈 weapon(큐브 196, z −180° 회전) + bone2(큐브 14, z 90°) · 210개 중 208개 회전 큐브 (곡선을 잘게 꺾어 만듦)',
       '고리: 바깥 지름 약 1.44 × 1.56, 구멍 약 1.06 — 12각 링 + 아래 뾰족한 돌기 · 손잡이 위쪽에 손가락 홈 3개(턱 4개) · 손잡이 아래 바둑판 미끄럼 방지 무늬 · 가드(턱) 높이 약 1.2',
       '날: 가드에서 칼끝까지 직선거리 약 4.8, 위로 크게 휜 발톱 모양 · 두께 0.30 → 끝 0.05 · 색 무광 짙은 회색 #484848 (52%) · 흑청 #282838 · 날 면 밝은 회색 #888888 · 끝 은색 #b8b8c8'], OUTD + '근접_참고3면도_카람빗.png', 140)

# ── 야구 방망이 (Baseball Bat) — 긴 축 y (손잡이 끝 아래), 단면 정육각형
sheet('baseball_bat', 'baseball_bat_uv.png', '근접무기 참고 3면도 ③ 야구 방망이 (Baseball Bat · lrtactical:baseball_bat)', SUB,
      {'R': (VB_side, 40, 110, 1820, 300, '① 옆면 (손잡이 끝 왼쪽 → 머리 오른쪽)', 52),
       'T': (VB_top, 40, 470, 1820, 300, '② 90° 돌려 본 면', 52),
       'F': (VB_end, 40, 840, 380, 380, '③ 손잡이 끝(아래)에서', 120),
       'P': (rx_(25) @ ry_(-30) @ VB_side, 470, 840, 1380, 420, '④ 사선', 40)},
      [('R', (1.0, 2.72, 0), (1.0, 33.72, 0), '전체 길이 31.0', -60),
       ('R', (-1.0, 3.97, 0), (-1.0, 11.0, 0), '손잡이(테이프) 약 7', 55),
       ('R', (-1.0, 11.97, 0), (-1.0, 23.47, 0), '가늘어지는 목 11.5', 55),
       ('R', (-1.0, 23.47, 0), (-1.0, 33.72, 0), '굵은 머리 10.25', 55),
       ('F', (-1.0, 0, 0), (1.0, 0, 0), '머리 꼭짓점 2.00', 70)],
      ['모델 단위: 1 = 1/16 블록 · 텍스처 32×32 선언, 실제 64×64 (2배) + 반사 맵 baseball_bat_uv_s (초록 = 금속 반짝, 검붉음 = 테이프) · 뼈 weapon 큐브 45개 (42개 회전) · 단면 정육각형 (꼭짓점 폭 2.00 · 면 사이 1.73)',
       '손잡이 끝 노브 길이 약 1.1 · 폭 1.73 → 손잡이 폭 1.25 (y 3.8~12, 검은 테이프 감음 약 y 3.7~10.7) → y 12~23.5 서서히 굵어짐 → 머리 폭 2.00 (y 23.5~33.2) → 끝 0.5 비스듬히 깎음',
       '색: 알루미늄 회청 #687878 · 밝은 은색 #c8c8d8 (빛 받는 면) · 회색 #a8a8a8 · 테이프 검정 #282828~#383838 (감은 줄무늬) · 노브 회청'], OUTD + '근접_참고3면도_야구방망이.png', 52)

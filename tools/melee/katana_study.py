"""카타나 — 1~2단계 참고 · 연구 그림. 실물 비율(일반적인 타치/우치가타나 치수) · 부위 이름 · 낡은 정도 선택지 · 동작안 · 수치안.
1단위 ≈ 2.7cm (각목 30단위 = 81cm 기준). 글자 · 상표 없음. 모델 아님 — 비율 스케치."""
import glob, math
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FS = ImageFont.truetype(FP[0], 16); FL = ImageFont.truetype(FB, 24); FT = ImageFont.truetype(FB, 32)
W, H = 1800, 1620; BG = (232, 228, 216)
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 16), '카타나 연구 (1~2단계) — 실물 비율 · 부위 · 낡은 정도 · 동작 · 수치', font=FT, fill=(25, 25, 25))
d.text((40, 58), '잠식 자체 모델 · 동작 · 소리 (LR Tactical 근접무기 형식). 1단위 ≈ 2.7cm. 글자 · 문양 · 상표 없음. 아래 실물 치수는 일반적인 일본도 평균값', font=FS, fill=(120, 30, 30))

S = 40; X0 = 70; YC = 260
def P(x, y): return (X0 + x * S, YC - y * S)
def dim(x0, x1, y, t, col=(170, 30, 30)):
    a, b = X0 + x0 * S, X0 + x1 * S; d.line([(a, y), (b, y)], fill=col, width=2)
    for x in (a, b): d.line([(x, y - 7), (x, y + 7)], fill=col, width=2)
    bx = d.textbbox((0, 0), t, font=FS); tw = bx[2] - bx[0]
    d.rectangle([(a + b) / 2 - tw / 2 - 4, y + 6, (a + b) / 2 + tw / 2 + 4, y + 28], fill=(250, 248, 240)); d.text(((a + b) / 2 - tw / 2, y + 7), t, font=FS, fill=col)
def lab(x, y, tx, ty, t):
    d.line([P(x, y), (tx, ty)], fill=(60, 60, 60), width=1); d.text((tx - 4, ty - 20 if ty < YC else ty + 2), t, font=FS, fill=(30, 30, 30))

# ── 옆모습 (실물 비율)
d.text((40, 100), 'A. 옆모습 (실물 비율, 날 아래)', font=FL, fill=(30, 30, 30))
TS, TB = 9.3, 9.6                     # 손잡이 끝, 코등이 끝
BL = 26.0; SORI = 0.62                 # 날 길이 70cm, 휨 1.7cm
def curve(t): return SORI * 4 * t * (1 - t) * 0.6 + SORI * t * t * 0.9        # 등선 높이 (위로 휨)
# 손잡이 (상어가죽 흰 바탕 + 검은 끈 마름모)
d.rectangle([*P(0.25, 0.62), *P(TS, -0.62)], fill=(226, 222, 208), outline=(40, 30, 20), width=2)
for i in range(11):
    x = 0.5 + i * 0.8
    d.polygon([P(x, 0.62), P(x + 0.4, 0), P(x, -0.62), P(x + 0.8, -0.62), P(x + 0.4, 0), P(x + 0.8, 0.62)], fill=(36, 32, 34))
d.rectangle([*P(0, 0.66), *P(0.3, -0.66)], fill=(70, 62, 50), outline=(40, 30, 20))         # 손잡이 끝 쇠(카시라)
d.rectangle([*P(TS - 0.35, 0.66), *P(TS, -0.66)], fill=(70, 62, 50), outline=(40, 30, 20))   # 손잡이 앞 쇠(후치)
d.rectangle([*P(TS, 1.45), *P(TB, -1.45)], fill=(58, 52, 44), outline=(30, 24, 18), width=2) # 코등이 (지름 7.8cm)
d.rectangle([*P(TB, 0.5), *P(TB + 0.9, -0.55)], fill=(176, 140, 70), outline=(60, 44, 20))   # 칼 밑 쇠(하바키, 황동)
# 날
N = 40; top = []; bot = []
for i in range(N + 1):
    t = i / N; x = TB + t * BL; yb = curve(t)
    w = 0.95 - 0.25 * t                                   # 날 폭 3.2 → 2.2cm
    top.append((x, yb + 0.45)); bot.append((x, yb + 0.45 - w))
kis = [(TB + BL + 0.9, curve(1) + 0.05)]
d.polygon([P(*p) for p in top + kis + bot[::-1]], fill=(198, 204, 210), outline=(70, 74, 80))
ham = [(x, y_ + 0.32 + 0.06 * math.sin(i * 1.7)) for i, (x, y_) in enumerate(bot)]
d.line([P(*p) for p in ham], fill=(240, 242, 244), width=3)                                   # 하몬 (날끝 쪽 밝은 물결)
d.line([P(x, y_ - 0.12) for x, y_ in top[2:]], fill=(150, 156, 164), width=2)                  # 등 쪽 홈 줄(시노기)
d.line([P(TB + BL - 1.6, curve(0.94) + 0.45), P(TB + BL - 1.5, curve(0.94) - 0.3)], fill=(120, 126, 134), width=2)   # 요코테
dim(0, TB + BL + 0.9, YC + 70, '약 36.5단위 (≈ 99cm)')
dim(0, TS, YC + 110, '손잡이 9.3 (25cm)'); dim(TB, TB + BL + 0.9, YC + 110, '날 26.9 (≈ 72cm), 휨 약 0.6 (1.7cm)')
for x, y, tx, ty, t in [(0.15, 0.6, X0 - 10, YC - 110, '손잡이 끝 쇠'), (4.5, 0.6, X0 + 120, YC - 110, '손잡이: 흰 바탕 + 검은 끈 마름모'),
                         (TS + 0.15, 1.4, X0 + 360, YC - 110, '코등이(둥근 쇠판)'), (TB + 0.4, 0.5, X0 + 470, YC - 70, '칼 밑 쇠(황동)'),
                         (TB + 13, curve(0.5) + 0.4, X0 + 900, YC - 110, '칼등 · 홈 줄'), (TB + 12, curve(0.46) - 0.2, X0 + 830, YC + 150, '날끝 쪽 밝은 물결(담금질 무늬)'),
                         (TB + BL + 0.5, curve(1), X0 + 1380, YC - 60, '칼끝')]:
    lab(x, y, tx, ty, t)
d.ellipse([P(2, 0)[0] - 9, YC - 9, P(2, 0)[0] + 9, YC + 9], outline=(30, 90, 200), width=4)
d.ellipse([P(7.6, 0)[0] - 9, YC - 9, P(7.6, 0)[0] + 9, YC + 9], outline=(30, 90, 200), width=4)
d.text((P(2, 0)[0] - 40, YC + 150), '왼손(끝)', font=FS, fill=(30, 70, 170)); d.text((P(7.6, 0)[0] - 50, YC + 150), '오른손(코등이 밑)', font=FS, fill=(30, 70, 170))

# 단면
d.text((40, 440), 'B. 단면 · 크기 비교', font=FL, fill=(30, 30, 30))
cx, cy, k = 160, 540, 40
d.polygon([(cx, cy - 1.2 * k), (cx + 0.18 * k, cy - 0.9 * k), (cx + 0.28 * k, cy - 0.1 * k), (cx, cy + 1.2 * k), (cx - 0.28 * k, cy - 0.1 * k), (cx - 0.18 * k, cy - 0.9 * k)], fill=(198, 204, 210), outline=(60, 64, 70))
d.text((cx - 80, cy + 60), '날 단면 (폭 3cm · 두께 0.7cm)', font=FS, fill=(30, 30, 30))
d.ellipse([cx + 160 - 0.7 * k, cy - 0.55 * k, cx + 160 + 0.7 * k, cy + 0.55 * k], fill=(36, 32, 34), outline=(20, 20, 20))
d.text((cx + 100, cy + 84), '손잡이 (타원 3.3×2.6cm)', font=FS, fill=(30, 30, 30))
d.ellipse([cx + 340 - 1.45 * k, cy - 1.45 * k, cx + 340 + 1.45 * k, cy + 1.45 * k], fill=(58, 52, 44), outline=(20, 20, 20), width=2)
d.ellipse([cx + 340 - 0.3 * k, cy - 0.6 * k, cx + 340 + 0.3 * k, cy + 0.6 * k], fill=(232, 228, 216))
d.text((cx + 280, cy + 68), '코등이 (지름 7.8cm)', font=FS, fill=(30, 30, 30))
# 크기 비교 막대
bx0, by = 620, 500; s2 = 18
for i, (n, L, c) in enumerate([('카타나', 36.5, (198, 204, 210)), ('소방도끼', 34.2, (176, 34, 38)), ('각목', 30, (196, 150, 98)), ]):
    d.rectangle([bx0, by + i * 26, bx0 + L * s2, by + i * 26 + 16], fill=c, outline=(40, 30, 20)); d.text((bx0 + L * s2 + 10, by + i * 26 - 3), f'{n} {L}단위', font=FS, fill=(30, 30, 30))

# ── C. 낡은 정도 선택지
d.text((40, 680), 'C. 낡은 정도 — 선택지 (사용자 결정: 근접 6종은 소방도끼 빼고 낡고 쓰던 느낌)', font=FL, fill=(30, 30, 30))
opts = [('가', '오래 쓴 진검', '날 이 빠짐 2~3곳 · 얼룩 녹 · 하몬 흐려짐\n끈이 해져 군데군데 풀림 · 코등이 녹',
         [(0.3, 'chip'), (0.6, 'chip'), (0.45, 'rust')], (36, 32, 34), None),
        ('나', '장식용 복제품을 꺼내 씀', '번쩍이는 스테인리스 · 무딘 날 · 하몬 없음\n끈 대신 검은 전기 테이프 감음 · 코등이 얇음',
         [(0.5, 'scratch')], (30, 30, 30), 'tape'),
        ('다', '사제 칼(쇠판 갈아 만듦)', '곧은 쇠판 · 거친 숫돌 자국 · 녹 많음\n파이프 손잡이 + 천 감음 · 코등이 대신 와셔',
         [(0.3, 'rust'), (0.7, 'rust')], (110, 90, 70), 'pipe')]
for j, (k_, name, desc, marks, hc, kind) in enumerate(opts):
    ox, oy = 40 + j * 590, 725
    d.rectangle([ox, oy, ox + 570, oy + 250], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    sx, sy, sc = ox + 30, oy + 110, 14
    straight = kind == 'pipe'
    pts_t = []; pts_b = []
    for i in range(21):
        t = i / 20; x = sx + (11 + t * 24) * sc; yb = 0 if straight else curve(t) * sc
        pts_t.append((x, sy - yb - 0.45 * sc)); pts_b.append((x, sy - yb + (0.5 - 0.1 * t) * sc))
    bc = (150, 120, 96) if kind == 'pipe' else ((214, 220, 226) if kind == 'tape' else (186, 190, 194))
    d.polygon(pts_t + [(sx + 36 * sc, sy - (0 if straight else curve(1) * sc))] + pts_b[::-1], fill=bc, outline=(70, 70, 70))
    for t, m in marks:
        x, y_ = pts_b[int(t * 20)]
        if m == 'chip': d.polygon([(x - 6, y_), (x, y_ - 7), (x + 6, y_)], fill=(244, 241, 232))
        elif m == 'rust': d.ellipse([x - 22, y_ - 14, x + 18, y_ - 2], fill=(150, 86, 44))
        else: d.line([(x - 40, y_ - 6), (x + 30, y_ - 10)], fill=(140, 146, 152), width=2)
    if kind == 'pipe':
        d.rectangle([sx, sy - 0.55 * sc, sx + 9.5 * sc, sy + 0.55 * sc], fill=(120, 124, 128), outline=(40, 40, 40))
        for i in range(5): d.rectangle([sx + (1 + i * 1.5) * sc, sy - 0.62 * sc, sx + (1.9 + i * 1.5) * sc, sy + 0.62 * sc], fill=(120, 100, 70))
        d.ellipse([sx + 9.6 * sc, sy - 0.9 * sc, sx + 10.4 * sc, sy + 0.9 * sc], fill=(150, 150, 150), outline=(40, 40, 40))
    else:
        d.rectangle([sx, sy - 0.6 * sc, sx + 9.3 * sc, sy + 0.6 * sc], fill=(28, 28, 30) if kind == 'tape' else (226, 222, 208), outline=(30, 30, 30))
        if kind != 'tape':
            for i in range(11):
                x = sx + (0.4 + i * 0.8) * sc
                d.polygon([(x, sy - 0.6 * sc), (x + 0.4 * sc, sy), (x, sy + 0.6 * sc), (x + 0.8 * sc, sy + 0.6 * sc), (x + 0.4 * sc, sy), (x + 0.8 * sc, sy - 0.6 * sc)], fill=hc)
            d.line([(sx + 3 * sc, sy - 0.6 * sc), (sx + 3.4 * sc, sy - 1.2 * sc)], fill=hc, width=3)    # 풀린 끈
        else:
            for i in range(6): d.line([(sx + (0.5 + i * 1.5) * sc, sy - 0.6 * sc), (sx + (1.1 + i * 1.5) * sc, sy + 0.6 * sc)], fill=(60, 60, 64), width=2)
        d.ellipse([sx + 9.3 * sc, sy - 1.35 * sc, sx + 10.2 * sc, sy + 1.35 * sc], fill=(90, 70, 50) if kind != 'tape' else (60, 60, 64), outline=(30, 30, 30))
    for i, line in enumerate(desc.split('\n')): d.text((ox + 14, oy + 170 + i * 24), line, font=FS, fill=(50, 50, 50))

# ── D. 동작안
d.text((40, 995), 'D. 동작안 (소방도끼 교훈: 화면과 나란히 쓸지 말고 앞으로 · 칼날이 진행 방향)', font=FL, fill=(30, 30, 30))
mv = [('꺼내기 0.9초', '허리 왼쪽 아래에서 뽑아 올리듯 → 두 손 중단 자세(칼끝 화면 가운데 위)'),
      ('왼쪽 클릭 ① 0.65초', '오른쪽 위 → 왼쪽 아래 대각선 베기 (맞음 0.20초 = 4틱), 칼이 앞쪽으로 길게 지나감'),
      ('왼쪽 클릭 ② 0.65초', '왼쪽 아래 → 오른쪽 위 걷어 베기 (①에서 이어짐, 번갈아)'),
      ('오른쪽 클릭 (안 1) 1.3초', '한 걸음 찌르기: 칼날 눕혀 끌어당겼다 정면 찌름 (맞음 0.30초, 광선 4칸 · 1명 관통, 앞으로 0.4 돌진)'),
      ('오른쪽 클릭 (안 2) 1.5초', '머리 위로 들어 정면 크게 내려베기 (맞음 0.55초, 원뿔 3.5칸 40°)'),
      ('살펴보기 3.2초', '칼날을 눈앞에 눕혀 칼등 → 날 쪽 → 칼끝을 빛에 비춰 보고 손목으로 한 번 털기'),
      ('이동', '덧입히기 (달리기: 칼끝 아래로 · 오른쪽으로 비켜 듦)')]
for i, (a, b) in enumerate(mv):
    d.text((60, 1035 + i * 30), a, font=F, fill=(30, 30, 120)); d.text((330, 1037 + i * 30), b, font=FS, fill=(40, 40, 40))

# ── E. 수치안
d.text((40, 1260), 'E. 수치안 (#287 기준: 감염 인간 방어 뒤 왼쪽 4.55~6.07 → 머리 2 · 흉부 4~5방, 오른쪽 ≈ 1.5배)', font=FL, fill=(30, 30, 30))
rows = [('', '카타나(안)', '소방도끼', '각목'), ('공격력 (왼쪽)', '5.8 → 방어 뒤 5.7 · 머리 2 · 흉부 4방', '6.0', '5.5'),
        ('왼쪽 쿨 · 판정', '13틱(0.65초) · 원뿔 3.5칸 110° · delay 4', '20틱 · 90° · delay 8', '16틱 · 100° · delay 7'),
        ('오른쪽', '×1.5 = 8.7 · 26틱 · (안 1) 광선 4칸 관통 1 / (안 2) 원뿔 40°', '9.0 · 38틱', '8.25 · 34틱'),
        ('초당 피해 (왼쪽)', '8.9 (가장 빠른 두 손 무기)', '6.0', '6.9'),
        ('내구도 · 이동 · 격자', '200 · 0% · 1×4', '250 · −6% · 2×4', '120 · −3% · 1×4'),
        ('얻는 법', '전리품만 (MeleeLoot TABLES: 아래 질문)', '창고 6% · 관공서 8%', '제작 (판자 4 · 실 2)')]
cw = [240, 640, 300, 300]; ty0 = 1300
for r, row in enumerate(rows):
    x = 50
    for c, cell in enumerate(row):
        d.rectangle([x, ty0 + r * 38, x + cw[c], ty0 + r * 38 + 38], fill=(250, 248, 240) if r else (210, 204, 188), outline=(150, 140, 120))
        d.text((x + 8, ty0 + r * 38 + 9), cell, font=FS, fill=(30, 30, 30)); x += cw[c]
img.save('/mnt/user-data/outputs/카타나_연구.png'); print('ok')

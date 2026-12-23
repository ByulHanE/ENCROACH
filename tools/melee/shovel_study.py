"""삽 — 1~2단계 참고 · 연구 그림. 실물 비율(일반 둥근 삽 · 각삽 · 야전삽) · 부위 · 낡은 정도 · 동작안 · 수치안. 1단위 ≈ 2.7cm. 글자 · 상표 없음."""
import glob, math
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FS = ImageFont.truetype(FP[0], 16); FL = ImageFont.truetype(FB, 24); FT = ImageFont.truetype(FB, 32)
W, H = 1800, 1640; BG = (232, 228, 216)
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 16), '삽 연구 (1~2단계) — 실물 비율 · 부위 · 종류 · 낡은 정도 · 동작 · 수치', font=FT, fill=(25, 25, 25))
d.text((40, 58), '잠식 자체 모델 · 동작 · 소리 (LR Tactical 근접무기 형식). 1단위 ≈ 2.7cm. 글자 · 상표 없음. 실물 치수는 흔한 공사용 삽 평균값', font=FS, fill=(120, 30, 30))
S = 36; X0 = 110
def dim(x0, x1, y, t, col=(170, 30, 30)):
    a, b = X0 + x0 * S, X0 + x1 * S; d.line([(a, y), (b, y)], fill=col, width=2)
    for x in (a, b): d.line([(x, y - 7), (x, y + 7)], fill=col, width=2)
    bx = d.textbbox((0, 0), t, font=FS); tw = bx[2] - bx[0]
    d.rectangle([(a + b) / 2 - tw / 2 - 4, y + 6, (a + b) / 2 + tw / 2 + 4, y + 28], fill=(250, 248, 240)); d.text(((a + b) / 2 - tw / 2, y + 7), t, font=FS, fill=col)
def note(x, y, t): d.text((x, y), t, font=FS, fill=(30, 30, 30))
def P(x, y, yc): return (X0 + x * S, yc - y * S)
def poly(pts, yc, c, o=(40, 30, 20), w=2): d.polygon([P(x, y, yc) for x, y in pts], fill=c, outline=o, width=w)
def shovel(yc, kind, wear=True, scale=1.0):
    """옆에서 본 모양이 아니라 날 앞면이 보이게 (날 평면 = 그림 평면). D자 손잡이 왼쪽 → 날 오른쪽."""
    WOOD, STEEL, RUST = (170, 128, 80), (104, 110, 116), (140, 82, 44)
    if kind == 'field':
        d.rounded_rectangle([*P(0, 0.5, yc), *P(16, -0.5, yc)], 6, fill=(78, 86, 60), outline=(30, 30, 20), width=2)
        poly([(16, 0.7), (17.5, 0.7), (17.5, -0.7), (16, -0.7)], yc, (70, 72, 70))
        poly([(17.5, 2.8), (24.0, 2.8), (25.6, 0), (24.0, -2.8), (17.5, -2.8)], yc, (84, 92, 70))
        for k in range(4): d.line([P(18 + k * 1.6, 2.3, yc), P(18 + k * 1.6, -2.3, yc)], fill=(70, 76, 58), width=2)
        return
    # D 손잡이
    poly([(-0.2, 2.2), (0.6, 2.2), (0.6, -2.2), (-0.2, -2.2)], yc, (60, 60, 62))
    poly([(0.6, 2.2), (4.0, 0.6), (4.0, -0.6), (0.6, -2.2), (0.6, -1.4), (3.0, -0.25), (3.0, 0.25), (0.6, 1.4)], yc, (70, 70, 72))
    d.rectangle([*P(-0.2, 1.4, yc), *P(0.6, -1.4, yc)], fill=(150, 110, 70), outline=(40, 30, 20))
    d.rectangle([*P(4.0, 0.62, yc), *P(29.5, -0.62, yc)], fill=WOOD, outline=(60, 40, 20), width=2)   # 자루 (Ø 3.4cm)
    for k in range(6): d.line([P(6 + k * 4, 0.5, yc), P(8 + k * 4, 0.45, yc)], fill=(140, 100, 60), width=2)
    poly([(29.5, 0.75), (33.0, 0.85), (34.5, 1.6), (34.5, -1.6), (33.0, -0.85), (29.5, -0.75)], yc, STEEL)  # 소켓 · 목
    if kind == 'round':
        pts = [(34.5, 4.3), (41.0, 4.1)] + [(41.0 + 3.6 * math.sin(math.pi / 2 * t), 4.1 * math.cos(math.pi * t / 1.0 * 0.5) * (1 if t < 1 else 1)) for t in [i / 8 for i in range(1, 9)]]
        pts = [(34.5, 4.3), (40.5, 4.2), (43.0, 3.3), (44.6, 1.6), (45.4, 0), (44.6, -1.6), (43.0, -3.3), (40.5, -4.2), (34.5, -4.3)]
    else:
        pts = [(34.5, 4.3), (44.6, 4.3), (44.8, -4.3), (34.5, -4.3)]
    poly(pts, yc, STEEL)
    poly([(34.5, 4.3), (35.4, 4.3), (35.4, -4.3), (34.5, -4.3)], yc, (88, 94, 100))                    # 발판(위 접힘)
    d.line([P(36, 0, yc), P(42, 0, yc)], fill=(84, 90, 96), width=3)                                   # 가운데 골
    if wear:
        for x, y, r in ((38, 2.2, 0.9), (41.5, -2.5, 0.7), (31, 0.2, 0.5), (43.6, 0.8, 0.6)):
            d.ellipse([*P(x - r, y + r, yc), *P(x + r, y - r, yc)], fill=RUST)
        d.line([P(44.2, 2.2, yc), P(45.2, 0.2, yc)], fill=(196, 200, 204), width=3)                    # 닳아 반짝이는 날 끝

# A. 실물 비율 (둥근 삽)
d.text((40, 100), 'A. 실물 비율 — 공사용 둥근 삽 (날 앞면이 보이게, D자 손잡이 왼쪽)', font=FL, fill=(30, 30, 30))
yc = 300; shovel(yc, 'round')
dim(-0.2, 45.4, yc + 190, '전체 약 45.6단위 (≈ 123cm)')
dim(-0.2, 4.0, yc + 150, 'D 손잡이 4.2 (11cm)'); dim(4.0, 29.5, yc + 150, '자루 25.5 (69cm) · Ø 1.25 (3.4cm)'); dim(29.5, 34.5, yc + 150, '소켓 5'); dim(34.5, 45.4, yc + 150, '날 10.9 (29cm)')
note(X0 + 33 * S, yc - 230, '날 폭 8.6 (23cm) · 두께 0.1~0.2 (3~5mm)')
d.line([P(46.3, 4.3, yc), P(46.3, -4.3, yc)], fill=(170, 30, 30), width=2)
for t, (x, y, tx, ty) in {'D 손잡이 (쇠 테 + 나무 가로대)': (0.2, 2.2, 40, 150), '나무 자루 (손때 · 갈라짐)': (15, 0.6, 520, 150), '쇠 소켓 · 목 (못 2개)': (31, 0.8, 960, 150),
                          '발판 (발로 밟는 위 접힘)': (35, 4.3, 1180, 120), '가운데 골 (휨 방지)': (39, 0, 1440, 420), '둥근 날 끝': (45.3, 0, 1600, 220)}.items():
    d.line([P(x, y, yc), (tx + 40, ty + 22 if ty < yc else ty)], fill=(60, 60, 60)); note(tx, ty, t)
d.ellipse([P(1.5, 0, yc)[0] - 9, yc - 9, P(1.5, 0, yc)[0] + 9, yc + 9], outline=(30, 90, 200), width=4); note(P(1.5, 0, yc)[0] - 40, yc + 60, '오른손 (D)')
d.ellipse([P(17, 0, yc)[0] - 9, yc - 9, P(17, 0, yc)[0] + 9, yc + 9], outline=(30, 90, 200), width=4); note(P(17, 0, yc)[0] - 50, yc + 60, '왼손 (자루 가운데)')

# B. 종류 선택지
d.text((40, 560), 'B. 종류 — 선택지', font=FL, fill=(30, 30, 30))
S0 = S
for j, (k_, name, desc, kind) in enumerate([('가', '둥근 삽 (공사용)', '가장 흔한 삽 · 둥근 날 끝 · D자 손잡이\n길고 무거움 → 넓게 후려침 · 두 손', 'round'),
                                             ('나', '각삽 (평삽)', '평평한 네모 날 · 넓은 면 → 때리는 면이 큼\n끝으로 찍기 약함', 'flat'),
                                             ('다', '군용 야전삽 (접이식)', '짧음(약 60cm) · 날 한쪽을 갈아 도끼처럼\n한 손 · 빠름 (다른 무기와 성격이 겹침)', 'field')]):
    ox, oy = 40 + j * 590, 600
    d.rectangle([ox, oy, ox + 570, oy + 230], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    globals()['S'] = 11.5; globals()['X0'] = ox + 30; shovel(oy + 100, kind, True)
    for i, line in enumerate(desc.split('\n')): d.text((ox + 14, oy + 160 + i * 24), line, font=FS, fill=(50, 50, 50))
S = S0; X0 = 110
# C. 낡은 정도
d.text((40, 860), 'C. 낡은 정도 (사용자 결정: 소방도끼 빼고 낡고 쓰던 느낌) — 선택지', font=FL, fill=(30, 30, 30))
wears = [('ㄱ', '오래 쓴 삽 그대로', '날에 흙 · 녹 얼룩, 날 끝은 닳아 반짝 · 살짝 휨\n자루 손때 · 갈라짐, D 손잡이 칠 벗겨짐'),
         ('ㄴ', '무기로 손본 삽', 'ㄱ + 날 테두리를 그라인더로 갈아 번쩍이는 띠\n자루에 검은 테이프 · 날에 마른 피 얼룩')]
for j, (k_, name, desc) in enumerate(wears):
    ox, oy = 40 + j * 880, 900
    d.rectangle([ox, oy, ox + 860, oy + 120], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    for i, line in enumerate(desc.split('\n')): d.text((ox + 14, oy + 46 + i * 26), line, font=FS, fill=(50, 50, 50))

# D. 동작안
d.text((40, 1050), 'D. 동작안 (교훈: 화면과 나란히 쓸지 말고 앞으로 · 때리는 면이 진행 방향)', font=FL, fill=(30, 30, 30))
mv = [('꺼내기 1.1초', '어깨에 걸쳐 멘 삽을 앞으로 내려 두 손으로 잡음 (날이 오른쪽 위에서 들어옴)'),
      ('왼쪽 클릭 (안 1)', '가로 후려치기 ↔ 번갈아: 날 넓은 면을 앞으로 휘둘러 크게 쳐냄 (맞음 0.38초, 3.8칸 120°, 밀침 큼)'),
      ('왼쪽 클릭 (안 2)', '사선 내려치기 ↘ · ↙ 번갈아 (소방도끼처럼, 날 넓은 면으로)'),
      ('오른쪽 클릭 (안 1)', '날 끝으로 아래 찍기: 들었다가 발밑 · 앞 아래를 푹 찍음 (넘어진 적, 맞음 0.55초)'),
      ('오른쪽 클릭 (안 2)', '정면 찌르기: 날 끝을 앞으로 밀어 찌름 (광선 4칸)'),
      ('오른쪽 클릭 (안 3)', '머리 위로 들어 날 넓은 면으로 정면 내려치기 (소방도끼 오른쪽과 비슷)'),
      ('살펴보기 3.2초', '날 앞뒤를 돌려 보고, 날 끝 흙을 손으로 털고, 자루를 한 번 튕겨 잡음')]
for i, (a, b) in enumerate(mv):
    d.text((60, 1090 + i * 30), a, font=F, fill=(30, 30, 120)); d.text((300, 1092 + i * 30), b, font=FS, fill=(40, 40, 40))
# E. 수치안
d.text((40, 1320), 'E. 수치안 (#287 기준: 감염 인간 방어 뒤 왼쪽 4.55~6.07 → 머리 2 · 흉부 4~5방, 오른쪽 ≈ 1.5배)', font=FL, fill=(30, 30, 30))
rows = [('', '삽 (안, 둥근 삽)', '소방도끼', '카타나'), ('공격력 (왼쪽)', '5.2 → 방어 뒤 5.1 · 머리 2 · 흉부 4방 (기준 아래쪽, 대신 넓고 밀침 큼)', '6.0', '5.8'),
        ('왼쪽 쿨 · 판정', '19틱(0.95초) · 원뿔 3.8칸 120° · delay 8 · 밀침 0.6', '20틱 · 90°', '13틱 · 110°'),
        ('오른쪽', '×1.5 = 7.8 · 32틱(1.6초) · 원뿔 4칸 45° · delay 11', '9.0 · 38틱', '8.7 · 30틱'),
        ('내구도 · 이동 · 격자', '180 · −5% · 2×5 (길이 123cm)', '250 · −6% · 2×4', '200 · 0 · 1×4'),
        ('얻는 법', '전리품 (상자는 아래 질문 / 나중에)', '창고 · 관공서', '나중에')]
cw = [240, 760, 260, 260]; ty0 = 1360
for r, row in enumerate(rows):
    x = 50
    for c, cell in enumerate(row):
        d.rectangle([x, ty0 + r * 38, x + cw[c], ty0 + r * 38 + 38], fill=(250, 248, 240) if r else (210, 204, 188), outline=(150, 140, 120))
        d.text((x + 8, ty0 + r * 38 + 9), cell, font=FS, fill=(30, 30, 30)); x += cw[c]
img.save('/mnt/user-data/outputs/삽_연구.png'); print('ok')

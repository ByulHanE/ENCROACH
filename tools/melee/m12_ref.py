"""근접무기 12종 — 1단계 자료: 실물 치수 · 무게 · 재질을 같은 비율(1cm = 3.2px)로 나란히 그린 비교 시트.
모델 아님 — 실물 비율 스케치. 글자 · 상표 없음."""
import glob, math
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 17); FS = ImageFont.truetype(FP[0], 15); FL = ImageFont.truetype(FB, 21); FT = ImageFont.truetype(FB, 30)
K = 3.2; X0 = 50; ROW = 96
W, H = 1900, 150 + ROW * 12 + 40
img = Image.new('RGB', (W, H), (234, 231, 222)); d = ImageDraw.Draw(img)
d.text((40, 16), '근접무기 12종 — 실물 자료 (같은 비율: 1cm = 3.2px, 손잡이 왼쪽)', font=FT, fill=(25, 25, 25))
d.text((40, 58), '치수 · 무게는 시중 일반 제품 평균. 게임 모델은 이 비율 그대로 (근접무기 1단위 ≈ 2.7cm). 상표 · 글자 없음', font=FS, fill=(120, 30, 30))
# 자
yR = 122
d.line([(X0, yR), (X0 + 180 * K, yR)], fill=(40, 40, 40), width=2)
for c in range(0, 181, 10):
    x = X0 + c * K; d.line([(x, yR - (8 if c % 50 == 0 else 4)), (x, yR)], fill=(40, 40, 40), width=2 if c % 50 == 0 else 1)
    if c % 50 == 0: d.text((x - 10, yR - 28), f'{c}cm', font=FS, fill=(40, 40, 40))

STEEL, DARK, WOOD, RUB, RED, LEA, PLA, CAST = (168, 172, 178), (70, 72, 76), (150, 108, 64), (40, 40, 42), (176, 36, 32), (150, 30, 30), (232, 196, 40), (120, 40, 36)


def poly(cy, pts, col, ol=(30, 30, 30)):
    d.polygon([(X0 + x * K, cy - y * K) for x, y in pts], fill=col, outline=ol)


def rect(cy, x0, y0, x1, y1, col): poly(cy, [(x0, y0), (x1, y0), (x1, y1), (x0, y1)], col)


def ell(cy, cx, cyy, rx, ry, col, n=36, a0=0, a1=360):
    poly(cy, [(cx + rx * math.cos(math.radians(a)), cyy + ry * math.sin(math.radians(a))) for a in [a0 + (a1 - a0) * i / n for i in range(n + 1)]], col)


ITEMS = []
def item(name, info, draw): ITEMS.append((name, info, draw))

item('권투 글러브 (16oz)', '길이 34~36 · 폭 17~18 · 높이 12.5cm · 한 짝 약 450g · 합성 가죽 + 폼, 손목 찍찍이 띠 · 한 쌍(양손)',
     lambda cy: (rect(cy, 0, -6, 12, 6, LEA), ell(cy, 22, 0, 13, 7.5, LEA), ell(cy, 14, 6, 6, 3, LEA), rect(cy, 3, -6.2, 9, 6.2, (230, 230, 230))))
item('커터칼 (18mm)', '몸통 약 16 × 2.2 × 1.2cm · 칼날 폭 18mm, 끝 사선 · 똑딱 끊는 칼날(마디 약 1.3cm) · 플라스틱 몸통 + 쇠 밀대 · 약 50g',
     lambda cy: (rect(cy, 0, -1.1, 16, 1.1, PLA), rect(cy, 10, 1.1, 13, 1.5, DARK), poly(cy, [(16, -0.9), (22, -0.9), (24, 0.9), (16, 0.9)], STEEL)))
item('장도리 (16oz 못뽑이 망치)', '전체 약 33cm · 머리 길이 13cm (때리는 면 지름 3cm + 갈라진 못뽑이) · 약 600g · 쇠 머리 + 나무/고무 자루',
     lambda cy: (rect(cy, 0, -1.6, 30, 1.6, WOOD), rect(cy, 0, -1.7, 11, 1.7, RUB), rect(cy, 29, -4.5, 33, 2.5, DARK), poly(cy, [(29, 2.5), (33, 2.5), (32, 6.5), (30.5, 9)], DARK), rect(cy, 29.3, -6.5, 32.7, -4.5, STEEL)))
item('왜낫 (얇은 풀베기 낫)', '전체 약 34cm · 날 19.5cm, 두께 1.5~2mm, 안쪽 날 · 약 200g · 쇠 날 + 나무 자루 (자루 끝 쇠테)',
     lambda cy: (rect(cy, 0, -1.4, 15, 1.4, WOOD), rect(cy, 13.5, -1.5, 15, 1.5, DARK),
                 poly(cy, [(15, 1.2)] + [(15 + 18 * math.sin(math.radians(a)), 1.2 + 9 * (1 - math.cos(math.radians(a)))) for a in range(0, 91, 10)] +
                      [(15 + 16 * math.sin(math.radians(a)), 1.2 + 6 * (1 - math.cos(math.radians(a))) + 2.0) for a in range(90, -1, -10)] + [(15, 3.2)], STEEL)))
item('중식도 (주방 칼)', '전체 31~33cm · 날 21~22 × 높이 9~11cm · 등 두께 2~3mm · 260~520g · 쇠 날 + 둥근 나무 자루',
     lambda cy: (rect(cy, 0, -1.4, 11, 1.4, WOOD), rect(cy, 10, -1.6, 11.5, 1.6, DARK), poly(cy, [(11.5, -1.0), (33, -1.4), (33, 8.0), (11.5, 8.2)], STEEL)))
item('사시미 (야나기바 270)', '전체 41~45cm · 날 27cm, 높이 3.1~3.5cm · 등 3~4mm, 외날 · 약 200g · 쇠 날 + 팔각/D형 나무 자루 + 물소뿔 쇠테',
     lambda cy: (rect(cy, 0, -1.3, 14, 1.3, WOOD), rect(cy, 12.5, -1.4, 14.3, 1.4, RUB), poly(cy, [(14.5, -0.6), (37, -0.6), (41.5, 0.6), (40, 1.3), (14.5, 2.8)], STEEL)))
item('파이프렌치 (18인치)', '전체 46cm · 물림 최대 6.4cm · 머리 높이 9~10cm · 주철 2.4~2.6kg (알루미늄 1.5kg) · I형 자루 · 톱니 턱 + 조절 너트',
     lambda cy: (rect(cy, 0, -1.8, 36, 1.8, CAST), ell(cy, 1.5, 0, 1.0, 1.0, (234, 231, 222)), rect(cy, 34, -2.6, 42, 3.5, CAST),
                 rect(cy, 36, 3.5, 39, 8.5, STEEL), poly(cy, [(39, 6.0), (46, 6.0), (46, 8.5), (37, 8.5)], STEEL), rect(cy, 35.5, 2.3, 39.5, 4.3, DARK)))
item('마체테 (18인치)', '전체 약 61cm · 날 46cm, 폭 4.5~6cm(끝으로 넓어짐) · 두께 2.5~3mm · 약 500~600g · 탄소강 날(검은 칠) + 고무/나무 손잡이',
     lambda cy: (rect(cy, 0, -1.6, 14, 1.6, RUB), poly(cy, [(14, -1.6), (60, -2.4), (61, 1.0), (58, 3.6), (14, 2.4)], (90, 94, 98))))
item('프라이팬 (28cm)', '지름 28cm · 깊이 5cm · 자루 약 20cm (전체 약 48cm) · 1.0~1.5kg (주물은 2~3kg) · 쇠/알루미늄 + 검은 코팅 · 요리 기능 팬과 같은 모양',
     lambda cy: (rect(cy, 0, 1.0, 20, 3.0, RUB), poly(cy, [(19, 0), (47, 0), (48, 5.2), (18, 5.2)], (52, 52, 56)), rect(cy, 18, -0.4, 48, 0, (30, 30, 32))))
item('오함마 (8파운드 해머)', '자루 약 90cm · 머리 약 17 × 6 × 6cm, 3.6kg (전체 약 4.3kg) · 쇠 머리 + 나무/유리섬유 자루 · 두 손',
     lambda cy: (rect(cy, 0, -2.0, 90, 2.0, WOOD), rect(cy, 0, -2.2, 22, 2.2, RUB), rect(cy, 86, -8.5, 93, 8.5, DARK), rect(cy, 85.5, -8.9, 93.5, -8.2, STEEL), rect(cy, 85.5, 8.2, 93.5, 8.9, STEEL)))
item('쇠스랑 (갈퀴 4개 · 포크형)', '전체 약 150cm · 자루 120cm (지름 3.2cm) · 갈퀴 4개 길이 28~30cm, 간격 약 4cm · 약 1.8kg · 쇠 갈퀴 + 나무 자루',
     lambda cy: (rect(cy, 0, -1.6, 122, 1.6, WOOD), rect(cy, 118, -2.2, 126, 2.2, DARK), rect(cy, 124, -7.0, 127, 7.0, DARK),
                 [poly(cy, [(127, y - 0.6), (152, y - 0.4), (155, y), (152, y + 0.4), (127, y + 0.6)], DARK) for y in (-6, -2, 2, 6)]))
item('나무 창 (직접 깎은 창)', '전체 170~180cm · 지름 3~3.5cm 곧은 나무 · 끝 15~20cm 를 깎고 불에 그을려 단단하게 · 약 1kg · 손잡이에 끈 감음 · 손으로 던짐',
     lambda cy: (rect(cy, 0, -1.7, 160, 1.7, (176, 138, 88)), poly(cy, [(160, -1.7), (180, 0), (160, 1.7)], (88, 62, 38)), rect(cy, 70, -1.9, 82, 1.9, (210, 196, 160))))

for i, (name, info, fn) in enumerate(ITEMS):
    cy = 150 + i * ROW + ROW // 2
    d.line([(30, cy + ROW // 2 - 2), (W - 30, cy + ROW // 2 - 2)], fill=(214, 210, 198))
    fn(cy)
    d.text((660, cy - 34), f'{i + 1}. {name}', font=FL, fill=(25, 25, 25))
    # 글 줄바꿈
    words, line, y = info.split(' '), '', cy - 6
    for w in words:
        t = (line + ' ' + w).strip()
        if d.textlength(t, font=F) > W - 700: d.text((660, y), line, font=F, fill=(60, 60, 60)); y += 22; line = w
        else: line = t
    d.text((660, y), line, font=F, fill=(60, 60, 60))
img.save('/mnt/user-data/outputs/근접무기12종_자료.png'); print(img.size)

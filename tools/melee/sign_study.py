"""도로 표지판 — 1~2단계 참고 · 연구 그림. 실물 비율(표지판 판 · 기둥 · 고정 쇠) · 모양 선택지 · 낡은 정도 · 동작안 · 수치안.
1단위 ≈ 2.7cm. 글자 · 실제 기관 표시 · 상표 없음 — 기호(느낌표 · 가로줄 · 화살표)만."""
import glob, math
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FS = ImageFont.truetype(FP[0], 16); FL = ImageFont.truetype(FB, 24); FT = ImageFont.truetype(FB, 32)
W, H = 1800, 1700; BG = (232, 228, 216)
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 16), '도로 표지판 연구 (1~2단계) — 실물 비율 · 모양 · 낡은 정도 · 동작 · 수치', font=FT, fill=(25, 25, 25))
d.text((40, 58), '잠식 자체 모델 · 동작 · 소리. 1단위 ≈ 2.7cm. 글자 · 실제 기관 표시 · 상표 없음 (기호만). 실물 치수는 흔한 도로 표지(판 지름 60cm · 기둥 지름 약 5cm) 기준', font=FS, fill=(120, 30, 30))
def note(x, y, t, c=(30, 30, 30)): d.text((x, y), t, font=FS, fill=c)

def sign_plate(cx, cy, r, kind, worn=1):
    """판 앞면 (cx, cy 가운데, r 반지름 px)."""
    if kind == 'tri':
        pts = [(cx, cy - r * 1.05), (cx + r * 1.0, cy + r * 0.68), (cx - r * 1.0, cy + r * 0.68)]
        d.polygon(pts, fill=(200, 30, 36), outline=(60, 20, 20))
        k = 0.78; d.polygon([(cx + (x - cx) * k, cy + (y - cy) * k + r * 0.04) for x, y in pts], fill=(236, 196, 40))
        d.rectangle([cx - r * 0.07, cy - r * 0.45, cx + r * 0.07, cy + r * 0.15], fill=(20, 20, 20)); d.ellipse([cx - r * 0.08, cy + r * 0.24, cx + r * 0.08, cy + r * 0.4], fill=(20, 20, 20))
    elif kind == 'round':
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(196, 28, 34), outline=(60, 20, 20))
        d.rectangle([cx - r * 0.66, cy - r * 0.16, cx + r * 0.66, cy + r * 0.16], fill=(240, 240, 236))
    elif kind == 'blue':
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(30, 76, 160), outline=(20, 30, 60))
        d.ellipse([cx - r * 0.9, cy - r * 0.9, cx + r * 0.9, cy + r * 0.9], outline=(240, 240, 236), width=max(2, int(r * 0.05)))
        d.polygon([(cx - r * 0.12, cy + r * 0.55), (cx + r * 0.12, cy + r * 0.55), (cx + r * 0.12, cy - r * 0.15), (cx + r * 0.38, cy - r * 0.15), (cx, cy - r * 0.6), (cx - r * 0.38, cy - r * 0.15), (cx - r * 0.12, cy - r * 0.15)], fill=(240, 240, 236))
    else:  # 'oct' 글자 없는 팔각 (빨강 + 흰 테)
        pts = [(cx + r * math.cos(math.radians(22.5 + 45 * i)), cy + r * math.sin(math.radians(22.5 + 45 * i))) for i in range(8)]
        d.polygon(pts, fill=(196, 28, 34), outline=(240, 240, 236), width=max(2, int(r * 0.06)))
    if worn:
        for dx, dy, s_ in ((0.35, -0.3, 0.12), (-0.4, 0.2, 0.09), (0.1, 0.45, 0.07)):
            d.ellipse([cx + dx * r - s_ * r, cy + dy * r - s_ * r * 0.6, cx + dx * r + s_ * r, cy + dy * r + s_ * r * 0.6], fill=(150, 150, 146))   # 칠 벗겨진 알루미늄
        d.ellipse([cx - r * 0.55 - 3, cy - r * 0.05 - 3, cx - r * 0.55 + 3, cy - r * 0.05 + 3], fill=(40, 40, 40))                                  # 총알 구멍
        d.line([(cx - r * 0.2, cy - r * 0.7), (cx + r * 0.4, cy - r * 0.5)], fill=(120, 120, 116), width=2)                                      # 긁힘

# A. 실물 비율 (옆에서: 기둥 + 판)
d.text((40, 100), 'A. 실물 비율 — 뽑아낸 표지판 (기둥 왼쪽 → 판 오른쪽, 판 앞면이 보이게 그림)', font=FL, fill=(30, 30, 30))
S = 19; X0 = 90; yc = 365
d.rectangle([X0, yc - 0.9 * S, X0 + 41 * S, yc + 0.9 * S], fill=(150, 154, 156), outline=(60, 60, 60), width=2)      # 기둥 Ø 4.9cm
for i in range(14): d.line([(X0 + (2 + i * 2.8) * S, yc - 0.9 * S), (X0 + (2.6 + i * 2.8) * S, yc + 0.9 * S)], fill=(130, 134, 136))
d.rectangle([X0 - 0.2 * S, yc - 1.0 * S, X0 + 9 * S, yc + 1.0 * S], fill=(36, 36, 38))                               # 테이프 손잡이
for i in range(9): d.line([(X0 + i * S, yc - 1.0 * S), (X0 + (i + 0.6) * S, yc + 1.0 * S)], fill=(60, 60, 62), width=2)
sign_plate(X0 + 41 * S, yc, 11 * S, 'tri')
for k in (-5, 5): d.rectangle([X0 + 39.6 * S, yc + k * S - 0.5 * S, X0 + 42.4 * S, yc + k * S + 0.5 * S], outline=(90, 90, 90), width=1)   # U 자 고정 쇠 (뒤 — 점선 대신 윤곽)
def dim(a, b, y, t):
    d.line([(a, y), (b, y)], fill=(170, 30, 30), width=2)
    for x in (a, b): d.line([(x, y - 7), (x, y + 7)], fill=(170, 30, 30), width=2)
    bx = d.textbbox((0, 0), t, font=FS); tw = bx[2] - bx[0]; d.rectangle([(a + b) / 2 - tw / 2 - 4, y + 6, (a + b) / 2 + tw / 2 + 4, y + 28], fill=(250, 248, 240)); d.text(((a + b) / 2 - tw / 2, y + 7), t, font=FS, fill=(170, 30, 30))
dim(X0, X0 + 52 * S, yc + 160, '전체 약 52단위 (≈ 140cm) — 기둥 41 (110cm) + 판 반쪽 11')
dim(X0, X0 + 9 * S, yc + 40, '손잡이 9 (테이프 감음)')
dim(X0 + 30 * S, X0 + 52 * S, yc + 120, '판 지름 22 (60cm) · 두께 0.1 (알루미늄 2mm) + 뒤 테두리 보강')
note(X0 + 10 * S, yc - 50, '아연 도금 쇠기둥 Ø 1.8 (4.9cm) · 긁힘 · 녹 · 아래 끝은 뜯겨 휘어짐')
note(X0 + 53 * S, yc - 20, '← 뒤에 U 자 고정 쇠 2개 (볼트)')
d.ellipse([X0 + 1.5 * S - 9, yc - 9, X0 + 1.5 * S + 9, yc + 9], outline=(30, 90, 200), width=4); note(X0, yc + 70, '뒷손 (끝)')
d.ellipse([X0 + 8 * S - 9, yc - 9, X0 + 8 * S + 9, yc + 9], outline=(30, 90, 200), width=4); note(X0 + 7 * S, yc + 70, '앞손')

# B. 모양 선택지
d.text((40, 570), 'B. 판 모양 — 선택지 (글자 없는 기호 표지만)', font=FL, fill=(30, 30, 30))
for j, (k_, name, kind, desc) in enumerate([('가', '세모 주의 표지', 'tri', '노랑 바탕 · 빨간 테 · 느낌표\n모서리가 뾰족 → 찍는 맛'),
                                             ('나', '동그라미 진입 금지', 'round', '빨강 원 · 흰 가로줄\n둥글어서 휘두르기 무난'),
                                             ('다', '파란 지시 표지', 'blue', '파랑 원 · 흰 화살표\n덜 위협적인 느낌'),
                                             ('라', '팔각 (글자 없음)', 'oct', '빨강 팔각 · 흰 테\n글자를 빼면 조금 허전')]):
    ox, oy = 40 + j * 440, 610
    d.rectangle([ox, oy, ox + 420, oy + 260], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    sign_plate(ox + 210, oy + 125, 70, kind)
    for i, line in enumerate(desc.split('\n')): note(ox + 14, oy + 205 + i * 24, line, (50, 50, 50))

# C. 낡은 정도 / 손잡이 끝
d.text((40, 900), 'C. 낡은 정도 · 손잡이 끝 — 선택지 (사용자 결정: 소방도끼 빼고 낡고 쓰던 느낌)', font=FL, fill=(30, 30, 30))
for j, (k_, name, desc) in enumerate([('ㄱ', '뽑아서 바로 쓴 표지판', '판: 칠 벗겨짐 · 긁힘 · 찌그러짐 · 총알 구멍 1~2 · 반사 필름 들뜸\n기둥: 녹 · 아래 끝은 뜯겨 휘어짐 · 손잡이에 검은 테이프'),
                                      ('ㄴ', '아래에 콘크리트 덩어리째', 'ㄱ + 기둥 아래 끝에 뽑힌 콘크리트 덩어리 (뒤가 무거움)\n손잡이가 기둥 가운데로 옮겨짐 · 모델이 더 길어짐')]):
    ox, oy = 40 + j * 880, 940
    d.rectangle([ox, oy, ox + 860, oy + 110], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    for i, line in enumerate(desc.split('\n')): note(ox + 14, oy + 44 + i * 26, line, (50, 50, 50))

# D. 동작안
d.text((40, 1080), 'D. 동작안 (교훈: 긴 자루는 피벗을 앞손 가까이 · 넓은 판은 맞는 순간 비스듬히 눕혀 면이 보이게)', font=FL, fill=(30, 30, 30))
mv = [('꺼내기 1.3초', '등 뒤에서 끌어 올려 두 손으로 (판이 오른쪽 위에서 들어옴)'),
      ('왼쪽 클릭 (안 1)', '가로 크게 휩쓸기 ↔ 번갈아: 판 모서리로 앞을 넓게 후려침 (맞음 0.50초 · 3.8칸 130° · 밀침 큼)'),
      ('왼쪽 클릭 (안 2)', '사선 내려치기 ↘ · ↙ 번갈아 (소방도끼 · 삽과 같은 틀)'),
      ('오른쪽 클릭 (안 1)', '머리 위로 들어 판 면으로 정면 내려찍기 (맞음 0.70초 · 원뿔 3.8칸 50°)'),
      ('오른쪽 클릭 (안 2)', '판 모서리로 앞을 밀어 찌르기 (광선 4칸 · 밀침 아주 큼)'),
      ('오른쪽 클릭 (안 3)', '몸을 돌려 한 바퀴 크게 휘두르기 (맞음 0.65초 · 3.8칸 200° · 느림)'),
      ('살펴보기 3.4초', '판을 앞으로 당겨 앞면 → 돌려 뒷면(고정 쇠 · 테두리) → 판을 손가락으로 튕겨 "웅" 울림')]
for i, (a, b) in enumerate(mv):
    d.text((60, 1120 + i * 30), a, font=F, fill=(30, 30, 120)); d.text((300, 1122 + i * 30), b, font=FS, fill=(40, 40, 40))
# E. 수치안
d.text((40, 1350), 'E. 수치안 (#287 기준: 감염 인간 방어 뒤 왼쪽 4.55~6.07 → 머리 2 · 흉부 4~5방, 오른쪽 ≈ 1.5배)', font=FL, fill=(30, 30, 30))
rows = [('', '도로 표지판 (안)', '삽', '소방도끼'), ('공격력 (왼쪽)', '6.0 → 방어 뒤 5.9 · 머리 2 · 흉부 4방 (가장 세지만 가장 느림)', '5.2', '6.0'),
        ('왼쪽 쿨 · 판정', '25틱(1.25초) · 원뿔 3.8칸 130° · delay 10 · 밀침 0.8', '19틱 · 110°', '20틱 · 90°'),
        ('오른쪽', '×1.5 = 9.0 · 38틱(1.9초) · delay 14 · (안 1) 원뿔 50°', '7.8 · 32틱', '9.0 · 38틱'),
        ('내구도 · 이동 · 격자', '160 · −10% · 3×5 (판이 큼)', '180 · −5% · 2×5', '250 · −6% · 2×4'),
        ('얻는 법', '전리품 (상자는 나중에 / 도로 · 공사장)', '나중에', '창고 · 관공서')]
cw = [240, 760, 260, 260]; ty0 = 1390
for r, row in enumerate(rows):
    x = 50
    for c, cell in enumerate(row):
        d.rectangle([x, ty0 + r * 38, x + cw[c], ty0 + r * 38 + 38], fill=(250, 248, 240) if r else (210, 204, 188), outline=(150, 140, 120))
        d.text((x + 8, ty0 + r * 38 + 9), cell, font=FS, fill=(30, 30, 30)); x += cw[c]
img.save('/mnt/user-data/outputs/도로표지판_연구.png'); print('ok')

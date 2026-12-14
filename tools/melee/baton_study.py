"""곤봉 — 1~2단계 참고 · 연구 그림. 실물 비율 · 종류 4안 · 낡은 정도 · 동작안(한 손) · 수치안. 1단위 ≈ 2.7cm. 글자 · 상표 · 기관 표시 없음."""
import glob, math
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FS = ImageFont.truetype(FP[0], 16); FL = ImageFont.truetype(FB, 24); FT = ImageFont.truetype(FB, 32)
W, H = 1800, 1620; BG = (232, 228, 216)
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 16), '곤봉 연구 (1~2단계) — 실물 비율 · 종류 · 낡은 정도 · 한 손 동작 · 수치', font=FT, fill=(25, 25, 25))
d.text((40, 58), '잠식 자체 모델 · 동작 · 소리. 1단위 ≈ 2.7cm. 글자 · 상표 · 기관 표시 없음. 근접무기 중 유일한 한 손 무기 (왼손은 비움) · 글러브는 다음 차례 (사용자: 나사 박힌 장갑)', font=FS, fill=(120, 30, 30))
def note(x, y, t, c=(30, 30, 30)): d.text((x, y), t, font=FS, fill=c)
def dim(a, b, y, t):
    d.line([(a, y), (b, y)], fill=(170, 30, 30), width=2)
    for x in (a, b): d.line([(x, y - 7), (x, y + 7)], fill=(170, 30, 30), width=2)
    bx = d.textbbox((0, 0), t, font=FS); tw = bx[2] - bx[0]; d.rectangle([(a + b) / 2 - tw / 2 - 4, y + 6, (a + b) / 2 + tw / 2 + 4, y + 28], fill=(250, 248, 240)); d.text(((a + b) / 2 - tw / 2, y + 7), t, font=FS, fill=(170, 30, 30))

def club(x0, yc, S, kind):
    """손잡이 왼쪽 → 끝 오른쪽."""
    if kind == 'wood':          # 나무 곤봉: 손잡이 Ø1.1 → 끝 Ø2.0, 가죽 끈 고리, 손잡이 홈
        pts_t = [(x0 + t * 20 * S, yc - (0.55 + 0.45 * max(0, (t - 0.3) / 0.7) ** 1.3) * S) for t in [i / 20 for i in range(21)]]
        pts_b = [(x, 2 * yc - y) for x, y in pts_t]
        d.polygon(pts_t + pts_b[::-1], fill=(120, 78, 44), outline=(50, 30, 15), width=2); d.ellipse([x0 + 19.4 * S, yc - 1.0 * S, x0 + 20.6 * S, yc + 1.0 * S], fill=(120, 78, 44), outline=(50, 30, 15), width=2)
        for i in range(6): d.line([(x0 + (0.5 + i * 0.9) * S, yc - 0.58 * S), (x0 + (0.5 + i * 0.9) * S, yc + 0.58 * S)], fill=(80, 50, 25), width=2)
        d.ellipse([x0 - 1.6 * S, yc - 0.5 * S, x0 + 0.2 * S, yc + 2.0 * S], outline=(70, 46, 30), width=3)
        for x, y in ((14, -0.4), (16.5, 0.3), (18.5, -0.2)): d.ellipse([x0 + x * S - 5, yc + y * S - 3, x0 + x * S + 5, yc + y * S + 3], fill=(70, 40, 20))   # 찍힌 자국
    elif kind == 'pipe':        # 쇠파이프: Ø1.3 일정, 테이프 손잡이, 끝 마개 볼트
        d.rectangle([x0, yc - 0.65 * S, x0 + 21 * S, yc + 0.65 * S], fill=(120, 122, 124), outline=(40, 40, 40), width=2)
        d.rectangle([x0, yc - 0.72 * S, x0 + 7 * S, yc + 0.72 * S], fill=(40, 40, 42))
        for i in range(10): d.line([(x0 + i * 0.7 * S, yc - 0.72 * S), (x0 + (i * 0.7 + 0.5) * S, yc + 0.72 * S)], fill=(70, 70, 72), width=2)
        d.rectangle([x0 + 20.6 * S, yc - 0.8 * S, x0 + 21.4 * S, yc + 0.8 * S], fill=(90, 92, 94), outline=(30, 30, 30))
        for x in (12, 16.5): d.ellipse([x0 + x * S - 8, yc - 0.2 * S - 4, x0 + x * S + 8, yc - 0.2 * S + 4], fill=(140, 80, 40))
    elif kind == 'police':      # 검은 고무 · 플라스틱 진압봉: Ø1.2, 홈 손잡이, 끝 둥글게
        d.rounded_rectangle([x0, yc - 0.6 * S, x0 + 22 * S, yc + 0.6 * S], int(0.6 * S), fill=(34, 34, 36), outline=(10, 10, 10), width=2)
        for i in range(8): d.line([(x0 + (0.6 + i * 0.8) * S, yc - 0.6 * S), (x0 + (0.6 + i * 0.8) * S, yc + 0.6 * S)], fill=(60, 60, 62), width=2)
        d.ellipse([x0 - 0.3 * S, yc - 0.75 * S, x0 + 0.5 * S, yc + 0.75 * S], fill=(50, 50, 52))
        d.line([(x0 + 12 * S, yc - 0.4 * S), (x0 + 18 * S, yc - 0.3 * S)], fill=(90, 90, 92), width=2)
    else:                       # 삼단봉 (펼친 상태)
        for k, (a, b, r) in enumerate(((0, 8, 0.6), (8, 15, 0.45), (15, 20.5, 0.33))):
            d.rectangle([x0 + a * S, yc - r * S, x0 + b * S, yc + r * S], fill=(40, 40, 42) if k == 0 else (110, 112, 116), outline=(20, 20, 20), width=2)
        d.ellipse([x0 + 20 * S, yc - 0.5 * S, x0 + 21.2 * S, yc + 0.5 * S], fill=(90, 92, 96), outline=(20, 20, 20))

# A. 실물 비율 (나무 곤봉 기준)
d.text((40, 100), 'A. 실물 비율 — 나무 곤봉 기준 (손잡이 왼쪽 → 끝 오른쪽)', font=FL, fill=(30, 30, 30))
S = 50; X0 = 160; yc = 260
club(X0, yc, S, 'wood')
dim(X0, X0 + 20.6 * S, yc + 110, '전체 20.6단위 (≈ 56cm)')
dim(X0, X0 + 5.5 * S, yc + 70, '손잡이 5.5 (15cm, 홈)')
note(X0 + 9 * S, yc - 130, '손잡이 Ø 1.1 (3cm) → 끝 Ø 2.0 (5.4cm) — 끝이 무거워 내려칠 때 힘이 실림')
note(X0 - 120, yc + 60, '가죽 끈 고리')
note(X0 + 14 * S, yc + 50, '찍히고 패인 자국')
d.ellipse([X0 + 2.5 * S - 9, yc - 9, X0 + 2.5 * S + 9, yc + 9], outline=(30, 90, 200), width=4); note(X0 + 1.5 * S, yc - 60, '오른손 (한 손)')

# B. 종류
d.text((40, 420), 'B. 종류 — 선택지', font=FL, fill=(30, 30, 30))
for j, (k_, name, kind, desc) in enumerate([('가', '나무 곤봉', 'wood', '끝이 굵어지는 단단한 나무 · 가죽 끈\n전통적인 몽둥이 느낌'),
                                             ('나', '쇠파이프 곤봉', 'pipe', '수도관 토막 · 테이프 손잡이 · 끝 마개\n무겁고 녹슨 사제 무기'),
                                             ('다', '검은 진압봉', 'police', '고무 · 플라스틱 · 홈 손잡이\n(기관 표시 없음) 깔끔하고 단단함'),
                                             ('라', '삼단봉 (펼친 상태)', 'tele', '세 마디 쇠봉 · 휘두르면 펼쳐짐\n꺼내기 때 철컥 펼치는 동작')]):
    ox, oy = 40 + j * 440, 460
    d.rectangle([ox, oy, ox + 420, oy + 200], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    club(ox + 50, oy + 90, 15, kind)
    for i, line in enumerate(desc.split('\n')): note(ox + 14, oy + 140 + i * 24, line, (50, 50, 50))

# C. 낡은 정도
d.text((40, 690), 'C. 낡은 정도 (사용자 결정: 소방도끼 빼고 낡고 쓰던 느낌)', font=FL, fill=(30, 30, 30))
for j, (k_, name, desc) in enumerate([('ㄱ', '오래 쓴 그대로', '찍히고 패인 자국 · 끝쪽 마른 피 얼룩 · 손잡이 손때\n(나무) 칠 벗겨짐 · 금 / (쇠) 녹 · 긁힘'),
                                      ('ㄴ', '손본 곤봉', 'ㄱ + 끝에 못 · 나사 몇 개 박음 (글러브와 짝)\n손잡이에 천 · 테이프 다시 감음')]):
    ox, oy = 40 + j * 880, 730
    d.rectangle([ox, oy, ox + 860, oy + 110], fill=(244, 241, 232), outline=(150, 140, 120), width=2)
    d.text((ox + 14, oy + 10), f'({k_}) {name}', font=F, fill=(30, 30, 30))
    for i, line in enumerate(desc.split('\n')): note(ox + 14, oy + 44 + i * 26, line, (50, 50, 50))

# D. 동작안
d.text((40, 870), 'D. 동작안 — 한 손 (오른손만, 왼손은 화면 밖) · 빠름', font=FL, fill=(30, 30, 30))
mv = [('꺼내기 0.7초', '허리 오른쪽에서 뽑아 손목으로 한 바퀴 돌려 잡음 (삼단봉이면 철컥 펼침)'),
      ('왼쪽 클릭 (안 1)', '빠른 내려치기 연타 ↘ · ↙ 번갈아 (맞음 0.22초 · 3칸 90°) — 짧게 끊어 치기'),
      ('왼쪽 클릭 (안 2)', '좌우 가로 휘두르기 ← → 번갈아 (맞음 0.22초 · 3칸 110°)'),
      ('오른쪽 클릭 (안 1)', '머리 위로 크게 들어 강하게 내려치기 (맞음 0.45초 · 원뿔 3칸 40° · 기절 느낌의 큰 흔들림)'),
      ('오른쪽 클릭 (안 2)', '끝으로 명치 찌르기 → 밀쳐냄 (광선 3칸 · 밀침 큼)'),
      ('살펴보기 3.0초', '손목으로 돌려 보며 끝의 피 · 자국을 보고 손바닥에 탁탁 두 번 쳐 봄')]
for i, (a, b) in enumerate(mv):
    d.text((60, 910 + i * 30), a, font=F, fill=(30, 30, 120)); d.text((300, 912 + i * 30), b, font=FS, fill=(40, 40, 40))

# E. 수치안
d.text((40, 1110), 'E. 수치안 (#287 기준: 감염 인간 방어 뒤 왼쪽 4.55~6.07 → 머리 2 · 흉부 4~5방, 오른쪽 ≈ 1.5배)', font=FL, fill=(30, 30, 30))
rows = [('', '곤봉 (안)', '카타나', '각목'), ('공격력 (왼쪽)', '4.8 → 방어 뒤 4.6 · 머리 2 · 흉부 4방 (기준 맨 아래, 대신 가장 빠름)', '5.8', '5.5'),
        ('왼쪽 쿨 · 판정', '11틱(0.55초) · 원뿔 3칸 90° · delay 4 · 밀침 0.3', '13틱 · 110°', '16틱 · 100°'),
        ('오른쪽', '×1.5 = 7.2 · 22틱(1.1초) · delay 9 · 원뿔 3칸 40°', '8.7 · 30틱', '8.25 · 34틱'),
        ('초당 피해 (왼쪽)', '8.7 (카타나와 비슷 · 사거리 짧음)', '8.9', '6.9'),
        ('내구도 · 이동 · 격자', '(나무) 150 / (쇠) 220 · 이동 +0% · 1×3', '200 · 0 · 1×4', '120 · −3% · 1×4'),
        ('얻는 법', '전리품 (상자는 나중에)', '나중에', '제작')]
cw = [240, 760, 260, 260]; ty0 = 1150
for r, row in enumerate(rows):
    x = 50
    for c, cell in enumerate(row):
        d.rectangle([x, ty0 + r * 38, x + cw[c], ty0 + r * 38 + 38], fill=(250, 248, 240) if r else (210, 204, 188), outline=(150, 140, 120))
        d.text((x + 8, ty0 + r * 38 + 9), cell, font=FS, fill=(30, 30, 30)); x += cw[c]
d.text((40, 1440), 'F. 글러브 (다음 차례) 메모 — 사용자 결정: 징 대신 나사 박힌 사제 장갑', font=FL, fill=(30, 30, 30))
note(60, 1480, '두꺼운 작업 장갑 손등 · 손가락 마디에 나사(머리는 안쪽, 뾰족한 끝이 밖으로) 여러 개 박고 와셔 · 테이프로 고정 · 출혈 효과는 연구 단계에서 다시 정함')
img.save('/mnt/user-data/outputs/곤봉_연구.png'); print('ok')

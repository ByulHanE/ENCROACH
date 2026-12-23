"""K2C1 학습 그림 (요구 #297 · 2단계) — 실총 공개 제원 + TaCZ 비슷한 총 같은 축척 비교 + 잠식 초안 수치.
TaCZ 그림은 참고용 렌더 (CC BY-NC-ND, 모드에 넣지 않음)."""
import sys, glob, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right
PK = '/tmp/tz_ranged/x/assets/tacz/custom/tacz_default_gun/assets/tacz'
G = json.load(open('/tmp/tz_ranged/collect.json'))['guns']
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FBd = ImageFont.truetype(FB, 19); FL = ImageFont.truetype(FB, 25); FT = ImageFont.truetype(FB, 36); FS = ImageFont.truetype(FP[0], 17)
BG = (232, 228, 216); RED = (160, 25, 25)
W, H = 1900, 1680
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((30, 16), 'K2C1 학습 (2단계) — 실총 공개 제원 · TaCZ 비슷한 총 같은 축척 비교 · 잠식 초안 수치', font=FT, fill=(25, 25, 25))
d.text((30, 62), '실총 자료: 위키백과 · 나무위키 · TFB 공개 제원 (S&T모티브 발표). 아래 총 그림 = TaCZ 기본 팩 참고 렌더(CC BY-NC-ND, 복사 안 함). 잠식 K2C1 은 공개 사진 · 치수로 새로 모델링.', font=FS, fill=RED)

def box(x, y, w, title):
    d.rectangle([x, y, x + w, y + 34], fill=(60, 60, 60)); d.text((x + 10, y + 4), title, font=FBd, fill=(245, 245, 245))
def table(x, y, rows, cw, rh=27):
    for i, r in enumerate(rows):
        yy = y + i * rh
        if i % 2 == 0: d.rectangle([x, yy, x + sum(cw), yy + rh], fill=(244, 241, 232))
        xx = x
        for j, c in enumerate(r):
            d.text((xx + 6, yy + 3), str(c), font=FBd if j == 0 else F, fill=(30, 30, 30)); xx += cw[j]
    d.rectangle([x, y, x + sum(cw), y + rh * len(rows)], outline=(150, 145, 130))
    return y + rh * len(rows)

# ── 1. 실총 제원
box(30, 100, 900, '① 실총 공개 제원 — K2C1 (기본형) / K2C1 단축형')
table(30, 136, [
    ('항목', 'K2C1 (기본형)', 'K2C1 단축형'),
    ('탄', '5.56×45mm NATO (K100)', '같음'),
    ('탄창', '30발 STANAG (20발도)', '같음'),
    ('작동', '긴 행정 가스 피스톤 · 회전 노리쇠', '같음'),
    ('총열', '465 mm', '305 ~ 313 mm'),
    ('전체 길이 (펼침)', '1,014 mm  → TaCZ 50.7 단위', '854 mm → 42.7 단위'),
    ('개머리 접어 넣음', '940 mm → 47.0 단위', '780 mm → 39.0 단위'),
    ('옆으로 접음', '730 mm → 36.5 단위', '570 mm → 28.5 단위'),
    ('무게 (탄창 빼고)', '3.68 kg', '—'),
    ('발사 속도', '700 ~ 900 발/분', '같음'),
    ('조정간', '안전 · 단발 · 3점사 · 연발', '같음'),
    ('강선', '6줄 우선 · 185.4 mm(1:7.3)', '같음'),
], (250, 360, 290))
d.text((36, 468 + 27 * 4 - 6), '', font=F)

# ── 2. 부위 구성
box(960, 100, 910, '② 부위 구성 (K2 대비 바뀐 곳 = ★) — 사진으로 다시 확인하며 모델링')
parts = ['1. 총구: 앙등 억제형 소염기 (K2 계열 — 위쪽 구멍 배치)',
         '2. 가늠쇠: 가스 블록 위 삼각 기둥형 (K2 와 같음)',
         '3. ★ 총열덮개: 알루미늄 4면 레일 (아래 레일 떼면 K201 유탄발사기)',
         '4. 가스 피스톤 관: 덮개 안, 총열 위 (긴 행정)',
         '5. ★ 윗총몸: 전체 길이 피카티니 레일 + 탈착식 접이 가늠자',
         '6. 장전손잡이: 총 오른쪽, 노리쇠와 같이 움직임 (AK 식)',
         '7. 조정간: 왼쪽, 4단 (안전 · 단발 · 점사 · 연발) — 글자 대신 점 표시',
         '8. 탄창 · 탄창멈치 · 방아쇠울 · 권총손잡이 (AR 식 아랫총몸)',
         '9. ★ 개머리: 6단 신축 + 옆으로 접힘 (M4 식 모양)',
         '10. 멜빵 고리: 앞 · 뒤',
         '※ 상표 · 각인 · 일련번호 · 국방 표식 글자 없음 (지어낸 점 무늬만)']
for i, t in enumerate(parts): d.text((972, 144 + i * 29), t, font=F, fill=(30, 30, 30))

# ── 3. 같은 축척 비교
y0 = 480; box(30, y0, 1840, '③ 같은 축척 비교 (1 단위 = 0.5 cm) — K2C1 길이 막대 vs TaCZ 5.56/7.62 소총')
sc = 19.0; x0 = 60
def bar(y, L, txt, col):
    d.rectangle([x0, y, x0 + L * sc, y + 14], fill=col); d.text((x0 + L * sc + 10, y - 4), txt, font=FBd, fill=col)
yy = y0 + 50
bar(yy, 50.7, 'K2C1 펼침 50.7 (101.4 cm)', (170, 30, 30)); yy += 28
bar(yy, 47.0, 'K2C1 접어 넣음 47.0 (94 cm)', (200, 90, 40)); yy += 28
bar(yy, 36.5, 'K2C1 옆으로 접음 36.5 (73 cm)', (120, 120, 120)); yy += 28
bar(yy, 23.25, 'K2C1 총열 23.25 (46.5 cm)', (40, 90, 160)); yy += 40
for k, lab in (('m16a4', 'TaCZ M16A4 (참고) 47.6 단위 · 고정 개머리 · 20인치 총열'), ('m4a1', 'TaCZ M4A1 (참고) 39.6 단위 · 신축 개머리 · 14.5인치'), ('ak47', 'TaCZ AKM (참고) 41.8 단위 · 긴 행정 피스톤 (K2 내부 방식)')):
    g = G[k]; geo = g['geo']; mp = f"{PK}/geo_models/{g['display']['model'].split(':')[1]}.json"; tp = f"{PK}/textures/{g['display']['texture'].split(':')[1]}.png"
    hh = int(geo['size_xyz'][1] * sc + 10)
    im, s_, c = render(mp, tp, V_right(), W=int(geo['size_xyz'][2] * sc + 10), H=hh, scale=sc, hide=tuple(geo['hidden']), bg=BG + (0,))
    img.paste(im, (x0 - 5, yy), im); d.text((x0 + geo['size_xyz'][2] * sc + 20, yy + hh // 2 - 12), lab, font=FBd, fill=(40, 40, 40))
    yy += hh - 4

# ── 4. 잠식 초안 수치
y1 = yy + 14; box(30, y1, 1840, '④ 잠식 K2C1 데이터 초안 (TaCZ 5.56 소총 M4A1 · M16A1 · SCAR-L 사이 값) — 3단계 질문 답으로 조정')
rows = [('항목', '초안', '근거 (TaCZ 원작)', '감염 인간 (머리 9.1 · 흉부 18.2 · 체력 26)'),
        ('탄 · 장탄', 'tacz:556x45 · 30발 (확장 40/50/60)', 'M4A1 · M16A4 와 같은 탄 id', ''),
        ('피해 (32/64/그 너머 칸)', '7.5 / 6.5 / 5 · 방어 무시 0.25 · 머리 ×1.5', 'M4A1 7 · M16A1 8 · SCAR-L 7.5', '가까이: 머리 1발 · 흉부 3발 · 체력 4발'),
        ('발사 속도 · 모드', '750 rpm · 연발 / 3점사(900 bpm) / 단발', '실총 700~900 · SCAR-L 점사 데이터', ''),
        ('탄속 · 노리쇠', '320 (게임 640) · closed_bolt', 'M16A1 360 · M4A1 270', ''),
        ('무게 · 조준 · 꺼냄', '4.0 kg (탄창 포함) · 0.22 · 0.45초', '실총 3.68 + 탄창', '이동 −6 %'),
        ('재장전 전술 / 빈', '1.4→1.9 / 2.2→2.7초 (feed→cooldown)', 'M4A1 · M16A4 사이', ''),
        ('반동 · 퍼짐', '위 0.55 · 좌우 ±0.25 / 서서 4.5 · 조준 0.11', 'M4A1 · M16A1 사이 (피스톤 → 조금 큼)', '')]
table(30, y1 + 40, rows, (300, 560, 480, 500))
img.save('/mnt/user-data/outputs/K2C1_분석.png'); print('ok')

"""나무 각목 — 2단계 연구 그림: 참고(LR 야구 방망이 비율 · 수치) ↔ 잠식 각목 안."""
import sys, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 20); FS = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 27); FT = ImageFont.truetype(FB, 36)
BG = (232, 228, 216); W, H = 1900, 1640
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
d.text((40, 18), '근접무기 연구 ① 나무 각목 — 참고 · 잠식 안 (2단계)', font=FT, fill=(25, 25, 25))
d.text((40, 66), '참고: LR Tactical 야구 방망이(두 손 둔기)의 길이 · 쥐는 법 · 수치만 참고 — 원작 모델 · 텍스처 · 동작 · 소리는 쓰지 않음. 각목 모델은 잠식이 새로 만듦', font=FS, fill=(120, 30, 30))
SC = 52; X0 = 150
def dim(x0, x1, y, t, up=False):
    d.line([(x0, y), (x1, y)], fill=(170, 30, 30), width=2)
    for x in (x0, x1): d.line([(x, y - 9), (x, y + 9)], fill=(170, 30, 30), width=2)
    bx = d.textbbox((0, 0), t, font=FS); tw = bx[2] - bx[0]; ty = y - 30 if up else y + 8
    d.rectangle([(x0 + x1) / 2 - tw / 2 - 4, ty - 2, (x0 + x1) / 2 + tw / 2 + 4, ty + 22], fill=(250, 248, 240)); d.text(((x0 + x1) / 2 - tw / 2, ty), t, font=FS, fill=(150, 20, 20))
# 참고: 원작 방망이 옆면
d.text((40, 110), '참고 — LR 야구 방망이 (길이 31.0 · 육각 단면 머리 2.0 / 손잡이 1.25 · 두 손)', font=FL, fill=(30, 30, 30))
VB = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)
im, s, c = render('/tmp/lrt/baseball_bat_geo.json', '/tmp/lrt_jar/assets/lrtactical/textures/melee/baseball_bat_uv.png', VB, W=1700, H=150, scale=SC,
                  hide=('camera', 'view', 'positioning', 'left', 'right'), bg=BG + (255,))
img.paste(im, (100, 150), im)
bx0 = 100 + 850 + (2.72 - c[0]) * SC; bx1 = 100 + 850 + (33.72 - c[0]) * SC
dim(bx0, bx1, 305, '31.0 (실물 약 84cm)')
# 잠식 각목 안 (가: 기본)
def plank(y0, L, a, tape, label, nails=False, cloth=False):
    x0 = X0; x1 = X0 + L * SC; h = a * SC
    d.rectangle([x0, y0, x1, y0 + h], fill=(176, 128, 78), outline=(70, 45, 25), width=2)
    for i in range(7):   # 나뭇결
        yy = y0 + h * (0.12 + 0.13 * i); d.line([(x0 + 4, yy), (x1 - 4, yy + (i % 3 - 1) * 3)], fill=(150, 104, 60), width=2)
    for kx in (0.62, 0.81):   # 옹이
        cx = x0 + L * SC * kx; d.ellipse([cx - 11, y0 + h * 0.35, cx + 11, y0 + h * 0.65], fill=(120, 80, 45), outline=(90, 58, 30))
    d.rectangle([x1 - 6, y0, x1, y0 + h], fill=(196, 150, 96))   # 톱으로 자른 끝면
    if tape:
        tx1 = x0 + tape * SC
        d.rectangle([x0, y0 - 2, tx1, y0 + h + 2], fill=(52, 52, 52) if not cloth else (150, 150, 140), outline=(30, 30, 30), width=2)
        for i in range(1, int(tape)):
            xx = x0 + i * SC; d.line([(xx, y0 - 2), (xx - 14, y0 + h + 2)], fill=(80, 80, 80) if not cloth else (120, 120, 110), width=2)
    if nails:
        for k in range(6):
            cx = x1 - SC * (0.8 + 0.9 * k); d.line([(cx, y0), (cx + 4, y0 - 22)], fill=(110, 110, 115), width=4); d.rectangle([cx - 5, y0 - 3, cx + 5, y0 + 3], fill=(90, 90, 95))
    d.text((40, y0 - 78), label, font=FL, fill=(30, 30, 30))
    dim(x0 + tape * SC + 20 if tape else x0, x1, y0 + h + 22, (f'나무 {L - tape:g} · 전체 {L:g} (약 {L * 2.7:.0f}cm)' if tape else f'전체 {L:g}'))
    if tape: dim(x0, x0 + tape * SC, y0 + h + 22, f'손잡이 감음 {tape:g}')
plank(460, 30.0, 1.65, 7.0, '잠식 안 (가) 기본 — 각목 그대로 + 손잡이 테이프 (길이 30 · 단면 1.65 정사각 = 약 4.5cm 각재)')
plank(680, 30.0, 1.65, 7.0, '잠식 안 (나) 못 박은 각목 — 끝 쪽에 못 6개 (피해 ↑, 내구도 ↓)', nails=True)
plank(900, 30.0, 1.65, 7.0, '잠식 안 (다) 천 조각 감은 손잡이 — 더 낡은 느낌', cloth=True)
# 단면 비교
d.text((40, 1050), '단면 비교 (같은 배율)', font=FL, fill=(30, 30, 30))
cx, cy = 200, 1180; r = 1.0 * SC * 1.6
pts = [(cx + r * np.cos(np.radians(a)), cy + r * np.sin(np.radians(a))) for a in range(0, 360, 60)]
d.polygon(pts, fill=(104, 120, 120), outline=(40, 40, 40)); d.text((cx - 80, cy + 95), '방망이 머리 육각 2.0', font=FS, fill=(30, 30, 30))
for i, (a, t) in enumerate(((1.65, '각목 4.5cm (1.65) — 추천'), (1.1, '얇은 각목 3cm (1.1)'), (1.65 * 1.33, '굵은 각재 6cm (2.2)'))):
    cx2 = 450 + i * 240; h = a * SC * 1.6
    d.rectangle([cx2 - h / 2, cy - h / 2, cx2 + h / 2, cy + h / 2], fill=(176, 128, 78), outline=(70, 45, 25), width=2)
    for k in range(1, 4): d.arc([cx2 - h * k / 6, cy - h * k / 6, cx2 + h * k / 6, cy + h * k / 6], 0, 360, fill=(150, 104, 60), width=2)   # 나이테
    d.text((cx2 - 110, cy + 95), t, font=FS, fill=(30, 30, 30))
# 수치표
tx = 1200; ty = 1050
d.text((tx, ty), '수치 — 참고(방망이) → 각목 안', font=FL, fill=(30, 30, 30))
rows = [('', '방망이(원작)', '각목 안(가)'), ('공격력', '12', '10'), ('왼쪽 휘두르기', '12 · 0.8초 · 4칸 110°', '10 · 0.8초 · 4칸 100°'),
        ('오른쪽 내리치기', '18 · 1.8초 · 4칸 60°', '15 · 1.7초 · 4칸 60°'), ('피해 시점', '7 / 12틱', '7 / 12틱'), ('이동속도', '−5%', '−3%'),
        ('내구도', '240', '120 (나무)'), ('마법부여', '8', '15 (나무)'), ('꺼내기/넣기', '1.2 / 0.7초', '1.0 / 0.6초')]
for i, r_ in enumerate(rows):
    yy = ty + 44 + i * 34
    for j, t in enumerate(r_):
        d.text((tx + [0, 180, 420][j], yy), t, font=FS if i else F, fill=(30, 30, 30) if i else (90, 30, 30))
    d.line([(tx, yy + 30), (tx + 680, yy + 30)], fill=(200, 196, 184))
d.text((40, 1430), '쥐는 법 · 동작(새로 만듦): 두 손으로 손잡이 아래쪽 · 왼쪽 클릭 = 좌우 번갈아 휘두르기 2종, 오른쪽 클릭 = 머리 위로 들어 내리치기, 꺼낼 때 어깨에 걸쳤다가 내림', font=F, fill=(30, 30, 30))
d.text((40, 1466), '소리(새로): 바닐라 나무 소리(wood hit / break) 조합 · 부서질 때 나무 쪼개지는 소리 + 조각 파티클', font=F, fill=(30, 30, 30))
d.text((40, 1502), '형식: LR Tactical 근접무기 (lrtactical:melee + MeleeWeaponId "encroach_gun:wood_plank") · 1인칭 = 잠식 fpanim · 슬롯 아이콘 TaCZ 방식', font=F, fill=(30, 30, 30))
d.text((40, 1538), '확인 필요: Epic Fight + Epic Arsenal 은 원작 무기 이름만 알아서, 새 각목에 어떤 동작이 붙는지는 게임 테스트로 확인', font=F, fill=(120, 30, 30))
img.save('/mnt/user-data/outputs/각목_연구.png'); print('ok')

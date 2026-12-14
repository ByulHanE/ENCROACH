# 굶주린 송곳니 기획표 그림 (12/12): 밤 사냥터 배치 (위에서) + 흐름
import math, random, sys
from PIL import Image, ImageDraw, ImageFont
FP = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
def f(n): return ImageFont.truetype(FP, n, index=1)
W, H = 2100, 1200
im = Image.new("RGB", (W, H), (20, 22, 26)); d = ImageDraw.Draw(im)
d.text((40, 22), "굶주린 송곳니 — 밤 사냥터 (기획표 그림 · 위에서 본 배치)", font=f(34), fill=(220, 190, 130))
random.seed(3)
CX, CY, S = 560, 640, 11            # 미끼 = 가운데, 1칸 = 11px
d.rectangle([60, 110, 1080, 1170], fill=(28, 40, 30))
for i in range(260):                 # 숲 · 덤불
    x, y = random.randint(70, 1070), random.randint(120, 1160)
    if (x - CX) ** 2 + (y - CY) ** 2 < (8 * S) ** 2: continue
    r = random.randint(6, 16); d.ellipse([x - r, y - r, x + r, y + r], fill=random.choice([(36, 56, 38), (42, 62, 40), (32, 50, 34)]))
d.ellipse([CX - 30 * S, CY - 30 * S, CX + 30 * S, CY + 30 * S], outline=(110, 120, 150), width=2)
d.text((CX + 20 * S, CY - 29 * S), "30칸: 들어오면 뿔나팔", font=f(18), fill=(150, 160, 190))
# 미끼
d.line([CX, CY - 14, CX, CY + 14], fill=(120, 90, 60), width=4); d.ellipse([CX - 9, CY - 20, CX + 9, CY - 4], fill=(170, 50, 50))
for i in range(8): a = random.random() * 6.28; d.point((CX + math.cos(a) * 18, CY - 14 + math.sin(a) * 12), fill=(30, 30, 30))
d.text((CX + 14, CY - 30), "고기 미끼", font=f(20), fill=(240, 150, 140))
# 덫: 깔때기 (몰이꾼 반대쪽 = 왼쪽 아래로 열린)
traps = []
for k in range(8):
    a = math.radians(150 + k * 13 + random.uniform(-4, 4)); r = random.uniform(9, 19) * S
    traps.append((CX + math.cos(a) * r, CY + math.sin(a) * r, k % 3 == 2))
for x, y, snare in traps:
    if snare:
        d.ellipse([x - 8, y - 8, x + 8, y + 8], outline=(210, 200, 160), width=3)
    else:
        d.polygon([(x - 9, y), (x, y - 9), (x + 9, y), (x, y + 9)], fill=(150, 150, 150), outline=(60, 60, 60))
        for t in range(-6, 7, 4): d.line([x + t, y - 3, x + t, y + 3], fill=(60, 60, 60), width=2)
    mx, my = x + random.choice([-1, 1]) * random.randint(22, 38), y + random.choice([-1, 1]) * random.randint(14, 30)
    d.line([mx, my - 10, mx, my + 6], fill=(140, 110, 70), width=3); d.ellipse([mx - 4, my - 12, mx + 4, my - 6], fill=(220, 210, 180))
d.text((CX - 30 * S + 6, CY + 21 * S), "덫 6~10개 — 깔때기 모양 (◆ 발덫 · ○ 올가미)", font=f(19), fill=(210, 200, 170))
d.text((CX - 30 * S + 6, CY + 23.5 * S), "막대 + 뼈 = 덫 표시 (2~4칸 근처에 덫)", font=f(19), fill=(220, 210, 180))
def man(x, y, col, lab, dx=14, dy=-12):
    d.ellipse([x - 10, y - 10, x + 10, y + 10], fill=col, outline=(0, 0, 0), width=2)
    if lab: d.text((x + dx, y + dy), lab, font=f(18), fill=col)
# 몰이꾼: 오른쪽 위에서 반원으로 다가옴 → 덫 쪽(왼쪽 아래)으로 밂
for k, a in enumerate([-40, -10, 20]):
    r = 24 * S; x = CX + math.cos(math.radians(a)) * r; y = CY + math.sin(math.radians(a)) * r
    man(x, y, (235, 150, 80), "몰이꾼 (깡통 두드림)" if k == 1 else "", 14, -12)
    d.line([x, y, x - math.cos(math.radians(a)) * 60, y - math.sin(math.radians(a)) * 60], fill=(235, 150, 80), width=3)
d.arc([CX - 26 * S, CY - 26 * S, CX + 26 * S, CY + 26 * S], -50, 30, fill=(235, 150, 80), width=3)
man(CX + 14 * S, CY - 22 * S, (255, 210, 90), "우두머리 (뿔나팔 · 대화)")
man(CX - 22 * S, CY + 10 * S, (150, 200, 120), "덫꾼 (숨어 기다림)", -60, 14)
man(CX - 20 * S, CY - 14 * S, (150, 200, 120), "")
man(CX - 36 * S, CY - 2 * S, (200, 170, 255), "사수 (덫 너머 길목)", -60, 16)
# 플레이어 + 밀리는 길
px, py = CX + 12 * S, CY + 2 * S
d.polygon([(px - 22, py), (px, py - 11), (px, py + 11)], fill=(120, 200, 255))
d.text((px - 10, py + 14), "플레이어", font=f(18), fill=(120, 200, 255))
for t in range(1, 9): d.line([px - 22 - t * 24, py + t * 2, px - 34 - t * 24, py + t * 2], fill=(120, 200, 255), width=3)
d.text((px - 230, py + 28), "← 덫 쪽으로 밀림", font=f(18), fill=(120, 200, 255))
# 오른쪽 흐름
X0, y = 1130, 100
def h(t):
    global y; d.text((X0, y), t, font=f(27), fill=(220, 190, 130)); y += 42
def li(t, col=(225, 225, 225)):
    global y; d.text((X0 + 12, y), t, font=f(21), fill=col); y += 32
h("언제 · 어디")
li("마크 2~3일마다 해 질 녘 · 플레이어에게서 80~150칸")
li("숲 · 들판 · 풀밭 (도로 · 건물 밖) · 붉은 달엔 안 생김")
li("해가 뜨면 걷어 감 (48칸 안에 아무도 없을 때)")
y += 8; h("사냥 흐름")
li("① 미끼 30칸 안 → 우두머리가 뿔나팔 (경고)")
li("② 몰이꾼이 깡통을 두드리며 반원으로 다가옴")
li("    8~12칸 거리에서 창을 겨누며 덫 쪽으로 밂")
li("③ 덫에 걸리면 → 전원이 둘러쌈 (3~5칸)")
li("④ 우두머리: '먹을 거 내놔' 대화", (255, 210, 120))
li("    내놓음 → 식량 · 물 40~60% 가져가고 풀어 줌", (150, 230, 150))
li("    흥정 → 굶주림 따라 덜 · 더 · 화냄", (255, 210, 120))
li("    거부 → 바로 덮침", (255, 130, 120))
li("⑤ 60초 넘게 안 걸리거나 덫 2개 넘게 부서지면 직접 덮침")
y += 8; h("약점 — 흩어짐")
li("불빛: 횃불 · 랜턴 · 모닥불 8칸 안 → 못 다가옴 · 움찔", (255, 220, 140))
li("    보급 신호탄 → 크게 흩어짐", (255, 220, 140))
li("큰 소리: 총소리 1발 사기 -10 · 폭발 -30", (255, 220, 140))
li("우두머리 쓰러짐 → 사기 -50 (갱단 공통)", (255, 220, 140))
li("덫 표시(끈 매듭 막대 · 뼈 무더기)를 보면 근처에 덫", (150, 230, 150))
li("웅크려 다가가면 숨은 덫이 더 멀리서 보임", (150, 230, 150))
y += 8; h("덫")
li("발덫: 피해 3 + 다리 · 3초 고정 · 우클릭 4번 / 웅크려 3초")
li("올가미: 2초 묶임 + 5초 느려짐")
im.save(sys.argv[1])

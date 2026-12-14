"""방역 봉쇄선 · 물린 상처 미리보기 (12/11) — python3 tools/quarantine/preview.py <출력폴더>
bite_preview.png: 모드 시민 스킨 위에 실제 상처 텍스처(겉 레이어 자리)를 겹친 앞모습 · HUD 잇자국 아이콘 · 상세 창 표시
blockade_preview.png: 봉쇄 구역 지도 · 검문소 배치(Blockade.build 와 같은 칸) · 검문 흐름"""
import os, sys
from PIL import Image, ImageDraw, ImageFont
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
TEX = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity")
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
def F(sz, b=False): return ImageFont.truetype(FB if b else FR, sz, index=1)
BG, PANEL, INK, DIM = (27, 29, 34), (38, 41, 48), (236, 232, 220), (150, 154, 160)

# ---------------------------------------------------------------- 물린 상처
skin = Image.open(os.path.join(TEX, "state/citizen_3.png")).convert("RGBA")
FRONT = {  # 부위: (기본 앞면, 겉 레이어 앞면, 그림 위치)
    "head": ((8, 8, 16, 16), (40, 8, 48, 16), (4, 0)),
    "body": ((20, 20, 28, 32), (20, 36, 28, 48), (4, 8)),
    "right_arm": ((44, 20, 48, 32), (44, 36, 48, 48), (0, 8)),
    "left_arm": ((36, 52, 40, 64), (52, 52, 56, 64), (12, 8)),
    "right_leg": ((4, 20, 8, 32), (4, 36, 8, 48), (4, 20)),
    "left_leg": ((20, 52, 24, 64), (4, 52, 8, 64), (8, 20)),
}
GEO = {"head": "head", "thorax": "body", "stomach": "body", "right_arm": "right_arm", "left_arm": "left_arm", "right_leg": "right_leg", "left_leg": "left_leg"}
def figure(bites, stage, armor=False, S=10):
    fig = Image.new("RGBA", (16, 32), (0, 0, 0, 0))
    for k, (b, o, (x, y)) in FRONT.items():
        fig.alpha_composite(skin.crop(b), (x, y)); fig.alpha_composite(skin.crop(o), (x, y))
    for part in bites:
        if armor and part in ("thorax", "stomach", "right_arm", "left_arm"): continue
        ov = Image.open(os.path.join(TEX, f"bite/{part}_{stage}.png")).convert("RGBA")
        b, o, (x, y) = FRONT[GEO[part]]
        fig.alpha_composite(ov.crop(o), (x, y))
    if armor:                                                             # 상의 장비(조끼)로 가림
        d = ImageDraw.Draw(fig)
        for (x0, y0, x1, y1) in ((4, 8, 11, 19), (0, 8, 3, 11), (12, 8, 15, 11)):
            d.rectangle([x0, y0, x1, y1], fill=(78, 86, 70, 255)); d.line([x0, y0, x1, y0], fill=(104, 114, 92, 255))
        d.rectangle([5, 10, 6, 12], fill=(62, 68, 56, 255)); d.rectangle([9, 10, 10, 12], fill=(62, 68, 56, 255))
    return fig.resize((16 * S, 32 * S), Image.NEAREST)

BITES = ["right_arm", "thorax", "left_leg"]
cards = [("생상처 (0~1일)", "fresh", False, "검문소: 즉시 사격"), ("딱지 (1~3일)", "scab", False, "검문소: 정밀 검사"),
         ("흉터 (3일~)", "scar", False, "감염 0 이면 통과"), ("붕대 감음", "bandage", False, "검문소: 정밀 검사"),
         ("생상처 + 상의 장비", "fresh", True, "벗으라고 요구 → 거부 = 적대")]
CW, CH = 210, 470
im = Image.new("RGB", (CW * len(cards) + 30, CH + 300), BG); d = ImageDraw.Draw(im)
d.text((18, 12), "물린 상처 (교상) — 오른팔 · 흉부 · 왼다리를 물린 시민 스킨 앞모습", font=F(22, True), fill=INK)
for i, (t, st, arm, rule) in enumerate(cards):
    x = 15 + i * CW
    d.rectangle([x + 4, 52, x + CW - 6, 52 + CH - 20], fill=PANEL)
    d.text((x + 16, 62), t, font=F(18, True), fill=INK)
    im.paste(figure(BITES, st, arm), (x + 25, 98), figure(BITES, st, arm))
    d.text((x + 16, 52 + CH - 52), rule, font=F(15), fill=(255, 140, 120) if "사격" in rule or "적대" in rule else (230, 200, 120) if "정밀" in rule else (150, 220, 160))
# HUD 아이콘 · 상세 창 표시 (BodyArt.bite · BodyScreen 태그와 같은 모양 · 색)
y0 = CH + 50
d.rectangle([15, y0, im.width - 15, im.height - 15], fill=PANEL)
d.text((30, y0 + 10), "부위 HUD 잇자국 (3×3 칸, 12배)", font=F(17, True), fill=INK)
d.text((560, y0 + 10), "[H] 상세 창 부위 줄", font=F(17, True), fill=INK)
SCR = (4, 12, 10)
def icon(x, y, st, band, s=12):
    d.rectangle([x - s, y - s, x + 4 * s, y + 4 * s], fill=(0, 0, 0))
    if band:
        d.rectangle([x - s, y, x + 4 * s - 1, y + 3 * s - 1], fill=(232, 226, 208)); d.rectangle([x - s, y + s, x + 4 * s - 1, y + 2 * s - 1], fill=(200, 192, 172)); return
    c = {1: (255, 74, 58), 2: (122, 42, 30), 3: (200, 154, 144)}[st]
    for (px, py) in ((0, 0), (2, 0), (0, 2), (1, 2), (2, 2)): d.rectangle([x + px * s, y + py * s, x + px * s + s - 1, y + py * s + s - 1], fill=c)
for k, (lab, st, band) in enumerate((("생상처 (깜빡임)", 1, False), ("딱지", 2, False), ("흉터", 3, False), ("붕대", 0, True))):
    x = 50 + k * 125
    d.rectangle([x - 22, y0 + 48, x + 70, y0 + 150], fill=SCR); icon(x, y0 + 70, st, band)
    d.text((x - 18, y0 + 160), lab, font=F(14), fill=DIM)
rows = [("오른팔", 0.55, [("가벼운 출혈", (255, 34, 24)), ("물림", (255, 34, 24))]), ("흉부", 0.8, [("딱지", (176, 80, 58))]),
        ("왼다리", 1.0, [("흉터", (200, 160, 152))]), ("복부", 0.9, [("붕대", (200, 160, 152))])]
for k, (name, r, tags) in enumerate(rows):
    y = y0 + 50 + k * 34
    d.rectangle([560, y - 4, im.width - 30, y + 24], fill=(18, 26, 22))
    d.text((570, y), name, font=F(15), fill=(92, 255, 138))
    for j in range(10): d.rectangle([640 + j * 11, y + 6, 648 + j * 11, y + 14], fill=(92, 255, 138) if j < round(r * 10) else (31, 90, 68))
    tx = 770
    for (t, c) in tags:
        w = int(d.textlength(t, font=F(14))) + 10
        d.rectangle([tx, y + 1, tx + w, y + 21], outline=c); d.text((tx + 5, y + 1), t, font=F(14), fill=c); tx += w + 6
d.text((560, y0 + 192), "부위에 마우스: \"물린 상처 — 생상처. 약 18분 뒤 딱지가 앉음\"", font=F(13), fill=DIM)
im.save(os.path.join(OUT, "bite_preview.png"))

# ---------------------------------------------------------------- 봉쇄선
W, H = 1500, 760
im = Image.new("RGB", (W, H), BG); d = ImageDraw.Draw(im)
d.text((18, 12), "방역 봉쇄선 — 반경 64칸 구역 · 검문소 4곳 · 순찰 분대 (기본값)", font=F(22, True), fill=INK)
# A. 구역 지도
cx, cy, R = 250, 400, 190
d.rectangle([20, 60, 480, H - 20], fill=PANEL); d.text((34, 70), "A. 구역 (위에서 본 모습)", font=F(17, True), fill=INK)
d.ellipse([cx - R, cy - R, cx + R, cy + R], fill=(52, 40, 40), outline=(220, 70, 60), width=3)
import math, random
rnd = random.Random(4)
for i in range(16):
    a, rr = rnd.uniform(0, 6.28), rnd.uniform(20, R - 25); x, y = cx + math.cos(a) * rr, cy + math.sin(a) * rr
    d.ellipse([x - 4, y - 4, x + 4, y + 4], fill=(150, 30, 40))
cps = []
for i in range(4):
    a = 0.5 + i * math.pi / 2; x, y = cx + math.cos(a) * R, cy + math.sin(a) * R; cps.append((x, y))
for i in range(4):
    x0, y0_ = cps[i]; x1, y1 = cps[(i + 1) % 4]
    d.line([x0 + (cx - x0) * 0.06, y0_ + (cy - y0_) * 0.06, x1 + (cx - x1) * 0.06, y1 + (cy - y1) * 0.06], fill=(120, 170, 110), width=2)
for i, (x, y) in enumerate(cps):
    d.rectangle([x - 11, y - 11, x + 11, y + 11], fill=(230, 230, 220), outline=(40, 40, 40), width=2); d.text((x - 5, y - 11), str(i + 1), font=F(15, True), fill=(30, 30, 30))
d.ellipse([cx - 40 - 6, cy + 30 - 6, cx - 40 + 6, cy + 30 + 6], fill=(90, 170, 255)); d.text((cx - 30, cy + 22), "나 (안에 갇힘)", font=F(14), fill=(150, 200, 255))
d.text((34, H - 120), "■ 검문소   ● 감염체 (안쪽에 계속 몰려듦)", font=F(14), fill=DIM)
d.text((34, H - 96), "초록 선 = 순찰 분대 (1분마다 다음 검문소로)", font=F(14), fill=(120, 170, 110))
d.text((34, H - 72), "빨간 원 = 봉쇄선. 검문 없이 넘다 병사 눈(32칸)에", font=F(14), fill=(220, 120, 110))
d.text((34, H - 52), "띄면 적대 · 안 보이면 몰래 통과", font=F(14), fill=(220, 120, 110))
# B. 검문소 칸 배치 (Blockade.build 그대로: 둘레 방향 t = −5..5, 안쪽 = 아래)
ox, oy, C = 520, 110, 30
d.rectangle([500, 60, 920, H - 20], fill=PANEL); d.text((514, 70), "B. 검문소 하나 (위에서, 한 칸 = 1블록)", font=F(17, True), fill=INK)
d.text((514, 96), "↑ 바깥", font=F(14), fill=DIM)
def cell(t, inn, col, lab=None, tc=(30, 30, 30)):
    x = ox + (t + 6) * C; y = oy + 30 + inn * C
    d.rectangle([x, y, x + C - 2, y + C - 2], fill=col)
    if lab: d.text((x + 6, y + 4), lab, font=F(14, True), fill=tc)
for inn in range(0, 8):
    for t in range(-6, 7): cell(t, inn, (70, 96, 60))
for t in range(-5, 6):
    if t == 0: cell(t, 0, (150, 140, 120), "▼")
    elif abs(t) == 1: cell(t, 0, (232, 120, 30))
    else: cell(t, 0, (176, 176, 170))
for t in range(2, 5): cell(t, 4, (214, 196, 140))
cell(-3, 3, (232, 120, 30))
cell(0, 2, (70, 96, 60), "경", (130, 180, 255)); cell(-1, 2, (70, 96, 60), "병", (255, 255, 255)); cell(3, 5, (70, 96, 60), "MG", (255, 230, 120))
x0, y0_ = ox + 6 * C + C // 2, oy + 30 + C // 2
ring = Image.new("RGBA", im.size, (0, 0, 0, 0)); ImageDraw.Draw(ring).ellipse([x0 - 5 * C, y0_ - 5 * C, x0 + 5 * C, y0_ + 5 * C], outline=(255, 220, 90, 255), width=2)
clip = Image.new("L", im.size, 0); ImageDraw.Draw(clip).rectangle([ox, oy + 30, ox + 13 * C, oy + 30 + 8 * C], fill=255)
im.paste(ring, (0, 0), Image.composite(ring.split()[3], Image.new("L", im.size, 0), clip)); d = ImageDraw.Draw(im)
d.text((514, oy + 30 + 8 * C + 6), "회색 = 방호벽(매끄러운 돌 + 반 블록)  주황 = 꼬깔", font=F(14), fill=DIM)
d.text((514, oy + 30 + 8 * C + 28), "모래색 = 모래주머니(기관총 자리)  ▼ = 1칸 통로", font=F(14), fill=DIM)
d.text((514, oy + 30 + 8 * C + 50), "노란 원 = 검사 시작 거리 5칸", font=F(14), fill=(255, 220, 90))
d.text((514, oy + 30 + 8 * C + 72), "블록은 빈칸·풀 자리에만 놓고, 해제 때 놓은 것만 치움", font=F(14), fill=DIM)
d.text((514, oy + 30 + 8 * C + 94), "↓ 안쪽 (구역 가운데)", font=F(14), fill=DIM)
# C. 검문 흐름
X = 940
d.rectangle([X, 60, W - 20, H - 20], fill=PANEL); d.text((X + 14, 70), "C. 검문 흐름", font=F(17, True), fill=INK)
steps = [("정지! 측정기 검사 (5초)", (230, 200, 120)), ("머리·상의·하의 장비가 있으면 → 벗으라고 요구 (15초)", (230, 200, 120)),
         ("   └ 안 벗음 · 검사 중 달아남 → 적대 (수배)", (255, 120, 100)), ("드러난 몸 + 측정기 판정", INK)]
y = 108
for t, c in steps:
    d.rectangle([X + 14, y, W - 34, y + 36], fill=(30, 33, 39)); d.text((X + 24, y + 7), t, font=F(15), fill=c); y += 46
table = [("감염 3단계 이상", "사격", (255, 110, 95)), ("생상처가 보임", "사격", (255, 110, 95)),
         ("딱지 · 붕대가 보임", "정밀 검사 5초 → 감염이면 사격, 아니면 통과", (230, 200, 120)),
         ("흉터 + 감염 1~2단계", "정밀 검사 → 사격", (230, 200, 120)), ("흉터 + 감염 0", "통과", (150, 220, 160)),
         ("상처 없음 + 감염 1~2단계", "통과 거부 (돌려보냄, 30초 뒤 다시)", (230, 200, 120)), ("깨끗함", "통과 → 봉쇄 끝까지 자유 출입", (150, 220, 160))]
for a, b, c in table:
    d.text((X + 24, y), "• " + a, font=F(15, True), fill=INK); d.text((X + 44, y + 22), "→ " + b, font=F(14), fill=c); y += 50
im.save(os.path.join(OUT, "blockade_preview.png"))
print("ok")

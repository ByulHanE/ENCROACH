"""캐러밴 상인 대화 · 임무 화면 미리보기 (기획 단계, 12/10) — 기존 거래 화면(EconScreens) 스타일: 녹슨 갈색 판 · 노랑 경고 띠 · 리벳 · 골판지 줄 · 마스킹 테이프."""
from PIL import Image, ImageDraw, ImageFont
import random
SC = 3
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
def F(sz, bold=False): return ImageFont.truetype(FB if bold else FR, sz * SC, index=1)
def H(c): c &= 0xFFFFFF; return ((c >> 16) & 255, (c >> 8) & 255, c & 255)
R = random.Random(3)
SKIN = Image.open("/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/state/trader_2.png").convert("RGBA")

def panel(W, Hh):
    im = Image.new("RGB", ((W + 40) * SC, (Hh + 40) * SC), (20, 22, 26)); d = ImageDraw.Draw(im)
    L, T = 20, 20
    def fill(x0, y0, x1, y1, c): d.rectangle([x0 * SC, y0 * SC, x1 * SC - 1, y1 * SC - 1], fill=H(c))
    fill(L - 3, T - 3, L + W + 3, T + Hh + 3, 0x1A1612); fill(L, T, L + W, T + Hh, 0x2E2822)
    for y in range(T, T + Hh, 4): fill(L, y, L + W, y + 2, 0x352E27)
    for _ in range(60):
        x, y = R.randrange(L, L + W - 4), R.randrange(T, T + Hh - 2); fill(x, y, x + 2 + R.randrange(3), y + 1 + R.randrange(2), 0x6B3F22)
    for (x0, y0, x1, y1) in ((L - 1, T - 1, L + W + 1, T), (L - 1, T + Hh, L + W + 1, T + Hh + 1), (L - 1, T - 1, L, T + Hh + 1), (L + W, T - 1, L + W + 1, T + Hh + 1)): fill(x0, y0, x1, y1, 0x6A4A2C)
    for c in ((L + 3, T + 3), (L + W - 6, T + 3), (L + 3, T + Hh - 6), (L + W - 6, T + Hh - 6)): fill(c[0], c[1], c[0] + 3, c[1] + 3, 0x8A8478)
    fill(L, T + 8, L + W, T + 16, 0xE0B020)
    for x in range(L - 8, L + W, 8):
        for j in range(8):
            x0, x1 = max(L, x + j), min(L + W, x + j + 4)
            if x1 > x0: fill(x0, T + 8 + j, x1, T + 9 + j, 0x141414)
    return im, d, fill, L, T

def text(d, x, y, s, c, sz=8, bold=False, shadow=False):
    if shadow: d.text(((x + 0.7) * SC, (y + 0.7) * SC), s, font=F(sz, bold), fill=(30, 26, 20))
    d.text((x * SC, y * SC), s, font=F(sz, bold), fill=H(c))

def portrait(im, x, y, size):
    face = SKIN.crop((8, 8, 16, 16)); hat = SKIN.crop((40, 8, 48, 16))
    face.alpha_composite(hat)
    im.paste(face.resize((size * SC, size * SC), Image.NEAREST), (x * SC, y * SC), face.resize((size * SC, size * SC), Image.NEAREST))

def rep_bar(d, fill, x, y, w, v, label):
    fill(x, y, x + w, y + 6, 0x1A1612)
    zones = [(-100, -60, 0x7A1E14), (-60, -30, 0xB0602A), (-30, 30, 0x8A8478), (30, 60, 0x5E8A3A), (60, 100, 0x3AA04A)]
    for a, b, c in zones: fill(x + 1 + int((a + 100) / 200 * (w - 2)), y + 1, x + 1 + int((b + 100) / 200 * (w - 2)), y + 5, c)
    mx = x + 1 + int((v + 100) / 200 * (w - 2)); fill(mx - 1, y - 2, mx + 2, y + 8, 0xF0E6C8)
    text(d, x, y + 8, label, 0xB0A68C, 6)

# ───────────── 1) 대화 화면
W, Hh = 330, 232
im, d, fill, L, T = panel(W, Hh)
text(d, L + 8, T + 19, "▣ 캐러밴 상인 — 대화", 0xF0E6C8, 8, True, True)
text(d, L + 8, T + 31, "캐러밴 상인 박도현", 0xB0A68C, 7)
text(d, L + W - 70, T + 22, "배급표 37장", 0xFFE08A, 7, True)
fill(L + 8, T + 46, L + 60, T + 98, 0x1A1612); fill(L + 9, T + 47, L + 59, T + 97, 0x4A3A30)
portrait(im, L + 10, T + 48, 48)
fill(L + 66, T + 46, L + W - 8, T + 98, 0xC9B98C)                                   # 말풍선 (마스킹 테이프 종이)
fill(L + 66, T + 46, L + W - 8, T + 48, 0xB3A47A)
text(d, L + 72, T + 50, "\"어서 와. 총은 내려놓고 얘기하자고.", 0x2A2018, 8)
text(d, L + 72, T + 62, " 요즘 길이 험해서 물건값이 좀 올랐어.", 0x2A2018, 8)
text(d, L + 72, T + 74, " 일거리도 몇 개 있고.\"", 0x2A2018, 8)
rep_bar(d, fill, L + 8, T + 104, W - 16, 18, "국가 세력 평판  +18  (중립 — 다음 단계 '신뢰' +30)")
opts = [("1.  물건 좀 보자.", "상점 열기", 0x1E1610, False), ("2.  일거리 있어?", "임무 3개 · 진행 중 1개", 0x1E1610, False),
        ("3.  요즘 소식 있어?", "잡담 · 소문", 0x1E1610, False), ("4.  [?] 배낭에 그린 그 화살표는 뭐야?", "숨겨진 이야기", 0x5A3A8A, False),
        ("5.  가진 거 다 내놔.", "약탈 — 호위와 바로 전투", 0x7A1E14, True), ("6.  됐어, 간다.", "", 0x4A3828, False)]
y = T + 124
for i, (a, b, c, red) in enumerate(opts):
    fill(L + 8, y, L + W - 8, y + 16, 0x6A2A22 if red else (0x8B6B45 if i % 2 == 0 else 0x84643F))
    fill(L + 8, y + 15, L + W - 8, y + 16, 0x5E4628)
    if i == 1: fill(L + 8, y, L + W - 8, y + 15, 0xA0805A)
    text(d, L + 14, y + 3, a, 0xF0D0C0 if red else c, 8, True)
    if b: text(d, L + W - 12 - len(b) * 5.6, y + 4, b, 0xE8B0A0 if red else 0x4A3828, 7)
    y += 18
im.save("/home/claude/encroach/tools/caravan/out/dialog_main.png")

# ───────────── 2) 임무 화면
W, Hh = 330, 236
im, d, fill, L, T = panel(W, Hh)
text(d, L + 8, T + 19, "▣ 캐러밴 상인 — 일거리", 0xF0E6C8, 8, True, True)
text(d, L + 8, T + 31, "동시에 2개까지 · 다음 장(아무 캐러밴 장터)에서 보고", 0xB0A68C, 7)
cw = (W - 18) // 2
for side, (lab, cx) in enumerate((("이번 장 일거리", L + 6), ("맡은 일", L + 12 + cw))):
    fill(cx + cw // 2 - 34, T + 45, cx + cw // 2 + 34, T + 56, 0xC9B98C); text(d, cx + cw // 2 - 26, T + 46, lab, 0x2A2018, 7, True)
quests = [("잃어버린 짐 회수", "습격당한 짐수레 · 북동쪽 230칸", "배급표 34 · 평판 +8", 0), ("부산물 수집", "오염 분비샘 4개", "배급표 22 · 평판 +4", 1), ("약 배달", "고농축 해독제 → 생존자 · 남쪽 160칸", "배급표 20 · 평판 +6", 0)]
y = T + 60
for i, (n, dsc, rw, _) in enumerate(quests):
    fill(L + 6, y, L + 6 + cw, y + 44, 0x8B6B45 if i % 2 == 0 else 0x84643F); fill(L + 6, y + 43, L + 6 + cw, y + 44, 0x5E4628)
    text(d, L + 10, y + 3, n, 0x1E1610, 8, True); text(d, L + 10, y + 15, dsc, 0x4A3828, 6); text(d, L + 10, y + 27, rw, 0x2E6E2A, 7, True)
    fill(L + 6 + cw - 30, y + 27, L + 6 + cw - 4, y + 39, 0x3A5A2A); text(d, L + 6 + cw - 27, y + 28, "맡기", 0xE8F0D8, 7, True)
    y += 47
cx = L + 12 + cw; y = T + 60
fill(cx, y, cx + cw, y + 44, 0x8B6B45); fill(cx, y + 43, cx + cw, y + 44, 0x5E4628)
text(d, cx + 4, y + 3, "길 안내 · 호위", 0x1E1610, 8, True); text(d, cx + 4, y + 15, "마감 때 상인을 다음 지점까지 지킴", 0x4A3828, 6)
fill(cx + 4, y + 28, cx + cw - 40, y + 33, 0x4A3A30)
text(d, cx + 4, y + 34, "마감 뒤 시작", 0x4A3828, 6)
fill(cx + cw - 34, y + 27, cx + cw - 4, y + 39, 0x6A2A22); text(d, cx + cw - 31, y + 28, "포기", 0xF0D0C0, 7, True)
y += 47
fill(cx, y, cx + cw, y + 44, 0x84643F); fill(cx, y + 43, cx + cw, y + 44, 0x5E4628)
text(d, cx + 4, y + 3, "실종된 호위 찾기", 0x1E1610, 8, True); text(d, cx + 4, y + 15, "호위의 유품 1/1 · 완료!", 0x2E6E2A, 6)
fill(cx + 4, y + 28, cx + cw - 40, y + 33, 0x3AA04A)
fill(cx + cw - 34, y + 27, cx + cw - 4, y + 39, 0x3A5A2A); text(d, cx + cw - 31, y + 28, "보고", 0xE8F0D8, 7, True)
text(d, L + 8, T + Hh - 14, "평판 +30 '신뢰'부터 보상 +20% · 평판 -30 '불신'이면 일을 안 줌", 0xB0A68C, 6)
im.save("/home/claude/encroach/tools/caravan/out/dialog_quests.png")

# 나란히
a = Image.open("/home/claude/encroach/tools/caravan/out/dialog_main.png"); b = Image.open("/home/claude/encroach/tools/caravan/out/dialog_quests.png")
s = Image.new("RGB", (a.width + b.width, max(a.height, b.height)), (20, 22, 26)); s.paste(a, (0, 0)); s.paste(b, (a.width, 0))
s = s.resize((s.width * 2 // 3, s.height * 2 // 3), Image.LANCZOS); s.save("/home/claude/encroach/tools/caravan/out/dialog_mock.png"); print(s.size)

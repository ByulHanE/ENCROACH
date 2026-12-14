"""캐러밴 상인 대화 — '실제 대화처럼' (12/10 2안): 대화 기록이 위로 쌓이고(상인 왼쪽 · 나 오른쪽 말풍선), 상인 말은 한 글자씩 나오며,
아래에는 내가 할 '대사'를 고름 (메뉴 이름 대신). 기존 거래 화면 스타일 그대로."""
from PIL import Image, ImageDraw, ImageFont
import random
SC = 3
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
def F(sz, bold=False): return ImageFont.truetype(FB if bold else FR, int(sz * SC), index=1)
def H(c): return ((c >> 16) & 255, (c >> 8) & 255, c & 255)
R = random.Random(5)
SKIN = Image.open("/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/state/trader_2.png").convert("RGBA")
STEVE = Image.new("RGBA", (8, 8), (0, 0, 0, 0))
for y in range(8):
    for x in range(8): STEVE.putpixel((x, y), (60, 40, 28, 255) if y < 2 else (190, 140, 105, 255))
for x in (1, 2, 5, 6): STEVE.putpixel((x, 4), (240, 240, 240, 255))
for x in (2, 5): STEVE.putpixel((x, 4), (60, 90, 160, 255))
for x in range(2, 6): STEVE.putpixel((x, 6), (120, 70, 60, 255))

def screen(W, Hh, title, sub):
    im = Image.new("RGB", ((W + 40) * SC, (Hh + 40) * SC), (20, 22, 26)); d = ImageDraw.Draw(im)
    L, T = 20, 20
    def fill(x0, y0, x1, y1, c):
        if x1 > x0 and y1 > y0: d.rectangle([int(x0 * SC), int(y0 * SC), int(x1 * SC) - 1, int(y1 * SC) - 1], fill=H(c))
    fill(L - 3, T - 3, L + W + 3, T + Hh + 3, 0x1A1612); fill(L, T, L + W, T + Hh, 0x2E2822)
    for y in range(T, T + Hh, 4): fill(L, y, L + W, y + 2, 0x352E27)
    for _ in range(70):
        x, y = R.randrange(L, L + W - 4), R.randrange(T, T + Hh - 2); fill(x, y, x + 2 + R.randrange(3), y + 1 + R.randrange(2), 0x6B3F22)
    for (x0, y0, x1, y1) in ((L - 1, T - 1, L + W + 1, T), (L - 1, T + Hh, L + W + 1, T + Hh + 1), (L - 1, T - 1, L, T + Hh + 1), (L + W, T - 1, L + W + 1, T + Hh + 1)): fill(x0, y0, x1, y1, 0x6A4A2C)
    for c in ((L + 3, T + 3), (L + W - 6, T + 3), (L + 3, T + Hh - 6), (L + W - 6, T + Hh - 6)): fill(c[0], c[1], c[0] + 3, c[1] + 3, 0x8A8478)
    fill(L, T + 8, L + W, T + 16, 0xE0B020)
    for x in range(L - 8, L + W, 8):
        for j in range(8):
            x0, x1 = max(L, x + j), min(L + W, x + j + 4)
            fill(x0, T + 8 + j, x1, T + 9 + j, 0x141414)
    t = lambda x, y, s, c, sz=8, b=False: d.text((x * SC, y * SC), s, font=F(sz, b), fill=H(c))
    t(L + 8, T + 19, title, 0xF0E6C8, 8, True); t(L + 8, T + 30, sub, 0xB0A68C, 6.5)
    return im, d, fill, t, L, T

def face(im, img, x, y, s):
    f = img.resize((s * SC, s * SC), Image.NEAREST); im.paste(f, (x * SC, y * SC), f)
def merchant_face():
    f = SKIN.crop((8, 8, 16, 16)); f.alpha_composite(SKIN.crop((40, 8, 48, 16))); return f

def bubble(fill, t, im, x, y, w, lines, who, typing=False, me=False):
    h = 8 + 10 * len(lines)
    if me:
        fill(x, y, x + w, y + h, 0x4A5A3A); fill(x, y + h - 1, x + w, y + h, 0x2E3A24)
        for i, s in enumerate(lines): t(x + 5, y + 3 + i * 10, s, 0xE8F0D8, 7.5)
        face(im, STEVE, x + w + 3, y, 14)
    else:
        face(im, merchant_face(), x - 17, y, 14)
        fill(x, y, x + w, y + h, 0xC9B98C); fill(x, y, x + w, y + 2, 0xB3A47A); fill(x, y + h - 1, x + w, y + h, 0x8E7F5C)
        for i, s in enumerate(lines): t(x + 5, y + 3 + i * 10, s, 0x2A2018, 7.5)
        if typing: fill(x + 5 + 6.2 * len(lines[-1]) * 0.98, y + 3 + (len(lines) - 1) * 10 + 1, x + 9 + 6.2 * len(lines[-1]) * 0.98, y + 3 + (len(lines) - 1) * 10 + 9, 0x2A2018)
    t(x + (w - 30 if me else 0), y - 8, who, 0x8A8070, 5.5)
    return y + h + 12

W, Hh = 340, 300
im, d, fill, t, L, T = screen(W, Hh, "▣ 박도현 — 캐러밴 상인", "평판 +18 중립 · 배급표 37장 · 처음 만난 지 3번째 장")
fill(L + 6, T + 40, L + W - 6, T + 196, 0x262019)                                     # 대화 기록 칸
fill(L + W - 10, T + 44, L + W - 8, T + 192, 0x4A3A30); fill(L + W - 10, T + 150, L + W - 8, T + 192, 0x8A7A68)   # 스크롤
y = T + 52
y = bubble(fill, t, im, L + 28, y, 230, ["또 왔군, 스티브. 저번에 짐 찾아 준 거 잘 썼어.", "오늘은 해독제가 좀 들어왔는데."], "박도현")
y = bubble(fill, t, im, L + W - 200, y, 160, ["혹시 내가 도울 일 있어?"], "나", me=True)
y = bubble(fill, t, im, L + 28, y, 280, ["…있긴 하지. 남쪽 다리 건너다 수레 하나를 털렸어.", "화물 꾸러미 세 개만 찾아다 주면 34장 쳐줄게.", "놈들이 아직 근처에 있을 거야. 조심하"], "박도현", typing=True)
# 고르기
fill(L + 6, T + 200, L + W - 6, T + 201, 0x6A4A2C)
t(L + 10, T + 204, "대답 고르기  (1~4 · 클릭 · Space 로 말 빨리 넘기기)", 0xB0A68C, 6)
opts = [("1", "맡을게. 다리 남쪽 어디쯤이야?", 0x1E1610, 0x8B6B45), ("2", "다른 일은 없어?", 0x1E1610, 0x84643F),
        ("3", "그 꾸러미 안엔 뭐가 들었는데?", 0x1E1610, 0x8B6B45), ("4", "생각 좀 해 볼게. 물건이나 보자.", 0x1E1610, 0x84643F)]
yy = T + 214
for i, (k, s, c, bg) in enumerate(opts):
    fill(L + 8, yy, L + W - 8, yy + 16, bg); fill(L + 8, yy + 15, L + W - 8, yy + 16, 0x5E4628)
    if i == 0: fill(L + 8, yy, L + W - 8, yy + 15, 0xA0805A); t(L + W - 22, yy + 3, "◀", 0x1E1610, 7)
    t(L + 12, yy + 3, k + ".", 0x6A4A2C, 8, True); t(L + 24, yy + 3, s, c, 8, True)
    yy += 18
im.save("out/dialog_talk.png")

# 2) 약탈 직전 장면
im, d, fill, t, L, T = screen(W, 210, "▣ 박도현 — 캐러밴 상인", "평판 +18 중립 · 호위 2명이 지켜보는 중")
fill(L + 6, T + 40, L + W - 6, T + 132, 0x262019)
y = T + 52
y = bubble(fill, t, im, L + W - 200, y, 160, ["가진 거 전부 내려놔."], "나", me=True)
y = bubble(fill, t, im, L + 28, y, 260, ["…농담이지? 뒤에 저 친구들 안 보여?", "지금 돌아서면 못 들은 걸로 할게."], "박도현")
t(L + 10, T + 136, "대답 고르기", 0xB0A68C, 6)
opts = [("1", "농담 아니야. 수레 열어.", 0xF0D0C0, 0x6A2A22, "약탈 — 호위와 바로 전투"), ("2", "…그래, 농담이었어.", 0x1E1610, 0x84643F, "물러남")]
yy = T + 146
for k, s, c, bg, tag in opts:
    fill(L + 8, yy, L + W - 8, yy + 16, bg); fill(L + 8, yy + 15, L + W - 8, yy + 16, 0x5E4628)
    t(L + 12, yy + 3, k + ".", 0xE8B0A0 if bg == 0x6A2A22 else 0x6A4A2C, 8, True); t(L + 24, yy + 3, s, c, 8, True)
    t(L + W - 12 - len(tag) * 5.4, yy + 4, tag, 0xE8B0A0 if bg == 0x6A2A22 else 0x4A3828, 6.5)
    yy += 18
im.save("out/dialog_rob.png")
a = Image.open("out/dialog_talk.png"); b = Image.open("out/dialog_rob.png")
s = Image.new("RGB", (a.width + b.width, a.height), (20, 22, 26)); s.paste(a, (0, 0)); s.paste(b, (a.width, 0))
s = s.resize((s.width * 2 // 3, s.height * 2 // 3), Image.LANCZOS); s.save("out/dialog_mock2.png"); print(s.size)

"""기계 창 미리보기 (MachineScreen.java 와 같은 자리 · 색) — 2배 확대"""
from PIL import Image, ImageDraw, ImageFont
S = 3
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 9 * S, index=1)
def c(h): return ((h >> 16) & 255, (h >> 8) & 255, h & 255, (h >> 24) & 255)
EDGE, PANEL, HI, LO, SLOT, SLO, SHI = 0xFF141518, 0xFF3A3E44, 0xFF52575E, 0xFF2A2D31, 0xFF202226, 0xFF101113, 0xFF5A5F66
CAT = {"e": 0xFF2A5AB8, "s": 0xFF4E8A3A, "d": 0xFFA8382E, "p": 0xFFC0862A, "r": 0xFF2E8E8A}
def screen(title, cat, slots_in, slots_out, fluid=None, prog=None, rpm=64, state=("작동 중", 0xFF9CF07A), store=None, info=None, extra=None, iy=84, under=None):
    H = iy + 82
    im = Image.new("RGBA", (176 * S, H * S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    def f(x0, y0, x1, y1, col): d.rectangle([x0 * S, y0 * S, x1 * S - 1, y1 * S - 1], fill=c(col))
    def t(x, y, s, col, shadow=False):
        if shadow: d.text(((x + 1) * S, (y + 1) * S - 3), s, font=FONT, fill=(40, 40, 40))
        d.text((x * S, y * S - 3), s, font=FONT, fill=c(col))
    def tw(s): return d.textlength(s, font=FONT) / S
    f(0, 0, 176, H, EDGE); f(1, 1, 175, H - 1, PANEL); f(1, 1, 175, 2, HI); f(1, 1, 2, H - 1, HI); f(174, 2, 175, H - 1, LO); f(2, H - 2, 175, H - 1, LO)
    f(2, 2, 174, 15, CAT[cat]); f(2, 15, 174, 16, 0xFF1E1F22)
    for bx in (4, 169):
        for by in (H - 7,): f(bx, by, bx + 3, by + 3, 0xFF6A6F76); f(bx + 1, by + 1, bx + 2, by + 2, 0xFF2A2D31)
    f(7, iy - 3, 169, iy - 2, LO)
    def slot(x, y, out=False):
        x -= 1; y -= 1
        if out: f(x - 2, y - 2, x + 20, y + 20, 0xFF6A5A2A); f(x - 1, y - 1, x + 19, y + 19, 0xFF2A2516)
        f(x, y, x + 18, y + 18, SLO); f(x + 1, y + 1, x + 18, y + 18, SHI); f(x + 1, y + 1, x + 17, y + 17, SLOT)
    if under: under(f, t)
    for (x, y) in slots_in: slot(x, y)
    for (x, y) in slots_out: slot(x, y, True)
    for (x, y) in (store or []): slot(x, y)
    for r in range(3):
        for k in range(9): slot(8 + k * 18, iy + r * 18)
    for k in range(9): slot(8 + k * 18, iy + 58)
    if fluid:
        amt, cap, col = fluid; gx, gy, gh = 13, 17, 54
        f(gx, gy, gx + 18, gy + gh, SLO); f(gx + 1, gy + 1, gx + 17, gy + gh - 1, 0xFF15171A)
        fh = round((gh - 2) * amt / cap)
        f(gx + 1, gy + gh - 1 - fh, gx + 17, gy + gh - 1, col); f(gx + 1, gy + gh - 1 - fh, gx + 17, gy + gh - fh, col | 0xFF404040)
        for k in range(1, 5): f(gx + 12, gy + k * gh // 5, gx + 17, gy + k * gh // 5 + 1, 0xFFC8CCD0)
    if prog is not None:
        for (fr, col) in ((1, 0xFF1A1B1E), (prog, 0xFFF0A040)):
            w = round(24 * fr)
            for i in range(w):
                h = 3 if i < 16 else 7 - (i - 16)
                if h > 0: f(78 + i, 36 + 8 - h, 79 + i, 36 + 8 + h, col)
    if info:
        px, pw = info["x"], info["w"]; py, ph = 20, 52
        f(px, py, px + pw, py + ph, SLO); f(px + 1, py + 1, px + pw - 1, py + ph - 1, 0xFF0E1A14)
        for yy in range(py + 2, py + ph - 1, 3): f(px + 1, yy, px + pw - 1, yy + 1, 0xFF112018)
        ly = py + 5
        for i, l in enumerate(info["lines"]):
            t(px + (pw - tw(l)) / 2, ly, l, 0xFF7CF0A0); ly += 14 if info.get("big") and i == 0 else 11
        t(px + (pw - tw(state[0])) / 2, py + 41, state[0], state[1])
    else:
        t(176 - 8 - tw(state[0]), iy - 12, state[0], state[1])
    if extra: extra(f, t)
    t(6, 4, title, 0xFFFFFFFF, True)
    rs = f"{rpm} FE" if isinstance(rpm, str) else f"{rpm} RPM"; t(176 - 6 - tw(rs), 4, rs, state[1], True)
    t(8, iy - 12, "소지품", 0xFFD8DCE0)
    # 아이템 자리 표시 (색 점)
    return im

shots = [
    screen("대형 조리솥", "s", [(30 + (i % 2) * 18, 17 + (i // 2) * 18) for i in range(5)], [(116, 35)], prog=0.45, rpm=64),
    screen("전기 용광로", "e", [(44, 35)], [(116, 35)], prog=0.7, rpm="4.2k", state=("작동 중", 0xFF9CF07A)),
    screen("무선 송전기", "e", [], [], rpm="3.8k", info={"x": 8, "w": 160, "lines": ["채널: 빨간색", "256 FE/t", "염료로 우클릭 = 채널"]}),
]
W = 176 * S
sheet = Image.new("RGBA", (W * 3 + 40, 166 * S + 20), (30, 32, 36, 255))
for i, im in enumerate(shots): sheet.paste(im, (10 + i * (W + 10), 10), im)
sheet.save("/mnt/user-data/outputs/Create_기계_창_미리보기.png")

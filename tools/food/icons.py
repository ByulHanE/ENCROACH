"""잠식 음식 아이콘 16×16 (손으로 찍듯 픽셀 단위). python3 tools/food/icons.py → textures/item/*.png + /tmp/food_icons.png 미리보기"""
from PIL import Image
import os, math
OUT = "/home/claude/encroach/src/main/resources/assets/encroach/textures/item"
OUTL = (38, 30, 28, 255)

def H(h, a=255):
    h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))

class C:
    def __init__(s): s.im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); s.p = s.im.load()
    def px(s, x, y, c):
        if 0 <= x < 16 and 0 <= y < 16 and c: s.p[x, y] = c if len(c) == 4 else c + (255,)
    def get(s, x, y): return s.p[x, y] if 0 <= x < 16 and 0 <= y < 16 else (0, 0, 0, 0)
    def rect(s, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): s.px(x, y, c)
    def hline(s, x0, x1, y, c): s.rect(x0, y, x1, y, c)
    def vline(s, x, y0, y1, c): s.rect(x, y0, x, y1, c)
    def pts(s, lst, c):
        for x, y in lst: s.px(x, y, c)
    def ellipse(s, cx, cy, rx, ry, c):
        for y in range(16):
            for x in range(16):
                if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1: s.px(x, y, c)
    def outline(s, c=OUTL):
        """바깥 테두리: 투명 칸 중 불투명 칸과 맞닿은 곳을 어두운 색으로"""
        src = [[s.get(x, y)[3] > 0 for x in range(16)] for y in range(16)]
        for y in range(16):
            for x in range(16):
                if src[y][x]: continue
                if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src[y + dy][x + dx] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    s.px(x, y, c)
    def save(s, name): s.im.save(f"{OUT}/{name}.png")

# ───────────────────────────────── 통조림 (세로 원통)
TIN = [H("6d737a"), H("9aa1a8"), H("c9ced3"), H("eef1f3"), H("b3b9bf"), H("868c93"), H("5c6168")]
def can(c, label, lab_dark, lab_light, art=None, top_open=False, x0=4, x1=11, y0=3, y1=14):
    w = x1 - x0 + 1
    for x in range(x0, x1 + 1):
        t = (x - x0) / (w - 1)
        shade = TIN[min(6, int(t * 6.99))]
        # 금속 위·아래 테 + 라벨
        for y in range(y0 + 1, y1 + 1): c.px(x, y, shade)
        lab = label if 0.15 < t < 0.7 else (lab_light if t <= 0.15 else lab_dark)
        if t < 0.08: lab = mix(lab_dark, label, 0.5)
        for y in range(y0 + 3, y1 - 1): c.px(x, y, lab)
    # 테두리 홈 (가로 줄)
    for x in range(x0, x1 + 1):
        c.px(x, y0 + 2, mix(c.get(x, y0 + 2), (40, 40, 40, 255), 0.35))
        c.px(x, y1 - 1, mix(c.get(x, y1 - 1), (40, 40, 40, 255), 0.35))
    # 윗면 (타원 느낌)
    c.hline(x0 + 1, x1 - 1, y0, TIN[3] if not top_open else TIN[1])
    c.hline(x0 + 1, x1 - 1, y0 + 1, TIN[2])
    c.px(x0 + 2, y0 + 1, TIN[3]); c.px(x1 - 2, y0 + 1, TIN[1])
    if art: art(c)
    c.outline()

def tuna(c):
    can(c, H("2f6fb0"), H("1d4a7a"), H("5d9ad6"))
    blue_w = H("e8f1f8")
    c.hline(6, 8, 7, blue_w); c.hline(5, 9, 8, blue_w); c.hline(6, 8, 9, blue_w)                  # 물고기 몸
    c.px(10, 7, blue_w); c.px(10, 9, blue_w); c.px(10, 8, H("bcd6ec"))                          # 꼬리
    c.px(6, 8, H("1d4a7a")); c.hline(5, 10, 11, H("f2c14e"))                          # 눈 + 노란 띠
def beans(c):
    can(c, H("a8432c"), H("6e2a1c"), H("cf6a4c"))
    for x, y in [(5, 8), (7, 7), (9, 8), (6, 9), (8, 9), (7, 10)]: c.px(x, y, H("e9d39b")); c.px(x + 1, y, H("c9a86a"))
    c.hline(5, 10, 6, H("f3e6c4"))
def meat(c):
    can(c, H("7a2430"), H("4e1520"), H("a53a48"))
    c.rect(5, 7, 9, 9, H("e7a3a0")); c.hline(5, 9, 7, H("f5c9c4")); c.px(6, 8, H("c97b7a")); c.px(8, 9, H("c97b7a"))
    c.hline(5, 10, 11, H("e8c25a"))
def peaches(c):
    can(c, H("e08a2e"), H("a85a16"), H("f3b066"))
    c.pts([(6, 8), (7, 7), (8, 7), (9, 8), (6, 9), (7, 9), (8, 9), (9, 9), (7, 10), (8, 10)], H("ffd08a"))
    c.px(8, 8, H("ffe6b8")); c.px(8, 6, H("4f8a2a")); c.px(9, 6, H("6fae3a"))

def empty_can(c):
    x0, x1, y0, y1 = 4, 11, 5, 14
    for x in range(x0, x1 + 1):
        t = (x - x0) / (x1 - x0)
        for y in range(y0 + 1, y1 + 1): c.px(x, y, TIN[min(6, int(t * 6.99))])
    c.hline(x0, x1, y0 + 1, TIN[0]); c.hline(x0 + 1, x1 - 1, y0 + 2, H("3c3f44"))            # 열린 속
    for x in range(x0 + 1, x1): c.px(x, y0 + 1, H("2b2d31"))
    c.pts([(9, 4), (10, 3), (11, 2), (10, 4), (11, 3), (12, 2)], TIN[3]); c.px(12, 1, TIN[2])  # 들린 뚜껑
    c.hline(x0, x1, y1 - 1, mix(TIN[1], (40, 40, 40, 255), .3))
    c.pts([(6, 9), (7, 10), (9, 8)], H("8a5a3a"))                                         # 녹 자국
    c.outline()

# ───────────────────────────────── 포장 식량
def mre(c):
    body, dark, light = H("8a7a52"), H("5f5336"), H("a99a6c")
    c.rect(3, 3, 12, 13, body)
    for x in range(3, 13): c.px(x, 2, light if x % 2 else body); c.px(x, 14, dark if x % 2 else body)   # 열봉합 톱니
    c.vline(3, 3, 13, light); c.vline(12, 3, 13, dark)
    c.rect(5, 6, 10, 8, H("3d3524")); c.hline(6, 9, 7, H("d8cfa8"))                     # 글자 띠
    c.hline(5, 10, 10, H("6b5e3d")); c.hline(5, 8, 11, H("6b5e3d"))
    c.px(11, 4, H("c4b787"))
    c.outline()
def hardtack(c):
    bag, bd, bl = H("6e7a48"), H("4c5530"), H("8f9c62")
    c.rect(2, 6, 9, 14, bag); c.vline(2, 6, 14, bl); c.vline(9, 6, 14, bd)
    for x in range(2, 10): c.px(x, 5, bl if x % 2 else bag)
    c.rect(4, 9, 7, 11, H("e6d7a6"))
    for (x0, y0) in [(9, 3), (11, 7), (8, 10)]:                                       # 건빵 세 조각
        c.rect(x0, y0, x0 + 3, y0 + 2, H("d9a95e")); c.hline(x0, x0 + 3, y0, H("ecc584")); c.hline(x0, x0 + 3, y0 + 2, H("b07d3a"))
        c.px(x0 + 1, y0 + 1, H("8e5f26")); c.px(x0 + 2, y0 + 1, H("8e5f26"))
    c.outline()
def energy_bar(c):
    wrap, wd, wl = H("2f8a5a"), H("1d5c3a"), H("57b583")
    for i in range(9):                                                                   # 대각선 막대 (두께 3)
        x, y = 3 + i, 11 - i
        c.px(x, y, wl); c.px(x + 1, y, wrap); c.px(x + 1, y + 1, wrap); c.px(x, y + 1, wrap); c.px(x + 1, y + 2, wd); c.px(x + 2, y + 1, wd)
    for i in range(2, 7): c.px(4 + i, 11 - i, H("f2e27a"))                              # 노란 줄
    c.pts([(1, 12), (2, 12), (2, 13), (2, 14), (3, 13)], H("b9c2c7"))                     # 양 끝 크림프
    c.pts([(12, 2), (13, 2), (13, 1), (14, 1), (12, 3)], H("b9c2c7"))
    c.outline()
def bottle(c, liquid, cap, band, label_mark):
    c.rect(6, 1, 9, 2, cap); c.hline(6, 9, 2, mix(cap, (0, 0, 0, 255), .3))
    c.rect(6, 3, 9, 4, mix(liquid, (255, 255, 255, 255), .35))
    c.rect(5, 5, 10, 5, mix(liquid, (255, 255, 255, 255), .2))
    c.rect(4, 6, 11, 14, liquid)
    c.vline(5, 6, 14, mix(liquid, (255, 255, 255, 255), .55)); c.vline(11, 6, 14, mix(liquid, (0, 0, 0, 255), .25))
    c.rect(4, 9, 11, 11, band); c.vline(11, 9, 11, mix(band, (0, 0, 0, 255), .3))
    if label_mark: label_mark(c)
    c.hline(5, 10, 14, mix(liquid, (0, 0, 0, 255), .15))
    c.outline()
def bottled_water(c):
    bottle(c, H("a9d6ef", 230), H("2a63b8"), H("2a7fd0"), lambda c: (c.px(7, 10, H("ffffff")), c.px(8, 10, H("cfe9ff"))))
def slim_can(c, body, dark, light, art):
    for x in range(5, 11):
        t = (x - 5) / 5
        col = light if t < .25 else (body if t < .7 else dark)
        for y in range(3, 15): c.px(x, y, col)
    c.hline(6, 9, 2, TIN[3]); c.hline(5, 10, 3, TIN[2]); c.hline(5, 10, 14, TIN[1]); c.px(8, 2, TIN[0])
    art(c); c.outline()
def energy_drink(c):
    slim_can(c, H("23272b"), H("121417"), H("3c4248"),
             lambda c: c.pts([(8, 5), (7, 6), (7, 7), (8, 7), (9, 7), (8, 8), (8, 9), (7, 10), (7, 11)], H("9cf23c")))
def soda_can(c):
    def art(c):
        for x, y in [(4, 11), (5, 10), (6, 10), (7, 9), (8, 9), (9, 8), (10, 7), (11, 7)]: c.px(x, y, H("f4f1ea")); c.px(x, y + 1, H("d8d4cc"))
        c.px(7, 5, H("ffd25a")); c.px(8, 5, H("ffd25a"))
    for x in range(4, 12):
        t = (x - 4) / 7
        col = H("e0544a") if t < .2 else (H("c8302a") if t < .7 else H("8f1d19"))
        for y in range(4, 15): c.px(x, y, col)
    c.hline(5, 10, 3, TIN[2]); c.hline(4, 11, 4, TIN[1]); c.hline(4, 11, 14, TIN[1]); c.px(8, 3, TIN[0]); c.px(6, 3, TIN[3])
    art(c); c.outline()

# ───────────────────────────────── 생활 음식
def cup_noodle(c, cooked=False):
    # 종이컵: 위가 넓고 아래가 좁음
    for y in range(4 if not cooked else 6, 15):
        k = (y - 4) / 10
        xl, xr = 3 + round(k * 1.6), 12 - round(k * 1.6)
        for x in range(xl, xr + 1):
            t = (x - xl) / max(1, xr - xl)
            c.px(x, y, H("f3efe6") if t < .7 else H("cfc9bd"))
        c.px(xl, y, H("ffffff"))
    for y in range(9, 12):
        k = (y - 4) / 10; xl, xr = 3 + round(k * 1.6), 12 - round(k * 1.6)
        for x in range(xl, xr + 1): c.px(x, y, H("d23a2e") if x < xr - 1 else H("9e2620"))
    c.hline(6, 9, 10, H("ffd15c"))
    if not cooked:
        c.hline(3, 12, 3, H("e7e2d7")); c.hline(2, 13, 4, H("d8d2c5")); c.px(13, 3, H("e7e2d7")); c.px(14, 2, H("e7e2d7"))   # 뚜껑 + 손잡이
        c.px(7, 3, H("d23a2e")); c.px(8, 3, H("d23a2e"))
    else:
        c.hline(3, 12, 5, H("8a5a2a"))                                                       # 국물
        for x in [4, 6, 8, 10]: c.px(x, 5, H("f2d47a")); c.px(x + 1, 4, H("e8c25e"))           # 면
        c.px(7, 4, H("5a9a3a")); c.px(9, 5, H("d0573a"))                                      # 파·고기
        c.pts([(11, 1), (12, 2), (13, 3), (12, 1), (13, 2), (14, 3)], H("c9a46a"))            # 젓가락
    c.outline()
    if cooked: c.pts([(5, 2), (5, 1), (6, 0), (8, 2), (9, 1), (9, 0)], H("ffffff", 150))     # 김 (테두리 없이)
def potato_chips(c):
    bag, dark, light = H("e8b82e"), H("b4861a"), H("f7d867")
    for y in range(3, 14):
        bulge = 1 if 5 <= y <= 11 else 0
        c.hline(4 - bulge, 11 + bulge, y, bag); c.px(4 - bulge, y, light); c.px(11 + bulge, y, dark)
    for x in range(4, 12): c.px(x, 2, H("c9cfd4") if x % 2 else H("9aa1a8")); c.px(x, 14, H("c9cfd4") if x % 2 else H("9aa1a8"))
    c.rect(4, 6, 11, 7, H("c0392b")); c.hline(4, 11, 6, H("e05a4a"))
    c.ellipse(8, 10.5, 2.2, 1.6, H("f6dd8a")); c.px(7, 10, H("d9b25a")); c.px(9, 11, H("d9b25a"))
    c.outline()
def chocolate_bar(c):
    choc, cd, cl = H("6b3a1f"), H("4a2614"), H("8a5230")
    c.rect(1, 6, 8, 10, choc)                                                            # 벗겨진 초콜릿 (칸 나뉨)
    for x in (3, 6): c.vline(x, 6, 10, cd)
    c.hline(1, 8, 8, cd)
    for x in (1, 4, 7): c.px(x, 6, cl); c.px(x, 9, cl)
    c.rect(1, 5, 2, 5, choc); c.px(1, 5, cl)                                            # 베어 문 자국 위로 조각
    c.rect(8, 5, 9, 11, H("d9dde0")); c.vline(9, 5, 11, H("aab0b5"))                     # 은박
    c.rect(10, 5, 14, 11, H("c0302c")); c.hline(10, 14, 5, H("e05a50")); c.hline(10, 14, 11, H("8f1c1e"))   # 포장지
    c.hline(11, 13, 8, H("f2d47a")); c.px(12, 7, H("f2d47a"))
    c.px(15, 5, H("c0302c")); c.px(15, 11, H("8f1c1e"))
    c.outline()
def sliced_bread(c):
    crust, crust_d, inner = H("b8732f"), H("8a5220"), H("f3dfae")
    c.rect(2, 6, 13, 13, crust)
    c.ellipse(4.5, 6, 2.6, 2.4, crust); c.ellipse(8, 5.5, 2.6, 2.6, crust); c.ellipse(11.5, 6, 2.6, 2.4, crust)
    for x in (5, 8, 11): c.vline(x, 5, 13, crust_d)                                         # 자른 금
    c.rect(2, 12, 13, 13, crust_d)
    c.pts([(3, 5), (7, 4), (10, 4)], H("d9944c"))
    c.rect(1, 8, 4, 14, inner); c.vline(1, 8, 14, H("fff1cc")); c.hline(1, 4, 14, H("d9c08a"))   # 앞에 떨어진 한 조각
    c.vline(4, 8, 14, crust); c.hline(1, 4, 7, crust); c.px(2, 10, H("e2c98f")); c.px(3, 12, H("e2c98f"))
    c.outline()
def rice_ball(c):
    rice, rd, rl = H("f4f1e8"), H("cfc8b6"), H("ffffff")
    for y in range(2, 14):
        half = (y - 2) * 0.55
        for x in range(round(7.5 - half), round(8.5 + half)):
            c.px(x, y, rice)
    c.vline(7, 2, 3, rl)
    for y in range(9, 14):
        half = (y - 2) * 0.55
        c.px(round(8.5 + half) - 1, y, rd)
    c.rect(5, 9, 10, 13, H("1f2a22")); c.hline(5, 10, 9, H("33443a")); c.px(6, 11, H("3e5546"))   # 김
    c.pts([(6, 6), (9, 7), (8, 4)], rd)
    c.outline()

# ───────────────────────────────── 요리 (그릇·샌드위치)
BOWL = [H("4a2c16"), H("6b4123"), H("8a5a32"), H("a06c3e")]
def bowl(c, soup, soup_d, bits):
    c.ellipse(8, 8, 6.5, 2.3, soup)
    for y in range(9, 14):
        half = 6.5 - (y - 9) * 0.9
        for x in range(round(8 - half), round(8 + half)):
            t = (x - (8 - half)) / (2 * half)
            c.px(x, y, BOWL[3] if t < .2 else (BOWL[2] if t < .6 else BOWL[1]))
    c.hline(6, 9, 14, BOWL[0])
    c.hline(2, 13, 8, mix(soup, soup_d, .4))
    for x in range(2, 14): c.px(x, 9, BOWL[3] if x < 9 else BOWL[2])                         # 그릇 입술
    for x, y, col in bits: c.px(x, y, col)
    c.outline()
def meat_stew(c):
    bowl(c, H("7a4320"), H("5a2f15"), [(5, 7, H("c9752e")), (6, 7, H("e08c3a")), (9, 7, H("9a3b2e")), (10, 7, H("b8473a")),
                                     (7, 8, H("e8b04a")), (11, 8, H("e08c3a")), (4, 8, H("9a3b2e")), (8, 6, H("5f8f2e"))])
    c.pts([(6, 4), (6, 3), (7, 2), (10, 4), (10, 3), (9, 2)], H("ffffff", 130))
def bean_soup(c):
    bowl(c, H("b8662e"), H("8a4a20"), [(5, 7, H("efe0b0")), (7, 7, H("efe0b0")), (9, 8, H("efe0b0")), (11, 7, H("efe0b0")),
                                     (6, 8, H("d9c387")), (8, 7, H("e3542e")), (10, 7, H("6f9a34"))])
    c.pts([(7, 4), (8, 3), (8, 2)], H("ffffff", 130))
def scrap_stew(c):
    bowl(c, H("c8321e"), H("8a1d12"), [(4, 8, H("f2d47a")), (5, 7, H("f2d47a")), (6, 8, H("f2d47a")), (7, 7, H("f2d47a")),
                                     (9, 7, H("e8a3a0")), (10, 7, H("e8a3a0")), (10, 8, H("c97b7a")), (11, 8, H("5a9a3a")),
                                     (8, 8, H("efe0b0")), (12, 8, H("d23a2e")), (6, 6, H("3a6e2a"))])
    c.pts([(5, 4), (6, 3), (6, 2), (9, 4), (10, 3), (10, 2), (8, 1)], H("ffffff", 130))
def tuna_sandwich(c):
    # 삼각 샌드위치 두 쪽 (식빵 테두리 + 속)
    def tri(ox, oy, flip):
        for y in range(9):
            for x in range(y + 1):
                xx = ox + (x if not flip else -x); yy = oy + y
                c.px(xx, yy, H("f2dfae"))
        for y in range(9):
            xx = ox + (y if not flip else -y); c.px(xx, oy + y, H("c08040"))
        c.hline(min(ox, ox + (8 if not flip else -8)), max(ox, ox + (8 if not flip else -8)), oy + 8, H("c08040"))
    tri(2, 5, False)
    c.pts([(3, 9), (4, 10), (5, 11), (4, 11), (6, 12), (3, 11)], H("e8d39a"))
    for y in range(6, 14): c.px(2, y, H("b0703a"))
    for i, (x, y) in enumerate([(4, 12), (5, 12), (6, 12), (7, 12), (8, 12)]): c.px(x, y, H("7fae4a") if i % 2 else H("e0b8a0"))  # 상추·참치
    tri(13, 2, True)
    c.pts([(12, 6), (11, 7), (10, 8), (12, 8)], H("e0b8a0")); c.pts([(11, 9), (9, 9), (12, 9)], H("7fae4a"))
    c.outline()

# ───────────────────────────────── 도구·상한 음식
def camp_stove(c):
    body, bd, bl = H("3d4248"), H("25292d"), H("5c636b")
    c.rect(1, 9, 14, 13, body); c.hline(1, 14, 9, bl); c.hline(1, 14, 13, bd); c.vline(14, 9, 13, bd)
    c.rect(2, 7, 13, 8, H("6f767e")); c.hline(2, 13, 7, H("9aa1a8"))                          # 상판
    c.ellipse(7.5, 6.5, 4.5, 1.6, H("1c1f22")); c.ellipse(7.5, 6.5, 2.4, 0.9, H("8f969d"))       # 버너
    for x in (3, 7, 12): c.vline(x, 4, 6, H("b9c0c6"))                                        # 냄비 받침
    c.px(3, 4, H("dde2e6")); c.px(12, 4, H("dde2e6"))
    c.rect(11, 10, 12, 12, H("c8302a")); c.px(11, 10, H("e86a5a"))                             # 손잡이(노브)
    c.rect(2, 10, 8, 12, H("d8a72c")); c.hline(2, 8, 10, H("f2c95a")); c.hline(3, 7, 11, H("3d4248"))   # 가스통 덮개
    c.pts([(6, 5), (8, 5), (7, 4)], H("4fa8ff", 200)); c.px(7, 5, H("bfe3ff", 220))            # 파란 불꽃
    c.outline()
def spoiled_food(c):
    base, dark, mold = H("6f6a3a"), H("4a4626"), H("9fb07a")
    c.ellipse(8, 10, 6, 4, base)
    c.ellipse(7, 8.5, 4, 2.5, mix(base, mold, .3))
    for x, y in [(4, 9), (6, 8), (10, 10), (11, 8), (8, 11), (5, 12), (9, 7)]: c.px(x, y, mold); c.px(x + 1, y, H("c8d6a2"))
    for x, y in [(3, 11), (7, 12), (12, 11), (9, 9)]: c.px(x, y, dark)
    c.pts([(6, 10), (10, 12)], H("4e2f4a"))                                                  # 검보라 곰팡이
    c.outline()
    c.pts([(11, 2), (12, 3)], H("1a1a1a")); c.px(12, 2, H("c9d6e0", 200)); c.px(10, 3, H("c9d6e0", 200))   # 파리
    c.pts([(4, 4), (5, 3)], H("1a1a1a")); c.pts([(8, 5), (9, 4)], H("88a058", 150))            # 악취

# ───────────────────────────────── 조리도구·재료·가스버너 요리
def cooking_pot(c):
    body, bd, bl = H("9aa1a8"), H("6d737a"), H("c9ced3")
    c.ellipse(8, 5, 6, 1.8, H("3c3f44"))                                                     # 속
    for y in range(6, 14):
        for x in range(2, 14):
            t = (x - 2) / 11
            c.px(x, y, bl if t < .2 else (body if t < .65 else bd))
    c.hline(2, 13, 5, bl); c.hline(1, 14, 6, H("dde2e6")); c.hline(3, 12, 14, bd)
    c.rect(0, 7, 1, 8, H("3d4248")); c.rect(14, 7, 15, 8, H("3d4248"))                        # 손잡이
    c.hline(3, 12, 10, mix(body, (0, 0, 0, 255), .15))
    c.outline()
def frying_pan(c):
    c.ellipse(6.5, 9, 5.5, 3.6, H("2a2d31"))
    c.ellipse(6.5, 8.6, 4.4, 2.6, H("3d4248")); c.pts([(4, 7), (5, 7), (6, 7)], H("5c636b"))
    for i in range(5): c.px(11 + i, 7 - i // 2, H("1c1f22")); c.px(11 + i, 8 - i // 2, H("3d2a1e"))   # 손잡이
    c.pts([(15, 4), (15, 5)], H("3d2a1e"))
    c.hline(2, 11, 12, H("1c1f22"))
    c.outline()
def butane_canister(c):
    for x in range(5, 11):
        t = (x - 5) / 5
        col = H("f2f0ea") if t < .3 else (H("e2ded4") if t < .75 else H("b8b4aa"))
        for y in range(3, 15): c.px(x, y, col)
    c.rect(5, 7, 10, 11, H("e0742e")); c.vline(5, 7, 11, H("f2954e")); c.vline(10, 7, 11, H("a8501c"))
    c.pts([(7, 9), (8, 9)], H("ffffff"))
    c.hline(6, 9, 2, TIN[2]); c.hline(7, 8, 1, TIN[3]); c.px(8, 0, TIN[1]); c.hline(5, 10, 14, TIN[1])  # 노즐
    c.outline()
def rice_bag(c):
    bag, bd = H("f1eee6"), H("c9c3b4")
    for y in range(3, 15):
        w = 5 if y > 4 else 4
        c.hline(8 - w, 7 + w, y, bag); c.px(7 + w, y, bd)
    c.hline(5, 10, 2, H("d8d2c5")); c.px(7, 1, H("b8732f")); c.px(8, 1, H("b8732f"))       # 끈
    c.rect(4, 7, 11, 11, H("2a63b8")); c.hline(4, 11, 7, H("4f86d6"))
    c.pts([(6, 9), (7, 9), (8, 9), (9, 9), (7, 10), (8, 10)], H("ffffff"))
    c.outline()
def flour_bag(c):
    bag, bd = H("e8dcc0"), H("bfae86")
    c.rect(3, 4, 12, 14, bag); c.vline(12, 4, 14, bd); c.vline(3, 4, 14, H("f6eedb"))
    for x in range(3, 13): c.px(x, 3, bd if x % 2 else bag)
    c.rect(4, 8, 11, 11, H("c0392b")); c.hline(5, 10, 9, H("f6eedb"))
    c.pts([(6, 6), (9, 6), (7, 13)], H("ffffff"))
    c.outline()
def cooking_oil(c):
    oil = H("e8c23a", 230)
    c.rect(6, 1, 9, 2, H("2f8a3a")); c.rect(6, 3, 9, 4, mix(oil, (255, 255, 255, 255), .3))
    for y in range(5, 15):
        c.hline(4, 11, y, oil)
    c.vline(5, 5, 14, H("f7e48a", 230)); c.vline(11, 5, 14, H("b8901c", 230))
    c.rect(4, 8, 11, 11, H("2f8a3a")); c.pts([(7, 9), (8, 9), (7, 10)], H("f7e48a"))
    c.outline()
def onion(c):
    c.ellipse(8, 9.5, 5, 4.8, H("c98a3a"))
    c.ellipse(7, 8.5, 3, 3, H("dba25a"))
    for y in range(6, 14): c.px(8, y, H("a86a24"))
    c.pts([(8, 3), (8, 4), (7, 2), (9, 2)], H("5a9a3a")); c.pts([(8, 14)], H("e8dcb0"))
    c.outline()
def sausage(c):
    for i in range(10):
        x, y = 3 + i, 11 - i * 0.7
        c.ellipse(x + .5, y + .5, 1.8, 1.8, H("b8543a"))
    for i in range(1, 9, 2): c.px(3 + i, int(10 - i * 0.7), H("d97a5a"))
    c.pts([(2, 13), (13, 3)], H("e8d39a"))
    c.outline()
def instant_ramen(c):
    bag = H("e8742e")
    c.rect(2, 3, 13, 13, bag)
    for x in range(2, 14): c.px(x, 2, H("c9cfd4") if x % 2 else H("9aa1a8")); c.px(x, 14, H("c9cfd4") if x % 2 else H("9aa1a8"))
    c.vline(2, 3, 13, H("f29a5a")); c.vline(13, 3, 13, H("b8501c"))
    c.ellipse(8, 9, 3.6, 2.6, H("f2d47a"))
    for x in range(5, 11, 2): c.px(x, 8, H("d9b25a")); c.px(x + 1, 10, H("d9b25a"))
    c.rect(4, 4, 11, 5, H("c0392b")); c.hline(5, 10, 4, H("ffd25a"))
    c.outline()
def plate(c, bits):
    c.ellipse(8, 10, 7, 3.6, H("e8eef0")); c.ellipse(8, 10, 5, 2.4, H("f8fbfc"))
    c.hline(3, 12, 13, H("b9c2c7"))
    for x, y, col in bits: c.px(x, y, col)
    c.outline()
def fried_egg(c):
    c.ellipse(8, 9.5, 6.5, 4.4, H("f6f2e6")); c.ellipse(9, 9, 2.4, 2.2, H("f2b322")); c.px(8, 8, H("ffe08a"))
    c.pts([(3, 9), (13, 11), (6, 13)], H("e0cfa0"))
    c.outline()
def fried_sausage(c):
    plate(c, [(x, y, H("b8543a")) for x, y in [(5, 9), (6, 9), (7, 9), (8, 9), (6, 11), (7, 11), (8, 11), (9, 11), (10, 10), (11, 10)]] +
             [(6, 8, H("d97a5a")), (7, 10, H("d97a5a")), (9, 9, H("e8c25a")), (10, 9, H("e8c25a")), (5, 11, H("f2e6b8"))])
def pancake(c):
    c.ellipse(8, 9.5, 6.5, 4.2, H("d9a95e")); c.ellipse(8, 9, 5.3, 3.2, H("e8c27a"))
    for x, y in [(5, 8), (9, 7), (11, 10), (7, 11)]: c.px(x, y, H("6fae3a")); c.px(x + 1, y, H("8fce5a"))
    for x, y in [(6, 10), (10, 9)]: c.px(x, y, H("b8732f"))
    c.outline()
def grilled_spam(c):
    plate(c, [(x, y, H("d98a80")) for x in range(4, 12) for y in (8, 9)] + [(x, 10, H("b85a50")) for x in range(4, 12)] +
             [(5, 8, H("7a3a2a")), (8, 8, H("7a3a2a")), (11, 8, H("7a3a2a")), (6, 9, H("7a3a2a")), (9, 9, H("7a3a2a"))])
def mixed_stir_fry(c):
    plate(c, [(4, 9, H("8a5a2a")), (5, 8, H("6fae3a")), (6, 9, H("d0573a")), (7, 8, H("f2d47a")), (8, 9, H("8a5a2a")), (9, 8, H("b8543a")),
              (10, 9, H("6fae3a")), (11, 9, H("f2d47a")), (6, 10, H("8a5a2a")), (8, 10, H("d0573a")), (10, 10, H("8a5a2a")), (7, 9, H("a86a3a"))])

ICONS = {
    "canned_tuna": tuna, "canned_beans": beans, "canned_meat": meat, "canned_peaches": peaches, "empty_can": empty_can,
    "mre": mre, "hardtack": hardtack, "energy_bar": energy_bar, "bottled_water": bottled_water, "energy_drink": energy_drink,
    "cup_noodle": lambda c: cup_noodle(c, False), "cooked_cup_noodle": lambda c: cup_noodle(c, True),
    "potato_chips": potato_chips, "chocolate_bar": chocolate_bar, "soda_can": soda_can, "sliced_bread": sliced_bread, "rice_ball": rice_ball,
    "meat_stew": meat_stew, "bean_soup": bean_soup, "scrap_stew": scrap_stew, "tuna_sandwich": tuna_sandwich,
    "camp_stove": camp_stove, "spoiled_food": spoiled_food,
    "cooking_pot": cooking_pot, "frying_pan": frying_pan, "butane_canister": butane_canister, "rice_bag": rice_bag, "flour_bag": flour_bag,
    "cooking_oil": cooking_oil, "onion": onion, "sausage": sausage, "instant_ramen": instant_ramen,
    "cooked_rice": lambda c: bowl(c, H("f4f1e8"), H("cfc8b6"), [(5, 7, H("ffffff")), (8, 7, H("ffffff")), (10, 8, H("e8e2d0")), (6, 8, H("e8e2d0"))]),
    "cooked_ramen": lambda c: (bowl(c, H("c8642e"), H("8a3a1a"), [(x, 7 + (x % 2), H("f2d47a")) for x in range(3, 13)] + [(6, 6, H("5a9a3a")), (10, 7, H("5a9a3a"))]),
                               c.pts([(6, 4), (6, 3), (7, 2), (10, 4), (10, 3), (9, 2)], H("ffffff", 130))),
    "egg_ramen": lambda c: (bowl(c, H("c8642e"), H("8a3a1a"), [(x, 7 + (x % 2), H("f2d47a")) for x in range(3, 13)] + [(7, 7, H("f6f2e6")), (8, 7, H("f2b322")), (9, 7, H("f6f2e6")), (8, 6, H("f6f2e6")), (10, 6, H("5a9a3a"))]),
                            c.pts([(6, 4), (6, 3), (7, 2)], H("ffffff", 130))),
    "fish_soup": lambda c: (bowl(c, H("d8b88a"), H("a88a5a"), [(5, 7, H("f2e6d8")), (6, 7, H("f2e6d8")), (9, 8, H("e8a088")), (10, 7, H("e8a088")), (7, 8, H("5a9a3a")), (11, 8, H("d9a95e"))]),
                            c.pts([(7, 4), (8, 3), (8, 2)], H("ffffff", 130))),
    "mixed_stew": lambda c: (bowl(c, H("6a5a3a"), H("4a3a20"), [(4, 7, H("c9752e")), (6, 8, H("6fae3a")), (8, 7, H("9a3b2e")), (10, 8, H("efe0b0")), (11, 7, H("d23a2e")), (7, 6, H("f2d47a"))]),
                             c.pts([(6, 4), (6, 3), (7, 2)], H("ffffff", 120))),
    "fried_rice": lambda c: bowl(c, H("e8c27a"), H("b8904a"), [(4, 7, H("f2b322")), (6, 8, H("6fae3a")), (8, 7, H("d0573a")), (10, 8, H("f2b322")), (11, 7, H("6fae3a")), (7, 6, H("f6f2e6")), (9, 6, H("f6f2e6"))]),
    "fried_egg": fried_egg, "fried_sausage": fried_sausage, "pancake": pancake, "grilled_spam": grilled_spam, "mixed_stir_fry": mixed_stir_fry,
}
if __name__ == "__main__":
    sheet = Image.new("RGBA", (6 * 180, ((len(ICONS) + 5) // 6) * 200), (139, 139, 139, 255))
    from PIL import ImageDraw
    d = ImageDraw.Draw(sheet)
    for i, (n, f) in enumerate(ICONS.items()):
        c = C(); f(c); c.save(n)
        big = c.im.resize((160, 160), Image.NEAREST)
        x, y = (i % 6) * 180 + 10, (i // 6) * 200 + 10
        sheet.paste(big, (x, y), big); d.text((x, y + 165), n, fill=(0, 0, 0))
    sheet.save("/tmp/food_icons.png"); print(len(ICONS), "icons")

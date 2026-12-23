"""물린 상처 텍스처 (12/11) — python3 tools/quarantine/make_bite_tex.py
스킨 겉 레이어 자리(모자 · 재킷 · 소매 · 바지) UV 에 부위별 잇자국 · 딱지 · 흉터 · 붕대를 찍은 64×64 투명 PNG 28장.
팔 앞면은 얇은 팔(3칸)에도 맞게 왼쪽 3칸 안에만 찍음. 색은 통합 문서 2-1 팔레트(감염 진홍 · 상처 생살)."""
import os
from PIL import Image
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
OUT = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/bite")
os.makedirs(OUT, exist_ok=True)
# 부위: (잇자국 왼위 x, y), (붕대 줄 y, x0, x1)
PART = {
    "head":      ((41, 13), (13, 32, 64)),
    "thorax":    ((24, 37), (38, 16, 40)),
    "stomach":   ((21, 43), (43, 16, 40)),
    "right_arm": ((44, 42), (42, 40, 56)),
    "left_arm":  ((52, 58), (58, 48, 64)),
    "right_leg": ((5, 42),  (42, 0, 16)),
    "left_leg":  ((5, 58),  (58, 0, 16)),
}
D, R, H = (82, 18, 27, 255), (193, 43, 40, 255), (213, 48, 44, 255)       # 구멍 · 생살 · 젖은 빛
S, s = (74, 26, 20, 255), (110, 42, 30, 255)                               # 딱지
P, p = (200, 154, 144, 230), (176, 127, 120, 200)                          # 흉터
B, b, st = (232, 226, 211, 255), (200, 192, 172, 255), (160, 32, 26, 255)  # 붕대 · 그늘 · 배어 나온 피
FRESH = [[D, None, D], [R, H, R], [D, R, D], [None, R, None]]
SCAB = [[S, None, S], [s, S, s], [S, None, S]]
SCAR = [[P, None, P], [None, p, None], [P, None, P]]
def stamp(img, x0, y0, pat):
    for dy, row in enumerate(pat):
        for dx, c in enumerate(row):
            if c: img.putpixel((x0 + dx, y0 + dy), c)
n = 0
for key, ((mx, my), (by, bx0, bx1)) in PART.items():
    for stage, pat in (("fresh", FRESH), ("scab", SCAB), ("scar", SCAR)):
        im = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); stamp(im, mx, my, pat)
        im.save(os.path.join(OUT, f"{key}_{stage}.png")); n += 1
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for x in range(bx0, bx1):
        im.putpixel((x, by), B); im.putpixel((x, by + 1), b if x % 3 else B)
    im.putpixel((mx + 1, by), st)                                          # 상처 위에 밴 핏자국 한 점
    im.save(os.path.join(OUT, f"{key}_bandage.png")); n += 1
print("ok", n)

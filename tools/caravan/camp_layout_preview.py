"""캠프 전체 배치 미리보기 (CaravanEvents.LAYOUT 과 같은 칸) — 입구(북쪽)가 화면 앞."""
import sys, json
sys.path.insert(0, "/home/claude/encroach/tools/electric"); sys.path.insert(0, "/home/claude/encroach/tools/caravan")
from blockmodel import render, RES
from PIL import Image, ImageDraw, ImageFont
import camp_models as CM
LAYOUT = [(0, 0, "caravan_awning"), (-1, -1, "caravan_display_crate_a"), (1, -1, "caravan_display_crate_b"), (2, 2, "caravan_cart"),
          (-2, 2, "caravan_campfire"), (-2, -2, "caravan_lantern_pole"), (3, -3, "caravan_banner")]
B = {b.name: b for b in (CM.cart(), CM.awning(), CM.display("a"), CM.display("b"), CM.lantern(False), CM.drumfire(), CM.banner())}
ms = []
for lx, lz, n in LAYOUT:
    b = B[n]; dy = 16 if n in ("caravan_banner", "caravan_awning") else 0
    ms.append(({"elements": b.els, "textures": b.ext}, b.T.img(), (lx * 16, dy, lz * 16)))
# 땅 (7×7 흙 판) — 간단한 판 모델
import numpy as np
g = Image.new("RGBA", (16, 16), (96, 84, 62, 255)); d = ImageDraw.Draw(g)
for i in range(0, 16, 4): d.line([(0, i), (15, i)], fill=(88, 76, 56, 255))
ground = {"elements": [{"from": [-56, -0.01, -56], "to": [72, 0, 72], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#t"}}}]}
img = render([(ground, g, (0, 0, 0))] + ms, S=4, W=200, H=150)
font = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 26, index=1)
out = Image.new("RGB", (img.width, img.height + 60), (48, 52, 58)); out.paste(img, (0, 50), img)
ImageDraw.Draw(out).text((14, 10), "캐러밴 캠프 배치 (7×7칸 · 상인은 차양 아래, 호위는 입구 양쪽)", font=font, fill=(255, 230, 150))
bb = out.getbbox(); out.save("/home/claude/encroach/tools/caravan/out/camp_layout.png"); print(out.size)

"""치장 HD 확대 시트 (앞 / 뒤 나란히) → 인자로 받은 경로"""
import sys
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
import cosmetics as M
from cosframe import *
from PIL import Image, ImageDraw, ImageFont
F = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 24, index=1)
names = sys.argv[2:] or list(M.D)
HEADS = {"pudding_hat", "strawberry_hood", "dumpling_hood", "penguin_hat", "frog_hat", "chick_hat", "icecream_hat", "sleepy_nightcap", "sleep_mask", "star_clips", "blush_stickers", "round_specs"}
S = 12 if set(names) <= HEADS else 8
cells = []
for n in names:
    c = Cos(n); M.D[n](c); hd_finish_cos(c)
    sim = AnimSim(c)
    for _ in range(24): sim.step()
    a = render_anim(c, "front", S, sim, n == "bunny_girl"); b = render_anim(c, "back", S, sim, n == "bunny_girl")
    if S == 12: a = a.crop((7 * S, 0, 27 * S, 21 * S)); b = b.crop((7 * S, 0, 27 * S, 21 * S))
    im = Image.new("RGBA", (a.width * 2, a.height + 34), (60, 54, 66, 255))
    im.alpha_composite(a, (0, 34)); im.alpha_composite(b, (a.width, 34))
    ImageDraw.Draw(im).text((8, 2), M.KO[n], font=F, fill=(255, 240, 248))
    cells.append(im)
cols = 3
w, h = cells[0].size
o = Image.new("RGB", (w * cols, h * ((len(cells) + cols - 1) // cols)), (60, 54, 66))
for i, im in enumerate(cells): o.paste(im, ((i % cols) * w, (i // cols) * h), im)
o.save(sys.argv[1]); print(o.size)

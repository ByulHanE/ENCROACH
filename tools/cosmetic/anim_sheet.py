"""치장 27종 움직임 모음 GIF (12/8 · 47) — 칸마다 앞(또는 뒤) 모습이 걷다 · 돌다 · 멈춤"""
import sys
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
import cosmetics as M
from cosframe import Cos, AnimSim, render_anim, hd_finish_cos
from PIL import Image, ImageDraw, ImageFont
F = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 15, index=1)
BACK = {"steamer_backpack", "lilypad_backpack", "chick_wings", "moon_pillow_backpack", "chick_raincoat"}
SIDE = set()
names = list(M.D)
sims = {}
for n in names:
    c = Cos(n); M.D[n](c); hd_finish_cos(c); s = AnimSim(c)
    for _ in range(20): s.step()
    sims[n] = (c, s)
S, cols = 4, 8
cw, ch = 34 * S, 44 * S + 18
frames = []
for f in range(36):
    im = Image.new("RGB", (cols * cw, ((len(names) + cols - 1) // cols) * ch), (46, 50, 56))
    d = ImageDraw.Draw(im)
    for i, n in enumerate(names):
        c, s = sims[n]
        for _ in range(3): s.step()
        kind = "back" if n in BACK else "side" if n in SIDE else "front"
        r = render_anim(c, kind, S, s, n == "bunny_girl")
        x, y = (i % cols) * cw, (i // cols) * ch
        im.paste(r, (x, y + 16), r)
        d.text((x + 4, y), M.KO[n], font=F, fill=(236, 236, 236))
    frames.append(im.quantize(colors=220, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE))
frames[0].save(sys.argv[1], save_all=True, append_images=frames[1:], duration=110, loop=0)
print("ok")

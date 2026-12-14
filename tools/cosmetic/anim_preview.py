"""치장 움직임 미리보기 (12/8 · 47): 걷다 · 돌다 · 멈추는 인형으로 치장마다 정면 · 옆 · 뒤 GIF. python3 anim_preview.py [이름...] → /tmp/cos_anim/*.gif + 모음"""
import sys, os
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
import cosmetics as M
from cosframe import Cos, AnimSim, render_anim
from PIL import Image, ImageDraw, ImageFont
F = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 22, index=1)
OUT = "/tmp/cos_anim"; os.makedirs(OUT, exist_ok=True)
def frames(name, n=30, every=4, S=5, views=("front", "side", "back")):
    c = Cos(name); M.D[name](c)
    sim = AnimSim(c)
    slim = name == "bunny_girl"
    for _ in range(20): sim.step()
    out = []
    for i in range(n):
        for _ in range(every): sim.step()
        row = [render_anim(c, k, S, sim, slim) for k in views]
        w = sum(r.width for r in row); h = row[0].height
        im = Image.new("RGBA", (w, h + 34), (52, 56, 62, 255))
        x = 0
        for r in row: im.alpha_composite(r, (x, 34)); x += r.width
        ImageDraw.Draw(im).text((8, 2), M.KO.get(name, name), font=F, fill=(240, 240, 240))
        out.append(im.convert("RGB"))
    return out
if __name__ == "__main__":
    names = sys.argv[1:] or list(M.D)
    for n in names:
        fr = frames(n)
        q = [f.quantize(colors=200, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE) for f in fr]
        q[0].save(f"{OUT}/{n}.gif", save_all=True, append_images=q[1:], duration=120, loop=0)
        print(n, flush=True)

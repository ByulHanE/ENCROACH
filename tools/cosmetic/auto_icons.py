"""치장 아이콘 32×32 (12/8 · 48): 실제 3D 모델을 그려서 아이콘으로 — 모델과 늘 같은 모양 · 색. 테두리 + 반짝 점"""
import sys, json
sys.path.insert(0, "/home/claude/encroach/tools/cosmetic")
import cosmetics as M
from cosframe import *
from PIL import Image, ImageFilter
OUT = f"{RES}/textures/item"
BACK = {"steamer_backpack", "lilypad_backpack", "chick_wings", "moon_pillow_backpack", "strawberry_hood", "star_cape", "teddy_backpack", "bee_wings",
        "bunny_backpack", "turtle_shell", "angel_wings", "devil_wings", "snail_shell", "jellyfish_backpack"}
SIDE = {"star_clips", "flower_pin"}
def icon(n):
    c = Cos(n); M.D[n](c); hd_finish_cos(c)
    sim = AnimSim(c)
    for _ in range(6): sim.step()
    kind = "back" if n in BACK else "side" if n in SIDE else "front"
    V = View(kind, 8)
    # 인형 없이 치장만 (의상은 옷 그림만)
    if c.outfit is not None:
        ot = c.outfit.a
        for p_, (x, y, z, w, h, d) in REST.items():
            if p_ == "head": continue
            V.box(ot, x, y, z, w, h, d, SKIN[p_][:2], inf=0.32, sc=c.outfit.sc)
    for cb in c.cubes:
        if "glow" in cb: continue
        ox, oy, oz = BONE_ORIGIN[cb["bone"]]
        T, vis, moved = cube_transform(c, cb, sim)
        if not vis: continue
        if not moved:
            (x, y, z), (w, h, d) = cb["from"], cb["size"]; gx, gy, gz = cb.get("grow", (0, 0, 0))
            V.box(c.T.a, x + ox - gx, y + oy - gy, z + oz - gz, w + 2 * gx, h + 2 * gy, d + 2 * gz, cb["uv"], (int(w), int(h), int(d)), cb.get("inflate", 0), sc=c.T.sc)
        else: splat(V, c.T.a, cb, (ox, oy, oz), T, sc=c.T.sc)
    im = V.image()
    bb = im.getbbox()
    im = im.crop(bb)
    side = max(im.width, im.height)
    sq = Image.new("RGBA", (side, side)); sq.alpha_composite(im, ((side - im.width) // 2, (side - im.height) // 2))
    ic = sq.resize((28, 28), Image.LANCZOS)
    a = ic.split()[3].point(lambda v: 255 if v > 90 else 0)
    ic.putalpha(a)
    out = Image.new("RGBA", (32, 32))
    edge = a.filter(ImageFilter.MaxFilter(3))
    ol = Image.new("RGBA", (28, 28), (40, 26, 44, 255)); ol.putalpha(edge)
    out.alpha_composite(ol, (2, 2)); out.alpha_composite(ic, (2, 2))
    for (x, y) in ((27, 4), (28, 5), (26, 5), (27, 6), (27, 5)): out.putpixel((x, y), (255, 250, 220, 255))   # 반짝
    out.save(f"{OUT}/{n}.png")
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{n}"}}, open(f"{RES}/models/item/{n}.json", "w"), indent=2)
    return out
if __name__ == "__main__":
    ims = [icon(n) for n in M.D]
    Z, cols = 6, 9
    sheet = Image.new("RGBA", (cols * (32 * Z + 8) + 8, 3 * (32 * Z + 8) + 8), (139, 139, 139, 255))
    for i, im in enumerate(ims):
        sheet.alpha_composite(im.resize((32 * Z, 32 * Z), Image.NEAREST), (8 + (i % cols) * (32 * Z + 8), 8 + (i // cols) * (32 * Z + 8)))
    sheet.save("/tmp/cos_icons.png"); print(len(ims), "icons")

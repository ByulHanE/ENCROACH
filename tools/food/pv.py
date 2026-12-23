"""hq 모델 미리보기: python3 tools/food/pv.py 이름... [--ang 35] → /tmp/pv.png (라스터는 감기 순서를 뒤집어야 바깥면이 보임)"""
import sys, json
sys.path.insert(0, "/home/claude/tools/injector")
import raster
from sim import T, R
from PIL import Image, ImageDraw, ImageFont
RES = "/home/claude/encroach/src/main/resources/assets/encroach/models/"
def quads(path):
    q, tr = raster.load_model(path)
    return [(V[::-1], UV[::-1], img, sh) for V, UV, img, sh in q], tr
def render(paths, ang=225, elev=28, dist=1.15, size=240, lift=0.0):
    c = raster.Canvas((40, 44, 50), (40, 44, 50))
    M = T(0, -lift, -dist) @ R('x', elev) @ R('y', ang) @ T(-0.5, -0.5, -0.5)
    tl = []
    for p in paths:
        q, tr = quads(p)
        if tr: tl.append(q)
        else: c.draw(q, M)
    for q in tl: c.draw(q, M, translucent=True)
    c.flush()
    return c.image().crop((270, 60, 690, 480)).resize((size, size), Image.LANCZOS)
if __name__ == "__main__":
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    font = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", 15, index=1)
    cols = 6; S = 240
    sheet = Image.new("RGB", (cols * S, ((len(args) + cols - 1) // cols) * (S + 22)), (28, 30, 34))
    d = ImageDraw.Draw(sheet)
    for i, n in enumerate(args):
        p = n if n.endswith(".json") else RES + "item/food3d/" + n + ".json"
        im = render([p] if not n.startswith("block:") else [RES + "block/" + x + ".json" for x in n[6:].split("+")])
        x, y = (i % cols) * S, (i // cols) * (S + 22)
        sheet.paste(im, (x, y)); d.text((x + 8, y + S + 2), n, fill=(210, 210, 210), font=font)
    sheet.save("/tmp/pv.png"); print("ok")

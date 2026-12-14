import sys, math, numpy as np
sys.path.insert(0, "/home/claude/tools/injector"); sys.path.insert(0, ".")
import raster
from PIL import Image, ImageDraw, ImageFont
from specs import ALL
ROOT = raster.load_model.__defaults__[0]
def mat4(yaw, pitch, dist, cy):
    def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
    cy_, sy = math.cos(yaw), math.sin(yaw); cp, sp = math.cos(pitch), math.sin(pitch)
    RY = np.array([[cy_, 0, sy, 0], [0, 1, 0, 0], [-sy, 0, cy_, 0], [0, 0, 0, 1]])
    RX = np.array([[1, 0, 0, 0], [0, cp, -sp, 0], [0, sp, cp, 0], [0, 0, 0, 1]])
    F = np.diag([-1.0, 1, 1, 1])                       # 렌더러 감김 방향에 맞춰 좌우 반전(그림은 다시 뒤집음)
    return F @ T(0, 0, -dist) @ RX @ RY @ T(-0.5, -cy, -0.5)
names = sys.argv[1:] or [a[0] for a in ALL]
tiles = []
try: font = ImageFont.truetype("/usr/share/fonts/truetype/noto/NotoSansCJK-Regular.ttc", 22)
except Exception:
    import glob; f = glob.glob("/usr/share/fonts/**/*CJK*.tt*", recursive=True); font = ImageFont.truetype(f[0], 22) if f else None
for n in names:
    row = [a for a in ALL if a[0] == n][0]
    path = f"{ROOT}/models/item/{n}.json"
    quads, trans = raster.load_model(path)
    h = 2.0 if row[2] else 1.0
    c = raster.Canvas((58, 62, 70), (44, 46, 52))
    M = mat4(math.radians(-145), math.radians(22), 2.6 * (1.25 if h > 1 else 1), h / 2)
    c.draw(quads, M, mc=True)
    im = c.image().transpose(Image.FLIP_LEFT_RIGHT).crop((240, 0, 720, 540)).resize((240, 270))
    d = ImageDraw.Draw(im); d.text((8, 4), row[5], fill=(240, 240, 240), font=font)
    tiles.append(im)
cols = 5; rows = (len(tiles) + cols - 1) // cols
sheet = Image.new("RGB", (cols * 240, rows * 270), (30, 30, 30))
for i, t in enumerate(tiles): sheet.paste(t, ((i % cols) * 240, (i // cols) * 270))
sheet.save("/tmp/props_sheet.png"); print("saved", sheet.size)

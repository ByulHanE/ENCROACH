import sys, math, numpy as np
sys.path.insert(0, "/home/claude/tools/injector"); sys.path.insert(0, ".")
import raster
from PIL import Image, ImageDraw, ImageFont
from specs2 import ALL2
from specs3 import ALL3
from specs4 import ALL4
from specs5 import ALL5
from specs6 import ALL6
from specs7 import ALL7
from specs8 import ALL8
from specs9 import ALL9
from specs10 import ALL10
from specs11 import ALL11
from specs15 import ALL15
from specs16 import ALL16
from specs17 import ALL17
from specs18 import ALL18
ALL = [a for a in ALL2 if not a[0].startswith("logo_")] + ALL3 + ALL4 + ALL5 + ALL6 + ALL7 + ALL8 + ALL9 + ALL10 + ALL11 + ALL15 + ALL16 + ALL17 + ALL18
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
    h = 1.0
    c = raster.Canvas((58, 62, 70), (44, 46, 52))
    M = mat4(math.radians(-145), math.radians(22), 3.1, 0.55)
    c.draw(quads, M, mc=True)
    im = c.image().transpose(Image.FLIP_LEFT_RIGHT).crop((240, 0, 720, 540)).resize((240, 270))
    d = ImageDraw.Draw(im); d.text((8, 4), row[4], fill=(240, 240, 240), font=font)
    tiles.append(im)
cols = 8; rows = (len(tiles) + cols - 1) // cols
sheet = Image.new("RGB", (cols * 240, rows * 270), (30, 30, 30))
for i, t in enumerate(tiles): sheet.paste(t, ((i % cols) * 240, (i // cols) * 270))
sheet.save("/tmp/props2_sheet.png"); print("saved", sheet.size)

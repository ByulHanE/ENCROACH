"""의료품 동작 미리보기: python3 med_preview.py <id> <anim> <t...> → 한 장 (팔 = 소매 · 손 색)."""
import sys, os, json, math
os.environ['MELEE_TMP'] = '/tmp/med6/pvx_' + sys.argv[1]
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
os.environ['MELEE_GEO'] = f'{A}/geo_models/consumable/{sys.argv[1]}_geo.json'; os.environ['MELEE_TEX'] = f'{A}/textures/consumable/{sys.argv[1]}_uv.png'
sys.argv_saved = list(sys.argv)
ID, AN = sys.argv[1], sys.argv[2]; TS = [float(x) for x in sys.argv[3:]]
sys.argv = [sys.argv[0], ID]
sys.path.insert(0, '/home/claude/encroach/tools/melee'); sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import preview_melee as P
import med_anim as M
from PIL import Image, ImageDraw
a = M.build()[AN]
cols = 4; W, H = 480, 270; rows = math.ceil(len(TS) / cols)
img = Image.new('RGB', (cols * W, rows * (H + 22)), (30, 30, 34)); d = ImageDraw.Draw(img)
for k, t in enumerate(TS):
    im = P.frame(a, t, W=W, H=H); x, y = (k % cols) * W, (k // cols) * (H + 22)
    img.paste(im, (x, y + 22)); d.text((x + 6, y + 3), f'{ID} {AN} {t:.2f}s', font=P.F, fill=(230, 230, 230))
img.save(f'/tmp/med6/pv_{ID}_{AN}.png'); print('ok')

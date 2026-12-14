"""한 무기의 1인칭 미리보기 몇 장: python3 m12_fp.py <id> <anim> <t ...> → /tmp/m12chk/<id>_<anim>.png (가로로 이음)"""
import sys, os
ID, AN = sys.argv[1], sys.argv[2]; TS = [float(x) for x in sys.argv[3:]] or [0.0]
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
os.environ.update(MELEE_TMP=f'/tmp/m12chk/pv_{ID}', MELEE_GEO=f'{A}/geo_models/melee/{ID}_geo.json', MELEE_TEX=f'{A}/textures/melee/{ID}_uv.png')
sys.argv = [sys.argv[0], ID, '/dev/null']
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import preview_melee as P
import m12_anim as M
from PIL import Image
fns = {f().name: f for f in M.ALL()}
a = fns[AN]()
ims = [P.frame(a, t, W=480, H=270).convert('RGB') for t in TS]
out = Image.new('RGB', (480 * len(ims), 270))
for i, im in enumerate(ims): out.paste(im, (480 * i, 0))
os.makedirs('/tmp/m12chk', exist_ok=True); out.save(f'/tmp/m12chk/{ID}_{AN}.png'); print('ok')

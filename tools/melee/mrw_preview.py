"""모션 개편 미리보기: python3 mrw_preview.py <id> [W] → /tmp/mrw/<id>.png (대기 · 왼①(들기 · 맞음 · 끝) · 왼② 맞음 · 오른 (들기 · 맞음))"""
import sys, os
ID = sys.argv[1]; WD = int(sys.argv[2]) if len(sys.argv) > 2 else 400
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
os.environ.update(MELEE_TMP=f'/tmp/mrw/pv_{ID}', MELEE_GEO=f'{A}/geo_models/melee/{ID}_geo.json', MELEE_TEX=f'{A}/textures/melee/{ID}_uv.png')
sys.argv = [sys.argv[0], ID, '/dev/null']
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import preview_melee as P
import mrw_anim as M
from PIL import Image, ImageDraw
cl = {c.name: c for c in M.ALL()}
H, RH = M.H, M.RH
shots = [('static_idle', 0, '대기'), ('melee_1', H * 0.5, '왼① 들기'), ('melee_1', H, '왼① 맞음'), ('melee_1', H + 0.1, '왼① 끝'),
         ('melee_2', H * 0.5, '왼② 들기'), ('melee_2', H, '왼② 맞음'), ('melee_3', RH * 0.6, '오른 들기'), ('melee_3', RH, '오른 맞음')]
if M.cfg.get('throw'): shots[-2:] = [('melee_3', 0.2, '던질 준비'), ('melee_3', 1.5, '겨눔')]
Hh = int(WD * 9 / 16)
img = Image.new('RGB', (WD * 4, (Hh + 22) * 2), (30, 30, 34)); d = ImageDraw.Draw(img)
for k, (n, t, lab) in enumerate(shots):
    im = P.frame(cl[n], t, W=WD, H=Hh); x, y = (k % 4) * WD, (k // 4) * (Hh + 22)
    img.paste(im, (x, y + 22)); d.text((x + 6, y + 2), f'{ID} · {lab}', font=P.F, fill=(230, 230, 230))
os.makedirs('/tmp/mrw', exist_ok=True); img.save(f'/tmp/mrw/{ID}.png')
print(' · '.join(c.report() for c in cl.values() if c.name.startswith('melee')))

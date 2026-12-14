"""잠식이 만든 총 인벤토리 아이콘(64×64)을 TaCZ 기본 총 아이콘처럼 한 번에 다시 그림 (요구 #281).
TaCZ 기본: 총 오른쪽 면을 살짝 앞 · 위에서 본 모습, 개머리 왼쪽 위 → 총구 오른쪽 아래로 조금 기울임, 가로를 꽉 채우고 세로 가운데, 진한 테두리."""
import sys, math
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_persp
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
HIDE = ('lefthand', 'righthand', 'additional_magazine', 'camera', 'view', 'positioning', 'front_cover_plate_hidden')
GUNS = {'pk9': {}, 'm79': {}, 'javelin': {'tilt': 36}, 'igla': {'tilt': 33}, 'pipe_shotgun': {'tilt': 10, 'yaw': 32, 'fill': 0.96}}
YAW, PITCH, TILT = 24, 20, 26
def rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def icon(gid, yaw=YAW, pitch=PITCH, tilt=TILT, fill=1.0, out=None):
    G = f'{A}/geo_models/gun/{gid}_geo.json'; T = f'{A}/textures/gun/uv/{gid}.png'
    im, _, _ = render(G, T, rz(-tilt) @ V_persp(yaw, pitch), W=1400, H=1400, hide=HIDE, outline=True, light=(-0.25, 0.85, 0.6))
    a = np.asarray(im).astype(float); a[..., :3] = np.clip(a[..., :3] * 1.25 + 10, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA')
    im = im.crop(im.getbbox())
    s = min(64 * fill / im.width, 62 / im.height)
    im = im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.LANCZOS)
    sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im)
    sl.save(out or f'{A}/textures/gun/slot/{gid}.png'); return sl
if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else None
    for g, kw in GUNS.items(): icon(g, **kw, out=(f'{out}/{g}.png' if out else None))
    print('ok')

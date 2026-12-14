"""근접무기 12종 3면도 — 만든 모델을 그대로 렌더 (요구 #305 ③).
python3 m12_3view.py <out.png> <제목> id ...   (모델은 /tmp/<id>/<id>_geo.json)"""
import sys, glob, json
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, rx_, ry_
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 17); FL = ImageFont.truetype(FB, 23); FT = ImageFont.truetype(FB, 32)
HIDE = ('camera', 'views', 'positioning', 'lefthand', 'righthand'); BG = (232, 228, 216)
VL = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)      # 왼쪽 면: 손잡이 왼쪽 → 끝 오른쪽, 날(−z) 아래
VR = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0]], float)    # 오른쪽 면
VE = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)     # 날 쪽에서 (두께)
NAME = dict(sashimi='사시미 (야나기바 · 새것)', cleaver='중식도 (새것)', machete='마체테 (생존자 사용감)', box_cutter='커터칼 (새것)',
            claw_hammer='장도리 (사용감)', pipe_wrench='파이프렌치 (사용감)', frying_pan='프라이팬 (쓰던 팬)', sledgehammer='오함마 (사용감)',
            boxing_gloves='권투 글러브 (새것)', sickle='왜낫 (사용감)', pitchfork='쇠스랑 (사용감)', wood_spear='나무 창 (직접 깎음)')
REAL = dict(sashimi=42.4, cleaver=33.0, machete=61.0, box_cutter=24.4, claw_hammer=33, pipe_wrench=46, frying_pan=48, sledgehammer=93,
            boxing_gloves=35, sickle=34, pitchfork=150, wood_spear=178)
NAME.update(glove1='권투 글러브 (오른쪽 한 짝 · 다시)', sashimi='사시미 (야나기바 · 다시)', sickle='왜낫 (다시)'); REAL.update(glove1=30, sashimi=43, sickle=33)
out, title, ids = sys.argv[1], sys.argv[2], sys.argv[3:]
RH = 470; W = 1900; H = 110 + RH * len(ids)
img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(220, 216, 203))
for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(220, 216, 203))
d.text((40, 16), title, font=FT, fill=(25, 25, 25))
d.text((40, 62), '실제 게임 모델을 그대로 렌더 (잠식 자체 큐브 · 텍스처) — 실물 치수 · 날카롭고 매끄럽게 · 글자 · 상표 없음. ① 왼쪽 면(날 아래) ② 날 쪽(두께) ③ 끝 확대 ④ 사선',
       font=F, fill=(120, 30, 30))
for r, wid in enumerate(ids):
    G, TX = f'/tmp/{wid}/{wid}_geo.json', f'/tmp/{wid}/{wid}_uv.png'
    g = json.load(open(G))['minecraft:geometry'][0]
    P = []
    for b in g['bones']:
        if b['name'] != 'weapon' and b.get('parent') not in ('weapon',) and b['name'] not in ('staff',): pass
        for c in b.get('cubes', []):
            if b['name'] in ('righthand_pos', 'lefthand_pos'): continue
            o = np.array(c['origin']); s = np.array(c['size']); P += [o, o + s]
    P = np.array(P); lo, hi = P.min(0), P.max(0); L = hi[1] - lo[1]
    n = sum(len(b.get('cubes', [])) for b in g['bones'] if b['name'] not in ('righthand_pos', 'lefthand_pos'))
    y0 = 100 + r * RH
    d.rounded_rectangle([20, y0, W - 20, y0 + RH - 12], radius=10, outline=(196, 190, 176), width=2)
    d.text((36, y0 + 8), f'{r + 1}. {NAME.get(wid, wid)}', font=FL, fill=(25, 25, 25))
    d.text((520, y0 + 12), f'길이 {L:.1f}단위 ≈ {L * 2.7:.0f}cm (실물 {REAL.get(wid, 0)}cm) · 큐브 {n} · 텍스처 {g["description"]["texture_width"]}×{g["description"]["texture_height"]}',
           font=F, fill=(60, 60, 60))
    sc = min(1180 / L, 230 / max(0.5, hi[2] - lo[2]))
    for k, (V, lab, x0, w, h, scl, cen) in enumerate((
            (VL, '① 왼쪽 면', 30, 1220, 270, sc, None),
            (VE, '② 날 쪽 (두께)', 30, 1220, 110, sc, None),
            (VL, '③ 끝 확대', 1270, 300, 200, sc * 2.6, (0, hi[1] - L * 0.12, (lo[2] + hi[2]) / 2)),
            (rx_(28) @ ry_(-35) @ VL, '④ 사선', 1590, 290, 200, None, None))):
        yy = y0 + 42 + (0 if k in (0, 2, 3) else 290)
        if k == 3: yy = y0 + 250; x0 = 1270; w = 600
        if k == 2: x0 = 1270; w = 600
        Lt = 0.85 * V[2] + 0.45 * V[1] + 0.25 * V[0]
        im, s, c = render(G, TX, V, W=w, H=h, scale=scl, hide=HIDE, bg=BG + (255,), light=tuple(Lt),
                          center=None if cen is None else np.asarray(cen, float) @ V.T)
        img.paste(im, (x0, yy + 24), im); d.text((x0 + 6, yy), lab, font=F, fill=(40, 40, 40))
img.save(out); print(out)

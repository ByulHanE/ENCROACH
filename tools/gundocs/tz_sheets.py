"""TaCZ 기본 총기 팩 — 종류별 참고 3면도 시트 (공부용 · 모드에 넣지 않음 · 팩 라이선스 CC BY-NC-ND 4.0).
  python3 -I tz_sheets.py <팩 폴더> <collect.json> <출력 폴더>
종류(pistol · smg · rifle · dmr · sniper · shotgun · mg · rpg)마다 한 장. 같은 장 안은 같은 축척(px/단위)이라 크기를 서로 비교할 수 있음."""
import sys, glob, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_top, V_front

PK, CJ, OUT = sys.argv[1:4]
A = f'{PK}/assets/tacz'
D = json.load(open(CJ)); G = D['guns']
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 18); FL = ImageFont.truetype(FB, 22); FT = ImageFont.truetype(FB, 34); FS = ImageFont.truetype(FP[0], 18)
BG = (232, 228, 216)
CAT = [('pistol', '권총'), ('smg', '기관단총'), ('rifle', '소총 (돌격 · 전투)'), ('dmr', '지정사수 소총'), ('sniper', '저격소총'),
       ('shotgun', '산탄총'), ('mg', '기관총'), ('rpg', '발사기 (로켓 · 유탄)')]
SUB = '참고용 원작 분석 — TaCZ 기본 총기 팩 tacz_default_gun 1.1.8 (TACZ Dev Team · CC BY-NC-ND 4.0) · 모델 · 텍스처를 복사/변형해 잠식에 넣지 않음, 비율 · 치수만 참고'

def rid(x): return x.split(':', 1)[1]

def sheet(cat, ko):
    ids = sorted([k for k, g in G.items() if g['index'].get('type') == cat], key=lambda k: (G[k]['index'].get('sort', 99), k))
    if not ids: return
    L = max(G[k]['geo']['size_xyz'][2] for k in ids); Hh = max(G[k]['geo']['size_xyz'][1] for k in ids); Ww = max(G[k]['geo']['size_xyz'][0] for k in ids)
    SW = 760; sc = (SW - 40) / L                                  # 옆모습 칸 너비에 가장 긴 총이 들어가게
    hs = int(sc * Hh + 30); ht = int(sc * Ww + 24); fw = int(max(sc * Ww, sc * Hh * 0.0) + 40); fw = max(fw, 160)
    CW = SW + fw + 40; CH = 56 + hs + ht + 74
    cols = 2; rows = math.ceil(len(ids) / cols)
    W = cols * CW + 60; H = 130 + rows * CH + 60
    img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
    for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
    for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
    d.text((30, 16), f'원거리 참고 3면도 — {ko} ({cat}) · {len(ids)}종', font=FT, fill=(25, 25, 25))
    d.text((30, 62), SUB, font=FS, fill=(120, 30, 30))
    d.text((30, 88), f'축척: 이 장 전체 {sc:.1f} px = 1 단위 (= 0.5 cm). 칸마다 위 = 오른쪽 면(총구 → 오른쪽), 아래 = 윗면(총구 → 오른쪽, 위 = 총의 왼쪽), 오른쪽 = 총구 쪽 정면. 기본 장착 상태(확장 탄창 · 원작 부착물 후보 숨김).', font=FS, fill=(40, 40, 40))
    for i, k in enumerate(ids):
        g = G[k]; geo = g['geo']; cx = 30 + (i % cols) * CW; cy = 130 + (i // cols) * CH
        d.rectangle([cx, cy, cx + CW - 20, cy + CH - 14], outline=(160, 155, 140), width=2)
        sx, sy, sz = geo['size_xyz']
        d.text((cx + 12, cy + 8), f"{g['name'].get('ko_kr', k)}  ·  tacz:{k}", font=FL, fill=(25, 25, 25))
        d.text((cx + 12, cy + 34), f"길이 {sz:.1f} (≈{sz * 2:.0f} cm) · 높이 {sy:.1f} (≈{sy * 2:.0f} cm) · 폭 {sx:.1f} (≈{sx * 2:.0f} cm) · 보이는 큐브 {geo['cubes']} · 텍스처 {g.get('tex_px')}", font=F, fill=(150, 20, 20))
        mp = f"{A}/geo_models/{rid(g['display']['model'])}.json"; tp = f"{A}/textures/{rid(g['display']['texture'])}.png"
        hide = tuple(geo['hidden'])
        try:
            for V, x0, y0, w, h in ((V_right(), cx + 10, cy + 56, SW, hs), (V_top(), cx + 10, cy + 56 + hs, SW, ht), (V_front(), cx + SW + 20, cy + 56, fw, hs)):
                im, _, _ = render(mp, tp, V, W=w, H=h, scale=sc, hide=hide, bg=BG + (0,))
                img.paste(im, (x0, y0), im)
        except Exception as e:
            d.text((cx + 20, cy + 90), f'렌더 실패: {e}', font=F, fill=(200, 0, 0))
        # 10 cm 막대
        bx, by = cx + 14, cy + CH - 40; d.line([(bx, by), (bx + 20 * sc, by)], fill=(170, 30, 30), width=3)
        for p in (bx, bx + 20 * sc): d.line([(p, by - 7), (p, by + 7)], fill=(170, 30, 30), width=2)
        d.text((bx + 20 * sc + 8, by - 11), '10 cm (20 단위)', font=F, fill=(150, 20, 20))
        dt = g['data']; b = dt.get('bullet', {})
        info = f"{dt.get('ammo')} · {dt.get('ammo_amount')}발 · {dt.get('rpm')} rpm · 피해 {b.get('damage')}{' ×' + str(b.get('bullet_amount')) + '알' if b.get('bullet_amount', 1) > 1 else ''} · {'/'.join(dt.get('fire_mode', []))} · {dt.get('bolt')}"
        d.text((bx, by - 38), info, font=F, fill=(40, 40, 40))
    p = f'{OUT}/원거리_참고3면도_{cat}.png'; img.save(p); print(p, img.size)

for cat, ko in CAT:
    if len(sys.argv) > 4 and cat not in sys.argv[4:]: continue
    sheet(cat, ko)

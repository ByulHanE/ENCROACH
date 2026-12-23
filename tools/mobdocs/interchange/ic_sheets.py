"""결과지 모음: 묶음별 카드 장 4장 + 한눈에 보기 1장 → results/"""
import os, sys, importlib
sys.path.insert(0, '.')
from ic_core import *
OUT = 'results'; os.makedirs(OUT, exist_ok=True)
groups = [('ic_objs_a', '01_오브젝트_1-20_랙·계단·컨테이너·장식'), ('ic_objs_b', '02_오브젝트_21-50_비밀장치·차량·소품'),
          ('ic_objs_c', '03_오브젝트_51-79_매장가구'), ('ic_objs_d', '04_오브젝트_80-103_발전소·사이트·옥상')]
thumbs = []
for mod, name in groups:
    M = importlib.import_module(mod); cards = []
    for idx, fn in M.OBJS:
        ms = fn(); ms = ms if isinstance(ms, list) else [ms]
        for m in ms:
            cards.append(card(m, idx=idx))
            v = (getattr(m, 'views', None) or ((-35, 28),))[0]
            t = render(m, v[0], v[1], W=230, H=190)
            thumbs.append((idx, m.title, t))
    cw, ch = cards[0].size; cols = 2
    sheet = Image.new('RGB', (cw * cols, ch * ((len(cards) + 1) // 2) + 60), (30, 32, 37)); d = ImageDraw.Draw(sheet)
    d.text((12, 14), '인터체인지 (ULTRA 몰) 오브젝트 결과지 — ' + name.split('_', 1)[1].replace('_', ' '), font=font(26), fill=(240, 222, 160))
    for i, c in enumerate(cards): sheet.paste(c, ((i % cols) * cw, 60 + (i // cols) * ch))
    sheet.save(os.path.join(OUT, name + '.png')); print(name, len(cards), sheet.size)
cols = 9; tw, th = 240, 236
ov = Image.new('RGB', (cols * tw, 70 + th * ((len(thumbs) + cols - 1) // cols)), (30, 32, 37)); d = ImageDraw.Draw(ov)
d.text((14, 16), '인터체인지 (ULTRA 몰) 새 오브젝트 전체 — 7장 목록 103종 (컨테이너 색 3가지 포함 105개 모델) · 1칸 = 16px 도트', font=font(26), fill=(240, 222, 160))
for i, (idx, title, t) in enumerate(thumbs):
    x, y = (i % cols) * tw, 70 + (i // cols) * th
    ov.paste(t, (x + 5, y + 30), t)
    d.text((x + 8, y + 6), '%d. %s' % (idx, title[:17] + ('…' if len(title) > 17 else '')), font=font(13), fill=(225, 225, 230))
ov.save(os.path.join(OUT, '00_한눈에_보기.png')); print('overview', ov.size)

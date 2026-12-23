"""오브젝트 미리보기 장: python3 ic_preview.py <모듈> <출력.png> [번호...]"""
import sys, importlib, time
sys.path.insert(0, '.')
from ic_core import *
mod = importlib.import_module(sys.argv[1]); out = sys.argv[2]
only = set(int(v) for v in sys.argv[3:])
cards = []
for idx, fn in mod.OBJS:
    if only and idx not in only: continue
    t = time.time(); ms = fn(); ms = ms if isinstance(ms, list) else [ms]
    for m in ms: cards.append(card(m, idx=idx))
    print(idx, [(m.key, len(m.boxes)) for m in ms], '%.1fs' % (time.time() - t))
cols = 2; cw, ch = cards[0].size
sheet = Image.new('RGB', (cw * cols, ch * ((len(cards) + cols - 1) // cols)), (30, 32, 37))
for i, c in enumerate(cards): sheet.paste(c, ((i % cols) * cw, (i // cols) * ch))
sheet.save(out); print('ok', sheet.size)

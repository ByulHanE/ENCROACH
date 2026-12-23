"""검수: ① 모델 크기 대조 (지정 칸 수 vs 실제 상자 범위) ② 구운 JSON 을 다시 읽어 그림 (UV · 자르기 확인)"""
import os, sys, json
sys.path.insert(0, '.')
from ic_core import *
from ic_bake import all_models, OUT
rows = []
for idx, m in all_models():
    lo, hi = m.bounds(); W, D, H = m.size
    over = [max(0, -lo[0]), max(0, hi[0] - W * 16), max(0, -lo[1]), max(0, hi[1] - H * 16), max(0, -lo[2]), max(0, hi[2] - D * 16)]
    fill = [(hi[0] - lo[0]) / (W * 16), (hi[1] - lo[1]) / (H * 16), (hi[2] - lo[2]) / (D * 16)]
    flag = ''
    if max(over) > 16: flag += ' 밖으로 1칸 넘게!'
    elif max(over) > 0: flag += ' 밖으로 %.1fpx' % max(over)
    if min(fill) < 0.6: flag += ' 칸 대비 작음(%.2f)' % min(fill)
    rows.append((idx, m.key, m.size, [round(v) for v in lo], [round(v) for v in hi], flag))
    if flag: print(idx, m.key, m.size, [round(v, 1) for v in lo], [round(v, 1) for v in hi], flag)
print('검사', len(rows))

def from_baked(key):
    d = os.path.join(OUT, key); atlas = Image.open(os.path.join(d, key + '.png')).convert('RGBA'); TS = atlas.size[0]
    man = {r['key']: r for r in json.load(open(os.path.join(OUT, 'manifest.json')))}[key]
    W, D, H = man['size']
    m = Model(key, man['title'] + ' (구운 모델 다시 그림)', tuple(man['size']))
    for pid in man['parts']:
        i = pid % W; j = (pid // W) % H; k = pid // (W * H)
        js = json.load(open(os.path.join(d, 'p%d.json' % pid)))
        for n, el in enumerate(js['elements']):
            f = [el['from'][q] + 16 * (i, j, k)[q] for q in range(3)]; t = [el['to'][q] + 16 * (i, j, k)[q] for q in range(3)]
            fcs = {}
            for fn_, fd in el['faces'].items():
                u0, v0, u1, v1 = [v * TS / 16 for v in fd['uv']]
                fcs[fn_] = atlas.crop((int(round(u0)), int(round(v0)), max(int(round(u0)) + 1, int(round(u1))), max(int(round(v0)) + 1, int(round(v1)))))
            def mat(w, h, face, R, fcs=fcs):
                im = fcs.get(face)
                return im.resize((w, h), Image.NEAREST) if im else Image.new('RGBA', (w, h), (0, 0, 0, 0))
            m.box('e%d_%d' % (pid, n), f, t, mat)
    return m

if __name__ == '__main__':
    keys = sys.argv[1:] or ['ic_container_red', 'ic_shop_sign_1', 'ic_glass_cab_side', 'ic_car_ambulance']
    cards = []
    for key in keys:
        orig = [m for _, m in all_models() if m.key == key][0]
        cards += [card(orig), card(from_baked(key))]
    cw, ch = cards[0].size
    sheet = Image.new('RGB', (cw * 2, ch * len(keys)), (30, 32, 37))
    for i, c in enumerate(cards): sheet.paste(c, ((i % 2) * cw, (i // 2) * ch))
    sheet.save('/tmp/ic_roundtrip.png'); print('ok')

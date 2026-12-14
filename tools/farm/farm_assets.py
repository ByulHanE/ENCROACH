"""농사 (12/7) 자원 만들기 — 채소 6종 작물 4단계 텍스처 · 씨앗 봉투 · 정화조 텍스처 + blockstate · model · loot · recipe · lang.
잠식 자체 픽셀 그림 (16×16, 바닐라 텍스처 복사 없음)."""
import os, json, random
from PIL import Image
R = '/home/claude/encroach/src/main/resources'
A = f'{R}/assets/encroach'; D = f'{R}/data/encroach'
VEG = ['onion', 'garlic', 'green_onion', 'tomato', 'lettuce', 'bok_choy']
KO = dict(onion='양파', garlic='마늘', green_onion='대파', tomato='토마토', lettuce='상추', bok_choy='청경채')
EN = dict(onion='Onion', garlic='Garlic', green_onion='Green Onion', tomato='Tomato', lettuce='Lettuce', bok_choy='Bok Choy')
G1, G2, G3, G4 = (58, 112, 40), (84, 150, 52), (120, 186, 70), (40, 82, 30)      # 잎 녹색 (어둠 → 밝음)


def W(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w'), indent=2, ensure_ascii=False)


def img(): return Image.new('RGBA', (16, 16), (0, 0, 0, 0))


def px(im, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), tuple(c) + (255,) if len(c) == 3 else tuple(c))


def vline(im, x, y0, y1, c):
    for y in range(min(y0, y1), max(y0, y1) + 1): px(im, x, y, c)


def leaf(im, x, y, dx, n, c, c2=None):
    """잎 한 줄기: (x, y) 바닥에서 위로 n 칸, dx 기울기"""
    for i in range(n):
        xx = x + int(round(dx * i)); px(im, xx, y - i, c if (c2 is None or i % 3) else c2)


def sprout(rng, base_c=G3):
    im = img()
    for x in (4, 8, 11):
        px(im, x, 15, G1); px(im, x, 14, base_c); px(im, x - 1, 13, base_c); px(im, x + 1, 13, G2)
    return im


def crop(v, st, rng):
    if st == 0: return sprout(rng)
    im = img(); h = {1: 6, 2: 10, 3: 13}[st]
    if v in ('onion', 'garlic', 'green_onion'):
        xs = (3, 6, 9, 12) if v != 'green_onion' else (2, 4, 6, 8, 10, 12, 14)
        for k, x in enumerate(xs):
            n = h - (k % 2) * 2 if v != 'green_onion' else h + (1 if k % 2 else 0)
            dx = 0 if v == 'green_onion' else (-0.12 if k % 2 else 0.12)
            leaf(im, x, 15, dx, n, G2 if k % 2 else G3, G4)
            if v == 'green_onion' and st >= 2:
                for y in (15, 14, 13): px(im, x, y, (232, 236, 214))                    # 흰 밑동
        if st == 3 and v != 'green_onion':
            bulb = (196, 158, 96) if v == 'onion' else (236, 232, 218)
            for x0 in (4, 10):
                for dx in range(-1, 3):
                    for y in (14, 15):
                        px(im, x0 + dx, y, bulb if (dx + y) % 3 else tuple(int(c * 0.85) for c in bulb))
                px(im, x0, 13, bulb); px(im, x0 + 1, 13, bulb)
    elif v == 'tomato':
        vline(im, 2, 15, 15 - h, (150, 118, 80)); vline(im, 13, 15, 15 - h, (150, 118, 80))       # 받침대
        for y in range(15, 15 - h, -1):
            for x in (5, 9):
                px(im, x + (1 if (y // 2) % 2 else 0), y, G2)
            if y % 2 == 0:
                px(im, 4, y, G3); px(im, 11, y, G3); px(im, 7, y, G1)
        if st >= 2:
            for x, y in ((6, 10), (10, 7), (5, 5), (11, 12)):
                if 15 - y > h: continue
                c = (214, 46, 32) if st == 3 else (150, 182, 70)
                px(im, x, y, c); px(im, x + 1, y, c); px(im, x, y + 1, c); px(im, x + 1, y + 1, tuple(int(q * 0.8) for q in c))
                if st == 3: px(im, x, y, (246, 120, 100))
    elif v == 'lettuce':
        r = {1: 3, 2: 5, 3: 7}[st]
        for y in range(15, 15 - r - 1, -1):
            w = int(r * (1 - ((15 - y) / (r + 1)) ** 2) ** 0.5) + 1
            for x in range(8 - w, 8 + w):
                c = G3 if (x + y) % 3 else (150, 206, 96)
                if abs(x - 8) == w - 1: c = G2
                px(im, x, y, c)
        if st == 3:
            for x in range(5, 11): px(im, x, 15 - r, (176, 222, 120))
    else:   # bok_choy
        for k, x in enumerate((4, 6, 8, 10, 12)):
            n = h - abs(k - 2)
            dx = (k - 2) * 0.15
            for i in range(n):
                xx = x + int(round(dx * i)); y = 15 - i
                if i < n * 0.45: px(im, xx, y, (226, 236, 210))                             # 흰 줄기
                else: px(im, xx, y, G4 if i % 2 else G1); px(im, xx + 1, y, G1)
    return im


def seed_pack(v):
    im = img()
    col = dict(onion=(196, 158, 96), garlic=(236, 232, 218), green_onion=(120, 186, 70), tomato=(214, 46, 32), lettuce=(150, 206, 96), bok_choy=(70, 130, 60))[v]
    paper = (214, 196, 160); edge = (160, 138, 104)
    for y in range(3, 15):
        for x in range(3, 13):
            c = paper
            if x in (3, 12) or y in (3, 14): c = edge
            if 6 <= y <= 10 and 5 <= x <= 10: c = col                                    # 채소 색 그림 칸 (글자 없음)
            px(im, x, y, c)
    for x in range(4, 12, 2): px(im, x, 3, (190, 170, 130))                             # 접힌 윗단
    for x, y in ((6, 8), (8, 7), (9, 9)): px(im, x, y, tuple(min(255, int(c * 1.25)) for c in col))
    for x, y in ((12, 13), (13, 14), (11, 15), (13, 12)): px(im, x, y, (120, 96, 60))     # 쏟아진 씨앗
    return im


def metal(rng, base=(120, 128, 134)):
    im = img()
    for y in range(16):
        for x in range(16):
            k = 0.9 + 0.12 * rng.random()
            px(im, x, y, tuple(int(c * k) for c in base))
    return im


def purifier():
    rng = random.Random(7)
    side = metal(rng)
    for y in (2, 13):                                                                     # 띠
        for x in range(16): px(side, x, y, (84, 90, 96))
    for y in range(5, 11):                                                                # 물 창
        for x in range(5, 11): px(side, x, y, (60, 110, 150) if y > 6 else (150, 190, 210))
    for x in range(4, 12): px(side, x, 4, (70, 74, 78)); px(side, x, 11, (70, 74, 78))
    for y in range(4, 12): px(side, 4, y, (70, 74, 78)); px(side, 11, y, (70, 74, 78))
    px(side, 13, 8, (200, 60, 40)); px(side, 13, 7, (90, 90, 90))                         # 밸브
    top = metal(rng, (110, 116, 122))
    for y in range(3, 13):
        for x in range(3, 13): px(top, x, y, (70, 64, 56) if (x + y) % 2 else (96, 88, 76))   # 숯 거름망
    for i in range(3, 13): px(top, i, 3, (84, 90, 96)); px(top, i, 12, (84, 90, 96)); px(top, 3, i, (84, 90, 96)); px(top, 12, i, (84, 90, 96))
    top_on = top.copy()
    for y in range(4, 12):
        for x in range(4, 12): px(top_on, x, y, (70, 130, 180) if (x * 3 + y) % 5 else (170, 210, 230))
    bottom = metal(rng, (90, 96, 100))
    return side, top, top_on, bottom


def main():
    rng = random.Random(3)
    for v in VEG:
        for st in range(4):
            crop(v, st, rng).save(f'{A}/textures/block/{v}_crop_stage{st}.png')
            W(f'{A}/models/block/{v}_crop_stage{st}.json', {'parent': 'minecraft:block/crop', 'textures': {'crop': f'encroach:block/{v}_crop_stage{st}'}, 'render_type': 'minecraft:cutout'})
        W(f'{A}/blockstates/{v}_crop.json', {'variants': {f'age={a}': {'model': f'encroach:block/{v}_crop_stage{a}'} for a in range(4)}})
        seed_pack(v).save(f'{A}/textures/item/{v}_seeds.png')
        W(f'{A}/models/item/{v}_seeds.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'encroach:item/{v}_seeds'}})
        W(f'{D}/loot_table/blocks/{v}_crop.json', {'type': 'minecraft:block', 'pools': [
            {'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
                {'type': 'minecraft:item', 'name': f'encroach:{v}', 'conditions': [{'condition': 'minecraft:block_state_property', 'block': f'encroach:{v}_crop', 'properties': {'age': '3'}}],
                 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}},
                               {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:binomial_with_bonus_count', 'parameters': {'extra': 1, 'probability': 0.5}}]},
                {'type': 'minecraft:item', 'name': f'encroach:{v}_seeds'}]}]},
            {'rolls': 1, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': f'encroach:{v}_crop', 'properties': {'age': '3'}}],
             'entries': [{'type': 'minecraft:item', 'name': f'encroach:{v}_seeds', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]}]})
        W(f'{D}/recipe/{v}_seeds.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [{'item': f'encroach:{v}'}], 'result': {'id': f'encroach:{v}_seeds', 'count': 2}})
    s, t, t2, b = purifier()
    for n, im in (('side', s), ('top', t), ('top_on', t2), ('bottom', b)): im.save(f'{A}/textures/block/water_purifier_{n}.png')
    el = [{'from': [1, 0, 1], 'to': [15, 15, 15], 'faces': {f: {'texture': '#side' if f in ('north', 'south', 'east', 'west') else ('#top' if f == 'up' else '#bottom'), 'cullface': 'down'} if f == 'down' else
                                                         {'texture': '#side' if f in ('north', 'south', 'east', 'west') else '#top'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}},
          {'from': [14.5, 6, 7], 'to': [16, 9, 9], 'faces': {f: {'texture': '#bottom'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]     # 옆 관
    for name, top in (('water_purifier', 'water_purifier_top'), ('water_purifier_on', 'water_purifier_top_on')):
        W(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': {'particle': 'encroach:block/water_purifier_side', 'side': 'encroach:block/water_purifier_side',
                                                                                         'top': f'encroach:block/{top}', 'bottom': 'encroach:block/water_purifier_bottom'}, 'elements': el})
    W(f'{A}/blockstates/water_purifier.json', {'variants': {'active=false': {'model': 'encroach:block/water_purifier'}, 'active=true': {'model': 'encroach:block/water_purifier_on'}}})
    W(f'{A}/models/item/water_purifier.json', {'parent': 'encroach:block/water_purifier'})
    W(f'{D}/loot_table/blocks/water_purifier.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'encroach:water_purifier'}],
                                                                                         'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    W(f'{D}/recipe/water_purifier.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['IGI', 'ICI', 'IBI'],
                                          'key': {'I': {'item': 'minecraft:iron_ingot'}, 'G': {'item': 'minecraft:glass'}, 'C': {'item': 'minecraft:charcoal'}, 'B': {'item': 'minecraft:bucket'}},
                                          'result': {'id': 'encroach:water_purifier', 'count': 1}})
    for lang, names, extra in (('ko_kr', KO, {'block.encroach.water_purifier': '정화조', 'item.encroach.water_purifier': '정화조'}),
                               ('en_us', EN, {'block.encroach.water_purifier': 'Water Purifier', 'item.encroach.water_purifier': 'Water Purifier'})):
        p = f'{A}/lang/{lang}.json'; d = json.load(open(p))
        for v in VEG:
            d[f'item.encroach.{v}_seeds'] = f'{names[v]} 씨앗' if lang == 'ko_kr' else f'{names[v]} Seeds'
            d[f'block.encroach.{v}_crop'] = names[v]
        d.update(extra)
        d['tooltip.encroach.water_purifier'] = '옆이나 아래에 물이 닿으면 켜짐 — 가로 7칸 · 위아래 3칸 안 작물이 깨끗한 물로 자람' if lang == 'ko_kr' else 'Turns on when water touches its side or bottom — crops within 7 blocks grow on clean water'
        d['tooltip.encroach.farm_dirty'] = '정화조 없이 키우면 성장이 절반 · 수확물이 35% 확률로 오염' if lang == 'ko_kr' else 'Without a purifier: half growth · 35% of harvest contaminated'
        json.dump(d, open(p, 'w'), ensure_ascii=False, indent=2)


def sheet(out):
    from PIL import ImageDraw, ImageFont
    import glob
    FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); fb = [f for f in FP if 'Bold' in f] or FP
    F = ImageFont.truetype(fb[0], 20); FT = ImageFont.truetype(fb[0], 26)
    S = 8; cw = 16 * S + 24
    o = Image.new('RGB', (cw * 6 + 40, 120 + 5 * (16 * S + 46)), (236, 232, 224)); d = ImageDraw.Draw(o)
    d.text((20, 14), '농사 — 채소 6종 작물 4단계 · 씨앗 봉투 · 정화조 (16×16 텍스처, 8배 확대)', font=FT, fill=(30, 30, 30))
    def put(im, x, y):
        bg = Image.new('RGBA', im.size, (150, 120, 84, 255)); bg.alpha_composite(im)
        o.paste(bg.resize((16 * S, 16 * S), Image.NEAREST), (x, y))
    for c, v in enumerate(VEG):
        x = 20 + c * cw
        d.text((x, 60), KO[v], font=F, fill=(30, 30, 30))
        for st in range(4):
            put(Image.open(f'{A}/textures/block/{v}_crop_stage{st}.png'), x, 90 + st * (16 * S + 46))
        put(Image.open(f'{A}/textures/item/{v}_seeds.png'), x, 90 + 4 * (16 * S + 46))
    o.save(out)
    s = [Image.open(f'{A}/textures/block/water_purifier_{n}.png').resize((128, 128), Image.NEAREST) for n in ('side', 'top', 'top_on', 'bottom')]
    o2 = Image.new('RGB', (4 * 150 + 20, 200), (236, 232, 224)); d2 = ImageDraw.Draw(o2)
    for k, (im, lab) in enumerate(zip(s, ('옆', '위 (꺼짐 · 숯 거름망)', '위 (켜짐 · 물)', '아래'))):
        o2.paste(im, (20 + k * 150, 50)); d2.text((20 + k * 150, 16), lab, font=F, fill=(30, 30, 30))
    o2.save(out.replace('.png', '_정화조.png'))


if __name__ == '__main__':
    main(); sheet('/mnt/user-data/outputs/농사_작물텍스처.png'); print('ok')

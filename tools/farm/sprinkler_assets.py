raise SystemExit("12/9 · 61: 스프링클러 · 정수된 물 양동이는 제거됨 — 이 도구는 쓰지 않음")
"""스프링클러 · 정수된 물 (12/7) 그림 · 모델 · 데이터"""
import json, os, random
from PIL import Image
A = '/home/claude/encroach/src/main/resources/assets/encroach'; D = '/home/claude/encroach/src/main/resources/data'
random.seed(5)
def W(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w'), indent=2, ensure_ascii=False)
def k(c, f): return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)
COPPER, DARK = (190, 110, 70), (70, 74, 80)
im = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16): im.putpixel((x, y), k(COPPER, random.uniform(0.85, 1.08) * (1.15 if y < 3 else 0.85 if y > 12 else 1)))
for x in range(16): im.putpixel((x, 7), k(COPPER, 0.65))
im.save(f'{A}/textures/block/sprinkler.png')
head = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        c = k(DARK, 1.1) if r > 6.5 else (k((60, 160, 230), 1.0) if (x + y) % 3 == 0 and r > 2 else k(COPPER, 1.1))   # 구멍 뚫린 머리
        head.putpixel((x, y), c)
head.save(f'{A}/textures/block/sprinkler_head.png')
# 양동이 (그림은 잠식 자체: 철 양동이 + 맑은 물)
b = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(4, 15):
    w = 5 + (14 - y) // 3
    for x in range(8 - w, 8 + w):
        edge = x in (8 - w, 8 + w - 1) or y == 14
        b.putpixel((x, y), k((150, 156, 162), 0.7 if edge else (1.15 if x < 7 else 0.95)))
for x in range(3, 13):
    b.putpixel((x, 4), (92, 196, 250, 255)); b.putpixel((x, 5), (70, 170, 235, 255))
for x in range(4, 12): b.putpixel((x, 2), (90, 90, 96, 255))
b.putpixel((3, 3), (90, 90, 96, 255)); b.putpixel((12, 3), (90, 90, 96, 255))
b.save(f'{A}/textures/item/purified_water_bucket.png')

def box(fr, to, tex, faces='nsewud'):
    n = {'n': 'north', 's': 'south', 'e': 'east', 'w': 'west', 'u': 'up', 'd': 'down'}
    return {'from': fr, 'to': to, 'faces': {n[c]: {'texture': tex} for c in faces}}
for name, on in (('sprinkler', False), ('sprinkler_on', True)):
    W(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': {'particle': 'encroach:block/sprinkler', 'body': 'encroach:block/sprinkler', 'head': 'encroach:block/sprinkler_head'},
        'elements': [box([5, 0, 5], [11, 2, 11], '#body'), box([7, 2, 7], [9, 9, 9], '#body'), box([4, 9, 4], [12, 11, 12], '#head'),
                     box([6.5, 11, 6.5], [9.5, 12, 9.5], '#body')] + ([box([3.5, 11.2, 7.5], [12.5, 11.6, 8.5], '#head'), box([7.5, 11.2, 3.5], [8.5, 11.6, 12.5], '#head')] if on else [])})
W(f'{A}/blockstates/sprinkler.json', {'variants': {'active=false': {'model': 'encroach:block/sprinkler'}, 'active=true': {'model': 'encroach:block/sprinkler_on'}}})
W(f'{A}/models/item/sprinkler.json', {'parent': 'encroach:block/sprinkler'})
W(f'{A}/models/item/purified_water_bucket.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'encroach:item/purified_water_bucket'}})
W(f'{A}/blockstates/purified_water.json', {'variants': {'': {'model': 'encroach:block/purified_water'}}})
W(f'{A}/models/block/purified_water.json', {'textures': {'particle': 'minecraft:block/water_still'}})
W(f'{D}/encroach/loot_table/blocks/sprinkler.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'encroach:sprinkler'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
W(f'{D}/minecraft/tags/fluid/water.json', {'replace': False, 'values': ['encroach:purified_water', 'encroach:flowing_purified_water']})
W(f'{D}/encroach/recipe/sprinkler.json', {'neoforge:conditions': [{'type': 'neoforge:not', 'value': {'type': 'neoforge:mod_loaded', 'modid': 'create'}}],
    'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': [' N ', 'CBC'], 'key': {'N': {'item': 'minecraft:iron_bars'}, 'C': {'item': 'minecraft:copper_ingot'}, 'B': {'item': 'minecraft:bucket'}},
    'result': {'id': 'encroach:sprinkler', 'count': 1}})
W(f'{D}/encroach/recipe/sprinkler_create.json', {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': 'create'}],
    'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': [' N ', 'CPC'], 'key': {'N': {'item': 'minecraft:iron_bars'}, 'C': {'item': 'create:copper_sheet'}, 'P': {'item': 'create:fluid_pipe'}},
    'result': {'id': 'encroach:sprinkler', 'count': 2}})
W(f'{D}/encroach/recipe/purified_water_filling.json', {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': 'create'}],
    'type': 'create:filling', 'ingredients': [{'item': 'minecraft:glass_bottle'}, {'type': 'neoforge:single', 'amount': 250, 'fluid': 'encroach:purified_water'}],
    'results': [{'id': 'encroach:purified_water'}]})
L = {'ko_kr': {'block.encroach.sprinkler': '스프링클러', 'item.encroach.sprinkler': '스프링클러',
               'tooltip.encroach.sprinkler': '정수된 물을 넣으면 (유체 파이프 · 정수된 물 양동이) 뿌림 — 가로 4칸 · 위아래 2칸 작물이 깨끗한 물로 자라고 15% 더 빨리 자람 · 1초에 2 mB',
               'fluid_type.encroach.purified_water': '정수된 물', 'block.encroach.purified_water': '정수된 물', 'item.encroach.purified_water_bucket': '정수된 물 양동이',
               'tooltip.encroach.purified_water_bucket': '정수 필터에서 나온 맑은 물 — 스프링클러에 넣거나, 밭 옆에 부으면 가로 4칸 안 작물이 깨끗한 물로 자람',
               'tooltip.encroach.farm_greenhouse': '유리 온실(작물 위 처음 블록이 유리) 안: 오염 물 벌칙 절반 · 수확 오염 15% · 깨끗한 물이면 20% 더 빨리 / 비 맞는 밭은 오염 45%',
               'goggle.encroach.water_filter.clean': '정수된 물 %s / %s mB (파이프로 뽑기)'},
     'en_us': {'block.encroach.sprinkler': 'Sprinkler', 'item.encroach.sprinkler': 'Sprinkler',
               'tooltip.encroach.sprinkler': 'Fill with purified water (pipe or bucket) — crops within 4 blocks (±2 high) get clean water and grow 15% faster · 2 mB/s',
               'fluid_type.encroach.purified_water': 'Purified Water', 'block.encroach.purified_water': 'Purified Water', 'item.encroach.purified_water_bucket': 'Purified Water Bucket',
               'tooltip.encroach.purified_water_bucket': 'Clean water from the Water Filter — feed a sprinkler, or pour next to a field (4 blocks)',
               'tooltip.encroach.farm_greenhouse': 'In a glass greenhouse (first block above is glass): half the dirty-water penalty · 15% taint · +20% growth with clean water / rained-on fields 45% taint',
               'goggle.encroach.water_filter.clean': 'Purified water %s / %s mB (pipe out)'}}
for lg, d in L.items():
    p = f'{A}/lang/{lg}.json'; j = json.load(open(p)); j.update(d); json.dump(j, open(p, 'w'), indent=2, ensure_ascii=False)
print('ok')

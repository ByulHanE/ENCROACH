"""조잡한 탄 Create 기계 제작 (모든 TaCZ 탄종, 12/7 · 9차) — crude_ammo_<구경>.json (ZeroContact 판) + _tacz.json (ZeroContact 없을 때)
 N 쇠 조각 · G 화약 · C 구리판 — 큰 탄일수록 화약이 많고 나오는 수가 적음"""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from ammo_data import CAL
D = '/home/claude/encroach/src/main/resources/data/encroach/recipe'
SHAPE = {'pistol': (['N', 'G', 'C'], 16), 'magnum': (['N', 'G', 'G', 'C'], 8), 'rifle': (['N', 'G', 'G', 'C'], 12),
         'sniper': (['N', 'G', 'G', 'G', 'C'], 8), 'shotgun': (['NNN', ' G ', ' C '], 8)}
KEY = {'C': {'item': 'create:copper_sheet'}, 'G': {'item': 'minecraft:gunpowder'}, 'N': {'item': 'minecraft:iron_nugget'}}
n = 0
for c, v in CAL.items():
    pat, cnt = SHAPE[v[0]]
    if c in ('50bmg', '338'): cnt = 4
    base = {'type': 'create:mechanical_crafting', 'accept_mirrored': False, 'category': 'misc', 'key': KEY, 'pattern': pat}
    zc = dict(base); zc['neoforge:conditions'] = [{'type': 'neoforge:mod_loaded', 'modid': m} for m in ('create', 'tacz', 'zerocontact')]
    zc['result'] = {'count': cnt, 'id': f'zerocontact:enc_crude_{c}'}
    tz = dict(base); tz['neoforge:conditions'] = [{'type': 'neoforge:mod_loaded', 'modid': 'create'}, {'type': 'neoforge:mod_loaded', 'modid': 'tacz'},
                                                  {'type': 'neoforge:not', 'value': {'type': 'neoforge:mod_loaded', 'modid': 'zerocontact'}}]
    tz['result'] = {'count': cnt, 'id': 'tacz:ammo', 'components': {'minecraft:custom_data': {'AmmoId': f'tacz:{c}', 'EncroachGrade': 'crude'}}}
    json.dump({k: zc[k] for k in ['neoforge:conditions'] + [x for x in zc if x != 'neoforge:conditions']}, open(f'{D}/crude_ammo_{c}.json', 'w'), indent=2)
    json.dump({k: tz[k] for k in ['neoforge:conditions'] + [x for x in tz if x != 'neoforge:conditions']}, open(f'{D}/crude_ammo_{c}_tacz.json', 'w'), indent=2)
    n += 2
print(n, 'recipes')

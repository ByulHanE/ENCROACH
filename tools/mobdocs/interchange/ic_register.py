"""인터체인지 오브젝트를 마크 블록으로 등록할 자원 만들기 (12/13 · 구조물 단계 B-1).
- 고정 오브젝트 (MultiPropBlock: 한 칸을 부수면 통째로 사라짐) + 조립 블록 (이어 붙이는 랙 · 진열대 · 벽 선반 · 난간: 칸마다 따로)
- 출력: assets/encroach/{models/block/ic/<key>/p<n>.json, textures/block/ic/<key>.png, blockstates/<key>.json, models/item/<key>.json, ic/props.txt, ic/shapes/<key>.txt} · 언어
python3 ic_register.py"""
import os, sys, json, shutil, importlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from ic_core import *
import ic_bake

ROOT = os.path.abspath(os.path.join(HERE, '../../../src/main/resources/assets/encroach'))
SUPERSEDED = {'ic_idea_rack', 'ic_goshan_gondola', 'ic_oli_rack', 'ic_rail_w', 'ic_rail_e', 'ic_wall_hanger_back', 'ic_wall_hanger_side',
              'ic_arcade_back', 'ic_arcade_side', 'ic_glass_cab_back', 'ic_glass_cab_side', 'ic_med_cabinet',
              'ic_wall_shelf_back', 'ic_wall_shelf_side', 'ic_med_shelf_back', 'ic_med_shelf_side', 'ic_neon_sign'}   # 조립 블록으로 바뀐 것 · 네온사인(제거된 설비)   # 조립 블록으로 바뀐 것
WEST_FRONT = set()                                                     # 앞이 서쪽으로 만들어진 것 (배치 때 돌림 보정)

def registered():
    out = []
    for mod in ('ic_objs_a', 'ic_objs_b', 'ic_objs_c', 'ic_objs_d', 'ic_objs_e', 'ic_objs_f', 'ic_objs_g', 'ic_objs_h', 'ic_objs_i', 'ic_kits'):
        M = importlib.import_module(mod)
        for idx, fn in M.OBJS:
            ms = fn(); ms = ms if isinstance(ms, list) else [ms]
            for m in ms:
                if m.key in SUPERSEDED: continue
                if max(m.size) >= 10 and not hasattr(m, 'kit'): m.texscale = 0.5   # 10칸 넘는 큰 것: 텍스처 절반 밀도
                out.append((idx, m))
    return out

def sound_of(key):
    for k, s in (('sandbag', 'WOOL'), ('tent', 'WOOL'), ('sofa', 'WOOL'), ('cocoon', 'SLIME_BLOCK'), ('membrane', 'SLIME_BLOCK'), ('bench', 'WOOD'), ('crate', 'WOOD'),
                 ('table', 'WOOD'), ('reel', 'WOOD'), ('planter', 'STONE'), ('fountain', 'STONE'), ('barrier', 'STONE'), ('stairs', 'STONE'), ('chimney', 'METAL')):
        if k in key: return s
    return 'METAL'

def main():
    for sub in ('models/block/ic', 'textures/block/ic', 'ic/shapes'):
        p = os.path.join(ROOT, sub)
        if os.path.isdir(p): shutil.rmtree(p)
        os.makedirs(p)
    old_bs = os.path.join(ROOT, 'blockstates')
    for f in os.listdir(old_bs):
        if f.startswith('ic_'): os.remove(os.path.join(old_bs, f))
    for f in os.listdir(os.path.join(ROOT, 'models/item')):
        if f.startswith('ic_'): os.remove(os.path.join(ROOT, 'models/item', f))
    idx_lines = ['# key|w|h|d|valid|light|kitP|sound|front|title  — ic_register.py 가 만듦, 손으로 고치지 말 것']
    lang_ko, lang_en = {}, {}
    tot_parts = 0
    for idx, m in registered():
        r = ic_bake.bake(idx, m)
        src = os.path.join(ic_bake.OUT, m.key)
        W, D, H = m.size                                               # 블록 w = x, h = y, d = z
        mdir = os.path.join(ROOT, 'models/block/ic', m.key); os.makedirs(mdir)
        light = []
        for pid in r['parts']:
            s = open(os.path.join(src, 'p%d.json' % pid)).read()
            open(os.path.join(mdir, 'p%d.json' % pid), 'w').write(s)
            if 'neoforge_data' in s: light.append(pid)
        shutil.copy(os.path.join(src, m.key + '.png'), os.path.join(ROOT, 'textures/block/ic', m.key + '.png'))
        shp = json.load(open(os.path.join(src, 'shapes.json')))
        n = W * H * D
        parts_txt = []
        for pid in range(max(2, n)):
            bx = shp.get(str(pid), [])
            parts_txt.append(';'.join(','.join(('%g' % v) for v in b) for b in bx[:24]))   # 판정 상자는 칸마다 큰 것 24개까지
        open(os.path.join(ROOT, 'ic/shapes', m.key + '.txt'), 'w').write('|'.join(parts_txt))
        variants = {}
        for fc, yr in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            for pid in range(max(2, n)):
                v = {"model": "encroach:block/ic/%s/p%d" % (m.key, pid) if pid in r['parts'] else "encroach:block/prop/empty"}
                if yr: v["y"] = yr
                variants["facing=%s,part=%d" % (fc, pid)] = v
        json.dump({"variants": variants}, open(os.path.join(ROOT, 'blockstates', m.key + '.json'), 'w'), separators=(',', ':'))
        first = r['parts'][0]
        json.dump({"parent": "encroach:block/ic/%s/p%d" % (m.key, first),
                   "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.55, 0.55, 0.55]},
                               "ground": {"scale": [0.25, 0.25, 0.25]}, "fixed": {"scale": [0.5, 0.5, 0.5]},
                               "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
                               "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.4, 0.4, 0.4]}}},
                  open(os.path.join(ROOT, 'models/item', m.key + '.json'), 'w'))
        kitP = getattr(m, 'kit', {}).get('P', 0)
        idx_lines.append('%s|%d|%d|%d|%s|%s|%d|%s|north|%s' % (m.key, W, H, D, ','.join(map(str, r['parts'])), ','.join(map(str, light)), kitP, sound_of(m.key), m.title))
        lang_ko['block.encroach.' + m.key] = m.title.replace('★ ', '')
        lang_en['block.encroach.' + m.key] = 'Interchange: ' + m.key[3:].replace('_', ' ').title()
        tot_parts += len(r['parts'])
        print('%-28s %2dx%2dx%2d parts %4d light %3d kit %d %s' % (m.key, W, D, H, len(r['parts']), len(light), kitP, r['render']))
    os.makedirs(os.path.join(ROOT, 'ic'), exist_ok=True)
    open(os.path.join(ROOT, 'ic/props.txt'), 'w', encoding='utf-8').write('\n'.join(idx_lines) + '\n')
    import ic_light_assets                                               # 천장 조명 (B-5) — ic_ 파일을 지운 뒤 다시 씀
    ic_light_assets.write(ROOT)
    lang_ko['block.encroach.ic_ceiling_light'] = ic_light_assets.LANG['ko_kr']; lang_en['block.encroach.ic_ceiling_light'] = ic_light_assets.LANG['en_us']
    for lang, d in (('ko_kr', lang_ko), ('en_us', lang_en)):
        p = os.path.join(ROOT, 'lang', lang + '.json')
        cur = json.load(open(p, encoding='utf-8'))
        cur = {k: v for k, v in cur.items() if not k.startswith('block.encroach.ic_')}
        cur.update(d)
        cur['itemGroup.encroach.interchange'] = '잠식: 인터체인지 (ULTRA 몰)' if lang == 'ko_kr' else 'Encroach: Interchange (ULTRA Mall)'
        json.dump(cur, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    print('blocks', len(idx_lines) - 1, 'parts', tot_parts)

if __name__ == '__main__':
    main()

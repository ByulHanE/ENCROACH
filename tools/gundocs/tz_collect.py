"""TaCZ 기본 총기 팩(tacz_default_gun) 원거리 무기 데이터 전부 수집 (요구: 원거리 무기 제작 준비).
원작 모델 · 텍스처 · 동작 · 소리는 복사하지 않음 (팩 라이선스 CC BY-NC-ND 4.0) — 수치 · 비율 · 구성 · 형식만 뽑아 json 으로.
  python3 -I tz_collect.py <팩 폴더> <출력 json>
팩 폴더 = jar 에서 푼 assets/tacz/custom/tacz_default_gun (새 빈 폴더에 풀어 둔 것)."""
import sys, os, json, re, glob, math, collections
import numpy as np
from PIL import Image
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import tris, load

PK = sys.argv[1]; OUT = sys.argv[2]
A = f'{PK}/assets/tacz'; D = f'{PK}/data/tacz'; C = f'{PK}/compat_1_21_1/data/tacz'

def jload(p):
    """TaCZ json: // · /* */ 주석 · 끝 쉼표 허용."""
    s = open(p, encoding='utf-8-sig').read(); out = []; i = 0; n = len(s); ins = False
    while i < n:
        ch = s[i]
        if ins:
            out.append(ch)
            if ch == '\\': out.append(s[i + 1]); i += 2; continue
            if ch == '"': ins = False
            i += 1; continue
        if ch == '"': ins = True; out.append(ch); i += 1; continue
        if s.startswith('//', i): j = s.find('\n', i); i = n if j < 0 else j; continue
        if s.startswith('/*', i): j = s.find('*/', i + 2); i = n if j < 0 else j + 2; continue
        out.append(ch); i += 1
    t = re.sub(r',(\s*[}\]])', r'\1', ''.join(out))
    return json.loads(t)

def rid(x):  # "tacz:gun/uv/ak47" → 경로 꼬리
    return x.split(':', 1)[1] if isinstance(x, str) and ':' in x else x

lang = {}
for lc in ('ko_kr', 'en_us', 'zh_cn'):
    p = f'{A}/lang/{lc}.json'
    if os.path.exists(p): lang[lc] = jload(p)

HIDE_BASE = ('camera', 'views', 'positioning', 'positioning2', 'positioning3', 'lefthand', 'righthand', 'lefthand_pos', 'righthand_pos',
             'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'additional_magazine', 'muzzle_flash', 'constraint')   # 정확한 이름만 (앞부분 일치 X)
# 부위 이름 → 한글 (뼈 이름에 들어 있으면 그 부위로 묶음, 위에서부터 먼저 맞는 것)
PARTS = [('illuminat', '야광 점'), ('bullet', '탄'), ('round', '탄'), ('shell', '탄피'), ('muzzle', '총구 장치'), ('suppress', '소음기'), ('silenc', '소음기'), ('barrel', '총열'), ('handguard', '총열덮개'), ('hand_guard', '총열덮개'), ('rail', '레일'),
         ('scope', '조준경'), ('sight', '조준기'), ('rear', '가늠자'), ('front', '가늠쇠'), ('bolt', '노리쇠'), ('slide', '슬라이드'), ('charg', '장전손잡이'), ('pull', '장전손잡이'),
         ('drum', '드럼 탄창'), ('mag', '탄창'), ('belt', '탄띠'), ('cylinder', '실린더'), ('crane', '실린더 크레인'),
         ('hammer', '공이치기'), ('trigger', '방아쇠'), ('safety', '안전장치'), ('selector', '조정간'), ('release', '멈치'), ('pump', '펌프'), ('fore', '앞손잡이'),
         ('lever', '레버'), ('stock', '개머리'), ('butt', '개머리'), ('grip', '손잡이'), ('bipod', '양각대'), ('cover', '덮개'), ('rocket', '로켓'), ('grenade', '유탄'),
         ('tube', '관'), ('upper', '상부 기관부'), ('lower', '하부 기관부'), ('receiver', '기관부'), ('body', '몸체'), ('frame', '프레임'), ('ejector', '추출기'),
         ('carry', '운반 손잡이'), ('bayonet', '총검'), ('laser', '레이저 받침'), ('mount', '마운트'), ('guard', '방아쇠울'), ('chamber', '약실'),
         ('deco', '장식'), ('screw', '나사'), ('handle', '손잡이'), ('gas', '가스 장치'), ('spring', '스프링'), ('elevat', '승강기'), ('carrier', '노리쇠 뭉치')]
FUNC = ('bolt', 'slide', 'magazine', 'mag_standard', 'bullet_in_mag', 'bullet_in_barrel', 'trigger', 'hammer', 'safety', 'iron_sight', 'sight',
        'charging_handle', 'charge', 'pump', 'cylinder', 'barrel', 'scope_pos', 'muzzle_pos', 'stock_pos', 'shell', 'rail', 'mount', 'handguard',
        'stock', 'grip', 'bipod', 'drum', 'belt', 'cover', 'lever', 'rocket', 'grenade', 'shell_case', 'loader', 'ejector', 'release')

guns = {}
for ip in sorted(glob.glob(f'{D}/index/guns/*.json')):
    gid = os.path.basename(ip)[:-5]; idx = jload(ip)
    dp = f'{D}/data/guns/{rid(idx["data"])}.json'; dat = jload(dp) if os.path.exists(dp) else {}
    sp = f'{A}/display/guns/{rid(idx["display"])}.json'; dis = jload(sp) if os.path.exists(sp) else {}
    g = {'id': gid, 'index': idx, 'data': dat, 'display': dis}
    g['name'] = {lc: lang[lc].get(idx['name'], '') for lc in lang}
    g['desc'] = {lc: lang[lc].get(idx.get('tooltip', ''), '') for lc in lang}
    # ── 모델
    mp = f'{A}/geo_models/{rid(dis.get("model", ""))}.json'; tp = f'{A}/textures/{rid(dis.get("texture", ""))}.png'
    if os.path.exists(mp):
        gj = jload(mp); geo = gj['minecraft:geometry'][0]; bones = geo['bones']
        hide = list(HIDE_BASE)
        for typ, ba in (dat.get('builtin_attachments') or {}).items():          # 기본 장착이 아닌 내장 부착물 뼈는 숨김
            if not isinstance(ba, dict): continue
            for at in ba.get('attachments', []):
                if at != ba.get('default_attached'): hide.append(rid(at))
        try:
            Q, _ = tris(mp, tp if os.path.exists(tp) else None, hide=tuple(hide))
            P = np.concatenate([q[0] for q in Q]); lo, hi = P.min(0), P.max(0)
        except Exception as e:
            P = None; lo = hi = np.zeros(3); g['geo_err'] = str(e)
        names = [b['name'] for b in bones]
        def hid(b):
            n = b['name']; seen = set()
            while n and n not in seen:
                seen.add(n)
                if n in hide: return True
                bb = next((x for x in bones if x['name'] == n), None); n = bb.get('parent') if bb else None
            return False
        vis = [b for b in bones if not hid(b)]
        cubes = [c for b in vis for c in b.get('cubes', [])]
        rot = sum(1 for c in cubes if c.get('rotation') and any(abs(v) > 1e-6 for v in c['rotation']))
        rotb = sum(1 for b in vis if b.get('rotation') and any(abs(v) > 1e-6 for v in b['rotation']))
        sz = (hi - lo)
        prof = []
        if P is not None:
            # 옆모습 실루엣: 길이(z, 총구 = −z) 를 12 칸으로, 칸마다 위 · 아래 y
            z0, z1 = lo[2], hi[2]
            for k in range(12):
                a, b2 = z0 + (z1 - z0) * k / 12, z0 + (z1 - z0) * (k + 1) / 12
                sel = [q[0] for q in Q if q[0][:, 2].min() < b2 and q[0][:, 2].max() > a]
                if sel:
                    S = np.concatenate(sel); prof.append([round(float(a), 1), round(float(S[:, 1].min()), 1), round(float(S[:, 1].max()), 1), round(float(S[:, 0].max() - S[:, 0].min()), 1)])
        # 부위별 크기: 삼각형마다 뼈 → 가장 가까운 '부위 이름' 조상
        par = {b['name']: b.get('parent') for b in bones}
        def part_of(n):
            m = n
            while m:
                l = m.lower()
                for k, ko in PARTS:
                    if k in l: return f'{ko} ({m})'
                m = par.get(m)
            return '기타 (' + n + ')'
        parts = {}
        if P is not None:
            for q in Q:
                k = part_of(q[4]); a = q[0]
                if k in parts: lo2, hi2 = parts[k]; parts[k] = (np.minimum(lo2, a.min(0)), np.maximum(hi2, a.max(0)))
                else: parts[k] = (a.min(0), a.max(0))
        ncube = collections.Counter()
        for b in vis:
            if b.get('cubes'): ncube[part_of(b['name'])] += len(b['cubes'])
        partl = sorted(([k, [round(float(v), 2) for v in lo2], [round(float(v), 2) for v in hi2], ncube.get(k, 0)] for k, (lo2, hi2) in parts.items()), key=lambda r: r[1][2])
        piv = {n: b.get('pivot') for b in bones for n in (b['name'],) if n in ('root', 'muzzle_pos', 'idle_view', 'iron_view', 'righthand', 'lefthand', 'stock_pos', 'scope_pos', 'shell', 'camera', 'thirdperson_hand', 'ground', 'fixed', 'refit_view')}
        g['geo'] = {'tex_decl': [geo['description'].get('texture_width'), geo['description'].get('texture_height')], 'bones': len(bones), 'bones_visible': len(vis),
                    'cubes': len(cubes), 'cubes_all': sum(len(b.get('cubes', [])) for b in bones), 'rot_cubes': rot, 'rot_bones': rotb,
                    'inflate': sorted(set(round(c.get('inflate', 0), 3) for c in cubes)),
                    'min_cube': round(min((min(v for v in c['size'] if v > 0) for c in cubes if any(v > 0 for v in c['size'])), default=0), 3),
                    'bbox_lo': [round(float(v), 2) for v in lo], 'bbox_hi': [round(float(v), 2) for v in hi],
                    'size_xyz': [round(float(v), 2) for v in sz], 'profile': prof, 'pivots': piv, 'parts': partl,
                    'hidden': sorted(set(hide) & set(names)),
                    'func_bones': [n for n in names if any(f in n.lower() for f in FUNC)], 'all_bones': names}
    if os.path.exists(tp):
        im = Image.open(tp).convert('RGBA'); g['tex_px'] = list(im.size)
        a = np.asarray(im); m = a[..., 3] > 128; px = a[m][:, :3]
        if len(px):
            q = (px // 24) * 24 + 12; keys, cnt = np.unique(q, axis=0, return_counts=True); o = np.argsort(-cnt)[:8]
            g['palette'] = [['#%02x%02x%02x' % tuple(int(v) for v in keys[i]), round(float(cnt[i]) / len(px) * 100, 1)] for i in o]
            g['tex_fill'] = round(float(m.mean()) * 100, 1)
    # ── 동작
    ap = f'{A}/animations/{rid(dis.get("animation", ""))}.animation.json'
    if os.path.exists(ap):
        aj = jload(ap); g['anims'] = {k: round(float(v.get('animation_length', 0)), 3) for k, v in aj.get('animations', {}).items()}
        g['anim_bones'] = sorted({b for v in aj.get('animations', {}).values() for b in v.get('bones', {})})
    # ── 소리 · 제작 · 부착물
    sd = f'{A}/tacz_sounds/{gid}'
    g['sound_files'] = sorted(os.path.basename(f)[:-4] for f in glob.glob(f'{sd}/*.ogg'))
    for rp in (f'{C}/recipe/gun/{gid}.json', f'{D}/recipes/gun/{gid}.json'):
        if os.path.exists(rp): g['recipe'] = jload(rp); break
    tg = f'{D}/tacz_tags/attachments/allow_attachments/{gid}.json'
    if os.path.exists(tg): g['allow_tag'] = jload(tg)
    guns[gid] = g

# 탄약
ammo = {}
for ip in sorted(glob.glob(f'{D}/index/ammo/*.json')):
    aid = os.path.basename(ip)[:-5]; ai = jload(ip); ammo[aid] = {'index': ai, 'name': {lc: lang[lc].get(ai.get('name', ''), '') for lc in lang}}
    dsp = f'{A}/display/ammo/{rid(ai.get("display", ""))}.json'
    if os.path.exists(dsp): ammo[aid]['display'] = jload(dsp)
json.dump({'guns': guns, 'ammo': ammo, 'info': jload(f'{A}/gunpack_info.json')}, open(OUT, 'w'), ensure_ascii=False, indent=1)
print(len(guns), 'guns', len(ammo), 'ammo', sum(1 for g in guns.values() if 'geo' in g), 'with geo')

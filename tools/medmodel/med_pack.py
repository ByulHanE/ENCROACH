"""잠식 의료품 6종을 총기 팩에 LR Tactical 소모품으로 넣음 (요구 #304 ④). 근접무기(melee_pack.py)와 같은 방식.
바탕 아이템 lrtactical:consumable + custom_data ConsumableId = encroach_gun:<id>. 제작법 없음(전리품만).
  python3 med_pack.py [id ...]
순서: med6.py 모델 → 가운데 맞춤 · 손/카메라 뼈 붙인 소모품 geo → 텍스처 → 동작(med_anim.py) → 슬롯 아이콘 → display · index · lang."""
import sys, os, json, math, shutil, subprocess
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, HERE)
from render import render
ROOT = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun'
A = f'{ROOT}/assets/encroach_gun'; DT = f'{ROOT}/data/encroach_gun'
TMP = '/tmp/med6'
CAM_OFF = np.array([6.0, 8.0, 12.0])          # 근접무기와 같은 손잡이 → 카메라 거리


def W(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False); open(p, 'a').write('\n')


# 사용자 결정 (#304): 일반 이름 · 전리품만 · 동작이 보이게 조금 길게 · 지혈대 = 팔다리, 주입기 = 어디나 · 알루미늄 부목 3회
#  data: 시간은 틱(20 = 1초). 효과(부위 치료)는 잠식 BodyConfig [medical] 표가 정함 — 여기 heal 은 0.
SPEC = {
    'aseptic_bandage': dict(sort=40, use=50, cd=20, stack=4, dur=0, draw=10, put=8, mode='hold',
        ko=('무균 붕대', '포장을 뜯어 감는 1회용 거즈 붕대. 가벼운 출혈 한 곳을 멎게 한다.'),
        en=('Sterile Bandage', 'Single-use gauze roll in a sterile pouch. Stops one light bleed.')),
    'army_bandage': dict(sort=41, use=50, cd=20, stack=1, dur=2, draw=10, put=8, mode='hold',
        ko=('군용 붕대', '압박 고리가 달린 군용 탄력 붕대. 가벼운 출혈을 두 번 멎게 한다.'),
        en=('Army Bandage', 'Elastic field dressing with a pressure bar. Stops a light bleed — two uses.')),
    'tourniquet': dict(sort=42, use=70, cd=30, stack=2, dur=0, draw=10, put=8, mode='hold',
        ko=('회전식 지혈대', '팔이나 다리에 감고 막대를 돌려 조이는 지혈대. 팔다리의 심한 출혈 한 곳을 멎게 한다.'),
        en=('Windlass Tourniquet', 'Wrap it around a limb and twist the rod. Stops one heavy bleed on an arm or leg.')),
    'hemostatic': dict(sort=43, use=60, cd=30, stack=1, dur=3, draw=10, put=8, mode='hold',
        ko=('지혈 과립 주입기', '상처에 지혈 과립을 밀어 넣는 주입기. 몸통까지 어디든 심한 출혈을 멎게 한다. 세 번 쓸 수 있다.'),
        en=('Hemostatic Applicator', 'Pushes clotting granules into the wound. Stops a heavy bleed anywhere, even the torso. Three uses.')),
    'splint': dict(sort=44, use=100, cd=40, stack=1, dur=0, draw=12, put=10, mode='toggle',
        ko=('고정 부목', '접어 세우는 골판지 부목. 부러진 팔다리 한 곳을 고정한다.'),
        en=('Folding Splint', 'A cardboard splint that folds into a trough. Sets one broken limb.')),
    'alu_splint': dict(sort=45, use=80, cd=40, stack=1, dur=3, draw=12, put=10, mode='toggle',
        ko=('알루미늄 부목', '말아 둔 알루미늄 심 부목. 구부려 대면 부러진 팔다리를 고정한다. 세 번 쓸 수 있다.'),
        en=('Aluminum Splint', 'A rolled, moldable aluminum splint. Sets a broken limb — three uses.')),
}
# 감은 고리: (색을 빌려 올 뼈, 폭, 반지름, 두께) — 단위 = geo (2.2cm)
WRAP = {'aseptic_bandage': ('roll', 1.8, 2.55, 0.3), 'army_bandage': ('roll', 3.6, 2.6, 0.35), 'tourniquet': ('band', 1.7, 2.5, 0.25)}
# 크기 줄임 (12/7 요청 → '알맞게, 너무 크지 않게'): 지혈대 1/2 · 고정 부목 0.36 · 알루미늄 부목 0.45 — 물건 뼈만 (손목 감는 고리는 팔 크기 그대로)
SCALE = {'tourniquet': 0.5, 'splint': 0.36, 'alu_splint': 0.45}
# 3인칭 · 바닥 · 액자 표시 (모델 가운데 = 원점, 1단위 2.2cm)
TF = {
    'aseptic_bandage': dict(tp=([0, -1.2, -0.5], [0, 0, 0], 0.9), ground=1.6, fixed=3.0),
    'army_bandage': dict(tp=([0, -1.5, -0.5], [0, 90, 0], 0.8), ground=1.4, fixed=2.4),
    'tourniquet': dict(tp=([0, -1.2, -0.5], [0, 0, 0], 0.8), ground=1.3, fixed=2.2),
    'hemostatic': dict(tp=([0, -0.8, -1.0], [-30, 0, 0], 0.8), ground=1.3, fixed=2.2),
    'splint': dict(tp=([0, -2.0, -1.0], [0, 0, 0], 0.6), ground=1.0, fixed=1.4),
    'alu_splint': dict(tp=([0, -1.5, -0.5], [0, 90, 0], 0.8), ground=1.4, fixed=2.4),
}


def bone(name, parent=None, pivot=(0, 0, 0), rotation=None, cubes=None):
    b = {'name': name, 'pivot': [round(float(x), 5) for x in pivot]}
    if parent: b['parent'] = parent
    if rotation: b['rotation'] = rotation
    if cubes: b['cubes'] = cubes
    return b


def armcube(x0):
    return [{'origin': [x0, 8, 6], 'size': [3, 12, 4], 'uv': {f: {'uv': [0, 0], 'uv_size': [2, 2]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]


FLAT_L, FLAT_Y0, FLAT_Y1, FLAT_B, FLAT_W = 15.0, -0.54, -0.14, 1.6, 3.75      # 펴진 부목 (cm): 길이 · 두께 위아래 · 가운데 반폭 · 전체 반폭


def alu_flat(sh):
    """알루미늄 부목이 풀려 펴진 판 (요구 #304 ⑤): 가운데 판(flat) + 양옆 날개(flat_l/flat_r, 길이 방향 접는 선에서 꺾여 U자 홈).
    두루마리 아래 닿는 점(cm X=0)에서 +X 로 15cm. 평소엔 1/50 크기라 안 보이고, 펴는 동안 동작에서 길이 방향으로 키움.
    안쪽(팔 닿는 면, 위) = 진회색 스펀지, 나머지 = 주황 스펀지 (텍스처의 같은 색 화소를 씀)."""
    from med6 import S
    k = 1 / 50.0
    def g(X, Y, Z): return np.array([Z * S, Y * S, -X * S])
    ORANGE, GREY = [6, 0], [31, 6]
    ym = (FLAT_Y0 + FLAT_Y1) / 2
    P0 = g(0, ym, 0)
    def cube(z0, z1, piv):
        lo = g(FLAT_L, FLAT_Y0, z0); hi = g(0, FLAT_Y1, z1)
        lo, hi = np.minimum(lo, hi), np.maximum(lo, hi)
        lo = P0 + (lo - P0) * k; hi = P0 + (hi - P0) * k
        uv = {f: {'uv': list(GREY if f == 'up' else ORANGE), 'uv_size': [1, 1]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
        return {'origin': sh(lo), 'size': [round(float(v), 6) for v in hi - lo], 'uv': uv}
    out = [bone('flat', 'item', sh(P0), cubes=[cube(-FLAT_B, FLAT_B, P0)])]
    for nm, z0, z1, ze in (('flat_l', FLAT_B, FLAT_W, FLAT_B), ('flat_r', -FLAT_W, -FLAT_B, -FLAT_B)):
        pv = P0 + (g(0, ym, ze) - P0) * k
        out.append(bone(nm, 'flat', sh(pv), cubes=[cube(z0 - 0.02 * np.sign(ze), z1, pv)]))
    return out


def make_geo(i):
    """med6 모델 → 소모품 geo: 물건 가운데를 원점으로 옮기고, 물건 뼈(옛 root → item, 긴 축(−z)을 +y 로 세움) 위에 root ·
    손(lefthand/righthand + _pos) · camera · views/idle_view 를 붙임."""
    d = json.load(open(f'{TMP}/{i}_geo.json')); g = d['minecraft:geometry'][0]
    pts = []
    for b in g['bones']:
        for c in b.get('cubes', []):
            o = np.array(c['origin']); s = np.array(c['size']); pts += [o, o + s]
    P = np.array(pts); ctr = (P.min(0) + P.max(0)) / 2; ext = P.max(0) - P.min(0)
    def sh(v): return [round(float(x), 5) for x in (np.array(v, float) - ctr)]
    bones = [bone('root', None, (0, 0, 0))]
    for b in g['bones']:
        b = dict(b); b['pivot'] = sh(b['pivot'])
        for c in b.get('cubes', []):
            c['origin'] = sh(c['origin'])
            if 'pivot' in c: c['pivot'] = sh(c['pivot'])
        if b['name'] == 'root':
            b['name'] = 'item'; b['parent'] = 'root'; b['pivot'] = [0, 0, 0]; b['rotation'] = [-90, 0, 0]
        elif b.get('parent') == 'root':
            b['parent'] = 'item'
        bones.append(b)
    # 감은 고리 (요구 #304 ⑤): 왼 손목을 감싸는 16각 고리. 평소엔 1/50 크기라 안 보이고, 감는 동안 동작에서 50배로 키움.
    W = WRAP.get(i)
    if W:
        src_bone, width, rad, th = W
        uv = None
        for b in bones:
            if b['name'] == src_bone and b.get('cubes'):
                f = b['cubes'][0]['uv']; uv = (f.get('up') or f.get('north') or next(iter(f.values())))['uv']; break
        k = 1 / 50.0; cubes = []
        for n in range(16):
            a = (n + 0.5) * 2 * math.pi / 16; L = 2 * rad * math.tan(math.pi / 16) * 1.05
            pc = np.array([math.cos(a), 0, math.sin(a)]) * (rad - th / 2) * k
            cubes.append({'origin': [round(float(v), 6) for v in pc - np.array([th, width, L]) * k / 2], 'size': [round(v * k, 6) for v in (th, width, L)],
                          'pivot': [round(float(v), 6) for v in pc], 'rotation': [0, -math.degrees(a), 0],
                          'uv': {f: {'uv': list(uv), 'uv_size': [1, 1]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}})
        bones.append(bone('wrap', 'root', (0, 0, 0), cubes=cubes))
    if i == 'alu_splint':
        bones += alu_flat(sh)
    k = SCALE.get(i, 1.0)
    if k != 1.0:                                    # 물건 뼈(root · wrap 제외)를 원점 기준으로 k 배
        def ks(v): return [round(float(x) * k, 6) for x in v]
        for b in bones:
            if b['name'] in ('root', 'wrap'): continue
            b['pivot'] = ks(b['pivot'])
            for c in b.get('cubes', []):
                c['origin'] = ks(c['origin']); c['size'] = ks(c['size'])
                if 'pivot' in c: c['pivot'] = ks(c['pivot'])
        ext = ext * k
    cam = CAM_OFF
    bones += [bone('righthand', 'root', (6, 19, 8)), bone('righthand_pos', 'righthand', (0, 8, 8), cubes=armcube(4)),
              bone('lefthand', 'root', (-6, 19, 8)), bone('lefthand_pos', 'lefthand', (0, 8, 8), cubes=armcube(-7)),
              bone('camera', None, cam), bone('views'), bone('idle_view', 'views', cam)]
    g['bones'] = bones
    g['description']['identifier'] = 'geometry.encroach_med_' + i
    g['description'].update({'visible_bounds_width': 6, 'visible_bounds_height': 5, 'visible_bounds_offset': [0, 1.5, 0]})
    return d, float(ext[2])          # 긴 축(geo z) 길이


def slot_icon(geo_path, tex_path, out, yaw=35, pitch=28):
    from render import V_persp
    im, _, _ = render(geo_path, tex_path, V_persp(yaw, pitch), W=1200, H=1200, hide=('camera', 'views', 'lefthand', 'righthand'),
                      outline=True, light=(-0.25, 0.85, 0.6))
    a = np.asarray(im).astype(float); a[..., :3] = np.clip(a[..., :3] * 1.12 + 6, 0, 255); im = Image.fromarray(a.astype(np.uint8), 'RGBA').crop(im.getbbox())
    k = min(60 / im.width, 60 / im.height); im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.LANCZOS)
    sl = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); sl.paste(im, ((64 - im.width) // 2, (64 - im.height) // 2), im); sl.save(out)


def install(i):
    s = SPEC[i]
    subprocess.run([sys.executable, f'{HERE}/med6.py', i], check=True)
    d, L = make_geo(i)
    for sub in ('geo_models/consumable', 'textures/consumable/slot', 'animations/consumable'): os.makedirs(f'{A}/{sub}', exist_ok=True)
    gp = f'{A}/geo_models/consumable/{i}_geo.json'; json.dump(d, open(gp, 'w'), indent=1)
    tp = f'{A}/textures/consumable/{i}_uv.png'; shutil.copy(f'{TMP}/{i}_tex.png', tp)
    json.dump({'len': L}, open(f'{TMP}/{i}_meta.json', 'w'))
    subprocess.run([sys.executable, f'{HERE}/med_anim.py', i, f'{A}/animations/consumable/{i}.animation.json'], check=True)
    subprocess.run([sys.executable, '/home/claude/encroach/tools/anim_euler_fix.py', f'{A}/animations/consumable/{i}.animation.json'], check=True)   # 360도 돎 방지 (12/7)
    slot_icon(gp, tp, f'{A}/textures/consumable/slot/{i}.png')
    t = TF[i]; (tt, tr, ts) = t['tp']
    third = {'translation': tt, 'rotation': tr, 'scale': [ts] * 3}
    W(f'{A}/display/consumable/{i}.json', {
        'model': f'encroach_gun:consumable/{i}_geo', 'animation': f'encroach_gun:consumable/{i}',
        'state_machine': 'lrtactical:consumable_state_machine',
        'texture': f'encroach_gun:consumable/{i}_uv', 'slot_texture': f'encroach_gun:consumable/slot/{i}', 'display_offset': [0, 0.5, 0],
        'transforms': {'thirdperson_righthand': third, 'thirdperson_lefthand': third,
                       'ground': {'translation': [0, -2, 0], 'scale': [t['ground']] * 3},
                       'head': {'translation': [0, 5, 0], 'scale': [1.2] * 3},
                       'fixed': {'translation': [0, 0, 0], 'rotation': [0, 90, 0], 'scale': [t['fixed']] * 3}}})
    data = {'use_duration': s['use'], 'cooldown': s['cd'], 'cooldown_category': 'lrtactical:medical', 'stack_size': s['stack'],
            'max_durability': s['dur'], 'durability_damage': 1, 'draw_time': s['draw'], 'put_away_time': s['put'],
            'heal': 0.0, 'use_mode': s['mode']}
    W(f'{DT}/index/consumable/{i}.json', {'sort': s['sort'], 'name': f'encroach_gun.consumable.{i}.name', 'tooltip': f'encroach_gun.consumable.{i}.desc',
                                          'base_item': 'lrtactical:consumable', 'data': data})
    for lang, (name, desc) in (('ko_kr', s['ko']), ('en_us', s['en'])):
        p = f'{A}/lang/{lang}.json'; dd = json.load(open(p))
        dd[f'encroach_gun.consumable.{i}.name'] = name; dd[f'encroach_gun.consumable.{i}.desc'] = desc; W(p, dd)
    nc = sum(len(b.get('cubes', [])) for b in d['minecraft:geometry'][0]['bones'])
    print('installed', i, 'cubes', nc, 'len', round(L, 2))


if __name__ == '__main__':
    for i in (sys.argv[1:] or list(SPEC)): install(i)

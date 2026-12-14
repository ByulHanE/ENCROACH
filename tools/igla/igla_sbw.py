"""9K38 이글라 — Superb Warfare 0.8.9.2 의 이글라 모델을 바탕으로 고침 (요구 #273).
원작: Superb Warfare (Atsuishio · Roki27 · Light_Quanta 외), GNU GPL v3.0 — 모델(geo) · 텍스처를 가져와 아래처럼 바꿈:
  · TaCZ 총 구조로 다시 묶음: 그립스톡(원작 bone21) = gun_and_righthand / 전지 · 냉각 장치 BCU(원작 head) + 왼손 = mag_and_lefthand
    / 발사관 · 띠 · 조준경(원작 main · deco · scp) = magazine (재장전 때 통째로 바꿈)
  · 크기 ×1.5 (실물 약 1.7m) · 관 앞 속 미사일 머리 추가 · 관 뒤 아래 멜빵 고리 추가
  · 텍스처: 조준경 렌즈 호박색 · BCU 에 흰 띠 · 올리브색 조금 갈색 쪽
좌표: TaCZ/Bedrock 모델 공간 (−z 앞, +x 총의 왼쪽, y 위). 원작 전체 기울기(9k333, X −5°)는 각 묶음에 같은 회전 뼈로 넣음."""
import json, sys, copy, os
import numpy as np
from PIL import Image

K = 1.5
S = '/tmp/sbw_jar/x/assets/superbwarfare'
SRC_GEO = f'{S}/geo/igla_9k38.geo.json'; SRC_TEX = f'{S}/textures/item/igla_9k38.png'
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/igla'
GRIP = (-3.9, 0.3, -9.3)             # 그립스톡 손잡이 (오른손)
AX = (-4.0, 7.5)                     # 관 축 x, y (기울기 전)
def sc(v): return [round(x * K, 5) for x in v]
def scale_cube(c):
    c = copy.deepcopy(c); c['origin'] = sc(c['origin']); c['size'] = sc(c['size'])
    if 'pivot' in c: c['pivot'] = sc(c['pivot'])
    if 'inflate' in c: c['inflate'] = round(c['inflate'] * K, 5)
    return c
SW = {'ring': (120, 120), 'seek': (122, 120), 'glass': (124, 120), 'arm': (120, 122)}   # 128 기준 빈 칸 (2×2)
def uvall(key, faces=('north', 'south', 'east', 'west', 'up', 'down')):
    u, v = SW[key]; return {f: {'uv': [u, v], 'uv_size': [2, 2]} for f in faces}
def arm_cube(x0, x1): return {'origin': [x0, 8, 6], 'size': [x1 - x0, 12, 4], 'uv': uvall('arm')}

def convert(src):
    Sb = {b['name']: b for b in src}
    kids = {}
    for b in src: kids.setdefault(b.get('parent'), []).append(b['name'])
    out = []
    def B(name, parent, pivot, rot=None, cubes=None):
        b = {'name': name, 'pivot': [round(x, 5) for x in pivot]}
        if parent: b['parent'] = parent
        if rot: b['rotation'] = rot
        if cubes: b['cubes'] = cubes
        out.append(b); return b
    def copytree(n, parent):                       # 원작 뼈와 그 아래를 그대로 (이름 앞에 s_)
        b = Sb[n]; B('s_' + n, parent, sc(b['pivot']), rot=b.get('rotation'), cubes=[scale_cube(c) for c in b.get('cubes', [])])
        for k in kids.get(n, []):
            if k not in ('Lefthand', 'Righthand', 'bone21'): copytree(k, 's_' + n)       # bone21(그립스톡)은 원작에서 main 아래지만 따로 (오른손 쪽)
    T9 = Sb['9k333']; tp = sc(T9['pivot']); trot = T9.get('rotation')
    gp = sc(GRIP)
    B('root', None, gp)
    # 그립스톡 (오른손)
    B('gun_and_righthand', 'root', gp)
    B('righthand', 'gun_and_righthand', [6, 19, 8]); B('righthand_pos', 'righthand', [0, 8, 8], cubes=[arm_cube(4, 7)])
    B('igla', 'gun_and_righthand', gp)
    B('tilt_grip', 'igla', tp, rot=trot); copytree('bone21', 'tilt_grip')
    B('constraint', 'gun_and_righthand', gp)
    # BCU (전지 · 냉각 장치) + 왼손
    hp = sc(Sb['head']['pivot'])
    B('mag_and_lefthand', 'root', hp)
    B('lefthand', 'mag_and_lefthand', [-6, 19, 8]); B('lefthand_pos', 'lefthand', [0, 8, 8], cubes=[arm_cube(-7, -4)])
    B('bcu', 'mag_and_lefthand', hp)
    B('tilt_bcu', 'bcu', tp, rot=trot); copytree('head', 'tilt_bcu')
    # 발사관 (재장전 때 바꿈) + 조준경
    B('mag_and_bullet', 'root', tp)
    B('magazine', 'mag_and_bullet', tp); B('mag_standard', 'magazine', tp)
    B('tilt_tube', 'mag_standard', tp, rot=trot)
    for n in ('main', 'deco', 'scp'): copytree(n, 'tilt_tube')
    # 관 앞 속 미사일 머리 (잠식 추가): 관 앞끝(z −22.5) 안쪽
    ax = sc((AX[0], AX[1], 0))
    B('bullet_in_mag', 'tilt_tube', tp, cubes=[
        {'origin': [ax[0] - 1.4, ax[1] - 1.4, round(-22.0 * K, 4)], 'size': [2.8, 2.8, 1.2], 'pivot': [ax[0], ax[1], -33], 'rotation': [0, 0, r], 'uv': uvall('seek')}
        for r in (0, 45)] + [{'origin': [ax[0] - 0.8, ax[1] - 0.8, round(-22.0 * K, 4) - 0.3], 'size': [1.6, 1.6, 0.3], 'uv': uvall('glass')}])
    # 멜빵 고리 (잠식 추가): 관 뒤쪽 아래
    rz = 24.0
    B('sling_ring', 'tilt_tube', tp, cubes=[
        {'origin': sc((-4.15, 5.25, rz)), 'size': sc((0.3, 0.85, 0.2)), 'uv': uvall('ring')},
        {'origin': sc((-4.15, 5.25, rz + 1.3)), 'size': sc((0.3, 0.85, 0.2)), 'uv': uvall('ring')},
        {'origin': sc((-4.15, 5.1, rz)), 'size': sc((0.3, 0.2, 1.5)), 'uv': uvall('ring')}])
    B('additional_magazine', 'root', tp)
    # 총구 (관 앞)
    mz = sc((AX[0], AX[1], -23.4)); mf = sc((AX[0], AX[1], -24.4))
    B('positioning2', 'tilt_tube', mz); B('muzzle_pos', 'positioning2', mz); B('muzzle_flash', 'positioning2', mf)
    # 시점 · 위치 노드 (그림 보고 맞춤)
    idle = [gp[0] + 6.0, gp[1] + 14.0, gp[2] + 30.0]
    eye = sc((-2.46, 9.56, -2.8)); iron = [eye[0], eye[1] + 0.2, eye[2] + 6.0]
    B('camera', None, [idle[0], idle[1], idle[2] - 1.0])
    B('view', None, [0, 0, 0]); B('idle_view', 'view', idle); B('iron_view', 'view', iron)
    B('refit_view', 'view', [40, 12, 6], rot=[0, 89.9, 0])
    B('positioning', None, [0, 0, 0])
    B('thirdperson_hand', 'positioning', gp, rot=[-26, 0, 0])   # 3인칭: 재블린 자세(encroach_javelin) — 팔을 든 만큼 되돌림
    B('fixed', 'positioning', sc((-4.0, 4.0, 5.0)), rot=[0, 90, 0])
    B('ground', 'positioning', sc((-4.0, -2.0, 5.0)))
    return out

def texture():
    im = Image.open(SRC_TEX).convert('RGBA'); a = np.array(im).astype(float); f = im.width // 128
    for key in SW:
        u, v = SW[key]; assert a[v * f:(v + 2) * f, u * f:(u + 2) * f, 3].max() == 0, key
    r, g, b, al = a[..., 0], a[..., 1], a[..., 2], a[..., 3]
    olive = (al > 0) & (g > b + 12) & (g >= r - 4)
    blue = (al > 0) & (b > r + 30) & (b > g + 5)
    a[..., 0] = np.where(olive, r * 1.05 + 2, np.where(blue, 225, r)); a[..., 1] = np.where(olive, g * 0.98, np.where(blue, 150 + (g - g.min()) * 0.1, g))
    a[..., 2] = np.where(olive, b * 0.9, np.where(blue, 50, b))
    for key, col in (('ring', (60, 62, 58)), ('seek', (78, 84, 90)), ('glass', (150, 200, 220)), ('arm', (200, 160, 130))):
        u, v = SW[key]; a[v * f:(v + 2) * f, u * f:(u + 2) * f] = col + (255,)
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')

def bcu_band(geo_bones, tex):
    """BCU 원통 앞 · 뒤 끝 가까이에 흰 띠 (가운데는 고리에 가려서)."""
    a = np.array(tex).astype(float); f = tex.width // 128
    for b in geo_bones:
        if b['name'] != 's_head': continue
        for c in b.get('cubes', []):
            for face in ('east', 'west', 'up', 'down'):
                fu = c['uv'].get(face)
                if not fu: continue
                u, v = fu['uv']; w, h = fu['uv_size']
                for f0, f1 in ((0.06, 0.2), (0.86, 0.97)):   # 앞 · 뒤 끝 가까이 (가운데는 고리에 가림)
                    if abs(h) >= abs(w):                   # 세로로 긴 면 (z 가 v 방향)
                        ys = sorted((int((v + h * f0) * f), int((v + h * f1) * f) + 1)); xs = sorted((int(u * f), int((u + w) * f)))
                    else:
                        xs = sorted((int((u + w * f0) * f), int((u + w * f1) * f) + 1)); ys = sorted((int(v * f), int((v + h) * f)))
                    a[ys[0]:ys[1], xs[0]:xs[1], :3] = (218, 214, 196)
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    g = json.load(open(SRC_GEO))['minecraft:geometry'][0]
    bones = convert(g['bones'])
    _n = [b['name'] for b in bones]; assert len(_n) == len(set(_n)), [x for x in _n if _n.count(x) > 1]   # 같은 이름 뼈 금지
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.igla', 'texture_width': 128, 'texture_height': 128,
            'visible_bounds_width': 8, 'visible_bounds_height': 3, 'visible_bounds_offset': [0, 0.75, 0]}, 'bones': bones}]}
    json.dump(geo, open(f'{OUT}/igla_geo.json', 'w'), indent=1)
    bcu_band(bones, texture()).save(f'{OUT}/igla_tex.png')
    print('bones', len(bones), 'cubes', sum(len(b.get('cubes', [])) for b in bones))

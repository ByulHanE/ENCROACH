"""사제 파이프 샷건 — Superb Warfare 0.8.9.2 의 수제 산탄총(homemade_shotgun) 모델을 바탕으로 고침 (요구 #278).
원작: Superb Warfare (Atsuishio · Roki27 · Light_Quanta 외), GNU GPL v3.0 — 모델(geo) · 텍스처를 가져와 아래처럼 바꿈:
  · TaCZ 총 구조로 다시 묶음: 나무 판 · 손잡이 · 관 2개 · 테이프 · 마개 = gun_and_righthand, 왼손 = mag_and_lefthand,
    관 사이 꽂을대(원작 gunzi) = ramrod (재장전 때 뽑아 다짐), 탄 2발(원작 shell1 · shell2) = magazine 아래 shell_l · shell_r
  · 크기 ×1.2 (약 27cm)
  · 다른 점(아주 조금): 총구 끝 녹 띠 2개 · 관 앞쪽 노란 테이프 한 줄(잠식 추가) · 나무 판 조금 따뜻하게 · 테이프 조금 회색
좌표: TaCZ/Bedrock 모델 공간 (−z 앞, +x 총의 왼쪽, y 위)."""
import json, sys, copy, os
import numpy as np
from PIL import Image

K = 1.2
SRC_GEO = '/tmp/sbw_jar/x/assets/superbwarfare/geo/homemade_shotgun.geo.json'
SRC_TEX = '/tmp/sbw_jar/x/assets/superbwarfare/textures/item/homemade_shotgun.png'
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/ps'
GRIP = (0.0, 0.6, 6.0)                       # 권총 손잡이 (오른손)
FORE = (0.0, 2.6, -1.0)                      # 나무 판 앞 아래 (왼손 받침)
PIPE_L, PIPE_R, PIPE_Y = 0.76, -0.76, 4.42   # 관 중심 x · y (원작), 총구 z −4.01, 뒤 마개 z 5.68
MUZ_Z = -4.01

def sc(v): return [round(x * K, 5) for x in v]
def scale_cube(c):
    c = copy.deepcopy(c)
    c['origin'] = sc(c['origin']); c['size'] = sc(c['size'])
    if 'pivot' in c: c['pivot'] = sc(c['pivot'])
    if 'inflate' in c: c['inflate'] = round(c['inflate'] * K, 5)
    return c
# 잠식 추가 큐브: 텍스처 빈 칸 (64 선언 기준 2×2)
SW = {'rust': (46, 62), 'yellow': (40, 62), 'arm': (52, 62), 'black': (34, 62)}
def uvall(key, faces=('north', 'south', 'east', 'west', 'up', 'down')):
    u, v = SW[key]; return {f: {'uv': [u, v], 'uv_size': [2, 2]} for f in faces}
def arm_cube(x0, x1): return {'origin': [x0, 8, 6], 'size': [x1 - x0, 12, 4], 'uv': uvall('arm')}

def convert(src):
    S = {b['name']: b for b in src}
    out = []
    def B(name, parent, pivot, rot=None, cubes=None):
        b = {'name': name, 'pivot': [round(x, 5) for x in pivot]}
        if parent: b['parent'] = parent
        if rot: b['rotation'] = rot
        if cubes: b['cubes'] = cubes
        out.append(b); return b
    def copyb(n, parent, newname=None):
        b = S[n]; B(newname or 's_' + n, parent, sc(b['pivot']), rot=b.get('rotation'), cubes=[scale_cube(c) for c in b.get('cubes', [])])
    gp = sc(GRIP)
    B('root', None, gp)
    B('gun_and_righthand', 'root', gp)
    B('righthand', 'gun_and_righthand', [6, 19, 8]); B('righthand_pos', 'righthand', [0, 8, 8], cubes=[arm_cube(4, 7)])
    B('pipe_shotgun', 'gun_and_righthand', gp)
    copyb('homemade_shotgun', 'pipe_shotgun', 's_body')                    # 나무 판 · 손잡이 · 전선 · 방아쇠 단추
    for n in ('guan2', 'guan3'): copyb(n, 's_body')
    for n, p in (('gai2', 'guan2'), ('gai3', 'guan3')): copyb(n, 's_' + p)
    copyb('jiaodai2', 's_body', 's_tape')
    for n in ('group7', 'group8', 'group9', 'group10', 'group11', 'group12'): copyb(n, 's_tape')
    # 잠식 추가: 총구 녹 띠 2개 + 노란 테이프 한 줄
    ro, t = 0.62, 0.16                                                     # 녹 띠 = 관 둘레 네모 고리 (속은 비어 총구가 보임)
    ring = []
    for x in (PIPE_L, PIPE_R):
        for (ox, oy, w, h) in ((x - ro, PIPE_Y + ro - t, 2 * ro, t), (x - ro, PIPE_Y - ro, 2 * ro, t), (x - ro, PIPE_Y - ro + t, t, 2 * ro - 2 * t), (x + ro - t, PIPE_Y - ro + t, t, 2 * ro - 2 * t)):
            ring.append({'origin': sc((ox, oy, MUZ_Z + 0.05)), 'size': sc((w, h, 0.32)), 'uv': uvall('rust')})
    B('rust_rings', 's_body', sc((0, PIPE_Y, MUZ_Z)), cubes=ring)
    z0, dz = -2.55, 0.34                                                   # 노란 테이프: 두 관 바깥만 감음 (관 속은 비움)
    B('yellow_tape', 's_body', sc((0, PIPE_Y, -2.4)), cubes=[{'origin': sc(o), 'size': sc(z), 'uv': uvall('yellow')} for o, z in (
        ((-1.44, 4.99, z0), (2.88, 0.1, dz)), ((-1.44, 3.77, z0), (2.88, 0.1, dz)), ((1.33, 3.87, z0), (0.11, 1.12, dz)), ((-1.44, 3.87, z0), (0.11, 1.12, dz)))])
    copyb('gunzi', 'pipe_shotgun', 'ramrod')                                 # 꽂을대 (판 아래) — 1인칭에서 보이게 조금 굵게 (잠식)
    for c in out[-1]['cubes']: c['inflate'] = 0.1
    B('constraint', 'gun_and_righthand', gp)
    # 왼손 (판 앞 아래 받침)
    B('mag_and_lefthand', 'root', sc(FORE))
    B('lefthand', 'mag_and_lefthand', [-6, 19, 8]); B('lefthand_pos', 'lefthand', [0, 8, 8], cubes=[arm_cube(-7, -4)])
    # 탄 2발 (관 안, 뒤 마개 앞). 재장전 때 총구로 넣음
    sp = sc(S['shell1']['pivot'])
    B('mag_and_bullet', 'gun_and_righthand', sp)
    B('magazine', 'mag_and_bullet', sp)
    B('mag_standard', 'magazine', sp)
    copyb('shell1', 'mag_standard', 'shell_l'); copyb('shell2', 'mag_standard', 'shell_r')
    B('bullet_in_mag', 'mag_standard', sp)
    B('additional_magazine', 'root', sp)
    # 총구
    mz = sc((0.0, PIPE_Y, MUZ_Z - 0.1)); mf = sc((0.0, PIPE_Y, MUZ_Z - 0.6))
    B('positioning2', 'pipe_shotgun', mz); B('muzzle_pos', 'positioning2', mz); B('muzzle_flash', 'positioning2', mf)
    # 시점 · 위치 노드 (4단계에서 그림 보며 맞춤)
    idle = [3.0, 7.0, 14.5]; iron = [0.0, 6.7, 16.5]                    # 대기: 손잡이 오른쪽 위 뒤 · 조준: 두 관 사이 홈 위(관 위끝 6.0) 줄
    B('camera', None, [idle[0], idle[1], idle[2] - 1.0])
    B('view', None, [0, 0, 0]); B('idle_view', 'view', idle); B('iron_view', 'view', iron)
    B('refit_view', 'view', [16, 6, 4], rot=[0, 89.9, 0])
    B('positioning', None, [0, 0, 0])
    B('thirdperson_hand', 'positioning', gp)
    B('fixed', 'positioning', sc((0.0, 3.0, 1.5)), rot=[0, 90, 0])
    B('ground', 'positioning', sc((0.0, -1.0, 1.5)))
    return out

def texture():
    im = Image.open(SRC_TEX).convert('RGBA'); a = np.array(im).astype(float); f = im.width // 64
    for key in SW:
        u, v = SW[key]; assert a[v * f:(v + 2) * f, u * f:(u + 2) * f, 3].max() == 0, key
    r, g, b, al = a[..., 0], a[..., 1], a[..., 2], a[..., 3]
    wood = (al > 0) & (r > g + 6) & (g > b + 3) & (r > 45)
    dark = (al > 0) & (r < 60) & (g < 60) & (b < 60) & ~wood
    a[..., 0] = np.where(wood, r * 1.07, r); a[..., 1] = np.where(wood, g * 0.98, g); a[..., 2] = np.where(wood, b * 0.86, b)
    for c in range(3): a[..., c] = np.where(dark, a[..., c] * 1.0 + 6, a[..., c])          # 테이프 · 관 아주 조금 밝은 회색
    import random
    R = random.Random(7)
    for key, col in (('rust', (122, 70, 38)), ('yellow', (214, 176, 40)), ('arm', (200, 160, 130)), ('black', (30, 30, 30))):
        u, v = SW[key]
        for y in range(v * f, (v + 2) * f):
            for x in range(u * f, (u + 2) * f):
                k = R.randint(-10, 10) if key == 'rust' else R.randint(-4, 4)
                a[y, x] = (col[0] + k, col[1] + k, col[2] + k, 255)
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    g = json.load(open(SRC_GEO))['minecraft:geometry'][0]
    bones = convert(g['bones'])
    names = [b['name'] for b in bones]; assert len(names) == len(set(names)), [x for x in names if names.count(x) > 1]
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.pipe_shotgun', 'texture_width': 64, 'texture_height': 64,
            'visible_bounds_width': 3, 'visible_bounds_height': 2, 'visible_bounds_offset': [0, 0.5, 0]}, 'bones': bones}]}
    json.dump(geo, open(f'{OUT}/ps_geo.json', 'w'), indent=1)
    texture().save(f'{OUT}/ps_tex.png')
    print('bones', len(bones), 'cubes', sum(len(b.get('cubes', [])) for b in bones))

"""M79 유탄발사기 — Superb Warfare 0.8.9.2 의 M79 모델을 바탕으로 고침 (요구 #271).
원작: Superb Warfare (Atsuishio · Roki27 · Light_Quanta 외), GNU GPL v3.0 — 모델(geo) · 텍스처를 가져와 아래처럼 바꿈:
  · TaCZ 총 구조로 다시 묶음: 개머리 · 기관부(원작 main) = gun_and_righthand, 총열 쪽(원작 qian) = mag_and_lefthand
    → 재장전 때 총열이 경첩(원작 main 피벗)에서 아래로 꺾임 (사용자 선택: 원작은 개머리 쪽이 꺾임)
  · 크기 ×1.2 (실물 73cm → TaCZ 크기 0.5칸단위/cm)
  · 개머리 아래 멜빵 고리(잠식 추가) · 나무 색 조금 따뜻하게 · 쇠 색 조금 녹회색 · 개머리판 조금 밝게
좌표: TaCZ/Bedrock 모델 공간 (−z 앞, +x 총의 왼쪽, y 위)."""
import json, sys, copy, os
import numpy as np
from PIL import Image

K = 1.2
SRC_GEO = '/tmp/sbw_jar/x/assets/superbwarfare/geo/m79.geo.json'
SRC_TEX = '/tmp/sbw_jar/x/assets/superbwarfare/textures/item/m_79.png'
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/m79'
HINGE = (0.24719, -0.00095, 1.6913)          # 원작 main 피벗 = 총열 경첩
GRIP = (0.0, -0.9, 11.2)                     # 권총손잡이 (오른손)
FORE = (0.0, -0.4, -2.0)                     # 나무 앞손잡이 (왼손)

def sc(v): return [round(x * K, 5) for x in v]
def scale_cube(c):
    c = copy.deepcopy(c)
    c['origin'] = sc(c['origin']); c['size'] = sc(c['size'])
    if 'pivot' in c: c['pivot'] = sc(c['pivot'])
    if 'inflate' in c: c['inflate'] = round(c['inflate'] * K, 5)
    return c
# 잠식 추가 큐브: 텍스처 오른쪽 아래 빈 칸 (64 기준)
SW = {'ring': (56, 56), 'arm': (58, 56)}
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
    gp = sc(GRIP); hp = sc(HINGE)
    B('root', None, gp)
    # 개머리 · 기관부 (오른손 쪽)
    B('gun_and_righthand', 'root', gp)
    B('righthand', 'gun_and_righthand', [6, 19, 8]); B('righthand_pos', 'righthand', [0, 8, 8], cubes=[arm_cube(4, 7)])
    B('m79', 'gun_and_righthand', gp)
    B('s_main', 'm79', sc(S['main']['pivot']))
    for n in ('bone4', 'button'): copyb(n, 's_main')
    copyb('switch', 's_main', 'latch')                                    # 걸쇠 (재장전 때 돌림)
    # 멜빵 고리 (잠식 추가): 개머리 아래 앞쪽
    B('sling_ring', 's_main', sc((0, -1.6, 15.0)), cubes=[
        {'origin': sc((-0.12, -1.75, 14.4)), 'size': sc((0.24, 0.8, 0.18)), 'uv': uvall('ring')},
        {'origin': sc((-0.12, -1.75, 15.4)), 'size': sc((0.24, 0.8, 0.18)), 'uv': uvall('ring')},
        {'origin': sc((-0.12, -1.9, 14.4)), 'size': sc((0.24, 0.18, 1.18)), 'uv': uvall('ring')}])
    B('constraint', 'gun_and_righthand', gp)
    # 총열 쪽 (왼손 쪽, 경첩에서 꺾임)
    B('mag_and_lefthand', 'root', hp)
    B('lefthand', 'mag_and_lefthand', [-6, 19, 8]); B('lefthand_pos', 'lefthand', [0, 8, 8], cubes=[arm_cube(-7, -4)])
    B('barrel_grp', 'mag_and_lefthand', sc(S['qian']['pivot']))
    copyb('sight', 'barrel_grp')
    B('s_qiangguan', 'barrel_grp', sc(S['qiangguan']['pivot']))
    for n in ('barrel', 'bone2', 'bone3'): copyb(n, 's_qiangguan')
    # 탄: 원작 bullet = head(탄두) + body(탄피). 탄두 = bullet_in_mag (빈 탄피만 남는 것은 동작에서)
    B('mag_and_bullet', 'mag_and_lefthand', sc(S['bullet']['pivot']))
    B('magazine', 'mag_and_bullet', sc(S['bullet']['pivot']))
    B('mag_standard', 'magazine', sc(S['bullet']['pivot']))
    copyb('body', 'mag_standard', 'shell_case')
    copyb('head', 'mag_standard', 'bullet_in_mag')
    # 새 탄 (재장전 때 손에 들고 옴)
    B('additional_magazine', 'root', sc(S['bullet']['pivot']))
    # 총구
    mz = sc((0.0, 1.27, -9.6)); mf = sc((0.0, 1.27, -10.4))
    B('positioning2', 'barrel_grp', mz); B('muzzle_pos', 'positioning2', mz); B('muzzle_flash', 'positioning2', mf)
    # 시점 · 위치 노드
    idle = [4.5, 4.8, 17.0]; iron = [0.0, 3.95, 17.0]           # 대기: 손잡이 오른쪽 위 뒤 · 조준: 가늠자 · 가늠쇠 위끝(3.9) 줄
    B('camera', None, [idle[0], idle[1], idle[2] - 1.0])
    B('view', None, [0, 0, 0]); B('idle_view', 'view', idle); B('iron_view', 'view', iron)
    B('refit_view', 'view', [24, 8, 6], rot=[0, 89.9, 0])
    B('positioning', None, [0, 0, 0])
    B('thirdperson_hand', 'positioning', gp)
    B('fixed', 'positioning', sc((0.0, 1.0, 6.0)), rot=[0, 90, 0])
    B('ground', 'positioning', sc((0.0, -2.0, 6.0)))
    return out

def texture():
    im = Image.open(SRC_TEX).convert('RGBA'); a = np.array(im).astype(float); f = im.width // 64
    r, g, b, al = a[..., 0], a[..., 1], a[..., 2], a[..., 3]
    wood = (al > 0) & (r > g + 8) & (g > b + 4) & (r > 50)
    metal = (al > 0) & ~wood & (np.abs(r - g) < 14) & (np.abs(g - b) < 16) & (r > 38)
    pad = (al > 0) & (r < 34) & (g < 34) & (b < 34)
    a[..., 0] = np.where(wood, r * 1.06, r); a[..., 1] = np.where(wood, g * 0.97, np.where(metal, g * 1.035 + 2, g)); a[..., 2] = np.where(wood, b * 0.88, np.where(metal, b * 0.97, b))
    for c in range(3): a[..., c] = np.where(pad, a[..., c] + 9, a[..., c])
    for key, col in (('ring', (70, 72, 70)), ('arm', (200, 160, 130))):
        u, v = SW[key]; a[v * f:(v + 2) * f, u * f:(u + 2) * f] = col + (255,)
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    g = json.load(open(SRC_GEO))['minecraft:geometry'][0]
    bones = convert(g['bones'])
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.m79', 'texture_width': 64, 'texture_height': 64,
            'visible_bounds_width': 6, 'visible_bounds_height': 3, 'visible_bounds_offset': [0, 0.5, 0]}, 'bones': bones}]}
    json.dump(geo, open(f'{OUT}/m79_geo.json', 'w'), indent=1)
    texture().save(f'{OUT}/m79_tex.png')
    print('bones', len(bones), 'cubes', sum(len(b.get('cubes', [])) for b in bones))

"""FGM-148 재블린 3차 — Superb Warfare 0.8.9.2 의 재블린 모델을 바탕으로 고침 (요구 #267).
원작: Superb Warfare (Atsuishio · Roki27 · Light_Quanta 외), GNU GPL v3.0 — 모델(geo) · 텍스처를 가져와 아래처럼 바꿈:
  · TaCZ 총 구조로 다시 묶음 (root · magazine · 덮개 · 손 · 시점 노드), 크기 ×4/3 (TaCZ 총 크기 기준: 발사관 약 120cm)
  · 앞 완충 덮개를 손으로 벗기는 덮개 노드로 분리 + 당김 손잡이 · 관 속 미사일 머리 · 팔 자리 큐브 추가
  · 뒤 완충 덮개를 떼어 낼 수 있는 덮개 노드로 분리 (쏘면 날아감)
  · 텍스처: 노란 띠 · 조준 장치 띠 색을 조금 바꿈, 새 큐브용 칠 추가
좌표: TaCZ/Bedrock 모델 공간 (−z 앞, +x 총의 왼쪽, y 위)."""
import json, math, sys, copy
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Rbed

K = 4.0 / 3.0
IDLE = [5.0, 15.0, 30.0]
SRC_GEO = sys.argv[1] if len(sys.argv) > 1 else '/tmp/sbw_jar/x/assets/superbwarfare/geo/javelin.geo.json'
SRC_TEX = sys.argv[2] if len(sys.argv) > 2 else '/tmp/sbw_jar/x/assets/superbwarfare/textures/item/javelin.png'
OUT = sys.argv[3] if len(sys.argv) > 3 else '/tmp/jv3'
SKIP = {'camera', 'root', 'bone', 'shen', '0', 'roll', 'javelin'}     # 빈 구조 노드 (회전 없음)

def sc(v): return [round(x * K, 5) for x in v]

def convert(src_bones):
    out = []
    def B(name, parent, pivot, rot=None, cubes=None):
        b = {'name': name, 'pivot': [round(x, 5) for x in pivot]}
        if parent: b['parent'] = parent
        if rot: b['rotation'] = rot
        if cubes: b['cubes'] = cubes
        out.append(b); return b
    src = {b['name']: b for b in src_bones}
    tong = src['tong']; tp = sc(tong['pivot'])
    # ---- 위치 계산용: 관 축 (8각 회전 중심) · 앞뒤 끝
    AX = (-4.4743 * K, 9.00614 * K)          # 관 축 x, y (회전 전)
    Z_FRONT = -13.49 * K                     # 앞 완충 덮개 앞면
    Z_REAR = 28.53 * K
    def tilt(p):                             # tong 회전(−13°) 적용한 모델 좌표
        R = Rbed(tong['rotation']); p = np.asarray(p, float); c = np.asarray(tp, float)
        return R @ (p - c) + c
    # ---- 뼈대 (TaCZ)
    root_piv = [-5.0, 0.5, -3.1]                                 # 오른손 손잡이 (발사관 아래)
    B('root', None, root_piv)
    B('mag_and_lefthand', 'root', tp)
    B('lefthand', 'mag_and_lefthand', [-6, 19, 8]); B('lefthand_pos', 'lefthand', [0, 8, 8], cubes=[arm_cube(-7, -4)])
    B('mag_and_bullet', 'mag_and_lefthand', tp)
    B('magazine', 'mag_and_bullet', tp)
    B('mag_standard', 'magazine', tp)
    B('s_tong', 'mag_standard', tp, rot=tong.get('rotation'))
    # 발사관 뼈 (원작 그대로, 크기만 ×K)
    for n in ('bone11', 'bone13', 'bone14', 'bone15', 'bone16', 'bone17', 'bone12'):
        b = src[n]; B('s_' + n, 's_tong', sc(b['pivot']), rot=b.get('rotation'), cubes=[scale_cube(c) for c in b.get('cubes', [])])
    # 뒤 완충 덮개 → rear_cover (쏘면 날아감)
    B('rear_cover', 's_tong', [AX[0], AX[1], Z_REAR])
    b = src['bone19']; B('s_bone19', 'rear_cover', sc(b['pivot']), rot=b.get('rotation'), cubes=[scale_cube(c) for c in b['cubes']])
    # 앞 완충 덮개 → front_cover (잠식: 손으로 벗겨야 발사) + 당김 손잡이
    B('front_cover', 's_tong', [AX[0], AX[1], Z_FRONT], cubes=[front_tab(AX, Z_FRONT)])
    B('front_cover_plate', 'front_cover', [AX[0], AX[1], Z_FRONT], rot=[0, 0, 22.5], cubes=front_plate(AX, Z_FRONT))   # 덮개 앞면 판 (씌운 게 보이게)
    b = src['bone18']; B('s_bone18', 'front_cover', sc(b['pivot']), rot=b.get('rotation'), cubes=[scale_cube(c) for c in b['cubes']])
    # 관 속 미사일 머리 (잠식 추가)
    B('bullet_in_mag', 's_tong', [AX[0], AX[1], Z_FRONT + 3.6 * K], cubes=seeker(AX, Z_FRONT))
    B('additional_magazine', 'root', tp)
    # 조준 장치 (원작 그대로, 크기만 ×K)
    B('gun_and_righthand', 'root', root_piv)
    B('righthand', 'gun_and_righthand', [6, 19, 8]); B('righthand_pos', 'righthand', [0, 8, 8], cubes=[arm_cube(4, 7)])
    B('javelin', 'gun_and_righthand', root_piv)
    B('s_clu', 'javelin', sc(src['clu']['pivot']))
    order = ['bone3', 'bone7', 'bone10', 'bone9', 'bone8', 'bone4', 'bone2', 'bone5', 'bone6']
    for n in order:
        b = src[n]; par = 's_' + b['parent'] if b['parent'] != 'clu' else 's_clu'
        B('s_' + n, par, sc(b['pivot']), rot=b.get('rotation'), cubes=[scale_cube(c) for c in b.get('cubes', [])])
    B('constraint', 'javelin', root_piv)
    # 총구 (관 앞, 기울기 포함)
    m0 = tilt([AX[0], AX[1], Z_FRONT - 0.3]); m1 = tilt([AX[0], AX[1], Z_FRONT - 1.0])
    B('positioning2', 'javelin', list(m0), rot=tong.get('rotation'))
    B('muzzle_pos', 'positioning2', list(m0)); B('muzzle_flash', 'positioning2', list(m1))
    # 시점 · 위치 노드
    idle = IDLE; iron = [2.95, 10.0, 7.6]                       # iron = 뒤 눈가리개 렌즈(2.95, 10.0, 2.2) 뒤 5.4
    B('camera', None, [idle[0], idle[1], idle[2] - 1.0])
    B('view', None, [0, 0, 0]); B('idle_view', 'view', idle); B('iron_view', 'view', iron)
    B('refit_view', 'view', [30, 12, 6], rot=[0, 89.9, 0])
    B('positioning', None, [0, 0, 0])
    B('thirdperson_hand', 'positioning', [-10.6, 4.0, -5.5])          # 3인칭 (#277): 오른 손잡이(CLU 오른쪽 세로 손잡이 −10.6, 1.5, −3.0) + 손 위치 이동(앞 · 위 2.5) → 오른손이 손잡이를 잡음
    B('fixed', 'positioning', [1.4, 12, 8], rot=[0, 90, 0])
    B('ground', 'positioning', [0, -2.5, 8])
    return out, tilt, AX, Z_FRONT

def scale_cube(c):
    c = copy.deepcopy(c)
    c['origin'] = sc(c['origin']); c['size'] = sc(c['size'])
    if 'pivot' in c: c['pivot'] = sc(c['pivot'])
    if 'inflate' in c: c['inflate'] = round(c['inflate'] * K, 5)
    return c

# 잠식 추가 큐브는 텍스처 오른쪽 아래 빈 칸(128 기준 u 92~127, v 92~127)을 씀
SW = {'plate': (94, 94), 'tab': (100, 94), 'seek': (94, 100), 'glass': (100, 100), 'arm': (106, 94)}
def uvall(key, faces=('north', 'south', 'east', 'west', 'up', 'down')):
    u, v = SW[key]; return {f: {'uv': [u, v], 'uv_size': [4, 4]} for f in faces}
def arm_cube(x0, x1):
    return {'origin': [x0, 8, 6], 'size': [x1 - x0, 12, 4], 'uv': uvall('arm')}
def front_plate(AX, zf):                     # 8각 판 (검은 테두리 안쪽, 올리브색) + 가운데 십자 홈
    r = 5.6; s = 2 * r * math.tan(math.pi / 8)
    c = [{'origin': [AX[0] - s / 2, AX[1] - r, zf - 0.3], 'size': [s, 2 * r, 0.3], 'pivot': [AX[0], AX[1], zf - 0.15], 'rotation': [0, 0, a],
          'uv': uvall('plate', ('north', 'south', 'east', 'west'))} for a in (0, 45, 90, 135)]
    c.append({'origin': [AX[0] - 3.2, AX[1] - 0.35, zf - 0.45], 'size': [6.4, 0.7, 0.15], 'uv': uvall('tab')})
    c.append({'origin': [AX[0] - 0.35, AX[1] - 3.2, zf - 0.45], 'size': [0.7, 6.4, 0.15], 'uv': uvall('tab')})
    return c
def front_tab(AX, zf):                       # 당김 손잡이 (앞 덮개 위쪽)
    return {'origin': [AX[0] - 0.8, AX[1] + 2.2, zf - 0.6], 'size': [1.6, 1.0, 0.6], 'uv': uvall('tab')}
def seeker(AX, zf):                          # 미사일 머리: 8각 몸 + 유리
    c = [{'origin': [AX[0] - 1.9, AX[1] - 1.9, zf + 3.68], 'size': [3.8, 3.8, 0.32], 'pivot': [AX[0], AX[1], zf + 3.84], 'rotation': [0, 0, a],
          'uv': uvall('seek')} for a in (0, 45)]
    c += [{'origin': [AX[0] - 1.2, AX[1] - 1.2, zf + 3.48], 'size': [2.4, 2.4, 0.22], 'pivot': [AX[0], AX[1], zf + 3.59], 'rotation': [0, 0, a],
           'uv': uvall('glass')} for a in (0, 45)]
    return c

def texture():
    im = Image.open(SRC_TEX).convert('RGBA'); px = im.load(); W, H = im.size; f = W / 128
    for x in range(W):
        for y in range(H):
            r, g, b, a = px[x, y]
            if a and r > 150 and g > 125 and b < 80:          # 노랑 → 조금 더 깊은 금빛 (거의 안 보이는 차이)
                px[x, y] = (min(255, int(r * 1.03) + 4), int(g * 0.9), int(b * 0.8), a)
    def fill(key, col, noise=6):
        u, v = SW[key]; import random; R = random.Random(u * 7 + v)
        for x in range(int(u * f), int((u + 4) * f)):
            for y in range(int(v * f), int((v + 4) * f)):
                k = R.randint(-noise, noise); px[x, y] = (max(0, col[0] + k), max(0, col[1] + k), max(0, col[2] + k), 255)
    fill('plate', (92, 100, 62)); fill('tab', (150, 150, 140)); fill('seek', (78, 84, 90)); fill('glass', (130, 180, 205), 3); fill('arm', (200, 160, 130), 0)
    return im

if __name__ == '__main__':
    import os; os.makedirs(OUT, exist_ok=True)
    d = json.load(open(SRC_GEO)); g = d['minecraft:geometry'][0]
    bones, tilt, AX, ZF = convert(g['bones'])
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.javelin', 'texture_width': 128, 'texture_height': 128,
            'visible_bounds_width': 8, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1, 0]}, 'bones': bones}]}
    json.dump(geo, open(f'{OUT}/jav3_base.json', 'w'), indent=1)
    texture().save(f'{OUT}/jav3_tex.png')
    print('bones', len(bones), 'cubes', sum(len(b.get('cubes', [])) for b in bones))

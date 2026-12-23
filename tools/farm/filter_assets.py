"""정수 필터 큰 구조물 (12/7 · 3차) — 가로 3 · 깊이 2 · 높이 2 칸 (엔드필드식 큰 설비 · 해수 정수 설비 느낌).
 모델 하나(주 블록 = 앞줄 가운데 맨 아래)에 구조물 전체를 담음: x −16~32 · z 0~32 · y 0~32 (북쪽을 볼 때, 블록스테이트가 방향대로 돌림).
  왼쪽  : 큰 유리 원수 탱크 (앞뒤 2칸 · 높이 2칸) — 물 높이는 렌더러가 그림 (파이프로 넣으면 차오름)
  가운데: 앞 = Create 톱니(아래 받침 위, 앞으로 드러남) + 기어 덮개 · 계기판 / 뒤 = 펌프 + 모래 · 숯 여과탑(유리)
  오른쪽: 역삼투 막 압력관 4개(흰 관 · 파란 마개) 선반 + 그 위 맑은 물 탱크(유리) + 앞으로 내려오는 투명관 · 꼭지
  투명관: 원수 탱크 → 여과탑, 펌프 → 막, 막 → 맑은 물 탱크, 맑은 물 탱크 → 앞 꼭지 (켜지면 물이 흐르는 그림 — 렌더러)"""
import json, random
from PIL import Image, ImageDraw
A = '/home/claude/encroach/src/main/resources/assets/encroach'
random.seed(21)
def k(c, f): return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + ((c[3],) if len(c) == 4 else (255,))
STEEL, DARK = (138, 144, 150), (66, 70, 76)

def membrane():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = (232, 236, 238) if x % 4 else (196, 202, 208)                                               # 흰 관 · 띠
            im.putpixel((x, y), k(c, (1.08 if y < 4 else 0.94 if y > 11 else 1.0) * random.uniform(0.97, 1.03)))
    return im
def cap():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            im.putpixel((x, y), k((40, 96, 190), 1.25 if r < 3 else 0.8 if r > 6.5 else 1.0))
    return im
def panel():
    im = Image.new('RGBA', (16, 16), k(DARK, 1.0)); d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 14, 14), outline=k(STEEL, 0.9))
    d.ellipse((3, 3, 8, 8), fill=(230, 230, 220, 255), outline=(30, 30, 30, 255)); d.line((5, 6, 7, 4), fill=(200, 40, 40, 255))   # 압력계
    d.ellipse((9, 3, 13, 7), fill=(230, 230, 220, 255), outline=(30, 30, 30, 255)); d.line((11, 5, 12, 6), fill=(200, 40, 40, 255))
    for i, c in enumerate(((60, 200, 90), (230, 180, 40), (200, 50, 40))): d.rectangle((3 + i * 4, 10, 4 + i * 4, 11), fill=c + (255,))   # 등
    return im

def E(fr, to, tex, faces='nsewud', uv=(0, 0, 16, 16), cull=()):
    names = {'n': 'north', 's': 'south', 'e': 'east', 'w': 'west', 'u': 'up', 'd': 'down'}
    return {'from': fr, 'to': to, 'faces': {names[c]: dict({'texture': tex, 'uv': list(uv)}, **({'cullface': names[c]} if names[c] in cull else {})) for c in faces}}

def model():
    el = []
    # 받침 (구조물 전체)
    el.append(E([-16, 0, 0], [32, 2, 32], '#steel', cull=('down',)))
    # ---- 가운데 앞: 톱니 자리 (톱니는 Create 가 y6.5~9.5 에 그림)
    el.append(E([3, 2, 3], [13, 6, 13], '#dark'))                                                            # 톱니 받침
    el.append(E([1, 2, 10], [15, 13, 16], '#dark'))                                                          # 기어 통 (톱니 뒤)
    el.append(E([0, 10.5, 1], [16, 11.5, 16], '#steel'))                                                     # 톱니 덮개
    el.append(E([3, 11.5, 2], [13, 25, 6], '#dark'))                                                         # 계기판 받침
    el.append(E([3.5, 13, 1.9], [12.5, 23, 2.1], '#panel', faces='n'))                                       # 계기판
    # ---- 가운데 뒤: 펌프 + 여과탑
    el.append(E([2, 2, 17], [14, 13, 30], '#steel'))                                                         # 펌프 통
    el.append(E([1.5, 13, 16.5], [14.5, 14, 30.5], '#dark'))                                                 # 여과탑 받침 테
    el.append(E([3, 14, 18], [13, 18, 29], '#layers', uv=(0, 0, 16, 4)))                                     # 자갈
    el.append(E([3, 18, 18], [13, 23, 29], '#layers', uv=(0, 4, 16, 8)))                                     # 모래
    el.append(E([3, 23, 18], [13, 27, 29], '#layers', uv=(0, 8, 16, 12)))                                    # 숯
    el.append(E([2, 14, 17], [14, 30, 30], '#glass'))                                                        # 여과탑 유리
    el.append(E([1.5, 30, 16.5], [14.5, 31.5, 30.5], '#steel'))                                              # 여과탑 뚜껑
    # ---- 왼쪽: 큰 원수 탱크
    for x0, z0 in ((-15, 1), (-2, 1), (-15, 30), (-2, 30)): el.append(E([x0, 2, z0], [x0 + 1, 28.5, z0 + 1], '#steel'))
    el.append(E([-14.5, 2, 1.5], [-1.5, 28.5, 30.5], '#glass'))
    for y in (10, 20): el.append(E([-15.2, y, 0.8], [-0.8, y + 1, 31.2], '#steel', faces='nsewu'))
    el.append(E([-15.2, 28.5, 0.8], [-0.8, 30, 31.2], '#steel'))                                             # 뚜껑 (12/9 · 62: 주입구가 위로 솟게 낮춤)
    # ---- 원수 주입구 (12/9 · 62): 파이프 · 펌프는 여기(왼쪽 앞 위칸 윗면)에만 — 받침 · 관 · 파란 플랜지(가운데 구멍)
    el.append(E([-12, 30, 4], [-4, 30.6, 12], '#dark'))                                                      # 받침판
    el.append(E([-10.5, 30.6, 5.5], [-5.5, 31.2, 10.5], '#steel'))                                           # 관
    for fr_, to_ in (([-12, 31.2, 4], [-4, 32, 5.6]), ([-12, 31.2, 10.4], [-4, 32, 12]),
                     ([-12, 31.2, 5.6], [-10.4, 32, 10.4]), ([-5.6, 31.2, 5.6], [-4, 32, 10.4])):
        el.append(E(fr_, to_, '#cap'))                                                                       # 플랜지 테
    el.append(E([-10.4, 31.2, 5.6], [-5.6, 31.4, 10.4], '#dark', faces='u'))                                 # 관 구멍 (안쪽)
    for bx, bz in ((-11.6, 4.4), (-4.9, 4.4), (-11.6, 11.1), (-4.9, 11.1)):
        el.append(E([bx, 30.6, bz], [bx + 0.5, 31.2, bz + 0.5], '#steel'))                                   # 볼트
    # ---- 오른쪽: 막 선반 + 맑은 물 탱크
    for x0, z0 in ((17, 1), (31, 1), (17, 30), (31, 30)): el.append(E([x0, 2, z0], [x0 + 1, 30, z0 + 1], '#steel'))
    for y0 in (3.5, 10.5):
        for x0 in (18.5, 24.5):
            el.append(E([x0, y0, 2.5], [x0 + 6, y0 + 6, 29.5], '#membrane', faces='ewud'))
            el.append(E([x0, y0, 1.5], [x0 + 6, y0 + 6, 2.5], '#cap')); el.append(E([x0, y0, 29.5], [x0 + 6, y0 + 6, 30.5], '#cap'))
    el.append(E([17.5, 18, 2.5], [31.5, 19, 28.5], '#dark'))                                                 # 맑은 물 탱크 받침
    el.append(E([18, 19, 3], [31, 30, 28], '#glass'))
    el.append(E([17.5, 30, 2.5], [31.5, 31.5, 28.5], '#steel'))
    # ---- 투명관 (작은 유리관) — 물은 렌더러가 그림
    el.append(E([-1.5, 26, 21.5], [2, 28, 23.5], '#glass'))                                                  # 원수 탱크 → 여과탑
    el.append(E([14, 6, 21.5], [18.5, 8, 23.5], '#glass'))                                                   # 펌프 → 막
    el.append(E([26.5, 16.5, 23.5], [28.5, 19, 25.5], '#glass'))                                             # 막 → 맑은 물 탱크
    el.append(E([23, 13, 0.3], [25, 19, 1.5], '#glass'))                                                     # 맑은 물 탱크 → 배출구 (세로, 12/9 · 64: 면 가운데로)
    # ---- 맑은 물 배출구 (12/9 · 64): 오른쪽 앞 아래칸 앞면 '가운데' (블록 안 x4~12 · y4~12 = Create 파이프가 붙는 자리) · 앞으로 튀어나오지 않음 (z 0 에 딱 맞춤)
    el.append(E([19, 3, 0.6], [29, 13, 1.5], '#dark'))                                                       # 집수 매니폴드 (막 앞)
    for fr_, to_ in (([19, 3, 0], [29, 4.5, 0.6]), ([19, 11.5, 0], [29, 13, 0.6]),
                     ([19, 4.5, 0], [20.5, 11.5, 0.6]), ([27.5, 4.5, 0], [29, 11.5, 0.6])):
        el.append(E(fr_, to_, '#cap'))                                                                       # 파란 플랜지 테 (10×10)
    el.append(E([20.5, 4.5, 0.5], [27.5, 11.5, 0.6], '#dark', faces='n'))                                    # 관 구멍 (안쪽)
    for bx, by in ((19.3, 3.3), (28.2, 3.3), (19.3, 12.2), (28.2, 12.2)):
        el.append(E([bx, by, -0.2], [bx + 0.5, by + 0.5, 0], '#steel', faces='nsewud'))                       # 볼트 머리
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent', 'ambientocclusion': False,
            'textures': {'particle': 'encroach:block/water_purifier_side', 'steel': 'encroach:block/water_purifier_side', 'dark': 'encroach:block/water_purifier_bottom',
                         'glass': 'encroach:block/water_filter_glass', 'layers': 'encroach:block/water_filter_layers', 'membrane': 'encroach:block/water_filter_membrane',
                         'cap': 'encroach:block/water_filter_cap', 'panel': 'encroach:block/water_filter_panel'},
            'elements': el}

membrane().save(f'{A}/textures/block/water_filter_membrane.png'); cap().save(f'{A}/textures/block/water_filter_cap.png'); panel().save(f'{A}/textures/block/water_filter_panel.png')
m = model()
for name in ('water_purifier', 'water_purifier_on'): json.dump(m, open(f'{A}/models/block/{name}.json', 'w'), indent=1)
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
json.dump({'variants': {f'active={a},facing={f}': dict({'model': f'encroach:block/water_purifier{"_on" if a == "true" else ""}'}, **({'y': r} if r else {}))
                        for a in ('false', 'true') for f, r in ROT.items()}}, open(f'{A}/blockstates/water_purifier.json', 'w'), indent=2)
json.dump({'variants': {'': {'model': 'encroach:block/water_filter_part'}}}, open(f'{A}/blockstates/water_filter_part.json', 'w'), indent=2)
json.dump({'textures': {'particle': 'encroach:block/water_purifier_side'}}, open(f'{A}/models/block/water_filter_part.json', 'w'), indent=2)
# 아이템: 구조물을 작게 (GUI 에서 다 보이게)
json.dump({'parent': 'encroach:block/water_purifier', 'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, -1.5, 0], 'scale': [0.21, 0.21, 0.21]},
           'ground': {'scale': [0.12, 0.12, 0.12]}, 'fixed': {'scale': [0.25, 0.25, 0.25]}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.15, 0.15, 0.15]},
           'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.12, 0.12, 0.12]}}},
          open(f'{A}/models/item/water_purifier.json', 'w'), indent=2)
print(len(m['elements']), 'elements')

"""사이트 미리보기: 위에서 본 사이트 지도 (맨 위 블록 색 + 오브젝트) · 남서쪽에서 본 입체 (오브젝트 = 종류별 상자) · 발전소 확대"""
import os, sys, pickle, numpy as np
from PIL import Image, ImageDraw, ImageFont
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_shell_view as SV
from ic_place_view import cat
d = np.load(os.path.join(HERE, 'baked', 'site.npz')); G = d['G']; PAL = list(d['pal'])
OBJS = pickle.load(open(os.path.join(HERE, 'baked', 'site_objs.pkl'), 'rb'))
OX, OZ, SX0, SZ0 = [int(v) for v in d['off']]
OFFX, OFFZ = OX - SX0, OZ - SZ0                   # 몰 로컬 + OFF = 배열 칸
EXTRA = {'grass_block': (96, 140, 60), 'dirt': (134, 96, 67), 'coarse_dirt': (119, 85, 59), 'podzol': (92, 64, 30), 'cyan_terracotta': (86, 91, 91),
         'mossy_stone_bricks': (115, 121, 105), 'gravel': (131, 127, 126), 'rail': (125, 110, 90), 'dirt_path': (148, 122, 65), 'cobblestone_wall': (127, 127, 127),
         'iron_bars': (110, 112, 112), 'encroach:rolled_shutter_steel': (150, 153, 158), 'encroach:steel_trim_dark': (60, 63, 67), 'encroach:marble_white': (236, 236, 232), 'encroach:corrugated_steel': (136, 142, 145), 'oak_log': (109, 85, 50), 'spruce_log': (58, 37, 16), 'birch_log': (216, 215, 210), 'oak_leaves': (60, 110, 40), 'spruce_leaves': (45, 80, 45), 'birch_leaves': (90, 130, 60), 'pink_concrete': (214, 101, 143), 'black_concrete': (8, 10, 15), 'sand': (219, 207, 163), 'spruce_fence': (114, 84, 48), 'spruce_slab': (114, 84, 48), 'chain': (60, 60, 70), 'stone_brick_stairs': (122, 121, 122), 'lime_concrete': (94, 168, 24), 'light_blue_concrete': (36, 137, 199), 'orange_concrete': (224, 97, 1), 'cracked_stone_bricks': (118, 117, 118), 'cobblestone': (127, 127, 127), 'stone_brick_wall': (122, 121, 122), 'stone_brick_stairs': (122, 121, 122), 'smooth_stone_stairs': (160, 160, 160), 'rail': (125, 110, 90), 'bricks': (150, 97, 83), 'scaffolding': (170, 132, 73), 'smooth_stone_stairs': (160, 160, 160), 'oak_planks': (162, 130, 78), 'gray_concrete_powder': (154, 156, 157), 'short_grass': (110, 150, 70), 'fern': (80, 125, 55), 'podzol': (91, 63, 24), 'mossy_cobblestone': (110, 118, 94), 'andesite': (136, 136, 137), 'dark_oak_log': (60, 46, 26), 'dark_oak_leaves': (50, 90, 30), 'smooth_basalt': (72, 72, 78), 'black_stained_glass': (25, 25, 30), 'encroach:barbed_wire': (140, 142, 144), 'campfire': (90, 70, 40), 'glass_pane': (190, 220, 230), 'stripped_spruce_log': (115, 89, 52), 'brown_terracotta': (77, 51, 36), 'red_terracotta': (143, 61, 47), 'gray_terracotta': (57, 42, 36), 'coarse_dirt': (119, 85, 59), 'dirt': (134, 96, 67), 'grass_block': (110, 160, 75),
         'yellow_terracotta': (186, 133, 35), 'red_concrete': (142, 32, 32), 'encroach:ic_ceiling_light': (250, 240, 200), 'light_blue_terracotta': (113, 108, 137), 'pink_terracotta': (161, 78, 78), 'white_terracotta': (209, 178, 161),
         'spruce_planks': (114, 84, 48), 'red_wool': (160, 39, 34), 'white_wool': (234, 236, 237), 'glass_pane': (175, 215, 230)}
def rgb_of(p):
    full = p.split('[')[0]; n = full.split(':')[1]
    return EXTRA.get(full) or SV.COL.get(n) or EXTRA.get(n, (255, 0, 255))
RGB = [(0, 0, 0)] + [rgb_of(p) for p in PAL[1:]]
f = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 22, index=1)
fs = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 15, index=1)

def topmap(out, S=2):
    NY, H, W = G.shape
    top = np.zeros((H, W, 3), np.uint8); top[:] = (225, 232, 215)
    solid = G != 0
    has = solid.any(0)
    yt = NY - 1 - np.argmax(solid[::-1], axis=0)
    for z, x in zip(*np.nonzero(has)):
        y = yt[z, x]; c = np.array(RGB[G[y, z, x]], float)
        c *= 0.78 + 0.22 * (y / NY)
        top[z, x] = np.clip(c, 0, 255)
    im = Image.fromarray(top).resize((W * S, H * S), Image.NEAREST); dr = ImageDraw.Draw(im)
    for e in OBJS:
        x0, z0, fw, fd = e['rect']; n, col = cat(e['key'])
        if str(e['src']).startswith('M'): continue
        dr.rectangle(((x0 + OFFX) * S, (z0 + OFFZ) * S, (x0 + OFFX + fw) * S - 1, (z0 + OFFZ + fd) * S - 1), fill=col, outline=(20, 20, 20))
    L = [('IDEA', 370, 130), ('고샨', 420, 260), ('OLI', 370, 400), ('갤러리 · 정문', 296, 200), ('서쪽 큰 주차장', 228, 220), ('고속도로', 168, 300), ('IDEA 북쪽 도로', 300, 82),
         ('비스트로', 316, 30), ('발전소', 470, 2), ('고샨 하역 도로', 470, 300), ('주차장 A', 238, 518), ('공터 B (버려진 차)', 300, 500), ('EMERCOM 검문소', 520, 514), ('ULTRA 간판탑', 196, 250),
         ('고카트', 230, 95), ('놀이터', 246, 302), ('로터리', 200, 468), ('동쪽 숲 포장 공터', 470, 405), ('야영지', 48, 404), ('화물열차', 120, 340), ('← 필라델피아 시가지', -38, -38), ('옹벽 7칸', 300, 14), ('담장 7칸', 300, 580), ('철길', 70, 200),
         ('R 철도 탈출', 40, -30), ('T Streets', 150, -30), ('C Customs', 150, 600), ('H 강가 길', -36, 345), ('E 탈출', 600, 500), ('P V-ex', 600, 36)]
    for t, x, z in L:
        X, Z = (x - SX0) * S, (z - SZ0) * S
        dr.text((X + 1, Z + 1), t, fill=(255, 255, 255), font=fs); dr.text((X, Z), t, fill=(20, 20, 20), font=fs)
    canvas = Image.new('RGB', (im.width, im.height + 50), (250, 250, 248)); canvas.paste(im, (0, 50))
    ImageDraw.Draw(canvas).text((10, 10), '인터체인지 사이트 v10 — 위에서 본 지도 (14 지형맵 v10 · 허용목록 그대로 · 북 = 위 · 1칸 = 2px)', fill=(20, 20, 20), font=f)
    canvas.save(out)

def iso(out, cut=99, crop=None, s=2.0, title=''):
    NY, H, W = G.shape
    PV = np.zeros((NY + 20, H, W), np.int16); PV[:NY] = G
    pal = list(PAL); rgb = list(RGB)
    def pid(c):
        n = 'obj:%d_%d_%d' % c
        if n not in pal: pal.append(n); rgb.append(c)
        return pal.index(n)
    for e in OBJS:
        x0, z0, fw, fd = e['rect']; n, col = cat(e['key'])
        front = tuple(min(255, int(c * 1.35 + 30)) for c in col)
        for x in range(x0 + OFFX, x0 + OFFX + fw):
            for z in range(z0 + OFFZ, z0 + OFFZ + fd):
                if not (0 <= x < W and 0 <= z < H): continue
                fr = {'N': z == z0 + OFFZ, 'S': z == z0 + OFFZ + fd - 1, 'E': x == x0 + OFFX + fw - 1, 'W': x == x0 + OFFX}[e['front']]
                for y in range(e['y'], min(e['y'] + e['h'], NY + 20 + SV.Y0)): PV[y - SV.Y0, z, x] = pid(front if fr else col)
    if crop:
        x0, z0, x1, z1 = crop[0] - SX0, crop[1] - SZ0, crop[2] - SX0, crop[3] - SZ0
        PV = PV[:, z0:z1, x0:x1]
    SV.V = PV; SV.RGB = np.array(rgb, float)
    im = SV.render(cut, s=s, title=title); im.save(out); return im

if __name__ == '__main__':
    R = os.path.join(HERE, 'results')
    topmap(os.path.join(R, '27_v10_사이트_지도.png')); print('map')
    iso(os.path.join(R, '28_v10_사이트_입체.png'), s=1.6, title='인터체인지 v10 — 남서쪽에서 본 모습 (월드 생성 때 미리 · 나무 1,859 · 담 7칸)')
    iso(os.path.join(R, '29_v10_서쪽_주차장.png'), crop=(150, 60, 300, 480), s=3.2, title='서쪽: 고속도로 · 큰 주차장 (바깥 램프 없음 — 지하 출입은 고샨 에스컬레이터 1곳)')
    iso(os.path.join(R, '30_v10_발전소.png'), crop=(415, 0, 610, 100), s=5.0, title='발전소 (서쪽으로 6칸 옮김) · 울타리 4칸 · V-ex 도로')
    iso(os.path.join(R, '31_v10_남쪽.png'), crop=(150, 440, 610, 600), s=3.0, title='남쪽: 주차장 A (리치스태커 · 컨테이너 더미) · 공터 B · EMERCOM · 담장 7칸')

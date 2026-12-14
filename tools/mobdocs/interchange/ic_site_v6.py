"""인터체인지 사이트 (12/13 · 구조물 단계 B-4): 몰 뼈대 + 사이트 땅 · 도로 · 주차장 · 하역장 · 검문소 · 탈출 길 · 지하 진입 램프 · 발전소 · 비스트로.
좌표: 사이트 (도면 00 · 북서 모서리 0,0) = 몰 로컬 + (70, 70). 출력 부피는 몰 로컬 기준 x -110..539, z -110..345 (사이트 -40..609 × -40..415 · 탈출 길이 사이트 밖 40칸까지).
출력: src/main/resources/data/encroach/interchange/site.bin (ICS2 · 기둥 줄 0개 = 손대지 않음) · objects.txt (몰 + 사이트 + 발전소) · results 미리보기"""
import os, sys, gzip, struct, random, numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_shell
from ic_shell import B, PAL, Y0, NY, yi
import ic_place
from ic_plan import FLOOR, CLOSED, OUT

OX, OZ = 70, 70                            # 사이트 = 몰 로컬 + (70, 70)
SX0, SZ0, SW, SH = -40, -40, 650, 456     # 부피 범위 (사이트 좌표)
PS = (439, 230)                            # 발전소 부지 북서 모서리 (사이트)
R = random.Random(1313)

class Site:
    def __init__(s):
        V, stairs = ic_shell.build()
        s.shell = V
        s.G = np.zeros((NY, SH, SW), np.int16)
        s.touch = np.zeros((SH, SW), bool)
        s.lock = np.zeros((SH, SW), bool)          # 몰 건물 기둥 (땅 꾸미기 금지)
        P = ic_shell.load_all(); f1 = P['f1'][0]
        # 몰 뼈대 붙이기 (사이트 70..429 × 70..295)
        x0, z0 = OX - SX0, OZ - SZ0
        s.G[:, z0:z0 + ic_shell.H, x0:x0 + ic_shell.W] = V
        s.touch[z0:z0 + ic_shell.H, x0:x0 + ic_shell.W] = True
        for z in range(ic_shell.H):
            for x in range(ic_shell.W):
                if f1[z, x] != OUT and ic_shell.zone_at(x, z)[0] is not None: s.lock[z0 + z, x0 + x] = True
        s.mall = np.zeros((SH, SW), bool); s.mall[z0:z0 + ic_shell.H, x0:x0 + ic_shell.W] = True
        s.objs = []
    # 사이트 좌표 → 배열 칸
    def ix(s, x): return x - SX0
    def iz(s, z): return z - SZ0
    def column(s, x, z, top, under='dirt', clear=True):
        """땅 기둥: 몰 뼈대 위면 맨 위(y -1)만 바꿈 (계단 구멍은 그대로)"""
        i, k = s.iz(z), s.ix(x)
        if not (0 <= i < SH and 0 <= k < SW) or s.lock[i, k]: return
        if s.mall[i, k]:
            if s.G[yi(-1), i, k] != 0: s.G[yi(-1), i, k] = B(top)
            return
        g = s.G[:, i, k]
        g[yi(-10)] = B('stone'); g[yi(-9):yi(-1)] = B(under); g[yi(-1)] = B(top)
        if clear: g[yi(0):] = 0
        s.touch[i, k] = True
    def fill(s, x0, z0, x1, z1, fn, **kw):
        for z in range(z0, z1):
            for x in range(x0, x1): s.column(x, z, fn(x, z) if callable(fn) else fn, **kw)
    def put(s, x, y, z, name):
        i, k = s.iz(z), s.ix(x)
        if 0 <= i < SH and 0 <= k < SW and not s.lock[i, k]:
            s.G[yi(y), i, k] = B(name) if name else 0; s.touch[i, k] = True
    def obj(s, key, x, y, z, face, length=0):
        """사이트 좌표 · (x, z) = 덮는 칸 왼위 모서리 · face = 앞면"""
        p = ic_place.PROPS[key]
        native = 'W' if key in ic_place.W_NATIVE else 'N'
        r = (ic_place.DIRS.index(face) - ic_place.DIRS.index(native)) % 4
        bf = ic_place.DIRS[r]
        fw, fd = ic_place.rot_size(key, r)
        ox, oz = ic_place.origin_of(bf, x, z, fw, fd, p['w'], p['d'])
        s.objs.append(dict(key=key, x=ox - OX, y=y, z=oz - OZ, face=bf, len=length, rect=(x - OX, z - OZ, fw, fd), front=face, h=p['h'], src='site'))

    # ------------------------------------------------------------ 땅 · 도로
    def ground(s):
        def g(x, z):
            v = R.random()
            return 'coarse_dirt' if v < 0.06 else ('podzol' if v < 0.09 else 'grass_block')
        for z in range(0, 376):
            for x in range(0, 570):
                if not s.mall[s.iz(z), s.ix(x)]: s.column(x, z, g(x, z))   # 몰 뼈대 둘레 포장(안산암)은 그대로
    def asphalt(s, x0, z0, x1, z1, axis='x', center=None, center_col='white_concrete', dash=True):
        def a(x, z):
            if center is not None and (z if axis == 'x' else x) in (center if isinstance(center, tuple) else (center,)):
                if not dash or ((x if axis == 'x' else z) % 8) < 4: return center_col
            return 'gray_concrete' if R.random() > 0.04 else 'cyan_terracotta'
        s.fill(x0, z0, x1, z1, a)
    def sidewalk(s, x0, z0, x1, z1):
        s.fill(x0, z0, x1, z1, lambda x, z: 'mossy_stone_bricks' if R.random() < 0.12 else ('stone_bricks' if (x + z) % 2 else 'polished_andesite'))
    def gravel(s, x0, z0, x1, z1):
        s.fill(x0, z0, x1, z1, lambda x, z: R.choice(['gravel', 'gravel', 'coarse_dirt', 'stone', 'andesite']))

    def roads(s):
        # 바깥 순환 도로 (위 · 왼 · 아래 띠, 고속도로까지 이어짐) + 안쪽 보도
        s.asphalt(30, 30, 546, 46, 'x', 38); s.sidewalk(46, 46, 546, 48)
        s.asphalt(30, 30, 46, 356, 'z', 38); s.sidewalk(46, 48, 48, 339)
        s.asphalt(30, 339, 546, 356, 'x', 347); s.sidewalk(48, 337, 546, 339)
        # 고속도로 (남북 · 사이트 밖 40칸까지): 노랑 겹줄 557·558, 흰 점선 551·564
        def hw(x, z):
            if x in (557, 558): return 'yellow_concrete'
            if x in (551, 564) and z % 8 < 4: return 'white_concrete'
            if x in (545, 569): return 'polished_andesite'
            return 'gray_concrete' if R.random() > 0.04 else 'cyan_terracotta'
        s.fill(545, -40, 570, 416, hw)
        for z in range(-40, 416):                                          # 가드레일 (교차로 · 발전소 길은 뚫음)
            if 28 <= z <= 48 or 298 <= z <= 312 or 337 <= z <= 357: continue
            for x in (545, 569): s.put(x, 0, z, 'cobblestone_wall')
        # 고샨 북쪽 하역 도로 · IDEA 서쪽 도로 · 남쪽 큰 주차장 · 연결
        s.asphalt(73, 46, 421, 69, 'x', None)
        for x in range(80, 420, 14):
            for z in range(60, 68): s.column(x + (z - 60) // 2, z, 'yellow_concrete')
        s.asphalt(48, 46, 72, 265, 'z', 60)
        s.asphalt(72, 264, 421, 297, 'x', None)
        for x in range(73, 421):                                           # 주차 칸 줄 (3칸 폭 · 북쪽 줄 · 남쪽 줄)
            for z in list(range(266, 272)) + list(range(290, 296)):
                if (x - 73) % 3 == 0: s.column(x, z, 'white_concrete')
        s.asphalt(200, 297, 213, 339, 'z', None)                          # 주차장 → 아래 도로
        s.asphalt(456, 46, 470, 90, 'z', None)                            # 위 도로 → 컨테이너 마당
        s.asphalt(424, 210, 439, 230, 'z', None)                          # 컨테이너 마당 → 지하 램프
        s.asphalt(475, 330, 488, 339, 'z', None)                          # 발전소 정문 → 아래 도로
        s.asphalt(525, 300, 546, 311, 'x', 305)                           # 발전소 출구4 → 고속도로 (탈출 P · V-ex)
        # 바닥 패드: 컨테이너 마당 · 군 검문소 · EMERCOM 쪽 검문소 · 간판탑 받침
        s.gravel(440, 90, 490, 210); s.gravel(130, 305, 211, 336); s.gravel(2, 130, 29, 201)
        s.fill(266, 311, 280, 325, lambda x, z: 'stone_bricks' if (x + z) % 2 else 'polished_andesite')
        # 탈출 길
        s.asphalt(-40, 158, 30, 173, 'x', 165)                            # E · 서쪽 검문소 통로
        s.fill(-40, 343, 47, 350, lambda x, z: 'gravel')                   # R · 철길 (서쪽 밖으로)
        for x in range(-40, 47):
            for z in (345, 347): s.put(x, 0, z, 'rail[shape=east_west]')
            if x % 2 == 0: s.put(x, -1, 346, 'spruce_planks')
        s.fill(186, 356, 195, 416, lambda x, z: 'dirt_path' if 188 <= x <= 192 else 'coarse_dirt')   # H · 강가 흙길

    # ------------------------------------------------------------ 지하 진입 램프 (사이트 424..438 × 224..274) → 지하 주차장 동쪽
    def ramp(s):
        x0, x1 = 424, 439
        def FY(z): return max(-9, -1 - max(0, (z - 228) // 3)) if z >= 230 else -1
        for z in range(224, 275):
            fy = FY(z)
            for x in range(x0, x1):
                i, k = s.iz(z), s.ix(x)
                wall = x in (x0, x1 - 1)
                g = s.G[:, i, k]
                g[yi(-10)] = B('stone')
                if wall:
                    g[yi(-9):yi(0)] = B('light_gray_concrete'); g[yi(0)] = B('cobblestone_wall') if fy < -1 else 0; g[yi(1):] = 0
                else:
                    g[yi(-9):yi(fy) + 1] = B('gray_concrete'); g[yi(fy) + 1:] = 0
                    if fy < FY(z - 1): g[yi(fy) + 1] = B('smooth_stone_stairs')   # 내려가는 칸 = 계단 (북쪽으로 오름)
                    if x == (x0 + x1) // 2 and z % 6 < 3: g[yi(fy)] = B('yellow_concrete')
                s.touch[i, k] = True
        # 램프 바닥(z 256..270) 서쪽 → 지하 주차장: 사이트 x 419..424 를 뚫음 (몰 로컬 349..353)
        for z in range(256, 271):
            for x in range(417, 425):
                i, k = s.iz(z), s.ix(x)
                g = s.G[:, i, k]
                g[yi(-9)] = B('gray_concrete'); g[yi(-8):yi(-2)] = 0; g[yi(-2)] = B('light_gray_concrete')
                s.touch[i, k] = True

    # ------------------------------------------------------------ 발전소 (부지 86 × 100 · 도면 07)
    def plant(s):
        px, pz = PS
        P = lambda x, z: (px + x, pz + z)
        s.fill(px, pz, px + 86, pz + 100, lambda x, z: R.choice(['stone', 'stone', 'andesite', 'gravel', 'polished_andesite']))
        def box(x0, z0, x1, z1, y0, y1, name, hollow=True):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1):
                    if hollow and x0 < x < x1 and z0 < z < z1: continue
                    for y in range(y0, y1 + 1): s.put(P(x, z)[0], y, P(x, z)[1], name)
        def floor(x0, z0, x1, z1, y, name):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1): s.put(P(x, z)[0], y, P(x, z)[1], name)
        def hole(x0, z0, x1, z1, y0, y1):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1):
                    for y in range(y0, y1 + 1): s.put(P(x, z)[0], y, P(x, z)[1], None)
        # 울타리 (돌벽돌 받침 + 철창) · 정문 (남 36..48) · 출구4 (동 70..80)
        for x in range(86):
            for z in (0, 99):
                if z == 99 and 36 <= x <= 48: continue
                s.put(P(x, z)[0], 0, P(x, z)[1], 'stone_bricks'); s.put(P(x, z)[0], 1, P(x, z)[1], 'iron_bars'); s.put(P(x, z)[0], 2, P(x, z)[1], 'iron_bars')
        for z in range(100):
            for x in (0, 85):
                if x == 85 and 70 <= z <= 80: continue
                s.put(P(x, z)[0], 0, P(x, z)[1], 'stone_bricks'); s.put(P(x, z)[0], 1, P(x, z)[1], 'iron_bars'); s.put(P(x, z)[0], 2, P(x, z)[1], 'iron_bars')
        # 발전기 홀 (x 10..45, z 20..43, 2개층 통층 · 지붕 y 14 · 옥상 걷는 높이 15)
        floor(10, 20, 45, 43, -1, 'smooth_stone')
        box(10, 20, 45, 43, 0, 13, 'light_gray_concrete')
        box(10, 20, 45, 43, 0, 0, 'gray_concrete')
        for x in range(12, 44, 3):                                         # 높은 창 띠 (북 · 남)
            for z in (20, 43):
                for y in (9, 10, 11): s.put(P(x, z)[0], y, P(x, z)[1], 'glass')
        for z in range(22, 42, 3):
            for y in (9, 10, 11): s.put(P(10, z)[0], y, P(10, z)[1], 'glass')
        floor(10, 20, 45, 43, 14, 'gray_concrete')
        box(10, 20, 45, 43, 15, 15, 'light_gray_concrete')                  # 옥상 난간
        hole(10, 30, 10, 33, 0, 2)                                         # 서쪽 문 (주황)
        hole(20, 43, 23, 43, 0, 2)                                         # 홀 ↔ 사무동
        hole(45, 28, 45, 31, 0, 2)                                         # 홀 ↔ 계단탑
        # 사무동 (x 10..39, z 43..55 · 흰 타일 · 지붕 y 5)
        floor(11, 44, 38, 54, -1, 'smooth_quartz')
        for z in range(44, 56):
            for x in range(10, 40):
                if 10 < x < 39 and 43 < z < 55: continue
                if z == 43: continue
                for y in range(0, 5): s.put(P(x, z)[0], y, P(x, z)[1], 'glass' if y in (1, 2) and (x + z) % 4 == 0 and z != 43 else 'smooth_quartz')
        floor(10, 43, 39, 55, 5, 'gray_concrete')
        hole(24, 55, 27, 55, 0, 2)                                         # 남쪽 유리문 자리
        # 바깥 계단탑 (x 45..51, z 26..36 · 비계 기둥으로 옥상까지)
        box(45, 26, 51, 36, 0, 16, 'gray_concrete')
        hole(45, 28, 45, 31, 0, 2)
        floor(46, 27, 50, 35, 14, 'gray_concrete'); hole(48, 31, 48, 31, 14, 14)
        for y in range(0, 15): s.put(P(48, 31)[0], y, P(48, 31)[1], 'scaffolding')
        hole(45, 29, 45, 31, 15, 16)                                       # 옥상으로 나가는 문
        floor(45, 26, 51, 36, 17, 'gray_concrete')
        # 변압기 마당 (x 56..82, z 10..62 · 담 3 + 철창 · 서쪽 문 44..50)
        for z in range(10, 63):
            for x in range(56, 83):
                if 56 < x < 82 and 10 < z < 62: s.put(P(x, z)[0], -1, P(x, z)[1], 'gravel'); continue
                if x == 56 and 44 <= z <= 50: continue
                for y in range(0, 3): s.put(P(x, z)[0], y, P(x, z)[1], 'gray_concrete')
                s.put(P(x, z)[0], 3, P(x, z)[1], 'iron_bars')
        # 벽돌 변압기실 (x 12..29, z 66..80 · 남쪽 문 20..23)
        floor(12, 66, 29, 80, -1, 'smooth_stone')
        box(12, 66, 29, 80, 0, 4, 'bricks')
        floor(12, 66, 29, 80, 5, 'stone_bricks')
        hole(20, 80, 23, 80, 0, 2)
        # ---- 발전소 오브젝트 (배치표 · 발전소 로컬)
        O = [('ic_chimney', 30, 12, 0, 'N'), ('ic_chimney', 35, 12, 0, 'N'),
             ('ic_generator', 13, 23, 0, 'S'), ('ic_generator', 22, 23, 0, 'S'), ('ic_generator', 31, 23, 0, 'S'),
             ('ic_vertical_pump', 14, 29, 0, 'N'), ('ic_vertical_pump', 23, 29, 0, 'N'), ('ic_vertical_pump', 32, 29, 0, 'N'),
             ('ic_control_panels', 11, 38, 0, 'N'), ('ic_horizontal_tank', 28, 35, 0, 'N'), ('ic_power_lever', 44, 21, 0, 'W'),
             ('ic_catwalk', 11, 21, 7, 'S'), ('ic_steel_stairs', 40, 23, 0, 'N'),                       # 계단은 복도에 닿게 z 30 → 23 (도면은 7칸 떨어짐)
             ('ic_office_desk_pc', 12, 46, 0, 'S'), ('ic_office_desk_pc', 20, 46, 0, 'S'), ('ic_office_desk_pc', 28, 46, 0, 'S'), ('ic_office_desk_pc', 33, 49, 0, 'S'),
             ('ic_red_sofa', 12, 51, 0, 'N'), ('ic_steel_shelf', 33, 53, 0, 'N'),
             ('ic_transformer', 58, 13, 0, 'S'), ('ic_transformer', 66, 13, 0, 'S'), ('ic_transformer', 74, 13, 0, 'S'),
             ('ic_transformer', 58, 28, 0, 'S'), ('ic_transformer', 66, 28, 0, 'S'), ('ic_transformer', 74, 28, 0, 'S'),
             ('ic_gantry', 56, 40, 0, 'N'), ('ic_cable_reel', 60, 48, 0, 'N'), ('ic_cable_reel', 66, 48, 0, 'N'),
             ('ic_tanker_truck', 3, 60, 0, 'N'), ('ic_tank_container', 62, 68, 0, 'N'), ('ic_sandbag_hedgehog', 22, 58, 0, 'S'),
             ('ic_guard_booth', 44, 90, 0, 'S'), ('ic_boom_barrier', 36, 97, 0, 'S'), ('ic_billboard', 75, 82, 0, 'W'), ('ic_army_truck', 50, 70, 0, 'N'),
             ('ic_rooftop_chiller', 12, 23, 15, 'S'), ('ic_rooftop_chiller', 20, 23, 15, 'S'), ('ic_rooftop_chiller', 28, 23, 15, 'S'), ('ic_rooftop_chiller', 36, 23, 15, 'S'),
             ('ic_rooftop_mg_nest', 36, 37, 15, 'N'), ('ic_rooftop_tarp_screen', 12, 40, 15, 'N')]
        for key, x, z, y, face in O: s.obj(key, px + x, y, pz + z, face)

    # ------------------------------------------------------------ 사이트 오브젝트 · 비스트로
    def site_objects(s):
        # IDEA 비스트로 (블록 건물 · 앞 = 동 · 10 × 8)
        x0, z0 = 48, 243
        s.fill(x0, z0, x0 + 10, z0 + 8, 'oak_planks')
        for z in range(z0, z0 + 8):
            for x in range(x0, x0 + 10):
                if x0 < x < x0 + 9 and z0 < z < z0 + 7: continue
                for y in range(0, 4):
                    door = x == x0 + 9 and z in (z0 + 3, z0 + 4) and y <= 1
                    win = y in (1, 2) and (x == x0 + 9 or z in (z0, z0 + 7)) and (x + z) % 3 != 0
                    s.put(x, y, z, None if door else ('glass' if win else 'white_concrete'))
        for z in range(z0 - 1, z0 + 9):
            for x in range(x0 - 1, x0 + 11): s.put(x, 4, z, 'spruce_planks')
        for z in range(z0, z0 + 8): s.put(x0 + 10, 3, z, 'red_wool' if z % 2 else 'white_wool')      # 차양
        s.obj('ic_order_counter', x0 + 1, 0, z0 + 1, 'E'); s.obj('ic_table_2x2', x0 + 4, 0, z0 + 3, 'N')
        for (x, z, f) in ((x0 + 3, z0 + 3, 'E'), (x0 + 6, z0 + 3, 'W'), (x0 + 3, z0 + 4, 'E'), (x0 + 6, z0 + 4, 'W')): s.obj('ic_chair', x, 0, z, f)
        # 리치스태커 · 컨테이너 2단 적재 군 (28 × 60)
        s.obj('ic_reach_stacker', 444, 0, 110, 'S')
        cols = ['ic_container_red', 'ic_container_blue', 'ic_container_green', 'ic_container_grey', 'ic_container_pile']
        for cx in range(446, 474, 6):
            for cz in range(130, 190, 13):
                s.obj(R.choice(cols), cx, 0, cz, R.choice('NS'))
                if R.random() < 0.6: s.obj(R.choice(cols[:4]), cx, 5, cz, R.choice('NS'))
        # BTR (앞 = 서) · 검문소 방벽 (STOP · UNTAR 사이 통로 = 탈출 E) · ULTRA 간판탑
        s.obj('ic_btr', 150, 0, 309, 'W')
        s.obj('ic_stop_barrier', 8, 0, 148, 'W'); s.obj('ic_untar_barrier', 8, 0, 175, 'W')
        s.obj('ic_ultra_tower', 270, 0, 315, 'N')

    def export(s, path):
        data = bytearray(b'ICS2') + struct.pack('>HHhhhH', SW, SH, SX0 - OX, SZ0 - OZ, Y0, NY) + struct.pack('>H', len(PAL))
        for p in PAL: e = p.encode(); data += struct.pack('>B', len(e)) + e
        for i in range(SH):
            for k in range(SW):
                if not s.touch[i, k]: data += b'\x00'; continue
                col = s.G[:, i, k]; runs = []; st = 0
                for y in range(1, NY + 1):
                    if y == NY or col[y] != col[st]: runs.append((st, y - st, int(col[st]))); st = y
                data += struct.pack('>B', len(runs))
                for a, n, p in runs: data += struct.pack('>BBH', a, n, p)
        with gzip.open(path, 'wb', 9) as f: f.write(bytes(data))
        return len(data)

def main():
    s = Site(); s.ground(); s.roads(); s.ramp(); s.plant(); s.site_objects()
    res = os.path.abspath(os.path.join(HERE, '../../../src/main/resources/data/encroach/interchange'))
    n = s.export(os.path.join(res, 'site.bin'))
    pl = ic_place.Placer().run()
    allo = pl.out + s.objs
    with open(os.path.join(res, 'objects.txt'), 'w', encoding='utf-8') as f:
        f.write('# key x y z face length — 몰 로컬 (사이트 = 몰 로컬 + 70,70) · ic_place.py + ic_site.py 가 만듦\n')
        for e in allo: f.write('%s %d %d %d %s %d\n' % (e['key'], e['x'], e['y'], e['z'], {'N': 'north', 'E': 'east', 'S': 'south', 'W': 'west'}[e['face']], e['len']))
    np.savez_compressed(os.path.join(HERE, 'baked', 'site.npz'), G=s.G, touch=s.touch, pal=np.array(PAL))
    import pickle; pickle.dump(allo, open(os.path.join(HERE, 'baked', 'site_objs.pkl'), 'wb'))
    print('site raw', n, 'cols', int(s.touch.sum()), 'palette', len(PAL), 'objects', len(pl.out), '+', len(s.objs))
    return s, allo

if __name__ == '__main__': main()

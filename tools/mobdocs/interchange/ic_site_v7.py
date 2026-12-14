"""인터체인지 사이트 v7 (12/13 · 실제 맵 방향): 북 = IDEA · 동 = 고샨 · 남 = OLI · 서 = 갤러리·정문 → 서쪽 큰 주차장 · 고속도로.
몰 뼈대 · 오브젝트는 v6 결과를 시계 90° 돌림 (ic_rot). 사이트 좌표 (도면 v7 00 · 북서 0,0) = 몰 로컬 + (130, 79).
부피: 사이트 x -40..525 · z -40..570 (탈출 길이 사이트 밖 40칸까지). 출력: site.bin (ICS2) · objects.txt · baked/site.npz"""
import os, sys, gzip, struct, random, numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_shell, ic_rot
from ic_shell import B, PAL, Y0, NY, yi
import ic_place
from ic_plan import FLOOR, CLOSED, OUT

OX, OZ = 130, 79                           # 사이트 = 몰 로컬 + (130, 79)
SX0, SZ0, SW, SH = -40, -40, 566, 611     # 부피 범위 (사이트 좌표)
PS = (369, 60)                             # 발전소 부지 북서 모서리 (사이트) — 북동쪽, IDEA 끝 옆
R = random.Random(1313)

class Site:
    def __init__(s):
        V, stairs = ic_shell.build()
        Vr = ic_rot.rot_volume(V)                                  # [y, z', j] · x' = j + XOFF
        s.G = np.zeros((NY, SH, SW), np.int16)
        s.touch = np.zeros((SH, SW), bool)
        s.lock = np.zeros((SH, SW), bool)
        s.mall = np.zeros((SH, SW), bool)
        P = ic_shell.load_all(); f1 = P['f1'][0]
        bld = np.zeros(f1.shape, bool)
        for z in range(ic_shell.H):
            for x in range(ic_shell.W):
                bld[z, x] = f1[z, x] != OUT and ic_shell.zone_at(x, z)[0] is not None
        bldr = np.zeros((Vr.shape[1], Vr.shape[2]), bool)
        for z in range(ic_shell.H): bldr[:, (224 - z) - ic_rot.XOFF] = bld[z, :]
        k0 = OX + ic_rot.XOFF - SX0; i0 = OZ - SZ0                   # 돌린 배열 (0,0) 이 놓이는 칸
        hh, ww = Vr.shape[1], Vr.shape[2]
        s.G[:, i0:i0 + hh, k0:k0 + ww] = Vr
        s.touch[i0:i0 + hh, k0:k0 + ww] = True
        s.mall[i0:i0 + hh, k0:k0 + ww] = True
        s.lock[i0:i0 + hh, k0:k0 + ww] = bldr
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
        for z in range(0, 531):
            for x in range(0, 486):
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
        # 고속도로 (서쪽 · 남북 · 사이트 밖 40칸까지): 노랑 겹줄 12·13, 흰 점선 6·19
        def hw(x, z):
            if x in (12, 13): return 'yellow_concrete'
            if x in (6, 19) and z % 8 < 4: return 'white_concrete'
            if x in (0, 25): return 'polished_andesite'
            return 'gray_concrete' if R.random() > 0.04 else 'cyan_terracotta'
        s.fill(0, -40, 26, 571, hw)
        for z in range(-40, 571):                                          # 가드레일 (갈림길 · 굴다리 자리는 뚫음)
            if -2 <= z <= 14 or 48 <= z <= 66 or 503 <= z <= 521: continue
            s.put(0, 0, z, 'cobblestone_wall')
            if not (462 <= z <= 476): s.put(25, 0, z, 'cobblestone_wall')
        # 북쪽 철길 쪽 도로 (고속도로 → 철도 탈출구) · 바깥 순환 도로 (위 · 동 · 아래 띠) + 보도
        s.asphalt(26, 0, 291, 13, 'x', 6)
        s.asphalt(26, 50, 470, 65, 'x', 57); s.sidewalk(30, 65, 455, 66)
        s.asphalt(455, 50, 470, 520, 'z', 462)
        s.asphalt(26, 505, 470, 520, 'x', 512); s.sidewalk(30, 504, 455, 505)
        # IDEA 북쪽 도로 · 서쪽 큰 주차장 · 고샨 동쪽 하역 도로
        s.asphalt(161, 66, 356, 82, 'x', None)
        for x in range(170, 350, 14):
            for z in range(66, 72): s.column(x + (z - 66) // 2, z, 'yellow_concrete')
        s.asphalt(30, 66, 161, 431, 'z', None)
        for z in range(80, 431):                                           # 주차 칸 줄 (차로 7 · 칸 깊이 6 · 폭 3, 남북으로 긴 줄)
            for x in range(36, 160):
                m = (x - 36) % 19
                if (m in (0, 5) or m in (13, 18)) and False: pass
                if m < 6 or m >= 13:
                    if z % 3 == 0: s.column(x, z, 'white_concrete')
        s.asphalt(357, 83, 369, 431, 'z', None)
        s.asphalt(357, 66, 369, 83, 'z', None)
        # 연결: 발전소 정문(남) → 고샨 동쪽 도로 · 동쪽 도로 → EMERCOM (방벽 사이 통로) · 컨테이너 마당 → 아래 띠
        s.asphalt(405, 160, 418, 176, 'z', None); s.asphalt(369, 165, 418, 176, 'x', None)
        s.asphalt(357, 431, 369, 440, 'z', None); s.asphalt(357, 440, 412, 449, 'x', None); s.asphalt(403, 440, 412, 470, 'z', None)
        s.asphalt(403, 469, 526, 480, 'x', 474)                            # E · EMERCOM → 동쪽 밖
        s.asphalt(469, 130, 526, 141, 'x', 135)                            # P · 발전소 V-ex (출구4 → 동쪽 밖)
        # 바닥 패드: 컨테이너 마당 · 군 검문소 · EMERCOM 검문소 · 간판탑 받침
        s.gravel(160, 453, 336, 505); s.gravel(32, 310, 71, 371)
        s.fill(375, 449, 446, 500, lambda x, z: 'asphalt' if False else R.choice(['gravel', 'gravel', 'coarse_dirt', 'stone', 'andesite']) if not (403 <= x < 412 or 469 <= z < 480) else 'gray_concrete')
        s.fill(29, 117, 41, 129, lambda x, z: 'stone_bricks' if (x + z) % 2 else 'polished_andesite')
        # R · 철도 탈출구 (북서): 철길이 북쪽 밖으로
        s.fill(187, -40, 194, 0, lambda x, z: 'gravel')
        for z in range(-40, 0):
            s.put(190, 0, z, 'rail')
            s.put(189, -1, z, 'spruce_planks'); s.put(191, -1, z, 'spruce_planks')
        for x in range(150, 186):                                          # 낙서 벽 (철길 옆)
            for y in (0, 1, 2): s.put(x, y, -2, R.choice(['light_gray_concrete', 'light_gray_concrete', 'pink_concrete', 'lime_concrete', 'light_blue_concrete', 'orange_concrete']))
        # H · 강가 길 (서): 주차장 남서 → 고속도로 밑 굴다리 → 서쪽 흙길
        s.underpass(466, 473)
        s.fill(-40, 466, -9, 473, lambda x, z: 'dirt_path' if 467 <= z <= 471 else 'coarse_dirt')

    def underpass(s, z0, z1):
        """고속도로(x 0..25) 밑을 지나는 굴다리: 동쪽 x 34..27 에서 내려가 바닥 y −4, 서쪽 x −1..−8 에서 올라옴"""
        def floor_y(x):
            if x >= 35 or x <= -9: return -1
            if 26 <= x <= 34: return -1 - min(3, (35 - x) // 3)
            if -8 <= x <= -1: return -1 - min(3, (x + 9) // 3)
            return -4
        for z in range(z0 - 1, z1 + 1):
            for x in range(-9, 36):
                i, k = s.iz(z), s.ix(x)
                g = s.G[:, i, k]; fy = floor_y(x)
                wall = z in (z0 - 1, z1)
                g[yi(-10)] = B('stone')
                if 0 <= x <= 25:                                       # 고속도로 아래: 굴 (천장 = 도로)
                    if wall: g[yi(-9):yi(-1)] = B('stone_bricks')
                    else: g[yi(-9):yi(fy) + 1] = B('stone_bricks'); g[yi(fy) + 1:yi(-1)] = 0
                else:
                    if wall: g[yi(-9):yi(0)] = B('stone_bricks'); g[yi(0)] = 0; g[yi(1):] = 0
                    else:
                        g[yi(-9):yi(fy) + 1] = B('dirt'); g[yi(fy)] = B('dirt_path'); g[yi(fy) + 1:] = 0
                        if fy != floor_y(x + (1 if x > 0 else -1)) and fy < -1: g[yi(fy) + 1] = B('stone_brick_stairs[facing=%s]' % ('east' if x > 0 else 'west'))
                s.touch[i, k] = True

    # ------------------------------------------------------------ 지하 진입 램프 2곳 (큰 주차장 북·남쪽, 사이트 x 139..155) → 지하 주차장
    def ramp(s, z_top, step):
        """z_top = 땅 높이 끝, step = +1 (남쪽으로 내려감) / −1 (북쪽으로 내려감). 24칸 동안 8칸 내려가 지하 바닥 −9"""
        x0, x1 = 139, 156
        def FY(n): return max(-9, -1 - max(0, (n + 2) // 3)) if n >= 0 else -1
        for n in range(-2, 30):
            z = z_top + n * step
            fy = FY(n)
            for x in range(x0, x1):
                i, k = s.iz(z), s.ix(x)
                g = s.G[:, i, k]
                wall = x in (x0, x1 - 1)
                if wall:
                    g[yi(-9):yi(-1) + 1] = B('light_gray_concrete'); g[yi(0)] = B('cobblestone_wall') if fy < -1 and n < 26 else 0
                    if n >= 26: g[yi(-1)] = B('light_gray_concrete')
                    if n < 26: g[yi(1):] = 0
                else:
                    g[yi(-9):yi(fy) + 1] = B('gray_concrete'); g[yi(fy) + 1:yi(-1) + 1] = 0
                    if n < 26: g[yi(-1) + 1:] = 0                     # 하늘로 열린 구간
                    else: g[yi(-1)] = B('gray_concrete')              # 지하 안쪽 = 주차장 바닥판이 천장
                    if n >= 0 and fy < FY(n - 1): g[yi(fy) + 1] = B('smooth_stone_stairs[facing=%s]' % ('north' if step > 0 else 'south'))
                    if x == (x0 + x1) // 2 and z % 6 < 3: g[yi(fy)] = B('yellow_concrete')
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
        # IDEA 비스트로 (블록 건물 · 앞 = 남 · 10 × 8, IDEA 북쪽 도로 위)
        x0, z0 = 241, 68
        s.fill(x0, z0, x0 + 10, z0 + 8, 'oak_planks')
        for z in range(z0, z0 + 8):
            for x in range(x0, x0 + 10):
                if x0 < x < x0 + 9 and z0 < z < z0 + 7: continue
                for y in range(0, 4):
                    door = z == z0 + 7 and x in (x0 + 4, x0 + 5) and y <= 1
                    win = y in (1, 2) and (z == z0 + 7 or x in (x0, x0 + 9)) and (x + z) % 3 != 0
                    s.put(x, y, z, None if door else ('glass' if win else 'white_concrete'))
        for z in range(z0 - 1, z0 + 9):
            for x in range(x0 - 1, x0 + 11): s.put(x, 4, z, 'spruce_planks')
        for x in range(x0, x0 + 10): s.put(x, 3, z0 + 8, 'red_wool' if x % 2 else 'white_wool')      # 차양
        s.obj('ic_order_counter', x0 + 1, 0, z0 + 1, 'S'); s.obj('ic_table_2x2', x0 + 4, 0, z0 + 4, 'N')
        for (x, z, f) in ((x0 + 4, z0 + 3, 'S'), (x0 + 5, z0 + 3, 'S'), (x0 + 4, z0 + 6, 'N'), (x0 + 5, z0 + 6, 'N')): s.obj('ic_chair', x, 0, z, f)
        # 리치스태커 (앞 = 서) · 컨테이너 2단 적재 군 (60 × 28, 길이 동서)
        s.obj('ic_reach_stacker', 170, 0, 459, 'W')
        cols = ['ic_container_red', 'ic_container_blue', 'ic_container_green', 'ic_container_grey', 'ic_container_pile']
        for cz in range(461, 489, 5):
            for cx in range(190, 250, 13):
                s.obj(R.choice(cols), cx, 0, cz, R.choice('EW'))
                if R.random() < 0.6: s.obj(R.choice(cols[:4]), cx, 5, cz, R.choice('EW'))
        # BTR · EMERCOM 방벽 (STOP · UNTAR 사이 통로 = 탈출 E) · ULTRA 간판탑 (고속도로 쪽을 봄)
        s.obj('ic_btr', 40, 0, 330, 'W')
        s.obj('ic_stop_barrier', 395, 0, 453, 'S'); s.obj('ic_untar_barrier', 412, 0, 453, 'S')
        s.obj('ic_ultra_tower', 32, 0, 120, 'W')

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
    s = Site(); s.ground(); s.roads(); s.ramp(89, 1); s.ramp(424, -1); s.plant(); s.site_objects()
    res = os.path.abspath(os.path.join(HERE, '../../../src/main/resources/data/encroach/interchange'))
    n = s.export(os.path.join(res, 'site.bin'))
    pl = ic_place.Placer().run()
    mall = [ic_rot.rot_obj(e) for e in pl.out]
    allo = mall + s.objs
    with open(os.path.join(res, 'objects.txt'), 'w', encoding='utf-8') as f:
        f.write('# key x y z face length — 몰 로컬 v7 (북 = IDEA · 서 = 갤러리 · 사이트 = 몰 로컬 + 130,79) · ic_place.py + ic_rot.py + ic_site.py 가 만듦\n')
        for e in allo: f.write('%s %d %d %d %s %d\n' % (e['key'], e['x'], e['y'], e['z'], {'N': 'north', 'E': 'east', 'S': 'south', 'W': 'west'}[e['face']], e['len']))
    np.savez_compressed(os.path.join(HERE, 'baked', 'site.npz'), G=s.G, touch=s.touch, pal=np.array(PAL), off=np.array([OX, OZ, SX0, SZ0]))
    import pickle; pickle.dump(allo, open(os.path.join(HERE, 'baked', 'site_objs.pkl'), 'wb'))
    print('site raw', n, 'cols', int(s.touch.sum()), 'palette', len(PAL), 'objects', len(mall), '+', len(s.objs))
    return s, allo

if __name__ == '__main__': main()

"""인터체인지 사이트 v8 (12/13 · 실제 맵 전체도 그대로): 몰 뼈대 · 오브젝트는 v6 결과를 시계 90° 돌림 (ic_rot), 사이트는 도면 v8 프롬프트 2장 좌표 그대로.
사이트 606 × 588 (북서 0,0) · 몰 1층 외곽 북서 모서리 = 사이트 (287, 94) = 몰 로컬 (31, 4) → 사이트 = 몰 로컬 + (256, 90).
부피: 사이트 x -40..645 · z -40..627 (탈출 길이 사이트 밖 40칸까지). 출력: site.bin (ICS2) · objects.txt · baked/site.npz
세계관 규칙: 광물 블록(철 블록 · 석영 등) 안 씀 — 셔터 · 문틀은 오리지널 rolled_shutter_steel · steel_trim_dark, 흰 타일은 marble_white"""
import os, sys, gzip, struct, random, math, numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_shell, ic_rot
from ic_shell import B, PAL, Y0, NY, yi
import ic_place
from ic_plan import FLOOR, CLOSED, OUT

OX, OZ = 256, 90                           # 사이트 = 몰 로컬 + (256, 90)
SX0, SZ0, SW, SH = -40, -40, 686, 668     # 부피 범위 (사이트 좌표)
PS = (450, 7)                              # 발전소 부지 북서 모서리 (사이트, v8 100 × 86)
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
        g[:yi(-10) + 1] = B('stone'); g[yi(-9):yi(-1)] = B(under); g[yi(-1)] = B(top)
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

    # ------------------------------------------------------------ 땅
    def ground(s):
        def g(x, z):
            v = R.random()
            return 'coarse_dirt' if v < 0.06 else ('podzol' if v < 0.09 else 'grass_block')
        for z in range(0, 589):
            for x in range(0, 607):
                if not s.mall[s.iz(z), s.ix(x)]: s.column(x, z, g(x, z))
    def path(s, pts, width, fn):
        """꺾은선 경로를 폭 width 로 칠함 (fn(x, z, t) — t = 가운데선에서 거리)"""
        r = width / 2.0
        for (ax, az), (bx, bz) in zip(pts, pts[1:]):
            x0, x1 = int(min(ax, bx) - r - 1), int(max(ax, bx) + r + 2)
            z0, z1 = int(min(az, bz) - r - 1), int(max(az, bz) + r + 2)
            dx, dz = bx - ax, bz - az; L2 = dx * dx + dz * dz or 1
            for z in range(z0, z1):
                for x in range(x0, x1):
                    cx, cz = x + 0.5, z + 0.5
                    t = max(0, min(1, ((cx - ax) * dx + (cz - az) * dz) / L2))
                    px, pz = ax + t * dx, az + t * dz
                    dd = math.hypot(cx - px, cz - pz)
                    if dd <= r: s.column(x, z, fn(x, z, dd))
    def road(s, pts, width, line=None):
        def f(x, z, d):
            if line == 'center' and d < 0.75 and (x + z) % 8 < 4: return 'white_concrete'
            if d > width / 2.0 - 0.8: return 'polished_andesite'
            return 'gray_concrete' if R.random() > 0.04 else 'cyan_terracotta'
        s.path(pts, width, f)
    def rail(s, pts):
        """선로: 4칸 자갈 바닥 + 가운데 한 줄 레일 (4방향 이음으로 그려 꺾이는 칸 모양까지)"""
        s.path(pts, 4, lambda x, z, d: 'gravel')
        cells = []
        for (ax, az), (bx, bz) in zip(pts, pts[1:]):
            n = int(max(abs(bx - ax), abs(bz - az)))
            for i in range(n + 1):
                c = (int(round(ax + (bx - ax) * i / max(1, n))), int(round(az + (bz - az) * i / max(1, n))))
                if cells and c == cells[-1]: continue
                if cells and abs(c[0] - cells[-1][0]) + abs(c[1] - cells[-1][1]) == 2:
                    cells.append((c[0], cells[-1][1]))                     # 대각선 → 꺾어서 4방향 이음
                cells.append(c)
        D = {(0, -1): 'north', (0, 1): 'south', (1, 0): 'east', (-1, 0): 'west'}
        for i, c in enumerate(cells):
            dirs = set()
            for j in (i - 1, i + 1):
                if 0 <= j < len(cells): dirs.add(D.get((cells[j][0] - c[0], cells[j][1] - c[1]), 'north'))
            if dirs <= {'north', 'south'}: shape = 'north_south'
            elif dirs <= {'east', 'west'}: shape = 'east_west'
            else: shape = '_'.join(sorted(dirs, key=lambda d: ('north', 'south', 'east', 'west').index(d)))
            s.put(c[0], 0, c[1], 'rail[shape=%s]' % shape)
            s.put(c[0], -1, c[1], 'gravel')
    def trees(s, x0, z0, x1, z1, n, kinds=('oak', 'spruce', 'birch')):
        """숲: 기둥 + 잎 (잎은 사라지지 않게 persistent) · 길 · 건물 · 다른 나무와 3칸 떨어짐"""
        placed = []
        for _ in range(n * 4):
            if len(placed) >= n: break
            x, z = R.randrange(x0, x1), R.randrange(z0, z1)
            i, k = s.iz(z), s.ix(x)
            if not (0 <= i < SH and 0 <= k < SW) or s.lock[i, k] or s.mall[i, k]: continue
            top = s.G[yi(-1), i, k]
            if top not in (B('grass_block'), B('podzol'), B('coarse_dirt')) or s.G[yi(0), i, k] != 0: continue
            if any(abs(x - a) < 4 and abs(z - b) < 4 for a, b in placed): continue
            ok = True
            for dz in range(-2, 3):
                for dx in range(-2, 3):
                    ii, kk = s.iz(z + dz), s.ix(x + dx)
                    if not (0 <= ii < SH and 0 <= kk < SW) or s.G[yi(-1), ii, kk] not in (B('grass_block'), B('podzol'), B('coarse_dirt')): ok = False
            if not ok: continue
            kind = R.choice(kinds); h = R.randint(5, 8) if kind != 'spruce' else R.randint(7, 10)
            for y in range(0, h): s.put(x, y, z, '%s_log' % kind)
            for y in range(h - 3, h + 2):
                rr = 2 if y < h else 1
                if kind == 'spruce': rr = max(0, (h + 1 - y) // 2)
                for dz in range(-rr, rr + 1):
                    for dx in range(-rr, rr + 1):
                        if (dx or dz or y >= h) and abs(dx) + abs(dz) <= rr + 1:
                            ii, kk = s.iz(z + dz), s.ix(x + dx)
                            if s.G[yi(y), ii, kk] == 0: s.put(x + dx, y, z + dz, '%s_leaves[persistent=true]' % kind)
            placed.append((x, z))

    # ------------------------------------------------------------ 도로 · 주차장 · 탈출 길 (도면 v8 2장 좌표)
    def roads(s):
        # 고속도로 (4차로, 남북) x 166..191: 노랑 겹줄 178 · 179, 흰 점선 172 · 185 — 사이트 밖 40칸까지
        def hw(x, z):
            if x in (178, 179): return 'yellow_concrete'
            if x in (172, 185) and z % 8 < 4: return 'white_concrete'
            if x in (166, 191): return 'polished_andesite'
            return 'gray_concrete' if R.random() > 0.04 else 'cyan_terracotta'
        s.fill(166, -40, 192, 628, hw)
        for z in range(-40, 628):
            if 46 <= z <= 84 or 448 <= z <= 460: continue                   # 램프 · 로터리 연결은 뚫음
            s.put(166, 0, z, 'cobblestone_wall'); s.put(191, 0, z, 'cobblestone_wall')
        s.road([(169, 79), (151, 53), (124, 31), (93, 15)], 8)              # 북쪽 램프 (서)
        s.road([(192, 79), (208, 53), (232, 34), (272, 24)], 8)             # 북쪽 램프 (동)
        # 몰 둘레 도로 · 주차장 서쪽 도로 · 로터리
        s.road([(222, 75), (222, 454)], 8, 'center')
        s.road([(222, 80), (447, 80)], 8, 'center')
        s.road([(487, 80), (487, 458)], 8, 'center')
        s.road([(222, 458), (487, 458)], 8, 'center')
        s.road([(192, 454), (214, 454)], 8)
        cx, cz = 217, 454
        for z in range(cz - 11, cz + 12):
            for x in range(cx - 11, cx + 12):
                d = math.hypot(x + 0.5 - cx, z + 0.5 - cz)
                if d <= 10: s.column(x, z, 'gray_concrete' if d > 5 else ('stone_bricks' if d > 4.2 else 'grass_block'))
        s.road([(432, 80), (432, 48), (450, 48)], 6)                         # 발전소 진입로 (정문 = 서쪽)
        s.road([(546, 50), (646, 50)], 6, 'center')                          # P · 발전소 V-ex → 동쪽 밖
        s.road([(487, 458), (530, 481), (555, 492), (646, 492)], 8, 'center')   # E · EMERCOM 도로 → 동쪽 밖
        # IDEA 북쪽 도로 · 고샨 동쪽 하역 도로 · 서쪽 큰 주차장 · 남쪽 주차장 A · 공터 B
        s.asphalt(287, 79, 448, 93, 'x', None)
        for x in range(296, 440, 14):
            for z in range(86, 93): s.column(x + (z - 86) // 2, z, 'yellow_concrete')
        s.asphalt(481, 94, 495, 442, 'z', None)
        s.asphalt(225, 85, 286, 439, 'z', None)
        for z in range(85, 439):                                           # 주차 칸 줄 (동서로 긴 칸 · 폭 3)
            for x in range(228, 286):
                m = (x - 228) % 19
                if (m < 6 or m >= 13) and z % 3 == 0: s.column(x, z, 'white_concrete')
        s.asphalt(240, 467, 290, 516, 'x', None); s.asphalt(302, 468, 361, 497, 'x', None)
        s.asphalt(255, 462, 268, 467, 'z', None); s.asphalt(320, 462, 333, 468, 'z', None)
        # 고카트 트랙 (주차장 북쪽): 바깥 · 안쪽 타이어 벽 + 출발선
        gx0, gz0, gx1, gz1 = 227, 99, 260, 161
        s.asphalt(gx0, gz0, gx1 + 1, gz1 + 1, 'z', None)
        for z in range(gz0, gz1 + 1):
            for x in range(gx0, gx1 + 1):
                edge = x in (gx0, gx1) or z in (gz0, gz1)
                inner = gx0 + 7 <= x <= gx1 - 7 and gz0 + 7 <= z <= gz1 - 7
                iedge = inner and (x in (gx0 + 7, gx1 - 7) or z in (gz0 + 7, gz1 - 7))
                if edge or iedge: s.put(x, 0, z, 'black_concrete' if (x + z) % 2 else 'white_concrete')
                elif inner: s.column(x, z, 'grass_block')
                elif z == gz0 + 20 and x < gx0 + 7: s.column(x, z, 'white_concrete' if x % 2 else 'black_concrete')
        # 놀이터 (분홍 바닥): 그네 틀 · 미끄럼틀 · 모래 칸
        s.fill(247, 279, 272, 300, 'pink_concrete')
        for x in range(250, 258):
            s.put(x, 3, 283, 'spruce_planks')
        for x in (250, 257):
            for y in range(0, 3): s.put(x, y, 283, 'spruce_fence')
        for x in (252, 255): s.put(x, 1, 283, 'chain'); s.put(x, 0, 283, 'spruce_slab')
        for k in range(4): s.put(262 + k, 3 - k, 288, 'yellow_concrete')
        s.put(261, 3, 288, 'yellow_concrete'); s.put(261, 2, 288, 'ladder[facing=west]') if False else None
        for y in range(0, 3): s.put(260, y, 288, 'scaffolding')
        s.fill(249, 291, 256, 298, 'sand')
        for x in range(248, 271): s.put(x, 0, 279, 'spruce_fence'); s.put(x, 0, 299, 'spruce_fence')
        # 탈출 길: R 철길 (북서 끝 → 북쪽 밖) · H 강가 흙길 (서쪽 끝)
        s.rail([(54, -40), (54, 5), (75, 58), (101, 126), (112, 203), (113, 289), (111, 366), (103, 434), (83, 468), (53, 484), (16, 491), (-40, 491)])
        s.path([(101, 366), (53, 362), (0, 359), (-40, 359)], 3, lambda x, z, d: 'dirt_path' if d < 1.0 else 'coarse_dirt')
        # 바닥 패드: EMERCOM 검문소 · 간판탑 받침
        s.fill(530, 473, 579, 512, lambda x, z: R.choice(['gravel', 'gravel', 'coarse_dirt', 'stone', 'andesite']))
        s.road([(530, 481), (555, 492), (646, 492)], 8, 'center')
        s.fill(207, 261, 217, 271, lambda x, z: 'stone_bricks' if (x + z) % 2 else 'polished_andesite')

    def forest(s):
        """숲 (서쪽 · 북쪽 · 동쪽 · 남쪽 가장자리) — 길 · 터널 출구 뒤에 심음"""
        s.trees(0, 0, 165, 589, 260); s.trees(193, 0, 450, 74, 70); s.trees(496, 95, 607, 470, 120)
        s.trees(550, 0, 607, 95, 20); s.trees(193, 520, 607, 589, 90); s.trees(366, 466, 530, 520, 25)

    # ------------------------------------------------------------ 지하 탈출 터널 3곳 (12/13): 세이프룸 · 생존자 캠프 통로 · 밀수 터널 → 동쪽 숲으로 나옴
    def _set(s, x, y, z, name, only_solid=False):
        i, k = s.iz(z), s.ix(x)
        if not (0 <= i < SH and 0 <= k < SW): return
        if only_solid and s.G[yi(y), i, k] == 0: return
        s.G[yi(y), i, k] = B(name) if name else 0; s.touch[i, k] = True
    def tunnel_seg(s, x0, x1, zc, yf):
        """동서로 곧은 터널: 서는 높이 yf · 폭 3 (zc−1..zc+1) · 높이 3 · 돌벽돌 벽 · 6칸마다 나무 받침. 이미 빈 공간(지하 주차장)은 건드리지 않음"""
        for x in range(min(x0, x1), max(x0, x1) + 1):
            beam = x % 6 == 0
            for z in range(zc - 2, zc + 3):
                side = z in (zc - 2, zc + 2)
                i, k = s.iz(z), s.ix(x)
                if s.G[yi(yf), i, k] == 0 and s.G[yi(yf + 1), i, k] == 0: continue      # 원래 비어 있던 곳 (주차장 등)
                if side:
                    for y in range(yf - 1, yf + 4): s._set(x, y, z, 'spruce_log' if beam and yf <= y <= yf + 2 else R.choice(['stone_bricks', 'stone_bricks', 'cracked_stone_bricks', 'mossy_stone_bricks']))
                else:
                    s._set(x, yf - 1, z, R.choice(['gravel', 'stone', 'cobblestone']))
                    for y in range(yf, yf + 3): s._set(x, y, z, None)
                    s._set(x, yf + 3, z, 'spruce_planks' if beam else 'stone_bricks')
                s.lock[i, k] = True
    def stair_line(s, x_low, zc, y_low, y_high, step):
        """계단 줄: 가장 낮은 계단 칸 x_low (서는 높이 y_low) → step 방향(+1 동 / −1 서)으로 한 칸에 한 단씩 올라 y_high 에 섬"""
        face = 'east' if step > 0 else 'west'
        n = y_high - y_low
        for k in range(n):
            x = x_low + step * k; y = y_low + k
            for z in range(zc - 2, zc + 3):
                side = z in (zc - 2, zc + 2)
                i, kk = s.iz(z), s.ix(x)
                if side:
                    for yy in range(y - 1, min(y + 5, 1)): s._set(x, yy, z, 'stone_bricks')
                    if y + 4 >= 0: s._set(x, 0, z, 'stone_brick_wall')        # 땅 위로 나온 출구 난간
                else:
                    for yy in range(yf_floor := y - 3, y): s._set(x, yy, z, 'stone_bricks')
                    s._set(x, y, z, 'stone_brick_stairs[facing=%s]' % face)
                    for yy in range(y + 1, y + 4): s._set(x, yy, z, None)
                    if y + 4 <= -1: s._set(x, y + 4, z, 'stone_bricks')         # 땅속 구간은 천장
                    else:
                        for yy in range(y + 4, 26): s._set(x, yy, z, None)    # 땅 위로 열림
                s.lock[i, kk] = True
    def tunnels(s):
        T = [  # (이름, 시작 x(방 동쪽 벽), 가운데 z, 서는 높이)
            ('세이프룸 (A)', 381, 329, -8),
            ('생존자 캠프 통로 (S)', 411, 275, -8)]
        for name, xs, zc, yf in T:
            s.tunnel_seg(xs, 596, zc, yf)
            s.stair_line(597, zc, yf, 0, +1)                                 # 동쪽으로 올라 숲에 나옴
            xe = 597 + (0 - yf)
            s.path([(xe, zc + 0.5), (646, zc + 0.5)], 3, lambda x, z, d: 'dirt_path' if d < 1.0 else 'coarse_dirt')
        # 밀수 터널 (T): 고샨 차고의 철제 계단(하강) 옆에서 더 깊이 (서는 높이 −13) 내려가 동쪽 숲으로
        zc = 183
        s.stair_line(429, zc, -13, -8, -1)                                   # 차고 바닥(−8) ← 서쪽으로 오르는 계단 · 아래로 내려감
        s.tunnel_seg(430, 596, zc, -13)
        s.stair_line(597, zc, -13, 0, +1)
        s.path([(597 + 13, zc + 0.5), (646, zc + 0.5)], 3, lambda x, z, d: 'dirt_path' if d < 1.0 else 'coarse_dirt')

    # ------------------------------------------------------------ 지하 진입 램프 2곳 (사이트 x 271..285) → 지하 주차장
    def ramp(s, z_top, step):
        x0, x1 = 271, 286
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
                    if n < 26: g[yi(1):] = 0
                else:
                    g[yi(-9):yi(fy) + 1] = B('gray_concrete'); g[yi(fy) + 1:yi(-1) + 1] = 0
                    if n < 26: g[yi(-1) + 1:] = 0
                    else: g[yi(-1)] = B('gray_concrete')
                    if n >= 0 and fy < FY(n - 1): g[yi(fy) + 1] = B('smooth_stone_stairs[facing=%s]' % ('north' if step > 0 else 'south'))
                    if x == (x0 + x1) // 2 and z % 6 < 3: g[yi(fy)] = B('yellow_concrete')
                s.touch[i, k] = True
                s.lock[i, k] = True                                        # 램프 위로 나무 · 다른 칠 금지

    # ------------------------------------------------------------ 동쪽 숲 창고 건물 (16 × 31)
    def warehouse(s):
        x0, z0, x1, z1 = 504, 336, 520, 367
        s.fill(x0, z0, x1, z1, 'smooth_stone')
        for z in range(z0, z1):
            for x in range(x0, x1):
                if x0 < x < x1 - 1 and z0 < z < z1 - 1: continue
                for y in range(0, 7):
                    door = x == x0 and 346 <= z <= 356 and y <= 4
                    s.put(x, y, z, None if door else ('encroach:corrugated_steel' if y > 0 else 'gray_concrete'))
        for z in range(z0 - 1, z1 + 1):
            for x in range(x0 - 1, x1 + 1): s.put(x, 7, z, 'encroach:corrugated_steel')
        s.asphalt(495, 346, 504, 357, 'x', None)

    # ------------------------------------------------------------ 발전소 (v8: 부지 100 × 86 · 도면 07 은 v6 부지를 시계 90° 돌린 것 — 코드는 v6 부지 좌표로 쓰고 P 가 돌림)
    def plant(s):
        px, pz = PS
        P = lambda x, z: (px + 99 - z, pz + x)                          # v6 부지 (x, z) → v8 사이트
        s.fill(px, pz, px + 100, pz + 86, lambda x, z: R.choice(['stone', 'stone', 'andesite', 'gravel', 'polished_andesite']))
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
                if z == 99 and 36 <= x <= 48: continue                     # 정문 (v8 서쪽)
                if z == 0 and 40 <= x <= 47: continue                      # V-ex 도로 쪽 뒷문 (v8 동쪽)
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
        floor(11, 44, 38, 54, -1, 'encroach:marble_white')
        for z in range(44, 56):
            for x in range(10, 40):
                if 10 < x < 39 and 43 < z < 55: continue
                if z == 43: continue
                for y in range(0, 5): s.put(P(x, z)[0], y, P(x, z)[1], 'glass' if y in (1, 2) and (x + z) % 4 == 0 and z != 43 else 'encroach:marble_white')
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
             ('ic_catwalk', 11, 21, 7, 'S'), ('ic_steel_stairs', 40, 23, 0, 'N'),                       # 계단은 복도에 닿게 (도면은 7칸 떨어짐)
             ('ic_office_desk_pc', 12, 46, 0, 'S'), ('ic_office_desk_pc', 20, 46, 0, 'S'), ('ic_office_desk_pc', 28, 46, 0, 'S'), ('ic_office_desk_pc', 33, 49, 0, 'S'),
             ('ic_red_sofa', 12, 51, 0, 'N'), ('ic_steel_shelf', 33, 53, 0, 'N'),
             ('ic_transformer', 58, 13, 0, 'S'), ('ic_transformer', 66, 13, 0, 'S'), ('ic_transformer', 74, 13, 0, 'S'),
             ('ic_transformer', 58, 28, 0, 'S'), ('ic_transformer', 66, 28, 0, 'S'), ('ic_transformer', 74, 28, 0, 'S'),
             ('ic_gantry', 56, 40, 0, 'N'), ('ic_cable_reel', 60, 48, 0, 'N'), ('ic_cable_reel', 66, 48, 0, 'N'),
             ('ic_tanker_truck', 3, 60, 0, 'N'), ('ic_tank_container', 62, 68, 0, 'N'), ('ic_sandbag_hedgehog', 22, 58, 0, 'S'),
             ('ic_guard_booth', 44, 90, 0, 'S'), ('ic_boom_barrier', 36, 97, 0, 'S'), ('ic_billboard', 75, 82, 0, 'W'), ('ic_army_truck', 50, 70, 0, 'N'),
             ('ic_rooftop_chiller', 12, 23, 15, 'S'), ('ic_rooftop_chiller', 20, 23, 15, 'S'), ('ic_rooftop_chiller', 28, 23, 15, 'S'), ('ic_rooftop_chiller', 36, 23, 15, 'S'),
             ('ic_rooftop_mg_nest', 36, 37, 15, 'N'), ('ic_rooftop_tarp_screen', 12, 40, 15, 'N')]
        for key, x, z, y, face in O:                                       # v6 부지 상자 → v8 (시계 90°)
            p = ic_place.PROPS[key]; native = 'W' if key in ic_place.W_NATIVE else 'N'
            fw, fd = ic_place.rot_size(key, (ic_place.DIRS.index(face) - ic_place.DIRS.index(native)) % 4)
            s.obj(key, px + 100 - z - fd, y, pz + x, ic_rot.CW[face])

    # ------------------------------------------------------------ 사이트 오브젝트 · 비스트로 (도면 v8)
    def site_objects(s):
        # IDEA 비스트로 (블록 건물 · 앞 = 남 · 12 × 10)
        x0, z0, w, d = 318, 43, 12, 10
        s.fill(x0, z0, x0 + w, z0 + d, 'oak_planks')
        for z in range(z0, z0 + d):
            for x in range(x0, x0 + w):
                if x0 < x < x0 + w - 1 and z0 < z < z0 + d - 1: continue
                for y in range(0, 4):
                    door = z == z0 + d - 1 and x in (x0 + 5, x0 + 6) and y <= 1
                    win = y in (1, 2) and (z == z0 + d - 1 or x in (x0, x0 + w - 1)) and (x + z) % 3 != 0
                    s.put(x, y, z, None if door else ('glass' if win else 'white_concrete'))
        for z in range(z0 - 1, z0 + d + 1):
            for x in range(x0 - 1, x0 + w + 1): s.put(x, 4, z, 'spruce_planks')
        for x in range(x0, x0 + w): s.put(x, 3, z0 + d, 'red_wool' if x % 2 else 'white_wool')
        s.asphalt(x0 + 4, z0 + d, x0 + 8, 80, 'z', None)
        s.obj('ic_order_counter', x0 + 2, 0, z0 + 1, 'S'); s.obj('ic_table_2x2', x0 + 5, 0, z0 + 5, 'N')
        for (x, z, f) in ((x0 + 5, z0 + 4, 'S'), (x0 + 6, z0 + 4, 'S'), (x0 + 5, z0 + 7, 'N'), (x0 + 6, z0 + 7, 'N')): s.obj('ic_chair', x, 0, z, f)
        # 남쪽 주차장 A: 잠긴 컨테이너 (4 × 10, 앞 = 동) · 리치스태커 + 컨테이너 더미 (20 × 8)
        s.obj('ic_container_red10', 255, 0, 494, 'E')
        s.obj('ic_reach_stacker', 264, 0, 474, 'W')
        s.obj('ic_container_pile10', 276, 0, 473, 'N'); s.obj('ic_container_pile10', 276, 0, 477, 'S')
        # 공터 B: 버려진 차량 무더기 (40 × 14)
        cars = ['ic_car_burnt', 'ic_car_sedan', 'ic_car_hatch', 'ic_car_van', 'ic_car_suv', 'ic_car_burnt']
        for x in range(307, 347, 4):
            for zz, f in ((473, 'N'), (480, 'S')):
                if R.random() < 0.85: s.obj(R.choice(cars), x + R.randint(0, 1), 0, zz + R.randint(0, 1), f)
        # 방역 봉쇄선 검문소 (도면: EMERCOM): STOP · 방역 봉쇄선 방벽 (사이 통로 = 도로) · BTR · ULTRA 간판탑 (고속도로 쪽을 봄)
        s.obj('ic_stop_barrier', 574, 0, 480, 'E'); s.obj('ic_quarantine_barrier', 574, 0, 497, 'E')
        s.obj('ic_btr', 538, 0, 499, 'W')
        s.obj('ic_ultra_tower', 209, 0, 263, 'W')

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
    s = Site(); s.ground(); s.ramp(99, 1); s.ramp(432, -1); s.roads(); s.warehouse(); s.plant(); s.tunnels(); s.forest(); s.site_objects()
    res = os.path.abspath(os.path.join(HERE, '../../../src/main/resources/data/encroach/interchange'))
    n = s.export(os.path.join(res, 'site.bin'))
    pl = ic_place.Placer().run()
    mall = [ic_rot.rot_obj(e) for e in pl.out]
    allo = mall + s.objs
    with open(os.path.join(res, 'objects.txt'), 'w', encoding='utf-8') as f:
        f.write('# key x y z face length — 몰 로컬 v8 (북 = IDEA · 서 = 갤러리 · 사이트 = 몰 로컬 + 256,90) · ic_place.py + ic_rot.py + ic_site.py 가 만듦\n')
        for e in allo: f.write('%s %d %d %d %s %d\n' % (e['key'], e['x'], e['y'], e['z'], {'N': 'north', 'E': 'east', 'S': 'south', 'W': 'west'}[e['face']], e['len']))
    np.savez_compressed(os.path.join(HERE, 'baked', 'site.npz'), G=s.G, touch=s.touch, pal=np.array(PAL), off=np.array([OX, OZ, SX0, SZ0]))
    import pickle; pickle.dump(allo, open(os.path.join(HERE, 'baked', 'site_objs.pkl'), 'wb'))
    bad = [p for p in PAL if any(m in p for m in ('iron_block', 'gold_block', 'diamond_block', 'emerald_block', 'copper_block', 'coal_block', 'lapis_block', 'redstone_block', 'netherite_block', 'quartz', 'amethyst_block'))]
    print('site raw', n, 'cols', int(s.touch.sum()), 'palette', len(PAL), 'objects', len(mall), '+', len(s.objs), '광물 블록:', bad or '없음')
    return s, allo

if __name__ == '__main__': main()

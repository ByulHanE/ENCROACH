"""인터체인지 사이트 v9 (12/13 · 임의 배정 금지 — 도면_v9/00_필독 규칙): 허용목록_전체.csv 에 있는 것만 · 표 값 그대로.
땅 = 14_외부_지형맵 (1픽셀 = 1블록, 색 → 블록 표) · 나무 1925 · 차량 19 · 담 3 (높이: 사용자 12/13 — 옹벽 · 담장 · 노란 구역 경계 7, 발전소 울타리 4, 탈출 통로 자리는 길 폭만큼 비움)
사이트 606 × 588 (북서 0,0) · 사이트 = 몰 로컬 + (256, 91) (허용목록 좌표기준).
뺀 것 (v8 에 있던 것 · 목록에 없음): 지하 탈출 터널 3 · 동쪽 숲 창고 · 큰 주차장 주차선 · 고속도로 돌담 · 아무 데나 심은 숲 · 비스트로 안 가구
부피: 사이트 x -40..645 · z -40..627 (탈출 길이 사이트 밖 40칸까지). 출력: site.bin (ICS2) · objects.txt · baked/site.npz
세계관 규칙: 광물 블록(철 블록 · 석영 등) 안 씀 — 셔터 · 문틀은 오리지널 rolled_shutter_steel · steel_trim_dark, 흰 타일은 marble_white"""
import os, sys, gzip, struct, random, math, numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_shell, ic_shell13, ic_rot                       # v13 (12/14): 뼈대 = ic_shell13 (층 높이 y0 · y4 · y10 · y20 · 층별 외곽)
from ic_shell import B, PAL, Y0, yi
NY = ic_shell13.NY
import ic_place
from ic_plan import FLOOR, CLOSED, OUT

OX, OZ = 256, 91                           # 사이트 = 몰 로컬 + (256, 91) (v9 허용목록)
SX0, SZ0, SW, SH = -40, -40, 686, 668     # 부피 범위 (사이트 좌표)
PS = (444, 7)                              # 발전소 부지 북서 모서리 (사이트, v10 = 서쪽으로 6칸 · 100 × 86)
R = random.Random(1313)
V9 = os.path.join(HERE, '도면_v13')
V137_HALL = True                                   # 12/19 v13.7: 정문 = 실게임 홀·큰 계단 (ic_v137)                 # v13 (12/14)

class Site:
    def __init__(s):
        V, foot6, s.shell_info = ic_shell13.build()
        Vr = ic_rot.rot_volume(V)                                  # [y, z', j] · x' = j + XOFF
        s.G = np.zeros((NY, SH, SW), np.int16)
        s.touch = np.zeros((SH, SW), bool)
        s.lock = np.zeros((SH, SW), bool)
        s.mall = np.zeros((SH, SW), bool)
        bld = foot6                                                # 1층 · 2층(지붕) · 주차장 외곽 칸 (v6 배열)
        bldr = np.zeros((Vr.shape[1], Vr.shape[2]), bool)
        for z in range(ic_shell.H): bldr[:, (224 - z) - ic_rot.XOFF] = bld[z, :]
        k0 = OX + ic_rot.XOFF - SX0; i0 = OZ - SZ0                   # 돌린 배열 (0,0) 이 놓이는 칸
        hh, ww = Vr.shape[1], Vr.shape[2]
        s.G[:, i0:i0 + hh, k0:k0 + ww] = Vr
        s.touch[i0:i0 + hh, k0:k0 + ww] = True
        s.mall[i0:i0 + hh, k0:k0 + ww] = True
        s.lock[i0:i0 + hh, k0:k0 + ww] = bldr
        s.objs = []; s.issues = []
        import csv as _csv
        s.LIST = list(_csv.DictReader(open(os.path.join(V9, '허용목록_전체.csv'), encoding='utf-8-sig')))
        s.load_terrain()
    # 사이트 좌표 → 배열 칸
    def ix(s, x): return x - SX0
    def iz(s, z): return z - SZ0
    def column(s, x, z, top, under='dirt', clear=True):
        """땅 기둥: 몰 뼈대 위면 맨 위(y -1)만 바꿈 (계단 구멍은 그대로)"""
        i, k = s.iz(z), s.ix(x)
        if not (0 <= i < SH and 0 <= k < SW) or s.lock[i, k]: return
        if s.mall[i, k] and s.G[yi(-1), i, k] != 0:
            s.G[yi(-1), i, k] = B(top); return                # v13: 몰 칸 범위 안이어도 외곽 밖 빈 기둥은 땅을 채움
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
    def obj(s, key, x, y, z, face, length=0, src='site'):
        """사이트 좌표 · (x, z) = 덮는 칸 왼위 모서리 · face = 앞면"""
        p = ic_place.PROPS[key]
        native = 'W' if key in ic_place.W_NATIVE else 'N'
        r = (ic_place.DIRS.index(face) - ic_place.DIRS.index(native)) % 4
        bf = ic_place.DIRS[r]
        fw, fd = ic_place.rot_size(key, r)
        ox, oz = ic_place.origin_of(bf, x, z, fw, fd, p['w'], p['d'])
        s.objs.append(dict(key=key, x=ox - OX, y=y, z=oz - OZ, face=bf, len=length, rect=(x - OX, z - OZ, fw, fd), front=face, h=p['h'], src=src))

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
    # ------------------------------------------------------------ v9 땅 (14 지형맵 · 1픽셀 = 1블록)
    TER = {(90, 95, 102): 'asp', (169, 174, 179): 'con', (127, 163, 91): 'grass', (78, 122, 58): 'forest',
           (156, 139, 110): 'gravel', (141, 143, 138): 'rock', (233, 228, 218): 'bld', (43, 43, 43): 'out'}
    def load_terrain(s):
        from PIL import Image
        im = np.asarray(Image.open(os.path.join(V9, '14_외부_지형맵_1픽셀=1블록.png')).convert('RGB'))
        s.T = np.empty((588, 606), object)
        for z in range(588):
            for x in range(606): s.T[z, x] = s.TER.get(tuple(int(v) for v in im[z, x]), 'grass')
    def ter(s, x, z):
        return s.T[z, x] if 0 <= x < 606 and 0 <= z < 588 else 'out'
    def mat(s, c, x, z):
        v = R.random()
        if c == 'asp': return 'gray_concrete_powder' if v < 0.22 else 'black_concrete'          # 표: 검은 콘크리트 + 회색 콘크리트 파우더
        if c == 'con': return 'gray_concrete' if v < 0.45 else ('light_gray_concrete' if v < 0.8 else 'smooth_stone')
        if c == 'grass': return 'grass_block'
        if c == 'forest': return 'podzol' if v < 0.35 else 'grass_block'                         # 잔디 + 회백토
        if c == 'gravel': return 'dirt' if v < 0.35 else ('coarse_dirt' if v < 0.7 else 'gravel')
        if c == 'rock': return 'stone' if v < 0.4 else ('andesite' if v < 0.75 else 'mossy_cobblestone')
        return 'grass_block'
    def ground(s):
        for z in range(588):
            for x in range(606):
                c = s.T[z, x]
                if c in ('out', 'bld'): continue
                s.column(x, z, s.mat(c, x, z))
        # v13 (12/14): 지형맵의 '건물' 칸인데 v13 층별 외곽 밖인 칸 → 가장 가까운 지형 칸과 같은 땅 (지형맵 건물 자리 ≠ v13 외곽)
        from collections import deque
        near = {}; q = deque()
        for z in range(588):
            for x in range(606):
                if s.T[z, x] not in ('out', 'bld'): near[(x, z)] = s.T[z, x]; q.append((x, z))
        while q:
            x, z = q.popleft()
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                p = (x + dx, z + dz)
                if 0 <= p[0] < 606 and 0 <= p[1] < 588 and p not in near and s.T[p[1], p[0]] == 'bld': near[p] = near[(x, z)]; q.append(p)
        s.bld_fill = 0
        for z in range(588):
            for x in range(606):
                if s.T[z, x] == 'bld' and not s.lock[s.iz(z), s.ix(x)] and (x, z) in near:
                    s.column(x, z, s.mat(near[(x, z)], x, z)); s.bld_fill += 1
        # 풀 · 고사리 · 바위 덩어리 (지형 칸 그대로 · 나무 줄과 별개)
        for z in range(588):
            for x in range(606):
                c = s.T[z, x]; i, k = s.iz(z), s.ix(x)
                if s.lock[i, k] or s.mall[i, k] or s.G[yi(0), i, k] != 0: continue
                v = R.random()
                if c == 'grass' and v < 0.18: s.put(x, 0, z, 'short_grass')
                elif c == 'forest' and v < 0.22: s.put(x, 0, z, 'fern' if v < 0.15 else 'short_grass')
                elif c == 'rock':
                    if all(s.ter(x + dx, z + dz) == 'rock' for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))) and v < 0.55:
                        s.put(x, 0, z, 'mossy_cobblestone' if v < 0.2 else ('andesite' if v < 0.4 else 'stone'))
    def marks(s):
        """차선 (표: 흰 · 노랑 콘크리트) — 아스팔트 칸 위에만. 고속도로 4차로: 가운데 노랑 겹줄 · 흰 점선"""
        for z in range(-40, 628):
            for x in range(166, 192):
                if 0 <= z < 588 and s.ter(x, z) not in ('asp', 'out'): continue
                if z < 0 or z >= 588 or s.ter(x, z) == 'out': s.column(x, z, s.mat('asp', x, z))   # 지형맵 바깥 띠(구역 경계 밖) · 사이트 밖 — 고속도로(L0001)는 끊기지 않고 이어짐
                if x in (178, 179): s.column(x, z, 'yellow_concrete')
                elif x in (172, 185) and z % 8 < 4: s.column(x, z, 'white_concrete')
        def center(pts):
            for (ax, az), (bx, bz) in zip(pts, pts[1:]):
                n = int(max(abs(bx - ax), abs(bz - az)))
                for i in range(n + 1):
                    x, z = int(round(ax + (bx - ax) * i / max(1, n))), int(round(az + (bz - az) * i / max(1, n)))
                    if i % 8 < 4 and s.ter(x, z) == 'asp': s.column(x, z, 'white_concrete')
        for pts in ([(222, 75), (222, 454)], [(222, 80), (447, 80)], [(487, 80), (487, 458)], [(222, 458), (487, 458)],
                    [(487, 458), (530, 481), (555, 492), (602, 492)]): center(pts)
    def exits(s):
        """탈출 통로가 사이트 밖(부피 끝 40칸)까지 이어짐 — R 철길 북쪽 · H 흙길 서쪽 · E · P 도로 동쪽 · T 에서 시가지 쪽 도로(서쪽)"""
        s.road([(602, 492), (646, 492)], 8, 'center')
        s.road([(546, 50), (646, 50)], 6, 'center')                            # L0011 발전소 V-ex 도로 (546 → 604) + 사이트 밖 — 지형맵 바깥 띠에서도 끊기지 않게
        s.path([(0, 359), (-40, 359)], 3, lambda x, z, d: 'dirt_path' if d < 1.0 else 'coarse_dirt')
    def road(s, pts, width, line=None):
        def f(x, z, d):
            if line == 'center' and d < 0.75 and (x + z) % 8 < 4: return 'white_concrete'
            return s.mat('asp', x, z)
        s.path(pts, width, f)

    # ------------------------------------------------------------ 철길 (L0012) · 흙길 (L0013)
    RAIL = [(44, -40), (44, 9), (45, 58), (47, 97), (61, 131), (85, 156), (103, 173), (113, 199), (116, 246), (114, 332), (113, 409), (101, 452), (73, 482), (20, 495), (4, 497), (-40, 497)]

    # ------------------------------------------------------------ 나무 (TR 1925) — 표 자리 그대로 · 높이는 표 범위 안에서 들쭉날쭉
    def trees_v9(s):
        s.tree_ids = []
        for r in s.LIST:
            if r['구분'] != '외부 나무': continue
            x, z = int(r['x']), int(r['z']); lo, hi = (int(v) for v in r['높이'].split('~'))
            rr = random.Random(hash(r['ID']) & 0xffff ^ 0x5eed)
            h = rr.randint(lo, hi); kind = rr.choice(('oak', 'oak', 'birch', 'spruce', 'dark_oak'))
            i, k = s.iz(z), s.ix(x)
            g0 = PAL[s.G[yi(0), i, k]]
            soft = s.G[yi(0), i, k] == 0 or g0 in ('minecraft:short_grass', 'minecraft:fern') or 'leaves' in g0 or g0.endswith('_log') \
                or (s.ter(x, z) == 'rock' and g0 in ('minecraft:stone', 'minecraft:andesite', 'minecraft:mossy_cobblestone'))   # 바위 덩어리(지형 표 장식)보다 나무가 먼저
            if s.lock[i, k] or not soft or s.G[yi(-1), i, k] == 0:
                s.issues.append((r['ID'], r['이름'], (x, z), '나무 자리가 담 · 램프 · 건물 칸 (땅 위가 비어 있지 않음)')); continue
            if r['이름'].startswith('작은'):                                         # 덤불 · 작은 나무 2~3
                s.put(x, 0, z, '%s_log' % kind if h == 3 else None)
                for y in range(0 if h == 2 else 1, h):
                    rad = 1 if y < h - 1 else 0
                    for dz in range(-rad, rad + 1):
                        for dx in range(-rad, rad + 1):
                            if abs(dx) + abs(dz) <= 1 + (y == 0) and s._empty(x + dx, y, z + dz): s.put(x + dx, y, z + dz, '%s_leaves[persistent=true]' % kind)
            else:
                trunk = h - 2
                for y in range(0, trunk): s.put(x, y, z, '%s_log' % kind)
                big = r['이름'].startswith('큰')
                for y in range(trunk - (3 if big else 2), h):
                    rad = (3 if big else 2) if y < h - 1 else 1
                    if kind == 'spruce': rad = max(0, min(rad, (h - y + 1) // 2))
                    for dz in range(-rad, rad + 1):
                        for dx in range(-rad, rad + 1):
                            if dx * dx + dz * dz <= rad * rad + 1 and (dx or dz or y >= trunk) and s._empty(x + dx, y, z + dz):
                                s.put(x + dx, y, z + dz, '%s_leaves[persistent=true]' % kind)
            s.tree_ids.append(r['ID'])
    def _empty(s, x, y, z):
        i, k = s.iz(z), s.ix(x)
        if not (0 <= i < SH and 0 <= k < SW) or s.lock[i, k]: return False
        g = s.G[yi(y), i, k]
        return g == 0 or PAL[g] in ('minecraft:short_grass', 'minecraft:fern')

    # ------------------------------------------------------------ 버려진 차량 · 잔해 (CV 19) — 표 칸 그대로 블록으로 (높이 2)
    def wrecks(s):
        s.wreck_ids = []
        for r in s.LIST:
            if r['구분'] != '외부 차량': continue
            x0, z0, w, d = (int(r[k]) for k in ('x', 'z', '가로', '세로'))
            ns = 'NS' in r['방향']; L = d if ns else w
            rr = random.Random(int(r['ID'][2:]) * 7919)
            body = rr.choice(['black_concrete', 'gray_terracotta', 'brown_terracotta', 'cyan_terracotta', 'red_terracotta'])
            for z in range(z0, z0 + d):
                for x in range(x0, x0 + w):
                    a = (z - z0) if ns else (x - x0)                                   # 길이 방향 위치
                    seg = a % 6                                                          # 긴 것 = 차 여러 대가 줄지어 (6칸마다 한 칸 띔)
                    if L > 6 and seg == 5: continue
                    s.put(x, 0, z, 'encroach:corrugated_steel' if seg in (0, 4) else body)
                    top = seg in (1, 2, 3) and L >= 3
                    s.put(x, 1, z, ('black_stained_glass' if seg == 2 else body) if top else ('smooth_basalt' if rr.random() < 0.5 else None))
            s.wreck_ids.append(r['ID'])

    # ------------------------------------------------------------ 담 (W 3 · 노란 구역 경계 L0014 · L0015) — 높이: 사용자 12/13
    WALL_H, FENCE_H = 7, 4
    GAPS = [((42, 47), (-99, 99), 'R 철길'), ((166, 192), (-99, 99), 'T 고속도로'), ((166, 192), (570, 590), 'C 고속도로'),
            ((-99, 30), (356, 362), 'H 흙길'), ((590, 620), (487, 497), 'E 도로'), ((540, 560), (46, 54), 'P 도로 (발전소 동쪽 울타리)')]
    def gap(s, x, z):
        return any(a <= x <= b and c <= z <= d for (a, b), (c, d), _ in s.GAPS)
    def line_cells(s, pts):
        cells = []
        for (ax, az), (bx, bz) in zip(pts, pts[1:]):
            n = int(max(abs(bx - ax), abs(bz - az)))
            for i in range(n + 1):
                c = (int(round(ax + (bx - ax) * i / max(1, n))), int(round(az + (bz - az) * i / max(1, n))))
                if cells and c == cells[-1]: continue
                if cells and abs(c[0] - cells[-1][0]) + abs(c[1] - cells[-1][1]) == 2: cells.append((c[0], cells[-1][1]))   # 대각선 틈 막기
                cells.append(c)
        return cells
    def wall_line(s, pts, kind, skip=None):
        n = 0
        for x, z in s.line_cells(pts):
            if s.gap(x, z) or (skip and skip(x, z)): continue
            i, k = s.iz(z), s.ix(x)
            if not (0 <= i < SH and 0 <= k < SW) or s.mall[i, k]: continue
            g = s.G[:, i, k]
            if g[yi(-1)] == 0 or not s.touch[i, k]: s.column(x, z, 'gravel')
            for y in range(0, s.WALL_H):
                if kind == 'stone': nm = R.choice(['stone_bricks', 'stone_bricks', 'mossy_stone_bricks', 'cracked_stone_bricks', 'mossy_cobblestone'])
                else: nm = ('gray_concrete' if y < 4 else 'iron_bars')                  # 콘크리트 + 철창
                g[yi(y)] = B(nm)
            s.touch[i, k] = True; s.lock[i, k] = True; n += 1
        return n
    def walls(s):
        """v10: 담 · 경계 선은 허용목록 값 그대로 (W0001 · W0002 가로 줄, L0014 · L0015 경로 글)"""
        import re
        by = {r['ID']: r for r in s.LIST}
        def hline(r): x, z, w = int(r['x']), int(r['z']), int(r['가로']); return [(x, z), (x + w - 1, z)]
        def path(r): return [(int(a), int(b)) for a, b in re.findall(r'\((-?\d+),(-?\d+)\)', r['방향'])]
        s.wall_n = {}
        s.wall_n['W0001'] = s.wall_line(hline(by['W0001']), 'stone')
        s.wall_n['W0002'] = s.wall_line(hline(by['W0002']), 'conc')
        s.wall_n['L0014'] = s.wall_line(path(by['L0014']), 'conc')
        s.wall_n['L0015'] = s.wall_line(path(by['L0015']), 'conc')

    # ------------------------------------------------------------ 구역 (Z) — 표 이름 그대로 채움
    def zones(s):
        # Z002 고카트 트랙 (227,99) 33×62 · 바깥 · 안쪽 타이어 벽 + 출발선
        gx0, gz0, gx1, gz1 = 227, 99, 227 + 33 - 1, 99 + 62 - 1
        for z in range(gz0, gz1 + 1):
            for x in range(gx0, gx1 + 1):
                edge = x in (gx0, gx1) or z in (gz0, gz1)
                inner = gx0 + 7 <= x <= gx1 - 7 and gz0 + 7 <= z <= gz1 - 7
                iedge = inner and (x in (gx0 + 7, gx1 - 7) or z in (gz0 + 7, gz1 - 7))
                if edge or iedge: s.put(x, 0, z, 'black_concrete' if (x + z) % 2 else 'white_concrete')
                elif z == gz0 + 20 and x < gx0 + 7: s.column(x, z, 'white_concrete' if x % 2 else 'black_concrete')
        # Z003 놀이터 (247,279) 24×20 · 분홍 바닥 · 그네 틀 · 미끄럼틀 · 모래 칸
        s.fill(247, 279, 271, 299, 'pink_concrete')
        for x in range(250, 258): s.put(x, 3, 283, 'spruce_planks')
        for x in (250, 257):
            for y in range(0, 3): s.put(x, y, 283, 'spruce_fence')
        for x in (252, 255): s.put(x, 1, 283, 'chain'); s.put(x, 0, 283, 'spruce_slab')
        for k in range(4): s.put(262 + k, 3 - k, 288, 'yellow_concrete')
        s.put(261, 3, 288, 'yellow_concrete')
        for y in range(0, 3): s.put(260, y, 288, 'scaffolding')
        s.fill(249, 291, 256, 298, 'sand')
        for x in range(248, 270): s.put(x, 0, 280, 'spruce_fence'); s.put(x, 0, 297, 'spruce_fence')
        # Z013 서쪽 숲 야영지 (57,367) 32×35 — 판잣집 · 컨테이너
        hx0, hz0, hx1, hz1 = 62, 372, 72, 380
        s.fill(hx0, hz0, hx1 + 1, hz1 + 1, 'coarse_dirt')
        for z in range(hz0, hz1 + 1):
            for x in range(hx0, hx1 + 1):
                if hx0 < x < hx1 and hz0 < z < hz1: continue
                for y in range(0, 4):
                    door = z == hz1 and x in (66, 67) and y <= 1
                    win = y == 2 and x in (64, 69) and z in (hz0, hz1)
                    s.put(x, y, z, None if door else ('glass_pane' if win else R.choice(['spruce_planks', 'oak_planks', 'stripped_spruce_log', 'encroach:corrugated_steel'])))
        for z in range(hz0 - 1, hz1 + 2):
            for x in range(hx0 - 1, hx1 + 2): s.put(x, 4, z, 'encroach:corrugated_steel')
        s.put(66, 0, 383, 'campfire[lit=false]')
        s.obj('ic_container_grey', 76, 0, 386, 'W', src='Z011')
        # Z014 멈춘 화물열차 (109,347) 10×55 — 철길 위 화물칸 4량 (블록)
        cells = [c for c in s.line_cells(s.RAIL) if 347 <= c[1] <= 401] if any(r['ID'] == 'Z012' for r in s.LIST) else []   # 12/19: 목록에서 빠지면 열차 안 놓음
        for j, (x, z) in enumerate(cells):
            seg = (z - 347) % 14
            if seg == 13: continue                                                     # 칸 사이 연결
            body = ['brown_terracotta', 'red_terracotta', 'gray_terracotta', 'brown_terracotta'][(z - 347) // 14 % 4]
            for dx in (-1, 0, 1):
                xx = x + dx
                for y in range(1, 5):
                    side = dx != 0 or y == 4
                    nm = ('encroach:corrugated_steel' if y == 4 else body) if side else (None if seg in (0, 12) else body)
                    if y == 1: nm = 'smooth_basalt'
                    s.put(xx, y, z, nm)
            if seg in (2, 10):
                for dx in (-1, 1): s.put(x + dx, 0, z, 'black_concrete')                  # 바퀴 대차
    # ------------------------------------------------------------ 사이트 오브젝트 (S 7)
    def site_objects(s):
        # S0001 IDEA 비스트로 (318,43) 12×10 높이 5 · 앞 = 남 (블록 건물 · 칸 안에서만)
        x0, z0, w, d = 318, 43, 12, 10
        s.fill(x0, z0, x0 + w, z0 + d, 'oak_planks')
        for z in range(z0, z0 + d):
            for x in range(x0, x0 + w):
                if x0 < x < x0 + w - 1 and z0 < z < z0 + d - 1: continue
                for y in range(0, 4):
                    door = z == z0 + d - 1 and x in (x0 + 5, x0 + 6) and y <= 1
                    win = y in (1, 2) and (z == z0 + d - 1 or x in (x0, x0 + w - 1)) and (x + z) % 3 != 0
                    s.put(x, y, z, None if door else ('glass' if win else 'white_concrete'))
        for z in range(z0, z0 + d):
            for x in range(x0, x0 + w): s.put(x, 4, z, 'spruce_planks')
        for x in range(x0, x0 + w): s.put(x, 3, z0 + d - 1, 'red_wool' if x % 2 else 'white_wool')
        by = {r['ID']: r for r in s.LIST}
        for sid, key in (('S0002', 'ic_container_red10'), ('S0003', 'ic_reach_stacker'), ('S0004', 'ic_container_pile10'), ('S0006', 'ic_btr'), ('S0008', 'ic_ultra_tower')):
            if sid not in by: continue                                                 # 12/19: 목록에서 빠진 것(차량) 안 놓음
            r = by[sid]; s.fit(key, int(r['x']), int(r['z']), int(r['가로']), int(r['세로']), r['방향'][-1:], sid)
        cars = ['ic_car_burnt', 'ic_car_sedan', 'ic_car_hatch', 'ic_car_van', 'ic_car_suv', 'ic_car_burnt']
        for x in (range(307, 345, 4) if 'S0005' in by else ()):                         # S0005 (307,473) 40×14 안 · 12/19 v13.10: 사용자 '사진에서 본 차 말고 다 제거' → 목록에서 빠지면 안 놓음
            for zz, f in ((473, 'N'), (480, 'S')):
                if R.random() < 0.85: s.obj(R.choice(cars), x + R.randint(0, 1), 0, zz + R.randint(0, 1), f, src='S0005')
        s.obj('ic_stop_barrier', 574, 0, 481, 'E', src='S0007'); s.obj('ic_quarantine_barrier', 574, 0, 497, 'E', src='S0007')
    def logos(s):
        """v13: 작은 로고 판 (F005 IDEA · F011 ULTRA · F019 OLI) — 뼈대가 기록한 칸(탑 바깥 끝 줄 · 벽 바로 바깥)에 바깥을 보게"""
        FACEOUT = {'서쪽 면': 'W', '동쪽 면': 'E', '북쪽 면': 'N', '남쪽 면': 'S'}
        rows = {r['ID']: r for r in s.LIST}
        for fid, cells in s.shell_info['logos'].items():
            r = rows[fid]; xs = [c[0] for c in cells]; zs = [c[1] for c in cells]
            s.obj(ic_shell13.LOGO_PROPS[fid], min(xs) + OX, int(r['y']), min(zs) + OZ, FACEOUT[r['구역']], src=fid)
    def fit(s, key, X, Z, W_, D_, want, src, y=0):
        """표 칸 (X, Z, 가로, 세로) 안에 모델을 앉힘: 칸 모양에 맞는 방향 중 표 방향과 가장 가까운 것, 남는 칸은 가운데"""
        want = want if want in ('N', 'E', 'S', 'W') else None
        native = 'W' if key in ic_place.W_NATIVE else 'N'; cands = []
        for f in 'NESW':
            fw, fd = ic_place.rot_size(key, (ic_place.DIRS.index(f) - ic_place.DIRS.index(native)) % 4)
            diff = 0 if want is None else min((ic_place.DIRS.index(f) - ic_place.DIRS.index(want)) % 4, (ic_place.DIRS.index(want) - ic_place.DIRS.index(f)) % 4)
            cands.append((not (fw <= W_ and fd <= D_), (fw, fd) != (W_, D_), diff, f, fw, fd))
        cands.sort(); _, _, _, f, fw, fd = cands[0]
        s.obj(key, X + (W_ - fw) // 2, y, Z + (D_ - fd) // 2, f, src=src)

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
        # 울타리 W0003 (철창 + 철조망 · 높이 4 — 사용자 12/13) · 진입로(서) · V-ex 도로(동) 자리는 길 폭만큼 비움
        def fence(x, z):
            X, Z = P(x, z)
            if s.gap(X, Z): return
            for y in range(0, s.FENCE_H - 1): s.put(X, y, Z, 'iron_bars')
            s.put(X, s.FENCE_H - 1, Z, 'encroach:barbed_wire')
        for x in range(86):
            for z in (0, 99):
                if z == 99 and 38 <= x <= 44: continue                     # 진입로 (L0006 · 폭 6, v8 서쪽 z 45..51)
                if z == 0 and 40 <= x <= 47: continue                      # V-ex 도로 (L0011 · v8 동쪽)
                fence(x, z)
        for z in range(100):
            for x in (0, 85): fence(x, z)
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
        # v9: 자리 · 크기 · 방향은 허용목록 P001~P041 (발전소 로컬, 사이트 = +450, +7) 그대로 · 높이 층(1층 0 · 중2층 복도 7 · 옥상 15)만 위 목록 값
        PL = [r for r in s.LIST if r['구분'] == '발전소']
        PLd = {r['ID']: r for r in PL}
        for i_, (key, _x, _z, y, _f) in enumerate(O):                                  # 12/19: 목록 순서(P001~) ↔ 위 표 순서 · 목록에서 빠진 줄(차량)은 안 놓음
            r = PLd.get('P%03d' % (i_ + 1))
            if r is None: continue
            X, Z, W_, D_ = int(r['x']) + px, int(r['z']) + pz, int(r['가로']), int(r['세로'])
            want = r['방향'] if r['방향'] in ('N', 'E', 'S', 'W') else None
            p = ic_place.PROPS[key]; native = 'W' if key in ic_place.W_NATIVE else 'N'
            cands = []
            for f in 'NESW':
                fw, fd = ic_place.rot_size(key, (ic_place.DIRS.index(f) - ic_place.DIRS.index(native)) % 4)
                diff = 0 if want is None else min((ic_place.DIRS.index(f) - ic_place.DIRS.index(want)) % 4, (ic_place.DIRS.index(want) - ic_place.DIRS.index(f)) % 4)
                cands.append(((fw, fd) != (W_, D_), diff, f, fw, fd))
            cands.sort(); _, _, f, fw, fd = cands[0]
            s.obj(key, X + (W_ - fw) // 2, y, Z + (D_ - fd) // 2, f, src=r['ID'])
    # ------------------------------------------------------------
    def bake_shapes(s):
        """v10 (월드 생성 때 미리 놓음 → 이웃 모양을 게임이 안 고쳐 줌): 철창 · 유리판 · 담 · 울타리 이음 상태를 미리 적음"""
        fam = {}
        for i, p in enumerate(PAL):
            n = p.split('[')[0]
            if n.endswith('iron_bars') or n.endswith('glass_pane'): fam[i] = 'pane'
            elif n.endswith('_wall') and n.startswith('minecraft:'): fam[i] = 'wall'
            elif n.endswith('_fence') and n.startswith('minecraft:'): fam[i] = 'fence'
        if not fam: return 0
        soft = {i for i, p in enumerate(PAL) if any(k in p for k in ('air', 'short_grass', 'fern', ':rail', 'campfire', 'chain', 'scaffolding', 'leaves', 'barbed_wire', 'ceiling_light', 'slab', 'stairs'))}
        ids = np.array(sorted(fam)); Y, Z, X = np.nonzero(np.isin(s.G, ids)); n = 0
        cache = {}
        for y, z, x in zip(Y, Z, X):
            g = int(s.G[y, z, x]); f = fam[g]; base = PAL[g].split('[')[0]
            con = []
            for nm, dz, dx in (('north', -1, 0), ('east', 0, 1), ('south', 1, 0), ('west', 0, -1)):
                zz, xx = z + dz, x + dx
                o = int(s.G[y, zz, xx]) if 0 <= zz < SH and 0 <= xx < SW else 0
                con.append((nm, o != 0 and (fam.get(o) == f or (o not in soft and o not in fam))))
            if f == 'wall': props = ','.join('%s=%s' % (nm, 'low' if c else 'none') for nm, c in con) + ',up=true'
            else: props = ','.join('%s=%s' % (nm, 'true' if c else 'false') for nm, c in con)
            key = base + '[' + props + ']'
            if key not in cache: cache[key] = B(key)
            s.G[y, z, x] = cache[key]; n += 1
        return n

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

def park_link_final(s, mall, min_sz=120):
    """지하 주차장(월드 y−4·−3)에서 실제 물건 상자 때문에 끊긴 구역(120칸 이상)끼리, 주차장 벽(회색 콘크리트)만 3칸 폭으로 터서 잇는다. 방(B1 방 줄)은 건드리지 않음."""
    import heapq
    from scipy import ndimage
    SK = ic_shell13.SINK; info = s.shell_info; FP = info['FP']; H, W = FP.shape
    i0, k0 = OZ - SZ0, OX - SX0
    rm = np.zeros((H, W), bool)
    for r in s.LIST:
        if r['구분'] == '방·구역(벽 포함)' and r['층'] == 'B1' and r['가로']:
            x0, z0, w, d = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
            if w * d >= H * W // 2: continue
            rm[max(z0 - 1, 0):z0 + d + 1, max(x0 - 1, 0):x0 + w + 1] = True
    ob = np.zeros((H, W), bool)
    for e in mall:
        if e['y'] != 0 or e['key'].startswith(('ic_escalator', 'ic_stair', 'ic_tunnel')): continue
        x0, z0, w, d = e['rect']; ob[max(z0, 0):max(z0 + d, 0), max(x0, 0):max(x0 + w, 0)] = True
    sub = lambda y: s.G[yi(y - SK), i0:i0 + H, k0:k0 + W]
    CON = B('gray_concrete')
    ag = FP & ~rm & ~ob
    links = []
    for _ in range(80):
        free = ag & (sub(0) == 0) & (sub(1) == 0)
        lab, n = ndimage.label(free); sz = np.bincount(lab.ravel()); sz[0] = 0
        big = [i for i in range(1, n + 1) if sz[i] >= min_sz]
        if len(big) <= 1: break
        main = max(big, key=lambda i: sz[i]); oth = set(big) - {main}
        wallc = ag & ~free & (sub(-1) != 0) & (sub(3) != 0)                       # 주차장 바닥·천장이 있는 칸의 벽·기둥 (몰 외곽 안)
        dist = np.full((H, W), 1 << 30); prev = {}; pq = []
        for z, x in zip(*np.nonzero(lab == main)): dist[z, x] = 0; pq.append((0, z, x))
        heapq.heapify(pq); hit = None
        while pq:
            d_, z, x = heapq.heappop(pq)
            if d_ > dist[z, x]: continue
            if lab[z, x] in oth: hit = (z, x); break
            for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                zz, xx = z + dz, x + dx
                if 0 <= zz < H and 0 <= xx < W and (free[zz, xx] or wallc[zz, xx]):
                    nd = d_ + (0 if free[zz, xx] else 1)
                    if nd < dist[zz, xx]: dist[zz, xx] = nd; prev[(zz, xx)] = (z, x); heapq.heappush(pq, (nd, zz, xx))
        if not hit: links.append(('연결 못 함', sorted(int(sz[i]) for i in oth))); break
        path = [hit]
        while path[-1] in prev: path.append(prev[path[-1]])
        cut = 0
        for z, x in path:
            for dz in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    zz, xx = z + dz, x + dx
                    if 0 <= zz < H and 0 <= xx < W and wallc[zz, xx]:
                        for y in (0, 1, 2): s.G[yi(y - SK), i0 + zz, k0 + xx] = 0
                        cut += 1
        links.append((int(min(p[1] for p in path)), int(min(p[0] for p in path)), int(max(p[1] for p in path)), int(max(p[0] for p in path)), cut))
    return links

ENT_UP = {'D009': 'IDEA 정문', 'D007': '갤러리 중앙 입구', 'D010': 'OLI 정문'}              # 땅 높이 유리 탑 → 안에서 계단 6단으로 1층(월드 y6)까지 (사진)
ENT_PARK = {}   # 12/19 v13.10: D006 · D008 (서쪽 유리 입구) 없앰 — 사용자: 정문 3곳 말고 유리 입구 없음   # 12/16 사용자: 땅 높이에서 지상 주차장으로 이어짐
ENT_DOCK = {'D013': 'IDEA 동측 하역장', 'D014': 'IDEA 동측 하역장', 'D015': 'OLI 동측 하역장', 'D016': 'OLI 동측 하역장'}   # 12/16 사용자: 하역장 땅 높이 부분 → 지상 주차장

def entrance_cut(s, mall=()):
    """12/16: 바깥 출입문. 모두 땅 높이(월드 y0~y2)에서 문 폭 그대로 뚫음.
    · ENT_UP  : 유리 탑을 지나 건물 안 첫 칸부터 계단 6단(y0→y5)으로 1층 바닥(걷는 높이 y6)까지. 계단 옆은 막고(주차장과 안 섞이게) 1층 쪽 구멍 둘레는 유리 난간
    · ENT_PARK · ENT_DOCK : 안쪽으로 곧게 나아가 지상 주차장 빈 칸이 나올 때까지 벽만 뚫음. 하역장 문은 위 1칸에 말아 올린 셔터"""
    info = s.shell_info; IN = info['F1']; FP = info['FP']; H, W = IN.shape
    i0, k0 = OZ - SZ0, OX - SX0
    g = lambda y, z, x: s.G[yi(y), i0 + z, k0 + x]                          # y = 월드 높이 (땅 위 첫 칸 = 0)
    def put(y, z, x, b): s.G[yi(y), i0 + z, k0 + x] = b
    def free(z, x): return g(0, z, x) == 0 and g(1, z, x) == 0
    inb = lambda z, x: 0 <= z < H and 0 <= x < W
    CON, SMS, PANE = B('gray_concrete'), B('smooth_stone'), B('glass_pane')
    FACE = {(0, 1): 'east', (0, -1): 'west', (1, 0): 'south', (-1, 0): 'north'}
    by = {r['ID']: r for r in s.LIST}
    ROOMB = np.zeros((H, W), bool)                                          # 주차장 방(세이프룸 등)은 통로가 지나가지 않음
    for r in s.LIST:
        if r['구분'] == '방·구역(벽 포함)' and r['층'] == 'B1' and r['가로']:
            a_, b_, c_, e_ = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
            if c_ * e_ < H * W // 2: ROOMB[max(b_ - 1, 0):b_ + e_ + 1, max(a_ - 1, 0):a_ + c_ + 1] = True
    from scipy import ndimage
    OBG = np.zeros((H, W), bool)                                            # 주차장 바닥 물건(차량 등) 칸 — 통로가 막히지 않게 피해서 이음
    for e in mall:
        if e['y'] != 0 or e['key'].startswith(('ic_escalator', 'ic_stair', 'ic_tunnel')): continue
        x0_, z0_, w_, d_ = e['rect']; OBG[max(z0_, 0):max(z0_ + d_, 0), max(x0_, 0):max(x0_ + w_, 0)] = True
    FR = np.zeros((H, W), bool)
    for z in range(H):
        for x in range(W): FR[z, x] = FP[z, x] and g(0, z, x) == 0 and g(1, z, x) == 0 and not OBG[z, x]
    PLAB, _n = ndimage.label(FR); _sz = np.bincount(PLAB.ravel()); _sz[0] = 0; PMAIN = int(np.argmax(_sz))   # 주차장 큰 공간 (작은 구석 말고 여기에 이어야 함)
    out = []
    for did in list(ENT_UP) + list(ENT_PARK) + list(ENT_DOCK):
        r = by.get(did)
        if not r: out.append((did, '줄 없음')); continue
        mode = 'up' if did in ENT_UP else ('dock' if did in ENT_DOCK else 'park')
        x0, z0, w, d = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
        cells = [(z, x) for z in range(z0, z0 + d) for x in range(x0, x0 + w)]
        target = IN if mode == 'up' else (IN | FP)
        dirs = [(0, 1), (0, -1)] if w == 1 else [(1, 0), (-1, 0)]
        best = None
        for dz, dx in dirs:
            for t in range(1, 14):
                zc, xc = z0 + d // 2 + dz * t, x0 + w // 2 + dx * t
                if inb(zc, xc) and target[zc, xc]: best = (dz, dx); break
            if best: break
        if not best: out.append((did, '안쪽 못 찾음')); continue
        dz, dx = best; cut = 0; steps = 0; mouth = []
        def ground(z, x):
            nonlocal cut
            for y in (0, 1, 2):
                if g(y, z, x) != 0: put(y, z, x, 0); cut += 1
            if g(-1, z, x) == 0: put(-1, z, x, SMS)
        for z, x in cells:
            # 바깥쪽: 유리 탑 바깥 면
            passed = False
            for t in range(1, 7):
                zz, xx = z - dz * t, x - dx * t
                if not inb(zz, xx): break
                if free(zz, xx):
                    if passed: break
                    continue
                passed = True; ground(zz, xx)
            # 안쪽
            if mode == 'up':
                t = 0
                while t < 10:
                    zz, xx = z + dz * t, x + dx * t
                    if not inb(zz, xx) or IN[zz, xx]: break
                    ground(zz, xx); t += 1
                if V137_HALL: continue                                      # 12/19 v13.7: 6단 계단 대신 실게임 홀(hall_v137)
                for k in range(6):                                          # 계단 6단: k단 = y k 에 계단 블록 · 밑은 콘크리트 · 위 4칸 비움
                    zz, xx = z + dz * (t + k), x + dx * (t + k)
                    if not inb(zz, xx): break
                    for y in range(-1, k): put(y, zz, xx, CON)
                    put(k, zz, xx, B('polished_andesite_stairs[facing=%s,half=bottom]' % FACE[(dz, dx)]))
                    for y in range(k + 1, k + 5): put(y, zz, xx, 0)
                    steps += 1
                zz, xx = z + dz * (t + 6), x + dx * (t + 6)                 # 계단 끝 = 1층 바닥 (y5 바닥판 · y6~7 비움)
                if inb(zz, xx):
                    if g(5, zz, xx) == 0: put(5, zz, xx, SMS)
                    for y in (6, 7):
                        if g(y, zz, xx) != 0: put(y, zz, xx, 0)
                s._stair_run = getattr(s, '_stair_run', []) + [(zz0, xx0) for zz0, xx0 in [(z + dz * (t + k), x + dx * (t + k)) for k in range(6)]]
            else:
                t = 0
                while t < 10:                                               # 유리 탑 · 외벽 · 문 칸 (건물 칸 전까지)
                    zz, xx = z + dz * t, x + dx * t
                    if not inb(zz, xx) or IN[zz, xx] or FP[zz, xx]: break
                    ground(zz, xx); t += 1
                for k in range(3):                                          # 입구 안쪽 3칸은 문 폭 그대로
                    zz, xx = z + dz * (t + k), x + dx * (t + k)
                    if inb(zz, xx) and (IN[zz, xx] or FP[zz, xx]): ground(zz, xx); mouth.append((zz, xx))
                if mode == 'dock': put(3, z, x, B('encroach:rolled_shutter_steel'))
        if mode != 'up' and mouth:                                          # 입구 안쪽 → 가장 가까운 지상 주차장 빈 칸까지 땅 높이 통로 (3칸 폭 · 3칸 높이 · 1층 바닥판 밑)
            import heapq
            M = (IN | FP) & ~ROOMB & ~OBG
            dist = {}; prev = {}; pq = []
            for c in mouth: dist[c] = 0; pq.append((0, c))
            heapq.heapify(pq); hit = None
            while pq:
                dd, c = heapq.heappop(pq)
                if dd > dist.get(c, 1 << 30): continue
                zz, xx = c
                if PLAB[zz, xx] == PMAIN and free(zz, xx) and c not in set(mouth): hit = c; break
                for qz, qx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nz, nx = zz + qz, xx + qx
                    if inb(nz, nx) and M[nz, nx] and dd + 1 < dist.get((nz, nx), 1 << 30):
                        dist[(nz, nx)] = dd + 1; prev[(nz, nx)] = c; heapq.heappush(pq, (dd + 1, (nz, nx)))
            if hit:
                path = [hit]
                while path[-1] in prev: path.append(prev[path[-1]])
                for zz, xx in path:
                    for qz in (-1, 0, 1):
                        for qx in (-1, 0, 1):
                            nz, nx = zz + qz, xx + qx
                            if inb(nz, nx) and M[nz, nx]: ground(nz, nx)
                steps = len(path)
            else: steps = -1
            mouth.clear()
        if mode == 'up' and not V137_HALL:                                  # 계단 옆: 아래(주차장 쪽)는 막고, 1층 쪽 가장자리엔 유리 난간
            run = set(s._stair_run); s._stair_run = []
            px, pz = (1, 0) if dx == 0 else (0, 1)
            for zz, xx in run:
                for sgn in (1, -1):
                    nz, nx = zz + pz * sgn, xx + px * sgn
                    if not inb(nz, nx) or (nz, nx) in run: continue
                    for y in range(0, 5):
                        if g(y, nz, nx) == 0: put(y, nz, nx, CON)
                    if g(5, nz, nx) != 0 and g(6, nz, nx) == 0: put(6, nz, nx, PANE)
        out.append((did, mode, cut, steps))
    return out

def parking_open(s):
    """12/17 사용자: 1층 주차장은 따로 문이 없는 개방형. 주차장 빈 칸에서 바깥쪽으로 곧게 나가 5칸 안에 바깥 땅 빈 칸이 나오면
    그 사이 벽을 땅~1층 바닥판 밑(월드 y0~y4)까지 튼다. 벽이 이어지던 줄을 따라 8칸마다 1칸 기둥은 남김 (1층 바닥판 받침). 방(세이프룸 등) 벽은 그대로."""
    info = s.shell_info; FP = info['FP']; H, W = FP.shape
    foot = info['F1'] | info['F2f'] | FP
    i0, k0 = OZ - SZ0, OX - SX0
    g = lambda y, z, x: s.G[yi(y), i0 + z, k0 + x]
    inb = lambda z, x: 0 <= z < H and 0 <= x < W
    ROOMB = np.zeros((H, W), bool)
    for r in s.LIST:
        if r['구분'] == '방·구역(벽 포함)' and r['층'] == 'B1' and r['가로']:
            a_, b_, c_, e_ = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
            if c_ * e_ < H * W // 2: ROOMB[max(b_ - 1, 0):b_ + e_ + 1, max(a_ - 1, 0):a_ + c_ + 1] = True
    free = lambda z, x: g(0, z, x) == 0 and g(1, z, x) == 0
    carve = {}
    for z in range(H):
        for x in range(W):
            if not (FP[z, x] and free(z, x)) or ROOMB[z, x]: continue
            for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if dx == -1 and ic_shell13.WEST_Z0 <= z <= ic_shell13.WEST_Z1: continue   # 12/19 v13.10: 서쪽 정면은 일직선 벽 · 주차장 입구는 A~D 만
                path = []
                for t in range(1, 6):
                    zz, xx = z + dz * t, x + dx * t
                    if not inb(zz, xx):                                           # 몰 칸 밖 = 바깥
                        break
                    if free(zz, xx):
                        if path and not foot[zz, xx]:                           # 벽을 지나 바깥 땅
                            for c in path: carve[c] = carve.get(c, False) or ((c[1] % 8 == 0) if dz else (c[0] % 8 == 0))
                        break
                    if ROOMB[zz, xx]: break
                    path.append((zz, xx))
    n = 0
    for (z, x), pillar in carve.items():
        if pillar: continue
        for y in range(0, 6):
            if g(y, z, x) != 0: s.G[yi(y), i0 + z, k0 + x] = 0; n += 1
        if g(-1, z, x) == 0: s.G[yi(-1), i0 + z, k0 + x] = B('smooth_stone')
    return len(carve), sum(1 for v in carve.values() if v), n

def main():
    s = Site(); s.ground(); s.marks(); s.rail(s.RAIL); s.path([(101, 366), (53, 362), (0, 359)], 3, lambda x, z, d: 'dirt_path' if d < 1.0 else 'coarse_dirt')
    s.exits(); s.plant(); s.zones(); s.site_objects(); s.logos(); s.walls(); s.wrecks(); s.trees_v9()
    res = os.path.abspath(os.path.join(HERE, '../../../src/main/resources/data/encroach/interchange'))
    print('이음 상태', s.bake_shapes())
    pl = ic_place.Placer().run()
    mall = [ic_rot.rot_obj(e) for e in pl.out]
    s.park_links = park_link_final(s, mall)
    s.popen = parking_open(s)                                  # 12/17: 1층 주차장 개방형 (바깥 벽 틈)
    s.entr = entrance_cut(s, mall)
    import ic_v137; s.v137 = ic_v137.run(s, mall, pl.out, yi, B, OZ - SZ0, OX - SX0)   # 12/19 v13.7: 실게임 반영 (홀·계단 · 탑 · 주차장 A~D)                                   # 12/16: 바깥 출입문 (땅 높이 · 계단 · 주차장 연결)                     # 12/15: 실제 놓인 물건 크기로 지하 주차장 끊긴 곳 마지막 확인 · 잇기
    n = s.export(os.path.join(res, 'site.bin'))
    # 12/16: 주차장 층을 2칸 늘림 — 몰 로컬 y≥2 인 물건(1층 y4 · 2층 y10 · 외벽 로고 등)은 월드 y = 로컬 y + 2. 주차장 · 옥외 하역장(y0)은 그대로
    for e in mall:
        e['y'] = ic_shell13.wy(e['y'])
    sobj = [dict(e, y=ic_shell13.wy(e['y'])) if str(e.get('src', '')).startswith('F') else e for e in s.objs]   # 복사본만 (검사용 s.objs = 몰 로컬 그대로)
    allo = mall + sobj
    with open(os.path.join(res, 'objects.txt'), 'w', encoding='utf-8') as f:
        f.write('# key x y z face length — 몰 로컬 v9 (북 = IDEA · 서 = 갤러리 · 사이트 = 몰 로컬 + 256,91) · ic_place.py + ic_rot.py + ic_site.py 가 만듦\n')
        for e in allo: f.write('%s %d %d %d %s %d\n' % (e['key'], e['x'], e['y'], e['z'], {'N': 'north', 'E': 'east', 'S': 'south', 'W': 'west'}[e['face']], e['len']))
    np.savez_compressed(os.path.join(HERE, 'baked', 'site.npz'), G=s.G, touch=s.touch, pal=np.array(PAL), off=np.array([OX, OZ, SX0, SZ0]))
    import pickle; pickle.dump(allo, open(os.path.join(HERE, 'baked', 'site_objs.pkl'), 'wb')); pickle.dump(dict(pl=pl, site=dict(objs=s.objs, trees=s.tree_ids, wrecks=s.wreck_ids, walls=s.wall_n, issues=s.issues, shell=dict(rails=dict(s.shell_info['rails']), mark=s.shell_info['mark'], facade=s.shell_info['facade'], doors=s.shell_info['doors'], stairs=s.shell_info['stairs']), bld_fill=s.bld_fill)), open(os.path.join(HERE, 'baked', 'v9_state.pkl'), 'wb'))
    bad = [p for p in PAL if any(m in p for m in ('iron_block', 'gold_block', 'diamond_block', 'emerald_block', 'copper_block', 'coal_block', 'lapis_block', 'redstone_block', 'netherite_block', 'quartz', 'amethyst_block'))]
    print('site raw', n, 'cols', int(s.touch.sum()), 'palette', len(PAL), 'objects', len(mall), '+', len(s.objs), '광물 블록:', bad or '없음')
    print('주차장 잇기', s.park_links)
    print('주차장 개방(튼 칸, 기둥, 블록)', s.popen)
    print('바깥 출입문 뚫기', s.entr)
    print('v13.7', {k: v for k, v in s.v137.items() if k != 'removed'}); print('v13.7 뺀 물건', len(s.v137['removed']))
    import csv as _c
    with open(os.path.join(HERE, 'results', '실게임_제거목록.csv'), 'w', encoding='utf-8-sig', newline='') as f:
        w_ = _c.writer(f); w_.writerow(['ID', 'key', 'x', 'y(몰 로컬)', 'z', '까닭'])
        for e in s.v137['removed']: w_.writerow([e.get('src', ''), e['key'], e['x'], e['y'], e['z'], '12/19 v13.7 실게임 정문 홀·계단 자리 (사용자: 실제 게임 우선)'])
    print('walls', s.wall_n, 'trees', len(s.tree_ids), 'wrecks', len(s.wreck_ids), 'issues', s.issues[:10])
    return s, allo

if __name__ == '__main__': main()

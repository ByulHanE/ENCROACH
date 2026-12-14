"""인터체인지 건물 뼈대 (12/13 · 구조물 단계 B-2): 칸 분류 지도 → 블록 (벽 · 바닥 · 천장 · 문 · 닫힌 매장 · 지하).
높이 (몰 로컬 y, 1층 바닥 위 = 0): 지하 바닥 판 -9 · 지하 -8..-2 (7칸) · 1층 바닥 판 -1 · 1층 0..8 · 2층 바닥 판 9 · 2층 10..18 · 지붕 판 19.
  IDEA · 갤러리(2층 밖) · 정문 홀 · 창고 · 사무실 = 지붕 9 / 고샨 · OLI 통층 · 2층 회랑 = 지붕 19 / 하역장 = 지붕 없음(옥외).
출력: baked/shell.npz (부피) · src/main/resources/data/encroach/interchange/shell.bin (게임용) · results/07~ 미리보기"""
import os, sys, gzip, struct, csv, math, numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from ic_plan import *

Y0, NY = -16, 42                     # y -16 .. 25 (12/13: -16..-11 = 밀수 터널 깊이 · 그 밖은 돌)
def yi(y): return y - Y0

# ---------------------------------------------------------------- 구역 (도면 5장)
F1_RECTS = [  # 이름, x0, x1, z0, z1, 지붕 y, 옥외
    ('idea_dock', 4, 92, 0, 25, None), ('oli_dock', 265, 351, 0, 25, None),
    ('goshan_w', 92, 111, 1, 25, 9), ('goshan_e', 240, 265, 1, 25, 9), ('goshan_office', 112, 125, 1, 15, 9), ('oli_office', 274, 298, 184, 193, 9),
    ('idea_hall', 4, 92, 157, 194, 9), ('idea', 4, 92, 25, 194, 9), ('goshan', 92, 265, 1, 124, 19), ('oli', 265, 351, 25, 194, 19), ('gallery', 91, 266, 123, 194, 9)]
F2_RECT = (98, 262, 83, 167)
def zone_at(x, z):
    for n, x0, x1, z0, z1, roof in F1_RECTS:
        if x0 <= x < x1 and z0 <= z < z1: return n, roof
    return None, None
def in_f2(x, z): return F2_RECT[0] <= x < F2_RECT[1] and F2_RECT[2] <= z < F2_RECT[3]

# ---------------------------------------------------------------- 블록
PAL = ['minecraft:air']
def B(name):
    name = name if ':' in name else 'minecraft:' + name
    if name not in PAL: PAL.append(name)
    return PAL.index(name)
AIR = 0

FLOOR_MAT = {'idea': 'smooth_stone', 'idea_hall': 'polished_diorite', 'goshan': 'white_terracotta', 'oli': 'light_gray_concrete', 'gallery': 'polished_andesite',
             'idea_dock': 'stone_bricks', 'oli_dock': 'stone_bricks', 'goshan_w': 'gray_concrete', 'goshan_e': 'gray_concrete', 'goshan_office': 'spruce_planks', 'oli_office': 'birch_planks'}
SHOP_FLOORS = ['oak_planks', 'birch_planks', 'white_concrete', 'light_gray_terracotta', 'spruce_planks', 'encroach:marble_white', 'polished_blackstone', 'stripped_birch_wood', 'dark_oak_planks', 'calcite']

def floor_block(zone, x, z, rgb):
    if zone == 'gallery':
        r, g, b = rgb
        if not (abs(r - 247) < 6 and abs(g - 246) < 6 and abs(b - 242) < 6):     # 갤러리 안 매장 (다른 바닥색)
            return B(SHOP_FLOORS[(r * 7 + g * 3 + b) % len(SHOP_FLOORS)])
        return B('polished_andesite' if ((x // 4) + (z // 4)) % 2 else 'polished_diorite')
    if zone == 'goshan': return B('white_terracotta' if (x + z) % 2 else 'light_gray_terracotta')
    return B(FLOOR_MAT.get(zone, 'smooth_stone'))

def facade(zone, x, z, y, top):
    """바깥벽: 도면 4장 팔레트 (IDEA 노랑·파랑 세로 띠 · 고샨 분홍/빨강 테라코타 · OLI 밝은 회색 + 파랑·노랑 띠 · 갤러리 정면 유리 + 흰 틀 · 하역장 쪽 심층암 타일)"""
    if y == top: return B('light_gray_concrete')                        # 난간 (파라펫)
    if zone in ('idea', 'idea_hall', 'idea_dock'):
        if z <= 26 and zone != 'idea_hall': return B('deepslate_tiles') if y % 3 else B('polished_deepslate')
        band = (x if z > 180 else z) // 5 % 4
        if x <= 5 and z > 26 and z < 180: band = z // 5 % 4
        if y < 1: return B('gray_concrete')
        return B(['yellow_concrete', 'blue_concrete', 'yellow_concrete', 'light_gray_concrete'][band])
    if zone in ('goshan', 'goshan_w', 'goshan_e', 'goshan_office'):
        if z <= 2: return B('pink_terracotta') if y % 4 else B('red_terracotta')
        return B('pink_terracotta')
    if zone in ('oli', 'oli_dock', 'oli_office'):
        if z <= 26 and zone == 'oli_dock': return B('deepslate_tiles') if y % 3 else B('polished_deepslate')
        if y in (6, 7): return B('blue_concrete')
        if y == 8: return B('yellow_concrete')
        return B('light_gray_concrete')
    # 갤러리 남쪽 정면: 유리 커튼월 + 흰 콘크리트 틀
    if y == 0 or y >= top - 1: return B('white_concrete')
    if x % 5 == 0: return B('white_concrete')
    return B('glass')

def interior_wall(zone, y):
    if zone in ('goshan', 'goshan_w', 'goshan_e'): return B('white_concrete') if y < 3 else B('light_gray_concrete')
    if zone in ('idea', 'idea_hall'): return B('light_gray_concrete')
    if zone == 'oli': return B('gray_concrete') if y < 2 else B('light_gray_concrete')
    return B('white_concrete') if y > 0 else B('gray_concrete')

# ---------------------------------------------------------------- 계단 · 에스컬레이터 (바닥 판 뚫기 · 오브젝트 단계와 같이 씀)
STAIRS_SKIPPED = []                # (v9 때 쓰던 것 · v10 은 비움)
RAILS = []                         # v10: 바닥 개구부 둘레 난간 칸 (x, y, z) — v6 칸

def stairs_plan(f1, f2, b1):
    """v10 (12/13): 허용목록 '몰 내부' 의 계단 · 에스컬레이터 줄 그대로 → (이름, x, y, z, 가로, 세로, 높이, 방향, 뚫을 판 y, 종류, ID) — v6 칸.
    몸체 줄(높이 > 0)만 돌려줌. 1층↔2층 = y0..9 비움 (2층 판 y9 포함) · 1층↔지하 에스컬레이터 = y −8..−1 비움 (1층 바닥 y −1 포함).
    높이 0 줄(2층 바닥 개구부 · 지하 착지 칸)은 몸체가 이미 뚫은 자리 — 개구부 긴 변 바깥에 유리 난간 칸만 RAILS 에 적음."""
    import ic_place
    out = []; RAILS.clear()
    for r in [v[0] for v in ic_place.LIST.values()]:
        o = r['이름']
        if not o.startswith(('계단', '에스컬레이터')): continue
        X, Z, W_, D_ = (int(r[k]) for k in ('x', 'z', '가로', '세로')); y = int(r['y'] or 0); h = int(r['높이'] or 0)
        x, z, w, d = Z, 225 - X - W_, D_, W_
        if h == 0:
            if y == 10:                                                          # 2층 바닥 개구부 → 긴 변 바깥 난간 (2층 바닥 위)
                yy = 10
            elif y == -8: continue                                              # 지하 착지 칸 = 비워 둠
            else: continue
        elif '지하' in o:
            out.append((o, x, -8, z, w, d, 8, r['방향'], -1, 'b1esc', r['ID'])); yy = 0       # 1층 바닥 구멍 둘레 난간 (1층 바닥 위)
        else:
            out.append((o, x, y, z, w, d, h, r['방향'], y + h - 1, 'up', r['ID'])); continue
        long_x = w >= d
        cells = ([(xx, z - 1) for xx in range(x, x + w)] + [(xx, z + d) for xx in range(x, x + w)]) if long_x else \
                ([(x - 1, zz) for zz in range(z, z + d)] + [(x + w, zz) for zz in range(z, z + d)])
        for cx, cz in cells: RAILS.append((cx, yy, cz))
    return out

# ---------------------------------------------------------------- 짓기
def clean_anchor(f1):
    """큰 매장(IDEA · 고샨 · OLI) 안에 남은 선반 그림 선 → 바닥. 매장 테두리(2칸 안)에 닿는 벽 · 넓은 닫힌 구역은 그대로"""
    from collections import deque
    f1 = f1.copy(); seen = np.zeros_like(f1, bool)
    anch = {'idea': (4, 92, 25, 157), 'goshan': (111, 240, 25, 124), 'oli': (265, 351, 25, 184)}
    def zname(x, z):
        for k, (x0, x1, z0, z1) in anch.items():
            if x0 + 2 <= x < x1 - 2 and z0 + 2 <= z < z1 - 2: return k
    for z0, x0 in np.argwhere(np.isin(f1, (WALL, CLOSED))):
        if seen[z0, x0]: continue
        k0 = f1[z0, x0]; comp = []; q = deque([(z0, x0)]); seen[z0, x0] = True
        while q:
            z, x = q.popleft(); comp.append((z, x))
            for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                zz, xx = z + dz, x + dx
                if 0 <= zz < H and 0 <= xx < W and not seen[zz, xx] and f1[zz, xx] == k0:
                    seen[zz, xx] = True; q.append((zz, xx))
        if not all(zname(x, z) for z, x in comp): continue
        if k0 == CLOSED:
            arr = np.zeros((H, W), bool)
            for z, x in comp: arr[z, x] = True
            def ero(a): return a & np.roll(a, 1, 0) & np.roll(a, -1, 0) & np.roll(a, 1, 1) & np.roll(a, -1, 1) & np.roll(np.roll(a, 1, 0), 1, 1) & np.roll(np.roll(a, -1, 0), -1, 1) & np.roll(np.roll(a, 1, 0), -1, 1) & np.roll(np.roll(a, -1, 0), 1, 1)
            if ero(ero(arr)).sum() >= 4: continue                              # 진짜 닫힌 방 (5칸 넘게 두꺼운 덩어리)
        for z, x in comp: f1[z, x] = FLOOR
    return f1

def build():
    P = load_all()
    f1, c1 = P['f1']; f2, c2 = P['f2']; b1, cb = P['b1']
    f1 = clean_anchor(f1); P['f1'] = (f1, c1)
    V = np.zeros((NY, H, W), np.int16)                                    # [y, z, x]
    V[:yi(-10)] = B('stone')                                              # 지하 주차장 아래 깊은 땅 (터널 높이)
    inside = (f1 != OUT)
    zone = np.empty((H, W), object); roof = np.full((H, W), -99, np.int16)
    for z in range(H):
        for x in range(W):
            n, rf = zone_at(x, z); zone[z, x] = n
            if n and inside[z, x]: roof[z, x] = rf if rf is not None else -99
            if in_f2(x, z) and n: roof[z, x] = 19
    # 지하 ---------------------------------------------------
    for z in range(H):
        for x in range(W):
            V[yi(-10), z, x] = B('stone')
            k = b1[z, x]
            if k in (CLOSED, OUT):
                edge = any(0 <= z + dz < H and 0 <= x + dx < W and b1[z + dz, x + dx] == FLOOR for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                for y in range(-9, -1): V[yi(y), z, x] = B('smooth_stone') if edge and y > -9 else B('stone')
            elif k == WALL:
                V[yi(-9), z, x] = B('gray_concrete')
                for y in range(-8, -1): V[yi(y), z, x] = B('gray_concrete') if y in (-8, -2) else B('light_gray_concrete')
            else:
                r, g, bb = cb[z, x]
                room = not (abs(r - 232) < 6 and abs(g - 232) < 6)
                V[yi(-9), z, x] = B(('purpur_block' if (r, g, bb) == (226, 201, 217) else 'polished_andesite') if room else 'gray_concrete')
                if not room and x % 6 == 0 and z % 9 in (2, 3, 4, 5): V[yi(-9), z, x] = B('white_concrete')   # 주차 칸 줄
            V[yi(-1), z, x] = B('gray_concrete')                          # 지하 천장 = 1층 바닥 판 (아래에서 덮어씀)
    # 1층 ---------------------------------------------------
    wall_top = np.zeros((H, W), np.int16)
    for z in range(H):
        for x in range(W):
            if not inside[z, x] or zone[z, x] is None:
                V[yi(-1), z, x] = B('andesite') if (x + z) % 7 else B('stone_bricks')   # 바깥 포장 (사이트 단계에서 다시)
                continue
            n = zone[z, x]
            V[yi(-1), z, x] = floor_block(n, x, z, tuple(c1[z, x]))
            k = f1[z, x]
            nb = [roof[zz, xx] for zz in range(z - 1, z + 2) for xx in range(x - 1, x + 2) if 0 <= zz < H and 0 <= xx < W and inside[zz, xx]]
            rmax = max(nb) if nb else 9
            outdoor_nb = any(0 <= z + dz < H and 0 <= x + dx < W and (not inside[z + dz, x + dx] or zone[z + dz, x + dx] in ('idea_dock', 'oli_dock'))
                             for dz in (-2, -1, 0, 1, 2) for dx in (-2, -1, 0, 1, 2))
            if k in (WALL, GDOOR, SHUT, DOOR):
                ext = outdoor_nb and n not in ('idea_dock', 'oli_dock')
                if n in ('idea_dock', 'oli_dock'):                          # 하역장 담장
                    top = 4 if k == WALL else 3; ext = True
                else:
                    top = (rmax if rmax > 0 else 9) + (1 if ext else 0)
                if in_f2(x, z) and not ext: top = 8                          # 2층 회랑 아래 벽은 2층 바닥까지
                wall_top[z, x] = top
                for y in range(0, top + 1):
                    blk = facade(n, x, z, y, top) if ext else interior_wall(n, y)
                    if k == GDOOR:
                        if y <= 2: blk = AIR if (x + z) % 5 in (1, 2) or y <= 1 and ((x + z) % 5 in (1, 2)) else B('glass')
                        if (x + z) % 5 in (1, 2) and y <= 1: blk = AIR
                        elif y <= 5: blk = B('glass')
                    elif k == SHUT:
                        blk = AIR if y <= 2 else (B('encroach:steel_trim_dark') if y == 3 else blk)
                    elif k == DOOR:
                        blk = AIR if y <= 1 else blk
                    V[yi(y), z, x] = blk
            elif k == CLOSED:
                face = any(0 <= z + dz < H and 0 <= x + dx < W and f1[z + dz, x + dx] == FLOOR for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                for y in range(0, 9):
                    if face and y <= 5: V[yi(y), z, x] = B('encroach:rolled_shutter_steel')   # 내린 셔터 (오리지널 철제 셔터 블록 · 광물 블록 금지)
                    else: V[yi(y), z, x] = B('gray_concrete')
                V[yi(9), z, x] = B('gray_concrete')
            # 천장 · 지붕
            rf = roof[z, x]
            if rf == 9 and not in_f2(x, z): V[yi(9), z, x] = B('gray_concrete')
            if rf == 19:
                V[yi(19), z, x] = B('gray_concrete')
    # 2층 ---------------------------------------------------
    for z in range(F2_RECT[2], F2_RECT[3]):
        for x in range(F2_RECT[0], F2_RECT[1]):
            k = f2[z, x]
            if k == VOID:
                V[yi(9), z, x] = AIR if f1[z, x] != CLOSED else V[yi(9), z, x]
                V[yi(19), z, x] = B('glass')                                 # 보이드 위 천창
                continue
            if k == OUT: continue
            if k == GDOOR and any(f2[z + dz, x + dx] == VOID for dz in (-1, 0, 1) for dx in (-1, 0, 1)):
                k = FLOOR                                                    # 보이드 둘레 유리 = 난간 (오브젝트 단계에서 유리 난간 조립 블록)
            r, g, bb = c2[z, x]
            corridor = abs(r - 247) < 6 and abs(g - 246) < 6
            V[yi(9), z, x] = B(('encroach:marble_white' if (x // 3 + z // 3) % 2 else 'polished_diorite') if corridor else SHOP_FLOORS[(r * 5 + g * 11 + bb) % len(SHOP_FLOORS)])
            ext = any(not in_f2(x + dx, z + dz) for dz in (-1, 0, 1) for dx in (-1, 0, 1))
            if k in (WALL, GDOOR, SHUT, DOOR):
                top = 19 if ext else 18
                for y in range(10, top + 1):
                    blk = (B('light_gray_concrete') if y in (10, top) else (B('glass') if ext and y in range(12, 17) and x % 4 else B('white_concrete')))
                    if k == GDOOR:
                        if (x + z) % 5 in (1, 2) and y <= 11: blk = AIR
                        elif y <= 15: blk = B('glass')
                    elif k == SHUT: blk = AIR if y <= 12 else (B('encroach:steel_trim_dark') if y == 13 else blk)
                    V[yi(y), z, x] = blk
                if ext: V[yi(20), z, x] = B('light_gray_concrete')            # 지붕 난간
            elif k == CLOSED:
                face = any(f2[z + dz, x + dx] == FLOOR for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                for y in range(10, 19): V[yi(y), z, x] = B('encroach:rolled_shutter_steel') if face and y <= 15 else B('gray_concrete')
    # 계단 자리 판 뚫기 ---------------------------------------
    stairs = stairs_plan(P['f1'], P['f2'], P['b1'])
    for o, x, y, z, w, d, h, face, cut, kind, mid in stairs:
        for xx in range(x, x + w):
            for zz in range(z, z + d):
                if 0 <= xx < W and 0 <= zz < H:
                    for yy in range(y, cut + 1): V[yi(yy), zz, xx] = AIR       # 계단 자리 비움 (판 포함)
    for cx, cy, cz in RAILS:                                              # 개구부 · 지하 구멍 둘레 유리 난간 (바닥이 있는 칸만)
        if 0 <= cx < W and 0 <= cz < H and V[yi(cy), cz, cx] == AIR and V[yi(cy - 1), cz, cx] != AIR:
            V[yi(cy), cz, cx] = B('glass_pane')
    # 천장 조명 (12/13 · B-5): 8칸 격자 · 바닥 칸 위 첫 천장 바로 아래 (유리 천창 · 옥외 하역장 제외) — 발전소 레버로 켜짐
    LAMP = B('encroach:ic_ceiling_light'); GLASS = B('glass'); n_l = 0
    for z in range(4, H, 8):
        for x in range(4, W, 8):
            for cls, y0, ok in ((f1, 0, zone[z, x] not in (None, 'idea_dock', 'oli_dock') and inside[z, x]), (f2, 10, in_f2(x, z)), (b1, -8, True)):
                if not ok or cls[z, x] != FLOOR: continue
                if V[yi(y0), z, x] != AIR or V[yi(y0 - 1), z, x] == AIR: continue
                for y in range(y0 + 3, NY + Y0):
                    if V[yi(y), z, x] != AIR:
                        if V[yi(y), z, x] != GLASS and V[yi(y - 1), z, x] == AIR: V[yi(y - 1), z, x] = LAMP; n_l += 1
                        break
    print('lamps', n_l)
    np.savez_compressed(os.path.join(HERE, 'baked', 'shell.npz'), V=V, pal=np.array(PAL))
    return V, stairs

# ---------------------------------------------------------------- 게임용 파일 (기둥마다 줄 단위)
def export(V, path):
    data = bytearray()
    data += b'ICSH' + struct.pack('>HHhH', W, H, Y0, NY) + struct.pack('>H', len(PAL))
    for p in PAL: e = p.encode(); data += struct.pack('>B', len(e)) + e
    for z in range(H):
        for x in range(W):
            col = V[:, z, x]; runs = []; s = 0
            for y in range(1, NY + 1):
                if y == NY or col[y] != col[s]: runs.append((s, y - s, int(col[s]))); s = y
            data += struct.pack('>B', len(runs))
            for a, n, p in runs: data += struct.pack('>BBH', a, n, p)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with gzip.open(path, 'wb', 9) as f: f.write(bytes(data))
    return len(data)

if __name__ == '__main__':
    V, st = build()
    n = export(V, os.path.abspath(os.path.join(HERE, '../../../src/main/resources/data/encroach/interchange/shell.bin')))
    print('palette', len(PAL), 'raw', n, 'solid', int((V != 0).sum()), 'stairs', len(st), {k: sum(1 for s in st if s[9] == k) for k in ('up', 'down', 'b1', 'f2', 'esc')})

"""인터체인지 몰 뼈대 v13 (12/14 · 도면_v13): 층 높이 · 층별 외곽 · 평면도 벽 · 문 · 외관을 표 그대로.
v7 로컬(북 = IDEA, x 0..224, z 0..358)에서 바로 지은 뒤, 아래 단계(ic_place · ic_site)가 쓰는 v6 배열로 바꿔 넘김.

높이 (00_필독 2장 · 고정): 주차장 바닥 y0(= 바깥 땅) · 1층 바닥 y4 · 2층 바닥 y10 · 지붕 y20 · 파라펫 y21
  주차장 = y0..2 빈 공간 · y3 = 1층 바닥판 / 1층 = y4.. · 갤러리는 y9 = 2층 바닥판, 통층(IDEA · 고샨 · OLI)은 y19 까지 빈 공간 / 2층 = y10..19 / 지붕판 y20
층별 바닥 = 층별_외곽_칸범위.csv 그대로 (1층 · 2층(지붕 외곽) · 주차장(지상)) — 그 밖은 그 층 바닥 없음
벽 · 닫힌 칸 = 평면도 01 · 02 · 03 (1칸 = 4px, 칸 (x, z) = 그림 (60 + 4x, 100 + 4z)):
  1 · 2층: 짙은 회색 (92,92,102) = 닫힌 칸, 검정 (46,46,46) = 방 테두리 벽, 회색 (140) = 바닥 없음, 2층 빗금 회색 (207 · 184) = 통층(지붕만)
  주차장: (58,58,58) = 콘크리트 벽 · 기둥 덩어리, 갈색 (94,84,72) = 주차장 아님(기초 콘크리트)
외벽: 2층(지붕) 외곽 둘레 칸 = 땅(y0)부터 지붕(y20)까지 + 파라펫 y21 · 1층 외곽이 더 넓은 띠의 바깥 가장자리 = y0..y4 벽 · 주차장 외곽 둘레(1층 밖) = y0..y4 벽
열린 곳 = 문 목록(D) · 외관(F) 유리 커튼월뿐."""
import os, csv, re, collections
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
V13 = os.path.join(HERE, '도면_v13')
import ic_shell
from ic_shell import B, PAL, Y0, yi
SINK = 0                                   # 12/16: 지하로 내리던 것 취소 (주차장 = 지상)
STRETCH = 2                                # 12/16 사용자 결정: 1층 바닥 = 땅에서 6칸(1.5층) — 주차장 층을 2칸 늘림. 월드 y = 몰 로컬 y (y≤1) · 몰 로컬 y + 2 (y≥2)
# 12/19 v14 층 높이 (월드): 주차장 바닥 y0 · 주차장 높이 6 (y0~5) · 1층 바닥판 y6 · 1층 걷는 높이 y7 · 1층 안 높이 5 (y7~11)
#   · 2층 바닥판 y12 · 2층 걷는 높이 y13 · 2층 안 높이 6 (y13~18) · 지붕 y19 · 그 위 외벽(파라펫) · 유리 탑
#   몰 로컬: 주차장 0~2 · 1층 바닥판 3 · 1층 4~8 · 2층 바닥판 9 · 2층 10~19 · 지붕 20 → 로컬 2층 안 15~18 네 층을 접음
def wy(y):
    if y <= 1: return y
    if y <= 14: return y + 3
    if y <= 18: return 17
    return y - 1
def LOCAL_OF(w):
    if w <= 1: return w
    if w <= 4: return 1                     # 주차장 가운데 칸을 늘림 (0 · 1 · 1 · 1 · 1 · 2)
    if w <= 17: return w - 3
    return w + 1                            # 월드 18 = 로컬 19 (2층 천장 · 조명) · 19 = 지붕 로컬 20
def wy_floor(level): return {'P': 0, '1F': 7, '2F': 13, 'ROOF': 19}[level]
NY = 61                                   # y −16 .. 44 (12/19 v13.9: 외벽 30 · 유리 탑 36 + 로고 3 · 늘림 2)
WEST_PLANE, WEST_Z0, WEST_Z1 = 32, 11, 341   # 12/19 v13.10: 서쪽 정면 일직선 (ULTRA 구간 외벽 줄 x32 에 맞춤)
WALL_TOP = 30                             # 12/19 v13.9 실게임: 외벽 높이 = 주차장 높이의 6~7배 (몰 로컬 30 → 월드 32) · 지붕(로컬 20)은 그대로, 위는 파라펫 벽
ic_shell.NY = NY
W7, H7 = 225, 359                          # v7 로컬 x · z
AIR = 0

def rows():
    return list(csv.DictReader(open(os.path.join(V13, '허용목록_전체.csv'), encoding='utf-8-sig')))

def floor_mask(layer):
    m = np.zeros((H7, W7), bool)
    for r in csv.DictReader(open(os.path.join(V13, '층별_외곽_칸범위.csv'), encoding='utf-8-sig')):
        if r['층'] == layer: m[int(r['z']), int(r['x 시작']):int(r['x 끝(포함)']) + 1] = True
    return m

def classify(png, table):
    """칸마다 16px 중 많은 색 → 표의 종류 (표에 없는 색 = 'floor')"""
    im = np.asarray(Image.open(os.path.join(V13, png)).convert('RGB'))
    out = np.empty((H7, W7), object)
    for z in range(H7):
        for x in range(W7):
            blk = im[100 + 4 * z:104 + 4 * z, 60 + 4 * x:64 + 4 * x].reshape(-1, 3)
            c = collections.Counter(table.get(tuple(int(v) for v in p), 'floor') for p in blk)
            k, n = c.most_common(1)[0]
            out[z, x] = k if (k != 'floor' and n >= 6) else ('floor' if c['floor'] >= 6 else k)
    return out

T12 = {(140, 140, 140): 'out', (92, 92, 102): 'closed', (46, 46, 46): 'wall', (51, 51, 51): 'wall'}
T2 = dict(T12); T2.update({(207, 207, 207): 'void', (184, 184, 184): 'void', (91, 184, 201): 'hole'})   # void = 통층(지붕만) · hole = 2층 바닥 구멍(아트리움 · 보이드)
TP = {(140, 140, 140): 'out', (94, 84, 72): 'solid', (58, 58, 58): 'wall', (46, 46, 46): 'wall', (51, 51, 51): 'wall'}

HEX = {'white_concrete': (207, 213, 214), 'light_gray_concrete': (125, 125, 115), 'gray_concrete': (54, 57, 61), 'black_concrete': (8, 10, 15),
       'blue_concrete': (44, 46, 143), 'light_blue_concrete': (36, 137, 199), 'cyan_concrete': (21, 119, 136), 'yellow_concrete': (240, 175, 21),
       'orange_concrete': (224, 97, 0), 'red_concrete': (142, 32, 32), 'pink_concrete': (213, 101, 142), 'green_concrete': (73, 91, 36),
       'lime_concrete': (94, 168, 24), 'brown_concrete': (96, 59, 31), 'white_terracotta': (209, 178, 161), 'light_gray_terracotta': (135, 106, 97),
       'pink_terracotta': (161, 78, 78), 'red_terracotta': (143, 61, 47), 'smooth_stone': (158, 158, 158), 'polished_andesite': (132, 134, 133),
       'stone': (125, 125, 125), 'light_blue_terracotta': (113, 108, 137), 'yellow_terracotta': (186, 133, 35)}
def hexblock(h):
    r, g, b = int(h[1:3], 16), int(h[3:5], 16), int(h[5:7], 16)
    return min(HEX, key=lambda k: (HEX[k][0] - r) ** 2 + (HEX[k][1] - g) ** 2 + (HEX[k][2] - b) ** 2)


FONT = {  # 5줄 블록 글자 (# = 블록) — 큰 벽 로고용
    'A': ['.##.', '#..#', '####', '#..#', '#..#'], 'E': ['####', '#...', '###.', '#...', '####'], 'G': ['.###', '#...', '#.##', '#..#', '.###'],
    'H': ['#..#', '#..#', '####', '#..#', '#..#'], 'I': ['#', '#', '#', '#', '#'], 'K': ['#..#', '#.#.', '##..', '#.#.', '#..#'],
    'L': ['#...', '#...', '#...', '#...', '####'], 'M': ['#...#', '##.##', '#.#.#', '#...#', '#...#'], 'N': ['#..#', '##.#', '#.##', '#..#', '#..#'],
    'O': ['.##.', '#..#', '#..#', '#..#', '.##.'], 'P': ['###.', '#..#', '###.', '#...', '#...'], 'R': ['###.', '#..#', '###.', '#.#.', '#..#'],
    'S': ['.###', '#...', '.##.', '...#', '###.'], 'T': ['###', '.#.', '.#.', '.#.', '.#.'], 'Y': ['#.#', '#.#', '.#.', '.#.', '.#.'], ' ': ['..', '..', '..', '..', '..']}
BIRD = ['.##..', '####.', '.####', '..##.', '.#.#.']                 # 고샨 '빨간 새 로고' (단순 도트)
WALL_TEXT = {'F031': 'GOSHAN HYPERMARKET', 'F036': 'OLI', 'F043': 'HYPERMARKET', 'F044': 'GOSHAN'}             # 벽 큰 글씨 (실제 브랜드명 — 사용자 결정)
LOGO_PROPS = {'F005': 'ic_logo_idea', 'F011': 'ic_logo_ultra', 'F019': 'ic_logo_oli'}   # 작은 로고 = 글씨 그린 판 오브젝트

def text_cells(txt):
    cols = []
    for ch in txt:
        g = FONT[ch]
        for c in range(len(g[0])): cols.append([g[r][c] == '#' for r in range(5)])
        cols.append([False] * 5)
    return cols[:-1]

def fill_holes(m):
    """2층(지붕) 외곽 — 바깥과 이어지지 않은 빈 칸(계단 · 보이드 구멍)은 안쪽으로 셈"""
    out = np.zeros_like(m); H, W = m.shape
    seen = np.zeros_like(m); st = [(z, x) for z in range(H) for x in (0, W - 1)] + [(z, x) for x in range(W) for z in (0, H - 1)]
    for z, x in st:
        if not m[z, x]: seen[z, x] = True
    st = [p for p in st if seen[p]]
    while st:
        z, x = st.pop()
        for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            zz, xx = z + dz, x + dx
            if 0 <= zz < H and 0 <= xx < W and not m[zz, xx] and not seen[zz, xx]: seen[zz, xx] = True; st.append((zz, xx))
    return ~seen

def boundary(m):
    p = np.pad(m, 1)
    nb = p[:-2, 1:-1] & p[2:, 1:-1] & p[1:-1, :-2] & p[1:-1, 2:]
    return m & ~nb

def real_wall_under(wall, obj):
    """물건 상자 안의 '벽' 칸 중, 같은 가로·세로 줄의 벽이 물건 밖으로 2칸 이상 이어지는 것만 진짜 벽 (물건 테두리 선은 제외)"""
    out = np.zeros_like(wall); H, W = wall.shape
    for z, x in zip(*np.nonzero(wall & obj)):
        for dz, dx in ((0, 1), (1, 0)):
            n = 0
            for sgn in (1, -1):
                zz, xx = z, x
                while 0 <= zz < H and 0 <= xx < W and wall[zz, xx]:
                    if not obj[zz, xx]: n += 1
                    zz += dz * sgn; xx += dx * sgn
            if n >= 2: out[z, x] = True; break
    return out

def park_link(L, FP, CP, OBJP, min_sz=120):
    import heapq
    from scipy import ndimage
    H, W = FP.shape
    rm = np.zeros((H, W), bool)
    for r in L:
        if r['구분'] == '방·구역(벽 포함)' and r['층'] == 'B1' and r['가로']:
            x0, z0, w, d = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
            if w * d >= H * W // 2: continue                                   # 주차장 전체 칸
            rm[max(z0 - 1, 0):z0 + d + 1, max(x0 - 1, 0):x0 + w + 1] = True
    ob = ndimage.binary_dilation(OBJP, iterations=1)
    ag = FP & ~rm & ~ob
    links = []
    for _ in range(60):
        free = ag & (CP == 'floor')
        lab, n = ndimage.label(free); sz = np.bincount(lab.ravel()); sz[0] = 0
        big = [i for i in range(1, n + 1) if sz[i] >= min_sz]
        if len(big) <= 1: break
        main = max(big, key=lambda i: sz[i]); oth = set(big) - {main}
        dist = np.full((H, W), 1 << 30); prev = {}; pq = []
        for z, x in zip(*np.nonzero(lab == main)): dist[z, x] = 0; pq.append((0, z, x))
        heapq.heapify(pq); hit = None
        while pq:
            d_, z, x = heapq.heappop(pq)
            if d_ > dist[z, x]: continue
            if lab[z, x] in oth: hit = (z, x); break
            for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                zz, xx = z + dz, x + dx
                if 0 <= zz < H and 0 <= xx < W and ag[zz, xx]:
                    nd = d_ + (0 if CP[zz, xx] == 'floor' else 1)
                    if nd < dist[zz, xx]: dist[zz, xx] = nd; prev[(zz, xx)] = (z, x); heapq.heappush(pq, (nd, zz, xx))
        if not hit: links.append(('연결 못 함', [int(sz[i]) for i in oth])); break
        path = [hit]
        while path[-1] in prev: path.append(prev[path[-1]])
        cut = 0
        for z, x in path:
            for dz in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    zz, xx = z + dz, x + dx
                    if 0 <= zz < H and 0 <= xx < W and ag[zz, xx] and CP[zz, xx] != 'floor': CP[zz, xx] = 'floor'; cut += 1
        links.append((int(min(p[1] for p in path)), int(min(p[0] for p in path)), cut))
    return links

def build(log=print):
    L = rows()
    F1, F2, FP = floor_mask('1층'), floor_mask('2층(지붕 외곽)'), floor_mask('주차장(지상)')
    F2f = fill_holes(F2)
    # 물건 자리(평면도에 테두리로 그려진 물건 상자)는 벽으로 읽지 않음 — 물건은 배치 단계가 놓음
    OBJT = {k: np.zeros((H7, W7), np.int16) for k in ('1층', '2층', '주차장(지상)')}   # 물건 윗면 y
    OBJ = {'1층': np.zeros((H7, W7), bool), '2층': np.zeros((H7, W7), bool), '주차장(지상)': np.zeros((H7, W7), bool)}
    for r in L:
        if r['구분'] != '몰 내부' or r['층'] not in OBJ or not r['가로']: continue
        if r['이름'].startswith(('계단', '에스컬레이터')) or r['이름'].endswith('유리 난간'): continue
        x0, z0, w, d = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
        OBJ[r['층']][max(z0, 0):z0 + d, max(x0, 0):x0 + w] = True
        top = int(r['y'] or 0) + int(r['높이'] or 1)
        OBJT[r['층']][max(z0, 0):z0 + d, max(x0, 0):x0 + w] = np.maximum(OBJT[r['층']][max(z0, 0):z0 + d, max(x0, 0):x0 + w], top)
    C1 = classify('01_1층_평면도.png', T12); C2 = classify('02_2층_평면도.png', T2); CP = classify('03_주차장_지상.png', TP)
    WALL_OVER = {}                                                        # 벽선 위에 걸친 물건 → 물건 위쪽만 벽
    for C, k in ((C1, '1층'), (C2, '2층'), (CP, '주차장(지상)')):
        WALL_OVER[k] = real_wall_under(C == 'wall', OBJ[k])
        C[OBJ[k] & np.isin(C, ['wall', 'closed'])] = 'floor'
    # 12/15 사용자 결정: 지하 주차장은 실제 타르코프처럼 한 공간 — 물건(표 칸 + 둘레 1칸)으로 끊긴 구역끼리 벽을 3칸 폭으로 터서 이음 (방 칸은 건드리지 않음)
    PARK_LINKS = park_link(L, FP, CP, OBJ['주차장(지상)'])
    band = F1 & ~F2f                                                      # 1층 외곽 > 2층 외곽 띠 = 지붕 없는 바깥 포장면 (00_필독 23줄)
    C1[band & np.isin(C1, ['wall', 'closed'])] = 'floor'
    V = np.zeros((NY, H7, W7), np.int16)                                    # [y, z, x] v7
    CON, SMS, RF, PAR = B('gray_concrete'), B('smooth_stone'), B('gray_concrete'), B('black_concrete')
    CLOSEDB, WALLB = B('light_gray_concrete'), B('gray_concrete')
    foot = F1 | F2f | FP
    stats = collections.Counter()
    def col(z, x, y0, y1, b):
        V[yi(y0):yi(y1) + 1, z, x] = b
    up2 = np.zeros((H7, W7), bool)                                          # 1층 위에 2층 바닥판(y9)이 있는 칸
    for z in range(H7):
        for x in range(W7):
            if not foot[z, x]: continue
            col(z, x, -16, -2, B('stone')); col(z, x, -1, -1, SMS)          # 기초 · 바닥 (바깥 땅 높이)
            # 주차장 y0..2 · 1층 바닥판 y3
            if FP[z, x]:
                k = CP[z, x]
                if k in ('wall', 'solid'): col(z, x, 0, 2, CON); stats['주차장 벽 · 기둥'] += 1
                else: stats['주차장 바닥'] += 1
                col(z, x, 3, 3, SMS)
            elif F1[z, x] or F2f[z, x]:
                col(z, x, 0, 3, CON)                                         # 1층 아래 주차장 아닌 곳 = 막힌 콘크리트 기초
            else:
                col(z, x, 3, 3, SMS)
            if FP[z, x] and WALL_OVER['주차장(지상)'][z, x] and OBJT['주차장(지상)'][z, x] <= 2: col(z, x, OBJT['주차장(지상)'][z, x], 2, CON)
            # 2층 바닥판 여부
            if F2f[z, x] and C2[z, x] in ('floor', 'closed', 'wall') and F2[z, x]:
                up2[z, x] = True
            # 1층
            if F1[z, x]:
                top = 19 if (C2[z, x] == 'void' or not F2f[z, x]) else 8     # 통층(빗금) 구역만 지붕까지 · 아트리움 · 계단 구멍 아래는 1층 높이까지
                if C1[z, x] in ('closed', 'wall'): col(z, x, 4, top, CLOSEDB if C1[z, x] == 'closed' else WALLB); stats['1층 벽 · 닫힌 칸'] += 1
                else:
                    stats['1층 바닥'] += 1
                    if WALL_OVER['1층'][z, x] and not band[z, x] and OBJT['1층'][z, x] <= top: col(z, x, OBJT['1층'][z, x], top, WALLB); stats['물건 위 벽'] += 1
            elif F2f[z, x]:
                col(z, x, 4, 8, CON)                                         # 2층 외곽 안 · 1층 바닥 없음 → 막음
            # 2층
            if F2f[z, x]:
                if up2[z, x]:
                    col(z, x, 9, 9, SMS)
                    if C2[z, x] in ('closed', 'wall'): col(z, x, 10, 19, CLOSEDB if C2[z, x] == 'closed' else WALLB); stats['2층 벽 · 닫힌 칸'] += 1
                    else:
                        stats['2층 바닥'] += 1
                        if WALL_OVER['2층'][z, x] and OBJT['2층'][z, x] <= 19: col(z, x, OBJT['2층'][z, x], 19, WALLB); stats['물건 위 벽'] += 1
                col(z, x, 20, 20, RF)                                         # 지붕
    # 외벽: 2층(지붕) 외곽 둘레 = y0..20 + 파라펫 y21
    b2 = boundary(F2f)
    for z, x in zip(*np.nonzero(b2)): col(z, x, 0, WALL_TOP, WALLB); col(z, x, WALL_TOP + 1, WALL_TOP + 1, PAR)
    # 1층 외곽이 더 넓은 띠: 바깥 가장자리 y0..4
    b1 = boundary(F1) & ~F2f
    for z, x in zip(*np.nonzero(b1)): col(z, x, 0, 4, WALLB)          # 1층 높이 띠 가장자리 (12/16 지상 주차장으로 되돌림)
    # 주차장 외곽 둘레 (1층 · 2층 밖): y0..4
    bp = boundary(FP) & ~F1 & ~F2f
    for z, x in zip(*np.nonzero(bp)): col(z, x, 0, 4, WALLB)          # 지상 주차장 둘레 (12/16 되돌림)
    stats['외벽 칸'] = int(b2.sum()); stats['띠 가장자리 칸'] = int(b1.sum()); stats['주차장 둘레 칸'] = int(bp.sum())
    # 12/19 v13.10 사용자: "정문 3곳(유리 탑) 말고는 유리 입구 없음 · 튀어나온 입구 칸 빼면 건물 외관은 일직선으로 다 이어짐"
    #   → 서쪽 정면 = x WEST_PLANE 한 줄 (z WEST_Z0..WEST_Z1). 그보다 바깥으로 나온 1층 띠·주차장 칸은 걷어 인도로, 안쪽으로 들어간 곳(IDEA · OLI x37)은 외벽을 앞으로 채워 맞춤
    west_fill = 0; west_cut = 0
    for z in range(WEST_Z0, WEST_Z1 + 1):
        xs_ = np.nonzero(b2[z])[0]
        if not len(xs_): continue
        wx0 = int(xs_.min())
        for x in range(0, WEST_PLANE):                                        # 바깥으로 나온 칸 걷음
            if foot[z, x]:
                col(z, x, 0, NY + Y0 - 1, AIR); col(z, x, -1, -1, SMS); west_cut += 1
        if wx0 < WEST_PLANE:                                                  # 나온 곳 = 걷은 뒤 정면 줄에 외벽
            col(z, WEST_PLANE, 0, WALL_TOP, WALLB); col(z, WEST_PLANE, WALL_TOP + 1, WALL_TOP + 1, PAR)
        for x in range(WEST_PLANE, wx0):                                      # 들어간 곳 = 외벽 채움 (정면 판 + 뒤 채움)
            col(z, x, -16, -2, B('stone')); col(z, x, -1, -1, SMS)
            col(z, x, 0, WALL_TOP, WALLB); col(z, x, WALL_TOP + 1, WALL_TOP + 1, PAR); west_fill += 1
    stats['정면 일직선 채움 · 걷음'] = (west_fill, west_cut)

    # 외관 F (외벽 바깥 면 색 · 유리 탑 · 로고 · 현수막)
    face_cells = {'서쪽 면': {}, '동쪽 면': {}, '북쪽 면': {}, '남쪽 면': {}}
    for z in range(H7):
        xs = np.nonzero(b2[z])[0]
        if len(xs): face_cells['서쪽 면'][z] = int(xs.min()); face_cells['동쪽 면'][z] = int(xs.max())
    for x in range(W7):
        zs = np.nonzero(b2[:, x])[0]
        if len(zs): face_cells['북쪽 면'][x] = int(zs.min()); face_cells['남쪽 면'][x] = int(zs.max())
    for z in range(WEST_Z0, WEST_Z1 + 1):
        if z in face_cells['서쪽 면']: face_cells['서쪽 면'][z] = WEST_PLANE      # 12/19 v13.10: 서쪽 정면 일직선
    out_dir = {'서쪽 면': (-1, 0), '동쪽 면': (1, 0), '북쪽 면': (0, -1), '남쪽 면': (0, 1)}
    facade_done = []; towers = {}; tower_cells = set(); logo_cells = {}
    for r in L:
        if r['구분'] != '외관': continue
        face = r['구역']; a, b = int(r['x']), int(r['z']); y0 = int(r['y'] or 0); h = int(r['높이'] or 0)
        m = re.search(r'#([0-9A-Fa-f]{6})', r['방향']); colr = hexblock('#' + m.group(1)) if m else 'light_gray_concrete'
        nm = r['이름']; dx, dz = out_dir[face]
        if r['ID'] in WALL_TEXT: facade_done.append((r['ID'], 0)); continue      # 12/19: 큰 글씨 줄은 아래 글씨 단계에서만 (바탕 = 그 자리 외벽 그대로 · 띠로 칠하지 않음)
        proj = 3 if '3칸' in nm else (2 if '2칸' in nm or '튀어나옴' in nm else 0)
        glass = '유리' in nm and ('탑' in nm or '벽' in nm or '커튼' in nm)
        n = 0
        for t in range(a, b):
            if face in ('서쪽 면', '동쪽 면'):
                if t not in face_cells[face]: continue
                wx, wz = face_cells[face][t], t
            else:
                if t not in face_cells[face]: continue
                wx, wz = t, face_cells[face][t]
            if proj:                                                     # 12/19 v13.9 실게임 유리 탑: 8각(모서리 깎음) · 2단(아래 넓은 유리 → 위 좁은 유리) · 단마다 철제 차양 · 흰 틀
                T1 = min(y0 + h - 1, 22)                                     # 아래 단 꼭대기 (몰 로컬)
                def foot_at(tt, top):                                        # 이 t 줄에서 튀어나오는 깊이 (위 단은 양끝 2칸 들이고 1칸 얕게)
                    if top:
                        if tt < a + 2 or tt > b - 3: return 0
                        d_ = proj - 1
                        return d_ - 1 if tt in (a + 2, b - 3) else d_
                    return proj - 1 if tt in (a, b - 1) else proj
                for yy in range(y0, y0 + h):
                    if yy < 0: continue
                    top = yy > T1
                    dep = foot_at(t, top)
                    for k in range(1, proj + 1):
                        cx, cz = wx + dx * k, wz + dz * k
                        if not (0 <= cx < W7 and 0 <= cz < H7): continue
                        if k > dep: continue
                        nb = lambda tt, kk: 1 <= kk <= foot_at(tt, top)
                        edge = not (nb(t - 1, k) and nb(t + 1, k) and nb(t, k + 1))
                        if not edge: V[yi(yy), cz, cx] = AIR; continue
                        corner = not nb(t - 1, k) or not nb(t + 1, k)
                        frame = corner or (t - a) % 4 == 0 or yy % 6 == 0
                        V[yi(yy), cz, cx] = B('white_concrete') if frame else B('glass')
                        tower_cells.add((cz, cx))
                for k in range(0, proj + 2):                                  # 차양: 아래 단 꼭대기(T1+1) · 맨 위(y0+h) — 단 밖으로 1칸 더
                    cx, cz = wx + dx * k, wz + dz * k
                    if not (0 <= cx < W7 and 0 <= cz < H7): continue
                    for top, yc in ((False, T1 + 1), (True, y0 + h)):
                        dep = foot_at(t, top); dep2 = max(dep, foot_at(t - 1, top), foot_at(t + 1, top))
                        if dep2 == 0: continue
                        if k <= dep2 + 1 and (k >= 1 or yc > WALL_TOP):
                            V[yi(yc), cz, cx] = B('polished_blackstone_slab[type=bottom]') if k > dep else B('polished_blackstone')
                    if y0 == 0 and 1 <= k <= foot_at(t, False): V[yi(-1), cz, cx] = SMS
                towers[(face, t)] = (wx + dx * proj, wz + dz * proj)
            elif r['ID'] in LOGO_PROPS:                                   # 작은 로고: 글씨 그린 판 오브젝트 (사이트 단계에서 놓음) · 자리만 기록
                if (face, t) in towers: cx, cz = towers[(face, t)]
                else: cx, cz = wx + dx, wz + dz                                # 벽 위쪽 로고 = 벽 바로 바깥 칸
                logo_cells.setdefault(r['ID'], []).append((cx, cz))
            elif glass:
                for y in range(max(y0, 0), y0 + h): V[yi(y), wz, wx] = B('glass')
            elif '현수막' in nm or '광고판' in nm:                       # 12/19 v13.9: 광고판 = 검은 테두리 · 위 색 띠 · 아래 흰 바탕 글줄 (실게임 사진처럼 무늬 없는 판 대신)
                for y in range(max(y0, 0), y0 + h):
                    if y > WALL_TOP: continue
                    if t in (a, b - 1) or y in (y0, y0 + h - 1): blk = 'black_concrete'
                    elif y >= y0 + (h * 6) // 10: blk = colr
                    elif y % 2 == 0 and (t - a) % 4 != 0 and a + 1 < t < b - 2: blk = 'gray_concrete'
                    else: blk = 'white_concrete'
                    V[yi(y), wz, wx] = B(blk)
            else:
                for y in range(max(y0, 0), y0 + h):
                    if y > WALL_TOP: continue
                    rib = (t % 3 == 0) and '패널' in nm
                    blk = colr
                    if rib: blk = {'yellow_concrete': 'yellow_terracotta', 'blue_concrete': 'light_blue_terracotta', 'light_gray_concrete': 'white_terracotta',
                                  'gray_concrete': 'light_gray_terracotta', 'red_concrete': 'red_terracotta', 'pink_concrete': 'pink_terracotta'}.get(colr, colr)
                    V[yi(y), wz, wx] = B('gray_concrete' if (y == 0 and '패널' in nm) else blk)
            n += 1
        facade_done.append((r['ID'], n))
    # 벽 큰 글씨 (F031 고샨 · F036 OLI): 판(F줄 칸) 가운데에 5줄 블록 글자 · 글자색 = F줄 색 · 바탕 = 그 자리 외벽 그대로
    for r in L:
        if r['ID'] not in WALL_TEXT: continue
        face = r['구역']; a, b = int(r['x']), int(r['z']); y0 = int(r['y']); h = int(r['높이'])
        m = re.search(r'#([0-9A-Fa-f]{6})', r['방향']); colr = B(hexblock('#' + m.group(1)))
        cols = text_cells(WALL_TEXT[r['ID']])
        if r['ID'] == 'F031': cols = [[BIRD[rr][c] == '#' for rr in range(5)] for c in range(5)] + [[False] * 5] * 2 + cols
        n = len(cols); start = a + max(0, (b - a - n) // 2); ytop = y0 + h - 1 - max(0, (h - 5) // 2)
        rev = face in ('동쪽 면', '북쪽 면')                                 # 바깥에서 볼 때 왼→오른 순서
        for i, col_ in enumerate(cols):
            t = (b - 1 - (i + (start - a))) if rev else start + i
            if face in ('서쪽 면', '동쪽 면'):
                if t not in face_cells[face]: continue
                wx, wz = face_cells[face][t], t
            else:
                if t not in face_cells[face]: continue
                wx, wz = t, face_cells[face][t]
            for rr in range(5):
                if col_[rr]:
                    bird = r['ID'] == 'F031' and i < 5
                    V[yi(ytop - rr), wz, wx] = B('red_concrete') if bird else colr
    # 문 D (벽을 끊은 자리) — 층 바닥 높이에서
    door_done = []
    for r in L:
        if r['구분'] != '문·셔터': continue
        fy = {'1F': 4, '2F': 10, 'B1': 0}.get(r['층'], 4)
        x0, z0, w, d = (int(r[k]) for k in ('x', 'z', '가로', '세로'))
        kind = r['이름']
        for z in range(z0, z0 + d):
            for x in range(x0, x0 + w):
                if not (0 <= x < W7 and 0 <= z < H7): continue
                if kind == 'open': col(z, x, fy, fy + 3, AIR)
                elif kind == 'glass': col(z, x, fy, fy + 1, AIR); col(z, x, fy + 2, fy + 3, B('glass_pane'))
                elif kind == 'shutter': col(z, x, fy, fy + 2, AIR); col(z, x, fy + 3, fy + 3, B('encroach:rolled_shutter_steel'))   # 12/14 사진 기준: 셔터 말아 올림 (입구 3칸 열림 · 위 1칸 셔터)
                elif kind == 'door': col(z, x, fy, fy + 1, AIR)
                elif kind == 'barricade': col(z, x, fy, fy + 2, B('smooth_stone'))
                else: col(z, x, fy, fy + 1, AIR)
        door_done.append(r['ID'])
    # 계단 · 에스컬레이터 구멍 (몸체 = 아래층 줄 · 위층 = 바닥 개구부) + 개구부 둘레 유리 난간
    stair_done = []
    for r in L:
        if r['구분'] != '몰 내부' or not r['이름'].startswith(('계단', '에스컬레이터')) or r['이름'].endswith('유리 난간') or (r['높이'] or '0') == '0': continue
        x0, z0, w, d = (int(r[k]) for k in ('x', 'z', '가로', '세로'))
        down = '주차장' in r['이름']
        for z in range(z0, z0 + d):
            for x in range(x0, x0 + w):
                if down: col(z, x, 0, 3, AIR)                                      # 1층 바닥(y3) 뚫고 주차장까지
                else: col(z, x, 4, 9, AIR)                                        # 1층 → 2층 바닥(y9) 뚫음
        ry = 4 if down else 10
        # 난간: 구멍 둘레 중 나가는 쪽 끝만 비움 (계단 = 서쪽 끝 · 오르는 에스컬레이터 = 앞쪽 끝 · 내려가는 것 = 뒤쪽 끝)
        face = {'북': 'N', '동': 'E', '남': 'S', '서': 'W'}.get(r['방향'][:1], 'N')
        if r['이름'].startswith('계단'): exit_ = 'W'
        elif down: exit_ = face                                          # 12/16: 1층↔주차장도 6칸 에스컬레이터(앞으로 오름) — 위 끝 = 앞쪽
        else: exit_ = face
        ring = {'N': [(xx, z0 - 1) for xx in range(x0, x0 + w)], 'S': [(xx, z0 + d) for xx in range(x0, x0 + w)],
                'W': [(x0 - 1, zz) for zz in range(z0, z0 + d)], 'E': [(x0 + w, zz) for zz in range(z0, z0 + d)]}
        for side, cells in ring.items():
            if side == exit_: continue
            for cx, cz in cells:
                if 0 <= cx < W7 and 0 <= cz < H7 and V[yi(ry), cz, cx] == AIR and V[yi(ry - 1), cz, cx] != AIR: V[yi(ry), cz, cx] = B('glass_pane')
        stair_done.append(r['ID'])
    # 2층 보이드 유리 난간 (M '… 유리 난간' 줄 4개): 칸 범위(+1) 안에서 2층 바닥판이 있는 칸 중 옆이 구멍인 칸 → y10 유리판
    rail_done = []
    for r in L:
        if r['구분'] != '몰 내부' or not r['이름'].endswith('유리 난간'): continue
        x0, z0, w, d = (int(r[k]) for k in ('x', 'z', '가로', '세로')); n = 0
        for z in range(z0 - 1, z0 + d + 1):
            for x in range(x0 - 1, x0 + w + 1):
                if not (0 < x < W7 - 1 and 0 < z < H7 - 1) or V[yi(9), z, x] == AIR or V[yi(10), z, x] != AIR: continue
                if any(V[yi(9), z + dz, x + dx] == AIR and V[yi(10), z + dz, x + dx] == AIR and F2f[z + dz, x + dx] for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    V[yi(10), z, x] = B('glass_pane'); n += 1
        rail_done.append((r['ID'], n))
    # 실내 어린이 놀이터 구역 (바닥 표시만): 1층 바닥판 y3 에 색 칸
    floor_mark = []
    for r in L:
        if r['구분'] == '몰 내부' and r['이름'].startswith('실내 어린이 놀이터'):
            x0, z0, w, d = (int(r[k]) for k in ('x', 'z', '가로', '세로'))
            for z in range(z0, z0 + d):
                for x in range(x0, x0 + w):
                    if V[yi(4), z, x] == AIR: V[yi(3), z, x] = B(('yellow_concrete', 'light_blue_concrete', 'red_concrete', 'lime_concrete')[((x - x0) // 2 + (z - z0) // 2) % 4])
            floor_mark.append(r['ID'])
    # 천장 조명 (전력 레버로 켜짐 · 8칸 격자) — 주차장 y2 · 1층 갤러리 y8 · 통층 · 2층 y19
    LAMP = B('encroach:ic_ceiling_light'); nl = 0
    for z in range(4, H7, 8):
        for x in range(4, W7, 8):
            for y, ok in ((2, FP[z, x]), (8, F1[z, x] and up2[z, x]), (19, F2f[z, x])):
                if not ok: continue
                if V[yi(y), z, x] == AIR and V[yi(y + 1), z, x] not in (AIR, B('glass'), B('glass_pane')) and V[yi(y - 1), z, x] == AIR:
                    V[yi(y), z, x] = LAMP; nl += 1
    stats['조명'] = nl
    # 12/16: 주차장 층 높이 늘림 — 몰 로컬 y1 층(주차장 가운데 칸)을 STRETCH번 더 끼워 넣음 → 주차장 바닥 y0 · 1층 바닥판 y5 · 1층 걷는 높이 y6 · 2층 y12 · 지붕 y22
    # 12/19 v14 (사용자: 주차장 6칸 · 1층 낮춤 · 2층도 맞춤): 층 높이 다시 맞춤 = 몰 로컬 층을 골라 월드 층으로 (LAYERS)
    Vs = np.zeros_like(V)
    for wyv in range(Y0, Y0 + NY):
        ly = LOCAL_OF(wyv)
        if ly is not None and Y0 <= ly < Y0 + NY: Vs[yi(wyv)] = V[yi(ly)]
    V = Vs
    log('v13 뼈대', dict(stats), '외관', len(facade_done), '문', len(door_done), '계단 구멍', len(stair_done), '난간', len(rail_done))
    # v6 배열로 (V6[y, z6, x6] = V7[y, x6, 224 − z6])
    V6 = np.zeros((NY, 226, 360), np.int16)
    for z6 in range(225):
        V6[:, z6, :H7] = V[:, :, 224 - z6]
    for cz, cx in tower_cells: foot[cz, cx] = True                          # 유리 탑 바닥도 건물 칸
    foot6 = np.zeros((226, 360), bool)
    for z6 in range(225): foot6[z6, :H7] = foot[:, 224 - z6]
    np.savez_compressed(os.path.join(HERE, 'baked', 'shell.npz'), V=V6, pal=np.array(PAL))
    info = dict(park_links=PARK_LINKS, logos=logo_cells, facade=facade_done, doors=door_done, stairs=stair_done, rails=rail_done, mark=floor_mark, F1=F1, F2=F2, F2f=F2f, FP=FP, C1=C1, C2=C2, CP=CP, V7=V)
    return V6, foot6, info

if __name__ == '__main__':
    build()

"""인터체인지 평면도 3장 → 칸 분류 지도 (12/13 · 구조물 단계 B-2).
도면: 1칸 = 4px, 원점 (60, 102) — 칸마다 4×4 픽셀 다수결로 색을 정함 (글씨 · 격자선이 벽으로 읽히지 않게).
분류: OUT(바깥) · WALL(벽) · CLOSED(닫힌 매장/지하 흙덩이) · FLOOR(바닥, 구역 색) · GDOOR(유리문) · SHUT(셔터) · DOOR(일반 문) · VOID(2층 보이드/통층) · UNK(글씨 · 아이콘 · 오브젝트 → 이웃으로 채움)"""
import os, numpy as np
from PIL import Image
from collections import Counter, deque

HERE = os.path.dirname(os.path.abspath(__file__)); PLAN = os.path.join(HERE, '도면_v6')
W, H = 360, 226
OUT, WALL, CLOSED, FLOOR, GDOOR, SHUT, DOOR, VOID, UNK = range(9)
NAMES = ['OUT', 'WALL', 'CLOSED', 'FLOOR', 'GDOOR', 'SHUT', 'DOOR', 'VOID', 'UNK']

def near(c, ref, t=10): return all(abs(c[i] - ref[i]) <= t for i in range(3))

def classify_pixel(c, floor):
    if c[0] > 250 and c[1] > 250 and c[2] > 250: return OUT
    if max(c) < 75 and abs(c[0] - c[2]) < 12 and not (floor == 'b1' and near(c, (58, 58, 58), 6)): return WALL
    if floor == 'b1' and (near(c, (58, 58, 58), 6) or near(c, (17, 17, 17), 8)): return CLOSED
    if near(c, (92, 92, 102), 6): return CLOSED
    if near(c, (37, 180, 216), 25) or near(c, (71, 181, 214), 20): return GDOOR
    if near(c, (224, 123, 57), 14): return SHUT
    if near(c, (201, 166, 107), 10) and floor != 'b1': return DOOR
    if floor == '2f' and near(c, (207, 207, 207), 6): return VOID
    if near(c, (228, 225, 218), 4): return UNK                           # 격자선
    if min(c) > 175 and max(c) - min(c) < 85: return FLOOR               # 옅은 구역 색 (IDEA 노랑 255,243,184 포함)
    return UNK                                                            # 오브젝트 · 아이콘 · 글씨

def read(fname, floor):
    im = np.asarray(Image.open(os.path.join(PLAN, fname)).convert('RGB')).astype(int)
    cls = np.full((H, W), UNK, np.int8); col = np.zeros((H, W, 3), np.int16)
    for z in range(H):
        for x in range(W):
            px = im[102 + 4 * z:106 + 4 * z, 60 + 4 * x:64 + 4 * x].reshape(-1, 3)
            if px.shape[0] < 16: cls[z, x] = OUT; continue
            cnt = Counter(classify_pixel(tuple(p), floor) for p in px)
            k, n = cnt.most_common(1)[0]
            if k == UNK and len(cnt) > 1 and cnt.most_common(2)[1][1] >= 5: k = cnt.most_common(2)[1][0]
            cls[z, x] = k
            fl = [tuple(p) for p in px if classify_pixel(tuple(p), floor) == FLOOR]
            if fl: col[z, x] = Counter(fl).most_common(1)[0][0]
    return cls, col

def fix_out(cls):
    """바깥(OUT)은 도면 가장자리에서 이어진 흰 칸만 — 안쪽 흰 칸(글씨 바탕)은 UNK"""
    seen = np.zeros_like(cls, bool); q = deque()
    for x in range(W):
        for z in (0, H - 1): q.append((z, x))
    for z in range(H):
        for x in (0, W - 1): q.append((z, x))
    while q:
        z, x = q.popleft()
        if not (0 <= z < H and 0 <= x < W) or seen[z, x] or cls[z, x] != OUT: continue
        seen[z, x] = True
        q.extend(((z + 1, x), (z - 1, x), (z, x + 1), (z, x - 1)))
    cls[(cls == OUT) & ~seen] = UNK
    return cls

def fill_unknown(cls, col):
    """UNK 칸은 가까운 바닥/닫힘/보이드로 (벽 · 문으로는 채우지 않음)"""
    cls = cls.copy(); col = col.copy()
    for _ in range(40):
        unk = np.argwhere(cls == UNK)
        if len(unk) == 0: break
        new = []
        for z, x in unk:
            votes = Counter(); cs = []
            for dz, dx in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)):
                zz, xx = z + dz, x + dx
                if 0 <= zz < H and 0 <= xx < W and cls[zz, xx] in (FLOOR, CLOSED, VOID, OUT):
                    votes[cls[zz, xx]] += 1
                    if cls[zz, xx] == FLOOR: cs.append(tuple(col[zz, xx]))
            if votes:
                k = votes.most_common(1)[0][0]
                new.append((z, x, k, Counter(cs).most_common(1)[0][0] if cs else (0, 0, 0)))
        for z, x, k, c in new:
            cls[z, x] = k
            if k == FLOOR: col[z, x] = c
    cls[cls == UNK] = FLOOR
    return cls, col

def object_mask(floor_name):
    """배치표 오브젝트 자리 (그 칸은 벽이 아님 — 테두리가 진한 랙 그림이 벽으로 읽히지 않게)"""
    import csv
    m = np.zeros((H, W), bool)
    for r in csv.DictReader(open(os.path.join(PLAN, '오브젝트_전체좌표.csv'), encoding='utf-8-sig')):
        if r['층'] != floor_name: continue
        x, z, w, d = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
        if '난간' in r['오브젝트'] or '벽걸이' in r['오브젝트'] or '네온' in r['오브젝트'] or '메뉴판' in r['오브젝트']: continue   # 벽 · 보이드 가장자리에 붙는 것
        m[max(0, z):min(H, z + d), max(0, x):min(W, x + w)] = True
    return m

def drop_specks(cls, minsize=6):
    """작은 벽 덩어리(글씨 획)는 UNK 로 — 8방향 이음"""
    seen = np.zeros_like(cls, bool); cls = cls.copy()
    for z0, x0 in np.argwhere(cls == WALL):
        if seen[z0, x0]: continue
        comp = []; q = deque([(z0, x0)]); seen[z0, x0] = True
        while q:
            z, x = q.popleft(); comp.append((z, x))
            for dz in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    zz, xx = z + dz, x + dx
                    if 0 <= zz < H and 0 <= xx < W and not seen[zz, xx] and cls[zz, xx] in (WALL, GDOOR, SHUT, DOOR):
                        seen[zz, xx] = True; q.append((zz, xx))
        if len(comp) < minsize:
            for z, x in comp:
                if cls[z, x] == WALL: cls[z, x] = UNK
    return cls

def load_all(cache=True):
    cp = os.path.join(HERE, 'baked', 'plan_cache.npz')
    if cache and os.path.exists(cp):
        d = np.load(cp); return {k: (d[k + '_c'], d[k + '_col']) for k in ('f1', 'f2', 'b1')}
    out = {}
    for k, fn, fl in (('f1', '01_1층_평면도.png', '1f'), ('f2', '02_2층_평면도.png', '2f'), ('b1', '03_지하1층_주차장.png', 'b1')):
        c, col = read(fn, fl)
        c = fix_out(c)
        om = object_mask({'f1': '1층', 'f2': '2층', 'b1': '지하 1층'}[k])
        c[om & np.isin(c, (WALL, CLOSED))] = UNK                              # 오브젝트 그림(진한 테두리) → 이웃 바닥으로 · 유리 앞면 · 문은 그대로
        c, col = fill_unknown(c, col)
        c = drop_specks(c)                                                     # 글씨 획 → 바닥
        c, col = fill_unknown(c, col)
        out[k] = (c, col)
    os.makedirs(os.path.dirname(cp), exist_ok=True)
    np.savez_compressed(cp, **{k + '_c': v[0] for k, v in out.items()}, **{k + '_col': v[1] for k, v in out.items()})
    return out

COLORS = {OUT: (255, 255, 255), WALL: (20, 20, 20), CLOSED: (110, 110, 124), FLOOR: None, GDOOR: (30, 190, 230), SHUT: (240, 120, 40), DOOR: (190, 150, 90), VOID: (200, 120, 200), UNK: (255, 0, 0)}
def debug_image(cls, col, path):
    a = np.zeros((H, W, 3), np.uint8)
    for k, c in COLORS.items():
        if c: a[cls == k] = c
    a[cls == FLOOR] = col[cls == FLOOR]
    Image.fromarray(a).resize((W * 3, H * 3), Image.NEAREST).save(path)

if __name__ == '__main__':
    d = load_all(cache=False)
    for k, (c, col) in d.items():
        print(k, {NAMES[i]: int((c == i).sum()) for i in range(9)})
        debug_image(c, col, '/tmp/plan_%s.png' % k)

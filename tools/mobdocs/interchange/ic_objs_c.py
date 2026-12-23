"""인터체인지 오브젝트 51~79 (매장 가구). 벽걸이: 가로 1칸 = 동쪽 벽 · 앞 서쪽 / 세로 1칸 = 남쪽 벽 · 앞 북쪽."""
from ic_core import *
from ic_objs_a import products, boxes_stack, B
from ic_objs_b import lbl, dots

class Wall:
    """벽 따라 놓는 것: a = 벽을 따라 (0..L), c = 벽에서 나온 거리 (0 = 벽), y = 높이"""
    def __init__(s, m, front):                                       # front = 'west' (가로 1칸) / 'north' (세로 1칸)
        s.m, s.front = m, front
        m.views = ((-35, 26), (-145, 26)) if front == 'west' else ((-35, 26), (35, 26))   # 벽걸이: 앞만 두 각도로
    def box(s, name, a0, a1, y0, y1, c0, c1, mat):
        if s.front == 'west': s.m.box(name, (16 - c1, y0, a0), (16 - c0, y1, a1), mat)
        else: s.m.box(name, (a0, y0, 16 - c1), (a1, y1, 16 - c0), mat)
    @property
    def ff(s): return s.front                                     # 앞면 이름

def garments(cols=None):
    """걸린 옷 (앞에서 보면 옷 여러 벌이 겹친 줄)"""
    cols = cols or [C("2c3e50"), C("8e44ad"), C("c0392b"), C("ecf0f1"), C("16a085"), C("d35400"), C("7f8c8d"), C("f1c40f"), C("34495e")]
    def fn(w, h, face, R):
        a = np.zeros((h, w, 4), np.uint8)
        x = 0
        while x < w:
            pw = R.choice((2, 3, 3, 4)); c = R.choice(cols); L = h - R.randint(0, max(1, h // 3))
            for i in range(x, min(w, x + pw)):
                for j in range(L):
                    cc = shade(c, 0.8) if (i == x or j < 2) else c
                    if j == 0 and i == x + pw // 2: cc = (180, 180, 186)      # 옷걸이 고리
                    a[j, i] = cc + (255,)
            x += pw + (1 if R.random() < 0.2 else 0)
        return Image.fromarray(a, 'RGBA')
    return fn

def folded(cols=None):
    cols = cols or [C("2c3e50"), C("c0392b"), C("ecf0f1"), C("95a5a6"), C("2980b9"), C("27ae60")]
    def fn(w, h, face, R):
        a = np.zeros((h, w, 4), np.uint8)
        x = 0
        while x < w - 2:
            pw = R.randint(5, 8); y = h
            while y > 1:
                c = R.choice(cols); th = R.choice((1, 2))
                for j in range(max(0, y - th), y):
                    for i in range(x, min(w, x + pw)): a[j, i] = (shade(c, 0.85) if j == y - th else c) + (255,)
                y -= th
                if R.random() < 0.25: break
            x += pw + 1
        return Image.fromarray(a, 'RGBA')
    return fn

def meds():
    return products([C("ffffff"), C("e8f0f8"), C("2e86c1"), C("27ae60"), C("f39c12"), C("d6eaf8"), C("c0392b")], gap=0.12, tall=3)

WHITE = paint(C("ecece6"), 0.03); SLAT = deco(paint(C("d6d2c8"), 0.03), lambda im, w, h, f, R: [im.putpixel((x, y), (180, 176, 168, 255)) for x in range(w) for y in range(0, h, 3)])

# ---------------------------------------------------------------- 51 · 52. 벽면 행거 · 선반
def clothes_wall(key, title, L_blocks, front, seed):
    sz = (L_blocks, 1, 4) if front == 'north' else (1, L_blocks, 4)
    m = Model(key, title, sz, '슬랫월 뒷판 · 옷걸이 봉 2단(걸린 옷) · 접은 옷 선반 · 전신 거울 · 가격표', seed=seed)
    w = Wall(m, front); L = L_blocks * B; H = 4 * B
    w.box('panel', 0, L, 0, H, 0, 2, SLAT)
    w.box('plinth', 0, L, 0, 4, 0, 6, paint(C("3a3a3e")))
    w.box('crown', 0, L, H - 4, H, 0, 4, paint(C("2a2a2e")))
    seg = 48
    for i in range(int(L // seg) + 1):
        a0 = i * seg; a1 = min(L, a0 + seg - 2)
        if a1 - a0 < 10: continue
        kind = i % 3
        if kind in (0, 2):
            for y in (H - 12, 26):
                w.box('rod%d_%d' % (i, y), a0 + 2, a1 - 2, y, y + 1, 9, 10, metal((200, 200, 204)))
                w.box('brk%d_%d' % (i, y), a0 + 2, a0 + 3, y, y + 1, 2, 10, metal((200, 200, 204)))
                w.box('gar%d_%d' % (i, y), a0 + 3, a1 - 3, y - 18, y, 6, 12, per_face(garments(), up=flat((60, 60, 64))))
        else:
            for k, y in enumerate((8, 22, 36, 50)):
                w.box('sh%d_%d' % (i, k), a0, a1, y, y + 1, 2, 12, wood(C("c8b08a")))
                w.box('fold%d_%d' % (i, k), a0 + 1, a1 - 1, y + 1, y + 8, 3, 11, per_face(folded(), up=flat((120, 120, 130))))
    if L >= 96:
        w.box('mirror', L / 2 - 6, L / 2 + 6, 6, H - 8, 2, 2.6, glass((210, 225, 235), 200, frame=(40, 40, 44)))
    return m
def o51(): return clothes_wall('ic_wall_hanger_back', '벽면 행거 · 선반 (뒷벽)', 12, 'north', 151)
def o52(): return clothes_wall('ic_wall_hanger_side', '벽면 행거 · 선반 (옆벽)', 3, 'west', 152)

# ---------------------------------------------------------------- 53. 피팅룸
def o53():
    m = Model('ic_fitting_room', '피팅룸', (3, 2, 3), '칸막이 벽 · 앞(긴 변) 커튼(반쯤 걷힘) · 커튼 봉 · 거울 · 옷걸이 고리 · 작은 의자', seed=153)
    W, D, H = 3 * B, 2 * B, 3 * B                                       # v10: 앞(북) = 긴 변 (표 규칙)
    wall = paint(C("ece6da"), 0.03)
    m.box('wallW', (0, 0, 0), (2, H, D), wall); m.box('wallE', (W - 2, 0, 0), (W, H, D), wall); m.box('wallS', (0, 0, D - 2), (W, H, D), wall)
    m.box('rod', (0, H - 4, 1), (W, H - 3, 2), metal((200, 200, 204)))
    m.box('curtain', (2, 4, 1.5), (W * 0.55, H - 4, 2.5), deco(fabric(C("6a2a3a")), lambda im, w, h, f, R: [im.putpixel((x, y), (80, 34, 50, 255)) for x in range(0, w, 3) for y in range(h)]))
    m.box('mirror', (14, 6, D - 2.6), (W - 14, H - 8, D - 2), glass((210, 225, 235), 200, frame=(40, 40, 44)))
    m.box('stool', (W - 14, 0, 10), (W - 6, 7, 18), fabric(C("2a2a2e")))
    for x in (6, 40): m.box('hook%d' % x, (x, 30, D - 3), (x + 1, 32, D - 2), metal((200, 200, 204)))
    m.box('shirt', (5, 18, D - 4), (11, 31, D - 3), fabric(C("2e86c1")))
    m.box('lamp', (20, H - 2, 10), (28, H, 18), glow(C("fff4d0")))
    return m

# ---------------------------------------------------------------- 54 · 69. 아케이드 게임기 줄
def arcade_row(key, title, L_blocks, seed):
    m = Model(key, title, (1, L_blocks, 4), '게임기 %d대 · 빛나는 화면 · 위 간판 · 조이스틱 · 버튼 · 동전 투입구' % (L_blocks // 2), seed=seed)
    w = Wall(m, 'west'); H = 4 * B
    R = random.Random(seed)
    for i in range(L_blocks // 2):
        a0 = i * 32 + 1; a1 = a0 + 30
        col = R.choice([C("1e3a8a"), C("7a1e8a"), C("111111"), C("8a1e1e")])
        body = deco(paint(col, 0.05), lambda im, w, h, f, R: [im.putpixel((x, y), (240, 200, 40, 255)) for x in range(w) for y in range(h) if (x + y) % 9 == 0] if f in ('north', 'south') else None)
        w.box('base%d' % i, a0, a1, 0, 26, 2, 14, body)
        w.box('panel%d' % i, a0, a1, 26, 30, 2, 16, paint(shade(col, 0.7)))
        w.box('stick%d' % i, a0 + 8, a0 + 10, 30, 34, 11, 13, flat((220, 30, 30)))
        for k in range(3): w.box('btn%d_%d' % (i, k), a0 + 15 + k * 3, a0 + 17 + k * 3, 30, 30.8, 10 + k % 2, 12 + k % 2, glow(R.choice([C("30c0ff"), C("ffe030"), C("40ff60")])))
        w.box('upper%d' % i, a0, a1, 30, 56, 2, 8, body)
        scr_col = R.choice([C("40e0ff"), C("ff60c0"), C("80ff60")])
        w.box('scr%d' % i, a0 + 3, a1 - 3, 33, 52, 8, 8.5, deco(glow(scr_col), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 40, 255)) for x in range(w) for y in range(0, h, 2)]))
        w.box('marq%d' % i, a0, a1, 56, 62, 2, 10, glow(R.choice([C("ffb030"), C("ff4060"), C("60a0ff")])))
        w.box('coin%d' % i, a0 + 12, a0 + 18, 14, 18, 14, 14.5, deco(flat((40, 40, 40)), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (220, 40, 40, 255)) for x in range(1, w - 1)]))
    return m
def o54(): return arcade_row('ic_arcade_back', '아케이드 게임기 줄 (뒷벽)', 8, 154)
def o69(): return arcade_row('ic_arcade_side', '아케이드 게임기 줄 (옆벽)', 4, 169)

# ---------------------------------------------------------------- 55. 원형 행거
def o55():
    m = Model('ic_round_rack', '원형 행거', (2, 3, 2), '크롬 둥근 봉(타원) · 둘레에 걸린 옷 · 가운데 기둥 · 받침 · 위 가격 팻말', seed=155)
    W, D = 32, 48; c = (16, 24)
    m.box('base', (6, 0, 12), (26, 1.5, 36), metal((90, 90, 96)))
    m.box('post', (15, 1.5, 23), (17, 22, 25), metal((200, 200, 204)))
    for a0, a1, b0, b1 in ((2, 30, 4, 6), (2, 30, 42, 44), (2, 4, 6, 42), (28, 30, 6, 42)):
        m.box('ring%d%d' % (a0, b0), (a0, 22, b0), (a1, 23, b1), metal((210, 210, 214)))
    m.box('garN', (3, 6, 1), (29, 22, 9), per_face(garments(), up=flat((60, 60, 64))))
    m.box('garS', (3, 6, 39), (29, 22, 47), per_face(garments(), up=flat((60, 60, 64))))
    m.box('garW', (0, 6, 9), (7, 22, 39), per_face(garments(), up=flat((60, 60, 64))))
    m.box('garE', (25, 6, 9), (32, 22, 39), per_face(garments(), up=flat((60, 60, 64))))
    m.box('tag', (14, 23, 23.5), (18, 30, 24.5), deco(flat((245, 236, 120)), lbl('-30%', (200, 30, 30), ('north', 'south'))))
    return m

# ---------------------------------------------------------------- 56 · 57 · 77. 유리문 진열장
def glass_cabinet(key, title, L_blocks, front, seed, kind='goods', note=''):
    sz = (L_blocks, 1, 4) if front == 'north' else (1, L_blocks, 4)
    m = Model(key, title, sz, note or '철 · 나무 틀 · 유리문(셰이더 투과) · 안쪽 선반 4단과 물건까지 모델링 · 아래 서랍장 · 위 조명', seed=seed)
    w = Wall(m, front); L = L_blocks * B; H = 4 * B
    R = random.Random(seed)
    frame = paint(C("2a2a2e"), 0.04) if kind != 'med' else paint(C("e8ecee"), 0.02)
    w.box('back', 0, L, 0, H, 0, 1.5, frame)
    w.box('base', 0, L, 0, 12, 1.5, 14, frame)
    w.box('top', 0, L, H - 4, H, 1.5, 14, frame)
    w.box('light', 1, L - 1, H - 4.6, H - 4, 3, 12, glow(C("fff6e0")))
    nd = max(1, int(L // 24))
    for i in range(nd + 1):
        a = min(L - 1.5, i * L / nd)
        w.box('mul%d' % i, a, a + 1.5, 12, H - 4, 1.5, 14, frame)
    for k, y in enumerate((12, 25, 38, 50)):
        w.box('shelf%d' % k, 0, L, y, y + 1, 1.5, 13, glass((200, 220, 225), 150))
        x = 2
        while x < L - 4:
            pw = R.uniform(4, 9)
            if R.random() < 0.8:
                if kind == 'med': mat, ph = meds(), R.uniform(4, 8)
                elif kind == 'gun': mat, ph = flat((40, 40, 44)), 2
                else: mat, ph = per_face(flat(R.choice([C("c0392b"), C("2e86c1"), C("f1c40f"), C("ecf0f1"), C("8e44ad"), C("2c3e50")])), up=flat((200, 200, 200))), R.uniform(3, 9)
                w.box('item%d_%d' % (k, int(x)), x, x + pw - 1, y + 1, y + 1 + ph, 4, R.uniform(8, 11), mat)
            x += pw
    for i in range(nd):                                                    # 유리문 (손잡이)
        a0 = i * L / nd + 1.5; a1 = (i + 1) * L / nd
        w.box('door%d' % i, a0, a1, 12, H - 4, 14, 14.6, glass((190, 215, 225), 80))
        w.box('handle%d' % i, a1 - 4, a1 - 3, 28, 36, 14.6, 15.6, metal((200, 200, 204)))
    for i in range(nd):
        a0 = i * L / nd + 2; a1 = (i + 1) * L / nd - 1
        w.box('drawer%d' % i, a0, a1, 2, 10, 14, 14.5, deco(frame, lambda im, w, h, f, R: [im.putpixel((x, h // 2), (150, 150, 150, 255)) for x in range(w // 2 - 2, w // 2 + 2)] if f in ('north', 'west') else None))
    return m
def o56(): return glass_cabinet('ic_glass_cab_back', '벽면 진열장 · 유리문 (뒷벽)', 17, 'west', 156)
def o57(): return glass_cabinet('ic_glass_cab_side', '벽면 진열장 · 유리문 (옆벽)', 7, 'north', 157)
def o77(): return glass_cabinet('ic_med_cabinet', '의약품 캐비닛 · 유리문 (뒷벽)', 8, 'west', 177, 'med', '흰 틀 · 유리문(셰이더 투과) · 안쪽 약 상자 줄 · 아래 서랍 · 위 조명')

# ---------------------------------------------------------------- 58. 아일랜드 진열대 · 61. 진열 테이블 · 62. 장비 진열대 · 73. 일반의약품 진열대
def o58():
    m = Model('ic_island_display', '아일랜드 진열대', (2, 2, 2), '3단 계단식 진열(사방에서) · 상품 · 위 행사 팻말', seed=158)
    body = paint(C("e6e2d6"), 0.04)
    for k, (i, y0, y1) in enumerate(((1, 0, 8), (5, 8, 15), (9, 15, 22))):
        m.box('tier%d' % k, (i, y0, i), (32 - i, y1, 32 - i), body)
        m.box('edge%d' % k, (i - 0.3, y1 - 1, i - 0.3), (32 - i + 0.3, y1, 32 - i + 0.3), flat((200, 40, 40)))
        for side in range(4):
            if side == 0: f, t = (i + 1, y1, i), (32 - i - 1, y1 + 5, i + 3)
            elif side == 1: f, t = (i + 1, y1, 29 - i), (32 - i - 1, y1 + 5, 32 - i)
            elif side == 2: f, t = (i, y1, i + 3), (i + 3, y1 + 5, 29 - i)
            else: f, t = (29 - i, y1, i + 3), (32 - i, y1 + 5, 29 - i)
            if k < 2: m.box('pr%d_%d' % (k, side), f, t, products(gap=0.1))
    m.box('signpost', (15, 22, 15), (17, 30, 17), metal((200, 200, 204)))
    m.box('sign', (10, 30, 15.5), (22, 37, 16.5), deco(flat((250, 214, 40)), lbl('SALE', (200, 30, 30), ('north', 'south'))))
    return m

def o61():
    m = Model('ic_display_table', '진열 테이블', (2, 2, 2), '겹쳐 놓은 나무 테이블 두 개(높고 낮은) · 접어 쌓은 옷 · 신발 상자', seed=161)
    oak = wood(C("b8946a"))
    m.box('topA', (1, 14, 1), (31, 16, 20), oak)
    for x, z in ((2, 2), (28, 2), (2, 17), (28, 17)): m.box('legA%d%d' % (x, z), (x, 0, z), (x + 2, 14, z + 2), oak)
    m.box('topB', (4, 8, 18), (28, 10, 31), oak)
    for x, z in ((5, 19), (25, 19), (5, 28), (25, 28)): m.box('legB%d%d' % (x, z), (x, 0, z), (x + 2, 8, z + 2), oak)
    m.box('foldA', (3, 16, 3), (29, 21, 18), per_face(folded(), up=flat((110, 120, 140))))
    m.box('foldB', (6, 10, 20), (26, 13, 29), per_face(folded(), up=flat((150, 60, 60))))
    m.box('shoebox', (9, 0, 22), (17, 4, 30), cardboard(C("e8e2d6")))
    return m

def o62():
    m = Model('ic_gear_stand', '장비 진열대', (2, 2, 2), '검은 철 선반 3단 · 헬멧 · 배낭 · 탄입대 조끼(마네킹 몸통) · 가격표 — 상표 없음', seed=162)
    blk = paint(C("2a2a2e"), 0.05); od = C("4f5a3a"); tan = C("a89070")
    for x, z in ((1, 1), (29, 1), (1, 29), (29, 29)): m.box('post%d%d' % (x, z), (x, 0, z), (x + 2, 30, z + 2), blk)
    for y in (2, 13, 24): m.box('sh%d' % y, (1, y, 1), (31, y + 1, 31), blk)
    m.cyl_y('helmet', 9, 9, 14, 19, 5, paint(od, 0.05)); m.box('helmet_rail', (3.5, 15, 6), (4, 16.5, 12), flat((30, 30, 30)))
    m.box('pack', (16, 14, 4), (28, 24, 12), fabric(tan)); m.box('pack_pocket', (17, 15, 3), (27, 20, 4), fabric(shade(tan, 0.9)))
    m.box('pouches', (4, 3, 4), (28, 7, 12), deco(fabric(od), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 50, 30, 255)) for x in range(0, w, 6) for y in range(h)]))
    m.box('torso', (10, 25, 18), (22, 38, 26), flat((210, 200, 190)))
    m.box('vest', (9.5, 27, 17.5), (22.5, 36, 26.5), deco(fabric(od), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 50, 30, 255)) for x in range(w) for y in range(0, h, 3)]))
    m.box('neck', (14.5, 38, 20.5), (17.5, 40, 23.5), flat((210, 200, 190)))
    m.box('tag', (2, 9, 0.6), (8, 12, 1), deco(flat((245, 236, 120)), lbl('$', (30, 30, 30))))
    return m

def o73():
    m = Model('ic_otc_stand', '일반의약품 진열대', (2, 2, 2), '흰 양면 진열대 4단 · 약 상자 · 위 안내 띠(초록 · 십자 없음) · 가격표', seed=173)
    wh = paint(C("f0f2f2"), 0.02)
    m.box('base', (1, 0, 2), (31, 3, 30), wh); m.box('back', (1, 3, 15), (31, 30, 17), wh)
    for side, (zf, zb) in (('N', (2, 15)), ('S', (17, 30))):
        for k, y in enumerate((3, 10, 17, 24)):
            m.box('sh%s%d' % (side, k), (2, y, zf), (30, y + 1, zb), wh)
            m.box('md%s%d' % (side, k), (2.5, y + 1, zf + 1), (29.5, y + 6, zb - 1), meds())
            m.box('tag%s%d' % (side, k), (2, y - 1, zf if side == 'N' else zb - 0.5), (30, y + 1, zf + 0.5 if side == 'N' else zb), flat((250, 250, 245)))
    m.box('header', (1, 30, 14), (31, 34, 18), deco(flat((40, 160, 90)), lbl('약 MEDS', (255, 255, 255), ('north', 'south'))))
    return m

# ---------------------------------------------------------------- 59 · 60 · 71 · 72. 벽면 선반 (상품 · 약품)
def wall_shelf(key, title, L_blocks, front, seed, kind='goods'):
    sz = (L_blocks, 1, 4) if front == 'north' else (1, L_blocks, 4)
    m = Model(key, title, sz, ('흰 금속 선반 5단 · 약 상자 줄 · 가격표 띠 · 위 안내판' if kind == 'med' else '금속 곤돌라 벽 선반 5단 · 상품 줄 · 가격표 띠 · 털린 빈 칸 · 위 띠 간판'), seed=seed)
    w = Wall(m, front); L = L_blocks * B; H = 4 * B
    R = random.Random(seed)
    body = paint(C("f0f2f2") if kind == 'med' else C("d9dcd6"), 0.03)
    w.box('back', 0, L, 0, H - 6, 0, 2, deco(body, lambda im, w_, h, f, R: [im.putpixel((x, y), (180, 182, 180, 255)) for x in range(1, w_, 3) for y in range(1, h, 3)] if f == w.ff else None))
    w.box('base', 0, L, 0, 5, 2, 13, body)
    for i in range(int(L // 32) + 1):
        a = min(L - 2, i * 32); w.box('upr%d' % i, a, a + 2, 0, H - 6, 2, 4, metal((170, 172, 176)))
    for k, y in enumerate((5, 16, 27, 38, 48)):
        depth = 12 - k * 1.2
        w.box('sh%d' % k, 0, L, y, y + 1, 2, 2 + depth, body)
        w.box('tag%d' % k, 0, L, y - 1.5, y + 1, 1.5 + depth, 2 + depth, deco(flat((250, 250, 245) if kind == 'med' else (245, 236, 120)), lambda im, w_, h, f, R: [im.putpixel((x, 1), (200, 40, 30, 255)) for x in range(2, w_, 10)] if h > 1 else None))
        a = 1
        while a < L - 2:
            seg = R.uniform(14, 40)
            if R.random() > 0.2:
                w.box('pr%d_%d' % (k, int(a)), a, min(L - 1, a + seg), y + 1, y + 1 + R.uniform(5, 8), 3, 1 + depth, meds() if kind == 'med' else products(gap=0.08, tall=2))
            a += seg + R.uniform(0, 4)
    w.box('header', 0, L, H - 6, H, 0, 4, deco(flat((40, 150, 90) if kind == 'med' else (190, 40, 40)), lambda im, w_, h, f, R: [im.putpixel((x, y), (255, 255, 255, 255)) for x in range(4, w_ - 4, 8) for y in range(2, h - 2)] if f == w.ff else None))
    return m
def o59(): return wall_shelf('ic_wall_shelf_back', '상품 벽면 선반 (뒷벽)', 27, 'west', 159)
def o60(): return wall_shelf('ic_wall_shelf_side', '상품 벽면 선반 (옆벽)', 8, 'north', 160)
def o71(): return wall_shelf('ic_med_shelf_back', '약품 벽면 선반 (뒷벽)', 18, 'west', 171, 'med')
def o72(): return wall_shelf('ic_med_shelf_side', '약품 벽면 선반 (옆벽)', 5, 'north', 172, 'med')

# ---------------------------------------------------------------- 63. 총기 벽면 거치대
def gun_wall(key, title, n, seed):
    m = Model(key, title, (n, 1, 4), '타공판 뒷벽 · 총 걸이 고리 · 소총 · 권총 모양(이름 없는 일반 총) · 잠금 유리 덮개(셰이더 투과) · 아래 탄 상자 선반', seed=seed)
    w = Wall(m, 'north'); L = n * B; H = 4 * B
    R = random.Random(seed)
    w.box('peg', 0, L, 0, H, 0, 2, deco(paint(C("b8b4aa"), 0.02), lambda im, w_, h, f, R: [im.putpixel((x, y), (90, 88, 84, 255)) for x in range(1, w_, 3) for y in range(1, h, 3)] if f == 'north' else None))
    gun = flat((36, 36, 40)); furn = flat((70, 60, 48))
    for i in range(max(1, int((L - 30) // 26) + 1)):                      # 소총 (가로로 걸림)
        a0 = 6 + i * 26; y = 40 if i % 2 == 0 else 28
        w.box('rcv%d' % i, a0 + 4, a0 + 16, y, y + 3, 2.5, 4.5, gun)
        w.box('bbl%d' % i, a0 + 16, a0 + 24, y + 1, y + 2, 3, 4, gun)
        w.box('stk%d' % i, a0, a0 + 5, y - 1, y + 3, 2.5, 4.5, furn if i % 3 else gun)
        w.box('mag%d' % i, a0 + 9, a0 + 11, y - 4, y, 3, 4, gun)
        w.box('grip%d' % i, a0 + 6, a0 + 7.5, y - 3, y, 3, 4, gun)
        for dx in (6, 18): w.box('hook%d_%d' % (i, dx), a0 + dx, a0 + dx + 1, y - 1.5, y, 2, 5, metal((180, 180, 180)))
    for i in range(max(1, int((L - 14) // 23) + 1)):                      # 권총 (아래 줄)
        a0 = 8 + i * 23
        w.box('pslide%d' % i, a0, a0 + 9, 18, 20.5, 2.5, 4, gun); w.box('pgrip%d' % i, a0 + 1, a0 + 3.5, 14, 18, 2.5, 4, gun)
    w.box('cover', 0, L, 12, H - 2, 6, 6.6, glass((190, 215, 225), 70))
    w.box('cover_fr', 0, L, H - 2, H, 2, 7, paint(C("2a2a2e")))
    w.box('shelf', 0, L, 0, 12, 2, 12, paint(C("2a2a2e"), 0.04))
    for i in range(max(1, int((L - 12) // 20) + 1)):
        a0 = 4 + i * 20
        if R.random() < 0.7: w.box('ammo%d' % i, a0, a0 + 8, 12, 16, 3, 9, paint(R.choice([C("4a5a32"), C("6a3a2a"), C("2a3a5a")]), 0.08))
    w.box('lock', L / 2 - 2, L / 2 + 2, 30, 34, 6.6, 7.6, metal((200, 180, 90)))
    return m

def o63(): return gun_wall('ic_gun_wall', '총기 벽면 거치대 (뒷벽)', 15, 163)
def o63b(): return gun_wall('ic_gun_wall18', '총기 벽면 거치대 (뒷벽 · 18칸)', 18, 228)
def o63c(): return gun_wall('ic_gun_wall5', '총기 벽면 거치대 (옆벽 · 5칸)', 5, 229)

# ---------------------------------------------------------------- 64. 정면 유리창 (방탄 아님)
def o64():
    m = Model('ic_storefront_glass', '정면 유리창 (방탄 아님)', (3, 1, 4), '알루미늄 틀 · 큰 유리 2장(셰이더 투과 · 총탄 관통) · 아래 걸레받이 판 · 금 간 자국 · 영업시간 스티커', seed=164)
    w = Wall(m, 'north'); L = 3 * B; H = 4 * B
    al = metal((170, 174, 178), 6)
    w.box('sill', 0, L, 0, 6, 6, 10, paint(C("3a3a3e")))
    for a in (0, L / 2 - 1, L - 2): w.box('mull%d' % a, a, a + 2, 6, H, 6, 10, al)
    w.box('head', 0, L, H - 3, H, 6, 10, al); w.box('mid', 0, L, 6, 8, 6, 10, al)
    w.box('glassA', 2, L / 2 - 1, 8, H - 3, 7.6, 8.4, deco(glass((180, 210, 220), 85), lambda im, w_, h, f, R: [im.putpixel((min(w_ - 1, w_ // 3 + i), min(h - 1, h // 2 + (i * 7) % 9 - 4)), (240, 250, 255, 230)) for i in range(10)]))
    w.box('glassB', L / 2 + 1, L - 2, 8, H - 3, 7.6, 8.4, glass((180, 210, 220), 85))
    w.box('sticker', L / 2 + 4, L / 2 + 12, 30, 38, 8.4, 8.6, deco(flat((250, 250, 248)), lambda im, w_, h, f, R: [im.putpixel((x, y), (40, 40, 40, 255)) for x in range(1, w_ - 1) for y in range(1, h - 1, 2)]))
    return m

# ---------------------------------------------------------------- 65. 커피 바
def o65():
    m = Model('ic_coffee_bar', '커피 바 (에스프레소 머신 · 유리 쇼케이스)', (14, 2, 3), '긴 계산대 · 나무 앞판 · 에스프레소 머신 2 · 그라인더 · 유리 쇼케이스(안에 빵 · 케이크) · 컵 탑 · 메뉴 걸이 · 뒤 선반', seed=165)
    W, D, H = 14 * B, 2 * B, 3 * B
    R = random.Random(65)
    front = deco(wood(C("6a4a2e")), lambda im, w, h, f, R: [im.putpixel((x, y), (90, 64, 40, 255)) for x in range(0, w, 6) for y in range(h)] if f == 'north' else None)
    m.box('counter', (0, 0, 2), (W, 15, 16), front)
    m.box('top', (0, 15, 1), (W, 16.5, 17), concrete((40, 40, 42), 6))
    m.box('back', (0, 0, 22), (W, 14, 32), paint(C("2a2a2e"), 0.03))
    m.box('backtop', (0, 14, 22), (W, 15, 32), metal((190, 190, 194)))
    m.box('case', (8, 16.5, 2), (70, 30, 15), glass((200, 225, 230), 80))
    m.box('case_fr', (8, 30, 2), (70, 31, 15), metal((180, 180, 186)))
    for k in range(2):
        m.box('case_sh%d' % k, (9, 17 + k * 6.5, 3), (69, 17.6 + k * 6.5, 14), glass((210, 230, 235), 140))
        for j in range(7):
            col = R.choice([C("c8904a"), C("e8c8a0"), C("6a3a2a"), C("f0e0d0"), C("d0605a")])
            m.box('cake%d_%d' % (k, j), (11 + j * 8.4, 17.6 + k * 6.5, 6), (16 + j * 8.4, 20.5 + k * 6.5, 11), per_face(flat(col), up=flat(mix(col, (255, 255, 255), 0.3))))
    for i, x in enumerate((110, 150)):                                     # 에스프레소 머신
        m.box('esp%d' % i, (x, 16.5, 4), (x + 26, 30, 15), metal((196, 196, 200)))
        m.box('esp_top%d' % i, (x + 1, 30, 5), (x + 25, 32, 14), deco(metal((150, 150, 154)), lambda im, w, h, f, R: [im.putpixel((xx, yy), (240, 240, 240, 255)) for xx in range(1, w, 4) for yy in range(1, h, 4)] if f == 'up' else None))
        for g in range(2):
            m.box('grp%d_%d' % (i, g), (x + 5 + g * 12, 22, 2.5), (x + 9 + g * 12, 25, 4), metal((60, 60, 62)))
            m.box('cup%d_%d' % (i, g), (x + 5.5 + g * 12, 16.5, 2.5), (x + 8.5 + g * 12, 19.5, 5), flat((240, 240, 236)))
        m.box('gauge%d' % i, (x + 11, 26, 3.6), (x + 15, 29, 4), glow(C("e0e0ff")))
    m.box('grinder', (186, 16.5, 6), (194, 26, 13), paint(C("1e1e20"))); m.box('hopper', (187, 26, 7), (193, 33, 12), glass((120, 80, 50), 170))
    for k in range(4): m.box('cups%d' % k, (200 + k * 5, 16.5, 8), (204 + k * 5, 26 + k * 2, 12), flat((244, 244, 240)))
    m.box('menu_post', (96, 16.5, 30), (98, 46, 31), metal((40, 40, 40)))
    m.box('menu', (84, 36, 29), (124, 46, 30), deco(flat((24, 24, 26)), lambda im, w, h, f, R: [im.putpixel((x, y), (240, 240, 236, 255)) for x in range(3, w - 3) for y in range(2, h - 1, 2) if (x * 3 + y) % 5]))
    for k in range(8): m.box('jar%d' % k, (6 + k * 26, 14.6, 24), (12 + k * 26, 14.6 + 0.01 + 9, 30), glass((180, 120, 60), 180))
    return m

# ---------------------------------------------------------------- 66. 메뉴판 · 67. 주문 카운터 · 68. 퇴식대
def o66():
    m = Model('ic_menu_board', '메뉴판 (벽걸이)', (4, 1, 1), '검은 판 3장 · 음식 사진 자리 · 줄글 · 가격 · 위 조명 막대', seed=166)
    w = Wall(m, 'north'); L = 4 * B
    R = random.Random(66)
    for i in range(3):
        a0 = 1 + i * 21
        def pnl(im, w_, h, f, R):
            if f != 'north': return
            d = ImageDraw.Draw(im)
            d.rectangle((1, 1, w_ - 2, 5), fill=R.choice([(200, 120, 40), (180, 60, 40), (220, 180, 60)]) + (255,))
            for yy in range(7, h - 1, 2):
                for xx in range(1, w_ - 4):
                    if R.random() < 0.6: im.putpixel((xx, yy), (230, 230, 226, 255))
                im.putpixel((w_ - 3, yy), (250, 210, 60, 255))
        w.box('pnl%d' % i, a0, a0 + 20, 1, 15, 0, 2, deco(flat((22, 22, 24)), pnl))
    w.box('lightbar', 0, L, 15, 16, 2, 5, glow(C("fff4d0")))
    return m

def o67():
    m = Model('ic_order_counter', '주문 카운터 + 계산대', (6, 1, 2), '앞판(빨강 띠) · 상판 · 계산대 화면 2 · 쟁반 더미 · 빨대 · 냅킨 통 · 영수증 꽂이', seed=167)
    w = Wall(m, 'north'); L = 6 * B
    w.box('body', 0, L, 0, 15, 2, 14, deco(paint(C("ece6da"), 0.04), lambda im, w_, h, f, R: [im.putpixel((x, y), (200, 40, 40, 255)) for x in range(w_) for y in range(4, 7)] if f == 'north' else None))
    w.box('top', 0, L, 15, 16.5, 1, 16, concrete((180, 176, 168), 5))
    for i, a in enumerate((18, 58)):
        w.box('reg%d' % i, a, a + 10, 16.5, 19, 4, 10, flat((30, 30, 34)))
        w.box('scr%d' % i, a + 1, a + 9, 19, 26, 8, 9, deco(flat((30, 30, 34)), lambda im, w_, h, f, R: [im.putpixel((x, y), (80, 140, 200, 255)) for x in range(1, w_ - 1) for y in range(1, h - 1)] if f == 'north' else None))
    w.box('trays', 80, 92, 16.5, 22, 4, 13, deco(flat((150, 40, 40)), lambda im, w_, h, f, R: [im.putpixel((x, y), (110, 30, 30, 255)) for x in range(w_) for y in range(0, h, 1) if y % 2 == 0]))
    w.box('napkin', 4, 10, 16.5, 21, 6, 11, metal((190, 190, 194)))
    w.box('straw', 34, 37, 16.5, 23, 8, 11, glass((240, 240, 240), 150))
    return m

def o68():
    m = Model('ic_tray_return', '쓰레기통 · 퇴식대', (1, 1, 1), '나무 장 · 투입구 덮개 · 위 쟁반 놓는 판 · 쟁반 2장 · 컵', seed=168)
    m.box('cab', (1, 0, 2), (15, 13, 15), wood(C("8a6a44")))
    m.box('flap', (3, 6, 1.6), (13, 11, 2), deco(metal((180, 180, 184)), lbl('↓', (40, 40, 40))))
    m.box('top', (0.5, 13, 1.5), (15.5, 14, 15.5), concrete((60, 60, 62)))
    m.box('tray1', (2, 14, 3), (14, 14.6, 13), flat((150, 40, 40))); m.box('tray2', (2.5, 14.6, 3.5), (13.5, 15.2, 12.5), flat((150, 40, 40)))
    m.box('cup', (9, 15.2, 6), (11, 16, 8), flat((240, 240, 236)))
    return m

# ---------------------------------------------------------------- 70. 인형뽑기 (에어하키 자리 겸)
def o70():
    m = Model('ic_claw_machine', '인형뽑기 기계', (2, 2, 2), '유리 상자(셰이더 투과 · 안에 인형 더미) · 집게 · 빛나는 위 간판 · 조작판 · 상품 꺼내는 구멍', seed=170)
    R = random.Random(70)
    body = paint(C("e04080"), 0.04)
    m.box('base', (2, 0, 2), (30, 12, 30), body)
    m.box('panel', (2, 12, 1), (30, 14, 8), paint(C("1e1e22")))
    m.box('stick', (9, 14, 3), (10.5, 18, 4.5), flat((240, 40, 40))); m.box('btn', (20, 14, 3), (23, 14.8, 6), glow(C("30c0ff")))
    m.box('chute', (22, 3, 1.6), (28, 9, 2), flat((20, 20, 20)))
    for k in range(18):
        x, z = R.uniform(4, 24), R.uniform(5, 26); s = R.uniform(2.5, 4)
        m.box('toy%d' % k, (x, 12, z), (x + s, 12 + s * 1.1 + (2 if k > 10 else 0), z + s), fabric(R.choice([C("ffd040"), C("60c0ff"), C("ff80b0"), C("90e070"), C("ffffff"), C("b080ff")])))
    m.box('glass', (2.5, 12, 2.5), (29.5, 27, 29.5), glass((210, 230, 240), 60))
    for x, z in ((2, 2), (28, 2), (2, 28), (28, 28)): m.box('post%d%d' % (x, z), (x, 12, z), (x + 2, 28, z + 2), body)
    m.box('claw_rail', (4, 26, 15), (28, 27, 17), metal((180, 180, 184)))
    m.box('claw_wire', (15.5, 20, 15.5), (16.5, 26, 16.5), metal((200, 200, 204)))
    for dx, dz in ((-1.5, 0), (1.5, 0), (0, 1.5)): m.box('claw%d%d' % (dx, dz), (15.5 + dx, 17, 15.5 + dz), (16.5 + dx, 20, 16.5 + dz), metal((200, 200, 204)))
    m.box('top', (1, 28, 1), (31, 32, 31), glow(C("ff70b0")))
    return m

# ---------------------------------------------------------------- 74. 주방 설비 라인
def o74():
    m = Model('ic_kitchen_line', '주방 설비 라인 (그릴 · 튀김기 · 후드)', (11, 2, 3), '스테인리스 몸 · 철판 그릴 · 튀김기 2(바구니) · 작업대 · 아래 문 · 위 배기 후드 · 국자 걸이', seed=174)
    W, D, H = 11 * B, 2 * B, 3 * B
    ss = metal((196, 198, 202), 8)
    m.box('body', (0, 0, 8), (W, 14, 30), ss)
    m.box('top', (0, 14, 7), (W, 15, 31), metal((180, 182, 186)))
    for i in range(7):
        x0 = 2 + i * 25
        m.box('door%d' % i, (x0, 2, 7.4), (x0 + 22, 12, 8), deco(metal((186, 188, 192)), lambda im, w, h, f, R: [im.putpixel((x, 2), (60, 60, 62, 255)) for x in range(w // 2 - 3, w // 2 + 3)] if f == 'north' else None))
    m.box('grill', (4, 15, 10), (60, 16, 28), deco(flat((40, 40, 42)), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 66, 60, 255)) for x in range(w) for y in range(0, h, 2)] if f == 'up' else None))
    m.box('grill_back', (4, 15, 28), (60, 20, 30), ss)
    for k in range(2):
        x0 = 66 + k * 24
        m.box('fry%d' % k, (x0, 15, 10), (x0 + 20, 16, 28), flat((120, 90, 30)))
        m.box('fry_rim%d' % k, (x0 - 1, 15, 9), (x0 + 21, 17, 10), ss)
        m.box('basket%d' % k, (x0 + 2, 17, 12), (x0 + 18, 19, 26), deco(metal((170, 170, 174)), lambda im, w, h, f, R: [im.putpixel((x, y), (60, 60, 64, 255)) for x in range(0, w, 2) for y in range(h)]))
        m.box('handle%d' % k, (x0 + 9, 19, 4), (x0 + 11, 20, 12), flat((30, 30, 30)))
    m.box('prep', (116, 15, 10), (W - 2, 16, 28), deco(flat((230, 230, 226)), lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), (180, 60, 40, 255)) for _ in range(6)] if f == 'up' else None))
    m.box('hood', (0, 36, 2), (W, 44, 32), ss)
    m.box('hood_lip', (0, 34, 2), (W, 36, 6), ss)
    m.box('duct', (W / 2 - 10, 44, 16), (W / 2 + 10, H, 30), metal((170, 172, 176)))
    m.box('filters', (2, 35.5, 6), (W - 2, 36, 30), deco(metal((140, 140, 144)), lambda im, w, h, f, R: [im.putpixel((x, y), (90, 90, 94, 255)) for x in range(0, w, 3) for y in range(h)]))
    m.box('rail', (120, 26, 31), (W - 4, 27, 32), metal((200, 200, 204)))
    for k in range(5): m.box('ladle%d' % k, (124 + k * 10, 18, 31.2), (125 + k * 10, 26, 32), metal((210, 210, 214)))
    m.views = ((-35, 12), (145, 12))
    return m

# ---------------------------------------------------------------- 75. 식탁 · 76. 의자 (따로)
def o75():
    m = Model('ic_table_2x2', '식탁 (2×2)', (2, 2, 1), '네모 상판(가장자리 띠) · 가운데 기둥 · 십자 받침 · 의자는 따로', seed=175)
    m.box('top', (1, 12, 1), (31, 13.5, 31), deco(wood(C("c8a878")), lambda im, w, h, f, R: ImageDraw.Draw(im).rectangle((0, 0, w - 1, h - 1), outline=(120, 90, 60, 255)) if f == 'up' else None))
    m.box('edge', (0.6, 11.5, 0.6), (31.4, 12, 31.4), metal((60, 60, 62)))
    m.box('col', (14, 1, 14), (18, 12, 18), metal((60, 60, 62)))
    m.box('footX', (4, 0, 14.5), (28, 1.2, 17.5), metal((50, 50, 52))); m.box('footZ', (14.5, 0, 4), (17.5, 1.2, 28), metal((50, 50, 52)))
    m.box('napkin', (20, 13.5, 6), (24, 16, 9), metal((200, 200, 204)))
    return m

def o76():
    m = Model('ic_chair', '의자', (1, 1, 1), '플라스틱 통 좌석 · 등받이 · 철 다리 4 · 발 고무', seed=176)
    shell = paint(C("d04030"), 0.02)
    m.box('seat', (2, 7, 2), (14, 8.5, 13), shell)
    m.box('back', (2, 8.5, 12), (14, 16, 13.5), shell)
    for x, z in ((2.5, 2.5), (12.5, 2.5), (2.5, 11.5), (12.5, 11.5)):
        m.box('leg%d%d' % (x, z), (x, 0.6, z), (x + 1, 7, z + 1), metal((180, 180, 184)))
        m.box('foot%d%d' % (x, z), (x - 0.2, 0, z - 0.2), (x + 1.2, 0.6, z + 1.2), flat((30, 30, 30)))
    return m

# ---------------------------------------------------------------- 78. 판매 카운터 (유리 앞)
def o78():
    m = Model('ic_sales_counter', '판매 카운터 (유리 진열 앞)', (1, 3, 2), '유리 진열 앞판(셰이더 투과 · 안에 작은 상품) · 상판 · 금전등록기 · 직원 쪽 선반 (손님 = 서쪽)', seed=178)
    D = 3 * B
    R = random.Random(78)
    m.box('frame_bot', (2, 0, 0), (16, 3, D), paint(C("2a2a2e")))
    m.box('back', (12, 3, 0), (16, 15, D), paint(C("2a2a2e")))
    m.box('glassF', (2, 3, 0.5), (2.6, 15, D - 0.5), glass((200, 225, 230), 80))
    m.box('shelf', (3, 8, 1), (12, 8.6, D - 1), glass((210, 230, 235), 140))
    for k in range(10):
        z = 3 + k * 4.2; m.box('it%d' % k, (4, 8.6 if k % 2 else 3, z), (8, (8.6 if k % 2 else 3) + R.uniform(1.5, 3.5), z + 3), flat(R.choice([C("f1c40f"), C("ecf0f1"), C("2e86c1"), C("c0392b")])))
    m.box('top', (1, 15, 0), (16, 16.5, D), glass((210, 230, 235), 150))
    m.box('top_fr', (1, 15, 0), (16, 16.5, 1), metal((180, 180, 184))); m.box('top_fr2', (1, 15, D - 1), (16, 16.5, D), metal((180, 180, 184)))
    m.box('reg', (9, 16.5, 30), (15, 20, 40), paint(C("2a2a2e"))); m.box('scr', (9.5, 20, 32), (10.5, 25, 38), deco(flat((40, 50, 60)), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 110, 150, 255)) for x in range(1, w - 1) for y in range(1, h - 1)]))
    return m

# ---------------------------------------------------------------- 79. 화장실 칸 + 숨은 키패드
def o79():
    m = Model('ic_toilet_stall', '★ 화장실 칸 + 숨은 키패드', (3, 3, 3), '칸막이(바닥 띄움) · 문(잠금 표시) · 변기 · 소변기(물 내림 손잡이) · 소변기 위 타일 판 뒤 숨은 키패드(열림 상태 따로)', seed=179)
    W, D, H = 3 * B, 3 * B, 3 * B
    tile = deco(flat((226, 232, 234), 4), lambda im, w, h, f, R: [im.putpixel((x, y), (190, 198, 200, 255)) for x in range(w) for y in range(h) if x % 4 == 0 or y % 4 == 0])
    m.box('backwall', (0, 0, D - 2), (W, H, D), tile)
    part = paint(C("6a7a8a"), 0.03)
    m.box('partW', (0, 2, 0), (1.5, 34, D - 2), part); m.box('partM', (24, 2, 0), (25.5, 34, D - 2), part)
    m.box('door', (1.5, 2, 0), (24, 34, 1.5), part)
    m.box('lockind', (19, 18, -0.3), (22, 20, 0), flat((200, 40, 40)))
    m.box('pfeetW', (0, 0, 20), (1.5, 2, 22), metal((180, 180, 184))); m.box('pfeetM', (24, 0, 20), (25.5, 2, 22), metal((180, 180, 184)))
    ceramic = flat((240, 242, 242), 4)
    m.box('wc_bowl', (7, 0, 30), (17, 7, 42), ceramic); m.box('wc_seat', (6.5, 7, 29), (17.5, 8, 42), flat((230, 232, 232)))
    m.box('wc_tank', (6, 7, 42), (18, 16, 46), ceramic); m.box('wc_btn', (10.5, 16, 43), (13.5, 16.5, 45), metal((200, 200, 204)))
    m.box('urinal', (31, 8, 40), (41, 22, 46), ceramic); m.box('urinal_in', (33, 10, 39.6), (39, 20, 40), flat((210, 214, 214)))
    m.box('flush_pipe', (35, 22, 44.5), (37, 30, 46), metal((210, 210, 214)))
    m.box('flush', (37, 26, 43.6), (40, 27, 44.6), metal((210, 210, 214)))
    m.box('tilepanel', (30, 31, D - 2.4), (42, 41, D - 2), deco(tile, lambda im, w, h, f, R: ImageDraw.Draw(im).rectangle((0, 0, w - 1, h - 1), outline=(170, 176, 178, 255)) if f == 'north' else None))   # 이 판이 열리면 키패드
    m.box('keypad', (32, 32, D - 2.2), (40, 40, D - 2.1), deco(flat((40, 40, 44)), lambda im, w, h, f, R: [im.putpixel((x, y), (150, 150, 156, 255)) for x in range(1, w - 1, 2) for y in range(2, h - 1, 2)] if f == 'north' else None))
    m.box('paper', (19, 14, 44), (22, 17, 46), flat((246, 246, 244)))
    m.box('lamp', (10, H - 1, 20), (36, H, 26), glow(C("e8f0f0")))
    m.views = ((-35, 28), (-20, 64))                                     # 위에서 안을 들여다보는 각도
    return m

OBJS = [(51, o51), (52, o52), (53, o53), (54, o54), (55, o55), (56, o56), (57, o57), (58, o58), (59, o59), (60, o60),
        (61, o61), (62, o62), (63, o63), (63, o63b), (63, o63c), (64, o64), (65, o65), (66, o66), (67, o67), (68, o68), (69, o69), (70, o70),
        (71, o71), (72, o72), (73, o73), (74, o74), (75, o75), (76, o76), (77, o77), (78, o78), (79, o79)]

"""인터체인지 사이트 오브젝트 (12/13 · 구조물 단계 B-4): 리치스태커 · 장갑차 · 검문소 방벽 2종 · ULTRA 간판탑.
(컨테이너 2단 적재 군은 기존 컨테이너를 쌓아서, IDEA 비스트로는 블록으로 지은 작은 건물로 — ic_site.py)"""
from ic_core import *
from ic_objs_e import FONT57
from ic_objs_b import dots

def dot_text(m, key, text, face, plane, uc, vtop, px, mat, depth=0.6, bold=False, cols=None):
    """점 글자: face 쪽에서 읽힘. plane = 그 면 좌표, uc = 글자 가운데 (가로축), vtop = 글자 윗선 y"""
    gw = 6 if bold else 5
    tw = px * (len(text) * (gw + 1) - 1)
    for li, ch in enumerate(text):
        mt = cols[li % len(cols)] if cols else mat
        for r, row in enumerate(FONT57[ch].split()):
            bits = [c == '1' for c in row]
            if bold: bits = [bits[k] or (k > 0 and bits[k - 1]) for k in range(5)] + [bits[4]]
            c = 0
            while c < len(bits):
                if not bits[c]: c += 1; continue
                c1 = c
                while c1 < len(bits) and bits[c1]: c1 += 1
                a0 = (li * (gw + 1) + c) * px; a1 = (li * (gw + 1) + c1) * px
                y1 = vtop - r * px; y0 = y1 - px
                nm = '%s_%d_%d_%d' % (key, li, r, c)
                if face == 'north': m.box(nm, (uc + tw / 2 - a1, y0, plane - depth), (uc + tw / 2 - a0, y1, plane), mt)
                elif face == 'south': m.box(nm, (uc - tw / 2 + a0, y0, plane), (uc - tw / 2 + a1, y1, plane + depth), mt)
                elif face == 'west': m.box(nm, (plane - depth, y0, uc - tw / 2 + a0), (plane, y1, uc - tw / 2 + a1), mt)
                else: m.box(nm, (plane, y0, uc + tw / 2 - a1), (plane + depth, y1, uc + tw / 2 - a0), mt)
                c = c1
    return tw

def stripes(c1, c2, step=6, faces=FACES):
    def p(im, w, h, f, R):
        if f not in faces: return
        for y in range(h):
            for x in range(w):
                if ((x + y) // step) % 2: im.putpixel((x, y), c2 + (255,))
    return deco(paint(c1, 0.05), p)

# ---------------------------------------------------------------- 리치스태커 38번 (빨강) — 12/13 다시: 실제 집게차 구조
def f1():
    m = Model('ic_reach_stacker', '리치스태커 38번 (빨강)', (6, 12, 8),
              '검은 차대 · 앞 구동축 쌍바퀴 (큰 타이어) · 뒤 조향 바퀴 · 가운데 유리 운전석 · 뒤 엔진실(환기창) + 균형추(경고 갈매기 무늬) · '
              '뒤 위 받침에서 앞으로 비스듬히 뻗은 굵은 붐 (바깥 · 안쪽 신축 2단, 매끈한 경사) · 붐 들어 올리는 유압 실린더 2 · '
              '붐 끝 회전 머리 + 가로로 긴 노랑 집게틀(트위스트락 4) · 붐 옆 큰 38 · 배기관 · 경광등 · 거울 · 사다리', seed=601)
    W, D, H = 96, 192, 128
    red = paint(C("b8261e"), 0.1); red2 = paint(C("a01f19"), 0.12); blk = paint(C("26272a"), 0.06); yel = paint(C("e0b020"), 0.08)
    tire = deco(flat((24, 24, 26), 5), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 42, 255)) for x in range(w) for y in range(0, h, 3)] if f in ('north', 'south', 'up', 'down') else None)
    hub = paint(C("3a3c40")); white = flat((246, 246, 242))
    # 차대 · 바퀴
    m.box('frame', (16, 10, 18), (80, 24, 178), blk)
    m.box('axleF', (10, 12, 42), (86, 18, 52), blk); m.box('axleR', (14, 10, 152), (82, 16, 160), blk)
    for x0, x1 in ((0, 10), (11, 21), (75, 85), (86, 96)):                  # 앞 쌍바퀴
        m.cyl_x('fw%d' % x0, x0, x1, 15, 47, 15, tire); m.cyl_x('fh%d' % x0, x0 + (0 if x0 < 48 else 9.2), x0 + (0.8 if x0 < 48 else 10), 15, 47, 7, hub)
    for x0, x1 in ((6, 17), (79, 90)):                                     # 뒤 조향 바퀴
        m.cyl_x('rw%d' % x0, x0, x1, 12, 156, 12, tire); m.cyl_x('rh%d' % x0, x0 + (0 if x0 < 48 else 10.2), x0 + (0.8 if x0 < 48 else 11), 12, 156, 5, hub)
    m.box('fenderL', (0, 31, 30), (22, 33, 64), red); m.box('fenderR', (74, 31, 30), (96, 33, 64), red)
    m.box('fenderLf', (0, 24, 29), (22, 33, 31), red); m.box('fenderRf', (74, 24, 29), (96, 33, 31), red)
    # 앞 범퍼 · 등
    m.box('bumper', (18, 14, 14), (78, 22, 18), red2)
    for x0 in (20, 70): m.box('hl%d' % x0, (x0, 18, 13.4), (x0 + 6, 22, 14), glass((240, 236, 200), 230))
    # 운전석 (가운데 · 사방 유리)
    m.box('cabBase', (28, 24, 74), (68, 34, 116), red)
    m.box('cabPostNW', (28, 34, 74), (31, 74, 77), blk); m.box('cabPostNE', (65, 34, 74), (68, 74, 77), blk)
    m.box('cabPostSW', (28, 34, 113), (31, 74, 116), blk); m.box('cabPostSE', (65, 34, 113), (68, 74, 116), blk)
    gl = glass((90, 120, 130), 150)
    m.box('cabGN', (31, 34, 74.5), (65, 74, 75.5), gl); m.box('cabGS', (31, 34, 114.5), (65, 74, 115.5), gl)
    m.box('cabGW', (28.5, 34, 77), (29.5, 74, 113), gl); m.box('cabGE', (66.5, 34, 77), (67.5, 74, 113), gl)
    m.box('cabRoof', (26, 74, 72), (70, 78, 118), red); m.box('visor', (28, 72, 70), (68, 74, 74), blk)
    m.box('seat', (40, 34, 96), (56, 46, 108), flat((38, 38, 42))); m.box('wheel', (44, 44, 82), (52, 46, 84), blk)
    m.box('beacon', (46, 78, 104), (50, 82, 108), glow(C("ffa020")))
    for x0 in (22, 70): m.box('mirror%d' % x0, (x0, 60, 72), (x0 + 4, 68, 74), metal((60, 60, 64)))
    m.box('steps', (22, 18, 92), (28, 34, 100), blk)
    # 엔진실 · 균형추
    m.box('engine', (20, 24, 120), (76, 56, 166), deco(red, lambda im, w, h, f, R: [im.putpixel((x, y), (60, 20, 18, 255)) for x in range(2, w - 2) for y in range(4, h - 4, 3)] if f in ('west', 'east') else None))
    m.box('engineTop', (22, 56, 124), (74, 58, 162), blk)
    def chev(im, w, h, f, R):
        if f != 'south': return
        for y in range(h):
            for x in range(w):
                if ((abs(x - w // 2) + y) // 5) % 2: im.putpixel((x, y), (240, 190, 30, 255))
                else: im.putpixel((x, y), (24, 24, 26, 255))
    m.box('cwt', (14, 14, 166), (82, 64, 190), deco(red, chev))
    for x0 in (16, 74): m.box('tl%d' % x0, (x0, 54, 190), (x0 + 6, 60, 190.6), glow(C("ff3020")))
    m.cyl_y('exhaust', 78, 84, 58, 80, 2, metal((70, 70, 74)))
    m.box('ladder', (80, 24, 132), (82, 56, 136), metal((110, 110, 114)))
    # 붐 받침 (뒤 위)
    m.box('pivot', (34, 56, 140), (62, 76, 162), red2)
    m.cyl_x('pin', 32, 64, 70, 152, 4, metal((180, 180, 184)))
    # 붐: 받침(z 152, y 70) → 끝(z 10, y 116) 매끈한 경사 (작은 단 여러 개)
    def boom_y(z): return 70 + (152 - z) * (116 - 70) / (152 - 10)
    zs = list(range(152, 6, -4))
    for k in range(len(zs) - 1):
        z1, z0 = zs[k], zs[k + 1]
        yc = boom_y((z0 + z1) / 2)
        outer = z0 >= 64
        hw = 10 if outer else 7; th = 9 if outer else 7
        m.box('boom%02d' % k, (48 - hw, yc - th, z0 - 0.5), (48 + hw, yc + th, z1 + 0.5), red if outer else paint(C("cc3a2e"), 0.08))
    m.box('boomCollar', (37, boom_y(66) - 11, 62), (59, boom_y(66) + 11, 70), blk)
    # 유압 실린더 2 (차대 앞 → 붐 가운데)
    for x0 in (36, 56):
        for k in range(8):
            z = 70 + k * 2.5; y0 = 26 + k * 7
            m.box('lift%d_%d' % (x0, k), (x0, y0, z - 2), (x0 + 4, y0 + 8, z + 2), metal((205, 205, 210)) if k > 3 else blk)
    dot_text(m, 'n38w', '38', 'west', 38, 118, boom_y(118) + 6, 1.8, white, depth=0.4, bold=True)
    dot_text(m, 'n38e', '38', 'east', 58, 118, boom_y(118) + 6, 1.8, white, depth=0.4, bold=True)
    dot_text(m, 'n38s', '38', 'south', 190, 48, 44, 2.2, white, depth=0.4, bold=True)
    # 끝 회전 머리 + 집게틀 (가로로 긴 노랑 틀이 붐 끝 아래에 매달림)
    m.box('head', (40, 100, 4), (56, 122, 18), blk)
    m.box('rotator', (36, 94, 2), (60, 100, 20), red2)
    m.box('spreader', (2, 86, 4), (94, 94, 18), yel)
    m.box('spreaderTop', (20, 94, 6), (76, 96, 16), yel)
    for x0 in (0, 88):
        m.box('end%d' % x0, (x0, 80, 0), (x0 + 8, 96, 22), yel)
        for z0 in (1, 17): m.box('tw%d_%d' % (x0, z0), (x0 + 2, 77, z0), (x0 + 6, 80, z0 + 4), metal((60, 60, 64)))
    for x0 in (30, 62): m.box('hose%d' % x0, (x0, 96, 10), (x0 + 2, 100, 30), flat((18, 18, 20)))
    return m

# ---------------------------------------------------------------- 장갑차 (8륜 · 표식 없음) — 12/13 다시: 경사 차체
def f2():
    m = Model('ic_btr', '장갑차 (8륜 · 표식 없음)', (4, 9, 3),
              '배 모양 앞(길게 비스듬한 앞판 · 물살막이 판) · 허리가 가장 넓고 위로 좁아지는 경사 옆판 · 큰 바퀴 8 (2·3축 사이 옆문) · '
              '앞 가운데 원뿔 포탑 + 긴 기관포 · 뒤 엔진 덮개 환기 격자 · 잠망경 · 해치 · 전조등 · 견인 고리 · 공구 · 녹 · 진흙 — 실제 군 표식 없음', seed=602)
    W, D = 64, 144
    od = paint(C("5a6440"), 0.12); od2 = paint(C("4c5636"), 0.14); dark = paint(C("2a2c26"))
    tire = deco(flat((24, 24, 26), 5), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 40, 255)) for x in range(w) for y in range(0, h, 3)] if f in ('north', 'south', 'up', 'down') else None)
    hub = paint(C("3e4630"))
    # 아래 차체 (바퀴 사이)
    m.box('lower', (9, 9, 22), (55, 22, 136), od2)
    # 허리 → 위로 좁아지는 경사 옆판 (층마다 안으로)
    layers = [(22, 26, 3), (26, 29, 5), (29, 32, 8), (32, 35, 11), (35, 37, 14)]
    for k, (y0, y1, ins) in enumerate(layers):
        m.box('side%d' % k, (ins, y0, 26 + k * 2), (W - ins, y1, 138 - k), od)
    m.box('deck', (16, 37, 34), (48, 38, 134), od)
    # 앞: 길게 비스듬한 앞판 (아래에서 위로 뒤로 물러남)
    for k in range(8):
        z0 = 4 + k * 3.2; y1 = 14 + k * 3
        ins = 12 - k * 0.8
        m.box('glacis%d' % k, (ins, 9, z0), (W - ins, min(y1, 37), 30), od)
    m.box('vane', (12, 10, 1), (52, 20, 3), od2)
    for x0 in (14, 44): m.box('hl%d' % x0, (x0, 20, 8.6), (x0 + 6, 24, 9.2), glass((235, 232, 200), 230))
    for x0 in (10, 50): m.box('hook%d' % x0, (x0, 8, 2), (x0 + 4, 11, 6), dark)
    for k, x0 in enumerate((20, 28, 36, 44)): m.box('peri%d' % k, (x0, 33, 25.6), (x0 + 5, 35.5, 26.2), glass((70, 96, 86), 200))
    # 바퀴 4축 (2·3축 사이 넓음)
    for zc in (30, 52, 92, 114):
        for x0, x1 in ((0, 9), (55, 64)):
            m.cyl_x('w%d_%d' % (zc, x0), x0, x1, 11, zc, 11, tire)
            m.cyl_x('h%d_%d' % (zc, x0), x0 - 0.3 if x0 == 0 else x1 - 0.7, x0 + 0.7 if x0 == 0 else x1 + 0.3, 11, zc, 5, hub)
            m.box('hb%d_%d' % (zc, x0), (x0 - 0.5 if x0 == 0 else x1 - 0.5, 10, zc - 1), (x0 + 0.5 if x0 == 0 else x1 + 0.5, 12, zc + 1), dark)
    for x0, x1 in ((2.6, 3.2), (60.8, 61.4)):                               # 옆문 (2·3축 사이)
        m.box('door%d' % x0, (x0, 23, 66), (x1, 33, 80), deco(od2, lambda im, w, h, f, R: [im.putpixel((x, y), (40, 44, 32, 255)) for x in range(w) for y in range(h) if x in (0, w - 1) or y in (0, h - 1)]))
    # 원뿔 포탑 + 기관포
    m.box('tur0', (21, 38, 38), (43, 40, 60), od2)
    m.box('tur1', (23, 40, 40), (41, 43, 58), od)
    m.box('tur2', (26, 43, 43), (38, 46, 55), od)
    m.box('mant', (29, 41, 36.5), (35, 46, 40), dark)
    m.cyl_z('gun', 2, 38, 32, 43.5, 1.2, metal((62, 64, 60)))
    m.cyl_z('muzzle', 2, 6, 32, 43.5, 1.7, metal((50, 52, 50)))
    m.cyl_z('coax', 24, 38, 36.5, 42, 0.7, metal((62, 64, 60)))
    m.box('turPeri', (26, 46, 50), (30, 47.5, 53), glass((70, 96, 86), 200))
    # 해치 · 엔진 덮개 · 공구
    for k, (x0, z0) in enumerate(((17, 28), (37, 28), (20, 68), (34, 68))):
        m.box('hatch%d' % k, (x0, 38, z0), (x0 + 10, 38.6, z0 + 9), deco(od2, lambda im, w, h, f, R: [im.putpixel((x, y), (40, 44, 32, 255)) for x in range(w) for y in range(h) if x in (0, w - 1) or y in (0, h - 1)] if f == 'up' else None))
    m.box('louver', (18, 38, 100), (46, 38.8, 130), deco(dark, lambda im, w, h, f, R: [im.putpixel((x, y), (80, 86, 66, 255)) for x in range(w) for y in range(0, h, 2)] if f == 'up' else None))
    m.box('rear', (10, 12, 136), (54, 30, 140), od2)
    for x0 in (14, 46): m.box('tl%d' % x0, (x0, 26, 140), (x0 + 4, 28, 140.6), glow(C("c02818")))
    m.box('shovel', (5.4, 28, 84), (6, 30, 110), wood(C("6a5034")))
    m.box('crow', (58, 28, 84), (58.6, 29.5, 112), metal((70, 70, 72)))
    m.box('mudL', (2.5, 9, 20), (9, 14, 138), deco(flat((98, 86, 62)), dots((72, 62, 46), 5)))
    m.box('mudR', (55, 9, 20), (61.5, 14, 138), deco(flat((98, 86, 62)), dots((72, 62, 46), 5)))
    m.box('dent', (3.2, 25, 100), (3.6, 28, 108), flat((70, 74, 56)))
    m.box('antenna', (50, 38, 130), (51, 47.5, 131), metal((40, 40, 40)))
    return m

# ---------------------------------------------------------------- 검문소 방벽 (STOP · 국가 방역군 방역 봉쇄선 QUARANTINE) — 앞 = 서쪽 (가로 2칸, 세로 8칸) · 12/13 세계관: UNTAR(원작) → 방역 봉쇄선
def barrier(key, title, kind, seed):
    m = Model(key, title, (2, 8, 4), '콘크리트 방벽 4개 줄 · 빨강흰 줄 · 뒤 모래주머니 · ' + ('기둥에 팔각 STOP 표지판' if kind == 'stop' else '흰 바탕 노랑 띠 QUARANTINE 글자판 (국가 방역군 방역 봉쇄선 · 상징 무늬 없음)'), seed=seed)
    R = random.Random(seed); D = 128
    stripe = stripes((235, 235, 230), (200, 40, 36), 8, ('west', 'east'))
    for k in range(4):
        z0 = 2 + k * 31
        m.box('jb%d' % k, (4, 0, z0), (20, 4, z0 + 30), concrete((150, 150, 146)))
        m.box('jt%d' % k, (8, 4, z0), (16, 22, z0 + 30), stripe)
        m.box('lift%d' % k, (11, 22, z0 + 12), (13, 24, z0 + 18), metal((90, 90, 94)))
    for k in range(5): m.box('sand%d' % k, (20, 0, 4 + k * 24), (31, 10 + (k % 2) * 3, 26 + k * 24), fabric(C("a89a70")))
    if kind == 'stop':
        m.box('pole', (12, 22, 62), (14, 50, 64), metal((160, 160, 164)))
        red = flat((200, 30, 30)); white = flat((245, 245, 245))
        m.box('signA', (10, 46, 52), (11, 62, 74), red); m.box('signB', (10, 48, 49), (11, 60, 77), red); m.box('signC', (10, 47, 50.5), (11, 61, 75.5), red)
        m.box('rim', (10.4, 46.6, 51), (10.6, 61.4, 75), white)
        dot_text(m, 'stop', 'STOP', 'west', 10, 63, 57, 1.05, white, depth=0.4, bold=True)
    else:
        m.box('board', (10, 24, 14), (12, 52, 114), flat((240, 240, 236)))
        m.box('band', (9.6, 26, 14), (10, 30, 114), flat((236, 190, 30)))
        m.box('band2', (9.6, 46, 14), (10, 50, 114), flat((236, 190, 30)))
        dot_text(m, 'qtn', 'QUARANTINE', 'west', 9.6, 64, 42, 1.35, flat((26, 26, 30)), depth=0.4, bold=True)
        for z in (20, 104): m.box('leg%d' % z, (12, 4, z), (14, 24, z + 2), metal((120, 120, 124)))
    return m
def f3(): return barrier('ic_stop_barrier', '검문소 방벽 (STOP 표지판)', 'stop', 603)
def f4(): return barrier('ic_quarantine_barrier', '검문소 방벽 (방역 봉쇄선 글자판)', 'untar', 604)

# ---------------------------------------------------------------- ULTRA 간판탑 (ULTRA / GOSHAN / OLI / IDEA / BRUTAL SHOP)
def f5():
    m = Model('ic_ultra_tower', 'ULTRA 간판탑', (6, 6, 30), '기둥 2 · 콘크리트 받침 · 가게 간판 5단 (앞뒤 양면 · 도면 이름 · 오리지널 모양) · 꼭대기 ULTRA 글자는 글자마다 다른 색 · 점검 사다리 · 녹 · 깨진 판', seed=605)
    W, D, H = 96, 96, 480
    post = paint(C("8a8e92"), 0.1)
    m.box('base', (0, 0, 28), (96, 10, 68), concrete((140, 140, 136)))
    for x0 in (14, 66): m.box('post%d' % x0, (x0, 10, 40), (x0 + 16, 470, 56), post)
    m.box('ladder', (46, 10, 56), (50, 300, 58), metal((90, 90, 94)))
    m.box('cap', (0, 470, 30), (96, 480, 66), paint(C("2a2a2e")))
    panels = [  # (y0, y1, 글자, 바탕, 글자색들, 굵게)
        (380, 468, 'ULTRA', (245, 245, 242), [C("e03030"), C("f08a20"), C("30a050"), C("2a5ad0"), C("8a3ac0")], True),
        (310, 370, 'GOSHAN', (245, 240, 236), [C("c8282c")], True),
        (240, 300, 'OLI', (220, 224, 226), [C("2e9a48")], True),
        (170, 230, 'IDEA', (240, 196, 40), [C("1f3f9a")], True),
        (100, 160, 'BRUTAL SHOP', (24, 24, 26), [C("f2f2ee")], False)]
    for k, (y0, y1, txt, bg, cols, bold) in enumerate(panels):
        m.box('panel%d' % k, (2, y0, 32), (94, y1, 64), per_face(paint(bg, 0.06), up=paint(C("3a3a3e")), down=paint(C("3a3a3e"))))
        m.box('frameT%d' % k, (0, y1 - 2, 30), (96, y1, 66), paint(C("3a3a3e"))); m.box('frameB%d' % k, (0, y0, 30), (96, y0 + 2, 66), paint(C("3a3a3e")))
        lit = [glow(c) for c in cols]
        gw = 6 if bold else 5
        px = min(5.0, 84 / (len(txt) * (gw + 1) - 1), (y1 - y0 - 12) / 7)
        vt = (y0 + y1) / 2 + px * 3.5
        dot_text(m, 't%dn' % k, txt, 'north', 32, 48, vt, px, None, depth=0.8, bold=bold, cols=lit)
        dot_text(m, 't%ds' % k, txt, 'south', 64, 48, vt, px, None, depth=0.8, bold=bold, cols=lit)
    m.box('crack', (60, 120, 31.6), (80, 126, 32), flat((70, 70, 70)))
    for x0 in (10, 44, 78): m.box('lamp%d' % x0, (x0, 468, 24), (x0 + 8, 472, 30), metal((60, 60, 64)))
    return m

OBJS = [(201, f1), (202, f2), (203, f3), (204, f4), (205, f5)]

# ---------------------------------------------------------------- ★ 전력 복구 레버 — 올린 상태 (B-5: 레버를 당기면 이 모양으로 바뀜)
def f6():
    from ic_objs_d import o85
    base = o85()
    m = Model('ic_power_lever_on', '★ 전력 복구 레버 패널 (올림)', (1, 3, 3), '레버 올림 · 초록 표시등 · 나머지는 내린 상태와 같음', seed=606)
    m.views = getattr(base, 'views', None)
    for name, lo, hi, mat in base.boxes:
        lo, hi = list(lo), list(hi)
        if name == 'arm': lo[1], hi[1] = 24, 36
        elif name == 'grip': lo[1], hi[1] = 34, 38
        elif name == 'lamp': mat = glow(C("30ff60"))
        m.box(name, lo, hi, mat)
    if m.views is None: del m.views
    return m
OBJS += [(206, f6)]

"""인터체인지 오브젝트 21~50. 벽에 붙는 얇은 것(가로 1칸)은 동쪽(x=16)이 벽, 서쪽(-x)이 앞."""
from ic_core import *
from ic_objs_a import products, boxes_stack, pallet, container, mesh, sandbags, B, GALV

def lbl(txt, col=(255, 255, 255), faces=('north',)):
    return lambda im, w, h, f, R: text_on(im, txt, col) if f in faces else None

def dots(col, n=10, faces=FACES):
    return lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), col + (255,)) for _ in range(max(1, w * h // n))] if f in faces else None

# ---------------------------------------------------------------- 21. 키카드 패널 + 탈출 문
def o21():
    m = Model('ic_keycard_door', '★ 키카드 패널 + 탈출 문', (4, 1, 2), '두꺼운 철문 · 문틀 · 카드 리더(빨강/초록) · 노랑검정 띠 · 비상구 표시', seed=121)
    W, H = 4 * B, 2 * B
    frame = paint(C("5a5e62"), 0.08)
    m.box('frameL', (4, 0, 10), (8, H, 16), frame); m.box('frameR', (40, 0, 10), (44, H, 16), frame); m.box('frameT', (4, H - 4, 10), (44, H, 16), frame)
    door = deco(paint(C("8a9096"), 0.06), lambda im, w, h, f, R: ([im.putpixel((x, y), (110, 116, 122, 255)) for x in range(3, w - 3) for y in (5, h - 6)], [im.putpixel((x, y), (110, 116, 122, 255)) for x in (3, w - 4) for y in range(5, h - 5)]) if f in ('north', 'south') and w > 8 else None)
    m.box('door', (8, 0, 12), (40, H - 4, 14), door)
    m.box('bar', (12, 13, 10.5), (36, 15, 12), metal((180, 182, 186)))
    for x in (13, 34): m.box('barpost%d' % x, (x, 12, 11), (x + 1, 16, 12), metal((180, 182, 186)))
    for y in (4, 20): m.box('hinge%d' % y, (39.5, y, 11), (41, y + 4, 12), metal((70, 70, 72)))
    m.box('reader', (48, 12, 13), (56, 24, 16), paint(C("2a2a2e")))
    m.box('slot', (50, 19, 12.6), (54, 20, 13), flat((10, 10, 10)))
    m.box('led_r', (50, 21.5, 12.6), (51.5, 23, 13), glow(C("ff3020"))); m.box('led_g', (52.5, 21.5, 12.6), (54, 23, 13), flat((30, 80, 30)))
    m.box('keys', (49, 13, 12.6), (55, 18, 13), deco(flat((60, 60, 64)), lambda im, w, h, f, R: [im.putpixel((x, y), (150, 150, 156, 255)) for x in range(0, w, 2) for y in range(0, h, 2)]))
    m.box('stripe', (4, 0, 9.5), (44, 2, 10), deco(flat((240, 200, 30)), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 20, 255)) for x in range(w) for y in range(h) if ((x + y) // 3) % 2 == 0]))
    m.box('exit', (14, H - 3.5, 9), (34, H - 0.5, 10), deco(glow(C("1e9a4a")), lbl('EXIT')))
    m.box('conduit', (56, 22, 14), (58, H, 16), metal((150, 150, 150)))
    return m

# ---------------------------------------------------------------- 22. 간이침대 · 보급 상자
def o22():
    m = Model('ic_cot_crate', '간이침대 · 보급 상자', (4, 2, 1), '접이식 야전 침대(천 · 철틀 · X 다리) · 침낭 · 나무 보급 상자(뚜껑 · 손잡이 · 스텐실)', seed=122)
    fr = metal((60, 64, 60), 6)
    m.box('canvas', (0, 7, 4), (40, 8, 28), fabric(C("4f5a3a")))
    for z in (3, 28): m.box('rail%d' % z, (0, 6.5, z), (40, 8, z + 1), fr)
    for x in (2, 19, 36):
        m.box('legA%d' % x, (x, 0, 4), (x + 1.2, 7, 5.2), fr); m.box('legB%d' % x, (x, 0, 26.8), (x + 1.2, 7, 28), fr)
        m.box('legX%d' % x, (x, 3, 5), (x + 1.2, 4, 27), fr)
    m.box('bag', (4, 8, 6), (30, 10.5, 26), deco(fabric(C("2e4a7a")), lambda im, w, h, f, R: [im.putpixel((x, y), (60, 90, 140, 255)) for x in range(w) for y in range(h) if x % 6 == 0] if f == 'up' else None))
    m.box('pillow', (31, 8, 8), (38, 11, 24), fabric(C("8a8a7a")))
    crate = wood(C("7a6a4a"))
    m.box('crate', (44, 0, 6), (64, 12, 26), crate)
    m.box('crate_lid', (43.5, 12, 5.5), (64.5, 14, 26.5), wood(C("6e5e40")))
    for z in (6, 25): m.box('cband%d' % z, (43.8, 0, z), (64.2, 14.2, z + 1), metal((60, 60, 60)))
    m.box('handle', (52, 7, 5), (56, 8, 6), metal((50, 50, 50)))
    m.box('stencil', (46, 3, 5.6), (62, 10, 6), deco(flat((122, 106, 74)), lbl('SUPPLY', (230, 220, 180))))
    m.box('can', (46, 14, 10), (50, 18, 14), metal((170, 170, 170)))
    return m

# ---------------------------------------------------------------- 23. 캠프 텐트 · 모닥불
def o23():
    m = Model('ic_camp_tent', '캠프 텐트 · 모닥불', (6, 3, 3), '방수포 A자 텐트 · 장대 · 줄 · 침낭 · 돌 두른 모닥불(빛나는 불씨) · 냄비 걸이 · 앉는 통나무', seed=123)
    R = random.Random(33)
    tarp = deco(fabric(C("5a6440")), dots((80, 90, 60), 9))
    for i in range(8):                                                   # A자 지붕: 계단식 판 두 쪽
        y = 2 + i * 4.6; inset = i * 2.5
        m.box('tarpW%d' % i, (inset, y, 2), (inset + 3, y + 5, 46), tarp)
        m.box('tarpE%d' % i, (46 - inset - 3, y, 2), (46 - inset, y + 5, 46), tarp)
    m.box('ridge', (21, 38, 0), (25, 40, 48), wood(C("6a4a2a")))
    for z in (1, 45): m.box('pole%d' % z, (22, 0, z), (24, 40, z + 2), wood(C("6a4a2a")))
    m.box('floor', (4, 0, 4), (42, 0.5, 44), fabric(C("3a3a32")))
    m.box('sbag', (10, 0.5, 14), (24, 3, 40), fabric(C("8a2a2a")))
    for k in range(6):                                                   # 모닥불 돌
        a = k * math.pi / 3; x, z = 72 + math.cos(a) * 9, 24 + math.sin(a) * 9
        m.box('stone%d' % k, (x - 3, 0, z - 3), (x + 3, 3.5, z + 3), concrete((110, 108, 104)))
    for k in range(4):
        a = k * math.pi / 2 + 0.3; x, z = 72 + math.cos(a) * 3, 24 + math.sin(a) * 3
        m.box('log%d' % k, (x - 1.5, 1, z - 1.5), (x + 1.5, 4, z + 1.5), wood(C("3a2a1a")))
    m.box('embers', (68, 0.2, 20), (76, 2, 28), glow(C("ff7a20")))
    m.box('flame', (70, 2, 22), (74, 9, 26), glow(C("ffb040")))
    for dx in (-8, 8): m.box('tri%d' % dx, (72 + dx - 0.5, 0, 23.5), (72 + dx + 0.5, 22, 24.5), wood(C("4a3a22")))
    m.box('tribar', (63, 21, 23.5), (81, 22, 24.5), wood(C("4a3a22")))
    m.box('pot', (69, 11, 21), (75, 16, 27), metal((60, 60, 62)))
    m.box('seat', (84, 0, 6), (92, 6, 42), wood(C("5a4028")))
    m.box('jerry', (52, 0, 38), (58, 9, 46), paint(C("3a5a2a"), 0.2))
    return m

# ---------------------------------------------------------------- 24. 밀수 터널 철제 계단 (하강)
def o24():
    m = Model('ic_tunnel_stairs', '밀수 터널 철제 계단 (하강)', (4, 4, 2), '바닥 구멍 테두리 · 철판 발판(구멍무늬) · 옆판 · 난간 · 아래로 내려감', seed=124)
    W, D, H = 4 * B, 4 * B, 2 * B
    grate = deco(metal((110, 112, 116), 6, False), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 44, 255)) for x in range(1, w, 3) for y in range(1, h, 3)] if f == 'up' else None)
    m.box('rimN', (0, H - 2, 0), (W, H, 4), concrete((130, 130, 126))); m.box('rimS', (0, H - 2, D - 4), (W, H, D), concrete((130, 130, 126)))
    m.box('rimW', (0, H - 2, 4), (12, H, D - 4), concrete((130, 130, 126))); m.box('rimE', (W - 12, H - 2, 4), (W, H, D - 4), concrete((130, 130, 126)))
    n = 7
    for i in range(n):
        y = H - 2 - (i + 1) * 4.2; z0 = 4 + i * 8
        m.box('tread%d' % i, (14, y, z0), (W - 14, y + 1, z0 + 7), grate)
    for x in (12, W - 14):
        for i in range(n):
            m.box('str%d_%d' % (x, i), (x, max(0, H - 2 - (i + 1) * 4.2 - 3), 4 + i * 8), (x + 2, H - 2 - i * 4.2, 4 + (i + 1) * 8), paint(C("4a4e52"), 0.1))
        m.box('railpost%d' % x, (x + 0.5, H - 2, 4), (x + 1.5, H + 12, 5), paint(C("d8a020"), 0.1))
        m.box('rail%d' % x, (x + 0.5, H + 11, 4), (x + 1.5, H + 12, 20), paint(C("d8a020"), 0.1))
    m.box('hatch', (14, H, D - 6), (W - 14, H + 1, D - 4), paint(C("5a5e40"), 0.2))
    return m

# ---------------------------------------------------------------- 25. 분전반 줄 (조명 연동)
def o25():
    m = Model('ic_breaker_row', '분전반 줄 (조명 연동)', (2, 10, 4), '회색 함 5개 · 문 손잡이 · 경고 라벨 · 열린 함 안 차단기 · 표시등 · 위 전선관', seed=125)
    D, H = 10 * B, 4 * B
    cab = paint(C("a4a8a8"), 0.06)
    for i in range(5):
        z0 = i * 32 + 1
        m.box('cab%d' % i, (10, 2, z0), (32, 52, z0 + 30), cab)
        if i == 2:                                                       # 열린 함
            m.box('inner%d' % i, (9.5, 4, z0 + 2), (10, 50, z0 + 28), deco(flat((60, 62, 64)), lambda im, w, h, f, R: [im.putpixel((x, y), (30, 30, 32, 255) if (y // 3) % 2 else (200, 200, 196, 255)) for x in range(2, w - 2, 3) for y in range(3, h - 3) if y % 9 < 7] if f == 'west' else None))
            m.box('door_open%d' % i, (-16, 4, z0 + 1), (10, 50, z0 + 2), cab)
        else:
            m.box('door%d' % i, (9.4, 4, z0 + 1), (10, 50, z0 + 29), deco(paint(C("b0b4b4"), 0.05), lambda im, w, h, f, R: [im.putpixel((x, y), (150, 154, 154, 255)) for x in range(w) for y in range(0, h, 4)] if f == 'west' else None))
            m.box('handle%d' % i, (8.5, 26, z0 + 24), (9.5, 32, z0 + 26), metal((40, 40, 42)))
        m.box('warn%d' % i, (9.2, 40, z0 + 10), (9.4, 46, z0 + 20), deco(flat((250, 214, 40)), lambda im, w, h, f, R: text_on(im, '⚡', (20, 20, 20))))
        m.box('led%d' % i, (9.2, 47, z0 + 4), (9.5, 48.5, z0 + 6), glow(C("30e050")) if i % 2 else flat((80, 20, 20)))
        m.box('plinth%d' % i, (10, 0, z0), (32, 2, z0 + 30), concrete((120, 120, 116)))
    m.box('conduit', (16, 52, 0), (26, 58, D), metal((140, 142, 146)))
    for i in range(5): m.box('drop%d' % i, (18, 52, i * 32 + 12), (22, H, i * 32 + 16), metal((120, 122, 126)))
    return m

# ---------------------------------------------------------------- 26. 감염 고치 군집 · 27. 감염 생체막
FLESH, CRIM, DARKF = C("8a2a2e"), C("b0202a"), C("4a1416")
def flesh(col=FLESH):
    def painter(im, w, h, f, R):
        px = im.load()
        for _ in range(max(1, (w + h) // 4)):                           # 핏줄
            x, y = R.randrange(w), R.randrange(h)
            for _ in range(R.randint(3, 10)):
                if 0 <= x < w and 0 <= y < h: px[x, y] = (196, 30, 40, 255)
                x += R.choice((-1, 0, 1)); y += R.choice((-1, 0, 1, 1))
        for _ in range(max(1, w * h // 40)):
            x, y = R.randrange(w), R.randrange(h); px[x, y] = (230, 150, 140, 255)   # 번들거림
    return deco(flat(col, 14), painter)

def o26():
    m = Model('ic_cocoon_cluster', '감염 고치 군집', (8, 8, 4), '세로로 선 고치 7개 · 맥 뛰는 핏줄 · 바닥 살막 · 촉수 · 하나는 터진 고치', seed=126)
    R = random.Random(36); W = 8 * B
    for k in range(10):
        x, z = R.uniform(10, W - 10), R.uniform(10, W - 10); r = R.uniform(10, 22)
        m.box('mat%d' % k, (x - r, 0, z - r * 0.7), (x + r, R.uniform(1, 3), z + r * 0.7), flesh(DARKF))
    spots = [(30, 30), (70, 26), (100, 44), (40, 80), (84, 90), (58, 58), (104, 100)]
    for i, (x, z) in enumerate(spots):
        h = R.uniform(34, 60); r = R.uniform(7, 11)
        if i == 6:                                                       # 터진 고치
            for k in range(5):
                a = k * 1.25; m.box('peel%d' % k, (x + math.cos(a) * r - 3, 0, z + math.sin(a) * r - 3), (x + math.cos(a) * r + 3, 18 + k * 2, z + math.sin(a) * r + 3), flesh(CRIM))
            m.box('slime', (x - 8, 0, z - 8), (x + 8, 1.2, z + 8), glass((150, 30, 40), 160))
            continue
        for s in range(5):                                               # 아래 · 위 좁고 가운데 굵게
            f = 1 - abs(s - 2) / 3
            y0 = s * h / 5; rr = r * (0.55 + 0.45 * f)
            m.cyl_y('pod%d_%d' % (i, s), x, z, y0, y0 + h / 5 + 0.5, rr, flesh(FLESH if s % 2 else CRIM))
        m.box('stem%d' % i, (x - 1, h, z - 1), (x + 1, h + 8, z + 1), flesh(DARKF))
    for k in range(8):                                                   # 촉수 (바닥을 기는)
        x, z = R.uniform(10, W - 10), R.uniform(10, W - 10); L = R.uniform(14, 30); along = R.random() < 0.5
        f = (x, 0, z); t = (x + (L if along else 2), 2.5, z + (2 if along else L))
        m.box('ten%d' % k, f, t, flesh(CRIM))
    return m

def o27():
    m = Model('ic_bio_membrane', '감염 생체막 (벽 · 천장)', (1, 20, 6), '벽에 붙은 얇은 살막 · 부푼 혹 · 핏줄 줄기 · 늘어진 가닥 (맥동 애니메이션: 텍스처 프레임으로)', seed=127)
    R = random.Random(37); D, H = 20 * B, 6 * B
    m.box('sheet', (13, 0, 0), (16, H, D), flesh(FLESH))
    for k in range(26):
        z, y = R.uniform(6, D - 6), R.uniform(6, H - 6); r = R.uniform(3, 9)
        m.box('bulge%d' % k, (16 - 3 - r * 0.6, y - r, z - r), (13, y + r, z + r), flesh(CRIM if k % 3 else DARKF))
    for k in range(6):
        z = R.uniform(8, D - 8)
        m.box('vein%d' % k, (11.5, 0, z - 1), (13, H, z + 1), flesh(C("c02030")))
        m.box('drip%d' % k, (10, H - R.uniform(20, 40), z + 4), (11.5, H, z + 5.5), flesh(DARKF))
    return m

# ---------------------------------------------------------------- 28~33. 차량 (2×5×2) — 앞 = 북
def vehicle(key, title, kind, col, seed, note):
    m = Model(key, title, (2, 5, 2), note, seed=seed)
    R = random.Random(seed); W, D = 32, 80
    burnt = kind == 'burnt'
    bodyc = (46, 40, 36) if burnt else col
    body = deco(paint(bodyc, 0.25 if burnt else 0.06), dots((120, 70, 40), 6)) if burnt else paint(bodyc, 0.06)
    win = flat((20, 20, 22)) if burnt else glass((60, 80, 96), 170)
    tire = flat((28, 28, 30), 5)
    rim = metal((150, 150, 150)) if not burnt else rusty()
    prof = {'van': (3, 26, 6, 72, 26, 3), 'hatch': (3, 14, 22, 62, 21, 3), 'sedan': (3, 13, 26, 56, 20, 3), 'suv': (3, 17, 18, 70, 26, 4),
            'amb': (3, 26, 6, 74, 28, 3), 'burnt': (3, 13, 26, 56, 18, 3)}[kind]
    y0, yb, c0, c1, yr, cl_ = prof                                           # 바닥 높이 · 차체 높이 · 지붕 시작 z · 끝 z · 지붕 높이
    m.box('body', (1, y0 + 2, 2), (W - 1, yb, D - 2), body)
    m.box('hood', (2, yb - 0.01, 2), (W - 2, yb + 1, c0 + 2), body)
    m.box('cabin', (3, yb, c0), (W - 3, yr, c1), per_face(win, up=body))
    m.box('roof', (3, yr, c0 + 1), (W - 3, yr + 1.2, c1 - 1), body)
    for z in (c0 + 0.0, c1 - 2):                                             # 기둥 (A · C 필러)
        m.box('pillarL%d' % z, (2.8, yb, z), (4.5, yr, z + 2), body); m.box('pillarR%d' % z, (W - 4.5, yb, z), (W - 2.8, yr, z + 2), body)
    if c1 - c0 > 30:
        mid = (c0 + c1) / 2
        m.box('pillarBL', (2.8, yb, mid), (4.5, yr, mid + 1.5), body); m.box('pillarBR', (W - 4.5, yb, mid), (W - 2.8, yr, mid + 1.5), body)
    for zc in (14, D - 16):
        for x0, x1 in ((0, 5), (W - 5, W)):
            if not (burnt and zc > 40 and x0 == 0):
                m.cyl_x('tire%d_%d' % (zc, x0), x0, x1, 6, zc, 6, tire)
            m.cyl_x('rim%d_%d' % (zc, x0), x0 - 0.2 if x0 == 0 else x1 - 0.8, x0 + 0.8 if x0 == 0 else x1 + 0.2, 6, zc, 3, rim)
        m.box('arch%d' % zc, (0.5, 9, zc - 8), (W - 0.5, 12, zc + 8), paint(shade(bodyc, 0.7)))
    lamp = glass((240, 240, 220), 220) if not burnt else flat((30, 30, 30))
    m.box('lampL', (3, yb - 6, 1), (9, yb - 3, 2), lamp); m.box('lampR', (W - 9, yb - 6, 1), (W - 3, yb - 3, 2), lamp)
    m.box('tailL', (3, yb - 6, D - 2), (8, yb - 3, D - 1), flat((150, 20, 20)) if not burnt else flat((30, 30, 30)))
    m.box('tailR', (W - 8, yb - 6, D - 2), (W - 3, yb - 3, D - 1), flat((150, 20, 20)) if not burnt else flat((30, 30, 30)))
    m.box('grille', (10, y0 + 6, 1.4), (W - 10, yb - 4, 2), flat((30, 30, 32)))
    m.box('bumperF', (1, y0 + 2, 0.5), (W - 1, y0 + 6, 2.5), flat((40, 40, 42)) if kind != 'amb' else paint((220, 220, 216)))
    m.box('bumperR', (1, y0 + 2, D - 2.5), (W - 1, y0 + 6, D - 0.5), flat((40, 40, 42)))
    m.box('plateF', (12, y0 + 3, 0.2), (20, y0 + 6, 0.5), deco(flat((236, 236, 230)), lambda im, w, h, f, R: [im.putpixel((x, 1), (40, 40, 40, 255)) for x in range(1, w - 1)]))
    m.box('plateR', (12, y0 + 7, D - 0.5), (20, y0 + 10, D - 0.2), deco(flat((236, 236, 230)), lambda im, w, h, f, R: [im.putpixel((x, 1), (40, 40, 40, 255)) for x in range(1, w - 1)]))
    for x0, x1 in ((-1, 1.2), (W - 1.2, W + 1)):
        m.box('mirror%d' % x0, (x0, yb + 1, c0 + 3), (x1, yb + 4, c0 + 6), body)
    m.box('handleL', (0.6, yb - 4, c0 + 12), (1, yb - 3, c0 + 16), metal((60, 60, 60))); m.box('handleR', (W - 1, yb - 4, c0 + 12), (W - 0.6, yb - 3, c0 + 16), metal((60, 60, 60)))
    if kind == 'amb':
        stripe = flat((220, 60, 40))
        m.box('stripeL', (0.8, yb - 12, 4), (1, yb - 9, D - 4), stripe); m.box('stripeR', (W - 1, yb - 12, 4), (W - 0.8, yb - 9, D - 4), stripe)
        m.box('stripeF', (2, yb - 12, 1.8), (W - 2, yb - 9, 2), stripe)
        m.box('lightbar', (6, yr + 1.2, c0 + 4), (W - 6, yr + 4, c0 + 8), per_face(glass((60, 120, 255), 200), up=flat((200, 200, 200))))
        m.box('lb_r', (6, yr + 1.2, c0 + 4), (12, yr + 4, c0 + 8), glow(C("ff3030")))
        m.box('rearsign', (8, yb - 2, D - 1.2), (W - 8, yb + 4, D - 1), deco(flat((240, 240, 236)), lbl('구급', (220, 60, 40), ('south',))))
    if kind == 'van':
        m.box('slide', (0.7, y0 + 4, 30), (1, yr - 2, 52), paint(shade(col, 0.95)))
        m.box('rack', (5, yr + 1.2, 20), (W - 5, yr + 2.5, 66), metal((60, 60, 60)))
    if kind == 'suv':
        m.box('rails', (4, yr + 1.2, c0 + 6), (W - 4, yr + 2, c1 - 6), metal((60, 60, 60)))
        m.box('spare', (10, yb - 14, D + 0), (22, yb - 2, D + 3), tire)
    if kind == 'burnt':
        m.box('soot', (-2, 0, -2), (W + 2, 0.3, D + 2), flat((20, 18, 16), 6))
        for k in range(6):
            x, z = R.uniform(2, W - 6), R.uniform(4, D - 8)
            m.box('ash%d' % k, (x, 0.3, z), (x + R.uniform(2, 5), 1, z + R.uniform(2, 5)), flat((70, 66, 60)))
    if kind in ('sedan', 'hatch'):
        m.box('dent', (0.7, y0 + 8, 40), (1, yb - 2, 52), paint(shade(col, 0.75)))
    return m

def o28(): return vehicle('ic_car_van', '승합차 (밴)', 'van', C("d8d8d2"), 128, '높은 박스형 · 미닫이 옆문 · 지붕 짐받이')
def o29(): return vehicle('ic_car_hatch', '해치백', 'hatch', C("2f6a9a"), 129, '짧은 꽁무니 · 옆 찌그러짐')
def o30(): return vehicle('ic_car_burnt', '불탄 차량 잔해', 'burnt', C("2e2a26"), 130, '그을음 · 녹 · 유리 없음 · 타이어 하나 녹아내림 · 재')
def o31(): return vehicle('ic_car_sedan', '승용차 (세단)', 'sedan', C("7a1e22"), 131, '세 칸 차체 · 옆 찌그러짐')
def o32(): return vehicle('ic_car_ambulance', '구급차', 'amb', C("ecece6"), 132, '흰 몸 · 빨간 띠 · 지붕 경광등 · 뒤 "구급" 글씨 (십자 표시 없음)')
def o33(): return vehicle('ic_car_suv', 'SUV', 'suv', C("2a2e30"), 133, '높은 차체 · 지붕 레일 · 뒤 예비 타이어')

# ---------------------------------------------------------------- 34. 대형 화분 (말라 죽음)
def o34():
    m = Model('ic_planter_dead', '대형 화분 (말라 죽은 관엽식물)', (2, 2, 2), '테라조 사각 화분 · 마른 흙 · 꺾인 줄기 · 처진 갈색 잎 · 떨어진 잎', seed=134)
    R = random.Random(44)
    terr = deco(concrete((196, 190, 178), 6), dots((120, 110, 96), 7))
    m.box('pot', (3, 0, 3), (29, 13, 29), terr); m.box('lip', (2, 13, 2), (30, 15, 30), concrete((180, 174, 162)))
    m.box('soil', (4, 12, 4), (28, 14.5, 28), deco(flat((70, 52, 36), 10), dots((40, 30, 20), 5)))
    for k in range(5):
        x, z = 16 + R.uniform(-6, 6), 16 + R.uniform(-6, 6); h = R.uniform(10, 16)
        m.box('stem%d' % k, (x - 0.6, 14.5, z - 0.6), (x + 0.6, 14.5 + h, z + 0.6), wood(C("6a5030")))
        for j in range(3):
            a = R.uniform(0, 2 * math.pi); L = R.uniform(4, 8)
            lx, lz = x + math.cos(a) * L / 2, z + math.sin(a) * L / 2; ly = 14.5 + h - j * 4
            m.box('leaf%d_%d' % (k, j), (lx - L / 2 * abs(math.cos(a)) - 1, ly - 2.5, lz - L / 2 * abs(math.sin(a)) - 1), (lx + L / 2 * abs(math.cos(a)) + 1, ly - 1.5, lz + L / 2 * abs(math.sin(a)) + 1), flat(R.choice([C("8a6a30"), C("6a5a2a"), C("9a7a3a")])))
    for k in range(4):
        x, z = R.uniform(0, 32), R.choice([R.uniform(0, 3), R.uniform(29, 32)])
        m.box('fallen%d' % k, (x - 2, 0, z - 1), (x + 2, 0.5, z + 1), flat((140, 110, 50)))
    return m

# ---------------------------------------------------------------- 35. 보급 상자 더미
def o35():
    m = Model('ic_supply_pile', '보급 상자 더미', (2, 2, 2), '나무 상자 · 플라스틱 하드 케이스 · 탄통 · 묶음 끈 · 스텐실', seed=135)
    crate = wood(C("7a6a4a"))
    m.box('c1', (1, 0, 1), (19, 12, 15), crate); m.box('c1b', (0.6, 0, 5), (19.4, 12, 6), metal((60, 60, 60)))
    m.box('c1s', (4, 3, 0.6), (16, 9, 1), deco(flat((122, 106, 74)), lbl('A-7', (230, 220, 180))))
    m.box('c2', (2, 12, 2), (18, 22, 14), wood(C("6a5a3a")))
    m.box('case', (20, 0, 2), (31, 8, 26), deco(paint(C("2a2e30"), 0.04), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (60, 64, 66, 255)) for x in range(w)] if f not in ('up', 'down') else None))
    for z in (6, 20): m.box('latch%d' % z, (19.6, 4, z), (20, 6, z + 3), metal((150, 150, 150)))
    m.box('ammo1', (21, 8, 4), (29, 14, 12), paint(C("4a5a32"), 0.1)); m.box('ammo2', (21, 8, 14), (29, 14, 22), paint(C("4a5a32"), 0.1))
    m.box('c3', (3, 0, 17), (17, 10, 30), wood(C("8a7a52")))
    m.box('strap', (9, 0, 16.6), (11, 10.4, 30.4), flat((40, 40, 40)))
    return m

# ---------------------------------------------------------------- 36. 갤러리 벤치
def o36():
    m = Model('ic_bench', '갤러리 벤치', (1, 4, 1), '주철 다리 3개 · 나무 판 4줄 · 팔걸이 · 앉는 면 위 낙서 없음', seed=136)
    D = 4 * B; iron = paint(C("2a2e30"), 0.08)
    for z in (2, 30, 58):
        m.box('legA%d' % z, (2, 0, z), (4, 7, z + 2), iron); m.box('legB%d' % z, (12, 0, z), (14, 7, z + 2), iron)
        m.box('legT%d' % z, (2, 6, z), (14, 7.5, z + 2), iron)
    for i in range(4): m.box('slat%d' % i, (2 + i * 3.1, 7.5, 1), (4.6 + i * 3.1, 8.8, D - 1), wood(C("a07a4a"), along='y'))
    for z in (0, D - 2):
        m.box('arm%d' % z, (2, 8.8, z), (14, 11, z + 2), iron)
    return m

# ---------------------------------------------------------------- 37. 광고 기둥 (오리지널 그림)
def poster(seed, theme):
    def fn(w, h, face, R):
        Rr = random.Random(seed + hash(face) % 100)
        im = Image.new('RGBA', (w, h), (240, 240, 236, 255)); d = ImageDraw.Draw(im)
        cols = {'sale': [(220, 40, 40), (250, 210, 40)], 'food': [(240, 150, 30), (120, 60, 20)], 'tech': [(30, 60, 140), (80, 200, 240)], 'fashion': [(30, 30, 30), (230, 120, 170)]}[theme]
        d.rectangle((0, 0, w, h * 0.35), fill=cols[0] + (255,))
        d.ellipse((w * 0.2, h * 0.38, w * 0.8, h * 0.8), fill=cols[1] + (255,))
        text_on(im, {'sale': '-50%', 'food': 'FOOD', 'tech': 'TECH', 'fashion': 'NEW'}[theme], (255, 255, 255), (1, 1, w - 1, int(h * 0.33)))
        d.rectangle((0, h - 3, w, h), fill=(40, 40, 40, 255))
        return im
    return fn

def o37():
    m = Model('ic_ad_column', '광고 기둥 (오리지널 광고판)', (2, 2, 6), '네 면 조명 광고판(세일 · 음식 · 전자 · 의류 — 오리지널 그림) · 위 둥근 갓 · 받침', seed=137)
    W, H = 2 * B, 6 * B
    m.box('base', (2, 0, 2), (30, 6, 30), concrete((120, 120, 118)))
    m.box('frame', (4, 6, 4), (28, 84, 28), metal((70, 72, 76)))
    for face, theme, seed in (('north', 'sale', 1), ('south', 'food', 2), ('west', 'tech', 3), ('east', 'fashion', 4)):
        if face == 'north': m.box('p_n', (6, 14, 3.5), (26, 78, 4), per_face(flat((0, 0, 0)), north=poster(seed, theme)))
        if face == 'south': m.box('p_s', (6, 14, 28), (26, 78, 28.5), per_face(flat((0, 0, 0)), south=poster(seed, theme)))
        if face == 'west': m.box('p_w', (3.5, 14, 6), (4, 78, 26), per_face(flat((0, 0, 0)), west=poster(seed, theme)))
        if face == 'east': m.box('p_e', (28, 14, 6), (28.5, 78, 26), per_face(flat((0, 0, 0)), east=poster(seed, theme)))
    m.cyl_y('cap', 16, 16, 84, 88, 15, paint(C("c0392b"), 0.05))
    m.cyl_y('cap2', 16, 16, 88, 92, 10, paint(C("c0392b"), 0.05))
    m.cyl_y('knob', 16, 16, 92, 96, 4, glow(C("ffd040")))
    return m

# ---------------------------------------------------------------- 38. 쓰러진 진열대 잔해
def o38():
    m = Model('ic_fallen_shelf', '쓰러진 진열대 잔해', (3, 2, 1), '옆으로 넘어진 선반(뒷판 · 선반 3) · 쏟아진 상품 · 부러진 가격표 띠', seed=138)
    R = random.Random(48)
    m.box('back', (2, 0, 6), (44, 2, 26), paint(C("d9dcd6"), 0.1))
    for k in range(3): m.box('shelf%d' % k, (4 + k * 13, 2, 6), (6 + k * 13, 12, 26), metal((210, 212, 208)))
    m.box('sideA', (2, 2, 4), (44, 12, 6), paint(C("9aa0a4"), 0.08))
    for k in range(14):
        x, z = R.uniform(0, 46), R.choice([R.uniform(0, 5), R.uniform(26, 31)])
        m.box('item%d' % k, (x, 0, z), (x + R.uniform(2, 4), R.uniform(2, 5), z + R.uniform(2, 3)), flat(R.choice([C("c0392b"), C("2e86c1"), C("f1c40f"), C("27ae60"), C("ecf0f1")])))
    m.box('tag', (10, 0, 28), (30, 1, 30), flat((245, 236, 120)))
    return m

# ---------------------------------------------------------------- 39. 콘크리트 방벽
def o39():
    m = Model('ic_jersey_barrier', '콘크리트 방벽', (4, 2, 2), '저지 방벽 단면(넓은 아래 · 좁은 위) · 들어 올리는 고리 · 이음 홈 · 빗물 얼룩 · 노랑 반사띠', seed=139)
    W = 4 * B; con = deco(concrete((176, 176, 170)), dots((140, 140, 134), 6))
    m.box('foot', (0, 0, 2), (W, 4, 30), con)
    m.box('mid', (0, 4, 7), (W, 10, 25), con)
    m.box('top', (0, 10, 10), (W, 26, 22), con)
    m.box('slope1', (0, 4, 5), (W, 6, 27), con)
    for x in (12, W - 16): m.box('loop%d' % x, (x, 26, 15), (x + 4, 28, 17), rusty())
    m.box('reflect', (8, 18, 9.6), (W - 8, 20, 10), deco(flat((240, 200, 30)), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 20, 255)) for x in range(w) for y in range(h) if (x // 4) % 2 == 0]))
    m.box('drain', (28, 0, 1.8), (36, 3, 2.2), flat((40, 40, 40)))
    return m

# ---------------------------------------------------------------- 40. 몰 안내도 키오스크
def mapface(seed):
    def fn(w, h, face, R):
        Rr = random.Random(seed)
        im = Image.new('RGBA', (w, h), (232, 232, 226, 255)); d = ImageDraw.Draw(im)
        d.rectangle((0, 0, w, 5), fill=(30, 60, 110, 255)); text_on(im, '안내 INFO', (255, 255, 255), (0, 0, w, 5))
        for _ in range(14):
            x, y = Rr.randrange(1, w - 6), Rr.randrange(7, h - 5); d.rectangle((x, y, x + Rr.randint(3, 7), y + Rr.randint(2, 5)), fill=Rr.choice([(240, 150, 140), (150, 190, 230), (170, 220, 160), (240, 220, 130)]) + (255,))
        d.ellipse((w // 2 - 1, h - 9, w // 2 + 1, h - 7), fill=(220, 30, 30, 255))
        return im
    return fn

def o40():
    m = Model('ic_directory_kiosk', '몰 안내도 키오스크', (1, 2, 3), '양면 안내판(층별 지도 그림 · 현재 위치 점) · 금속 틀 · 받침 · 위 조명 띠', seed=140)
    D, H = 2 * B, 3 * B
    fr = metal((180, 182, 186))
    m.box('base', (2, 0, 2), (14, 4, 30), concrete((110, 110, 108)))
    m.box('frame', (5, 4, 3), (11, H - 2, 29), fr)
    m.box('faceW', (4.6, 10, 5), (5, H - 6, 27), per_face(flat((0, 0, 0)), west=mapface(1)))
    m.box('faceE', (11, 10, 5), (11.4, H - 6, 27), per_face(flat((0, 0, 0)), east=mapface(2)))
    m.box('light', (4.5, H - 4, 3), (11.5, H - 2, 29), glow(C("e8f4ff")))
    m.box('top', (4, H - 2, 2), (12, H, 30), fr)
    return m

# ---------------------------------------------------------------- 41. 쓰레기통 · 42. 쇼핑카트
def o41():
    m = Model('ic_trash_bin', '쓰레기통', (1, 1, 1), '원통 철제 몸 · 둥근 뚜껑 · 투입구 · 비닐 · 넘친 쓰레기', seed=141)
    m.cyl_y('body', 8, 8, 0, 11, 5.5, deco(paint(C("3a5a4a"), 0.1), lambda im, w, h, f, R: [im.putpixel((x, y), (30, 44, 36, 255)) for x in range(0, w, 2) for y in range(1, h - 1)] if f not in ('up', 'down') else None))
    m.cyl_y('lid', 8, 8, 11, 13, 6, paint(C("2e4a3c")))
    m.box('mouth', (5, 9, 1.8), (11, 11, 2.6), flat((16, 16, 16)))
    m.box('bag', (6, 13, 6), (10, 15, 10), flat((30, 30, 32)))
    m.box('can', (10, 0, 13), (12, 3, 15), metal((190, 40, 40)))
    m.box('paper', (1, 0, 11), (5, 0.4, 15), flat((230, 228, 220)))
    return m

def o42():
    m = Model('ic_shopping_cart', '버려진 쇼핑카트', (1, 2, 1), '철망 바구니(구멍 뚫림) · 빨간 손잡이 · 바퀴 4 · 아래 짐칸 · 안에 상자 하나', seed=142)
    wire = mesh((170, 174, 180)); fr = metal((176, 180, 186))
    m.box('basket', (2, 6, 4), (14, 14, 26), per_face(wire, up=lambda w, h, f, R: Image.new('RGBA', (w, h), (0, 0, 0, 0))))
    m.box('floor', (2, 6, 4), (14, 6.5, 26), wire)
    for x in (2, 13.4):
        m.box('topr%d' % x, (x, 13.4, 4), (x + 0.6, 14, 26), fr)
    m.box('handle', (1, 14, 27), (15, 15.5, 28), flat((200, 40, 40)))
    m.box('hpost', (2, 9, 26), (14, 14, 27), wire)
    m.box('lower', (3, 2.5, 6), (13, 3, 24), wire)
    for x in (2, 12):
        for z in (6, 24):
            m.box('leg%d%d' % (x, z), (x + 0.5, 1.5, z), (x + 1.5, 6, z + 1), fr)
            m.box('wheel%d%d' % (x, z), (x + 0.4, 0, z - 0.6), (x + 1.6, 1.8, z + 1.6), flat((40, 40, 42)))
    m.box('box', (4, 6.5, 8), (11, 12, 16), cardboard())
    return m

# ---------------------------------------------------------------- 43. 상품 박스 더미 · 44. 팔레트 적재물

def o42s():
    """v13: 표가 카트의 긴 옆면을 앞으로 적은 줄용 — 모양은 o42 와 같음 (앞 = 서쪽 긴 면으로 셈)"""
    m = o42(); m.key = 'ic_shopping_cart_s'; m.title = '버려진 쇼핑카트 (옆면 기준)'; return m

def o43():
    m = Model('ic_box_pile', '상품 박스 더미', (2, 2, 2), '크기 다른 판지 상자 · 테이프 · 라벨 · 찌그러진 위 상자 · 하나는 열림', seed=143)
    R = random.Random(53)
    boxes_stack(m, 'st', 1, 1, 0, 30, 30, 26, R)
    m.box('open', (18, 26, 4), (28, 31, 14), cardboard(C("c0985a")))
    m.box('flap', (18, 31, 4), (28, 31.5, 9), cardboard(C("b88c52")))
    return m

def o44():
    m = Model('ic_pallet_wrap', '팔레트 적재물', (2, 2, 2), '나무 팔레트 · 상자 4단 · 랩 감싸기(반투명) · 모서리 보호대 · 운송장', seed=144)
    R = random.Random(54)
    pallet(m, 'p', 1, 1, 0, 30, 30)
    boxes_stack(m, 'g', 2, 2, 3, 28, 28, 24, R)
    m.box('wrap', (1.6, 4, 1.6), (30.4, 26, 30.4), glass((230, 236, 240), 70))
    for x, z in ((1.2, 1.2), (29.2, 1.2), (1.2, 29.2), (29.2, 29.2)):
        m.box('corner%d%d' % (x, z), (x, 4, z), (x + 1.6, 26, z + 1.6), cardboard(C("8a6a40")))
    m.box('label', (10, 16, 1.0), (20, 22, 1.4), deco(flat((250, 250, 248)), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 20, 255)) for x in range(1, w - 1) for y in range(1, h - 1) if (x * 7 + y) % 3 == 0]))
    return m

# ---------------------------------------------------------------- 45. 컨테이너 (일반)
def o45(): return container('ic_container_grey', '컨테이너 (회색 · 일반)', 12, 'z', C("8a8e90"), 145, '하역장 · 사이트용 기본 컨테이너')

# ---------------------------------------------------------------- 46. 지게차
def o46():
    m = Model('ic_forklift', '지게차', (5, 3, 3), '노랑 몸 · 뒤 균형추 · 머리 보호 철틀 · 마스트(체인) · 포크 2 · 앞뒤 바퀴 · 좌석 · 핸들 · 경광등', seed=146)
    yel = paint(C("e8b020"), 0.1); blk = paint(C("2a2a2c"), 0.06)
    # 앞 = 북(포크), 길이 방향 z 가 아니라 x 5칸 → 포크가 서쪽(-x)을 향하게
    m.box('chassis', (22, 4, 8), (70, 14, 40), yel)
    m.box('cw', (62, 4, 6), (80, 24, 42), blk)
    m.box('seat', (48, 14, 16), (58, 17, 32), fabric(C("2a2a2c"))); m.box('seatback', (56, 17, 16), (59, 26, 32), fabric(C("2a2a2c")))
    m.box('dash', (30, 14, 12), (38, 22, 36), yel)
    m.box('wheel', (38, 22, 21), (40, 26, 27), flat((30, 30, 30)))
    m.box('col', (36, 20, 23), (39, 23, 25), flat((40, 40, 40)))
    for z in (8, 38):
        m.box('guardF%d' % z, (30, 14, z), (32, 44, z + 2), blk); m.box('guardB%d' % z, (62, 24, z), (64, 44, z + 2), blk)
    m.box('roof', (30, 44, 8), (64, 46, 40), deco(blk, lambda im, w, h, f, R: [im.putpixel((x, y), (60, 60, 64, 255)) for x in range(0, w, 3) for y in range(h)] if f == 'up' else None))
    m.box('beacon', (60, 46, 22), (64, 49, 26), glow(C("ffa020")))
    for z in (10, 34):
        m.box('mast%d' % z, (16, 2, z), (20, 46, z + 4), blk)
        m.box('chain%d' % z, (19.5, 4, z + 1), (20.5, 44, z + 3), metal((90, 90, 90)))
    m.box('carriage', (12, 6, 10), (16, 20, 38), blk)
    for z in (14, 30):
        m.box('forkV%d' % z, (10, 2, z), (12, 18, z + 4), metal((80, 80, 84)))
        m.box('fork%d' % z, (-14, 0, z), (12, 2, z + 4), metal((90, 90, 94)))
    for x, r in ((26, 7), (68, 6)):
        for z0, z1 in ((4, 10), (38, 44)):
            m.cyl_z('tire%d_%d' % (x, z0), z0, z1, x, r, r, flat((26, 26, 28)))
    m.box('decal', (40, 6, 7.6), (60, 12, 8), flat((20, 20, 20)))
    return m

# ---------------------------------------------------------------- 47. 드럼통 · 48. 쓰레기 더미
def o47():
    m = Model('ic_drum', '드럼통', (1, 1, 2), '200L 철 드럼 · 둘레 골 2줄 · 뚜껑 마개 2 · 녹 · 흘러내린 자국', seed=147)
    blue = deco(paint(C("2a5a9a"), 0.2), lambda im, w, h, f, R: [im.putpixel((x, y), (130, 80, 40, 255)) for x in range(w) for y in range(h) if R.random() < 0.03 + 0.1 * (y / h) ** 3] if f not in ('up', 'down') else None)
    m.cyl_y('body', 8, 8, 0, 27, 6.5, blue)
    for y in (9, 18): m.cyl_y('rib%d' % y, 8, 8, y, y + 1, 6.9, paint(C("244e88"), 0.2))
    m.cyl_y('rimT', 8, 8, 27, 28, 6.8, metal((90, 90, 96)))
    m.box('bung1', (5, 28, 5), (7, 28.6, 7), metal((150, 150, 150))); m.box('bung2', (9.5, 28, 9.5), (10.5, 28.4, 10.5), metal((150, 150, 150)))
    m.box('drip', (2.8, 12, 6), (3.2, 27, 8), flat((40, 36, 30)))
    return m

def o48():
    m = Model('ic_trash_pile', '쓰레기 더미', (2, 2, 1), '검은 봉투 무더기 · 터진 봉투 · 캔 · 종이 · 상자 조각', seed=148)
    R = random.Random(58)
    for k in range(7):
        x, z = R.uniform(2, 22), R.uniform(2, 22); s = R.uniform(5, 9)
        m.box('bag%d' % k, (x, 0 if k < 5 else 5, z), (x + s, (0 if k < 5 else 5) + s * 0.8, z + s * 0.9), deco(flat((26, 26, 28), 6), lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), (70, 70, 74, 255)) for _ in range(w * h // 8)]))
        m.box('knot%d' % k, (x + s / 2 - 1, (0 if k < 5 else 5) + s * 0.8, z + s / 2 - 1), (x + s / 2 + 1, (0 if k < 5 else 5) + s * 0.8 + 1.5, z + s / 2 + 1), flat((26, 26, 28)))
    for k in range(10):
        x, z = R.uniform(0, 30), R.uniform(0, 30)
        m.box('bit%d' % k, (x, 0, z), (x + R.uniform(1, 3), R.uniform(0.4, 2), z + R.uniform(1, 3)), flat(R.choice([(230, 228, 220), (190, 40, 40), (180, 180, 186), (176, 136, 88)])))
    return m

# ---------------------------------------------------------------- 49. 계산 카운터 · 50. 네온 간판
def o49():
    m = Model('ic_shop_counter', '계산 카운터', (1, 3, 2), '나무 상판 · 앞 패널 · 금전등록기 · 카드 단말 · 영수증 · 아래 선반 (손님 = 서쪽)', seed=149)
    D = 3 * B
    m.box('body', (2, 0, 1), (16, 15, D - 1), deco(paint(C("e0dcd0"), 0.06), lambda im, w, h, f, R: [im.putpixel((x, y), (180, 176, 166, 255)) for x in range(w) for y in range(h) if y % 5 == 0] if f == 'west' else None))
    m.box('top', (0, 15, 0), (16, 16.5, D), wood(C("8a6a44")))
    m.box('kick', (2.5, 0, 1.5), (3, 2, D - 1.5), flat((40, 40, 40)))
    m.box('reg', (8, 16.5, 4), (15, 20, 14), paint(C("2a2a2e"))); m.box('scr', (8.5, 20, 6), (9.5, 25, 12), deco(flat((40, 50, 60)), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 110, 150, 255)) for x in range(1, w - 1) for y in range(1, h - 1)]))
    m.box('term', (4, 16.5, 18), (7, 19, 22), flat((30, 30, 34)))
    m.box('rcpt', (6, 16.5, 26), (12, 16.8, 30), flat((240, 240, 236)))
    m.box('bagroll', (10, 16.5, 36), (14, 20, 44), flat((235, 235, 230)))
    return m

def o50():
    m = Model('ic_neon_sign', '네온 간판 (벽걸이 · 오리지널)', (1, 6, 3), '검은 바탕 상자 · 테두리 네온 관 · 가운데 글자 자리(가게 이름은 구조물 단계에서) · 받침 쇠 — 색 4가지', seed=150)
    D, H = 6 * B, 3 * B
    m.box('back', (12, 4, 2), (16, H - 4, D - 2), paint(C("1e1e22"), 0.04))
    m.box('panel', (11.6, 8, 6), (12, H - 8, D - 6), flat((30, 30, 34)))
    neon = glow(C("ff4fd8"))
    m.box('tubeT', (10.5, H - 7, 5), (11.5, H - 6, D - 5), neon); m.box('tubeB', (10.5, 6, 5), (11.5, 7, D - 5), neon)
    m.box('tubeL', (10.5, 6, 5), (11.5, H - 6, 6), neon); m.box('tubeR', (10.5, 6, D - 6), (11.5, H - 6, D - 5), neon)
    FONT = {'S': ['01111', '10000', '10000', '01110', '00001', '00001', '11110'], 'H': ['10001', '10001', '10001', '11111', '10001', '10001', '10001'],
            'O': ['01110', '10001', '10001', '10001', '10001', '10001', '01110'], 'P': ['11110', '10001', '10001', '11110', '10000', '10000', '10000']}
    px = 2.4; z0 = 16                                                    # 네온 글자 'SHOP' (가게 이름은 구조물 단계에서 같은 방식으로)
    for li, ch in enumerate('SHOP'):
        for r, row in enumerate(FONT[ch]):
            for c, v in enumerate(row):
                if v == '1':
                    zz = z0 + li * 17 + c * px                          # 앞 = 서쪽: 보는 쪽에서 왼→오 = z 작은 쪽→큰 쪽
                    yy = H - 12 - r * px
                    m.box('g%s%d%d%d' % (ch, li, r, c), (10.8, yy - px, zz), (11.6, yy, zz + px), glow(C("ffd0f4")))
    for z in (10, D - 12): m.box('bracket%d' % z, (14, H - 4, z), (16, H, z + 2), metal((80, 80, 84)))
    return m

OBJS = [(21, o21), (22, o22), (23, o23), (24, o24), (25, o25), (26, o26), (27, o27), (28, o28), (29, o29), (30, o30),
        (31, o31), (32, o32), (33, o33), (34, o34), (35, o35), (36, o36), (37, o37), (38, o38), (39, o39), (40, o40),
        (41, o41), (42, o42), (42, o42s), (43, o43), (44, o44), (45, o45), (46, o46), (47, o47), (48, o48), (49, o49), (50, o50)]

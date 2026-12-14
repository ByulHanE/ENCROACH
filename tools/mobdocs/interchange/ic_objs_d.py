"""인터체인지 오브젝트 80~103 (발전소 · 사이트 · 옥상)."""
from ic_core import *
from ic_objs_a import boxes_stack, sandbags, mesh, B
from ic_objs_b import lbl, dots, vehicle
from ic_objs_c import Wall

STEEL = (120, 124, 128)
def grating():
    return deco(metal((110, 112, 116), 6, False), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 44, 255)) for x in range(1, w, 3) for y in range(1, h, 3)] if f in ('up', 'down') else None)
def yel_rail(): return paint(C("d8a020"), 0.08)

def lattice_leg(m, name, x, z, y0, y1, r, mat):
    m.box(name, (x - r, y0, z - r), (x + r, y1, z + r), mat)

# ---------------------------------------------------------------- 80. 굴뚝 (은색 · 철골 틀)
def o80():
    m = Model('ic_chimney', '굴뚝 (은색 · 철골 틀)', (3, 3, 40), '은색 원통 굴뚝 · 네 기둥 철골 틀(가로 띠 · 가새) · 사다리 · 쉼터 발판 3 · 위 빨강/흰 경고 띠 · 그을린 꼭대기 · 2개 나란히 놓음', seed=180)
    W, H = 48, 40 * B; c = 24
    silver = deco(metal((196, 200, 204), 10), lambda im, w, h, f, R: [im.putpixel((x, y), (150, 154, 158, 255)) for x in range(w) for y in range(0, h, 24)] if f not in ('up', 'down') else None)
    m.cyl_y('stack', c, c, 0, H - 40, 13, silver)
    m.cyl_y('band_r1', c, c, H - 40, H - 28, 13.3, paint(C("c0392b"), 0.05))
    m.cyl_y('band_w', c, c, H - 28, H - 16, 13.3, paint(C("ecf0f1"), 0.05))
    m.cyl_y('band_r2', c, c, H - 16, H - 4, 13.3, paint(C("c0392b"), 0.05))
    m.cyl_y('top', c, c, H - 4, H, 14, deco(flat((40, 38, 36), 10), dots((20, 20, 20), 3)))
    m.cyl_y('base', c, c, 0, 8, 18, concrete((150, 150, 146)))
    st = paint(C("6a7078"), 0.06)
    for x, z in ((2, 2), (44, 2), (2, 44), (44, 44)):
        lattice_leg(m, 'leg%d%d' % (x, z), x + 1, z + 1, 0, H - 48, 1.6, st)
    for i in range(1, 19):
        y = i * 32
        if y > H - 50: break
        for nm, f, t in (('n', (2, y, 2), (46, y + 2, 4)), ('s', (2, y, 44), (46, y + 2, 46)), ('w', (2, y, 2), (4, y + 2, 46)), ('e', (44, y, 2), (46, y + 2, 46))):
            m.box('ring%d%s' % (i, nm), f, t, st)
        for k in range(4):                                                # 가새 (계단식 사선)
            for j in range(4):
                yy = y - 32 + j * 8 + 4
                if k == 0: m.box('br%d_%d_%d' % (i, k, j), (4 + j * 10, yy, 2.4), (8 + j * 10, yy + 2, 3.6), st)
                if k == 1: m.box('br%d_%d_%d' % (i, k, j), (42 - j * 10, yy, 44.4), (46 - j * 10, yy + 2, 45.6), st)
                if k == 2: m.box('br%d_%d_%d' % (i, k, j), (2.4, yy, 4 + j * 10), (3.6, yy + 2, 8 + j * 10), st)
                if k == 3: m.box('br%d_%d_%d' % (i, k, j), (44.4, yy, 42 - j * 10), (45.6, yy + 2, 46 - j * 10), st)
    for y in (160, 320, 480):                                             # 발판
        m.box('plat%d' % y, (-2, y, -2), (50, y + 1.5, 50), grating())
        m.box('platrail%d' % y, (-2, y + 12, -2), (50, y + 13, -1), yel_rail())
    m.box('ladderL', (20, 0, -4), (21, H - 50, -3), st); m.box('ladderR', (27, 0, -4), (28, H - 50, -3), st)
    for y in range(4, H - 52, 6): m.box('rung%d' % y, (21, y, -4), (27, y + 0.8, -3), st)
    m.box('light', (c - 2, H, c - 2), (c + 2, H + 3, c + 2), glow(C("ff3020")))
    return m

# ---------------------------------------------------------------- 81. 발전기 유닛 (상표 없음)
def hexplate():
    def fn(w, h, face, R):
        a = np.zeros((h, w, 3), np.float32); a[:] = (96, 98, 100)
        for y in range(h):
            for x in range(w):
                if (y % 6 == 0 and (x // 3) % 2 == 0) or (y % 6 == 3 and (x // 3) % 2 == 1) or (x % 3 == 0 and y % 6 in (1, 2, 4, 5) and ((x // 3 + (y % 6 > 3)) % 2 == 0)): a[y, x] = (70, 72, 74)
        return Image.fromarray(np.clip(a + np.random.RandomState(1).uniform(-6, 6, (h, w, 1)), 0, 255).astype(np.uint8), 'RGB').convert('RGBA')
    return fn

def o81():
    m = Model('ic_generator', '발전기 유닛 (상표 없음)', (5, 3, 3), '육각 철판 바닥 · 받침 틀 · 엔진(실린더 헤드 줄) · 냉각기 그릴 · 발전기 원통 · 제어함(계기) · 배기관 · 연료관 · 경고판', seed=181)
    W, D, H = 80, 48, 48
    green = paint(C("3c6a4a"), 0.08)
    m.box('floor', (0, 0, 0), (W, 1, D), per_face(metal((96, 98, 100)), up=hexplate()))
    m.box('skid', (4, 1, 8), (W - 4, 5, D - 8), paint(C("2a2a2c"), 0.05))
    m.box('engine', (24, 5, 12), (56, 26, 36), green)
    for k in range(6): m.box('head%d' % k, (26 + k * 5, 26, 16), (30 + k * 5, 30, 32), paint(C("2f5a3c"), 0.06))
    m.box('valvecover', (25, 30, 20), (55, 32, 28), metal((170, 170, 174)))
    m.box('radiator', (56, 5, 10), (70, 34, 38), deco(green, lambda im, w, h, f, R: [im.putpixel((x, y), (20, 30, 24, 255)) for x in range(1, w - 1) for y in range(2, h - 2, 2)] if f == 'east' else None))
    m.box('fanguard', (70, 10, 14), (71, 30, 34), mesh((60, 60, 64)))
    m.cyl_x('alt', 6, 24, 18, 24, 11, paint(C("2f5a3c"), 0.06))
    m.box('alt_box', (10, 29, 18), (20, 35, 30), paint(C("2a2a2c")))
    m.box('ctrl', (6, 5, 38), (22, 32, 46), paint(C("d0d0cc"), 0.05))
    for k in range(3): m.cyl_z('gauge%d' % k, 46, 46.6, 10 + k * 5, 26, 1.8, glow(C("f0f0e0")))
    m.box('estop', (12, 14, 46), (16, 18, 47), flat((220, 30, 30)))
    m.cyl_y('exhaust', 40, 30, 32, 46, 2.5, rusty())
    m.box('muffler', (34, 34, 26), (50, 40, 34), rusty())
    m.box('fuel', (26, 1, 38), (54, 9, 46), paint(C("8a2a2a"), 0.1))
    m.box('fuelline', (30, 9, 37), (31, 14, 38), metal((60, 60, 60)))
    m.box('warn', (40, 16, 11.6), (52, 22, 12), deco(flat((250, 214, 40)), lbl('⚡ 고전압', (20, 20, 20))))
    return m

# ---------------------------------------------------------------- 82. 세로형 펌프 + 모터
def o82():
    m = Model('ic_vertical_pump', '세로형 펌프 + 모터', (2, 2, 4), '받침판 · 펌프 몸(소용돌이 집) · 들고 나는 관(플랜지 볼트) · 밸브 바퀴 · 이음 덮개 · 세로 모터(냉각 날개) · 단자함', seed=182)
    blue = paint(C("2a5a9a"), 0.1)
    m.box('base', (2, 0, 2), (30, 3, 30), paint(C("3a3a3e")))
    m.cyl_y('casing', 16, 16, 3, 18, 10, blue)
    m.cyl_x('inlet', 0, 8, 10, 16, 5, blue); m.cyl_x('inlet_fl', 0, 1.5, 10, 16, 6.5, metal((90, 90, 94)))
    m.cyl_z('outlet', 24, 32, 16, 14, 4.5, blue); m.cyl_z('outlet_fl', 30.5, 32, 16, 14, 6, metal((90, 90, 94)))
    m.box('valve_stem', (15.5, 14, 28), (16.5, 24, 29), metal((90, 90, 94)))
    m.cyl_z('valve_wheel', 28, 29, 16, 25, 4, paint(C("c0392b")))
    m.box('guard', (11, 18, 11), (21, 28, 21), deco(paint(C("e8b020"), 0.1), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 40, 255)) for x in range(0, w, 2) for y in range(0, h, 2)] if f not in ('up', 'down') else None))
    fins = deco(paint(C("2a5a9a"), 0.08), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 40, 70, 255)) for x in range(0, w, 2) for y in range(h)] if f not in ('up', 'down') else None)
    m.cyl_y('motor', 16, 16, 28, 56, 9, fins)
    m.cyl_y('motor_cap', 16, 16, 56, 62, 8, paint(C("1e3a6a"), 0.06))
    m.box('fancover', (10, 62, 10), (22, 64, 22), mesh((40, 40, 44)))
    m.box('term', (24, 38, 13), (30, 46, 19), paint(C("1e3a6a"))); m.box('conduit', (29, 46, 15), (31, 64, 17), metal((150, 150, 150)))
    m.box('plate', (13, 44, 6.8), (19, 48, 7.2), flat((220, 220, 216)))
    return m

# ---------------------------------------------------------------- 83. 계기판 제어함 줄
def o83():
    m = Model('ic_control_panels', '계기판 제어함 줄', (14, 1, 3), '회색 함 7개 · 둥근 계기 · 표시등 · 돌림 스위치 · 계통도 줄무늬 · 이름 띠 · 위 전선관', seed=183)
    w = Wall(m, 'north'); L = 14 * B; H = 3 * B
    R = random.Random(83)
    for i in range(7):
        a0 = i * 32 + 0.5; a1 = a0 + 31
        w.box('cab%d' % i, a0, a1, 0, H - 4, 0, 13, paint(C("b8bcb8"), 0.05))
        w.box('slope%d' % i, a0, a1, 22, 26, 13, 15, paint(C("a8aca8"), 0.05))
        for k in range(3):
            w.box('g%d_%d' % (i, k), a0 + 4 + k * 9, a0 + 10 + k * 9, 30, 36, 13, 13.4, deco(flat((240, 240, 232)), lambda im, w_, h, f, R: ([im.putpixel((x, 0), (40, 40, 40, 255)) for x in range(w_)], im.putpixel((w_ // 2, h // 2), (200, 30, 30, 255)), im.putpixel((w_ // 2 + 1, h // 2 - 1), (200, 30, 30, 255)))))
        for k in range(5): w.box('l%d_%d' % (i, k), a0 + 4 + k * 5, a0 + 6 + k * 5, 39, 41, 13, 13.4, glow(R.choice([C("ff3030"), C("30e050"), C("ffd030")])) if R.random() < 0.4 else flat((60, 60, 60)))
        for k in range(4): w.box('sw%d_%d' % (i, k), a0 + 5 + k * 6, a0 + 8 + k * 6, 23, 25, 15, 17, flat((30, 30, 32)))
        w.box('mimic%d' % i, a0 + 3, a1 - 3, 8, 18, 13, 13.3, deco(flat((200, 204, 200)), lambda im, w_, h, f, R: ([im.putpixel((x, h // 2), (40, 90, 180, 255)) for x in range(w_)], [im.putpixel((w_ // 3, y), (40, 90, 180, 255)) for y in range(h)], [im.putpixel((2 * w_ // 3, y), (200, 60, 40, 255)) for y in range(h // 2)])))
        w.box('name%d' % i, a0 + 4, a1 - 4, 41.5, 43.5, 13, 13.3, deco(flat((250, 250, 245)), lambda im, w_, h, f, R: [im.putpixel((x, 1), (20, 20, 20, 255)) for x in range(1, w_ - 1) if x % 3]))
    w.box('conduit', 0, L, H - 4, H, 2, 10, metal((150, 152, 156)))
    return m

# ---------------------------------------------------------------- 84. 가로 탱크 (녹슨)
def o84():
    m = Model('ic_horizontal_tank', '가로 탱크 (녹슨)', (8, 3, 3), '눕힌 원통 · 둥근 끝 · 받침대 2 · 맨홀 · 사다리 · 위 난간 · 관 · 밸브 · 녹 흘림', seed=184)
    W = 8 * B
    tank = deco(paint(C("8a8e88"), 0.15), lambda im, w, h, f, R: [im.putpixel((x, y), (130, 76, 40, 255)) for x in range(w) for y in range(h) if R.random() < 0.06 + 0.12 * (y / h)] if f not in ('up', 'down') else None)
    m.cyl_x('body', 6, W - 6, 26, 24, 20, tank)
    m.cyl_x('endW', 2, 6, 26, 24, 16, tank); m.cyl_x('endE', W - 6, W - 2, 26, 24, 16, tank)
    for x in (22, W - 30):
        m.box('saddle%d' % x, (x, 0, 6), (x + 8, 14, 42), concrete((140, 140, 136)))
        m.box('strap%d' % x, (x + 2, 14, 4), (x + 6, 46, 6), rusty()); m.box('strapB%d' % x, (x + 2, 14, 42), (x + 6, 46, 44), rusty())
    m.cyl_y('manhole', 64, 24, 45, 48, 5, rusty())
    m.box('ladderL', (40, 0, 3), (41, 46, 4), rusty()); m.box('ladderR', (46, 0, 3), (47, 46, 4), rusty())
    for y in range(3, 45, 5): m.box('rung%d' % y, (41, y, 3), (46, y + 0.8, 4), rusty())
    m.box('rail', (40, 54, 14), (88, 55, 15), yel_rail())
    for x in (40, 64, 88): m.box('railp%d' % x, (x, 45, 14), (x + 1, 55, 15), yel_rail())
    m.cyl_x('pipe', W - 2, W + 0, 12, 24, 3, metal((90, 90, 94)))
    m.cyl_y('pipeV', 10, 24, 0, 10, 2.5, metal((90, 90, 94)))
    m.cyl_z('valve', 22, 23, 10, 12, 4, paint(C("c0392b")))
    return m

# ---------------------------------------------------------------- 85. 전력 복구 레버 패널
def o85():
    m = Model('ic_power_lever', '★ 전력 복구 레버 패널', (1, 3, 3), '벽걸이 철함 · 큰 레버(빨강 손잡이 · 내린 상태) · 빨간 표시등 · 위/아래 표시 · 경고판 · 전선관 (올린 상태는 따로)', seed=185)
    w = Wall(m, 'west'); L = 3 * B; H = 3 * B
    w.box('box', 6, L - 6, 6, H - 4, 0, 8, paint(C("6a7078"), 0.06))
    w.box('door_fr', 6, L - 6, 6, H - 4, 8, 8.4, deco(paint(C("7a8088"), 0.04), lambda im, w_, h, f, R: ImageDraw.Draw(im).rectangle((1, 1, w_ - 2, h - 2), outline=(60, 64, 70, 255))))
    w.box('slot', L / 2 - 1.5, L / 2 + 1.5, 12, 34, 8.4, 8.8, flat((20, 20, 22)))
    w.box('pivot', L / 2 - 3, L / 2 + 3, 22, 26, 8.4, 11, metal((150, 150, 150)))
    w.box('arm', L / 2 - 1, L / 2 + 1, 12, 24, 10, 12, metal((180, 180, 184)))
    w.box('grip', L / 2 - 3, L / 2 + 3, 10, 14, 10, 15, flat((200, 30, 30)))
    w.box('lamp', L / 2 - 2.5, L / 2 + 2.5, 37, 41, 8.4, 10.5, glow(C("ff3020")))
    w.box('up', L / 2 + 5, L / 2 + 12, 30, 34, 8.4, 8.6, deco(flat((40, 140, 60)), lbl('ON', (255, 255, 255), ('west',))))
    w.box('dn', L / 2 + 5, L / 2 + 12, 12, 16, 8.4, 8.6, deco(flat((180, 40, 40)), lbl('OFF', (255, 255, 255), ('west',))))
    w.box('warn', 8, 16, 26, 34, 8.4, 8.6, deco(flat((250, 214, 40)), lbl('⚡', (20, 20, 20), ('west',))))
    w.box('conduit', L / 2 - 2, L / 2 + 2, H - 4, H, 2, 6, metal((150, 150, 150)))
    return m

# ---------------------------------------------------------------- 86. 중2층 철제 복도 + 난간
def o86():
    m = Model('ic_catwalk', '중2층 철제 복도 + 난간', (34, 2, 1), '구멍 발판 · 발끝막이 · 양쪽 난간(기둥 · 손잡이 · 중간 줄) · 아래 받침 까치발 (y+7 에 놓음)', seed=186)
    W = 34 * B; D = 32
    m.box('deck', (0, 0, 0), (W, 1.5, D), grating())
    m.box('toeN', (0, 1.5, 0), (W, 3.5, 0.6), paint(C("d8a020"), 0.08)); m.box('toeS', (0, 1.5, D - 0.6), (W, 3.5, D), paint(C("d8a020"), 0.08))
    for z0 in (0, D - 1.2):
        m.box('top%d' % z0, (0, 15, z0), (W, 16, z0 + 1.2), yel_rail())
        m.box('mid%d' % z0, (0, 8, z0 + 0.2), (W, 9, z0 + 1)
              , yel_rail())
        for x in range(0, W, 32): m.box('post%d_%d' % (z0, x), (x, 1.5, z0), (x + 1.2, 15, z0 + 1.2), yel_rail())
    for x in range(8, W, 64):
        m.box('beam%d' % x, (x, -0.01 - 0.0, 0), (x + 2, 0.01, D), metal(STEEL))
    m.box('stringerN', (0, -2, 1), (W, 0, 3), paint(C("5a6068"))); m.box('stringerS', (0, -2, D - 3), (W, 0, D - 1), paint(C("5a6068")))
    m.views = ((-30, 30), (150, 30))
    return m

# ---------------------------------------------------------------- 87. 철제 계단 (실내)
def o87():
    m = Model('ic_steel_stairs', '철제 계단 (실내)', (3, 8, 7), '옆판 2 · 구멍 발판 14단 · 양쪽 난간 · 위 발판 · 아래 받침 (북쪽으로 오름)', seed=187)
    W, D, H = 48, 128, 112
    n = 14; run = (D - 16) / n; rise = H / n
    st = paint(C("5a6068"), 0.06)
    for i in range(n):
        z1 = D - i * run; z0 = z1 - run
        m.box('tread%d' % i, (3, (i + 1) * rise - 1.5, z0), (W - 3, (i + 1) * rise, z1), grating())
        for x in (0, W - 3):
            m.box('str%d_%d' % (x, i), (x, max(0, (i + 1) * rise - 8), z0), (x + 3, (i + 1) * rise + 1, z1), st)
            if i % 2 == 0: m.box('rp%d_%d' % (x, i), (x + 1, (i + 1) * rise, z0 + run / 2), (x + 2, (i + 1) * rise + 15, z0 + run / 2 + 1), yel_rail())
            m.box('hr%d_%d' % (x, i), (x + 0.8, (i + 1) * rise + 14, z0), (x + 2.2, (i + 1) * rise + 15.5, z1), yel_rail())
    m.box('landing', (0, H - 1.5, 0), (W, H, 16), grating())
    m.box('landing_beam', (0, H - 4, 0), (W, H - 1.5, 2), st)
    return m

# ---------------------------------------------------------------- 88. 사무 책상 + 모니터 · 89. 소파 · 90. 철제 선반
def o88():
    m = Model('ic_office_desk_pc', '사무 책상 + 모니터', (4, 2, 1), '낮은 철 책상 · 작은 모니터(꺼진 화면) · 키보드 · 마우스 · 서류철 · 머그 · 전화 · 아래 PC 본체', seed=188)
    W, D = 64, 32
    top = paint(C("8a8e92"), 0.05)
    m.box('top', (0, 9, 1), (W, 10.5, D - 1), wood(C("9a8a70")))
    for x in (1, W - 3):
        m.box('legF%d' % x, (x, 0, 2), (x + 2, 9, 4), top); m.box('legB%d' % x, (x, 0, D - 4), (x + 2, 9, D - 2), top)
    m.box('pc', (W - 12, 0, 8), (W - 4, 9, 26), paint(C("2a2a2e"))); m.box('pc_led', (W - 10, 7, 7.6), (W - 9, 8, 8), glow(C("30e050")))
    m.box('mon_base', (24, 10.5, 18), (32, 11, 24), flat((30, 30, 32)))
    m.box('mon_neck', (27, 11, 21), (29, 12, 22), flat((30, 30, 32)))
    m.box('mon', (18, 12, 20), (38, 16, 22), per_face(flat((30, 30, 32)), north=flat((14, 16, 20))))
    m.box('kb', (20, 10.5, 6), (36, 11.2, 11), deco(flat((50, 50, 54)), lambda im, w, h, f, R: [im.putpixel((x, y), (90, 90, 96, 255)) for x in range(0, w, 2) for y in range(0, h, 2)] if f == 'up' else None))
    m.box('mouse', (39, 10.5, 7), (41, 11.3, 10), flat((40, 40, 44)))
    m.box('folders', (4, 10.5, 16), (16, 14, 28), deco(flat((60, 90, 160)), lambda im, w, h, f, R: [im.putpixel((x, y), (230, 230, 226, 255)) for x in range(w) for y in range(0, h, 2)] if f in ('north', 'west', 'east') else None))
    m.box('mug', (44, 10.5, 16), (47, 14, 19), flat((240, 240, 236)))
    m.box('phone', (50, 10.5, 6), (56, 12, 12), flat((40, 40, 44)))
    return m

def o89():
    m = Model('ic_red_sofa', '진빨강 소파', (5, 2, 1), '나무 다리 · 받침 · 앉는 방석 3 · 등 방석 3 · 팔걸이 2 · 해진 자국', seed=189)
    W, D = 80, 32
    red = deco(fabric(C("7a1018")), dots((100, 30, 36), 8))
    m.box('base', (2, 2, 4), (W - 2, 7, D - 2), red)
    for k in range(3):
        m.box('seat%d' % k, (8 + k * 21.3, 7, 4), (8 + (k + 1) * 21.3 - 0.6, 10, D - 10), red)
        m.box('back%d' % k, (8 + k * 21.3, 7, D - 10), (8 + (k + 1) * 21.3 - 0.6, 16, D - 4), red)
    m.box('backframe', (2, 2, D - 4), (W - 2, 16, D - 1), red)
    for x0 in (2, W - 8): m.box('arm%d' % x0, (x0, 2, 4), (x0 + 6, 13, D - 1), red)
    for x, z in ((3, 5), (W - 5, 5), (3, D - 4), (W - 5, D - 4)): m.box('foot%d%d' % (x, z), (x, 0, z), (x + 2, 2, z + 2), wood(C("3a2a1a")))
    m.box('tear', (30, 10, 10), (36, 10.2, 14), flat((200, 190, 160)))
    return m

def o90():
    m = Model('ic_steel_shelf', '철제 선반', (4, 1, 3), '볼트 조립 철 선반 4단 · 공구 상자 · 부품 통 · 전선 뭉치 · 상자', seed=190)
    W, H = 64, 48
    R = random.Random(90)
    st = paint(C("7a8088"), 0.08)
    for x in (0, W - 2):
        for z in (0, 14): m.box('post%d%d' % (x, z), (x, 0, z), (x + 2, H, z + 2), deco(st, lambda im, w, h, f, R: [im.putpixel((0, y), (40, 40, 44, 255)) for y in range(1, h, 3)]))
    for k, y in enumerate((2, 15, 28, 41)):
        m.box('sh%d' % k, (0, y, 0), (W, y + 1, 16), st)
        if k == 0: m.box('tool%d' % k, (4, y + 1, 3), (22, y + 8, 13), paint(C("c0392b"), 0.05)); m.box('cable%d' % k, (30, y + 1, 3), (44, y + 5, 13), flat((30, 30, 30)))
        elif k == 1:
            for j in range(6): m.box('bin%d_%d' % (k, j), (2 + j * 10, y + 1, 4), (10 + j * 10, y + 6, 14), paint(R.choice([C("2e86c1"), C("f1c40f"), C("27ae60")]), 0.05))
        else: boxes_stack(m, 'bx%d' % k, 2, 2, y + 1, W - 4, 12, 10, R)
    return m

# ---------------------------------------------------------------- 91. 대형 변압기
def o91():
    m = Model('ic_transformer', '대형 변압기', (6, 4, 5), '몸 탱크 · 양옆 냉각 날개 줄 · 위 부싱(애자 겹판) 6 · 보존 탱크 · 받침 레일 · 경고판 · 접지선 · 녹', seed=191)
    W, D, H = 96, 64, 80
    body = paint(C("6a7a6a"), 0.12)
    m.box('rail1', (6, 0, 10), (W - 6, 4, 16), metal((60, 60, 62))); m.box('rail2', (6, 0, D - 16), (W - 6, 4, D - 10), metal((60, 60, 62)))
    m.box('tank', (16, 4, 14), (W - 16, 52, D - 14), body)
    m.box('lid', (14, 52, 12), (W - 14, 55, D - 12), paint(C("5a6a5a"), 0.1))
    for side, z0 in (('N', 2), ('S', D - 14)):
        for k in range(14):
            x = 18 + k * 4.4
            m.box('fin%s%d' % (side, k), (x, 8, z0), (x + 1.4, 48, z0 + 12), body)
        m.box('hdr%s' % side, (16, 48, z0 + 4), (W - 16, 50, z0 + 8), body)
    for k in range(3):
        for row, z in ((0, 24), (1, 40)):
            x = 30 + k * 18
            for j in range(5):
                m.cyl_y('bush%d%d_%d' % (k, row, j), x, z, 55 + j * 3.6, 55 + j * 3.6 + 2.4, 3.6 - (j % 2) * 0.8, flat((140, 90, 60) if row == 0 else (230, 230, 226)))
            m.box('term%d%d' % (k, row), (x - 1, 73, z - 1), (x + 1, 76, z + 1), metal((180, 160, 100)))
    m.cyl_x('cons', 20, 44, 68, 52, 6, body)
    m.box('cons_leg', (30, 55, 50), (32, 62, 52), body)
    m.box('warn', (40, 28, 13.6), (56, 40, 14), deco(flat((250, 214, 40)), lbl('⚡', (20, 20, 20))))
    m.box('ground', (W - 18, 4, 13), (W - 17, 20, 14), metal((180, 140, 60)))
    return m

# ---------------------------------------------------------------- 92. 철골 송전 갠트리
def o92():
    m = Model('ic_gantry', '철골 송전 갠트리', (27, 1, 10), '양 끝 격자 탑 · 위 격자 보 · 애자 줄 3 · 늘어진 전선 · 경고판', seed=192)
    W, H = 27 * B, 10 * B
    st = metal((150, 154, 158), 8)
    for x0 in (0, W - 16):
        for x in (x0, x0 + 13):
            m.box('leg%d' % x, (x, 0, 6.5), (x + 3, H, 9.5), st)
        for y in range(0, H, 20):
            m.box('h%d_%d' % (x0, y), (x0, y, 7), (x0 + 16, y + 1.5, 9), st)
            for j in range(4): m.box('d%d_%d_%d' % (x0, y, j), (x0 + 1 + j * 3.5, y + 2 + j * 4.5, 7.2), (x0 + 4 + j * 3.5, y + 4 + j * 4.5, 8.8), st)
        m.box('foot%d' % x0, (x0 - 2, 0, 2), (x0 + 18, 3, 14), concrete((140, 140, 136)))
    for y in (H - 16, H - 2):
        m.box('chord%d' % y, (16, y, 7), (W - 16, y + 2, 9), st)
    for k in range(int((W - 32) / 10)):
        x = 16 + k * 10
        m.box('web%d' % k, (x, H - 14, 7.2), (x + 1.5, H - 2, 8.8), st)
        m.box('webd%d' % k, (x + 3, H - 10 + (k % 2) * 4, 7.2), (x + 8, H - 8 + (k % 2) * 4, 8.8), st)
    for k in range(3):
        x = 80 + k * 136
        for j in range(5): m.box('ins%d_%d' % (k, j), (x - 2 + (j % 2) * 0.5, H - 18 - j * 3, 5.5 + (j % 2) * 0.5), (x + 2 - (j % 2) * 0.5, H - 16 - j * 3, 10.5 - (j % 2) * 0.5), flat((150, 100, 70)))
        m.box('wire%d' % k, (x - 0.5, H - 34, 0), (x + 0.5, H - 32, 16), flat((30, 30, 32)))
    m.box('warn', (4, 30, 5.6), (12, 38, 6.5), deco(flat((250, 214, 40)), lbl('⚡', (20, 20, 20))))
    return m

# ---------------------------------------------------------------- 93. 케이블 릴
def o93():
    m = Model('ic_cable_reel', '케이블 릴', (3, 3, 3), '나무 원판 2(팔각) · 감긴 검은 케이블 · 가운데 축 구멍 · 받침 고임목 · 풀린 끝', seed=193)
    c = 24
    disc = deco(wood(C("a07a4a")), lambda im, w, h, f, R: [im.putpixel((x, y), (60, 40, 20, 255)) for x in range(w) for y in range(h) if (x - w // 2) ** 2 + (y - h // 2) ** 2 < 8] if f in ('north', 'south') else None)
    m.cyl_z('discN', 4, 8, c, 24, 22, disc); m.cyl_z('discS', 40, 44, c, 24, 22, disc)
    m.cyl_z('cable', 8, 40, c, 24, 16, deco(flat((28, 28, 30)), lambda im, w, h, f, R: [im.putpixel((x, y), (50, 50, 54, 255)) for x in range(w) for y in range(h) if (x + y) % 3 == 0]))
    m.cyl_z('hub', 3, 45, c, 24, 3, metal((80, 80, 84)))
    m.box('chockA', (8, 0, 0), (16, 4, 48), wood(C("6a4a2a"))); m.box('chockB', (32, 0, 0), (40, 4, 48), wood(C("6a4a2a")))
    m.box('loose', (36, 0, 20), (48, 2, 24), flat((28, 28, 30)))
    return m

# ---------------------------------------------------------------- 94. 유조 트레일러 트럭
def o94():
    m = Model('ic_tanker_truck', '유조 트레일러 트럭', (3, 16, 4), '머리 차(창 · 그릴 · 연료통 · 배기관) · 윤나는 원통 탱크(띠 · 맨홀 · 위 통로) · 바퀴 10 · 호스 상자 · 사다리 · 위험물 판(숫자 없음)', seed=194)
    W, D, H = 48, 256, 64
    cab = paint(C("b8402a"), 0.06)
    m.box('chassis', (6, 8, 4), (42, 12, D - 6), paint(C("2a2a2c")))
    m.box('cab', (4, 12, 4), (44, 46, 42), cab)
    m.box('wind', (6, 30, 3.5), (42, 44, 4), glass((60, 80, 96), 190))
    m.box('sidewin_w', (3.5, 30, 10), (4, 44, 30), glass((60, 80, 96), 190)); m.box('sidewin_e', (44, 30, 10), (44.5, 44, 30), glass((60, 80, 96), 190))
    m.box('grille', (10, 14, 3.4), (38, 28, 4), deco(metal((170, 170, 174)), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 42, 255)) for x in range(w) for y in range(0, h, 2)]))
    m.box('bumper', (3, 8, 2), (45, 14, 4), metal((150, 150, 154)))
    for x0 in (6, 36): m.box('lamp%d' % x0, (x0, 16, 3.2), (x0 + 6, 20, 4), glass((240, 240, 220), 220))
    m.box('roof', (6, 46, 6), (42, 50, 34), cab)
    m.cyl_y('stack', 44, 38, 20, 58, 2, metal((190, 190, 194)))
    m.cyl_z('fuelW', 20, 34, 2, 14, 5, metal((200, 200, 204))); m.cyl_z('fuelE', 20, 34, 46, 14, 5, metal((200, 200, 204)))
    m.box('fifth', (10, 12, 44), (38, 14, 60), flat((40, 40, 42)))
    tank = deco(metal((210, 212, 216), 10), lambda im, w, h, f, R: [im.putpixel((x, y), (170, 172, 176, 255)) for x in range(w) for y in range(h) if (y % 40) == 0])
    m.cyl_z('tank', 52, D - 8, 24, 38, 21, tank)
    m.cyl_z('capN', 50, 52, 24, 38, 18, tank); m.cyl_z('capS', D - 8, D - 6, 24, 38, 18, tank)
    for z in (96, 150, 204): m.cyl_y('mh%d' % z, 24, z, 58, 61, 5, metal((170, 170, 174)))
    m.box('walk', (18, 60, 70), (30, 61, D - 20), grating())
    for z in range(70, D - 20, 24): m.box('walkp%d' % z, (17, 61, z), (18, 64, z + 1), metal((170, 170, 174)))
    m.box('hosebox', (4, 10, 140), (10, 22, 180), metal((180, 180, 184)))
    m.box('ladder', (30, 20, D - 7), (36, 60, D - 6), metal((170, 170, 174)))
    m.box('hazard', (16, 30, D - 6.2), (32, 46, D - 6), deco(flat((250, 140, 30)), lambda im, w, h, f, R: ImageDraw.Draw(im).rectangle((1, 1, w - 2, h - 2), outline=(20, 20, 20, 255))))
    for zc in (24, 60, 74, D - 50, D - 34):
        for x0, x1 in ((0, 6), (42, 48)):
            m.cyl_x('t%d_%d' % (zc, x0), x0, x1, 8, zc, 8, flat((26, 26, 28)))
            m.cyl_x('r%d_%d' % (zc, x0), x0 - 0.2 if x0 == 0 else x1 - 0.8, x0 + 0.8 if x0 == 0 else x1 + 0.2, 8, zc, 4, metal((170, 170, 170)))
    m.box('mud', (5, 12, 62), (43, 14, 86), flat((30, 30, 30)))
    return m

# ---------------------------------------------------------------- 95. 탱크 컨테이너
def o95():
    m = Model('ic_tank_container', '탱크 컨테이너', (3, 8, 3), '직사각 철 틀(모서리 주물) · 안에 원통 탱크 · 위 통로 · 맨홀 · 아래 밸브 · 번호판', seed=195)
    W, D, H = 48, 128, 48
    fr = paint(C("2c5e94"), 0.08)
    for x in (0, W - 4):
        for y in (0, H - 4):
            m.box('rail%d%d' % (x, y), (x, y, 0), (x + 4, y + 4, D), fr)
    for z in (0, D - 4):
        for x in (0, W - 4): m.box('post%d%d' % (z, x), (x, 0, z), (x + 4, H, z + 4), fr)
        m.box('endT%d' % z, (0, H - 4, z), (W, H, z + 4), fr); m.box('endB%d' % z, (0, 0, z), (W, 4, z + 4), fr)
        m.box('diag%d' % z, (6, 8, z + 1), (W - 6, 10, z + 3), fr)
    for x in (0, W - 4):
        for y in (0, H - 4):
            for z in (0, D - 4): m.box('cast%d%d%d' % (x, y, z), (x - 0.3, y - 0.3, z - 0.3), (x + 4.3, y + 4.3, z + 4.3), metal((70, 70, 72), 8, False))
    tank = deco(metal((200, 202, 206), 10), lambda im, w, h, f, R: [im.putpixel((x, y), (160, 162, 166, 255)) for x in range(w) for y in range(h) if (y % 30) == 0])
    m.cyl_z('tank', 8, D - 8, 24, 24, 20, tank)
    m.cyl_z('capN', 5, 8, 24, 24, 17, tank); m.cyl_z('capS', D - 8, D - 5, 24, 24, 17, tank)
    m.box('walk', (16, H - 2, 30), (32, H - 1, 98), grating())
    m.cyl_y('mh', 24, 64, H - 6, H - 2, 5, metal((170, 170, 174)))
    m.box('valve', (21, 2, D - 6), (27, 8, D - 4), paint(C("c0392b")))
    m.box('plate', (14, 30, D - 0.2), (34, 38, D), deco(flat((236, 236, 230)), lbl('TNKU 40123', (20, 20, 20), ('south',))))
    return m

# ---------------------------------------------------------------- 96. 모래주머니 + 체코 고슴도치
def hedgehog(m, name, cx, cz, R):
    st = rusty()
    s = 7
    m.box(name + 'a', (cx - s, 0, cz - 1), (cx + s, 2, cz + 1), st)
    m.box(name + 'b', (cx - 1, 0, cz - s), (cx + 1, 2, cz + s), st)
    for j in range(6):                                                    # 세로로 엇갈린 들보 (계단식 사선)
        y = 2 + j * 2.5
        m.box(name + 'c%d' % j, (cx - s + j * 2, y, cz - 1), (cx - s + j * 2 + 3, y + 2.5, cz + 1), st)
        m.box(name + 'd%d' % j, (cx - 1, y, cz + s - j * 2 - 3), (cx + 1, y + 2.5, cz + s - j * 2), st)

def o96():
    m = Model('ic_sandbag_hedgehog', '모래주머니 + 체코 고슴도치', (10, 2, 2), '모래주머니 벽 5단 · 앞에 녹슨 철 고슴도치 3 · 가시철사 한 줄', seed=196)
    R = random.Random(96)
    sandbags(m, 'wall', 0, 160, 18, 32, 5, R)
    for k, x in enumerate((24, 80, 136)): hedgehog(m, 'hh%d' % k, x, 9, R)
    for k in range(0, 160, 4):
        m.box('wire%d' % k, (k, 26, 17), (k + 3, 27, 18), metal((150, 150, 150)))
        m.box('barb%d' % k, (k + 1, 25.5, 16.5), (k + 2, 27.5, 18.5), metal((170, 170, 170)))
    return m

# ---------------------------------------------------------------- 97. 경비 초소 (파란색)
def o97():
    m = Model('ic_guard_booth', '경비 초소 (파란색)', (4, 4, 3), '파랑 철판 벽 · 네 면 창 · 문(손잡이) · 지붕 처마 · 위 경광등 · 안에 책상 · 전화 · 난로 · 의자', seed=197)
    W, D, H = 64, 64, 48
    blue = paint(C("2c5e94"), 0.08)
    m.box('floor', (4, 0, 4), (60, 2, 60), concrete((130, 130, 126)))
    for nm, f, t in (('wN', (6, 2, 6), (58, 18, 8)), ('wS', (6, 2, 56), (58, 18, 58)), ('wW', (6, 2, 8), (8, 18, 56)), ('wE', (56, 2, 8), (58, 18, 56))):
        m.box(nm, f, t, blue)
    for nm, f, t in (('tN', (6, 36, 6), (58, 40, 8)), ('tS', (6, 36, 56), (58, 40, 58)), ('tW', (6, 36, 8), (8, 40, 56)), ('tE', (56, 36, 8), (58, 40, 56))):
        m.box(nm, f, t, blue)
    for x, z in ((6, 6), (56, 6), (6, 56), (56, 56)): m.box('cor%d%d' % (x, z), (x, 18, z), (x + 2, 36, z + 2), blue)
    m.box('winN', (8, 18, 6.6), (56, 36, 7.4), glass((170, 200, 215), 110)); m.box('winS', (8, 18, 56.6), (40, 36, 57.4), glass((170, 200, 215), 110))
    m.box('winW', (6.6, 18, 8), (7.4, 36, 56), glass((170, 200, 215), 110)); m.box('winE', (56.6, 18, 8), (57.4, 36, 56), glass((170, 200, 215), 110))
    m.box('door', (40, 2, 56.2), (56, 36, 57.8), blue); m.box('knob', (42, 18, 57.8), (44, 20, 59), metal((200, 200, 204)))
    m.box('roof', (2, 40, 2), (62, 43, 62), paint(C("1e3a6a"), 0.06))
    m.box('beacon', (28, 43, 28), (36, 47, 36), glow(C("ffa020")))
    m.box('desk', (10, 2, 10), (44, 14, 22), wood(C("8a6a44")))
    m.box('phone', (14, 14, 12), (20, 16, 18), flat((40, 40, 44)))
    m.box('heater', (48, 2, 12), (54, 12, 20), paint(C("c0392b"), 0.05))
    m.box('chair', (24, 2, 26), (34, 10, 34), flat((40, 40, 44)))
    return m

# ---------------------------------------------------------------- 98. 차단기
def o98():
    m = Model('ic_boom_barrier', '차단기', (8, 1, 2), '노랑검정 본체 함 · 균형추 · 빨강흰 줄 막대 (내림) · 끝 받침 기둥 · 반사 스티커 · 경광등', seed=198)
    W, H = 128, 32
    m.box('housing', (0, 0, 2), (14, 24, 14), deco(paint(C("e8b020"), 0.08), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 20, 255)) for x in range(w) for y in range(h) if ((x + y) // 4) % 2 == 0 and y > h - 6]))
    m.box('cap', (-1, 24, 1), (15, 26, 15), paint(C("2a2a2c")))
    m.box('lamp', (5, 26, 6), (9, 29, 10), glow(C("ff3020")))
    m.box('cw', (-6, 16, 6), (0, 22, 10), paint(C("2a2a2c")))
    m.box('pivot', (14, 16, 6), (17, 22, 10), metal((150, 150, 150)))
    m.box('boom', (17, 17, 7), (W - 2, 21, 9), deco(flat((240, 240, 236)), lambda im, w, h, f, R: [im.putpixel((x, y), (210, 30, 30, 255)) for x in range(w) for y in range(h) if (x // 10) % 2 == 0]))
    m.box('rest', (W - 8, 0, 5), (W - 4, 18, 11), deco(paint(C("e8b020")), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 20, 255)) for x in range(w) for y in range(h) if (y // 4) % 2]))
    m.box('restfork', (W - 9, 18, 4), (W - 3, 20, 12), metal((60, 60, 62)))
    return m

# ---------------------------------------------------------------- 99. 광고판 (기둥형, 29,9)
def o99():
    m = Model('ic_billboard', '광고판 29,9 (기둥형 · 오리지널 그림)', (8, 1, 8), '가운데 기둥 · 받침 · 철 틀 · 그림판(쇼핑 광고 · 큰 가격 29,9) · 위 조명 3 · 아래 점검 발판', seed=199)
    W, H = 128, 128
    st = paint(C("6a7078"), 0.08)
    m.box('footing', (52, 0, 0), (76, 4, 16), concrete((140, 140, 136)))
    m.box('pole', (58, 4, 4), (70, 60, 12), st)
    m.box('frame', (0, 60, 6), (W, 124, 10), st)
    def ad(im, w, h, f, R):
        if f != 'north': return
        d = ImageDraw.Draw(im)
        d.rectangle((0, 0, w, h), fill=(250, 220, 40, 255))
        d.rectangle((0, 0, w * 0.45, h), fill=(210, 40, 40, 255))
        d.polygon([(w * 0.45, 0), (w * 0.55, h), (w * 0.45, h)], fill=(210, 40, 40, 255))
        text_on(im, '29,9', (210, 40, 40), (int(w * 0.5), int(h * 0.15), w - 2, int(h * 0.75)))
        text_on(im, 'SALE', (255, 255, 255), (2, int(h * 0.2), int(w * 0.43), int(h * 0.55)))
        d.rectangle((2, h * 0.65, w * 0.4, h * 0.85), fill=(255, 255, 255, 255))
    m.box('board', (2, 62, 5.4), (W - 2, 122, 6), deco(flat((240, 240, 236)), ad))
    for x in (20, 60, 100):
        m.box('larm%d' % x, (x, 122, 2), (x + 2, 124, 8), st)
        m.box('lamp%d' % x, (x - 3, 124, 0), (x + 5, 127, 4), glow(C("fff4d0")))
    m.box('walk', (4, 58, 0), (W - 4, 60, 6), per_face(st, up=lambda w, h, f, R: Image.new('RGBA', (w, h), (90, 92, 96, 255))))
    m.box('walkrail', (4, 66, -0.5), (W - 4, 67, 0.5), yel_rail())
    return m

# ---------------------------------------------------------------- 100. 군용 트럭 (위장망 · 표식 없음)
def o100():
    m = Model('ic_army_truck', '군용 트럭 (위장망 · 표식 없음)', (3, 10, 4), '올리브 몸 · 둥근 앞 · 창 · 짐칸 천막(활대) · 위에 덮은 위장망(잎 조각 · 구멍) · 바퀴 6 · 예비 타이어 · 연료통 — 실제 군 표식 없음', seed=200)
    W, D, H = 48, 160, 64
    od = paint(C("4f5a3a"), 0.12)
    m.box('chassis', (6, 10, 4), (42, 14, D - 4), paint(C("2a2a2c")))
    m.box('hood', (8, 14, 2), (40, 30, 30), od)
    m.box('fender', (2, 18, 6), (46, 22, 26), od)
    m.box('cab', (6, 14, 30), (42, 46, 52), od)
    m.box('wind', (8, 32, 29.5), (40, 44, 30), glass((60, 80, 70), 190))
    m.box('grille', (12, 16, 1.5), (36, 28, 2), deco(flat((40, 40, 40)), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 74, 60, 255)) for x in range(0, w, 2) for y in range(h)]))
    m.box('bumper', (2, 10, 0), (46, 15, 3), paint(C("2a2a2c")))
    for x0 in (8, 34): m.box('hl%d' % x0, (x0, 24, 1.6), (x0 + 6, 28, 2), glass((230, 230, 210), 220))
    m.box('bed', (4, 14, 54), (44, 20, D - 4), od)
    canvas = deco(fabric(C("5a6440")), dots((70, 80, 52), 7))
    m.box('cover', (4, 20, 56), (44, 50, D - 6), canvas)
    m.box('coverTop', (6, 50, 56), (42, 54, D - 6), canvas)
    for z in range(60, D - 6, 24): m.box('bow%d' % z, (3.6, 20, z), (44.4, 54.2, z + 1.5), canvas)
    def camo(w, h, face, R):
        a = np.zeros((h, w, 4), np.uint8)
        for y in range(h):
            for x in range(w):
                if (x + y) % 3 == 0 or (x - y) % 3 == 0:
                    if R.random() < 0.85: a[y, x] = R.choice([(70, 84, 46), (96, 100, 56), (60, 56, 40), (110, 96, 64)]) + (255,)
        return Image.fromarray(a, 'RGBA')
    m.box('net', (2, 22, 50), (46, 56, D - 2), camo)
    for zc in (18, 104, 130):
        for x0, x1 in ((0, 7), (41, 48)):
            m.cyl_x('t%d_%d' % (zc, x0), x0, x1, 9, zc, 9, flat((26, 26, 28)))
            m.cyl_x('r%d_%d' % (zc, x0), x0 - 0.2 if x0 == 0 else x1 - 0.8, x0 + 0.8 if x0 == 0 else x1 + 0.2, 9, zc, 4, paint(C("3a4430")))
    m.cyl_y('spare', 24, 56, 46, 48, 7, flat((26, 26, 28)))
    m.box('jerry', (42, 18, 70), (46, 28, 78), paint(C("3a4a2a"), 0.15))
    m.box('tailgate', (4, 14, D - 4), (44, 22, D - 2), od)
    return m

# ---------------------------------------------------------------- 101. 옥상 실외기 (칠러)
def o101():
    m = Model('ic_rooftop_chiller', '옥상 실외기 (칠러)', (6, 3, 3), '회색 철 함 · 옆 루버 · 위 팬 3(둥근 그릴) · 관 · 제어함 · 받침 레일 · 녹 자국', seed=201)
    W, D, H = 96, 48, 48
    gr = paint(C("a4a8aa"), 0.12)
    m.box('rail1', (4, 0, 6), (W - 4, 3, 10), metal((70, 70, 72))); m.box('rail2', (4, 0, D - 10), (W - 4, 3, D - 6), metal((70, 70, 72)))
    m.box('body', (2, 3, 4), (W - 2, 40, D - 4), deco(gr, lambda im, w, h, f, R: [im.putpixel((x, y), (70, 74, 76, 255)) for x in range(2, w - 2) for y in range(4, h - 4, 3)] if f in ('north', 'south') else None))
    m.box('top', (2, 40, 4), (W - 2, 42, D - 4), gr)
    for k in range(3):
        cx = 18 + k * 30
        m.cyl_y('fanring%d' % k, cx, 24, 42, 46, 13, paint(C("8a8e90"), 0.1))
        m.box('fangrill%d' % k, (cx - 11, 46, 13), (cx + 11, 46.5, 35), mesh((50, 52, 54)))
        m.box('hub%d' % k, (cx - 2, 44, 22), (cx + 2, 46, 26), flat((40, 40, 42)))
        for j in range(3): m.box('blade%d_%d' % (k, j), (cx - 9 + j * 6, 44.5, 23), (cx - 5 + j * 6, 45, 25), flat((60, 60, 62)))
    m.cyl_x('pipeA', -2, 2, 12, 14, 2.5, metal((180, 140, 80))); m.cyl_x('pipeB', -2, 2, 20, 14, 2, metal((180, 140, 80)))
    m.box('ctrl', (W - 2, 10, 14), (W + 2, 30, 30), paint(C("8a8e90")))
    m.box('rust', (30, 3, 3.6), (40, 20, 4), rusty())
    return m

# ---------------------------------------------------------------- 102. 옥상 모래주머니 진지 + 거치 기관총
def o102():
    m = Model('ic_rooftop_mg_nest', '옥상 모래주머니 진지 + 거치 기관총', (6, 4, 2), 'ㄷ자 모래주머니 4단 · 안쪽 삼각대 · 일반 기관총(이름 없음) · 탄통 · 탄피 · 방수포 바닥', seed=202)
    R = random.Random(102)
    m.box('tarp', (4, 0, 4), (92, 0.5, 60), fabric(C("3a5a7a")))
    sandbags(m, 'front', 0, 96, 0, 12, 4, R)
    sandbags(m, 'left', 0, 12, 12, 60, 3, R, along='z')
    sandbags(m, 'right', 84, 96, 12, 60, 3, R, along='z')
    gun = flat((34, 34, 38))
    for dx, dz in ((-6, 6), (6, 6), (0, -4)): m.box('tri%d%d' % (dx, dz), (48 + dx - 0.6, 0, 26 + dz - 0.6), (48 + dx + 0.6, 18, 26 + dz + 0.6), metal((60, 64, 60)))
    m.box('cradle', (45, 18, 22), (51, 21, 30), metal((60, 64, 60)))
    m.box('rcv', (45.5, 21, 18), (50.5, 26, 38), gun)
    m.box('bbl', (47, 22.5, 2), (49, 24.5, 18), gun)
    m.box('shroud', (46.5, 22, 10), (49.5, 25, 18), deco(gun, lambda im, w, h, f, R: [im.putpixel((x, y), (70, 70, 74, 255)) for x in range(0, w, 2) for y in range(h)]))
    m.box('stock', (46, 20, 38), (50, 25, 46), gun)
    m.box('belt', (50.5, 21, 22), (56, 23, 30), metal((180, 150, 70)))
    m.box('ammo', (56, 0, 22), (66, 8, 32), paint(C("4a5a32"), 0.1))
    for k in range(10):
        x, z = R.uniform(30, 70), R.uniform(20, 50)
        m.box('case%d' % k, (x, 0.5, z), (x + 1, 1.2, z + 2), metal((200, 170, 80)))
    return m

# ---------------------------------------------------------------- 103. 옥상 방수포 가림벽
def o103():
    m = Model('ic_rooftop_tarp_screen', '옥상 방수포 가림벽', (10, 1, 3), '철 장대 6 · 방수포 2장(파랑 · 초록, 처짐 · 찢어진 구멍) · 줄 · 아래 모래주머니 누름', seed=203)
    W, H = 160, 48
    R = random.Random(103)
    for k in range(6):
        x = k * 31.6
        m.box('pole%d' % k, (x, 0, 7), (x + 2, H, 9), metal((150, 150, 150)))
        sandbags(m, 'w%d' % k, x - 6, x + 8, 9, 16, 1, R)
    def tarp(col):
        def fn(w, h, face, R):
            a = np.zeros((h, w, 4), np.uint8); a[:, :, :3] = col; a[:, :, 3] = 255
            for y in range(h):
                for x in range(w):
                    d = R.randint(-8, 8); a[y, x, :3] = np.clip(np.array(col) + d - (12 if (x % 16) in (0, 1) else 0), 0, 255)
            for _ in range(3 if w > 10 and h > 10 else 0):
                cx, cy = R.randrange(4, w - 4), R.randrange(4, h - 4)
                for yy in range(cy - 2, cy + 3):
                    for xx in range(cx - 3, cx + 3):
                        if 0 <= xx < w and 0 <= yy < h and (xx - cx) ** 2 + (yy - cy) ** 2 * 2 < 8: a[yy, xx, 3] = 0
            for x in range(0, w, 8): a[0:2, x:x + 2, :3] = (200, 200, 200)   # 고리
            return Image.fromarray(a, 'RGBA')
        return fn
    m.box('tarpA', (2, 6, 7.6), (78, H - 4, 8.4), tarp(C("2c5e94")))
    m.box('tarpB', (80, 4, 7.6), (W - 2, H - 6, 8.4), tarp(C("3c6a40")))
    m.box('rope', (0, H - 3, 7.8), (W, H - 2.5, 8.2), flat((200, 190, 150)))
    return m

OBJS = [(80, o80), (81, o81), (82, o82), (83, o83), (84, o84), (85, o85), (86, o86), (87, o87), (88, o88), (89, o89),
        (90, o90), (91, o91), (92, o92), (93, o93), (94, o94), (95, o95), (96, o96), (97, o97), (98, o98), (99, o99),
        (100, o100), (101, o101), (102, o102), (103, o103)]

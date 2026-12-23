"""인터체인지 오브젝트 1~20 (도면 v6 7장 순서). 단위 px (1칸 = 16). 정면 = 북(-z)."""
from ic_core import *

B = 16
# 공통 색
RACK_BLUE, BEAM_ORANGE = C("2f5d9a"), C("e0762a")
GALV, DARK_STEEL = (156, 160, 164), (70, 74, 80)
PALLET = (166, 128, 82)

def products(cols=None, gap=0.0, tall=None):
    """진열 상품 줄 (앞 · 뒤 면): 2~3px 폭 상품이 이어진 줄 · 라벨 띠 · 군데군데 빈 자리"""
    cols = cols or [C("c0392b"), C("2e86c1"), C("f1c40f"), C("27ae60"), C("ecf0f1"), C("8e44ad"), C("e67e22"), C("d35400"), C("16a085")]
    def fn(w, h, face, R):
        a = np.zeros((h, w, 4), np.float32)
        if face in ('north', 'south'):
            x = 0
            while x < w:
                pw = R.choice((2, 2, 3, 3, 4)); c = R.choice(cols); ph = h if tall is None else max(2, h - R.randint(0, tall))
                if R.random() < gap: x += pw; continue
                for i in range(x, min(w, x + pw)):
                    for j in range(h - ph, h):
                        cc = c
                        if j == h - ph: cc = shade(c, 1.25)
                        elif (j - (h - ph)) in (ph // 2, ph // 2 + 1) and ph > 4: cc = mix(c, (245, 245, 240), 0.7)   # 라벨 띠
                        if i == x + pw - 1: cc = shade(cc, 0.75)
                        a[j, i, :3] = cc; a[j, i, 3] = 255
                x += pw
        else:
            a[:, :, :3] = R.choice(cols); a[:, :, 3] = 255
            for y in range(h):
                for xx in range(w):
                    if (xx + y) % 3 == 0: a[y, xx, :3] *= 0.8
        return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')
    return fn

def boxes_stack(m, name, x0, z0, y0, w, d, h, R, col=(176, 136, 88)):
    """판지 상자 무더기 (팔레트 위 등)"""
    y = y0; layer = 0
    while y < y0 + h - 3:
        bh = R.randint(6, 9) if h > 10 else h
        nx = max(1, int(w // R.choice((8, 10, 12)))); nz = max(1, int(d // R.choice((8, 10, 12))))
        for i in range(nx):
            for k in range(nz):
                if R.random() < 0.12 and layer > 0: continue
                bx0 = x0 + i * w / nx + 0.3; bz0 = z0 + k * d / nz + 0.3
                c = mix(col, (230, 200, 150), R.uniform(-0.15, 0.25))
                m.box('%s_%d_%d_%d' % (name, layer, i, k), (bx0, y, bz0), (bx0 + w / nx - 0.6, min(y + bh, y0 + h), bz0 + d / nz - 0.6), cardboard(c))
        y += bh; layer += 1

def pallet(m, name, x0, z0, y0, w, d):
    m.box(name + '_top', (x0, y0 + 2, z0), (x0 + w, y0 + 3, z0 + d), wood(PALLET))
    for k in (0, 0.5, 1):
        zz = z0 + k * (d - 2)
        m.box(name + '_blk%d' % int(k * 2), (x0, y0, zz), (x0 + w, y0 + 2, zz + 2), wood(shade(PALLET, 0.85)))

# ---------------------------------------------------------------- 1. IDEA 대형 팔레트 랙
def o1():
    m = Model('ic_idea_rack', 'IDEA 대형 팔레트 랙', (16, 3, 8), '양면 · 칸마다 팔레트 짐 · 빈 칸 · 보 하중 라벨', seed=101)
    R = random.Random(11); W, D, H = 16 * B, 3 * B, 8 * B
    bays = 6; bw = W / bays
    up = paint(RACK_BLUE, 0.05)
    beam = deco(paint(BEAM_ORANGE, 0.06), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (250, 236, 120, 255)) for x in range(2, w - 2, 9)] if f in ('north', 'south') and h > 2 else None)
    levels = [3, 46, 88]
    for i in range(bays + 1):
        x = min(W - 3, i * bw)
        for zz in (1, D - 4):
            m.box('up%d_%d' % (i, zz), (x, 0, zz), (x + 3, H, zz + 3), deco(up, lambda im, w, h, f, R: [im.putpixel((1, y), (30, 40, 60, 255)) for y in range(2, h, 4)] if f in ('north', 'south', 'west', 'east') and w >= 3 else None))
            m.box('foot%d_%d' % (i, zz), (x - 1, 0, zz - 1), (x + 4, 1, zz + 4), metal(GALV))
        for j in range(6):                                              # 옆 가새 (지그재그)
            yy = 8 + j * 20
            m.box('brace%d_%d' % (i, j), (x + 1, yy, 4), (x + 2, yy + 1.2, D - 4), paint(RACK_BLUE, 0.02))
        m.box('guard%d' % i, (x - 1, 0, 0), (x + 4, 10, 1.5), paint(C("f2c230"), 0.1))   # 기둥 보호대 (노랑)
    for L, y in enumerate(levels):
        for i in range(bays):
            x0, x1 = i * bw + 3, (i + 1) * bw
            if y > 3:
                m.box('beamF%d_%d' % (L, i), (x0, y - 4, 1), (x1, y, 3), beam)
                m.box('beamB%d_%d' % (L, i), (x0, y - 4, D - 3), (x1, y, D - 1), beam)
                m.box('deck%d_%d' % (L, i), (x0, y - 1, 3), (x1, y, D - 3), deco(metal(GALV, 6, False), lambda im, w, h, f, R: [im.putpixel((x, yy), (90, 94, 98, 255)) for x in range(0, w, 3) for yy in range(0, h, 3)] if f == 'up' else None))
            r = R.random()
            if r < 0.18: continue                                        # 빈 칸 (털림)
            pz0 = 5; pd = D - 10
            pallet(m, 'pal%d_%d' % (L, i), x0 + 3, pz0, y, bw - 9, pd)
            hmax = (levels[L + 1] - y - 9) if L + 1 < len(levels) else 30
            if r < 0.55: boxes_stack(m, 'gd%d_%d' % (L, i), x0 + 4, pz0 + 1, y + 3, bw - 11, pd - 2, R.randint(int(hmax * 0.5), hmax), R)
            else:                                                       # 납작 포장 (가구 상자) 더미
                for k in range(R.randint(2, 5)):
                    m.box('flat%d_%d_%d' % (L, i, k), (x0 + 4, y + 3 + k * 4, pz0 + 1 + R.uniform(0, 2)), (x1 - 7 + R.uniform(-2, 0), y + 7 + k * 4, pz0 + pd - 1), cardboard(C("c9a46a")))
    for i in range(bays):                                               # 칸 번호 판 (흰 판)
        x0 = i * bw + bw / 2 - 4
        m.box('tag%d' % i, (x0, levels[1] - 3.5, 0.5), (x0 + 8, levels[1] - 0.5, 1), deco(flat((236, 236, 230)), lambda im, w, h, f, R: [im.putpixel((x, 1), (40, 40, 40, 255)) for x in range(1, w - 1, 2)] if f == 'north' else None))
    return m

# ---------------------------------------------------------------- 2. 고샨 곤돌라 진열대
def o2():
    m = Model('ic_goshan_gondola', '고샨 곤돌라 진열대', (17, 3, 3), '양면 · 4단 · 가격표 띠 · 끝 진열대 · 털린 빈 자리', seed=102)
    R = random.Random(12); W, D, H = 17 * B, 3 * B, 3 * B
    body = paint(C("d9dcd6"), 0.05)
    m.box('base', (0, 0, 2), (W, 4, D - 2), paint(C("9aa0a4"), 0.1))
    m.box('back', (0, 4, D / 2 - 1), (W, H - 1, D / 2 + 1), deco(body, lambda im, w, h, f, R: [im.putpixel((x, y), (170, 172, 168, 255)) for x in range(1, w, 3) for y in range(1, h, 3)] if f in ('north', 'south') else None))
    m.box('cap', (0, H - 2, D / 2 - 3), (W, H, D / 2 + 3), paint(C("c0392b"), 0.05))                    # 위 빨간 띠 (매장 색)
    for i in range(0, 18, 3):
        xx = min(W - 2, i * B)
        m.box('upr%d' % i, (xx, 0, D / 2 - 2), (xx + 2, H, D / 2 + 2), metal(GALV))
    lv = [4, 15, 26, 37]
    for side, (zf, zb) in (('N', (1, D / 2 - 1)), ('S', (D / 2 + 1, D - 1))):
        for k, y in enumerate(lv):
            depth = (zb - zf) * (1.0 - k * 0.12)
            z0, z1 = (zb - depth, zb) if side == 'N' else (zf, zf + depth)
            m.box('sh%s%d' % (side, k), (2, y, z0), (W - 2, y + 1.5, z1), metal((210, 212, 208)))
            m.box('ps%s%d' % (side, k), (2, y - 1.5, z0 if side == 'N' else z1 - 1), (W - 2, y + 1.5, (z0 + 1) if side == 'N' else z1),
                  deco(flat((245, 236, 120)), lambda im, w, h, f, R: [im.putpixel((x, 1), (200, 40, 30, 255)) for x in range(2, w, 11)] if h > 1 else None))   # 가격표 띠
            # 상품 (군데군데 빈 자리 · 넘어진 것)
            x = 3
            while x < W - 6:
                seg = R.randint(20, 60); empty = R.random() < 0.25
                if not empty:
                    ph = R.randint(6, 9)
                    pz0, pz1 = (z0 + 0.5, zb - 0.5) if side == 'N' else (zf + 0.5, z1 - 0.5)
                    m.box('pr%s%d_%d' % (side, k, x), (x, y + 1.5, pz0), (min(W - 3, x + seg), y + 1.5 + ph, pz1), products(gap=0.08, tall=3))
                x += seg + R.randint(0, 6)
    for e, x0 in (('W', 0), ('E', W - 6)):                                # 끝 진열대
        m.box('end%s' % e, (x0, 0, 2), (x0 + 6, H - 6, D - 2), paint(C("c0392b"), 0.08))
        m.box('endsign%s' % e, (x0 + 1, H - 6, D / 2 - 6), (x0 + 5, H + 6, D / 2 + 6), deco(flat((250, 250, 245)), lambda im, w, h, f, R: text_on(im, '%', (200, 30, 30)) if f in ('west', 'east') else None))
    m.box('fallen', (60, 0, -6), (70, 6, 0), products())                  # 바닥에 떨어진 상품
    return m

# ---------------------------------------------------------------- 3. OLI 철제 자재 랙
def o3():
    m = Model('ic_oli_rack', 'OLI 철제 자재 랙', (4, 1, 10), '5단 · 시멘트 포대 · 페인트 통 · 파이프 묶음 · 타일 상자', seed=103)
    R = random.Random(13); W, D, H = 4 * B, 1 * B, 10 * B
    fr = paint(C("3d6fb0"), 0.06)
    for x in (0, W - 3):
        for z in (0, D - 3):
            m.box('post%d%d' % (x, z), (x, 0, z), (x + 3, H, z + 3), deco(fr, lambda im, w, h, f, R: [im.putpixel((1, y), (20, 30, 50, 255)) for y in range(1, h, 5)] if w >= 3 else None))
    lv = [2, 34, 66, 98, 130]
    for k, y in enumerate(lv):
        m.box('beamF%d' % k, (3, y - 3, 0), (W - 3, y, 2), paint(BEAM_ORANGE, 0.05))
        m.box('beamB%d' % k, (3, y - 3, D - 2), (W - 3, y, D), paint(BEAM_ORANGE, 0.05))
        m.box('deck%d' % k, (3, y - 1, 2), (W - 3, y, D - 2), wood(C("b59a6a")))
        kind = k % 5
        if kind == 0:                                                     # 시멘트 포대
            for i in range(3):
                for j in range(2):
                    m.box('bag%d_%d_%d' % (k, i, j), (4 + i * 19, y + j * 6, 2), (4 + i * 19 + 18, y + j * 6 + 5.5, D - 2),
                          deco(fabric(C("c8c0ac")), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (60, 90, 160, 255)) for x in range(2, w - 2)] if f == 'north' and h > 3 else None))
        elif kind == 1:                                                   # 페인트 통
            for i in range(6):
                c = [C("ecf0f1"), C("2980b9"), C("f39c12")][i % 3]
                m.cyl_y('can%d_%d' % (k, i), 7 + i * 9.5, D / 2, y, y + 9, 4, deco(paint((210, 212, 214), 0.05), lambda im, w, h, f, R, c=c: [im.putpixel((x, yy), c + (255,)) for x in range(w) for yy in range(2, h - 2)] if f not in ('up', 'down') else None))
        elif kind == 2:                                                   # 파이프 묶음 (튀어나옴)
            for i in range(4):
                for j in range(2):
                    m.cyl_x('pipe%d_%d_%d' % (k, i, j), -4, W + 4, y + 2 + j * 3.6, 3 + i * 3.4, 1.6, metal((180, 182, 186)))
            m.box('strap%d' % k, (20, y, 1), (22, y + 9, D - 1), paint(C("1f1f1f")))
        elif kind == 3:                                                   # 타일 상자
            boxes_stack(m, 'tile%d' % k, 4, 2, y, W - 8, D - 4, 22, R, col=(160, 150, 136))
        else:                                                             # 석고 보드 (세워 둠)
            for i in range(5):
                m.box('board%d_%d' % (k, i), (4 + i * 1.6, y, 3), (5.4 + i * 1.6, y + 26, D - 3), flat((230, 228, 220)))
            boxes_stack(m, 'misc%d' % k, 16, 2, y, W - 20, D - 4, 14, R)
    m.box('sign', (W / 2 - 10, H - 12, -1), (W / 2 + 10, H - 4, 0), deco(flat((250, 214, 40)), lambda im, w, h, f, R: text_on(im, 'MAX 500kg', (30, 30, 30)) if f == 'north' else None))
    return m

# ---------------------------------------------------------------- 4 · 6. 계단 (콘크리트 비상계단, 되돌아 오름)
def stairwell(key, title, height, seed):
    m = Model(key, title, (4, 6, height), '두 단 되돌아 오름 · 단 높이 8px · 난간 · 미끄럼 방지 띠 · 층 표시', seed=seed)
    W, D, H = 4 * B, 6 * B, height * B
    con = concrete((168, 168, 162)); edge = deco(concrete((168, 168, 162)), lambda im, w, h, f, R: [im.putpixel((x, 0), (230, 190, 40, 255)) for x in range(w)] if f == 'up' else None)
    half = H / 2; steps = int(half / 8); run = (D - 16 - 4) / steps
    # 1단: 서쪽 절반, 남(z=D)에서 북으로 오름 → 북쪽 층계참(z 0..16) → 2단: 동쪽 절반, 북에서 남으로 오름
    for i in range(steps):
        z1 = D - 4 - i * run; z0 = z1 - run
        m.box('a%d' % i, (0, 0, z0), (W / 2 - 1, (i + 1) * 8, z1), per_face(con, up=edge))
        m.box('b%d' % i, (W / 2 + 1, half, 16 + i * run), (W, half + (i + 1) * 8, 16 + (i + 1) * run), per_face(con, up=edge))
    m.box('landing', (0, half - 8, 0), (W, half, 16), con)
    m.box('landing2', (W / 2 + 1, H - 8, D - 4), (W, H, D), con)                     # 윗층 이어짐
    m.box('wall_mid', (W / 2 - 1, 0, 16), (W / 2 + 1, H, D - 4), concrete((150, 150, 146)))   # 가운데 벽
    rail = metal((60, 62, 66), 6)
    for i in range(0, steps, 2):                                                  # 난간 기둥 + 손잡이
        z = D - 4 - i * run - run / 2
        m.box('ra%d' % i, (W / 2 - 3, (i + 1) * 8, z - 0.5), (W / 2 - 2, (i + 1) * 8 + 14, z + 0.5), rail)
    for i in range(steps):
        z1 = D - 4 - i * run; z0 = z1 - run
        m.box('hra%d' % i, (W / 2 - 3.2, (i + 1) * 8 + 13, z0), (W / 2 - 1.8, (i + 1) * 8 + 14.5, z1), paint(C("e3b21c"), 0.1))
        m.box('hrb%d' % i, (W - 2, half + (i + 1) * 8 + 13, 16 + i * run), (W - 0.6, half + (i + 1) * 8 + 14.5, 16 + (i + 1) * run), paint(C("e3b21c"), 0.1))
    m.box('floor_no', (2, half + 2, -0.6), (10, half + 10, 0), deco(flat((40, 120, 60)), lambda im, w, h, f, R: text_on(im, '↑', (240, 240, 240)) if f == 'north' else None))   # 비상구 화살표판
    return m

def o4(): return stairwell('ic_stairs10', '계단 (지도 표시 · 층고 10)', 10, 104)
def o6(): return stairwell('ic_stairs8', '계단 (1층 연결 · 층고 8)', 8, 106)

# ---------------------------------------------------------------- 5. 에스컬레이터 (멈춤)
def escalator(key, title, hb, down, seed):
    """down = 앞(북)으로 내려감 (v10: 1층 → 지하 · 탄 사람이 앞을 보고 내려감) · 아니면 앞으로 올라감"""
    m = Model(key, title, (3, 10, hb), '단 %d개 · 콤 판 · 유리 난간 · 검은 손잡이 · 옆 덮개' % (hb * 2), seed=seed)
    W, D, H = 3 * B, 10 * B, hb * B
    if down:
        _box = m.box
        def fbox(name, a, b, mat, *r, **k):
            return _box(name, (a[0], a[1], D - b[2]), (b[0], b[1], D - a[2]), mat, *r, **k)
        m.box = fbox
    step_m = deco(metal((120, 124, 128), 6, False), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 72, 76, 255)) for x in range(0, w, 2) for y in range(h)] if f == 'up' else None)
    nst = hb * 2; land = 10; run = (D - 2 * land) / nst
    m.box('land_bot', (4, 0, D - land), (W - 4, 1, D), deco(metal((150, 152, 150)), lambda im, w, h, f, R: [im.putpixel((x, 1), (230, 190, 40, 255)) for x in range(w)] if f == 'up' else None))
    for i in range(nst):
        z1 = D - land - i * run; z0 = z1 - run
        m.box('st%d' % i, (4, 0 if i == 0 else i * 8, z0), (W - 4, (i + 1) * 8, z1), per_face(metal((96, 98, 104)), up=step_m, **{('south' if down else 'north'): deco(metal((80, 82, 86)), lambda im, w, h, f, R: [im.putpixel((x, 0), (230, 190, 40, 255)) for x in range(w)])}))
    m.box('land_top', (4, H - 1, 0), (W - 4, H, land), metal((150, 152, 150)))
    m.box('land_top_base', (4, H - 9, 0), (W - 4, H - 1, land), metal((96, 98, 104)))
    # 옆 덮개 (은색 판, 경사) — 계단식 상자로
    skirt = metal((196, 198, 202), 8)
    for side, x0 in (('W', 0), ('E', W - 4)):
        for i in range(nst):
            z1 = D - land - i * run; z0 = z1 - run
            y_top = (i + 1) * 8 + 4
            m.box('sk%s%d' % (side, i), (x0, max(0, y_top - 26), z0), (x0 + 4, y_top, z1), skirt)
            if i % 2 == 0:
                m.box('gl%s%d' % (side, i), (x0 + 1.5, y_top, z0), (x0 + 2.5, y_top + 14, z1 - run * 0 + run), glass((190, 220, 228), 80))
            m.box('hr%s%d' % (side, i), (x0 + 0.5, y_top + 14, z0), (x0 + 3.5, y_top + 16, z1), flat((22, 22, 24), 3))
        m.box('newelB%s' % side, (x0, 0, D - land), (x0 + 4, 18, D), skirt)
        m.box('newelBh%s' % side, (x0 + 0.5, 18, D - land), (x0 + 3.5, 20, D), flat((22, 22, 24), 3))
        m.box('newelT%s' % side, (x0, H - 10, 0), (x0 + 4, H + 16, land), skirt)
        m.box('newelTh%s' % side, (x0 + 0.5, H + 16, 0), (x0 + 3.5, H + 18, land), flat((22, 22, 24), 3))
    m.box('stop_sign', (W / 2 - 5, 1, D - 1), (W / 2 + 5, 5, D), deco(flat((200, 40, 30)), lambda im, w, h, f, R: text_on(im, 'STOP', (255, 255, 255)) if f == ('north' if down else 'south') else None))
    if down: m.box = _box
    return m

def o5(): return escalator('ic_escalator', '에스컬레이터 (멈춤 · 걸어 오르는 금속 계단)', 10, False, 105)
def o5b(): return escalator('ic_escalator_down8', '에스컬레이터 1층 → 지하 (멈춤 · 앞으로 내려감 · 높이 8)', 8, True, 125)


# ---------------------------------------------------------------- 7 · 8 · 9 · 45. 컨테이너
def container(key, title, L_blocks, along, col, seed, note, rusty_lvl=0.0, open_door=False, dents=False):
    sx, sz = (4, L_blocks) if along == 'z' else (L_blocks, 4)
    m = Model(key, title, (sx, sz, 5), note, seed=seed)
    R = random.Random(seed)
    W, D, H = sx * B, sz * B, 5 * B
    wear = 0.1 + rusty_lvl
    def side_mat(c):
        base = paint(c, wear)
        def painter(im, w, h, f, R):
            px = im.load()
            if rusty_lvl > 0:
                for _ in range(int(w * h * rusty_lvl * 0.3)):
                    x, y = R.randrange(w), R.randrange(h)
                    for dx in range(R.randint(1, 3)):
                        if x + dx < w: px[x + dx, y] = mix(c, (120, 64, 34), R.uniform(0.5, 1)) + (255,)
        return ribs(deco(base, painter), 3, 'v', 0.74)
    body = side_mat(col)
    # 몸통 (길이 방향 축 기준으로 상자 정의)
    def B3(name, a0, a1, y0, y1, c0, c1, mat):
        """a = 길이 축, c = 너비 축"""
        if along == 'z': m.box(name, (c0, y0, a0), (c1, y1, a1), mat)
        else: m.box(name, (a0, y0, c0), (a1, y1, c1), mat)
    Lp, Wp = (D if along == 'z' else W), (W if along == 'z' else D)
    B3('body', 2, Lp - 2, 2, H - 2, 1, Wp - 1, body)
    rail = paint(shade(col, 0.8), wear)
    for y0, y1 in ((0, 3), (H - 3, H)):
        B3('railL%d' % y0, 0, Lp, y0, y1, 0, 2, rail); B3('railR%d' % y0, 0, Lp, y0, y1, Wp - 2, Wp, rail)
    for a0 in (0, Lp - 3):
        B3('endpostL%d' % a0, a0, a0 + 3, 0, H, 0, 3, rail); B3('endpostR%d' % a0, a0, a0 + 3, 0, H, Wp - 3, Wp, rail)
        B3('endtop%d' % a0, a0, a0 + 3, H - 3, H, 0, Wp, rail); B3('endbot%d' % a0, a0, a0 + 3, 0, 3, 0, Wp, rail)
    cast = metal((70, 70, 72), 8, False)
    for a0 in (0, Lp - 3):
        for c0 in (0, Wp - 3):
            for y0 in (0, H - 3):
                B3('cast%d%d%d' % (a0, c0, y0), a0 - 0.3, a0 + 3.3, y0 - 0.3, y0 + 3.3, c0 - 0.3, c0 + 3.3,
                   deco(cast, lambda im, w, h, f, R: im.putpixel((w // 2, h // 2), (20, 20, 20, 255)) if w > 2 and h > 2 else None))
    # 문 (길이 축 0 쪽 끝 = 정면)
    door = side_mat(shade(col, 0.95))
    if open_door:
        B3('doorL', -12, 0, 3, H - 3, 0, 1.5, door)
        B3('doorR', 0, 1.5, 3, H - 3, Wp / 2, Wp - 2, door)
        B3('inside', 3, 16, 3, 30, 4, Wp / 2 - 2, cardboard())
    else:
        B3('doorL', -0.8, 0.2, 3, H - 3, 3, Wp / 2 - 0.3, door); B3('doorR', -0.8, 0.2, 3, H - 3, Wp / 2 + 0.3, Wp - 3, door)
    bar = metal((120, 122, 126), 4)
    for c in (Wp * 0.18, Wp * 0.36, Wp * 0.64, Wp * 0.82):
        a0 = -12 if (open_door and c < Wp / 2) else -1.6
        if open_door and c < Wp / 2: continue
        B3('bar%d' % c, -1.8, -0.8, 4, H - 4, c - 0.5, c + 0.5, bar)
        B3('hnd%d' % c, -2.8, -0.8, 30, 32, c - 0.5, c + 2.5, paint((40, 40, 42)))   # 손잡이
        for y in (5, H - 7):
            B3('lk%d_%d' % (c, y), -2.4, -0.8, y, y + 2, c - 1, c + 1, metal((90, 90, 92)))
    # 라벨 (번호 · 무게표 · 안전판)
    code = '%s U %06d' % (''.join(R.choice('ABCDFGHKLMNPRSTVXZ') for _ in range(3)), R.randint(100000, 999999))
    def lab(im, w, h, f, R, code=code):
        if w > 12 and h > 6: text_on(im, code, (245, 245, 240), (1, 1, w - 1, h - 1))
    B3('codeplate', -1.0, -0.9, H - 14, H - 6, Wp / 2 + 1, Wp - 4, deco(flat(shade(col, 0.95), 2), lab))
    B3('cscplate', -1.0, -0.9, 18, 24, 4, 12, flat((200, 200, 196)))
    B3('sidecode', Lp - 40, Lp - 6, H - 12, H - 5, -0.2, 0, deco(flat(shade(col, 1.0), 2), lab))
    if dents:
        B3('dent1', 30, 44, 20, 34, -0.2, 0.6, flat(shade(col, 0.6), 10))
    return m

def o7():
    return [container('ic_container_red', '컨테이너 (빨강)', 12, 'z', C("a8322a"), 107, '골판 벽 · 모서리 주물 · 문 잠금대 4개 · 손잡이 · 번호판'),
            container('ic_container_blue', '컨테이너 (파랑)', 12, 'z', C("2c5e94"), 117, '같은 몸 · 파랑'),
            container('ic_container_green', '컨테이너 (초록)', 12, 'z', C("3c7a4a"), 127, '같은 몸 · 초록')]
def o8(): return container('ic_container_pile', '컨테이너 더미 (녹슨 · 문 열림)', 12, 'z', C("52708a"), 108, '녹 · 찌그러짐 · 왼문 열림 · 안에 상자', 0.35, True, True)
def o9(): return container('ic_container_red10', '컨테이너 (빨강 · 짧은 것)', 10, 'x', C("b03a2c"), 109, '길이 10칸 · 동서 방향 · 문은 서쪽 끝')

# ---------------------------------------------------------------- 10. 대형 황금 트리 장식
def o10():
    m = Model('ic_gold_tree', '대형 황금 트리 장식', (6, 6, 8), '층층 가지 · 빛나는 방울 · 꼭대기 별 · 팔각 받침 · 선물 상자', seed=110)
    R = random.Random(20); W = 6 * B; c = W / 2
    gold = deco(metal(C("d4a63a"), 16), lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), (255, 236, 150, 255)) for _ in range(w * h // 12)])
    m.cyl_y('base', c, c, 0, 6, 26, paint(C("6b1e1e"), 0.04))
    m.cyl_y('base_rim', c, c, 6, 8, 22, metal(C("c9a040")))
    m.cyl_y('trunk', c, c, 8, 24, 4, wood(C("6a4a2a")))
    tiers = 8
    for i in range(tiers):
        y0 = 20 + i * 12; r = 44 - i * 5
        m.cyl_y('tier%d' % i, c, c, y0, y0 + 10, r, gold)
        for k in range(4):                                                    # 가지 끝 (아래로 처짐)
            ang = (k * 90 + i * 45) * math.pi / 180
            ex, ez = c + math.cos(ang) * (r + 2), c + math.sin(ang) * (r + 2)
            m.box('tip%d_%d' % (i, k), (ex - 3, y0 - 2, ez - 3), (ex + 3, y0 + 3, ez + 3), gold)
        for k in range(6):                                                    # 방울 (빛남)
            ang = R.uniform(0, 2 * math.pi); rr = r - 1
            ox, oz = c + math.cos(ang) * rr, c + math.sin(ang) * rr
            col = R.choice([C("ff4040"), C("fff2a0"), C("ffffff"), C("ffb030")])
            m.box('orn%d_%d' % (i, k), (ox - 1.5, y0 + 2, oz - 1.5), (ox + 1.5, y0 + 5, oz + 1.5), glow(col))
    top = 20 + tiers * 12
    m.box('star_v', (c - 1.5, top, c - 6), (c + 1.5, top + 14, c + 6), glow(C("ffe066")))
    m.box('star_h', (c - 1.5, top + 4, c - 9), (c + 1.5, top + 10, c + 9), glow(C("ffe066")))
    m.box('star_c', (c - 3, top + 4, c - 3), (c + 3, top + 10, c + 3), glow(C("fff6c0")))
    for k in range(5):                                                        # 선물 상자 (낡음)
        ang = k * 72 * math.pi / 180 + 0.3; ox, oz = c + math.cos(ang) * 34, c + math.sin(ang) * 34
        col = R.choice([C("b03030"), C("2a5aa8"), C("2f8a4a"), C("d0a030")]); s = R.randint(4, 7)
        m.box('gift%d' % k, (ox - s, 0, oz - s), (ox + s, s * 1.4, oz + s), deco(paint(col, 0.15), lambda im, w, h, f, R: ([im.putpixel((w // 2, y), (245, 230, 140, 255)) for y in range(h)], [im.putpixel((x, h // 2), (245, 230, 140, 255)) for x in range(w)]) if w > 2 else None))
    return m

# ---------------------------------------------------------------- 11. 팔각 분수대 (말라붙음)
def octagon_ring(m, name, c, r, t, y0, y1, mat, topmat=None):
    """팔각 테두리: 곧은 면 4 + 사선 면 4 (계단식 작은 상자)"""
    s = r * 0.414                                    # 팔각 한 변 절반
    tm = per_face(mat, up=topmat) if topmat else mat
    m.box(name + '_n', (c - s, y0, c - r), (c + s, y1, c - r + t), tm); m.box(name + '_s', (c - s, y0, c + r - t), (c + s, y1, c + r), tm)
    m.box(name + '_w', (c - r, y0, c - s), (c - r + t, y1, c + s), tm); m.box(name + '_e', (c + r - t, y0, c - s), (c + r, y1, c + s), tm)
    n = max(3, int((r - s) / 2))
    for q, (sx, sz) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))):
        for i in range(n):
            f = (i + 0.5) / n
            px = c + sx * (s + (r - s) * f); pz = c + sz * (r - (r - s) * f)
            hw = (r - s) / n / 2 + t / 2
            m.box('%s_d%d_%d' % (name, q, i), (px - hw, y0, pz - hw), (px + hw, y1, pz + hw), tm)

def o11():
    m = Model('ic_fountain_dry', '팔각 분수대 (말라붙음)', (6, 6, 2), '팔각 테두리(타일 · 돌 갓) · 마른 바닥 얼룩 · 가운데 받침 · 낙엽 · 쓰레기', seed=111)
    R = random.Random(21); W = 6 * B; c = W / 2
    tile = deco(concrete((190, 196, 200), 6), lambda im, w, h, f, R: ([im.putpixel((x, y), (120, 150, 170, 255)) for x in range(w) for y in range(h) if x % 4 == 0 or y % 4 == 0]) if f not in ('up', 'down') else None)
    cap = concrete((214, 210, 200), 5)
    octagon_ring(m, 'rim', c, 47, 5, 0, 14, tile, cap)
    m.box('floor_a', (c - 43, 0, c - 18), (c + 43, 2, c + 18), deco(concrete((120, 130, 128)), lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), (80, 70, 50, 255)) for _ in range(w * h // 10)] if f == 'up' else None))
    m.box('floor_b', (c - 18, 0, c - 43), (c + 18, 2, c + 43), deco(concrete((120, 130, 128)), lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), (80, 70, 50, 255)) for _ in range(w * h // 10)] if f == 'up' else None))
    m.box('floor_c', (c - 32, 0, c - 32), (c + 32, 2, c + 32), deco(concrete((118, 128, 126)), lambda im, w, h, f, R: [im.putpixel((R.randrange(w), R.randrange(h)), (90, 84, 60, 255)) for _ in range(w * h // 8)] if f == 'up' else None))
    m.cyl_y('ped', c, c, 2, 16, 6, cap)
    m.cyl_y('bowl', c, c, 16, 20, 14, tile)
    m.cyl_y('bowl_in', c, c, 19, 20.5, 11, concrete((110, 116, 112)))
    m.cyl_y('spout', c, c, 20, 28, 2, metal((170, 150, 110)))
    for k in range(14):
        x, z = c + R.uniform(-36, 36), c + R.uniform(-36, 36)
        if (x - c) ** 2 + (z - c) ** 2 < 15 ** 2: continue
        col = R.choice([C("8a6a30"), C("6a5020"), C("a07a3a"), C("ddd8cc")])
        m.box('leaf%d' % k, (x - 1.5, 2, z - 1), (x + 1.5, 2.6, z + 1), flat(col))
    m.box('cup', (c + 20, 2, c - 6), (c + 23, 6, c - 3), flat((220, 60, 50)))
    m.box('paper', (c - 26, 2, c + 10), (c - 18, 2.5, c + 16), flat((228, 226, 216)))
    return m

# ---------------------------------------------------------------- 12. KIBA 경보 해제 패널 (인터컴)
def o12():
    m = Model('ic_alarm_panel', '★ 경보 해제 패널 (인터컴)', (3, 1, 1), '벽걸이 · 화면 · 숫자판 · 스피커 · 빨강/초록 표시등 · 배관', seed=112)
    W = 3 * B
    case = paint(C("d8d8d2"), 0.05)
    m.box('back', (4, 1, 12), (W - 4, 15, 16), case)
    m.box('face', (6, 2, 11), (W - 6, 14, 12), paint(C("e8e8e2"), 0.03))
    m.box('screen', (8, 8, 10.6), (22, 13, 11), deco(flat((30, 60, 40)), lambda im, w, h, f, R: text_on(im, 'ARMED', (90, 255, 120)) if f == 'north' else None))
    for r in range(3):
        for k in range(3):
            m.box('key%d%d' % (r, k), (9 + k * 4, 2.5 + r * 1.8, 10.5), (12 + k * 4, 4 + r * 1.8, 11), flat((70, 70, 74)))
    for i in range(4):
        m.box('spk%d' % i, (27, 3 + i * 2.2, 10.7), (38, 4 + i * 2.2, 11), flat((40, 40, 44)))
    m.box('led_r', (39, 10, 10.5), (41, 12, 11), glow(C("ff3030")))
    m.box('led_g', (39, 6, 10.5), (41, 8, 11), flat((40, 90, 40)))
    m.box('btn', (26, 10, 10.4), (37, 13.5, 11), deco(flat((200, 40, 30)), lambda im, w, h, f, R: text_on(im, 'OFF', (255, 255, 255)) if f == 'north' else None))
    m.box('conduit', (W - 8, 15, 13), (W - 6, 16, 15), metal((150, 150, 150)))
    m.box('label', (6, 14.2, 11.5), (20, 15.2, 12), flat((240, 200, 40)))
    return m

# ---------------------------------------------------------------- 13. IDEA 계산대
def o13():
    m = Model('ic_idea_checkout', 'IDEA 계산대', (2, 4, 2), '컨베이어(고무 벨트) · 금전등록기 · 화면 · 카드 단말 · 스캐너 · 포장대 · 칸막이', seed=113)
    W, D = 2 * B, 4 * B
    body = paint(C("e6e2d6"), 0.06)
    m.box('cab', (6, 0, 0), (W, 14, D), deco(body, lambda im, w, h, f, R: [im.putpixel((x, h - 2), (60, 60, 60, 255)) for x in range(w)] if f in ('west', 'east') else None))
    m.box('kick', (6.5, 0, 0.5), (W - 0.5, 2, D - 0.5), flat((50, 50, 54)))
    m.box('belt', (8, 14, 24), (W - 2, 15, D - 2), deco(flat((26, 26, 28), 4), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 44, 255)) for x in range(w) for y in range(0, h, 2)] if f == 'up' else None))
    m.box('belt_rim', (6, 14, 24), (8, 16, D), metal((170, 172, 176)))
    m.box('belt_rim2', (W - 2, 14, 24), (W, 16, D), metal((170, 172, 176)))
    m.box('scanner', (8, 14, 14), (W - 2, 15, 22), deco(metal((60, 62, 66)), lambda im, w, h, f, R: [im.putpixel((x, y), (200, 40, 40, 255)) for x in range(2, w - 2) for y in range(h // 2, h // 2 + 1)] if f == 'up' else None))
    m.box('scan_glass', (10, 15, 16), (W - 4, 15.4, 20), glass((120, 160, 140), 130))
    m.box('bag', (8, 14, 1), (W - 1, 15, 12), metal((160, 162, 166)))
    m.box('reg', (0, 12, 4), (6, 18, 12), paint(C("2a2a2e"), 0.05))
    m.box('reg_scr', (1, 18, 6), (5, 24, 7), deco(flat((40, 50, 60)), lambda im, w, h, f, R: [im.putpixel((x, y), (60, 90, 120, 255)) for x in range(1, w - 1) for y in range(1, h - 1)] if f in ('west', 'north') else None))
    m.box('reg_pole', (2.5, 18, 7), (3.5, 20, 8), metal((70, 70, 74)))
    m.box('cardterm', (12, 14, 12), (16, 17, 14), deco(flat((30, 30, 34)), lambda im, w, h, f, R: [im.putpixel((x, y), (90, 160, 210, 255)) for x in range(1, w - 1) for y in range(1, 2)] if f == 'up' else None))
    m.box('divider', (9, 15, 40), (W - 3, 16, 42), flat((240, 200, 30)))
    m.box('drawer', (0, 8, 4), (6, 12, 12), paint(C("3a3a3e"), 0.05))
    m.box('lane_no', (W - 2, 14, 0), (W - 1, 30, 1), metal((90, 90, 94)))
    m.box('lane_sign', (W - 5, 26, -0.5), (W + 2, 32, 1.5), deco(flat((40, 90, 170)), lambda im, w, h, f, R: text_on(im, '7', (255, 220, 40)) if f in ('north', 'south') else None))
    return m

# ---------------------------------------------------------------- 14. 고샨 계산대 (컨베이어)
def o14():
    m = Model('ic_goshan_checkout', '고샨 계산대 (컨베이어)', (3, 2, 2), '동서 컨베이어 · 계산원 의자 · 금전등록기 · 사탕 진열대 · 봉투 걸이', seed=114)
    W, D = 3 * B, 2 * B
    body = paint(C("c0392b"), 0.08)
    m.box('cab', (0, 0, 2), (W - 6, 14, 14), body)
    m.box('belt', (0, 14, 3), (W - 14, 15, 13), deco(flat((26, 26, 28), 4), lambda im, w, h, f, R: [im.putpixel((x, y), (40, 40, 44, 255)) for x in range(0, w, 2) for y in range(h)] if f == 'up' else None))
    m.box('rimN', (0, 14, 2), (W - 6, 16, 3), metal((170, 172, 176))); m.box('rimS', (0, 14, 13), (W - 6, 16, 14), metal((170, 172, 176)))
    m.box('scan', (W - 14, 14, 3), (W - 6, 15, 13), metal((70, 72, 76)))
    m.box('reg', (W - 12, 14, 15), (W - 4, 20, 22), paint(C("2a2a2e")))
    m.box('scr', (W - 11, 20, 16), (W - 5, 25, 17), deco(flat((40, 50, 60)), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 110, 150, 255)) for x in range(1, w - 1) for y in range(1, h - 1)]))
    m.box('cashdesk', (W - 16, 0, 14), (W, 14, 30), paint(C("e6e2d6"), 0.06))
    m.box('chair_seat', (W - 12, 9, 22), (W - 4, 10.5, 30), fabric(C("2a2a2e")))
    m.box('chair_post', (W - 9, 0, 25), (W - 7, 9, 27), metal((80, 80, 84)))
    m.box('chair_back', (W - 12, 10.5, 29), (W - 4, 18, 30.5), fabric(C("2a2a2e")))
    m.box('candy_rack', (W - 6, 0, 0), (W, 22, 8), paint(C("9aa0a4"), 0.05))
    for k in range(4):
        m.box('candy%d' % k, (W - 6.5, 2 + k * 5, 0.5), (W - 0.5, 5.5 + k * 5, 7.5), products(gap=0.15))
    m.box('bags', (2, 16, 13.5), (10, 24, 14.5), flat((235, 235, 230), 4))
    return m

# ---------------------------------------------------------------- 15. 사무 책상 (Admin · Logistics)
def o15():
    m = Model('ic_office_desk', '사무 책상 (Admin · Logistics)', (4, 2, 1), '서랍장 · 서류 더미 · 바인더 · 전화 · 열쇠 고리판 · 키보드', seed=115)
    W, D = 4 * B, 2 * B
    top = wood(C("a8865a")); grey = paint(C("8a8e92"), 0.06)
    m.box('top', (0, 11, 2), (W, 12.5, D), top)
    m.box('legL', (1, 0, 3), (3, 11, D - 1), grey)
    m.box('ped', (W - 18, 0, 3), (W - 1, 11, D - 1), grey)
    for k in range(3):
        m.box('drw%d' % k, (W - 17.5, 1 + k * 3.3, 2.5), (W - 1.5, 3.8 + k * 3.3, 3), deco(paint(C("9a9ea2")), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (40, 40, 44, 255)) for x in range(w // 2 - 2, w // 2 + 2)] if f == 'north' else None))
    m.box('modesty', (3, 4, D - 3), (W - 18, 11, D - 2), grey)
    for k in range(4):
        m.box('paper%d' % k, (6 + k * 0.5, 12.5 + k * 0.7, 6 - k * 0.3), (16 + k * 0.5, 13.2 + k * 0.7, 18 - k * 0.3), flat((236, 234, 226)))
    for k in range(4):
        col = [C("2c5e94"), C("b03030"), C("2f8a4a"), C("222222")][k]
        m.box('binder%d' % k, (22 + k * 2.2, 12.5, D - 10), (24 + k * 2.2, 22, D - 3), deco(flat(col), lambda im, w, h, f, R: [im.putpixel((x, h // 3), (240, 240, 240, 255)) for x in range(w)] if f in ('north', 'west', 'east') else None))
    m.box('phone', (W - 14, 12.5, 6), (W - 7, 14, 12), flat((40, 40, 44)))
    m.box('handset', (W - 14, 14, 6.5), (W - 12, 15, 11.5), flat((30, 30, 32)))
    m.box('kb', (24, 12.5, 4), (40, 13.3, 9), deco(flat((50, 50, 54)), lambda im, w, h, f, R: [im.putpixel((x, y), (90, 90, 96, 255)) for x in range(0, w, 2) for y in range(0, h, 2)] if f == 'up' else None))
    m.box('keyboard_hook', (44, 12.5, D - 3), (56, 22, D - 2), deco(wood(C("6a4a2a")), lambda im, w, h, f, R: [im.putpixel((x, 3), (210, 190, 80, 255)) for x in range(2, w - 1, 3)] if f == 'north' else None))
    for k in range(3):
        m.box('key%d' % k, (46 + k * 3, 17, D - 3.5), (47 + k * 3, 20, D - 3), metal((200, 180, 90)))
    return m

# ---------------------------------------------------------------- 16. 모래주머니 진지
def sandbags(m, name, x0, x1, z0, z1, layers, R, along='x', y0=0):
    bag_l, bag_h = 14, 5
    for L in range(layers):
        off = (bag_l / 2) * (L % 2)
        a = (x0 if along == 'x' else z0) - off
        end = x1 if along == 'x' else z1
        k = 0
        while a < end:
            a0, a1 = max(a, x0 if along == 'x' else z0), min(a + bag_l - 0.6, end)
            if a1 - a0 > 3:
                c = mix(C("b7a37a"), C("8a7a56"), R.random())
                y = y0 + L * bag_h
                sq = R.uniform(0, 0.8)
                if along == 'x':
                    m.box('%s_%d_%d' % (name, L, k), (a0, y, z0 + sq), (a1, y + bag_h - 0.3, z1 - sq), deco(fabric(c), lambda im, w, h, f, R: [im.putpixel((x, y), (120, 104, 70, 255)) for x in (0, w - 1) for y in range(h)] if f in ('north', 'south') else None))
                else:
                    m.box('%s_%d_%d' % (name, L, k), (x0 + sq, y, a0), (x1 - sq, y + bag_h - 0.3, a1), deco(fabric(c), lambda im, w, h, f, R: [im.putpixel((x, y), (120, 104, 70, 255)) for x in (0, w - 1) for y in range(h)] if f in ('west', 'east') else None))
            a += bag_l; k += 1

def o16():
    m = Model('ic_sandbag_wall', '모래주머니 진지', (6, 2, 2), '엇갈려 쌓은 자루 6단 · 묶은 끝 · 뒤 받침 줄', seed=116)
    R = random.Random(26)
    sandbags(m, 'front', 0, 96, 2, 16, 6, R)
    sandbags(m, 'back', 4, 92, 16, 28, 3, R)
    m.box('ammo', (40, 15, 18), (50, 21, 24), paint(C("4a5a32"), 0.1))
    return m

# ---------------------------------------------------------------- 17. 공사 구역 철망 펜스
def mesh(col=(160, 164, 168)):
    def fn(w, h, face, R):
        a = np.zeros((h, w, 4), np.uint8)
        for y in range(h):
            for x in range(w):
                if (x + y) % 4 == 0 or (x - y) % 4 == 0: a[y, x] = col + (255,)
        return Image.fromarray(a, 'RGBA')
    return fn

def o17():
    m = Model('ic_construction_fence', '공사 구역 철망 펜스', (1, 16, 3), '판 4장 · 콘크리트 받침 · 죔쇠 · 철망(구멍 뚫림) · 경고판', seed=117)
    D = 16 * B; H = 3 * B
    n = 4; pw = D / n
    for i in range(n):
        z0 = i * pw
        m.box('foot%d' % i, (2, 0, z0 - 3), (14, 4, z0 + 3), concrete((150, 150, 146)))
        m.box('tubeA%d' % i, (7, 2, z0 + 0.5), (9, H - 2, z0 + 2), metal((180, 182, 186)))
        m.box('tubeB%d' % i, (7, 2, z0 + pw - 2), (9, H - 2, z0 + pw - 0.5), metal((180, 182, 186)))
        m.box('tubeT%d' % i, (7, H - 4, z0 + 0.5), (9, H - 2, z0 + pw - 0.5), metal((180, 182, 186)))
        m.box('tubeL%d' % i, (7, 2, z0 + 0.5), (9, 4, z0 + pw - 0.5), metal((180, 182, 186)))
        m.box('mesh%d' % i, (7.8, 4, z0 + 2), (8.2, H - 4, z0 + pw - 2), mesh())
        m.box('clamp%d' % i, (6.5, 20, z0 - 1), (9.5, 23, z0 + 1), metal((90, 90, 94)))
    m.box('foot_end', (2, 0, D - 3), (14, 4, D + 3), concrete((150, 150, 146)))
    m.box('sign', (6.5, 20, 100), (7.5, 34, 124), deco(flat((250, 214, 40)), lambda im, w, h, f, R: (text_on(im, '진입 금지', (30, 30, 30), (1, 2, w - 1, h // 2)), [im.putpixel((x, y), (30, 30, 30, 255)) for x in range(w) for y in range(h - 3, h) if (x // 2) % 2 == 0]) if f in ('west', 'east') else None))
    m.box('tape', (7.6, 30, 0), (8.4, 31, D), deco(flat((240, 60, 40)), lambda im, w, h, f, R: [im.putpixel((x, y), (250, 250, 250, 255)) for x in range(w) for y in range(h) if (x // 4) % 2 == 0] if f in ('west', 'east') else None))
    return m

# ---------------------------------------------------------------- 18 · 19. 팔각 아트리움 유리 난간
def railing(key, title, seed, broken=False):
    m = Model(key, title, (13, 1, 1), '스테인리스 기둥 · 유리판(셰이더 투과) · 위 손잡이 · 바닥 홈' + (' · 깨진 판 1장' if broken else ''), seed=seed)
    W = 13 * B
    st = metal((200, 204, 208), 8)
    m.box('base', (0, 0, 5), (W, 2, 11), metal((150, 152, 156)))
    m.box('top', (0, 15, 6), (W, 16.5, 10), st)
    n = 6; pw = W / n
    for i in range(n + 1):
        x = min(W - 2, i * pw)
        m.box('post%d' % i, (x, 0, 6.5), (x + 2, 15, 9.5), st)
    for i in range(n):
        x0 = i * pw + 2.5; x1 = (i + 1) * pw - 0.5
        if broken and i == 2:
            m.box('shard%d' % i, (x0, 2, 7.6), (x0 + 8, 8, 8.4), glass((180, 215, 225), 110))
            m.box('shard_b%d' % i, (x1 - 6, 2, 7.6), (x1, 11, 8.4), glass((180, 215, 225), 110))
            m.box('debris%d' % i, (x0, -0.1, 0), (x1, 0.4, 5), glass((200, 225, 230), 150))
            continue
        m.box('glass%d' % i, (x0, 2, 7.6), (x1, 15, 8.4), glass((180, 215, 225), 90))
        for y in (4, 12):
            m.box('clip%d_%d' % (i, y), (x0 - 0.5, y, 7), (x0 + 1.5, y + 1.5, 9), st)
    return m
def o18(): return railing('ic_rail_w', '팔각 아트리움 (서) 유리 난간', 118)
def o19(): return railing('ic_rail_e', '팔각 아트리움 (동) 유리 난간', 119, broken=True)

# ---------------------------------------------------------------- 20. Object-14 컨테이너 (원격 개방)
def o20():
    m = Model('ic_object14', '아르케 제약 비밀 컨테이너 (원격 개방)', (8, 3, 3), '두꺼운 철판 · 보강 띠 · 유압 경첩 · 상태 표시등 · 원격 수신기 · 스텐실 번호', seed=120)
    W, D, H = 8 * B, 3 * B, 3 * B
    od = C("4f5a3a")
    body = deco(paint(od, 0.1), lambda im, w, h, f, R: [im.putpixel((x, y), shade(od, 0.7) + (255,)) for x in range(w) for y in range(h) if x % 16 in (0, 1)] if f in ('north', 'south') else None)
    m.box('body', (1, 2, 1), (W - 1, H - 2, D - 1), body)
    m.box('skid1', (4, 0, 2), (W - 4, 2, 8), paint(shade(od, 0.6))); m.box('skid2', (4, 0, D - 8), (W - 4, 2, D - 2), paint(shade(od, 0.6)))
    m.box('lid', (0, H - 6, 0), (W, H - 2, D), paint(shade(od, 1.05), 0.08))
    m.box('lid_top', (2, H - 2, 2), (W - 2, H, D - 2), paint(od, 0.06))
    for x in (0, W - 3):
        m.box('corner%d' % x, (x, 0, 0), (x + 3, H, D), paint(shade(od, 0.75), 0.1))
    for x in (24, 64, 104):
        m.box('band%d' % x, (x, 2, 0.4), (x + 3, H - 6, D - 0.4), paint(shade(od, 0.8), 0.1))
    for x in (12, 52, 92):
        m.box('hinge%d' % x, (x, H - 7, D - 0.2), (x + 10, H - 3, D + 2), metal((90, 92, 90)))
        m.box('piston%d' % x, (x + 3, H - 18, D + 0.5), (x + 5, H - 7, D + 2), metal((170, 170, 170)))
    m.box('stencil', (40, 18, 0.6), (88, 30, 1), deco(flat(od, 2), lambda im, w, h, f, R: text_on(im, '14', (230, 220, 180)) if f == 'north' else None))
    m.box('recv', (W - 16, H - 6, -2), (W - 6, H - 2, 0), paint(C("2a2a2a")))
    m.box('ant', (W - 8, H - 2, -1.5), (W - 7, H + 10, -0.5), metal((60, 60, 60)))
    m.box('led', (W - 15, H - 5, -2.3), (W - 12, H - 3, -2), glow(C("ff3a2a")))
    m.box('lock', (8, 20, -1.5), (16, 28, 1), metal((60, 62, 66)))
    return m

OBJS = [(1, o1), (2, o2), (3, o3), (4, o4), (5, o5), (5, o5b), (6, o6), (7, o7), (8, o8), (9, o9), (10, o10),
        (11, o11), (12, o12), (13, o13), (14, o14), (15, o15), (16, o16), (17, o17), (18, o18), (19, o19), (20, o20)]

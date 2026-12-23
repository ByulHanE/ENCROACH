"""배치표 크기에 맞춘 변형 (12/13 구조물 단계): 커피 바 13 · 17칸, 컨테이너 더미 10칸(동서), 원형 행거 2×2."""
from ic_core import *
from ic_objs_a import container
from ic_objs_c import o65, garments, lbl

def coffee(Wb):
    base = o65(); W = Wb * 16
    m = Model('ic_coffee_bar_%d' % Wb, '커피 바 (%d칸)' % Wb, (Wb, 2, 3), base.note, seed=base.seed + Wb)
    full = ('counter', 'top', 'back', 'backtop')
    for name, lo, hi, mat in base.boxes:
        lo = list(lo); hi = list(hi)
        if name in full: hi[0] = W
        elif hi[0] > W:
            d = hi[0] - W + 2; lo[0] -= d; hi[0] -= d
        m.box(name, lo, hi, mat)
    if Wb > 14:                                                            # 늘어난 자리: 컵 탑 · 냅킨
        for k in range(3): m.box('xcup%d' % k, (228 + k * 6, 16.5, 6), (232 + k * 6, 24 + k * 2, 10), flat((244, 244, 240)))
        m.box('xnap', (250, 16.5, 4), (258, 21, 10), metal((190, 190, 194)))
    return m

def o_e1(): return coffee(13)
def o_e2(): return coffee(17)
def o_e3(): return container('ic_container_pile10', '컨테이너 더미 (10칸 · 녹슨 · 문 열림)', 10, 'x', C("52708a"), 213, '녹 · 찌그러짐 · 문 열림 · 안에 상자', 0.35, True, True)
def o_e4():
    m = Model('ic_round_rack_s', '원형 행거 (작은 것 2×2)', (2, 2, 2), '크롬 둥근 봉 · 둘레 옷 · 가운데 기둥 · 받침 · 가격 팻말', seed=214)
    m.box('base', (8, 0, 8), (24, 1.5, 24), metal((90, 90, 96)))
    m.box('post', (15, 1.5, 15), (17, 22, 17), metal((200, 200, 204)))
    for a0, a1, b0, b1 in ((3, 29, 3, 5), (3, 29, 27, 29), (3, 5, 5, 27), (27, 29, 5, 27)):
        m.box('ring%d%d' % (a0, b0), (a0, 22, b0), (a1, 23, b1), metal((210, 210, 214)))
    m.box('garN', (4, 6, 0.5), (28, 22, 7), per_face(garments(), up=flat((60, 60, 64))))
    m.box('garS', (4, 6, 25), (28, 22, 31.5), per_face(garments(), up=flat((60, 60, 64))))
    m.box('garW', (0.5, 6, 7), (7, 22, 25), per_face(garments(), up=flat((60, 60, 64))))
    m.box('garE', (25, 6, 7), (31.5, 22, 25), per_face(garments(), up=flat((60, 60, 64))))
    m.box('tag', (14, 23, 15.5), (18, 30, 16.5), deco(flat((245, 236, 120)), lbl('-30%', (200, 30, 30), ('north', 'south'))))
    return m
OBJS = [(65, o_e1), (65, o_e2), (8, o_e3), (55, o_e4)]

# ---------------------------------------------------------------- 아케이드 게임기 (한 대씩 · 12/13 사용자: 길게 줄지어 있지 않음)
def arcade_single(v):
    cols = [(C("1e3a8a"), C("40e0ff"), C("ffb030"), '파랑 · 격투'), (C("8a1e1e"), C("ff60c0"), C("ff4060"), '빨강 · 레이싱'), (C("1a1a1e"), C("80ff60"), C("60a0ff"), '검정 · 슈팅')][v]
    body_c, scr_c, marq_c, name = cols
    m = Model('ic_arcade_%d' % (v + 1), '아케이드 게임기 (%s)' % name, (1, 2, 4),
              '한 대씩 따로 섬 · 옆면 그림 · T자 테두리 · 화면(빛남) · 간판(빛남) · 조작판(조이스틱 · 버튼 6) · 동전 문 · 발판 · 뒤 환기구 · 전원선', seed=400 + v)
    R = random.Random(410 + v)
    def side_art(im, w, h, f, R, c=body_c):
        if f not in ('west', 'east'): return
        d = ImageDraw.Draw(im)
        for i in range(0, w + h, 7):
            d.line((i, 0, i - h * 0.6, h), fill=mix(c, (255, 220, 80), 0.55) + (255,), width=2)
        d.ellipse((w * 0.25, h * 0.2, w * 0.75, h * 0.45), fill=mix(c, (255, 255, 255), 0.35) + (255,))
    body = deco(paint(body_c, 0.05), side_art)
    trim = flat((26, 26, 28), 3)
    # 몸통: 아래 상자(z 6..28) + 위 화면부(z 14..28) · 앞이 북쪽(z 작은 쪽)
    m.box('cab_low', (1, 2, 8), (15, 30, 28), body)
    m.box('cab_up', (1, 30, 14), (15, 58, 28), body)
    m.box('slope', (1, 26, 6), (15, 30, 14), body)
    m.box('kick', (1.5, 0, 8.5), (14.5, 2, 27.5), flat((20, 20, 22)))
    for x0 in (0.6, 14.4):
        m.box('trimF%d' % x0, (x0, 2, 7.8), (x0 + 1, 30, 8.4), trim)
        m.box('trimU%d' % x0, (x0, 30, 13.8), (x0 + 1, 58, 14.4), trim)
    m.box('panel', (0.5, 28, 1.5), (15.5, 31, 9), paint(shade(body_c, 0.6), 0.03))
    m.box('panel_art', (1, 31, 2), (15, 31.3, 8.5), deco(flat(mix(body_c, (230, 230, 230), 0.25)), lambda im, w, h, f, R: [im.putpixel((x, y), (30, 30, 30, 255)) for x in range(w) for y in range(h) if (x + y) % 6 == 0] if f == 'up' else None))
    m.box('stick_base', (3, 31.3, 4), (6, 31.8, 7), flat((20, 20, 20)))
    m.box('stick', (4, 31.8, 5), (5, 35, 6), metal((180, 180, 184)))
    m.box('ball', (3.5, 35, 4.5), (5.5, 37, 6.5), flat((220, 30, 30)))
    for k in range(6):
        bx = 8 + (k % 3) * 2.3; bz = 3.5 + (k // 3) * 2.4
        m.box('btn%d' % k, (bx, 31.3, bz), (bx + 1.6, 32, bz + 1.6), glow(R.choice([C("30c0ff"), C("ffe030"), C("40ff60"), C("ff4060")])))
    m.box('start', (12.5, 31.3, 7), (14, 31.8, 8.2), glow(C("ffffff")))
    m.box('bezel', (1.5, 34, 13.4), (14.5, 56, 14), flat((14, 14, 16)))
    m.box('screen', (2.5, 36, 13.2), (13.5, 54, 13.6), deco(glow(scr_c), lambda im, w, h, f, R: ([im.putpixel((x, y), (20, 20, 40, 255)) for x in range(w) for y in range(0, h, 2)], [im.putpixel((R.randrange(w), R.randrange(h)), (255, 255, 255, 255)) for _ in range(6)]) if f == 'north' else None))
    m.box('marquee', (0.5, 58, 11), (15.5, 64, 28), per_face(paint(shade(body_c, 0.7)), north=deco(glow(marq_c), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (255, 255, 255, 255)) for x in range(2, w - 2) if x % 3])))
    m.box('spk', (2, 56, 13.6), (14, 58, 14.2), deco(flat((30, 30, 32)), lambda im, w, h, f, R: [im.putpixel((x, 0), (90, 90, 96, 255)) for x in range(0, w, 2)]))
    m.box('coin_door', (4, 10, 7.6), (12, 20, 8), deco(metal((150, 150, 154)), lambda im, w, h, f, R: ([im.putpixel((x, 3), (220, 40, 40, 255)) for x in range(2, 6)], [im.putpixel((x, 3), (220, 40, 40, 255)) for x in range(w - 6, w - 2)], [im.putpixel((w // 2, y), (30, 30, 30, 255)) for y in range(6, 9)]) if f == 'north' else None))
    m.box('vent', (4, 34, 28), (12, 50, 28.4), deco(flat((30, 30, 32)), lambda im, w, h, f, R: [im.putpixel((x, y), (60, 60, 64, 255)) for x in range(w) for y in range(0, h, 2)] if f == 'south' else None))
    m.box('cord', (7, 0, 28), (8, 6, 31), flat((20, 20, 20)))
    return m
def o_a1(): return arcade_single(0)
def o_a2(): return arcade_single(1)
def o_a3(): return arcade_single(2)
OBJS += [(54, o_a1), (54, o_a2), (54, o_a3)]

# ---------------------------------------------------------------- 가게 간판 (12/13 · 도면 가게 이름 · 빛나지 않는 칠한 간판 — 제거된 설비 '네온사인'은 다시 넣지 않음)
FONT57 = {
 'A': '01110 10001 10001 11111 10001 10001 10001', 'B': '11110 10001 10001 11110 10001 10001 11110', 'C': '01111 10000 10000 10000 10000 10000 01111',
 'D': '11110 10001 10001 10001 10001 10001 11110', 'E': '11111 10000 10000 11110 10000 10000 11111', 'F': '11111 10000 10000 11110 10000 10000 10000',
 'G': '01111 10000 10000 10011 10001 10001 01111', 'H': '10001 10001 10001 11111 10001 10001 10001', 'I': '11111 00100 00100 00100 00100 00100 11111',
 'J': '00111 00010 00010 00010 00010 10010 01100', 'K': '10001 10010 10100 11000 10100 10010 10001', 'L': '10000 10000 10000 10000 10000 10000 11111',
 'M': '10001 11011 10101 10101 10001 10001 10001', 'N': '10001 11001 10101 10011 10001 10001 10001', 'O': '01110 10001 10001 10001 10001 10001 01110',
 'P': '11110 10001 10001 11110 10000 10000 10000', 'Q': '01110 10001 10001 10001 10101 10010 01101', 'R': '11110 10001 10001 11110 10100 10010 10001',
 'S': '01111 10000 10000 01110 00001 00001 11110', 'T': '11111 00100 00100 00100 00100 00100 00100', 'U': '10001 10001 10001 10001 10001 10001 01110',
 'V': '10001 10001 10001 10001 10001 01010 00100', 'W': '10001 10001 10001 10101 10101 10101 01010', 'X': '10001 10001 01010 00100 01010 10001 10001',
 'Y': '10001 10001 01010 00100 00100 00100 00100', 'Z': '11111 00001 00010 00100 01000 10000 11111', '9': '01110 10001 10001 01111 00001 00010 01100',
 '0': '01110 10001 10011 10101 11001 10001 01110', '1': '00100 01100 00100 00100 00100 00100 01110', '2': '01110 10001 00001 00010 00100 01000 11111',
 '3': '11110 00001 00001 01110 00001 00001 11110', '5': '11111 10000 11110 00001 00001 10001 01110', '6': '00110 01000 10000 11110 10001 10001 01110',
 '8': '01110 10001 10001 01110 10001 10001 01110', ',': '00000 00000 00000 00000 00110 00100 01000',
 '-': '00000 00000 00000 11111 00000 00000 00000', '4': '00010 00110 01010 10010 11111 00010 00010', '7': '11111 00001 00010 00100 01000 01000 01000',
 "'": '00100 00100 01000 00000 00000 00000 00000', ' ': '00000 00000 00000 00000 00000 00000 00000'}
NEON_SHOPS = [  # (번호, 도면 가게 이름, 관 색, 글자 색) — 12/13 사용자: 도면의 가게 이름 그대로 · 간판 모양은 가게마다 오리지널 (원작 로고는 따라 하지 않음)
    (1, 'NORTEX', '9fd0ff', '1a2a5a'), (2, 'DINO CLOTHES', '40e070', 'd0ffd8'), (3, 'TREND', 'a050ff', 'efe0ff'), (4, 'MODE7', '40d8ff', 'd0f6ff'),
    (5, 'KOSTIN', 'ffb030', 'ffe6a8'), (6, 'TOP BRAND', 'ff4060', 'ffffff'), (7, 'BOOTS4LIFE', 'ffe030', 'fffbd0'), (8, "REVI'S", '4070ff', '20222a'),
    (9, 'THE NATIONAL', '40ffd0', 'd0fff4'), (10, 'YUSHKA WEAR', 'ff70a0', 'ffe0ec'), (11, 'EASTLAND', 'ff8a30', 'ffe8d0'), (12, 'SARA', 'e060ff', '1e1e22'), (13, 'URBAN CLOTHES', '60ff60', 'e0ffe0')]
NEON_STYLE = {  # 글꼴: bold 굵게 · italic 기울임 · serif 끝 꺾쇠 · tall 홀쭉 · halo 어두운 글자 + 빛 테두리 · track 자간
                # 바탕: panel 색 · light = 바탕이 빛나는 라이트박스 / 테두리: tube · double · corners · under · none / 장식: stars · arrow · dots · bar
    1: dict(font={'bold'}, panel='f4f6fa', light=True, border='none', deco='bar'),
    2: dict(font={'bold'}, panel='14241a', border='tube', deco='dots', lines=('DINO', 'CLOTHES')),
    3: dict(font={'italic'}, panel='1a1024', border='none', deco='swoosh'),
    4: dict(font={'tall'}, panel='0e1a22', border='double', deco=None),
    5: dict(font={'serif'}, panel='2a1c10', border='corners', deco=None, track=1),
    6: dict(font={'bold'}, panel='b0182c', light=False, border='none', deco='stars', lines=('TOP', 'BRAND')),
    7: dict(font=set(), panel='1e1e22', border='tube', deco='arrow'),
    8: dict(font={'bold', 'halo'}, panel='e8eaf0', light=True, border='none', deco=None),
    9: dict(font={'serif'}, panel='0c1e1c', border='under', deco=None, lines=('THE', 'NATIONAL'), small_first=True),
    10: dict(font={'italic', 'bold'}, panel='241018', border='tube', deco=None, lines=('YUSHKA', 'WEAR')),
    11: dict(font={'tall', 'bold'}, panel='1e1610', border='none', deco='bar'),
    12: dict(font={'halo'}, panel='1e1e22', border='none', deco=None, track=2),
    13: dict(font={'bold'}, panel='2a2c2e', border='corners', deco=None, lines=('URBAN', 'CLOTHES')),
}

def neon_named(i, name, tube, txt):
    st = NEON_STYLE[i]
    m = Model('ic_shop_sign_%d' % i, '가게 간판 · %s' % name, (1, 6, 3), '가게 이름 간판 (도면 이름 · 오리지널 모양 · 빛나지 않는 칠한 간판 — 네온사인은 제거된 설비라 쓰지 않음) · 앞 = 서쪽 (가로 1칸 벽걸이)', seed=500 + i)
    D, H = 96, 48
    R = random.Random(600 + i)
    light = st.get('light', False)
    m.box('back', (12, 4, 2), (16, H - 4, D - 2), paint(C("1e1e22"), 0.04))
    m.box('panel', (11.6, 7, 4), (12, H - 7, D - 4), flat(C(st['panel'])) if light else flat(C(st['panel'])))
    tcol = C(tube); neon = paint(tcol, 0.04)          # 테두리 · 장식 = 칠한 띠 (관 아님)
    b = st['border']
    if b in ('tube', 'double'):
        for k, inset in enumerate((0, 2) if b == 'double' else (0,)):
            m.box('tT%d' % k, (10.5, H - 9 - inset, 6 + inset), (11.5, H - 8 - inset, D - 6 - inset), neon); m.box('tB%d' % k, (10.5, 8 + inset, 6 + inset), (11.5, 9 + inset, D - 6 - inset), neon)
            m.box('tL%d' % k, (10.5, 8 + inset, 6 + inset), (11.5, H - 8 - inset, 7 + inset), neon); m.box('tR%d' % k, (10.5, 8 + inset, D - 7 - inset), (11.5, H - 8 - inset, D - 6 - inset), neon)
    elif b == 'corners':
        for zc, sz in ((6, 1), (D - 6, -1)):
            for yc, sy in ((8, 1), (H - 8, -1)):
                z0, z1 = sorted((zc, zc + sz * 8)); y0, y1 = sorted((yc, yc + sy * 1)); m.box('cH%d%d' % (zc, yc), (10.5, y0, z0), (11.5, y1, z1), neon)
                z0, z1 = sorted((zc, zc + sz * 1)); y0, y1 = sorted((yc, yc + sy * 6)); m.box('cV%d%d' % (zc, yc), (10.5, y0, z0), (11.5, y1, z1), neon)
    elif b == 'under':
        m.box('under', (10.5, 9, 14), (11.5, 10, D - 14), neon)
    # ---------------- 글자
    f = st['font']; track = st.get('track', 0)
    gw = 6 if 'bold' in f else 5                                         # 글자 폭 (점)
    lines = list(st.get('lines', (name,)))
    small_first = st.get('small_first', False)
    span = D - (34 if st.get('deco') == 'stars' or st['border'] == 'corners' else 20)
    ky = 1.5 if 'tall' in f else 1.0
    def cols(t): return len(t) * (gw + 1 + track) - 1 - track
    scale = [0.6 if (small_first and k == 0) else 1.0 for k in range(len(lines))]
    px = min(2.6, min(span / (cols(t) * sc) for t, sc in zip(lines, scale)), 26.0 / (sum(7 * ky * sc for sc in scale) + 2.5 * (len(lines) - 1)))
    blockh = px * (sum(7 * ky * sc for sc in scale) + 2.5 * (len(lines) - 1))
    lit = flat(C(txt)) if (light or 'halo' in f) else flat(C(txt))
    halo = flat(tcol)
    y_top = H / 2 + blockh / 2 + (2 if st.get('deco') in ('arrow', 'swoosh', 'bar') else 0)
    for ln_i, text in enumerate(lines):
        p = px * scale[ln_i]; py = p * ky
        tw = p * cols(text); z0 = (D - tw) / 2
        for li, ch in enumerate(text):
            rows = FONT57[ch].split()
            for r, row in enumerate(rows):
                bits = [c == '1' for c in row]
                if 'bold' in f: bits = [bits[k] or (k > 0 and bits[k - 1]) for k in range(5)] + [bits[4]]
                sh = (6 - r) * p * 0.28 if 'italic' in f else 0
                c = 0
                while c < len(bits):
                    if bits[c]:
                        c1 = c
                        while c1 < len(bits) and bits[c1]: c1 += 1
                        za = z0 + (li * (gw + 1 + track) + c) * p + sh; zb = za + (c1 - c) * p
                        if 'serif' in f and r in (0, 6) and c1 - c == 1: za -= p * 0.5; zb += p * 0.5
                        yy = y_top - r * py
                        m.box('g%d_%d_%d_%d' % (ln_i, li, r, c), (10.8, yy - py, za), (11.6, yy, zb), lit)
                        if 'halo' in f: m.box('h%d_%d_%d_%d' % (ln_i, li, r, c), (11.2, yy - py - p * 0.45, za - p * 0.45), (11.6, yy + p * 0.45, zb + p * 0.45), halo)
                        c = c1
                    else: c += 1
        y_top -= py * 7 + px * 2.5
    # ---------------- 장식
    dco = st.get('deco')
    if dco == 'stars':
        for zc in (10, D - 13):
            m.box('starH%d' % zc, (10.6, H / 2 - 0.6, zc), (11.6, H / 2 + 0.6, zc + 3), neon); m.box('starV%d' % zc, (10.6, H / 2 - 1.8, zc + 0.9), (11.6, H / 2 + 1.8, zc + 2.1), neon)
    elif dco == 'dots':
        for k in range(10): m.box('dot%d' % k, (10.7, 10.5, 12 + k * 7.6), (11.6, 11.5, 13 + k * 7.6), flat(mix(tcol, (255, 255, 255), 0.4)))
    elif dco == 'arrow':
        m.box('arrow', (10.6, 10.5, 22), (11.6, 11.5, D - 26), neon)
        for k in range(4): m.box('ah%d' % k, (10.6, 10.5 - k * 0.8 + 0.5, D - 26 + k), (11.6, 11.5 + k * 0.8 - 0.5, D - 25 + k), neon)
    elif dco == 'swoosh':
        for k in range(12): m.box('sw%d' % k, (10.6, 10 + abs(k - 6) * 0.35, 16 + k * 5.5), (11.6, 11 + abs(k - 6) * 0.35, 22 + k * 5.5), neon)
    elif dco == 'bar':
        m.box('bar', (10.6, 9.5, 18), (11.6, 11, D - 18), flat(tcol) if not light else flat(C(txt)))
    for z in (10, D - 12): m.box('bracket%d' % z, (14, H - 4, z), (16, H, z + 2), metal((80, 80, 84)))
    return m

OBJS += [(50, (lambda a=a: neon_named(*a))) for a in NEON_SHOPS]

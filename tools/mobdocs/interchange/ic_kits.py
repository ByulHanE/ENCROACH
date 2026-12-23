"""인터체인지 조립 블록 (길이가 제각각인 랙 · 진열대 · 벽 선반 · 난간).
모델 길이 = 끝 1칸 + 반복 P칸 + 끝 1칸 (길이 축 = 모델 x). 배치할 때 길이 N 칸이면 [끝A] + [반복 0..P-1 을 돌려가며 N-2칸] + [끝B].
반복 조각 0 의 앞 경계(x=16·(1+P·m))에 기둥이 오게 만들어서, 어떤 길이로 끊어도 기둥 · 보가 끊기지 않음.
깊이 D = 모델 z 칸 수 (양면 랙 · 곤돌라 1~4칸 / 벽걸이 1칸, 벽 = 남쪽 z=16 · 앞 = 북쪽)."""
from ic_core import *
from ic_objs_a import products, boxes_stack, pallet, RACK_BLUE, BEAM_ORANGE, GALV, B
from ic_objs_c import garments, folded, meds

def kit_model(key, title, P, D, H, note, seed):
    m = Model(key, title, (P + 2, D, H), note, seed=seed)
    m.kit = {'P': P}
    return m

def posts_x(P, L):
    """기둥 x 위치 (px): 0, 16, 16+16P, ... , 끝"""
    xs = [0] + [16 + 16 * P * k for k in range(0, 99) if 16 + 16 * P * k < L * 16 - 4] + [L * 16 - 3]
    return sorted(set(xs))

# ---------------------------------------------------------------- 랙 (IDEA 팔레트 랙)
def kit_rack(D):
    P, H = 3, 8; L = P + 2
    m = kit_model('ic_kit_rack_d%d' % D, 'IDEA 팔레트 랙 조립 (깊이 %d)' % D, P, D, H, '끝 1 + 반복 3 + 끝 1 · 칸마다 팔레트 짐 · 빈 칸', 300 + D)
    R = random.Random(30 + D); Dp = D * 16; up = paint(RACK_BLUE, 0.05)
    zz = [1, Dp - 4] if D > 1 else [1, 12]
    for x in posts_x(P, L):
        for z in zz:
            m.box('up%d_%d' % (x, z), (x, 0, z), (x + 3, H * 16, z + 3), deco(up, lambda im, w, h, f, R: [im.putpixel((1, y), (30, 40, 60, 255)) for y in range(2, h, 4)] if w >= 3 else None))
            m.box('ft%d_%d' % (x, z), (x - 0.5, 0, z - 0.5), (x + 3.5, 1, z + 3.5), metal(GALV))
        for j in range(6): m.box('br%d_%d' % (x, j), (x + 1, 8 + j * 20, zz[0] + 3), (x + 2, 9.2 + j * 20, zz[1]), paint(RACK_BLUE, 0.02))
    beam = deco(paint(BEAM_ORANGE, 0.06), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (250, 236, 120, 255)) for x in range(2, w - 2, 9)] if f in ('north', 'south') and h > 2 else None)
    levels = [3, 46, 88]
    for c in range(L):
        x0, x1 = c * 16, c * 16 + 16
        for Lv, y in enumerate(levels):
            if y > 3:
                m.box('bF%d_%d' % (c, Lv), (x0, y - 4, zz[0]), (x1, y, zz[0] + 2), beam)
                m.box('bB%d_%d' % (c, Lv), (x0, y - 4, zz[1] + 1), (x1, y, zz[1] + 3), beam)
                m.box('dk%d_%d' % (c, Lv), (x0, y - 1, zz[0] + 2), (x1, y, zz[1] + 1), deco(metal(GALV, 6, False), lambda im, w, h, f, R: [im.putpixel((x, yy), (90, 94, 98, 255)) for x in range(0, w, 3) for yy in range(0, h, 3)] if f == 'up' else None))
            if R.random() < 0.2: continue
            hmax = (levels[Lv + 1] - y - 9) if Lv + 1 < len(levels) else 30
            pz0, pd = zz[0] + 3, max(6, zz[1] - zz[0] - 3)
            pallet(m, 'p%d_%d' % (c, Lv), x0 + 1.5, pz0, y, 13, pd)
            if R.random() < 0.6: boxes_stack(m, 'g%d_%d' % (c, Lv), x0 + 2, pz0 + 1, y + 3, 12, pd - 2, R.randint(int(hmax * 0.5), hmax), R)
            else:
                for k in range(R.randint(2, 4)): m.box('fl%d_%d_%d' % (c, Lv, k), (x0 + 2, y + 3 + k * 4, pz0 + 1), (x1 - 2, y + 7 + k * 4, pz0 + pd - 1), cardboard(C("c9a46a")))
    for x in posts_x(P, L)[:-1]: m.box('guard%d' % x, (x - 1, 0, zz[0] - 1), (x + 4, 10, zz[0]), paint(C("f2c230"), 0.1))
    return m

# ---------------------------------------------------------------- 곤돌라 (고샨)
def kit_gondola(D):
    P, H = 3, 3; L = P + 2
    m = kit_model('ic_kit_gondola_d%d' % D, '고샨 곤돌라 진열대 조립 (깊이 %d)' % D, P, D, H, '양면 4단 · 가격표 띠 · 끝 진열대(빨강) · 털린 빈 자리', 310 + D)
    R = random.Random(40 + D); Dp = D * 16; mid = Dp / 2
    body = paint(C("d9dcd6"), 0.05)
    m.box('base', (0, 0, 2), (L * 16, 4, Dp - 2), paint(C("9aa0a4"), 0.1))
    m.box('back', (0, 4, mid - 1), (L * 16, 46, mid + 1), deco(body, lambda im, w, h, f, R: [im.putpixel((x, y), (170, 172, 168, 255)) for x in range(1, w, 3) for y in range(1, h, 3)] if f in ('north', 'south') else None))
    m.box('cap', (0, 46, mid - 2.5), (L * 16, 48, mid + 2.5), paint(C("c0392b"), 0.05))
    for x in posts_x(P, L): m.box('up%d' % x, (min(x, L * 16 - 2), 0, mid - 2), (min(x, L * 16 - 2) + 2, 48, mid + 2), metal(GALV))
    lv = [4, 15, 26, 37]
    for side in ('N', 'S'):
        for k, y in enumerate(lv):
            dep = (mid - 1 - 1) * (1.0 - k * 0.12)
            z0, z1 = ((mid - 1 - dep, mid - 1) if side == 'N' else (mid + 1, mid + 1 + dep))
            m.box('sh%s%d' % (side, k), (0, y, z0), (L * 16, y + 1.5, z1), metal((210, 212, 208)))
            m.box('ps%s%d' % (side, k), (0, y - 1.5, z0 if side == 'N' else z1 - 1), (L * 16, y + 1.5, (z0 + 1) if side == 'N' else z1),
                  deco(flat((245, 236, 120)), lambda im, w, h, f, R: [im.putpixel((x, 1), (200, 40, 30, 255)) for x in range(2, w, 11)] if h > 1 else None))
            for c in range(L):
                if R.random() < 0.22: continue
                ph = R.randint(6, 9); x0 = c * 16 + 0.5
                m.box('pr%s%d_%d' % (side, k, c), (x0, y + 1.5, z0 + 0.3), (x0 + 15, y + 1.5 + ph, z1 - 0.3), products(gap=0.08, tall=3))
    for x0 in (0, L * 16 - 3):
        m.box('end%d' % x0, (x0, 0, 1), (x0 + 3, 40, Dp - 1), paint(C("c0392b"), 0.08))
    return m

# ---------------------------------------------------------------- OLI 철제 자재 랙
def kit_oli(D):
    P, H = 4, 10; L = P + 2
    m = kit_model('ic_kit_oli_d%d' % D, 'OLI 철제 자재 랙 조립 (깊이 %d)' % D, P, D, H, '5단 · 시멘트 포대 · 페인트 통 · 파이프 · 타일 · 석고보드', 320 + D)
    R = random.Random(50 + D); Dp = D * 16
    fr = paint(C("3d6fb0"), 0.06)
    zz = [0, Dp - 3]
    for x in posts_x(P, L):
        for z in zz: m.box('post%d_%d' % (x, z), (x, 0, z), (x + 3, H * 16, z + 3), deco(fr, lambda im, w, h, f, R: [im.putpixel((1, y), (20, 30, 50, 255)) for y in range(1, h, 5)] if w >= 3 else None))
    lv = [2, 34, 66, 98, 130]
    for k, y in enumerate(lv):
        m.box('bF%d' % k, (0, y - 3, 0), (L * 16, y, 2), paint(BEAM_ORANGE, 0.05))
        m.box('bB%d' % k, (0, y - 3, Dp - 2), (L * 16, y, Dp), paint(BEAM_ORANGE, 0.05))
        m.box('dk%d' % k, (0, y - 1, 2), (L * 16, y, Dp - 2), wood(C("b59a6a")))
        for c in range(L):
            x0 = c * 16; kind = (c + k * 2) % 5
            if R.random() < 0.15: continue
            if kind == 0:
                for j in range(2): m.box('bag%d_%d_%d' % (k, c, j), (x0 + 1, y + j * 6, 2), (x0 + 15, y + j * 6 + 5.5, Dp - 2), deco(fabric(C("c8c0ac")), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (60, 90, 160, 255)) for x in range(2, w - 2)] if f in ('north', 'south') and h > 3 else None))
            elif kind == 1:
                for i in range(2):
                    for zc in [z for z in (Dp * 0.3, Dp * 0.7) if D > 1] or [Dp / 2]:
                        cc = [C("ecf0f1"), C("2980b9"), C("f39c12")][(i + c) % 3]
                        m.cyl_y('can%d_%d_%d_%d' % (k, c, i, int(zc)), x0 + 4 + i * 8, zc, y, y + 9, 3.6, deco(paint((210, 212, 214), 0.05), lambda im, w, h, f, R, cc=cc: [im.putpixel((x, yy), cc + (255,)) for x in range(w) for yy in range(2, h - 2)] if f not in ('up', 'down') else None))
            elif kind == 2:
                for i in range(max(2, D * 2)):
                    m.cyl_x('pipe%d_%d_%d' % (k, c, i), x0, x0 + 16, y + 2 + (i % 2) * 3.6, 2 + (i // 2) * 3.4 + 1, 1.6, metal((180, 182, 186)))
            elif kind == 3: boxes_stack(m, 'tile%d_%d' % (k, c), x0 + 1, 2, y, 14, Dp - 4, 20, R, col=(160, 150, 136))
            else:
                for i in range(4): m.box('board%d_%d_%d' % (k, c, i), (x0 + 2 + i * 1.6, y, 3), (x0 + 3.4 + i * 1.6, y + 26, Dp - 3), flat((230, 228, 220)))
    return m

# ---------------------------------------------------------------- 벽걸이 조립 (벽 = 남쪽 z=16, 앞 = 북)
def wall_base(key, title, P, note, seed, H=4):
    return kit_model(key, title, P, 1, H, note, seed)

def kit_clothes():
    P = 3; L = P + 2; H = 64
    m = wall_base('ic_kit_clothes_wall', '벽면 행거 · 선반 조립', P, '슬랫월 · 옷걸이 봉 2단 · 접은 옷 선반 (반복 3칸: 봉 · 봉 · 선반)', 331)
    SL = deco(paint(C("d6d2c8"), 0.03), lambda im, w, h, f, R: [im.putpixel((x, y), (180, 176, 168, 255)) for x in range(w) for y in range(0, h, 3)])
    m.box('panel', (0, 0, 14), (L * 16, H, 16), SL)
    m.box('plinth', (0, 0, 10), (L * 16, 4, 14), paint(C("3a3a3e")))
    m.box('crown', (0, H - 4, 12), (L * 16, H, 16), paint(C("2a2a2e")))
    for c in range(L):
        x0 = c * 16; kind = 'shelf' if c in (3,) else 'rod'
        if kind == 'rod':
            for y in (H - 12, 26):
                m.box('rod%d_%d' % (c, y), (x0, y, 6), (x0 + 16, y + 1, 7), metal((200, 200, 204)))
                m.box('br%d_%d' % (c, y), (x0 + 1, y, 6), (x0 + 2, y + 1, 14), metal((200, 200, 204)))
                m.box('gar%d_%d' % (c, y), (x0 + 1, y - 18, 4), (x0 + 15, y, 10), per_face(garments(), up=flat((60, 60, 64))))
        else:
            for k, y in enumerate((8, 22, 36, 50)):
                m.box('sh%d_%d' % (c, k), (x0, y, 4), (x0 + 16, y + 1, 14), wood(C("c8b08a")))
                m.box('fold%d_%d' % (c, k), (x0 + 1, y + 1, 5), (x0 + 15, y + 8, 13), per_face(folded(), up=flat((120, 120, 130))))
    return m

def kit_glass_cab(kind='goods'):
    P = 2; L = P + 2; H = 64
    key = 'ic_kit_glass_cab' if kind == 'goods' else 'ic_kit_med_cab'
    m = wall_base(key, ('벽면 진열장 · 유리문 조립' if kind == 'goods' else '의약품 캐비닛 · 유리문 조립'), P, '틀 · 유리문(셰이더 투과) · 안쪽 선반 4단 + 물건 · 아래 서랍 · 위 조명', 340 if kind == 'goods' else 341)
    R = random.Random(60 if kind == 'goods' else 61)
    frame = paint(C("2a2a2e"), 0.04) if kind == 'goods' else paint(C("e8ecee"), 0.02)
    m.box('back', (0, 0, 14.5), (L * 16, H, 16), frame)
    m.box('base', (0, 0, 2), (L * 16, 12, 14.5), frame); m.box('top', (0, H - 4, 2), (L * 16, H, 14.5), frame)
    m.box('light', (0, H - 4.6, 4), (L * 16, H - 4, 13), glow(C("fff6e0")))
    for x in posts_x(P, L): m.box('mul%d' % x, (min(x, L * 16 - 1.5), 12, 2), (min(x, L * 16 - 1.5) + 1.5, H - 4, 14.5), frame)
    for k, y in enumerate((12, 25, 38, 50)):
        m.box('shelf%d' % k, (0, y, 3), (L * 16, y + 1, 14.5), glass((200, 220, 225), 150))
        for c in range(L):
            x = c * 16 + 1
            while x < c * 16 + 14:
                pw = R.uniform(3.5, 6)
                if R.random() < 0.8:
                    mat = meds() if kind != 'goods' else per_face(flat(R.choice([C("c0392b"), C("2e86c1"), C("f1c40f"), C("ecf0f1"), C("8e44ad"), C("2c3e50")])), up=flat((200, 200, 200)))
                    m.box('it%d_%d_%d' % (k, c, int(x * 10)), (x, y + 1, R.uniform(6, 9)), (min(c * 16 + 15, x + pw - 0.8), y + 1 + R.uniform(3, 8), 12), mat)
                x += pw
    m.box('doors', (0, 12, 1.4), (L * 16, H - 4, 2), glass((190, 215, 225), 80))
    for x in posts_x(P, L)[1:-1]: m.box('hnd%d' % x, (x - 3, 28, 0.4), (x - 2, 36, 1.4), metal((200, 200, 204)))
    for c in range(L): m.box('drw%d' % c, (c * 16 + 1, 2, 1.5), (c * 16 + 15, 10, 2), deco(frame, lambda im, w, h, f, R: [im.putpixel((x, h // 2), (150, 150, 150, 255)) for x in range(w // 2 - 2, w // 2 + 2)] if f == 'north' else None))
    return m

def kit_wall_shelf(kind='goods'):
    P = 2; L = P + 2; H = 64
    key = 'ic_kit_wall_shelf' if kind == 'goods' else 'ic_kit_med_shelf'
    m = wall_base(key, ('상품 벽면 선반 조립' if kind == 'goods' else '약품 벽면 선반 조립'), P, '금속 벽 선반 5단 · 상품 줄 · 가격표 띠 · 털린 빈 칸 · 위 띠 간판', 350 if kind == 'goods' else 351)
    R = random.Random(70 if kind == 'goods' else 71)
    body = paint(C("f0f2f2") if kind != 'goods' else C("d9dcd6"), 0.03)
    m.box('back', (0, 0, 14), (L * 16, H - 6, 16), deco(body, lambda im, w, h, f, R: [im.putpixel((x, y), (180, 182, 180, 255)) for x in range(1, w, 3) for y in range(1, h, 3)] if f == 'north' else None))
    m.box('base', (0, 0, 3), (L * 16, 5, 14), body)
    for x in posts_x(P, L): m.box('up%d' % x, (min(x, L * 16 - 2), 0, 12), (min(x, L * 16 - 2) + 2, H - 6, 14), metal((170, 172, 176)))
    for k, y in enumerate((5, 16, 27, 38, 48)):
        dep = 12 - k * 1.2
        m.box('sh%d' % k, (0, y, 14 - dep), (L * 16, y + 1, 14), body)
        m.box('tag%d' % k, (0, y - 1.5, 14 - dep - 0.5), (L * 16, y + 1, 14 - dep), deco(flat((250, 250, 245) if kind != 'goods' else (245, 236, 120)), lambda im, w, h, f, R: [im.putpixel((x, 1), (200, 40, 30, 255)) for x in range(2, w, 10)] if h > 1 else None))
        for c in range(L):
            if R.random() < 0.2: continue
            m.box('pr%d_%d' % (k, c), (c * 16 + 0.5, y + 1, 14 - dep + 1), (c * 16 + 15.5, y + 1 + R.uniform(5, 8), 13), meds() if kind != 'goods' else products(gap=0.08, tall=2))
    m.box('header', (0, H - 6, 12), (L * 16, H, 16), deco(flat((40, 150, 90) if kind != 'goods' else (190, 40, 40)), lambda im, w, h, f, R: [im.putpixel((x, y), (255, 255, 255, 255)) for x in range(4, w - 4, 8) for y in range(2, h - 2)] if f == 'north' else None))
    return m

def kit_arcade():
    P = 3; L = P + 2; H = 64
    m = wall_base('ic_kit_arcade', '아케이드 게임기 줄 조립', P, '1칸짜리 게임기를 이어 붙임 (색 3가지 반복) · 끝 = 동전 교환기', 360)
    R = random.Random(80)
    cols = [C("1e3a8a"), C("7a1e8a"), C("8a1e1e"), C("111111"), C("1e6a3a")]
    for c in range(L):
        x0 = c * 16 + 0.5; x1 = x0 + 15
        if c in (0, L - 1):                                               # 동전 교환기
            m.box('chg%d' % c, (x0 + 2, 0, 8), (x1 - 2, 44, 16), paint(C("c8c8c0"), 0.05))
            m.box('chgs%d' % c, (x0 + 4, 30, 7.5), (x1 - 4, 38, 8), glow(C("50ff80")))
            m.box('chgsl%d' % c, (x0 + 6, 20, 7.5), (x1 - 6, 22, 8), flat((20, 20, 20)))
            continue
        col = cols[c % len(cols)]
        body = deco(paint(col, 0.05), lambda im, w, h, f, R: [im.putpixel((x, y), (240, 200, 40, 255)) for x in range(w) for y in range(h) if (x + y) % 9 == 0] if f in ('west', 'east') else None)
        m.box('base%d' % c, (x0, 0, 4), (x1, 26, 16), body)
        m.box('panel%d' % c, (x0, 26, 2), (x1, 30, 16), paint(shade(col, 0.7)))
        m.box('stick%d' % c, (x0 + 4, 30, 4), (x0 + 6, 34, 6), flat((220, 30, 30)))
        for k in range(3): m.box('btn%d_%d' % (c, k), (x0 + 8 + k * 2.2, 30, 4 + k % 2), (x0 + 9.6 + k * 2.2, 30.8, 6 + k % 2), glow(R.choice([C("30c0ff"), C("ffe030"), C("40ff60")])))
        m.box('upper%d' % c, (x0, 30, 10), (x1, 56, 16), body)
        m.box('scr%d' % c, (x0 + 2, 33, 9.5), (x1 - 2, 52, 10), deco(glow(R.choice([C("40e0ff"), C("ff60c0"), C("80ff60")])), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 40, 255)) for x in range(w) for y in range(0, h, 2)]))
        m.box('marq%d' % c, (x0, 56, 6), (x1, 62, 16), glow(R.choice([C("ffb030"), C("ff4060"), C("60a0ff")])))
        m.box('coin%d' % c, (x0 + 5, 14, 3.5), (x0 + 10, 18, 4), deco(flat((40, 40, 40)), lambda im, w, h, f, R: [im.putpixel((x, h // 2), (220, 40, 40, 255)) for x in range(1, w - 1)]))
    return m

def kit_railing():
    P = 2; L = P + 2
    m = wall_base('ic_kit_glass_rail', '아트리움 유리 난간 조립', P, '스테인리스 기둥 · 유리판(셰이더 투과) · 위 손잡이 · 바닥 홈', 370, H=1)
    st = metal((200, 204, 208), 8)
    m.box('base', (0, 0, 5), (L * 16, 2, 11), metal((150, 152, 156)))
    m.box('top', (0, 15, 6), (L * 16, 16.5, 10), st)
    for x in posts_x(P, L): m.box('post%d' % x, (min(x, L * 16 - 2), 0, 6.5), (min(x, L * 16 - 2) + 2, 15, 9.5), st)
    m.box('glass', (0, 2, 7.6), (L * 16, 15, 8.4), glass((180, 215, 225), 90))
    return m

KITS = [kit_rack(d) for d in (1, 2, 3, 4)] + [kit_gondola(d) for d in (1, 2, 3, 4)] + [kit_oli(d) for d in (1, 2, 3, 4)] + \
       [kit_clothes(), kit_glass_cab('goods'), kit_glass_cab('med'), kit_wall_shelf('goods'), kit_wall_shelf('med'), kit_railing()]   # 게임기는 줄이 아니라 한 대씩 (12/13 사용자) → ic_objs_e.arcade_single
OBJS = [(900 + i, (lambda k=k: k)) for i, k in enumerate(KITS)]

def kit_sequence(P, N):
    """길이 N 칸 → 모델 칸 번호 목록"""
    if N <= 1: return [0]
    return [0] + [1 + (i % P) for i in range(N - 2)] + [P + 1]

def assemble(m, N, title=None):
    """미리보기용: 조립 블록을 N 칸으로 이어 붙인 모델 (칸마다 잘라 옮김)"""
    P = m.kit['P']; seq = kit_sequence(P, N); L = P + 2
    out = Model(m.key + '_x%d' % N, title or ('%s — %d칸으로 이어 붙임' % (m.title, N)), (N, m.size[1], m.size[2]), '조각 순서 ' + ' '.join(map(str, seq)), seed=m.seed)
    for wi, ci in enumerate(seq):
        a, b = ci * 16, ci * 16 + 16
        for name, lo, hi, mat in m.boxes:
            lo0 = lo[0] if ci == 0 else max(lo[0], a); hi0 = hi[0] if ci == L - 1 else min(hi[0], b)
            if hi0 - lo0 <= 0.01: continue
            if ci != 0 and lo[0] >= b: continue
            if ci != L - 1 and hi[0] <= a: continue
            dx = (wi - ci) * 16
            out.box('%s_%d' % (name, wi), (lo0 + dx, lo[1], lo[2]), (hi0 + dx, hi[1], hi[2]), mat)
    return out

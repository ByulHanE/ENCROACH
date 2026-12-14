"""잠식 전기 블록 모델 2판 (12/8, 품질 올림) — 재질 잡음 · 위 밝게/아래 어둡게 · 모서리 빛 · 볼트 · 통풍구 · 그림 표지(글씨 없음) · 켜진 부분은 빛남(glow).
 Create 외장(안데사이트 · 구리 · 황동 · 산업용 철)은 Create 그림을 그대로 가리킴(파일 복사 없음). 단자 자리는 Spec.java 와 같음."""
import math, collections
from blockmodel import *

M2 = collections.OrderedDict()
def model(fn): M2[fn.__name__] = fn; return fn

# ───────────────────────────────────────────── 재질
def hn(x, y, seed=0):
    h = (x * 374761393 + y * 668265263 + seed * 982451653) & 0xFFFFFFFF
    h = (h ^ (h >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 32767.5 - 1
def mul(c, v): return (max(0, min(255, int(c[0] * v))), max(0, min(255, int(c[1] * v))), max(0, min(255, int(c[2] * v))), c[3])
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))

def mat(c, noise=0.05, bevel=True, vgrad=0.10, grime=0.0, seed=0):
    def p(f, face):
        for y in range(f.h):
            for x in range(f.w):
                g = (0.5 - y / max(1, f.h - 1)) * vgrad if face not in ("up", "down") else 0
                v = 1 + hn(f.x + x, f.y + y, seed) * noise + g + (0.06 if face == "up" else -0.12 if face == "down" else 0)
                if grime and face not in ("up", "down") and y >= f.h * 0.7 and hn(x, y, seed + 7) > 1 - grime * 2: v *= 0.78
                f.px(x, y, mul(c, v))
        if bevel and f.w > 2 and f.h > 2:
            for x in range(f.w): f.px(x, 0, mul(f.T.a[f.y, f.x + x], 1.18)); f.px(x, f.h - 1, mul(f.T.a[f.y + f.h - 1, f.x + x], 0.72))
            for y in range(1, f.h - 1): f.px(0, y, mul(f.T.a[f.y + y, f.x], 1.1)); f.px(f.w - 1, y, mul(f.T.a[f.y + y, f.x + f.w - 1], 0.8))
    return p
def then(*ps):
    def p(f, face):
        for q in ps:
            if q is not None: q(f, face)
    return p
def only(faces, q):
    def p(f, face):
        if face in faces: q(f, face)
    return p
def bolts(c=C("c8ccd0"), inset=1):
    def p(f, face):
        if f.w < 5 or f.h < 5: return
        for (x, y) in ((inset, inset), (f.w - 1 - inset, inset), (inset, f.h - 1 - inset), (f.w - 1 - inset, f.h - 1 - inset)):
            f.px(x, y, c); f.px(x + 1 if x + 1 < f.w else x, y + 1 if y + 1 < f.h else y, mul(c, 0.55))
    return p
def vents(x0, y0, w, h, n, c=C("15161a"), horiz=True):
    def p(f, face):
        for i in range(n):
            if horiz: f.rect(x0, y0 + i * 2, w, 1, c); f.rect(x0, y0 + i * 2 + 1, w, 1, mul(c, 2.2)) if False else None
            else: f.rect(x0 + i * 2, y0, 1, h, c)
    return p
def rect_(x, y, w, h, c):
    return lambda f, face: f.rect(x, y, w, h, c)
def px_(pts, c):
    def p(f, face):
        for (x, y) in pts: f.px(x, y, c)
    return p
def led(x, y, on, col=C("3aff6a"), off=C("244a2c")):
    return lambda f, face: (f.px(x, y, col if on else off), f.px(x + 1, y, mul(col if on else off, 0.75)))
def bolt_icon(x, y, c=C("1e1e1e")):        # 번개 (글씨 아님)
    return px_([(x + 2, y), (x + 1, y + 1), (x + 2, y + 1), (x, y + 2), (x + 1, y + 2), (x + 2, y + 2), (x + 1, y + 3), (x + 1, y + 4), (x, y + 5)], c)
def warn(x, y):                              # 노란 경고 삼각형 + 번개
    tri = [(x + 3, y), (x + 2, y + 1), (x + 3, y + 1), (x + 4, y + 1), (x + 2, y + 2), (x + 3, y + 2), (x + 4, y + 2), (x + 1, y + 3), (x + 2, y + 3), (x + 3, y + 3),
           (x + 4, y + 3), (x + 5, y + 3), (x + 1, y + 4), (x + 2, y + 4), (x + 3, y + 4), (x + 4, y + 4), (x + 5, y + 4), (x, y + 5), (x + 1, y + 5), (x + 2, y + 5),
           (x + 3, y + 5), (x + 4, y + 5), (x + 5, y + 5), (x + 6, y + 5)]
    return then(px_(tri, C("f2c21e")), px_([(x + 3, y + 1), (x + 3, y + 2), (x + 3, y + 3), (x + 3, y + 5)], C("1e1e1e")))
def hazard_band(y, h):
    def p(f, face):
        for yy in range(y, y + h):
            for x in range(f.w): f.px(x, yy, C("e8b820") if (x + yy) % 4 < 2 else C("1e1e1e"))
    return p
def glass(c=C("b8d8e8", 140)):
    def p(f, face):
        f.fill(c)
        for i in range(min(f.w, f.h)): f.px(i, i, mix(c, C("ffffff", 200), 0.6)) if i % 3 != 2 else None
    return p

STEEL, DSTEEL, LSTEEL = C("8a9298"), C("4a5056"), C("b8bec4")
BLACKP, RUBBER = C("232428"), C("18181a")
CREATE_AND = Ext("andesite", "create:block/andesite_casing", full=True)
CREATE_COP = Ext("copper", "create:block/copper_casing", full=True)
CREATE_BRA = Ext("brass", "create:block/brass_casing", full=True)
CREATE_IRON = Ext("iron", "create:block/industrial_iron_block", full=True)

def term(b, x, y, z, red, face="S", r=1.0):
    """단자: 고무 부싱(검정) + 색 캡 — 단자 점이 바깥 끝"""
    cap = C("d0342c") if red else C("2c6ad8")
    capm = then(mat(cap, 0.04, bevel=False, vgrad=0.2), only(("up", "north", "south", "east", "west", "down"), lambda f, k: f.px(f.w // 2, 0, mul(cap, 1.35))))
    bush = mat(RUBBER, 0.03, bevel=False)
    rr = r * 0.75
    if face == "S":
        b.el((x - r, y - r, z - 1.6), (x + r, y + r, z - 0.7), bush); b.el((x - rr, y - rr, z - 0.7), (x + rr, y + rr, z), capm)
    elif face == "N":
        b.el((x - r, y - r, z + 0.7), (x + r, y + r, z + 1.6), bush); b.el((x - rr, y - rr, z), (x + rr, y + rr, z + 0.7), capm)
    elif face == "U":
        b.el((x - r, y - 1.6, z - r), (x + r, y - 0.7, z + r), bush); b.el((x - rr, y - 0.7, z - rr), (x + rr, y, z + rr), capm)
    elif face == "W":
        b.el((x + 0.7, y - r, z - r), (x + 1.6, y + r, z + r), bush); b.el((x, y - rr, z - rr), (x + 0.7, y + rr, z + rr), capm)
    elif face == "E":
        b.el((x - 1.6, y - r, z - r), (x - 0.7, y + r, z + r), bush); b.el((x - 0.7, y - rr, z - rr), (x, y + rr, z + rr), capm)
    elif face == "D":
        b.el((x - r, y + 0.7, z - r), (x + r, y + 1.6, z + r), bush); b.el((x - rr, y, z - rr), (x + rr, y + 0.7, z + rr), capm)

def rounded(b, x0, y0, z0, x1, y1, z1, paint, r=1.0):
    """모서리를 깎은 상자 (가운데 + 십자 3개) — 둥근 느낌"""
    b.el((x0 + r, y0, z0), (x1 - r, y1, z1), paint)
    if z1 - z0 <= 2 * r: return                                                     # 너무 얇으면 옆 조각 없음 (뒤집힌 상자 → 게임에서 모델 읽기 실패)
    b.el((x0, y0, z0 + r), (x0 + r, y1, z1 - r), paint, faces=("west", "up", "down"))
    b.el((x1 - r, y0, z0 + r), (x1, y1, z1 - r), paint, faces=("east", "up", "down"))

# ═════════════════════════════════════════════ 발전
@model
def gas_generator(on):
    b = BM("gas_generator", 128)
    tube = mat(C("26282c"), 0.04, vgrad=0.05)
    for (x, z) in ((0.5, 1), (14.5, 1), (0.5, 14), (14.5, 14)): b.el((x, 0.5, z), (x + 1, 13.5, z + 1), tube)           # 관 틀 기둥
    for z in (1, 14): b.el((0.5, 13, z), (15.5, 14, z + 1), tube); b.el((0.5, 1, z), (15.5, 2, z + 1), tube)
    for x in (0.5, 14.5): b.el((x, 13, 2), (x + 1, 14, 14), tube); b.el((x, 1, 2), (x + 1, 2, 14), tube)
    for (x, z) in ((0.5, 1), (14.5, 1), (0.5, 14), (14.5, 14)): b.el((x - .25, 0, z - .25), (x + 1.25, 0.6, z + 1.25), mat(RUBBER))   # 고무 발
    b.el((2, 2, 3), (14, 3, 14), mat(C("3a3e44"), grime=0.2))                                                          # 받침판
    eng = then(mat(C("4a4e54"), 0.06, grime=0.25), only(("north", "east", "west"), lambda f, k: [f.rect(1, y, f.w - 2, 1, C("26282c")) for y in range(2, f.h - 1, 2)]))
    b.el((3.5, 3, 5), (12, 8.5, 13), eng)                                                                               # 엔진 (냉각 핀)
    b.el((2.5, 3.5, 6), (3.5, 7.5, 12), mat(C("c8302a"), 0.05))                                                         # 시동 덮개
    b.el((2, 5, 8.5), (2.5, 6, 9.5), mat(C("1e1e1e")))                                                                  # 시동 손잡이
    red = C("c42a24")
    tank = then(mat(red, 0.04, vgrad=0.22), only(("north",), then(rect_(2, 1, 6, 1, mul(red, 1.3)), rect_(9, 2, 1, 2, C("e8e8e0")))))
    rounded(b, 3, 8.5, 3.5, 13, 12, 12.5, tank, r=1)
    b.el((4, 12, 4.5), (12, 12.6, 11.5), mat(mul(red, 1.12), 0.03))                                                     # 탱크 윗면 볼록
    b.el((10, 12.4, 5.5), (11.6, 13.4, 7.1), mat(C("1e1e1e")))                                                          # 주유구 뚜껑
    b.el((5, 12.4, 9), (7, 12.9, 10), mat(C("e8e8e0"), bevel=False))                                                    # 연료계 창
    def panel(f, k):
        mat(C("2a2c30"), 0.03)(f, k)
        f.rect(1, 0, 3, 3, C("e8e8e0")); f.row(0, C("e8e8e0")); f.px(1, 2, C("1e1e1e")); f.px(2, 1, C("c8302a"))            # 전압계 (바늘)
        f.rect(5, 0, 2, 3, C("8a1e1a")); f.rect(5, 0, 2, 1, C("e0443a"))                                                  # 로커 스위치
        f.rect(f.w - 2, 1, 1, 1, C("3aff6a") if on else C("2a4a30"))
    b.el((4, 3.5, 2.6), (13, 7.5, 4.6), {"all": mat(C("2a2c30")), "north": panel})
    if on: b.el((11.9, 6.4, 2.5), (12.1, 6.6, 2.6), mat(C("3aff6a")), glow=True)
    muf = then(mat(LSTEEL, 0.05, vgrad=0.2), lambda f, k: [f.px(x, y, C("3a3e42")) for x in range(1, f.w - 1, 2) for y in range(1, f.h - 1, 2)])
    b.el((12.2, 4, 6.5), (14.2, 7, 12.5), muf)                                                                          # 소음기
    b.el((12.6, 7, 11), (13.6, 12.5, 12), mat(C("7a7e82")))                                                             # 배기관
    term(b, 8, 9, 16, False)
    b.el((6.5, 8, 14), (9.5, 10, 14.6), mat(C("2a2c30")))
    return b

@model
def wind_turbine(on):
    b = BM("wind_turbine", 128)
    con = then(mat(C("9a9a94"), 0.08, grime=0.3), bolts(C("6a6a64")))
    b.el((3, 0, 3), (13, 1.5, 13), con)                                                                                 # 콘크리트 받침
    wh = C("e8e8e2")
    b.el((6, 1.5, 6), (10, 6, 10), then(mat(wh, 0.03), hazard_band(0, 2)))                                              # 기둥 아래 (경고 띠)
    b.el((6.5, 6, 6.5), (9.5, 11, 9.5), mat(wh, 0.03, vgrad=0.05))                                                       # 기둥 위 (가늘게)
    nac = then(mat(wh, 0.03, vgrad=0.15), only(("east", "west"), lambda f, k: f.rect(2, 1, f.w - 4, 1, C("c8c8c2"))))
    rounded(b, 5.5, 10.5, 3.5, 10.5, 14.5, 12.5, nac, r=0.8)                                                            # 발전기 몸통
    b.el((6, 14.5, 5), (10, 15, 11), mat(C("d8d8d2")))
    b.el((7.5, 15, 10), (8.5, 16, 11), mat(C("c8302a")), glow=True)                                                     # 항공 경고등
    b.el((7.5, 11, 12.5), (8.5, 15.5, 15.5), mat(C("d0d0ca")))                                                          # 꼬리 날개
    b.el((6.3, 11.3, 2.2), (9.7, 13.7, 3.5), mat(C("d8d8d2")))                                                          # 허브 (날개는 렌더러)
    b.el((7, 12, 1.4), (9, 13, 2.2), mat(C("c0c0ba")))
    b.el((6.5, 1.5, 9.6), (9.5, 4.5, 10.3), mat(C("3a3e44")))                                                           # 접속함
    term(b, 8, 3, 11, False)
    return b

@model
def solar_panel(on):
    b = BM("solar_panel", 128)
    al = mat(C("b8bec4"), 0.04)
    for (x, z, h) in ((1.5, 2, 2.8), (13.5, 2, 2.8), (1.5, 13, 7.0), (13.5, 13, 7.0)): b.el((x, 0, z), (x + 1, h, z + 1), al)
    b.el((1.5, 1.4, 2.2), (14.5, 2.1, 2.9), al); b.el((1.5, 5.6, 13.1), (14.5, 6.3, 13.8), al)                             # 가로대
    def cells(f, k):
        for y in range(f.h):
            for x in range(f.w):
                g = 0.85 + 0.35 * (1 - (x + y) / (f.w + f.h))
                c = mul(C("1e3a6e"), g)
                if x % 4 == 0 or y % 5 == 0: c = mul(C("8aa0b8"), g)
                if (x - y) % 9 == 0 and x % 4: c = mix(c, C("dfefff"), 0.45)                                           # 하늘 반사
                f.px(x, y, c)
        for x in range(f.w): f.px(x, 0, C("d8dce0")); f.px(x, f.h - 1, C("a8acb0"))
        for y in range(f.h): f.px(0, y, C("d8dce0")); f.px(f.w - 1, y, C("a8acb0"))
    b.el((0, 4.6, 0), (16, 5.6, 16), {"all": al, "up": cells, "down": mat(C("5a6066"))}, rot=((8, 5, 8), "x", -22.5))
    b.el((5.5, 1, 12.4), (10.5, 4.4, 14.0), then(mat(C("2a2c30")), only(("north", "south"), warn(1, 0))))
    term(b, 8, 3, 15, False)
    return b

# ═════════════════════════════════════════════ 저장 · 분배
@model
def car_battery(on):
    b = BM("car_battery", 128)
    def body(f, k):
        mat(C("26282c"), 0.04, vgrad=0.08)(f, k)
        for x in range(1, f.w - 1, 3): f.col(x, C("1e1f22")) if k in ("east", "west") else None
        if k in ("north", "south"):
            f.rect(0, 2, f.w, 3, C("e2c23a")); f.rect(0, 2, f.w, 1, C("f2d85a"))                                     # 노란 띠
            f.rect(1, 3, 2, 1, C("c8302a")); f.rect(f.w - 3, 3, 2, 1, C("2a64d0"))                                      # 극 색
            f.rect(f.w // 2 - 1, 3, 3, 1, C("3aff6a")); f.px(f.w // 2 - 1, 3, C("2a8a3a"))                              # 상태 창
    b.el((2, 0, 4), (14, 7.6, 12), body)
    lid = then(mat(C("3a3c42"), 0.04), only(("up",), lambda f, k: [f.rect(2 + i * 2, 2, 1, 1, C("1a1a1c")) for i in range(5)]))
    b.el((2.2, 7.6, 4.2), (13.8, 8.8, 11.8), lid)                                                                       # 덮개 (셀 마개)
    b.el((3, 8.8, 6.5), (6, 9.1, 9.5), mat(C("c8302a"), bevel=False)); b.el((10, 8.8, 6.5), (13, 9.1, 9.5), mat(C("2a64d0"), bevel=False))
    for x in (5.6, 10.4): b.el((x - .3, 8.8, 7.8), (x + .3, 10.2, 8.2), mat(RUBBER))
    b.el((5.6, 10.2, 7.8), (10.4, 10.6, 8.2), mat(RUBBER))                                                              # 손잡이
    term(b, 4.5, 10, 8, True, "U"); term(b, 11.5, 10, 8, False, "U")
    return b

@model
def accumulator(on):
    b = BM("accumulator", 128)
    def door(f, k):
        mat(C("5e6a72"), 0.04, grime=0.15)(f, k)
        f.rect(1, 1, f.w - 2, f.h - 2, C("6e7a82")); f.row(1, C("8a96a0"))
        f.rect(2, 1, 7, 7, C("0e1012"))
        for i, y in enumerate((6, 4, 2)): f.rect(3, y, 5, 1, C("3aff6a") if i < 2 else C("1e3a26"))                   # 충전량 칸
        hazard_band(f.h - 3, 2)(f, k)
    b.el((1, 1, 1), (15, 15, 15), {"all": CREATE_IRON, "north": door, "up": CREATE_IRON})
    b.el((0.5, 0, 0.5), (15.5, 1, 15.5), mat(C("2a2c30")))                                                              # 받침
    b.el((0.5, 15, 0.5), (15.5, 16, 15.5), mat(C("3a3e44")))                                                            # 뚜껑
    fan = lambda f, k: (mat(C("2a2c30"))(f, k), [f.px(x, y, C("6a7076")) for x in range(f.w) for y in range(f.h) if (x - f.w // 2) ** 2 + (y - f.h // 2) ** 2 < 5 and (x + y) % 2])
    b.el((3, 16, 3), (7, 16.4, 7), fan); b.el((9, 16, 9), (13, 16.4, 13), fan)                                         # 냉각팬
    term(b, -0.5, 8, 8, True, "W"); term(b, 16.5, 8, 8, False, "E")
    return b

def junction(name, ins, outs, on):
    b = BM(name, 128)
    comb = name == "combiner"
    def top(f, k):                          # 위판 — 흐름 그림 (그림 위쪽 = 북 = 나가는 쪽)
        mat(C("2a2c30"), 0.03)(f, k)
        L = C("f2c21e"); cx = f.w // 2; xs = (cx - 4, cx, cx + 4); yb, ym, yt = f.h - 2, f.h // 2, 1
        many_y = (ym, yb) if comb else (yt + 2, ym)
        one_y = (yt + 2, ym) if comb else (ym, yb)
        for x in xs: f.rect(x, many_y[0], 1, many_y[1] - many_y[0] + 1, L)
        f.rect(xs[0], ym, xs[2] - xs[0] + 1, 1, L)
        f.rect(cx, one_y[0], 1, one_y[1] - one_y[0] + 1, L)
        for x in ((cx,) if comb else xs): f.px(x - 1, yt + 2, L); f.px(x + 1, yt + 2, L); f.px(x, yt + 1, L)   # 화살 촉
    b.el((2, 2, 3), (14, 13, 13), CREATE_COP)
    b.el((3, 13, 4), (13, 13.4, 12), {"all": mat(C("2a2c30")), "up": top})
    b.el((3, 0, 4), (13, 2, 12), then(mat(C("3a3e44")), bolts()))
    for x in ins: term(b, x, 8, 14, True)
    for x in outs: term(b, x, 8, 2, False, "N")
    return b
@model
def combiner(on): return junction("combiner", (4, 8, 12), (8,), on)
@model
def splitter(on): return junction("splitter", (8,), (4, 8, 12), on)

@model
def power_switch(on):
    b = BM("power_switch_on" if on else "power_switch", 128)
    box = then(mat(C("a8acb0"), 0.04, grime=0.2), bolts(C("6a6e72")))
    b.el((3.6, 2, 10), (12.4, 14, 16), box)                                                                             # 벽 차단기 함
    b.el((4.2, 2.6, 9.4), (11.8, 13.4, 10), {"all": mat(C("8a8e92")), "north": then(mat(C("8a8e92"), 0.03), hazard_band(0, 1))})   # 앞 덮개
    b.el((5.5, 5.5, 8.8), (10.5, 10.5, 9.4), mat(C("1e1f22"), 0.03))                                                     # 손잡이 받침 (검정)
    b.el((6.5, 6.5, 8.4), (9.5, 9.5, 8.8), mat(C("2a2c30")))
    red = mat(C("c8302a"), 0.04, vgrad=0.2)
    if on: b.el((7.3, 4.8, 7.4), (8.7, 11.2, 8.4), red)                                                                 # 손잡이 세로 = 켜짐
    else: b.el((4.8, 7.3, 7.4), (11.2, 8.7, 8.4), red)                                                                  # 가로 = 꺼짐
    b.el((10.6, 11.6, 9.2), (11.4, 12.4, 9.4), mat(C("3aff6a") if on else C("ff4a3a")), glow=True)                       # 표시등 (한 개)
    for y in (2, 14): b.el((7, y - (1 if y == 2 else 0), 12), (9, y + (0 if y == 2 else 1), 14), mat(C("3a3e44")))      # 위아래 전선관
    term(b, 3, 8, 13, True, "W"); term(b, 13, 8, 13, False, "E")
    return b

@model
def fe_terminal(on):
    b = BM("fe_terminal", 128)
    b.el((1, 0, 1), (15, 15, 15), CREATE_BRA)
    plate = then(mat(C("d8a83a"), 0.04), lambda f, k: (f.rect(1, 1, f.w - 2, f.h - 2, C("8a6a1e")), [f.rect(2 + i * 2, 2, 1, f.h - 4, C("f2d870")) for i in range((f.w - 3) // 2)]))
    for (f, t) in (((4, 4, 0.5), (12, 11, 1)), ((4, 4, 15), (12, 11, 15.5)), ((0.5, 4, 4), (1, 11, 12)), ((15, 4, 4), (15.5, 11, 12))): b.el(f, t, plate)
    b.el((2, 15, 2), (14, 15.5, 14), mat(C("3a3e44")))
    term(b, 4.5, 16, 8, True, "U"); term(b, 11.5, 16, 8, False, "U")
    return b

# ═════════════════════════════════════════════ 사용
@model
def electric_lamp(on, bulb=True, wall=False):
    """전등 3판 (12/8) — 무광 검정 + 황동. 천장: 둥근 받침 · 황동 막대 · 돔 갓 / 벽: 받침판 · 꺾인 황동 팔 · 작은 돔 갓.
    갓 속은 켜지면 따뜻하게 빛나고, 전구는 갓 아래로 드러나 보임 (갈아 끼울 때 바로 보임)."""
    nm = "electric_lamp" + ("_wall" if wall else "") + ("_on" if on else "" if bulb else "_nobulb")
    b = BM(nm, 128)
    b.cutout = True
    BLK = C("26272a"); BRASS = C("c09a48")
    black = then(mat(BLK, 0.025, vgrad=0.18), lambda f, k: f.row(0, mul(BLK, 1.5)))
    brass = then(mat(BRASS, 0.03, vgrad=0.25), lambda f, k: f.row(0, mul(BRASS, 1.25)))
    inner = C("fff2c8") if on else C("e6e0d0")
    glowin = mat(inner, 0.01, bevel=False)
    def dome(cx, cz, top, s_):                                                       # 돔 갓: 위 좁고 아래 넓게 4단 + 황동 테
        rings = ((1.5, 0.8), (2.6, 0.7), (3.6, 0.7), (4.4, 0.6))
        y = top
        for (r, h) in rings:
            r *= s_
            b.el((cx - r, y - h, cz - r), (cx + r, y, cz + r), {"all": black, "down": glowin}, glow=on)
            y -= h
        r = 4.6 * s_
        b.el((cx - r, y - 0.35, cz - r), (cx + r, y, cz + r), {"all": brass, "down": glowin}, glow=on)
        return y - 0.35
    def lamp_bulb(cx, cz, top):                                                     # 전구: 황동 소켓 + 목 + 둥근 유리 + 꼭지
        bulbc = C("fff4c0") if on else C("cfcfc4")
        b.el((cx - 1, top - 0.9, cz - 1), (cx + 1, top, cz + 1), lambda f, k: [f.px(x, y, C("d0aa58") if y % 2 == 0 else C("8a6a2a")) for x in range(f.w) for y in range(f.h)])
        if not bulb:
            b.el((cx - 0.4, top - 1.1, cz - 0.4), (cx + 0.4, top - 0.9, cz + 0.4), mat(C("b8763a"), bevel=False)); return
        t = top - 0.9
        b.el((cx - 0.75, t - 0.7, cz - 0.75), (cx + 0.75, t, cz + 0.75), mat(bulbc, 0.02, bevel=False), glow=on)
        b.el((cx - 1.7, t - 3.0, cz - 1.7), (cx + 1.7, t - 0.7, cz + 1.7), mat(bulbc, 0.02, bevel=False, vgrad=0.25), glow=on)
        b.el((cx - 1.2, t - 3.5, cz - 1.2), (cx + 1.2, t - 3.0, cz + 1.2), mat(bulbc, 0.02, bevel=False), glow=on)
    if not wall:
        rounded(b, 5, 15.2, 5, 11, 16, 11, black, r=1)                                                    # 천장 받침 (둥근)
        b.el((5.6, 14.9, 5.6), (10.4, 15.2, 10.4), brass)                                                  # 황동 테
        b.el((7.0, 15.2, 11), (9.0, 16, 15.6), black)                                                       # 천장 위 전선관 (단자까지)
        b.el((7.6, 12.2, 7.6), (8.4, 14.9, 8.4), brass)                                                    # 황동 막대
        bottom = dome(8, 8, 12.2, 1.0)
        lamp_bulb(8, 8, bottom + 0.6)
    else:
        rounded(b, 5.5, 8.5, 15, 10.5, 14.8, 16, black, r=0.8)                                              # 벽 받침판
        b.el((5.9, 8.9, 14.75), (10.1, 14.4, 15.0), {"all": brass, "north": lambda f, k: (f.fill(BRASS), f.rect(1, 1, f.w - 2, f.h - 2, BLK))})   # 황동 테두리
        for y in (9.7, 13.6): b.el((7.6, y - 0.3, 14.6), (8.4, y + 0.3, 14.75), mat(C("d8b868"), bevel=False))   # 나사
        b.el((7.2, 14.8, 14.6), (8.8, 16, 16), black)                                                       # 위 단자로 가는 전선관
        b.el((7.6, 12.4, 9.2), (8.4, 13.2, 14.75), brass)                                                   # 황동 팔 (앞으로)
        b.el((7.4, 12.2, 8.4), (8.6, 13.4, 9.6), brass)                                                     # 꺾인 마디
        b.el((7.6, 10.6, 8.6), (8.4, 12.2, 9.4), brass)                                                     # 아래로 내려옴
        bottom = dome(8, 9, 10.6, 0.82)
        lamp_bulb(8, 9, bottom + 0.5)
    term(b, 8, 16, 14.5, True, "U", r=0.8)
    return b

@model
def floodlight(on):
    b = BM("floodlight_on" if on else "floodlight", 128)
    b.el((4.5, 0, 4.5), (11.5, 1.2, 11.5), then(mat(C("2a2c30")), bolts()))
    b.el((7, 1.2, 7), (9, 4.5, 9), mat(C("3a3e44")))
    yoke = mat(C("3a3e44"))
    b.el((3.2, 3.8, 6.8), (12.8, 4.6, 8.6), yoke)
    for x in (3.2, 12): b.el((x, 4.6, 6.8), (x + .8, 10, 8.6), yoke)
    def lens(f, k):
        if on:
            for y in range(f.h):
                for x in range(f.w): f.px(x, y, mix(C("fff8d8"), C("ffffff"), (x + y) % 3 / 3))
        else:
            f.fill(C("8a9098"))
            for x in range(1, f.w, 2): f.col(x, C("a8b0b8"))
    housing = mat(C("2e3236"), 0.04, vgrad=0.12)
    b.el((4, 5, 4.5), (12, 12, 10), {"all": housing, "north": mat(C("c8ccd0"))})
    b.el((4.6, 5.6, 4.0), (11.4, 11.4, 4.5), lens, glow=on)
    for z in (10.2, 11.0, 11.8): b.el((4.5, 5.5, z), (11.5, 11.5, z + 0.4), mat(C("1e2024")))                          # 방열핀
    b.el((7, 1, 10.5), (9, 3, 12.0), mat(C("1e2024")))
    term(b, 8, 2, 13, True)
    return b

@model
def fence_energizer(on):
    """울타리 발전기 (12/8 · 44 일체형): 전기 울타리 칸 안에 설치 — 기둥(x 7~9, z 7~9) 앞쪽(북)에 함이 U자 죔쇠로 바로 붙음.
    울타리 자체(기둥 · 철조망)는 블록 상태에서 전기 울타리 모델을 함께 얹어 그림. 입력 단자는 함 아래, 위 고압 애자에서 빨간 선이 기둥으로."""
    b = BM("fence_energizer_on" if on else "fence_energizer", 128)
    case = C("3e5e34")
    def front(f, k):
        mat(case, 0.04)(f, k)
        hazard_band(0, 2)(f, k)
        gx = f.w // 2 - 3
        f.rect(gx, 3, 6, 4, C("e8e8e0")); f.rect(gx, 3, 6, 1, C("c8c8c0")); f.rect(gx + 4, 3, 2, 1, C("e0443a"))      # 계기판 (빨간 구간)
        f.px(gx + 2, 5, C("1e1e1e")); f.px(gx + 3, 4, C("1e1e1e")); f.px(gx + 2, 6, C("3a3a3a"))                        # 바늘
        f.rect(1, f.h - 3, f.w - 2, 1, mul(case, 0.7))
    b.el((3, 2.6, 1.0), (13, 13, 6.2), {"all": mat(case, 0.04, grime=0.2), "north": front})                            # 함 (방수)
    b.el((2.6, 13, 0.6), (13.4, 14, 6.6), mat(mul(case, 1.15)))                                                        # 뚜껑 (빗물받이)
    b.el((10, 9.5, 0.5), (11.5, 11, 1.0), mat(C("ff3a2a") if on else C("4a1e1e")), glow=on)                            # 작동 등
    steel_ = mat(C("6a7076"), 0.04, grime=0.25)
    b.el((4, 3.6, 6.2), (12, 12, 6.8), steel_)                                                                          # 뒤 받침판 (기둥에 맞닿음)
    for y in (4.4, 9.6):                                                                                                # U자 죔쇠 2개 (철조망 줄 사이)
        b.el((6.2, y - 0.2, 6.8), (7.0, y + 1.4, 9.8), steel_)
        b.el((9.0, y - 0.2, 6.8), (9.8, y + 1.4, 9.8), steel_)
        b.el((6.2, y - 0.2, 9.0), (9.8, y + 1.4, 9.8), steel_)
        b.el((7.4, y + 0.1, 9.8), (8.6, y + 1.1, 10.4), mat(C("a8acb0")))                                               # 죔 볼트
    for (x, c) in ((10.5, C("c8302a")), (5.5, C("1e1e1e"))):                                                           # 고압 · 접지 애자
        b.el((x - .6, 14, 3.0), (x + .6, 15.2, 4.2), mat(C("e8e4d8"), 0.02)); b.el((x - 1, 15.2, 2.6), (x + 1, 15.8, 4.6), mat(c))
    wire = mat(C("b8282a"), 0.03, bevel=False)
    b.el((10.2, 15.0, 4.6), (10.8, 15.6, 8.2), wire)                                                                   # 고압선 → 기둥
    b.el((9.4, 15.0, 7.6), (10.8, 15.6, 8.4), wire)
    b.el((9.0, 14.2, 7.2), (9.6, 15.8, 8.8), mat(C("c8a83a")))                                                         # 기둥 물림쇠 (황동)
    term(b, 8, 1.4, 3.6, True, face="D")                                                                                # 입력 (함 아래)
    return b

@model
def charger(on):
    b = BM("charger", 128)
    def top(f, k):
        mat(C("26282c"))(f, k); f.rect(2, 2, f.w - 4, f.h - 4, C("34383e"))
        for x in range(3, f.w - 3, 2): f.rect(x, 3, 1, f.h - 6, C("d8a83a"))                                           # 충전 접점
    def front(f, k):
        mat(C("26282c"))(f, k)
        for i in range(4): f.px(2 + i * 2, 2, C("3aff6a") if i < 3 else C("1e3a26"))
    b.el((2, 0, 3), (14, 5.5, 13), {"all": mat(C("26282c"), 0.04), "up": top, "north": front})
    b.el((2.5, 0, 3.5), (13.5, 0.5, 12.5), mat(RUBBER))
    b.el((3, 5.5, 11), (13, 7, 12.5), mat(C("3a3e44")))                                                                 # 뒤 받침턱
    term(b, 8, 4, 14, True)
    return b

@model
def electric_range(on):
    b = BM("electric_range_on" if on else "electric_range", 128)
    W_ = C("e8e8e2")
    def top(f, k):
        for y in range(f.h):
            for x in range(f.w): f.px(x, y, mul(C("16171a"), 1 + hn(x, y) * 0.08))
        hot, cold = (C("ff6a1e"), C("ffb05a")) if on else (C("4a4a4e"), C("5e5e62"))
        for (cx, cy) in ((f.w * 0.3 - .5, f.h * 0.5 - .5), (f.w * 0.72 - .5, f.h * 0.5 - .5)):          # 화구 2개 (열선 고리)
            for y in range(f.h):
                for x in range(f.w):
                    d = math.hypot(x - cx, y - cy)
                    if 2.6 <= d < 3.5 or d < 1.2: f.px(x, y, hot if (x + y) % 2 else cold)
        for x in range(f.w): f.px(x, 0, C("c8c8c2")); f.px(x, f.h - 1, C("c8c8c2"))
        for y in range(f.h): f.px(0, y, C("c8c8c2")); f.px(f.w - 1, y, C("c8c8c2"))
    def front(f, k):
        mat(W_, 0.02)(f, k)
        for x in (3, 7, 11): f.rect(x, 1, 2, 2, C("2a2c30")); f.px(x, 1, C("6a6e72"))
        f.px(14, 1, C("ff3a2a") if on else C("5a2a2a"))
    b.el((0, 0.6, 0), (16, 3.6, 15), {"all": mat(W_, 0.02, vgrad=0.1), "north": front})
    b.el((0.2, 3.6, 0.2), (15.8, 4, 14.8), {"all": mat(C("1e1f22")), "up": top}, glow=on)
    for (x, z) in ((1, 1), (14, 1), (1, 13), (14, 13)): b.el((x, 0, z), (x + 1, 0.6, z + 1), mat(RUBBER))
    for x in (3.5, 7.5, 11.5): b.el((x, 1.4, -0.6), (x + 1.2, 2.6, 0), mat(C("2a2c30")))                               # 손잡이 (다이얼)
    b.el((7, 1, 15), (9, 3, 15.4), mat(C("2a2c30")))
    term(b, 8, 2, 16, True)
    return b

@model
def alarm_siren(on):
    b = BM("alarm_siren_on" if on else "alarm_siren", 128)
    b.el((4, 0, 6), (12, 1.5, 13), then(mat(C("2a2c30")), bolts()))
    b.el((7, 1.5, 8), (9, 3, 11), mat(C("3a3e44")))
    red = mat(C("b8262a"), 0.04, vgrad=0.18)
    rounded(b, 5, 3, 6, 11, 9, 12.5, red, r=0.8)                                                                        # 모터 몸통
    def grille(f, k):
        mat(C("a8acb0"), 0.03)(f, k)
        if k == "north":
            cx, cy = f.w / 2 - .5, f.h / 2 - .5
            for y in range(f.h):
                for x in range(f.w):
                    a = math.atan2(y - cy, x - cx)
                    if int((a + math.pi) / (2 * math.pi) * 12) % 2 == 0 and (x - cx) ** 2 + (y - cy) ** 2 > 1.5: f.px(x, y, C("3a3e42"))
            f.rect(int(cx), int(cy), 2, 2, C("6a6e72"))
    rounded(b, 4, 2.5, 2.5, 12, 9.5, 6, {"all": mat(C("a8acb0"), 0.03), "north": grille}, r=1)                                                                    # 나팔 · 그릴
    b.el((6.3, 9, 7.3), (9.7, 11.5, 10.7), mat(C("ff4a3a") if on else C("7a2a2a"), 0.02, bevel=False, vgrad=0.3), glow=on)   # 경광등
    b.el((6, 9, 7), (10, 9.4, 11), mat(C("2a2c30")))
    term(b, 8, 4, 13, True)
    return b

# ═════════════════════════════════════════════ Create (축 반쪽은 Create 가 그림)
def kport(b, red):                          # 뒤(남) 단자 — 점은 z 16.6
    cap = C("d0342c") if red else C("2c6ad8")
    b.el((7, 7, 16.2), (9, 9, 16.4), mat(RUBBER, bevel=False)); b.el((7.25, 7.25, 16.4), (8.75, 8.75, 16.6), mat(cap, 0.04, bevel=False))
@model
def kinetic_generator(on):
    b = BM("kinetic_generator", 128)
    def hole(f, k):
        mat(C("6e5638"), 0.04)(f, k)
        f.rect(4, 4, 8, 8, C("8c8c88")); f.rect(5, 5, 6, 6, C("1a1a1a")); f.rect(6, 6, 4, 4, C("2a2a2a"))
        bolts(C("a8a8a4"), 2)(f, k)
    coil = lambda f, k: ([f.px(x, y, mul(C("c8703a"), 1.25 if y % 2 else 0.85)) for x in range(f.w) for y in range(f.h)], f.row(0, C("3a2a1a")), f.row(f.h - 1, C("3a2a1a")))
    b.el((0, 0, 0), (16, 16, 16), {"north": hole, "south": CREATE_AND, "east": CREATE_AND, "west": CREATE_AND, "up": CREATE_AND, "down": CREATE_AND})
    for (f, t) in (((-0.3, 4, 3), (0, 12, 13)), ((16, 4, 3), (16.3, 12, 13))): b.el(f, t, coil)                        # 옆 구리 코일 창
    b.el((3, 16, 3), (13, 16.6, 13), {"all": hazard_band(0, 1), "up": then(hazard_band(0, 10), rect_(2, 2, 6, 6, C("26282c")), rect_(3, 3, 4, 4, C("3a3e44")))})   # 위 경고판
    b.el((5.5, 5.5, 16), (10.5, 10.5, 16.2), mat(C("2a2c30")))
    kport(b, False)
    return b

# ═════════════════════════════════════════════ 지중 전선 · 지중 단자함 (12/8)
RUBBER_BLK = C("1e1f22"); CABLE_ORANGE = C("e0782a")
def cable_skin(f, k):                                                                # 지중 매설선 피복: 검정 PE + 위쪽 윤기 줄 + 길이 방향 주황 표시 점선 (글씨 없음)
    for y in range(f.h):
        for x in range(f.w):
            f.px(x, y, mul(RUBBER_BLK, 1 + hn(x, y, 31) * 0.06))
    if k == "up":                                                                    # 길이 방향 = 그림 세로(v) — z 축 팔 기준
        for y in range(f.h):
            f.px(f.w // 2, y, mul(RUBBER_BLK, 1.9))                                 # 윤기
            if y % 8 < 3: f.px(max(0, f.w // 2 - 2), y, mul(CABLE_ORANGE, 0.85))     # 표시 점선 (가늘고 드문드문)
    elif k in ("east", "west"):
        for x in range(f.w): f.px(x, 0, mul(RUBBER_BLK, 1.5))
    elif k == "down":
        for y in range(f.h): f.px(f.w // 2, y, mul(RUBBER_BLK, 0.7))
def end_skin(f, k):                                                                  # 잘린 면(끝): 피복 고리 + 구리 심 (보이는 경우 거의 없음)
    f.fill(RUBBER_BLK); f.rect(1, 1, max(1, f.w - 2), max(1, f.h - 2), C("b8703a"))
def cable_round(b, z0, z1, ends=False):
    """둥근 피복 전선 한 토막 (z 방향, 굵기 5px — 십자 두 상자로 팔각 단면)"""
    fc = ("north", "south", "east", "west", "up", "down") if ends else ("east", "west", "up", "down")
    b.el((5.5, 6, z0), (10.5, 10, z1), {"all": cable_skin, "north": end_skin, "south": end_skin}, faces=fc)
    b.el((6, 5.5, z0), (10, 10.5, z1), {"all": cable_skin, "north": end_skin, "south": end_skin}, faces=fc)
def buried_cable_joint():
    """갈래 · 꺾임 · 끝 자리: 수지 접속함 (짙은 회녹색 둥근 몸통 + 양 끝 고무 띠 + 조임 띠 2줄)"""
    b = BM("buried_cable_joint", 64)
    body = then(mat(C("3a4238"), 0.05, vgrad=0.15), lambda f, k: [f.px(x, 1, C("5a6458")) for x in range(f.w)])
    b.el((4.5, 5.2, 4.5), (11.5, 10.8, 11.5), body)
    b.el((5.2, 4.5, 4.5), (10.8, 11.5, 11.5), body)
    b.el((4.5, 4.5, 5.2), (11.5, 11.5, 10.8), body)
    band = mat(C("1a1b1e"), 0.03, bevel=False)
    for y in (6.0, 9.4): b.el((4.3, y, 4.3), (11.7, y + 0.6, 11.7), band)                       # 조임 띠
    return b
def buried_cable_straight():
    b = BM("buried_cable_straight", 64)
    cable_round(b, 5, 11)
    return b
def buried_cable_arm():
    b = BM("buried_cable_arm", 64)
    cable_round(b, 0, 5.2)
    return b

@model
def cable_junction(on):
    """지중 단자함 — 콘크리트 받침 위 회녹색 철함 · 경고 표지 · 위 단자 2개 · 뒤로 땅속에 들어가는 굵은 전선"""
    b = BM("cable_junction_on" if on else "cable_junction", 128)
    con = then(mat(C("9a9a94"), 0.07, grime=0.3), bolts(C("6a6a64")))
    b.el((2, 0, 2), (14, 1.5, 14), con)                                                                                 # 콘크리트 받침
    box = C("5e6e5a")
    def front(f, k):
        mat(box, 0.04, grime=0.2)(f, k)
        f.rect(1, 1, f.w - 2, 1, mul(box, 1.25)); f.rect(1, f.h - 2, f.w - 2, 1, mul(box, 0.7))
        for y in range(2, f.h - 2): f.px(1, y, mul(box, 1.15)); f.px(f.w - 2, y, mul(box, 0.75))               # 문 테
        warn(f.w // 2 - 3, 2)(f, k)
        for y in range(f.h - 5, f.h - 2, 2): f.rect(3, y, f.w - 6, 1, mul(box, 0.6))                              # 통풍 줄
        f.px(f.w - 3, f.h // 2, C("c8ccd0"))                                                                       # 손잡이
    b.el((3, 1.5, 3), (13, 13, 13), {"all": then(mat(box, 0.04, grime=0.2), lambda f, k: f.row(0, mul(box, 1.2))), "north": front})
    b.el((2.6, 13, 2.6), (13.4, 14, 13.4), mat(mul(box, 0.85), 0.03))                                                     # 뚜껑 (조금 넓게)
    b.el((6, 0, 13), (10, 3, 15), cable_skin)                                                                           # 땅속으로 들어가는 굵은 전선
    b.el((11.2, 10.6, 2.85), (12.2, 11.4, 3.0), mat(C("3aff6a") if on else C("2a4a30"), bevel=False), glow=on)        # 작동 등
    term(b, 5, 14.6, 8, True, "U"); term(b, 11, 14.6, 8, False, "U")
    return b

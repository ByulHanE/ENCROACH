"""잠식 Create 기계 13종 (12/8) — 블록 모델(꺼짐/켜짐) · 움직이는 부품(partial) · 블록 상태 · 아이템 모델 · 언어 · 조합법(Create 기계 조합) · 전리품 · 미리보기.
 모델은 북쪽(-z)이 앞, 축은 아래에서 들어옴. Create 외장 그림은 create:block/... 를 가리키기만 함 (파일 복사 없음)."""
import sys, os, json, math, collections
sys.path.insert(0, "/home/claude/encroach/tools/electric")
from models_v2 import *
from blockmodel import render, RES

DATA = "/home/claude/encroach/src/main/resources/data"
M = collections.OrderedDict(); P = collections.OrderedDict()
def model(fn): M[fn.__name__] = fn; return fn
def partial(fn): P[fn.__name__] = fn; return fn
def B(name, size=128):
    b = BM(name, size, folder="machine"); return b

STEEL_D = C("3a3e44"); ENAMEL = C("e4e4dc"); OLIVE = C("4a5a36"); LAB = C("dcdcd6")
AND = CREATE_AND; BRA = CREATE_BRA; COP = CREATE_COP; IRON = CREATE_IRON
LED_G, LED_R, LED_B = C("3aff6a"), C("ff4a3a"), C("4ad8ff")
def led_el(b, f, t, on, col=LED_G, off=C("1e3a26")): b.el(f, t, mat(col if on else off, 0.02, bevel=False), glow=on)
def base_plate(b, y1=1.0, inset=0.5, p=None):
    b.el((inset, 0, inset), (16 - inset, y1, 16 - inset), p or then(mat(C("2a2c30"), 0.04), bolts(C("6a6e72"))))
def screen(on, col=C("3aff8a"), bg=C("0e1a14")):
    def p(f, k):
        f.fill(bg if True else None)
        if on:
            for y in range(1, f.h - 1, 2): f.rect(1, y, f.w - 2, 1, mul(bg, 1.6))
            for x in range(1, f.w - 1):                                                    # 파형
                y = int(f.h / 2 + math.sin(x * 1.3) * (f.h / 4))
                f.px(x, y, col)
        for x in range(f.w): f.px(x, 0, C("1a1b1e")); f.px(x, f.h - 1, C("1a1b1e"))
    return p

# ═════════════════════════════════════════ 생존

@model
def refrigerator(on):
    """가로 2칸 × 높이 2칸 양문형 (주 블록 = 왼쪽 아래, 모델 x 0~32)"""
    b = B("refrigerator_on" if on else "refrigerator", 256)
    body = mat(ENAMEL, 0.025, vgrad=0.05, grime=0.08)
    b.el((0.5, 1.5, 2), (31.5, 31.5, 15.5), body)                                                    # 몸통
    b.el((0, 0, 1.5), (32, 1.5, 16), then(mat(C("2a2c30")), bolts()))                                 # 받침 (축은 왼쪽 아래 칸)
    def door(left):
        def p(f, k):
            mat(ENAMEL, 0.018, vgrad=0.06)(f, k)
            for y in (0, f.h - 1): f.row(y, C("c8c8c0"))
            f.col(0 if left else f.w - 1, C("b8b8b0"))
            if left:                                                                                  # 얼음·물 디스펜서
                x0, y0 = 3, 7
                f.rect(x0, y0, 8, 10, C("2a2c30")); f.rect(x0 + 1, y0 + 1, 6, 8, C("1a1b1e"))
                f.rect(x0 + 3, y0 + 1, 2, 2, C("8a9298")); f.rect(x0 + 1, y0 + 8, 6, 1, C("6a6e72"))
                f.rect(x0, y0 - 3, 8, 2, C("1a1c20")); [f.px(x0 + 1 + i * 2, y0 - 2, C("4ad8ff") if on else C("2a3a44")) for i in range(3)]
            f.rect(1, f.h - 4, f.w - 2, 2, C("2a2c30")); [f.px(x, f.h - 3, C("5a5e64")) for x in range(2, f.w - 2, 2)]   # 아래 그릴
        return p
    b.el((16.15, 2, 1.4), (31.2, 31, 2), door(True))                                                # 앞에서 봐서 왼쪽 문 (냉동, 모델 +x 쪽 = 옆 칸)
    b.el((0.8, 2, 1.4), (15.85, 31, 2), door(False))                                                 # 앞에서 봐서 오른쪽 문 (냉장, 주 블록)
    chrome = mat(C("c8ccd0"), 0.03, vgrad=0.3)
    for x in (14.2, 16.9): b.el((x, 9, 0.2), (x + 0.9, 26, 1.4), chrome)                              # 긴 손잡이
    for x in (14.2, 16.9):
        for y in (9, 25.2): b.el((x, y, 1.0), (x + 0.9, y + 0.8, 1.4), mat(C("8a9298")))
    b.el((0.5, 31.5, 2), (31.5, 32, 15.5), mat(C("d0d0c8"), 0.02))                                  # 위 덮개
    b.el((22, 28, 1.3), (29, 30, 1.45), mat(C("1a1c20"), bevel=False))                               # 온도 표시
    led_el(b, (22.5, 28.5, 1.2), (25.5, 29.5, 1.35), on, LED_B, C("1e2e3a"))
    b.el((26.3, 28.5, 1.2), (27.3, 29.5, 1.35), mat(C("3aff6a") if on else C("2a3a2a")), glow=on)
    b.el((2, 2, 15.5), (30, 30, 16), {"all": COP, "south": then(mat(C("2a2c30")), lambda f, k: [f.rect(1, y, f.w - 2, 1, C("c87a46")) for y in range(1, f.h - 1, 2)])})   # 뒤 냉각 코일
    term(b, 8, 3, 16.4, True)
    b.particle = "create:block/andesite_casing"
    return b

@model
def biofuel_refinery(on):
    """가로 3 × 깊이 3 × 높이 2 — 주 블록 = 가운데 아래 (모델 x·z −16~32). 가운데 큰 발효조 + 증류탑 2개 + 휘발유 통 선반"""
    b = B("biofuel_refinery_on" if on else "biofuel_refinery", 256)
    b.el((-16, 0, -16), (32, 4, 32), {"all": BRA, "up": then(mat(C("6a5a3a"), 0.06, grime=0.3), lambda f, k: [f.rect(0, y, f.w, 1, C("4a3e28")) for y in range(0, f.h, 6)])})   # 바닥 (철판 깐 황동)
    vat = then(mat(C("6a7076"), 0.05, vgrad=0.15, grime=0.35), only(("north", "south", "east", "west"), lambda f, k: ([f.row(y, C("4a5056")) for y in (2, f.h // 2, f.h - 3)], [f.px(x, y, C("9aa0a6")) for x in range(1, f.w, 4) for y in (1, f.h // 2 - 1, f.h - 2)])))
    rounded(b, -6, 4, -6, 22, 24, 22, vat, r=3)                                                       # 발효조 (리벳 띠)
    b.el((-5, 24, -5), (21, 25, 21), {"all": mat(C("4a5056")), "up": lambda f, k: (f.fill(C("3a3e44")), f.rect(2, 2, f.w - 4, f.h - 4, C("5a7a2a")), [f.px(x, y, C("8ab03a")) for x in range(2, f.w - 2) for y in range(2, f.h - 2) if hn(x, y, 5) > 0.45])})   # 열린 위 (발효 찌꺼기)
    b.el((-4, 9, -6.6), (3, 15, -6), then(mat(C("1a1c20")), lambda f, k: f.rect(1, 1, f.w - 2, f.h - 2, C("5a7a2a", 200))))   # 들여다보는 창
    b.el((10, 8, -6.8), (16, 13, -6), then(mat(C("e8e8e0"), bevel=False), lambda f, k: (f.row(0, C("c8c8c0")), f.rect(4, 1, 2, 1, C("e0443a")), f.px(2, 3, C("2a2a2a")), f.px(3, 2, C("2a2a2a")))))   # 압력계
    col = then(mat(C("c87a46"), 0.04, vgrad=0.25), only(("north", "east", "west", "south"), lambda f, k: [f.row(y, C("8a4a26")) for y in range(2, f.h, 5)]))
    b.el((23, 4, -13), (30, 32, -6), col)                                                            # 증류탑 1 (앞 오른쪽)
    b.el((23, 4, 22), (30, 30, 29), col)                                                             # 증류탑 2 (뒤 오른쪽)
    for z0 in (-13, 22): b.el((22.5, 28, z0 - 0.5), (30.5, 29, z0 + 7.5), mat(C("8a4a26")))
    pipe = mat(C("c87a46"), 0.03)
    b.el((20, 20, -10.5), (23, 22, -8.5), pipe); b.el((20, 20, 24.5), (23, 22, 26.5), pipe)          # 발효조 → 탑 관
    b.el((26, 4, -6), (28, 6, 22), pipe)                                                             # 탑끼리 바닥 관
    b.el((-14, 4, 24), (-2, 18, 30), {"all": mat(C("5a5e64"), 0.05, grime=0.3), "up": lambda f, k: (f.fill(C("2a2c30")), f.rect(1, 1, f.w - 2, f.h - 2, C("4a3a24")))})   # 유기물 투입구 (뒤 왼쪽)
    b.el((-15, 18, 23), (-1, 19, 31), mat(C("3a3e44")))
    rack = mat(C("3a3e44"), 0.03)                                                                     # 휘발유 통 선반 (앞 왼쪽)
    b.el((-15, 4, -15), (-13.5, 16, -13.5), rack); b.el((-8.5, 4, -15), (-7, 16, -13.5), rack)
    b.el((-15, 10, -15), (-7, 10.6, -8), rack)
    can = then(mat(C("c42a24"), 0.04, vgrad=0.2), only(("north",), lambda f, k: f.rect(1, 1, f.w - 2, 1, C("f2c21e"))))
    b.el((-14.5, 4, -14), (-11, 9.5, -9.5), can); b.el((-11, 4, -14), (-7.5, 9.5, -9.5), can); b.el((-14.5, 10.6, -14), (-11, 16, -9.5), can)
    for (x, z) in ((-16, -16), (31, -16), (-16, 31), (31, 31)): b.el((x, 4, z), (x + 1, 12, z + 1), mat(C("e8b820")))   # 모서리 난간 기둥
    b.el((-16, 11, -16), (32, 12, -15), hazard_band(0, 1))
    b.el((-14, 4, -2), (-9, 12, 4), then(mat(C("2a2c30")), lambda f, k: [f.px(x, 2, LED_G if on else C("2a3a2a")) for x in range(1, f.w - 1, 2)]), glow=on)   # 조작반
    led_el(b, (-13, 10, -2.4), (-10, 11, -2), on, C("f2c21e"), C("3a3a1e"))
    term(b, 8, 6, 31.4, True)
    b.particle = "create:block/brass_casing"
    return b
@partial
def biofuel_refinery_mixer():
    b = B("biofuel_refinery_mixer")
    b.el((3, 25, 3), (13, 31, 13), {"all": AND})                                                      # 섞개 모터 (안데사이트)
    b.el((6, 31, 6), (10, 32, 10), mat(C("3a3e44")))
    b.el((7, 14, 7), (9, 25, 9), mat(C("8a9298"), 0.03))                                              # 축
    for ang in (0, 45):
        r = ((8, 16, 8), "y", ang) if ang else None
        b.el((0, 15, 7.3), (16, 17, 8.7), mat(C("6a6e72")), rot=r); b.el((7.3, 15, 0), (8.7, 17, 16), mat(C("6a6e72")), rot=r)
    return b
@model
def canning_machine(on):
    b = B("canning_machine_on" if on else "canning_machine")
    b.el((0, 0, 0), (16, 8, 16), {"all": AND, "north": then(mat(C("6e5638"), 0.04), lambda f, k: (f.rect(2, 2, f.w - 4, f.h - 4, C("8c8c88")), f.rect(3, 3, f.w - 6, 1, C("2a2c30"))))})
    b.el((1, 8, 1), (15, 9, 15), mat(C("8a9298"), 0.03))                                           # 작업대 판
    b.el((5, 9, 5), (11, 9.5, 11), mat(C("2a2c30")))                                                # 깡통 받침
    can = then(mat(C("c8ccd0"), 0.04, vgrad=0.3), only(("north", "south", "east", "west"), lambda f, k: (f.row(1, C("e0443a")), f.row(2, C("e0443a")))))
    b.el((6.5, 9.5, 6.5), (9.5, 13, 9.5), can)                                                       # 깡통
    for x in (2, 12.5): b.el((x, 9, 3), (x + 1.5, 16, 4.5), mat(C("b88a2e"), 0.04))                  # 압착기 기둥 (황동)
    for x in (2, 12.5): b.el((x, 9, 11.5), (x + 1.5, 16, 13), mat(C("b88a2e"), 0.04))
    b.el((2, 14, 3), (14, 16, 13), {"all": BRA, "down": mat(C("6a5420"))})                           # 압착기 머리
    b.el((6, 12.6 if on else 13.4, 6), (10, 14, 10), mat(C("8a9298"), 0.03, vgrad=0.2))              # 누르개
    glassw = then(mat(C("a8d0e8", 150), 0.02, bevel=False), lambda f, k: f.rect(0, f.h // 2, f.w, f.h - f.h // 2, C("3f76e4", 200)))
    b.el((13.5, 9, 6), (15.5, 13.5, 11), glassw)                                                      # 물통 (유리)
    b.el((13.3, 13.5, 5.8), (15.7, 14.2, 11.2), mat(C("6a6e72")))
    led_el(b, (3, 5.5, -0.15), (4, 6.5, 0), on)
    b.translucent = True
    b.particle = "create:block/andesite_casing"
    term(b, 8, 4, 16.6, True)                                                                      # 전기 입력 (회전 없을 때)
    return b

# ═════════════════════════════════════════ 방어
@model
def sentry_turret(on):
    b = B("sentry_turret_on" if on else "sentry_turret")
    b.el((1, 0, 1), (15, 5, 15), {"all": AND, "north": then(mat(C("4a5a36"), 0.05), hazard_band(0, 1), lambda f, k: f.rect(f.w // 2 - 2, 2, 4, 2, C("1a1b1e")))})
    b.el((3, 5, 3), (13, 6.5, 13), then(mat(C("2a2c30")), bolts()))                                   # 회전판
    b.el((5, 6.5, 5), (11, 8, 11), mat(C("3a3e44")))
    led_el(b, (2, 3, 0.85), (3, 4, 1), on, LED_R, C("3a1a1a"))
    b.particle = "create:block/andesite_casing"
    term(b, 8, 2.5, 15.6, True)                                                                      # 전기 입력 (회전 없을 때)
    return b
@partial
def sentry_turret_head():
    b = B("sentry_turret_head")
    od = mat(OLIVE, 0.05, vgrad=0.15, grime=0.2)
    b.el((6, 8, 6), (10, 9, 10), mat(C("2a2c30")))                                                   # 목
    for x in (4.2, 11): b.el((x, 8.5, 6.5), (x + 0.8, 12, 9.5), mat(C("3a3e44")))                     # 받침 팔
    b.el((5, 9, 4), (11, 12.6, 12), od)                                                               # 몸통 (기관부)
    b.el((5.5, 12.6, 6), (10.5, 13.4, 11), mat(C("2a2c30")))                                          # 덮개
    b.el((7, 13.4, 6.5), (9, 14.6, 9.5), mat(C("1a1b1e"))); b.el((7.3, 13.7, 6.3), (8.7, 14.3, 6.5), mat(C("4ad8ff")))   # 조준경
    b.el((7.2, 9.6, -3.5), (8.8, 11.2, 4), mat(C("26282c"), 0.03, vgrad=0.2))                         # 총열
    b.el((6.8, 9.2, -1), (9.2, 11.6, 1.5), then(mat(C("3a3e44")), lambda f, k: [f.col(x, C("1a1b1e")) for x in range(1, f.w, 2)]))   # 총열 덮개 (구멍)
    b.el((6.9, 9.3, -4.3), (9.1, 11.5, -3.3), mat(C("1a1b1e")))                                       # 소염기
    b.el((11, 8.5, 6.5), (14, 11.5, 10.5), then(mat(C("5a6a42"), 0.05), lambda f, k: f.rect(1, 1, f.w - 2, 1, C("e8c84a"))))   # 탄통
    b.el((10.8, 10.2, 4.5), (11.6, 10.8, 6.5), mat(C("c8a83a")))                                      # 탄띠
    return b

@model
def searchlight(on):
    b = B("searchlight_on" if on else "searchlight")
    b.el((2, 0, 2), (14, 3, 14), {"all": mat(OLIVE, 0.05, grime=0.25), "up": then(mat(OLIVE), bolts())})
    b.el((4, 3, 4), (12, 4, 12), mat(C("2a2c30")))
    b.el((6, 4, 6), (10, 5, 10), mat(C("3a3e44")))
    b.particle = "create:block/andesite_casing"
    term(b, 8, 1.5, 14.6, True)                                                                      # 전기 입력 (회전 없을 때)
    return b
@partial
def searchlight_head():
    b = B("searchlight_head")
    od = mat(OLIVE, 0.05, vgrad=0.15)
    b.el((6.5, 5, 6.5), (9.5, 6, 9.5), mat(C("2a2c30")))
    b.el((3, 5.5, 7), (13, 6.5, 9), od)                                                               # 멍에
    for x in (3, 12): b.el((x, 6.5, 7), (x + 1, 11.5, 9), od)
    rounded(b, 4, 6.5, 3.5, 12, 14.5, 12, od, r=1)                                                    # 몸통 (둥근 통)
    def lens(f, k):
        for y in range(f.h):
            for x in range(f.w):
                d = math.hypot(x - f.w / 2 + .5, y - f.h / 2 + .5)
                f.px(x, y, mix(C("fffbe0"), C("c8c0a0"), min(1, d / (f.w / 2))))
        for i in range(f.w): f.px(i, i, C("ffffff"))
    b.el((4.6, 7.1, 3.0), (11.4, 13.9, 3.5), lens)
    b.el((4.2, 6.7, 2.6), (11.8, 7.1, 3.5), mat(C("2a2c30"))); b.el((4.2, 13.9, 2.6), (11.8, 14.3, 3.5), mat(C("2a2c30")))
    b.el((4.2, 7.1, 2.6), (4.6, 13.9, 3.5), mat(C("2a2c30"))); b.el((11.4, 7.1, 2.6), (11.8, 13.9, 3.5), mat(C("2a2c30")))
    for z in (9, 10, 11): b.el((5, 14.5, z), (11, 15.3, z + 0.5), mat(C("2a2c30")))                    # 방열 핀
    b.el((7.2, 14.5, 4.5), (8.8, 15.5, 8), mat(C("3a3e44")))                                          # 손잡이
    return b

@model
def infected_radar(on):
    b = B("infected_radar_on" if on else "infected_radar")
    b.el((2, 0, 2), (14, 7, 14), {"all": IRON, "north": then(mat(C("4a5056"), 0.03), bolts())})
    b.el((3.5, 2, 1.5), (12.5, 6, 2), screen(on, C("ff4a3a"), C("1a0e0e")), glow=on)                 # 빨간 화면
    b.el((6.5, 7, 6.5), (9.5, 9, 9.5), mat(C("2a2c30")))                                              # 기둥 받침
    b.particle = "create:block/industrial_iron_block"
    term(b, 8, 3.5, 14.6, True)                                                                      # 전기 입력 (회전 없을 때)
    return b
@partial
def infected_radar_dish():
    b = B("infected_radar_dish")
    b.el((7.3, 9, 7.3), (8.7, 11.5, 8.7), mat(C("6a6e72")))                                          # 축대
    b.el((6.5, 11, 7), (9.5, 12.5, 9.5), mat(C("3a3e44")))                                            # 경첩
    w = mat(C("d8dcd8"), 0.04, vgrad=0.1); R = ((8, 12.5, 8), "x", -22.5)
    b.el((2, 10.5, 7), (14, 15.5, 7.8), w, rot=R)                                                      # 접시 (위로 기울임)
    b.el((3, 9.5, 7.8), (13, 10.5, 8.6), w, rot=R); b.el((3, 15.5, 7.8), (13, 16.5, 8.6), w, rot=R)
    b.el((1, 11.5, 7.8), (2, 14.5, 8.6), w, rot=R); b.el((14, 11.5, 7.8), (15, 14.5, 8.6), w, rot=R)
    b.el((4, 11, 6.4), (12, 15, 7), mat(C("eef0ee"), 0.02), rot=R)
    b.el((7.6, 12.6, 2), (8.4, 13.4, 6.4), mat(C("3a3e44")), rot=R)                                   # 수신부 막대
    b.el((7, 12, 1.2), (9, 14, 2), mat(C("c8302a")), rot=R)
    return b

# ═════════════════════════════════════════ 가공
@model
def scrap_recycler(on):
    b = B("scrap_recycler_on" if on else "scrap_recycler")
    b.el((1, 0, 1), (15, 10, 15), {"all": AND, "north": then(mat(C("6e5638"), 0.04), lambda f, k: (f.rect(3, 3, f.w - 6, f.h - 5, C("1a1b1e")), hazard_band(f.h - 2, 2)(f, k)))})
    b.el((4.5, 1.5, 0.4), (11.5, 5, 1), mat(C("2a2c30")))                                              # 나오는 구멍
    hop = mat(C("5a5e64"), 0.05, grime=0.3)
    b.el((1, 10, 1), (15, 11, 15), mat(C("3a3e44")))
    b.el((0, 11, 0), (16, 16, 2), hop); b.el((0, 11, 14), (16, 16, 16), hop)                           # 깔때기 벽
    b.el((0, 11, 2), (2, 16, 14), hop); b.el((14, 11, 2), (16, 16, 14), hop)
    rol = lambda f, k: [f.px(x, y, mul(C("8a9298"), 1.2 if (x + y) % 3 == 0 else 0.8)) for x in range(f.w) for y in range(f.h)]
    b.el((2, 11, 3), (14, 13.5, 7.6), rol); b.el((2, 11, 8.4), (14, 13.5, 13), rol)                  # 분쇄 롤러 2개
    for z in (3.5, 5, 6.5, 9, 10.5, 12): b.el((2, 13.5, z), (14, 13.9, z + 0.5), mat(C("c8ccd0")))     # 이빨
    led_el(b, (12.5, 8, 0.85), (13.5, 9, 1), on, C("f2c21e"), C("3a3a1e"))
    b.particle = "create:block/andesite_casing"
    term(b, 8, 3, 15.6, True)                                                                      # 전기 입력 (회전 없을 때)
    return b

# ═════════════════════════════════════════ 연구
@model
def tissue_analyzer(on):
    b = B("tissue_analyzer_on" if on else "tissue_analyzer")
    b.el((0.5, 0, 1), (15.5, 7, 15), {"all": mat(LAB, 0.025, vgrad=0.08, grime=0.1), "north": then(mat(LAB, 0.02), lambda f, k: (f.rect(1, 1, f.w - 2, 1, C("2e8e8a")), [f.rect(x, f.h - 3, 2, 1, C("3a3e44")) for x in range(2, f.w - 2, 3)]))})
    b.el((1, 7, 9), (15, 15, 15), {"all": mat(LAB, 0.025, vgrad=0.08), "north": mat(C("1a1c20"))})       # 화면 통
    b.el((2, 8, 8.6), (14, 14, 9), screen(on, C("3aff8a"), C("0a1a14")), glow=on)                      # 분석 화면
    b.el((3, 7, 3), (8, 7.6, 8), mat(C("c8ccd0")))                                                     # 시료대
    b.el((4.5, 7.6, 4.5), (6.5, 7.9, 6.5), mat(C("8a2a24")))                                           # 시료 (조직)
    b.el((9.5, 7, 3.5), (11, 12, 5), mat(C("3a3e44"))); b.el((5, 10.8, 3.6), (11, 11.8, 4.9), mat(C("3a3e44")))   # 현미경 팔
    b.el((5, 9, 3.6), (6.5, 10.8, 4.9), mat(C("1a1b1e")))                                               # 대물렌즈
    b.el((11.5, 7, 2), (14, 8.5, 7), then(mat(C("2a2c30")), lambda f, k: [f.px(x, 1, C("e8e8e0")) for x in range(1, f.w - 1, 2)]))   # 종이 넣는 곳
    led_el(b, (13, 2, 0.85), (14, 3, 1), on, C("2ee8d0"), C("1e3a38"))
    b.particle = "create:block/industrial_iron_block"
    term(b, 8, 2, 15.6, True)                                                                      # 전기 입력 (회전 없을 때)
    return b

import models36
models36.register(M, P, B, led_el, screen, LED_G, LED_R, LED_B, AND, BRA, COP, IRON)
HAS_PARTIAL = {"sentry_turret": "sentry_turret_head", "searchlight": "searchlight_head", "infected_radar": "infected_radar_dish", "biofuel_refinery": "biofuel_refinery_mixer",
               "dough_mixer": "dough_mixer_whisk"}
ELEC = ["electric_pump", "power_meter"]

# ═════════════════════════════════════════ 글 · 조합 · 데이터
KO = {"refrigerator": "냉장고", "canning_machine": "통조림 기계", "sentry_turret": "자동 포탑", "searchlight": "감시 탐조등", "infected_radar": "감염체 레이더",
      "scrap_recycler": "고물 분해기", "biofuel_refinery": "바이오 연료 정제기", "tissue_analyzer": "조직 분석기"}
EN = {"refrigerator": "Refrigerator", "canning_machine": "Canning Machine", "sentry_turret": "Sentry Turret", "searchlight": "Searchlight", "infected_radar": "Infected Radar",
      "scrap_recycler": "Scrap Recycler", "biofuel_refinery": "Biofuel Refinery", "tissue_analyzer": "Tissue Analyzer"}
KO.update({"meat_grinder": "고기 분쇄기", "dough_mixer": "반죽기", "noodle_maker": "제면기", "ice_maker": "제빙기",
      "compost_press": "퇴비 압축기",})
EN.update({"meat_grinder": "Meat Grinder", "dough_mixer": "Dough Mixer", "noodle_maker": "Noodle Maker", "ice_maker": "Ice Maker",
      "compost_press": "Compost Press",})
HOW_KO = {"refrigerator": "가로 2 × 높이 2 · 왼쪽 문 = 냉동실 18칸(음식이 안 묵음) · 오른쪽 문 = 냉장실 18칸(4배 느리게 묵음) · 누른 문의 칸이 열림",
          "canning_machine": "생고기·생선·사과·토마토·두부 + 빈 깡통 + 물 100 mB → 통조림",
          "sentry_turret": "회전 + 전기 둘 다 필요 · 아래 칸에 TaCZ 탄이나 화살을 넣으면 18칸 안 감염체·적을 쏨 (빠를수록 연사)",
          "searchlight": "회전 + 전기 둘 다 필요 · 좌우로 비추며 빛이 닿는 곳을 밝히고 빛에 걸린 감염체·적을 빛나게 함 (밤 32칸 · 낮엔 12칸, 전기·전구 2배)",
          "infected_radar": "회전 + 전기 둘 다 필요 · 주변 감염체·적 수만큼 레드스톤 신호 (빠를수록 넓게, 최대 64칸)",
          "scrap_recycler": "철·금·다이아·가죽 연장과 갑옷, 빈 깡통 등 → 재료 (남은 내구도만큼)",
          "biofuel_refinery": "가로 3 × 깊이 3 × 높이 2 · 유기물 64점 + 빈 깡통 → 휘발유 통 (연비가 나쁨)",
          "tissue_analyzer": "감염 조직 표본 + 종이 → 감염체 분석 보고서 (약점 · 저항 · 대응법)",
          "meat_grinder": "쇠고기 → 햄버거 패티 2 · 돼지·닭·양·토끼 고기 → 소시지 2",
          "dough_mixer": "밀가루 + 물 250 mB (+ 달걀 → 튀김 반죽 3 · + 식용유 → 반죽 3 · 둘 다 없으면 반죽 1)",
          "noodle_maker": "반죽 + 밀가루 → 생면 3 · 반죽만 → 생면 1 · 감자 전분 → 당면 2",
         
          "ice_maker": "물 1000 mB → 얼음 (파이프로 물을 넣음)",
         
         
         
          "compost_press": "상한 음식 2 → 뼛가루 2 · 썩은 살점 4 → 뼛가루 · 퇴비 재료 8 → 흙 + 뼛가루",
         
          "electric_pump": "뒤 칸(탱크·대야·물 원천)에서 빨아 앞 칸 탱크로 밀어 보냄 · 위 단자",
          "power_meter": "왼쪽 빨강으로 받아 오른쪽 파랑으로 넘김 · 흐름을 재서 비교기 신호 (32 FE/t 마다 1)",}
HOW_EN = {"refrigerator": "2 wide × 2 tall · left door = freezer, 18 slots (no aging) · right door = fridge, 18 slots (ages 4× slower) · opens the door you click",
          "canning_machine": "Raw meat/fish, apple, tomato or tofu + empty can + 100 mB water → canned food",
          "sentry_turret": "Needs rotation + electricity · load TaCZ ammo or arrows; shoots infected and hostiles within 18 blocks",
          "searchlight": "Needs rotation + electricity · sweeps, lights where the beam lands, makes infected/hostiles glow (32 at night · 12 by day, 2× power and bulb wear)",
          "infected_radar": "Needs rotation + electricity · redstone signal = number of nearby infected/hostiles (faster = wider, up to 64)",
          "scrap_recycler": "Iron/gold/diamond/leather tools & armor, empty cans… → materials",
          "biofuel_refinery": "3 × 3 × 2 tall · 64 points of organic waste + empty can → gasoline can (poor yield)",
          "tissue_analyzer": "Infected tissue sample + paper → infected analysis report (weak points, resistances, tactics)",
          "meat_grinder": "Beef → 2 raw patties · pork/chicken/mutton/rabbit → 2 sausages",
          "dough_mixer": "Flour + 250 mB water (+ egg → 3 batter · + oil → 3 dough · alone → 1 dough)",
          "noodle_maker": "Dough + flour → 3 fresh noodles · dough → 1 · potato starch → 2 glass noodles",
         
          "ice_maker": "1000 mB water → ice",
         
         
         
          "compost_press": "2 spoiled food → 2 bone meal · 4 rotten flesh → bone meal · 8 compostables → dirt + bone meal",
         
          "electric_pump": "Pulls fluid from behind and pushes it into the tank in front · port on top",
          "power_meter": "Passes power from the red to the blue port and outputs a comparator signal (1 per 32 FE/t)",}
GUI_KO = {"itemGroup.encroach.machines": "잠식: Create 기계",
          "tooltip.encroach.machine.kinetic": "Create 회전력 (아래에서 축) · 부하 %s su/RPM · %s",
          "tooltip.encroach.machine.speed.none": "아무 속도", "tooltip.encroach.machine.speed.slow": "느린 속도 이상",
          "tooltip.encroach.machine.speed.medium": "보통 속도 이상 (30 RPM)", "tooltip.encroach.machine.speed.fast": "빠른 속도 이상 (100 RPM)",
          "gui.encroach.machine.running": "작동 중", "gui.encroach.machine.idle": "대기", "gui.encroach.machine.no_power": "회전 없음",
          "gui.encroach.machine.overstressed": "과부하", "gui.encroach.machine.slow": "너무 느림",
          "gui.encroach.machine.water": "물", "gui.encroach.machine.purified": "정수된 물", "gui.encroach.machine.empty": "비어 있음",
          "gui.encroach.machine.ammo": "남은 탄", "gui.encroach.machine.radar": "감염체 %s", "gui.encroach.machine.range": "범위 %s칸",
          "gui.encroach.machine.signal": "신호 %s", "gui.encroach.machine.light": "빛에 걸림 %s", "gui.encroach.machine.blade": "한 번에 %s 피해",
          "gui.encroach.machine.clean_use": "정수된 물 5 mB / 1칸", "gui.encroach.machine.cold": "냉장 중 — 음식이 묵지 않음",
          "gui.encroach.machine.warm": "멈춤 — 음식이 묵음", "gui.encroach.machine.biomass": "유기물 %s / %s",
          "goggles.encroach.machine.title": "잠식 기계", "goggles.encroach.machine.on": "작동 중", "goggles.encroach.machine.off": "멈춤",
          "goggles.encroach.machine.ammo": "남은 탄 %s발", "goggles.encroach.machine.radar": "감염체 %s마리 (범위 %s칸)",
          "goggles.encroach.machine.light": "비추는 거리 %s칸", "goggles.encroach.machine.clean": "정화 범위 %s칸",
          "goggles.encroach.machine.biomass": "유기물 %s / %s점", "goggles.encroach.machine.blade": "한 번에 %s 피해",
          "goggles.encroach.machine.cold": "냉장 중", "goggles.encroach.machine.warm": "냉장 꺼짐", "goggles.encroach.machine.progress": "진행 %s%%",
          "goggles.encroach.machine.fluid": "탱크 %s / %s mB",
          "goggles.encroach.machine.elec_on": "전기로 작동 중 (%s FE/t)", "goggles.encroach.machine.elec_off": "회전이 없으면 전기로 돎 (%s FE/t, 뒤 빨간 단자)",
          "gui.encroach.machine.electric": "전기로 작동",
          "gui.encroach.machine.freezer_room": "냉장고 — 냉동실", "gui.encroach.machine.fridge_room": "냉장고 — 냉장실", "gui.encroach.machine.freezer": "냉동 −18°C", "gui.encroach.machine.freezer_off": "냉동 (꺼짐)", "gui.encroach.machine.chiller": "냉장 3°C", "gui.encroach.machine.chiller_off": "냉장 (꺼짐)",
          "goggles.encroach.machine.daylight": "낮 — 빛이 묻힘: 전기 · 전구 2배, 범위 12칸",
          "gui.encroach.machine.need_elec": "전기 없음", "gui.encroach.machine.need_turn": "회전 없음",
          "goggles.encroach.machine.both_on": "회전 + 전기로 작동 중 (%s FE/t)", "goggles.encroach.machine.both_no_elec": "전기가 없어 멈춤 — 뒤 빨간 단자에 %s FE/t 필요",
          "goggles.encroach.machine.both_no_turn": "회전이 없어 멈춤 — 회전과 전기(%s FE/t)가 둘 다 필요",
          "tooltip.encroach.machine.both": "회전과 전기가 둘 다 있어야 작동 (전기 %s FE/t, 뒤 빨간 단자)",
          "tooltip.encroach.machine.size.refrigerator": "크기: 가로 2 × 높이 2 (놓을 자리가 비어 있어야 함)",
          "tooltip.encroach.machine.size.biofuel_refinery": "크기: 가로 3 × 깊이 3 × 높이 2 (가운데 아래가 축 자리)",
          "tooltip.encroach.machine.elec": "잠식 전기 호환: 뒤 빨간 단자에 전선을 이으면 회전 없이도 돎",
          "block.encroach.machine_part": "기계 부분",
          "item.encroach.infected_tissue": "감염 조직 표본", "item.encroach.infected_tissue.of": "감염 조직 표본 (%s)",
          "item.encroach.infected_report": "감염체 분석 보고서", "item.encroach.infected_report.of": "감염체 분석 보고서: %s",
          "tooltip.encroach.infected_tissue": "조직 분석기(Create)에 종이와 함께 넣으면 분석 보고서가 됨",
          "report.encroach.stats": "체력 %s · 공격 %s · 방어 %s · 속도 %s", "report.encroach.unknown": "자료 부족 — 분석할 수 없음",
          "report.encroach.h.weak": "약점: ", "report.encroach.h.resist": "저항: ", "report.encroach.h.tip": "대응: ",
          "goggles.encroach.machine.elec_use": "전기 %s FE/t", "goggles.encroach.machine.meter": "받음 %s · 보냄 %s FE/t",
          "gui.encroach.machine.no_elec": "전기 없음", "gui.encroach.machine.pump_hint": "뒤에서 빨아 앞으로",
          "gui.encroach.machine.well_hint": "파이프로 물을 뽑아 씀",
          "gui.encroach.machine.meter": "%s FE/t", 
          "gui.encroach.machine.flow": "%s FE/t", 
          }
GUI_EN = {"itemGroup.encroach.machines": "Encroach: Create Machines",
          "tooltip.encroach.machine.kinetic": "Create rotation (shaft from below) · %s su/RPM · %s",
          "tooltip.encroach.machine.speed.none": "any speed", "tooltip.encroach.machine.speed.slow": "slow or faster",
          "tooltip.encroach.machine.speed.medium": "medium speed or faster (30 RPM)", "tooltip.encroach.machine.speed.fast": "fast speed (100 RPM)",
          "gui.encroach.machine.running": "Running", "gui.encroach.machine.idle": "Idle", "gui.encroach.machine.no_power": "No rotation",
          "gui.encroach.machine.overstressed": "Overstressed", "gui.encroach.machine.slow": "Too slow",
          "gui.encroach.machine.water": "Water", "gui.encroach.machine.purified": "Purified water", "gui.encroach.machine.empty": "Empty",
          "gui.encroach.machine.ammo": "Ammo", "gui.encroach.machine.radar": "Infected %s", "gui.encroach.machine.range": "Range %s",
          "gui.encroach.machine.signal": "Signal %s", "gui.encroach.machine.light": "Lit %s", "gui.encroach.machine.blade": "%s dmg per hit",
          "gui.encroach.machine.clean_use": "5 mB per block", "gui.encroach.machine.cold": "Cooling — food keeps",
          "gui.encroach.machine.warm": "Stopped — food ages", "gui.encroach.machine.biomass": "Biomass %s / %s",
          "goggles.encroach.machine.title": "Encroach machine", "goggles.encroach.machine.on": "Running", "goggles.encroach.machine.off": "Stopped",
          "goggles.encroach.machine.ammo": "%s rounds left", "goggles.encroach.machine.radar": "%s infected (range %s)",
          "goggles.encroach.machine.light": "Beam range %s", "goggles.encroach.machine.clean": "Cleansing range %s",
          "goggles.encroach.machine.biomass": "Biomass %s / %s", "goggles.encroach.machine.blade": "%s dmg per hit",
          "goggles.encroach.machine.cold": "Cooling", "goggles.encroach.machine.warm": "Not cooling", "goggles.encroach.machine.progress": "Progress %s%%",
          "goggles.encroach.machine.fluid": "Tank %s / %s mB",
          "goggles.encroach.machine.elec_on": "Running on electricity (%s FE/t)", "goggles.encroach.machine.elec_off": "Runs on electricity without rotation (%s FE/t, red port at back)",
          "gui.encroach.machine.electric": "Electric",
          "gui.encroach.machine.freezer_room": "Refrigerator — Freezer", "gui.encroach.machine.fridge_room": "Refrigerator — Fridge", "gui.encroach.machine.freezer": "Freezer −18°C", "gui.encroach.machine.freezer_off": "Freezer (off)", "gui.encroach.machine.chiller": "Fridge 3°C", "gui.encroach.machine.chiller_off": "Fridge (off)",
          "goggles.encroach.machine.daylight": "Daylight: beam washed out — 2× power and bulb wear, 12 block range",
          "gui.encroach.machine.need_elec": "No power", "gui.encroach.machine.need_turn": "No rotation",
          "goggles.encroach.machine.both_on": "Running on rotation + electricity (%s FE/t)", "goggles.encroach.machine.both_no_elec": "Stopped: no electricity — needs %s FE/t at the red port",
          "goggles.encroach.machine.both_no_turn": "Stopped: no rotation — needs rotation and electricity (%s FE/t)",
          "tooltip.encroach.machine.both": "Needs rotation AND electricity to run (%s FE/t, red port at back)",
          "tooltip.encroach.machine.size.refrigerator": "Size: 2 wide × 2 tall (space must be free)",
          "tooltip.encroach.machine.size.biofuel_refinery": "Size: 3 × 3 × 2 tall (shaft goes under the center)",
          "tooltip.encroach.machine.elec": "Encroach electricity: wire the red port at the back to run without rotation",
          "block.encroach.machine_part": "Machine Part",
          "item.encroach.infected_tissue": "Infected Tissue Sample", "item.encroach.infected_tissue.of": "Infected Tissue Sample (%s)",
          "item.encroach.infected_report": "Infected Analysis Report", "item.encroach.infected_report.of": "Analysis Report: %s",
          "tooltip.encroach.infected_tissue": "Analyze with paper in a Tissue Analyzer (Create)",
          "report.encroach.stats": "HP %s · Attack %s · Armor %s · Speed %s", "report.encroach.unknown": "Not enough data",
          "report.encroach.h.weak": "Weak: ", "report.encroach.h.resist": "Resists: ", "report.encroach.h.tip": "Tactics: ",
          "goggles.encroach.machine.elec_use": "Uses %s FE/t", "goggles.encroach.machine.meter": "In %s · Out %s FE/t",
          "gui.encroach.machine.no_elec": "No power", "gui.encroach.machine.pump_hint": "Pulls back, pushes front",
          "gui.encroach.machine.well_hint": "Extract with pipes",
          "gui.encroach.machine.meter": "%s FE/t", 
          "gui.encroach.machine.flow": "%s FE/t", 
          }

CR = "create:"
# Create 기계 조합대 (create:mechanical_crafting) — Create 부품이 들어감
RECIPES = {
    "refrigerator": (["ISSI", "IFFI", "ICCI", "IAAI"], {"I": CR + "iron_sheet", "S": CR + "copper_sheet", "F": CR + "encased_fan", "C": "minecraft:chest", "A": CR + "andesite_casing"}),
    "canning_machine": ([" P ", "BDB", "TAT"], {"P": CR + "mechanical_press", "B": CR + "brass_ingot", "D": CR + "depot", "T": CR + "fluid_tank", "A": CR + "andesite_casing"}),
    "sentry_turret": (["  B  ", "IMPMI", " SAS ", "  C  "], {"B": "minecraft:spyglass", "I": CR + "iron_sheet", "M": CR + "precision_mechanism", "P": "minecraft:dispenser", "S": CR + "brass_sheet", "A": CR + "andesite_casing", "C": CR + "cogwheel"}),
    "searchlight": ([" L ", "GEG", " A "], {"L": "minecraft:redstone_lamp", "G": "minecraft:glass_pane", "E": CR + "electron_tube", "A": CR + "andesite_casing"}),
    "infected_radar": ([" D ", "ETE", " A "], {"D": CR + "iron_sheet", "E": CR + "electron_tube", "T": "minecraft:observer", "A": CR + "andesite_casing"}),
    "scrap_recycler": (["I I", "CWC", " A "], {"I": CR + "iron_sheet", "C": CR + "crushing_wheel", "W": CR + "millstone", "A": CR + "andesite_casing"}),
    "biofuel_refinery": (["TPMPT", "BBABB", "TFFFT"], {"P": CR + "fluid_pipe", "M": CR + "mechanical_mixer", "T": CR + "fluid_tank", "B": CR + "basin", "A": CR + "brass_casing", "F": CR + "brass_sheet"}),
    "meat_grinder": ([" H ", "SPS", " A "], {"H": "minecraft:hopper", "S": CR + "iron_sheet", "P": CR + "mechanical_press", "A": CR + "andesite_casing"}),
    "dough_mixer": ([" M ", "BWB", " A "], {"M": CR + "mechanical_mixer", "B": CR + "brass_ingot", "W": CR + "basin", "A": CR + "andesite_casing"}),
    "noodle_maker": (["SSS", "CPC", " A "], {"S": CR + "iron_sheet", "C": CR + "cogwheel", "P": CR + "mechanical_press", "A": CR + "andesite_casing"}),
    "ice_maker": (["SFS", "TPT", " A "], {"S": CR + "copper_sheet", "F": CR + "encased_fan", "T": CR + "fluid_tank", "P": "minecraft:packed_ice", "A": CR + "copper_casing"}),
    "compost_press": ([" P ", "CBC", " A "], {"P": CR + "mechanical_press", "C": "minecraft:composter", "B": CR + "basin", "A": CR + "andesite_casing"}),
    "electric_pump": ([" W ", "PMP", " E "], {"W": "encroach:electric_wire", "P": CR + "fluid_pipe", "M": CR + "mechanical_pump", "E": CR + "electron_tube"}),
    "power_meter": (["SGS", "WEW", "SCS"], {"S": CR + "iron_sheet", "G": "minecraft:glass_pane", "W": "encroach:electric_wire", "E": CR + "electron_tube", "C": "minecraft:comparator"}),
    "tissue_analyzer": (["GEG", "SMS", " A "], {"G": "minecraft:glass_pane", "E": CR + "electron_tube", "S": "minecraft:spyglass", "M": CR + "precision_mechanism", "A": CR + "brass_casing"}),
}
# 잠식 재료 → Create 기계 처리 (분쇄 · 맷돌 · 섞기 · 압착)
CREATE_PROC = {
    "crush_empty_can": {"type": "create:crushing", "ingredients": [{"item": "encroach:empty_can"}], "processing_time": 80,
                        "results": [{"id": "minecraft:iron_nugget", "count": 2}, {"id": "minecraft:iron_nugget", "chance": 0.5}]},
    "crush_broken_miner_helmet": {"type": "create:crushing", "ingredients": [{"item": "encroach:broken_miner_helmet"}], "processing_time": 150,
                                  "results": [{"id": "minecraft:iron_nugget", "count": 6}, {"id": "minecraft:glass_pane", "chance": 0.5}]},
    "mill_spoiled_food": {"type": "create:milling", "ingredients": [{"item": "encroach:spoiled_food"}], "processing_time": 60,
                          "results": [{"id": "minecraft:bone_meal"}, {"id": "minecraft:bone_meal", "chance": 0.5}]},
    "mill_parasite_leg_segment": {"type": "create:milling", "ingredients": [{"item": "encroach:parasite_leg_segment"}], "processing_time": 100,
                                  "results": [{"id": "minecraft:bone_meal", "count": 2}, {"id": "minecraft:gunpowder", "chance": 0.25}]},
    "mix_detox_injection": {"type": "create:mixing", "ingredients": [{"item": "encroach:taint_gland"}, {"item": "minecraft:glass_bottle"}, {"type": "neoforge:single", "fluid": "encroach:purified_water", "amount": 250}],
                            "results": [{"id": "encroach:detox_injection"}]},
    "mix_antidote": {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [{"item": "minecraft:glow_berries"}, {"item": "minecraft:fermented_spider_eye"}, {"item": "minecraft:glass_bottle"}, {"type": "neoforge:single", "fluid": "encroach:purified_water", "amount": 250}],
                     "results": [{"id": "encroach:antidote"}]},
    "press_empty_can": {"type": "create:pressing", "ingredients": [{"item": "create:iron_sheet"}], "results": [{"id": "encroach:empty_can", "count": 2}]},
}

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
COND = [{"type": "neoforge:mod_loaded", "modid": "create"}]

def blockstates():
    Y = {"north": 0, "east": 90, "south": 180, "west": 270}
    for n in M:
        v = {}
        for f, y in Y.items():
            for a in ("false", "true"):
                d = {"model": f"encroach:block/machine/{n}" + ("_on" if a == "true" else "")}
                if y: d["y"] = y
                v[f"active={a},facing={f}"] = d
        wjson(f"{RES}/blockstates/{n}.json", {"variants": v})
        wjson(f"{RES}/models/item/{n}.json", {"parent": f"encroach:block/machine/{n}_item" if n in HAS_PARTIAL else f"encroach:block/machine/{n}"})

def lang():
    for f, N, T, G in (("ko_kr.json", KO, HOW_KO, GUI_KO), ("en_us.json", EN, HOW_EN, GUI_EN)):
        p = f"{RES}/lang/{f}"
        j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
        for k, v in N.items(): j["block.encroach." + k] = v
        for k, v in T.items(): j["block.encroach." + k + ".how"] = v
        j.update(G)
        import profiles
        PR = profiles.KO if f == "ko_kr.json" else profiles.EN
        for mob, (w, r, t) in PR.items():
            j[f"report.encroach.{mob}.weak"] = w; j[f"report.encroach.{mob}.resist"] = r; j[f"report.encroach.{mob}.tip"] = t
        for old in ("sterilizer", "water_bottler", "blade_barricade", "powered_centrifuge", "decontaminator"):   # 없앤 기계 (12/8 · 35)
            j.pop("block.encroach." + old, None); j.pop("block.encroach." + old + ".how", None)
        for old in ("gui.encroach.machine.blade", "gui.encroach.machine.clean_use", "goggles.encroach.machine.blade", "goggles.encroach.machine.clean"):
            j.pop(old, None)
        json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

def data():
    for n, (pat, key) in RECIPES.items():
        wjson(f"{DATA}/encroach/recipe/machine_{n}.json", {"neoforge:conditions": COND, "type": "create:mechanical_crafting", "accept_mirrored": False,
              "category": "misc", "key": {k: {"item": v} for k, v in key.items()}, "pattern": pat, "result": {"count": 1, "id": "encroach:" + n}})
    for n, r in CREATE_PROC.items():
        wjson(f"{DATA}/encroach/recipe/create_{n}.json", {"neoforge:conditions": COND, **r})
    for n in M:
        wjson(f"{DATA}/encroach/loot_table/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
              "entries": [{"type": "minecraft:item", "name": "encroach:" + n}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    # 기계 부분 블록 · 표본 · 보고서
    wjson(f"{RES}/blockstates/machine_part.json", {"variants": {"": {"model": "encroach:block/machine/machine_part"}}})
    wjson(f"{RES}/models/block/machine/machine_part.json", {"textures": {"particle": "create:block/andesite_casing"}, "elements": []})
    for it in ("infected_tissue", "infected_report"):
        wjson(f"{RES}/models/item/{it}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"encroach:item/{it}"}})
    sprites()
    p = f"{DATA}/minecraft/tags/block/mineable/pickaxe.json"
    j = json.load(open(p))
    j["values"] = [v for v in j["values"] if (v.get("id") if isinstance(v, dict) else v) not in ("encroach:" + o for o in ("sterilizer", "water_bottler", "blade_barricade", "powered_centrifuge", "decontaminator"))]
    for n in list(M) + ["machine_part"]:
        if not any((v.get("id") if isinstance(v, dict) else v) == "encroach:" + n for v in j["values"]): j["values"].append({"id": "encroach:" + n, "required": False})
    wjson(p, j)

def sprites():
    """표본(배양 접시 속 붉은 조직) · 보고서(클립보드 + 줄 + 빨간 표시) 16×16 — 글씨 없음"""
    from PIL import Image
    def px(im, pts, c):
        for (x, y) in pts: im.putpixel((x, y), c)
    a = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 8.5) ** 2) ** 0.5
            if d < 6.8: a.putpixel((x, y), (200, 225, 235, 120))
            if 6.0 <= d < 7.2: a.putpixel((x, y), (230, 240, 245, 230))
            if d < 4.2 and (x * 7 + y * 3) % 5 != 0: a.putpixel((x, y), (150 + (x * 13 % 40), 30, 40, 255))
            if d < 2.0: a.putpixel((x, y), (200, 60, 60, 255))
    px(a, [(5, 6), (9, 10), (6, 9)], (90, 15, 25, 255)); px(a, [(4, 4), (5, 3)], (255, 255, 255, 220))
    a.save(f"{RES}/textures/item/infected_tissue.png")
    r = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(2, 15):
        for x in range(3, 13): r.putpixel((x, y), (120, 84, 50, 255))
    for y in range(3, 14):
        for x in range(4, 12): r.putpixel((x, y), (236, 232, 220, 255))
    for x in range(6, 10): r.putpixel((x, 1), (150, 155, 160, 255)); r.putpixel((x, 2), (190, 195, 200, 255))
    for y in (5, 7, 9, 11):
        for x in range(5, 11 if y != 11 else 8): r.putpixel((x, y), (90, 94, 100, 255))
    px(r, [(9, 9), (10, 10), (9, 11), (10, 11), (8, 10)], (200, 40, 40, 255))
    r.save(f"{RES}/textures/item/infected_report.png")

def check_ids():
    """다른 블록 · 아이템과 이름이 겹치면 멈춤 (12/8 원심분리기 장식 소품과 겹쳐 게임이 안 켜진 일)"""
    import re, glob
    taken = set()
    for f in glob.glob("/home/claude/encroach/src/main/java/**/*.java", recursive=True):
        if "/compat/create/machine/" in f: continue
        taken |= set(re.findall(r'(?:reg|register|registerBlock|registerItem|prop)\(\s*"([a-z0-9_]+)"', open(f, encoding="utf-8").read()))
    dup = [n for n in M if n in taken]
    if dup: raise SystemExit(f"이름 겹침: {dup}")

if __name__ == "__main__":
    check_ids()
    built, parts = {}, {}
    for n, fn in M.items():
        b = fn(False); b.save(n); built[n] = b
        b2 = fn(True); b2.save(n + "_on"); built[n + "_on"] = b2
    for n, fn in P.items():
        b = fn(); b.save(n); parts[n] = b
    for n, pn in HAS_PARTIAL.items():                                                   # 아이템 모양 = 블록 + 움직이는 부품
        bb, pp = built[n], parts[pn]
        j = {"parent": "minecraft:block/block", "textures": {"t": f"encroach:block/machine/{n}", "p": f"encroach:block/machine/{pn}",
             "particle": bb.particle or f"encroach:block/machine/{n}", **bb.ext, **pp.ext}, "elements": []}
        for e in bb.els: j["elements"].append(e)
        for e in pp.els:
            e2 = json.loads(json.dumps(e))
            for fd in e2["faces"].values():
                if fd["texture"] == "#t": fd["texture"] = "#p"
            j["elements"].append(e2)
        if bb.translucent: j["render_type"] = "minecraft:translucent"
        elif bb.cutout: j["render_type"] = "minecraft:cutout"
        wjson(f"{RES}/models/block/machine/{n}_item.json", j)
    blockstates(); lang(); data()
    # 미리보기
    from PIL import Image as I, ImageDraw as D, ImageFont as F
    font = F.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 20, index=1)
    names = list(M); cw, ch, cols = 260, 270, 6
    sheet = I.new("RGB", (cols * cw + 20, ((len(names) + cols - 1) // cols) * ch + 20), (48, 52, 58))
    d = D.Draw(sheet)
    CATC = {"s": (78, 138, 58), "d": (168, 56, 46), "p": (192, 134, 42), "r": (46, 142, 138)}
    CATC["e"] = (42, 90, 184)
    cat = {n: "e" for n in ELEC}
    cat.update({n: ("s" if n in ("meat_grinder", "dough_mixer", "noodle_maker", "ice_maker") else "p") for n in ("meat_grinder", "dough_mixer", "noodle_maker", "ice_maker", "compost_press")})
    cat.update({"refrigerator": "s", "canning_machine": "s", "sentry_turret": "d", "searchlight": "d", "infected_radar": "d", "scrap_recycler": "p", "biofuel_refinery": "p", "tissue_analyzer": "r"})
    for i, n in enumerate(names):
        x0, y0 = 10 + (i % cols) * cw, 10 + (i // cols) * ch
        d.rectangle([x0, y0, x0 + cw - 10, y0 + ch - 10], fill=(66, 72, 80))
        d.rectangle([x0, y0, x0 + cw - 10, y0 + 5], fill=CATC[cat[n]])
        b = built[n + "_on"]
        ms = [({"elements": b.els, "textures": b.ext}, b.T.img(), (0, 0, 0))]
        if n in HAS_PARTIAL:
            pb = parts[HAS_PARTIAL[n]]; ms.append(({"elements": pb.els, "textures": pb.ext}, pb.T.img(), (0, 0, 0)))
        big = n in ("refrigerator", "biofuel_refinery")
        img = render([(m, t, (0, -8, 0) if n == "biofuel_refinery" else (-8, -8, 0) if n == "refrigerator" else o) for (m, t, o) in ms], S=4 if n == "biofuel_refinery" else 5 if big else 9, W=56 if big else 26, H=52 if big else 26)
        sheet.paste(img, (x0 + (cw - 10 - img.width) // 2, y0 + 6), img)
        d.text((x0 + 8, y0 + ch - 40), KO[n], font=font, fill=(255, 255, 255))
    sheet.save("/tmp/machine_blocks.png")
    print(len(built), "models", len(parts), "partials")

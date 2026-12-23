"""캐러밴 캠프 오브젝트 6종 (12/10 · 캐러밴 상인 프롬프트 v2 §7) — 고철 아포칼립스풍, 녹 · 테이프 · 얼룩, 채도 낮게.
모델은 북쪽(-z)이 앞(손님 쪽), 블록 상태 y 회전으로 돌림. 큰 오브젝트는 한 블록 모델이 이웃 칸까지 뻗음(마크 한계 -16~32 안).
 caravan_cart          개조 손수레 (가운데 칸 기준 좌우로 2칸 가까이) — 죽은 상인의 남은 재고 상자
 caravan_awning        골함석 차양 (땅 위 한 칸에 놓음 · 3칸 폭 × 2칸 깊이, 지붕 앞 2.75칸 · 뒤 2칸)
 caravan_display_crate 진열대 2종 (a 통조림 · 물병 / b 붕대 · 약병 · 필터 통) — 군용 탄약 상자 모양(표시 없음) + 나무 팔레트
 caravan_lantern_pole  깡통 작업등 (1×2칸) — lit 상태에서 구멍 · 안쪽이 빛남
 caravan_campfire      드럼통 불 (구멍 · 불꽃 빛남, 철망 위 찌그러진 냄비)
 caravan_banner        경보 간판 (땅 위 한 칸 높이에 놓는 블록, 모델이 땅까지 내려옴 = 3칸 높이) — 주황 스프레이 ⇄ + 깡통 줄
실제 상표 · 기관 · 군 표식 없음 (⇄ 스프레이만)."""
import sys, os, json, math
sys.path.insert(0, "/home/claude/encroach/tools/electric")
from blockmodel import BM, RES, render
from models_v2 import mat, then, only, bolts, hn, mul
from cosframe import C, dk, lt
from PIL import Image, ImageDraw, ImageFont

RUST, RUST_D = C("8a4a2a"), C("6a3420")
STEEL, STEEL_D = C("74726c"), C("55534e")
TAPE = C("9a9a94")
RUBBER, RUBBER_L = C("222222"), C("3a3a3a")
TARP = C("4a5868")
ROPE = C("9a8a62")
WOOD, WOOD_D = C("7a5a3a"), C("5a4028")
OLIVE = C("4e5a3a")
SPRAY = C("d8782a")
CONC = C("8a8884")
STAIN = C("5a1a18")

# ───────────────────────────────────────────── 재질
def rusty(c, amt=0.18, seed=1, noise=0.06):
    def p(f, k):
        mat(c, noise, vgrad=0.1, grime=0.08, seed=seed)(f, k)
        for y in range(f.h):
            for x in range(f.w):
                v = hn(f.x + x, f.y + y, seed + 3)
                if v > 1 - amt * 2: f.px(x, y, RUST if v < 1 - amt else RUST_D)
    return p
def corrugated(c, amt=0.2, seed=2, vertical=True):
    def p(f, k):
        rusty(c, amt, seed)(f, k)
        if k in ("up", "down") and not vertical: return
        n = f.w if vertical else f.h
        for i in range(n):
            if i % 3 == 0:
                if vertical: f.col(i, dk(c, 0.22))
                else: f.row(i, dk(c, 0.22))
            elif i % 3 == 1:
                for j in range(f.h if vertical else f.w):
                    if hn(i, j, seed) > 0.2: (f.px(i, j, lt(c, 0.08)) if vertical else f.px(j, i, lt(c, 0.08)))
    return p
def rivets(c=C("a8a6a0"), step=6):
    def p(f, k):
        if f.w < 4 or f.h < 3: return
        for x in range(1, f.w - 1, step): f.px(x, 1, c); f.px(x, f.h - 2, c)
    return p
def planks(c=WOOD, step=4, seed=4):
    def p(f, k):
        mat(c, 0.07, vgrad=0.06, grime=0.06, seed=seed)(f, k)
        for y in range(0, f.h, step): f.row(y, dk(c, 0.3))
        for y in range(2, f.h, step):
            for x in range((y * 5) % 9, f.w, 11): f.px(x, y, dk(c, 0.18))
    return p
def planks_x(c=WOOD, step=4, seed=4):
    def p(f, k):
        mat(c, 0.07, vgrad=0.06, grime=0.06, seed=seed)(f, k)
        for x in range(0, f.w, step): f.col(x, dk(c, 0.3))
    return p
def tarp(c=TARP, seed=5):
    def p(f, k):
        mat(c, 0.05, vgrad=0.14, grime=0.1, seed=seed)(f, k)
        for x in range(0, f.w):
            if (x * 7 + seed) % 9 == 0: f.col(x, dk(c, 0.16))                       # 주름
        for y in range(f.h):
            for x in range(f.w):
                if hn(f.x + x, f.y + y, seed + 9) > 0.86: f.px(x, y, dk(c, 0.3))       # 얼룩
    return p
def rubber(f, k):
    f.fill(RUBBER)
    for y in range(f.h):
        for x in range(f.w):
            if k in ("north", "south", "up", "down") and (x + y) % 3 == 0: f.px(x, y, RUBBER_L)
            elif k in ("east", "west") and y % 2 == 0 and x % 2 == 0: f.px(x, y, RUBBER_L)
def tape(f, k):
    mat(TAPE, 0.05, vgrad=0.04)(f, k)
    for x in range(0, f.w, 3): f.col(x, dk(TAPE, 0.12))
def rope(f, k):
    f.fill(ROPE)
    for y in range(f.h):
        for x in range(f.w):
            if (x + y) % 2 == 0: f.px(x, y, dk(ROPE, 0.2))
def flat(c, noise=0.04): return mat(c, noise, vgrad=0.08)
def arrows(color=SPRAY, faces=("north", "south")):
    """주황 스프레이 맞바꿈 화살표 ⇄ (거래 표시) — 면 크기에 맞춰"""
    def p(f, k):
        if k not in faces or f.w < 8 or f.h < 6: return
        s = max(1, min(f.w // 10, f.h // 7))
        W, H = 8 * s, 6 * s
        ox, oy = (f.w - W) // 2, (f.h - H) // 2
        art = ["..X.....", ".XXXXXX.", "..X.....", ".....X..", ".XXXXXX.", ".....X.."]
        if k in ("south", "east"): art = [r[::-1] for r in art]            # 뒤에서 보면 거꾸로 칠하지 않게(같은 모양)
        for j, row in enumerate(art):
            for i, ch in enumerate(row):
                if ch == "X":
                    for a in range(s):
                        for b2 in range(s):
                            if hn(i * s + a, j * s + b2, 77) < 0.75: f.px(ox + i * s + a, oy + j * s + b2, mul(color, 0.92 + 0.1 * hn(a, b2, 3)))
        for _ in range(3):                                                    # 흘러내린 자국
            x = ox + int((hn(k.__len__(), _, 5) + 1) * W / 2) % max(1, W)
            for y in range(oy + H, min(f.h, oy + H + 2 + _)): f.px(x, y, dk(color, 0.2))
    return p
def stains(n=6, seed=9):
    def p(f, k):
        for i in range(n):
            x = int((hn(i, seed, 1) + 1) / 2 * f.w); y = int((hn(i, seed, 2) + 1) / 2 * f.h)
            f.px(x, y, STAIN); f.px(min(f.w - 1, x + 1), y, dk(STAIN, 0.2))
    return p

# ───────────────────────────────────────────── 1) 개조 손수레
def cart():
    b = BM("caravan_cart", 256, folder="caravan")
    side = then(corrugated(C("6e6c66"), 0.24, 11), rivets(), only(("north",), arrows()), stains(4, 3))
    b.el((-5, 7, 2), (21, 8, 14), planks(WOOD, 3))                                           # 바닥
    b.el((-5, 8, 1.5), (21, 15, 2.5), side)                                                  # 긴 옆판 (앞)
    b.el((-5, 8, 13.5), (21, 15, 14.5), then(corrugated(C("6a6862"), 0.28, 12), rivets()))  # 긴 옆판 (뒤)
    b.el((-5.5, 8, 2), (-4.5, 14, 14), then(corrugated(C("727068"), 0.3, 13), rivets()))    # 끝판
    b.el((20.5, 8, 2), (21.5, 14, 14), then(corrugated(C("6c6a64"), 0.22, 14), rivets()))
    for z0 in (1.2, 13.4):                                                                   # 위 테두리 앵글
        b.el((-5.6, 15, z0), (21.6, 15.6, z0 + 1.4), rusty(STEEL_D, 0.3, 15))
    b.el((7, 4.4, -0.5), (9, 5.6, 16.5), rusty(STEEL_D, 0.2, 16))                            # 굴대
    b.el((6, 5.6, 2.5), (10, 7, 13.5), rusty(STEEL_D, 0.2, 17))                              # 굴대 받침
    for z0, z1 in ((-1.6, 1.2), (14.8, 17.6)):                                               # 타이어 바퀴 2개 (팔각 + 가운데 휠)
        b.el((3.5, 1.5, z0), (12.5, 8.5, z1), rubber)
        b.el((5.5, 0, z0 + 0.1), (10.5, 10, z1 - 0.1), rubber)
        b.el((3, 3.5, z0 + 0.1), (13, 6.5, z1 - 0.1), rubber)
        hz = (z0 - 0.3, z0 + 0.6) if z0 < 0 else (z1 - 0.6, z1 + 0.3)
        b.el((5.8, 2.8, hz[0]), (10.2, 7.2, hz[1]), then(rusty(C("8a8c90"), 0.25, 18), bolts(C("c8ccd0"), 1)))
        b.el((7.2, 4.2, hz[0] - 0.3 if z0 < 0 else hz[0]), (8.8, 5.8, hz[1] if z0 < 0 else hz[1] + 0.3), flat(C("3a3a3c")))
    for z0 in (3, 12):                                                                       # 손잡이 쇠파이프 · 받침 다리
        b.el((21.5, 13, z0), (31.5, 14, z0 + 1), rusty(C("5a5c60"), 0.3, 19))
        b.el((27, 0, z0 + 0.1), (28, 13, z0 + 0.9), rusty(C("5a5c60"), 0.3, 20))
        b.el((26.6, 0, z0 - 0.4), (28.4, 0.6, z0 + 1.4), flat(C("3a3a3c")))
    b.el((30.5, 12.8, 3), (31.6, 14.2, 13), tape)                                            # 테이프 감은 손잡이
    b.el((-3, 15, 3), (16, 21.5, 13), tarp(TARP, 21))                                        # 방수포 덮은 짐
    b.el((-2, 21.5, 4), (15, 23, 12), tarp(lt(TARP, 0.06), 22))
    for x in (1, 7.5, 13):                                                                   # 묶은 밧줄
        b.el((x, 14.8, 2.8), (x + 0.8, 23.3, 13.2), rope, faces=("north", "south", "up", "east", "west"))
    b.el((16, 15, 4), (20.5, 20, 10), then(planks(WOOD_D, 3, 23), stains(3, 5)))          # 비죽 나온 나무 상자
    b.el((15.8, 19.6, 3.8), (20.7, 20.3, 10.2), flat(dk(WOOD_D, 0.2)))
    jer = then(rusty(OLIVE, 0.16, 24), only(("west", "east", "north", "south"), lambda f, k: f.row(f.h // 2, dk(OLIVE, 0.3))))
    b.el((-8.5, 7.5, 4), (-5.5, 15, 10), jer)                                                # 끝에 매단 기름통
    b.el((-7.6, 15, 5), (-6.4, 16.2, 6.2), flat(C("2a2a2a")))
    b.el((-8.6, 12, 3.8), (-5.4, 12.8, 10.2), rope)                                          # 기름통 묶은 끈
    return b

# ───────────────────────────────────────────── 2) 골함석 차양 (3칸 폭)
class Clamp:
    """모델 한계(-16~32) 안으로 자름 — 3칸 폭 차양 가장자리"""
    def __init__(s, b): s.b = b
    def el(s, f, t, *a, **k):
        cl = lambda v: max(-16, min(32, v))
        return s.b.el(tuple(cl(v) for v in f), tuple(cl(v) for v in t), *a, **k)
def awning():
    """땅 위 한 칸에 놓는 블록 (모델 y -16 = 땅) — 지붕 앞 2.75칸 · 뒤 2칸 높이라 사람(2칸)이 아래 섬 (12/10 — 처음엔 앞 1.8칸이라 상인 머리가 지붕을 뚫었음)"""
    b0 = BM("caravan_awning", 256, folder="caravan"); b0.cutout = True; b = Clamp(b0)
    pipe = lambda s: rusty(C("5e5a54"), 0.35, s)
    for x0, s in ((-15, 31), (29.5, 32)):                                                    # 앞 기둥 (높음) · 뒤 기둥 (낮음)
        b.el((x0, -16, 0.5), (x0 + 1.5, 28, 2), pipe(s))
        b.el((x0, -16, 29.5), (x0 + 1.5, 16, 31), pipe(s + 2))
        b.el((x0 - 1.5, -16, -1), (x0 + 3, -13.5, 3.5), mat(C("8a7a58"), 0.08, vgrad=0.2, grime=0.2, seed=s))   # 모래주머니
        b.el((x0 - 1, -13.5, -0.5), (x0 + 2.5, -12, 3), mat(C("9a8a68"), 0.08, vgrad=0.2, grime=0.2, seed=s + 5))
        b.el((x0 - 1, -16, 28.5), (x0 + 2.5, -13.8, 32), mat(C("8a7a58"), 0.08, vgrad=0.2, grime=0.2, seed=s + 7))
    b.el((-15, 26.5, 0.6), (31, 28, 1.9), pipe(35))                                          # 앞 가로대
    b.el((-15, 14.5, 29.6), (31, 16, 30.9), pipe(36))                                        # 뒤 가로대
    for x0 in (-15, 29.5):                                                                   # 옆 가로대 (비스듬)
        b.el((x0 + 0.2, 27, 0.6), (x0 + 1.3, 28, 30.4), pipe(37), rot=((x0, 27.5, 1), "x", 22.5))
    sheets = [((-16.4, 0), corrugated(C("6e6a62"), 0.3, 41)), ((-0.6, 15.4), None), ((15, 32), corrugated(C("7a7670"), 0.22, 43))]
    for (x0, x1), paint in sheets:
        if paint is None:
            def torn(f, k):
                tarp(C("4a5868"), 42)(f, k)
                for x in range(f.w):                                                     # 앞 끝이 해져 들쭉날쭉 (투명)
                    for y in range(int(1 + 2 * (hn(x, 1, 42) + 1))):
                        if k == "up": f.px(x, y, (0, 0, 0, 0))
                        elif k == "down": f.px(x, f.h - 1 - y, (0, 0, 0, 0))
            paint = torn
        b.el((x0, 28, 0.2), (x1, 28.5, 31.6), paint, rot=((8, 28, 1), "x", 22.5))
    b.el((-16.4, 28.5, 10), (0, 28.8, 13), rope, rot=((8, 28, 1), "x", 22.5), faces=("up", "north", "south"))   # 지붕 누름 밧줄
    b.el((15, 28.5, 18), (32, 28.8, 21), rope, rot=((8, 28, 1), "x", 22.5), faces=("up", "north", "south"))
    def tatter(i):
        def p(f, k):
            tarp(C("5a6472") if i % 2 else C("6a6458"), 50 + i)(f, k)
            for y in range(f.h):
                if hn(i, y, 51) > 0.4 and y > f.h // 2: f.px(f.w - 1, y, (0, 0, 0, 0))
        return p
    for i, x in enumerate((-13, -8.5, -2, 6.5, 14, 19.5, 25)):                               # 앞에 늘어진 천 조각
        h = 3 + (i * 37 % 4)
        b.el((x, 26.5 - h, 0.4), (x + 2.2 + (i % 2), 26.5, 0.5), tatter(i), faces=("north", "south"))
    b.el((3.5, 19.5, 0.2), (12.5, 26, 0.7), then(corrugated(C("7a7a76"), 0.25, 60), arrows()))   # 앞 가운데 간판 (⇄)
    for x in (4.5, 11):
        b.el((x, 26, 0.35), (x + 0.5, 27, 0.55), flat(C("2a2a2a")), faces=("north", "south"))   # 철사
    return b0

# ───────────────────────────────────────────── 3) 진열대 (탄약 상자 모양 + 팔레트)
def display(kind):
    b = BM(f"caravan_display_crate_{kind}", 128, folder="caravan")
    for z in (1, 7, 13):                                                                     # 팔레트 아래 받침
        b.el((0.5, 0, z), (15.5, 1, z + 2), planks_x(C("8a6a48"), 5, 30 + z))
    for x in (0.5, 7, 13.5):
        b.el((x, 1, 1), (x + 2, 3, 15), planks(C("7e6040"), 4, 31))
    b.el((0.3, 3, 0.8), (15.7, 4, 15.2), planks_x(C("8e6e4a"), 3, 32))                       # 팔레트 위판
    box = C("4e5a3a")
    wall = lambda s: then(rusty(box, 0.05, s, 0.05), lambda f, k: [f.px(x, f.h - 1, dk(box, 0.3)) for x in range(f.w)])
    b.el((1.5, 4, 3), (14.5, 11, 4), then(wall(33), only(("north",), lambda f, k: (f.rect(f.w // 2 - 1, 0, 2, 2, C("8a8c90")), f.row(f.h - 2, dk(box, 0.25))))))   # 앞벽 + 걸쇠
    b.el((1.5, 4, 12), (14.5, 11, 13), wall(34))
    b.el((1.5, 4, 4), (2.5, 11, 12), wall(35)); b.el((13.5, 4, 4), (14.5, 11, 12), wall(36))
    b.el((2.5, 4, 4), (13.5, 8, 12), then(flat(dk(box, 0.45)), only(("up",), lambda f, k: [f.px(x, y, C("6a5a40")) for y in range(f.h) for x in range(f.w) if hn(x, y, 38) > 0.5])), faces=("up",))   # 안: 짚을 깐 바닥(높게 — 물건이 보이게)
    for x0 in (0.6, 14.5):                                                                   # 옆 손잡이
        b.el((x0, 8, 6.5), (x0 + 0.9, 8.8, 9.5), flat(C("2a2a2a")))
    b.el((1.5, 11, 12.2), (14.5, 11.8, 21.2), then(rusty(box, 0.05, 37, 0.05), only(("up",), lambda f, k: [f.row(y, dk(box, 0.2)) for y in (2, f.h - 3)])),
         rot=((8, 11, 12.6), "x", 45))                                                       # 열린 뚜껑 (뒤로 젖힘)
    if kind == "a":                                                                          # 통조림 · 물병 · 전투식량
        cans = [(3, 8, 5, C("b84a32")), (5.3, 8, 5, C("c8c8c0")), (7.6, 8, 5, C("4a6a8a")), (3, 8, 7.5, C("c8a040")), (5.3, 8, 7.5, C("b84a32")),
                (3, 10.4, 5.2, C("c8c8c0")), (5.3, 10.4, 5.4, C("4a6a8a")), (3.2, 8, 10, C("c8a040"))]
        for x, y, z, c in cans:
            b.el((x, y, z), (x + 2, y + 2.4, z + 2), then(flat(c, 0.05), only(("north", "south", "east", "west"), lambda f, k, c=c: (f.row(0, C("9a9a96")), f.row(f.h - 1, C("9a9a96"))))))
        for x in (9, 11.2):
            b.el((x, 8, 5), (x + 1.8, 13, 6.8), flat(C("8ab4c8"), 0.03))                     # 물병
            b.el((x + 0.4, 13, 5.4), (x + 1.4, 13.8, 6.4), flat(C("3a6aa8")))
        b.el((8.5, 8, 8), (13, 9.6, 11.5), then(flat(C("a8946a"), 0.05), only(("up",), lambda f, k: f.rect(1, 1, f.w - 2, 1, dk(C("a8946a"), 0.25)))))   # 전투식량 봉지
        b.el((9, 9.6, 8.5), (12.5, 10.8, 11), flat(C("968458"), 0.05))
    else:                                                                                    # 붕대 · 약병 · 필터 통
        for x, z in ((3, 5), (5.4, 5), (3, 7.4)):
            b.el((x, 8, z), (x + 2.2, 10.2, z + 2.2), then(flat(C("e2ded2"), 0.04), only(("up", "down"), lambda f, k: f.px(f.w // 2, f.h // 2, C("b8b2a2")))))
        for x, z in ((8, 5), (9.6, 5), (8, 6.6), (11.2, 5)):
            b.el((x, 8, z), (x + 1.3, 10.6, z + 1.3), flat(C("c87a2a"), 0.05))                  # 약병
            b.el((x - 0.1, 10.6, z - 0.1), (x + 1.4, 11.2, z + 1.4), flat(C("e8e6dc")))
        for x, z in ((8.5, 8.6), (11, 8.6)):
            b.el((x, 8, z), (x + 2, 10.4, z + 2), then(flat(C("4a5a3a"), 0.05), only(("north", "south", "east", "west"), lambda f, k: f.row(1, C("5c6c4a")))))   # 필터 통
        b.el((3, 8, 9.8), (7.5, 10.5, 11.8), then(flat(C("e8e6dc"), 0.03), only(("north", "up", "south"), lambda f, k: f.rect(0, 1, f.w, 1, C("b83a32")))))   # 흰 상자 (빨간 줄)
    b.el((6, 11, 2.4), (10.5, 14, 2.8), then(flat(C("b49a6a"), 0.05), only(("north",), lambda f, k: [f.rect(1, y, f.w - 2 - (y % 2), 1, C("3a3028")) for y in (1,)])),
         faces=("north", "south", "east", "west", "up"))                                     # 값 적은 판지 (글씨 대신 긁은 선)
    b.el((8, 9, 2.5), (8.4, 11, 2.7), flat(WOOD_D))
    return b

# ───────────────────────────────────────────── 4) 깡통 작업등
def lantern(lit):
    b = BM("caravan_lantern_pole" + ("_lit" if lit else ""), 128, folder="caravan")
    conc = then(mat(CONC, 0.08, vgrad=0.1, grime=0.15, seed=70), only(("north", "south"), lambda f, k: (f.rect(1, 1, 2, f.h - 2, dk(CONC, 0.45)), f.rect(f.w - 3, 1, 2, f.h - 2, dk(CONC, 0.45)))))
    b.el((4.5, 0, 4.5), (11.5, 5, 11.5), conc)                                               # 시멘트 블록
    b.el((7.5, 5, 7.5), (8.5, 30, 8.5), rusty(C("6a4a36"), 0.4, 71))                          # 철근 막대
    b.el((8.5, 28, 7.6), (13.4, 29, 8.4), rusty(C("6a4a36"), 0.4, 72))                        # 팔
    b.el((12.2, 24, 7.8), (12.6, 28, 8.2), flat(C("2a2a2a")))                                  # 철사 고리
    b.el((7.2, 20, 7.2), (8.8, 23, 8.8), tarp(C("8a2a24"), 73))                                # 빨간 헝겊
    b.el((8.8, 19.5, 7.9), (11, 22.5, 8.1), tarp(C("8a2a24"), 74), faces=("north", "south"))
    hole = C("ffb040") if lit else C("1a1a1a")
    def can(f, k):
        rusty(C("8a8a84"), 0.22, 75)(f, k)
        if k in ("north", "south", "east", "west"):
            for y in range(1, f.h - 1, 2):
                for x in range((y // 2) % 2, f.w, 2): f.px(x, y, hole)
    b.el((10, 17, 6), (14.4, 24, 10.4), can, glow=lit)
    b.el((9.8, 24, 5.8), (14.6, 24.6, 10.6), rusty(C("7a7a74"), 0.3, 76))                      # 뚜껑
    b.el((9.8, 16.6, 5.8), (14.6, 17, 10.6), rusty(C("6a6a64"), 0.3, 77))
    if lit: b.el((10.6, 18, 6.6), (13.8, 23, 9.8), flat(C("ffd070")), glow=True, faces=("up",))
    b.el((11.9, 24.6, 8.0), (12.5, 26, 8.4), flat(C("2a2a2a")))                                # 손잡이 철사
    return b

# ───────────────────────────────────────────── 5) 드럼통 불
def drumfire():
    b = BM("caravan_campfire", 256, folder="caravan"); b.cutout = True
    drum = C("5a4a3a")
    def body(f, k):
        rusty(drum, 0.32, 80)(f, k)
        if k in ("north", "south", "east", "west"):
            for (x, y) in ((2, 9), (5, 10), (8, 9), (3, 6), (7, 6)):                        # 뚫은 구멍 (불빛)
                if x < f.w and y < f.h: f.rect(x, y, 2, 1, C("ff8a2a"))
    b.el((3, 0, 3), (13, 14, 13), body)
    hole_glow = lambda f, k: None
    for y0 in (3.5, 9):                                                                      # 테 두 줄
        b.el((2.7, y0, 2.7), (13.3, y0 + 0.8, 13.3), rusty(dk(drum, 0.15), 0.4, 81), faces=("north", "south", "east", "west"))
    for (x, y, z, w) in ((3, 2, 2.95, 1), (3, 5, 2.95, 1)):                                  # 앞면 구멍 빛 (밤에 보이게, 얇은 판)
        pass
    b.el((3.4, 4.5, 2.9), (12.6, 6.5, 3.0), lambda f, k: [f.rect(x, 0, 2, 1, C("ff9a3a")) for x in range(1, f.w - 1, 3)], glow=True, faces=("north",))
    b.el((3.4, 4.5, 13.0), (12.6, 6.5, 13.1), lambda f, k: [f.rect(x, 0, 2, 1, C("ff9a3a")) for x in range(1, f.w - 1, 3)], glow=True, faces=("south",))
    b.el((3.5, 12.6, 3.5), (12.5, 12.8, 12.5), lambda f, k: [f.px(x, y, C("ff7a2a") if hn(x, y, 82) > 0.1 else C("3a2a20")) for y in range(f.h) for x in range(f.w)], glow=True, faces=("up",))   # 불씨
    def flame(f, k):
        for y in range(f.h):
            for x in range(f.w):
                cx = abs(x - f.w / 2 + 0.5) / (f.w / 2)
                top = 1 - y / f.h
                if cx < 0.95 - top * 0.8 + hn(x, y, 83) * 0.15:
                    c = C("fff0a0") if cx < 0.25 and top < 0.6 else C("ffb040") if cx < 0.55 else C("e8582a")
                    f.px(x, y, c)
    b.el((3.6, 12.8, 8), (10.6, 21, 8), flame, faces=("north", "south"), glow=True, shade=False)    # 불꽃 (십자 평면)
    b.el((6, 12.8, 3.8), (6, 21, 11.8), flame, faces=("east", "west"), glow=True, shade=False)
    for z in (5, 8, 11):                                                                     # 철망 (철근 3개)
        b.el((2.4, 14, z), (13.6, 14.5, z + 0.5), rusty(C("4a4a4a"), 0.4, 84))
    def pot(f, k):
        mat(C("3a3a3e"), 0.06, vgrad=0.15, grime=0.2, seed=85)(f, k)
        if k == "north": f.rect(2, 1, 2, 1, dk(C("3a3a3e"), 0.4)); f.px(5, 2, lt(C("3a3a3e"), 0.2))   # 찌그러짐
    b.el((7.5, 14.5, 6), (12, 17.8, 10.5), pot)
    b.el((7.3, 17.8, 5.8), (12.2, 18.3, 10.7), mat(C("4a4a50"), 0.05))
    b.el((9.3, 18.3, 7.8), (10.3, 18.9, 8.8), flat(C("2a2a2a")))
    b.el((12, 16, 7.9), (13, 16.6, 8.6), flat(C("2a2a2a")))
    return b

# ───────────────────────────────────────────── 6) 경보 간판 (땅 위 한 칸에 놓음: 모델 y -16 = 땅)
def banner():
    b = BM("caravan_banner", 256, folder="caravan"); b.cutout = True
    def tire(f, k):
        rubber(f, k)
        if k == "up":
            cx, cy = f.w / 2, f.h / 2
            for y in range(f.h):
                for x in range(f.w):
                    if (x - cx + .5) ** 2 + (y - cy + .5) ** 2 < (f.w * 0.32) ** 2: f.px(x, y, mul(CONC, 0.8 + 0.25 * hn(x, y, 90)))   # 안에 채운 잡석
    b.el((2, -16, 2), (14, -12, 14), tire)
    b.el((3.5, -12, 3.5), (12.5, -11, 12.5), mat(CONC, 0.12, grime=0.3, seed=91))
    b.el((7.5, -11, 7.5), (8.5, 31, 8.5), rusty(C("6a4a36"), 0.4, 92))                       # 철근 막대
    sign = then(corrugated(C("7c7a74"), 0.28, 93), arrows(SPRAY, ("north", "south")), stains(5, 7))
    b.el((-6, 8, 8.6), (22, 24, 9.2), sign)                                                  # 골함석 간판 (막대 뒤에 묶음)
    for x, y in ((-5, 22.5), (20.6, 22.5), (-5, 9), (20.6, 9)):                             # 철사 묶음
        b.el((x, y, 8.4), (x + 0.6, y + 0.8, 9.4), flat(C("2a2a2a")))
    b.el((-5, 7.4, 8.8), (21, 7.8, 9.0), flat(C("3a3028")))                                  # 깡통 줄
    for i, x in enumerate((-4, 0.5, 5, 10.5, 15, 19)):                                       # 매단 깡통 6개
        l = 1.5 + (i * 7 % 3) * 0.7
        b.el((x + 0.8, 7.4 - l, 8.8), (x + 1.0, 7.4, 9.0), flat(C("2a2a2a")))
        b.el((x, 7.4 - l - 2.6, 8.0), (x + 1.8, 7.4 - l, 9.8), then(rusty(C("8a8a84"), 0.3, 94 + i), only(("north", "south", "east", "west"), lambda f, k: f.row(0, C("9a9a96")))))
    b.el((8.5, 26, 8.4), (13, 30.5, 8.6), tarp(C("8a2a24"), 99), faces=("north", "south"))   # 꼭대기 빨간 헝겊
    return b

def wjson(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w", encoding="utf-8"), indent=2)

Y = {"north": 0, "east": 90, "south": 180, "west": 270}
def facing_states(model, extra=None):
    v = {}
    for f, y in Y.items():
        if extra:
            for key, m in extra.items():
                d = {"model": m}
                if y: d["y"] = y
                v[f"facing={f},{key}"] = d
        else:
            d = {"model": model}
            if y: d["y"] = y
            v[f"facing={f}"] = d
    return {"variants": v}

if __name__ == "__main__":
    built = {}
    for b in (cart(), awning(), display("a"), display("b"), lantern(False), lantern(True), drumfire(), banner()):
        b.save(); built[b.name] = b
    M = lambda n: f"encroach:block/caravan/{n}"
    import glob as _g                                                                        # 이름 겹침 막기
    _src = "".join(open(f, encoding="utf-8").read() for f in _g.glob("/home/claude/encroach/src/main/java/**/*.java", recursive=True) if "/caravan/" not in f.replace("\\", "/"))
    for n in ("caravan_cart", "caravan_awning", "caravan_display_crate", "caravan_lantern_pole", "caravan_campfire", "caravan_banner"):
        if f'"{n}"' in _src: raise SystemExit("이미 쓰는 블록 이름: " + n)
    wjson(f"{RES}/blockstates/caravan_cart.json", facing_states(M("caravan_cart")))
    wjson(f"{RES}/blockstates/caravan_awning.json", facing_states(M("caravan_awning")))
    wjson(f"{RES}/blockstates/caravan_display_crate.json", facing_states(None, {"stock=0": M("caravan_display_crate_a"), "stock=1": M("caravan_display_crate_b")}))
    wjson(f"{RES}/blockstates/caravan_lantern_pole.json", facing_states(None, {"lit=false": M("caravan_lantern_pole"), "lit=true": M("caravan_lantern_pole_lit")}))
    wjson(f"{RES}/blockstates/caravan_campfire.json", facing_states(M("caravan_campfire")))
    wjson(f"{RES}/blockstates/caravan_banner.json", facing_states(M("caravan_banner")))
    # 미리보기
    font = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 22, index=1)
    cells = [("개조 손수레 (짐수레)", "caravan_cart", (0, 0, 0), 5, 60, 50), ("골함석 차양", "caravan_awning", (0, 16, 0), 4, 74, 70),
             ("진열대 A (통조림 · 물병)", "caravan_display_crate_a", (0, 0, 0), 9, 30, 30), ("진열대 B (붕대 · 약병 · 필터)", "caravan_display_crate_b", (0, 0, 0), 9, 30, 30),
             ("깡통 작업등 (꺼짐)", "caravan_lantern_pole", (0, 0, 0), 7, 34, 46), ("깡통 작업등 (켜짐)", "caravan_lantern_pole_lit", (0, 0, 0), 7, 34, 46),
             ("드럼통 불", "caravan_campfire", (0, 0, 0), 9, 30, 32), ("경보 간판", "caravan_banner", (0, 16, 0), 5, 50, 66)]
    cw, ch = 380, 380
    sheet = Image.new("RGB", (cw * 4 + 20, ch * 2 + 70), (48, 52, 58)); d = ImageDraw.Draw(sheet)
    d.text((14, 12), "캐러밴 캠프 오브젝트 6종 (진열대 2종 · 작업등 켜짐/꺼짐)", font=font, fill=(255, 230, 150))
    for i, (lab, n, off, S, W, H) in enumerate(cells):
        x0, y0 = 10 + (i % 4) * cw, 50 + (i // 4) * ch
        d.rectangle([x0, y0, x0 + cw - 10, y0 + ch - 10], fill=(66, 72, 80))
        bb = built[n]; img = render([({"elements": bb.els, "textures": bb.ext}, bb.T.img(), off)], S=S, W=W, H=H)
        if img.width > cw - 20 or img.height > ch - 60:
            k = min((cw - 20) / img.width, (ch - 60) / img.height); img = img.resize((int(img.width * k), int(img.height * k)), Image.NEAREST)
        sheet.paste(img, (x0 + (cw - 10 - img.width) // 2, y0 + 4), img); d.text((x0 + 10, y0 + ch - 44), lab, font=font, fill=(255, 255, 255))
    os.makedirs("/home/claude/encroach/tools/caravan/out", exist_ok=True)
    sheet.save("/home/claude/encroach/tools/caravan/out/camp_models.png")
    print(len(built), "models")

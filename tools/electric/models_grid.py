"""잠식 전기 12/9 · 56 — 전력망 · 조명 · 장식 9종 모델 (models_v2 와 같은 재질 · 단자 규칙). 단자 자리는 Spec.java 와 같음.
 키 큰 기기(전신주 · 가로등)는 본체 모델이 아래 두 칸(y 0~32)을 그리고, 맨 윗칸은 *_top 모델(DevicePartBlock part=2)."""
import collections, math
from models_v2 import *

G = collections.OrderedDict()
def gmodel(fn): G[fn.__name__] = fn; return fn

CERAMIC = C("eeeae0")
def insulator(b, x, y, z, s=1.0):
    """하얀 사기 애자 (원반 3단)"""
    cer = mat(CERAMIC, 0.03, vgrad=0.2)
    for i, r in enumerate((1.3, 1.0, 1.3, 1.0, 1.1)):
        r *= s
        b.el((x - r, y + i * 0.8 * s, z - r), (x + r, y + (i + 1) * 0.8 * s, z + r), cer)
    return y + 5 * 0.8 * s

# ═════════════════════════════════════════════ 전력망
@gmodel
def transformer(on):
    b = BM("transformer_on" if on else "transformer", 128)
    tank = then(mat(C("7c868e"), 0.05, vgrad=0.18, grime=0.15), only(("north",), then(warn(4, 3), led(2, 1, on, C("ffb43a")))))
    rounded(b, 3, 1, 3, 13, 13, 13, tank, r=1.5)                                                       # 둥근 탱크
    b.el((2.5, 0, 2.5), (13.5, 1, 13.5), then(mat(C("4a5056")), bolts()))                            # 받침
    for z in (4, 6, 8, 10):                                                                            # 옆 냉각 핀
        for x0, x1 in ((1.2, 3), (13, 14.8)): b.el((x0, 2.5, z), (x1, 11.5, z + 0.8), mat(C("6a747c"), 0.04))
    b.el((3.5, 13, 3.5), (12.5, 13.8, 12.5), mat(C("8e989e"), 0.04))                                  # 뚜껑
    for x in (5, 11):
        top = insulator(b, x, 13.8, 8, 0.6)
        term(b, x, 16.6, 8, x == 5, "U", r=0.8)
    if on: b.el((5.9, 9.5, 2.9), (7.1, 10.3, 3.0), mat(C("ffb43a")), glow=True)
    return b

@gmodel
def battery_rack(on):
    b = BM("battery_rack", 128)
    frame = mat(C("3a3e44"), 0.05, vgrad=0.1)
    for (x, z) in ((1, 1.5), (14, 1.5), (1, 13.5), (14, 13.5)): b.el((x, 0, z), (x + 1, 15, z + 1), frame)
    for y in (0.2, 7.4, 14): b.el((1, y, 1.5), (15, y + 0.8, 14.5), frame)                         # 선반 3단
    cell = then(mat(C("2a2c30"), 0.04, vgrad=0.12), only(("north",), lambda f, k: (f.rect(0, 1, f.w, 2, C("3a8ae8")), f.rect(0, 1, f.w, 1, C("6ab0ff")))))
    for row, y in enumerate((1.0, 8.2)):
        for i in range(3):
            x = 2 + i * 4.1
            b.el((x, y, 3), (x + 3.6, y + 6, 13), cell)
            b.el((x + 0.6, y + 6, 5), (x + 1.4, y + 6.4, 6), mat(C("c8302a"), bevel=False)); b.el((x + 2.2, y + 6, 5), (x + 3.0, y + 6.4, 6), mat(C("2a64d0"), bevel=False))
    def gauge(f, k):
        f.fill(C("1a1c20"))
        for i in range(f.w - 2):
            f.px(1 + i, 1, C("3aff6a") if i < (f.w - 2) * 0.7 else C("244a2c")); f.px(1 + i, 2, C("2ad85a") if i < (f.w - 2) * 0.7 else C("1e3a24"))
    b.el((4, 15, 1.2), (12, 15.6, 2.4), {"all": mat(C("1a1c20")), "north": gauge, "up": gauge})
    term(b, -0.6, 8, 8, True, "W"); term(b, 16.6, 8, 8, False, "E")
    return b

@gmodel
def transfer_switch(on):
    b = BM("transfer_switch_on" if on else "transfer_switch", 128)
    def front(f, k):
        mat(C("8a9298"), 0.04, vgrad=0.12)(f, k)
        px_([(3, 2), (2, 3), (3, 3), (4, 3), (3, 4), (1, 3), (5, 3), (3, 1), (3, 5)], C("ffd84a"))(f, k)   # 해 그림 (주 전원)
        f.rect(f.w - 6, 2, 4, 3, C("3a3e44")); f.rect(f.w - 5, 3, 2, 1, C("3aff6a")); f.px(f.w - 2, 3, C("3a3e44"))   # 배터리 그림 (예비)
        f.px(3, f.h - 3, C("3aff6a") if not on else C("244a2c")); f.px(f.w - 4, f.h - 3, C("ffb43a") if on else C("4a3a20"))
    b.el((2, 0, 4), (14, 16, 14), {"all": then(mat(C("7a8288"), 0.04), bolts()), "north": front})
    b.el((3, 5, 3.2), (13, 11, 4), mat(C("2a2c30")))                                                  # 칼 스위치 받침
    blade = mat(C("d8b868"), 0.03)
    ang = -35 if on else 35
    b.el((7.4, 8, 1.5), (8.6, 12.5, 3.2), blade, rot=((8, 8, 3), "x", 22.5 if not on else -22.5))   # 칼날 (주 = 위 · 예비 = 아래)
    b.el((6.5, 11.5 if not on else 3.5, 0.8), (9.5, 12.8 if not on else 4.8, 2.0), mat(C("c8302a")))  # 빨간 손잡이
    term(b, 4, 12, 16.6, True); term(b, 12, 12, 16.6, True); term(b, 8, 4, 16.6, False)
    return b

@gmodel
def circuit_breaker(on):
    """벽 차단기 (뒤 = 벽 z 16) · on = 이어짐(레버 위, 초록) / off = 끊김(레버 아래, 빨강)"""
    b = BM("circuit_breaker_on" if on else "circuit_breaker", 64)
    box_ = then(mat(C("8e969c"), 0.04, vgrad=0.12), bolts(C("c8ccd0")))
    b.el((4, 1.5, 12), (12, 14.5, 16), box_)
    b.el((5, 3, 11.4), (11, 13, 12), mat(C("5a6066")))                                                 # 앞 뚜껑 홈
    b.el((7, 4, 10.6), (9, 12, 11.4), mat(C("2a2c30")))                                                # 레버 홈
    yl = 9.5 if on else 4.5
    b.el((6.5, yl, 9.0), (9.5, yl + 2, 11.4), mat(C("e8e8e0") if on else C("c8302a"), 0.03))          # 레버
    b.el((7.4, 12.6, 11.3), (8.6, 13.4, 11.5), mat(C("3aff6a") if on else C("244a2c")), glow=on)
    b.el((7.4, 2.6, 11.3), (8.6, 3.4, 11.5), mat(C("ff4a3a") if not on else C("4a2020")), glow=not on)
    b.el((5.5, 13, 11.4), (10.5, 14, 11.6), hazard_band(0, 1))
    term(b, 8, 1.4, 14, True, "D", r=0.8); term(b, 8, 14.6, 14, False, "U", r=0.8)
    return b

@gmodel
def pedal_generator(on):
    """페달 자전거 발전기 (12/10 · 69): 앉은 플레이어 크기에 맞춤 — 안장 윗면 13.2px · 손잡이 17px · 크랭크 중심 (8, 5, 7) r 2.6.
    크랭크 팔 · 페달은 블록 렌더러(ElecClient.pedals)가 돌려서 그림 → 모델엔 축 통만. 수치는 PedalSeat 상수와 같게."""
    b = BM("pedal_generator_on" if on else "pedal_generator", 128)
    frame = mat(C("2e3a52"), 0.04, vgrad=0.15)
    dark = mat(C("26282c"))
    # 바닥 다리 (앞 · 뒤 가로대) + 가운데 보
    b.el((2, 0, 1.4), (14, 1.2, 3.2), then(dark, bolts()))
    b.el((2, 0, 12.6), (14, 1.2, 14.4), then(dark, bolts()))
    for x in (2, 12.6): b.el((x, -0.01, 1.2), (x + 1.4, 0.4, 3.4), mat(RUBBER)); b.el((x, -0.01, 12.4), (x + 1.4, 0.4, 14.6), mat(RUBBER))
    b.el((7.3, 0.6, 3.2), (8.7, 2, 12.6), frame)
    # 안장 기둥 · 안장
    b.el((7.3, 2, 10.2), (8.7, 12.2, 11.6), frame)
    b.el((7.5, 9, 10.4), (8.5, 12.4, 11.4), mat(C("b8bec4")))                                         # 높이 조절 봉
    b.el((5.6, 12.2, 9.4), (10.4, 13.2, 12.6), mat(C("1e1e22"), 0.03))                                 # 안장 (넓은 뒤)
    b.el((6.6, 12.3, 7.8), (9.4, 13.0, 9.4), mat(C("1e1e22"), 0.03))                                   # 안장 코
    b.el((7.2, 11.6, 9.0), (8.8, 12.2, 12.0), mat(C("3a3e44")))
    # 앞 기둥 · 손잡이
    b.el((7.3, 2, 3.0), (8.7, 16.6, 4.4), frame)
    b.el((7.0, 13.5, 2.8), (9.0, 14.3, 4.6), mat(C("b8bec4")))                                         # 조임 고리
    b.el((3.4, 16.6, 2.3), (12.6, 17.4, 3.1), mat(C("8a9298")))                                        # 손잡이 가로대
    for x in (1.6, 12.6): b.el((x, 16.3, 1.8), (x + 1.8, 17.7, 3.6), mat(RUBBER))                     # 손잡이 고무
    b.el((6.2, 15.2, 3.8), (9.8, 16.8, 5.0), then(mat(C("1e2024")), only(("up", "south"), led(1, 1, on, C("3aff6a")))))   # 작은 계기판
    # 아래 연결대 → 크랭크 축 통 (크랭크 팔 · 페달은 렌더러)
    b.el((7.3, 4.4, 4.4), (8.7, 5.6, 6.4), frame)
    b.el((7.3, 4.0, 6.0), (8.7, 6.0, 8.0), mat(C("b8bec4")))
    b.el((7.3, 3.6, 7.8), (8.7, 4.8, 10.2), frame)                                                     # 크랭크 → 안장 기둥
    # 플라이휠 (뒤, 안장 아래) + 발전기 상자
    def wheel(f, k):
        f.fill(C("3a3e44"))
        if k in ("east", "west"):
            cx, cy = f.w / 2, f.h / 2
            for y in range(f.h):
                for x in range(f.w):
                    d = math.hypot(x + .5 - cx, y + .5 - cy)
                    if d > cx - 1: f.px(x, y, C("1e1e22"))
                    elif (int(math.degrees(math.atan2(y + .5 - cy, x + .5 - cx))) // 45) % 2 == (1 if on else 0) and d > 2: f.px(x, y, C("8a9298"))
    b.el((7.1, 1.6, 11.8), (8.9, 9.0, 15.4), wheel)
    b.el((6, 1, 14), (10, 6, 16), then(mat(C("3a3e44")), only(("north", "south"), led(1, 1, on, C("3aff6a")))))   # 발전기 상자
    term(b, 8, 4, 16.6, False)
    return b

@gmodel
def utility_pole(on):
    """전신주 본체: 아래 두 칸 (나무 기둥 · 디딤 못)"""
    b = BM("utility_pole", 64)
    wood = then(mat(C("6a4a30"), 0.08, vgrad=0.05), lambda f, k: [f.col(x, C("5a3c26")) for x in range(1, f.w, 3)] if k not in ("up", "down") else None)
    b.el((6.5, 0, 6.5), (9.5, 32, 9.5), wood)
    b.el((5.5, 0, 5.5), (10.5, 1.2, 10.5), mat(C("8a8a84"), 0.06))                                    # 콘크리트 받침
    for i, y in enumerate(range(8, 31, 4)):
        x0, x1 = ((9.5, 11.5) if i % 2 else (4.5, 6.5))
        b.el((x0, y, 7.6), (x1, y + 0.6, 8.4), mat(C("8a9298")))                                       # 디딤 못
    b.el((6.3, 3, 6.3), (9.7, 3.6, 9.7), mat(C("e2c23a")))                                              # 노랑 표시 띠
    return b
@gmodel
def utility_pole_top(on):
    b = BM("utility_pole_top", 64)
    wood = mat(C("6a4a30"), 0.08, vgrad=0.05)
    b.el((6.5, 0, 6.5), (9.5, 12, 9.5), wood)
    b.el((6.4, 12, 6.4), (9.6, 12.6, 9.6), mat(C("4a3a2a")))
    b.el((0, 9, 7), (16, 10.6, 9), mat(C("5a3c26"), 0.06))                                             # 가로대
    for x in (3.2, 12.8): b.el((x - 0.3, 5, 7.7), (x + 0.3, 9, 8.3), mat(C("8a9298")))                # 버팀쇠 (가로대 받침)
    for x in (2.4, 8.0, 13.6):
        insulator(b, x, 10.6, 8, 0.7)
        term(b, x - 0.8, 14.8, 8, True, "U", r=0.55); term(b, x + 0.8, 14.8, 8, False, "U", r=0.55)
    return b

# ═════════════════════════════════════════════ 조명 · 장식
@gmodel
def electric_street_lamp(on, bulb=True):
    """가로등 본체: 아래 두 칸 (검정 철 기둥 · 장식 받침 · 뒤 접속함)"""
    b = BM("electric_street_lamp", 64)
    BLK = C("26272a")
    iron = mat(BLK, 0.03, vgrad=0.15)
    b.el((5, 0, 5), (11, 1.2, 11), iron); b.el((5.8, 1.2, 5.8), (10.2, 3.6, 10.2), iron)               # 받침
    b.el((6.5, 3.6, 6.5), (9.5, 4.4, 9.5), mat(C("c09a48")))                                            # 황동 띠
    b.el((7, 4.4, 7), (9, 32, 9), iron)                                                                  # 기둥
    b.el((6.6, 20, 6.6), (9.4, 20.8, 9.4), mat(C("c09a48")))
    b.el((6.8, 1.5, 9.4), (9.2, 4.5, 11.2), mat(C("3a3e44")))                                           # 접속함
    term(b, 8, 3, 12.6, True, "S", r=0.8)
    return b
@gmodel
def electric_street_lamp_top(on):
    b = BM("electric_street_lamp_top_on" if on else "electric_street_lamp_top", 64)
    b.cutout = True
    BLK = C("26272a"); BRASS = C("c09a48")
    iron = mat(BLK, 0.03, vgrad=0.15)
    b.el((7, 0, 7), (9, 9, 9), iron)                                                                      # 기둥 끝
    b.el((7.2, 8, 1.5), (8.8, 9.4, 9), iron)                                                              # 앞으로 뻗은 팔
    b.el((7.4, 9.4, 6.5), (8.6, 11, 7.7), iron)                                                           # 장식 고리
    b.el((7.6, 6.5, 2.2), (8.4, 8, 3.0), mat(BRASS))                                                       # 매다는 고리
    lens = mat(C("fff2c0") if on else C("d8d4c4"), 0.01, bevel=False)
    b.el((5.2, 5.6, -0.6), (10.8, 6.5, 5.0), iron)                                                         # 갓 위
    b.el((4.4, 4.6, -1.4), (11.6, 5.6, 5.8), {"all": iron, "down": lens}, glow=on)                         # 갓 아래 (테)
    b.el((5.4, 3.2, -0.4), (10.6, 4.6, 4.8), lens, glow=on)                                                # 유리 (빛)
    b.el((5.0, 2.8, -0.8), (11.0, 3.2, 5.2), mat(BRASS))
    return b

NEON_SHAPES = {                                                                                          # 유리관 선 그림 (1 = 관)
    0: ["011100001110", "100010010001", "100001100001", "100000000001", "100000000001", "010000000010", "001000000100", "000100001000", "000010010000", "000001100000"],   # 하트
    1: ["000001100000", "000010010000", "000010010000", "111100001111", "100000000001", "010000000010", "001000000100", "001000000100", "010001100010", "010010010010", "100100001001", "111000000111"],   # 별
    2: ["000000100000", "000000110000", "000000101000", "111111100100", "100000000010", "100000000001", "100000000010", "111111100100", "000000101000", "000000110000", "000000100000"],   # 화살표
    3: ["001001000000", "010010000000", "001001000000", "000000000000", "111111110000", "100000011110", "100000010010", "100000011100", "100000010000", "010000100000", "001111000000", "111111111000"],   # 커피잔
    4: ["000011111000", "000010001000", "000100010000", "000100100000", "001001111100", "001000000100", "011111001000", "000001010000", "000010100000", "000011000000", "000010000000"],   # 번개
    5: ["100000000001", "110000000011", "101111111101", "100000000001", "100100001001", "100000000001", "100001100001", "010000000010", "001100001100", "000011110000"],   # 고양이 얼굴
}
# ═════════════════════════════════════════════ 12/9 · 57 방어 · 경비
def empty_model():
    return {"parent": "minecraft:block/block", "textures": {"particle": "encroach:block/electric/utility_pole"}, "elements": []}

# ═════════════════════════════════════════════ 12/9 · 57 방어 · 경비

# ═════════════════════════════════════════════ 12/9 · 59 생활 · 생존 8종
WHITEP = C("e8e6e0")
def knob(b, x, y, z, c=C("2a2c30"), r=0.7):
    """앞(-z)으로 튀어나온 둥근 손잡이 (+ 흰 눈금)"""
    b.el((x - r, y - r, z - 0.8), (x + r, y + r, z), then(mat(c, 0.03), only(("north",), lambda f, k: f.rect(f.w // 2, 0, 1, max(1, f.h // 2), C("e8e8e8")))))

@gmodel
def electric_purifier(on):
    """정수기: 흰 몸통 + 위 파란 물통(물 높이) + 앞 꼭지 · 물받이 · LED"""
    b = BM("electric_purifier_on" if on else "electric_purifier", 128)
    body = then(mat(WHITEP, 0.03, vgrad=0.14), only(("north",), then(led(3, 3, on, C("3ab4ff")), led(7, 3, True, C("3aff6a")))))
    rounded(b, 3.5, 0, 3.5, 12.5, 10, 13.5, body, r=1.0)
    b.el((4, 10, 4), (12, 10.6, 13), mat(C("cfcdc6")))                                                     # 어깨
    def jug(f, k):
        f.fill(C("9ad0f0", 150))
        lvl = int(f.h * 0.35)
        f.rect(0, lvl, f.w, f.h - lvl, C("3a8ad8", 200))
        for y in range(lvl, f.h, 3): f.row(y, C("5aa8f0", 210))
        f.col(1, C("e0f4ff", 190))
    b.el((5, 10.6, 5.5), (11, 15.4, 11.5), jug)                                                            # 물통 (반투명)
    b.el((6.5, 15.4, 7), (9.5, 16, 10), mat(C("2a6ab8")))                                                 # 뚜껑
    b.el((6, 3.6, 2.6), (10, 8.6, 3.5), mat(C("d8d6d0")))                                                 # 꼭지 판
    for x in (6.8, 8.6): b.el((x, 5.6, 1.6), (x + 0.8, 6.6, 2.6), mat(C("3a8ad8") if x < 8 else C("d83a3a")))   # 냉 · 온 꼭지
    b.el((5.5, 2.0, 1.4), (10.5, 2.6, 3.6), then(mat(C("8a9298")), only(("up",), lambda f, k: [f.row(y, C("4a5056")) for y in range(0, f.h, 2)])))   # 물받이
    b.el((7, 1.5, 13.5), (9, 4.5, 14), mat(C("2a2c30")))
    term(b, 8, 3, 14.6, True, "S", r=0.7)
    return b

@gmodel
def air_conditioner(on):
    """벽걸이 에어컨: 뒤(+z)가 벽 · 앞 아래 바람 날개(켜지면 열림) · 초록 LED"""
    b = BM("air_conditioner_on" if on else "air_conditioner", 128)
    shell = then(mat(C("f0eee8"), 0.025, vgrad=0.10), only(("north",), then(led(f_x := 98, 6, on, C("3aff6a")), lambda f, k: f.rect(2, 2, 18, 1, C("d8d6d0")))))
    rounded(b, 0.5, 8.5, 9.5, 15.5, 15, 16, shell, r=0.8)
    def grille(f, k):
        f.fill(C("dcdad2"))
        for x in range(1, f.w - 1, 2): f.col(x, C("b0aea6"))
    b.el((1.2, 13.4, 9.0), (14.8, 15.0, 9.5), grille, faces=("north", "up"))                              # 위 흡입구
    if on: b.el((1.2, 8.0, 8.0), (14.8, 8.6, 9.6), mat(C("cfcdc6")), rot=((8, 8.6, 9.6), "x", 22.5))    # 날개 열림
    else: b.el((1.2, 8.2, 9.2), (14.8, 8.8, 9.6), mat(C("cfcdc6")))
    b.el((2, 8.6, 9.2), (14, 9.2, 9.6), mat(C("2a2c30")))                                                 # 바람구멍
    b.el((11, 8.2, 12), (13, 8.5, 14), mat(C("4a5056")))
    term(b, 12, 7.4, 13, True, "D", r=0.6)
    return b

@gmodel
def washing_machine(on):
    """드럼 세탁기: 흰 상자 · 앞 둥근 문(유리 안 드럼 — 켜지면 물) · 위 조작판"""
    b = BM("washing_machine_on" if on else "washing_machine", 128)
    box = then(mat(WHITEP, 0.03, vgrad=0.12, grime=0.08), only(("north",), lambda f, k: f.rect(0, 2 * f.h // 9, f.w, 1, C("cfcdc6"))))
    rounded(b, 1, 0, 1, 15, 15, 15, box, r=0.8)
    def panel(f, k):
        mat(C("d8d6d0"), 0.02)(f, k)
        f.rect(f.w - 10, 2, 7, 3, C("1a2a22") if not on else C("2aff8a")); f.rect(2, 2, 12, 4, C("bcbab4"))
        for i in range(4): f.px(20 + i * 4, 3, C("3aff6a") if on and i == 0 else C("8a8a86"))
    b.el((1.5, 12.2, 0.6), (14.5, 14.6, 1.0), panel)
    knob(b, 4, 13.4, 0.6, r=0.9)
    def door(f, k):
        cx, cy, R = f.w / 2, f.h / 2, min(f.w, f.h) / 2
        for y in range(f.h):
            for x in range(f.w):
                d = math.hypot(x + .5 - cx, y + .5 - cy) / R
                if d > 1: continue
                if d > 0.86: c = C("b8bec4")
                elif d > 0.78: c = C("6a7076")
                else:
                    c = C("2a3e4a") if not on else (C("3a7ab8") if y > f.h * (0.45 + 0.05 * math.sin(x * 0.6)) else C("6aa8d8"))
                    if (x - y) % 9 == 0 and d < 0.6: c = mix(c, C("ffffff"), 0.35)
                f.px(x, y, c)
    b.el((3, 2, 0.4), (13, 12, 1.0), door)                                                                 # 둥근 문
    b.el((12.4, 6, 0.1), (13.4, 8, 0.4), mat(C("8a9298")))                                                 # 손잡이
    b.el((2, 0.6, 0.6), (6, 1.8, 1.0), mat(C("cfcdc6")))                                                   # 세제 서랍 아래 거름망
    b.el((7, 2, 15), (9, 6, 15.6), mat(C("2a2c30")))
    term(b, 8, 4, 16.6, True, "S", r=0.7)
    return b

@gmodel
def microwave(on):
    """전자레인지: 문 창(+x 쪽 = 보는 사람 왼쪽) · 오른쪽 조작판(숫자판 · 초록 화면) · 켜지면 안쪽 노란 빛"""
    b = BM("microwave_on" if on else "microwave", 128)
    shell = mat(C("d8d6d0"), 0.03, vgrad=0.12)
    b.el((1, 0.6, 3), (15, 8, 14), shell)
    for x in (1.6, 13.4):
        for z in (3.6, 12.4): b.el((x, 0, z), (x + 1, 0.6, z + 1), mat(RUBBER))                          # 고무발
    def window(f, k):
        f.fill(C("1a1c20"))
        f.rect(2, 2, f.w - 4, f.h - 4, C("ffd86a", 230) if on else C("2a2e34"))
        for y in range(3, f.h - 3, 2):
            for x in range(3 + (y // 2) % 2, f.w - 3, 2): f.px(x, y, mul(C("ffd86a") if on else C("2a2e34"), 0.7))
    b.el((4.6, 1.4, 2.6), (14.4, 7.2, 3.0), window, glow=on)
    b.el((4.2, 1.0, 2.5), (4.6, 7.6, 3.0), mat(C("8a9298")))                                               # 문 손잡이 (오른쪽 끝)
    def pad(f, k):
        mat(C("2a2c30"), 0.03)(f, k)
        f.rect(1, 1, f.w - 2, 4, C("2aff8a") if on else C("0e2a16"))
        for r in range(4):
            for c in range(3): f.rect(2 + c * 7, 9 + r * 6, 4, 3, C("8a9298"))
        f.rect(2, f.h - 6, f.w - 4, 3, C("d83a3a"))
    b.el((1.4, 1.0, 2.6), (4.2, 7.6, 3.0), pad, glow=on)
    b.el((7, 2, 14), (9, 4, 14.2), mat(C("2a2c30")))
    term(b, 8, 3, 15.6, True, "S", r=0.7)
    return b

@gmodel
def vacuum_sealer(on):
    """진공 포장기: 납작한 몸통 · 투명 뚜껑 · 빨간 열선(켜지면 빛) · 뒤 비닐 롤"""
    b = BM("vacuum_sealer_on" if on else "vacuum_sealer", 128)
    b.el((2, 0, 4), (14, 2.4, 13), then(mat(C("3a3e44"), 0.03, vgrad=0.15), only(("north",), then(led(4, 6, on, C("ff5a3a")), led(10, 6, True, C("3aff6a"))))))
    b.el((2.4, 2.4, 4.6), (13.6, 3.0, 12.4), mat(C("26282c")))                                             # 바닥 고무
    b.el((2.6, 3.0, 10.4), (13.4, 3.4, 11.0), mat(C("ff4a2a") if on else C("6a2a22")), glow=on)           # 열선
    b.el((2.2, 3.4, 4.4), (13.8, 4.0, 12.6), lambda f, k: (f.fill(C("c8e0f0", 90)), f.row(1, C("ffffff", 140))))   # 투명 뚜껑
    b.el((2.0, 3.4, 12.6), (14.0, 4.2, 13.2), mat(C("2a2c30")))                                            # 경첩
    roll = then(mat(C("e0e8ee"), 0.02, bevel=False), lambda f, k: [f.col(x, C("b8c8d4")) for x in range(0, f.w, 5)])
    b.el((3, 2.4, 13.2), (13, 4.4, 15.0), roll)                                                            # 비닐 롤
    for x in (2.4, 13.0): b.el((x, 2.0, 13.0), (x + 0.6, 4.6, 15.2), mat(C("3a3e44")))
    term(b, 8, 2, 13.6, True, "S", r=0.6)
    return b

@gmodel
def electric_kettle(on):
    """전기 주전자: 받침(LED 고리) · 둥근 몸통 · 앞 주둥이 · 뒤 손잡이 · 창(물 높이)"""
    b = BM("electric_kettle_on" if on else "electric_kettle", 64)
    b.el((4.5, 0, 4.5), (11.5, 1.2, 11.5), then(mat(C("2a2c30"), 0.03), only(("north", "east", "west", "south"), lambda f, k: f.row(f.h - 2, C("3ab4ff") if on else C("1e2a3a")))), glow=on)
    body = then(mat(C("c8ccd0"), 0.03, vgrad=0.25), only(("east",), lambda f, k: (f.rect(f.w // 2 - 1, 2, 2, f.h - 4, C("2a3a4a")), f.rect(f.w // 2 - 1, f.h // 2, 2, f.h // 2 - 2, C("5aa8f0")))))
    b.el((5.2, 1.2, 5.2), (10.8, 8.2, 10.8), body)
    b.el((5.8, 8.2, 5.8), (10.2, 9.0, 10.2), mat(C("b8bec4")))                                             # 뚜껑
    b.el((7.4, 9.0, 7.4), (8.6, 9.6, 8.6), mat(C("2a2c30")))
    b.el((7.3, 5.6, 3.4), (8.7, 6.8, 5.2), mat(C("b8bec4")), rot=((8, 5.6, 5.2), "x", -22.5))              # 주둥이
    b.el((7.2, 2.4, 10.8), (8.8, 3.4, 12.2), mat(C("2a2c30"))); b.el((7.2, 7.0, 10.8), (8.8, 8.0, 12.2), mat(C("2a2c30")))
    b.el((7.2, 2.4, 12.2), (8.8, 8.0, 13.0), mat(C("2a2c30")))                                             # 손잡이
    b.el((7.4, 0.2, 11.5), (8.6, 1.0, 11.9), mat(C("2a2c30")))
    term(b, 8, 0.6, 12.6, True, "S", r=0.5)
    return b

@gmodel
def shortwave_radio(on):
    """단파 라디오: 나무 상자 · 왼쪽 스피커 망 · 오른쪽 주파수 창(켜지면 주황 빛 + 바늘) · 손잡이 둘 · 안테나"""
    b = BM("shortwave_radio_on" if on else "shortwave_radio", 128)
    wood = then(mat(C("7a4a2a"), 0.06, vgrad=0.12), only(("east", "west", "up"), lambda f, k: [f.row(y, C("6a3e22")) for y in range(1, f.h, 3)]))
    rounded(b, 2, 0.4, 5, 14, 9, 12, wood, r=0.8)
    b.el((2.2, 0, 5.4), (13.8, 0.4, 11.6), mat(RUBBER))
    def grille(f, k):
        f.fill(C("c8b890"))
        for y in range(0, f.h, 2):
            for x in range(y % 4 // 2, f.w, 2): f.px(x, y, C("8a7a5a"))
    b.el((8.4, 1.4, 4.6), (13.2, 7.8, 5.0), grille)                                                         # 스피커 (보는 사람 왼쪽)
    def dial(f, k):
        f.fill(C("ffb44a") if on else C("3a3020"))
        for x in range(1, f.w - 1, 3): f.px(x, 1, C("3a2010")); f.px(x, f.h - 2, C("3a2010"))
        nx = int(f.w * 0.62); f.col(nx, C("d81a1a"))
    b.el((3, 5.0, 4.6), (7.8, 7.8, 5.0), dial, glow=on)
    knob(b, 4.2, 2.8, 4.8, C("1e1e20"), 0.9); knob(b, 6.8, 2.8, 4.8, C("1e1e20"), 0.9)
    b.el((11.8, 9.0, 10.2), (12.6, 9.6, 11.0), mat(C("8a9298")))
    b.el((12.0, 9.6, 10.4), (12.4, 21.0, 10.8), mat(C("c8ccd0"), 0.02, bevel=False), rot=((12.2, 9.6, 10.6), "z", -22.5))   # 안테나
    b.el((5, 9.0, 8), (11, 9.8, 9), mat(C("2a2c30")))                                                       # 손잡이 띠
    term(b, 8, 3, 12.6, True, "S", r=0.6)
    return b

@gmodel
def electric_grill(on):
    """전기 그릴: 검정 받침 · 홈 파인 철판(켜지면 붉게) · 앞 온도 다이얼 · 기름받이"""
    b = BM("electric_grill_on" if on else "electric_grill", 128)
    b.el((1, 0.8, 1), (15, 3.2, 15), then(mat(C("2a2c30"), 0.04, vgrad=0.12), only(("north",), led(4, 4, on, C("ff6a2a")))))
    for x in (1.6, 13.4):
        for z in (1.6, 13.4): b.el((x, 0, z), (x + 1, 0.8, z + 1), mat(RUBBER))
    def plate(f, k):
        f.fill(C("3a3a3e"))
        for y in range(1, f.h, 4): f.rect(0, y, f.w, 2, C("ff5a2a") if on else C("2a2a2e"))
        if on:
            for y in range(1, f.h, 4): f.rect(0, y, f.w, 1, C("ffa05a"))
    b.el((1.6, 3.2, 1.6), (14.4, 3.8, 14.4), plate, glow=on)
    b.el((1.2, 3.2, 1.2), (14.8, 4.4, 1.6), mat(C("4a4e54"))); b.el((1.2, 3.2, 14.4), (14.8, 4.4, 14.8), mat(C("4a4e54")))
    b.el((1.2, 3.2, 1.6), (1.6, 4.4, 14.4), mat(C("4a4e54"))); b.el((14.4, 3.2, 1.6), (14.8, 4.4, 14.4), mat(C("4a4e54")))
    knob(b, 11.5, 2.0, 1.0, C("b8bec4"), 0.8)
    b.el((3, 1.2, 0.4), (8, 2.4, 1.0), mat(C("8a9298")))                                                    # 기름받이
    b.el((7, 1, 14.4), (9, 3, 15), mat(C("2a2c30")))
    term(b, 8, 2, 15.6, True, "S", r=0.6)
    return b

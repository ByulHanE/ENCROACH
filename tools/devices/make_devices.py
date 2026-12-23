"""휴대 장비 2종의 인벤토리 그림 · 손에 든 3D 모델 · 텍스처
  ㈜임도혁 전용 단말기(idh_tablet): 낡은 야전 태블릿 — 올리브 고무 범퍼 · 나사 · 절연 테이프 · 금 간 호박색 화면 · 안테나 · 뒤 손잡이 끈
  의료용 스마트 워치(med_terminal): 둥근 사각 건메탈 케이스 · 검은 유리 · 디지털 화면(시각 · 뛰는 하트 · BPM · 흐르는 심전도 · 붉은 십자 · 배터리) · 실리콘 줄 · 버클 · 용두 · 뒷면 센서
  3D 모델은 인벤토리 그림의 모양 · 색을 그대로 입체로 옮김 (화면/다이얼 = 같은 그림, 옆면 = 같은 재질)
python3 tools/devices/make_devices.py"""
import json, math
from PIL import Image, ImageDraw
A = "/home/claude/encroach/src/main/resources/assets/encroach"
ALL = ("north", "south", "east", "west", "up", "down")
def Hs(x, y, s=0):
    n = (x * 374761393 + y * 668265263 + s * 2147483647) & 0xffffffff
    n = (n ^ (n >> 13)) * 1274126177 & 0xffffffff
    return ((n ^ (n >> 16)) & 0xffff) / 65535.0
def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)

# 공통 재질 (32×32 칸 = uv 8×8 단위, 16×16 uv 좌표에서 4px/단위 → 64px 텍스처)
OL = [(38, 44, 30), (56, 64, 42), (76, 86, 56), (98, 110, 72)]          # 올리브 강화 플라스틱
RB = [(18, 18, 20), (30, 30, 34), (44, 44, 50)]                         # 검은 고무
TAPE = [(120, 124, 128), (150, 154, 158), (176, 180, 184)]              # 회색 절연 테이프
STEEL = [(90, 94, 98), (130, 136, 142), (176, 182, 188), (214, 218, 222)]
AMB = [(26, 16, 4), (70, 44, 10), (190, 128, 30), (255, 196, 90)]       # 호박색 화면
NYL = [(34, 38, 30), (48, 54, 40), (62, 70, 52)]                         # 시곗줄 나일론 (올리브 흑색)
def swatch(img, u0, v0, u1, v1, pal, seed, grain=True):
    P = img.load()
    for y in range(v0 * 4, v1 * 4):
        for x in range(u0 * 4, u1 * 4):
            k = 0.86 + 0.28 * Hs(x, y, seed) if grain else 1
            base = pal[1] if (x + y * 3) % 7 else pal[0]
            if y == v0 * 4 or x == u0 * 4: base = pal[-1]
            if y == v1 * 4 - 1 or x == u1 * 4 - 1: base = pal[0]
            P[x, y] = shade(base, k)

# ════════════════════════════════════════════════ ㈜임도혁 전용 단말기
def tablet():
    # 아이콘 16×16 (가로 태블릿을 살짝 비스듬히)
    ic = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); P = ic.load()
    def px(x, y, c): P[x, y] = c + (255,) if len(c) == 3 else c
    for y in range(4, 14):
        for x in range(1, 15): px(x, y, OL[0] if x in (1, 14) or y in (4, 13) else OL[2 if (x + y) % 4 else 1])
    for (x, y) in ((1, 4), (14, 4), (1, 13), (14, 13), (2, 4), (1, 5), (13, 4), (14, 5), (1, 12), (2, 13), (14, 12), (13, 13)): px(x, y, RB[1])
    for y in range(5, 12):
        for x in range(3, 13):
            px(x, y, AMB[0] if y in (5, 11) or x in (3, 12) else AMB[1])
    for x in range(4, 12): px(x, 6, AMB[2])                                      # 머리 띠
    for (x0, y0) in ((4, 8), (7, 8), (10, 8)):                                   # 종목 타일
        px(x0, y0, AMB[3]); px(x0 + 1, y0, AMB[2]); px(x0, y0 + 1, AMB[2]); px(x0 + 1, y0 + 1, AMB[1])
    for (x, y) in ((9, 5), (10, 6), (10, 7), (11, 8)): px(x, y, (220, 220, 200))  # 금
    for x in range(2, 6): px(x, 4, TAPE[2]); px(x - 1, 5, TAPE[1])               # 테이프
    for y in range(0, 4): px(12, y, RB[1])                                       # 안테나
    px(12, 0, (255, 70, 50))
    px(13, 12, (90, 220, 110))                                                   # 켜짐 LED
    for x in range(3, 13, 3): px(x, 12, STEEL[2])                                # 나사
    ic.save(f"{A}/textures/item/idh_tablet.png")

    # 본체 텍스처 64×64
    T = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    swatch(T, 0, 0, 8, 8, OL, 1)            # 몸통
    swatch(T, 8, 0, 12, 4, RB, 2)           # 고무 범퍼
    swatch(T, 12, 0, 16, 2, TAPE, 3, False) # 테이프
    swatch(T, 12, 2, 16, 4, STEEL, 4)       # 쇠 (나사 · 안테나)
    swatch(T, 0, 8, 8, 16, OL, 5)           # 뒷판
    swatch(T, 8, 4, 16, 8, OL, 6)           # 아래 베젤 (스텐실)
    d = ImageDraw.Draw(T)
    for i, ch in enumerate((0, 1, 1, 0, 1, 0, 1, 1, 0, 1)):                  # 스텐실 각인 (형태만)
        if ch: d.rectangle([34 + i * 3, 22, 35 + i * 3, 26], fill=shade(OL[3], 1.05))
    for x in range(2, 30, 6): d.line([(x, 40), (x + 3, 61)], fill=shade(OL[0], 0.9))   # 뒷판 긁힘
    d.rectangle([4, 46, 27, 52], fill=shade((180, 150, 40), 1.0)); d.rectangle([6, 48, 25, 50], fill=shade(RB[0], 1))  # 경고 띠
    swatch(T, 12, 4, 16, 5, [(14, 60, 20), (40, 180, 70), (120, 255, 140)], 7)   # 초록 LED
    swatch(T, 8, 4, 9, 5, [(120, 20, 16), (220, 50, 40), (255, 120, 100)], 8)      # 붉은 LED
    T.save(f"{A}/textures/item/idh_tablet_device.png")

    # 화면 (애니메이션 2프레임: 주사선 깜빡임) 32×64
    S = Image.new("RGBA", (32, 64), (0, 0, 0, 255))
    for f in range(2):
        o = f * 32; d = ImageDraw.Draw(S)
        d.rectangle([0, o, 31, o + 31], fill=AMB[0])
        d.rectangle([0, o, 31, o + 5], fill=AMB[1]); d.rectangle([2, o + 2, 12, o + 3], fill=AMB[3])         # 머리 띠 · 로고
        for i in range(3):
            x0 = 2 + i * 10
            d.rectangle([x0, o + 9, x0 + 8, o + 21], fill=AMB[1]); d.rectangle([x0 + 1, o + 10, x0 + 7, o + 15], fill=AMB[2] if (i + f) % 2 else AMB[3])
            d.rectangle([x0 + 1, o + 17, x0 + 6, o + 18], fill=AMB[2])
        d.rectangle([2, o + 24, 29, o + 27], fill=AMB[1]); d.rectangle([3, o + 25, 3 + 6 + f * 10, o + 26], fill=AMB[3])   # 방송 띠
        for y in range(o, o + 32, 2): d.line([(0, y), (31, y)], fill=(0, 0, 0, 255) if f else AMB[0])            # 주사선
        d.line([(20, o + 0), (24, o + 9), (22, o + 16), (27, o + 31)], fill=(230, 226, 210))                    # 금 (유리)
        d.line([(24, o + 9), (31, o + 12)], fill=(200, 196, 180))
    S.save(f"{A}/textures/item/idh_tablet_screen.png")
    json.dump({"animation": {"frametime": 6}}, open(f"{A}/textures/item/idh_tablet_screen.png.mcmeta", "w"))

    def el(fr, to, uv, name, tex="#d", faces=ALL, rot=None, glow=False):
        e = {"name": name, "from": fr, "to": to, "faces": {f: {"texture": tex, "uv": uv} for f in faces}}
        if rot: e["rotation"] = rot
        if glow:
            for fc in e["faces"].values(): fc["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        return e
    C, R, TP, ST, BK, BZ = [0, 0, 8, 8], [8, 0, 12, 4], [12, 0, 16, 2], [12, 2, 16, 4], [0, 8, 8, 16], [8, 4, 16, 8]
    E = [el([2, 3, 7], [14, 11, 8.6], C, "body"),
         {"name": "back", "from": [2.2, 3.2, 6.95], "to": [13.8, 10.8, 7], "faces": {"north": {"texture": "#d", "uv": BK}}},
         {"name": "screen", "from": [3, 4.4, 8.6], "to": [13, 10.4, 8.65], "faces": {"south": {"texture": "#s", "uv": [0, 0, 16, 16]}}, "neoforge_data_all": 9},
         {"name": "bezel_low", "from": [3, 3.2, 8.6], "to": [13, 4.3, 8.66], "faces": {"south": {"texture": "#d", "uv": BZ}}}]
    for (x, y) in ((1.4, 2.4), (12.4, 2.4), (1.4, 9.4), (12.4, 9.4)):                              # 고무 모서리
        E.append(el([x, y, 6.6], [x + 2.2, y + 2.2, 9.0], R, "bumper"))
    for (x, y) in ((3.2, 3.5), (12.2, 3.5), (3.2, 10.6), (12.2, 10.6)):                            # 나사
        E.append(el([x, y, 8.6], [x + 0.6, y + 0.6, 8.75], ST, "screw", faces=("south",)))
    E.append(el([2.6, 9.5, 8.6], [6.6, 10.3, 8.72], TP, "tape", rot={"angle": 22.5, "axis": "z", "origin": [4.6, 9.9, 8.66]}))   # 절연 테이프
    E.append(el([1.9, 5.5, 7.4], [2.05, 8.2, 8.3], TP, "tape_side"))
    E.append(el([5, 5.6, 6.2], [11, 6.6, 7.0], R, "strap"))                                         # 뒤 손잡이 끈
    E.append(el([4.6, 5.4, 6.0], [5.2, 6.8, 7.0], ST, "strap_ring")); E.append(el([10.8, 5.4, 6.0], [11.4, 6.8, 7.0], ST, "strap_ring"))
    E.append(el([12.2, 11, 7.5], [12.9, 15, 8.2], R, "antenna")); E.append(el([12.1, 15, 7.4], [13.0, 15.8, 8.3], [8, 4, 9, 5], "antenna_led", glow=True))
    E.append(el([13.4, 5, 7.6], [14.2, 6, 8.2], ST, "btn")); E.append(el([13.4, 6.4, 7.6], [14.2, 7.4, 8.2], ST, "btn"))
    E.append(el([12.6, 3.4, 8.6], [13.2, 4.0, 8.7], [12, 4, 16, 5], "led", faces=("south",), glow=True))
    model = {"credit": "encroach — ㈜임도혁 전용 단말기 (tools/devices/make_devices.py)", "texture_size": [64, 64],
             "textures": {"d": "encroach:item/idh_tablet_device", "s": "encroach:item/idh_tablet_screen", "particle": "encroach:item/idh_tablet_device"},
             "elements": E,
             "display": {"firstperson_righthand": {"rotation": [8, -25, 0], "translation": [1.5, 3.5, -1.5], "scale": [0.62, 0.62, 0.62]},
                         "firstperson_lefthand": {"rotation": [8, 25, 0], "translation": [-1.5, 3.5, -1.5], "scale": [0.62, 0.62, 0.62]},
                         "thirdperson_righthand": {"rotation": [-10, 0, 0], "translation": [0, 2.5, 1.5], "scale": [0.5, 0.5, 0.5]},
                         "thirdperson_lefthand": {"rotation": [-10, 0, 0], "translation": [0, 2.5, 1.5], "scale": [0.5, 0.5, 0.5]},
                         "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.45, 0.45, 0.45]},
                         "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.9, 0.9, 0.9]},
                         "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]}}}
    json.dump(model, open(f"{A}/models/item/idh_tablet_device.json", "w"), indent=1, ensure_ascii=False)
    json.dump({"loader": "neoforge:separate_transforms", "base": {"parent": "encroach:item/idh_tablet_device"},
               "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": "encroach:item/idh_tablet"}}}},
              open(f"{A}/models/item/idh_tablet.json", "w"), indent=2)

# ════════════════════════════════════════════════ 의료용 스마트 워치
SIL = [(22, 26, 30), (34, 40, 46), (50, 58, 66)]                         # 실리콘 줄 (짙은 회청색, 결 없이 매끈)
GUN = [(40, 44, 48), (66, 72, 78), (104, 110, 116), (150, 156, 162)]    # 건메탈 케이스
GLASS = [(4, 6, 8), (10, 12, 16), (24, 28, 34)]                          # 검은 유리 베젤
FONT = {"0": ("111", "101", "101", "101", "111"), "1": ("010", "110", "010", "010", "111"), "2": ("111", "001", "111", "100", "111"),
        "3": ("111", "001", "111", "001", "111"), "4": ("101", "101", "111", "001", "001"), "5": ("111", "100", "111", "001", "111"),
        "6": ("111", "100", "111", "101", "111"), "7": ("111", "001", "010", "010", "010"), "8": ("111", "101", "111", "101", "111"),
        "9": ("111", "101", "111", "001", "111"), ":": ("0", "1", "0", "1", "0")}
HEART = ("0110110", "1111111", "1111111", "0111110", "0011100", "0001000")
def text(d, x, y, s, col):
    for ch in s:
        g = FONT[ch]
        for yy, row in enumerate(g):
            for xx, b in enumerate(row):
                if b == "1": d.point((x + xx, y + yy), fill=col)
        x += len(g[0]) + 1
    return x
ECG = [0, 0, 0, 0, 0, -1, 0, 0, 1, -7, 4, 0, 0, 0, -1, -2, -1, 0, 0, 0]       # P · QRS · T 파형 (20칸 한 박)
def screen_frame(n, f, size=32):
    """스마트 워치 화면: 둥근 모서리 검은 화면 · 시각 · 뛰는 하트 · BPM · 흐르는 심전도 · 붉은 십자 · 배터리"""
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rounded_rectangle([0, 0, size - 1, size - 1], radius=5, fill=(6, 10, 10))
    G, GD, R = (120, 255, 150), (40, 110, 60), (240, 56, 48)
    text(d, 7, 3, "10:42", (220, 230, 226))                                       # 시각
    beat = f % 4 in (0, 1)                                                         # 하트가 박동마다 커졌다 작아짐
    hx, hy = 3, 10
    for yy, row in enumerate(HEART):
        for xx, b in enumerate(row):
            if b == "1": d.point((hx + xx, hy + yy), fill=R if beat else (170, 36, 32))
    if beat: d.point((hx + 1, hy + 1), fill=(255, 170, 160))
    x = text(d, 13, 10, "88" if f % 4 < 2 else "87", G)                           # BPM 숫자
    d.line([(x + 1, 14), (x + 6, 14)], fill=GD)                                    # BPM 밑줄 (단위 자리)
    # 심전도: 화면을 오른쪽→왼쪽으로 흐름, 오래된 쪽일수록 어두움
    base, x0, x1 = 22, 2, size - 3
    prev = None
    for x in range(x0, x1 + 1):
        k = (x - x0 + f * (len(ECG) // n * 2)) % len(ECG)
        y = base + ECG[k]
        a = (x - x0) / (x1 - x0)
        col = tuple(int(GD[i] + (G[i] - GD[i]) * a) for i in range(3))
        if prev is not None: d.line([(x - 1, prev), (x, y)], fill=col)
        prev = y
    d.point((x1, prev), fill=(230, 255, 235))                                      # 펜 끝 밝은 점
    d.rectangle([4, 27, 6, 29], fill=R); d.point((5, 26), fill=R); d.point((5, 30), fill=R); d.point((3, 28), fill=R); d.point((7, 28), fill=R)   # 붉은 십자
    d.rectangle([21, 27, 28, 29], outline=GD); d.rectangle([22, 28, 26, 28], fill=G); d.point((29, 28), fill=GD)   # 배터리
    return im
def watch():
    # 아이콘 16×16: 위아래 실리콘 줄 · 둥근 사각 케이스 · 하트와 심전도 화면
    ic = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); P = ic.load()
    def px(x, y, c): P[x, y] = c + (255,) if len(c) == 3 else c
    for y in list(range(0, 3)) + list(range(13, 16)):
        for x in range(5, 11): px(x, y, SIL[0] if x in (5, 10) else SIL[1 if x < 8 else 2])
    for y in (14,): px(7, y, SIL[0]); px(8, y, SIL[0])                            # 줄 구멍
    for y in range(2, 14):
        for x in range(3, 13):
            if (x in (3, 12)) and (y in (2, 13)): continue                         # 둥근 모서리
            px(x, y, GUN[2] if y < 4 or x == 3 else GUN[1])
    for y in range(3, 13):
        for x in range(4, 12):
            if (x in (4, 11)) and (y in (3, 12)): continue
            px(x, y, GLASS[0])
    for (x, y) in ((5, 4), (7, 4), (4, 5), (5, 5), (6, 5), (7, 5), (8, 5), (5, 6), (6, 6), (7, 6), (6, 7)): px(x, y, (236, 52, 46))   # 하트
    px(5, 5, (255, 150, 140))
    for (x, y) in ((10, 4), (11, 4), (10, 5), (11, 6), (10, 6), (11, 7), (10, 7)): px(x, y, (110, 250, 140))     # BPM 숫자 자리
    for x, y in ((4, 10), (5, 10), (6, 10), (7, 9), (7, 8), (8, 11), (9, 10), (10, 10)): px(x, y, (60, 170, 90))  # 심전도
    px(11, 10, (200, 255, 210))
    px(13, 6, GUN[3]); px(13, 7, GUN[2]); px(13, 9, GUN[1])                     # 용두 · 버튼
    px(4, 3, GUN[3])
    ic.save(f"{A}/textures/item/med_terminal.png")
    # 화면 애니메이션 (8칸 · 하트 박동 · 심전도 흐름) 32×256
    S = Image.new("RGBA", (32, 32 * 8), (0, 0, 0, 0))
    for f in range(8): S.alpha_composite(screen_frame(8, f), (0, f * 32))
    S.save(f"{A}/textures/item/med_terminal_dial.png")
    json.dump({"animation": {"frametime": 3}}, open(f"{A}/textures/item/med_terminal_dial.png.mcmeta", "w"))
    # 재질 텍스처 64×64
    T = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    swatch(T, 0, 0, 8, 8, GUN, 11)                  # 건메탈 케이스
    swatch(T, 8, 0, 16, 8, SIL, 12, grain=False)    # 실리콘 줄
    swatch(T, 0, 8, 8, 12, GLASS, 13, grain=False)  # 검은 유리 · 뒷판
    swatch(T, 8, 8, 12, 12, [(14, 60, 20), (40, 180, 70), (120, 255, 140)], 14)   # 초록 센서
    swatch(T, 12, 8, 16, 12, [(90, 14, 12), (200, 40, 36), (255, 120, 110)], 15)  # 붉은 센서
    d = ImageDraw.Draw(T)
    for y in range(6, 32, 6): d.rectangle([45, y, 46, y + 1], fill=shade(SIL[0], 0.5))           # 줄 구멍
    T.save(f"{A}/textures/item/med_terminal_watch.png")

    def el(fr, to, uv, name, tex="#w", faces=ALL, rot=None, glow=False):
        e = {"name": name, "from": fr, "to": to, "faces": {f: {"texture": tex, "uv": uv} for f in faces}}
        if rot: e["rotation"] = rot
        if glow:
            for fc in e["faces"].values(): fc["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        return e
    GN, SI, GL, LED, RED = [0, 0, 8, 8], [8, 0, 16, 8], [0, 8, 8, 12], [8, 8, 12, 12], [12, 8, 16, 12]
    E = [el([4.9, 4.1, 7.0], [11.1, 11.9, 8.5], GN, "case"),                      # 둥근 사각 케이스 = 가운데 + 좌우 (모서리를 깎은 모양)
         el([4.6, 4.4, 7.1], [11.4, 11.6, 8.4], GN, "case_side"),
         el([5.0, 4.4, 8.5], [11.0, 11.6, 8.6], GL, "glass"),                      # 검은 유리 베젤
         {"name": "screen", "from": [5.2, 5.2, 8.62], "to": [10.8, 10.8, 8.62], "faces": {"south": {"texture": "#s", "uv": [0, 0, 16, 16]}}, "neoforge_data_all": 9},
         el([5.6, 5.6, 6.9], [10.4, 10.4, 7.0], GL, "caseback"),
         el([6.6, 7.4, 6.85], [7.6, 8.4, 6.9], LED, "sensor_green", faces=("north",), glow=True),
         el([8.4, 7.4, 6.85], [9.4, 8.4, 6.9], RED, "sensor_red", faces=("north",), glow=True),
         el([5.7, 11.9, 7.2], [10.3, 15.6, 8.1], SI, "strap_top"),                 # 실리콘 줄
         el([5.7, 0.5, 7.2], [10.3, 4.1, 8.1], SI, "strap_bottom"),
         el([5.4, 0.1, 7.1], [10.6, 0.7, 8.2], GN, "buckle"),
         el([7.7, 0.0, 7.4], [8.3, 1.2, 7.9], GN, "buckle_pin"),
         el([5.5, 14.4, 7.1], [10.5, 15.0, 8.2], SI, "keeper"),
         el([11.4, 7.4, 7.4], [12.0, 8.6, 8.2], GN, "crown"),
         el([11.4, 9.2, 7.5], [11.8, 10.4, 8.1], GN, "side_button")]
    model = {"credit": "encroach — 의료용 스마트 워치 (tools/devices/make_devices.py)", "texture_size": [64, 64],
             "textures": {"w": "encroach:item/med_terminal_watch", "s": "encroach:item/med_terminal_dial", "particle": "encroach:item/med_terminal_watch"},
             "elements": E,
             "display": {"firstperson_righthand": {"rotation": [5, -25, 0], "translation": [2.0, 3.2, -1.5], "scale": [0.72, 0.72, 0.72]},
                         "firstperson_lefthand": {"rotation": [5, 25, 0], "translation": [-2.0, 3.2, -1.5], "scale": [0.72, 0.72, 0.72]},
                         "thirdperson_righthand": {"rotation": [-10, 0, 0], "translation": [0, 2.5, 1.5], "scale": [0.55, 0.55, 0.55]},
                         "thirdperson_lefthand": {"rotation": [-10, 0, 0], "translation": [0, 2.5, 1.5], "scale": [0.55, 0.55, 0.55]},
                         "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
                         "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.9, 0.9, 0.9]},
                         "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]}}}
    json.dump(model, open(f"{A}/models/item/med_terminal_device.json", "w"), indent=1, ensure_ascii=False)

def fix_glow(path):
    m = json.load(open(path))
    for e in m["elements"]:
        v = e.pop("neoforge_data_all", None)
        if v is not None:
            for fc in e["faces"].values(): fc["neoforge_data"] = {"block_light": v, "sky_light": v}
    json.dump(m, open(path, "w"), indent=1, ensure_ascii=False)
tablet(); watch()
fix_glow(f"{A}/models/item/idh_tablet_device.json"); fix_glow(f"{A}/models/item/med_terminal_device.json")
print("ok")

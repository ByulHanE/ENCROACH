"""갱단 방탄복 (12/12 · 2판: 제대로 된 모델) — 몸통 갑옷만, 스폰할 때부터 입음.
 잿빛 이빨 · 녹슨 바퀴 졸개 = 빼앗은 진짜 판 방탄복 (앞판 주머니 · 등판 · 모서리 깎은 판 · 패드 어깨끈 · 몰리 끈 컴머번드 · 탄창 주머니 덮개 · 끌개 손잡이)
 두 갱단 우두머리 = 갱단을 상징하는 갑옷 (잿빛 이빨: 큰 턱 흉갑 · 입체 이빨 · 볼트 송곳니 · 사슬 / 녹슨 바퀴: 차 문짝 흉갑 · 목 타이어 · 휠캡 · 휠 너트)
 굶주린 송곳니 = 굳힌 가죽 · 뼈 비늘 · 나무 판자 · 덫 철판 (앞만, 등은 가죽 망토 · 풀잎 덮개)
모델은 0.5px 단위 (상자 · 텍스처 모두 2배로 만들고 그릴 때 절반으로 줄임 → 반 픽셀 디테일).
python3 tools/mobdocs/gangs/gang_armor.py <미리보기 폴더> [--game]
  미리보기: gang_armor_sheet.png (정면 · 후면) · gang_armor_close.png (갑옷만 크게, 정면 · 옆 · 뒤)
  --game : textures/entity/gang/armor.png (256×256) + client/npc/GangArmorLayer.java + entity/npc/GangArmor.java
좌표: 모델 px, y 아래 +, 앞 −z. 몸통 x −4~4 · y 0~12 · z −2~2 (겉옷 −2.25). 실제 방탄복 제품 · 로고 · 표지판 기호는 쓰지 않음."""
import os, sys, random, math
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as A
import rusty_wheel_design as W
import fang_design as F
C, sh = A.C, A.sh
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
K = 2                                                               # 1px = 2 텍셀 · 모델 단위

def noise(c, R, k=4): d = R.randint(-k, k); return tuple(max(0, min(255, v + d)) for v in c)
def T(fn):
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h))
        for j in range(h):
            for i in range(w): im.putpixel((i, j), tuple(fn(i, j, w, h, face, R)) + (255,))
        return im
    f.raw = fn
    return f
def bevel(fn, dark=0.7, light=1.12):
    """앞 · 뒤 면 가장자리 한 텍셀: 위 · 왼쪽 밝게, 아래 · 오른쪽 어둡게 → 두께감"""
    def g(i, j, w, h, face, R):
        c = fn(i, j, w, h, face, R)
        if face in ("front", "back") and w > 2 and h > 2:
            if j == 0 or i == 0: c = sh(c, light)
            elif j == h - 1 or i == w - 1: c = sh(c, dark)
        elif face == "top": c = sh(c, 1.08)
        elif face == "bottom": c = sh(c, 0.7)
        return c
    return T(g)

# ---------------------------------------------------------------- 재질 색
STEEL, STEEL_D, STEEL_L, RUST, RUST_D = C("6a6c6e"), C("46484a"), C("9a9c9e"), C("7a4428"), C("5a3020")
RUBBER, RUBBER_D, TAPE, TAPE_D = C("2a2a2c"), C("19191b"), C("a8acb0"), C("7e8286")
ASH, ASH_D, ASH_L = C("9a9a96"), C("6e6e6a"), C("b8b8b2")
CARRIER = {"ash": (C("34373a"), C("3e4144"), C("202224")), "wheel": (C("8a7656"), C("7a6848"), C("5a4c36")), "olive": (C("4a5236"), C("3e4630"), C("2c3222")),
           "black": (C("2a2a30"), C("34343b"), C("17171b"))}                       # 비질리아 (로브 속, 웨빙 · 주머니가 보이게 아주 조금 밝은 검정)
TOOTH, TOOTH_D, MOUTH = C("e6e4dc"), C("bab8ae"), C("161616")

# ---------------------------------------------------------------- 텍스처 (반 픽셀 단위)
def carrier_fn(kind, spray=False, grease=False):
    """판 방탄복 천: 고른 바탕 · 몰리 끈(가로 띠 2텍셀, 4텍셀마다) · 띠를 박은 세로 바늘땀 · 테두리 바인딩
    잿빛 이빨은 덩어리진 잿빛 스프레이, 녹슨 바퀴는 아래쪽에 기름때 몇 점"""
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R):
        c = base if R.random() < 0.9 else alt
        if face in ("front", "back", "left", "right"):
            if j % 4 in (1, 2) and 1 <= j <= h - 3:
                c = sh(base, 0.84)                                                         # 몰리 끈
                if i % 4 == 0: c = sh(base, 0.66)                                          # 바늘땀
            if j in (0, h - 1) or i in (0, w - 1): c = sh(dark, 0.95)                       # 테두리 바인딩
        if spray and ((i // 3) * 7 + (j // 2) * 3 + w) % 9 in (0, 1) and R.random() < 0.8: c = ASH if (i + j) % 3 else ASH_D   # 덩어리 스프레이
        if grease and j > h * 0.6 and ((i // 2) * 5 + (j // 2)) % 11 == 0: c = C("3a3026")                                 # 기름때
        return noise(c, R, 2)
    return fn
def pouch_fn(kind, spray=False, grease=False):
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R):
        c = base if R.random() < 0.92 else alt
        if face == "front":
            if i == 0: c = sh(base, 1.1)
            elif i == w - 1: c = sh(dark, 0.95)
            if j == h - 1: c = sh(dark, 0.8)                                               # 아래 박음질
            if j % 4 == 3 and 0 < i < w - 1: c = sh(base, 0.86)                             # 몰리 한 줄
        if spray and ((i // 2) * 5 + j) % 8 == 0: c = ASH
        if grease and ((i // 2) * 3 + j) % 13 == 0: c = C("3a3026")
        return noise(c, R, 2)
    return fn
def flap_fn(kind):
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R):
        c = sh(base, 1.12)
        if face == "front" and j == h - 1: c = sh(dark, 0.85)                               # 덮개 아래 그림자
        if face == "front" and j == h // 2 and w // 2 - 1 <= i <= w // 2: c = C("1a1a1a")   # 똑딱이
        if face == "top": c = sh(base, 1.2)
        return noise(c, R, 2)
    return fn
def strap_fn(kind):
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R):
        c = alt if (i + j) % 3 else dark
        if face == "top" and i in (0, w - 1): c = dark
        return noise(c, R, 3)
    return fn
def mag_fn(i, j, w, h, face, R): return noise(C("3a3a3a") if j > 0 else C("5a5a5a"), R, 3)        # 탄창 머리
def handle_fn(i, j, w, h, face, R): return noise(C("1e1e20"), R, 2)
def sign_fn(i, j, w, h, face, R):                                    # 표지판 철판 + 잿빛 스프레이 (뒤판 · 옆)
    c = ASH if R.random() < 0.88 else ASH_D
    if face in ("front", "back") and (i in (0, w - 1) or j in (0, h - 1)): c = C("8a7a3a") if (i + j) % 3 else STEEL_D   # 바랜 노란 테두리
    if R.random() < 0.04: c = RUST
    return noise(c, R, 3)
def jaw_fn(i, j, w, h, face, R):                                     # 앞판: 표지판 철판 · 큰 입(검정) · 테두리
    c = sign_fn(i, j, w, h, face, R)
    if face == "front":
        if h * 0.30 <= j <= h * 0.68 and 2 <= i <= w - 3: c = MOUTH if R.random() < 0.92 else C("2a2a2a")   # 입 안 (이빨은 입체 상자)
        if j in (int(h * 0.30) - 1, int(h * 0.68) + 1) and 1 <= i <= w - 2: c = C("2a2a2a")              # 입술 선
    return c
def tooth_fn(i, j, w, h, face, R):
    c = TOOTH if j < h - 1 else TOOTH_D
    if face == "front" and i == w - 1: c = TOOTH_D
    return noise(c, R, 3)
def bolt_fn(i, j, w, h, face, R): return noise(C("c8c8c0") if face in ("front", "top") else C("8a8a84"), R, 3)
def chain_fn(i, j, w, h, face, R): return noise(RUST if R.random() < 0.25 else STEEL_L if (i + j) % 2 else STEEL, R, 3)
def tire_fn(i, j, w, h, face, R):
    c = RUBBER_D if ((i // 2) + (j // 2)) % 2 == 0 and face in ("front", "back", "top") else RUBBER
    return noise(c, R, 3)
def tape_fn(i, j, w, h, face, R): return noise(TAPE if (i * 3 + j) % 5 else TAPE_D, R, 4)
def door_fn(i, j, w, h, face, R):                                    # 차 문짝: 바랜 주황 페인트 · 아래 녹 · 긁힘
    c = C("b8642c") if R.random() < 0.86 else C("a45a28")
    if j >= h - 3 and R.random() < 0.5: c = RUST
    if face in ("front", "back") and R.random() < 0.03: c = STEEL_L                        # 긁힌 자국
    if face in ("left", "right", "top", "bottom"): c = STEEL_D
    return noise(c, R, 3)
def door_edge_fn(i, j, w, h, face, R): return noise(C("d07838") if face in ("front", "top") else C("8a4a20"), R, 3)   # 문짝 접힌 선 (빛 받는 모서리)
def handle_door_fn(i, j, w, h, face, R): return noise(C("1e1e1e") if face == "front" and 0 < i < w - 1 else STEEL, R, 2)
def hub_fn(i, j, w, h, face, R):                                     # 휠캡: 동심 골 · 가운데 어둡게
    cx, cy = (w - 1) / 2, (h - 1) / 2; r = math.hypot(i - cx, j - cy) / max(1, min(w, h) / 2)
    c = STEEL_L if r > 0.8 else STEEL if r > 0.55 else C("b0b2b4") if r > 0.3 else STEEL_D
    if face != "front": c = STEEL_D
    return noise(c, R, 3)
def lug_fn(i, j, w, h, face, R): return noise(C("d0d0d0") if face == "front" and (i + j) % 2 == 0 else C("8e8e8e"), R, 3)
def leather_fn(dark=False):
    def fn(i, j, w, h, face, R):
        c = (C("3e2818") if dark else C("6a4a30")) if R.random() < 0.8 else (C("2e1e12") if dark else C("54392a"))
        if face == "front" and (i in (0, w - 1) or j in (0, h - 1)) and (i + j) % 2 == 0: c = F.CORD_D        # 꿰맨 가장자리
        return noise(c, R, 3)
    return fn
def bone_fn(i, j, w, h, face, R):
    c = F.BONE if R.random() < 0.85 else F.BONE_D
    if j == h - 1: c = F.BONE_D
    if face == "top": c = F.BONE_L
    return noise(c, R, 3)
def cord_fn(i, j, w, h, face, R): return noise(F.CORD if (i + j) % 3 else F.CORD_D, R, 3)
def slat_fn(i, j, w, h, face, R):                                    # 나무 판자 하나: 세로 결 · 끝이 어두움
    c = C("7a5a38") if (i + R.randint(0, 1)) % 3 else C("664a2e")
    if j in (0, h - 1): c = C("4e3822")
    if face != "front": c = C("5e4428")
    return noise(c, R, 3)
def trapsteel_fn(i, j, w, h, face, R):
    c = RUST if R.random() < 0.45 else STEEL_D if R.random() < 0.6 else STEEL
    return noise(c, R, 4)
def jawteeth_fn(i, j, w, h, face, R):                                # 덫 철판 가장자리 톱니
    return noise(STEEL if face in ("front", "top") else STEEL_D, R, 3)
def shell_fn(i, j, w, h, face, R): return noise(C("b09040") if j >= h - 2 else C("9a2a22"), R, 3)
def loop_fn(i, j, w, h, face, R): return noise(C("1e2022") if i % 3 else C("2c2e30"), R, 2)
def toolpouch_fn(i, j, w, h, face, R):
    c = C("6a5a40") if R.random() < 0.85 else C("5a4a34")
    if face == "front" and j == 0: c = C("4a3c2a")
    return noise(c, R, 3)
def wrench_fn(i, j, w, h, face, R): return noise(C("a8a8a8") if (i + j) % 3 else C("7a7a7a"), R, 3)
def handle_red_fn(i, j, w, h, face, R): return noise(C("9a2a22"), R, 3)

# ---------------------------------------------------------------- 모양 도우미 (px 단위, 0.5px 까지)
def B(name, f, t, fn, bev=True): return (name, "body", f, t, bevel(fn) if bev else T(fn))
FZ0, FZ1 = -3.0, -2.25                                               # 앞판 두께 (겉옷 바로 바깥)
BZ0, BZ1 = 2.25, 3.0
def cut_plate(pre, x, y0, y1, z0, z1, fn, cut=1.0):
    """모서리를 깎은 판: 아래 몸통 + 위 좁은 어깨 쪽 (사수 컷) + 깎인 계단 한 칸"""
    return [B(pre + "_m", (-x, y0 + cut, z0), (x, y1, z1), fn),
            B(pre + "_t", (-x + cut, y0, z0), (x - cut, y0 + cut, z1), fn),
            B(pre + "_cl", (-x + cut * 0.5, y0 + cut * 0.5, z0), (-x + cut, y0 + cut, z1), fn),
            B(pre + "_cr", (x - cut, y0 + cut * 0.5, z0), (x - cut * 0.5, y0 + cut, z1), fn)]
def velcro_fn(kind):
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R):                                       # 벨크로 패치 자리 (보풀 · 조금 밝게)
        c = sh(base, 1.15) if (i + j) % 2 else sh(base, 1.05)
        if face == "front" and (i in (0, w - 1) or j in (0, h - 1)): c = dark
        return noise(c, R, 2)
    return fn
def zip_fn(kind):
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R):                                       # 지퍼 달린 행정 주머니
        c = base if R.random() < 0.85 else alt
        if face == "front" and j == 1: c = C("141414") if i % 2 else C("5a5a5a")
        if face == "front" and j == 1 and i == w - 2: c = C("8a8a8a")                     # 지퍼 손잡이
        return noise(c, R, 3)
    return fn
def buckle_fn(i, j, w, h, face, R): return noise(C("1a1a1a") if (i + j) % 3 else C("3a3a3a"), R, 2)
def elastic_fn(kind):
    base, alt, dark = CARRIER[kind]
    def fn(i, j, w, h, face, R): return noise(dark if j % 2 else sh(dark, 1.25), R, 2)  # 컴머번드 고무 줄
    return fn
def antenna_fn(i, j, w, h, face, R): return noise(C("141414"), R, 2)

def carrier(kind, pouches="mag", back=True, spray=False, grease=False, y0=1.0, y1=8.5, radio=False):
    """판 방탄복 (플레이트 캐리어): 모서리 깎은 앞판 주머니 · 위쪽 벨크로 패치 · 행정 주머니 · 아래 탄창 플래카드 · 패드 어깨끈(버클) ·
    컴머번드(몰리 끈 · 고무 줄 · 옆 버클) · 등판(끌개 손잡이 · 지퍼 수통 칸)"""
    cf, pf, ff, sf = carrier_fn(kind, spray, grease), pouch_fn(kind, spray, grease), flap_fn(kind), strap_fn(kind)
    out = cut_plate("pf", 3.5, y0, y1, FZ0, FZ1, cf)
    out += [B("velcro", (-1.75, y0 + 1.0, FZ0 - 0.15), (1.75, y0 + 2.25, FZ0), velcro_fn(kind), bev=False)]
    if back:
        out += cut_plate("pb", 3.5, y0, y1 + 0.5, BZ0, BZ1, cf)
        out += [B("drag", (-1.0, y0 - 0.5, BZ1 - 0.25), (1.0, y0 + 0.25, BZ1 + 0.5), handle_fn),
                B("hyd", (-2.5, y0 + 1.75, BZ1), (2.5, y1 - 0.75, BZ1 + 0.5), zip_fn(kind))]
    zb = BZ1 if back else 1.0
    # 패드 어깨끈: 어깨 위 두툼한 패드 + 앞 · 뒤로 내려와 판에 버클
    for s, x0, x1 in (("r", -3.0, -1.25), ("l", 1.25, 3.0)):
        out += [B("sh_pad_" + s, (x0 - 0.1, -0.75, FZ0 + 0.5), (x1 + 0.1, 0.25, zb - 0.5), sf),
                B("sh_f_" + s, (x0, 0.0, FZ0 - 0.2), (x1, y0 + 0.75, FZ1 - 0.1), sf),
                B("bk_f_" + s, (x0 + 0.25, y0 + 0.25, FZ0 - 0.4), (x1 - 0.25, y0 + 0.9, FZ0 - 0.05), buckle_fn, bev=False)]
        if back: out.append(B("sh_b_" + s, (x0, 0.0, BZ0 + 0.1), (x1, y0 + 0.75, BZ1 + 0.2), sf))
    # 컴머번드: 옆구리를 감쌈 (몰리 끈) · 고무 줄 · 옆 버클
    out += [B("cb_r", (-4.5, y1 - 4.5, FZ0 + 0.25), (-3.75, y1 - 0.25, zb), cf), B("cb_l", (3.75, y1 - 4.5, FZ0 + 0.25), (4.5, y1 - 0.25, zb), cf),
            B("el_r", (-4.6, y1 - 3.0, -1.0), (-4.45, y1 - 1.75, 1.0), elastic_fn(kind), bev=False), B("el_l", (4.45, y1 - 3.0, -1.0), (4.6, y1 - 1.75, 1.0), elastic_fn(kind), bev=False),
            B("sbk_r", (-4.7, y1 - 3.75, -2.6), (-4.45, y1 - 3.0, -1.6), buckle_fn, bev=False), B("sbk_l", (4.45, y1 - 3.75, -2.6), (4.7, y1 - 3.0, -1.6), buckle_fn, bev=False)]
    if radio:                                                         # 무전기 주머니 (왼 옆구리) + 짧은 안테나
        out += [B("radio", (4.5, y1 - 4.25, -1.25), (5.5, y1 - 1.0, 0.75), pf), B("ant", (4.85, y1 - 7.0, -0.4), (5.15, y1 - 4.25, -0.1), antenna_fn, bev=False)]
    # 아래 플래카드 (주머니가 붙는 띠) + 주머니
    plc0 = y1 - 3.75
    out.append(B("placard", (-3.5, plc0, FZ0 - 0.5), (3.5, y1 + 0.25, FZ0), cf))
    pz = FZ0 - 0.5
    if pouches == "mag":                                              # 탄창 주머니 셋: 몸통 · 덮개(똑딱이) · 당김 끈
        for k, x0 in enumerate((-3.25, -1.0, 1.25)):
            out += [B("mp%d" % k, (x0, plc0 + 0.25, pz - 1.0), (x0 + 2.0, y1 + 0.25, pz), pf),
                    B("mf%d" % k, (x0 - 0.1, plc0, pz - 1.15), (x0 + 2.1, plc0 + 0.9, pz + 0.05), ff),
                    B("tab%d" % k, (x0 + 0.75, plc0 + 0.9, pz - 1.2), (x0 + 1.25, plc0 + 1.6, pz - 1.1), buckle_fn, bev=False)]
        out.append(B("admin", (-1.75, y0 + 2.5, FZ0 - 0.4), (1.75, plc0 - 0.25, FZ0), zip_fn(kind)))
    elif pouches == "one":
        out += [B("mp0", (-1.0, plc0 + 0.25, pz - 0.75), (1.0, y1 + 0.25, pz), pf), B("mf0", (-1.1, plc0, pz - 0.85), (1.1, plc0 + 0.8, pz + 0.05), ff)]
    elif pouches == "shells":                                         # 산탄 고리 띠 + 빨간 탄 일곱 + 위 행정 주머니
        out += [B("loop", (-3.25, plc0 + 1.0, pz - 0.5), (3.25, plc0 + 2.5, pz), loop_fn)]
        for k in range(7):
            x = -3.0 + k * 0.9
            out.append(B("shell%d" % k, (x, plc0 + 0.0, pz - 0.55), (x + 0.6, plc0 + 2.75, pz - 0.05), shell_fn, bev=False))
        out.append(B("admin", (-1.75, y0 + 2.5, FZ0 - 0.4), (1.75, plc0 - 0.25, FZ0), zip_fn(kind)))
    elif pouches == "tools":                                          # 공구 주머니 (렌치 · 드라이버가 삐죽) + 탄창 주머니 하나
        out += [B("tp", (-3.25, plc0 + 0.25, pz - 1.25), (0.75, y1 + 0.25, pz), toolpouch_fn),
                B("wr", (-2.75, plc0 - 1.5, pz - 0.9), (-2.25, plc0 + 0.5, pz - 0.4), wrench_fn, bev=False),
                B("wr_h", (-3.0, plc0 - 2.0, pz - 1.0), (-2.0, plc0 - 1.25, pz - 0.3), wrench_fn, bev=False),
                B("sd", (-0.5, plc0 - 1.0, pz - 0.85), (0.0, plc0 + 0.5, pz - 0.35), handle_red_fn, bev=False),
                B("mp_r", (1.25, plc0 + 0.25, pz - 1.0), (3.25, y1 + 0.25, pz), pouch_fn(kind, grease=grease)),
                B("mf_r", (1.15, plc0, pz - 1.15), (3.35, plc0 + 0.9, pz + 0.05), ff)]
    return out

def ash_leader():
    out = cut_plate("pf", 3.75, 1.0, 9.0, FZ0, FZ1, jaw_fn, cut=1.25) + cut_plate("pb", 3.75, 1.0, 9.0, BZ0, BZ1, sign_fn, cut=1.25)
    # 입체 이빨: 윗니 7 (아래로) · 아랫니 6 (위로) — 네모 이빨, 송곳니 둘은 길게
    for k in range(7):
        x = -3.0 + k * 0.875; long_ = k in (1, 5)
        out.append(B("ut%d" % k, (x + 0.1, 3.4, FZ0 - 0.4), (x + 0.75, 4.4 + (0.75 if long_ else 0), FZ0), tooth_fn))
    for k in range(6):
        x = -2.6 + k * 0.875
        out.append(B("lt%d" % k, (x + 0.1, 5.5, FZ0 - 0.4), (x + 0.75, 6.3, FZ0), tooth_fn))
    # 아래 끝: 갈아 세운 볼트 송곳니 넷 (굵은 뿌리 + 가는 끝)
    for k, x in enumerate((-3.0, -1.25, 0.75, 2.5)):
        out += [B("fr%d" % k, (x, 9.0, FZ0 - 0.1), (x + 0.75, 10.0, FZ0 + 0.55), bolt_fn), B("ft%d" % k, (x + 0.2, 10.0, FZ0 + 0.05), (x + 0.55, 10.75, FZ0 + 0.4), bolt_fn, bev=False)]
    for k, (x, y) in enumerate(((-3.25, 2.5), (2.5, 2.5), (-3.25, 7.75), (2.5, 7.75))):
        out.append(B("rv%d" % k, (x, y, FZ0 - 0.25), (x + 0.75, y + 0.75, FZ0), bolt_fn))
    # 가슴을 가로지르는 사슬 (고리가 번갈아)
    for k in range(9):
        x = -4.0 + k * 0.9
        if k % 2 == 0: out.append(B("ch%d" % k, (x, 1.6, FZ0 - 0.45), (x + 1.0, 2.15, FZ0 - 0.1), chain_fn, bev=False))
        else: out.append(B("ch%d" % k, (x + 0.2, 1.35, FZ0 - 0.4), (x + 0.75, 2.4, FZ0 - 0.15), chain_fn, bev=False))
    # 타이어 어깨끈 · 덕테이프 옆구리
    for s, x0, x1 in (("r", -3.25, -1.0), ("l", 1.0, 3.25)):
        out.append(B("tr_" + s, (x0, -0.6, FZ0 + 0.1), (x1, 0.4, BZ1 - 0.1), tire_fn))
        out += [B("trf_" + s, (x0, 0.4, FZ0 - 0.15), (x1, 1.4, FZ1), tire_fn), B("trb_" + s, (x0, 0.4, BZ0), (x1, 1.4, BZ1 + 0.15), tire_fn)]
    out += [B("tp_r", (-4.5, 5.0, FZ0 + 0.25), (-3.75, 7.5, BZ1 - 0.25), tape_fn), B("tp_l", (3.75, 5.0, FZ0 + 0.25), (4.5, 7.5, BZ1 - 0.25), tape_fn)]
    return out

def wheel_leader():
    out = cut_plate("pf", 3.75, 1.5, 9.5, FZ0, FZ1, door_fn, cut=1.0) + cut_plate("pb", 3.75, 1.5, 10.0, BZ0, BZ1, door_fn, cut=1.0)
    out += [B("crease", (-3.75, 3.25, FZ0 - 0.25), (3.75, 3.75, FZ0), door_edge_fn),              # 문짝 접힌 선
            B("handle", (1.5, 4.25, FZ0 - 0.3), (3.25, 4.75, FZ0), handle_door_fn)]            # 문 손잡이 홈
    # 휠캡 (가슴 가운데, 겹친 원판) + 휠 너트 다섯
    out += [B("hub_o", (-2.0, 4.5, FZ0 - 0.5), (2.0, 8.5, FZ0), hub_fn), B("hub_i", (-1.25, 5.25, FZ0 - 0.85), (1.25, 7.75, FZ0 - 0.5), hub_fn),
            B("hub_c", (-0.5, 6.0, FZ0 - 1.1), (0.5, 7.0, FZ0 - 0.85), lug_fn)]
    for k in range(5):
        a = -math.pi / 2 + k * 2 * math.pi / 5
        x, y = math.cos(a) * 1.6, 6.5 + math.sin(a) * 1.6
        out.append(B("lug%d" % k, (x - 0.3, y - 0.3, FZ0 - 0.75), (x + 0.3, y + 0.3, FZ0 - 0.45), lug_fn, bev=False))
    for k, (x, y) in enumerate(((-3.4, 2.75), (2.65, 2.75), (-3.4, 8.5), (2.65, 8.5))):
        out.append(B("bolt%d" % k, (x, y, FZ0 - 0.25), (x + 0.75, y + 0.75, FZ0), bolt_fn))
    # 목에 두른 타이어 (네 토막 · 홈)
    out += [B("tire_f", (-4.25, -0.25, -3.5), (4.25, 1.5, -2.25), tire_fn), B("tire_b", (-4.25, -0.25, 2.25), (4.25, 1.5, 3.5), tire_fn),      # 어깨에 얹힌 타이어 (머리 아래로 보이게)
            B("tire_r", (-4.75, -0.25, -3.5), (-3.75, 1.5, 3.5), tire_fn), B("tire_l", (3.75, -0.25, -3.5), (4.75, 1.5, 3.5), tire_fn)]
    out += [B("lt_r", (-4.5, 5.5, FZ0 + 0.25), (-3.75, 7.5, BZ1 - 0.25), leather_fn(True)), B("lt_l", (3.75, 5.5, FZ0 + 0.25), (4.5, 7.5, BZ1 - 0.25), leather_fn(True))]
    return out

FZF0, FZF1 = -2.85, -2.2                                             # 굶주린 송곳니 앞판 (목걸이 −3.02 · 뼈 · 뿔나팔보다 뒤)
def fang_leader():
    out = cut_plate("pf", 3.75, 1.0, 9.5, FZF0, FZF1, leather_fn(True), cut=1.0)
    for r_, y in enumerate((2.5, 4.25, 6.0, 7.75)):                  # 뼈 비늘 네 줄 (줄마다 엇갈림)
        for k in range(4):
            x = -3.4 + k * 1.75 + (0.85 if r_ % 2 else 0)
            if x + 1.4 > 3.6: continue
            out.append(B("bs%d_%d" % (r_, k), (x, y, FZF0 - 0.35), (x + 1.4, y + 0.6, FZF0 + 0.05), bone_fn))
    out += [B("lace_r", (-4.25, 3.0, FZF0 + 0.25), (-3.75, 8.0, 1.0), cord_fn), B("lace_l", (3.75, 3.0, FZF0 + 0.25), (4.25, 8.0, 1.0), cord_fn)]
    return out
def fang_beater():
    out = []
    for k in range(7):                                                # 세로 판자 일곱 (길이 들쭉날쭉) + 묶은 끈 두 줄
        x = -3.5 + k * 1.0; y0 = 1.75 + (0.5 if k % 3 == 1 else 0); y1 = 9.25 - (0.5 if k % 2 else 0)
        out.append(B("sl%d" % k, (x + 0.05, y0, FZF0), (x + 0.95, y1, FZF1), slat_fn))
    out += [B("cord1", (-3.75, 3.0, FZF0 - 0.25), (3.75, 3.5, FZF0 + 0.05), cord_fn, bev=False), B("cord2", (-3.75, 7.25, FZF0 - 0.25), (3.75, 7.75, FZF0 + 0.05), cord_fn, bev=False),
            B("tie_r", (-4.25, 3.0, FZF0 + 0.25), (-3.75, 3.5, 1.0), cord_fn, bev=False), B("tie_l", (3.75, 3.0, FZF0 + 0.25), (4.25, 3.5, 1.0), cord_fn, bev=False)]
    return out
def fang_trapper():
    return cut_plate("pf", 3.0, 2.0, 8.0, FZF0, FZF1, leather_fn(), cut=0.75) + [
        B("str_r", (-2.5, -0.4, FZF0 + 0.1), (-1.5, 2.25, 0.5), leather_fn(True)), B("str_l", (1.5, -0.4, FZF0 + 0.1), (2.5, 2.25, 0.5), leather_fn(True))]
def fang_shooter():
    out = cut_plate("pf", 3.0, 1.5, 8.5, FZF0, FZF1, trapsteel_fn, cut=0.75)
    for k in range(6):                                                # 아래 끝 톱니 (덫 집게 날)
        x = -2.75 + k * 1.0
        out.append(B("tt%d" % k, (x, 8.5, FZF0 + 0.1), (x + 0.5, 9.1, FZF1 - 0.1), jawteeth_fn, bev=False))
    out += [B("cord", (-3.5, 0.75, FZF0 - 0.1), (3.5, 1.4, FZF1), cord_fn, bev=False), B("hole_r", (-2.25, 2.25, FZF0 - 0.05), (-1.75, 2.75, FZF0 + 0.05), handle_fn, bev=False),
            B("hole_l", (1.75, 2.25, FZF0 - 0.05), (2.25, 2.75, FZF0 + 0.05), handle_fn, bev=False)]
    return out

def vigil_follower():
    """비질리아 신도: 로브 속 검은 판 방탄복 · 탄창 주머니 셋(PK-9) · 행정 주머니 · 무전기"""
    return carrier("black", "mag", radio=True)
def ring_fn(i, j, w, h, face, R): return C("8a8a84") if (i + j) % 2 else C("5a5a56")
def vigil_boss():
    """비질리아 보스: 판 방탄복 + 목 보호대 + 옆구리 판 + 가슴 폭발물 주머니 둘(덮개 · 당김 고리 — 혼자 남으면 꺼내 던짐) + 행정 주머니"""
    cf = carrier_fn("black")
    out = carrier("black", None)
    out += [B("throat", (-2.5, -0.75, -3.4), (2.5, 1.0, -2.25), cf),
            B("side_r", (-4.75, 3.5, -1.75), (-4.25, 8.0, 1.75), cf), B("side_l", (4.25, 3.5, -1.75), (4.75, 8.0, 1.75), cf)]
    for k, x0 in enumerate((-3.0, 0.75)):
        out += [B("ex%d" % k, (x0, 4.75, -4.5), (x0 + 2.25, 8.75, -3.0), pouch_fn("black")),
                B("exf%d" % k, (x0 - 0.1, 4.5, -4.65), (x0 + 2.35, 5.5, -2.95), flap_fn("black")),
                B("exr%d" % k, (x0 + 0.75, 5.5, -4.75), (x0 + 1.5, 6.25, -4.5), ring_fn)]
    out.append(B("admin", (-1.75, 2.5, -3.4), (1.75, 4.5, -3.0), zip_fn("black")))
    return out

ARMORS = [
    ("ash_leader", "잿빛 이빨", ["GANG_LEADER"], 0.75, True, "steel", "우두머리 — 상징 흉갑: 표지판 철판 · 입체 이빨 두 줄(송곳니 둘) · 볼트 송곳니 · 가슴 사슬 · 타이어 어깨끈", ash_leader()),
    ("ash_gunner", "잿빛 이빨", ["GANG_GUNNER"], 0.65, True, "steel", "총잡이 — 판 방탄복(검정 + 잿빛 스프레이) · 탄창 주머니 셋 · 행정 주머니 · 무전기", carrier("ash", "mag", spray=True, radio=True)),
    ("ash_rusher", "잿빛 이빨", ["GANG_RUSHER"], 0.70, True, "steel", "돌격조 — 판 방탄복 + 옆구리 판 · 가슴 산탄 고리 (빨간 탄 일곱)",
     carrier("ash", "shells", spray=True) + [B("side_r", (-4.75, 3.5, -1.75), (-4.25, 8.0, 1.75), carrier_fn("ash", True)), B("side_l", (4.25, 3.5, -1.75), (4.75, 8.0, 1.75), carrier_fn("ash", True))]),
    ("ash_melee", "잿빛 이빨", ["GANG_MELEE"], 0.55, True, "steel", "근접 — 주머니 없는 가벼운 판 방탄복 · 덕테이프로 감은 컴머번드",
     carrier("ash", None, spray=True, y0=1.5, y1=7.5) + [B("tw_r", (-4.6, 5.0, -2.9), (-3.65, 5.75, 2.9), tape_fn), B("tw_l", (3.65, 5.0, -2.9), (4.6, 5.75, 2.9), tape_fn)]),
    ("wheel_leader", "녹슨 바퀴", ["WHEEL_LEADER"], 0.75, True, "steel", "대장 — 상징 흉갑: 차 문짝 철판(접힌 선 · 손잡이 홈) · 가슴 휠캡 · 휠 너트 다섯 · 목에 두른 타이어", wheel_leader()),
    ("wheel_gunner", "녹슨 바퀴", ["WHEEL_GUNNER"], 0.65, True, "steel", "총잡이 — 판 방탄복(코요테색 · 기름때) · 탄창 주머니 셋 · 행정 주머니 · 무전기", carrier("wheel", "mag", grease=True, radio=True)),
    ("wheel_tool", "녹슨 바퀴", ["WHEEL_TOOL"], 0.60, True, "steel", "정비공 — 판 방탄복 · 공구 주머니(렌치 · 드라이버) · 탄창 주머니 하나", carrier("wheel", "tools", grease=True)),
    ("wheel_sniper", "녹슨 바퀴", ["WHEEL_SNIPER"], 0.60, True, "steel", "저격수 — 올리브 저자세 판 방탄복(번쩍이는 것 없음) · 주머니 하나 · 무전기", carrier("olive", "one", y0=1.5, y1=7.5, radio=True)),
    ("fang_leader", "굶주린 송곳니", ["FANG_LEADER"], 0.35, False, "leather", "우두머리 — 끓여 굳힌 가죽 흉갑 · 엇갈린 뼈 비늘 네 줄 · 옆구리 끈 (목걸이 · 뿔나팔은 위에)", fang_leader()),
    ("fang_beater", "굶주린 송곳니", ["FANG_BEATER"], 0.25, False, "wood", "몰이꾼 — 들쭉날쭉한 나무 판자 일곱을 끈 두 줄로 엮은 조끼", fang_beater()),
    ("fang_trapper", "굶주린 송곳니", ["FANG_TRAPPER"], 0.15, False, "leather", "덫꾼 — 꿰맨 가죽 앞판 · 가죽 어깨끈 (풀잎 덮개 아래)", fang_trapper()),
    ("fang_shooter", "굶주린 송곳니", ["FANG_SHOOTER"], 0.30, False, "steel", "사수 — 펴서 두드린 덫 철판 (아래 끝에 집게 톱니 · 끈 구멍)", fang_shooter()),
    ("vigil_boss", "비질리아", ["VIGIL_PRIEST"], 0.80, True, "steel", "보스 — 로브 속 검은 판 방탄복 · 목 보호대 · 옆구리 판 · 가슴 폭발물 주머니 둘", vigil_boss()),
    ("vigil_follower", "비질리아", ["VIGIL_GUIDE", "VIGIL_KEEPER", "VIGIL_FOLLOWER"], 0.75, True, "steel", "신도 — 로브 속 검은 판 방탄복 · 탄창 주머니 셋 · 행정 주머니 · 무전기", vigil_follower()),
]
# 입지 않는 사람: 잿빛 이빨 미끼(생존자인 척) · 까마귀 우편(싸우지 않음)

# ---------------------------------------------------------------- 미리보기 렌더 (스킨 + 덧붙는 상자 + 반 픽셀 갑옷)
def render(sk, bx, armor, view, S=8, pad=16, skin=True):
    R = random.Random(3); q = []
    def add(f, t, imf):
        (x0, y0, z0), (x1, y1, z1) = f, t
        if view == "front": q.append((z0, x0, y0, x1, y1, imf("front")))
        elif view == "back": q.append((-z1, -x1, y0, -x0, y1, imf("back")))
        else: q.append((x0, -z1, y0, -z0, y1, imf("right")))
    if skin:
        for f, t, (u, v), (w, h, d), inf in A.PARTS:
            add(tuple(a - inf for a in f), tuple(b + inf for b in t), lambda face, u=u, v=v, w=w, h=h, d=d: A.uvface(sk, u, v, w, h, d, face))
        for name, f, t, fn in bx:
            w, h, d = (abs(t[i] - f[i]) for i in range(3))
            add(f, t, lambda face, fn=fn, w=w, h=h, d=d: fn(max(1, round(w if face in ("front", "back") else d)), max(1, round(h)), face, R).convert("RGBA"))
    for name, bone, f, t, fn in armor:
        w, h, d = (abs(t[i] - f[i]) for i in range(3))
        add(f, t, lambda face, fn=fn, w=w, h=h, d=d: fn(max(1, round((w if face in ("front", "back") else d) * K)), max(1, round(h * K)), face, R))
    Wd, Hd = 26 * S + 2 * pad, 34 * S + 2 * pad
    out = Image.new("RGBA", (Wd, Hd), (0, 0, 0, 0)); ox, oy = Wd // 2, pad + 10 * S
    for _, x0, y0, x1, y1, im in sorted(q, key=lambda e: -e[0]):
        w = max(1, round((x1 - x0) * S)); h = max(1, round((y1 - y0) * S))
        out.alpha_composite(im.resize((w, h), Image.NEAREST), (round(ox + x0 * S), round(oy + y0 * S)))
    return out

PREVIEW = [(A, "leader", "ash_leader"), (A, "gunner_a", "ash_gunner"), (A, "rusher", "ash_rusher"), (A, "gunner_d", "ash_melee"), (A, "decoy", None),
           (W, "leader", "wheel_leader"), (W, "gunner_a", "wheel_gunner"), (W, "tool_a", "wheel_tool"), (W, "sniper", "wheel_sniper"),
           (F, "leader", "fang_leader"), (F, "beater_a", "fang_beater"), (F, "trapper_a", "fang_trapper"), (F, "shooter", "fang_shooter")]
SEED = {A: "", W: "rw_", F: "hf_"}
def person(mod, key):
    p = mod.PEOPLE[key]
    return mod.build(p, A.D_seed(SEED[mod] + key)), mod.boxes(p)
def wrap(s, n):
    out, line = [], ""
    for w_ in s.split(" "):
        if len(line) + len(w_) + 1 > n and line: out.append(line); line = w_
        else: line = (line + " " + w_).strip()
    if line: out.append(line)
    return out

def sheet(out):
    byid = {a[0]: a for a in ARMORS}
    groups = [("잿빛 이빨 — 졸개: 빼앗은 판 방탄복 (검정 + 잿빛 스프레이) · 우두머리: 상징 흉갑 (큰 턱)", PREVIEW[0:5]),
              ("녹슨 바퀴 — 졸개: 판 방탄복 (코요테색 · 기름때) · 대장: 상징 흉갑 (차 문짝 · 휠캡 · 목 타이어)", PREVIEW[5:9]),
              ("굶주린 송곳니 — 굳힌 가죽 · 뼈 비늘 · 나무 판자 · 덫 철판 (앞만)", PREVIEW[9:13])]
    S = 8
    cw, ch = 26 * S + 32, 34 * S + 32
    W_ = 5 * (cw * 2 + 10) + 40; H_ = 60 + len(groups) * (ch + 120)
    im = Image.new("RGB", (W_, H_), (33, 35, 41)); d = ImageDraw.Draw(im)
    d.text((20, 14), "갱단 방탄복 (2판: 반 픽셀 모델) — 졸개는 진짜 판 방탄복, 우두머리는 갱단 상징 갑옷  ·  왼쪽 정면 · 오른쪽 후면", font=A.font(22), fill=(236, 220, 190))
    y = 60
    for title, rows in groups:
        d.text((20, y), title, font=A.font(18), fill=(230, 200, 140)); y += 28
        for i, (mod, key, aid) in enumerate(rows):
            sk, bx = person(mod, key)
            ab = byid[aid][7] if aid else []
            f = render(sk, bx, ab, "front", S); b = render(sk, bx, ab, "back", S)
            x = 20 + i * (cw * 2 + 10)
            im.paste(f, (x, y - 30), f); im.paste(b, (x + cw - 20, y - 30), b)
            if aid:
                a = byid[aid]; head, _, rest = a[6].partition(" — ")
                d.text((x + cw, y + ch - 40), "%s · 막음 %d%%%s" % (head, round(a[3] * 100), "" if a[4] else " (앞만)"), font=A.font(15), fill=(230, 230, 235), anchor="mt")
                for k2, ln in enumerate(wrap(rest, 30)): d.text((x + cw, y + ch - 18 + k2 * 18), ln, font=A.font(13, False), fill=(165, 168, 175), anchor="mt")
            else:
                d.text((x + cw, y + ch - 40), "미끼 — 입지 않음 (생존자인 척)", font=A.font(15), fill=(230, 230, 235), anchor="mt")
        y += ch + 92
    im.save(os.path.join(out, "gang_armor_sheet.png"))

def close(out):
    """갑옷만 크게 (정면 · 옆 · 뒤) — 모델 디테일 확인용"""
    S = 30
    cells = []
    for a in ARMORS:
        cells.append([render(None, [], a[7], v, S=S, pad=8, skin=False).crop((S * 6, S * 7, S * 20, S * 22)) for v in ("front", "right", "back")] + [a])
    cw, ch = cells[0][0].width, cells[0][0].height
    cols = 4
    W_ = cols * (cw * 3 + 30) + 30; H_ = ((len(cells) + cols - 1) // cols) * (ch + 60) + 60
    im = Image.new("RGB", (W_, H_), (40, 42, 48)); d = ImageDraw.Draw(im)
    d.text((20, 14), "갑옷만 크게 — 정면 · 옆(오른쪽) · 후면 (반 픽셀 모델)", font=A.font(22), fill=(236, 220, 190))
    for n, c in enumerate(cells):
        x = 20 + (n % cols) * (cw * 3 + 30); y = 56 + (n // cols) * (ch + 60)
        for k in range(3): im.paste(c[k], (x + k * cw, y), c[k])
        d.text((x + cw * 1.5, y + ch + 6), c[3][1] + " " + c[3][6].split(" — ")[0], font=A.font(16), fill=(230, 230, 235), anchor="mt")
    im.save(os.path.join(out, "gang_armor_close.png"))

# ---------------------------------------------------------------- 게임: 아틀라스(256, 모델 단위 = 반 픽셀) · Java
def build_game():
    R = random.Random(21)
    AW = AH = 256
    atlas = Image.new("RGBA", (AW, AH), (0, 0, 0, 0))
    boxes = []
    for ai, a in enumerate(ARMORS):
        for (n, b, f, t, fn) in a[7]: boxes.append((ai, "%s_%s" % (a[0], n), f, t, fn))
    names = [b[1] for b in boxes]; assert len(names) == len(set(names)), "이름 겹침"
    uv, dims = {}, {}
    x = y = shelf = 0
    for ai, name, f, t, fn in sorted(boxes, key=lambda b: -((b[3][1] - b[2][1]) + (b[3][2] - b[2][2]))):
        w, h, dd = (max(1, round(abs(t[i] - f[i]) * K)) for i in range(3))
        dims[name] = (w, h, dd)
        nw, nh = 2 * (dd + w), dd + h
        if x + nw > AW: x, y, shelf = 0, y + shelf, 0
        assert y + nh <= AH, "아틀라스 넘침"
        uv[name] = (x, y)
        for face, (fx, fy, fw, fh) in A.face_rects(x, y, w, h, dd).items():
            atlas.paste(fn(fw, fh, face, R).convert("RGBA"), (fx, fy))
        x += nw; shelf = max(shelf, nh)
    atlas.save(os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/gang/armor.png"))
    def fl(v): return ("%.2f" % v).rstrip("0").rstrip(".") + "F"
    defs, idx = [], []
    for ai, name, f, t, fn in boxes:
        w, h, dd = dims[name]; u, v = uv[name]
        cx, cy, cz = ((f[i] + t[i]) / 2 * K for i in range(3))
        defs.append('        body.addOrReplaceChild("%s", CubeListBuilder.create().texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d), PartPose.ZERO);'
                    % (name, u, v, fl(cx - w / 2), fl(cy - h / 2), fl(cz - dd / 2), w, h, dd))
        idx.append('{"%s", "%d"}' % (name, ai))
    layer = open(os.path.join(HERE, "gang_armor_layer.java.txt"), encoding="utf-8").read().replace("%DEFS%", "\n".join(defs)).replace("%IDX%", ",\n            ".join(idx))
    open(os.path.join(ROOT, "src/main/java/com/example/encroach/client/npc/GangArmorLayer.java"), "w", encoding="utf-8").write(layer)
    cases, prot, back, mat = [], [], [], []
    for ai, a in enumerate(ARMORS):
        cases.append("            case %s -> %d;   // %s" % (", ".join(a[2]), ai, a[6].split(" — ")[0] + " · " + a[1]))
        prot.append("%.2fF" % a[3]); back.append("true" if a[4] else "false"); mat.append('"%s"' % a[5])
    ga = open(os.path.join(HERE, "gang_armor_table.java.txt"), encoding="utf-8").read().replace("%CASES%", "\n".join(cases)).replace("%PROT%", ", ".join(prot)).replace("%BACK%", ", ".join(back)).replace("%MAT%", ", ".join(mat))
    open(os.path.join(ROOT, "src/main/java/com/example/encroach/entity/npc/GangArmor.java"), "w", encoding="utf-8").write(ga)
    return len(boxes)

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    os.makedirs(out, exist_ok=True)
    sheet(out); close(out)
    n = build_game() if "--game" in sys.argv else 0
    print("ok", len(ARMORS), "armors", n, "boxes")

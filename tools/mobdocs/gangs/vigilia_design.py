"""비질리아 Vigilia (종말 이교도) 2판 (12/12) — 콘셉트 스킨(64×64 사람 스킨) + 덧붙는 상자(검은 로브 자락 · 보스 후드 · 신도 할로윈 가면 7종 ·
어깨 망토 · 목 종 · 꺼 둔 큰 초 · 허리 피 병 · 칼집) + 3면도, 우리 · 제단 · 피 병 · 쉼터 팻말 · 흰 천 걸개 소품 그림. 굶주린 송곳니(fang_design.py)와 같은 형식.
가상 디자인: 실제 종교 복식(수도복 두건 · 사제복 깃 · 성의 문양) · 십자 · 별 · 초승달 · 눈 모양 기호 · 경전 문구 · 해골 장식 없음.
계급 = 로브 소매의 붉은 천 줄 수 (신도 1 · 사슬지기 2 · 사제 3). 물린 자국 = 거무스름한 핏줄이 번진 반달 자국.
python3 tools/mobdocs/gangs/vigilia_design.py <출력폴더>"""
import random, sys, os, math
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from ash_teeth_design import C, sh, face_rects, Skin, D_seed, tex_flat, tex_tin, render, font, RUBBER, RUBBER_L, TAPE, TAPE_D
import fang_design as FD

# 2판: 모두 검은 로브. 키 이름은 모델 묶음 이름 그대로 두고 색만 바꿈
#  white = 가장 짙은 검정 · ash = 숯 검정 · beige = 갈색빛 검정
ROBE = {"white": C("18181a"), "ash": C("242424"), "beige": C("221f1b")}
BURLAP, BURLAP_D = C("3a3024"), C("2c241a")
STRIPE, STRIPE_D = C("8a2a22"), C("6a1e18")
BLOOD, BLOOD_D, VEIN = C("5e1a16"), C("3e100e"), C("4a3a4a")
WAX, WAX_D, FLAME, FLAME_C = C("9a9280"), C("6e6858"), C("f0b040"), C("fff0b0")   # 그을린 초 (꺼 둠)
SOOT, ROPE_C, ROPE_D = C("2e2a26"), C("4a4232"), C("34302a")          # 끈도 어둡게 (검은 로브)
GLASS, GLASS_D = C("9ab4b0"), C("6a8480")
BELL, BELL_D = C("8a7440"), C("5e4e2a")
STEEL, STEEL_D, RUST = C("6a6c6e"), C("46484a"), C("7a4428")
WOOD, WOOD_D = C("6a5034"), C("4e3a26")
SANDAL = C("3a2e24")

def robe_px(base, i, j, R, hem_rows=0, h=12):
    """헤진 검은 로브 천: 세로 주름(3칸마다 접힌 곳은 살짝 밝게 · 골은 어둡게) · 아래로 갈수록 흙먼지"""
    c = sh(base, 1.38) if i % 3 == 0 else sh(base, 0.78) if i % 3 == 2 else base
    if R.random() < 0.08: c = sh(c, 0.9)
    if hem_rows and j >= h - hem_rows:
        k = (j - (h - hem_rows) + 1) / hem_rows
        if R.random() < 0.35 + 0.4 * k: c = tuple(int(a * (1 - 0.4 * k) + b * 0.4 * k) for a, b in zip(c, SOOT))
    d = R.randint(-4, 4)
    return tuple(max(0, min(255, v + d)) for v in c)

def bite(S, x, y, w, h, big=False):
    """물린 자국: 반달 모양 두 줄 이빨 자국(마른 피) + 둘레로 번진 거무스름한 핏줄"""
    cx, cy = x + w // 2, y + h // 2
    for i in range(-2, 3):
        for (yy, c) in ((cy - 1, BLOOD), (cy + 1, BLOOD_D)):
            if x <= cx + i < x + w and y <= yy < y + h and (i % 2 == 0 or big): S.put(cx + i, yy, c)
    for (dx, dy) in ((-3, -2), (3, -2), (-3, 2), (2, 3), (-1, -3), (4, 0)):
        if x <= cx + dx < x + w and y <= cy + dy < y + h and S.R.random() < 0.8: S.put(cx + dx, cy + dy, VEIN)

SHADOW, EYE_GLOW = C("0c0b0d"), C("8a7a6a")
# 가면 색 — 모두 검정 계열 (12/12: 검은 가면 · 호박 가면은 뺌)
BLK, BLK_L, BLK_D, BLK_G = C("16161a"), C("2c2c34"), C("0a0a0c"), C("44444f")      # 검은 가죽 · 칠: 바탕 · 밝은 면 · 그늘 · 윤기
LENS, LENS_L, RIM = C("1e2a2c"), C("4a6266"), C("3a3a40")                            # 새 부리 가면 연기 낀 유리 눈 · 테
PUMPKIN, PUMPKIN_D, PUMPKIN_L, STEM = C("d8701c"), C("a44e12"), C("f09038"), C("4e5a26")
THREAD, THREAD_L = C("8a8478"), C("b8b0a0")                                          # 검은 자루의 옅은 실땀
CAT_EYE, WHISKER = C("e8c830"), C("bcb8b0")
HOLE = C("050506")
ROPE_BLK = C("2a2622")

def draw_mask(S, kind, H, HT, R):
    """할로윈 가면 — 검정 계열 (가상 디자인, 유명 공포 영화 · 게임 가면을 따라 하지 않음). 머리 전체를 덮는 가면은 모자 층 다섯 면, 얼굴 가면은 앞면만 (+ 덧붙는 상자)."""
    hx, hy, _, _ = HT["front"]
    def fill(faces=("front", "right", "left", "back", "top"), fn=None):
        for k in faces:
            x, y, w, h = HT[k]
            for j in range(h):
                for i in range(w):
                    c = fn(i, j, k)
                    if c is not None: S.put(x + i, y + j, c)
    leather = lambda i, j, k: BLK_L if (k == "top" or j == 0) else BLK_D if (i in (0, 7) and k == "front") else BLK
    if kind == "beak":                                                                    # 검은 새 부리 (역병 의사): 머리 전체를 감싼 검은 가죽 두건 · 둥근 유리 눈 · 이마 끈 (부리는 상자)
        fill(fn=lambda i, j, k: BLK_L if k == "top" or j == 0 else BLK_D if (k == "back" and i in (3, 4)) else BLK)   # 뒤 가운데 꿰맨 솔기
        for cx in (2, 5):
            for (a, b2) in ((-1, 0), (0, 0), (-1, 1), (0, 1)): S.put(hx + cx + a + (1 if cx == 5 else 0), hy + 2 + b2, LENS)
        S.put(hx + 1, hy + 2, LENS_L); S.put(hx + 5, hy + 2, LENS_L)                          # 유리 반짝
        for i in (0, 3, 4, 7): S.put(hx + i, hy + 2, RIM); S.put(hx + i, hy + 3, RIM)       # 눈 테
        for i in range(8): S.put(hx + i, hy + 1, ROPE_BLK)                                  # 이마 끈
    elif kind == "shadow":                                                                # 검은 그림자 가면: 매끈한 검은 칠 · 깊게 꺼진 눈구멍 · 가는 세로 입 틈
        fill(fn=lambda i, j, k: BLK_G if k == "front" and (i, j) in ((2, 0), (3, 0), (4, 1)) else BLK_L if (j == 0 or k == "top") else BLK)   # 머리 전체를 덮는 매끈한 검은 칠
        for (i, j) in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4), (2, 2), (5, 2)): S.put(hx + i, hy + j, HOLE)
        for j in (5, 6, 7): S.put(hx + 3, hy + j, HOLE) if j != 7 else None
        S.put(hx + 4, hy + 6, BLK_D)
    elif kind == "cat":                                                                   # 검은 고양이 반가면 · 노란 세로 눈 · 수염
        fill(faces=("front",), fn=lambda i, j, k: (BLK_L if j == 0 else BLK) if j < 5 else None)
        for cx in (2, 5): S.put(hx + cx, hy + 2, CAT_EYE); S.put(hx + cx, hy + 3, CAT_EYE)
        S.put(hx + 3, hy + 4, C("6a3a44")); S.put(hx + 4, hy + 4, C("6a3a44"))
        for i in (0, 1): S.put(hx + i, hy + 5, WHISKER); S.put(hx + 7 - i, hy + 5, WHISKER)
    elif kind == "sack":                                                                  # 검은 자루: 검게 물들인 삼베 · 옅은 실로 꿰맨 X 눈 · 꿰맨 입
        fill(fn=lambda i, j, k: BLK_L if (i * 3 + j * 5) % 11 == 0 else BLK)
        for (i, j) in ((1, 2), (3, 2), (2, 3), (1, 4), (3, 4), (4, 2), (6, 2), (5, 3), (4, 4), (6, 4)): S.put(hx + i, hy + j, THREAD)
        for i in range(1, 7): S.put(hx + i, hy + 6 - (1 if i in (1, 6) else 0), THREAD)
        for i in (2, 4, 6): S.put(hx + i - 1, hy + 7, THREAD)
    elif kind == "doll":                                                                  # 검은 도자기 인형: 윤나는 검은 얼굴 · 흰 금 · 그린 속눈썹 (머리카락은 보임)
        fill(faces=("front",), fn=lambda i, j, k: BLK_G if (i, j) in ((1, 1), (2, 1), (5, 1)) else BLK)
        for i in (2, 5): S.put(hx + i, hy + 3, C("c8c4bc")); S.put(hx + i, hy + 4, HOLE)
        for i in (1, 6): S.put(hx + i, hy + 2, C("6a6a74"))
        S.put(hx + 3, hy + 6, C("5a1a22")); S.put(hx + 4, hy + 6, C("5a1a22"))             # 검붉은 작은 입
        for (i, j) in ((5, 0), (5, 1), (6, 2), (6, 3), (7, 4)): S.put(hx + i, hy + j, C("a8a4a0"))   # 금
    elif kind == "ghost":                                                                 # 검은 천 유령: 검은 천을 뒤집어씀 · 구멍 눈 (안쪽 희미하게 밝음)
        fill(fn=lambda i, j, k: BLK_L if (i + j * 3) % 6 == 0 else BLK)
        for (i, j) in ((1, 2), (2, 2), (1, 3), (2, 3), (5, 2), (6, 2), (5, 3), (6, 3)): S.put(hx + i, hy + j, C("4a4a52"))
        for (i, j) in ((1, 4), (6, 4)): S.put(hx + i, hy + j, C("3a3a42"))


def build(p, seed):
    S = Skin(seed); R = S.R
    skin, skin_d, hair = p["skin"], sh(p["skin"], 0.8), p["hair"]
    robe = ROBE[p["robe"]]
    # ---------------- 머리
    H = face_rects(0, 0, 8, 8, 8)
    for k, (x, y, w, h) in H.items(): S.rect(x, y, w, h, skin, 4)
    hl = p.get("hair_len", 2)
    for k in ("top", "back", "right", "left"):
        x, y, w, h = H[k]
        S.rect(x, y, w, h if k == "top" else 7 if k == "back" else hl + 2, hair, 3)
    fx, fy, _, _ = H["front"]
    S.rect(fx, fy, 8, hl, hair, 3)
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 4, (214, 208, 196))
    for i in (2, 5): S.put(fx + i, fy + 4, p.get("eye", C("2a221c")))
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 3, sh(hair, 1.05))
    S.put(fx + 3, fy + 5, skin_d); S.put(fx + 4, fy + 5, skin_d)
    for i in range(3, 5): S.put(fx + i, fy + 7, C("6a4234") if p.get("smile") else C("4e3226"))
    if p.get("smile"): S.put(fx + 2, fy + 6, C("6a4234")); S.put(fx + 5, fy + 6, C("6a4234"))     # 인도자: 부드러운 웃음
    if p.get("tired"):                                                                   # 눈 밑 그늘 (밤샘)
        for i in (1, 2, 5, 6): S.put(fx + i, fy + 5, sh(skin, 0.82))
    if p.get("neck_bite"):
        x, y, w, h = H["left"]; bite(S, x, y + 3, w, 5)
    # ---------------- 모자 층: 보스 = 깊은 후드 (얼굴은 그늘, 눈빛만 희미하게) / 신도 = 할로윈 가면 (가면마다 draw_mask)
    HT = face_rects(32, 0, 8, 8, 8)
    hx, hy, _, _ = HT["front"]
    if p.get("hood"):                                                                    # 보스: 얼굴은 깊은 그늘 · 희미한 눈빛 (후드는 로브 치장 모델이 씌움)
        fx0, fy0, _, _ = H["front"]
        for j in range(8):
            for i in range(8): S.put(fx0 + i, fy0 + j, S.jit(SHADOW, 2))
        for i in (2, 5): S.put(fx0 + i, fy0 + 4, EYE_GLOW)
        for i in (1, 6): S.put(fx0 + i, fy0 + 4, sh(EYE_GLOW, 0.45))
    # 신도 가면은 3D 모델 (vigilia_masks.py → VigiliaRobeLayer). 스킨 머리는 가면 아래 검은 두건(발라클라바) — 가면 모서리 사이로 맨살이 비치지 않게
    if p.get("mask"):
        for k, (x, y, w, h) in H.items():
            for j in range(h):
                for i in range(w): S.put(x + i, y + j, C("121216") if (i + j) % 5 else C("18181d"))
    # ================= 스킨 = 검은 옷 (셔츠 · 바지 · 장갑 · 장화). 로브는 '로브 치장' 모델(vigilia_robe.py), 방탄복은 gang_armor.py =================
    CL, CL_L, CL_D, BOOT, GLOVE = C("1e1e21"), C("2c2c30"), C("141416"), C("24201c"), C("18181a")
    B = face_rects(16, 16, 8, 12, 4)                                                      # 검은 셔츠: 깃 · 단추 줄 · 옆 솔기
    for k, (x, y, w, h) in B.items():
        for j in range(h):
            for i in range(w): S.put(x + i, y + j, S.jit(CL_D if k in ("right", "left") and i == 0 else CL, 2))
    bx0, by0, _, _ = B["front"]
    for i in (2, 3, 4, 5): S.put(bx0 + i, by0, CL_L)                                      # 깃
    for j in range(1, 12, 2): S.put(bx0 + 4, by0 + j, CL_L)                               # 단추
    if p.get("chest_blood"):
        for (dx, dy) in ((5, 3), (6, 4), (5, 5), (6, 6)): S.put(bx0 + dx, by0 + dy, BLOOD)
    rank = p.get("rank", 1)
    def arm(u, v, ou, ov, side):
        A = face_rects(u, v, 4, 12, 4); O = face_rects(ou, ov, 4, 12, 4)
        bare = p.get("bare_arm") == side
        for k, (x, y, w, h) in A.items():                                                 # 바탕: 검은 소매 · 장갑 (걷은 팔은 아래팔 맨살 + 물린 자국)
            if k == "top": S.rect(x, y, w, h, CL, 2); continue
            if k == "bottom": S.rect(x, y, w, h, GLOVE, 2); continue
            for j in range(h):
                for i in range(w):
                    c = GLOVE if j >= 10 else (S.jit(skin, 4) if bare and j >= 6 else S.jit(CL, 2))
                    S.put(x + i, y + j, c)
            if bare:
                S.rect(x, y + 5, w, 1, CL_L, 1)                                            # 걷어 올린 소매 끝
                if k in ("front", "left" if side == "l" else "right"): bite(S, x, y + 6, w, 4)
    arm(40, 16, 40, 32, "r"); arm(32, 48, 48, 48, "l")
    def leg(u, v, ou, ov):
        L = face_rects(u, v, 4, 12, 4); O = face_rects(ou, ov, 4, 12, 4)
        for k, (x, y, w, h) in L.items():                                                 # 바탕: 검은 바지 · 장화
            if k == "top": S.rect(x, y, w, h, CL_D, 2); continue
            if k == "bottom": S.rect(x, y, w, h, BOOT, 2); continue
            for j in range(h):
                for i in range(w): S.put(x + i, y + j, S.jit(BOOT if j >= 9 else CL_D if i == 0 and k in ("right", "left") else CL, 2))
            S.rect(x, y + 9, w, 1, sh(BOOT, 1.4), 1)                                        # 장화 목
    leg(0, 16, 0, 32); leg(16, 48, 0, 48)
    return S.img

# ---------------------------------------------------------------- 덧붙는 상자 텍스처
def tex_robe(base, hem=True):
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        for j in range(h):
            for i in range(w): im.putpixel((i, j), robe_px(base, i, j, R, hem_rows=3 if hem else 0, h=h) + (255,))
        if hem and h >= 4:
            for i in range(w):
                for t in range(R.randint(0, 3) if i % 2 else R.randint(0, 1)): im.putpixel((i, h - 1 - t), (0, 0, 0, 0))   # 들쭉날쭉한 해진 끝
        return im
    return f
def tex_cloth_hem(base):
    """늘어진 천 끝 (아랫단 들쭉날쭉, 밑면 없음)"""
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        if face == "bottom": return im
        for i in range(w):
            ln = h if face == "top" else max(1, h - R.randint(0, 2))
            for j in range(ln):
                c = sh(base, 0.9) if (i + j) % 5 == 0 else base
                im.putpixel((i, j), tuple(max(0, min(255, v + R.randint(-4, 4))) for v in c) + (255,))
        return im
    return f
def tex_stripe_robe(base, rank):
    def f(w, h, face, R):
        im = tex_robe(base, False)(w, h, face, R)
        for r in range(rank):
            for i in range(w): im.putpixel((i, min(h - 1, 1 + r * 2)), STRIPE + (255,))
        return im
    return f
def tex_wax(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), WAX_D if (i == 0 and R.random() < 0.5) or R.random() < 0.1 else WAX)
    return im
def tex_flame(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), (FLAME_C if j >= h - 1 and w > 1 else FLAME) + (255,))
    return im
def tex_bottle(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w):
            if j < max(1, h // 4): c = GLASS
            else: c = C("7a1a16") if (i + j) % 3 else C("9a2a22")
            if i == 0 and j > 0: c = sh(c, 1.25)                                           # 유리 반사
            im.putpixel((i, j), c + (235,))
    return im
def tex_bell(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), BELL_D if j == h - 1 or R.random() < 0.2 else BELL)
    return im
def tex_chain(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), RUST if R.random() < 0.2 else STEEL if (i + j) % 2 else STEEL_D)
    return im

def boxes(p):
    """덧붙는 상자 (1px) — 가면 덧붙이 · 피 병 · 칼집 · 목 종 · 큰 초. 로브(실크 치장) · 보스 후드 · 방탄복은 따로 된 반 픽셀 모델."""
    out = []
    for i in range(p.get("bottles", 0)):                                                 # 실크 허리띠에 매단 피 병 (로브 바깥)
        x = 1.0 + i * 1.5
        out += [(f"bottle{i}", (x, 9.5, -4.4), (x + 1.0, 12.0, -3.9), tex_bottle)]
    if p.get("sheath"): out.append(("sheath", (5.75, 8.5, -1.75), (6.5, 14.0, 0.25), tex_flat(C("2a241e"), 3)))   # 칼집 (로브 옆)
    if p.get("bell"):
        out += [("bell", (-0.75, 2.5, -4.6), (0.75, 4.25, -3.6), tex_bell), ("bell_cord", (-0.25, 0.5, -3.8), (0.25, 2.5, -3.4), tex_flat(ROPE_D, 3))]
    if p.get("candle"):                                                                  # 오른손 큰 초 (꺼 둠)
        out += [("candle", (-7.0, 4.5, -4.5), (-5.5, 11.0, -3.0), tex_wax), ("wick", (-6.4, 3.75, -3.9), (-6.1, 4.5, -3.6), tex_flat(SOOT, 2))]
    return out

def tex_shadow_rim(w, h, face, R):
    """그림자 가면 테: 얼굴 앞으로 살짝 솟은 검은 칠 테 (가운데는 비어 얼굴 가면이 보임)"""
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w):
            if face != "front" or i in (0, w - 1) or j in (0, h - 1): im.putpixel((i, j), (BLK_L if j == 0 else BLK) + (255,))
    return im

SKIN_L, SKIN_M, SKIN_D, SKIN_P = C("c89a78"), C("b07f5e"), C("7a5238"), C("d4b49a")
HAIR_B, HAIR_D, HAIR_G, HAIR_W = C("2a221c"), C("3e2e22"), C("5a5650"), C("a8a49c")
PEOPLE = {
    "priest": dict(title="보스 (사제) — 실크 후드 속 그늘진 얼굴 · 희미한 눈빛 · 목 종 · 꺼 둔 큰 초 · 피 병 하나", skin=SKIN_P, hair=HAIR_W,
                   robe="white", hood=True, bell=True, candle=True, bottles=1),
    "f_beak": dict(title="신도 · 검은 새 부리 — 역병 의사처럼 길게 굽은 검은 가죽 부리 · 둥근 유리 눈 · 이마 끈", skin=SKIN_L, hair=HAIR_B, robe="ash", mask="beak", bottles=2, sheath=True),
    "f_shadow": dict(title="신도 · 검은 그림자 해골 — 각진 면으로 깎은 검은 해골 전술 가면 · 큰 눈구멍 · 세모 코 · 다문 이 · 옆 날개 통풍 창", skin=SKIN_M, hair=HAIR_B, robe="white", mask="shadow", sheath=True),
    "f_gas": dict(title="신도 · 검은 방독면 — 고무 두건 · 둥근 렌즈 둘 · 양 볼 정화통 · 뒤 끈 셋 · 목에 물린 자국", skin=SKIN_M, hair=HAIR_B, robe="ash", mask="gas", neck_bite=True, sheath=True),
    "f_sack": dict(title="신도 · 검은 자루 — 검게 물들인 삼베 · 옅은 실 X 눈 · 꿰맨 입 · 목 끈", skin=SKIN_D, hair=HAIR_B, robe="beige", mask="sack", bottles=3, sheath=True),
    "f_mesh": dict(title="신도 · 검은 철망 가면 — 둥근 철망 얼굴 (안에 희미한 눈) · 가죽 테 · 목 덮개", skin=SKIN_L, hair=HAIR_D, robe="white", mask="mesh", bottles=1, sheath=True),
    "f_ghost": dict(title="신도 · 검은 천 유령 — 검은 천을 뒤집어씀 · 구멍 눈 · 어깨까지 늘어진 천", skin=SKIN_L, hair=HAIR_G, robe="ash", mask="ghost", bottles=2, sheath=True),
}

def sheet(key, out_dir):
    p = PEOPLE[key]; img = build(p, D_seed("vg_" + key)); bx = boxes(p)
    views = [render(img, bx, v, 3) for v in ("front", "right", "back")]
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    sh_ = Image.new("RGB", (W, H), (104, 108, 116)); d = ImageDraw.Draw(sh_)          # 검은 옷이 보이게 밝은 회색 바탕
    x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=font(22), fill=(230, 230, 235), anchor="mm"); sh_.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), "비질리아\n" + p["title"].split(" — ")[0], font=font(15), fill=(20, 20, 24))
    sh_.save(os.path.join(out_dir, f"vigilia_{key}_3view.png"))
    img.save(os.path.join(out_dir, f"vigilia_{key}_skin.png"))
    return img, bx

# ---------------------------------------------------------------- 소품 — 1칸 = 16px, 바닥 y = 24 (우리는 2×2칸: -16~16)
def tex_bars(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w):
            if i % 3 == 0 or j in (0, h - 1) or (h > 12 and j == h // 2):
                im.putpixel((i, j), (RUST if R.random() < 0.12 else STEEL_D if i % 6 else STEEL) + (255,))
    return im
def tex_cloth(base):
    def f(w, h, face, R):
        im = Image.new("RGB", (w, h))
        for j in range(h):
            for i in range(w):
                c = sh(base, 0.9) if (i + j * 3) % 9 == 0 else base
                if R.random() < 0.04: c = BLOOD
                im.putpixel((i, j), c)
        return im
    return f
def tex_altar_cloth(w, h, face, R):
    im = tex_cloth(ROBE["white"])(w, h, face, R)
    if face in ("top",):
        for _ in range(max(1, w * h // 30)):
            x, y = R.randrange(w), R.randrange(h)
            for (dx, dy) in ((0, 0), (1, 0), (0, 1)):
                if 0 <= x + dx < w and 0 <= y + dy < h: im.putpixel((x + dx, y + dy), BLOOD if R.random() < 0.7 else BLOOD_D)
    return im
def tex_body(w, h, face, R):
    """천으로 덮은 감염된 시체 (모습은 천 아래 윤곽만 · 핏자국 번짐)"""
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w):
            c = C("bcb6a6") if (i + j) % 5 else C("a8a292")
            if R.random() < 0.08: c = C("7a4a40")
            im.putpixel((i, j), c)
    return im
def tex_sign(w, h, face, R):
    """널빤지 팻말 + 숯으로 휘갈긴 글씨 자국 (실제 글자 대신 획만)"""
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), WOOD_D if j % 4 == 3 else sh(WOOD, 0.95 + 0.1 * R.random()))
    if face in ("front", "back") and w >= 8:
        for row in (h // 4, h // 2 + 1):
            x = 2
            while x < w - 2:
                ln = R.randint(1, 3)
                for k in range(ln):
                    if x + k < w - 1 and row + 1 < h: im.putpixel((x + k, row), SOOT); im.putpixel((x + k, row + (k % 2)), SOOT)
                x += ln + R.randint(1, 2)
    return im
def tex_iron(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), RUST if R.random() < 0.25 else STEEL_D)
    return im

def candle_box(x, z, hgt, name):
    y0 = 24 - hgt if isinstance(hgt, (int, float)) else hgt
    return [(name, (x - 0.9, y0, z - 0.9), (x + 0.9, y0 + hgt, z + 0.9), tex_wax), (name + "_f", (x - 0.4, y0 - 1.2, z - 0.4), (x + 0.4, y0, z + 0.4), tex_flame)]
def candle_on(x, z, top, hgt, name):
    return [(name, (x - 0.9, top - hgt, z - 0.9), (x + 0.9, top, z + 0.9), tex_wax), (name + "_f", (x - 0.4, top - hgt - 1.2, z - 0.4), (x + 0.4, top - hgt, z + 0.4), tex_flame)]

PROPS = {
    "cage": ("감염체 우리 — 2×2칸 쇠창살 · 문에 감은 쇠사슬 · 자물쇠", 2, [
        ("floor", (-16, 23, -16), (16, 24, 16), tex_flat(C("3e3a36"), 6)),
        ("bars_n", (-16, -7, -16), (16, 23, -15), tex_bars), ("bars_s", (-16, -7, 15), (16, 23, 16), tex_bars),
        ("bars_w", (-16, -7, -15), (-15, 23, 15), tex_bars), ("bars_e", (15, -7, -15), (16, 23, 15), tex_bars),
        ("roof", (-16, -8, -16), (16, -7, 16), tex_bars),
        ("door_frame", (-6, -6, -16.6), (6, 22, -15.8), tex_bars),
        ("chain1", (-1.2, 6, -17.4), (1.2, 7.4, -16.4), tex_chain), ("chain2", (-4, 7.0, -17.2), (4, 8.2, -16.5), tex_chain),
        ("chain3", (-0.8, 8.2, -17.4), (0.8, 14, -16.6), tex_chain), ("lock", (-1.4, 14, -17.8), (1.4, 17, -16.6), tex_flat(BELL, 3)),
        ("stain", (-10, 22.6, -8), (6, 23, 10), tex_flat(BLOOD_D, 5))]),
    "altar": ("제단 — 흰 천을 덮은 긴 단 · 천 아래 감염된 시체 · 촛불 · 마른 핏자국", 2, [
        ("legs1", (-14, 14, -5), (-12, 24, -3), tex_flat(WOOD_D, 3)), ("legs2", (12, 14, -5), (14, 24, -3), tex_flat(WOOD_D, 3)),
        ("legs3", (-14, 14, 3), (-12, 24, 5), tex_flat(WOOD_D, 3)), ("legs4", (12, 14, 3), (14, 24, 5), tex_flat(WOOD_D, 3)),
        ("top", (-15, 12.8, -6), (15, 14.2, 6), tex_flat(WOOD, 4)), ("cloth", (-15.6, 12.4, -6.6), (15.6, 13.0, 6.6), tex_altar_cloth),
        ("hang_f", (-15.6, 13.0, -6.8), (15.6, 18.0, -6.4), tex_altar_cloth), ("body", (-11, 9.6, -3.2), (9, 12.4, 3.2), tex_body),
        ("head", (9, 9.4, -2.4), (13, 12.4, 2.4), tex_body)]
        + candle_on(-13.4, -4.6, 12.4, 4, "c1") + candle_on(-13.0, 4.4, 12.4, 6, "c2") + candle_on(13.6, -4.4, 12.4, 5, "c3")
        + candle_box(-8, -10, 9, "f1") + candle_box(9, -10, 6, "f2") + candle_box(1, -11, 4, "f3")),
    "blood_bottle": ("감염된 피 병 — 붉은 물이 든 작은 유리병 · 천 마개 (던지는 것 · 아이템 아님)", 1, [
        ("glass", (-2.4, 14, -2.4), (2.4, 24, 2.4), tex_bottle), ("neck", (-1.1, 11.4, -1.1), (1.1, 14, 1.1), tex_flat(GLASS, 2)),
        ("cork", (-1.4, 9.6, -1.4), (1.4, 11.4, 1.4), tex_flat(ROPE_C, 2)), ("tie", (-1.6, 11.2, -1.6), (1.6, 11.8, 1.6), tex_flat(STRIPE, 2)),
        ("rag", (1.2, 10.0, -0.3), (2.6, 13.4, 0.3), tex_flat(ROBE["beige"], 2))]),
    "sign": ("쉼터 팻말 — 널빤지에 숯으로 '쉼터 · 물 · 약' (손글씨, 아이템 아님)", 1, [
        ("post", (-0.8, 6, -0.8), (0.8, 24, 0.8), tex_flat(WOOD_D, 3)), ("board", (-7.5, 2, -1.4), (7.5, 11, -0.6), tex_sign),
        ("nail1", (-6.5, 3, -1.6), (-5.8, 3.7, -1.4), tex_flat(STEEL, 1)), ("nail2", (5.8, 3, -1.6), (6.5, 3.7, -1.4), tex_flat(STEEL, 1)),
        ("cloth", (-7.5, 11, -1.2), (-4.5, 15, -0.9), tex_cloth(ROBE["white"]))] + candle_box(3, -3, 3, "sc")),
    "hanging": ("흰 천 걸개 — 창 · 문 위에 거는 흰 천 (마크를 그린 것도 있음)", 1, [
        ("rod", (-8, -1, -0.6), (8, 0.2, 0.6), tex_flat(WOOD_D, 3)), ("cloth", (-7, 0.2, -0.3), (7, 20, 0.3), tex_cloth(ROBE["white"])),
        ("hem", (-7, 20, -0.35), (7, 21, 0.35), tex_robe(ROBE["white"]))]),
}

def iso_n(bx, n, S=12, W=430, H=470, flip=False):
    """FD.iso 와 같은 등각 렌더 — n 칸짜리 바닥(풀 대신 돌 바닥)"""
    g = [("ground", (-8 * n, 24, -8 * n), (8 * n, 25.2, 8 * n), tex_flat(C("6a6660"), 8))]
    return FD.iso(g + bx, S=S, W=W, H=H, ground=False, flip=flip)

def props_sheet(out_dir):
    cells = []
    for key, (title, n, bx) in PROPS.items():
        S = 12 if n == 1 else 6
        cells.append((iso_n(bx, n, S=S), iso_n(bx, n, S=S, flip=True), title))
    cw = cells[0][0].width; ch = cells[0][0].height
    cols = 3; rows = (len(cells) + cols - 1) // cols
    W = cols * (cw * 2 + 40) + 40; H = rows * (ch + 90) + 80
    im = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(im)
    d.text((20, 16), "비질리아 — 우리 · 제단 · 피 병 · 팻말 · 걸개 (위에서 비스듬히 · 앞뒤 두 방향, 바닥 = 돌, 우리 · 제단은 2칸)", font=font(24), fill=(236, 220, 190))
    for k, (f, r, t) in enumerate(cells):
        x = 30 + (k % cols) * (cw * 2 + 40); y = 70 + (k // cols) * (ch + 90)
        im.paste(f, (x, y), f); im.paste(r, (x + cw + 10, y), r)
        name, _, rest = t.partition(" — ")
        d.text((x + 4, y + ch + 8), name, font=font(18), fill=(230, 230, 235))
        d.text((x + 4, y + ch + 34), rest, font=font(14, False), fill=(170, 174, 180))
    im.save(os.path.join(out_dir, "vigilia_props.png"))

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE
    imgs = {k: sheet(k, out) for k in PEOPLE}
    cols = []
    for k in PEOPLE:
        img, bx = imgs[k]
        cols.append((render(img, bx, "front", 3, S=8, pad=20), render(img, bx, "back", 3, S=8, pad=20), PEOPLE[k]["title"]))
    cw = cols[0][0].width; ch = cols[0][0].height
    W = len(cols) * (cw + 10) + 40; H = ch * 3 + 270
    sh_ = Image.new("RGB", (W, H), (104, 108, 116)); d = ImageDraw.Draw(sh_)
    d.text((20, 14), "비질리아 2판 — 스킨(검은 옷) + 가면 · 소지품만 (로브 치장 · 방탄복은 vigilia_robe.py)", font=font(22), fill=(20, 20, 24))
    night_y = 60 + ch * 2 + 10
    d.rectangle([0, night_y - 6, W, night_y + ch + 6], fill=(14, 18, 30))                       # 밤 바탕 (달빛)
    for i, (f, b, t) in enumerate(cols):
        x = 20 + i * (cw + 10)
        sh_.paste(f, (x, 60), f); sh_.paste(b, (x, 60 + ch), b)
        nf = f.copy(); px = nf.load()
        for yy in range(nf.height):
            for xx in range(nf.width):
                r_, g_, b_, a_ = px[xx, yy]
                if a_: px[xx, yy] = (int(r_ * 0.22) + 4, int(g_ * 0.24) + 6, int(b_ * 0.3) + 12, a_)   # 달빛: 어둡고 푸르게
        sh_.paste(nf, (x, night_y), nf)
        head, _, rest = t.partition(" — ")
        ty = night_y + ch + 16
        d.text((x + cw // 2, ty), head, font=font(16), fill=(20, 20, 24), anchor="mm")
        for jj, l2 in enumerate(rest.split(" · ")):
            d.text((x + cw // 2, ty + 24 + jj * 19), l2, font=font(13, False), fill=(36, 38, 44), anchor="mm")
    sh_.save(os.path.join(out, "vigilia_lineup.png"))
    # 가면 · 후드 확대 (정면 · 3/4 · 옆)
    keys = list(PEOPLE)
    cells = []
    for k in keys:
        img, bx = imgs[k]
        row = [render(img, bx, v, 3, S=16, pad=10) for v in ("front", "right")]
        cells.append((k, [r.crop((0, 0, r.width, int(r.height * 0.36))) for r in row]))
    cw = max(c[1][0].width + c[1][1].width for c in cells) + 30; chh = max(c[1][0].height for c in cells) + 50
    cols_n = 4
    M = Image.new("RGB", (cols_n * cw + 20, ((len(cells) + cols_n - 1) // cols_n) * chh + 60), (104, 108, 116)); d = ImageDraw.Draw(M)
    d.text((20, 14), "비질리아 2판 — 보스 후드 · 신도 할로윈 가면 7종 확대 (정면 · 옆)", font=font(22), fill=(20, 20, 24))
    for n, (k, (f, r)) in enumerate(cells):
        x = 20 + (n % cols_n) * cw; y = 56 + (n // cols_n) * chh
        M.paste(f, (x, y), f); M.paste(r, (x + f.width + 6, y), r)
        d.text((x + 4, y + f.height + 6), PEOPLE[k]["title"].split(" — ")[0], font=font(16), fill=(20, 20, 24))
    M.save(os.path.join(out, "vigilia_masks.png"))
    # 바탕 검은 옷 / 의상 검은 로브 입음 비교
    ROBE_BOX = ("skirt", "mantle", "hood_back")
    def bare(img, bx):
        im = img.copy(); px = im.load()
        for (u, v, w, h) in ((16, 32, 24, 16), (40, 32, 16, 16), (48, 48, 16, 16), (0, 32, 16, 16), (0, 48, 16, 16)):
            for y in range(v, v + h):
                for x in range(u, u + w): px[x, y] = (0, 0, 0, 0)
        return im, [b for b in bx if not b[0].startswith(ROBE_BOX)]
    pairs = []
    for k in ("priest", "f_beak", "f_shadow"):
        img, bx = imgs[k]; bi, bb = bare(img, bx)
        pairs.append((k, [render(bi, bb, "front", 3, S=9, pad=16), render(img, bx, "front", 3, S=9, pad=16), render(img, bx, "right", 3, S=9, pad=16)]))
    pw = pairs[0][1][0].width; ph = pairs[0][1][0].height
    O = Image.new("RGB", (len(pairs) * (pw * 3 + 40) + 20, ph + 110), (104, 108, 116)); d = ImageDraw.Draw(O)
    d.text((20, 14), "비질리아 2판 — 바탕: 검은 옷(셔츠 · 바지 · 장갑 · 장화)  →  의상: 검은 로브 (몸판 · 넓은 소매 · 무릎 아래 아랫단 · 끈 허리띠)", font=font(20), fill=(20, 20, 24))
    for n, (k, ims) in enumerate(pairs):
        x0 = 20 + n * (pw * 3 + 40)
        for m, (im, lab) in enumerate(zip(ims, ("검은 옷만", "로브 입음 (정면)", "로브 입음 (옆)"))):
            O.paste(im, (x0 + m * pw, 50), im)
            d.text((x0 + m * pw + pw // 2, 60 + ph), lab, font=font(15), fill=(20, 20, 24), anchor="mm")
        d.text((x0 + pw * 3 // 2, 86 + ph), PEOPLE[k]["title"].split(" — ")[0], font=font(16), fill=(20, 20, 24), anchor="mm")
    O.save(os.path.join(out, "vigilia_outfit.png"))
    props_sheet(out)
    print("ok")

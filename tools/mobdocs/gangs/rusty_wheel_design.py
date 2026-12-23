"""녹슨 바퀴 (도로 갈취단, 12/12) — 콘셉트 스킨(64×64 사람 스킨) + 덧붙는 상자(고글 · 방독면 · 어깨받이 · 공구 · 대장 휠캡 · 견인 사슬 ·
저격수 챙 모자 · 위장망) + 3면도. 잿빛 이빨(ash_teeth_design.py)과 같은 형식 → 기존 사람 NPC 관절 · 동작을 그대로 씀.
가상 디자인: 실제 조직 · 폭주족 · 바이크 클럽의 이름 · 문양 · 색 조합 없음. 실제 정비소 · 견인 회사 로고 없음 (가슴 이름표는 빈 천).
python3 tools/mobdocs/gangs/rusty_wheel_design.py <출력폴더>"""
import random, sys, os, math
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from ash_teeth_design import C, sh, face_rects, Skin, D_seed, tex_flat, render, font, PARTS

OIL, RUST, ORANGE, GRAY, BROWN = C("2a241e"), C("8a4a2a"), C("b8743e"), C("6e7074"), C("6a5440")
OLIVE = C("5c5e48")
GLOVE, GLOVE_D = C("8a7656"), C("6a5a42")                      # 가죽 작업 장갑
BOOT, SOLE = C("3a2e24"), C("1c1814")
BELT, BELT_D, BUCKLE = C("4a3626"), C("34261a"), C("9a968a")
STEEL, STEEL_D, STEEL_L = C("7a7c80"), C("55575a"), C("a8aaae")
TIRE, TIRE_L, TIRE_D = C("232323"), C("3a3a3a"), C("161616")
RUBBER, RUBBER_L = C("26272a"), C("3c3d42")
LENS_C, LENS_A = C("9cb4bc"), C("c88a3a")                      # 고글 렌즈: 투명(푸르스름) · 호박색
UNDER = C("9a968a")                                            # 대장 속옷 (바랜 민소매)
NET, NET_D = C("4e5a3a"), C("3a4230")
CAP = C("4a4a3e")

def stains(S, x, y, w, h, n):
    """기름 얼룩: 바탕색에 번진 작은 얼룩 (진한 가운데 1~2칸 + 연한 테두리) — 젖소 무늬처럼 검게 찍지 않음."""
    for _ in range(n):
        cx, cy = x + S.R.randrange(w), y + S.R.randrange(h)
        for (dx, dy, k) in ((0, 0, 0.5), (1, 0, 0.62), (0, 1, 0.66), (-1, 0, 0.78), (1, 1, 0.8), (0, -1, 0.85)):
            if S.R.random() < 0.85 and x <= cx + dx < x + w and y <= cy + dy < y + h:
                px = S.px[cx + dx, cy + dy]; S.put(cx + dx, cy + dy, tuple(int(a * k + b * (1 - k)) for a, b in zip(px[:3], OIL)))

def build(p, seed):
    S = Skin(seed); R = S.R
    skin, skin_d, hair = p["skin"], sh(p["skin"], 0.8), p["hair"]
    suit = p["suit"]; suit_d = sh(suit, 0.82); suit_l = sh(suit, 1.12)
    # ---------------- 머리 (맨얼굴: 기름 묻은 뺨)
    H = face_rects(0, 0, 8, 8, 8)
    for k, (x, y, w, h) in H.items(): S.rect(x, y, w, h, skin, 4)
    hl = p.get("hair_len", 2)
    for k in ("top", "back", "right", "left"):
        x, y, w, h = H[k]
        S.rect(x, y, w, h if k == "top" else 5 if k == "back" else hl + 1, hair, 3)
        if k in ("right", "left"): S.put(x + 3, y + 4, skin_d); S.put(x + 4, y + 4, skin_d); S.put(x + 3, y + 5, skin_d)
    fx, fy, _, _ = H["front"]
    S.rect(fx, fy, 8, hl, hair, 3)
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 3, sh(hair, 1.1))
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 4, (214, 208, 196))
    for i in (2, 5): S.put(fx + i, fy + 4, C("2a221c"))
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 5, skin_d)
    S.put(fx + 3, fy + 6, skin_d); S.put(fx + 4, fy + 6, skin_d)
    for i in range(2, 6): S.put(fx + i, fy + 7, C("5a3a2e"))
    if p.get("beard"):
        for i in range(1, 7):
            for j in (6, 7):
                if (j == 7 or i in (1, 6)) and R.random() < 0.85: S.put(fx + i, fy + j, S.jit(sh(hair, 1.05), 5))
        for i in range(2, 6): S.put(fx + i, fy + 7, sh(hair, 0.8))
    if p.get("smudge"):                                                               # 뺨 · 이마 기름 얼룩
        S.put(fx + 6, fy + 5, sh(skin, 0.6)); S.put(fx + 7, fy + 5, sh(skin, 0.55)); S.put(fx + 6, fy + 6, sh(skin, 0.68))
        S.put(fx + 1, fy + 2, sh(skin, 0.7))
    # ---------------- 모자 층: 고글 끈 · 방독면 렌즈 · 챙 모자
    HT = face_rects(32, 0, 8, 8, 8)
    hx, hy, _, _ = HT["front"]
    gog = p.get("goggles")                                                            # None / ("up"|"eyes", 렌즈색)
    if gog:
        gy = 2 if gog[0] == "up" else 3
        for k in ("right", "left", "back"):
            x, y, w, h = HT[k]
            for i in range(w): S.put(x + i, y + gy, C("2c2620")); S.put(x + i, y + gy + 1, C("3a3028"))
    if p.get("mask"):                                                                 # 약탈한 진짜 방독면: 고무 얼굴 + 둥근 렌즈 두 개 + 끈
        for j in range(2, 8):
            for i in range(8):
                if j == 2 and i in (0, 7): continue
                S.put(hx + i, hy + j, S.jit(RUBBER, 3))
        for (i, j) in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4)): S.put(hx + i, hy + j, S.jit(C("6e8086"), 4))
        S.put(hx + 1, hy + 3, C("a8bcc2")); S.put(hx + 5, hy + 3, C("a8bcc2"))       # 렌즈 반짝
        for (i, j) in ((0, 3), (3, 3), (4, 3), (7, 3), (0, 4), (3, 4), (4, 4), (7, 4)): S.put(hx + i, hy + j, RUBBER_L)
        for k in ("right", "left", "back"):
            x, y, w, h = HT[k]
            for i in range(w): S.put(x + i, y + 4, C("1e1e20"))
            if k != "back":
                for j in range(3, 8): S.put(x + (w - 1 if k == "right" else 0), y + j, S.jit(RUBBER, 3))
    if p.get("cap"):                                                                  # 저격수 챙 모자 (고글 대신)
        for k in ("top", "front", "right", "left", "back"):
            x, y, w, h = HT[k]
            hh = h if k == "top" else 3
            for j in range(hh):
                for i in range(w): S.put(x + i, y + j, S.jit(CAP if j < 2 or k == "top" else sh(CAP, 0.8), 4))
        S.put(HT["back"][0] + 3, HT["back"][1] + 2, C("1e1e1a")); S.put(HT["back"][0] + 4, HT["back"][1] + 2, C("1e1e1a"))   # 뒤 조절 구멍
    # ---------------- 몸통 (작업복 / 대장은 민소매 + 아래는 작업복)
    B = face_rects(16, 16, 8, 12, 4)
    top = UNDER if p.get("leader") else suit
    for k, (x, y, w, h) in B.items():
        S.rect(x, y, w, h, top, 4)
        if k != "top" and k != "bottom":
            S.rect(x, y + 9, w, 3, suit, 4)                                           # 허리 아래는 작업복
            stains(S, x, y, w, h, p.get("oil", 3))
    bx, by, _, _ = B["front"]
    if not p.get("leader"):
        for j in range(0, 9): S.put(bx + 4, by + j, suit_d)                           # 지퍼
        S.put(bx + 4, by + 0, BUCKLE)
        for i in (3, 4, 5): S.put(bx + i, by, suit_l)                                 # 깃
        S.put(bx + 2, by, suit_l)
        S.rect(bx + 5, by + 2, 2, 2, suit_d, 2)                                       # 가슴 주머니
        S.rect(bx + 1, by + 2, 2, 1, sh(suit, 1.3), 2)                                # 빈 이름표 천 (글자 없음)
    else:
        for i in range(8): S.put(bx + i, by, skin)                                    # 민소매 목 · 팔 둘레
        S.put(bx + 0, by + 1, skin); S.put(bx + 7, by + 1, skin)
    for i in range(8):                                                                # 공구 벨트
        for k in ("front", "back", "right", "left"):
            x, y, w, h = B[k]
            if i < w: S.put(x + i, y + 9, S.jit(BELT, 3)); S.put(x + i, y + 10, S.jit(BELT_D, 3))
    S.put(bx + 3, by + 9, BUCKLE); S.put(bx + 4, by + 9, BUCKLE); S.put(bx + 3, by + 10, sh(BUCKLE, 0.8)); S.put(bx + 4, by + 10, sh(BUCKLE, 0.8))
    xb, yb, _, _ = B["back"]
    if p.get("leader"):                                                               # 견인 사슬: 왼쪽 어깨에서 오른쪽 허리로 (앞 · 뒤)
        for k in range(9):
            for (xx, yy) in ((bx + 7 - k * 7 // 8, by + k), (xb + k * 7 // 8, yb + k)):
                S.put(xx, yy, STEEL_L if k % 2 else STEEL_D)
    # ---------------- 팔
    def arm(u, v, su, sv, side):
        A = face_rects(u, v, 4, 12, 4)
        bare = p.get("leader")
        for k, (x, y, w, h) in A.items():
            if k == "top": S.rect(x, y, w, h, skin if bare else suit, 3); continue
            if k == "bottom": S.rect(x, y, w, h, GLOVE, 3); continue
            S.rect(x, y, w, h, skin if bare else suit, 4)
            if not bare:
                S.rect(x, y + 7, w, 1, suit_d, 2)                                    # 걷어 올린 소매 끝
                S.rect(x, y + 8, w, 1, skin, 3)
                stains(S, x, y, w, 7, 1)
            else:
                S.put(x + 1, y + 3, sh(skin, 0.7)); S.put(x + 2, y + 5, sh(skin, 0.72))   # 팔뚝 기름 자국
            S.rect(x, y + 9, w, 3, GLOVE, 3)
            S.rect(x, y + 9, w, 1, GLOVE_D, 2)
    arm(40, 16, 40, 32, "r"); arm(32, 48, 48, 48, "l")
    # ---------------- 다리 (작업복 바지 · 무릎 덧댐 · 작업화)
    def leg(u, v, su, sv, side):
        L = face_rects(u, v, 4, 12, 4)
        for k, (x, y, w, h) in L.items():
            if k == "top": S.rect(x, y, w, h, suit, 4); continue
            if k == "bottom": S.rect(x, y, w, h, SOLE, 2); continue
            S.rect(x, y, w, h, suit, 5)
            if k == "front": S.rect(x, y + 4, w, 2, suit_d, 3)                       # 무릎 덧댐
            stains(S, x, y, w, 8, 1 + (p.get("oil", 3) > 3))
            S.rect(x, y + 9, w, 3, BOOT, 3); S.rect(x, y + 11, w, 1, SOLE, 2)
            if k == "front": S.put(x + 1, y + 9, sh(BOOT, 1.3)); S.put(x + 2, y + 9, sh(BOOT, 1.3))   # 철 앞코
        Sp = face_rects(su, sv, 4, 12, 4)
        if p.get("net"):                                                              # 저격수: 다리에 두른 위장망 조각
            for k in ("front", "right", "left", "back"):
                x, y, w, h = Sp[k]
                for j in range(1, 7):
                    for i in range(w):
                        if (i + j * 2 + (side == "l")) % 3 != 0 and R.random() < 0.75: S.put(x + i, y + j, NET if (i + j) % 2 else NET_D)
    leg(0, 16, 0, 32, "r"); leg(16, 48, 0, 48, "l")
    if p.get("net"):                                                                  # 위장망: 어깨 · 등 (겉옷 층)
        J = face_rects(16, 32, 8, 12, 4)
        for k in ("front", "back", "right", "left", "top"):
            x, y, w, h = J[k]
            hh = h if k == "top" else (9 if k == "back" else 3)
            for j in range(hh):
                for i in range(w):
                    if (i + j * 2) % 3 != 0 and R.random() < 0.8: S.put(x + i, y + j, NET if (i * 3 + j) % 4 else NET_D)
        for (su, sv) in ((40, 32), (48, 48)):
            Sl = face_rects(su, sv, 4, 12, 4)
            for k in ("front", "back", "right", "left", "top"):
                x, y, w, h = Sl[k]
                for j in range(h if k == "top" else 3):
                    for i in range(w):
                        if (i + j) % 3 != 0: S.put(x + i, y + j, NET if (i + j) % 2 else NET_D)
    return S.img

# ---------------------------------------------------------------- 덧붙는 상자 (모델 좌표 px: y 아래 +, 앞 -z, 몹 오른쪽 -x)
def tex_goggle(lens):
    def f(w, h, face, R):
        im = Image.new("RGB", (w, h), C("2c2620"))
        if face == "front" and w >= 6:
            for i in range(1, w - 1):
                if i in (w // 2 - 1, w // 2): continue
                for j in range(max(1, h // 4), h - max(1, h // 4)): im.putpixel((i, j), lens if (i + j) % 3 else sh(lens, 1.25))
            for j in range(h): im.putpixel((w // 2 - 1, j), STEEL_D); im.putpixel((w // 2, j), STEEL_D)
        return im
    return f
def tex_canister(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), C("5e6250") if j % 2 else C("4c503f"))
    if face == "front" and w >= 3 and h >= 3:
        for i in range(1, w - 1):
            for j in range(1, h - 1): im.putpixel((i, j), C("2a2c26") if (i + j) % 2 else C("3a3c34"))
    return im
def tex_pad(w, h, face, R):
    """타이어 어깨받이 + 철판 볼트."""
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), TIRE_L if (i + j * 2) % 4 == 0 else TIRE)
    if w >= 4 and h >= 3:                                                            # 덧댄 철판 + 볼트 두 개
        for i in range(1, w - 1): im.putpixel((i, 1), STEEL_D)
        for i in (1, w - 2): im.putpixel((i, 1), STEEL_L)
    return im
def tex_steel(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), RUST if R.random() < 0.12 else STEEL_L if j == 0 else STEEL)
    return im
def tex_hubcap(w, h, face, R):
    """대장 가슴 휠캡 (녹슨 바퀴 표시) — 둥근 테 + 살 + 가운데 볼트, 군데군데 녹."""
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    if face != "front":
        im = Image.new("RGBA", (w, h), STEEL_D + (255,)); return im
    cx, cy, r = (w - 1) / 2, (h - 1) / 2, min(w, h) / 2
    for j in range(h):
        for i in range(w):
            d = math.hypot(i - cx, j - cy)
            if d <= r:
                c = STEEL_L if d > r - 1.0 else STEEL if d > r * 0.3 else STEEL_D
                ang = math.atan2(j - cy, i - cx)
                if r * 0.3 < d < r - 1.0 and min(abs(((ang - k * math.pi / 3) + math.pi) % (2 * math.pi) - math.pi) for k in range(6)) * d < 0.6: c = STEEL_D
                if R.random() < 0.15: c = RUST
                im.putpixel((i, j), c + (255,))
    return im
def tex_wrench(w, h, face, R):
    im = Image.new("RGB", (w, h), STEEL)
    for j in range(h): im.putpixel((0, j), STEEL_L)
    return im
def tex_hammer_handle(w, h, face, R): return Image.new("RGB", (w, h), C("8a6a42"))
def tex_driver(w, h, face, R):
    im = Image.new("RGB", (w, h), C("a8482e"))
    for j in range(h // 2, h):
        for i in range(w): im.putpixel((i, j), STEEL_L)
    return im
def tex_net(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w):
            if (i + j * 2) % 3 != 0 and R.random() < 0.85: im.putpixel((i, j), (NET if (i + j) % 2 else NET_D) + (255,))
    return im

def boxes(p):
    out = []
    gog = p.get("goggles")
    if gog:
        lens = LENS_A if gog[1] == "amber" else LENS_C
        if gog[0] == "up": out.append(("goggles", (-3.3, -7.6, -4.9), (3.3, -5.8, -4.2), tex_goggle(lens)))
        else: out.append(("goggles", (-3.3, -5.4, -4.9), (3.3, -3.6, -4.2), tex_goggle(lens)))
    if p.get("mask"):
        out += [("mask_snout", (-1.8, -3.4, -5.4), (1.8, -0.6, -4.2), tex_flat(RUBBER, 3)),
                ("mask_can", (-1.3, -2.8, -7.0), (1.3, -0.4, -5.4), tex_canister)]
    if p.get("cap"):
        out.append(("cap_brim", (-4.4, -6.2, -7.0), (4.4, -5.6, -4.2), tex_flat(sh(CAP, 0.85), 3)))
    pads = p.get("pads", ())
    if "r" in pads: out.append(("pad_r", (-8.9, -0.9, -2.9), (-3.4, 2.6, 2.9), tex_pad))
    if "l" in pads: out.append(("pad_l", (3.4, -0.9, -2.9), (8.9, 2.6, 2.9), tex_pad))
    tools = p.get("tools", ())                                                        # 허리에 매단 공구 (오른쪽 · 왼쪽 엉덩이)
    slots = [(-4.6, -1.2), (-4.6, 0.6), (4.6, -1.2), (4.6, 0.6)]
    for (tname, (sx, sz)) in zip(tools, slots):
        x0, x1 = (sx - 0.5, sx) if sx < 0 else (sx, sx + 0.5)
        if tname == "wrench":
            out += [(f"wrench{sx}{sz}", (x0, 9.0, sz - 0.3), (x1, 14.2, sz + 0.3), tex_wrench), (f"wrench_h{sx}{sz}", (x0, 13.6, sz - 0.7), (x1, 14.6, sz + 0.7), tex_wrench)]
        if tname == "hammer":
            out += [(f"ham{sx}{sz}", (x0, 9.6, sz - 0.3), (x1, 14.6, sz + 0.3), tex_hammer_handle), (f"ham_h{sx}{sz}", (x0 - 0.1, 9.0, sz - 1.2), (x1 + 0.1, 10.2, sz + 1.2), tex_steel)]
        if tname == "driver":
            out.append((f"drv{sx}{sz}", (x0, 9.2, sz - 0.3), (x1, 13.4, sz + 0.3), tex_driver))
        if tname == "pouch":
            out.append((f"pouch{sx}{sz}", (x0 - 0.3, 9.4, sz - 1.0), (x1 + 0.3, 11.8, sz + 1.0), tex_flat(BELT, 4)))
    if p.get("leader"):
        out += [("hubcap", (-2.4, 1.8, -2.75), (2.4, 6.6, -2.15), tex_hubcap),
                ("sleeves", (-4.5, 9.0, -2.5), (4.5, 10.8, 2.5), tex_flat(p["suit"], 5)),
                ("sleeve_knot", (-1.0, 9.2, -3.2), (1.0, 11.6, -2.5), tex_flat(sh(p["suit"], 0.85), 4)),
                ("tow_chain", (2.0, -0.8, -2.6), (5.0, 0.8, 2.6), tex_steel),
                ("tow_hook", (-4.4, 10.6, -2.9), (-3.2, 12.8, -2.2), tex_steel)]
    if p.get("net"):
        out += [("net_back", (-4.6, -0.4, 2.2), (4.6, 7.0, 2.9), tex_net), ("net_sh_r", (-8.6, -0.6, -2.5), (-3.6, 0.6, 2.5), tex_net)]
    return out

SKIN_L, SKIN_M, SKIN_D = C("c89a78"), C("b07f5e"), C("7a5238")
HAIR_B, HAIR_D, HAIR_G = C("2a221c"), C("3e2e22"), C("5a5650")
PEOPLE = {
    "leader": dict(title="대장 — 소매 묶은 작업복 · 견인 사슬 · 가슴 휠캡", skin=SKIN_M, hair=HAIR_G, hair_len=1, beard=True, smudge=True,
                   suit=ORANGE, oil=4, leader=True, goggles=("up", "amber"), pads=("l",), tools=("wrench",)),
    "gunner_a": dict(title="총잡이 A — 회색 작업복 · 방독면 · 고글 올림", skin=SKIN_L, hair=HAIR_B, suit=GRAY, oil=3, mask=True,
                     goggles=("up", "clear"), pads=("r",), tools=("pouch", "wrench")),
    "gunner_b": dict(title="총잡이 B — 갈색 작업복 · 맨얼굴 · 호박색 고글", skin=SKIN_D, hair=HAIR_D, hair_len=2, smudge=True, suit=BROWN, oil=3,
                     goggles=("eyes", "amber"), pads=("r", "l"), tools=("pouch",)),
    "tool_a": dict(title="공구조 A — 바랜 주황 · 방독면 · 공구 넷", skin=SKIN_M, hair=HAIR_B, suit=ORANGE, oil=5, mask=True,
                   goggles=("up", "clear"), pads=("l",), tools=("wrench", "driver", "hammer", "pouch")),
    "tool_b": dict(title="공구조 B — 회색 · 맨얼굴 · 수염", skin=SKIN_L, hair=HAIR_D, hair_len=2, beard=True, smudge=True, suit=GRAY, oil=4,
                   goggles=("up", "amber"), pads=(), tools=("hammer", "wrench")),
    "sniper": dict(title="저격수 — 위장망 두른 작업복 · 챙 모자", skin=SKIN_M, hair=HAIR_B, hair_len=1, smudge=True, suit=BROWN, oil=2,
                   cap=True, net=True, pads=(), tools=("pouch",)),
}

def sheet(key, out_dir):
    p = PEOPLE[key]; img = build(p, D_seed("rw_" + key)); bx = boxes(p)
    views = [render(img, bx, v, 3) for v in ("front", "right", "back")]
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=font(22), fill=(230, 230, 235), anchor="mm"); sh_.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), "녹슨 바퀴\n" + p["title"].split(" — ")[0], font=font(15), fill=(200, 200, 205))
    sh_.save(os.path.join(out_dir, f"rusty_wheel_{key}_3view.png"))
    img.save(os.path.join(out_dir, f"rusty_wheel_{key}_skin.png"))
    return img, bx

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE
    imgs = {k: sheet(k, out) for k in PEOPLE}
    order = list(PEOPLE)
    cols = []
    for k in order:
        img, bx = imgs[k]
        cols.append((render(img, bx, "front", 3, S=8, pad=20), render(img, bx, "back", 3, S=8, pad=20), PEOPLE[k]["title"]))
    cw = cols[0][0].width; ch = cols[0][0].height
    W = len(cols) * (cw + 10) + 40; H = ch * 2 + 190
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    d.text((20, 14), "녹슨 바퀴 — 기름 묻은 작업복 · 고글 · 공구 벨트 (위: 정면 · 아래: 후면)", font=font(22), fill=(236, 232, 220))
    for i, (f, b, t) in enumerate(cols):
        x = 20 + i * (cw + 10)
        sh_.paste(f, (x, 60), f); sh_.paste(b, (x, 60 + ch), b)
        for j, line in enumerate(t.split(" — ")):
            if j == 1:
                for jj, l2 in enumerate(line.split(" · ")):
                    d.text((x + cw // 2, 94 + ch * 2 + jj * 19), l2, font=font(13, False), fill=(160, 164, 170), anchor="mm")
            else: d.text((x + cw // 2, 70 + ch * 2), line, font=font(16), fill=(230, 230, 235), anchor="mm")
    sh_.save(os.path.join(out, "rusty_wheel_lineup.png"))
    print("ok")

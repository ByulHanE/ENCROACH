"""굶주린 송곳니 (교외 사냥꾼, 12/12) — 콘셉트 스킨(64×64 사람 스킨) + 덧붙는 상자(가죽 망토 · 뼈 장식 · 깡통 · 덫 사슬 · 뿔나팔 ·
풀잎 위장 덮개 · 천 마스크 / 깡통 방독면) + 3면도, 덫 · 미끼 · 뿔나팔 소품 그림. 잿빛 이빨(ash_teeth_design.py)과 같은 형식.
가상 디자인: 실제 민족 · 부족 복식(깃털 머리 장식 · 문양 얼굴 칠) · 사냥 클럽 · 총기 회사 로고 · 오렌지 안전 조끼 · 동물 머리 통째 없음.
얼굴 흙칠은 손바닥으로 문댄 얼룩 (줄무늬 · 문양 없음).
python3 tools/mobdocs/gangs/fang_design.py <출력폴더>"""
import random, sys, os, math
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from ash_teeth_design import C, sh, face_rects, Skin, D_seed, tex_flat, tex_tin, render, font, RUBBER, RUBBER_L, TAPE, TAPE_D

MUD, MUD_D, MUD_L = C("5a4632"), C("3e3024"), C("7a6a52")           # 흙 · 마른 진흙
DEER, DEER_L, DEER_D = C("7a5636"), C("9a7450"), C("54392a")         # 사슴 가죽
BOAR, BOAR_L, BOAR_D = C("3e3128"), C("5a4a3c"), C("2a201a")         # 멧돼지 가죽 (거친 털)
GOAT, GOAT_P, GOAT_D = C("9a8c74"), C("bcb09a"), C("74684f")         # 회갈 염소 (긴 털결, 옅은 줄 — 큰 얼룩 없음)
BONE, BONE_D, BONE_L = C("d8ccb0"), C("a89c80"), C("ece4d0")
CORD, CORD_D = C("6a5a40"), C("4a3e2c")                             # 끈
BOOT, SOLE = C("2e2620"), C("1a1612")
STEEL, STEEL_D, RUST = C("6a6c6e"), C("46484a"), C("7a4428")
HORN, HORN_D, HORN_T = C("c8b48a"), C("8a7656"), C("3a2e22")         # 뿔나팔: 밝은 뿔 → 검은 끝
LEAF, LEAF_D, LEAF_Y, GRASS = C("4e5a32"), C("36401f"), C("6e6a34"), C("5c6a3a")
CLOTH = {"khaki": C("6e6650"), "char": C("3a3836"), "mud": C("5e5040")}

def mudsmear(S, x, y, w, h, n, base):
    """손바닥으로 문댄 흙 얼룩: 2~4칸짜리 덩어리, 가장자리는 옅게 (줄무늬 · 문양 아님)."""
    for _ in range(n):
        cx, cy = x + S.R.randrange(w), y + S.R.randrange(h)
        for (dx, dy, k) in ((0, 0, 0.45), (1, 0, 0.55), (0, 1, 0.6), (1, 1, 0.7), (-1, 0, 0.78), (2, 0, 0.82), (0, -1, 0.85)):
            if S.R.random() < 0.8 and x <= cx + dx < x + w and y <= cy + dy < y + h:
                px = S.px[cx + dx, cy + dy]; S.put(cx + dx, cy + dy, tuple(int(a * k + b * (1 - k)) for a, b in zip(px[:3], base)))

def fur_px(kind, i, j, R):
    if kind == "deer":
        c = DEER_L if (i * 7 + j * 3) % 11 == 0 else DEER_D if R.random() < 0.16 else DEER
    elif kind == "boar":
        c = BOAR_L if (i % 2 == 0 and R.random() < 0.35) else BOAR_D if R.random() < 0.25 else BOAR   # 세로 털결
    else:
        c = GOAT_P if (i * 5 + j) % 7 == 0 else GOAT_D if (i + j * 2) % 5 == 0 or R.random() < 0.1 else GOAT   # 긴 털결
    d = R.randint(-5, 5)
    return tuple(max(0, min(255, v + d)) for v in c)

def build(p, seed):
    S = Skin(seed); R = S.R
    skin, skin_d, hair = p["skin"], sh(p["skin"], 0.8), p["hair"]
    # ---------------- 머리 (흙칠: 이마 · 뺨 · 콧등에 손바닥 얼룩)
    H = face_rects(0, 0, 8, 8, 8)
    for k, (x, y, w, h) in H.items(): S.rect(x, y, w, h, skin, 4)
    hl = p.get("hair_len", 2)
    for k in ("top", "back", "right", "left"):
        x, y, w, h = H[k]
        S.rect(x, y, w, h if k == "top" else 6 if k == "back" else hl + 1, hair, 3)
        if k in ("right", "left"): S.put(x + 3, y + 4, skin_d); S.put(x + 4, y + 4, skin_d)
    fx, fy, _, _ = H["front"]
    S.rect(fx, fy, 8, hl, hair, 3)
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 3, sh(hair, 1.05))                     # 눈썹
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 4, (210, 204, 190))
    for i in (2, 5): S.put(fx + i, fy + 4, C("221c16"))
    S.put(fx + 3, fy + 5, skin_d); S.put(fx + 4, fy + 5, skin_d)
    for i in range(2, 6): S.put(fx + i, fy + 7, C("4e3226"))
    if p.get("beard"):
        for i in range(1, 7):
            for j in (5, 6, 7):
                if (j >= 6 or i in (1, 6)) and R.random() < 0.85: S.put(fx + i, fy + j, S.jit(sh(hair, 1.05), 5))
    mudsmear(S, fx, fy + hl, 8, 8 - hl, p.get("mud", 3), MUD)                       # 얼굴 흙칠
    for k in ("right", "left"): x, y, w, h = H[k]; mudsmear(S, x, y + 2, w, 5, 2, MUD)
    # ---------------- 모자 층: 천 마스크 · 깡통 방독면 · 털모자 · 풀잎
    HT = face_rects(32, 0, 8, 8, 8)
    hx, hy, _, _ = HT["front"]
    face = p.get("face")
    if face == "cloth":                                                                # 코 · 입을 덮은 천 (뒤로 묶음)
        cc = CLOTH[p.get("cloth", "khaki")]
        for j in range(4, 8):
            for i in range(8):
                if j == 4 and i in (0, 7): continue
                S.put(hx + i, hy + j, S.jit(cc if (i + j) % 5 else sh(cc, 0.85), 4))
        for i in range(8): S.put(hx + i, hy + 7, sh(cc, 0.8))
        S.put(hx + 3, hy + 5, sh(cc, 0.75)); S.put(hx + 4, hy + 6, sh(cc, 0.75))      # 주름
        for k in ("right", "left", "back"):
            x, y, w, h = HT[k]
            for i in range(w):
                for j in (4, 5): S.put(x + i, y + j, S.jit(cc, 4))
        bx_, by_, _, _ = HT["back"]
        S.put(bx_ + 3, by_ + 6, sh(cc, 0.7)); S.put(bx_ + 4, by_ + 6, sh(cc, 0.7)); S.put(bx_ + 4, by_ + 7, sh(cc, 0.7))   # 뒤 매듭
    elif face == "can":                                                                # 사제 깡통 방독면 (잿빛 이빨과 같은 만듦새)
        for k in ("right", "left", "back"):
            x, y, w, h = HT[k]
            for i in range(w): S.put(x + i, y + 5, CORD)
        for j in (5, 6, 7):
            for i in range(1, 7): S.put(hx + i, hy + j, S.jit(RUBBER, 3))
        for i in (1, 6): S.put(hx + i, hy + 5, TAPE); S.put(hx + i, hy + 6, TAPE_D)
        S.put(hx, hy + 5, CORD); S.put(hx + 7, hy + 5, CORD)
    if p.get("cap"):                                                                   # 털실 모자 (줄 골)
        cc = p["cap"]
        for k in ("top", "front", "right", "left", "back"):
            x, y, w, h = HT[k]
            hh = h if k == "top" else 3
            for j in range(hh):
                for i in range(w): S.put(x + i, y + j, S.jit(cc if (i % 2 or k == "top") else sh(cc, 0.82), 4))
            if k != "top":
                for i in range(w): S.put(x + i, y + 2, sh(cc, 1.15))                  # 접은 단
    if p.get("ghillie"):                                                               # 덫꾼: 머리 위 풀잎
        x, y, w, h = HT["top"]
        for j in range(h):
            for i in range(w):
                if R.random() < 0.6: S.put(x + i, y + j, R.choice([LEAF, LEAF_D, GRASS, LEAF_Y]))
        for k in ("right", "left", "back", "front"):
            x, y, w, h = HT[k]
            for i in range(w):
                if R.random() < 0.5: S.put(x + i, y, R.choice([LEAF, LEAF_D, GRASS]))
    # ---------------- 몸통: 플란넬 셔츠 / 조끼 · 벨트
    shirt = p["shirt"]; sd = sh(shirt, 0.78)
    B = face_rects(16, 16, 8, 12, 4)
    for k, (x, y, w, h) in B.items():
        for j in range(h):
            for i in range(w):
                c = sd if (i % 3 == 2 or j % 3 == 2) else shirt                       # 바랜 체크 (진하지 않게)
                if (i % 3 == 2 and j % 3 == 2): c = sh(shirt, 0.66)
                S.put(x + i, y + j, S.jit(c, 4))
        if k not in ("top", "bottom"): mudsmear(S, x, y + 6, w, 6, 1, MUD)
    bx, by, _, _ = B["front"]
    for j in range(1, 9, 2): S.put(bx + 4, by + j, C("c8c0a8"))                       # 단추
    for i in (3, 4): S.put(bx + i, by, sh(shirt, 1.15))
    for k in ("front", "back", "right", "left"):                                       # 가죽 벨트
        x, y, w, h = B[k]
        for i in range(w): S.put(x + i, y + 9, S.jit(C("4a3424"), 3)); S.put(x + i, y + 10, S.jit(C("36261a"), 3))
    S.put(bx + 3, by + 9, STEEL); S.put(bx + 4, by + 9, STEEL)
    if p.get("vest"):                                                                  # 사냥 조끼 (겉옷 층) — 칙칙한 색, 주머니
        vc = p["vest"]
        J = face_rects(16, 32, 8, 12, 4)
        for k in ("front", "back", "right", "left"):
            x, y, w, h = J[k]
            for j in range(9):
                for i in range(w):
                    if k == "front" and i in (3, 4): continue                          # 앞이 벌어짐
                    S.put(x + i, y + j, S.jit(vc, 4))
            if k == "front":
                S.rect(x + 0, y + 5, 3, 3, sh(vc, 0.82), 2); S.rect(x + 5, y + 5, 3, 3, sh(vc, 0.82), 2)
                for i in (0, 1, 2, 5, 6, 7): S.put(x + i, y + 5, sh(vc, 1.12))
            mudsmear(S, x, y, w, 9, 1, MUD)
    if p.get("horn_strap") or p.get("bones_neck"):                                    # 목걸이 · 뿔나팔 어깨끈 (몸통 바탕)
        if p.get("horn_strap"):
            xb, yb, _, _ = B["back"]
            for k in range(9):
                S.put(bx + k * 7 // 8, by + k, CORD_D); S.put(xb + 7 - k * 7 // 8, yb + k, CORD_D)
        if p.get("bones_neck"):
            for i in range(1, 7): S.put(bx + i, by + 1 + (1 if i in (2, 3, 4, 5) else 0) + (1 if i in (3, 4) else 0), CORD)
            for i in (2, 3, 4, 5):
                if i - 2 < p["bones_neck"]: S.put(bx + i, by + 3 if i in (3, 4) else by + 2, BONE_L)
    if p.get("fangs"):                                                                 # 우두머리: 송곳니 목걸이 (흰 송곳니 다섯)
        for i in (1, 2, 3, 4, 5, 6): S.put(bx + i, by + 1 + (i in (2, 5)) + 2 * (i in (3, 4)), CORD_D)
        for i in (2, 3, 4, 5): S.put(bx + i, by + 3 + (i in (3, 4)), BONE_L)
    # ---------------- 팔: 소매 걷음 · 흙 · 장갑 없음(손에 흙) · 팔찌
    def arm(u, v, su, sv, side):
        A = face_rects(u, v, 4, 12, 4)
        for k, (x, y, w, h) in A.items():
            if k == "bottom": S.rect(x, y, w, h, skin_d, 3); continue
            if k == "top": S.rect(x, y, w, h, shirt, 3); continue
            for j in range(h):
                for i in range(w): S.put(x + i, y + j, S.jit(sd if (i % 3 == 2 or j % 3 == 2) else shirt, 4))
            roll = p.get("roll", 6)
            S.rect(x, y + roll, w, 1, sh(shirt, 1.12), 2)                              # 걷어 올린 소매
            S.rect(x, y + roll + 1, w, h - roll - 1, skin, 3)
            mudsmear(S, x, y + roll + 1, w, h - roll - 1, 2, MUD)
            S.rect(x, y + 11, w, 1, sh(skin, 0.7), 2)
            if p.get("bracelet") == side: S.rect(x, y + 9, w, 1, CORD, 2); S.put(x + 1, y + 9, BONE_L)
    arm(40, 16, 40, 32, "r"); arm(32, 48, 48, 48, "l")
    # ---------------- 다리: 작업 바지 · 무릎 아래 진흙 · 장화
    pants = p["pants"]
    def leg(u, v, su, sv, side):
        L = face_rects(u, v, 4, 12, 4)
        for k, (x, y, w, h) in L.items():
            if k == "top": S.rect(x, y, w, h, pants, 4); continue
            if k == "bottom": S.rect(x, y, w, h, SOLE, 2); continue
            S.rect(x, y, w, h, pants, 5)
            for j in range(5, 9):
                for i in range(w):
                    if R.random() < 0.25 + (j - 5) * 0.18: S.put(x + i, y + j, S.jit(MUD if R.random() < 0.7 else MUD_D, 4))   # 무릎 아래 진흙
            S.rect(x, y + 8, w, 4, BOOT, 3)                                            # 장화 (높게)
            S.rect(x, y + 11, w, 1, SOLE, 2)
            for i in range(w):
                if R.random() < 0.5: S.put(x + i, y + 8, S.jit(MUD_L, 4))             # 장화 입구에 마른 진흙
        if p.get("ghillie"):
            Sp = face_rects(su, sv, 4, 12, 4)
            for k in ("front", "right", "left", "back"):
                x, y, w, h = Sp[k]
                for j in range(0, 5):
                    for i in range(w):
                        if R.random() < 0.55: S.put(x + i, y + j, R.choice([LEAF, LEAF_D, GRASS, LEAF_Y]))
    leg(0, 16, 0, 32, "r"); leg(16, 48, 0, 48, "l")
    # ---------------- 망토 앞자락 (겉옷 층 가슴 양옆) · 덫꾼 풀잎 덮개
    if p.get("cape"):
        J = face_rects(16, 32, 8, 12, 4)
        x, y, w, h = J["front"]
        for j in range(0, 5 if not p.get("leader") else 7):
            for i in (0, 7) if j > 1 else (0, 1, 6, 7):
                S.put(x + i, y + j, fur_px(p["cape"], i, j, R))
        S.put(x + 2, y + 1, CORD); S.put(x + 3, y + 1, CORD); S.put(x + 4, y + 1, CORD); S.put(x + 5, y + 1, CORD)   # 앞을 묶은 끈
        S.put(x + 3, y + 2, CORD_D); S.put(x + 4, y + 2, CORD_D)
        for k in ("top",):
            xx, yy, ww, hh = J[k]
            for j in range(hh):
                for i in range(ww): S.put(xx + i, yy + j, fur_px(p["cape"], i, j, R))
    if p.get("ghillie"):
        J = face_rects(16, 32, 8, 12, 4)
        for k in ("front", "back", "right", "left", "top"):
            x, y, w, h = J[k]
            hh = h if k == "top" else (10 if k == "back" else 4)
            for j in range(hh):
                for i in range(w):
                    if k == "front" and i in (3, 4) and j > 1: continue
                    if R.random() < 0.7: S.put(x + i, y + j, R.choice([LEAF, LEAF_D, GRASS, LEAF_Y]))
        for (su, sv) in ((40, 32), (48, 48)):
            Sl = face_rects(su, sv, 4, 12, 4)
            for k in ("front", "back", "right", "left", "top"):
                x, y, w, h = Sl[k]
                for j in range(h if k == "top" else 4):
                    for i in range(w):
                        if R.random() < 0.65: S.put(x + i, y + j, R.choice([LEAF, LEAF_D, GRASS]))
    return S.img

# ---------------------------------------------------------------- 덧붙는 상자 텍스처
def tex_fur(kind):
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        for j in range(h):
            for i in range(w): im.putpixel((i, j), fur_px(kind, i, j, R) + (255,))
        if h >= 4:                                                                     # 아래 끝: 들쭉날쭉한 털 끝 (투명 틈)
            for i in range(w):
                for t in range(R.randint(0, 2)): im.putpixel((i, h - 1 - t), (0, 0, 0, 0))
        return im
    return f
def tex_bone(w, h, face, R):
    im = Image.new("RGB", (w, h), BONE)
    for j in range(h):
        for i in range(w):
            if (j in (0, h - 1)) and h > 2: im.putpixel((i, j), BONE_L)
            elif R.random() < 0.12: im.putpixel((i, j), BONE_D)
    return im
def tex_horn(w, h, face, R, t0=0.0, t1=1.0):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w):
            c = HORN if (i + j) % 4 else HORN_D
            im.putpixel((i, j), c)
    return im
def tex_horn_tip(w, h, face, R):
    im = Image.new("RGB", (w, h), HORN_T)
    for i in range(w): im.putpixel((i, 0), HORN_D)
    return im
def tex_leaf(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w):
            if R.random() < 0.78: im.putpixel((i, j), R.choice([LEAF, LEAF_D, GRASS, LEAF_Y, LEAF]) + (255,))
    return im
def tex_chain(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), RUST if R.random() < 0.2 else STEEL if (i + j) % 2 else STEEL_D)
    return im
def tex_cord(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), CORD if (i + j) % 3 else CORD_D)
    return im

def boxes(p):
    out = []
    if p.get("face") == "can":
        out += [("can", (-1.6, -2.9, -6.6), (1.6, 0.1, -4.4), tex_tin), ("can_rim", (-2.0, -3.1, -4.6), (2.0, 0.3, -4.2), tex_flat(RUBBER_L, 3)),
                ("can_tape", (-1.7, -1.7, -6.0), (1.7, -1.1, -4.3), tex_flat(TAPE, 3))]
    if p.get("face") == "cloth":
        cc = CLOTH[p.get("cloth", "khaki")]
        out += [("cloth_tail1", (-1.0, -3.0, 4.2), (-0.1, -0.2, 4.7), tex_flat(sh(cc, 0.85), 4)),
                ("cloth_tail2", (0.2, -3.0, 4.2), (1.1, -0.8, 4.7), tex_flat(sh(cc, 0.85), 4))]
    if p.get("cap"):
        out.append(("cap_bobble", (-1.0, -9.6, -1.0), (1.0, -8.4, 1.0), tex_flat(sh(p["cap"], 1.1), 4)))
    cape = p.get("cape")
    if cape:
        L = 16.5 if p.get("leader") else 13.0                                          # 우두머리는 무릎까지
        out += [("cape_back", (-4.9, -0.5, 2.3), (4.9, L, 3.3), tex_fur(cape)),
                ("cape_sh_r", (-8.7, -1.4, -2.7), (-3.5, 1.6, 2.7), tex_fur(cape)),       # 어깨를 덮는 털 (팔 뼈)
                ("cape_sh_l", (3.5, -1.4, -2.7), (8.7, 1.6, 2.7), tex_fur(cape)),
                ("cape_collar", (-4.6, -1.4, -2.7), (4.6, 0.4, 3.3), tex_fur(cape))]
    if p.get("ghillie"):
        out += [("ghillie_back", (-5.0, -1.0, 2.3), (5.0, 11.0, 3.6), tex_leaf),
                ("ghillie_head", (-4.6, -9.4, -4.0), (4.6, -8.2, 4.4), tex_leaf),
                ("ghillie_sh_r", (-8.8, -1.2, -2.6), (-3.4, 1.4, 2.6), tex_leaf),
                ("ghillie_sh_l", (3.4, -1.2, -2.6), (8.8, 1.4, 2.6), tex_leaf)]
    nb = p.get("bones_belt", 0)                                                        # 허리에 매단 뼈 조각
    for i in range(nb):
        x = -3.6 + i * 2.4
        out.append((f"bone_b{i}", (x, 10.6, -2.75), (x + 0.8, 13.4 + (i % 2), -2.2), tex_bone))
    if p.get("bones_neck"):
        for i in range(min(3, p["bones_neck"])):
            x = -1.6 + i * 1.3
            out.append((f"bone_n{i}", (x, 2.2 + (i == 1) * 0.6, -2.7), (x + 0.6, 3.8 + (i == 1) * 0.6, -2.25), tex_bone))
    if p.get("fangs"):
        for i in range(5):
            x = -2.2 + i * 1.0
            out.append((f"fang{i}", (x, 2.6 + (1 if i in (1, 2, 3) else 0) * 0.6 + (i == 2) * 0.4, -2.75), (x + 0.5, 4.4 + (i == 2) * 0.8, -2.3), tex_bone))
    for i in range(p.get("cans", 0)):                                                  # 몰이용 깡통 (오른 · 왼 엉덩이, 끈에 매달림)
        sx = -4.6 if i % 2 == 0 else 4.1
        z = -1.4 + (i // 2) * 2.0
        out += [(f"can_b{i}", (sx, 11.0, z - 0.8), (sx + 0.9 * (1 if sx > 0 else 1) + 0.6, 13.4, z + 0.8), tex_tin),
                (f"can_cord{i}", (sx + 0.4, 9.6, z - 0.1), (sx + 0.7, 11.0, z + 0.1), tex_cord)]
    if p.get("trap_chain"):                                                            # 덫꾼: 사슬 뭉치 · 끈 다발 (허리)
        out += [("chain_coil", (3.9, 9.4, -1.6), (5.1, 12.8, 1.6), tex_chain),
                ("cord_bundle", (-5.0, 9.6, -1.2), (-4.0, 12.2, 1.2), tex_cord)]
    if p.get("horn_strap"):                                                            # 뿔나팔: 어깨끈에 걸려 배 앞에 비스듬히 (넓은 입 = 왼쪽 아래 · 검은 끝 = 오른쪽 위)
        out += [("horn_0", (1.4, 8.6, -4.0), (3.8, 11.0, -2.2), tex_horn),
                ("horn_1", (0.2, 7.4, -3.6), (2.2, 9.2, -2.2), tex_horn),
                ("horn_2", (-1.0, 6.4, -3.4), (0.6, 7.8, -2.2), tex_horn),
                ("horn_3", (-1.8, 5.6, -3.2), (-0.8, 6.8, -2.3), tex_horn_tip)]
    if p.get("bracelet"): pass
    return out

SKIN_L, SKIN_M, SKIN_D = C("c89a78"), C("b07f5e"), C("7a5238")
HAIR_B, HAIR_D, HAIR_G, HAIR_R = C("2a221c"), C("3e2e22"), C("5a5650"), C("5a3a24")
PEOPLE = {
    "leader": dict(title="우두머리 — 멧돼지 가죽 큰 망토 · 뿔나팔 · 송곳니 목걸이", skin=SKIN_M, hair=HAIR_G, hair_len=1, beard=True, mud=4,
                   face=None, leader=True, cape="boar", fangs=True, horn_strap=True, shirt=C("4e4a3a"), pants=C("3e3a30"), bones_belt=2, roll=7),
    "beater_a": dict(title="몰이꾼 A — 사슴 가죽 · 천 마스크(카키) · 깡통 둘", skin=SKIN_L, hair=HAIR_D, hair_len=2, mud=3, face="cloth", cloth="khaki",
                     cape="deer", shirt=C("4e5a3e"), pants=C("4a4436"), cans=2, bones_neck=2, roll=6),
    "beater_b": dict(title="몰이꾼 B — 회갈 염소 가죽 · 깡통 방독면 · 털모자", skin=SKIN_D, hair=HAIR_B, hair_len=2, mud=2, face="can",
                     cape="goat", cap=C("5a4a38"), shirt=C("6a5644"), pants=C("3a3a36"), cans=3, bones_belt=1, roll=6, bracelet="r"),
    "trapper_a": dict(title="덫꾼 A — 풀잎 위장 덮개 · 천 마스크(숯색) · 덫 사슬", skin=SKIN_M, hair=HAIR_B, hair_len=1, mud=5, face="cloth", cloth="char",
                      ghillie=True, shirt=C("4a4a44"), pants=C("3e3a30"), trap_chain=True, bones_belt=1, roll=7),
    "trapper_b": dict(title="덫꾼 B — 풀잎 덮개 · 맨얼굴 흙칠 · 수염", skin=SKIN_L, hair=HAIR_R, hair_len=2, beard=True, mud=5, face=None,
                      ghillie=True, shirt=C("5a5040"), pants=C("4a4436"), trap_chain=True, roll=6, bracelet="l"),
    "shooter": dict(title="사수 — 사냥 조끼 · 사슴 가죽 · 털모자 · 천 마스크(흙색)", skin=SKIN_M, hair=HAIR_D, hair_len=1, mud=3, face="cloth", cloth="mud",
                    cape="deer", cap=C("3e4234"), vest=C("4a4232"), shirt=C("5e4a3a"), pants=C("3a3a36"), bones_neck=3, roll=6),
}

def sheet(key, out_dir):
    p = PEOPLE[key]; img = build(p, D_seed("hf_" + key)); bx = boxes(p)
    views = [render(img, bx, v, 3) for v in ("front", "right", "back")]
    W = sum(v.width for v in views) + 160; H = views[0].height + 90
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    x = 120
    for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
        d.text((x + v.width // 2, 30), name, font=font(22), fill=(230, 230, 235), anchor="mm"); sh_.paste(v, (x, 60), v); x += v.width + 20
    d.text((12, 60 + views[0].height // 2), "굶주린 송곳니\n" + p["title"].split(" — ")[0], font=font(15), fill=(200, 200, 205))
    sh_.save(os.path.join(out_dir, f"hungry_fang_{key}_3view.png"))
    img.save(os.path.join(out_dir, f"hungry_fang_{key}_skin.png"))
    return img, bx

# ---------------------------------------------------------------- 소품 (덫 · 표시 · 미끼 · 뿔나팔) — 1칸 = 16px, 바닥 y = 24
def tex_jaw(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for j in range(h):
        for i in range(w):
            if j == 0 and i % 2 == 1: continue                                         # 톱니 (위 가장자리 들쭉날쭉)
            im.putpixel((i, j), (RUST if R.random() < 0.3 else STEEL_D if j > 0 else STEEL) + (255,))
    return im
def tex_meat(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w):
            c = C("8a2a24") if (i * 3 + j * 5) % 7 else C("c8a890")                    # 살 + 흰 지방 줄
            if R.random() < 0.15: c = C("5a1a16")
            im.putpixel((i, j), c)
    return im
def tex_wood(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), C("6a5034") if (j + i * 3) % 5 else C("4e3a26"))
    return im
def tex_sapling(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), C("5a4a30") if (i + j) % 4 else C("6e6a3c"))
    return im
def tex_grass(w, h, face, R):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for i in range(w):
        top = R.randint(0, max(0, h - 1))
        for j in range(top, h): im.putpixel((i, j), R.choice([GRASS, LEAF, C("6a7a44")]) + (255,))
    return im
# ---- 가짜 보급 (12/12 변경: 미끼 = 가짜 보급 연기) — 진짜 보급 상자(14×11×12)와 비슷한 크기 · 군용 띠 대신 밧줄 · 삐뚤게 칠한 초록 줄
CRATE, CRATE_D, CRATE_L, PAINT = C("8a6a44"), C("5e4630"), C("a4845a"), C("4a7a3a")
def tex_crate(w, h, face, R):
    """널빤지: 옆면은 가로 널(3px + 틈), 윗면은 세로 널. 널마다 색이 조금 다름 · 못 자국 · 손으로 칠한 삐뚠 초록 줄"""
    im = Image.new("RGB", (w, h))
    vertical = face in ("top", "bottom")
    shade = [0.92 + 0.16 * R.random() for _ in range(64)]
    for j in range(h):
        for i in range(w):
            a, b = (i, j) if not vertical else (j, i)
            k = b // 4
            c = CRATE_D if b % 4 == 3 else sh(CRATE, shade[k % 64])
            if b % 4 != 3 and R.random() < 0.12: c = sh(c, 0.9)                          # 나뭇결
            im.putpixel((i, j), c)
    if not vertical:
        for j in range(h):
            if j % 4 == 1:
                for i in (1, w - 2):
                    if 0 <= i < w: im.putpixel((i, j), C("3a3632"))                   # 못 자국
        if h >= 6:
            for i in range(w):
                y = int(h * 0.45 + (i - w / 2) * 0.12 + math.sin(i * 0.9) * 0.6)
                for t in (0, 1):
                    if 0 <= y + t < h and R.random() < 0.85: im.putpixel((i, y + t), PAINT if R.random() < 0.8 else sh(PAINT, 1.2))
    return im
def tex_rope(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), C("a08a5a") if (i + j) % 3 else C("7a6844"))
    return im
def tex_drum(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w):
            c = RUST if R.random() < 0.35 else C("5a5048") if R.random() < 0.5 else C("6e4a30")
            if j in (h // 3, 2 * h // 3): c = sh(c, 0.75)                               # 테두리 골
            if j < h * 0.3 and R.random() < 0.5: c = C("2a2622")                         # 윗부분 그을음
            im.putpixel((i, j), c)
    return im
def tex_embers(w, h, face, R):
    im = Image.new("RGB", (w, h), C("1a1614"))
    for j in range(h):
        for i in range(w):
            if R.random() < 0.18: im.putpixel((i, j), R.choice([C("d86a1c"), C("f0a030"), C("8a2a10")]))
    return im
def tex_rag(w, h, face, R):
    im = Image.new("RGB", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), C("4a4038") if R.random() < 0.6 else C("2e2824"))
    return im

PROPS = {
    "bear_trap": ("발덫 — 녹슨 톱니 집게 · 사슬 말뚝 · 풀에 반쯤 덮임", [
        ("plate", (-5, 22.6, -5), (5, 24, 5), tex_flat(STEEL_D, 10)), ("pan", (-1.6, 21.9, -1.6), (1.6, 22.6, 1.6), tex_flat(STEEL, 4)),
        ("jaw_r", (-6.2, 19.4, -5), (-5.0, 23.6, 5), tex_jaw), ("jaw_l", (5.0, 19.4, -5), (6.2, 23.6, 5), tex_jaw),
        ("spring_r", (-8.6, 22.8, -0.8), (-5.0, 23.8, 0.8), tex_flat(STEEL_D, 4)), ("spring_l", (5.0, 22.8, -0.8), (8.6, 23.8, 0.8), tex_flat(STEEL_D, 4)),
        ("chain", (5.0, 23.2, 3.0), (11.0, 23.8, 3.6), tex_chain), ("stake", (10.6, 17.0, 2.6), (11.8, 24, 3.8), tex_wood),
        ("grass1", (-9, 19.5, -6.5), (-3, 24, -5.5), tex_grass), ("grass2", (2, 20.5, -6.5), (9, 24, -5.6), tex_grass)]),
    "snare": ("올가미 — 휜 어린나무 + 바닥의 끈 고리", [
        ("trunk", (-7.6, 4.0, -0.6), (-6.4, 24, 0.6), tex_sapling), ("bend", (-7.6, 3.0, -0.6), (1.0, 4.2, 0.6), tex_sapling),
        ("bend2", (0.6, 3.6, -0.5), (2.6, 4.8, 0.5), tex_sapling), ("line", (2.0, 4.8, -0.15), (2.3, 21.0, 0.15), tex_cord),
        ("loop_f", (-1.4, 23.2, -3.4), (5.6, 23.7, -2.9), tex_cord), ("loop_b", (-1.4, 23.2, 2.9), (5.6, 23.7, 3.4), tex_cord),
        ("loop_r", (-1.4, 23.2, -3.4), (-0.9, 23.7, 3.4), tex_cord), ("loop_l", (5.1, 23.2, -3.4), (5.6, 23.7, 3.4), tex_cord),
        ("peg", (1.6, 20.4, -0.5), (2.6, 24, 0.5), tex_wood), ("grass", (-9, 20, -5), (-4, 24, -4), tex_grass)]),
    "marker_knot": ("덫 표시 ① — 끈 매듭을 묶은 막대", [
        ("stick", (-0.7, 8.0, -0.7), (0.7, 24, 0.7), tex_wood), ("knot1", (-1.1, 9.0, -1.1), (1.1, 10.4, 1.1), tex_cord),
        ("knot2", (-1.0, 11.2, -1.0), (1.0, 12.2, 1.0), tex_cord), ("tail1", (1.0, 10.4, -0.2), (1.4, 15.6, 0.2), tex_cord),
        ("tail2", (-1.4, 10.4, -0.2), (-1.0, 14.0, 0.2), tex_cord), ("bone", (1.0, 13.0, -0.5), (1.9, 16.4, 0.5), tex_bone)]),
    "marker_bones": ("덫 표시 ② — 작은 짐승 뼈 무더기", [
        ("b1", (-5, 22.8, -1), (3, 24, 0.2), tex_bone), ("b2", (-2, 22.6, -3.5), (-0.8, 24, 4), tex_bone),
        ("b3", (1, 21.8, 0.6), (6, 23.0, 1.8), tex_bone), ("b4", (-4, 21.6, 1.5), (0.5, 22.8, 2.6), tex_bone),
        ("knob1", (-5.6, 22.2, -1.4), (-4.4, 24, 0.6), tex_bone), ("knob2", (2.6, 22.4, -1.4), (3.8, 24, 0.6), tex_bone)]),
    "meat_bait": ("고기 미끼 — 막대 끝에 매단 날고기 · 파리", [
        ("stake", (-0.7, 2.0, -0.7), (0.7, 24, 0.7), tex_wood), ("bar", (-3.4, 3.0, -0.5), (3.4, 4.0, 0.5), tex_wood),
        ("hook", (1.8, 4.0, -0.2), (2.2, 6.0, 0.2), tex_flat(STEEL, 4)), ("meat", (-0.4, 6.0, -2.2), (4.6, 12.6, 2.2), tex_meat),
        ("drip", (1.6, 12.6, -0.3), (2.2, 14.0, 0.3), tex_flat(C("5a1a16"), 3)), ("stain", (-3, 23.6, -3), (5, 24, 3), tex_flat(C("4a2a1e"), 6))]),
    "fake_crate": ("가짜 보급 상자 — 밧줄로 묶은 나무 상자 · 삐뚤게 칠한 초록 줄 · 못 자국", [
        ("body", (-7, 13, -6), (7, 24, 6), tex_crate), ("lid", (-7.4, 12.2, -6.4), (7.4, 13.2, 6.4), tex_crate),
        ("rope_af", (-4.6, 12.0, -6.7), (-3.8, 24, -6.0), tex_rope), ("rope_ab", (-4.6, 12.0, 6.0), (-3.8, 24, 6.7), tex_rope), ("rope_at", (-4.6, 11.9, -6.7), (-3.8, 12.2, 6.7), tex_rope),
        ("rope_bf", (3.6, 12.0, -6.7), (4.4, 24, -6.0), tex_rope), ("rope_bb", (3.6, 12.0, 6.0), (4.4, 24, 6.7), tex_rope), ("rope_bt", (3.6, 11.9, -6.7), (4.4, 12.2, 6.7), tex_rope),
        ("knot", (-5.0, 11.4, -1.0), (-3.4, 11.9, 1.0), tex_rope), ("tail", (-4.8, 12.4, -7.0), (-4.2, 16.0, -6.7), tex_rope)]),
    "smoke_drum": ("연기 기름통 — 녹슨 통 속 젖은 넝마가 타며 회색 신호 연기 · 불씨 · 그을음", [
        ("wall_n", (-5, 10, -5), (5, 24, -4), tex_drum), ("wall_s", (-5, 10, 4), (5, 24, 5), tex_drum),
        ("wall_w", (-5, 10, -4), (-4, 24, 4), tex_drum), ("wall_e", (4, 10, -4), (5, 24, 4), tex_drum),
        ("bottom", (-4, 23, -4), (4, 24, 4), tex_flat(C("3a3028"), 6)),
        ("rim_n", (-5.4, 9.4, -5.4), (5.4, 10.0, -4.4), tex_flat(STEEL_D, 6)), ("rim_s", (-5.4, 9.4, 4.4), (5.4, 10.0, 5.4), tex_flat(STEEL_D, 6)),
        ("rim_w", (-5.4, 9.4, -4.4), (-4.4, 10.0, 4.4), tex_flat(STEEL_D, 6)), ("rim_e", (4.4, 9.4, -4.4), (5.4, 10.0, 4.4), tex_flat(STEEL_D, 6)),
        ("embers", (-4.0, 11.4, -4.0), (4.0, 12.0, 4.0), tex_embers),
        ("rag1", (-5.9, 9.6, -2.2), (-5.2, 14.2, 0.4), tex_rag), ("rag2", (1.6, 9.6, 5.2), (4.0, 13.2, 5.9), tex_rag),
        ("rag3", (-1.5, 10.6, -2.0), (2.0, 11.4, 1.5), tex_rag)]),
    "horn": ("뿔나팔 — 우두머리 손에 드는 휜 뿔 (아이템 아님)", [
        ("h0", (-6, 9.0, -1.4), (-2.6, 12.0, 1.4), tex_horn), ("h1", (-2.8, 9.6, -1.2), (0.6, 12.2, 1.2), tex_horn),
        ("h2", (0.4, 10.6, -1.0), (3.4, 12.6, 1.0), tex_horn), ("h3", (3.2, 11.8, -0.8), (5.6, 13.4, 0.8), tex_horn),
        ("h4", (5.4, 13.2, -0.6), (7.0, 14.8, 0.6), tex_horn_tip), ("mouth", (-6.6, 9.4, -1.2), (-6.0, 11.6, 1.2), tex_flat(HORN_T, 3)),
        ("strap", (-3.0, 7.0, -0.2), (3.4, 9.6, 0.2), tex_cord)]),
}

def iso(bx, S=12, W=430, H=470, ground=True, flip=False):
    """등각 렌더: 보는 쪽에서 보이는 세 면(위 · 가까운 두 옆면)만, 먼 상자부터 칠함. 좌표 y 아래 +. flip: 반대편에서 봄."""
    R = random.Random(7)
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    ox, oy = W / 2, H * 0.40
    def P(x, y, z): return (ox + (x - z) * 0.866 * S, oy + (x + z) * 0.5 * S + (y - 12) * S)
    items = list(bx)
    if ground: items = [("ground", (-8, 24, -8), (8, 25.2, 8), tex_flat(C("4a5a32"), 8))] + items
    boxes = []
    for name, f, t, fn in items:
        (x0, y0, z0), (x1, y1, z1) = f, t
        if flip: x0, x1, z0, z1 = -x1, -x0, -z1, -z0
        boxes.append((name, x0, y0, z0, x1, y1, z1, fn))
    boxes.sort(key=lambda b: (b[0] != "ground", (b[1] + b[4]) / 2 + (b[3] + b[6]) / 2, -(b[2] + b[5]) / 2))
    near_z, near_x = ("front", "right") if flip else ("back", "left")
    for name, x0, y0, z0, x1, y1, z1, fn in boxes:
        dx, dy, dz = x1 - x0, y1 - y0, z1 - z0
        faces = [("top", max(1, round(dx)), max(1, round(dz)), lambda u, v: (x0 + u * dx, y0, z0 + v * dz), 1.0),
                 (near_z, max(1, round(dx)), max(1, round(dy)), lambda u, v: (x0 + u * dx, y0 + v * dy, z1), 0.82),
                 (near_x, max(1, round(dz)), max(1, round(dy)), lambda u, v: (x1, y0 + v * dy, z0 + u * dz), 0.66)]
        for face, tw, th, pos, shade in faces:
            tex = fn(tw, th, face, R).convert("RGBA")
            for j in range(th):
                for i in range(tw):
                    c = tex.getpixel((i, j))
                    if c[3] == 0: continue
                    col = tuple(int(v * shade) for v in c[:3])
                    quad = [P(*pos(i / tw, j / th)), P(*pos((i + 1) / tw, j / th)), P(*pos((i + 1) / tw, (j + 1) / th)), P(*pos(i / tw, (j + 1) / th))]
                    d.polygon(quad, fill=col + (255,))
    return im

def props_sheet(out_dir):
    cells = []
    for key, (title, bx) in PROPS.items():
        cells.append((iso(bx), iso(bx, flip=True), title))
    cw = cells[0][0].width; ch = cells[0][0].height
    cols = 3; rows = (len(cells) + cols - 1) // cols
    W = cols * (cw * 2 + 40) + 40; H = rows * (ch + 90) + 80
    im = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(im)
    d.text((20, 16), "굶주린 송곳니 — 덫 · 미끼 · 뿔나팔 소품 (위에서 비스듬히 · 앞뒤 두 방향, 바닥 = 풀 1칸)", font=font(24), fill=(236, 220, 190))
    for n, (f, r, t) in enumerate(cells):
        x = 30 + (n % cols) * (cw * 2 + 40); y = 70 + (n // cols) * (ch + 90)
        im.paste(f, (x, y), f); im.paste(r, (x + cw + 10, y), r)
        name, _, rest = t.partition(" — ")
        d.text((x + 4, y + ch + 8), name, font=font(18), fill=(230, 230, 235))
        d.text((x + 4, y + ch + 34), rest, font=font(14, False), fill=(170, 174, 180))
    im.save(os.path.join(out_dir, "hungry_fang_props.png"))

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE
    imgs = {k: sheet(k, out) for k in PEOPLE}
    cols = []
    for k in PEOPLE:
        img, bx = imgs[k]
        cols.append((render(img, bx, "front", 3, S=8, pad=20), render(img, bx, "back", 3, S=8, pad=20), PEOPLE[k]["title"]))
    cw = cols[0][0].width; ch = cols[0][0].height
    W = len(cols) * (cw + 10) + 40; H = ch * 2 + 210
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    d.text((20, 14), "굶주린 송곳니 — 짐승 가죽 망토 · 뼈 장식 · 흙칠 얼굴 (위: 정면 · 아래: 후면)", font=font(22), fill=(236, 220, 190))
    for i, (f, b, t) in enumerate(cols):
        x = 20 + i * (cw + 10)
        sh_.paste(f, (x, 60), f); sh_.paste(b, (x, 60 + ch), b)
        head, _, rest = t.partition(" — ")
        d.text((x + cw // 2, 70 + ch * 2), head, font=font(16), fill=(230, 230, 235), anchor="mm")
        for jj, l2 in enumerate(rest.split(" · ")):
            d.text((x + cw // 2, 94 + ch * 2 + jj * 19), l2, font=font(13, False), fill=(160, 164, 170), anchor="mm")
    sh_.save(os.path.join(out, "hungry_fang_lineup.png"))
    props_sheet(out)
    print("ok")

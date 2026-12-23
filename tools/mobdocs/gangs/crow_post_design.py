"""까마귀 우편 (정보상, 12/11 v5) — 콘셉트 스킨 + 덧붙는 상자 + 3면도 + 까마귀 표식 + 까마귀 단말기 그림.
방향 (사용자 12/11): 현실판. 겉보기엔 앳된 얼굴의 젊은 정보상들이지만 노련하다. 옷은 캐주얼,
정보를 들고 다니는 가방 · 서류 · 지도, 그리고 이들만의 고유 장비 '까마귀 단말기'(손바닥만 한 튼튼한 휴대 단말기).
상표 · 로고 · 글자 없음. 가상 디자인 (실제 조직 표시 없음).
python3 tools/mobdocs/gangs/crow_post_design.py <출력폴더>"""
import os, sys, random
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
C, sh = D.C, D.sh

INK, INK_D = C("1c1d20"), C("131416")
PAPER, PAPER_D, PAPER_L = C("d6d0bf"), C("b4ad9a"), C("e8e3d6")
TAB_Y, TAB_R, TAB_B = C("c9b25a"), C("a8574a"), C("5a7a9a")                                # 메모 색 탭 (작게)
CROW = C("e4e2dc")                                                                         # 흰 까마귀 스티커 · 패치
SCREEN, SCREEN_L, SCREEN_D = C("2f4a3a"), C("7fc49a"), C("1a2a20")                         # 단말기 화면 (옅은 초록 글줄)
CASE, CASE_D, CASE_L = C("26282c"), C("1a1b1e"), C("3a3d42")
SOLE_W = C("d8d8d4")

def face(S, fx, fy, p):
    """앳된 얼굴: 2칸 높이 눈 + 눈빛 하이라이트, 작은 입, 옅은 볼"""
    sk = p["skin"]; skd = sh(sk, 0.86); iris = p.get("iris", C("3a2a22"))
    for j in range(8):
        for i in range(8): S.put(fx + i, fy + j, S.jit(sk, 1))
    for i in (1, 2, 5, 6): S.put(fx + i, fy + 3, sh(p["hair"], 1.1))                      # 눈썹
    for (a, b) in ((1, 2), (6, 5)):                                                        # (흰자 쪽, 눈동자 쪽)
        S.put(fx + a, fy + 4, sh(iris, 0.7)); S.put(fx + b, fy + 4, iris)                  # 윗눈꺼풀 · 눈동자 위
        S.put(fx + a, fy + 5, C("eeeae4")); S.put(fx + b, fy + 5, sh(iris, 1.25))            # 흰자 · 눈동자 아래
    S.put(fx + 2, fy + 4, sh(iris, 1.6)); S.put(fx + 5, fy + 4, sh(iris, 1.6))              # 눈빛 하이라이트
    S.put(fx + 1, fy + 6, sh(sk, 0.95)); S.put(fx + 6, fy + 6, sh(sk, 0.95))
    S.put(fx + 1, fy + 6, (min(255, sk[0] + 14), sk[1], sk[2]))                             # 옅은 볼
    S.put(fx + 6, fy + 6, (min(255, sk[0] + 14), sk[1], sk[2]))
    S.put(fx + 3, fy + 6, sh(sk, 0.8)); S.put(fx + 4, fy + 6, sh(sk, 0.8))                   # 작은 입
    S.put(fx + 3, fy + 7, skd); S.put(fx + 4, fy + 7, skd)

def hair(S, p):
    """머리 (맨 층 + 모자 층으로 앞머리 · 옆머리 볼륨)"""
    hc = p["hair"]; hd = sh(hc, 0.78); hl = sh(hc, 1.25)
    H = D.face_rects(0, 0, 8, 8, 8)
    for k in ("top", "back"):
        x, y, w, h = H[k]
        for j in range(h):
            for i in range(w): S.put(x + i, y + j, S.jit(hc if (i + j) % 5 else hd, 2))
    for k in ("right", "left"):
        x, y, w, h = H[k]
        for j in range(h):
            for i in range(w):
                front = (i >= 5) if k == "right" else (i <= 2)
                if j < 3 or not front or (p["style"] == "bob" and j < 7): S.put(x + i, y + j, S.jit(hc if (i + j) % 4 else hd, 2))
                else: S.put(x + i, y + j, S.jit(p["skin"], 1))
        ex = x + (5 if k == "right" else 2)
        if p["style"] != "bob": S.put(ex, y + 4, sh(p["skin"], 0.85)); S.put(ex, y + 5, sh(p["skin"], 0.85))   # 귀
    fx, fy, _, _ = H["front"]
    face(S, fx, fy, p)
    fringe = {"messy": ["XXXXXXXX", "XXXXXXXX", "X.XX.X.X"], "bob": ["XXXXXXXX", "XXXXXXXX", "XX.XX.XX"],
              "short": ["XXXXXXXX", "XX.XXX.X", "........"]}[p["style"]]
    for j, row in enumerate(fringe):
        for i, ch in enumerate(row):
            if ch == "X": S.put(fx + i, fy + j, S.jit(hl if (j == 0 and i % 3 == 1) else hc, 2))
    if p["style"] == "bob":                                                                # 단발 옆선이 얼굴 옆을 감쌈
        for j in range(3, 7): S.put(fx, fy + j, hd); S.put(fx + 7, fy + j, hd)
    # 모자 층: 앞머리 삐침 · 옆머리 볼륨 (모자 쓴 사람은 따로)
    HT = D.face_rects(32, 0, 8, 8, 8)
    hx, hy, _, _ = HT["front"]
    tufts = {"messy": [(0, 0), (2, 0), (3, 1), (6, 0), (7, 1), (1, 2), (4, 2)], "bob": [(0, 3), (7, 3), (0, 4), (7, 4), (0, 5), (7, 5), (0, 6), (7, 6)],
             "short": []}[p["style"]]
    for (i, j) in tufts: S.put(hx + i, hy + j, S.jit(hc, 2))
    if p["style"] == "bob":
        for k in ("right", "left", "back"):
            x, y, w, h = HT[k]
            for j in range(2, 7):
                for i in range(w): S.put(x + i, y + j, S.jit(hc if (i + j) % 3 else hd, 2))
    if p["style"] == "messy":
        for k in ("top",):
            x, y, w, h = HT[k]
            for (i, j) in ((1, 2), (3, 5), (5, 1), (6, 6), (2, 6)): S.put(x + i, y + j, hl)

def top(S, p):
    """윗옷: 맨 층 = 안에 입은 티, 겉 층 = 바람막이 / 가디건 / 후드티+조끼"""
    B = D.face_rects(16, 16, 8, 12, 4); J = D.face_rects(16, 32, 8, 12, 4)
    tee, out_c = p["tee"], p["outer"]; od, ol = sh(out_c, 0.82), sh(out_c, 1.15)
    for k, (x, y, w, h) in B.items(): S.rect(x, y, w, h, tee, 1)
    kind = p["kind"]
    for k in ("front", "back", "right", "left", "top"):
        x, y, w, h = J[k]
        for j in range(h):
            for i in range(w):
                if kind == "cardigan" and k == "front" and 2 <= i <= 5 and j < 10: continue   # 앞이 트인 가디건 (안의 티가 보임)
                c = out_c
                if kind == "cardigan" and (i + j * 2) % 4 == 0: c = sh(out_c, 0.93)          # 니트 결
                if k != "top" and j == h - 1: c = od                                        # 밑단
                S.put(x + i, y + j, S.jit(c, 1))
    jx, jy, _, _ = J["front"]
    if kind == "windbreaker":
        for i in range(8): S.put(jx + i, jy, ol)                                             # 세운 깃 윗단
        for j in range(0, 6): S.put(jx + 4, jy + j, C("4a4e54"))                             # 반지퍼
        S.put(jx + 4, jy + 6, C("8a8e96"))
        for i in range(8): S.put(jx + i, jy + 3, sh(out_c, 0.9))                             # 가슴 절개선
        for i in (1, 2, 5, 6): S.put(jx + i, jy + 8, od)                                     # 앞주머니
        for k in ("right", "left"):
            x, y, w, h = J[k]
            for j in range(3, h - 1): S.put(x + 1, y + j, ol)
    elif kind == "cardigan":
        for j in range(0, 10): S.put(jx + 1, jy + j, ol); S.put(jx + 6, jy + j, ol)           # 앞단 (리브)
        for j in (2, 5, 8): S.put(jx + 1, jy + j, C("6a5a48"))                               # 나무 단추
        for i in range(2, 6): S.put(jx + i, jy, sh(p["tee"], 1.2))                            # 티 목둘레
    else:  # hoodie + utility vest
        for j in range(0, 12):
            for i in range(8):
                if i in (0, 1, 6, 7) or j < 1: S.put(jx + i, jy + j, S.jit(p["vest"], 1))      # 조끼 앞판
        for (i0, j0) in ((0, 3), (6, 3), (0, 7), (6, 7)):                                    # 조끼 주머니 + 삐죽 나온 쪽지
            S.put(jx + i0, jy + j0, sh(p["vest"], 0.8)); S.put(jx + i0 + 1, jy + j0, sh(p["vest"], 0.8))
            S.put(jx + i0 + (1 if i0 == 0 else 0), jy + j0 - 1, PAPER); S.put(jx + i0 + (1 if i0 == 0 else 0), jy + j0 - 2, PAPER_D)
        S.put(jx + 3, jy + 1, C("7a7e86")); S.put(jx + 4, jy + 1, C("7a7e86"))                 # 후드 끈 (짧게)
        bx_, by_, _, _ = J["back"]
        for j in range(0, 12):
            for i in range(8): S.put(bx_ + i, by_ + j, S.jit(p["vest"], 1))
        for i in range(1, 7): S.put(bx_ + i, by_, sh(out_c, 1.05)); S.put(bx_ + i, by_ + 1, out_c)   # 등에 늘어진 후드
        for k in ("right", "left"):
            x, y, w, h = J[k]
            for j in range(0, 10):
                for i in (0, 3): S.put(x + i, y + j, S.jit(p["vest"], 1))
    # 끈 (가방 · 목걸이 줄)
    for (kind_, k_) in p.get("straps", ()):
        if kind_ == "cross":   # 왼어깨 → 오른 허리 (몹 기준)
            for k in range(11):
                xx, yy = jx + 7 - (k * 7) // 10, jy + k
                S.put(xx, yy, p["strap"])
            bx_, by_, _, _ = J["back"]
            for k in range(11): S.put(bx_ + (k * 7) // 10, by_ + k, p["strap"])
        elif kind_ == "lanyard":   # 목걸이 줄 (단말기)
            for k in range(4): S.put(jx + 2 + k // 2, jy + k, p["strap"]); S.put(jx + 5 - k // 2, jy + k, p["strap"])
    # 소매
    def arm(u, v, su, sv, left):
        A = D.face_rects(u, v, 4, 12, 4); Sl = D.face_rects(su, sv, 4, 12, 4)
        for k, (x, y, w, h) in A.items():
            S.rect(x, y, w, h, p["skin"], 1)
            if k not in ("top", "bottom"):
                for j in range(0, 4): 
                    for i in range(w): S.put(x + i, y + j, tee)
        for k in ("front", "back", "right", "left", "top"):
            x, y, w, h = Sl[k]
            n = h if k == "top" else p.get("sleeve", 10)
            for j in range(n):
                for i in range(w):
                    c = p["outer"] if kind != "hoodie_vest" else p["outer"]
                    if kind == "cardigan" and (i + j * 2) % 4 == 0: c = sh(c, 0.93)
                    if j == n - 1 and k != "top": c = sh(p["outer"], 0.82)                 # 소매 끝 (걷어 올림)
                    S.put(x + i, y + j, S.jit(c, 1))
        if left and p.get("patch") == "sleeve":
            x, y, w, h = Sl["left"]; S.put(x + 1, y + 2, CROW); S.put(x + 2, y + 2, CROW); S.put(x + 2, y + 1, CROW)
    arm(40, 16, 40, 32, False); arm(32, 48, 48, 48, True)

def bottom(S, p):
    pc = p["pants"]; pd = sh(pc, 0.82); pl = sh(pc, 1.12)
    def leg(u, v, su, sv, outer):
        Lg = D.face_rects(u, v, 4, 12, 4)
        for k, (x, y, w, h) in Lg.items():
            for j in range(h):
                for i in range(w):
                    c = pc
                    if p.get("denim") and (i + j) % 3 == 0: c = sh(pc, 1.06)                 # 데님 결
                    S.put(x + i, y + j, S.jit(c, 1))
            if k not in ("top", "bottom"):
                for i in range(w):
                    S.put(x + i, y + 9, pd if p.get("cuff") else pc)                          # 접어 올린 밑단
                    S.put(x + i, y + 10, p["shoe"]); S.put(x + i, y + 11, SOLE_W)
                if k == "front": S.put(x + 1, y + 10, sh(p["shoe"], 1.3)); S.put(x + 2, y + 10, sh(p["shoe"], 1.3))   # 신발끈
            if k == "bottom": S.rect(x, y, w, h, SOLE_W, 0)
        if p.get("cargo"):
            x, y, w, h = Lg[outer]
            for j in range(4, 7):
                for i in range(1, 3): S.put(x + i, y + j, pd if j == 4 else pl)
    leg(0, 16, 0, 32, "right"); leg(16, 48, 0, 48, "left")

def build(p, seed):
    S = D.Skin(seed)
    hair(S, p); top(S, p); bottom(S, p)
    return S.img

# ── 덧붙는 상자 그림
def flat(c, edge=None):
    def f(w, h, face, R):
        im = Image.new("RGB", (w, h), c)
        if edge:
            for i in range(w): im.putpixel((i, h - 1), edge)
        return im
    return f
def tex_terminal(w, h, face, R):
    """까마귀 단말기: 검은 고무 케이스 · 작은 초록 화면(글줄) · 버튼 · 흰 까마귀 스티커"""
    im = Image.new("RGB", (w, h), CASE)
    for i in range(w): im.putpixel((i, 0), CASE_L); im.putpixel((i, h - 1), CASE_D)
    if face == "front" and w >= 3 and h >= 4:
        sh_ = max(2, h // 2)
        for j in range(1, sh_):
            for i in range(1, w - 1): im.putpixel((i, j), SCREEN)
        for j in range(1, sh_, 1):
            for i in range(1, w - 1):
                if (i + j) % 3 != 0 and j % 2 == 1: im.putpixel((i, j), SCREEN_L)           # 글줄
        for i in range(1, w - 1, 2): im.putpixel((i, sh_ + 1 if sh_ + 1 < h - 1 else h - 2), C("5a5e66"))   # 버튼
        if h - 2 > sh_ + 1: im.putpixel((w - 2, h - 2), CROW)                               # 까마귀 스티커
    if face == "back" and w >= 2: im.putpixel((w // 2, h // 2), CROW)
    return im
def tex_bag(c, flap=True, sticker=False):
    def f(w, h, face, R):
        im = Image.new("RGB", (w, h), c)
        for i in range(w): im.putpixel((i, 0), sh(c, 1.18)); im.putpixel((i, h - 1), sh(c, 0.75))
        if face == "front" and flap and h >= 3:
            for i in range(w): im.putpixel((i, h // 3), sh(c, 0.78))
            im.putpixel((w // 2, h // 3 + 1), C("8a8070"))                                   # 버클
            if sticker and w >= 3: im.putpixel((1, h - 2), CROW)
        return im
    return f
def tex_papers(w, h, face, R):
    im = Image.new("RGB", (w, h), PAPER)
    for i in range(w):
        im.putpixel((i, 0), PAPER_L if i % 2 else PAPER_D)
    if face == "front" and w >= 3:
        im.putpixel((0, 0), TAB_Y); im.putpixel((w - 1, 0), TAB_B)
    return im
def tex_map(w, h, face, R):
    im = Image.new("RGB", (w, h), C("c8c0a8"))
    for j in range(h):
        for i in range(w):
            if (i * 2 + j) % 5 == 0: im.putpixel((i, j), C("8a9a7a"))                      # 지도 무늬
    return im
def tex_phones(w, h, face, R):
    im = Image.new("RGB", (w, h), INK)
    if face in ("right", "left") and h >= 2: im.putpixel((w // 2, h // 2), C("4a4d54"))
    return im
def tex_bucket(w, h, face, R):
    im = Image.new("RGB", (w, h), C("4a4c50"))
    if face != "top" and h >= 3:
        for i in range(w): im.putpixel((i, h - 1), C("3a3c40"))                             # 띠
    if face == "top": im = Image.new("RGB", (w, h), C("55575c"))
    return im

def boxes(p):
    out = []
    for b in p["boxes"]: out.append(b)
    return out

PEOPLE = {
    # 정보상 A: 헝클어진 머리, 올리브 바람막이(반지퍼) + 흰 티, 그레이 카고, 흰 스니커즈.
    #   목에 건 헤드폰, 목걸이 줄에 단 까마귀 단말기(가슴), 허리 크로스백에 접은 지도.
    "crow_a": dict(title="정보상 A — 바람막이 · 목걸이 단말기 · 크로스백", style="messy", hair=C("3a2a20"), skin=C("e0b896"),
                   kind="windbreaker", outer=C("4a5244"), tee=C("d8d6d0"), pants=C("55575c"), cargo=True, cuff=True, shoe=C("e6e6e2"),
                   strap=C("1e1f22"), straps=(("lanyard", 0), ("cross", 0)), patch="sleeve",
                   boxes=[("phones", (-4.6, -1.2, -1.6), (4.6, 0.6, 1.8), tex_phones),
                          ("terminal", (-1.4, 3.2, -3.0), (1.6, 7.0, -2.1), tex_terminal),
                          ("bag", (-5.2, 8.6, -3.2), (-0.6, 11.6, -2.0), tex_bag(C("2a2b2e"), sticker=True)),
                          ("map", (-4.8, 7.8, -2.9), (-3.0, 8.6, -2.3), tex_map)]),
    # 정보상 B: 단발, 버킷햇, 베이지 니트 가디건(앞 트임) + 남색 티, 연청 와이드 데님, 캔버스 스니커즈.
    #   메신저백 가득 서류(색 탭) + 말린 지도, 가방 끈에 단말기 꽂음.
    "crow_b": dict(title="정보상 B — 가디건 · 서류 가득 메신저백 · 버킷햇", style="bob", hair=C("1e1a18"), skin=C("ecc6a6"), iris=C("2a2018"),
                   kind="cardigan", outer=C("b8a68a"), tee=C("2a3240"), pants=C("6a7a8e"), denim=True, cuff=True, shoe=C("e2ddd2"),
                   strap=C("5a4232"), straps=(("cross", 0),), sleeve=9,
                   boxes=[("hat_brim", (-6.0, -7.0, -6.0), (6.0, -6.2, 6.0), tex_bucket),
                          ("hat_crown", (-4.7, -9.4, -4.7), (4.7, -6.6, 4.7), tex_bucket),
                          ("bag", (-6.8, 7.4, -2.8), (-4.0, 12.2, 2.6), tex_bag(C("6a4c36"), sticker=True)),
                          ("papers", (-6.4, 6.6, -2.2), (-4.4, 7.4, 1.8), tex_papers),
                          ("map", (-6.6, 5.4, 1.0), (-5.6, 7.6, 2.0), tex_map),
                          ("terminal", (2.2, 2.4, -2.9), (3.8, 5.2, -2.1), tex_terminal)]),
    # 정보상 C: 짧은 머리 + 뒤로 쓴 캡, 남색 후드티 + 검은 유틸리티 조끼(주머니마다 쪽지), 검은 조거, 회색 스니커즈.
    #   왼팔 손목 단말기, 등에 작은 백팩, 조끼 주머니의 쪽지.
    "crow_c": dict(title="정보상 C — 후드티 · 쪽지 조끼 · 손목 단말기", style="short", hair=C("6a4a30"), skin=C("c89a74"),
                   kind="hoodie_vest", outer=C("2e3648"), vest=C("1e1f22"), tee=C("2e3648"), pants=C("26272b"), cargo=False, shoe=C("8a8e96"),
                   strap=C("111214"), straps=(), patch="sleeve",
                   boxes=[("cap_top", (-4.7, -8.9, -4.7), (4.7, -6.9, 4.7), flat(C("1c1d20"), C("2a2b2f"))),
                          ("cap_brim", (-3.2, -7.4, 4.7), (3.2, -6.9, 7.2), flat(C("1c1d20"))),           # 뒤로 쓴 캡 챙
                          ("terminal", (8.0, 7.0, -1.6), (8.9, 9.8, 1.6), tex_terminal),                   # 왼손목 단말기
                          ("pack", (-3.2, 1.0, 2.2), (3.2, 7.4, 4.6), tex_bag(C("2a2b2e"), sticker=False))]),
}

def terminal_closeup(S=14):
    """까마귀 단말기 아이템 그림 (16×16) — 미리보기용"""
    art = ["................", "..........KK....", "..........KK....", "...KKKKKKKKKKK..", "..KLLLLLLLLLLLK.", "..KSGSSGGSGSSSK.",
           "..KSSSSSSSSSSSK.", "..KSGGSGSSGGSSK.", "..KSSSSSSSSSSSK.", "..KSGSGGGSSGSSK.", "..KKKKKKKKKKKKK.", "..KKBKKBKKBKKWK.",
           "..KKKKKKKKKKWWK.", "..KKBKKBKKBKKKK.", "...KKKKKKKKKKK..", "................"]
    col = {"K": CASE, "L": CASE_L, "S": SCREEN, "G": SCREEN_L, "B": C("5a5e66"), "W": CROW}
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for j, row in enumerate(art):
        for i, ch in enumerate(row):
            if ch in col: im.putpixel((i, j), col[ch] + (255,))
    return im.resize((16 * S, 16 * S), Image.NEAREST)

def mark_texture(S=4):
    """까마귀 표식: 벽에 흰 페인트로 그린 까마귀 옆모습 + 밑줄 세 개 (가상 표시) — 16×16, 미리보기는 S배"""
    art = ["................", "................", "....XXX.........", "...XXXXX........", ".XXXX.XX........", "...XXXXXX.......",
           "....XXXXXXX.....", "....XXXXXXXXX...", ".....XXXXXXXXXX.", "......XXXXX..XX.", ".......X.X......", ".......X.X......",
           "................", "..XXX.XXX.XXX...", "................", "................"]
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); R = random.Random(5)
    for j, row in enumerate(art):
        for i, ch in enumerate(row):
            if ch == "X":
                a = R.randint(200, 245)
                im.putpixel((i, j), (226, 224, 216, a) if R.random() > 0.12 else (196, 194, 186, a - 40))
    im.putpixel((5, 3), (30, 30, 34, 255))                                                      # 눈 (빈 자리)
    for (i, j) in ((9, 11), (13, 11), (4, 13)): im.putpixel((i, j), (210, 208, 200, 120))       # 흘러내림
    return im

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE
    cols = []
    for k, p in PEOPLE.items():
        img = build(p, D.D_seed(k)); bx = boxes(p)
        img.save(os.path.join(out, f"{k}_skin.png"))
        views = [D.render(img, bx, v, 3) for v in ("front", "right", "back")]
        W = sum(v.width for v in views) + 160; H = views[0].height + 90
        sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
        x = 120
        for v, name in zip(views, ("정면", "측면(오른쪽)", "후면")):
            d.text((x + v.width // 2, 30), name, font=D.font(22), fill=(230, 230, 235), anchor="mm"); sh_.paste(v, (x, 60), v); x += v.width + 20
        d.text((12, 60 + views[0].height // 2), "까마귀 우편\n" + p["title"].split(" — ")[0], font=D.font(15), fill=(200, 200, 205))
        sh_.save(os.path.join(out, f"{k}_3view.png"))
        cols.append((D.render(img, bx, "front", 3, S=8, pad=20), D.render(img, bx, "back", 3, S=8, pad=20), p["title"]))
    cw, ch = cols[0][0].width, cols[0][0].height
    mk = mark_texture().resize((16 * 16, 16 * 16), Image.NEAREST)
    W = len(cols) * (cw + 10) + 40 + 300; H = max(ch * 2 + 170, 760)
    sh_ = Image.new("RGB", (W, H), (33, 35, 41)); d = ImageDraw.Draw(sh_)
    d.text((20, 14), "까마귀 우편 — 정보상 3명 (위: 정면 · 아래: 후면) + 까마귀 표식", font=D.font(22), fill=(236, 232, 220))
    for i, (f, b, t) in enumerate(cols):
        x = 20 + i * (cw + 10)
        sh_.paste(f, (x, 60), f); sh_.paste(b, (x, 60 + ch), b)
        for j, line in enumerate(t.split(" — ")):
            d.text((x + cw // 2, 70 + ch * 2 + j * 24), line, font=D.font(16 if j == 0 else 13, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170), anchor="mm")
    X = 40 + len(cols) * (cw + 10)
    wall = Image.new("RGBA", (256, 256), (0, 0, 0, 255)); R = random.Random(2); wp = wall.load()
    for yy in range(16):
        for xx in range(16):
            c = (118 + R.randint(-10, 10), 110 + R.randint(-8, 8), 100 + R.randint(-8, 8), 255) if (yy % 4 != 3 and (xx + (yy // 4) * 3) % 8 != 0) else (86, 80, 72, 255)
            for a in range(16):
                for b in range(16): wp[xx * 16 + a, yy * 16 + b] = c
    wall.alpha_composite(mk)
    sh_.paste(wall, (X, 120)); d.text((X, 90), "까마귀 표식 (벽돌 벽 위, 16×16)", font=D.font(16, True), fill=(236, 232, 220))
    d.text((X, 390), "밤에 이 표식 6칸 안으로 가면", font=D.font(14), fill=(160, 164, 170))
    d.text((X, 412), "그늘에서 정보상이 걸어 나옴", font=D.font(14), fill=(160, 164, 170))
    d.text((X, 434), "사흘 뒤 바래 사라짐", font=D.font(14), fill=(160, 164, 170))
    tc = terminal_closeup(14); sh_.paste(tc, (X + 16, 500), tc)
    d.text((X, 492), "까마귀 단말기 (이들만의 장비)", font=D.font(16, True), fill=(236, 232, 220), anchor="lb")
    sh_.save(os.path.join(out, "crow_post_lineup.png"))
    mark_texture().save(os.path.join(out, "crow_mark.png"))
    print("ok")

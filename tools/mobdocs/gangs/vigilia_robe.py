"""비질리아 전용 로브 치장 + 방탄복 (12/12 · 2판) — 3면도 단계.
 ※ 12/12 확정: 로브는 장식 없는 '부드러운 검은 실크 로브' 하나 (테두리 · 자수 · 술 · 어깨 망토 없음). 아래 옛 설명 중 장식 부분은 쓰지 않음.
 로브 = 비질리아만 입는 치장 의상 (반 픽셀 모델, 깔끔한 도트 · 잡티 없음):
   앞이 트인 긴 검은 로브 (어깨 덮개 · 옆판 · 앞판 둘 · 등판) · 트인 앞섶을 따라 진홍 테두리 + 옅은 실땀 · 끈 허리띠(매듭 · 술 둘) ·
   무릎 아래까지 퍼지는 아랫자락(앞 가운데 트임) + 진홍 단 + 해진 자락 끝 · 넓은 종 소매(진홍 안감 · 소맷부리 테) ·
   등판 가운데 비질리아 상징 자수(물린 자국 고리 + 촛불) · 신도: 등에 내려 둔 후드 / 보스: 깊게 쓴 후드(진홍 테) + 짧은 어깨 망토 + 더 긴 자락
   움직임(게임): 자락 · 소매 끝이 걸음에 맞춰 흔들림 · 진홍 테두리와 자수에 은은한 빛이 천천히 흐름 (반짝임)
 방탄복 = 로브 속에 입은 검은 판 방탄복 (gang_armor.py 에 vigil_boss · vigil_follower 로 추가) — 트인 앞섶 사이로 탄창 주머니가 보임.
python3 tools/mobdocs/gangs/vigilia_robe.py <출력폴더>
  vigilia_robe_3view.png (보스 · 신도: 정면 · 옆 · 후면) · vigilia_robe_layers.png (검은 옷 → 방탄복 → 로브) · vigilia_robe_close.png (로브만 크게) ·
  vigilia_robe_anim.gif (자락 흔들림 · 테두리 빛)
좌표: 모델 px (y 아래 +, 앞 −z, 몹 오른쪽 −x), 0.5px 단위. 실제 종교 복식 · 기호 없음 (상징은 비질리아 마크)."""
import os, sys, math, random
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as A
import vigilia_design as V
import gang_armor as GA
import gang_anim as GN
C, sh = A.C, A.sh
K = GA.K

# ---------------------------------------------------------------- 색 (깔끔한 도트: 한 재질에 3~4색, 잡티 없음)
RB, RB_L, RB_D, RB_DD = C("1c1b22"), C("2b2a34"), C("131217"), C("0c0b0f")       # 로브 검정 (살짝 보랏빛)
CR, CR_L, CR_D, LINING = C("6e1a26"), C("9c3040"), C("4a1018"), C("38101a")     # 진홍 테 · 안감
THREAD, THREAD_D = C("c8a878"), C("8a7050")                                     # 옅은 실땀
ROPE, ROPE_L, ROPE_D = C("4a3e30"), C("62543e"), C("2e261c")
GLINT = C("ffe2b0")

def tex(fn):
    """깔끔한 텍스처: fn(i, j, w, h, face) → 색 또는 None(투명)"""
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        for j in range(h):
            for i in range(w):
                c = fn(i, j, w, h, face)
                if c is not None: im.putpixel((i, j), tuple(c) + (255,))
        return im
    return f

def cloth(i, j, w, h, face, fold=4):
    """검은 천: 세로 주름 (밝은 줄 · 어두운 골이 번갈아), 윗면 밝게 · 밑면 어둡게"""
    if face == "top": return RB_L
    if face == "bottom": return RB_DD
    k = i % fold
    return RB_L if k == 0 else RB_D if k == fold - 1 else RB

SILK = [C("0f0e13"), C("15141a"), C("1b1a22"), C("23222c"), C("2d2c38"), C("3c3b4a")]   # 검은 실크: 그늘 → 윤기 (부드럽게 단계)
def silk(i, j, w, h, face, sheen=None, fold=7.0):
    """부드러운 검은 실크: 넓고 둥근 주름이 물결처럼 (사인) · 위에서 빛을 받아 위쪽이 살짝 밝음 · sheen = 천천히 흐르는 윤기 위치(0~1)"""
    if face == "bottom": return SILK[0]
    if face == "top": return SILK[3]
    t = (math.sin((i + 0.5) / fold * math.pi * 2 + j * 0.05) + 1) / 2           # 주름 (0 골 ~ 1 마루)
    v = 1.0 + 2.2 * t - 0.6 * (j / max(1, h))                                    # 아래로 갈수록 조금 어두움
    if sheen is not None:
        g = (i / max(1, w)) * 0.7 + (j / max(1, h)) * 0.3
        v += 1.6 * max(0.0, 1 - abs(g - sheen) / 0.12) * (0.4 + 0.6 * t)          # 흐르는 윤기 (마루에서 더 밝게)
    return SILK[max(0, min(len(SILK) - 1, int(round(v))))]

def robe_panel(hem=0, trim_side=None, emblem=False, rag=False, glint=None):
    """검은 실크 로브 판 — 장식 없음 (테두리 · 자수 · 술 없음). glint = 윤기 위치"""
    return tex(lambda i, j, w, h, face: silk(i, j, w, h, face, glint))

def sleeve(sheen):
    """종 소매: 겉은 실크, 소맷부리 안쪽(밑면)은 더 어두운 실크"""
    return tex(lambda i, j, w, h, face: SILK[0] if face == "bottom" and 0 < i < w - 1 and 0 < j < h - 1 else silk(i, j, w, h, face, sheen))
def flat(c): return tex(lambda i, j, w, h, face: sh(c, 1.15) if face == "top" else sh(c, 0.7) if face == "bottom" else c)

def P(name, bone, f, t, fn): return (name, bone, f, t, fn)

# ---------------------------------------------------------------- 둥근 실크 로브 (3판: 네모가 안 보이게)
# 단면이 둥근 통(초타원)을 0.5px 세로 띠로 나눠 쌓음: 앞 껍질 · 뒤 껍질, 옆으로 갈수록 띠가 깊어져 틈 없이 둥글게 이어짐.
# 색은 띠마다가 아니라 '그 자리의 둥근 면 방향'으로 계산 → 정면에서도 가운데 밝고 옆으로 어두워지는 원통 명암 + 둘레를 따라 이어지는 주름.
SILK8 = [C(h) for h in ("0c0b10", "111016", "16151c", "1c1b23", "23222b", "2b2a35", "363542", "464556")]
LIGHT = (-0.35, -0.6, -0.72); _l = math.sqrt(sum(v * v for v in LIGHT)); LIGHT = tuple(v / _l for v in LIGHT)
PE = 3.2                                                                   # 초타원 지수 (클수록 네모에 가깝게)
def se_z(x, rx, rz, pe=PE):
    u = min(1.0, abs(x) / rx)
    return rz * (1 - u ** pe) ** (1 / pe)
def silk_at(face, x, y, z, B, glint, extra=0.0):
    """B = 띠 정보 {cx, cz, rx, rz, slope, folds, fy}. 둥근 면 방향 + 주름 + 흐르는 윤기 → SILK8 단계"""
    if face == "bottom": return SILK8[0]
    lx, lz = (x - B["cx"]) / B["rx"], (z - B["cz"]) / B["rz"]
    pe = B.get("pe", PE)
    gx = math.copysign(abs(lx) ** (pe - 1), lx) / B["rx"]; gz = math.copysign(abs(lz) ** (pe - 1), lz) / B["rz"]
    L = math.hypot(gx, gz) or 1; gx, gz = gx / L, gz / L
    if face == "top": n = (gx * 0.35, -1.0, gz * 0.35)
    else: n = (gx, -B["slope"], gz)
    L = math.sqrt(sum(v * v for v in n)); n = tuple(v / L for v in n)
    d = max(0.0, n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2])
    th = math.atan2(lz, lx)
    amp = B["fold"] * (0.35 + 0.65 * min(1.0, max(0.0, (y - B["fy"]) / 9.0)))
    fold = math.sin(th * B["folds"] + y * 0.07)
    v = 0.9 + 4.2 * d ** 1.2 + amp * fold + extra
    if glint is not None:
        gpos = -10.0 + glint * 34.0                                           # 윤기 띠: 위(후드) → 아래(자락 끝)
        v += 2.2 * max(0.0, 1 - abs(y - gpos + lx * 1.5) / 1.6) * (0.3 + 0.7 * max(0.0, fold)) * (0.4 + d)
    return SILK8[max(0, min(7, int(round(v))))]

def tube(name, bone, bands, gap=None, group=None, glint=None, edge_roll=True, back_only=False, front_only=False):
    """bands: [(y0, y1, {cx, cz, rx, rz, slope, folds, fold, fy, clampf, clampb})] · gap(y) → 앞 트임 반폭 (0 = 닫힘)
    group(x, side, B) → 흔들림 묶음 접두어. 세로 띠는 고정 0.5px 격자 → 같은 깊이 띠는 옆 · 아래로 합침 (상자 수 줄임)."""
    def band_at(y):
        for (y0, y1, B) in bands:
            if y0 - 1e-6 <= y <= y1 + 1e-6: return B
        return bands[-1][2]
    cells = []                                                   # (bi, xa, xb, z0, z1, grp, side, roll)
    for bi, (y0, y1, B) in enumerate(bands):
        rx, rz, cx, cz = B["rx"], B["rz"], B["cx"], B["cz"]
        g = gap((y0 + y1) / 2) if gap else 0.0
        half = int(math.ceil(rx / 0.5 - 0.25))                   # 가운데에서 양쪽으로 0.5px 띠
        xs = [cx + (k + 0.5) * 0.5 * sg for k in range(half) for sg in (-1, 1)]
        xs.sort()
        n = len(xs)
        def zof(x): return A_q(se_z(min(abs(x - cx), rx - 0.01), rx, rz, B.get("pe", PE)))
        zf = [cz - zof(x) for x in xs]; zb = [cz + zof(x) for x in xs]
        if B.get("clampf"): zf = [min(z, B["clampf"](x)) for z, x in zip(zf, xs)]
        if B.get("clampb"): zb = [max(z, B["clampb"](x)) for z, x in zip(zb, xs)]
        for i, x in enumerate(xs):
            o = 1 if x > cx else -1; j = i + o
            last = j < 0 or j >= n
            for side in ("f", "b"):
                if side == "f" and back_only: continue
                if side == "b" and front_only: continue
                solid = last or B.get("cap")                               # 바깥 끝 띠 · 덮개 띠: 가운데까지 채움
                if side == "f":
                    if g and abs(x - cx) < g: continue
                    z0 = min(zf[i], cz - 0.25); z1 = cz if solid else max(z0 + 0.5, min(zf[j], cz))
                else:
                    z1 = max(zb[i], cz + 0.25); z0 = cz if solid else min(z1 - 0.5, max(zb[j], cz))
                grp = group(x, side, B) if group else ""
                roll = bool(edge_roll and side == "f" and g and abs(abs(x - cx) - g) < 0.4)
                cells.append([bi, x - 0.25, x + 0.25, z0, z1, grp, side, roll])
    # 옆으로 합침 (같은 띠 · 같은 깊이)
    cells.sort(key=lambda c: (c[0], c[6], c[1]))
    row = []
    for c in cells:
        p = row[-1] if row else None
        if p and p[0] == c[0] and p[6] == c[6] and p[5] == c[5] and abs(p[2] - c[1]) < 1e-6 and p[3] == c[3] and p[4] == c[4] and not p[7] and not c[7]:
            p[2] = c[2]; continue
        row.append(list(c))
    # 아래로 합침 (바로 아래 띠에 같은 상자가 있으면 이어 붙임)
    boxes = []                                                   # [y0, y1, xa, xb, z0, z1, grp, side, roll]
    open_ = {}
    for c in row:
        bi, xa, xb, z0, z1, grp, side, roll = c
        y0, y1 = bands[bi][0], bands[bi][1]
        key = (xa, xb, z0, z1, grp, side, roll)
        if key in open_ and abs(open_[key][1] - y0) < 1e-6: open_[key][1] = y1; continue
        bx = [y0, y1, xa, xb, z0, z1, grp, side, roll]; boxes.append(bx); open_[key] = bx
    out = []
    for k, (y0, y1, xa, xb, z0, z1, grp, side, roll) in enumerate(boxes):
        ex = 1.4 if roll else 0.0
        def col(face, x, y, z, ex=ex): return silk_at(face, x, y, z, band_at(y), glint, ex)
        out.append(posbox("%s%s_%d" % (grp, name, k), bone, (xa, y0, z0), (xb, y1, z1), col))
    return out

def A_q(v, s=0.25): return round(v / s) * s
def posbox(name, bone, f, t, colat):
    (x0, y0, z0), (x1, y1, z1) = f, t
    def fn(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0)); px = im.load()
        for j in range(h):
            for i in range(w):
                a, b = (i + 0.5) / w, (j + 0.5) / h
                if face == "front": p = (x0 + a * (x1 - x0), y0 + b * (y1 - y0), z0)
                elif face == "back": p = (x1 - a * (x1 - x0), y0 + b * (y1 - y0), z1)
                elif face == "right": p = (x0, y0 + b * (y1 - y0), z1 - a * (z1 - z0))
                elif face == "left": p = (x1, y0 + b * (y1 - y0), z0 + a * (z1 - z0))
                elif face == "top": p = (x0 + a * (x1 - x0), y0, z1 - b * (z1 - z0))      # 마크: 윗면 첫 줄 = 뒤
                else: p = (x0 + a * (x1 - x0), y1, z0 + b * (z1 - z0))
                c = colat(face, *p)
                if c is not None: px[i, j] = tuple(c) + (255,)
        return im
    return (name, bone, f, t, fn)

def _env(fn_, front=True):
    parts = fn_()
    def f(x):
        v = [p[2][2] if front else p[3][2] for p in parts if p[2][0] <= x + 0.25 and p[3][0] >= x - 0.25 and p[2][1] < 8.5]
        if not v: return 99.0 if front else -99.0
        return (min(v) - 0.3) if front else (max(v) + 0.3)
    return f

def robe(boss=False, glint=None):
    """부드러운 검은 실크 로브 (장식 없음): 둥근 어깨 · 앞이 트인 몸판(트인 가장자리는 살짝 말린 깃) · 허리 실크 띠 ·
    아래로 둥글게 퍼지는 긴 자락(앞 가운데 트임) · 넓게 퍼지는 종 소매 · 보스 = 깊게 쓴 둥근 후드 / 신도 = 등에 내린 후드"""
    L = 22.0 if boss else 20.0
    arm = GA.vigil_boss if boss else GA.vigil_follower
    cf, cb = _env(arm, True), _env(arm, False)
    def Bd(rx, rz, cz=0.2, slope=0.0, folds=5, fold=0.5, fy=0.0, cx=0.0, clamp=False):
        d = dict(cx=cx, cz=cz, rx=rx, rz=rz, slope=slope, folds=folds, fold=fold, fy=fy)
        if clamp: d["clampf"], d["clampb"] = cf, cb
        return d
    out = []
    # 몸통: 둥근 어깨 (위로 좁아짐) → 몸판 → 허리띠
    body = [(-1.0, -0.5, Bd(4.2, 2.9, folds=4, fold=0.2)), (-0.5, 0.25, Bd(4.85, 3.5, folds=4, fold=0.25, clamp=True)),
            (0.25, 8.5, Bd(5.25, 3.9, folds=5, fold=0.45, clamp=True))]
    out += tube("bd", "body", body, gap=lambda y: 0.0 if y < 0 else 3.55, glint=glint)
    out += tube("sash", "body", [(8.5, 9.5, Bd(5.45, 4.1, folds=9, fold=0.35))], gap=lambda y: 0.0, edge_roll=False, glint=glint)
    # 자락: 허리에서 아래로 둥글게 퍼짐 (1px 띠, 앞 가운데 트임이 아래로 갈수록 벌어짐)
    sk = []
    y = 9.5
    while y < L - 1e-6:
        y1 = min(L, y + 1.5); t = (y - 9.5) / (L - 9.5)
        sk.append((y, y1, Bd(5.35 + 1.25 * t ** 1.3, 4.05 + 0.95 * t ** 1.3, cz=0.25, slope=0.12, folds=7, fold=0.9, fy=9.5)))
        y = y1
    def sk_grp(x, side, B):
        if abs(x) > B["rx"] - 1.1: return "skr" if x < 0 else "skl"
        if side == "b": return "skb"
        return "skfr" if x < 0 else "skfl"
    out += tube("sk", "body", sk, gap=lambda y: 0.25 + 0.5 * max(0.0, (y - 9.5) / (L - 9.5)), group=sk_grp, glint=glint)
    # 종 소매: 위팔(통) → 아래팔(아래로 넓게 퍼짐, 밑은 트임)
    for s_, sx in (("r", -1), ("l", 1)):
        cx = sx * 6.0
        up = [(-1.0, -0.25, Bd(2.4, 2.4, cz=0.0, cx=cx, folds=3, fold=0.2)), (-0.25, 5.5, Bd(2.75, 2.75, cz=0.0, cx=cx, folds=4, fold=0.35))]
        lo = []; y = 5.5
        while y < 10.75 - 1e-6:
            y1 = min(10.75, y + 1.05); t = (y - 5.5) / 5.25
            lo.append((y, y1, Bd(2.9 + 0.95 * t ** 1.4, 2.95 + 1.0 * t ** 1.4, cz=0.0, cx=cx, slope=0.2, folds=4, fold=0.7, fy=5.5)))
            y = y1
        out += tube("slvu_" + s_, "rarm" if sx < 0 else "larm", up, glint=glint)
        out += tube("slvl_" + s_, "rarm" if sx < 0 else "larm", lo, glint=glint)
    if boss:   # 깊게 쓴 둥근 후드: 정수리 둥글게 → 얼굴 앞으로 나온 차양 → 얼굴 구멍 → 어깨로 흘러내린 뒷자락
        hd = [(-9.5, -9.0, dict(Bd(3.0, 3.3, cz=0.0, folds=3, fold=0.2), cap=True)), (-9.0, -8.5, dict(Bd(4.2, 4.5, cz=-0.1, folds=4, fold=0.25), cap=True)),
              (-8.5, -7.75, dict(Bd(4.7, 4.95, cz=-0.2, folds=5, fold=0.3), pe=5.0, cap=True))]
        y = -7.75
        while y < 0.5 - 1e-6:
            y1 = min(0.5, y + 1.65); t = (y + 7.75) / 8.25
            hd.append((y, y1, dict(Bd(4.85 + 0.25 * t, 5.05 + 0.1 * t, cz=-0.3, folds=5, fold=0.45, fy=-8), pe=5.0)))
            y = y1
        out += tube("hood", "head", hd, gap=lambda y: 0.0 if y < -7.25 else 3.7 * math.sqrt(max(0.0, 1 - max(0.0, (-3.2 - y) / 4.1) ** 2)), glint=glint)
        out += tube("hoodb", "head", [(0.5, 1.75, dict(Bd(4.8, 4.5, cz=0.4, folds=5, fold=0.4), pe=5.0))], back_only=True, glint=glint)
    else:      # 등에 내려 둔 후드 (둥글게 접힌 천)
        cw = [(-1.25, -0.5, Bd(2.8, 0.7, cz=4.55, folds=3, fold=0.2)), (-0.5, 1.5, Bd(3.7, 0.95, cz=4.65, folds=3, fold=0.3)),
              (1.5, 2.5, Bd(2.9, 0.75, cz=4.55, folds=3, fold=0.2))]
        out += tube("cowl", "body", cw, edge_roll=False, glint=glint)
    return out

# ---------------------------------------------------------------- 3D 가면 — vigilia_masks.py (3판: 곡면 판 · 둥근 원판 · 모서리 깎은 상자로 부드럽게)
import vigilia_masks as VM
MASK_ORDER = ["beak", "shadow", "gas", "sack", "mesh", "ghost"]                    # = VigiliaLook follower 스킨 번호
def mask3d(kind): return [(n, b, f, t, fn) for (n, b, f, t, fn) in VM.mask3d(kind)]

vigil_boss, vigil_follower = GA.vigil_boss, GA.vigil_follower                       # 방탄복은 gang_armor.py (게임 아틀라스도 거기서)

# ---------------------------------------------------------------- 미리보기
def skin_of(key):
    p = V.PEOPLE[key]
    img = V.build(p, A.D_seed("vg_" + key)).copy(); px = img.load()
    for (u, v, w, h) in ((16, 32, 24, 16), (40, 32, 16, 16), (48, 48, 16, 16), (0, 32, 16, 16), (0, 48, 16, 16)):   # 스킨 겉 층(옛 로브) 비움 → 검은 옷만
        for y in range(v, v + h):
            for x in range(u, u + w): px[x, y] = (0, 0, 0, 0)
    head = V.boxes(p)                                                              # 가면 덧붙이 · 피 병 · 칼집 · 종 · 초 (1px)
    if p.get("hood"):                                                              # 보스: 얼굴 그늘은 스킨에 그대로, 모자 층 후드 지움 (로브 후드가 대신)
        for y in range(0, 16):
            for x in range(32, 64): px[x, y] = (0, 0, 0, 0)
    return img, head, p

def draw(key, view, layers=("armor", "robe"), S=9, glint=None, skin=True):
    img, head, p = skin_of(key)
    boss = key == "priest"
    parts = []
    if "armor" in layers: parts += vigil_boss() if boss else vigil_follower()
    if "robe" in layers: parts += robe(boss, glint)
    if p.get("mask") and "nomask" not in layers: parts += mask3d(p["mask"])
    if "robe" not in layers: head = [b for b in head if b[0].startswith("mask_")]
    return GA.render(img if skin else None, head if skin else [], parts, view, S=S, pad=16, skin=skin)

def label(d, x, y, s, sz=16, col=(20, 20, 24)): d.text((x, y), s, font=A.font(sz), fill=col, anchor="mm")

# ---------------------------------------------------------------- 게임: 로브 치장 아틀라스(윤기 프레임 8장) + VigiliaRobeLayer.java
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
SWAYP = {"skfr": ("fr", (0, 9.5, -3.9)), "skfl": ("fl", (0, 9.5, -3.9)), "skr": ("r", (-5.4, 9.5, 0)), "skl": ("l", (5.4, 9.5, 0)), "skb": ("b", (0, 9.5, 4.2))}
def sway_of(n):
    for k in sorted(SWAYP, key=len, reverse=True):
        if n.startswith(k + "sk_"): return SWAYP[k]
    return None
PIV = {"head": (0, 0, 0), "body": (0, 0, 0), "rarm": (-5, 2, 0), "larm": (5, 2, 0), "rlo": (-5, 6, 0), "llo": (5, 6, 0), "flo": (0, 0, 0)}
CHG, CHG_L = C("6a6a48"), C("ff4a30")
def charge_parts():
    """보스 자폭 폭약 (반 픽셀): 왼손에 쥔 것(아래팔 뼈) · 발밑에 놓인 것(바닥) — 국방색 덩어리 + 빨간 불빛"""
    def fl(c): return lambda w, h, face, R: Image.new("RGBA", (w, h), tuple(sh(c, 1.2) if face == "top" else c) + (255,))
    return [("chg_h", "llo", (3.6, 10.4, -1.6), (6.4, 13.2, 1.2), fl(CHG)), ("chg_hl", "llo", (4.6, 10.1, -0.6), (5.4, 10.5, 0.2), fl(CHG_L)),
            ("chg_f", "flo", (-2.6, 22.6, -6.0), (0.2, 24.0, -3.4), fl(CHG)), ("chg_fl", "flo", (-1.6, 22.2, -5.0), (-0.8, 22.6, -4.2), fl(CHG_L))]
FRAMES = 8                                                                          # 0 = 윤기 없음 · 1~7 = 윤기가 위→아래로 흐름
def _pack(boxes, AW):
    uv, dims = {}, {}; x = y = shelf = 0
    order = sorted(boxes, key=lambda b_: -max(1, round(abs(b_[4][1] - b_[3][1]) * K)) - max(1, round(abs(b_[4][2] - b_[3][2]) * K)))
    for k, name, bn, f, t, n in order:
        w, h, d = (max(1, round(abs(t[i] - f[i]) * K)) for i in range(3))
        dims[name] = (w, h, d); nw, nh = 2 * (d + w), d + h
        if x + nw > AW: x, y, shelf = 0, y + shelf, 0
        uv[name] = (x, y); x += nw; shelf = max(shelf, nh)
    return uv, dims, y + shelf
def build_game():
    def bone(n, b):
        if n.startswith("slvl_"): return "rlo" if n.startswith("slvl_r") else "llo"
        return b
    def mk(sets): return [(k, "%s_%s" % (k, n), bone(n, b), f, t, n) for k, lst in sets for (n, b, f, t, fn) in lst]
    rob = mk([("b", robe(True)), ("f", robe(False)), ("c", charge_parts()[:2]), ("g", charge_parts()[2:])])
    msk = mk([("m%d" % mi, mask3d(kind)) for mi, kind in enumerate(MASK_ORDER)])
    names = [b_[1] for b_ in rob + msk]; assert len(names) == len(set(names))
    AW = 512; uvR, dimR, hR = _pack(rob, AW); AH = 1 << max(8, (hR - 1).bit_length())
    MW = 512; uvM, dimM, hM = _pack(msk, MW); MH = 1 << max(8, (hM - 1).bit_length())
    assert AH <= 1024 and MH <= 1024, ("아틀라스 넘침", hR, hM)
    TEXD = os.path.join(ROOT, "src/main/resources/assets/encroach/textures/entity/gang/vigilia")
    R = random.Random(5)
    for fr in range(FRAMES):
        gl = None if fr == 0 else (fr - 1) / (FRAMES - 2)
        lst = {"b": {n: fn for (n, b, f, t, fn) in robe(True, gl)}, "f": {n: fn for (n, b, f, t, fn) in robe(False, gl)},
               "c": {n: fn for (n, b, f, t, fn) in charge_parts()}, "g": {n: fn for (n, b, f, t, fn) in charge_parts()}}
        atlas = Image.new("RGBA", (AW, AH), (0, 0, 0, 0))
        for k, name, bn, f, t, n in rob:
            w, h, d = dimR[name]; u, v = uvR[name]
            for face, (fx, fy, fw, fh) in A.face_rects(u, v, w, h, d).items(): atlas.paste(lst[k][n](fw, fh, face, R).convert("RGBA"), (fx, fy))
        atlas.save(os.path.join(TEXD, "robe_%d.png" % fr))
    lst = {"m%d" % mi: {n: fn for (n, b, f, t, fn) in mask3d(kind)} for mi, kind in enumerate(MASK_ORDER)}
    atlas = Image.new("RGBA", (MW, MH), (0, 0, 0, 0))
    for k, name, bn, f, t, n in msk:
        w, h, d = dimM[name]; u, v = uvM[name]
        for face, (fx, fy, fw, fh) in A.face_rects(u, v, w, h, d).items(): atlas.paste(lst[k][n](fw, fh, face, R).convert("RGBA"), (fx, fy))
    atlas.save(os.path.join(TEXD, "mask.png"))
    def fl_(v): return ("%.2f" % v).rstrip("0").rstrip(".") + "F"
    def defs_of(boxes, uv, dims):
        defs, idx = [], []
        for k, name, bn, f, t, n in boxes:
            w, h, d = dims[name]; u, v = uv[name]; pv = PIV[bn]
            c = [(f[i] + t[i]) / 2 - pv[i] for i in range(3)]
            sw = sway_of(n)
            if sw:                                                              # 흔들리는 자락: 묶음마다 같은 축 (허리 높이) → 한 장처럼 흔들림
                P_ = sw[1]; o = tuple((P_[i] - pv[i]) * K for i in range(3))
                box = (c[0] * K - o[0] - w / 2, c[1] * K - o[1] - h / 2, c[2] * K - o[2] - d / 2)
            else:
                o = (0, 0, 0); box = (c[0] * K - w / 2, c[1] * K - h / 2, c[2] * K - d / 2)
            defs.append('        %s.addOrReplaceChild("%s", CubeListBuilder.create().texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d), PartPose.offset(%s, %s, %s));'
                        % (bn, name, u, v, fl_(box[0]), fl_(box[1]), fl_(box[2]), w, h, d, fl_(o[0]), fl_(o[1]), fl_(o[2])))
            idx.append("%s,%s,%s,%s" % (bn, name, k, sw[0] if sw else ""))
        return defs, idx
    dR, iR = defs_of(rob, uvR, dimR); dM, iM = defs_of(msk, uvM, dimM)
    methods = []
    def calls(defs, tag, ind):
        chunks = [defs[i:i + 150] for i in range(0, len(defs), 150)]
        for i, c in enumerate(chunks):
            methods.append("    private static void defs%s%d(PartDefinition head, PartDefinition body, PartDefinition rarm, PartDefinition larm, PartDefinition rlo, PartDefinition llo, PartDefinition flo) {\n%s\n    }" % (tag, i, "\n".join(c)))
        return "\n".join("%sdefs%s%d(head, body, rarm, larm, rlo, llo, flo);" % (ind, tag, i) for i in range(len(chunks)))
    rcalls = calls(dR, "R", "        "); mcalls = calls(dM, "M", "            ")
    idx = iR + iM
    idx_parts = ['"%s"' % ";".join(idx[i:i + 120]) for i in range(0, len(idx), 120)]
    java = open(os.path.join(HERE, "vigilia_robe_layer.java.txt"), encoding="utf-8").read().replace("%RDEFS%", rcalls).replace("%MDEFS%", mcalls) \
        .replace("%METHODS%", "\n".join(methods)).replace("%IDX%", "String.join(\";\",\n            " + ",\n            ".join(idx_parts) + ")").replace("%RN%", str(len(iR))) \
        .replace("%CH0%", str(GN.VIGIL_CHARGE_HAND[0])).replace("%CH1%", str(GN.VIGIL_CHARGE_HAND[1])) \
        .replace("%CF0%", str(GN.VIGIL_CHARGE_FLOOR[0])).replace("%CF1%", str(GN.VIGIL_CHARGE_FLOOR[1])) \
        .replace("%FRAMES%", str(FRAMES)).replace("%AW%", str(AW)).replace("%AH%", str(AH)).replace("%MW%", str(MW)).replace("%MH%", str(MH))
    open(os.path.join(ROOT, "src/main/java/com/example/encroach/client/npc/VigiliaRobeLayer.java"), "w", encoding="utf-8").write(java)
    return len(rob), len(msk), (AW, AH), (MW, MH)

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    os.makedirs(out, exist_ok=True)
    BG = (104, 108, 116)
    # 1) 3면도: 보스 · 신도(호박) — 정면 · 옆 · 후면
    rows = [("priest", "보스 (사제) — 깊게 쓴 실크 후드 · 더 긴 자락 · 속에 판 방탄복 (가슴 폭발물 주머니)"), ("f_beak", "신도 (검은 새 부리) — 등에 내린 실크 후드 · 트인 앞섶 사이로 방탄복 탄창 주머니")]
    S = 10; cw = 26 * S + 32; ch = 34 * S + 32
    im = Image.new("RGB", (cw * 3 + 80, len(rows) * (ch + 40) + 70), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "비질리아 로브 치장 — 부드러운 검은 실크 (장식 없음) + 속에 판 방탄복", font=A.font(20), fill=(20, 20, 24))
    for r, (k, t) in enumerate(rows):
        y = 56 + r * (ch + 40)
        for c, v in enumerate(("front", "right", "back")):
            pic = draw(k, v, S=S); im.paste(pic, (40 + c * cw, y), pic)
        label(d, 40 + cw * 1.5, y + ch + 6, t, 16)
    im.save(os.path.join(out, "vigilia_robe_3view.png"))
    # 2) 겹: 검은 옷 → + 방탄복 → + 로브
    im = Image.new("RGB", (cw * 6 + 80, ch + 120), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "입는 순서 — 바탕 검은 옷 → 방탄복 (갑바 따로) → 로브 치장", font=A.font(22), fill=(20, 20, 24))
    for n, (k, lay, t) in enumerate([("priest", (), "검은 옷"), ("priest", ("armor",), "+ 방탄복"), ("priest", ("armor", "robe"), "+ 로브"),
                                     ("f_shadow", (), "검은 옷"), ("f_shadow", ("armor",), "+ 방탄복"), ("f_shadow", ("armor", "robe"), "+ 로브")]):
        pic = draw(k, "front", lay, S=S); im.paste(pic, (40 + n * cw, 50), pic)
        label(d, 40 + n * cw + cw // 2, 60 + ch, t)
        if n % 3 == 1: label(d, 40 + n * cw + cw // 2, 88 + ch, "보스 (사제)" if k == "priest" else "신도 · 검은 그림자", 17)
    im.save(os.path.join(out, "vigilia_robe_layers.png"))
    # 3) 로브 · 방탄복만 크게
    S2 = 24
    cells = []
    for k, lay, t in (("priest", ("robe",), "보스 로브"), ("f_beak", ("robe",), "신도 로브"), ("priest", ("armor",), "보스 방탄복"), ("f_beak", ("armor",), "신도 방탄복")):
        box = (S2 * 4, S2 * 0, S2 * 22, S2 * 34) if "robe" in lay else (S2 * 6, S2 * 8, S2 * 20, S2 * 24)
        cells.append(([draw(k, v, lay, S=S2, skin=False).crop(box) for v in ("front", "right", "back")], t))
    cw2, ch2 = cells[0][0][0].width, cells[0][0][0].height
    im = Image.new("RGB", (2 * (cw2 * 3 + 30) + 40, 2 * (ch2 + 50) + 60), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "로브 치장 · 방탄복만 크게 — 정면 · 옆 · 후면 (반 픽셀 모델)", font=A.font(22), fill=(20, 20, 24))
    for n, (pics, t) in enumerate(cells):
        x = 20 + (n % 2) * (cw2 * 3 + 30); y = 56 + (n // 2) * (ch2 + 50)
        for m, pic in enumerate(pics): im.paste(pic, (x + m * cw2, y), pic)
        label(d, x + cw2 * 1.5, y + ch2 + 18, t, 18)
    im.save(os.path.join(out, "vigilia_robe_close.png"))
    # 3b) 방탄복만 더 크게 (로브 속 — 보스 · 신도)
    S3 = 44
    rows3 = []
    for k, t in (("priest", "보스 방탄복 — 판 방탄복 · 목 보호대 · 옆구리 판 · 가슴 폭발물 주머니 둘 · 행정 주머니"), ("f_beak", "신도 방탄복 — 판 방탄복 · 탄창 주머니 셋 (PK-9) · 행정 주머니 · 무전기")):
        rows3.append(([draw(k, v, ("armor",), S=S3, skin=False).crop((S3 * 7, S3 * 8, S3 * 19, S3 * 20)) for v in ("front", "right", "back")], t))
    cw3, ch3 = rows3[0][0][0].width, rows3[0][0][0].height
    im = Image.new("RGB", (cw3 * 3 + 80, 2 * (ch3 + 50) + 60), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "로브 속 검은 판 방탄복 (갑바 따로) — 정면 · 옆 · 후면 · 앞 75% / 보스 80% 막음 (앞 · 뒤)", font=A.font(22), fill=(20, 20, 24))
    for n, (pics, t) in enumerate(rows3):
        y = 56 + n * (ch3 + 50)
        for m, pic in enumerate(pics): im.paste(pic, (40 + m * cw3, y), pic)
        label(d, 40 + cw3 * 1.5, y + ch3 + 18, t, 17)
    im.save(os.path.join(out, "vigilia_armor_close.png"))
    # 5) 전체 줄 (로브 + 방탄복 + 가면): 정면 · 후면 · 밤
    keys = list(V.PEOPLE); S5 = 8
    fr = [draw(k, "front", S=S5) for k in keys]; bk = [draw(k, "back", S=S5) for k in keys]
    cw5, ch5 = fr[0].width, fr[0].height
    im = Image.new("RGB", (len(keys) * (cw5 - 30) + 60, ch5 * 3 + 160), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "비질리아 — 검은 실크 로브 · 로브 속 판 방탄복 · 검은 가면 (위: 정면 · 가운데: 후면 · 아래: 밤 달빛 아래)", font=A.font(20), fill=(20, 20, 24))
    ny = 50 + ch5 * 2
    d.rectangle([0, ny - 4, im.width, ny + ch5 + 4], fill=(14, 18, 30))
    for n, k in enumerate(keys):
        x = 20 + n * (cw5 - 30)
        im.paste(fr[n], (x, 46), fr[n]); im.paste(bk[n], (x, 46 + ch5), bk[n])
        nf = fr[n].copy(); px = nf.load()
        for yy in range(nf.height):
            for xx in range(nf.width):
                r_, g_, b_, a_ = px[xx, yy]
                if a_: px[xx, yy] = (int(r_ * 0.22) + 4, int(g_ * 0.24) + 6, int(b_ * 0.3) + 12, a_)
        im.paste(nf, (x, ny), nf)
        head, _, rest = V.PEOPLE[k]["title"].partition(" — ")
        label(d, x + cw5 // 2, ny + ch5 + 22, head, 15)
        for jj, ln in enumerate(GA.wrap(rest, 16)[:3]): label(d, x + cw5 // 2, ny + ch5 + 44 + jj * 18, ln, 12)
    im.save(os.path.join(out, "vigilia_lineup_final.png"))
    # 6) 가면 확대 (정면 · 옆)
    S6 = 18; cells = []
    for k in keys:
        if k == "priest": pics = [draw(k, v, ("robe",), S=S6) for v in ("front", "right")]
        else: pics = [draw(k, v, (), S=S6) for v in ("front", "right")]
        cells.append((k, [p_.crop((S6 * 3, 0, S6 * 26 + 32, S6 * 13 + 16)) for p_ in pics]))
    cw6, ch6 = cells[0][1][0].width, cells[0][1][0].height
    im = Image.new("RGB", (4 * (cw6 * 2 + 20) + 30, 2 * (ch6 + 40) + 60), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "비질리아 가면 — 검정 계열 (보스는 실크 후드) · 정면 · 옆", font=A.font(20), fill=(20, 20, 24))
    for n, (k, pics) in enumerate(cells):
        x = 20 + (n % 4) * (cw6 * 2 + 20); y = 50 + (n // 4) * (ch6 + 40)
        for m, p_ in enumerate(pics): im.paste(p_, (x + m * cw6, y), p_)
        label(d, x + cw6, y + ch6 + 14, V.PEOPLE[k]["title"].split(" — ")[0], 15)
    im.save(os.path.join(out, "vigilia_masks_final.png"))
    # 4) 움직임: 실크 위로 천천히 흐르는 윤기 (정면 · 후면) — 자락 흔들림은 게임에서 (회전은 이 그림기로 못 그려서 윤기만)
    frames = []
    for n in range(24):
        gpos = -0.1 + 1.2 * n / 23
        f = Image.new("RGB", (cw * 2 + 40, ch + 40), BG)
        for c, v in enumerate(("front", "back")):
            pic = draw("priest", v, S=S, glint=gpos); f.paste(pic, (20 + c * cw, 10), pic)
        frames.append(f)
    frames[0].save(os.path.join(out, "vigilia_robe_anim.gif"), save_all=True, append_images=frames[1:], duration=70, loop=0)
    if "--game" in sys.argv: print("game robe boxes", build_game())
    print("ok", len(robe(True)), "boss robe boxes", len(robe(False)), "follower robe boxes", len(vigil_boss()), "boss armor", len(vigil_follower()), "follower armor")

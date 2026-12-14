"""비질리아 신도 3D 가면 6가지 (12/12 · 3판: 실제 가면처럼 부드럽게) — vigilia_robe.py 가 불러 씀 (게임: VigiliaRobeLayer 머리 뼈).
 네모가 드러나지 않게:
  · 곡면 얼굴판 = 높이장(heightfield): 0.5px 칸마다 앞으로 솟은 정도를 매끈한 함수(볼록 · 눈썹뼈 · 콧날 · 광대 · 눈구멍)로 정하고,
    같은 줄에서 높이 · 색이 같은 칸은 하나로 합침. 칸 색은 면의 기울기(법선)로 빛을 계산 → 둥근 명암.
  · 둥근 막대(부리 · 정화통 · 렌즈) = 0.25~0.5px 두께 원판을 차례로 쌓음 (원판 하나는 상자 셋으로 모서리를 깎은 타원).
  · 두건 · 자루 · 천 = 모서리를 깎은 상자(상자 셋) — 각진 모서리가 안 보임.
 좌표: 모델 px (y 아래 +, 앞 −z), 머리 x −4~4 · y −8~0 · z −4~4. 실제 제품 · 유명 공포 캐릭터 가면을 따라 하지 않음.
python3 tools/mobdocs/gangs/vigilia_masks.py <출력폴더>  → vigilia_masks_3d.png (가면만 크게 · 정면 · 3/4 대신 옆 · 위에서)"""
import os, sys, math
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as A
C, sh = A.C, A.sh
H = "head"
LIGHT = (-0.35, -0.6, -0.72)                                     # 빛이 오는 쪽: 왼쪽 위 앞 (모델 좌표, y 아래 +, 앞 −z) — 법선과 내적이 클수록 밝음
_l = math.sqrt(sum(v * v for v in LIGHT)); LIGHT = tuple(v / _l for v in LIGHT)

def P(name, f, t, fn): return (name, H, f, t, fn)
def q(v, s=0.25): return round(v / s) * s

def flat(front, top=None, side=None, bottom=None, open_faces=()):
    """면마다 한 색 (깔끔한 도트)"""
    top = top or sh(front, 1.25); side = side or sh(front, 0.82); bottom = bottom or sh(front, 0.6)
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        if face in open_faces: return im
        c = {"front": front, "back": sh(front, 0.7), "top": top, "bottom": bottom}.get(face, side)
        im.paste(tuple(c) + (255,), (0, 0, w, h))
        return im
    return f
def painted(base, paint, open_faces=()):
    """앞면에 그림 (paint(i, j, w, h) → 색 또는 None=바탕 · False=투명), 나머지 면은 명암만"""
    def f(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        if face in open_faces: return im
        for j in range(h):
            for i in range(w):
                c = None
                if face == "front": c = paint(i, j, w, h)
                if c is False: continue
                if c is None:
                    c = {"front": base, "back": sh(base, 0.7), "top": sh(base, 1.25), "bottom": sh(base, 0.6)}.get(face, sh(base, 0.82))
                    if face == "front" and j == 0: c = sh(base, 1.15)
                im.putpixel((i, j), tuple(c) + (255,))
        return im
    return f

def shade(base, n, levels=(0.55, 0.7, 0.85, 1.0, 1.2, 1.45)):
    """법선 n 으로 밝기 → 몇 단계로 묶음 (깔끔한 도트)"""
    d = max(0.0, n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2])
    v = 0.45 + 0.75 * d
    k = min(levels, key=lambda L: abs(L - v))
    return sh(base, k)

def rbox(name, f, t, r, fn):
    """모서리를 깎은 상자 (상자 셋): 각 축으로 r 만큼 안으로 들인 세 상자를 겹침"""
    (x0, y0, z0), (x1, y1, z1) = f, t
    return [P(name + "_x", (x0, y0 + r, z0 + r), (x1, y1 - r, z1 - r), fn),
            P(name + "_y", (x0 + r, y0, z0 + r), (x1 - r, y1, z1 - r), fn),
            P(name + "_z", (x0 + r, y0 + r, z0), (x1 - r, y1 - r, z1), fn)]

def disc(name, cx, cy, z0, z1, rx, ry, fn, fn_edge=None):
    """z 축 원판 (타원): 상자 셋으로 둥글게 — 가로 넓게 · 가운데 · 세로 길게"""
    fe = fn_edge or fn
    out = [P(name + "_a", (cx - rx, cy - ry * 0.55, z0), (cx + rx, cy + ry * 0.55, z1), fe),
           P(name + "_b", (cx - rx * 0.8, cy - ry * 0.85, z0), (cx + rx * 0.8, cy + ry * 0.85, z1), fn),
           P(name + "_c", (cx - rx * 0.5, cy - ry, z0), (cx + rx * 0.5, cy + ry, z1), fe)]
    return out

def heightfield(name, x0, x1, y0, y1, zf, zb, colf, step=0.5, zq=0.25):
    """곡면 판: 칸 (x, y) 앞면 z = zf(x, y) (작을수록 앞), 뒤는 zb. colf(x, y, n) → 색 · None(빈 칸).
    같은 줄에서 높이 · 색이 같은 칸은 하나로 합침."""
    out = []
    ny = int(round((y1 - y0) / step)); nx = int(round((x1 - x0) / step))
    e = 0.05
    for jy in range(ny):
        y = y0 + jy * step; yc = y + step / 2
        row = []
        for ix in range(nx):
            x = x0 + ix * step; xc = x + step / 2
            z = zf(xc, yc)
            if z is None: row.append(None); continue
            dzdx = (zf(xc + e, yc) or z) - (zf(xc - e, yc) or z)
            dzdy = (zf(xc, yc + e) or z) - (zf(xc, yc - e) or z)
            n = (dzdx / (2 * e), dzdy / (2 * e), -1.0); L = math.sqrt(n[0] ** 2 + n[1] ** 2 + 1); n = (n[0] / L, n[1] / L, n[2] / L)
            c = colf(xc, yc, n)
            row.append(None if c is None else (q(z, zq), tuple(c)))
        ix = 0
        while ix < nx:
            if row[ix] is None: ix += 1; continue
            k = ix
            while k + 1 < nx and row[k + 1] == row[ix]: k += 1
            z, c = row[ix]
            out.append(P("%s_%d_%d" % (name, jy, ix), (x0 + ix * step, y, z), (x0 + (k + 1) * step, y + step, max(zb, z + 0.25)),
                         flat(c, top=sh(c, 1.08), side=sh(c, 0.96), bottom=sh(c, 0.9))))   # 계단 옆면은 앞면과 거의 같은 색 → 줄이 안 보임
            ix = k + 1
    return out

def gauss(x, y, cx, cy, sx, sy): return math.exp(-(((x - cx) / sx) ** 2 + ((y - cy) / sy) ** 2))

def hf(name, axis, sgn, a0, a1, b0, b1, depth, back, colf, sa=0.25, sb=0.25, q_=0.25):
    """곡면 판 (모든 방향): axis 'z' → 칸 (x, y), 겉면 z = depth(x, y) · 'x' → 칸 (z, y), 겉면 x · 'y' → 칸 (x, z), 겉면 y.
    sgn = 겉면이 바라보는 쪽 (−1: −축 · +1: +축). back = 안쪽 끝. colf(a, b, n) → 색 · None. 같은 줄 같은 칸은 합침."""
    out = []; e = 0.05
    na = int(round((a1 - a0) / sa)); nb = int(round((b1 - b0) / sb))
    for jb in range(nb):
        bb = b0 + jb * sb; bc = bb + sb / 2
        row = []
        for ia in range(na):
            ac = a0 + ia * sa + sa / 2
            d = depth(ac, bc)
            if d is None: row.append(None); continue
            da = ((depth(ac + e, bc) or d) - (depth(ac - e, bc) or d)) / (2 * e)
            db = ((depth(ac, bc + e) or d) - (depth(ac, bc - e) or d)) / (2 * e)
            g = [0.0, 0.0, 0.0]; ax = "xyz".index(axis)
            pa, pb = {"z": (0, 1), "x": (2, 1), "y": (0, 2)}[axis]
            g[pa] = -da * sgn; g[pb] = -db * sgn; g[ax] = 1.0
            g = [v * sgn if i == ax else v for i, v in enumerate(g)]
            L = math.sqrt(sum(v * v for v in g)); n = tuple(v / L for v in g)
            c = colf(ac, bc, n)
            row.append(None if c is None else (q(d, q_), tuple(c)))
        ia = 0
        while ia < na:
            if row[ia] is None: ia += 1; continue
            k = ia
            while k + 1 < na and row[k + 1] == row[ia]: k += 1
            d, c = row[ia]
            u0, u1 = a0 + ia * sa, a0 + (k + 1) * sa
            if sgn < 0: d0, d1 = d, max(back, d + 0.25)
            else: d0, d1 = min(back, d - 0.25), d
            if axis == "z": f, t = (u0, bb, d0), (u1, bb + sb, d1)
            elif axis == "x": f, t = (d0, bb, u0), (d1, bb + sb, u1)
            else: f, t = (u0, d0, bb), (u1, d1, bb + sb)
            out.append(P("%s_%d_%d" % (name, jb, ia), f, t, flat(c, top=sh(c, 1.06), side=sh(c, 0.97), bottom=sh(c, 0.92))))
            ia = k + 1
    return out

def posbox(name, f, t, colat):
    """상자 면마다 위치로 색 칠하기: colat(face, x, y, z) → 색 · None(바탕 없음=투명) (GA · 3D 그림기와 같은 면 방향)"""
    (x0, y0, z0), (x1, y1, z1) = f, t
    def fn(w, h, face, R):
        im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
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
                if c is not None: im.putpixel((i, j), tuple(c) + (255,))
        return im
    return P(name, f, t, fn)

# ---------------------------------------------------------------- 색
BLK, BLK_L, BLK_G = C("17171c"), C("24242c"), C("3c3c48")
LEATH, LEATH_L = C("1b1918"), C("2a2724")
GLASS, GLASS_L, RIM = C("17201f"), C("6e8e8e"), C("34343c")
HOLE = C("040405")
PL = C("1d1c21")                                                    # 역병 가면 가죽 (검정, 살짝 차가운 빛)
PL_SEAM, PL_STITCH = C("0b0b0e"), C("4a4954")
STEEL, STEEL_L, STEEL_D = C("5c5c66"), C("a8a8b2"), C("34343c")      # 은빛 리벳 · 고글 테
PG, PG_L = C("0c1012"), C("5d6e74")                                 # 고글 유리 (검은 유리 · 반짝)
PLP = [C(h) for h in ("0e0d11", "141318", "1a191f", "211f27", "2a2831", "36343f", "47454f", "5e5c68")]   # 검은 가죽 명암 (그늘 → 윤기)
def lp(n, bias=0.0):
    """검은 가죽: 법선 → 팔레트 단계 (곱하기가 아니라 단계라 검정에서도 둥근 명암이 보임)"""
    d = max(0.0, n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2])
    v = 1.2 + 5.6 * d ** 1.6 + bias
    return PLP[max(0, min(len(PLP) - 1, int(round(v))))]

# ---------------------------------------------------------------- 가면
def beak():
    """검은 역병 의사 가면 (참고: 가죽 새 부리 가면) — 얼굴을 감싼 곡면 가죽판(이마 가운데 솔기 · 눈 둘레 솔기) ·
    튀어나온 둥근 고글 눈 둘(은빛 테 · 검은 유리) · 아래로 휘며 길게 뻗은 부리(위 능선 박음질 · 아래 은빛 숨구멍 리벳 두 줄 · 콧구멍) ·
    관자놀이 리벳 셋 · 머리 뒤로 두른 끈 + 정수리 끈 · 은빛 버클. 각진 상자가 드러나지 않게 0.25px 곡면."""
    out = []
    EX, EY, ER, EG = 2.15, -4.7, 1.62, 1.08                         # 고글 중심 · 테 바깥 · 유리 반지름
    def bulge(x, y): return 1.0 * math.cos(min(1, abs(x) / 4.6) * math.pi / 2) ** 0.8 * (1 - 0.45 * max(0, (-y - 5.5) / 3) ** 2) * (1 - 0.3 * max(0, (y + 1.5) / 2) ** 2)
    def eye_r(x, y): return math.hypot(abs(x) - EX, y - EY)
    # 얼굴 앞판 (z) — 고글 테 · 유리도 같은 판에서 (테 = 둥근 고리로 솟음, 유리 = 테보다 들어감)
    def zf(x, y):
        if abs(x) > 4.45 or y < -8.35 or y > 0.45: return None
        if abs(x) > 3.9 and y < -7.8 and math.hypot(abs(x) - 3.9, y + 7.8) > 0.55: return None    # 둥근 윗모서리
        z = -4.3 - bulge(x, y)
        r = eye_r(x, y)
        if r < EG: return z - 0.55 - 0.12 * (1 - r / EG)                                         # 유리 (살짝 볼록)
        if r < ER: return z - 0.95 + 0.25 * abs((r - (EG + ER) / 2) / ((ER - EG) / 2)) ** 2       # 테 (둥글게)
        return z
    def zcol(x, y, n):
        r = eye_r(x, y)
        if r < EG:
            if math.hypot(abs(x) - EX + 0.38, y - EY + 0.4) < 0.3: return PG_L                    # 유리 반짝
            return sh(PG, 1.0 + 0.6 * max(0, -n[1]))
        if r < ER: return shade(STEEL, n, (0.5, 0.65, 0.8, 1.0, 1.25))
        if r < ER + 0.25: return PL_SEAM                                                           # 테 둘레 솔기 홈
        if abs(x) < 0.13 and y < -5.9: return PL_STITCH if int((y + 9) * 4) % 2 else PL_SEAM       # 이마 가운데 솔기 (박음질)
        if abs(x) > 3.55 and abs(x) < 4.2 and (abs(y + 6.4) < 0.2 or abs(y + 5.6) < 0.2) and abs(abs(x) - 3.85) < 0.2:
            return STEEL_L                                                                         # 관자놀이 리벳
        return lp(n)
    out += hf("m_face", "z", -1, -4.5, 4.5, -8.5, 0.5, zf, -4.0, zcol)
    # 옆판 (x) — 볼을 감싸 귀 앞까지, 뒤 모서리 둥글게
    for sgn in (-1, 1):
        def xf(z, y, sgn=sgn):
            if z < -4.3 or z > -0.6 or y < -8.1 or y > 0.2: return None
            if z > -1.4 and math.hypot(z + 1.4, (y + 4) * 0.2) > 0.8: return None
            if z > -1.4 and (y < -7.3 or y > -0.6): return None
            return sgn * (4.25 + 0.22 * math.cos((z + 2.5) / 2.0) * math.cos((y + 4) / 5))
        def xcol(z, y, n):
            if abs(z + 1.0) < 0.2 and (abs(y + 6.1) < 0.2 or abs(y + 5.5) < 0.2) : return STEEL_L
            if abs(z + 0.75) < 0.2 and abs(y + 5.8) < 0.2: return STEEL_L
            return lp(n)
        out += hf("m_side%s" % ("r" if sgn < 0 else "l"), "x", sgn, -4.3, -0.5, -8.25, 0.25, xf, sgn * 4.0, xcol)
    # 윗판 (y) — 이마에서 정수리 앞쪽까지 둥글게
    def yf(x, z):
        if abs(x) > 4.1 or z < -4.3 or z > -1.0: return None
        if abs(x) > 3.6 and math.hypot(abs(x) - 3.6, min(0, z + 3.8)) > 0.5: return None
        return -8.2 - 0.25 * math.cos(x / 4.2 * math.pi / 2) * (1 - (z + 4.3) / 3.3 * 0.5)
    def ycol(x, z, n):
        if abs(x) < 0.13: return PL_STITCH if int(z * 4) % 2 else PL_SEAM
        return lp(n)
    out += hf("m_top", "y", -1, -4.25, 4.25, -4.3, -0.75, yf, -8.0, ycol)
    # 부리: 위 능선은 고글 사이에서 시작해 아래로 휘고, 아래 선은 턱에서 거의 곧게 → 끝은 턱보다 아래 (갈고리)
    LEN = 11.0
    def top_(t): return -4.45 + 1.0 * t + 5.15 * t ** 2.4
    def bot_(t): return 0.35 + 0.2 * t + 1.2 * t ** 2.6
    def half(t): return 1.9 * (1 - t) ** 0.6 + 0.12
    def hw(z, y):
        t = (-4.6 - z) / LEN
        if t < 0 or t > 1: return None
        a, b = top_(t), bot_(t)
        if y < a or y > b: return None
        s = (y - a) / max(0.01, b - a)
        return half(t) * (min(1, s / 0.35) ** 0.5) * (1 - 0.25 * max(0, s - 0.7) ** 2)
    # 부리는 x 로 대칭이라 한 칸 = 양쪽을 다 덮는 상자 하나 (z 로 합침)
    rows = {}
    ST = 0.25
    for jy in range(int(round(6.4 / ST))):
        y = -4.5 + jy * ST; yc = y + ST / 2
        run = None
        for iz in range(int(round(LEN / ST)) + 1):
            z1 = -4.6 - iz * ST; zc = z1 - ST / 2
            w = hw(zc, yc)
            key = None if w is None or w < 0.1 else q(w, 0.25)
            if run and run[0] == key: run[2] = zc - ST / 2; continue
            if run and run[0] is not None: rows.setdefault(jy, []).append(tuple(run))
            run = [key, z1, zc - ST / 2]
        if run and run[0] is not None: rows.setdefault(jy, []).append(tuple(run))
    def beak_col(face, x, y, z):
        t = (-4.6 - z) / LEN; a, b = top_(t), bot_(t); s = (y - a) / max(0.01, b - a)
        if face == "top" and abs(x) < 0.14: return PL_STITCH if int(z * 4) % 2 else PL_SEAM     # 위 능선 박음질
        if face in ("right", "left", "front", "back"):
            if b - y < 0.3: return PL_SEAM                                                     # 아래 입 솔기
            if 0.12 < t < 0.8 and abs(y - (b - 0.6)) < 0.13 and abs(((-z - 5.3) / 1.5) % 1 - 0.5) < 0.09: return STEEL   # 숨구멍 리벳 줄
            if 0.03 < t < 0.1 and s < 0.45 and abs(abs(x) - 0.5) < 0.25 and face == "front": return HOLE                   # 콧구멍
        # 부리 단면의 법선: 위쪽(능선)은 위를 · 아래로 갈수록 옆을 봄, 끝으로 갈수록 아래로 기움
        up = max(0.0, 1 - s * 1.5); side = 1 - up
        tilt = 0.3 + 0.9 * t ** 1.5                                          # 끝쪽은 앞-아래를 봄
        sx = -1 if x < 0 else 1
        if face == "top": n = (0.15 * sx, -0.9 + 0.3 * t, -tilt * 0.5)
        else: n = (sx * (0.35 + 0.6 * side), -0.75 * up + 0.2 * side, -0.35 - 0.3 * tilt)
        L = math.sqrt(sum(v * v for v in n)); n = tuple(v / L for v in n)
        return lp(n, 0.3)
    for jy, runs in rows.items():
        y = -4.5 + jy * ST
        for n_, (w, z1, z0) in enumerate(runs):
            out.append(posbox("m_bk_%d_%d" % (jy, n_), (-w, y, z0), (w, y + ST, z1), beak_col))
    # 머리 뒤로 두른 끈 (이마 높이) + 정수리 끈 + 버클
    SC = C("15141a")
    out += [P("m_strap_r", (-4.6, -6.5, -0.8), (-4.25, -5.6, 4.35), flat(SC)),
            P("m_strap_l", (4.25, -6.5, -0.8), (4.6, -5.6, 4.35), flat(SC)),
            P("m_strap_b", (-4.25, -6.5, 4.0), (4.25, -5.6, 4.6), flat(SC)),
            P("m_strap_t", (-0.45, -8.6, -1.0), (0.45, -8.25, 4.25), flat(SC)),
            P("m_strap_tb", (-0.45, -8.25, 4.25), (0.45, -6.5, 4.6), flat(SC)),
            P("m_buckle", (-0.55, -6.65, 4.55), (0.55, -5.45, 4.8), flat(STEEL, side=STEEL_D, top=STEEL_L)),
            P("m_buck_r", (-4.8, -6.6, -0.7), (-4.55, -5.5, 0.0), flat(STEEL, side=STEEL_D, top=STEEL_L)),
            P("m_buck_l", (4.55, -6.6, -0.7), (4.8, -5.5, 0.0), flat(STEEL, side=STEEL_D, top=STEEL_L))]
    return out

def shadow():
    """검은 그림자 해골 가면 (데스 쉐도우 느낌, 가상 디자인): 각진 면(로우폴리)으로 깎은 검은 해골 전술 가면 —
    큰 타원 눈구멍(안은 검은 두건 · 희미한 눈) · 눈 위로 화난 듯 솟은 눈썹 날 · 가운데 콧등 능선 · 거꾸로 된 세모 코 구멍 + 옆 틈 둘 ·
    광대 아래로 꺾인 면 · 볼 통풍 틈 · 이를 다문 턱(이 줄 · 위아래 틈) · 뾰족해지는 턱끝 · 옆으로 감싸는 날개(통풍 창 · 끈 고리) · 머리끈"""
    GM = C("1d1e23")                                                                     # 무광 검정 (면마다 빛이 달라 각이 보임)
    def wrapf(i, j, w, h):
        if j in (7, 8) and i in (w // 2 - 4, w // 2 - 3, w // 2 + 2, w // 2 + 3): return C("4a4642")   # 눈구멍 안쪽 깊이 희미한 눈
        return C("08080a")
    out = rbox("m_wrap", (-4.5, -8.6, -4.3), (4.5, 0.25, 4.55), 0.75, painted(C("111114"), wrapf))
    EX, EY, ERX, ERY = 2.0, -4.75, 1.55, 1.1
    def eye(x, y): return ((abs(x) - EX) / ERX) ** 2 + ((y - EY) / ERY) ** 2
    def bottom(x): return 0.75 - 0.32 * abs(x)                                          # 아래로 갈수록 좁아지는 턱
    def height(x, y):
        ax = abs(x)
        h = 1.25 - 0.2 * ax                                                              # 가운데 능선 → 양쪽으로 비스듬한 두 면
        if ax > 2.7: h -= 0.35 * (ax - 2.7)                                              # 광대 바깥으로 꺾임
        if y < -6.4: h -= 0.22 * (-6.4 - y)                                              # 이마가 뒤로 눕는 면
        e = eye(x, y)
        if 1.0 < e < 1.9 and y < EY: h += 0.45 * (1.0 if ax < 3.4 else 0.5) * (1 - abs(e - 1.45) / 0.45) + 0.2 * (1 - ax / 4.3)   # 눈썹 날 (가운데로 갈수록 높음 = 화난 눈)
        if 1.0 < e < 1.6 and y >= EY: h += 0.15                                          # 눈 아래 테
        if ax < 0.9 and -6.0 < y < -4.0: h += 0.25 * (1 - ax / 0.9)                      # 콧등
        if 2.0 < ax < 3.6 and -3.3 < y < -2.4: h += 0.3                                  # 광대뼈
        if -1.6 < y < 0.0 and ax < 2.6:                                                  # 다문 이 (이마다 솟음)
            tooth = int(math.floor((x + 2.6) / 0.5))
            h += 0.25 if tooth % 2 == 0 else 0.12
        if y > 0.0: h -= 0.25                                                            # 턱 밑 면
        return h
    def zf(x, y):
        if abs(x) > 4.3 or y < -8.25 or y > bottom(x): return None
        if eye(x, y) < 1.0: return None                                                  # 눈구멍 (뚫림)
        if -4.0 < y < -2.5 and abs(x) < 0.25 + 0.55 * (y + 4.0) / 1.5: return None        # 거꾸로 된 세모 코 구멍
        if -3.6 < y < -2.6 and 1.05 < abs(x) < 1.3: return None                           # 코 옆 틈
        if -2.4 < y < -0.6 and 3.0 < abs(x) < 3.5 and abs((abs(x) - 3.0) - (y + 2.4) * 0.25) < 0.3: return None   # 볼 통풍 틈 (비스듬)
        if -0.85 < y < -0.65 and abs(x) < 2.4: return None                               # 위아래 이 사이 틈
        return -4.55 - height(x, y)
    def col(x, y, n):
        d = max(0.0, n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2])
        k = min((0.55, 0.75, 1.0, 1.3, 1.7, 2.2), key=lambda L: abs(L - (0.45 + 1.9 * d ** 2)))   # 면마다 뚜렷한 명암 (각진 느낌)
        return sh(GM, k)
    out += heightfield("m_face", -4.5, 4.5, -8.5, 1.0, zf, -4.3, col, step=0.25, zq=0.125)    # 0.25px 칸 (눈 · 코 · 이가 또렷하게)
    # 옆 날개: 얼굴 가장자리에서 귀 쪽으로 감쌈 · 통풍 창 둘 · 끈 고리
    def wingf(i, j, w, h):
        if 2 <= j <= 5 and 2 <= i <= w - 3: return False                                 # 위 통풍 창
        if 8 <= j <= 10 and 3 <= i <= w - 3: return False                                # 아래 통풍 창
        return None
    for s_, sx in (("r", -1), ("l", 1)):
        x0, x1 = (4.3, 4.75) if sx > 0 else (-4.75, -4.3)
        def wing(w, h, face, R, sx=sx):
            im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
            for j in range(h):
                for i in range(w):
                    hole = face in ("left", "right") and ((3 <= j <= 6 and 2 <= i <= w - 3) or (10 <= j <= 12 and 3 <= i <= w - 4))
                    if hole: continue
                    c = {"top": sh(GM, 1.3), "bottom": sh(GM, 0.6)}.get(face, sh(GM, 0.95 if face in ("left", "right") else 0.8))
                    im.putpixel((i, j), tuple(c) + (255,))
            return im
        out.append(P("m_wing_" + s_, (x0, -7.5, -4.7), (x1, -0.75, -1.75), wing))
        out.append(P("m_clip_" + s_, (min(x0, x1) - (0.25 if sx < 0 else 0), -6.75, -2.25), (max(x0, x1) + (0.25 if sx > 0 else 0), -5.5, -1.25), flat(C("2e2e34"))))
    out += rbox("m_strap", (-4.8, -6.6, -1.5), (4.8, -5.7, 4.8), 0.3, flat(C("1a1a1e")))
    out += rbox("m_strap_t", (-0.8, -8.9, -1.5), (0.8, -8.55, 4.8), 0.15, flat(C("1a1a1e")))
    return out

def gas():
    """검은 방독면: 고무 두건(둥근 모서리) · 볼록한 고무 얼굴판 · 테 두른 둥근 렌즈 둘 · 가운데 둥근 숨구멍 · 양 볼 원통 정화통(골) · 뒤 끈"""
    RB = C("141416")
    out = rbox("m_hood", (-4.5, -8.6, -4.45), (4.5, 0.25, 4.55), 0.75, flat(RB))
    def zf(x, y):
        if (x / 3.9) ** 2 + ((y + 3.6) / 3.4) ** 2 > 1.0: return None
        return -4.5 - 0.7 * math.cos(x / 3.9 * math.pi / 2) * math.cos((y + 3.6) / 3.4 * math.pi / 2) - 0.35 * gauss(x, y, 0, -1.6, 1.4, 1.0)
    out += heightfield("m_face", -4.0, 4.0, -7.0, -0.25, zf, -4.3, lambda x, y, n: shade(C("1b1b1f"), n))
    for s, cx in (("r", -1.75), ("l", 1.75)):                                          # 렌즈: 두꺼운 테 → 유리 → 반짝
        out += disc("m_rim_" + s, cx, -4.6, -5.55, -4.9, 1.35, 1.35, flat(RIM, top=sh(RIM, 1.4)))
        out += disc("m_gl_" + s, cx, -4.6, -5.65, -5.45, 1.0, 1.0, flat(GLASS))
        out.append(P("m_gls_" + s, (cx - 0.55, -5.25, -5.75), (cx - 0.15, -4.9, -5.6), flat(GLASS_L)))
    for k in range(4):                                                                  # 숨구멍: 앞으로 좁아지는 둥근 마개
        out += disc("m_port%d" % k, 0.0, -1.7, -5.2 - k * 0.3 - 0.3, -5.2 - k * 0.3, 1.05 - k * 0.12, 0.95 - k * 0.12, flat(C("202026") if k % 2 else C("2a2a30")))
    out.append(P("m_port_g", (-0.5, -2.1, -6.45), (0.5, -1.3, -6.35), flat(HOLE)))
    for s, cx in (("r", -2.7), ("l", 2.7)):                                            # 정화통: 볼에서 앞으로 원통 (골 진 원판 6장)
        for k in range(6):
            z1 = -4.9 - k * 0.3; z0 = z1 - 0.3
            c = C("2c2c33") if k % 2 == 0 else C("1d1d22")
            out += disc("m_flt_%s%d" % (s, k), cx, -1.2, z0, z1, 1.15, 1.15, flat(c, top=sh(c, 1.5)))
        out += disc("m_flt_%sc" % s, cx, -1.2, -6.85, -6.7, 0.75, 0.75, flat(C("101014")))   # 정화통 끝 구멍판
    strap = flat(C("1e1e22"))
    out += rbox("m_strap_s", (-4.8, -6.2, -3.6), (4.8, -5.4, 4.8), 0.3, strap)
    out += rbox("m_strap_t", (-0.8, -8.9, -3.2), (0.8, -8.55, 4.8), 0.15, strap)
    out += rbox("m_strap_b", (-4.8, -3.0, 0.0), (4.8, -2.3, 4.8), 0.3, strap)
    return out

def sack():
    """검은 자루: 헐렁하게 부푼 삼베 자루 (둥근 모서리 · 옆으로 처진 주름) · 위 두 모서리가 귀처럼 삐죽 · 꿰맨 X 눈 · 꿰맨 입 · 목을 조인 끈 · 매듭과 늘어진 끈"""
    SK = C("1c1a1c")
    def face(i, j, w, h):
        for cx in (w // 2 - 4, w // 2 + 3):
            for d in (-1, 0, 1):
                if (i, j) in ((cx + d, 6 + d), (cx + d, 6 - d)): return C("8a8478")
        if j == 12 and w // 2 - 4 <= i <= w // 2 + 3: return C("8a8478")
        if j in (11, 13) and w // 2 - 4 <= i <= w // 2 + 3 and i % 2 == 0: return C("6a665c")
        if (i * 3 + j * 5) % 11 == 0: return C("262428")
        return None
    out = rbox("m_sack", (-4.8, -8.5, -4.8), (4.8, 0.0, 4.8), 1.0, painted(SK, face))
    # 부풀어 처진 주름: 양옆 · 뒤로 둥근 불룩함 (원판을 옆으로 눕혀 쌓은 것 대신 얕은 곡면판)
    def bulge(side):
        def zf(z, y):
            if not (-7.5 < y < -0.5): return None
            return 0.45 * math.cos((y + 4.0) / 3.6 * math.pi / 2) * math.cos(z / 4.0 * math.pi / 2)
        return zf
    for s, sx in (("r", -1), ("l", 1)):                                                 # 옆면 불룩 (x 쪽으로) — 세로 줄무늬 띠 몇 장
        for k, (y0, y1, d) in enumerate(((-7.0, -5.5, 0.25), (-5.5, -2.5, 0.5), (-2.5, -1.0, 0.25))):
            x0 = 4.8 * sx; x1 = x0 + d * sx
            out.append(P("m_blg_%s%d" % (s, k), (min(x0, x1), y0, -3.5), (max(x0, x1), y1, 3.5), flat(SK, side=sh(SK, 0.95))))
    for s, sx in (("r", -1), ("l", 1)):                                                 # 위 모서리 귀: 둥근 덩어리 (원판 3장)
        for k in range(3):
            out += disc("m_ear_%s%d" % (s, k), sx * (3.9 + 0.25 * k), -8.5 - 0.3 * k, -0.9 + k * 0.2, 0.9 - k * 0.2, 0.75 - 0.2 * k, 0.45 - 0.08 * k, flat(SK, top=sh(SK, 1.4)))
    out += rbox("m_tie", (-5.0, -1.0, -5.0), (5.0, -0.25, 5.0), 0.35, flat(C("3a342a")))
    out += disc("m_knot", 0.0, -0.6, -5.6, -4.95, 0.8, 0.65, flat(C("4a4232")))
    out += [P("m_tail_a", (-0.7, -0.1, -5.45), (-0.2, 2.2, -5.15), flat(C("3a342a"))), P("m_tail_b", (0.25, -0.1, -5.45), (0.75, 1.4, -5.15), flat(C("3a342a")))]
    return out

def mesh():
    """검은 철망 가면: 앞으로 둥글게 부푼 철망 얼굴 (칸마다 곡면 높이, 철선 · 구멍) · 그 뒤 검은 두건과 희미한 두 눈 · 둥근 가죽 테 · 목 덮개 · 뒤 끈"""
    def wrapf(i, j, w, h):
        if j in (7, 8) and i in (w // 2 - 4, w // 2 - 3, w // 2 + 2, w // 2 + 3): return C("5a5450")
        return C("0a0a0c")
    out = rbox("m_wrap", (-4.5, -8.6, -4.3), (4.5, 0.25, 4.55), 0.75, painted(C("121216"), wrapf))
    RX, RY, CY = 3.75, 3.4, -4.0
    def zf(x, y):
        u = (x / RX) ** 2 + ((y - CY) / RY) ** 2
        if u > 1.0: return None
        return -4.6 - 1.5 * math.sqrt(max(0.0, 1 - u))
    def col(x, y, n):
        u = (x / RX) ** 2 + ((y - CY) / RY) ** 2
        if u > 0.82: return shade(C("26242a"), n)                                       # 가장자리 둥근 가죽 테
        ix, iy = int(math.floor((x + 8) / 0.5)), int(math.floor((y + 16) / 0.5))
        if ix % 2 == 1 and iy % 2 == 1: return None                                     # 그물 구멍
        return shade(C("3a3a42"), n, (0.7, 0.9, 1.1, 1.4, 1.8))                          # 철선 (빛 받는 곳 반짝)
    out += heightfield("m_mesh", -RX, RX, CY - RY, CY + RY, zf, -4.4, col, step=0.5)
    def bib_z(x, y):
        if abs(x) > 3.6: return None
        return -4.6 - 0.9 * math.cos(x / 3.6 * math.pi / 2) * (1 - (y + 0.75) / 2.5)
    out += heightfield("m_bib", -3.75, 3.75, -0.75, 1.5, bib_z, -4.3, lambda x, y, n: shade(C("1e1d22"), n))
    out += rbox("m_strap", (-4.8, -5.0, -4.0), (4.8, -4.25, 4.8), 0.3, flat(C("1e1e22")))
    return out

def ghost():
    """검은 천 유령: 둥근 정수리로 뒤집어쓴 검은 천 · 구멍 눈 둘 · 어깨로 물결치며 늘어진 자락 (주름마다 길이 · 앞뒤가 다름)"""
    SH = C("17171b")
    def face(i, j, w, h):
        for cx in (w // 2 - 3, w // 2 + 2):
            if cx - 1 <= i <= cx + 1 and 6 <= j <= 9: return C("2a2a32") if j == 9 else HOLE
        return C("202026") if i % 4 == 0 else None
    out = rbox("m_sheet", (-4.75, -8.5, -4.75), (4.75, 0.0, 4.75), 1.0, painted(SH, face))
    for k in range(4):                                                                  # 둥근 정수리 (점점 좁아지는 판 넷)
        r = 4.25 - k * 0.95
        out += rbox("m_dome%d" % k, (-r, -8.75 - k * 0.3, -r), (r, -8.45 - k * 0.3, r), min(0.5, r * 0.3), flat(SH, top=sh(SH, 1.5)))
    # 자락: 네 둘레를 0.75px 띠로 나눠, 띠마다 길이 · 바깥으로 나온 정도가 물결처럼 다름
    import random as _r
    R = _r.Random(7)
    for side in ("f", "b", "r", "l"):
        for k in range(13):
            a = -4.75 + k * 0.75
            ln = 1.6 + 1.1 * (0.5 + 0.5 * math.sin(k * 1.3 + {"f": 0, "b": 1.7, "r": 3.1, "l": 4.4}[side])) + R.random() * 0.4
            o = 0.25 * (k % 2)
            c = SH if k % 2 else sh(SH, 1.2)
            if side == "f": f, t = (a, 0.0, -5.0 - o), (a + 0.75, ln, -4.75 - o)
            elif side == "b": f, t = (a, 0.0, 4.75 + o), (a + 0.75, ln, 5.0 + o)
            elif side == "r": f, t = (-5.0 - o, 0.0, a), (-4.75 - o, ln, a + 0.75)
            else: f, t = (4.75 + o, 0.0, a), (5.0 + o, ln, a + 0.75)
            if a + 0.75 > 4.75 + 1e-6: continue
            out.append(P("m_hem_%s%d" % (side, k), f, t, flat(c, open_faces=("bottom",))))
    return out

MASKS = {"beak": beak, "shadow": shadow, "gas": gas, "sack": sack, "mesh": mesh, "ghost": ghost}
def mask3d(kind): return MASKS[kind]() if kind in MASKS else []

if __name__ == "__main__":
    import gang_armor as GA
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    S = 34
    BG = (104, 108, 116)
    names = {"beak": "검은 새 부리", "shadow": "검은 그림자", "gas": "검은 방독면", "sack": "검은 자루", "mesh": "검은 철망 가면", "ghost": "검은 천 유령"}
    cells = []
    for k in MASKS:
        parts = mask3d(k)
        pics = [GA.render(None, [], parts, v, S=S, pad=8, skin=False).crop((S * 5, S * 0, S * 25, S * 14)) for v in ("front", "right")]
        cells.append((k, pics, len(parts)))
    cw, ch = cells[0][1][0].width, cells[0][1][0].height
    im = Image.new("RGB", (3 * (cw * 2 + 30) + 30, 2 * (ch + 50) + 60), BG); d = ImageDraw.Draw(im)
    d.text((20, 14), "비질리아 3D 가면 — 실제 가면처럼 부드럽게 (곡면 판 · 둥근 원판 · 모서리 깎은 상자) · 정면 · 옆", font=A.font(22), fill=(20, 20, 24))
    for n, (k, pics, cnt) in enumerate(cells):
        x = 20 + (n % 3) * (cw * 2 + 30); y = 56 + (n // 3) * (ch + 50)
        for m, p_ in enumerate(pics): im.paste(p_, (x + m * cw, y), p_)
        d.text((x + cw, y + ch + 16), "%s  (상자 %d)" % (names[k], cnt), font=A.font(17), fill=(20, 20, 24), anchor="mm")
    im.save(os.path.join(out, "vigilia_masks_3d.png"))
    print("ok", {k: c for k, _, c in cells})

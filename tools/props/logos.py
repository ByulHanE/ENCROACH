"""v4 브랜드 로고 (요구 #132·#136): 회사 21 + 편의점 4. 모두 가상 회사 오리지날 디자인 — 실제 상표를 본뜨지 않음.
세계 로고 모음에서 '유형'만 참고해 회사마다 다른 유형으로:
  고리+띠 글자 · 줄무늬 모노그램 · 불꽃 심볼 · 타원 속 필기체 · 해 뜨는 소문자 · 경선 지구 · 아르케(기존 로고) · 매 날개 V ·
  방패 문장 · 겹 봉우리 · 네모 상자 모노그램 · 오로라 띠 원 · 반쪽 해 · 원형 인장 · 필기체 + 열매 · 프리즘 · 앱 아이콘 Q ·
  상자 속 글자 · 엇갈린 화살 · 네 잎 십자 · 기둥 머리 + 세리프 · (편의점) 번개 원 · 시계 상자 · 등불 육각 · 입체 큐브
draw(i, S) → S×S RGBA (바탕 투명, 모양 밖은 잘림). 3배 크기로 그린 뒤 줄여 매끈하게."""
import math, glob
from PIL import Image, ImageDraw, ImageFont, ImageFilter

FNT = {
    "black": ("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 1),
    "bold": ((glob.glob("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc") or ["/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc"])[0], 1),
    "serif": ("/usr/share/fonts/opentype/noto/NotoSerifCJK-Bold.ttc", 1),
    "dejavu": ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 0),
    "cond": ((glob.glob("/usr/share/fonts/truetype/dejavu/DejaVuSansCondensed-Bold.ttf") or ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"])[0], 0),
    "italic": ((glob.glob("/usr/share/fonts/truetype/dejavu/DejaVuSans-BoldOblique.ttf") or ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"])[0], 0),
    "serifit": ((glob.glob("/usr/share/fonts/truetype/dejavu/DejaVuSerif-BoldItalic.ttf") or ["/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf"])[0], 0),
}


def font(name, px):
    p, idx = FNT[name]
    return ImageFont.truetype(p, max(4, int(px)), index=idx) if p.endswith(".ttc") else ImageFont.truetype(p, max(4, int(px)))


def ctext(d, cx, cy, s, f, fill, track=0.0):
    """가운데 (cx, cy) 에 글자 (자간 track = 글자 크기 배수)"""
    ws = [d.textlength(c, font=f) for c in s]
    gap = track * f.size
    W = sum(ws) + gap * (len(s) - 1)
    bb = d.textbbox((0, 0), "H", font=f)
    y = cy - (bb[1] + bb[3]) / 2
    x = cx - W / 2
    for c, w in zip(s, ws):
        d.text((x, y), c, font=f, fill=fill); x += w + gap
    return W


def fit_font(d, s, name, maxw, maxpx, track=0.0):
    px = maxpx
    while px > 6:
        f = font(name, px)
        W = sum(d.textlength(c, font=f) for c in s) + track * px * (len(s) - 1)
        if W <= maxw: return f
        px *= 0.93
    return font(name, 6)


def circle_text(img, cx, cy, r, s, f, fill, start=-90, span=300):
    """원 둘레 글자 (위쪽부터 시계 방향)"""
    n = len(s)
    for k, ch in enumerate(s):
        a = math.radians(start - span / 2 + span * (k + 0.5) / n)
        g = Image.new("RGBA", (int(f.size * 1.6), int(f.size * 1.6)), (0, 0, 0, 0))
        gd = ImageDraw.Draw(g); gd.text((g.width / 2, g.height / 2), ch, font=f, fill=fill, anchor="mm")
        g = g.rotate(-math.degrees(a) - 90, resample=Image.BICUBIC)
        img.alpha_composite(g, (int(cx + r * math.cos(a) - g.width / 2), int(cy + r * math.sin(a) - g.height / 2)))


def rgba(c, a=255): return tuple(c) + (a,)


# ------------------------------------------------------------------ 회사 로고 (S = 캔버스 한 변)
def L_halcyon(im, d, S):              # 고리 + 가로 띠 위 글자 (고리는 띠에서 끊김)
    c, r, wl = S / 2, S * 0.44, S * 0.07
    blue, white = (30, 62, 150), (255, 255, 255)
    d.ellipse((c - r, c - r, c + r, c + r), outline=rgba(blue), width=int(wl))
    d.rectangle((c - r - wl * 0.2, c - S * 0.12, c + r + wl * 0.2, c + S * 0.12), fill=rgba(blue))
    f = fit_font(d, "HALCYON", "black", 2 * r * 0.9, S * 0.16, 0.06)
    ctext(d, c, c, "HALCYON", f, rgba(white), 0.06)
    for k in range(3):                                                    # 고리 위 날개 깃 세 줄
        y = c - S * 0.2 - k * S * 0.055
        d.line((c - S * 0.2 + k * S * 0.05, y, c + S * 0.24 - k * S * 0.03, y - S * 0.04), fill=rgba(blue), width=int(S * 0.03))


def L_northriver(im, d, S):           # 줄무늬 모노그램 'NR' (가로 줄 사이가 비어 강물 같음)
    teal, steel = (40, 150, 170), (70, 78, 88)
    f = font("black", S * 0.62)
    m = Image.new("L", (S, S), 0); md = ImageDraw.Draw(m)
    ctext(md, S / 2, S * 0.47, "NR", f, 255, -0.02)
    st = Image.new("L", (S, S), 0); sd = ImageDraw.Draw(st)
    n = 8; h = S * 0.62 / n
    for k in range(n):
        y0 = S * 0.16 + k * h
        sd.rectangle((0, y0, S, y0 + h * 0.62), fill=255)
    from PIL import ImageChops
    mm = ImageChops.multiply(m, st)
    col = Image.new("RGBA", (S, S), rgba(steel)); im.paste(col, (0, 0), mm)
    for k in range(3):                                                     # 아래 물결
        y = S * 0.84 + k * S * 0.045
        pts = [(S * 0.12 + i * S * 0.76 / 24, y + math.sin(i * 0.8 + k) * S * 0.012) for i in range(25)]
        d.line(pts, fill=rgba(teal), width=int(S * 0.022))


def L_corvane(im, d, S):              # 불꽃 깃털 심볼 (두 겹 곡선 날개) + 아래 기울임 글자
    o1, o2 = (236, 110, 30), (250, 190, 50)
    c = S / 2
    for k, col in ((0, o1), (1, o2)):
        pts = []
        for t in range(41):
            u = t / 40
            x = c + (u - 0.5) * S * (0.52 - k * 0.16) + math.sin(u * math.pi) * S * 0.08
            y = S * 0.7 - u * S * (0.58 - k * 0.1) + math.sin(u * math.pi * 1.4) * S * 0.06
            pts.append((x, y))
        back = [(p[0] + S * (0.13 - k * 0.05) * math.sin(i / 40 * math.pi), p[1] + S * 0.02) for i, p in reversed(list(enumerate(pts)))]
        d.polygon(pts + back, fill=rgba(col))
    f = fit_font(d, "CORVANE", "italic", S * 0.86, S * 0.15)
    ctext(d, c, S * 0.86, "CORVANE", f, rgba((40, 38, 40)))


def L_pellmark(im, d, S):             # 타원 속 필기체 글자 + 잎
    g, cream = (60, 118, 44), (250, 246, 232)
    d.ellipse((S * 0.03, S * 0.24, S * 0.97, S * 0.76), fill=rgba(g))
    d.ellipse((S * 0.06, S * 0.27, S * 0.94, S * 0.73), outline=rgba(cream), width=int(S * 0.012))
    f = fit_font(d, "Pellmark", "serifit", S * 0.78, S * 0.2)
    ctext(d, S / 2, S * 0.5, "Pellmark", f, rgba(cream))
    d.ellipse((S * 0.62, S * 0.1, S * 0.82, S * 0.22), fill=rgba(g))
    d.line((S * 0.6, S * 0.24, S * 0.75, S * 0.13), fill=rgba(cream), width=int(S * 0.012))


def L_orison(im, d, S):               # 해 뜨는 소문자 글자 ('o' 뒤로 반쪽 해 빛살)
    o, dk = (240, 140, 40), (40, 30, 60)
    c = S / 2
    for a in range(-170, -9, 20):
        ra = math.radians(a)
        d.line((c + math.cos(ra) * S * 0.2, S * 0.52 + math.sin(ra) * S * 0.2, c + math.cos(ra) * S * 0.36, S * 0.52 + math.sin(ra) * S * 0.36), fill=rgba(o), width=int(S * 0.035))
    d.pieslice((c - S * 0.16, S * 0.36, c + S * 0.16, S * 0.68), 180, 360, fill=rgba(o))
    f = fit_font(d, "orison", "dejavu", S * 0.9, S * 0.24)
    ctext(d, c, S * 0.72, "orison", f, rgba(dk))


def L_meridian(im, d, S):             # 경선 지구 (가는 선) + 오른쪽 위 항로 점
    b = (30, 64, 150); c, r, w = S / 2, S * 0.4, int(S * 0.04)
    d.ellipse((c - r, c - r, c + r, c + r), outline=rgba(b), width=w)
    for k in (0.35, 0.7):
        d.ellipse((c - r * k, c - r, c + r * k, c + r), outline=rgba(b), width=w)
    d.line((c, c - r, c, c + r), fill=rgba(b), width=w)
    d.line((c - r, c, c + r, c), fill=rgba(b), width=w)
    d.arc((c - r * 1.15, c - r * 1.15, c + r * 1.15, c + r * 1.15), 200, 330, fill=rgba((240, 120, 30)), width=int(S * 0.03))
    d.ellipse((c + r * 0.86 - S * 0.04, c - r * 0.62 - S * 0.04, c + r * 0.86 + S * 0.04, c - r * 0.62 + S * 0.04), fill=rgba((240, 120, 30)))


def L_arche(im, d, S):                # 기존 아르케 로고: 흰 판 · 청록 육각(꼭짓점 위) · Λ · ARCHE
    t, wbg = (20, 120, 120), (236, 240, 240)
    c = S / 2
    def hexp(r): return [(c + r * math.cos(math.radians(90 + 60 * k)), c - r * math.sin(math.radians(90 + 60 * k))) for k in range(6)]
    d.polygon(hexp(S * 0.49), fill=rgba(t)); d.polygon(hexp(S * 0.43), fill=rgba(wbg))
    d.line(hexp(S * 0.36) + [hexp(S * 0.36)[0]], fill=rgba(t), width=int(S * 0.018))
    w = int(S * 0.06)
    d.line((c - S * 0.15, S * 0.52, c, S * 0.26, c + S * 0.15, S * 0.52), fill=rgba(t), width=w, joint="curve")
    f = fit_font(d, "ARCHE", "black", S * 0.5, S * 0.1, 0.1)
    ctext(d, c, S * 0.64, "ARCHE", f, rgba(t), 0.1)


def L_kestrel(im, d, S):              # 날개 V (두 겹 꺾인 선) + 아래 넓은 글자
    r = (196, 34, 40); c = S / 2
    for k, wd in ((0, 0.075), (1, 0.045)):
        y0 = S * 0.18 + k * S * 0.13
        d.line((S * 0.08 + k * S * 0.1, y0, c, y0 + S * 0.36, S * 0.92 - k * S * 0.1, y0), fill=rgba(r), width=int(S * wd), joint="curve")
    f = fit_font(d, "KESTREL", "cond", S * 0.92, S * 0.17, 0.12)
    ctext(d, c, S * 0.85, "KESTREL", f, rgba((28, 28, 30)), 0.12)


def L_tallis(im, d, S):               # 방패 문장: 검은 방패 + 금색 T + 월계 잎 + 위 글자 띠
    k, gold = (24, 24, 26), (200, 170, 90)
    c = S / 2
    pts = [(S * 0.2, S * 0.18), (S * 0.8, S * 0.18), (S * 0.8, S * 0.55)] + \
          [(c + S * 0.3 * math.cos(math.radians(a)), S * 0.55 + S * 0.38 * math.sin(math.radians(a))) for a in range(0, 181, 10)] + [(S * 0.2, S * 0.55)]
    d.polygon(pts, fill=rgba(k))
    inner = [(c + (x - c) * 0.88, S * 0.2 + (y - S * 0.18) * 0.9) for x, y in pts]
    d.line(inner + [inner[0]], fill=rgba(gold), width=int(S * 0.012))
    d.rectangle((c - S * 0.18, S * 0.3, c + S * 0.18, S * 0.38), fill=rgba(gold)); d.rectangle((c - S * 0.045, S * 0.38, c + S * 0.045, S * 0.74), fill=rgba(gold))
    for sgn in (-1, 1):                                                    # 월계 잎
        for j in range(4):
            y = S * 0.48 + j * S * 0.07; x = c + sgn * (S * 0.13 + j * S * 0.01)
            d.ellipse((x - S * 0.035, y - S * 0.018, x + S * 0.035, y + S * 0.018), fill=rgba(gold))
    d.rectangle((S * 0.1, S * 0.04, S * 0.9, S * 0.15), fill=rgba(k))
    f = fit_font(d, "TALLIS", "serif", S * 0.7, S * 0.09, 0.3)
    ctext(d, c, S * 0.095, "TALLIS", f, rgba(gold), 0.3)


def L_ironvale(im, d, S):             # 겹 봉우리 세 줄(꺾인 선) + 굵은 글자
    g, b = (80, 86, 96), (60, 140, 190)
    for k in range(3):
        y = S * 0.18 + k * S * 0.12
        d.line((S * 0.12, y + S * 0.3, S * 0.38, y, S * 0.55, y + S * 0.18, S * 0.7, y + S * 0.06, S * 0.88, y + S * 0.3), fill=rgba(g if k < 2 else b), width=int(S * 0.05), joint="curve")
    f = fit_font(d, "IRONVALE", "black", S * 0.92, S * 0.15, 0.02)
    ctext(d, S / 2, S * 0.82, "IRONVALE", f, rgba(g), 0.02)


def L_redforge(im, d, S):             # 빨간 네모 상자 + 흰 굵은 모노그램 'RF' + 아래 막대
    r = (170, 34, 30)
    d.rectangle((S * 0.08, S * 0.08, S * 0.92, S * 0.92), fill=rgba(r))
    f = font("black", S * 0.5)
    ctext(d, S / 2, S * 0.46, "RF", f, rgba((255, 255, 255)), -0.04)
    d.rectangle((S * 0.2, S * 0.74, S * 0.8, S * 0.8), fill=rgba((255, 255, 255)))


def L_borealis(im, d, S):             # 원 안 오로라 띠 세 줄(초록→청록) + 북극성
    c, r = S / 2, S * 0.46
    d.ellipse((c - r, c - r, c + r, c + r), fill=rgba((16, 26, 54)))
    for k, col in enumerate(((40, 200, 130), (40, 170, 170), (60, 130, 200))):
        pts = [(c - r * 0.85 + i * r * 1.7 / 30, c + S * 0.05 + k * S * 0.1 - math.sin(i / 30 * math.pi * 1.6 + k * 0.6) * S * 0.09) for i in range(31)]
        d.line(pts, fill=rgba(col), width=int(S * 0.05), joint="curve")
    sx, sy = c, c - S * 0.24
    for a in range(0, 360, 90):
        ra = math.radians(a)
        d.polygon([(sx + math.cos(ra) * S * 0.1, sy + math.sin(ra) * S * 0.1), (sx + math.cos(ra + 0.6) * S * 0.025, sy + math.sin(ra + 0.6) * S * 0.025),
                   (sx, sy), (sx + math.cos(ra - 0.6) * S * 0.025, sy + math.sin(ra - 0.6) * S * 0.025)], fill=rgba((240, 250, 255)))


def L_solenne(im, d, S):              # 반쪽 해(굵은 빛살 바퀴) + 소문자 글자
    y, o = (250, 190, 30), (236, 120, 20)
    c, hy = S / 2, S * 0.56
    for a in range(180, 361, 15):
        ra = math.radians(a)
        d.polygon([(c + math.cos(ra - 0.06) * S * 0.24, hy + math.sin(ra - 0.06) * S * 0.24), (c + math.cos(ra) * S * 0.44, hy + math.sin(ra) * S * 0.44),
                   (c + math.cos(ra + 0.06) * S * 0.24, hy + math.sin(ra + 0.06) * S * 0.24)], fill=rgba(y))
    d.pieslice((c - S * 0.2, hy - S * 0.2, c + S * 0.2, hy + S * 0.2), 180, 360, fill=rgba(o))
    f = fit_font(d, "solenne", "bold", S * 0.9, S * 0.22)
    ctext(d, c, S * 0.74, "solenne", f, rgba(o))


def L_goldfield(im, d, S):            # 원형 인장: 둘레 글자 + 가운데 밀 이삭 묶음
    br, gold = (120, 76, 30), (244, 196, 60)
    c = S / 2
    d.ellipse((S * 0.02, S * 0.02, S * 0.98, S * 0.98), fill=rgba(br))
    d.ellipse((S * 0.2, S * 0.2, S * 0.8, S * 0.8), fill=rgba(gold))
    circle_text(im, c, c, S * 0.39, "GOLDFIELD FOODS", font("cond", S * 0.085), rgba(gold), start=-90, span=200)
    f2 = font("cond", S * 0.065); s2 = "EST · 1921"                       # 아래 글자: 왼쪽→오른쪽, 바로 선 글자
    for k, ch in enumerate(s2):
        a = math.radians(90 + 45 - 90 * (k + 0.5) / len(s2))
        g = Image.new("RGBA", (int(f2.size * 1.6), int(f2.size * 1.6)), (0, 0, 0, 0))
        ImageDraw.Draw(g).text((g.width / 2, g.height / 2), ch, font=f2, fill=rgba(gold), anchor="mm")
        g = g.rotate(90 - math.degrees(a), resample=Image.BICUBIC)
        im.alpha_composite(g, (int(c + S * 0.39 * math.cos(a) - g.width / 2), int(c + S * 0.39 * math.sin(a) - g.height / 2)))
    for sgn in (-1, 0, 1):
        x0 = c + sgn * S * 0.07
        d.line((c, S * 0.72, x0, S * 0.32), fill=rgba(br), width=int(S * 0.018))
        for j in range(5):
            y = S * 0.32 + j * S * 0.06; x = x0 + (c - x0) * (j * 0.06 / 0.4)
            for s2 in (-1, 1):
                d.ellipse((x + s2 * S * 0.03 - S * 0.025, y - S * 0.017, x + s2 * S * 0.03 + S * 0.025, y + S * 0.017), fill=rgba(br))


def L_bramble(im, d, S):              # 필기체 소문자 + 열매 송이 점
    p, g = (132, 30, 72), (80, 130, 56)
    f = fit_font(d, "bramble", "serifit", S * 0.9, S * 0.26)
    ctext(d, S / 2, S * 0.58, "bramble", f, rgba(p))
    for cx, cy in ((0.72, 0.22), (0.8, 0.27), (0.74, 0.31)):
        d.ellipse((S * cx - S * 0.045, S * cy - S * 0.045, S * cx + S * 0.045, S * cy + S * 0.045), fill=rgba(p))
    d.ellipse((S * 0.6, S * 0.14, S * 0.72, S * 0.2), fill=rgba(g))
    f2 = fit_font(d, "& CO.", "cond", S * 0.3, S * 0.07, 0.3)
    ctext(d, S / 2, S * 0.8, "& CO.", f2, rgba(g), 0.3)


def L_lumentra(im, d, S):             # 프리즘 삼각형(선) + 무지개 빛줄기
    c = S / 2; cy = S * 0.52
    tri = [(c, cy - S * 0.3), (c + S * 0.28, cy + S * 0.2), (c - S * 0.28, cy + S * 0.2)]
    d.line(tri + [tri[0]], fill=rgba((40, 160, 190)), width=int(S * 0.04), joint="curve")
    d.line((S * 0.04, cy + S * 0.02, c - S * 0.08, cy - S * 0.02), fill=rgba((230, 230, 230)), width=int(S * 0.025))
    for k, col in enumerate(((230, 60, 60), (240, 160, 40), (240, 220, 60), (70, 190, 90), (40, 140, 220), (120, 70, 200))):
        d.line((c + S * 0.08, cy - S * 0.02 + k * S * 0.012, S * 0.96, cy - S * 0.12 + k * S * 0.05), fill=rgba(col), width=int(S * 0.022))


def L_quillon(im, d, S):              # 앱 아이콘: 둥근 남색 사각 + 흰 Q (꼬리 = 칼 날밑)
    n, w = (30, 52, 118), (255, 255, 255)
    d.rounded_rectangle((S * 0.06, S * 0.06, S * 0.94, S * 0.94), radius=int(S * 0.2), fill=rgba(n))
    c = S / 2
    d.ellipse((c - S * 0.24, c - S * 0.26, c + S * 0.24, c + S * 0.22), outline=rgba(w), width=int(S * 0.07))
    d.line((c + S * 0.06, c + S * 0.04, c + S * 0.3, c + S * 0.3), fill=rgba(w), width=int(S * 0.07))
    d.line((c + S * 0.12, c + S * 0.24, c + S * 0.26, c + S * 0.1), fill=rgba((240, 200, 60)), width=int(S * 0.04))


def L_tidewell(im, d, S):             # 파란 가로 상자 속 글자 + 아래 물결 줄
    b, w = (24, 74, 148), (255, 255, 255)
    d.rectangle((S * 0.02, S * 0.3, S * 0.98, S * 0.62), fill=rgba(b))
    f = fit_font(d, "TIDEWELL", "black", S * 0.88, S * 0.19, 0.02)
    ctext(d, S / 2, S * 0.46, "TIDEWELL", f, rgba(w), 0.02)
    for k in range(2):
        pts = [(S * 0.02 + i * S * 0.96 / 40, S * 0.7 + k * S * 0.06 + math.sin(i * 0.6) * S * 0.018) for i in range(41)]
        d.line(pts, fill=rgba(b), width=int(S * 0.03))


def L_crosswind(im, d, S):            # 엇갈린 두 화살 (주황·검정)
    for k, col in ((0, (230, 100, 30)), (1, (36, 36, 40))):
        sgn = 1 if k == 0 else -1
        x0, y0, x1, y1 = S * 0.12, S * (0.75 if k == 0 else 0.25), S * 0.8, S * (0.25 if k == 0 else 0.75)
        d.line((x0, y0, x1, y1), fill=rgba(col), width=int(S * 0.08))
        ang = math.atan2(y1 - y0, x1 - x0)
        tip = (x1 + math.cos(ang) * S * 0.12, y1 + math.sin(ang) * S * 0.12)
        d.polygon([tip, (x1 + math.cos(ang + 2.4) * S * 0.12, y1 + math.sin(ang + 2.4) * S * 0.12), (x1 + math.cos(ang - 2.4) * S * 0.12, y1 + math.sin(ang - 2.4) * S * 0.12)], fill=rgba(col))


def L_velamed(im, d, S):              # 네 잎이 모인 십자 (청록 두 색)
    c = S / 2
    for k, col in enumerate(((30, 140, 150), (90, 190, 180), (30, 140, 150), (90, 190, 180))):
        a = math.radians(k * 90 - 90)
        cx, cy = c + math.cos(a) * S * 0.2, c + math.sin(a) * S * 0.2
        rx, ry = (S * 0.12, S * 0.2) if k % 2 == 0 else (S * 0.2, S * 0.12)
        d.ellipse((cx - rx, cy - ry, cx + rx, cy + ry), fill=rgba(col))
    d.ellipse((c - S * 0.07, c - S * 0.07, c + S * 0.07, c + S * 0.07), fill=rgba((255, 255, 255)))


def L_corinth(im, d, S):              # 코린트식 기둥 머리(선) + 세리프 글자 + 가는 위아래 줄
    g = (96, 100, 108); c = S / 2
    d.line((S * 0.3, S * 0.4, S * 0.7, S * 0.4), fill=rgba(g), width=int(S * 0.02))
    for k in (-1, 0, 1):
        d.ellipse((c + k * S * 0.12 - S * 0.06, S * 0.2, c + k * S * 0.12 + S * 0.06, S * 0.34), outline=rgba((90, 150, 80)), width=int(S * 0.018))
    for k in range(4):
        x = c - S * 0.09 + k * S * 0.06
        d.line((x, S * 0.42, x, S * 0.56), fill=rgba(g), width=int(S * 0.016))
    d.line((S * 0.08, S * 0.62, S * 0.92, S * 0.62), fill=rgba(g), width=int(S * 0.008))
    f = fit_font(d, "CORINTH", "serif", S * 0.84, S * 0.15, 0.12)
    ctext(d, c, S * 0.73, "CORINTH", f, rgba(g), 0.12)
    d.line((S * 0.08, S * 0.84, S * 0.92, S * 0.84), fill=rgba(g), width=int(S * 0.008))


# ------------------------------------------------------------------ 편의점 체인
def L_ziplo(im, d, S):                # 주황 원 + 흰 번개
    o = (236, 110, 30)
    d.ellipse((S * 0.04, S * 0.04, S * 0.96, S * 0.96), fill=rgba(o))
    d.polygon([(S * 0.58, S * 0.14), (S * 0.3, S * 0.54), (S * 0.48, S * 0.54), (S * 0.4, S * 0.86), (S * 0.72, S * 0.42), (S * 0.53, S * 0.42)], fill=rgba((255, 255, 255)))


def L_minutebox(im, d, S):            # 빨간 상자 + 흰 시계 바늘
    r = (196, 36, 40); w = (255, 255, 255); c = S / 2
    d.rectangle((S * 0.1, S * 0.1, S * 0.9, S * 0.9), fill=rgba(r))
    d.ellipse((c - S * 0.28, c - S * 0.28, c + S * 0.28, c + S * 0.28), outline=rgba(w), width=int(S * 0.05))
    d.line((c, c, c, c - S * 0.18), fill=rgba(w), width=int(S * 0.05)); d.line((c, c, c + S * 0.14, c + S * 0.06), fill=rgba(w), width=int(S * 0.05))


def L_lumo(im, d, S):                 # 초록 육각 + 노란 등불
    g = (50, 120, 70); c = S / 2
    d.polygon([(c + S * 0.47 * math.cos(math.radians(a)), c + S * 0.47 * math.sin(math.radians(a))) for a in range(0, 360, 60)], fill=rgba(g))
    d.rounded_rectangle((c - S * 0.12, c - S * 0.18, c + S * 0.12, c + S * 0.18), radius=int(S * 0.04), fill=rgba((255, 230, 140)))
    d.rectangle((c - S * 0.16, c - S * 0.24, c + S * 0.16, c - S * 0.18), fill=rgba((255, 255, 255)))
    d.rectangle((c - S * 0.16, c + S * 0.18, c + S * 0.16, c + S * 0.24), fill=rgba((255, 255, 255)))
    d.arc((c - S * 0.07, c - S * 0.36, c + S * 0.07, c - S * 0.2), 180, 360, fill=rgba((255, 255, 255)), width=int(S * 0.025))


def L_cubiq(im, d, S):                # 입체 큐브 (세 면 세 색)
    c = S / 2; a = S * 0.36
    top = [(c, c - a), (c + a * 0.866, c - a / 2), (c, c), (c - a * 0.866, c - a / 2)]
    left = [(c - a * 0.866, c - a / 2), (c, c), (c, c + a), (c - a * 0.866, c + a / 2)]
    right = [(c + a * 0.866, c - a / 2), (c, c), (c, c + a), (c + a * 0.866, c + a / 2)]
    d.polygon(top, fill=rgba((90, 200, 230))); d.polygon(left, fill=rgba((30, 70, 160))); d.polygon(right, fill=rgba((20, 46, 110)))


# ------------------------------------------------------------------ 공공 시설 (v4 3단계)
def L_police(im, d, S):               # 경찰: 남색 방패 + 금색 여섯 꼭짓점 별 + 위 띠 글자
    n, g = (24, 40, 92), (220, 186, 80); c = S / 2
    pts = [(S * 0.14, S * 0.16), (c, S * 0.06), (S * 0.86, S * 0.16), (S * 0.86, S * 0.52)] + \
          [(c + S * 0.36 * math.cos(math.radians(a)), S * 0.52 + S * 0.42 * math.sin(math.radians(a))) for a in range(0, 181, 10)] + [(S * 0.14, S * 0.52)]
    d.polygon(pts, fill=rgba(n))
    d.line(pts + [pts[0]], fill=rgba(g), width=int(S * 0.025))
    cy = S * 0.55; R1, R2 = S * 0.24, S * 0.12
    star = [(c + (R1 if k % 2 == 0 else R2) * math.cos(math.radians(-90 + 30 * k)), cy + (R1 if k % 2 == 0 else R2) * math.sin(math.radians(-90 + 30 * k))) for k in range(12)]
    d.polygon(star, fill=rgba(g))
    for k in range(0, 12, 2): d.ellipse((star[k][0] - S * 0.025, star[k][1] - S * 0.025, star[k][0] + S * 0.025, star[k][1] + S * 0.025), fill=rgba(g))
    d.ellipse((c - S * 0.06, cy - S * 0.06, c + S * 0.06, cy + S * 0.06), fill=rgba(n))
    f = fit_font(d, "POLICE", "black", S * 0.5, S * 0.1, 0.12)
    ctext(d, c, S * 0.22, "POLICE", f, rgba(g), 0.12)


def L_fire(im, d, S):                 # 소방: 끝이 벌어진 빨간 십자 + 가운데 불꽃 원 + 엇갈린 사다리
    r, y = (190, 30, 30), (250, 200, 60); c = S / 2
    for a in range(0, 360, 90):
        ra = math.radians(a)
        def P(t, w): return (c + math.cos(ra) * t * S - math.sin(ra) * w * S, c + math.sin(ra) * t * S + math.cos(ra) * w * S)
        d.polygon([P(0.1, -0.08), P(0.46, -0.2), P(0.4, 0), P(0.46, 0.2), P(0.1, 0.08)], fill=rgba(r))
    for sgn in (-1, 1):                                                       # 사다리
        d.line((c - S * 0.3, c + sgn * S * 0.3, c + S * 0.3, c - sgn * S * 0.3), fill=rgba((240, 240, 240)), width=int(S * 0.03))
    d.ellipse((c - S * 0.17, c - S * 0.17, c + S * 0.17, c + S * 0.17), fill=rgba((255, 255, 255)))
    d.polygon([(c, c - S * 0.12), (c + S * 0.08, c + S * 0.04), (c + S * 0.04, c + S * 0.1), (c - S * 0.04, c + S * 0.1), (c - S * 0.08, c + S * 0.04)], fill=rgba(r))
    d.polygon([(c, c - S * 0.02), (c + S * 0.035, c + S * 0.07), (c - S * 0.035, c + S * 0.07)], fill=rgba(y))


def L_hospital(im, d, S):             # 병원: 파란 둥근 사각 + 흰 H + 오른쪽 위 작은 빨간 십자
    b = (30, 90, 170); w = (255, 255, 255); c = S / 2
    d.rounded_rectangle((S * 0.06, S * 0.06, S * 0.94, S * 0.94), radius=int(S * 0.16), fill=rgba(b))
    d.rectangle((c - S * 0.24, S * 0.24, c - S * 0.12, S * 0.76), fill=rgba(w)); d.rectangle((c + S * 0.12, S * 0.24, c + S * 0.24, S * 0.76), fill=rgba(w))
    d.rectangle((c - S * 0.12, c - S * 0.055, c + S * 0.12, c + S * 0.055), fill=rgba(w))
    d.rectangle((S * 0.72, S * 0.12, S * 0.78, S * 0.3), fill=rgba((220, 40, 40))); d.rectangle((S * 0.66, S * 0.18, S * 0.84, S * 0.24), fill=rgba((220, 40, 40)))


def L_school(im, d, S):               # 학교: 초록 방패 문장 + 펼친 책 + 횃불 + 아래 띠
    g, w, y = (34, 100, 60), (250, 248, 240), (240, 190, 60); c = S / 2
    pts = [(S * 0.12, S * 0.1), (S * 0.88, S * 0.1), (S * 0.88, S * 0.5)] + [(c + S * 0.38 * math.cos(math.radians(a)), S * 0.5 + S * 0.42 * math.sin(math.radians(a))) for a in range(0, 181, 10)] + [(S * 0.12, S * 0.5)]
    d.polygon(pts, fill=rgba(g))
    d.polygon([(c, S * 0.6), (S * 0.26, S * 0.52), (S * 0.26, S * 0.72), (c, S * 0.8)], fill=rgba(w)); d.polygon([(c, S * 0.6), (S * 0.74, S * 0.52), (S * 0.74, S * 0.72), (c, S * 0.8)], fill=rgba(w))
    d.line((c, S * 0.6, c, S * 0.8), fill=rgba(g), width=int(S * 0.012))
    d.rectangle((c - S * 0.02, S * 0.28, c + S * 0.02, S * 0.52), fill=rgba(y))
    d.polygon([(c, S * 0.14), (c + S * 0.06, S * 0.26), (c, S * 0.3), (c - S * 0.06, S * 0.26)], fill=rgba((240, 110, 40)))


DRAW = [L_halcyon, L_northriver, L_corvane, L_pellmark, L_orison, L_meridian, L_arche, L_kestrel, L_tallis, L_ironvale, L_redforge,
        L_borealis, L_solenne, L_goldfield, L_bramble, L_lumentra, L_quillon, L_tidewell, L_crosswind, L_velamed, L_corinth,
        L_ziplo, L_minutebox, L_lumo, L_cubiq, L_police, L_fire, L_hospital, L_school]


def draw(i, S):
    B = S * 3
    im = Image.new("RGBA", (B, B), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    DRAW[i](im, d, B)
    out = im.resize((S, S), Image.LANCZOS)
    a = out.split()[3].point(lambda p: 255 if p >= 110 else 0)        # 잘라내기(cutout)용 알파
    out.putalpha(a)
    return out

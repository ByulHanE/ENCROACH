"""보급 낙하산(코드로 그리는 흰 둥근 낙하산) + 화면 화살표 미리보기 — SupplyClient.chute() 와 같은 수식 (12/9 · 63)"""
import math, sys
from PIL import Image, ImageDraw, ImageFont
GORES, SEG, RINGS = 12, 24, 8
R, SKIRT, DOME, CONF = 2.3, 4.0, 1.5, 1.9
def chute(torn, t=0):
    br = 1 + math.sin(t / 9) * 0.025; sh = 0.62 if torn else 1
    g = []
    for i in range(RINGS + 2):
        u = -0.12 if i == 0 else (i - 1) / RINGS * 0.93
        rr = 0.92 if i == 0 else math.sqrt(max(0, 1 - u * u))
        y = SKIRT + (-0.16 if i == 0 else DOME * math.sin(u * math.pi / 2))
        g.append([(math.cos(j * 2 * math.pi / SEG) * R * rr * (1.045 if j % 2 else 0.975) * br * sh, y * (0.85 if torn else 1),
                   math.sin(j * 2 * math.pi / SEG) * R * rr * (1.045 if j % 2 else 0.975) * br * sh) for j in range(SEG)])
    quads = []
    for i in range(RINGS + 1):
        for j in range(SEG):
            gore = j // 2
            if torn and gore in (2, 7, 8) and i > 1: continue
            c = (0xF4, 0xF4, 0xEE) if gore % 2 == 0 else (0xE6, 0xE6, 0xDE)
            if i == 0: c = (0xD8, 0xD8, 0xD0)
            s = 0.82 + 0.18 * i / RINGS
            quads.append(([g[i][j], g[i][(j + 1) % SEG], g[i + 1][(j + 1) % SEG], g[i + 1][j]], tuple(int(v * s) for v in c)))
    lines = [(g[1][j], (0, CONF, 0), (0xB8, 0xB4, 0xA8)) for j in range(0, SEG, 2) if not (torn and j // 2 in (2, 8))]
    lines += [((0, CONF, 0), (-.42 if k % 2 == 0 else .42, .78, -.38 if k < 2 else .38), (0x6A, 0x64, 0x58)) for k in range(4)]
    return quads, lines
def view(p, yaw, pitch):
    x, y, z = p; ca, sa = math.cos(yaw), math.sin(yaw)
    x, z = x * ca - z * sa, x * sa + z * ca
    cp, sp = math.cos(pitch), math.sin(pitch)
    y, z = y * cp - z * sp, y * sp + z * cp
    return x, y, z
def norm(q):
    a, b, _, d = q
    u = [b[i] - a[i] for i in range(3)]; v = [d[i] - a[i] for i in range(3)]
    n = (u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]); l = math.sqrt(sum(c * c for c in n)) or 1
    return [c / l for c in n]
def draw(crate_img, torn, yaw=0.6, pitch=0.28, W=620, H=720, S=92):
    im = Image.new("RGB", (W, H), (126, 168, 214)); dr = ImageDraw.Draw(im)
    for yy in range(H): dr.line([(0, yy), (W, yy)], fill=(int(120 + yy * 0.08), int(160 + yy * 0.06), int(212 - yy * 0.02)))
    quads, lines = chute(torn)
    ox, oy = W / 2, H * 0.80
    P = lambda p: (ox + p[0] * S, oy - p[1] * S)
    L = [0.35, 0.85, -0.4]; l = math.sqrt(sum(c * c for c in L)); L = [c / l for c in L]
    items = []
    for q, c in quads:
        vq = [view(p, yaw, pitch) for p in q]
        n = norm(vq); lit = 0.55 + 0.45 * abs(sum(n[i] * L[i] for i in range(3)))
        items.append((sum(p[2] for p in vq) / 4, "q", [P(p) for p in vq], tuple(min(255, int(v * lit)) for v in c)))
    for a, b, c in lines:
        va, vb = view(a, yaw, pitch), view(b, yaw, pitch)
        items.append(((va[2] + vb[2]) / 2 - 0.01, "l", [P(va), P(vb)], c))
    # 상자 (모델 렌더 이미지 붙임)
    cw = int(S * 1.25); ci = crate_img.resize((cw, int(cw * crate_img.height / crate_img.width)), Image.LANCZOS)
    cz = 0
    items.sort(key=lambda x: -x[0])
    pasted = False
    for z, k, pts, c in items:
        if not pasted and z < cz:
            im.paste(ci, (int(ox - cw / 2), int(oy - cw * 0.85)), ci); pasted = True
        if k == "q": dr.polygon(pts, fill=c, outline=tuple(max(0, v - 18) for v in c))
        else: dr.line(pts, fill=c, width=2)
    if not pasted: im.paste(ci, (int(ox - cw / 2), int(oy - cw * 0.85)), ci)
    return im
def font(sz):
    for f in ("/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf", "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", "/usr/share/fonts/truetype/noto/NotoSansCJK-Bold.ttc"):
        try: return ImageFont.truetype(f, sz)
        except Exception: pass
    return ImageFont.load_default()
def hud(text, col, rel, W=620, H=150):
    sc = 3
    im = Image.new("RGB", (W, H), (70, 92, 60)); dr = ImageDraw.Draw(im)
    for yy in range(H): dr.line([(0, yy), (W, yy)], fill=(int(96 - yy * .1), int(124 - yy * .1), int(170 - yy * .3)))
    cx, cy = W // 2, 30 * sc // 2 + 20
    bx = 92 * sc // 2 + 40
    ov = Image.new("RGBA", (W, H)); od = ImageDraw.Draw(ov)
    od.rectangle([cx - bx, cy - 18 * 2, cx + bx, cy + 26 * 2], fill=(16, 18, 20, 150))
    od.rectangle([cx - bx, cy - 36, cx + bx, cy - 34], fill=col + (255,))
    im.paste(ov, (0, 0), ov); dr = ImageDraw.Draw(im)
    a = math.radians(rel)
    def rot(x, y): return (cx + (x * math.cos(a) - y * math.sin(a)) * 2, cy - 8 + (x * math.sin(a) + y * math.cos(a)) * 2)
    dr.polygon([rot(0, -10), rot(7, -3), rot(-7, -3)], fill=col); dr.polygon([rot(-2, -3), rot(3, -3), rot(3, 8), rot(-2, 8)], fill=col)
    f = font(22); w = dr.textlength(text, font=f)
    dr.text((cx - w / 2, cy + 18), text, font=f, fill=(255, 255, 255))
    return im
if __name__ == "__main__":
    crates, out = sys.argv[1], sys.argv[2]
    sheet = Image.open(crates).convert("RGBA")
    # 상자 그림 하나 잘라 쓰기 (모델 시트 왼쪽 위 칸)
    def cut(x0):                                                   # 모델 시트 위 줄 칸에서 상자만 잘라 배경 빼기
        c = sheet.crop((x0 + 55, 100, x0 + 235, 295)).copy(); bg = sheet.getpixel((x0 + 20, 70)); px = c.load()
        for yy in range(c.height):
            for xx in range(c.width):
                if all(abs(px[xx, yy][i] - bg[i]) < 12 for i in range(3)): px[xx, yy] = (0, 0, 0, 0)
        return c
    a, b = draw(cut(610), False), draw(cut(310), True, yaw=1.1)
    TC = [(0x55, 0xC0, 0x60), (0xE8, 0xE6, 0xDC), (0x8A, 0x9A, 0x5A), (0xE0, 0x40, 0x40)]   # SupplyEvents.TIER_COLOR 와 같게
    h1 = hud("의료 보급 투하까지 4:12 · 156m", TC[1], -35); h2 = hud("군용 보급 · 38m · 17분 뒤 사라짐", TC[2], 80)
    W = a.width * 2 + 30; H = a.height + h1.height + 120
    S = Image.new("RGB", (W, H), (24, 26, 30)); d = ImageDraw.Draw(S); f = font(26)
    d.text((14, 10), "낙하 중 (정상) — 흰 둥근 낙하산 12조각", font=f, fill=(240, 240, 240)); d.text((a.width + 44, 10), "총 맞아 찢어짐 — 조각 빠짐 · 빨리 떨어짐", font=f, fill=(240, 240, 240))
    S.paste(a, (10, 50)); S.paste(b, (a.width + 20, 50))
    y = a.height + 64; d.text((14, y), "화면 위쪽 보급 화살표 (보급 상자 방향으로 돎)", font=f, fill=(240, 240, 240))
    S.paste(h1, (10, y + 40)); S.paste(h2, (a.width + 20, y + 40))
    S.save(out); print(out, S.size)

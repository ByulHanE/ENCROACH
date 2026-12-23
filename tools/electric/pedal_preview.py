"""페달 자전거 동작 미리보기 (12/10 · 69) — 옆에서 본 그림 4장 (크랭크 0 · 90 · 180 · 270도).
자전거 = 블록 모델 JSON 의 상자(옆면), 크랭크 · 페달 = ElecClient.pedals 와 같은 수치, 사람 = client.PedalAnim 과 같은 IK 수식."""
import json, math, sys
from PIL import Image, ImageDraw, ImageFont
R = '/home/claude/encroach/src/main/resources/assets/encroach'
SEAT_Y, SEAT_Z, CY, CZ, CR, GY, GZ, SC = 13.2, 10.8, 5.0, 7.0, 2.6, 17.0, 2.7, 0.9375
LEAN = math.radians(22)
def ik(down, fwd, a, b):
    d = min(max(math.hypot(down, fwd), abs(a - b) + .01), a + b - .01)
    phi = math.atan2(fwd, down)
    al = math.acos(max(-1, min(1, (a * a + d * d - b * b) / (2 * a * d))))
    ga = math.acos(max(-1, min(1, (a * a + b * b - d * d) / (2 * a * b))))
    return phi, al, math.pi - ga
def font(sz):
    for f in ('/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf', '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'):
        try: return ImageFont.truetype(f, sz)
        except Exception: pass
    return ImageFont.load_default()
M = json.load(open(f'{R}/models/block/electric/pedal_generator.json'))
S = 17; W, H = 24 * S, 40 * S
def P(z, y): return (60 + (16 - z) * S, H - 40 - y * S)          # 앞(z 작음)이 오른쪽
def seg(d, a, b, w, col):                                            # 굵은 막대 (블록 px)
    (z0, y0), (z1, y1) = a, b
    dz, dy = z1 - z0, y1 - y0; L = math.hypot(dz, dy) or 1; nz, ny = -dy / L * w / 2, dz / L * w / 2
    d.polygon([P(z0 + nz, y0 + ny), P(z1 + nz, y1 + ny), P(z1 - nz, y1 - ny), P(z0 - nz, y0 - ny)], fill=col, outline=(20, 20, 24))
def frame(crank):
    im = Image.new('RGB', (W + 120, H), (58, 74, 60)); d = ImageDraw.Draw(im)
    d.line([P(16, 0), P(-2, 0)], fill=(40, 46, 40), width=3)
    for e in sorted(M['elements'], key=lambda e: -e['from'][0]):      # 옆(동쪽)에서 본 상자
        (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
        c = 92 + int(60 * (x1 / 16))
        d.rectangle([P(z1, y1), P(z0, y0)], fill=(c - 30, c - 24, c - 10), outline=(30, 32, 36))
    th = -crank
    for side, sh in ((1, 0), (-1, math.pi)):                          # 먼 쪽(왼발) 먼저
        t = th + sh
        pz, py = CZ - CR * math.cos(t), CY + CR * math.sin(t)
        if side < 0: seg(d, (CZ, CY), (pz, py), 0.8, (150, 156, 162)); d.rectangle([P(pz + 1.3, py + .35), P(pz - 1.3, py - .35)], fill=(30, 30, 34))
    def limbs(far):
        col = (70, 110, 170) if not far else (52, 82, 130)
        skin = (214, 168, 132) if not far else (170, 130, 100)
        # 다리
        t = th + (math.pi if far else 0)
        py = CY + CR * math.sin(t) + .5; pz = CZ - CR * math.cos(t)
        phi, al, kb = ik((SEAT_Y - py) / SC, (SEAT_Z - pz) / SC, 6, 6)
        a1 = phi + al; knee = (SEAT_Z - 6 * SC * math.sin(a1), SEAT_Y - 6 * SC * math.cos(a1))
        a2 = a1 - kb; foot = (knee[0] - 6 * SC * math.sin(a2), knee[1] - 6 * SC * math.cos(a2))
        seg(d, (SEAT_Z, SEAT_Y), knee, 4 * SC, col); seg(d, knee, foot, 4 * SC, (60, 60, 70) if not far else (46, 46, 54))
        return t
    limbs(True)
    # 몸통 · 머리
    tz, ty = SEAT_Z, SEAT_Y + 1 * SC
    top = (tz - 11 * SC * math.sin(LEAN), ty + 11 * SC * math.cos(LEAN))
    seg(d, (SEAT_Z, SEAT_Y - 0.2), top, 4 * SC, (90, 140, 200))
    hc = (top[0] - 4 * SC * math.sin(LEAN * 0.2), top[1] + 4 * SC)
    d.rectangle([P(hc[0] + 4 * SC, hc[1] + 4 * SC), P(hc[0] - 4 * SC, hc[1] - 4 * SC)], fill=(214, 168, 132), outline=(30, 20, 16))
    d.rectangle([P(hc[0] - 2.2 * SC, hc[1] + 1.2 * SC), P(hc[0] - 4 * SC, hc[1] + 0.2 * SC)], fill=(40, 40, 60))
    # 팔
    shU = 1 + 9 * math.cos(LEAN); shF = 9 * math.sin(LEAN)
    sh = (SEAT_Z - shF * SC, SEAT_Y + shU * SC)
    phi, al, eb = ik(shU - (GY - SEAT_Y) / SC, (SEAT_Z - GZ) / SC - shF, 4, 4.5)
    u = phi - al; el = (sh[0] - 4 * SC * math.sin(u), sh[1] - 4 * SC * math.cos(u))
    f = u + eb; hand = (el[0] - 4.5 * SC * math.sin(f), el[1] - 4.5 * SC * math.cos(f))
    limbs(False)
    seg(d, sh, el, 4 * SC, (90, 140, 200)); seg(d, el, hand, 4 * SC, (214, 168, 132))
    t = th; pz, py = CZ - CR * math.cos(t), CY + CR * math.sin(t)
    seg(d, (CZ, CY), (pz, py), 0.8, (190, 196, 202)); d.rectangle([P(pz + 1.3, py + .35), P(pz - 1.3, py - .35)], fill=(30, 30, 34))
    d.ellipse([P(GZ + .9, GY + .9), P(GZ - .9, GY - .9)], outline=(255, 230, 80), width=2)
    d.text((10, 8), f'크랭크 {int(math.degrees(crank)) % 360}°', font=font(26), fill=(255, 255, 255))
    return im
if __name__ == '__main__':
    fr = [frame(math.radians(a)) for a in (0, 90, 180, 270)]
    out = Image.new('RGB', (fr[0].width * 4 + 50, fr[0].height + 70), (24, 26, 30)); d = ImageDraw.Draw(out)
    d.text((14, 12), '페달 자전거 — 옆에서 본 동작 (오른쪽 = 앞 · 손잡이, 진한 다리 = 오른발, 노란 원 = 손잡이)', font=font(28), fill=(240, 240, 240))
    for i, f in enumerate(fr): out.paste(f, (10 + i * (f.width + 10), 60))
    out.save(sys.argv[1]); print(sys.argv[1], out.size)

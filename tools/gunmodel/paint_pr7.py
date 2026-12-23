"""철관 저격총 PR-7 4차 (갱단 개조 군용 저격총) 텍스처 — 위치 지도(텍스처 픽셀 → 모델 위치)로 그림.
호두나무(나이테 · 물관 · 옹이 · 기름 윤기 · 마름모 체커링) · 청색 처리 강철(선반 자국) · 연마 노리쇠 · 무광 조준경 · 어두운 회색 고리 ·
가죽(박음질) · 놋쇠 · 고무(줄 홈) · 렌즈. 탄피 구멍 · 소염기 구멍 · 'PR-7' 새김 · 바퀴 도장도 여기서 그림."""
import sys, pickle, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from matplotlib.path import Path
sys.path.insert(0, __file__.rsplit('/', 1)[0])
sys.path.insert(0, __file__.rsplit('/', 2)[0] + '/gundocs')
from paint_pk9v2 import vnoise, fbm, mix, C
import pr7v4_design as DZ

S, Z0, Y0, YB = 0.47, 27.8, 10.75, 13.0
AX, SY = DZ.AX, DZ.SY

def paint(maps):
    TH, TW = maps['MAT'].shape
    P = maps['P']; N = maps['N']; MAT = maps['MAT']; PART = maps['PART']; AB = maps['AB']; FW = maps['FW']
    mats = maps['mats']; parts = maps['parts']
    valid = ~np.isnan(P[..., 0])
    Pc = np.zeros_like(P); Pc[valid] = P[valid]
    X = (Z0 - Pc[..., 2]) / S; Y = YB + (Pc[..., 1] - Y0) / S; Zl = Pc[..., 0] / S
    cm = np.stack([X, Y, Zl], -1)
    img = np.zeros((TH, TW, 3)); alpha = np.zeros((TH, TW))
    def M(name): return MAT == mats.index(name) if name in mats else np.zeros_like(MAT, bool)
    def PT(*names):
        m = np.zeros_like(MAT, bool)
        for n in names:
            if n in parts: m |= PART == parts.index(n)
        return m
    n1 = fbm(cm, 0.9); n3 = fbm(cm, 8.0)
    up = N[..., 1]
    a, b = AB[..., 0], AB[..., 1]; fw, fh = FW[..., 0], FW[..., 1]
    edge = np.minimum(np.minimum(a, 1 - a) * np.maximum(fw, 1e-3), np.minimum(b, 1 - b) * np.maximum(fh, 1e-3)) / S
    th_bar = np.degrees(np.arctan2(Y - AX, -Zl))          # 총열 축 둘레 각 (0 = 오른쪽)
    th_sc = np.degrees(np.arctan2(Y - SY, -Zl))

    def put(mask, col): img[mask] = col[mask] if np.ndim(col) == 3 else col; alpha[mask] = 255

    # ---------------- 호두나무
    wd = M('wood')
    fore = X > 52.0
    cX = np.where(fore, 10.9, np.interp(X, [0, 10, 20, 28, 33, 37, 46], [8.1, 8.7, 9.4, 10.1, 10.8, 11.2, 11.0]))
    cX = np.where(PT('handguard'), AX + 0.8, cX)
    v = Y - cX
    warp = (fbm(cm * np.array([0.06, 0.25, 0.25]), 1.0, 3) - 0.5) * 3.6 + (fbm(cm * np.array([0.2, 0.8, 0.8]), 1.0, 2) - 0.5) * 0.7
    kx, ky = 13.0, 7.7
    kd2 = ((X - kx) / 1.5) ** 2 + ((Y - ky) / 0.62) ** 2
    rr = np.sqrt((v + 7.0) ** 2 + (Zl * 1.25) ** 2) + warp + 0.7 * np.exp(-kd2 * 0.7) * (Zl < 0)
    ph = (rr * 1.4) % 1.0
    late = np.exp(-((ph - 0.12) / 0.07) ** 2) + 0.35 * np.exp(-((ph - 0.55) / 0.18) ** 2)
    wc = mix(C(*DZ.COLORS['wood_early'])[None, None], C(*DZ.COLORS['wood_late'])[None, None], np.clip(late, 0, 1) * 0.8)
    wc = wc * (0.86 + 0.26 * fbm(cm * np.array([0.05, 0.35, 0.35]) + 3.0, 1.0, 3)[..., None])
    wc = wc * (0.93 + 0.12 * vnoise(cm * np.array([0.35, 9, 9]), 1.0)[..., None])
    pore = vnoise(cm * np.array([1.6, 16, 16]) + 7.0, 1.0) > 0.86
    wc = np.where(pore[..., None], wc * 0.78, wc)
    knot = (kd2 < 0.3) & (Zl < 0)
    wc = np.where(knot[..., None], mix(C(66, 38, 20)[None, None], C(96, 58, 28)[None, None], np.clip(kd2 / 0.3, 0, 1)), wc)
    # 주황 바퀴 칠 (녹슨 바퀴 표시, 지어낸 모양 · 살짝 벗겨짐) — 개머리 오른쪽
    wx, wy, wr = DZ.PAINT_WHEEL
    rw = np.hypot(X - wx, Y - wy); aw = np.arctan2(Y - wy, X - wx)
    spoke = np.min(np.stack([np.abs(((aw - k * math.pi / 3) + math.pi) % (2 * math.pi) - math.pi) for k in range(6)]), 0) * rw < 0.1
    wheel = ((rw < wr) & (rw > wr * 0.72)) | (rw < wr * 0.22) | (spoke & (rw < wr * 0.75))
    wheel &= PT('stock') & (Zl < -0.3) & (fbm(cm * 3.0 + 5, 1.0, 2) > 0.32)
    wc = np.where(wheel[..., None], C(*DZ.COLORS['orange'])[None, None] * (0.85 + 0.2 * n3[..., None]), wc)
    tx, ty = DZ.TALLY                                       # 긁어 새긴 사살 표시 5줄 (4줄 + 사선)
    tal = np.zeros_like(wd)
    for k in range(4):
        tal |= (np.abs(X - (tx + k * 0.45 + (Y - ty) * 0.07)) < 0.055) & (np.abs(Y - ty) < 0.7)
    tal |= (np.abs((Y - ty) - (X - tx - 0.65) * 0.42) < 0.06) & (X > tx - 0.3) & (X < tx + 1.7)
    tal &= PT('stock') & (Zl < -0.3)
    wc = np.where(tal[..., None], C(196, 160, 118)[None, None], wc)
    sheen = np.clip(up, 0, 1) * 0.1 + np.clip(0.6 - np.abs(N[..., 0]), 0, 1) * 0.03
    wc = wc * (1.0 + sheen[..., None])
    put(wd, wc)
    # ---------------- 고무 (어깨판 · 눈 대는 고무)
    rb = M('rubber')
    rc = C(*DZ.COLORS['rubber'])[None, None] * (0.9 + 0.2 * n3[..., None])
    rib = PT('pad') & (np.sin(Y * 9.0) > 0.55) & (np.abs(N[..., 1]) < 0.5)
    rib |= PT('eyecup') & (np.sin(X * 14.0) > 0.4)
    rc = np.where(rib[..., None], rc * 1.6, rc)
    put(rb, rc)
    # ---------------- 청색 처리 강철 (리시버 · 총열 · 소염기 · 방아쇠울 · 바닥 쇠)
    st = M('steel')
    base = C(*DZ.COLORS['steel'])[None, None] * (0.94 + 0.1 * n1[..., None])
    lathe = PT('barrel', 'barrel_root', 'receiver', 'brake', 'band', 'nosecap')
    base = np.where(lathe[..., None], base * (1 + 0.04 * np.sin(X * 70.0))[..., None], base)
    base = base * (0.9 + 0.22 * np.clip(up, 0, 1))[..., None]
    hi = np.clip(up, 0, 1) ** 6 * 0.35
    base = base + (C(*DZ.COLORS['steel_hi'])[None, None] - base) * hi[..., None]
    wear = (edge < 0.06) & (n3 > 0.6) & ~lathe
    base = np.where(wear[..., None], base * 1.5, base)
    # 탄피 구멍 (오른쪽) + 안에 보이는 노리쇠
    x0, x1, y0, y1 = DZ.EJECT_PORT
    port = PT('receiver') & (Zl < -0.2) & (X > x0) & (X < x1) & (Y > y0) & (Y < y1)
    cr = np.clip(np.minimum(X - x0, x1 - X) / 0.35, 0, 1)
    port &= (np.minimum(Y - y0, y1 - Y) > 0.35 * (1 - np.sqrt(np.clip(1 - (1 - cr) ** 2, 0, 1))))
    inner = port & (Y > y0 + 0.15) & (Y < y1 - 0.25) & (X > x0 + 0.2) & (X < x1 - 0.2)
    base = np.where(port[..., None], C(16, 16, 18)[None, None], base)
    base = np.where(inner[..., None], C(*DZ.COLORS['bolt'])[None, None] * (0.8 + 0.4 * np.clip((Y - y0) / (y1 - y0), 0, 1))[..., None], base)
    # 소염기 옆 긴 구멍 (양옆 3개 · 위 3개) + 탄창 바닥 용접 줄
    br = PT('brake')
    hole = np.zeros_like(br)
    for pxc in DZ.BRAKE_SLOTS:
        for tc, hh in ((0.0, 0.32), (180.0, 0.32), (90.0, 0.2)):
            dth = (th_bar - tc + 180) % 360 - 180; arcl = dth * 1.45 * math.pi / 180
            dx = np.clip(np.abs(X - pxc) - 0.4, 0, None)
            hole |= (dx ** 2 + arcl ** 2) < hh ** 2
    base = np.where((br & hole)[..., None], C(14, 14, 16)[None, None], base)
    mw = PT('magbox') & (np.abs(Y - 8.45) < 0.09) & (X > 41.4) & (X < 49.6)
    base = np.where(mw[..., None], C(*DZ.COLORS['weld'])[None, None] * (0.8 + 0.4 * vnoise(cm, 9.0)[..., None]), base)
    # 새김: 리시버 왼쪽 'PR-7' + 바퀴 도장 (지어낸 모양)
    eng = np.zeros((220, 1000), np.uint8); im = Image.fromarray(eng); d = ImageDraw.Draw(im)
    f = ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc', 120)
    d.text((290, 30), 'PR-7', font=f, fill=255)
    cx_, cy_ = 120, 110
    d.ellipse([cx_ - 80, cy_ - 80, cx_ + 80, cy_ + 80], outline=255, width=16); d.ellipse([cx_ - 22, cy_ - 22, cx_ + 22, cy_ + 22], outline=255, width=12)
    for k in range(6):
        a_ = k * math.pi / 3; d.line([(cx_ + 22 * math.cos(a_), cy_ + 22 * math.sin(a_)), (cx_ + 76 * math.cos(a_), cy_ + 76 * math.sin(a_))], fill=255, width=12)
    eng = np.asarray(im) > 128
    # 새김 판 위치: X 51.4(그림 왼쪽 = 앞) ~ 38.4, Y AX-1.1 ~ AX+1.1 (왼쪽 면 = Zl > 0, 왼쪽에서 보면 총구가 왼쪽)
    ex = ((51.4 - X) / 13.0 * 1000).astype(int); ey = ((AX + 1.1 - Y) / 2.2 * 220).astype(int)
    inb = PT('receiver') & (Zl > 0.4) & (ex >= 0) & (ex < 1000) & (ey >= 0) & (ey < 220)
    em = np.zeros_like(inb); em[inb] = eng[ey[inb], ex[inb]]
    base = np.where(em[..., None], C(150, 156, 164)[None, None], base)
    split = PT('ring') & (np.abs(Y - (SY + 1.1)) < 0.04)
    base = np.where(split[..., None], C(14, 14, 16)[None, None], base)
    put(st, base)
    # ---------------- 연마한 노리쇠 · 나사
    bo = M('bolt')
    bc = C(*DZ.COLORS['bolt'])[None, None] * (0.75 + 0.35 * np.clip(up * 0.5 + 0.5, 0, 1))[..., None]
    bc = bc * (1 + 0.03 * np.sin(X * 90.0))[..., None]
    bc = np.where((PT('knob') & (up > 0.3))[..., None], bc * 1.25, bc)
    put(bo, np.clip(bc, 0, 255))
    # ---------------- 조준경 (무광 검정) · 고리 · 덮개 · 손잡이 (어두운 회색)
    sc = M('scope')
    scc = C(*DZ.COLORS['scope'])[None, None] * (0.92 + 0.16 * n3[..., None]) * (0.9 + 0.25 * np.clip(up, 0, 1))[..., None]
    capk = PT('turret_cap') & (np.abs(N[..., 1]) < 0.6) & (np.sin(X * 22 + Zl * 22) > 0.2)
    scc = np.where(capk[..., None], scc * 1.2, scc)
    put(sc, scc)
    sd = M('scope_dark')
    put(sd, C(*DZ.COLORS['scope_dark'])[None, None] * (0.92 + 0.16 * n3[..., None]) * (0.9 + 0.25 * np.clip(up, 0, 1))[..., None])
    an = M('anod')
    ac = C(*DZ.COLORS['anod'])[None, None] * (0.92 + 0.14 * n3[..., None]) * (0.9 + 0.22 * np.clip(up, 0, 1))[..., None]
    knurl = PT('turret') & (np.abs(N[..., 1]) < 0.6) & (np.sin(np.degrees(np.arctan2(Zl, X - 50.8)) * 0.9) > 0)
    knurl |= PT('turret') & (np.abs(N[..., 1]) < 0.6) & (Zl < -1.4) & (np.sin(np.degrees(np.arctan2(Y - SY, X - 50.8)) * 0.9) > 0)
    ac = np.where(knurl[..., None], ac * 1.35, ac)
    split = PT('ring') & (np.abs(Y - (SY + 1.05)) < 0.04)
    ac = np.where(split[..., None], C(14, 14, 16)[None, None], ac)
    put(an, ac)
    for name, c0, c1 in (('brass', C(150, 112, 46), C(232, 196, 110)), ('copper', C(130, 72, 40), C(200, 130, 80))):
        mm = M(name); sh_ = np.clip(0.5 + 0.5 * N[..., 1] + 0.3 * (n3 - 0.5), 0, 1)
        put(mm, mix(c0[None, None], c1[None, None], sh_))
    ln = M('lens')
    put(ln, mix(C(24, 40, 58)[None, None], C(120, 160, 196)[None, None], np.clip(0.3 + 0.7 * vnoise(cm, 1.5), 0, 1)))
    # ---------------- 가죽 볼 받침 (끈으로 X 자 묶음)
    le = M('leather')
    lc = C(*DZ.COLORS['leather'])[None, None] * 1.3 * (0.88 + 0.22 * fbm(cm + 2, 2.5)[..., None])
    lc = mix(lc, lc * 0.7, np.clip(0.12 - edge, 0, 0.12) / 0.12)
    x0, x1, y0, y1 = DZ.CHEEK_PAD
    lace = np.zeros_like(le)
    for k in range(7):
        xa = x0 + 1.4 + k * (x1 - x0 - 2.8) / 6
        tt = np.clip((Y - y0 - 0.5) / (y1 - y0 - 1.1), 0, 1)
        on = (Y > y0 + 0.4) & (Y < y1 - 0.5)
        lace |= on & ((np.abs(X - (xa - 0.5 + tt)) < 0.09) | (np.abs(X - (xa + 0.5 - tt)) < 0.09))
        lace |= (Y > y1 - 0.5) & (np.abs(X - xa) < 0.09) & (np.abs(N[..., 1]) > 0.5)
    lc = np.where((lace & le)[..., None], C(58, 38, 22)[None, None], lc)
    put(le, lc)
    # 국방색 천 멜빵 (짜임)
    cvm = M('canvas')
    cc = C(*DZ.COLORS['canvas'])[None, None] * (0.86 + 0.2 * fbm(cm + 4, 3.0)[..., None])
    cc = cc * (1 + 0.06 * (np.sin((X + Y) * 30) > 0) + 0.05 * (np.sin((X - Y) * 30) > 0))[..., None]
    cc = mix(cc, cc * 0.72, np.clip(0.1 - edge, 0, 0.1) / 0.1)
    put(cvm, cc)
    # 용접 자국
    wl = M('weld')
    put(wl, C(*DZ.COLORS['weld'])[None, None] * (0.75 + 0.45 * vnoise(cm, 7.0)[..., None]))
    hm = M('hole'); img[hm] = C(10, 10, 12); alpha[hm] = 255
    am = M('arm'); img[am] = C(200, 160, 130); alpha[am] = 255
    # 공용 자리 (작은 면)
    sm_ = ~valid & (MAT >= 0)
    MC = {'canvas': DZ.COLORS['canvas'], 'weld': DZ.COLORS['weld'], 'scope_dark': DZ.COLORS['scope_dark'], 'anod': DZ.COLORS['anod'], 'arm': (200, 160, 130), 'bolt': DZ.COLORS['bolt'], 'brass': DZ.COLORS['brass'], 'copper': (176, 104, 62),
          'hole': (12, 12, 14), 'leather': DZ.COLORS['leather'], 'lens': (60, 90, 120), 'rubber': DZ.COLORS['rubber'], 'scope': DZ.COLORS['scope'],
          'steel': DZ.COLORS['steel'], 'wood': DZ.COLORS['wood_early']}
    for k, name in enumerate(mats):
        mm = sm_ & (MAT == k)
        img[mm] = C(*MC.get(name, (255, 0, 255))); alpha[mm] = 255
    return np.dstack([np.clip(img, 0, 255), alpha]).astype(np.uint8)

if __name__ == '__main__':
    maps = pickle.load(open(sys.argv[1], 'rb'))
    Image.fromarray(paint(maps), 'RGBA').save(sys.argv[2]); print('ok')

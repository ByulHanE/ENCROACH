"""④ FGM-148 재블린 텍스처 — 위치 지도(텍스처 픽셀 → 모델 위치)로 재질 · 결 · 닳음 · 표시를 그림.
발사관 쪽 부품은 5° 기울기를 되돌린 좌표(발사관 기준 X · Y)로 칠함. 글씨 · 번호는 모두 지어낸 것."""
import sys, pickle, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from paint_pk9 import vnoise, fbm, mix, C
import jav

S, Z0, Y0, YB = 0.47, 28.4, 10.0, 0.0
TUBE_PARTS = {'band', 'bcu', 'bcu_cap', 'bumper', 'bumper_bevel', 'cover_ring', 'front_face', 'gold_ring', 'groove', 'handle', 'handle_mount',
              'hook', 'pad', 'pad_strap', 'rear_hole', 'rivet', 'sling', 'sling_tail', 'sticker', 'strap_buckle', 'tan_tape', 'tube',
              'tube_front', 'tube_inside', 'seeker', 'tube_end'}
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSansCondensed-Bold.ttf'
try: ImageFont.truetype(FONT, 10)
except Exception: FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'

def text_mask(U, V, text, u0, v0, h, ppc=60):
    """평면 좌표(U 오른쪽 +, V 위 +, cm)에 글씨. (u0, v0) = 글씨 왼쪽 위, h = 글씨 높이(cm)."""
    f = ImageFont.truetype(FONT, int(h * ppc * 1.25))
    bb = f.getbbox(text); w, hh = bb[2] - bb[0] + 4, bb[3] - bb[1] + 4
    im = Image.new('L', (w, hh), 0); ImageDraw.Draw(im).text((2 - bb[0], 2 - bb[1]), text, font=f, fill=255)
    im = im.resize((w, int(h * ppc)), Image.LANCZOS); a = np.asarray(im) > 110
    px = np.floor((U - u0) * ppc).astype(int); py = np.floor((v0 - V) * ppc).astype(int)
    ok = (px >= 0) & (py >= 0) & (px < a.shape[1]) & (py < a.shape[0])
    out = np.zeros(U.shape, bool); out[ok] = a[py[ok], px[ok]]
    return out, u0 + a.shape[1] / ppc

def paint(maps, seed=5):
    TH, TW = maps['MAT'].shape
    P = maps['P']; N = maps['N']; MAT = maps['MAT']; PART = maps['PART']; AB = maps['AB']; FW = maps['FW']
    mats = maps['mats']; parts = maps['parts']
    valid = ~np.isnan(P[..., 0])
    Pc = np.zeros_like(P); Pc[valid] = P[valid]
    X = (Z0 - Pc[..., 2]) / S; Y = YB + (Pc[..., 1] - Y0) / S; Zl = Pc[..., 0] / S
    Nx, Ny, Nz = -N[..., 2], N[..., 1], N[..., 0]                      # 법선 (cm 축: X 앞, Y 위, Z 왼쪽)
    def PT(*names):
        m = np.zeros_like(MAT, bool)
        for n in names:
            if n in parts: m |= PART == parts.index(n)
        return m
    def M(name): return MAT == mats.index(name) if name in mats else np.zeros_like(MAT, bool)
    # 발사관 쪽: 기울기 되돌리기 (X85, Y0 축)
    tube = PT(*TUBE_PARTS)
    t = math.radians(-jav.TILT); c_, s_ = math.cos(t), math.sin(t)
    Xt = 85 + (X - 85) * c_ - Y * s_; Yt = (X - 85) * s_ + Y * c_
    X = np.where(tube, Xt, X); Y = np.where(tube, Yt, Y)
    nxt = Nx * c_ - Ny * s_; nyt = Nx * s_ + Ny * c_
    Nx = np.where(tube, nxt, Nx); Ny = np.where(tube, nyt, Ny)
    cm = np.stack([X, Y, Zl], -1)
    th = np.degrees(np.arctan2(Y, Zl))          # 발사관 둘레 각도: 0 왼쪽, 90 위, ±180 오른쪽, -90 아래
    img = np.zeros((TH, TW, 3)); alpha = np.zeros((TH, TW))
    n1 = fbm(cm, 0.6); n2 = fbm(cm, 2.2); n3 = fbm(cm, 7.0); n4 = vnoise(cm, 16.0)
    a, b = AB[..., 0], AB[..., 1]; fw, fh = FW[..., 0], FW[..., 1]
    edge = np.minimum(np.minimum(a, 1 - a) * np.maximum(fw, 1e-3), np.minimum(b, 1 - b) * np.maximum(fh, 1e-3)) / S   # cm
    wide = (fw / S > 1.5) & (fh / S > 1.5)
    up = Ny
    def put(mask, col):
        img[mask] = col[mask] if col.ndim == 3 else col; alpha[mask] = 255
    def base(c0, var=0.10, fine=0.06):
        return c0[None, None, :] * (1 - var / 2 + var * n1[..., None]) * (1 - fine / 2 + fine * n3[..., None])
    def grime(c, k=0.35):
        return mix(c, c * 0.68, k * np.clip(0.3 - up, 0, 1.3) * (0.5 + 0.9 * n2))
    def wear(c, k=0.5, lift=1.35, add=14, w=0.18):
        return mix(c, np.minimum(c * lift + add, 255), k * wide * (edge < w) * (n3 > 0.45))
    def scratches(mask, c, dens=0.985, k=0.55):
        sc = mask & (vnoise(cm * 0.3 + 7, 1.0) > 0.5) & (np.abs(np.sin(X * 5.3 + Y * 2.1 + n2 * 5)) > dens)
        c = c.copy(); c[sc] = np.minimum(c[sc] * (1 + k) + 18, 255); return c

    # ---------------- 발사관 (올리브 유리섬유: 감긴 결 + 얼룩 + 아래쪽 때 + 긁힘)
    m = M('tube')
    wind = np.sin((X * 3.2 + th * 0.11) * 2.0) * 0.5 + 0.5                    # 비스듬히 감긴 섬유 결
    cc = base(C(86, 94, 60), 0.14, 0.06) * (0.96 + 0.06 * wind[..., None])
    cc = mix(cc, cc * 1.10 + C(6, 6, 2), np.clip(n1 - 0.55, 0, 1) * 1.2)       # 바랜 얼룩
    cc = mix(cc, C(122, 112, 84)[None, None], np.clip((fbm(cm + 3, 1.4) - 0.62) * 4, 0, 0.5) * np.clip(-up + 0.2, 0, 1))  # 아래쪽 흙먼지
    cc = grime(cc, 0.45)
    scr = m & (fbm(cm * 0.5 + 21, 1.0) > 0.62) & (np.abs(np.sin(X * 2.1 + Y * 0.7 + n2 * 4)) > 0.996)   # 긴 긁힘 (드묾)
    cc[scr] = np.minimum(cc[scr] * 1.3 + 10, 255)
    # 지어낸 일련번호 스텐실 (오른쪽 면) + 볼트 자국
    right = m & (Zl < -4.5)
    tm, _ = text_mask(X, Y, 'G-14 0471 K', 30, 3.2, 1.3)
    st = right & tm & (n4 > 0.18)                                                # 스텐실이라 군데군데 끊김
    cc[st] = mix(cc[st], C(222, 220, 200)[None], 0.85)
    tm2, _ = text_mask(X, Y, 'LOT 26-118  W 22.3', 30, 1.0, 0.7)
    st2 = right & tm2 & (n4 > 0.25); cc[st2] = mix(cc[st2], C(212, 210, 190)[None], 0.7)
    for xb in (34, 58, 78):
        for yb in (-5.4, 5.4):
            for zs in (1, -1):
                dd = np.sqrt((X - xb) ** 2 + (Y - yb) ** 2 + (Zl - zs * math.sqrt(max(0, 46.2 - yb * yb))) ** 2)
                bm = m & (dd < 0.45); cc[bm] = C(60, 64, 44) * (0.9 + 0.3 * n3[bm, None]); rim = m & (dd >= 0.45) & (dd < 0.6); cc[rim] *= 0.8
    put(m, cc)
    m = M('tube_dark'); cc = grime(base(C(66, 74, 44), 0.12)); cc = wear(cc, 0.6); put(m, cc)
    # 앞 입구 금색 톱니 테
    m = M('gold')
    teeth = (np.sin(np.radians(th) * 64) > 0.2)
    cc = base(C(176, 146, 70), 0.14, 0.1) * np.where(teeth[..., None], 1.12, 0.78) * (0.85 + 0.3 * np.clip(up, 0, 1)[..., None])
    cc = mix(cc, C(90, 72, 36)[None, None], np.clip(n2 - 0.6, 0, 1) * 1.5); put(m, cc)
    # 황갈 테이프 (천 결 + 주름 + 가장자리 해짐) · 리벳
    m = M('tan')
    weave = (np.sin(X * 26) * np.sin(np.radians(th) * 6.8 * 26 / 6.8 * 7) > 0.2)
    cc = base(C(178, 158, 108), 0.16, 0.08) * np.where(weave[..., None], 1.04, 0.95)
    cc = cc * (0.94 + 0.10 * np.sin(X * 4 + n2 * 8)[..., None])                 # 주름
    fray = m & ((np.abs(X - 14) < 0.35) | (np.abs(X - 21) < 0.35)) & (n4 > 0.4)
    cc[fray] *= 0.75; cc = grime(cc, 0.5); put(m, cc)
    m = M('tan_d'); cc = base(C(118, 100, 66), 0.1) * (0.8 + 0.35 * np.clip(up + 0.5, 0, 1)[..., None]); put(m, cc)
    # 노란 띠 (칠 + 까짐)
    m = M('yellow'); cc = base(C(224, 184, 40), 0.1, 0.08)
    chip = m & (fbm(cm + 11, 3.0) > 0.68); cc[chip] = C(80, 86, 54) * (0.9 + 0.2 * n3[chip, None])
    cc = grime(cc, 0.4); put(m, cc)
    # 스티커 (지어낸 글)
    stk = PT('sticker')
    if stk.any():
        cc = img.copy(); cc[stk] = C(232, 196, 40) * (0.92 + 0.12 * n3[stk, None])
        t1, _ = text_mask(X, Y, 'KEEP DRY', 75.5, 3.3, 1.05); t2, _ = text_mask(X, Y, 'G-14 TRAINER', 75.5, 1.9, 0.6)
        ink = stk & (t1 | t2); cc[ink] = C(28, 26, 20)
        frame = stk & ((np.abs(X - 75.15) < 0.12) | (np.abs(X - 82.85) < 0.12) | (np.abs(Y - 0.35) < 0.12) | (np.abs(Y - 3.45) < 0.12)); cc[frame] = C(28, 26, 20)
        tear = stk & (n4 > 0.82); cc[tear] = C(200, 190, 160)
        put(stk, cc)
    # 어깨 받침 (마름모 누빔 패드)
    m = M('pad'); st_ = 2.2
    u = (X + Y) / st_; v = (X - Y) / st_
    du = np.abs(u - np.round(u)); dv = np.abs(v - np.round(v)); dl = np.minimum(du, dv)
    puff = np.clip(dl * 2.4, 0, 1)
    cc = base(C(84, 94, 62), 0.12, 0.08) * (0.72 + 0.34 * puff[..., None])
    seam = dl < 0.06; cc[seam & m] = C(58, 66, 40)
    stitch = m & seam & (np.sin((X + Y) * 18) > 0.3); cc[stitch] = C(110, 116, 82)
    bord = m & (edge < 0.35) & wide; cc[bord] = cc[bord] * 0.85
    cc = grime(cc, 0.35); put(m, cc)
    # 끈 (넓은 띠 결)
    for name, c0 in (('strap', C(92, 96, 70)), ('strap_d', C(66, 70, 50))):
        m = M(name)
        acr = np.where(PT('sling', 'sling_tail')[..., None], np.sin(Zl * 30)[..., None], np.sin(X * 30)[..., None])
        cc = base(c0, 0.12, 0.10) * (0.92 + 0.10 * acr) * (0.95 + 0.08 * np.sin((X + Zl) * 60)[..., None])
        cc = wear(cc, 0.5, 1.15, 8, 0.2); cc = grime(cc, 0.3); put(m, cc)
    # 운반 손잡이 · BCU · 금속
    m = M('handle_g'); cc = wear(grime(base(C(84, 92, 56), 0.12)), 0.8, 1.4, 20); put(m, cc)
    m = M('bcu'); cc = base(C(72, 74, 72), 0.12, 0.08)
    seam = m & (np.abs(Y + 8.7) < 0.1); cc[seam] = C(42, 44, 42)
    lab = m & (np.abs(X - 60) < 3.5) & (np.abs(Y + 8.7) > 0.4) & (np.abs(Y + 8.7) < 1.6) & (Zl < -3.7); cc[lab] = cc[lab] * 0.86
    cc = wear(grime(cc, 0.4), 0.5); put(m, cc)
    m = M('metal'); cc = base(C(118, 120, 112), 0.14, 0.1) * (0.8 + 0.35 * np.clip(up + 0.6, 0, 1)[..., None]); cc = wear(cc, 0.6); put(m, cc)

    # ---------------- 폼 (완충 덮개 · T자 폼 · 렌즈 덮개): 굵은 알갱이 + 구멍 + 모서리 뭉개짐
    for name, c0 in (('foam_d', C(60, 60, 62)), ('foam', C(78, 78, 80)), ('foam_dk', C(66, 66, 68))):
        m = M(name)
        g1 = vnoise(cm * 1.0 + 31, 11.0); g2 = vnoise(cm + 57, 23.0)
        cc = base(c0, 0.14, 0.12) * (0.88 + 0.24 * g1[..., None])
        pore = g2 > 0.78; cc = np.where(pore[..., None], cc * 0.55, cc)
        bead = g2 < 0.16; cc = np.where(bead[..., None], np.minimum(cc * 1.28 + 6, 255), cc)
        cc = mix(cc, cc * 1.18 + 4, np.clip(up, 0, 1) * 0.25)                    # 위쪽 바랜 빛
        cc = mix(cc, C(96, 88, 70)[None, None], np.clip(fbm(cm + 5, 1.2) - 0.66, 0, 1) * 1.6)   # 흙
        put(m, cc)
    # 위 폼 블록 구멍 무늬 (윗면, X 61~73 · Z 14~29)
    fb = PT('foam_block') & (up > 0.5)
    hx = np.round((X - 61) / 2); hz = np.round((Zl - 14) / 3)
    hole = fb & (hx >= 0) & (hx <= 6) & (hz >= 0) & (hz <= 5) & (np.sqrt((X - 61 - hx * 2) ** 2 + (Zl - 14 - hz * 3) ** 2) < 0.5)
    img[hole] = C(24, 24, 26)
    # 앞 덮개 바깥 면 테 (어두운 테) 결
    # ---------------- 조준 장치 검정 (무광 플라스틱 + 닳은 모서리 + 나사 + 방열 홈 + 이음선)
    for name, c0 in (('clu_b', C(50, 52, 52)), ('clu_bd', C(34, 36, 36))):
        m = M(name)
        cc = base(c0, 0.10, 0.10)
        cc = wear(cc, 0.7, 1.45, 18, 0.2)
        cc = mix(cc, C(92, 86, 70)[None, None], np.clip(fbm(cm + 9, 1.5) - 0.64, 0, 1) * 1.4 * np.clip(0.4 - up, 0, 1))   # 먼지
        put(m, cc)
    body = PT('clu_body')
    sideL = body & (Nz > 0.5)
    vent = sideL & (Y < -9.5) & (Y > -12) & (np.abs(((X - 61) % 3.0) - 1.5) > 1.2) & (X > 60) & (X < 95)
    img[vent] = C(18, 18, 18)
    seam = body & (np.abs(Y + 1.0) < 0.12) & (np.abs(Ny) < 0.5); img[seam] = C(24, 24, 24)
    for (xs_, ys_) in ((59.2, 3.8), (94.8, 3.8), (59.2, -11.8), (94.8, -11.8)):
        dd = np.sqrt((X - xs_) ** 2 + (Y - ys_) ** 2); sc = sideL & (dd < 0.45)
        img[sc] = C(96, 98, 96); img[sideL & (dd < 0.18)] = C(40, 40, 40)
    front = body & (Nx > 0.5)
    for (ys_, zs_) in ((3.8, 9.2), (3.8, 34.8), (-11.8, 9.2), (-11.8, 34.8)):
        dd = np.sqrt((Y - ys_) ** 2 + (Zl - zs_) ** 2); img[front & (dd < 0.45)] = C(96, 98, 96)
    # 덮개판 · 스위치 표시 (흰 점 · 칸 — 글씨 없음)
    pn = PT('panel') & (Nz > 0.5)
    for (xs_, ys_) in ((85.5, -5.5), (91.5, -5.5), (85.5, -0.5), (91.5, -0.5)):
        img[pn & (np.sqrt((X - xs_) ** 2 + (Y - ys_) ** 2) < 0.35)] = C(110, 112, 110)
    sw = PT('switch')
    tick = (PT('clu_body') & sideL & (np.abs(Y + 9.4) < 0.12) & (np.abs(X - 81.5) < 1.6))
    img[tick] = C(200, 200, 190)
    for k_, xs_ in enumerate((80.4, 81.5, 82.6)):
        img[sideL & body & (np.sqrt((X - xs_) ** 2 + (Y + 8.6) ** 2) < 0.16)] = C(200, 200, 190) if k_ != 2 else C(210, 60, 40)
    # ---------------- 고무 (손잡이 · 눈가리개 · 렌즈 후드)
    for name, c0 in (('rubber', C(34, 34, 36)), ('rubber_d', C(24, 24, 26))):
        m = M(name)
        cc = base(c0, 0.10, 0.14)
        knurl = PT('grip') & (np.sin(Y * 14) * np.sin(X * 14) > 0.55); cc = np.where(knurl[..., None], cc * 1.35, cc)
        rings = PT('eyecup', 'nvs_hood') & (np.sin(X * 9) > 0.7); cc = np.where(rings[..., None], cc * 1.3, cc)
        cc = mix(cc, cc * 1.45 + 8, np.clip(up, 0, 1) * 0.35 * (n2 > 0.5))     # 손때 번들거림
        put(m, cc)
    # ---------------- 렌즈 · 표시등
    for name, c0, c1 in (('glass', C(18, 52, 62), C(70, 150, 160)), ('glass_d', C(12, 18, 22), C(40, 56, 66))):
        m = M(name)
        r = np.sqrt((Y - np.where(PT('day_glass'), 2.6, -5)) ** 2 + (Zl - np.where(PT('day_glass'), 33, 28)) ** 2)
        if name == 'glass_d': r = np.sqrt((Y + 0.4) ** 2 + (Zl - 22) ** 2)
        rr = np.where(PT('day_glass'), 0.9, np.where(PT('eye_glass'), 2.2, 3.6))
        tt = np.clip(1 - r / rr, 0, 1)
        cc = mix(c0[None, None], c1[None, None], tt ** 0.7 * 0.8)
        hi = (np.sqrt((Y - np.where(PT('day_glass'), 3.0, -3.6)) ** 2 + (Zl - np.where(PT('day_glass'), 32.6, 26.6)) ** 2) < rr * 0.22)
        cc = np.where(hi[..., None], C(200, 235, 240)[None, None], cc)
        coat = (np.abs(r - rr * 0.62) < rr * 0.06); cc = np.where(coat[..., None], mix(cc, C(120, 70, 150)[None, None], 0.5), cc)   # 코팅 반사
        put(m, cc)
    m = M('teal'); cc = base(C(40, 150, 150), 0.08) * (0.85 + 0.3 * np.clip(up + 0.5, 0, 1)[..., None]); put(m, cc)
    m = M('red'); cc = base(C(210, 44, 36), 0.06) * 1.0; cc[m & (n3 > 0.55)] = C(255, 120, 100); put(m, cc)
    m = M('seeker'); r = np.sqrt(Y ** 2 + Zl ** 2)
    cc = mix(C(30, 36, 44)[None, None], C(96, 116, 134)[None, None], np.clip(1 - r / 3.6, 0, 1)); cc[m & (np.sqrt((Y - 1.2) ** 2 + (Zl - 1.0) ** 2) < 0.6)] = C(190, 210, 220); put(m, cc)
    m = M('hole'); put(m, C(14, 14, 16) * np.ones((TH, TW, 3)))
    m = M('arm'); put(m, C(200, 160, 130) * np.ones((TH, TW, 3)))
    # ---------------- 공용 작은 자리 (위치 없음) = 재질 평균색
    MC = {'arm': (200, 160, 130), 'bcu': (72, 74, 72), 'clu_b': (50, 52, 52), 'clu_bd': (34, 36, 36), 'foam': (70, 70, 72), 'foam_d': (46, 46, 48),
          'foam_dk': (56, 56, 58), 'glass': (36, 86, 96), 'glass_d': (16, 24, 28), 'gold': (176, 146, 70), 'handle_g': (84, 92, 56), 'hole': (14, 14, 16),
          'metal': (118, 120, 112), 'pad': (80, 90, 58), 'red': (210, 44, 36), 'rubber': (34, 34, 36), 'rubber_d': (24, 24, 26), 'seeker': (60, 70, 80),
          'strap': (92, 96, 70), 'strap_d': (66, 70, 50), 'tan': (178, 158, 108), 'tan_d': (118, 100, 66), 'teal': (40, 150, 150),
          'tube': (96, 106, 64), 'tube_dark': (66, 74, 44), 'yellow': (224, 184, 40)}
    sm = ~valid & (MAT >= 0)
    for k, name in enumerate(mats):
        mm = sm & (MAT == k); img[mm] = C(*MC.get(name, (255, 0, 255))); alpha[mm] = 255
    return np.dstack([np.clip(img, 0, 255), alpha]).astype(np.uint8)

if __name__ == '__main__':
    maps = pickle.load(open(sys.argv[1], 'rb'))
    Image.fromarray(paint(maps), 'RGBA').save(sys.argv[2]); print('ok')

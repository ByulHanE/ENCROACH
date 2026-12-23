"""철관 카빈 PK-9 2차(리워크, 요구 #282) 텍스처 — 위치 지도(텍스처 픽셀 → 모델 위치)를 써서 재질 · 녹 · 용접 · 구멍 · 줄무늬를 그림."""
import sys, pickle, math
import numpy as np
from PIL import Image

S, Z0, Y0, YB = 0.47, 24.25, 10.75, 13.0
rng = np.random.default_rng(9)
# ---------------- 노이즈
_perm = rng.permutation(4096)
def _h(ix, iy, iz):
    return (_perm[(ix * 73856093 ^ iy * 19349663 ^ iz * 83492791) & 4095] / 4095.0)
def vnoise(p, f):
    q = p * f; i = np.floor(q).astype(np.int64); t = q - i; t = t * t * (3 - 2 * t)
    out = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (t[..., 0] if dx else 1 - t[..., 0]) * (t[..., 1] if dy else 1 - t[..., 1]) * (t[..., 2] if dz else 1 - t[..., 2])
                out = out + w * _h(i[..., 0] + dx, i[..., 1] + dy, i[..., 2] + dz)
    return out
def fbm(p, f, o=4):
    s = 0; a = 0.5; n = 0
    for k in range(o): s = s + a * vnoise(p + k * 17.3, f * (2 ** k)); n += a; a *= 0.5
    return s / n

def mix(a, b, t): t = np.clip(t, 0, 1)[..., None]; return a * (1 - t) + b * t
def C(*c): return np.array(c, float)

def paint(maps):
    TH, TW = maps['MAT'].shape
    P = maps['P']; N = maps['N']; MAT = maps['MAT']; PART = maps['PART']; AB = maps['AB']; FW = maps['FW']
    mats = maps['mats']; parts = maps['parts']
    valid = ~np.isnan(P[..., 0])
    Pc = np.zeros_like(P); Pc[valid] = P[valid]
    X = (Z0 - Pc[..., 2]) / S; Y = YB + (Pc[..., 1] - Y0) / S; Zl = Pc[..., 0] / S
    cm = np.stack([X, Y, Zl], -1)
    th = np.degrees(np.arctan2(Y - 13.0, Zl))          # 총열 축 둘레 각도 (0 = 왼쪽, 90 = 위, -90 = 아래, ±180 = 오른쪽)
    img = np.zeros((TH, TW, 3)); alpha = np.zeros((TH, TW))
    def M(name): return MAT == mats.index(name) if name in mats else np.zeros_like(MAT, bool)
    def PT(*names):
        m = np.zeros_like(MAT, bool)
        for n in names:
            if n in parts: m |= PART == parts.index(n)
        return m
    n1 = fbm(cm, 0.9); n2 = fbm(cm, 3.0); n3 = fbm(cm, 8.0); grain = vnoise(cm * np.array([0.15, 6, 6]), 1.0)
    a, b = AB[..., 0], AB[..., 1]; fw, fh = FW[..., 0], FW[..., 1]
    edge = np.minimum(np.minimum(a, 1 - a) * np.maximum(fw, 1e-3), np.minimum(b, 1 - b) * np.maximum(fh, 1e-3)) / S  # cm
    up = N[..., 1]

    def metal(mask, base, rust=0.0, wear=0.25, grime=0.25):
        c = base[None, None, :] * (0.93 + 0.12 * n1[..., None]) * (0.96 + 0.08 * n3[..., None])
        # 아래쪽 · 구석 때
        c = mix(c, c * 0.72, grime * np.clip(0.5 - up, 0, 1) * (0.6 + 0.8 * n1))
        # 모서리 닳음 (밝게)
        wide = (fw / S > 1.2) & (fh / S > 1.2)
        c = mix(c, np.minimum(c * 1.45 + 14, 255), wear * wide * (edge < 0.15) * (n3 > 0.5))
        # 녹
        if rust > 0:
            r = fbm(cm + 40, 1.6, 5)
            rm = np.clip((r - (0.72 - rust * 0.12)) * 7, 0, 1) * (0.55 + 0.45 * n3)
            rc = mix(C(128, 66, 32)[None, None], C(170, 96, 44)[None, None], n3) * (0.8 + 0.3 * n2[..., None])
            c = mix(c, rc, rm)
        img[mask] = c[mask]; alpha[mask] = 255

    # ---- 기본 금속들
    metal(M('steel'), C(76, 80, 84), rust=0.55)
    metal(M('steel_dark'), C(48, 50, 54), rust=0.35)
    metal(M('steel_light'), C(124, 128, 132), rust=0.2, wear=0.4)
    metal(M('guard'), C(90, 92, 96), rust=0.45)
    metal(M('wire'), C(92, 94, 98), rust=0.6, wear=0.2)
    metal(M('plate'), C(106, 110, 114), rust=0.35)
    metal(M('bolt'), C(62, 64, 68), rust=0.0, grime=0.5)
    metal(M('barrel'), C(40, 42, 44), rust=0.15, grime=0.4)
    metal(M('silver'), C(176, 178, 182), rust=0.08, wear=0.0, grime=0.2)
    metal(M('thread'), C(104, 106, 108), rust=0.2)
    # 평철 · 조준기: 그라인더 자국 (비스듬한 밝은 줄)
    m = M('steel_light')
    gr = (np.sin((X * 2.3 + Y * 1.1 + Zl * 1.7) * 3.0 + n2 * 6) > 0.86) & m
    img[gr] = np.minimum(img[gr] * 1.25 + 10, 255)
    # 은색: 결 (길이 방향 헤어라인)
    m = M('silver'); hl = vnoise(cm * np.array([0.3, 9, 9]), 1.0)
    img[m] = img[m] * (0.9 + 0.2 * hl[m, None])

    # ---- 리시버 세부
    rec = PT('receiver')
    # 앞뒤 그을음, 위쪽 기름 광택
    img[rec] = mix(img[rec], img[rec] * 1.12, np.clip((th[rec] - 40) / 60, 0, 1) * 0.6)
    # 세로 긁힘
    scr = rec & (vnoise(cm * np.array([0.25, 0.25, 0.25]) + 3, 1.0) > 0.55) & (np.abs(np.sin(X * 7.1 + n2 * 3)) > 0.985)
    img[scr] = np.minimum(img[scr] * 1.6 + 20, 255)
    # 3면도 녹 자리 (오른쪽 25.6, 12.0 / 30.5, 14.2 / 46.8 앞 테이프 쪽 / 33.2, 11.6)
    for (x, y, z, r) in [(22.6, 12.0, -1.8, 0.9), (28.5, 14.4, -1.3, 0.7), (31.2, 11.5, -1.3, 0.6), (43.6, 11.6, 1.7, 0.6),
                         (24.8, 12.4, 1.9, 0.8), (34.0, 14.8, 0.9, 0.6), (45.2, 14.4, -1.2, 0.5)]:
        dd = np.sqrt((X - x) ** 2 + (Y - y) ** 2 + (Zl - z) ** 2) + (n2 - 0.5) * 0.9
        rm = (rec | PT('weld')) & (dd < r)
        img[rm] = mix(img[rm], C(140, 72, 34)[None] * (0.8 + 0.4 * n3[rm, None]), np.clip((r - dd[rm]) * 3, 0, 1))
    # 손으로 긁어 새긴 '09' (왼쪽 면, X 28.4~30.4, 위쪽)
    font = {'0': ['111', '101', '101', '101', '111'], '9': ['111', '101', '111', '001', '111']}
    m09 = np.zeros_like(rec)
    for k, ch in enumerate('09'):
        for row, bits in enumerate(font[ch]):
            for col, bit in enumerate(bits):
                if bit == '1':
                    x0 = 29.0 - k * 1.05 - col * 0.27; y0 = 14.45 - row * 0.27
                    m09 |= rec & (Zl > 0.6) & (np.abs(X - x0 - 0.13) < 0.15) & (np.abs(Y - y0) < 0.15)
    m09 &= vnoise(cm, 6.0) > 0.25          # 긁힌 자국이라 군데군데 끊김
    img[m09] = mix(img[m09], C(178, 180, 176)[None] * (0.85 + 0.2 * n3[m09, None]), 0.8)

    # ---- 용접 (띠 · 비드): 울퉁불퉁 + 열 변색 띠
    w = M('weld')
    bump = (np.sin(X * 18 + th * 0.4) * 0.5 + 0.5) * 0.5 + n3 * 0.5
    img[w] = (C(150, 150, 144)[None] * (0.75 + 0.5 * bump[w, None]))
    alpha[w] = 255
    for xw in (20.6, 46.6, 48.0):   # 용접 주변 열 변색
        dd = np.abs(X - xw)
        hm = (rec | PT('collar')) & (dd < 1.0)
        tint = mix(C(96, 80, 120)[None], C(150, 110, 60)[None], np.clip(dd[hm] / 1.0, 0, 1))
        img[hm] = mix(img[hm], tint, 0.35 * (1 - dd[hm] / 1.0))

    # ---- 방열 덮개: 구멍 10개 × 둘레 8줄, 앞쪽 그을음
    sh = M('shroud')
    metal(sh, C(56, 58, 60), rust=0.25, grime=0.35)
    hx = np.round((X - 49.8) / 1.75); dx = X - (49.8 + hx * 1.75)
    ring = (np.round(hx).astype(int) % 2) * 22.5
    tq = (th - ring) / 45.0; dt = (tq - np.round(tq)) * 45.0 * math.pi / 180 * 1.3
    hole = sh & (hx >= 0) & (hx <= 7) & (np.sqrt(dx ** 2 + dt ** 2) < 0.42)
    rim = sh & (hx >= 0) & (hx <= 7) & (np.sqrt(dx ** 2 + dt ** 2) < 0.56) & ~hole
    img[hole] = C(12, 12, 14); img[rim] = img[rim] * 0.6
    soot = sh & (X > 57)
    img[soot] = mix(img[soot], C(22, 22, 22)[None], np.clip((X[soot] - 57) / 7, 0, 0.6) * (0.6 + 0.6 * n1[soot]))
    br = M('barrel') & (X > 66.8)
    img[br] *= 0.7

    # ---- 경고 테이프 (노랑 · 검정 비스듬 줄)
    t = M('tape_y')
    stripe = ((X * 1.0 + th / 360.0 * 2 * math.pi * 1.8 * 0.55) / 0.7) % 2.0 < 1.0
    ty = np.where(stripe[..., None], C(232, 188, 42)[None, None], C(26, 26, 28)[None, None])
    ty = ty * (0.88 + 0.2 * n3[..., None])
    worn = (n2 > 0.66) & (n3 > 0.5)
    ty = np.where(worn[..., None], img * 0 + C(84, 84, 86)[None, None] * (0.9 + 0.2 * n3[..., None]), ty)
    img[t] = ty[t]; alpha[t] = 255

    # ---- 손잡이 나무 + 절연 테이프
    wd = M('wood')
    gy = cm[..., 1]
    ring_ = np.sin(Zl * 9 + X * 3.5 + fbm(cm * np.array([0.6, 0.12, 0.6]), 1.0, 3) * 14)
    wc = mix(C(150, 104, 56)[None, None], C(176, 128, 72)[None, None], 0.5 + 0.5 * ring_)
    wc = wc * (0.86 + 0.22 * grain[..., None])
    dirt = np.clip(0.45 - (fbm(cm, 2.0) - 0.3), 0, 1) * 0.35
    wc = mix(wc, wc * 0.55, dirt)
    knot = np.sqrt((X - 31.6) ** 2 + (gy - 6.2) ** 2) < 0.35
    wc = np.where(knot[..., None], C(96, 60, 30)[None, None], wc)
    img[wd] = wc[wd]; alpha[wd] = 255
    we = M('wood_end')
    img[we] = (mix(C(110, 72, 38)[None, None], C(140, 96, 54)[None, None], 0.5 + 0.5 * np.sin(np.sqrt((X - 32.2) ** 2 + Zl ** 2) * 14)))[we]; alpha[we] = 255
    tb = M('tape_b')
    wrap = (np.sin(gy * 9.0 + X * 1.2) > 0.82)
    tc = C(30, 30, 33)[None, None] * (0.9 + 0.15 * n3[..., None])
    tc = np.where(wrap[..., None], tc * 1.6 + 6, tc)
    tc = mix(tc, tc * 1.5 + 10, (n2 > 0.7) * 0.5)   # 번들거림
    img[tb] = tc[tb]; alpha[tb] = 255

    # ---- 탄창 (검정 도장 + 칠 벗겨짐 + 찍힌 구멍 표시)
    mg = M('mag') | M('mag_plate')
    base = np.where(M('mag_plate')[..., None], C(58, 58, 62)[None, None], C(40, 40, 44)[None, None])
    mc = base * (0.9 + 0.2 * n2[..., None])
    chip = ((edge < 0.12) & (fw / S > 1.2) & (fh / S > 1.2) & (n1 > 0.6)) | (fbm(cm + 9, 2.0) > 0.76)
    mc = np.where(chip[..., None], C(112, 114, 118)[None, None] * (0.85 + 0.3 * n3[..., None]), mc)
    # 탄수 확인 구멍 (위쪽 면, Z 5~14.5 사이 2.5cm 마다 — 20발)
    witness = mg & (up > 0.5) & (np.abs(((Zl - 5) % 2.5) - 1.25) < 0.22) & (Zl > 4.5) & (Zl < 14.5) & (np.abs(X - 38.8) < 0.3)
    mc = np.where(witness[..., None], C(150, 120, 60)[None, None], mc)
    img[mg] = mc[mg]; alpha[mg] = 255

    # ---- 고무 어깨받침
    rb = M('rubber') | M('rubber_rib')
    rc = np.where(M('rubber_rib')[..., None], C(46, 46, 48)[None, None], C(32, 32, 34)[None, None])
    rc = rc * (0.88 + 0.24 * n3[..., None])
    knurl = (np.sin(Y * 22) * np.sin(Zl * 22) > 0.6) & M('rubber')
    rc = np.where(knurl[..., None], rc * 1.25, rc)
    img[rb] = rc[rb]; alpha[rb] = 255

    # ---- 탄 · 구멍 · 팔 자리
    for name, c0, c1 in (('brass', C(150, 112, 46), C(222, 186, 96)), ('copper', C(130, 72, 40), C(200, 130, 80))):
        mm = M(name); sh_ = np.clip(0.5 + 0.5 * N[..., 1] + 0.3 * (n3 - 0.5), 0, 1)
        img[mm] = mix(c0[None, None], c1[None, None], sh_)[mm]; alpha[mm] = 255
    hm = M('hole'); img[hm] = C(14, 14, 16) * 1.0; alpha[hm] = 255
    am = M('arm'); img[am] = C(200, 160, 130); alpha[am] = 255
    # 공용 작은 자리(위치 없음)는 재질 평균색
    sm = ~valid & (MAT >= 0)
    MC = {'weld': (160, 160, 154), 'silver': (176, 178, 182), 'steel': (76, 80, 84), 'steel_dark': (48, 50, 54), 'wire': (92, 94, 98),
          'tape_b': (30, 30, 33), 'tape_y': (230, 186, 42), 'guard': (90, 92, 96), 'plate': (106, 110, 114), 'mag': (40, 40, 44),
          'brass': (196, 156, 72), 'copper': (176, 104, 62), 'hole': (14, 14, 16), 'steel_light': (124, 128, 132), 'rubber': (32, 32, 34),
          'rubber_rib': (46, 46, 48), 'wood': (160, 112, 62), 'wood_end': (120, 80, 42), 'thread': (104, 106, 108), 'bolt': (62, 64, 68),
          'barrel': (40, 42, 44), 'shroud': (56, 58, 60), 'mag_plate': (58, 58, 62), 'arm': (200, 160, 130)}
    for k, name in enumerate(mats):
        mm = sm & (MAT == k)
        img[mm] = C(*MC.get(name, (255, 0, 255))); alpha[mm] = 255
    out = np.dstack([np.clip(img, 0, 255), alpha]).astype(np.uint8)
    return out

if __name__ == '__main__':
    maps = pickle.load(open(sys.argv[1], 'rb'))
    Image.fromarray(paint(maps), 'RGBA').save(sys.argv[2]); print('ok')

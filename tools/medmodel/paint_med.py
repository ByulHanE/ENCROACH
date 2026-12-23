"""의료품 6종 텍스처 (요구 #304). 글자 · 숫자 · 로고 없음 — 색 띠 · 무늬만. 픽셀 노이즈 명암 + 1px 모서리."""
import numpy as np

S = 1 / 2.2
MATC = {
    'paper': (226, 226, 218), 'paper_seal': (206, 206, 196), 'gauze': (238, 235, 222), 'gauze_d': (200, 196, 182),
    'olive': (88, 94, 62), 'olive_seal': (72, 77, 50), 'khaki': (150, 138, 100), 'pad': (232, 230, 220), 'bar': (120, 122, 118),
    'velcro_k': (60, 64, 44), 'strap': (34, 34, 36), 'velcro': (38, 38, 40), 'plate': (52, 53, 56), 'white': (220, 220, 212),
    'rod': (46, 47, 50), 'rod_d': (30, 31, 33), 'hole': (10, 10, 12), 'tab_red': (176, 40, 34),
    'barrel': (214, 218, 214), 'barrel_d': (196, 200, 198), 'cap_red': (172, 44, 38), 'plunger': (206, 208, 204), 'rubber': (30, 30, 32),
    'card': (176, 140, 92), 'foam': (112, 122, 132),
    'alu_pad': (212, 112, 42), 'alu_hinge': (200, 104, 40), 'band': (28, 28, 30),
}
ALU_R = {}


def _lowfreq(P, valid):
    Q = np.where(valid[..., None], P, 0) / S
    return (np.sin(Q[..., 0] * 1.7 + Q[..., 1] * 0.9) * np.sin(Q[..., 2] * 1.3 - Q[..., 1] * 1.1) * 0.6
            + np.sin(Q[..., 0] * 4.1 - Q[..., 2] * 3.3 + Q[..., 1] * 2.7) * 0.4)


def Pt_(maps, *ns):
    PART = maps['PART']; parts = maps['parts']; r = np.zeros_like(PART, bool)
    for n in ns:
        if n in parts: r |= PART == parts.index(n)
    return r


def paint(maps, item, D=8.0):
    TH, TW = maps['MAT'].shape
    P = maps['P']; N = maps['N']; MAT = maps['MAT']; PART = maps['PART']; AB = maps['AB']; FW = maps['FW']
    mats = maps['mats']; parts = maps['parts']
    valid = ~np.isnan(P[..., 0]); Pc = np.where(valid[..., None], P, 0)
    X = -Pc[..., 2] / S; Y = Pc[..., 1] / S; Z = Pc[..., 0] / S
    rng = np.random.default_rng(7)
    nz = rng.normal(0, 1, (TH, TW)); px = rng.integers(-2, 3, (TH, TW))
    img = np.zeros((TH, TW, 3)); al = np.zeros((TH, TW))
    def Mt(n): return MAT == mats.index(n) if n in mats else np.zeros_like(MAT, bool)
    def Pt(*ns):
        r = np.zeros_like(MAT, bool)
        for n in ns:
            if n in parts: r |= PART == parts.index(n)
        return r
    for k, n in enumerate(mats):
        mk = MAT == k
        img[mk] = MATC.get(n, (255, 0, 255)); al[mk] = 255
    from_lo = _lowfreq(P, valid)
    img += (from_lo * 5.0 + nz * 0.35)[..., None]                                                # 은은한 얼룩만 (점 노이즈 거의 없음)
    up = N[..., 1]; img += (8 * np.clip(up, 0, 1) - 10 * np.clip(-up, 0, 1))[..., None]
    a, b = AB[..., 0], AB[..., 1]; pw = np.maximum(FW[..., 0] * D, 1e-3); ph = np.maximum(FW[..., 1] * D, 1e-3)
    ia = np.floor(a * pw); ib = np.floor(b * ph)
    edge = ((ia <= 0) | (ia >= np.ceil(pw) - 1) | (ib <= 0) | (ib >= np.ceil(ph) - 1)) & (pw >= 4) & (ph >= 4)
    edge &= ~Pt_(maps, 'pack', 'pack_tip', 'roll', 'barrel', 'shoulder', 'nozzle', 'cap', 'thumb', 'collar', 'stopper', 'spiral', 'seg1', 'seg2', 'seg3', 'band', 'windlass', 'clip', 'strap_end', 'crease', 'core', 'rod')
    img[edge] *= 0.94
    gx = np.arange(TW)[None, :].repeat(TH, 0); gy = np.arange(TH)[:, None].repeat(TW, 1)

    def shade(mask, f):
        img[mask] *= f

    def col(mask, c, mix=1.0):
        img[mask] = img[mask] * (1 - mix) + np.array(c, float) * mix + (px[mask, None] * 1.5)

    def inner_face(yc):
        # 조각 단면 중심(Y=yc, Z=0) 쪽을 보는 면 = 비닐 안쪽
        dy, dz = Y - yc, Z
        return (N[..., 1] * dy + N[..., 0] * dz) < -0.05 * np.hypot(dy, dz)
    def seal_edge(mask, x0, x1, y0, y1, w=0.35):
        e = mask & ((X < x0 + w) | (X > x1 - w) | (Y < y0 + w) | (Y > y1 - w))
        shade(e & (gx % 2 == 0), 0.9)
    if item == 'aseptic_bandage':
        pk = Pt('pack', 'pack_tip') & valid
        inn = pk & inner_face(1.35)
        img[inn] = np.array((206, 206, 198)) + px[inn, None] * 0.8                                   # 비닐 안쪽 (은은한 회백)
        col(pk & (((X > 1.5) & (X < 2.1)) | ((X > 4.0) & (X < 4.25))), (58, 104, 168))       # 파란 띠 2줄
        col(pk & (X > 2.5) & (X < 3.6) & (np.abs(Y - 1.35) < 0.5) & (np.abs(N[..., 0]) > 0.7), (236, 236, 230))  # 빈 칸 (글자 없음)
        shade(Pt('seal') & (np.floor(Y / 0.12) % 2 == 0), 0.94)                                  # 톱니 접착 결 (가늘게)
        shade(Pt('notch'), 0.75)
        g = Pt('roll', 'tail') & valid
        shade(g & ((gx % 2) ^ (gy % 2)).astype(bool), 0.95)                                      # 거즈 짜임
        end = Pt('roll') & (np.abs(N[..., 2]) > 0.7)
        r = np.hypot(Y - 1.35, Z); shade(end & ((r / 0.14) % 1 < 0.35), 0.86)                     # 롤 끝 나선
    elif item == 'army_bandage':
        pk = Pt('pack', 'pack_tip') & valid
        inn = pk & inner_face(4.25)
        img[inn] = np.array((150, 152, 146)) + px[inn, None] * 0.8                                   # 진공 포장 안쪽 (은박 회색)
        col(pk & (np.abs(X - 9.6) < 0.12) & ((np.floor(Y / 0.5) % 2) == 0), (40, 42, 28))      # 찢는 점선
        col(pk & (X > 2.0) & (X < 7.6) & (Y > 2.4) & (Y < 6.0) & (np.abs(N[..., 0]) > 0.7), (104, 110, 76))  # 빈 라벨 칸
        seal_edge(Pt('seal') & valid, 0.0, 12.0, 0.0, 8.5)                                          # 네 변 가장자리만 가는 접착 결
        col(Pt('seal') & (X > 11.1) & (np.abs(Y - 7.3) < 0.35), (30, 32, 22))                  # 찢는 홈 표시
        col(Pt('seal') & (X > 11.1) & (np.abs(Y - 1.2) < 0.35), (30, 32, 22))
        kh = Pt('roll', 'tail') & valid
        shade(kh & (gx % 3 == 0), 0.9)                                                          # 탄력 붕대 결
        end = Pt('roll') & (np.abs(N[..., 2]) > 0.7)
        r = np.hypot((Y - 4.2) * 0.55, Z); shade(end & ((r / 0.2) % 1 < 0.35), 0.82)
        shade(Pt('pad') & ((gx % 4 == 0) | (gy % 4 == 0)), 0.92)                                 # 패드 누빔
        shade(Pt('tail_hook') & ((gx + gy) % 2 == 0), 0.8)
    elif item == 'tourniquet':
        st = Pt('strap_top', 'strap_bot', 'strap_end') & valid
        shade(st & (gx % 2 == 0), 0.92)                                                         # 나일론 결
        sw = st & ((np.abs(Z + 1.65) < 0.12) | (np.abs(Z - 1.65) < 0.12)) & ((gx + gy) % 3 != 0)
        col(sw, (70, 70, 72))                                                                   # 박음질
        shade(Pt('velcro') & (rng.random((TH, TW)) < 0.3), 0.85)
        shade(Pt('plate', 'clip', 'buckle') & (gy % 3 == 0), 0.92)                               # 성형 결
        shade(Pt('windlass') & ((np.floor(X / 0.5) % 2) == 0) & (X > 4.6) & (X < 12.6), 0.86)   # 막대 홈
        col(Pt('time_strip') & (gy % 3 == 0), (190, 190, 182))                                   # 빈 줄 (글자 없음)
        shade(Pt('tab') & (gx % 2 == 0), 0.92)
    elif item == 'hemostatic':
        br = Pt('barrel') & valid
        fill = br & (X > 0.9) & (X < 10.6)
        gr = rng.random((TH, TW))
        img[fill] = np.array((188, 172, 134)) + (gr[fill, None] - 0.5) * 22                    # 지혈 과립 (점점이)
        img[fill & (gr < 0.08)] = (166, 148, 110)
        for x0 in (3.6, 6.4, 9.2):
            col(br & (np.abs(X - x0) < 0.14), (70, 72, 74))                                    # 눈금 3칸 (숫자 없음)
        col(br & (X > 0.6) & (X < 10.8) & (np.abs(Z + 1.2) < 0.18) & (np.floor(X / 0.35) % 2 == 0), (120, 124, 126))  # 작은 눈금 줄
        shade(Pt('shoulder', 'nozzle') & (gy % 2 == 0), 0.96)
        shade(Pt('cap') & (np.floor(X / 0.3) % 2 == 0), 0.88)                                    # 캡 홈
        shade(Pt('thumb') & (np.abs(N[..., 2]) > 0.7) & ((gx + gy) % 4 == 0), 0.9)
    elif item == 'splint':
        cd = Pt('board', 'side_l', 'side_r') & valid
        shade(cd & (gx % 3 == 0), 0.94)                                                         # 골판지 결
        lng = np.abs(N[..., 1]) > 0.7
        hole_pat = (((X % 4.0) - 2.0) ** 2 + ((np.abs(Z) % 2.0) - 1.0) ** 2 < 0.16)
        col(Pt('board') & lng & hole_pat & (np.abs(Z) < 2.6) & (X > 1.5) & (X < 28.5), (60, 44, 28))   # 바람 구멍
        sd = Pt('side_l', 'side_r') & (np.abs(N[..., 0]) > 0.7)
        hp2 = (((X % 4.0) - 2.0) ** 2 + ((Y % 2.0) - 1.0) ** 2 < 0.16) & (Y > 0.8) & (Y < 4.0) & (X > 1.5) & (X < 28.5)
        col(sd & hp2, (60, 44, 28))
        col(Pt('board') & lng & (np.abs(np.abs(Z) - 2.9) < 0.1) & ((np.floor(X / 0.4) % 2) == 0), (110, 84, 52))  # 접는 선
        shade(Pt('foam', 'foam_side_l', 'foam_side_r') & (rng.random((TH, TW)) < 0.35), 0.88)
        vel = Pt(*[p for p in parts if p.startswith('strap')])
        shade(vel & (gy % 2 == 0), 0.85)
        col(Pt('strap1_hook', 'strap2_hook') & ((gx + gy) % 2 == 0), (70, 70, 72))
    elif item == 'alu_splint':
        cy = 2.8
        rr = np.hypot(Y - cy, X); ry = (Y - cy) / np.maximum(rr, 1e-3); rx = X / np.maximum(rr, 1e-3)
        ndot = N[..., 1] * ry + (-N[..., 2]) * rx
        pad = (Mt('alu_pad') | Mt('alu_hinge')) & valid
        inner = pad & (ndot < -0.5)
        img[inner] = np.array((72, 76, 82)) + px[inner, None] * 1.2                                # 안쪽 진회색
        side = pad & (np.abs(N[..., 0]) > 0.7)
        tb = b                                                                                    # 옆면 b = 두께 방향 (0 = 바깥)
        img[side & (tb > 0.6)] = (72, 76, 82)
        img[side & (tb > 0.4) & (tb <= 0.6)] = (190, 194, 198)                                    # 알루미늄 층 (은색)
        outer = pad & (ndot > 0.5)
        shade(outer & ((gx + 2 * gy) % 5 == 0), 0.93)                                             # 스펀지 오돌토돌
        shade(Pt('band') & (gx % 2 == 0), 0.88)
    img = np.clip(img, 0, 255)
    out = np.zeros((TH, TW, 4), np.uint8); out[..., :3] = img.astype(np.uint8); out[..., 3] = al.astype(np.uint8)
    return out

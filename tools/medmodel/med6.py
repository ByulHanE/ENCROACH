"""잠식 의료품 6종 모델 (요구 #304) — 잠식 자체 제작 (LR · 타르코프 파일 안 씀).

크기 기준: 실물 cm, 1 geo 단위 = 2.2cm (1인칭 팔 굵기 4단위 = 아래팔 약 9cm, 문서 잠식_회복도구_데이터_프롬프트.md §1-6).
좌표(cm): X = 물건 길이 방향, Y = 위, Z = 옆(+ = 왼쪽).  geo: gx = Z*S, gy = Y*S, gz = -X*S.
id: aseptic_bandage · army_bandage · tourniquet · hemostatic · splint · alu_splint
"""
import sys, math, json, os
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from geolib import Model, rbox, FACES

S = 1 / 2.2
OUT = '/tmp/med6'


def M(ident):
    m = Model('geometry.encroach_med_' + ident, S, 0.0, 0.0, 0.0)
    m.bone('root', None, (0, 0, 0))
    return m


def ring(m, bone, axis, C, r_out, t, w0, w1, n, mat, part, angs=None, faces=None):
    """axis(cm 'x'|'y'|'z') 둘레 n각 고리(판 n장). C = 중심(cm), w0..w1 = 축 방향 범위(cm, 중심 기준), angs = 쓸 판 번호(기본 전부).
    판 각도 a 는 geo 평면에서 잰 각."""
    cg = m.g(*C); L = 2 * r_out * math.tan(math.pi / n) * 1.03 * S; T = t * S
    for i in range(n):
        if angs is not None and i not in angs: continue
        a = (i + 0.5) * 2 * math.pi / n; ad = math.degrees(a)
        if axis == 'z':   # geo x 축
            rad = np.array([0, math.cos(a), math.sin(a)]); pc = cg + rad * (r_out - t / 2) * S
            pc[0] = (C[2] + (w0 + w1) / 2) * S; size = np.array([(w1 - w0) * S, T, L]); rot = [-ad, 0, 0]
        elif axis == 'x':  # geo z 축 (cm X 는 geo -z 라 범위 뒤집힘)
            rad = np.array([math.cos(a), math.sin(a), 0]); pc = cg + rad * (r_out - t / 2) * S
            pc[2] = -(C[0] + (w0 + w1) / 2) * S; size = np.array([L, T, (w1 - w0) * S]); rot = [0, 0, -(ad - 90)]
        else:              # geo y 축
            rad = np.array([math.cos(a), 0, math.sin(a)]); pc = cg + rad * (r_out - t / 2) * S
            pc[1] = (C[1] + (w0 + w1) / 2) * S; size = np.array([T, (w1 - w0) * S, L]); rot = [0, -ad, 0]
        m.cube_geo(bone, pc - size / 2, pc + size / 2, mat, part, faces or FACES, rot=rot, pivot=pc)


def smooth(d, L, pw=0.55):
    """끝에서 d 만큼 떨어진 곳의 부풀기 0..1 (끝 = 0, L 이상 = 1)."""
    return math.sin(min(max(d, 0.0) / L, 1.0) * math.pi / 2) ** pw


SOLID = os.environ.get('MED_SOLID') == '1'      # 검사용: 포장을 꽉 찬 덩어리로 (check_inside.py)


def shell_slice(m, bone, xa, xb, Yc, h, t, r, film, n, mat, part):
    """X 방향 조각 하나의 '속 빈' 둥근 사각 단면 (비닐 막 두께 film). 옆 판 2 + 위아래 판 2 + 모서리 호 4×n."""
    S_ = m.S; z0 = -xb * S_; z1 = -xa * S_; zc = (z0 + z1) / 2; lz = z1 - z0
    if h - r > 1e-3:
        for sz in (-1, 1):
            lo = np.array([sz * t * S_ - (film * S_ if sz > 0 else 0), (Yc - (h - r)) * S_, z0]); hi = lo + np.array([film * S_, 2 * (h - r) * S_, lz])
            m.cube_geo(bone, lo, hi, mat, part)
    if t - r > 1e-3:
        for sy in (-1, 1):
            yb = (Yc + sy * h) * S_
            lo = np.array([-(t - r) * S_, yb - (film * S_ if sy > 0 else 0), z0]); hi = lo + np.array([2 * (t - r) * S_, film * S_, lz])
            m.cube_geo(bone, lo, hi, mat, part)
    L = 2 * r * math.tan(math.radians(45.0 / n)) * 1.06 * S_
    for sz, sy, a0 in ((1, 1, 0), (-1, 1, 90), (-1, -1, 180), (1, -1, 270)):
        cx, cy = sz * (t - r) * S_, (Yc + sy * (h - r)) * S_
        for k in range(n):
            a = math.radians(a0 + (k + 0.5) * 90.0 / n)
            rad = np.array([math.cos(a), math.sin(a), 0]); pc = np.array([cx, cy, zc]) + rad * (r - film / 2) * S_
            size = np.array([L, film * S_, lz])
            m.cube_geo(bone, pc - size / 2, pc + size / 2, mat, part, rot=[0, 0, -(math.degrees(a) - 90)], pivot=pc)


def pillow(m, bones, X0, X1, Yc, H, T, taper, mat, part, nsl=None, n=5, yshrink=0.18, tmin=0.12, film=0.07, dmax=0.045):
    """베개 모양 포장: X 방향으로 썬 조각마다 단면이 둥근 상자(모서리 반지름 = 두께 반). 양 끝으로 갈수록 얇아짐.
    bones: [(x_from, bone_name)...] — 조각 가운데 X 가 x_from 이상이면 그 뼈 (뒤쪽 것이 이김)."""
    def prof(x):
        f = smooth(min(x - X0, X1 - x), taper)
        return T / 2 * max(f, tmin), H / 2 * (1 - yshrink * (1 - f))
    xs = [X0]; xa = X0; ta, ha = prof(X0)
    for x in np.linspace(X0, X1, 2400)[1:]:
        t_, h_ = prof(x)
        if x - xa >= 0.2 or abs(t_ - ta) > dmax or abs(h_ - ha) > dmax:
            xs.append(x); xa = x; ta, ha = t_, h_
    if X1 - xs[-1] > 1e-3: xs.append(X1)
    xs = np.array(xs); nsl = len(xs) - 1
    xcs = (xs[:-1] + xs[1:]) / 2
    ts = [prof(xc)[0] for xc in xcs]; hs = [prof(xc)[1] for xc in xcs]
    mid = (X0 + X1) / 2
    for i in range(nsl):
        xa, xb = xs[i], xs[i + 1]; xc = xcs[i]; t = ts[i]; h = hs[i]
        bn = [b for x0, b in bones if xc >= x0][-1]
        j = i - 1 if xc < mid else i + 1                     # 끝 쪽 이웃 (더 작은 고리)
        fl = film
        if 0 <= j < nsl: fl = max(film, ts[i] - ts[j] + 0.03, hs[i] - hs[j] + 0.03)   # 층 차이만큼 두껍게 → 끝에서 봐도 틈 없음
        if SOLID or t < fl * 2.2:
            rbox(m, bn, 'x', xa - 0.02, xb + 0.02, Yc - h, Yc + h, -t, t, t * 0.98, mat, part, n=n)
        else:
            shell_slice(m, bn, xa - 0.02, xb + 0.02, Yc, h, t, t * 0.98, fl, n, mat, part)


def spiral(m, bone, axis_c, r_in, pitch, t, w, turns, step_deg, mat, part, a_start=0.0, tail_bones=None, tail_n=0):
    """감긴 판 (cm Z 축 둘레 나선). 마지막 tail_n 장은 tail_bones 사슬 뼈에 (풀어지는 끝)."""
    cg = m.g(*axis_c); nseg = int(turns * 360 / step_deg)
    pts = []
    for k in range(nseg + 1):
        th = math.radians(a_start + k * step_deg)
        r = r_in + pitch * (k * step_deg) / 360.0
        pts.append((th, r))
    hinge = []
    for k in range(nseg):
        (t0, r0), (t1, r1) = pts[k], pts[k + 1]
        tc = (t0 + t1) / 2; rc = (r0 + r1) / 2
        L = math.hypot(r1 * math.cos(t1) - r0 * math.cos(t0), r1 * math.sin(t1) - r0 * math.sin(t0)) * 1.06
        rad = np.array([0, math.cos(tc), math.sin(tc)]); pc = cg + rad * (rc - t / 2) * S
        size = np.array([w * S, t * S, L * S])
        bn = bone
        j = k - (nseg - tail_n); per = max(1, tail_n // len(tail_bones)) if tail_bones else 1
        if tail_bones and j >= 0: bn = tail_bones[min(j // per, len(tail_bones) - 1)]
        if tail_bones and j >= 0 and bn not in m.bones:
            P0 = cg + np.array([0, math.cos(t0), math.sin(t0)]) * r0 * S
            bi = tail_bones.index(bn); m.bone(bn, tail_bones[bi - 1] if bi > 0 else bone, P0)
        m.cube_geo(bn, pc - size / 2, pc + size / 2, mat, part if not (tail_bones and j >= 0) else bn, FACES, rot=[-math.degrees(tc), 0, 0], pivot=pc)
    return pts


# ============================================================ ① 무균 붕대 (일반 출혈 · 1회)
def aseptic_bandage():
    """1회용 멸균 거즈 붕대: 작은 종이 · 비닐 포장(베개 모양, 가운데 불룩 · 양 끝 납작한 톱니 접착) 안의 흰 거즈 롤. 위 끝을 찢어 롤을 꺼내 감음.
    실물: 거즈 롤 폭 5cm · 지름 2.5cm, 포장 7.8 × 3.6 × 2.9cm. 롤은 포장 안쪽에서 떨어지게 (뚫고 나오지 않게 — check_aseptic · check_inside.py)."""
    m = M('aseptic_bandage')
    X0, X1, Yc, H, T, taper = ASEPTIC_PACK; R0, R1, RR = ASEPTIC_ROLL; XT = 5.3
    m.bone('pack', 'root', m.g(0, 0, 0))
    m.bone('pack_top', 'pack', m.g(XT, Yc, 0))
    pillow(m, [(-9, 'pack'), (XT, 'pack_top')], *ASEPTIC_PACK, 'paper', 'pack')
    rbox(m, 'pack', 'z', 0.0, X0 + 0.1, 0.25, H - 0.25, -0.11, 0.11, 0.24, 'paper_seal', 'seal', n=6)        # 아래 끝 톱니 접착
    rbox(m, 'pack_top', 'z', X1 - 0.1, X1 + 0.42, 0.25, H - 0.25, -0.11, 0.11, 0.24, 'paper_seal', 'seal', n=6)
    m.box('pack_top', X1 + 0.2, X1 + 0.42, H - 0.8, H - 0.55, -0.12, 0.12, 'paper_seal', 'notch')       # 찢는 홈
    m.bone('roll', 'root', m.g((R0 + R1) / 2, Yc, 0))
    m.tube('roll', R0, R1, Yc, 0.0, RR, 32, 'gauze', 'roll')
    m.tube('roll', R0 - 0.05, R0, Yc, 0.0, 0.2, 16, 'gauze_d', 'core')
    m.bone('tail', 'roll', m.g((R0 + R1) / 2, Yc - RR, 0))
    m.box('tail', R0, R1, Yc - RR - 0.05, Yc - RR, 0.0, 0.6, 'gauze', 'tail')
    return m, dict(name='무균 붕대', size='6.4 × 2.7 × 2.3 cm', note='손바닥 안 작은 1회용 포장 · 폭 4cm · 길이 약 75cm 거즈(아래팔 3바퀴) · 1회')


ASEPTIC_PACK = (0.42, 5.98, 1.35, 2.7, 2.3, 1.0)     # X0, X1, Yc, H, T, taper  (포장 6.4 × 2.7 × 2.3cm)
ASEPTIC_ROLL = (1.2, 5.2, 1.0)                        # 롤 X0, X1, 반지름 — 폭 4cm · 지름 2cm (거즈 0.05cm × 약 75cm = 아래팔 3바퀴)


def check_aseptic(margin=0.18):
    """롤 겉면 점이 모두 포장 안쪽(margin 이상)에 있는지. pillow 단면 = 둥근 사각(Y 반높이 h, Z 반두께 t, 모서리 반지름 ≈ t)."""
    X0, X1, Yc, H, T, taper = ASEPTIC_PACK; R0, R1, RR = ASEPTIC_ROLL
    worst = 9
    for x in np.linspace(R0, R1, 60):
        f = smooth(min(x - X0, X1 - x), taper); t = T / 2 * max(f, 0.12); h = H / 2 * (1 - 0.18 * (1 - f)); r = t * 0.98
        for a in np.linspace(0, 2 * math.pi, 72):
            y, z = RR * math.cos(a), RR * math.sin(a)
            # 둥근 사각 안쪽까지 거리
            qy, qz = abs(y) - (h - r), abs(z) - (t - r)
            out = math.hypot(max(qy, 0), max(qz, 0)) + min(max(qy, qz), 0) - r
            worst = min(worst, -out)
    return worst


# ============================================================ ② 군용 붕대 (일반 출혈 · 2회)
def army_bandage():
    """국방색 진공 포장 압박 붕대: 네 변을 붙인 납작 포장(둥근 모서리 테두리 + 가운데 불룩), 찢는 홈 2 · 점선.
    안: 카키 탄력 붕대 롤 + 흰 거즈 패드 + 회색 압박 고리. 실물: 포장 12 × 8.5 × 2.6cm, 붕대 폭 10cm."""
    m = M('army_bandage')
    m.bone('pack', 'root', m.g(0, 0, 0))
    m.bone('pack_top', 'pack', m.g(9.6, 4.25, 0))
    rbox(m, 'pack', 'z', 0.0, 9.62, 0.0, 8.5, -0.12, 0.12, 0.7, 'olive_seal', 'seal', n=5)            # 네 변 접착 테두리
    rbox(m, 'pack_top', 'z', 9.58, 12.0, 0.0, 8.5, -0.12, 0.12, 0.7, 'olive_seal', 'seal', n=5)
    pillow(m, [(-9, 'pack'), (9.6, 'pack_top')], 0.7, 11.3, 4.25, 7.2, 2.6, 1.5, 'olive', 'pack', yshrink=0.05)   # 가운데 불룩 · 둥근 옆
    m.bone('roll', 'root', m.g(5.5, 4.2, 0))
    rbox(m, 'roll', 'x', 1.7, 9.5, 2.4, 6.0, -0.92, 0.92, 0.9, 'khaki', 'roll', n=5)
    rbox(m, 'roll', 'x', 1.8, 9.4, 6.0, 6.55, -0.85, 0.85, 0.25, 'pad', 'pad', n=3)
    rbox(m, 'roll', 'z', 4.6, 6.4, 6.55, 7.1, -0.7, 0.7, 0.25, 'bar', 'bar', n=5)
    rbox(m, 'roll', 'z', 5.05, 5.95, 7.1, 7.4, -0.3, 0.3, 0.12, 'bar', 'bar_hook', n=3)
    m.bone('tail', 'roll', m.g(5.5, 2.4, 0.9))
    m.box('tail', 1.9, 9.3, 2.4, 2.5, 0.45, 0.95, 'khaki', 'tail')
    m.box('tail', 1.9, 9.3, 2.4, 2.52, 0.72, 0.95, 'velcro_k', 'tail_hook')
    return m, dict(name='군용 붕대', size='12.0 × 8.5 × 2.6 cm', note='국방색 진공 포장(네 변 접착 · 가운데 불룩) · 압박 고리 달린 탄력 붕대 + 패드 · 2회')


# ============================================================ ③ 회전식 지혈대 (과다 출혈 · 팔다리 · 1회)
def tourniquet():
    """접어 넣은 상태(눕혀 놓음, 막대가 위): 검은 나일론 띠 고리(폭 3.8, 둥근 끝) + 둥근 받침판 + 돌림 막대(양 끝 넓어짐)
    + 삼각 걸쇠 2(갈고리 홈에 막대 끝이 걸림) + 끝 버클 + 빨간 당김 탭 + 흰 시간 띠. 실물: 접은 길이 19 · 폭 3.8 · 두께 3.4cm."""
    m = M('tourniquet')
    m.bone('band', 'root', m.g(9.0, 0, 0))
    Z0, Z1 = -1.9, 1.9
    rbox(m, 'band', 'x', 1.3, 16.7, 1.1, 1.45, Z0, Z1, 0.17, 'strap', 'strap_top', n=3)
    rbox(m, 'band', 'x', 1.3, 16.7, -1.45, -1.1, Z0, Z1, 0.17, 'strap', 'strap_bot', n=3)
    m.box('band', 1.3, 16.0, -1.1, -0.95, Z0 + 0.3, Z1 - 0.3, 'velcro', 'velcro')
    ring(m, 'band', 'z', (16.7, 0, 0), 1.45, 0.35, Z0, Z1, 48, 'strap', 'strap_end', angs=list(range(24, 48)))
    ring(m, 'band', 'z', (1.3, 0, 0), 1.45, 0.35, Z0, Z1, 48, 'strap', 'strap_end', angs=list(range(0, 24)))
    rbox(m, 'band', 'y', 4.8, 13.2, 1.45, 1.8, -2.15, 2.15, 0.9, 'plate', 'plate', n=5)              # 받침판 (둥근 모서리)
    rbox(m, 'band', 'y', 5.4, 8.2, 1.8, 1.84, -1.6, 1.6, 0.3, 'white', 'time_strip', n=3)
    m.bone('clip', 'band', m.g(13.0, 1.8, 0))
    hook = [(12.7, 1.8), (14.9, 1.8), (14.95, 3.25), (14.6, 3.7), (13.4, 3.75), (12.95, 3.45), (13.05, 3.15), (13.55, 3.05),
            (14.25, 3.0), (14.3, 2.15), (12.7, 2.05)]
    for zc in (-1.8, 1.8):
        m.loft_solid('clip', 'clip_%s' % ('r' if zc < 0 else 'l'), hook, zc=zc, wz=0.3, r=0.25, step=0.08, mat='plate', part='clip', n=3, dmax=0.04, hmin=0.04)
    rbox(m, 'clip', 'x', 12.7, 14.9, 1.8, 2.05, -1.8, 1.8, 0.1, 'plate', 'clip', n=3)
    m.bone('windlass', 'band', m.g(8.6, 2.45, 0))
    rod = [(3.6, 2.0), (3.95, 1.92), (4.6, 2.08), (12.6, 2.08), (13.25, 1.92), (13.6, 2.0), (13.6, 2.9), (13.25, 2.98), (12.6, 2.82),
           (4.6, 2.82), (3.95, 2.98), (3.6, 2.9)]
    m.loft_solid('windlass', 'rod', rod, zc=0.0, wz=0.45, r=0.3, step=0.08, mat='rod', part='windlass', n=4, dmax=0.03, hmin=0.04)
    m.bone('buckle', 'band', m.g(0.6, 0, 0))
    rbox(m, 'buckle', 'x', 0.0, 1.2, -1.8, 1.8, -2.25, 2.25, 0.55, 'plate', 'buckle', n=5)
    m.box('buckle', 0.3, 0.9, 1.75, 1.82, -1.5, 1.5, 'hole', 'buckle_slot')
    m.bone('tab', 'band', m.g(16.7, -1.3, 0))
    rbox(m, 'tab', 'y', 16.5, 19.0, -1.75, -1.45, -1.55, 1.55, 0.9, 'tab_red', 'tab', n=5)
    return m, dict(name='회전식 지혈대', size='19.0 × 5.2 × 4.5 cm (접은 상태)', note='검은 띠 고리 + 돌림 막대 + 삼각 걸쇠 + 빨간 당김 탭 · 팔다리 전용 · 1회')


# ============================================================ ④ 지혈 과립 주입기 (과다 출혈 · 어디나 · 3회)
def hemostatic():
    """투명한 흰 플라스틱 주입기: 16각 몸통 안 베이지 지혈 과립, 둥근 손가락 걸이, 십자 밀대 + 둥근 엄지 판, 매끈하게 좁아지는 어깨 · 주둥이, 빨간 홈 캡.
    실물: 전체 20.8cm, 몸통 지름 2.5cm."""
    m = M('hemostatic')
    m.bone('body', 'root', m.g(5.5, 0, 0))
    m.tube('body', 0.5, 11.0, 0.0, 0.0, 1.25, 32, 'barrel', 'barrel')
    nsh = 12
    for k in range(nsh):                                                                           # 어깨: 1.25 → 0.55 매끄럽게
        x0 = 11.0 + 0.9 * k / nsh; x1 = 11.0 + 0.9 * (k + 1) / nsh; u = (k + 0.5) / nsh
        r = 0.55 + 0.7 * (0.5 + 0.5 * math.cos(math.pi * u))
        m.tube('body', x0 - 0.01, x1 + 0.01, 0.0, 0.0, r, 32, 'barrel', 'shoulder')
    m.tube('body', 11.9, 14.0, 0.0, 0.0, 0.55, 24, 'barrel', 'nozzle')
    m.tube('body', 14.0, 14.2, 0.0, 0.0, 0.45, 24, 'barrel', 'nozzle')
    m.tube('body', 0.3, 0.75, 0.0, 0.0, 1.38, 32, 'barrel_d', 'collar')
    rbox(m, 'body', 'x', 0.0, 0.45, -2.6, 2.6, -0.9, 0.9, 0.88, 'barrel_d', 'flange', n=3)
    m.bone('cap', 'body', m.g(13.0, 0, 0))
    m.tube('cap', 12.6, 15.0, 0.0, 0.0, 0.82, 24, 'cap_red', 'cap')
    m.tube('cap', 15.0, 15.2, 0.0, 0.0, 0.7, 24, 'cap_red', 'cap_top')
    m.bone('plunger', 'body', m.g(0.0, 0, 0))
    rbox(m, 'plunger', 'x', -5.0, 0.6, -0.95, 0.95, -0.1, 0.1, 0.05, 'plunger', 'rod', n=3)
    rbox(m, 'plunger', 'x', -5.0, 0.6, -0.1, 0.1, -0.95, 0.95, 0.05, 'plunger', 'rod', n=3)
    m.tube('plunger', -5.55, -5.0, 0.0, 0.0, 1.5, 32, 'plunger', 'thumb')
    m.tube('plunger', 0.6, 1.0, 0.0, 0.0, 1.16, 32, 'rubber', 'stopper')
    return m, dict(name='지혈 과립 주입기', size='20.8 × 5.2 × 3.0 cm', note='투명 몸통 안 지혈 과립 · 눈금 3칸 = 3회 · 몸통 · 팔다리 모두')


# ============================================================ ⑤ 고정 부목 (골절 · 1회)
def splint():
    """접이식 골판지 부목: 둥근 모서리 가운데 판 + 양옆 날개(접는 선에서 살짝 벌어지게 세움 → U자 홈), 접힌 주름, 안쪽 회색 스펀지, 찍찍이 띠 2, 바람 구멍.
    실물: 길이 30cm, 펼친 폭 15cm (가운데 6 + 날개 4.5 ×2), 두께 0.5cm."""
    m = M('splint')
    m.bone('board', 'root', m.g(15, 0, 0))
    rbox(m, 'board', 'y', 0, 30, 0.0, 0.5, -3.0, 3.0, 1.0, 'card', 'board', n=5)
    rbox(m, 'board', 'x', 1.0, 29.0, 0.5, 0.78, -2.6, 2.6, 0.14, 'foam', 'foam', n=3)
    for sg in (1, -1):
        m.tube('board', 0.6, 29.4, 0.3, 3.0 * sg, 0.3, 16, 'card', 'crease')                          # 접힌 주름
    for side, sg in (('side_l', 1), ('side_r', -1)):
        m.bone(side, 'board', m.g(15, 0.3, 3.0 * sg), rot=[0, 0, -10 * sg])                           # 10° 벌어진 U
        z0, z1 = (3.0, 3.5) if sg > 0 else (-3.5, -3.0)
        rbox(m, side, 'z', 0, 30, 0.1, 4.6, z0, z1, 1.0, 'card', side, n=5)
        fz0, fz1 = (z0 - 0.22, z0) if sg > 0 else (z1, z1 + 0.22)
        rbox(m, side, 'x', 1.0, 29.0, 0.8, 4.2, fz0, fz1, 0.1, 'foam', 'foam_' + side, n=3)
        for k, x0 in enumerate((5.0, 22.0)):
            sz0, sz1 = (z1, z1 + 0.22) if sg > 0 else (z0 - 0.22, z0)
            rbox(m, side, 'z', x0, x0 + 3.0, -0.25, 4.75, sz0, sz1, 0.2, 'velcro', 'strap%d_%s' % (k + 1, side[-1]), n=3)
    for k, x0 in enumerate((5.0, 22.0)):
        b = 'strap%d' % (k + 1)
        m.bone(b, 'board', m.g(x0 + 1.5, 0, 0))
        rbox(m, b, 'x', x0, x0 + 3.0, -0.25, 0.0, -3.65, 3.65, 0.1, 'velcro', b, n=3)
        bt = b + '_top'
        m.bone(bt, 'side_l', m.g(x0 + 1.5, 4.75, 3.5))                                              # 접혀 넘어온 끝 (왼 날개 따라감)
        rbox(m, bt, 'z', x0, x0 + 3.0, 4.75, 5.0, 1.0, 3.72, 0.1, 'velcro', b + '_fold', n=3)
        m.box(bt, x0 + 0.25, x0 + 2.75, 5.0, 5.04, 1.2, 3.5, 'velcro_k', b + '_hook')
    return m, dict(name='고정 부목', size='30.0 × 5.0 × 8.6 cm (세운 상태) · 펼치면 폭 15', note='골판지 접이식 U자 부목 + 스펀지 + 찍찍이 띠 2 · 1회')


# ============================================================ ⑥ 알루미늄 부목 (골절 · 3회)
def alu_splint():
    """3회용 작은 알루미늄 심 · 스펀지 부목: 폭 7.5cm 나선 두루마리(겉 주황 스펀지 · 속 진회색 · 가운데 은색 알루미늄 층) + 고정 고무줄 2
    + 바깥 끝 6토막(토막마다 곧은 판 1장 + 이음매 둥근 경첩 → 펴도 한 줄로 이어짐). 실물: 말린 지름 약 5.5 · 폭 7.5cm, 두께 0.4cm (펴면 약 30cm)."""
    m = M('alu_splint')
    C = (0, 2.8, 0)
    m.bone('roll', 'root', m.g(*C))
    STEP = 6; W = 7.5; TH = 0.4; PITCH = 0.42; R_IN = 1.55; TURNS = 2.35; A0 = 40
    pts = spiral(m, 'roll', C, R_IN, PITCH, TH, W, TURNS, STEP, 'alu_pad', 'spiral', a_start=A0)
    cg = m.g(*C)
    # 바깥 끝 6토막: 나선을 15° 씩 이어 가며 곧은 판 (경첩 = 토막 시작점, 펼 때 각 토막 +15°)
    NT, DA = 6, 15.0
    prev = 'roll'; ang = A0 + TURNS * 360.0
    def at(a_deg):
        r = R_IN + PITCH * (a_deg - A0) / 360.0; t = math.radians(a_deg)
        return t, r, cg + np.array([0, math.cos(t), math.sin(t)]) * r * S
    for k in range(NT):
        t0, r0, P0 = at(ang); t1, r1, P1 = at(ang + DA)
        b = 'seg%d' % (k + 1)
        m.bone(b, prev, P0); prev = b
        tc = (t0 + t1) / 2; nrm = np.array([0, math.cos(tc), math.sin(tc)])
        L = float(np.linalg.norm(P1 - P0)) / S
        pc = (P0 + P1) / 2 - nrm * (TH / 2) * S
        size = np.array([W * S, TH * S, (L + 0.06) * S])
        m.cube_geo(b, pc - size / 2, pc + size / 2, 'alu_pad', b, FACES, rot=[-math.degrees(tc), 0, 0], pivot=pc)
        hc = P0 - np.array([0, math.cos(t0), math.sin(t0)]) * (TH / 2) * S                       # 이음매 둥근 경첩 (틈 메움)
        Xh, Yh = -hc[2] / S, hc[1] / S
        m.ltube(b, Xh, Yh, -W / 2, W / 2, TH / 2, 12, 'alu_hinge', b + '_hinge')
        ang += DA
    # 고무줄 2: 나선 마지막 바퀴를 바깥에서 감쌈
    for zc in (-2.2, 2.2):
        for k in range(len(pts) - 1 - int(330 / STEP), len(pts) - 1):
            (t0, r0), (t1, r1) = pts[k], pts[k + 1]
            tc = (t0 + t1) / 2; rc = (r0 + r1) / 2 + 0.08
            L = rc * math.radians(STEP) * 1.12
            rad = np.array([0, math.cos(tc), math.sin(tc)]); pc = cg + rad * rc * S; pc[0] = zc * S
            size = np.array([0.7 * S, 0.12 * S, L * S])
            m.cube_geo('roll', pc - size / 2, pc + size / 2, 'band', 'band', FACES, rot=[-math.degrees(tc), 0, 0], pivot=pc)
    return m, dict(name='알루미늄 부목', size='5.6 × 5.6 × 7.5 cm (말린 상태) · 펴면 약 30cm', note='작은 주황 스펀지 · 알루미늄 심 나선 두루마리 + 고무줄 2 · 끝 6토막 풀림 · 3회')


ITEMS = dict(aseptic_bandage=aseptic_bandage, army_bandage=army_bandage, tourniquet=tourniquet,
             hemostatic=hemostatic, splint=splint, alu_splint=alu_splint)

if __name__ == '__main__':
    import pickle
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from paint_med import paint
    from PIL import Image
    os.makedirs(OUT, exist_ok=True)
    ids = sys.argv[1:] or list(ITEMS)
    info = {}
    for i in ids:
        m, meta = ITEMS[i]()
        for TW in (128, 256, 512, 1024):
            try: D = m.layout(TW, TW, D=8, small_px=1, tiny_shared=False); break
            except TypeError: continue
        n = m.export(f'{OUT}/{i}_geo.json', {'identifier': 'geometry.encroach_med_' + i})
        tex = paint(m.maps, i)
        Image.fromarray(tex, 'RGBA').save(f'{OUT}/{i}_tex.png')
        meta.update(cubes=n, tex=TW, D=D); info[i] = meta
        print(i, 'cubes', n, 'tex', TW, 'D', D)
    json.dump(info, open(f'{OUT}/info.json', 'w'), ensure_ascii=False, indent=1)

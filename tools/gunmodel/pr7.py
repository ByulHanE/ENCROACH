"""철관 저격총 PR-7 — 4차 (12/11): 녹슨 바퀴가 주워 고친 군용 볼트액션 저격총. 콘셉트(tools/gundocs/pr7v4_concept.py) 그대로.
치수 · 곡선은 tools/gundocs/pr7v4_design.py 하나로 그림과 같이 씀. cm 설계 (X: 개머리 끝 0 → 총구, Y: 위, Z: 왼쪽 +).
마감: 나무 가장자리는 계단 없이 '외곽선을 따라 기운 둥근 막대(알약 단면)' + 안쪽 채움 — 옆 · 앞에서 모두 둥글고 매끈하게."""
import sys, math
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
sys.path.insert(0, __file__.rsplit('/', 2)[0] + '/gundocs')
from geolib import Model
import pr7v4_design as DZ
from pr7v3_design import curve

AX = DZ.AX                                     # 총열 축 높이 13.0
SC_Y = DZ.SY                                   # 조준경 축 높이 18.4
LOD_SKIP = {'screw', 'cap_hinge', 'buckle', 'strap', 'swivel_ring', 'bullet', 'case', 'head', 'arm', 'trigger', 'bolt_body', 'sight_hood', 'weld', 'bipod_foot'}

def build(lod=False):
    m = Model('geometry.pr7' + ('_lod' if lod else ''), S=0.47, Z0=27.8, Y0=10.75, YB=13.0, lod=lod, lod_skip=LOD_SKIP)
    g = m.g
    # ---------------- 뼈대
    GX, GY = 38.6, 10.4                                   # 오른손 (개머리 손목 · 방아쇠 뒤)
    LX = 68.0                                             # 왼손 (앞손잡이)
    m.bone_cm('root', None, GX, GY)
    m.bone_cm('mag_and_lefthand', 'root', LX, 10.4)
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 8)); m.bone('lefthand_pos', 'lefthand', (0, 8, 8))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', LX, 10.4)
    m.bone_cm('magazine', 'mag_and_bullet', LX, 10.4)
    m.bone_cm('mag_standard', 'magazine', LX, 10.4)            # 단발: 탄창 없음 (빈 뼈)
    m.bone_cm('bullet_in_mag', 'magazine', LX, 10.4)           # 재장전 때 왼손이 집는 한 발
    m.bone_cm('gun_and_righthand', 'root', GX, GY)
    m.bone('righthand', 'gun_and_righthand', (6, 19, 8)); m.bone('righthand_pos', 'righthand', (0, 8, 8))
    m.bone_cm('pr7', 'gun_and_righthand', GX, GY)
    for n in ['stock', 'receiver', 'barrel', 'forestock', 'scope', 'sling', 'sights']:
        m.bone_cm(n, 'pr7', GX, AX)
    m.bone_cm('muzzle_default', 'pr7', 107.4, AX)
    m.bone_cm('trigger', 'pr7', 39.0, 9.4)
    m.bone_cm('bipod', 'pr7', DZ.BIPOD_PIVOT[0], DZ.BIPOD_PIVOT[1])     # 양각대 (접기 · 펴기)
    m.bone_cm('bolt', 'pr7', 34.0, AX)                        # 노리쇠 (뒤로 당김)
    m.bone_cm('bolt_rotate', 'bolt', 34.0, AX)                # 손잡이 들어 올림 (축 = 노리쇠)
    m.bone_cm('bullet_in_barrel', 'pr7', 50.0, AX)
    m.bone_cm('cap_rear', 'scope', 35.2, SC_Y + 1.85)         # 접이식 렌즈 덮개 (위 경첩)
    m.bone_cm('cap_front', 'scope', 70.85, SC_Y + 2.1)
    m.bone_cm('constraint', 'pr7', GX, 16.5)
    m.bone_cm('positioning2', 'pr7', 114.0, AX)
    m.bone_cm('muzzle_pos', 'positioning2', 108.0, AX)
    m.bone_cm('muzzle_flash', 'positioning2', 114.6, AX)
    m.bone('shell', 'positioning2', g(47.0, AX + 0.7, -1.2))
    m.bone_cm('scope_pos', 'positioning2', 36.0, SC_Y)
    m.bone_cm('additional_magazine', 'root', LX, 10.4)
    eye = g(0, SC_Y, 0); eye[2] = g(35.4, 0)[2] + 4.5          # 눈 = 접안렌즈 뒤 약 9.5cm
    m.bone('camera', None, eye + np.array([3.4, 1.4, 0]))
    m.bone('view', None, (0, 0, 0))
    m.bone('idle_view', 'view', eye + np.array([4.6, 3.0, 8.0]))                 # 조준경이 화면을 가리지 않게 뒤 · 오른쪽 · 위로
    m.bone('iron_view', 'view', eye)
    m.bone('refit_view', 'view', (26, 10.5, 2.0), rot=[0, 89.9, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(GX - 0.3, GY))
    m.bone('fixed', 'positioning', g(56, 11.0) + np.array([1.2, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(56, 1.0))
    m.cube_geo('lefthand_pos', np.array([-7, 8, 6]), np.array([-4, 20, 10]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, 6]), np.array([7, 20, 10]), 'arm', 'arm')

    # ================= 4차 (12/11) — 갱단 개조 군용 저격총
    def simplify(pts, eps=0.025):
        """Douglas-Peucker: 거의 곧은 점들은 합침 (막대 수 줄이기)."""
        pts = list(pts)
        if len(pts) < 3: return pts
        a_, b_ = np.array(pts[0]), np.array(pts[-1]); ab = b_ - a_; L = np.linalg.norm(ab) + 1e-9
        dmax, k = 0.0, 0
        for i in range(1, len(pts) - 1):
            p = np.array(pts[i]); dd = abs(ab[0] * (p[1] - a_[1]) - ab[1] * (p[0] - a_[0])) / L
            if dd > dmax: dmax, k = dd, i
        if dmax > eps: return simplify(pts[:k + 1], eps)[:-1] + simplify(pts[k:], eps)
        return [pts[0], pts[-1]]
    import cv2
    RS = 40.0                                                   # 래스터 해상도 (px/cm) — 안쪽 외곽선 깨끗하게
    def raster(poly):
        xs_ = [p[0] for p in poly]; ys_ = [p[1] for p in poly]
        ox, oy = min(xs_) - 2, min(ys_) - 2
        W_ = int((max(xs_) - ox + 2) * RS); H_ = int((max(ys_) - oy + 2) * RS)
        msk = np.zeros((H_, W_), np.uint8)
        pts_ = np.array([((x - ox) * RS * 16, (H_ - (y - oy) * RS) * 16) for x, y in poly], np.int32)
        cv2.fillPoly(msk, [pts_], 255, cv2.LINE_AA, 4)
        dt = cv2.distanceTransform((msk > 127).astype(np.uint8), cv2.DIST_L2, 5) / RS
        return dt, ox, oy, H_
    def inset_rings(poly, dist, smooth=0.45, step=0.7):
        """외곽선을 안쪽으로 dist 만큼 (래스터 거리 변환 → 윤곽선). 뾰족한 모서리는 smooth(cm) 반지름으로 둥글게,
        점 간격은 step(cm) 으로 고르게 — 이음마다 꺾이는 각이 작아져 틈 · 삐죽 튀어나옴이 없음."""
        dt, ox, oy, H_ = raster(poly)
        m_ = (dt > dist).astype(np.float32)
        k_ = int(smooth * RS) * 2 + 1
        m_ = (cv2.GaussianBlur(m_, (k_, k_), 0) > 0.5).astype(np.uint8) if k_ > 3 else m_.astype(np.uint8)
        cs, _ = cv2.findContours(m_, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_NONE)
        rings = []
        for c_ in cs:
            if len(c_) < 16: continue
            pts_ = np.array([(ox + (pt[0][0] + 0.5) / RS, oy + (H_ - pt[0][1] - 0.5) / RS) for pt in c_])
            seglen = np.linalg.norm(np.diff(np.vstack([pts_, pts_[:1]]), axis=0), axis=1)
            cum = np.concatenate([[0], np.cumsum(seglen)]); tot = cum[-1]
            nseg = max(6, int(round(tot / step)))
            tt = np.linspace(0, tot, nseg, endpoint=False)
            closed_ = np.vstack([pts_, pts_[:1]])
            res = np.stack([np.interp(tt, cum, closed_[:, 0]), np.interp(tt, cum, closed_[:, 1])], 1)
            res = (np.roll(res, 1, 0) + 2 * res + np.roll(res, -1, 0)) / 4
            ring = [tuple(p_) for p_ in res]
            k2 = int(np.argmax([math.hypot(p_[0] - ring[0][0], p_[1] - ring[0][1]) for p_ in ring]))
            eps_ = 0.15 if lod else 0.035
            ring = simplify(ring[:k2 + 1], eps_)[:-1] + simplify(ring[k2:] + [ring[0]], eps_)[:-1]
            rings.append(ring)
        return rings
    seg_id = [0]
    def pill_edges(parent, pts, r, hw_fn, mat, part, n=2, step=0.3, smooth=0.45):
        """외곽선을 따라 기운 알약 단면 막대 — 계단 없는 매끈한 가장자리. 막대 중심선은 외곽선에서 r 안쪽.
        막대 끝은 꺾인 각만큼(r·tan(θ/2)) 늘려 이음 틈을 메움 (볼록한 곳은 바깥 모서리까지, 오목한 곳은 안쪽으로 겹침)."""
        for ring in inset_rings(pts, r, smooth=smooth, step=(step * 2.5 if lod else step)):
            P_ = [np.array(p_) for p_ in ring]; n_ = len(P_)
            def ext(i):
                a_ = P_[i] - P_[i - 1]; b_ = P_[(i + 1) % n_] - P_[i]
                la, lb = np.linalg.norm(a_) + 1e-9, np.linalg.norm(b_) + 1e-9
                th_ = math.acos(max(-1.0, min(1.0, float(np.dot(a_, b_) / (la * lb)))))
                return r * math.tan(min(th_, 1.4) / 2) + 0.015
            ex = [ext(i) for i in range(n_)]
            for i in range(n_):
                p, q = P_[i], P_[(i + 1) % n_]
                d2 = q - p; L0 = float(np.linalg.norm(d2))
                if L0 < 0.03: continue
                u_ = d2 / L0
                p = p - u_ * ex[i]; q = q + u_ * ex[(i + 1) % n_]; L = L0 + ex[i] + ex[(i + 1) % n_]
                gp = g(p[0], p[1], 0); gq = g(q[0], q[1], 0); d = gq - gp
                nm = f'{part}_e{seg_id[0]}'; seg_id[0] += 1
                m.bone(nm, parent, gp, [math.degrees(math.atan2(-d[1], -d[2])), 0, 0])
                hw = hw_fn((P_[i][0] + P_[(i + 1) % n_][0]) / 2, (P_[i][1] + P_[(i + 1) % n_][1]) / 2)
                m.rbox(nm, 'x', p[0], p[0] + L, p[1] - r, p[1] + r, -hw, hw, min(r, hw) * 0.98, mat, part, n=(1 if lod else n))
    def core_fill(parent, pts, dist, hw_fn, mat, part, tol=0.25):
        """안쪽 채움: 외곽선 dist 안쪽 영역을 X 방향 상자로 (가장자리 막대 밑에 숨음)."""
        dt, ox, oy, H_ = raster(pts)
        m_ = dt > dist
        cols = []
        for cx_ in range(0, m_.shape[1], 2):
            col = np.where(m_[:, cx_])[0]
            if len(col) == 0: cols.append(None); continue
            # 한 열에 여러 구간이면 가장 큰 구간만 (개머리는 한 덩어리)
            br_ = np.split(col, np.where(np.diff(col) > 1)[0] + 1); seg = max(br_, key=len)
            cols.append((oy + (H_ - seg[-1] - 1) / RS, oy + (H_ - seg[0]) / RS))
        i = 0
        while i < len(cols):
            if cols[i] is None: i += 1; continue
            j = i
            while j + 1 < len(cols) and cols[j + 1] is not None and abs(cols[j + 1][0] - cols[i][0]) < tol and abs(cols[j + 1][1] - cols[i][1]) < tol and (j + 1 - i) * 2 / RS < 8: j += 1
            x0_ = ox + i * 2 / RS; x1_ = ox + (j + 1) * 2 / RS
            y0_ = max(c_[0] for c_ in cols[i:j + 1]); y1_ = min(c_[1] for c_ in cols[i:j + 1])
            if y1_ - y0_ > 0.05 and x1_ - x0_ > 0.04:
                hw = hw_fn((x0_ + x1_) / 2, (y0_ + y1_) / 2) - 0.01
                m.box(parent, x0_ - 0.02, x1_ + 0.02, y0_, y1_, -hw, hw, mat, part)
            i = j + 1
    def hw_stock(x, y):
        if 29.0 < x < 41.0 and y < 9.4: return DZ.GRIP_HW
        return DZ.stock_hw(x)
    ST = 'stock'
    RW = 0.95                                                   # 나무 가장자리 둥글기 (cm)
    so = DZ.stock_outline(14)
    if lod:
        core_fill(ST, so, 0.0, hw_stock, 'wood', 'stock', tol=0.5)
    else:
        pill_edges(ST, so, RW, hw_stock, 'wood', 'stock')
        core_fill(ST, so, RW + 0.12, hw_stock, 'wood', 'stock', tol=0.22)
    # 총열 덮개 (나무, 둥근 윗면)
    F = 'forestock'
    hg = curve(DZ.HANDGUARD, 8)
    if lod:
        core_fill(F, hg, 0.0, lambda x, y: DZ.HANDGUARD_HW, 'wood', 'handguard', tol=0.5)
    else:
        pill_edges(F, hg, 0.62, lambda x, y: DZ.HANDGUARD_HW, 'wood', 'handguard')
        core_fill(F, hg, 0.74, lambda x, y: DZ.HANDGUARD_HW, 'wood', 'handguard', tol=0.2)
    # 쇠 개머리판 (뒤 곡선 따라)
    bb = curve(DZ.BUTT_BACK, 10)
    plate = [(x - DZ.BUTTPLATE, y) for x, y in bb] + [(x + 0.05, y) for x, y in bb[::-1]]
    if lod: m.box(ST, 0.75, 1.35, 2.15, 14.35, -1.95, 1.95, 'steel', 'buttplate')
    else: pill_edges(ST, plate, 0.19, lambda x, y: 1.97, 'steel', 'buttplate', n=2, smooth=0.04)
    # 가죽 볼 받침 (끈으로 묶음 — 끈은 텍스처)
    x0, x1, y0, y1 = DZ.CHEEK_PAD
    cpo = curve([(x0, y0), (x0 - 0.2, 14.2), (x0 + 0.6, DZ.CHEEK_TOP), (x1 - 0.6, DZ.CHEEK_TOP), (x1 + 0.2, 14.0), (x1, y0)], 4)
    if lod: m.box(ST, x0, x1, y0, DZ.CHEEK_TOP, -2.07, 2.07, 'leather', 'cheek')
    else:
        pill_edges(ST, cpo + [(x0, y0)], 0.55, lambda x, y: hw_stock(x, y) + 0.12, 'leather', 'cheek', n=2)
        core_fill(ST, cpo + [(x0, y0)], 0.62, lambda x, y: hw_stock(x, y) + 0.12, 'leather', 'cheek', tol=0.3)
    # 쇠 띠 · 앞 코 쇠
    for k, (b0, b1) in enumerate(DZ.BANDS):
        m.rbox(F, 'x', b0, b1, 9.12, AX + 1.74, -1.72, 1.72, 0.85, 'steel', 'band', n=3)
    n0, n1 = DZ.NOSE_CAP
    m.rbox(F, 'x', n0, n1, 9.42, 12.37, -1.56, 1.56, 0.7, 'steel', 'nosecap', n=3)
    # 탄창 바닥 (용접해 막음) · 방아쇠울 · 방아쇠
    m.rbox('receiver', 'x', 41.0, 50.0, 8.35, 9.6, -1.02, 1.02, 0.35, 'steel', 'magbox', n=2)
    gp = curve(DZ.GUARD, 3)
    for i in range(len(gp) - 1):
        m.rod('receiver', f'guard{i}', gp[i], gp[i + 1], 0, 0.21, 8, 'steel', 'guard')
    tp = curve(DZ.TRIGGER, 3)
    for i in range(len(tp) - 1):
        m.rod('trigger', f'trig{i}', tp[i], tp[i + 1], 0, 0.15, 8, 'bolt', 'trigger')
    # 멜빵 고리 (개머리 아래 · 앞 쇠 띠 아래)
    for (sx, sy), nm in ((DZ.SWIVEL_R, 'r'), (DZ.SWIVEL_F, 'f')):
        par = ST if nm == 'r' else F
        m.rbox(par, 'y', sx - 0.3, sx + 0.3, sy - 0.15, sy + 0.5, -0.25, 0.25, 0.2, 'steel', 'swivel', n=1)
        for k in range(8):
            a0 = math.radians(k * 45); a1 = math.radians(k * 45 + 45)
            m.rod(par, f'sring{nm}{k}', (sx + 0.52 * math.cos(a0), sy - 0.55 + 0.45 * math.sin(a0)), (sx + 0.52 * math.cos(a1), sy - 0.55 + 0.45 * math.sin(a1)), 0, 0.09, 6, 'steel', 'swivel_ring')

    # ---------------- 리시버 · 노리쇠
    R = 'receiver'
    for (x0, x1, r0, r1) in DZ.RECEIVER:
        nst = 1 if abs(r1 - r0) < 0.01 else 3
        for k in range(nst):
            a_ = x0 + (x1 - x0) * k / nst; b_ = x0 + (x1 - x0) * (k + 1) / nst
            m.tube(R, a_, b_, AX, 0, r0 + (r1 - r0) * (k + 0.5) / nst, 32, 'steel', 'receiver', caps=(k == 0, k == nst - 1))
    x0, x1, y0, y1 = DZ.MOUNT
    m.rbox(R, 'x', x0, x1, y0, y1, -0.95, 0.95, 0.25, 'steel', 'mount', n=2)
    B = 'bolt'
    for (x0, x1, r0, r1) in DZ.SHROUD:
        m.tube(B, x0, x1, AX, 0, (r0 + r1) / 2, 24, 'bolt', 'shroud')
    m.tube(B, 34.2, 49.0, AX, 0, 1.0, 16, 'bolt', 'bolt_body')
    BR = 'bolt_rotate'
    hp = curve([(38.6, AX + 0.1, -1.2), (38.55, AX - 0.55, -1.85), (38.3, AX - 1.6, -2.35), (37.95, AX - 2.45, -2.75)], 3)
    for i in range(len(hp) - 1):
        m.rod3(BR, f'handle{i}', hp[i], hp[i + 1], 0.3, 12, 'bolt', 'handle')
    kx, ky, rk, _ = DZ.BOLT_KNOB; kz = -2.95
    nk = 4 if lod else 9
    for k in range(nk):
        y_a = -rk + 2 * rk * k / nk; y_b = -rk + 2 * rk * (k + 1) / nk; ym = (y_a + y_b) / 2
        rr = rk * math.sqrt(max(0.04, 1 - (ym / rk) ** 2))
        m.vtube(BR, kx, ky + y_a, ky + y_b, kz, rr, 16, 'bolt', 'knob')
    BB = 'bullet_in_barrel'
    m.tube(BB, 48.2, 53.6, AX, 0, 0.5, 12, 'brass', 'case')
    for (x0, x1, r0) in ((53.6, 54.3, 0.4), (54.3, 54.8, 0.3), (54.8, 55.1, 0.18)):
        m.tube(BB, x0, x1, AX, 0, r0, 12, 'copper', 'head')

    # ---------------- 총열 · 가늠자 · 가늠쇠 · 용접 띠 · 소염기
    BA = 'barrel'
    m.tube(BA, 54.6, 56.4, AX, 0, 1.55, 32, 'steel', 'barrel_root')
    for k in range(3):
        m.tube(BA, 56.4 + k * 0.2, 56.6 + k * 0.2, AX, 0, 1.52 - k * 0.06, 32, 'steel', 'barrel', caps=(False, False))
    nst = 3 if lod else 9
    for k in range(nst):
        a_ = 57.0 + 50.6 * k / nst; b_ = 57.0 + 50.6 * (k + 1) / nst
        m.tube(BA, a_ - 0.01, b_ + 0.01, AX, 0, 1.36 - 0.3 * (k + 0.5) / nst, 32, 'steel', 'barrel', caps=(False, False))
    SG = 'sights'
    x0, x1 = DZ.REAR_SIGHT
    m.rbox(SG, 'x', x0, x1, AX + 1.05, AX + 1.75, -0.72, 0.72, 0.3, 'steel', 'rear_sight', n=2)
    m.rbox(SG, 'x', x0 + 0.3, x1 - 0.3, AX + 1.75, AX + 2.05, -0.55, 0.55, 0.12, 'steel', 'rear_sight', n=1)
    x0, x1 = DZ.FRONT_SIGHT; fx = (x0 + x1) / 2
    m.rbox(SG, 'x', x0, x1, AX + 0.85, AX + 1.35, -0.5, 0.5, 0.2, 'steel', 'front_sight', n=1)
    m.vtube(SG, fx, AX + 1.3, AX + 2.3, 0, 0.11, 8, 'steel', 'front_sight')
    for z in (-0.47, 0.47):
        for k in range(9):
            a0 = math.radians(-20 + k * 24.4); a1 = math.radians(-20 + (k + 1) * 24.4)
            m.rod(SG, f'hood{int(z > 0)}{k}', (fx + 0.62 * math.cos(a0), AX + 2.0 + 0.66 * math.sin(a0)), (fx + 0.62 * math.cos(a1), AX + 2.0 + 0.66 * math.sin(a1)), z, 0.08, 6, 'steel', 'sight_hood')
    for k in range(5):
        a_ = math.radians(30 + k * 30)
        m.box(SG, fx + 0.6 * math.cos(a_) - 0.08, fx + 0.6 * math.cos(a_) + 0.08, AX + 2.0 + 0.62 * math.sin(a_) - 0.08, AX + 2.0 + 0.62 * math.sin(a_) + 0.08, -0.47, 0.47, 'steel', 'sight_hood')
    MD = 'muzzle_default'
    w0, w1, wr = DZ.WELD
    m.tube(MD, w0, w1, AX, 0, wr, 32, 'weld', 'weld')
    m.tube(MD, 107.6, 107.8, AX, 0, 1.2, 32, 'steel', 'brake')
    m.tube(MD, 107.8, 108.0, AX, 0, 1.38, 32, 'steel', 'brake')
    m.tube(MD, 108.0, 113.6, AX, 0, 1.45, 32, 'steel', 'brake', caps=(True, False))
    m.tube(MD, 113.6, 113.8, AX, 0, 1.38, 32, 'steel', 'brake', caps=(False, False))
    m.tube(MD, 113.8, 114.0, AX, 0, 1.26, 32, 'steel', 'brake', caps=(False, True))
    m.tube(MD, 113.98, 114.05, AX, 0, 0.45, 12, 'hole', 'bore')

    # ---------------- 접이식 양각대 (접은 모습 — 'bipod' 뼈로 펼 수 있음)
    BP = 'bipod'
    c0, c1 = DZ.BIPOD_CLAMP
    m.rbox(F, 'x', c0, c1, 8.72, 12.47, -1.74, 1.74, 0.7, 'anod', 'bipod_clamp', n=2)
    m.ltube(BP, DZ.BIPOD_PIVOT[0], DZ.BIPOD_PIVOT[1], -1.3, 1.3, 0.45, 16, 'anod', 'bipod_pivot')
    for z in (-0.9, 0.9):
        m.tube(BP, 80.6, DZ.BIPOD_INNER[0], 8.85, z, 0.38, 16, 'anod', 'bipod_leg')
        m.tube(BP, DZ.BIPOD_INNER[0] - 0.4, DZ.BIPOD_INNER[0], 8.85, z, 0.46, 16, 'anod', 'bipod_leg')
        m.tube(BP, DZ.BIPOD_INNER[0], DZ.BIPOD_INNER[1], 8.85, z, 0.27, 12, 'bolt', 'bipod_inner')
        f0, f1 = DZ.BIPOD_FOOT
        m.tube(BP, f0, f0 + 0.6, 8.85, z, 0.5, 16, 'rubber', 'bipod_foot')
        m.tube(BP, f0 + 0.6, f1, 8.85, z, 0.42, 16, 'rubber', 'bipod_foot')

    # ---------------- 조준경 (국방색) · 고리 · 덮개
    SP = 'scope'
    m.tube(SP, 35.35, 36.8, SC_Y, 0, 1.72, 32, 'rubber', 'eyecup')
    m.tube(SP, 35.33, 35.4, SC_Y, 0, 1.42, 16, 'lens', 'lens')
    m.tube(SP, 36.8, 41.6, SC_Y, 0, 1.62, 32, 'scope', 'eyepiece', caps=(True, False))
    for k in range(5):
        m.tube(SP, 41.6 + k * 0.4, 42.0 + k * 0.4, SC_Y, 0, 1.6 - 0.3 * (k + 0.5) / 5, 32, 'scope', 'eyepiece', caps=(False, False))
    m.tube(SP, 43.6, 58.6, SC_Y, 0, 1.28, 32, 'scope', 'tube', caps=(False, False))
    for k in range(7):
        m.tube(SP, 58.6 + k * 0.514, 59.114 + k * 0.514, SC_Y, 0, 1.28 + 0.64 * (k + 0.5) / 7, 32, 'scope', 'bell', caps=(False, False))
    m.tube(SP, 62.2, 66.8, SC_Y, 0, 1.92, 32, 'scope', 'objective', caps=(False, False))
    m.tube(SP, 66.8, 70.6, SC_Y, 0, 1.96, 32, 'scope_dark', 'sunshade', caps=(False, True))
    m.tube(SP, 66.75, 66.82, SC_Y, 0, 1.7, 16, 'lens', 'lens')
    x0, x1, r = DZ.TURRET_SADDLE
    m.tube(SP, x0, x0 + 0.5, SC_Y, 0, 1.44, 32, 'scope', 'saddle')
    m.tube(SP, x0 + 0.5, x1 - 0.5, SC_Y, 0, r, 32, 'scope', 'saddle')
    m.tube(SP, x1 - 0.5, x1, SC_Y, 0, 1.44, 32, 'scope', 'saddle')
    tx0, tx1, ty0, ty1 = DZ.TURRET_TOP; tcx = (tx0 + tx1) / 2
    m.vtube(SP, tcx, SC_Y + 1.2, ty0 + 0.05, 0, 0.66, 16, 'scope', 'turret_base')
    m.vtube(SP, tcx, ty0, ty0 + 0.45, 0, 0.92, 24, 'scope', 'turret')
    m.vtube(SP, tcx, ty0 + 0.45, ty1, 0, 0.88, 24, 'scope', 'turret_cap')
    m.ltube(SP, tcx, SC_Y, -1.2, -1.5, 0.66, 16, 'scope', 'turret_base')
    m.ltube(SP, tcx, SC_Y, -1.5, -1.95, 0.95, 24, 'scope', 'turret')
    m.ltube(SP, tcx, SC_Y, -1.95, -2.55, 0.9, 24, 'scope', 'turret_cap')
    for (r0, r1) in DZ.RINGS:
        m.tube(SP, r0, r1, SC_Y, 0, DZ.RING_R, 32, 'steel', 'ring')
        m.rbox(SP, 'x', r0 - 0.35, r1 + 0.35, DZ.MOUNT[3] - 0.05, SC_Y - 1.3, -0.85, 0.85, 0.28, 'steel', 'ring_base', n=2)
        for z in (-0.86, 0.86):
            m.ltube(SP, (r0 + r1) / 2, (DZ.MOUNT[3] + SC_Y - 1.3) / 2, z, z + (0.18 if z > 0 else -0.18), 0.3, 12, 'bolt', 'screw')
        for xx in (r0 + 0.4, r1 - 0.4):
            for z in (-0.92, 0.92):
                m.vtube(SP, xx, SC_Y + 1.42, SC_Y + 1.62, z, 0.17, 8, 'bolt', 'screw')
    sr, sf = DZ.SCOPE[0], DZ.SCOPE[8]
    m.tube('cap_rear', sr[0], sr[1], SC_Y, 0, sr[2], 32, 'anod', 'cap')
    m.rbox('cap_rear', 'x', sr[0], sr[0] + 0.6, SC_Y + 1.72, SC_Y + 2.05, -0.38, 0.38, 0.12, 'anod', 'cap_hinge', n=1)
    m.tube('cap_front', sf[0], sf[1], SC_Y, 0, sf[2], 32, 'anod', 'cap')
    m.rbox('cap_front', 'x', sf[1] - 0.6, sf[1], SC_Y + 1.98, SC_Y + 2.3, -0.38, 0.38, 0.12, 'anod', 'cap_hinge', n=1)

    # ---------------- 국방색 천 멜빵 + 쇠 버클
    def strap(name, P0, P1, w=1.24, t=0.14):
        p0 = g(P0[0], P0[1], 0); p1 = g(P1[0], P1[1], 0)
        d = p1 - p0; L = float(np.linalg.norm(d)) + 0.1; ang = math.degrees(math.atan2(d[1], d[2]))
        lo = np.array([-t * 0.47, p0[1] - w * 0.47, p0[2]]); hi = np.array([t * 0.47, p0[1] + w * 0.47, p0[2] + L])
        m.cube_geo('sling', lo, hi, 'canvas', name, rot=[ang, 0, 0], pivot=p0)
    spts = curve(DZ.SLING, 2 if lod else 6)
    for i in range(len(spts) - 1): strap('strap', spts[i], spts[i + 1])
    bx = DZ.BUCKLE_X; byv = float(np.interp(bx, [p[0] for p in spts], [p[1] for p in spts]))
    m.rbox('sling', 'z', bx - 0.9, bx + 0.9, byv - 0.95, byv + 0.95, -0.18, 0.18, 0.3, 'steel', 'buckle', n=2)
    return m

if __name__ == '__main__':
    import pickle, os
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pr7/pr7_geo.json'
    os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(1024, 1024); n = m.export(out)   # 12/11: 나무결이 보이게 1024
    pickle.dump(m.maps, open(out + '.maps.pkl', 'wb'))
    print('cubes', n, 'D', D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(128, 128); n = m.export(lout)
    pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb'))
    print('lod cubes', n, 'D', D)

"""K2C1 소총 — 잠식 모델 v4 (요구 #297): 사용자가 준 K2C1 기준 그림(왼쪽 면, 3가지 도색)의 치수를 그대로 옮김.
기준 그림에서 잰 값 (1014mm 펼침 = 1851 px → 18.26 px/cm, 총열 축 기준):
  소염기 94.0~101.4 (Ø2.2, 뒤 홈 고리) · 앞 총열 Ø1.1 · 가늠쇠 81.9~84.1 (위 +7.5, 아래 −2.5, 둥근 고리 덮개) · 가스 마개 84.1~85.4
  가스관 71.0~81.9 (축 위 +2.3, Ø1.16) · 덮개 51.6~71.8 (−2.8 ~ +3.5) · 비스듬 구멍 10개 (+0.7~+2.5) · 둥근 구멍 10개 (−1.65)
  옆 짧은 레일 64.4~69.7 (가운데 −0.2) · 아래 짧은 레일 55.3~61.2 · 위 레일 30.5~70.8 (위 +3.96)
  윗총몸 29.9~51.6 (+3.4 ~ −1.6, 옆 둥근 볼록) · 뒤 접이 뭉치 24.9~29.9 (위 뒤 비스듬) · 개머리 관 18.0~24.9 (Ø3.0, 가운데 −1.05)
  개머리 0~18 (위 +0.85, 감싸개 아래 −3.7, 비스듬 버팀 · 창 구멍 · 조절 레버, 어깨받침 −11.6)
  아랫총몸 25.5~49.9 (−1.6 ~ −5.0) · 탄창 우물 42.6~49.9 · 탄창 위 42.6~49.3 → 아래 앞 51.1 (−17.9) · 방아쇠울 36.4~42.3 (−5.35~−8.4)
  권총손잡이 (MOE 식, 25° 누움, 앞 위 36.4 → 아래 앞 31.7/−15.3) · 조정간 34.5/−4.0 · 가늠자 32.3~37.2 (위 +5.75)
cm 설계: X = 개머리 끝 0 → 총구 +, Y = 위 (총열 축 AX = 20), Z = 총의 왼쪽 +. 글자 · 각인 없음 (조정간 표시는 점)."""
import sys, math
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

AX = 20.0
S, Z0, Y0, YB = 0.5, 17.0, 9.5, 20.0
LOD_SKIP = {'rail_tooth', 'rail_screw', 'fh_groove', 'fs_post', 'fs_dot', 'mag_rib', 'mag_lips', 'mag_round', 'mag_round_head', 'pin', 'screw',
            'selector_dot', 'stock_rib', 'sling', 'lever_rib', 'knurl', 'case', 'head', 'trigger', 'rs_knob', 'hg_hole', 'hg_slot', 'port_rim',
            'mag_x1_rib', 'mag_x2_rib', 'mag_x3_rib', 'mag_add_rib', 'texture_rib', 'bolt_rel_rib'}
MX0, MX1 = 42.6, 49.3          # 탄창 앞뒤 (위쪽)
WK = 0.78                        # 총몸 너비 배율 (실총: 아랫총몸 ≈ 3.2cm · 윗총몸 ≈ 3.3cm, 사용자 피드백 '두께')
MZ = 1.12

def build(lod=False):
    m = Model('geometry.k2c1' + ('_lod' if lod else ''), S=S, Z0=Z0, Y0=Y0, YB=YB, lod=lod, lod_skip=LOD_SKIP)
    import json as _j, os as _o
    REF = _j.load(open(_o.path.join(_o.path.dirname(_o.path.abspath(__file__)), 'k2c1_ref_contours.json')))   # 기준 그림 외곽선 (k2c1_ref.py)
    from geolib import ring_span
    def clip_below(poly, yc):                                                   # 다각형 ∩ (Y < yc)
        out = []
        for i in range(len(poly)):
            (xa, ya), (xb, yb) = poly[i], poly[(i + 1) % len(poly)]
            ina, inb = ya < yc, yb < yc
            if ina: out.append((xa, ya))
            if ina != inb: t = (yc - ya) / (yb - ya); out.append((xa + t * (xb - xa), yc))
        return out
    def clip_front(poly, xc):                                                   # 다각형 ∩ (X > xc)
        return [(-b, a) for a, b in clip_below([(y, -x) for x, y in poly], -xc)]
    def ring(bone, X0, X1, Yc, ri, ro, n, mat, part, a0=0.0, a1=360.0):          # 총열 방향 고리 (판 n 장, 각도 a0~a1 만)
        if m.lod: n = max(8, n // 2)
        S = m.S; c = m.g(0, Yc, 0); za = m.g(X1, Yc, 0)[2]; zb = m.g(X0, Yc, 0)[2]
        w = 2 * ro * math.tan(math.pi / n) * S * 1.04
        for i in range(n):
            ang = i * 360.0 / n
            if not (a0 - 1e-6 <= ang <= a1 + 1e-6 or a0 - 1e-6 <= ang - 360 <= a1 + 1e-6): continue
            lo = np.array([c[0] - w / 2, c[1] + ri * S, min(za, zb)]); hi = np.array([c[0] + w / 2, c[1] + ro * S, max(za, zb)])
            m.cube_geo(bone, lo, hi, mat, part, rot=[0, 0, ang], pivot=np.array([c[0], c[1], (za + zb) / 2]))
    def clip_above(poly, yc):                                                   # 다각형 ∩ (Y > yc)
        return [(x, -y) for x, y in clip_below([(x, -y) for x, y in poly], -yc)]
    g = m.g; rb = m.rbox
    T16 = 16
    GX = 34.5
    A = lambda dy: AX + dy
    # ================= 뼈대
    m.bone_cm('root', None, GX, A(-5.0))
    m.bone_cm('mag_and_lefthand', 'root', 46.0, A(-6.0))
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 0)); m.bone('lefthand_pos', 'lefthand', (0, 8, 0))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', 46.0, A(-6.0))
    m.bone_cm('magazine', 'mag_and_bullet', 46.0, A(-6.0))
    for n in ('mag_standard', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'bullet_in_mag'):
        m.bone_cm(n, 'magazine', 46.0, A(-6.0))
    m.bone_cm('gun_and_righthand', 'root', GX, A(-5.0))
    m.bone('righthand', 'gun_and_righthand', (6, 19, 0)); m.bone('righthand_pos', 'righthand', (0, 8, 0))
    m.bone_cm('k2c1', 'gun_and_righthand', GX, A(-5.0))
    for n in ('upper', 'lower', 'rail', 'handguard', 'barrel', 'gas', 'front_sight', 'grip'):
        m.bone_cm(n, 'k2c1', GX, AX)
    m.bone_cm('muzzle_default', 'k2c1', 97.7, AX)
    m.bone_cm('sight', 'k2c1', 34.7, A(3.96))
    m.bone_cm('sight_folded', 'k2c1', 34.7, A(3.96))
    m.bone_cm('trigger', 'k2c1', 38.3, A(-4.9))
    m.bone_cm('selector', 'k2c1', 34.5, A(-4.0), 2.2)
    m.bone_cm('mag_release', 'k2c1', 44.4, A(-4.0), -2.2)
    m.bone_cm('bolt', 'k2c1', 44.0, A(0.6))
    m.bone_cm('bullet_in_barrel', 'k2c1', 48.5, AX)
    m.bone_cm('stock', 'k2c1', 25.2, A(-1.05), -1.65)     # 접이 축 (오른쪽, 좁아진 총몸에 맞춤)
    m.bone_cm('stock_slide', 'stock', 25.2, A(-1.05))
    m.bone_cm('constraint', 'k2c1', GX, A(3.0))
    m.bone_cm('positioning2', 'k2c1', 97.7, AX)
    m.bone_cm('muzzle_pos', 'positioning2', 94.0, AX)
    m.bone_cm('muzzle_flash', 'positioning2', 101.6, AX)
    m.bone('shell', 'positioning2', g(43.2, A(0.7), -2.4))
    m.bone_cm('scope_pos', 'positioning2', 42.0, A(3.96))
    m.bone_cm('grip_pos', 'positioning2', 58.2, A(-3.4))
    m.bone('laser_pos', 'positioning2', g(67.0, A(-0.2), -3.25), rot=[0, 0, -90])
    m.bone_cm('additional_magazine', 'root', 46.0, A(-6.0))
    iron = g(0, A(5.6), 0); iron[2] = g(33.0, 0)[2] + 3.5             # 눈 = 가늠자 구멍 뒤 7cm (아카데미 구멍 Ø0.3 를 가늠쇠울이 거의 채움)
    idle = np.array([3.25, iron[1] + 0.6, g(34.5, 0)[2] + 9.0])        # 대기 눈 = 손잡이 뒤 18cm (TaCZ M4A1 비율)
    m.bone('camera', None, idle)
    m.bone('view', None, (0, 0, 0))
    m.bone('idle_view', 'view', idle)
    m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (30, 10, -10), rot=[0, 89.9, 0])
    m.bone('refit_muzzle_view', 'view', (16, 10.5, -28), rot=[0, 120, 0])
    m.bone('refit_scope_view', 'view', (14, 16, -2), rot=[-25, 60, 0])
    m.bone('refit_grip_view', 'view', (16, 4, -16), rot=[20, 110, 0])
    m.bone('refit_mag_view', 'view', (14, 3, -10), rot=[15, 70, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(GX - 0.5, A(-6.5)))
    m.bone('fixed', 'positioning', g(48, A(-2)) + np.array([1.4, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(48, A(-11.0)))
    m.cube_geo('lefthand_pos', np.array([-8, 8, -2]), np.array([-4, 20, 2]), 'arm', 'arm')     # TaCZ 기준 (m4a1 과 같은 자리)
    m.cube_geo('righthand_pos', np.array([4, 8, -2]), np.array([8, 20, 2]), 'arm', 'arm')

    # ================= 피카티니 레일 (이 10mm 간격)
    def rail(bone, X0, X1, side, base_off, yc=AX, mat='alu'):
        hw = 1.06; bh = 0.3; th = 0.45
        def bx(x0, x1, r0, r1, w, part, r=0.0):
            if side == 'top': lo, hi = (x0, AX + r0, -w), (x1, AX + r1, w)
            elif side == 'bottom': lo, hi = (x0, AX - r1, -w), (x1, AX - r0, w)
            elif side == 'left': lo, hi = (x0, yc - w, r0), (x1, yc + w, r1)
            else: lo, hi = (x0, yc - w, -r1), (x1, yc + w, -r0)
            if r > 0: rb(bone, 'x', lo[0], hi[0], lo[1], hi[1], lo[2], hi[2], r, mat, part, n=1)
            else: m.box(bone, lo[0], hi[0], lo[1], hi[1], lo[2], hi[2], mat, part)
        bx(X0, X1, base_off, base_off + bh, hw, 'rail_base')
        bx(X0, X1, base_off + bh - 0.12, base_off + bh + 0.04, hw + 0.12, 'rail_base', r=0.08)
        n = int((X1 - X0 - 0.2) // 1.0)
        x = X0 + (X1 - X0 - (n - 1) * 1.0 - 0.53) / 2
        for k in range(n):
            bx(x + k * 1.0, x + k * 1.0 + 0.53, base_off + bh, base_off + bh + th, hw, 'rail_tooth')

    # ================= 윗총몸 29.9~51.6 : 위 평판 + 옆으로 둥글게 볼록한 몸 (기준 그림의 긴 원통 띠)
    U = 'upper'
    rb(U, 'x', 29.9, 51.6, A(-1.6), A(3.4), WK * (-2.05), WK * (2.05), 0.45, 'alu', 'upper', n=2)
    rb(U, 'x', 30.4, 51.4, A(-0.4), A(1.9), WK * (-2.3), WK * (2.3), 1.1, 'alu', 'upper_bulge', n=3)      # 옆 볼록 (노리쇠 뭉치 자리)
    rb(U, 'x', 51.1, 51.9, A(-1.7), A(3.5), WK * (-2.2), WK * (2.2), 0.4, 'alu', 'upper_ring', n=1)
    m.box(U, 29.9, 51.2, A(-1.72), A(-1.5), WK * (-2.07), WK * (2.07), 'alu_dark', 'seam')
    # 뒤 접이 뭉치 24.9~29.9 (위 뒤가 비스듬히 깎임)
    rb(U, 'x', 25.0, 30.2, A(-4.4), A(1.0), WK * (-2.15), WK * (2.15), 0.55, 'alu', 'hinge_block', n=2)
    m.bone_cm('hinge_slope', U, 28.7, A(2.2), 0, rot=[-45.0, 0, 0])                           # 위 뒤 모서리 45° 깎임 (29.9/+3.4 → 27.5/+1.0)
    rb('hinge_slope', 'x', 27.0, 30.4, A(0.6), A(2.2), WK * (-2.1), WK * (2.1), 0.3, 'alu', 'hinge_block', n=1)
    rb(U, 'x', 27.6, 30.2, A(-0.2), A(2.0), WK * (-2.1), WK * (2.1), 0.3, 'alu', 'hinge_block', n=1)
    m.ltube(U, 28.6, A(0.4), WK * (-2.25), WK * (2.25), 0.2, 8, 'hole', 'pin')
    m.vtube(U, 25.3, A(-3.8), A(0.8), WK * (-2.1), 0.42, 12, 'steel', 'hinge_pin')
    # 왼쪽 위 덧판 (기준 그림 X 45~47.4, +0.9~+1.9) · 오른쪽 탄피 배출구 · 장전손잡이 홈
    rb(U, 'z', 45.0, 47.4, A(0.9), A(1.9), WK * (2.2), WK * (2.42), 0.2, 'alu_edge', 'side_plate', n=1)
    m.box(U, 39.8, 46.2, A(-0.2), A(1.6), WK * (-2.42), WK * (-2.25), 'hole', 'port')
    rb(U, 'z', 39.5, 46.5, A(-0.45), A(1.85), WK * (-2.4), WK * (-2.28), 0.25, 'alu_edge', 'port_rim', n=1)
    m.box(U, 46.4, 50.4, A(1.95), A(2.25), WK * (-2.33), WK * (-2.2), 'hole', 'ch_slot')
    # ================= 아랫총몸 25.5~49.9
    L = 'lower'
    rb(L, 'x', 25.6, 49.9, A(-5.0), A(-1.6), WK * (-2.1), WK * (2.1), 0.55, 'alu', 'lower', n=3)
    rb(L, 'z', 25.4, 28.6, A(-4.9), A(-1.7), WK * (-2.0), WK * (2.0), 1.0, 'alu', 'lower_rear', n=3)       # 뒤 둥근 끝
    rb(L, 'y', 42.6, 49.95, A(-5.8), A(-3.0), WK * (-1.95), WK * (1.95), 0.6, 'alu', 'magwell', n=2)
    rb(L, 'y', 42.3, 50.3, A(-6.15), A(-5.45), WK * (-2.15), WK * (2.15), 0.55, 'alu', 'magwell_flare', n=2)  # 아래 벌어진 입
    m.box(L, 42.95, 49.55, A(-6.18), A(-5.9), -MZ - 0.05, MZ + 0.05, 'hole', 'magwell_mouth')      # 입 = 탄창 너비
    rb(L, 'z', 43.5, 45.3, A(-5.9), A(-0.8), WK * (2.05), WK * (2.28), 0.3, 'alu', 'side_plate', n=1)      # 왼쪽 세로 판 (기준 그림)
    m.ltube(L, 44.4, A(-4.0), WK * (2.2), WK * (2.45), 0.55, 12, 'steel', 'mag_button')                      # 왼쪽 둥근 단추
    m.ltube(L, 49.6, A(-2.0), WK * (-2.28), WK * (2.28), 0.36, 12, 'steel', 'pin')                           # 앞 핀 (고리)
    m.ltube(L, 30.0, A(-2.4), WK * (-2.2), WK * (2.2), 0.22, 8, 'steel', 'pin')
    # 노리쇠 멈치 레버 (왼쪽, 줄무늬) — 기준 X 40.9~42.6, −0.2~−3.1
    rb(L, 'z', 41.0, 42.5, A(-3.1), A(-0.3), WK * (2.05), WK * (2.36), 0.3, 'steel', 'bolt_release', n=1)
    for y in (-0.7, -1.1, -1.5):
        m.box(L, 41.1, 42.4, A(y - 0.1), A(y + 0.08), WK * (2.36), WK * (2.42), 'steel_light', 'bolt_rel_rib')
    # 방아쇠울 (둥근 사각 고리) 36.4~42.3 · −5.35~−8.4
    rb(L, 'x', 37.0, 41.8, A(-8.4), A(-7.75), WK * (-0.75), WK * (0.75), 0.3, 'alu', 'guard', n=2)
    rb(L, 'y', 41.65, 42.35, A(-8.1), A(-4.8), WK * (-0.75), WK * (0.75), 0.3, 'alu', 'guard', n=2)
    rb(L, 'y', 36.4, 37.1, A(-8.1), A(-4.8), WK * (-0.75), WK * (0.75), 0.3, 'alu', 'guard', n=2)
    for (cx, sg) in ((41.6, 1), (37.15, -1)):                                                  # 아래 모서리 둥글게
        pc = g(cx, A(-7.95), 0)
        lo = g(cx - 0.55, A(-8.25), WK * (-0.74)); hi = g(cx + 0.55, A(-7.75), WK * (0.74))
        m.cube_geo(L, np.minimum(lo, hi), np.maximum(lo, hi), 'alu', 'guard', rot=[sg * 45, 0, 0], pivot=pc)
    # 방아쇠 (휜 날)
    T = 'trigger'
    rb(T, 'z', 38.05, 38.6, A(-5.9), A(-4.9), WK * (-0.25), WK * (0.25), 0.2, 'steel', 'trigger', n=1)
    m.bone_cm('trigger_lo', T, 38.3, A(-5.8), 0, rot=[-22, 0, 0])
    rb('trigger_lo', 'z', 38.0, 38.55, A(-7.3), A(-5.75), WK * (-0.25), WK * (0.25), 0.22, 'steel', 'trigger', n=1)
    # 조정간 (왼쪽, 아래로 향한 손잡이) + 점 4개 (안전 · 단발 · 점사 · 연발 — 글자 없음)
    m.ltube('selector', 34.5, A(-4.0), WK * (2.1), WK * (2.36), 0.55, T16, 'steel', 'selector')
    rb('selector', 'z', 34.1, 34.9, A(-5.3), A(-3.9), WK * (2.25), WK * (2.55), 0.35, 'steel', 'selector_lever', n=1)
    m.ltube(L, 34.5, A(-4.0), WK * (-2.3), WK * (-2.1), 0.35, 10, 'steel', 'screw')
    for k, ang in enumerate((-70, -20, 25, 70)):
        a = math.radians(ang); px = 34.5 - 1.3 * math.sin(a); py = A(-4.0) + 1.3 * math.cos(a)
        m.box(L, px - 0.14, px + 0.14, py - 0.14, py + 0.14, WK * (2.1), WK * (2.15), 'dot_' + ('w', 'w', 'y', 'r')[k], 'selector_dot')
    m.ltube('mag_release', 44.4, A(-4.0), WK * (-2.42), WK * (-2.1), 0.45, T16, 'steel', 'mag_release')
    # ================= 권총손잡이 (MOE 식) — 사용자 기준 그림에서 손잡이 영역을 그대로 잘라낸 외곽선 (k2c1_grip_contour.json)
    #  외곽선 40점 (꺾이는 곳마다 점이 촘촘) 을 따라 '둥근 띠' 를 이어 붙이고 (손에 닿는 모서리 = 반지름 0.65 둥근 단면),
    #  안쪽은 채움 + 점무늬 판 (기준 그림처럼 가장자리 띠 안쪽), 앞 아래 둥근 마개. 위쪽은 아랫총몸의 비스듬한 바닥선에 붙음.
    import json, os
    GC = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'k2c1_grip_contour.json')))
    poly = [tuple(p) for p in GC['poly']]
    G = 'grip'; wz = 1.45; tb = 1.3
    TOP0, TOP1 = (36.35, -6.42), (30.35, -4.62)                                  # 아랫총몸 바닥 (손잡이 윗선)
    def top_y(x): return TOP0[1] + (x - TOP0[0]) * (TOP1[1] - TOP0[1]) / (TOP1[0] - TOP0[0])
    # 매끄러운 덩어리 (#300): 손잡이 축(32°)으로 0.28cm 조각 → 조각마다 둥근 단면(앞뒤 모서리 반지름 0.72 → 손에 닿는 면이 둥근 알약 단면)
    def clip_top(pl, off):                                                     # 다각형 ∩ (아랫총몸 바닥선 + off 아래) — 총몸 속에 숨는 윗부분은 안 만듦
        f = lambda p: p[1] - (top_y(p[0]) + off); out = []
        for i in range(len(pl)):
            a, b = pl[i], pl[(i + 1) % len(pl)]; fa, fb = f(a), f(b)
            if fa < 0: out.append(a)
            if (fa < 0) != (fb < 0): t = fa / (fa - fb); out.append((a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1])))
        return out
    poly_v = clip_top(poly, 0.45)
    m.loft_solid(G, 'grip', poly_v, angle=32.0, step=0.32, wz=wz, r=0.72, mat='poly', part='grip', pivot=(33.3, -9.5), Yfn=A, n=2, dmax=0.13, hmin=0.08)
    # 옆면 미끄럼 방지 판 (점무늬): 외곽에서 0.55 안쪽, 손잡이 가운데 띠만 · 몸통 옆면보다 0.02 솟음
    th = math.radians(32.0); PV = (33.3, -9.5); c_, s_ = math.cos(th), math.sin(th)
    LP = [(PV[0] + c_ * (x - PV[0]) - s_ * (y - PV[1]), PV[1] + s_ * (x - PV[0]) + c_ * (y - PV[1])) for x, y in poly]
    def span(pl, y):
        xs = []
        for i in range(len(pl)):
            (xa, ya), (xb, yb) = pl[i], pl[(i + 1) % len(pl)]
            if (ya - y) * (yb - y) <= 0 and ya != yb: xs.append(xa + (y - ya) / (yb - ya) * (xb - xa))
        return (min(xs), max(xs)) if len(xs) >= 2 else None
    m.bone_cm('grip_fill', G, PV[0], A(PV[1]), 0, rot=[32.0, 0, 0])
    ly_top = max(y for _, y in LP); ly_bot = min(y for _, y in LP)
    y1 = ly_top
    while y1 > ly_bot + 0.6 and not lod:
        y0 = max(ly_bot + 0.6, y1 - 0.5); yc = (y0 + y1) / 2
        sp = span(LP, yc)
        wy = PV[1] + c_ * (yc - PV[1])
        if sp and sp[1] - sp[0] > 2.0 and -14.0 < wy < -7.6:
            for sz in (1, -1):
                m.box('grip_fill', sp[0] + 0.62, sp[1] - 0.62, A(y0), A(y1), *sorted((sz * (wz - 0.05), sz * (wz + 0.02))), 'poly_dark', 'grip_panel')
        y1 = y0
    nx, ny, nr = GC['nub']
    m.ltube(G, nx, A(ny), -1.26, 1.26, nr, 16, 'poly', 'grip_nub')                   # 앞 아래 둥근 마개
    # 아랫총몸 바닥 (손잡이 윗선): 앞 36.35/−6.42 → 뒤 30.35/−4.62 비스듬
    ang = math.degrees(math.atan2(TOP1[1] - TOP0[1], TOP0[0] - TOP1[0]))
    m.bone_cm('lower_wedge', L, TOP0[0], A(TOP0[1]), 0, rot=[ang, 0, 0])
    rb('lower_wedge', 'x', TOP0[0] - 6.4, TOP0[0] + 0.6, A(TOP0[1] - 0.05), A(TOP0[1] + 1.55), WK * (-2.1), WK * (2.1), 0.55, 'alu', 'grip_boss', n=3)   # 손잡이 받침: 아랫총몸과 같은 너비 · 둥근 모서리

    # ================= 위 레일 (뒤 30.5 → 덮개 앞 70.8)
    rail('rail', 30.5, 70.8, 'top', 3.4)
    # ================= 총열덮개 51.6~71.8 (−2.8 ~ +3.5) · 비스듬 구멍 · 둥근 구멍 · 옆 · 아래 짧은 레일
    H_ = 'handguard'
    HX0, HX1 = 51.6, 71.8
    rb(H_, 'x', HX0, HX1 - 0.4, A(-2.8), A(3.5), -2.2, 2.2, 0.7, 'alu', 'handguard', n=2)
    m.bone_cm('hg_front', H_, HX1 - 0.4, A(0.35), 0, rot=[0, 0, 0])
    rb(H_, 'x', HX1 - 0.5, HX1, A(-2.5), A(3.2), -1.98, 1.98, 0.7, 'alu', 'hg_cap', n=2)            # 앞 끝 깎음
    m.box(H_, HX0 + 0.3, HX1 - 0.6, A(0.15), A(0.35), -2.22, 2.22, 'alu_dark', 'hg_line')          # 옆 가로 줄
    for k in range(10):                                                                             # 비스듬 구멍 (위가 뒤로 기움)
        xc = 55.0 + k * 1.45
        for sz in (1, -1):
            pc = g(xc, A(1.6), sz * 2.17)
            lo = g(xc - 0.28, A(0.75), sz * 2.15); hi = g(xc + 0.28, A(2.45), sz * 2.22)
            m.cube_geo(H_, np.minimum(lo, hi), np.maximum(lo, hi), 'hole', 'hg_slot', rot=[-35, 0, 0], pivot=pc)
    for k in range(10):                                                                             # 둥근 구멍
        xc = 55.4 + k * 1.37
        for sz in (1, -1):
            m.ltube(H_, xc, A(-1.65), sz * 2.13, sz * 2.22, 0.3, 10, 'hole', 'hg_hole')
    rail(H_, 64.4, 69.7, 'left', 2.2, yc=A(-0.2)); rail(H_, 64.4, 69.7, 'right', 2.2, yc=A(-0.2))
    for x in (65.3, 68.8):
        for sz in (1, -1):
            m.ltube(H_, x, A(-0.2), sz * 2.9, sz * 3.0, 0.28, 10, 'steel', 'rail_screw')
    rail(H_, 55.3, 61.2, 'bottom', 2.8)
    for x in (52.6, 70.6):
        for sz in (1, -1):
            m.ltube(H_, x, A(0.9), sz * 2.17, sz * 2.27, 0.22, 8, 'steel', 'screw')
    # ================= 총열 · 가스관 · 가늠쇠 · 가스 마개
    B = 'barrel'
    m.tube(B, 50.0, 71.8, AX, 0, 0.75, T16, 'steel_dark', 'barrel', caps=(False, False))
    m.tube(B, 71.8, 81.9, AX, 0, 0.62, T16, 'steel_dark', 'barrel', caps=(False, False))
    m.tube(B, 72.5, 77.0, AX, 0, 0.68, T16, 'steel_dark', 'barrel')                              # 굵은 단
    m.tube(B, 79.6, 81.0, AX, 0, 0.78, T16, 'steel_dark', 'barrel_collar')                       # 가늠쇠 뒤 고리
    m.tube(B, 84.1, 94.2, AX, 0, 0.56, T16, 'steel_dark', 'barrel', caps=(False, True))
    m.tube(B, 93.6, 94.2, AX, 0, 0.5, 12, 'steel', 'thread')
    Gs = 'gas'
    m.tube(Gs, 71.0, 81.9, A(2.3), 0, 0.58, T16, 'steel_dark', 'gas_tube')
    m.tube(Gs, 80.3, 81.95, A(2.3), 0, 0.72, T16, 'steel_dark', 'gas_tube_collar')
    rb(Gs, 'x', 84.0, 85.4, A(1.4), A(2.6), -0.6, 0.6, 0.35, 'steel_dark', 'gas_plug', n=1)       # 가스 마개 (앞 돌기)
    m.ltube(Gs, 84.7, A(2.0), -0.62, 0.62, 0.2, 8, 'hole', 'pin')
    FS = 'front_sight'
    # 가늠쇠 뭉치 (실총 사진): 총열을 감싸는 아래 고리 + 가스관 끝을 물고 있는 위 고리 + 세로 몸통(목) + 맨 위 둥근 울(총열 방향 짧은 관)
    #  + 왼쪽 옆 마개(둥근 육각, 가운데 누름 핀) + 몸통 노란 화살표 + 아래 멜빵/대검 받침. 울 안 가늠쇠 = 위로 좁아지는 기둥, 끝 = 울 중심 = 조준선 +5.6
    m.tube(FS, 81.9, 84.3, AX, 0, 0.98, T16, 'steel_dark', 'fs_collar')
    for x in (82.5, 83.7):
        m.ltube(FS, x, A(-0.45), -1.0, 1.0, 0.13, 8, 'hole', 'pin')
    m.tube(FS, 81.9, 83.95, A(2.3), 0, 0.84, T16, 'steel_dark', 'fs_collar')
    rb(FS, 'y', 82.05, 83.8, A(0.2), A(4.75), -0.64, 0.64, 0.22, 'steel_dark', 'fs_body', n=1)          # 세로 몸통
    rb(FS, 'y', 82.1, 83.75, A(3.9), A(4.75), -0.78, 0.78, 0.3, 'steel_dark', 'fs_body', n=1)           # 울 받침 (살짝 넓게)
    FR_O, FR_I = 1.1, 0.86
    ring(FS, 82.2, 83.5, A(5.6), FR_I, FR_O, 20, 'steel_dark', 'fs_hood')                                # 울 (Ø2.2, 두께 0.2)
    m.box(FS, 82.15, 82.21, A(5.6 + FR_I + 0.03), A(5.6 + FR_O - 0.02), -0.09, 0.09, 'tritium', 'fs_dot')  # 울 위 뒤 끝 야광 점
    for (y0, y1, hw) in ((4.6, 5.1, 0.15), (5.1, 5.6, 0.095)):                                          # 가늠쇠 기둥 (위로 좁아짐)
        m.box(FS, 82.75, 83.05, A(y0), A(y1), -hw, hw, 'steel', 'fs_post')
    m.ltube(FS, 83.0, A(2.6), 0.62, 1.22, 0.6, 6, 'steel_dark', 'fs_cap', phase=30.0)                   # 왼쪽 옆 마개 (둥근 육각)
    m.ltube(FS, 83.0, A(2.6), 1.2, 1.48, 0.2, 8, 'steel', 'fs_cap_pin')
    m.box(FS, 82.92, 83.08, A(3.55), A(4.05), 0.64, 0.66, 'dot_y', 'fs_mark')                          # 노란 화살표 (줄기)
    m.box(FS, 82.8, 83.2, A(3.4), A(3.55), 0.64, 0.66, 'dot_y', 'fs_mark')                             # (머리)
    rb(FS, 'y', 82.6, 83.6, A(-2.55), A(-0.6), -0.42, 0.42, 0.15, 'steel_dark', 'fs_lug', n=1)
    m.box(FS, 82.4, 83.6, A(-2.9), A(-2.4), -0.6, 0.6, 'steel', 'sling')                           # 아래 고리 받침
    # ================= 소염기 94.0~101.4 (Ø2.2, 뒤쪽 홈 고리 · 앞 끝 깎음 · 위 구멍)
    MD = 'muzzle_default'
    m.tube(MD, 94.0, 101.0, AX, 0, 1.08, T16, 'steel_dark', 'fh', caps=(True, False))
    m.tube(MD, 101.0, 101.4, AX, 0, 0.95, T16, 'steel_dark', 'fh', caps=(False, True))
    m.tube(MD, 101.1, 101.42, AX, 0, 0.45, 10, 'hole', 'fh_bore', caps=(False, True))
    for x in (95.0, 95.9, 96.8):
        m.tube(MD, x, x + 0.22, AX, 0, 1.0, T16, 'alu_dark', 'fh_groove', caps=(False, False))
    for x in (98.2, 99.2, 100.1):
        m.box(MD, x, x + 0.42, A(0.88), A(1.1), -0.28, 0.28, 'hole', 'fh_groove')

    # ================= 노리쇠 (배출구 안) + 장전손잡이 (오른쪽)
    BT = 'bolt'
    m.box(BT, 40.0, 46.0, A(-0.2), A(1.6), WK * (-2.3), WK * (-1.2), 'steel', 'bolt_carrier')
    m.box(BT, 43.6, 45.8, A(0.15), A(1.25), WK * (-2.46), WK * (-2.4), 'steel_light', 'bolt_face')
    rb(BT, 'z', 47.6, 49.0, A(1.82), A(2.38), WK * (-3.3), WK * (-2.2), 0.22, 'steel', 'charging_handle', n=1)
    rb(BT, 'x', 47.7, 48.9, A(1.72), A(2.48), WK * (-4.0), WK * (-3.2), 0.3, 'steel', 'charging_handle', n=1)
    m.ltube(BT, 48.3, A(2.1), WK * (-4.4), WK * (-3.95), 0.52, T16, 'steel', 'charging_knob')
    m.tube('bullet_in_barrel', 46.0, 48.4, A(0.65), WK * (-1.6), 0.48, 10, 'brass', 'case')
    m.tube('bullet_in_barrel', 48.4, 49.2, A(0.65), WK * (-1.6), 0.36, 10, 'copper', 'head')

    # ================= 개머리 관 18.0~24.9 (Ø3.0) + 고리
    SK = 'stock'
    rb(SK, 'x', 24.4, 25.3, A(-3.0), A(1.0), -1.65, 1.65, 0.55, 'alu', 'stock_base', n=2)
    m.tube(SK, 17.0, 24.4, A(-1.05), 0, 1.5, T16, 'alu', 'stock_tube', caps=(True, False))
    m.tube(SK, 23.4, 24.5, A(-1.05), 0, 1.68, T16, 'steel', 'castle_nut')
    m.box(SK, 17.4, 24.3, A(-2.58), A(-2.46), -0.24, 0.24, 'hole', 'stock_rib')                     # 관 아래 홈
    # ================= 신축 개머리 (기준 그림: 위 감싸개 + 비스듬 버팀 + 창 구멍 + 조절 레버 + 어깨받침)
    SS = 'stock_slide'
    # 기준 그림 외곽선 그대로 (창 구멍 · 앞 좁은 틈 · 조절 레버 포함), 둥근 띠 테두리 + 채움
    # 실물 개머리 (#301, K2C1 · 토이스타 · 아카데미 사진 10장+): 기준 외곽선은 그대로, 부위마다 두께 · 단면이 다름
    #  ① 위 덮개(관을 감싸는 몸통, 위가 둥근 단면 3.5cm) ② 엉덩이판 쪽 몸통(4.0cm, 뒤 위 볼록) ③ 고무 어깨받침(4.3cm, 둥근 모서리)
    #  ④ 아래 버팀대 · 창 · 조절 레버(얇은 1.7cm) ⑤ 앞 아래 조절 걸쇠 ⑥ 엉덩이판 멜빵 구멍 2 ⑦ 레버 톱니
    def hp(pl, a, b, c):                                                        # 다각형 ∩ (a·x + b·y < c)
        out = []
        for k in range(len(pl)):
            P0, P1 = pl[k], pl[(k + 1) % len(pl)]; f0 = a * P0[0] + b * P0[1] - c; f1 = a * P1[0] + b * P1[1] - c
            if f0 < 0: out.append(P0)
            if (f0 < 0) != (f1 < 0): t = f0 / (f0 - f1); out.append((P0[0] + t * (P1[0] - P0[0]), P0[1] + t * (P1[1] - P0[1])))
        return out
    so = [tuple(p) for p in REF['stock']['outer']]; sh = [[tuple(p) for p in h] for h in REF['stock']['holes']]
    def clipped(pl, *hs):
        for h_ in hs: pl = hp(pl, *h_)
        return pl
    def holes_in(*hs): return [hh for hh in (clipped(h, *hs) for h in sh) if len(hh) >= 3]
    # ① 위 덮개: X 4.5 앞, 버팀대 위 (Y > -4.35) — 위 · 아래 모서리 반지름 1.15 (관 모양)
    m.loft_solid(SS, 'stk_top', clipped(so, (-1, 0, -4.5), (0, -1, 4.35)), [], angle=90.0, step=0.5, wz=1.75, r=1.15,
                 mat='poly', part='stock_body', Yfn=A, n=2, dmax=0.2, hmin=0.15)
    # ② 엉덩이판 쪽 몸통: X 1.0~4.9, 창 구멍 포함
    hb = ((1, 0, 4.9), (-1, 0, -0.95))
    m.loft_solid(SS, 'stk_butt', clipped(so, *hb), holes_in(*hb), angle=90.0, step=0.38, wz=2.0, r=0.7,
                 mat='poly', part='stock_body', Yfn=A, n=2, dmax=0.22, hmin=0.12)
    # ③ 고무 어깨받침: X < 1.0
    hr = ((1, 0, 1.0),)
    m.loft_solid(SS, 'stk_pad', clipped(so, *hr), [], angle=90.0, step=0.25, wz=2.15, r=0.8,
                 mat='rubber', part='stock_pad', Yfn=A, n=2, dmax=0.16, hmin=0.08)
    # ④ 아래 버팀대 · 창 · 레버 (얇음): X 4.5 앞, Y < -4.15
    hw = ((-1, 0, -4.5), (0, 1, -4.15))
    m.loft_solid(SS, 'stk_web', clipped(so, *hw), holes_in(*hw), angle=90.0, step=0.45, wz=0.85, r=0.38,
                 mat='poly', part='stock_body', Yfn=A, n=1, dmax=0.26, hmin=0.14)
    # ⑤ 앞 아래 조절 걸쇠 (관 아래, 앞으로 당기는 손잡이)
    rb(SS, 'x', 14.8, 17.2, A(-4.75), A(-4.2), -0.55, 0.55, 0.22, 'poly_dark', 'stock_latch', n=2)
    rb(SS, 'y', 14.8, 15.4, A(-5.25), A(-4.5), -0.6, 0.6, 0.25, 'poly_dark', 'stock_latch', n=1)
    # ⑥ 엉덩이판 멜빵 구멍 (위 · 아래, 옆으로 뚫림)
    for (hx, hy) in ((2.4, 0.1), (2.7, -9.3)):
        for sz in (1, -1):
            m.ltube(SS, hx, A(hy), *sorted((sz * 1.97, sz * 2.03)), 0.34, 12, 'hole', 'stock_hole')
    # ⑦ 레버 톱니 (레버 윗면, 창 안 비스듬)
    for k in range(6):
        t = k / 5.0; lx = 8.6 - t * 3.6; ly = -4.9 - t * 0.95
        m.box(SS, lx - 0.12, lx + 0.12, A(ly - 0.05), A(ly + 0.17), -0.88, 0.88, 'poly_dark', 'lever_rib')
    # 옆면 패널 선 (위 덮개 가운데 높이 가로 줄)
    for sz in (1, -1):
        m.box(SS, 5.0, 17.3, A(-2.15), A(-2.0), *sorted((sz * 1.73, sz * 1.77)), 'poly_dark', 'stock_rib')

    # ================= 가늠자 (탈착식 접이) 32.3~37.2 · 위 +5.75 (+ 바늘 +6.6)
    def rear_sight(bone, up):
        """아카데미과학 K2C1 가늠자 사진 13장 기준 (뒤 · 왼쪽 · 오른쪽 · 비스듬): 길이 4.7cm · 레일 위 높이 2.2cm.
        레일 물림 바닥(오른쪽 육각 너트 · 왼쪽 십자 손잡이) 위에 양옆 벽(뒤가 높고 둥근 모서리, 앞으로 낮아짐)
        · 벽 사이 비석 모양 구멍 판(구멍 Ø0.3) · 왼쪽 벽 뒤 위 큰 톱니 드럼 · 오른쪽 벽 앞 위 톱니 손잡이 · 왼쪽 앞 작은 나사 · 뒤 아래 두 갈래 멈춤 쇠."""
        rb(bone, 'x', 32.4, 37.0, A(3.6), A(4.62), -1.2, 1.2, 0.2, 'steel_dark', 'rs_base', n=1)            # 레일 물림 바닥
        m.box(bone, 32.5, 36.9, A(3.45), A(3.75), -1.3, -1.08, 'steel_dark', 'rs_base')                     # 오른쪽 물림 턱
        m.ltube(bone, 34.6, A(4.15), -1.38, -1.2, 0.24, 6, 'steel', 'rs_nut', phase=30.0)                   # 오른쪽 육각 너트
        m.ltube(bone, 34.75, A(4.2), 1.2, 1.36, 0.24, 10, 'steel', 'rs_knob')                               # 왼쪽 십자 손잡이 (가운데)
        m.bone_cm(bone + '_cross', bone, 34.75, A(4.2), 1.43, rot=[45, 0, 0])
        for (dx, dy_) in ((0.5, 0.16), (0.16, 0.5)):
            m.box(bone + '_cross', 34.75 - dx, 34.75 + dx, A(4.2) - dy_, A(4.2) + dy_, 1.3, 1.56, 'steel', 'rs_knob')
        for sz in (1, -1):                                                                                  # 뒤 아래 두 갈래 멈춤 쇠
            m.box(bone, 32.22, 32.55, A(4.35), A(4.95), *sorted((sz * 0.12, sz * 0.38)), 'steel_dark', 'rs_tab')
        if up:
            wall = [(32.4, 4.6), (37.0, 4.6), (37.0, 5.55), (36.85, 5.8), (36.55, 5.92), (33.0, 6.35), (32.65, 6.28), (32.45, 6.05)]
        else:                                                                                               # 접힘: 벽을 낮춤 (조준경 시야)
            wall = [(32.4, 4.6), (37.0, 4.6), (37.0, 5.0), (36.6, 5.15), (32.75, 5.15), (32.45, 5.0)]
        for sz in (1, -1):
            m.outline_solid(bone, bone + '_w%+d' % sz, wall, zc=sz * 0.78, wz=0.17, tb=0.3, r=0.07, mat='steel_dark', part='rs_wall',
                            fill_step=0.5, inset=0.2, Yfn=A, n=1)
        m.box(bone, 32.45, 36.95, A(4.55), A(4.9), -0.62, 0.62, 'hole', 'rs_floor')                    # 벽 사이 바닥
        rb(bone, 'x', 35.6, 36.95, A(4.8), A(5.2), -0.62, 0.62, 0.12, 'steel_dark', 'rs_floor', n=1)          # 앞 다리 (조준선 아래)
        dz = 0.0 if up else -0.62
        m.ltube(bone, 33.45, A(5.75 + dz), 0.95, 1.25, 0.62, 20, 'steel', 'rs_drum')                       # 왼쪽 뒤 위 큰 톱니 드럼
        m.ltube(bone, 33.45, A(5.75 + dz), 1.25, 1.32, 0.42, 16, 'steel_dark', 'rs_drum')
        m.ltube(bone, 33.45, A(5.75 + dz), 1.32, 1.39, 0.17, 8, 'steel', 'screw')
        m.ltube(bone, 35.7, A(5.45 + dz * 0.6), -1.22, -0.95, 0.55, 20, 'steel', 'rs_knob')                # 오른쪽 앞 위 톱니 손잡이
        m.ltube(bone, 35.7, A(5.45 + dz * 0.6), -1.3, -1.22, 0.17, 8, 'steel_dark', 'screw')
        m.ltube(bone, 35.75, A(5.2 + dz * 0.4), 0.95, 1.04, 0.17, 8, 'steel', 'screw')                     # 왼쪽 앞 작은 나사
        PX0, PX1, RI, RO = 33.0, 33.35, 0.15, 0.38   # 판 양옆에 벽과 틈 0.23 (사진)
        if up:                                                                                              # 비석 모양 구멍 판 (구멍 중심 = 조준선 +5.6)
            ring(bone, PX0, PX1, A(5.6), RI, RO, 16, 'steel', 'rs_leaf', -90.0, 90.0)
            ring(bone, PX0, PX1, A(5.6), RI, 0.3, 16, 'steel', 'rs_leaf', 90.0, 270.0)
            m.box(bone, PX0, PX1, A(4.85), A(5.6 - RI + 0.03), -RO, RO, 'steel', 'rs_leaf')
            for sz in (1, -1):
                m.box(bone, PX0, PX1, A(5.35), A(5.6), *sorted((sz * 0.18, sz * RO)), 'steel', 'rs_leaf')
        else:                                                                                               # 판을 앞으로 눕힘
            rb(bone, 'y', PX0, PX0 + 1.15, A(4.9), A(5.12), -RO, RO, 0.15, 'steel', 'rs_leaf', n=1)
    rear_sight('sight', True); rear_sight('sight_folded', False)

    # ================= 탄창 30발 (위 4.5cm 곧게, 아래 R32 휨 → 아래 앞 51.1/−17.9 · 옆 세로 줄 3개)
    def mag(bone, extra=0.0, wide=False, part='mag'):
        """STANAG 30발: 위 5cm 곧게 → 반지름 29.4 로 앞으로 휨 (기준 그림 앞뒤선에 맞춤). 0.8cm 조각을 휨 방향대로 돌려 이음 (찌그러짐 없음)."""
        hz = MZ * (1.9 if wide else 1.0)
        top = A(-2.2); depth = MX1 - MX0
        seg = 0.8; st = 5.0; R = 29.4
        nseg = int(round((10.7 + extra) / seg))
        segs = [(0.0, st)] + [(st + seg * k, st + seg * (k + 1)) for k in range(nseg)]
        for s0, s1 in segs:
            sm = (s0 + s1) / 2; h = s1 - s0
            if sm <= st: cxm, cym, th = 0.0, -sm, 0.0
            else:
                a = (sm - st) / R; cxm = R * (1 - math.cos(a)); cym = -st - R * math.sin(a); th = a
            xc = (MX0 + MX1) / 2 + cxm; yc = top + cym
            bn = f'{bone}_s{int(s0 * 10)}'
            m.bone_cm(bn, bone, xc, yc, 0, rot=[-math.degrees(th), 0, 0] if th > 0 else None)
            ov = 0.06 if th > 0 else 0.0
            rb(bn, 'y', xc - depth / 2, xc + depth / 2, yc - h / 2 - ov, yc + h / 2 + ov, -hz, hz, 0.4, 'mag', part, n=1)
            if s0 > 0.5 or h > 2:                                                              # 옆 세로 줄 3개 (기준 그림) — 우물 아래만
                y_hi = yc + h / 2 + ov if s0 > 0.5 else top - 4.3
                for f in (0.27, 0.5, 0.73):
                    xr = xc - depth / 2 + depth * f
                    m.box(bn, xr - 0.16, xr + 0.16, yc - h / 2 - ov, y_hi, -hz - 0.06, hz + 0.06, 'mag_dark', part + '_rib')
        sl = st + seg * nseg; a = (sl - st) / R
        xb = (MX0 + MX1) / 2 + R * (1 - math.cos(a)); yb = top - st - R * math.sin(a)
        bn = f'{bone}_floor'
        m.bone_cm(bn, bone, xb, yb, 0, rot=[-math.degrees(a), 0, 0])
        rb(bn, 'y', xb - depth / 2 - 0.3, xb + depth / 2 + 0.35, yb - 0.55, yb + 0.05, -hz - 0.12, hz + 0.12, 0.3, 'mag_plate', part + '_floor', n=2)
        m.box(bn, xb - depth / 2 - 0.1, xb + depth / 2 + 0.1, yb + 0.05, yb + 0.25, -hz - 0.04, hz + 0.04, 'mag_plate', part + '_floor')   # 바닥판 걸이
        m.box(bone, MX0 + 0.3, MX1 - 0.4, top - 0.1, top + 0.35, -hz + 0.2, hz - 0.2, 'mag', part + '_lips')
    def mag_ref(bone, part):
        mo = REF['mag']['outer']
        m.outline_solid(bone, part, mo, zc=0.0, wz=MZ, tb=0.6, r=0.32, mat='mag', part=part, fill_step=0.6, inset=0.45, Yfn=A, n=1)
        yt = max(p[1] for p in mo); sp = ring_span(mo, yt - 0.15)
        rb(bone, 'y', sp[0] + 0.05, sp[1] - 0.05, A(yt - 0.3), A(-2.2), -MZ, MZ, 0.3, 'mag', part, n=1)            # 우물 속 윗부분
        m.box(bone, sp[0] + 0.3, sp[1] - 0.4, A(-2.3), A(-1.95), -MZ + 0.2, MZ - 0.2, 'mag', part + '_lips')
        yb = min(p[1] for p in mo)
        for f in (0.27, 0.5, 0.73):                                                                  # 옆 세로 줄 3 (앞뒤선 사이 비율 → 휨을 그대로 따라감)
            pts = []
            for y in np.arange(yt - 0.4, yb + 1.3, -0.9):
                spn = ring_span(mo, y)
                if spn: pts.append((spn[0] + f * (spn[1] - spn[0]), y))
            for i in range(len(pts) - 1):
                (x0, y0), (x1, y1) = pts[i], pts[i + 1]
                Ls = math.hypot(x1 - x0, y1 - y0); phi = math.degrees(math.atan2(y1 - y0, x1 - x0))
                bn = f'{part}_rib{int(f * 100)}_{i}'
                m.bone_cm(bn, bone, x0, A(y0), 0, rot=[-phi, 0, 0])
                m.box(bn, x0 - 0.05, x0 + Ls + 0.05, A(y0 - 0.15), A(y0 + 0.15), -MZ - 0.06, MZ + 0.06, 'mag_dark', part + '_rib')
    mag('mag_standard', part='mag')
    mag('mag_extended_1', extra=4.8, part='mag_x1')
    mag('mag_extended_2', extra=9.6, part='mag_x2')
    mag('mag_extended_3', extra=4.8, wide=True, part='mag_x3')
    mag('additional_magazine', part='mag_add')
    m.tube('bullet_in_mag', MX0 + 0.7, MX0 + 3.4, A(-1.95), 0.3, 0.46, 10, 'brass', 'mag_round')
    m.tube('bullet_in_mag', MX0 + 3.4, MX0 + 4.2, A(-1.95), 0.3, 0.36, 10, 'copper', 'mag_round_head')
    return m

if __name__ == '__main__':
    import pickle, os
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/k2c1/k2c1_geo.json'
    os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(512, 512, D=2); n = m.export(out)          # TaCZ 소총과 같은 2 px/단위
    pickle.dump(m.maps, open(out + '.maps.pkl', 'wb'))
    print('cubes', n, 'D', D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(128, 128, D=0.5); n = m.export(lout)
    pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb'))
    print('lod cubes', n, 'D', D)

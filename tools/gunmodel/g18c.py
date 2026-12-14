"""글록 18C — 잠식 모델 (요구 #302). 실총 제원(전체 길이 ≈ 20cm · 총열 11.4cm · 슬라이드 너비 2.54cm · 높이 13.8cm(탄창 포함))
과 사진 자료(옆 · 비스듬 · 위 · 긴 탄창)로 새로 짬. TaCZ tacz:glock_17 은 축척 · 뼈 이름만 참고 (파일 복사 없음).
사용자 선택: 새것 깨끗한 검정 · 19발 기본 + 확장 24/31/33 · 이름 '글록 18C' · 전리품만. 모델에 상표 · 글자 없음 (조정간 표시는 점).
cm 설계: X = 프레임 뒤끝 0 → 총구 +, Y = 위 (총열 축 AX = 20), Z = 총의 왼쪽 +."""
import sys, math
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

AX = 20.0
S, Z0, Y0, YB = 0.5, 3.0, 5.35, 20.0
LOD_SKIP = {'serration', 'port', 'rail_slot', 'dot', 'pin', 'mag_window', 'groove', 'texture_rib', 'mag_round', 'mag_round_head', 'sel_dot'}
SW = 1.27          # 슬라이드 반너비 (2.54cm)
FW = 1.2           # 프레임 위 (슬라이드 밑) 반너비
GW = 1.42          # 손잡이 반너비 (2.84cm)
MZ = 0.92          # 탄창 반너비
GRIP_ANG = 19.0    # 손잡이 앞면 · 탄창 기울기 (사진 측정 18.9°)

def build(lod=False):
    """실물 사진(18C 왼쪽 정측면 1280×918 · 뒤 · 앞 · 위 · 접합부 확대 등 16장) 측정값으로 짬.
    사진 좌표: L = 슬라이드 뒤끝에서 앞으로(cm), D = 슬라이드 위에서 아래로(cm) → X = 0.7 + L, Y = 1.2 − D (Y 는 총열 축 기준)."""
    m = Model('geometry.g18c' + ('_lod' if lod else ''), S=S, Z0=Z0, Y0=Y0, YB=YB, lod=lod, lod_skip=LOD_SKIP)
    g = m.g; rb = m.rbox
    A = lambda dy: AX + dy
    T16 = 16
    SX0, SX1, SY0, SY1 = 0.7, 19.3, -0.96, 1.2                                 # 슬라이드 (사진: 높이 2.16)
    ST = SY1 + 0.41                                                             # 가늠자 · 가늠쇠 위끝
    th = math.radians(GRIP_ANG); c_, s_ = math.cos(th), math.sin(th)
    GO = (7.1, -5.9)                                                            # 앞손잡이 위 (방아쇠울 뒤 아래와 만나는 곳)
    def gw(a, t): return (GO[0] + a * c_ - t * s_, GO[1] - a * s_ - t * c_)   # a: 앞(+) · t: 손잡이 따라 아래
    def interp(pts, y):                                                         # 위→아래 점 목록에서 y 의 x
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            if y1 <= y <= y0: return x0 + (y - y0) / (y1 - y0) * (x1 - x0)
        return pts[-1][0] if y < pts[-1][1] else pts[0][0]
    GBOT = -11.6                                                                # 손잡이 바닥 (수평)
    BACK = [(0.83, -2.0), (0.57, -4.35), (0.18, -6.7), (-0.26, -9.3), (-0.62, -11.6)]   # 뒤 손잡이 (사진)
    def bx(y): return interp(BACK, y) - (0.1 * math.sin(math.pi * (-y - 7.5) / 4.1) if -11.6 < y < -7.5 else 0.0)
    def fx(y):                                                                  # 앞 손잡이: 손가락 사이 볼록 3
        t = (GO[1] - y) / c_; x = GO[0] - t * s_
        return x + sum(0.17 * math.exp(-((t - tc) / 0.36) ** 2) for tc in (1.85, 3.3, 4.75))
    MPV = (3.3, A(-6.5))
    # ================= 뼈대 (TaCZ 권총 구조)
    GX = 3.6                                                                   # 손잡이 가운데쯤 (오른손)
    m.bone_cm('root', None, GX, A(-6.0))
    m.bone_cm('mag_and_lefthand', 'root', *MPV)
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 0)); m.bone('lefthand_pos', 'lefthand', (0, 8, 0))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', *MPV)
    m.bone_cm('magazine', 'mag_and_bullet', *MPV)
    for n in ('mag_standard', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'bullet_in_mag'):
        m.bone_cm(n, 'magazine', *MPV)
    m.bone_cm('gun_and_righthand', 'root', GX, A(-6.0))
    m.bone('righthand', 'gun_and_righthand', (6, 19, 0)); m.bone('righthand_pos', 'righthand', (0, 8, 0))
    m.bone_cm('g18c', 'gun_and_righthand', GX, A(-6.0))
    m.bone_cm('frame', 'g18c', GX, AX)
    m.bone_cm('grip', 'g18c', GX, AX)
    m.bone_cm('slide', 'g18c', 10.0, AX)                                        # 뒤로 미끄러짐 (사격 · 장전)
    m.bone_cm('barrel', 'g18c', 19.0, AX)                                       # 회전 중심 = 총구 쪽 (쏠 때 뒤가 내려감)
    m.bone_cm('trigger', 'g18c', 8.75, A(-2.85))
    m.bone_cm('selector', 'slide', 2.38, A(-0.07), SW)                           # 조정간 (슬라이드 뒤 왼쪽 큰 원판)
    m.bone_cm('slide_stop', 'g18c', 6.95, A(-1.2), FW)
    m.bone_cm('mag_release', 'g18c', 6.95, A(-4.7), FW)
    m.bone_cm('bullet_in_barrel', 'barrel', 9.0, AX)
    m.bone_cm('constraint', 'g18c', GX, A(1.0))
    m.bone_cm('positioning2', 'g18c', 19.4, AX)
    m.bone_cm('muzzle_pos', 'positioning2', 19.4, AX)
    m.bone_cm('muzzle_flash', 'positioning2', 20.0, AX)
    m.bone('shell', 'positioning2', g(8.9, A(0.8), -1.0))
    m.bone_cm('scope_pos', 'slide', 5.6, A(SY1 + 0.02))                         # 권총 조준기 자리 (슬라이드 위 뒤쪽)
    m.bone('laser_pos', 'positioning2', g(15.4, A(-2.7), 0), rot=[0, 0, -180]) # 아래 레일
    m.bone_cm('additional_magazine', 'root', *MPV)
    iron = np.array([0.0, g(0, A(ST))[1], g(2.1, 0)[2] + 11.5])                # 눈 = 가늠자 뒤 23cm · 가늠자/가늠쇠 위끝 높이
    idle = np.array([0.88, g(0, A(5.95))[1], g(2.1, 0)[2] + 12.5])
    m.bone('camera', None, idle)
    m.bone('view', None, (0, 0, 0))
    m.bone('idle_view', 'view', idle, rot=[0, 0, -5])
    m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (16, 3, 0), rot=[0, 89.9, 0])
    m.bone('refit_extended_mag_view', 'view', (16, 1, -3), rot=[0, 112.5, 0])
    m.bone('refit_scope_view', 'view', (12, 7, 8), rot=[0, 47.5, 0])
    m.bone('refit_muzzle_view', 'view', (16, 5.35, -18), rot=[0, 120, 0])
    m.bone('refit_laser_view', 'view', (12, 3.38, -10), rot=[0, 120, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(GX, A(-5.0)))
    m.bone('fixed', 'positioning', g(10, A(-3)) + np.array([0.7, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(10, A(-11.6)))
    m.cube_geo('lefthand_pos', np.array([-8, 8, -2]), np.array([-4, 20, 2]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, -2]), np.array([8, 20, 2]), 'arm', 'arm')

    # ================= 슬라이드 0.7~19.3 (18.6) · −1.05~+1.25 · 너비 2.54 — 옆면 평평 · 위 모서리 비스듬 · 앞 아래 비스듬
    SL = 'slide'
    WX0, WX1, WZ = 14.7, 17.8, 0.42                                             # 18C 보정 창 (위 앞, 사진 L 14.0~17.1)
    PX0, PX1 = 7.0, 10.8                                                        # 배출구 (오른쪽 위)
    YM = 0.3                                                                    # 배출구 아래 끝 높이
    rb(SL, 'x', SX0, 18.95, A(SY0), A(YM + 0.2), -SW, SW, 0.16, 'steel_dark', 'slide', n=2)      # 아래 몸
    rb(SL, 'x', SX0, PX0, A(YM), A(SY1), -SW, SW, 0.32, 'steel_dark', 'slide', n=3)              # 위 (배출구 뒤)
    rb(SL, 'x', PX0 - 0.1, WX0, A(YM), A(SY1), -0.05, SW, 0.32, 'steel_dark', 'slide', n=3)      # 위 왼쪽 반
    rb(SL, 'x', PX1, WX0 + 0.05, A(YM), A(SY1), -SW, 0.05, 0.32, 'steel_dark', 'slide', n=3)     # 위 오른쪽 (배출구 앞)
    for sz in (1, -1):
        rb(SL, 'x', WX0 - 0.05, WX1 + 0.05, A(-0.2), A(SY1), *sorted((sz * WZ, sz * SW)), 0.3, 'steel_dark', 'slide', n=3)
    rb(SL, 'x', WX1, SX1, A(YM), A(SY1), -SW, SW, 0.3, 'steel_dark', 'slide', n=3)              # 창 앞
    rb(SL, 'x', 18.9, SX1, A(-0.62), A(YM + 0.2), -SW, SW, 0.2, 'steel_dark', 'slide', n=2)       # 앞 아래 비스듬
    m.box(SL, WX0, WX1, A(-1.0), A(-0.55), -WZ, WZ, 'steel_dark', 'slide')
    m.tube(SL, SX1 - 0.02, SX1 + 0.01, A(-0.62), 0, 0.2, 8, 'hole', 'bore')                     # 복좌 스프링 막대 구멍
    m.box(SL, PX0, PX1, A(SY1 - 0.12), A(SY1 - 0.02), -SW + 0.08, -0.05, 'hole', 'port')
    # 뒤 미끄럼 홈 (사진 픽셀 측정: X 1.62~5.08 에 7줄 · 간격 0.494 · 톱니 모양 = 넓은 얕은 홈 0.3 + 뒤쪽 깊은 선 0.07)
    #   왼쪽은 가운데 3줄 자리(X 2.67~3.98)가 조정간 판 (홈 없이 앞뒤 가는 테두리 선만)
    for k in range(7):
        x1 = 5.08 - k * 0.494; x0 = x1 - 0.31
        for sz in (1, -1):
            if sz == 1 and 2 <= k <= 4: continue
            m.box(SL, x0, x1, A(SY0 + 0.1), A(SY1 - 0.07), *sorted((sz * (SW - 0.04), sz * (SW + 0.01))), 'groove_s', 'serration')
            m.box(SL, x0, x0 + 0.06, A(SY0 + 0.1), A(SY1 - 0.07), *sorted((sz * (SW - 0.08), sz * (SW + 0.012))), 'groove_d', 'serration')
    for xx in (2.67, 3.98):
        m.box(SL, xx - 0.03, xx + 0.03, A(SY0 + 0.1), A(SY1 - 0.07), SW - 0.02, SW + 0.012, 'groove_s', 'serration')
    # 가늠자 (뒤 L 1.0~1.8, U 자 흰 테두리) · 가늠쇠 (앞 L 17.3~17.8, 흰 점)
    RS = 'rear_sight'; m.bone_cm(RS, SL, 1.85, A(SY1))                         # 사진 L 0.73~1.71 · 높이 0.45 · 앞뒤 비스듬
    rb(RS, 'x', 1.35, 2.35, A(SY1 - 0.05), A(ST - 0.2), -0.62, 0.62, 0.1, 'steel_dark', 'rear_sight', n=1)
    rb(RS, 'x', 1.47, 2.2, A(ST - 0.22), A(ST), -0.62, 0.62, 0.08, 'steel_dark', 'rear_sight', n=1)
    m.box(RS, 1.32, 2.38, A(ST - 0.24), A(ST + 0.02), -0.13, 0.13, 'hole', 'rs_notch')
    for sz in (1, -1):
        m.box(RS, 1.44, 1.48, A(ST - 0.26), A(ST - 0.03), *sorted((sz * 0.13, sz * 0.2)), 'dot_w', 'dot')
    m.box(RS, 1.44, 1.48, A(ST - 0.32), A(ST - 0.24), -0.2, 0.2, 'dot_w', 'dot')
    FS = 'front_sight'; m.bone_cm(FS, SL, 18.3, A(SY1))
    rb(FS, 'x', 18.1, 18.5, A(SY1 - 0.05), A(ST), -0.17, 0.17, 0.06, 'steel_dark', 'front_sight', n=1)
    m.box(FS, 18.07, 18.11, A(ST - 0.24), A(ST - 0.08), -0.08, 0.08, 'dot_w', 'dot')
    # 추출기 (오른쪽 배출구 옆)
    m.box(SL, PX0 - 1.4, PX0 + 0.2, A(0.75), A(1.0), -SW - 0.04, -SW + 0.02, 'steel', 'extractor')
    # 조정간 (사진 확대: 원판 중심 L 1.75 · D 1.22 · 반지름 0.73 · 레버 길이 2.1 폭 0.28 · 위앞 ↗ 44°) · 단발 점 1 (L 2.73 위) · 연발 점 2 (L 2.97/3.21 아래)
    SE = 'selector'
    m.ltube(SE, 2.38, A(-0.07), SW - 0.02, SW + 0.08, 0.74, 20, 'steel_dark', 'selector')
    m.bone_cm('selector_lever', SE, 2.38, A(-0.07), SW, rot=[44, 0, 0])
    rb('selector_lever', 'z', 2.24, 2.52, A(-0.9), A(1.2), SW + 0.06, SW + 0.22, 0.07, 'steel_dark', 'selector', n=2)
    m.box('selector_lever', 2.35, 2.41, A(-0.82), A(1.12), SW + 0.215, SW + 0.225, 'steel', 'selector')     # 레버 등 (밝은 모서리)
    m.box(SL, 3.33, 3.41, A(0.79), A(0.87), SW - 0.01, SW + 0.015, 'dot_w', 'sel_dot')
    for dx in (3.61, 3.86):
        m.box(SL, dx - 0.045, dx + 0.045, A(-0.87), A(-0.79), SW - 0.01, SW + 0.015, 'dot_w', 'sel_dot')

    # ================= 총열 (총구가 슬라이드 앞으로 0.12 나옴 · 보정 구멍 4) · 약실 덮개
    B = 'barrel'
    m.tube(B, 6.7, SX1 + 0.12, AX, 0, 0.6, T16, 'steel', 'barrel', caps=(False, True))
    m.tube(B, SX1 + 0.1, SX1 + 0.13, AX, 0, 0.42, 14, 'hole', 'bore')
    rb(B, 'x', PX0 + 0.05, PX1 - 0.1, A(-0.55), A(SY1 - 0.08), -0.62, 0.62, 0.2, 'steel', 'hood', n=1)
    for k, (x, w) in enumerate(((15.1, 0.2), (15.75, 0.25), (16.45, 0.3), (17.2, 0.35))):
        m.box(B, x - w / 2, x + w / 2, A(0.5), A(0.63), -0.2, 0.2, 'hole', 'port')
    m.tube('bullet_in_barrel', 7.0, 8.6, AX, 0, 0.45, 10, 'brass', 'case')
    m.tube('bullet_in_barrel', 8.6, 9.3, AX, 0, 0.36, 10, 'copper', 'head')

    # ================= 프레임 (검정 플라스틱)
    F = 'frame'
    # ---- 사진 윤곽 (tools/gundocs/ref_g18c/g18c_ref_left.json: 18C 왼쪽 정측면 사진에서 픽셀로 뽑은 앞 · 뒤 윤곽, 0.026cm/px)
    import json, os
    REF = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'gundocs', 'ref_g18c', 'g18c_ref_left.json')))
    def smooth(pts, k=5):
        xs = np.array([p[0] for p in pts]); ys = np.array([p[1] for p in pts])
        xp = np.convolve(np.pad(xs, k // 2, mode='edge'), np.ones(k) / k, mode='valid')
        return list(zip(xp, ys))
    FR = [(x, y) for x, y in REF['left']][::3]; BK_ = [(x, y) for x, y in REF['right']][::3]
    YDC = -2.72                                                                 # 먼지 덮개 밑 (울 위)
    FR_dc = [(x, y) for x, y in FR if y > YDC]; FR_lo = smooth([(x, y) for x, y in FR if y <= YDC and y > -11.62], 3)
    BK_s = smooth([(x, y) for x, y in BK_ if y > -11.62], 5)
    OUT = [(FR_dc[0][0], SY0)] + FR_dc + [(FR_dc[-1][0], YDC), (12.95, YDC)] + FR_lo + \
          [(4.92, -11.66), (4.7, -11.72), (-0.25, -11.72), (-0.5, -11.62)] + BK_s[::-1] + [(BK_s[0][0], SY0)]
    # 방아쇠울 구멍 (사진: 앞 · 아래는 뽑은 값, 위 −2.86 · 뒤 7.93 — 방아쇠가 위에 붙어 있어 뒤 위는 직접)
    HF = smooth([(x, y) for x, y in zip([p[0] for p in REF['hole_front']], [p[1] for p in REF['hole_front']])][::2], 3)
    HR = [(x, y) for x, y in zip([p[0] for p in REF['hole_rear']], [p[1] for p in REF['hole_rear']]) if y < -3.95][::2]
    HOLE = [(10.9, -2.86)] + [p for p in HF if p[1] < -2.95] + HR[::-1] + [(7.93, -3.9), (8.05, -2.95), (8.2, -2.86)]
    def hp(pl, a, b, c):                                                        # 다각형 ∩ (a·x + b·y < c)
        out = []
        for k in range(len(pl)):
            P0, P1 = pl[k], pl[(k + 1) % len(pl)]; f0 = a * P0[0] + b * P0[1] - c; f1 = a * P1[0] + b * P1[1] - c
            if f0 < 0: out.append(P0)
            if (f0 < 0) != (f1 < 0): t = f0 / (f0 - f1); out.append((P0[0] + t * (P1[0] - P0[0]), P0[1] + t * (P1[1] - P0[1])))
        return out
    def clip(pl, *hs):
        for h_ in hs: pl = hp(pl, *h_)
        return pl
    # 먼지 덮개 (앞 레일부 X 14.4~ 는 옆이 0.05 들어감 · 홈 2줄)
    m.loft_solid(F, 'dc', clip(OUT, (-1, 0, -8.8), (0, -1, -YDC - 0.02)), angle=90.0, step=0.6, wz=FW, r=0.26, mat='poly', part='frame', Yfn=A, n=2, dmax=0.06, hmin=0.12)
    for sz in (1, -1):
        m.box(F, 14.45, 19.25, A(-1.95), A(-1.78), *sorted((sz * (FW - 0.06), sz * (FW + 0.005))), 'groove_p', 'groove')
        m.box(F, 14.45, 19.2, A(-2.17), A(-2.1), *sorted((sz * (FW - 0.03), sz * (FW + 0.005))), 'groove_p', 'groove')
        m.box(F, 14.2, 14.45, A(-2.65), A(-1.78), *sorted((sz * (FW - 0.03), sz * (FW + 0.005))), 'groove_p', 'groove')    # 레일부 뒤 비스듬 끝
    m.box(F, 16.3, 16.65, A(-2.76), A(-2.52), -FW - 0.01, FW + 0.01, 'groove_p', 'rail_slot')
    # 방아쇠울 (너비 1.24)
    m.loft_solid(F, 'tg', clip(OUT, (-1, 0, -8.7), (0, 1, YDC + 0.03)), [clip(HOLE, (-1, 0, -8.75))], angle=90.0, step=0.25, wz=0.62, r=0.28, mat='poly', part='guard', Yfn=A, n=2, dmax=0.05, hmin=0.07)
    # 위 몸통 · 이음 띠 · 손잡이 (가로 조각) — 구멍은 같이 빼서 울 뒤벽만 남김
    HOLEc = clip(HOLE, (1, 0, 8.85))
    m.loft_solid(F, 'up', clip(OUT, (1, 0, 8.9), (0, -1, 3.85)), [HOLEc], angle=0.0, step=0.3, wz=FW + 0.05, r=0.4, mat='poly', part='frame', Yfn=A, n=2, dmax=0.035, hmin=0.05)
    m.loft_solid('grip', 'gband', clip(OUT, (1, 0, 8.9), (0, 1, -3.72), (0, -1, 4.62)), [HOLEc], angle=0.0, step=0.3, wz=GW - 0.08, r=0.55, mat='poly', part='grip', Yfn=A, n=3, dmax=0.05, hmin=0.07)
    m.loft_solid('grip', 'grip', clip(OUT, (1, 0, 8.9), (0, 1, -4.45)), [HOLEc], angle=0.0, step=0.3, wz=GW, r=0.6, mat='poly', part='grip', Yfn=A, n=3, dmax=0.05, hmin=0.07)
    # 손잡이 바닥: 탄창 뒤 빈 속 (실물 = 뒤손잡이 안이 비어 아래로 열림) · 탄창 구멍 테두리
    m.box(F, -0.3, 0.45, A(-11.74), A(-11.68), -GW + 0.2, GW - 0.2, 'hole', 'magwell')
    # 노리쇠 멈치 아래 프레임 턱 (사진: 멈치 밑 둥근 받침)
    rb(F, 'x', 5.55, 7.17, A(-2.12), A(-1.72), FW, FW + 0.07, 0.15, 'poly', 'frame', n=1)
    # 노리쇠 멈치 (L 5.1~6.25, 프레임 위끝 · 슬라이드 밑선) · 분해 레버 (L 10.0~10.4, 세로 줄무늬 판) · 탄창 멈치 (L 6.0~6.5, D 5.5~6.4) · 핀
    rb('slide_stop', 'x', 5.87, 6.9, A(-1.69), A(-0.99), FW - 0.05, FW + 0.12, 0.18, 'steel', 'slide_stop', n=2)
    for k in range(4):
        m.box('slide_stop', 5.95, 6.82, A(-1.12 - k * 0.14), A(-1.08 - k * 0.14), FW + 0.11, FW + 0.125, 'groove_p', 'groove')
    for sz in (1, -1):
        rb(F, 'y', 10.7, 11.1, A(-2.3), A(-1.3), *sorted((sz * (FW - 0.05), sz * (FW + 0.08))), 0.08, 'steel', 'takedown', n=1)
        for k in range(4):
            yy = -1.45 - k * 0.24
            m.box(F, 10.72, 11.08, A(yy - 0.04), A(yy + 0.04), *sorted((sz * (FW + 0.07), sz * (FW + 0.095))), 'groove_p', 'groove')
        m.ltube(F, 9.2, A(-2.05), *sorted((sz * (FW - 0.02), sz * (FW + 0.04))), 0.2, 12, 'poly_dark', 'pin')     # 방아쇠 핀 (사진: 테 있는 둥근 머리)
        m.ltube(F, 9.2, A(-2.05), *sorted((sz * (FW + 0.035), sz * (FW + 0.045))), 0.1, 8, 'steel', 'pin')
        m.ltube(F, 2.69, A(-3.85), *sorted((sz * (FW + 0.05), sz * (FW + 0.14))), 0.11, 8, 'steel', 'pin')     # 뒤 핀
    rb('mag_release', 'z', 6.7, 7.2, A(-5.15), A(-4.25), FW + 0.05, FW + 0.3, 0.12, 'poly_dark', 'mag_release', n=1)
    for k in range(3):
        m.box('mag_release', 6.72, 7.18, A(-4.45 - k * 0.25), A(-4.4 - k * 0.25), FW + 0.29, FW + 0.31, 'groove_p', 'groove')
    # 방아쇠 (L 7.4~8.5 · 앞면 볼록 휜 날 · 가운데 안전 날)
    TR = 'trigger'
    m.bone_cm('trigger_lo', TR, 8.75, A(-2.85), 0, rot=[0, 0, 0])
    TRP = [(8.45, -2.86), (8.95, -2.86), (8.8, -3.4), (8.68, -3.82), (8.83, -4.14), (8.96, -4.45), (9.12, -4.77), (9.05, -4.95), (8.78, -5.0), (8.57, -4.93), (8.41, -4.77), (8.2, -4.45), (8.1, -4.14), (8.05, -3.82), (8.15, -3.4), (8.3, -2.95)]
    m.loft_solid('trigger_lo', 'trg', TRP, angle=90.0, step=0.1, wz=0.24, r=0.1, mat='poly_dark', part='trigger', Yfn=A, n=1, dmax=0.04, hmin=0.05)
    m.box('trigger_lo', 8.7, 8.95, A(-4.4), A(-3.3), -0.05, 0.05, 'poly_dark', 'trigger')              # 안전 날

    # ================= 탄창 (몸통은 손잡이 앞면과 나란히 19° · 바닥판은 수평 · 바닥판 L −0.1~5.1)
    def mag(bone, extra=0.0, part='mag'):
        """탄창: 몸통 = 손잡이 앞면과 나란히 기운 둥근 상자 (위는 축에 수직 = 실물 탄창 입) · 아래 쐐기로 수평 바닥에 맞춤
        · 바닥판 = 수평, 사진 X 0.55~4.95 · 너비 2.74 (손잡이 바닥과 거의 같음) · 손잡이 바닥과 0.03 틈 (결합선)."""
        yb = -11.78 - extra * c_                                                   # 몸통 아래 (바닥판 위 · 손잡이 바닥 −11.72 와 0.06 결합선)
        fa, ba = 0.35, 3.95                                                        # 앞손잡이 선에서 뒤로 (앞면 · 뒷면)
        def tw(a, y): return (GO[1] - y - a * s_) / c_                             # a(앞+) 선 위 세계 y 의 t
        def wp(a, t): return (GO[0] + a * c_ - t * s_, GO[1] - a * s_ - t * c_)
        tb = bone + '_tilt'; m.bone_cm(tb, bone, GO[0], A(GO[1]), 0, rot=[GRIP_ANG, 0, 0])
        Xl = lambda a: GO[0] + a; Yl = lambda t: A(GO[1] - t)
        tB = tw(-fa, yb); tT = tw(-fa, -1.55)                                       # 앞 아래 (몸통 바닥면은 축에 수직 → 앞이 가장 낮음) · 앞 위
        rb(tb, 'y', Xl(-ba), Xl(-fa), Yl(tB), Yl(tT), -MZ, MZ, 0.28, 'mag', part, n=2)
        # 뒤 아래 쐐기 (몸통 바닥면 ~ 수평 바닥 사이, 뒤쪽 삼각형)
        F0 = wp(-fa, tB); Rp = wp(-ba, tB); R0 = (wp(-ba, tw(-ba, yb))[0], yb)
        m.loft_solid(bone, part + '_w', [F0, R0, Rp], angle=0.0, step=0.3, wz=MZ - 0.02, r=0.2, mat='mag', part=part, Yfn=A, n=1, dmax=0.05, hmin=0.06)
        # 바닥판 (수평 · 둥근 모서리 · 앞 턱 · 뒤 턱)
        x1 = F0[0] + 0.05; x0 = (0.3 if extra == 0 else R0[0] - 0.12)
        rb(bone, 'x', x0, x1, A(yb - 0.5), A(yb), -GW + 0.08, GW - 0.08, 0.14, 'poly', part + '_floor', n=2)      # 바닥판 (사진 두께 0.5)
        rb(bone, 'x', x1 - 0.22, x1 + 0.04, A(yb - 0.5), A(yb - 0.05), -GW + 0.1, GW - 0.1, 0.1, 'poly', part + '_floor', n=1)  # 앞 턱 (손가락 걸이)
        m.box(bone, x0 + 0.1, x1 - 0.15, A(yb), A(yb + 0.065), -GW + 0.16, GW - 0.16, 'groove_p', part + '_floor')   # 손잡이와 바닥판 사이 어두운 결합선
        m.box(bone, x0 + 0.25, x1 - 0.3, A(yb - 0.52), A(yb - 0.48), -0.45, 0.45, 'groove_p', part + '_floor')     # 바닥 가운데 홈
        if extra > 0:                                                            # 손잡이 밖으로 나온 몸통: 뒤 탄 확인 구멍
            for k in range(int(extra / 1.1)):
                t = tw(-ba, -11.75) + 0.6 + k * 1.1
                if t > tw(-ba, Rp[1]) - 0.6: break
                for sz in (1, -1):
                    m.box(tb, Xl(-ba + 0.12), Xl(-ba + 0.42), Yl(t + 0.12), Yl(t - 0.12), *sorted((sz * (MZ - 0.02), sz * (MZ + 0.01))), 'hole', 'mag_window')
    mag('mag_standard', 0.0, 'mag'); mag('additional_magazine', 0.0, 'mag_add')
    mag('mag_extended_1', 2.6, 'mag_x1'); mag('mag_extended_2', 6.2, 'mag_x2'); mag('mag_extended_3', 7.3, 'mag_x3')
    m.tube('bullet_in_mag', 3.7, 5.5, A(-1.72), 0, 0.42, 10, 'brass', 'mag_round')
    m.tube('bullet_in_mag', 5.5, 6.1, A(-1.72), 0, 0.33, 10, 'copper', 'mag_round_head')
    return m

if __name__ == '__main__':
    import pickle, os
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/g18c/g18c_geo.json'
    os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(512, 512, D=4); n = m.export(out)
    pickle.dump(m.maps, open(out + '.maps.pkl', 'wb'))
    print('cubes', n, 'D', D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(64, 64, D=0.5); n = m.export(lout)
    pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb'))
    print('lod cubes', n, 'D', D)

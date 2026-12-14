"""RPK-16 경기관총 (몰 보스 '비다'의 총) — 잠식 모델 2판 (12/12, 처음부터 다시).
기준 = 사용자 RPK-16 사진(왼쪽 면). K2C1 처럼 '치수 확인 → 선 따기 → 대조':
  · rpk16_ref.py  : 사진 실루엣 자동 추출 · 보정 (386px = 107.6cm, 1cm = 3.597px, 총열 축 y 39.0)
  · rpk16_trace.json : 어두운 부위(손잡이 · 탄창 앞뒤선 · 개머리)는 밝기값을 줄마다 읽어 손으로 딴 선 (cm)
  · 탄창 곡선 = 딴 앞뒤선에 맞춤 (오차 1.2mm): 위 중심 35.8, 처음 2.1°, 반지름 42, 폭 6.95, 길이 19.35 (6L31 60발 4열)
  · rpk16_check.py : 8배 고화질 사진 위에 모델 윤곽(파랑) · 딴 선(빨강) 겹쳐 확인
만드는 방식 (TaCZ AK-12 · K2C1 참고): 강철은 각지게 + 리벳 · 이음선 · 레일 이빨, 폴리머는 둥근 모서리, 강철 = 회색 · 폴리머 = 더 어두움.
cm 설계: X = 개머리 끝 0 → 총구 +, Y = 위 (총열 축 AX = 20), Z = 총의 왼쪽 +. 글자 · 각인 · 상표 없음.
  개머리 0~19.7 (관 Ø2.2 + 위 몸통 · 아래 몸통 · 비스듬한 버팀대 · 고무 받침, 오른쪽으로 접힘) · 총몸 19.6~42.4 (−4.0 ~ +3.3, 레일 끝 +4.05)
  손잡이 20.2~27 · 바닥 −14.3 · 방아쇠울 26.9~31.5 · 탄창 멈치 31.4~32.4 · 탄창 32.3~44.2 · 바닥 −21.4
  총열 덮개 42.2~62.3 (+3.3 / −2.6, 위 레일 · 사선 숨구멍 2무리 · 긴 홈 · 아래 짧은 레일) · 가늠쇠 뭉치 62.2~67.6 (기둥 65.8, 끝 +6.15)
  총열 Ø1.9 ~88.2 (77.5 고리) · 총구 제동기 88.2~107.6 (앞뒤 고리 Ø3.65 · 몸통 Ø2.8 · 구멍 줄) · 도트사이트 28.6~36.3 (앞 갓 끝 +9.2)"""
import sys, math
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

AX = 20.0
S, Z0, Y0, YB = 0.5, 17.0, 9.5, 20.0
LOD_SKIP = {'rail_tooth', 'rivet', 'hg_slot', 'hg_vent', 'mb_port', 'mag_rib', 'mag_round', 'pin', 'screw', 'grip_cap', 'lever_tab',
            'turret', 'knob', 'seam', 'fs_ear', 'mag_spine', 'stock_slot', 'grip_groove', 'dovetail'}
WITH_BRAKE = False              # 긴 총구 제동기 (사진의 긴 원통) — 뺌 · 대신 작은 소염기 (12/12)
GX = 24.2                       # 오른손 = 손잡이
MX, MY = 36.0, -4.0             # 탄창 뼈 자리 (총몸 아래 가운데)
import json, os
SEL_HX, SEL_HY, SEL_LEN = 23.2, -1.27, 6.85    # 조정간 축 · 레버 길이 (cm, 사진 잼)
SEL_AUTO, SEL_SEMI = 16.0, 24.0                 # 조정간 각도 (안전 0 · 연발 · 단발)
TR = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'rpk16_trace.json')))   # 사진에서 딴 선 (cm)

def build(lod=False):
    m = Model('geometry.rpk16' + ('_lod' if lod else ''), S=S, Z0=Z0, Y0=Y0, YB=YB, lod=lod, lod_skip=LOD_SKIP)
    g = m.g; rb = m.rbox
    A = lambda dy: AX + dy
    # ================= 뼈대 (TaCZ 필수 이름)
    m.bone_cm('root', None, GX, A(-6.0))
    m.bone_cm('mag_and_lefthand', 'root', MX, A(MY))
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 0)); m.bone('lefthand_pos', 'lefthand', (0, 8, 0))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', MX, A(MY))
    m.bone_cm('magazine', 'mag_and_bullet', MX, A(MY))
    for n in ('mag_standard', 'mag_extended_1', 'mag_extended_2', 'mag_extended_3', 'bullet_in_mag'):
        m.bone_cm(n, 'magazine', MX, A(MY))
    m.bone_cm('gun_and_righthand', 'root', GX, A(-6.0))
    m.bone('righthand', 'gun_and_righthand', (6, 19, 0)); m.bone('righthand_pos', 'righthand', (0, 8, 0))
    m.bone_cm('rpk16', 'gun_and_righthand', GX, A(-6.0))
    for n in ('receiver', 'rail', 'handguard', 'barrel', 'grip', 'front_sight'):
        m.bone_cm(n, 'rpk16', GX, AX)
    m.bone_cm('muzzle_default', 'rpk16', 98.0, AX)
    m.bone_cm('sight', 'rpk16', 25.1, A(4.05))
    m.bone_cm('sight_folded', 'rpk16', 25.1, A(4.05))
    m.bone_cm('trigger', 'rpk16', 29.45, A(-3.9))
    m.bone_cm('selector', 'rpk16', SEL_HX, A(SEL_HY), -1.9)             # 조정간 축 (실물 RPK-16 오른쪽 사진을 잼: 총몸 높이 56% · 방아쇠울 뒤 0.9cm)
    m.bone_cm('bolt', 'rpk16', 39.35, A(0.3), -2.0)
    m.bone_cm('bullet_in_barrel', 'rpk16', 44.0, AX)
    m.bone_cm('stock', 'rpk16', 19.0, A(-1.5), -1.4)      # 접이 축 (오른쪽)
    m.bone_cm('stock_slide', 'stock', 19.0, A(-1.5))
    m.bone_cm('constraint', 'rpk16', GX, A(3.0))
    m.bone_cm('positioning2', 'rpk16', 98.0, AX)
    m.bone_cm('muzzle_pos', 'positioning2', 88.2, AX)
    m.bone_cm('muzzle_flash', 'positioning2', 93.3, AX)
    m.bone('shell', 'positioning2', g(36.0, A(0.4), -2.2))
    m.bone_cm('scope_pos', 'positioning2', 29.4, A(4.05))      # TaCZ sight_okp7 기준점 (몸체가 앞으로 9.5cm → 사진 자리 28~37)
    m.bone_cm('grip_pos', 'positioning2', 53.0, A(-3.1))
    m.bone('laser_pos', 'positioning2', g(57.0, A(1.0), -2.75), rot=[0, 0, -90])
    m.bone_cm('additional_magazine', 'root', MX, A(MY))
    iron = g(0, A(5.25), 0); iron[2] = g(25.1, 0)[2] + 3.5             # 눈 = 도트사이트 뒤 7cm, 점 높이
    idle = np.array([3.25, iron[1] + 0.4, g(GX, 0)[2] + 9.0])          # 대기 눈 = 손잡이 뒤 18cm (K2C1 과 같은 비율)
    m.bone('camera', None, idle)
    m.bone('view', None, (0, 0, 0))
    m.bone('idle_view', 'view', idle)
    m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (32, 10, -12), rot=[0, 89.9, 0])
    m.bone('refit_muzzle_view', 'view', (16, 10.5, -32), rot=[0, 120, 0])
    m.bone('refit_scope_view', 'view', (14, 17, -4), rot=[-25, 60, 0])
    m.bone('refit_grip_view', 'view', (16, 4, -22), rot=[20, 110, 0])
    m.bone('refit_mag_view', 'view', (16, 2, -12), rot=[15, 70, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(GX - 0.5, A(-6.5)))
    m.bone('fixed', 'positioning', g(50, A(-2)) + np.array([1.4, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(50, A(-22.0)))
    m.cube_geo('lefthand_pos', np.array([-8, 8, -2]), np.array([-4, 20, 2]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, -2]), np.array([8, 20, 2]), 'arm', 'arm')

    def lring(bone, Xc, Yc, Z0_, Z1_, ri, ro, n, mat, part, a0=0.0, a1=360.0):     # 옆(Z 축)에서 보이는 고리: 판 n 장을 옆면 안에서 돌려 세움
        if m.lod: n = max(8, n // 2)
        c = g(Xc, Yc, 0); w = 2 * ro * math.tan(math.pi / n) * S * 1.06
        for i in range(n):
            ang = i * 360.0 / n
            if not (a0 - 1e-6 <= ang <= a1 + 1e-6): continue
            lo = np.array([Z0_ * S, c[1] + ri * S, c[2] - w / 2]); hi = np.array([Z1_ * S, c[1] + ro * S, c[2] + w / 2])
            m.cube_geo(bone, lo, hi, mat, part, rot=[ang, 0, 0], pivot=np.array([0.0, c[1], c[2]]))
    def xring(bone, X0, X1, Yc, ri, ro, n, mat, part):                               # 총열 방향(X 축) 고리
        if m.lod: n = max(8, n // 2)
        c = g(0, Yc, 0); za = g(X1, Yc, 0)[2]; zb = g(X0, Yc, 0)[2]; w = 2 * ro * math.tan(math.pi / n) * S * 1.06
        for i in range(n):
            ang = i * 360.0 / n
            lo = np.array([c[0] - w / 2, c[1] + ri * S, min(za, zb)]); hi = np.array([c[0] + w / 2, c[1] + ro * S, max(za, zb)])
            m.cube_geo(bone, lo, hi, mat, part, rot=[0, 0, ang], pivot=np.array([c[0], c[1], (za + zb) / 2]))
    def seg(bone, name, x0, y0, x1, y1, t, w, mat, part, r=0.12, n=1, below=False, zc=0.0):     # (x0,y0)→(x1,y1) 기운 막대 (below=True 면 선 아래로 두께 t) · zc = 두께 방향 가운데
        L = math.hypot(x1 - x0, y1 - y0); ph = math.degrees(math.atan2(y1 - y0, x1 - x0))
        m.bone_cm(name, bone, x0, A(y0), zc, rot=[-ph, 0, 0])
        ya, yb = (y0 - t, y0) if below else (y0 - t / 2, y0 + t / 2)
        rb(name, 'x', x0 - 0.04, x0 + L + 0.04, A(ya), A(yb), zc - w, zc + w, r, mat, part, n=n)
    # ================= 피카티니 레일 (이 10mm 간격)
    def rail(bone, X0, X1, side, base_off, yc=AX, mat='steel', hw=1.06):
        bh = 0.3; th = 0.45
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

    # ================= 총몸 (AK 강판, 각진 모서리) 20.1~42.2
    R = 'receiver'
    # 아래 총몸 = 왼쪽 벽 + 오른쪽 벽(배출구 뚫림) + 바닥판(탄창 구멍 뚫림) — 찍어 만든 강판 (12/12 사용자: 탄창 결합 구멍 · 큰 배출구)
    PX0, PX1, PY0 = 33.0, 40.2, -1.0                                                                            # 배출구: X 33.0~40.2 · 아래 −1.0 · 위 = 덮개 (실물: 조정간 판 앞쪽 ~ 장전 손잡이)
    MW0, MW1 = 32.4, 40.3                                                                                       # 탄창 구멍: 멈치 ~ 앞 받침쇠
    rb(R, 'x', 20.4, 42.2, A(-4.0), A(1.2), 1.42, 1.75, 0.15, 'steel', 'receiver', n=1)                       # 왼쪽 벽
    rb(R, 'x', 20.4, 30.4, A(-4.0), A(1.2), -1.75, -1.42, 0.15, 'steel', 'receiver', n=1)                     # 오른쪽 벽 뒤
    rb(R, 'x', 30.4, PX0, A(-4.0), A(-0.25), -1.75, -1.42, 0.15, 'steel', 'receiver', n=1)                    # 장전 손잡이 홈 아래 (노리쇠 후퇴 때 손잡이가 지나감)
    rb(R, 'x', PX0, PX1, A(-4.0), A(PY0), -1.75, -1.42, 0.15, 'steel', 'receiver', n=1)                       # 배출구 아래
    rb(R, 'x', PX1, 42.2, A(-4.0), A(1.2), -1.75, -1.42, 0.15, 'steel', 'receiver', n=1)                      # 오른쪽 벽 앞 (앞 받침쇠 쪽)
    rb(R, 'x', 20.4, MW0, A(-4.0), A(-3.62), -1.75, 1.75, 0.2, 'steel', 'receiver', n=1)                      # 바닥판 (탄창 구멍 뒤까지)
    m.box(R, 21.2, MW1, A(-3.62), A(1.0), 1.36, 1.42, 'steel_dark', 'rcv_in')                                 # 안쪽 벽 (어두움 · 구멍으로 보임)
    m.box(R, 21.2, MW1, A(-3.62), A(PY0), -1.42, -1.36, 'steel_dark', 'rcv_in')
    rb(R, 'x', MW0 - 0.3, MW0 + 0.15, A(-4.0), A(-2.2), -1.4, 1.4, 0.1, 'steel', 'magwell', n=1)               # 탄창 구멍 뒤 벽 (멈치 받침)
    m.tube(R, 40.26, 40.32, AX, 0, 0.48, 12, 'hole', 'chamber')                                                 # 약실 구멍 (앞 받침쇠 뒷면 · 노리쇠가 물러나면 보임)
    rb(R, 'x', 23.45, 41.6, A(1.0), A(3.3), -1.66, 1.66, 0.75, 'steel', 'dust_cover', n=3)                   # 덮개 (AK-12 식 둥근 어깨)
    seg(R, 'dc_slope', 19.7, 1.15, 23.6, 3.3, 2.0, 1.66, 'steel', 'dust_cover', r=0.75, n=3, below=True)       # 덮개 뒤 비스듬한 면 (한 장 · 계단 없음)
    m.box(R, 20.0, 41.5, A(1.02), A(1.12), -1.8, 1.8, 'hole', 'seam')                                          # 덮개 이음선
    for zs in (-1, 1):                                                                                          # 탄창 위 AK 오목 자국 (양쪽)
        z0, z1 = (1.7, 1.78) if zs > 0 else (-1.78, -1.7)
        rb(R, 'z', 34.6, 38.8, A(-2.95), A(-1.35), z0, z1, 0.6, 'steel_dark', 'dimple', n=2)
    rb(R, 'x', 19.7, 21.2, A(-4.0), A(1.15), -1.75, 1.75, 0.5, 'steel', 'rear_trunnion', n=2)                # 뒤 받침쇠 (둥근 뒤 끝 · 몸통과 같은 폭 — 사진)
    for y in (-0.5, -1.7, -2.9):                                                                                # 뒤 끝 세로 리벳 3개 (사진)
        m.ltube(R, 20.45, A(y), -1.8, 1.8, 0.26, 12, 'steel_light', 'rivet')
    rb(R, 'x', 40.3, 42.4, A(-4.1), A(3.3), -1.8, 1.8, 0.35, 'steel', 'trunnion', n=2)                      # 앞 받침쇠
    rail('rail', 23.8, 41.4, 'top', 3.3)
    for x in (22.1, 39.0, 41.0):                                                                          # 리벳 (양옆 · 뒤 줄은 조정간 고리 자리 비켜 22.1)
        for y in (-3.1, -1.6):
            m.ltube(R, x, A(y), -1.85, 1.85, 0.2, 12, 'steel_light', 'rivet')
    for x in (26.0, 31.6):
        m.ltube(R, x, A(-3.2), -1.85, 1.85, 0.24, 8, 'steel_light', 'pin')                                    # 방아쇠 뭉치 핀
    rb(R, 'z', 29.0, 41.2, A(-0.15), A(0.95), 1.72, 2.02, 0.12, 'steel', 'dovetail', n=1)                     # 왼쪽 옆 조준경 받침 (사진의 가로 줄)
    m.box(R, 29.2, 41.0, A(0.38), A(0.45), 2.0, 2.05, 'hole', 'dovetail')
    # 탄창 멈치 · 방아쇠울 · 방아쇠
    rb(R, 'z', 31.4, 32.4, A(-6.4), A(-4.0), -0.62, 0.62, 0.25, 'steel', 'mag_catch', n=1)                    # 탄창 멈치 (탄창 뒤 · 사진)
    TG = [(31.25, -4.0), (31.25, -5.6), (30.8, -6.2), (29.6, -6.45), (28.2, -6.35), (27.3, -6.0), (26.75, -5.3)]   # 사진: 앞 기둥 → 둥근 아래 → 손잡이 앞으로 올라감
    for i in range(len(TG) - 1):
        seg(R, f'tg{i}', *TG[i], *TG[i + 1], 0.38, 0.42, 'steel', 'guard')
    TR_ = [(29.45, -3.9), (29.5, -4.8), (29.3, -5.5), (28.95, -5.85)]                                            # 방아쇠: 가는 J 날
    for i in range(len(TR_) - 1):
        seg('trigger', f'tr{i}', *TR_[i], *TR_[i + 1], 0.32, 0.26, 'steel', 'trigger', r=0.1)
    # (작은 면은 재질 공용 자리를 쓰므로 조정간 명암은 재질 sel_* 로 구분 — 부품 톤은 안 먹음)
    # 오른쪽 조정간 (12/12 다시: 크기 · 위치 = 사용자가 보낸 RPK-16 총 오른쪽 사진을 재서, 모양 = 조정간 부품 사진 1번의 선을 딴 그대로)
    #   총 사진(기울기 12° 보정) 재기: 고리 중심 = 총몸 아래 ~ 덮개 이음선 사이 56% 높이 · 방아쇠울 뒤보다 0.9cm 뒤 → (26.0, −1.18)
    #   레버 길이 (고리 중심 → 앞 끝) 7.0cm (사진: 앞 끝 = 배출구 뒤 끝 바로 앞) · 위 가장자리 = 덮개 이음선 바로 아래 (안전 자세)
    #   부품 사진 1번 선: 바깥 외곽 · 볼록 판(위 · 아래 테두리 홈 안쪽) · 고리(볼록 테 · 네모 축 구멍 · 점 3개) · 아래 멈춤 오목 · 앞 덧판(접힌 선 · 리벳) · 앞 아래 손가락 턱
    #   자세: 안전 0° (사진) → 연발 SEL_AUTO° → 단발 SEL_SEMI° (양수 = 앞이 아래로). 동작: 'selector' 뼈를 기본(연발)에서 +(SEMI−AUTO)° → 단발, −AUTO° → 안전
    ST = TR['selector']; HPX, HPY = ST['hub_px']; SS = SEL_LEN / 471.8; TH = math.radians(ST['top_slope_deg'])   # 사진 px → cm (위 가장자리를 총몸과 나란히)
    def Q(px, py):                                                                                              # 사진 px → 레버 국소 cm (축 0,0 · 앞 +x · 위 +y)
        lx, ly = (px - HPX) * SS, (HPY - py) * SS
        return (SEL_HX + lx * math.cos(TH) - ly * math.sin(TH), SEL_HY + lx * math.sin(TH) + ly * math.cos(TH))
    SL = 'sel_lever'; m.bone_cm(SL, 'selector', SEL_HX, A(SEL_HY), -1.87, rot=[SEL_AUTO, 0, 0])
    ZP = -1.87; WZ = 0.07                                                                                       # 판 두께 1.4mm (찍어 만든 강판) · 총몸 벽(−1.75)에서 0.05 띄움
    outer = [Q(*p) for p in ST['outer']]; inner = [Q(*p) for p in ST['inner']]
    m.outline_solid(SL, 'selo', outer, zc=ZP, wz=WZ, tb=0.22, r=0.0, mat='sel_rim', part='sel_rim', inset=99, Yfn=A, n=1)   # 가장자리 띠 = 사진의 밝은 테두리 (외곽선 각도 그대로)
    m.loft_solid(SL, 'seli', inner, step=0.12, zc=ZP + 0.002, wz=WZ - 0.002, r=0.0, mat='sel_plate', part='selector', Yfn=A, n=1,
                 dmax=0.14, hmin=0.04)                                                                         # 안 채움 = 0.09cm 안쪽 외곽 (계단은 띠 뒤에 숨음 · 면은 같은 높이)
    panel = [Q(*p) for p in ST['panel']]                                                                        # 볼록 판 (테두리 홈 = 판 가장자리 그림자)
    m.outline_solid(SL, 'selpe', panel, zc=ZP - WZ - 0.022, wz=0.022, tb=0.07, r=0.0, mat='sel_groove', part='sel_groove', inset=99, Yfn=A, n=1)
    m.loft_solid(SL, 'selpf', panel, step=0.12, zc=ZP - WZ - 0.021, wz=0.0195, r=0.0, mat='sel_panel', part='sel_panel', Yfn=A, n=1, dmax=0.05, hmin=0.03)
    tab = [Q(*p) for p in ST['tab']]                                                                            # 앞 덧판 (어두운 강판 · 리벳으로 붙음)
    m.loft_solid(SL, 'selt', tab, step=0.12, zc=ZP - WZ - 0.014, wz=0.014, r=0.0, mat='sel_tab', part='sel_tab', Yfn=A, n=1, dmax=0.05, hmin=0.03)
    cx_, cy_ = Q(ST['tab_crease_x'], 178); bx_, by_ = Q(ST['tab_crease_x'] + 2, 255)                              # 덧판 접힌 선
    seg(SL, 'sel_crease', cx_, cy_, bx_, by_, 0.03, 0.006, 'hole', 'sel_hole', r=0.0, zc=ZP - WZ - 0.03)
    bc = Q(*ST['boss']['c'])                                                                                    # 리벳 (볼록 고리 + 가운데 구멍)
    m.ltube(SL, bc[0], A(bc[1]), ZP - WZ - 0.07, ZP - WZ - 0.02, ST['boss']['r'] * SS, 16, 'sel_rim', 'sel_boss')
    m.ltube(SL, bc[0], A(bc[1]), ZP - WZ - 0.08, ZP - WZ - 0.06, ST['boss']['r'] * SS * 0.62, 14, 'steel_light', 'sel_boss')
    m.ltube(SL, bc[0], A(bc[1]), ZP - WZ - 0.086, ZP - WZ - 0.075, ST['boss']['hole_r'] * SS, 10, 'hole', 'sel_hole')
    sh = [Q(*p) for p in ST['shelf']]                                                                           # 앞 아래 손가락 턱 (바깥으로 0.3cm 접혀 나옴)
    for i in range(len(sh) - 1):
        seg(SL, f'sel_shelf{i}', *sh[i], *sh[i + 1], 0.09, 0.15, 'sel_tab', 'sel_shelf', r=0.03, n=1, below=False, zc=ZP - WZ - 0.15)
    nc = Q(*ST['notch']['c'])                                                                                   # 아래 멈춤 오목 (반달)
    m.ltube(SL, nc[0], A(nc[1]), ZP - WZ - 0.034, ZP - WZ - 0.028, ST['notch']['r'] * SS, 14, 'steel_dark', 'sel_hole')
    m.ltube(SL, SEL_HX, A(SEL_HY), ZP - WZ - 0.03, ZP - WZ, ST['hub_ring_r'] * SS, 24, 'sel_rim', 'sel_hub')       # 고리 볼록 테
    hc = Q(*ST['hole']['c']); hw, hh = ST['hole']['w'] * SS / 2, ST['hole']['h'] * SS / 2                     # 네모(납작 양쪽 둥근) 축 구멍 + 축 끝
    rb(SL, 'z', hc[0] - hw, hc[0] + hw, A(hc[1] - hh), A(hc[1] + hh), ZP - WZ - 0.04, ZP - WZ - 0.025, min(hw, hh) * 0.25, 'hole', 'sel_hole', n=1)
    rb(SL, 'z', hc[0] - hw * 0.78, hc[0] + hw * 0.78, A(hc[1] - hh * 0.86), A(hc[1] + hh * 0.86), ZP - WZ - 0.07, ZP - WZ - 0.03,
       min(hw, hh) * 0.2, 'steel', 'sel_axle', n=1)
    for d in ST['hub_dimples']:                                                                                 # 고리 점 3개
        dc = Q(*d); m.ltube(SL, dc[0], A(dc[1]), ZP - WZ - 0.036, ZP - WZ - 0.028, 4.5 * SS, 8, 'steel_dark', 'sel_hole')
    for ang in (0.0, SEL_AUTO, SEL_SEMI):                                                                       # 총몸 멈춤 자국 (반달 오목이 걸리는 자리 · 안전 · 연발 · 단발)
        t = math.radians(ang); xr, yr = nc[0] - SEL_HX, nc[1] - SEL_HY
        xq = SEL_HX + xr * math.cos(t) + yr * math.sin(t); yq = SEL_HY + yr * math.cos(t) - xr * math.sin(t)
        m.box(R, xq - 0.12, xq + 0.12, A(yq - 0.36), A(yq - 0.2), -1.77, -1.74, 'steel_dark', 'sel_detent')
    # 노리쇠 뭉치 (bolt 뼈 = 장전 손잡이와 같이 움직임) — 앞에 있으면 배출구를 막고, 물러나면 약실 · 다음 탄이 보임
    rb('bolt', 'x', 31.4, 40.1, A(-1.15), A(0.95), -1.3, 1.3, 0.35, 'steel', 'carrier', n=2)                     # 앞에 있으면 배출구(−0.9 ~ 덮개)를 다 막음
    m.box('bolt', 32.0, 39.2, A(0.55), A(0.65), -1.32, -1.28, 'steel_dark', 'carrier')                         # 옆 홈 줄
    m.tube('bolt', 39.9, 40.3, A(0.05), 0, 0.62, 14, 'steel_light', 'bolt_head')                               # 노리쇠 머리 (약실 쪽)
    rb('bolt', 'z', 38.8, 39.9, A(-0.05), A(0.7), -1.75, -1.28, 0.15, 'steel', 'charging_handle', n=1)       # 장전 손잡이 뿌리 (뭉치 앞 끝 · 실물 AK)
    rb('bolt', 'z', 38.8, 39.9, A(-0.05), A(0.7), -2.5, -1.75, 0.2, 'steel', 'charging_handle', n=1)
    m.ltube('bolt', 39.35, A(0.32), -3.6, -2.45, 0.52, 12, 'steel', 'knob')
    # ================= 손잡이 (폴리머, 앞 손가락 홈 · 뒤 혹) — 사진: 앞선 28→25.4, 뒤선 21.6→20.9, 바닥 −14.4
    G = 'grip'
    poly = [tuple(p) for p in TR['grip']]                                                                      # 사진에서 딴 선 그대로
    m.loft_solid(G, 'grip', poly, angle=0.0, step=0.22, wz=1.5, r=0.75, mat='poly', part='grip', Yfn=A, n=2, dmax=0.08, hmin=0.05)
    rb(G, 'y', 20.7, 24.9, A(-14.45), A(-14.0), -1.4, 1.4, 0.4, 'poly', 'grip_cap', n=2)
    rb(G, 'x', 21.2, 27.3, A(-4.85), A(-3.62), -1.5, 1.5, 0.45, 'poly', 'grip', n=2)                          # 위 컵: 몸통 아래 뒤를 감쌈 (결합부)
    rb(R, 'x', 20.6, 27.6, A(-4.25), A(-3.95), -1.2, 1.2, 0.12, 'steel', 'grip_seat', n=1)                    # 몸통 쪽 손잡이 받침 (컵 안으로 들어감)
    m.vtube(G, 22.9, A(-14.5), A(-14.4), 0, 0.34, 12, 'steel_dark', 'screw')                                   # 바닥 나사 머리
    # ================= 개머리 (접이 · 길이 조절): 접이 뭉치 + 관 + 위 몸통 + 아래 버팀대 + 고무 받침 (사진 · AK-12 식)
    ST = 'stock_slide'
    m.tube('rpk16', 18.9, 19.8, A(-1.5), 0, 1.58, 24, 'steel', 'hinge_block')                                 # 접이 고리 (관 둘레, 몸통에 바로 붙음)
    m.tube('stock', 3.0, 18.95, A(-1.5), 0, 1.4, 24, 'steel', 'stock_tube')                                   # 관 Ø2.8 (몸통 뒤에서 바로 이어짐)
    m.box('stock', 16.9, 17.8, A(-2.92), A(-2.84), -0.4, 0.4, 'hole', 'stock_slot')                          # 길이 조절 구멍 (보이는 하나)
    rb(ST, 'x', 2.6, 15.5, A(-3.05), A(0.1), -1.58, 1.58, 1.0, 'poly', 'stock_body', n=3)                     # 위 몸통 (관을 감쌈 · 둥근 단면)
    rb(ST, 'x', 15.3, 16.4, A(-2.75), A(-0.2), -1.4, 1.4, 0.85, 'poly', 'stock_body', n=3)                    # 앞 코 (좁아지며 둥글게 끝남)
    rb(ST, 'x', 3.4, 15.4, A(-3.45), A(-2.75), -0.95, 0.95, 0.3, 'poly_dark', 'stock_web', n=1)              # 위 · 아래 몸통 사이 (사진 어두운 홈)
    rb(ST, 'x', 3.4, 15.5, A(-5.45), A(-3.3), -1.18, 1.18, 0.55, 'poly', 'stock_frame', n=2)                  # 아래 몸통 (틀)
    for zs in (-1, 1):                                                                                          # 아래 몸통 옆 긴 홈 (사진)
        z0, z1 = (1.15, 1.2) if zs > 0 else (-1.2, -1.15)
        rb(ST, 'z', 5.6, 11.8, A(-4.75), A(-4.0), z0, z1, 0.12, 'hole', 'stock_slot', n=1)
    rb(ST, 'x', 1.0, 3.7, A(-12.25), A(0.45), -1.62, 1.62, 0.7, 'poly', 'stock_butt', n=3)                   # 받침 틀 (세로, 둥근 모서리)
    rb(ST, 'x', -0.2, 1.1, A(-12.45), A(0.6), -1.72, 1.72, 0.55, 'rubber', 'stock_pad', n=3)                  # 고무 받침
    for y in (-2.0, -4.5, -7.0, -9.5):                                                                          # 고무 받침 미끄럼 방지 줄
        m.box(ST, -0.24, -0.16, A(y - 0.12), A(y + 0.12), -1.3, 1.3, 'poly_dark', 'stock_pad')
    seg(ST, 'strut', 15.1, -5.25, 3.5, -11.55, 1.05, 0.92, 'poly', 'stock_strut', r=0.45, n=2)                  # 비스듬한 버팀대 (둥근 막대)
    seg(ST, 'foot', 3.5, -9.6, 8.3, -9.6, 0.62, 0.78, 'poly', 'stock_strut', r=0.28, n=2)                       # 아래 발판 (받침 ↔ 버팀대)
    rb(ST, 'x', 2.8, 4.6, A(-12.0), A(-10.4), -0.95, 0.95, 0.5, 'poly', 'stock_strut', n=2)                    # 버팀대 · 받침 이음 (둥근 덩어리)
    rb(ST, 'z', 13.4, 15.0, A(-6.0), A(-5.35), -0.55, 0.55, 0.25, 'poly', 'stock_lever', n=1)                 # 길이 조절 레버
    # ================= 총열 덮개 42.2~62.2 (위 덮개 + 레일 · 옆 긴 홈 · 아래 덮개, 뒤 아래 단)
    H = 'handguard'
    rb(H, 'x', 42.4, 61.6, A(0.6), A(3.3), -2.05, 2.05, 0.85, 'poly', 'handguard', n=3)                       # 위 덮개
    rb(H, 'x', 42.4, 61.6, A(-2.6), A(0.25), -2.15, 2.15, 1.0, 'poly', 'handguard', n=3)                     # 아래 덮개
    rb(H, 'x', 42.4, 47.4, A(-3.25), A(-1.6), -2.0, 2.0, 0.8, 'poly', 'handguard', n=3)                      # 뒤 아래 단 (사진)
    seg(H, 'hg_ramp', 47.3, -2.55, 49.6, -1.75, 1.4, 2.0, 'poly', 'handguard', r=0.8, n=3, below=True)       # 단 → 덮개 비스듬한 이음 (사진)
    m.box(H, 42.6, 61.4, A(0.25), A(0.6), -1.9, 1.9, 'hole', 'hg_slot')                                      # 위 · 아래 사이 긴 홈
    rb(H, 'x', 42.2, 42.9, A(-3.35), A(3.35), -2.2, 2.2, 0.6, 'steel', 'hg_ring', n=2)                      # 뒤 고정 고리
    rb(H, 'x', 61.4, 62.3, A(-2.7), A(3.3), -2.1, 2.1, 0.75, 'steel', 'hg_cap', n=2)                          # 앞 마개
    rail('rail', 43.2, 61.2, 'top', 3.3)
    rail('rail', 49.0, 58.0, 'bottom', 2.6)
    for zs in (-1, 1):                                                                                          # 옆 숨구멍 (사진): 위 = 비스듬한 홈 \\\\, 아래 = 세로 네모 구멍 · 총구 쪽 4 + 몸통 쪽 7
        z0, z1 = (1.99, 2.08) if zs > 0 else (-2.08, -1.99)
        for xa, xb_, nk in ((53.4, 56.6, 4), (46.4, 51.8, 7)):
            for k in range(nk):
                xc = xa + (xb_ - xa) * (k + 0.5) / nk
                bn = f'hg_v{int(xc * 10)}_{zs}'
                m.bone_cm(bn, H, xc, A(2.45), 0, rot=[35 * zs, 0, 0])                                         # 왼쪽 면에서 보면 위가 총구 쪽으로 기움 (\\)
                m.box(bn, xc - 0.13, xc + 0.13, A(1.85), A(3.05), z0, z1, 'hole', 'hg_vent')
                m.box(H, xc - 0.2, xc + 0.2, A(0.8), A(1.45), z0, z1, 'hole', 'hg_vent')                       # 아래 세로 네모 구멍
    # ================= 총열 · 가늠쇠 뭉치
    B = 'barrel'
    m.tube(B, 42.0, 88.4, AX, 0, 0.95, 20, 'steel', 'barrel')
    m.tube(B, 77.1, 78.0, AX, 0, 1.18, 20, 'steel', 'barrel_ring')                                            # 사진 x135 고리
    F = 'front_sight'
    rb(F, 'x', 62.3, 67.4, A(-1.95), A(2.15), -1.36, 1.36, 0.6, 'steel', 'fsb', n=3)                         # 받침 (가스 뭉치 겸, 둥근 모서리)
    xring(F, 67.3, 67.95, AX, 0.9, 1.2, 20, 'steel', 'fsb')                                                     # 앞 고정 고리 (총열 둘레)
    for y in (0.45, 1.3):                                                                                         # 옆 가로 홈 (사진)
        for zs in (-1, 1):
            z0, z1 = (1.33, 1.39) if zs > 0 else (-1.39, -1.33)
            m.box(F, 62.9, 66.7, A(y - 0.13), A(y + 0.13), z0, z1, 'steel_dark', 'fs_slot')
    for x in (63.1, 66.6):                                                                                       # 가로 고정 핀
        m.ltube(F, x, A(-1.15), -1.42, 1.42, 0.24, 12, 'steel_light', 'pin')
    rb(F, 'x', 64.75, 66.85, A(1.9), A(3.0), -0.9, 0.9, 0.4, 'steel', 'fs_tower', n=2)                       # 탑 아래 (받침에서 솟음)
    rb(F, 'x', 65.1, 66.5, A(2.8), A(4.4), -0.55, 0.55, 0.25, 'steel', 'fs_tower', n=2)                        # 목 (좁아짐)
    xring(F, 65.35, 66.25, A(5.15), 0.62, 0.88, 22, 'steel', 'fs_hood')                                         # 고리 머리 (총열 방향으로 뚫림 · Ø1.8 — 뒤에서 들여다봄)
    rb(F, 'x', 65.62, 65.98, A(4.2), A(5.2), -0.13, 0.13, 0.08, 'steel', 'fs_post', n=1)                         # 안쪽 기둥
    rb(F, 'x', 65.6, 66.0, A(5.1), A(5.3), -0.17, 0.17, 0.06, 'steel_light', 'fs_post', n=1)                    # 기둥 끝 (조준점 · 고리 가운데)
    # ================= 총구 제동기 (사진: 긴 원통 88.2~107.6, 뒤 고리 · 앞 고리) — 소음기 아님: 옆 · 위로 구멍 줄이 뚫림
    MB = 'muzzle_default'
    # 작은 소염기 (12/12 23:43 사용자 '총열 소염기 작은거 하나') — AK-12 · RPK-16 식 짧은 홈 소염기 88.4~93.0 (Ø2.3), 아래는 막힘 (흙먼지)
    #   muzzle_default 뼈 → TaCZ 총구 부착물을 달면 숨겨짐
    m.tube(MB, 88.3, 89.0, AX, 0, 1.02, 18, 'steel', 'fh_collar')                                                # 나사 고리 (총열 끝을 감쌈)
    m.tube(MB, 88.95, 92.55, AX, 0, 1.15, 18, 'steel', 'flash_hider')                                            # 몸통
    m.tube(MB, 92.5, 93.0, AX, 0, 1.08, 18, 'steel', 'flash_hider')                                              # 앞 끝 (살짝 깎음)
    m.tube(MB, 92.96, 93.04, AX, 0, 0.62, 12, 'hole', 'bore')                                                    # 총구 구멍
    for k, ang in enumerate((90, 30, 150, -15, 195)):                                                             # 홈 5개: 위 · 양옆 위 · 양옆 (아래 막힘)
        bn = f'fh_slot{k}'; m.bone_cm(bn, MB, 90.0, AX, 0, rot=[0, 0, ang - 90])
        m.box(bn, 89.45, 92.2, AX + 1.12, AX + 1.19, -0.17, 0.17, 'hole', 'fh_slot')
    for x in (89.05, 92.5):                                                                                       # 몸통 이음 홈 줄
        m.tube(MB, x - 0.04, x + 0.04, AX, 0, 1.17, 18, 'steel_dark', 'fh_line')
    if WITH_BRAKE:
        m.tube(MB, 88.2, 91.9, AX, 0, 1.82, 18, 'steel', 'muzzle_brake')
        m.tube(MB, 91.9, 103.8, AX, 0, 1.4, 18, 'steel', 'muzzle_brake')
        m.tube(MB, 103.8, 107.6, AX, 0, 1.82, 18, 'steel', 'muzzle_brake')
        m.tube(MB, 107.5, 107.66, AX, 0, 0.62, 10, 'hole', 'bore')
        for k in range(5):                                                                                          # 옆 구멍 (양쪽) · 위 구멍
            x0 = 92.8 + k * 2.15
            for zs in (-1, 1):
                z0, z1 = (1.34, 1.43) if zs > 0 else (-1.43, -1.34)
                rb(MB, 'z', x0, x0 + 1.3, A(-0.45), A(0.45), z0, z1, 0.4, 'hole', 'mb_port', n=1)
            if k >= 1:
                rb(MB, 'y', x0 + 0.1, x0 + 1.2, A(1.34), A(1.43), -0.38, 0.38, 0.34, 'hole', 'mb_port', n=1)
        for k in range(3):                                                                                          # 앞 고리 옆 구멍
            x0 = 104.2 + k * 1.1
            for zs in (-1, 1):
                z0, z1 = (1.76, 1.85) if zs > 0 else (-1.85, -1.76)
                m.box(MB, x0, x0 + 0.6, A(-0.3), A(0.3), z0, z1, 'hole', 'mb_port')
    # ================= 도트사이트 (위 레일, 기본 장착 — 조준경을 달면 숨김) 31~36.5, 끝 +9.0
    # 기본 조준경 = TaCZ sight_okp7 (총 데이터 builtin_attachments · id 로만 가리킴, 파일 복사 없음). 아래 'sight' = 조준경을 떼면 보이는 뒤 가늠자
    SI = 'sight'
    rb(SI, 'x', 23.9, 26.4, A(4.05), A(4.6), -1.22, 1.22, 0.22, 'steel', 'rs_base', n=2)                     # 레일 물림 받침
    m.ltube(SI, 25.15, A(4.3), -1.6, -1.2, 0.32, 12, 'steel', 'knob')                                       # 고정 손잡이 (오른쪽)
    for zs in (-1, 1):                                                                                          # 양쪽 귀 (구멍 보호)
        z0, z1 = (0.55, 0.86) if zs > 0 else (-0.86, -0.55)
        rb(SI, 'z', 24.35, 25.95, A(4.5), A(5.85), z0, z1, 0.45, 'steel', 'rs_ear', n=2)                   # 옆에서 둥근 귀
    rb(SI, 'x', 24.95, 25.3, A(4.5), A(4.86), -0.26, 0.26, 0.08, 'steel', 'rs_leaf', n=1)                     # 구멍 받침 목
    xring(SI, 24.95, 25.3, A(5.25), 0.15, 0.44, 16, 'steel', 'rs_leaf')                                         # 구멍 (조준선 = 가늠쇠 끝 높이 5.25)
    SF = 'sight_folded'                                                                                          # 조준경 달면: 가늠자 눕힘 (낮게)
    rb(SF, 'x', 23.9, 26.4, A(4.05), A(4.6), -1.22, 1.22, 0.22, 'steel', 'rs_base', n=2)
    rb(SF, 'x', 24.2, 26.9, A(4.55), A(4.85), -0.5, 0.5, 0.12, 'steel', 'rs_leaf', n=1)

    # ================= 6L31 60발 4열 탄창 (위 = AK-74 탄창 폭 2.7 → 아래로 부풀어 4.7 · 약하게 앞으로 휨 · 폴리머)
    def mag6l31(bone, part):
        top = A(-1.6); xc0 = 35.79                                                 # 사진 앞뒤 선에 맞춘 곡선 (오차 1.2mm): 처음 2.1° · 반지름 42 · 폭 6.95
        seg = 2.4 if lod else 0.8; L = 19.35; a0 = math.radians(2.07); R = 42.0
        def dep(sm): return 6.95
        FA, FB = 4.0, 8.8                                                          # 부푸는 구간 (위 = 목 1.35 → 아래 = 4열 2.35, 곧은 비탈)
        def hzf(sm):                                                               # 옆 두께 반
            if sm < FA: return 1.35
            if sm < FB: return 1.35 + 1.0 * (sm - FA) / (FB - FA)
            return 2.35
        flare = not lod                                                            # 부푸는 구간 = 양옆 기운 판 한 장씩 (구간 휨 0.07cm → 평면으로 충분, 계단 · 줄무늬 없음)
        cuts = [0.0]
        while cuts[-1] < L - 1e-6:
            c_ = cuts[-1]; st_ = seg
            cuts.append(min(L, c_ + st_))
        segs = list(zip(cuts[:-1], cuts[1:]))
        for i, (s0, s1) in enumerate(segs):
            sm = (s0 + s1) / 2; h = s1 - s0
            th = a0 + sm / R                                                       # 중심선 방향 (sin th, −cos th) → 아래로 갈수록 앞으로
            xc = xc0 + R * (math.cos(a0) - math.cos(th))
            yc = top - R * (math.sin(th) - math.sin(a0))
            d_ = dep(sm); hz = hzf(sm)
            bn = f'{bone}_s{i}'
            m.bone_cm(bn, bone, xc, yc, 0, rot=[-math.degrees(th), 0, 0])
            ov = 0.06
            if flare and FA - 1e-6 <= s0 and s1 <= FB + 1e-6:                        # 부푸는 구간: 몸통은 목 두께로 + 양옆 기운 판 (아래 따로)
                rb(bn, 'y', xc - d_ / 2, xc + d_ / 2, yc - h / 2 - ov, yc + h / 2 + ov, -1.35, 1.35, 0.4, 'mag', part, n=2)
            else:
                rb(bn, 'y', xc - d_ / 2, xc + d_ / 2, yc - h / 2 - ov, yc + h / 2 + ov, -hz, hz, 0.55 if hz > 1.5 else 0.4, 'mag', part, n=2)
            rb(bn, 'y', xc + d_ / 2 - 0.1, xc + d_ / 2 + 0.22, yc - h / 2 - ov, yc + h / 2 + ov, -0.5, 0.5, 0.1, 'mag', part + '_spine', n=1)   # 앞 등뼈
            if sm > 9.0:                                                                                          # 부푼 옆면 세로 테 2줄
                for f in (0.18, 0.8):
                    xr = xc - d_ / 2 + d_ * f
                    m.box(bn, xr - 0.16, xr + 0.16, yc - h / 2 - ov, yc + h / 2 + ov, -hz - 0.07, hz + 0.07, 'mag_dark', part + '_rib')
        def put(sv, name, x_off0, x_off1, hh, mat, prt, extra=0.07):                                             # 곡선 위 s 자리에 가로 띠 하나
            th_ = a0 + sv / R; xx = xc0 + R * (math.cos(a0) - math.cos(th_)); yy = top - R * (math.sin(th_) - math.sin(a0)); hz_ = hzf(sv)
            bn_ = f'{bone}_{name}'; m.bone_cm(bn_, bone, xx, yy, 0, rot=[-math.degrees(th_), 0, 0])
            rb(bn_, 'y', xx - dep(sv) / 2 + x_off0, xx + dep(sv) / 2 - x_off1, yy - hh, yy + hh, -hz_ - extra, hz_ + extra, 0.1, mat, prt, n=1)
        put(3.0, 'r1', 0.7, 1.0, 0.13, 'mag', part + '_rib'); put(3.7, 'r2', 0.7, 1.0, 0.13, 'mag', part + '_rib')     # 목 위 보강 줄 2 (AK-74 탄창)
        if flare:                                                                                                # 양옆 기운 판 3토막 (계단 없이 한 면으로 부풂)
            for k, (sa, sb) in enumerate(((FA, FB),)):
                sm_ = (sa + sb) / 2; th_ = a0 + sm_ / R
                xx = xc0 + R * (math.cos(a0) - math.cos(th_)); yy = top - R * (math.sin(th_) - math.sin(a0)); dd = dep(sm_)
                bk = f'{bone}_fl{k}'; m.bone_cm(bk, bone, xx, yy, 0, rot=[-math.degrees(th_), 0, 0])
                za, zb = hzf(sa), hzf(sb); ang = math.degrees(math.atan2(zb - za, sb - sa)); zm = (za + zb) / 2
                for zs in (-1, 1):
                    bp = f'{bk}_{"l" if zs > 0 else "r"}'
                    m.bone_cm(bp, bk, xx, yy, zs * (zm - 0.2), rot=[0, 0, -zs * ang])
                    rb(bp, 'y', xx - dd / 2 + 0.02, xx + dd / 2 - 0.02, yy - (sb - sa) / 2 - 0.02, yy + (sb - sa) / 2 + 0.02,
                       zs * (zm - 0.2) - 0.2, zs * (zm - 0.2) + 0.2, 0.2, 'mag', part, n=2)
        th = a0 + L / R; xb = xc0 + R * (math.cos(a0) - math.cos(th)); yb = top - R * (math.sin(th) - math.sin(a0)); d_ = dep(L)
        bn = f'{bone}_floor'
        m.bone_cm(bn, bone, xb, yb, 0, rot=[-math.degrees(th), 0, 0])
        rb(bn, 'y', xb - d_ / 2 - 0.35, xb + d_ / 2 + 0.4, yb - 0.7, yb + 0.05, -2.5, 2.5, 0.3, 'mag_plate', part + '_floor', n=2)   # 바닥판
        m.box(bn, xb - d_ / 2 + 0.7, xb - d_ / 2 + 1.6, yb - 0.8, yb - 0.65, -1.3, 1.3, 'mag_dark', part + '_floor')                 # 바닥판 누름쇠
        m.box(bone, 32.8, 38.8, A(-1.65), A(-1.3), -1.1, 1.1, 'mag', part + '_lips')                                                  # 입술
        rb(bone, 'z', 39.2, 40.0, A(-3.4), A(-2.4), -0.6, 0.6, 0.2, 'mag', part + '_lug', n=1)                                       # 앞 걸쇠
        rb(bone, 'z', 32.0, 32.6, A(-4.6), A(-3.7), -0.7, 0.7, 0.2, 'mag', part + '_lug', n=1)                                       # 뒤 걸쇠 (멈치)
    mag6l31('mag_standard', 'mag')
    mag6l31('additional_magazine', 'mag_add')
    m.tube('bullet_in_mag', 33.4, 36.1, A(-1.45), 0.3, 0.3, 10, 'brass', 'mag_round')
    m.tube('bullet_in_mag', 36.1, 36.8, A(-1.45), 0.3, 0.22, 10, 'copper', 'mag_round')
    return m

if __name__ == '__main__':
    import pickle, os
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/rpk16/rpk16_geo.json'
    os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(512, 512, D=2); n = m.export(out)
    pickle.dump(m.maps, open(out + '.maps.pkl', 'wb'))
    print('cubes', n, 'D', D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(128, 128, D=0.5); n = m.export(lout)
    pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb'))
    print('lod cubes', n, 'D', D)

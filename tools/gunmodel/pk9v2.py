"""철관 카빈 PK-9 2차 — 기획표(잠식_총기_기획표_01_철관카빈.md v2)만 보고 처음부터 다시 설계 (요구 #282).
cm 설계 (X: 개머리 끝 0 → 총구 +, Y: 총열 축 13, Z: 총의 왼쪽 +). 전체 약 70cm, 접으면 약 51cm.
1차와 다른 점: 몸통 수도관 Ø4.0(1차 3.5) · 둥근 나사 마개 · 앞 줄임 칼라 · 큰 구멍 방열 덮개 Ø3.0 · 20발 탄창(짧음) ·
  15° 누운 나무 손잡이 · 볼트 머리 + 철사 고리 장전손잡이 · 철사 두 줄(아래 줄 꺾임) 개머리 + 둥근 자전거 손잡이 고무 어깨받침."""
import sys, math, json
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

AX = 13.0
LOD_SKIP = {'bead', 'rail_bolt', 'thread', 'rivet', 'collar_bolt', 'fs_screw', 'fs_nut', 'grip_screw', 'tape_end', 'nut_chamfer', 'bore',
            'port_rim', 'mag_rib', 'mag_lips', 'pad_rib', 'sling_loop', 'sling_tab', 'pull_ring', 'mag_round', 'mag_round_head', 'case', 'head',
            'bolt', 'arm', 'trigger', 'weld', 'mw_weld', 'hinge_knuckle', 'endcap_nub', 'mag_catch', 'rear_gusset', 'tape_flap', 'grip_end',
            'strut', 'hinge_pin', 'shroud_cap', 'seam', 'pad_cap', 'wire_sleeve'}

def build(lod=False):
    m = Model('geometry.pk9' + ('_lod' if lod else ''), S=0.47, Z0=24.25, Y0=10.75, YB=13.0, lod=lod, lod_skip=LOD_SKIP)
    g = m.g
    # ---------------- 뼈대 (1차와 같은 이름 — 동작 · 규칙 코드가 이름으로 찾음)
    GX, GY = 32.2, 11.0                                   # 손잡이 위 가운데 (회전 중심) — 방아쇠 뒤
    m.bone_cm('root', None, GX, 6.5)
    m.bone_cm('mag_and_lefthand', 'root', 38.8, AX, 2.4)
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 8)); m.bone('lefthand_pos', 'lefthand', (0, 8, 8))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', 38.8, AX, 2.4)
    m.bone_cm('magazine', 'mag_and_bullet', 38.8, AX, 2.4)
    m.bone_cm('mag_standard', 'magazine', 38.8, AX, 2.4)
    m.bone_cm('bullet_in_mag', 'magazine', 38.8, AX, 2.4)
    m.bone_cm('gun_and_righthand', 'root', GX, 6.5)
    m.bone('righthand', 'gun_and_righthand', (6, 19, 8)); m.bone('righthand_pos', 'righthand', (0, 8, 8))
    m.bone_cm('pk9', 'gun_and_righthand', GX, 6.5)
    for n in ['receiver', 'rail', 'sights', 'shroud', 'barrel', 'lower', 'grip_root', 'magwell']:
        m.bone_cm(n, 'pk9', GX, AX)
    m.bone_cm('muzzle_default', 'pk9', 69.0, AX)
    m.bone_cm('grip', 'grip_root', GX, GY, 0, rot=[15.0, 0, 0])   # 아래쪽이 개머리 쪽으로 누움
    m.bone_cm('trigger', 'pk9', 35.9, 11.0)
    m.bone_cm('pull', 'pk9', 39.6, 13.5, -2.0)            # 장전손잡이 (뒤로 당김)
    m.bone_cm('bolt', 'pk9', 40.0, AX)
    m.bone_cm('bullet_in_barrel', 'bolt', 44.5, AX)
    m.bone_cm('stock', 'pk9', 19.8, 12.8, -1.75)          # 접이 축 (오른쪽 세로)
    m.bone_cm('stock_wire', 'stock', 19.8, 12.8, -1.75)
    m.bone_cm('constraint', 'pk9', GX, 16.5)
    m.bone_cm('positioning2', 'pk9', 70.4, AX)
    m.bone_cm('muzzle_pos', 'positioning2', 67.0, AX)
    m.bone_cm('muzzle_flash', 'positioning2', 70.8, AX)
    m.bone('shell', 'positioning2', g(43.0, 13.2, -0.6))
    m.bone_cm('additional_magazine', 'root', 38.8, AX, 2.4)
    iron = g(0, 16.8, 0); iron[2] = g(24.0, 0)[2] + 6.4      # 눈 = 가늠자 구멍 뒤 약 13.6cm
    m.bone('camera', None, iron + np.array([3.2, 1.5, 0]))
    m.bone('view', None, (0, 0, 0))
    m.bone('idle_view', 'view', iron + np.array([3.2, 1.5, 1.0]))
    m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (24, 9.5, 6.5), rot=[0, 89.9, 0])
    m.bone('refit_muzzle_view', 'view', (16, 10.5, -14), rot=[0, 120, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(GX - 0.3, 6.6))
    m.bone('fixed', 'positioning', g(35, 9.5) + np.array([1.05, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(35, 1.0))
    m.cube_geo('lefthand_pos', np.array([-7, 8, 6]), np.array([-4, 20, 10]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, 6]), np.array([7, 20, 10]), 'arm', 'arm')

    # ---------------- 몸통 (수도관 Ø4.0) + 뒤 나사 마개 + 앞 줄임 칼라
    R = 'receiver'
    m.tube(R, 20.5, 46.5, AX, 0, 2.0, 16, 'steel', 'receiver', caps=(False, False))
    m.box(R, 21.0, 46.0, AX - 2.07, AX - 1.93, -0.22, 0.22, 'weld', 'seam')                    # 아래 이음 용접줄
    m.tube(R, 19.4, 20.6, AX, 0, 2.25, 16, 'steel_dark', 'endcap')                             # 뒤 나사 마개 (둥근, 칼집 무늬)
    m.tube(R, 19.05, 19.4, AX, 0, 1.0, 8, 'steel_dark', 'endcap_nub')
    m.tube(R, 46.5, 47.25, AX, 0, 1.95, 16, 'steel_dark', 'collar')                            # 앞 줄임 칼라 (2단)
    m.tube(R, 47.25, 48.0, AX, 0, 1.72, 16, 'steel_dark', 'collar')
    for x in (20.6, 46.6, 48.0):                                                                # 용접 띠
        m.tube(R, x - 0.2, x + 0.2, AX, 0, 2.08 if x < 47 else 1.8, 16, 'weld', 'weld')
    # 장전손잡이 홈 · 탄피 배출구 (오른쪽)
    m.box(R, 27.5, 40.8, 13.2, 13.8, -2.05, -1.9, 'hole', 'slot')
    m.box(R, 41.6, 44.6, 12.35, 14.05, -2.05, -1.9, 'hole', 'port')
    for (x0, x1, y0, y1) in ((41.4, 44.8, 14.05, 14.25), (41.4, 44.8, 12.15, 12.35), (41.4, 41.6, 12.15, 14.25), (44.6, 44.8, 12.15, 14.25)):
        m.box(R, x0, x1, y0, y1, -2.12, -1.9, 'steel_light', 'port_rim')
    # 경고 테이프 (앞쪽 감음) + 늘어진 끝
    m.tube(R, 44.9, 46.3, AX, 0, 2.06, 16, 'tape_y', 'tape')
    m.box(R, 45.2, 45.9, 10.3, 10.95, -0.35, 0.35, 'tape_y', 'tape_flap')
    # 뒤 접이 축 받침 + 축
    m.box(R, 19.25, 20.4, 10.4, 15.2, -1.35, 1.35, 'steel_dark', 'hinge_plate')
    m.vtube(R, 19.8, 10.2, 15.4, -1.75, 0.32, 8, 'silver', 'hinge_pin')
    for y0 in (14.5, 10.5):
        m.box(R, 19.4, 20.2, y0, y0 + 0.65, -2.05, -1.45, 'steel_dark', 'hinge_knuckle')

    # ---------------- 평철 레일 + 듬성 용접 비드
    m.box('rail', 23.5, 45.5, 14.95, 15.5, -0.55, 0.55, 'steel_light', 'rail')
    for i in range(11):
        x = 24.2 + i * 2.0
        for z in (-0.6, 0.6):
            m.box('rail', x - 0.3, x + 0.3, 14.82, 15.12, z - 0.16, z + 0.16, 'weld', 'bead')
    for x in (25.0, 44.6):
        m.vtube('rail', x, 15.5, 15.68, 0, 0.3, 6, 'silver', 'rail_bolt')

    # ---------------- 조준기: 뒤 = 구멍 뚫은 철판, 앞 = 볼트 기둥
    S_ = 'sights'
    m.box(S_, 23.8, 24.2, 15.5, 16.25, -1.0, 1.0, 'steel_light', 'rear_sight')
    m.box(S_, 23.8, 24.2, 17.35, 17.75, -1.0, 1.0, 'steel_light', 'rear_sight')
    m.box(S_, 23.8, 24.2, 16.25, 17.35, -1.0, -0.36, 'steel_light', 'rear_sight')
    m.box(S_, 23.8, 24.2, 16.25, 17.35, 0.36, 1.0, 'steel_light', 'rear_sight')
    m.box(S_, 24.2, 24.9, 15.5, 16.1, -0.2, 0.2, 'steel_light', 'rear_gusset', rot=[0, 0, 0])
    m.box(S_, 23.6, 24.0, 15.4, 15.75, -0.95, 0.95, 'weld', 'bead')
    m.tube(S_, 59.5, 60.7, AX, 0, 1.72, 16, 'steel_dark', 'fs_clamp')
    m.box(S_, 59.6, 60.6, 14.5, 14.85, -0.5, 0.5, 'steel_dark', 'fs_base')
    m.vtube(S_, 60.1, 14.8, 16.9, 0, 0.28, 8, 'silver', 'fs_post')
    m.vtube(S_, 60.1, 15.05, 15.5, 0, 0.55, 6, 'silver', 'fs_nut')
    m.box(S_, 59.6, 60.6, 11.75, 12.3, -0.5, 0.5, 'steel_dark', 'fs_clamp_screw')
    m.ltube(S_, 60.1, 12.0, -0.75, 0.75, 0.22, 6, 'silver', 'fs_screw')

    # ---------------- 방열 덮개 Ø3.0 (큰 구멍) + 총열 + 총구 너트
    m.tube('shroud', 48.0, 62.5, AX, 0, 1.5, 16, 'shroud', 'shroud', caps=(False, False))
    m.tube('shroud', 62.5, 63.0, AX, 0, 1.58, 16, 'steel_dark', 'shroud_cap')
    for z in (1.75, -1.75):
        m.ltube('shroud', 48.6, AX, z, z + (0.32 if z > 0 else -0.32), 0.3, 6, 'silver', 'collar_bolt')
    m.box('shroud', 52.2, 53.0, 11.25, 11.55, -0.3, 0.3, 'steel_dark', 'sling_tab')
    for z0, z1 in ((0.22, 0.36), (-0.36, -0.22)):
        m.box('shroud', 52.35, 52.85, 10.45, 11.25, z0, z1, 'wire', 'sling_loop')
    m.box('shroud', 52.35, 52.85, 10.3, 10.45, -0.36, 0.36, 'wire', 'sling_loop')
    m.tube('barrel', 63.0, 67.0, AX, 0, 0.65, 8, 'barrel', 'barrel', caps=(False, False))
    for i in range(7):
        x = 63.5 + i * 0.5
        m.tube('barrel', x, x + 0.24, AX, 0, 0.74, 8, 'thread', 'thread')
    MD = 'muzzle_default'
    m.tube(MD, 67.0, 69.4, AX, 0, 1.05, 6, 'silver', 'nut', phase=30)
    m.tube(MD, 66.85, 67.0, AX, 0, 0.9, 8, 'silver', 'nut_chamfer')
    m.tube(MD, 69.4, 69.55, AX, 0, 0.9, 8, 'silver', 'nut_chamfer')
    m.tube(MD, 69.55, 70.4, AX, 0, 0.5, 8, 'barrel', 'crown', caps=(False, True))
    m.box(MD, 70.35, 70.42, AX - 0.28, AX + 0.28, -0.28, 0.28, 'hole', 'bore')

    # ---------------- 아래: 방아쇠 뭉치 · 방아쇠울 · 방아쇠
    L = 'lower'
    m.box(L, 29.0, 39.6, 10.55, 11.35, -0.8, 0.8, 'steel_dark', 'trig_housing')
    for x in (29.6, 31.4, 37.6, 39.0):
        for z in (-0.83, 0.83):
            m.box(L, x - 0.25, x + 0.25, 11.2, 11.5, z - 0.15, z + 0.15, 'weld', 'bead')
    m.box(L, 38.85, 39.5, 7.65, 10.6, -0.3, 0.3, 'guard', 'guard')                              # 방아쇠울: 앞다리 · 둥근 모서리 · 바닥 (손잡이 앞으로)
    m.box(L, 38.3, 39.4, 6.95, 7.75, -0.3, 0.3, 'guard', 'guard', rot=[45, 0, 0], pivot_cm=(38.9, 7.35, 0))
    m.box(L, 32.9, 38.6, 6.9, 7.55, -0.3, 0.3, 'guard', 'guard')                              # 뒤끝은 손잡이 앞면에 닿음
    T = 'trigger'
    m.box(T, 35.65, 36.25, 9.1, 10.6, -0.22, 0.22, 'steel_dark', 'trigger', rot=[-10, 0, 0], pivot_cm=(35.9, 10.6, 0))
    m.box(T, 35.7, 36.5, 8.35, 9.25, -0.22, 0.22, 'steel_dark', 'trigger', rot=[-35, 0, 0], pivot_cm=(36.0, 9.1, 0))

    # ---------------- 손잡이 (각목, 15° 누움) + 절연 테이프 두 줄
    G = 'grip'
    gx0, gx1, gy0, gy1 = 30.2, 34.2, 2.6, 10.6
    m.box(G, gx0 + 0.2, gx1 - 0.2, gy0, gy1, -1.25, 1.25, 'wood', 'grip')
    m.box(G, gx0, gx1, gy0 + 0.2, gy1, -1.05, 1.05, 'wood', 'grip')
    m.box(G, gx0 + 0.5, gx1 - 0.5, gy1, gy1 + 0.5, -1.0, 1.0, 'steel_dark', 'grip_plate')
    for (y0, y1) in ((7.5, 8.8), (4.0, 5.4)):
        m.box(G, gx0 - 0.07, gx1 + 0.07, y0, y1, -1.32, 1.32, 'tape_b', 'grip_tape')
    m.box(G, gx1 - 0.2, gx1 + 0.12, 5.2, 5.7, -0.7, 0.1, 'tape_b', 'tape_end', rot=[-12, 0, 0], pivot_cm=(gx1, 5.4, 0))
    for z0, z1 in ((-1.42, -1.25), (1.25, 1.42)):
        m.ltube(G, (gx0 + gx1) / 2, 9.8, z0, z1, 0.36, 6, 'silver', 'grip_screw')
    m.box(G, gx0 + 0.3, gx1 - 0.3, gy0 - 0.14, gy0 + 0.02, -0.95, 0.95, 'wood_end', 'grip_end')

    # ---------------- 장전손잡이: 볼트 머리 + 철사 고리 (pull 뼈)
    P = 'pull'
    m.box(P, 39.2, 40.0, 13.15, 13.85, -2.0, -1.85, 'silver', 'pull_block')
    m.ltube(P, 39.6, 13.5, -1.9, -2.9, 0.26, 8, 'silver', 'pull_shaft')
    m.ltube(P, 39.6, 13.5, -2.9, -3.45, 0.62, 6, 'silver', 'pull_knob')                       # 육각 볼트 머리
    for (x0, x1, y0, y1) in ((38.8, 40.4, 14.35, 14.55), (38.8, 40.4, 12.45, 12.65), (38.8, 39.0, 12.45, 14.55), (40.2, 40.4, 12.45, 14.55)):
        m.box(P, x0, x1, y0, y1, -3.6, -3.45, 'wire', 'pull_ring')                               # 손가락 거는 철사 고리
    m.tube('bolt', 34.0, 44.5, AX, 0, 1.75, 8, 'bolt', 'bolt')
    BB = 'bullet_in_barrel'
    m.tube(BB, 44.5, 46.4, AX, 0, 0.48, 8, 'brass', 'case')
    m.tube(BB, 46.4, 47.05, AX, 0, 0.42, 8, 'copper', 'head')

    # ---------------- 탄창 받이 (왼쪽): 덧댄 철판 틀 + 슬리브 + 용접 테
    W = 'magwell'
    MX0, MX1, MY0, MY1 = 37.2, 40.4, 11.9, 14.1                                                 # 탄창 구멍
    for (x0, x1, y0, y1) in ((36.2, 41.4, MY1, 15.3), (36.2, 41.4, 10.7, MY0), (36.2, MX0, MY0, MY1), (MX1, 41.4, MY0, MY1)):
        m.box(W, x0, x1, y0, y1, 1.75, 2.1, 'plate', 'mw_plate')
    m.box(W, MX0, MX1, MY0, MY1, 1.4, 2.05, 'hole', 'mw_hole', faces=['east'])
    m.box(W, MX0 + 0.25, MX1 - 0.25, 12.55, 13.45, 1.45, 2.07, 'bolt', 'mw_feed', faces=['east'])
    for (x, y) in ((36.6, 11.1), (41.0, 11.1), (36.6, 14.9), (41.0, 14.9)):
        m.ltube(W, x, y, 2.1, 2.25, 0.2, 6, 'silver', 'rivet')
    for (x0, x1, y0, y1) in ((MX0 - 0.3, MX1 + 0.3, MY1, MY1 + 0.3), (MX0 - 0.3, MX1 + 0.3, MY0 - 0.3, MY0), (MX0 - 0.3, MX0, MY0, MY1), (MX1, MX1 + 0.3, MY0, MY1)):
        m.box(W, x0, x1, y0, y1, 2.1, 3.8, 'plate', 'mw_sleeve')
        m.box(W, x0 - 0.05, x1 + 0.05, y0 - 0.05, y1 + 0.05, 3.8, 3.95, 'weld', 'mw_weld')
    m.box(W, MX1 + 0.3, MX1 + 0.7, 12.7, 13.3, 2.5, 3.2, 'silver', 'mag_catch')

    # ---------------- 탄창 20발 (mag_standard) — 1차 30발보다 4.6cm 짧음
    def mag(bone, part='mag'):
        m.box(bone, MX0, MX1, MY0, MY1, 2.1, 15.4, 'mag', part)
        m.box(bone, MX0 - 0.2, MX1 + 0.2, MY0 - 0.2, MY1 + 0.2, 15.4, 16.15, 'mag_plate', part + '_floor')
        m.box(bone, MX0 + 0.3, MX1 - 0.3, MY0 + 0.25, MY1 - 0.25, 16.15, 16.3, 'mag_plate', part + '_floor')
        for z in (5.0, 8.0, 11.0, 13.6):
            m.box(bone, MX0 - 0.08, MX1 + 0.08, MY0 - 0.08, MY1 + 0.08, z - 0.15, z + 0.15, 'mag', part + '_rib')
        m.box(bone, MX0 + 0.3, MX1 - 0.3, MY0 + 0.35, MY1 - 0.35, 1.75, 2.1, 'mag', part + '_lips')
    mag('mag_standard')
    m.tube('bullet_in_mag', 37.9, 39.6, AX, 1.95, 0.46, 8, 'brass', 'mag_round')
    m.tube('bullet_in_mag', 39.6, 40.2, AX, 1.95, 0.4, 8, 'copper', 'mag_round_head')

    # ---------------- 개머리: 철사 두 줄(아래 줄은 한 번 꺾임) + 버팀 + 둥근 자전거 손잡이 고무 (stock_wire 뼈)
    SW = 'stock_wire'
    m.box(SW, 18.4, 19.25, 10.3, 15.0, -1.3, 1.3, 'steel_dark', 'stock_block')
    m.rod3(SW, 'wire_top', (18.6, 14.4, 0.0), (2.6, 14.6, 0.0), 0.34, 8, 'wire', 'wire')
    m.rod3(SW, 'wire_low_a', (18.6, 10.9, 0.0), (9.0, 7.6, 0.0), 0.34, 8, 'wire', 'wire')
    m.rod3(SW, 'wire_low_b', (9.0, 7.6, 0.0), (2.6, 6.4, 0.0), 0.34, 8, 'wire', 'wire')
    m.vtube(SW, 9.0, 7.4, 14.6, 0.0, 0.26, 8, 'wire', 'strut')                                 # 세로 버팀 (꺾인 곳에 용접)
    m.box(SW, 8.6, 9.4, 7.2, 8.0, -0.42, 0.42, 'weld', 'bead')
    m.box(SW, 8.6, 9.4, 14.2, 15.0, -0.42, 0.42, 'weld', 'bead')
    m.vtube(SW, 2.0, 4.6, 16.0, 0.0, 0.55, 8, 'steel_dark', 'wire_sleeve')                    # 어깨받침 심 (쇠관)
    m.vtube(SW, 1.4, 5.2, 15.4, 0.0, 1.25, 12, 'rubber', 'pad')                                # 자전거 손잡이 고무
    for y in (6.4, 7.8, 9.2, 10.6, 12.0, 13.4):
        m.vtube(SW, 1.4, y - 0.18, y + 0.18, 0.0, 1.36, 12, 'rubber_rib', 'pad_rib')
    for y0, y1 in ((4.6, 5.2), (15.4, 16.0)):
        m.vtube(SW, 1.4, y0, y1, 0.0, 1.5, 12, 'rubber', 'pad_cap')                            # 손잡이 끝 테
    return m

if __name__ == '__main__':
    import pickle
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pk9v2/pk9_geo.json'
    import os; os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(512, 512); n = m.export(out)
    pickle.dump(m.maps, open(out + '.maps.pkl', 'wb'))
    print('cubes', n, 'D', D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(128, 128); n = m.export(lout)
    pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb'))
    print('lod cubes', n, 'D', D)

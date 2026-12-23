"""철관 카빈 PK-9 — TaCZ 1인칭 모델 (3면도 그대로, cm 설계)."""
import sys, math, json
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

LOD_SKIP = {'bead', 'rail_bolt', 'thread', 'rivet', 'collar_bolt', 'fs_screw', 'fs_clamp_screw', 'fs_nut', 'grip_screw', 'tape_end',
            'nut_chamfer', 'bore', 'port_rim', 'mag_rib', 'mag_lips', 'pad_rib', 'sling_loop', 'sling_tab', 'pull_cap', 'mag_round',
            'mag_round_head', 'case', 'head', 'bolt', 'arm', 'trigger', 'weld', 'mw_weld', 'hinge_knuckle', 'endcap', 'amag', 'amag_floor',
            'amag_rib', 'amag_lips', 'mag_catch', 'rear_foot', 'tape_flap', 'grip_end', 'pad_plate', 'strut', 'hinge_pin', 'shroud_cap'}
def build(lod=False):
    m = Model('geometry.pk9' + ('_lod' if lod else ''), S=0.47, Z0=24.25, Y0=10.75, YB=13.0, lod=lod, lod_skip=LOD_SKIP)
    g = m.g
    # ---------------- 뼈대
    m.bone_cm('root', None, 40, 6.5)
    m.bone_cm('mag_and_lefthand', 'root', 41.8, 13, 2)
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 8))
    m.bone('lefthand_pos', 'lefthand', (0, 8, 8))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', 41.8, 13, 2)
    m.bone_cm('magazine', 'mag_and_bullet', 41.8, 13, 2)
    m.bone_cm('mag_standard', 'magazine', 41.8, 13, 2)
    m.bone_cm('bullet_in_mag', 'magazine', 41.8, 13, 2)
    m.bone_cm('gun_and_righthand', 'root', 40, 6.5)
    m.bone('righthand', 'gun_and_righthand', (6, 19, 8))
    m.bone('righthand_pos', 'righthand', (0, 8, 8))
    m.bone_cm('pk9', 'gun_and_righthand', 40, 6.5)
    for n in ['receiver', 'rail', 'sights', 'shroud', 'barrel', 'lower', 'grip_root', 'magwell']:
        m.bone_cm(n, 'pk9', 40, 13)
    m.bone_cm('muzzle_default', 'pk9', 73, 13)
    m.bone_cm('grip', 'grip_root', 40.7, 11.25, 0, rot=[8.25, 0, 0])
    m.bone_cm('trigger', 'pk9', 37.0, 11.0)
    m.bone_cm('pull', 'pk9', 41.6, 13.45, -1.75)          # 장전손잡이 (뒤로 당김)
    m.bone_cm('bolt', 'pk9', 44, 13)                     # 노리쇠 (안쪽, 배출구로 보임)
    m.bone_cm('bullet_in_barrel', 'bolt', 47, 13)
    m.bone_cm('stock', 'pk9', 21.0, 12.7, -1.55)         # 접이 축 (오른쪽, 세로)
    m.bone_cm('stock_wire', 'stock', 21.0, 12.7, -1.55)
    m.bone_cm('constraint', 'pk9', 40, 16.5)
    m.bone_cm('positioning2', 'pk9', 75, 13)
    m.bone_cm('muzzle_pos', 'positioning2', 71.0, 13)
    m.bone_cm('muzzle_flash', 'positioning2', 75.4, 13)
    m.bone('shell', 'positioning2', g(44.7, 13.2, -0.6))
    m.bone_cm('additional_magazine', 'root', 41.8, 13, 2)
    iron = g(0, 16.5, 0); iron[2] = g(24.7, 0)[2] + 6.4     # 눈 = 가늠자 뒤 약 13cm (MP5 와 같은 거리)
    m.bone('camera', None, iron + np.array([3.2, 1.5, 0]))
    m.bone('view', None, (0, 0, 0))
    m.bone('idle_view', 'view', iron + np.array([3.2, 1.5, 1.0]))
    m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (24, 9.5, 6.5), rot=[0, 89.9, 0])
    m.bone('refit_muzzle_view', 'view', (16, 10.5, -14), rot=[0, 120, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(40.3, 6.6))
    m.bone('fixed', 'positioning', g(38, 9.5) + np.array([1.05, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(37.5, 1.0))

    # 손 자리 (TaCZ: 이 자리에 플레이어 팔을 그림)
    m.cube_geo('lefthand_pos', np.array([-7, 8, 6]), np.array([-4, 20, 10]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, 6]), np.array([7, 20, 10]), 'arm', 'arm')

    # ---------------- 리시버 (수도관)
    R = 'receiver'
    m.tube(R, 22.0, 50.0, 13, 0, 1.75, 16, 'steel', 'receiver', caps=(False, False))
    m.tube(R, 21.35, 22.6, 13, 0, 1.92, 6, 'steel_dark', 'endcap', phase=0)        # 뒤 육각 마개
    m.tube(R, 21.15, 21.4, 13, 0, 1.2, 8, 'steel_dark', 'endcap')                     # 마개 꼭지
    for x in (24.5, 36.0, 49.0):                                                       # 용접 띠
        m.tube(R, x - 0.22, x + 0.22, 13, 0, 1.83, 16, 'weld', 'weld', caps=(True, True))
    # 장전손잡이 홈 (오른쪽) + 탄피 배출구
    m.box(R, 29.6, 42.6, 13.15, 13.75, -1.80, -1.66, 'hole', 'slot')
    m.box(R, 43.2, 46.2, 12.4, 14.0, -1.80, -1.66, 'hole', 'port')
    m.box(R, 43.0, 46.4, 14.0, 14.18, -1.86, -1.64, 'steel_light', 'port_rim')
    m.box(R, 43.0, 46.4, 12.22, 12.4, -1.86, -1.64, 'steel_light', 'port_rim')
    m.box(R, 42.95, 43.2, 12.22, 14.18, -1.86, -1.64, 'steel_light', 'port_rim')
    m.box(R, 46.2, 46.45, 12.22, 14.18, -1.86, -1.64, 'steel_light', 'port_rim')
    # 경고 테이프 (배출구 뒤 → 앞쪽에 감음)
    m.tube(R, 46.6, 48.7, 13, 0, 1.8, 16, 'tape_y', 'tape', caps=(True, True))
    m.box(R, 46.9, 47.6, 10.6, 11.25, -0.35, 0.35, 'tape_y', 'tape_flap', rot=[0, 0, 0])
    # 뒤 접이 축 받침판 + 축 (오른쪽 세로)
    m.box(R, 20.85, 21.35, 10.4, 15.0, -1.45, 1.45, 'steel_dark', 'hinge_plate')
    m.vtube(R, 21.0, 10.2, 15.25, -1.75, 0.32, 8, 'silver', 'hinge_pin')
    m.box(R, 20.7, 21.4, 14.2, 14.9, -2.05, -1.4, 'steel_dark', 'hinge_knuckle')
    m.box(R, 20.7, 21.4, 10.5, 11.2, -2.05, -1.4, 'steel_dark', 'hinge_knuckle')
    # '09' 새김 자리는 텍스처 (왼쪽 리시버)

    # ---------------- 평철 레일 + 용접 비드
    m.box('rail', 26.0, 48.0, 14.72, 15.5, -0.6, 0.6, 'steel_light', 'rail')
    for i in range(20):
        x = 26.6 + i * 1.1
        for z in (-0.66, 0.66):
            m.box('rail', x - 0.22, x + 0.22, 14.62, 14.92, z - 0.17, z + 0.17, 'weld', 'bead')
    for x in (27.0, 47.0):   # 레일 고정 볼트 머리
        m.vtube('rail', x, 15.5, 15.68, 0, 0.3, 6, 'silver', 'rail_bolt')

    # ---------------- 조준기
    S_ = 'sights'
    m.box(S_, 24.35, 24.75, 14.95, 16.15, -0.9, 0.9, 'steel_light', 'rear_sight')
    m.box(S_, 24.35, 24.75, 16.85, 17.3, -0.9, 0.9, 'steel_light', 'rear_sight')
    m.box(S_, 24.35, 24.75, 16.15, 16.85, -0.9, -0.33, 'steel_light', 'rear_sight')
    m.box(S_, 24.35, 24.75, 16.15, 16.85, 0.33, 0.9, 'steel_light', 'rear_sight')
    m.box(S_, 23.9, 25.4, 14.6, 14.95, -0.75, 0.75, 'steel_light', 'rear_foot')
    m.box(S_, 24.15, 24.35, 14.95, 15.4, -0.9, 0.9, 'weld', 'bead', rot=[45, 0, 0])
    # 가늠쇠: 방열 덮개 위 띠쇠 + 볼트 기둥 + 고정 너트
    m.tube(S_, 62.85, 64.25, 13, 0, 1.42, 16, 'steel_dark', 'fs_clamp')
    m.box(S_, 63.0, 64.1, 14.2, 14.55, -0.55, 0.55, 'steel_dark', 'fs_base')
    m.vtube(S_, 63.55, 14.5, 16.5, 0, 0.27, 8, 'silver', 'fs_post')
    m.vtube(S_, 63.55, 14.9, 15.35, 0, 0.55, 6, 'silver', 'fs_nut')
    m.box(S_, 63.0, 64.1, 12.0, 12.6, -0.5, 0.5, 'steel_dark', 'fs_clamp_screw')   # 아래 조임 볼트 받침
    m.ltube(S_, 63.55, 12.25, -0.75, 0.75, 0.22, 6, 'silver', 'fs_screw')

    # ---------------- 방열 덮개 + 총열
    m.tube('shroud', 49.4, 50.7, 13, 0, 1.6, 16, 'steel_dark', 'collar')
    m.tube('shroud', 50.7, 66.0, 13, 0, 1.3, 16, 'shroud', 'shroud', caps=(False, False))
    m.tube('shroud', 65.8, 66.25, 13, 0, 1.36, 16, 'steel_dark', 'shroud_cap')
    for z in (1.6, -1.6):   # 이음 고리 조임 볼트
        m.ltube('shroud', 50.05, 13.0, z, z + (0.35 if z > 0 else -0.35), 0.32, 6, 'silver', 'collar_bolt')
    # 앞 멜빵 고리
    m.box('shroud', 54.6, 55.4, 11.35, 11.75, -0.35, 0.35, 'steel_dark', 'sling_tab')
    m.box('shroud', 54.75, 55.25, 10.55, 11.35, 0.25, 0.4, 'wire', 'sling_loop')
    m.box('shroud', 54.75, 55.25, 10.55, 11.35, -0.4, -0.25, 'wire', 'sling_loop')
    m.box('shroud', 54.75, 55.25, 10.4, 10.55, -0.4, 0.4, 'wire', 'sling_loop')
    m.tube('barrel', 66.0, 71.0, 13, 0, 0.62, 8, 'barrel', 'barrel', caps=(False, False))
    for i in range(9):
        x = 66.55 + i * 0.5
        m.tube('barrel', x, x + 0.24, 13, 0, 0.71, 8, 'thread', 'thread')
    # 총구 너트 (소음기 달면 숨김)
    MD = 'muzzle_default'
    m.tube(MD, 71.0, 73.6, 13, 0, 1.0, 6, 'silver', 'nut', phase=30)
    m.tube(MD, 70.85, 71.0, 13, 0, 0.88, 8, 'silver', 'nut_chamfer')
    m.tube(MD, 73.6, 73.75, 13, 0, 0.88, 8, 'silver', 'nut_chamfer')
    m.tube(MD, 73.75, 75.0, 13, 0, 0.5, 8, 'barrel', 'crown', caps=(False, True))
    m.box(MD, 74.95, 75.02, 12.72, 13.28, -0.28, 0.28, 'hole', 'bore')

    # ---------------- 아래: 방아쇠 뭉치 · 방아쇠울
    L = 'lower'
    m.box(L, 33.0, 43.6, 10.65, 11.6, -0.75, 0.75, 'steel_dark', 'trig_housing')
    m.box(L, 37.6, 43.6, 10.85, 11.25, -1.0, 1.0, 'steel_dark', 'grip_plate')
    for x in (33.6, 35.2, 41.0, 42.8):
        for z in (-0.78, 0.78):
            m.box(L, x - 0.25, x + 0.25, 11.5, 11.78, z - 0.15, z + 0.15, 'weld', 'bead')
    # 방아쇠울: 앞다리 · 둥근 모서리 · 바닥
    m.box(L, 33.3, 34.0, 7.75, 10.7, -0.32, 0.32, 'guard', 'guard')
    m.box(L, 33.45, 34.6, 6.95, 7.75, -0.32, 0.32, 'guard', 'guard', rot=[0, 0, 0])
    m.box(L, 33.55, 34.5, 6.9, 7.65, -0.32, 0.32, 'guard', 'guard', rot=[-45, 0, 0], pivot_cm=(34.0, 7.3, 0))
    m.box(L, 34.3, 38.4, 6.8, 7.5, -0.32, 0.32, 'guard', 'guard')
    # 방아쇠
    T = 'trigger'
    m.box(T, 36.75, 37.35, 9.2, 10.7, -0.22, 0.22, 'steel_dark', 'trigger', rot=[-10, 0, 0], pivot_cm=(37.0, 10.7, 0))
    m.box(T, 36.8, 37.6, 8.45, 9.35, -0.22, 0.22, 'steel_dark', 'trigger', rot=[-35, 0, 0], pivot_cm=(37.1, 9.2, 0))

    # ---------------- 손잡이 (각목 + 테이프), grip 뼈는 8.25° 뒤로 누움
    G = 'grip'
    # 회전 전 좌표: 위쪽 가운데 (40.7, 11.25) 기준 곧은 막대
    gx0, gx1, gy0, gy1 = 38.65, 42.75, 1.5, 11.15
    m.box(G, gx0 + 0.18, gx1 - 0.18, gy0, gy1, -1.22, 1.22, 'wood', 'grip')
    m.box(G, gx0, gx1, gy0 + 0.18, gy1, -1.04, 1.04, 'wood', 'grip')
    for (y0, y1) in ((8.0, 9.35), (3.9, 5.45)):
        m.box(G, gx0 - 0.06, gx1 + 0.06, y0, y1, -1.28, 1.28, 'tape_b', 'grip_tape')
    m.box(G, gx1 - 0.2, gx1 + 0.12, 5.25, 5.75, -0.7, 0.1, 'tape_b', 'tape_end', rot=[-12, 0, 0], pivot_cm=(gx1, 5.45, 0))
    m.ltube(G, 40.7, 10.1, -1.38, -1.22, 0.36, 6, 'silver', 'grip_screw')
    m.ltube(G, 40.7, 10.1, 1.22, 1.38, 0.36, 6, 'silver', 'grip_screw')
    m.box(G, gx0 + 0.3, gx1 - 0.3, gy0 - 0.12, gy0 + 0.02, -0.9, 0.9, 'wood_end', 'grip_end')

    # ---------------- 장전손잡이 (pull 뼈)
    P = 'pull'
    m.box(P, 41.2, 42.0, 13.1, 13.8, -1.75, -1.55, 'silver', 'pull_block')
    m.ltube(P, 41.6, 13.45, -1.6, -2.75, 0.26, 8, 'silver', 'pull_shaft')
    m.ltube(P, 41.6, 13.45, -2.75, -3.35, 0.72, 16, 'silver', 'pull_knob')
    m.ltube(P, 41.6, 13.45, -3.35, -3.45, 0.42, 8, 'steel_dark', 'pull_cap')
    # 노리쇠 (배출구 · 홈 안쪽으로 보임)
    m.tube('bolt', 38.0, 46.4, 13, 0, 1.45, 8, 'bolt', 'bolt', caps=(True, True))
    BB = 'bullet_in_barrel'
    m.tube(BB, 46.4, 48.3, 13, 0, 0.48, 8, 'brass', 'case')
    m.tube(BB, 48.3, 48.95, 13, 0, 0.42, 8, 'copper', 'head')

    # ---------------- 탄창 받이 (왼쪽 덧댄 철판 + 슬리브)
    W = 'magwell'
    # 덧댄 철판 = 가운데가 뚫린 틀 (탄창 구멍 X 40.3~43.3 · Y 11.9~14.1)
    m.box(W, 39.4, 44.2, 14.1, 15.2, 1.52, 1.86, 'plate', 'mw_plate')
    m.box(W, 39.4, 44.2, 10.8, 11.9, 1.52, 1.86, 'plate', 'mw_plate')
    m.box(W, 39.4, 40.3, 11.9, 14.1, 1.52, 1.86, 'plate', 'mw_plate')
    m.box(W, 43.3, 44.2, 11.9, 14.1, 1.52, 1.86, 'plate', 'mw_plate')
    # 구멍 속: 몸통에 뚫린 급탄구(어두움) + 안쪽 노리쇠 길 · 급탄 입술 자국
    m.box(W, 40.3, 43.3, 11.9, 14.1, 1.2, 1.8, 'hole', 'mw_hole', faces=['east'])
    m.box(W, 40.55, 43.05, 12.55, 13.45, 1.25, 1.82, 'bolt', 'mw_feed', faces=['east'])
    for (x, y) in ((39.8, 11.2), (43.8, 11.2), (39.8, 14.8), (43.8, 14.8)):
        m.ltube(W, x, y, 1.86, 2.0, 0.2, 6, 'silver', 'rivet')
    m.box(W, 39.95, 43.65, 14.15, 14.45, 1.86, 3.35, 'plate', 'mw_sleeve')
    m.box(W, 39.95, 43.65, 11.55, 11.85, 1.86, 3.35, 'plate', 'mw_sleeve')
    m.box(W, 39.95, 40.25, 11.85, 14.15, 1.86, 3.35, 'plate', 'mw_sleeve')
    m.box(W, 43.35, 43.65, 11.85, 14.15, 1.86, 3.35, 'plate', 'mw_sleeve')
    # 슬리브 입구 용접 테 (가운데 비움)
    m.box(W, 39.9, 43.7, 14.1, 14.5, 3.35, 3.5, 'weld', 'mw_weld')
    m.box(W, 39.9, 43.7, 11.5, 11.9, 3.35, 3.5, 'weld', 'mw_weld')
    m.box(W, 39.9, 40.3, 11.9, 14.1, 3.35, 3.5, 'weld', 'mw_weld')
    m.box(W, 43.3, 43.7, 11.9, 14.1, 3.35, 3.5, 'weld', 'mw_weld')
    m.box(W, 43.7, 44.1, 12.7, 13.3, 2.2, 2.9, 'silver', 'mag_catch')

    # ---------------- 탄창 (mag_standard) + 보조 탄창(additional_magazine)
    def mag(bone, part='mag'):
        m.box(bone, 40.3, 43.3, 11.9, 14.1, 1.9, 20.2, 'mag', part)
        m.box(bone, 40.1, 43.5, 11.7, 14.3, 20.2, 20.95, 'mag_plate', part + '_floor')
        m.box(bone, 40.6, 43.0, 12.15, 13.85, 20.95, 21.1, 'mag_plate', part + '_floor')
        for z in (5.0, 8.0, 11.0, 14.0, 17.0):
            m.box(bone, 40.22, 43.38, 11.82, 14.18, z - 0.15, z + 0.15, 'mag', part + '_rib')
        m.box(bone, 40.6, 43.0, 12.25, 13.75, 1.55, 1.9, 'mag', part + '_lips')
    mag('mag_standard')
    # additional_magazine: TaCZ 가 탄창을 복사해서 그리므로 큐브 없음
    m.tube('bullet_in_mag', 40.9, 42.6, 13.0, 1.75, 0.46, 8, 'brass', 'mag_round')
    m.tube('bullet_in_mag', 42.6, 43.2, 13.0, 1.75, 0.4, 8, 'copper', 'mag_round_head')

    # ---------------- 개머리 (철사 4줄 + 버팀 + 고무 어깨받침), stock_wire 뼈
    SW = 'stock_wire'
    k = 0
    for zc0, zc1 in ((1.2, 2.55), (-1.2, -2.55)):
        for (p0, p1) in (((22.5, 14.2), (2.3, 15.2)), ((22.5, 10.6), (2.3, 4.4))):
            m.rod3(SW, f'wire{k}', (p0[0], p0[1], zc0), (p1[0], p1[1], zc1), 0.28, 8, 'wire', 'wire')
            k += 1
        zs = zc0 + (zc1 - zc0) * (22.5 - 8.0) / 20.2
        m.vtube(SW, 8.0, 6.05, 15.0, zs, 0.24, 8, 'wire', 'strut')
    m.box(SW, 21.9, 22.75, 10.1, 14.7, -1.45, 1.45, 'steel_dark', 'stock_block')
    # 고무 어깨받침 (자전거 손잡이 고무)
    m.box(SW, 0.2, 2.6, 3.4, 16.2, -2.75, 2.75, 'rubber', 'pad')
    m.box(SW, 0.0, 2.6, 3.65, 15.95, -2.5, 2.5, 'rubber', 'pad')
    for i, y in enumerate([4.6, 6.4, 8.2, 10.0, 11.8, 13.6, 15.2]):
        m.box(SW, -0.08, 2.4, y - 0.22, y + 0.22, -2.62, 2.62, 'rubber_rib', 'pad_rib')
    m.box(SW, 2.6, 3.0, 3.9, 15.7, -2.2, 2.2, 'steel_dark', 'pad_plate')
    return m

if __name__ == '__main__':
    import pickle
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/pk9/pk9_geo.json'
    m = build(); D = m.layout(512, 512); n = m.export(out)
    pickle.dump(m.maps, open(out + '.maps.pkl', 'wb'))
    print('cubes', n, 'D', D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(128, 128); n = m.export(lout)
    pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb'))
    print('lod cubes', n, 'D', D)

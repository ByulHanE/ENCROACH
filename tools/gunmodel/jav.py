"""FGM-148 재블린 — TaCZ 1인칭 모델 (2차 3면도 · 사용자 실제 사진 14장 기준, cm 설계).
좌표: X 0 = 발사관 뒤 끝 → 120 = 앞 끝, Y 0 = 발사관 축(위 +), Z = 총의 왼쪽 +.
조준 장치(CLU): 가로로 긴 검은 상자 X58~96 · Y-13~5 · Z8~36, 위를 덮는 T자 폼 가로판 + 왼쪽 면 세로 기둥."""
import sys, math
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

LOD_SKIP = {'rivet', 'groove', 'hook', 'bumper_ring', 'strap_buckle', 'handle_mount', 'bcu_cap', 'clu_rail', 'panel', 'knob', 'switch',
            'latch', 'eye_rim', 'ddc_fin', 'day_glass', 'red_light', 'cap_strap', 'cap_inner', 'grip_rib', 'grip_end', 'guard', 'thumb',
            'arm', 'sticker', 'foam_block_hole', 'sling_tail', 'lens_glass', 'cover_ring'}

TILT = 5.0          # 발사관 기울기 (도)
TILT_ROT = -TILT    # TaCZ 회전값 (앞이 들리는 방향)

CLU_BONES = {'clu', 'foam', 'optics', 'eyepiece', 'lens_cap', 'grip_r', 'grip_l', 'trigger', 'lefthand_pos', 'righthand_pos'}

def build(lod=False, tube_only=False):
    """tube_only: 미사일 발사관(탄약 아이템) — 조준 장치 · 손잡이 · 팔 없이 관만."""
    m = Model('geometry.javelin' + ('_tube' if tube_only else '') + ('_lod' if lod else ''), S=0.47, Z0=28.4, Y0=10.0, YB=0.0, lod=lod, lod_skip=LOD_SKIP)
    if tube_only:
        _cg = m.cube_geo
        def cube_geo(bone, *a, **k):
            if bone in CLU_BONES: return
            return _cg(bone, *a, **k)
        m.cube_geo = cube_geo
    g = m.g
    # ---------------- 뼈대
    m.bone_cm('root', None, 82, -15, 11)
    m.bone_cm('mag_and_lefthand', 'root', 60, 0)
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 8)); m.bone('lefthand_pos', 'lefthand', (0, 8, 8))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', 60, 0)
    # 실제 재블린처럼 발사관은 조준 장치보다 앞이 약 5° 들려 있음 (조준 장치 연결부 X85 기준)
    m.bone_cm('magazine', 'mag_and_bullet', 85, 0, rot=[TILT_ROT, 0, 0])   # 발사관 통째 (재장전 때 떼고 붙임)
    m.bone_cm('mag_standard', 'magazine', 60, 0)
    m.bone_cm('front_cover', 'mag_standard', 120, 0)          # 앞 완충 덮개 (쏘면 날아감)
    m.bone_cm('rear_cover', 'mag_standard', 0, 0)
    m.bone_cm('sling_tail', 'mag_standard', 22.5, -6.5, -7.2)  # 늘어진 멜빵 끈 (흔들림용)
    m.bone_cm('bullet_in_mag', 'magazine', 100, 0)
    m.bone_cm('gun_and_righthand', 'root', 82, -15, 11)
    m.bone('righthand', 'gun_and_righthand', (6, 19, 8)); m.bone('righthand_pos', 'righthand', (0, 8, 8))
    m.bone_cm('javelin', 'gun_and_righthand', 82, -15, 11)
    for n in ['clu', 'foam', 'optics', 'eyepiece']: m.bone_cm(n, 'javelin', 77, -4, 22)
    m.bone_cm('lens_cap', 'javelin', 100.9, -10.2, 28)        # 렌즈 덮개 (끈에 매달려 흔들림)
    m.bone_cm('grip_r', 'javelin', 82, -13, 11.5, rot=[-12, 0, 0])
    m.bone_cm('grip_l', 'javelin', 82, -13, 33.5, rot=[-12, 0, 0])
    m.bone_cm('trigger', 'grip_r', 85.4, -14.5, 11.5)
    m.bone_cm('constraint', 'javelin', 70, 8, 22)
    tl = math.radians(TILT)
    def tp(x, y=0.0): return 85 + (x - 85) * math.cos(tl) - y * math.sin(tl), (x - 85) * math.sin(tl) + y * math.cos(tl)
    m.bone_cm('positioning2', 'javelin', *tp(120), rot=[TILT_ROT, 0, 0])
    m.bone_cm('muzzle_pos', 'positioning2', *tp(120.5)); m.bone_cm('muzzle_flash', 'positioning2', *tp(121))
    m.bone_cm('additional_magazine', 'root', 85, 0, rot=[TILT_ROT, 0, 0])
    idle = g(10, 11, 14); iron = g(47, -0.4, 22)
    m.bone('camera', None, idle + np.array([0, 0, -1.0]))
    m.bone('view', None, (0, 0, 0)); m.bone('idle_view', 'view', idle); m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (30, 12, 6), rot=[0, 89.9, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(82, -15, 11))
    m.bone('fixed', 'positioning', g(60, 0) + np.array([1.4, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(60, -14))
    m.cube_geo('lefthand_pos', np.array([-7, 8, 6]), np.array([-4, 20, 10]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, 6]), np.array([7, 20, 10]), 'arm', 'arm')

    # ---------------- 발사관 (magazine)
    T = 'mag_standard'
    m.tube(T, 12, 84, 0, 0, 6.8, 16, 'tube', 'tube', caps=(False, False))
    m.tube(T, 84, 108, 0, 0, 7.6, 16, 'tube', 'tube_front', caps=(True, False))
    for x in (86.5, 89.0, 100.0, 102.5): m.tube(T, x - 0.4, x + 0.4, 0, 0, 7.78, 16, 'tube_dark', 'groove')
    m.tube(T, 105.4, 108, 0, 0, 7.92, 16, 'gold', 'gold_ring', caps=(False, False))                  # 앞 입구 금색 톱니 테
    m.tube(T, 14, 21, 0, 0, 6.95, 16, 'tan', 'tan_tape')                          # 황갈 테이프
    for x in (15.4, 19.4):                                                         # 테이프 위 사각 리벳 (양옆)
        for y in (-4.5, -1.5, 1.5, 4.5):
            zz = math.sqrt(6.95 ** 2 - y ** 2)
            for s in (1, -1): m.box(T, x - 0.4, x + 0.4, y - 0.4, y + 0.4, s * zz - 0.25, s * zz + 0.25, 'tan_d', 'rivet')
    m.tube(T, 24, 26.5, 0, 0, 6.95, 16, 'yellow', 'band')
    for x0 in (40, 70): m.box(T, x0, x0 + 7, 6.2, 7.4, -1.5, 1.5, 'tube_dark', 'hook')   # 위 고리 받침
    # 완충 덮개: 둥근 폼 원반 (12각 + 모서리 깎기)
    # 완충 덮개는 덮개 뼈에 붙임 → 쏘면 통째로 날아감 (앞은 미사일에, 뒤는 발사 불꽃에 밀려)
    for (bn, x0, x1, r) in (('rear_cover', 0, 12, 14.0), ('front_cover', 108, 120, 14.4)):
        m.tube(bn, x0 + 2.6, x1 - 2.6, 0, 0, r, 12, 'foam_d', 'bumper', phase=15, caps=(True, True))
        m.tube(bn, x0, x1, 0, 0, r - 2.8, 12, 'foam_d', 'bumper_bevel', phase=15)
    # 덮개가 날아간 뒤 보이는 관 속 (어두운 막)
    m.tube(T, 105.8, 105.9, 0, 0, 7.5, 16, 'hole', 'tube_end', caps=(False, True))
    m.tube(T, 12.1, 12.2, 0, 0, 6.7, 16, 'hole', 'tube_end', caps=(True, False))
    m.tube('rear_cover', -0.08, 0.05, 0, 0, 5.2, 16, 'hole', 'rear_hole', caps=(True, False))   # 뒤 덮개 가운데 구멍
    m.tube('rear_cover', -0.14, 0.0, 0, 0, 6.2, 16, 'foam', 'cover_ring', caps=(True, False))
    # 앞 덮개 바깥 면 (3면도 ④: 어두운 테 → 구멍 → 금색 테 → 미사일 머리)
    for i, (r, mat, part) in enumerate(((11.5, 'foam_dk', 'front_face'), (8.2, 'hole', 'front_face'), (7.9, 'gold', 'front_face'),
                                        (6.9, 'hole', 'front_face'), (3.6, 'seeker', 'front_face'))):
        m.tube('front_cover', 120.0 + i * 0.15, 120.15 + i * 0.15, 0, 0, r, 16, mat, part, caps=(False, True))
    # 미사일 머리 (앞 덮개 날아간 뒤 보임)
    m.tube('bullet_in_mag', 108, 119.5, 0, 0, 6.9, 16, 'hole', 'tube_inside', caps=(False, True))
    m.tube('bullet_in_mag', 117.5, 119.4, 0, 0, 3.6, 8, 'seeker', 'seeker')
    # BCU (배터리 · 냉각 통) — 발사관 아래 가운데
    m.box(T, 50, 70, -11, -6.4, -3.8, 3.8, 'bcu', 'bcu')
    m.box(T, 50.6, 69.4, -11.4, -11.0, -3.0, 3.0, 'bcu', 'bcu')
    for x in (53, 67): m.box(T, x - 0.5, x + 0.5, -7.0, -6.2, -1.2, 1.2, 'metal', 'bcu_cap')
    # 어깨 받침 (오른쪽, 마름모 누빔 패드) + 스티커 + 감는 끈
    m.box(T, 66, 84, -5.4, 6.2, -8.0, -6.6, 'pad', 'pad')
    m.box(T, 84, 94, -5.4, 6.2, -8.6, -7.4, 'pad', 'pad')
    m.box(T, 75, 83, 0.2, 3.6, -8.15, -7.95, 'yellow', 'sticker', faces=['west'])
    m.tube(T, 87.6, 90.2, 0, 0, 7.85, 16, 'strap', 'pad_strap')
    m.box(T, 87.6, 90.2, -5.6, 6.4, -8.9, -8.5, 'strap', 'pad_strap')
    m.box(T, 87.9, 89.9, 0.6, 2.6, -9.1, -8.8, 'metal', 'strap_buckle')
    # 접는 운반 손잡이 (오른쪽 옆면)
    m.box(T, 45, 55, -5.2, -4.2, -7.6, -6.8, 'handle_g', 'handle')
    for x0 in (44, 55): m.box(T, x0, x0 + 1, -5.2, -1.2, -7.6, -6.4, 'handle_g', 'handle')
    for x0 in (43.4, 54.8): m.box(T, x0, x0 + 1.8, -1.6, -0.4, -7.2, -6.2, 'tube_dark', 'handle_mount')
    # 멜빵: 위에 얹힌 넓은 패드 + 가는 끈 + 버클, 뒤쪽 끈은 오른쪽으로 늘어짐
    m.box(T, 28, 62, 6.8, 7.6, -2.0, 2.0, 'strap', 'sling', rot=[-2, 0, 0], pivot_cm=(45, 7.2, 0))
    m.box(T, 16, 28, 6.7, 7.1, -0.7, 0.7, 'strap_d', 'sling')
    m.box(T, 62, 104, 7.5, 7.9, -0.7, 0.7, 'strap_d', 'sling')
    m.box(T, 25.6, 28, 6.6, 8.2, -2.2, 2.2, 'metal', 'strap_buckle')
    m.box('sling_tail', 21.4, 23.6, -21, -6.2, -7.4, -7.0, 'strap', 'sling_tail', rot=[4, 0, 0], pivot_cm=(22.5, -6.5, -7.2))
    m.box('sling_tail', 22.0, 24.0, -11, -9.4, -7.6, -7.3, 'metal', 'sling_tail')

    # ---------------- 조준 장치 CLU (javelin 본체)
    C = 'clu'
    m.box(C, 58, 96, -13, 5, 8, 36, 'clu_b', 'clu_body')
    m.box(C, 62, 76, -14.6, -13, 14, 30, 'clu_bd', 'battery')
    m.box(C, 68, 70, -14.8, -14.4, 20, 24, 'metal', 'latch')
    m.box(C, 76, 94, -6.6, -5.0, 6.0, 8.2, 'clu_bd', 'clu_rail')                       # 발사관 연결 레일
    m.box(C, 84, 93, -7, 1, 36, 36.4, 'clu_bd', 'panel')                                 # 왼쪽 면 덮개판
    m.ltube(C, 88.5, -3, 36, 37.2, 1.3, 8, 'clu_bd', 'knob')                             # 조절 손잡이
    m.box(C, 80, 83, -11.6, -10, 36, 36.6, 'metal', 'switch')                            # 전원 · 모드 스위치
    # T자 폼: 위 가로판 + 위 폼 블록 + 왼쪽 세로 기둥
    F = 'foam'
    m.box(F, 56.6, 97.6, 3, 8, 7.6, 36.4, 'foam', 'foam_top')
    m.box(F, 59.6, 74, 8, 10, 12, 30, 'foam', 'foam_block')
    m.box(F, 78, 94, 7.9, 8.05, 13, 31, 'foam_dk', 'foam_dish', faces=['up'])          # 얕은 홈
    m.box(F, 63, 79, -6, 3, 36, 39.6, 'foam', 'foam_stem')
    m.box(F, 65, 77, -12.6, -6, 36, 39.6, 'foam', 'foam_stem')
    # 눈가리개 (뒤)
    E = 'eyepiece'
    m.tube(E, 53.4, 58, -0.4, 22, 3.0, 12, 'rubber', 'eye_tube', caps=(False, False))
    m.tube(E, 52.2, 53.6, -0.4, 22, 3.7, 12, 'rubber', 'eyecup', caps=(True, True))
    m.tube(E, 52.1, 52.2, -0.4, 22, 2.2, 12, 'glass_d', 'eye_glass', caps=(True, False))
    # 앞면: DDC 냉각 핀 · 빨간 표시등 · 큰 열상 렌즈 · 주간 창
    O = 'optics'
    m.box(O, 96, 98.4, -11, 0, 17.5, 21, 'clu_bd', 'ddc')
    for y in range(-11, 0, 2): m.box(O, 96, 99, y, y + 1, 16.5, 22, 'metal', 'ddc_fin')
    m.box(O, 95.9, 96.3, -0.8, 0.4, 23.0, 24.2, 'red', 'red_light')
    m.tube(O, 96, 101.2, -5, 28, 5.2, 16, 'rubber', 'nvs_hood', caps=(False, True))
    m.tube(O, 101.2, 101.35, -5, 28, 3.6, 16, 'glass', 'lens_glass', caps=(False, True))
    m.box(O, 96, 98.4, 0.6, 4.6, 30.4, 35.6, 'clu_bd', 'day_frame')
    m.tube(O, 98.4, 98.8, 2.6, 33, 1.7, 12, 'teal', 'day_ring', caps=(False, True))
    m.tube(O, 98.8, 98.9, 2.6, 33, 0.9, 8, 'glass', 'day_glass', caps=(False, True))
    # 렌즈 덮개 — 끈에 매달린 폼 컵 (앞이 열려 안쪽이 보임)
    L = 'lens_cap'
    m.box(L, 100.4, 101.4, -16, -10.2, 27.6, 28.4, 'rubber', 'cap_strap')
    m.box(L, 98.6, 105.4, -21, -15.4, 24, 32, 'foam', 'cap_cup', rot=[0, 0, 0])
    m.box(L, 105.4, 105.5, -20.2, -16.2, 25, 31, 'hole', 'cap_inner', faces=['north'])
    # 손잡이 2개 (뒤로 휨) — 오른쪽 손잡이에 방아쇠 · 방아쇠울, 왼쪽에 엄지 스위치
    for b, zc in (('grip_r', 11.5), ('grip_l', 33.5)):
        m.box(b, 79.3, 84.7, -15.0, -13.0, zc - 1.8, zc + 1.8, 'rubber', 'grip')
        m.box(b, 79.6, 84.0, -24.0, -15.0, zc - 1.5, zc + 1.5, 'rubber', 'grip')
        m.box(b, 79.2, 84.4, -24.6, -23.8, zc - 1.7, zc + 1.7, 'rubber_d', 'grip_end')
        for y in (-17, -19.5, -22): m.box(b, 79.4, 79.7, y - 0.6, y + 0.6, zc - 1.3, zc + 1.3, 'rubber_d', 'grip_rib')
    m.box('trigger', 84.6, 85.8, -17.6, -14.6, 11.0, 12.0, 'metal', 'trigger')
    m.box('grip_r', 87.8, 88.4, -19.2, -13.6, 10.7, 12.3, 'rubber_d', 'guard')
    m.box('grip_r', 84.0, 88.4, -19.6, -19.0, 10.7, 12.3, 'rubber_d', 'guard')
    m.ltube('grip_l', 82.4, -14.6, 35.2, 35.8, 0.8, 8, 'metal', 'thumb')
    return m

if __name__ == '__main__':
    import pickle
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jv/jav_geo.json'
    import os; os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(1024, 1024); n = m.export(out); pickle.dump(m.maps, open(out + ".maps.pkl", "wb")); print("cubes", n, "D", D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(256, 256); n = m.export(lout); pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb')); print('lod cubes', n, 'D', D)
    tout = out.replace('_geo.json', '_tube.json')
    m = build(lod=True, tube_only=True); D = m.layout(256, 256); n = m.export(tout); pickle.dump(m.maps, open(tout + '.maps.pkl', 'wb')); print('tube cubes', n, 'D', D)

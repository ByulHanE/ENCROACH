"""FGM-148 재블린 — TaCZ 1인칭 모델 (3면도 · 사용자 참고 사진 기준, cm 설계).
좌표: X 0 = 발사관 뒤 끝 → 120 = 앞 끝, Y 0 = 발사관 축(위 +), Z = 총의 왼쪽 +.  조준 장치(CLU)는 앞쪽 왼편."""
import sys, math
import numpy as np
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from geolib import Model

LOD_SKIP = {'cap_ring', 'cap_stud', 'clip', 'conduit', 'hood_wall', 'groove', 'ring', 'handle_rib', 'bolt_head', 'button', 'grip_rib', 'diopter', 'lens_ring', 'clu_bolt', 'trigger',
            'cap_bevel', 'hood_lip', 'switch', 'arm', 'latch', 'bcu_cap', 'cover_ring', 'sling'}

def build(lod=False):
    m = Model('geometry.javelin' + ('_lod' if lod else ''), S=0.47, Z0=28.4, Y0=10.0, YB=0.0, lod=lod, lod_skip=LOD_SKIP)
    g = m.g
    # ---------------- 뼈대
    m.bone_cm('root', None, 86.5, -15, 8)
    m.bone_cm('mag_and_lefthand', 'root', 60, 0)
    m.bone('lefthand', 'mag_and_lefthand', (-6, 19, 8)); m.bone('lefthand_pos', 'lefthand', (0, 8, 8))
    m.bone_cm('mag_and_bullet', 'mag_and_lefthand', 60, 0)
    m.bone_cm('magazine', 'mag_and_bullet', 60, 0)            # 발사관 통째 (재장전 때 떼고 붙임)
    m.bone_cm('mag_standard', 'magazine', 60, 0)
    m.bone_cm('front_cover', 'mag_standard', 120, 0)          # 앞 덮개 (쏘면 날아감)
    m.bone_cm('rear_cover', 'mag_standard', 0, 0)
    m.bone_cm('bullet_in_mag', 'magazine', 100, 0)
    m.bone_cm('gun_and_righthand', 'root', 86.5, -15, 8)
    m.bone('righthand', 'gun_and_righthand', (6, 19, 8)); m.bone('righthand_pos', 'righthand', (0, 8, 8))
    m.bone_cm('javelin', 'gun_and_righthand', 86.5, -15, 8)
    for n in ['clu', 'hood', 'optics', 'eyepiece', 'clu_arms']: m.bone_cm(n, 'javelin', 90, 3, 18)
    m.bone_cm('grip_l', 'javelin', 86.5, -10, 28, rot=[-12, 0, 0])
    m.bone_cm('grip_r', 'javelin', 86.5, -10, 8, rot=[-12, 0, 0])
    m.bone_cm('trigger', 'grip_r', 88.6, -12, 8)
    m.bone_cm('constraint', 'javelin', 70, 8, 18)
    m.bone_cm('positioning2', 'javelin', 120, 0)
    m.bone_cm('muzzle_pos', 'positioning2', 120.5, 0); m.bone_cm('muzzle_flash', 'positioning2', 121, 0)
    m.bone_cm('additional_magazine', 'root', 60, 0)
    idle = g(40, 31, 15); iron = g(65.5, 8.25, 18.5)
    m.bone('camera', None, idle + np.array([0, 0, -1.0]))
    m.bone('view', None, (0, 0, 0)); m.bone('idle_view', 'view', idle); m.bone('iron_view', 'view', iron)
    m.bone('refit_view', 'view', (30, 12, 6), rot=[0, 89.9, 0])
    m.bone('positioning', None, (0, 0, 0))
    m.bone('thirdperson_hand', 'positioning', g(86.5, -15, 8))
    m.bone('fixed', 'positioning', g(60, 0) + np.array([1.4, 0, 0]), rot=[0, 90, 0])
    m.bone('ground', 'positioning', g(60, -13))
    m.cube_geo('lefthand_pos', np.array([-7, 8, 6]), np.array([-4, 20, 10]), 'arm', 'arm')
    m.cube_geo('righthand_pos', np.array([4, 8, 6]), np.array([7, 20, 10]), 'arm', 'arm')

    # ---------------- 발사관 (magazine)
    T = 'mag_standard'
    m.tube(T, 12, 86, 0, 0, 7.0, 16, 'tube', 'tube', caps=(False, False))
    m.tube(T, 86, 108, 0, 0, 7.6, 16, 'tube', 'tube_front', caps=(True, False))
    for x in (88.5, 91.0, 99.0, 101.5): m.tube(T, x - 0.3, x + 0.3, 0, 0, 7.78, 16, 'tube_dark', 'groove')
    for x in (40, 63): m.tube(T, x - 0.35, x + 0.35, 0, 0, 7.16, 16, 'tube_dark', 'ring')
    m.tube(T, 26, 29.5, 0, 0, 7.08, 16, 'yellow', 'band')
    # 뒤 · 앞 완충 덮개: 팔각 둥근 원반 (가운데 두께 + 모서리 깎기)
    for (x0, x1, r) in ((0, 12, 13.0), (108, 120, 13.4)):
        m.tube(T, x0 + 1.8, x1 - 1.8, 0, 0, r, 8, 'cap', 'cap', phase=22.5, caps=(True, True))
        m.tube(T, x0, x1, 0, 0, r - 1.9, 8, 'cap', 'cap_bevel', phase=22.5)
    m.tube('rear_cover', -0.08, 0.05, 0, 0, 5.2, 16, 'hole', 'rear_hole', caps=(True, False))
    for (xa, xb) in ((-0.3, 0.0), (120.0, 120.3)):                    # 덮개 바깥 면 고무 테
        m.tube(T, xa, xb, 0, 0, 10.6, 8, 'cap_d', 'cap_ring', phase=22.5, caps=(xa < 0, xa > 0))
    for i in range(8):                                                 # 덮개 둘레 홈
        a = math.radians(i * 45 + 22.5)
        for x in (6.0, 114.0):
            m.box(T, x - 0.4, x + 0.4, 12.9 * math.sin(a) - 0.6, 12.9 * math.sin(a) + 0.6, 12.9 * math.cos(a) - 0.6, 12.9 * math.cos(a) + 0.6, 'cap_d', 'cap_stud')
    m.tube('rear_cover', -0.12, 0.0, 0, 0, 6.4, 16, 'rubber', 'cover_ring', caps=(True, False))
    m.tube('front_cover', 120.0, 120.25, 0, 0, 8.4, 16, 'rubber', 'front_cover', caps=(False, True))
    m.tube('front_cover', 120.25, 120.4, 0, 0, 6.0, 16, 'rubber_d', 'cover_ring', caps=(False, True))
    # 운반 손잡이 (위 · 약간 오른쪽)
    m.box(T, 21, 83, 8.6, 10.4, -3.6, -0.4, 'handle', 'handle')
    m.box(T, 16.5, 21.5, 6.4, 9.6, -3.4, -0.6, 'handle', 'handle_end', rot=[-35, 0, 0], pivot_cm=(19, 8, -2))
    m.box(T, 82.5, 87.5, 6.8, 9.8, -3.4, -0.6, 'handle', 'handle_end', rot=[30, 0, 0], pivot_cm=(85, 8.3, -2))
    for i in range(9):
        x = 34 + i * 4.5; m.box(T, x - 0.6, x + 0.6, 10.3, 10.7, -3.7, -0.3, 'handle_d', 'handle_rib')
    # 덮개 걸쇠 · 띠
    for x in (13.5, 106.5):
        for z in (7.3, -7.3):
            m.box(T, x - 1.0, x + 1.0, -1.2, 1.2, z - 0.4 if z > 0 else z - 0.2, z + 0.2 if z > 0 else z + 0.4, 'metal', 'latch')
    m.box(T, 92, 98, -8.1, -7.4, -2.5, 2.5, 'metal', 'latch')
    # 미사일 머리 (앞 덮개 날아간 뒤 안쪽에 보임)
    m.tube('bullet_in_mag', 108, 119.5, 0, 0, 6.3, 16, 'hole', 'tube_inside', caps=(False, True))
    m.tube('bullet_in_mag', 117.5, 119.4, 0, 0, 3.6, 8, 'seeker', 'seeker')

    # ---------------- 조준 장치 CLU (javelin 본체)
    C = 'clu'
    m.box(C, 77, 104, -10, 12, 9, 27, 'clu', 'clu_body')
    m.box(C, 79, 102, 12, 16, 9.4, 26.6, 'clu', 'clu_top')
    m.box(C, 104, 106, -6, 12, 9.6, 26.4, 'clu_d', 'clu_front')
    m.box(C, 102.5, 105.3, -10.6, -6.4, 9.6, 26.4, 'clu_d', 'clu_chamfer', rot=[0, 0, 0])
    m.box(C, 102.6, 106.2, -9.6, -5.0, 9.65, 26.35, 'clu', 'clu_chamfer', rot=[0, 0, 0])
    m.box(C, 76.5, 77.0, -8, 14, 10, 26, 'clu_d', 'clu_back')
    for (x, y) in ((79.5, -7.5), (101, -7.5), (79.5, 10), (101, 10)):
        m.ltube(C, x, y, 27.0, 27.3, 0.45, 6, 'metal', 'clu_bolt'); m.ltube(C, x, y, 8.7, 9.0, 0.45, 6, 'metal', 'clu_bolt')
    for i, y in enumerate((-4, 0, 4)):                                  # 왼쪽 판 홈
        m.box(C, 82, 99, y - 0.25, y + 0.25, 27.0, 27.15, 'clu_d', 'panel')
    for (x, y) in ((78.5, 2), (78.5, -2.5), (78.5, -6.5)):              # 뒤 스위치
        m.box(C, 76.0, 76.6, y - 0.9, y + 0.9, 22.5, 24.5, 'rubber', 'switch')
    m.vtube(C, 81, 16, 17.2, 11.2, 0.8, 8, 'rubber', 'button'); m.vtube(C, 81, 16, 17.2, 24.8, 0.8, 8, 'rubber', 'button')
    # 후드 (위가 뚫린 틀)
    H = 'hood'
    m.box(H, 78, 104, 16, 19, 9, 12, 'clu_d', 'hood')
    m.box(H, 78, 104, 16, 19, 24, 27, 'clu_d', 'hood')
    m.box(H, 78, 84, 16, 19, 12, 24, 'clu_d', 'hood')
    m.box(H, 98, 104, 16, 19, 12, 24, 'clu_d', 'hood')
    m.box(H, 84, 98, 15.9, 16.3, 12, 24, 'hole', 'hood_floor', faces=['up'])
    for (x0, x1, z0, z1) in ((77.5, 104.5, 8.6, 12), (77.5, 104.5, 24, 27.4), (77.5, 84, 12, 24), (98, 104.5, 12, 24)):
        m.box(H, x0, x1, 18.6, 19.3, z0, z1, 'clu_d', 'hood_lip')
    m.box(H, 84, 98, 12.0, 16.0, 12.0, 12.3, 'hole', 'hood_wall', faces=['east']); m.box(H, 84, 98, 12.0, 16.0, 23.7, 24.0, 'hole', 'hood_wall', faces=['west'])
    # 렌즈 (앞)
    O = 'optics'
    m.tube(O, 105.5, 108, 3.5, 21.6, 4.2, 16, 'clu_d', 'nvs_barrel')
    m.tube(O, 107.4, 108.2, 3.5, 21.6, 4.45, 16, 'metal', 'lens_ring')
    m.tube(O, 108.0, 108.25, 3.5, 21.6, 3.3, 16, 'glass', 'nvs_glass', caps=(False, True))
    m.box(O, 105.5, 107.0, 9.6, 14.4, 12.6, 17.4, 'clu_d', 'day_frame')
    m.box(O, 106.9, 107.1, 10.3, 13.7, 13.3, 16.7, 'glass', 'day_glass', faces=['north'])
    # 냉각기 · 배터리(BCU)
    m.box(O, 92, 99.5, -14, -10, 11.5, 24.5, 'clu_d', 'bcu')
    m.ltube(O, 96, -12, 24.5, 25.6, 1.2, 8, 'metal', 'bcu_cap')
    m.vtube(O, 101.5, -12.5, -10, 12, 1.4, 8, 'metal', 'dewar')
    # 눈가리개 (뒤)
    E = 'eyepiece'
    m.tube(E, 73.5, 77, 8.25, 18.5, 3.0, 16, 'rubber', 'eye_tube')
    m.tube(E, 74.8, 76.0, 8.25, 18.5, 3.4, 16, 'rubber_d', 'diopter')
    m.tube(E, 71.0, 73.5, 8.25, 18.5, 3.9, 16, 'rubber', 'eyecup', caps=(True, True))
    m.tube(E, 70.9, 71.0, 8.25, 18.5, 2.4, 16, 'glass_d', 'eye_glass', caps=(True, False))
    # CLU ↔ 발사관 고정 팔
    A_ = 'clu_arms'
    for x in (88, 102):
        m.box(A_, x - 1.2, x + 1.2, -2.5, 4.0, 6.6, 9.4, 'metal', 'arm')
        m.box(A_, x - 1.6, x + 1.6, -3.0, 4.5, 7.6, 8.4, 'clu_d', 'arm')
    # 손잡이 (아래로, 앞으로 12° 기울어짐)
    for b, z0, z1 in (('grip_l', 26.2, 29.8), ('grip_r', 6.4, 10.0)):
        m.box(b, 84.3, 88.7, -21.5, -10, z0, z1, 'rubber', 'grip')
        m.box(b, 83.8, 89.2, -22.4, -21.4, z0 - 0.3, z1 + 0.3, 'rubber_d', 'grip_end')
        for y in (-13.5, -16.5, -19.5):
            m.box(b, 83.9, 84.4, y - 0.8, y + 0.8, z0 + 0.3, z1 - 0.3, 'rubber_d', 'grip_rib')
    m.box('trigger', 88.6, 89.4, -13.5, -11.0, 7.6, 8.8, 'metal', 'trigger')
    m.box('grip_l', 84.6, 88.4, -11.0, -10.0, 26.0, 30.0, 'clu_d', 'grip_mount')
    m.box('grip_r', 84.6, 88.4, -11.0, -10.0, 6.2, 10.2, 'clu_d', 'grip_mount')
    # 아래쪽 케이블 통로 (CLU → 발사관 뒤)
    m.box(T, 30, 86, -7.6, -6.6, 3.0, 5.0, 'tube_dark', 'conduit')
    for x in (34, 50, 66, 82): m.box(T, x - 0.6, x + 0.6, -7.9, -6.4, 2.7, 5.3, 'metal', 'clip')
    # 멜빵 (발사관 위 걸쇠 사이, 납작한 띠)
    m.box(T, 30, 80, 7.2, 7.6, 3.0, 6.0, 'sling', 'sling')
    return m

if __name__ == '__main__':
    import pickle
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/jv/jav_geo.json'
    import os; os.makedirs(os.path.dirname(out), exist_ok=True)
    m = build(); D = m.layout(1024, 1024); n = m.export(out); pickle.dump(m.maps, open(out + ".maps.pkl", "wb")); print("cubes", n, "D", D)
    lout = out.replace('_geo.json', '_lod.json')
    m = build(lod=True); D = m.layout(256, 256); n = m.export(lout); pickle.dump(m.maps, open(lout + '.maps.pkl', 'wb')); print('lod cubes', n, 'D', D)

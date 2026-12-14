"""RPK-16 텍스처 2판 (12/12) — paint_k2c1 의 칠하기(TaCZ 무광 + 1px 밝은 모서리 + 검은 홈)를 쓰고 재질 밝기 · 부위 톤만 바꿈.
사진 · TaCZ AK-12 · K2C1 기준: 강철(총몸 · 덮개 · 받침쇠 · 가늠쇠 · 제동기) = 중간 회색, 폴리머(총열 덮개 · 손잡이 · 개머리 · 탄창) = 더 어두운 검정.
도트사이트 앞 렌즈는 사진처럼 푸른 반사. 글자 없음."""
import sys, pickle
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
import paint_k2c1 as P

P.BASE = {   # 사진 · TaCZ AK-12: 강철 = 중간 회색 무광(조금 푸른빛), 폴리머 = 더 어두운 검정 (둘이 확실히 구분)
    'steel': (84, 48, 22, (0.98, 1.0, 1.04)), 'steel_light': (118, 36, 14, (1.0, 1.0, 1.0)), 'steel_dark': (52, 34, 14, (1.0, 1.0, 1.0)),
    'alu': (66, 46, 20, (1.0, 1.0, 1.03)), 'alu_edge': (80, 40, 16, (1.0, 1.0, 1.02)), 'alu_dark': (28, 16, 8, (1.0, 1.0, 1.0)),
    'poly': (56, 34, 14, (1.02, 1.0, 0.98)), 'poly_dark': (28, 14, 6, (1.0, 1.0, 1.0)),
    'mag': (52, 38, 16, (1.02, 1.0, 0.98)), 'mag_dark': (30, 14, 6, (1.0, 1.0, 1.0)), 'mag_plate': (62, 38, 16, (1.0, 1.0, 1.0)),
    'rubber': (26, 12, 4, (1.0, 1.0, 1.0)),
    # 조정간 (찍어 만든 강판: 밝은 테두리 · 볼록 판 · 홈 그림자 · 어두운 앞 덧판) — 부품 사진 1번 명암
    'sel_rim': (98, 30, 12, (0.98, 1.0, 1.04)), 'sel_plate': (66, 24, 10, (0.98, 1.0, 1.04)), 'sel_panel': (82, 30, 12, (0.98, 1.0, 1.04)),
    'sel_groove': (34, 8, 4, (1.0, 1.0, 1.0)), 'sel_tab': (54, 26, 10, (0.98, 1.0, 1.04)),
}
P.PART_TONE = {'receiver': 0, 'dust_cover': 8, 'rear_trunnion': 4, 'trunnion': 4, 'rs_base': 6, 'rail_base': 8, 'rail_tooth': 12,
               'rivet': 0, 'pin': 0, 'dovetail': 6, 'mag_catch': 6, 'guard': 4, 'trigger': 8, 'selector': -16, 'lever_tab': 12,
               'charging_handle': 8, 'knob': 12, 'grip': 0, 'grip_cap': 2, 'grip_groove': 0, 'hinge_block': 4, 'hinge_lug': -2,
               'stock_tube': 6, 'stock_body': 0, 'stock_pad': 0, 'stock_lever': 4, 'handguard': 4, 'hg_ring': 6, 'hg_cap': 6,
               'barrel': 2, 'barrel_ring': 8, 'fsb': 4, 'fs_ear': 8, 'fs_post': 10, 'fs_hood': 8, 'fs_slot': 0, 'fs_hole': 0, 'fs_tower': 6, 'rs_ear': 8, 'rcv_in': 0, 'magwell': 2, 'chamber': 0, 'carrier': 10, 'bolt_head': 6, 'grip_seat': 2, 'sel_detent': 0, 'sel_rim': 12, 'sel_hub': 10, 'sel_panel': 2, 'sel_hole': 0, 'sel_groove': -50, 'sel_tab': -26, 'sel_boss': 8, 'sel_shelf': -4, 'sel_axle': 4, 'dimple': 0, 'stock_web': 0, 'stock_frame': -2, 'stock_butt': 0, 'stock_strut': 0, 'bayo_lug': 4, 'muzzle_brake': 4,
               'dot_mount': 6, 'dot_body': 4, 'dot_hood': 8, 'turret': 8, 'rs_leaf': 6,
               'mag': 0, 'mag_spine': 6, 'mag_rib': -4, 'mag_floor': 4, 'mag_lips': 4, 'mag_lug': 6,
               'mag_add': 0, 'mag_add_spine': 6, 'mag_add_rib': -4, 'mag_add_floor': 4, 'mag_add_lips': 4, 'mag_add_lug': 6}
P.SMOOTH = {'selector', 'sel_rim', 'sel_panel', 'sel_tab', 'sel_shelf', 'sel_groove', 'grip', 'mag', 'mag_add', 'mag_spine', 'mag_add_spine', 'dot_body', 'stock_body', 'stock_frame', 'stock_butt', 'stock_strut', 'handguard', 'dust_cover', 'fs_hood'}
P.FLAT = dict(P.FLAT); P.FLAT.update({'glass': (16, 34, 38), 'lens': (70, 130, 200), 'dot_r': (230, 30, 30), 'hole': (4, 4, 5)})

if __name__ == '__main__':
    maps = pickle.load(open(sys.argv[1], 'rb'))
    D = float(sys.argv[3]) if len(sys.argv) > 3 else 2.0
    Image.fromarray(P.paint(maps, D), 'RGBA').save(sys.argv[2]); print('ok')

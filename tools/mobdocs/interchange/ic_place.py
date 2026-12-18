"""인터체인지 오브젝트 배치 (12/13 · 구조물 단계 B-3): 도면 CSV 1531개 → 게임 블록 놓을 목록.
- 방향: CSV '바라봄' 방향 = 오브젝트 앞면. 모델이 원래 보는 쪽(대부분 북, 가로 1칸 벽걸이 · 카운터는 서)에서 돌림
- CSV 칸 크기와 돌린 모델 크기가 안 맞으면 크기가 맞는 쪽으로 돌림 (가까운 방향 · 앞이 트인 쪽)
- '양면 진열' = 긴 축 따라 · 조립 블록(랙 · 곤돌라 · 벽 선반 · 난간)은 CSV 길이만큼 이어 붙임
- 아케이드 게임기 줄 → 한 대씩 띄워서 (12/13 사용자) · 네온 간판 → 가게마다 오리지널 이름 (셔터 위 y+6) · 메뉴판 y+3
- 계단 · 에스컬레이터는 ic_shell.stairs_plan 과 같은 목록 (뼈대에 뚫은 자리)
출력: src/main/resources/data/encroach/interchange/objects.txt (key x y z face length · 몰 로컬) · 결과 미리보기"""
import os, sys, csv, collections, numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from ic_plan import PLAN
import ic_shell
from ic_objs_e import NEON_SHOPS

PROPS = {}
for ln in open(os.path.join(HERE, '../../../src/main/resources/assets/encroach/ic/props.txt'), encoding='utf-8'):
    if ln.startswith('#') or not ln.strip(): continue
    f = ln.rstrip('\n').split('|'); PROPS[f[0]] = dict(w=int(f[1]), h=int(f[2]), d=int(f[3]), kitP=int(f[6]), title=f[9])
NEON_KEYS = {'ic_shop_sign_%d' % a[0] for a in NEON_SHOPS}      # 가게 간판 (네온 아님)
for k in NEON_KEYS: PROPS.setdefault(k, dict(w=1, h=3, d=6, kitP=0, title=k))      # 등록 전에도 계산되게

DIRS = 'NESW'
EXACT = True                       # v9 (12/13): 허용목록 값 그대로 — 옮기기 · 자르기 · 앞으로 밀기 없음, 다른 오브젝트와 겹치면 빼고 질문 목록에 적음
V9 = os.path.join(HERE, '도면_v13')                 # v13 (12/14): 허용목록 = 배치 원본
LIST = {}
if os.path.exists(os.path.join(V9, '허용목록_전체.csv')):
    for _r in csv.DictReader(open(os.path.join(V9, '허용목록_전체.csv'), encoding='utf-8-sig')):
        if _r['구분'] == '몰 내부': LIST.setdefault(_r['ID'], []).append(_r)
CCW = {'E': 'N', 'S': 'E', 'W': 'S', 'N': 'W'}        # v7 방향 → v6 방향 (ic_rot.CW 의 거꾸로)
FACE_OF = {'북쪽': 'N', '동쪽': 'E', '남쪽': 'S', '서쪽': 'W'}
W_NATIVE = {'ic_stop_barrier', 'ic_quarantine_barrier', 'ic_power_lever', 'ic_shop_counter', 'ic_sales_counter', 'ic_idea_checkout', 'ic_breaker_row', 'ic_bio_membrane', 'ic_construction_fence', 'ic_forklift', 'ic_prize_counter',
             'ic_bench', 'ic_directory_kiosk', 'ic_container_red10', 'ic_container_pile10', 'ic_object14', 'ic_cot_crate', 'ic_shopping_cart_s'} | NEON_KEYS   # v10: 앞면 = 표 규칙(긴 변 · 짧은 변)에 맞춘 모델 앞

NAME2KEY = [  # (CSV 이름 앞부분, 키) — 위에서부터 처음 맞는 것
    ('IDEA 대형 팔레트 랙', 'KIT:rack'), ('고샨 곤돌라 진열대', 'KIT:gondola'), ('OLI 철제 자재 랙', 'KIT:oli'),
    ('벽면 행거·선반', 'KIT:clothes_wall'), ('벽면 진열장(유리문)', 'KIT:glass_cab'), ('상품 벽면 선반', 'KIT:wall_shelf'), ('약품 벽면 선반', 'KIT:med_shelf'),
    ('의약품 캐비닛(유리문)', 'KIT:med_cab'), ('아케이드 게임기 줄', 'ARCADE'),
    ('컨테이너 (빨강·파랑·초록)', 'CONT_RGB'), ('컨테이너 더미', 'CONT_PILE'), ('컨테이너 (빨강)', 'ic_container_red10'), ('컨테이너', 'CONT_GREY'),
    ('Object-14', 'ic_object14'), ('대형 황금 트리', 'ic_gold_tree'), ('팔각 분수대', 'ic_fountain_dry'), ('★ KIBA 경보', 'ic_alarm_panel'),
    ('IDEA 계산대', 'ic_idea_checkout'), ('고샨 계산대', 'ic_goshan_checkout'), ('사무 책상', 'ic_office_desk'), ('모래주머니 진지', 'ic_sandbag_wall'),
    ('공사 구역 철망 펜스', 'ic_construction_fence'), ('★ 11SR 키카드', 'ic_keycard_door'), ('간이침대', 'ic_cot_crate'), ('스캐브 캠프', 'ic_camp_tent'),
    ('밀수 터널', 'ic_tunnel_stairs'), ('분전반 줄', 'ic_breaker_row'), ('감염 고치', 'ic_cocoon_cluster'), ('감염 생체막', 'ic_bio_membrane'),
    ('승합차', 'ic_car_van'), ('해치백', 'ic_car_hatch'), ('불탄 차량', 'ic_car_burnt'), ('승용차', 'ic_car_sedan'), ('구급차', 'ic_car_ambulance'), ('SUV', 'ic_car_suv'),
    ('대형 화분', 'ic_planter_dead'), ('보급 상자 더미', 'ic_supply_pile'), ('갤러리 벤치', 'ic_bench'), ('광고 기둥', 'ic_ad_column'),
    ('쓰러진 진열대', 'ic_fallen_shelf'), ('콘크리트 방벽', 'ic_jersey_barrier'), ('몰 안내도 키오스크', 'ic_directory_kiosk'), ('쓰레기통·퇴식대', 'ic_tray_return'),
    ('쓰레기통', 'ic_trash_bin'), ('버려진 쇼핑카트', 'ic_shopping_cart'), ('상품 박스 더미', 'ic_box_pile'), ('팔레트 적재물', 'ic_pallet_wrap'),
    ('지게차', 'ic_forklift'), ('드럼통', 'ic_drum'), ('쓰레기 더미', 'ic_trash_pile'), ('계산 카운터', 'ic_shop_counter'), ('네온 간판', 'NEON'),
    ('피팅룸', 'ic_fitting_room'), ('원형 행거', 'ROUND'), ('아일랜드 진열대', 'ic_island_display'), ('진열 테이블', 'ic_display_table'), ('장비 진열대', 'ic_gear_stand'),
    ('총기 벽면 거치대', 'ic_gun_wall'), ('정면 유리창', 'ic_storefront_glass'), ('커피 바', 'COFFEE'), ('메뉴판', 'ic_menu_board'), ('주문 카운터', 'ic_order_counter'),
    ('에어하키·인형뽑기', 'ic_claw_machine'), ('일반의약품 진열대', 'ic_otc_stand'), ('주방 설비 라인', 'ic_kitchen_line'), ('식탁', 'ic_table_2x2'), ('의자', 'ic_chair'),
    ('판매 카운터', 'ic_sales_counter'), ('유리 진열 카운터', 'ic_gun_counter'), ('경품 카운터', 'ic_prize_counter'), ('★ 화장실 칸', 'ic_toilet_stall'),
    ('노란 3인 소파', 'ic_yellow_sofa'), ('금고 (Logistics)', 'ic_safe_logistics'), ('내부 철창문', 'ic_inner_gate'),
    ('★ 세이프룸 탈출 잠금 해제 스위치', 'ic_safeexit_switch'), ('경보 스위치 (KIBA 외)', 'ic_alarm_switch'), ('실내 어린이 놀이터 구역', 'SHELL')]
KITS = {'rack': 'ic_kit_rack_d%d', 'gondola': 'ic_kit_gondola_d%d', 'oli': 'ic_kit_oli_d%d', 'clothes_wall': 'ic_kit_clothes_wall', 'glass_cab': 'ic_kit_glass_cab',
        'wall_shelf': 'ic_kit_wall_shelf', 'med_shelf': 'ic_kit_med_shelf', 'med_cab': 'ic_kit_med_cab', 'glass_rail': 'ic_kit_glass_rail'}
SHOP_NEON = {}                                                           # 도면 가게 → 오리지널 네온 (도면 이름은 게임에 안 나옴)
for i, src in enumerate(['NORTEX', 'DINO CLOTHES', 'TREND', 'MODE7', 'KOSTIN', 'TOP BRAND', 'BOOTS4LIFE', "REVI'S", 'THE NATIONAL', 'YUSHKA WEAR', 'EASTLAND', 'SARA', 'URBAN CLOTHES']):
    SHOP_NEON[src] = 'ic_shop_sign_%d' % NEON_SHOPS[i][0]

def rot_size(key, r):
    p = PROPS[key]; return (p['d'], p['w']) if r % 2 else (p['w'], p['d'])

def origin_of(face, x0, z0, fw, fd, w, d):
    """돌린 모델이 (x0..x0+fw-1, z0..z0+fd-1) 를 덮게 하는 MultiPropBlock 기준점 (w, d = 모델 원래 크기)"""
    if face == 'N': return x0, z0
    if face == 'E': return x0 + d - 1, z0
    if face == 'S': return x0 + w - 1, z0 + d - 1
    return x0, z0 + w - 1

def anchor(face, x, z, cw, cd, fw, fd, back=True):
    """CSV 칸(x, z, cw, cd) 안에 돌린 모델(fw, fd)을 놓을 왼위 모서리 — 뒤를 CSV 뒷선에 붙이고 옆은 가운데"""
    cx = x + (cw - fw) // 2; cz = z + (cd - fd) // 2
    if not back: return cx, cz
    if face == 'N': return cx, z + cd - fd
    if face == 'S': return cx, z
    if face == 'E': return x, cz
    return x + cw - fw, cz

class Placer:
    def __init__(s):
        d = np.load(os.path.join(HERE, 'baked', 'shell.npz')); s.V = d['V']
        s.out = []; s.occ = {}; s.log = collections.Counter(); s.issues = []; s.conflicts = []; s.wallhits = []
    def solid(s, x, y, z):
        if not (0 <= x < ic_shell.W and 0 <= z < ic_shell.H): return True
        yy = y - ic_shell.Y0
        return 0 <= yy < s.V.shape[0] and s.V[yy, z, x] != 0
    def open_score(s, face, x0, z0, fw, fd, y):
        """앞쪽 2칸이 얼마나 트였나"""
        n = 0
        for t in (1, 2):
            if face == 'N': cells = [(x, z0 - t) for x in range(x0, x0 + fw)]
            elif face == 'S': cells = [(x, z0 + fd - 1 + t) for x in range(x0, x0 + fw)]
            elif face == 'E': cells = [(x0 + fw - 1 + t, z) for z in range(z0, z0 + fd)]
            else: cells = [(x0 - t, z) for z in range(z0, z0 + fd)]
            n += sum(not s.solid(x, y, z) and not s.solid(x, y + 1, z) for x, z in cells)
        return n
    def busy(s, x, y, z, h):
        return any(s.solid(x, yy, z) or (x, yy, z) in s.occ for yy in range(y, y + min(h, 3)))
    def add(s, key, x0, y, z0, face, length=0, src=None):
        """x0, z0 = 덮는 칸의 왼위 모서리 · face = 앞면 방향 (블록 FACING 은 원래 방향에서 돌린 값).
        조립 블록은 벽 · 다른 오브젝트에 걸린 칸을 잘라 여러 토막으로, 고정 오브젝트는 1~2칸 옮겨 보고 안 되면 뺌 (겹쳐 놓으면 먼저 놓은 것이 통째로 지워짐)"""
        p = PROPS[key]
        native = 'W' if key in W_NATIVE else 'N'
        r = (DIRS.index(face) - DIRS.index(native)) % 4
        bface = DIRS[r]
        if p['kitP']:
            L = max(1, length); along_x = (r % 2 == 0)
            def cells(a):
                return [(x0 + a, z) for z in range(z0, z0 + p['d'])] if along_x else [(x, z0 + a) for x in range(x0, x0 + p['d'])]
            if EXACT: free = [not any((x, yy, z) in s.occ for x, z in cells(a) for yy in range(y, y + min(p['h'], 3))) for a in range(L)]
            else: free = [not any(s.busy(x, y, z, p['h']) for x, z in cells(a)) for a in range(L)]
            if not all(free): s.log['조립 블록 잘라냄'] += 1
            a = 0
            while a < L:
                if not free[a]: a += 1; continue
                b = a
                while b < L and free[b]: b += 1
                n = b - a
                if n >= 2 or L <= 2 or EXACT:
                    rx, rz = (x0 + a, z0) if along_x else (x0, z0 + a)
                    fw, fd = (n, p['d']) if along_x else (p['d'], n)
                    s.emit(key, rx, y, rz, bface, face, fw, fd, n, n, p['d'], src)
                a = b
            return
        fw, fd = rot_size(key, r)
        if EXACT:
            hit = {s.occ[(x, yy, z)] for x in range(x0, x0 + fw) for z in range(z0, z0 + fd) for yy in range(y, y + p['h']) if (x, yy, z) in s.occ}
            if hit:
                s.log['겹쳐서 뺌'] += 1; s.conflicts.append((src, key, sorted({s.out[i]['src'] for i in hit}))); return
            if any(s.solid(x, yy, z) for x in range(x0, x0 + fw) for z in range(z0, z0 + fd) for yy in range(y, y + min(p['h'], 3))):
                s.log['벽 칸에 걸침'] += 1; s.wallhits.append((src, key))
            s.emit(key, x0, y, z0, bface, face, fw, fd, 0, p['w'], p['d'], src); return
        for dx, dz in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1), (2, 0), (-2, 0), (0, 2), (0, -2)):
            if not any(s.busy(x, y, z, p['h']) for x in range(x0 + dx, x0 + dx + fw) for z in range(z0 + dz, z0 + dz + fd)):
                if dx or dz: s.log['겹쳐서 옮김'] += 1
                s.emit(key, x0 + dx, y, z0 + dz, bface, face, fw, fd, 0, p['w'], p['d'], src); return
        if any((x, yy, z) in s.occ for x in range(x0, x0 + fw) for z in range(z0, z0 + fd) for yy in range(y, y + p['h'])):
            s.log['겹쳐서 뺌'] += 1; s.issues.append('뺌: %s %s (CSV %s)' % (key, (x0, z0, fw, fd), src)); return
        s.log['벽에 걸린 채 놓음'] += 1
        s.emit(key, x0, y, z0, bface, face, fw, fd, 0, p['w'], p['d'], src)
    def emit(s, key, x0, y, z0, bface, face, fw, fd, length, w, d, src):
        p = PROPS[key]
        ox, oz = origin_of(bface, x0, z0, fw, fd, w, d)
        for x in range(x0, x0 + fw):
            for z in range(z0, z0 + fd):
                for yy in range(y, y + p['h']): s.occ[(x, yy, z)] = len(s.out)
        s.out.append(dict(key=key, x=ox, y=y, z=oz, face=bface, len=length, rect=(x0, z0, fw, fd), front=face, h=p['h'], src=src))

    def choose(s, key, x, z, cw, cd, want, y, sym=False):
        """CSV 방향 want 와 칸 크기 (cw, cd) 에 맞는 앞 방향"""
        native = 'W' if key in W_NATIVE else 'N'
        cands = []
        for f in DIRS:
            r = (DIRS.index(f) - DIRS.index(native)) % 4
            fw, fd = rot_size(key, r)
            fit = (fw, fd) == (cw, cd)
            diff = 0 if want is None else min((DIRS.index(f) - DIRS.index(want)) % 4, (DIRS.index(want) - DIRS.index(f)) % 4)
            ax, az = anchor(f, x, z, cw, cd, fw, fd, not sym)
            cands.append((not fit, diff, -s.open_score(f, ax, az, fw, fd, y), f, fw, fd, ax, az))
        cands.sort()
        c = cands[0]
        if c[0]: s.log['크기 안 맞음 (가운데 정렬)'] += 1
        elif want and c[1]: s.log['크기 맞추려 돌림'] += 1
        return c[3], c[4], c[5], c[6], c[7]

    def run(self):
        """v10: 허용목록_전체.csv 의 '몰 내부' 줄을 표 순서대로 그대로 놓음 (v7 로컬 칸 → v6 칸으로 바꿔 뼈대 위에 놓고, 나중에 ic_rot 로 돌림)"""
        s = self
        rows = [v[0] for v in LIST.values()]
        rgb = 0
        for r in rows:
            o = r['이름']; mid = r['ID']
            X, Z, W_, D_ = (int(r[k]) for k in ('x', 'z', '가로', '세로')); y = int(r['y'] or 0); h = int(r['높이'] or 0)
            x, z, cw, cd = Z, 225 - X - W_, D_, W_
            dirtxt = r['방향']; w7 = FACE_OF.get(dirtxt[:2]); want = CCW[w7] if w7 else None
            both = dirtxt.startswith('양면'); sym = dirtxt.startswith('방향 없음')
            if o.endswith('유리 난간'): s.log['유리 난간 (뼈대에서 지음)'] += 1; continue
            if o.startswith(('계단', '에스컬레이터')):
                if h == 0: s.log['바닥 개구부 · 착지 칸 (뼈대에서 뚫음)'] += 1; continue
                down = '주차장' in o                                    # v13: 1층 → 지상 주차장 (높이 4)
                key = ('ic_escalator7' if down else 'ic_escalator6') if (down or o.startswith('에스컬레이터')) else 'ic_stairs6'   # v14: 주차장↔1층 = 높이 7   # 12/16: 주차장 층 6칸 → 1층↔주차장도 6칸 에스컬레이터 (주차장 바닥에서 앞으로 오름)
                s.add(key, x, 0 if down else y, z, want or 'N', src=mid); s.log['계단 · 에스컬레이터'] += 1
                continue
            if o.endswith('유리 난간'): s.log['유리 난간 (뼈대에서 지음)'] += 1; continue
            key = next((k for pre, k in NAME2KEY if o.startswith(pre)), None)
            if key == 'SHELL': s.log['바닥 표시 (뼈대에서 칠함)'] += 1; continue
            if key is None: s.issues.append('모르는 오브젝트: ' + o); continue
            src = mid
            if key.startswith('KIT:'):
                kind = key[4:]; L = max(cw, cd); depth = min(cw, cd)
                k = KITS[kind] % max(1, min(4, depth)) if '%d' in KITS[kind] else KITS[kind]
                if both or sym or want is None: face = 'N' if cw >= cd else 'E'
                else:
                    face = want
                    if (face in 'NS') != (cw >= cd): face = 'N' if cw >= cd else 'E'; s.log['조립 방향 길이 축으로'] += 1
                p = PROPS[k]; fw, fd = (L, p['d']) if face in 'NS' else (p['d'], L)
                ax, az = anchor(face, x, z, cw, cd, fw, fd, not (both or sym))
                s.add(k, ax, y, az, face, L, src); s.log['조립 블록'] += 1; continue
            if key == 'ARCADE':                                            # 한 대씩 띄워서 (게임기 1칸 · 1칸 띔)
                face = want or 'N'; L = max(cw, cd)
                for i in range(0, L, 2):
                    k = 'ic_arcade_%d' % (1 + (i // 2 + int(mid[1:])) % 3)
                    fw, fd = (1, 2) if face in 'NS' else (2, 1)
                    if face in 'NS': ax, az = x + i, (z + cd - 2 if face == 'N' else z)
                    else: ax, az = (x if face == 'E' else x + cw - 2), z + i
                    s.add(k, ax, y, az, face, src=src); s.log['아케이드 (한 대씩)'] += 1
                continue
            if key == 'CONT_RGB': key = ('ic_container_red', 'ic_container_blue', 'ic_container_green')[rgb % 3]; rgb += 1
            elif key == 'CONT_PILE': key = 'ic_container_pile10' if cw > cd and cw == 10 or cd == 4 and cw == 10 else 'ic_container_pile'
            elif key == 'CONT_GREY': key = 'ic_container_grey'
            elif key == 'ROUND': key = 'ic_round_rack_s' if (cw, cd) == (2, 2) else 'ic_round_rack'
            elif key == 'COFFEE': key = {14: 'ic_coffee_bar', 13: 'ic_coffee_bar_13', 17: 'ic_coffee_bar_17'}[max(cw, cd)]
            elif key == 'NEON':
                shop = r['구역'].split(' (')[0]
                key = SHOP_NEON.get(shop)
                if key is None: s.issues.append('간판 이름 없음 (뺌): ' + shop); continue
                y += 6
            if key == 'ic_menu_board': y += 3
            if key == 'ic_gun_wall': key = {18: 'ic_gun_wall18', 5: 'ic_gun_wall5'}.get(max(cw, cd), key)   # v13: 뒷벽 18 · 옆벽 5
            if key == 'ic_shopping_cart' and want and not (both or sym):       # v13: 표 방향이 긴 옆면인 카트 → 옆면 기준 모델 (모양 같음)
                rr = (DIRS.index(want) - DIRS.index('N')) % 4
                if rot_size(key, rr) != (cw, cd): key = 'ic_shopping_cart_s'
            face, fw, fd, ax, az = s.choose(key, x, z, cw, cd, None if (both or sym) else want, y, both or sym)
            s.add(key, ax, y, az, face, src=src)
        return s

def write(pl, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        f.write('# key x y z face length — 몰 로컬 (뼈대와 같은 기준) · ic_place.py 가 만듦\n')
        for e in pl.out: f.write('%s %d %d %d %s %d\n' % (e['key'], e['x'], e['y'], e['z'], {'N': 'north', 'E': 'east', 'S': 'south', 'W': 'west'}[e['face']], e['len']))

if __name__ == '__main__':
    pl = Placer().run()
    write(pl, os.path.abspath(os.path.join(HERE, '../../../src/main/resources/data/encroach/interchange/objects.txt')))
    print(len(pl.out), dict(pl.log)); print('\n'.join(pl.issues[:20]))

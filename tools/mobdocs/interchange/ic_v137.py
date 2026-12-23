"""v13.7 (12/19) — 실제 게임 화면 확인(사진 001~029, 인터체인지_실게임_대조표_20261219) 그대로 반영.
사용자 12/19: "실제 게임 보여줬는데 기존 오브젝트 신경 쓸 이유 없음" → 홀·계단 자리에 있던 허용목록 물건은 뺌 (뺀 목록 = 실게임_제거목록.csv).
걸음 → 칸: 1걸음 0.75m × 1.75 = 약 1.31칸.

1) 정문 3곳 (IDEA · ULTRA · OLI): 유리 탑 → 땅 높이 홀 → 홀 끝 큰 계단(반 칸씩 오름, 월드 y0 → 1층 바닥 y6)
   IDEA  홀 22걸음 ≈ 29칸 · 계단 11걸음 ≈ 14칸 · 가운데 고정 계단 + 양옆 에스컬레이터
   ULTRA 홀 10걸음 ≈ 13칸 · 계단 14걸음 ≈ 18칸 · 가운데 에스컬레이터 2 + 양옆 고정 계단
   OLI   홀 21걸음 ≈ 28칸 · 계단 14~16걸음 ≈ 20칸 · 가운데 에스컬레이터 2 + 양옆 고정 계단
   홀 위: IDEA · OLI = 지붕까지 트임(사진) · ULTRA = 2층 바닥은 남김 (12/19 답 없음 → 2층 바닥·물건 유지로 정함)
2) 유리 탑 앞면: 땅 높이 회전문 2칸(각 3칸 폭) · 가운데 막힘 · 철제 차양 2단(문 위 · 탑 중간)
   OLI 회전문은 처음에 막힘(사용자: 유리 부수고 들어감) → 일반 유리판으로 막음 (부수는 방식 미정 → 일반 유리로 둠)
3) 주차장 입구 A · B · C · D (기둥 4 · 열린 칸 5 · 기둥 밑동 노랑/검정 줄 · 높이 5칸 · 안쪽 벽에 구역 글자)
   A = IDEA 문에서 37.5걸음(≈49칸) · B = ULTRA 문에서 41걸음(≈54칸) 북쪽 · C = ULTRA 문에서 37걸음(≈49칸) 남쪽 · D = OLI 문에서 35걸음(≈46칸) 오른쪽(남)
"""
import numpy as np

HALLS = {  # 이름: (홀 z0, z1, 홀 시작 x, 홀 길이, 계단 길이, 줄 배치(z0→z1), 위로 비울 끝 y)
    'IDEA':  (40, 50, 32, 14, 10, 'EEESSSSSEEE', 18),            # 12/19 v14: 1층 평면(IDEA 정문 홀·계산대 구역 x32~67, 계산대 x60) 안에 맞춤 — 홀:계단 = 실측 22:11 비율            # E = 에스컬레이터 모델 자리(ic_escalator_l14, 허용목록 G줄) · S = 고정 계단 · D = 칸막이
    'ULTRA': (172, 181, 32, 6, 10, 'SSEEEEEESS', 11),             # 실측 홀 10 : 계단 14 걸음 · 2층 바닥(y12) 남김            # 12/19 2차: 에스컬레이터 모델 3칸 폭 2대 → 홀 폭 10 (1층 복도 양옆 벽 한 줄씩 포함)
    'OLI':   (304, 314, 32, 13, 10, 'SSEEEDEEESS', 18),           # 실측 홀 21 : 계단 14~16 걸음
}
DOORS = {'IDEA': (40, 50, 'D009'), 'ULTRA': (176, 183, 'D007'), 'OLI': (304, 314, 'D010')}
PARK = {'A': ('W', 76), 'B': ('W', 150), 'C': ('W', 201), 'D': ('W', 330)}   # v14: 정문 회전문에서 걸음 × 0.6칸 (홀이 1층 평면에 맞는 비율) · D = 서쪽 정면 OLI 탑 오른쪽 (사용자 12/19)
FONT = {'A': ['.#.', '#.#', '###', '#.#', '#.#'], 'B': ['##.', '#.#', '##.', '#.#', '##.'],
        'C': ['.##', '#..', '#..', '#..', '.##'], 'D': ['##.', '#.#', '#.#', '#.#', '##.']}


def run(s, mall, pl_out, yi, B, i0, k0):
    info = s.shell_info; FP = info['FP']; H, W = FP.shape
    foot = info['F1'] | info['F2f'] | FP
    g = lambda y, z, x: s.G[yi(y), i0 + z, k0 + x]
    def put(y, z, x, b): s.G[yi(y), i0 + z, k0 + x] = b
    inb = lambda z, x: 0 <= z < H and 0 <= x < W
    free = lambda z, x: g(0, z, x) == 0 and g(1, z, x) == 0
    CON, SMS = B('gray_concrete'), B('smooth_stone')
    rep = {'halls': {}, 'park': {}, 'removed': []}

    # ---------- 1) 정문 홀 + 큰 계단 ----------
    kill = set(); moves = []
    for name, (z0, z1, xs, Lh, Ls, lanes, ytop) in HALLS.items():
        xe = xs + Lh + Ls                                   # 계단 끝 다음 칸 = 1층 바닥
        for i, e in enumerate(mall):                        # 홀·계단 자리 물건 (주차장 y0 · 1층 y6 · 지붕까지 트인 곳은 2층 y12 도)
            ys = (0, 4) if ytop < 12 else (0, 4, 10)      # 몰 로컬 y (주차장 0 · 1층 4 · 2층 10)
            if e['y'] not in ys: continue
            x0, zz0, w, d = e['rect']
            if x0 < xe and x0 + w > xs and zz0 <= z1 and zz0 + d > z0:
                if e['key'].startswith(('ic_escalator', 'ic_stair')):   # 층 사이 오르내림은 빼지 않고 계단 끝 바로 뒤로 옮김 (2층 가는 길 유지)
                    moves.append((i, name, xe - x0)); continue
                kill.add(i)
        for z in range(z0, z1 + 1):
            for x in range(xs, xe):
                for y in range(0, ytop + 1): put(y, z, x, 0)
                put(-1, z, x, SMS)
        # 계단: k칸째 높이 = 반 칸 단위 ceil(12(k+1)/Ls) → 꼭대기 = 1층 바닥 윗면(y6)
        for k in range(Ls):
            hk = -(-14 * (k + 1) // Ls); full, half = hk // 2, hk % 2      # v14: 1층 걷는 높이 y7 = 반 칸 14
            x = xs + Lh + k
            for j, z in enumerate(range(z0, z1 + 1)):
                c = lanes[j]
                if c == 'D':                                   # 칸막이(난간): 계단보다 1칸 높게 + 유리 난간
                    top = full + (1 if half else 0)
                    for y in range(0, top + 1): put(y, z, x, CON)
                    put(top + 1, z, x, B('glass_pane'))
                    continue
                if c == 'E': continue                                  # 에스컬레이터 모델(G줄)이 들어갈 자리 = 비워 둠 (바닥만)
                mat = 'polished_andesite' if c == 'S' else 'polished_deepslate'
                for y in range(0, full): put(y, z, x, B(mat))
                if half: put(full, z, x, B(mat + '_slab[type=bottom]'))
                elif full > 0: put(full - 1, z, x, B(mat + '_stairs[facing=east,half=bottom]'))   # 한 칸 오르는 곳 = 계단 블록 (걸어서 오름)
        for z in range(z0, z1 + 1):                            # 계단 끝: 1층 바닥판 이어짐
            if g(6, z, xe) == 0: put(6, z, xe, SMS)
            for y in (7, 8, 9):
                if g(y, z, xe) != 0: put(y, z, xe, 0)
        # 홀·계단 양옆: 1층 바닥판 밑(y0~y4)은 막고(주차장과 분리, 유리창), 1층 바닥 가장자리엔 유리 난간
        OB = np.zeros((H, W), bool)
        for e in mall:
            if e['y'] != 0: continue
            x0, zz0, w, d = e['rect']; OB[max(zz0, 0):max(zz0 + d, 0), max(x0, 0):max(x0 + w, 0)] = True
        doors = []
        for z in (z0 - 1, z1 + 1):
            for x in range(xs, xe):
                if not inb(z, x): continue
                for y in range(0, 6):
                    if g(y, z, x) == 0 and not OB[z, x]:
                        put(y, z, x, CON if y in (0, 5) else B('glass'))
                if g(6, z, x) != 0 and g(7, z, x) == 0: put(7, z, x, B('glass_pane'))
        if name == 'IDEA':                                     # IDEA 홀 옆 주차장 쪽 유리문 2곳 (사진: 기둥 구역 → 주차장 유리문)
            for x in (xs + 13, xs + 14, xs + 21, xs + 22):
                z = z1 + 1
                if inb(z + 1, x) and free(z + 1, x):
                    for y in (0, 1, 2): put(y, z, x, 0)
                    doors.append((z, x))
        rep['halls'][name] = dict(z=(z0, z1), x=(xs, xe - 1), hall=Lh, stair=Ls, lanes=lanes, open_to=ytop, park_doors=doors)
    rep['moved'] = []
    for i, name, dx in moves:                                  # 옮긴 에스컬레이터: 2층 바닥 구멍도 같이 옮김
        e = mall[i]; x0, zz0, w, d = e['rect']
        for z in range(zz0, zz0 + d):
            for x in range(x0 - 1, x0 + w + 1):                # 옛 구멍 메움(2층 바닥판 y11) · 옛 난간(y12) 걷음
                if g(11, z, x) == 0: put(11, z, x, SMS)
            for x in range(x0 + dx, x0 + dx + w):
                for y in range(6, 12): put(y, z, x, 0)
        for x in range(x0 - 1, x0 + dx + w + 1):
            for z in (zz0 - 1, zz0 + d):
                if 'glass_pane' in s_pal(s, g(12, z, x)): put(12, z, x, 0)
        for z in range(zz0 - 1, zz0 + d + 1):
            if 'glass_pane' in s_pal(s, g(12, z, x0 - 1)): put(12, z, x0 - 1, 0)
        nx0 = x0 + dx                                          # 새 구멍 둘레 난간 (오르는 앞쪽 = 동쪽 끝만 비움)
        ring = [(zz0 - 1, x) for x in range(nx0, nx0 + w)] + [(zz0 + d, x) for x in range(nx0, nx0 + w)] + [(z, nx0 - 1) for z in range(zz0, zz0 + d)]
        for z, x in ring:
            if g(12, z, x) == 0 and g(11, z, x) != 0: put(12, z, x, B('glass_pane'))
        e['x'] += dx; e['rect'] = (x0 + dx, zz0, w, d)
        rep['moved'].append(dict(id=e.get('src', ''), key=e['key'], hall=name, dx=dx, rect=e['rect']))
    keep = [i for i in range(len(mall)) if i not in kill]
    rep['removed'] = [mall[i] for i in sorted(kill)]
    mall[:] = [mall[i] for i in keep]; pl_out[:] = [pl_out[i] for i in keep]

    # ---------- 2) 유리 탑 앞면: 회전문 2 · 가운데 막힘 · 차양 2단 ----------
    for name, (z0, z1, did) in DOORS.items():
        fx = {'IDEA': 29, 'ULTRA': 29, 'OLI': 29}[name]   # 12/19 v13.10: 정면 일직선 x32 → 탑 바깥 면 x29 (세 곳 같음)          # 탑 바깥 유리 면 (단면 확인)
        mid = (z0 + z1) / 2.0
        d1 = [int(np.floor(mid)) - 4 + i for i in range(3)] if (z1 - z0) >= 10 else [z0 + i for i in range(3)]
        d2 = [int(np.ceil(mid)) + 2 + i for i in range(3)] if (z1 - z0) >= 10 else [z1 - 2 + i for i in range(3)]
        for z in range(z0 - 1, z1 + 2):
            for y in (0, 1, 2):
                if z in d1 or z in d2:
                    put(y, z, fx, 0)                                   # 회전문 모델(G줄) 자리
                    if name == 'OLI': put(y, z, fx - 2, B('glass_pane'))   # OLI: 처음엔 회전문 바깥이 유리로 막힘 (부숴 들어감)
                else:
                    put(y, z, fx, B('glass'))
            put(-1, z, fx, SMS)
            # 12/19 v13.9: 차양은 뼈대(ic_shell13 유리 탑 2단 차양)에서 만듦 — 문 위 낮은 차양은 실게임에 없어서 뺌
        rep.setdefault('towers', {})[name] = dict(face_x=fx, doors=(d1, d2), oli_glass=(name == 'OLI'))

    # ---------- 3) 주차장 입구 A~D ----------
    ROOMB = np.zeros((H, W), bool)
    for r in s.LIST:
        if r['구분'] == '방·구역(벽 포함)' and r['층'] == 'B1' and r['가로']:
            a_, b_, c_, e_ = int(r['x']), int(r['z']), int(r['가로']), int(r['세로'])
            if c_ * e_ < H * W // 2: ROOMB[max(b_ - 1, 0):b_ + e_ + 1, max(a_ - 1, 0):a_ + c_ + 1] = True
    for L, (face, uc) in PARK.items():
        # face 'W' = 서쪽 면 (u = z, 깊이 v = x 증가) · 'S' = 남쪽 면 (u = x, 깊이 v = z 감소)
        cz = (lambda u, v: (u, v)) if face == 'W' else (lambda u, v: (H - 1 - v, u))
        UL = H if face == 'W' else W
        ua, ub = max(uc - 9, 0), min(uc + 9, UL - 2)                 # v14: 19칸 = 기둥 4 + 열린 칸 5 × 3
        fvs = {}; miss = []
        F2f = info['F2f']
        for u in range(ua, ub + 1):
            fv = next((v for v in range(0, 60) if inb(*cz(u, v)) and foot[cz(u, v)]), None)
            if fv is None: miss.append(u); continue
            fw_ = next((v for v in range(fv, fv + 30) if inb(*cz(u, v)) and F2f[cz(u, v)]), None)   # 12/19 v13.9: 외벽(2층 외곽) 줄
            if face == 'W': fv, fw_ = 32, None                                   # 12/19 v13.10: 서쪽 정면 일직선 x32 (바깥 띠는 뼈대에서 이미 걷음)
            if fw_ is not None and fw_ > fv:                   # 외벽 앞 1층 띠(튀어나온 기초·바닥판) = 입구 앞은 걷어 냄 → 외벽 바로 밑에 기둥 (실게임 사진 006·012·017)
                for v in range(fv, fw_):
                    z, x = cz(u, v)
                    for y in range(0, 9): put(y, z, x, 0)
                    put(-1, z, x, B('stone_bricks') if (u - ua) % 2 else B('polished_andesite'))   # 인도 포장
                fv = fw_
            path = []; ok = False
            for v in range(fv, fv + 45):
                z, x = cz(u, v)
                if not inb(z, x) or ROOMB[z, x]: break
                if FP[z, x] and free(z, x) and v > fv: ok = True; break
                path.append((z, x))
            if not ok: miss.append(u); continue
            for z, x in path:
                for y in range(0, 6): put(y, z, x, 0)
                put(-1, z, x, SMS)
            fvs[u] = fv
        cols = []
        for k in (3, 7, 11, 15):                               # 기둥 4개 → 열린 칸 5개 (각 3칸)
            u = ua + k
            if u in fvs:
                z, x = cz(u, fvs[u])
                put(0, z, x, B('yellow_concrete')); put(1, z, x, B('black_concrete'))
                for y in (2, 3, 4, 5): put(y, z, x, CON)
                cols.append((z, x))
        # 구역 글자: 입구 옆 안쪽 벽(안에서 보이는 면)에 3×5 · 안에서 바깥쪽을 보고 읽는 방향
        letter = None
        for side in ((ub + 2, ub + 3, ub + 4), (ua - 4, ua - 3, ua - 2), (ub + 6, ub + 7, ub + 8), (ua - 8, ua - 7, ua - 6)):
            spots = []
            for u in side:
                hitv = None
                for v in range(0, 70):
                    z, x = cz(u, v); z2, x2 = cz(u, v + 1)
                    if inb(z, x) and inb(z2, x2) and foot[z, x] and all(g(y, z, x) != 0 for y in range(5)) and g(2, z2, x2) == 0 and g(1, z2, x2) == 0:
                        hitv = v; break
                if hitv is None: break
                spots.append((u, cz(u, hitv)))
            if len(spots) == 3:
                rows = FONT[L]
                # 서쪽 면: 안에서 서쪽을 봄 → 왼쪽 = 북(z 작은 쪽)... 오른손 = 북 → 왼쪽 = 남(z 큰 쪽)
                # 남쪽 면: 안에서 남쪽을 봄 → 오른손 = 서(x 작은 쪽) → 왼쪽 = 동(x 큰 쪽)
                order = sorted(spots, key=lambda t: -t[0])
                for c in range(3):
                    z, x = order[c][1]
                    for r_ in range(5):
                        if rows[r_][c] == '#': put(4 - r_, z, x, B('black_concrete'))
                letter = [t[1] for t in spots]; break
        rep['park'][L] = dict(face=face, u=(ua, ub), opened=len(fvs), miss=len(miss), cols=cols, letter=letter)
    # 12/19 v13.10: 서쪽 정면 일직선 — 정면 줄(x32) 바로 앞 6칸에 남은 덩어리(옛 1층 띠 · 바닥판 조각) 정리. 유리 탑 3곳 칸은 그대로
    TOWER_Z = [(38, 53), (174, 186), (302, 317)]
    ncl = 0
    for z in range(11, 342):
        if any(a <= z < b for a, b in TOWER_Z): continue
        for x in range(26, 32):
            for y in range(1, 45):
                if g(y, z, x) != 0: put(y, z, x, 0); ncl += 1
    rep['front_clean'] = ncl
    rep['added'] = place_real(s, mall)
    return rep


def foot_wall(g, z, x):
    return False


def s_pal(s, b):
    from ic_shell import PAL
    return PAL[b] if b else 'air'


REAL_KEYS = [('승합차', 'ic_car_van'), ('승용차', 'ic_car_sedan'), ('정문 홀 에스컬레이터 (높이 7)', 'ic_escalator7'), ('정문 홀 에스컬레이터 (길이 14)', 'ic_escalator_l14'), ('정문 홀 에스컬레이터 (길이 18)', 'ic_escalator_l18'), ('정문 홀 에스컬레이터 (길이 20)', 'ic_escalator_l20'),
             ('회전문', 'ic_revolving_door'), ('엘리베이터 2대', 'ic_elevator_pair'), ('경비 초소', 'ic_guard_booth'), ('컨테이너 (초록)', 'ic_container_green'),
             ('콘크리트 방벽', 'ic_jersey_barrier'), ('모래주머니 진지', 'ic_sandbag_wall')]


def place_real(s, mall):
    """허용목록 '실게임 추가'(G) 줄 놓기. 칸이 딱 맞는 줄 = 그 자리 그대로 · 이름에 [구역] = 칸 안에서 빈 자리(가운데부터) 찾아 놓음."""
    import ic_place
    from ic_shell import yi
    OX, OZ = 256, 91; i0, k0 = 131, 296
    g = lambda y, z, x: s.G[yi(y), i0 + z, k0 + x]
    taken = set()
    for e in mall:
        if e['y'] != 0: continue
        x0, z0, w, d = e['rect']
        for z in range(z0, z0 + d):
            for x in range(x0, x0 + w): taken.add((z, x))
    out = []
    for r in s.LIST:
        if r['구분'] != '실게임 추가': continue
        key = next(k for pre, k in REAL_KEYS if r['이름'].startswith(pre))
        face = r['방향'][-1]; y = int(r['y'] or 0)
        p = ic_place.PROPS[key]
        native = 'W' if key in ic_place.W_NATIVE else 'N'
        rr = (ic_place.DIRS.index(face) - ic_place.DIRS.index(native)) % 4
        fw, fd = ic_place.rot_size(key, rr); h = p['h']
        X, Z, W_, D_ = int(r['x']) - OX, int(r['z']) - OZ, int(r['가로']), int(r['세로'])
        n = 2 if '2개' in r['이름'] else 1
        if '[구역]' not in r['이름']:
            s.obj(key, X + OX, y, Z + OZ, face, src=r['ID']); out.append((r['ID'], key, (X, Z, fw, fd), 'fixed'))
            for z in range(Z, Z + fd):
                for x in range(X, X + fw): taken.add((z, x))
            continue
        cx, cz = X + W_ / 2, Z + D_ / 2
        cands = sorted(((x, z) for x in range(X, X + W_ - fw + 1) for z in range(Z, Z + D_ - fd + 1)), key=lambda t: (t[0] + fw / 2 - cx) ** 2 + (t[1] + fd / 2 - cz) ** 2)
        for _ in range(n):
            ok = None
            for x, z in cands:
                cells = [(zz, xx) for zz in range(z - 1, z + fd + 1) for xx in range(x - 1, x + fw + 1)]   # 둘레 1칸 띄움
                if any(c in taken for c in cells): continue
                if any(g(yy, zz, xx) != 0 for zz in range(z, z + fd) for xx in range(x, x + fw) for yy in range(y, y + h)): continue
                if any(g(y - 1, zz, xx) == 0 for zz in range(z, z + fd) for xx in range(x, x + fw)): continue
                ok = (x, z); break
            if not ok: out.append((r['ID'], key, None, '빈 자리 없음')); continue
            x, z = ok
            s.obj(key, x + OX, y, z + OZ, face, src=r['ID']); out.append((r['ID'], key, (x, z, fw, fd), 'zone'))
            for zz in range(z, z + fd):
                for xx in range(x, x + fw): taken.add((zz, xx))
    return out

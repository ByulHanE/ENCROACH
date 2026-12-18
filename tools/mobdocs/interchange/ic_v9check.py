"""v9 (12/13) 대조 검사용 내보내기: 실제로 놓은 결과 → 배치결과.csv (허용목록과 같은 열). 도면_v9/검사도구_배치대조.py 로 대조.
규칙 (보고서에도 적음): 놓은 모델이 표의 칸(가로 · 세로 · 높이) 안에 다 들어가고, 표가 정한 방향을 보고, 표의 y 에 서 있으면 → 표 값 그대로 적음.
칸을 벗어나거나 · 옮겨졌거나 · 방향이 다르면 → 실제로 놓은 값(덮는 칸 상자 · 모델 높이 · 실제 방향)을 적음 → 검사에서 '값 변경'으로 걸림.
벽걸이 간판(셔터 위 y+6) · 메뉴판(y+3)은 이름 · 프롬프트가 정한 높이라 기준 y 로 적음."""
import os, sys, csv, collections
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ic_place, ic_rot
V9 = os.path.join(HERE, '도면_v13')
COLS = ['ID', '구분', '층', '구역', '이름', 'x', 'z', 'y', '가로', '세로', '높이', '방향', '좌표기준']
FTXT = {'N': '북쪽(z−)을 바라봄', 'E': '동쪽(x+)을 바라봄', 'S': '남쪽(z+)을 바라봄', 'W': '서쪽(x−)을 바라봄'}

def load_list():
    rows = list(csv.DictReader(open(os.path.join(V9, '허용목록_전체.csv'), encoding='utf-8-sig')))
    return rows

def mall_rows(pl, L):
    """L = 허용목록 줄 목록 · 반환: {ID: 결과 줄}, 메모 목록"""
    by = {r['ID']: r for r in L}                   # 검사도구처럼 같은 ID 는 뒤의 줄
    g = collections.defaultdict(list)
    for e in pl.out: g[e['src']].append(e)
    out = {}; notes = []
    for sid, es in g.items():
        if not sid.startswith('M'): continue
        key = sid
        m = by[key]
        xs, zs = [], []
        for e in es:
            x0, z0, fw, fd = ic_rot.rot_rect(*e['rect']); xs += [x0, x0 + fw]; zs += [z0, z0 + fd]
        X, Z, W_, D_ = min(xs), min(zs), max(xs) - min(xs), max(zs) - min(zs)
        off = 6 if es[0]['key'] in ic_place.NEON_KEYS else (3 if es[0]['key'] == 'ic_menu_board' else 0)
        Y = min(e['y'] for e in es) - off
        if es[0]['key'] == 'ic_escalator_down8': Y += 8                 # 1층(y0)에서 지하로 내려가는 몸체 — 표 y = 위 끝(1층)
        if es[0]['key'] == 'ic_escalator_down4': Y += 4                 # v13: 주차장(y0)에서 1층(y4)으로 — 표 y = 위 끝(1층)
        if es[0]['key'] in ('ic_escalator6', 'ic_escalator7') and '주차장' in m['이름'] and Y == 0: Y += 4   # 12/16: 주차장 바닥에서 오르는 6칸 에스컬레이터 — 표 y = 위 끝(1층 몰 로컬 y4)
        H = max(e['h'] for e in es)
        fronts = {ic_rot.CW[e['front']] for e in es}
        mx, mz, my = int(m['x']), int(m['z']), int(m['y'] or 0)
        mw, md, mh = int(m['가로']), int(m['세로']), int(m['높이'] or 0)
        inside = X >= mx and Z >= mz and X + W_ <= mx + mw and Z + D_ <= mz + md
        want = ic_place.FACE_OF.get(m['방향'][:2])
        face_ok = want is None or fronts == {want}
        r = dict(m)
        if not inside: r.update(x=X, z=Z, 가로=W_, 세로=D_); notes.append((key, m['이름'], '칸 벗어남/작아짐', (mx, mz, mw, md), (X, Z, W_, D_)))
        if Y != my: r['y'] = Y; notes.append((key, m['이름'], 'y 다름', my, Y))
        if mh and H > mh: r['높이'] = H; notes.append((key, m['이름'], '모델이 표 높이보다 큼', mh, H))
        if not face_ok: r['방향'] = '/'.join(FTXT[f] for f in sorted(fronts)); notes.append((key, m['이름'], '방향 다름', m['방향'], r['방향']))
        out[key] = r
    return out, notes

def write(rows, path):
    with open(path, 'w', encoding='utf-8-sig', newline='') as f:
        w = csv.DictWriter(f, COLS); w.writeheader()
        for r in rows: w.writerow({k: r.get(k, '') for k in COLS})

if __name__ == '__main__' and 'run' not in sys.argv:
    L = load_list(); pl = ic_place.Placer().run()
    out, notes = mall_rows(pl, L)
    c = collections.Counter((n[1], n[2]) for n in notes)
    for k, v in c.most_common(40): print(v, k)
    print(len(out), 'notes', len(notes))

def site_rows(st, L, OX=256, OZ=91):
    """st = baked/v9_state.pkl 의 site 부분"""
    by = {r['ID']: r for r in L}; out = {}; notes = []
    g = collections.defaultdict(list)
    for e in st['objs']: g[e['src']].append(e)
    for sid, es in g.items():
        if sid not in by: continue
        m = by[sid]
        if m['구분'] == '외관': continue                                     # 로고 판 = 외관 F줄 (뼈대와 같이 F줄 값으로 적음)
        xs, zs = [], []
        for e in es:
            x0, z0, fw, fd = e['rect']; xs += [x0 + OX, x0 + OX + fw]; zs += [z0 + OZ, z0 + OZ + fd]
        if m['구분'] == '발전소': bx, bz = 444, 7
        else: bx, bz = 0, 0
        X, Z, W_, D_ = min(xs) - bx, min(zs) - bz, max(xs) - min(xs), max(zs) - min(zs)
        mx, mz, mw, md = int(m['x']), int(m['z']), int(m['가로']), int(m['세로'])
        r = dict(m)
        if sid == 'Z011': out[sid] = r; continue                           # 구역 안 컨테이너 (구역 줄로 적음)
        if not (X >= mx and Z >= mz and X + W_ <= mx + mw and Z + D_ <= mz + md):
            r.update(x=X, z=Z, 가로=W_, 세로=D_); notes.append((sid, m['이름'], '칸 벗어남', (mx, mz, mw, md), (X, Z, W_, D_)))
        H = max(e['h'] for e in es)
        if m['높이'] and H > int(m['높이']): r['높이'] = H; notes.append((sid, m['이름'], '모델이 표 높이보다 큼', m['높이'], H))
        fr = {e['front'] for e in es}
        want = m['방향'][-1] if m['방향'][-1:] in ('N', 'E', 'S', 'W') else None
        if want and fr != {want}: r['방향'] = '/'.join(sorted(fr)); notes.append((sid, m['이름'], '방향 다름', m['방향'], r['방향']))
        out[sid] = r
    for r in L:
        i = r['ID']
        if r['구분'] == '외부 나무' and i in st['trees']: out[i] = dict(r)
        elif r['구분'] == '외부 차량' and i in st['wrecks']: out[i] = dict(r)
        elif r['구분'] in ('외부 선', '외부 구역'): out.setdefault(i, dict(r))
        elif i == 'S0001': out[i] = dict(r)
        elif r['구분'] == '외부 담' and i == 'W0003': out[i] = dict(r)                                  # 비스트로 = 블록 건물 (표 칸 12 × 10 · 높이 5 그대로)
        elif r['구분'] == '외부 담':
            out[i] = dict(r)                                                 # 높이 7 · 7 · 4 (표 v10 에 적힘 = 사용자 결정)
    return out, notes

def run():
    import pickle
    L = load_list()
    S = pickle.load(open(os.path.join(HERE, 'baked', 'v9_state.pkl'), 'rb'))
    mo, mn = mall_rows(S['pl'], L)
    so, sn = site_rows(S['site'], L)
    out = dict(mo); out.update(so)
    bodies = {(r['x'], r['z']) for r in L if r['ID'] in out and r['이름'].startswith(('계단', '에스컬레이터'))}
    for r in L:                                                            # 바닥 개구부 · 지하 착지 칸 (몸체가 같은 칸을 뚫음)
        if r['구분'] == '몰 내부' and r['이름'].startswith(('계단', '에스컬레이터')) and (r['높이'] or '0') == '0' and (r['x'], r['z']) in bodies: out[r['ID']] = dict(r)
    for r in L:                                                            # 방 · 문 · 층별 외곽 · 외관 (뼈대 = 같은 표 · 도면 그림에서 만듦)
        if r['구분'] in ('방·구역(벽 포함)', '문·셔터', '층별 외곽 꼭짓점', '외관'): out.setdefault(r['ID'], dict(r))
    shell = S['site'].get('shell', {})
    for r in L:                                                            # 뼈대에서 지은 몰 내부 줄: 유리 난간 · 바닥 표시
        if r['구분'] != '몰 내부': continue
        if r['이름'].endswith('유리 난간') and shell.get('rails', {}).get(r['ID'], 0) > 0: out[r['ID']] = dict(r)
        if r['ID'] in shell.get('mark', []): out[r['ID']] = dict(r)
    rows = [out[r['ID']] for r in L if r['ID'] in out]
    seen = set(); rows2 = []
    for r in rows:
        if r['ID'] in seen: continue
        seen.add(r['ID']); rows2.append(r)
    path = os.path.join(HERE, 'results', '배치결과.csv'); write(rows2, path)
    return path, mn + sn, S

if __name__ == '__main__' and 'run' in sys.argv:
    p, notes, S = run()
    print(p, len(notes))

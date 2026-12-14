# -*- coding: utf-8 -*-
# 출력이 길면: python 검사도구_배치대조.py 허용목록_전체.csv 배치결과.csv > 검사결과.txt
"""허용 목록과 실제 배치 결과를 대조: 임의 추가 / 누락 / 값 변경을 찾아냄
사용: python 검사도구_배치대조.py 허용목록_전체.csv 배치결과.csv"""
import csv, sys
COLS = ['x', 'z', 'y', '가로', '세로', '높이', '방향']
def load(p):
    with open(p, encoding='utf-8-sig') as f: return {r['ID'].strip(): r for r in csv.DictReader(f) if r.get('ID')}

def same(a, b):
    a, b = (a or '').strip(), (b or '').strip()
    if a == b: return True
    try: return float(a) == float(b)
    except ValueError: return False
ok, res = load(sys.argv[1]), load(sys.argv[2])
extra = sorted(set(res) - set(ok)); miss = sorted(set(ok) - set(res))
chg = []
for i in sorted(set(ok) & set(res)):
    for c in COLS:
        if c in res[i] and not same(ok[i].get(c), res[i].get(c)): chg.append((i, c, ok[i].get(c), res[i].get(c)))
print(f'[임의 추가] {len(extra)}건  (목록에 없는 ID — 전부 지울 것)')
for i in extra: print('  +', i, res[i].get('이름', ''))
print(f'[누락] {len(miss)}건  (목록에 있는데 안 만든 것)')
for i in miss: print('  -', i, ok[i].get('이름', ''))
print(f'[값 변경] {len(chg)}건  (위치·크기·방향이 목록과 다름)')
for i, c, a, b in chg: print(f'  * {i} {c}: 목록 {a} → 결과 {b}')
print('결과:', '통과 ✅' if not (extra or miss or chg) else '불합격 ❌ — 고친 뒤 다시 검사')
sys.exit(0 if not (extra or miss or chg) else 1)

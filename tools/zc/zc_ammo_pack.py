"""잠식 탄 4계열 → ZeroContact 탄 팩 (12/7 · 3차) — ZeroContact 의 Alt 탄 고르기 창 · 관통 등급(방탄복)과 그대로 맞물리게.
  일반탄 = TaCZ 기본 탄 (그대로) · 조잡한 탄 / FMJ 탄 / AP 탄 = ZeroContact 탄 정의 (zerocontact:enc_<등급>_<구경>)
수치는 ZeroContact 기본 팩의 같은 구경 탄(HP · FMJ · AP)을 기준으로 맞춤. 조잡한 탄 그림만 잠식이 직접 그림, FMJ · AP 그림은 ZeroContact 의 'AP' 그림을 가리킴(복사 X).
  python3 zc_ammo_pack.py → src/main/resources/zc_pack/encroach_ammo/... + zc_pack/index.txt (모드가 시작할 때 config/zerocontact/packs 로 풂)"""
import os, json
from PIL import Image
ROOT = '/home/claude/encroach/src/main/resources/zc_pack'
P = f'{ROOT}/encroach_ammo'
import sys
sys.path.insert(0, '/home/claude/encroach/tools/ammo')
from ammo_data import CAL as TABLE
from ammo_ballistics import BASE as BAL, vfdm                                                              # 탄도 (12/7 · 11차)
from ammo_real import code as real_code, desc as real_desc                                                  # 실제 탄 이름 (12/7 · 10차)                                                                           # 모든 TaCZ 탄종 (12/7 · 9차)
AP_ARMOR = {'pistol': 0.08, 'magnum': 0.12, 'rifle': 0.12, 'sniper': 0.3, 'shotgun': 0.13}


def stats(cal):
    """등급별 {관통, 방어구 피해, 살 피해, 반동, 퍼짐, 수명}"""
    grp, _, _, _, _, (pc0, pc1, pc2), fl, life, _ = TABLE[cal]
    ap_ad = 0.44 if cal == '50bmg' else AP_ARMOR[grp]
    if cal == '12g':
        return dict(crude=(1, 0.08, 0.4, 0.98, 1.25, 22), fmj=(4, 0.1, 12, 1.05, 1.1, 40), ap=(7, 0.13, 16, 1.12, 1.1, 42))
    return dict(crude=(pc0, 0.04, round(fl * 1.5, 1), 0.98, 1.3, int(life * 0.85)),
                fmj=(pc1, 0.06 if grp != 'sniper' else 0.12, fl, 1.0, 1.0, life),
                ap=(pc2, ap_ad, round(fl * 0.65, 1), 1.1, 1.05, life))


CAL = {c: ('tacz:' + c, v[1], None, stats(c)) for c, v in TABLE.items()}
GRADE_KO = dict(crude='조잡한 탄', fmj='FMJ 탄', ap='철갑탄 (AP)')
GRADE_EN = dict(crude='Crude', fmj='FMJ', ap='AP')
CAL_EN = {'12g': '12 Gauge'}


def W(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w'), indent=2, ensure_ascii=False)


def crude_icon(cal):
    """조잡한 탄 그림 (16×16): 손으로 만든 듯 고르지 않은 탄 3발 + 녹슨 구리 + 흠집 (잠식 자체). 구경마다 길이 · 탄두 모양이 다름"""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    shell = cal == '12g'
    rifle = cal in ('556x45', '762x39', '308')
    H = {'9mm': (6, 7, 6), '45acp': (7, 8, 7), '556x45': (11, 12, 10), '762x39': (10, 11, 9), '308': (12, 13, 12), '12g': (9, 10, 8)}[cal]
    TIP = {'9mm': 2, '45acp': 3, '556x45': 4, '762x39': 4, '308': 4, '12g': 2}[cal]
    if shell: cas, tip, dark = (168, 52, 40), (150, 120, 60), (110, 34, 26)
    else: cas, tip, dark = (176, 120, 64), ((120, 104, 92) if rifle else (122, 118, 112)), (128, 84, 44)
    def put(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), c + (255,))
    base = 14
    for k, (x, h) in enumerate(zip((2, 7, 12), H)):
        x -= 1 if k == 2 and rifle else 0
        top = base - h
        for y in range(top, base + 1):
            is_tip = y < top + TIP
            for dx in range(3):
                if is_tip and not shell:
                    if rifle and y < top + 2 and dx != 1: continue                                          # 뾰족한 소총 탄두
                    if not rifle and y == top and dx != 1: continue                                         # 둥근 권총 탄두
                    c = tip
                else:
                    c = (60, 56, 50) if (shell and y >= base - 1) else cas                                  # 산탄: 아래 쇠 테
                    if shell and is_tip: c = tuple(int(v * 0.85) for v in cas)
                if dx == 0: c = tuple(min(255, int(v * 1.18)) for v in c)
                if dx == 2: c = tuple(int(v * 0.72) for v in c)
                put(x + dx, y, c)
        put(x + (k % 2) + 1 if k == 1 else x + (k % 2), base - 2 - k % 2, (90, 60, 30))                     # 흠집
        if not shell: put(x + 2, top + TIP + 1, dark)                                                       # 고르지 않은 압착 자국
        for dx in range(3): put(x + dx, base + 1, (60, 40, 22))                                             # 바닥 테
    return im


def main():
    W(f'{P}/manifest.json', {'pack_name': 'encroach_ammo', 'author': 'Encroach', 'version': '1.0.0'})
    W(f'{P}/pack.mcmeta', {'pack': {'pack_format': 15, 'description': 'Encroach ammo grades'}})
    ko, en = {}, {}
    for cal, (tid, name, ap_tex, g) in CAL.items():
        for grade, (pc, ad, fd, rc, ia, life) in g.items():
            v = f'enc_{grade}_{cal}'
            vf, dm = vfdm(cal, grade); _, bf, bg, _ = BAL[cal]
            d = {'ammo_id': tid, 'variant': v, 'life': life, 'friction': round(bf * dm, 4), 'gravity': round(bg / (vf * vf), 4),   # 실제 탄 탄도: 저항 = 기준 × dm · 낙차 = 기준 ÷ vf² (12/7 · 11차)
                 'recoil_multiplier': rc, 'inaccuracy_multiplier': ia, 'penetration_class': pc, 'armor_damage': ad, 'flesh_damage': fd,
                 'stack_size': TABLE[cal][8]}
            if cal == '12g': d['bullet_amount'] = 8 if grade == 'crude' else 1
            W(f'{P}/data/zerocontact/ammoDefinitions/{v}.json', d)
            tex = f'encroach:item/ammo/{grade}_{cal}'                                                      # 잠식 탄 그림 (12/7 · 7차, tools/ammo_icons)
            W(f'{P}/assets/zerocontact/models/item/{v}.json', {'parent': f'encroach:item/ammo/{grade}_{cal}'})   # 잠식 탄 모델 그대로 (TaCZ 칸 그림 + 등급 표, 12/7 · 11차)
            TIER = {'crude': '조잡', 'fmj': 'FMJ', 'ap': 'AP'}[grade]
            ko[f'item.zerocontact.{v}'] = f'[{TIER}] {name} {real_code(cal, grade)} {real_desc(cal, grade)}'
            en[f'item.zerocontact.{v}'] = f'[{GRADE_EN[grade]}] {TABLE[cal][2]} {real_code(cal, grade)}'
    ko['itemGroup.zerocontact.encroach_ammo'] = '잠식 탄약'; en['itemGroup.zerocontact.encroach_ammo'] = 'Encroach Ammo'
    ko['tooltip.zerocontact.pack.encroach_ammo'] = '잠식 탄약 팩'; en['tooltip.zerocontact.pack.encroach_ammo'] = 'Encroach Ammo Pack'
    W(f'{P}/assets/zerocontact/lang/ko_kr.json', ko); W(f'{P}/assets/zerocontact/lang/en_us.json', en)
    files = []
    for dp, dn, fn in os.walk(P):
        for f in fn: files.append(os.path.relpath(os.path.join(dp, f), ROOT).replace(os.sep, '/'))
    open(f'{ROOT}/index.txt', 'w').write('\n'.join(sorted(files)) + '\n')
    print(len(files), 'files')


if __name__ == '__main__':
    main()

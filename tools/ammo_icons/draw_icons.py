"""잠식 탄 그림 (32×32, 12/7 · 2차) — ZeroContact 탄 그림과 '같은 결'로 처음부터 새로 그림 (복사 · 따라 찍기 X).
 결: 32×32 · 어두운 테두리가 있는 세로 탄(권총 3 · 소총 4 · 산탄 2) + 가운데 가로 구경 띠(왼쪽 끝까지, 오른쪽은 계단식 비스듬) + 그 아래 등급 표.
 글자는 잠식 자체 5줄 픽셀 글꼴. 띠 색 = 구경, 표 색 = 등급 (조잡 CR 녹갈색 · 일반 STD 회색 · FMJ 하늘 · AP 붉은).
 탄두도 등급마다: 조잡 = 납빛 + 찌그러짐 · 일반 = 구리 · FMJ = 밝은 구리 · AP = 검은(소총) / 쇠빛(권총) 탄두.
  python3 draw_icons.py            → src/main/resources/assets/encroach/textures/item/ammo/<등급>_<구경>.png + models
  python3 draw_icons.py sheet.png  → 한눈에 보기"""
import os, sys, json
from PIL import Image
ROOT = '/home/claude/encroach/src/main/resources/assets/encroach'
sys.path.insert(0, '/home/claude/encroach/tools/ammo')
from ammo_data import CAL as TABLE                                                                           # 모든 TaCZ 탄종 (12/7 · 9차)
CALS = list(TABLE)
from ammo_real import R as REAL, code as real_code                                                       # 실제 탄 이름 · 생김새 (12/7 · 10차)
GRADES = ['crude', 'normal', 'fmj', 'ap']
KIND = {c: v[3] for c, v in TABLE.items()}
TEXT = {c: v[2] for c, v in TABLE.items()}
BAND = {c: v[4] for c, v in TABLE.items()}
BAND_TXT = {c: (24, 20, 16) for c, v in TABLE.items() if 0.299 * v[4][0] + 0.587 * v[4][1] + 0.114 * v[4][2] > 140}
TAG = {'crude': (196, 122, 52), 'normal': (170, 174, 180), 'fmj': (86, 176, 236), 'ap': (232, 30, 44)}
TAG_TXT = {'crude': 'CR', 'normal': 'STD', 'fmj': 'FMJ', 'ap': 'AP'}
OUT = (70, 20, 22)                                                                                           # 탄 테두리 (짙은 적갈)
# 5줄 픽셀 글꼴 (잠식 자체)
F = {'0': ['111', '101', '101', '101', '111'], '1': ['01', '11', '01', '01', '01'], '2': ['111', '001', '111', '100', '111'],
     '3': ['111', '001', '011', '001', '111'], '4': ['101', '101', '111', '001', '001'], '5': ['111', '100', '111', '001', '111'],
     '6': ['111', '100', '111', '101', '111'], '7': ['111', '001', '001', '010', '010'], '8': ['111', '101', '111', '101', '111'],
     '9': ['111', '101', '111', '001', '111'], '.': ['0', '0', '0', '0', '1'], 'M': ['10001', '11011', '10101', '10001', '10001'], 'm': ['00000', '11110', '10101', '10101', '10101'],
     'A': ['010', '101', '111', '101', '101'], 'C': ['111', '100', '100', '100', '111'], 'G': ['111', '100', '101', '101', '111'],
     'P': ['111', '101', '111', '100', '100'], 'R': ['110', '101', '110', '101', '101'], 'S': ['111', '100', '111', '001', '111'],
     'T': ['111', '010', '010', '010', '010'], 'D': ['110', '101', '101', '101', '110'], 'F': ['111', '100', '110', '100', '100'],
     'J': ['001', '001', '001', '101', '111'], 'x': ['000', '000', '101', '010', '101'], 'W': ['10001', '10001', '10101', '11011', '10001'], 'B': ['110', '101', '110', '101', '110'],
     'L': ['100', '100', '100', '100', '111'], 'N': ['1001', '1101', '1011', '1001', '1001'], 'H': ['101', '101', '111', '101', '101'],
     'U': ['101', '101', '101', '101', '111'], 'V': ['101', '101', '101', '101', '010'], 'O': ['111', '101', '101', '101', '111'], 'I': ['111', '010', '010', '010', '111'], 'K': ['101', '101', '110', '101', '101'], 'E': ['111', '100', '110', '100', '111'], '-': ['00', '00', '11', '00', '00']}

def k(c, f): return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)
def put(im, x, y, c):
    if 0 <= x < 32 and 0 <= y < 32: im.putpixel((x, y), c if len(c) == 4 else tuple(c) + (255,))
def text_w(s): return sum(len(F[ch][0]) + 1 for ch in s) - 1
def text(im, s, x, y, col):
    for ch in s:
        g = F[ch]
        for r, row in enumerate(g):
            for c, b in enumerate(row):
                if b == '1': put(im, x + c, y + r, col)
        x += len(g[0]) + 1

# 탄 한 발 가로 단면 밝기 (왼쪽 빛)
def prof(w):
    base = [0.66, 0.92, 1.34, 1.12, 0.96, 0.82, 0.7, 0.62, 0.58, 0.54, 0.52, 0.5]
    return base[:w] if w <= len(base) else base + [0.5] * (w - len(base))

STEEL = (128, 134, 110)                                                                                      # 래커 칠한 강철 탄피 (녹회색)

def cartridge(im, x0, w, top, tip_h, kind, grade, idx, cal):
    """x0 = 왼쪽 테두리, w = 안쪽 폭, top = 탄두 꼭대기, 아래는 31까지 — 생김새는 실제 탄 표(ammo_real)대로"""
    if grade == 'crude':                                                                                     # 재생탄: 탄피 · 탄두가 발마다 제각각
        case_t = ('brass', 'steel', 'brass')[idx % 3]; tip_t = ('sp', 'fmj', 'sp', 'fmj')[idx % 4]; paint = None
    else:
        _, _, case_t, tip_t, paint = REAL[cal][grade]
    brass = {'brass': (196, 112, 58), 'steel': STEEL}.get(case_t, (196, 112, 58))
    if grade == 'crude': brass = k(brass, 0.85)
    tip = {'fmj': (172, 80, 52), 'hp': (176, 88, 56), 'sp': (150, 146, 140), 'ap': (52, 50, 56), 'steel': (150, 156, 164)}.get(tip_t, (172, 80, 52))
    hull = None
    if kind == 'shell':
        hull = {'crude': (150, 58, 50), 'normal': (200, 32, 52), 'fmj': (40, 120, 60), 'ap': (40, 44, 52)}[grade]   # 벅샷 붉은 · 슬러그 녹색 · AP 검은 통
    P = prof(w)
    for y in range(top, 32):
        t = y - top
        if kind == 'shell': inset = 0
        elif kind.startswith('rifle'):
            inset = max(0, (w // 2) - (t * w) // (2 * max(1, tip_h - 1))) if t < tip_h else 0
        else:
            inset = [w // 2 - 1, 2, 1, 0][t] if t < 4 else 0
            inset = max(0, inset)
        for c in range(inset, w - inset):
            if kind == 'shell':
                base = hull if y < 27 else (196, 170, 90)
                if y == 27: base = k((196, 170, 90), 1.15)
            elif t < tip_h:
                base = tip
                if paint and t < max(2, tip_h // 2): base = paint                                            # 탄두 끝 칠 (군용 표식)
                if tip_t == 'hp' and t == 0: base = k(tip, 0.45)                                              # 할로포인트: 끝이 파임
                if tip_t == 'sp' and t < 2: base = (150, 146, 140)                                            # 반피갑: 납 끝
                if tip_t == 'sp' and t >= 2: base = (172, 80, 52)
            else:
                base = brass
                if kind.startswith('rifle') and t in (tip_h, tip_h + 1): base = k(brass, 0.9)              # 탄피 목
            f = P[c]
            if grade == 'crude' and (c * 5 + y * 3 + idx * 7) % 13 == 0: f *= 0.82
            put(im, x0 + 1 + c, y, k(base, f))
        put(im, x0 + inset, y, OUT); put(im, x0 + w + 1 - inset, y, OUT)
        if kind == 'shell' and y == top:
            for c in range(w): put(im, x0 + 1 + c, y, k(hull, 1.25))
    if kind == 'shell':
        for c in range(w + 2): put(im, x0 + c, top - 1, OUT)
    else:
        put(im, x0 + w // 2 + 1 - (0 if w % 2 else 1), top - 1, OUT); put(im, x0 + w // 2 + 1, top - 1, OUT)
    if grade == 'crude' and kind != 'shell':
        put(im, x0 + 2, top + tip_h + 2 + idx % 3, k(brass, 0.55))

def banner(im, y0, h, txt, col, tcol, slope=1):
    w = text_w(txt) + 7
    for y in range(y0, y0 + h):
        end = w + (y0 + h - 1 - y) * slope                                                                   # 오른쪽 끝: 위가 길고 아래로 짧아지는 비스듬
        for x in range(0, min(32, end + 1)):
            f = 1.12 if y == y0 else 0.78 if y == y0 + h - 1 else 1.0
            if x > end - 3: f *= 0.8                                                                         # 끝 쪽 그늘
            put(im, x, y, k(col, f))
    text(im, txt, 2, y0 + (h - 5) // 2, tcol)

def icon(cal, grade):
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); kind = KIND[cal]
    if kind == 'shell':
        for i, x in enumerate((3, 18)): cartridge(im, x, 10, 2 + i, 0, kind, grade, i, cal)
    elif kind.startswith('rifle'):
        top = {'rifle': 2, 'rifle762': 3, 'rifle308': 1}[kind]; th = {'rifle': 7, 'rifle762': 7, 'rifle308': 8}[kind]
        for i, x in enumerate((1, 9, 17, 25)): cartridge(im, x, 5, top + (i % 2 == 1), th, kind, grade, i, cal)
    else:
        w = 8 if kind == 'pistol45' else 7
        for i, x in enumerate((1, 11, 21)): cartridge(im, x, w, 7, 6, kind, grade, i, cal)
    banner(im, 15, 8, TEXT[cal], BAND[cal], BAND_TXT.get(cal, (250, 250, 246)))
    banner(im, 24, 7, real_code(cal, grade), TAG[grade], (16, 14, 14))
    return im

def tag_overlay(cal, grade):
    """TaCZ 탄 칸 그림 위에 겹칠 등급 표만 (32×32 투명, 12/7 · 11차) — TaCZ 그림은 복사 · 수정하지 않고 게임 안에서 두 겹으로 그림"""
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    banner(im, 24, 7, real_code(cal, grade), TAG[grade], (16, 14, 14))
    return im

def write_assets():
    os.makedirs(f'{ROOT}/textures/item/ammo', exist_ok=True); os.makedirs(f'{ROOT}/textures/item/ammo_tag', exist_ok=True); os.makedirs(f'{ROOT}/models/item/ammo', exist_ok=True)
    for c in CALS:
        for g in GRADES:
            icon(c, g).save(f'{ROOT}/textures/item/ammo/{g}_{c}.png')                                       # 잠식이 다 그린 그림 (예비 · AMMO T 덮어쓰기 자리)
            tag_overlay(c, g).save(f'{ROOT}/textures/item/ammo_tag/{g}_{c}.png')
            # 기본 = TaCZ 탄 칸 그림(tacz:ammo/slot/<구경>, 아틀라스에 올림) + 잠식 등급 표 두 겹
            json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'tacz:ammo/slot/{c}', 'layer1': f'encroach:item/ammo_tag/{g}_{c}'}},
                      open(f'{ROOT}/models/item/ammo/{g}_{c}.json', 'w'), indent=2)

def sheet(out, ref=None):
    import glob
    from PIL import ImageDraw, ImageFont
    fr = glob.glob('/usr/share/fonts/**/*CJK*Regular*', recursive=True)[0]; f = ImageFont.truetype(fr, 18); ft = ImageFont.truetype(fr, 22)
    GN = ['조잡한 탄', '일반탄', 'FMJ 탄', '철갑탄 (AP)']
    S = Image.new('RGB', (150 + 4 * 150 + 230, 80 + 6 * 140), (34, 36, 40)); d = ImageDraw.Draw(S)
    d.text((16, 16), '잠식 탄 그림 (ZeroContact 결로 새로 그림 · 32×32 · ZeroContact 없이도 사용)', font=ft, fill=(240, 240, 240))
    for j in range(4): d.text((150 + j * 150 + 10, 52), GN[j], font=f, fill=(220, 220, 220))
    d.text((150 + 4 * 150 + 10, 52), '실제 크기 (칸 안)', font=f, fill=(220, 220, 220))
    for i, c in enumerate(CALS):
        d.text((16, 80 + i * 140 + 50), c, font=f, fill=(255, 210, 120))
        for j, g in enumerate(GRADES):
            x, y = 150 + j * 150, 80 + i * 140
            d.rectangle((x, y, x + 132, y + 132), fill=(139, 139, 139))
            ic = icon(c, g).resize((128, 128), Image.NEAREST); S.paste(ic, (x + 2, y + 2), ic)
            sx, sy = 150 + 4 * 150 + 10 + j * 52, 80 + i * 140 + 40
            d.rectangle((sx, sy, sx + 47, sy + 47), fill=(139, 139, 139)); d.rectangle((sx, sy, sx + 47, sy + 1), fill=(55, 55, 55)); d.rectangle((sx, sy, sx + 1, sy + 47), fill=(55, 55, 55))
            sm = icon(c, g).resize((32, 32), Image.NEAREST); S.paste(sm, (sx + 8, sy + 8), sm)
    S.save(out)

if __name__ == '__main__':
    if len(sys.argv) > 1: sheet(sys.argv[1])
    else: write_assets(); print('ok')

"""근접무기 12종 — 2단계 연구 시트 (근접무기 프롬프트 형식: 부위 · 쥐는 점 · 게임 크기 · 잠식 차이 · 수치 · 동작안 · 격자 · 얻는 법).
1단위 ≈ 2.7cm (각목 30단위 = 81cm). 피해는 감염 인간(체력 26 · 방어 2 · 머리 9.1 · 흉부 18.2) 기준 계산. 글자 · 상표 없음.
python3 m12_study.py → 근접무기12종_연구_1~3.png"""
import math
import numpy as np
from PIL import Image, ImageDraw
import m12_draw as M
from m12_draw import View, SS, font, line, poly, arc

U = 2.7


def after(dmg): return dmg * (1 - max(0.4, 2 - dmg / 2) / 25)


def hits(dmg):
    a = after(dmg); return a, math.ceil(9.1 / a - 1e-9), math.ceil(18.2 / a - 1e-9)


# (id, 이름, 분류, 쥐는 점 cm[], 부위 이름 [(x, y, 글)], 수치 dict, 동작안, 격자, 얻는 곳)
W12 = [
    ('boxing_gloves', '권투 글러브', '둔기 · 양손 주먹 (한 쌍)', [22], [(5, 6, '손목 띠(찍찍이)'), (17, 8.6, '엄지 덮개'), (30, -8, '주먹 면 (폼)')],
     dict(D=3.0, cd=7, rng='원뿔 2.5칸 60°', kb=0.7, R=1.6, Rcd=18, Rkb=1.2, mv=0, dur=500, note='맞으면 1초 느려짐(오른쪽)'),
     '왼쪽: 잽 · 스트레이트 (왼손 · 오른손 번갈아) / 오른쪽: 몸을 틀어 오른 훅', '2×2', '창고 · 집 · 아파트'),
    ('box_cutter', '커터칼', '칼 · 한 손 · 아주 짧음', [6], [(4, 1.6, '고무 홈 손잡이'), (11, 2.2, '밀대'), (20, -1.4, '끊는 칼날 18mm')],
     dict(D=4.65, cd=8, rng='원뿔 2.5칸 70°', kb=0.1, R=1.4, Rcd=18, Rkb=0.2, mv=0, dur=80, note='꺼낼 때 딸깍딸깍 날 밀어냄'),
     '왼쪽: 짧게 그어 베기 (좌우) / 오른쪽: 손을 뒤집어 찌르기', '1×1', '사무실 · 창고 · 집'),
    ('claw_hammer', '장도리', '둔기 · 한 손', [6], [(5, 2.2, '고무 손잡이'), (31, 10.8, '못뽑이(갈라짐)'), (31, -7.0, '때리는 면')],
     dict(D=5.0, cd=13, rng='원뿔 3칸 80°', kb=0.35, R=1.5, Rcd=28, Rkb=0.4, mv=0, dur=300, note='오른쪽 = 못뽑이로 찍기'),
     '왼쪽: 짧게 내려치기 (좌우) / 오른쪽: 크게 들어 못뽑이로 찍고 비틀어 뽑기', '1×2', '창고 · 집 · 관공서'),
    ('sickle', '왜낫', '칼 · 한 손 · 안쪽 날', [7], [(6, 1.8, '나무 자루'), (14, -2.2, '쇠테'), (30, 9, '얇은 안쪽 날')],
     dict(D=4.8, cd=11, rng='원뿔 3칸 120°', kb=0.1, R=1.5, Rcd=26, Rkb=-0.3, mv=0, dur=150, note='오른쪽 = 걸어 당김 (조금 끌려옴)'),
     '왼쪽: 낮게 옆으로 휘둘러 베기 / 오른쪽: 목 · 다리를 걸어 당겨 베기', '1×2', '창고 · 집'),
    ('cleaver', '중식도', '칼 · 한 손 · 넓은 날', [5.5], [(5, 1.9, '둥근 나무 자루'), (26, 6.0, '칼등'), (24, -2.4, '날 (연마 띠)')],
     dict(D=5.3, cd=13, rng='원뿔 3칸 90°', kb=0.2, R=1.6, Rcd=30, Rkb=0.3, mv=0, dur=220, note='넓은 면이 빛을 받음'),
     '왼쪽: 사선으로 내려 자르기 (좌우) / 오른쪽: 머리 위에서 내려찍기', '1×2', '집 · 아파트 · 냉장고 옆'),
    ('sashimi', '사시미', '칼 · 한 손 · 긴 외날', [7], [(6, 1.8, '팔각 나무 자루'), (13.5, -2.0, '물소뿔 쇠테'), (30, 4.0, '외날 · 연마 면')],
     dict(D=4.7, cd=10, rng='원뿔 3.2칸 70°', kb=0.1, R=1.6, Rcd=24, Rkb=0.2, mv=0, dur=120, note='오른쪽 = 광선 3.5칸 찌르기'),
     '왼쪽: 길게 당겨 베기 (좌우) / 오른쪽: 깊게 찌르기', '1×2', '집 · 아파트'),
    ('pipe_wrench', '파이프렌치', '둔기 · 한 손 · 무거움', [8], [(10, 2.6, 'I 형 자루 (주철)'), (37, 1.6, '조절 너트'), (43, 10.2, '톱니 턱')],
     dict(D=5.6, cd=17, rng='원뿔 3.2칸 90°', kb=0.45, R=1.5, Rcd=34, Rkb=0.6, mv=-4, dur=400, note=''),
     '왼쪽: 사선 내려치기 (좌우) / 오른쪽: 크게 들어 턱 쪽으로 내려찍기', '1×2', '창고 · 관공서'),
    ('machete', '마체테', '칼 · 한 손 · 긴 날', [7], [(7, 2.4, '리벳 고무 손잡이'), (36, 3.4, '검은 칠 날'), (52, -3.8, '갈아낸 날')],
     dict(D=5.6, cd=14, rng='원뿔 3.6칸 120°', kb=0.2, R=1.5, Rcd=30, Rkb=0.3, mv=-2, dur=250, note='넓게 휩씀'),
     '왼쪽: 사선 베기 좌우 번갈아 / 오른쪽: 크게 젖혀 대각선 내려베기', '1×3', '창고 · ACR 보급'),
    ('frying_pan', '프라이팬', '둔기 · 한 손 · 요리 도구', [6], [(8, 4.0, '자루 (구멍)'), (20, -0.9, '리벳'), (34, 9.6, '코팅 팬 28cm')],
     dict(D=4.9, cd=15, rng='원뿔 3.2칸 100°', kb=0.6, R=1.5, Rcd=30, Rkb=0.8, mv=-2, dur=300, note='맞으면 "쾅" · 요리에도 씀'),
     '왼쪽: 옆으로 후려치기 (바닥 면) / 오른쪽: 머리 위에서 바닥 면으로 내리치기', '2×3', '집 · 아파트 (지금 팬 대신)'),
    ('sledgehammer', '오함마', '둔기 · 두 손 · 가장 무거움', [4, 30], [(10, 3.0, '고무 손잡이'), (55, 2.4, '나무 자루 90cm'), (89, 9.6, '3.6kg 머리')],
     dict(D=7.0, cd=30, rng='원뿔 3.6칸 100°', kb=0.8, R=1.6, Rcd=46, Rkb=1.0, mv=-12, dur=500, note='오른쪽 머리 한 방'),
     '왼쪽: 두 손으로 옆으로 크게 휘두르기 / 오른쪽: 머리 위로 들어 내려찍기 (박힘 → 뽑기)', '2×5', '창고 · 관공서'),
    ('pitchfork', '쇠스랑', '찌르기 · 두 손 · 긴 자루', [30, 75], [(40, 2.4, '나무 자루 120cm'), (122, 3.0, '쇠 소켓'), (145, 9.0, '갈퀴 4개')],
     dict(D=5.4, cd=18, rng='광선 4.5칸 · 관통 1', kb=0.4, R=1.5, Rcd=32, Rkb=1.0, mv=-8, dur=220, note='멀리서 찔러 밀어냄'),
     '왼쪽: 두 손으로 찌르기 / 오른쪽: 힘껏 찔러 밀어내기', '2×6', '창고 · 집'),
    ('wood_spear', '나무 창', '찌르기 · 두 손 · 던짐 · 제작', [55, 77], [(30, 2.6, '곧은 나무'), (77, 2.8, '끈 손잡이'), (168, 2.6, '깎아 그을린 끝')],
     dict(D=4.8, cd=15, rng='광선 4.5칸', kb=0.3, R=None, Rcd=None, Rkb=None, mv=-5, dur=60, note='던지기: 오른쪽 누르고 있다 놓기 → 피해 9, 박히면 주워 옴'),
     '왼쪽: 찌르기 / 오른쪽: 누르고 있으면 어깨 위로 들어 겨눔 → 놓으면 던짐', '1×6', '제작 (막대기 · 실 · 부싯돌)'),
]

GROUPS = [('칼류 · 날', ['box_cutter', 'sashimi', 'cleaver', 'machete']), ('둔기', ['claw_hammer', 'pipe_wrench', 'frying_pan', 'sledgehammer']),
          ('글러브 · 농기구 · 창', ['boxing_gloves', 'sickle', 'pitchfork', 'wood_spear'])]
BY = {w[0]: w for w in W12}
FT, FL, F, FS, FB = font(30, True), font(22, True), font(17), font(15), font(17, True)


def condition_row(d, img, y0):
    """잠식 차이 (가) (나) (다) — 마체테로 보기"""
    d.text((40 * SS, y0 * SS), '잠식 차이 — 고를 것 (마체테로 보기)', font=FL, fill=(30, 30, 30))
    rng = np.random.default_rng(5)
    for k, (lab, desc) in enumerate((('(가) 새것', '깨끗한 쇠 · 칠 · 손잡이'), ('(나) 생존자 사용감', '녹 · 긁힘 · 날 이 빠짐 · 손잡이 테이프'), ('(다) 감염 혈흔', '(나) + 날 · 손잡이에 마른 피'))):
        ox = 50 + k * 620; v = View(ox, y0 + 120, 9.0)
        M.machete(v)
        if k >= 1:
            for _ in range(26):
                x = rng.uniform(20, 58); y = rng.uniform(-1.8, 2.2); r = rng.uniform(0.25, 0.8)
                poly(v, arc(x, y, r * 1.4, r, 0, 360, 14), (132, 84, 46) if rng.random() < 0.7 else (150, 100, 56))
            for _ in range(10):
                x = rng.uniform(16, 56); line(v, [(x, rng.uniform(-1.5, 2)), (x + rng.uniform(1, 4), rng.uniform(-1.5, 2))], (200, 204, 210), 0.4)
            for x in np.arange(1.0, 13.0, 0.9): line(v, [(x, -1.9), (x + 0.6, 1.9)], (150, 140, 110), 1.6)        # 테이프
            for x in (30, 41, 47): poly(v, [(x, -2.3), (x + 0.5, -1.5), (x + 1.0, -2.4)], (236, 233, 225))              # 이 빠짐
        if k == 2:
            for _ in range(22):
                x = rng.uniform(24, 60); y = rng.uniform(-2.4, 2.4); r = rng.uniform(0.3, 1.1)
                poly(v, arc(x, y, r * rng.uniform(1, 2.2), r, 0, 360, 16), (92, 14, 14) if rng.random() < 0.6 else (122, 22, 18))
            for _ in range(6):
                x = rng.uniform(30, 55); poly(v, [(x, 2.4), (x + 0.4, 2.4), (x + 0.3, -0.5 - rng.uniform(0, 1.5)), (x + 0.1, -0.5)], (110, 18, 16))
            for _ in range(8): poly(v, arc(rng.uniform(2, 12), rng.uniform(-1.4, 1.4), 0.6, 0.4, 0, 360, 10), (80, 14, 14))
        d.text(((ox + 10) * SS, (y0 + 165) * SS), lab, font=FB, fill=(30, 30, 30))
        d.text(((ox + 10) * SS, (y0 + 190) * SS), desc, font=FS, fill=(80, 80, 80))


def card(d, wid, cx, cy, CW=1840, CH=560):
    w = BY[wid]; _, nm, kind, grips, parts, S, mot, grid, loot = w
    d.rounded_rectangle([cx * SS, cy * SS, (cx + CW) * SS, (cy + CH) * SS], radius=10 * SS, fill=(246, 244, 238), outline=(200, 196, 186), width=SS)
    L = M.LENX[wid]; y0b, y1b = M.BOXY[wid]
    AW, AH = 1080, 260
    k = min(AW / L, AH / (y1b - y0b), 24.0)
    oy = cy + 70 + (AH - (y1b - y0b) * k) / 2 + y1b * k; v = View(cx + 40, oy, k)
    M.DRAW[wid](v)
    for gx in grips:                                                                     # 쥐는 점
        px, py = v.p(gx, 0)
        r = 9 * SS; d.ellipse([px - r, py - r, px + r, py + r], outline=(200, 30, 30), width=2 * SS)
        d.line([px - 14 * SS, py, px + 14 * SS, py], fill=(200, 30, 30), width=SS); d.line([px, py - 14 * SS, px, py + 14 * SS], fill=(200, 30, 30), width=SS)
    for x, y, t in parts:                                                                # 부위 이름
        px, py = v.p(x, y)
        d.text((px, py - 22 * SS), t, font=FS, fill=(30, 60, 120))
    d.text(((cx + 16) * SS, (cy + 10) * SS), f'{nm}  ·  {kind}', font=FL, fill=(25, 25, 25))
    d.text(((cx + 16) * SS, (cy + 40) * SS), f'id encroach_gun:{wid}   실물 {L - 1 if L < 60 else L}cm 안팎 → 게임 약 {L / U:.0f}단위 (각목 30)   ⊕ = 쥐는 점(회전 피벗)', font=FS, fill=(120, 30, 30))
    # 10cm 자
    bx, by = cx + 40, cy + 350
    d.line([(bx * SS, by * SS), ((bx + 10 * k) * SS, by * SS)], fill=(150, 30, 30), width=2 * SS); d.text(((bx + 10 * k + 8) * SS, (by - 10) * SS), '10cm', font=FS, fill=(150, 30, 30))
    d.text(((cx + 16) * SS, (cy + 380) * SS), '동작안', font=FB, fill=(30, 30, 30))
    d.text(((cx + 90) * SS, (cy + 380) * SS), mot, font=F, fill=(50, 50, 50))
    d.text(((cx + 16) * SS, (cy + 410) * SS), '격자 · 얻는 곳', font=FB, fill=(30, 30, 30))
    d.text(((cx + 150) * SS, (cy + 410) * SS), f'{grid}   ·   {loot}', font=F, fill=(50, 50, 50))
    if S['note']:
        d.text(((cx + 16) * SS, (cy + 440) * SS), '특징', font=FB, fill=(30, 30, 30)); d.text(((cx + 70) * SS, (cy + 440) * SS), S['note'], font=F, fill=(50, 50, 50))
    # 수치 (오른쪽)
    tx = cx + 1180; ty = cy + 80
    d.rounded_rectangle([(tx - 14) * SS, (ty - 12) * SS, (cx + CW - 16) * SS, (cy + CH - 16) * SS], radius=8 * SS, fill=(236, 233, 224))
    a, hh, hc = hits(S['D'])
    rows = [('공격력', f"{S['D']:.2f}  (방어 뒤 {a:.2f})"), ('감염 인간', f'머리 {hh}방 · 흉부 {hc}방'),
            ('왼쪽 공격', f"×1.0 · 쿨 {S['cd']}틱 · {S['rng']} · 밀침 {S['kb']}")]
    if S['R']:
        ar, rh, rc = hits(S['D'] * S['R'])
        rows += [('오른쪽 공격', f"×{S['R']} · 쿨 {S['Rcd']}틱 · 밀침 {S['Rkb']}"), ('오른쪽 피해', f'{ar:.2f} → 머리 {rh}방 · 흉부 {rc}방')]
    else:
        rows += [('오른쪽', '던지기 (누르고 0.5초 → 놓기)'), ('던짐 피해', '9.0 → 머리 1방 · 흉부 3방')]
    rows += [('이동 속도', f"{S['mv']:+d}%"), ('내구도', str(S['dur']))]
    for i, (a_, b_) in enumerate(rows):
        d.text((tx * SS, (ty + i * 50) * SS), a_, font=FB, fill=(30, 30, 30)); d.text(((tx + 130) * SS, (ty + i * 50) * SS), b_, font=F, fill=(50, 50, 50))


for gi, (gname, ids) in enumerate(GROUPS):
    extra = 230 if gi == 0 else 0
    W, H = 1900, 120 + extra + 4 * 580 + 20
    img = Image.new('RGB', (W * SS, H * SS), (236, 233, 225)); d = M.use(img)
    d.text((40 * SS, 16 * SS), f'근접무기 12종 연구 ({gi + 1}/3) — {gname}', font=FT, fill=(25, 25, 25))
    d.text((40 * SS, 60 * SS), '근접무기 프롬프트 형식: 부위 · 쥐는 점 · 게임 크기(1단위 ≈ 2.7cm) · 잠식 차이 · 수치(감염 인간 머리 2방 · 몸통 4~5방 기준) · 동작안 · 격자 · 얻는 곳. 수치는 제안값',
           font=FS, fill=(120, 30, 30))
    if gi == 0: condition_row(d, img, 92)
    for i, wid in enumerate(ids): card(d, wid, 30, 110 + extra + i * 580)
    out = img.resize((W, H), Image.LANCZOS); p = f'/mnt/user-data/outputs/근접무기12종_연구_{gi + 1}.png'; out.save(p); print(p, out.size)

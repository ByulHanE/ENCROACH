"""의료품 6종 3면도 (요구 #304 ③) — 잠식 모델(med6.py)을 그대로 정사영으로 그림 + 치수(cm) + 부위 이름 + 사용 중 모습."""
import sys, glob, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageEnhance
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_top, V_front, V_persp

S = 1 / 2.2
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 17); FL = ImageFont.truetype(FB, 22); FT = ImageFont.truetype(FB, 34); FS = ImageFont.truetype(FP[0], 18)
BG = (232, 228, 216); RED = (165, 25, 25)
D = '/tmp/med6'
INFO = json.load(open(f'{D}/info.json'))

def g(X, Y, Z=0.0): return np.array([Z * S, Y * S, -X * S])

# 사용 중 모습 자세 (geo 단위 pos, 도 rot)
U = 1 / 2.2
SEGR = float(__import__('os').environ.get('SEGR', '15'))
POSE = {
    'aseptic_bandage': ({'pack_top': {'pos': [0, 1.0 * U, -1.6 * U], 'rot': [0, 0, 35]}, 'roll': {'pos': [0, 3.4 * U, 0]}, 'tail': {'scale': [7, 1, 1]}},
                        '포장 끝을 찢고 롤을 꺼내 풀기'),
    'army_bandage': ({'pack_top': {'pos': [0, 1.5 * U, -3.0 * U], 'rot': [0, 0, 30]}, 'roll': {'pos': [0, 9.0 * U, 0]}, 'tail': {'scale': [6, 1, 1]}},
                     '포장을 찢고 붕대(패드 · 압박 고리)를 꺼냄'),
    'tourniquet': ({'windlass': {'rot': [0, 60, 0]}, 'tab': {'pos': [0, -0.5 * U, -6.0 * U]}}, '띠를 당기고 돌림 막대를 돌리는 중'),
    'hemostatic': ({'cap': {'pos': [0, 0, -4.0 * U]}, 'plunger': {'pos': [0, 0, -3.0 * U]}}, '캡을 빼고 밀대를 1칸 밀어 과립 주입'),
    'splint': ({'side_l': {'rot': [0, 0, 100]}, 'side_r': {'rot': [0, 0, -100]}}, '날개를 펼친 모습 (폭 15cm)'),
    'alu_splint': ({('seg%d' % k): {'rot': [SEGR, 0, 0]} for k in range(1, 7)}, '바깥 끝을 풀어 펴는 중'),
}
LABELS = {
    'aseptic_bandage': [((3.2, 2.68, 0), '종이 · 비닐 포장 (가운데 불룩)'), ((0.25, 2.2, 0), '톱니 접착 끝'), ((6.3, 2.0, 0), '찢는 홈'), ((1.8, 1.35, 1.1), '파란 띠 (글자 없음)')],
    'army_bandage': [((5.0, 8.3, 0), '네 변 접착 테두리'), ((9.6, 6.5, 1.0), '찢는 점선'), ((4.8, 4.2, 1.3), '빈 표시 칸 (글자 없음)'), ((11.6, 7.3, 0), '찢는 홈')],
    'tourniquet': [((8.6, 2.9, 0), '돌림 막대'), ((14.6, 3.6, 0), '삼각 걸쇠'), ((0.6, 1.5, 0), '버클'), ((18.5, -1.6, 0), '빨간 당김 탭'), ((9.0, 1.45, 0), '검은 나일론 띠 고리')],
    'hemostatic': [((5.5, 1.25, 0), '투명 몸통 · 지혈 과립'), ((9.2, 1.25, 0), '눈금 3칸 = 3회'), ((14.2, 0.8, 0), '빨간 캡'), ((0.2, 2.5, 0), '손가락 걸이'), ((-5.3, 1.5, 0), '엄지 판 · 밀대')],
    'splint': [((15, 4.6, 3.3), '접이 날개 (골판지)'), ((6.5, 5.0, 2.5), '찍찍이 띠'), ((12.0, 2.0, 3.0), '바람 구멍'), ((27.0, 0.78, 0), '안쪽 스펀지')],
    'alu_splint': [((0, 5.5, 0), '주황 스펀지 겉면'), ((0, 2.8, 2.2), '고정 고무줄'), ((1.6, 2.8, 3.75), '은색 알루미늄 층'), ((-1.6, 1.6, 3.75), '나선 2.6바퀴')],
}
TITLE = {'aseptic_bandage': '무균 붕대 — 가벼운 출혈 · 1회', 'army_bandage': '군용 붕대 — 가벼운 출혈 · 2회', 'tourniquet': '회전식 지혈대 — 과다 출혈 · 팔다리 · 1회',
         'hemostatic': '지혈 과립 주입기 — 과다 출혈 · 어디나 · 3회', 'splint': '고정 부목 — 골절 · 1회', 'alu_splint': '알루미늄 부목 (작은 두루마리) — 골절 · 3회'}


def sheet(i):
    G, T = f'{D}/{i}_geo.json', f'{D}/{i}_tex.png'
    W, H = 1500, 1000
    img = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(img)
    for x in range(0, W, 20): d.line([(x, 0), (x, H)], fill=(214, 210, 196))
    for y in range(0, H, 20): d.line([(0, y), (W, y)], fill=(214, 210, 196))
    inf = INFO[i]
    d.text((30, 16), '잠식 의료품 3면도 — ' + TITLE[i], font=FT, fill=(25, 25, 25))
    d.text((30, 62), f"{inf['note']} · 실물 {inf['size']} · 1단위 = 2.2cm · 큐브 {inf['cubes']} · 텍스처 {inf['tex']} · 글자 · 상표 없음", font=FS, fill=(60, 60, 60))
    # 공통 축척: 정면 기준
    pts = []
    from render import tris
    Q, _ = tris(G, T)
    allp = np.concatenate([q[0] for q in Q]); ext = allp.max(0) - allp.min(0)
    sc = min(560 / max(ext[2], ext[1] * 1.6, 1e-3), 330 / max(ext[1], ext[0], 1e-3)) * 0.9
    def view(V, x0, y0, w, h, title, pose=None, scl=sc):
        d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
        im, s, c = render(G, T, V, W=w, H=h, scale=scl, bg=BG + (0,), pose=pose)
        rgb = ImageEnhance.Brightness(im.convert('RGB')).enhance(1.3); al = im.split()[3]
        img.paste(rgb, (x0, y0 + 34), al)
        a = np.array(al) > 0
        if a.any():
            ys, xs = np.where(a); bx0, bx1, by0, by1 = xs.min(), xs.max(), ys.min(), ys.max()
            wcm = (bx1 - bx0 + 1) / s * 2.2; hcm = (by1 - by0 + 1) / s * 2.2
            yy = y0 + 34 + by1 + 16
            d.line([(x0 + bx0, yy), (x0 + bx1, yy)], fill=RED, width=2)
            for xx in (x0 + bx0, x0 + bx1): d.line([(xx, yy - 7), (xx, yy + 7)], fill=RED, width=2)
            t = f'{wcm:.1f} cm'; tw = d.textlength(t, font=F); d.text((x0 + (bx0 + bx1) / 2 - tw / 2, yy + 4), t, font=F, fill=RED)
            xx = x0 + bx1 + 14
            d.line([(xx, y0 + 34 + by0), (xx, y0 + 34 + by1)], fill=RED, width=2)
            for yv in (y0 + 34 + by0, y0 + 34 + by1): d.line([(xx - 7, yv), (xx + 7, yv)], fill=RED, width=2)
            d.text((xx + 6, y0 + 34 + (by0 + by1) / 2 - 10), f'{hcm:.1f}', font=F, fill=RED)
        def P(p):
            q = (np.asarray(p, float) @ V.T - c) * s
            return (x0 + w / 2 + q[0], y0 + 34 + h / 2 - q[1])
        return P
    Pf = view(V_right(), 30, 100, 700, 420, '① 정면')
    view(V_front(), 760, 100, 330, 420, '② 옆 (끝에서)')
    view(V_persp(35, 25), 1110, 100, 370, 420, '③ 비스듬히')
    view(V_top(), 30, 570, 700, 380, '④ 위')
    pose, ptxt = POSE[i]
    view(V_persp(35, 25), 760, 570, 720, 380, '⑤ 사용 중: ' + ptxt, pose=pose, scl=sc * 0.8)
    # 부위 이름 (정면)
    for k, (pc, txt) in enumerate(LABELS[i]):
        X, Y = Pf(g(*pc))
        tx = 40 + (k % 2) * 360; ty = 140 + (k // 2) * 34 if k < 2 else 470 + ((k - 2) // 2) * 34
        tx = 40 + k * 170 if False else tx
        tw = d.textlength(txt, font=F)
        L, Tt, R, B = tx - 5, ty - 3, tx + tw + 5, ty + 23
        ax, ay = ((L + R) / 2, B) if Y > B else ((L + R) / 2, Tt)
        d.line([(X, Y), (ax, ay)], fill=(40, 40, 40), width=2); d.ellipse([X - 4, Y - 4, X + 4, Y + 4], fill=(200, 40, 30))
        d.rectangle([L, Tt, R, B], fill=(250, 248, 240), outline=(60, 60, 60)); d.text((tx, ty), txt, font=F, fill=(30, 30, 30))
    return img


if __name__ == '__main__':
    import os
    out = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/의료품6종'
    os.makedirs(out, exist_ok=True)
    names = {'aseptic_bandage': '무균붕대', 'army_bandage': '군용붕대', 'tourniquet': '회전식지혈대', 'hemostatic': '지혈과립주입기', 'splint': '고정부목', 'alu_splint': '알루미늄부목'}
    ims = []
    for i in INFO:
        im = sheet(i); im.save(f'{out}/{names[i]}_3면도.png'); ims.append(im); print(i)
    W = Image.new('RGB', (1500 * 2, 1000 * 3), BG)
    for k, im in enumerate(ims): W.paste(im, ((k % 2) * 1500, (k // 2) * 1000))
    W.resize((1500, 1500)).save(f'{out}/의료품6종_3면도_전체.png')

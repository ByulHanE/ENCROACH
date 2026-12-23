"""녹슨 바퀴 검문소 소품 — 견인차 (12/12 콘셉트). 붐대 + 갈고리가 달린 작은 견인 트럭, 공회전 연기는 뒤 배기관에서.
geolib 로 바로 Bedrock geo 를 만들고 렌더해서 3면도를 그림 (나중에 그대로 소품 모델로 씀).
단위: px (16 = 한 칸). X = 뒤(0) → 앞, Y = 위, Z = 왼쪽 +. 크기 약 5 × 2.4 × 2.9 칸.
가상 디자인: 실제 차 회사 · 견인 회사 로고 없음. 문짝의 바퀴 그림은 녹슨 바퀴가 손으로 뿌린 표시(지어낸 모양)."""
import sys, math, os, pickle
import numpy as np
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from geolib import Model
from PIL import Image, ImageDraw
from paint_pk9v2 import vnoise, fbm, mix, C

def build(lod=False):
    m = Model('geometry.tow_truck', S=1.0, Z0=0.0, Y0=0.0, YB=0.0, lod=lod)
    g = m.g
    m.bone('root', None, (0, 0, 0))
    for b in ('body', 'cab', 'bed', 'wheels', 'boom', 'hook'):
        m.bone(b, 'root', (0, 0, 0))
    # ---------------- 바퀴 (앞 1축 · 뒤 1축, 뒤는 겹바퀴)
    for xc in (17.0, 63.0):
        for z0, z1 in ((14.5, 19.5), (-19.5, -14.5)):
            m.ltube('wheels', xc, 9.0, z0, z1, 9.0, 16, 'tire', 'tire')
            m.ltube('wheels', xc, 9.0, z0 - 0.3 if z0 > 0 else z0, z1 + 0.3 if z0 < 0 else z1, 4.4, 12, 'hub', 'hub')
    # ---------------- 차대 · 범퍼
    m.rbox('body', 'x', 2.0, 78.0, 8.0, 12.5, -12.5, 12.5, 1.0, 'frame', 'frame', n=1)
    m.rbox('body', 'z', 78.5, 82.5, 8.5, 14.0, -17.5, 17.5, 1.0, 'steel', 'bumper', n=2)
    m.rbox('body', 'z', 0.0, 3.0, 9.0, 13.0, -16.0, 16.0, 0.8, 'steel', 'bumper', n=1)
    # ---------------- 엔진 덮개 (보닛) · 앞 흙받이 · 그릴 · 전조등
    m.rbox('cab', 'x', 64.0, 80.0, 12.5, 27.0, -15.0, 15.0, 2.2, 'paint', 'hood', n=2)
    m.rbox('cab', 'z', 56.0, 72.0, 12.0, 20.0, 15.0, 19.8, 2.0, 'paint', 'fender', n=2)
    m.rbox('cab', 'z', 56.0, 72.0, 12.0, 20.0, -19.8, -15.0, 2.0, 'paint', 'fender', n=2)
    m.box('cab', 79.6, 80.4, 14.0, 25.0, -11.0, 11.0, 'grille', 'grille')
    for z in (-12.0, 12.0):
        m.ltube('cab', 80.0, 22.0, z - 2.2, z + 2.2, 1.0, 8, 'paint', 'lamp_pod') if False else None
        m.tube('cab', 79.0, 81.2, 22.0, z, 2.0, 12, 'lamp', 'headlight')
    # ---------------- 운전석 (창문은 텍스처) · 지붕 경광등 · 거울
    m.rbox('cab', 'x', 46.0, 65.0, 12.5, 40.0, -15.5, 15.5, 2.0, 'paint', 'cab', n=2)
    m.rbox('cab', 'x', 47.0, 64.0, 39.5, 41.0, -14.0, 14.0, 1.0, 'paint', 'roof', n=1)
    m.rbox('cab', 'x', 54.0, 58.0, 41.0, 43.0, -6.0, 6.0, 0.6, 'steel', 'beacon_base', n=1)
    m.tube('cab', 54.5, 57.5, 44.0, -3.0, 1.5, 8, 'beacon', 'beacon') if False else m.vtube('cab', 56.0, 43.0, 45.5, -3.5, 1.6, 12, 'beacon', 'beacon')
    m.vtube('cab', 56.0, 43.0, 45.5, 3.5, 1.6, 12, 'beacon', 'beacon')
    for z, s in ((16.5, 1), (-16.5, -1)):
        m.box('cab', 61.0, 61.8, 28.0, 34.0, z, z + 2.4 * s, 'steel', 'mirror')
    # ---------------- 배기관 (운전석 뒤, 공회전 연기 나오는 곳)
    m.vtube('cab', 44.0, 14.0, 47.0, -13.0, 1.3, 12, 'exhaust', 'exhaust')
    m.vtube('cab', 44.0, 47.0, 48.0, -13.0, 1.6, 12, 'exhaust', 'exhaust_tip')
    # ---------------- 짐칸 (평판 · 옆 난간 · 공구통 · 예비 타이어)
    m.rbox('bed', 'x', 4.0, 45.0, 12.5, 15.5, -16.0, 16.0, 0.6, 'deck', 'deck', n=1)
    for z in (-15.5, 15.5):
        m.box('bed', 4.0, 45.0, 15.5, 19.0, z - 0.6, z + 0.6, 'steel', 'rail')
        for x in (6.0, 18.0, 30.0, 43.0): m.box('bed', x - 0.6, x + 0.6, 15.5, 21.0, z - 0.6, z + 0.6, 'steel', 'post')
        m.box('bed', 4.0, 45.0, 20.4, 21.4, z - 0.6, z + 0.6, 'steel', 'rail')
    m.rbox('bed', 'x', 34.0, 44.0, 15.5, 22.0, -15.0, -6.0, 0.6, 'toolbox', 'toolbox', n=1)
    m.ltube('bed', 38.0, 21.0, 2.0, 6.0, 6.0, 16, 'tire', 'spare') if False else m.vtube('bed', 38.0, 15.5, 19.0, 8.0, 6.0, 16, 'tire', 'spare')
    m.vtube('bed', 38.0, 15.4, 19.1, 8.0, 2.6, 12, 'hub', 'spare_hub')
    # ---------------- 붐대 (뒤로 비스듬히 솟음) · 도르래 · 쇠줄 · 갈고리
    m.rbox('boom', 'x', 8.0, 20.0, 15.5, 21.0, -5.0, 5.0, 1.0, 'steel', 'boom_base', n=1)
    p0, p1 = (16.0, 20.0), (-3.0, 40.0)
    gp = g(p0[0], p0[1], 0); gq = g(p1[0], p1[1], 0); d = gq - gp; L = math.hypot(p1[0] - p0[0], p1[1] - p0[1])
    m.bone('boom_arm', 'boom', gp, [math.degrees(math.atan2(-d[1], -d[2])), 0, 0])
    m.rbox('boom_arm', 'x', p0[0], p0[0] + L, p0[1] - 2.2, p0[1] + 2.2, -2.2, 2.2, 0.6, 'boom', 'boom', n=1)
    m.rbox('boom_arm', 'x', p0[0] + 4, p0[0] + 13, p0[1] - 1.4, p0[1] + 1.4, -2.8, 2.8, 0.4, 'steel', 'boom_cyl', n=1)
    m.ltube('boom', p1[0], p1[1] - 1.0, -2.8, 2.8, 2.2, 12, 'steel', 'pulley')
    m.box('hook', p1[0] - 0.4 - 2.2, p1[0] + 0.4 - 2.2, 18.0, p1[1] - 1.0, -0.4, 0.4, 'cable', 'cable')
    hx = p1[0] - 2.2
    m.box('hook', hx - 1.2, hx + 1.2, 15.5, 18.5, -1.0, 1.0, 'steel', 'hook_block')
    for k in range(7):
        a0 = math.radians(200 + k * 30); a1 = math.radians(200 + (k + 1) * 30)
        m.rod('hook', f'hook{k}', (hx + 1.8 * math.cos(a0) + 0.2, 13.0 + 1.8 * math.sin(a0)), (hx + 1.8 * math.cos(a1) + 0.2, 13.0 + 1.8 * math.sin(a1)), 0, 0.55, 6, 'hook', 'hook')
    m.box('hook', hx - 0.5, hx + 0.5, 13.0, 15.6, -0.5, 0.5, 'hook', 'hook')
    return m

def paint(maps):
    TH, TW = maps['MAT'].shape
    P = maps['P']; N = maps['N']; MAT = maps['MAT']; PART = maps['PART']; mats = maps['mats']; parts = maps['parts']
    valid = ~np.isnan(P[..., 0]); Pc = np.zeros_like(P); Pc[valid] = P[valid]
    X = -Pc[..., 2]; Y = Pc[..., 1]; Z = Pc[..., 0]; cm = np.stack([X, Y, Z], -1) / 6.0
    img = np.zeros((TH, TW, 3)); al = np.zeros((TH, TW))
    def M(n): return MAT == mats.index(n) if n in mats else np.zeros_like(MAT, bool)
    def PT(*ns):
        m_ = np.zeros_like(MAT, bool)
        for n in ns:
            if n in parts: m_ |= PART == parts.index(n)
        return m_
    n1 = fbm(cm, 1.0); n3 = fbm(cm, 6.0); up = N[..., 1]
    lam = (0.86 + 0.18 * np.clip(up, 0, 1))[..., None]
    base = {'tire': (30, 30, 32), 'hub': (120, 122, 124), 'frame': (40, 40, 42), 'steel': (92, 94, 96), 'paint': (184, 116, 62),
            'grille': (36, 36, 38), 'lamp': (214, 210, 180), 'beacon': (210, 130, 40), 'exhaust': (70, 66, 62), 'deck': (88, 84, 78),
            'toolbox': (66, 72, 60), 'boom': (176, 150, 70), 'cable': (60, 60, 60), 'hook': (60, 62, 64)}
    for name, c in base.items():
        mm = M(name)
        if not mm.any(): continue
        col = C(*c)[None, None] * (0.9 + 0.16 * n3[..., None]) * lam
        if name in ('paint', 'boom', 'steel', 'deck', 'toolbox', 'frame'):           # 녹 · 바랜 칠
            rust = (fbm(cm * 1.3 + 3, 1.0) > 0.6) | ((fbm(cm * 3.0 + 7, 1.0) > 0.72))
            col = np.where(rust[..., None], C(138, 74, 42)[None, None] * (0.8 + 0.35 * n3[..., None]), col)
            col = np.where((Y < 16)[..., None] & mm[..., None], col * 0.82, col)          # 아래쪽 흙 · 기름때
        if name == 'paint':
            win = PT('cab') & (Y > 28.5) & (Y < 38.5) & ((np.abs(Z) > 15.4) & (X > 48.5) & (X < 62.5) | (X > 64.9) & (np.abs(Z) < 13.0))
            col = np.where(win[..., None], C(40, 52, 58)[None, None] * (0.9 + 0.3 * vnoise(cm * 4, 1.0)[..., None]), col)
            crack = win & (np.abs((X - 58) * 0.6 - (Y - 33)) < 0.25) & (Z > 0)                 # 금 간 유리 한 줄
            col = np.where(crack[..., None], C(150, 160, 164)[None, None], col)
            door = PT('cab') & (np.abs(Z) > 15.4) & (Y > 13) & (Y < 28) & ((np.abs(X - 50.5) < 0.3) | (np.abs(X - 63.5) < 0.3))
            col = np.where(door[..., None], C(70, 44, 26)[None, None], col)
            # 문짝: 녹슨 바퀴가 손으로 뿌린 바퀴 표시 (지어낸 모양: 테 + 살 6개), 흰 칠이 바랜 회색
            wx, wy = 57.0, 21.0; r = np.hypot(X - wx, Y - wy); a = np.arctan2(Y - wy, X - wx)
            spoke = np.min(np.stack([np.abs(((a - k * math.pi / 3) + math.pi) % (2 * math.pi) - math.pi) for k in range(6)]), 0) * r < 0.5
            mark = PT('cab') & (np.abs(Z) > 15.4) & (((r < 4.2) & (r > 3.2)) | (r < 1.0) | (spoke & (r < 3.4))) & (fbm(cm * 4 + 1, 1.0) > 0.3)
            col = np.where(mark[..., None], C(196, 190, 176)[None, None], col)
        if name == 'grille':
            col = np.where(((Y.astype(int) % 2) == 0)[..., None], col * 0.6, col)
        if name == 'deck':
            col = np.where(((X.astype(int) % 5) == 0)[..., None], col * 0.7, col)
        if name == 'boom':
            stripe = ((X + Y) % 6 < 3)
            col = np.where((stripe & (Y > 34))[..., None], C(30, 30, 30)[None, None], col)  # 끝에 검정 · 노랑 경고 띠 (바램)
        img[mm] = col[mm]; al[mm] = 255
    sm_ = ~valid & (MAT >= 0)
    for k, name in enumerate(mats):
        mm = sm_ & (MAT == k); img[mm] = C(*base.get(name, (255, 0, 255))); al[mm] = 255
    return np.dstack([np.clip(img, 0, 255), al]).astype(np.uint8)

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/rw'
    os.makedirs(out, exist_ok=True)
    m = build(); D = m.layout(512, 512); n = m.export(f'{out}/tow_truck_geo.json'); pickle.dump(m.maps, open(f'{out}/tow_truck.maps.pkl', 'wb'))
    Image.fromarray(paint(m.maps), 'RGBA').save(f'{out}/tow_truck_tex.png')
    print('cubes', n, 'D', D)

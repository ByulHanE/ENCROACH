"""글록 18C 텍스처 (요구 #302, paint_k2c1 바탕) — K2C1 텍스처 v2 (요구 #297) — TaCZ 기본 팩 검은 5.56 소총 텍스처 수치를 기준으로 칠함 (그림은 복사 안 함).
TaCZ 기준 (tz_collect · 직접 측정, M4A1 · M16A4 · HK416 · MCX):
  - 밀도 2 px / 모델 단위 (= 4 px/cm), 무광 회색 단색 면 + 1px 밝은 모서리 선 + 검정(0) 오목 · 구멍.
  - 밝기: 바탕 28~37 · 모서리 53~75 · 드문 닳은 점 100~150 · 구멍 0~10. 채도 3 안팎(무채색). 이웃 픽셀 차 평균 4~12 (노이즈 적음).
사용자 선택: 깨끗한 군용 → 닳은 점 아주 적게. 글자 · 각인 없음."""
import sys, pickle, math
import numpy as np
from PIL import Image
sys.path.insert(0, __file__.rsplit('/', 1)[0])
from paint_pk9v2 import vnoise, fbm

S, Z0, Y0, YB = 0.5, 3.0, 5.35, 20.0
# 재질 → (바탕 밝기, 위 모서리 +, 옆 모서리 +, 색조 rgb 곱)
BASE = {   # 기준 그림 '깨끗한' 도색: 금속 = 중간 회색 무광, 손잡이 · 개머리 = 검정 플라스틱 (둘이 확실히 구분됨)
    'alu': (64, 54, 22, (1.0, 1.0, 1.02)), 'alu_edge': (76, 44, 18, (1.0, 1.0, 1.02)), 'alu_dark': (26, 16, 8, (1.0, 1.0, 1.02)),
    'steel': (66, 52, 24, (1.0, 1.0, 1.0)), 'steel_dark': (54, 46, 20, (1.0, 1.0, 1.0)), 'steel_light': (104, 38, 16, (1.0, 1.0, 1.0)),
    'poly': (52, 34, 14, (1.0, 1.0, 1.0)), 'poly_dark': (26, 14, 6, (1.0, 1.0, 1.0)),
    'mag': (68, 44, 18, (1.0, 1.0, 1.02)), 'mag_dark': (40, 14, 6, (1.0, 1.0, 1.02)), 'mag_plate': (56, 38, 16, (1.0, 1.0, 1.02)),
    'rubber': (22, 14, 5, (1.0, 1.0, 1.0)),
}
# 부위별 밝기 보정 (TaCZ M4A1 처럼 부품마다 톤을 조금씩 다르게 → 형태가 읽힘)
PART_TONE = {'grip_panel': -4, 'guard': 0, 'slide': 10, 'frame': 0, 'grip': -2, 'rail': 2, 'barrel': 8, 'hood': 14, 'rear_sight': 6, 'front_sight': 6, 'selector': 16, 'extractor': 12,
             'slide_stop': 14, 'takedown': 14, 'mag_release': 0, 'trigger': -2, 'mag': -4, 'mag_floor': -2, 'mag_x1_floor': -2, 'mag_x2_floor': -2, 'mag_x3_floor': -2, 'mag_add_floor': -2}
FLAT = {'hole': (4, 4, 5), 'groove_s': (46, 46, 48), 'groove_d': (22, 22, 24), 'groove_p': (16, 16, 17), 'tritium': (176, 226, 140), 'dot_w': (205, 205, 200), 'dot_y': (214, 170, 36), 'dot_r': (184, 36, 32), 'arm': (200, 160, 130)}

def paint(maps, D=2.0):
    TH, TW = maps['MAT'].shape
    P = maps['P']; N = maps['N']; MAT = maps['MAT']; PART = maps['PART']; AB = maps['AB']; FW = maps['FW']
    mats = maps['mats']; parts = maps['parts']
    valid = ~np.isnan(P[..., 0]); Pc = np.zeros_like(P); Pc[valid] = P[valid]
    X = (Z0 - Pc[..., 2]) / S; Y = YB + (Pc[..., 1] - Y0) / S; Zl = Pc[..., 0] / S
    cm = np.stack([X, Y, Zl], -1)
    img = np.zeros((TH, TW, 3)); alpha = np.zeros((TH, TW))
    def M(name): return (MAT == mats.index(name)) if name in mats else np.zeros_like(MAT, bool)
    def PT(*names):
        r = np.zeros_like(MAT, bool)
        for n in names:
            if n in parts: r |= PART == parts.index(n)
        return r
    a, b = AB[..., 0], AB[..., 1]; pw = np.maximum(FW[..., 0] * D, 1e-3); ph = np.maximum(FW[..., 1] * D, 1e-3)
    ia = np.floor(a * pw); ib = np.floor(b * ph)                          # 면 안 픽셀 번호
    ea = (ia <= 0) | (ia >= np.ceil(pw) - 1); eb_top = ib <= 0; eb_top2 = (ib == 1) & (ph >= 5); eb_bot = ib >= np.ceil(ph) - 1
    big = (pw >= 3) & (ph >= 3) & ~PT('grip', 'guard', 'grip_panel')   # 조각으로 쌓은 둥근 부위는 테두리 선 없음 (매끄럽게)                                           # 3px 이상 면만 테두리
    n_lo = fbm(cm, 0.35, 3); px_noise = np.random.default_rng(4).integers(-1, 2, size=(TH, TW))
    up = N[..., 1]; side = np.abs(up) < 0.5
    for name, (v, top_add, side_add, tint) in BASE.items():
        mk = M(name) & valid
        if not mk.any(): continue
        val = np.full((TH, TW), float(v))
        val += np.where(PT('grip', 'grip_panel', 'guard'), 0, (n_lo - 0.5) * 3 + px_noise)                                 # 아주 약한 얼룩 + 픽셀 노이즈 (TaCZ 이웃차 4~12)
        val -= 9 * np.clip(-up, 0, 1)                                      # 아랫면 어둡게
        nz = np.abs(N[..., 2]); val += 5 * (nz > 0.7)                      # 앞 · 뒤 끝면 조금 밝게
        for pn, dv in PART_TONE.items():
            if pn in parts: val += np.where(PART == parts.index(pn), dv, 0)
        # 1px 모서리 선: 옆면 위 = 밝게, 옆면 아래 = 어둡게, 양 끝 = 조금 밝게, 윗면 둘레 = 밝게
        val += np.where(big & side & eb_top, top_add, 0) + np.where(big & side & eb_top2, top_add * 0.4, 0) + np.where(big & side & eb_bot, -8, 0)
        val += 12 * np.clip(up, 0, 1)                                      # 윗면 밝게 (TaCZ 윗면 53~61)
        val += np.where(big & side & ea & ~eb_top, side_add, 0)
        pass   # (윗면 테두리 밝힘 뺌: 둥근 모서리 층마다 테두리가 겹쳐 두꺼운 밝은 띠가 됨)
        # 깨끗한 군용: 닳아 밝은 점은 모서리에서만 아주 드물게 (TaCZ 100~150 점)
        wear = big & (eb_top | ea) & (vnoise(cm, 3.2) > 0.78) & ~PT('grip_panel') & ~PT('grip')
        val = np.where(wear, np.maximum(val, 96 + 30 * vnoise(cm + 7, 6.0)), val)
        col = np.stack([val * tint[0], val * tint[1], val * tint[2]], -1)
        img[mk] = col[mk]; alpha[mk] = 255
    # 레일 이 윗면: 금속 밝게 (조준경 물림 자리)
    rt = PT('rail_tooth') & (up > 0.5); img[rt] = np.minimum(img[rt] + 28, 255)
    # 손잡이 · 개머리 오돌토돌 (2px 점 무늬)
    # 손잡이 판: 아주 고운 돌기 (1px 점, 무작위 · 밝기 차 작게)
    # 손잡이 오돌토돌 판 (사진: 위 Y −4.65 · 아래 −10.55 · 앞면에서 0.75 · 뒷면에서 0.55 안쪽) — 옆면만, 조금 어둡게 + 테두리 1px
    import json, os
    REF = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'gundocs', 'ref_g18c', 'g18c_ref_left.json')))
    FRy = np.array([p[1] for p in REF['left']]); FRx = np.array([p[0] for p in REF['left']])
    BKy = np.array([p[1] for p in REF['right']]); BKx = np.array([p[0] for p in REF['right']])
    def fx(y): return np.interp(-y, -FRy, FRx)
    def bx(y): return np.interp(-y, -BKy, BKx)
    from matplotlib.path import Path as _Path
    # 오돌토돌 판 (사진 확대 측정: 앞위 · 뒤위 · 뒤 · 뒤아래 · 앞아래 · 앞)
    PANEL = _Path([(5.8, -4.7), (3.25, -4.64), (2.66, -5.5), (1.34, -7.7), (0.54, -10.2), (0.62, -10.4), (4.0, -10.45), (4.12, -10.25), (4.7, -9.6), (5.15, -8.14), (5.59, -6.25)])
    sideZ = np.abs(N[..., 0]) > 0.7
    Yr = Y - 20.0                                                        # 총열 축 기준 높이
    pts = np.stack([X.ravel(), Yr.ravel()], -1)
    inside = PT('grip') & sideZ & PANEL.contains_points(pts).reshape(X.shape)
    rim = PT('grip') & sideZ & PANEL.contains_points(pts, radius=-0.24).reshape(X.shape) & ~inside
    img[inside] = img[inside] - 9 + np.random.default_rng(9).integers(-2, 3, size=(TH, TW))[inside][:, None]
    img[rim] = img[rim] + 7
    # 뒤 손잡이 가로 홈 · 앞 손잡이 줄 (사진: 판 앞뒤 매끈 띠 위에 가는 가로줄) — 텍셀 한 줄 걸러 어둡게
    band = PT('grip') & (Yr < -5.2) & (Yr > -11.3) & ~inside & ~rim & ((X < bx(Yr) + 0.45) | ((X > fx(Yr) - 0.55) & (Yr < -6.1)))
    rows = (np.floor(b * ph) % 2 == 0) if False else (np.floor((Yr + 20) / 0.5) % 2 == 0)
    img[band & rows] = img[band & rows] - 6
    DBG_BAND = band & rows
    # 총구 쪽 그을음 (아주 약하게)
    sm = PT('barrel') & (X > 15.0) & (up > 0.3); img[sm] = img[sm] * 0.75
    for name, col in FLAT.items():
        mk = M(name); img[mk] = col; alpha[mk] = 255
    for name, c0, c1 in (('brass', (150, 112, 46), (222, 186, 96)), ('copper', (130, 72, 40), (200, 130, 80))):
        mk = M(name); t = np.clip(0.5 + 0.5 * up, 0, 1)[..., None]
        img[mk] = (np.array(c0) * (1 - t) + np.array(c1) * t)[mk]; alpha[mk] = 255
    smm = ~valid & (MAT >= 0)                                             # 아주 작은 면(공용 자리) = 바탕색
    for k, name in enumerate(mats):
        mk = smm & (MAT == k)
        if name in BASE: v = BASE[name][0]; img[mk] = (v, v, v * BASE[name][3][2])
        elif name in FLAT: img[mk] = FLAT[name]
        elif name == 'brass': img[mk] = (196, 156, 72)
        elif name == 'copper': img[mk] = (176, 104, 62)
        else: img[mk] = (255, 0, 255)
        alpha[mk] = 255
    return np.dstack([np.clip(img, 0, 255), alpha]).astype(np.uint8)

if __name__ == '__main__':
    maps = pickle.load(open(sys.argv[1], 'rb'))
    D = float(sys.argv[3]) if len(sys.argv) > 3 else 2.0
    Image.fromarray(paint(maps, D), 'RGBA').save(sys.argv[2]); print('ok')

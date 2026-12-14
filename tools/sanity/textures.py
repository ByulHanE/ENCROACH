"""정신력 HUD 아이콘 (요구 #179 → #180 모드에 맞춤) → textures/misc/sanity_icons.png (90×9, 9×9 칸 10개)
바닐라 허기 · 체력 줄과 같은 9×9 아이콘(검은 테두리)을 10칸으로. 손으로 찍은 픽셀, 재질마다 3단계 색만(2-1절 B-2 — 노이즈 · 그라데이션 없음).
뇌 모양: 평온 = 상아빛 살 / 공황 · 착란 = 진홍 촉수(핏줄)가 파고듦 / 붕괴 = 감염 진홍 + 한가운데 발광 눈(#FF2218, 감염 서명)
칸: 0 빈 칸 · 1 빈 칸(번쩍, 줄어들 때) · 2 평온 가득 · 3 평온 반 · 4 촉수 가득 · 5 촉수 반 · 6 감염 가득 · 7 감염 반 · 8 발광 눈만(깜빡임용) · 9 비움
python3 tools/sanity/textures.py"""
import os
import numpy as np
from PIL import Image
OUT = "/home/claude/encroach/src/main/resources/assets/encroach/textures/misc"
os.makedirs(OUT, exist_ok=True)

# 모양: k 테두리, 1 밝음(윗줄 · 볼록), 2 중간(면), 3 어두움(주름 · 아랫줄), s 뇌줄기
SHAPE = [                     # 위에서 조금 비스듬히 본 뇌: 왼 반구(넓게) + 가운데 골(k) + 오른 반구. 오른쪽 한 줄은 비워 칸 사이 틈 (바닐라 허기 아이콘처럼)
    ".kkk.kk..",
    "k112k11k.",
    "k123k21k.",
    "k213k13k.",
    "k132k32k.",
    "k223k22k.",
    ".k33k3k..",
    "..kk.k...",
    ".........",
]
# 촉수(핏줄)가 지나가는 자리 — 'v' 진홍 촉수, 'w' 어두운 촉수
VEIN = [
    ".........",
    "......v..",
    ".v...v...",
    "..v......",
    "..w...w..",
    ".w...w...",
    ".........",
    ".........",
    ".........",
]
K = (26, 10, 12, 255)
EMPTY_IN = (46, 24, 26, 255)
PAL = {
    "calm": {"1": (232, 210, 200), "2": (207, 169, 160), "3": (158, 117, 112)},     # 상아빛 살 (상아 #C0BEB3~#E8E2D3 + 살빛)
    "vein": {"1": (226, 196, 186), "2": (196, 150, 142), "3": (142, 98, 94)},
    "inf":  {"1": (193, 43, 40), "2": (131, 29, 43), "3": (82, 18, 27)},            # 생살 #C12B28 · 감염 진홍 #831D2B · #52121B
}
VEIN_C = {"v": (131, 29, 43), "w": (82, 18, 27)}
EYE = (255, 34, 24); EYE_D = (193, 43, 40)


def cell(kind=None, half=False, blink=False, eye_only=False):
    c = np.zeros((9, 9, 4), np.uint8)
    for y in range(9):
        for x in range(9):
            ch = SHAPE[y][x]
            if ch == ".": continue
            if ch in "ks":
                c[y, x] = (255, 255, 255, 255) if blink else K
                continue
            if eye_only: continue
            if kind is None or (half and x > 4):
                c[y, x] = (90, 52, 56, 255) if blink else EMPTY_IN
                continue
            col = PAL[kind][ch]
            if kind in ("vein", "inf") and VEIN[y][x] in VEIN_C:
                col = VEIN_C[VEIN[y][x]] if kind == "vein" else (EYE_D if VEIN[y][x] == "v" else (52, 10, 14))
            c[y, x] = (*col, 255)
    if kind == "inf" or eye_only:                                                 # 한가운데 발광 눈 (2×1 + 아래 어두운 눈꺼풀)
        for (x, y) in ((4, 3), (4, 4)): c[y, x] = (*EYE, 255)                    # 골이 갈라져 드러난 눈
        for (x, y) in ((3, 3), (5, 3), (3, 4), (5, 4)):
            if eye_only: c[y, x] = (255, 120, 90, 110)                            # 번짐
            elif not (half and x > 4) and SHAPE[y][x] not in '.k': c[y, x] = (*EYE_D, 255)
        
    return c


cells = [cell(None), cell(None, blink=True),
         cell("calm"), cell("calm", half=True),
         cell("vein"), cell("vein", half=True),
         cell("inf"), cell("inf", half=True),
         cell(eye_only=True), np.zeros((9, 9, 4), np.uint8)]
sheet = np.concatenate(cells, axis=1)
Image.fromarray(sheet).save(f"{OUT}/sanity_icons.png")
for old in ("sanity_vignette.png", "sanity_icon.png"):                           # #179 에서 쓰던 것 (더 안 씀)
    p = f"{OUT}/{old}"
    if os.path.exists(p): os.remove(p)
Image.fromarray(sheet).resize((90 * 8, 9 * 8), Image.NEAREST).save("/tmp/sanity_icons_x8.png")
print("ok")

"""12차 오브젝트 (v4, 요구 #132·#134): 브랜드 문양 간판 — 블록 픽셀이 아니라 고해상도 텍스처 오브젝트.
회사 21 + 편의점 4 = 25 문양. 모두 다른 테두리 × 다른 그림 × 다른 색 (가상 브랜드, 실제 상표를 본뜨지 않음).
 - emblem_<키>_m : 3×3 칸 (본사 정문 위·공장 하역문 위·주유소 캐노피 판·편의점 간판 벽)
 - emblem_<키>_l : 7×7 칸 (본사 탑 앞·뒤 면 꼭대기, 회사만)
그림은 [-1,1]² 위 모양 함수(numpy)로 3배 크기에 그려 줄임(계단 현상 없음) + 테두리 입체감·그림 외곽선·강조 빛 번짐·윗부분 광택.
단위 1/16, 정면 = 북쪽, 벽걸이(뒤가 z 16)."""
import math
import numpy as np
from PIL import Image, ImageFilter
from core import Box, DH

# 테두리
CIRCLE, HEX, SHIELD, DIAMOND, SQUARE, OCT, NONE, TRI, HEXP = range(9)   # HEXP = 꼭짓점이 위인 육각 (아르케)
# 그림
(WING, RIVER, FLAME, LEAF, SUNRISE, GLOBE, HELIX, TALON, LETTER_T, PEAKS, ANVIL, AURORA, SUN, WHEAT, BERRY, BULB, SWORD, ANCHOR,
 COMPASS, MEDCROSS, CAPITAL, BOLT, CLOCK, LANTERN, CUBE, LAMBDA) = range(26)

# 키, 테두리, 그림, 테두리색, 바탕색, 그림색, 강조색
BRANDS = [
    ("halcyon", CIRCLE, WING, (226, 232, 240), (28, 58, 128), (236, 242, 250), (120, 210, 255)),
    ("northriver", HEX, RIVER, (176, 182, 188), (60, 66, 72), (40, 150, 170), (226, 232, 236)),
    ("corvane", CIRCLE, FLAME, (28, 28, 32), (236, 234, 228), (236, 110, 30), (252, 206, 60)),
    ("pellmark", SHIELD, LEAF, (64, 112, 44), (240, 236, 220), (70, 130, 50), (196, 48, 40)),
    ("orison", SQUARE, SUNRISE, (24, 22, 34), (34, 30, 52), (240, 140, 40), (255, 232, 170)),
    ("meridian", CIRCLE, GLOBE, (30, 60, 140), (240, 242, 246), (30, 60, 140), (240, 120, 30)),
    ("arche", HEXP, LAMBDA, (20, 120, 120), (236, 240, 240), (20, 120, 120), (20, 120, 120)),   # 기존 아르케 로고 그대로: 흰 바탕 · 청록 육각 · Λ · ARCHE
    ("kestrel", DIAMOND, TALON, (170, 30, 36), (26, 24, 26), (200, 40, 44), (244, 244, 244)),
    ("tallis", SHIELD, LETTER_T, (22, 22, 24), (200, 196, 186), (26, 26, 28), (190, 40, 40)),
    ("ironvale", TRI, PEAKS, (30, 30, 34), (90, 170, 200), (96, 100, 108), (244, 246, 248)),
    ("redforge", OCT, ANVIL, (24, 22, 22), (160, 34, 30), (28, 26, 26), (252, 200, 70)),
    ("borealis", CIRCLE, AURORA, (32, 64, 140), (14, 20, 40), (70, 210, 140), (230, 250, 255)),
    ("solenne", NONE, SUN, None, None, (250, 196, 40), (240, 110, 30)),
    ("goldfield", CIRCLE, WHEAT, (110, 70, 36), (244, 196, 60), (120, 76, 36), (252, 244, 220)),
    ("bramble", SQUARE, BERRY, (70, 110, 50), (242, 238, 228), (150, 30, 70), (80, 130, 56)),
    ("lumentra", HEX, BULB, (40, 160, 190), (16, 18, 26), (210, 236, 244), (255, 252, 210)),
    ("quillon", DIAMOND, SWORD, (190, 196, 204), (30, 50, 110), (210, 216, 224), (240, 200, 60)),
    ("tidewell", CIRCLE, ANCHOR, (236, 240, 244), (24, 70, 140), (240, 244, 248), (70, 180, 210)),
    ("crosswind", OCT, COMPASS, (230, 100, 30), (246, 244, 240), (30, 32, 36), (230, 100, 30)),
    ("velamed", SQUARE, MEDCROSS, (30, 140, 150), (244, 246, 246), (40, 150, 160), (200, 40, 50)),
    ("corinth", SHIELD, CAPITAL, (90, 94, 100), (242, 240, 234), (100, 104, 110), (90, 150, 80)),
    ("ziplo", CIRCLE, BOLT, (236, 110, 30), (250, 248, 244), (236, 110, 30), (252, 206, 60)),
    ("minutebox", SQUARE, CLOCK, (196, 36, 40), (248, 246, 242), (196, 36, 40), (30, 30, 34)),
    ("lumo", HEX, LANTERN, (50, 120, 70), (244, 244, 236), (50, 120, 70), (255, 236, 160)),
    ("cubiq", DIAMOND, CUBE, (30, 70, 160), (246, 246, 250), (30, 70, 160), (70, 190, 220)),
    ("police", NONE, SUN, None, None, (0, 0, 0), (0, 0, 0)), ("fire", NONE, SUN, None, None, (0, 0, 0), (0, 0, 0)),     # (공공 시설 — 그림은 logos.py)
    ("hospital", NONE, SUN, None, None, (0, 0, 0), (0, 0, 0)), ("school", NONE, SUN, None, None, (0, 0, 0), (0, 0, 0)),
]
KO = ["핼시온 모터스", "노스리버 철강", "코베인 에너지", "펠마크 식품", "오리존 전자", "메리디안 물류", "아르케 제약", "케스트럴 모터웍스", "탈리스 오토",
      "아이언베일 제강", "레드포지", "보레알리스 석유", "솔렌 에너지", "골드필드 푸드", "브램블 앤 코", "루멘트라", "퀼론 시스템즈", "타이드웰 해운",
      "크로스윈드 물류", "벨라메드", "코린스 바이오랩", "지플로", "미닛박스", "루모", "큐빅", "경찰", "소방", "병원", "학교"]


# ------------------------------------------------------------------ 모양 함수 (numpy, u 오른쪽 + / v 위쪽 +)
def frame_dist(f, u, v):
    au, av = np.abs(u), np.abs(v)
    if f == CIRCLE: return np.hypot(u, v) - 0.98
    if f == HEX: return np.maximum(au * 0.866 + av * 0.5, av) - 0.97
    if f == HEXP: return np.maximum(av * 0.866 + au * 0.5, au) - 0.97
    if f == DIAMOND: return au + av - 1.0
    if f == SQUARE:
        q = 0.22; x = au - (0.98 - q); y = av - (0.98 - q)
        return np.where((x > 0) & (y > 0), np.hypot(x, y) - q, np.maximum(x, y) - q)
    if f == OCT: return np.maximum(np.maximum(au, av), (au + av) * 0.7071) - 0.97
    if f == SHIELD: return np.where(v > -0.1, np.maximum(au, v) - 0.95, np.hypot(u / 0.95, (v + 0.1) / 0.9) - 1.0)
    if f == TRI: return np.maximum(-v - 0.8, (au * 0.866 + v * 0.5) - 0.48)
    return np.full(u.shape, -1.0)


def seg(u, v, ax, ay, bx, by, w):
    dx, dy = bx - ax, by - ay; L2 = dx * dx + dy * dy
    t = np.clip(((u - ax) * dx + (v - ay) * dy) / L2, 0, 1)
    return np.hypot(u - ax - t * dx, v - ay - t * dy) < w


def disc(u, v, cx, cy, r): return np.hypot(u - cx, v - cy) < r


def poly(u, v, pts):
    """다각형 안 (짝홀 규칙)"""
    ins = np.zeros(u.shape, bool); n = len(pts)
    for i in range(n):
        x1, y1 = pts[i]; x2, y2 = pts[(i + 1) % n]
        c = ((y1 > v) != (y2 > v)) & (u < (x2 - x1) * (v - y1) / ((y2 - y1) if y2 != y1 else 1e-9) + x1)
        ins ^= c
    return ins


def helix15():
    """아르케 문양 15×15 (게임 안 Arche.emblem15 과 같은 설계) → 녹색 가닥(1)·빛(2)"""
    g = np.zeros((15, 15), np.int8)
    for j in range(15):
        for i in range(15):
            dx, dy = abs(i - 7), abs(j - 7)
            if max(dx * 0.866 + dy * 0.5, dy) > 6.2: continue
            lx, rx = 7 - (j - 1.5) * 4 / 11.0, 7 + (j - 1.5) * 4 / 11.0
            if 1 <= j <= 12 and (abs(i - lx) < 0.75 or abs(i - rx) < 0.75): g[j, i] = 1; continue
            if j == 9 and lx < i < rx: g[j, i] = 2; continue
            if 3 <= j <= 12 and lx + 0.5 < i < rx - 0.5:
                cx = 7 + math.sin(j * 1.15) * (rx - lx) * 0.32
                if abs(i - cx) < 0.6 and j != 9: g[j, i] = 2
    return g


def motif(m, u, v):
    """0 없음, 1 그림, 2 강조, 3 테두리색"""
    w = 0.085; r = np.hypot(u, v); a = np.arctan2(v, u)
    o = np.zeros(u.shape, np.int8)
    def put(mask, val):
        nonlocal o
        o = np.where(mask & (o == 0), val, o)
    if m == WING:
        put(disc(u, v, -0.45, 0.55, 0.13), 2)
        for k in range(3): put(seg(u, v, -0.55, 0.35 - 0.3 * k, 0.6, 0.05 - 0.22 * k, w * (1.15 - 0.15 * k)), 1)
    elif m == RIVER:
        for c in (0.28, -0.12, -0.5): put((np.abs(v - c - 0.2 * np.sin(u * 3.4)) < w * 0.9) & (np.abs(u) < 0.72), 2 if c > 0 else 1)
    elif m == FLAME:
        t = (v + 0.65) / 1.45; ok = (t >= 0) & (t <= 1); tc = np.clip(t, 0, 1)
        half = 0.5 * np.sin(math.pi * tc ** 0.75) * (1 - 0.25 * tc); cu = u - 0.12 * np.sin(tc * 5)
        put(ok & (np.abs(cu) < half * 0.45) & (tc < 0.62), 2); put(ok & (np.abs(cu) < half), 1)
    elif m == LEAF:
        x, y = (u + v) * 0.7071, (v - u) * 0.7071
        put((np.abs(y) < w * 0.5) & (np.abs(x) < 0.55), 2)
        put((np.hypot(x / 0.62, y / 0.3) < 1) & (v > -0.55), 1)
        put(disc(u, v, -0.45, -0.5, 0.16), 2)
    elif m == SUNRISE:
        lower = v < -0.15
        circ = ((np.floor((u + 1) / 0.25) % 2 == 0) & (np.abs(v + 0.45) < w * 0.6)) | ((np.abs(u) < w * 0.4) & (v > -0.7))
        put(lower & circ, 1)
        put(~lower & (r < 0.42), 2)
        ray = (np.round(np.degrees(a) / 22.5) % 2 == 0)
        put(~lower & (r > 0.55) & (r < 0.78) & (v > -0.1) & ray, 1)
    elif m == GLOBE:
        inside = r < 0.72
        put(inside & (np.abs(r - 0.66) < w * 0.6), 1)
        mer = np.abs(np.abs(u) - 0.38 * np.sqrt(np.clip(1 - v * v / 0.49, 0, 1))) < w * 0.55
        put(inside & ((np.abs(v) < w * 0.5) | mer), 1)
        put(inside & seg(u, v, -0.6, 0.5, 0.6, -0.45, w * 0.55), 2)
    elif m == LAMBDA:                                                         # 기존 아르케 로고: 안쪽 가는 육각 선 + Λ (+ 아래 ARCHE 글자는 render 에서)
        au, av = np.abs(u), np.abs(v)
        hx = np.maximum(av * 0.866 + au * 0.5, au)
        put(np.abs(hx - 0.7) < 0.035, 1)
        put(seg(u, v, -0.32, -0.2, 0, 0.42, 0.075) | seg(u, v, 0, 0.42, 0.32, -0.2, 0.075), 1)
    elif m == HELIX:                                                          # 'A' 두 다리 + 다리 사이 나선(빛) + 가로대
        put((np.abs(v + 0.28) < 0.05) & (np.abs(u) < 0.36 - (v + 0.28) * 0.3), 2)
        for k in range(9):
            t = k / 8.0; yv = -0.62 + t * 1.15; half = 0.4 * (1 - t * 0.85)
            x1 = math.sin(t * 7.5) * half * 0.7; x2 = -x1
            if abs(x1) > 0.02: put(seg(u, v, x1, yv, x2, yv, 0.025) & (np.abs(v + 0.28) > 0.06), 2)
        tt = np.clip((v + 0.62) / 1.15, 0, 1); hx = np.sin(tt * 7.5) * 0.4 * (1 - tt * 0.85) * 0.7
        put((np.abs(u - hx) < 0.045) & (v > -0.62) & (v < 0.53), 2)
        put((np.abs(u + hx) < 0.045) & (v > -0.62) & (v < 0.53), 2)
        put(seg(u, v, 0, 0.68, -0.48, -0.7, 0.085) | seg(u, v, 0, 0.68, 0.48, -0.7, 0.085), 1)
    elif m == TALON:                                                          # 내리꽂는 매: 젖힌 두 날개 + 꼬리 + 빛나는 머리
        put(disc(u, v, 0, 0.32, 0.12), 2)
        wing = poly(u, v, [(0, 0.2), (-0.8, 0.5), (-0.62, 0.18), (-0.72, 0.1), (-0.25, -0.05)]) | poly(u, v, [(0, 0.2), (0.8, 0.5), (0.62, 0.18), (0.72, 0.1), (0.25, -0.05)])
        put(wing, 1)
        put(poly(u, v, [(-0.14, 0.12), (0.14, 0.12), (0.2, -0.35), (0, -0.7), (-0.2, -0.35)]), 1)
        put(poly(u, v, [(-0.62, 0.18), (-0.72, 0.1), (-0.5, 0.06)]) | poly(u, v, [(0.62, 0.18), (0.72, 0.1), (0.5, 0.06)]), 3)
    elif m == LETTER_T:
        put(((v > 0.32) & (v < 0.6) & (np.abs(u) < 0.6)) | ((np.abs(u) < 0.15) & (v <= 0.32) & (v > -0.65)), 1)
        put((v < -0.25) & (v > -0.4) & (np.abs(u) > 0.3) & (np.abs(u) < 0.55), 2)
    elif m == PEAKS:
        p1 = (v < 0.35 - np.abs(u + 0.15) * 1.4) & (v > -0.55); p2 = (v < 0.0 - np.abs(u - 0.35) * 1.3) & (v > -0.55)
        put(p1 & (v > 0.12), 2); put(p1 | p2, 1)
    elif m == ANVIL:
        put(disc(u, v, -0.2, 0.58, 0.08) | disc(u, v, 0.15, 0.68, 0.07) | disc(u, v, 0.45, 0.52, 0.07), 2)
        put(((v > 0.1) & (v < 0.32) & (u > -0.65) & (u < 0.6)) | ((v > 0.1) & (v < 0.24) & (u >= 0.6) & (u < 0.78))
            | ((np.abs(u) < 0.2) & (v <= 0.1) & (v > -0.35)) | ((v <= -0.35) & (v > -0.55) & (np.abs(u) < 0.45)), 1)
    elif m == AURORA:
        put(((np.abs(u) < w * 0.5) & (np.abs(v - 0.5) < 0.25)) | ((np.abs(v - 0.5) < w * 0.5) & (np.abs(u) < 0.25)), 2)
        for k in range(3): put((np.abs(v + 0.25 - 0.18 * k - 0.15 * np.sin(u * 4 + k)) < w * 0.7) & (np.abs(u) < 0.8 - 0.1 * k), 1)
    elif m == SUN:
        put(r < 0.28, 2); put(r < 0.45, 1)
        ray = (np.round(np.degrees(a) / 30.0) % 2 == 0) & (np.abs(np.sin(a * 6)) < 0.35)
        put((r < 0.95) & (r > 0.58) & ray, 1)
    elif m == WHEAT:
        put((np.abs(u) < w * 0.45) & (v < 0.5) & (v > -0.75), 1)
        for k in range(4):
            cy = 0.55 - k * 0.27
            put((np.hypot((u + 0.17) / 0.14, (v - cy) / 0.09) < 1) | (np.hypot((u - 0.17) / 0.14, (v - cy) / 0.09) < 1), 1)
        put(disc(u, v, 0, 0.75, 0.1), 1)
    elif m == BERRY:
        put(seg(u, v, -0.6, 0.6, 0.2, -0.1, w * 0.55), 2)
        for cx, cy in ((0.1, -0.25), (0.38, -0.15), (0.24, -0.48)):
            put(disc(u, v, cx, cy, 0.2), 1)
            put(disc(u, v, cx - 0.06, cy + 0.07, 0.05), 3)                       # 열매 하이라이트
        put(np.hypot((u + 0.3) / 0.28, (v - 0.35) / 0.14) < 1, 2)
    elif m == BULB:
        put(disc(u, v, 0, 0.18, 0.28), 2); put(disc(u, v, 0, 0.18, 0.48), 1)
        put((np.abs(u) < 0.22) & (v < -0.3) & (v > -0.65) & (np.floor((v + 1) * 10) % 2 == 0), 1)
    elif m == SWORD:
        put((np.abs(v + 0.25) < w * 0.6) & (np.abs(u) < 0.55), 2); put(disc(u, v, 0, -0.68, 0.11), 2)
        put(((np.abs(u) < w * 0.6) & (v > -0.2) & (v < 0.75)) | ((np.abs(u) < w * 0.5) & (v <= -0.25) & (v > -0.62)), 1)
    elif m == ANCHOR:
        put((np.abs(u) < w * 0.55) & (v > -0.55) & (v < 0.5), 1)
        put((np.abs(v - 0.3) < w * 0.5) & (np.abs(u) < 0.32), 1)
        put((np.abs(r - 0.55) < w * 0.6) & (v < -0.15), 1)
        put(disc(u, v, 0, 0.6, 0.14) & ~disc(u, v, 0, 0.6, 0.06), 1)
        put(np.abs(v + 0.82 - 0.06 * np.sin(u * 8)) < 0.07, 2)
    elif m == COMPASS:
        au, av = np.abs(u), np.abs(v)
        star = (au * 3.2 + av < 0.85) | (av * 3.2 + au < 0.85)
        put(star & (v > 0) & (au < av), 2); put(star, 1)
        put(np.abs(r - 0.7) < w * 0.45, 1)
    elif m == MEDCROSS:
        put(((np.abs(u + 0.15) < 0.15) & (np.abs(v) < 0.5)) | ((np.abs(v) < 0.15) & (np.abs(u + 0.15) < 0.5)), 2)
        put((u > 0.38) & (v > -0.55) & (v < 0.6 - (u - 0.38) * 1.6), 1)
    elif m == CAPITAL:
        for k in (-1, 0, 1): put(np.hypot((u - k * 0.32) / 0.16, (v - 0.4) / 0.22) < 1, 2)
        put((v < 0.05) & (v > -0.6) & (np.abs(u) < 0.3) & (np.floor((u + 1) / 0.12) % 2 == 0), 1)
        put(((v >= 0.05) & (v < 0.2) & (np.abs(u) < 0.55)) | ((v <= -0.6) & (v > -0.72) & (np.abs(u) < 0.5)), 1)
    elif m == BOLT:
        put(seg(u, v, 0.25, 0.75, -0.25, 0.05, w) | seg(u, v, -0.25, 0.05, 0.25, 0.05, w) | seg(u, v, 0.25, 0.05, -0.2, -0.75, w), 1)
        put((r < 0.88) & (r > 0.8), 2)
    elif m == CLOCK:
        put(r < 0.6, 0)
        put((r < 0.6) & (seg(u, v, 0, 0, 0, 0.42, w * 0.55) | seg(u, v, 0, 0, 0.3, -0.12, w * 0.55)), 2)
        put(np.abs(r - 0.6) < w * 0.6, 1)
        put((r > 0.45) & (r < 0.55) & (np.abs(np.sin(a * 2)) < 0.15), 1)
    elif m == LANTERN:
        put((v <= 0.45) & (v > -0.45) & (np.abs(u) < 0.2) & (np.abs(v) < 0.3), 2)
        put(((v > 0.45) & (v < 0.6) & (np.abs(u) < 0.4)) | ((v > 0.6) & (v < 0.78) & (np.abs(u) < w * 0.6))
            | ((v <= 0.45) & (v > -0.45) & (np.abs(u) < 0.34)) | ((v <= -0.45) & (v > -0.6) & (np.abs(u) < 0.45)), 1)
    elif m == CUBE:
        put(np.abs(u) / 0.55 + np.abs(v - 0.3) / 0.32 <= 1, 2)
        vt = 0.3 - 0.32 * (1 - np.abs(u) / 0.55)
        side = (np.abs(u) <= 0.55) & (v < vt) & (v > vt - 0.62) & (np.abs(u) >= w * 0.35)
        put(side & (u < 0), 1); put(side & (u >= 0), 3)
    return o


# ------------------------------------------------------------------ 칠하기
def _edge(mask, px):
    """mask 의 안쪽 가장자리 px 두께"""
    m = Image.fromarray((mask * 255).astype(np.uint8), "L")
    er = np.asarray(m.filter(ImageFilter.MinFilter(px * 2 + 1)), np.float32) / 255
    return mask & (er < 0.5)


def render(idx, size, back=False):
    key, fr, mo, fc, bg, mc, ac = BRANDS[idx]
    S = size * 3
    yy, xx = np.mgrid[0:S, 0:S]
    u = (xx + 0.5) / S * 2 - 1; v = 1 - (yy + 0.5) / S * 2
    d = frame_dist(fr, u, v)
    rim = 0.14
    shape = d <= 0 if fr != NONE else np.zeros(u.shape, bool)
    m = motif(mo, u, v)
    if fr == NONE: shape = m > 0
    col = np.zeros((S, S, 3), np.float32)
    if back:                                                        # 뒷면: 모양대로 짙은 판
        base = np.array(fc if fc else (60, 60, 60), np.float32) * 0.45
        col[:] = base
        alpha = shape
    else:
        light = np.clip(1 + 0.16 * (-u + v) / 1.4, 0.8, 1.2)[..., None]       # 왼쪽 위에서 빛
        if fr != NONE:
            ring = shape & (d > -rim)
            inner = shape & ~ring
            col[inner] = np.array(bg, np.float32)
            rr = np.clip(1 - np.hypot(u, v) * 0.25, 0.8, 1.05)[..., None]       # 바탕 가운데가 조금 밝음
            col = np.where(inner[..., None], col * rr, col)
            # 테두리: 볼록한 띠 (가운데 밝고 양 끝 어두움) + 바깥·안쪽 가는 선
            t = np.clip(-d / rim, 0, 1)
            bev = (1 + 0.28 * np.sin(t * math.pi) - 0.1)[..., None]
            col = np.where(ring[..., None], np.array(fc, np.float32) * bev * light, col)
            col = np.where((_edge(shape, 3))[..., None], col * 0.55, col)
            inner_edge = inner & (d > -rim - 0.025)
            col = np.where(inner_edge[..., None], col * 0.6, col)
        else:
            inner = shape
        lab = np.where(inner, m, 0)
        for val, c in ((1, mc), (2, ac), (3, fc)):
            mk = lab == val
            if not mk.any(): continue
            grad = np.clip(1.08 - (1 - v) * 0.1, 0.9, 1.1)[..., None]
            col = np.where(mk[..., None], np.array(c, np.float32) * grad, col)
            col = np.where(_edge(mk, 2)[..., None], col * 0.72, col)                 # 그림 외곽선
        acc = lab == 2                                                               # 강조 빛 번짐
        if acc.any():
            gl = np.asarray(Image.fromarray((acc * 255).astype(np.uint8), "L").filter(ImageFilter.GaussianBlur(S * 0.02)), np.float32)[..., None] / 255
            halo = inner[..., None] & ~acc[..., None]
            col = np.where(halo, col * (1 - gl * 0.35) + np.array(ac, np.float32) * gl * 0.35, col)
        # 윗부분 광택 (테두리 안)
        gloss = np.clip(1 - np.hypot((u + 0.35) / 0.9, (v - 0.55) / 0.45), 0, 1) * 0.16
        col = np.where(inner[..., None], col * (1 - gloss[..., None]) + 255 * gloss[..., None], col)
        alpha = shape
    if mo == LAMBDA and not back:                                                    # ARCHE 글자 (기존 로고와 같게 Λ 아래)
        from PIL import ImageDraw, ImageFont
        import glob
        tmp = Image.fromarray(np.clip(col, 0, 255).astype(np.uint8), "RGB"); dr = ImageDraw.Draw(tmp)
        fp = (glob.glob("/usr/share/fonts/**/DejaVuSans-Bold.ttf", recursive=True) + glob.glob("/usr/share/fonts/**/*Bold*.ttf", recursive=True))[0]
        fnt = ImageFont.truetype(fp, int(S * 0.085))
        tw = dr.textlength("ARCHE", font=fnt)
        dr.text(((S - tw) / 2, S * 0.66), "ARCHE", fill=tuple(mc), font=fnt)
        col = np.asarray(tmp, np.float32)
    img = np.concatenate([np.clip(col, 0, 255), alpha[..., None] * 255.0], -1).astype(np.uint8)
    im = Image.fromarray(img, "RGBA")
    # 줄일 때 바깥 투명 칸 색이 섞여 테두리가 검게 번지지 않게: 색은 모양 안쪽 평균으로 채운 뒤 줄임
    rgb = im.convert("RGB").resize((size, size), Image.LANCZOS)
    a = Image.fromarray((alpha * 255).astype(np.uint8), "L").resize((size, size), Image.BOX)
    a = a.point(lambda p: 255 if p >= 128 else 0)
    out = rgb.convert("RGBA"); out.putalpha(a)
    return out


def emblem_mat(idx):
    """v4-2 (요구 #136): 회사마다 다른 유형의 로고(logos.py) — 앞면 = 로고, 뒷면 = 같은 모양 짙은 판"""
    import logos
    def fn(w, h, face, box, seed):
        if face == "north": return logos.draw(idx, w)
        if face == "south":
            im = logos.draw(idx, w).transpose(Image.FLIP_LEFT_RIGHT)
            dark = Image.new("RGBA", im.size, (52, 54, 58, 255)); dark.putalpha(im.split()[3]); return dark
        return Image.new("RGBA", (w, h), (40, 40, 44, 255))
    fn.hires = True
    return fn


def emblem_boxes(idx, n):
    W = 16 * n
    if idx >= 25: return relief_boxes(idx, n)
    return [Box((0, 0, 14.2), (W, W, 16), emblem_mat(idx), faces=("north", "south"), glow={"north"})]


# ------------------------------------------------------------------ v4 3단계 (요구 #137): 시설 문양 = 입체 모델
# 바탕 판(모양대로 잘린 두께 1.6 — 4겹) 위에 도드라진 부분(별·십자·H·책 등, 바탕색과 다른 칸)이 4겹 더 튀어나옴.
# 겹마다 옆에서 보면 두께로 보이게 안쪽 겹은 어둡게, 맨 앞 겹은 밝은 테두리(모서리 빛)
PUBLIC_BASE = {25: (24, 40, 92), 26: (190, 30, 30), 27: (30, 90, 170), 28: (34, 100, 60)}


def _relief_layers(idx, w):
    import logos
    im = logos.draw(idx, w)
    a = np.asarray(im, np.float32)
    alpha = a[..., 3] > 0
    base = np.array(PUBLIC_BASE[idx], np.float32)
    raised = alpha & (np.abs(a[..., :3] - base).sum(-1) > 60)
    return a, alpha, raised


def relief_mat(idx, kind, k):
    """kind: 'plate' (바탕 판 겹 k=0 앞 .. 3 뒤) / 'raise' (도드라진 겹 k=0 맨 앞 .. 3 안쪽)"""
    def fn(w, h, face, box, seed):
        if face == "south":
            a, alpha, raised = _relief_layers(idx, w)
            out = np.zeros((h, w, 4), np.uint8); out[..., :3] = 46; out[..., 3] = alpha * 255
            return Image.fromarray(out[:, ::-1].copy(), "RGBA")
        if face != "north": return Image.new("RGBA", (w, h), (40, 40, 44, 255))
        a, alpha, raised = _relief_layers(idx, w)
        col = a[..., :3].copy()
        if kind == "plate":
            m = alpha
            if k > 0: col = col * (0.55 - 0.06 * k)                                 # 판 옆면 (뒤 겹)
        else:
            m = raised
            if k > 0: col = col * (0.6 - 0.07 * k)                                  # 도드라진 부분 옆면
            else:
                mk = Image.fromarray((m * 255).astype(np.uint8), "L")
                er = np.asarray(mk.filter(ImageFilter.MinFilter(5)), np.float32) / 255
                edge = m & (er < 0.5)
                col[edge] = col[edge] * 0.65 + 255 * 0.35                            # 모서리 빛
                yy = np.linspace(1.1, 0.9, h)[:, None, None]; col = col * yy
        out = np.concatenate([np.clip(col, 0, 255), (m * 255)[..., None].astype(np.float32)], -1).astype(np.uint8)
        return Image.fromarray(out, "RGBA")
    fn.hires = True
    return fn


def relief_boxes(idx, n):
    W = 16 * n; bx = []
    for k in range(4):                                                     # 바탕 판: z 14.4 → 16 (뒤가 벽)
        z = 14.4 + k * 0.4
        bx.append(Box((0, 0, z), (W, W, z + 0.4), relief_mat(idx, "plate", k), faces=("north", "south") if k == 3 else ("north",), order=k))
    for k in range(4):                                                     # 도드라진 부분: z 12.4 → 14.4
        z = 12.4 + k * 0.5
        bx.append(Box((0, 0, z), (W, W, z + 0.5), relief_mat(idx, "raise", k), faces=("north",), glow={"north"} if k == 0 else False, order=k))
    return bx


ALL12 = []
for i, b in enumerate(BRANDS):
    ALL12.append((f"emblem_{b[0]}_m", emblem_boxes(i, 3), (3, 3, 1), "minecraft:cutout", KO[i] + " 문양 간판", b[0].title() + " Emblem Sign", "sign"))
    if i < 21:
        ALL12.append((f"emblem_{b[0]}_l", emblem_boxes(i, 7), (7, 7, 1), "minecraft:cutout", KO[i] + " 대형 문양 간판", b[0].title() + " Large Emblem Sign", "sign"))
        ALL12.append((f"emblem_{b[0]}_x", emblem_boxes(i, 11), (11, 11, 1), "minecraft:cutout", KO[i] + " 초대형 문양 간판", b[0].title() + " Giant Emblem Sign", "sign"))

if __name__ == "__main__":
    # 미리보기 시트
    from PIL import ImageDraw, ImageFont
    import glob
    f = ImageFont.truetype(glob.glob("/usr/share/fonts/**/*CJK*.tt*", recursive=True)[0], 16)
    cols, C = 5, 230
    sheet = Image.new("RGB", (cols * C, 5 * (C + 26)), (140, 160, 180)); dr = ImageDraw.Draw(sheet)
    for i in range(len(BRANDS)):
        im = render(i, 192)
        x, y = (i % cols) * C + 19, (i // cols) * (C + 26) + 30
        sheet.paste(im, (x, y), im); dr.text((x, y - 24), KO[i], fill=(20, 20, 20), font=f)
    sheet.save("/tmp/emblem_objects.png"); print("sheet ok")

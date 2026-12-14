"""근접무기 모션 개편 (12/7) — 잠식 근접무기 21종 1인칭 동작을 한 곳에서 (잠식 자체, 원작 키프레임 복사 없음).
  python3 mrw_anim.py <id> [out.json]      (out 없으면 게임 폴더 animations/melee/<id>.animation.json)
자료 (잠식_근접무기_모션개편_자료.md):
  · 사선 베기/치기 = 오른 어깨 위 → 반대쪽 허리로 45° (마체테 · 경찰봉 교범), 돌아오는 역사선 = 왼 어깨 → 오른 허리
  · 맞는 순간 손목을 꺾어 날을 채찍처럼 (팔꿈치가 먼저, 손목 스냅) · 날은 아래팔과 사선 (일직선 아님)
  · 오함마 · 도끼: 두 손, 내려칠 때 위 손이 자루를 따라 미끄러져 아래 손 쪽으로 (사용자 요청: 오른손 = 자루 끝, 왼손 = 가운데)
  · 창 · 쇠스랑: 뒤 손(오른손 = 끝)이 밀고 앞 손(왼손)은 자루가 미끄러지는 고리 — 힘껏 찌르면 두 손이 만남
  · 일본도: 오른손 = 코등이 쪽, 왼손 = 자루 끝 / 왼 위 · 오른 위 사선(袈裟), 머리 위에서 곧게 내려베기는 끝이 가운데 조금 왼쪽에서 멈춤
  · 권투: 잽 · 스트레이트는 주먹을 엎어(손등 위) 뻗음, 훅은 팔꿈치 90° · 주먹과 팔꿈치가 어깨 높이로 가로 호
  · 낫: 날이 안쪽 — 걸어서 당겨 벰
"""
import sys, os, json, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mrw_lib import Weapon, Clip, export, A

# 무기별: 종류 · 오른손/왼손 자리(geo 단위 · 자루 y) · 두 손
CFG = {
    'box_cutter': dict(cls='knife'), 'sashimi': dict(cls='knife'),
    'cleaver': dict(cls='chop'), 'machete': dict(cls='chop'),
    'claw_hammer': dict(cls='hammer', claw=True), 'pipe_wrench': dict(cls='hammer'),
    'frying_pan': dict(cls='pan'),
    'wood_club': dict(cls='baton'), 'pipe_club': dict(cls='baton'), 'riot_baton': dict(cls='baton'), 'expandable_baton': dict(cls='baton'),
    'sickle': dict(cls='sickle'),
    'boxing_gloves': dict(cls='gloves'),
    'fire_axe': dict(cls='heavy2', right_y=1.6, left_y=15.0, two=True),
    'sledgehammer': dict(cls='heavy2', right_y=1.5, left_y=15.5, two=True, slide=True),
    'shovel': dict(cls='heavy2', right_y=1.2, left_y=21.0, two=True),
    'road_sign': dict(cls='heavy2', right_y=-1.0, left_y=20.0, two=True),
    'wood_plank': dict(cls='heavy2', right_y=4.4, left_y=8.6, two=True, bat=True),
    'katana': dict(cls='katana', right_y=7.6, left_y=2.0, two=True),
    'pitchfork': dict(cls='pole', right_y=2.0, left_y=21.0, two=True),
    'wood_spear': dict(cls='pole', right_y=3.0, left_y=23.0, two=True, throw=True),
}

WID = sys.argv[1]
OUT = sys.argv[2] if len(sys.argv) > 2 else f'{A}/animations/melee/{WID}.animation.json'
cfg = CFG[WID]; CLS = cfg['cls']
W = Weapon(WID, cfg.get('right_y'), cfg.get('left_y'), cfg.get('two', False))
W.clamp_lo = {'katana': 25.0, 'pole': 12.0}.get(cfg['cls'], 50.0)
L, H, R, RH = W.LCD, W.LHIT, W.RCD, W.RHIT
SND = W.SND

# ------------------------------------------------------------------ 대기 자세 (오른손 화면 위치, 자루 방향, 때리는 면)
IDLE = {
    'knife': ((0.48, -0.48, 9.0), (-0.3, 0.35, 0.9), (-0.2, -0.9, 0.2)),        # 날 끝이 앞 · 조금 왼쪽, 날은 아래
    'chop': ((0.5, -0.5, 9.5), (-0.45, 0.88, 0.1), (-0.85, 0.0, 0.5)),        # 날이 위로 서고 왼쪽 앞 (옆면이 보임)
    'hammer': ((0.5, -0.52, 9.5), (-0.28, 0.93, 0.1), (-0.8, 0.0, 0.6)),
    'pan': ((0.48, -0.55, 9.5), (-0.3, 0.7, 0.55), (0.25, -0.45, 0.85)),      # 팬 바닥이 앞 아래 → 안쪽이 나를 봄
    'baton': ((0.5, -0.52, 9.5), (-0.3, 0.92, 0.15), (-0.8, 0.0, 0.6)),
    'sickle': ((0.5, -0.52, 9.0), (-0.25, 0.85, 0.45), (-0.2, -0.2, 0.95)),
    'heavy2': ((0.52, -0.85, 8.5), (-0.75, 0.42, 0.5), (-0.4, -0.3, 0.85)),  # 오른손 = 자루 끝 (아래 오른쪽), 머리 = 왼쪽 위
    'katana': ((0.18, -0.62, 10.0), (-0.12, 0.42, 0.9), (0.0, -0.9, 0.42)),   # 중단: 칼끝이 목 높이, 날은 아래
    'pole': ((0.72, -1.0, 6.0), (-0.3, 0.16, 0.94), (0, 1, 0)),             # 창끝이 앞
}
if cfg.get('bat'): IDLE['heavy2'] = ((0.5, -0.75, 8.0), (-0.2, 0.9, 0.35), (-0.5, 0.0, 0.85))


def idle_key(c, t, ease='smooth'):
    h, d, f = IDLE[CLS]; return c.wkey(t, h, d, f, ease)


def new(name, length):
    c = Clip(W, name, length); idle_key(c, 0, 'lin'); return c


def done(c, snd_clip=None):
    for t, s in W.old_sounds(snd_clip or c.name).items():
        if t <= c.length + 1e-6: c.sounds[t] = s
    return c.bake()


def shake(c, t_hit, s=1.0, side=1):
    c.cam(0, (0, 0, 0), 'lin').cam(t_hit * 0.55, (-0.6 * s, -0.4 * side * s, -0.3 * side * s)).cam(t_hit, (1.3 * s, 0.5 * side * s, 0.8 * side * s), 'snap')
    c.cam(min(c.length, t_hit + 0.14), (-0.3 * s, 0, 0)).cam(c.length, (0, 0, 0))


# ------------------------------------------------------------------ 공통: 대기 · 꺼내기 · 넣기 · 살펴보기
def static_idle():
    c = Clip(W, 'static_idle', 0.1, loop=True); idle_key(c, 0, 'lin'); idle_key(c, 0.1, 'lin'); return c.bake()


def draw():
    T = W.old_len('draw', 0.7); c = Clip(W, 'draw', T)
    h, d, f = IDLE[CLS]
    if W.two:
        c.wkey(0, (1.2, -1.45, 7.5), (0.6, 0.55, 0.55), f, 'lin')
        c.wkey(T * 0.45, (h[0] + 0.25, h[1] - 0.25, h[2] - 0.5), (d[0] + 0.35, d[1], d[2]), f, 'out')
        c.free('lefthand', 0, (-0.6, -1.5, 6.0), (0.2, 1, 0), 'lin').free('lefthand', T * 0.4, (-0.6, -1.5, 6.0), (0.2, 1, 0)).free('lefthand', T * 0.78, None, None, 'out')
    else:
        c.wkey(0, (1.1, -1.45, 7.0), (0.6, 0.3, 0.6), f, 'lin')
        c.wkey(T * 0.5, (h[0] + 0.12, h[1] - 0.15, h[2] - 0.3), (d[0] + 0.15, d[1], d[2]), f, 'out')
    idle_key(c, T)
    c.cam(0, (0, 0, 0), 'lin').cam(T * 0.5, (0.8, -0.4, -0.5)).cam(T * 0.85, (-0.2, 0, 0)).cam(T, (0, 0, 0))
    return done(c)


def put_away():
    T = W.old_len('put_away', 0.5); c = new('put_away', T)
    h, d, f = IDLE[CLS]
    if W.two:
        c.wkey(T, (1.2, -1.45, 7.5), (0.6, 0.55, 0.55), f, 'in')
        c.free('lefthand', 0.0, None, None, 'lin').free('lefthand', T * 0.3, None, None).free('lefthand', T, (-0.6, -1.5, 6.0), (0.2, 1, 0), 'in')
    else:
        c.wkey(T, (1.1, -1.45, 7.0), (0.6, 0.3, 0.6), f, 'in')
    return done(c)


def inspect():
    T = W.old_len('inspect', 3.0); c = new('inspect', T)
    h, d, f = IDLE[CLS]
    if W.two:
        c.wkey(T * 0.2, (0.42, -0.6, 8.5), (-0.85, 0.35, 0.4), (0.05, 0.25, -0.95), 'smooth')     # 눕혀 옆면
        c.wkey(T * 0.42, (0.44, -0.62, 8.5), (-0.82, 0.38, 0.42), (0.1, 0.35, -0.9))
        c.wkey(T * 0.58, (0.46, -0.64, 8.5), (-0.8, 0.4, 0.45), (0.0, -0.3, 0.95))                 # 돌려 반대 면
        c.wkey(T * 0.78, (0.46, -0.64, 8.5), (-0.78, 0.42, 0.45), (0.05, -0.35, 0.92))
    elif CLS == 'gloves':
        return gl_inspect()
    else:
        c.wkey(T * 0.18, (0.38, -0.48, 7.5), (-0.8, 0.4, 0.45), (-0.05, 0.25, -0.96), 'smooth')    # 눈앞에 눕혀 옆면
        c.wkey(T * 0.42, (0.4, -0.5, 7.5), (-0.78, 0.44, 0.45), (0.05, 0.35, -0.93))
        c.wkey(T * 0.56, (0.42, -0.52, 7.5), (-0.7, 0.5, 0.5), (0.85, 0.2, -0.45))                 # 손목을 돌려 반대 면
        c.wkey(T * 0.78, (0.42, -0.52, 7.5), (-0.68, 0.52, 0.5), (0.9, 0.1, -0.4))
    idle_key(c, T)
    c.cam(0, (0, 0, 0), 'lin').cam(T * 0.2, (0.5, 0.3, 0.2)).cam(T * 0.6, (0.3, 0.5, -0.2)).cam(T, (0, 0, 0))
    return done(c)


# ------------------------------------------------------------------ 한 손: 사선 (좌 · 우 번갈아) · 강공격
def one_hand_swing(name, side):
    """side 1 = 정사선 (오른 어깨 위 → 왼 허리 45°), −1 = 역사선 (왼 어깨 → 오른 허리)."""
    c = new(name, L); s = side
    if CLS == 'knife':                                                           # 칼: 가슴 높이 가로 베기 (15° 아래로)
        if s > 0:
            c.wkey(H * 0.5, (0.9, -0.12, 9.0), (0.55, 0.15, 0.82), 'n', 'out')
            c.wkey(H, (0.25, -0.32, 11.0), (-0.75, -0.12, 0.65), 'm', 'lin')
            c.wkey(H + 0.08, (-0.15, -0.45, 9.5), (-0.9, -0.2, 0.35), 'p', 'out')
        else:
            c.wkey(H * 0.5, (0.0, -0.12, 9.0), (-0.75, 0.15, 0.62), 'n', 'out')
            c.wkey(H, (0.45, -0.32, 11.0), (0.75, -0.12, 0.65), 'm', 'lin')
            c.wkey(H + 0.08, (0.9, -0.5, 9.5), (0.85, -0.2, 0.45), 'p', 'out')
    elif CLS == 'sickle':                                                        # 낫: 비스듬히 걸어 당겨 베기
        if s > 0:
            c.wkey(H * 0.5, (0.75, 0.1, 11.0), (-0.1, 0.8, 0.6), (-0.3, -0.3, 0.9), 'out')
            c.wkey(H, (0.35, -0.3, 9.0), (-0.45, 0.45, 0.77), (-0.6, -0.5, -0.6), 'lin')
            c.wkey(H + 0.1, (0.05, -0.55, 7.0), (-0.75, 0.3, 0.6), (-0.4, -0.3, -0.85), 'out')
        else:
            c.wkey(H * 0.5, (0.0, 0.05, 11.0), (-0.5, 0.65, 0.57), (0.3, -0.3, 0.9), 'out')
            c.wkey(H, (0.45, -0.3, 9.0), (0.25, 0.5, 0.83), (0.6, -0.5, -0.6), 'lin')
            c.wkey(H + 0.1, (0.8, -0.55, 7.0), (0.55, 0.35, 0.76), (0.4, -0.3, -0.85), 'out')
    elif CLS == 'pan':                                                           # 프라이팬: 바닥으로 가로 후려치기 (테니스 포핸드 · 백핸드)
        if s > 0:
            c.wkey(H * 0.5, (0.95, -0.05, 8.8), (0.6, 0.55, -0.55), 'n', 'out')
            c.wkey(H, (0.3, -0.25, 11.0), (-0.75, 0.2, 0.63), 'm', 'lin')
            c.wkey(H + 0.1, (-0.1, -0.5, 9.5), (-0.85, 0.0, 0.3), 'p', 'out')
        else:
            c.wkey(H * 0.5, (0.0, 0.0, 9.0), (-0.7, 0.55, -0.3), 'n', 'out')
            c.wkey(H, (0.45, -0.25, 11.0), (0.75, 0.2, 0.63), 'm', 'lin')
            c.wkey(H + 0.1, (0.85, -0.55, 9.5), (0.85, 0.0, 0.35), 'p', 'out')
    else:                                                                        # 칼 · 둔기 · 곤봉: 45° 사선 (팔꿈치 먼저 → 손목 스냅)
        if s > 0:
            c.wkey(H * 0.45, (0.72, 0.02, 9.5), (0.45, 0.65, -0.6), 'n', 'out')
            c.wkey(H * 0.8, (0.55, -0.1, 10.5), (0.15, 0.95, 0.25), 'm', 'lin')
            c.wkey(H, (0.3, -0.3, 11.0), (-0.8, -0.2, 0.56), 'm', 'lin')
            c.wkey(H + 0.1, (-0.05, -0.6, 10.0), (-0.8, -0.55, 0.2), 'p', 'out')
        else:
            c.wkey(H * 0.45, (0.1, 0.0, 9.5), (-0.7, 0.6, -0.4), 'n', 'out')
            c.wkey(H * 0.8, (0.28, -0.1, 10.5), (-0.3, 0.95, 0.1), 'm', 'lin')
            c.wkey(H, (0.5, -0.3, 11.0), (0.8, -0.2, 0.56), 'm', 'lin')
            c.wkey(H + 0.1, (0.8, -0.62, 10.0), (0.75, -0.55, 0.35), 'p', 'out')
    idle_key(c, L)
    shake(c, H, 1.0, s)
    return done(c)


def one_hand_heavy():
    c = new('melee_3', R); Hh = RH
    if CLS == 'knife':                                                           # 찌르기: 허리에서 날을 눕혀 앞으로
        c.wkey(Hh * 0.45, (0.72, -0.72, 7.2), (-0.05, 0.1, 1.0), (0, -1, 0.1), 'out')
        c.wkey(Hh * 0.85, (0.75, -0.75, 6.9), (-0.05, 0.1, 1.0), (0, -1, 0.1))
        c.wkey(Hh, (0.15, -0.28, 13.0), (-0.08, 0.05, 1.0), (0, -1, 0.05), 'lin')
        c.wkey(Hh + 0.08, (0.12, -0.26, 13.8), (-0.08, 0.05, 1.0), (0, -1, 0.05), 'out')
        c.wkey(Hh + 0.3, (0.4, -0.45, 10.0), (-0.25, 0.25, 0.94), (0, -1, 0.1))
    elif CLS == 'sickle':                                                        # 높이 걸고 아래로 크게 당김
        c.wkey(Hh * 0.55, (0.3, 0.45, 12.5), (-0.2, 0.95, 0.25), (0.0, 0.1, 1.0), 'out')
        c.wkey(Hh * 0.85, (0.32, 0.5, 12.8), (-0.2, 0.95, 0.2), (0.0, 0.1, 1.0))
        c.wkey(Hh, (0.45, -0.2, 9.0), (-0.3, 0.6, 0.74), (-0.1, -0.75, -0.65), 'lin')
        c.wkey(Hh + 0.15, (0.6, -0.65, 6.5), (-0.3, 0.45, 0.84), (-0.1, -0.6, -0.8), 'out')
    else:                                                                        # 머리 위에서 곧게 내려치기 (장도리 = 못뽑이 쪽)
        fm = '-' if cfg.get('claw') else ''
        c.wkey(Hh * 0.55, (0.8, 0.8, 8.0), (0.1, 0.55, -0.83), fm + 'n', 'out')
        c.wkey(Hh * 0.85, (0.82, 0.9, 7.8), (0.1, 0.47, -0.88), fm + 'n')
        c.wkey(Hh * 0.93, (0.45, 0.12, 10.5), (0.0, 0.95, 0.3), fm + 'm', 'lin')
        c.wkey(Hh, (0.3, -0.08, 11.5), (-0.12, -0.75, 0.65), fm + 'm', 'lin')
        c.wkey(Hh + 0.15, (0.3, -0.42, 11.0), (-0.12, -0.92, 0.37), fm + 'p', 'out')
    idle_key(c, R)
    c.cam(0, (0, 0, 0), 'lin').cam(Hh * 0.55, (-1.5, 0, 0)).cam(Hh, (2.4, 0.3, 0.5), 'snap').cam(min(R, Hh + 0.25), (-0.5, 0, 0)).cam(R, (0, 0, 0))
    return done(c)


# ------------------------------------------------------------------ 두 손 긴 무기 (오른손 = 자루 끝, 왼손 = 가운데)
def two_swing(name, side):
    c = new(name, L); s = side; LY = W.LY
    if s > 0:      # 오른 어깨 위로 들어 → 왼쪽 아래로 45° 사선
        c.wkey(H * 0.5, (0.6, -0.45, 10.0), (0.85, 0.35, -0.4), 'n', 'out')
        c.wkey(H * 0.82, (0.5, -0.45, 10.5), (0.3, 0.7, 0.65), 'm', 'lin')
        c.wkey(H, (0.35, -0.55, 10.5), (-0.8, -0.2, 0.56), 'm', 'lin')
        c.wkey(H + 0.12, (0.05, -0.82, 9.5), (-0.85, -0.45, 0.25), 'p', 'out')
    else:          # 왼 어깨 위로 → 오른쪽 아래로 역사선
        c.wkey(H * 0.5, (0.3, -0.45, 10.0), (-0.85, 0.35, -0.4), 'n', 'out')
        c.wkey(H * 0.82, (0.35, -0.45, 10.5), (-0.35, 0.7, 0.62), 'm', 'lin')
        c.wkey(H, (0.45, -0.55, 10.5), (0.75, -0.2, 0.62), 'm', 'lin')
        c.wkey(H + 0.12, (0.75, -0.82, 9.5), (0.8, -0.45, 0.35), 'p', 'out')
    if cfg.get('slide'):           # 오함마: 왼손이 맞는 순간 자루 끝 쪽으로 미끄러져 내려옴
        c.grip_y('lefthand', 0, LY, 'lin').grip_y('lefthand', H * 0.5, LY).grip_y('lefthand', H, W.RY + 4.0, 'in').grip_y('lefthand', L, LY)
    idle_key(c, L)
    shake(c, H, 1.2, s)
    return done(c)


def two_heavy():
    c = new('melee_3', R); Hh = RH; LY = W.LY
    c.wkey(Hh * 0.55, (0.7, 0.85, 7.5), (0.35, 0.6, -0.72), 'n', 'out')       # 머리 위로 크게 듦 (손 · 머리가 화면 위로 나감)
    c.wkey(Hh * 0.85, (0.72, 0.95, 7.2), (0.35, 0.55, -0.76), 'n')
    c.wkey(Hh * 0.94, (0.3, -0.2, 10.0), (0.1, 0.92, 0.38), 'm', 'lin')
    c.wkey(Hh, (0.28, -0.55, 10.2), (-0.05, -0.32, 0.95), 'm', 'lin')        # 앞 아래로 곧게
    c.wkey(Hh + 0.15, (0.28, -0.78, 9.6), (-0.05, -0.65, 0.76), 'p', 'out')
    if not cfg.get('bat'):          # 위 손(왼손)이 내려오며 끝 쪽 손과 가까워짐 (자루를 따라 미끄러짐)
        c.grip_y('lefthand', 0, LY, 'lin').grip_y('lefthand', Hh * 0.6, LY).grip_y('lefthand', Hh, W.RY + max(4.0, (LY - W.RY) * 0.35), 'in').grip_y('lefthand', R, LY)
    idle_key(c, R)
    c.cam(0, (0, 0, 0), 'lin').cam(Hh * 0.55, (-2.0, 0, 0)).cam(Hh, (3.0, 0.3, 0.6), 'snap').cam(min(R, Hh + 0.3), (-0.6, 0, 0)).cam(R, (0, 0, 0))
    return done(c)


# ------------------------------------------------------------------ 일본도
def katana_swing(name, side):
    c = new(name, L); s = side
    if s > 0:      # 袈裟: 오른 위 → 왼 아래
        c.wkey(H * 0.5, (0.4, 0.35, 8.5), (0.35, 0.6, -0.72), 'n', 'out')
        c.wkey(H, (0.08, -0.32, 11.5), (-0.75, -0.3, 0.6), 'm', 'lin')
        c.wkey(H + 0.1, (-0.15, -0.65, 9.5), (-0.8, -0.55, 0.25), 'p', 'out')
    else:          # 逆袈裟 위쪽: 왼 위 → 오른 아래
        c.wkey(H * 0.5, (-0.05, 0.32, 8.5), (-0.4, 0.6, -0.69), 'n', 'out')
        c.wkey(H, (0.25, -0.32, 11.5), (0.75, -0.3, 0.6), 'm', 'lin')
        c.wkey(H + 0.1, (0.45, -0.65, 9.5), (0.8, -0.55, 0.25), 'p', 'out')
    idle_key(c, L); shake(c, H, 0.9, s); return done(c)


def katana_heavy():
    c = new('melee_3', R); Hh = RH
    c.wkey(Hh * 0.55, (0.15, 0.85, 7.5), (0.05, 0.5, -0.86), 'n', 'out')          # 上段 (손이 화면 위로)
    c.wkey(Hh * 0.85, (0.15, 0.92, 7.3), (0.05, 0.42, -0.9), 'n')
    c.wkey(Hh, (0.12, -0.25, 11.5), (-0.08, -0.2, 0.97), 'm', 'lin')            # 끝이 가운데 조금 왼쪽 · 수평보다 조금 아래
    c.wkey(Hh + 0.12, (0.1, -0.42, 11.0), (-0.1, -0.42, 0.9), 'p', 'out')
    idle_key(c, R)
    c.cam(0, (0, 0, 0), 'lin').cam(Hh * 0.55, (-1.8, 0, 0)).cam(Hh, (2.6, 0.2, 0.3), 'snap').cam(min(R, Hh + 0.25), (-0.5, 0, 0)).cam(R, (0, 0, 0))
    return done(c)


# ------------------------------------------------------------------ 창 · 쇠스랑 (찌르기 · 던지기)
def pole_thrust(name, side):
    c = new(name, L); LY = W.LY; up = 0.0 if side > 0 else 0.12
    c.wkey(H * 0.55, (0.8, -1.1, 4.8), (-0.32, 0.16 + up, 0.93), (0, 1, 0), 'out')                 # 뒤로 당김
    c.wkey(H, (0.42, -0.62 + up * 0.5, 11.0), (-0.12, 0.06 + up, 0.99), (0, 1, 0), 'lin')        # 뒤 손이 밀어 앞으로
    c.wkey(H + 0.08, (0.4, -0.6 + up * 0.5, 11.6), (-0.12, 0.06 + up, 0.99), (0, 1, 0), 'out')
    c.grip_y('lefthand', 0, LY, 'lin').grip_y('lefthand', H * 0.55, LY + 2.5).grip_y('lefthand', H, LY - 5.0, 'lin').grip_y('lefthand', L, LY)
    idle_key(c, L)
    c.cam(0, (0, 0, 0), 'lin').cam(H * 0.55, (-0.4, 0, 0)).cam(H, (0.9, 0.2 * side, 0.2), 'snap').cam(L, (0, 0, 0))
    return done(c)


def pole_heavy():
    if cfg.get('throw'): return throw_ready()
    c = new('melee_3', R); Hh = RH; LY = W.LY
    c.wkey(Hh * 0.5, (0.85, -1.15, 4.4), (-0.34, 0.16, 0.93), (0, 1, 0), 'out')
    c.wkey(Hh * 0.85, (0.87, -1.17, 4.2), (-0.34, 0.16, 0.93), (0, 1, 0))
    c.wkey(Hh, (0.25, -0.45, 15.0), (-0.08, 0.05, 1.0), (0, 1, 0), 'lin')                        # 두 손이 만날 때까지 밀어 넣음
    c.wkey(Hh + 0.1, (0.23, -0.43, 15.8), (-0.08, 0.05, 1.0), (0, 1, 0), 'out')
    c.wkey(Hh + 0.32, (0.45, -0.7, 10.0), (-0.2, 0.1, 0.97), (0, 1, 0))
    c.grip_y('lefthand', 0, LY, 'lin').grip_y('lefthand', Hh * 0.85, LY + 3).grip_y('lefthand', Hh, W.RY + 5.0, 'lin').grip_y('lefthand', Hh + 0.32, W.RY + 9.0).grip_y('lefthand', R, LY)
    idle_key(c, R)
    c.cam(0, (0, 0, 0), 'lin').cam(Hh * 0.5, (-0.8, 0, 0)).cam(Hh, (1.6, 0.2, 0.3), 'snap').cam(R, (0, 0, 0))
    return done(c)


def throw_ready():
    """나무 창: 오른쪽을 누르는 동안 — 오른손이 자루 가운데(무게 중심)로 미끄러지며 어깨 위로 들고, 왼손은 놓고 앞을 가리킴 (놓으면 자바가 던짐)"""
    T = 3.0; c = new('melee_3', T); bal = W.Y1 * 0.45
    c.wkey(0.4, (0.62, 0.0, 9.5), (-0.1, 0.08, 1.0), (0, 1, 0), 'out')
    for k in range(1, 6): c.wkey(0.4 + k * 0.44, (0.63, 0.01 + 0.01 * (k % 2), 9.3 - 0.06 * k), (-0.1, 0.08, 1.0), (0, 1, 0))
    idle_key(c, T)
    c.grip_y('righthand', 0, W.RY, 'lin').grip_y('righthand', 0.35, bal).grip_y('righthand', 2.65, bal).grip_y('righthand', T, W.RY)
    c.free('lefthand', 0.0, None, None, 'lin').free('lefthand', 0.3, (-0.35, -0.3, 10.5), (0.3, 1, 0)).free('lefthand', 2.6, (-0.35, -0.3, 10.5), (0.3, 1, 0)).free('lefthand', T, None, None)
    c.cam(0, (0, 0, 0), 'lin').cam(0.4, (-1.0, 0, 0)).cam(2.6, (-1.0, 0, 0)).cam(T, (0, 0, 0))
    return done(c)


# ------------------------------------------------------------------ 권투 글러브: 두 주먹 (무기 뼈는 가만히, 손만 IK)
GR, GL = (0.38, -0.4, 14.0), (-0.28, -0.36, 15.0)                   # 가드: 턱 앞, 주먹 세움 (엄지 위)
UP = (0, 1, 0); PR, PL = (-1, 0.15, 0), (1, 0.15, 0)              # 엎은 주먹 (오른손 엄지 = 왼쪽, 왼손 엄지 = 오른쪽)


def gl_clip(name, T, loop=False):
    c = Clip(W, name, T, loop); c.wkey(0, (0.42, -0.42, 9.0), (0, 1, 0), (0, 0, 1), 'lin'); c.wkey(T, (0.42, -0.42, 9.0), (0, 1, 0), (0, 0, 1), 'lin')
    c.free('righthand', 0, GR, UP, 'lin').free('lefthand', 0, GL, UP, 'lin'); return c


def gl_idle():
    c = gl_clip('static_idle', 0.1, True); c.free('righthand', 0.1, GR, UP).free('lefthand', 0.1, GL, UP); return c.bake()


def gl_draw():
    T = W.old_len('draw', 0.7); c = gl_clip('draw', T)
    c.free('righthand', 0, (0.6, -1.4, 6), UP, 'lin').free('lefthand', 0, (-0.5, -1.4, 6), UP, 'lin')
    c.free('lefthand', T * 0.55, GL, UP, 'out').free('righthand', T * 0.45, (0.3, -0.6, 8), UP)
    c.free('righthand', T * 0.62, (0.05, -0.45, 13.0), UP, 'in').free('lefthand', T * 0.62, (-0.12, -0.46, 13.4), UP)      # 툭 맞부딪침
    c.free('righthand', T, GR, UP).free('lefthand', T, GL, UP)
    return done(c)


def gl_put():
    T = W.old_len('put_away', 0.5); c = gl_clip('put_away', T)
    c.free('righthand', T, (0.6, -1.4, 6), UP, 'in').free('lefthand', T, (-0.5, -1.4, 6), UP, 'in'); return done(c)


def gl_punch(name, hand):
    """잽(왼) · 스트레이트(오른): 주먹을 돌려 엎으며 곧게, 다른 손은 턱 가드"""
    c = gl_clip(name, L); hn = 'righthand' if hand == 'R' else 'lefthand'; on = 'lefthand' if hand == 'R' else 'righthand'
    g0, og = (GR, GL) if hand == 'R' else (GL, GR); pr = PR if hand == 'R' else PL
    tgt = (0.06, -0.24, 23.0) if hand == 'R' else (-0.05, -0.24, 22.5)
    c.free(hn, H * 0.4, (g0[0] * 1.05, g0[1] - 0.03, g0[2] - 0.5), UP, 'out')
    c.free(hn, H, tgt, pr, 'lin').free(hn, H + 0.05, tgt, pr, 'lin').free(hn, L, g0, UP, 'smooth')
    c.free(on, H, (og[0] * 0.9, og[1] + 0.03, og[2] - 0.6), UP, 'out').free(on, L, og, UP)
    sd = 1 if hand == 'R' else -1
    c.cam(0, (0, 0, 0), 'lin').cam(H, (0.8, 0.5 * sd, 0.6 * sd), 'snap').cam(L, (0, 0, 0))
    return done(c)


def gl_hook():
    """오른 훅: 팔꿈치 90°, 주먹 · 팔꿈치가 어깨 높이로 가로 호, 손바닥이 나를 봄"""
    c = gl_clip('melee_3', R); Hh = RH
    c.free('righthand', Hh * 0.5, (0.85, -0.32, 12.0), UP, 'out')
    c.free('righthand', Hh * 0.85, (0.62, -0.28, 15.0), UP, 'in')
    c.free('righthand', Hh, (0.0, -0.28, 17.0), UP, 'lin')
    c.free('righthand', Hh + 0.08, (-0.3, -0.32, 15.5), UP, 'out').free('righthand', R, GR, UP)
    c.free('lefthand', Hh, (-0.34, -0.44, 13.0), UP, 'out').free('lefthand', R, GL, UP)
    c.cam(0, (0, 0, 0), 'lin').cam(Hh * 0.5, (0, -2.0, -1.0)).cam(Hh, (1.0, 2.5, 1.5), 'snap').cam(R, (0, 0, 0))
    return done(c)


def gl_inspect():
    T = W.old_len('inspect', 2.6); c = gl_clip('inspect', T)
    c.free('righthand', 0.5, (0.22, -0.42, 13.0), (0, 0.4, 1), 'out').free('lefthand', 0.5, (-0.22, -0.42, 13.0), (0, 0.4, 1), 'out')
    for t in (1.3, 1.6):
        c.free('righthand', t - 0.12, (0.3, -0.4, 13.0), (0, 0.4, 1)).free('righthand', t, (0.12, -0.42, 13.0), (0, 0.4, 1), 'in').free('righthand', t + 0.12, (0.26, -0.41, 13.0), (0, 0.4, 1))
        c.free('lefthand', t - 0.12, (-0.3, -0.4, 13.0), (0, 0.4, 1)).free('lefthand', t, (-0.12, -0.42, 13.0), (0, 0.4, 1), 'in').free('lefthand', t + 0.12, (-0.26, -0.41, 13.0), (0, 0.4, 1))
    c.free('righthand', T, GR, UP).free('lefthand', T, GL, UP)
    return done(c)


# ------------------------------------------------------------------ 묶음
def ALL():
    if CLS == 'gloves':
        return [gl_idle(), gl_draw(), gl_put(), gl_punch('melee_1', 'L'), gl_punch('melee_2', 'R'), gl_hook(), gl_inspect()]
    if CLS in ('heavy2',): sw, hv = two_swing, two_heavy
    elif CLS == 'katana': sw, hv = katana_swing, katana_heavy
    elif CLS == 'pole': sw, hv = pole_thrust, pole_heavy
    else: sw, hv = one_hand_swing, one_hand_heavy
    out = [static_idle(), draw(), put_away(), sw('melee_1', 1), sw('melee_2', -1), hv(), inspect()]
    if not W.two:                                  # 한 손 무기: 왼팔은 안 보이게 (예전과 같이)
        for c in out:
            c.hands['lefthand'].scale = (0, 0, 0)
    return out


def merge_old(clips):
    """예전 동작에만 있는 뼈(삼단봉 마디 등)는 그대로 옮김"""
    keep = {'root', 'righthand', 'lefthand', 'camera'}
    res = {}
    for c in clips:
        e = c.export(); old = W.old.get(c.name, {}).get('bones', {})
        for b, ch in old.items():
            if b not in keep and b not in e['bones']: e['bones'][b] = ch
        res[c.name] = e
    return res


if __name__ == '__main__':
    clips = ALL()
    anims = merge_old(clips)
    for k in ('idle', 'run_start', 'run', 'run_hold', 'run_end', 'walk_forward', 'walk_sideway', 'walk_backward'):
        if k in W.old: anims[k] = W.old[k]
    json.dump({'format_version': '1.8.0', 'animations': anims}, open(OUT, 'w'), indent=1)
    print(WID, ' · '.join(c.report() for c in clips if c.name in ('melee_1', 'melee_3')))

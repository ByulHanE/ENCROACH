"""인터체인지 오브젝트 (v10 · 12/13): 허용목록 v10 에 새로 생긴 것 2종.
- 유리 진열 카운터(권총·탄약) 2×2×2 · KIBA ARMS — 네 면 유리(셰이더 투과) · 안에 권총 · 탄약 상자 · 상판 유리 · 철 테두리
- 경품 카운터 1×3×2 · ARENA — 앞(서쪽 = 손님) 유리판 안 경품 · 상판 · 뒤 선반 인형 · 'PRIZES' 판"""
import random
from ic_core import *
from ic_objs_a import B


def gun_counter():
    m = Model('ic_gun_counter', '유리 진열 카운터 (권총 · 탄약)', (2, 2, 2), '네 면 유리(셰이더 투과) · 안 2단: 권총 4 · 탄약 상자 · 탄창 · 검은 철 테두리 · 밑 서랍장 · 가격표 — 상표 없음', seed=206)
    W, D, H = 2 * B, 2 * B, 2 * B
    R = random.Random(206)
    frame = metal((46, 48, 52), 6, False)
    base = paint(C("2b2c30"), 0.06)
    m.box('base', (1, 0, 1), (W - 1, 10, D - 1), base)                                     # 밑 서랍장
    for i, z in enumerate((4, 18)):
        for x in (3, 17):
            m.box('drawer%d_%d' % (i, x), (x, 2, -0.2 + 1), (x + 12, 8, 1.2), paint(C("3a3b40"), 0.05))
            m.box('knob%d_%d' % (i, x), (x + 5, 4.6, 0.4), (x + 7, 5.4, 1), metal((190, 190, 194)))
    for x in (1, W - 2):                                                                  # 네 모서리 철 기둥
        for z in (1, D - 2):
            m.box('post%d_%d' % (x, z), (x, 10, z), (x + 1, H - 1, z + 1), frame)
    g = glass((205, 228, 232), 70)
    m.box('glN', (2, 10, 1.2), (W - 2, H - 1.2, 1.8), g); m.box('glS', (2, 10, D - 1.8), (W - 2, H - 1.2, D - 1.2), g)
    m.box('glW', (1.2, 10, 2), (1.8, H - 1.2, D - 2), g); m.box('glE', (W - 1.8, 10, 2), (W - 1.2, H - 1.2, D - 2), g)
    m.box('top', (1, H - 1.2, 1), (W - 1, H, D - 1), glass((215, 232, 236), 130))
    m.box('topfrN', (1, H - 1.2, 1), (W - 1, H, 2), frame); m.box('topfrS', (1, H - 1.2, D - 2), (W - 1, H, D - 1), frame)
    m.box('felt1', (2, 10, 2), (W - 2, 10.6, D - 2), flat((40, 70, 52), 4))                # 아래 단 (초록 천)
    m.box('shelf2', (2, 19, 2), (W - 2, 19.6, D - 2), glass((215, 232, 236), 150))         # 위 단 (유리)
    dark = flat((28, 28, 30), 3); grip = flat((60, 44, 32), 4)
    for k, (x, z, y) in enumerate(((5, 6, 10.6), (17, 6, 10.6), (5, 20, 19.6), (17, 20, 19.6))):   # 권총 (옆으로 누움)
        m.box('slide%d' % k, (x, y, z), (x + 9, y + 1.2, z + 2.2), dark)
        m.box('bar%d' % k, (x - 1.5, y, z + 0.6), (x, y + 0.8, z + 1.6), dark)
        m.box('grip%d' % k, (x + 6, y, z + 2.2), (x + 8.5, y + 1, z + 6), grip)
        m.box('tag%d' % k, (x + 1, y, z + 6.5), (x + 4, y + 0.3, z + 8), flat((236, 232, 214)))
    for k in range(5):                                                                    # 탄약 상자 · 탄창
        x = 4 + k * 5.2; z = 13 if k % 2 else 25
        col = R.choice([C("3d5a3a"), C("8a6a2a"), C("6a2a22")])
        m.box('ammo%d' % k, (x, 10.6, z), (x + 4, 13.4, z + 3), flat(col, 5))
        m.box('ammol%d' % k, (x + 0.6, 12.4, z - 0.1), (x + 3.4, 13.2, z), flat((220, 214, 190)))
    for k in range(3):
        m.box('mag%d' % k, (8 + k * 6, 19.6, 13), (9.4 + k * 6, 20.2, 18), dark)
    m.box('price', (12, H, 13), (20, H + 0.3, 19), deco(flat((240, 236, 220)), lambda im, w, h, f, R: text_on(im, '$', (40, 40, 40)) if f == 'up' else None))
    return m


def prize_counter():
    m = Model('ic_prize_counter', '경품 카운터', (1, 3, 2), '앞(서쪽 = 손님) 유리판 안 경품(인형 · 사탕 통 · 장난감) · 나무 상판 · 뒤 낮은 선반 인형 · PRIZES 판', seed=207)
    W, D, H = 1 * B, 3 * B, 2 * B
    R = random.Random(207)
    body = paint(C("6a2f86"), 0.06)                                                       # 보라 (오락실)
    m.box('base', (4, 0, 0), (W, 3, D), paint(C("2a2a2e")))
    m.box('back', (10, 3, 0), (W, 15, D), body)
    m.box('sideN', (2, 0, 0), (W, 15, 1), body); m.box('sideS', (2, 0, D - 1), (W, 15, D), body)
    m.box('glassF', (2, 3, 1), (2.6, 15, D - 1), glass((205, 228, 232), 80))
    m.box('shelf', (3, 8, 1), (10, 8.6, D - 1), glass((215, 232, 236), 140))
    for k in range(9):                                                                    # 경품 (작은 인형 · 사탕 통 · 장난감)
        z = 2.5 + k * 5; y = 8.6 if k % 2 else 3
        col = R.choice([C("f1c40f"), C("e74c3c"), C("3498db"), C("2ecc71"), C("ecf0f1"), C("f39c12")])
        if k % 3 == 0:
            m.box('bear%d' % k, (4, y, z), (8, y + 3, z + 3.5), flat(col, 5)); m.box('bearh%d' % k, (4.5, y + 3, z + 0.5), (7.5, y + 5.4, z + 3), flat(col, 5))
        elif k % 3 == 1:
            m.box('jar%d' % k, (4.5, y, z), (7.5, y + 4, z + 3), glass((230, 236, 238), 110)); m.box('candy%d' % k, (5, y + 0.2, z + 0.5), (7, y + 2.6, z + 2.5), flat(col, 8))
        else:
            m.box('toy%d' % k, (4, y, z), (8, y + 2.2, z + 3.6), flat(col, 4))
    m.box('top', (1, 15, 0), (W, 16.5, D), wood((150, 104, 62), 6, 'z'))
    m.box('bell', (5, 16.5, 22), (8, 18, 25), metal((210, 190, 80)))
    m.box('sign', (12, 16.5, 6), (13, 26, 42), deco(flat((250, 214, 40)), lambda im, w, h, f, R: text_on(im, 'PRIZES', (106, 47, 134)) if f == 'west' else None))
    return m


OBJS = [(206, gun_counter), (207, prize_counter)]

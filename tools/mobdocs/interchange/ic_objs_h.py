"""인터체인지 오브젝트 (v13 · 12/14): 허용목록 v13 에 새로 생긴 것 · 층고가 바뀐 계단.
- 에스컬레이터 1층↔2층 높이 6 (10×3) · 에스컬레이터 1층↔주차장 높이 4 (앞으로 내려감) · 계단 1층↔2층 6×4 높이 6 (되돌아 오름)
- 노란 3인 소파 6×2×1 · 금고 2×2×2 · 내부 철창문 3×1×4 · 세이프룸 잠금 해제 스위치 1×1×2 · 경보 스위치 1×1×2
스위치 · 철창문 · 금고는 모양만 (작동 방식은 목록에 정해진 것이 없음 — 작업보고 질문)"""
import random
from ic_core import *
from ic_objs_a import B, escalator
from ic_objs_b import dots


def esc6(): return escalator('ic_escalator6', '에스컬레이터 1층↔2층 (멈춤 · 높이 6)', 6, False, 220)
def esc_down4(): return escalator('ic_escalator_down4', '에스컬레이터 1층↔주차장 (멈춤 · 앞으로 내려감 · 높이 4)', 4, True, 221)


def stairs6():
    """6×4 · 높이 6 · 앞(북) 반쪽 = 1단 (서 → 동으로 오름, 3칸), 동쪽 끝 층계참, 뒤(남) 반쪽 = 2단 (동 → 서로 오름) · 윗층 나가는 곳 = 서쪽 끝"""
    m = Model('ic_stairs6', '계단 1층↔2층 (되돌아 오름 · 높이 6)', (6, 4, 6), '두 단 되돌아 오름 · 단 높이 8px · 가운데 벽 · 노란 미끄럼 방지 띠 · 손잡이', seed=222)
    W, D, H = 6 * B, 4 * B, 6 * B
    con = concrete((168, 168, 162))
    edge = deco(concrete((168, 168, 162)), lambda im, w, h, f, R: [im.putpixel((0, y), (230, 190, 40, 255)) for y in range(h)] if f == 'up' else None)
    half = H / 2; steps = int(half / 8); land = 16; run = (W - land - 4) / steps
    for i in range(steps):
        x0 = 4 + i * run
        m.box('a%d' % i, (x0, 0, 0), (x0 + run, (i + 1) * 8, D / 2 - 1), per_face(con, up=edge))          # 1단 (앞 반쪽, 동쪽으로 오름)
        x1 = W - land - i * run
        m.box('b%d' % i, (x1 - run, half, D / 2 + 1), (x1, half + (i + 1) * 8, D), per_face(con, up=edge))  # 2단 (뒤 반쪽, 서쪽으로 오름)
        m.box('bs%d' % i, (x1 - run, 0, D / 2 + 1), (x1, half, D), concrete((150, 150, 146)))               # 2단 밑 막음
    m.box('landing', (W - land, 0, 0), (W, half, D), con)
    m.box('wall_mid', (4, 0, D / 2 - 1), (W - land, H - 8, D / 2 + 1), concrete((150, 150, 146)))
    rail = paint(C("e3b21c"), 0.1)
    for i in range(steps):
        x0 = 4 + i * run
        m.box('hra%d' % i, (x0, (i + 1) * 8 + 13, 0.4), (x0 + run, (i + 1) * 8 + 14.5, 1.8), rail)
        x1 = W - land - i * run
        m.box('hrb%d' % i, (x1 - run, half + (i + 1) * 8 + 13, D - 1.8), (x1, half + (i + 1) * 8 + 14.5, D - 0.4), rail)
    for x in (4, W - land):
        m.box('post%d' % x, (x, 0, 0.4), (x + 1.2, 22, 1.8), metal((60, 62, 66), 6))
    m.box('arrow', (W - 2, half + 2, D / 2 - 6), (W - 1.4, half + 10, D / 2 + 6), deco(flat((40, 120, 60)), lambda im, w, h, f, R: text_on(im, '2F', (240, 240, 240)) if f == 'east' else None))
    return m


def yellow_sofa():
    m = Model('ic_yellow_sofa', '노란 3인 소파', (6, 2, 1), '나무 다리 · 받침 · 앉는 방석 3 · 등 방석 3 · 팔걸이 2 · 해진 자국 · 먼지', seed=223)
    W, D = 6 * B, 2 * B
    yel = deco(fabric(C("d9b52a")), dots((170, 140, 40), 8))
    m.box('base', (2, 2, 4), (W - 2, 7, D - 2), yel)
    sw = (W - 16) / 3
    for k in range(3):
        m.box('seat%d' % k, (8 + k * sw, 7, 4), (8 + (k + 1) * sw - 0.6, 10, D - 10), yel)
        m.box('back%d' % k, (8 + k * sw, 7, D - 10), (8 + (k + 1) * sw - 0.6, 16, D - 4), yel)
    m.box('backframe', (2, 2, D - 4), (W - 2, 16, D - 1), yel)
    for x0 in (2, W - 8): m.box('arm%d' % x0, (x0, 2, 4), (x0 + 6, 13, D - 1), yel)
    for x, z in ((3, 5), (W - 5, 5), (3, D - 4), (W - 5, D - 4)): m.box('foot%d%d' % (x, z), (x, 0, z), (x + 2, 2, z + 2), wood(C("3a2a1a")))
    m.box('tear', (40, 10, 9), (47, 10.2, 14), flat((230, 220, 190)))
    m.box('dust', (66, 10, 6), (78, 10.15, 18), flat((150, 140, 110), 4, 150))
    return m


def safe():
    m = Model('ic_safe_logistics', '금고 (Logistics · 열쇠)', (2, 2, 2), '두꺼운 강철 몸통 · 앞문 경첩 · 다이얼 · 손잡이 · 열쇠 구멍 · 받침', seed=224)
    W, D, H = 2 * B, 2 * B, 2 * B
    body = paint(C("3c4248"), 0.1, rust=(120, 70, 40))
    m.box('plinth', (1, 0, 1), (W - 1, 2, D - 1), flat((30, 30, 32)))
    m.box('body', (1, 2, 2), (W - 1, H - 1, D - 1), body)
    m.box('door', (3, 4, 1), (W - 3, H - 3, 2), paint(C("4a5158"), 0.06))
    for y in (8, H - 9): m.box('hinge%d' % y, (W - 3.5, y, 0.6), (W - 2, y + 4, 1.2), metal((120, 122, 126)))
    m.cyl_y('dial', 12, 0.6, 18, 19, 3, metal((200, 200, 196)))
    m.box('dialface', (9, 15, 0.4), (15, 21, 1), deco(flat((210, 208, 200)), lambda im, w, h, f, R: [im.putpixel((w // 2, y), (30, 30, 30, 255)) for y in range(h // 2)] if f == 'north' else None))
    m.box('handle', (18, 12, 0), (26, 13.5, 1), metal((190, 190, 194)))
    m.box('handle_a', (18, 12, 0.4), (19.4, 13.5, 1), metal((190, 190, 194)))
    m.box('keyhole', (21, 18, 0.6), (22.4, 20.4, 1), flat((10, 10, 12)))
    m.box('top', (1, H - 1, 2), (W - 1, H, D - 1), paint(C("353a40"), 0.08))
    return m


def inner_gate():
    m = Model('ic_inner_gate', '내부 철창문 (inner 열쇠)', (3, 1, 4), '각진 철 문틀 · 세로 철봉 · 가로 띠 2 · 자물쇠 상자 · 경첩 · 경고 띠', seed=225)
    W, D, H = 3 * B, 1 * B, 4 * B
    st = metal((70, 72, 76), 8, False)
    z0, z1 = D / 2 - 1.5, D / 2 + 1.5
    m.box('frameL', (0, 0, z0), (2, H, z1), st); m.box('frameR', (W - 2, 0, z0), (W, H, z1), st)
    m.box('frameT', (0, H - 2, z0), (W, H, z1), st); m.box('sill', (0, 0, z0), (W, 1, z1), st)
    for i in range(11):
        x = 4 + i * 4
        m.box('bar%d' % i, (x, 1, D / 2 - 0.6), (x + 1.2, H - 2, D / 2 + 0.6), metal((96, 98, 102), 6))
    for y in (16, 44):
        m.box('band%d' % y, (2, y, D / 2 - 1), (W - 2, y + 2, D / 2 + 1), st)
    m.box('lock', (W - 9, 26, z0 - 1.5), (W - 3, 34, z1 + 1.5), paint(C("2b2d30"), 0.08))
    m.box('keyhole', (W - 6.6, 29, z0 - 1.6), (W - 5.4, 31.6, z0 - 1.5), flat((200, 170, 60)))
    for y in (6, H - 10): m.box('hinge%d' % y, (0.5, y, z0 - 1), (2.5, y + 4, z1 + 1), metal((120, 122, 126)))
    m.box('tape', (2, 60, z0 - 0.2), (W - 2, 61.5, z0), deco(flat((230, 190, 40)), lambda im, w, h, f, R: [im.putpixel((x, yy), (20, 20, 20, 255)) for x in range(w) for yy in range(h) if (x // 2) % 2] if f == 'north' else None))
    return m


def _switch_post(m, top_col):
    W = D = B
    m.box('foot', (4, 0, 4), (12, 1, 12), flat((40, 40, 42)))
    m.box('post', (7, 1, 7), (9, 18, 9), metal((90, 92, 96), 6))
    m.box('box', (3, 18, 5), (13, 30, 11), paint(C("6e7378"), 0.08))
    m.box('cover', (3.5, 28, 4.4), (12.5, 29.5, 5), paint(top_col, 0.05))
    return m


def unlock_switch():
    m = Model('ic_safeexit_switch', '★ 세이프룸 탈출 잠금 해제 스위치 (2층)', (1, 1, 2), '기둥 위 회색 스위치 상자 · 위로 젖히는 손잡이 · 노랑·검정 경고 띠 · 작은 표시등', seed=226)
    _switch_post(m, C("e3b21c"))
    m.box('lever_base', (6, 22, 4.4), (10, 25, 5), flat((30, 30, 32)))
    m.box('lever', (7.4, 25, 3.4), (8.6, 31, 4.6), metal((190, 190, 194)))
    m.box('knob', (7, 30.5, 3), (9, 32, 5), flat((200, 40, 30)))
    m.box('lamp', (10.5, 26, 4.6), (12, 27.5, 5), flat((60, 200, 90)))
    m.box('hazard', (3, 19, 4.6), (13, 21, 5), deco(flat((230, 190, 40)), lambda im, w, h, f, R: [im.putpixel((x, y), (20, 20, 20, 255)) for x in range(w) for y in range(h) if ((x + y) // 2) % 2] if f == 'north' else None))
    return m


def alarm_switch():
    m = Model('ic_alarm_switch', '경보 스위치 (KIBA 외)', (1, 1, 2), '기둥 위 회색 상자 · 빨간 누름 버튼 · 투명 덮개 · 작은 벨', seed=227)
    _switch_post(m, C("c0392b"))
    m.box('btn_ring', (5.5, 21, 4.4), (10.5, 26, 5), flat((40, 40, 42)))
    m.box('btn', (6.5, 22, 3.6), (9.5, 25, 4.4), flat((210, 40, 30)))
    m.box('cover_gl', (5, 20.5, 3), (11, 26.5, 3.6), glass((220, 230, 235), 90))
    m.cyl_y('bell', 8, 8, 30, 32.5, 2.4, metal((210, 190, 80)))
    return m


def _logo(key, title, n, h, bg, fg, txt, seed, frame=(200, 202, 206)):
    m = Model(key, title, (n, 1, h), '로고 판 · 은색 테두리 · 글씨 (실제 브랜드명 — 사용자 결정) · 뒤 철골 받침', seed=seed)
    W, H = n * B, h * B
    m.box('back', (0, 1, 6), (W, H - 1, 10), metal((90, 92, 96), 6))
    m.box('board', (0.5, 1.5, 4), (W - 0.5, H - 1.5, 6), deco(flat(bg, 3), lambda im, w, h_, f, R: text_on(im, txt, fg) if f == 'north' else None))
    m.box('frT', (0, H - 1.5, 3.6), (W, H - 0.5, 6.4), metal(frame, 4)); m.box('frB', (0, 0.5, 3.6), (W, 1.5, 6.4), metal(frame, 4))
    m.box('frL', (0, 0.5, 3.6), (1, H - 0.5, 6.4), metal(frame, 4)); m.box('frR', (W - 1, 0.5, 3.6), (W, H - 0.5, 6.4), metal(frame, 4))
    return m

def logo_idea(): return _logo('ic_logo_idea', 'IDEA 로고 (유리 탑 꼭대기)', 7, 3, (242, 210, 26), (30, 70, 160), 'IDEA', 230)
def logo_ultra(): return _logo('ic_logo_ultra', 'ULTRA 로고 (정문 탑 꼭대기)', 8, 3, (245, 245, 242), (217, 52, 43), 'ULTRA', 231)
def logo_oli(): return _logo('ic_logo_oli', 'OLI 로고 (외벽 위쪽)', 7, 5, (235, 238, 236), (46, 158, 62), 'OLI', 232)


OBJS = [(220, esc6), (221, esc_down4), (222, stairs6), (223, yellow_sofa), (224, safe), (225, inner_gate), (226, unlock_switch), (227, alarm_switch), (230, logo_idea), (231, logo_ultra), (232, logo_oli)]

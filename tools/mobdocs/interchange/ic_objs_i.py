"""인터체인지 오브젝트 (v13.7 · 12/19): 실제 게임 화면 확인(사진 001~029)에서 나온 새 모델.
- 정문 홀 긴 에스컬레이터 (멈춤 · 걸어 오름 · 높이 6): IDEA 14칸 · ULTRA 18칸 · OLI 20칸 (사용자 걸음 수 실측)
- 회전문 3×3 (높이 3): 정문 유리 탑 땅 높이 2개씩 · 유리 날개 · 위 철제 덮개 (유리·얇은 틀은 판정 없음 → 지나갈 수 있음)
- 엘리베이터 2대 벽면 6×1 (높이 4): IDEA 홀 옆 (사진) · 철문 2 · 층 표시 · 호출 버튼 (모양만)"""
from ic_core import *
from ic_objs_a import B


def escalator_long(key, title, L, hb, seed):
    """앞(북)으로 올라감 · 3칸 폭 · 길이 L칸 · 높이 hb칸 (ic_objs_a.escalator 와 같은 꾸밈, 길이만 늘림)"""
    m = Model(key, title, (3, L, hb), '단 %d개 · 콤 판 · 유리 난간 · 검은 손잡이 · 옆 덮개 · 길이 %d칸' % (hb * 2, L), seed=seed)
    W, D, H = 3 * B, L * B, hb * B
    step_m = deco(metal((120, 124, 128), 6, False), lambda im, w, h, f, R: [im.putpixel((x, y), (70, 72, 76, 255)) for x in range(0, w, 2) for y in range(h)] if f == 'up' else None)
    nst = hb * 2; land = 16; run = (D - 2 * land) / nst
    m.box('land_bot', (4, 0, D - land), (W - 4, 1, D), deco(metal((150, 152, 150)), lambda im, w, h, f, R: [im.putpixel((x, 1), (230, 190, 40, 255)) for x in range(w)] if f == 'up' else None))
    for i in range(nst):
        z1 = D - land - i * run; z0 = z1 - run
        m.box('st%d' % i, (4, 0 if i == 0 else i * 8, z0), (W - 4, (i + 1) * 8, z1),
              per_face(metal((96, 98, 104)), up=step_m, north=deco(metal((80, 82, 86)), lambda im, w, h, f, R: [im.putpixel((x, 0), (230, 190, 40, 255)) for x in range(w)])))
    m.box('land_top', (4, H - 1, 0), (W - 4, H, land), metal((150, 152, 150)))
    m.box('land_top_base', (4, 0, 0), (W - 4, H - 1, land), metal((96, 98, 104)))
    skirt = metal((196, 198, 202), 8)
    for side, x0 in (('W', 0), ('E', W - 4)):
        for i in range(nst):
            z1 = D - land - i * run; z0 = z1 - run
            y_top = (i + 1) * 8 + 4
            m.box('sk%s%d' % (side, i), (x0, 0, z0), (x0 + 4, y_top, z1), skirt)
            m.box('gl%s%d' % (side, i), (x0 + 1.5, y_top, z0), (x0 + 2.5, y_top + 14, z1), glass((190, 220, 228), 80))
            m.box('hr%s%d' % (side, i), (x0 + 0.5, y_top + 14, z0), (x0 + 3.5, y_top + 16, z1), flat((22, 22, 24), 3))
        m.box('newelB%s' % side, (x0, 0, D - land), (x0 + 4, 18, D), skirt)
        m.box('newelBh%s' % side, (x0 + 0.5, 18, D - land), (x0 + 3.5, 20, D), flat((22, 22, 24), 3))
        m.box('newelT%s' % side, (x0, 0, 0), (x0 + 4, H + 16, land), skirt)
        m.box('newelTh%s' % side, (x0 + 0.5, H + 16, 0), (x0 + 3.5, H + 18, land), flat((22, 22, 24), 3))
    m.box('stop_sign', (W / 2 - 5, 1, D - 1), (W / 2 + 5, 5, D), deco(flat((200, 40, 30)), lambda im, w, h, f, R: text_on(im, 'STOP', (255, 255, 255)) if f == 'south' else None))
    return m


def esc14(): return escalator_long('ic_escalator_l14', '에스컬레이터 정문 홀 (멈춤 · 높이 6 · 길이 14 · IDEA)', 14, 6, 240)
def esc18(): return escalator_long('ic_escalator_l18', '에스컬레이터 정문 홀 (멈춤 · 높이 6 · 길이 18 · ULTRA)', 18, 6, 241)
def esc20(): return escalator_long('ic_escalator_l20', '에스컬레이터 정문 홀 (멈춤 · 높이 6 · 길이 20 · OLI)', 20, 6, 242)


def revolving_door():
    """3×3 · 높이 3 · 지나가는 방향 = 북↔남 (앞 = 북). 양옆(동·서) 둥근 유리 벽 · 가운데 기둥 · 유리 날개 4장(X자로 멈춤) · 위 철제 원통 덮개.
    판정: 유리(반투명) · 1.5px 보다 얇은 틀은 판정 없음 → 사람이 지나감. 덮개는 높이 2.5칸 위."""
    m = Model('ic_revolving_door', '회전문 (멈춤 · 유리 날개 4장)', (3, 3, 3), '둥근 유리 벽 양옆 · 가운데 기둥 · 유리 날개 X자 · 위 철제 덮개 · 바닥 원판 · 손잡이 막대', seed=243)
    W = 3 * B; c = W / 2
    steel = metal((70, 74, 80), 8)
    gl = glass((175, 210, 220), 90)
    m.box('floor', (2, 0, 2), (W - 2, 0.8, W - 2), deco(metal((150, 152, 150)), lambda im, w, h, f, R: [im.putpixel((x, y), (110, 112, 116, 255)) for x in range(w) for y in range(h) if (x + y) % 6 == 0] if f == 'up' else None))
    m.cyl_y('canopy', c, c, 40, 48, 23.5, steel)
    m.box('canopy_band', (1, 38, 1), (W - 1, 40, W - 1), flat((40, 42, 46), 3))
    for side, x0 in (('W', 1), ('E', W - 2.2)):                         # 둥근 유리 벽 (상자 3개로 둥글게)
        m.box('wall%s_a' % side, (x0, 0.8, 12), (x0 + 1.2, 38, W - 12), gl)
        inner = 4.5 if side == 'W' else W - 5.7
        m.box('wall%s_b' % side, (inner, 0.8, 6), (inner + 1.2, 38, 12), gl)
        m.box('wall%s_c' % side, (inner, 0.8, W - 12), (inner + 1.2, 38, W - 6), gl)
        for zz in (6, W - 7.2):                                          # 문 틀 (얇음)
            m.box('frame%s%d' % (side, zz), (inner, 0.8, zz), (inner + 1.2, 38, zz + 1.2), steel)
    m.box('post', (c - 0.7, 0.8, c - 0.7), (c + 0.7, 38, c + 0.7), steel)
    for k, (sx, sz) in enumerate(((1, 1), (1, -1), (-1, 1), (-1, -1))):  # 날개 X자 (작은 유리판을 계단식으로)
        for t in range(1, 8):
            x = c + sx * t * 2.6; z = c + sz * t * 2.6
            m.box('wing%d_%d' % (k, t), (min(x, x - sx * 2.6), 1.5, min(z, z - sz * 2.6)), (max(x, x - sx * 2.6), 36, max(z, z - sz * 2.6)), gl)
        hx, hz = c + sx * 10, c + sz * 10
        m.box('bar%d' % k, (hx - 0.6, 14, hz - 0.6), (hx + 0.6, 16, hz + 0.6), metal((190, 192, 196), 6))
    return m


def elevator_pair():
    """6×1 · 높이 4 · 앞 = 북. 벽에 붙는 엘리베이터 2대: 돌 판 벽 · 철문 2쌍(가운데 틈) · 문틀 · 위 층 표시(빨간 숫자) · 문 사이 호출 버튼."""
    m = Model('ic_elevator_pair', '엘리베이터 2대 (벽 · 멈춤)', (6, 1, 4), '돌 판 벽 · 철문 2쌍 · 문틀 · 위 층 표시 · 호출 버튼 · 모양만 (움직이지 않음)', seed=244)
    W, D, H = 6 * B, B, 4 * B
    stone = deco(concrete((176, 172, 164), 6), lambda im, w, h, f, R: [im.putpixel((x, y), (150, 146, 138, 255)) for x in range(w) for y in range(0, h, 16)] if f == 'north' else None)
    m.box('wall', (0, 0, 8), (W, H, D), stone)
    door = deco(metal((168, 172, 176), 12), lambda im, w, h, f, R: [im.putpixel((w // 2, y), (60, 62, 66, 255)) for y in range(h)] if f == 'north' else None)
    frame = metal((90, 94, 100), 6)
    for k, x0 in enumerate((10, 54)):
        m.box('door%d' % k, (x0, 0, 7), (x0 + 32, 40, 8), door)
        m.box('frL%d' % k, (x0 - 2, 0, 6), (x0, 42, 8), frame)
        m.box('frR%d' % k, (x0 + 32, 0, 6), (x0 + 34, 42, 8), frame)
        m.box('frT%d' % k, (x0 - 2, 40, 6), (x0 + 34, 42, 8), frame)
        m.box('ind%d' % k, (x0 + 10, 46, 7), (x0 + 22, 52, 8), deco(glow((200, 30, 20)), lambda im, w, h, f, R, n=k: text_on(im, '1', (255, 220, 200)) if f == 'north' else None))
        m.box('sill%d' % k, (x0, 0, 4), (x0 + 32, 0.8, 8), metal((120, 122, 126), 4))
    m.box('call_plate', (46, 18, 7), (50, 26, 8), metal((190, 192, 196), 6))
    m.box('call_up', (47, 22, 6.6), (49, 24, 7), glow((240, 220, 120)))
    m.box('call_dn', (47, 19.5, 6.6), (49, 21.5, 7), glow((240, 220, 120)))
    return m


def esc7():
    from ic_objs_a import escalator
    return escalator('ic_escalator7', '에스컬레이터 높이 7 (주차장↔1층 · 정문 홀 · 멈춤)', 7, False, 245)   # v14: 주차장 6칸 + 바닥판 → 1층 걷는 높이 y7


OBJS = [(240, esc14), (241, esc18), (242, esc20), (243, revolving_door), (244, elevator_pair), (245, esc7)]

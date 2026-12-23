"""유한한 물 규칙 미리보기 (12/10 · 70) — water.FiniteWater 와 같은 규칙을 옆에서 본 단면(가로 x · 높이 y)으로 돌려 봄.
장면 1: 언덕 위에 물 한 양동이(8) → 아래로 흘러 웅덩이. 장면 2: 바다 옆 구덩이를 파면 바다물이 들어오고 바다는 천천히 다시 참. 장면 3: 원천 두 개 사이(무한 물) → 새 원천 안 생김."""
import random, sys
from PIL import Image, ImageDraw, ImageFont
W, Hh = 28, 14
def font(sz):
    for f in ('/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf', '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'):
        try: return ImageFont.truetype(f, sz)
        except Exception: pass
    return ImageFont.load_default()
class World:
    def __init__(s, solid, water, sea=None):
        s.solid, s.w, s.sea = solid, water, sea          # sea = (x0, x1, seaY) 바다 범위
    def room(s, x, y):
        if not (0 <= x < W and 0 <= y < Hh) or s.solid[y][x]: return 0
        return 8 - s.w[y][x]
    def tick(s, t, rnd, refill=6):
        moved = 0
        order = [(x, y) for y in range(Hh) for x in range(W) if s.w[y][x] > 0]
        rnd.shuffle(order)
        for x, y in order:
            a = s.w[y][x]
            if a <= 0: continue
            a0 = a
            rd = s.room(x, y - 1)
            if rd > 0: m = min(a, rd); s.w[y - 1][x] += m; a -= m
            if a > 0 and s.room(x, y - 1) == 0:
                dirs = [-1, 1]; rnd.shuffle(dirs)
                for dx in dirs:                         # 낭떠러지
                    if a <= 0: break
                    rn = s.room(x + dx, y)
                    if rn <= 0 or s.room(x + dx, y - 1) <= 0: continue
                    g = min(rn, max(1, (a + 1) // 2)); s.w[y][x + dx] += g; a -= g
                for dx in dirs:                         # 수면 맞추기
                    if a <= 1: break
                    rn = s.room(x + dx, y)
                    if rn <= 0: continue
                    nb = s.w[y][x + dx]
                    if a - nb < 2: continue
                    g = min(rn, (a - nb) // 2); s.w[y][x + dx] += g; a -= g
            if a == a0 and a > 1 and s.room(x, y - 1) == 0:     # 멀리 수면 맞추기: 4칸 안 낮은 곳 쪽으로 1 밀기
                dirs = [-1, 1]; rnd.shuffle(dirs)
                for dx in dirs:
                    if s.room(x + dx, y) <= 0 or s.w[y][x + dx] > a - 1: continue
                    hit = False
                    for k in range(1, 5):
                        cx = x + dx * k
                        if s.room(cx, y) <= 0 and s.w[y][cx] == 0 if 0 <= cx < W else True:
                            if not (0 <= cx < W) or s.solid[y][cx]: break
                        if not (0 <= cx < W) or s.solid[y][cx]: break
                        if s.w[y][cx] <= a - 2 or s.room(cx, y - 1) > 0: hit = True; break
                    if hit: s.w[y][x + dx] += 1; a -= 1; break
            if a != a0: s.w[y][x] = a; moved += 1; continue
            if s.sea and a < 8 and s.sea[0] <= x <= s.sea[1] and y < s.sea[2] and t % refill == 0:
                s.w[y][x] += 1
        return moved
    def total(s): return sum(map(sum, s.w))
def draw(world, title, sub):
    S = 18; im = Image.new('RGB', (W * S + 20, Hh * S + 70), (24, 26, 30)); d = ImageDraw.Draw(im)
    d.text((10, 6), title, font=font(18), fill=(240, 240, 240)); d.text((10, 30), sub, font=font(14), fill=(180, 190, 200))
    for y in range(Hh):
        for x in range(W):
            X, Y = 10 + x * S, 56 + (Hh - 1 - y) * S
            if world.solid[y][x]: d.rectangle([X, Y, X + S - 1, Y + S - 1], fill=(108, 84, 60))
            elif world.w[y][x]:
                h = world.w[y][x] / 8 * S
                d.rectangle([X, Y + S - h, X + S - 1, Y + S - 1], fill=(60, 120, 220) if world.w[y][x] < 8 else (40, 90, 200))
            if world.sea and world.sea[0] <= x <= world.sea[1] and y == world.sea[2] - 1 and not world.solid[y][x]:
                d.line([X, Y, X + S, Y], fill=(140, 200, 255))
    return im
def scene1():
    solid = [[False] * W for _ in range(Hh)]; w = [[0] * W for _ in range(Hh)]
    for x in range(W):
        top = 7 if x < 10 else (3 if x < 20 else 5)
        for y in range(top): solid[y][x] = True
    for x in (20, 27):
        for y in range(5, 7): solid[y][x] = True
    w[7][8] = 8; w[7][9] = 8
    return World(solid, w)
def scene2():
    solid = [[False] * W for _ in range(Hh)]; w = [[0] * W for _ in range(Hh)]
    for x in range(W):
        top = 2 if x < 12 else 9
        for y in range(top): solid[y][x] = True
        if x < 12:
            for y in range(2, 8): w[y][x] = 8
    for y in range(3, 9):                            # 바다 옆 구덩이 (파 놓음)
        for x in range(14, 22): solid[y][x] = False
    for y in range(3, 9): solid[y][12] = solid[y][13] = False
    return World(solid, w, sea=(0, 11, 8))
def scene3():
    solid = [[False] * W for _ in range(Hh)]; w = [[0] * W for _ in range(Hh)]
    for x in range(W):
        for y in range(4): solid[y][x] = True
    for x in (10, 14): solid[4][x] = True
    w[4][11] = 8; w[4][13] = 8                          # 원천 두 개 · 가운데 빈칸
    return World(solid, w)
if __name__ == '__main__':
    rnd = random.Random(3); rows = []
    for name, mk, steps, sub in (("① 언덕 위 물 한 양동이", scene1, (0, 4, 15, 80), "낭떠러지로 쏟아져 아래 웅덩이에 모임 · 평평한 곳에선 얕게 퍼짐 (총량 그대로)"),
                                 ("② 바다 옆 구덩이를 파면", scene2, (0, 15, 120, 600), "바다물이 구덩이로 들어오고, 바다(왼쪽)는 해수면 높이까지 천천히 다시 참"),
                                 ("③ 원천 두 개 사이 (예전 무한 물)", scene3, (0, 5, 40, 120), "가운데에 새 원천이 생기지 않음 — 16 이 퍼져서 얕아질 뿐")):
        wd = mk(); frames = []; t = 0; tot0 = wd.total()
        for s in range(max(steps) + 1):
            if s in steps: frames.append(draw(wd, f"{name} — {s} 번째 흐름", f"{sub} · 지금 총량 {wd.total()} (처음 {tot0})"))
            wd.tick(s, rnd)
        row = Image.new('RGB', (sum(f.width for f in frames) + 10 * len(frames), frames[0].height), (24, 26, 30))
        x = 0
        for f in frames: row.paste(f, (x, 0)); x += f.width + 10
        rows.append(row)
    out = Image.new('RGB', (max(r.width for r in rows), sum(r.height for r in rows) + 10 * len(rows)), (24, 26, 30)); y = 0
    for r in rows: out.paste(r, (0, y)); y += r.height + 10
    out.save(sys.argv[1]); print(sys.argv[1], out.size)

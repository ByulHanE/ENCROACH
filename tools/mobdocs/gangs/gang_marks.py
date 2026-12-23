"""갱단 상징 마크 (12/12) — 벽에 칠하는 32x32 표식 + 미리보기.

python3 gang_marks.py OUT_DIR [--tex TEX_DIR]
  OUT_DIR : gang_marks_sheet.png (4배 HD 상징 + 벽 미리보기 + 바램 4단계)
  --tex   : textures/block/gang_mark/<gang>_<0..3>.png 를 여기에 씀 (게임 넣을 때)

모두 가상의 표식. 실제 갱단 · 단체 · 종교 기호 쓰지 않음 (십자 · 별 · 초승달 · 손 모양 없음).
"""
import math, os, random, sys
from PIL import Image, ImageDraw, ImageFont

N = 32
FONT = "/usr/share/fonts/truetype/noto/NotoSansCJK-Bold.ttc"
for f in ("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", "/usr/share/fonts/truetype/noto/NotoSansCJK-Bold.ttc",
          "/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf"):
    if os.path.exists(f): FONT = f; break


def font(s): return ImageFont.truetype(FONT, s)


def mask(fn):
    m = [[0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            v = fn(x + .5, y + .5)
            if v: m[y][x] = v
    return m


def ring(cx, cy, r0, r1):
    return lambda x, y: r0 <= math.hypot(x - cx, y - cy) <= r1


# ---------------------------------------------------------------- 1. 잿빛 이빨: 스프레이로 그린 씩 웃는 입 (네모 이빨 줄 + 아래로 긴 송곳니 둘)
def ash_teeth():
    def f(x, y):
        dx = (x - 16) / 14.0
        if abs(dx) > 1: return 0
        top = 9 + 3.0 * dx * dx                      # 윗입술: 양끝이 살짝 내려옴
        bot = 22 - 7.5 * (1 - dx * dx)               # 아랫입술: 가운데가 깊은 초승달 → 웃는 입
        bot = 23 - 9 * math.sqrt(max(0, 1 - dx * dx)) * 0 + 0
        bot = 13 + 9 * math.sqrt(max(0, 1 - dx * dx))
        if y < top - 1.6 or y > bot + 1.6: 
            # 송곳니 둘: 아랫입술 밖으로 길게
            for tx in (10.5, 21.5):
                tb = 13 + 9 * math.sqrt(max(0, 1 - ((tx - 16) / 14.0) ** 2))
                if tb + 1.6 <= y <= tb + 6 and abs(x - tx) <= 1.6 * (1 - (y - tb - 1.6) / 5.0) + .3: return 1
            return 0
        if y <= top or y >= bot: return 1            # 입술 테 (두께 1.6)
        if top < y < bot:
            # 이빨 사이 세로 금 (네모 이빨) + 가운데 가로 금 (위 · 아래 이빨 경계)
            if abs((x - 16) % 4 - 2) < .55: return 0
            if abs(y - (top + (bot - top) * .45)) < .6: return 0
            return 1
        return 0
    return dict(mask=mask(f), style="spray", outline=(34, 34, 34), drips=[(7, 20), (16, 24), (25, 20)],
                col=[(214, 214, 208), (190, 190, 184), (166, 166, 160)], over=(70, 70, 68))


# ---------------------------------------------------------------- 2. 녹슨 바퀴: 스텐실로 뿌린 바퀴 (홈 파인 타이어 + 휠 구멍 다섯) + 줄무늬 차단봉
def rusty_wheel():
    cx, cy = 16, 13.5
    def f(x, y):
        d = math.hypot(x - cx, y - cy); a = math.atan2(y - cy, x - cx)
        # 타이어 테 + 바깥 홈 (16개)
        if 9.6 <= d <= 12.6:
            if d > 11.4 and int((a + math.pi) / (2 * math.pi) * 16) % 2: return 0
            return 1
        # 스텐실 다리: 타이어와 휠 사이 빈 고리
        if 7.8 < d < 9.6: return 0
        if d <= 7.8:
            if d <= 1.6: return 0                    # 가운데 구멍
            for k in range(5):                       # 볼트 구멍 다섯
                ga = -math.pi / 2 + k * 2 * math.pi / 5
                if math.hypot(x - (cx + math.cos(ga) * 4.6), y - (cy + math.sin(ga) * 4.6)) <= 1.25: return 0
            return 2 if d >= 6.6 else 1              # 휠 가장자리는 둘째 색
        return 0
    m = mask(f)
    for y in range(27, 31):
        for x in range(2, 30):
            if y in (27, 30) and x in (2, 29): continue
            m[y][x] = 1 if ((x + (y - 27)) // 3) % 2 == 0 else 2
    return dict(mask=m, style="stencil", drips=[],
                col=[(176, 86, 40), (150, 70, 34), (122, 58, 30)], col2=[(214, 200, 172), (190, 178, 154)], over=(110, 60, 36))


# ---------------------------------------------------------------- 3. 굶주린 송곳니: 진흙 손가락으로 그은 세 줄 + 뼈빛 송곳니 (뿌리 위 · 끝 아래로 휨)
def hungry_fang():
    def f(x, y):
        # 송곳니: 중심선 y 를 따라 x 가 휘고 (활 모양) 폭이 끝으로 줄어듦
        if 3 <= y <= 29:
            t = (y - 3) / 26.0
            xc = 11 - 5.5 * math.sin(t * math.pi * .55) + 3.0 * t * t
            w = 4.2 * (1 - t) ** .8 + .35
            if abs(x - xc) <= w:
                return 3 if y < 7 else 2
        # 진흙 세 줄 (오른쪽 위 → 왼쪽 아래, 손가락 너비 2.6)
        for i, ox in enumerate((21, 25.5, 30)):
            tt = (y - 5) / 21.0
            if 0 <= tt <= 1:
                xc = ox - tt * 5.5 + math.sin(y * .9 + i) * .45
                w = 1.45 * (1 - .4 * tt) + .2
                if abs(x - xc) <= w: return 1
        return 0
    return dict(mask=mask(f), style="mud", drips=[], outline=None,
                col=[(52, 36, 24), (44, 30, 20), (36, 24, 16)],
                col2=[(232, 222, 196), (212, 198, 168)], col3=[(150, 110, 80), (128, 92, 66)], over=(50, 36, 24))


# ---------------------------------------------------------------- 4. 비질리아 (Vigilia, '밤샘 기도'): 물린 이빨 자국 고리 안에 켜 둔 촛불 하나
def vigilia():
    cx, cy = 16, 15
    def f(x, y):
        # 촛불 (십자처럼 보이지 않게 몸통은 곧은 기둥, 불꽃은 물방울 꼴로 직접 찍음)
        ix, iy = int(x), int(y)
        FLAME = {7: (16, 16), 8: (15, 16), 9: (15, 17), 10: (14, 17), 11: (14, 17), 12: (15, 16)}
        if iy in FLAME and FLAME[iy][0] <= ix <= FLAME[iy][1]: return 3
        if iy == 13 and ix == 16: return 4                       # 심지
        if 14 <= ix <= 17 and 14 <= iy <= 23:
            if iy == 14 and ix == 17: return 0                    # 녹아 내려앉은 윗면
            return 2
        # 이빨 자국 고리: 위 · 아래 두 줄의 짧은 자국 (사람이 문 모양, 가운데 비움)
        rx, ry = 13.2, 11.6
        e = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
        if .74 <= e <= 1.12:
            a = math.atan2((y - cy) / ry, (x - cx) / rx)
            k = (a + math.pi) / (2 * math.pi) * 16
            if abs(k - round(k)) < .22: return 0                    # 자국 사이 틈
            if abs(math.sin(a)) < .28: return 0                     # 양옆 입꼬리 쪽은 비움 → 위 · 아래 두 줄
            return 1
        return 0
    return dict(mask=mask(f), style="paint", drips=[(10, 26), (21, 27), (16, 27)], outline=None,
                col=[(118, 30, 26), (98, 24, 22), (80, 20, 18)],            # 마른 피빛
                col2=[(224, 216, 196), (204, 194, 172), (186, 176, 154)],  # 촛농 흰빛
                col3=[(240, 184, 76), (226, 150, 56)], col4=[(40, 34, 30), (40, 34, 30)], over=(96, 28, 24))


GANGS = [
    ("ash_teeth", "잿빛 이빨", "도시 약탈단", ash_teeth,
     "회색 스프레이로 그린 씩 웃는 입 — 네모 이빨 두 줄 · 긴 송곳니 둘, 검은 테두리 · 흘러내린 물감", "미끼 건물 입구 · 털어간 상점 벽"),
    ("rusty_wheel", "녹슨 바퀴", "도로 갈취단", rusty_wheel,
     "녹빛 스텐실 바퀴 — 홈 파인 타이어 · 볼트 구멍 다섯 휠, 아래에 줄무늬 차단봉", "검문소 바리케이드 차 · 주변 벽 · 표지판 옆"),
    ("hungry_fang", "굶주린 송곳니", "교외 사냥꾼", hungry_fang,
     "진흙을 손가락으로 그은 세 줄 + 뼈빛 송곳니 하나", "사냥터 나무 · 바위 · 가짜 보급 상자 근처"),
    ("vigilia", "비질리아", "종말 이교도 · 라틴어 '밤샘 기도'", vigilia,
     "마른 피빛 물린 이빨 자국 고리 안에 켜 둔 촛불 하나 — 흘러내린 물감", "'안전한 쉼터' 문 · 제단 방 · 감염체 우리"),
    ("crow_post", "까마귀 우편", "정보상", None,
     "흰 페인트 까마귀 옆모습 + 밑줄 셋 (이미 게임에 있음 · 그대로 둠)", "만남 표식 (밤 거래 장소)"),
]


def paint(d, stage, seed):
    """mask → 32x32 RGBA. stage 0~3 = 바램."""
    rnd = random.Random(seed * 31 + stage)
    m = d["mask"]; im = Image.new("RGBA", (N, N), (0, 0, 0, 0)); px = im.load()
    fade = (1.0, .80, .60, .42)[stage]; loss = (0.0, .06, .16, .30)[stage]
    st = d["style"]
    for y in range(N):
        for x in range(N):
            v = m[y][x]
            if not v: continue
            # 가장자리 판정 (스프레이 · 진흙은 가장자리가 옅음)
            edge = any(not (0 <= x + a < N and 0 <= y + b < N and m[y + b][x + a]) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if rnd.random() < loss + (.12 if edge and st in ("spray", "mud") else 0) * (stage + 1) / 2: continue
            pal = d["col"] if v == 1 else d.get("col%d" % v, d["col"])
            r = rnd.random()
            c = pal[0] if r < .55 else pal[1] if r < .85 or len(pal) < 3 else pal[2]
            a = 235
            if st == "spray": a = 215 if edge else 238
            if st == "mud": a = 200 if edge else 232
            if st == "stencil": a = 240
            if st == "paint": a = 225 if edge else 240
            a = int(a * fade * (0.9 + rnd.random() * .1))
            px[x, y] = c + (a,)
    # 어두운 테두리
    oc = d.get("outline")
    if oc:
        src = im.copy().load()
        for y in range(N):
            for x in range(N):
                if src[x, y][3]: continue
                if any(0 <= x + a < N and 0 <= y + b < N and m[y + b][x + a] for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    if rnd.random() < .92 - loss: px[x, y] = oc + (int(200 * fade),)
    # 흘러내림
    for (x, y0) in d["drips"]:
        ln = rnd.randint(3, 5) - stage // 2
        for k in range(ln):
            y = y0 + k
            if 0 <= y < N and px[x, y][3] == 0:
                c = d["col"][1]; px[x, y] = c + (int(200 * fade * (1 - k / (ln + 1))),)
    # 스프레이 날림 (모양 밖 1~2칸 점)
    if st in ("spray", "paint", "stencil"):
        prob = {"spray": .16, "paint": .05, "stencil": .03}[st]
        for y in range(N):
            for x in range(N):
                if px[x, y][3]: continue
                near = any(0 <= x + a < N and 0 <= y + b < N and m[y + b][x + a] for a in (-2, -1, 0, 1, 2) for b in (-2, -1, 0, 1, 2))
                if near and rnd.random() < prob * fade:
                    px[x, y] = d["over"] + (int(110 * fade),)
    # 진흙: 손가락 끝 뭉침 (줄 위쪽 끝을 조금 더 진하게)
    return im


def crow16(stage):
    p = "src/main/resources/assets/encroach/textures/block/crow_mark_%d.png" % stage
    for base in (os.getcwd(), os.path.join(os.path.dirname(__file__), "../../..")):
        f = os.path.join(base, p)
        if os.path.exists(f): return Image.open(f).convert("RGBA").resize((N, N), Image.NEAREST)
    return Image.new("RGBA", (N, N))


# ---------------------------------------------------------------- 벽 미리보기 (콘크리트 · 벽돌 · 나무 · 돌)
def wall_tex(kind, seed):
    rnd = random.Random(seed); t = Image.new("RGB", (16, 16)); p = t.load()
    for y in range(16):
        for x in range(16):
            if kind == "concrete":
                v = 150 + rnd.randint(-8, 8); p[x, y] = (v, v, v - 2)
            elif kind == "brick":
                row = y // 4; off = 4 if row % 2 else 0
                mortar = y % 4 == 3 or (x + off) % 8 == 7
                p[x, y] = (164, 158, 150) if mortar else tuple(c + rnd.randint(-10, 10) for c in (142, 72, 56))
            elif kind == "wood":
                v = rnd.randint(-10, 10); p[x, y] = (110 + v, 84 + v, 52 + v) if x % 4 else (86, 64, 40)
            else:  # stone
                v = 118 + rnd.randint(-14, 14); p[x, y] = (v, v, v)
    return t


def wall(kind, mark, seed):
    W = Image.new("RGBA", (16 * 3, 16 * 3))
    for by in range(3):
        for bx in range(3): W.paste(wall_tex(kind, seed + bx * 7 + by * 13), (bx * 16, by * 16))
    W = W.resize((96, 96), Image.NEAREST)          # 32px/블록 (마크 해상도)
    W.alpha_composite(mark, (32, 32))
    return W


def sheet(out):
    S = 4                                            # 4배 HD
    big = N * 10                                     # 큰 상징 320px
    col_w = 400; W = 40 + col_w * len(GANGS); H = 1180
    im = Image.new("RGB", (W, H), (26, 28, 34)); d = ImageDraw.Draw(im)
    d.text((40, 26), "갱단 상징 마크 — 벽에 칠하는 표식 (32×32 · 4배 확대)", font=font(34), fill=(236, 226, 200))
    d.text((40, 76), "모두 가상의 표식. 실제 갱단 · 단체 · 종교 기호 없음.  아래 칸: 실제 벽 위 크기(블록 하나)와 바래는 4단계",
           font=font(20), fill=(160, 160, 168))
    walls = {"ash_teeth": "concrete", "rusty_wheel": "brick", "hungry_fang": "wood", "vigilia": "stone", "crow_post": "concrete"}
    for i, (key, name, kind, fn, desc, where) in enumerate(GANGS):
        x0 = 40 + i * col_w; y = 130
        d.text((x0, y), name, font=font(32), fill=(240, 232, 210)); d.text((x0, y + 44), kind, font=font(20), fill=(150, 150, 160))
        y += 92
        dd = fn() if fn else None
        marks = [paint(dd, s, i + 1) if dd else crow16(s) for s in range(4)]
        # 큰 상징 (체커 바탕 대신 어두운 벽색)
        bg = Image.new("RGBA", (big, big), (58, 60, 66, 255))
        bg.alpha_composite(marks[0].resize((big, big), Image.NEAREST)); im.paste(bg.convert("RGB"), (x0, y))
        d.rectangle([x0 - 1, y - 1, x0 + big, y + big], outline=(80, 82, 90))
        y += big + 22
        # 설명
        for line in wrap(desc, 17):
            d.text((x0, y), line, font=font(19), fill=(206, 206, 212)); y += 27
        y = max(y, 600) + 8
        d.text((x0, y), "어디에", font=font(18), fill=(230, 190, 110)); y += 28
        for line in wrap(where, 18):
            d.text((x0, y), line, font=font(18), fill=(190, 190, 196)); y += 26
        y = 760
        # 벽 미리보기 (블록 3x3 위 가운데 칸)
        wv = wall(walls[key], marks[0], i * 101).resize((96 * 3, 96 * 3), Image.NEAREST)
        im.paste(wv.convert("RGB"), (x0, y)); y += 288 + 14
        # 바램 4단계
        for s in range(4):
            t = Image.new("RGBA", (16, 16)); t.paste(wall_tex(walls[key], 5), (0, 0))
            t = t.resize((32, 32), Image.NEAREST); t.alpha_composite(marks[s])
            im.paste(t.resize((80, 80), Image.NEAREST).convert("RGB"), (x0 + s * 90, y))
        d.text((x0, y + 86), "새것 → 사흘 뒤 지워짐", font=font(15), fill=(140, 140, 150))
    im.save(os.path.join(out, "gang_marks_sheet.png"))
    return im


def wrap(s, n):
    out, line = [], ""
    for w in s.split(" "):
        if len(line) + len(w) + 1 > n and line: out.append(line); line = w
        else: line = (line + " " + w).strip()
    if line: out.append(line)
    return out


if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    sheet(out)
    if "--tex" in sys.argv:
        tex = sys.argv[sys.argv.index("--tex") + 1]; os.makedirs(tex, exist_ok=True)
        for i, (key, _, _, fn, _, _) in enumerate(GANGS):
            if not fn: continue
            dd = fn()
            for s in range(4): paint(dd, s, i + 1).save(os.path.join(tex, "%s_%d.png" % (key, s)))
    print("ok")


# ---------------------------------------------------------------- 게임 자원 (텍스처 · 모델 · 블록 상태) — python3 gang_marks.py OUT --res RES_DIR
def write_res(res):
    import json
    tex = os.path.join(res, "textures/block/gang_mark"); os.makedirs(tex, exist_ok=True)
    mdl = os.path.join(res, "models/block"); bs = os.path.join(res, "blockstates")
    for i, (key, _, _, fn, _, _) in enumerate(GANGS):
        if not fn: continue
        dd = fn()
        for s in range(4):
            paint(dd, s, i + 1).save(os.path.join(tex, "%s_%d.png" % (key, s)))
            json.dump({"parent": "minecraft:block/block", "render_type": "minecraft:translucent", "ambientocclusion": False,
                       "textures": {"mark": "encroach:block/gang_mark/%s_%d" % (key, s), "particle": "encroach:block/gang_mark/%s_%d" % (key, s)},
                       "elements": [{"from": [0, 0, 15.9], "to": [16, 16, 15.9], "shade": False,
                                     "faces": {"north": {"uv": [0, 0, 16, 16], "texture": "#mark"}}}]},
                      open(os.path.join(mdl, "%s_mark_%d.json" % (key, s)), "w"), indent=2)
        v = {}
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for s in range(4):
                e = {"model": "encroach:block/%s_mark_%d" % (key, s)}
                if y: e["y"] = y
                v["facing=%s,stage=%d" % (f, s)] = e
        json.dump({"variants": v}, open(os.path.join(bs, "%s_mark.json" % key), "w"), indent=2)


if "--res" in sys.argv:
    write_res(sys.argv[sys.argv.index("--res") + 1]); print("res ok")

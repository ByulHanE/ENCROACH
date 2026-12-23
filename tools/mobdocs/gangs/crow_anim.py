"""까마귀 우편 애니메이션 미리보기 (12/11) — 동작 키프레임은 gang_anim.py ACTIONS 의 GANG_CROW_* (Java 표도 거기서 씀).
사용자 스킨 crow_skins/crow_1..5.png + 까마귀 단말기(crow_terminal.py: 다는 자리 · 손에 들기)로 그림.
python3 crow_anim.py <출력폴더>"""
import os, sys
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
import gang_anim as G
import crow_terminal as T

ATLAS = T.paint()
SKINS = {n: Image.open(os.path.join(HERE, "crow_skins", f"crow_{n}.png")).convert("RGBA") for n in range(1, 6)}
PART = {"body": "chest", "rarmlo": "ral", "larmlo": "lal"}
SMOKE = [(c, a) for c, a in (((150, 152, 156), 225), ((176, 178, 182), 205), ((126, 128, 132), 235))]

def faces(uv, size):
    w, h, d = (int(round(a)) for a in size)
    return {k: ATLAS.crop((x, y, x + fw, y + fh)) for k, (x, y, fw, fh) in D.face_rects(uv[0], uv[1], w, h, d).items()}

def terminal_gear(n, held):
    if held: part, (ax, ay, az), ex = "ral", T.HOLD_AT, None
    else:
        P = T.PLACES[n]; part, (ax, ay, az), ex = PART[P["bone"]], P["at"], P["extra"]
    out = []
    for name, (x, y, z), (w, h, d), uv in T.CUBES + T.extras(ex):
        fc = faces(uv, (w, h, d))
        if held:                                                     # Z 180°: x · y 뒤집힘 (게임 CrowTerminalLayer 와 같음)
            R = lambda im: im.rotate(180)
            fc = {"front": R(fc["front"]), "back": R(fc["back"]), "right": R(fc["left"]), "left": R(fc["right"]), "top": R(fc["bottom"]), "bottom": R(fc["top"])}
            f = (ax - (x + w) * 0.25, ay - (y + h) * 0.25, az + z * 0.25)
        else:
            f = (ax + x * 0.25, ay + y * 0.25, az + z * 0.25)
        out.append((part, f, (f[0] + w * 0.25, f[1] + h * 0.25, f[2] + d * 0.25), fc))
    return out

def smoke_gear(t, mark=10):
    """연막 (미리보기만 — 게임에선 입자): 던진 뒤 발밑에서 부풀어 오름"""
    if t < mark: return []
    k = min(1.0, (t - mark) / 14.0); out = []
    for i, (dx, dz, s0) in enumerate(((-3, -4, 3), (3, -3, 3.5), (0, -1, 4), (-5, 1, 3), (5, 2, 3), (1, 4, 3.5), (-2, -7, 2.5), (4, -7, 2.5))):
        s = s0 * (0.4 + 1.4 * k); c, a = SMOKE[i % 3]
        tex = Image.new("RGBA", (4, 4), c + (a,))
        y1 = 24.0; y0 = y1 - s * (1.0 + k)
        out.append(("world", (dx - s / 2, y0, dz - s / 2), (dx + s / 2, y1, dz + s / 2), {f: tex for f in ("front", "back", "right", "left", "top", "bottom")}))
    return out

def held(name, t):
    if name not in G.CROW_HELD: return False
    a, b = G.CROW_HELD[name]; L, loop = G.ACTIONS[name][0], G.ACTIONS[name][1]
    tt = t % L if loop else t
    return a <= tt <= b

def pic(name, t, n, S=7, W=250, H=270, view=-35):
    b = G.act_frame(name, t)
    gear = terminal_gear(n, held(name, t))
    if name == "GANG_CROW_VANISH": gear += smoke_gear(t)
    if name in G.CROW_NOTE and G.CROW_NOTE[name][0] <= t <= G.CROW_NOTE[name][1]:
        n_, (x, y, z), (w, h, d), uv = T.NOTE; ax, ay, az = T.NOTE_AT
        f = (ax + x * 0.25, ay + y * 0.25, az + z * 0.25)
        gear.append(("lal", f, (f[0] + w * 0.25, f[1] + h * 0.25, f[2] + d * 0.25), faces(uv, (w, h, d))))
    return render(b, SKINS[n], gear, view, S, W, H)

def render(b, skin, gear, view, S, W, H):
    # gang_anim.render 는 gear 를 리그 뼈에 붙임 — 연막처럼 땅에 고정된 것은 'world' 뼈(단위 행렬)로
    import numpy as np
    F = G.frames(b); F["world"] = np.eye(4)
    orig = G.frames
    G.frames = lambda _b: F
    try: return G.render(b, skin, gear, "", view_yaw=view, S=S, W=W, H=H)
    finally: G.frames = orig

def sheet(rows_, label, out, fname, cw=250, chh=270):
    cols = max(len(r[1]) for r in rows_)
    im = Image.new("RGB", (cw * cols + 170, (chh + 26) * len(rows_) + 50), (33, 35, 41)); dr = ImageDraw.Draw(im)
    dr.text((12, 10), label, font=D.font(20), fill=(240, 220, 160))
    for r, (title, name, n, ticks) in enumerate(rows_):
        y = 46 + r * (chh + 26)
        for j, line in enumerate(title.split("\n")):
            dr.text((12, y + chh // 2 - 30 + j * 22), line, font=D.font(15 if j == 0 else 12, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170))
        mk = G.ACTIONS[name][2]
        for c, t in enumerate(ticks):
            x = 170 + c * cw
            p = pic(name, t, n, W=cw, H=chh)
            im.paste(p, (x, y + 18), p)
            tag = "%d틱%s%s" % (t, " ●" if t == mk else "", " 📟" if held(name, t) else "")
            dr.text((x + 8, y), tag.replace(" 📟", " [단말기 손에]"), font=D.font(13), fill=(200, 200, 205))
    im.save(os.path.join(out, fname))

def preview(out):
    os.makedirs(out, exist_ok=True)
    sheet([("걸어 나옴 (정보상 1)\n가방끈 고쳐 쥐고 갸웃", "GANG_CROW_ARRIVE", 1, [0, 8, 14, 18, 26, 34, 40]),
           ("단말기 확인 → 쪽지 건넴 (3)\n톡톡 · 힐끗 · 꺼내 내밈 ● 48", "GANG_CROW_CHECK", 3, [0, 6, 12, 18, 28, 34, 40, 48, 64]),
           ("값 받기 (4)\n받고 ● · 가방에 · 끄덕", "GANG_CROW_TAKE", 4, [0, 8, 14, 22, 28, 31, 36])],
          "까마귀 우편 동작 ① — 걸어 나옴 · 단말기 확인 · 값 받기 (앞 3/4)", out, "crow_anim_1.png")
    sheet([("연막 · 사라짐 (2)\n발밑에 던짐 ● 10 · 물러나 돌아섬", "GANG_CROW_VANISH", 2, [0, 5, 10, 13, 16, 19, 22, 26, 30]),
           ("기다림 (반복, 5)\n갸웃 · 가방 톡톡 · 단말기 힐끗", "GANG_CROW_WAIT", 5, [0, 6, 10, 30, 40, 48, 54, 62, 80])],
          "까마귀 우편 동작 ② — 연막 · 기다림 (연기는 미리보기용, 게임에선 입자)", out, "crow_anim_2.png")
    # 앞에서 본 단말기 확인 (화면이 얼굴 쪽을 보는지)
    sheet([("단말기 확인 — 옆에서\n화면이 얼굴 쪽", "GANG_CROW_CHECK", 1, [6, 12, 21, 28]),
           ("단말기 확인 — 다른 사람\n(2 · 4 · 5)", "GANG_CROW_CHECK", 2, [6, 18]),],
          "까마귀 우편 — 단말기를 손에 든 모습", out, "crow_anim_3_held.png")
    # GIF
    fr = []
    seq = [("GANG_CROW_ARRIVE", 1, range(0, 41, 1)), ("GANG_CROW_WAIT", 5, range(0, 81, 2)), ("GANG_CROW_CHECK", 3, range(0, 65, 1)),
           ("GANG_CROW_TAKE", 4, range(0, 37, 1)), ("GANG_CROW_VANISH", 2, range(0, 31, 1))]
    for name, n, ticks in seq:
        for t in ticks:
            p = pic(name, t, n, S=8, W=300, H=320)
            bg = Image.new("RGB", p.size, (33, 35, 41)); bg.paste(p, (0, 0), p)
            ImageDraw.Draw(bg).text((8, 6), name.replace("GANG_CROW_", "") + f"  ({n})", font=D.font(13), fill=(220, 220, 225))
            fr.append(bg.convert("P", palette=Image.ADAPTIVE))
    fr[0].save(os.path.join(out, "crow_anim.gif"), save_all=True, append_images=fr[1:], duration=60, loop=0)

if __name__ == "__main__":
    preview(sys.argv[1] if len(sys.argv) > 1 else "/tmp/crowanim"); print("ok")

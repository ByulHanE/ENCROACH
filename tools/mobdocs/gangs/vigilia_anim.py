"""비질리아 애니메이션 미리보기 (12/12 · 2판) — 동작 키프레임 · 자세는 gang_anim.py (ACTIONS 의 GANG_VIGIL_* · stance 의 prone / slink, Java 표도 거기서).
3D 로 그림: 구운 스킨(vigilia_model) + 판 방탄복(gang_armor) + 둥근 실크 로브 · 3D 가면(vigilia_robe · vigilia_masks) — 뼈를 따라 움직이고,
아래 자락은 게임(VigiliaRobeLayer)과 같은 식으로 다리 걸음에 따라 흔들림. 손 무기는 대충 그린 모양 (게임에선 실제 무기 모델).
python3 vigilia_anim.py <출력폴더>  → vigilia_anim_3_ambush.png · vigilia_anim_4_gun.png · vigilia_anim_combat.gif (+ 옛 의식 동작 vigilia_anim_1_rite.png)"""
import os, sys, math
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as D
import gang_anim as G
import vigilia_model as W
import vigilia_robe as VR
import vg_render3d as R3

BG = (104, 108, 116)
def T(x, y, z): return G.T(x, y, z)
def solidfn(c):
    return lambda w, h, face, R: Image.new("RGBA", (max(1, w), max(1, h)), tuple(c) + (255,))
def facefn(faces):
    return lambda w, h, face, R: faces[face] if face in faces else Image.new("RGBA", (1, 1), (0, 0, 0, 0))

CHAR = {}
def character(key):
    """뼈마다 붙는 상자 (한 번만 만들어 둠 — 텍스처 캐시가 그대로 쓰이도록)"""
    if key in CHAR: return CHAR[key]
    boss = key == "priest"
    skin = W.baked[key]
    body = [(part, f0, t0, g, facefn(fs)) for part, f0, t0, g, fs in G.body_boxes(skin)]
    gear = []
    bits = W.person_bits[key]
    for name, bone, f, t, fn, grp in W.BOXES:
        if not bits & W.BIT[grp]: continue
        w, h, d = W.dims[name]; u, v = W.uv[name]
        faces = G.faces_of(W.atlas, u, v, w, h, d, 0, h)
        gear.append((bone, f, t, facefn(faces)))

    p = VR.V.PEOPLE[key]
    parts = {}
    for gl in (None,):
        lst = VR.robe(boss, gl) + (VR.vigil_boss() if boss else VR.vigil_follower()) + (VR.mask3d(p["mask"]) if p.get("mask") else [])
        parts[gl] = lst
    CHAR[key] = (body, gear, parts[None])
    return CHAR[key]

SWAY = VR.SWAYP
GROUND = lambda w, h, face, R: Image.new("RGBA", (max(1, w), max(1, h)), (74, 78, 70, 255) if face == "top" else (60, 62, 56, 255))
def robe_mat(F, n, bone, f, t, b, age):
    """로브 · 가면 · 방탄복 상자의 뼈 행렬 (모델 좌표 → 화면 앞 좌표)"""
    if bone == "head": return F["head"]
    if bone == "rarm": return F["ra"] @ T(5, -2, 0)
    if bone == "larm": return F["la"] @ T(-5, -2, 0)
    if bone == "rlo": return F["ral"] @ T(5, -6, 0)
    if bone == "llo": return F["lal"] @ T(-5, -6, 0)
    M = F["chest"] if (f[1] + t[1]) / 2 < 6 else F["waist"]
    sw = VR.sway_of(n)
    if sw:                                                  # VigiliaRobeLayer 와 같은 흔들림 (라디안 → 도)
        rl, ll = math.radians(b[12]), math.radians(b[15]); idle = math.sin(age * 0.06) * 0.025
        g = sw[0]
        if g == "fr": xr, zr = min(0.08, rl * 0.55) + idle, 0
        elif g == "fl": xr, zr = min(0.08, ll * 0.55) + idle, 0
        elif g == "b": xr, zr = max(0.0, max(rl, ll)) * 0.45 + 0.02 - idle, 0
        elif g == "r": xr, zr = 0, abs(rl) * 0.12 + idle
        else: xr, zr = 0, -abs(ll) * 0.12 - idle
        M = M @ G.about(sw[1], G.RZ(math.degrees(zr)) @ G.RX(math.degrees(xr)))
    return M

def scene(key, b, weapon="", age=0.0, props=()):
    body, gear, parts = character(key)
    F = G.frames(b)
    P = []
    for (n, bone, f, t, fn) in parts:
        P.append((n, bone, f, t, fn, robe_mat(F, n, bone, f, t, b, age)))
    ex = []
    for part, f0, t0, g, fn in body:
        ex.append((tuple(a - g for a in f0), tuple(c + g for c in t0), fn, F[part]))
    for bone, f, t, fn in gear:
        M = {"head": F["head"], "rarm": F["ra"] @ T(5, -2, 0), "larm": F["la"] @ T(-5, -2, 0)}.get(bone)
        if M is None: M = F["chest"] if (f[1] + t[1]) / 2 < 6 else F["waist"]
        ex.append((f, t, fn, M))
    for f0, t0, g, fs in G.weapon_boxes(weapon):
        ex.append((f0, t0, facefn(fs), F["ral"]))
    ex.append(((-14, 24.0, -26), (14, 24.4, 12), GROUND, None))          # 바닥 (떠 있는지 보려고)
    for where, f, t, c in props:                            # 폭약 등
        M = F["lal"] if where == "lhand" else None
        ex.append((f, t, solidfn(c), M))
    return P, ex

CACHE = {}
def pic(key, b, weapon="", age=0.0, props=(), yaw=-35, pitch=12, S=6, size=(300, 300), center=(0, 12, -4)):
    P, ex = scene(key, b, weapon, age, props)
    return R3.render(P, yaw=yaw, pitch=pitch, S=S, center=center, size=size, extra=ex, cache=CACHE)

CHG, CHG_L = D.C("6a6a48"), D.C("ff4a30")
def charge_props(t):
    a, z = G.VIGIL_CHARGE_HAND; c, e = G.VIGIL_CHARGE_FLOOR
    if a <= t < z: return [("lhand", (-0.4, 4.4, -1.8), (2.4, 7.2, 1.2), CHG), ("lhand", (0.6, 4.1, -0.6), (1.4, 4.5, 0.2), CHG_L)]
    if c <= t < e:
        blink = CHG_L if (t // 3) % 2 else D.C("ff6a50")
        return [(None, (-2.6, 22.6, -6.0), (0.2, 24.0, -3.4), CHG), (None, (-1.6, 22.3, -5.0), (-0.8, 22.6, -4.2), blink)]
    return []

def act(name, t, key, base_state="melee", ls=0.0, la=0.0):
    base = G.stance(base_state, ls, la, t)
    return G.sample(name, t, base)

def label(d, x, y, s, sz=14, col=(230, 230, 235)): d.text((x, y), s, font=D.font(sz), fill=col)

def sheet(rows_, title, fname, out, cw=300, ch=300):
    cols = max(len(r[2]) for r in rows_)
    im = Image.new("RGB", (cw * cols + 190, (ch + 30) * len(rows_) + 54), BG); d = ImageDraw.Draw(im)
    d.text((14, 12), title, font=D.font(20), fill=(20, 20, 24))
    for r, (head, fnc, ticks) in enumerate(rows_):
        y = 50 + r * (ch + 30)
        for j, line in enumerate(head.split("\n")): d.text((14, y + ch // 2 - 30 + j * 22), line, font=D.font(15 if j == 0 else 12), fill=(20, 20, 24) if j == 0 else (40, 42, 48))
        for c, (t, cap) in enumerate(ticks):
            p = fnc(t); x = 190 + c * cw
            im.paste(p, (x, y + 18), p); label(d, x + 8, y, cap, 13, (30, 30, 36))
    im.save(os.path.join(out, fname))

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    os.makedirs(out, exist_ok=True)
    K = "f_beak"; B = "priest"
    def tk(name, ts):
        mk = G.ACTIONS[name][2]
        return [(t, "%d틱%s" % (t, " ●" if t == mk else "")) for t in ts]
    rows1 = [
        ("엎드려 숨기 (자세 prone)\n땅에 붙어 고개만 듦 · 칼은 손에\n움직이면 낮게 기어감",
         lambda t: pic(K, G.stance("prone", t * 0.5, 0.6 if t else 0, t), "knife", t, yaw=-120, pitch=24, center=(0, 18, -11)),
         [(0, "멈춤"), (4, "기어감"), (8, ""), (12, "")]),
        ("튀어나오기 GANG_VIGIL_RISE\n팔로 밀고 무릎 당김 → 웅크려 섬",
         lambda t: pic(K, act("GANG_VIGIL_RISE", t, K), "knife", t, yaw=-110, pitch=14, center=(0, 14, -8)), tk("GANG_VIGIL_RISE", [0, 2, 4, 6, 8, 11, 14])),
        ("기습 찌르기 GANG_VIGIL_LUNGE\n몸을 감았다 튀어 나가며\n붙잡고 아래에서 위로 찌름",
         lambda t: pic(K, act("GANG_VIGIL_LUNGE", t, K), "knife", t, yaw=-100, pitch=10, center=(0, 12, -7)), tk("GANG_VIGIL_LUNGE", [0, 3, 5, 7, 10, 16])),
        ("우회 질주 (자세 slink)\n낮게 숙여 소리 없이 빠르게\n칼은 허리 뒤에 거꾸로",
         lambda t: pic(K, G.stance("slink", t * 1.2, 1.0, t), "knife", t, yaw=-100, pitch=8, center=(0, 12, -6)), [(0, ""), (2, ""), (4, ""), (6, "")]),
    ]
    sheet(rows1, "비질리아 동작 ③ — 매복 · 기습 (신도 · 역병 가면)", "vigilia_anim_3_ambush.png", out)
    def draw_w(t): return "knife" if t < 7 else "carbine"
    rows2 = [
        ("총 꺼내기 GANG_VIGIL_DRAW\n어깨 너머 등의 총을 잡아\n앞으로 돌려 견착",
         lambda t: pic(K, act("GANG_VIGIL_DRAW", t, K, "aim"), draw_w(t), t, yaw=-55, pitch=10), tk("GANG_VIGIL_DRAW", [0, 3, 5, 7, 9, 12, 18])),
        ("견착 사격 (자세 aim)\n강한 탄 · 정확하게",
         lambda t: pic(K, G.stance("aim", 0, 0, t), "carbine", t, yaw=-55, pitch=10), [(0, ""), (10, "")]),
        ("자폭 (보스) GANG_VIGIL_SELFDESTRUCT\n폭약을 뽑아 핀을 빼고 머리 위로\n→ 발밑에 내리꽂고 두 팔을 벌림",
         lambda t: pic(B, act("GANG_VIGIL_SELFDESTRUCT", t, B, "none"), "", t, charge_props(t), yaw=-40, pitch=10), tk("GANG_VIGIL_SELFDESTRUCT", [0, 6, 12, 14, 20, 24, 30, 40])),
    ]
    sheet(rows2, "비질리아 동작 ④ — 총 · 자폭", "vigilia_anim_4_gun.png", out)
    # 움직이는 그림: 엎드림 → 튀어나옴 → 찌름 → 총 꺼냄 → 견착 / 우회 질주 / 보스 자폭
    fr = []
    def add(img, cap):
        bg = Image.new("RGB", img.size, BG); bg.paste(img, (0, 0), img)
        ImageDraw.Draw(bg).text((10, 8), cap, font=D.font(15), fill=(20, 20, 24)); fr.append(bg)
    SZ = dict(S=9, size=(360, 380))
    for t in range(0, 12, 2): add(pic(K, G.stance("prone", t * 0.5, 0.6, t), "knife", t, yaw=-120, pitch=22, center=(0, 16, -9), **SZ), "엎드려 기어감 (prone)")
    for t in range(0, 15): add(pic(K, act("GANG_VIGIL_RISE", t, K), "knife", t, yaw=-110, pitch=14, center=(0, 14, -8), **SZ), "튀어나오기 RISE")
    for t in range(0, 17): add(pic(K, act("GANG_VIGIL_LUNGE", t, K), "knife", t, yaw=-100, pitch=10, center=(0, 12, -7), **SZ), "기습 찌르기 LUNGE")
    for t in range(0, 19): add(pic(K, act("GANG_VIGIL_DRAW", t, K, "aim"), draw_w(t), t, yaw=-55, pitch=10, **SZ), "총 꺼내기 DRAW")
    for t in range(0, 24): add(pic(K, G.stance("slink", t * 1.2, 1.0, t), "knife", t, yaw=-100, pitch=8, center=(0, 12, -6), **SZ), "우회 질주 (slink)")
    for t in range(0, 45): add(pic(B, act("GANG_VIGIL_SELFDESTRUCT", t, B, "none"), "", t, charge_props(t), yaw=-40, pitch=10, **SZ), "보스 자폭 SELFDESTRUCT" + ("  💥" if t >= 40 else ""))
    fr[0].save(os.path.join(out, "vigilia_anim_combat.gif"), save_all=True, append_images=fr[1:], duration=80, loop=0)
    print("ok", len(fr))

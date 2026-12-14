"""반려견(companion_dog) 리워크 모델 — 부위 명세 → 견종 5종 텍스처 · NeoForge 모델 Java · .bbmodel · 3면도
좌표: 마인크래프트 엔티티 모델 (픽셀, Y 아래, 앞 -Z, 개의 오른쪽 -X, 땅 y=24). 회전은 도(°)로 적고 라디안으로 바꿈.
python3 tools/dog/build_dog.py   → 텍스처 · CompanionDogModel.java(모양 부분) · tools/mobdocs/companion_dog_v2/*"""
import sys, os, math, json, random
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, "/home/claude/tools")
import mobgen
from mobgen import Mob, mix, clamp, rot_matrix

ROOT = "/home/claude/encroach"
TEX_DIR = f"{ROOT}/src/main/resources/assets/encroach/textures/entity"
JAVA = f"{ROOT}/src/main/java/com/example/encroach/client/model/CompanionDogModel.java"
DOC = f"{ROOT}/tools/mobdocs/companion_dog_v2"
os.makedirs(DOC, exist_ok=True)
K = 2                                   # 모델 1px 당 텍스처 2×2
D = math.radians

def cube(o, s, mat, faces=None):
    c = {"o": o, "s": s, "mat": mat}
    if faces: c["faces"] = faces
    return c
def part(name, pivot, cubes, rot=(0, 0, 0), children=()):
    return {"name": name, "pivot": pivot, "rot": tuple(D(r) for r in rot), "cubes": cubes, "children": list(children)}

# ───────────────────────────────────────────── 부위 (중형견: 등 높이 ≈ 12.5px, 머리 꼭대기 ≈ 17px)
def hind(side):
    s = -1 if side == "r" else 1
    return part(f"hind_{side}_thigh", (s * 2.2, 1.5, 2.6), [cube((-1.5, -1, -2), (3, 5, 4), "thigh")], (-14, 0, 0), [
        part(f"hind_{side}_gaskin", (0, 3.8, -0.4), [cube((-1, 0, -1), (2, 4, 2), "leg")], (42, 0, 0), [
            part(f"hind_{side}_meta", (0, 3.6, 0), [cube((-1, 0, -1), (2, 3, 2), "legl")], (-28, 0, 0), [
                part(f"hind_{side}_paw", (0, 2.8, 0.2), [cube((-1.5, 0, -2.2), (3, 1, 3), "paw")])])])])
def front(side):
    s = -1 if side == "r" else 1
    return part(f"front_{side}_upper", (s * 2.0, 1.2, -4.6), [cube((-1.5, -1.5, -1.5), (3, 5, 3), "upper")], (8, 0, 0), [
        part(f"front_{side}_fore", (0, 3.4, 0.1), [cube((-1, 0, -1), (2, 4, 2), "legl")], (-8, 0, 0), [
            part(f"front_{side}_paw", (0, 3.6, 0), [cube((-1.5, 0, -2.2), (3, 1, 3), "paw")])])])
def ear_up(side):
    s = -1 if side == "r" else 1
    return part(f"ear_{side}_up", (s * 1.9, -2.6, 0.2), [cube((-1, -3, -0.5), (2, 3, 1), "ear", {"back": "ear", "front": "ear_in"})], (-8, 0, s * 10), [
        part(f"ear_{side}_up_tip", (0, -3, 0), [cube((-0.5, -1.5, -0.5), (1, 2, 1), "ear_tip")])])
def ear_flop(side):
    s = -1 if side == "r" else 1
    return part(f"ear_{side}_flop", (s * 2.9, -2.4, 0.3), [cube((-0.5, -0.5, -1.5), (1, 3, 3), "ear_f")], (0, 0, s * -8), [
        part(f"ear_{side}_flop_tip", (0, 2.5, 0), [cube((-0.5, 0, -1.5), (1, 2, 3), "ear_f")])])

HEAD = part("head", (0, -3.6, -0.6), [
    cube((-3, -2.6, -3), (6, 5, 5), "skull"),
    cube((-3, 0.4, -2.6), (6, 2, 3), "cheek"),                       # 볼 (아래쪽이 넓음)
    cube((-1.5, -0.4, -6.6), (3, 2, 4), "muzzle"),                   # 위 주둥이
    cube((-1, -0.75, -7.2), (2, 1, 1), "nose"),                      # 코
], (-40, 0, 0), [
    part("jaw", (0, 1.6, -2.8), [cube((-1.5, 0, -3.6), (3, 1, 4), "jaw")], (0, 0, 0), [
        part("tongue", (0, -0.1, -0.6), [cube((-1, -0.2, -3), (2, 1, 3), "tongue")])]),
    ear_up("r"), ear_up("l"), ear_flop("r"), ear_flop("l"),
])
NECK = part("neck", (0, -3.0, -5.6), [cube((-2, -4, -2.5), (4, 5, 5), "neck")], (40, 0, 0), [
    part("collar", (0, -1.2, 0.2), [cube((-2.5, -1, -3), (5, 2, 6), "collar")]),
    HEAD,
])
TAIL = part("tail1", (0, -2.3, 4.3), [cube((-1, -1, 0), (2, 2, 3), "tail")], (28, 0, 0), [
    part("tail2", (0, 0, 2.8), [cube((-1, -1, 0), (2, 2, 3), "tail")], (8, 0, 0), [
        part("tail3", (0, 0, 2.8), [cube((-0.5, -0.5, 0), (1, 1, 3), "tail")], (6, 0, 0), [
            part("tail4", (0, 0, 2.8), [cube((-0.5, -0.5, 0), (1, 1, 2), "tail_tip")])])])])
BODY = part("body", (0, 13.2, -1), [
    cube((-3, -4, -6), (6, 7, 7), "chest"),
    cube((-2.5, -1, -7), (5, 5, 1), "ruff"),                         # 앞가슴 털
], (0, 0, 0), [
    part("loin", (0, -1.4, 0), [cube((-2.5, -2.6, 0), (5, 5, 4), "loin")], (0, 0, 0), [
        part("hips", (0, 0, 3.8), [cube((-3, -2.6, -0.5), (6, 6, 5), "hips")], (0, 0, 0), [hind("r"), hind("l"), TAIL])]),
    NECK, front("r"), front("l"),
])
PARTS = [BODY]

# ───────────────────────────────────────────── 견종 색
BREEDS = {
 "jindo_white":  dict(base=(232, 224, 204), dorsal=(220, 210, 186), belly=(246, 242, 230), mask=(244, 238, 224), leg=(236, 230, 214), tip=(232, 224, 204),
                      ear_in=(226, 176, 160), eye=(52, 34, 22), nose=(30, 26, 26), ear=(226, 214, 190), feather=None, saddle=None, up=True),
 "jindo_yellow": dict(base=(206, 150, 84), dorsal=(186, 128, 62), belly=(236, 212, 168), mask=(232, 200, 150), leg=(214, 166, 104), tip=(222, 190, 140),
                      ear_in=(214, 160, 130), eye=(48, 30, 18), nose=(34, 26, 24), ear=(190, 132, 66), feather=None, saddle=None, up=True),
 "husky":        dict(base=(128, 130, 136), dorsal=(62, 64, 70), belly=(238, 238, 236), mask=(240, 240, 238), leg=(232, 232, 230), tip=(236, 236, 234),
                      ear_in=(214, 196, 196), eye=(96, 168, 226), nose=(28, 28, 30), ear=(60, 62, 68), feather=None, saddle=None, up=True),
 "retriever":    dict(base=(214, 160, 74), dorsal=(198, 144, 58), belly=(234, 192, 112), mask=(222, 172, 92), leg=(210, 156, 70), tip=(200, 140, 56),
                      ear_in=(196, 140, 92), eye=(52, 32, 18), nose=(40, 28, 24), ear=(194, 136, 54), feather=(176, 116, 42), saddle=None, up=False),
 "beagle":       dict(base=(192, 124, 62), dorsal=(40, 36, 34), belly=(242, 240, 234), mask=(244, 242, 236), leg=(242, 240, 234), tip=(246, 244, 240),
                      ear_in=(200, 140, 100), eye=(46, 28, 18), nose=(30, 26, 26), ear=(150, 92, 44), feather=None, saddle=(40, 36, 34), up=False),
}

def painters(b):
    """재질 → 칠하기 함수 (p, rect, face, rng). rect 는 텍스처 좌표(K배)."""
    C = BREEDS[b]
    def noise(c, rng, v=7): n = rng.randint(-v, v); return tuple(x + n for x in c)
    def fur(p, r, rng, colf, streak=0.18):
        x0, y0, w, h = r
        for yy in range(h):
            for xx in range(w):
                c = colf(xx / max(1, w - 1), yy / max(1, h - 1))
                if rng.random() < streak: c = mix(c, (0, 0, 0), 0.07)        # 털결 (어두운 가닥)
                if rng.random() < 0.06: c = mix(c, (255, 255, 255), 0.08)
                p.put(x0 + xx, y0 + yy, noise(c, rng))
    def side_grad(top, mid, bot):
        def f(s, t):
            if t < 0.35: return mix(top, mid, t / 0.35)
            if t > 0.7: return mix(mid, bot, (t - 0.7) / 0.3)
            return mid
        return f
    def body(role):
        def paint(p, r, face, rng):
            if face == "top": col = lambda s, t: C["dorsal"]
            elif face == "bottom": col = lambda s, t: C["belly"]
            elif role == "ruff" or (role == "chest" and face == "front"): col = lambda s, t: mix(C["base"], C["belly"], 0.35 + 0.5 * t) if not C["saddle"] else C["belly"]
            else: col = side_grad(C["dorsal"], C["base"], C["belly"])
            if C["saddle"] and role in ("chest", "loin", "hips") and face != "bottom":     # 비글: 검은 안장
                base = col
                col = lambda s, t, base=base: C["saddle"] if face == "top" or t < 0.55 else mix(C["base"], C["belly"], min(1, (t - 0.55) * 3))
                if role == "chest" and face == "front": col = lambda s, t: C["belly"]
            if C["saddle"] and role == "hips" and face == "back": col = lambda s, t: C["saddle"] if t < 0.4 else C["base"]
            fur(p, r, rng, col)
        return paint
    def neck(p, r, face, rng):
        if face in ("front", "bottom"): col = lambda s, t: mix(C["base"], C["belly"], 0.6)
        elif face == "back" or face == "top": col = lambda s, t: C["dorsal"]
        else: col = side_grad(C["dorsal"], C["base"], C["belly"])
        if C["saddle"]: col = lambda s, t: C["base"] if face != "front" else C["belly"]
        fur(p, r, rng, col)
    def skull(p, r, face, rng):
        x0, y0, w, h = r
        if face == "top": fur(p, r, rng, lambda s, t: C["dorsal"] if b == "husky" else C["base"])
        elif face == "bottom": fur(p, r, rng, lambda s, t: C["mask"])
        elif face == "front":
            def col(s, t):
                if b == "husky": return C["mask"] if t > 0.45 or abs(s - 0.5) < 0.12 * (1 - t) + 0.02 else C["dorsal"]
                if b == "beagle": return C["mask"] if abs(s - 0.5) < 0.13 else C["base"]
                return mix(C["base"], C["mask"], max(0, t - 0.4) * 1.4)
            fur(p, r, rng, col, 0.1)
            # 눈 (2×2 + 하이라이트) · 눈썹
            for ex in (0.24, 0.76):
                cx = x0 + int(ex * w); cy = y0 + int(0.42 * h)
                for dx in (-1, 0):
                    for dy in (0, 1): p.put(cx + dx, cy + dy, C["eye"] if b != "husky" else (C["eye"] if dy == 0 else (40, 70, 110)))
                p.put(cx - 1, cy, (250, 250, 250))
                p.put(cx - 1, cy + 2, mix(C["base"], (0, 0, 0), 0.35)); p.put(cx, cy + 2, mix(C["base"], (0, 0, 0), 0.25))
                bc = (60, 46, 36) if b in ("jindo_yellow", "retriever", "beagle") else (C["dorsal"] if b == "husky" else (196, 184, 160))
                p.put(cx - 1, cy - 2, bc); p.put(cx, cy - 2, bc)
        elif face == "back": fur(p, r, rng, lambda s, t: C["dorsal"] if b in ("husky",) else C["base"])
        else:
            fur(p, r, rng, lambda s, t: (C["dorsal"] if b == "husky" and t < 0.5 else mix(C["base"], C["mask"], max(0, t - 0.5))))
    def cheek(p, r, face, rng):
        fur(p, r, rng, lambda s, t: mix(C["base"], C["mask"], 0.5 + 0.5 * t) if b != "husky" else C["mask"])
    def muzzle(p, r, face, rng):
        x0, y0, w, h = r
        mcol = C["mask"] if b in ("husky", "beagle", "jindo_white") else mix(C["base"], C["mask"], 0.7)
        if face == "top" and b == "retriever": mcol = C["base"]
        fur(p, r, rng, lambda s, t: mcol, 0.08)
        if face in ("left", "right", "front"):                      # 입술선 (아래 가장자리 어둡게)
            for xx in range(w): p.put(x0 + xx, y0 + h - 1, mix(p.img.getpixel((x0 + xx, y0 + h - 1))[:3], (54, 34, 34), 0.55))
        if face == "top" and b == "beagle":
            pass
    def nose(p, r, face, rng):
        x0, y0, w, h = r
        for yy in range(h):
            for xx in range(w): p.put(x0 + xx, y0 + yy, noise(C["nose"], rng, 4))
        if face == "front" and w >= 4:
            p.put(x0 + 1, y0 + h - 1, (8, 6, 6)); p.put(x0 + w - 2, y0 + h - 1, (8, 6, 6))
            p.put(x0 + 1, y0, (90, 86, 86))
    def jaw(p, r, face, rng):
        x0, y0, w, h = r
        if face == "top":
            for yy in range(h):
                for xx in range(w): p.put(x0 + xx, y0 + yy, noise((150, 70, 74), rng, 6))      # 입 안
            return
        fur(p, r, rng, lambda s, t: C["mask"] if b != "retriever" else mix(C["base"], C["mask"], 0.6), 0.05)
    def tongue(p, r, face, rng):
        x0, y0, w, h = r
        for yy in range(h):
            for xx in range(w): p.put(x0 + xx, y0 + yy, noise((222, 112, 118) if face != "bottom" else (190, 90, 96), rng, 5))
        if face == "top" and w > 2:
            for yy in range(h): p.put(x0 + w // 2, y0 + yy, (196, 92, 98))
    def ear(kind):
        def paint(p, r, face, rng):
            inner = kind == "in" or (kind == "flop" and face == "right" and False)
            if kind == "in": fur(p, r, rng, lambda s, t: mix(C["ear_in"], C["ear"], 0.25 + 0.5 * abs(s - 0.5) * 2), 0.05)
            else: fur(p, r, rng, lambda s, t: mix(C["ear"], (0, 0, 0), 0.1 * t) if kind != "tip" else mix(C["ear"], (0, 0, 0), 0.18))
        return paint
    def leg(role):
        def paint(p, r, face, rng):
            if role == "thigh": col = side_grad(C["dorsal"] if not C["saddle"] else C["base"], C["base"], C["leg"])
            elif role == "upper": col = side_grad(C["base"], C["base"], C["leg"])
            else: col = lambda s, t: C["leg"]
            if b == "husky" and role in ("thigh", "upper") and face in ("left", "right"): col = side_grad(C["base"], C["base"], C["leg"])
            if b == "beagle" and role == "thigh": col = lambda s, t: C["base"] if t < 0.5 else C["leg"]
            if C["feather"] and face == "back" and role in ("thigh", "leg", "upper", "legl"): col = lambda s, t: C["feather"]
            fur(p, r, rng, col)
        return paint
    def paw(p, r, face, rng):
        x0, y0, w, h = r
        if face == "bottom":
            for yy in range(h):
                for xx in range(w): p.put(x0 + xx, y0 + yy, noise((52, 40, 40), rng, 5))          # 발바닥
            return
        fur(p, r, rng, lambda s, t: C["leg"], 0.05)
        if face in ("front", "top"):                                                                  # 발가락 사이 선
            for i in (1, 2):
                xx = x0 + int(i * w / 3)
                for yy in range(h): p.put(xx, y0 + yy, mix(C["leg"], (0, 0, 0), 0.35))
        if face == "front":
            for xx in range(0, w, 2): p.put(x0 + xx, y0 + h - 1, (70, 60, 56))                       # 발톱
    def tail(tip):
        def paint(p, r, face, rng):
            if tip and C["tip"]: col = lambda s, t: C["tip"]
            elif C["saddle"]: col = lambda s, t: C["saddle"] if face != "bottom" else C["base"]
            elif C["feather"] and face == "bottom": col = lambda s, t: C["feather"]
            else: col = lambda s, t: C["dorsal"] if face == "top" else (C["belly"] if face == "bottom" and b in ("husky",) else C["base"])
            fur(p, r, rng, col)
        return paint
    def collar(p, r, face, rng):
        x0, y0, w, h = r
        for yy in range(h):
            for xx in range(w): p.put(x0 + xx, y0 + yy, noise((150, 40, 34) if 0 < yy < h - 1 else (110, 28, 24), rng, 5))
        if face == "front" and w >= 6:                                                                # 쇠 고리 + 인식표
            cx = x0 + w // 2
            for dy in range(h): p.put(cx, y0 + dy, (196, 190, 170)); p.put(cx - 1, y0 + dy, (150, 146, 130))
    return {"chest": body("chest"), "ruff": body("ruff"), "loin": body("loin"), "hips": body("hips"), "neck": neck,
            "skull": skull, "cheek": cheek, "muzzle": muzzle, "nose": nose, "jaw": jaw, "tongue": tongue,
            "ear": ear("out"), "ear_in": ear("in"), "ear_tip": ear("tip"), "ear_f": ear("flop"),
            "thigh": leg("thigh"), "upper": leg("upper"), "leg": leg("leg"), "legl": leg("legl"), "paw": paw,
            "tail": tail(False), "tail_tip": tail(True), "collar": collar}

# ───────────────────────────────────────────── 만들기
def build():
    import copy
    parts = copy.deepcopy(PARTS)
    m = Mob("companion_dog", parts, None, tex_w=64, k=K)
    m.pack()
    out = {}
    for i, b in enumerate(BREEDS):
        m.painters = painters(b)
        pimg = m.paint(seed=300 + i)
        pimg.img.save(f"{TEX_DIR}/companion_dog_{b}.png")
        out[b] = pimg
    return m, out

def java_shape(m):
    """createBodyLayer + 필드 · 생성자 부분"""
    names, fields, ctor, defs = [], [], [], []
    def emit(p, parent_var, parent_field):
        n = p["name"]; names.append(n)
        fields.append(f"\tpublic final ModelPart {n};")
        ctor.append(f'\t\tthis.{n} = {parent_field}.getChild("{n}");')
        b = "CubeListBuilder.create()"
        for c in p["cubes"]:
            o, s = c["o"], c["s"]
            b += f'\n\t\t\t\t.texOffs({c["uv"][0]}, {c["uv"][1]}).addBox({o[0]}F, {o[1]}F, {o[2]}F, {s[0]}F, {s[1]}F, {s[2]}F)'
        pv, rt = p["pivot"], p["rot"]
        defs.append(f'\t\tPartDefinition {n} = {parent_var}.addOrReplaceChild("{n}", {b},\n\t\t\t\tPartPose.offsetAndRotation({pv[0]}F, {pv[1]}F, {pv[2]}F, {rt[0]:.4f}F, {rt[1]:.4f}F, {rt[2]:.4f}F));')
        for ch in p["children"]: emit(ch, n, "this." + n)
    for p in m.parts: emit(p, "root", "root")
    return names, "\n".join(fields), "\n".join(ctor), "\n".join(defs), m.tex_w, m.tex_h

def bbmodel(m, tex_png):
    """Blockbench modded entity (박스 UV). 좌표: x_bb = -x, y_bb = 24 - y, z 같음, 회전 x·y 부호 반대"""
    import base64, uuid
    els, outl = [], []
    def walk(p, abs_pv):
        pv = (abs_pv[0] + p["pivot"][0], abs_pv[1] + p["pivot"][1], abs_pv[2] + p["pivot"][2])
        org = [-pv[0], 24 - pv[1], pv[2]]
        rot = [-math.degrees(p["rot"][0]), -math.degrees(p["rot"][1]), math.degrees(p["rot"][2])]
        g = {"name": p["name"], "origin": org, "rotation": rot, "uuid": str(uuid.uuid4()), "export": True, "isOpen": False, "visibility": True, "children": []}
        for c in p["cubes"]:
            o, s = c["o"], c["s"]
            x0, x1 = -(pv[0] + o[0] + s[0]), -(pv[0] + o[0])
            y0, y1 = 24 - (pv[1] + o[1] + s[1]), 24 - (pv[1] + o[1])
            z0, z1 = pv[2] + o[2], pv[2] + o[2] + s[2]
            u = str(uuid.uuid4())
            els.append({"name": c["mat"], "box_uv": True, "rescale": False, "from": [x0, y0, z0], "to": [x1, y1, z1], "autouv": 0,
                        "color": 0, "origin": org, "uv_offset": list(c["uv"]), "uuid": u, "type": "cube", "faces": {
                            f: {"uv": [0, 0, 0, 0], "texture": 0} for f in ("north", "east", "south", "west", "up", "down")}})
            g["children"].append(u)
        for ch in p["children"]: g["children"].append(walk(ch, pv))
        return g
    for p in m.parts: outl.append(walk(p, (0, 0, 0)))
    b64 = base64.b64encode(open(tex_png, "rb").read()).decode()
    return {"meta": {"format_version": "4.10", "model_format": "modded_entity", "box_uv": True}, "name": "companion_dog", "model_identifier": "companion_dog",
            "resolution": {"width": m.tex_w, "height": m.tex_h}, "elements": els, "outliner": outl,
            "textures": [{"name": "companion_dog_jindo_white.png", "id": "0", "width": m.tex_w * K, "height": m.tex_h * K, "uv_width": m.tex_w, "uv_height": m.tex_h,
                          "source": "data:image/png;base64," + b64, "uuid": "00000000-0000-4000-8000-000000000001"}]}

def hide_for(b):
    up = BREEDS[b]["up"]
    h = {"collar": False}
    for s in "rl":
        for n in (f"ear_{s}_up", f"ear_{s}_up_tip"): h[n] = up
        for n in (f"ear_{s}_flop", f"ear_{s}_flop_tip"): h[n] = not up
    return h
TAILPOSE = {"jindo_white": (-55, -55, -45, -30), "jindo_yellow": (-55, -55, -45, -30), "husky": (-20, -8, 0, 0),
            "retriever": (48, 10, 5, 0), "beagle": (-35, -12, 0, 0)}

def render_views(m, pimg, b, posef=None, scale=9):
    """정면 · 측면(오른쪽) · 후면"""
    m.painter = pimg
    vis = hide_for(b)
    saved = {}
    def strip(parts):
        out = []
        for p in parts:
            if vis.get(p["name"], True) is False: continue
            q = dict(p); q["children"] = strip(p["children"]); out.append(q)
        return out
    full = m.parts
    m.parts = strip(full)
    pose = {}
    tp = TAILPOSE[b]
    for i, n in enumerate(("tail1", "tail2", "tail3", "tail4")):
        p = find(full, n); pose[n] = (p["rot"][0] - D(tp[i]), p["rot"][1], p["rot"][2])
    if posef: pose.update(posef(full))
    ims = [m.render(yaw=yw, pitch=0.0, scale=scale, pose=pose) for yw in (0.0, -math.pi / 2, math.pi)]
    m.parts = full
    return ims
def find(parts, n):
    for p in parts:
        if p["name"] == n: return p
        r = find(p["children"], n)
        if r: return r

if __name__ == "__main__":
    m, imgs = build()
    names, fields, ctor, defs, tw, th = java_shape(m)
    json.dump({"names": names, "tex": [tw, th]}, open(f"{DOC}/_shape.json", "w"))
    open(f"{DOC}/_fields.java.part", "w").write(fields)
    open(f"{DOC}/_ctor.java.part", "w").write(ctor)
    open(f"{DOC}/_defs.java.part", "w").write(defs)
    json.dump(bbmodel(m, f"{TEX_DIR}/companion_dog_jindo_white.png"), open(f"{DOC}/companion_dog.bbmodel", "w"))
    # 3면도 (견종 5종)
    rows = []
    for b in BREEDS:
        ims = render_views(m, imgs[b], b)
        rows.append(ims)
    Wc = max(im.width for r in rows for im in r) + 20; Hc = max(im.height for r in rows for im in r) + 20
    sheet = Image.new("RGBA", (Wc * 3 + 140, Hc * len(rows) + 40), (34, 36, 42, 255))
    d = ImageDraw.Draw(sheet); FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 16)
    for j, lab in enumerate(("정면", "측면(오른쪽)", "후면")): d.text((140 + j * Wc + Wc // 2 - 20, 10), lab, fill=(230, 230, 230), font=FONT)
    for i, (b, r) in enumerate(zip(BREEDS, rows)):
        d.text((10, 40 + i * Hc + Hc // 2), b, fill=(230, 230, 230))
        for j, im in enumerate(r):
            sheet.alpha_composite(im, (140 + j * Wc + (Wc - im.width) // 2, 30 + i * Hc + (Hc - im.height)))
    sheet.save(f"{DOC}/companion_dog_v2_3면도.png")
    print("ok tex", tw, th, "parts", len(names))

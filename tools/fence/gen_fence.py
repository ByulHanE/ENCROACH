"""v4 5단계 (요구 #131): 연결 담장 5종 — 모델(멀티파트 블록 상태)·텍스처(64px)·아이템 모델·전리품·언어 생성.
steel_railing 보행 난간 / iron_fence 장식 철제 담장 / guardrail_beam W빔 가드레일 / barbed_wire 가시철선 / razor_wire 윤형 철조망.
옆 칸(북·동·남·서) 팔은 북쪽 모델을 돌려 쓰고, 대각선(북동·남동·남서·북서) 팔은 북동 모델(요소 y축 45° 회전)을 돌려 씀."""
import json, math, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
ROOT = "/home/claude/encroach/src/main/resources/assets/encroach"
DATA = "/home/claude/encroach/src/main/resources/data/encroach"
T = 64                                    # 텍스처 크기 (블록당 64px → 1/16 단위당 4px)
DIAG = 8 * math.sqrt(2)                   # 대각선 팔 길이

def rnd(seed): return np.random.default_rng(seed)
def noise(seed, base, amp, size=T):
    r = rnd(seed); n = r.normal(0, 1, (size, size))
    n = np.asarray(Image.fromarray(((n * 40 + 128).clip(0, 255)).astype(np.uint8)).filter(ImageFilter.GaussianBlur(0.8)), np.float32) / 128 - 1
    a = np.zeros((size, size, 4), np.float32); a[..., :3] = np.array(base, np.float32) + n[..., None] * amp; a[..., 3] = 255
    return a
def save(a, name):
    os.makedirs(f"{ROOT}/textures/block/prop", exist_ok=True)
    Image.fromarray(a.clip(0, 255).astype(np.uint8), "RGBA").save(f"{ROOT}/textures/block/prop/{name}.png")

# ------------------------------------------------------------------ 텍스처
def tex_all():
    # 아연 도금 강관 (난간): 밝은 회색 + 세로 결 + 점 녹
    a = noise(11, (176, 182, 186), 10)
    r = rnd(12)
    for x in range(T): a[:, x, :3] += r.normal(0, 4)
    for _ in range(18): x, y = r.integers(0, T, 2); a[max(0, y - 1):y + 2, max(0, x - 1):x + 2, :3] = a[max(0, y - 1):y + 2, max(0, x - 1):x + 2, :3] * 0.6 + np.array([140, 92, 60]) * 0.4
    a[:, :, :3] *= np.linspace(1.12, 0.86, T)[None, :, None]                 # 둥근 관 명암
    save(a, "link_steel")
    # 검은 연철 (장식 담장): 거의 검정 + 약한 녹
    a = noise(21, (34, 34, 38), 6)
    r = rnd(22)
    for _ in range(30): x, y = r.integers(0, T, 2); a[y:y + 2, x:x + 2, :3] = np.array([92, 56, 36])
    a[:, :, :3] *= np.linspace(1.25, 0.8, T)[None, :, None]
    save(a, "link_iron")
    # W빔 (가드레일): 가로 골 두 개, 볼트, 도금 얼룩
    a = noise(31, (168, 172, 174), 7)
    prof = np.array([0.82, 0.9, 1.05, 1.18, 1.1, 0.92, 0.78, 0.88, 1.05, 1.18, 1.1, 0.92, 0.8, 0.86, 0.95, 1.0])   # 위→아래 단면 명암
    for y in range(T): a[y, :, :3] *= prof[int(y / T * 16)]
    for bx in (6, 58):
        for by in (22, 42): ImageDraw.Draw(img := Image.fromarray(a.clip(0, 255).astype(np.uint8), "RGBA")).ellipse((bx - 2, by - 2, bx + 2, by + 2), fill=(90, 92, 96, 255)); a = np.asarray(img, np.float32)
    r = rnd(32)
    for _ in range(10): x, y = r.integers(0, T, 2); a[y:y + 3, x:x + 6, :3] *= 0.82
    save(a, "link_beam")
    # 가드레일 기둥 (어두운 강철 + 반사판)
    a = noise(41, (92, 96, 100), 8)
    a[6:14, 20:44, :3] = np.array([236, 150, 30]); a[8:12, 24:40, :3] = np.array([255, 220, 120])
    save(a, "link_post")
    # 가시철선: 투명 바탕, 띠 4줄(16px 간격)마다 꼬인 두 가닥 + 가시
    a = np.zeros((T, T, 4), np.float32)
    im = Image.fromarray(a.astype(np.uint8), "RGBA"); d = ImageDraw.Draw(im)
    for row in range(4):
        cy = row * 16 + 8
        for x in range(T):
            y1 = cy + 1.4 * math.sin(x / 64 * 2 * math.pi * 4); y2 = cy - 1.4 * math.sin(x / 64 * 2 * math.pi * 4)
            d.point((x, round(y1)), fill=(150, 154, 156, 255)); d.point((x, round(y2)), fill=(116, 118, 120, 255))
        for bx in range(4, T, 16):                                             # 가시 (X 모양)
            d.line((bx - 3, cy - 4, bx + 3, cy + 4), fill=(170, 172, 174, 255)); d.line((bx - 3, cy + 4, bx + 3, cy - 4), fill=(130, 132, 134, 255))
    save(np.asarray(im, np.float32), "link_barbed")
    # 윤형 철조망: 겹친 고리(타원) + 면도날 가시
    im = Image.new("RGBA", (T, T), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for k in range(-2, 11):
        cx = k * 7 + 2
        d.ellipse((cx - 9, 4, cx + 9, 60), outline=(184, 190, 194, 255), width=1)
        d.ellipse((cx - 8, 6, cx + 8, 58), outline=(120, 126, 130, 255), width=1)
        for t in np.linspace(0, 2 * math.pi, 9)[:-1]:
            px, py = cx + 9 * math.cos(t), 32 + 28 * math.sin(t)
            d.line((px - 1.5, py - 1, px + 1.5, py + 1), fill=(220, 224, 226, 255))
    save(np.asarray(im, np.float32), "link_razor")
    # 철망 (체인링크) 다시: 마름모 엮음, 도금선 명암 (64px)
    im = Image.new("RGBA", (T, T), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    P2 = 8
    for k in range(-T, 2 * T, P2):
        for y in range(T):
            x1 = k + y * 0.5; x2 = k + P2 - y * 0.5 + T
            for xx, c in ((x1, (196, 200, 204, 255)), (x2 % (T + P2) - P2 / 2, (150, 156, 160, 255))):
                xi = int(round(xx)) % T
                d.point((xi, y), fill=c)
    # 엮인 꼭짓점(겹치는 자리) 밝게
    a = np.asarray(im, np.float32)
    r = rnd(51)
    for _ in range(40): x, y = r.integers(0, T, 2); a[y, x, :3] = a[y, x, :3] * 0.7 + np.array([150, 100, 70]) * 0.3 if a[y, x, 3] > 0 else a[y, x, :3]
    save(a, "chain_link_mesh")
    a = noise(61, (170, 176, 180), 8)
    a[:, :, :3] *= np.linspace(1.15, 0.82, T)[None, :, None]
    save(a, "chain_link_pipe")

# ------------------------------------------------------------------ 모델 조각
def face_uv(face, f, t):
    x0, y0, z0 = f; x1, y1, z1 = t
    if face in ("north", "south"): return [x0, 16 - y1, x1, 16 - y0]
    if face in ("east", "west"): return [z0, 16 - y1, z1, 16 - y0]
    return [x0, z0, x1, z1]
def clampuv(uv):
    u0, v0, u1, v1 = uv
    def c(v): return max(0, min(16, v))
    if u1 - u0 > 16: u0, u1 = 0, 16
    if v1 - v0 > 16: v0, v1 = 0, 16
    if u0 < 0 or u1 > 16: sh = -u0 if u0 < 0 else 16 - u1; u0 += sh; u1 += sh
    if v0 < 0 or v1 > 16: sh = -v0 if v0 < 0 else 16 - v1; v0 += sh; v1 += sh
    return [round(c(u0), 3), round(c(v0), 3), round(c(u1), 3), round(c(v1), 3)]
def box(f, t, tex, faces=("north", "south", "east", "west", "up", "down"), rot=None, uv=None):
    e = {"from": [round(v, 4) for v in f], "to": [round(v, 4) for v in t], "faces": {}}
    for fc in faces: e["faces"][fc] = {"uv": clampuv(uv[fc] if uv and fc in uv else face_uv(fc, f, t)), "texture": "#" + tex}
    if rot: e["rotation"] = {"origin": rot[1], "axis": rot[0], "angle": rot[2]}
    return e
def diagonal(elems):
    """북쪽(z 0..8) 팔 요소를 북동 대각선 팔로: z 를 x 축으로 옮기고 길이를 √2 배, y 축 45° 회전"""
    out = []
    for e in elems:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        # 북쪽 팔: z 0(끝) → 8(가운데). 대각선 팔: x 8(가운데) → 8+DIAG(끝), 가로 폭(x) → z
        nx0 = 8 + (8 - z1) * DIAG / 8; nx1 = 8 + (8 - z0) * DIAG / 8
        f = [nx0, y0, x0]; t = [nx1, y1, x1]
        faces = {}
        mp = {"north": "east", "south": "west", "east": "south", "west": "north", "up": "up", "down": "down"}
        for fc, fd in e["faces"].items(): faces[mp[fc]] = dict(fd)
        if "rotation" in e:                                                      # 팔 축(z) 회전은 대각선에선 생략
            continue
        out.append({"from": [round(v, 4) for v in f], "to": [round(v, 4) for v in t], "faces": faces, "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": False}})
    return out

def model(name, tex, elems):
    os.makedirs(f"{ROOT}/models/block/prop", exist_ok=True)
    m = {"render_type": "minecraft:cutout", "ambientocclusion": False, "textures": dict(tex, particle=list(tex.values())[0]), "elements": elems}
    json.dump(m, open(f"{ROOT}/models/block/prop/{name}.json", "w"), indent=1)
    return m

KINDS = {}
def kind(name, tex, post, cap, side, side_top, center=None, center_always=False, diag_extra=None):
    KINDS[name] = dict(tex=tex, post=post, cap=cap, side=side, side_top=side_top, center=center)

# ---- 1. 보행 난간
S = "s"
kind("steel_railing", {"s": "encroach:block/prop/link_steel"},
     post=[box((7, 0, 7), (9, 16, 9), S)],
     cap=[box((6.6, 15.4, 6.6), (9.4, 16.4, 9.4), S)],
     side=[box((7.4, 7.6, 0), (8.6, 8.8, 8), S, ("east", "west", "up", "down")), box((7.5, 1.2, 0), (8.5, 2.2, 8), S, ("east", "west", "up", "down"))],
     side_top=[box((7.1, 14.6, 0), (8.9, 16, 8), S, ("east", "west", "up", "down"))])
# ---- 2. 장식 철제 담장 (창끝 살)
I = "i"
pick = [box((7.6, 0, c - 0.4), (8.4, 16, c + 0.4), I, ("north", "south", "east", "west")) for c in (1.5, 4, 6.5)]
spear = sum([[box((7.5, 15.6, c - 0.55), (8.5, 17, c + 0.55), I), box((7.75, 17, c - 0.3), (8.25, 18.2, c + 0.3), I)] for c in (1.5, 4, 6.5)], [])
kind("iron_fence", {"i": "encroach:block/prop/link_iron"},
     post=[box((6.6, 0, 6.6), (9.4, 16, 9.4), I)],
     cap=[box((6.2, 16, 6.2), (9.8, 16.8, 9.8), I), box((7, 16.8, 7), (9, 18.6, 9), I), box((7.6, 18.6, 7.6), (8.4, 20, 8.4), I)],
     side=[box((7.5, 2, 0), (8.5, 3, 8), I, ("east", "west", "up", "down")), box((7.5, 12.5, 0), (8.5, 13.5, 8), I, ("east", "west", "up", "down"))] + pick,
     side_top=spear)
# ---- 3. W빔 가드레일
B, P = "b", "p"
kind("guardrail_beam", {"b": "encroach:block/prop/link_beam", "p": "encroach:block/prop/link_post"},
     post=[box((7.1, 0, 7.2), (8.9, 11, 8.8), P), box((6.8, 6.2, 6.6), (9.2, 11.2, 9.4), P)],
     cap=[],
     side=[box((7.2, 6, 0), (8.8, 11.6, 8), B, ("east", "west", "up", "down"), uv={"east": [0, 4, 8, 12], "west": [8, 4, 16, 12], "up": [0, 0, 8, 2], "down": [0, 0, 8, 2]})],
     side_top=[], center=[box((7.2, 6, 7.2), (8.8, 11.6, 8.8), B)])
# ---- 4. 가시철선 (네 가닥)
W = "w"
def strand(y, row):
    v0 = row * 4
    return [box((8, y - 1, 0), (8, y + 1, 8), W, ("east", "west"), uv={"east": [0, v0 + 1, 8, v0 + 3], "west": [8, v0 + 1, 16, v0 + 3]}),
            box((7, y, 0), (9, y, 8), W, ("up", "down"), uv={"up": [0, v0 + 1.5, 8, v0 + 2.5], "down": [0, v0 + 1.5, 8, v0 + 2.5]})]
kind("barbed_wire", {"w": "encroach:block/prop/link_barbed", "s": "encroach:block/prop/link_steel"},
     post=[box((7.4, 0, 7.4), (8.6, 14.5, 8.6), S)], cap=[],
     side=strand(2.5, 0) + strand(6, 1) + strand(9.5, 2) + strand(13, 3), side_top=[],
     center=[box((7.6, 2, 7.6), (8.4, 13.5, 8.4), S)])
# ---- 5. 윤형 철조망 (겹친 면 + 팔 축 ±45° 면)
R = "r"
kind("razor_wire", {"r": "encroach:block/prop/link_razor"},
     post=[], cap=[],
     side=[box((8, 0, 0), (8, 12, 8), R, ("east", "west")), box((2, 6, 0), (14, 6, 8), R, ("up", "down")),
           box((8, 0, 0), (8, 12, 8), R, ("east", "west"), rot=("z", [8, 6, 4], 45)), box((8, 0, 0), (8, 12, 8), R, ("east", "west"), rot=("z", [8, 6, 4], -45))],
     side_top=[],
     center=[box((8, 0, 2), (8, 12, 14), R, ("east", "west")), box((2, 0, 8), (14, 12, 8), R, ("north", "south")), box((2, 6, 2), (14, 6, 14), R, ("up", "down"))])

def write_all():
    os.makedirs(f"{ROOT}/blockstates", exist_ok=True)
    lang = {}
    for name, k in KINDS.items():
        tex = k["tex"]
        parts = []
        if k["post"]: model(f"{name}_post", tex, k["post"]); parts.append({"when": {"post": "true"}, "apply": {"model": f"encroach:block/prop/{name}_post"}})
        if k["cap"]: model(f"{name}_cap", tex, k["cap"]); parts.append({"when": {"post": "true", "top": "true"}, "apply": {"model": f"encroach:block/prop/{name}_cap"}})
        if k["center"]: model(f"{name}_center", tex, k["center"]); parts.append({"apply": {"model": f"encroach:block/prop/{name}_center"}})
        model(f"{name}_side", tex, k["side"])
        model(f"{name}_diag", tex, diagonal(k["side"]))
        if k["side_top"]: model(f"{name}_side_top", tex, k["side_top"]); model(f"{name}_diag_top", tex, diagonal(k["side_top"]))
        for d, yr in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            parts.append({"when": {d: "true"}, "apply": {"model": f"encroach:block/prop/{name}_side", "y": yr}})
            if k["side_top"]: parts.append({"when": {d: "true", "top": "true"}, "apply": {"model": f"encroach:block/prop/{name}_side_top", "y": yr}})
        for d, yr in (("northeast", 0), ("southeast", 90), ("southwest", 180), ("northwest", 270)):
            parts.append({"when": {d: "true"}, "apply": {"model": f"encroach:block/prop/{name}_diag", "y": yr}})
            if k["side_top"]: parts.append({"when": {d: "true", "top": "true"}, "apply": {"model": f"encroach:block/prop/{name}_diag_top", "y": yr}})
        json.dump({"multipart": parts}, open(f"{ROOT}/blockstates/{name}.json", "w"), indent=1)
        # 아이템: 기둥 + 동서 팔 (+ 윗부분)
        el = list(k["post"]) + list(k["cap"]) + list(k["center"] or [])
        for yr in (90, 270):
            for e in k["side"] + k["side_top"]: el.append(rot_y(e, yr))
        os.makedirs(f"{ROOT}/models/item", exist_ok=True)
        json.dump({"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": dict(tex, particle=list(tex.values())[0]), "elements": el,
                   "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]}}},
                  open(f"{ROOT}/models/item/{name}.json", "w"), indent=1)
        os.makedirs(f"{DATA}/loot_table/blocks", exist_ok=True)
        json.dump({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"encroach:{name}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, open(f"{DATA}/loot_table/blocks/{name}.json", "w"), indent=1)
    names = {"steel_railing": ("보행 난간", "Steel Railing"), "iron_fence": ("장식 철제 담장", "Wrought Iron Fence"), "guardrail_beam": ("W빔 가드레일", "W-Beam Guardrail"),
             "barbed_wire": ("가시철선", "Barbed Wire"), "razor_wire": ("윤형 철조망", "Razor Wire")}
    for lang, idx in (("ko_kr", 0), ("en_us", 1)):
        p = f"{ROOT}/lang/{lang}.json"; dd = json.load(open(p, encoding="utf-8"))
        for n, v in names.items(): dd[f"block.encroach.{n}"] = v[idx]
        json.dump(dd, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

def rot_y(e, deg):
    """요소를 블록 가운데 기준 y 축으로 deg (시계, 위에서 봄) 돌림 — 90° 단위, 축 회전 요소는 그대로 근사"""
    e = json.loads(json.dumps(e))
    def R(p):
        x, y, z = p
        for _ in range(deg // 90): x, z = 16 - z, x
        return [x, y, z]
    a, b = R(e["from"]), R(e["to"])
    e["from"] = [min(a[i], b[i]) for i in range(3)]; e["to"] = [max(a[i], b[i]) for i in range(3)]
    mp = {"north": "east", "east": "south", "south": "west", "west": "north", "up": "up", "down": "down"}
    for _ in range(deg // 90): e["faces"] = {mp[k]: v for k, v in e["faces"].items()}
    if "rotation" in e:
        r = e["rotation"]; r["origin"] = R(r["origin"])
        if r["axis"] in ("x", "z") and (deg // 90) % 2 == 1: r["axis"] = "x" if r["axis"] == "z" else "z"
    return e

if __name__ == "__main__":
    tex_all(); write_all(); print("ok", list(KINDS))

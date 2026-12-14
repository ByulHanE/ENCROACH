"""굶주린 송곳니 덫 · 미끼 블록 모델 (12/12 모델 단계) — fang_design.PROPS 상자를 그대로 블록 모델(json) + 텍스처로 구움.
 좌표: 설계 px (y 아래 +, 바닥 y=24, 가운데 x=z=0) → 블록 모델 (x+8, 24-y, z+8). 면: 앞(-z)=north · 뒤=south · 오른(-x)=west · 왼=east.
 출력: blockstates/hungry_fang_<이름>.json · models/block/fang/<이름>.json · textures/block/fang/<이름>.png (64×64) · 미리보기 그림
 python3 tools/mobdocs/gangs/fang_blocks.py <미리보기 출력폴더>"""
import os, sys, json, random
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import fang_design as D
import ash_teeth_design as A
from PIL import Image, ImageDraw
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
RES = os.path.join(ROOT, "src/main/resources/assets/encroach")
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
BLOCKS = {"bear_trap": "bear_trap", "snare": "snare", "marker_knot": "marker_knot", "marker_bones": "marker_bones", "meat_bait": "meat_bait", "fake_crate": "fake_crate", "smoke_drum": "smoke_drum"}
os.makedirs(f"{RES}/models/block/fang", exist_ok=True); os.makedirs(f"{RES}/textures/block/fang", exist_ok=True)
FACE = {"north": "front", "south": "back", "west": "right", "east": "left", "up": "top", "down": "bottom"}
shapes = {}
for key, bid in BLOCKS.items():
    title, bx = D.PROPS[key]
    for TS in (64, 128):                                                          # 큰 소품(가짜 보급 상자)은 128
        R = random.Random(7)
        tex = Image.new("RGBA", (TS, TS), (0, 0, 0, 0))
        x = y = shelf = 0; elems = []; ok = True
        mn = [99, 99, 99]; mx = [-99, -99, -99]
        for name, f, t, fn in sorted(bx, key=lambda b: -((b[2][1] - b[1][1]) + (b[2][2] - b[1][2]))):
            w, h, d = (max(1, round(t[i] - f[i])) for i in range(3))
            nw, nh = 2 * (d + w), d + h
            if x + nw > TS: x, y, shelf = 0, y + shelf, 0
            if y + nh > TS: ok = False; break
            fr = A.face_rects(x, y, w, h, d)
            for face, (fx, fy, fw, fh) in fr.items(): tex.paste(fn(fw, fh, face, R).convert("RGBA"), (fx, fy))
            x += nw; shelf = max(shelf, nh)
            frm = [f[0] + 8, 24 - t[1], f[2] + 8]; to = [t[0] + 8, 24 - f[1], t[2] + 8]
            for i in range(3): mn[i] = min(mn[i], frm[i]); mx[i] = max(mx[i], to[i])
            faces = {}
            for mcf, our in FACE.items():
                fx, fy, fw, fh = fr[our]; k = TS / 16
                faces[mcf] = {"uv": [round(fx / k, 3), round(fy / k, 3), round((fx + fw) / k, 3), round((fy + fh) / k, 3)], "texture": "#t"}
            elems.append({"name": name, "from": [round(v, 3) for v in frm], "to": [round(v, 3) for v in to], "faces": faces})
        if ok: break
    assert ok, ("텍스처 넘침", key)
    tex.save(f"{RES}/textures/block/fang/{bid}.png")
    model = {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "ambientocclusion": False,
             "textures": {"t": f"encroach:block/fang/{bid}", "particle": f"encroach:block/fang/{bid}"}, "elements": elems}
    json.dump(model, open(f"{RES}/models/block/fang/{bid}.json", "w"), indent=1)
    json.dump({"variants": {f"facing={fc}": {"model": f"encroach:block/fang/{bid}", "y": yr} for fc, yr in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}},
              open(f"{RES}/blockstates/hungry_fang_{bid}.json", "w"), indent=1)
    shapes[bid] = [max(0, round(mn[0], 1)), 0, max(0, round(mn[2], 1)), min(16, round(mx[0], 1)), min(16, round(mx[1], 1)), min(16, round(mx[2], 1))]
print(json.dumps(shapes))
# 미리보기: 블록 텍스처를 입힌 등각 그림 (fang_design.iso 로 원래 상자와 같은 모양 · 텍스처 아틀라스 나란히)
cells = []
for key, bid in BLOCKS.items():
    cells.append((D.iso(D.PROPS[key][1]), Image.open(f"{RES}/textures/block/fang/{bid}.png").resize((256, 256), Image.NEAREST), D.PROPS[key][0].split(" — ")[0], bid))
W = 4 * 450 + 40; H = 2 * (470 + 300)
im = Image.new("RGB", (W, H), (33, 35, 41)); dr = ImageDraw.Draw(im)
dr.text((20, 14), "굶주린 송곳니 — 덫 · 미끼 · 가짜 보급 블록 모델 (위: 모델 · 아래: 블록 텍스처 64×64, 큰 것은 128×128)", font=A.font(22), fill=(236, 220, 190))
for i, (a, t, name, bid) in enumerate(cells):
    x = 20 + (i % 4) * 450; y = (i // 4) * 770
    im.paste(a, (x, y + 50), a)
    dr.rectangle([x + 80, y + 500, x + 336, y + 756], fill=(48, 50, 56)); im.paste(t, (x + 80, y + 500), t)
    dr.text((x + 10, y + 470), f"{name}  (encroach:hungry_fang_{bid})", font=A.font(15), fill=(230, 230, 235))
im.save(os.path.join(OUT, "hungry_fang_blocks.png"))

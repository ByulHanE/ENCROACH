"""검수: CompanionDogModel.java 의 createBodyLayer 를 읽어 다시 조립 → 같은 텍스처로 3면도 렌더 → 콘셉트(명세) 3면도와 픽셀 비교
python3 check_java.py → companion_dog_v2_모델렌더.png"""
import re, sys, math, copy
sys.path.insert(0, "/home/claude/encroach/tools/dog")
import build_dog as B
import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFont
src = open(B.JAVA).read()
parts = {}; roots = []
pat = re.compile(r'PartDefinition (\w+) = (\w+)\.addOrReplaceChild\("(\w+)", CubeListBuilder\.create\(\)(.*?),\s*PartPose\.offsetAndRotation\(([^)]*)\)\);', re.S)
for m in pat.finditer(src):
    var, par, name, cubes, pose = m.groups()
    cs = [tuple(float(v.rstrip("F")) for v in c) for c in re.findall(r'texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F\)', cubes)]
    pv = [float(v.strip().rstrip("F")) for v in pose.split(",")]
    p = {"name": name, "pivot": tuple(pv[:3]), "rot": tuple(pv[3:]), "cubes": [{"o": c[2:5], "s": c[5:8], "uv": (int(c[0]), int(c[1])), "mat": "x", "mirror": False} for c in cs], "children": []}
    parts[name] = p
    if par == "root": roots.append(p)
    else: parts[par]["children"].append(p)
m, imgs = B.build()
spec_parts = m.parts
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 16)
rows, diffs = [], []
for b in B.BREEDS:
    m.parts = spec_parts; a = B.render_views(m, imgs[b], b)
    m.parts = roots; j = B.render_views(m, imgs[b], b)
    rows.append(j)
    for x, y in zip(a, j):
        if x.size != y.size: diffs.append(999); continue
        diffs.append(np.abs(np.asarray(x, int) - np.asarray(y, int)).sum())
m.parts = spec_parts
Wc = max(im.width for r in rows for im in r) + 20; Hc = max(im.height for r in rows for im in r) + 20
sheet = Image.new("RGBA", (Wc * 3 + 140, Hc * len(rows) + 40), (24, 26, 30, 255)); d = ImageDraw.Draw(sheet)
for k, lab in enumerate(("정면 (모델)", "측면 (모델)", "후면 (모델)")): d.text((140 + k * Wc + Wc // 2 - 40, 8), lab, fill=(230, 230, 230), font=FONT)
for i, (b, r) in enumerate(zip(B.BREEDS, rows)):
    d.text((10, 40 + i * Hc + Hc // 2), b, fill=(230, 230, 230), font=FONT)
    for k, im in enumerate(r): sheet.alpha_composite(im, (140 + k * Wc + (Wc - im.width) // 2, 30 + i * Hc + (Hc - im.height)))
sheet.save(f"{B.DOC}/companion_dog_v2_모델렌더.png")
print("parts", len(parts), "pixel diff per view", diffs)

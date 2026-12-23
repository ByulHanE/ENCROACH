"""반려견 자세 미리보기 (anim.py) — 측면 · 사선. python3 preview_anim.py → /tmp/dog_poses.png"""
import sys, math, copy
sys.path.insert(0, "/home/claude/encroach/tools/dog")
import build_dog as B
import dog_anim as anim
from PIL import Image, ImageDraw, ImageFont

FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 14)
m, imgs = B.build()
breed = sys.argv[1] if len(sys.argv) > 1 else "jindo_yellow"

def posed(W, limb=0, amt=0, age=10, look=(0, 0)):
    o = anim.pose(W, limb, amt, age, look)
    def f(parts):
        res = {}
        def walk(p):
            a = o.get(p["name"])
            r = p["rot"]
            tp = B.TAILPOSE[breed]
            base = list(r)
            if p["name"].startswith("tail"):
                i = int(p["name"][-1]) - 1; base[0] -= B.D(tp[i])
            if a:
                pv = p["pivot"]
                res[p["name"]] = (base[0] + a[0], base[1] + a[1], base[2] + a[2], 1, 1, 1, pv[0] + a[3], pv[1] + a[4], pv[2] + a[5])
            elif p["name"].startswith("tail"): res[p["name"]] = tuple(base)
            for c in p["children"]: walk(c)
        for p in parts: walk(p)
        return res
    return f

SETS = [("서기", {}), ("걷기", {"_w": (12, 0.5)}), ("속보", {"_w": (20, 0.8)}), ("질주", {"run": 1, "_w": (9, 1.0)}), ("질주2", {"run": 1, "_w": (14, 1.0)}),
        ("앉기", {"sit": 1}), ("엎드림", {"lie": 1}), ("배 보이기", {"belly": 1}), ("짖기", {"bark": 1, "lvl": 2}), ("짖기(턱)", {"bark": 1, "lvl": 3, "pulse": 1}),
        ("으르렁", {"growl": 1}), ("먹기", {"eat": 1}), ("낑낑", {"whine": 1}), ("냄새", {"sniff": 1}), ("경계", {"wary": 1}), ("쓰다듬기", {"pet": 1}),
        ("헥헥", {"pant": 1}), ("물기", {"bite": 1})]
if len(sys.argv) > 2: SETS = [s for s in SETS if s[0] in sys.argv[2:]]
import numpy as np
from mobgen import rot_matrix
def ground(posemap, parts, vis):
    lo = []
    def walk(p, M, t):
        if vis.get(p["name"], True) is False: return
        rt = posemap.get(p["name"], p["rot"])
        pv = np.array(rt[6:9] if len(rt) >= 9 else p["pivot"], float)
        M2 = M @ rot_matrix(*rt[:3]); t2 = t + M @ pv
        for c in p["cubes"]:
            o_, s_ = c["o"], c["s"]
            for i in range(8):
                q = np.array([o_[0] + s_[0] * (i & 1), o_[1] + s_[1] * ((i >> 1) & 1), o_[2] + s_[2] * ((i >> 2) & 1)])
                lo.append((t2 + M2 @ q)[1])
        for ch in p["children"]: walk(ch, M2, t2)
    for p in parts: walk(p, np.eye(3), np.zeros(3))
    return max(lo)
ims = []
for lab, W in SETS:
    w = dict(W); limb, amt = w.pop("_w", (0, 0))
    pf = posed(w, limb, amt)
    view = B.render_views(m, imgs[breed], breed, posef=pf, scale=7)[1]
    gy = ground(pf(m.parts), m.parts, B.hide_for(breed))
    ims.append((f"{lab} 발끝 {gy:.1f}", view))
cw = max(i.width for _, i in ims) + 10; chh = max(i.height for _, i in ims) + 30
cols = 6; rows = (len(ims) + cols - 1) // cols
sheet = Image.new("RGBA", (cw * cols, chh * rows), (34, 36, 42, 255)); d = ImageDraw.Draw(sheet)
for i, (lab, im) in enumerate(ims):
    x, y = (i % cols) * cw, (i // cols) * chh
    sheet.alpha_composite(im, (x + 5, y + chh - im.height - 4)); d.text((x + 6, y + 4), lab, fill=(230, 230, 230), font=FONT)
    d.line([(x, y + chh - 4), (x + cw, y + chh - 4)], fill=(90, 90, 90))
sheet.save("/tmp/dog_poses.png"); print("ok")

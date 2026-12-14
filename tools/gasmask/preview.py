"""방독면 아이템 미리보기: 아이템 모델(인벤토리 모습 · 크게) + 사람이 쓴 모습"""
import os, sys, json, math
import numpy as np
from PIL import Image, ImageDraw
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
sys.path.insert(0, os.path.join(ROOT, "tools/mobdocs/caravan_merchant")); sys.path.insert(0, os.path.join(ROOT, "tools/caravan"))
import preview_3view as PV, pack_model as PM, caravan_anim as A, scene3d as S3, merchant_design_v2 as D
def item_scene(name):
    m = json.load(open(os.path.join(ROOT, f"src/main/resources/assets/encroach/models/item/{name}.json")))
    tex = Image.open(os.path.join(ROOT, f"src/main/resources/assets/encroach/textures/item/{name}.png")).convert("RGBA")
    sc = S3.Scene()
    for e in m["elements"]:
        f0 = [e["from"][0], 16 - e["to"][1], e["from"][2]]; t0 = [e["to"][0], 16 - e["from"][1], e["to"][2]]   # y 아래로
        mp = {"north": "front", "south": "back", "west": "right", "east": "left", "up": "top", "down": "bottom"}
        fs = {}
        for k, fc in e["faces"].items():
            u0, v0, u1, v1 = fc["uv"]; fs[mp[k]] = tex.crop((int(u0), int(v0), int(u1), int(v1)))
        # 크기에 맞게 늘림
        w, h, d = t0[0] - f0[0], t0[1] - f0[1], t0[2] - f0[2]
        size = {"front": (w, h), "back": (w, h), "right": (d, h), "left": (d, h), "top": (w, d), "bottom": (w, d)}
        fs = {k: v.resize((max(1, round(size[k][0] * 8)), max(1, round(size[k][1] * 8))), Image.NEAREST) for k, v in fs.items()}
        M = A.T(-8, -16, -8)
        for kk, tx, a, b, c, dd, fc, cen in A.box_faces(M, f0, t0, 0, fs):
            ww, hh = tx.size
            sc.faces.append((np.array([a, b, dd, c]) * np.array([1, -1, 1]), np.array(tx.convert("RGBA")), [(0, 0), (ww, 0), (ww, hh), (0, hh)], False, cen * np.array([1, -1, 1])))
    return sc
def cam(sc, yaw, pitch, dist=120, fov=10, W=360, H=360):
    a, p = math.radians(yaw), math.radians(pitch)
    c = (math.sin(a) * math.cos(p) * dist, 8 + math.sin(p) * dist, -math.cos(a) * math.cos(p) * dist)
    return S3.render(sc, c, (0, 8, 0), W=W, H=H, fov=fov, sky=((40, 42, 48), (40, 42, 48)))
if __name__ == "__main__":
    im1 = cam(item_scene("gas_mask"), -25, 18); im2 = cam(item_scene("gas_mask"), 0, 5); im3 = cam(item_scene("gas_mask_filter"), -30, 20)
    # 사람이 쓴 모습: 방독면 벗은 상인 몸(배낭 없이) + 머리 방독면
    sc = S3.Scene(); pose = A.base_pose()
    sc.person(pose, PV.body_for(PM.skin_nomask), A.pack_boxes("head"), [], [], [], 0, 0, 0, ("back", 0, 0, 0))
    W = S3.place(0, 0, 0) @ S3.FLIP; F = A.frames(pose)
    for k, (par, piv, rot) in PM.KIDS.items():
        if par != "head": continue
        M = W @ F["head"] @ A.T(*piv) @ A.R3(*rot)
        for f0, t0, g, fs in A.pack_boxes(k):
            for kk, tex, a, b, c, d, fc, cen in A.box_faces(M, f0, t0, g, fs):
                w, h = tex.size; sc.faces.append((np.array([a, b, d, c]), np.array(tex.convert("RGBA")), [(0, 0), (w, 0), (w, h), (0, h)], False, cen))
    p1 = PV.shot(sc, -35, dist=200, h=29, tgt_h=27.5, fov=6.2, W=360, H=360); p2 = PV.shot(sc, -20, W=260, H=360, fov=5.6)
    ims = [(im1, "아이템 (3/4)"), (im2, "아이템 (정면)"), (im3, "방독면 필터"), (p1, "쓴 모습"), (p2, "쓴 모습 (전신)")]
    out = Image.new("RGB", (sum(i.width for i, _ in ims) + 10 * len(ims) + 10, 410), (33, 35, 41)); d = ImageDraw.Draw(out); x = 10
    for im, n in ims: out.paste(im, (x, 40)); d.text((x + im.width // 2, 22), n, font=D.font(17), fill=(230, 230, 235), anchor="mm"); x += im.width + 10
    out.save(sys.argv[1] if len(sys.argv) > 1 else "/tmp/gasmask_item.png"); print("ok")

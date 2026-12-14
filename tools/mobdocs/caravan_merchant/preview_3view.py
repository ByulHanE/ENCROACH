"""캐러밴 상인 3면도 (원근 렌더, 회전 마디 포함 · 12/11) — pack_model.py 의 상자 · 스킨 · 회전 마디(KIDS)를 그대로 써서
방독면 씀 / 벗음 두 줄 × (정면 · 3/4 · 측면 · 후면 · 얼굴 가까이) 를 그림.
python3 tools/mobdocs/caravan_merchant/preview_3view.py [출력.png]"""
import os, sys, math
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(HERE, "../../caravan"))
import pack_model as PM
import caravan_anim as A
import scene3d as S3
import merchant_design_v2 as D

SPEC = [("head", (-4, -8, -4), (4, 0, 4), 0, (0, 0, 8, 8, 8, 0, 8)), ("head", (-4, -8, -4), (4, 0, 4), 0.5, (32, 0, 8, 8, 8, 0, 8)),
        ("chest", (-4, 0, -2), (4, 6, 2), 0, (16, 16, 8, 12, 4, 0, 6)), ("waist", (-4, 6, -2), (4, 12, 2), 0, (16, 16, 8, 12, 4, 6, 12)),
        ("ra", (-3, -2, -2), (1, 4, 2), 0, (40, 16, 4, 12, 4, 0, 6)), ("ral", (-3, 0, -2), (1, 6, 2), 0, (40, 16, 4, 12, 4, 6, 12)),
        ("la", (-1, -2, -2), (3, 4, 2), 0, (32, 48, 4, 12, 4, 0, 6)), ("lal", (-1, 0, -2), (3, 6, 2), 0, (32, 48, 4, 12, 4, 6, 12)),
        ("rl", (-2, 0, -2), (2, 6, 2), 0, (0, 16, 4, 12, 4, 0, 6)), ("rll", (-2, 0, -2), (2, 6, 2), 0, (0, 16, 4, 12, 4, 6, 12)),
        ("ll", (-2, 0, -2), (2, 6, 2), 0, (16, 48, 4, 12, 4, 0, 6)), ("lll", (-2, 0, -2), (2, 6, 2), 0, (16, 48, 4, 12, 4, 6, 12))]
def body_for(skin): return [(p, f0, t0, g, A.faces_of(skin, *uv)) for p, f0, t0, g, uv in SPEC]
FRAME = {"head": "head", "neck": "chest"}

def scene(mask):
    sc = S3.Scene()
    pose = A.base_pose()
    head = [b for b in A.pack_boxes("head")] if mask else []
    sc.person(pose, body_for(PM.skin if mask else PM.skin_nomask), head, A.PACK_ARM, A.PACK_BODY, A.PACK_DANGLE, 0, 0, 0, ("back", 0, 0, 0))
    W = S3.place(0, 0, 0) @ S3.FLIP; F = A.frames(pose)
    groups = [("neck", None)] if not mask else []
    for k, (par, piv, rot) in PM.KIDS.items():
        if (par == "head") == mask: groups.append((k, (par, piv, rot)))
    for k, info in groups:
        if info is None: M = W @ F["chest"]
        else:
            par, piv, rot = info
            M = W @ F[FRAME[par]] @ A.T(*piv) @ A.R3(*rot)
        for f0, t0, g, fs in A.pack_boxes(k):
            for kk, tex, a, b, c, d, fc, cen in A.box_faces(M, f0, t0, g, fs):
                w, h = tex.size
                sc.faces.append((np.array([a, b, d, c]), np.array(tex.convert("RGBA")), [(0, 0), (w, 0), (w, h), (0, h)], False, cen))
    return sc

def shot(sc, yaw_deg, dist=420, h=17, tgt_h=17, fov=5.2, W=300, H=440):
    a = math.radians(yaw_deg)
    cam = (math.sin(a) * -dist * -1, h, -math.cos(a) * dist)      # yaw 0 = 정면(북쪽에서 남쪽을 봄 → 사람 앞)
    return S3.render(sc, cam, (0, tgt_h, 0), W=W, H=H, fov=fov, sky=((40, 42, 48), (40, 42, 48)))

def row(mask, label):
    sc = scene(mask)
    ims = [shot(sc, 0), shot(sc, -35), shot(sc, -90), shot(sc, 180),
           shot(sc, -30, dist=200, h=29, tgt_h=27, fov=6.2, W=300, H=440), shot(sc, -90, dist=200, h=28.5, tgt_h=27, fov=6.2, W=300, H=440)]
    names = ["정면", "3/4", "측면", "후면", "얼굴 3/4", "얼굴 옆"]
    out = Image.new("RGB", (160 + sum(i.width for i in ims) + 10 * len(ims), ims[0].height + 40), (33, 35, 41))
    d = ImageDraw.Draw(out); x = 160
    for im, n in zip(ims, names):
        out.paste(im, (x, 34)); d.text((x + im.width // 2, 16), n, font=D.font(17), fill=(230, 230, 235), anchor="mm"); x += im.width + 10
    d.text((12, out.height // 2), label, font=D.font(17), fill=(240, 200, 120))
    return out

if __name__ == "__main__":
    a, b = row(True, "방독면\n씀"), row(False, "방독면\n벗음\n(목에 검)")
    o = Image.new("RGB", (a.width, a.height + b.height), (33, 35, 41)); o.paste(a, (0, 0)); o.paste(b, (0, a.height))
    path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "caravan_merchant_mask_3d.png")
    o.save(path); print(path, o.size)

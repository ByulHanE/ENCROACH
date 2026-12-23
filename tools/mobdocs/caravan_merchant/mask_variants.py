"""캐러밴 상인 방독면 다른 외형 시안 (12/11) — 게임 파일은 건드리지 않고 미리보기만. 2차: 양쪽 필터 필수 (사용자)
3차(원래 높이): H 뒤로 꺾인 슬림 / I 아래로 처진 쌍둥이 캔 / J 호스로 이은 필터 / K 각진 택티컬
python3 tools/mobdocs/caravan_merchant/mask_variants.py"""
import os, sys, math
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(HERE, "../../caravan"))
import pack_model as PM
import caravan_anim as A
import scene3d as S3
import merchant_design_v2 as D
import preview_3view as PV

RUB, RUB_L, RUB_D = PM.RUB, PM.RUB_L, PM.RUB_D
OLV, OLV_L, OLV_D = PM.OLV, PM.OLV_L, PM.OLV_D
px = PM._px
def solid(c, top=None, k=3):
    def f(w, h, face):
        im = Image.new("RGBA", (w, h))
        for j in range(h):
            for i in range(w): im.putpixel((i, j), px(top if (top and j == 0 and face != "bottom") else c, k))
        return im
    return f
def lens(w, h, face):                                                      # 둥근 렌즈: 테두리 고무 + 어두운 유리 + 반사 한 점
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w):
            edge = i in (0, w - 1) or j in (0, h - 1)
            im.putpixel((i, j), px(RUB_D if edge else (52, 70, 78), 2))
    if face == "front" and w >= 3 and h >= 3:
        for (i, j) in [(0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)]: im.putpixel((i, j), (0, 0, 0, 0))
        im.putpixel((1, 1), (150, 176, 186, 255))
    return im
def faces(fn, w, h, d):
    sz = {"front": (w, h), "back": (w, h), "left": (d, h), "right": (d, h), "top": (w, d), "bottom": (w, d)}
    return {k: fn(a, b, k) for k, (a, b) in sz.items()}
def box(f0, size, fn, g=0.0):
    w, h, d = size
    return ((f0[0], f0[1], f0[2]), (f0[0] + w, f0[1] + h, f0[2] + d), g, faces(fn, w, h, d))

STEEL, STEEL_L, RUST = (120, 124, 126), (168, 172, 172), (138, 82, 48)
TAPE = (170, 162, 140); ORG = (214, 110, 36)
def tex_can(w, h, face):                                                  # 깡통 필터: 강철 + 녹 + 테이프 띠, 앞면은 구멍 뚫은 뚜껑
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), px(RUST if (i * 7 + j * 5) % 11 == 0 else STEEL, 6))
    if face == "front":
        for i in range(w):
            for j in range(h):
                if i in (0, w - 1) or j in (0, h - 1): im.putpixel((i, j), px(STEEL_L, 4))
                elif (i + j) % 2 == 0: im.putpixel((i, j), px((40, 40, 40), 2))
    elif face not in ("back",) and h >= 2:
        for i in range(w): im.putpixel((i, h // 2), px(TAPE, 4))
    return im
def tex_pancake(w, h, face):                                              # 납작 원반 필터: 주황 테 + 올리브 그물
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), px(ORG, 4))
    if face == "front":
        for i in range(w):
            for j in range(h):
                if (i in (0, w - 1)) and (j in (0, h - 1)): im.putpixel((i, j), (0, 0, 0, 0))
                elif not (i in (0, w - 1) or j in (0, h - 1)): im.putpixel((i, j), px(OLV_D if (i + j) % 2 else OLV, 3))
    return im
def tex_rib(w, h, face):                                                  # 둥근 캔 필터 (골 무늬)
    im = Image.new("RGBA", (w, h))
    for j in range(h):
        for i in range(w): im.putpixel((i, j), px(OLV, 4))
    if face in ("left", "right", "top", "bottom"):
        for j in range(h):
            for i in range(w):
                if i % 2 == 0: im.putpixel((i, j), px(OLV_D, 3))
    if face == "front":
        for i in range(w):
            for j in range(h):
                if (i in (0, w - 1)) and (j in (0, h - 1)): im.putpixel((i, j), px(OLV_D, 2))
                elif i in (0, w - 1) or j in (0, h - 1): im.putpixel((i, j), px(OLV_L, 3))
                else: im.putpixel((i, j), px((40, 42, 34), 2))
    return im
def tex_taped_body(w, h, face):
    im = PM.tex_mask_body(w, h, face)
    if face == "front" and w >= 5:
        for j in range(h): im.putpixel((1, j), px(TAPE, 4))                 # 테이프로 때운 자국
    return im
def two(fr, piv_x, piv_y, piv_z, rx, ry, boxes_fn):
    return [(fr, (-piv_x, piv_y, piv_z), (rx, ry, 0), boxes_fn()), (fr, (piv_x, piv_y, piv_z), (rx, -ry, 0), boxes_fn())]

def hose(n=3):                                                              # 주름 호스: 1×1 마디를 조금씩 엇갈려 쌓음
    return lambda: [box((-0.5 - 0.15 * k, -0.5 + 0.35 * k, -1.0 - 0.9 * k), (1, 1, 1), solid(RUB_D if k % 2 else RUB, k=2), 0.12) for k in range(n)]
# (프레임 이름, 축 위치, 회전, 상자들) — 프레임 'head' 는 머리 지역 (y 아래, 앞 -z, 얼굴 앞면 z = -4). 3차: 원래 높이 + 양쪽 필터 필수
V = {
 "H 뒤로 꺾인 슬림 필터": [
    ("head", (0, 0, 0), (0, 0, 0), [box((-3, -3.2, -5.2), (6, 3, 1), PM.tex_mask_body, 0.1),
                                      box((-1, -2.6, -5.9), (2, 2, 1), PM.tex_mask_snout)]),
 ] + two("head", 3.4, -1.6, -4.4, -12, -18, lambda: [box((-1, -1, -0.6), (2, 2, 4), tex_rib)]) + two("head", 3.0, -1.6, -5.2, 0, 0, lambda: [box((-0.8, -0.8, -0.4), (2, 2, 1), solid(RUB_D))]),
 "I 아래로 처진 쌍둥이 캔": [
    ("head", (0, 0, 0), (0, 0, 0), [box((-3, -3.2, -5.2), (6, 3, 1), PM.tex_mask_body, 0.1),
                                      box((-1.5, -2.7, -5.9), (3, 2, 1), solid(RUB, RUB_L))]),
 ] + two("head", 1.6, -0.6, -5.4, 72, 8, lambda: [box((-1.5, -1.5, -3.6), (3, 3, 3), PM.tex_filter)]),
 "J 호스로 이은 필터": [
    ("head", (0, 0, 0), (0, 0, 0), [box((-3, -3.2, -5.2), (6, 3, 1), PM.tex_mask_body, 0.1),
                                      box((-1, -2.6, -5.9), (2, 2, 1), PM.tex_mask_snout)]),
 ] + two("head", 2.6, -1.6, -5.0, 35, 50, hose(3)) + two("head", 4.3, 0.6, -6.6, 40, 55, lambda: [box((-1.5, -1.5, -2.0), (3, 3, 3), tex_rib)]),
 "K 각진 택티컬": [
    ("head", (-1.4, -1.7, -5.0), (0, 28, 0), [box((-2.0, -1.6, -1.0), (3, 3, 1), solid(RUB, RUB_L), 0.1)]),
    ("head", (1.4, -1.7, -5.0), (0, -28, 0), [box((-1.0, -1.6, -1.0), (3, 3, 1), solid(RUB, RUB_L), 0.1)]),
    ("head", (0, 0, 0), (0, 0, 0), [box((-1, -3.0, -6.4), (2, 3, 1), PM.tex_mask_snout)]),
 ] + two("head", 3.4, -1.6, -4.6, 0, 62, lambda: [box((-1, -1.5, -2.2), (2, 3, 2), tex_can)]),
}

def scene_variant(parts):
    sc = S3.Scene(); pose = A.base_pose()
    sc.person(pose, PV.body_for(PM.skin), [], A.PACK_ARM, A.PACK_BODY, A.PACK_DANGLE, 0, 0, 0, ("back", 0, 0, 0))
    W = S3.place(0, 0, 0) @ S3.FLIP; F = A.frames(pose)
    for fr, piv, rot, boxes in parts:
        M = W @ F[fr] @ A.T(*piv) @ A.R3(*rot)
        for f0, t0, g, fs in boxes:
            for kk, tex, a, b, c, d, fc, cen in A.box_faces(M, f0, t0, g, fs):
                w, h = tex.size
                sc.faces.append((np.array([a, b, d, c]), np.array(tex.convert("RGBA")), [(0, 0), (w, 0), (w, h), (0, h)], False, cen))
    return sc

if __name__ == "__main__":
    rows = []
    cur = PV.scene(True)
    items = [("지금 (참고)", cur)] + [(k, scene_variant(v)) for k, v in V.items()]
    for name, sc in items:
        ims = [PV.shot(sc, 0, dist=200, h=28, tgt_h=27.5, fov=5.2, W=330, H=330), PV.shot(sc, -45, dist=200, h=29, tgt_h=27.5, fov=5.2, W=330, H=330),
               PV.shot(sc, -90, dist=200, h=28, tgt_h=27.5, fov=5.2, W=330, H=330), PV.shot(sc, -30, W=230, H=330, fov=5.6)]
        r = Image.new("RGB", (230 + sum(i.width for i in ims) + 8 * len(ims), 346), (33, 35, 41)); d = ImageDraw.Draw(r); x = 230
        for im in ims: r.paste(im, (x, 8)); x += im.width + 8
        d.text((14, 160), name, font=D.font(19), fill=(240, 200, 120))
        rows.append(r)
    head = Image.new("RGB", (rows[0].width, 40), (33, 35, 41)); dh = ImageDraw.Draw(head)
    for i, t in enumerate(["얼굴 정면", "얼굴 3/4", "얼굴 옆", "전신"]): dh.text((230 + i * 338 + (165 if i < 3 else 115), 22), t, font=D.font(17), fill=(220, 220, 225), anchor="mm")
    out = Image.new("RGB", (rows[0].width, 40 + sum(r.height for r in rows)), (33, 35, 41)); out.paste(head, (0, 0)); y = 40
    for r in rows: out.paste(r, (0, y)); y += r.height
    p = os.path.join(HERE, "mask_variants.png"); out.save(p); print(p, out.size)

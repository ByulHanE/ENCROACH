"""비질리아 3D 미리보기 (비스듬히 · 돌려 보기) — 실제 스킨 + 방탄복 + 둥근 실크 로브 + 3D 가면.
python3 tools/mobdocs/gangs/vigilia_preview3d.py <출력폴더>
  vigilia_plague_mask.png (역병 의사 가면 · 네 방향) · vigilia_robe_round.png (보스 · 신도 · 네 방향) · vigilia_turn.gif (돌려 보기 · 윤기)"""
import os, sys
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import ash_teeth_design as A
import vigilia_robe as VR
import vigilia_masks as VM
import vg_render3d as R3

BG = (104, 108, 116)

def skin_extra(key, inflate=True):
    img, head, p = VR.skin_of(key)
    ex = []
    for f, t, (u, v), (w, h, d), inf in A.PARTS:
        if inf and not inflate: continue
        f2 = tuple(a - inf for a in f); t2 = tuple(b + inf for b in t)
        ex.append((f2, t2, lambda W, H, face, R, u=u, v=v, w=w, h=h, d=d: A.uvface(img, u, v, w, h, d, face).convert("RGBA")))
    for name, f, t, fn in head:
        ex.append((f, t, fn))
    return ex, p

def figure(key, glint=None):
    boss = key == "priest"
    ex, p = skin_extra(key)
    parts = (VR.vigil_boss() if boss else VR.vigil_follower()) + VR.robe(boss, glint)
    if p.get("mask"): parts += VR.mask3d(p["mask"])
    return parts, ex

def label(d, x, y, s, sz=18): d.text((x, y), s, font=A.font(sz), fill=(20, 20, 24), anchor="mm")

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    os.makedirs(out, exist_ok=True)
    # 1) 역병 의사 가면 — 머리만 크게
    ex, _ = skin_extra("f_beak", inflate=False)
    ex = [e for e in ex if e[0][1] < -7.9 + 0.01 or True][:1]                       # 머리(검은 두건 스킨)만
    pm = VM.mask3d("beak")
    views = [(0, 4, "정면"), (-35, 14, "비스듬히"), (-90, 0, "옆"), (-150, 18, "뒤 비스듬히")]
    W, H = 560, 460
    im = Image.new("RGB", (W * 4, H + 70), BG); d = ImageDraw.Draw(im)
    d.text((20, 12), "역병 의사 가면 (신도) — 곡면 가죽판 · 튀어나온 둥근 고글 · 아래로 휜 긴 부리 (위 박음질 · 숨구멍 리벳) · 머리끈 · 버클   (상자 %d)" % len(pm), font=A.font(20), fill=(20, 20, 24))
    for i, (yw, pt, t) in enumerate(views):
        pic = R3.render(pm, yaw=yw, pitch=pt, S=26, center=(0, -3.5, -5.5), size=(W, H), extra=ex)
        im.paste(pic, (i * W, 44), pic); label(d, i * W + W // 2, H + 50, t)
    im.save(os.path.join(out, "vigilia_plague_mask.png"))
    # 2) 로브 — 보스 · 신도, 네 방향
    W, H = 400, 560
    im = Image.new("RGB", (W * 4, (H + 40) * 2 + 50), BG); d = ImageDraw.Draw(im)
    d.text((20, 12), "둥근 검은 실크 로브 — 단면이 둥근 통을 0.5px 띠로 쌓아 네모가 안 보이게 · 주름이 둘레를 따라 이어짐 (위: 보스 · 아래: 신도 역병 가면)", font=A.font(19), fill=(20, 20, 24))
    for r, key in enumerate(("priest", "f_beak")):
        parts, ex = figure(key)
        for i, (yw, pt, t) in enumerate(views):
            pic = R3.render(parts, yaw=yw, pitch=pt, S=14, center=(0, 6, 0), size=(W, H), extra=ex)
            y = 44 + r * (H + 40)
            im.paste(pic, (i * W, y), pic); label(d, i * W + W // 2, y + H + 14, ("보스 " if r == 0 else "신도 ") + t, 16)
    im.save(os.path.join(out, "vigilia_robe_round.png"))
    # 3) 돌려 보기 + 윤기 흐름
    frames = []
    figs = {k: figure(k) for k in ("priest", "f_beak")}
    N = 36
    for n in range(N):
        yw = -n * 360 / N
        g = n / (N - 1) * 1.15 - 0.05
        f = Image.new("RGB", (W * 2, H), BG)
        for c, key in enumerate(("priest", "f_beak")):
            parts = (VR.vigil_boss() if key == "priest" else VR.vigil_follower()) + VR.robe(key == "priest", g) + ([] if key == "priest" else VR.mask3d("beak"))
            pic = R3.render(parts, yaw=yw, pitch=10, S=14, center=(0, 6, 0), size=(W, H), extra=figs[key][1])
            f.paste(pic, (c * W, 0), pic)
        frames.append(f)
    frames[0].save(os.path.join(out, "vigilia_turn.gif"), save_all=True, append_images=frames[1:], duration=90, loop=0)
    print("ok")

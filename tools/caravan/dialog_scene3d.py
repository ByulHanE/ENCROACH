"""3인칭 대각선 대화 장면 — 한 월드에 상인 · 플레이어 · 캠프를 세우고 카메라 하나로 (12/10 4안).
상인: 칸 (0,0) 가운데, 북쪽(입구)을 봄. 플레이어: 2.4칸 앞(북쪽), 상인을 봄(남쪽). 두 사람을 잇는 선의 서쪽(-x)에서만 찍음 = 두 컷의 좌우가 같음.
 컷 A (상인이 말함): 플레이어 오른쪽(서쪽) 어깨 뒤 → 상인 얼굴
 컷 B (내가 말함): 상인 왼쪽(서쪽) 어깨 뒤 → 내 얼굴"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import scene3d as S
import caravan_anim as A
import camp_models as CM
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
def F(sz, b=False): return ImageFont.truetype(FB if b else FR, sz, index=1)
W, H = 1600, 900
MX, MZ = 8, 8                 # 상인 (칸 0,0 가운데)
PX, PZ = 8, -30               # 플레이어
EYE = 26                      # 눈높이 px (1.62칸)

def build():
    sc = S.Scene()
    g = Image.new("RGBA", (64, 64)); import random; R = random.Random(2)
    for y in range(64):
        for x in range(64):
            v = R.randint(-10, 10); g.putpixel((x, y), (104 + v, 92 + v, 70 + v, 255) if R.random() > 0.08 else (84, 74, 56, 255))
    sc.ground(g, size=48, tile=2)
    # 캠프 (CaravanEvents.LAYOUT, 입구 = 북쪽)
    sc.block(CM.awning(), 0, 0, 0, dy=16); sc.block(CM.display("a"), -1, -1); sc.block(CM.display("b"), 1, -1)
    sc.block(CM.cart(), 2, 2); sc.block(CM.drumfire(), -2, 2); sc.block(CM.lantern(False), -2, -2); sc.block(CM.banner(), 3, -3, 0, dy=16)
    # 먼 폐건물 (간단한 상자)
    con = Image.new("RGBA", (16, 16), (122, 124, 126, 255)); dd = ImageDraw.Draw(con)
    for yy in range(2, 16, 5):
        for xx in range(2, 16, 5): dd.rectangle([xx, yy, xx + 2, yy + 3], fill=(86, 90, 94, 255))
    class Box: pass
    for (x0, z0, w, d, h) in ((-420, -380, 120, 120, 260), (-160, -520, 160, 100, 360), (260, -460, 140, 140, 300), (480, -200, 100, 160, 220),
                              (-520, 120, 140, 120, 240), (300, 380, 160, 120, 280), (-200, 480, 120, 120, 320), (520, 260, 120, 120, 200)):
        t = np.array(con)
        for (pa, pb, pc, pd) in (((x0, h, z0), (x0 + w, h, z0), (x0 + w, 0, z0), (x0, 0, z0)), ((x0 + w, h, z0 + d), (x0, h, z0 + d), (x0, 0, z0 + d), (x0 + w, 0, z0 + d)),
                                  ((x0, h, z0 + d), (x0, h, z0), (x0, 0, z0), (x0, 0, z0 + d)), ((x0 + w, h, z0), (x0 + w, h, z0 + d), (x0 + w, 0, z0 + d), (x0 + w, 0, z0))):
            sc.faces.append((np.array([pa, pb, pc, pd], float), t, [(0, 0), (16 * w / 48, 0), (16 * w / 48, 16 * h / 48), (0, 16 * h / 48)], False, np.array([x0 + w / 2, h / 2, z0 + d / 2])))
    # 상인: 거래 손짓, 배낭은 땅에 (짐 푼 뒤)
    b = A.sample("CARAVAN_OFFER", 14, A.base_pose(14))
    sc.person(b, A.BODY, A.PACK_HEAD, A.PACK_ARM, A.PACK_BODY, A.PACK_DANGLE, MX, MZ, 0, ("ground",))
    # 플레이어 (시민 스킨으로 대신), 상인을 봄
    psk = Image.open("/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/state/citizen_3.png").convert("RGBA")
    UV = [(0, 0, 8, 8, 8, 0, 8), (32, 0, 8, 8, 8, 0, 8), (16, 16, 8, 12, 4, 0, 6), (16, 16, 8, 12, 4, 6, 12), (40, 16, 4, 12, 4, 0, 6), (40, 16, 4, 12, 4, 6, 12),
          (32, 48, 4, 12, 4, 0, 6), (32, 48, 4, 12, 4, 6, 12), (0, 16, 4, 12, 4, 0, 6), (0, 16, 4, 12, 4, 6, 12), (16, 48, 4, 12, 4, 0, 6), (16, 48, 4, 12, 4, 6, 12)]
    bodyP = [(part, f0, t0, g, A.faces_of(psk, *uvd)) for (part, f0, t0, g, _), uvd in zip(A.BODY, UV)]
    pb = A.base_pose(0); pb[0] = 6                                                          # 살짝 내려다봄 (상인 얼굴)
    sc.person(pb, bodyP, [], [], [], [], PX, PZ, 180)
    return sc

def shot(sc, who):
    if who == "merchant":     # 플레이어 오른쪽(서쪽) 어깨 뒤 45°
        cam = (PX - 15, EYE + 5, PZ - 17); tgt = (MX + 4, EYE - 5, MZ - 4)
    else:                     # 상인 왼쪽(서쪽) 어깨 뒤 45°
        cam = (MX - 15, EYE + 3, MZ + 17); tgt = (PX + 4, EYE - 5, PZ + 4)
    return S.render(sc, cam, tgt, W, H, fov=62)

def top(sc_path):
    """위에서 본 배치: 두 사람 · 카메라 두 곳 · 두 사람을 잇는 선"""
    im = Image.new("RGB", (420, 420), (48, 52, 58)); d = ImageDraw.Draw(im)
    s = 4.2; ox, oy = 210, 210
    P = lambda x, z: (ox + x * s / 2, oy + z * s / 2)
    for cx in range(-3, 4):
        for cz in range(-3, 4):
            x0, y0 = P(cx * 16, cz * 16); x1, y1 = P(cx * 16 + 16, cz * 16 + 16); d.rectangle([x0, y0, x1, y1], outline=(70, 76, 84))
    d.line([P(MX, MZ), P(PX, PZ)], fill=(200, 80, 60), width=2)
    for (x, z, lab, c) in ((MX, MZ, "상인", (224, 176, 32)), (PX, PZ, "나", (120, 190, 120))):
        x0, y0 = P(x, z); d.ellipse([x0 - 9, y0 - 9, x0 + 9, y0 + 9], fill=c); d.text((x0 + 12, y0 - 10), lab, font=F(16, True), fill=c)
    for (cam, tgt, lab) in (((PX - 15, PZ - 17), (MX + 4, MZ - 4), "컷 A"), ((MX - 15, MZ + 17), (PX + 4, PZ + 4), "컷 B")):
        x0, y0 = P(*cam); x1, y1 = P(*tgt)
        d.line([x0, y0, x0 + (x1 - x0) * 0.35, y0 + (y1 - y0) * 0.35], fill=(160, 200, 240), width=3)
        d.rectangle([x0 - 7, y0 - 7, x0 + 7, y0 + 7], fill=(160, 200, 240)); d.text((x0 - 50, y0 - 8), lab, font=F(15, True), fill=(160, 200, 240))
    d.text((10, 8), "위에서 본 모습 (북쪽 = 위, 입구)", font=F(15), fill=(220, 220, 220))
    d.text((10, 392), "빨간 선 = 두 사람을 잇는 선 · 카메라는 늘 서쪽", font=F(14), fill=(200, 180, 170))
    return im

if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import dialog_scene_mock as M
    sc = build()
    a = shot(sc, "merchant"); b = shot(sc, "player")
    a = M.ui(a, "박도현", ["…있긴 하지. 남쪽 다리 건너다 수레 하나를 털렸어.", "화물 꾸러미 세 개만 찾아다 주면 34장 쳐줄게."],
             ["맡을게. 다리 남쪽 어디쯤이야?", "다른 일은 없어?", "그 꾸러미 안엔 뭐가 들었는데?", "생각 좀 해 볼게."])
    b = M.ui(b, "나", ["가진 거 전부 내려놔."], ["!농담 아니야. 수레 열어.", "…그래, 농담이었어."], typing=False)
    t = top(None)
    a.paste(t, (W - 440, 90)) if False else None
    out = Image.new("RGB", (W, H * 2 + 20), (20, 22, 26)); out.paste(a, (0, 0)); out.paste(b, (0, H + 20))
    out.save("out/dialog_scene3d.png"); t.save("out/dialog_scene3d_top.png")
    out.resize((W * 3 // 4, (H * 2 + 20) * 3 // 4)).save("out/dialog_scene3d_small.png"); print("ok")

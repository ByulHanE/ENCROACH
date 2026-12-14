"""폴아웃 4식 대화 카메라 (12/10 5안) — 샷 정의 · 샷 안 움직임 · 컷 규칙. Java(CaravanDialogCamera)와 같은 수치로 옮길 것.
두 사람 머리 Pm(상인) · Pp(나), u = 나→상인 수평 단위, s = 카메라 쪽 옆 (180도 규칙: 모든 샷이 s 쪽), 위 = y. 단위 px (1칸 = 16).
샷:  A 상인 · 내 어깨 너머   B 나 · 상인 어깨 너머   C 상인 가까이(얼굴)   D 옆에서 둘 다   E 넓게 (시작 · 약탈 같은 큰 순간)
움직임(샷 안): 천천히 다가감(샷 길이 동안 거리 8%) · 옆으로 미끄러짐(0.05칸/초) · 손에 든 듯 아주 작은 흔들림(±0.25°)
컷: 샷이 블록 · 다른 사람에 가려지면(머리 사이 시선 검사) 다음 후보 샷으로 · 말하는 사람이 바뀌면 바로 컷 · 같은 사람이 4초 넘게 말하면 A↔C · 대답 고를 때는 상인 샷(듣는 얼굴) · 시작/끝은 0.6초 부드럽게 날아감"""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

def norm(v): v = np.array(v, float); return v / np.linalg.norm(v)
def shot(kind, Pm, Pp, side=1.0):
    Pm, Pp = np.array(Pm, float), np.array(Pp, float)
    u = Pm - Pp; u[1] = 0; u = norm(u)
    s = norm(np.cross(u, [0, 1, 0])) * side                     # 카메라 쪽 (선 오른쪽/왼쪽 하나로 고정)
    up = np.array([0, 1, 0.0]); mid = (Pm + Pp) / 2
    if kind == "A": return Pp - u * 11 + s * 19 + up * 3, Pm - u * 4 - up * 5 - s * 1
    if kind == "B": return Pm + u * 17 + s * 14 + up * 3, Pp + u * 4 - up * 5 + s * 2
    if kind == "C": return Pm - u * 26 + s * 9 + up * 1, Pm - u * 3 - up * 2
    if kind == "D": return mid + s * 30 + u * 6 + up * 2, mid - up * 5
    if kind == "E": return mid + s * 66 - u * 34 + up * 34, mid - up * 16
def moving(kind, Pm, Pp, t, dur, side=1.0, seed=0):
    """샷 안 움직임: t 초 (0~dur)"""
    cam, tgt = shot(kind, Pm, Pp, side)
    k = min(1.0, t / max(0.1, dur))
    ease = k * k * (3 - 2 * k) * 0.5 + k * 0.5
    d = tgt - cam
    cam = cam + d * 0.08 * ease                                   # 다가감
    lat = norm(np.cross(d, [0, 1, 0]))
    cam = cam + lat * (0.8 * t) * (1 if seed % 2 == 0 else -1)    # 미끄러짐 0.05칸/초 = 0.8 px/초
    sway = np.array([math.sin(t * 1.3 + seed) * 0.35, math.sin(t * 1.7 + seed * 2) * 0.25, 0])   # 손에 든 흔들림 (px)
    return cam + sway, tgt + sway * 0.5
def glide(a, b, k):
    k = k * k * (3 - 2 * k)
    return a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k

if __name__ == "__main__":
    import scene3d as S, dialog_scene3d as D3
    from PIL import Image, ImageDraw, ImageFont
    F = lambda sz, b=False: ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-%s.ttc" % ("Bold" if b else "Regular"), sz, index=1)
    sc = D3.build()
    Pm = (D3.MX, D3.EYE, D3.MZ); Pp = (D3.PX, D3.EYE, D3.PZ)
    side = 1.0
    # 스토리보드 (샷 6칸)
    cells = [("A 시작 — 상인 · 내 어깨 너머", "A", 0, 4), ("A 끝 — 4초 동안 다가감", "A", 4, 4), ("B — 내가 말할 때 (상인 어깨 너머)", "B", 1, 3),
             ("C — 상인이 길게 말할 때 (얼굴 가까이)", "C", 2, 4), ("D — 옆에서 둘 다 (흥정 · 반응)", "D", 1, 3), ("E — 넓게 (시작 · 약탈 확정)", "E", 1, 3)]
    w, h = 640, 360
    board = Image.new("RGB", (w * 3 + 40, (h + 40) * 2 + 60), (24, 26, 30)); bd = ImageDraw.Draw(board)
    bd.text((16, 12), "폴아웃 4식 대화 카메라 — 샷 5종 (모두 같은 쪽에서 찍음 · 말하는 사람이 바뀌면 컷)", font=F(22, True), fill=(240, 220, 160))
    for i, (lab, k, t, dur) in enumerate(cells):
        cam, tgt = moving(k, Pm, Pp, t, dur, side, i)
        img = S.render(sc, cam, tgt, w, h, fov=62)
        x, y = 10 + (i % 3) * (w + 10), 60 + (i // 3) * (h + 40)
        board.paste(img, (x, y)); bd.text((x + 4, y + h + 6), lab, font=F(18, True), fill=(230, 230, 230))
    board.save("out/dialog_camera_board.png")
    # 움직이는 미리보기: 1인칭 → (날아감) A → B → A → C → D → E → 1인칭
    seq = [("A", 3.0, "상인: 또 왔군. 오늘은 해독제가 좀 들어왔는데."), ("B", 2.0, "나: 혹시 내가 도울 일 있어?"), ("A", 2.5, "상인: …있긴 하지. 남쪽 다리 건너다 수레를 털렸어."),
           ("C", 3.0, "상인: 화물 꾸러미 세 개만 찾아다 주면 34장 쳐줄게."), ("D", 2.0, "나: 34장? 40장은 받아야겠는데."), ("B", 2.0, "나: 가진 거 전부 내려놔."), ("E", 2.0, "상인: …농담이지? (호위가 고개를 돌린다)")]
    FPS = 12; w, h = 480, 270
    frames = []
    fp_cam = (np.array(Pp, float) + np.array([0, 0, 1.0]) * 0, np.array(Pm, float))       # 1인칭 (내 눈 → 상인)
    first = moving("A", Pm, Pp, 0, 3, side, 0)
    for f in range(int(0.6 * FPS)):                                                         # 날아 들어감
        cam, tgt = glide(fp_cam, first, f / (0.6 * FPS))
        frames.append((S.render(sc, cam, tgt, w, h, fov=70 - 8 * f / (0.6 * FPS)), "대화 시작 — 0.6초 동안 카메라가 빠짐"))
    for si, (k, dur, line) in enumerate(seq):
        for f in range(int(dur * FPS)):
            cam, tgt = moving(k, Pm, Pp, f / FPS, dur, side, si)
            frames.append((S.render(sc, cam, tgt, w, h, fov=62), f"[{k}] " + line))
    last = moving("E", Pm, Pp, 2, 2, side, 6)
    for f in range(int(0.6 * FPS) + 1):
        cam, tgt = glide(last, fp_cam, f / (0.6 * FPS))
        frames.append((S.render(sc, cam, tgt, w, h, fov=62 + 8 * f / (0.6 * FPS)), "대화 끝 — 원래 시점으로"))
    out = []
    for img, cap in frames:
        im = img.copy(); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, w, 22], fill=(0, 0, 0)); d.rectangle([0, h - 34, w, h], fill=(0, 0, 0))
        d.text((8, h - 28), cap, font=F(14), fill=(240, 230, 200))
        out.append(im.convert("P", palette=Image.ADAPTIVE))
    out[0].save("out/dialog_camera.gif", save_all=True, append_images=out[1:], duration=int(1000 / FPS), loop=0)
    print("frames", len(out))

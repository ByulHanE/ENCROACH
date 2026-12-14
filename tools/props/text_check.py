"""오브젝트 글씨 겹침 · 넘침 검사 (요구 #184): specs17 · specs18 의 고해상도 재질을 면마다 그려 txt() 가 남긴 글자 상자끼리 겹치거나
면 밖으로 나가면 알려 줌. python3 tools/props/text_check.py [이름 ...]  → 문제 목록 + /tmp/text_check/*.png (문제 면, 상자 표시)"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageDraw
import specs17
from specs17 import ALL17
from specs18 import ALL18
from specs19 import ALL19
from core import DH
os.makedirs("/tmp/text_check", exist_ok=True)
FACE_WH = lambda b, f: {"north": (b.t[0] - b.f[0], b.t[1] - b.f[1]), "south": (b.t[0] - b.f[0], b.t[1] - b.f[1]), "east": (b.t[2] - b.f[2], b.t[1] - b.f[1]),
                        "west": (b.t[2] - b.f[2], b.t[1] - b.f[1]), "up": (b.t[0] - b.f[0], b.t[2] - b.f[2]), "down": (b.t[0] - b.f[0], b.t[2] - b.f[2])}[f]
def inter(a, b, pad=0):
    return max(0, min(a[2], b[2]) - max(a[0], b[0]) - pad) * max(0, min(a[3], b[3]) - max(a[1], b[1]) - pad)
bad = 0
names = set(sys.argv[1:])
for name, boxes, *_ in ALL17 + ALL18 + ALL19:
    if names and name not in names: continue
    seen = set()
    for bi, b in enumerate(boxes):
        fn = b.mat
        if not callable(fn) or not getattr(fn, "hires", False): continue
        for face in b.faces:
            key = (id(fn), face, FACE_WH(b, face))
            if key in seen: continue
            seen.add(key)
            w, h = FACE_WH(b, face); W, H = max(1, round(w * DH)), max(1, round(h * DH))
            specs17.LOG.clear()
            img = fn(W, H, face, b, 0)
            items = specs17.LOG.get(id(img), [])
            prob = []
            for i in range(len(items)):
                s1, a = items[i]
                if a[0] < -1 or a[1] < -1 or a[2] > W + 1 or a[3] > H + 1: prob.append(f"넘침 '{s1}'")
                if s1 != "[로고]" and a[3] - a[1] < 5: prob.append(f"작음 '{s1}' {a[3] - a[1]:.0f}px")
                for j in range(i + 1, len(items)):
                    s2, c = items[j]
                    if inter(a, c, 1) > 0: prob.append(f"겹침 '{s1}' × '{s2}'")
            if prob:
                bad += 1
                print(f"{name} #{bi} {face} {W}x{H}: " + " / ".join(prob))
                im = img.convert("RGBA").resize((W * 4, H * 4), Image.NEAREST); d = ImageDraw.Draw(im)
                for s1, a in items: d.rectangle([v * 4 for v in a], outline=(255, 0, 255, 255))
                im.save(f"/tmp/text_check/{name}_{bi}_{face}.png")
print("문제 면", bad)

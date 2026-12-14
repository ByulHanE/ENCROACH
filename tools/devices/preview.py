"""아이템 3D 모델 미리보기 (여러 텍스처 · 요소 회전 · 텍셀 단위로 그림) + 인벤토리 그림 → /tmp/devices.png"""
import json, math, sys
import numpy as np
from PIL import Image, ImageDraw
A = "/home/claude/encroach/src/main/resources/assets/encroach"
def tex(ref):
    p = ref.split(":")[1]
    im = Image.open(f"{A}/textures/{p}.png").convert("RGBA")
    if im.height > im.width: im = im.crop((0, 0, im.width, im.width))       # 애니메이션 첫 칸
    return im
def R(axis, a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a)
    return {"x": np.array([[1, 0, 0], [0, c, -s], [0, s, c]]), "y": np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]), "z": np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])}[axis]
FACE = {"north": lambda f, t: ((t[0], t[1], f[2]), (f[0], t[1], f[2]), (t[0], f[1], f[2])),
        "south": lambda f, t: ((f[0], t[1], t[2]), (t[0], t[1], t[2]), (f[0], f[1], t[2])),
        "west": lambda f, t: ((f[0], t[1], f[2]), (f[0], t[1], t[2]), (f[0], f[1], f[2])),
        "east": lambda f, t: ((t[0], t[1], t[2]), (t[0], t[1], f[2]), (t[0], f[1], t[2])),
        "up": lambda f, t: ((f[0], t[1], f[2]), (t[0], t[1], f[2]), (f[0], t[1], t[2])),
        "down": lambda f, t: ((f[0], f[1], t[2]), (t[0], f[1], t[2]), (f[0], f[1], f[2]))}
LIGHT = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.85, "east": 0.65, "west": 0.65}
def render(name, yaw, pitch, size=300, scale=16):
    m = json.load(open(f"{A}/models/item/{name}.json"))
    T = {k: tex(v) for k, v in m["textures"].items() if k != "particle"}
    V = R("x", pitch) @ R("y", yaw)
    im = Image.new("RGBA", (size, size), (40, 42, 48, 255)); d = ImageDraw.Draw(im)
    polys = []
    for e in m["elements"]:
        f, t = e["from"], e["to"]
        Rm, org = np.eye(3), np.zeros(3)
        if "rotation" in e: Rm = R(e["rotation"]["axis"], e["rotation"]["angle"]); org = np.array(e["rotation"]["origin"], float)
        for fn, fc in e["faces"].items():
            img = T[fc["texture"].lstrip("#")]; tw = img.width / 16
            u0, v0, u1, v1 = fc["uv"]
            a, b, c = (np.array(p, float) for p in FACE[fn](f, t))
            nu, nv = max(1, int(abs(u1 - u0) * tw)), max(1, int(abs(v1 - v0) * tw))
            for j in range(nv):
                for i in range(nu):
                    tx = int(min(u0, u1) * tw + i) if u1 >= u0 else int(u0 * tw - i - 1)
                    ty = int(v0 * tw + j)
                    px = img.getpixel((min(img.width - 1, tx), min(img.height - 1, ty)))
                    if px[3] < 20: continue
                    q = [a + (b - a) * (i + di) / nu + (c - a) * (j + dj) / nv for di, dj in ((0, 0), (1, 0), (1, 1), (0, 1))]
                    q = [V @ (Rm @ (p - org) + org - 8) for p in q]
                    nrm = np.cross(q[1] - q[0], q[3] - q[0])
                    pass
                    k = LIGHT[fn]
                    polys.append((sum(p[2] for p in q) / 4, [(size / 2 + p[0] * scale, size / 2 - p[1] * scale) for p in q], tuple(int(cc * k) for cc in px[:3])))
    for z, q, col in sorted(polys, key=lambda p: p[0]): d.polygon(q, fill=col)
    return im
if __name__ == "__main__":
    rows = []
    for name, icon in (("idh_tablet_device", "idh_tablet"), ("med_terminal_device", "med_terminal")):
        ims = [Image.open(f"{A}/textures/item/{icon}.png").convert("RGBA").resize((160, 160), Image.NEAREST)]
        ims += [render(name, y, p) for y, p in ((0, 0), (-30, 15), (35, 20), (180, 10))]
        rows.append(ims)
    sh = Image.new("RGBA", (300 * 5, 300 * len(rows)), (30, 32, 38, 255))
    for r, ims in enumerate(rows):
        for c, im in enumerate(ims): sh.alpha_composite(im, (c * 300 + (300 - im.width) // 2, r * 300 + (300 - im.height) // 2))
    sh.save("/tmp/devices.png"); print("ok")

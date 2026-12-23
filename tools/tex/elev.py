"""덤프(Dump.java) → 텍스처 입면도(남쪽에서 북쪽을 봄) / 평면도(특정 높이). encroach 건물 블록은 실제 텍스처, 나머지는 팔레트 색."""
import sys, struct, numpy as np
from PIL import Image
T = "/home/claude/encroach/src/main/resources/assets/encroach/textures/block/build"
def load(path):
    b = open(path, "rb").read(); w, d, H = struct.unpack(">iii", b[:12])
    a = np.frombuffer(b[12:], ">i2").reshape(d, w, H)
    names = []; cols = []
    for ln in open(path + ".names"):
        n, c = ln.split(); names.append(n); cols.append(int(c, 16))
    return a, names, cols
cache = {}
def tex(name, col, S):
    if name in cache: return cache[name]
    t = None
    if name.startswith("encroach:") and "[" not in name:
        try: t = Image.open(f"{T}/{name.split(':')[1]}.png").convert("RGBA").resize((S, S), Image.NEAREST)
        except Exception: t = None
    if t is None:
        alpha = 110 if "glass" in name and "pane" not in name else (150 if "pane" in name else 255)
        t = Image.new("RGBA", (S, S), ((col >> 16) & 255, (col >> 8) & 255, col & 255, alpha))
        px = np.array(t); px[0, :, :3] = px[0, :, :3] * 0.85; px[:, 0, :3] = px[:, 0, :3] * 0.85; t = Image.fromarray(px)
    cache[name] = t; return t
def elevation(path, out, S=16, y0=0):
    a, names, cols = load(path); d, w, H = a.shape
    im = Image.new("RGBA", (w * S, (H - y0) * S), (150, 180, 210, 255))
    for x in range(w):
        for y in range(y0, H):
            stack = []
            for z in range(d - 1, -1, -1):
                i = a[z, x, y]
                if i == 0: continue
                n = names[i]
                t = tex(n, cols[i], S)
                stack.append((t, d - 1 - z))
                if t.getpixel((S // 2, S // 2))[3] == 255: break
            px = (x * S, (H - 1 - y) * S)
            for t, dz in reversed(stack):
                k = max(0.7, 1 - dz * 0.006)
                tt = Image.fromarray((np.array(t) * np.array([k, k, k, 1])).astype(np.uint8))
                im.alpha_composite(tt, px)
    im.convert("RGB").save(out)
def plan(path, out, y, S=16):
    a, names, cols = load(path); d, w, H = a.shape
    im = Image.new("RGBA", (w * S, d * S), (30, 30, 30, 255))
    for z in range(d):
        for x in range(w):
            for yy in (y + 1, y):
                i = a[z, x, yy]
                if i != 0:
                    t = tex(names[i], cols[i], S)
                    if yy == y + 1 and not names[i].startswith("encroach:") and "minecraft" in names[i]: pass
                    im.alpha_composite(t if yy == y else Image.fromarray((np.array(t) * np.array([1, 1, 1, 0.85])).astype(np.uint8)), (x * S, z * S))
                    break
    im.convert("RGB").save(out)
if __name__ == "__main__":
    if sys.argv[1] == "elev": elevation(sys.argv[2], sys.argv[3], int(sys.argv[4]) if len(sys.argv) > 4 else 16)
    else: plan(sys.argv[2], sys.argv[3], int(sys.argv[4]))

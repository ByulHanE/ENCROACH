"""배포 zip 이 25MB 를 넘지 않게: 알파를 쓰지 않는 _n/_s(LabPBR) 맵을 256색 팔레트 PNG 로 (gen.py·gen2.py 다음에 실행).
알파(높이·발광)를 쓰는 맵은 그대로 둠."""
import glob, os, numpy as np
from PIL import Image
D = "/home/claude/encroach/src/main/resources/assets/encroach/textures/block/prop"
# 1) 2048 이상 아틀라스는 1024 로 (UV 는 0..16 정규화라 그대로 맞음, 2의 거듭제곱 유지)
CAP = 1024
for f in glob.glob(f"{D}/*.png"):
    im = Image.open(f)
    if max(im.size) <= CAP: continue
    k = max(im.size) // CAP; sz = (im.size[0] // k, im.size[1] // k)
    a = np.array(im.convert("RGBA")).astype(np.float32)
    r = np.array(im.convert("RGBA").resize(sz, Image.Resampling.BOX)).astype(np.float32)
    if f.endswith("_n.png"):
        v = r[..., :3] / 127.5 - 1; v /= np.maximum(np.linalg.norm(v, axis=-1, keepdims=True), 1e-4)
        r[..., :3] = (v + 1) * 127.5
    elif not f.endswith("_s.png"):
        r[..., 3] = np.where(r[..., 3] >= 128, 255, 0)  # 컷아웃 알파 유지
    Image.fromarray(np.clip(r, 0, 255).astype(np.uint8), "RGBA").save(f, optimize=True)
for f in glob.glob(f"{D}/*_n.png") + glob.glob(f"{D}/*_s.png"):
    im = Image.open(f).convert("RGBA")
    if (np.array(im)[..., 3] != 255).any(): continue
    q = im.convert("RGB").quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    t = f + ".q.png"; q.save(t, optimize=True)
    if os.path.getsize(t) < os.path.getsize(f) * 0.9: os.replace(t, f)
    else: os.remove(t)

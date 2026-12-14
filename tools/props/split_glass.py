"""반투명 모델 나누기 (요구 #181): 셰이더에서 유리 진열장 속이 안 보이던 문제.
원인: 소품 모델 전체(틀 · 선반 · 상품 · 유리)가 render_type translucent 하나라서, 셰이더(Iris/OptiFine)가 반투명 단계를 따로 그리면서
      앞쪽 유리 면이 깊이를 먼저 써 버려 그 뒤의 선반 · 상품(같은 반투명 단계)이 가려지고, 유리는 반사 때문에 불투명한 판처럼 보임.
고침: 면이 가리키는 텍스처 영역에 반투명 픽셀(알파 1~254)이 있는 상자만 '유리'로 골라 translucent 자식에, 나머지는 cutout 자식에 —
      NeoForge composite 모델(loader neoforge:composite, 자식마다 render_type). 그러면 속(cutout)은 보통 블록처럼 먼저 그려지고 유리는 그 위에 겹침.
      유리 상자가 없으면 모델 전체를 cutout 으로, 전부 유리면 translucent 그대로.
python3 tools/props/split_glass.py        # assets 의 모든 block 모델에 적용 (이미 나눈 것은 건너뜀)
core.py 가 소품 모델을 쓸 때도 split() 을 거침."""
import glob, json, os
import numpy as np
from PIL import Image

ASSETS = "/home/claude/encroach/src/main/resources/assets"
_cache = {}


def _tex(rl):
    if rl in _cache: return _cache[rl]
    ns, path = rl.split(":", 1) if ":" in rl else ("minecraft", rl)
    p = f"{ASSETS}/{ns}/textures/{path}.png"
    a = np.array(Image.open(p).convert("RGBA"))[..., 3] if os.path.exists(p) else None
    _cache[rl] = a
    return a


def _resolve(textures, ref):
    seen = 0
    while ref.startswith("#") and seen < 8:
        ref = textures.get(ref[1:], ""); seen += 1
    return ref


def is_glass(e, textures, frac=0.25):
    """이 상자의 면들이 가리키는 텍스처 영역에 반투명 픽셀이 frac 이상이면 유리"""
    tot = semi = 0
    for fd in e.get("faces", {}).values():
        a = _tex(_resolve(textures, fd.get("texture", "#t")))
        if a is None or "uv" not in fd: continue
        H, W = a.shape
        u0, v0, u1, v1 = fd["uv"]
        x0, x1 = sorted((u0 * W / 16, u1 * W / 16)); y0, y1 = sorted((v0 * H / 16, v1 * H / 16))
        reg = a[int(y0):max(int(y0) + 1, int(np.ceil(y1))), int(x0):max(int(x0) + 1, int(np.ceil(x1)))]
        tot += reg.size; semi += int(((reg > 0) & (reg < 255)).sum())
    return tot > 0 and semi / tot >= frac


def split(m):
    """translucent 모델 → composite(cutout + translucent) 또는 cutout. 다른 것은 그대로 돌려줌"""
    if m.get("render_type") != "minecraft:translucent" or "elements" not in m or m.get("loader"): return m
    tx = m.get("textures", {})
    glass = [e for e in m["elements"] if is_glass(e, tx)]
    solid = [e for e in m["elements"] if not is_glass(e, tx)]
    if not glass:
        out = dict(m); out["render_type"] = "minecraft:cutout"; return out
    if not solid: return m
    child = lambda els, rt: {"parent": m.get("parent", "minecraft:block/block"), "textures": tx, "render_type": rt, "elements": els}
    out = {"loader": "neoforge:composite", "parent": m.get("parent", "minecraft:block/block"), "textures": tx,
           "children": {"solid": child(solid, "minecraft:cutout"), "glass": child(glass, "minecraft:translucent")}}
    for k in ("display", "ambientocclusion", "gui_light"):
        if k in m: out[k] = m[k]
    return out


if __name__ == "__main__":
    stat = {"composite": 0, "cutout": 0, "kept": 0}
    for f in sorted(glob.glob(f"{ASSETS}/encroach/models/block/**/*.json", recursive=True)):
        m = json.load(open(f))
        if m.get("render_type") != "minecraft:translucent": continue
        n = split(m)
        if n is m: stat["kept"] += 1; continue
        stat["composite" if n.get("loader") else "cutout"] += 1
        json.dump(n, open(f, "w"), indent=1)
    print(stat)

"""연결 담장 미리보기: 블록 상태 규칙(LinkFenceBlock.resolve 와 같음)으로 배치를 풀고 멀티파트 모델을 z-버퍼로 그림"""
import json, math, sys
import numpy as np
from PIL import Image
ROOT = "/home/claude/encroach/src/main/resources/assets/encroach"
TEX = {}
def tex(name):
    if name not in TEX: TEX[name] = np.asarray(Image.open(f"{ROOT}/textures/{name.split(':')[1]}.png").convert("RGBA"), np.float32) / 255
    return TEX[name]
MODELS = {}
def mdl(ref):
    if ref not in MODELS: MODELS[ref] = json.load(open(f"{ROOT}/models/{ref.split(':')[1]}.json"))
    return MODELS[ref]

def resolve(grid, x, y, z, name):
    def at(dx, dy, dz):
        v = grid.get((x + dx, y + dy, z + dz))
        return 1 if v == name else 2 if v == "solid" and dy == 0 and (dx == 0) != (dz == 0) and name != "guardrail_beam" else 0
    n, e, s, w = at(0, 0, -1) > 0, at(1, 0, 0) > 0, at(0, 0, 1) > 0, at(-1, 0, 0) > 0
    sn, se, ss, sw = at(0, 0, -1) == 1, at(1, 0, 0) == 1, at(0, 0, 1) == 1, at(-1, 0, 0) == 1
    ne = not sn and not se and at(1, 0, -1) == 1; sE = not ss and not se and at(1, 0, 1) == 1
    sW = not ss and not sw and at(-1, 0, 1) == 1; nw = not sn and not sw and at(-1, 0, -1) == 1
    cnt = sum([n, e, s, w, ne, sE, sW, nw]); ev = {"guardrail_beam": 2, "iron_fence": 3}.get(name, 4)
    if cnt == 2 and n and s: post = z % ev == 0
    elif cnt == 2 and e and w: post = x % ev == 0
    elif cnt == 2 and ((ne and sW) or (nw and sE)): post = x % ev == 0
    elif cnt == 2: post = (x + z) % ev == 0
    else: post = True
    top = grid.get((x, y + 1, z)) != name
    return {"north": n, "east": e, "south": s, "west": w, "northeast": ne, "southeast": sE, "southwest": sW, "northwest": nw, "post": post, "top": top}

def quads_of(name, st, ox, oy, oz):
    out = []
    if name == "solid":
        return [(np.array(v, float), uv, None, sh) for v, uv, sh in cube(ox, oy, oz)]
    if name == "chain":
        bs = json.load(open(f"{ROOT}/blockstates/chain_link_fence.json"))
    else:
        bs = json.load(open(f"{ROOT}/blockstates/{name}.json"))
    for part in bs["multipart"]:
        wh = part.get("when", {})
        if any(str(st.get(k, False)).lower() != v for k, v in wh.items()): continue
        ap = part["apply"]; m = mdl(ap["model"]); yr = ap.get("y", 0)
        texs = m["textures"]
        for e in m["elements"]:
            f = np.array(e["from"], float); t = np.array(e["to"], float); rot = e.get("rotation")
            for face, fd in e["faces"].items():
                x0, y0, z0 = f; x1, y1, z1 = t
                V = {"north": [(x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)], "south": [(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)],
                     "east": [(x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)], "west": [(x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)],
                     "up": [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], "down": [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)]}[face]
                V = np.array(V, float)
                if rot:
                    a = math.radians(rot["angle"]); o = np.array(rot["origin"], float); c, s = math.cos(a), math.sin(a)
                    Rm = {"y": [[c, 0, s], [0, 1, 0], [-s, 0, c]], "x": [[1, 0, 0], [0, c, -s], [0, s, c]], "z": [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[rot["axis"]]
                    V = (V - o) @ np.array(Rm).T + o
                for _ in range(yr // 90): V = np.stack([16 - V[:, 2], V[:, 1], V[:, 0]], 1)
                tn = texs[fd["texture"][1:]]
                u0, v0, u1, v1 = fd["uv"]
                out.append(((V / 16 + [ox, oy, oz]), np.array([(u0, v0), (u1, v0), (u1, v1), (u0, v1)]) / 16, tn, 1.0))
    return out
def cube(ox, oy, oz):
    o = []
    for face, V, sh in [("up", [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)], 1.0), ("north", [(1, 1, 0), (0, 1, 0), (0, 0, 0), (1, 0, 0)], 0.8),
                        ("south", [(0, 1, 1), (1, 1, 1), (1, 0, 1), (0, 0, 1)], 0.8), ("east", [(1, 1, 1), (1, 1, 0), (1, 0, 0), (1, 0, 1)], 0.6), ("west", [(0, 1, 0), (0, 1, 1), (0, 0, 1), (0, 0, 0)], 0.6)]:
        o.append(([(x + ox, y + oy, z + oz) for x, y, z in V], None, sh))
    return o

def render(grid, states, out, W=900, H=640, yaw=-35, pitch=32, dist=None, center=None, scale=None):
    quads = []
    for (x, y, z), nm in grid.items():
        if nm in ("solid",): quads += quads_of("solid", None, x, y, z)
        else: quads += quads_of(nm, states[(x, y, z)], x, y, z)
    pts = np.array([p for q in quads for p in q[0]])
    c = pts.mean(0) if center is None else np.array(center)
    a, b = math.radians(yaw), math.radians(pitch)
    Ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    Rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    M = Rx @ Ry
    P = (pts - c) @ M.T
    sc = scale or 0.8 * min(W / (np.ptp(P[:, 0]) + 1e-6), H / (np.ptp(P[:, 1]) + 1e-6))
    img = np.zeros((H, W, 3), np.float32); img[:] = np.linspace([150, 170, 192], [96, 112, 80], H)[:, None, :]
    zb = np.full((H, W), 1e9)
    for V, UV, tn, sh in quads:
        Q = (V - c) @ M.T
        X = W / 2 + Q[:, 0] * sc; Y = H / 2 - Q[:, 1] * sc; Z = -Q[:, 2]
        T = tex(tn) if tn else None
        for tri in ((0, 1, 2), (0, 2, 3)):
            xs, ys, zs = X[list(tri)], Y[list(tri)], Z[list(tri)]
            x0, x1 = int(max(0, math.floor(xs.min()))), int(min(W - 1, math.ceil(xs.max()))); y0, y1 = int(max(0, math.floor(ys.min()))), int(min(H - 1, math.ceil(ys.max())))
            if x1 < x0 or y1 < y0: continue
            den = (ys[1] - ys[2]) * (xs[0] - xs[2]) + (xs[2] - xs[1]) * (ys[0] - ys[2])
            if abs(den) < 1e-9: continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            l0 = ((ys[1] - ys[2]) * (gx - xs[2]) + (xs[2] - xs[1]) * (gy - ys[2])) / den
            l1 = ((ys[2] - ys[0]) * (gx - xs[2]) + (xs[0] - xs[2]) * (gy - ys[2])) / den
            l2 = 1 - l0 - l1
            m = (l0 >= -1e-4) & (l1 >= -1e-4) & (l2 >= -1e-4)
            if not m.any(): continue
            zz = l0 * zs[0] + l1 * zs[1] + l2 * zs[2]
            if T is not None:
                uvs = UV[list(tri)]
                u = l0 * uvs[0, 0] + l1 * uvs[1, 0] + l2 * uvs[2, 0]; v = l0 * uvs[0, 1] + l1 * uvs[1, 1] + l2 * uvs[2, 1]
                tx = np.clip((u * T.shape[1]).astype(int), 0, T.shape[1] - 1); ty = np.clip((v * T.shape[0]).astype(int), 0, T.shape[0] - 1)
                col = T[ty, tx]; m &= col[..., 3] > 0.4; rgb = col[..., :3] * 255
            else:
                rgb = np.ones(gx.shape + (3,)) * np.array([150, 150, 146])
            # 면 밝기: 법선
            n = np.cross(V[1] - V[0], V[2] - V[0]); nl = np.linalg.norm(n)
            k = 0.6 + 0.4 * abs(n[1] / nl) + 0.15 * (n[0] / nl) if nl > 0 else 1
            sub = zb[y0:y1 + 1, x0:x1 + 1]; upd = m & (zz < sub)
            sub[upd] = zz[upd]
            img[y0:y1 + 1, x0:x1 + 1][upd] = (rgb[upd] * k * sh).clip(0, 255)
    Image.fromarray(img.astype(np.uint8)).save(out)

def solve(grid):
    st = {}
    for (x, y, z), nm in grid.items():
        if nm != "solid" and nm != "chain": st[(x, y, z)] = resolve(grid, x, y, z, nm)
        if nm == "chain":
            g = lambda dx, dz: grid.get((x + dx, y, z + dz)) == "chain"
            n, e, s, w = g(0, -1), g(1, 0), g(0, 1), g(-1, 0)
            post = (z % 4 == 0) if (n and s and not e and not w) else (x % 4 == 0) if (e and w and not n and not s) else True
            st[(x, y, z)] = {"north": n, "east": e, "south": s, "west": w, "top": grid.get((x, y + 1, z)) != "chain", "post": post}
    return st

if __name__ == "__main__":
    scenes = []
    # 1. 가드레일: 곧은 줄 + 비스듬한 줄(대각선) + 완만한 비탈 줄
    g = {}
    for i in range(10): g[(i, 0, 0)] = "guardrail_beam"
    for i in range(10): g[(i, 0, 4 + i)] = "guardrail_beam"
    for i in range(14): g[(i, 0, 18 + i // 2)] = "guardrail_beam"
    for x in range(-1, 15):
        for z in range(-1, 27): g.setdefault((x, -1, z), "solid")
    scenes.append(("guardrail", g))
    # 2. 난간: ㄱ자 + 대각선 + 벽 끝
    g = {}
    for i in range(8): g[(i, 0, 0)] = "steel_railing"
    for i in range(1, 6): g[(7, 0, i)] = "steel_railing"
    for i in range(6): g[(i, 0, 8 + i)] = "steel_railing"
    g[(-1, 0, 0)] = "solid"; g[(-1, 1, 0)] = "solid"
    for x in range(-1, 9):
        for z in range(-1, 15): g.setdefault((x, -1, z), "solid")
    scenes.append(("railing", g))
    # 3. 장식 철제 담장: 돌 기단 + 2단 + 모서리 + 대각선
    g = {}
    for i in range(9): g[(i, 0, 0)] = "solid"; g[(i, 1, 0)] = "iron_fence"; g[(i, 2, 0)] = "iron_fence"
    for i in range(1, 6): g[(0, 0, i)] = "solid"; g[(0, 1, i)] = "iron_fence"; g[(0, 2, i)] = "iron_fence"
    for i in range(6): g[(3 + i, 1, 4 + i)] = "iron_fence"
    for x in range(-1, 10):
        for z in range(-1, 11): g.setdefault((x, -1, z), "solid")
    scenes.append(("iron", g))
    # 4. 철망 + 가시철선 / 벽 + 윤형 철조망 (곧은·대각선)
    g = {}
    for i in range(10):
        for h in range(3): g[(i, h, 0)] = "chain"
        g[(i, 3, 0)] = "barbed_wire"
    for i in range(10):
        for h in range(3): g[(i, h, 4)] = "solid"
        g[(i, 3, 4)] = "razor_wire" if i % 5 else "solid"
    for i in range(7): g[(i, 0, 8 + i)] = "razor_wire"
    for x in range(-1, 11):
        for z in range(-1, 16): g.setdefault((x, -1, z), "solid")
    scenes.append(("wire", g))
    for nm, g in scenes: render(g, solve(g), f"/tmp/s5/fence_{nm}.png")
    print("ok")

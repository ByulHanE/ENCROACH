"""인터체인지 오브젝트 → 마크 블록 모델 굽기 (12/13 · 구조물 단계(B)에서 블록으로 등록할 재료).
- 여러 칸 오브젝트는 MultiPropBlock 방식: 칸 (i, j, k) = (x, y, z), 부품 번호 = i + w*(j + h*k). 빈 칸은 부품 없음.
- 상자를 칸마다 자르고, 잘린 안쪽 면은 그리지 않음 (겹침 깜빡임 방지). 바깥 가장자리 칸은 오브젝트 밖으로 나간 부분을 그대로 둠(-16..32 안).
- 텍스처: 상자 면마다 한 조각씩 아틀라스에 채움 (마크 기본 도트 밀도 1px = 모델 1px).
- 유리 · 반투명 → render_type translucent, 빛나는 면 → neoforge_data block_light/sky_light 15.
출력: baked/<key>/p<n>.json · baked/<key>/<key>.png · baked/<key>/shapes.json · baked/manifest.json
python3 ic_bake.py"""
import os, sys, json, importlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ic_core import *

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'baked')
DIRS = {"north": 2, "south": 2, "west": 0, "east": 0, "up": 1, "down": 1}

def all_models():
    out = []
    for mod in ('ic_objs_a', 'ic_objs_b', 'ic_objs_c', 'ic_objs_d'):
        M = importlib.import_module(mod)
        for idx, fn in M.OBJS:
            ms = fn(); ms = ms if isinstance(ms, list) else [ms]
            for m in ms: out.append((idx, m))
    return out

def pack(rects):
    """rects: [(id, w, h)] → {id: (x, y)}, 크기 — 선반 채우기"""
    for TS in (64, 128, 256, 512, 1024, 2048):
        x = y = shelf = 0; pos = {}; ok = True
        for rid, w, h in sorted(rects, key=lambda r: (-r[2], -r[1])):
            if w > TS: ok = False; break
            if x + w > TS: x, y, shelf = 0, y + shelf, 0
            if y + h > TS: ok = False; break
            pos[rid] = (x, y); x += w; shelf = max(shelf, h)
        if ok: return pos, TS
    raise RuntimeError('텍스처 넘침')

def sub_uv(face, lo, hi, a, b):
    """상자 면 그림 안에서 조각(a..b) 이 차지하는 (u0, v0, u1, v1) — 그림 px (상자 실제 크기 기준)"""
    X0, Y0, Z0 = lo; X1, Y1, Z1 = hi; ax, ay, az = a; bx, by, bz = b
    if face == 'north': return (X1 - bx, Y1 - by, X1 - ax, Y1 - ay)
    if face == 'south': return (ax - X0, Y1 - by, bx - X0, Y1 - ay)
    if face == 'west': return (az - Z0, Y1 - by, bz - Z0, Y1 - ay)
    if face == 'east': return (Z1 - bz, Y1 - by, Z1 - az, Y1 - ay)
    if face == 'up': return (ax - X0, az - Z0, bx - X0, bz - Z0)
    return (ax - X0, Z1 - bz, bx - X0, Z1 - az)                        # down

def on_face(face, lo, hi, a, b):
    """조각의 그 면이 원래 상자의 바깥 면인가 (잘린 안쪽 면이면 False)"""
    return {'north': abs(a[2] - lo[2]) < 1e-6, 'south': abs(b[2] - hi[2]) < 1e-6, 'west': abs(a[0] - lo[0]) < 1e-6,
            'east': abs(b[0] - hi[0]) < 1e-6, 'up': abs(b[1] - hi[1]) < 1e-6, 'down': abs(a[1] - lo[1]) < 1e-6}[face]

def bake(idx, m):
    d = os.path.join(OUT, m.key); os.makedirs(d, exist_ok=True)
    for f in os.listdir(d): os.remove(os.path.join(d, f))
    tex = textures(m)
    rects = []
    for bi, fx in enumerate(tex):
        for f, im in fx.items(): rects.append(((bi, f), im.size[0], im.size[1]))
    pos, TS = pack(rects)
    atlas = Image.new('RGBA', (TS, TS), (0, 0, 0, 0))
    for (bi, f), (x, y) in pos.items(): atlas.paste(tex[bi][f], (x, y))
    atlas.save(os.path.join(d, m.key + '.png'))
    W, Dd, H = m.size                                                    # 가로 x · 세로 z · 높이 y (칸)
    parts = {}; shapes = {}; translucent = False; emissive = 0
    for bi, (name, lo, hi, mat) in enumerate(m.boxes):
        tr = getattr(mat, 'translucent', False); em = getattr(mat, 'emissive', False)
        translucent |= tr; emissive += 1 if em else 0
        ci0 = [max(0, int(math.floor(lo[0] / 16))), max(0, int(math.floor(lo[1] / 16))), max(0, int(math.floor(lo[2] / 16)))]
        ci1 = [min(W - 1, int(math.ceil(hi[0] / 16)) - 1), min(H - 1, int(math.ceil(hi[1] / 16)) - 1), min(Dd - 1, int(math.ceil(hi[2] / 16)) - 1)]
        ci0 = [min(ci0[q], (W, H, Dd)[q] - 1) for q in range(3)]; ci1 = [max(ci1[q], ci0[q]) for q in range(3)]   # 칸 밖에 통째로 있는 상자 → 가장자리 칸에 붙임
        N3 = (W, H, Dd)
        for i in range(ci0[0], ci1[0] + 1):
            for j in range(ci0[1], ci1[1] + 1):
                for k in range(ci0[2], ci1[2] + 1):
                    c = (i, j, k); base = [16 * i, 16 * j, 16 * k]
                    a = [lo[q] if c[q] == 0 else max(lo[q], base[q]) for q in range(3)]
                    b = [hi[q] if c[q] == N3[q] - 1 else min(hi[q], base[q] + 16) for q in range(3)]
                    a = [max(a[q], base[q] - 16) for q in range(3)]; b = [min(b[q], base[q] + 32) for q in range(3)]
                    if any(b[q] - a[q] < 0.02 for q in range(3)): continue
                    pid = i + W * (j + H * k)
                    faces = {}
                    for f in FACES:
                        if not on_face(f, lo, hi, a, b): continue
                        fw, fh = face_px(lo, hi, f); iw, ih = tex[bi][f].size
                        u0, v0, u1, v1 = sub_uv(f, lo, hi, a, b)
                        sx, sy = iw / max(fw, 1e-6), ih / max(fh, 1e-6)
                        px0, py0 = pos[(bi, f)]
                        kk = 16.0 / TS
                        faces[f] = {"uv": [round((px0 + u0 * sx) * kk, 4), round((py0 + v0 * sy) * kk, 4), round((px0 + u1 * sx) * kk, 4), round((py0 + v1 * sy) * kk, 4)], "texture": "#t"}
                    if not faces: continue
                    el = {"from": [round(a[q] - base[q], 3) for q in range(3)], "to": [round(b[q] - base[q], 3) for q in range(3)], "faces": faces}
                    if em: el["neoforge_data"] = {"block_light": 15, "sky_light": 15}
                    parts.setdefault(pid, []).append(el)
                    if min(b[q] - a[q] for q in range(3)) >= 1.5 and not tr:
                        shapes.setdefault(pid, []).append([round(max(0, a[q] - base[q]), 2) for q in range(3)] + [round(min(16, b[q] - base[q]), 2) for q in range(3)])
    tex_id = "encroach:block/ic/" + m.key
    for pid, els in parts.items():
        model = {"parent": "block/block", "ambientocclusion": False, "textures": {"t": tex_id, "particle": tex_id}, "elements": els}
        if translucent: model["render_type"] = "minecraft:translucent"
        else: model["render_type"] = "minecraft:cutout"
        with open(os.path.join(d, 'p%d.json' % pid), 'w') as fo: json.dump(model, fo, separators=(',', ':'))
    with open(os.path.join(d, 'shapes.json'), 'w') as fo: json.dump({str(k): v for k, v in shapes.items()}, fo, separators=(',', ':'))
    return {"idx": idx, "key": m.key, "title": m.title, "size": list(m.size), "boxes": len(m.boxes), "parts": sorted(parts), "cells": W * H * Dd,
            "elements": sum(len(v) for v in parts.values()), "atlas": TS, "render": "translucent" if translucent else "cutout", "emissive_boxes": emissive, "note": m.note}

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    man = []
    for idx, m in all_models():
        r = bake(idx, m); man.append(r)
        print('%3d %-26s cells %4d parts %4d el %5d atlas %4d %s' % (idx, m.key, r['cells'], len(r['parts']), r['elements'], r['atlas'], r['render']))
    with open(os.path.join(OUT, 'manifest.json'), 'w') as fo: json.dump(man, fo, ensure_ascii=False, indent=1)
    print('models', len(man), 'parts', sum(len(r['parts']) for r in man), 'elements', sum(r['elements'] for r in man))

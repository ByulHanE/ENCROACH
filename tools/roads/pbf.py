"""OSM .pbf 최소 읽기 (외부 라이브러리 없이): 큰 도로(highway) way + 그 점 좌표만 뽑음 → JSON (요구: 실제 도로 자료 기준 대로)"""
import struct, zlib, sys, json

def varint(b, i):
    r = s = 0
    while True:
        c = b[i]; i += 1
        r |= (c & 0x7f) << s
        if c < 0x80: return r, i
        s += 7

def fields(b):
    """(필드 번호, 종류, 값) — 종류 2 는 bytes"""
    i, n = 0, len(b)
    while i < n:
        k, i = varint(b, i); f, t = k >> 3, k & 7
        if t == 0: v, i = varint(b, i)
        elif t == 2:
            l, i = varint(b, i); v = b[i:i + l]; i += l
        elif t == 1: v = b[i:i + 8]; i += 8
        elif t == 5: v = b[i:i + 4]; i += 4
        else: raise ValueError(t)
        yield f, t, v

def packed(b):
    i, out = 0, []
    while i < len(b):
        v, i = varint(b, i); out.append(v)
    return out
def zz(v): return (v >> 1) ^ -(v & 1)

def blocks(path):
    with open(path, "rb") as fh:
        while True:
            h = fh.read(4)
            if len(h) < 4: return
            hl = struct.unpack(">I", h)[0]
            hdr = fh.read(hl); typ = None; size = 0
            for f, t, v in fields(hdr):
                if f == 1: typ = v.decode()
                elif f == 3: size = v
            blob = fh.read(size); raw = None
            for f, t, v in fields(blob):
                if f == 1: raw = v
                elif f == 3: raw = zlib.decompress(v)
            if typ == "OSMData": yield raw

def parse(path, want_way, want_nodes=None):
    """want_way(tags) → True 면 way 를 모음. want_nodes(id 집합) 가 있으면 그 점 좌표를 모음"""
    ways, nodes = [], {}
    for raw in blocks(path):
        st, groups, gran, lato, lono = [], [], 100, 0, 0
        for f, t, v in fields(raw):
            if f == 1: st = [x for ff, tt, x in fields(v) if ff == 1]
            elif f == 2: groups.append(v)
            elif f == 17: gran = v
            elif f == 19: lato = v
            elif f == 20: lono = v
        for g in groups:
            for f, t, v in fields(g):
                if f == 2 and want_nodes is not None:                                   # DenseNodes
                    ids = lats = lons = None
                    for ff, tt, vv in fields(v):
                        if ff == 1: ids = packed(vv)
                        elif ff == 8: lats = packed(vv)
                        elif ff == 9: lons = packed(vv)
                    nid = la = lo = 0
                    for a, b2, c in zip(ids, lats, lons):
                        nid += zz(a); la += zz(b2); lo += zz(c)
                        if nid in want_nodes: nodes[nid] = ((lato + gran * la) * 1e-9, (lono + gran * lo) * 1e-9)
                elif f == 3 and want_nodes is None:                                      # Way
                    wid, keys, vals, refs = 0, [], [], []
                    for ff, tt, vv in fields(v):
                        if ff == 1: wid = vv
                        elif ff == 2: keys = packed(vv) if tt == 2 else [vv]
                        elif ff == 3: vals = packed(vv) if tt == 2 else [vv]
                        elif ff == 8: refs = packed(vv) if tt == 2 else [vv]
                    tags = {st[k].decode("utf-8", "replace"): st[x].decode("utf-8", "replace") for k, x in zip(keys, vals)}
                    if want_way(tags):
                        r, acc = [], 0
                        for d in refs: acc += zz(d); r.append(acc)
                        ways.append((wid, tags, r))
    return ways, nodes

BIG = {"motorway", "trunk", "primary", "secondary", "tertiary", "motorway_link", "trunk_link", "primary_link", "secondary_link"}
if __name__ == "__main__":
    src, out = sys.argv[1], sys.argv[2]
    ways, _ = parse(src, lambda t: t.get("highway") in BIG)
    need = {n for w in ways for n in w[2]}
    _, nodes = parse(src, None, need)
    res = []
    for wid, tags, refs in ways:
        pts = [nodes[n] for n in refs if n in nodes]
        if len(pts) >= 2:
            res.append({"id": wid, "hw": tags["highway"], "lanes": tags.get("lanes"), "name": tags.get("name"), "oneway": tags.get("oneway"), "pts": [[round(a, 6), round(b, 6)] for a, b in pts]})
    json.dump(res, open(out, "w"))
    from collections import Counter
    print(len(res), "ways", Counter(r["hw"] for r in res).most_common())

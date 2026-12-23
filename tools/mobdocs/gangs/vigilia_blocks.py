"""비질리아 소품 블록 모델 (12/12 모델 단계) — vigilia_design.PROPS 상자를 블록 모델(json) + 텍스처로 구움 (굶주린 송곳니 fang_blocks.py 와 같은 방식).
 우리(2×2×2칸) · 제단(2×1×1칸) 은 여러 칸 블록(MultiPropBlock): 상자를 칸마다 잘라 부품 모델로 나눔. 팻말 · 흰 천 걸개는 한 칸.
 좌표: 설계 px (y 아래 +, 바닥 y=24, 가운데 x=z=0) → 블록 모델 (x+8, 24-y, z+8), 여러 칸은 칸 (i, j, k) 만큼 빼서 그 칸 안 좌표로.
 면: 앞(-z)=north · 뒤=south · 오른(-x)=west · 왼=east. 피 병은 던지는 것(엔티티, AI 단계)이라 블록 아님.
 출력: blockstates/vigilia_<이름>.json · models/block/vigilia/<이름>[_p<n>].json · textures/block/vigilia/<이름>.png · client 모양 표 VigilShapes.java · 미리보기
 python3 tools/mobdocs/gangs/vigilia_blocks.py <미리보기 출력폴더>"""
import os, sys, json, random, math
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import vigilia_design as D
import ash_teeth_design as A
from PIL import Image, ImageDraw
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
RES = os.path.join(ROOT, "src/main/resources/assets/encroach")
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
os.makedirs(f"{RES}/models/block/vigilia", exist_ok=True); os.makedirs(f"{RES}/textures/block/vigilia", exist_ok=True)
FACE = {"north": "front", "south": "back", "west": "right", "east": "left", "up": "top", "down": "bottom"}
# 블록 id · 칸 수 (w = x, h = y, d = z)
BLOCKS = {"cage": (2, 2, 2), "altar": (2, 1, 1), "sign": (1, 1, 1), "hanging": (1, 1, 1)}

def to_block(f, t, w, d):
    """설계 상자 → 블록 좌표 (여러 칸 전체 기준: x 0..16w, y 0..16h, z 0..16d)"""
    ox, oz = 8 * w, 8 * d
    return [f[0] + ox, 24 - t[1], f[2] + oz], [t[0] + ox, 24 - f[1], t[2] + oz]

java_shapes, java_parts = [], []
for key, (w, h, d) in BLOCKS.items():
    title, n, bx = D.PROPS[key]
    pieces = {}                                                       # 부품 번호 → [(이름, from, to, fn)]
    for name, f, t, fn in bx:
        frm, to = to_block(f, t, w, d)
        for i in range(w):
            for j in range(h):
                for k in range(d):
                    lo = [16 * i, 16 * j, 16 * k]; n3 = (w, h, d); c3 = (i, j, k)
                    # 안쪽 칸 경계에서만 자름 — 바깥으로 살짝 나온 것(자물쇠 · 팻말 기둥 위)은 그대로 둠 (모델 허용 범위 −16..32)
                    a = [frm[q] if c3[q] == 0 else max(frm[q], lo[q]) for q in range(3)]
                    b = [to[q] if c3[q] == n3[q] - 1 else min(to[q], lo[q] + 16) for q in range(3)]
                    if any(b[q] - a[q] < 0.05 for q in range(3)): continue
                    idx = i + w * (j + h * k)
                    pieces.setdefault(idx, []).append(("%s_%d" % (name, idx), [a[q] - lo[q] for q in range(3)], [b[q] - lo[q] for q in range(3)], fn))
    for TS in (64, 128, 256):
        R = random.Random(7)
        tex = Image.new("RGBA", (TS, TS), (0, 0, 0, 0))
        x = y = shelf = 0; ok = True; models = {}
        allp = [(idx, p) for idx, ps in pieces.items() for p in ps]
        for idx, (name, frm, to, fn) in sorted(allp, key=lambda e: -((e[1][2][1] - e[1][1][1]) + (e[1][2][2] - e[1][1][2]))):
            bw, bh, bd = (max(1, round(to[q] - frm[q])) for q in range(3))
            nw, nh = 2 * (bd + bw), bd + bh
            if x + nw > TS: x, y, shelf = 0, y + shelf, 0
            if y + nh > TS: ok = False; break
            fr = A.face_rects(x, y, bw, bh, bd)
            for face, (fx, fy, fw, fh) in fr.items(): tex.paste(fn(fw, fh, face, R).convert("RGBA"), (fx, fy))
            x += nw; shelf = max(shelf, nh)
            faces = {}
            for mcf, our in FACE.items():
                fx, fy, fw, fh = fr[our]; kk = TS / 16
                faces[mcf] = {"uv": [round(fx / kk, 3), round(fy / kk, 3), round((fx + fw) / kk, 3), round((fy + fh) / kk, 3)], "texture": "#t"}
            models.setdefault(idx, []).append({"name": name, "from": [round(v, 3) for v in frm], "to": [round(v, 3) for v in to], "faces": faces})
        if ok: break
    assert ok, ("텍스처 넘침", key)
    tex.save(f"{RES}/textures/block/vigilia/{key}.png")
    multi = w * h * d > 1
    variants = {}
    for idx in range(max(2, w * h * d)):
        mname = f"{key}_p{idx}" if multi else key
        if idx in models:
            json.dump({"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "ambientocclusion": False,
                       "textures": {"t": f"encroach:block/vigilia/{key}", "particle": f"encroach:block/vigilia/{key}"}, "elements": models[idx]},
                      open(f"{RES}/models/block/vigilia/{mname}.json", "w"), indent=1)
        if not multi: break
        for fc, yr in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            variants[f"facing={fc},part={idx}"] = {"model": f"encroach:block/vigilia/{mname}" if idx in models else "encroach:block/prop/empty", "y": yr}
    if not multi:
        variants = {f"facing={fc}": {"model": f"encroach:block/vigilia/{key}", "y": yr} for fc, yr in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}
    json.dump({"variants": variants}, open(f"{RES}/blockstates/vigilia_{key}.json", "w"), indent=1)
    # 판정 상자: 부품마다 요소 상자들 (작은 것은 합쳐 겉 상자 하나)
    def boxes_of(elems):
        if len(elems) > 12:
            mn = [min(e["from"][q] for e in elems) for q in range(3)]; mx = [max(e["to"][q] for e in elems) for q in range(3)]
            return [mn + mx]
        return [e["from"] + e["to"] for e in elems]
    if multi:
        parts = []
        for idx in range(w * h * d):
            bl = boxes_of(models[idx]) if idx in models else []
            parts.append(";".join(",".join("%g" % round(max(0, min(16, v)), 2) for v in b) for b in bl))
        java_shapes.append('    public static final double[][][] %s = s3("%s");' % (key.upper(), "|".join(parts)))
        java_parts.append('    public static final int[] %s_PARTS = ia("%s");' % (key.upper(), ",".join(str(i) for i in sorted(models))))
    else:
        bl = boxes_of(models[0])
        java_shapes.append('    public static final double[][] %s = s2("%s");' % (key.upper(), ";".join(",".join("%g" % round(max(0, min(16, v)), 2) for v in b) for b in bl)))

java = '''package com.example.encroach.vigil;

/** 비질리아 소품 블록 판정 상자 (px, 북쪽 정면 기준) — tools/mobdocs/gangs/vigilia_blocks.py 가 만듦, 손으로 고치지 말 것. */
final class VigilShapes {
    private VigilShapes() {}
%S%
%P%
    static double[][] s2(String s) {
        if (s.isEmpty()) return new double[0][];
        String[] bs = s.split(";"); double[][] out = new double[bs.length][];
        for (int i = 0; i < bs.length; i++) { String[] v = bs[i].split(","); out[i] = new double[6]; for (int j = 0; j < 6; j++) out[i][j] = Double.parseDouble(v[j]); }
        return out;
    }
    static double[][][] s3(String s) { String[] ps = s.split("\\\\|", -1); double[][][] out = new double[ps.length][][]; for (int i = 0; i < ps.length; i++) out[i] = s2(ps[i]); return out; }
    static int[] ia(String s) { String[] v = s.split(","); int[] out = new int[v.length]; for (int i = 0; i < v.length; i++) out[i] = Integer.parseInt(v[i]); return out; }
}
'''.replace("%S%", "\n".join(java_shapes)).replace("%P%", "\n".join(java_parts))
os.makedirs(os.path.join(ROOT, "src/main/java/com/example/encroach/vigil"), exist_ok=True)
open(os.path.join(ROOT, "src/main/java/com/example/encroach/vigil/VigilShapes.java"), "w", encoding="utf-8").write(java)

# 미리보기: 설계 등각 그림 + 구운 블록 텍스처
cells = []
for key, (w, h, d) in BLOCKS.items():
    title, n, bx = D.PROPS[key]
    S = 12 if n == 1 else 6
    cells.append((D.iso_n(bx, n, S=S), Image.open(f"{RES}/textures/block/vigilia/{key}.png"), title.split(" — ")[0], key, (w, h, d)))
Wd = 4 * 450 + 40; Hd = 470 + 340
im = Image.new("RGB", (Wd, Hd), (33, 35, 41)); dr = ImageDraw.Draw(im)
dr.text((20, 14), "비질리아 — 소품 블록 (위: 모델 · 아래: 블록 텍스처) · 우리 2×2×2칸 · 제단 2×1칸 · 팻말 · 걸개 1칸", font=A.font(22), fill=(236, 220, 190))
for i, (a, t, name, key, dims) in enumerate(cells):
    x = 20 + i * 450
    im.paste(a, (x, 50), a)
    tt = t.resize((256, 256), Image.NEAREST)
    dr.rectangle([x + 80, 540, x + 336, 796], fill=(48, 50, 56)); im.paste(tt, (x + 80, 540), tt)
    dr.text((x + 10, 505), f"{name}  encroach:vigilia_{key}  ({dims[0]}×{dims[1]}×{dims[2]}칸 · 텍스처 {t.width})", font=A.font(15), fill=(230, 230, 235))
im.save(os.path.join(OUT, "vigilia_blocks.png"))
print("ok", list(BLOCKS))

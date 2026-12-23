"""담배 · 라이터 · 성냥 — 인벤토리 그림(16×16) + 1인칭 연출용 3D 소품 모델(숨김 아이템) + 소품 텍스처(32×32)
python3 tools/smoke/props.py"""
import json, os
from PIL import Image
RES = "/home/claude/encroach/src/main/resources/assets/encroach"
TEX = f"{RES}/textures/item"
def H(h): h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)

# ───────────────── 소품 텍스처 (32×32, 칸마다 한 재질 · 2×2 픽셀 단위)
SW = {  # 이름: (u, v, 색 4단: 밝음→어두움)
 "paper": (0, 0, ["f4f1ea", "e6e2d8", "d4cfc3", "bdb7aa"]), "filter": (4, 0, ["e8a25a", "d68c44", "bd7434", "9c5a26"]),
 "ember": (8, 0, ["ffe6a0", "ffb040", "f06020", "b82810"]), "ash": (12, 0, ["b4b0aa", "8e8a84", "6e6a66", "54504c"]),
 "steel": (16, 0, ["e4e8ec", "b8c0c8", "8a949e", "5e6670"]), "red": (20, 0, ["d86a5a", "b84434", "922e24", "6a1e18"]),
 "flame": (24, 0, ["fffbe0", "ffe070", "ffa830", "f06418"]), "wood": (28, 0, ["e6c48a", "d0a868", "b48a4c", "8e6a36"]),
 "head": (0, 4, ["d65a3c", "b23a26", "8a2a1c", "5e1c12"]), "pack": (4, 4, ["7e9a7a", "647e62", "4c644c", "3a4c3a"]),
 "packw": (8, 4, ["eeeae0", "dcd6c8", "c4bdac", "a8a090"]), "gold": (12, 4, ["f0d080", "d4b058", "b08c3c", "8a6a28"]),
 "box": (16, 4, ["c86a3c", "a8522c", "86401f", "643016"]), "strike": (20, 4, ["6a5a4a", "54463a", "40362c", "2e2620"]),
}
im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
for n, (u, v, cs) in SW.items():
    for dy in range(4):
        for dx in range(4): im.putpixel((u + dx, v + dy), H(cs[min(3, (dx + dy) // 2)]))
im.save(f"{TEX}/smoke_props.png")
def uv(n): u, v, _ = SW[n]; return [u / 2, v / 2, u / 2 + 2, v / 2 + 2]          # 0~16 좌표계 (32px 텍스처)

def box(fr, to, mat, rot=None, faces="nsewud", shade=True):
    e = {"from": fr, "to": to, "faces": {}}
    names = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    for f in faces: e["faces"][names[f]] = {"uv": uv(mat), "texture": "#t"}
    if rot: e["rotation"] = rot
    if not shade: e["shade"] = False
    return e

# 손에 든 모습(1인칭 · 3인칭)은 바닐라 handheld 값 — 소품끼리 같은 값을 써서 서로 맞물림
DISPLAY = {
 "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
 "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
 "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
 "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}
def disp(sc):
    """소품마다 손에 든 크기만 다르게 (회전 · 위치는 바닐라 handheld 그대로 → 손 · 팔과 맞물림)"""
    d = json.loads(json.dumps(DISPLAY))
    for k in ("firstperson_righthand", "firstperson_lefthand"): d[k]["scale"] = [sc] * 3
    for k in ("thirdperson_righthand", "thirdperson_lefthand"): d[k]["scale"] = [sc * 1.25] * 3
    return d
SCALE = {"cig": 0.42, "ember": 0.42, "ash": 0.42, "butt": 0.42, "lighter": 0.55, "flame": 0.55, "match": 0.5, "pack": 0.5, "packcig": 0.5}
def write(name, els):
    json.dump({"textures": {"t": "encroach:item/smoke_props", "particle": "encroach:item/smoke_props"}, "elements": els},
              open(f"{RES}/models/item/{name}.json", "w"), indent=1)

# 소품은 손 기준 틀(SmokeHands)에 직접 붙여 그림 (display 변환 안 씀 → ItemDisplayContext.NONE). 모델 가운데 = (8,8,8).
# 담배: x 축으로 곧게 — 필터 x 3~6, 종이 6~6+L (다 타면 짧아짐 5단계)
LEN = [7, 6, 5, 4, 2.5]
for i, L in enumerate(LEN):
    xe = 6 + L
    write(f"smoke_cig_{i}", [box([3, 7.5, 7.5], [6, 8.5, 8.5], "filter"), box([6, 7.5, 7.5], [xe, 8.5, 8.5], "paper")])
    write(f"smoke_ember_{i}", [box([xe - 0.1, 7.45, 7.45], [xe + 0.5, 8.55, 8.55], "ember", shade=False)])
    write(f"smoke_ash_{i}", [box([xe - 0.6, 7.48, 7.48], [xe - 0.05, 8.52, 8.52], "ash")])
write("smoke_butt", [box([5, 7.5, 7.5], [8, 8.5, 8.5], "filter"), box([8, 7.5, 7.5], [9.6, 8.5, 8.5], "paper"), box([9.6, 7.55, 7.55], [10.2, 8.45, 8.45], "ash")])
# 라이터 (뚜껑 닫힘 / 열림) + 불꽃 — 밑면 y 3, 위로 섬
write("smoke_lighter", [box([6.5, 3, 7], [9.5, 8.5, 9], "steel"), box([6.5, 8.5, 7], [9.5, 10.5, 9], "steel"), box([6.4, 8.45, 6.95], [9.6, 8.6, 9.05], "gold")])
write("smoke_lighter_open", [box([6.5, 3, 7], [9.5, 8.5, 9], "steel"), box([6.4, 8.45, 6.95], [9.6, 8.6, 9.05], "gold"),
                             box([7.3, 8.5, 7.5], [8.7, 9.6, 8.5], "steel"), box([8.6, 9.0, 7.6], [9.0, 9.5, 8.4], "strike"),
                             box([9.5, 8.5, 7], [11.5, 10.5, 9], "steel", {"origin": [9.5, 8.5, 8], "axis": "z", "angle": -45})])
write("smoke_flame", [box([7.6, 9.6, 7.6], [8.4, 11.6, 8.4], "flame", shade=False), box([7.75, 11.6, 7.75], [8.25, 12.6, 8.25], "flame", shade=False)])
# 성냥 한 개비 (손끝에 집음): 나무 y 2~11 · 머리 11~12.2 / 불꽃 / 다 탄 머리
write("smoke_match", [box([7.7, 2, 7.7], [8.3, 11, 8.3], "wood"), box([7.5, 11, 7.5], [8.5, 12.2, 8.5], "head")])
write("smoke_match_burnt", [box([7.7, 2, 7.7], [8.3, 9.5, 8.3], "wood"), box([7.6, 9.5, 7.6], [8.4, 11.4, 8.4], "ash")])
write("smoke_match_flame", [box([7.4, 11.8, 7.4], [8.6, 13.4, 8.6], "flame", shade=False), box([7.65, 13.4, 7.65], [8.35, 14.4, 8.35], "flame", shade=False)])
# 성냥갑: 겉 껍데기(길이 x 6.5 · 폭 z 4.5 · 두께 y 2) + 양옆 긴 면 마찰면 + 윗면 상표 / 속 서랍(종이)은 +x 로 밀려 나옴 (0 · 2 · 3.5 px)
write("smoke_matchbox", [box([4.75, 7, 5.75], [11.25, 9, 10.25], "box", faces="nsud"),
                         box([4.85, 7.25, 5.6], [11.15, 8.75, 5.75], "strike"), box([4.85, 7.25, 10.25], [11.15, 8.75, 10.4], "strike"),
                         box([6, 9, 6.8], [10, 9.08, 9.2], "packw")])
for k, d in enumerate([0, 2, 3.5]):
    heads = [box([9.6 + d, 8.3, z], [10.9 + d, 8.85, z + 0.7], "head") for z in (6.3, 7.3, 8.3, 9.2)]
    sticks = [box([5.2 + d, 8.35, z + 0.1], [9.6 + d, 8.75, z + 0.5], "wood") for z in (6.3, 7.3, 8.3, 9.2)]
    write(f"smoke_tray_{k}", [box([4.9 + d, 7.1, 5.85], [11.1 + d, 8.3, 10.15], "packw")] + heads + sticks)
# 담뱃갑 (뚜껑 열림): 몸통 + 금박 띠 + 흰 안쪽 — 밑면 y 2, 위가 열림
write("smoke_pack", [box([5, 2, 6.5], [11, 10, 9.5], "pack"), box([5.05, 7.6, 6.45], [10.95, 8.2, 9.55], "gold"),
                     box([5.3, 10, 6.8], [10.7, 10.4, 9.2], "packw"),
                     box([5, 10, 9.5], [11, 13, 10.1], "pack", {"origin": [8, 10, 9.5], "axis": "x", "angle": 45})])
for k, out in enumerate([0.5, 2.0, 3.5]):
    write(f"smoke_packcig_{k}", [box([7.4, 10 - 7 + out, 7.6], [8.4, 10 - 3 + out, 8.6], "paper"), box([7.4, 10 - 3 + out, 7.6], [8.4, 10 + out, 8.6], "filter")])

# ───────────────── 인벤토리 그림 16×16 (평면, 바닐라 느낌)
def sprite(name, px):
    s = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for (x, y), c in px.items(): s.putpixel((x, y), H(c) if isinstance(c, str) else c)
    s.save(f"{TEX}/{name}.png")
def fill(px, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1): px[(x, y)] = c
# 담배(갑): 올리브색 무지 갑, 금박 띠, 뚜껑이 열려 필터 3개
p = {}
fill(p, 4, 4, 11, 14, "647e62"); fill(p, 4, 4, 4, 14, "7e9a7a"); fill(p, 11, 4, 11, 14, "3a4c3a"); fill(p, 4, 14, 11, 14, "2e3e2e")
fill(p, 4, 8, 11, 9, "d4b058"); fill(p, 4, 8, 11, 8, "f0d080"); fill(p, 5, 11, 10, 12, "eeeae0"); fill(p, 6, 11, 9, 11, "a8a090")
for x in (5, 7, 9): fill(p, x, 1, x + 1, 3, "e8a25a"); p[(x, 1)] = "f2c08a"
fill(p, 4, 3, 11, 3, "eeeae0")
fill(p, 3, 2, 12, 2, "4c644c"); fill(p, 3, 1, 12, 1, "647e62")
sprite("cigarette_pack", p)
# 라이터: 은색 몸통 + 뚜껑 경첩
p = {}
fill(p, 5, 3, 10, 13, "b8c0c8"); fill(p, 5, 3, 5, 13, "e4e8ec"); fill(p, 10, 3, 10, 13, "8a949e"); fill(p, 5, 13, 10, 13, "5e6670")
fill(p, 5, 6, 10, 6, "d4b058"); fill(p, 6, 2, 9, 2, "8a949e"); fill(p, 7, 9, 8, 10, "e4e8ec")
sprite("lighter", p)
# 성냥갑: 주황 갑 + 옆 마찰면 + 성냥 두 개비
p = {}
fill(p, 2, 6, 13, 13, "a8522c"); fill(p, 2, 6, 13, 6, "c86a3c"); fill(p, 2, 13, 13, 13, "643016"); fill(p, 2, 10, 13, 10, "54463a")
fill(p, 5, 8, 10, 8, "eeeae0")
for x, y in ((4, 2), (8, 3)):
    fill(p, x, y + 1, x, y + 5, "d0a868"); p[(x, y)] = "b23a26"; p[(x + 1, y)] = "8a2a1c"
sprite("matches", p)
print("ok")

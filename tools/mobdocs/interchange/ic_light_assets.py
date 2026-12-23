"""천장 조명 블록 (12/13 · B-5) 자원: 꺼짐/켜짐 모델 · 텍스처 · 블록 상태 · 아이템 모델. ic_register.py 가 끝에 부름 (ic_ 파일을 지우고 다시 쓰기 때문)."""
import os, json, random
from PIL import Image

def tex(path, lit):
    R = random.Random(7 if lit else 3)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if lit:
                d = min(x, y, 15 - x, 15 - y); v = 236 + min(d, 4) * 4 + R.randint(-3, 3)
                im.putpixel((x, y), (min(255, v), min(255, v), min(255, v - 6), 255))
            else:
                v = 150 + R.randint(-6, 6); im.putpixel((x, y), (v, v, v + 4, 255))
                if x in (4, 11) and 2 <= y <= 13: im.putpixel((x, y), (110, 112, 118, 255))
    im.save(path)

def frame(path):
    R = random.Random(5); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            v = 196 + R.randint(-6, 6); im.putpixel((x, y), (v, v, v - 4, 255))
    im.save(path)

def model(lit):
    tube = {"from": [3, 14, 5], "to": [13, 14.6, 11], "faces": {f: {"texture": "#t", "uv": [3, 5, 13, 11] if f in ("down", "up") else [3, 0, 13, 1]} for f in ("down", "north", "south", "west", "east")}}
    if lit: tube["neoforge_data"] = {"block_light": 15, "sky_light": 15}
    return {"parent": "block/block", "render_type": "minecraft:cutout",
            "textures": {"particle": "encroach:block/ic_light_frame", "t": "encroach:block/ic_light_%s" % ('on' if lit else 'off'), "f": "encroach:block/ic_light_frame"},
            "elements": [{"from": [2, 14.6, 4], "to": [14, 16, 12], "faces": {f: {"texture": "#f"} for f in ("down", "up", "north", "south", "west", "east")}}, tube]}

def write(ROOT):
    t = os.path.join(ROOT, 'textures/block')
    tex(os.path.join(t, 'ic_light_on.png'), True); tex(os.path.join(t, 'ic_light_off.png'), False); frame(os.path.join(t, 'ic_light_frame.png'))
    for lit in (False, True):
        json.dump(model(lit), open(os.path.join(ROOT, 'models/block/ic_ceiling_light_%s.json' % ('on' if lit else 'off')), 'w'), indent=1)
    json.dump({"variants": {"lit=false": {"model": "encroach:block/ic_ceiling_light_off"}, "lit=true": {"model": "encroach:block/ic_ceiling_light_on"}}},
              open(os.path.join(ROOT, 'blockstates/ic_ceiling_light.json'), 'w'), indent=1)
    json.dump({"parent": "encroach:block/ic_ceiling_light_on"}, open(os.path.join(ROOT, 'models/item/ic_ceiling_light.json'), 'w'), indent=1)
LANG = {'ko_kr': '천장 조명 (발전소 전력 연동)', 'en_us': 'Interchange: Ceiling Light'}

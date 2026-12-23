"""견인차 geo → 게임용 사각형 목록 (TowTruckRenderer 가 그대로 그림) + 텍스처.
출력: assets/encroach/baked/tow_truck.quads.json (geo/ 는 GeckoLib 전용 — 넣으면 리소스 로드가 깨짐) · textures/entity/prop/tow_truck.png
좌표: 블록 단위(÷16), 차 가운데가 원점(앞 = −z), 바퀴 바닥 y = 0. 사각형 = 꼭짓점 4개(x y z u v) + 법선."""
import sys, json, os, shutil
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel'); sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from render import tris
import tow_truck_design as TT
from PIL import Image
import pickle
ROOT = '/home/claude/encroach/src/main/resources/assets/encroach'
W = '/tmp/rw'; os.makedirs(W, exist_ok=True)
m = TT.build(); m.layout(512, 512); m.export(f'{W}/tow_truck_geo.json')
Image.fromarray(TT.paint(m.maps), 'RGBA').save(f'{W}/tow_truck_tex.png')
Q, T = tris(f'{W}/tow_truck_geo.json', f'{W}/tow_truck_tex.png')
th, tw = T.shape[:2]
CZ = 41.0                                         # 앞뒤 가운데 (X 0~82 → z −82~0)
out = []
for p, U, V, nw, bone in Q:
    q = []
    for k in range(4):
        x, y, z = p[k]
        q += [round(x / 16, 4), round(y / 16, 4), round((z + CZ) / 16, 4), round(U[k] / tw, 5), round(V[k] / th, 5)]
    q += [round(float(v), 3) for v in nw]
    out.append(q)
json.dump({"tex": "encroach:textures/entity/prop/tow_truck.png", "quads": out}, open(f'{ROOT}/baked/tow_truck.quads.json', 'w'), separators=(',', ':'))
shutil.copy(f'{W}/tow_truck_tex.png', f'{ROOT}/textures/entity/prop/tow_truck.png')
print('quads', len(out))

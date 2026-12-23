import sys
from PIL import Image, ImageDraw
pal = {}
for l in open('/tmp/sprobe/pal.txt'):
    i, n, c = l.rstrip('\n').split('\t'); pal[int(i)] = (n, int(c))
D = {}; Y0 = 36
src = sys.argv[1]; out = sys.argv[2]; cut = int(sys.argv[3]); ytop = int(sys.argv[4]) if len(sys.argv) > 4 else 61
for l in open(src).read().split('\n')[1:]:
    if not l: continue
    p = list(map(int, l.split())); al, ac = p[0], p[1]
    for k, b in enumerate(p[2:]): D[(al, ac, Y0 + k)] = b
SKIP = ('minecraft:air', 'minecraft:stone', 'encroach:sidewalk')
def rgb(b):
    n, c = pal[b]
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)
S = 13
# 보는 방향: +ac 쪽, 약간 위 — 화면 x = al*S - ac*S*0.5, 화면 y = -y*S + ac*S*0.35 (평행 투영, 앞쪽(ac 큼)이 아래)
W, H = 81 * S + 26 * S, 40 * S + 30 * S
im = Image.new('RGB', (int(W), int(H)), (24, 26, 30)); d = ImageDraw.Draw(im)
def P(al, ac, y): return (int((al + 40) * S + (12 - ac) * S * 0.55 + 10), int((ytop + 2 - y) * S + (ac + 13) * S * 0.45 + 10))
cells = [(al, ac, y) for (al, ac, y), b in D.items() if pal[b][0] not in SKIP and ac <= cut and y <= ytop]
cells.sort(key=lambda c: (c[2], c[1], c[0]))
for al, ac, y in cells:
    b = D[(al, ac, y)]; c = rgb(b); n = pal[b][0]
    glass = 'glass' in n
    def face(pts, k):
        col = tuple(int(v * k) for v in c)
        if glass: col = tuple(int(v * 0.5 + 60) for v in c)
        d.polygon([P(*q) for q in pts], fill=col)
    # 윗면, 앞면(+ac), 옆면(-al)
    face([(al, ac, y + 1), (al + 1, ac, y + 1), (al + 1, ac + 1, y + 1), (al, ac + 1, y + 1)], 1.0)
    face([(al, ac + 1, y + 1), (al + 1, ac + 1, y + 1), (al + 1, ac + 1, y), (al, ac + 1, y)], 0.78)
    face([(al + 1, ac, y + 1), (al + 1, ac + 1, y + 1), (al + 1, ac + 1, y), (al + 1, ac, y)], 0.62)
im.save(out)

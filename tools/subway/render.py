import sys
from PIL import Image, ImageDraw, ImageFont
pal = {}
for l in open('/tmp/sprobe/pal.txt'):
    i, n, c = l.rstrip('\n').split('\t'); pal[int(i)] = (n, int(c))
D = {}; Y0 = 36
lines = open(sys.argv[1] if len(sys.argv) > 1 else '/tmp/sprobe/dump.txt').read().split('\n')
for l in lines[1:]:
    if not l: continue
    p = list(map(int, l.split())); al, ac = p[0], p[1]
    for k, b in enumerate(p[2:]): D[(al, ac, Y0 + k)] = b
def col(b):
    n, c = pal[b]
    if n == 'minecraft:air': return None
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)
S = 10
def plan(y, name):
    im = Image.new('RGB', (81 * S, 26 * S), (20, 20, 24)); d = ImageDraw.Draw(im)
    for al in range(-40, 41):
        for ac in range(-13, 13):
            b = D[(al, ac, y)]; c = col(b); n = pal[b][0]
            X, Yp = (al + 40) * S, (12 - ac) * S
            if c is None:
                below = col(D[(al, ac, y - 1)])
                d.rectangle([X, Yp, X + S - 1, Yp + S - 1], fill=tuple(int(v * 0.45) for v in below) if below else (0, 0, 0))
            else:
                d.rectangle([X, Yp, X + S - 1, Yp + S - 1], fill=c)
                if 'stone' not in n and 'lining' not in n and 'tile' not in n: d.rectangle([X + 2, Yp + 2, X + S - 3, Yp + S - 3], outline=(255, 255, 255))
    for al in range(-40, 41, 10): d.line([((al + 40) * S, 0), ((al + 40) * S, 4)], fill=(255, 0, 0))
    im.save(f'/tmp/sprobe/out/{name}.png')
def section_along(ac, name):
    im = Image.new('RGB', (81 * S, 33 * S), (20, 20, 24)); d = ImageDraw.Draw(im)
    for al in range(-40, 41):
        for y in range(Y0, Y0 + 33):
            c = col(D[(al, ac, y)]); X, Yp = (al + 40) * S, (Y0 + 32 - y) * S
            d.rectangle([X, Yp, X + S - 1, Yp + S - 1], fill=c if c else (0, 0, 0))
    im.save(f'/tmp/sprobe/out/{name}.png')
def section_across(al, name):
    im = Image.new('RGB', (26 * S, 33 * S), (20, 20, 24)); d = ImageDraw.Draw(im)
    for ac in range(-13, 13):
        for y in range(Y0, Y0 + 33):
            c = col(D[(al, ac, y)]); X, Yp = (ac + 13) * S, (Y0 + 32 - y) * S
            d.rectangle([X, Yp, X + S - 1, Yp + S - 1], fill=c if c else (0, 0, 0))
    im.save(f'/tmp/sprobe/out/{name}.png')
for y in (44, 45, 50, 51, 56, 57): plan(y, f'plan_{y}')
for ac in (0, 2, 4, 7, 9): section_along(ac, f'along_{ac}')
for al in (0, -6, -10, -20, -31, -35): section_across(al, f'across_{al}')

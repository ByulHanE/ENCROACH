import sys, glob, os
sys.path.insert(0, os.path.dirname(__file__))
from calib import load, calib
from collections import Counter
import numpy as np
tot = Counter()
def cells(im, x0, c, W, y0, D):
    out = {}
    for z in range(D):
        for x in range(W):
            a = im[y0+z*c+2:y0+(z+1)*c-1, x0+x*c+2:x0+(x+1)*c-1].reshape(-1,3)
            cnt = Counter(map(tuple, a))
            out[x,z] = cnt.most_common(1)[0][0]
    return out
if __name__ == '__main__':
    for p in sorted(glob.glob(sys.argv[1] + '/**/*배치도.png', recursive=True)):
        im = load(p); (x0,c,W),(y0,_,D) = calib(im)
        cs = cells(im, x0, c, W, y0, D)
        cc = Counter(cs.values())
        tot.update(cc)
    for col, n in tot.most_common(60): print(col, n)

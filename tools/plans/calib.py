import sys, glob, os
from PIL import Image
import numpy as np
from collections import Counter
def load(path): return np.asarray(Image.open(path).convert('RGB')).astype(int)
def calib(im):
    g = (abs(im[:,:,0]-228)<=2)&(abs(im[:,:,1]-225)<=2)&(abs(im[:,:,2]-218)<=2)
    def lines(cnt):
        thr = cnt.max()*0.3
        idx = [i for i in range(len(cnt)) if cnt[i] > thr]
        # merge consecutive
        L=[]
        for i in idx:
            if L and i-L[-1][-1]<=1: L[-1].append(i)
            else: L.append([i])
        pos=[l[0] for l in L]
        d=Counter(np.diff(pos)).most_common(1)[0][0]
        # longest arithmetic run with step d
        best=[];cur=[pos[0]]
        for a,b in zip(pos,pos[1:]):
            if abs(b-a-d)<=1: cur.append(b)
            else:
                if len(cur)>len(best): best=cur
                cur=[b]
        if len(cur)>len(best): best=cur
        return best[0], d, len(best)-1
    return lines(g.sum(0)), lines(g.sum(1))
if __name__=='__main__':
    for p in sorted(glob.glob(sys.argv[1] + '/**/*배치도.png', recursive=True)):
        (x0,dx,nx),(y0,dy,ny) = calib(load(p))
        print(os.path.relpath(p, sys.argv[1]), 'x0',x0,'c',dx,'W',nx,' y0',y0,'c',dy,'D',ny)

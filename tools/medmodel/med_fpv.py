"""의료품 1인칭 미리보기 — 근접무기 preview_melee 를 물건마다 돌림. python3 med_fpv.py <id> <anim> <t ...> → PNG 들"""
import sys, os, json, subprocess
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
def frames(i, anim, ts, out):
    env = dict(os.environ, MELEE_TMP=f'/tmp/med6/pv_{i}', MELEE_GEO=f'{A}/geo_models/consumable/{i}_geo.json', MELEE_TEX=f'{A}/textures/consumable/{i}_uv.png')
    code = f'''
import sys, json; sys.path.insert(0,'/home/claude/encroach/tools/melee'); sys.path.insert(0,'/home/claude/encroach/tools/gunanim_fp')
import preview_melee as P
from fpanim import Anim
d=json.load(open('{A}/animations/consumable/{i}.animation.json'))['animations']['{anim}']
class A2:
    def __init__(s,d): s.d=d
    def pose_at(s,t):
        import numpy as np
        out={{}}
        for b,tr in s.d['bones'].items():
            e={{}}
            for k in ('rotation','position','scale'):
                if k not in tr: continue
                v=tr[k]
                if isinstance(v,dict):
                    ks=sorted(v,key=float); xs=[float(x) for x in ks]
                    import bisect
                    j=bisect.bisect_right(xs,t)
                    if j<=0: val=v[ks[0]]
                    elif j>=len(xs): val=v[ks[-1]]
                    else:
                        f=(t-xs[j-1])/(xs[j]-xs[j-1]); a=np.array(v[ks[j-1]]['post'] if isinstance(v[ks[j-1]],dict) else v[ks[j-1]],float); b2=np.array(v[ks[j]]['pre'] if isinstance(v[ks[j]],dict) else v[ks[j]],float); val=a+(b2-a)*f
                else: val=v
                if isinstance(val,dict): val=val.get('post',val.get('pre'))
                e[{{'rotation':'rot','position':'pos','scale':'scale'}}[k]]=list(val)
            out[b]=e
        return out
a=A2(d)
for k,t in enumerate({ts}):
    im=P.frame(a,t,W=480,H=270); im.save('{out}_%d.png'%k)
'''
    subprocess.run([sys.executable, '-c', code], env=env, check=True)
if __name__ == '__main__':
    i, anim = sys.argv[1], sys.argv[2]; ts = [float(x) for x in sys.argv[3:]]
    frames(i, anim, ts, f'/tmp/med6/fp_{i}_{anim}')

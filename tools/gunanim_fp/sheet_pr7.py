"""PR-7 동작 확인용 장면 모음."""
import sys; sys.path.insert(0, '.')
from preview_pr7 import *
import anim_pr7 as AP
A = {f().name: f for f in AP.ALL}
class Merge:
    def __init__(s, base, a): s.b = base; s.a = a; s.length = a.length; s.name = a.name
    def pose_at(s, t, prev=None):
        p = s.b.pose_at(0)
        for k, v in s.a.pose_at(t).items(): p.setdefault(k, {}).update(v)
        return p
if __name__ == "__main__":
  name = sys.argv[1]; ts = [float(x) for x in sys.argv[2].split(",")]; out = sys.argv[3]
  a = Merge(A['static_idle'](), A[name]()) if name != 'static_idle' else A[name]()
  sheet(a, ts, out, cols=4, W=560, H=315)
  print(out)

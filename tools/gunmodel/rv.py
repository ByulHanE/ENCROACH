import sys; sys.path.insert(0,'/home/claude/encroach/tools/gunmodel')
from render import *
G='/tmp/pk9/pk9_geo.json'; T='/tmp/pk9/pk9_base.png'
hide=('lefthand','righthand','additional_magazine','camera','view','positioning')
im,sc,ce=render(G,T,V_right(),W=1500,H=560,hide=hide); im.save('/tmp/pk9/r_right.png')
im,_,_=render(G,T,V_top(),W=1500,H=700,hide=hide,scale=sc); im.save('/tmp/pk9/r_top.png')
im,_,_=render(G,T,V_front(),W=600,H=560,hide=hide,scale=sc*1.6); im.save('/tmp/pk9/r_front.png')
im,_,_=render(G,T,V_persp(-35,20),W=1500,H=800,hide=hide); im.save('/tmp/pk9/r_persp.png')
print('done')

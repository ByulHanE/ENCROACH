import math, json
def R(a,x,y):
    r=math.radians(a); return (x*math.cos(r)-y*math.sin(r), x*math.sin(r)+y*math.cos(r))
def add(p,q): return (p[0]+q[0],p[1]+q[1])
def toward(p,q):
    dx,dy=q[0]-p[0],q[1]-p[1]; return math.degrees(math.atan2(-dx,dy)), math.hypot(dx,dy)
GUN=[(-4,-1,6,4),(-4,4,1,6),(6,-2,20,3),(9,-5,16,-2),(10,3,13,8),(15,3,19,10),(20,-1,32,3),(32,0,40,2)]
def arm(parts, sh, target, layer, u=9, f=10, w=2):
    """2마디 팔: 어깨 → 팔꿈치(아래로 굽음) → 손"""
    dx,dy=target[0]-sh[0],target[1]-sh[1]; d=max(1e-3,min(u+f-0.01,math.hypot(dx,dy)))
    base=math.atan2(dy,dx); c=(u*u+d*d-f*f)/(2*u*d); c=max(-1,min(1,c)); off=math.acos(c)
    ang=base+off                       # 화면 y 아래 → 팔꿈치 아래쪽
    el=(sh[0]+u*math.cos(ang), sh[1]+u*math.sin(ang))
    a,L=toward(sh,el); parts.append((sh[0],sh[1],a,-w,0,w,round(L)+1,layer))
    a,L=toward(el,target); parts.append((el[0],el[1],a,-w,0,w,round(L)+1,layer))
def build(hip,legs,torso,gun_dy=-3,gun_a=-2,head_box=(-2,-14,12,0),head_a=8):
    parts=[]  # (px,py,a,x0,y0,x1,y1,layer)  layer: 0 뒤 · 1 몸 · 2 앞
    (bt,bs),(ft,fs)=legs
    def leg(t,s,layer):
        parts.append((hip[0],hip[1],t,-3,0,3,12,layer))
        k=add(hip,R(t,0,11)); parts.append((k[0],k[1],s,-3,0,3,12,layer))
    leg(bt,bs,0)
    S=add(hip,R(torso,0,-19)); N=add(hip,R(torso,0,-21))
    gp=(S[0]+1,S[1]+gun_dy)                                   # 개머리판 = 어깨
    sh=add(S,(0,3))                                          # 팔 시작(어깨 관절)
    grip=add(gp,R(gun_a,12,7)); hand=add(gp,R(gun_a,26,4))
    arm(parts, sh, grip, 0)
    parts.append((hip[0],hip[1],torso,-4,-21,4,0,1))
    leg(ft,fs,1)
    parts.append((N[0],N[1],head_a,*head_box,1))
    arm(parts, add(sh,(1,0)), hand, 2, u=10, f=12)
    for r in GUN: parts.append((gp[0],gp[1],gun_a,*r,2))
    return parts
P={}
P[0]=dict(k=1.0,ox=0,oy=0,parts=build((17,37),((16,8),(-16,-6)),6))
P[1]=dict(k=1.0,ox=0,oy=0,parts=build((17,47.5),((28,95),(-78,-2)),12))
P[2]=dict(k=0.74,ox=7,oy=13,parts=build((14,54),((88,90),(92,91)),80,gun_dy=1,gun_a=-2,head_box=(-3,-13,11,0),head_a=30))
json.dump(P,open('poses.json','w'))
# Java 배열
out=[]
for k in (0,1,2):
    rows=", ".join("{%.1fF, %.1fF, %.1fF, %d, %d, %d, %d, %d}"%(p[0],p[1],p[2],*p[3:]) for p in P[k]['parts'])
    out.append("            {%s}"%rows)
open('java.txt','w').write(",\n".join(out))
print(open('java.txt').read()[:400])

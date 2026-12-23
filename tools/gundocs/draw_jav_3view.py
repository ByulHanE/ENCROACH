import math, glob
from PIL import Image, ImageDraw, ImageFont
SS=2
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FPB=[f for f in FP if 'Bold' in f] or FP
FS=ImageFont.truetype(FP[0],17*SS); FB=ImageFont.truetype(FPB[0],30*SS); FT=ImageFont.truetype(FPB[0],40*SS); FM=ImageFont.truetype(FPB[0],11*SS)
W,H=1900,2060
img=Image.new('RGB',(W*SS,H*SS),(232,228,216)); d=ImageDraw.Draw(img,'RGBA')
for x in range(0,W,20): d.line([(x*SS,0),(x*SS,H*SS)],fill=(214,210,196),width=1)
for y in range(0,H,20): d.line([(0,y*SS),(W*SS,y*SS)],fill=(214,210,196),width=1)
K=7.0
OD=(98,106,66); OD_D=(70,76,46); OD_L=(122,130,84); CAP=(58,64,46); RUB=(32,32,32); MET=(116,118,108); CLU=(80,90,62); CLU_D=(56,64,44)
LENS=(36,86,96); YEL=(226,186,40); BLK=(26,26,26); WHT=(230,230,220); FOAM=(64,64,66)
class V:
    def __init__(s,ox,oy,flip=False,tilt=0.0,pv=(85,0)): s.ox,s.oy,s.flip,s.tilt,s.pv=ox,oy,flip,math.radians(tilt),pv
    def p(s,x,y):
        if s.tilt:   # 발사관 기울기: 조준 장치 연결부(X85)를 축으로 앞이 들림
            c,sn=math.cos(s.tilt),math.sin(s.tilt); dx,dy=x-s.pv[0],y-s.pv[1]; x,y=s.pv[0]+dx*c-dy*sn,s.pv[1]+dx*sn+dy*c
        X=s.ox+((120-x) if s.flip else x)*K; return (X*SS,(s.oy-y*K)*SS)
    def poly(s,pts,f,o=BLK,w=2): d.polygon([s.p(*q) for q in pts],fill=f,outline=o,width=int(w*SS))
    def rect(s,x0,y0,x1,y1,f,o=BLK,w=2): s.poly([(x0,y0),(x1,y0),(x1,y1),(x0,y1)],f,o,w)
    def line(s,a,b,c=BLK,w=2): d.line([s.p(*a),s.p(*b)],fill=c,width=int(w*SS))
    def circ(s,x,y,r,f,o=BLK,w=2):
        X,Y=s.p(x,y); d.ellipse([X-r*K*SS,Y-r*K*SS,X+r*K*SS,Y+r*K*SS],fill=f,outline=o,width=w*SS)
    def tube(s,x0,x1,yc,r,base,o=BLK):
        n=14
        for i in range(n):
            t=i/(n-1); k=max(0.5,min(1.25,1.0-0.75*abs(t-0.28)*1.6)); c=tuple(int(min(255,v*k)) for v in base)
            s.rect(x0,yc+r-2*r*(i+1)/n,x1,yc+r-2*r*i/n,c,None,0)
        s.rect(x0,yc-r,x1,yc+r,None,o,2)
    def text(s,x,y,t,f=FM,c=WHT):
        X,Y=s.p(x,y); d.text((X,Y),t,font=f,fill=c)
def label(v,xy,text,dx,dy,anchor='l'):
    X,Y=v.p(*xy); tx,ty=X+dx*SS,Y+dy*SS
    d.line([(X,Y),(tx,ty)],fill=(40,40,40),width=2*SS); d.ellipse([X-4*SS,Y-4*SS,X+4*SS,Y+4*SS],fill=(200,40,30))
    bb=d.textbbox((0,0),text,font=FS); w=bb[2]-bb[0]
    if anchor=='r': tx-=w
    d.rectangle([tx-6*SS,ty-4*SS,tx+w+6*SS,ty+26*SS],fill=(250,248,240),outline=(60,60,60),width=SS)
    d.text((tx,ty),text,font=FS,fill=(30,30,30))
def laba(v,xy,text,tx,ty):
    X,Y=v.p(*xy); X/=SS; Y/=SS
    bb=d.textbbox((0,0),text,font=FS); w=(bb[2]-bb[0])/SS
    L,T,Rr,B=tx-6,ty-4,tx+w+6,ty+26
    if Y>B: ax,ay=(L+Rr)/2,B
    elif Y<T: ax,ay=(L+Rr)/2,T
    else: ax,ay=(Rr if X>Rr else L),(T+B)/2
    d.line([(X*SS,Y*SS),(ax*SS,ay*SS)],fill=(40,40,40),width=2*SS); d.ellipse([(X-4)*SS,(Y-4)*SS,(X+4)*SS,(Y+4)*SS],fill=(200,40,30))
    d.rectangle([L*SS,T*SS,Rr*SS,B*SS],fill=(250,248,240),outline=(60,60,60),width=SS)
    d.text((tx*SS,ty*SS),text,font=FS,fill=(30,30,30))
TILT=5.0   # 실제 재블린: 발사관이 조준 장치보다 앞이 약간 들림
# 좌표: X 0 = 뒤 끝 → 120 = 앞 끝, Y 0 = 발사관 축, 위 +   (참고: 사용자 사진 22장 · 교범 · 축소 모형)
FOAM_D=(46,46,48); CLUB=(50,52,52); CLUB_D=(34,36,36); GOLD=(176,146,70); TAN=(178,158,108); PAD=(84,94,62); SL=(98,102,76)
FOAM=(70,70,72); FOAM_L=(92,92,94); RED=(200,40,36); TEAL=(40,150,150); STRAP=(92,96,70); STRAP_D=(66,70,50); OD_M=(84,92,56)
import random
def speck(v,x0,x1,y0,y1,n,seed,c=(40,40,42),r=0.3):
    rnd=random.Random(seed)
    for _ in range(n): v.circ(rnd.uniform(x0+0.6,x1-0.6),rnd.uniform(y0+0.6,y1-0.6),r,c,None)
def foam(v,pts,seed,n=None):
    v.poly(pts,FOAM_D if n is None else FOAM)
    xs=[p[0] for p in pts]; ys=[p[1] for p in pts]
    speck(v,min(xs),max(xs),min(ys),max(ys),n or int((max(xs)-min(xs))*(max(ys)-min(ys))/6),seed,(38,38,40),0.28)
def rrect(v,x0,y0,x1,y1,c,r=1.2,o=BLK,w=2):
    v.poly([(x0+r,y0),(x1-r,y0),(x1,y0+r),(x1,y1-r),(x1-r,y1),(x0+r,y1),(x0,y1-r),(x0,y0+r)],c,o,w)
def bumper(v,x0,x1,r,seed):
    rr=3.4
    pts=[(x0,r-rr),(x0+rr*0.4,r-rr*0.35),(x0+rr,r),(x1-rr,r),(x1-rr*0.4,r-rr*0.35),(x1,r-rr),(x1,-r+rr),(x1-rr*0.4,-r+rr*0.35),(x1-rr,-r),(x0+rr,-r),(x0+rr*0.4,-r+rr*0.35),(x0,-r+rr)]
    v.poly(pts,FOAM_D); speck(v,x0+1.5,x1-1.5,-r+3,r-3,int((x1-x0)*r/3),seed,(38,38,40),0.28)
    v.line((x0+1.2,r-4),(x0+1.2,-r+4),(60,60,62),1.5)                       # 원반 모서리 면 경계
def quilt(v,x0,y0,x1,y1):
    rrect(v,x0,y0,x1,y1,PAD,1.0)
    st=2.2; k=x0-(y1-y0)
    while k<x1:
        for sgn in (1,-1):
            a=(k,y0) if sgn==1 else (k,y1); b=(k+(y1-y0),y1) if sgn==1 else (k+(y1-y0),y0)
            # 직사각형 안으로 자르기
            (ax,ay),(bx,by)=a,b; t0,t1=0.0,1.0
            if ax<x0: t0=max(t0,(x0-ax)/(bx-ax))
            if bx>x1: t1=min(t1,(x1-ax)/(bx-ax))
            if t1>t0: v.line((ax+(bx-ax)*t0,ay+(by-ay)*t0),(ax+(bx-ax)*t1,ay+(by-ay)*t1),(58,66,40),1.2)
        k+=st
def tube_side(v,side):
    # 발사관 — 뒤는 약간 가늘고(r6.6) 앞 몸통(84~108)은 굵음(r7.6)
    v.poly([(12,6.6),(84,7.0),(84,-7.0),(12,-6.6)],None,None,0); v.tube(12,84,0,6.8,OD)
    v.tube(84,108,0,7.6,OD)
    for x in (86.5,89,100,102.5): v.rect(x-0.4,-7.7,x+0.4,7.7,OD_D,BLK,1)
    v.rect(105.4,-7.9,108,7.9,GOLD,BLK,1)
    for y in range(-7,8,2): v.line((105.6,y),(107.8,y),(140,112,50),1)              # 금색 테 톱니
    v.rect(14,-6.85,21,6.85,TAN,BLK,1)                                             # 황갈 테이프
    for x in (15.4,19.4):
        for y in (-4.5,-1.5,1.5,4.5): v.rect(x-0.4,y-0.4,x+0.4,y+0.4,(120,100,64),BLK,1)   # 테이프 위 작은 사각 리벳
    v.rect(24,-6.85,26.5,6.85,YEL,BLK,1)
    for x in (34,58,78): v.circ(x,-5.4,0.35,OD_D,BLK,1); v.circ(x,5.4,0.35,OD_D,BLK,1)    # 볼트
    v.rect(40,6.2,47,7.4,OD_M,BLK,1); v.rect(70,6.4,77,7.6,OD_M,BLK,1)            # 위쪽 고리 받침
    bumper(v,0,12,14,11); bumper(v,108,120,14.4,12)
    # BCU 배터리 · 냉각 장치 — 발사관 아래 가운데, 둥근 회색 통
    rrect(v,50,-11,70,-6.4,(70,72,70),1.6); v.line((52,-8.6),(68,-8.6),(54,56,54),1.5)
    for x in (53,67): v.rect(x-0.5,-7,x+0.5,-6.4,MET,BLK,1)
    if side=='R':
        v.text(30,2.2,'G-14 0471 K',FM,(220,220,200))                             # 지어낸 일련번호 (스텐실)
        quilt(v,66,-5.4,94,6.2)                                                     # 어깨 받침 — 마름모 누빔 패드
        v.rect(75,0.2,83,3.6,YEL,BLK,1); v.text(75.5,3.0,'KEEP DRY',FM,(30,30,30))    # 지어낸 스티커
        v.rect(87.6,-7.9,90.2,7.9,STRAP,BLK,1); v.rect(87.9,0.6,89.9,2.6,MET,BLK,1)   # 패드 감는 끈 + 고리
        # 접는 운반 손잡이 (옆면에 붙어 있음)
        v.poly([(44,-1.2),(45,-5.2),(55,-5.2),(56,-1.2),(55,-1.2),(54.3,-4.2),(45.7,-4.2),(45,-1.2)],OD_M,BLK,1.5)
        v.rect(43.4,-1.6,45.2,-0.4,OD_D,BLK,1); v.rect(54.8,-1.6,56.6,-0.4,OD_D,BLK,1)
    else:
        pass
    # 멜빵 — 위에 길게 얹힌 넓은 패드 + 버클, 뒤쪽 끈은 아래로 늘어짐
    v.poly([(28,6.4),(62,7.6),(62,10.4),(28,9.2)],STRAP,BLK,1.5)
    for t in range(1,8): x=28+t*4.25; v.line((x,6.5+t*0.15),(x,9.3+t*0.15),STRAP_D,1)
    v.line((16,6.6),(28,7.4),STRAP_D,3); v.line((62,8.6),(104,7.9),STRAP_D,3)
    v.rect(25.6,6.6,28,9.4,MET,BLK,1.5); v.rect(26.3,7.3,27.3,8.7,(200,200,190),None,0)
    if side=='R': v.poly([(21.4,-6),(23.6,-6),(24.6,-21),(22.4,-21)],STRAP,BLK,1.5); v.rect(22.0,-11,24.0,-9.4,MET,BLK,1)
def clu_side(v,side):
    # 조준 장치 CLU — 가로로 긴 검은 상자 X58~96 · Y-13~5, 위·옆을 회색 T자 폼이 감쌈
    rrect(v,58,-13,96,5,CLUB,1.0)
    if side=='L':
        for x in range(61,95,3): v.line((x,-12),(x,-9.5),CLUB_D,1.2)               # 아래쪽 방열 홈
        v.rect(84,-7,93,1,CLUB_D,BLK,1)                                             # 전자 장치 덮개판
        for x,y in ((85.5,-5.5),(91.5,-5.5),(85.5,-0.5),(91.5,-0.5)): v.circ(x,y,0.35,MET,None)
        v.circ(88.5,-3,1.3,(60,62,62)); v.circ(88.5,-3,0.6,MET)                     # 조절 손잡이 (지어낸)
        v.rect(80,-11.6,83,-10,(70,72,72),BLK,1)                                     # 전원 · 모드 스위치
    # 배터리 칸 (아래 납작)
    v.rect(62,-14.6,76,-13,CLUB_D,BLK,1.5); v.rect(68,-14.6,70,-13.6,MET,BLK,1)
    # T자 폼: 위 가로판 + (왼쪽 면) 세로 기둥
    foam(v,[(57,3),(97,3),(97.6,4),(97,8),(57.6,8.4),(56.6,7),(56.6,4)],21,40)
    foam(v,[(59.6,8.2),(74,8.2),(74,10),(59.6,10)],22,0)                              # 위 폼 블록 (구멍 무늬)
    for x in range(61,74,2): v.circ(x,9.1,0.4,(28,28,30),None)
    if side=='L':
        foam(v,[(63,3),(79,3),(78,-6),(76,-12.6),(66,-12.6),(64,-6)],23,30)        # 세로 기둥 (얼굴 · 손 받침)
    # 눈가리개 (뒤)
    rrect(v,53.4,-3.4,58,2.6,RUB,0.8); v.rect(52.2,-4,53.6,3.2,RUB,BLK,1.5)
    # 앞면: DDC 핀 · 주간 창 · 큰 열상 렌즈 (고무 덮개 앞으로 튀어나옴)
    for y in range(-12,-1,2): v.rect(96,y,99,y+1,MET,BLK,1)
    v.rect(96,0,98.4,4,CLUB_D,BLK,1.5); v.circ(98.4,2,1.5,TEAL); v.circ(98.4,2,0.8,LENS)
    v.poly([(96,-9.9),(101.6,-10.4),(101.6,0.4),(96,-0.1)],RUB)                       # 렌즈 고무 후드
    v.rect(101.2,-10.2,102.2,0.2,(20,22,24),BLK,1.5)
    # 렌즈 덮개 — 끈에 매달려 아래로 늘어진 폼 컵
    v.line((100.6,-10.2),(101.6,-16),(30,30,30),1.5)
    v.poly([(98.6,-16),(105.4,-15.2),(105,-20.4),(99.2,-21.2)],FOAM,BLK,2); v.line((99.6,-17),(104.6,-16.4),(50,50,52),1.5)
    # 손잡이 2개 (뒤로 휨) — 오른쪽 손잡이에 방아쇠
    v.poly([(79,-13),(85,-13),(84.4,-15),(81.6,-24),(78.2,-24),(79.6,-15)],RUB)
    for y in (-17,-19.5,-22): v.line((79.6,y),(83.4,y+0.4),(64,64,64),1)
    if side=='R':
        v.poly([(85,-14),(86.6,-14),(86.2,-17.6),(85.2,-17.6)],(70,70,70),BLK,1.5)   # 방아쇠
        v.poly([(84.4,-13.4),(88.4,-13.4),(88,-19),(84.8,-19)],None,(30,30,30),1.5)  # 방아쇠울
    else:
        v.circ(82.8,-14.6,0.8,(80,80,80))                                              # 엄지 스위치 (지어낸)
    if side=='L': v.line((86,-13.2),(90,-16),(20,20,20),1.5); v.line((90,-16),(97,-12),(20,20,20),1.5)    # 케이블
def top_view(v):
    v.tube(12,84,0,6.8,OD); v.tube(84,108,0,7.6,OD)
    v.rect(105.4,-7.9,108,7.9,GOLD,BLK,1); v.rect(14,-6.85,21,6.85,TAN,BLK,1); v.rect(24,-6.85,26.5,6.85,YEL,BLK,1)
    bumper(v,0,12,14,31); bumper(v,108,120,14.4,32)
    quilt(v,66,-9,94,-6.6)                                       # 어깨 받침 (오른쪽)
    v.rect(87.6,-9.2,90.2,7.7,STRAP,BLK,1)
    v.rect(44,-8.6,56,-6.8,OD_M,BLK,1.5)                          # 운반 손잡이 (오른쪽)
    v.poly([(28,-3),(62,-1),(62,3),(28,1)],STRAP,BLK,1.5); d.line([v.p(16,-2),v.p(28,-2)],fill=STRAP_D,width=6*SS); d.line([v.p(62,1),v.p(104,0)],fill=STRAP_D,width=6*SS)
    v.rect(25.6,-3,28,1.2,MET,BLK,1)
    # CLU (왼쪽): 검은 몸체 + 위 T자 폼 가로판 + 폼 블록
    v.rect(58,8,96,36,CLUB)
    foam(v,[(56.6,7.6),(97.6,7.6),(97.6,36.4),(56.6,36.4)],41,60)
    foam(v,[(59.6,12),(74,12),(74,30),(59.6,30)],42,0)
    for x in range(61,74,2):
        for z in range(14,30,3): v.circ(x,z,0.45,(28,28,30),None)
    v.rect(78,13,94,31,(58,58,60),(50,50,52),1)                    # 위 폼의 얕은 홈
    foam(v,[(64,36.4),(78,36.4),(78,39.6),(64,39.6)],43,10)         # 세로 기둥 (옆으로 튀어나옴)
    rrect(v,53.4,19,58,25,RUB,0.8); v.rect(52.2,18.4,53.6,25.6,RUB,BLK,1.5)
    v.rect(96,23,101.6,33,RUB); v.rect(101.2,23.2,102.2,32.8,(20,22,24),BLK,1.5)
    v.rect(96,15,99,21,MET,BLK,1); v.rect(96,32.6,98.4,35.8,CLUB_D,BLK,1)
    v.poly([(98.6,24),(105.4,24.4),(105,32),(99.2,32)],FOAM,BLK,2)
def front(cx,cy,s):
    def P(x,y): return ((cx+x*s)*SS,(cy-y*s)*SS)
    def C(x,y,r,f,o=BLK,w=2): X,Y=P(x,y); d.ellipse([X-r*s*SS,Y-r*s*SS,X+r*s*SS,Y+r*s*SS],fill=f,outline=o,width=w*SS)
    def R(x0,y0,x1,y1,f,o=BLK,w=2): d.rectangle([P(x0,y1),P(x1,y0)],fill=f,outline=o,width=w*SS)
    def PL(pts,f,o=BLK,w=2): d.polygon([P(*q) for q in pts],fill=f,outline=o,width=w*SS)
    # 손잡이 (뒤쪽이라 먼저)
    PL([(10,-13),(13,-13),(12.5,-24),(10.5,-24)],RUB); PL([(32,-13),(35,-13),(34.5,-24),(32.5,-24)],RUB)
    R(8,-13,36,5,CLUB); R(14,-14.6,30,-13,CLUB_D)
    PL([(7.4,3),(36.6,3),(37,8),(7.4,8.4)],FOAM_D)                                  # T자 폼 가로판
    PL([(36,3),(39.6,3),(39.6,-12.6),(36,-12.6)],FOAM_D)                            # 세로 기둥 (왼쪽 면)
    for i in range(30):
        rnd=random.Random(i+70); X,Y=P(rnd.uniform(8,39),rnd.uniform(-12,8)); 
        if not (36>(X/SS-cx)/s>8 and (cy-Y/SS)/s<3): d.ellipse([X-1.5*SS,Y-1.5*SS,X+1.5*SS,Y+1.5*SS],fill=(38,38,40))
    for yy in range(-11,0,2): R(16.5,yy,22,yy+1,MET,BLK,1)                       # DDC 냉각기 핀
    R(22.6,-1.2,24.6,0.8,(40,40,40)); C(23.6,-0.2,0.6,RED,None)                   # 빨간 표시등
    C(28,-5,5.2,RUB); C(28,-5,4.2,(20,26,28)); C(28,-5,3.4,LENS); d.ellipse([P(26.4,-3.4)[0],P(26.4,-3.4)[1],P(27.4,-4.4)[0],P(27.4,-4.4)[1]],fill=(170,220,230))
    R(30.4,0.6,35.6,4.6,CLUB_D); C(33,2.6,1.7,TEAL); C(33,2.6,0.9,LENS)            # 주간 창 (청록 테)
    R(27.4,-15,28.6,-10.2,(30,30,30),None)
    d.ellipse([P(23.6,-15.4)[0],P(23.6,-15.4)[1],P(32.4,-21.4)[0],P(32.4,-21.4)[1]],fill=FOAM,outline=BLK,width=2*SS)
    d.ellipse([P(25,-16.4)[0],P(25,-16.4)[1],P(31,-20.4)[0],P(31,-20.4)[1]],fill=(40,40,42),outline=None)
    FY=35.5*math.sin(math.radians(TILT))   # 기울기 때문에 앞 끝이 약 3cm 높음
    C(0,FY,14.4,FOAM_D); C(0,FY,11.5,(56,56,58),None); C(0,FY,8.2,(40,40,40)); C(0,FY,7.9,GOLD); C(0,FY,6.9,(30,30,30))
    C(0,FY,3.6,(60,70,80)); d.ellipse([P(-1.4,FY+1.4)[0],P(-1.4,FY+1.4)[1],P(-0.4,FY+0.4)[0],P(-0.4,FY+0.4)[1]],fill=(150,170,180))
    for i in range(26):
        rnd=random.Random(i+90); a=rnd.uniform(0,6.283); rr=rnd.uniform(11.8,14); X,Y=P(rr*math.cos(a),FY+rr*math.sin(a)); d.ellipse([X-1.5*SS,Y-1.5*SS,X+1.5*SS,Y+1.5*SS],fill=(36,36,38))
def title(x,y,t,sub=None):
    d.text((x*SS,y*SS),t,font=FB,fill=(30,30,30))
    if sub: d.text((x*SS,(y+38)*SS),sub,font=FS,fill=(80,80,80))
d.text((40*SS,24*SS),'잠식 총기 3면도 — FGM-148 재블린 (대전차 미사일)',font=FT,fill=(25,25,25))
d.text((40*SS,80*SS),'발사관 약 120cm · 지름 14cm · 폼 완충 덮개 지름 약 28cm · 조준 장치(가로로 긴 검은 상자 + 회색 T자 폼)는 앞쪽 왼편 · 발사관은 앞이 약 5° 들림 · 실제 사진 디자인 반영 · 상표 · 실제 문구 없음(지어냄)',font=FS,fill=(60,60,60))
vr=V(120,330); vrt=V(120,330,False,TILT); title(40,130,'① 오른쪽 면'); clu_side(vr,'R'); tube_side(vrt,'R')
laba(vrt,(45,9.3),'멜빵 (넓은 패드 · 버클)',300,150); laba(vrt,(70,5),'어깨 받침 (마름모 누빔 패드)',540,150); laba(vrt,(106.7,6),'앞 입구 금색 톱니 테',880,150)
laba(vrt,(6,12),'뒤 완충 덮개 (폼 · 가운데 구멍)',40,198); laba(vr,(66,9.2),'위 폼 블록 (구멍 무늬)',430,198); laba(vrt,(79,2),'스티커 (지어낸 글)',690,198); laba(vrt,(114,13),'앞 완충 덮개 (폼 · 쏘면 날아감)',960,198)
laba(vrt,(17,-3),'황갈 테이프 + 사각 리벳',40,500); laba(vrt,(25,-6),'노란 띠',270,500); laba(vrt,(50,-5),'접는 운반 손잡이',380,500); laba(vrt,(60,-9),'BCU (배터리 · 냉각 통)',560,500); laba(vr,(81.5,-20),'손잡이 · 방아쇠',790,500)
vl=V(120,880,True); vlt=V(120,880,True,TILT); title(40,620,'② 왼쪽 면 (조준 장치 쪽)','좌우를 뒤집어 그림'); tube_side(vlt,'L'); clu_side(vl,'L')
laba(vl,(98.4,2),'주간 창 (청록 테)',60,700); laba(vl,(88,6),'T자 폼 가로판',260,700); laba(vl,(71,-4),'T자 폼 세로 기둥 (손 · 얼굴 받침)',430,700); laba(vl,(55.4,0),'눈가리개',760,700)
laba(vl,(101,-5),'열상 렌즈 고무 후드',30,1062); laba(vl,(97.5,-11.5),'DDC 냉각 핀',280,1062); laba(vl,(69,-14),'배터리 칸',480,1062); laba(vlt,(54,-9),'BCU (배터리 · 냉각 통)',610,1062)
laba(vl,(102,-18.5),'렌즈 덮개 (끈에 매달림)',160,1110); laba(vl,(81,-22),'손잡이 (뒤로 휨)',400,1110)
vt=V(120,1500); title(40,1180,'③ 위에서 (앞 → 오른쪽)'); top_view(vt)
laba(vt,(66,25),'위 폼 블록 (구멍 무늬)',250,1300); laba(vt,(71,38),'T자 폼 세로 기둥',380,1200); laba(vt,(86,22),'위 폼 얕은 홈',850,1300)
laba(vt,(45,0),'멜빵',230,1400); laba(vt,(50,-7.7),'운반 손잡이',330,1600); laba(vt,(77,-7.8),'어깨 받침',620,1600)
d.text(((120+120*K+30)*SS,(1500-42*K)*SS),'← 왼쪽',font=FS,fill=(90,90,90)); d.text(((120+120*K+30)*SS,(1500+12*K)*SS),'← 오른쪽',font=FS,fill=(90,90,90))
title(40,1650,'④ 앞에서'); front(380,1850,5.6)
d.text((560*SS,1680*SS),'조준 장치 → (총의 왼쪽)',font=FS,fill=(80,80,80))
X0,Y0=780,1730
for i,(lab,txt) in enumerate([('앞 완충 덮개','둥근 폼 원반 — 떼면 금색 톱니 테 · 미사일 머리'),('조준 장치 앞면','주간 창(청록 테) · 빨간 표시등 · DDC 핀 · 큰 열상 렌즈'),('T자 폼','위 가로판 + 왼쪽 세로 기둥 — 얼굴 · 손 받침'),('손잡이','양쪽 아래로 뒤로 휨 — 오른손 쪽 방아쇠'),('기타','지어낸 일련번호 G-14 0471 K · 뒤쪽에 늘어진 멜빵 끈 · 왼쪽 면 조절 손잡이')]):
    d.text((X0*SS,(Y0+i*34)*SS),f'· {lab}: {txt}',font=FS,fill=(50,50,50))
x0=120; y0=2020
d.line([(x0*SS,y0*SS),((x0+120*K)*SS,y0*SS)],fill=(30,30,30),width=3*SS)
for c in range(0,121,5):
    h=12 if c%10==0 else 7; d.line([((x0+c*K)*SS,(y0-h)*SS),((x0+c*K)*SS,y0*SS)],fill=(30,30,30),width=2*SS)
    if c%20==0: d.text(((x0+c*K-10)*SS,(y0+4)*SS),str(c),font=FS,fill=(30,30,30))
d.text(((x0+120*K+14)*SS,(y0-14)*SS),'cm',font=FS,fill=(30,30,30))
sw=[('발사관 올리브',OD),('폼 덮개 · T자 폼',FOAM_D),('조준 장치 검정',CLUB),('고무',RUB),('렌즈',LENS),('금색 테',GOLD),('황갈 테이프',TAN),('누빈 패드',PAD)]
for i,(n,c) in enumerate(sw):
    x=1150+(i%4)*180; y=1900+(i//4)*44
    d.rectangle([x*SS,y*SS,(x+30)*SS,(y+30)*SS],fill=c,outline=(30,30,30),width=SS); d.text(((x+38)*SS,(y+4)*SS),n,font=FS,fill=(40,40,40))
img.resize((W,H),Image.LANCZOS).save('/mnt/user-data/outputs/재블린_3면도.png'); print('ok')

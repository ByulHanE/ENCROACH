import math, glob
from PIL import Image, ImageDraw, ImageFont
SS=2
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FPB=[f for f in FP if 'Bold' in f] or FP
FS=ImageFont.truetype(FP[0],17*SS); FB=ImageFont.truetype(FPB[0],30*SS); FT=ImageFont.truetype(FPB[0],40*SS); FM=ImageFont.truetype(FPB[0],11*SS)
W,H=1900,2300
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
# ======== 2차 재블린 (SBW 분석 반영: 작은 검은 CLU · 발사관 13° · 검은 8각 덮개 · 마디 띠)
TILT=13.0; PV=(81,0)
OL=(104,120,70); OL_D=(70,82,46); OL_L=(140,154,98); BLKC=(28,28,30); BLK2=(44,44,46); FOAMG=(78,78,80); CLUB=(36,38,38); CLUB2=(52,54,54)
TAN=(176,156,104); GLASS=(40,70,80); BROWN=(92,64,40)
def octo_side(v,x0,x1,r,c,o=BLK):
    """8각 원반/관 옆모습: 사각 + 면 경계선 (±r·0.41)"""
    v.rect(x0,-r,x1,r,c,o,2)
    for yy in (r*0.41,-r*0.41): v.line((x0,yy),(x1,yy),tuple(max(0,k-14) for k in c),1.5)
def tube_side(v,side):
    # 발사관 (8각): 뒤 몸통 X10~86 r6.8, 앞 몸통 86~110 r7.4
    v.tube(10,86,0,6.8,OL); v.tube(86,110,0,7.4,OL)
    for yy in (2.8,-2.8): v.line((10,yy),(110,yy),OL_D,1.2)
    for x in (16,30,44,58,72,96): v.rect(x-0.7,-7.2,x+0.7,7.2,OL_L,BLK,1)            # 밝은 마디 띠
    v.rect(20,-6.95,22,6.95,BLKC,BLK,1); v.rect(23,-6.95,25.4,6.95,YEL,BLK,1)          # 검정 · 노랑 띠
    v.rect(84.5,-7.6,87.5,7.6,OL_D,BLK,1.5)                                             # 앞 몸통 이음 테
    # 덮개: 검은 8각 원반 (뒤 X0~10 r13 · 앞 X110~120 r13.4)
    octo_side(v,0,10,13,BLKC); octo_side(v,110,120,13.4,BLKC)
    # 멜빵 고리 (위, 양 끝)
    for x in (13,107): v.poly([(x-1.5,7.0),(x-1.2,9.4),(x+1.2,9.4),(x+1.5,7.0),(x+0.9,7.0),(x+0.7,8.7),(x-0.7,8.7),(x-0.9,7.0)],OL_D,BLK,1)
    # 아래 받침 (BCU)
    v.rect(46,-9.6,66,-6.6,BLK2,BLK,1.5); v.rect(48,-10.4,64,-9.6,BLKC,BLK,1)
    if side=='R':
        # U자 운반 손잡이 (오른쪽 옆면)
        v.poly([(44,-0.5),(45.5,-6.0),(57.5,-6.0),(59,-0.5),(57.8,-0.5),(56.6,-4.8),(46.4,-4.8),(45.2,-0.5)],OL_D,BLK,1.5)
        v.rect(43.4,-1.2,46,0.4,OL_L,BLK,1); v.rect(57,-1.2,59.6,0.4,OL_L,BLK,1)
        v.rect(90,-3,104,3,OL_D,BLK,1)                                                  # 앞 몸통 옆 판
        v.text(30.5,3.4,'G-14 0471 K',FM,(225,225,205))
    else:
        v.rect(70,-4.5,82,-2.5,BLK2,BLK,1)                                              # CLU 연결 받침
def cap_side(v):
    v.rect(119.6,-9.0,120.6,9.0,BLK2,BLK,1.5); v.rect(120.6,-1.5,121.4,1.5,BLK2,BLK,1)    # 앞 덮개 (안쪽 판 + 당김 손잡이)
ORG=(214,118,40)   # 잠식 표시 주황 (SBW 의 노랑 대신)
def clu_side(v,side):
    # 조준 장치 CLU (SBW 구성 참고): 옆으로 넓은 검은 상자 X72~92 · Y−16~4 · Z11~40 + 발사관 연결 팔 · 위 열린 후드 · 바깥 덩어리 · 아래 배터리
    v.rect(72,-16,92,4,CLUB,BLK,2)
    v.rect(76,4,88,5.4,CLUB2,BLK,1.2)                                                    # 위 후드 테
    v.poly([(70,2),(80,2),(80,5.2),(71,4.6)],FOAMG,BLK,1.2)                               # 뒤 위 회색 이마받이
    v.rect(74,-22,88,-16,CLUB,BLK,1.5); v.rect(74,-18.6,88,-17.4,(120,122,120),BLK,1)     # 배터리 + 걸쇠 띠
    v.rect(67,-7,72,-1,RUB,BLK,1.5); v.rect(65.8,-7.6,67.2,-0.4,RUB,BLK,1.5)              # 눈가리개
    v.poly([(92,-10.6),(94,-11.4),(95.4,-9),(95.4,-3),(94,-0.6),(92,-1.4)],BLKC,BLK,1.5)   # 열상 렌즈 테 (8각)
    v.rect(95.4,-9.2,95.9,-2.8,(70,48,30),BLK,1)                                          # 렌즈 (갈색)
    v.rect(92,-11,94.4,-1,(40,40,42),BLK,1)                                              # 냉각 원통
    if side=='L':                                                                         # 바깥 면 (Z40)
        v.rect(72,3.2,92,4,ORG,None,0)                                                    # 위 가장자리 주황 띠
        for k in range(5): v.rect(73.5,-11+k*1.6,79,-10.2+k*1.6,(58,58,60),BLK,1)         # 가로 홈 고무 패드
        v.rect(81,-10,90,-2,CLUB2,BLK,1); v.rect(82,-8.4,86.6,-5.4,(30,60,36),BLK,1)      # 조작판 · 표시창
        for x in (87.8,89): v.circ(x,-4,0.55,(96,98,96),BLK,1)
    # 손잡이 2개 (안쪽 · 바깥쪽 가장자리, 뒤로 살짝 휨)
    v.poly([(79,-16),(83,-16),(82.2,-27),(79.4,-27),(78.6,-21)],RUB,BLK,2)
    for yy in (-19,-21.5,-24): v.line((79.2,yy),(82.4,yy+0.3),(64,64,64),1)
    v.line((80.5,-27),(76,-24),(30,30,30),1.2); v.line((76,-24),(75,-22),(30,30,30),1.2)  # 손잡이 → 배터리 줄
    if side=='R':
        v.poly([(83.4,-17.6),(84.6,-17.6),(84.2,-20.8),(83.6,-20.8)],(90,90,90),BLK,1.5)  # 방아쇠
def top_view(v):
    v.tube(10,86,0,6.8,OL); v.tube(86,110,0,7.4,OL)
    for x in (16,30,44,58,72,96): v.rect(x-0.7,-7.2,x+0.7,7.2,OL_L,BLK,1)
    v.rect(20,-6.95,22,6.95,BLKC,BLK,1); v.rect(23,-6.95,25.4,6.95,YEL,BLK,1)
    octo_side(v,0,10,13,BLKC); octo_side(v,110,120,13.4,BLKC)
    for x in (13,107): v.rect(x-1.5,-1.0,x+1.5,1.0,OL_D,BLK,1)
    v.rect(44,-8.0,59,-6.8,OL_D,BLK,1.5)                                                # 손잡이 (오른쪽)
    # CLU (왼쪽 Z11~40) · 연결 팔 Z6~11
    v.rect(74,6,90,11,BLK2,BLK,1.5)
    v.rect(72,11,92,40,CLUB,BLK,2)
    v.rect(76,14,88,25,(16,16,18),CLUB2,3)                                                  # 위 열린 후드 (창)
    v.rect(72,28,92,40,(30,32,32),BLK,1.5); v.rect(72,38.8,92,40,ORG,None,0)                 # 바깥 덩어리 + 주황 띠
    v.poly([(70,12),(80,12),(80,24),(70,24)],FOAMG,BLK,1.2)                                  # 이마받이
    v.rect(67,15,72,21,RUB,BLK,1.5); v.rect(65.8,14.4,67.2,21.6,RUB,BLK,1.5)
    v.rect(92,13.4,95.4,22.6,BLKC,BLK,1.5); v.rect(92,22.6,94.4,25.4,(40,40,42),BLK,1)
def front(cx,cy,s):
    def P(x,y): return ((cx+x*s)*SS,(cy-y*s)*SS)
    def C(x,y,r,f,o=BLK,w=2): X,Y=P(x,y); d.ellipse([X-r*s*SS,Y-r*s*SS,X+r*s*SS,Y+r*s*SS],fill=f,outline=o,width=w*SS)
    def R(x0,y0,x1,y1,f,o=BLK,w=2): d.rectangle([P(x0,y1),P(x1,y0)],fill=f,outline=o,width=w*SS)
    def OCT(x,y,r,f,o=BLK,w=2): d.polygon([P(x+r*math.cos(math.radians(22.5+45*i)),y+r*math.sin(math.radians(22.5+45*i))) for i in range(8)],fill=f,outline=o,width=w*SS)
    FY=(120-81)*math.sin(math.radians(TILT))
    # CLU (앞에서): 연결 팔 · 넓은 몸체 · 바깥 덩어리(주황 띠) · 큰 열상 렌즈 · 작은 회색 렌즈 · 냉각 원통 · 단추 · 배터리 · 손잡이 2
    d.polygon([P(11,-16),P(13.6,-16),P(13.2,-27),P(11.4,-27)],fill=RUB,outline=BLK,width=2*SS)
    d.polygon([P(36.4,-16),P(39,-16),P(38.6,-27),P(36.8,-27)],fill=RUB,outline=BLK,width=2*SS)
    d.line([P(12.3,-27),P(15,-27),P(18,-21)],fill=(30,30,30),width=2*SS); d.line([P(37.7,-27),P(34,-27),P(30,-21)],fill=(30,30,30),width=2*SS)
    R(18,-22,30,-16,CLUB); R(18,-18.6,30,-17.4,(120,122,120))
    R(6,-6,11,2,BLK2)
    R(11,-16,40,4,CLUB); R(28,-14,40,4,(30,32,32)); R(38.8,-14,40,4,ORG,None,0)
    R(14,4,24,5.4,CLUB2)
    OCT(18,-6,4.8,BLKC); OCT(18,-6,3.8,(70,48,30)); d.ellipse([P(16.4,-4.4)[0],P(16.4,-4.4)[1],P(17.2,-5.2)[0],P(17.2,-5.2)[1]],fill=(200,170,130))
    OCT(13,-11.5,1.6,(96,98,98)); R(22.6,-11,25.4,-1,(40,40,42)); 
    for yy in range(-10,-1,2): d.line([P(22.6,yy),P(25.4,yy)],fill=(70,70,72),width=SS)
    OCT(22,1.6,1.2,(150,120,50))
    # 앞 덮개 (8각 고리 + 안쪽 판 = 앞 덮개)
    OCT(0,FY,13.4,BLKC); OCT(0,FY,9.2,BLK2); OCT(0,FY,8.8,(36,36,38),None)
    R(-1.5,FY-1.5,1.5,FY+1.5,(60,60,62)); 
def title(x,y,t,sub=None):
    d.text((x*SS,y*SS),t,font=FB,fill=(30,30,30))
    if sub: d.text((x*SS,(y+38)*SS),sub,font=FS,fill=(80,80,80))
d.text((40*SS,24*SS),'잠식 총기 3면도 (2차) — FGM-148 재블린',font=FT,fill=(25,25,25))
d.text((40*SS,80*SS),'Superb Warfare 재블린 구성을 따르되 잠식식으로: 옆으로 넓은 검은 조준 장치 · 발사관 13° 앞 들림 · 검은 8각 완충 덮개 · 밝은 마디 띠 — 앞 덮개(안쪽 판)는 손으로 벗겨야 발사',font=FS,fill=(60,60,60))
vr=V(120,350); vrt=V(120,350,False,TILT,PV); title(40,130,'① 오른쪽 면')
clu_side(vr,'R'); tube_side(vrt,'R'); cap_side(vrt)
laba(vrt,(13,9.2),'멜빵 고리',260,150); laba(vrt,(58,7.2),'밝은 마디 띠',480,150); laba(vrt,(115,13.4),'앞 완충 덮개 (검은 8각 고리)',900,150); laba(vrt,(121,1.5),'앞 덮개 판 (손으로 벗김)',1150,250)
laba(vrt,(5,-13),'뒤 완충 덮개 (발사 때 날아감)',40,610); laba(vrt,(24,-6),'노랑 · 검정 띠',330,610); laba(vrt,(52,-5.4),'U자 운반 손잡이',530,610)
laba(vrt,(56,-10),'아래 받침 (BCU)',730,650); laba(vr,(81,-24),'손잡이 2 · 방아쇠',930,610); laba(vr,(95.6,-6),'열상 렌즈 (갈색 · 8각 테)',1150,500)
vl=V(120,990,True); vlt=V(120,990,True,TILT,PV); title(40,690,'② 왼쪽 면 (조준 장치 쪽)','좌우를 뒤집어 그림')
tube_side(vlt,'L'); cap_side(vlt); clu_side(vl,'L')
laba(vl,(76,-8),'가로 홈 고무 패드',560,1240); laba(vl,(85.5,-7),'조작판 · 표시창',140,1240); laba(vl,(66.5,-4),'눈가리개',560,800); laba(vl,(81,-19),'배터리 · 걸쇠',820,1240)
laba(vl,(82,3.6),'위 가장자리 주황 띠',820,800); laba(vl,(81,-24),'손잡이',380,1240); laba(vl,(75,4.4),'이마받이',380,800)
vt=V(120,1650); title(40,1290,'③ 위에서 (앞 → 오른쪽)'); top_view(vt)
laba(vt,(82,19.5),'위 열린 후드',860,1420); laba(vt,(82,39.4),'바깥 덩어리 · 주황 띠',860,1350); laba(vt,(82,8.5),'발사관 연결 팔',860,1530); laba(vt,(51,-7.4),'운반 손잡이',420,1770); laba(vt,(13,0),'멜빵 고리',140,1530)
d.text(((120+120*K+30)*SS,(1650-30*K)*SS),'← 왼쪽',font=FS,fill=(90,90,90)); d.text(((120+120*K+30)*SS,(1650+12*K)*SS),'← 오른쪽',font=FS,fill=(90,90,90))
title(40,1850,'④ 앞에서'); front(380,2045,5.6)
d.text((560*SS,1880*SS),'조준 장치 → (총의 왼쪽)',font=FS,fill=(80,80,80))
X0,Y0=760,1940
for i,(lab,txt) in enumerate([('조준 장치','앞뒤 20 · 높이 20 · 폭 29cm 옆으로 넓은 상자 — 위 열린 후드 · 바깥 덩어리(주황 띠) · 8각 열상 렌즈 · 냉각 원통 · 배터리'),('발사관','8각 · 밝은 마디 띠 6줄 · 노랑 검정 띠 · 조준 장치보다 13° 앞이 들림'),('덮개','검은 8각 고리 — 앞은 안쪽 판(앞 덮개)을 손으로 벗김 · 뒤는 쏘면 날아감'),('손잡이','CLU 아래 2개 (오른쪽 방아쇠)')]):
    d.text((X0*SS,(Y0+i*34)*SS),f'· {lab}: {txt}',font=FS,fill=(50,50,50))
x0=120; y0=2260
d.line([(x0*SS,y0*SS),((x0+120*K)*SS,y0*SS)],fill=(30,30,30),width=3*SS)
for c in range(0,121,5):
    h=12 if c%10==0 else 7; d.line([((x0+c*K)*SS,(y0-h)*SS),((x0+c*K)*SS,y0*SS)],fill=(30,30,30),width=2*SS)
    if c%20==0: d.text(((x0+c*K-10)*SS,(y0+4)*SS),str(c),font=FS,fill=(30,30,30))
d.text(((x0+120*K+14)*SS,(y0-14)*SS),'cm',font=FS,fill=(30,30,30))
sw=[('발사관 올리브',OL),('밝은 마디',OL_L),('덮개 · 검정',BLKC),('조준 장치',CLUB),('폼',FOAMG),('고무',RUB),('열상 렌즈',BROWN),('주황 표시',ORG)]
for i,(n,c) in enumerate(sw):
    x=1150+(i%4)*180; y=2110+(i//4)*44
    d.rectangle([x*SS,y*SS,(x+30)*SS,(y+30)*SS],fill=c,outline=(30,30,30),width=SS); d.text(((x+38)*SS,(y+4)*SS),n,font=FS,fill=(40,40,40))
img.resize((W,H),Image.LANCZOS).save('/mnt/user-data/outputs/재블린_3면도_2차.png'); print('ok')

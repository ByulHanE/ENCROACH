import math, glob
from PIL import Image, ImageDraw, ImageFont
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FB=[f for f in FP if 'Bold' in f][0]
def F(s,b=False): return ImageFont.truetype(FB if b else FP[0],s)
REAL=False
def path(R, mode):
    """게임 비행 경로 (칸): 발사 → 밀려남 3칸 → 점화 → 상승 → (유지) → 종말."""
    pts=[(0,1.5),(3,1.2)]                 # 소프트 런치: 앞으로 툭, 살짝 처짐
    if MODE=='C':   # 실제 모양 · 높이 2배
        if mode=='TOP': H=max(4,min(24,0.66*R)); climb=37.5; dive=43
        else: H=max(2,min(9,0.34*R)); climb=23; dive=None
    elif REAL:   # 교범 그림의 실제 각도 (가로 · 세로 같은 비율로 줄임: 2000m → 150칸)
        if mode=='TOP': H=max(3,min(12,0.33*R)); climb=21; dive=25
        else: H=max(1.5,min(4.5,0.17*R)); climb=12; dive=None
    elif mode=='TOP':
        H=max(8,min(40,0.35*R)); climb=55; dive=50
    else:
        H=max(3,min(12,0.12*R)); climb=30; dive=None
    x0,y0=3,1.2
    xc=x0+(H-y0)/math.tan(math.radians(climb))
    if mode=='TOP':
        xd=R-H/math.tan(math.radians(dive))
        if xd<xc:   # 가까우면 꼭대기에서 바로 내려꽂힘 (꼭대기 낮춤)
            H=(R-x0)/(1/math.tan(math.radians(climb))+1/math.tan(math.radians(dive)))+y0*0.5
            xc=x0+(H-y0)/math.tan(math.radians(climb)); xd=xc
        pts+= [(xc,H),(xd,H),(R,0)]
    else:
        pts+= [(xc,H),(R,0)]
    return pts, H
import sys
MODE=sys.argv[1] if len(sys.argv)>1 else 'B'
REAL=MODE=='A'
OUT=f'/tmp/jav/flight_{MODE}.png'
W,Hh=1700,1040
img=Image.new('RGB',(W,Hh),(232,228,216)); d=ImageDraw.Draw(img)
d.text((30,16),('재블린 비행 경로 — C안: 실제 모양 그대로 높이만 2배' if MODE=='C' else '재블린 비행 경로 — 실제 각도 (교범 그림을 가로 · 세로 같은 비율로 줄임: 2000m → 150칸)' if REAL else '재블린 비행 경로 — 게임용 (칸 단위, 교범 그림을 마인크래프트 크기로 줄임)'),font=F(30,True),fill=(25,25,25))
def panel(y0,mode,title,sub,col):
    ox,oy=110,y0+400; sx=9.0; sy=7.0
    d.text((30,y0+10),title,font=F(26,True),fill=(30,30,30)); d.text((30,y0+46),sub,font=F(18),fill=(70,70,70))
    d.line([(ox,oy),(ox+150*sx,oy)],fill=(40,40,40),width=2); d.line([(ox,oy),(ox,oy-45*sy)],fill=(40,40,40),width=2)
    for v in range(0,151,25): d.line([(ox+v*sx,oy),(ox+v*sx,oy+8)],fill=(40,40,40),width=2); d.text((ox+v*sx-12,oy+10),f'{v}',font=F(16),fill=(40,40,40))
    for v in range(0,41,10): d.line([(ox-8,oy-v*sy),(ox,oy-v*sy)],fill=(40,40,40),width=2); d.text((ox-46,oy-v*sy-10),f'{v}',font=F(16),fill=(40,40,40))
    d.text((ox+150*sx-120,oy+30),'대상까지 거리 (칸)',font=F(16),fill=(40,40,40)); d.text((ox+12,oy-45*sy-4),'높이 (칸)',font=F(16),fill=(40,40,40))
    for R in (20,40,70,100,130,150):
        pts,H=path(R,mode)
        P=[(ox+x*sx,oy-y*sy) for x,y in pts]
        d.line(P,fill=col,width=3)
        d.ellipse([P[-1][0]-6,P[-1][1]-6,P[-1][0]+6,P[-1][1]+6],fill=(200,40,30))
        d.text((P[2][0]-10,P[2][1]-26),f'{H:.0f}',font=F(15,True),fill=col)
    d.text((ox+10,oy-26),'발사 → 3칸 밀려남 → 점화',font=F(15),fill=(90,90,90))
panel(60,'TOP','① 톱 어택 (TOP) — 위에서 내려꽂기',('꼭대기 = 거리 × 0.66 (최대 24칸) · 약 38° 로 오름 → 높이 유지 → 약 43° 로 내려꽂힘' if MODE=='C' else '꼭대기 = 거리 × 0.33 (최대 12칸 = 실제 160m) · 21° 로 오름 → 높이 유지 → 25° 로 내려옴' if REAL else '꼭대기 높이 = 거리 × 0.35 (최소 8 · 최대 40칸) · 55° 로 솟구침 → 높이 유지 → 50° 로 내려꽂힘 · 위가 막혀 있으면 자동으로 다이렉트'),(40,110,60))
panel(530,'DIR','② 다이렉트 (DIR) — 낮게 곧바로',('꼭대기 = 거리 × 0.34 (최대 9칸) · 약 23° 로 오른 뒤 완만하게 내려감' if MODE=='C' else '꼭대기 = 거리 × 0.17 (최대 4.5칸 = 실제 60m) · 12° 로 오른 뒤 아주 완만하게(약 2°) 미끄러져 내려감' if REAL else '꼭대기 높이 = 거리 × 0.12 (최소 3 · 최대 12칸) · 30° 로 오른 뒤 대상까지 비스듬히 미끄러져 내려감 · 실내 · 다리 밑 · 가까운 대상용'),(40,70,150))
d.text((110,Hh-36),'빨간 점 = 대상 · 선 위 숫자 = 꼭대기 높이(칸)',font=F(16),fill=(60,60,60))
img.save(OUT); print('ok')

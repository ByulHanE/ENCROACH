import struct
from PIL import Image, ImageDraw, ImageFont
f=open('/tmp/rm_Chicago.bin','rb'); n,r=struct.unpack('>ii',f.read(8)); px=struct.unpack(f'>{n*n}i',f.read(4*n*n)); k=struct.unpack('>i',f.read(4))[0]
marks=[struct.unpack('>iiii',f.read(16)) for _ in range(k)]
mp=Image.new('RGB',(n,n)); mp.putdata([((v>>16)&255,(v>>8)&255,v&255) for v in px])
K=3; W,H=380,250
GREEN=(0x5C,0xFF,0x8A); DIM=(0x2F,0x9A,0x52); DARK=(0x0F,0x3A,0x1E); BG=(0x05,0x12,0x09)
im=Image.new('RGB',(W*K,H*K),BG); d=ImageDraw.Draw(im)
fn=lambda s: ImageFont.truetype('/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc',int(s*K),index=1)
tabs=["상태 F1","생체 F2","지역 지도 F3","진영 F4"]
for t,lab in enumerate(tabs):
    tx=8+t*91
    if t==2: d.rectangle((tx*K,6*K,(tx+86)*K,19*K),fill=GREEN); d.text(((tx+43)*K,12.5*K),lab,font=fn(7),fill=BG,anchor='mm')
    else: d.rectangle((tx*K,6*K,(tx+86)*K,19*K),outline=DARK,width=K); d.text(((tx+43)*K,12.5*K),lab,font=fn(7),fill=DIM,anchor='mm')
d.rectangle((6*K,23*K,(W-6)*K,24*K),fill=DIM)
d.text((12*K,30*K),"확보한 지도 2",font=fn(7),fill=DIM)
for i,nm in enumerate(["시카고","밀워키"]):
    y=46+i*15
    if i==0: d.rectangle((10*K,y*K,150*K,(y+13)*K),fill=GREEN); d.text((14*K,(y+2)*K),nm,font=fn(7),fill=BG)
    else: d.text((14*K,(y+2)*K),nm,font=fn(7),fill=DIM)
d.rectangle((156*K,30*K,157*K,(H-8)*K),fill=DARK)
ox,oy,S=166,32,192
im.paste(mp.resize((S*K,S*K),Image.LANCZOS),(ox*K,oy*K))
for q in range(5):
    d.line(((ox+q*48)*K,oy*K,(ox+q*48)*K,(oy+S)*K),fill=(30,80,45),width=1)
    d.line((ox*K,(oy+q*48)*K,(ox+S)*K,(oy+q*48)*K),fill=(30,80,45),width=1)
COL=[0xFF4A4A,0x4A8CFF,0xFF9A30,0xFFE070,0xB8FF70,0xE070FF,0xFFC040,0x70FFE6,0xE8E8E8,0xFFFFFF,0xC8C860,0xFFD84A,0x70C8FF,0xFFFFFF,0xFFC040,0x8AB4FF]
major={0,1,5,9,11,13,14}
def glyph(kd,x,y):
    c=COL[kd]; c=((c>>16)&255,(c>>8)&255,c&255)
    d.rectangle(((x-3)*K,(y-3)*K,(x+4)*K,(y+4)*K),fill=BG); d.rectangle(((x-2)*K,(y-2)*K,(x+3)*K,(y+3)*K),fill=c)
    if kd==0: d.rectangle((x*K,(y-2)*K,(x+1)*K,(y+3)*K),fill='white'); d.rectangle(((x-2)*K,y*K,(x+3)*K,(y+1)*K),fill='white')
    if kd==1: d.rectangle((x*K,y*K,(x+1)*K,(y+1)*K),fill='white')
    if kd==2: d.rectangle((x*K,(y-2)*K,(x+1)*K,(y+2)*K),fill='white')
kk=S/n
for t,mx,mz,o in marks:
    if o==1 or t not in major: continue
    glyph(t,int(ox+(mx+0.5)*kk),int(oy+(mz+0.5)*kk))
for t,mx,mz,o in marks:
    if o!=1: continue
    dx,dz=mx-n/2,mz-n/2; L=max(abs(dx),abs(dz)); x=int(ox+S/2+dx/L*(S/2-8)); y=int(oy+S/2+dz/L*(S/2-8)); glyph(t,x,y)
# player
x,y=ox+110,oy+80; d.rectangle(((x-2)*K,(y-2)*K,(x+3)*K,(y+3)*K),fill='white'); d.line((x*K,y*K,(x+5)*K,(y-5)*K),fill='white',width=K)
d.text(((ox+94)*K,(oy+2)*K),"N",font=fn(7),fill=GREEN); d.text(((ox+S-10)*K,(oy+2)*K),"x1",font=fn(7),fill=GREEN)
d.text((ox*K,(oy+S+5)*K),"시카고 · 화면 폭 약 13.2 km",font=fn(7),fill=DIM)
d.text((ox*K,(oy+S+15)*K),"휠 / + - : 확대 · 축소",font=fn(6.5),fill=DARK)
ly=46+2*15+6; d.rectangle((10*K,ly*K,150*K,(ly+1)*K),fill=DARK)
for i,(kd,nm) in enumerate([(0,"병원"),(1,"경찰서"),(15,"파출소"),(2,"소방서"),(5,"쇼핑몰"),(6,"주유소"),(7,"편의점"),(3,"학교"),(13,"공항"),(14,"산업단지")]):
    x=14+(i%2)*70; y=ly+9+(i//2)*12; glyph(kd,x,y); d.text(((x+7)*K,(y-5)*K),nm,font=fn(7),fill=DIM)
im.save('/mnt/user-data/outputs/regionmap_gauge.png'); print(im.size)
# HUD mock (mid-download 55%)
K=3; HW,HH=236,92; hud=Image.new('RGB',(HW*K+40,HH*K+40),(70,90,60)); h=ImageDraw.Draw(hud); X,Y=20,20
h.rectangle((X,Y,X+HW*K,Y+HH*K),fill=(8,20,24),outline=(0x2E,0x8A,0x9C),width=K)
mx,my=X+6*K,Y+6*K; M=80*K
h.rectangle((mx-K,my-K,mx+M+K,my+M+K),fill=(0x3A,0x98,0xAC)); h.rectangle((mx,my,mx+M,my+M),fill=(4,16,8))
import math
order=sorted(range(64),key=lambda i: math.hypot(i%8-3.5,i//8-3.5)+((i%8)*7+(i//8)*13)%5*0.45)
small=mp.resize((M,M),Image.LANCZOS); ts=M//8
for kq,ti in enumerate(order):
    tx,ty=ti%8,ti//8
    if kq<35: hud.paste(small.crop((tx*ts,ty*ts,tx*ts+ts,ty*ts+ts)),(mx+tx*ts,my+ty*ts))
    elif kq==35: h.rectangle((mx+tx*ts,my+ty*ts,mx+tx*ts+ts,my+ty*ts+ts),fill=(0x2E,0x8A,0x9C))
for q in range(1,8):
    h.line((mx+q*ts,my,mx+q*ts,my+M),fill=(30,70,45)); h.line((mx,my+q*ts,mx+M,my+q*ts),fill=(30,70,45))
CY=(0x8A,0xF0,0xFF); DM=(0x3A,0x98,0xAC)
tx=mx+M+8*K
h.text((tx,Y+5*K),"지역 지도 다운로드",font=fn(7),fill=CY); h.text((X+HW*K-6*K,Y+5*K),"55%",font=fn(7),fill=CY,anchor='ra')
h.text((tx,Y+16*K),"시카고",font=fn(7.5),fill=CY)
bw=(X+HW*K-6*K)-tx; by=Y+34*K
h.rectangle((tx,by,tx+bw,by+8*K),fill=(0x0E,0x2A,0x30),outline=DM)
for i in range(0,int(bw*0.55),4*K): h.rectangle((tx+i,by+K,tx+min(int(bw*0.55),i+3*K),by+7*K),fill=CY)
h.text((tx,Y+46*K),"타일 36 / 64",font=fn(6.5),fill=DM); h.text((X+HW*K-6*K,Y+46*K),"5.1MB/s",font=fn(6.5),fill=DM,anchor='ra')
h.text((tx,Y+58*K),"건물 블록 · 구역",font=fn(6.5),fill=DM)
h.text((tx,Y+70*K),"남은 시간 4초",font=fn(6.5),fill=DM); h.text((X+HW*K-6*K,Y+70*K),"22.0 / 40 MB",font=fn(6.5),fill=DM,anchor='ra')
hud.save('/mnt/user-data/outputs/regionmap_upload_hud.png'); print(hud.size)

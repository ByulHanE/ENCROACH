"""게임 안 CLU 화면 미리보기 — JavelinClient.render 와 같은 배치 (틀 그림 · 켜진 단추 · 녹색 창 · 대상 틀 · 글씨)."""
import glob, random, math
from PIL import Image, ImageDraw, ImageFont, ImageFilter
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FB=[f for f in FP if 'Bold' in f][0]
F=ImageFont.truetype(FB,15); FT=ImageFont.truetype(FB,26)
T='/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/'
W,H=1280,720; G=(92,255,138); DIM=(47,154,82); AMB=(255,190,60)
def world(seed=2):
    r=random.Random(seed); im=Image.new('RGB',(W,H)); d=ImageDraw.Draw(im)
    for y in range(H):
        t=y/H; c=(int(120+60*t),int(160+40*t),int(205+20*t)) if t<0.5 else (int(96-20*(t-0.5)),int(120-30*(t-0.5)),int(70-20*(t-0.5)))
        d.line([(0,y),(W,y)],fill=c)
    for i in range(10):
        x=r.randint(0,W); w=r.randint(60,180); h=r.randint(60,200); d.rectangle([x,360-h,x+w,360],fill=(110,104,96))
        for k in range(6): d.rectangle([x+8+k*24,360-h+12,x+20+k*24,360-h+28],fill=(60,64,70))
    # 대형 감염체 (블록 몹 느낌)
    cx,cy=700,330
    d.rectangle([cx-26,cy-90,cx+26,cy-40],fill=(120,40,40)); d.rectangle([cx-36,cy-40,cx+36,cy+40],fill=(150,60,55))
    d.rectangle([cx-30,cy+40,cx-6,cy+100],fill=(110,40,40)); d.rectangle([cx+6,cy+40,cx+30,cy+100],fill=(110,40,40))
    d.rectangle([cx-60,cy-36,cx-36,cy+30],fill=(140,55,50)); d.rectangle([cx+36,cy-36,cx+60,cy+30],fill=(140,55,50))
    d.rectangle([cx-14,cy-74,cx-6,cy-66],fill=(255,230,80))
    return im.filter(ImageFilter.GaussianBlur(0.6)), (cx,cy+5,110)
def lit(im,d,x,y,lab):
    b=Image.open(T+'javelin_btn.png'); im.paste(b,(x-40,y-40),b)
    bb=d.textbbox((0,0),lab,font=F); d.text((x-(bb[2]-bb[0])/2,y-9),lab,font=F,fill=G)
def corners(d,cx,cy,s,w,col):
    l=max(4,int(s*0.4))
    for ax in (-1,1):
        for ay in (-1,1):
            x=cx+ax*s; y=cy+ay*s
            d.line([(x,y),(x-ax*l,y)],fill=col,width=w); d.line([(x,y),(x,y-ay*l)],fill=col,width=w)
def clu(state):
    im,(tx,ty,half)=world(); im=im.convert('RGBA')
    x0,y0,x1,y1=300,120,980,560
    ov=Image.new('RGBA',(W,H),(0,0,0,0)); od=ImageDraw.Draw(ov)
    od.rectangle([x0,y0,x1,y1],fill=(0,26,8,0x60)); im=Image.alpha_composite(im,ov)
    ov=Image.new('RGBA',(W,H),(0,0,0,0)); od=ImageDraw.Draw(ov); od.rectangle([x0,y0,x1,y1],fill=(48,255,96,0x30))
    for y in range(y0,y1,3): od.line([(x0,y),(x1,y)],fill=(0,0,0,0x26))
    im=Image.alpha_composite(im,ov)
    fr=Image.open(T+'javelin_clu.png'); im=Image.alpha_composite(im,fr)
    d=ImageDraw.Draw(im)
    lit(im,d,390,70,'DAY'); lit(im,d,557,70,'WFOV'); lit(im,d,390,650,'BCU')
    if state.get('seek'): lit(im,d,891,70,'SEEK')
    lit(im,d,1060,200 if state['mode']=='TOP' else 340,state['mode'])
    if state.get('msl',True): lit(im,d,724,650,'MSL')
    cx,cy=W//2,H//2
    d.line([(cx,y0+10),(cx,y1-10)],fill=G+(150,)); d.line([(x0+10,cy),(x1-10,cy)],fill=G+(150,))
    if state.get('seek') or state.get('lock'):
        lock=state.get('lock'); f=1 if lock else state['f']
        box=half+(1-f)*H*0.12
        col=G if lock else AMB
        corners(d,tx,ty,int(box),4 if lock else 2,col)
        ly=int(ty-box)-26
        if lock:
            d.rectangle([tx-36,ly-4,tx+36,ly+20],fill=(0,0,0,170)); d.text((tx-24,ly-2),'LOCK',font=F,fill=G)
        else:
            txt='잠그는 중'; w=d.textlength(txt,font=F)+60
            d.rectangle([tx-w/2-4,ly-4,tx+w/2+4,ly+20],fill=(0,0,0,150)); d.text((tx-w/2,ly-2),txt,font=F,fill=AMB)
            for k in range(5):
                bx=tx+w/2-54+k*11
                d.rectangle([bx,ly+2,bx+7,ly+15],fill=AMB if k<round(f*5) else None,outline=AMB)
    d.text((x0+24,y0+16),f"{state['mode']}  WFOV ×4",font=F,fill=G)
    dist=state.get('dist','--- m'); d.text((x1-24-d.textlength(dist,font=F),y0+16),dist,font=F,fill=G)
    d.text((x0+24,y1-30),'BCU',font=F,fill=DIM)
    for k in range(5):
        bx=x0+64+k*12; d.rectangle([bx,y1-28,bx+8,y1-14],fill=DIM if k<4 else None,outline=DIM)
    d.text((x0+136,y1-30),'냉각 OK',font=F,fill=DIM); t='잠식 · CLU-K9'; d.text((x1-24-d.textlength(t,font=F),y1-30),t,font=F,fill=DIM)
    if state.get('hint'):
        h=state['hint']; w=d.textlength(h,font=F); d.rectangle([cx-w/2-8,y1-66,cx+w/2+8,y1-42],fill=(0,0,0,170)); d.text((cx-w/2,y1-64),h,font=F,fill=AMB)
    # 핫바 (게임 화면 느낌)
    d.rectangle([cx-182,H-44,cx+182,H-4],fill=(30,30,30,200),outline=(200,200,200,255),width=2)
    return im.convert('RGB')
shots=[('① 새 관 — 앞 덮개를 아직 안 벗김 (안내 문구 없음)',{'mode':'TOP'}),
       ('② 사격 키를 누르고 있는 중 — 잠그는 중 (호박색 틀이 좁혀 옴 · 삐 소리 빨라짐)',{'mode':'TOP','seek':True,'f':0.6,'dist':'143 m'}),
       ('③ 잠김 LOCK — 키를 떼면 발사 (안 잠겼으면 안 쏨)',{'mode':'TOP','seek':True,'lock':True,'dist':'143 m'}),
       ('④ 다이렉트 모드 (사격 방식 전환 키) · 빈 관',{'mode':'DIR','msl':False})]
S=Image.new('RGB',(1280*2+30,(720+50)*2+70),(232,228,216)); d=ImageDraw.Draw(S)
d.text((20,14),'재블린 조준 장치(CLU) 화면 — 안내 문구 삭제 · 잠겨야만 발사 (요구 #268)',font=FT,fill=(25,25,25))
for i,(lab,st) in enumerate(shots):
    x=10+(i%2)*1290; y=60+(i//2)*770
    d.text((x+6,y),lab,font=ImageFont.truetype(FB,20),fill=(30,30,30)); S.paste(clu(st),(x,y+36))
S.save('/mnt/user-data/outputs/재블린_조준화면_게임.png'); print(S.size)

import math, glob, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FB=[f for f in FP if 'Bold' in f][0]
def font(s,b=True): return ImageFont.truetype(FB if b else FP[0],s)
G=(92,255,138); DIM=(47,154,82); DARK=(15,58,30); AMB=(255,190,60); RED=(255,70,60)
def scene(W,H,seed=3):
    rnd=random.Random(seed)
    im=Image.new('RGB',(W,H)); d=ImageDraw.Draw(im)
    for y in range(H):   # 열상: 하늘 차갑게(어둡게) · 땅 조금 밝게
        t=y/H; v=int(18+30*t) if t<0.48 else int(40+22*(t-0.48))
        d.line([(0,y),(W,y)],fill=(v//3,v,v//2))
    for i in range(14):   # 건물 실루엣 (차가움)
        x=rnd.randint(-50,W); w=rnd.randint(60,160); h=rnd.randint(60,220)
        d.rectangle([x,int(H*0.48)-h,x+w,int(H*0.48)],fill=(10,34,18))
    # 뜨거운 대상: 대형 감염체(밝게) + 작은 감염체들
    cx,cy=int(W*0.56),int(H*0.47)
    d.ellipse([cx-70,cy-120,cx+70,cy+10],fill=(200,255,210)); d.ellipse([cx-40,cy-170,cx+35,cy-95],fill=(220,255,225))
    d.polygon([(cx-60,cy-60),(cx-140,cy-110),(cx-130,cy-90),(cx-55,cy-35)],fill=(180,240,190))
    d.polygon([(cx+60,cy-60),(cx+150,cy-20),(cx+140,cy-5),(cx+55,cy-35)],fill=(180,240,190))
    d.rectangle([cx-45,cy,cx-15,cy+70],fill=(170,230,180)); d.rectangle([cx+15,cy,cx+45,cy+70],fill=(170,230,180))
    for k in range(6):
        x=rnd.randint(int(W*0.15),int(W*0.9)); y=int(H*0.55)+rnd.randint(-10,40); s=rnd.randint(10,16)
        d.ellipse([x-s//2,y-s*2,x+s//2,y-s],fill=(150,220,160)); d.rectangle([x-s//3,y-s,x+s//3,y+s],fill=(130,200,140))
    im=im.filter(ImageFilter.GaussianBlur(1.6))
    px=im.load()
    for i in range(W*H//25):
        x=rnd.randrange(W); y=rnd.randrange(H); r,g,b=px[x,y]; n=rnd.randint(-14,14); px[x,y]=(max(0,r+n),max(0,g+n),max(0,b+n))
    return im, (cx,cy-60)
def clu(state, out, W=1280, H=720):
    base=Image.new('RGB',(W,H),(14,16,12)); d=ImageDraw.Draw(base,'RGBA')
    # CLU 몸체 테두리 (고무 눈가리개 안쪽 — 어두운 올리브)
    d.rounded_rectangle([40,20,W-40,H-20],60,fill=(26,30,22),outline=(8,8,6),width=6)
    sx0,sy0,sx1,sy1=300,120,980,560
    sc,tgt=scene(sx1-sx0,sy1-sy0)
    if state.get('zoom'):
        z=state['zoom']; w,h=sc.size; cx0,cy0=tgt; bw,bh=int(w/z),int(h/z)
        x0=max(0,min(w-bw,cx0-bw//2)); y0=max(0,min(h-bh,cy0-bh//2+40))
        sc=sc.crop((x0,y0,x0+bw,y0+bh)).resize((w,h),Image.BILINEAR); tgt=(int((cx0-x0)*z),int((cy0-y0)*z))
    m=Image.new('L',sc.size,0); ImageDraw.Draw(m).rounded_rectangle([0,0,sc.size[0]-1,sc.size[1]-1],46,fill=255)
    base.paste(sc,(sx0,sy0),m)
    d.rounded_rectangle([sx0-6,sy0-6,sx1+6,sy1+6],52,outline=(70,80,60),width=6)
    # 주사선
    for y in range(sy0,sy1,3): d.line([(sx0+8,y),(sx1-8,y)],fill=(0,0,0,40))
    # 단추 원 (켜짐 = 밝은 테두리 + 글씨)
    on=state['on']
    def btn(cx,cy,lab,lit,cross=False):
        col=G if lit else DIM; w=4 if lit else 2
        d.ellipse([cx-38,cy-38,cx+38,cy+38],outline=col,width=w,fill=(10,26,14,220) if lit else None)
        f=font(16 if len(lab)>4 else 19); bb=d.textbbox((0,0),lab,font=f)
        d.text((cx-(bb[2]-bb[0])/2,cy-(bb[3]-bb[1])/2-4),lab,font=f,fill=col if lit else (40,120,64))
        if cross: d.line([(cx-26,cy-26),(cx+26,cy+26)],fill=col,width=3)
    for i,l in enumerate(['DAY','WFOV','NFOV','SEEK']): btn(sx0+90+i*167,70,l,l in on)
    for i,(l,c) in enumerate([('NIGHT',True),('CLU',False),('CLU+',False)]): btn(220,200+i*140,l,l in on,c and l not in on)
    for i,l in enumerate(['TOP','DIR','FLTR']): btn(W-220,200+i*140,l,l in on)
    for i,l in enumerate(['BCU+','HANG','MSL','']): btn(sx0+90+i*167,H-70,l,l in on, i==3)
    # 화면 안 그림: 십자선 + 조준 틀
    cx,cy=(sx0+sx1)//2,(sy0+sy1)//2
    d.line([(cx,sy0+20),(cx,sy1-20)],fill=G+(150,),width=1); d.line([(sx0+20,cy),(sx1-20,cy)],fill=G+(150,),width=1)
    tx,ty=tgt[0]+sx0,tgt[1]+sy0
    ty=max(ty,sy0+state.get('box',60)+12)
    s=state.get('box',60); col=G if state.get('lock') else AMB
    for ax,ay in [(-1,-1),(1,-1),(-1,1),(1,1)]:
        x=tx+ax*s; y=ty+ay*s
        d.line([(x,y),(x-ax*s*0.4,y)],fill=col,width=4 if state.get('lock') else 2); d.line([(x,y),(x,y-ay*s*0.4)],fill=col,width=4 if state.get('lock') else 2)
    if state.get('lock'):
        ly=max(ty-s-40,sy0+44); d.rectangle([tx-44,ly,tx+44,ly+32],fill=(0,0,0,170)); d.text((tx-34,ly+2),'LOCK',font=font(24),fill=G)
    else:
        d.rectangle([tx-70,ty-s-36,tx+70,ty-s-8],fill=(0,0,0,150)); d.text((tx-64,ty-s-34),'잠그는 중',font=font(18),fill=AMB)
        for k in range(5): d.rectangle([tx+16+k*10,ty-s-28,tx+23+k*10,ty-s-14],fill=AMB if k<3 else None,outline=AMB)
    f=font(18)
    d.text((sx0+24,sy0+16),state['mode']+'  '+state['fov'],font=f,fill=G)
    d.text((sx1-150,sy0+16),f"{state['dist']} m",font=f,fill=G)
    d.text((sx0+24,sy1-34),'BCU',font=font(16,False),fill=DIM)
    for k in range(5): d.rectangle([sx0+64+k*12,sy1-30,sx0+72+k*12,sy1-16],fill=DIM if k<4 else None,outline=DIM)
    d.text((sx0+136,sy1-34),'냉각 OK',font=font(16,False),fill=DIM)
    d.text((sx1-170,sy1-34),'잠식 · CLU-K9',font=font(16,False),fill=DIM)
    base.save(out)
clu({'on':['DAY','WFOV','SEEK','TOP','MSL'],'mode':'TOP','fov':'WFOV ×4','dist':143,'box':95},'/tmp/jav/ui_seek.png')
clu({'on':['DAY','NFOV','TOP','MSL'],'mode':'TOP','fov':'NFOV ×9','dist':143,'box':105,'lock':True,'zoom':1.9},'/tmp/jav/ui_lock.png')
a=Image.open('/tmp/jav/ui_seek.png'); b=Image.open('/tmp/jav/ui_lock.png')
s=Image.new('RGB',(1280,1560),(232,228,216)); d=ImageDraw.Draw(s)
d.text((20,10),'재블린 조준 화면 미리보기 ① 잠그는 중 (호박색 틀이 좁혀 옴)',font=font(28),fill=(30,30,30)); s.paste(a,(0,50))
d.text((20,780),'② 잠김 LOCK (녹색 굵은 틀 · NFOV 9배 · TOP)',font=font(28),fill=(30,30,30)); s.paste(b,(0,820))
s.save('/mnt/user-data/outputs/재블린_조준화면_미리보기.png'); print('ok')

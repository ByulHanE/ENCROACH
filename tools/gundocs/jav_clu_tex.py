"""재블린 조준 장치(CLU) 화면 게임용 그림: 틀(1280×720, 가운데 창은 투명) + 켜진 단추 고리(80×80)."""
import glob
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import random
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FB=[f for f in FP if 'Bold' in f][0]
def font(s): return ImageFont.truetype(FB,s)
OUT='/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/'
W,H=1280,720; SX0,SY0,SX1,SY1=300,120,980,560
DIM=(47,154,82); DIMT=(40,120,64)
BTN={'top':[(390,70,'DAY'),(557,70,'WFOV'),(724,70,'NFOV'),(891,70,'SEEK')],
     'left':[(220,200,'NIGHT'),(220,340,'CLU'),(220,480,'CLU+')],
     'right':[(1060,200,'TOP'),(1060,340,'DIR'),(1060,480,'FLTR')],
     'bottom':[(390,650,'BCU'),(557,650,'HANG'),(724,650,'MSL'),(891,650,'')]}
im=Image.new('RGBA',(W,H),(0,0,0,0)); d=ImageDraw.Draw(im)
d.rectangle([0,0,W,H],fill=(6,7,5,255))
d.rounded_rectangle([40,20,W-40,H-20],60,fill=(26,30,22,255),outline=(10,11,8,255),width=6)
rnd=random.Random(4)
for i in range(9000):   # 무광 몸체 결
    x=rnd.randrange(40,W-40); y=rnd.randrange(20,H-20); v=rnd.randint(-6,6)
    r,g,b,a=im.getpixel((x,y)); im.putpixel((x,y),(max(0,r+v),max(0,g+v),max(0,b+v),a))
d.rounded_rectangle([SX0-14,SY0-14,SX1+14,SY1+14],58,fill=(14,16,12,255))
d.rounded_rectangle([SX0-6,SY0-6,SX1+6,SY1+6],52,fill=(70,80,60,255))
# 창: 투명
m=Image.new('L',(W,H),0); ImageDraw.Draw(m).rounded_rectangle([SX0,SY0,SX1,SY1],46,fill=255)
a=im.split()[3]; a=Image.composite(Image.new('L',(W,H),0),a,m); im.putalpha(a)
d=ImageDraw.Draw(im)
for grp in BTN.values():
    for (cx,cy,lab) in grp:
        d.ellipse([cx-38,cy-38,cx+38,cy+38],outline=DIM+(255,),width=2)
        if lab:
            f=font(16 if len(lab)>4 else 19); bb=d.textbbox((0,0),lab,font=f)
            d.text((cx-(bb[2]-bb[0])/2,cy-(bb[3]-bb[1])/2-4),lab,font=f,fill=DIMT+(255,))
        else:
            d.line([(cx-26,cy-26),(cx+26,cy+26)],fill=DIM+(255,),width=3)
# 나사 · 지어낸 표시
for (x,y) in ((70,50),(W-70,50),(70,H-50),(W-70,H-50)): d.ellipse([x-7,y-7,x+7,y+7],fill=(46,50,40,255),outline=(10,10,8,255))
d.text((70,H-120),'CLU-K9',font=font(16),fill=(52,60,44,255))
im.save(OUT+'javelin_clu.png')
b=Image.new('RGBA',(80,80),(0,0,0,0)); bd=ImageDraw.Draw(b)
bd.ellipse([2,2,78,78],fill=(10,26,14,220),outline=(92,255,138,255),width=4)
b.save(OUT+'javelin_btn.png'); print('ok')

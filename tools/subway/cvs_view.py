import re
from PIL import Image, ImageDraw, ImageFont
pal={}
for l in open('/tmp/sprobe/pal.txt'):
    i,n,c=l.rstrip('\n').split('\t'); pal[int(i)]=(n,int(c))
D={}; Y0=36
for l in open('/tmp/sprobe/dump.txt').read().split('\n')[1:]:
    if not l: continue
    p=list(map(int,l.split()))
    for k,b in enumerate(p[2:]): D[(p[0],p[1],Y0+k)]=b
F="/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
f=ImageFont.truetype(F,15,index=1); fb=ImageFont.truetype(F,22,index=1)
LAB={'drink_cooler':('음료 냉장',(70,150,230)),'open_case':('노출 냉장',(110,200,240)),'gondola_shelf':('곤돌라',(230,170,60)),'gondola_end':('곤돌라 끝',(200,130,40)),
 'pos_counter':('POS',(220,60,60)),'store_counter':('카운터',(200,90,90)),'cigarette_cabinet':('담배장',(150,60,60)),'store_shelf':('밖 진열대',(250,220,90)),
 'pallet_rack':('팔레트 선반',(130,110,80)),'cardboard_boxes':('상자',(170,130,80)),'hand_truck':('손수레',(120,120,120)),'basket_stack':('바구니',(40,70,170)),
 'glass_pane':('유리',(170,220,230)),'subway_tile_white':('벽',(225,225,220)),'store_sign':('간판',(60,160,60)),'lime_concrete':('간판 띠',(94,169,24))}
def key(b):
    n=pal[b][0]; n=re.sub(r'\[.*','',n).split(':')[-1]
    for k in LAB:
        if n.startswith(k): return k
    if n.startswith('store_counter'): return 'store_counter'
    return None
S=26
al0,al1,ac0,ac1=-31,-13,-11,-2
W=(al1-al0+1)*S; H=(ac1-ac0+1)*S
img=Image.new('RGB',(W+260, H+ (60-54)*S + 140),(28,30,34)); d=ImageDraw.Draw(img)
d.text((10,6),"평면 (B1 걸음 높이)",font=fb,fill=(235,235,235))
oy=40
used=set()
for al in range(al0,al1+1):
    for ac in range(ac0,ac1+1):
        X=(al-al0)*S; Y=oy+(ac-ac0)*S
        b=D[(al,ac,56)]; k=key(b)
        if pal[b][0]=='minecraft:air':
            fl=pal[D[(al,ac,55)]]; c=fl[1]; col=((c>>16)&255,(c>>8)&255,c&255); col=tuple(int(v*0.55) for v in col)
        elif k: col=LAB[k][1]; used.add(k)
        else: c=pal[b][1]; col=((c>>16)&255,(c>>8)&255,c&255)
        d.rectangle([X,Y,X+S-1,Y+S-1],fill=col,outline=(20,20,20))
d.text((W//2-40,oy+H+2),"← 역 끝        통로 쪽 ↓",font=f,fill=(200,200,200))
# 정면도: ac=-5 (m4) 를 통로 쪽에서
oy2=oy+H+40
d.text((10,oy2-4),"정면 (통로에서 본 가게 앞)",font=fb,fill=(235,235,235)); oy2+=30
for al in range(al0,al1+1):
    for y in range(55,61):
        b=D[(al,-5,y)]; k=key(b); n=pal[b][0]
        X=(al-al0)*S; Y=oy2+(60-y)*S
        if n=='minecraft:air':
            b2=D[(al,-6,y)]; c=pal[b2][1]; col=tuple(int(v*0.5) for v in ((c>>16)&255,(c>>8)&255,c&255)) if pal[b2][0]!='minecraft:air' else (10,10,10)
        elif k: col=LAB[k][1]; used.add(k)
        else: c=pal[b][1]; col=((c>>16)&255,(c>>8)&255,c&255)
        d.rectangle([X,Y,X+S-1,Y+S-1],fill=col,outline=(20,20,20))
    b=D[(al,-4,56)]
    if key(b)=='store_shelf':
        X=(al-al0)*S; d.rectangle([X+3,oy2+4*S+3,X+S-4,oy2+6*S-4],outline=(250,220,90),width=3)
y=50
for k in LAB:
    if k in used:
        d.rectangle([W+20,y,W+40,y+18],fill=LAB[k][1]); d.text((W+48,y-2),LAB[k][0],font=f,fill=(230,230,230)); y+=26
img.save('/mnt/user-data/outputs/subway_cvs_plan.png'); print(img.size)

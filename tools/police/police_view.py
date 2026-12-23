import re, sys
from PIL import Image, ImageDraw, ImageFont
pal={}
for l in open('/tmp/sprobe/pal.txt'):
    i,n,c=l.rstrip('\n').split('\t'); pal[int(i)]=(n,int(c))
lines=open(sys.argv[1]).read().split('\n'); hdr=lines[0].split(); floors=int(hdr[-1])
D={}
for l in lines[1:]:
    if not l or l.startswith('unit'): continue
    p=list(map(int,l.split())); D[(p[0],p[1])]=p[2:]
xs=sorted({k[0] for k in D}); zs=sorted({k[1] for k in D})
F="/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; f=ImageFont.truetype(F,13,index=1); fb=ImageFont.truetype(F,18,index=1)
LAB={'police_flag':('경찰 깃발',(30,60,160)),'city_flag':('시 깃발',(60,150,90)),'custody_desk':('감시 데스크',(20,40,110)),'cell_bunk':('침상',(70,110,200)),'cell_toilet':('변기',(180,190,200)),
'visit_booth':('면회 창구',(150,220,240)),'evidence_locker':('보관함',(150,156,160)),'morgue_drawers':('시신 냉장칸',(200,205,210)),'autopsy_table':('부검대',(200,60,60)),
'press_podium':('연단',(120,70,40)),'camera_tripod':('카메라',(20,20,20)),'chief_desk':('서장 책상',(92,56,34)),'calligraphy_frame':('족자',(240,236,224)),
'conference_desk':('회의 책상',(150,100,60)),'press_desk':('기자석',(235,235,235)),'observation_desk':('관찰 책상',(120,130,140)),'stun_rack':('충격기 충전대',(226,196,40)),
'gear_table':('압수 장비',(170,175,180)),'case_board':('상황판',(168,124,78)),'dept_sign':('부서 표지판',(30,70,150)),'cubicle_desk':('칸막이 책상',(196,186,168)),
'whiteboard':('화이트보드',(250,250,250)),'office_chair':('의자',(52,56,66)),'filing_cabinet':('서류장',(120,124,130)),'metal_shelf':('금속 선반',(86,90,96)),
'book_shelf':('책장',(110,80,48)),'emblem_police':('경찰 문장',(214,172,60)),'tinted_glass':('매직미러',(43,38,48)),'iron_bars':('쇠창살',(110,110,110)),
'glass_pane':('유리',(185,219,226)),'iv_stand':('링거대',(200,200,220)),'sofa':('소파',(120,40,40)),'tool_chest':('공구함',(168,34,30)),'quartz':('카운터',(236,230,223))}
def key(b):
    n=re.sub(r'\[.*','',pal[b][0]).split(':')[-1]
    for k in LAB:
        if n.startswith(k): return k
    return None
S=12; W=len(xs)*S; H=len(zs)*S
cols=3; rows=(floors+cols-1)//cols
img=Image.new('RGB',(cols*(W+20)+250, rows*(H+40)+20),(28,30,34)); d=ImageDraw.Draw(img)
used=set()
for fl in range(floors):
    ox=(fl%cols)*(W+20)+10; oy=(fl//cols)*(H+40)+34
    d.text((ox,oy-26),f"{fl+1}층",font=fb,fill=(235,235,235))
    for i,x in enumerate(xs):
        for j,z in enumerate(zs):
            c=D[(x,z)]; y1=fl*4+1; y2=fl*4+2
            b=c[y1]; k=key(b); b2=c[y2]; k2=key(b2)
            n=pal[b][0]
            if k: col=LAB[k][1]; used.add(k)
            elif k2: col=LAB[k2][1]; used.add(k2)
            elif n=='minecraft:air':
                fb_=c[fl*4]; cc=pal[fb_][1]; col=tuple(int(v*0.45) for v in ((cc>>16)&255,(cc>>8)&255,cc&255))
            else: cc=pal[b][1]; col=((cc>>16)&255,(cc>>8)&255,cc&255)
            d.rectangle([ox+i*S,oy+j*S,ox+i*S+S-1,oy+j*S+S-1],fill=col)
y=40
for k in LAB:
    if k in used: d.rectangle([cols*(W+20)+10,y,cols*(W+20)+26,y+14],fill=LAB[k][1]); d.text((cols*(W+20)+32,y-2),LAB[k][0],font=f,fill=(230,230,230)); y+=20
img.save(sys.argv[2]); print(img.size)

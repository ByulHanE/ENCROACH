import sys; sys.path.insert(0,'/home/claude/encroach/tools/gunmodel')
from render import *
from PIL import Image, ImageDraw, ImageFont
import glob, json
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FPB=[f for f in FP if 'Bold' in f] or FP
F=ImageFont.truetype(FP[0],20); FB=ImageFont.truetype(FPB[0],28); FT=ImageFont.truetype(FPB[0],36)
G='/tmp/jv/jav_geo.json'; T=sys.argv[1] if len(sys.argv)>1 else '/tmp/jv/jav_base.png'; OUT=sys.argv[2] if len(sys.argv)>2 else '/tmp/jv/sheet.png'
hide=('lefthand','righthand','additional_magazine','camera','view','positioning')
concept=Image.open('/mnt/user-data/outputs/재블린_3면도.png').convert('RGB')
W,H=1900,2560; BG=(232,228,216)
img=Image.new('RGB',(W,H),BG); d=ImageDraw.Draw(img)
d.text((40,20),'③ 모델링 확인 — 재블린: 3면도(위) ↔ 실제 모델 렌더(아래)',font=FT,fill=(25,25,25))
d.text((40,70),'TaCZ 1인칭 모델 · 색은 임시 단색 (④ 텍스처에서 유리섬유 결 · 고무 · 렌즈 반사 · 표시 글씨)',font=F,fill=(70,70,70))
sc=7.0/0.47
y=110
for t,(y0,y1),V in (('① 오른쪽 면',(200,540),V_right()),('② 왼쪽 면 (좌우 뒤집음)',(750,1090),V_left())):
    d.text((40,y),t,font=FB,fill=(30,30,30)); y+=40
    c=concept.crop((90,y0,1000,y1)); img.paste(c,(40,y)); d.text((960,y+10),'3면도',font=F,fill=(90,90,90)); y+=c.height+6
    r,_,_=render(G,T,V,W=910,H=c.height,scale=sc,hide=hide,bg=BG+(255,)); img.paste(r,(40,y)); d.text((960,y+10),'모델',font=F,fill=(90,90,90)); y+=c.height+24
d.text((40,y),'③ 위에서',font=FB,fill=(30,30,30)); y+=40
c=concept.crop((90,1205,1000,1615)); img.paste(c,(40,y)); y+=c.height+6
r,_,_=render(G,T,V_top(),W=910,H=c.height,scale=sc,hide=hide,bg=BG+(255,)); img.paste(r,(40,y)); y+=c.height+20
d.text((1000,150),'④ 앞에서',font=FB,fill=(30,30,30))
c=concept.crop((277,1754,627,2004)); img.paste(c,(1000,190)); d.text((1360,200),'3면도',font=F,fill=(90,90,90))
r,_,_=render(G,T,V_front(),W=350,H=250,scale=5.6/0.47,hide=hide,bg=BG+(255,)); img.paste(r,(1000,460)); d.text((1360,470),'모델',font=F,fill=(90,90,90))
d.text((1000,750),'입체 보기',font=FB,fill=(30,30,30))
for i,(yaw,pit) in enumerate([(-35,18),(140,15),(200,25)]):
    r,_,_=render(G,T,V_persp(yaw,pit),W=860,H=430,hide=hide,bg=BG+(255,)); img.paste(r,(1000,790+i*440))
g=json.load(open(G))['minecraft:geometry'][0]
nb=len(g['bones']); nc=sum(len(b.get('cubes',[])) for b in g['bones'])
d.text((40,y+10),f"큐브 {nc}개 · 뼈 {nb}개 · 텍스처 {g['description']['texture_width']}² (UV 자동 배치) · 움직이는 부품: 발사관(통째) · 앞뒤 덮개 · 미사일 머리 · 손잡이 2 · 방아쇠 · 렌즈 덮개 · 늘어진 끈",font=F,fill=(40,40,40))
img=img.crop((0,0,W,y+60)); img.save(OUT); print(img.size)

import sys,glob,json;sys.path.insert(0,'/home/claude/encroach/tools/gunmodel')
from render import render_cam
from PIL import Image,ImageDraw,ImageFont
FB=[f for f in glob.glob('/usr/share/fonts/**/*CJK*Bold*',recursive=True)][0];F=ImageFont.truetype(FB,24);FT=ImageFont.truetype(FB,34)
A='/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
G=f'{A}/geo_models/gun/k2c1_geo.json';T=f'{A}/textures/gun/uv/k2c1.png'
g=json.load(open(G))['minecraft:geometry'][0];P={b['name']:b['pivot'] for b in g['bones']}
H=('lefthand','righthand','additional_magazine','camera','view','positioning','mag_extended_1','mag_extended_2','mag_extended_3','sight_folded')
sky=(118,140,160,255)
a=render_cam(G,T,P['iron_view'],fov=40,W=900,H=600,hide=H,bg=sky).crop((150,60,750,560)).resize((480,400))
b=render_cam(G,T,P['iron_view'],fov=14,W=600,H=600,hide=H+('sight',),bg=sky).crop((50,100,550,500)).resize((480,384))
c=render_cam(G,T,P['iron_view'],fov=40,W=900,H=600,hide=H,bg=sky)
ref=Image.open('/mnt/user-data/uploads/1a25ebdb-image.png').convert('RGB'); ref=ref.resize((ref.width*3,ref.height*3),Image.NEAREST)
im=Image.new('RGB',(1560,1640),(232,228,216));d=ImageDraw.Draw(im)
d.text((30,18),'K2C1 조준기 — 보내 준 그림과 비교 (뒤에서 본 모습)',font=FT,fill=(25,25,25))
d.text((30,70),'보내 준 그림',font=F,fill=(30,30,30)); im.paste(ref,(30,106))
y=106+ref.height+30
d.text((30,y),'① 가늠자: 아래 네모 + 위 반원, 큰 둥근 구멍',font=F,fill=(30,30,30)); im.paste(a.convert('RGB'),(30,y+36))
d.text((540,y),'② 가늠쇠울: 고리 + 위 돌기(야광 점) + 가는 가늠쇠',font=F,fill=(30,30,30)); im.paste(b.convert('RGB'),(540,y+36))
y2=y+36+410
d.text((30,y2),'③ 실제 조준 화면 (iron_view): 가늠자 구멍 속 고리 가운데에 가늠쇠 끝',font=F,fill=(30,30,30)); im.paste(c.convert('RGB'),(30,y2+36))
im=im.crop((0,0,1560,y2+36+610)); im.save('/mnt/user-data/outputs/K2C1_조준기_비교.png')

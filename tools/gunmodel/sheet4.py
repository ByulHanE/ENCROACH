import sys; sys.path.insert(0,'/home/claude/encroach/tools/gunmodel')
from render import *
from PIL import Image, ImageDraw, ImageFont
import glob
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FPB=[f for f in FP if 'Bold' in f] or FP
F=ImageFont.truetype(FP[0],20); FB=ImageFont.truetype(FPB[0],28); FT=ImageFont.truetype(FPB[0],36)
D='/tmp/pk9'; G=f'{D}/pk9_geo.json'; T=f'{D}/pk9_geo_tex.png'
hide=('lefthand','righthand','additional_magazine','camera','view','positioning')
BG=(232,228,216)
W,H=1900,2410
img=Image.new('RGB',(W,H),BG); d=ImageDraw.Draw(img)
d.text((40,20),'④ 텍스처 확인 — 철관 카빈 PK-9',font=FT,fill=(25,25,25))
d.text((40,70),'512×512 직접 칠함 · 녹 · 용접 띠와 열 변색 · 방열 덮개 구멍 80개 · 경고 테이프 줄무늬 · 각목 나뭇결과 옹이 · 절연 테이프 · 탄창 칠 벗겨짐 · 손으로 긁은 "09"',font=F,fill=(70,70,70))
y=110
for t,V in (('오른쪽 면',V_right()),('왼쪽 면',V_left())):
    r,_,_=render(G,T,V,W=1820,H=400,hide=hide,bg=BG+(255,)); img.paste(r,(40,y+20)); d.text((40,y),t,font=FB,fill=(30,30,30)); y+=430
r1,_,_=render(G,T,V_persp(-30,16),W=930,H=520,hide=hide,bg=BG+(255,)); img.paste(r1,(20,y))
r2,_,_=render(G,T,V_persp(150,14),W=930,H=520,hide=hide,bg=BG+(255,)); img.paste(r2,(950,y)); y+=530
# 가까이
d.text((40,y),'가까이 보기',font=FB,fill=(30,30,30)); y+=40
big,sc,ce=render(G,T,V_persp(150,14),W=3600,H=1800,hide=hide,bg=BG+(255,))
img.paste(big.crop((900,420,1980,1120)).resize((620,402),Image.LANCZOS),(40,y))
big2,_,_=render(G,T,V_persp(-30,16),W=3600,H=1800,hide=hide,bg=BG+(255,))
img.paste(big2.crop((2200,520,3500,1200)).resize((620,325),Image.LANCZOS),(670,y))
img.paste(big2.crop((150,300,1250,1100)).resize((560,407),Image.LANCZOS),(1300,y))
y+=420
# 텍스처 · LOD · 아이콘
d.text((40,y),'텍스처 파일 · 먼 거리(LOD) · 아이콘',font=FB,fill=(30,30,30)); y+=40
tx=Image.open(T).resize((360,360),Image.NEAREST); bgt=Image.new('RGB',(360,360),(70,70,80)); bgt.paste(tx,(0,0),tx); img.paste(bgt,(40,y))
d.text((40,y+366),'본 텍스처 512×512',font=F,fill=(60,60,60))
lod,_,_=render(f'{D}/pk9_lod.json',f'{D}/pk9_lod_tex.png',V_persp(-30,16),W=700,H=360,hide=hide,bg=(70,70,80,255)); img.paste(lod,(430,y))
import json
nl=sum(len(b.get('cubes',[])) for b in json.load(open(f'{D}/pk9_lod.json'))['minecraft:geometry'][0]['bones'])
d.text((430,y+366),f'LOD 모델 큐브 {nl}개 · 128×128 (멀리 · 3인칭)',font=F,fill=(60,60,60))
pan=Image.new('RGB',(560,360),(70,70,80)); s=Image.open(f'{D}/pk9_slot.png').resize((192,192),Image.NEAREST); pan.paste(s,(20,20),s)
s1=Image.open(f'{D}/pk9_slot.png'); pan.paste(s1,(240,20),s1)
h=Image.open(f'{D}/pk9_hud.png'); pan.paste(h,(100,225),h)
img.paste(pan,(1160,y)); d.text((1160,y+366),'인벤토리 아이콘 64×64 (3배 확대 · 실제 크기) · HUD 그림',font=F,fill=(60,60,60))
img.save('/mnt/user-data/outputs/철관카빈_텍스처_확인.png'); print('ok')

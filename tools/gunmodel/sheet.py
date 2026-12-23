import sys; sys.path.insert(0,'/home/claude/encroach/tools/gunmodel')
from render import *
from PIL import Image, ImageDraw, ImageFont
import glob
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FPB=[f for f in FP if 'Bold' in f] or FP
F=ImageFont.truetype(FP[0],20); FB=ImageFont.truetype(FPB[0],28); FT=ImageFont.truetype(FPB[0],36)
G='/tmp/pk9/pk9_geo.json'; T=sys.argv[1] if len(sys.argv)>1 else '/tmp/pk9/pk9_base.png'
OUT=sys.argv[2] if len(sys.argv)>2 else '/tmp/pk9/sheet.png'
hide=('lefthand','righthand','additional_magazine','camera','view','positioning')
concept=Image.open('/mnt/user-data/outputs/철관카빈_3면도.png').convert('RGB')
W=1900; H=2470
img=Image.new('RGB',(W,H),(232,228,216)); d=ImageDraw.Draw(img)
d.text((40,20),'③ 모델링 확인 — 3면도(위) ↔ 실제 모델 렌더(아래)',font=FT,fill=(25,25,25))
d.text((40,70),'TaCZ 1인칭 모델 · 큐브 수와 뼈 수는 아래 표 · 색은 임시 단색 (④ 텍스처 단계에서 녹 · 용접 · 테이프 줄무늬 · 구멍 · 나뭇결을 그림)',font=F,fill=(70,70,70))
# 3면도 오른쪽 면 잘라 붙이기 (3면도: 0..75cm → x 120..945, ①은 y 200..520 근처)
K=11.0
def crop(y0,y1): return concept.crop((90,y0,980,y1))
sc_target=None
rows=[('① 오른쪽 면',crop(225,440),V_right(),False),('② 왼쪽 면 (좌우 뒤집음)',crop(615,810),V_left(),True)]
y=120
# 공통 배율: 3면도 1cm = 11px → 모델 1cm = 0.47 단위 → 11/0.47 px/단위
scale=K/0.47
for title,cimg,V,_ in rows:
    d.text((40,y),title,font=FB,fill=(30,30,30)); y+=44
    img.paste(cimg,(40,y)); d.text((950,y+10),'3면도',font=F,fill=(90,90,90))
    y+=cimg.height+6
    r,_,_=render(G,T,V,W=890,H=cimg.height+10,scale=scale,hide=hide)
    img.paste(r,(40,y),r); d.text((950,y+10),'모델',font=F,fill=(90,90,90)); y+=cimg.height+30
# 위 · 정면
d.text((40,y),'③ 위에서',font=FB,fill=(30,30,30)); 
ct=concept.crop((90,1000,980,1300)); img.paste(ct,(40,y+44))
r,_,_=render(G,T,V_top(),W=890,H=300,scale=scale,hide=hide); 
yy=y+44+300+6; img.paste(r,(40,yy),r)
d.text((1060,y),'④ 총구 쪽',font=FB,fill=(30,30,30))
cf=concept.crop((1180,1060,1600,1300)); img.paste(cf,(1060,y+44))
r,_,_=render(G,T,V_front(),W=420,H=300,scale=12.5/0.47,hide=hide); img.paste(r,(1060,y+44+246),r)
# 입체
y2=yy+320
d.text((40,y2),'입체 보기',font=FB,fill=(30,30,30))
for i,(yaw,pit) in enumerate([(-35,18),(40,15)]):
    r,_,_=render(G,T,V_persp(yaw,pit),W=900,H=430,hide=hide)
    img.paste(r,(40+i*930,y2+40),r)
# 표
import json
g=json.load(open(G))['minecraft:geometry'][0]
nb=len(g['bones']); nc=sum(len(b.get('cubes',[])) for b in g['bones'])
yt=y2+40+440
rows=[('큐브 수',f'{nc}개 (목표 350~500)'),('뼈 수',f'{nb}개'),('텍스처',f"{g['description']['texture_width']}×{g['description']['texture_height']} (UV 자동 배치 완료, 그림은 ④)"),
('움직이는 부품','탄창 · 보조 탄창 · 장전손잡이 · 노리쇠 · 약실 탄 · 방아쇠 · 개머리(접힘) · 손잡이'),
('TaCZ 지점','조준 시점 · 기본 시점 · 카메라 · 총구 · 총구 불꽃 · 탄피 · 3인칭 손 · 액자 · 땅'),('소음기','총구 너트는 소음기를 달면 숨김 (muzzle_default)')]
for i,(a,b) in enumerate(rows):
    d.text((40,yt+i*32),a,font=FB if False else F,fill=(30,30,30)); d.text((230,yt+i*32),b,font=F,fill=(60,60,60))
img.save(OUT); print(img.size)

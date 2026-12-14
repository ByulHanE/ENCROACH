import sys,glob; sys.path.insert(0,'/home/claude/encroach/tools/gunmodel')
from render import *
from PIL import Image, ImageDraw, ImageFont
FP=glob.glob('/usr/share/fonts/**/*CJK*',recursive=True); FB=[f for f in FP if 'Bold' in f][0]
F=ImageFont.truetype(FB,22); FT=ImageFont.truetype(FB,34); FS=ImageFont.truetype(FP[0],19)
BG=(232,228,216,255)
S=('/tmp/sbw_jar/x/assets/superbwarfare/geo/javelin.geo.json','/tmp/sbw_jar/x/assets/superbwarfare/textures/item/javelin.png')
O=('/tmp/jv/jav_geo.json','/tmp/jv/jav_geo_tex.png')
hideO=('lefthand','righthand','additional_magazine','camera','view','positioning')
views=[('오른쪽 면',V_right()),('왼쪽 면',V_left()),('위',V_top()),('입체 (앞 · 오른쪽)',V_persp(-35,18)),('입체 (뒤 · 왼쪽)',V_persp(150,15)),('앞',V_front())]
W=1900; img=Image.new('RGB',(W,2700),BG[:3]); d=ImageDraw.Draw(img)
d.text((30,20),'② 분석 — Superb Warfare 재블린(왼쪽) ↔ 잠식 재블린 현재(오른쪽)',font=FT,fill=(25,25,25))
d.text((30,70),'참고용 렌더 (SBW 0.8.9.2, GPL-3.0 — 파일은 가져오지 않고 구조 · 비율 · 작동만 배움)',font=FS,fill=(80,80,80))
y=110
for nm,v in views:
    d.text((30,y),nm,font=F,fill=(30,30,30)); y+=34
    a,_,_=render(*S,v,W=920,H=360,bg=BG); b,_,_=render(*O,v,W=920,H=360,bg=BG,hide=hideO)
    img.paste(a,(20,y)); img.paste(b,(960,y)); y+=370
img=img.crop((0,0,W,y+10)); img.save('/tmp/sbw_an/cmp.png'); print(img.size)

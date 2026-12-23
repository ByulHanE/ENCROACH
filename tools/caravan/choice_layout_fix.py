# 선택지 목록 위치 수정 전/후 (DialogueScreen 과 같은 수식) — 12/10 · 77
from PIL import Image, ImageDraw, ImageFont
W,H,S=480,270,3
FONT=ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc",8*S)
CH=["물건 좀 보자.","혹시 내가 도울 일 있어?","요즘 길은 어때?","넌 누구야?","가진 거 전부 내려놔.","몸조심해. 간다."]
bg=Image.open("tools/caravan/out/dialog_scene_merchant.png").convert("RGB").resize((W*S,H*S))
def clamp(v,a,b): return max(a,min(b,v))
def draw(fixed):
    im=bg.copy(); d=ImageDraw.Draw(im); R=lambda x0,y0,x1,y1,c: d.rectangle([x0*S,y0*S,x1*S-1,y1*S-1],fill=c)
    bar=int(H*0.075); R(0,0,W,bar,(0,0,0)); R(0,H-bar,W,H,(0,0,0))
    x0,x1=int(W*0.06),int(W*0.62); y1=H-bar-10; y0=y1-74
    R(x0,y0,x1,y1,(28,22,16)); d.text(((x0+12)*S,(y0+14)*S),"상인: 길? 길이라 부를 만한 건 없어…",font=FONT,fill=(235,225,200))
    cx,cw=int(W*0.64),int(W*0.30); n=len(CH); gap=3
    if fixed:
        rh=clamp((H-bar-10-(bar+24)+gap)//n-gap,11,15); top=H-bar-10-(n*(rh+gap)-gap)
    else: rh=15; top=H-bar-10-74
    for i,c in enumerate(CH):
        y=top+i*(rh+gap); red=i==4
        R(cx,y,cx+cw,y+rh,(106,42,34) if red else ((139,107,69) if i%2==0 else (132,100,63)))
        ty=y+(rh-8)//2 if fixed else y+4
        d.text(((cx+4)*S,(ty-1)*S),f"{i+1}. {c}",font=FONT,fill=(240,208,192) if red else (30,22,16))
    lab="수정 후" if fixed else "수정 전 (아래로 넘침)"
    d.rectangle([0,0,len(lab)*26+20,40],fill=(200,60,40) if not fixed else (60,140,70)); d.text((10,4),lab,font=FONT,fill=(255,255,255))
    return im
a,b=draw(False),draw(True)
out=Image.new("RGB",(W*S*2+20,H*S),(255,255,255)); out.paste(a,(0,0)); out.paste(b,(W*S+20,0))
out.save("tools/caravan/out/choice_layout_fix.png"); print("ok")

"""견인차 소품 3면도 (오른쪽 · 앞 · 위 · 입체 2)."""
import sys; sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_persp, V_front, V_top
from PIL import Image, ImageDraw, ImageFont
D = sys.argv[1] if len(sys.argv) > 1 else '/tmp/rw'
G = f'{D}/tow_truck_geo.json'; T = f'{D}/tow_truck_tex.png'; BG = (234, 230, 220)
F = '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'; FR = '/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc'
def R(V, w, h, sc): im, _, _ = render(G, T, V, W=w, H=h, scale=sc, bg=(0, 0, 0, 0), outline=False); return im.crop(im.getbbox())
img = Image.new('RGB', (2000, 2400), BG); d = ImageDraw.Draw(img)
for x in range(0, 2000, 30): d.line([(x, 0), (x, 2400)], fill=(226, 222, 211))
for y in range(0, 2400, 30): d.line([(0, y), (2000, y)], fill=(226, 222, 211))
d.text((40, 24), '녹슨 바퀴 검문소 소품 — 견인차 (콘셉트)', font=ImageFont.truetype(F, 38), fill=(28, 28, 28))
d.text((40, 76), '붐대 + 갈고리 작은 견인 트럭 · 바랜 주황 칠과 녹 · 문짝에 손으로 뿌린 바퀴 표시(지어낸 모양) · 운전석 뒤 배기관에서 공회전 연기 · 약 5 × 2.4 × 2.9 칸 · 큐브 255', font=ImageFont.truetype(FR, 20), fill=(70, 66, 60))
FH = ImageFont.truetype(F, 26)
r = R(V_right(), 1200, 700, 10); d.text((40, 120), '① 오른쪽', font=FH, fill=(30, 30, 30)); img.paste(r, (40, 160), r)
f = R(V_front(), 700, 700, 10); d.text((1100, 120), '② 앞', font=FH, fill=(30, 30, 30)); img.paste(f, (1100, 160), f)
t = R(V_top(), 1200, 600, 10); d.text((40, 160 + r.height + 30), '③ 위', font=FH, fill=(30, 30, 30)); img.paste(t, (40, 200 + r.height + 30), t)
p1 = R(V_persp(-40, 20), 900, 700, 8); p2 = R(V_persp(140, 20), 900, 700, 8)
y0 = 200 + r.height + 30 + t.height + 30
d.text((40, y0), '④ 입체 (앞 · 뒤)', font=FH, fill=(30, 30, 30)); img.paste(p1, (40, y0 + 40), p1); img.paste(p2, (60 + p1.width, y0 + 40), p2)
H = y0 + 40 + max(p1.height, p2.height) + 70
FL = ImageFont.truetype(FR, 20)
d.text((40, H - 50), '하는 일: 바리케이드 뒤에 세워 두고 엔진 공회전 소리(24칸) · 연기 → 멀리서 위치 단서. 움직이지 않음 (갱단 소품). 붐대 · 갈고리는 장식.', font=FL, fill=(60, 56, 50))
img = img.crop((0, 0, 2000, H)); img.save(f'{D}/tow_truck_3view.png'); print(img.size)

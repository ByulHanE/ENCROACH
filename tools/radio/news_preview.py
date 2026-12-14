"""라디오 소식 채팅 미리보기 (12/10 · 75) — 실제 lang 글로 마인크래프트 채팅처럼 그림"""
import json, sys
from PIL import Image, ImageDraw, ImageFont
L = json.load(open('/home/claude/encroach/src/main/resources/assets/encroach/lang/ko_kr.json', encoding='utf-8'))
def font(sz):
    for f in ('/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf', '/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc'):
        try: return ImageFont.truetype(f, sz)
        except Exception: pass
COL = {'GRAY': (170, 170, 170), 'AQUA': (85, 255, 255), 'GOLD': (255, 170, 0), 'YELLOW': (255, 255, 85), 'RED': (255, 85, 85), 'GREEN': (85, 255, 85), 'DA': (0, 170, 170)}
rows = [("news.encroach.dusk", (), 'GOLD'), ("news.encroach.story.1", (), 'GRAY'), ("news.encroach.rain_soon", (7,), 'AQUA'),
        ("news.encroach.danger_high", (4,), 'RED'), ("news.encroach.story.17", (), 'GRAY'), ("news.encroach.dawn", (12,), 'YELLOW'),
        ("news.encroach.water", (), 'AQUA'), ("news.encroach.story.12", (), 'GRAY')]
f = font(22); W = 1500
im = Image.new('RGB', (W, 120 + len(rows) * 40), (88, 120, 70)); d = ImageDraw.Draw(im, 'RGBA')
d.text((20, 14), '라디오 소식 — 채팅에 이렇게 와요 (켜진 라디오 12칸 안, 2~4분마다 하나)', font=font(26), fill=(255, 255, 255))
y = 70
for k, a, c in rows:
    txt = L[k] % a if a else L[k]
    d.rectangle([14, y - 4, W - 14, y + 32], fill=(0, 0, 0, 120))
    x = 22
    for part, col in (("📻 ", (255, 255, 255)), (L["news.encroach.prefix"] + " ", COL['DA']), (txt, COL[c])):
        part = part.replace("📻", "♪")
        d.text((x + 2, y + 2), part, font=f, fill=(40, 40, 40)); d.text((x, y), part, font=f, fill=col); x += d.textlength(part, font=f)
    y += 40
im.save(sys.argv[1]); print(sys.argv[1])

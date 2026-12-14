"""12종 1인칭 확인 시트: 무기마다 대기 · 왼쪽 맞음 · 오른쪽 들기 · 오른쪽 맞음 · 꺼내기 중간 · 살펴보기"""
import sys, subprocess, json
import m12_spec as SP
from PIL import Image, ImageDraw, ImageFont
import glob
ids = sys.argv[1:] or list(SP.W)
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); F = ImageFont.truetype(FP[0], 18)
rows = []
for i in ids:
    s = SP.get(i); lh = SP.delay(s['cd']) / 20; rh = SP.delay(s['rcd'], True) / 20
    sets = [('static_idle', [0]), ('melee_1', [lh * 0.5, lh]), ('melee_3', [rh * 0.6, rh]), ('draw', [0.35]), ('inspect', [1.0])]
    for an, ts in sets: subprocess.run([sys.executable, 'm12_fp.py', i, an] + [str(t) for t in ts], check=True, capture_output=True)
    rows.append((i, s['ko'], sets))
W = 320; H = 180
img = Image.new('RGB', (130 + W * 7, H * len(rows)), (24, 24, 28)); d = ImageDraw.Draw(img)
for r, (i, ko, sets) in enumerate(rows):
    d.text((8, r * H + 70), ko, font=F, fill=(240, 240, 240)); x = 130
    for an, ts in sets:
        im = Image.open(f'/tmp/m12chk/{i}_{an}.png')
        for k in range(len(ts)):
            fr = im.crop((480 * k, 0, 480 * (k + 1), 270)).resize((W, H)); img.paste(fr, (x, r * H)); x += W
img.save('/tmp/m12chk/cs.png'); print(img.size)

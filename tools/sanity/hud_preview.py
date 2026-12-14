"""정신력 화면 미리보기 (요구 #180): DrugOverlay 와 같은 띠 비네트 + 허기 줄 위 아이콘 10칸 (SanityClient.vision · bar 와 같은 계산) → /tmp/sanity_hud.png"""
import numpy as np
from PIL import Image, ImageDraw
A = "/home/claude/encroach/src/main/resources/assets/encroach/textures/misc"
ICONS = Image.open(f"{A}/sanity_icons.png").convert("RGBA")
W, H, S = 427, 240, 2
CRIMSON, CRIMSON_D = (0x83, 0x1D, 0x2B), (0x52, 0x12, 0x1B)
def vignette(im, strength, rgb):
    ov = Image.new("RGBA", (W, H)); d = ImageDraw.Draw(ov)
    bands, dx, dy = 24, int(W * 0.32), int(H * 0.32)
    for i in range(bands):
        f = 1 - i / bands; a = int(255 * min(1, max(0, strength * f * f * 0.22)))
        if a <= 0: continue
        c = (*rgb, a); x0, y0, x1, y1 = dx * i // bands, dy * i // bands, dx * (i + 1) // bands, dy * (i + 1) // bands
        d.rectangle([x0, y0, W - x0 - 1, y1 - 1], fill=c); d.rectangle([x0, H - y1, W - x0 - 1, H - y0 - 1], fill=c)
        d.rectangle([x0, y1, x1 - 1, H - y1 - 1], fill=c); d.rectangle([W - x1, y1, W - x0 - 1, H - y1 - 1], fill=c)
    return Image.alpha_composite(im, ov)
def tier(v): return 4 if v <= 10 else 3 if v <= 30 else 2 if v <= 50 else 1 if v <= 70 else 0
def panel(v, beat):
    bg = np.zeros((H, W, 3), np.uint8); bg[:] = (92, 120, 84); bg[:H // 2] = (120, 150, 190)
    im = Image.fromarray(bg).convert("RGBA")
    t = tier(v); k = np.clip((70 - v) / 70, 0, 1)
    if k > 0:
        im = vignette(im, 0.15 + 0.6 * k, (0, 0, 0))
        if t >= 2 and beat: im = vignette(im, 0.12 + 0.08 * t, CRIMSON)
        if t >= 4: im = vignette(im, 0.4, CRIMSON_D)
    d = ImageDraw.Draw(im)
    hx = W // 2 - 91; d.rectangle([hx, H - 22, hx + 181, H - 1], fill=(30, 30, 30, 200), outline=(200, 200, 200, 255))
    for i in range(10):
        d.rectangle([W // 2 - 91 + i * 8, H - 39, W // 2 - 91 + i * 8 + 7, H - 32], fill=(200, 30, 30, 255))
        d.rectangle([W // 2 + 10 + i * 8 + 1, H - 39, W // 2 + 10 + i * 8 + 7, H - 32], fill=(170, 110, 50, 255))
    full = 6 if t >= 4 else 4 if t >= 2 else 2
    val = round(v / 5); rng = np.random.default_rng(int(v) + 3)
    y = H - 49
    for i in range(10):
        x = W // 2 + 91 - i * 8 - 9; yy = y + (int(rng.integers(-1, 2)) if t >= 2 else 0)
        im.alpha_composite(ICONS.crop((0, 0, 9, 9)), (x, yy))
        n = i * 2 + 1
        cellv = full if n < val else full + 1 if n == val else (8 if t >= 4 and i in (6, 9) else None)
        if cellv is not None: im.alpha_composite(ICONS.crop((cellv * 9, 0, cellv * 9 + 9, 9)), (x, yy))
    im = im.resize((W * S, H * S), Image.NEAREST)
    ImageDraw.Draw(im).text((8, 8), f"sanity {v:.0f}  tier {t} " + ["calm", "uneasy", "panic", "delirium", "breakdown"][t] + ("  (heartbeat)" if beat and t >= 2 else ""), fill=(255, 255, 255, 255))
    return im
vals = [(100, False), (62, False), (42, True), (22, True), (6, True)]
sheet = Image.new("RGBA", (W * S, H * S * len(vals)))
for i, (v, b) in enumerate(vals): sheet.paste(panel(v, b), (0, i * H * S))
sheet.convert("RGB").save("/tmp/sanity_hud.png")
# 막대 부분만 크게
crop = Image.new("RGB", (100 * 6, 12 * 6 * len(vals)))
for i, (v, b) in enumerate(vals):
    p = panel(v, b).resize((W, H), Image.NEAREST).crop((W // 2 + 5, H - 51, W // 2 + 105, H - 39)).resize((600, 72), Image.NEAREST)
    crop.paste(p.convert("RGB"), (0, i * 72))
crop.save("/tmp/sanity_bar_zoom.png"); print("ok")

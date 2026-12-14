"""치장 미리보기 시트 (정면 · 옆 · 뒤) → /mnt/user-data/outputs/치장_미리보기_소품.png · _의상.png"""
import sys
sys.path.insert(0, '/home/claude/encroach/tools/cosmetic')
import cosmetics as M
from cosframe import render_player
from PIL import Image, ImageDraw, ImageFont
F = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
f = ImageFont.truetype(F, 20, index=1); ft = ImageFont.truetype(F, 26, index=1)
groups = {"소품": [("머리", ["beanie", "baseball_cap", "bandana", "boonie_hat", "bunny_ears", "head_bandage"]),
                   ("얼굴", ["round_glasses", "sunglasses", "gas_mask", "surgical_mask", "ski_goggles", "eyepatch"]),
                   ("몸", ["scarf", "armband", "hiking_backpack", "bandolier", "infected_tendrils", "arm_bandage"])],
          "의상": [("의상", ["school_blazer", "sailor_uniform", "bunny_suit", "military_fatigues", "business_suit", "lab_coat", "hazmat_suit", "hoodie_jeans", "bunny_girl"])]}
ICON = "/home/claude/encroach/src/main/resources/assets/encroach/textures/item"
for key, gs in groups.items():
    S = 5
    vw = 34 * S
    top, crop_h = (0, 28 * S) if key == "소품" else (0, 42 * S)
    cell_w = 3 * vw + 16; cell_h = crop_h + 48
    cols = 3 if key == "소품" else 2
    rows = sum((len(ids) + cols - 1) // cols for _, ids in gs)
    W = cols * cell_w + 30; H = rows * cell_h + len(gs) * 44 + 20
    im = Image.new("RGB", (W, H), (46, 50, 54)); d = ImageDraw.Draw(im)
    y = 10
    for title, ids in gs:
        d.text((16, y), f"{title} 칸", font=ft, fill=(240, 220, 170)); y += 44
        built = M.build(ids)
        for i, n in enumerate(ids):
            x0 = 16 + (i % cols) * cell_w; y0 = y + (i // cols) * cell_h
            d.rectangle([x0, y0, x0 + cell_w - 12, y0 + cell_h - 8], fill=(64, 70, 76))
            ic = Image.open(f"{ICON}/{n}.png").resize((32, 32), Image.NEAREST); im.paste(ic, (x0 + 6, y0 + 4), ic)
            d.text((x0 + 44, y0 + 8), M.KO[n], font=f, fill=(255, 255, 255))
            for k, v in enumerate(("front", "side", "back")):
                r = render_player([built[n]], v, S, slim=(n == "bunny_girl")).crop((0, top, vw, top + crop_h))
                im.paste(r, (x0 + 4 + k * vw, y0 + 42), r)
        y += ((len(ids) + cols - 1) // cols) * cell_h
    im.save(f"/mnt/user-data/outputs/치장_미리보기_{key}.png"); print(key, im.size)

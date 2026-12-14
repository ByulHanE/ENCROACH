"""13차 오브젝트 (v4, 요구 #135 — 실제 기업 간판 사진 10장은 '형식'만 참고, 글자·문양은 모두 가상 회사 오리지날):
 - wordmark_<키>_l : 건물 꼭대기 입체 채널 글자 (높이 3칸) — 회사마다 글꼴·대소문자·색이 다름, 글자 두께 4겹, 밤에 빛남
 - wordmark_<키>_s : 같은 글자 작은 것 (높이 2칸) — 정문 캐노피·공장·옥상 간판틀
 - monument_<키>   : 정문 앞 석재 기념비 (6×3칸) — 문양 + 한글 회사명 + 영문
 - door_decal_<키>  : 로비 유리문 문양 스티커 (1칸)
단위 1/16, 정면 = 북쪽, 벽걸이(뒤가 z 16)."""
import math, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from core import Box, DH, MATS, solid
from specs12 import BRANDS, KO
from logos import draw as render
# 심볼만 있는 로고(글자 없음) — 건물에 심볼 옆으로 채널 글자를 함께 다는 회사
WORDMARK = {"northriver", "meridian", "redforge", "borealis", "lumentra", "quillon", "crosswind", "velamed"}

MATS.update({
    "mono_stone": solid((228, 226, 220), 3, 0.88, 0.03), "mono_granite": solid((52, 52, 56), 5, 0.86, 0.03),
    "rail_steel": solid((90, 94, 100), 4, 0.84, 0.02),
})

F = {
    "sans_black": "/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc",
    "sans_bold": (glob.glob("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc") or ["/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc"])[0],
    "serif_bold": "/usr/share/fonts/opentype/noto/NotoSerifCJK-Bold.ttc",
    "dejavu": "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
    "dejavu_cond": (glob.glob("/usr/share/fonts/truetype/dejavu/DejaVuSansCondensed-Bold.ttf") or ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"])[0],
    "liberation": (glob.glob("/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf") or ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"])[0],
    "italic": (glob.glob("/usr/share/fonts/truetype/dejavu/DejaVuSans-BoldOblique.ttf") or ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"])[0],
}
KR = 1  # ttc 안 한국어 글꼴 번호 (Noto CJK: 0 JP, 1 KR, 2 SC, 3 TC, 4 HK)

# 회사: 키, 간판 글자(대소문자 그대로), 글자색, 글꼴, 글자 간격(배), 영문 부제
COMP = [
    ("halcyon", "HALCYON", (36, 72, 160), "sans_black", 0.06, "HALCYON MOTORS"),
    ("northriver", "NorthRiver", (40, 150, 170), "liberation", 0.0, "NORTHRIVER STEEL"),
    ("corvane", "CORVANE", (236, 110, 30), "italic", 0.02, "CORVANE ENERGY"),
    ("pellmark", "Pellmark", (70, 124, 48), "serif_bold", 0.0, "PELLMARK FOODS"),
    ("orison", "orison", (240, 140, 40), "dejavu", 0.0, "ORISON ELECTRONICS"),
    ("meridian", "MERIDIAN", (30, 64, 150), "dejavu_cond", 0.1, "MERIDIAN LOGISTICS"),
    ("arche", "ARCHE", (20, 120, 120), "sans_black", 0.12, "ARCHE PHARMACEUTICAL"),
    ("kestrel", "KESTREL", (196, 34, 40), "italic", 0.04, "KESTREL MOTORWORKS"),
    ("tallis", "TALLIS", (28, 28, 30), "serif_bold", 0.14, "TALLIS AUTOMOTIVE"),
    ("ironvale", "IRONVALE", (80, 86, 96), "dejavu_cond", 0.04, "IRONVALE STEELWORKS"),
    ("redforge", "REDFORGE", (170, 34, 30), "sans_black", 0.0, "REDFORGE"),
    ("borealis", "Borealis", (40, 170, 120), "liberation", 0.02, "BOREALIS PETROLEUM"),
    ("solenne", "solenne", (236, 160, 20), "sans_bold", 0.04, "SOLENNE ENERGY"),
    ("goldfield", "Goldfield", (156, 100, 32), "serif_bold", 0.0, "GOLDFIELD FOODS"),
    ("bramble", "bramble&co", (132, 30, 72), "dejavu", 0.0, "BRAMBLE & CO."),
    ("lumentra", "LUMENTRA", (40, 160, 190), "dejavu_cond", 0.16, "LUMENTRA"),
    ("quillon", "Quillon", (30, 52, 118), "serif_bold", 0.02, "QUILLON SYSTEMS"),
    ("tidewell", "TIDEWELL", (24, 74, 148), "sans_black", 0.04, "TIDEWELL SHIPPING"),
    ("crosswind", "CROSSWIND", (230, 100, 30), "italic", 0.0, "CROSSWIND LOGISTICS"),
    ("velamed", "VelaMed", (30, 140, 150), "liberation", 0.0, "VELAMED HEALTHCARE"),
    ("corinth", "CORINTH", (96, 100, 108), "serif_bold", 0.1, "CORINTH BIOLAB"),
]


def font(name, px):
    p = F[name]
    return ImageFont.truetype(p, px, index=KR) if p.endswith(".ttc") else ImageFont.truetype(p, px)


def text_mask(word, fname, track, H):
    """높이 H 픽셀 줄에 맞는 글자 알파 (대문자 높이 ≈ 0.78H) → (마스크, 폭)"""
    f = font(fname, int(H * 1.05))
    dr = ImageDraw.Draw(Image.new("L", (10, 10)))
    bb = dr.textbbox((0, 0), "H", font=f); cap = bb[3] - bb[1]
    f = font(fname, int(H * 1.05 * (0.78 * H) / max(1, cap)))
    widths = [dr.textlength(c, font=f) for c in word]
    gap = track * H
    W = int(sum(widths) + gap * (len(word) - 1)) + 4
    m = Image.new("L", (W, H), 0); d = ImageDraw.Draw(m)
    bb = d.textbbox((0, 0), "Hg", font=f)
    base_y = (H - (bb[3] - bb[1])) / 2 - bb[1] + H * 0.02
    x = 2
    for c, w in zip(word, widths):
        d.text((x, base_y), c, fill=255, font=f); x += w + gap
    return m, W


def wm_blocks(i, Hb):
    key, word, colr, fname, track, sub = COMP[i]
    _, W = text_mask(word, fname, track, Hb * 16 * DH)
    return max(2, math.ceil(W / (16 * DH)))


def wordmark_mat(i, Hb, layer):
    """layer 0 = 앞면(색 + 위쪽 밝게 + 가장자리 밝은 선), 1·2·3 = 두께(점점 어둡게)"""
    key, word, colr, fname, track, sub = COMP[i]
    def fn(w, h, face, box, seed):
        if face != "north": return Image.new("RGBA", (w, h), (40, 40, 44, 255))
        m, Wt = text_mask(word, fname, track, h)
        canvas = Image.new("L", (w, h), 0); canvas.paste(m.crop((0, 0, min(Wt, w), h)), ((w - min(Wt, w)) // 2, 0))
        a = np.asarray(canvas, np.float32) / 255
        col = np.ones((h, w, 3), np.float32) * np.array(colr, np.float32)
        if layer == 0:
            yy = np.linspace(1.12, 0.9, h)[:, None, None]
            col = col * yy
            er = np.asarray(canvas.filter(ImageFilter.MinFilter(5)), np.float32) / 255
            rim = (a > 0.5) & (er < 0.5)
            col[rim] = col[rim] * 0.7 + 255 * 0.3                         # 채널 글자 테두리 (밝은 몰딩)
        else:
            col = col * (0.62 - 0.08 * layer)
        alpha = (a > 0.5).astype(np.uint8) * 255
        img = np.concatenate([np.clip(col, 0, 255), alpha[..., None].astype(np.float32)], -1).astype(np.uint8)
        return Image.fromarray(img, "RGBA")
    fn.hires = True
    return fn


def wordmark_boxes(i, Hb):
    Wb = wm_blocks(i, Hb); W, H = Wb * 16, Hb * 16
    bx = []
    for L in range(4):                                                   # 앞면 z 12.6 → 뒤로 0.7 씩 (두께)
        z = 12.6 + L * 0.7
        bx.append(Box((0, 0, z), (W, H, z + 0.7), wordmark_mat(i, Hb, L), faces=("north",), glow={"north"} if L == 0 else False, order=L))
    for ry in (H * 0.3, H * 0.62):                                       # 뒤 고정 레일
        bx.append(Box((W * 0.04, ry, 15.4), (W * 0.96, ry + 1.2, 16), "rail_steel"))
    return bx, Wb


def monument_face(i):
    key = BRANDS[i][0]; comp = COMP[i]
    def fn(w, h, face, box, seed):
        base = MATS["mono_stone"](w, h, face, box, seed)
        if face != "north": return base
        img = base.copy(); d = ImageDraw.Draw(img)
        em = render(i, int(h * 0.78))
        img.alpha_composite(em, (int(h * 0.12), int(h * 0.11)))
        x0 = int(h * 1.02)
        room = w - x0 - int(h * 0.12)
        def fit(name, s, px):                                                  # 칸에 맞게 글자 크기 줄임
            while px > 6:
                f = font(name, px)
                if d.textlength(s, font=f) <= room: return f
                px = int(px * 0.92)
            return font(name, 6)
        fk = fit("sans_black", KO[i], int(h * 0.3))
        d.text((x0, int(h * 0.12)), KO[i], fill=tuple(comp[2]) + (255,), font=fk)
        fe = fit("dejavu_cond", comp[5], int(h * 0.15))
        d.text((x0 + 2, int(h * 0.58)), comp[5], fill=(70, 70, 76, 255), font=fe)
        d.rectangle((x0, int(h * 0.52), w - int(h * 0.12), int(h * 0.535)), fill=tuple(comp[2]) + (255,))
        return img
    fn.hires = True
    return fn


def monument_boxes(i):
    return [Box((0, 0, 1), (96, 6, 16), "mono_granite"),
            Box((2, 6, 3), (94, 44, 14), monument_face(i)),
            Box((1, 44, 2), (95, 46.5, 15), "mono_granite")]


def decal_mat(i):
    def fn(w, h, face, box, seed):
        if face != "north": return Image.new("RGBA", (w, h), (0, 0, 0, 0))
        return render(i, w)
    fn.hires = True
    return fn


ALL13 = []
WM = {}
for i, c in enumerate(COMP):
    key = c[0]
    for suf, Hb in ((("l", 3), ("s", 2)) if key in WORDMARK else ()):
        bx, Wb = wordmark_boxes(i, Hb); WM[(key, suf)] = Wb
        ALL13.append((f"wordmark_{key}_{suf}", bx, (Wb, Hb, 1), "minecraft:cutout", KO[i] + (" 대형" if suf == "l" else "") + " 채널 글자 간판", c[5].title() + " Channel Letters", "sign"))
    ALL13.append((f"monument_{key}", monument_boxes(i), (6, 3, 1), "", KO[i] + " 정문 기념비", c[5].title() + " Monument Sign", "sign"))
    ALL13.append((f"door_decal_{key}", [Box((3, 3, 15.7), (13, 13, 16), decal_mat(i), faces=("north",))], (1, 1, 1), "minecraft:cutout", KO[i] + " 유리문 문양", c[5].title() + " Door Decal", "sign"))

if __name__ == "__main__":
    print({k: v for k, v in WM.items()})
    print("parts", sum(s[2][0] * s[2][1] for s in ALL13))

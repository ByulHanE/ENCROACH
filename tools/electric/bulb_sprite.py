"""전구 · 탄 전구 16×16 그림 (12/8 2판) — 서양배 모양 유리 · ∏ 필라멘트 · 나사 받침. build.py 의 bulbs() 가 부름."""
from PIL import Image
# 16×16 — o 유리 테두리, g 유리 안, h 반사, f 필라멘트, w 받침 철사, s 유리 줄기, A/a 나사 (밝/어), c 받침 테, t 접점
FRESH = [
 "................",
 "......oooo......",
 "....oohgggoo....",
 "...ohhgggggo....",
 "...ohgggggggo...",
 "...ohgffffggo...",
 "...oggwggwggo...",
 "....ogwggwgo....",
 ".....ogssgo.....",
 ".....ogssgo.....",
 ".....cccccc.....",
 ".....AAAAAA.....",
 ".....aaaaaa.....",
 ".....AAAAAA.....",
 "......aaaa......",
 ".......tt.......",
]
BURNT = [
 "................",
 "......oooo......",
 "....ooDDDDoo....",
 "...oDDDDDDDo....",
 "...odDDDDDDdo...",
 "...oddffdfddo...",
 "...oddwddwddo...",
 "....odwddwdo....",
 ".....odssdo.....",
 ".....odssdo.....",
 ".....cccccc.....",
 ".....AAAAAA.....",
 ".....aaaaaa.....",
 ".....AAAAAA.....",
 "......aaaa......",
 ".......tt.......",
]
P = {"o": (205, 218, 228, 220), "g": (255, 248, 220, 70), "h": (255, 255, 255, 235), "f": (232, 140, 48, 255),
     "w": (110, 110, 104, 255), "s": (210, 220, 228, 200), "A": (196, 200, 206, 255), "a": (128, 132, 140, 255),
     "c": (160, 120, 70, 255), "t": (184, 120, 64, 255), "d": (120, 112, 100, 130), "D": (52, 48, 44, 220), ".": None}
def make(rows, burnt):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        r = r.ljust(16, ".")[:16]
        for x, ch in enumerate(r):
            c = P[ch]
            if burnt and ch == "f": c = (70, 50, 40, 255)
            if burnt and ch == "o": c = (120, 122, 126, 235)
            if c: im.putpixel((x, y), c)
    return im
import sys
out = sys.argv[1]
make(FRESH, False).save(out + "/light_bulb.png"); make(BURNT, True).save(out + "/burnt_bulb.png")

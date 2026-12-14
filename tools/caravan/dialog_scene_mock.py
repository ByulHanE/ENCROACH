"""캐러밴 대화 — 3인칭 대각선 카메라 장면 미리보기 (12/10 3안).
카메라: 플레이어 오른쪽 어깨 뒤 대각선(45°) 2.6칸 · 눈높이 조금 위 → 상인 얼굴 쪽을 봄. 말하는 사람에 따라 살짝 옮김(어깨 너머 샷).
화면: 위 · 아래 검은 띠(영화) · 아래 자막 상자(누가 말하는지 · 한 글자씩) · 오른쪽 아래 대답 고르기. 핫바 · 십자선 숨김."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, "/home/claude/encroach/tools/mobdocs/caravan_merchant"); sys.path.insert(0, "/home/claude/encroach/tools/electric")
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import caravan_anim as A
import camp_models as CM
from blockmodel import render as brender
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
def F(sz, b=False): return ImageFont.truetype(FB if b else FR, sz, index=1)
W, H = 1600, 900

def scene(shot):
    img = Image.new("RGB", (W, H)); d = ImageDraw.Draw(img)
    for y in range(H):                                                   # 흐린 낮 하늘 → 땅
        if y < 470: c = tuple(int(a + (b - a) * y / 470) for a, b in zip((150, 160, 168), (196, 190, 176)))
        else: c = tuple(int(a + (b - a) * (y - 470) / 430) for a, b in zip((112, 100, 78), (72, 62, 48)))
        d.line([(0, y), (W, y)], fill=c)
    for x0, w, h in ((60, 140, 160), (230, 90, 220), (1250, 200, 190), (1460, 120, 260)):   # 먼 폐건물 실루엣
        d.rectangle([x0, 470 - h, x0 + w, 470], fill=(118, 122, 126)); 
        for wy in range(470 - h + 14, 470, 26):
            for wx in range(x0 + 10, x0 + w - 12, 22): d.rectangle([wx, wy, wx + 8, wy + 12], fill=(84, 88, 92))
    img = img.filter(ImageFilter.GaussianBlur(2)); d = ImageDraw.Draw(img)
    # 뒤 차양 (멀리, 흐리게)
    aw = CM.awning(); a_img = brender([({"elements": aw.els, "textures": aw.ext}, aw.T.img(), (0, 0, 0))], S=6, W=74, H=60)
    a_img = a_img.filter(ImageFilter.GaussianBlur(1.2)); img.paste(a_img, (600 if shot == "merchant" else 700, 150), a_img)
    dc = CM.display("a"); d_img = brender([({"elements": dc.els, "textures": dc.ext}, dc.T.img(), (0, 0, 0))], S=9, W=30, H=30)
    img.paste(d_img, (1040 if shot == "merchant" else 300, 470), d_img)
    # 상인 (거래 손짓 중) · 플레이어 — 말하는 사람 얼굴이 보이게 어깨 너머 대각선 샷
    psk = Image.open("/home/claude/encroach/src/main/resources/assets/encroach/textures/entity/state/citizen_3.png").convert("RGBA")
    UV = [(0, 0, 8, 8, 8, 0, 8), (32, 0, 8, 8, 8, 0, 8), (16, 16, 8, 12, 4, 0, 6), (16, 16, 8, 12, 4, 6, 12), (40, 16, 4, 12, 4, 0, 6), (40, 16, 4, 12, 4, 6, 12),
          (32, 48, 4, 12, 4, 0, 6), (32, 48, 4, 12, 4, 6, 12), (0, 16, 4, 12, 4, 0, 6), (0, 16, 4, 12, 4, 6, 12), (16, 48, 4, 12, 4, 0, 6), (16, 48, 4, 12, 4, 6, 12)]
    bodyP = [(part, f0, t0, g, A.faces_of(psk, *uvd)) for (part, f0, t0, g, _), uvd in zip(A.BODY, UV)]
    def player(yaw, S, Wd, Hd):
        saved = (A.BODY, A.PACK_HEAD, A.PACK_ARM, A.PACK_BODY, A.PACK_DANGLE)
        A.BODY, A.PACK_HEAD, A.PACK_ARM, A.PACK_BODY, A.PACK_DANGLE = bodyP, [], [], [], []
        r = A.render(A.base_pose(0), "x", 0, view_yaw=yaw, S=S, W=Wd, H=Hd, ground=False)
        A.BODY, A.PACK_HEAD, A.PACK_ARM, A.PACK_BODY, A.PACK_DANGLE = saved
        return r
    if shot == "merchant":                                               # 플레이어 오른쪽 어깨 너머 → 상인 얼굴
        b = A.sample("CARAVAN_OFFER", 14, A.base_pose(14))
        sv = (A.PACK_BODY, A.PACK_DANGLE); A.PACK_BODY, A.PACK_DANGLE = [], []          # 배낭은 옆 땅에 내려놓음
        m = A.render(b, "CARAVAN_OFFER", 14, view_yaw=-30, S=17, W=420, H=640)
        A.PACK_BODY, A.PACK_DANGLE = sv
        p = player(145, 24, 460, 900)
        img.paste(m, (820, 130), m); img.paste(p, (-40, 210), p)
    else:                                                                # 상인 어깨 너머 → 플레이어 얼굴 (말하는 사람 쪽으로 컷)
        b = A.sample("CARAVAN_ALERT", 6, A.base_pose(6))
        sv = (A.PACK_BODY, A.PACK_DANGLE); A.PACK_BODY, A.PACK_DANGLE = [], []
        m = A.render(b, "CARAVAN_ALERT", 6, view_yaw=150, S=24, W=460, H=900, ground=False)
        A.PACK_BODY, A.PACK_DANGLE = sv
        p = player(-35, 17, 420, 640)
        img.paste(p, (760, 140), p); img.paste(m, (1120, 220), m)
    return img

def ui(img, speaker, text, choices, sel=0, typing=True):
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([0, 0, W, 70], fill=(0, 0, 0, 255)); d.rectangle([0, H - 70, W, H], fill=(0, 0, 0, 255))   # 영화 띠
    # 자막 상자 (녹슨 판, 반투명)
    x0, y0, x1, y1 = 120, H - 300, 1000, H - 96
    d.rectangle([x0 - 4, y0 - 4, x1 + 4, y1 + 4], fill=(26, 22, 18, 230)); d.rectangle([x0, y0, x1, y1], fill=(46, 40, 34, 215))
    for y in range(y0, y1, 10): d.rectangle([x0, y, x1, y + 4], fill=(53, 46, 39, 120))
    d.rectangle([x0, y0, x1, y0 + 10], fill=(224, 176, 32, 255))
    for x in range(x0 - 20, x1, 20): d.polygon([(max(x0, x), y0), (max(x0, x + 10), y0), (max(x0, min(x1, x + 20)), y0 + 10), (max(x0, min(x1, x + 10)), y0 + 10)], fill=(20, 20, 20, 255))
    d.rectangle([x0 + 18, y0 + 24, x0 + 18 + len(speaker) * 24 + 20, y0 + 56], fill=(201, 185, 140, 255))   # 마스킹 테이프 이름표
    d.text((x0 + 28, y0 + 26), speaker, font=F(24, True), fill=(42, 32, 24))
    for i, line in enumerate(text): d.text((x0 + 28, y0 + 74 + i * 38), line, font=F(28), fill=(240, 230, 200))
    if typing:
        tx = x0 + 32 + int(d.textlength(text[-1], font=F(28)))
        d.rectangle([tx, y0 + 80 + (len(text) - 1) * 38, tx + 12, y0 + 106 + (len(text) - 1) * 38], fill=(240, 230, 200, 255))
    d.text((x1 - 150, y1 - 34), "Space ▶ 넘기기", font=F(18), fill=(176, 166, 140))
    # 대답 고르기 (오른쪽)
    cx0, cy = 1040, H - 300
    for i, s in enumerate(choices):
        red = s.startswith("!")
        s = s.lstrip("!")
        bg = (106, 42, 34, 235) if red else ((160, 128, 90, 240) if i == sel else (139, 107, 69, 225))
        d.rectangle([cx0, cy, 1500, cy + 44], fill=bg); d.rectangle([cx0, cy + 42, 1500, cy + 44], fill=(94, 70, 40, 255))
        d.text((cx0 + 14, cy + 6), f"{i + 1}.", font=F(24, True), fill=(106, 74, 44) if not red else (232, 176, 160))
        d.text((cx0 + 50, cy + 6), s, font=F(24, True), fill=(30, 22, 16) if not red else (240, 208, 192))
        if i == sel: d.text((1468, cy + 6), "◀", font=F(24), fill=(30, 22, 16))
        cy += 50
    d.text((30, 18), "평판 +18 중립   ·   배급표 37장", font=F(22), fill=(200, 192, 170))
    d.text((W - 260, 18), "H 대화 기록  ·  ESC 끝내기", font=F(20), fill=(150, 144, 130))
    return img

if __name__ == "__main__":
  s1 = ui(scene("merchant"), "박도현", ["…있긴 하지. 남쪽 다리 건너다 수레 하나를 털렸어.", "화물 꾸러미 세 개만 찾아다 주면 34장 쳐줄게."],
        ["맡을게. 다리 남쪽 어디쯤이야?", "다른 일은 없어?", "그 꾸러미 안엔 뭐가 들었는데?", "생각 좀 해 볼게."])
  s2 = ui(scene("player"), "나", ["가진 거 전부 내려놔."], ["!농담 아니야. 수레 열어.", "…그래, 농담이었어."], sel=0, typing=False)
  os.makedirs("out", exist_ok=True)
  s1.save("out/dialog_scene_merchant.png"); s2.save("out/dialog_scene_player.png")
  both = Image.new("RGB", (W, H * 2 + 20), (20, 22, 26)); both.paste(s1, (0, 0)); both.paste(s2, (0, H + 20))
  both.resize((W * 3 // 4, (H * 2 + 20) * 3 // 4), Image.LANCZOS).save("out/dialog_scene_mock.png"); print("ok")

"""갱단 AI 흐름 미리보기 (12/11) — python3 tools/mobdocs/gangs/gang_ai_preview.py <출력폴더>"""
import os, sys
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ash_teeth_model as M
import gang_anim as A
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
def F(sz, b=False): return ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-%s.ttc" % ("Bold" if b else "Regular"), sz, index=1)
BG, PANEL, INK, DIM = (27, 29, 34), (38, 41, 48), (236, 232, 220), (150, 154, 160)
RED, YEL, GRN, BLU = (255, 120, 100), (240, 200, 110), (150, 220, 160), (140, 190, 255)
W, H = 1600, 900
im = Image.new("RGB", (W, H), BG); d = ImageDraw.Draw(im)
d.text((20, 14), "잿빛 이빨 AI — 0.5초마다 판단", font=F(24, True), fill=INK)
def box(x, y, w, h, title, lines, col):
    d.rounded_rectangle([x, y, x + w, y + h], 10, fill=PANEL, outline=col, width=2)
    d.text((x + 14, y + 10), title, font=F(17, True), fill=col)
    for i, t in enumerate(lines): d.text((x + 14, y + 42 + i * 24), t, font=F(14), fill=INK if not t.startswith("·") else DIM)
def arrow(x0, y0, x1, y1, col=DIM, lab=None):
    d.line([x0, y0, x1, y1], fill=col, width=3)
    import math
    a = math.atan2(y1 - y0, x1 - x0)
    for s in (2.6, -2.6): d.line([x1, y1, x1 - 12 * math.cos(a + s * 0.2), y1 - 12 * math.sin(a + s * 0.2)], fill=col, width=3)
    if lab: d.text(((x0 + x1) / 2 + 6, (y0 + y1) / 2 - 22), lab, font=F(13), fill=col)
box(30, 70, 340, 150, "1. 보고 듣기 (분대가 기억)", ["플레이어 40칸 · 군인 · ACR 36칸", "감염체 20칸 · 시야 120도 · 밤엔 절반", "· 시민은 표적에서 뺌 (때린 시민만)"], BLU)
box(30, 260, 340, 200, "2. 표적이 플레이어면", ["우리 수 ≥ 플레이어 수 × 2", "또는 플레이어 체력 절반 아래", "또는 먼저 맞음", "→ 덮침 '털어!'", "· 아니면 위협만"], YEL)
box(430, 260, 360, 220, "3. 위협 (거리 10~13칸)", ["총을 흔들며 겨눔 · 대사", "'두 번 말 안 한다' '가방 내려놔'", "우두머리: 가끔 공중 사격 두 발", "9칸보다 가까우면 뒷걸음", "· 3.5칸까지 오거나 20초 뒤 7칸 안", "· → 덮침"], YEL)
box(860, 120, 340, 200, "4a. 총잡이 · 돌격조", ["엄폐 없이 허리 높이 난사", "카빈 5~16칸 · 샷건 2~7칸", "연사 4~8발 (규율 낮으면 더 길게)", "반쯤 드러난 채 옆걸음", "· 정조준 안 함 → 잘 안 맞음"], RED)
box(860, 360, 340, 200, "4b. 근접조 (우두머리 절반)", ["무기를 치켜들고 달려듦", "닿으면 무기별 동작으로 침", "각목 · 장도리 · 중식도 → 내려치기", "마체테 · 렌치 → 휘두르기 · 내려치기", "커터칼 · 사시미 → 찌르기 · 오함마 → 두 손"], RED)
box(1250, 120, 320, 170, "우두머리 중심", ["졸개는 우두머리 12칸 안", "멀어지면 표적보다 우두머리로", "평소엔 우두머리 곁 2.5칸", "우두머리는 거점 둘레 어슬렁"], BLU)
box(1250, 330, 320, 200, "흩어짐 (사기 20 아래)", ["우두머리가 쓰러지면 사기 −50", "등을 돌려 사람마다 다른 쪽으로", "22칸 넘게 전력 질주 '튀어!'", "항복 안 함", "· 사기가 돌아오면 다시 무리로"], GRN)
box(430, 540, 360, 170, "욕심 (탐욕)", ["탐욕 70↑: 싸움 중 표적이 안 보이면", "10칸 안 시체를 뒤지러 감 (빈틈)", "탐욕 50↑: 평소에도 시체를 뒤짐", "· 뒤지다 표적이 10칸 안에 보이면 멈춤"], GRN)
box(860, 600, 340, 150, "미끼 (함정 단계에서 씀)", ["평범한 생존자 차림 · 빈손", "싸움이 나면 '미안하게 됐네'", "커터칼을 꺼내 듦", "· 지금은 /encroach gang decoy 로만"], DIM)
box(30, 520, 340, 230, "등장 · 관계", ["잠식 1단계부터, 1분마다 굴림", "낮 6% · 밤 15% (96칸 안에 없을 때)", "격리 도시면 시가지에서만", "우두머리 + 졸개 2~4 · 48~72칸 밖", "국가 · ACR · 감염체와 적대", "쓰러뜨리면 국가 평판 +4", "· 아무것도 떨구지 않음"], BLU)
arrow(200, 220, 200, 258); arrow(370, 360, 428, 360, YEL); d.text((372, 368), "비슷함", font=F(13), fill=YEL)
arrow(330, 258, 858, 150, RED, "덮침"); arrow(790, 330, 858, 420, RED, "다가옴")
arrow(1200, 220, 1248, 210, BLU); arrow(1200, 470, 1248, 440, GRN)
# 오른쪽 아래: 실제 스킨 작은 그림 (위협 · 난사 · 달려들기 · 흩어짐)
cells = [("위협", A.act_frame("GANG_THREATEN", 12), "leader", "carbine"), ("난사", A.stance("spray", 0, 0, 5), "gunner_a", "carbine"),
         ("달려들기", A.stance("charge", 4, 0.9, 4), "gunner_d", "machete"), ("흩어짐", A.stance("flee", 5, 0.9, 5), "gunner_b", "")]
for i, (t, b, k, w) in enumerate(cells):
    pic = A.render(b, M.baked[k], A.gear_for(k), w, S=5, W=150, H=170)
    x, y = 1230 + (i % 2) * 175, 560 + (i // 2) * 170
    im.paste(pic, (x, y), pic); d.text((x + 8, y), t, font=F(13), fill=INK)
im.save(os.path.join(OUT, "gang_ai_flow.png")); print("ok")

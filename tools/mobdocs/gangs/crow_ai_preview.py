"""까마귀 우편 AI 흐름 미리보기 (12/11) — python3 tools/mobdocs/gangs/crow_ai_preview.py <출력폴더>"""
import os, sys, math
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import crow_anim as CA
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
def F(sz, b=False): return ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-%s.ttc" % ("Bold" if b else "Regular"), sz, index=1)
BG, PANEL, INK, DIM = (27, 29, 34), (38, 41, 48), (236, 232, 220), (150, 154, 160)
RED, YEL, GRN, BLU, WHT = (255, 120, 100), (240, 200, 110), (150, 220, 160), (140, 190, 255), (230, 230, 235)
W, H = 1600, 960
im = Image.new("RGB", (W, H), BG); d = ImageDraw.Draw(im)
d.text((20, 14), "까마귀 우편 AI — 표식 → 만남 → 거래 → 떠남 (싸우지 않음)", font=F(24, True), fill=INK)
def box(x, y, w, h, title, lines, col):
    d.rounded_rectangle([x, y, x + w, y + h], 10, fill=PANEL, outline=col, width=2)
    d.text((x + 14, y + 10), title, font=F(17, True), fill=col)
    for i, t in enumerate(lines): d.text((x + 14, y + 42 + i * 24), t, font=F(14), fill=INK if not t.startswith("·") else DIM)
def arrow(x0, y0, x1, y1, col=DIM, lab=None):
    d.line([x0, y0, x1, y1], fill=col, width=3)
    a = math.atan2(y1 - y0, x1 - x0)
    for s in (2.6, -2.6): d.line([x1, y1, x1 - 12 * math.cos(a + s * 0.2), y1 - 12 * math.sin(a + s * 0.2)], fill=col, width=3)
    if lab: d.text(((x0 + x1) / 2 + 6, (y0 + y1) / 2 - 22), lab, font=F(13), fill=col)
box(30, 70, 360, 220, "1. 까마귀 표식", ["마크 2~3일마다 밤에 한 명 근처", "80~160칸 시가지 건물 벽 (눈높이)", "사흘 동안 4단계로 바래 사라짐", "라디오: '까마귀가 ○○ 쪽에 앉았다'", "· 거래 끊긴 사람 근처엔 안 생김", "· 잠식 1단계부터"], WHT)
box(450, 70, 360, 220, "2. 만남", ["밤에 표식 6칸 안 → 10~20초 뒤", "9~16칸 밖 어둡고 안 보이는 곳에서", "정보상 하나가 걸어 나옴", "3칸 앞에서 멈춤 → '걸어 나옴'", "→ '기다림' (가방 톡톡 · 단말기 힐끗)", "· 같은 표식은 하룻밤 한 번 · 붉은 달 X"], BLU)
box(870, 70, 340, 220, "3. 거래 대화 (우클릭)", ["캐러밴과 같은 화면 · 카메라", "정보 4가지 중 고르기", "대략(배급표 적게) · 정확(많이)", "물건(탄약 · 필터 · 식량 · 약품)=정확", "값 받기 → 단말기 확인 → 쪽지 건넴", "· 산 정보는 '까마귀 쪽지'로도"], YEL)
box(1260, 70, 310, 220, "4. 떠남", ["대화가 끝나거나", "2분 동안 말이 없으면", "등을 돌려 어둠 속으로", "20칸 밖 어두운 곳에서 사라짐", "· 30초 넘으면 그냥 사라짐"], DIM)
box(30, 340, 520, 250, "값", ["보급 6 / 14 · 봉쇄 4 / 9 · 캐러밴 5 / 12 · 갱단 8 / 20 (대략 / 정확)", "만날 때마다 ±30%", "신뢰: 낯섦 ×1 · 아는 사이(3번~) ×0.85 · 단골(8번~) ×0.7", "10%: '요즘 시세가 올랐어' ×1.5", "· 거절하면 그날은 그 정보를 안 팜", "물건: 탄약 30발 · 방독면 필터 1 · 식량 2 · 약품 2"], YEL)
box(600, 340, 470, 250, "정보 (진짜가 되게)", ["이미 열린 이벤트: 지금 자리 · 시각", "아직 안 열린 다음 이벤트: 산 사람 근처로", "  자리를 미리 정함 → 그 자리에 열림", "근처 갱단: 256칸 안 가장 가까운 무리", "  (대략: 방향 · 거리 / 정확: 좌표 · 인원 · 무기)", "· 낯섦: 4개 중 1개꼴 일부 틀림 (40~80칸 · 하루)", "· 단골: 가끔 덤으로 소문 한 줄"], GRN)
box(1120, 340, 450, 250, "위험 → 연막 · 사라짐", ["맞으면 바로 연막을 발밑에 (연기 입자)", "한 발 물러나 돌아서며 연기 속으로", "1초쯤 뒤 지워짐 (대화도 끊김)", "때린 사람: 7일 거래 끊김 · 신뢰 0", "감염체가 12칸 안: 연막 (벌칙 없음)", "· 누구도 까마귀를 적으로 안 봄", "· 아무것도 떨구지 않음"], RED)
arrow(390, 180, 448, 180, BLU); arrow(810, 180, 868, 180, YEL); arrow(1210, 180, 1258, 180, DIM)
y0 = 630
d.text((30, y0), "실제 모습 (사용자 스킨)", font=F(17, True), fill=INK)
cells = [("걸어 나옴", "GANG_CROW_ARRIVE", 14, 1), ("기다림 · 단말기 힐끗", "GANG_CROW_WAIT", 48, 5), ("단말기 확인", "GANG_CROW_CHECK", 12, 3),
         ("쪽지 건넴", "GANG_CROW_CHECK", 48, 3), ("값 받기", "GANG_CROW_TAKE", 14, 4), ("연막 · 사라짐", "GANG_CROW_VANISH", 19, 2)]
for i, (t, n, tk, who) in enumerate(cells):
    p = CA.pic(n, tk, who, S=6, W=240, H=270)
    x = 30 + i * 255
    im.paste(p, (x, y0 + 30), p)
    d.text((x + 120, y0 + 300), t, font=F(14, True), fill=INK, anchor="mt")
im.save(os.path.join(OUT, "crow_ai_flow.png")); print("ok")

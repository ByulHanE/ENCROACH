"""굶주린 송곳니 AI 흐름 미리보기 (12/12) — python3 tools/mobdocs/gangs/fang_ai_preview.py <출력폴더>
위: 단계 흐름 (숨음 → 몰이 → 걸림 → 내놓음 / 덮침) · 왼쪽 아래: 사냥터 배치 (FangMod.build 와 같은 규칙) · 오른쪽 아래: 실제 모습."""
import os, sys, math, random
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fang_anim as FA
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
def F(sz, b=False): return ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-%s.ttc" % ("Bold" if b else "Regular"), sz, index=1)
BG, PANEL, INK, DIM = (27, 29, 34), (38, 41, 48), (236, 232, 220), (150, 154, 160)
RED, YEL, GRN, BLU, WHT, ORG = (255, 120, 100), (240, 200, 110), (150, 220, 160), (140, 190, 255), (230, 230, 235), (240, 160, 90)
W, H = 1700, 1240
im = Image.new("RGB", (W, H), BG); d = ImageDraw.Draw(im)
d.text((20, 14), "굶주린 송곳니 AI — 가짜 보급 연기 → 뿔나팔 → 몰이 → 덫 → '먹을 거 내놔'", font=F(24, True), fill=INK)
def box(x, y, w, h, title, lines, col):
    d.rounded_rectangle([x, y, x + w, y + h], 10, fill=PANEL, outline=col, width=2)
    d.text((x + 14, y + 10), title, font=F(17, True), fill=col)
    for i, t in enumerate(lines): d.text((x + 14, y + 42 + i * 23), t, font=F(14), fill=INK if not t.startswith("·") else DIM)
def arrow(x0, y0, x1, y1, col=DIM, lab=None, lx=6, ly=-22):
    d.line([x0, y0, x1, y1], fill=col, width=3)
    a = math.atan2(y1 - y0, x1 - x0)
    for s in (2.6, -2.6): d.line([x1, y1, x1 - 12 * math.cos(a + s * 0.2), y1 - 12 * math.sin(a + s * 0.2)], fill=col, width=3)
    if lab: d.text(((x0 + x1) / 2 + lx, (y0 + y1) / 2 + ly), lab, font=F(13), fill=col)

box(20, 64, 390, 236, "1. 숨음 (사냥터가 생김)", ["마크 2~3일마다 해가 지면 (붉은 달 X)", "한 명 근처 80~150칸 교외 흙 · 풀밭", "가짜 보급 상자 + 연기 기름통 (멀리서 보임)", "덫 6~10 깔때기 · 절반 곁에 덫 표시", "고기 미끼(감염체용)는 반대편 숲", "사냥꾼 5~7명 가장자리에서 웅크림", "· 근처 나무에 상징 마크"], WHT)
box(450, 64, 400, 236, "2. 몰이 (상자 30칸 안)", ["우두머리 뿔나팔 (멀리서도 들림)", "몰이꾼: 사냥감 뒤 반원 10칸, 깡통 땡땡", "  5칸 안으로 오면 물러섬", "우두머리: 뒤 11칸에서 겨눔 · 창 1번 던짐", "덫꾼: 닫힌 덫을 다시 놓음", "사수: 덫 반대로 달아나면 쏨", "· 상자를 열면 식량 · 생수 (처음 한 번)"], BLU)
box(890, 64, 380, 236, "3. 걸림 → '먹을 거 내놔'", ["발덫: 피해 3 + 3초 못 움직임", "  (덫 우클릭 4번이면 먼저 풀림)", "올가미: 2초 묶임 · 풀린 뒤 5초 느려짐", "전원 3~4칸으로 둘러싸 창을 겨눔", "우두머리가 대화: 식량 · 물의 40~60%", "흥정 1번 (굶주림에 따라 덜 · 더)", "· 빈손이면 침 뱉고 그냥 감"], YEL)
box(1310, 64, 370, 236, "4. 끝", ["내놓음 → 흩어짐 (그날 밤 다시 안 노림)", "놓침(72칸 밖) → 다시 숨음", "해가 뜨면 흩어짐", "상자에서 36칸 · 사람 48칸 멀면 사라짐", "48칸 안에 아무도 없을 때", "  상자 · 덫 · 미끼를 걷어 감", "· 아무것도 떨구지 않음"], DIM)
arrow(410, 180, 448, 180, BLU); arrow(850, 180, 888, 180, YEL); arrow(1270, 180, 1308, 180, GRN, "내놓음", -20, -40)
box(450, 330, 400, 186, "덮침 (보통 갱단 싸움)", ["몰이 60초 실패 · 덫 3개 부숨", "사냥꾼을 때림 · 대화 거부", "대화를 그냥 닫음 · 10칸 넘게 달아남", "→ 분대 전체가 사냥감을 적으로", "· 감염체가 7칸 안이면 그쪽부터"], RED)
box(890, 330, 380, 186, "약점", ["불빛 8칸 안 (손의 횃불 · 랜턴 · 신호탄 ·", "  손전등, 둘레 3칸 불): 움찔 · 물러섬", "  사기 -6 (신호탄 -25)", "총소리 24칸 안 한 발마다 사기 -10", "폭발 -30 · 우두머리 쓰러짐 -50 → 흩어짐"], ORG)
arrow(650, 300, 650, 328, RED); arrow(900, 290, 852, 360, RED, "거부", -50, -10)

# ---- 사냥터 배치 (위에서 본 모습, 1칸 = 9px) — FangMod.build 규칙 그대로
ox, oy, S = 20, 548, 9
d.rounded_rectangle([ox, oy, ox + 660, oy + 670], 10, fill=(30, 40, 30), outline=GRN, width=2)
d.text((ox + 14, oy + 10), "사냥터 배치 (위에서, 1칸 = 9px)", font=F(17, True), fill=GRN)
cx, cy = ox + 330, oy + 360
rnd = random.Random(7)
for _ in range(70):                                                              # 나무
    a, r = rnd.random() * 6.28, 18 + rnd.random() * 18
    x, y = cx + math.cos(a) * r * S, cy + math.sin(a) * r * S
    if ox + 20 < x < ox + 640 and oy + 50 < y < oy + 650: d.ellipse([x - 7, y - 7, x + 7, y + 7], fill=(44, 70, 40))
dirv = 0.0                                                                        # 덫 쪽 = 오른쪽 (플레이어는 왼쪽에서 옴)
for i in range(9):
    dist = 8 + rnd.random() * 12; half = 0.95 + (0.35 - 0.95) * (dist - 8) / 12
    a = dirv + (rnd.random() * 2 - 1) * half
    x, y = cx + math.cos(a) * dist * S, cy + math.sin(a) * dist * S
    bear = rnd.random() < 0.65
    d.rectangle([x - 5, y - 5, x + 5, y + 5], fill=(150, 150, 160) if bear else (150, 120, 80), outline=(20, 20, 20))
    if rnd.random() < 0.5:
        ma = rnd.random() * 6.28; md = 2 + rnd.random() * 2
        mx, my = x + math.cos(ma) * md * S, y + math.sin(ma) * md * S
        d.ellipse([mx - 3, my - 3, mx + 3, my + 3], fill=(226, 214, 186))
for s in (-1, 1):                                                                 # 깔때기 테두리
    pts = [(cx + math.cos(dirv + s * (0.95 + (0.35 - 0.95) * t)) * (8 + 12 * t) * S, cy + math.sin(dirv + s * (0.95 + (0.35 - 0.95) * t)) * (8 + 12 * t) * S) for t in [i / 10 for i in range(11)]]
    d.line(pts, fill=(120, 140, 110), width=1)
d.rectangle([cx - 7, cy - 6, cx + 7, cy + 6], fill=(120, 90, 50), outline=(70, 110, 60), width=2)       # 상자
d.text((cx - 30, cy + 10), "가짜 보급", font=F(12), fill=INK)
d.ellipse([cx - 5, cy - 26, cx + 5, cy - 16], fill=(150, 80, 40)); d.text((cx + 8, cy - 32), "연기 기름통", font=F(12), fill=DIM)
for k in range(5): d.ellipse([cx - 4 - k * 3, cy - 40 - k * 12, cx + 4 + k * 3, cy - 32 - k * 12], outline=(170, 170, 170))
bx, by = cx + math.cos(math.pi + 0.3) * 19 * S, cy + math.sin(math.pi + 0.3) * 19 * S
d.ellipse([bx - 6, by - 6, bx + 6, by + 6], fill=(170, 50, 50)); d.text((bx - 40, by + 8), "고기 미끼 (감염체)", font=F(12), fill=RED)
def man(x, y, col, lab):
    d.ellipse([x - 7, y - 7, x + 7, y + 7], fill=col, outline=(10, 10, 10)); d.text((x + 9, y - 8), lab, font=F(12, True), fill=col)
man(cx + math.cos(math.pi + 0.9) * 20 * S, cy + math.sin(math.pi + 0.9) * 20 * S, YEL, "우두머리")
for i, off in enumerate((-0.8, 0, 0.8)): man(cx + math.cos(math.pi + off) * 24 * S, cy + math.sin(math.pi + off) * 24 * S, BLU, "몰이꾼")
for off in (0.5, -0.5): man(cx + math.cos(off) * 16 * S, cy + math.sin(off) * 16 * S, GRN, "덫꾼")
man(cx + 25 * S, cy, RED, "사수")
d.text((ox + 30, oy + 620), "● 플레이어", font=F(13, True), fill=WHT); px, py = cx - 30 * S, cy - 2
d.ellipse([px - 7, py - 7, px + 7, py + 7], fill=WHT)
arrow(px + 12, py, cx - 70, cy - 2, WHT, "다가옴 → 30칸 안 = 뿔나팔", -110, 14)
arrow(cx - 150, cy + 120, cx + 30, cy + 40, BLU, "몰이: 덫 쪽으로 밂", -40, 10)
d.text((ox + 14, oy + 40), "회색 네모 = 발덫 · 갈색 = 올가미 · 흰 점 = 덫 표시 (끈 매듭 · 뼈)", font=F(13), fill=DIM)

# ---- 실제 모습
x0, y0 = 700, 548
d.text((x0, y0), "실제 모습 (게임 모델 · 관절 동작)", font=F(17, True), fill=INK)
cells = [("숨음 (LURK)", "GANG_FANG_LURK", 40, "trapper_b", "sickle"), ("뿔나팔", "GANG_FANG_HORN", 28, "leader", "spear"),
         ("몰이 깡통 땡", "GANG_FANG_DRIVE", 4, "beater_a", "pitchfork"), ("둘러싸 겨눔", "GANG_FANG_PRESS", 8, "beater_b", "pitchfork"),
         ("창 던지기", "GANG_FANG_THROW", 16, "leader", "spear"), ("덫 다시 놓기", "GANG_FANG_SET_TRAP", 40, "trapper_a", "sickle"),
         ("불빛에 움찔", "GANG_FANG_FLINCH", 12, "beater_a", "pitchfork"), ("사수 (덫 너머)", "GANG_FANG_PRESS", 0, "shooter", "carbine")]
for i, (t, n, tk, k, w) in enumerate(cells):
    p = FA.pic(n, tk, k, w, S=6, Wd=240, H=290)
    x = x0 + (i % 4) * 245; y = y0 + 34 + (i // 4) * 320
    im.paste(p, (x, y), p)
    d.text((x + 120, y + 292), t, font=F(14, True), fill=INK, anchor="mt")
im.save(os.path.join(OUT, "fang_ai_flow.png")); print("ok")

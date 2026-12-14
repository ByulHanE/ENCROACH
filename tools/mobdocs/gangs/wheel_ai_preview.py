# 녹슨 바퀴 AI 단계 미리보기 (12/12): WheelMod.build 와 같은 배치 규칙 — 왼쪽 위: 검문소 확대 · 왼쪽 아래: 감시 구역 · 저격 자리 · 오른쪽: 규칙
import random, sys
from PIL import Image, ImageDraw, ImageFont
FP = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
def f(n): return ImageFont.truetype(FP, n, index=1)
W, H = 2100, 1280
im = Image.new("RGB", (W, H), (24, 26, 30)); d = ImageDraw.Draw(im)
d.text((40, 22), "녹슨 바퀴 — AI 단계: 도로 검문소 (실제 배치 규칙 그대로 · 길 폭 11칸 예시)", font=f(34), fill=(235, 200, 120))
random.seed(int(sys.argv[1]) if len(sys.argv) > 1 else 5)
w = 11; nMin = -((w - 1) // 2); nMax = nMin + w - 1
gap = max(nMin, min(nMax - 1, nMin + (w - 2) // 2 + random.randint(-2, 2)))
# ---- 확대 지도: 가로 = 길 방향 s (오른쪽 = 플레이어 쪽), 세로 = 길 폭 n
S = 30; S0, S1, N0, N1 = -17, 12, nMin - 5, nMax + 5
OX, OY = 60 - S0 * S, 90 - N0 * S
def P(s, n): return OX + s * S, OY + n * S
def box(s, n, col, out=(0, 0, 0)):
    x, y = P(s, n); d.rectangle([x, y, x + S - 1, y + S - 1], fill=col, outline=out)
d.rectangle([*P(S0, N0), *P(S1 + 1, N1 + 1)], fill=(70, 74, 66))                        # 인도 · 땅
d.rectangle([*P(S0, nMin), *P(S1 + 1, nMax + 1)], fill=(30, 31, 35))                     # 길
mid = nMin + w // 2
for s in range(S0, S1, 4): d.rectangle([*P(s, mid), P(s + 2, mid)[0], P(s, mid)[1] + 4], fill=(200, 160, 40))
cars = 0
def car(n0, so, tag):
    global cars
    for s in range(so - 1, so + 2):
        for k in range(6): box(s, n0 + k, (128, 80, 52) if 0 < k < 5 else (96, 58, 40), (50, 34, 26))
    x, y = P(so - 1, n0 + 2); d.text((x + 4, y + 6), "폐차", font=f(20), fill=(245, 225, 200))
    if tag: d.text((x - 4, y + 34), tag, font=f(14), fill=(230, 200, 170))
    cars += 1
def fill(a, b, outerLow):
    L = b - a + 1
    if 3 <= L < 6 and cars < 3: car(b - 5 if outerLow else a, random.randint(-1, 1), "인도로 삐져나옴"); return
    n = a
    while b - n + 1 >= 6 and cars < 3: car(n, random.randint(-1, 1), ""); n += 6
    while n <= b:
        if b - n + 1 >= 2 and random.random() < 0.6:
            for k in range(2): box(0, n + k, (160, 160, 160), (90, 90, 90))
            n += 2; continue
        x, y = P(random.randint(-1, 0), n); d.ellipse([x + 3, y + 3, x + S - 4, y + S - 4], fill=(60, 110, 170), outline=(0, 0, 0)); n += 1
fill(nMin, gap - 1, True); fill(gap + 2, nMax, False)
x, y = P(-1, gap); d.text((x - 50, y + 12), "통로 2칸 →", font=f(18), fill=(255, 255, 255))
def cone(s, n):
    x, y = P(s, n); d.polygon([(x + S // 2, y + 3), (x + 4, y + S - 4), (x + S - 4, y + S - 4)], fill=(240, 120, 30), outline=(0, 0, 0))
cone(3, gap - 1); cone(3, gap + 2)
for i in range(3): cone(5 + random.randint(0, 2), nMin + random.randint(0, w - 1))
sn = gap - 2 if gap - 2 >= nMin else gap + 3
box(4, sn, (150, 110, 70)); x, y = P(4, sn); d.text((x + 34, y + 2), "팻말 '정지·통행료'", font=f(18), fill=(255, 130, 120))
lane = nMin + 1 if abs(nMin + 1 - gap) > abs(nMax - 1 - gap) else nMax - 1
x0, y0 = P(-14, lane - 1); x1, y1 = P(-8, lane + 1)
d.rectangle([x0, y0 + 6, x1, y1 + S - 6], fill=(176, 96, 40), outline=(60, 40, 20), width=3)
d.text((x0 + 10, y0 + 12), "견인차", font=f(20), fill=(25, 20, 15)); d.text((x0 + 10, y0 + 38), "공회전 24칸", font=f(15), fill=(40, 25, 10))
def man(s, n, col, label, dy=-30):
    x, y = P(s, n); d.ellipse([x + 2, y + 2, x + S - 2, y + S - 2], fill=col, outline=(0, 0, 0), width=3)
    if label: d.text((x - 10, y + dy), label, font=f(18), fill=col)
man(3, gap, (255, 210, 80), "우두머리", 32)
for i, n in enumerate([max(nMin, min(nMax, gap - 4)), max(nMin, min(nMax, gap + 5))]): man(-3, n, (235, 120, 90), "총잡이", -30 if i == 0 else 32)
tn = max(nMin, min(nMax, lane + (2 if lane < gap else -2)))
man(-11, tn, (140, 210, 140), "정비공", 32); man(-7, tn, (140, 210, 140), "")
x, y = P(10, gap); d.polygon([(x, y + S // 2), (x + 36, y - 4), (x + 36, y + S + 4)], fill=(120, 200, 255))
d.text((x - 60, y + 40), "플레이어", font=f(18), fill=(120, 200, 255))
d.text(P(S0, N1 + 1.3), f"폐차 {cars}대 · 통로 2칸 하나 · 남는 칸은 콘크리트 방벽(회색) · 기름통(파랑) — 길마다 통로 위치 · 차 앞뒤가 달라짐", font=f(19), fill=(190, 190, 190))
# ---- 감시 구역 · 저격 자리 (작게)
Z = 3.9; CX, CY = 420, 1060
d.text((60, 790), "건너기 감시 구역 · 저격 자리 (위에서, 작게)", font=f(24), fill=(235, 200, 120))
d.rectangle([CX - 70 * Z, CY - w / 2 * Z, CX + 70 * Z, CY + w / 2 * Z], fill=(30, 31, 35))
d.rectangle([CX - 40 * Z, CY - 48 * Z, CX + 40 * Z, CY + 48 * Z], outline=(130, 140, 175), width=2)
d.text((CX - 40 * Z + 6, CY + 48 * Z - 26), "길 따라 ±40칸 · 옆 ±48칸", font=f(16), fill=(150, 160, 195))
d.line([CX, CY - w / 2 * Z - 6, CX, CY + w / 2 * Z + 6], fill=(240, 120, 30), width=4)
d.text((CX + 8, CY + w / 2 * Z + 6), "바리케이드 선", font=f(16), fill=(240, 140, 60))
d.polygon([(CX + 36 * Z, CY), (CX + 36 * Z + 16, CY - 9), (CX + 36 * Z + 16, CY + 9)], fill=(120, 200, 255))
sx, sy = CX - 28 * Z, CY - 38 * Z
d.rectangle([sx - 20, sy - 13, sx + 20, sy + 13], fill=(95, 92, 102), outline=(50, 50, 55), width=2)
d.ellipse([sx - 7, sy - 7, sx + 7, sy + 7], fill=(200, 180, 255), outline=(0, 0, 0), width=2)
for i in range(10):
    a = i / 10; b = a + 0.05
    d.line([sx + (CX - sx) * a, sy + (CY - sy) * a, sx + (CX - sx) * b, sy + (CY - sy) * b], fill=(200, 180, 255), width=2)
d.text((sx + 28, sy - 30), "저격수 (검문소에서 40~60칸)", font=f(17), fill=(200, 180, 255))
d.text((sx + 28, sy - 8), "높고 검문소가 보이는 지붕 · 언덕", font=f(17), fill=(200, 180, 255))
d.text((CX + 44 * Z, CY - 52 * Z), "돌아가기 = 구역 밖으로 크게 돌면\n들킬 일 없음", font=f(18), fill=(150, 230, 150))
d.text((CX + 44 * Z, CY + 10 * Z), "구역 안에서 건너도\n아무도 못 보면 통과", font=f(18), fill=(150, 230, 150))
# ---- 오른쪽: 규칙
X0 = 1180; y = 96
def h(t):
    global y; d.text((X0, y), t, font=f(27), fill=(235, 200, 120)); y += 42
def li(t, col=(225, 225, 225)):
    global y; d.text((X0 + 12, y), t, font=f(21), fill=col); y += 32
h("언제 · 어디")
li("마크 2~3일마다 · 붉은 달엔 안 섬 · 잠식 1단계부터")
li("한 플레이어에게서 120~200칸, 곧은 포장도로 (폭 5~20칸)")
li("하루 뒤 문 닫음 → 48칸 안에 아무도 없을 때 걷어 감")
li("사람이 다 쓰러져도 마찬가지 (NPC 는 아무것도 안 떨굼)")
y += 8; h("통행료 대화 — 우두머리 우클릭")
li("배급표: 가진 것의 20~35% (최소 3장)")
li("물건: 탄약(최소 15발) 또는 식량(최소 2개) — 같은 비율")
li("흥정 1번 — 우두머리 기분(검문소마다) 따라", (255, 220, 150))
li("   · 20~40% 깎아 줌  · 그대로  · 화나서 30% 올림", (255, 220, 150))
li("낸다 → 손짓(WAVE) · 오늘 하루 이 검문소 공짜", (150, 230, 150))
li("못 내 → 신호(SIGNAL) → 검문소 전체가 노림", (255, 130, 120))
li("생각해 볼게 → 그냥 끝")
y += 8; h("건너기 — '보였을 때만' 적대")
li("안 낸 채 바리케이드 선을 넘어가서")
li("· 건너편에서 5초 넘게 누구 눈에 띄면 → 신호", (255, 130, 120))
li("· 눈에 띈 채로 구역을 빠져나가면 → 신호", (255, 130, 120))
li("· 한 번도 안 보이고 빠져나가면 → '눈을 피해 지나갔다'", (150, 230, 150))
li("우두머리에게 말 걸러 건너가는 건 괜찮음 (대화 중엔 멈춤)")
y += 8; h("평소 · 싸움 동작")
li("우두머리: 안 낸 사람이 10칸 안 → 손바닥 내밀어 막음(BLOCK)")
li("총잡이: 차 뒤에서 오가는 사람을 지켜봄")
li("정비공: 견인차 옆 렌치질(FIX) · 사람이 5칸 안이면 멈춤")
li("맞으면 45% 확률로 차 뒤로 숨음(COVER)")
li("저격수: 자리 안 떠남 · 적대한 사람만 · 쏘고 볼트 당기는 동안 다시 겨눔")
im.save(sys.argv[2])

"""사람 NPC 공통 바탕 미리보기 (12/11) — python3 tools/npcbase/preview.py <출력폴더>
감각 범위(시야각 120도 · 어둠 절반 · 발소리) 그림 + /encroach npc info 채팅 모습 + 세력별 성향 평균"""
import os, sys, math
from PIL import Image, ImageDraw, ImageFont
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
FB = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"; FR = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
def F(sz, b=False): return ImageFont.truetype(FB if b else FR, sz, index=1)
BG, PANEL, INK, DIM = (27, 29, 34), (38, 41, 48), (236, 232, 220), (150, 154, 160)
W, H = 1560, 820
im = Image.new("RGB", (W, H), BG); d = ImageDraw.Draw(im, "RGBA")
d.text((18, 12), "사람 NPC 공통 바탕 — 감각 · 기억 · 사기 · 개인 성향", font=F(22, True), fill=INK)
# A. 감각
d.rectangle([20, 56, 620, H - 20], fill=PANEL); d.text((34, 66), "A. 방역군 한 명이 알아채는 범위 (위에서, 1칸 = 7px)", font=F(16, True), fill=INK)
cx, cy, S = 320, 470, 7
def wedge(r, col, a0=-60, a1=60):
    d.pieslice([cx - r * S, cy - r * S, cx + r * S, cy + r * S], -90 + a0, -90 + a1, fill=col)
wedge(32, (90, 170, 255, 50)); wedge(16, (90, 170, 255, 70))
for r, c in ((12, (255, 180, 80)), (6, (255, 220, 120)), (2, (255, 240, 180))):
    d.ellipse([cx - r * S, cy - r * S, cx + r * S, cy + r * S], outline=c + (255,), width=2)
d.ellipse([cx - 2.5 * S, cy - 2.5 * S, cx + 2.5 * S, cy + 2.5 * S], fill=(255, 255, 255, 40))
d.polygon([(cx, cy - 12), (cx - 8, cy + 8), (cx + 8, cy + 8)], fill=(120, 200, 140))
d.text((cx - 10, cy - 32 * S - 26), "앞", font=F(14, True), fill=INK)
d.text((cx + 70, cy - 32 * S + 30), "밝은 곳 32칸 (플레이어)", font=F(14), fill=(140, 190, 255))
d.text((cx + 40, cy - 16 * S + 6), "어두운 곳 16칸", font=F(14), fill=(170, 210, 255))
d.text((cx + 12 * S + 8, cy - 8), "뛰는 발소리 12칸", font=F(13), fill=(255, 180, 80))
d.text((cx - 6 * S - 100, cy - 52), "걷는 발소리 6칸", font=F(13), fill=(255, 220, 120))
d.text((cx - 120, cy + 12 * S + 12), "웅크린 발소리 2칸 · 코앞 2.5칸은 늘 알아챔", font=F(13), fill=(255, 240, 180))
d.text((cx - 280, cy + 30), "뒤쪽 240도는 못 봄", font=F(14), fill=DIM)
y = H - 150
for t in ("· 시야 120도 밖에서 난 발소리 → 그쪽으로 고개를 돌림 → 보이면 식별",
          "· 총소리 · 폭발은 감염체와 같은 거리에서 들림 → 무장 인원은 24칸 안이면 확인하러 감",
          "· 이미 식별한 적은 시야각 없이 계속 따라봄, 놓치면 마지막 자리를 30초 기억",
          "· 판단 0.5초마다 · 엄폐 자리는 찾은 뒤 5초 기억"):
    d.text((34, y), t, font=F(14), fill=DIM); y += 28
# B. npc info
X = 640
d.rectangle([X, 56, X + 520, H - 20], fill=PANEL); d.text((X + 14, 66), "B. /encroach npc info (채팅)", font=F(16, True), fill=INK)
chat = (16, 16, 18)
def line(y, parts):
    x = X + 26
    for t, c in parts:
        d.text((x, y), t, font=F(15), fill=c); x += d.textlength(t, font=F(15))
GR, GO, RE, AQ, DG, GY, WH = (85, 255, 85), (255, 170, 0), (255, 85, 85), (85, 255, 255), (85, 85, 85), (170, 170, 170), (255, 255, 255)
def bar(v, c): n = round(v / 10); return [("■" * n, c), ("■" * (10 - n), DG)]
def block(y0, name, role, morale, base, why, traits, sees, extra, broke=False):
    d.rectangle([X + 16, y0 - 6, X + 504, y0 + 28 * (8 + len(extra)) + 6], fill=chat)
    line(y0, [("── ", WH), (name, WH), ("  " + role, GY)])
    mc = RE if broke else GO if morale < 45 else GR
    line(y0 + 28, [("사기 ", WH)] + bar(morale, mc) + [(f" {morale} / {base}", mc)] + ([("  꺾임", RE)] if broke else []) + [(f"  ({why})", DG)])
    for i, (k, v) in enumerate(zip(("용기  ", "공격성", "규율  ", "협동  ", "탐욕  "), traits)):
        line(y0 + 56 + 28 * i, [("  " + k + " ", WH)] + bar(v, AQ) + [(f" {v}", AQ)])
    line(y0 + 56 + 140, [(sees, GY)])
    for j, e in enumerate(extra): line(y0 + 56 + 168 + 28 * j, [(e, DG)])
block(104, "[방역군]", "soldier", 71, 68, "적을 쓰러뜨림", (72, 48, 88, 79, 12), "나를 보고 있음: 아니요 · 지금 표적: 감염 인간",
      ["  기억: Nedebi — 6초 전, 마지막 자리 212 64 -88"])
block(440, "김민준", "citizen · timid", 14, 46, "가까운 총소리", (17, 9, 34, 52, 41), "나를 보고 있음: 예 · 지금 표적: -",
      ["  들은 소리: 총소리 — 220 65 -80 쪽, 4초 더 살핌"], broke=True)
# C. 성향 평균 · 사기
X2 = 1180
d.rectangle([X2, 56, W - 20, H - 20], fill=PANEL); d.text((X2 + 14, 66), "C. 세력별 성향 평균 (± 12)", font=F(16, True), fill=INK)
rows = [("", "군인", "경찰", "시민", "ACR"), ("용기", 70, 60, 30, 75), ("공격성", 50, 40, 20, 60), ("규율", 85, 75, 30, 90), ("협동", 80, 70, 50, 85), ("탐욕", 15, 20, 40, 10)]
for i, r in enumerate(rows):
    for j, v in enumerate(r):
        d.text((X2 + 20 + j * 70, 104 + i * 30), str(v), font=F(15, i == 0 or j == 0), fill=INK if i == 0 or j == 0 else AQ)
d.text((X2 + 20, 290), "갱단 50 · 75 · 20 · 30 · 80 (3단계에서)", font=F(13), fill=DIM)
d.text((X2 + 20, 312), "시민 용기 · 공격성 · 규율은 예전 성격에서:", font=F(13), fill=DIM)
d.text((X2 + 20, 332), "겁 15/10 · 보통 30/20 · 용감 65/45", font=F(13), fill=DIM)
d.text((X2 + 20, 352), "다혈질 55/85 · 겁에 질림 8/5 · 무장 60/50", font=F(13), fill=DIM)
d.text((X2 + 14, 392), "사기 (평소 = 40 + 용기 × 0.4)", font=F(16, True), fill=INK)
mor = [("동료 쓰러짐", "−12", RE), ("분대장 쓰러짐", "−30", RE), ("맞음 (피해 1당)", "−2.5", RE), ("포위 (8칸 3명↑)", "−3/초", RE), ("적이 2배 넘음", "−1.5/초", RE),
       ("가까운 총소리 (시민)", "−6", RE), ("적을 쓰러뜨림", "+10", GR), ("수적 우위", "+0.6/초", GR), ("엄폐 뒤", "+0.4/초", GR), ("조용함", "평소 값으로", GR)]
for i, (a, b, c) in enumerate(mor):
    d.text((X2 + 20, 426 + i * 25), a, font=F(14), fill=INK); d.text((X2 + 230, 426 + i * 25), b, font=F(14, True), fill=c)
d.text((X2 + 20, 690), "떨어지는 폭 × (1.5 − 용기/100)", font=F(13), fill=DIM)
d.text((X2 + 20, 712), "20 아래 = 꺾임: 군인은 적을 보며 엄폐로", font=F(13), fill=GO)
d.text((X2 + 20, 732), "물러나 사격(퍼짐 ×1.3) · 시민은 도망", font=F(13), fill=GO)
d.text((X2 + 20, 760), "규율 낮으면 연사가 길고 탄이 퍼짐", font=F(13), fill=DIM)
im.save(os.path.join(OUT, "npc_base_preview.png")); print("ok")

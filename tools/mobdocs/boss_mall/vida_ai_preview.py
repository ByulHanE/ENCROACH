"""보스 '비다' AI 그림 (12/13 · AI 단계): 헬멧 시야 (위에서 본 부채꼴) + 싸움 흐름. python3 -I vida_ai_preview.py <출력 png>"""
import os, sys, math
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..', 'gangs'))
import ash_teeth_design as A
from PIL import Image, ImageDraw
W, H = 1900, 1090; BG = (33, 35, 41); INK = (232, 232, 236); SUB = (165, 170, 178)
im = Image.new('RGB', (W, H), BG); d = ImageDraw.Draw(im); F = A.font
d.text((24, 16), "보스 '비다' AI — 헬멧 시야 · 경계 · 싸움 흐름 (업데이트 138 · 앉아 쏴 · 데스슬라이딩 · 수류탄 각폭)", font=F(26), fill=(240, 220, 160))
# ① 시야 부채꼴 (위에서)
cx, cy, S = 470, 560, 1.25
d.text((40, 70), '① 헬멧 눈 틈 시야 (위에서 본 그림 · 고개 방향 = 위)', font=F(19), fill=INK)
def wedge(r, a0, a1, col):
    d.pieslice((cx - r * S, cy - r * S, cx + r * S, cy + r * S), -90 + a0, -90 + a1, fill=col)
for r, alpha in ((300, 0), (100, 1)):
    pass
wedge(150, -60, -30, (120, 100, 50)); wedge(150, 30, 60, (120, 100, 50))
wedge(300, -30, 30, (86, 64, 46)); wedge(100, -30, 30, (150, 96, 60)); wedge(50, -60, -30, (190, 150, 70)); wedge(50, 30, 60, (190, 150, 70))
wedge(300, -30, 30, None) if False else None
for r in (100, 300):
    d.arc((cx - r * S, cy - r * S, cx + r * S, cy + r * S), -150, -30, fill=(200, 200, 205), width=1)
d.ellipse((cx - 9, cy - 9, cx + 9, cy + 9), fill=(20, 20, 20), outline=(230, 230, 230), width=2)
d.line((cx, cy, cx, cy - 40), fill=(240, 220, 160), width=3)
for ang in (-60, -30, 30, 60):
    a = math.radians(ang - 90); d.line((cx, cy, cx + math.cos(a) * 300 * S, cy + math.sin(a) * 300 * S), fill=(120, 120, 128), width=1)
    d.text((cx + math.cos(a) * 310 * S - 14, cy + math.sin(a) * 310 * S - 12), '%+d°' % ang, font=F(14), fill=SUB)
d.text((cx + 8, cy - 100 * S - 22), '평소 100칸', font=F(15), fill=INK); d.text((cx + 8, cy - 300 * S - 4), '경계 300칸', font=F(15), fill=INK)
d.text((cx - 70, cy + 22), '비다 (고개 ↑)', font=F(15), fill=INK)
for i, (c, t) in enumerate((((150, 96, 60), '정면 좌우 30° 안: 거리 그대로 (평소 100 · 경계 300)'), ((190, 150, 70), '30~60°: 거리 절반 (평소 50 · 경계 150)'),
                            ((33, 35, 41), '60° 밖 (옆 · 뒤): 못 봄 — 맞거나 총소리가 나면 그쪽으로 고개를 돌림'))):
    y = 760 + i * 30; d.rectangle((60, y, 82, y + 18), fill=c, outline=(200, 200, 205)); d.text((92, y - 2), t, font=F(16, False), fill=INK)
for i, t in enumerate(('어두우면 (밝기 8 미만) 40 % 로 줄어듦 → 평소 40 · 경계 120칸', '위아래로는 줄이지 않음 — 위층 · 아래층 · 계단의 적도 정면이면 그대로 봄 (고개 85°)',
                       '블록에 가리면 못 봄 · 유리 · 철창 너머는 봄 · 바로 곁 2칸은 시야각과 상관없이 느낌')):
    d.text((60, 860 + i * 30), '· ' + t, font=F(16, False), fill=SUB)
# ② 흐름
d.text((980, 70), '② 싸움 흐름 (0.5초마다 판단)', font=F(19), fill=INK)
def box(x, y, w, h, t, sub='', col=(58, 62, 72)):
    d.rounded_rectangle((x, y, x + w, y + h), 10, fill=col, outline=(150, 154, 162), width=2)
    d.text((x + 14, y + 10), t, font=F(18), fill=INK)
    for j, s in enumerate(sub.split('\n') if sub else []): d.text((x + 14, y + 40 + j * 22), s, font=F(14, False), fill=SUB)
def arrow(x0, y0, x1, y1, t=''):
    d.line((x0, y0, x1, y1), fill=(200, 200, 205), width=3); a = math.atan2(y1 - y0, x1 - x0)
    d.polygon([(x1, y1), (x1 - 14 * math.cos(a - 0.4), y1 - 14 * math.sin(a - 0.4)), (x1 - 14 * math.cos(a + 0.4), y1 - 14 * math.sin(a + 0.4))], fill=(200, 200, 205))
    if t: d.text(((x0 + x1) / 2 + 8, (y0 + y1) / 2 - 10) if x0 == x1 else ((x0 + x1) / 2 - 22, (y0 + y1) / 2 - (24 if x1 > x0 else -6)), t, font=F(13, False), fill=(240, 220, 160))
box(980, 110, 400, 92, '평소', '서서 둘러봄 · 12~20초마다 어깨 풀기\n시야 100칸')
box(1440, 110, 420, 92, '경계 (60초)', '적을 봄 · 맞음 · 총소리 / 폭발을 들음\n시야 300칸 · 소리 · 맞은 쪽으로 고개')
arrow(1380, 156, 1440, 156)
box(980, 270, 420, 150, '달려듦 (사격 거리 40칸 밖)', '쏘지 않고 곧장 달려옴 (0.34) + 고함\n50칸 밖에서 와서 40칸에 들면 → 데스슬라이딩\n(앉으며 ≈3.5칸 미끄러지며 정조준 사격)\n→ 그대로 앉아 쏴', (70, 52, 46))
box(1440, 270, 420, 150, '앉아 쏴 (40칸 안 · 주 사격)', '오른 무릎 꿇고 정조준 8~15발씩\n끊는 틈 0.3~0.6초 · 몸이 낮아짐\n45칸 · 안 보인 지 1.5초까지 앉은 채 버팀\n재장전도 앉은 채', (70, 52, 46))
arrow(1650, 202, 1650, 270, '보이면'); arrow(1400, 329, 1440, 329, '40칸'); arrow(1440, 360, 1400, 360, '45칸 밖')
box(980, 450, 420, 96, '재장전 4.2초', '60발을 다 쏘면 그 자리에서 (숨지 않음)\n앉아 있으면 앉은 채로', (52, 60, 72))
arrow(1190, 420, 1190, 450, '60발 다 씀')
box(1440, 450, 420, 96, '놓침', '마지막 본 · 들은 곳으로 감 → 좌우로 크게 둘러봄 (10초)\n20초 동안 못 보면 잊음 (경계는 남음)', (52, 60, 72))
arrow(1650, 420, 1650, 450, '안 보임')
box(980, 610, 880, 96, '쓰러짐 — 부위 체력 890 (머리 70 · 흉부 210 · 복부 170 · 팔 각 100 · 다리 각 120)',
    '머리 · 흉부 0 → 무릎 꿇고 앞으로 엎어짐 · 둘레 128칸 플레이어에게 \'보스 처치\' 알림 · 아무것도 안 떨굼\n팔 0 → 총 다루기 어려움 · 다리 0 → 느려짐 (잠식 부위 시스템) · 도망 · 엄폐 · 항복 · 분노 단계 없음', (66, 40, 40))
for i, t in enumerate(('적 = 둘레의 모두 — 플레이어(서바이벌) · 다른 사람 NPC (까마귀 우편만 빼고) · 감염체 / 다른 NPC 도 비다를 적으로 봄',
                       '시험: /summon encroach:boss_vida · /encroach vida pose low (= 싸움 AI) · rushfire · rush · aim', '      /encroach vida act shrug · reload · slide · nade · fall',
                       '고함 소리 = 음성 파일 vida_shout 자리만 (파일을 주면 넣음) · 몰 안을 거니는 길 · 등장 자리는 대형몰 건물 단계',
                       '길 찾기: 문을 열고 지나감 · 불 · 용암 · 위험 블록 피함 · 막히면 좌우 4~6칸으로 돌아 들어감',
                       '데스슬라이딩은 미끄러질 4칸이 비었을 때만 (사물 · 낭떠러지 · 물 · 다른 몸 없음) · 머리 위 이름표 없음')):
    d.text((980, 740 + i * 32), '· ' + t, font=F(15, False), fill=SUB)
box(980, 950, 880, 120, '수류탄 각폭 (15~22초에 한 번 · 8~30칸)',
    '총을 등에 멤 → 수류탄 꺼내 핀 뽑음 → 1.2초 잡고 기다림 → 던짐 → 총 다시 듦 (3.8초 · 앉아 있으면 앉은 채)\n'
    '숨은 상대 (1~10초 못 봄): 엄폐물 위 머리 높이에서 공중 폭발 · 보이면 1초마다 12 % → 머리 바로 앞 공중 55 % / 발밑 땅 45 %\n'
    '날아가는 시간 = 남은 신관 · 포물선이 천장 · 벽에 걸리면 낮게 · 그래도 걸리면 안 던짐 · 피해 7칸 안 (가까울수록 큼 · 가려지면 줄어듦)', (70, 52, 46))
im.save(sys.argv[1]); print('ok')

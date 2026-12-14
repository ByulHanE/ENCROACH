"""사제 파이프 샷건 2단계: SBW 수제 산탄총(homemade_shotgun) 학습 정리 그림."""
import sys, glob
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_top, V_front, V_persp
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
S = '/tmp/sbw_jar/x/assets/superbwarfare'
G = f'{S}/geo/homemade_shotgun.geo.json'; T = f'{S}/textures/item/homemade_shotgun.png'
H = ('Righthand', 'Lefthand', 'camera'); BG = (232, 228, 216); bg = BG + (255,)
img = Image.new('RGB', (1900, 1720), BG); d = ImageDraw.Draw(img)
d.text((30, 18), '사제 파이프 샷건 — Superb Warfare(SBW) "수제 산탄총" 학습 정리 (2단계)', font=FT, fill=(25, 25, 25))
d.text((30, 66), '원작: Superb Warfare 0.8.9.2 homemade_shotgun (Atsuishio · Roki27 · Light_Quanta 외, GPL-3.0)', font=F, fill=(70, 70, 70))
def put(im, x, y, t): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
put(render(G, T, V_right(), W=900, H=300, hide=H, bg=bg)[0], 20, 100, '① 오른쪽 면 (앞 = 오른쪽)')
put(render(G, T, V_top(), W=900, H=300, hide=H, bg=bg)[0], 960, 100, '② 위 (관 두 개 나란히)')
put(render(G, T, V_persp(-35, 18), W=900, H=340, hide=H, bg=bg)[0], 20, 450, '③ 입체 (앞)')
put(render(G, T, V_persp(140, 22), W=600, H=340, hide=H, bg=bg)[0], 960, 450, '④ 입체 (뒤 — 마개 · 전선)')
put(render(G, T, V_front(), W=300, H=340, hide=H, bg=bg)[0], 1580, 450, '⑤ 총구')
x0, y0 = 30, 850
rows = [('⑥ 구조 (뼈) — 큐브 122개, 텍스처 128px(64 선언), 길이 11.3 칸 단위 (권총만 함 → 잠식 ×1.2 = 약 27cm 예정)',
         ['· homemade_shotgun = 나무 판(몸통) + 권총 손잡이 + 검은 관 2개(guan2 왼쪽 · guan3 오른쪽) + 뒤 육각 마개(gai2 · gai3)',
          '· jiaodai(group7~12) = 관을 판에 감아 묶은 테이프 6줄 · 뒤쪽 빨강 · 초록 선 = 점화 전선 · 판 아래 빨간 점 2개 = 방아쇠 단추',
          '· stick → gunzi = 관 사이에 끼워 둔 막대(꽂을대) · Lefthand 가 막대에 붙어 있음 · ammo1(shell1) · ammo2(shell2) = 관마다 탄 하나',
          '· 손: 오른손 = 권총 손잡이, 왼손 = 판 앞 아래 받침']),
        ('⑦ 동작 (SBW) — 총구로 넣는 전장식 (앞에서 탄을 넣고 막대로 다져 넣음)',
         ['· 대기 · 달리기 · 재장전 둘 (꺼내기 · 사격 · 살펴보기 없음 → 잠식이 새로 만듦)',
          '· 빈 재장전 4.2초: 총구를 위로 40~55° 세움 → 0.3 빈 탄(껍데기) 버림 → 0.4~0.9 왼손이 새 탄을 아래에서 가져와 총구에 넣음',
          '   → 1.4~1.8 관 사이 막대를 뽑아 → 2.0~2.2 왼쪽 관에 3번 다짐 → 2.3~2.7 오른쪽 관에 3번 다짐 → 막대 제자리 → 총 내림',
          '· 한 발 남은 재장전 3.3초: 같은 순서로 탄 하나만 넣고 한 관만 다짐']),
        ('⑧ 발사 · 수치 (SBW 데이터)',
         ['· 탄 2발(관 하나에 한 발) · 한 번에 산탄 12알 · 한 알 피해 5 · 머리 ×1.5 · 퍼짐 4 · 분당 600(두 발을 빠르게) · 탄속 15',
          '· 재장전: 한 발 남음 66틱(3.3초) · 빈 상태 83틱(4.15초) · 탄: SBW 산탄 · 소리 거리 16 · 무게 1',
          '· 내구도 24 (SBW 는 쏠수록 닳아 24발쯤 쓰면 망가짐) · SBW 제작법: 철관 2 + 부싯돌과 부시 + 나무판 4 + 레드스톤',
          '· 소리: 발사 1인칭 0.9초 · 3인칭 2.3초 · 먼 거리 2.5초 · 아주 먼 3.2초 · 재장전 3.4초 / 빈 재장전 3.9초 (모두 SBW 것 사용 예정)']),
        ('⑨ 잠식으로 옮기는 계획 (TaCZ)',
         ['· 뼈: 판 · 손잡이 · 관 · 테이프 = gun_and_righthand / 막대(꽂을대) + 왼손 = mag_and_lefthand / 탄 = magazine · bullet_in_mag',
          '· 탄약: TaCZ 12게이지(tacz:12g) · 산탄 12알 · TaCZ 종류 shotgun · 3인칭은 권총 자세(총이 작아서)',
          '· 다르게 하는 점(아주 조금): 테이프 색 조금 · 관 끝 녹 · 손잡이 나무색 · 크기 ×1.2'])]
for title, lines in rows:
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    for i, t in enumerate(lines): d.text((x0, y0 + 40 + i * 30), t, font=F, fill=(50, 50, 50))
    y0 += 60 + 30 * len(lines) + 16
img.save('/mnt/user-data/outputs/사제샷건_분석_SBW.png'); print('ok', y0)

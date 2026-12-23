"""M79 2단계: SBW M79 학습 정리 그림 (모델 · 열린 모습 · 재장전 흐름 · 수치)."""
import sys, glob
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_top, V_persp
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
G = '/tmp/sbw_jar/x/assets/superbwarfare/geo/m79.geo.json'; T = '/tmp/sbw_jar/x/assets/superbwarfare/textures/item/m_79.png'
H = ('Righthand', 'Lefthand', 'camera'); BG = (232, 228, 216)
img = Image.new('RGB', (1900, 1480), BG); d = ImageDraw.Draw(img)
d.text((30, 18), 'M79 유탄발사기 — Superb Warfare(SBW) M79 학습 정리 (2단계)', font=FT, fill=(25, 25, 25))
d.text((30, 66), '원작: Superb Warfare 0.8.9.2 (Atsuishio · Roki27 · Light_Quanta 외, GPL-3.0)', font=F, fill=(70, 70, 70))
def put(im, x, y, t): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
bg = BG + (255,)
put(render(G, T, V_right(), W=900, H=260, hide=H, bg=bg)[0], 20, 100, '① 오른쪽 면 (닫힘)')
put(render(G, T, V_left(), W=900, H=260, hide=H, bg=bg)[0], 960, 100, '② 왼쪽 면')
put(render(G, T, V_persp(-35, 18), W=900, H=360, hide=H, bg=bg)[0], 20, 410, '③ 입체')
op = {'main': {'rot': [-65, 0, 0]}, 'switch': {'rot': [0, -47.5, 0]}, 'head': {'scale': [0, 0, 0]}, 'bullet': {'pos': [0, 0, 9.15]}}
put(render(G, T, V_persp(-55, 15), W=900, H=360, hide=H, pose=op, bg=bg)[0], 960, 410, '④ 재장전 중 (걸쇠 돌림 → 개머리 쪽이 65° 꺾임 · 빈 탄피가 뒤로)')
x0, y0 = 30, 830
d.text((x0, y0), '⑤ 구조 (뼈)', font=FL, fill=(30, 30, 30))
rows = ['· 253 큐브, 텍스처 256px (모델은 64로 선언), 길이 30.8 칸 단위 (실물 73cm → 잠식 크기로 ×1.2 예정)',
        '· qian (앞): 8각 총열 · 사다리 가늠자(접이식) · 앞 가늠쇠 · 나무 앞손잡이 · 탄(bullet = head 탄두 + body 탄피)',
        '· main (뒤): 나무 개머리 · 고무 개머리판 · 방아쇠 · 방아쇠울 · 걸쇠(switch, 위) · 안전 단추(button)',
        '· 꺾임 축: main 피벗 (총열 뒤끝) — 재장전 때 main 이 X −65° (1인칭에서는 총열을 손에 쥔 채 개머리 쪽이 떨어지는 모습)']
for i, t in enumerate(rows): d.text((x0, y0 + 40 + i * 30), t, font=F, fill=(50, 50, 50))
y1 = y0 + 180
d.text((x0, y1), '⑥ 동작 (SBW)', font=FL, fill=(30, 30, 30))
rows = ['· 대기 2.0초 · 꺼내기 1.0초 (왼쪽 아래에서 올라옴) · 사격 0.1초 (총 흔들림만, 반동은 화면) · 달리기',
        '· 재장전 3.25초: 0.2 걸쇠 −47.5° → 0.38~0.58 꺾임 −65° → 0.33 탄두 사라짐(빈 탄피) → 0.4~0.58 빈 탄피 뒤로 빠짐',
        '   → 1.35 새 탄 나타남 → 1.5~1.8 새 탄을 밀어 넣음 → 2.3~2.45 닫음 → 2.475 걸쇠 제자리 (손 · 총 흔들림 함께)']
for i, t in enumerate(rows): d.text((x0, y1 + 40 + i * 30), t, font=F, fill=(50, 50, 50))
y2 = y1 + 150
d.text((x0, y2), '⑦ 수치 · 소리', font=FL, fill=(30, 30, 30))
rows = ['· SBW: 직격 100 · 폭발 80 (반경 5) · 머리 ×2 · 탄속 3.75 (곡사, 중력) · 분당 180 · 1발 · 재장전 64틱(3.2초) · 퍼짐 3.5 · 무게 4 · 탄 40mm 유탄',
        '· 소리: 발사 1인칭 2.1초 · 3인칭 1.6초 · 먼 거리 2.5초 · 아주 먼 거리 3.4초 · 재장전 3.0초',
        '· 참고 TaCZ M320: 탄 tacz:40mm · 피해 10 + 폭발 50 (반경 6) · 탄속 60 · 중력 0.15 · 재장전 3초 · 폭발 설정에 블록 부수기(destroy_block) 있음',
        '· 잠식 구현 계획: TaCZ 기본 폭발 탄 기능 + TaCZ 40mm 유탄 (TaCZ 탄약 제작대에서 만듦) → 새 엔티티 없이 가볍게']
for i, t in enumerate(rows): d.text((x0, y2 + 40 + i * 30), t, font=F, fill=(50, 50, 50))
img.save('/mnt/user-data/outputs/M79_분석_SBW.png'); print('ok')

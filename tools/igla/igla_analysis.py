"""IGLA 2단계: SBW 9K38 이글라 학습 정리 그림."""
import sys, glob
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
from render import render, V_right, V_left, V_persp
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
F = ImageFont.truetype(FP[0], 19); FL = ImageFont.truetype(FB, 26); FT = ImageFont.truetype(FB, 36)
S = '/tmp/sbw_jar/x/assets/superbwarfare'
G = f'{S}/geo/igla_9k38.geo.json'; T = f'{S}/textures/item/igla_9k38.png'
H = ('Righthand', 'Lefthand', 'camera'); BG = (232, 228, 216); bg = BG + (255,)
img = Image.new('RGB', (1900, 1560), BG); d = ImageDraw.Draw(img)
d.text((30, 18), '9K38 이글라 (휴대용 대공 미사일) — Superb Warfare(SBW) 학습 정리 (2단계)', font=FT, fill=(25, 25, 25))
d.text((30, 66), '원작: Superb Warfare 0.8.9.2 (Atsuishio · Roki27 · Light_Quanta 외, GPL-3.0)', font=F, fill=(70, 70, 70))
def put(im, x, y, t): d.text((x, y), t, font=FL, fill=(30, 30, 30)); img.paste(im.convert('RGB'), (x, y + 36))
put(render(G, T, V_right(), W=900, H=250, hide=H, bg=bg)[0], 20, 100, '① 오른쪽 면 (앞 = 오른쪽)')
put(render(G, T, V_left(), W=900, H=250, hide=H, bg=bg)[0], 960, 100, '② 왼쪽 면 (조준경 쪽)')
put(render(G, T, V_persp(-35, 18), W=900, H=340, hide=H, bg=bg)[0], 20, 400, '③ 입체')
sc = Image.open(f'{S}/textures/overlay/igla_9k38/igla_scope.png').convert('RGBA').resize((340, 340))
b = Image.new('RGBA', (340, 340), (120, 150, 170, 255)); b.alpha_composite(sc)
put(b, 960, 400, '④ 조준 화면 그림 (igla_scope.png)')
x0, y0 = 30, 800
rows = [('⑤ 구조 (뼈)', ['· 133 큐브, 텍스처 128px, 길이 56 칸 단위 (실물 약 1.7m → 잠식 크기로 ×1.5 예정)',
                     '· 9k333 (전체, X −5° 기울어짐) — main(발사관) · deco(띠 · 고리 장식) · head(앞 끝 탐색기 머리) · scp(왼쪽 위 조준경)',
                     '· bone21 = 아래 손잡이 뭉치(그립스톡: 방아쇠 손잡이 + 큰 상자) · 앞쪽 아래 원통 = 전지 · 냉각 장치(BCU)',
                     '· 손: 오른손 = 그립스톡 손잡이, 왼손 = 앞 머리 쪽 (head 의 자식)']),
        ('⑥ 동작 (SBW)', ['· 대기 · 재장전 4.5초만 있음 (꺼내기 · 사격 · 살펴보기 없음 → 잠식이 새로 만듦)',
                         '· 재장전: 1.05 앞 머리(+왼손) 내려감 → 1.3~1.65 발사관을 굴려 왼쪽 아래로 빼냄(−138°) → 2.35~2.85 새 관 올려 끼움',
                         '   → 2.8~3.3 앞 머리 다시 끼움 → 3.65 왼손 제자리']),
        ('⑦ 발사 · 잠금 · 수치', ['· 잠금: 조준을 유지하면(HoldZoom) 1.5초(30틱) 뒤 잠김 · 시야 20° · 384칸 · 공중 대상만(땅에서 16칸 이상 높이)',
                                '· 피해: 직격 260 · 폭발 90 (반경 6) · 머리 ×2 · 1발 · 재장전 88틱(4.4초) · 퍼짐 5 · 무게 8 · 기본 확대 2.5배',
                                '· 탄: 중형 대공 미사일 (미사일 모델 · 텍스처 따로 있음) · 미사일 수명 300틱',
                                '· 소리: 발사 1인칭 · 3인칭 2.1초 · 먼 거리 3.3초 · 잠그는 중 2.0초 · 잠김 0.1초 · 재장전 4.4초'])]
for title, lines in rows:
    d.text((x0, y0), title, font=FL, fill=(30, 30, 30))
    for i, t in enumerate(lines): d.text((x0, y0 + 40 + i * 30), t, font=F, fill=(50, 50, 50))
    y0 += 60 + 30 * len(lines) + 20
img.save('/mnt/user-data/outputs/이글라_분석_SBW.png'); print('ok')

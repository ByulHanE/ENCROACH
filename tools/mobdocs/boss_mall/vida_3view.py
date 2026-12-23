"""보스 '비다' 3면도 (프롬프트 단계) — 사용자 원본 스킨 그대로 + 보스 헬멧 B (보스_헬멧_2종 · 파일로만 있는 것, 모드엔 안 넣음).
python3 -I vida_3view.py <헬멧 폴더(보스_헬멧_2종)> <출력 png>"""
import os, sys, types, glob
HERE = os.path.dirname(os.path.abspath(__file__))
G = os.path.join(HERE, '..', 'gangs'); sys.path.insert(0, G)
import ash_teeth_design as A, vg_render3d as R3
from PIL import Image, ImageDraw
HB = sys.argv[1]; OUT = sys.argv[2]
# 헬멧 만들기 스크립트를 그대로 불러 씀 (src = 원본 폴더)
src = open(os.path.join(HB, '만들기', 'boss_helmet.py'), encoding='utf-8').read().split("if __name__")[0]
src = src.replace('sys.path.insert(0, os.path.join(HERE, "../gangs"))', '')
BH = types.ModuleType('boss_helmet'); BH.__dict__['__file__'] = os.path.join(HB, '만들기', 'boss_helmet.py'); exec(compile(src, 'boss_helmet', 'exec'), BH.__dict__)
BH.HERE = HB; os.makedirs(os.path.join(HB, 'src'), exist_ok=True)
img_h, removed, vx, uv, atlas = BH.build('b', os.path.join('..', '원본', 'helmet_b_src.png'))
helmet = BH.parts_for_preview(vx, uv, atlas)
skin = Image.open(os.path.join(HERE, 'src', 'boss_skin_src.png')).convert('RGBA')
ex = []
for f, t, (u, v), (w, h, d), inf in A.PARTS:
    if inf and (u, v) == (32, 0): continue                                    # 머리 겉 층(모자층)은 헬멧이 덮음
    f2 = tuple(a - inf for a in f); t2 = tuple(b + inf for b in t)
    ex.append((f2, t2, lambda W, H, face, R, u=u, v=v, w=w, h=h, d=d: A.uvface(skin, u, v, w, h, d, face).convert('RGBA')))
BG = (104, 108, 116); INK = (20, 20, 24)
views = [(0, 0, '정면'), (-90, 0, '오른쪽 옆'), (180, 0, '뒤'), (-35, 16, '비스듬히')]
W, H = 420, 640
im = Image.new('RGB', (W * 4 + 40, H + 330), BG); d = ImageDraw.Draw(im)
d.text((20, 14), "보스 '비다' (Vida) — 3면도 · 원본 스킨 그대로 + 보스 헬멧 B (플레이어와 같은 크기 · 1.8칸)", font=A.font(26), fill=INK)
d.text((20, 52), '검은 트레이닝복(옆 회색 두 줄) · 회색 운동화 · 맨손 / 헬멧 B: 검은 바탕 · 회색 세로 줄 · 가로 눈 틈 — 끝까지 안 벗겨짐 · 이마 흉터는 헬멧 속 (스킨엔 남김)', font=A.font(17, False), fill=INK)
for i, (yw, pt, t) in enumerate(views):
    pic = R3.render(helmet, yaw=yw, pitch=pt, S=17, center=(0, 6, 0), size=(W, H), extra=ex)
    im.paste(pic, (20 + i * W, 84), pic)
    d.text((20 + i * W + W // 2, 84 + H - 8), t, font=A.font(18), fill=INK, anchor='mb')
# 무기: RPK-16 (업데이트 131 의 실제 모델 그림)
gp = '/mnt/user-data/outputs/RPK16_3면도.png'
if os.path.exists(gp):
    g = Image.open(gp).convert('RGB').crop((40, 1280, 1960, 1960)); g = g.resize((g.width * 230 // g.height, 230))
    im.paste(g, (20, H + 90)); d.text((20 + g.width + 24, H + 110), '무기: RPK-16 경기관총 (업데이트 131)', font=A.font(20), fill=INK)
    for k, s in enumerate(['5.45mm · 60발 6L31 4열 탄창 · 긴 총열 · 작은 소염기', '기본 조준경 OKP-7 · 연발 / 단발 · 700발/분',
                           '달려오면서 길게 끊어 쏨 (8~15발) · 가까우면 서서 견착 사격', '탄창이 비면 그 자리에서 재장전 (숨지 않음)']):
        d.text((20 + g.width + 24, H + 146 + k * 30), s, font=A.font(17, False), fill=INK)
im.save(OUT); print('ok', OUT, len(helmet), removed)

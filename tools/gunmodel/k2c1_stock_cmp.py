"""K2C1 개머리 — 실총 · 토이스타 · 아카데미 사진 12장 ↔ 새 모델."""
import sys, json
sys.path.insert(0, '/home/claude/encroach/tools/gunmodel')
exec(open('/home/claude/encroach/tools/gunmodel/k2c1_rs_academy.py').read().split('labels = ')[0])
from PIL import Image, ImageDraw
from render import V_top
labels = json.load(open('/tmp/k2fb/stk/labels.json'))
img = Image.new('RGB', (1640, 1560), (232, 228, 216)); d = ImageDraw.Draw(img)
d.text((30, 16), 'K2C1 개머리판 — 실물 사진 12장 기준으로 다시 만듦', font=FT, fill=(25, 25, 25))
d.text((30, 58), '부위별 두께 · 단면: 위 덮개 3.5cm(위가 둥근 관 모양) · 엉덩이판 쪽 4.0cm · 고무 어깨받침 4.3cm · 아래 버팀대 · 창 · 조절 레버 1.7cm(얇게) · 앞 아래 조절 걸쇠 · 멜빵 구멍 2 · 레버 톱니', font=FS, fill=(60, 60, 60))
for k in range(12):
    im = Image.open(f'/tmp/k2fb/stk/{k:02d}.png'); im.thumbnail((258, 190))
    x = 30 + (k % 6) * 266; y = 90 + (k // 6) * 222
    c = Image.new('RGB', (258, 190), (40, 40, 40)); c.paste(im, ((258 - im.width) // 2, (190 - im.height) // 2)); img.paste(c, (x, y))
    d.text((x, y + 192), f'{k + 1}. {labels[k]}', font=FS, fill=(30, 30, 30))
y = 545; d.text((30, y), '같은 방향 비교 (왼쪽 = 사진, 오른쪽 = 새 모델 — 모양이 잘 보이게 밝게 그림)', font=F, fill=(30, 30, 30))
pairs = [(1, V_left(), 22, 9.0, -4.5, None, '왼쪽 옆'), (2, V_right(), 22, 9.0, -4.5, None, '오른쪽 옆'),
         (10, V_persp(-25, 40), 24, 8.0, -4.0, None, '위 비스듬'), (4, V_persp(125, 12), 30, 3.0, -4.5, None, '엉덩이판 뒤 비스듬'),
         (9, V_persp(-30, 20), 16, 22.0, -3.0, {'stock': {'rot': [0, -178, 0]}}, '오른쪽으로 접음'), (0, V_persp(-35, 18), 22, 9.0, -4.5, None, '비스듬')]
for k, (ri, view, sc, X, dy, pose, t) in enumerate(pairs):
    x = 30 + (k % 2) * 800; yy = y + 40 + (k // 2) * 322
    im = Image.open(f'/tmp/k2fb/stk/{ri:02d}.png'); im.thumbnail((380, 280))
    c = Image.new('RGB', (380, 280), (40, 40, 40)); c.paste(im, ((380 - im.width) // 2, (280 - im.height) // 2)); img.paste(c, (x, yy))
    from PIL import ImageEnhance
    mi = render(G, T, view, W=380, H=280, scale=sc, center=view @ gp(X, dy, 0), hide=HIDE, bg=BG, light=(0.3, 0.8, 0.5), pose=pose)[0].convert('RGB')
    img.paste(ImageEnhance.Brightness(mi).enhance(1.9), (x + 390, yy)); d.text((x, yy + 284), t, font=FS, fill=(30, 30, 30))
img.save('/mnt/user-data/outputs/K2C1_개머리판_실물비교.png'); print('ok')

"""이글라 조준 화면 미리보기 (게임 그리기 방식 그대로: 조준경 min(W,H)*1.5, 틀 24px)."""
import sys
from PIL import Image, ImageDraw, ImageFont
G = 'src/main/resources/assets/encroach/textures/gui/'
SC = Image.open(G + 'igla/scope.png').convert('RGBA')
FR = {k: Image.open(G + f'javelin/{k}.png').convert('RGBA').resize((24 * 2, 24 * 2), Image.NEAREST) for k in ['frame', 'frame_target', 'frame_lock']}
FP = '/usr/share/fonts/truetype/noto/NotoSansCJK-Bold.ttc'
try: F = ImageFont.truetype(FP, 28)
except Exception: F = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 18)
K = 2   # GUI 배율 2 (1280×720 화면)
W, H = 640 * K, 360 * K
def scene():
    im = Image.new('RGBA', (W, H)); d = ImageDraw.Draw(im)
    for y in range(H):
        u = y / H; d.line([(0, y), (W, y)], fill=(int(120 + 60 * u), int(160 + 50 * u), int(205 + 30 * u)))
    d.polygon([(x * K, y * K) for x, y in [(0, 240), (120, 222), (260, 232), (400, 215), (640, 230), (640, 360), (0, 360)]], fill=(70, 88, 60))
    for cx, cy in [(150, 90), (470, 70), (330, 120)]: d.ellipse([(cx - 50) * K, (cy - 12) * K, (cx + 50) * K, (cy + 12) * K], fill=(235, 238, 242))
    return im
def flyer(d, x, y, s=1.0):   # 날아다니는 감염체 실루엣
    d.polygon([(x - 26 * s, y), (x, y - 6 * s), (x + 26 * s, y), (x, y + 4 * s)], fill=(60, 30, 34)); d.rectangle([x - 6 * s, y - 5 * s, x + 6 * s, y + 5 * s], fill=(90, 26, 30))
def walker(d, x, y, k=2):
    d.rectangle([x - 4 * k, y - 18 * k, x + 4 * k, y], fill=(52, 60, 46)); d.rectangle([x - 4 * k, y - 24 * k, x + 4 * k, y - 18 * k], fill=(90, 110, 80))
def panel(state, label):
    im = scene(); d = ImageDraw.Draw(im)
    targets = [(308 * K, 158 * K), (352 * K, 196 * K)]
    flyer(d, *targets[0], 1.2 * K); flyer(d, *targets[1], 0.8 * K)
    walker(d, 285 * K, 228 * K)          # 땅 위 대상: 틀 없음 (날아다니는 대상만)
    S = int(min(W, H) * 1.5); sc = SC.resize((S, S), Image.BILINEAR)
    im.alpha_composite(sc, ((W - S) // 2, (H - S) // 2))
    main = {'cand': 'frame', 'seek': 'frame_target', 'lock': 'frame_lock'}[state]
    im.alpha_composite(FR[main], (targets[0][0] - 24, targets[0][1] - 24))
    im.alpha_composite(FR['frame'], (targets[1][0] - 24, targets[1][1] - 24))
    d = ImageDraw.Draw(im); d.rectangle([0, 0, W, 44], fill=(20, 22, 24)); d.text((14, 6), label, font=F, fill=(236, 236, 236))
    return im.convert('RGB')
ps = [panel('cand', '① 조준 — 날아다니는 대상에 흰 틀 (땅 위 대상은 틀 없음)'),
      panel('seek', '② 조준 유지 1.5초 — 잠그는 중 (호박색 틀 + 삐삐 소리)'),
      panel('lock', '③ 잠김 — LOCK 틀 + 연속음, 이때만 발사됨')]
out = Image.new('RGB', (W, H * 3 + 8), (20, 22, 24))
for i, p in enumerate(ps): out.paste(p, (0, i * (H + 4)))
out.save(sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/이글라_조준화면.png'); print('ok')

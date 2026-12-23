"""사제 파이프 샷건 — 툴팁 내구도 줄 · 부서질 때 알림 미리보기 (마크 툴팁 모양 흉내)."""
import glob
from PIL import Image, ImageDraw, ImageFont
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); F = ImageFont.truetype(FP[0], 22); FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0], 24)
W, H = 1500, 560
img = Image.new('RGB', (W, H), (52, 60, 48)); d = ImageDraw.Draw(img)
slot = Image.open('src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/textures/gun/slot/pipe_shotgun.png').convert('RGBA').resize((96, 96), Image.NEAREST)
def tip(x, y, left, col, title):
    lines = [('사제 파이프 샷건', (255, 255, 255)), ('쇠관 두 개를 나무판에 테이프로 묶은 사제 산탄총 …', (170, 170, 170)),
             ('탄약: 12게이지  ·  2 / 2', (170, 170, 170)), (f'내구도 {left} / 24', col)]
    w = 560; h = 30 + 34 * len(lines)
    d.rectangle([x, y, x + w, y + h], fill=(16, 2, 16)); d.rectangle([x + 3, y + 3, x + w - 3, y + h - 3], outline=(80, 0, 160), width=3)
    for i, (t, c) in enumerate(lines): d.text((x + 16, y + 14 + i * 34), t, font=F, fill=c)
    d.text((x, y - 36), title, font=FB, fill=(235, 235, 220))
img.paste(slot, (40, 70), slot)
tip(160, 70, 24, (170, 170, 170), '새 총 (회색)')
tip(760, 70, 10, (255, 255, 85), '절반 아래 (노랑)')
tip(160, 330, 4, (255, 85, 85), '4분의 1 아래 (빨강)')
d.text((760, 300), '다 닳으면 (액션바, 깨지는 소리 · 조각)', font=FB, fill=(235, 235, 220))
d.rectangle([760, 340, 1440, 400], fill=(30, 34, 28))
tw = d.textbbox((0, 0), '사제 파이프 샷건이 버티지 못하고 부서졌다', font=F)[2]
d.text((1100 - tw // 2, 355), '사제 파이프 샷건이 버티지 못하고 부서졌다', font=F, fill=(255, 85, 85))
d.text((40, 500), '내구도 24 = 24발 쏘면 부서짐 (설정 encroach-common.toml [tacz] pipeShotgunDurability)', font=F, fill=(200, 200, 190))
img.save('/mnt/user-data/outputs/사제샷건_내구도_미리보기.png'); print('ok')

"""재블린 CLU 화면 미리보기 (요구 #269) — JavelinClient.render 와 같은 배치: 높이 1.35배 정사각 화면 · 양옆 검게 · 켜진 단추 · 대상 틀 24."""
import glob
from PIL import Image, ImageDraw, ImageFont
import jav_clu_preview as P0
FP = glob.glob('/usr/share/fonts/**/*CJK*', recursive=True); FB = [f for f in FP if 'Bold' in f][0]
T = '/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/javelin/'
W, H = 1280, 720; GS = 2                                    # GUI 배율 2 (GUI 640×360)
def tex(n): return Image.open(T + n + '.png').convert('RGBA')
def clu(st):
    im, (tx, ty, half) = P0.world(); im = im.convert('RGBA')
    S = int(min(W, H) * 1.35); x0 = (W - S) // 2; y0 = (H - S) // 2
    lay = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    def put(n):
        t = tex(n).resize((S, S), Image.LANCZOS); c = Image.new('RGBA', (W, H), (0, 0, 0, 0)); c.paste(t, (x0, y0)); return c
    im = Image.alpha_composite(im, put('hud'))
    im = Image.alpha_composite(im, put('dir' if st.get('dir') else 'top'))
    im = Image.alpha_composite(im, put('missile_ok' if st.get('ready', True) else 'missile_no'))
    if st.get('seek') or st.get('lock'): im = Image.alpha_composite(im, put('seek'))
    d = ImageDraw.Draw(im); d.rectangle([0, 0, x0, H], fill=(0, 0, 0)); d.rectangle([x0 + S, 0, W, H], fill=(0, 0, 0))
    fr = 'frame_lock' if st.get('lock') else 'frame_target' if st.get('seek') else 'frame'
    if st.get('target', True):
        f = tex(fr).resize((24 * GS, 24 * GS), Image.NEAREST); im.alpha_composite(f, (tx - 12 * GS, ty - 12 * GS))
    if st.get('extra'):
        f = tex('frame').resize((24 * GS, 24 * GS), Image.NEAREST); im.alpha_composite(f, (520 - 12 * GS, 300 - 12 * GS))
    return im.convert('RGB')
shots = [('① 새 관 (앞 덮개 씌움) — 미사일 단추 빨강, 대상에 흰 틀', {'ready': False}),
         ('② 사격 키 누르고 있음 — 잠그는 중: 호박색 틀 + 삼각형, SEEK 깜빡', {'seek': True, 'extra': True}),
         ('③ 잠김 — LOCK 틀, SEEK 켜짐 → 키를 떼면 발사', {'lock': True}),
         ('④ 다이렉트 모드 (사격 방식 전환 키) — DIR 켜짐', {'dir': True})]
FTT = ImageFont.truetype(FB, 26); FL = ImageFont.truetype(FB, 20)
O = Image.new('RGB', (1280 * 2 + 30, (720 + 50) * 2 + 110), (232, 228, 216)); d = ImageDraw.Draw(O)
d.text((20, 14), '재블린 조준 화면 (새로) — Superb Warfare 재블린 화면(GPL-3.0)을 바탕으로 아주 조금만 바꿈', font=FTT, fill=(25, 25, 25))
d.text((20, 52), '바꾼 점: NFOW→NFOV 글자 · 창 줄무늬 간격 · 십자선 색 · 녹색 단추 색 조금 · 잠금 틀 호박색', font=FL, fill=(70, 70, 70))
for i, (lab, st) in enumerate(shots):
    x = 10 + (i % 2) * 1290; y = 100 + (i // 2) * 770
    d.text((x + 6, y), lab, font=FL, fill=(30, 30, 30)); O.paste(clu(st), (x, y + 36))
O.save('/mnt/user-data/outputs/재블린_조준화면_새로.png'); print(O.size)

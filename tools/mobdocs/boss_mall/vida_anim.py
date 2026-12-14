"""보스 '비다' 애니메이션 미리보기 (12/13) — 동작 · 자세는 gangs/gang_anim.py (GANG_VIDA_* · vida_low/rush/rushfire/aim, Java 표도 거기서).
원본 스킨 + 헬멧 B + RPK-16(미리보기용 단순 상자). python3 -I vida_anim.py <헬멧 폴더> <출력 폴더>"""
import os, sys, types, math
HERE = os.path.dirname(os.path.abspath(__file__)); GD = os.path.join(HERE, '..', 'gangs'); sys.path.insert(0, GD)
import gang_anim as G, ash_teeth_design as A
from PIL import Image, ImageDraw
HB, OUT = sys.argv[1], sys.argv[2]; os.makedirs(OUT, exist_ok=True)
src = open(os.path.join(HB, '만들기', 'boss_helmet.py'), encoding='utf-8').read().split("if __name__")[0].replace('sys.path.insert(0, os.path.join(HERE, "../gangs"))', '')
BH = types.ModuleType('bh'); BH.__dict__['__file__'] = os.path.join(HB, '만들기', 'x.py'); exec(compile(src, 'bh', 'exec'), BH.__dict__); BH.HERE = HB
_, _, vx, uv, atlas = BH.build('b', os.path.join('..', '원본', 'helmet_b_src.png'))
GEAR = []
for name, bone, f, t, fn in BH.parts_for_preview(vx, uv, atlas):
    w, h, d = (abs(t[i] - f[i]) for i in range(3))
    GEAR.append(('head', f, t, {k: fn(1, 1, k, None) for k in ('front', 'back', 'right', 'left', 'top', 'bottom')}))
SKIN = Image.open(os.path.join(HERE, 'src', 'boss_skin_src.png')).convert('RGBA')
_bb = G.body_boxes
G.body_boxes = lambda skin: [b for b in _bb(skin) if not (b[0] == 'head' and b[3] == 0.5)]     # 모자층은 헬멧이 덮음
def pic(b, yaw=-35, S=7, W=250, H=290, left=None):
    w, bk = ('rpk16', None) if left is None else left            # left = (오른손 무기, 등) — 수류탄 동작
    return G.render(b, SKIN, GEAR, w, view_yaw=yaw, S=S, W=W, H=H, back=bk)
def act(n, t, base='vida_low', age=None): return G.sample(n, t, G.stance(base, 0, 0, t if age is None else age))
def st(state, t, moving, la=0.55): return G.stance(state, t * 0.9 if moving else 0, la if moving else 0, t)
F = A.font
def sheet(rows, title, fname, cw=230, ch=280):
    cols = max(len(r[1]) for r in rows)
    im = Image.new('RGB', (cw * cols + 190, (ch + 28) * len(rows) + 54), (33, 35, 41)); d = ImageDraw.Draw(im)
    d.text((12, 12), title, font=F(20), fill=(240, 220, 160))
    for r, (lab, cells) in enumerate(rows):
        y = 50 + r * (ch + 28)
        for j, line in enumerate(lab.split('\n')): d.text((12, y + ch // 2 - 24 + j * 22), line, font=F(16 if j == 0 else 12, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170))
        for c, cell in enumerate(cells):
            tag, b, yaw = cell[:3]; lh = cell[3] if len(cell) > 3 else None
            x = 190 + c * cw; p_ = pic(b, yaw, W=cw, H=ch, left=lh); im.paste(p_, (x, y + 18), p_); d.text((x + 8, y), tag, font=F(13), fill=(200, 200, 205))
    im.save(os.path.join(OUT, fname))
L = lambda n: G.ACTIONS[n][0]
def cells(n, ticks, base='vida_low', yaw=-35):
    mk = G.ACTIONS[n][2]
    return [('%d틱%s' % (t, ' ●' if t == mk else ''), act(n, t, base), yaw) for t in ticks]
sheet([('대기 · 어깨 풀기\n12~20초마다 (46틱)', cells('GANG_VIDA_SHRUG', [0, 8, 16, 24, 32, 40])),
       ('걷기\n총을 허리 아래로', [('%d틱' % t, st('vida_low', t, True), -35) for t in (0, 3, 6, 9, 12, 15)]),
       ('달려듦\n숙여서 총을 허리에 붙이고 뜀', [('%d틱' % t, st('vida_rush', t, True, 0.85), -60) for t in (0, 3, 6, 9, 12, 15)]),
       ('앉아 쏴 (주 사격)\n오른 무릎 꿇고 정조준 (40칸 안)', [('%d틱' % t, st('vida_kneel', t, False), y) for t, y in ((0, -55), (4, -55), (8, -90), (12, -90), (16, -20), (20, 0))])],
      "보스 '비다' 애니메이션 ① — 대기 · 걷기 · 달려듦 · 앉아 쏴 (주 사격) (RPK-16 은 미리보기용 단순 상자)", 'vida_anim_1_stances.png')
sheet([('재장전 (84틱 = 4.2초)\n숨지 않고 선 채로 · ● 장전 끝', cells('GANG_VIDA_RELOAD', [0, 8, 14, 22, 30, 46, 54, 58])),
       ('재장전 (이어서)\n총 아래로 돌아 장전 손잡이', cells('GANG_VIDA_RELOAD', [62, 66, 70, 78, 84], yaw=-120)),
       ('데스슬라이딩 (26틱)\n40칸에서 미끄러지며 정조준 → 앉아 쏴', [('%d틱%s' % (t, ' ●' if t == 6 else ''), act('GANG_VIDA_SLIDE', t, 'vida_slide' if t < 22 else 'vida_kneel'), -75) for t in (0, 3, 6, 9, 12, 17, 22, 26)]),
       ('쓰러짐 (죽음)\n무릎 → 앞으로 엎어짐 (20틱 안)', cells('GANG_VIDA_FALL', [0, 4, 9, 12, 15, 19], yaw=-80))],
      "보스 '비다' 애니메이션 ② — 재장전 · 데스슬라이딩 · 쓰러짐", 'vida_anim_2_actions.png')
def nh(t): return ('rpk16', None) if t < 9 or t >= 64 else ('grenade' if 18 <= t < 54 else 'none', 'rpk16')   # 손 · 등
NT = [0, 5, 9, 17, 20, 24, 27, 32, 44, 54, 58, 62, 68, 76]
nd = lambda base, yaw: [('%d틱%s' % (t, ' ●' if t in (9, 26, 27, 54, 64) else ''), act('GANG_VIDA_NADE', t, base), yaw, nh(t)) for t in NT]
sheet([('수류탄 각폭 — 앉아서 (76틱)\n총을 등에 9● → 꺼냄 → 핀 27● → 쿠킹 → 던짐 54● → 총 다시 듦', nd('vida_kneel', -55)),
       ('수류탄 각폭 — 앉아서 (옆)\n왼쪽에서 봄 · 왼손으로 위로 던짐', nd('vida_kneel', 150)),
       ('수류탄 각폭 — 서서 (76틱)\n쫓다 멈춰 던질 때', nd('vida_low', -40))],
      "보스 '비다' 애니메이션 ③ — 수류탄 각폭 (수류탄은 미리보기용 단순 상자 · 게임에선 M67)", 'vida_anim_3_nade.png')
def corpse_sheet():
    rows = [('쓰러짐 → 시체 (12/13)\n21틱에 그 자리 · 그 방향 시체로 바뀜', [(lb, act('GANG_VIDA_FALL', t), -80) for t, lb in ((0, '0틱'), (9, '9틱'), (15, '15틱'), (19, '19틱'), (22, '시체 (22틱 자세)'))]),
            ('시체 — 여러 방향에서\n엎어진 그대로 · 헬멧 · 총 쥔 채\n10분 뒤 사라짐', [(lb, act('GANG_VIDA_FALL', 22), y) for y, lb in ((-90, '옆'), (-35, '앞 비스듬히'), (-145, '뒤 비스듬히'), (0, '앞 (머리 쪽)'), (180, '뒤 (발 쪽)'))])]
    cw, ch, Wr = 380, 250, 760
    im = Image.new('RGB', (cw * 5 + 200, (ch + 28) * len(rows) + 54), (33, 35, 41)); d = ImageDraw.Draw(im)
    d.text((12, 12), "보스 '비다' ④ — 쓰러짐 → 시체 (쓰러진 모습 · 위치 그대로 남음)", font=F(20), fill=(240, 220, 160))
    for r, (lab, cells_) in enumerate(rows):
        y = 50 + r * (ch + 28)
        for j, line in enumerate(lab.split('\n')): d.text((12, y + ch // 2 - 24 + j * 22), line, font=F(16 if j == 0 else 12, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170))
        for c, (tag, bb, yaw) in enumerate(cells_):
            x = 200 + c * cw
            p_ = G.render(bb, SKIN, GEAR, 'rpk16', view_yaw=yaw, S=6, W=Wr, H=ch + 40)
            bx = p_.getbbox() or (0, 0, Wr, ch)
            cx = (bx[0] + bx[2]) // 2; p_ = p_.crop((cx - cw // 2, 40, cx + cw // 2, ch + 40))
            im.paste(p_, (x, y + 18), p_); d.text((x + 8, y), tag, font=F(13), fill=(200, 200, 205))
    im.save(os.path.join(OUT, 'vida_anim_4_corpse.png'))
corpse_sheet()
fr = []
def frame(b, label, yaw=-40, left=None):
    p_ = pic(b, yaw, S=8, W=300, H=330, left=left); bg = Image.new('RGB', p_.size, (33, 35, 41)); bg.paste(p_, (0, 0), p_)
    ImageDraw.Draw(bg).text((8, 6), label, font=F(14), fill=(220, 220, 225)); fr.append(bg.convert('P', palette=Image.ADAPTIVE))
for t in range(0, 46, 2): frame(act('GANG_VIDA_SHRUG', t), '어깨 풀기')
for t in range(0, 30): frame(st('vida_low', t, True), '걷기')
for t in range(0, 30): frame(st('vida_rush', t, True, 0.85), '달려듦', -60)
for t in range(0, 24): frame(st('vida_kneel', t, False), '앉아 쏴', -55)
for t in range(0, 85, 2): frame(act('GANG_VIDA_RELOAD', t), '재장전', -70)
for t in range(0, 27): frame(act('GANG_VIDA_SLIDE', t, 'vida_slide' if t < 22 else 'vida_kneel'), '데스슬라이딩 → 앉아 쏴', -75)
for t in range(0, 20): frame(st('vida_kneel', t, False), '앉아 쏴', -75)
for t in range(0, 77): frame(act('GANG_VIDA_NADE', t, 'vida_kneel'), '수류탄 각폭 (앉아서)', -60, nh(t))
for t in range(0, 77, 2): frame(act('GANG_VIDA_NADE', t), '수류탄 각폭 (서서)', 140, nh(t))
for t in range(0, 21): frame(act('GANG_VIDA_FALL', t), '쓰러짐', -80)
fr[0].save(os.path.join(OUT, 'vida_anim.gif'), save_all=True, append_images=fr[1:], duration=60, loop=0)
print('ok', len(fr))

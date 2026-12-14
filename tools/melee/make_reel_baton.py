"""곤봉 4종 1인칭 동작 미리보기 GIF (5단계). 종류마다 하위 프로세스로 프레임을 만든 뒤 한 GIF 로 합침.
  python3 make_reel_baton.py            → /mnt/user-data/outputs/곤봉4종_1인칭동작.gif"""
import os, sys, subprocess, glob, json
HERE = os.path.dirname(os.path.abspath(__file__))
NAMES = {'wood_club': '나무 곤봉', 'pipe_club': '쇠파이프 곤봉', 'riot_baton': '진압봉', 'expandable_baton': '삼단봉'}
SEQ = {'wood_club': [('draw', '꺼내기', None), ('static_idle', '대기 (한 손)', 0.4), ('melee_1', '왼쪽 ① 오른쪽 위 → 내려치기 (0.20초 맞음)', None),
                     ('melee_2', '왼쪽 ② 되받아 치기', None), ('melee_1', '왼쪽 ① (연타)', None), ('melee_2', '왼쪽 ② (연타)', None),
                     ('melee_3', '오른쪽 — 끌어당겼다 찌르고 밀쳐내기 (0.35초 맞음)', None), ('run', '달리기', 1.2),
                     ('inspect', '살펴보기 (3.0초)', None), ('put_away', '넣기', None)],
       'pipe_club': [('draw', '꺼내기', None), ('melee_1', '왼쪽 ① (0.25초 맞음 · 조금 느림)', None), ('melee_2', '왼쪽 ②', None), ('melee_3', '오른쪽 찌르기', None)],
       'riot_baton': [('draw', '꺼내기', None), ('melee_1', '왼쪽 ① (가장 빠름)', None), ('melee_2', '왼쪽 ②', None), ('melee_3', '오른쪽 찌르기', None)],
       'expandable_baton': [('draw', '꺼내기 — 휘두르며 철컥 펼침', None), ('static_idle', '대기', 0.4), ('melee_1', '왼쪽 ①', None), ('melee_2', '왼쪽 ②', None),
                            ('put_away', '넣기 — 끝을 툭 쳐 접고 허리로', None)]}
WORK = r'''
import os, sys, json; sys.path.insert(0, '.')
from preview_melee import *
import anim_baton as AP
A = {f().name: f for f in AP.ALL()}
FB = ImageFont.truetype([f for f in FP if 'Bold' in f][0], 22)
class Add:
    def __init__(s, base, a): s.b = base; s.a = a; s.length = a.length; s.name = a.name
    def pose_at(s, t, prev=None):
        p = s.b.pose_at(0)
        for bn, v in s.a.pose_at(t).items():
            if bn in ('righthand', 'lefthand'): continue
            for k, x in v.items():
                if k in ('rot', 'pos'): p.setdefault(bn, {})[k] = list(np.asarray(p.get(bn, {}).get(k, [0, 0, 0])) + np.asarray(x))
        return p
seq = json.loads(os.environ['SEQ']); title = os.environ['TITLE']; out = os.environ['OUTDIR']; os.makedirs(out, exist_ok=True)
step = 1 / 15; n_all = 0
for name, label, dur in seq:
    a = A[name]()
    if name in ('run', 'idle'): a = Add(A['static_idle'](), a)
    total = dur if dur else a.length; n = int(round(total / step))
    for i in range(n + 1):
        t = (i * step) % a.length if dur and name != 'static_idle' else (0 if dur else min(a.length, i * step))
        im = frame(a, t, 640, 360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((12, 5), f'{title} · {label}', font=FB, fill=(236, 236, 236))
        im.save(f'{out}/{n_all:04d}.png'); n_all += 1
print(n_all)
'''
frames = []
from PIL import Image
for k, seq in SEQ.items():
    od = f'/tmp/reel_{k}'; [os.remove(f) for f in glob.glob(f'{od}/*.png')]
    env = dict(os.environ, BATON=k, MELEE_TMP=f'/tmp/bt_pv_{k}', MELEE_GEO=f'/tmp/{k}/{k}_geo.json', MELEE_TEX=f'/tmp/{k}/{k}_uv.png',
               SEQ=json.dumps(seq, ensure_ascii=False), TITLE=NAMES[k], OUTDIR=od)
    subprocess.run([sys.executable, '-c', WORK], env=env, cwd=HERE, check=True)
    frames += [Image.open(f).quantize(128) for f in sorted(glob.glob(f'{od}/*.png'))]
out = sys.argv[1] if len(sys.argv) > 1 else '/mnt/user-data/outputs/곤봉4종_1인칭동작.gif'
frames[0].save(out, save_all=True, append_images=frames[1:], duration=int(1000 / 15), loop=0)
print(len(frames), out)

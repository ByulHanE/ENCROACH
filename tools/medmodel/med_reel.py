"""의료품 동작 확인 영상 (요구 #304 ⑤): 왼쪽 1인칭(꺼내기 → 사용 → 넣기) + 오른쪽 3인칭 관절 동작(같은 시각) + 합성 소리.
python3 med_reel.py <id>  → /tmp/med6/reel_<id>.mp4 (소리 포함) · .gif"""
import sys, os, json, subprocess, wave
ID = sys.argv[1]
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
os.environ['MELEE_TMP'] = '/tmp/med6/pvx_' + ID
os.environ['MELEE_GEO'] = f'{A}/geo_models/consumable/{ID}_geo.json'; os.environ['MELEE_TEX'] = f'{A}/textures/consumable/{ID}_uv.png'
HERE = os.path.dirname(os.path.abspath(__file__))
sys.argv = [sys.argv[0], ID]
sys.path.insert(0, '/home/claude/encroach/tools/melee'); sys.path.insert(0, HERE)
import numpy as np
import preview_melee as P
import med_anim as M
import med_tp as TP
import gunpose as GP
import jav_tp_preview as JP
from PIL import Image, ImageDraw, ImageFont

KO = {'aseptic_bandage': '무균 붕대', 'army_bandage': '군용 붕대', 'tourniquet': '회전식 지혈대', 'hemostatic': '지혈 과립 주입기', 'splint': '고정 부목', 'alu_splint': '알루미늄 부목'}
FPS = 15
an = M.build()
L_USE, kfn = TP.ITEMS[ID]; KEYS = kfn(L_USE)
seq = [('draw', an['draw'].length, '꺼내기'), ('use', an['use'].length, '사용'), ('put_away', an['put_away'].length, '넣기')]
FB = ImageFont.truetype([f for f in P.FP if 'Bold' in f][0], 20) if hasattr(P, 'FP') else JP.font(20)


def tp_pose(name, t):
    if name != 'use': return TP.V(**TP.START)
    v = GP.sample(KEYS, t * 20)
    w = GP.smooth(t * 20 / 4)                     # 게임과 같이 4틱 동안 섞여 들어옴
    return GP.lerp(TP.V(**TP.START), v, w)


def tp_img(v, W=300, H=360, yaw=-35, pitch=10):
    Lr, root, err = GP.build(v); wR, wP = GP.fk(Lr, root)
    Q = []
    def box(j, x0, y0, z0, x1, y1, z1, col):
        R, Pp, r0 = wR[GP.J[j]], wP[GP.J[j]], GP.REST[GP.J[j]]
        c = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], float)
        w = (c - r0) @ R.T + Pp
        for a, b, cc, dd, n in [(0, 1, 3, 2, (-1, 0, 0)), (4, 5, 7, 6, (1, 0, 0)), (0, 1, 5, 4, (0, -1, 0)), (2, 3, 7, 6, (0, 1, 0)), (0, 2, 6, 4, (0, 0, -1)), (1, 3, 7, 5, (0, 0, 1))]:
            Q.append((w[[a, b, cc, dd]], col, R @ np.array(n, float)))
    for bx in JP.BOXES: box(*bx)
    for (x0, y0), (x1, y1), col in JP.FACE: box('Head', x0, y0, -4.05, x1, y1, -4.0, col)
    hx = -6.0                                        # 오른손에 든 물건 (색 상자, 손 앞쪽)
    box('Hand_R', hx - 1.1, 10.6, -3.4, hx + 1.1, 12.6, -1.4, TP.COLOR[ID])
    Vm = JP.view_mat(yaw, pitch)
    return JP.draw(Q, np.zeros((2, 2, 4), np.uint8), Vm, W, H, 13.0, Vm @ np.array([0, 9.0, 0]))


frames, t0, sounds = [], 0.0, []
for name, Ln, label in seq:
    a = an[name]
    for k, s in a.sounds.items() if hasattr(a, 'sounds') else []:
        sounds.append((t0 + float(k), s.rsplit('/', 1)[1]))
    n = int(round(Ln * FPS))
    for i in range(n):
        t = i / FPS
        fp = P.frame(a, t, W=560, H=360).convert('RGB')
        tp = tp_img(tp_pose(name, t))
        im = Image.new('RGB', (560 + 300, 400), (20, 22, 24)); im.paste(fp, (0, 40)); im.paste(tp, (560, 40))
        d = ImageDraw.Draw(im)
        d.text((12, 9), f'{KO[ID]} · {label}  {t:.2f}s', font=FB, fill=(236, 236, 236))
        d.text((572, 9), '3인칭 (관절)', font=FB, fill=(200, 200, 200))
        frames.append(im)
    t0 += Ln
total = t0 + 0.3
# 소리 트랙
SR = 44100; track = np.zeros(int(SR * total))
for at, nm in sounds:
    w = f'/tmp/med6/snd_{ID}_{nm}.wav'
    if not os.path.exists(w): continue
    with wave.open(w) as f: x = np.frombuffer(f.readframes(f.getnframes()), np.int16).astype(float) / 32767
    i = int(at * SR); m = min(len(x), len(track) - i)
    if m > 0: track[i:i + m] += x[:m] * 0.8
track /= max(1.0, np.abs(track).max() / 0.95)
wv = f'/tmp/med6/reel_{ID}.wav'
with wave.open(wv, 'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((track * 32767).astype(np.int16).tobytes())
fd = f'/tmp/med6/reel_{ID}'; os.makedirs(fd, exist_ok=True)
for i, im in enumerate(frames): im.save(f'{fd}/{i:04d}.png')
out = f'/tmp/med6/reel_{ID}.mp4'
subprocess.run(['ffmpeg', '-v', 'error', '-y', '-framerate', str(FPS), '-i', f'{fd}/%04d.png', '-i', wv, '-c:v', 'libx264', '-preset', 'veryfast', '-pix_fmt', 'yuv420p', '-c:a', 'aac', '-shortest', out], check=True)
g = [im.resize((430, 200)).quantize(96) for im in frames[::2]]
g[0].save(f'/tmp/med6/reel_{ID}.gif', save_all=True, append_images=g[1:], duration=int(2000 / FPS), loop=0)
print(ID, len(frames), 'frames', len(sounds), 'sounds', out)

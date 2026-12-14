"""근접무기 1인칭 확인 영상 (소리 포함): python3 m12_reel.py <id> → /tmp/m12chk/reel_<id>.mp4
꺼내기 → 대기 → 왼쪽 ① → 왼쪽 ② → 오른쪽 → 살펴보기 → 넣기."""
import sys, os, wave, subprocess
ID = sys.argv[1]
A = '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun'
os.environ.update(MELEE_TMP=f'/tmp/m12chk/rv_{ID}', MELEE_GEO=f'{A}/geo_models/melee/{ID}_geo.json', MELEE_TEX=f'{A}/textures/melee/{ID}_uv.png')
sys.argv = [sys.argv[0], ID, '/dev/null']
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
import preview_melee as P
import m12_anim as M
import m12_spec as SP
from PIL import Image, ImageDraw, ImageFont
FB = ImageFont.truetype([f for f in P.FP if 'Bold' in f][0], 22)
S = SP.get(ID); FPS = 15
fns = {f().name: f for f in M.ALL()}
RL = {'melee_3': 'right'}
seq = [('draw', '꺼내기'), ('static_idle', '대기'), ('melee_1', '왼쪽 ①'), ('melee_2', '왼쪽 ②'), ('static_idle', '대기'),
       ('melee_3', '오른쪽 (누르고 있다 놓아 던짐)' if ID == 'wood_spear' else '오른쪽'), ('inspect', '살펴보기'), ('put_away', '넣기')]
frames, sounds, t0 = [], [], 0.0
fd = f'/tmp/m12chk/reel_{ID}'; os.makedirs(fd, exist_ok=True)
for name, label in seq:
    a = fns[name](); Ln = 0.5 if name == 'static_idle' else a.length
    for k, v in a.sounds.items(): sounds.append((t0 + float(k), v.rsplit('/', 1)[1]))
    for i in range(int(round(Ln * FPS))):
        t = min(a.length, i / FPS) if name != 'static_idle' else 0
        im = P.frame(a, t, W=640, H=360).convert('RGB'); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 640, 34], fill=(20, 22, 24)); d.text((10, 4), f"{S['ko']} · {label}", font=FB, fill=(236, 236, 236))
        im.save(f'{fd}/{len(frames):04d}.png'); frames.append(1)
    t0 += Ln
SR = 44100; tr = np.zeros(int(SR * (t0 + 0.4)))
for at, nm in sounds:
    w = f'/tmp/m12chk/snd_{ID}_{nm}.wav'
    if not os.path.exists(w): continue
    with wave.open(w) as f: x = np.frombuffer(f.readframes(f.getnframes()), np.int16).astype(float) / 32767
    i = int(at * SR); m = min(len(x), len(tr) - i)
    if m > 0: tr[i:i + m] += x[:m] * 0.8
tr /= max(1.0, np.abs(tr).max() / 0.95)
wv = f'/tmp/m12chk/reel_{ID}.wav'
with wave.open(wv, 'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((tr * 32767).astype(np.int16).tobytes())
subprocess.run(['ffmpeg', '-v', 'error', '-y', '-framerate', str(FPS), '-i', f'{fd}/%04d.png', '-i', wv, '-c:v', 'libx264', '-preset', 'veryfast',
                '-pix_fmt', 'yuv420p', '-c:a', 'aac', '-ar', '44100', '-shortest', f'/tmp/m12chk/reel_{ID}.mp4'], check=True)
print(ID, len(frames), len(sounds))

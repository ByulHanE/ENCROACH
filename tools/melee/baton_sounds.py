"""곤봉 4종 소리 — 소방도끼 소리 도구 그대로.  python3 baton_sounds.py <kind> <out_dir> — 잠식이 직접 합성 (다른 게임 · 모드 소리 안 씀). 휘두름(바람 소리) · 테이프 · 나무 두드림.
결과: 총기 팩 tacz_sounds/melee/wood_plank/*.ogg → 동작에서 'encroach_gun:melee/wood_plank/<이름>' 으로 부름."""
import os, sys, subprocess, wave
import numpy as np
SR = 44100
KIND = sys.argv[1] if len(sys.argv) > 2 else 'wood_club'
OUT = sys.argv[-1] if len(sys.argv) > 1 else f'/tmp/{KIND}_snd'; os.makedirs(OUT, exist_ok=True)
os.makedirs(OUT, exist_ok=True); rng = np.random.default_rng(306)
def lp(x, a):     # 한 극 저역 통과 (a 가 시간에 따라 바뀔 수 있음)
    y = np.zeros_like(x); s = 0.0; a = np.broadcast_to(a, x.shape)
    for i in range(len(x)): s += a[i] * (x[i] - s); y[i] = s
    return y
def hp(x, a): return x - lp(x, a)
def env(n, att, dec_shape=2.0):
    t = np.linspace(0, 1, n); e = np.minimum(1, t / max(att, 1e-4)); e *= (1 - t) ** dec_shape; return e
def whoosh(dur, peak, bright=0.5, gain=0.9):
    n = int(SR * dur); t = np.arange(n) / SR; x = rng.standard_normal(n)
    # 바람 소리: 지나가는 순간(peak)에 밝고 크게, 앞뒤는 어둡고 작게
    k = np.exp(-((t - peak) / (dur * 0.18)) ** 2)
    y = lp(x, 0.02 + bright * 0.25 * k); y = hp(y, 0.004)
    y *= (0.08 + k) * env(n, 0.05, 1.2); return gain * y / (np.abs(y).max() + 1e-9)
def knock(dur=0.25, f=(190, 420, 760), gain=0.8, click=0.5):
    n = int(SR * dur); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t * (1 + rng.uniform(-0.01, 0.01))) * np.exp(-t * (28 + 14 * i)) / (1 + i * 0.6)
    c = rng.standard_normal(n) * np.exp(-t * 400); y += click * lp(c, 0.35)
    return gain * y / (np.abs(y).max() + 1e-9)
def rustle(dur, gain=0.35, n_bursts=7):
    n = int(SR * dur); y = np.zeros(n)
    for _ in range(n_bursts):
        s = rng.integers(0, max(1, n - 3000)); L = rng.integers(800, 3000); b = rng.standard_normal(L) * np.hanning(L) * rng.uniform(0.3, 1)
        y[s:s + L] += hp(lp(b, 0.5), 0.08)
    return gain * y / (np.abs(y).max() + 1e-9)
def mix(*parts, dur):
    out = np.zeros(int(SR * dur))
    for off, sig in parts:
        i = int(SR * off); m = min(len(sig), len(out) - i); out[i:i + m] += sig[:m]
    return out
def save(name, y):
    y = np.clip(y / max(1.0, np.abs(y).max() / 0.95), -1, 1); w = f'/tmp/{name}.wav'
    with wave.open(w, 'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((y * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', w, '-c:a', 'libvorbis', '-q:a', '4', f'{OUT}/{name}.ogg'], check=True)
def ring(dur, f=(1320, 2210, 3100), gain=0.4, decay=9):        # 쇠 울림 (짧게)
    n = int(SR * dur); t = np.arange(n) / SR; y = np.zeros(n)
    for i, fr in enumerate(f): y += np.sin(2 * np.pi * fr * t) * np.exp(-t * (decay + 4 * i)) / (1 + i)
    return gain * y / (np.abs(y).max() + 1e-9)
def scrape(dur, gain=0.35):                                   # 쇠 긁힘
    n = int(SR * dur); x = rng.standard_normal(n); y = hp(lp(x, 0.6), 0.25) * np.hanning(n); return gain * y / (np.abs(y).max() + 1e-9)
# 종류별 재질: 맞부딪는 울림 · 휘두르는 바람 밝기
MAT = {'wood_club': dict(k=(240, 520, 930), ring=None, bright=0.45),
       'pipe_club': dict(k=(380, 820, 1450), ring=(1250, 2100, 3050), bright=0.4),
       'riot_baton': dict(k=(160, 340, 620), ring=None, bright=0.55),
       'expandable_baton': dict(k=(420, 900, 1600), ring=(2400, 3600, 5100), bright=0.6)}[KIND]
def tap(g=0.5):
    parts = [(0, knock(0.18, MAT['k'], g, 0.5))]
    if MAT['ring']: parts.append((0, ring(0.35, MAT['ring'], g * 0.35, 10)))
    return mix(*parts, dur=0.4)
save('baton_swing_1', mix((0, whoosh(0.3, 0.08, MAT['bright'], 1.0)), dur=0.32))           # 짧고 가벼운 바람
save('baton_swing_2', mix((0, whoosh(0.28, 0.07, MAT['bright'] * 0.95, 0.95)), dur=0.3))
save('baton_thrust', mix((0, rustle(0.12, 0.3, 2)), (0.06, whoosh(0.25, 0.05, MAT['bright'] + 0.1, 0.9)), dur=0.32))
save('baton_draw', mix((0, rustle(0.3, 0.4)), (0.18, whoosh(0.25, 0.08, MAT['bright'], 0.5)), dur=0.5))
save('baton_putaway', mix((0, rustle(0.3, 0.4)), (0.22, tap(0.25)), dur=0.6))
save('baton_turn', mix((0, rustle(0.3, 0.3, 4)), dur=0.35))
save('baton_tap', tap(0.4))
if KIND == 'expandable_baton':                                                               # 철컥 — 마디가 걸리는 소리 두 번 (거의 동시에)
    save('baton_snap', mix((0, knock(0.08, (1800, 3200, 4700), 0.9, 1.0)), (0.035, knock(0.1, (1500, 2900, 4300), 0.8, 1.0)),
                         (0.0, ring(0.4, (2600, 3900, 5400), 0.3, 12)), (0.0, whoosh(0.15, 0.03, 0.8, 0.5)), dur=0.45))
print('ok', sorted(os.listdir(OUT)))

"""나무 각목 소리 — 잠식이 직접 합성 (다른 게임 · 모드 소리 안 씀). 휘두름(바람 소리) · 테이프 · 나무 두드림.
결과: 총기 팩 tacz_sounds/melee/wood_plank/*.ogg → 동작에서 'encroach_gun:melee/wood_plank/<이름>' 으로 부름."""
import os, sys, subprocess, wave
import numpy as np
SR = 44100
OUT = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/encroach/src/main/resources/assets/encroach/custom/encroach_gun/assets/encroach_gun/tacz_sounds/melee/wood_plank'
os.makedirs(OUT, exist_ok=True); rng = np.random.default_rng(286)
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
    y = np.clip(y / max(1.0, np.abs(y).max() / 0.95), -1, 1); w = f'/tmp/plank/{name}.wav'
    with wave.open(w, 'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((y * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', w, '-c:a', 'libvorbis', '-q:a', '4', f'{OUT}/{name}.ogg'], check=True)
save('plank_swing_1', whoosh(0.42, 0.11, 0.55))
save('plank_swing_2', whoosh(0.40, 0.10, 0.45))
save('plank_swing_heavy', mix((0, whoosh(0.55, 0.12, 0.35, 1.0)), (0.02, rustle(0.2, 0.25, 3)), dur=0.6))
save('plank_draw', mix((0, rustle(0.45, 0.5)), (0.3, knock(0.2, (230, 520, 900), 0.35, 0.3)), (0.55, knock(0.25, (180, 400, 720), 0.55)), dur=0.85))
save('plank_putaway', mix((0, rustle(0.35, 0.5)), (0.12, whoosh(0.3, 0.12, 0.25, 0.35)), dur=0.5))
save('plank_turn', mix((0, rustle(0.4, 0.45, 5)), dur=0.45))
save('plank_tap', knock(0.22, (300, 640, 1150), 0.75, 0.6))
print('ok', sorted(os.listdir(OUT)))
